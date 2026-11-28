---
title: O dropsLike pede o bloco já registrado; registre cada bloco na hora em que ele nasce
atualizado: 27/11/2026
forca: ÚTIL
tema: jogo
responde: "a variante de parede solta como a do chão" · "o bloco quebrado não solta nada" · "a tabela de loot existe e não é usada" · "vamos guardar os blocos num holder e registrar depois"
---

## A regra
- O `getLootTable()` de um bloco GUARDA o nome da tabela na 1ª chamada (o `BlockBehaviour.getLootTable` do 1.20.1, lido com o
  `python lab/fonte_mc.py BlockBehaviour`): o nome sai do id do registro, e antes do registro o id é o do ar. Chamado cedo, o bloco fica
  com a `minecraft:blocks/air` para sempre, e quebrado não solta nada, mesmo com a tabela certa no `data/`.
- O `Properties.dropsLike(bloco)` chama o `getLootTable()` do bloco dado na hora: a variante (a de parede, a da placa, a do estandarte)
  criada antes de o bloco do chão estar registrado envenena os dois.
- Por isso, **registre cada bloco na hora em que ele nasce** (o molde do `Blocks` do jogo: `bloco("nome", new ...)` campo a campo), e não
  num holder de campos estáticos com um `registrar()` que registra depois.
- Confira no teste: o `getLootTable()` de cada bloco é o `id.withPrefix("blocks/")` esperado (a de parede, o do chão).

## O que foi medido
- **A J4 dos ajustes da Alpha (27/11/2026):** os blocos das luzes que apagam (`BlocosDasLuzes`) nasciam em campos estáticos e se
  registravam depois, e a de parede usava o `dropsLike` da do chão. No cliente, o GameTest do graveto falhou: "a queimada não deu o
  graveto: 0" (a tabela `devilsden_criaturas:blocks/tocha_queimada` existia). Consertado registrando cada bloco no campo dele; o GameTest
  `osBlocosNovosNaoTemItem` confere a tabela de cada um ([[../arquitetura/21-as-criaturas]], 4.15; a `lista-j4.md`).
