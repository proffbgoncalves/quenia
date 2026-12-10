# Quenya: compilador para Arduino Mega 2560

[![Licença](https://img.shields.io/github/license/proffbgoncalves/quenia)](LICENSE)
[![Estrelas](https://img.shields.io/github/stars/proffbgoncalves/quenia?style=flat&logo=github)](https://github.com/proffbgoncalves/quenia/stargazers)
[![Status](https://img.shields.io/badge/status-em_andamento-informational)](#status)

Compilador da linguagem Quenya 1.0 para Arduino C++, em Java e ANTLR 4.

[Resumo](#resumo) · [Começando](#começando) · [Reprodução](#reprodução-dos-resultados) · [Como usar](#como-usar) · [Como citar](#como-citar) · [Trabalhando no projeto](#trabalhando-no-projeto)

## Sumário

- [Resumo](#resumo)
- [Contexto](#contexto)
- [Tecnologias](#tecnologias)
- [Começando](#começando)
- [Como usar](#como-usar)
- [Reprodução dos resultados](#reprodução-dos-resultados)
- [Metodologia](#metodologia)
- [Dados](#dados)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Trabalhando no projeto](#trabalhando-no-projeto)
- [Status](#status)
- [Como citar](#como-citar)
- [Como contribuir](#como-contribuir)
- [Código de conduta](#código-de-conduta)
- [Segurança](#segurança)
- [Suporte](#suporte)
- [Estrelas e atividade](#estrelas-e-atividade)
- [Autores](#autores)
- [Contribuidores](#contribuidores)
- [Agradecimentos](#agradecimentos)
- [Referências](#referências)
- [Licença](#licença)

## Resumo

Trabalho de Compiladores em dupla: um compilador construído por etapas, do texto Quenya até uma representação pronta para gerar código. Estão prontos o léxico, o sintático e a AST. A análise semântica é a próxima etapa; a geração de Arduino C++ fica fora do escopo previsto.

## Contexto

| Campo | Valor |
| :--- | :--- |
| Instituição | Instituto Federal Fluminense |
| Curso e disciplina | Engenharia de Computação · Compiladores |
| Período | 6º período, 2026 |
| Professor ou orientador | Prof. Fabrício Barros Gonçalves |
| Autor | Pedro Henrique Rocha de Andrade e Joana Felizardo |
| Enunciado ou edital | Especificação da linguagem Quenya com paralelo Arduino |

### O nome

Quenya é uma das línguas élficas criadas por J. R. R. Tolkien para o universo de O Senhor dos Anéis, o "alto-élfico" falado pelos elfos em Valinor. Na Terceira Era já sobrevivia só em cantos, cerimônias e saber antigo, num papel parecido com o do latim; o lamento de Galadriel, "Namárië", é o texto mais conhecido. A linguagem deste trabalho é de programação e toma emprestadas palavras com esse sabor: `yesta` (começo) é o `setup`, `carda` é o `loop` e `nótë` (número) é um inteiro.

### Objetivos

1. Reconhecer programas Quenya e apontar erros com linha e coluna.
2. Representar o programa em uma AST validada, base para gerar código.

## Tecnologias

![Java_21](https://img.shields.io/badge/Java_21-ED8B00?style=flat&logo=openjdk&logoColor=white)
![ANTLR_4](https://img.shields.io/badge/ANTLR_4-EC1C24?style=flat&logo=antlr&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white)
![Arduino_Mega](https://img.shields.io/badge/Arduino_Mega-00878F?style=flat&logo=arduino&logoColor=white)
![Mermaid](https://img.shields.io/badge/Mermaid-FF3670?style=flat&logo=mermaid&logoColor=white)

## Começando

Tempo estimado: 10 minutos.

### Pré-requisitos

| Item | Versão testada |
| :--- | :--- |
| Sistema operacional | Linux ou macOS |
| JDK e Maven | 21 e 3.9 (o NetBeans já inclui o Maven) |
| Git | 2.40 ou superior |

### Instalação

```bash
git clone https://github.com/proffbgoncalves/quenia.git
cd quenia
cd CompiladorQuenya
mvn clean package
```

### Conferindo que funcionou

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/precedencia.qya"
```

Saída esperada:

```text
Programa @1:0
  setup: Bloco @2:6
  loop: Bloco @3:6
    comandos: Variavel @4:4
...
```

## Como usar

### Exemplo 1: imprimir a AST de um programa

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main"
```

Resultado: a árvore de `src/main/resources/avaliacao_aluno.qya`, com linha e coluna em cada nó. Todos os comandos partem de `CompiladorQuenya`.

### Opções principais

| Opção | Padrão | Efeito |
| :--- | :--- | :--- |
| `"-Dexec.args=arquivo.qya"` | `avaliacao_aluno.qya` | escolhe o programa analisado |

## Reprodução dos resultados

Cada figura e tabela do relatório pode ser regenerada com um comando. Detalhes de ambiente, sementes e tempo de execução em [guia de reprodutibilidade](docs/etapa-3-ast.md).

| Resultado | Comando | Saída | Tempo estimado |
| :--- | :--- | :--- | :--- |
| AST com precedência | `mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/precedencia.qya"` | `terminal` | segundos |
| AST de laço e de função | `mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/laco.qya"` | `terminal` | segundos |

Hardware usado nas medições: não se aplica, não há medições.

## Metodologia

Cada etapa consome a saída da anterior. O enunciado é a referência e cada entrega vira um pull request e um release.

```mermaid
flowchart LR
    Q[".qya"] --> L["1. Léxico"] --> P["2. Sintático"] --> A["3. AST"] --> S["4. Semântica"] --> R["5. Representação"] -.-> C["6. Arduino C++"]
```

| Etapa | Nota |
| :--- | :--- |
| 1. Léxico | [docs/etapa-1-lexico.md](docs/etapa-1-lexico.md) |
| 2. Sintático | [docs/etapa-2-sintatico.md](docs/etapa-2-sintatico.md) |
| 3. AST | [docs/etapa-3-ast.md](docs/etapa-3-ast.md) |
| 4. Semântica | [docs/etapa-4-semantica.md](docs/etapa-4-semantica.md) |
| 5. Representação | [docs/etapa-5-representacao.md](docs/etapa-5-representacao.md) |

## Dados

| Conjunto | Origem | Licença | Como obter |
| :--- | :--- | :--- | :--- |
| Programas `.qya` de avaliação e demonstração | escritos para o trabalho | MIT | já estão no repositório |

Dados sensíveis ou grandes não ficam no repositório; o comando de obtenção está em [guia de reprodutibilidade](docs/etapa-3-ast.md).

## Estrutura do repositório

```text
quenia/
├── CompiladorQuenya/
│   ├── src/main/antlr4/   QuenyaLexer.g4 e QuenyaParser.g4
│   ├── src/main/java/     Main.java e ast/
│   └── exemplos/ast/      programas das demonstrações
├── docs/                  notas por etapa, evidências e uso de IA
├── scripts/               verificação local e árvore em janela
└── CITATION.cff           metadados de citação
```

## Trabalhando no projeto

### Ambiente de desenvolvimento

```bash
cd CompiladorQuenya && mvn generate-sources
```

### Fluxo de trabalho

1. Crie uma branch a partir de `main`: `git checkout -b feat/<assunto-curto>`.
2. Faça commits pequenos no padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/).
3. Rode `java scripts/Verificar.java` antes de abrir o pull request (veja [SETUP.md](SETUP.md#verificação-local)).
4. Abra o pull request com o modelo do repositório e vincule a issue.

### Convenções

- As evidências vêm da saída real dos comandos da tabela de reprodução.
- Dependências com versão fixada em `CompiladorQuenya/pom.xml`.
- Uso de IA registrado em [docs/uso-de-ia.md](docs/uso-de-ia.md).

## Status

Prazo da etapa 4: 18/12/2026.

- [x] Etapa 1: léxico ([v0.1.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.1.0))
- [x] Etapa 2: sintático ([v0.2.0](https://github.com/proffbgoncalves/quenia/releases/tag/v0.2.0))
- [x] Etapa 3: AST
- [ ] Etapa 4: análise semântica
- [ ] Etapa 5: representação para geração de código

## Como citar

Se este trabalho ajudou a sua pesquisa, cite-o. O GitHub mostra o botão "Cite this repository" a partir de [CITATION.cff](CITATION.cff).

```bibtex
@software{quenya2026,
  author  = {Pedro Henrique Rocha de Andrade e Joana Felizardo},
  title   = {Quenya: compilador para Arduino Mega 2560},
  year    = {2026},
  url     = {https://github.com/proffbgoncalves/quenia},
  version = {0.3.0}
}
```

## Como contribuir

Contribuições são bem-vindas. Antes de começar, leia o [guia de contribuição](CONTRIBUTING.md).

1. Abra uma issue descrevendo o problema ou a ideia.
2. Crie uma branch a partir de `main`: `git checkout -b feat/<assunto-curto>`.
3. Faça commits no padrão [Conventional Commits](https://www.conventionalcommits.org/pt-br/).
4. Abra o pull request e registre a mudança em [CHANGELOG.md](CHANGELOG.md).

## Código de conduta

Este projeto adota o [Código de Conduta](CODE_OF_CONDUCT.md). Ao participar, você concorda em segui-lo.

## Segurança

Não abra issue pública para vulnerabilidades. Siga o procedimento de [SECURITY.md](SECURITY.md) para reportar de forma confidencial.

## Suporte

Dúvidas e pedidos de ajuda: veja [SUPPORT.md](SUPPORT.md).

## Estrelas e atividade

[![Histórico de estrelas](https://api.star-history.com/svg?repos=proffbgoncalves/quenia&type=Date)](https://star-history.com/#proffbgoncalves/quenia&Date)

[![Commits por mês](https://img.shields.io/github/commit-activity/m/proffbgoncalves/quenia?logo=github)](https://github.com/proffbgoncalves/quenia/graphs/commit-activity) [![Último commit](https://img.shields.io/github/last-commit/proffbgoncalves/quenia?logo=git&logoColor=white)](https://github.com/proffbgoncalves/quenia/commits) [![Issues](https://img.shields.io/github/issues/proffbgoncalves/quenia)](https://github.com/proffbgoncalves/quenia/issues) [![Pull requests](https://img.shields.io/github/issues-pr/proffbgoncalves/quenia)](https://github.com/proffbgoncalves/quenia/pulls)

<div align="center">

## Autores

<table>
  <tr>
    <td align="center"><a href="https://github.com/pedroiff0"><img src="https://github.com/pedroiff0.png?size=120" width="96" height="96" alt="Pedro Henrique Rocha de Andrade" /><br /><sub><b>Pedro Henrique Rocha de Andrade</b></sub></a><br />Autor e mantenedor</td>
    <td align="center"><a href="https://github.com/JoanaFelizardo"><img src="https://github.com/JoanaFelizardo.png?size=120" width="96" height="96" alt="Joana Felizardo" /><br /><sub><b>Joana Felizardo</b></sub></a><br />Autora</td>
  </tr>
</table>

## Contribuidores

[![Contribuidores](https://contrib.rocks/image?repo=proffbgoncalves/quenia)](https://github.com/proffbgoncalves/quenia/graphs/contributors)

## Licença

Código sob MIT (veja [LICENSE](LICENSE)). Texto e figuras sob CC BY 4.0, salvo indicação contrária. Dados de terceiros mantêm a licença de origem listada na seção [Dados](#dados).

## Agradecimentos

Prof. Fabrício Barros Gonçalves, pelo enunciado e pela orientação.

## Referências

1. GONÇALVES, F. B. Trabalho prático: especificação da linguagem Quenya com paralelo Arduino. IFF, 2026.
2. PARR, T. The Definitive ANTLR 4 Reference. Pragmatic Bookshelf, 2013.

</div>

## Licença

Distribuído sob a licença MIT. Texto completo do arquivo [LICENSE](LICENSE):

```txt
MIT License

Copyright (c) 2026 Pedro Henrique Rocha de Andrade e Joana Felizardo

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

<div align="center">

<img src="https://api.iconify.design/mdi/star-shooting.svg?color=%23c678dd" width="20" valign="middle" /> *"Keep looking up."*

<img src="https://raw.githubusercontent.com/pedroiff0/pedroiff0/main/assets/pedroiff0.gif" width="480" alt="pedroiff0" />

<br>

<!-- <sub>© 2026 Pedro Rocha — Computer Engineering & Computational Astrophysics · IFF / PIBIC-CNPq, made with <img src="https://api.iconify.design/mdi/coffee-outline.svg?color=%23c678dd" width="22" valign="middle" />, <img src="https://api.iconify.design/mdi/code-tags.svg?color=%23c678dd" width="22" valign="middle" /> and <img src="https://api.iconify.design/mdi/star-four-points-outline.svg?color=%23c678dd" width="22" valign="middle" /> by Pedro Henrique Rocha de Andrade</sub> -->

</div>
