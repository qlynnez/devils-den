# Julgamento das três propostas e a malha ferroviária final do M4A1a

Não editei nenhum arquivo do projeto. A única conta nova é uma simulação da topologia, em `C:\Users\pedro\AppData\Local\Temp\claude\C--Users-pedro-OneDrive-Documentos-Claude-Code-Minecraft-Devils-Den\8cc5b73d-f8af-43d5-9bd4-984dc5a0c0a6\scratchpad\ferro_juiz\topo.py`. Ela reaproveita o `ferro/mundo.py` (os povoados com os vulcões) e mede 5 sais, 1.591 metrópoles e 127.500 km².

`R/` = `mods/ruinas/src/main/java/com/devilsden/ruinas/`; `C/` = `mods/carros/src/main/java/com/devilsden/carros/`. As linhas são as do disco em 06/10/2026.

## 1. As notas

| critério | esparsa | corredores | pragmática |
|---|---|---|---|
| fidelidade ao pedido do dono | 7 | 8 | 7 |
| localidade e determinismo | 9 | 6 | 9 |
| facilidade de implementar sem bugs | 6 | 4 | 7 |
| aparência no jogo | 5 | 6 | 8 |
| custo | 7 | 7 | 9 |
| **total** | **34** | **31** | **40** |

**Esparsa**
- **Ganha:** a prova de alcance (±2 quadrados, 2·6.144 + 764 = 13.052 > 12.000), as obras decididas pelo perfil e não pela coluna, o túnel, o `StrictMath`, as variações por linha e o "nenhuma ligação passa de `DESVIO_MAXIMO`".
- **Perde na aparência:** o trilho sai em qualquer ângulo. Um trilho de 1 bloco a 17° vira escada. O remendo proposto (um deslocamento lateral por coluna, com até 3 px de erro) é frágil.
- **Perde na fidelidade:** 100% das metrópoles ficam com linha, e toda linha termina na cidade (a cidade é ponta, não passagem).

**Corredores**
- **Ganha:** é a única em que a linha passa pela grande cidade (o pátio de passagem). As linhas são longas e retas como ferrovia de verdade (giro mediano de 22°), e o perfil ganha restrições [mín, máx].
- **Perde na localidade:** o alcance é de 62,5 km, com 64 passeios por região, histórico de "usadas", prioridade e o filtro do X. Um erro no alcance quebra o determinismo nas emendas sem aviso, e é difícil de testar.
- **Perde na facilidade:** muitas regras interagem (cone, inércia, "não pular", pareamento).
- **Perde no resto:** os 46% de metrópoles sem trem são ralos demais para "ligam as grandes cidades". O ângulo livre pede `FabricBakedModel`, que exige Indium junto do Sodium.

**Pragmática (é a base)**
- **Ganha:**
  - mesma rede local da esparsa;
  - traçado octilinear, que encaixa no bloco (conferido: `BlockElement.java:104-111` só aceita −45, −22,5, 0, 22,5 e 45; `:153-179` aceita elementos de −16 a 32 px, então o trilho diagonal pode ir de canto a canto);
  - perfil barato;
  - a armadilha do `computeIfAbsent` aninhado (`R/estrada/Greide.java:99` e `:115`) achada e com correção;
  - a lista de blocos.
- **Perde:**
  - ~98% das metrópoles ficam com linha;
  - só pátios terminais;
  - medir a cada 64 blocos perde as cristas estreitas (o próprio risco 8 dela);
  - mexe nas constantes de um Greide já aprovado.

**Conferi no código**
- **O centro da vila nunca é fixado.** A planta só fixa as esquinas (`R/cidade/PlantaDaVila.java:147-151`), e a metrópole só lê a altura do centro (`PlantaDaMetropole.java:154`). Por isso o trilho pode ler `greide.altura(rodovia, s)` em qualquer ordem: calcular o perfil da rodovia mais cedo não muda o resultado.
- **Os vulcões:** um por quadrado de 4.096, sempre, sem sorteio (`terra/.../Vulcoes.java:59-65`). O raio máximo é 520 × 1,11 = 577,2 (`:21-23`).
- **A ordem do chunk** está em `R/estrada/Estrada.java:106-133`. O `record Coluna` é do pacote (`:98`). O `limparAcima` poupa o poste e a luminária (`:459-477`, `:523-525`).
- **O carro:** a célula mestra entra sempre, e as outras só em lugar livre (`C/Estacionar.java:46-53`).

## 2. A malha final em uma tela

1. **A rede (da pragmática, com um ajuste para "não liga 100%")**
   - Entra o RNG entre as metrópoles, até 12.288 blocos.
   - A ligação com a vizinha mais perto (NNG) fica sempre; cada outra ligação fica com 50%.
   - 10% das metrópoles ficam sem ferrovia nenhuma (`SEM_FERROVIA`).
   - **Medido por mim:** 14% das metrópoles sem trem; 32% com 1 linha, 39% com 2, 14% com 3 ou mais.
   - **Densidade:** ~6,5 km por 100 km² de linha e pátio, mais ~0,9 de ramal. Dá ≈ 7,4 km por 100 km², ≈ 20% da rodovia (37,3).
2. **Na metrópole, o trilho não entra no círculo**
   - Pátio terminal radial, com a porta a raio + 48.
   - Com 70% de chance, as duas linhas mais opostas (≥ 110°) viram um **pátio de passagem** tangente, a raio + 64 (enxerto dos corredores): a linha passa ao lado da cidade.
   - **Medido por mim:** ~29% das metrópoles com pátio de passagem.
   - PlantaDaMetropole, Terraplenagem e `faixaConstruida` não mudam.
3. **O traçado (pragmática):** pernas a 0, 45, 90 e 135°, unidas por arcos de raio 224 a 384 (mínimo 160). A rota sai de um A* numa grade de 128, desviando de vilas, metrópoles, outros pátios e vulcões. A rota que se afasta mais de 2.000 da reta não existe (enxerto da esparsa).
4. **As vilas**
   - A linha passa ao lado, a raio + 64 ou mais, e nunca atravessa a vila.
   - Com 30% de chance, a vila entre raio + 400 e 2.500 blocos da linha ganha um **ramal**. Ele termina a raio + 48, com 128 blocos de reta (a plataforma).
