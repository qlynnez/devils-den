---
title: Quem corta um cômodo em pedaços tira da beira nova os móveis das receitas de sempre
atualizado: 12/11/2026
forca: ÚTIL
tema: jogo
responde: "vou cortar uma sala em pedaços" · "uma sala nova dentro de um cômodo que já existe" · "o móvel ficou na entrada da sala nova" · "o Comodos.pedaco"
---

## A regra
- Ao cortar um cômodo em pedaços (o `Comodos.pedaco`), os móveis que as receitas de sempre puseram na BEIRA NOVA, a linha entre o pedaço
  e a ala que sobra, saem com o pedaço. Senão eles ficam na entrada da sala nova, no caminho.
- As receitas de sempre leem a lista sem o corte (`Interiores.semCorte`) e não andam; só a beira nova é limpa, e o pedaço é refeito pela
  receita dele.

## O que foi medido
- **10/11/2026, a frente 4A:** a imigração, o free shop e a revistaria foram cortados das alas de cima do terminal (o
  `Aeroporto4A.cortar`; a ala fica no lugar, menor, `Comodo.antesDoCorte`). A rodada do módulo inteiro achou o assento e o lixo da espera
  na entrada da imigração. O conserto: o `Interiores4A.semNaBeiraDoCorte`.

## Como usar
- Ao criar um corte, tire com o pedaço o que as receitas de sempre põem nas células da beira nova e confira pela regra do mundo (as
  entradas e o caminho do `InterioresTest.conferir`).

## Os limites
- Vale para o corte de um cômodo que já tem receita; o pedaço num vão vazio não tem beira com móvel.

## De onde veio
O `Aeroporto4A.cortar` e o `Interiores4A.semNaBeiraDoCorte` · a frente 4A no `docs/design/estudos/decoracao3/LEIA.md` ·
[[../arquitetura/14-a-decoracao]] · [[../arquitetura/12-os-aeroportos]]
