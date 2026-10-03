---
title: ChunkAccess.getHeight já é o bloco do topo; Level.getHeight é o ar acima
atualizado: 03/10/2026
forca: ÚTIL
tema: jogo
responde: "como pego o bloco do chão?" · "por que o mapa mostra terra em vez de grama?" · "o jogador nasce dentro do chão"
---

## A regra
Os dois métodos de altura do Minecraft 1.20.1 têm o mesmo nome e respostas diferentes:
- **ChunkAccess.getHeight** (no chunk) devolve o **bloco do topo**;
- **Level.getHeight** (no mundo) devolve o **primeiro ar acima** dele, ou seja, o topo + 1.

Antes de somar ou subtrair 1, confira qual dos dois está na mão.

## O que foi medido
03/10/2026, primeira rodada do mapa do `devilsden_dev` num mundo comum:
- o código fazia `getHeight(...) - 1` no chunk, achando que vinha o ar;
- resultado: **"ar" apareceu como bloco do topo em 1.144 colunas**, o que é impossível, e as
  planícies saíram como "terra" (o bloco debaixo da grama);
- o código do jogo confirma: ChunkAccess.java devolve getFirstAvailable(...) - 1, e Level.java
  soma + 1 em cima disso (conferido com `python lab/fonte_mc.py ChunkAccess`);
- depois da correção: zero colunas com ar, e a grama passou de 0 para 24.580 colunas.

## Como usar
- **Bloco do chão:** ChunkAccess.getHeight. **Onde pôr algo em pé:** o mesmo valor + 1.
- **Número de ferramenta que parece impossível** ("ar no topo"): é bug na ferramenta. Pare e
  investigue antes de usar o resto da medida.

## Os limites
- Vale para WORLD_SURFACE. Os outros tipos de heightmap seguem a mesma regra dos métodos, mas
  contam blocos diferentes (folhas, fluidos).

## De onde veio
`mods/dev` (TarefaMapa e ComandosDev) · [[../arquitetura/05-ferramentas-de-teste]]
