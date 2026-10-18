# -*- coding: utf-8 -*-
"""O COGUMELO DA EXPLOSÃO NUCLEAR da introdução do Reel 01 (17/10/2026), em volume no EEVEE (fora do jogo: o dono liberou a
introdução de ser cena do jogo).

⛑ O que não deu certo e por quê (17/10/2026):
- quatro malhas de volume a 1,3 km na cena da janela: o EEVEE fatia o volume em camadas grossas tão longe (o caule virou um pilar
  liso, o chapéu sumiu); trazer para 520 m pôs o chapéu fora da janela;
- o Cycles (pela HIP da Radeon 680M): o volume saiu sólido e estourado, e o render derrubou o Blender.

O jeito que ficou: o cogumelo numa CENA DELE, em MINIATURA e com a câmera PERTO (a grade do volume fica fina), renderizado com o
fundo transparente; a sequência de imagens entra na cena da janela como uma placa no céu, a 1,3 km, cobrindo o mesmo ângulo
(placa(): a câmera da miniatura e a da janela veem o cogumelo do mesmo tamanho). A forma é um campo de distância (SDF) em
volta das peças: a cúpula, o anel que rola embaixo do chapéu, o caule com a saia e a poeira da base, com a borda empurrada por
ruído (o domínio torcido) para ferver como nuvem; o fogo é o miolo laranja que esfria.

    cena_cogumelo(sc, f0=0, f1=273)      monta a miniatura e a câmera na cena 'sc' (EEVEE, fundo transparente)
    placa(sc_janela, pasta_png, azimute=11, distancia=1300, abertura=30, olho=(x, y, z) no Blender)
"""
import math

import bmesh
import bpy

ABERTURA = 50.0       # o campo de visão (graus, quadrado) da câmera da miniatura e da placa (⛑ 30 cortava o chapéu: o topo fica a 22 graus)
DIST_MINI = 40.0      # a distância da câmera da miniatura ao pé do cogumelo
ALTURA_ANG = 22.0     # o topo do cogumelo, em graus acima do horizonte


def _no(nt, tipo, x, y, **kw):
    n = nt.nodes.new(tipo)
    n.location = (x, y)
    for k, v in kw.items():
        setattr(n, k, v)
    return n


def _vm(nt, op, a, b=None, x=0, y=0):
    n = _no(nt, "ShaderNodeVectorMath", x, y)
    n.operation = op
    nt.links.new(a, n.inputs[0])
    if b is not None:
        if isinstance(b, (tuple, list)):
            n.inputs[1].default_value = b
        else:
            nt.links.new(b, n.inputs[1])
    return n


def _m(nt, op, a, b=None, x=0, y=0):
    n = _no(nt, "ShaderNodeMath", x, y)
    n.operation = op
    if isinstance(a, (int, float)):
        n.inputs[0].default_value = a
    else:
        nt.links.new(a, n.inputs[0])
    if b is not None:
        if isinstance(b, (int, float)):
            n.inputs[1].default_value = b
        else:
            nt.links.new(b, n.inputs[1])
    return n


def _sdf_elipsoide(nt, p, centro, raios, x, y):
    q = _vm(nt, "SUBTRACT", p, centro, x, y)
    d = _vm(nt, "DIVIDE", q.outputs[0], raios, x + 150, y)
    l = _vm(nt, "LENGTH", d.outputs[0], None, x + 300, y)
    s = _m(nt, "SUBTRACT", l.outputs["Value"], 1.0, x + 450, y)
    return _m(nt, "MULTIPLY", s.outputs[0], min(raios), x + 600, y).outputs[0]


def _sdf_toro(nt, p, centro, R, r, x, y):
    q = _vm(nt, "SUBTRACT", p, centro, x, y)
    sep = _no(nt, "ShaderNodeSeparateXYZ", x + 150, y)
    nt.links.new(q.outputs[0], sep.inputs[0])
    xy = _no(nt, "ShaderNodeCombineXYZ", x + 300, y)
    nt.links.new(sep.outputs["X"], xy.inputs["X"])
    nt.links.new(sep.outputs["Y"], xy.inputs["Y"])
    lxy = _vm(nt, "LENGTH", xy.outputs[0], None, x + 450, y)
    menos = _m(nt, "SUBTRACT", lxy.outputs["Value"], R, x + 600, y)
    par = _no(nt, "ShaderNodeCombineXYZ", x + 750, y)
    nt.links.new(menos.outputs[0], par.inputs["X"])
    nt.links.new(sep.outputs["Z"], par.inputs["Y"])
    l = _vm(nt, "LENGTH", par.outputs[0], None, x + 900, y)
    return _m(nt, "SUBTRACT", l.outputs["Value"], r, x + 1050, y).outputs[0]


