---
title: A troca no lugar de um veículo de hoje confere só o que é novo: a reserva que o de hoje já ocupa não barra a troca
atualizado: 30/10/2026
forca: FORTE
tema: jogo
responde: "a troca deu zero" · "o camburão não aparece no bloqueio" · "nenhuma reserva pode ser tocada" · "o veículo novo entra no lugar do de hoje" · "por que a troca nunca acontece?"
---

## A regra
Quando um veículo novo entra NO LUGAR de um de hoje (o camburão no lugar da viatura), a checagem de espaço confere só o que o
novo acrescenta: as células e as reservas que o de hoje não pegava. O que o de hoje já ocupa (a reserva do próprio bloqueio, a vaga
dele) não pode barrar a troca. Se barrar, a troca nunca acontece, e nenhum teste de "não encosta" percebe: zero trocas não encostam
em nada.

## O que foi medido
- **30/10/2026, a frente 2C (o camburão no bloqueio):** a 1ª medida deu 0 trocas nas 817 viaturas dos bloqueios. A viatura de hoje
  fica dentro da reserva do próprio bloqueio, e a regra "nenhuma reserva" recusava toda troca; os testes passavam. O conserto: só
  contam as reservas que a viatura de hoje não pega. Depois: 190 de 817 (23%).

## Como usar
- Ao escrever a troca no lugar, tire da checagem o que o veículo de hoje já ocupa e confira só o acréscimo.
- Meça a troca no mundo de amostra: zero é defeito ([[um-zero-na-medida-e-defeito]]).

## Os limites
- O acréscimo continua conferido: o camburão, de pegada maior, troca só 6 das 38 viaturas na frente de delegacia (16%), porque na
  metade delas a pegada maior não cabe.

## De onde veio
[[../arquitetura/09-os-carros]] ("A decoração parte 3, a frente 2C") · o `Frente2CTest` · a frente 2C no
`docs/design/estudos/decoracao3/LEIA.md`
