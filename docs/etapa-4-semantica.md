# Etapa 4: análise semântica

Verifica se um programa bem escrito também faz sentido: nomes declarados, tipos compatíveis, uso correto de laços, funções e pinos. Percorre a AST e mantém uma tabela de símbolos por escopo. Prazo: 18/12/2026.

```mermaid
flowchart LR
    A[AST] --> V[visitor semântico]
    V <--> T[("tabela de símbolos")]
    V --> E{erros?}
    E -- sim --> D["diagnóstico: causa, linha, coluna"]
    E -- não --> R[programa validado]
```

Regras a verificar: declarações e escopos; constantes e inicialização; tipos e larguras; chamadas, argumentos e retornos; condições lógicas; casos da seleção; `hauta` e `lelya` só em laço; vetores; recursos e pinos do Mega; recursão.

Entrega: 5 programas válidos, 10 com erros de categorias diferentes e a separação entre erros de compilação e verificações de execução.
