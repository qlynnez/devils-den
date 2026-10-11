---
title: A feature do chunk vizinho escreve depois da obra, no chão de antes dela
atualizado: 11/10/2026
forca: FORTE
tema: jogo
responde: "tem cascalho (pedra, lama) voando em cima da rua" · "bloco solto dentro do prédio" · "o mundo muda com a ordem dos chunks" · "a obra do último passo limpou, e voltou sujeira"
---

## A regra
- Cada chunk põe as features dele na ordem dos passos (a cratera do terreno antes da estrada), mas
  a feature que **passa para o chunk vizinho** (a Cratera, até 13 blocos da origem; o
  EspinhoDeRocha, até 14) escreve nele quando o **vizinho for decorado**, e ele pode já estar
  pronto, com a obra do último passo (a cidade aplainada, o chão da queda, os prédios) feita.
- E escreve pelo **heightmap da geração** do chunk pronto (`WORLD_SURFACE_WG`): no 1.20.1 o passo
  das features só atualiza os heightmaps de depois delas (`ChunkStatus.FEATURES`, os
  `POST_FEATURES`), e o WG fica **congelado no chão de antes da obra**. Onde a obra cortou o
  morro, o escombro da borda da cratera fica voando 1 a 6 blocos acima da rua; onde ela aterrou,
  a tigela cava um vão escondido debaixo dela.
- O resultado depende da ordem dos chunks. A obra não pode limpar depois (ela já rodou).
- A saída é a feature **não nascer** onde a obra vai ficar: uma **reserva pela conta** (a planta,
  nada do mundo) que a feature consulta com o alcance inteiro antes do primeiro bloco, e a que
  encosta não nasce inteira (nunca meia cratera). No Devils Den: o `TerrenoReservado` da Terra,
  preenchido pelas Ruínas com o chão aplainado das metrópoles.

## O que foi medido
11/10/2026, a primeira rodada no jogo da queda de avião dentro da metrópole (mundo teste_m4a2h, a
semente 20261003), lida no mundo salvo com um leitor de Anvil em Python:
- na cidade A, na faixa de 90 × 280 em volta da queda, **177 blocos de terreno voando** a até 8
  acima do chão (a lama seca, o cascalho, a rocha destruída e o pedregulho do escombro da
  Cratera; o tufo e a pedra do espinho), em anéis na mesma altura (o chão de antes);
- os **13 pendurados e o solto** que o `/dd metropole queda contar` achou no sobrado rasgado e no
  prédio golpeado vizinho eram esse escombro: o cascalho, a rocha destruída e o pedregulho a 59,
  com o piso de tábuas a 56 (nenhum era do corte do Arquiteto);
- o núcleo da queda 1 a 3 acima da conta perto do toque, pelo mesmo escombro.
- O código do jogo confirmado com `python lab/fonte_mc.py ChunkStatus` e `ProtoChunk`.

## Como usar
- Toda obra do último passo que muda o chão (a cidade, a estrada, o aeroporto, a pista de terra):
  pergunte quais features do terreno passam para o vizinho e reserve o terreno delas.
- A feature nova do terreno que escreve além do próprio chunk: consulte a reserva com o alcance
  inteiro antes de qualquer bloco, e saia sem nada.
- Para conferir: o mesmo chunk gerado nas duas ordens dá o mesmo mundo; no mundo salvo, nenhum
  bloco do terreno com ar embaixo acima do chão da obra.

## Os limites
- Hoje só a metrópole está reservada; as vilas, as rodovias, os aeroportos e as pistas de terra
  ainda podem receber o escombro do vizinho (a medir no mundo salvo antes de reservar).
- A árvore morta só escreve em ar e planta e põe o galho a até 3 blocos: o galho em cima da obra
  pronta fica preso no tronco (não voa), mas muda a coluna ([[quem-corta-o-terreno-derruba-a-arvore]]).
- O lago de lava do jogo (`lake_lava_underground`) também passa para o vizinho; nasce a 5 ou mais
  abaixo do chão de antes, e nenhum aberto foi achado nas rodadas.

## De onde veio
`mods/terra/.../TerrenoReservado.java`, `Cratera.java`, `EspinhoDeRocha.java` · `mods/ruinas/.../DevilsDenRuinas.java` e
`Rodovias.chaoDeMetropoleEncosta` · o teste `TerrenoReservadoTest` · [[../arquitetura/06-o-chao-do-mundo]] ·
[[../arquitetura/08-cidades-e-estradas]]
