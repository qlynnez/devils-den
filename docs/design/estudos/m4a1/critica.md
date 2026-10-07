# Revisão do desenho do M4A1: o que falta, o que se contradiz, os riscos e o que perguntar ao dono

Não editei nenhum arquivo do projeto. As afirmações sobre o código foram conferidas no disco em 06/10/2026, depois do merge bdbdff2 e com as mudanças ainda não commitadas do mod Carros. Abreviações: `R/` = `mods/ruinas/src/main/java/com/devilsden/ruinas/`; `C/` = `mods/carros/src/main/java/com/devilsden/carros/`.

## 0. O que trava a implementação

1. **A bitola tem quatro versões.** O juiz usa 1 coluna. O trilho usa 24 px em 3 colunas. A cancela põe os boletos na borda do bloco (14,5 px). Os trens usam 12 px. O metrô usa 1 bloco por via. Isso afeta o bloco, a passagem, os trens e o cais.
2. **A altura do trilho tem três versões.** O trilho sobe em camadas de 2 px. Os trens usam `Frota.degrau` + 2/16. Os pátios põem o TRILHO num bloco cheio em H. A doca fica até 1 bloco fora do piso do vagão.
3. **Os canais do `dado` não só colidem no número: já estão correlacionados no código de hoje** (item 2.5).
4. **Há um ciclo entre o aeroporto e os galpões** (item 2.6).
5. **Há dois riscos de dependência da ordem dos chunks:** comparar `Trecho` por identidade (3.1) e fixar a altura do nó tarde demais (3.2).

---

## 1. O que o dono pediu e ficou de fora (ou coberto pela metade)

O pedido está em `docs/design/01-capitulo-1-ambientacao.md:340-361`.

| # | pedido do dono | o que o desenho faz | correção proposta |
|---|---|---|---|
| 1.1 | Linhas que "**passam** pelas grandes cidades" | O juiz põe a linha terminando fora do círculo em ~71% das metrópoles com trem. Ela passa ao lado só em ~29% (pátio de passagem) | Fica como decisão D2. Antes de mostrar ao dono, medir os 29% **com** os testes de rodovia, de vulcão e dos 15° das saídas. A simulação do juiz é de topologia e não sei se ela inclui esses testes |
| 1.2 | Estações de passageiros "só nas cidades menores (nas megalópoles, o metrô faz esse papel)" | Com o corte do metrô em raio 465, **63% das metrópoles ficam sem metrô e sem estação**: a cidade grande sem transporte de passageiros nenhum | Fica como decisão D3: metrô em toda metrópole, com a rede crescendo com o raio (o corte 380 já foi medido: 1,35 por 100 km², 54% com 1 linha). A outra saída é uma estação no pátio das metrópoles sem metrô |
| 1.3 | Galpões "junto às ferrovias" | Só na borda das metrópoles, e só nos pátios cardeais, mais 1 armazém em 35% das estações. Nada ao longo da linha. Mesmo com a penalidade de 30°, 18,6% das metrópoles com trem ficam sem galpão | Fica como decisão D4. A leitura dos pátios ("destino final" = a cidade) é defensável, mas é leitura do agente |
| 1.4 | "A cada 10 galpões, 2 trens e 2 maquinários" | Está coberto, mas por **duas regras e duas listas de máquinas** que se contradizem | Ver o item 2.7 |
| 1.5 | Metrô "subterrâneo" | O metrô traz uma opção B de "superfície". A frase não está registrada (`01:348-349`, memória `transportes-m4a1`) | Não implementar a B sem o dono. Por padrão vale a leitura A: os "trens de superfície" são a ferrovia |
| 1.6 | O princípio do dono: nada com cara de padrão ([[nada-com-cara-de-padrao]]) | Algumas plantas saem iguais em todos os casos (ver abaixo) | Uma chance por objeto em cada caso, medida no teste |
| 1.7 | Roteiro (`02:473`): "a escada na calçada" do metrô | O metrô põe a escada no lote ao lado, porque a calçada da avenida tem 2 blocos | Corrigir o roteiro se o dono aprovar. Não pedi a decisão a ele: é medida, não gosto |

