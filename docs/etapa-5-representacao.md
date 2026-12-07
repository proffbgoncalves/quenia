# Etapa 5: representação para geração de código

Prepara o programa validado para virar código. Ainda não gera Arduino C++ (isso é a etapa 6): organiza a informação que o gerador vai consultar. O caminho mais curto é anotar a própria AST com os tipos e símbolos da etapa 4; a alternativa é um código de três endereços.

```mermaid
flowchart LR
    A[AST validada] --> N["AST anotada: tipo e símbolo em cada nó"]
    N -.-> C["Etapa 6: Arduino C++"]
```

Exemplo de `total = 1 + 2 * 3` em três endereços:

```text
t1 = 2 * 3
t2 = 1 + t1
total = t2
```

Precisa preservar a ordem de avaliação, os destinos de `hauta` e `lelya` e a seleção sem passar de um caso para o seguinte.
