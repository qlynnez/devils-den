---
title: A medida do render em resolução cheia se faz com um Blender por quadro, e com a máquina só para isso
atualizado: 24/10/2026
forca: FORTE
tema: video
responde: "vamos medir o tempo de um quadro de cada plano" · "o quadro de medida saiu preto" · "os tempos saíram altos demais"
---

## A regra
Para prometer a hora de um render, cada quadro de medida (1080 x 1920, as amostras finais) roda num **Blender novo** (um processo
por quadro), e **nada mais renderiza na máquina ao mesmo tempo**. Na mesma sessão do Blender, depois do primeiro quadro a 100%, os
seguintes saíram pretos em ~1 s, e o tempo deles não vale nada. E dois Blenders renderizando juntos dividem o processador: os
tempos saem inflados, até 2,5 vezes.

## O que foi medido
23/10/2026, o Trailer 3: o lote da fuga mediu o plano 26 (550,8 s) e os seguintes saíram pretos na mesma sessão; o lote da qualidade
mediu os planos 6, 7, 11 e 19 com o outro agente renderizando junto (78, 103, 250 e 325 s). Medidos de novo em 24/10/2026, um Blender
por quadro e a máquina livre: 34, 23, 110 e 133 s; o 26, 315 s. A conta do render do trailer inteiro fechou em 73,5 h.

## Como fazer
A fila do Trailer 3 já mede assim: `python lab/video/fila_render_t3.py medir` (um Blender por quadro) e `previa` (a conta pelos
tempos medidos). Dois agentes podem trabalhar juntos na montagem, mas a medida é de um só, com a máquina parada.

## De onde veio
[[../video/trailer-03-fora-das-cidades]] · [[estimar-custo-antes]]