5. **O perfil:** `PerfilDoTrilho`, uma classe nova; o Greide da rodovia fica intocado.
   - Medida a cada 32 blocos, mediana de 7, média em ±128, subida máxima de 1 em 40 (1 em 30 no ramal).
   - Restrições [mín, máx] aceitas por compatibilidade exata (enxerto dos corredores).
   - Obras: leito (aterro até 10, corte até 16, talude de 45°), viaduto, túnel.
6. **A passagem de nível**
   - O trilho lê a rodovia e nunca escreve nela.
   - NÍVEL: preso no asfalto, com as cancelas.
   - POR CIMA: o viaduto do trilho, quando o trilho natural fica 8 blocos ou mais acima.
   - POR BAIXO: só sob uma ponte da rodovia que já existe.
   - CORTADA: o trilho para dos dois lados, quando nada disso cabe.
7. **Ordem no chunk:** Terraplenagem → rodovias → **trilhos** → postes (que pulam o trilho) → Construcao → ganchos `DEPOIS` (os carros).

## 3. A rede: quem se liga

**A regra.** O par (m, o) é uma linha se valem as quatro condições:
1. nenhum dos dois é "sem ferrovia": `dado(m.semente, 0, 802) ≥ 0,10`;
2. `d(m, o) ≤ LIGACAO_MAXIMA = 12.288`;
3. RNG: não existe uma metrópole w com `max(d(w, m), d(w, o)) < d(m, o)`;
4. NNG ou sorteio: o é a mais perto de m, ou m é a mais perto de o (calculadas entre **todas** as metrópoles), ou `dado(semente(m, o), 0, 801) < 0,5`.

**A semente do par:** `semente(p, q) = mistura(p.semente ^ mistura(q.semente) ^ SAL_LINHA)`, com p = `menor(a, b)` (`R/povoado/Povoados.java:306`, que passa a ser do pacote). O sal impede que a linha herde o perfil, o estrago, os postos e os carros de uma rodovia entre o mesmo par.

**Por que é local, simétrica e não depende da ordem dos chunks**
- **Quem precisa ser visto:**
  - toda testemunha w fica a menos de d de m;
  - a vizinha mais perto de o fica a até 12.288 de o.
- **Por que ±2 quadrados bastam:** um centro fica a pelo menos raio + 384 ≥ 764 da borda do seu quadrado (`Povoados.java:141`). Então ±2 quadrados de 6.144 cobrem 13.052 > 12.288 (25 sorteios por hash).
- **A simetria:** as quatro condições não mudam ao trocar m por o, e a semente usa (menor, maior).
- **Dentro do chunk:** toda linha passa a até 2.000 + ~900 (porta + pátio) do segmento m–o, porque a rota que se afasta mais que isso é recusada (seção 5). Um ponto da linha fica a no máximo √(6.144² + 2.900²) ≈ 6.800 da ponta mais perto. Com a região de 256 e o alcance, < 7.000, e ±2 quadrados de metrópole em volta da região bastam. Mesmo assim, uso ±3 por folga: são 49 hashes.

**Os números (simulação minha, 5 sais, com vulcões)**

| `SEM_FERROVIA` | sem trem | grau 1 / 2 / 3+ | km/100 km² (linha + pátios) | rede mediana / maior | pátio de passagem |
|---|---|---|---|---|---|
| 0 | 0% | 29 / 49 / 22% | 8,0 | 6 / 161 | 39% |
| **0,10 (proposta)** | **14%** | **32 / 39 / 14%** | **6,5** | **4 / 83** | **29%** |
| 0,15 | 20% | 31 / 37 / 12% | 5,8 | 4 / 75 | 25% |
| 0,20 | 27% | 32 / 33 / 9% | 5,1 | 4 / 41 | 21% |

- Os km são uma estimativa: a reta de porta a porta × 1,065 (o fator de rota medido pela pragmática), mais 320 de pátio em cada ponta.
- Com 0, a conta bate com os 7,1 de linha medidos pela pragmática mais os pátios.
- 4% das rotas falham (medido pela pragmática), o que tira mais ~0,3 km.

## 4. Os pátios nas metrópoles: `portas(m)`, guardado por metrópole

Tudo sai de `ligadas(m)`, das rodovias de m (`povoados.trechosPerto`, caixa de raio + 600, folga 0) e dos obstáculos perto. É conta pura e decidida uma vez para a metrópole inteira.

**1. A passagem** (se m tem 2 linhas ou mais e `dado(m.semente, 0, 803) < CHANCE_PASSAGEM = 0,7`)
- Escolhe o par de linhas de maior ângulo visto do centro, se o ângulo for ≥ 110°.
- O rumo radial k é o octilinear mais perto da bissetriz; tenta k, depois k ± 1.
- O pátio é uma reta octilinear perpendicular a u_k, com o meio em `C + (raio + 64)·u_k` e 400 blocos (283 passos na diagonal).
- As duas pontas E1 e E2 são as portas das duas linhas, cada uma saindo pelo eixo, para fora.
- **Conta:** o giro da primeira perna fica ≤ |α/2 − 90°| + 22,5° ≤ 57,5°, dentro dos ±90° que o roteador aceita.
- As vias laterais ficam **do lado de fora**: entre a cidade e o pátio só há ~32 blocos livres (de raio + 16 a raio + 48).

**2. Os terminais** (as linhas que sobram, na ordem da semente do par)
- **A porta:** `P = C + (raio + 48)·u_k`, no meio do bloco.
- **Os candidatos:** os 5 rumos de 8 mais perto da direção da outra metrópole, ordenados pela diferença de ângulo, mais 10° de penalidade na diagonal. Isso favorece N, L, S e O, que ficam na ponta das avenidas da cruz (`PlantaDaMetropole.java:123-124`, `i == 0 ? raio`).
- **O pátio:** reto, de P até G = P + 320·u_k (226 passos na diagonal).

**Os testes de cada pátio, na ordem**
1. Rumo ainda não usado nesta metrópole, e fora do arco ocupado pelo pátio de passagem.
2. O pátio, mais 256 blocos depois dele, fica a ≥ 640 do centro de todo vulcão, longe dos discos de vilas e metrópoles (seção 5), e a ≥ 24 de todo ponto de rodovia.
3. Fica a ≥ 15° das saídas das rodovias de m, medido em raio + 48.
- Sem nenhum rumo que passe, a linha não existe.
- A passagem que não cabe vira dois terminais.

