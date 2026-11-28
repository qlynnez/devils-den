---
title: O índice da feature no passo é a semente dela, para os biomas todos
atualizado: 28/11/2026
forca: FORTE
tema: jogo
responde: "vou tirar o spring_lava só do bioma novo" · "vou pôr um filtro no lago do jogo" · "um bioma novo com outra lista muda o mundo?" · "como provar que trocar a feature não mudou o mundo?"
---

## A regra
No 1.20.1, cada feature de um chunk nasce com a semente `setFeatureSeed(semente da decoração, índice, passo)` (o
`applyBiomeDecoration` do `ChunkGenerator`, nas linhas 324 e 362 do código do jogo: `python lab/fonte_mc.py ChunkGenerator`), e o índice
é o lugar dela na lista GLOBAL do passo, montada pelo `FeatureSorter.buildFeaturesPerStep` com as listas de TODOS os biomas da fonte (o
construtor do `ChunkGenerator`, nas linhas 92 e 93). Por isso:
1. **trocar uma feature por uma cópia no MESMO lugar da lista de TODOS os biomas mantém o mundo**: a cópia herda o índice, e o mundo sai
   igual (a B4 da rota nova trocou o `lake_lava_surface`, o `lake_lava_underground` e o `spring_lava` por cópias com um filtro no fim);
2. **pôr uma feature nova num passo, tirá-la de todos os biomas, ou trocá-la por uma cópia só em alguns (a cópia e a original passam a
   existir juntas) muda o índice das que vêm depois dela no passo, e com ele a semente delas, em todos os biomas**, mesmo longe do bioma
   mexido. Um bioma novo com uma lista diferente (sem a fonte de lava, com uma feature a mais) também pode mexer na ordem, porque a lista
   global sai de uma busca nas listas de todos os biomas: conferir com o ANTES e o DEPOIS;
3. **um filtro no fim do lugar não gasta o sorteio** (o `PlacementFilter` só diz sim ou não ao ponto): com o filtro sempre dizendo sim,
   as posições e o resto do sorteio ficam os de antes.

## O que foi medido
28/11/2026 (a B4 da rota nova; [[../arquitetura/06-o-chao-do-mundo]], "As águas secas"): o mundo novo `teste_rn_b4` (a semente 20261003)
com o código do main (o ANTES), o do ramo (o DEPOIS) e o do ramo de novo (o CONTROLE), o `/dd mapa 384` em 3 áreas com lagos: a lava
parada (49.404, 47.302 e 39.431 blocos), o magma radioativo (10.865) e as alturas saíram iguais nos três. Uma semente mudada mexeria na
lava parada aos milhares.

## Como usar
- Feature de lugar novo, de lugar tirado ou de bioma novo com outra lista: conte com o mundo inteiro podendo mudar (as fotos e as
  medidas do mundo do jogo), ou ponha a feature nova no FIM do passo, na mesma posição em todos os biomas, e a desligue por um filtro onde
  ela não vale; e prove com o ANTES e o DEPOIS.
- Para tirar uma feature de um bioma sem mudar os outros, troque-a por uma cópia com um filtro (o bioma, uma máscara) no mesmo lugar de
  todas as listas.
- A prova do mundo igual compara o que a GERAÇÃO põe (a lava parada, as alturas), nunca o que escorre ou queima depois: a lava que escorre
  (`flowing_lava`), o fogo e o que eles cobrem mudam de uma rodada para outra com o MESMO código (o CONTROLE da B4: de 30 a 170 blocos de
  lava que escorre e até 5 pixels do mapa das alturas).

## Os limites
- Vale para as features dos biomas (o `features` do JSON do bioma); as estruturas e os carvers têm sementes próprias.
- O índice é por passo: mexer no passo 1 (os lagos) não muda a semente das features do passo 9 (a vegetação), mas o que o passo 1 põe
  no chão muda o que o 9 acha.