**O que sai igual em todos (item 1.6):**
- **No aeroporto:** uma pista só, sempre paralela à cidade, com o terminal sempre no ponto mais perto dela. Variar: no internacional, uma 2ª pista cruzada em ~30%; o terminal deslocado ao longo de u; os hangares de um lado ou dos dois.
- **Na fila de galpões:** sempre começa com ARMAZEM e alterna rigidamente com o pátio de carga. Sortear o primeiro e permitir dois armazéns seguidos.
- **No acesso do metrô:** a escada tem sempre a mesma geometria. Variar o lado do patamar e o comprimento.

---

## 2. Contradições entre as partes

### 2.1 A bitola e a largura do bloco

**As versões:**

| parte | o que diz |
|---|---|
| juiz | TRILHO de 1 coluna, RUMO 0-7, JSON com 4 modelos |
| trilho | 24 px entre eixos (1,5 m), coroa de 3 colunas (5 na diagonal), modelos feitos em código |
| cancela | boletos em x 0,25-1,75 e 14,25-15,75 (14,5 px, ~0,9 m) |
| trens | `BITOLA_PX = 12` (trilhos em x 1-3 e 13-15), corpo de 2,9 m |
| pátios | "~0,8 nas bordas" |
| metrô | `TRILHO_DE_METRO` de 1 bloco por via, em l = ±2 |

**Correção:**
- Uma constante só, `GeometriaDoTrilho.MEIA_BITOLA` (mais `MEIO_DORMENTE`), lida pelo TRILHO, pela passagem, pelo PARA_CHOQUE, pelos truques dos trens e pela vitrine.
- A arquitetura do "bloco dono" do trilho serve para as duas bitolas. A coroa de 3 colunas fica igual nas duas, porque o dormente ocupa ±1,25 ou ±1,0.
- O `/dd ferrovia vitrine` mostra as duas lado a lado, e o dono escolhe (D1).
- O metrô usa a mesma constante ou declara que a dele é outra.

### 2.2 A altura do trilho (o contrato vertical)

**As versões:**

| parte | regra | o que dá num pátio plano em H |
|---|---|---|
| trilho (topo do lastro em px) | `T_px = 2·round(8·altura)`; topo do trilho = T + 3 px | topo do trilho em H + 0,19; piso do vagão (+1,25) em **H + 1,44** |
| trens | `Frota.degrau(altura) + 2/16`, em degraus de meio bloco (`C/Frota.java:371-373`) | o trem flutua ou afunda até 7 px contra o lastro em camadas |
| pátios | TRILHO em y = H com o topo em H + 1; deque do cais em ly = 1 | topo do deque em **H + 2** |
| trens | a doca em h + 2,5 | **H + 2,5** |

**Correção:**
- Uma função só, `Trilhos.topoDoTrilho(Trilho, s)` (em px, a regra do trilho), usada pelos trens no lugar do `Frota.degrau`.
- Com o pátio em H (topo do lastro), o piso do vagão fica em H + 1,44. O cais fica com o topo em **H + 1,5**: bloco cheio em H e laje em H + 1. A diferença é de 0,06.
- O piso do armazém acompanha o cais.

### 2.3 O que é um pátio no código

**As versões:**

| parte | o pátio é |
|---|---|
| juiz | um `Trilho` com `vias` e `meiaEsquerda`/`meiaDireita` |
| trilho | cada via é um `Trilho` próprio, e o `Desenho` faz a escada de cada via |
| pátios | a via de carga é "mais uma via", achada por `meiaDoLado(patio, lado)` |
| trens | `Trilho.desvioDaVia(int k)` |

**Correção:** um `record Patio(Trilho principal, List<Trilho> vias, double meiaEsquerda, double meiaDireita, double H)`. Cada via (a de carga também) é um `Trilho` de papel PATIO. `Patio.desvio(k)` serve os trens, e a `folga()` sai do envelope do pátio.

### 2.4 A passagem de nível: dois blocos, duas regras, duas cancelas, duas placas