**O pátio é um `Trecho` próprio** (`Via.FERROVIA`, papel PATIO)
- **Altura plana H:** a mediana do chão cru em 9 pontos do eixo (pelo `Greide.Chao` contado).
- **As vias laterais:** 1 a 4 (`dado(…, 805)`), espaçadas de 4 blocos no eixo ou de (3, 3) na diagonal (4,24). A meia largura de cada lado vai para o registro `Trilho`.
- A linha nasce na garganta, presa em H.

## 5. O traçado: `Roteador`, o A* da pragmática com três travas

- **A grade:** nós em `G + (i·128, j·128)` (64 no ramal), ancorada no meio de um bloco. Toda perna octilinear passa pelo meio dos blocos.
- **O estado:** (i, j, rumo de 0 a 7, passos retos desde a última curva).
- **Os movimentos:** seguir, ou virar ±45°.
  - A reta mínima entre duas curvas é ⌈2·160·tan 22,5° / G⌉: 2 passos com G = 128, 3 com G = 64.
  - O custo da curva é 250 × (0,9 a 1,1), sorteado por linha (canal 807).
  - O rumo não pode passar de 90° do rumo de P1 até Q1.
- **O fechamento:** a menos de 4.000 de Q1, com 1 ou 2 pernas octilineares. A porta desliza até 160 de lado, como na pragmática.
- **A fila:** desempate pelo índice do estado. Os obstáculos ficam numa lista em ordem fixa, ordenada pela semente.

**Os obstáculos (discos)**

| obstáculo | raio do disco |
|---|---|
| vila | raio + 64 |
| metrópole de fora | raio + 100 |
| as duas metrópoles das pontas | raio + 30 |
| **os outros pátios das duas pontas** (enxerto meu: impede uma linha de cruzar o pátio da vizinha) | disco no meio do pátio, com metade do comprimento + 40 |
| vulcão | 640 |

O nó da grade fica bloqueado se estiver a menos de obstáculo + 0,75·G.

**Os arcos.** Em cada vértice de 45°:
- o raio é sorteado entre 224 e 384 (canal 808) e encolhe até 160 se a perna for curta;
- a tangente é `T = R·tan 22,5°`;
- os pontos vão a cada `Povoados.PASSO` = 4, num `Trecho` com `Via.FERROVIA`.

**As três travas, depois de desenhar** (falhou, a linha não existe):
1. todo ponto fica a ≥ raio + 48 de vila e a ≥ raio + 40 de metrópole que não é ponta;
2. nenhum ponto cai em `povoados.proibido`;
3. **todo ponto fica a ≤ `DESVIO_MAXIMO` = 2.000 do segmento P–Q.** Essa trava é o que segura a prova de alcance da seção 3. A pragmática mediu p95 de 1.581, então ela quase não corta nada.

**Trilho cruzando trilho** (a pragmática mediu 0 em 833 km): onde houver, a de semente maior fica CORTADA ali (seção 8). Não há ciclo, porque o perfil lê geometria e a geometria nunca lê perfil.

## 6. As vilas

**Ao lado**
- A vila fica "ao lado" quando a linha mais perto passa a menos de raio + 400 do centro.
- No M4A1a isso é só um dado: `Ferrovias.aoLado(vila)` devolve {linha, estação}. A parada fica para o M4A1b, com chance própria.
- A pragmática mediu 4,7% das vilas.

**O ramal** (`ramal(v)`, guardado)
1. `dado(v.semente, 0, 811) ≥ 0,3` → nada. 70% das vilas param aqui, sem custo.
2. As linhas a até raio + 2.500. Fica a mais perto, d. Se d < raio + 400 ou d > 2.500, nada.
3. **A agulha:**
   - fica na estação s* da projeção, recuada `min(1.200; 0,7·(d − raio − 48))` no sentido da saída;
   - tem de cair numa reta da linha e a ≥ 520 das pontas;
   - o ramal sai a 45° para o lado da vila.
4. **A porta da vila:** fica a raio + 48, no rumo octilinear mais perto da agulha, com preferência pelos cardeais (que dão na ponta da cruz da vila, `PlantaDaVila.java:95`). Fica a ≥ 15° das rodovias da vila. Os últimos 128 blocos são retos e radiais (a plataforma).
5. **A rota:** o mesmo roteador com G = 64. Os pátios das metrópoles perto também são obstáculo. Se cruzar uma linha (geometria), o ramal não existe.

- **Sem ciclo:** o ramal lê a linha; a linha nunca lê o ramal. Ramal contra ramal (raríssimo) vira CORTADA no de semente maior, nunca uma recusa mútua.
- **O alcance:** um ramal fica a ≤ ~4.000 da vila. Bastam as vilas a ±3 quadrados de vila e as metrópoles a ±2 da vila.
- **Medido pela pragmática:** 3,6% das vilas ganham ramal, com 2,2 km de mediana.

## 7. O perfil: `R/estrada/PerfilDoTrilho.java` (nova; o `Greide` não muda)

**Os parâmetros**

| | linha | ramal |
|---|---|---|
| medida do chão | a cada 32 blocos | a cada 32 blocos |
| mediana | de 7 (±96) | de 7 (±96) |
| média triangular | ±4 estações (±128) | ±4 estações (±128) |
| ponta | 160 | 96 |
| subida máxima | 1 em 40 | 1 em 30 |

Escolhi 32 e não 64: a pragmática mediu que 64 dá o mesmo resultado em média, mas perde a crista estreita (vira paredão). Os +0,2 s por linha valem.

**O cálculo**
1. As pontas:
   - pátio: plano em H;
   - linha: presa no H do pátio de cada ponta;
   - ramal: na ponta A, `perfil(linha mãe).altura(agulha)`; na ponta B, a mediana de 9 medidas na porta.
