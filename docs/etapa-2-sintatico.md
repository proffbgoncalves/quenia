# Etapa 2: sintático

Confere se a sequência de tokens forma um programa válido e monta a árvore do parser. A ordem é fixa: `tamna`, globais, funções, `yesta`, `carda`.

```mermaid
flowchart TD
    P[programa] --> H["tamna: recursos"]
    P --> G[declarações globais]
    P --> F["carma: funções"]
    P --> S["yesta: bloco"]
    P --> C["carda: bloco"]
```

A precedência vem do encadeamento das regras, da mais fraca para a mais forte:

```mermaid
flowchart LR
    A["hya (ou)"] --> B["ar (e)"] --> C[relacionais] --> D["+ -"] --> E["* / %"] --> F["unários lá -"] --> G[primárias]
```

Código: `QuenyaParser.g4`.