| tema | juiz | trilho | cancela | adotar |
|---|---|---|---|---|
| bloco na pista | `ASFALTO_COM_TRILHO` (RUMO, METADE) | `PASSAGEM` + `TRILHO_NA_PASSAGEM` (76 formas) | `ASFALTO_COM_TRILHO` (PISO, RUMO, METADE), JSON | a geometria de `TRILHO_NA_PASSAGEM` (as cordas, a bitola de 2.1), com a propriedade PISO da cancela (o asfalto lido na coluna, ou o painel de concreto) |
| regra do NÍVEL | −16 ≤ Δ ≤ 8, θ ≥ 20°, rodovia ≤ 1 em 6; POR BAIXO só sob ponte | — | −10 ≤ Δ ≤ 8, θ ≥ 25°, R ≤ 1 bloco, mais o caixão POR BAIXO | a da cancela: na mesma amostra, CORTADA cai de 12,7% para 0,4% |
| lugar do mastro | borda + 0,5 (no talude) | — | borda − 0,5 (o acostamento, a coluna dos postes, `R/estrada/Estrada.java:384-385`) | o da cancela, com as reservas |
| a cancela | braço no eixo do mundo, 4 blocos | bloco com FACING 4 e partes {poste, braço, ponta, quebrada}, em JSON | `CancelaBlockEntity` + renderizador, lança em qualquer ângulo | decisão D5 (renderizador ou blocos). Fica **um** bloco `cancela` |
| a cruz | placa de 10 a 15 blocos antes | `PLACA_DA_CRUZ` sobre a classe `Placa` | a cruz no mastro e a placa de aviso de 40 a 70 blocos antes | a da cancela. O trilho fica com o molde de recorte (a chapa sem borda) |
| SOB A PONTE | `hi = asfalto − 6` | `T ≤ ⌊greide⌋ − 6` | `hi = asfalto mínimo − 6` | `T ≤ ⌊asfalto mínimo⌋ − 6`. A locomotiva de 4,25 m passa com 0,56 de folga |

Há também uma contradição dentro da própria cancela:
- O invariante 3 da cancela diz que um trilho cruzando uma rua vira CORTADA.
- O pedido 6b dos pátios põe a rua J→K cruzando o pátio de passagem em nível.

**Correção:** essa rua fica como exceção explícita. É NÍVEL sem cancela, plano em H, feita pelo `Trilhos` a partir das `colunas` da Estrada, e não pelo `Passagens.achar`, que só vê as rodovias da rede.

### 2.5 Os canais do `dado` e a correlação que já existe

O `dado(a, b, c)` (`R/povoado/Povoados.java:469-471`) dá o **mesmo número** para a mesma trinca. Com o mesmo `a`, o canal não basta para separar dois sistemas.

**Correlações reais:**
- **O centro da metrópole é a própria metrópole.** A planta devolve `metro` como o nó do centro (`R/cidade/PlantaDaMetropole.java:413-414`). A Sinalização sorteia nesse nó:
  - `dado(sn, 0, 801)`: o semáforo (`R/estrada/Sinalizacao.java:538`);
  - `(sn, 0, 803)`: a ordem dos postes (`:551`);
  - `(sn, 0, 802)`: quantos postes (`:576`);
  - `(sn, 0, 806)`: arrasado (`:578`).

  O juiz usa `dado(m.semente, 0, 802)` para o `SEM_FERROVIA` e `(m.semente, 0, 803)` para a passagem. Consequência: **toda metrópole sem trem tem q < 0,10**. Se a praça tiver semáforo, ela fica sempre com 2 postes.