2. O chão cru a cada estação, com o espelho nas pontas (como `Greide.java:128-135`), a mediana e a média. O resultado é o **natural**, que também fica guardado.
3. Os cruzamentos, classificados pelo natural (seção 8). Lê `greide.altura(rodovia, s)` e `greide.chaoNoMeio(rodovia, s)`, nunca o contrário.
4. As restrições `Restricao(s0, s1, lo, hi)`:
   - pontas: lo = hi;
   - NÍVEL: lo = hi = asfalto, presa na estação mais perto;
   - POR CIMA: lo = asfalto + 6 na zona;
   - POR BAIXO: hi = asfalto − 6 na zona.
   - A restrição só é aceita se for **compatível com todas as já aceitas**: `lo_c − sub·dist(c, j) ≤ hi_j` e `lo_j − sub·dist(c, j) ≤ hi_c`, sendo dist a distância entre os intervalos de estação.
   - **Esse teste aos pares é exato** (uma restrição de inclinação com faixas por intervalo tem solução se e só se cada par tem).
   - A recusada vira CORTADA.
5. Soma da diferença ([[emendar-somando-a-diferenca]]): nas pontas, com a ponta; em cada pino, com alcance `max(64, 1,5·|dif|/sub)`.
6. O envelope:
   - `lo*[i] = max_j(lo_j − sub·d_ij)` e `hi*[i] = min_j(hi_j + sub·d_ij)`;
   - **uma ida e uma volta** de `clamp(vizinho ± sub·passo)` e depois `clamp(lo*, hi*)`;
   - prova curta: as duas bordas do envelope já respeitam a subida; cada passada mantém a faixa, e a volta fecha a desigualdade de cada par vizinho.
7. As obras, por estação, pelo chão cru (o mesmo em qualquer chunk):

| obra | regra |
|---|---|
| TÚNEL | trecho máximo de estações com corte > 16 e pelo menos 2 estações; as bocas são interpoladas onde o corte vale 16 |
| VIADUTO | trecho máximo com aterro > 10, alargado de 1 estação em cada ponta se o aterro ali passar de 6; também a zona de POR CIMA |
| LEITO | o resto: aterro até 10 e corte até 16, com talude de 45° até 16 blocos |

- **Medido pela pragmática** (relevo do m1g, nestes parâmetros, 1 em 40): aterro 40%, ponte 5,1%, corte 42%, **0,20 túnel por km**.
- **O cache sem recursão:** `get`, calcular fora do mapa, `putIfAbsent`, e devolve quem ganhou. A conta é pura, então duas threads chegam no mesmo valor. Recomeça em 4.096 perfis. O ramal pede a linha mãe e a linha pede os pátios, todos no mesmo mapa, por isso nunca `computeIfAbsent`.

## 8. A passagem de nível e os outros cruzamentos

**Onde fica.** Para cada linha e ramal:
- divido o trilho em pedaços de 1.024 blocos e pergunto `povoados.trechosPerto(caixa do pedaço, 8)`;
- cruzo as polilinhas, com caixas a cada 32 pontos;
- `cruzamento(...)` vem de `PlantaDaMetropole.java:287-299`, que passa para `Povoados` como público;
- sai {s no trilho, rodovia, s na rodovia, θ de 0 a 90°}.

**O tipo**, com Δ = natural do trilho − asfalto (`greide.altura(r, s_r)`):

| tipo | quando |
|---|---|
| NÍVEL | −16 ≤ Δ ≤ 8, θ ≥ 20°, a rodovia sobe ≤ 1 em 6 ali, e a rodovia não está em ponte (asfalto − chão cru − 1 ≤ `VAO_DA_PONTE`, `Estrada.java:71`) |
| POR CIMA | Δ > 8; ou Δ ≥ 4 com rodovia íngreme ou θ < 20° |
| POR BAIXO | rodovia em ponte e Δ ≤ −6 |
| CORTADA | o resto, e toda restrição recusada |

- **A zona** vai até `(borda da rodovia + 8)/sen θ + 4` em volta da estação.
- **O que se espera:** a pragmática mediu |Δ| ≤ 8 em 88%. Junto com o "trilho de baixo sobe até 16", espero NÍVEL em ~90%. A rodovia mais íngreme que 1 em 12 aparece em 27% dos cruzamentos; por isso o limite de 1 em 6. O teste conta quantos ficam CORTADA.
- **Quantos:** 0,14 a 0,17 cruzamento por km, cerca de 1 por linha e cerca de 1 por 100 km².

**A construção, nas colunas da rodovia** (|lado da rodovia| < borda, do array de colunas da rodovia; se a rodovia está destruída ali, o trilho constrói o próprio leito):

| tipo | o que o trilho faz |
|---|---|
| NÍVEL | só a coluna do trilho: `ASFALTO_COM_TRILHO` (RUMO) em ⌊altura da coluna da rodovia⌋, e a variante de meia altura se a rodovia tiver laje. O trilho segue o asfalto coluna a coluna |
| POR CIMA | o tabuleiro em h − 1, sem pilar a menos de borda + 1 da rodovia, sem limpar abaixo |
| POR BAIXO | limpa de h + 1 a asfalto − 2 só em \|lado do trilho\| ≤ 2,5 (sai o pilar da ponte rodoviária que cair ali; o tabuleiro fica) |
| CORTADA | nada; o trilho para 8 blocos antes, dos dois lados (trecho arrancado) |

**No talude da rodovia** (de borda a borda + 8), na zona NÍVEL: a altura do trilho vai de forma linear da altura da coluna da rodovia até o perfil do trilho. Isso é a rampa de encontro, e não deixa degrau.

**As cancelas** (só no NÍVEL; canais 831 a 835)
- **Onde:** uma em cada beira da rodovia, com o poste **fora da pista**, a borda + 0,5 do eixo dela, na coluna que é do trilho. Nenhum carro estaciona ali: a célula mestra do carro "entra sempre" (`C/Estacionar.java:46-53`). Fica a 4/sen θ do eixo do trilho, no lado da mão que chega.
- **O braço:** no eixo do mundo mais perto da normal da rodovia, com 4 blocos.
- **O estado:** abaixada 35%, levantada 25%, quebrada 25%, caída 15% (o braço no chão firme). Ausente com 10% por cruzamento.
- **A placa da cruz:** com 70% de chance, 10 a 15 blocos antes, à direita.
- **A construção:** uma lista pura de células, como a Pegada dos carros. Cada chunk escreve só as células das suas colunas.

## 9. A construção no chunk

**`Estrada.place`** (`R/estrada/Estrada.java:106-133`):

