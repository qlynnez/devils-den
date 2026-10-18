---
title: O vidro no EEVEE é transparência com reflexo, não transmissão
atualizado: 17/10/2026
forca: ÚTIL
tema: video
responde: "o vidro saiu leitoso (branco)" · "não se vê nada pela janela" · "vamos fazer refração no vidro"
---

## A regra
No EEVEE, o vidro por **transmissão** (o Transmission do Principled, com a refração por raios ligada) sai **leitoso**: a refração
por tela não acha o que está atrás da vidraça e devolve só o céu. O vidro de jogo atual se faz por **transparência**: a parte
limpa da textura quase transparente (alfa ~0,14), lisa (aspereza ~0,04), com o reflexo; o caixilho e a sujeira da textura do
jogo continuam opacos; o furo do vidro quebrado continua furo (`lab/video/blender_mundo.py`, material_de_atlas: o alfa do props
marca o texel de vidro).

## O que foi medido
17/10/2026, a janela da introdução do Reel 01 (os painéis de vidro do jogo, glass_pane):
- por transmissão: os seis vidros brancos e foscos, o campo de trigo lá fora invisível;
- por transparência (alfa 0,14, aspereza 0,04): o trigal, a cerca, os morros e o cogumelo aparecem, com o reflexo e o caixilho
  azulado da textura do jogo.

## De onde veio
[[../video/reel-01-devils-den]] · [[a-neblina-do-blender-vai-numa-caixa]]
