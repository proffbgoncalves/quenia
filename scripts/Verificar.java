// Verificação local (Linux, macOS e Windows): java scripts/Verificar.java
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Verificar {

    static final Path PROJETO = Path.of("CompiladorQuenya");
    static final boolean WINDOWS = System.getProperty("os.name").startsWith("Windows");

    public static void main(String[] args) throws Exception {
        if (!Files.isDirectory(PROJETO)) falhar("rode a partir da raiz do repositório");

        System.out.println("== compilando");
        if (executar(maven("-B", "-q", "clean", "package")).codigo() != 0) falhar("o build do Maven falhou");

        Path m2 = Path.of(System.getenv().getOrDefault("M2", System.getProperty("user.home") + "/.m2/repository"));
        String classpath = "target/classes" + File.pathSeparator
                + m2.resolve("org/antlr/antlr4-runtime/4.13.1/antlr4-runtime-4.13.1.jar");
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();

        List<String> programas = new ArrayList<>();
        programas.add("src/main/resources/avaliacao_aluno.qya");
        try (Stream<Path> exemplos = Files.list(PROJETO.resolve("exemplos/ast"))) {
            exemplos.filter(p -> p.toString().endsWith(".qya")).sorted()
                    .forEach(p -> programas.add(PROJETO.relativize(p).toString()));
        }
        for (String programa : programas) {
            System.out.println("== " + programa);
            Resultado r = executar(List.of(java, "-cp", classpath, "br.edu.compiladores.quenya.Main", programa));
            if (r.codigo() != 0 || !r.saida().startsWith("Programa @")) falhar("sem AST para " + programa);
        }
        System.out.println("OK: tudo verificado");
    }

    record Resultado(int codigo, String saida) {}

    static Resultado executar(List<String> comando) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(comando).directory(PROJETO.toFile())
                .redirectError(ProcessBuilder.Redirect.INHERIT);
        pb.environment().putIfAbsent("JAVA_HOME", System.getProperty("java.home"));
        Process p = pb.start();
        String saida = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int codigo = p.waitFor();
        if (codigo != 0) System.out.print(saida);
        return new Resultado(codigo, saida);
    }

    // Ordem: variável MVN, PATH e o Maven que vem com o NetBeans.
    static List<String> maven(String... argumentos) throws IOException {
        String nome = WINDOWS ? "mvn.cmd" : "mvn";
        List<Path> candidatos = new ArrayList<>();
        String informado = System.getenv("MVN");
        if (informado != null) candidatos.add(Path.of(informado));
        for (String pasta : System.getenv().getOrDefault("PATH", "").split(File.pathSeparator)) {
            if (!pasta.isBlank()) candidatos.add(Path.of(pasta, nome));
        }
        candidatos.add(Path.of("/Applications/Apache NetBeans.app/Contents/Resources/netbeans/java/maven/bin/mvn"));
        for (String raiz : List.of("C:/Program Files", "/var/lib/flatpak/app/org.apache.netbeans")) {
            candidatos.addAll(procurar(Path.of(raiz), nome));
        }
        Path mvn = candidatos.stream().filter(Files::isRegularFile).findFirst().orElse(null);
        if (mvn == null) falhar("Maven não encontrado; defina a variável MVN com o caminho do " + nome);

        List<String> comando = new ArrayList<>();
        if (!WINDOWS && !Files.isExecutable(mvn)) comando.add("sh");
        comando.add(mvn.toAbsolutePath().toString());
        comando.addAll(List.of(argumentos));
        return comando;
    }

    static List<Path> procurar(Path raiz, String nome) throws IOException {
        List<Path> achados = new ArrayList<>();
        if (!Files.isDirectory(raiz)) return achados;
        try (Stream<Path> pastas = Files.list(raiz)) {
            for (Path pasta : pastas.toList()) {
                if (pasta.getFileName().toString().contains("NetBeans")) {
                    achados.add(pasta.resolve("netbeans/java/maven/bin/" + nome));
                }
                Path estavel = pasta.resolve("stable");
                if (Files.isDirectory(estavel)) {
                    try (Stream<Path> versoes = Files.list(estavel)) {
                        versoes.forEach(v -> achados.add(v.resolve("files/netbeans/java/maven/bin/" + nome)));
                    }
                }
            }
        }
        return achados;
    }

    static void falhar(String motivo) {
        System.out.println("FALHOU: " + motivo);
        System.exit(1);
    }
}
