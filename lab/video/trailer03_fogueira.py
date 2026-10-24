# -*- coding: utf-8 -*-
"""O TRAILER 3, a cena da fogueira (os planos 20 a 25; 23/10/2026, o lote 2b da produção; o roteiro: docs/video/trailer-03-fora-das-
cidades.md, a seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md; o molde: lab/video/trailer02.py).

    python lab/video/trailer03_fogueira.py montar                 # monta a cena e salva <trailer-03>\\blend\\fogueira.blend
    python lab/video/trailer03_fogueira.py conferir [QUADROS]     # quadros em baixa (cada plano no motor dele) e a folha
    python lab/video/trailer03_fogueira.py medir PLANO QUADRO     # UM quadro final (1080 x 1920, as amostras finais), com o tempo
    python lab/video/trailer03_fogueira.py prova                  # a folha da prova do visual (conferencia\\fogueira_prova.png)

O LUGAR: o 2º andar (o piso em y 69) da torre de escritórios do lote 1 (a locação "escritorio"). O núcleo da escada fica em x -2749 a
-2744 e z -4611 a -4606 (⛑ 23/10/2026: lido nos dados do mundo; o diário do lote 1 dizia -2753 a -2748). O 1º lance da escada sobe
para o leste ao longo de z -4610 (os degraus em x -2748 a -2745, de y 65 a 68) e chega ao 2º andar no VÃO LESTE do núcleo (x -2744,
z -4610 a -4609, 2 x 2 m, a verga em y 71). É nesse vão que vai a porta de madeira (cinema: nenhuma das torres tem porta): a metade
norte fechada por um painel fixo com tábuas pregadas, a metade sul com a folha que abre para a sala, a dobradiça no meio do vão (a
fresta abre do lado do soldado e da fogueira, e é a fogueira que a ilumina). O soldado senta de costas para a parede leste do núcleo
(x -2743), em z -4607, olhando para o leste: a porta fica à esquerda dele. Na frente dele, o pilar de (-2741, -4607) e a copiadora
de (-2741, -4606); a fogueira fica entre ele e o pilar.

OS MOTORES (a escolha do dono, 22/10/2026): o EEVEE no máximo nos planos 20 e 21 (a 1ª pessoa) e o Cycles pelo processador nos
planos 22 a 25 (⚑ nunca pela placa: a HIP da 680M derruba o Blender). A cena guarda o motor de cada plano em sc["dd_motor"] e os
quadros em sc["dd_planos"]; a função motor() põe as opções finais de cada um.
Arte nossa: a porta, a cadeira, a fogueira, o isqueiro e as texturas são feitas aqui, por código.
"""
import json
import math
import os
import subprocess
import sys
import time

AQUI = os.path.dirname(os.path.abspath(__file__))
VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "trailer-03")
BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
PYTHON = r"C:\Users\pedro\AppData\Local\Programs\Python\Python314\python.exe"
BLEND = os.path.join(PASTA, "blend", "fogueira.blend")
NPZ = os.path.join(PASTA, "mundo", "escritorio", "escritorio.npz")
FPS = 24
CENTRO = (-2748, 65, -4608)

TEMPOS = {20: (33.74, 37.17), 21: (37.17, 41.6), 22: (41.6, 44.1), 23: (44.1, 48.6), 24: (48.6, 49.6), 25: (49.6, 51.17)}
MOTOR = {20: "eevee", 21: "eevee", 22: "cycles", 23: "cycles", 24: "cycles", 25: "cycles"}


def q(t):
    return int(round(t * FPS))


def quadros(n):
    a, b = TEMPOS[n]
    return q(a), q(b) - 1


# os lugares (no JOGO: x, y, z; y = o chão ou o olho, como dito)
PAREDE_X = -2743.0                      # a face leste do núcleo (a parede do soldado e a da porta)
SOLDADO = (-2742.63, 69.0, -4607.0)     # a raiz (os pés) do soldado sentado
FOGO = (-2741.95, 69.0, -4607.65)       # o meio da fogueira, no chão: à frente e à esquerda dele (⛑ 23/10/2026: na frente dele, a
                                        # luz pegava a porta de raspão, a 84 graus, e a mão sumia; daqui pega a 60 graus)
DOBRADICA = (-2743.0, 69.0, -4609.0)    # o eixo da folha (no meio do vão); a borda livre fica no sul, em z -4608,03 com a folha fechada
LARG_FOLHA, ALT_FOLHA, ESP_FOLHA = 0.943, 1.99, 0.0425
CADEIRA = (-2740.9, 69.0, -4608.2)


def _bpy():
    import bpy
    return bpy


def b(p):
    """Um ponto do jogo no Blender."""
    return (float(p[0] - CENTRO[0]), float(-(p[2] - CENTRO[2])), float(p[1] - CENTRO[1]))


def _suave(u):
    u = min(max(u, 0.0), 1.0)
    return u * u * (3 - 2 * u)


def _curva(pts, f):
    """O valor no quadro f pela lista [(quadro, valor)], suave entre as chaves."""
    if f <= pts[0][0]:
        return pts[0][1]
    for (f0, v0), (f1, v1) in zip(pts, pts[1:]):
        if f0 <= f <= f1:
            return v0 + (v1 - v0) * (_suave((f - f0) / (f1 - f0)) if f1 > f0 else 1.0)
    return pts[-1][1]


def _ruido(f, semente, amp=1.0):
    """Um ruído suave de -1 a 1 (a soma de senos com fases da semente)."""
    t = f / FPS
    return amp * (0.5 * math.sin(2 * math.pi * 1.31 * t + semente) + 0.3 * math.sin(2 * math.pi * 3.07 * t + 2.3 * semente)
                  + 0.2 * math.sin(2 * math.pi * 6.71 * t + 1.7 * semente))


# ======================================================================================== as texturas (por código, arte nossa)
def _np():
    import numpy as np
    return np


def _imagem(nome, rgb, nao_cor=False):
    """A imagem de 8 bits (as linhas de cima para baixo); ⛑ o espaço de cor ANTES dos pixels (o aprendizado do soldado)."""
    bpy = _bpy()
    np = _np()
    h, w = rgb.shape[:2]
    im = bpy.data.images.get(nome) or bpy.data.images.new(nome, w, h, alpha=True)
    im.colorspace_settings.name = "Non-Color" if nao_cor else "sRGB"
    if rgb.ndim == 2:
        rgb = np.repeat(rgb[..., None], 3, -1)
    rgba = np.concatenate([rgb[::-1].astype(np.float32) / 255.0, np.ones((h, w, 1), np.float32)], -1)
    im.pixels.foreach_set(rgba.reshape(-1))
    im.pack()
    return im


def textura_porta(semente=31):
    """A porta velha (16 x 32 pixels = 1 x 2 m): os montantes e as travessas, os 3 painéis rebaixados com o chanfro (a luz em cima e
    à esquerda, a sombra embaixo e à direita), o veio, o verniz gasto, a sujeira embaixo e os riscos. Devolve a cor, a altura e a
    aspereza (0 a 255)."""
    np = _np()
    rng = np.random.default_rng(semente)
    w, h = 16, 32
    base = np.array([78, 50, 30], float)
    cor = np.ones((h, w, 3)) * base
    cor *= (1 + rng.normal(0, 0.05, (1, w, 1)))                     # o veio: cada coluna um tom
    cor *= (1 + rng.normal(0, 0.04, (h, w, 1)))
    for _ in range(10):                                              # as linhas escuras do veio
        x, y0, ln = rng.integers(0, w), rng.integers(0, h), rng.integers(3, 12)
        cor[y0:y0 + ln, x] *= 0.8
    alt = np.full((h, w), 200.0)
    paineis = [(2, 3, 13, 10), (2, 13, 13, 18), (2, 21, 13, 29)]      # (x0, y0, x1, y1) inclusivos
    for x0, y0, x1, y1 in paineis:
        alt[y0:y1 + 1, x0:x1 + 1] = 120
        cor[y0:y1 + 1, x0:x1 + 1] *= 0.92
        cor[y0, x0:x1 + 1] *= 0.72                                   # a sombra do chanfro de cima (a luz vem de cima)
        cor[y0:y1 + 1, x0] *= 0.8
        cor[y1, x0:x1 + 1] *= 1.12
        cor[y0:y1 + 1, x1] *= 1.08
    cor[26:, :] *= np.linspace(1.0, 0.55, 6)[:, None, None]          # a sujeira de baixo
    for _ in range(14):                                              # o verniz descascado (manchas claras e ásperas)
        x, y = rng.integers(0, w), rng.integers(0, h)
        cor[y, x] = cor[y, x] * 0.6 + np.array([120, 104, 86]) * 0.4
    asp = np.full((h, w), 150.0) + rng.normal(0, 12, (h, w))
    for _ in range(5):                                               # os riscos (finos, claros)
        x, y = rng.integers(1, w - 3), rng.integers(4, h - 4)
        for k in range(3):
            cor[y + k, x + k] = np.minimum(cor[y + k, x + k] * 1.35, 255)
            asp[y + k, x + k] = 220
    return np.clip(cor, 0, 255).astype(np.uint8), np.clip(alt, 0, 255).astype(np.uint8), np.clip(asp, 0, 255).astype(np.uint8)


def textura_madeira(semente=5, base=(110, 76, 46)):
    """A madeira clara da cadeira (16 x 16, repetida a 64 pixels por metro): o veio em listras e os nós."""
    np = _np()
    rng = np.random.default_rng(semente)
    cor = np.ones((16, 16, 3)) * np.array(base, float)
    cor *= (1 + rng.normal(0, 0.06, (1, 16, 1)))
    cor *= (1 + rng.normal(0, 0.035, (16, 16, 1)))
    for _ in range(8):
        x, y0, ln = rng.integers(0, 16), rng.integers(0, 16), rng.integers(3, 10)
        cor[y0:y0 + ln, x] *= 0.78
    for _ in range(2):
        x, y = rng.integers(2, 14), rng.integers(2, 14)
        cor[y - 1:y + 2, x - 1:x + 2] *= 0.7
    return np.clip(cor, 0, 255).astype(np.uint8)


# ======================================================================================== os materiais
def _no(nt, tipo, x, y, **kw):
    n = nt.nodes.new(tipo)
    n.location = (x, y)
    for k, v in kw.items():
        setattr(n, k, v)
    return n


def _mat(nome):
    bpy = _bpy()
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    m.node_tree.nodes.clear()
    return m, m.node_tree


def _attr(nt, nome, x, y):
    a = _no(nt, "ShaderNodeAttribute", x, y)
    a.attribute_type = "OBJECT"
    a.attribute_name = nome
    return a


