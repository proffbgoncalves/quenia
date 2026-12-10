// Árvore do parser em janela (Linux, macOS e Windows): java scripts/Arvore.java [arquivo.qya]
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Arvore {

    public static void main(String[] args) throws Exception {
        Path projeto = Path.of("CompiladorQuenya");
        Path arquivo = Path.of(args.length > 0 ? args[0] : "CompiladorQuenya/src/main/resources/avaliacao_aluno.qya")
                .toAbsolutePath();
        if (!Files.isRegularFile(arquivo)) falhar("arquivo não encontrado: " + arquivo);
        if (!Files.isDirectory(projeto.resolve("target/classes/br"))) {
            falhar("compile antes, a partir da raiz: java scripts/Verificar.java");
        }

        Path m2 = Path.of(System.getenv().getOrDefault("M2", System.getProperty("user.home") + "/.m2/repository"));
        List<String> classpath = new ArrayList<>();
        classpath.add("target/classes");
        for (String artefato : List.of("org/antlr/antlr4/4.13.1", "org/antlr/antlr4-runtime/4.13.1",
                "org/abego/treelayout/org.abego.treelayout.core", "org/antlr/ST4", "org/antlr/antlr-runtime")) {
            try (Stream<Path> jars = Files.walk(m2.resolve(artefato))) {
                jars.filter(p -> p.toString().endsWith(".jar")).forEach(p -> classpath.add(p.toString()));
            }
        }

        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        System.exit(new ProcessBuilder(java, "-cp", String.join(File.pathSeparator, classpath),
                "org.antlr.v4.gui.TestRig", "br.edu.compiladores.quenya.Quenya", "programa",
                "-encoding", "utf-8", "-gui", arquivo.toString())
                .directory(projeto.toFile()).inheritIO().start().waitFor());
    }

    static void falhar(String motivo) {
        System.out.println("FALHOU: " + motivo);
        System.exit(1);
    }
}
