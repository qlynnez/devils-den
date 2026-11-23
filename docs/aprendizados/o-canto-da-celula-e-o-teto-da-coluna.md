---
title: O chão cru do 1.20.1 vem em células de 4, e os cantos delas dão o teto de cada coluna; uma grade mais rala dá só um piso
atualizado: 22/11/2026
forca: FORTE
tema: jogo
responde: "o corte (o aterro) fica até N" · "vamos medir o chão a cada 8 (a cada 16)" · "o limite vale em toda coluna?" · "o maior medido foi X, então está garantido" · "quantas medidas do chão cru eu preciso?" · "fora do assento a obra segue o chão, não precisa de teto"
---

## A regra
O chão cru (o `Greide.chaoEm`, o `getBaseHeight` do gerador) sai da densidade interpolada em **células de 4 × 4 colunas**, com os
cantos nos múltiplos de 4 (o `NoiseBasedChunkGenerator.iterateNoiseColumn` do 1.20.1; o `noise_settings` do ermo tem
`size_horizontal` 1, a célula de 4). A densidade de cada coluna é uma mistura, de pesos positivos, das dos 4 cantos da célula dela:
acima do canto mais alto, os quatro dão ar. Por isso:
1. o chão de uma coluna **nunca fica acima do canto mais alto** da célula dela; abaixo do mais baixo, só onde uma caverna ou um túnel
   abre na superfície (um buraco a tapar, como as ravinas);
2. um limite de terraplenagem ("o corte e o aterro até N") só vale **por coluna** se for conferido nos cantos de TODA célula que tem
   uma coluna na obra: para cada coluna, o pior de alvo − o canto mais baixo e o canto mais alto − alvo;
3. a conferência numa grade mais rala (a de 8, a de 16) ou fora dos cantos dá só um **piso**: o maior medido é um número que a coluna
   de verdade pode passar. O documento diz qual dos dois saiu ("até N nos pontos medidos" não é "até N").
Custo: uma medida do chão cru a cada ~16 colunas da área conferida (~2 ms cada no jogo). Onde a obra é grande e a conferência
antes do lugar sairia cara, o teto vira parte da CONTA da obra, medido sob demanda: a coluna serve sem medir se o alvo fica a até N
do canto mais alto e do mais baixo da célula dela; senão, ela é medida e o alvo fica a até N dela (o campo das quedas de avião, desde
09/10/2026). "Sem teto" no resto da obra é uma escolha que o jogo cobra: ver abaixo.

## O que foi medido
09/10/2026 (as quedas de avião fora dos aeroportos, [[../arquitetura/12-os-aeroportos]], "O chão"; a revisão do M4A2f):
- a regra dos assentos declarava "o corte e o aterro até 4 no assento e até 6 na volta", conferidos numa grade de 8 no assento e nos
  nós de 16 na volta. No relevo dos testes, coluna a coluna, o assento chegou a **6** (286 colunas acima de 4) e a volta a 6;
- conferido nos cantos das células de 4 (o `medirComAssento` refeito), o assento ficou em **4** e a volta em **5**, em cada coluna; no
  chão das células do gerador (o `RelevoDeMentira.nasCelulas`), o `oCorteDeCadaColunaTemTeto` do QuedasDoMundoTest confere toda coluna;
  um morrote de 9 num canto da grade de 4 que a de 8 não vê tira a queda do lugar;
- o preço: ~490 medidas do chão cru por queda sorteada no ermo e ~710 na aproximação (eram ~200 e ~330), e os lugares mais duros
  (a barriga da aproximação foi de 86% a 81% com 32 lugares; com 48 lugares e a faixa até 7.000, 89%);
- o `/dd aviao quedas ... corte` do jogo amostrava a cada 8 (1 de 64 colunas): agora diz o piso (o maior nos cantos) e o teto de cada
  coluna (os cantos da célula), ~7.500 medidas na caixa de raio 32.000 do relevo dos testes (~15 s).