def mat_porta():
    """A folha da porta: a textura pelo espaço do objeto (a face de 0,943 x 1,99 m = a imagem inteira), o relevo dos painéis, a
    aspereza do verniz gasto."""
    m, nt = _mat("DD_porta_madeira")
    cor, alt, asp = textura_porta()
    out = _no(nt, "ShaderNodeOutputMaterial", 900, 0)
    bs = _no(nt, "ShaderNodeBsdfPrincipled", 600, 0)
    tc = _no(nt, "ShaderNodeTexCoord", -900, 0)
    mp = _no(nt, "ShaderNodeMapping", -700, 0)
    mp.inputs["Scale"].default_value = (1 / LARG_FOLHA, 1.0, 1 / ALT_FOLHA)
    nt.links.new(tc.outputs["Object"], mp.inputs["Vector"])
    texs = []
    for i, (im, nc) in enumerate(((_imagem("DD_porta_cor", cor), False), (_imagem("DD_porta_altura", alt, True), True),
                                   (_imagem("DD_porta_aspereza", asp, True), True))):
        t = _no(nt, "ShaderNodeTexImage", -400, 300 - 300 * i, interpolation="Closest", projection="BOX", extension="EXTEND")
        t.image = im
        nt.links.new(mp.outputs["Vector"], t.inputs["Vector"])
        texs.append(t)
    nt.links.new(texs[0].outputs["Color"], bs.inputs["Base Color"])
    nt.links.new(texs[2].outputs["Color"], bs.inputs["Roughness"])
    bump = _no(nt, "ShaderNodeBump", 300, -300)
    bump.inputs["Strength"].default_value = 0.6
    bump.inputs["Distance"].default_value = 0.008
    nt.links.new(texs[1].outputs["Color"], bump.inputs["Height"])
    nt.links.new(bump.outputs["Normal"], bs.inputs["Normal"])
    bs.inputs["Specular IOR Level"].default_value = 0.45
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def mat_madeira_queimavel(nome="DD_madeira_cadeira"):
    """A madeira da cadeira que vira lenha: a textura a 64 pixels por metro; dd_queima (a propriedade do objeto, 0 a 1) escurece até o
    carvão; dd_brasa acende as rachaduras (a emissão laranja num ruído recortado)."""
    m, nt = _mat(nome)
    out = _no(nt, "ShaderNodeOutputMaterial", 1100, 0)
    bs = _no(nt, "ShaderNodeBsdfPrincipled", 800, 0)
    tc = _no(nt, "ShaderNodeTexCoord", -1000, 0)
    mp = _no(nt, "ShaderNodeMapping", -800, 0)
    mp.inputs["Scale"].default_value = (4.0, 4.0, 4.0)
    nt.links.new(tc.outputs["Object"], mp.inputs["Vector"])
    t = _no(nt, "ShaderNodeTexImage", -550, 200, interpolation="Closest", projection="BOX", extension="REPEAT")
    t.image = _imagem("DD_madeira_cor", textura_madeira())
    nt.links.new(mp.outputs["Vector"], t.inputs["Vector"])
    queima, brasa = _attr(nt, "dd_queima", -300, 450), _attr(nt, "dd_brasa", -300, -500)
    carvao = _no(nt, "ShaderNodeMix", 200, 300, data_type="RGBA")
    nt.links.new(queima.outputs["Fac"], carvao.inputs["Factor"])
    nt.links.new(t.outputs["Color"], carvao.inputs[6])
    carvao.inputs[7].default_value = (0.018, 0.015, 0.013, 1)
    nt.links.new(carvao.outputs[2], bs.inputs["Base Color"])
    asp = _no(nt, "ShaderNodeMapRange", 200, 0)
    asp.inputs["To Min"].default_value = 0.72
    asp.inputs["To Max"].default_value = 0.95
    nt.links.new(queima.outputs["Fac"], asp.inputs["Value"])
    nt.links.new(asp.outputs["Result"], bs.inputs["Roughness"])
    rz = _no(nt, "ShaderNodeTexNoise", -550, -250)
    rz.inputs["Scale"].default_value = 38.0
    rz.inputs["Detail"].default_value = 3.0
    nt.links.new(tc.outputs["Object"], rz.inputs["Vector"])
    corte = _no(nt, "ShaderNodeValToRGB", -300, -250)
    corte.color_ramp.elements[0].position = 0.56
    corte.color_ramp.elements[1].position = 0.66
    nt.links.new(rz.outputs["Fac"], corte.inputs["Fac"])
    forca = _no(nt, "ShaderNodeMath", 300, -350, operation="MULTIPLY")
    nt.links.new(corte.outputs["Color"], forca.inputs[0])
    nt.links.new(brasa.outputs["Fac"], forca.inputs[1])
    forca2 = _no(nt, "ShaderNodeMath", 500, -350, operation="MULTIPLY")
    forca2.inputs[1].default_value = 9.0
    nt.links.new(forca.outputs[0], forca2.inputs[0])
    bs.inputs["Emission Color"].default_value = (1.0, 0.30, 0.05, 1)
    nt.links.new(forca2.outputs[0], bs.inputs["Emission Strength"])
    lum = _no(nt, "ShaderNodeRGBToBW", 200, -150)
    nt.links.new(t.outputs["Color"], lum.inputs[0])
    bump = _no(nt, "ShaderNodeBump", 550, -150)
    bump.inputs["Strength"].default_value = 0.35
    bump.inputs["Distance"].default_value = 0.004
    nt.links.new(lum.outputs[0], bump.inputs["Height"])
    nt.links.new(bump.outputs["Normal"], bs.inputs["Normal"])
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def mat_simples(nome, cor, asp=0.6, metal=0.0, emissao=None, forca=0.0):
    m, nt = _mat(nome)
    out = _no(nt, "ShaderNodeOutputMaterial", 400, 0)
    bs = _no(nt, "ShaderNodeBsdfPrincipled", 100, 0)
    bs.inputs["Base Color"].default_value = (*cor, 1)
    bs.inputs["Roughness"].default_value = asp
    bs.inputs["Metallic"].default_value = metal
    if emissao:
        bs.inputs["Emission Color"].default_value = (*emissao, 1)
        bs.inputs["Emission Strength"].default_value = forca
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def mat_brasas():
    """As brasas: a emissão laranja e vermelha (um ruído por brasa), a força pela propriedade dd_brasa do objeto."""
    m, nt = _mat("DD_brasas")
    out = _no(nt, "ShaderNodeOutputMaterial", 700, 0)
    bs = _no(nt, "ShaderNodeBsdfPrincipled", 400, 0)
    bs.inputs["Base Color"].default_value = (0.03, 0.02, 0.015, 1)
    bs.inputs["Roughness"].default_value = 0.9
    tc = _no(nt, "ShaderNodeTexCoord", -700, 0)
    rz = _no(nt, "ShaderNodeTexNoise", -500, 0)
    rz.inputs["Scale"].default_value = 60.0
    nt.links.new(tc.outputs["Object"], rz.inputs["Vector"])
    rampa = _no(nt, "ShaderNodeValToRGB", -250, 100)
    rampa.color_ramp.elements[0].color = (0.55, 0.05, 0.01, 1)
    rampa.color_ramp.elements[1].color = (1.0, 0.45, 0.08, 1)
    nt.links.new(rz.outputs["Fac"], rampa.inputs["Fac"])
    nt.links.new(rampa.outputs["Color"], bs.inputs["Emission Color"])
    br = _attr(nt, "dd_brasa", -250, -200)
    mul = _no(nt, "ShaderNodeMath", 100, -200, operation="MULTIPLY")
    mul.inputs[1].default_value = 24.0       # 2c: 14 -> 24 (a base da fogueira brilhando)
    nt.links.new(br.outputs["Fac"], mul.inputs[0])
    nt.links.new(mul.outputs[0], bs.inputs["Emission Strength"])
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def _volume_ruido(nt, tc, escala, subir, x, y):
    """O ruído 4D que sobe (o W anda com o tempo; a cena põe as chaves no W)."""
    mp = _no(nt, "ShaderNodeMapping", x - 200, y)
    mp.inputs["Scale"].default_value = escala
    nt.links.new(tc.outputs["Object"], mp.inputs["Vector"])
    rz = _no(nt, "ShaderNodeTexNoise", x, y)
    rz.noise_dimensions = "4D"
    rz.inputs["Scale"].default_value = 1.0
    rz.inputs["Detail"].default_value = 5.0
    rz.inputs["Roughness"].default_value = 0.55
    rz.inputs["Distortion"].default_value = 0.4
    nt.links.new(mp.outputs["Vector"], rz.inputs["Vector"])
    return mp, rz


def mat_chama():
    """A chama baixa em volume (só a emissão): no cubo de -0,5 a 0,5 (x, y) e 0 a 1 (z), a forma de gota (estreita para cima), o ruído
    que sobe e se desfaz, a cor do vermelho escuro das bordas ao amarelo do meio; a força pela propriedade dd_fogo do objeto."""
    m, nt = _mat("DD_chama")
    out = _no(nt, "ShaderNodeOutputMaterial", 1400, 0)
    vol = _no(nt, "ShaderNodeVolumePrincipled", 1150, 0)
    vol.inputs["Density"].default_value = 0.0
    tc = _no(nt, "ShaderNodeTexCoord", -1000, 0)
    sep = _no(nt, "ShaderNodeSeparateXYZ", -800, 300)
    nt.links.new(tc.outputs["Object"], sep.inputs[0])
    # r = o raio horizontal (0 no meio, 1 na borda do cubo); o limite estreita para cima: lim = 0,9 (1 - z)^0,8 + 0,04
    r2 = _no(nt, "ShaderNodeVectorMath", -600, 450, operation="LENGTH")
    cm = _no(nt, "ShaderNodeCombineXYZ", -750, 450)
    nt.links.new(sep.outputs["X"], cm.inputs["X"])
    nt.links.new(sep.outputs["Y"], cm.inputs["Y"])
    nt.links.new(cm.outputs[0], r2.inputs[0])
    r = _no(nt, "ShaderNodeMath", -450, 450, operation="MULTIPLY")
    r.inputs[1].default_value = 2.0
    nt.links.new(r2.outputs["Value"], r.inputs[0])
    um_z = _no(nt, "ShaderNodeMath", -600, 250, operation="SUBTRACT")
    um_z.inputs[0].default_value = 1.0
    nt.links.new(sep.outputs["Z"], um_z.inputs[1])
    pw = _no(nt, "ShaderNodeMath", -450, 250, operation="POWER")
    pw.inputs[1].default_value = 0.8
    nt.links.new(um_z.outputs[0], pw.inputs[0])
    lim = _no(nt, "ShaderNodeMath", -300, 250, operation="MULTIPLY_ADD")
    lim.inputs[1].default_value = 0.9
    lim.inputs[2].default_value = 0.04
    nt.links.new(pw.outputs[0], lim.inputs[0])
    razao = _no(nt, "ShaderNodeMath", -150, 350, operation="DIVIDE")
    nt.links.new(r.outputs[0], razao.inputs[0])
    nt.links.new(lim.outputs[0], razao.inputs[1])
    forma = _no(nt, "ShaderNodeMath", 0, 350, operation="SUBTRACT", use_clamp=True)
    forma.inputs[0].default_value = 1.0
    nt.links.new(razao.outputs[0], forma.inputs[1])
    _mp, rz = _volume_ruido(nt, tc, (4.0, 4.0, 2.2), True, -400, -150)
    # d = clamp((ruído - 0,42) * 4 * forma); a borda que se desfaz
    s1 = _no(nt, "ShaderNodeMath", -150, -150, operation="SUBTRACT")
    s1.inputs[1].default_value = 0.5         # 2c: o corte 0,42 -> 0,5 e o ganho 4 -> 6: o cone liso se quebra em línguas
    nt.links.new(rz.outputs["Fac"], s1.inputs[0])
    s2 = _no(nt, "ShaderNodeMath", 50, -150, operation="MULTIPLY")
    s2.inputs[1].default_value = 6.0
    nt.links.new(s1.outputs[0], s2.inputs[0])
    d = _no(nt, "ShaderNodeMath", 250, 0, operation="MULTIPLY", use_clamp=True)
    nt.links.new(s2.outputs[0], d.inputs[0])
    nt.links.new(forma.outputs[0], d.inputs[1])
    # o quente no meio e embaixo: t = d * (1 - z)^0,6. ⛑ 2c (23/10/2026): a rampa de cores antiga saía ROSA no AgX; a cor agora é a do
    # corpo negro (o nó Blackbody), de 1.450 K nas bordas a 1.950 K no miolo; o amarelo do miolo vem da força (o AgX clareia)
    pz = _no(nt, "ShaderNodeMath", 300, 450, operation="POWER")
    pz.inputs[1].default_value = 0.6
    nt.links.new(um_z.outputs[0], pz.inputs[0])
    quente = _no(nt, "ShaderNodeMath", 450, 250, operation="MULTIPLY")
    nt.links.new(d.outputs[0], quente.inputs[0])
    nt.links.new(pz.outputs[0], quente.inputs[1])
    temp = _no(nt, "ShaderNodeMath", 600, 400, operation="MULTIPLY_ADD")
    # ⛑ 5a (23/10/2026): de 1.450 a 1.950 K o miolo saía laranja como as bordas; o miolo vai a ~2.350 K (o amarelo da lenha que pega)
    temp.inputs[1].default_value = 850.0
    temp.inputs[2].default_value = 1500.0
    nt.links.new(quente.outputs[0], temp.inputs[0])
    cc = _no(nt, "ShaderNodeBlackbody", 800, 300)
    nt.links.new(temp.outputs[0], cc.inputs["Temperature"])
    nt.links.new(cc.outputs["Color"], vol.inputs["Emission Color"])
    fogo = _attr(nt, "dd_fogo", 450, -250)
    k1 = _no(nt, "ShaderNodeMath", 600, -50, operation="MULTIPLY_ADD")     # o miolo quente domina: d * (0,15 + 1,6 t)
    k1.inputs[1].default_value = 1.6
    k1.inputs[2].default_value = 0.15
    nt.links.new(quente.outputs[0], k1.inputs[0])
    k2 = _no(nt, "ShaderNodeMath", 650, -150, operation="MULTIPLY")
    nt.links.new(d.outputs[0], k2.inputs[0])
    nt.links.new(k1.outputs[0], k2.inputs[1])
    f1 = _no(nt, "ShaderNodeMath", 700, -150, operation="MULTIPLY")
    nt.links.new(k2.outputs[0], f1.inputs[0])
    nt.links.new(fogo.outputs["Fac"], f1.inputs[1])
    f2 = _no(nt, "ShaderNodeMath", 900, -150, operation="MULTIPLY")
    f2.inputs[1].default_value = 90.0        # ⛑ com 22 a chama brilhava 16 vezes menos que o chão que ela ilumina
    nt.links.new(f1.outputs[0], f2.inputs[0])
    nt.links.new(f2.outputs[0], vol.inputs["Emission Strength"])
    nt.links.new(vol.outputs[0], out.inputs["Volume"])
    return m, rz


