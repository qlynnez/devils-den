# -*- coding: utf-8 -*-
"""O teste rápido de um plano (17/10/2026): roda no Blender em segundo plano e renderiza UM quadro em resolução baixa, sem mexer
no .blend nem na janela do Blender aberta.

    blender -b ARQ.blend -S CENA --python lab/video/teste_rapido.py -- QUADRO SAIDA.png [POR_CENTO] [AMOSTRAS]
"""
import sys

import bpy

args = sys.argv[sys.argv.index("--") + 1:]
quadro, saida = int(args[0]), args[1]
por_cento = int(args[2]) if len(args) > 2 else 25
amostras = int(args[3]) if len(args) > 3 else 12
sc = bpy.context.scene
sc.render.resolution_percentage = por_cento
sc.eevee.taa_render_samples = amostras
sc.render.use_overwrite = True
sc.render.use_placeholder = False
sc.frame_set(quadro)
# a câmera do marcador do quadro (o render de um quadro só não troca sozinho)
marc = [m for m in sc.timeline_markers if m.frame <= quadro and m.camera]
if marc:
    sc.camera = max(marc, key=lambda m: m.frame).camera
sc.render.filepath = saida
bpy.ops.render.render(write_still=True)
print("TESTE OK", saida)
