package br.edu.compiladores.quenya.analise.semantica.tipos;

import br.edu.compiladores.quenya.analise.semantica.nomes.ResultadoNomes;
import br.edu.compiladores.quenya.analise.semantica.simbolo.Simbolo;
import br.edu.compiladores.quenya.analise.semantica.tipo.TipoSemantico;
import br.edu.compiladores.quenya.ast.AST;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class VerificadorTipos {

    public ResultadoTipos analisar(AST.Programa programa, ResultadoNomes nomes) {
        Objects.requireNonNull(programa);
        Objects.requireNonNull(nomes);
        this.exigirNomesSemErros(nomes);
        return new Sessao(nomes).analisar(programa);
    }

    
    public ResultadoTipos analisar(AST.Expressao expressao, ResultadoNomes nomes) {
        Objects.requireNonNull(expressao);
        Objects.requireNonNull(nomes);
        this.exigirNomesSemErros(nomes);
        return new Sessao(nomes).analisar(expressao);
    }

    private void exigirNomesSemErros(ResultadoNomes nomes) {
        if (!nomes.semErrosDeNomes()) {
            throw new IllegalArgumentException("Corrija os erros de nomes antes de verificar tipos.");
        }
    }

    private static final class Sessao {

        private static final TipoSemantico.Octeto PWM = new TipoSemantico.Octeto(8);

        private final ResultadoNomes nomes;
        private final Map<AST.Expressao, TipoSemantico> tipos = new IdentityHashMap<>();
        private final Map<AST.Expressao, TipoSemantico> conversoes = new IdentityHashMap<>();
        private final Set<AST.No> limites = Collections.newSetFromMap(new IdentityHashMap<>());
        private final List<ResultadoTipos.Problema> problemas = new ArrayList<>();
        private final Set<String> pinosUsados = new HashSet<>();
        private int lacos;

        Sessao(ResultadoNomes nomes) {
            this.nomes = nomes;
        }

        private ResultadoTipos analisar(AST.Programa programa) {
            for (AST.Recurso recurso : programa.recursos()) {
                this.verificarDeclaracao(recurso);
            }
            for (AST.Declaracao global : programa.globais()) {
                this.verificarDeclaracao(global);
            }
            for (AST.Funcao funcao : programa.funcoes()) {
                this.verificarDeclaracao(funcao);
            }
            this.verificarComando(programa.setup(), Optional.empty());
            this.verificarComando(programa.loop(), Optional.empty());
            return this.resultado();
        }

        private ResultadoTipos analisar(AST.Expressao expressao) {
            this.tipoDe(expressao);
            return this.resultado();
        }

        private ResultadoTipos resultado() {
            return new ResultadoTipos(this.tipos, this.conversoes, this.limites, this.problemas);
        }

        // declaracoes

        private void verificarDeclaracao(AST.Declaracao declaracao) {
            switch (declaracao) {
                case AST.Recurso r -> this.verificarRecurso(r);
                case AST.Variavel v -> v.inicializador()
                        .ifPresent(valor -> this.verificarInicializador(v, valor));
                case AST.Funcao f -> this.verificarRotina(f);
                default -> this.erro(declaracao, "Declaração ainda não implementada.");
            }
        }

        private void verificarInicializador(AST.Variavel variavel, AST.Expressao valor) {
            TipoSemantico recebido = this.tipoDe(valor);
            Optional<Simbolo> simbolo = this.nomes.simboloDe(variavel);
            if (simbolo.isEmpty()) {
                this.erro(variavel, "Declaração sem vínculo: use a mesma AST da resolução de nomes.");
                return;
            }
            this.compativel(simbolo.get().tipo(), recebido, valor, variavel);
        }

        private void verificarRecurso(AST.Recurso recurso) {
            boolean pinoAnalogico = recurso.tipoPino().equals("ANALOG_PIN");
            boolean modoAnalogico = recurso.modo().equals("ANALOG_INPUT");
            if (pinoAnalogico != modoAnalogico) {
                this.erro(recurso, "Pino incompatível com o modo: " + recurso.nome());
            }
            if (!this.pinosUsados.add(recurso.tipoPino() + ":" + recurso.pino())) {
                this.erro(recurso, "Pino duplicado: " + recurso.pino());
            }
            recurso.inicial().ifPresent(valor -> {
                TipoSemantico recebido = this.tipoDe(valor);
                switch (recurso.modo()) {
                    case "OUTPUT" -> this.compativel(TipoSemantico.Basico.LEVEL, recebido, valor, recurso);
                    case "PWM_OUTPUT" -> this.compativel(PWM, recebido, valor, recurso);
                    default -> this.erro(recurso, "Valor inicial não permitido em entrada: " + recurso.nome());
                }
            });
        }

        private void verificarRotina(AST.Funcao funcao) {
            Optional<Simbolo> rotina = this.nomes.simboloDe(funcao);
            if (rotina.isEmpty() || !rotina.get().chamavel()) {
                this.erro(funcao, "Rotina sem assinatura. Confira os vínculos na AST.");
                return;
            }
            this.lacos = 0;
            this.verificarComando(funcao.corpo(), rotina);
            if (rotina.get().categoria() == Simbolo.Categoria.FUNCAO && !this.retornaSempre(funcao.corpo())) {
                this.erro(funcao, "Função " + funcao.nome() + " nem sempre retorna valor");
            }
        }

        // comandos

        private void verificarComando(AST.Comando comando, Optional<Simbolo> rotina) {
            switch (comando) {
                case AST.Bloco b -> {
                    for (AST.Comando linha : b.comandos()) {
                        this.verificarComando(linha, rotina);
                    }
                }
                case AST.Variavel v -> v.inicializador()
                        .ifPresent(valor -> this.verificarInicializador(v, valor));
                case AST.Atribuicao a -> this.verificarAtribuicao(a);
                case AST.Acao a -> this.verificarAcao(a);
                case AST.ChamadaComando c -> {
                    TipoSemantico tipo = this.chamada(c.chamada(), false);
                    this.tipos.put(c.chamada(), tipo);
                }
                case AST.InicioSerial s ->
                    this.exigirInteiro(this.tipoDe(s.velocidade()), s, "Velocidade serial");
                case AST.Se s -> {
                    this.exigirBooleano(s.condicao(), s);
                    this.verificarComando(s.entao(), rotina);
                    s.senao().ifPresent(senao -> this.verificarComando(senao, rotina));
                }
                case AST.SeLeitura s -> this.verificarSeLeitura(s, rotina);
                case AST.Escolha e -> this.verificarEscolha(e, rotina);
                case AST.Enquanto e -> {
                    this.exigirBooleano(e.condicao(), e);
                    this.dentroDeLaco(e.corpo(), rotina);
                }
                case AST.FacaEnquanto f -> {
                    this.dentroDeLaco(f.corpo(), rotina);
                    this.exigirBooleano(f.condicao(), f);
                }
                case AST.Para p -> {
                    p.inicio().ifPresent(inicio -> this.verificarComando(inicio, rotina));
                    p.condicao().ifPresent(condicao -> this.exigirBooleano(condicao, p));
                    p.atualizacao().ifPresent(atual -> this.verificarComando(atual, rotina));
                    this.dentroDeLaco(p.corpo(), rotina);
                }
                case AST.Repita r -> {
                    this.exigirInteiro(this.tipoDe(r.vezes()), r, "Número de repetições");
                    this.dentroDeLaco(r.corpo(), rotina);
                }
                case AST.Pare p -> {
                    if (this.lacos == 0) {
                        this.erro(p, "Pare fora de laço");
                    }
                }
                case AST.Continue c -> {
                    if (this.lacos == 0) {
                        this.erro(c, "Continue fora de laço");
                    }
                }
                case AST.Retorno r -> this.verificarRetorno(r, rotina);
                default -> this.erro(comando, "Comando ainda não implementado: "
                        + comando.getClass().getSimpleName());
            }
        }

        private void dentroDeLaco(AST.Bloco corpo, Optional<Simbolo> rotina) {
            this.lacos++;
            this.verificarComando(corpo, rotina);
            this.lacos--;
        }

        private void verificarAtribuicao(AST.Atribuicao atribuicao) {
            TipoSemantico recebido = this.tipoDe(atribuicao.valor());
            Optional<Simbolo> simbolo = this.nomes.simboloDe(atribuicao);
            if (simbolo.isEmpty()) {
                this.erro(atribuicao, "Atribuição sem vínculo: use a mesma AST da resolução de nomes.");
                return;
            }
            if (!simbolo.get().gravavel()) {
                this.erro(atribuicao, "Destino não permite escrita: " + atribuicao.alvo());
                return;
            }
            TipoSemantico esperado = simbolo.get().tipo();
            if (atribuicao.indice().isPresent()) {
                esperado = this.elementoIndexado(atribuicao, esperado, atribuicao.indice().get(), atribuicao);
            }
            this.compativel(esperado, recebido, atribuicao.valor(), atribuicao);
        }

        private void verificarAcao(AST.Acao acao) {
            AST.Expressao argumento = acao.argumentos().get(0);
            TipoSemantico tipo = this.tipoDe(argumento);
            switch (acao.operacao()) {
                case "SERIAL_PRINT", "SERIAL_PRINTLN" -> {
                    if (tipo instanceof TipoSemantico.Vetor || tipo == TipoSemantico.Basico.VOID) {
                        this.erro(acao, "Valor não imprimível: " + tipo);
                    }
                }
                case "SERIAL_WRITE" -> this.exigirInteiro(tipo, acao, "Escrita serial");
                case "DELAY" -> {
                    if (tipo != TipoSemantico.Basico.ERRO && tipo != TipoSemantico.Basico.TIME
                            && !this.inteiro(tipo)) {
                        this.erro(acao, "Delay exige TIME ou inteiro, recebeu " + tipo);
                    }
                }
                case "DIGITAL_WRITE" -> {
                    this.exigirModo(acao, "OUTPUT", "PWM_OUTPUT");
                    boolean nivel = tipo == TipoSemantico.Basico.LEVEL || tipo == TipoSemantico.Basico.BOOL;
                    if (tipo != TipoSemantico.Basico.ERRO && !nivel) {
                        this.erro(acao, "digitalWrite exige LEVEL ou BOOL, recebeu " + tipo);
                    }
                }
                case "ANALOG_WRITE" -> {
                    this.exigirModo(acao, "PWM_OUTPUT");
                    this.exigirInteiro(tipo, acao, "analogWrite");
                }
                default -> this.erro(acao, "Ação ainda não implementada: " + acao.operacao());
            }
        }

        private void exigirModo(AST.Acao acao, String... validos) {
            Optional<Simbolo> recurso = this.nomes.simboloDe(acao);
            if (recurso.isEmpty() || !recurso.get().recurso()) {
                this.erro(acao, "Ação sem vínculo com um recurso.");
                return;
            }
            String modo = this.modoDe(recurso.get());
            if (!List.of(validos).contains(modo)) {
                this.erro(acao, "Recurso " + recurso.get().nome() + " é " + modo
                        + "; a ação exige " + String.join(" ou ", validos));
            }
        }

        private String modoDe(Simbolo recurso) {
            return ((AST.Recurso) recurso.declaracao()).modo();
        }

        private void verificarSeLeitura(AST.SeLeitura leitura, Optional<Simbolo> rotina) {
            Optional<Simbolo> destino = this.nomes.simboloDe(leitura);
            if (destino.isEmpty()) {
                this.erro(leitura, "Leitura sem vínculo: use a mesma AST da resolução de nomes.");
            } else if (!destino.get().gravavel()) {
                this.erro(leitura, "Destino não permite escrita: " + leitura.variavel());
            } else {
                TipoSemantico tipo = destino.get().tipo();
                boolean aceito = tipo == TipoSemantico.Basico.OPTIONAL_BYTE || this.inteiroFixo(tipo);
                if (tipo != TipoSemantico.Basico.ERRO && !aceito) {
                    this.erro(leitura, "Leitura serial exige BYTE, INT ou OPTIONAL_BYTE, recebeu " + tipo);
                }
            }
            this.verificarComando(leitura.entao(), rotina);
            leitura.senao().ifPresent(senao -> this.verificarComando(senao, rotina));
        }

        private void verificarEscolha(AST.Escolha escolha, Optional<Simbolo> rotina) {
            TipoSemantico seletor = this.tipoDe(escolha.seletor());
            boolean aceito = this.inteiro(seletor) || seletor == TipoSemantico.Basico.LEVEL
                    || seletor == TipoSemantico.Basico.BOOL;
            if (seletor != TipoSemantico.Basico.ERRO && !aceito) {
                this.erro(escolha, "Seletor deve ser inteiro, LEVEL ou BOOL, recebeu " + seletor);
            }
            Set<String> vistos = new HashSet<>();
            for (AST.Caso caso : escolha.casos()) {
                TipoSemantico tipoCaso = this.tipoDe(caso.valor());
                String chave = this.constante(caso.valor()).map(BigInteger::toString)
                        .orElse(caso.valor() instanceof AST.Literal l ? l.lexema() : null);
                if (chave == null) {
                    this.erro(caso, "Caso deve ser constante");
                } else if (!vistos.add(chave)) {
                    this.erro(caso, "Caso duplicado: " + chave);
                }
                if (aceito) {
                    this.compativel(seletor, tipoCaso, caso.valor(), caso);
                }
                this.verificarComando(caso.corpo(), rotina);
            }
            escolha.padrao().ifPresent(padrao -> this.verificarComando(padrao, rotina));
        }

        private void verificarRetorno(AST.Retorno retorno, Optional<Simbolo> rotina) {
            Optional<TipoSemantico> recebido = retorno.valor().map(this::tipoDe);
            if (rotina.isEmpty()) {
                if (retorno.valor().isPresent()) {
                    this.erro(retorno, "Setup e loop não admitem return com valor");
                }
                return;
            }
            Simbolo assinatura = rotina.get();
            if (assinatura.categoria() == Simbolo.Categoria.PROCEDIMENTO) {
                if (retorno.valor().isPresent()) {
                    this.erro(retorno, "Procedimento " + assinatura.nome() + " não admite return com valor");
                }
                return;
            }
            if (retorno.valor().isEmpty()) {
                this.erro(retorno, "Função " + assinatura.nome() + " exige return com valor");
                return;
            }
            this.compativel(assinatura.tipo(), recebido.get(), retorno.valor().get(), retorno);
        }

        
        private boolean retornaSempre(AST.Comando comando) {
            if (comando instanceof AST.Retorno) {
                return true;
            }
            if (comando instanceof AST.Bloco b) {
                return b.comandos().stream().anyMatch(this::retornaSempre);
            }
            if (comando instanceof AST.Se s) {
                return s.senao().isPresent() && this.retornaSempre(s.entao())
                        && this.retornaSempre(s.senao().get());
            }
            if (comando instanceof AST.SeLeitura s) {
                return s.senao().isPresent() && this.retornaSempre(s.entao())
                        && this.retornaSempre(s.senao().get());
            }
            if (comando instanceof AST.Escolha e) {
                return e.padrao().isPresent() && this.retornaSempre(e.padrao().get())
                        && e.casos().stream().allMatch(c -> this.retornaSempre(c.corpo()));
            }
            return false;
        }

        private void exigirBooleano(AST.Expressao condicao, AST.No no) {
            TipoSemantico tipo = this.tipoDe(condicao);
            if (tipo != TipoSemantico.Basico.ERRO && tipo != TipoSemantico.Basico.BOOL) {
                this.erro(no, "Condição deve ser BOOL, mas é " + tipo);
            }
        }

        private void exigirInteiro(TipoSemantico tipo, AST.No no, String contexto) {
            if (tipo != TipoSemantico.Basico.ERRO && !this.inteiro(tipo)) {
                this.erro(no, contexto + " deve ser inteiro, mas é " + tipo);
            }
        }

        // compatibilidade

        private boolean compativel(TipoSemantico esperado, TipoSemantico recebido,
                AST.Expressao valor, AST.No no) {
            if (esperado == TipoSemantico.Basico.ERRO || recebido == TipoSemantico.Basico.ERRO) {
                return false;
            }
            if (esperado instanceof TipoSemantico.Vetor vetor && valor instanceof AST.Vetor literal
                    && recebido instanceof TipoSemantico.Vetor) {
                return this.compativelComVetorLiteral(vetor, literal, no);
            }
            if (esperado.equals(recebido)) {
                return true;
            }
            if (recebido == TipoSemantico.Basico.NUMERAL && this.inteiroFixo(esperado)) {
                return this.adotar(esperado, valor, no);
            }
            this.erro(no, "Tipos incompatíveis: esperado " + esperado + " recebido " + recebido);
            return false;
        }

        private boolean compativelComVetorLiteral(TipoSemantico.Vetor esperado, AST.Vetor literal, AST.No no) {
            if (esperado.tamanho() != literal.elementos().size()) {
                this.erro(no, "Tamanho de vetor incompatível: esperado " + esperado.tamanho()
                        + " recebido " + literal.elementos().size());
                return false;
            }
            boolean ok = true;
            for (AST.Expressao elemento : literal.elementos()) {
                TipoSemantico tipoElemento = this.tipos.get(elemento);
                if (!this.compativel(esperado.elemento(), tipoElemento, elemento, no)) {
                    ok = false;
                }
            }
            return ok;
        }

       
        private boolean adotar(TipoSemantico destino, AST.Expressao valor, AST.No no) {
            Optional<BigInteger> n = this.constante(valor);
            if (n.isPresent() && !cabe(destino, n.get())) {
                this.erro(no, "Literal fora da faixa de " + destino + ": " + n.get());
                return false;
            }
            this.conversoes.put(valor, destino);
            return true;
        }

        private static boolean cabe(TipoSemantico tipo, BigInteger n) {
            if (tipo instanceof TipoSemantico.Inteiro i) {
                BigInteger limite = BigInteger.ONE.shiftLeft(i.largura() - 1);
                return n.compareTo(limite.negate()) >= 0 && n.compareTo(limite) < 0;
            }
            if (tipo instanceof TipoSemantico.Octeto o) {
                return n.signum() >= 0 && n.compareTo(BigInteger.ONE.shiftLeft(o.largura())) < 0;
            }
            return false;
        }

        private boolean inteiroFixo(TipoSemantico tipo) {
            return tipo instanceof TipoSemantico.Inteiro || tipo instanceof TipoSemantico.Octeto;
        }

        private boolean inteiro(TipoSemantico tipo) {
            return this.inteiroFixo(tipo) || tipo == TipoSemantico.Basico.NUMERAL;
        }

        private boolean numerico(TipoSemantico tipo) {
            return this.inteiro(tipo) || tipo == TipoSemantico.Basico.FLOAT;
        }

        
        private Optional<BigInteger> constante(AST.Expressao expressao) {
            if (expressao instanceof AST.Literal literal && "INT_LITERAL".equals(literal.categoria())) {
                try {
                    return Optional.of(new BigInteger(literal.lexema()));
                } catch (NumberFormatException e) {
                    return Optional.empty();
                }
            }
            if (expressao instanceof AST.Unaria unaria && unaria.operador().equals("MINUS")) {
                return this.constante(unaria.operando()).map(BigInteger::negate);
            }
            if (expressao instanceof AST.Binaria b) {
                Optional<BigInteger> x = this.constante(b.esquerda());
                Optional<BigInteger> y = this.constante(b.direita());
                if (x.isEmpty() || y.isEmpty()) {
                    return Optional.empty();
                }
                boolean divisao = b.operador().equals("DIV") || b.operador().equals("MOD");
                if (divisao && y.get().signum() == 0) {
                    return Optional.empty();
                }
                return switch (b.operador()) {
                    case "PLUS" -> Optional.of(x.get().add(y.get()));
                    case "MINUS" -> Optional.of(x.get().subtract(y.get()));
                    case "MULT" -> Optional.of(x.get().multiply(y.get()));
                    case "DIV" -> Optional.of(x.get().divide(y.get()));
                    case "MOD" -> Optional.of(x.get().remainder(y.get()));
                    default -> Optional.empty();
                };
            }
            return Optional.empty();
        }

        // expressoes

        private TipoSemantico tipoDe(AST.Expressao expressao) {
            TipoSemantico tipo = switch (expressao) {
                case AST.Literal l -> this.literal(l);
                case AST.Nome n -> this.tipoDeSimbolo(n, n.texto());
                case AST.Indice i -> this.indice(i);
                case AST.Vetor v -> this.vetor(v);
                case AST.Unaria u -> this.unaria(u);
                case AST.Binaria b -> this.binaria(b);
                case AST.Chamada c -> this.chamada(c, true);
                case AST.Conversao c -> this.conversao(c);
                case AST.OperacaoBit o -> this.operacaoBit(o);
                case AST.Tempo t -> TipoSemantico.Basico.TIME;
                case AST.LeituraPino l -> this.leituraPino(l);
                default -> this.erro(expressao,
                        "Expressão ainda não implementada: " + expressao.getClass().getSimpleName());
            };
            this.tipos.put(expressao, tipo);
            return tipo;
        }

        private TipoSemantico erro(AST.No no, String mensagem) {
            this.problemas.add(new ResultadoTipos.Problema(no, mensagem));
            return TipoSemantico.Basico.ERRO;
        }

        private TipoSemantico literal(AST.Literal literal) {
            return switch (String.valueOf(literal.categoria())) {
                case "INT_LITERAL" -> TipoSemantico.Basico.NUMERAL;
                case "FLOAT_LITERAL" -> TipoSemantico.Basico.FLOAT;
                case "STRING_LITERAL" -> TipoSemantico.Basico.TEXT;
                case "TRUE", "FALSE" -> TipoSemantico.Basico.BOOL;
                case "HIGH", "LOW" -> TipoSemantico.Basico.LEVEL;
                case "MILLIS" -> TipoSemantico.Basico.TIME;
                default -> this.erro(literal, "Categoria de literal desconhecida: " + literal.categoria());
            };
        }

        private TipoSemantico tipoDeSimbolo(AST.No uso, String texto) {
            Optional<Simbolo> encontrado = this.nomes.simboloDe(uso);
            if (encontrado.isEmpty()) {
                return this.erro(uso, "Ocorrência sem vínculo: use a mesma AST da resolução de nomes.");
            }
            Simbolo simbolo = encontrado.get();
            if (!simbolo.valor()) {
                return this.erro(uso, "Identificador não representa valor: " + texto);
            }
            if (simbolo.tipo() == TipoSemantico.Basico.ERRO || simbolo.tipo() == TipoSemantico.Basico.VOID) {
                return this.erro(uso, "Símbolo sem tipo de valor válido: " + texto);
            }
            return simbolo.tipo();
        }

        private TipoSemantico indice(AST.Indice indice) {
            TipoSemantico base = this.tipoDeSimbolo(indice, indice.vetor());
            return this.elementoIndexado(indice, base, indice.indice(), indice);
        }

        
        private TipoSemantico elementoIndexado(AST.No no, TipoSemantico base, AST.Expressao indice, AST.No chave) {
            TipoSemantico posicao = this.tipoDe(indice);
            if (posicao != TipoSemantico.Basico.ERRO && !this.inteiro(posicao)) {
                this.erro(indice, "O índice deve ser inteiro, recebeu " + posicao);
            }
            if (base == TipoSemantico.Basico.ERRO) {
                return TipoSemantico.Basico.ERRO;
            }
            if (!(base instanceof TipoSemantico.Vetor vetor)) {
                return this.erro(no, "Indexação exige vetor, recebeu " + base);
            }
            if (!this.inteiro(posicao)) {
                return TipoSemantico.Basico.ERRO;
            }
            Optional<BigInteger> conhecido = this.constante(indice);
            if (conhecido.isPresent()) {
                BigInteger n = conhecido.get();
                if (n.signum() < 0 || n.compareTo(BigInteger.valueOf(vetor.tamanho())) >= 0) {
                    return this.erro(no, "Índice " + n + " fora do intervalo 0 a " + (vetor.tamanho() - 1));
                }
            } else {
                this.limites.add(chave);
            }
            return vetor.elemento();
        }

        private TipoSemantico vetor(AST.Vetor vetor) {
            if (vetor.elementos().isEmpty()) {
                return this.erro(vetor, "Vetor literal vazio");
            }
            TipoSemantico comum = null;
            boolean falhou = false;
            for (AST.Expressao elemento : vetor.elementos()) {
                TipoSemantico tipo = this.tipoDe(elemento);
                if (tipo == TipoSemantico.Basico.ERRO) {
                    falhou = true;
                } else if (tipo != TipoSemantico.Basico.NUMERAL) {
                    if (comum == null) {
                        comum = tipo;
                    } else if (!comum.equals(tipo)) {
                        this.erro(elemento, "Elementos de tipos diferentes no vetor: " + comum + " e " + tipo);
                        falhou = true;
                    }
                }
            }
            if (falhou) {
                return TipoSemantico.Basico.ERRO;
            }
            return new TipoSemantico.Vetor(comum == null ? TipoSemantico.Basico.NUMERAL : comum,
                    vetor.elementos().size());
        }

        private TipoSemantico unaria(AST.Unaria unaria) {
            TipoSemantico operando = this.tipoDe(unaria.operando());
            if (operando == TipoSemantico.Basico.ERRO) {
                return TipoSemantico.Basico.ERRO;
            }
            if (unaria.operador().equals("MINUS")) {
                boolean comSinal = operando instanceof TipoSemantico.Inteiro
                        || operando == TipoSemantico.Basico.NUMERAL || operando == TipoSemantico.Basico.FLOAT;
                if (comSinal) {
                    return operando;
                }
            }
            if (unaria.operador().equals("NOT") && operando == TipoSemantico.Basico.BOOL) {
                return TipoSemantico.Basico.BOOL;
            }
            return this.erro(unaria, "Operador " + unaria.operador() + " incompatível com " + operando);
        }

        
        private TipoSemantico unificar(AST.Binaria binaria, TipoSemantico esquerda, TipoSemantico direita) {
            if (esquerda.equals(direita)) {
                return esquerda;
            }
            if (esquerda == TipoSemantico.Basico.NUMERAL && this.inteiroFixo(direita)) {
                return this.adotar(direita, binaria.esquerda(), binaria) ? direita : TipoSemantico.Basico.ERRO;
            }
            if (direita == TipoSemantico.Basico.NUMERAL && this.inteiroFixo(esquerda)) {
                return this.adotar(esquerda, binaria.direita(), binaria) ? esquerda : TipoSemantico.Basico.ERRO;
            }
            return null;
        }

        private TipoSemantico binaria(AST.Binaria binaria) {
            TipoSemantico esquerda = this.tipoDe(binaria.esquerda());
            TipoSemantico direita = this.tipoDe(binaria.direita());
            if (esquerda == TipoSemantico.Basico.ERRO || direita == TipoSemantico.Basico.ERRO) {
                return TipoSemantico.Basico.ERRO;
            }
            String operador = binaria.operador();
            if (List.of("PLUS", "MINUS").contains(operador)
                    && esquerda == TipoSemantico.Basico.TIME && direita == TipoSemantico.Basico.TIME) {
                return TipoSemantico.Basico.TIME;
            }
            boolean ambosNumericos = this.numerico(esquerda) && this.numerico(direita);
            if (List.of("PLUS", "MINUS", "MULT", "DIV").contains(operador) && ambosNumericos) {
                TipoSemantico comum = this.unificar(binaria, esquerda, direita);
                if (comum != null) {
                    return comum;
                }
            }
            if (operador.equals("MOD") && this.inteiro(esquerda) && this.inteiro(direita)) {
                TipoSemantico comum = this.unificar(binaria, esquerda, direita);
                if (comum != null) {
                    return comum;
                }
            }
            if (List.of("LT", "LTE", "GT", "GTE").contains(operador)) {
                if (esquerda == TipoSemantico.Basico.TIME && direita == TipoSemantico.Basico.TIME) {
                    return TipoSemantico.Basico.BOOL;
                }
                if (ambosNumericos) {
                    TipoSemantico comum = this.unificar(binaria, esquerda, direita);
                    if (comum == TipoSemantico.Basico.ERRO) {
                        return TipoSemantico.Basico.ERRO;
                    }
                    if (comum != null) {
                        return TipoSemantico.Basico.BOOL;
                    }
                }
            }
            if (List.of("EQ", "NEQ").contains(operador)) {
                if (ambosNumericos) {
                    TipoSemantico comum = this.unificar(binaria, esquerda, direita);
                    if (comum == TipoSemantico.Basico.ERRO) {
                        return TipoSemantico.Basico.ERRO;
                    }
                    if (comum != null) {
                        return TipoSemantico.Basico.BOOL;
                    }
                }
                if (esquerda.equals(direita) && this.comparavel(esquerda)) {
                    return TipoSemantico.Basico.BOOL;
                }
            }
            if (List.of("AND", "OR").contains(operador)
                    && esquerda == TipoSemantico.Basico.BOOL && direita == TipoSemantico.Basico.BOOL) {
                return TipoSemantico.Basico.BOOL;
            }
            return this.erro(binaria,
                    "Operador " + operador + " incompatível com " + esquerda + " e " + direita);
        }

        private boolean comparavel(TipoSemantico tipo) {
            return tipo == TipoSemantico.Basico.BOOL || tipo == TipoSemantico.Basico.LEVEL
                    || tipo == TipoSemantico.Basico.TIME || tipo == TipoSemantico.Basico.TEXT;
        }

        private TipoSemantico chamada(AST.Chamada chamada, boolean exigeValor) {
            List<AST.Expressao> argumentos = chamada.argumentos();
            List<TipoSemantico> recebidos = new ArrayList<TipoSemantico>();
            for (AST.Expressao argumento : argumentos) {
                recebidos.add(this.tipoDe(argumento));
            }
            Optional<Simbolo> vinculo = this.nomes.simboloDe(chamada);
            if (vinculo.isEmpty() || !vinculo.get().chamavel()) {
                return this.erro(chamada, "Chamada sem vínculo com uma rotina: " + chamada.nome());
            }
            Simbolo assinatura = vinculo.get();
            List<TipoSemantico> esperados = assinatura.parametros();
            boolean invalida = recebidos.size() != esperados.size();
            if (invalida) {
                this.erro(chamada, "Chamada de " + chamada.nome()
                        + " espera " + esperados.size()
                        + " argumento(s), recebeu " + recebidos.size());
            }
            int pares = Math.min(esperados.size(), recebidos.size());
            for (int i = 0; i < pares; i++) {
                AST.Expressao argumento = argumentos.get(i);
                if (!this.compativel(esperados.get(i), recebidos.get(i), argumento, argumento)) {
                    invalida = true;
                }
            }
            if (exigeValor && assinatura.tipo() == TipoSemantico.Basico.VOID) {
                return this.erro(chamada, "Procedimento " + chamada.nome() + " não produz valor.");
            }
            return invalida ? TipoSemantico.Basico.ERRO : assinatura.tipo();
        }

        private TipoSemantico conversao(AST.Conversao conversao) {
            TipoSemantico origem = this.tipoDe(conversao.valor());
            TipoSemantico resultado = switch (conversao.tipo()) {
                case "INT_TYPE" -> this.larguraOuErro(conversao.largura(),
                        TipoSemantico.LARGURA_INT_PADRAO, conversao, false);
                case "BYTE_TYPE" -> this.larguraOuErro(conversao.largura(),
                        TipoSemantico.LARGURA_BYTE_PADRAO, conversao, true);
                case "FLOAT" -> TipoSemantico.Basico.FLOAT;
                default -> this.erro(conversao, "Conversão desconhecida: " + conversao.tipo());
            };
            if (origem == TipoSemantico.Basico.ERRO) {
                return TipoSemantico.Basico.ERRO;
            }
            boolean origemValida = this.numerico(origem) || origem == TipoSemantico.Basico.BOOL
                    || origem == TipoSemantico.Basico.LEVEL;
            if (!origemValida) {
                return this.erro(conversao, "Conversão inválida a partir de " + origem);
            }
            return resultado;
        }

        private TipoSemantico larguraOuErro(Optional<String> texto, int padrao, AST.No no, boolean octeto) {
            int largura = padrao;
            if (texto.isPresent()) {
                try {
                    largura = Integer.parseInt(texto.get());
                    if (largura < 1 || largura > 64) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException e) {
                    return this.erro(no, "Largura inválida: " + texto.get());
                }
            }
            return octeto ? new TipoSemantico.Octeto(largura) : new TipoSemantico.Inteiro(largura);
        }

        private TipoSemantico operacaoBit(AST.OperacaoBit operacao) {
            TipoSemantico resultado = this.larguraOuErro(Optional.of(operacao.largura()), 0, operacao,
                    false);
            boolean falhou = resultado == TipoSemantico.Basico.ERRO;
            TipoSemantico primeiro = null;
            for (AST.Expressao operando : operacao.operandos()) {
                TipoSemantico tipo = this.tipoDe(operando);
                if (primeiro == null) {
                    primeiro = tipo;
                }
                if (tipo == TipoSemantico.Basico.ERRO) {
                    falhou = true;
                } else if (!this.inteiro(tipo)) {
                    this.erro(operando, "Operação bit a bit exige inteiro, recebeu " + tipo);
                    falhou = true;
                }
            }
            if (falhou) {
                return TipoSemantico.Basico.ERRO;
            }
            int largura = ((TipoSemantico.Inteiro) resultado).largura();
            return primeiro instanceof TipoSemantico.Octeto
                    ? new TipoSemantico.Octeto(largura) : new TipoSemantico.Inteiro(largura);
        }

        private TipoSemantico leituraPino(AST.LeituraPino leitura) {
            Optional<Simbolo> recurso = this.nomes.simboloDe(leitura);
            if (recurso.isEmpty() || !recurso.get().recurso()) {
                return this.erro(leitura, "Leitura sem vínculo com um recurso: " + leitura.recurso());
            }
            String modo = this.modoDe(recurso.get());
            if (leitura.operacao().equals("DIGITAL_READ")) {
                if (modo.equals("INPUT") || modo.equals("INPUT_PULLUP")) {
                    return TipoSemantico.Basico.LEVEL;
                }
                return this.erro(leitura, "digitalRead exige recurso de entrada digital: " + leitura.recurso());
            }
            if (modo.equals("ANALOG_INPUT")) {
                return new TipoSemantico.Inteiro(TipoSemantico.LARGURA_LEITURA_ANALOGICA);
            }
            return this.erro(leitura, "analogRead exige recurso ANALOG_INPUT: " + leitura.recurso());
        }
    }
}
