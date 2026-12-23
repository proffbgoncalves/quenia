package br.edu.compiladores.quenya.analise.semantica.nomes;

import br.edu.compiladores.quenya.analise.semantica.simbolo.Simbolo;
import br.edu.compiladores.quenya.ast.AST;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ResultadoNomes {

    public record Problema(AST.No no, String mensagem) {

        public String formatado() {
            return this.no.pos().linha() + ":" + this.no.pos().coluna() + " - " + this.mensagem;
        }
    }

    private final Map<AST.No, Simbolo> vinculos;
    private final List<Problema> problemas;

    public ResultadoNomes(Map<AST.No, Simbolo> vinculos, List<Problema> problemas) {
        this.vinculos = Collections.unmodifiableMap(vinculos);
        this.problemas = List.copyOf(problemas);
    }

    public Optional<Simbolo> simboloDe(AST.No no) {
        return Optional.ofNullable(vinculos.get(no));
    }

    public List<Problema> problemas() {
        return this.problemas;
    }

    public boolean semErrosDeNomes() {
        return this.problemas.isEmpty();
    }
}