```java
boolean fez = Terraplenagem.aplainar(level, x0, z0, rodovias);                        // 113
List<Trecho> trechos = rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15);
Coluna[] colunas = trechos.isEmpty() ? null : colunas(rodovias, trechos, x0, z0);   // sai de dentro do if (116)
if (colunas != null) for (int i = 0; i < 256; i++) if (colunas[i] != null) { construir(...); fez = true; }
List<Ferrovias.Trilho> trilhos = rodovias.ferrovias().trilhosPerto(x0, z0, x0 + 15, z0 + 15, Trilhos.ALCANCE);
fez = Trilhos.construir(level, x0, z0, rodovias, trilhos, colunas) || fez;             // NOVO
if (colunas != null && fez) postes(level, rodovias.desgaste(), x0, z0, trechos, colunas, trilhos);  // pula o trilho
fez = Construcao.construir(level, x0, z0, rodovias) || fez;                            // 128
for (DepoisDasRuinas depois : DEPOIS) fez = depois.construir(level, x0, z0, rodovias) || fez;
```

- **Os postes depois do trilho:** um poste a menos de meia largura + 2,5 de um trilho não nasce. Assim nenhum poste fica em cima da via, e não sobra braço solto, como aconteceria se o trilho apagasse um poste já posto ([[o-que-ficou-solto-desaba]]).
- **Os prédios depois:** a fundação dos prédios cobre o resto do talude.

**Por coluna (`Trilhos.coluna`)**
- **Quem é dono:** o trilho de menor |lado| entre os que estão a menos de meia largura + 16.
- **O trilho em si:** é de **todos** os trilhos perto. A coluna recebe o bloco do trilho se `|lado − desvio da via| ≤ 0,5·max(|dirX|, |dirZ|)`, a regra de `Estrada.java:287-295`. Assim a agulha do ramal e as vias do pátio aparecem juntas.
- **A altura:** h = ⌊altura⌋, e meio = fração ≥ 0,5.

| obra / lugar | \|lado\| ≤ 2,5 (o lastro) | 2,5 a meia largura (a berma) | até + 16 |
|---|---|---|---|
| LEITO | aterro de chão real + 1 até h − 1; `limparAcima(h + 1)`; LASTRO ou TRILHO em h (laje se meio) | chão do bioma em h | talude de 45° (aterro ou corte), como `Estrada.talude` (`:316-336`) |
| LEITO com vão real > 10 (cratera, ravina) | pontilhão: tabuleiro em h − 1, pilar se for estação de pilar | mureta | nada |
| VIADUTO | concreto em h − 1, trilho em h; pilar central de 3 de largura a cada 20 blocos, do chão real + 1 a h − 2 | mureta por ruído (como `:216-222`) | nada |
| TÚNEL | trilho em h; ar de h + 1 a h + 5; teto em h + 6 | parede de h a h + 6; teto | nada; na boca, o testa de concreto até o chão real |
| PÁTIO | plano em H; as vias | plano em H | talude de 45° |
| zona de passagem | tabela da seção 8 | | |

**O estrago** (canais 821 a 829, pela semente do trilho; inteiro nos 80 das pontas e nas zonas de NÍVEL)

| canais | estrago |
|---|---|
| 821-823 | trilho arrancado: a cada 120 blocos, 25% de um pedaço de 8 a 40; sobram os dormentes (ESTADO = SEM_TRILHO) ou só o lastro |
| 824-826 | coberto: o padrão do `Desgaste.cobertura`, a cada 64 blocos, 25% de chance |
| 827 | viaduto caído: **o vão inteiro entre dois pilares**, 20%; entulho no chão firme embaixo. O vão vizinho segue apoiado nos seus dois pilares, então nada fica solto |
| 828 | boca do túnel entulhada: 15% |
| 829 | dormentes de madeira ou de concreto, por linha |
| ruído 840+ | trilho torto em ~10% |

**Os blocos novos** (mod Ruínas, arte por código, nada da Mojang):

| bloco | o que é | propriedades |
|---|---|---|
| `TRILHO` | lastro, dormentes e trilhos num bloco cheio; os trilhos saem 1 a 2 px acima | RUMO de 0 a 7, de 22,5 em 22,5°; ESTADO: inteiro, torto, sem trilho; METADE |
| `LASTRO` e `LAJE_DE_LASTRO` | o lastro sozinho | — |
| `ASFALTO_COM_TRILHO` | o trilho embutido no asfalto | RUMO e METADE |
| `CANCELA` | o poste e o braço | FACING; PARTE: poste ou braço; ESTADO |
| `PLACA_DA_CRUZ` | a placa de passagem de nível | — |
| `PARA_CHOQUE` | o fim do pátio terminal e do ramal | — |

- **Como sair os 8 rumos com poucos modelos:** 4 modelos (elemento girado em 0, 22,5, 45 e −22,5°), mais o giro do blockstate de 90 em 90. Nas retas o rumo é exato; nos arcos (9,7% do comprimento), vale o mais perto.

## 10. O que muda em cada arquivo

