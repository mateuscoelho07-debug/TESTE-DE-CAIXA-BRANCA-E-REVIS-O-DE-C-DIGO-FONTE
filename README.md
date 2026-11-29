# Atividade de Teste de Caixa Branca — Cenário 3: Processamento de Pedidos

Relatório técnico da análise estática, modelagem de fluxo, complexidade ciclomática, caminhos básicos, testes e refatoração da classe Java legada `ProcessadorPedidos`.

| Item | Conteúdo |
|---|---|
| Aluno | **Mateus Coelho Cardoso** |
| RA | **250855** |
| Cenário atribuído | **3 — processamento de pedidos** |
| Classe analisada | `ProcessadorPedidos` |
| Métodos principais (com grafo) | `calcularAcrescimo(String, double, int)` e `processar(double[], String, boolean, int)` |
| Método sem grafo | `getUltimoTotal()` (getter, conforme regra 3.2) |
| Versão de referência | [original/ProcessadorPedidos.java](original/ProcessadorPedidos.java), sem alterações |
| Versão corrigida | [revisado/ProcessadorPedidos.java](revisado/ProcessadorPedidos.java) |
| Planilha (Etapa 1) | [PLANO_DE_TESTE.xlsx](PLANO_DE_TESTE.xlsx), aba **CAIXA BRANCO (ESTÁTICO)** |
| Ambiente de execução | JDK 21.0.2 no Windows 10 (o código exige JDK 11+), sem bibliotecas externas |

## Sumário

