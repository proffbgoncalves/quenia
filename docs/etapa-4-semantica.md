# Etapa 4: análise semântica

Verifica se um programa sintaticamente válido também faz sentido segundo as regras da linguagem Quenya: nomes declarados, escopos, tipos, larguras, constantes, controle de fluxo, vetores, recursos e retornos. Concluída na entrega `v0.4.0` (23/12/2026).

```mermaid
flowchart LR
    A[AST] --> N["Passada 1: ResolvedorNomes"]
    N <--> T[("Tabela de Símbolos / Escopos")]
    N -->|sem erros| V["Passada 2: VerificadorTipos"]
    N -->|erros| D["Diagnóstico: causa, linha, coluna"]
    V -->|erros| D
    V -->|sem erros| R[Programa validado]
```

## Arquitetura em duas passadas

1. **Passada 1 (`ResolvedorNomes`):** coleta declarações globais (recursos, variáveis/constantes e funções), monta a cadeia de escopos (`Escopo`), cria `Simbolo`s e vincula cada uso na AST sem modificar os `record`s (mapa externo `IdentityHashMap`). Bloqueia duplicidade e sombreamento.
2. **Passada 2 (`VerificadorTipos`):** executa apenas se a Passada 1 passar sem erros. Infere e valida tipos, larguras, faixas de literais, escrita em constantes (`tanca`), condições lógicas, casos do `switch` (`ve` constante e sem duplicidade), `hauta`/`lelya` restritos a laços, vetores, modos de recursos e retorno obrigatório em funções (`retornaSempre`).

## Erros de compilação vs. verificações de execução

| Categoria | Quando ocorre | Exemplos no compilador Quenya |
| :--- | :--- | :--- |
| **Erro de compilação (estático)** | Durante léxico, sintático ou análise semântica (sem executar o programa) | Variável não declarada, declaração duplicada, sombreamento, escrita em constante (`tanca`), tipos incompatíveis, literal fora da faixa do tipo, `hauta`/`lelya` fora de laço, caso duplicado ou não constante no `switch`, função sem retorno em todos os caminhos, índice constante fora dos limites do vetor, incompatibilidade entre modo e ação de recurso. |
| **Verificação de execução (dinâmica)** | Apenas em tempo de execução (não decidível estaticamente no compilador) | Divisão por zero com divisor variável, índice de vetor calculado em tempo de execução fora dos limites, overflow aritmético em expressões dinâmicas, leitura de variável antes de receber valor em ramos condicionais dinâmicos, estado físico de hardware/pinos externos. |

## Testes e programas `.qya`

- **Testes unitários (JUnit 5):** 16 testes em `ResolvedorNomesTest` e 53 testes em `VerificadorTiposTest`.
- **Testes de integração (etapas 1 a 4):** `CompiladorIntegracaoTest` valida o pipeline completo (`QuenyaLexer` → `QuenyaParser` → `ASTBuilder` → `ResolvedorNomes` → `VerificadorTipos`).
- **Exemplos `.qya` em disco:**
  - Válidos: `CompiladorQuenya/exemplos/semantica/validos/` (`constante_e_escopo.qya`, `funcao_e_laco.qya`) e `CompiladorQuenya/exemplos/ast/` (`precedencia.qya`, `laco.qya`, `funcao.qya`).
  - Com erros semânticos: `CompiladorQuenya/exemplos/semantica/erros/` (`nao_declarado.qya`, `escrita_constante.qya`, `tipo_incompativel.qya`, `hauta_fora_laco.qya`, `retorno_ausente.qya`).