def mat_fumaca():
    """O fio de fumaça em volume: estreito embaixo, abrindo e sumindo para cima, o ruído que sobe devagar; a densidade pela propriedade
    dd_fumaca do objeto."""
    m, nt = _mat("DD_fumaca")
    out = _no(nt, "ShaderNodeOutputMaterial", 1200, 0)
    vol = _no(nt, "ShaderNodeVolumePrincipled", 950, 0)
    vol.inputs["Color"].default_value = (0.32, 0.31, 0.30, 1)
    vol.inputs["Anisotropy"].default_value = 0.3
    tc = _no(nt, "ShaderNodeTexCoord", -900, 0)
    sep = _no(nt, "ShaderNodeSeparateXYZ", -700, 300)
    nt.links.new(tc.outputs["Object"], sep.inputs[0])
    cm = _no(nt, "ShaderNodeCombineXYZ", -550, 450)
    nt.links.new(sep.outputs["X"], cm.inputs["X"])
    nt.links.new(sep.outputs["Y"], cm.inputs["Y"])
    r = _no(nt, "ShaderNodeVectorMath", -400, 450, operation="LENGTH")
    nt.links.new(cm.outputs[0], r.inputs[0])
    lim = _no(nt, "ShaderNodeMath", -400, 250, operation="MULTIPLY_ADD")
    lim.inputs[1].default_value = 0.38
    lim.inputs[2].default_value = 0.05
    nt.links.new(sep.outputs["Z"], lim.inputs[0])
    razao = _no(nt, "ShaderNodeMath", -200, 350, operation="DIVIDE")
    nt.links.new(r.outputs["Value"], razao.inputs[0])
    nt.links.new(lim.outputs[0], razao.inputs[1])
    forma = _no(nt, "ShaderNodeMath", 0, 350, operation="SUBTRACT", use_clamp=True)
    forma.inputs[0].default_value = 1.0
    nt.links.new(razao.outputs[0], forma.inputs[1])
    some = _no(nt, "ShaderNodeMath", 0, 150, operation="SUBTRACT", use_clamp=True)
    some.inputs[0].default_value = 1.0
    nt.links.new(sep.outputs["Z"], some.inputs[1])
    _mp, rz = _volume_ruido(nt, tc, (5.0, 5.0, 1.6), True, -300, -200)
    s1 = _no(nt, "ShaderNodeMath", 0, -200, operation="SUBTRACT", use_clamp=True)
    s1.inputs[1].default_value = 0.45
    nt.links.new(rz.outputs["Fac"], s1.inputs[0])
    a = _no(nt, "ShaderNodeMath", 200, 250, operation="MULTIPLY")
    nt.links.new(forma.outputs[0], a.inputs[0])
    nt.links.new(some.outputs[0], a.inputs[1])
    c = _no(nt, "ShaderNodeMath", 400, 100, operation="MULTIPLY")
    nt.links.new(a.outputs[0], c.inputs[0])
    nt.links.new(s1.outputs[0], c.inputs[1])
    fu = _attr(nt, "dd_fumaca", 400, -200)
    dd = _no(nt, "ShaderNodeMath", 650, 0, operation="MULTIPLY")
    nt.links.new(c.outputs[0], dd.inputs[0])
    nt.links.new(fu.outputs["Fac"], dd.inputs[1])
    dd2 = _no(nt, "ShaderNodeMath", 800, 0, operation="MULTIPLY")
    dd2.inputs[1].default_value = 6.0
    nt.links.new(dd.outputs[0], dd2.inputs[0])
    nt.links.new(dd2.outputs[0], vol.inputs["Density"])
    nt.links.new(vol.outputs[0], out.inputs["Volume"])
    return m, rz


def mat_poeira(nome, densidade, anis=0.55, cor=(0.80, 0.76, 0.70)):
    m, nt = _mat(nome)
    out = _no(nt, "ShaderNodeOutputMaterial", 300, 0)
    vol = _no(nt, "ShaderNodeVolumePrincipled", 0, 0)
    vol.inputs["Density"].default_value = densidade
    vol.inputs["Anisotropy"].default_value = anis
    vol.inputs["Color"].default_value = (*cor, 1)
    nt.links.new(vol.outputs[0], out.inputs["Volume"])
    return m


# ======================================================================================== a geometria
def caixa(nome, tam, col, mat=None, base=False):
    """Uma caixa (tam = x, y, z em metros), a origem no meio (ou na base); devolve o objeto."""
    bpy = _bpy()
    sx, sy, sz = (t / 2 for t in tam)
    z0, z1 = (0.0, 2 * sz) if base else (-sz, sz)
    v = [(-sx, -sy, z0), (sx, -sy, z0), (sx, sy, z0), (-sx, sy, z0), (-sx, -sy, z1), (sx, -sy, z1), (sx, sy, z1), (-sx, sy, z1)]
    f = [(0, 3, 2, 1), (4, 5, 6, 7), (0, 1, 5, 4), (1, 2, 6, 5), (2, 3, 7, 6), (3, 0, 4, 7)]
    me = bpy.data.meshes.new(nome)
    me.from_pydata(v, [], f)
    if mat:
        me.materials.append(mat)
    ob = bpy.data.objects.new(nome, me)
    col.objects.link(ob)
    return ob


def caixas(nome, lista, col, mat):
    """Uma malha só com várias caixas [(centro, tam)]."""
    bpy = _bpy()
    vs, fs = [], []
    for (cx, cy, cz), (tx, ty, tz) in lista:
        sx, sy, sz = tx / 2, ty / 2, tz / 2
        i = len(vs)
        vs += [(cx - sx, cy - sy, cz - sz), (cx + sx, cy - sy, cz - sz), (cx + sx, cy + sy, cz - sz), (cx - sx, cy + sy, cz - sz),
               (cx - sx, cy - sy, cz + sz), (cx + sx, cy - sy, cz + sz), (cx + sx, cy + sy, cz + sz), (cx - sx, cy + sy, cz + sz)]
        fs += [(i, i + 3, i + 2, i + 1), (i + 4, i + 5, i + 6, i + 7), (i, i + 1, i + 5, i + 4), (i + 1, i + 2, i + 6, i + 5),
               (i + 2, i + 3, i + 7, i + 6), (i + 3, i, i + 4, i + 7)]
    me = bpy.data.meshes.new(nome)
    me.from_pydata(vs, [], fs)
    me.materials.append(mat)
    ob = bpy.data.objects.new(nome, me)
    col.objects.link(ob)
    return ob


def _chave_vis(ob, faixas, f_ini=780, f_fim=1240):
    """O objeto (ou a luz) só aparece nas faixas [(a, b)] de quadros: as chaves nas viradas (a interpolação do hide é constante)."""
    estado = None
    for f in range(f_ini, f_fim + 1):
        v = any(a <= f <= c for a, c in faixas)
        if v != estado:
            ob.hide_render = not v
            ob.keyframe_insert("hide_render", frame=f)
            estado = v


def _prop(ob, nome, pts, passo=2, f_ini=None, f_fim=None):
    """A propriedade dd_* do objeto pela curva [(quadro, valor)], com chave a cada 'passo' quadros."""
    f0, f1 = f_ini or pts[0][0], f_fim or pts[-1][0]
    for f in range(f0, f1 + 1, passo):
        ob[nome] = float(_curva(pts, f))
        ob.keyframe_insert(f'["{nome}"]', frame=f)


# ======================================================================================== a porta
def porta(col):
    """A folha que abre (filha de um vazio na dobradiça: o X local vai da dobradiça à borda livre, o Y para a sala, o Z para cima), o
    painel fixo da metade norte com as tábuas pregadas, o batente e as dobradiças. Devolve o objeto da dobradiça (a cena gira o Z)."""
    bpy = _bpy()
    from mathutils import Euler
    mp, ferro, ferrugem = mat_porta(), mat_simples("DD_ferro_velho", (0.06, 0.055, 0.05), 0.45, 1.0), \
        mat_simples("DD_ferrugem", (0.16, 0.07, 0.035), 0.85, 0.3)
    mad_clara = mat_madeira_queimavel("DD_tabua")
    dob = bpy.data.objects.new("DD_porta_dobradica", None)
    col.objects.link(dob)
    dob.empty_display_size = 0.2
    dob.location = b(DOBRADICA)
    dob.rotation_euler = (0, 0, math.radians(-90))
    folha = caixa("DD_porta_folha", (LARG_FOLHA, ESP_FOLHA, ALT_FOLHA), col, mp, base=True)
    folha.parent = dob
    folha.location = (0.012 + LARG_FOLHA / 2, -ESP_FOLHA / 2, 0.005)
    # (a textura da folha vai pelo espaço do objeto da folha, que nasce no meio dela: a malha é deslocada para o canto)
    me = folha.data
    for v in me.vertices:
        v.co.x += LARG_FOLHA / 2
        v.co.y += ESP_FOLHA / 2
    folha.location = (0.012, -ESP_FOLHA, 0.005)
    # a maçaneta (do lado da sala) e o espelho, perto da borda livre
    for nome, tam, loc, mat in (("DD_porta_espelho", (0.05, 0.008, 0.16), (0.86, 0.004, 0.97), ferrugem),
                                ("DD_porta_macaneta", (0.035, 0.05, 0.035), (0.86, 0.03, 0.95), ferro)):
        o = caixa(nome, tam, col, mat)
        o.parent = dob
        o.location = loc
    # as dobradiças (no eixo)
    for k, z in enumerate((0.22, 1.0, 1.78)):
        o = caixa(f"DD_porta_dobradica_{k}", (0.03, 0.025, 0.11), col, ferro)
        o.parent = dob
        o.location = (0.0, -0.01, z)
    # o painel fixo da metade norte (no mundo), com duas tábuas pregadas em X por cima
    pn = caixa("DD_porta_painel", (ESP_FOLHA, 0.955, 1.99), col, mp)
    for v in pn.data.vertices:                      # a malha no canto (x, y, z >= 0): a textura pelo espaço do objeto
        v.co.x += ESP_FOLHA / 2
        v.co.y += 0.955 / 2
        v.co.z += 1.99 / 2
    pn.location = b((PAREDE_X - ESP_FOLHA, 69.005, -4609.022))
    for k, (ang, dz) in enumerate(((22, 0.55), (-18, 1.45))):
        t = caixa(f"DD_porta_tabua_{k}", (0.022, 1.12, 0.11), col, mad_clara)
        t.location = b((PAREDE_X + 0.012, 69.0 + dz, -4609.48))
        t.rotation_euler = Euler((math.radians(ang), 0, 0))
        t["dd_queima"], t["dd_brasa"] = 0.25, 0.0
    # o batente (do lado da sala, em volta do vão de 2 x 2)
    for nome, tam, centro in (("DD_batente_n", (0.025, 0.09, 2.09), (PAREDE_X + 0.0125, 70.045, -4610.045)),
                              ("DD_batente_s", (0.025, 0.09, 2.09), (PAREDE_X + 0.0125, 70.045, -4607.955)),
                              ("DD_batente_cima", (0.025, 2.18, 0.09), (PAREDE_X + 0.0125, 71.045, -4609.0))):
        o = caixa(nome, tam, col, mp)
        o.location = b(centro)
    return dob, folha


