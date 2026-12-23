# Quenya: compilador (Etapas 1 a 4)

[![Licença](https://img.shields.io/github/license/proffbgoncalves/quenia)](LICENSE)
[![Estrelas](https://img.shields.io/github/stars/proffbgoncalves/quenia?style=flat&logo=github)](https://github.com/proffbgoncalves/quenia/stargazers)
[![Status](https://img.shields.io/badge/status-conclu%C3%ADdo-brightgreen)](#status)

Front-end completo do compilador da linguagem **Quenya 1.0** em Java 21 e ANTLR 4 — da análise léxica à análise semântica.

[Resumo](#resumo) · [Começando](#começando) · [Como usar](#como-usar) · [Reprodução](#reprodução-dos-resultados) · [Metodologia](#metodologia) · [Como citar](#como-citar)

## Sumário

- [Resumo](#resumo)
- [Contexto](#contexto)
- [Tecnologias](#tecnologias)
- [Começando](#começando)
- [Como usar](#como-usar)
- [Reprodução dos resultados](#reprodução-dos-resultados)
- [Metodologia](#metodologia)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Trabalhando no projeto](#trabalhando-no-projeto)
- [Status](#status)
- [Como citar](#como-citar)
- [Autores](#autores)
- [Contribuidores](#contribuidores)
- [Agradecimentos](#agradecimentos)
- [Referências](#referências)
- [Licença](#licença)

## Resumo

Trabalho final de Compiladores desenvolvido em dupla: um compilador construído por etapas, do código-fonte em Quenya até a análise semântica completa. O projeto foi entregue e finalizado em **23/12/2026** na **Etapa 4 (`v0.4.0`)**, contemplando:

1. **Análise léxica** (`QuenyaLexer.g4`)
2. **Análise sintática** (`QuenyaParser.g4`)
3. **Árvore sintática abstrata** (`AST`, `ASTBuilder`, `ASTPrinter`)
4. **Análise semântica** em duas passadas (`ResolvedorNomes` e `VerificadorTipos`) com suíte de testes automatizados em JUnit 5

## Contexto

| Campo | Valor |
| :--- | :--- |
| Instituição | Instituto Federal Fluminense |
| Curso e disciplina | Engenharia de Computação · Compiladores |
| Período | 6º período, 2026 |
| Professor orientador | Prof. Fabrício Barros Gonçalves |
| Autores | Pedro Henrique Rocha de Andrade e Joana Felizardo |
| Versão final | `v0.4.0` (entregue em 23/12/2026) |

### O nome

Quenya é uma das línguas élficas criadas por J. R. R. Tolkien para o universo de *O Senhor dos Anéis*, o "alto-élfico" falado pelos elfos em Valinor. Na Terceira Era já sobrevivia só em cantos, cerimônias e saber antigo, num papel parecido com o do latim; o lamento de Galadriel, "Namárië", é o texto mais conhecido. A linguagem deste trabalho é de programação e toma emprestadas palavras com esse sabor: `yesta` (começo) é o `setup`, `carda` é o `loop` e `nótë` (número) é um inteiro.

### Objetivos alcançados

1. Reconhecer programas Quenya e reportar erros léxicos, sintáticos e semânticos com linha e coluna.
2. Construir uma AST limpa a partir da árvore do parser.
3. Validar nomes, escopos, tipos, larguras, constantes, laços, vetores, recursos e retornos via análise semântica em duas passadas.

## Tecnologias

![Java_21](https://img.shields.io/badge/Java_21-ED8B00?style=flat&logo=openjdk&logoColor=white)
![ANTLR_4](https://img.shields.io/badge/ANTLR_4-EC1C24?style=flat&logo=antlr&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white)
![JUnit_5](https://img.shields.io/badge/JUnit_5-25A162?style=flat&logo=junit5&logoColor=white)
![Mermaid](https://img.shields.io/badge/Mermaid-FF3670?style=flat&logo=mermaid&logoColor=white)

Detalhes sobre a stack e o uso transparente de ferramentas de IA para validação e produtividade estão em [docs/tecnologias-e-uso-de-ia.md](docs/tecnologias-e-uso-de-ia.md).

## Começando

### Pré-requisitos

| Item | Versão testada |
| :--- | :--- |
| Sistema operacional | Linux, Windows ou macOS |
| JDK e Maven | Java 21 e Maven 3.9+ (o NetBeans já inclui o Maven) |
| Git | 2.40 ou superior |

### Instalação e build

```bash
git clone https://github.com/proffbgoncalves/quenia.git
cd quenia/CompiladorQuenya
mvn clean test
```

### Conferindo que funcionou

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/precedencia.qya"
```

Saída esperada:

```text
Análise semântica concluída sem erros.
```

## Como usar

Todos os comandos abaixo partem do diretório `CompiladorQuenya/`.

### Analisar um programa `.qya`

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/funcao.qya"
```

Sem argumentos, o compilador analisa o arquivo padrão `src/main/resources/avaliacao_aluno.qya`.

### Exibir a AST antes da análise semântica

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/precedencia.qya --ast"
```

### Rodar toda a suíte de testes (Etapas 1 a 4)

```bash
mvn test
```

### Opções principais

| Argumento | Padrão | Efeito |
| :--- | :--- | :--- |
| `<arquivo.qya>` | `avaliacao_aluno.qya` | seleciona o programa Quenya a compilar |
| `--ast` (2º argumento) | desativado | imprime a AST com linha e coluna antes da análise semântica |

## Reprodução dos resultados

| Resultado | Comando (em `CompiladorQuenya/`) |
| :--- | :--- |
| Suíte completa de testes (etapas 1 a 4) | `mvn clean test` |
| AST + semântica de precedência | `mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/precedencia.qya --ast"` |
| AST + semântica de laço | `mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/laco.qya --ast"` |
| AST + semântica de função | `mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/funcao.qya --ast"` |

## Metodologia

Cada etapa consome a saída da anterior, com entregas versionadas por pull request e release.

```mermaid
flowchart LR
    Q[".qya"] --> L["1. Léxico"] --> P["2. Sintático"] --> A["3. AST"] --> S["4. Semântica"]
```

| Etapa | Release | Nota técnica |
| :--- | :--- | :--- |
| 1. Léxico | [v0.1.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.1.0) | [docs/etapa-1-lexico.md](docs/etapa-1-lexico.md) |
| 2. Sintático | [v0.2.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.2.0) | [docs/etapa-2-sintatico.md](docs/etapa-2-sintatico.md) |
| 3. AST | [v0.3.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.3.0) | [docs/etapa-3-ast.md](docs/etapa-3-ast.md) |
| 4. Semântica | [v0.4.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.4.0) | [docs/etapa-4-semantica.md](docs/etapa-4-semantica.md) |

## Estrutura do repositório

```text
quenia/
├── CompiladorQuenya/
│   ├── src/main/antlr4/   QuenyaLexer.g4 e QuenyaParser.g4
│   ├── src/main/java/     Main.java, ast/ e analise/semantica/
│   ├── src/test/java/     testes JUnit 5 (etapas 1 a 4)
│   └── exemplos/ast/      programas de demonstração em Quenya
├── docs/                  notas das etapas 1 a 4, evidências e tecnologias/IA
├── scripts/               verificação local e árvore do parser em janela
└── CITATION.cff           metadados de citação
```

## Trabalhando no projeto

Instruções de ambiente e verificação local estão em [SETUP.md](SETUP.md). Regras de contribuição, segurança, suporte e código de conduta estão em [CONTRIBUTING.md](CONTRIBUTING.md), [SECURITY.md](SECURITY.md), [SUPPORT.md](SUPPORT.md) e [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).

## Status

Projeto **concluído e entregue em 23/12/2026**.

- [x] Etapa 1: análise léxica ([v0.1.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.1.0))
- [x] Etapa 2: análise sintática ([v0.2.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.2.0))
- [x] Etapa 3: árvore sintática abstrata ([v0.3.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.3.0))
- [x] Etapa 4: análise semântica ([v0.4.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.4.0))

## Como citar

Se este trabalho ajudou os seus estudos, cite-o usando os metadados de [CITATION.cff](CITATION.cff):

```bibtex
@software{quenya2026,
  author  = {Pedro Henrique Rocha de Andrade e Joana Felizardo},
  title   = {Quenya: compilador em Java e ANTLR 4},
  year    = {2026},
  url     = {https://github.com/proffbgoncalves/quenia},
  version = {0.4.0}
}
```

<div align="center">

## Autores

<table>
  <tr>
    <td align="center"><a href="https://github.com/pedroiff0"><img src="https://github.com/pedroiff0.png?size=120" width="96" height="96" alt="Pedro Henrique Rocha de Andrade" /><br /><sub><b>Pedro Henrique Rocha de Andrade</b></sub></a><br />Autor e mantenedor</td>
    <td align="center"><a href="https://github.com/JoanaFelizardo"><img src="https://github.com/JoanaFelizardo.png?size=120" width="96" height="96" alt="Joana Felizardo" /><br /><sub><b>Joana Felizardo</b></sub></a><br />Autora e mantenedora</td>
  </tr>
</table>

## Contribuidores

[![Contribuidores](https://contrib.rocks/image?repo=proffbgoncalves/quenia)](https://github.com/proffbgoncalves/quenia/graphs/contributors)

## Agradecimentos

Prof. Fabrício Barros Gonçalves, pelo enunciado e pela orientação na disciplina de Compiladores (IFF).

## Referências

1. GONÇALVES, F. B. Trabalho prático: especificação da linguagem Quenya. IFF, 2026.
2. PARR, T. *The Definitive ANTLR 4 Reference*. Pragmatic Bookshelf, 2013.

</div>

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE) para o texto completo.

---

<div align="center">

<sub>© 2026 Pedro Henrique Rocha de Andrade e Joana Felizardo · Engenharia de Computação · IFF</sub>

</div>
