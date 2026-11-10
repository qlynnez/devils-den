---
title: O decalque só vale colado numa chapa que aparece junto com ele
atualizado: 06/11/2026
forca: FORTE
tema: jogo
responde: "a traseira ficou invisível" · "vejo através do carro" · "os furos estão boiando" · "vou pôr o furo na porta"
---

## A regra
- O decalque (um plano em parte transparente: os furos, a fuligem, o rasgo, o adesivo) fica a 0,3 a 0,7 px de uma chapa opaca que
  está SEMPRE junto dele. Pela parte transparente se vê o que está atrás; se atrás não há chapa, se vê através da peça.
- Na peça que pode faltar (a porta arrancada, a `falta_N`, o acessório desligado), o decalque vai com a peça, nunca no ar do lugar
  dela.
- O furo de bala é uma marca opaca (o furo escuro, a borda clara), nunca um pixel transparente.

## O que foi medido
- **05/11/2026, o conserto das respostas do dono (o carro-forte arrombado):** o dono viu, nas fotos da 3C, a traseira aberta
  "invisível", "permitindo ver o interior". O baú já tinha as faces de dentro; o defeito eram os furos e a fuligem de trás
  (`furos_tras`, `queimado_tras`), desenhados em planos no lugar da porta, que o arrombado nunca tem. A conta do teste (o ponto do
  decalque sem chapa atrás): `furos_tras` com 3.128 de 3.128 pontos soltos e `queimado_tras` com 4.408 de 5.600; depois do conserto,
  0. Os furos de trás foram para a porta arrancada, a fuligem ficou só nas chapas da boca, e o rasgo da lateral virou um decalque
  opaco. A mesma conta nos outros veículos não achou nenhum.
- **06/11/2026, a frente 4C (a faixa da picape):** a faixa da picape de comando corria a lateral inteira, também por cima dos arcos
  das rodas (a lataria cortada até y 11): ficava no ar, no plano do pneu. A faixa agora pula os arcos.

## Como usar
- Antes de pôr um decalque, pergunte se a chapa atrás dele pode sumir (a porta, a tampa, o acessório). Se pode, o decalque vai com ela.
- Rode o `Frente3CTest.nenhumDecalqueNoArNoCarroForte` (a conta serve para qualquer veículo novo).

## Os limites
- A conta olha a pose do arquivo, não o capotado nem o amassado.
- Os planos que são a própria chapa (as paredes do vagão, os vidros, as asas) não são decalques: a busca larga os acusa, e não são
  defeitos.

## De onde veio
`lab/veiculos/carro_forte.py` · `lab/gera_carros.py` · o `Frente3CTest` · [[../arquitetura/09-os-carros]] ·
[[duas-faces-no-mesmo-plano-piscam]] · as respostas do dono: [[respostas-dos-75]]
