---
title: No Blender por código, ache o nó pelo tipo e reavalie a cena antes de medir
atualizado: 17/10/2026
forca: ÚTIL
tema: video
responde: "a câmera foi parar debaixo do chão" · "o nó Principled BSDF não existe" · "action.fcurves deu erro" · "o raio não acha o objeto"
---

## A regra
Três armadilhas do Blender 5.2 do dono, por código (o MCP ou o blender -b):
1. **O objeto recém-criado não tem posição** até a cena ser reavaliada: a matrix_world fica zerada. Antes de medir (raio, caixa
   em volta), chame bpy.context.view_layer.update().
2. **O Blender está em português**: o nó novo nasce com o nome traduzido (o "Principled BSDF" não se acha pelo nome). Ache o nó
   pelo tipo (bl_idname) ou crie os nós e guarde a referência.
3. **A animação do 5.x mudou**: a Action não tem mais fcurves direto. Para trocar uma chave, grave de novo no mesmo quadro (o
   keyframe_insert substitui).

## O que foi medido
17/10/2026, o Reel 01:
- a câmera em primeira pessoa da rodovia foi parar em y ≈ 0, debaixo do terreno: a medida do chão rodou logo depois de criar os
  ladrilhos, e o raio não achou nenhum (a caixa deles ainda estava na origem); com o view_layer.update() o chão deu 61 a 63, o certo;
- nodes.get("Principled BSDF") devolveu None num material novo que tinha o nó;
- m.node_tree.animation_data.action.fcurves: "'Action' object has no attribute 'fcurves'".

## De onde veio
`lab/video/blender_cena.py` (chao) · `lab/video/blender_mundo.py` · [[../video/reel-01-devils-den]]
