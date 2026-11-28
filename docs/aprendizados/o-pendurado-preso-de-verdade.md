---
title: O pendurado só existe preso de verdade: encostado no que o segura, por peças de 1 px ou mais
atualizado: 28/11/2026
forca: FORTE
tema: jogo
responde: "o painel está flutuando" · "o cabo não aparece" · "vou pendurar por um fio fino" · "tem um vão entre a peça e o teto" · "a tampa aberta boia atrás do carro" · "o tênis fica longe do poste"
---

## A regra
- O dono, 01/11/2026: "queremos evitar blocos flutuantes ao máximo". O pendurado tem o apoio firme no mundo (o teto logo acima, a
  parede ou o pilar atrás) e o modelo encostado nele, sem ar entre os dois.
- A peça que segura (o perfil, a braçadeira, o cabo) toca a face do apoio e tem 1 px ou mais em duas medidas. O fio de 0,3 px some de
  longe, e a peça parece boiar.
- Onde não há apoio firme, a peça vai para o pilar ou para o chão; nunca fica suspensa no ar.

## O que foi medido
- **05/11/2026, o conserto das respostas do dono:** o painel suspenso e a placa de pictograma (a base 1 da 2S, usados pela 2A)
  chegavam ao teto por cabos de 0,3 a 0,4 px, com 2,5 a 4 px de ar entre a peça e o teto; a placa pendurada e o monitor torto, por
  fios finos. Agora o painel e a placa encostam no teto por um perfil da largura toda, a placa pendurada fica presa por uma ponta e o
  monitor torto pende de um cabo de 1 px com a braçadeira. O `PenduradosPresosTest` lê cada modelo em voxels de 1/4 de px: 16 dos 38
  modelos estavam soltos antes, 0 agora; os 2.289 pendurados da amostra da 2S e da 2A têm o apoio firme e o modelo encostado nele.
- **22/11/2026, a B5 dos ajustes da Alpha** (o dono: "o porta-malas do carro fica literalmente levitando"): a tampa do hatch se ligava à
  dobradiça só pelo vidro, um plano de espessura 0; sem o vidro, aberta, a chapa boiava a 9 px. Agora a moldura de 2 x 1 px a prende. A
  peça que GIRA tem o apoio no EIXO dela: o `TampaPresaNaDobradicaTest` mede, por tipo, vidro e forma amassada, a parte sólida visível
  encostada no eixo e numa ilha só. A medida de antes, só na forma normal, não via o amassado que tira a peça do eixo (o teto pesado do
  hatch; a traseira leve da picape dupla, 1 px).
- **28/11/2026, a F1 da rota nova** (os presos do poste): o apoio fino fica no meio do bloco, não na divisa. O pendurado desenhado
  contra a divisa ficava com 6 px de ar no poste de metal e 5 no de madeira (o levantamento das ressalvas, §1.6). Medido no
  modelo de cada apoio:
  - o poste de metal vai de 6 a 10 px;
  - o de madeira, de 5 a 11;
  - o braço deitado e o mastro do sinal, de 6 a 10.

  Agora a peça encosta no apoio medido. O `PresosDa4RTest` confere sem folga: só a peça fina ganha meio voxel.

## Como usar
- Desenhe a partir do apoio: primeiro a peça que segura, encostada na face do teto ou da parede; depois a peça pendurada.
- O apoio fino (o poste, o braço, o mastro) fica no meio do bloco. Meça a caixa do modelo do apoio e encoste nela; nunca suponha a
  divisa.
- Rode o `PenduradosPresosTest` em todo pendurado novo, e confira no mundo o apoio (o teto firme acima, a parede atrás).
- A peça que gira (a tampa, a porta): meça no eixo da dobradiça, em todas as formas amassadas que deixam abrir, e não só na normal.

## Os limites
- O que não aparece no mundo perto das rodadas (o painel suspenso, a até 32.000 blocos) só se prova na vitrine, com o bloco no papel
  do teto.
- A peça na parede tem a sua lição: [[a-parede-do-piso-nao-e-a-de-cima]].

## De onde veio
`lab/decoracao3_2a.py` · o `PenduradosPresosTest` · o `TampaPresaNaDobradicaTest` e [[../arquitetura/09-os-carros]] · o `PresosDa4RTest` e a
`docs/design/estudos/rota-nova/lista-f1.md` · [[../arquitetura/14-a-decoracao]] · [[../arquitetura/12-os-aeroportos]] · as
respostas do dono: [[respostas-dos-75]]
