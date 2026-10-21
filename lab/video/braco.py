# -*- coding: utf-8 -*-
"""O BRAÇO DO SOLDADO em primeira pessoa (21/10/2026, o Trailer 2; a decisão do dono de 20/10/2026: um braço em blocos do próprio
jogo, com a roupa militar, como se o personagem fosse um soldado; arte nossa, nada da pele da Mojang).

Roda DENTRO do Blender, junto do lab/video/blender_cena.py:

    import braco as BR
    arm = BR.criar(cam)                                   # o braço preso à câmera, na pose de descanso
    BR.animar(arm, [(f0, "fora"), (f0 + 10, "alcancar"), (f0 + 24, "puxar"), (f0 + 40, "soltar")])

As medidas são as do braço do jogo: 4 x 12 x 4 pixels (0,25 x 0,75 x 0,25 de bloco), visto como o jogo põe o braço direito em
primeira pessoa (embaixo, à direita, apontado para a frente e um pouco para dentro). A textura é desenhada aqui, por código, em pixel
do jogo (16 por bloco): a manga da farda camuflada (o padrão de mata em quatro tons, sorteado com semente fixa), o punho da manga e a
luva de couro escuro na mão, com a costura e o nó dos dedos. Cada pose é um lugar e um giro no espaço da câmera (x à direita, y para
cima, -z para a frente); as poses viram quadros-chave com a curva suave, e o golpe é rápido na ida e lento na volta.
"""
import math

import bpy
import numpy as np

# as cores (sRGB, 0 a 255)
MATA = [(74, 84, 52), (52, 61, 37), (92, 74, 51), (28, 28, 22)]      # o oliva, o verde escuro, o marrom e o preto da camuflagem
PUNHO = (44, 52, 32)
LUVA = (30, 26, 22)
LUVA_CLARA = (52, 45, 38)
COSTURA = (70, 62, 50)

PX = 1.0 / 16.0                    # um pixel do jogo, em metros (1 bloco = 1 m)
ESCALA = 0.5                      # o braço visto da câmera do vídeo (a lente mais aberta que a do jogo o deixava enorme)
LARG, ALTO = 4, 12                 # o braço: 4 x 12 x 4 pixels

# as poses no espaço da câmera: (x, y, z) do ombro (a ponta de cima do braço) e o giro (graus, XYZ) do braço, que nasce apontado para
# -z (a frente da câmera), com a mão na ponta
POSES = {
    # ⛑ 21/10/2026 (o acerto do dono: "o braço aparece pouco"): no quadro em pé de 72 graus, a 0,3 m da lente só cabem ±0,12 m de
    # lado e ±0,22 m de altura; as poses de interação puxam o ombro para dentro do quadro e apontam a mão para o meio de baixo
    "fora": ((0.30, -0.60, -0.25), (8.0, 4.0, -6.0)),          # abaixo do quadro, à direita (antes de entrar)
    "descanso": ((0.20, -0.36, -0.30), (16.0, 10.0, -6.0)),     # a do jogo parado: o punho e a mão no canto de baixo
    "alcancar": ((0.14, -0.26, -0.30), (26.0, 14.0, -4.0)),     # esticado para a frente, a mão no meio de baixo do quadro
    "segurar": ((0.13, -0.25, -0.33), (28.0, 15.0, -4.0)),      # a mão fechada no puxador
    "puxar": ((0.22, -0.28, -0.20), (20.0, 26.0, -10.0)),       # trazendo para trás e para a direita
    "levantar": ((0.12, -0.18, -0.30), (48.0, 12.0, -6.0)),     # a mão subindo (a tampa da caçamba)
    "soltar": ((0.26, -0.62, -0.24), (2.0, 0.0, -8.0)),         # largou: o braço cai para fora do quadro
    "recuo": ((0.40, -0.40, -0.12), (14.0, 4.0, -12.0)),        # o braço para trás, antes do golpe
    "golpe": ((0.12, -0.26, -0.56), (18.0, 6.0, -2.0)),         # o soco: a mão vai fundo no meio do quadro
}


def textura(semente=7):
    """A pele do braço, 16 x 16 pixels: as 4 faces do lado (4 x 12 cada) lado a lado na faixa de cima; a ponta de cima (o ombro, 4 x 4)
    e a de baixo (a mão, 4 x 4) na faixa de baixo. Devolve a imagem RGBA (linhas de cima para baixo) e a UV de cada face."""
    rng = np.random.default_rng(semente)
    im = np.zeros((16, 16, 3), np.uint8)
    # a camuflagem: manchas sorteadas, mais grossas que um pixel (o padrão de mata)
    base = rng.integers(0, 2, size=(16, 16))
    for _ in range(14):
        cx, cy, r = rng.integers(0, 16), rng.integers(0, 12), rng.integers(1, 3)
        cor = rng.integers(0, 4)
        yy, xx = np.ogrid[:16, :16]
        mancha = ((xx - cx) ** 2 + (yy - cy) ** 2 * 0.6) <= r * r
        base[mancha] = cor
    for i in range(4):
        im[base == i] = MATA[i]
    # o punho da manga (a linha 8) e a luva (as linhas 9 a 11 dos lados: a mão)
    im[8, :] = PUNHO
    im[9:12, :] = LUVA
    im[9, ::2] = COSTURA                   # a costura do punho da luva
    im[11, 1::4] = LUVA_CLARA              # o nó dos dedos
    # a faixa de baixo: o ombro (camuflado) e a palma da luva
    im[12:16, 0:4] = im[0:4, 0:4]
    im[12:16, 4:8] = LUVA
    im[13, 5:7] = LUVA_CLARA
    rgba = np.concatenate([im, np.full((16, 16, 1), 255, np.uint8)], -1)
    uv = {"lados": [(4 * k, 0, 4 * k + 4, 12) for k in range(4)], "ombro": (0, 12, 4, 16), "mao": (4, 12, 8, 16)}
    return rgba, uv


