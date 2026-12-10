package br.edu.compiladores.quenya;

import br.edu.compiladores.quenya.ast.AST;
import br.edu.compiladores.quenya.ast.ASTBuilder;
import br.edu.compiladores.quenya.ast.ASTPrinter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

public class Main {

    public static void main(String[] args) throws IOException {
        InputStream stream = args.length > 0
                ? Files.newInputStream(Path.of(args[0]))
                : Main.class.getResourceAsStream("/avaliacao_aluno.qya");
        if (stream == null) {
            throw new IllegalStateException("Arquivo .qya nao encontrado.");
        }

        CharStream input = CharStreams.fromStream(stream, StandardCharsets.UTF_8);
        QuenyaLexer lexer = new QuenyaLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        QuenyaParser parser = new QuenyaParser(tokens);

        QuenyaParser.ProgramaContext arvore = parser.programa();
        if (parser.getNumberOfSyntaxErrors() > 0) {
            return;
        }

        AST.Programa programa = (AST.Programa) new ASTBuilder().visit(arvore);
        ASTPrinter.imprimir(programa);
    }
}
