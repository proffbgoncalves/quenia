# Changelog

Formato [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/); uma versão `v0.N.0` por etapa.

## [0.4.0] - 2026-12-23

### Adicionado
- Etapa 4: análise semântica em duas passadas (`tipo`, `simbolo`, `escopo`, `nomes` e `tipos`).
- Testes unitários em JUnit 5 para resolução de nomes (16 testes) e verificação de tipos (53 testes), além de testes de integração das etapas 1 a 4.
- Documento geral de tecnologias e uso de IA (`docs/tecnologias-e-uso-de-ia.md`).

### Alterado
- `Main.java`: integração das passadas de análise semântica, `ContadorDeErros` e flag opcional `--ast`.
- `README.md` e `CITATION.cff` atualizados para a entrega final na Etapa 4.

### Removido
- `docs/etapa-5-representacao.md` (escopo encerrado na Etapa 4), `docs/uso-de-ia.md` (substituído por `docs/tecnologias-e-uso-de-ia.md`) e `.DS_Store`.

## [0.3.0] - 2026-12-07

### Adicionado
- Etapa 3: nós da AST com posição, `ASTBuilder` e `ASTPrinter` (PR #18).
- `Main` aceita o caminho de um arquivo `.qya` como argumento.
- Exemplos em `CompiladorQuenya/exemplos/ast/` e nota da etapa 3 com evidências.
- `scripts/Verificar.java` e `scripts/Arvore.java`.
- Notas por etapa, templates e arquivos padrão do repositório (PR #15).

### Alterado
- Java 21 e geração de visitors no `pom.xml`.

## [0.2.0] - 2026-11-24

### Adicionado
- Etapa 2: `QuenyaParser.g4` e `avaliacao_aluno.qya` (PR #4).

## [0.1.0] - 2026-11-13

### Adicionado
- Etapa 1: `QuenyaLexer.g4` e driver de teste do léxico (PR #3).