| arquivo | mudança |
|---|---|
| `R/povoado/Povoados.java:45-63` | `FERROVIA(2.5, 3.5)` |
| `R/povoado/Povoados.java:76-78` | `rua()` = `via == RUA \|\| via == AVENIDA`, mais `ferrovia()`. Zero regressão: RODOVIA continua false; RUA e AVENIDA continuam true |
| `R/povoado/Povoados.java:306` e `PlantaDaMetropole.java:287-299` | `menor` passa a ser do pacote; `cruzamento` e `trechoDe(a, b, semente, xs, zs, via)` passam para cá |
| `R/povoado/Ferrovias.java` (nova) | a rede, as portas, as linhas, os ramais, `trilhosPerto` e `aoLado` |
| `R/povoado/Roteador.java` (nova) | o A* e o desenho dos arcos |
| `R/estrada/PerfilDoTrilho.java` (nova) | o perfil, as restrições, as obras e os cruzamentos |
| `R/estrada/Trilhos.java` (nova) | as colunas, as cancelas e o estrago |
| `R/estrada/Estrada.java:106-133` e `:351-396` | a ordem da seção 9; `postes` recebe os trilhos |
| `R/estrada/Rodovias.java:87-122` | campos `ferrovias` e `perfilDoTrilho`. `de` passa os centros dos vulcões (`Vulcoes.centroDaCelula(SalDosVulcoes.de(mundo), …)`). Os construtores velhos usam "sem vulcões": os testes continuam |
| `R/estrada/Rodovias.java:247-253` | `plantaDaRuina` também passa `ferrovias.trilhosPerto(caixa, 0)` |
| `R/estrada/Rodovias.java:256-258` | `plantaDaRodovia` passa as `ferrovias` |
| `R/cidade/PlantaDaRuina.java` | `livre` (`:135-156`) e `solto` (`:120`) recusam o lote a menos de `trilho.folga()` = meia largura + 16 + 2,5 (22 na linha) do eixo. A pragmática mediu 0,8 ruína por 100 km² no corredor |
| `R/cidade/PlantaDaRodovia.java:174-208` | `longeDeTudo` recusa o lote a menos da folga de um trilho |
| PlantaDaVila, PlantaDaMetropole, Terraplenagem, `faixaConstruida`, Greide | **nada** |
| `C/Frota.java:97` e `:127` | os dois `switch (via)` são exaustivos e param de compilar: `case FERROVIA -> throw new IllegalArgumentException("trilho não tem carro")`. O de `:154` tem `default` |
| `mods/dev/.../ComandosDev.java:887` e `:907-908` | usam `rua()`, sem mudança de efeito |
| ferramentas | `/dd povoados` (`mapa/MapaPovoados.java:88`, segundo o mapa) desenha a malha. Novo `/dd ferrovia perfil` (km, % de cada obra, túneis por km, cruzamentos por tipo) e `/dd ferrovia ir <patio\|passagem\|tunel\|viaduto\|ramal\|ao_lado\|nivel\|cortada>` |

## 11. Esboço do código

```java
// R/povoado/Ferrovias.java — conta pura
public final class Ferrovias {
	public static final double LIGACAO_MAXIMA = 2.0 * Povoados.CELULA_METROPOLE;   // 12.288
	static final int BUSCA = 2, BUSCA_REGIAO = 3, BUSCA_VILAS = 3;
	static final double SEM_FERROVIA = 0.10, CHANCE_LINHA = 0.5, CHANCE_PASSAGEM = 0.7, ANGULO_PASSAGEM = 110;
	static final double CHANCE_RAMAL = 0.3, AO_LADO = 400, RAMAL_MAXIMO = 2500, RECUO_AGULHA = 1200;
	public static final int PORTA = 48, PATIO = 320, PASSAGEM = 400, AFASTA_PASSAGEM = 64, PLATAFORMA = 128;
	static final double FOLGA_VILA = 64, FOLGA_METROPOLE = 100, FOLGA_PONTA = 30, FOLGA_VULCAO = 640;
	static final double DESVIO_MAXIMO = 2000, FINAL_VILA = 48, FINAL_METROPOLE = 40, LONGE_DA_RODOVIA = 24;
	static final long SAL_LINHA = 0xF3220_7A11L, SAL_PATIO = 0xBA710_9A71L, SAL_RAMAL = 0x7A3A1_D35AL;
	static final long C_LINHA = 801, C_SEM = 802, C_PASSAGEM = 803, C_PORTA = 804, C_VIAS = 805, C_CURVA = 807,
			C_RAIO = 808, C_RAMAL = 811;                                         // 821+ no Trilhos, 831+ nas cancelas

	@FunctionalInterface public interface Vulcoes { List<double[]> centros(double x0, double z0, double x1, double z1); }
	public enum Papel { LINHA, RAMAL, PATIO }
	/** O que o chunk e as plantas recebem: o eixo e quanto ele ocupa de cada lado. */
	public record Trilho(Trecho trecho, Papel papel, double meiaEsquerda, double meiaDireita, int vias, Trecho mae, double agulha) {
		public double folga() { return Math.max(meiaEsquerda, meiaDireita) + 16 + 2.5; }
	}
	public record Porta(Povoado para, double gx, double gz, int rumo, Trilho patio, boolean passagem) {}
	public record Linha(long semente, Povoado de, Povoado ate, Trilho trilho) {}

	public List<Povoado> ligadas(Povoado m) {                     // LRU 4.096; get, calcular fora, put (como noDaCelula)
		if (semFerrovia(m)) return List.of();
		List<Povoado> perto = this.metropolesEm(m.x(), m.z(), BUSCA);
		Povoado vizinhaDeM = maisPerto(m, perto);
		List<Povoado> saida = new ArrayList<>();
		for (Povoado o : perto) {
			double d = m.distancia(o.x(), o.z());
			if (o.equals(m) || d > LIGACAO_MAXIMA || semFerrovia(o) || !rng(m, o, d, perto)) continue;
			boolean essencial = o.equals(vizinhaDeM) || m.equals(maisPerto(o, this.metropolesEm(o.x(), o.z(), BUSCA)));
			if (essencial || this.povoados.dado(semente(m, o), 0, C_LINHA) < CHANCE_LINHA) saida.add(o);
		}
		saida.sort(Comparator.comparingLong(o -> semente(m, o)));
		return List.copyOf(saida);
	}
	boolean semFerrovia(Povoado m) { return this.povoados.dado(m.semente(), 0, C_SEM) < SEM_FERROVIA; }

	public Map<Long, Porta> portas(Povoado m) { /* seção 4; LRU 1.024; chave = semente da outra metrópole */ }

	public Linha linha(Povoado a, Povoado b) {                    // LRU 256; guarda também o "não existe"
		Povoado p = Povoados.menor(a, b), q = p == a ? b : a;
		Porta pp = this.portas(p).get(q.semente()), pq = this.portas(q).get(p.semente());
		if (pp == null || pq == null) return null;
		long s = semente(p, q);
		List<double[]> obst = this.obstaculos(caixa(pp, pq, Roteador.FOLGA), p, q);   // ordem fixa (semente)
		List<double[]> v = Roteador.rota(new double[] {pp.gx(), pp.gz()}, pp.rumo(),
				new double[] {pq.gx(), pq.gz()}, (pq.rumo() + 4) & 7, obst, Roteador.GRADE_LINHA, s, this.povoados);
		if (v == null) return null;
		Trecho t = Roteador.desenhar(no(pp, s ^ 1), no(pq, s ^ 2), s, v, this.povoados);   // CRUZAMENTO nas pontas
		return this.confere(t, p, q) ? new Linha(s, p, q, new Trilho(t, Papel.LINHA, 3.5, 3.5, 1, null, 0)) : null;
	}
	// confere: ≥ raio+48 de vila, ≥ raio+40 de metrópole que não é ponta, fora do proibido, ≤ DESVIO_MAXIMO do segmento P–Q

	public Trilho ramal(Povoado vila) { /* seção 6; LRU 4.096, guardando o "nenhum" */ }

	public List<Trilho> trilhosPerto(int x0, int z0, int x1, int z1, double folga) {
		// regiões de 256 (LRU 4.096; List.of() compartilhada na região vazia), como Rodovias.daRegiao (Rodovias.java:298-313):
		//  - metrópoles a ±BUSCA_REGIAO quadrados → ligadas → par (menor, maior), sem repetir a semente → caixa prévia
		//    = caixa(m, o) ± (DESVIO_MAXIMO + 900 + folga) → linha(p, q) → Povoados.indicesPerto
		//  - os pátios de portas(m) das metrópoles cujo círculo + 1.000 encosta na região
		//  - os ramais das vilas a ±BUSCA_VILAS quadrados de vila
		//  ordem final: pela semente do trecho
	}
}
```