- **Na vila** (`R/cidade/PlantaDaVila.java:177-179`), o nó do centro também é a vila. O `C_RAMAL = (v.semente, 0, 811)` do juiz cai em `dado(sn, k, 811)` (`Sinalizacao.java:693`) quando k = 0.
- **Metrô contra aeroporto.** O metrô usa 901 a 916 sobre `sm = metro.semente()` (`PlantaDaMetropole.java:110`). O aeroporto usa `dado(m.semente, 0, 901/902/903…)`. Toda cidade com aeroporto tem metrô, então o giro do aeroporto pode sair preso ao tamanho da rede do metrô.
- **Os números se repetem:**
  - Sinalização 801-863 (`:47`) e Mobiliário 899;
  - juiz 801-840 e acima;
  - trilho 901-945;
  - cancela 900-979;
  - pátios 850-877;
  - trens 851-879;
  - metrô 901-945;
  - aeroporto 901-949.

**Correção:**
1. Todo subsistema novo sorteia sobre uma semente com sal próprio: `s = mistura(semente ^ SAL_X)`, nunca a semente crua do povoado.
2. Uma tabela única de canais (uma classe `Canais` ou uma tabela no doc 08), com as faixas: ferrovia 1000-1099, passagem 1100-1149, pátios e estações 1150-1199, metrô 1200-1299, aeroporto 1300-1399. O Carros continua com o `SplittableRandom` com sal próprio.
3. O teste dos canais confere os **pares (sal, canal)**, não só o número.

### 2.6 O anel em volta da metrópole e a ordem de leitura

**Quem disputa o anel:**

| quem | onde fica |
|---|---|
| pátio terminal (juiz) | a partir de raio + 48 |
| pátio de passagem (juiz) | raio + 64 |
| testa do pátio | raio + 30 a raio + 46 |
| acesso E→J do pátio | raio a raio + 24 |
| pátio do metrô B | raio + 200 a raio + 450, nos cardeais |
| cerca do aeroporto | raio + 160 a raio + 560 |

**O ciclo:**
- O aeroporto diz que "o M4A1b (galpões e estações) evita o aeroporto".
- Mas as filas e as reservas dos galpões são nível 1 da `Ferrovias`, e o roteador desvia delas (pedido 3 dos pátios).
- O `Aeroportos.sitio` lê `ferrovias.trilhosPerto`. Então: sítio → linha → reservas (filas) → aeroporto. **É um ciclo.**

**Os furos:**
- O metrô B diz "aeroporto depois da B", mas o aeroporto não lê a B. A cerca e o pátio do metrô podem se sobrepor.
- O teste (e) do aeroporto pede só ≥ 30 do **trilho**. A fila de galpões vai até ~60 do eixo do pátio, e a estação da parada vai até ~30 do lado da vila. **A estrada do aeroporto pode atravessar a fila ou a estação.**

**Correção, uma ordem só, sem volta:**
1. `Povoados` (a rede pura);
2. `Ferrovias`, nível 1: portas, filas, reservas, estações, linhas e ramais;
3. a superfície do metrô (se o dono quiser);
4. `Aeroportos.sitio`, que lê **as reservas** do nível 1 e as da B, e não só os trilhos;
5. as plantas;
6. o Carros.

Ninguém antes do aeroporto o lê. Sai a frase dos pátios.

### 2.7 A proporção do dono e o que é "maquinário"

| tema | pátios | trens |
|---|---|---|
| a regra | `floor(0,2·G + u)` por lugar (metrópole ou estação) | um sorteio de 20% por galpão |
| a densidade | 3,06 galpões e 0,61 trem por 100 km² (medido) | 8,5 galpões e 1,7 trem (estimado com G = 5 por pátio) |
| onde fica o trem | 45 parado / 20 descarrilado no pátio / 35 na linha | 50 pátio / 35 linha / 15 garganta |
| na linha | de 400 a min(4.000; L/2 − 100) | de 300 a min(L/2 − 100; 6.000) |
| as máquinas | PÓRTICO (conta), caminhão-guindaste, pá-carregadeira, empilhadeira de contêiner, guindaste ferroviário, socadora | empilhadeira, reach stacker, auto de linha, guindaste. O pórtico em blocos não conta |
| o contêiner | bloco `CONTEINER` com COR | veículo `CONTEINER_20`/`_40` |

