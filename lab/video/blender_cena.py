# -*- coding: utf-8 -*-
"""As peças de cena dos vídeos no Blender (17/10/2026): o céu e o sol, a poeira no ar, a câmera do jogo e a qualidade do EEVEE.

Roda DENTRO do Blender, junto do lab/video/blender_mundo.py (que traz o mundo importado).

⚑ A neblina NUNCA vai no "mundo" do Blender: no 5.2 ela é tratada como infinita e engole o céu e o sol (medido em 17/10/2026:
o EEVEE e o Cycles deram imagem preta; só o Workbench não). A poeira vai numa CAIXA de volume do tamanho da cena.

A câmera usa a posição e o giro do JOGO (o data get entity @s Pos e Rotation que o roteiro deixa no log): o yaw 0 olha para o
sul (+z), 90 para o oeste, 180 para o norte, 270 para o leste; o pitch positivo olha para baixo; o olho fica 1,62 acima dos pés.
No Blender: rotação (90 - pitch, 0, 180 - yaw) em graus, porque o jogo (x, y, z) vira (x, -z, y).
"""
import math

import bpy

import blender_mundo as BM

OLHO = 1.62


def _no(nt, tipo, x, y):
    n = nt.nodes.new(tipo)
    n.location = (x, y)
    return n


def ceu_e_sol(sc, elevacao=8.0, azimute=250.0, forca_sol=4.0, poeira=3.0, ar=1.6, cor_sol=(1.0, 0.72, 0.45), forca_ceu=0.35):
    """O céu físico (o espalhamento múltiplo do 5.2) e o sol na mesma direção. elevacao e azimute em graus (azimute 0 = norte
    do jogo, 90 = leste); poeira = a densidade de aerossol (o pó do ermo deixa o céu bege e o sol laranja)."""
    nome_w = "DD_ceu_" + sc.name
    w = bpy.data.worlds.get(nome_w) or bpy.data.worlds.new(nome_w)
    w.use_nodes = True
    nt = w.node_tree
    nt.nodes.clear()
    ceu = _no(nt, "ShaderNodeTexSky", -400, 0)
    ceu.sky_type = "MULTIPLE_SCATTERING"
    ceu.sun_disc = True
    ceu.sun_elevation = math.radians(elevacao)
    # no Blender o norte do jogo é +Y; a rotação do sol do nó conta a partir de +Y, no sentido do relógio visto de cima
    ceu.sun_rotation = math.radians(azimute)
    ceu.aerosol_density = poeira
    ceu.air_density = ar
    bg = _no(nt, "ShaderNodeBackground", -100, 0)
    bg.inputs[1].default_value = forca_ceu
    out = _no(nt, "ShaderNodeOutputWorld", 150, 0)
    nt.links.new(ceu.outputs[0], bg.inputs[0])
    nt.links.new(bg.outputs[0], out.inputs["Surface"])
    sc.world = w
    nome_s = "DD_sol_" + sc.name
    ld = bpy.data.lights.get(nome_s) or bpy.data.lights.new(nome_s, "SUN")
    ld.energy = forca_sol
    ld.color = cor_sol
    ld.angle = math.radians(1.2)
    try:
        ld.use_shadow = True
    except Exception:  # noqa: BLE001
        pass
    sol = bpy.data.objects.get(nome_s) or bpy.data.objects.new(nome_s, ld)
    if sol.name not in sc.collection.objects:
        sc.collection.objects.link(sol)
    # a luz anda pelo -Z da lâmpada: inclinada pela elevação ela anda para +Y; girada por (180 - azimute) ela anda para longe
    # do sol (o sol no azimute A está em (sen A, cos A) no plano: 0 = norte do jogo = +Y do Blender, 90 = leste = +X)
    sol.rotation_euler = (math.radians(90 - elevacao), 0, math.radians(180 - azimute))
    return sol


