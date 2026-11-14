---
title: As receitas de sempre tiram de um sorteio só por prédio; tirar uma peça anda os cômodos de depois
atualizado: 14/11/2026
forca: ÚTIL
tema: jogo
responde: "o conserto mudou um cômodo que não devia" · "a prova do limite de um conserto por cômodo" · "por que o consultório de depois mudou?" · "o Interiores.mobiliarComodos"
---

## A regra
- As receitas de sempre tiram de um sorteio só, cômodo a cômodo, na ordem (o `Interiores.mobiliarComodos`). O conserto que tira uma peça
  de um cômodo, e os números que ela gastava, anda o sorteio dos cômodos de depois do mesmo prédio.
- Por isso, o conserto por cômodo ou usa um dado à parte do cômodo (o `dadoDoComodo`, que não gasta o sorteio do prédio), ou a prova do
  limite aceita os cômodos de depois, só no ambiente do conserto, e diz isso.

## O que foi medido
- **14/11/2026, a autoauditoria final (a volta):** o teto da maca no consultório do posto de saúde: o consultório que perde a maca andou o
  sorteio dos consultórios de depois, e 10 deles mudaram mesmo ficando com a maca. A prova aceita só esse caso, declarado. Os outros tetos
  (a mesa cirúrgica, as bancadas, a régua, o EPI) usam o dado do cômodo e não andam nada. Isolar de vez pediria um sorteio por cômodo nas
  receitas de sempre, o que mudaria todas as digitais de antes (~1 a 2 M): ficou como está.
- **14/11/2026, a última passada (a prova estreita):** a exceção da prova do limite confere três coisas: o cômodo é da receita de
  sempre, a receita de base dele mudou, e um cômodo de base anterior do mesmo ambiente está sem a peça hoje. Não basta conferir o 1º
  cômodo mudado: o consultório de 1 célula também tira números (a maca corrida tenta e não põe), e o sorteio anda sem nenhum cômodo
  visível mudado antes. A contagem é afirmada: 11 consultórios dos postos (10 com a maca, 1 sem ela antes e depois).

## Como usar
- Num conserto por cômodo, prefira o `dadoDoComodo` com uma chave nova: a regra de antes sai exata e os cômodos vizinhos não andam.
- Se o conserto tiver de mexer no sorteio do prédio, a prova do limite aceita só os cômodos de depois no mesmo ambiente e conta quantos.

## Os limites
- As frentes que refazem um cômodo com o sorteio delas (a 4S no posto) não andam as receitas de sempre.

## De onde veio
O `AutoauditoriaDecoracaoTest` e o `Interiores.mobiliarComodos` · a autoauditoria final no `docs/design/estudos/decoracao3/LEIA.md` ·
[[o-lugar-da-ficha-e-o-denominador]] · [[../arquitetura/14-a-decoracao]]
