# Mapa técnico para a malha ferroviária (M4A1a): o que o código das Ruínas já faz

Não editei nada no projeto. As contas em Python ficaram no scratchpad: `C:\Users\pedro\AppData\Local\Temp\claude\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\8cc5b73d-f8af-43d5-9bd4-984dc5a0c0a6\scratchpad\` (`povoados.py` copia o Povoados.java; `medir.py` e `angulos.py` fazem as medidas).

**Abreviações dos caminhos** (linhas conferidas em 06/10/2026, árvore do commit b0e5f16):
- `R/` = `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\ruinas\src\main\java\com\devilsden\ruinas\`
- `C/` = `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\mods\carros\src\main\java\com\devilsden\carros\`
- `D08` = `C:\Users\pedro\OneDrive\Documentos\Claude Code\Minecraft Devils Den\docs\arquitetura\08-cidades-e-estradas.md`

---

## 0. O essencial

1. **Tudo é conta pura** sobre um `sal` por mundo. Do mundo, só entra o chão cru (`getBaseHeight`). A ferrovia tem de decidir os pares de metrópoles por um teste local:
   - a **RNG** (grafo de vizinhança relativa: liga A e B quando nenhuma outra metrópole fica mais perto dos dois ao mesmo tempo) é local e simétrica;
   - a árvore mínima (MST) não é local: precisa do mapa inteiro.
2. **Metrópoles:** uma por quadrado de 6.144 blocos, com 50% de chance. Dá 1,2 a 1,35 por 100 km². A vizinha mais perto fica a 5,3 km (mediana).
3. **A rodovia liga cada nó aos 2 mais perto, até 4.000 blocos.** Rodovia direta entre duas metrópoles é rara (0 a 7 em cerca de 125 metrópoles). O trilho entre metrópoles é uma ligação nova, de uns 7 km.
4. **`Trecho`, `posicao`, `indicesPerto`, `pontoNaEstacao` e `direcaoNaEstacao` são genéricos** e servem ao trilho. Mas `Trecho.rua()` devolve `via != RODOVIA` (R/povoado/Povoados.java:76-78). Uma `Via.FERROVIA` viraria "rua" em pelo menos 9 lugares (seção 6).
5. **O Greide tem tudo em `static final`**: inclinação 1/3, passo 16, janela 32, ponta 40. A ferrovia precisa de outra instância, com parâmetros próprios.
6. **A Estrada põe talude só até 8 blocos e aterro só até 4** (depois disso, ponte). Corte mais fundo que 8 deixa um paredão. Numa rampa suave de ferrovia isso vira regra de túnel ou de talude maior.
7. **As plantas evitam o eixo da rodovia com folga fixa de 7,5** (borda 4,5 + 3). Os lotes de vila e de metrópole ficam sempre dentro de raio − 2. Então um trilho que fique fora de raio + 16 + a meia-faixa dele não pede mudança nenhuma nessas duas plantas; só nas ruínas e nos postos.
8. **Dentro do chunk, a ordem é** Terraplenagem → ruas e rodovias → prédios → ganchos `DEPOIS` (os carros). A ferrovia tem de entrar **depois das rodovias e antes dos prédios**. Senão, o `limparAcima` da rodovia apaga o viaduto do trilho.

---

## 1. Povoados: a geração e a rede rodoviária

### A semente
- `SalDosPovoados.de` (R/povoado/SalDosPovoados.java:23-29): `sal = mistura(salDosVulcoes ^ 0x50F0AD05_C1DADE5L)`.
- O "proibido" é `Vulcoes.naRegiao(salDosVulcoes, x, z)`. Um objeto por `ServerLevel`, num `WeakHashMap`.
- O dado: `mistura` é o splitmix64 (Povoados.java:119-124); `uniforme(h) = (h>>>11)·2⁻⁵³` (126-128).
- `hashDaCelula(camada, cx, cz)` (130-132) sorteia cada quadrado.
- `dado(a, b, c)` (469-471) é o dado universal, determinístico. Os canais já em uso estão no fim da seção 6.

### As três grades (`sortear`, 135-149)
- Num quadrado de lado `celula`, o povoado existe com chance `chance`.
- O raio é sorteado. A `margem` é raio + celula/16; o centro cai entre a margem e celula − margem.
- Se o centro cair num lugar proibido, o povoado não existe.

| tipo | camada | quadrado | chance | raio | onde no código |
|---|---|---|---|---|---|
| metrópole | 3 | 6.144 | 0,5 | 380 a 520 | `metropoleDaCelula` 151-153 |
| vila | 2 | 2.048 | 0,75 | 90 a 150 | `calcularNo` 189-202 |
| ruína | 1 | 640 | 0,45 | 14 a 34 | `ruinaDaCelula` 205-216 |

- **O nó de cada quadrado de vila** (`noDaCelula` 175-187, `calcularNo` 189-202):
  - se a metrópole mais perto (`metropolePerto` 156-169, olhando 3×3 quadrados de metrópole) cai neste quadrado, o nó é ela;
  - se o meio do quadrado está a menos de raio + 1.228,8 dela, o quadrado fica vazio;
  - senão, a vila sorteada.
  - Cache LRU de 4.096 nós (98-103), com `synchronized`.
- **Uma metrópole fica a pelo menos ~1.528 blocos de outra**, por conta da margem (raio + 384 dos dois lados). Medido: mínimo 2.285.
- **A ruína some** se encostar (raio + raio + 60) num nó dos 3×3 quadrados de vila em volta (210-214). Não tem cache.
- **`nosPerto(x, z, alcance)`** (219-232) devolve os nós em (2·alcance + 1)² quadrados de vila.

### As rodovias
- **`vizinhas(no)`** (236-241):
  - olha os nós a até 2 quadrados (5×5);
  - tira os que passam de `LIGACAO_MAXIMA` = 4.000 (92);
  - ordena pela distância e fica com os `VIZINHAS` = 2 primeiros (91). **Não tem cache.**
- **`ligados(a, b)`** (244-246): a está nas vizinhas de b, ou b nas de a.
- **`trechosPerto(x0, z0, x1, z1, folga)`** (252-284):
  - `alcance = 3 + ceil(max(w, h)/2/2048)` (256);
  - para cada nó a desse alcance, e cada vizinha b, faz a chave "menor > maior" (259-261);
  - descarta pela caixa com `margem = 4000·0,1 + folga` (266-270; a curva sai da reta no máximo 9%);
  - chama `trechoLivre` (287-304): cache LRU de 1.024; null se algum ponto par (a cada 8 blocos) cair em lugar proibido (294-299);
  - filtra com `passaPerto` (310-317).
- **`trecho(a, b)`** (323-346), a curva:
  - `semente = mistura(a.semente ^ mistura(b.semente))` (324), com a = o "menor" (306-308);
  - `desvio(t) = sin(πt)·arco + sin(2πt)·esse`;
  - `arco` = ±6% do comprimento (330), `esse` = ±3% (331);
  - pontos a cada `PASSO` = 4 blocos (94, 332), de centro a centro;
  - `s[]` acumula o comprimento de verdade (341-343).
  - Curvatura máxima ≈ 1,78/L, ou seja, raio ≥ 0,56·L. Num trecho de 7 km, raio ≥ 3,9 km: suave o bastante para trilho.
- **A rua e a avenida** (`reta` 361-377) são retas, com o eixo no meio do bloco (+0,5) e outra semente (362).
- **A geometria:**
  - `posicao(t, x, z, i0, i1)` (392-413): devolve a estação, o lado (com sinal: + para o lado da normal (−dirZ, dirX)) e a direção. Depois das pontas, o "lado" é a distância até a ponta;
  - `indicesPerto(t, ret, folga)` (419-431): janela de índices perto de um retângulo;
  - `pontoNaEstacao` (450-461) e `direcaoNaEstacao` (441-447): busca binária em `s`.
- **`Rodovias`** (R/estrada/Rodovias.java), um objeto por mundo (111-122):
  - `ALCANCE` = 7,5 + 8 + 1 = 16,5 (53);
  - `REGIAO` = 256 (55): `daRegiao` (298-313) guarda `povoados.trechosPerto(região, folga 16,5 + 4)` em LRU de 4.096 regiões (74-79);
  - **`Rodovias.trechosPerto`** (137-164) junta rodovias, ruas de vila e ruas de metrópole. Essa lista alimenta a Estrada (R/estrada/Estrada.java:114) e os carros (C/Frota.java:57). **Não ponha o trilho nela**: viraria pista e ganharia carros.
- **O custo:**
  - `noDaCelula` e `metropoleDaCelula` são hash puro (nanossegundos);
  - `trechosPerto` de uma região de 256 = 9×9 nós × `vizinhas` (25 consultas cada);
  - o caro é o greide: o chão cru custa ~2,1 ms por medida (D08:446).

---

## 2. Greide e Estrada

### O Greide (R/estrada/Greide.java)
- **As constantes:** `PASSO` 16 (38), `MEIA_MEDIANA` 2 (39), `JANELA` 32 (40), `PONTA` 40 (41), `INCLINACAO_MAXIMA` 1/3 (43), `GUARDADOS` 4.096 (45). Todas `static final`.
- **O chão** vem de fora. No jogo: `gerador.getBaseHeight(x, z, WORLD_SURFACE_WG, mundo, estado) − 1` (Rodovias.java:119). É o terreno cru, sem crateras nem ravinas. Cada medida soma no contador `custo()` (94-109).
- **`calcular(t)`** (119-185), feito uma vez por trecho e guardado pela `t.semente()` (111-116; com mais de 4.096 perfis, o mapa recomeça):
  1. n = ceil(L/16) estações, passo = L/n (121-122). O chão é medido no meio da pista. Antes e depois das pontas, o espelho: `2·ponta − simétrica` (128-135);
  2. a mediana de 5 medidas, cerca de 80 blocos (138-146). O comentário da linha 137 diz "7"; o código faz 5 (ver seção 8);
  3. a média triangular em ±2 estações, ±32 blocos, com peso `1 − |j|/3` (149-159);
  4. as pontas: `h += (ha − h0)·(1 − suave(s/40)) + (hb − hn)·(1 − suave((L − s)/40))` (162-169). É a "soma da diferença" (docs/aprendizados/emendar-somando-a-diferenca.md). `ha` e `hb` vêm de `alturaDoNo`;
  5. a subida limitada: `degrau = (1/3)·passo`; `h[0] = ha` e `h[n] = hb` presos; 4 voltas de ida e volta cortando o que passa (173-183). Se |hb − ha| > L/3, o limite não fecha (para a rodovia, nunca é o caso).
- **`altura(t, s)`** (66-76): linear entre as estações. Na "rua" (`t.rua()`), linear entre as alturas dos dois nós (67-70), sem medir o chão.
- **`alturaDoNo(p)`** (98-109): a mediana de 9 medidas (o centro e 8 pontos a 16 blocos), guardada pela semente. `fixarAltura` (93-95) sobrescreve: é como as plantas prendem as esquinas.
- **Quem mais usa a `INCLINACAO_MAXIMA`:** a PlantaDaVila (R/cidade/PlantaDaVila.java:132). A metrópole usa 1/12 (R/cidade/PlantaDaMetropole.java:64).
- **O custo** (D08:446): uma rodovia de 2 km pede ~145 medidas, 0,3 s, uma vez só. O trilho com passo 16 pede ~62,5 medidas por km, ~131 ms/km: uma ligação de 7 km custa ~0,9 s.

### A Estrada (R/estrada/Estrada.java)
- **Registro:** feature no passo `TOP_LAYER_MODIFICATION`, nos biomas da tag `tem_estradas` (R/DevilsDenRuinas.java:41).
- **O limite de escrita:** no 1.20.1, a fase FEATURES escreve até 1 chunk de distância (`ChunkStatus.java:160-175`, `new WorldGenRegion(..., 1)` na linha 171, conferido com `lab/fonte_mc.py`).
- **O chunk, em ordem** (`place`, 106-133): `Terraplenagem.aplainar` (113) → `trechosPerto` → `colunas` → `construir` por coluna (114-122) → `postes` (124) → `Construcao.construir` (128) → ganchos `DEPOIS` (129-131; os carros se inscrevem em C/DevilsDenCarros.java:25).
- **`colunas`** (139-172): para cada uma das 256 colunas, o trecho de menor |lado| entre os que estão a menos de `via.borda + TALUDE` (159-163). Da rodovia que termina numa metrópole, só conta o pedaço de pé (144, 156-158).

**Por coluna** (`construir`, 175-228):

| caso | regra | linhas |
|---|---|---|
| altura | `h = floor(greide)`; fração ≥ 0,5 vira laje em h + 1 | 181-182, 299-302 |
| chão real | `chao()` desce do WORLD_SURFACE pulando ar, líquido, o que não bloqueia, troncos e o que a estrada pôs (poste, luminária). Vê as crateras e as ravinas | 443-453, 523-525 |
| ponte ou aterro | `ponte = h − chao − 1 > VAO_DA_PONTE` (= 4), decidido **coluna a coluna** | 71, 184 |
| aterro | `piso.aterro` de chao + 1 até h − 1 | 205-207 |
| ponte | concreto em h − 1 (o tabuleiro); um par de pilares a cada `ESPACO_PILAR` = 16, a ±2,5 do meio, raio 0,85, do chão até h − 2 | 192-203, 339-343 |
| mureta | no acostamento da ponte, por ruído | 216-222 |
| corte | `limparAcima(h + 1)` tira tudo até o topo e chama `derrubar` (troncos encostados, até 64, sem passar de ±1 chunk) | 209, 459-506 |
| talude | só de borda até borda + 8 (`TALUDE`, 69). Aterro a 45° até h − dist (nunca do lado da ponte). Corte a 45° até h + dist. **Além de 12,5 do eixo, nada**: corte fundo deixa paredão | 188-191, 316-336 |
| destruído | sem tabuleiro na ponte (o pilar vira toco, 195); no chão, asfalto rachado ou cobertura, e às vezes entulho | 186, 200-202, 210-211, 306-313 |
| faixa na diagonal | "uma coluna só por estação": o precedente para desenhar uma linha fina (o trilho) em diagonal | 287-295 |
| postes | a cada 36, alternando o lado, fora das pontas (80) e dos destruídos, em chão firme a ±1 de h | 351-396 |

### O estrago (R/estrada/Desgaste.java)
Tudo por `dado(t.semente(), k, canal)`:

| estrago | regra | linhas |
|---|---|---|
| destruído | em cada 80 blocos, 30% de um pedaço de 5 a 23 (≈ 5,3% do comprimento) | 39-50 |
| coberto | em cada 56, 25%, até 3/4 da pista | 53-64 |
| faixa | tracejada 6/6, 30% dos traços apagados | 67-73 |
| buraco | ~3% da pista, por `ruido` | 76-78, 85-97 |

Perto dos povoados (80 blocos, `INTEIRA_PERTO_DO_POVOADO`, 30), nada disso. O Desgaste é reaproveitável para o trilho (trilho arrancado, ponte caída), com outra semente e outros canais.

---

## 3. Como as plantas evitam a rodovia, e o que muda para o trilho

Toda planta recebe `List<Trecho> rodovias`, montada nas fábricas de `Rodovias`:
- `planta` (221-227), `plantaDaMetropole` (230-236) e `plantaDaRuina` (247-253) usam `povoados.trechosPerto(caixa de raio + 32, folga 0)`;
- os índices de cada uma vêm de `PlantaDaVila.indicesPerto` (526-532, folga 16).

O eixo da rodovia é medido com `Povoados.posicao`.

| quem | onde | o que mede | regra |
|---|---|---|---|
| lote de casa da vila | `PlantaDaVila.cabe` 446-461 | 9 pontos (4 cantos, o meio, os meios dos lados) | \|lado\| < 7,5 sai |
| quarteirão grande da vila | `PlantaDaVila` 235 + `longeDasRodovias` 339-361 | o contorno inteiro e o meio | ≤ 7,5 sai |
| lote e quarteirão da metrópole | `PlantaDaMetropole.cabe` 681; quarteirões 485 | o contorno e o meio | ≤ 7,5, só contra o pedaço de pé (217-224) |
| prédio de ruína | `PlantaDaRuina.livre` 135-156 | 5 pontos | < 7,5 |
| estabelecimento solto | `PlantaDaRuina.solto` 120 | o contorno e o meio | ≤ 7,5 |
| posto e a própria rodovia | `PlantaDaRodovia.doLado` 158-171 | o contorno | todo do lado certo, a ≥ 5 (`RECUO`, 36) |
| posto e as outras rodovias | `longeDeTudo` 185-193 (`povoados.trechosPerto(lote, 20)`) | o contorno | ≤ 7,5 sai |
| posto e os povoados | `longeDeTudo` 194-208 | distância ao retângulo | vila e metrópole: raio + 20; ruína (3×3 quadrados): raio + 30 |

- **7,5 é menos que 12,5** (borda + talude). A `Construcao` roda depois da Estrada (Estrada.java:128), e a fundação do lote cobre o talude.
- **As ruas não desviam da rodovia.** Na vila, a rodovia vai até a praça por cima da grade, e a coluna fica com o eixo mais perto (Estrada.java:159-163). O lado vazio da vila é o corredor (D08:587).
- **Os lotes sempre ficam dentro de raio − 2**: na vila, `PlantaDaVila.java:420-425`; na metrópole, `PlantaDaMetropole.java:657-662`.

**O que muda para as plantas evitarem um corredor de trilho:**
1. **Uma fonte pura de trilhos:** `Ferrovias.trechosPerto(x0, z0, x1, z1, folga)`, com cache por região, como `daRegiao`. Fica **fora** de `Rodovias.trechosPerto`.
2. **Nas fábricas `planta`, `plantaDaMetropole` e `plantaDaRuina`:** passar `rodovias + trilhos` (o trilho depois das rodovias, por causa do `putIfAbsent` da metrópole, seção 4).
3. **A folga por via, no lugar do 7,5 fixo**, em `cabe`, `longeDasRodovias`, `livre` e `solto`: `t.via().borda + 3`. Para a rodovia dá 7,5 de novo, sem regressão.
4. **`PlantaDaRodovia.longeDeTudo`**: também os trilhos perto (o posto fica até ~50 do eixo da rodovia).
5. **O atalho:** se o trilho nunca entra em raio + 16 + meia-faixa + talude de vila e de metrópole, os passos 2 e 3 valem **só para as ruínas, os soltos e os postos**. As plantas de vila e de metrópole ficam como estão.
   - Ruínas são ~0,98 por km² (D08:444). Pela minha estimativa (não medi), uma ligação de 6,4 km fora das metrópoles encosta em ~0,5 ruína.

---

## 4. Onde a rodovia chega na metrópole, e o chão aplainado

- **O encontro** (`encontro`, PlantaDaMetropole.java:256-284):
  - percorre a rodovia de fora para dentro, pulando os pontos a mais de raio + 8 do centro (261-267);
  - fica com o primeiro segmento que cruza o segmento inteiro de alguma rua (270-277), com `cruzamento` (287-299, segmento contra segmento, reaproveitável para achar as passagens de nível);
  - devolve {estação, índice da rua}.
- **O passo 2b** (151-170):
  - `h = greide.altura(rodovia, estação)` (164);
  - as **duas esquinas** da rua do encontro ficam presas com `presas.putIfAbsent` (166-167): **vale a primeira ligação da lista**;
  - `construidas[semente] = {0, s}` ou `{s, L}` (168-169).
- **O passo 3** (172-210): as esquinas soltas se ajustam até nenhuma rua subir mais que 1/12 (até 400 voltas), e vão para o greide com `fixarAltura` (204-208).
- **`rodoviaConstruida`** (247-250) e **`Rodovias.faixaConstruida`** (171-186):
  - só vale para o trecho cuja ponta é METRÓPOLE e quando o retângulo encosta no círculo + 32,5;
  - com as duas pontas, devolve a interseção das faixas.
  - Quem consulta: `Estrada.colunas` (144, 156-158), `Frota.perto` (C/Frota.java:58-69) e os lotes (217-224).
- **O chão aplainado:**
  - `chaoAplainado(x, z, natural)` (395-409): fora de raio + 16 (`FORA_DO_CHAO`, 67), o natural; dentro, `floor(asfaltoEm) + 1`;
  - `asfaltoEm` (340-368): média com peso 1/d² das 4 linhas da grade em volta;
  - entre raio − 24 (`BORDA_DO_CHAO`, 66) e raio + 16, volta ao natural numa curva suave;
  - `Terraplenagem.aplainar` (R/cidade/Terraplenagem.java:28-60) roda **primeiro** em cada chunk que encosta no círculo + 16: aterra ou corta, faz o `limparAcima` e recoloca o topo (38-55).
- **As duas opções para o trilho:**
  - **A) A lição** (docs/aprendizados/a-ligacao-termina-na-primeira-rua.md): terminar na primeira rua e prender as esquinas. Pede: passar os trilhos no `rodovias` de `plantaDaMetropole` **depois** das rodovias; escolher uma rua que ainda não esteja em `presas` (senão fica degrau); e um `faixaConstruida` do trilho;
  - **B) Pátio ou terminal fora do círculo** (r ≥ raio + 16 + meia-faixa + talude, na prática ≥ raio + 40): **nenhuma mudança** em PlantaDaMetropole, Terraplenagem ou faixaConstruida. Ali cabem os galpões de carga do M4A1b.
- **Para qualquer uma das duas:** criar o trilho entre **nós sintéticos** (um Povoado tipo CRUZAMENTO ou um tipo novo, na ponta de verdade), e não de centro a centro.
  - O Greide prende as pontas em `alturaDoNo(a/b)` (162-163, 174-175).
  - Com a rampa de 1/60, uma diferença de 10 blocos entre o centro e a borda se espalharia por 600 blocos de perfil.

---

## 5. Os números

### Da documentação (D08)
- **Na conta** (PovoadosTest, sal de teste, 04/10/2026; D08:429-438):
  - 64×64 km: 665 vilas e 58 metrópoles;
  - a vila mais perto de cada vila: 1.660 blocos em média (mínimo 635);
  - 723 de 723 povoados com estrada;
  - distância até a borda do povoado mais perto: 364 em média; o maior vazio, 1.385.
- **No jogo** (semente 20261003, mundo teste_m3c, 04/10/2026; D08:440-447):
  - 32×32 km: 12 metrópoles, 164 vilas, 1.002 ruínas e 381,7 km de rodovia;
  - por 100 km²: 1,2 metrópole, 16 vilas, 98 ruínas e **37,3 km de rodovia**;
  - de qualquer ponto até a estrada ou o povoado mais perto: 382 em média, 833 no p95, 1.466 no máximo;
  - a medida do chão cru: ~2,1 ms.
- **Os lugares de referência** (semente 20261003):
  - a metrópole em (−2720, −4573), raio 485: na primeira aproximação, o servidor para 5,4 s (D08:513-515);
  - as vilas em (−615, −887), raio 106, no Leito Seco, e em (−1625, −5331);
  - a caldeira do vulcão em (−967, 934).
- **No teste da metrópole:** a rodovia de 4.303 blocos termina numa avenida a 412 do centro (raio 460) (D08:509).
- **Carros:** 8,4 por km de rodovia (CarrosTest).

### Medido por mim (06/10/2026)
Cópia em Python do Povoados, sem os vulcões, 5 sais, 98×98 km cada. O Python bate com o jogo: 1,25 a 1,38 metrópoles e 15,6 a 16,2 vilas por 100 km². A rodovia dá 41 a 43 km por 100 km², contra 37,3 no jogo; os vulcões tiram uns 11% dela.

**A metrópole mais perto de cada metrópole:** p5 3.081, mediana 5.325, p95 8.401 (mínimo 2.285, máximo 11.707).

| grafo entre metrópoles | é local? | km por 100 km² | ligações por metrópole | ligação centro a centro (p5 / mediana / p95 / máximo) |
|---|---|---|---|---|
| Delaunay | sim | 30,9 | 5,97 | 4,3 / 9,0 / 16,5 / 25,2 km |
| Gabriel | sim | 21,3 | 4,45 | 4,0 / 8,1 / 14,7 / 21,3 km |
| **RNG** | **sim** | **11,3** | **2,71** | **3,5 / 7,0 / 12,1 / 20,9 km** |
| MST | **não** | 7,6 | 2,09 | 3,3 / 6,3 / 9,4 / 11,2 km |

- A MST cabe dentro da RNG. Para ficar mais ralo que a RNG sem perder a conta local, dá para tirar ligações por sorteio (chance por par). O dono aceita "sem ligar 100% das cidades".
- **Nas ligações da RNG:**
  - fora das metrópoles, mediana de 6,1 km (p95 11,2);
  - **cruzamentos com rodovia:** 0,175 por km; por ligação, mediana 1, p95 4, máximo 6; 39% sem nenhum;
  - nenhuma outra metrópole no caminho (0 de 427), como a RNG garante;
  - a reta corta o círculo de uma vila (raio + 20) em **17%** das ligações;
  - 90% têm uma vila a até 1.500 blocos do eixo, candidata a desvio: 0,40 vila por km.
- **A saída da metrópole** (961 pontas de ligação): o trilho sai a menos de 10° de uma rodovia da mesma metrópole em **12%** (menos de 5° em 6%, menos de 20° em 25%; mediana 40°).
  - Com ~25 blocos de separação entre os corredores, a sobreposição dura cerca de 25/sen θ: ~290 blocos a 5°, ~145 a 10°.
- **Rodovias por metrópole:** 1 a 4 (mediana 2).
- **O custo da rede:** 11,3 km de trilho por 100 km² são ~30% do chão cru que a rodovia já mede. Se a planta da metrópole perguntar a altura de cada trilho que chega, a parada da primeira visita cresce ~0,9 s por trilho; com 2,7 trilhos, ~2,5 s. Medir o trilho a cada 32 blocos corta pela metade.

---

## 6. Armadilhas no código atual

1. **A semente repetida.** São guardados pela `t.semente()`:
   - `Greide.perfis` (115), os sorteios do Desgaste, `Frota.GUARDADAS` (C/Frota.java:44-48), `Rodovias.postos` (257) e `PlantaDaMetropole.construidas` (168).
   - Se o trilho usar `mistura(a.semente ^ mistura(b.semente))` com o mesmo par de uma rodovia (as metrópoles já ligadas por rodovia), ele **herda o perfil da rodovia** sem aviso. Ponha um sal próprio.
2. **`rua()` = "não é rodovia".** Uma `Via.FERROVIA` entra como rua em:
   - Greide.java:67, Desgaste.java:40, 54 e 68, Estrada.java:223, 365 e 366, Rodovias.java:172 e 268, PlantaDaRodovia.java:66;
   - nas ferramentas: mods/dev/.../ComandosDev.java:887 e 907-908.
   - Os `switch` exaustivos de `Frota` (C/Frota.java:79-83 e 109-113) deixam de compilar, o que serve de alarme.
   - A saída: `rua()` passa a ser `via == RUA || via == AVENIDA`, mais um `ferrovia()`. Ou um tipo próprio para o trilho.
3. **Greide estático.** O trilho precisa de passo, janela, mediana, ponta e inclinação próprios, numa instância nova (`new Greide(chao, Parametros)`).
   - Com a rampa de 1/40 a 1/60 e a mesma janela de ±32, o corte e o aterro crescem muito. Alargue a mediana e a média para algumas centenas de blocos.
   - A passagem de nível pede **pontos presos no meio** do perfil, não só nas pontas: no passo 4, a soma da diferença em cada cruzamento; no passo 5, o limite com os pontos presos.
   - O trilho lê `Greide.altura(rodovia, s)`, e nunca o contrário. É o que deixa o resultado igual, gere-se primeiro o chunk que for.
4. **Talude de 8 e vão de 4.** Corte mais fundo que ~8 vira paredão (Estrada.java:328-335). O vão de 4 é decidido por coluna (184): no terreno torto, sai ponte e aterro misturados. O trilho precisa de túnel, talude mais longo ou um limite de corte.
5. **A ordem dentro do chunk.**
   - Se o trilho for **antes** da rodovia, o `limparAcima` da rodovia (209) e o do talude de corte (333) apagam o viaduto e o lastro.
   - Se a rodovia vier depois do corte do trilho, ela vê o chão real e pode fazer ponte por conta própria (184), com pilares a ±2,5, possivelmente em cima do trilho.
   - O caminho: o **trilho depois das rodovias e antes da `Construcao`**, com três casos no cruzamento: em nível (o trilho preso na altura da rodovia), trilho por cima (pilares fora de \|lado da rodovia\| < 4,5) e trilho por baixo (o trilho não pode limpar acima da rodovia).
6. **`chao()` e `daEstrada()`** (443-453, 523-525) são usados pela Terraplenagem (38), pela `Construcao` (185 e 146) e pela Estrada. O bloco do trilho precisa de regra nos dois: contar ou não como chão, sair ou não na limpeza.
7. **Os carros:** o bloco do meio do carro "entra sempre" (C/Estacionar.java:47-53). Um carro da rodovia na passagem de nível pode sobrescrever o trilho, se o trilho vier antes do gancho `DEPOIS`.
8. **Os vulcões:** a rodovia que passaria num lugar proibido não existe (Povoados.java:294-299). Fazer o mesmo com o trilho pode desligar partes da rede; desviar é a alternativa.
9. **Os canais do dado.** Para o trilho não acompanhar o estrago da estrada, use canais novos (por exemplo 8xx). Já em uso:
   - `Desgaste`: 11 a 18, pela semente do trecho;
   - `Estrada`: 40 a 43, e os ruídos 7 a 10, 12 e 14;
   - as plantas: 1 a 13, 101 a 103, 301 a 303, 311, 401 a 403, 501 a 504, 601 e 701 a 713.

---

## 7. Esboço da peça nova (conta pura, sem nada do jogo)

```java
// povoado/Ferrovias.java (proposta)
public final class Ferrovias {
    static final double LIGACAO_MAXIMA = 2 * Povoados.CELULA_METROPOLE; // 12.288: p95 da RNG ~12,1 km
    static final double CHANCE_LINHA = 0.8;   // ralear a RNG ("não todas com todas")
    private final Povoados povoados;
    private final Map<Long, List<Povoado>> ligadas = /* LRU, como cacheDeVilas */;

