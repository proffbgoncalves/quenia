# Etapa 3: AST

Resume a árvore do parser no que importa para as próximas etapas: declarações, comandos e expressões, cada nó com linha e coluna (coluna a partir de 0).

```mermaid
flowchart LR
    T[árvore do parser] --> B[ASTBuilder] --> A["AST (AST.java)"] --> I[ASTPrinter]
```

## Árvore do parser e AST

Para `1 + 2 * 3`, o parser cria um nó para cada regra percorrida (`expressao`, `expressaoOu`, `expressaoE`, ...) e para cada sinal. A AST guarda só as operações, e a precedência aparece na forma da árvore:

```mermaid
flowchart TD
    S["Binaria +"] --> U["Literal 1"]
    S --> M["Binaria *"]
    M --> D["Literal 2"]
    M --> T["Literal 3"]
```

Para ver a árvore do parser em janela: `java scripts/Arvore.java arquivo.qya`, na raiz do repositório.

## Tipos de nós

| Grupo | Nós |
| :--- | :--- |
| Estrutura | `Programa`, `Recurso`, `Variavel`, `Funcao`, `Parametro`, `Tipo`, `Bloco`, `Caso` |
| Comandos | `Atribuicao`, `Acao`, `ChamadaComando`, `InicioSerial`, `Se`, `SeLeitura`, `Escolha`, `Enquanto`, `FacaEnquanto`, `Para`, `Repita`, `Pare`, `Continue`, `Retorno` |
| Expressões | `Literal`, `Nome`, `Indice`, `Vetor`, `Unaria`, `Binaria`, `Chamada`, `Conversao`, `OperacaoBit`, `Tempo`, `LeituraPino` |

## Demonstrações

Cada caso mostra a AST impressa pelo programa e a captura da janela de árvore do parser do ANTLR, para comparação. Os comandos `mvn` rodam dentro de `CompiladorQuenya`.

### Expressão com precedência

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/precedencia.qya"
```

AST:

![AST: Expressão com precedência](evidencias/etapa-3/precedencia.png)

Árvore do parser:

![Árvore do parser: Expressão com precedência](evidencias/etapa-3/arvore-precedencia.png)

### Laço com comandos internos

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/laco.qya"
```

AST:

![AST: Laço com comandos internos](evidencias/etapa-3/laco.png)

Árvore do parser:

![Árvore do parser: Laço com comandos internos](evidencias/etapa-3/arvore-laco.png)

### Função com chamada

```bash
mvn -q compile exec:java "-Dexec.mainClass=br.edu.compiladores.quenya.Main" "-Dexec.args=exemplos/ast/funcao.qya"
```

AST:

![AST: Função com chamada](evidencias/etapa-3/funcao.png)

Árvore do parser:

![Árvore do parser: Função com chamada](evidencias/etapa-3/arvore-funcao.png)

### Programa de avaliação

![AST: programa de avaliação](evidencias/etapa-3/avaliacao-aluno.png)

![Árvore do parser: programa de avaliação](evidencias/etapa-3/arvore-avaliacao-aluno.png)

Programa com erro de sintaxe não gera AST: o parser informa linha e coluna.

## Limitações

- A unidade de `lúmë<sí>` não é guardada no nó `Tipo`.
- Operadores e tipos são guardados como foram escritos (`lá` ou `la`).