09/10/2026, a medida do jogo do resto da obra ("sem teto"), e o teto que ela pediu (o campo das quedas, [[../arquitetura/12-os-aeroportos]],
"Medido no jogo", a regra dos assentos):
- **no jogo** (o mundo teste_m4t, a semente 20261003, o `/dd aviao quedas 32000 m4a2fg_quedas corte`): 15 sorteadas e 12 achadas (o
  ermo 12 de 14; o teco-teco 8 de 8, o bimotor 2 de 2, o jato médio 1 de 1, o jato regional 1 de 2, a H1 sem lugar por 18 recusas de
  ruína, e o turbo-hélice 0 de 2); o corte ou aterro **14 nos cantos e 15 de teto por coluna numa queda inteira de teco-teco** em
  (28.982, −22.227) (o assento de raio 12, o nível 69; a média 0,74), e todas as outras até 6 nos cantos (até 8 por coluna). O assento
  e a volta tinham teto (4 e 6): o 14 era do CAMPO, a superfície dos nós de 16 sem teto por coluna, que passava por baixo de uma
  crista estreita entre os nós. Nas fotos do teste_m4s, a queda de teco-teco de corte 14 era uma vala estreita de paredes de pedra em
  degrau: uma obra, e não uma queda;
- **no relevo dos testes**, a mesma regra sem teto dava no campo até **3** (o relevo é liso abaixo da oitava de 32): o chão de mentira
  não mostrava o caso (a lição vizinha, [[o-chao-de-mentira-se-calibra-pelo-jogo]]). O caso do jogo virou um teste de mentira (a crista
  de 14 nos cantos entre os nós de 16: a regra sem teto cava a vala de 15), e o relevo serrilhado (os dentes das serras), um chão mais
  áspero (a regra sem teto, até 6 em 505 colunas de 165 quedas);
- **o teto do campo** (até 3 em cada coluna, pelos cantos e, onde eles não bastam, a coluna): no relevo nas células, no serrilhado e na
  crista, nenhuma coluna acima de 3; o preço, com a chance do estudo (13% das células do ermo, 09/10/2026), ~1.540 medidas por queda
  achada (1 a cada ~17,6 colunas, ~3 s no jogo espalhados pelos chunks dela; o pior chunk do ChaoDaQueda ~40 medidas, ~130 no
  serrilhado; o chunk que monta o plano das cenas do mod Carros paga de uma vez também as do plano, ~146 em média e até ~695 num jato
  largo, ~1,4 s) e a conferência do lugar 1% mais cara. Desde a decisão do dono de 09/10/2026 (~1 queda a cada 170 km² no ermo, 41%
  das células), a mistura do teste ganhou quedas do ermo, de aviões menores: ~1.390 por queda (1.386 no `oTetoDoCampoEOCusto`, ~2,8
  s), o pior chunk 65 nas 413 quedas do relevo e 139 no serrilhado (o maior de mais quedas), o chunk que monta o plano ~123 em média e
  o mesmo até ~695; o custo por coluna quase não mudou (1 a cada ~17,7). Desde a junção com o contorno irregular do assento
  (10/10/2026), o assento maior e a volta mais larga são medidos já na conferência do lugar (~565 por queda sorteada, eram ~480) e
  ficam guardados: o chão inteiro ~1.270 por queda (1 a cada ~19,3 colunas, ~2,5 s), o pior chunk 37 nas 409 quedas do relevo e 139
  no serrilhado, o chunk que monta o plano ~117 em média e até ~744 (~1,5 s). Com o teto 2, a célula só dispensa a
  coluna se os cantos variam até 4: o pior chunk ~140 (~190 no serrilhado) e a conferência 7% mais cara.

22/11/2026 (a ruína solta, a B2 dos ajustes da Alpha, [[../arquitetura/08-cidades-e-estradas]], "As ruínas soltas" e "A ruína no
morro"): o dono achou duas casas de uma ruína num espigão (o piso no chão cru do MEIO do lote, sem conta de declive: um pedestal de 8 e
um entalhe de 25). A regra nova confere o piso nos cantos de toda célula de 4 que cobre o lote com 1 de folga (o `assento` da
PlantaDaRuina, até 4):
- no PlantaDaRuinaTest, nos três relevos nas células (o relevo, o serrilhado e o morro de dentes 42), o pior canto (os que limitam uma
  coluna do lote ou da folga, contados coluna a coluna) e a pior coluna do lote e da folga ficaram em **4** (com a regra de antes, a
  pior coluna do lote era 9, 14 e 37);
- o preço: ~32 a 43 medidas do chão cru por ruína no teste e ~45 no relevo do save do dono (eram ~3; ~0,1 s no jogo, uma vez por
  ruína), com os cantos guardados num mapa da ruína (as 16 tentativas e os 3 prédios repetem cantos) e os 4 de fora medidos primeiro;
