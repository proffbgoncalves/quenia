# Etapa 1: léxico

Transforma o texto do programa em tokens (palavras reservadas, nomes, números, textos e símbolos), descartando espaços e comentários. Caracteres e numerais inválidos viram tokens `ERR_`.

```mermaid
flowchart LR
    T["toldo x = 3;"] --> L[QuenyaLexer] --> K["BYTE_TYPE · ID · ASSIGN · INT_LITERAL · SEMI"]
```

Código: `QuenyaLexer.g4`; teste em `CompiladorQuenya.java`.

## Ponto em aberto

O léxico aceita palavras reservadas sem acento (`á` ou `a`). Por isso `a`, `la` e `si` não podem ser usados como nomes. O enunciado diz que as palavras são sensíveis a acentos: confirmar com o professor.
