# Uso de IA

Registro dos prompts enviados e do que foi produzido com IA neste trabalho. A dupla revisa o que entra no repositório e responde pela explicação do código.

Autorização: verbal, do professor, em 03/12/2026. Confirmação por escrito: _a preencher_.

## Antes deste registro

Uso sem os prompts guardados aqui, conforme o acompanhamento do projeto de 06/12/2026 (ferramenta: Claude Code, Anthropic).

| Etapa | O que teve IA |
| :--- | :--- |
| 1. Léxico | ajustes no lexer |
| 2. Sintático | partes do parser e estrutura Maven |
| 3. AST | sugestão de `AST.java`, `ASTBuilder.java` e `ASTPrinter.java` |

## Registro 1: 07/12/2026, revisão e documentação da etapa 3

Autor do pedido: Pedro. Ferramenta: Claude Code, modelo Claude Sonnet 5.5.

### Prompts

Transcritos como foram digitados.

```text
Sem commitar e pushear, verifique se o trabalho aqui está correto quanto a implementação da Etapa 3, do hardcore-life. Coloque aqui o meu estilo  de repositorio padrão com os MARKDOWNs e a docs/ do projeto que fizemos no relatex por enquanto (mas deixe pouco texto, mais pra acompanhemento rápido, com contexto de oq é o Quenya no universo de Senhor dos Anéis. Aproveite para me instruir como abrir o ISSUE da Etapa 3, pra eu commitar e abrir o PR; e tb vou registrar o ISSUE da etapa 4; No maximo que chegaremos é na etapa 5 de geração de código, q eu quero uma breve explicação. o docs/ deve ser por etapa, descrevendo para que servem cada uma delas, com mermaid charts; Ai eu tb gostaria de q vc na documentacao organizasse em poucas notas pra nao ficar extenso. Eu vou revisar, abra no vscode o repositorio aqui para eu verificar. Tbm quero que no registro do ISSUE seja tirada prints para validar a AST, que o proprio codigo eu imagino q esteja gerando.
```

```text
Deu muito erro de javascript ao abrir o antigravity ide
```

```text
Crie, na documentação a seção do uso de IA, pra eu registrar os prompts e os outputs produzidos, estou autorizado a fazer isso.
```

```text
Antes, me ajude a criar o release da Etapa 2 q ficou faltando. Olhe o release da etapa 1 como foi e melhore ele para a etapa 2 3 4 e 5
```

```text
Eu queria q vc tivesse deixado junto ao docs do repositorio aqui, nao em recursos!
```

```text
Eu vou fazer tudo manualmente, apenas med e o passo a passo.
```

```text
Primeiro, antes do 2. Vamos ajustar o repositorio com os markdowns e docs. e templates. ai depois partimos para a etapa 3;
```

### Outputs

| Tipo | Produzido |
| :--- | :--- |
| Código | `Main.java` passou a aceitar um arquivo `.qya` como argumento |
| Exemplos | `CompiladorQuenya/exemplos/ast/`: `precedencia.qya`, `laco.qya`, `funcao.qya` |
| Evidências | imagens em `docs/evidencias/etapa-3/`, montadas a partir da saída real do programa |
| Documentação | `README.md`, notas em `docs/`, arquivos padrão do repositório e `.github/` |
| Textos de entrega | rascunhos locais, não versionados, das issues das etapas 3 e 4, do PR e os comandos |
| Releases | notas das etapas 2 e 3 e modelos das etapas 4 e 5 |
| Revisão | etapa 3 conferida contra a seção 23.3: `mvn clean package`, as três demonstrações, o exemplo da seção 25.1 e um programa com erro de sintaxe |
| Apontamento | o léxico aceita palavras reservadas sem acento, então `a`, `la` e `si` não servem como nomes; não foi alterado |

## Novo registro

Copiar o bloco abaixo.

````markdown
## Registro N: DD/MM/AAAA, assunto

Autor do pedido: . Ferramenta e modelo: .

### Prompts

```text
```

### Outputs

| Tipo | Produzido |
| :--- | :--- |

O que foi revisado ou alterado à mão:
````
