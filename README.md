# Quenya: compilador para Arduino Mega 2560

Compilador da linguagem Quenya 1.0 para Arduino C++, em Java e ANTLR 4. Trabalho de Compiladores (IFF, 2026).

## O nome

Quenya é uma das línguas élficas criadas por J. R. R. Tolkien para o universo de O Senhor dos Anéis, o "alto-élfico" falado pelos elfos em Valinor. Na Terceira Era, época do livro, já não era língua do dia a dia: sobrevivia em cantos, cerimônias e saber antigo, num papel parecido com o do latim. O lamento de Galadriel, "Namárië", é o texto mais conhecido.

A linguagem deste trabalho é de programação e só toma emprestadas palavras com esse sabor: `yesta` (começo) é o `setup`, `carda` é o `loop`, `nótë` (número) é um inteiro e `lúmë` (tempo) é uma duração.

## Etapas

```mermaid
flowchart LR
    Q[".qya"] --> L["1. Léxico"] --> P["2. Sintático"] --> A["3. AST"] --> S["4. Semântica"] --> R["5. Representação"] -.-> C["6. Arduino C++"]
```

| Etapa | Nota | Estado |
| :--- | :--- | :--- |
| 1. Léxico | [docs/etapa-1-lexico.md](docs/etapa-1-lexico.md) | Entregue |
| 2. Sintático | [docs/etapa-2-sintatico.md](docs/etapa-2-sintatico.md) | Entregue |
| 3. AST | | Em andamento |
| 4. Semântica | [docs/etapa-4-semantica.md](docs/etapa-4-semantica.md) | Prazo 18/12/2026 |
| 5. Representação | [docs/etapa-5-representacao.md](docs/etapa-5-representacao.md) | Limite previsto do projeto |

As etapas 6 (geração de Arduino C++) e 7 (integração) do enunciado estão fora do escopo previsto.

Entregas marcadas em [Releases](https://github.com/proffbgoncalves/quenia/releases).

Prompts e resultados do uso de IA: [docs/uso-de-ia.md](docs/uso-de-ia.md).

## Como rodar

Requisitos: JDK 21 e Maven (o NetBeans já inclui). Detalhes em [SETUP.md](SETUP.md).

```bash
cd CompiladorQuenya
mvn clean package
mvn -q compile exec:java -Dexec.mainClass=br.edu.compiladores.quenya.Main
```

O último comando lista os tokens de `src/main/resources/avaliacao_aluno.qya`.

## Estrutura

```text
CompiladorQuenya/
├── src/main/antlr4/   QuenyaLexer.g4 e QuenyaParser.g4
└── src/main/java/     Main.java e teste do léxico
docs/                  notas por etapa e uso de IA
```

## Autores

Pedro Henrique Rocha de Andrade ([@pedroiff0](https://github.com/pedroiff0)) e Joana Felizardo ([@JoanaFelizardo](https://github.com/JoanaFelizardo)). Professor: Fabrício Barros Gonçalves.

Contribuição: [CONTRIBUTING.md](CONTRIBUTING.md). Mudanças: [CHANGELOG.md](CHANGELOG.md). Licença: [MIT](LICENSE).