def ceu_poeira(sc, horizonte=(0.80, 0.47, 0.26), meio=(0.55, 0.36, 0.24), zenite=(0.20, 0.17, 0.16), forca=1.0, elevacao=10.0,
               azimute=250.0, forca_sol=3.2, cor_sol=(1.0, 0.62, 0.36), halo=(1.0, 0.72, 0.42), forca_halo=2.5):
    """O céu do Devils Den: o degradê da poeira (o laranja do horizonte, como o céu do jogo nos biomas secos, até o marrom
    acinzentado do alto) e o halo do sol no lado dele; o sol (a lâmpada) na mesma direção. Mais controle que o céu físico, que
    no 5.2 saiu branco e azulado (medido em 17/10/2026, a foto do rasgo lado a lado)."""
    nome_w = "DD_ceu_" + sc.name
    w = bpy.data.worlds.get(nome_w) or bpy.data.worlds.new(nome_w)
    w.use_nodes = True
    nt = w.node_tree
    nt.nodes.clear()
    tc = _no(nt, "ShaderNodeTexCoord", -1200, 0)
    sep = _no(nt, "ShaderNodeSeparateXYZ", -1000, 0)
    nt.links.new(tc.outputs["Generated"], sep.inputs[0])
    rampa = _no(nt, "ShaderNodeValToRGB", -800, 100)
    cr = rampa.color_ramp
    cr.elements[0].position = 0.0
    cr.elements[0].color = (*horizonte, 1)
    cr.elements[1].position = 0.55
    cr.elements[1].color = (*zenite, 1)
    e = cr.elements.new(0.12)
    e.color = (*meio, 1)
    # abaixo do horizonte, o chão de poeira (a mesma cor do horizonte, mais escura)
    absz = _no(nt, "ShaderNodeMath", -900, 220)
    absz.operation = "ABSOLUTE"
    nt.links.new(sep.outputs["Z"], absz.inputs[0])
    nt.links.new(absz.outputs[0], rampa.inputs[0])
    # o halo do sol: o produto escalar entre a direção vista e a direção do sol
    el, az = math.radians(elevacao), math.radians(azimute)
    dsol = (math.cos(el) * math.sin(az), math.cos(el) * math.cos(az), math.sin(el))
    dot = _no(nt, "ShaderNodeVectorMath", -1000, -250)
    dot.operation = "DOT_PRODUCT"
    nt.links.new(tc.outputs["Generated"], dot.inputs[0])
    dot.inputs[1].default_value = dsol
    pot = _no(nt, "ShaderNodeMath", -800, -250)
    pot.operation = "POWER"
    pot.inputs[1].default_value = 12.0
    mx = _no(nt, "ShaderNodeMath", -900, -250)
    mx.operation = "MAXIMUM"
    mx.inputs[1].default_value = 0.0
    nt.links.new(dot.outputs["Value"], mx.inputs[0])
    nt.links.new(mx.outputs[0], pot.inputs[0])
    halo_mul = _no(nt, "ShaderNodeMath", -600, -250)
    halo_mul.operation = "MULTIPLY"
    halo_mul.inputs[1].default_value = forca_halo
    nt.links.new(pot.outputs[0], halo_mul.inputs[0])
    soma = _no(nt, "ShaderNodeMix", -400, 0)
    soma.data_type = "RGBA"
    soma.blend_type = "ADD"
    nt.links.new(halo_mul.outputs[0], soma.inputs["Factor"])
    nt.links.new(rampa.outputs["Color"], soma.inputs[6])
    soma.inputs[7].default_value = (*halo, 1)
    bg = _no(nt, "ShaderNodeBackground", -150, 0)
    bg.inputs[1].default_value = forca
    nt.links.new(soma.outputs[2], bg.inputs[0])
    out = _no(nt, "ShaderNodeOutputWorld", 100, 0)
    nt.links.new(bg.outputs[0], out.inputs["Surface"])
    sc.world = w
    nome_s = "DD_sol_" + sc.name
    ld = bpy.data.lights.get(nome_s) or bpy.data.lights.new(nome_s, "SUN")
    ld.energy = forca_sol
    ld.color = cor_sol
    ld.angle = math.radians(1.5)
    sol = bpy.data.objects.get(nome_s) or bpy.data.objects.new(nome_s, ld)
    if sol.name not in sc.collection.objects:
        sc.collection.objects.link(sol)
    sol.rotation_euler = (math.radians(90 - elevacao), 0, math.radians(180 - azimute))
    return sol


def poeira_em_caixa(sc, centro_bl, tamanho=(600, 600, 140), densidade=0.006, cor=(0.86, 0.72, 0.56), anisotropia=0.45,
                    nome=None, queda=None):
    nome = nome or ("DD_poeira_" + sc.name)
    """A poeira do ar numa caixa de volume (nunca no mundo): dá a perspectiva do ar, os raios de sol e o fundo que some."""
    me = bpy.data.meshes.get(nome) or bpy.data.meshes.new(nome)
    if not me.vertices:
        import bmesh
        bm = bmesh.new()
        bmesh.ops.create_cube(bm, size=1.0)
        bm.to_mesh(me)
        bm.free()
    ob = bpy.data.objects.get(nome) or bpy.data.objects.new(nome, me)
    if ob.name not in sc.collection.objects:
        sc.collection.objects.link(ob)
    ob.location = centro_bl
    ob.scale = tamanho
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out = _no(nt, "ShaderNodeOutputMaterial", 300, 0)
    vol = _no(nt, "ShaderNodeVolumePrincipled", 0, 0)
    vol.inputs["Density"].default_value = densidade
    vol.inputs["Color"].default_value = (*cor, 1.0)
    vol.inputs["Anisotropy"].default_value = anisotropia
    nt.links.new(vol.outputs[0], out.inputs["Volume"])
    if queda:
        # a poeira cai com a altura: densidade · e^(-(z - base) / queda) (o ar sujo rente ao chão; o alto mais limpo)
        geo = _no(nt, "ShaderNodeNewGeometry", -800, 0)
        sep = _no(nt, "ShaderNodeSeparateXYZ", -600, 0)
        nt.links.new(geo.outputs["Position"], sep.inputs[0])
        base = centro_bl[2] - tamanho[2] / 2
        sub = _no(nt, "ShaderNodeMath", -450, 0)
        sub.operation = "SUBTRACT"
        sub.inputs[1].default_value = base
        nt.links.new(sep.outputs["Z"], sub.inputs[0])
        div = _no(nt, "ShaderNodeMath", -300, 0)
        div.operation = "DIVIDE"
        div.inputs[1].default_value = -float(queda)
        nt.links.new(sub.outputs[0], div.inputs[0])
        ex = _no(nt, "ShaderNodeMath", -150, 0)
        ex.operation = "EXPONENT"
        nt.links.new(div.outputs[0], ex.inputs[0])
        mul = _no(nt, "ShaderNodeMath", -150, -150)
        mul.operation = "MULTIPLY"
        mul.inputs[1].default_value = densidade
        nt.links.new(ex.outputs[0], mul.inputs[0])
        nt.links.new(mul.outputs[0], vol.inputs["Density"])
    if not me.materials:
        me.materials.append(m)
    ob.display_type = "BOUNDS"
    return ob


