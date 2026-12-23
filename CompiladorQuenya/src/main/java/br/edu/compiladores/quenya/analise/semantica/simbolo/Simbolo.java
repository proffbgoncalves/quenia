package br.edu.compiladores.quenya.analise.semantica.simbolo;

import br.edu.compiladores.quenya.analise.semantica.tipo.TipoSemantico;
import br.edu.compiladores.quenya.ast.AST;
import java.util.List;

public record Simbolo(String nome, Categoria categoria, TipoSemantico tipo,
        List<TipoSemantico> parametros, AST.No declaracao) {

    public enum Categoria { VARIAVEL, CONSTANTE, PARAMETRO, FUNCAO, PROCEDIMENTO, RECURSO }

    public Simbolo {
        parametros = List.copyOf(parametros);
    }

    public boolean gravavel() {
        return categoria == Categoria.VARIAVEL || categoria == Categoria.PARAMETRO;
    }

    public boolean chamavel() {
        return categoria == Categoria.FUNCAO || categoria == Categoria.PROCEDIMENTO;
    }

    public boolean valor() {
        return gravavel() || categoria == Categoria.CONSTANTE;
    }

    public boolean recurso() {
        return categoria == Categoria.RECURSO;
    }
}