def _sdf_caule(nt, p, z0, z1, r0, r1, x, y):
    """O caule: o segmento vertical de z0 a z1, com o raio de r0 (embaixo, a saia) a r1 (em cima)."""
    sep = _no(nt, "ShaderNodeSeparateXYZ", x, y)
    nt.links.new(p, sep.inputs[0])
    zc = _no(nt, "ShaderNodeClamp", x + 150, y - 60)
    nt.links.new(sep.outputs["Z"], zc.inputs["Value"])
    zc.inputs["Min"].default_value = z0
    zc.inputs["Max"].default_value = z1
    q = _no(nt, "ShaderNodeCombineXYZ", x + 300, y)
    nt.links.new(sep.outputs["X"], q.inputs["X"])
    nt.links.new(sep.outputs["Y"], q.inputs["Y"])
    dz = _m(nt, "SUBTRACT", sep.outputs["Z"], zc.outputs[0], x + 300, y - 120)
    nt.links.new(dz.outputs[0], q.inputs["Z"])
    l = _vm(nt, "LENGTH", q.outputs[0], None, x + 450, y)
    # o raio pela altura (a saia larga embaixo)
    t = _no(nt, "ShaderNodeMapRange", x + 450, y - 160)
    nt.links.new(zc.outputs[0], t.inputs["Value"])
    t.inputs["From Min"].default_value = z0
    t.inputs["From Max"].default_value = z1
    t.inputs["To Min"].default_value = r0
    t.inputs["To Max"].default_value = r1
    return _m(nt, "SUBTRACT", l.outputs["Value"], t.outputs["Result"], x + 600, y).outputs[0]


