---
title: No Blender 5.2, a neblina vai numa caixa de volume, nunca no "mundo"
atualizado: 17/10/2026
forca: FORTE
tema: video
responde: "o render saiu preto" · "vamos pôr neblina (poeira, fumaça) na cena" · "o céu sumiu" · "os raios de sol na poeira"
---

## A regra
No Blender 5.2, o volume posto no shader do **mundo** (a saída Volume do World Output) é tratado como **infinito**: ele
engole o céu e a luz do sol, e a imagem sai preta. A neblina, a poeira e o ar sujo das cenas vão numa **caixa de volume** (um
cubo com o Principled Volume) do tamanho da cena. Para o ar mais sujo rente ao chão, a densidade cai com a altura
(densidade · e^(-(z - base) / queda)): `lab/video/blender_cena.py`, poeira_em_caixa(..., queda=N).

## O que foi medido
17/10/2026, o primeiro teste de render do Reel 01 (uma cidade de blocos de teste, 1080 x 1920):
- com o Principled Volume ligado no World Output: o **EEVEE e o Cycles deram imagem preta** (a média dos pixels 0,0003); só o
  Workbench, que ignora o volume, mostrou a cena;
- com a mesma densidade numa caixa de 420 x 420 x 110 m: a cena apareceu, com a perspectiva do ar, em 5,6 s por quadro.

## Como usar
- O tamanho da caixa: a área importada, um pouco maior; a câmera fica DENTRO dela.
- O EEVEE só desenha volume até o volumetric_end da cena: a caixa e as coisas de volume precisam caber nele.
- A medida do chão por raio (blender_cena.chao) mira só a malha do mundo: o raio na cena inteira bate na tampa da caixa.

## De onde veio
O Reel 01 ([[../video/reel-01-devils-den]]) · as lições irmãs [[o-volume-longe-se-faz-em-miniatura]] e
[[o-blender-por-codigo-confia-no-tipo]]
