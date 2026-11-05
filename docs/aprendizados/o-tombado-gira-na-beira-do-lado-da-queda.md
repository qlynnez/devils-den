---
title: O móvel inclinado gira sobre a beira de baixo do lado para onde cai; o que se apoia no vizinho escorrega o pé
atualizado: 05/11/2026
forca: FORTE
tema: jogo
responde: "a quina afundou no chão" · "o tombado atravessa o vizinho" · "o colchão em pé entra na parede" · "como desenhar o dominó?"
---

## A regra
- O giro do elemento (a `rotation` do modelo: 22,5 ou 45 graus) tem a origem na beira que FICA no chão: a de baixo do lado para onde a
  peça cai. Com a origem na beira de lá, a outra quina de baixo afunda no chão (16 × sen 22,5° = 6 px) e o topo atravessa o vizinho.
- A peça que se apoia em algo (a parede, a seguinte da fila) escorrega o pé até o canto de cima tocar o plano do apoio: o deslocamento é
  a altura × sen do ângulo (26 px de montante: 9,95; 15,5 de colchão: 5,93).

## O que foi medido
- **05/11/2026, a frente 3I:** o dominó da porta-pallet girava sobre a beira de baixo do OUTRO lado (a origem em x = 0 para cair para o
  leste): a quina de baixo afundava 6 px no chão a 22,5 graus e 11 a 45, e o topo entrava 10 px na seguinte. O conserto: a origem na
  beira do lado da queda, o pé escorregado (o canto de cima em x = 16, na seguinte), 22,5 graus em cadeia (as tombadas se apertam 1,2 px,
  16 × (1 − cos 22,5°)); a de 45 saiu (não cabe em cadeia com a de 22,5). O colchão em pé girava sobre a beira de trás a 14,5: o canto
  de cima entrava 4,4 px na parede; com a beira em 10,07, o canto de cima fica em z = 16. O `Presos3ITest` confere o extremo de cada
  modelo no plano do apoio.

## Como usar
- Ao inclinar: a origem na beira que fica; calcule onde vão as quinas (x' = dx cos − dy sen, y' = dx sen + dy cos) antes de gerar.
- No teste: o extremo do modelo (os 8 cantos girados de cada elemento) no plano do apoio e no chão, sem passar deles.

## Os limites
- Vale para o giro do elemento no modelo de bloco, que só aceita 22,5 e 45 graus ([[o-giro-do-modelo-so-tem-cinco-angulos]]); o veículo
  tombado tem a sua convenção ([[a-convencao-do-sinal-mora-num-lugar-so]]).

## De onde veio
O `Presos3ITest` · o gerador da 3I (`lab/`, os ajudantes `_giro`) · [[../arquitetura/14-a-decoracao]] · a frente 3I no
`docs/design/estudos/decoracao3/LEIA.md` · a lição vizinha [[o-pendurado-preso-de-verdade]]