def abrir_porta(dob, chaves):
    """O ângulo da folha (graus; positivo abre para a sala) nas chaves [(quadro, graus)], a cada quadro (o tremido do rangido vem
    junto, pequeno, nas faixas de abrir devagar)."""
    f0, f1 = chaves[0][0], chaves[-1][0]
    for f in range(f0, f1 + 1):
        a = _curva(chaves, f)
        if 1058 <= f <= 1227:
            a += 0.35 * _ruido(f, 4.0)
        dob.rotation_euler = (0, 0, math.radians(-90 + a))
        dob.keyframe_insert("rotation_euler", frame=f)


# ======================================================================================== a cadeira, a lenha e o fogo
def _olhar_quat(direcao, cima="Y"):
    from mathutils import Vector
    return Vector(direcao).to_track_quat("Z", cima)


def cadeira_e_lenha(col):
    """A cadeira de madeira (cinema: as do andar são giratórias) que ele quebra no plano 21: as 4 pernas, o assento, os 2 montantes
    do encosto e as 2 ripas, cada peça um objeto. As 4 pernas e os 2 montantes viram a lenha da fogueira (a armação em tenda)."""
    bpy = _bpy()
    from mathutils import Euler, Matrix, Vector
    mad = mat_madeira_queimavel()
    pecas = {}
    cx, cy, cz = b(CADEIRA)
    # (nome, tamanho, o lugar montada (relativo ao meio da cadeira no chão))
    defs = [("perna_1", (0.045, 0.045, 0.45), (0.18, 0.17, 0.225)), ("perna_2", (0.045, 0.045, 0.45), (-0.18, 0.17, 0.225)),
            ("perna_3", (0.045, 0.045, 0.45), (0.18, -0.17, 0.225)), ("perna_4", (0.045, 0.045, 0.45), (-0.18, -0.17, 0.225)),
            ("assento", (0.42, 0.40, 0.03), (0.0, 0.0, 0.465)),
            ("montante_1", (0.045, 0.045, 0.46), (0.18, 0.17, 0.71)), ("montante_2", (0.045, 0.045, 0.46), (-0.18, 0.17, 0.71)),
            ("ripa_1", (0.36, 0.02, 0.06), (0.0, 0.17, 0.66)), ("ripa_2", (0.36, 0.02, 0.06), (0.0, 0.17, 0.86))]
    import random
    rng = random.Random(9)
    fx, fy, fz = b(FOGO)
    # a lenha (⛑ 2c, 23/10/2026: a da 2b, 4 pernas abertas a 45 graus, lia como um "X"): a base em quadrado de fogueira de cabana
    # (os 2 montantes deitados e as 2 ripas cruzadas por cima) e as 4 pernas em tenda, em pé (~62 graus), as pontas cruzando acima do
    # meio, como numa fogueira de verdade
    lenha = {}
    for k, nome in enumerate(("perna_1", "perna_2", "perna_3", "perna_4")):
        a = math.radians(40 + 90 * k + rng.uniform(-14, 14))
        base_p = Vector((fx + 0.15 * math.cos(a), fy + 0.15 * math.sin(a), fz + 0.06))
        topo = Vector((fx - 0.035 * math.cos(a + 0.4), fy - 0.035 * math.sin(a + 0.4), fz + 0.40))
        d = topo - base_p
        meio = base_p + d.normalized() * 0.225
        lenha[nome] = (meio, d.to_track_quat("Z", "Y").to_euler())
    for nome, (dx, dy, dz, giro) in (("montante_1", (0.0, -0.12, 0.0225, 94)), ("montante_2", (0.01, 0.12, 0.0225, 84)),
                                      ("ripa_1", (-0.12, 0.0, 0.055, 93)), ("ripa_2", (0.12, 0.01, 0.055, 82))):
        lenha[nome] = (Vector((fx + dx, fy + dy, fz + dz)), Euler((math.radians(90), 0, math.radians(giro))))
    # o chão onde caem as peças quebradas (perto da cadeira)
    for nome, tam, rel in defs:
        o = caixa("DD_cadeira_" + nome, tam, col, mad)
        o["dd_queima"], o["dd_brasa"] = 0.0, 0.0
        o.rotation_mode = "XYZ"
        montada = (Vector((cx + rel[0], cy + rel[1], cz + rel[2])), Euler((0, 0, 0)))
        caida_lugar = Vector((cx + rel[0] * 1.8 + rng.uniform(-0.25, 0.25), cy + rel[1] * 1.8 + rng.uniform(-0.25, 0.25),
                              cz + min(tam) / 2))
        deitada = Euler((math.radians(90) if tam[2] > 0.2 else 0, 0, math.radians(rng.uniform(0, 180))))
        pecas[nome] = (o, montada, (caida_lugar, deitada), lenha.get(nome))
    return pecas


def animar_cadeira(pecas):
    """909: o golpe quebra a cadeira; até 915 as peças voam e caem; do 916 ao 935 as pernas e os montantes vão para a lenha (um a um,
    como a mão juntando); a lenha queima (dd_queima e dd_brasa) depois do 950."""
    from mathutils import Vector
    ordem = ["montante_1", "montante_2", "ripa_1", "ripa_2", "perna_1", "perna_2", "perna_3", "perna_4"]   # a base, depois a tenda
    for nome, (o, montada, caida, lenha) in pecas.items():
        def chave(f, lugar, giro):
            o.location = lugar
            o.rotation_euler = giro
            o.keyframe_insert("location", frame=f)
            o.keyframe_insert("rotation_euler", frame=f)
        chave(780, *montada)
        chave(908, *montada)
        meio = (montada[0] + caida[0]) / 2 + Vector((0, 0, 0.18))
        chave(911, meio, caida[1].copy())
        chave(915, *caida)
        if lenha:
            k = ordem.index(nome)
            f0 = 916 + 3 * k
            chave(f0, *caida)
            chave(f0 + 6, *lenha)
            chave(1240, *lenha)
            _prop(o, "dd_queima", [(950, 0.0), (1000, 0.75), (1240, 0.9)], passo=5, f_ini=940, f_fim=1240)
            _prop(o, "dd_brasa", INTENSIDADE, passo=2, f_ini=940, f_fim=1240)
        else:
            chave(1240, *caida)


# a intensidade do fogo (0 a 1) pelos quadros: acende no 950 (o isqueiro), cresce até o fim do 21; no 22 (o tempo passou) está quase
# apagando e vai morrendo até o 25
# ⛑ 23/10/2026 (a 1ª conferência): com 0,2 a 260 W a porta e a mão sumiam no escuro; a fogueira "quase apagando" ainda ilumina a 1,4 m
# ⛑ 23/10/2026 (a prova): com 1,0 no fim do 21 (600 W a 25 cm do chão) o piso estourava e a chama sumia; a fogueira nova fica em 0,6
INTENSIDADE = [(940, 0.0), (949, 0.0), (953, 0.05), (961, 0.2), (973, 0.42), (997, 0.6), (998, 0.48), (1057, 0.42), (1058, 0.42),
               (1165, 0.34), (1166, 0.34), (1189, 0.3), (1190, 0.3), (1227, 0.25), (1240, 0.24)]
# 2c (23/10/2026): a exposição de cada plano depois que a lanterna apaga (a noite escura: só a fogueira e o luar), e as duas luzes de
# cinema motivadas pelo fogo (W): o contorno da cabeça no 25 e o fogo na borda da porta (23 a 25), ambas ligadas só ao que acendem
EXPO = {21: 0.35, 22: 0.45, 23: 0.6, 24: 0.9, 25: 0.9}
LUZ_CONTORNO = 110.0    # 2c: 5 W não recortava a cabeça; 5a: 18 W também não (com as paredes tapando), agora 45 W com a sombra ligada
LUZ_PORTA = 120.0       # 2c: 45 W deixava a madeira atrás dos dedos escura
LUZ_CABECA = 320.0      # 5a: o fogo pela fresta na cabeça do 25 (só a criatura recebe; a pele quase preta pede muito: 90 W mal lia)


def _tremula(f):
    """O tremer da chama (1 em média): mais forte quando ela está morrendo (a chama engasga)."""
    i = _curva(INTENSIDADE, f)
    amp = 0.2 if i > 0.5 else 0.34
    return max(0.25, 1.0 + amp * _ruido(f, 1.3) + 0.12 * _ruido(f * 2.3, 7.1))


def _luz_ponto(col, nome, cor, tam):
    bpy = _bpy()
    ld = bpy.data.lights.new(nome, "POINT")
    ld.color, ld.shadow_soft_size = cor, tam
    ob = bpy.data.objects.new(nome, ld)
    col.objects.link(ob)
    return ob, ld


def _tremula2(f):
    """O tremer da 2ª língua da chama: outro ruído, mais rápido (as duas luzes não pulsam juntas)."""
    i = _curva(INTENSIDADE, f)
    amp = 0.28 if i > 0.5 else 0.42
    return max(0.15, 1.0 + amp * _ruido(f * 1.7, 11.3) + 0.15 * _ruido(f * 3.1, 2.9))


def _ligar_luz(luz_ob, objetos, nome, sombra=False):
    """O light linking (Cycles): a luz só acende os objetos da lista (o resto da sala continua escuro); sem a API, vale para todos.
    'sombra' = o shadow linking também: só os objetos da lista fazem sombra dessa luz (as paredes não a tapam)."""
    bpy = _bpy()
    cl = bpy.data.collections.new(nome)
    vistos = set()
    for o in objetos:
        if o is not None and o.name not in vistos and o.type != "LIGHT":
            cl.objects.link(o)
            vistos.add(o.name)
    try:
        luz_ob.light_linking.receiver_collection = cl
        if sombra:
            luz_ob.light_linking.blocker_collection = cl
        print("LIGACAO", nome, len(vistos), "objetos", flush=True)
        return True
    except Exception as e:  # noqa: BLE001
        print("LIGACAO falhou", nome, e, flush=True)
        return False