```java
// R/estrada/PerfilDoTrilho.java — o núcleo da aceitação e do envelope
record Restricao(double s0, double s1, double lo, double hi) {}
static double dist(Restricao a, Restricao b) { return Math.max(0, Math.max(a.s0() - b.s1(), b.s0() - a.s1())); }
static boolean compativel(Restricao c, List<Restricao> aceitas, double sub) {
	if (c.lo() > c.hi()) return false;
	for (Restricao j : aceitas) {
		double d = dist(c, j);
		if (c.lo() - sub * d > j.hi() + 1e-9 || j.lo() - sub * d > c.hi() + 1e-9) return false;
	}
	return true;
}
static void limitar(double[] h, double passo, double sub, List<Restricao> aceitas) {
	int n = h.length - 1;
	double[] lo = new double[n + 1], hi = new double[n + 1];
	for (int i = 0; i <= n; i++) {
		lo[i] = Double.NEGATIVE_INFINITY; hi[i] = Double.POSITIVE_INFINITY;
		Restricao aqui = new Restricao(i * passo, i * passo, 0, 0);
		for (Restricao r : aceitas) {
			double d = dist(aqui, r);
			lo[i] = Math.max(lo[i], r.lo() - sub * d);
			hi[i] = Math.min(hi[i], r.hi() + sub * d);
		}
	}
	double degrau = sub * passo;
	for (int i = 0; i <= n; i++) {
		if (i > 0) h[i] = Math.max(h[i - 1] - degrau, Math.min(h[i - 1] + degrau, h[i]));
		h[i] = Math.max(lo[i], Math.min(hi[i], h[i]));
	}
	for (int i = n - 1; i >= 0; i--) {
		h[i] = Math.max(h[i + 1] - degrau, Math.min(h[i + 1] + degrau, h[i]));
		h[i] = Math.max(lo[i], Math.min(hi[i], h[i]));
	}
}
```

- O `Roteador` fica como na seção 8.3 da pragmática, com o `desenhar` do `Trecho` e a trava do desvio.
- A geometria nova (arcos, ângulos) usa `StrictMath`, para nenhum limiar depender de 1 ulp.

## 12. Caches e custo

| o quê | custo | guardado em |
|---|---|---|
| `ligadas(m)` | 25 hashes e o teste RNG | LRU 4.096 |
| `portas(m)` | `ligadas`, as rodovias de m e os obstáculos | LRU 1.024 |
| `linha` | A*: p50 2.100 e p95 8.200 estados (medido pela pragmática); 1 a 10 ms em Java (estimado) | LRU 256, ~37 KB por linha de 6 km (~10 MB) |
| `ramal(v)` | 70% sai no primeiro dado | LRU 4.096 |
| perfil de uma linha mediana (6,2 km) | ~195 medidas × 2,1 ms (D08:446) ≈ **0,4 s**, uma vez | `PerfilDoTrilho` |
| pátio | 9 medidas | `PerfilDoTrilho` |
| as rodovias cruzadas | ~0,3 s cada, se o perfil delas ainda não existe (seria pago de qualquer jeito) | o Greide da rodovia |
| **por 100 km²** | ~230 medidas ≈ **0,5 s**, contra ~4,9 s das rodovias: **+10%** (estimado) | — |
| o chunk | a região guardada (a maioria vazia), mais `posicao` em janela, como a rodovia | — |

A primeira visita a uma metrópole com trem soma ~0,4 a 1 s aos 5,4 s de hoje (D08:513-515). A planta da metrópole não lê o trilho.

## 13. Testes de conta pura

**`FerroviasTest`**
1. Mesmo sal dá a mesma malha.
2. `ligadas` é simétrica, em 2.000 metrópoles.
3. **A conta local bate com a global:** em 80 × 80 km, a força bruta com todas as metrópoles dá as mesmas ligações.
4. **A ordem não importa:** 300 regiões em ordem embaralhada, cada uma numa instância nova, dão a mesma lista de sementes e os mesmos pontos.
5. Nenhum ponto a menos de raio + 48 de vila, nem a menos de raio + 40 de metrópole que não é ponta.
6. Nenhum ponto no proibido.
7. Desvio ≤ 2.000.
8. Fora dos arcos, todo segmento é múltiplo de 45° (até 1e-6). O raio fica ≥ 160.
9. Os pátios de uma metrópole não se sobrepõem, ficam a ≥ 15° das saídas de rodovia, e nenhuma rodovia passa a menos de 24 deles.
10. Trilho contra trilho: ≤ 1 por 1.000 km, e sempre CORTADA.
11. **A densidade:**
    - 5 a 10 km por 100 km²;
    - 8 a 22% das metrópoles sem trem;
    - 20 a 40% com pátio de passagem;
    - 2 a 6% das vilas com ramal.
12. Os canais 8xx são únicos e não batem com os já usados (`Desgaste` 11-18, `Estrada` 31 e 40-43, as plantas).

