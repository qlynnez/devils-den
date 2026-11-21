---
title: Com o Iris, a neblina do jogo só chega aos gbuffers; o pós-processamento que precisa do estado do jogo o lê por uma sonda num gbuffers ou pelo mapa de luz
atualizado: 21/11/2026
forca: FORTE
tema: jogo
responde: "a neblina (o céu, o escuro) do mod sumiu com o shader" · "vou fazer a neblina da Atmosfera valer debaixo do shader" · "vou ler o fogColor no composite"
---

## A regra
- O Iris 1.7.6 só passa a neblina do jogo (o `fogStart`, o `fogEnd` e o `fogColor`) aos programas `gbuffers`; os composites e o final
  recebem o `FogMode.OFF`. O efeito em pós-processamento que precisa dela grava os valores num buffer a partir de um `gbuffers` (uma
  sonda) e os lê de lá.
- A sonda no desenho do céu ignora o desenho das estrelas: o 1.20.1 as desenha com o `FogRenderer.setupNoFog` (o começo da neblina em
  `Float.MAX_VALUE`), e ler a neblina nelas apaga a da madrugada.
- A neblina posta no pós-processamento usa a profundidade sem os translúcidos (o `depthtex1`): com o `depthtex0`, cada partícula vira um
  buraco para o céu limpo atrás dela.
- O que o jogo já calcula no mapa de luz (o brilho do jogador, o `getSkyDarken`) se lê no shader pelo próprio mapa de luz, como textura:
  `customTexture.dd_lightmap = minecraft:dynamic/lightmap_1` no `shaders.properties` (o `LightmapMarker` do Iris).

## O que foi medido
20 e 21/11/2026, a G1 da Alpha ([[../arquitetura/24-os-graficos]], a seção 7.3). Lido no jar do Iris 1.7.6: o `FogUniforms.addFogUniforms`
só registra a neblina com o `FogMode.PER_VERTEX` ou o `FogMode.PER_FRAGMENT`; o `CompositeRenderer`, o `FinalPassRenderer` e o
`IrisRenderingPipeline` passam o `FogMode.OFF`. Sem a sonda, a neblina da Atmosfera sumia debaixo do Photon (a G0.12 a G0.14). Na 1ª
rodada da sonda, o desenho das estrelas apagava a neblina da madrugada, e com o `depthtex0` as partículas da tempestade furavam a neblina;
as duas se consertaram no WIP 3 (o `4c853591`). O mapa de luz dá ao shader o `getSkyDarken` e o brilho do jogador pela mesma conta do
jogo (a seção 7.4).

## Como usar
- Antes de pôr um efeito do mod (a neblina, o céu fechado, o escuro) debaixo do shader, pergunte de onde o shader lê o estado: o
  `gbuffers` recebe a neblina; o composite e o final, não.
- O estado que o jogo já põe no mapa de luz se lê por ele; o resto, por uma sonda num `gbuffers` que grava num buffer livre (a G1 usa o
  `colortex15`, o do Distant Horizons, que está fora do pack).
- Confira a sonda nos desenhos que zeram a neblina (as estrelas) e a mistura nos translúcidos (as partículas, a água).

## Os limites
- Lido e medido no Iris 1.7.6 do 1.20.1, com o Photon `b7a37418` como base. Outro Iris pode passar a neblina aos composites.
- O buffer da sonda é o do Distant Horizons: com ele no pack, a sonda e a neblina se desligam (a Q45).
- O mapa de luz tem 8 bits: a conta erra mais no escuro da noite.

## De onde veio
[[../arquitetura/24-os-graficos]] (a seção 7.3) · `pack/shaderpacks/DevilsDenShaders/shaders/program/c14_color_grading.fsh` ·
`pack/shaderpacks/DevilsDenShaders/shaders/shaders.properties` · o WIP 3 da G1 (`4c853591`) · [[pedido-alpha-jogavel]]