def _imagem(nome, rgba):
    h, w = rgba.shape[:2]
    im = bpy.data.images.get(nome) or bpy.data.images.new(nome, w, h, alpha=True)
    if im.size[0] != w or im.size[1] != h:
        im.scale(w, h)
    # a imagem de 8 bits guarda o sRGB: os valores entram como estão (0 a 1), de baixo para cima
    im.pixels.foreach_set((rgba[::-1].astype(np.float32) / 255.0).reshape(-1))
    im.pack()
    return im


def _material(nome, im):
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out = nt.nodes.new("ShaderNodeOutputMaterial")
    bsdf = nt.nodes.new("ShaderNodeBsdfPrincipled")
    tex = nt.nodes.new("ShaderNodeTexImage")
    tex.image = im
    tex.interpolation = "Closest"          # o pixel nítido do jogo
    nt.links.new(tex.outputs["Color"], bsdf.inputs["Base Color"])
    bsdf.inputs["Roughness"].default_value = 0.85
    nt.links.new(bsdf.outputs[0], out.inputs["Surface"])
    return m


def criar(cam, nome="DD_braco", semente=7):
    """O braço (uma caixa de 4 x 12 x 4 pixels com a UV de cada face), filho da câmera, na pose de descanso."""
    rgba, uvs = textura(semente)
    im = _imagem(nome + "_pele", rgba)
    w, h = LARG * PX, ALTO * PX
    # a caixa nasce com o ombro na origem e a mão em -z (o comprimento ao longo de -z)
    x0, x1, y0, y1 = -w / 2, w / 2, -w / 2, w / 2
    z0, z1 = -h, 0.0
    v = [(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1),      # 0-3: o ombro (z = 0)
         (x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)]      # 4-7: a mão (z = -h)
    # os lados: cada um com a faixa de 4 x 12 dele (a linha 0 da textura no ombro, a 11 na mão)
    faces = [(3, 2, 6, 7), (0, 3, 7, 4), (1, 0, 4, 5), (2, 1, 5, 6), (0, 1, 2, 3), (7, 6, 5, 4)]
    def caixa_uv(u0, v0, u1, v1, mao_em_baixo=True):
        # (u, v) do Blender: v de baixo para cima; a textura tem a linha 0 em cima
        a, b, c, d = u0 / 16, 1 - v0 / 16, u1 / 16, 1 - v1 / 16
        return [(a, b), (c, b), (c, d), (a, d)] if mao_em_baixo else [(a, d), (c, d), (c, b), (a, b)]
    uv_faces = [caixa_uv(*uvs["lados"][k]) for k in range(4)] + [caixa_uv(*uvs["ombro"]), caixa_uv(*uvs["mao"])]
    me = bpy.data.meshes.get(nome) or bpy.data.meshes.new(nome)
    me.clear_geometry()
    me.from_pydata(v, [], faces)
    camada = me.uv_layers.new(name="UVMap")
    for i, poly in enumerate(me.polygons):
        for k, li in enumerate(poly.loop_indices):
            camada.data[li].uv = uv_faces[i][k]
    me.materials.append(_material(nome + "_mat", im))
    me.update()
    ob = bpy.data.objects.get(nome) or bpy.data.objects.new(nome, me)
    for col in cam.users_collection:
        if ob.name not in col.objects:
            col.objects.link(ob)
    ob.parent = cam
    ob.matrix_parent_inverse.identity()
    ob.scale = (ESCALA, ESCALA, ESCALA)
    ob.rotation_mode = "XYZ"
    _pose(ob, "descanso")
    return ob


def _pose(ob, nome):
    (x, y, z), (rx, ry, rz) = POSES[nome]
    ob.location = (x, y, z)
    ob.rotation_euler = (math.radians(rx), math.radians(ry), math.radians(rz))


def animar(ob, chaves, tremor=0.004, semente=5):
    """As poses nos quadros pedidos: [(quadro, nome da pose), ...]; entre elas, a curva suave do Blender (BEZIER). Um tremor leve na
    mão (o mesmo da câmera) entre as chaves fica por conta da câmera, que já treme: o braço é filho dela."""
    ob.animation_data_clear()
    for quadro, nome in chaves:
        _pose(ob, nome)
        ob.keyframe_insert("location", frame=quadro)
        ob.keyframe_insert("rotation_euler", frame=quadro)
    # o golpe: a ida rápida (a curva sai e chega reta), a volta suave
    if ob.animation_data and ob.animation_data.action:
        for fc in _curvas(ob.animation_data.action):
            for kp in fc.keyframe_points:
                kp.interpolation = "BEZIER"
                kp.easing = "AUTO"
    return ob


def _curvas(action):
    """As curvas de uma ação (o Blender 5 guarda nas camadas e faixas; o 4 em action.fcurves)."""
    try:
        return list(action.fcurves)
    except AttributeError:
        out = []
        for layer in action.layers:
            for strip in layer.strips:
                for bag in strip.channelbags:
                    out += list(bag.fcurves)
        return out


def esconder_fora(ob, quadros_visiveis, f_ini, f_fim):
    """O braço só aparece nos planos de interação: fora deles, escondido no render (quadro a quadro)."""
    for f in range(f_ini, f_fim + 1):
        vis = any(a <= f <= b for a, b in quadros_visiveis)
        ob.hide_render = not vis
        ob.keyframe_insert("hide_render", frame=f)
