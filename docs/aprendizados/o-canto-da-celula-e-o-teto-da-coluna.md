---
title: O chão cru do 1.20.1 vem em células de 4, e os cantos delas dão o teto de cada coluna; uma grade mais rala dá só um piso
atualizado: 09/10/2026
forca: FORTE
tema: jogo
responde: "o corte (o aterro) fica até N" · "vamos medir o chão a cada 8 (a cada 16)" · "o limite vale em toda coluna?" · "o maior medido foi X, então está garantido" · "quantas medidas do chão cru eu preciso?"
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
Custo: uma medida do chão cru a cada ~16 colunas da área conferida (~2 ms cada no jogo); por isso o teto se confere só onde a obra se
afasta do chão (o assento, a volta), e no resto se diz que não há teto.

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

## Como usar
- Toda regra "o chão cru fica a até N do alvo" (o terminal, o aeroporto, a pista de terra, a queda): dizer se o N vale por coluna (os
  cantos de toda célula) ou só nos pontos medidos (um piso); se for piso, medir o maior de verdade num chão de células antes de
  escrever o número.
- Um teste do teto por coluna usa um chão que tenha a propriedade (o `RelevoDeMentira.nasCelulas`, ou o `QuedasDoMundoTest.nasCelulas`
  sobre outros cantos): o `RelevoDeMentira` puro é uma curva suave entre os cantos dos quadrados das oitavas, e uma coluna pode passar
  um pouco dos cantos.
- A medida do jogo de uma terraplenagem diz os dois: o piso (o maior medido) e o teto (pelas células).

## Os limites
- A propriedade vale para o chão CRU do gerador (a densidade e o `getBaseHeight`). O que vem depois (as crateras, as ravinas, as
  cavernas que abrem na superfície) cava abaixo dos cantos: é buraco a tapar, não corte.
- Outro `noise_settings` (outro `size_horizontal`) muda a célula: conferir o `getCellWidth` antes de reusar o 4.

## De onde veio
`python lab/fonte_mc.py NoiseBasedChunkGenerator` (o `iterateNoiseColumn`: o `NoiseChunk` de uma célula, o `updateForX` e o
`updateForZ` pela fração da coluna nela) · `mods/terra/src/main/resources/data/devilsden_terra/worldgen/noise_settings/ermo.json` ·
o `QuedasDoMundo.CELULA_DO_GERADOR`, o `medirComAssento` e o `corteNasCelulas` · o QuedasDoMundoTest (`oCorteDeCadaColunaTemTeto`) ·
[[../arquitetura/12-os-aeroportos]], "As quedas de avião fora do aeroporto" · a lição vizinha, do chão de mentira:
[[o-chao-de-mentira-se-calibra-pelo-jogo]]
