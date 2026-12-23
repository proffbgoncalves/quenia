# Tecnologias e Uso de IA

Resumo das ferramentas, bibliotecas e assistentes de IA utilizados ao longo do desenvolvimento do compilador **Quenya 1.0** (Etapas 1 a 4, finalizado em 23/12/2026).

## Stack e ferramentas

| Categoria | Tecnologia | Uso no projeto |
| :--- | :--- | :--- |
| Linguagem | Java 21 | Implementação do compilador, AST, analisador semântico e scripts auxiliares |
| Gerador de parser | ANTLR 4 | Especificação léxica (`QuenyaLexer.g4`), sintática (`QuenyaParser.g4`) e geração de visitors |
| Build e dependências | Apache Maven 3.9+ | Compilação, geração de fontes do ANTLR, execução via `exec:java` e suíte de testes |
| Testes | JUnit 5 | Testes unitários da análise semântica e testes de integração das etapas 1 a 4 |
| Versionamento | Git e GitHub | Fluxo por branches, pull requests, issues e releases por etapa (`v0.1.0` a `v0.4.0`) |
| Documentação | Markdown e Mermaid | Notas técnicas por etapa, diagramas de fluxo e README |

## Uso de Inteligência Artificial

Ferramentas de IA (como Claude Code e Antigravity) foram utilizadas de forma transparente ao longo do projeto como apoio técnico para **validação, revisão e ganho de tempo**, sem substituir o entendimento nem a autoria da dupla.

### Como a IA foi empregada

- **Validação e revisão:** conferência da implementação contra o enunciado e os materiais da disciplina (léxico, sintático, AST e análise semântica), identificação de casos de borda e verificação de diagnósticos.
- **Produtividade em tarefas repetitivas:** estruturação inicial do `pom.xml`, rascunhos de boilerplate (nós da AST, `ASTPrinter`, casos de teste) e organização de arquivos de documentação, changelog e textos de PR/release.
- **Testes e depuração:** apoio na criação de cenários de teste válidos e inválidos para validar cada fase do compilador.

### Responsabilidade da dupla

Todo código, gramática, teste e documentação presente no repositório foi revisado, validado localmente via Maven e aprovado pela dupla (Pedro Henrique Rocha de Andrade e Joana Felizardo), que responde integralmente pelas decisões de projeto e pela explicação técnica de cada componente.