    /** RNG local: o par (m, o) liga se nenhuma metrópole ficar mais perto dos dois. Simétrico. */
    List<Povoado> ligadas(Povoado m) {
        int k = (int) Math.ceil(LIGACAO_MAXIMA / Povoados.CELULA_METROPOLE) + 1; // ±3 quadrados
        List<Povoado> perto = metropolesEm(m, k);          // metropoleDaCelula em (2k+1)²
        List<Povoado> saida = new ArrayList<>();
        par:
        for (Povoado o : perto) {
            double d = m.distancia(o.x(), o.z());
            if (o.equals(m) || d > LIGACAO_MAXIMA) continue;
            for (Povoado w : perto)                          // a lua fica dentro de d de m
                if (!w.equals(m) && !w.equals(o)
                        && Math.max(w.distancia(m.x(), m.z()), w.distancia(o.x(), o.z())) < d) continue par;
            if (povoados.dado(semente(m, o), 0, 801) < CHANCE_LINHA) saida.add(o);
        }
        return saida;
    }

    static long semente(Povoado a, Povoado b) {                // com sal: não bate com a rodovia
        Povoado p = menor(a, b), q = p == a ? b : a;
        return Povoados.mistura(p.semente() ^ Povoados.mistura(q.semente()) ^ 0xF3220_7A11L);
    }
    // trecho(p, q): a curva do Povoados.trecho, entre os nós sintéticos das pontas
    //   (a borda da metrópole, opção A ou B da seção 4), com desvio das rodovias nas saídas (12% < 10°)
    //   e das vilas que a reta corta (17%).
    // trechosPerto(ret, folga): metrópoles a ±ceil((L_MAX/2 + 0,09·L_MAX + folga)/6144) quadrados,
    //   as ligadas de cada uma, o filtro de caixa como Povoados.java:266-270; cache por região de 256.
    // desvios(linha): vilas a até ~1.500 do eixo, por sorteio; o ramal vai de uma estação da linha
    //   até a borda da vila (raio + folga), sem entrar nela.
}
```

**Onde ligar:**
- `Rodovias.de` (111-122) cria `Ferrovias` e o greide do trilho, com o mesmo `Greide.Chao` contado;
- `Estrada.place`: um passo novo entre a linha 124 e a 128;
- as fábricas de plantas: a seção 3, passos 2 a 4;
- os mapas de teste: `/dd povoados` (mods/dev/.../mapa/MapaPovoados.java:88) e `/dd planta` (mods/dev/.../mapa/MapaPlanta.java:101).

**Os testes a imitar:**
- `PovoadosTest`: `mesmoSalDaOMesmoMapa`, `nadaNasceNoLugarProibido`, `aRodoviaVaiDeUmCentroAoOutroSemDarVolta`;
- `GreideTest`: `numPenhascoAEstradaNaoViraEscada`, `duasEstradasChegamNoPovoadoNaMesmaAltura`;
- `PlantaDaVilaTest` e `PlantaDaMetropoleTest`: o lote longe do corredor.

---

## 8. Divergências achadas

Pela trava de coerência do projeto, cito as duas versões e não corrijo. A decisão é do dono.

1. **Os postos.**
   - D08:271-276 diz: metade de chance na entrada; um terço no caminho; fica fora com a pista subindo mais de 2 blocos em 24 e com o chão a mais de 3 do asfalto.
   - O código diz: `CHANCE_NA_ENTRADA = 0.6` e `CHANCE_NO_CAMINHO = 0.5` (R/cidade/PlantaDaRodovia.java:33-34); mais de 3 em 24 (136); mais de 4 blocos (142).
   - O próprio javadoc (27-28) registra a troca. A medida no jogo (D08:489: 22 candidatos, 9 postos) parece ser a dos números novos.
2. **A mediana do Greide.**
   - O comentário em R/estrada/Greide.java:137 diz "a mediana das 7".
   - `MEIA_MEDIANA = 2` (39) dá 5 medidas, como dizem o cabeçalho da classe (19) e D08:66.