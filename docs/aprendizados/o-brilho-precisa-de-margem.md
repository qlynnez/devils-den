---
title: O brilho (a sombra, o desfoque) em 2D precisa de margem antes de desfocar
atualizado: 18/10/2026
forca: ÚTIL
tema: video
responde: "apareceu um quadrado em volta do brilho" · "a luz está cortada" · "vamos pôr um brilho (sombra, halo) atrás do título (do símbolo)"
---

## A regra
O brilho em 2D (o halo, a sombra projetada, o desfoque de uma camada) se faz numa tela **maior** que o desenho: some 3 a 4 vezes o
raio do desfoque de cada lado **antes** de desfocar, e cole o resultado com o mesmo centro. Na tela do tamanho do desenho, a luz
que devia se espalhar bate na borda e para seca: aparece um quadrado de luz fraca em volta do desenho. O desfoque vai em ponto
flutuante, não em 8 bits, para o fim da luz não virar degraus (`lab/video/pos.py`, o `_brilho`, com o `gaussian_filter`).

## O que foi medido
18/10/2026, o encerramento do Reel 01: o símbolo radioativo numa tela de 620 px, com o círculo a 12 px da borda, e o brilho amarelo
desfocado em 28 px na mesma tela. A luz, que devia se espalhar uns 80 px, parava na borda: o dono viu o quadrado no celular
("parece edição malfeita"). Na prancha normal dos quadros ele quase não aparecia; com o contraste puxado 3 vezes, o quadrado ficou
nítido. Com a tela crescida 4 raios de cada lado (114 px), o brilho cai até zero em volta do círculo, redondo, em todos os quadros,
inclusive nos da entrada, com o símbolo maior.

## Como conferir
Os quadros-chave com o contraste puxado (3 vezes, depois de tirar o preto): a mancha fraca que a prancha normal esconde aparece. O
celular do dono mostra o que a prancha não mostra.

## De onde veio
[[../video/reel-01-devils-den]] · [[../video/01-como-fazemos-um-video]] · [[o-vidro-do-eevee-e-transparencia]]
