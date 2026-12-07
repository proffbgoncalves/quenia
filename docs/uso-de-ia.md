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

Todos os prompts da sessão, em ordem, transcritos como foram digitados.

````text
1. Sem commitar e pushear, verifique se o trabalho aqui está correto quanto a implementação da Etapa 3, do hardcore-life. Coloque aqui o meu estilo  de repositorio padrão com os MARKDOWNs e a docs/ do projeto que fizemos no relatex por enquanto (mas deixe pouco texto, mais pra acompanhemento rápido, com contexto de oq é o Quenya no universo de Senhor dos Anéis. Aproveite para me instruir como abrir o ISSUE da Etapa 3, pra eu commitar e abrir o PR; e tb vou registrar o ISSUE da etapa 4; No maximo que chegaremos é na etapa 5 de geração de código, q eu quero uma breve explicação. o docs/ deve ser por etapa, descrevendo para que servem cada uma delas, com mermaid charts; Ai eu tb gostaria de q vc na documentacao organizasse em poucas notas pra nao ficar extenso. Eu vou revisar, abra no vscode o repositorio aqui para eu verificar. Tbm quero que no registro do ISSUE seja tirada prints para validar a AST, que o proprio codigo eu imagino q esteja gerando.

2. Deu muito erro de javascript ao abrir o antigravity ide

3. Crie, na documentação a seção do uso de IA, pra eu registrar os prompts e os outputs produzidos, estou autorizado a fazer isso.

4. Antes, me ajude a criar o release da Etapa 2 q ficou faltando. Olhe o release da etapa 1 como foi e melhore ele para a etapa 2 3 4 e 5

5. Eu queria q vc tivesse deixado junto ao docs do repositorio aqui, nao em recursos!

6. Eu vou fazer tudo manualmente, apenas med e o passo a passo.

7. Primeiro, antes do 2. Vamos ajustar o repositorio com os markdowns e docs. e templates. ai depois partimos para a etapa 3;

8. Essa parte do PR de docs nao precisará de revisão; Vamos criar os Milestones também.

9. Me da um texto bonito para o PR. Tá horrivel;

10. Os comandos de gh nao foram, me ensina pela interface os milestones.

11. ok agora vamos a etapa 3, e o README ainda não está exatamente no mesmo padrão dos meus repositorios

12. Poderíamos implementar um CI? Faz sentido? Nao pode ser pesado, tem que rodar rapido.

13. Desative a CI, deixe apenas manual pelo autor na maquina local; Com instruções para isso. O rodapé nao ficou com os icones certos (roxinhos do pedroiff0) conserte o padrão tbm, e deixe comentado esse sub do final, ja q é mais de uma pessoa;

14. [captura da janela de árvore do ANTLR] eu queria ver isso aqui no meu!

15. Lembrando que estamos fazendo em linux, mas deve funcionar também em MacOS e Windows 11

16. Essa prints entram na documentação do repositorio e no relatex;  Ao atualizar o uso de ia, deixe os prompts juntos da sessão, para facilitar preencher o formulário. Lance os comandos agora para eu fazer

17. Abra os PNGs pra mim por favor;

18. Nao, tem que ser direto no NetBeans, ou a parser tree q vc tinha aberto agr pouco. Podia ja deixar no texto do issue!

19. Na verdade é no comentário de revisão do PR. o Issue apenas trata como tarefa para ser feita.
````

### Outputs

| Tipo | Produzido |
| :--- | :--- |
| Código | `Main.java` passou a aceitar um arquivo `.qya` como argumento |
| Exemplos | `CompiladorQuenya/exemplos/ast/`: `precedencia.qya`, `laco.qya`, `funcao.qya` |
| Scripts | `scripts/Verificar.java` (verificação local, no lugar de um workflow de CI não publicado) e `scripts/Arvore.java` (árvore do parser em janela) |
| Evidências | `docs/evidencias/etapa-3/`: AST (imagens montadas a partir da saída real) e capturas da janela de árvore do parser do ANTLR |
| Documentação | `README.md` no template acadêmico do autor, notas em `docs/`, arquivos padrão, templates e rodapé |
| Entrega | textos de issues, PRs e releases, passo a passo e trecho LaTeX para o relatório |
| Revisão | etapa 3 conferida contra a seção 23.3: build, as três demonstrações, o exemplo da seção 25.1 e um programa com erro de sintaxe |
| Apontamento | o léxico aceita palavras reservadas sem acento, então `a`, `la` e `si` não servem como nomes; não foi alterado |

## Novo registro

Copiar o bloco abaixo. Os prompts de uma sessão ficam juntos, numerados, em um único bloco.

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
