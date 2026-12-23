package br.edu.compiladores.quenya.analise.semantica;

import br.edu.compiladores.quenya.ast.AST;
import java.util.List;
import java.util.Optional;


public final class Arvores {

    public static final AST.Posicao P = new AST.Posicao(1, 0);

    private Arvores() {
    }

    public static AST.Tipo tipo(String nome) {
        return new AST.Tipo(P, nome, Optional.empty(), Optional.empty());
    }

    public static AST.Tipo tipo(String nome, String largura) {
        return new AST.Tipo(P, nome, Optional.of(largura), Optional.empty());
    }

    public static AST.Tipo vetorDe(String nome, String largura, String tamanho) {
        return new AST.Tipo(P, nome, Optional.ofNullable(largura), Optional.of(tamanho));
    }

    public static AST.Literal inteiro(String valor) {
        return new AST.Literal(P, "INT_LITERAL", valor);
    }

    public static AST.Literal decimal(String valor) {
        return new AST.Literal(P, "FLOAT_LITERAL", valor);
    }

    public static AST.Literal verdadeiro() {
        return new AST.Literal(P, "TRUE", "true");
    }

    public static AST.Literal alto() {
        return new AST.Literal(P, "HIGH", "high");
    }

    public static AST.Literal texto(String valor) {
        return new AST.Literal(P, "STRING_LITERAL", "\"" + valor + "\"");
    }

    public static AST.Nome nome(String texto) {
        return new AST.Nome(P, texto);
    }

    public static AST.Binaria binaria(String operador, AST.Expressao e, AST.Expressao d) {
        return new AST.Binaria(P, operador, e, d);
    }

    public static AST.Unaria unaria(String operador, AST.Expressao e) {
        return new AST.Unaria(P, operador, e);
    }

    public static AST.Variavel variavel(String tipoNome, String largura, String nome, AST.Expressao inicial) {
        AST.Tipo tipo = largura == null ? tipo(tipoNome) : tipo(tipoNome, largura);
        return new AST.Variavel(P, false, tipo, nome, Optional.ofNullable(inicial));
    }

    public static AST.Variavel variavel(AST.Tipo tipo, String nome, AST.Expressao inicial) {
        return new AST.Variavel(P, false, tipo, nome, Optional.ofNullable(inicial));
    }

    public static AST.Variavel constante(AST.Tipo tipo, String nome, AST.Expressao inicial) {
        return new AST.Variavel(P, true, tipo, nome, Optional.ofNullable(inicial));
    }

    public static AST.Atribuicao atribuicao(String alvo, AST.Expressao valor) {
        return new AST.Atribuicao(P, alvo, Optional.empty(), valor);
    }

    public static AST.Atribuicao atribuicao(String alvo, AST.Expressao indice, AST.Expressao valor) {
        return new AST.Atribuicao(P, alvo, Optional.of(indice), valor);
    }

    public static AST.Acao imprimir(AST.Expressao valor) {
        return new AST.Acao(P, "SERIAL_PRINT", List.of(valor), Optional.empty());
    }

    public static AST.Acao acaoComRecurso(String operacao, AST.Expressao valor, String recurso) {
        return new AST.Acao(P, operacao, List.of(valor), Optional.of(recurso));
    }

    public static AST.Recurso recurso(String modo, String nome, String tipoPino, String pino) {
        return new AST.Recurso(P, modo, nome, tipoPino, pino, Optional.empty());
    }

    public static AST.Bloco bloco(AST.Comando... comandos) {
        return new AST.Bloco(P, List.of(comandos));
    }

    public static AST.Parametro parametro(AST.Tipo tipo, String nome) {
        return new AST.Parametro(P, tipo, nome);
    }

    public static AST.Funcao funcao(AST.Tipo retorno, String nome, List<AST.Parametro> parametros,
            AST.Bloco corpo) {
        return new AST.Funcao(P, retorno, nome, parametros, corpo);
    }

    public static AST.Chamada chamada(String nome, AST.Expressao... argumentos) {
        return new AST.Chamada(P, nome, List.of(argumentos));
    }

    public static AST.Retorno retorno(AST.Expressao valor) {
        return new AST.Retorno(P, Optional.ofNullable(valor));
    }

    public static AST.Programa programa(List<AST.Recurso> recursos, List<AST.Declaracao> globais,
            List<AST.Funcao> funcoes, AST.Bloco setup, AST.Bloco loop) {
        return new AST.Programa(P, recursos, globais, funcoes, setup, loop);
    }

    
    public static AST.Programa comSetup(AST.Comando... comandos) {
        return programa(List.of(), List.of(), List.of(), bloco(comandos), bloco());
    }
}