def material_do_cogumelo(nome="DD_cogumelo", fogo=1.0):
    """O volume do domínio (o cubo de -1 a 1 no objeto): a densidade pela distância às peças, a borda torcida pelo ruído."""
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out = _no(nt, "ShaderNodeOutputMaterial", 2600, 0)
    vol = _no(nt, "ShaderNodeVolumePrincipled", 2350, 0)
    nt.links.new(vol.outputs[0], out.inputs["Volume"])
    tc = _no(nt, "ShaderNodeTexCoord", -900, 0)
    p0 = tc.outputs["Object"]
    # o domínio torcido: p + (ruído - 0,5) · 0,22 (a borda que ferve)
    torce = _no(nt, "ShaderNodeTexNoise", -700, 300)
    torce.name = "DD_ruido_torce"
    torce.noise_dimensions = "4D"
    torce.inputs["Scale"].default_value = 3.2
    torce.inputs["Detail"].default_value = 6.0
    torce.inputs["Roughness"].default_value = 0.55
    nt.links.new(p0, torce.inputs["Vector"])
    centra = _vm(nt, "SUBTRACT", torce.outputs["Color"], (0.5, 0.5, 0.5), -500, 300)
    amp = _vm(nt, "SCALE", centra.outputs[0], None, -350, 300)
    amp.inputs["Scale"].default_value = 0.30
    p = _vm(nt, "ADD", p0, amp.outputs[0], -200, 150).outputs[0]
    # as peças (no domínio: z de -1, o chão, a 1, o topo)
    cupula = _sdf_elipsoide(nt, p, (0.0, 0.0, 0.55), (0.56, 0.56, 0.30), 0, 600)
    anel = _sdf_toro(nt, p, (0.0, 0.0, 0.36), 0.44, 0.17, 0, 350)
    caule = _sdf_caule(nt, p, -0.98, 0.34, 0.20, 0.11, 0, 0)
    base = _sdf_elipsoide(nt, p, (0.0, 0.0, -0.98), (0.85, 0.85, 0.09), 0, -350)
    u1 = _m(nt, "MINIMUM", cupula, anel, 1300, 400)
    u2 = _m(nt, "MINIMUM", u1.outputs[0], caule, 1450, 250)
    u3 = _m(nt, "MINIMUM", u2.outputs[0], base, 1600, 100)
    # a densidade: dentro da forma (a borda de 0,05), vezes um ruído fino (os tufos)
    dentro = _no(nt, "ShaderNodeMapRange", 1750, 100)
    dentro.clamp = True
    nt.links.new(u3.outputs[0], dentro.inputs["Value"])
    dentro.inputs["From Min"].default_value = 0.03
    dentro.inputs["From Max"].default_value = -0.05
    tufo = _no(nt, "ShaderNodeTexNoise", 1600, -200)
    tufo.name = "DD_ruido_tufo"
    tufo.noise_dimensions = "4D"
    tufo.inputs["Scale"].default_value = 7.0
    tufo.inputs["Detail"].default_value = 8.0
    tufo.inputs["Roughness"].default_value = 0.6
    nt.links.new(p, tufo.inputs["Vector"])
    tufo2 = _no(nt, "ShaderNodeMapRange", 1800, -200)
    nt.links.new(tufo.outputs["Fac"], tufo2.inputs["Value"])
    tufo2.inputs["From Min"].default_value = 0.3
    tufo2.inputs["From Max"].default_value = 0.7
    tufo2.inputs["To Min"].default_value = 0.15
    tufo2.inputs["To Max"].default_value = 1.6
    dens = _m(nt, "MULTIPLY", dentro.outputs["Result"], tufo2.outputs["Result"], 1950, 50)
    dens2 = _m(nt, "MULTIPLY", dens.outputs[0], 1.0, 2100, 50)
    dens2.name = "DD_densidade"
    dens2.inputs[1].default_value = 2.0
    nt.links.new(dens2.outputs[0], vol.inputs["Density"])
    vol.inputs["Color"].default_value = (0.78, 0.70, 0.64, 1)
    vol.inputs["Absorption Color"].default_value = (0.32, 0.26, 0.22, 1)
    vol.inputs["Anisotropy"].default_value = 0.35
    # o fogo: o miolo do anel e do alto do caule (bem dentro da forma), laranja, que esfria
    fundo_anel = _m(nt, "MINIMUM", anel, caule, 1300, -500)
    miolo = _no(nt, "ShaderNodeMapRange", 1500, -500)
    miolo.clamp = True
    nt.links.new(fundo_anel.outputs[0], miolo.inputs["Value"])
    miolo.inputs["From Min"].default_value = -0.02
    miolo.inputs["From Max"].default_value = -0.14
    fogo_f = _m(nt, "MULTIPLY", miolo.outputs["Result"], tufo2.outputs["Result"], 1800, -500)
    fogo_k = _m(nt, "MULTIPLY", fogo_f.outputs[0], 3.0 * fogo, 2000, -500)
    fogo_k.name = "DD_fogo_forca"
    nt.links.new(fogo_k.outputs[0], vol.inputs["Emission Strength"])
    vol.inputs["Emission Color"].default_value = (1.0, 0.38, 0.10, 1)
    m.surface_render_method = "DITHERED"
    return m


def cena_cogumelo(sc, f0=0, f1=273, nome="DD_cogumelo", fogo=1.0):
    """A miniatura: o domínio de volume (cubo) com o pé no chão (z 0), a câmera a DIST_MINI no chão olhando para +Y, o campo
    quadrado de ABERTURA graus; o topo do cogumelo fica a ALTURA_ANG graus. Anima: sobe e abre um pouco, ferve, o fogo esfria."""
    meio = DIST_MINI * math.tan(math.radians(ALTURA_ANG)) / 2.0      # a meia altura do domínio
    me = bpy.data.meshes.get(nome) or bpy.data.meshes.new(nome)
    bm = bmesh.new()
    bmesh.ops.create_cube(bm, size=2.0)
    bm.to_mesh(me)
    bm.free()
    me.materials.clear()
    me.materials.append(material_do_cogumelo(nome, fogo))
    ob = bpy.data.objects.get(nome) or bpy.data.objects.new(nome, me)
    if ob.name not in sc.collection.objects:
        sc.collection.objects.link(ob)
    ob.location = (0.0, DIST_MINI, meio)
    ob.scale = (meio, meio, meio)
    ob.display_type = "BOUNDS"
    ob.keyframe_insert("scale", frame=f0)
    ob.keyframe_insert("location", frame=f0)
    ob.scale = (meio * 1.07, meio * 1.07, meio * 1.06)
    ob.location = (0.0, DIST_MINI, meio * 1.06)
    ob.keyframe_insert("scale", frame=f1)
    ob.keyframe_insert("location", frame=f1)
    nt = me.materials[0].node_tree
    for nome_no, w0 in (("DD_ruido_torce", 3.0), ("DD_ruido_tufo", 11.0)):
        n = nt.nodes[nome_no]
        n.inputs["W"].default_value = w0
        n.inputs["W"].keyframe_insert("default_value", frame=f0)
        n.inputs["W"].default_value = w0 + 0.55
        n.inputs["W"].keyframe_insert("default_value", frame=f1)
    fk = nt.nodes["DD_fogo_forca"]
    v0 = fk.inputs[1].default_value
    fk.inputs[1].keyframe_insert("default_value", frame=f0)
    fk.inputs[1].default_value = v0 * 0.5
    fk.inputs[1].keyframe_insert("default_value", frame=f1)
    # a câmera da miniatura
    cd = bpy.data.cameras.get(nome + "_cam") or bpy.data.cameras.new(nome + "_cam")
    cd.sensor_fit = "VERTICAL"
    cd.angle_y = math.radians(ABERTURA)
    cd.clip_start = 0.1
    cd.clip_end = 500
    cam = bpy.data.objects.get(nome + "_cam") or bpy.data.objects.new(nome + "_cam", cd)
    if cam.name not in sc.collection.objects:
        sc.collection.objects.link(cam)
    cam.location = (0.0, 0.0, 0.0)
    cam.rotation_euler = (math.radians(90), 0, 0)
    sc.camera = cam
    sc.render.resolution_x = 1024
    sc.render.resolution_y = 1024
    sc.render.film_transparent = True
    return ob, cam


