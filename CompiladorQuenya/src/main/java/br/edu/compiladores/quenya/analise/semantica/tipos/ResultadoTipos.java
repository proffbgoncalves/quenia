package br.edu.compiladores.quenya.analise.semantica.tipos;

import br.edu.compiladores.quenya.analise.semantica.tipo.TipoSemantico;
import br.edu.compiladores.quenya.ast.AST;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class ResultadoTipos {

    public record Problema(AST.No no, String mensagem) {

        public String formatado() {
            return this.no.pos().linha() + ":" + this.no.pos().coluna() + " - " + this.mensagem;
        }
    }

    private final Map<AST.Expressao, TipoSemantico> tipos;
    private final Map<AST.Expressao, TipoSemantico> conversoes;
    private final Set<AST.No> limitesDinamicos;
    private final List<Problema> problemas;

    public ResultadoTipos(Map<AST.Expressao, TipoSemantico> tipos,
            Map<AST.Expressao, TipoSemantico> conversoes,
            Set<AST.No> limitesDinamicos,
            List<Problema> problemas) {
        this.tipos = Collections.unmodifiableMap(tipos);
        this.conversoes = Collections.unmodifiableMap(conversoes);
        this.limitesDinamicos = Collections.newSetFromMap(new IdentityHashMap<>());
        this.limitesDinamicos.addAll(limitesDinamicos);
        this.problemas = List.copyOf(problemas);
    }

    public Optional<TipoSemantico> tipoDe(AST.Expressao expressao) {
        return Optional.ofNullable(this.tipos.get(expressao));
    }

    public Optional<TipoSemantico> conversaoDe(AST.Expressao expressao) {
        return Optional.ofNullable(this.conversoes.get(expressao));
    }

    
    public boolean exigeVerificacaoDeLimites(AST.No no) {
        return this.limitesDinamicos.contains(no);
    }

    public List<Problema> problemas() {
        return this.problemas;
    }

    public boolean semErrosNestaEtapa() {
        return this.problemas.isEmpty();
    }
}
