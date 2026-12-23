package br.edu.compiladores.quenya;

import br.edu.compiladores.quenya.analise.semantica.nomes.ResolvedorNomes;
import br.edu.compiladores.quenya.analise.semantica.nomes.ResultadoNomes;
import br.edu.compiladores.quenya.analise.semantica.tipos.ResultadoTipos;
import br.edu.compiladores.quenya.analise.semantica.tipos.VerificadorTipos;
import br.edu.compiladores.quenya.ast.AST;
import br.edu.compiladores.quenya.ast.ASTBuilder;
import br.edu.compiladores.quenya.ast.ASTPrinter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class Main {

    
    private static final class ContadorDeErros extends BaseErrorListener {

        private int total;

        @Override
        public void syntaxError(Recognizer<?, ?> origem, Object simbolo, int linha, int coluna,
                String mensagem, RecognitionException excecao) {
            this.total++;
            System.err.println("Erro de sintaxe " + linha + ":" + coluna + " - " + mensagem);
        }
    }

    public static void main(String[] args) throws IOException {
        boolean mostrarAst = args.length > 1 && args[1].equals("--ast");
        CharStream input;
        try (InputStream stream = args.length > 0
                ? Files.newInputStream(Path.of(args[0]))
                : Main.class.getResourceAsStream("/avaliacao_aluno.qya")) {
            if (stream == null) {
                throw new IllegalStateException("Arquivo .qya nao encontrado.");
            }
            input = CharStreams.fromStream(stream, StandardCharsets.UTF_8);
        }

        ContadorDeErros erros = new ContadorDeErros();
        QuenyaLexer lexer = new QuenyaLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(erros);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        QuenyaParser parser = new QuenyaParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(erros);

        QuenyaParser.ProgramaContext arvore = parser.programa();
        if (erros.total > 0) {
            System.exit(1);
        }

        AST.Programa programa = (AST.Programa) new ASTBuilder().visit(arvore);
        if (mostrarAst) {
            ASTPrinter.imprimir(programa);
        }

        // Passada 1: nomes
        ResultadoNomes nomes = new ResolvedorNomes().analisar(programa);
        if (!nomes.semErrosDeNomes()) {
            nomes.problemas().forEach(p -> System.err.println("Erro semântico (nomes) " + p.formatado()));
            System.exit(1);
        }

        // Passada 2: tipos (só roda se não houve erro de nomes)
        ResultadoTipos tipos = new VerificadorTipos().analisar(programa, nomes);
        if (!tipos.semErrosNestaEtapa()) {
            tipos.problemas().forEach(p -> System.err.println("Erro semântico (tipos) " + p.formatado()));
            System.exit(1);
        }

        System.out.println("Análise semântica concluída sem erros.");
    }
}
