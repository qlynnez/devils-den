---
title: A densidade se confere no cômodo de verdade, não na cópia do Arranjo que a receita usou
atualizado: 12/11/2026
forca: ÚTIL
tema: jogo
responde: "o pós-passe pode pôr mais um móvel?" · "o cômodo saiu denso demais" · "o InterioresTest.conferir acusou a densidade" · "os testes da frente passam, a rodada do módulo não"
---

## A regra
- O pós-passe que acrescenta móveis num cômodo já mobiliado confere a densidade no cômodo DE VERDADE: as células e os fechados que o
  mundo vai ter, pela mesma regra do mundo (o `InterioresTest.conferir`: os fechados do cômodo no máximo o alvo + 1).
- A cópia do Arranjo que a receita usou não serve para isso: ela não sabe o que as receitas e as frentes de depois puseram no cômodo.

## O que foi medido
- **10/11/2026, a frente 4A:** o pós-passe conferia a densidade na cópia do Arranjo. A rodada do módulo inteiro (a regra do mundo de
  todas as frentes rodando na conta da 4A) achou o console de radar deixando a cabine da torre densa demais, e as caixas despachadas, a
  restituição. O conserto: o `Interiores4A.cabe` conta os fechados no cômodo de verdade, no `Aeroporto4A.por` com a sala, no
  `porNaReceita` dos pedaços e no `soltoComVariante`.

## Como usar
- Antes de pôr o móvel novo, pergunte ao cômodo de verdade quantos fechados ele já tem.
- Rode a regra do mundo (o `InterioresTest.conferir`) na amostra da frente, e não só os testes da frente: o `Frente4ATest` a chama nos
  1.540 prédios da amostra.

## Os limites
- O alvo de cada ambiente segue o `Arranjo.densidade`; a regra muda onde se conta, não o alvo.

## De onde veio
O `Interiores4A.cabe` e o `Frente4ATest.aContaPassaPelaRegraDoMundo` · a frente 4A no `docs/design/estudos/decoracao3/LEIA.md` ·
[[../arquitetura/14-a-decoracao]]