**Correção:**
- A **contagem** vem da `PlantaDoPatio` (a regra dos pátios, por lugar, com o erro < 1).
- O **lugar e a pose** vêm do Carros (o detalhe dos trens: a garganta, a sanfona).
- A densidade que vale é a medida dos pátios.
- Uma lista só de máquinas, com o PÓRTICO contando ou não por decisão escrita. O caminhão-guindaste e a pá-carregadeira ainda não existem como modelo.
- O contêiner é veículo só em cima do vagão e na garra do reach stacker. A pilha do pátio é de blocos (barata, sem BE).

### 2.8 Outros desencontros pequenos

| tema | as versões | correção |
|---|---|---|
| `ALCANCE` do Carros | o metrô sobe de 7 para 9; os trens pedem 11 e reescrevem o `acharMestre` (`C/TipoDeCarro.java:80`) | adotar a dos trens: `acharMestre` pela lista de BEs do chunk, e `ALCANCE` calculado do maior meio comprimento do enum |
| `Mistura.PESOS[t.ordinal()]` (`C/Mistura.java:40`) | o metrô põe uma linha de zeros; os trens põem `if (!t.categoria.daRua()) return 0;` | a dos trens |
| o envelope do perfil | juiz: O(n·k) com passo fixo; cancela: passo variável (as estações inseridas); metrô: `Envelope` O(n) com `sub[]` | uma classe `Envelope` (a do metrô), usada pelo `PerfilDoTrilho` e pelo metrô |
| o ramal | juiz: porta octilinear, 128 blocos retos, saída a 45°; trilho: saída pela corda de 1/4; pátios: porta só cardeal e os últimos 160 planos | porta cardeal, 160 blocos planos e saída pela corda de 1/4 |
| o rumo do pátio | juiz: penalidade de 10°; pátios: 30°, com medida | 30° |
| a ordem no chunk | cada parte escreveu a sua | Terraplenagem → `ChaoDoAeroporto.aplainar` → ruas e rodovias (com o acesso do aeroporto e as ruas do pátio) → Trilhos (com a passagem e os mastros) → postes (pulam o trilho e as reservas) → `ChaoDoAeroporto.mobiliar` → Construcao → Mobiliario → ObrasDoMetro → DEPOIS. Hoje: `R/estrada/Estrada.java:115`, `:116-127`, `:130`, `:133`, `:134-136` |
| os `switch` exaustivos da `Frota` | o juiz cita `:97` e `:127` | são **três**, em `C/Frota.java:232`, `:238` e `:256`. O de `:256` (o `lado`) também para de compilar com `Via.FERROVIA` |
| "os testes de hoje passam sem mudança" (juiz) | falso | `LeitoTest.java:87-91` percorre `Via.values()` e só pula a RODOVIA. Com a FERROVIA, ele monta uma cruz de ferrovias e espera CALCADA. Correção: pular `!v.rua()` |
| as reservas da passagem | a cancela propõe um registro `Reserva` novo | ele já existe: `List<double[]>` {s0, s1, l0, l1} por trecho (`C/Frota.java:81`, `:150-153`, `:202`). `Ferrovias.reservasDaRodovia(t)` só soma ao `Sinalizacao.reservas(t)`, no mesmo formato |
| o enum `Predio.Tipo` | os pátios e o aeroporto acrescentam 4 a 5 tipos cada | uma mudança só, no fim do enum. `estabelecimento()` é `ordinal ≥ LOJA` (`R/cidade/Predio.java:44-46`), então todos os tipos novos contam como estabelecimento |

---

## 3. Riscos técnicos

**3.1 Comparar `Trecho` por identidade quebra conforme a ordem dos chunks**
- **Onde:** o `alturaNaPassagem` da cancela usa `rod.trecho() == p.rodovia()`.
- **Por quê:**
  - o `cacheDeTrechos` do Povoados é um LRU de 1.024 (`R/povoado/Povoados.java:104-109`) e recria o `Trecho` depois do despejo (`:287-303`);
  - `Trecho` é um record com arrays, e o `equals` compara as referências dos arrays;
  - a passagem guardada no `PerfilDoTrilho` (LRU de 4.096) e a `Coluna` vinda do `Rodovias.porRegiao` podem ser instâncias diferentes.