def placa(sc, pasta_png, olho_bl, azimute=11.0, distancia=1300.0, f_ini=0, nome="DD_placa_cogumelo", forca=1.0):
    """A placa no céu da cena da janela: um quadrado a 'distancia' do olho, no azimute (graus; 0 = norte do jogo = +Y), com o
    centro na altura do olho (o horizonte), virado para o olho, cobrindo ABERTURA graus; a imagem é a sequência renderizada da
    miniatura (RGBA), sem luz própria (a luz já está na imagem) e com o alfa dela."""
    lado = 2.0 * distancia * math.tan(math.radians(ABERTURA / 2.0))
    me = bpy.data.meshes.get(nome) or bpy.data.meshes.new(nome)
    bm = bmesh.new()
    bmesh.ops.create_grid(bm, x_segments=1, y_segments=1, size=lado / 2.0)
    bm.to_mesh(me)
    bm.free()
    if not me.uv_layers:
        me.uv_layers.new(name="UVMap")
        uv = me.uv_layers[0].data
        for poly in me.polygons:
            for li in poly.loop_indices:
                v = me.vertices[me.loops[li].vertex_index].co
                uv[li].uv = (v.x / lado + 0.5, v.y / lado + 0.5)
    ob = bpy.data.objects.get(nome) or bpy.data.objects.new(nome, me)
    if ob.name not in sc.collection.objects:
        sc.collection.objects.link(ob)
    a = math.radians(azimute)
    ox, oy, oz = olho_bl
    ob.location = (ox + distancia * math.sin(a), oy + distancia * math.cos(a), oz)
    # a grade nasce no plano XY: deitada; em pé e virada para o olho (girada pelo azimute)
    ob.rotation_euler = (math.radians(90), 0, -a)
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out = _no(nt, "ShaderNodeOutputMaterial", 600, 0)
    tex = _no(nt, "ShaderNodeTexImage", -300, 0)
    import glob
    import os
    arquivos = sorted(glob.glob(os.path.join(pasta_png, "*.png")))
    im = bpy.data.images.load(arquivos[0], check_existing=True)
    im.source = "SEQUENCE"
    tex.image = im
    tex.image_user.frame_duration = len(arquivos)
    tex.image_user.frame_start = f_ini
    tex.image_user.frame_offset = -1
    tex.image_user.use_auto_refresh = True
    tex.extension = "CLIP"
    emi = _no(nt, "ShaderNodeEmission", 0, 100)
    emi.inputs["Strength"].default_value = forca
    emi.name = "DD_placa_forca"
    nt.links.new(tex.outputs["Color"], emi.inputs["Color"])
    tr = _no(nt, "ShaderNodeBsdfTransparent", 0, -100)
    mix = _no(nt, "ShaderNodeMixShader", 300, 0)
    nt.links.new(tex.outputs["Alpha"], mix.inputs["Fac"])
    nt.links.new(tr.outputs[0], mix.inputs[1])
    nt.links.new(emi.outputs[0], mix.inputs[2])
    nt.links.new(mix.outputs[0], out.inputs["Surface"])
    m.surface_render_method = "BLENDED"
    me.materials.clear()
    me.materials.append(m)
    return ob