def fogo(col):
    """A fogueira (refeita no lote 2c, 23/10/2026): a cinza, 44 brasas no meio da lenha, a chama em volume maior e mais alta (a cor do
    corpo negro), o fio de fumaça, as fagulhas e TRÊS luzes que tremulam e se mexem (as duas línguas da chama e as brasas).
    ⛑ 2c: com 600 W a 18 cm do chão o piso estourava e a sala inteira ficava acesa como de dia; a luz agora soma ~190 W x a
    intensidade (~115 W no máximo), dentro da tenda (a lenha faz as sombras), e a chama brilha mais que o chão que ela ilumina."""
    bpy = _bpy()
    import random
    rng = random.Random(4)
    fx, fy, fz = b(FOGO)
    cinza = caixa("DD_fogo_cinza", (0.56, 0.5, 0.012), col, mat_simples("DD_cinza", (0.13, 0.125, 0.12), 0.95))
    cinza.location = (fx, fy, fz + 0.006)
    lista = []
    for _ in range(44):
        s = rng.uniform(0.012, 0.04)
        r, a = 0.17 * math.sqrt(rng.random()), rng.uniform(0, 2 * math.pi)
        lista.append(((r * math.cos(a), r * math.sin(a), 0.012 + s * 0.35 + rng.uniform(0, 0.02 * (1 - r / 0.17))),
                      (s, s * rng.uniform(0.8, 1.6), s * 0.7)))
    brasas = caixas("DD_fogo_brasas", lista, col, mat_brasas())
    brasas.location = (fx, fy, fz)
    _prop(brasas, "dd_brasa", [(940, 0.0), (952, 0.0), (968, 0.8), (997, 1.0), (998, 0.8), (1240, 0.62)], passo=3, f_ini=940, f_fim=1240)
    # a chama (o cubo de -0,5 a 0,5 e 0 a 1, escalado): mais larga e mais alta que a da 2b
    mc, rz_c = mat_chama()
    ch = caixa("DD_fogo_chama", (1.0, 1.0, 1.0), col, mc, base=True)
    ch.location = (fx, fy, fz + 0.03)
    ch.scale = (0.44, 0.44, 0.8)
    mf, rz_f = mat_fumaca()
    fu = caixa("DD_fogo_fumaca", (1.0, 1.0, 1.0), col, mf, base=True)
    fu.location = (fx + 0.02, fy, fz + 0.5)
    fu.scale = (0.6, 0.6, 2.4)
    # as três luzes (a cor ~ o corpo negro visto com o balanço de branco de tungstênio)
    luz, lc = _luz_ponto(col, "DD_fogo_luz", (1.0, 0.40, 0.11), 0.10)        # a língua maior (~1.900 K)
    luz2, lc2 = _luz_ponto(col, "DD_fogo_luz_2", (1.0, 0.33, 0.07), 0.08)    # a menor, de lado (~1.700 K)
    luzb, lb = _luz_ponto(col, "DD_brasa_luz", (1.0, 0.21, 0.03), 0.2)       # as brasas (~1.400 K)
    luzb.location = (fx, fy, fz + 0.07)
    for f in range(940, 1241):
        i = _curva(INTENSIDADE, f)
        t, t2 = _tremula(f), _tremula2(f)
        ch["dd_fogo"] = i * (0.6 * t + 0.4 * t2)
        ch.keyframe_insert('["dd_fogo"]', frame=f)
        lc.energy = 125.0 * i * t
        lc.keyframe_insert("energy", frame=f)
        lc2.energy = 65.0 * i * t2
        lc2.keyframe_insert("energy", frame=f)
        lb.energy = 16.0 * min(1.0, i * 1.6 + (0.3 if f > 960 else 0.0)) * (0.9 + 0.1 * t)
        lb.keyframe_insert("energy", frame=f)
        luz.location = (fx + 0.025 * _ruido(f, 2.2), fy + 0.025 * _ruido(f, 5.5), fz + 0.22 + 0.08 * i + 0.02 * _ruido(f, 3.3))
        luz.keyframe_insert("location", frame=f)
        luz2.location = (fx + 0.06 + 0.03 * _ruido(f * 1.4, 8.1), fy - 0.04 + 0.03 * _ruido(f * 1.4, 9.7),
                         fz + 0.15 + 0.03 * _ruido(f, 6.6))
        luz2.keyframe_insert("location", frame=f)
    _prop(fu, "dd_fumaca", [(940, 0.0), (956, 0.0), (975, 0.5), (997, 0.55), (998, 0.8), (1240, 0.9)], passo=4, f_ini=940, f_fim=1240)
    # o ruído sobe: o W e o lugar do mapa andam com o tempo (chave linear, duas pontas)
    for rz, vel in ((rz_c, 1.8), (rz_f, 0.35)):
        for f in (780, 1240):
            rz.inputs["W"].default_value = vel * f / FPS
            rz.inputs["W"].keyframe_insert("default_value", frame=f)
    for m, (nome_mp, vel) in ((mc, ("chama", 1.9)), (mf, ("fumaca", 0.45))):
        mpn = next(n for n in m.node_tree.nodes if n.bl_idname == "ShaderNodeMapping")
        for f in (780, 1240):
            mpn.inputs["Location"].default_value = (0.0, 0.0, -vel * f / FPS)
            mpn.inputs["Location"].keyframe_insert("default_value", frame=f)
    for m in (mc, mf):
        _linear(m.node_tree)
    # nada da fogueira existe antes de ele acender (o 20 e o começo do 21 mostram o chão limpo)
    _chave_vis(cinza, [(958, 1240)])
    _chave_vis(brasas, [(952, 1240)])
    _chave_vis(ch, [(949, 1240)])
    _chave_vis(fu, [(955, 1240)])
    fagulhas(col)
    return luz, ch


def fagulhas(col, n=12):
    """As fagulhas: grãos de emissão que sobem da fogueira de vez em quando (mais com o fogo forte), cada grão em várias vidas de 14 a
    30 quadros; o lugar e o brilho (dd_fagulha) por chave a cada quadro; o borrão de movimento faz o risco."""
    import random
    rng = random.Random(17)
    fx, fy, fz = b(FOGO)
    m, nt = _mat("DD_fagulha")
    out = _no(nt, "ShaderNodeOutputMaterial", 400, 0)
    em = _no(nt, "ShaderNodeEmission", 150, 0)
    em.inputs["Color"].default_value = (1.0, 0.42, 0.1, 1)
    at = _attr(nt, "dd_fagulha", -200, -100)
    mu = _no(nt, "ShaderNodeMath", 0, -100, operation="MULTIPLY")
    mu.inputs[1].default_value = 140.0
    nt.links.new(at.outputs["Fac"], mu.inputs[0])
    nt.links.new(mu.outputs[0], em.inputs["Strength"])
    nt.links.new(em.outputs[0], out.inputs["Surface"])
    for k in range(n):
        ob = caixa(f"DD_fagulha_{k}", (0.005, 0.005, 0.005), col, m)
        ob["dd_fagulha"] = 0.0
        faixas, f = [], 952 + rng.randint(0, 40)
        while f < 1230:
            i = _curva(INTENSIDADE, f)
            vida = rng.randint(14, 30)
            if rng.random() < 0.3 + i:
                fim = min(1240, f + vida)
                faixas.append((f, fim))
                p = [fx + rng.uniform(-0.08, 0.08), fy + rng.uniform(-0.08, 0.08), fz + rng.uniform(0.2, 0.38)]
                v, forca, sem = rng.uniform(0.022, 0.045), rng.uniform(0.6, 1.0), rng.uniform(0, 50)
                for g in range(f - 1, fim + 1):
                    u = max(0.0, (g - f) / vida)
                    if g > f:
                        p[0] += 0.006 * _ruido(g * 0.7, sem)
                        p[1] += 0.006 * _ruido(g * 0.7, sem + 9)
                        p[2] += v * (1.0 - 0.5 * u)
                    ob.location = p
                    ob.keyframe_insert("location", frame=g)
                    ob["dd_fagulha"] = forca * (1 - u) ** 1.5 * (0.75 + 0.25 * _ruido(g * 2.1, sem + 3)) * (0.5 + i)
                    ob.keyframe_insert('["dd_fagulha"]', frame=g)
            f += vida + rng.randint(6, 34) + int(40 * max(0.0, 0.6 - i))
        if faixas:
            _chave_vis(ob, faixas, f_ini=940)
        else:
            ob.hide_render = True


def _curvas(ad):
    if not ad or not ad.action:
        return []
    act = ad.action
    try:
        return list(act.fcurves)
    except AttributeError:
        out = []
        for layer in act.layers:
            for strip in layer.strips:
                for bag in strip.channelbags:
                    out += list(bag.fcurves)
        return out


def _linear(dono):
    for fc in _curvas(dono.animation_data):
        for kp in fc.keyframe_points:
            kp.interpolation = "LINEAR"


# ======================================================================================== o soldado, a criatura e a mão
def soldado(col):
    """O soldado sentado de costas para a parede, olhando para o leste; escondido na 1ª pessoa (20 e 21). As pálpebras (cinema: o
    rosto do soldado tem os olhos pintados) fecham no 22 e abrem com o rangido; ele vira a cabeça para a porta no 23."""
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import soldado as SD
    from mathutils import Matrix, Vector
    arm = SD.criar(col)
    arm.location = b(SOLDADO)
    arm.rotation_euler = (0, 0, math.radians(90))
    SD.itens(arm, lanterna=False, pe_de_cabra=False)
    # as pálpebras: duas lâminas da cor da pele na frente dos olhos (a linha 4 do rosto: z 27 a 28 pixels; x de 1 a 3 de cada lado)
    PX = SD.PX
    lista = [((-2.0 * PX, -4.04 * PX, 27.5 * PX), (2.0 * PX, 0.08 * PX, 1.05 * PX)), ((2.0 * PX, -4.04 * PX, 27.5 * PX), (2.0 * PX, 0.08 * PX, 1.05 * PX))]
    pal = caixas("DD_soldado_palpebras", lista, col, mat_simples("DD_palpebra", (0.24, 0.12, 0.065), 0.6))
    pal.parent = arm
    pal.vertex_groups.new(name="cabeca").add(list(range(16)), 1.0, "REPLACE")
    pal.modifiers.new("Esqueleto", "ARMATURE").object = arm
    _chave_vis(pal, [(1036, 1079)])
    # a lanterna no chão, ao lado do quadril direito (desligada; ele a pega no plano 26)
    item = bpy.data.objects.get(arm.get("dd_lanterna", ""))
    if item:
        lc = bpy.data.objects.new("DD_lanterna_chao", item.data)
        col.objects.link(lc)
        cs = [Vector(c) for c in item.bound_box]
        meio = sum(cs, Vector()) / 8
        lc.matrix_world = Matrix.Translation(Vector(b((SOLDADO[0] + 0.22, 69.035, SOLDADO[2] + 0.38)))) @ \
            Matrix.Rotation(math.radians(90), 4, "Y") @ Matrix.Rotation(math.radians(25), 4, "X") @ Matrix.Translation(-meio)
        _chave_vis(lc, [(998, 1240)])
    # a animação: sentado e cansado; cochila (a cabeça cai) e fecha os olhos; o rangido o acorda; vira a cabeça para a porta
    import copy
    sentado = copy.deepcopy(SD.POSES["sentado"])
    cochilo = dict(sentado, cabeca=(24, 0, -5), tronco=(-6, 0, 0))
    acorda = dict(sentado, cabeca=(8, 0, 4))
    olha = copy.deepcopy(SD.POSES["olha_esquerda"])
    olha["cabeca"] = (2, 0, 74)
    arm.animation_data_create()
    act = bpy.data.actions.new("fogueira_soldado")
    arm.animation_data.action = act
    for f, p in ((998, sentado), (1028, sentado), (1050, cochilo), (1080, cochilo), (1086, acorda), (1100, acorda), (1128, olha),
                 (1240, olha)):
        SD.pose(arm, p, f)
    _chave_vis(bpy.data.objects[arm["dd_corpo"]], [(998, 1240)])
    return arm


ESPREITA = {"quadril_loc": (0, 2, -11), "quadril": (20, 0, 0), "tronco_a": (28, -8, 0), "tronco_b": (22, 26, 18),
            "pescoco_a": (-8, 0, 0), "pescoco_b": (18, -18, 10), "cabeca": (12, 125, -25), "mandibula": (32, 0, 0),
            "braco_b_e_1": (0, -100, 0), "braco_b_d_1": (0, 100, 0), "broto_1": (0, -40, 25), "broto_2": (0, -30, 20),
            "alvos": {"a_e": (9, 2, 10), "a_d": (-9, 3, 8), "b_e": (13, 4, 12), "b_d": (-13, 5, 10), "pe_e": (4, 2, 1.2), "pe_d": (-4, 3, 1.2)}}


def criatura(col, cam25, folha):
    """A criatura (só a forma da cabeça girada na fresta, no plano 25) e a mão do close (presa à folha da porta, dos planos 24 e 25)."""
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import criatura as CR
    from mathutils import Vector
    arm = CR.criar(col)
    CR.acoes(arm)
    CR.forma(arm, "b")
    corpo = bpy.data.objects[arm["dd_corpo"]]
    corpo.data.materials[0] = CR.material_umido()
    # a mão: no espaço da folha (o X da dobradiça para a borda, o Y para a sala), girada 180 graus em X (as costas da mão para o escuro)
    mao = CR.criar_mao(col)
    mao.parent = folha.parent
    QX = CR.QX
    borda = 0.012 + LARG_FOLHA
    mao.location = (borda - CR.PORTA["borda_x"] * QX, -ESP_FOLHA + CR.PORTA["fora_y"] * QX, 1.30)
    mao.rotation_euler = (math.pi, 0, 0)
    CR.acao_mao(mao, inicio=1162, nome="fogueira_mao_agarra")
    mao.animation_data.action = bpy.data.actions["fogueira_mao_agarra"]
    act = mao.animation_data.action
    if getattr(act, "slots", None) and len(act.slots) and mao.animation_data.action_slot is None:
        mao.animation_data.action_slot = act.slots[0]
    for ob in [mao] + list(mao.children):
        _chave_vis(ob, [(1162, 1240)])
    # o corpo: na escada, atrás da fresta, a cabeça na linha da câmera do plano 25, uns 40 cm atrás da borda
    CR.pose(arm, ESPREITA)
    bpy.context.view_layer.update()
    return arm, mao