- **O efeito:** o trilho sai do asfalto e fica um degrau na pista.
- **Correção:** comparar `semente()` em todo lugar novo. Teste: uma instância nova com o cache esvaziado entre a construção do perfil e a do chunk.

**3.2 Fixar a altura do nó tarde demais**
- **O aeroporto:** o `Rodovias.daRegiao` passa a devolver o trecho do acesso (`acessosPerto`). Se a Frota ou a Estrada pedirem `greide.altura(acesso)` antes da `PlantaDoAeroporto` fixar H:
  - `alturaDoNo` guarda o chão natural (`computeIfAbsent`, `R/estrada/Greide.java:98-109`);
  - o perfil fica guardado com a ponta errada (`:111-116`);
  - o `fixarAltura` que vem depois (`:93-95`) não apaga o perfil;
  - resultado: um degrau no portão, ou não, conforme a ordem dos chunks.
- **O pátio:** o mesmo vale para os nós J, K e L e para o E.
- **Correção:**
  - o trecho só sai da planta que fixa a altura: o `acessosPerto` passa pela `PlantaDoAeroporto`;
  - o nó sintético reaproveita o nó da planta (o E é o nó da avenida, com a mesma semente).
- **Teste:** numa instância nova, pedir o perfil do acesso **antes** da planta dá o mesmo valor que pedir depois.

**3.3 `computeIfAbsent` recursivo na planta da metrópole**
- A `plantaDaMetropole` é um `computeIfAbsent` (`R/estrada/Rodovias.java:238-244`), e o metrô e o acesso do aeroporto rodam dentro dele.
- Se o `sitio` ou a `PlantaDoAeroporto` chamarem, de qualquer jeito, uma planta de metrópole, o `ConcurrentHashMap` lança "Recursive update" ou trava. Caminhos que levam a ela: `Rodovias.trechosPerto` (`:167-173`) e `faixaConstruida` (`:179`).
- **Correção:**
  - o sítio só usa `povoados.trechosPerto` e o nível 1 da `Ferrovias`;
  - o padrão "get, calcular fora, `putIfAbsent`" em todo mapa novo. O `GUARDADOS.computeIfAbsent` do esboço do `TrensDoMetro` também.
- **Teste:** 8 threads pedindo a planta de uma metrópole com aeroporto.

**3.4 A linha colada na rodovia**
- A rodovia e a ferrovia ligam os mesmos pares de metrópoles. O juiz pôs o `SAL_LINHA` por isso.
- O A* não tem a rodovia como obstáculo. Num trecho paralelo a menos de 20 a 40 blocos:
  - os taludes se sobrepõem;
  - os postos são recusados;
  - os cruzamentos saem rasantes (θ < 25° em 9,1%).
- **Correção:**
  - um custo no roteador para os nós a menos de 48 de uma rodovia da rede, menos na aproximação de um cruzamento a ≥ 45°;
  - um teste: km de trilho a menos de 30 de rodovia ≤ 1%.

**3.5 O ramal entra onde as rodovias da vila chegam**
- As rodovias convergem na vila, e os 160 blocos finais do ramal são radiais e planos.
- **Correção:** a reserva da estação fica a ≥ 16 das rodovias, e todo cruzamento nos últimos 400 blocos tem θ ≥ 45°. Senão, não há ramal.

**3.6 Carros e trens na passagem**
- **O carro comum:** a `Pegada` começa em `floor(base + 0,5)` (`C/Pegada.java`, `celulas`). O carro de rodas sobre a laje começa em h + 1 e não apaga o trilho; aqui a cancela está certa.
- **O carro enterrado ou sem rodas:** começa em h, e a célula do meio "entra sempre" (`C/Estacionar.java`, `mestre`). Ela apaga o `TRILHO_NA_PASSAGEM`.
- **O carro do barranco** (`Apoio.TALUDE`) pode cair na rampa do trilho, dentro do talude da rodovia.
- **Correção:** reservar a zona de NÍVEL inteira para os carros enterrados e de barranco. Só o "carro de rodas no asfalto" fica, se o dono quiser a cena (D5).
- **Os trens:** com as camadas do trilho e n ≤ 2, as colunas dos truques caem no bloco do dono. Os pedaços não entram, porque o bloco não está livre. Teste: a célula do meio do veículo de trilho (o meio do estrado) fica ≥ Y do dono + 1.

