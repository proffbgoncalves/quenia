package br.edu.compiladores.quenya.analise.semantica.tipo;

public interface TipoSemantico {

    int LARGURA_INT_PADRAO = 16;
    int LARGURA_BYTE_PADRAO = 8;
    int LARGURA_LEITURA_ANALOGICA = 10;

    enum Basico implements TipoSemantico {
        NUMERAL, FLOAT, BOOL, LEVEL, TIME, TEXT, OPTIONAL_BYTE, VOID, ERRO
    }

    record Inteiro(int largura) implements TipoSemantico {
        @Override
        public String toString() {
            return "INT<" + this.largura + ">";
        }
    }

    record Octeto(int largura) implements TipoSemantico {
        @Override
        public String toString() {
            return "BYTE<" + this.largura + ">";
        }
    }

    record Vetor(TipoSemantico elemento, int tamanho) implements TipoSemantico {
        @Override
        public String toString() {
            return "[" + this.elemento + "; " + this.tamanho + "]";
        }
    }
}
