---
title: O relativePos do GameTest do 1.20.1 não desfaz o absolutePos; o lugar absoluto vira relativo pela origem
atualizado: 28/11/2026
forca: ÚTIL
tema: build
responde: "a criatura do GameTest nasceu longe do lugar" · "passa no cliente e falha no servidor de teste" · "converti o lugar absoluto com o relativePos"
---

## A regra
- No 1.20.1, o `GameTestHelper.relativePos` NÃO é o inverso do `absolutePos`: ele gira pela rotação do teste mais 180° (lido com o
  `python lab/fonte_mc.py GameTestHelper`). Com a rotação NONE (a de todos os nossos testes), o `absolutePos(relativePos(p))` devolve o
  ESPELHO de `p` pela origem do teste, não `p`.
- Para pôr algo (a criatura, o jogador) num lugar calculado em coordenadas absolutas, com um ajudante que pede o lugar relativo, use a
  diferença da origem: `p.subtract(a.absolutePos(BlockPos.ZERO))`, e confira a volta (`a.absolutePos(rel).equals(p)`) com um
  `assertTrue` de montagem, para o teste girado falhar dizendo isso, e não no meio da cena.
- Nunca use o `relativePos` para ir e voltar.

## O que foi medido
- **O trem da junção 34 (28/11/2026), a J4:** os GameTests do recuo no raio da fogueira (`GameTestsTochas.recuaNoRaio`) punham a criatura
  com `GameTestsV0.criatura(a, a.relativePos(pes), semente)`. No servidor de teste, ela nasceu a 32 blocos ATRÁS do jogador (o espelho dos
  pés pela origem), a 62 da fogueira: nunca no raio, nunca à vista, e o teste falhou pelo controle ("ela nunca esteve no raio da
  fogueira"). A depuração imprimiu os pés (343, -59, 1) e a criatura em (281,5, -59, -0,5), com a origem em (312, _, 0). Consertado pela
  diferença da origem (`docs/design/estudos/alpha-jogavel/ajustes-22-11/lista-j4.md`, o andamento).
