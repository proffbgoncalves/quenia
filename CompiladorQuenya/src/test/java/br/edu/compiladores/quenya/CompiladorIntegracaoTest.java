package br.edu.compiladores.quenya;

import br.edu.compiladores.quenya.analise.semantica.nomes.ResolvedorNomes;
import br.edu.compiladores.quenya.analise.semantica.nomes.ResultadoNomes;
import br.edu.compiladores.quenya.analise.semantica.tipos.ResultadoTipos;
import br.edu.compiladores.quenya.analise.semantica.tipos.VerificadorTipos;
import br.edu.compiladores.quenya.ast.AST;
import br.edu.compiladores.quenya.ast.ASTBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompiladorIntegracaoTest {

    private record ResultadoSintaxe(QuenyaParser.ProgramaContext arvore, List<String> erros) { }

    private static ResultadoSintaxe analisarSintaxe(String codigo) {
        List<String> erros = new ArrayList<>();
        BaseErrorListener listener = new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> r, Object s, int linha, int coluna,
                    String msg, RecognitionException e) {
                erros.add(linha + ":" + coluna + " " + msg);
            }
        };
        QuenyaLexer lexer = new QuenyaLexer(CharStreams.fromString(codigo));
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        QuenyaParser parser = new QuenyaParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(listener);
        return new ResultadoSintaxe(parser.programa(), erros);
    }

    // Etapa 1: análise léxica

    @Test
    void etapa1ReconheceTokensValidos() {
        QuenyaLexer lexer = new QuenyaLexer(CharStreams.fromString("tamna {} yesta {} carda {}"));
        List<? extends Token> tokens = lexer.getAllTokens();
        assertFalse(tokens.isEmpty());
        assertEquals("tamna", tokens.get(0).getText());
    }

    @Test
    void etapa1AcusaCaractereInvalido() {
        ResultadoSintaxe res = analisarSintaxe("tamna {} yesta {} carda { @ }");
        assertFalse(res.erros().isEmpty());
    }

    // Etapa 2: análise sintática

    @Test
    void etapa2AceitaExemplosDoRepositorio() throws IOException {
        for (String exemplo : List.of("exemplos/ast/precedencia.qya", "exemplos/ast/laco.qya", "exemplos/ast/funcao.qya")) {
            String codigo = Files.readString(Path.of(exemplo), StandardCharsets.UTF_8);
            ResultadoSintaxe res = analisarSintaxe(codigo);
            assertTrue(res.erros().isEmpty(), "Erro sintático em " + exemplo + ": " + res.erros());
        }
    }

    @Test
    void etapa2AcusaErroDeSintaxe() {
        ResultadoSintaxe res = analisarSintaxe("tamna {} yesta { carda {}");
        assertFalse(res.erros().isEmpty());
    }

    // Etapa 3: construção da AST

    @Test
    void etapa3ConstroiAstDePrecedencia() throws IOException {
        String codigo = Files.readString(Path.of("exemplos/ast/precedencia.qya"), StandardCharsets.UTF_8);
        ResultadoSintaxe res = analisarSintaxe(codigo);
        assertTrue(res.erros().isEmpty());
        AST.No raiz = new ASTBuilder().visit(res.arvore());
        AST.Programa programa = assertInstanceOf(AST.Programa.class, raiz);
        assertNotNull(programa.setup());
        assertEquals(1, programa.loop().comandos().size());
    }

    // Etapa 4: pipeline completo (léxico -> sintático -> AST -> semântica)

    @Test
    void etapa4ValidaExemplosDePontaAPonta() throws IOException {
        for (String exemplo : List.of("exemplos/ast/precedencia.qya", "exemplos/ast/laco.qya", "exemplos/ast/funcao.qya")) {
            String codigo = Files.readString(Path.of(exemplo), StandardCharsets.UTF_8);
            ResultadoSintaxe res = analisarSintaxe(codigo);
            assertTrue(res.erros().isEmpty(), "Erro sintático em " + exemplo);
            AST.Programa programa = (AST.Programa) new ASTBuilder().visit(res.arvore());
            ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
            assertTrue(nomes.semErrosDeNomes(), "Erro de nomes em " + exemplo + ": " + nomes.problemas());
            ResultadoTipos tipos = new VerificadorTipos().analisar(programa, nomes);
            assertTrue(tipos.semErrosNestaEtapa(), "Erro de tipos em " + exemplo + ": " + tipos.problemas());
        }
    }

    @Test
    void etapa4DetectaVariavelNaoDeclaradaDePontaAPonta() {
        String codigo = """
                tamna {}
                yesta {}
                carda {
                    x = 10;
                }
                """;
        ResultadoSintaxe res = analisarSintaxe(codigo);
        assertTrue(res.erros().isEmpty());
        AST.Programa programa = (AST.Programa) new ASTBuilder().visit(res.arvore());
        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
        assertFalse(nomes.semErrosDeNomes());
    }

    @Test
    void etapa4ValidaExemplosSemanticosEmDisco() throws IOException {
        List<String> validos = List.of(
                "exemplos/semantica/validos/constante_e_escopo.qya",
                "exemplos/semantica/validos/funcao_e_laco.qya");
        for (String caminho : validos) {
            String codigo = Files.readString(Path.of(caminho), StandardCharsets.UTF_8);
            ResultadoSintaxe res = analisarSintaxe(codigo);
            assertTrue(res.erros().isEmpty(), "Erro sintático em " + caminho + ": " + res.erros());
            AST.Programa programa = (AST.Programa) new ASTBuilder().visit(res.arvore());
            ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
            assertTrue(nomes.semErrosDeNomes(), "Erro de nomes em " + caminho + ": " + nomes.problemas());
            ResultadoTipos tipos = new VerificadorTipos().analisar(programa, nomes);
            assertTrue(tipos.semErrosNestaEtapa(), "Erro de tipos em " + caminho + ": " + tipos.problemas());
        }

        List<String> invalidos = List.of(
                "exemplos/semantica/erros/nao_declarado.qya",
                "exemplos/semantica/erros/escrita_constante.qya",
                "exemplos/semantica/erros/tipo_incompativel.qya",
                "exemplos/semantica/erros/hauta_fora_laco.qya",
                "exemplos/semantica/erros/retorno_ausente.qya");
        for (String caminho : invalidos) {
            String codigo = Files.readString(Path.of(caminho), StandardCharsets.UTF_8);
            ResultadoSintaxe res = analisarSintaxe(codigo);
            assertTrue(res.erros().isEmpty(), "Erro sintático inesperado em " + caminho + ": " + res.erros());
            AST.Programa programa = (AST.Programa) new ASTBuilder().visit(res.arvore());
            ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
            boolean temErroSemantico = !nomes.semErrosDeNomes()
                    || !new VerificadorTipos().analisar(programa, nomes).semErrosNestaEtapa();
            assertTrue(temErroSemantico, "Esperava erro semântico em " + caminho);
        }
    }
}