- o limite da lição, medido: no heightmap do save do dono (o mundo, e não o chão cru), 9,4% dos prédios da regra nova ainda têm uma
  coluna a mais de 4 do piso (1,5% a mais de 8, com os cantos da revisão da junção 30; com a regra de antes, 30,7% e 13,7%). O que vem depois do chão cru (as crateras, as
  ravinas, os arcos) não está nos cantos: o teto é do chão cru ([[a-conta-nao-e-o-mundo]]).

## Como usar
- Toda regra "o chão cru fica a até N do alvo" (o terminal, o aeroporto, a pista de terra, a queda): dizer se o N vale por coluna (os
  cantos de toda célula) ou só nos pontos medidos (um piso); se for piso, medir o maior de verdade num chão de células antes de
  escrever o número.
- Um teste do teto por coluna usa um chão que tenha a propriedade (o `RelevoDeMentira.nasCelulas`, ou o `QuedasDoMundoTest.nasCelulas`
  sobre outros cantos): o `RelevoDeMentira` puro é uma curva suave entre os cantos dos quadrados das oitavas, e uma coluna pode passar
  um pouco dos cantos.
- A medida do jogo de uma terraplenagem diz os dois: o piso (o maior medido) e o teto (pelas células), de cada pedaço da obra com
  teto diferente (o assento, a volta e o campo das quedas: o integrador confere cada um contra o dele).
- O teto que não dá para conferir antes (a obra grande, o lugar tentado muitas vezes) entra na conta da obra, sob demanda, pelos
  cantos e, onde eles variam mais que 2 × N, pela coluna; a conta continua pura (o chão cru do gerador, nunca o mundo).
- A boca de uma caverna (a coluna abaixo do canto mais baixo) não é o chão: conta do canto, como um buraco a tapar.
- Os cantos de uma faixa de colunas (de c0 a c1): do floorDiv de c0 por 4 ao ceilDiv de c1 por 4. A coluna num múltiplo de 4 é ela
  mesma um canto, e a célula seguinte não entra; o floorDiv de c1 por 4 mais 1 mede uma fileira a mais, a até 5 blocos da obra, que
  pode recusar o lugar ou mudar o nível à toa (a B2 até a revisão da junção 30, 22/11/2026: de 1,2% a 1,5% dos lotes mudavam de piso só por ela).

## Os limites
- A propriedade vale para o chão CRU do gerador (a densidade e o `getBaseHeight`). O que vem depois (as crateras, as ravinas, as
  cavernas que abrem na superfície) cava abaixo dos cantos: é buraco a tapar, não corte.
- Outro `noise_settings` (outro `size_horizontal`) muda a célula: conferir o `getCellWidth` antes de reusar o 4.
- Só o que está dentro do `interpolated` do `final_density` se interpola na célula. No ermo, o noodle fica fora (o `min` com o
  `overworld/caves/noodle`): o túnel que abre na superfície exatamente num CANTO rebaixa o chão cru dele, e as colunas de dentro da
  célula, sem o túnel, ficam acima do canto rebaixado. Se ele era o mais alto, o teto pelos cantos fica baixo pela fundura do túnel
  (até ~4 blocos): raro, e conta como o buraco que vem depois (a revisão da junção 30, 22/11/2026, na B2).

## De onde veio
`python lab/fonte_mc.py NoiseBasedChunkGenerator` (o `iterateNoiseColumn`: o `NoiseChunk` de uma célula, o `updateForX` e o
`updateForZ` pela fração da coluna nela) · `mods/terra/src/main/resources/data/devilsden_terra/worldgen/noise_settings/ermo.json` ·
o `QuedasDoMundo.CELULA_DO_GERADOR`, o `medirComAssento` e o `corteNasCelulas` · o QuedasDoMundoTest (`oCorteDeCadaColunaTemTeto`) ·
o teto do campo (09/10/2026): o `QuedasDoMundo.TETO_DO_CAMPO`, o `ChaoCru` e o `Superficie.campo`, o `oCampoDeitaNoChaoDeVerdadeNaCrista`
e o `oTetoDoCampoEOCusto` ·
[[../arquitetura/12-os-aeroportos]], "As quedas de avião fora do aeroporto" · a lição vizinha, do chão de mentira:
[[o-chao-de-mentira-se-calibra-pelo-jogo]]