def posicionar_cabeca(arm, cam_pos, borda_mundo, alto=1.48, atras=0.28, alvo_fixo=None):
    """Põe a raiz da criatura para a cabeça ficar na linha câmera-fresta, 'atras' metros depois da fresta, virada para a câmera (ou
    no 'alvo_fixo', no Blender)."""
    bpy = _bpy()
    from mathutils import Vector
    c = Vector(cam_pos)
    g = Vector(borda_mundo)
    g.z = b((0, 69.0 + alto, 0))[2]
    d = (g - c).normalized()
    alvo = Vector(alvo_fixo) if alvo_fixo is not None else g + d * atras
    d = (alvo - c).normalized()
    arm.rotation_euler = (0, 0, math.atan2(-d.x, d.y))
    for _ in range(3):
        bpy.context.view_layer.update()
        cab = arm.matrix_world @ arm.pose.bones["cabeca"].head
        arm.location = arm.location + (alvo - cab)
    bpy.context.view_layer.update()
    return alvo


# ======================================================================================== as câmeras
def _camera(col, nome, lente):
    bpy = _bpy()
    cd = bpy.data.cameras.new(nome)
    cd.sensor_fit = "VERTICAL"
    cd.lens_unit = "MILLIMETERS"
    cd.sensor_height = 36.0
    cd.lens = lente
    cd.clip_start = 0.02
    cd.clip_end = 300
    cam = bpy.data.objects.new(nome, cd)
    col.objects.link(cam)
    cam.rotation_mode = "XYZ"
    return cam


def trilha(cam, chaves, tremor=0.0, semente=1, passo_olho=None):
    """A câmera pelos quadros: chaves [(quadro, olho no jogo, alvo no jogo)], suave entre elas; o tremor da mão (graus); o balanço
    do passo (passo_olho = (quadros por passo, metros))."""
    from mathutils import Vector
    f0, f1 = chaves[0][0], chaves[-1][0]
    ant = None
    for f in range(f0, f1 + 1):
        olho = [_curva([(k[0], k[1][i]) for k in chaves], f) for i in range(3)]
        alvo = [_curva([(k[0], k[2][i]) for k in chaves], f) for i in range(3)]
        if passo_olho:
            n, m = passo_olho
            olho[1] += m * abs(math.sin(math.pi * f / n))
        pb, ab = Vector(b(olho)), Vector(b(alvo))
        e = (ab - pb).to_track_quat("-Z", "Y").to_euler("XYZ", ant) if ant else (ab - pb).to_track_quat("-Z", "Y").to_euler("XYZ")
        ant = e.copy()
        tr = math.radians(tremor)
        cam.location = pb
        cam.rotation_euler = (e.x + tr * _ruido(f, semente), e.y + 0.4 * tr * _ruido(f, semente + 2), e.z + tr * _ruido(f, semente + 4))
        cam.keyframe_insert("location", frame=f)
        cam.keyframe_insert("rotation_euler", frame=f)


def primeira_pessoa(col, cam, nome, faixa):
    """O braço do soldado (lab/video/braco.py), a lanterna presa à câmera (na mão esquerda, fora do quadro) e a poeira presa à câmera,
    que o feixe atravessa; tudo só na faixa do plano."""
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import braco as BR
    br = BR.criar(cam, nome=f"DD_braco_{nome}")
    ld = bpy.data.lights.new(f"DD_lanterna_{nome}", "SPOT")
    # ⛑ 23/10/2026: com 380 W e o cone de 46 graus o feixe estourava num disco branco de borda dura
    ld.energy, ld.spot_size, ld.spot_blend, ld.shadow_soft_size = 150.0, math.radians(70), 0.8, 0.02
    ld.color = (1.0, 0.93, 0.82)
    lt = bpy.data.objects.new(f"DD_lanterna_{nome}", ld)
    col.objects.link(lt)
    lt.parent = cam
    lt.location = (-0.15, -0.17, -0.05)
    lt.rotation_euler = (math.radians(3), math.radians(-5), 0)
    po = caixa(f"DD_poeira_{nome}", (3.2, 3.2, 7.0), col, mat_poeira(f"DD_poeira_{nome}", 0.03))
    po.parent = cam
    po.location = (0, 0, -3.6)
    po.display_type = "BOUNDS"
    return br, lt, po


def _marcar(sc, nome, f, cam):
    m = sc.timeline_markers.new(nome, frame=f)
    m.camera = cam


# ======================================================================================== o motor de cada plano
def motor(sc, tipo, por_cento=100, amostras=None):
    """As opções de render: 'eevee' = o EEVEE no máximo (128 amostras, os raios em resolução cheia, o volume em células de 2 com 128
    amostras); 'cycles' = o Cycles pelo processador (128 amostras, as adaptativas, o redutor de ruído OIDN, os rebotes de interior)."""
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import blender_cena as BC
    if tipo == "eevee":
        BC.qualidade(sc, 1080, 1920, amostras=amostras or 128, por_cento=por_cento)
        ee = sc.eevee
        ee.volumetric_tile_size = "2"
        ee.volumetric_samples = 128
        ee.volumetric_start = 0.05
        ee.volumetric_end = 40.0
        for k, v in (("volumetric_sample_distribution", 0.85), ("shadow_ray_count", 2), ("shadow_step_count", 8),
                     ("use_volumetric_shadows", True), ("fast_gi_resolution", "1")):
            try:
                setattr(ee, k, v)
            except Exception:  # noqa: BLE001
                pass
    else:
        try:
            bpy.context.preferences.addons["cycles"].preferences.compute_device_type = "NONE"
        except Exception:  # noqa: BLE001
            pass
        sc.render.engine = "CYCLES"
        cy = sc.cycles
        cy.device = "CPU"
        cy.samples = amostras or 128
        cy.use_adaptive_sampling = True
        cy.adaptive_threshold = 0.02
        cy.use_denoising = True
        try:
            cy.denoiser = "OPENIMAGEDENOISE"
        except Exception:  # noqa: BLE001
            pass
        cy.max_bounces, cy.diffuse_bounces, cy.glossy_bounces = 8, 4, 4
        cy.transmission_bounces, cy.volume_bounces, cy.transparent_max_bounces = 4, 1, 8
        cy.sample_clamp_indirect = 8.0
        cy.caustics_reflective = cy.caustics_refractive = False
        cy.blur_glossy = 1.0
        sc.render.resolution_x, sc.render.resolution_y = 1080, 1920
        sc.render.resolution_percentage = por_cento
    sc.render.use_motion_blur = True
    sc.render.motion_blur_shutter = 0.5


def plano_do_quadro(sc, f):
    planos = json.loads(sc["dd_planos"])
    for n, (a, c) in planos.items():
        if a <= f <= c:
            return int(n)
    return None