1. [Introdução e identificação do cenário](#1-introdução-e-identificação-do-cenário)
2. [Instruções de execução](#2-instruções-de-execução)
3. [Análise estática](#3-análise-estática-etapa-1)
4. [Grafos de fluxo de controle e convenções](#4-grafos-de-fluxo-de-controle-e-convenções)
5. [Cálculo de V(G) por método](#5-cálculo-da-complexidade-ciclomática-vg)
6. [Caminhos básicos independentes](#6-caminhos-básicos-independentes)
7. [Matriz de casos de teste e resultados](#7-matriz-de-casos-de-teste-e-resultados)
8. [Correções implementadas e comparação antes/depois](#8-correções-implementadas-e-comparação-antesdepois)
9. [Limitações](#9-limitações)
10. [Conclusão e referências](#10-conclusão-e-referências)

---

## 1. Introdução e identificação do cenário

A classe `ProcessadorPedidos` recebe os preços dos itens de um pedido, a forma de pagamento, se o cliente é VIP e o número de parcelas. Ela:

1. soma os preços não negativos (`processar`, L28–L32);
2. aplica 10% de desconto quando o cliente é VIP e o subtotal é maior que 100 (L33–L35);
3. soma o acréscimo da forma de pagamento, calculado por `calcularAcrescimo`: PIX 0%, CRÉDITO à vista 3%, CRÉDITO parcelado 8% e qualquer outro valor 0% (L6–L23);
4. guarda o total em `ultimoTotal` e marca `aprovado = true` (L37–L40);
5. captura qualquer `RuntimeException` com um bloco vazio (L41–L43) e devolve `aprovado` (L44).

**Interação entre os dois métodos.** `processar` chama `calcularAcrescimo` no nó 10 do seu grafo (L36). Os 4 caminhos de `calcularAcrescimo` são, portanto, alcançáveis a partir de `processar`. A exceção que `calcularAcrescimo` lança com `pagamento == null` (switch sobre `null`) não é tratada no próprio método: ela sobe para o `catch` de `processar` (aresta excepcional **e18**). Os testes de interação (CT-P7, CT-P9 a CT-P13) exercitam essa combinação.

**Numeração de linhas.** As linhas citadas (Lnn) são as do arquivo [original/ProcessadorPedidos.java](original/ProcessadorPedidos.java), idênticas às da imagem do código-base: `public class` na L2, `switch` na L8, `for` na L28, `catch` na L41 e `}` final na L50. A linha 1 não aparece na imagem fornecida e foi mantida em branco para preservar a numeração.

## 2. Instruções de execução

Requisito: JDK 11 ou superior com `javac` e `java` no PATH. Não há dependências externas, e o teste não precisa de rede nem de banco.

**Windows (PowerShell), na raiz do repositório:**

```powershell
powershell -ExecutionPolicy Bypass -File .\testes\executar-testes.ps1
```

**Linux, macOS ou Git Bash:**

```sh
sh testes/executar-testes.sh
```

O script:

1. compila `original/` com as suítes de teste em uma pasta temporária (subpasta `original`), fora do repositório;
2. compila `revisado/` com a suíte de especificação na subpasta `revisado` dessa pasta temporária (as duas classes têm o mesmo nome e a mesma API pública, por isso são compiladas em pastas separadas);
3. executa três rodadas e grava a saída em `evidencias/`:

| Rodada | Classe de teste | Implementação | Resultado esperado | Evidência |
|---|---|---|---|---|
| 1 | `TestesCaminhos` | original | 24/24 passam (código de saída 0) | [evidencias/1-caminhos-original.txt](evidencias/1-caminhos-original.txt) |
| 2 | `TestesEspecificacao` | original | 17 casos E* falham **de propósito**, para demonstrar os defeitos; os 8 casos N* passam (código de saída 1) | [evidencias/2-especificacao-original.txt](evidencias/2-especificacao-original.txt) |
| 3 | `TestesEspecificacao` | revisado | 25/25 passam (código de saída 0) | [evidencias/3-especificacao-revisado.txt](evidencias/3-especificacao-revisado.txt) |

No final, o script imprime `RESULTADO GERAL: conforme o esperado` quando as três rodadas terminam com o código de saída previsto.

Para executar só a versão corrigida, sem o script:

```powershell
javac -encoding UTF-8 -d "$env:TEMP\revisado" revisado/ProcessadorPedidos.java testes/Verificador.java testes/TestesEspecificacao.java
```

```powershell
java -cp "$env:TEMP\revisado" TestesEspecificacao
```

### Estrutura do repositório

```
atividade-caixa-branca/
├── original/ProcessadorPedidos.java    # código-base, sem alterações
├── revisado/ProcessadorPedidos.java    # versão corrigida e comentada ([Rnn] = ocorrência corrigida)
├── testes/
│   ├── executar-testes.ps1 / .sh       # procedimento reproduzível
│   ├── Verificador.java                # mini-framework de asserção (sem dependências)
│   ├── TestesCaminhos.java             # suíte 1: caminhos básicos no original (inclui dublês)
│   └── TestesEspecificacao.java        # suíte 2: comportamento esperado, roda nas duas versões
├── diagramas/
│   ├── gerar_grafos.py                 # fonte dos grafos (nós/arestas); confere N, E e V(G)
│   ├── grafo_calcularAcrescimo.{png,svg,dot}
│   └── grafo_processar.{png,svg,dot}
├── evidencias/                         # saídas das 3 rodadas de teste
├── PLANO_DE_TESTE.xlsx                 # aba CAIXA BRANCO (ESTÁTICO)
└── README.md
```

## 3. Análise estática (Etapa 1)

A inspeção foi manual, linha a linha, sobre a versão original. As 20 ocorrências estão na planilha [PLANO_DE_TESTE.xlsx](PLANO_DE_TESTE.xlsx), aba **CAIXA BRANCO (ESTÁTICO)**. Cada linha da planilha traz localização (método e linha), trecho de código que sustenta a conclusão, descrição, categoria, severidade com justificativa, risco, recomendação, situação na versão revisada e o teste que comprova a ocorrência.

**Critério de severidade:** **Crítica** = resultado de negócio errado sem nenhum sinal de erro e com reprodução simples. **Alta** = falha alcançável por entrada comum ou exploração trivial, com impacto financeiro ou de integridade. **Média** = comportamento incorreto em entradas de borda ou inválidas, ou risco de manutenção, com impacto limitado. **Baixa** = legibilidade, redundância, documentação ou registro informativo.

| ID | Local | Ocorrência (resumo) | Categoria | Sev. | Teste |
|---|---|---|---|---|---|
| R01 | `calcularAcrescimo` L8 | `switch (pagamento)` com `null` lança NPE | Validação / exceções | Alta | E04, CT-A8 |
| R02 | `calcularAcrescimo` L19–20 | `default` aceita qualquer forma de pagamento com 0% | Falha lógica / segurança | Alta | E06 |
| R03 | `calcularAcrescimo` L9, L12 | `"credito"` ou `"CREDITO "` caem no default: **evasão da taxa de crédito** | Segurança | Alta | E05, CT-A7 |
| R04 | `processar` L28 | `precos == null` gera NPE em `precos.length` | Validação | Alta | E03, CT-P6 |
| R05 | `processar` L4, L38–39, L44 | `aprovado` nunca volta a `false`: depois de 1 aprovação, toda falha retorna `true` com o total do pedido anterior | Estado / falha lógica | **Crítica** | E01, E02, CT-P8 a CT-P10 |
| R06 | `processar` L41–43 | `catch (RuntimeException)` vazio engole erros | Exceções | **Crítica** | E01–E03, CT-P10 |
| R07 | L6, L25 | forma de pagamento como `String` livre (sem enum) | Organização | Média | E04–E06 |
| R08 | `processar` L29–31 | preço negativo ignorado em silêncio | Validação / lógica | Alta | E07, CT-P3 |
| R09 | L13 | parcelas sem validação (0, negativo, PIX parcelado, sem máximo) | Validação / borda | Média | E11–E13, CT-A6 |
| R10 | L3, L14, L16, L34, L36 | dinheiro em `double`, sem arredondamento (0.1+0.2 = 0.30000000000000004) | Boas práticas | Média | E14, E17 |
| R11 | `calcularAcrescimo` | `subtotal` negativo gera acréscimo negativo | Validação | Média | E15 |
| R12 | `processar` L28, L37 | pedido vazio ou de valor zero é aprovado | Borda / lógica | Média | E08, E16, CT-P1 |
| R13 | L14, L16, L33, L34 | números mágicos (0.08, 0.03, 100, 0.90) | Legibilidade | Baixa | inspeção |
| R14 | `processar` L29 | `NaN` descartado em silêncio e `+Infinity` aprovado | Validação / borda | Média | E09, E10 |
| R15 | `processar` L37 | `if (total >= 0)` é sempre verdadeiro: ramo falso morto | Redundância | Baixa | CT-P5 (dublê) |
| R16 | L3–4, L10, L20 | atribuições redundantes (`acrescimo = 0` repetido) | Redundância | Baixa | inspeção |
| R17 | classe | sem Javadoc nem regras documentadas | Documentação | Baixa | inspeção |
| R18 | `processar` | várias responsabilidades e estado mutável não thread-safe | Responsabilidades | Média | inspeção |
| R19 | `processar` L33 | limite VIP exclusivo (`> 100`) sem documentação | Borda / documentação | Baixa | N02, CT-P14 |
| R20 | classe | sem recursos externos (arquivo, conexão) nem segredos: itens de fechamento de recursos não se aplicam | Recursos externos | Baixa | — |

Discussão dos tópicos obrigatórios:

- **Documentação, nomenclatura, organização, legibilidade e responsabilidades.** Os nomes estão em português e são claros (`subtotal`, `acrescimo`, `parcelas`), mas não há nenhum Javadoc (R17). As regras de negócio ficam implícitas: o desconto vem antes do acréscimo, o limite de 100 é exclusivo e o significado do retorno não está escrito em lugar nenhum. As taxas são números mágicos (R13). `processar` acumula soma, desconto, tarifação, aprovação e estado (R18).
- **Validação de entrada, estado dos atributos, condições de borda e retornos.** Nenhum parâmetro é validado (R01, R04, R09, R11). Entradas inválidas são "corrigidas" em silêncio: preço negativo e `NaN` somem (R08, R14), forma de pagamento desconhecida vira 0% (R02, R03). O defeito mais grave é de estado. `aprovado` só recebe `true` (L39) e nunca é reiniciado, e `return aprovado` (L44) devolve esse atributo. Por isso o retorno de uma chamada depende das chamadas anteriores (R05). Nas bordas, o pedido vazio é aprovado com total 0 (R12), `+Infinity` é aprovado (R14) e o subtotal de exatamente 100 não ganha desconto (R19).
- **Recursos externos, fechamento e exceções.** O cenário 3 não abre arquivos nem conexões (R20), então não há recurso a fechar. Já o tratamento de exceções é o ponto crítico: o `catch (RuntimeException e)` vazio (R06), cujo comentário diz que "o estado anterior é preservado", transforma NPE em retorno normal e, por causa de R05, até em aprovação.
- **Segurança, falhas lógicas, redundâncias e boas práticas.** Para pagar 0% no crédito basta enviar `"credito"` em minúsculas (R03). Preços negativos e totais infinitos passam sem erro (R08, R14). A condição `total >= 0` nunca é falsa no código original (R15): o subtotal só soma valores `>= 0` e o acréscimo é `>= 0`. As atribuições `acrescimo = 0` são redundantes (R16), e valores monetários usam `double` (R10).

## 4. Grafos de fluxo de controle e convenções

Os grafos foram desenhados sobre a **versão original**. As imagens são geradas por [diagramas/gerar_grafos.py](diagramas/gerar_grafos.py), arquivo-fonte com a lista de nós e arestas. O script também confere N, E e V(G). Junto das imagens ficam os arquivos `.dot` (Graphviz) e `.svg`.

### Convenções adotadas

| Elemento | Convenção |
|---|---|
| Entrada e saída | nós próprios (cinza): entrada = assinatura do método; saída = `}` de fechamento |
| Comandos sequenciais | um nó por comando ou grupo de linhas sem desvio (ex.: L38–39 formam o nó 12 de `processar`) |
| `if` | nó de decisão (amarelo) com 2 saídas, V e F |
| `for` | separado em inicialização (`i = 0`, nó 3), teste (`i < precos.length`, nó 4, decisão) e incremento (`i++`, nó 7, com aresta de volta ao teste). A aresta F do teste (**e9**) é o **término do laço** |
| `switch` | um nó de decisão com **uma aresta por rótulo**, incluindo o `default` (k saídas contam como k−1 decisões). Não há fall-through: os dois `case` terminam em `break`, e o `default` é o último rótulo |
| `break` | nó próprio com aresta até o comando após o `switch` (`return`, nó 11) |
| `return` | nó próprio ligado à saída |
| `try` | não executa nada, então não é nó. O nó 2 marca o início do bloco |
| `catch` | nó próprio (vermelho, nó 13), ligado a `return aprovado` (nó 14) |
| Condição composta `vip && subtotal > 100` | um único nó de decisão, no nível de comando (McCabe). Separando o curto-circuito, V(G) de `processar` seria 8; os testes CT-P14 (V,F), CT-P15 (F,–) e CT-P4 (V,V) cobrem as três combinações |
| Arestas excepcionais | tracejadas em vermelho, numeradas como as demais e contadas em E |

### Exceções e arestas excepcionais modeladas

| Aresta | De → para | Exceção | Quando ocorre |
|---|---|---|---|
| **e17** | nó 4 (`i < precos.length`) → nó 13 (`catch`) | `NullPointerException` | `precos == null` (1ª avaliação do teste do laço) |
| **e18** | nó 10 (chamada de `calcularAcrescimo`) → nó 13 | `NullPointerException` lançada pelo `switch` de `calcularAcrescimo` e propagada | `pagamento == null`; representa também qualquer outra `RuntimeException` vinda da chamada (exercitada com dublê em CT-P10) |
| **e19** | nó 13 → nó 14 | — | fim do `catch` vazio |

Desvios **não** modelados, com justificativa:

- `ArrayIndexOutOfBoundsException` em `precos[i]` (L29/L30) é impossível, porque o acesso só ocorre depois de `i < precos.length` ser verdadeiro.
- Aritmética com `double` não lança exceção: estouro vira `Infinity` e operações inválidas viram `NaN`, ambos tratados como dados (R14).
- Os demais nós (atribuições de primitivos) não lançam exceção. `Error`s da JVM (`OutOfMemoryError`, `StackOverflowError`) não são `RuntimeException`, não são capturados pelo `catch` e ficam fora do modelo.
- **Em `calcularAcrescimo`**, a NPE do nó 3 (`switch` sobre `null`) **não é aresta deste grafo**, pois o método não tem `try/catch`: a exceção sai do método e é tratada no chamador. Ela foi modelada uma única vez, onde existe tratador (e18 em `processar`), para não contar o mesmo desvio duas vezes. Se fosse desenhada como aresta 3 → saída excepcional, o `switch` teria 4 saídas e V(G) de `calcularAcrescimo` seria 5. O comportamento é verificado pelo teste CT-A8.

### Grafo 1 — `calcularAcrescimo(String pagamento, double subtotal, int parcelas)`

![Grafo de fluxo de calcularAcrescimo](diagramas/grafo_calcularAcrescimo.png)

| Nó | Linha | Conteúdo | | Aresta | De → para | Rótulo |
|---|---|---|---|---|---|---|
| 1 | L6 | entrada | | e1 | 1 → 2 | |
| 2 | L7 | `acrescimo = 0` | | e2 | 2 → 3 | |
| 3 | L8 | `switch (pagamento)` **[decisão, 3 saídas]** | | e3 | 3 → 4 | case "PIX" |
| 4 | L10 | `acrescimo = 0` (PIX) | | e4 | 4 → 5 | |
| 5 | L11 | `break` | | e5 | 5 → 11 | break |
| 6 | L13 | `if (parcelas > 1)` **[decisão]** | | e6 | 3 → 6 | case "CREDITO" |
| 7 | L14 | `acrescimo = subtotal * 0.08` | | e7 | 6 → 7 | V |
| 8 | L16 | `acrescimo = subtotal * 0.03` | | e8 | 6 → 8 | F |
| 9 | L18 | `break` | | e9 | 7 → 9 | |
| 10 | L20 | `acrescimo = 0` (default) | | e10 | 8 → 9 | |
| 11 | L22 | `return acrescimo` | | e11 | 9 → 11 | break |
| 12 | L23 | saída | | e12 | 3 → 10 | default |
| | | | | e13 | 10 → 11 | fim do switch |
| | | | | e14 | 11 → 12 | |

### Grafo 2 — `processar(double[] precos, String pagamento, boolean vip, int parcelas)`

![Grafo de fluxo de processar](diagramas/grafo_processar.png)

| Nó | Linha | Conteúdo | | Aresta | De → para | Rótulo |
|---|---|---|---|---|---|---|
| 1 | L25 | entrada | | e1 | 1 → 2 | |
| 2 | L26–27 | `subtotal = 0`; início do `try` | | e2 | 2 → 3 | |
| 3 | L28 | `int i = 0` | | e3 | 3 → 4 | |
| 4 | L28 | `i < precos.length` **[decisão; NPE]** | | e4 | 4 → 5 | V (entra no laço) |
| 5 | L29 | `if (precos[i] >= 0)` **[decisão]** | | e5 | 5 → 6 | V |
| 6 | L30 | `subtotal += precos[i]` | | e6 | 5 → 7 | F |
| 7 | L28 | `i++` | | e7 | 6 → 7 | |
| 8 | L33 | `if (vip && subtotal > 100)` **[decisão]** | | e8 | 7 → 4 | volta do laço |
| 9 | L34 | `subtotal = subtotal * 0.90` | | e9 | 4 → 8 | F (término do laço) |
| 10 | L36 | `total = subtotal + calcularAcrescimo(...)` **[NPE]** | | e10 | 8 → 9 | V |
| 11 | L37 | `if (total >= 0)` **[decisão]** | | e11 | 8 → 10 | F |
| 12 | L38–39 | `ultimoTotal = total; aprovado = true` | | e12 | 9 → 10 | |
| 13 | L41–43 | `catch (RuntimeException e)` vazio | | e13 | 10 → 11 | normal |
| 14 | L44 | `return aprovado` | | e14 | 11 → 12 | V |
| 15 | L45 | saída | | e15 | 11 → 14 | F |
| | | | | e16 | 12 → 14 | |
| | | | | e17 | 4 → 13 | **exceção**: `precos == null` |
| | | | | e18 | 10 → 13 | **exceção**: `pagamento == null` |
| | | | | e19 | 13 → 14 | fim do catch |
| | | | | e20 | 14 → 15 | |

## 5. Cálculo da complexidade ciclomática V(G)

Fórmula: **V(G) = E − N + 2P**, com P = 1, porque cada grafo de método é um único componente conexo.

### `calcularAcrescimo`

| N | E | P | V(G) = E − N + 2P |
|---|---|---|---|
| 12 | 14 | 1 | 14 − 12 + 2 = **4** |

- **Checagem por decisões.** O nó 3 (`switch`) tem 3 saídas e contribui com 3 − 1 = 2. O nó 6 (`if`) contribui com 1. Assim, V(G) = 2 + 1 + 1 = **4**. Convenção do `switch`: cada rótulo é uma saída, e o `default` conta como rótulo.
- **Checagem por regiões** (grafo planar desenhado; Euler: R = E − N + 2 = 4). As regiões são:
  - R1 = 3→4→5→11 com 3→6→7→9→11 (entre o ramo PIX e o ramo CRÉDITO/V);
  - R2 = 6→7→9 com 6→8→9 (interior do `if`);
  - R3 = 3→6→8→9→11 com 3→10→11 (entre CRÉDITO/F e default);
  - R4 = região externa.

  Total: **4 regiões**.

### `processar`

| N | E | P | V(G) = E − N + 2P |
|---|---|---|---|
| 15 | 20 | 1 | 20 − 15 + 2 = **7** |

- **Checagem por decisões (pontos de desvio).**

  | Nó | Saídas | Contribuição | Observação |
  |---|---|---|---|
  | 4 | 3 (V, F, exceção) | 2 | laço + aresta excepcional e17 |
  | 5 | 2 | 1 | `if` do preço |
  | 8 | 2 | 1 | `if` VIP (condição composta como um predicado) |
  | 10 | 2 (normal, exceção) | 1 | aresta excepcional e18 |
  | 11 | 2 | 1 | `if (total >= 0)` |

  Soma = 6, logo V(G) = 6 + 1 = **7**. Sem as arestas excepcionais, V(G) seria 5 (4 decisões explícitas + 1). As duas arestas excepcionais acrescentam 2 caminhos independentes (CB6 e CB7), que correspondem aos desvios para o `catch`.
- **Checagem por regiões** (R = E − N + 2 = 7). As regiões do desenho são:
  - A = triângulo 5→6→7 / 5→7;
  - B = entre a volta do laço e8 e o caminho 4→5→6→7;
  - C = triângulo 8→9→10 / 8→10;
  - D = triângulo 11→12→14 / 11→14;
  - E = entre e17 e o caminho 4→8→9→10→13 (e9, e10, e12, e18);
  - F = entre e18/e19 e o caminho 10→11→12→14 (e13, e14, e16);
  - G = externa.

  Total: **7 regiões**.

Os três valores (fórmula, decisões e regiões) coincidem nos dois grafos. O script [gerar_grafos.py](diagramas/gerar_grafos.py) recalcula N, E e V(G) a partir da mesma lista de arestas usada no desenho e falha se a fórmula e a contagem por decisões divergirem.

## 6. Caminhos básicos independentes

Cada conjunto tem exatamente V(G) caminhos. Eles foram montados a partir de um caminho-base, invertendo uma decisão por vez, de modo que **cada caminho acrescenta pelo menos uma aresta nova** (critério suficiente de independência linear). O laço é coberto com 0 e com 1 iteração. Não se enumeram todos os caminhos possíveis, que seriam infinitos por causa do laço.

### `calcularAcrescimo` — V(G) = 4

| Caminho | Nós percorridos | Aresta nova | Condição de execução | Resultado previsto |
|---|---|---|---|---|
| C1 | 1-2-3-4-5-11-12 | e3, e4, e5 | `pagamento.equals("PIX")` | 0 |
| C2 | 1-2-3-6-7-9-11-12 | e6, e7, e9, e11 | `"CREDITO"` e `parcelas > 1` | subtotal × 0,08 |
| C3 | 1-2-3-6-8-9-11-12 | e8, e10 | `"CREDITO"` e `parcelas <= 1` | subtotal × 0,03 |
| C4 | 1-2-3-10-11-12 | e12, e13 | `pagamento` não nulo e diferente de `"PIX"`/`"CREDITO"` (com diferença de maiúsculas) | 0 |

Desvio excepcional (fora do grafo, ver seção 4): com `pagamento == null`, o nó 3 lança NPE para o chamador (teste CT-A8).

### `processar` — V(G) = 7

| Caminho | Nós percorridos | Aresta nova | Decisões / iterações / exceções | Resultado previsto |
|---|---|---|---|---|
| CB1 | 1-2-3-4-8-10-11-12-14-15 | (caminho-base) | laço com **0 iterações** (`precos.length == 0`); nó 8 F; nó 10 normal; nó 11 V | `true`, total 0 |
| CB2 | 1-2-3-4-5-6-7-4-8-10-11-12-14-15 | e4, e5, e7, e8 | **1 iteração**, preço `>= 0`; nó 8 F (`!vip` ou subtotal `<= 100`) | `true`, total = soma + acréscimo |
| CB3 | 1-2-3-4-5-7-4-8-10-11-12-14-15 | e6 | 1 iteração, preço negativo (ou `NaN`) é ignorado | `true`, total 0 |
| CB4 | 1-2-3-4-5-6-7-4-8-9-10-11-12-14-15 | e10, e12 | 1 iteração; `vip && subtotal > 100` | `true`, desconto de 10% |
| CB5 | 1-2-3-4-5-6-7-4-8-10-11-14-15 | e15 | `total < 0`: **inviável no código original** (ver 2.6) | `aprovado` inalterado |
| CB6 | 1-2-3-4-13-14-15 | e17 | **exceção**: `precos == null` → NPE no nó 4 | devolve o `aprovado` **anterior** |
| CB7 | 1-2-3-4-5-6-7-4-8-10-13-14-15 | e18 | **exceção**: `pagamento == null` → NPE em `calcularAcrescimo` | devolve o `aprovado` **anterior** |

Em CB5, CB6 e CB7 o retorno depende do estado deixado pela chamada anterior. O mesmo caminho devolve `false` numa instância nova (CT-P6, CT-P7) e `true` depois de uma aprovação (CT-P8, CT-P9, CT-P10). Isso é a manifestação dinâmica do defeito R05.

Quando `processar` percorre o nó 10, ele combina com um dos caminhos C1–C4 de `calcularAcrescimo`. Os testes de interação CT-P11 (CB4 + C2), CT-P12 (CB2 + C3) e CT-P13 (CB2 + C4) cobrem essas combinações.

### Caminhos que dependem de condições difíceis de induzir e uso de dublês (item 2.6)

| Caminho / situação | Por que é difícil | Estratégia usada ou recomendada |
|---|---|---|
| **CB5** (`total < 0`, aresta e15) | Inalcançável com a implementação real: o laço só soma valores `>= 0` e o acréscimo é `>= 0` (R15) | **Stub** por subclasse, `StubAcrescimoNegativo`, que sobrescreve `calcularAcrescimo` e devolve −1000 (CT-P5). É possível porque o método é público e não `final` |
| **CB7 com falha interna inesperada** (qualquer `RuntimeException`, não só NPE) | Exige uma falha que o código real não produz com entradas válidas | **Stub com injeção de falha**, `StubFalhaInterna`, que lança `IllegalStateException` sob demanda (CT-P10) |
| Estado anterior de `aprovado` em CB6/CB7 | O resultado depende da ordem das chamadas na mesma instância | Pré-condição montada no teste (chamada aprovada antes) em CT-P8, CT-P9 e E01/E02 |
| `NaN` / `Infinity` em `precos` | Valores raros, vindos de parsing ou integração | Entradas explícitas `Double.NaN` e `Double.POSITIVE_INFINITY` (E09, E10) |
| Concorrência (R18) | Intercalação de threads não é determinística | Não executado. Recomendação: teste de estresse com `ExecutorService` ou ferramentas como jcstress; na prática, usar uma instância por thread |

Na versão revisada, o cálculo usado por `processar` é um método `private static`, que não pode ser sobrescrito. A decisão `total <= 0` passa a ser alcançável com uma entrada real (`precos = {0}`, teste E16) e não precisa mais de dublê.

## 7. Matriz de casos de teste e resultados

- **Pré-condição comum:** `instância nova` significa um `new ProcessadorPedidos()` sem chamadas anteriores.
- **Formato do resultado:** `retorna X; ultimoTotal=Y` é o retorno do método seguido de `getUltimoTotal()` logo após a chamada; `lanca Exceção` indica que a chamada terminou com essa exceção.
- **Evidência:** cada linha aparece literalmente, com entrada, esperado e observado, no arquivo de log indicado. Ela é reproduzível com `testes/executar-testes.ps1` (seção 2).

### Suíte 1 — caminhos básicos no ORIGINAL ([testes/TestesCaminhos.java](testes/TestesCaminhos.java))

Nesta suíte, o "esperado" é o comportamento **previsto pela leitura do código original** para o caminho forçado (testes de caracterização). O objetivo é provar que cada caminho básico foi exercitado. Por isso eles passam mesmo quando o comportamento é um defeito; os defeitos são cobrados na suíte 2.

Evidência: [evidencias/1-caminhos-original.txt](evidencias/1-caminhos-original.txt). Resultado: **24 casos, 24 passaram.**

| ID | Método | Caminho(s) | Tipo | Pré-condição | Entrada | Esperado | Observado | Situação |
|---|---|---|---|---|---|---|---|---|
| CT-A1 | calcularAcrescimo | C1 | normal | instância nova | `"PIX"`, 100, 1 | retorna 0.0 | retorna 0.0 | Passou |
| CT-A2 | calcularAcrescimo | C2 | normal | instância nova | `"CREDITO"`, 100, 3 | retorna 8.0 | retorna 8.0 | Passou |
| CT-A3 | calcularAcrescimo | C3 | normal | instância nova | `"CREDITO"`, 100, 1 | retorna 3.0 | retorna 3.0 | Passou |
| CT-A4 | calcularAcrescimo | C4 | inválida | instância nova | `"BOLETO"`, 100, 1 | retorna 0.0 | retorna 0.0 | Passou |
| CT-A5 | calcularAcrescimo | C2 | limite | instância nova | `"CREDITO"`, 100, **2** | retorna 8.0 | retorna 8.0 | Passou |
| CT-A6 | calcularAcrescimo | C3 | inválida | instância nova | `"CREDITO"`, 100, **0** | retorna 3.0 | retorna 3.0 | Passou |
| CT-A7 | calcularAcrescimo | C4 | inválida | instância nova | `"credito"`, 100, 3 | retorna 0.0 | retorna 0.0 | Passou |
| CT-A8 | calcularAcrescimo | NPE no nó 3 | erro | instância nova | `null`, 100, 1 | lanca NullPointerException | lanca NullPointerException | Passou |
| CT-P1 | processar | CB1 | limite | instância nova | `{}`, PIX, F, 1 | retorna true; ultimoTotal=0.0 | retorna true; ultimoTotal=0.0 | Passou |
| CT-P2 | processar | CB2 + C1 | normal | instância nova | `{50}`, PIX, F, 1 | retorna true; ultimoTotal=50.0 | retorna true; ultimoTotal=50.0 | Passou |
| CT-P3 | processar | CB3 | inválida | instância nova | `{-10}`, PIX, F, 1 | retorna true; ultimoTotal=0.0 | retorna true; ultimoTotal=0.0 | Passou |
| CT-P4 | processar | CB4 + C1 | normal | instância nova | `{150}`, PIX, **T**, 1 | retorna true; ultimoTotal=135.0 | retorna true; ultimoTotal=135.0 | Passou |
| CT-P5 | processar | CB5 | dublê | `StubAcrescimoNegativo` | `{50}`, PIX, F, 1 | retorna false; ultimoTotal=0.0 | retorna false; ultimoTotal=0.0 | Passou |
| CT-P6 | processar | CB6 | erro | instância nova | `null`, PIX, F, 1 | retorna false; ultimoTotal=0.0 | retorna false; ultimoTotal=0.0 | Passou |
| CT-P7 | processar | CB7 | erro | instância nova | `{50}`, `null`, F, 1 | retorna false; ultimoTotal=0.0 | retorna false; ultimoTotal=0.0 | Passou |
| CT-P8 | processar | CB2 → CB6 | erro + estado | pedido `{50}` PIX aprovado antes | `null`, PIX, F, 1 | retorna true; ultimoTotal=50.0 | retorna true; ultimoTotal=50.0 | Passou ⚠ R05 |
| CT-P9 | processar | CB2 → CB7 | erro + estado | pedido `{50}` PIX aprovado antes | `{80}`, `null`, F, 1 | retorna true; ultimoTotal=50.0 | retorna true; ultimoTotal=50.0 | Passou ⚠ R05 |
| CT-P10 | processar | CB2 → CB7 | dublê + estado | `StubFalhaInterna`, aprovado antes, depois `falhar=true` | `{80}`, PIX, F, 1 | retorna true; ultimoTotal=50.0 | retorna true; ultimoTotal=50.0 | Passou ⚠ R05/R06 |
| CT-P11 | processar | CB4 + C2 | interação | instância nova | `{50,60}`, CREDITO, T, 3 | retorna true; ultimoTotal=106.92 | retorna true; ultimoTotal=106.92 | Passou |
| CT-P12 | processar | CB2 + C3 | interação | instância nova | `{200}`, CREDITO, F, 1 | retorna true; ultimoTotal=206.0 | retorna true; ultimoTotal=206.0 | Passou |
| CT-P13 | processar | CB2 + C4 | interação | instância nova | `{200}`, BOLETO, F, 1 | retorna true; ultimoTotal=200.0 | retorna true; ultimoTotal=200.0 | Passou |
| CT-P14 | processar | CB2 (vip=V, subtotal=100) | limite | instância nova | `{100}`, PIX, T, 1 | retorna true; ultimoTotal=100.0 | retorna true; ultimoTotal=100.0 | Passou |
| CT-P15 | processar | CB2 (vip=F, subtotal>100) | condição | instância nova | `{150}`, PIX, F, 1 | retorna true; ultimoTotal=150.0 | retorna true; ultimoTotal=150.0 | Passou |
| CT-P16 | processar | laço com 3 iterações (V,F,V no nó 5) | iteração | instância nova | `{30,-5,20}`, PIX, F, 1 | retorna true; ultimoTotal=50.0 | retorna true; ultimoTotal=50.0 | Passou |

⚠ = o caminho foi coberto e o comportamento é o previsto pela leitura do código, mas é um **defeito**. A suíte 2 (E01, E02) cobra o comportamento correto.

Cobertura: todos os caminhos básicos (C1–C4 e CB1–CB7), portanto todas as 14 + 20 arestas, incluindo as 3 arestas excepcionais e a volta do laço. Também foram cobertas as três combinações da condição composta do nó 8 e o laço com 0, 1 e 3 iterações.

### Suíte 2 — especificação, ORIGINAL × REVISADO ([testes/TestesEspecificacao.java](testes/TestesEspecificacao.java))

O "esperado" é o **comportamento correto** definido nas recomendações da Etapa 1. A mesma suíte roda nas duas versões.

- Os casos **E\*** demonstram defeitos: falham no original e passam no revisado.
- Os casos **N\*** são regras que precisam ser preservadas (regressão): passam nas duas versões. Eles comparam em centavos para tolerar a imprecisão do `double` original.
- A coluna "Caminho" refere-se ao grafo do **original**.
- `IAE` = `lanca IllegalArgumentException; ultimoTotal=0.0`.

Evidências: [evidencias/2-especificacao-original.txt](evidencias/2-especificacao-original.txt) (8 passaram, 17 falharam) e [evidencias/3-especificacao-revisado.txt](evidencias/3-especificacao-revisado.txt) (25 passaram).

| ID | Ocorr. | Caminho | Pré-condição | Entrada (`processar` salvo indicação) | Esperado | Observado no original | Orig. | Observado no revisado | Rev. |
|---|---|---|---|---|---|---|---|---|---|
| E01 | R05/R06 | CB6 | pedido `{50}` aprovado | `null`, PIX, F, 1 | IAE | retorna true; ultimoTotal=50.0 | **Falhou** | IAE | Passou |
| E02 | R05/R06 | CB7 | pedido `{50}` aprovado | `{80}`, `null`, F, 1 | IAE | retorna true; ultimoTotal=50.0 | **Falhou** | IAE | Passou |
| E03 | R04/R06 | CB6 | instância nova | `null`, PIX, F, 1 | IAE | retorna false; ultimoTotal=0.0 | **Falhou** | IAE | Passou |
| E04 | R01 | NPE nó 3 | instância nova | `calcularAcrescimo(null, 100, 1)` | lanca IllegalArgumentException | lanca NullPointerException | **Falhou** | lanca IllegalArgumentException | Passou |
| E05 | R03 | CB2 + C4 | instância nova | `{100}`, `"credito"`, F, 1 | retorna true; ultimoTotal=103.0 | retorna true; ultimoTotal=100.0 | **Falhou** | retorna true; ultimoTotal=103.0 | Passou |
| E06 | R02 | CB2 + C4 | instância nova | `{100}`, `"BOLETO"`, F, 1 | IAE | retorna true; ultimoTotal=100.0 | **Falhou** | IAE | Passou |
| E07 | R08 | laço V/F no nó 5 | instância nova | `{100,-30}`, PIX, F, 1 | IAE | retorna true; ultimoTotal=100.0 | **Falhou** | IAE | Passou |
| E08 | R12 | CB1 | instância nova | `{}`, PIX, F, 1 | IAE | retorna true; ultimoTotal=0.0 | **Falhou** | IAE | Passou |
| E09 | R14 | CB2 | instância nova | `{+Infinity}`, PIX, F, 1 | IAE | retorna true; ultimoTotal=Infinity | **Falhou** | IAE | Passou |
| E10 | R14 | laço F/V no nó 5 | instância nova | `{NaN,10}`, PIX, F, 1 | IAE | retorna true; ultimoTotal=10.0 | **Falhou** | IAE | Passou |
| E11 | R09 | CB2 + C3 | instância nova | `{100}`, CREDITO, F, **0** | IAE | retorna true; ultimoTotal=103.0 | **Falhou** | IAE | Passou |
| E12 | R09 | CB2 + C1 | instância nova | `{100}`, PIX, F, **3** | IAE | retorna true; ultimoTotal=100.0 | **Falhou** | IAE | Passou |
| E13 | R09 | CB2 + C2 | instância nova | `{100}`, CREDITO, F, **13** | IAE | retorna true; ultimoTotal=108.0 | **Falhou** | IAE | Passou |
| E14 | R10 | CB2 + C1 | instância nova | `{0.1,0.2}`, PIX, F, 1 | retorna true; ultimoTotal=0.3 | retorna true; ultimoTotal=0.30000000000000004 | **Falhou** | retorna true; ultimoTotal=0.3 | Passou |
| E15 | R11 | C3 | instância nova | `calcularAcrescimo("CREDITO", -100, 1)` | lanca IllegalArgumentException | retorna -3.0 | **Falhou** | lanca IllegalArgumentException | Passou |
| E16 | R12/R15 | CB2 | instância nova | `{0}`, PIX, F, 1 | retorna false; ultimoTotal=0.0 | retorna true; ultimoTotal=0.0 | **Falhou** | retorna false; ultimoTotal=0.0 | Passou |
| E17 | R10 | CB4 + C1 | instância nova | `{100.01}`, PIX, T, 1 | retorna true; ultimoTotal=90.01 | retorna true; ultimoTotal=90.009 | **Falhou** | retorna true; ultimoTotal=90.01 | Passou |
| N01 | — | CB4 + C2 | instância nova | `{50,60}`, CREDITO, T, 3 | retorna true; ultimoTotal=106.92 | idem | Passou | idem | Passou |
| N02 | R19 | CB2 (limite VIP) | instância nova | `{100}`, PIX, T, 1 | retorna true; ultimoTotal=100.00 | idem | Passou | idem | Passou |
| N03 | — | CB2 + C3 | instância nova | `{200}`, CREDITO, F, 1 | retorna true; ultimoTotal=206.00 | idem | Passou | idem | Passou |
| N04 | — | CB2 + C2 (limite 2x) | instância nova | `{100}`, CREDITO, F, 2 | retorna true; ultimoTotal=108.00 | idem | Passou | idem | Passou |
| N05 | — | CB2 + C2 (limite 12x) | instância nova | `{100}`, CREDITO, F, 12 | retorna true; ultimoTotal=108.00 | idem | Passou | idem | Passou |
| N06 | — | C1 | instância nova | `calcularAcrescimo("PIX", 100, 1)` | retorna 0.0 | idem | Passou | idem | Passou |
| N07 | R05 | CB2 → CB2 + C3 | pedido `{50}` aprovado | `{80}`, CREDITO, F, 1 | retorna true; ultimoTotal=82.40 | idem | Passou | idem | Passou |
| N08 | — | CB4 + C1 | instância nova | `{150}`, PIX, T, 1 | retorna true; ultimoTotal=135.00 | idem | Passou | idem | Passou |

**Explicação técnica das falhas do legado.**

- **E01/E02:** a exceção é engolida pelo `catch` vazio e `return aprovado` devolve o `true` deixado pelo pedido anterior, junto com o total antigo.
- **E03:** o erro é escondido; o chamador recebe `false` sem nenhuma informação da causa.
- **E04:** um `switch` sobre `String` chama `hashCode()` no valor nulo.
- **E05/E06:** a comparação é exata e sensível a maiúsculas; o `default` devolve 0.
- **E07/E10:** `precos[i] >= 0` descarta negativos e `NaN` em silêncio.
- **E09:** `Infinity >= 0` é verdadeiro.
- **E11–E13:** não há validação de parcelas.
- **E14/E17:** `double` binário não representa 0,1 nem 0,9 exatamente, e não há arredondamento.
- **E15:** não há validação de `subtotal`.
- **E16:** `total >= 0` aprova o valor zero.

## 8. Correções implementadas e comparação antes/depois

O original foi preservado em `original/`. A versão corrigida em [revisado/ProcessadorPedidos.java](revisado/ProcessadorPedidos.java) mantém **as mesmas assinaturas públicas**, o que permite rodar a mesma suíte nas duas versões. Os comentários `[Rnn]` no código ligam cada trecho à ocorrência da planilha.

| Ocorrência | Correção | Teste que comprova |
|---|---|---|
| R05 (crítica) | `processar` reinicia `aprovado = false` e `ultimoTotal = 0,00` **no início de cada chamada**. O estado sempre reflete a última chamada. Foi adicionado `isAprovado()` | E01, E02, N07 |
| R06 (crítica) | O `catch` vazio foi **removido**. Entradas inválidas lançam `IllegalArgumentException` com mensagem que identifica o campo, e exceções inesperadas propagam. Nenhum erro é escondido | E01–E03 |
| R01, R02, R03, R07 | `enum FormaPagamento` com conversão `FormaPagamento.de(String)`: rejeita `null` ou vazio, normaliza com `trim()` + `toUpperCase(Locale.ROOT)` e rejeita valores desconhecidos | E04, E05, E06 |
| R04, R08, R12, R14 | `somarPrecos` rejeita `null`, lista vazia, preço negativo, `NaN` e infinito, informando o índice (`precos[1] nao pode ser negativo`) | E03, E07–E10 |
| R09 | `validarParcelas`: 1 ≤ parcelas ≤ `MAX_PARCELAS` (12); PIX exige exatamente 1 | E11–E13, N04, N05 |
| R10 | Cálculo em `BigDecimal`, com escala 2 e `RoundingMode.HALF_UP`. `getUltimoTotalExato()` expõe o valor sem perda | E14, E17 |
| R11 | `calcularAcrescimo` público valida `subtotal` (finito e `>= 0`) | E15 |
| R15, R12 | `if (total >= 0)`, que era sempre verdadeiro, virou `if (total.signum() <= 0) return false`, uma regra com significado: pedido de valor zero não é aprovado | E16 |
| R13, R16, R17 | Constantes nomeadas, remoção de redundâncias, Javadoc com regras e premissas | inspeção |
| R18 | Responsabilidades extraídas em métodos auxiliares; não thread-safety documentada no Javadoc da classe | inspeção |
| R19 | Regra **mantida** (limite exclusivo de 100) e documentada; coberta por teste de regressão | N02 |

**Premissas da revisão** (escolhas de projeto, documentadas no Javadoc):

- comparação de forma de pagamento sem diferenciar maiúsculas/minúsculas;
- máximo de 12 parcelas;
- arredondamento `HALF_UP` para centavos;
- pedido com total zero não aprovado.

As regras de negócio originais foram preservadas: desconto VIP de 10% acima de 100, acréscimo calculado depois do desconto e taxas de 0%, 3% e 8%. Os testes N01–N08 passam nas duas versões.

### Comparação

| Aspecto | Original | Revisado |
|---|---|---|
| **Segurança** | Taxa de crédito burlável com `"credito"` (R03); forma de pagamento inexistente aceita (R02); preço negativo e `Infinity` aceitos | Entrada validada na fronteira (fail-fast); valores fora do domínio são rejeitados com mensagem |
| **Confiabilidade** | Retorno depende de chamadas anteriores (R05); totais com erro de ponto flutuante (R10) | Cada chamada é independente; valores monetários exatos em centavos |
| **Tratamento de erros** | `catch (RuntimeException)` vazio; NPE vira `false` ou até `true` | Sem `catch` vazio; `IllegalArgumentException` com mensagem clara; o estado fica consistente (0,00 / não aprovado) após falha |
| **Legibilidade** | Números mágicos, sem documentação, um método com 5 responsabilidades | Constantes nomeadas, Javadoc, métodos pequenos com uma responsabilidade cada |
| **Testabilidade** | Ramo `total < 0` só alcançável com dublê | Todas as decisões alcançáveis com entradas reais |

### Mudança de complexidade ciclomática

V(G) da versão revisada, calculado por decisões. Ela não tem `try/catch`, então não há arestas excepcionais internas; os `throw` são nós terminais.

| Método (revisado) | Decisões | V(G) |
|---|---|---|
| `processar` | `if (vip && …)`, `if (total <= 0)` | **3** (original: 7) |
| `calcularAcrescimo(String, double, int)` público | nenhuma (delega) | **1** (original: 4) |
| `calcularAcrescimo(FormaPagamento, …)` privado | `switch` (3 rótulos) + ternário | 4 |
| `FormaPagamento.de` | `if` nulo/vazio, `for`, `if` igual | 4 |
| `validarParcelas` | 3 `if` | 4 |
| `somarPrecos` | 2 `if` + `for` | 4 |
| `paraValorMonetario` | 2 `if` | 3 |
| `arredondar` | — | 1 |
| **Soma** | | **24** (original: 4 + 7 = **11**) |

A complexidade **por método** caiu: `processar` passou de 7 para 3 e o `calcularAcrescimo` público, de 4 para 1. A complexidade **total** da classe subiu de 11 para 24, porque a validação, antes inexistente, gera novas decisões. Isso confirma a observação do enunciado de que é possível melhorar o código sem reduzir V(G). As decisões adicionadas são de validação explícita: cada uma substitui um comportamento silencioso e incorreto do original e é coberta por um caso E\*. Os 3 caminhos básicos do `processar` revisado são cobertos por N03 (VIP F, aprovado), N08 (VIP V, aprovado) e E16 (total zero, não aprovado).

## 9. Limitações

- **Cobertura não medida por ferramenta.** A cobertura dos caminhos foi garantida pelo projeto dos casos (um caso por caminho básico, conferido pela saída), e não por uma ferramenta como JaCoCo. Isso evitou dependências externas. Para medir, basta adicionar o agente do JaCoCo à execução da suíte 1.
- **Framework de teste próprio.** Os testes usam um mini-framework próprio (`Verificador.java`) em vez de JUnit, para que o procedimento rode só com o JDK. Os critérios são os mesmos: entrada, pré-condição, esperado, observado e situação.
- **Modelo da planilha.** O modelo `PLANO DE TESTE.xlsx` da disciplina não estava disponível. A planilha entregue foi montada com as colunas exigidas no enunciado (localização, descrição, categoria, severidade com justificativa, risco, recomendação), em uma única aba, **CAIXA BRANCO (ESTÁTICO)**. Se o modelo oficial tiver outro layout, o conteúdo deve ser transposto para ele, deixando as demais abas vazias.
- **Imprecisão do `double` no original.** Os testes de regressão N\* comparam em centavos. Os casos E14 e E17 comparam o valor exato de propósito, para evidenciar R10.
- **Concorrência.** Não foi testada (seção 6, item 2.6). A classe revisada continua não thread-safe, e isso está documentado.
- **Regras de negócio.** As regras ausentes no código-base (máximo de parcelas, total zero, comparação sem diferenciar maiúsculas) são premissas da revisão e devem ser validadas com o responsável pelo negócio.
- **Linha 1 do original.** Ela não aparece na imagem fornecida e foi mantida em branco, para que a numeração das demais linhas coincida com a do enunciado.

## 10. Conclusão e referências

A análise mostrou que o principal risco do código legado não estava em uma decisão isolada, mas na **combinação de estado persistente com o `catch` vazio** (R05 + R06). O grafo de `processar` deixa isso visível: as arestas excepcionais e17/e18 levam ao mesmo `return aprovado` que o fluxo normal, e o valor devolvido depende de chamadas anteriores. O cálculo de V(G) = 7 só foi possível porque essas arestas foram modeladas; sem elas, os caminhos CB6 e CB7, justamente os que revelam o defeito crítico, ficariam fora do plano de testes.

A modelagem também revelou um ramo inalcançável (`total < 0`, CB5), coberto apenas com dublê. A versão revisada eliminou os comportamentos silenciosos, preservou as regras de negócio (testes N\* verdes nas duas versões) e trocou complexidade "acidental" concentrada em um método por decisões de validação explícitas e testadas.

**Referências**

- McCABE, T. J. *A Complexity Measure*. IEEE Transactions on Software Engineering, SE-2(4), 1976.
- PRESSMAN, R. S.; MAXIM, B. R. *Engenharia de Software: uma abordagem profissional*. 8. ed. AMGH, 2016 (cap. teste de caixa branca: caminho básico e complexidade ciclomática).
- MYERS, G. J.; SANDLER, C.; BADGETT, T. *The Art of Software Testing*. 3. ed. Wiley, 2011.
- Oracle. *The Java Language Specification, Java SE 21* — §14.11 (switch statement; `NullPointerException` com seletor nulo) e §14.20 (try statement).
- Oracle. *Java SE 21 API* — `java.math.BigDecimal`, `java.math.RoundingMode`.
