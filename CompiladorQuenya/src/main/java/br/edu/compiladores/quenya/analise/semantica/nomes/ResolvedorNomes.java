package br.edu.compiladores.quenya.analise.semantica.nomes;

import br.edu.compiladores.quenya.analise.semantica.escopo.Escopo;
import br.edu.compiladores.quenya.analise.semantica.simbolo.Simbolo;
import br.edu.compiladores.quenya.analise.semantica.tipo.TipoSemantico;
import br.edu.compiladores.quenya.ast.AST;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ResolvedorNomes {

    public ResultadoNomes analisar(AST.Programa programa) {
        Objects.requireNonNull(programa);
        return new Sessao().analisar(programa);
    }

    private static final class Sessao {

        private final Escopo global = new Escopo(null);
        private final Map<String, AST.Declaracao> primeiras = new LinkedHashMap<>();
        private final Map<AST.No, Simbolo> vinculos = new IdentityHashMap<>();
        private final List<ResultadoNomes.Problema> problemas = new ArrayList<>();

        private ResultadoNomes analisar(AST.Programa programa) {
            this.coletarDeclaracoes(programa);
            this.criarSimbolos();
            this.visitarInicializadoresGlobais();
            this.visitarRotinas();
            this.visitar(programa.setup(), this.global, false);
            this.visitar(programa.loop(), this.global, false);
            return new ResultadoNomes(this.vinculos, this.problemas);
        }

        // declaracoes globais

        private void coletarDeclaracoes(AST.Programa programa) {
            List<AST.Declaracao> todas = new ArrayList<>();
            todas.addAll(programa.recursos());
            todas.addAll(programa.globais());
            todas.addAll(programa.funcoes());
            for (AST.Declaracao declaracao : todas) {
                String nome = this.nome(declaracao);
                if (this.primeiras.putIfAbsent(nome, declaracao) != null) {
                    this.erro(declaracao, "Declaração global duplicada: " + nome);
                }
            }
        }

        private String nome(AST.Declaracao declaracao) {
            return switch (declaracao) {
                case AST.Recurso r -> r.nome();
                case AST.Variavel v -> v.nome();
                case AST.Funcao f -> f.nome();
                default -> throw new IllegalArgumentException("Declaração desconhecida: " + declaracao);
            };
        }

        private void criarSimbolos() {
            for (AST.Declaracao declaracao : this.primeiras.values()) {
                Simbolo simbolo = switch (declaracao) {
                    case AST.Recurso r -> new Simbolo(r.nome(), Simbolo.Categoria.RECURSO,
                            TipoSemantico.Basico.VOID, List.of(), r);
                    case AST.Variavel v -> new Simbolo(v.nome(), this.categoria(v),
                            this.tipo(v.tipo()), List.of(), v);
                    case AST.Funcao f -> {
                        TipoSemantico retorno = this.tipo(f.retorno());
                        Simbolo.Categoria categoria = retorno == TipoSemantico.Basico.VOID
                                ? Simbolo.Categoria.PROCEDIMENTO : Simbolo.Categoria.FUNCAO;
                        yield new Simbolo(f.nome(), categoria, retorno, this.tipos(f.parametros()), f);
                    }
                    default -> throw new IllegalArgumentException("Declaração desconhecida: " + declaracao);
                };
                this.global.declarar(simbolo);
                this.vinculos.put(declaracao, simbolo);
            }
        }

        private Simbolo.Categoria categoria(AST.Variavel variavel) {
            return variavel.constante() ? Simbolo.Categoria.CONSTANTE : Simbolo.Categoria.VARIAVEL;
        }

        private List<TipoSemantico> tipos(List<AST.Parametro> parametros) {
            return parametros.stream().map(p -> this.tipo(p.tipo())).toList();
        }

        private TipoSemantico tipo(AST.Tipo tipo) {
            TipoSemantico base = switch (tipo.nome()) {
                case "INT_TYPE" -> this.inteiro(tipo, false);
                case "BYTE_TYPE" -> this.inteiro(tipo, true);
                case "BOOL_TYPE" -> TipoSemantico.Basico.BOOL;
                case "LEVEL_TYPE" -> TipoSemantico.Basico.LEVEL;
                case "TIME_TYPE" -> TipoSemantico.Basico.TIME;
                case "TEXT_TYPE" -> TipoSemantico.Basico.TEXT;
                case "OPTIONAL_BYTE_TYPE" -> TipoSemantico.Basico.OPTIONAL_BYTE;
                case "FLOAT" -> TipoSemantico.Basico.FLOAT;
                case "VOID" -> TipoSemantico.Basico.VOID;
                default -> {
                    this.erro(tipo, "Tipo desconhecido: " + tipo.nome());
                    yield TipoSemantico.Basico.ERRO;
                }
            };
            if (tipo.tamanho().isEmpty()) {
                return base;
            }
            try {
                int tamanho = Integer.parseInt(tipo.tamanho().get());
                if (tamanho <= 0) {
                    throw new NumberFormatException();
                }
                return base == TipoSemantico.Basico.ERRO
                        ? TipoSemantico.Basico.ERRO : new TipoSemantico.Vetor(base, tamanho);
            } catch (NumberFormatException e) {
                this.erro(tipo, "Tamanho de vetor inválido: " + tipo.tamanho().get());
                return TipoSemantico.Basico.ERRO;
            }
        }

        private TipoSemantico inteiro(AST.Tipo tipo, boolean octeto) {
            int padrao = octeto ? TipoSemantico.LARGURA_BYTE_PADRAO : TipoSemantico.LARGURA_INT_PADRAO;
            int largura = padrao;
            if (tipo.largura().isPresent()) {
                try {
                    largura = Integer.parseInt(tipo.largura().get());
                    if (largura < 1 || largura > 64) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    this.erro(tipo, "Largura inválida: " + tipo.largura().get());
                    return TipoSemantico.Basico.ERRO;
                }
            }
            return octeto ? new TipoSemantico.Octeto(largura) : new TipoSemantico.Inteiro(largura);
        }

        // inicializadores globais

        private void visitarInicializadoresGlobais() {
            Escopo anteriores = new Escopo(null);
            for (AST.Declaracao declaracao : this.primeiras.values()) {
                if (declaracao instanceof AST.Recurso r) {
                    r.inicial().ifPresent(expressao -> this.visitar(expressao, anteriores, true));
                    anteriores.declarar(this.global.local(r.nome()));
                } else if (declaracao instanceof AST.Variavel v) {
                    v.inicializador().ifPresent(expressao -> this.visitar(expressao, anteriores, true));
                    anteriores.declarar(this.global.local(v.nome()));
                }
            }
        }

        // rotinas

        private void visitarRotinas() {
            for (AST.Declaracao declaracao : this.primeiras.values()) {
                if (declaracao instanceof AST.Funcao f) {
                    this.rotina(f.parametros(), f.corpo(), this.global.local(f.nome()));
                }
            }
        }

        private void rotina(List<AST.Parametro> parametros, AST.Bloco corpo, Simbolo simboloRotina) {
            Escopo escopoLocal = new Escopo(this.global);
            for (int i = 0; i < parametros.size(); i++) {
                AST.Parametro parametro = parametros.get(i);
                Simbolo simbolo = new Simbolo(parametro.nome(), Simbolo.Categoria.PARAMETRO,
                        simboloRotina.parametros().get(i), List.of(), parametro);
                if (escopoLocal.local(parametro.nome()) != null) {
                    this.erro(parametro, "Parâmetro duplicado: " + parametro.nome());
                } else if (escopoLocal.resolver(parametro.nome()) != null) {
                    this.erro(parametro, "Sombreamento proibido: " + parametro.nome());
                } else {
                    escopoLocal.declarar(simbolo);
                    this.vinculos.put(parametro, simbolo);
                }
            }
            this.visitar(corpo, escopoLocal, false);
        }

        // usos de nomes

        private void vincular(AST.No uso, String nome, Escopo escopo, boolean chamada) {
            Simbolo simbolo = escopo.resolver(nome);
            if (simbolo == null) {
                this.erro(uso, "Não foi declarado: " + nome);
                return;
            }
            this.vinculos.put(uso, simbolo);
            boolean categoriaInadequada = chamada ? !simbolo.chamavel() : !simbolo.valor();
            if (categoriaInadequada) {
                this.erro(uso, "Categoria inadequada para " + (chamada ? "chamada: " : "valor: ") + nome);
            }
        }

        private void vincularRecurso(AST.No uso, String nome, Escopo escopo) {
            Simbolo simbolo = escopo.resolver(nome);
            if (simbolo == null) {
                this.erro(uso, "Não foi declarado: " + nome);
                return;
            }
            this.vinculos.put(uso, simbolo);
            if (!simbolo.recurso()) {
                this.erro(uso, "Categoria inadequada para recurso: " + nome);
            }
        }

        private void declararLocal(AST.Variavel variavel, Escopo escopo) {
            variavel.inicializador().ifPresent(expressao -> this.visitar(expressao, escopo, false));
            TipoSemantico tipo = this.tipo(variavel.tipo());
            if (escopo.local(variavel.nome()) != null) {
                this.erro(variavel, "Declaração local duplicada: " + variavel.nome());
                return;
            }
            if (escopo.resolver(variavel.nome()) != null) {
                this.erro(variavel, "Sombreamento proibido: " + variavel.nome());
                return;
            }
            Simbolo simbolo = new Simbolo(variavel.nome(), this.categoria(variavel), tipo, List.of(), variavel);
            escopo.declarar(simbolo);
            this.vinculos.put(variavel, simbolo);
        }

        private void visitarTodas(List<? extends AST.No> nos, Escopo escopo, boolean inicializador) {
            for (AST.No no : nos) {
                this.visitar(no, escopo, inicializador);
            }
        }

        private void visitar(AST.No no, Escopo escopo, boolean inicializador) {
            switch (no) {
                // expressoes
                case AST.Literal literal -> { }
                case AST.Tempo tempo -> { }
                case AST.Nome nome -> this.vincular(nome, nome.texto(), escopo, false);
                case AST.Indice indice -> {
                    this.vincular(indice, indice.vetor(), escopo, false);
                    this.visitar(indice.indice(), escopo, inicializador);
                }
                case AST.Vetor vetor -> this.visitarTodas(vetor.elementos(), escopo, inicializador);
                case AST.Unaria unaria -> this.visitar(unaria.operando(), escopo, inicializador);
                case AST.Binaria binaria -> {
                    this.visitar(binaria.esquerda(), escopo, inicializador);
                    this.visitar(binaria.direita(), escopo, inicializador);
                }
                case AST.Chamada chamada -> {
                    if (inicializador) {
                        this.erro(chamada, "Chamada proibida em inicializador global: " + chamada.nome());
                    } else {
                        this.vincular(chamada, chamada.nome(), escopo, true);
                    }
                    this.visitarTodas(chamada.argumentos(), escopo, inicializador);
                }
                case AST.Conversao conversao -> this.visitar(conversao.valor(), escopo, inicializador);
                case AST.OperacaoBit operacao -> this.visitarTodas(operacao.operandos(), escopo, inicializador);
                case AST.LeituraPino leitura -> this.vincularRecurso(leitura, leitura.recurso(), escopo);
                // comandos
                case AST.Bloco bloco -> {
                    Escopo interno = new Escopo(escopo);
                    this.visitarTodas(bloco.comandos(), interno, inicializador);
                }
                case AST.Variavel variavel -> this.declararLocal(variavel, escopo);
                case AST.Atribuicao atribuicao -> {
                    this.vincular(atribuicao, atribuicao.alvo(), escopo, false);
                    atribuicao.indice().ifPresent(indice -> this.visitar(indice, escopo, inicializador));
                    this.visitar(atribuicao.valor(), escopo, inicializador);
                }
                case AST.Acao acao -> {
                    this.visitarTodas(acao.argumentos(), escopo, inicializador);
                    acao.recurso().ifPresent(nome -> this.vincularRecurso(acao, nome, escopo));
                }
                case AST.ChamadaComando comando -> this.visitar(comando.chamada(), escopo, inicializador);
                case AST.InicioSerial serial -> this.visitar(serial.velocidade(), escopo, inicializador);
                case AST.Se se -> {
                    this.visitar(se.condicao(), escopo, inicializador);
                    this.visitar(se.entao(), escopo, inicializador);
                    se.senao().ifPresent(senao -> this.visitar(senao, escopo, inicializador));
                }
                case AST.SeLeitura leitura -> {
                    this.vincular(leitura, leitura.variavel(), escopo, false);
                    this.visitar(leitura.entao(), escopo, inicializador);
                    leitura.senao().ifPresent(senao -> this.visitar(senao, escopo, inicializador));
                }
                case AST.Escolha escolha -> {
                    this.visitar(escolha.seletor(), escopo, inicializador);
                    for (AST.Caso caso : escolha.casos()) {
                        this.visitar(caso.valor(), escopo, inicializador);
                        this.visitar(caso.corpo(), escopo, inicializador);
                    }
                    escolha.padrao().ifPresent(padrao -> this.visitar(padrao, escopo, inicializador));
                }
                case AST.Enquanto enquanto -> {
                    this.visitar(enquanto.condicao(), escopo, inicializador);
                    this.visitar(enquanto.corpo(), escopo, inicializador);
                }
                case AST.FacaEnquanto faca -> {
                    this.visitar(faca.corpo(), escopo, inicializador);
                    this.visitar(faca.condicao(), escopo, inicializador);
                }
                case AST.Para para -> {
                    Escopo cabecalho = new Escopo(escopo);
                    para.inicio().ifPresent(inicio -> this.visitar(inicio, cabecalho, inicializador));
                    para.condicao().ifPresent(condicao -> this.visitar(condicao, cabecalho, inicializador));
                    para.atualizacao().ifPresent(atual -> this.visitar(atual, cabecalho, inicializador));
                    this.visitar(para.corpo(), cabecalho, inicializador);
                }
                case AST.Repita repita -> {
                    this.visitar(repita.vezes(), escopo, inicializador);
                    this.visitar(repita.corpo(), escopo, inicializador);
                }
                case AST.Pare pare -> { }
                case AST.Continue continua -> { }
                case AST.Retorno retorno -> retorno.valor().ifPresent(valor -> this.visitar(valor, escopo, inicializador));
                default -> throw new IllegalArgumentException("Nó não tratado no percurso: " + no);
            }
        }

        private void erro(AST.No no, String mensagem) {
            this.problemas.add(new ResultadoNomes.Problema(no, mensagem));
        }
    }
}