# ======================================================================================== a montagem
def montar(salvar=True):
    bpy = _bpy()
    sys.path.insert(0, AQUI)
    import blender_mundo as BM
    from mathutils import Vector
    sc = bpy.context.scene
    sc.name = "DD_fogueira"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = FPS
    res = BM.carregar(NPZ, colecao="escritorio", centro=CENTRO)
    col = bpy.data.collections.new("DD_fogueira")
    sc.collection.children.link(col)
    # o mundo: a noite sem lua quase preta; o luar azul fraquíssimo entra pelas janelas do norte
    w = bpy.data.worlds.new("DD_noite")
    w.use_nodes = True
    bg = next(n for n in w.node_tree.nodes if n.bl_idname == "ShaderNodeBackground")
    bg.inputs[0].default_value = (0.010, 0.013, 0.022, 1)
    bg.inputs[1].default_value = 0.35
    sc.world = w
    ll = bpy.data.lights.new("DD_lua", "SUN")
    ll.energy, ll.color, ll.angle = 0.045, (0.55, 0.65, 1.0), math.radians(0.6)
    lua = bpy.data.objects.new("DD_lua", ll)
    col.objects.link(lua)
    lua.rotation_euler = Vector((0.25, -0.86, -0.45)).to_track_quat("-Z", "Y").to_euler()
    # o ar da sala (a poeira fina que a luz do fogo e o feixe pegam)
    ar = caixa("DD_ar", (9.0, 9.0, 3.0), col, mat_poeira("DD_ar", 0.006, 0.3, (0.82, 0.78, 0.72)))
    ar.location = (b(FOGO)[0] - 1.0, b(FOGO)[1] + 1.0, b(FOGO)[2] + 1.5)
    ar.display_type = "BOUNDS"
    _chave_vis(ar, [quadros(20), quadros(21)])          # no Cycles (22 a 25) o ar fino vira manchas e pesa: fica a fumaça
    dob, folha = porta(col)
    pecas = cadeira_e_lenha(col)
    animar_cadeira(pecas)
    luz_fogo, chama = fogo(col)
    sold = soldado(col)
    # ---------------------------------------------------------------- as câmeras e os planos
    f20, f21, f22, f23, f24, f25 = (quadros(n) for n in range(20, 26))
    cam20 = _camera(col, "DD_cam_p20", 24)
    trilha(cam20, [(f20[0], (-2750.6, 66.62, -4609.5), (-2746.0, 68.2, -4609.6)),
                   (f20[0] + 12, (-2749.3, 66.62, -4609.5), (-2745.6, 69.3, -4609.6)),
                   (f20[0] + 50, (-2745.2, 70.62, -4609.5), (-2743.2, 70.2, -4608.9)),
                   (f20[0] + 56, (-2744.6, 70.62, -4609.15), (-2743.0, 70.05, -4608.55)),
                   (f20[0] + 63, (-2744.45, 70.6, -4609.0), (-2743.0, 70.0, -4608.5)),
                   (f20[0] + 72, (-2744.0, 70.62, -4608.75), (-2740.5, 69.6, -4607.6)),
                   (f20[1], (-2743.55, 70.62, -4608.6), (-2738.6, 69.3, -4605.8))], tremor=0.35, semente=2, passo_olho=(11, 0.035))
    _marcar(sc, "p20_escada", f20[0], cam20)
    cam21 = _camera(col, "DD_cam_p21", 24)
    fxj, fzj = FOGO[0], FOGO[2]
    trilha(cam21, [(f21[0], (-2742.5, 70.62, -4608.75), (-2740.9, 69.55, -4608.2)),
                   (f21[0] + 12, (-2742.1, 70.58, -4608.55), (-2740.9, 69.5, -4608.2)),
                   (f21[0] + 24, (-2742.45, 70.2, -4608.2), (fxj, 69.05, fzj)),
                   (f21[0] + 42, (-2742.55, 69.95, -4607.85), (fxj, 69.1, fzj)),
                   (f21[0] + 70, (-2742.55, 69.95, -4607.6), (fxj, 69.35, fzj)),
                   (f21[0] + 82, (-2742.56, 69.85, -4607.35), (fxj, 69.4, fzj)),
                   (f21[1], (-2742.58, 70.0, -4607.0), (-2740.8, 69.55, -4608.3))], tremor=0.25, semente=5)
    # ⛑ 23/10/2026: o fim antigo virava da fogueira para a sala em 16 quadros (o borrão de movimento apagava o quadro); agora ele fica
    # olhando o fogo pegar e vira só ~9 graus até o fim
    _marcar(sc, "p21_fogueira", f21[0], cam21)
    import braco as BR
    br20, lt20, po20 = primeira_pessoa(col, cam20, "p20", f20)
    BR.animar(br20, [(f20[0], "fora"), (f20[0] + 52, "fora"), (f20[0] + 57, "recuo"), (f20[0] + 61, "golpe"), (f20[0] + 67, "soltar"),
                     (f20[1], "fora")])
    br21, lt21, po21 = primeira_pessoa(col, cam21, "p21", f21)
    BR.animar(br21, [(f21[0], "fora"), (f21[0] + 7, "recuo"), (f21[0] + 14, "golpe"), (f21[0] + 19, "soltar"), (f21[0] + 26, "alcancar"),
                     (f21[0] + 33, "puxar"), (f21[0] + 40, "alcancar"), (f21[0] + 46, "segurar"), (f21[0] + 60, "segurar"),
                     (f21[0] + 68, "puxar"), (f21[0] + 78, "soltar"), (f21[1], "soltar")])
    for ob in (br20, lt20, po20):
        _chave_vis(ob, [f20])
    for ob in (br21, lt21):
        _chave_vis(ob, [f21])
    _chave_vis(po21, [(f21[0], 968)])                   # a poeira presa à câmera só com a lanterna acesa
    # a lanterna desliga no 968 (o clique: o fogo pegou), com uma piscada antes
    ld21 = lt21.data
    # ⛑ 2c (23/10/2026): com 150 W apontada para o chão a 1 m o piso do 21 estourava de branco: 70 W no 21; desliga no 968 (a bateria
    # é a moeda deste mundo) e fica apagada até o fim da cena (a do chão, no 22 a 25, não tem luz)
    for f, e in ((f21[0], 70.0), (962, 70.0), (964, 12.0), (965, 70.0), (967, 70.0), (968, 0.0)):
        ld21.energy = e
        ld21.keyframe_insert("energy", frame=f)
    for fc in _curvas(ld21.animation_data):
        for kp in fc.keyframe_points:
            kp.interpolation = "CONSTANT"
    # o isqueiro na mão (21: do 932 ao 962), a chama dele e a luzinha
    isq = caixas("DD_isqueiro", [((0, 0, 0), (0.038, 0.014, 0.055)), ((0, 0, 0.034), (0.038, 0.014, 0.013))], col,
                 mat_simples("DD_isqueiro_metal", (0.55, 0.53, 0.5), 0.3, 1.0))
    isq.parent = br21
    isq.location = (0.0, 0.0, -0.80)
    isq.scale = (2.0, 2.0, 2.0)
    cham_i = caixa("DD_isqueiro_chama", (0.012, 0.012, 0.03), col, mat_simples("DD_isqueiro_fogo", (1, 0.6, 0.2), 0.5, 0, (1.0, 0.55, 0.15), 30.0))
    cham_i.parent = isq
    cham_i.location = (0.006, 0, 0.058)
    li = bpy.data.lights.new("DD_isqueiro_luz", "POINT")
    li.energy, li.color, li.shadow_soft_size = 4.0, (1.0, 0.55, 0.18), 0.01
    lio = bpy.data.objects.new("DD_isqueiro_luz", li)
    col.objects.link(lio)
    lio.parent = cham_i
    _chave_vis(isq, [(932, 962)])
    _chave_vis(cham_i, [(940, 960)])
    _chave_vis(lio, [(940, 960)])
    # a porta: fechada; ele a empurra no 20; fechada de novo (fora do quadro) no 21; abre sozinha no 23; a mão a abre mais no 24 e 25
    abrir_porta(dob, [(780, 0.0), (f20[0] + 58, 0.0), (f20[0] + 64, 70.0), (f20[0] + 72, 84.0), (940, 84.0), (958, 0.0), (1066, 0.0),
                      (1090, 3.0), (1100, 3.5), (1135, 14.0), (1150, 17.5), (1165, 22.0), (1189, 24.0), (1227, 26.5), (1240, 26.5)])
    # os planos de cinema (o Cycles)
    cam22 = _camera(col, "DD_cam_p22", 28)
    trilha(cam22, [(f22[0], (-2739.75, 69.4, -4609.35), (-2742.55, 69.8, -4607.65)),
                   (f22[1], (-2739.78, 69.4, -4609.33), (-2742.55, 69.8, -4607.65))], tremor=0.05, semente=8)
    _marcar(sc, "p22_aberta", f22[0], cam22)
    cam23 = _camera(col, "DD_cam_p23", 40)
    rosto, fresta = (-2742.42, 70.0, -4607.0), (-2742.85, 70.15, -4608.15)
    trilha(cam23, [(f23[0], (-2741.2, 70.05, -4608.3), rosto), (1088, (-2741.2, 70.05, -4608.3), rosto),
                   (1140, (-2741.25, 70.07, -4608.3), fresta), (f23[1], (-2741.28, 70.07, -4608.31), fresta)], tremor=0.06, semente=9)
    cam24 = _camera(col, "DD_cam_p24", 50)
    trilha(cam24, [(f24[0], (-2741.15, 69.95, -4607.75), (-2742.62, 70.3, -4608.12)),
                   (f24[1], (-2741.16, 69.95, -4607.75), (-2742.62, 70.3, -4608.12))], tremor=0.04, semente=10)
    cam25 = _camera(col, "DD_cam_p25", 65)
    # ⛑ 5a (23/10/2026): de (-2741,5; -4608,15) a câmera olhava a fresta DE QUINA (a borda e a ombreira quase na mesma linha: uma tira de
    # 16 cm); 20 cm para o sul (o lado do fogo) a fresta abre uma janela de ~0,5 m para dentro da escada, à esquerda da borda com a mão
    # e mais perto e mais alta (o olho em 70,35), mirando ENTRE a mão (embaixo) e a cabeça (em cima, na fresta acima da mão)
    trilha(cam25, [(f25[0], (-2741.75, 70.35, -4607.95), (-2742.9, 70.45, -4608.15)),
                   (f25[1], (-2741.79, 70.35, -4607.96), (-2742.9, 70.45, -4608.15))], tremor=0.04, semente=11)
    for n, cam in ((22, cam22), (23, cam23), (24, cam24), (25, cam25)):
        if n != 22:
            _marcar(sc, f"p{n}_{'rosto_porta' if n == 23 else 'mao'}", quadros(n)[0], cam)
    # a criatura e a mão
    cr, mao = criatura(col, cam25, folha)
    sc.frame_set(f25[0] + 10)
    borda = folha.matrix_world @ Vector((LARG_FOLHA + 0.012, 0.0, 1.45))
    jamb = Vector(b((PAREDE_X, 70.45, -4608.0)))
    # ⛑ 5a (23/10/2026): com atras = 0,28 a cabeça ficava a 6,5 cm da ombreira (metade dentro da parede) e a contraluz caía dentro do
    # bloco da parede; mais funda (1,35 m) o corpo enchia a janela inteira e nenhuma borda aparecia. A cabeça fica NA fresta, dentro do
    # vão da parede, onde a câmera nova vê (z -4608,35 a -4608,02 em x -2743,5) E onde a luz do fogo passa pela fresta (z -4608,9 a
    # -4608,17), ACIMA da mão (1,30 m) e abaixo da verga do vão (y 71): o ponto (-2743,5; 70,75; -4608,2)
    cab = posicionar_cabeca(cr, cam25.matrix_world.translation.copy(), (borda + jamb) / 2,
                            alvo_fixo=Vector(b((-2743.5, 70.75, -4608.2))))
    for ob in [cr] + list(cr.children):
        _chave_vis(ob, [f25])
    # a contraluz da cabeça (cinema): uma luz fria e fraca na escada, atrás dela, só no 25, para a forma girada recortar no escuro
    # ⛑ 2c (23/10/2026): a contraluz fria (4 W, sem ligação) acendia a escada e a cabeça mal aparecia. Agora são duas luzes de cinema
    # MOTIVADAS pelo fogo e LIGADAS só ao que precisam (o light linking do Cycles; o resto da sala continua escuro):
    # (a) o contorno quente da cabeça no 25: atrás dela (vista da câmera), puxada para o lado do fogo e para cima;
    # (b) o fogo na borda da porta, do 23 ao 25: um spot do lugar da chama, à altura da ponta dela, na face da folha onde a mão agarra
    #     (a madeira quente atrás dos dedos pretos faz a silhueta; o brilho úmido dos nós e das unhas)
    from mathutils import Vector as _V
    dcam = (cab - cam25.matrix_world.translation).normalized()
    dh = _V((dcam.x, dcam.y, 0.0)).normalized()
    lado = _V(b(FOGO)) - cab
    lado.z = 0.0
    lado = (lado - dh * lado.dot(dh)).normalized()
    lcl = bpy.data.lights.new("DD_contraluz", "POINT")
    lcl.color, lcl.shadow_soft_size = (1.0, 0.42, 0.12), 0.12
    clo = bpy.data.objects.new("DD_contraluz", lcl)
    col.objects.link(clo)
    # ⛑ 5a (23/10/2026): atrás da cabeça e para o lado de DENTRO da fresta (a borda da cabeça que encosta na mão) e mais alta; a
    # sombra ligada só à criatura (as paredes do núcleo tapavam a luz)
    clo.location = cab + dcam * 0.45 - lado * 0.28 + _V((0, 0, 0.32))
    _ligar_luz(clo, list(cr.children), "DD_liga_contraluz", sombra=True)
    _chave_vis(clo, [f25])
    sp = bpy.data.lights.new("DD_fogo_na_porta", "SPOT")
    sp.color, sp.shadow_soft_size, sp.spot_size, sp.spot_blend = (1.0, 0.42, 0.13), 0.22, math.radians(38), 0.7
    spo = bpy.data.objects.new("DD_fogo_na_porta", sp)
    col.objects.link(spo)
    sc.frame_set(1185)
    alvo_p = dob.matrix_world @ _V((0.012 + LARG_FOLHA - 0.05, 0.0, 1.30))
    spo.location = _V(b(FOGO)) + _V((0, 0, 0.55))
    spo.rotation_euler = (alvo_p - spo.location).to_track_quat("-Z", "Y").to_euler()
    _ligar_luz(spo, [folha, bpy.data.objects.get("DD_batente_s")] + list(dob.children) + [mao] + list(mao.children),
               "DD_liga_fogo_na_porta")
    _chave_vis(spo, [f23, f24, f25])
    # (c) ⛑ 5a (23/10/2026): o fogo NA CABEÇA, no 25: o spot do lugar da chama pela fresta até a cabeça, ligado só à criatura e com a
    # sombra ligada só a ela (a ombreira não tapa): o lado da cabeça virado para a câmera pega o brilho úmido da última chama
    sc_ = bpy.data.lights.new("DD_fogo_na_cabeca", "SPOT")
    sc_.color, sc_.shadow_soft_size, sc_.spot_size, sc_.spot_blend = (1.0, 0.45, 0.15), 0.18, math.radians(24), 0.6
    sco = bpy.data.objects.new("DD_fogo_na_cabeca", sc_)
    col.objects.link(sco)
    sco.location = _V(b(FOGO)) + _V((0, 0, 0.6))
    sco.rotation_euler = (cab - sco.location).to_track_quat("-Z", "Y").to_euler()
    _ligar_luz(sco, list(cr.children), "DD_liga_fogo_na_cabeca", sombra=True)
    _chave_vis(sco, [f25])
    for f in range(f23[0], f25[1] + 1):
        lcl.energy = LUZ_CONTORNO * _tremula(f)
        lcl.keyframe_insert("energy", frame=f)
        sc_.energy = LUZ_CABECA * _tremula(f) * _curva(INTENSIDADE, f) / 0.34
        sc_.keyframe_insert("energy", frame=f)
        sp.energy = LUZ_PORTA * _tremula(f) * _curva(INTENSIDADE, f) / 0.34
        sp.keyframe_insert("energy", frame=f)
    # a cabeça na fresta: um tranco no meio do 25
    import criatura as CR
    cr.animation_data_create()
    cr.animation_data.action = bpy.data.actions.new("fogueira_criatura")
    for f, cab_rot in ((f25[0], (12, 125, -25)), (1204, (12, 128, -22)), (1207, (16, 150, -8)), (1209, (14, 146, -10)),
                       (f25[1], (13, 140, -12))):
        CR.pose(cr, dict(ESPREITA, cabeca=cab_rot), f)
    # o desfoque e o foco de cada plano
    def foco(cam, fstop, pts):
        cam.data.dof.use_dof = True
        cam.data.dof.aperture_fstop = fstop
        for f, d in pts:
            cam.data.dof.focus_distance = d
            cam.data.dof.keyframe_insert("focus_distance", frame=f)
    d = lambda c, p: (Vector(b(c)) - Vector(b(p))).length
    foco(cam20, 2.8, [(f20[0], 2.5), (f20[0] + 55, 1.6), (f20[1], 3.5)])
    foco(cam21, 2.8, [(f21[0], 1.6), (f21[0] + 12, 1.6), (f21[0] + 24, 1.05), (f21[0] + 42, 0.85), (f21[0] + 82, 0.95), (f21[1], 1.2)])
    foco(cam22, 2.2, [(f22[0], d((-2739.75, 69.4, -4609.35), (-2742.5, 69.8, -4607.1)))])
    foco(cam23, 1.8, [(f23[0], d((-2741.2, 70.05, -4608.3), rosto)), (1095, d((-2741.2, 70.05, -4608.3), rosto)),
                      (1140, d((-2741.25, 70.07, -4608.3), fresta))])
    # ⛑ 2c: com f/2 os dedos do 24 saíam borrados (preto sobre preto); f/4,5 no 24 (os dedos nítidos), e o 25 com o foco na cabeça
    foco(cam24, 4.5, [(f24[0], d((-2741.15, 69.95, -4607.75), (-2742.62, 70.3, -4608.12)))])
    # ⛑ 5a (23/10/2026): o foco PUXADO da mão para a cabeça no tranco (1207): a mão nítida aperta, depois a forma lá atrás
    d_mao = (Vector(b((-2742.62, 70.3, -4608.12))) - cam25.matrix_world.translation).length
    d_cab = (cab - cam25.matrix_world.translation).length - 0.05
    foco(cam25, 3.2, [(f25[0], d_mao), (1201, d_mao), (1208, d_cab), (f25[1], d_cab)])
    # a exposição: a lanterna nos planos 20 e 21; a fogueira morrendo nos de cinema
    # ⛑ 2c (23/10/2026): com 1,6 nos planos de cinema a sala ficava acesa como de dia; a noite agora é escura (a exposição de cada plano)
    for f, e in ((f20[0], 0.0), (966, 0.0), (1000, EXPO[21]), (f21[1], EXPO[21]), (f22[0], EXPO[22]), (f22[1], EXPO[22]),
                 (f23[0], EXPO[23]), (f23[1], EXPO[23]), (f24[0], EXPO[24]), (f24[1], EXPO[24]), (f25[0], EXPO[25]), (f25[1], EXPO[25])):
        sc.view_settings.exposure = e
        sc.view_settings.keyframe_insert("exposure", frame=f)
    # a cena
    sc.frame_start, sc.frame_end = f20[0], f25[1]
    sc["dd_planos"] = json.dumps({str(n): quadros(n) for n in range(20, 26)})
    sc["dd_motor"] = json.dumps({str(n): MOTOR[n] for n in range(20, 26)})
    sc.camera = cam20
    motor(sc, "eevee")
    sc.render.image_settings.file_format = "PNG"
    sc.render.image_settings.color_mode = "RGB"
    sc.render.filepath = os.path.join(PASTA, "quadros", "fogueira", "f_")
    sc.render.use_overwrite = False
    sc.render.use_placeholder = True
    vis = conferir_visao(sc)
    if salvar:
        os.makedirs(os.path.dirname(BLEND), exist_ok=True)
        bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)
    return sc


