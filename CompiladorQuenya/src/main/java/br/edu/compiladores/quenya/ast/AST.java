package br.edu.compiladores.quenya.ast;

import java.util.List;
import java.util.Optional;

public abstract class AST {

    public record Posicao(int linha, int coluna) {}

    public interface No { Posicao pos(); }
    public interface Expressao extends No {}
    public interface Comando extends No {}
    public interface Declaracao extends No {}

    public record Programa(Posicao pos, List<Recurso> recursos, List<Declaracao> globais,
            List<Funcao> funcoes, Bloco setup, Bloco loop) implements No {
        public Programa {
            recursos = List.copyOf(recursos);
            globais = List.copyOf(globais);
            funcoes = List.copyOf(funcoes);
        }
    }

    public record Recurso(Posicao pos, String modo, String nome, String tipoPino, String pino,
            Optional<Expressao> inicial) implements Declaracao {}
    public record Variavel(Posicao pos, boolean constante, Tipo tipo, String nome,
            Optional<Expressao> inicializador) implements Declaracao, Comando {}
    public record Funcao(Posicao pos, Tipo retorno, String nome, List<Parametro> parametros,
            Bloco corpo) implements Declaracao {
        public Funcao {
            parametros = List.copyOf(parametros);
        }
    }
    public record Parametro(Posicao pos, Tipo tipo, String nome) implements No {}
    public record Tipo(Posicao pos, String nome, Optional<String> largura,
            Optional<String> tamanho) implements No {}

    public record Bloco(Posicao pos, List<Comando> comandos) implements Comando {
        public Bloco {
            comandos = List.copyOf(comandos);
        }
    }
    public record Atribuicao(Posicao pos, String alvo, Optional<Expressao> indice,
            Expressao valor) implements Comando {}
    public record Acao(Posicao pos, String operacao, List<Expressao> argumentos,
            Optional<String> recurso) implements Comando {
        public Acao {
            argumentos = List.copyOf(argumentos);
        }
    }
    public record ChamadaComando(Posicao pos, Chamada chamada) implements Comando {}
    public record InicioSerial(Posicao pos, Expressao velocidade) implements Comando {}
    public record Se(Posicao pos, Expressao condicao, Bloco entao,
            Optional<Bloco> senao) implements Comando {}
    public record SeLeitura(Posicao pos, String variavel, Bloco entao,
            Optional<Bloco> senao) implements Comando {}
    public record Escolha(Posicao pos, Expressao seletor, List<Caso> casos,
            Optional<Bloco> padrao) implements Comando {
        public Escolha {
            casos = List.copyOf(casos);
        }
    }
    public record Caso(Posicao pos, Expressao valor, Bloco corpo) implements No {}
    public record Enquanto(Posicao pos, Expressao condicao, Bloco corpo) implements Comando {}
    public record FacaEnquanto(Posicao pos, Bloco corpo, Expressao condicao) implements Comando {}
    public record Para(Posicao pos, Optional<Comando> inicio, Optional<Expressao> condicao,
            Optional<Comando> atualizacao, Bloco corpo) implements Comando {}
    public record Repita(Posicao pos, Expressao vezes, Bloco corpo) implements Comando {}
    public record Pare(Posicao pos) implements Comando {}
    public record Continue(Posicao pos) implements Comando {}
    public record Retorno(Posicao pos, Optional<Expressao> valor) implements Comando {}

    public record Literal(Posicao pos, String categoria, String lexema) implements Expressao {}
    public record Nome(Posicao pos, String texto) implements Expressao {}
    public record Indice(Posicao pos, String vetor, Expressao indice) implements Expressao {}
    public record Vetor(Posicao pos, List<Expressao> elementos) implements Expressao {
        public Vetor {
            elementos = List.copyOf(elementos);
        }
    }
    public record Unaria(Posicao pos, String operador, Expressao operando) implements Expressao {}
    public record Binaria(Posicao pos, String operador, Expressao esquerda,
            Expressao direita) implements Expressao {}
    public record Chamada(Posicao pos, String nome, List<Expressao> argumentos) implements Expressao {
        public Chamada {
            argumentos = List.copyOf(argumentos);
        }
    }
    public record Conversao(Posicao pos, String tipo, Optional<String> largura,
            Expressao valor) implements Expressao {}
    public record OperacaoBit(Posicao pos, String operador, String largura,
            List<Expressao> operandos) implements Expressao {
        public OperacaoBit {
            operandos = List.copyOf(operandos);
        }
    }
    public record Tempo(Posicao pos, String primeiro, String segundo) implements Expressao {}
    public record LeituraPino(Posicao pos, String operacao, String recurso) implements Expressao {}
}