def camera_jogo(sc, x, y, z, yaw, pitch, centro, angulo_vertical=80.0, olho=OLHO, nome="DD_cam"):
    """A câmera no lugar do jogador (x, y, z: os PÉS, do data get Pos), olhando pelo yaw e pelo pitch do jogo."""
    cd = bpy.data.cameras.get(nome) or bpy.data.cameras.new(nome)
    cd.sensor_fit = "VERTICAL"
    cd.angle_y = math.radians(angulo_vertical)
    cd.clip_start = 0.05
    cd.clip_end = 3000
    cam = bpy.data.objects.get(nome) or bpy.data.objects.new(nome, cd)
    if cam.name not in sc.collection.objects:
        sc.collection.objects.link(cam)
    cam.location = BM.jogo_para_blender(x, y + olho, z, centro)
    cam.rotation_euler = (math.radians(90 - pitch), 0, math.radians(180 - yaw))
    sc.camera = cam
    return cam


def chao(mundo, x, z, centro, de_cima=400.0, abaixo_de=None):
    """A altura do chão (y do jogo) num ponto (x, z): o raio de cima para baixo SÓ na malha do mundo (um objeto ou a coleção dos
    ladrilhos; ⛑ 17/10/2026: o raio na cena inteira batia na tampa da caixa de poeira). 'abaixo_de' (y do jogo): o primeiro chão
    abaixo dessa altura (dentro de um prédio, o piso do andar e não o telhado)."""
    from mathutils import Vector
    # ⛑ 17/10/2026: o objeto recém-criado ainda tem a matriz do mundo zerada até a cena ser reavaliada (o raio não achava o
    # ladrilho e o chão caía em y 0, a câmera debaixo do terreno)
    bpy.context.view_layer.update()
    bx, by, _ = BM.jogo_para_blender(x, 0, z, centro)
    topo = de_cima if abaixo_de is None else (abaixo_de - centro[1])
    objetos = mundo.all_objects if isinstance(mundo, bpy.types.Collection) else [mundo]
    melhor = None
    for ob in objetos:
        if ob.type != "MESH":
            continue
        cantos = [ob.matrix_world @ Vector(c) for c in ob.bound_box]
        if not (min(c.x for c in cantos) <= bx <= max(c.x for c in cantos) and min(c.y for c in cantos) <= by <= max(c.y for c in cantos)):
            continue
        inv = ob.matrix_world.inverted()
        o = inv @ Vector((bx, by, topo))
        d = (inv.to_3x3() @ Vector((0, 0, -1))).normalized()
        ok, onde, _n, _i = ob.ray_cast(o, d)
        if ok:
            h = (ob.matrix_world @ onde)[2] + centro[1]
            melhor = h if melhor is None else max(melhor, h)
    return melhor


def qualidade(sc, largura=1080, altura=1920, amostras=64, por_cento=100):
    """O EEVEE do vídeo: os raios (reflexo e refração), a iluminação global rápida, as sombras e os raios de sol na poeira."""
    sc.render.engine = "BLENDER_EEVEE"
    sc.render.resolution_x = largura
    sc.render.resolution_y = altura
    sc.render.resolution_percentage = por_cento
    sc.render.fps = 24
    ee = sc.eevee
    ee.taa_render_samples = amostras
    ee.use_raytracing = True
    ee.use_fast_gi = True
    ee.use_shadows = True
    ee.use_volumetric_shadows = True
    ee.volumetric_end = 700.0
    ee.volumetric_tile_size = "4"
    ee.volumetric_samples = 64
    try:
        ee.ray_tracing_options.resolution_scale = "1"
    except Exception:  # noqa: BLE001
        pass
    sc.view_settings.view_transform = "AgX"
    for look in ("AgX - Medium High Contrast", "AgX - Punchy", "Medium High Contrast"):
        try:
            sc.view_settings.look = look
            break
        except Exception:  # noqa: BLE001
            continue
    try:
        sc.use_nodes = False
    except Exception:  # noqa: BLE001
        pass
