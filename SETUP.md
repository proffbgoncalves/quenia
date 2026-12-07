# Setup

Requisitos: JDK 21, Maven 3.9 (ou NetBeans) e Git.

```bash
git clone https://github.com/proffbgoncalves/quenia.git
cd quenia/CompiladorQuenya
mvn clean package
```

No NetBeans: abrir a pasta `CompiladorQuenya`, Clean and Build e depois Run File em `Main.java`. O Run do projeto executa o `CompiladorQuenya.java`, que é o teste do léxico.

## Verificação local

Não há CI: o autor roda a verificação na própria máquina antes de abrir o pull request. Na raiz do repositório:

```bash
java scripts/Verificar.java
```

O mesmo comando vale em Linux, macOS e Windows 11. Ele compila o projeto e confere que o programa de avaliação e os exemplos geram AST. Termina em `OK: tudo verificado`; qualquer `FALHOU` impede o PR. Sem `mvn` no PATH, procura o Maven do NetBeans; se não achar, defina a variável de ambiente `MVN` com o caminho dele.

## Ver a árvore do parser

Depois de compilar, na raiz do repositório:

```bash
java scripts/Arvore.java
java scripts/Arvore.java CompiladorQuenya/exemplos/ast/precedencia.qya
```

Abre a janela do ANTLR, com botões para exportar em PNG ou SVG. Sem argumento usa o `avaliacao_aluno.qya`.