def conferir_visao(sc):
    """O raio da câmera de cada plano de cinema até o que o plano precisa mostrar: o que bate antes (um pilar, um móvel) aparece."""
    bpy = _bpy()
    from mathutils import Vector
    out = []
    alvos = {22: [("o rosto", (-2742.42, 70.0, -4607.0)), ("o fogo", (FOGO[0], 69.25, FOGO[2])), ("a porta", (-2742.9, 70.2, -4608.6))],
             23: [("o rosto", (-2742.42, 70.0, -4607.0)), ("a fresta", (-2742.85, 70.15, -4608.15))],
             24: [("a borda", (-2742.62, 70.3, -4608.12))], 25: [("a borda", (-2742.62, 70.3, -4608.12))]}
    for n, lista in alvos.items():
        f = quadros(n)[0] + 5
        sc.frame_set(f)
        cam = bpy.data.objects[f"DD_cam_p{n}"]
        o = cam.matrix_world.translation.copy()
        dg = bpy.context.evaluated_depsgraph_get()
        for nome, p in lista:
            alvo = Vector(b(p))
            dd = alvo - o
            ini, achou = o.copy(), None
            for _ in range(12):
                resta = dd.length - (ini - o).length - 0.05
                if resta <= 0:
                    break
                ok, onde, _n, _i, ob, _m = sc.ray_cast(dg, ini, dd.normalized(), distance=resta)
                if not ok:
                    break
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_fogo_chama", "DD_fogo_fumaca")):
                    ini = onde + dd.normalized() * 0.002
                    continue
                achou = (ob.name, (onde - o).length)
                break
            out.append(f"plano {n}: {nome} a {dd.length:.2f} m: " + (f"BATE em {achou[0]} a {achou[1]:.2f} m" if achou else "livre"))
    return out


# ======================================================================================== conferir, medir e a prova (fora do Blender)
def _rodar_no_blender(*args, blend=None):
    cmd = [BLENDER, "-b"] + ([blend] if blend else ["--factory-startup"]) + ["-P", os.path.abspath(__file__), "--"] + list(args)
    r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    return r.stdout + r.stderr


def render_no_blender(lista, saida_pasta, por_cento, amostras_ee, amostras_cy):
    """Dentro do Blender (o .blend aberto): cada quadro no motor do plano dele, a câmera do marcador."""
    bpy = _bpy()
    sc = bpy.context.scene
    motores = json.loads(sc["dd_motor"])
    os.makedirs(saida_pasta, exist_ok=True)
    sc.render.use_overwrite = True
    sc.render.use_placeholder = False
    for f in lista:
        n = plano_do_quadro(sc, f)
        tipo = motores[str(n)]
        motor(sc, tipo, por_cento=por_cento, amostras=amostras_ee if tipo == "eevee" else amostras_cy)
        sc.frame_set(f)
        marc = [m for m in sc.timeline_markers if m.frame <= f and m.camera]
        sc.camera = max(marc, key=lambda m: m.frame).camera
        sc.render.filepath = os.path.join(saida_pasta, f"q{f}.png")
        t0 = time.time()
        bpy.ops.render.render(write_still=True)
        print(f"QUADRO {f} plano {n} {tipo} {por_cento}% {time.time() - t0:.1f} s", flush=True)


CONFERIR = [840, 885, 909, 975, 994, 1040, 1075, 1150, 1185, 1215]


def conferir(lista=None):
    from PIL import Image, ImageDraw, ImageFont
    lista = lista or CONFERIR
    pasta = os.path.join(PASTA, "conferencia", "fogueira")
    saida = _rodar_no_blender("render", ",".join(str(f) for f in lista), pasta, "25", "16", "24", blend=BLEND)
    print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("QUADRO", "rror", "Traceback", "line "))))
    w, h, topo = 270, 480, 20
    im = Image.new("RGB", (w * len(lista), h + topo), (14, 14, 14))
    d = ImageDraw.Draw(im)
    for i, f in enumerate(lista):
        p = os.path.join(pasta, f"q{f}.png")
        if os.path.exists(p):
            im.paste(Image.open(p).convert("RGB").resize((w, h)), (i * w, topo))
        n = next((k for k, v in TEMPOS.items() if quadros(k)[0] <= f <= quadros(k)[1]), "?")
        d.text((i * w + 4, 3), f"plano {n} · q {f} · {MOTOR.get(n, '')}", fill=(255, 220, 0))
    im.save(os.path.join(PASTA, "conferencia", "fogueira_conferencia.png"))
    print("folha:", os.path.join(PASTA, "conferencia", "fogueira_conferencia.png"))


def medir(plano, quadro):
    pasta = os.path.join(PASTA, "medida")
    saida = _rodar_no_blender("medir", str(plano), str(quadro), pasta, blend=BLEND)
    linhas = [l for l in saida.splitlines() if any(k in l for k in ("MEDIDA", "rror", "Traceback", "line "))]
    print("\n".join(linhas))
    with open(os.path.join(pasta, "fogueira_tempos.txt"), "a", encoding="utf-8") as fh:
        for l in linhas:
            if l.startswith("MEDIDA"):
                fh.write(time.strftime("%d/%m/%Y %H:%M ") + l + "\n")


def medir_no_blender(plano, quadro, pasta):
    bpy = _bpy()
    sc = bpy.context.scene
    tipo = MOTOR[plano]
    motor(sc, tipo, por_cento=100)
    sc.frame_set(quadro)
    marc = [m for m in sc.timeline_markers if m.frame <= quadro and m.camera]
    sc.camera = max(marc, key=lambda m: m.frame).camera
    os.makedirs(pasta, exist_ok=True)
    sc.render.use_overwrite = True
    sc.render.use_placeholder = False
    sc.render.filepath = os.path.join(pasta, f"fogueira_p{plano}_q{quadro}_{tipo}.png")
    t0 = time.time()
    bpy.ops.render.render(write_still=True)
    am = sc.eevee.taa_render_samples if tipo == "eevee" else sc.cycles.samples
    print(f"MEDIDA plano {plano} quadro {quadro} {tipo} {am} amostras {sc.render.resolution_x}x{sc.render.resolution_y}: "
          f"{time.time() - t0:.1f} s ({sc.render.filepath})", flush=True)


def prova():
    """A folha da prova do visual: os dois quadros finais (o 21 no EEVEE e o 24 no Cycles) grandes e um quadro em baixa de cada plano."""
    from PIL import Image, ImageDraw, ImageFont
    med = os.path.join(PASTA, "medida")
    todos = [f for f in os.listdir(med) if f.startswith("fogueira_p") and f.endswith(".png")]
    # o mais novo de cada plano (uma medida refeita substitui a anterior na folha)
    finais = sorted({f.split("_")[1]: f for f in sorted(todos, key=lambda f: os.path.getmtime(os.path.join(med, f)))}.values())
    tempos = {}
    try:
        for l in open(os.path.join(med, "fogueira_tempos.txt"), encoding="utf-8"):
            p = l.split("MEDIDA plano ")[1].split()
            tempos[(p[0], p[2])] = l.split(": ")[-1].split(" (")[0]
    except (OSError, IndexError):
        pass
    conf = os.path.join(PASTA, "conferencia", "fogueira")
    um_por_plano = {20: 885, 21: 975, 22: 1040, 23: 1150, 24: 1185, 25: 1215}
    W = 540 * 2 + 270 * 3
    im = Image.new("RGB", (W, 960 + 70 + 2 * (480 + 24)), (12, 12, 12))
    d = ImageDraw.Draw(im)
    try:
        ft, fp = ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf", 22), ImageFont.truetype(r"C:\Windows\Fonts\arial.ttf", 16)
    except OSError:
        ft = fp = ImageFont.load_default()
    d.text((12, 10), "Trailer 3 · a fogueira (planos 20 a 25) · a prova do visual (23/10/2026)", fill=(255, 220, 0), font=ft)
    x = 0
    for f in finais[:2]:
        p = f.split("_")
        n, qq, tipo = p[1][1:], p[2][1:], p[3].split(".")[0]
        im.paste(Image.open(os.path.join(med, f)).convert("RGB").resize((540, 960)), (x, 70))
        d.text((x + 8, 44), f"FINAL plano {n} · q {qq} · {tipo} · {tempos.get((n, qq), '?')}", fill=(255, 255, 255), font=fp)
        x += 540
    for i, (n, f) in enumerate(um_por_plano.items()):
        p = os.path.join(conf, f"q{f}.png")
        xx = 1080 + (i % 3) * 270
        yy = 70 + (i // 3) * (480 + 24)
        if os.path.exists(p):
            im.paste(Image.open(p).convert("RGB").resize((270, 480)), (xx, yy + 22))
        d.text((xx + 6, yy + 2), f"plano {n} · q {f} · {MOTOR[n]} (baixa)", fill=(230, 230, 230), font=fp)
    im = im.crop((0, 0, W, 70 + 960 + 10))
    saida = os.path.join(PASTA, "conferencia", "fogueira_prova.png")
    im.save(saida)
    print("prova:", saida)


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar()
        elif args[0] == "render":
            render_no_blender([int(x) for x in args[1].split(",")], args[2], int(args[3]), int(args[4]), int(args[5]))
        elif args[0] == "medir":
            medir_no_blender(int(args[1]), int(args[2]), args[3])
    elif "bpy" not in sys.modules:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = _rodar_no_blender("montar")
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "LIGACAO", "rror", "Traceback", "line ", "SALVO"))))
        elif pedido[:1] == ["conferir"]:
            conferir([int(x) for x in pedido[1].split(",")] if len(pedido) > 1 else None)
        elif pedido[:1] == ["medir"]:
            medir(int(pedido[1]), int(pedido[2]))
        elif pedido[:1] == ["prova"]:
            prova()
        else:
            print(__doc__)