**3.7 O desenho dobrado vale para a cancela também**
- Conferido em `ChunkRenderDispatcher.java:652-659`: o BE com `shouldRenderOffScreen` entra nas duas listas.
- O `CancelaRenderer` proposto pede `true`.
- **Correção:** a guarda do quadro e o frustum (o esboço dos trens) num ajudante comum a todos os renderizadores: carros, trens e cancela.

**3.8 O custo da primeira visita**

| o quê | custo |
|---|---|
| planta da metrópole (hoje) | 5,4 s |
| aeroporto (H e acesso) | +0,25 a 0,45 s |
| pátio | +0,1 a 0,3 s |
| perfil de cada linha | +0,4 s |
| greide de cada rodovia cruzada | +0,3 s |
| **total** | **~7 s** |

- Além disso, a `Frota` e os postes passam a pedir `reservasDaRodovia` para a rodovia **inteira** (até 12 km), o que dispara o A* das linhas ao longo dela.
- **Correção:**
  - as reservas só por geometria (a cancela já faz assim), sem nunca chamar o `PerfilDoTrilho` da `Frota` nem dos postes;
  - medir com `Rodovias.custo()` na rodada 1.

**3.9 O sinal das rotações**
- O yRot do truque, o xRot da lança do reach stacker e o yaw da cancela são rotações de `ModelPart`. Pela lição `o-modelo-invertido-inverte-a-rotacao`, o sinal em X e em Y inverte.
- O `anguloDoJogo` do trilho tem outra convenção.
- **Correção:** cada uma escrita num lugar só (`a-convencao-do-sinal-mora-num-lugar-so`), com o teste dos cantos no caso torto.

**3.10 O que conferi e está certo**
- `BlockElementRotation` é um record (origin, eixo, ângulo, rescale).
- A trava de −16 a 32 fica só no `Deserializer` do `BlockElement` (`:155-177`).
- Então o modelo do trilho feito em código não precisa de Indium.

---

## 4. Decisões para o dono

| # | pergunta | o que eu recomendo |
|---|---|---|
| D1 | **A bitola**, pela foto da vitrine com as duas lado a lado: métrica (trilho de 1 bloco, vagão de 3 sobrando um bloco de cada lado, como no Brasil) ou larga (3 colunas)? | O código é o mesmo; só muda uma constante |
| D2 | **O trem nas metrópoles:** termina num pátio fora do círculo (a exceção à lição da primeira rua), passa ao lado em ~29% e falta em 14% das metrópoles. Ou "passa por dentro" de mais cidades? | Pátio fora, com a passagem conferida depois dos testes de rodovia (1.1) |
| D3 | **O metrô:** em toda metrópole (a rede pelo tamanho) ou só nas maiores (37%)? E o que eram os "trens de superfície"? | Toda metrópole, porque fecha o "nas megalópoles, o metrô faz esse papel"; a superfície só se ele confirmar |
| D4 | **Os galpões:** só na borda das metrópoles (mais um armazém em 35% das estações), contando só os de carga na proporção. Ou também ao longo da linha? | Só na borda e só os de carga |
| D5 | **A passagem de nível:** o mastro com a cruz e as duas luzes apagadas, a lança desenhada em qualquer ângulo (pede um renderizador) ou em blocos; o carro parado no trilho como cena | Renderizador; o carro só de rodas no asfalto |

Ficam com o implementador, sem perguntar ao dono, porque são contrato técnico:
- a tabela de canais e os sais (2.5);
- `Trilhos.topoDoTrilho` (2.2);
- o record `Patio` (2.3);
- a ordem de leitura (2.6);
- a ordem do chunk (2.8);
- semente em vez de identidade (3.1);
- fixar a altura só na planta (3.2).