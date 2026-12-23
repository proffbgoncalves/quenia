# Changelog

Formato [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/); uma versão `v0.N.0` por etapa.

### Adicionado
- Etapa 4: análise semântica em duas passadas (`tipo`, `simbolo`, `escopo`, `nomes` e `tipos`).
- Testes unitários em JUnit 5 para resolução de nomes (16 testes) e verificação de tipos (53 testes).
- Etapa 3: nós da AST com posição, `ASTBuilder` e `ASTPrinter`.
...

### Alterado
- `Main.java`: integração das passadas de análise semântica, `ContadorDeErros` e flag opcional `--ast`.
- Java 21 e geração de visitors no `pom.xml`.

### Adicionado
- Etapa 3: nós da AST com posição, `ASTBuilder` e `ASTPrinter`.
- `Main` aceita o caminho de um arquivo `.qya` como argumento.
- Exemplos em `CompiladorQuenya/exemplos/ast/` e nota da etapa 3 com evidências.
- `scripts/Verificar.java`: verificação local, sem CI.
- `scripts/Arvore.java`: árvore do parser em janela.
- Notas por etapa, registro de uso de IA, templates e arquivos padrão do repositório.

### Alterado
- Java 21 e geração de visitors no `pom.xml`.

## [0.2.0] - 2026-11-24

### Adicionado
- Etapa 2: `QuenyaParser.g4` e `avaliacao_aluno.qya` (PR #4).

## [0.1.0] - 2026-11-13

### Adicionado
- Etapa 1: `QuenyaLexer.g4` e driver de teste do léxico (PR #3).
