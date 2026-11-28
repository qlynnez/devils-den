---
title: O índice da feature no passo é a semente dela, e a ordem de todos os passos é uma só
atualizado: 28/11/2026
forca: FORTE
tema: jogo
responde: "vou tirar o spring_lava só do bioma novo" · "vou pôr um filtro no lago do jogo" · "vou pôr uma feature nova no fim do passo" · "um bioma novo com outra lista muda o mundo?" · "como provar que trocar a feature não mudou o mundo?"
---

## A regra
No 1.20.1, cada feature de um chunk nasce com a semente `setFeatureSeed(semente da decoração, índice, passo)` (o
`applyBiomeDecoration` do `ChunkGenerator`, nas linhas 324 e 362 do código do jogo: `python lab/fonte_mc.py ChunkGenerator`). O índice é
o lugar dela na lista do passo, mas essa lista é recortada de UMA ordem só para todos os passos: o `FeatureSorter.buildFeaturesPerStep`
liga cada feature à seguinte da lista ACHATADA de cada bioma (o fim de um passo liga no começo do seguinte), faz uma busca em
profundidade sobre o grafo inteiro e recorta cada passo do resultado (o construtor do `ChunkGenerator`, nas linhas 92 e 93). Por isso:
1. **só é segura a troca de uma feature X por uma cópia X' no MESMO lugar de TODAS as listas:** a cópia herda o índice, e o mundo sai igual
   (a B4 da rota nova trocou o `lake_lava_surface`, o `lake_lava_underground` e o `spring_lava` por cópias com um filtro no fim);
2. **pôr, tirar ou trocar uma feature num passo pode mudar o índice das features de OUTROS passos, em todos os biomas.** No nosso mapa,
   uma lagoa nova no FIM do passo 1 (LAKES), num bioma só ou em todos, reordena o passo 2 (LOCAL_MODIFICATIONS): a cratera do leito vai do
   0 para o 3, o espinho do 1 para o 4, e a cratera de lava, a caldeira e o foco radioativo do vulcão sobem para 0, 1 e 2. As crateras, os
   espinhos e o vulcão do mapa inteiro nasceriam com outra semente. Hoje o passo 9 escapa só porque todos os biomas passam pela fonte de
   lava (o passo 8) e depois pelo `glow_lichen`; um bioma sem a fonte quebra isso. Um bioma novo com outra lista mexe na ordem do mesmo jeito;
3. **um filtro que não usa o sorteio não o gasta:** o `ForaDaReserva` só olha a caixa e a lista, e com a lista vazia diz sempre sim; as
   posições e o resto do sorteio ficam os de antes. Não é por ser um `PlacementFilter`: o `RarityFilter` também é um e gasta
   (`randomSource.nextFloat()`).

## O que foi medido
28/11/2026 (a B4 da rota nova; [[../arquitetura/06-o-chao-do-mundo]], "As águas secas"):
- **a prova estática, exata (o `OrdemDasFeaturesTest` da Terra):** o algoritmo do `FeatureSorter` refeito sobre os JSON dos 5 biomas, na
  ordem do preset, com a estrada das Ruínas no passo 10: o ramo, com as cópias trocadas, tem as listas do main e a mesma ordem nos 11
  passos; a lagoa nova no fim do passo 1 muda o passo 2 (o exemplo da regra 2, travado no teste);
- **a amostra no jogo:** o mundo novo `teste_rn_b4` (a semente 20261003) com o código do main (o ANTES), o do ramo (o DEPOIS) e o do ramo
  de novo (o CONTROLE), o `/dd mapa 384` em duas áreas (a 1ª e a 2ª coincidiram em 93,8%) e no vulcão. A lava parada (49.404, 47.302 e
  39.431 blocos), o magma do vulcão (10.865) e o histograma das alturas saíram iguais nos três. A amostra só exercitou os índices 0 a 2
  do passo 1 e o passo 8: os outros lugares de lago não nasceram nas áreas, e ficam com a prova estática.

## Como usar
- Antes de mexer numa lista de bioma (pôr, tirar, trocar, um bioma novo), rode o `OrdemDasFeaturesTest`: se a ordem mudou, o mundo inteiro
  muda (as fotos e as medidas do mundo do jogo). Para tirar uma feature de um bioma sem mudar os outros, troque-a por uma cópia com um
  filtro (o bioma, uma máscara) no mesmo lugar de todas as listas. Pôr no fim do passo NÃO é seguro (a regra 2).
- A prova no jogo compara o que a GERAÇÃO põe (a lava parada, as alturas), nunca o que escorre ou queima depois (a lava que escorre, o
  fogo), que muda de uma rodada para outra com o MESMO código e com o tempo que o jogador passa perto da área; e descarta a última fileira
  de chunks da área (a feature do vizinho, de fora dela). Centre cada `/dd mapa` numa mancha grande do bioma, longe da outra área, e confira
  no `contagem.json` que os lugares mexidos nasceram nela.

## Os limites
- Vale para as features dos biomas (o `features` do JSON do bioma, mais as que a Fabric acrescenta por `BiomeModifications`); as
  estruturas e os carvers têm sementes próprias.
- A semente é por (índice, passo), mas o índice depende da ordem global: nenhum passo está a salvo sem a conta.