**`PerfilDoTrilhoTest`** (chão de mentira)
1. A subida nunca passa de 1/40 na linha e de 1/30 no ramal.
2. No pino NÍVEL, o trilho fica na altura exata do asfalto.
3. POR CIMA fica ≥ asfalto + 6 na zona; POR BAIXO, ≤ asfalto − 6.
4. Dois pinos incompatíveis: o segundo vira CORTADA.
5. Um morro de 40 × 300 vira túnel; um vale vira viaduto; a crista de 1 estação não vira túnel.
6. O ramal sai na altura da linha.
7. O pátio é plano.
8. Sem recursão: o perfil do ramal pedido por 8 threads ao mesmo tempo, sem exceção e com o mesmo valor.
9. A rodovia não muda: o perfil dela é o mesmo antes e depois de o trilho pedir.

**As plantas e a estrada**
- `PlantaDaRuinaTest`: nenhum prédio a menos de `folga()` de um trilho.
- `PlantaDaRodoviaTest`: nenhum posto no corredor.
- O poste a menos de meia largura + 2,5 de um trilho não nasce.

**Os de hoje passam sem mudança:** PovoadosTest, GreideTest, PlantaDaVilaTest, PlantaDaMetropoleTest, CarrosTest.

## 14. Ordem de implementação, por rodadas com fotos

1. **A conta da rede:**
   - `Via`, `rua()`, `Ferrovias`, `Roteador`;
   - pátios só terminais (`CHANCE_PASSAGEM` = 0 primeiro);
   - testes de 1 a 12;
   - `/dd povoados` com a malha, e o mapa para o dono aprovar a densidade.
2. **O perfil:** `PerfilDoTrilho` e os cruzamentos (testes); `/dd ferrovia perfil` num mundo novo, para medir túneis e obras no chão cru de verdade antes de fechar 1 em 40.
3. **A construção:** `Trilhos` e os blocos, com uma prévia da arte por código no `lab/` (registrar na tabela de `docs/arquitetura/01-ambiente.md`); a ordem no `Estrada.place`, os postes, as plantas, a Frota. Fotos: reta, diagonal, arco, aterro, corte, viaduto, túnel, pátio.
4. **O resto:** o estrago, as cancelas e a placa, o ramal, e o pátio de passagem (0 → 0,7). Fotos: nível, por cima, por baixo, cortada, ramal, passagem.

Antes de cada rodada dar por terminada:
- `gradlew.bat build` passa em `mods/ruinas` **e** em `mods/carros` (a Frota);
- `python lab/t_docs.py` passa;
- a documentação viva fica em dia: `docs/arquitetura/08`, ou um `10-a-ferrovia.md` novo com a porta e o mapa; e a situação do M4A1a em `docs/design/02-roteiro-capitulo-1.md`.

## 15. Decisões para confirmar com o dono

1. **"Sem ligar 100%":** `SEM_FERROVIA` = 0,10 (14% das metrópoles sem trem, ~7,4 km por 100 km² com os ramais, ~20% da rodovia)? Ou 0 (todas com trem, ~8 km), ou 0,2 (27% sem trem, ~5 km)?
2. **A linha "passa pelas grandes cidades":** em ~29% das metrópoles ela passa ao lado, num pátio de passagem, e nas outras termina num pátio. Ou só pátios terminais?
3. **A chegada fora do círculo** diverge da lição (item 1 da seção 16): pátio a raio + 48, com o acesso até a ponta da avenida no M4A1b.
4. **Trilho em 8 rumos** (0, 45, 90, 135°, mais as curvas), para não virar escada no bloco. O dono julga se o mapa parece "desenhado demais".
5. **A subida de 1 em 40** e a frequência de túneis (~0,2 por km no relevo do m1g), a confirmar com o `/dd ferrovia perfil`.
6. **Os vulcões:** o trilho contorna a região toda (640). Ou ele pode cruzar as terras vulcânicas fora do cone (raio 360), o que dá menos linhas perdidas?
7. **Na rodovia íngreme ou muito oblíqua**, a passagem fica CORTADA (o trilho para dos dois lados). Por baixo da rodovia, só sob uma ponte que já existe.
8. **Ramais:** 30% das vilas candidatas (~3,6% de todas). "Ao lado" fica como lugar da parada do M4A1b.
9. **Variações por linha** (proposta, nada com cara de padrão): dormentes de madeira ou concreto; 1 a 4 vias no pátio; linha eletrificada com postes de catenária (a energia é a moeda da lore), para o M4A1b.
10. **Carro parado na passagem de nível:** fica permitido, como cena? A cancela fica fora da pista, então o carro não a apaga.

## 16. Avisos pela trava de coerência

1. **A lição contra a proposta**
   - **O que a lição diz:** `docs/aprendizados/a-ligacao-termina-na-primeira-rua.md`, em "Como usar", manda que qualquer rede nova, "um trilho" incluído, pare "na borda da cidade grande, na primeira rua", e prenda a altura da rua na da rede.
   - **O que as três propostas e a malha final fazem:** o trilho termina fora do círculo (raio + 48), sem prender rua nenhuma.
   - **Por quê:**
     - o trilho de 1 em 40 não sobe a grade de 1 em 12;
     - o pátio pede 320 a 400 blocos retos e planos;
     - evita o degrau do `putIfAbsent` (`PlantaDaMetropole.java:166-167`), quando duas ligações prendem a mesma rua;
     - zero mudança na metrópole.
   - **O espírito da lição continua:** o trilho não corta a grade.
   - **Quem decide é o dono.** Se ele aceitar, a lição ganha a exceção do trilho. Se não aceitar, a opção A do mapa (entrar até a primeira rua) volta, e pede mudar o `encontro`, o `presas` e um `faixaConstruida` do trilho.
2. **As linhas do `C/Frota.java` mudaram.** Os `switch` estão em `:97` e `:127` no disco (o arquivo tem mudanças não commitadas). O mapa cita `:79-83` e `:109-113`, do commit b0e5f16. Não é divergência de documento.
3. **Os números de relevo** (túnel, ponte, cruzamento em nível) vêm do mapa de superfície do m1g (1 km², com crateras filtradas por mediana). Não vêm do chão cru do jogo. São estimativa até a medida da rodada 2.