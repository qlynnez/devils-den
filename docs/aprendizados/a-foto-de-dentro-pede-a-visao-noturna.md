---
title: A foto de dentro pede a visão noturna, e debaixo de um teto baixo o "ir" não serve
atualizado: 13/11/2026
forca: ÚTIL
tema: build
responde: "a foto saiu escura" · "a foto do hangar, do galpão ou do metrô" · "a câmera parou colada na peça, olhando de cima" · "a foto debaixo do avião"
---

## A regra
- Toda foto de dentro (o hangar, o galpão, o refeitório sem janela, o metrô) leva a visão noturna antes da primeira foto do roteiro:
  `comando effect give @s minecraft:night_vision 999999 0 true`. Sem ela, a peça some no escuro.
- Onde há um teto baixo em cima da peça (a asa do avião, a 2 blocos do chão, na altura dos olhos), o "ir" não serve: a busca do caminho
  livre bate no teto, e a câmera para colada na peça, olhando de cima. A foto vai pelo `tp` absoluto no modo espectador, a uns 8 blocos
  do ponto que a busca do jogo achou, com os olhos abaixo do teto.

## O que foi medido
- **05/11/2026, a frente 3I:** a indústria e o metrô da metrópole foram refeitos com a visão noturna (as rodadas `d3-3i_e` e `_f`).
- **10/11/2026, a frente 4A:** na rodada sem ela, o hangar, o galpão, o refeitório sem janela e o metrô saíram escuros (o reator e o
  metrô na `d3-4a_c`); refeitos com ela na `d3-4a_d` e na `_e`. O macaco erguido debaixo da asa saiu pelo `tp` na `d3-4a_f`, de leste,
  de oeste e de norte; a de sul caiu dentro do avião.
- **13/11/2026, a frente 4S (o chão visto do teto):** os 7 cômodos novos fotografados pelo meio com `cima 7 7` saíram todos como o
  chão visto do teto: a câmera esbarra no teto e olha para baixo.
  - O cômodo se fotografa de 3/4, do meio dele (`diagonal 3 1`).
  - A peça de parede no alto saiu cortada na beira de cima com `frente 3 0`; com 4 blocos de distância, ela sai inteira.
- **13/11/2026, a frente 4D (a câmera que anda no piso):** as fotos do `/dd decoracao4d` saíam pretas, coladas na parede ou dentro
  do telhado. Com a câmera no alto, a cabeça batia no teto; parando só no bloco cheio, ela entrava no telhado. Agora a câmera anda no
  piso debaixo do alvo, passa só pelos móveis da decoração e não para dentro de um deles.

## Como usar
- No roteiro gerado, ponha a visão noturna no começo, antes da primeira foto de dentro.
- Para a peça debaixo de um teto baixo, troque o "ir" pelo `tp` absoluto e tire de mais de um lado: um deles pode cair dentro da obra.

## Os limites
- A visão noturna clareia tudo por igual: a foto não mostra a luz do lugar.
- O `tp` absoluto vale para o ponto que a busca do jogo achou naquele mundo; num mundo novo, a busca roda de novo
  ([[foto-de-mudanca-so-em-mundo-novo]]).

## De onde veio
O doc 05 (as rodadas da 4A: "as fotos de dentro pedem a visão noturna") · a frente 4A no `docs/design/estudos/decoracao3/LEIA.md` ·
[[comando-do-roteiro-so-envia]] · [[../arquitetura/05-ferramentas-de-teste]]
