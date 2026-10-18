# -*- coding: utf-8 -*-
"""A CENA DA INTRODUÇÃO do Reel 01 (17/10/2026), montada no Blender por código (o mundo de antes, o cogumelo, o clarão, a onda
de choque e o vidro que estoura). Roda DENTRO do Blender:

    import reel01_intro as RI; RI.montar()          # cria a cena DD_intro e salva o .blend em <video>\\reel-01\\blend\\intro.blend

A linha do tempo (24 quadros/s; a música medida em docs/video/reel-01-devils-den.md):
- 0 a 240 (0 a 10 s): a câmera anda devagar do fundo do quarto até a janela; lá fora o trigal, a cerca, os morros e o cogumelo no
  horizonte (a placa da miniatura, lab/video/blender_cogumelo.py); a narração (no som) em ~1 s e ~6,4 s;
- 132 (5,5 s, a pancada da música): o CLARÃO de uma segunda explosão a noroeste, a luz e o tremor;
- 226 a 250: a ONDA DE CHOQUE: a parede de poeira atravessa o campo e chega à janela;
- 250: o VIDRO ESTOURA (os cacos voam para a câmera), a poeira invade o quarto, a câmera é empurrada para trás;
- 252 a 273: o branco e a falha de VHS ficam na pós-produção; o corte para o corpo é no quadro 274 (11,425 s).
"""
import math
import os
import random

import bmesh
import bpy
import numpy as np

import blender_camera as BCam
import blender_cena as BC
import blender_cogumelo as BG
import blender_mundo as BM

VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
MUNDO = os.path.join(VIDEO, "mundo", "intro_casa", "intro_casa.npz")
PASTA = os.path.join(VIDEO, "reel-01")
CENTRO = (0, 64, 0)
F_FLASH = 132
F_ONDA0, F_ONDA1 = 226, 250
F_VIDRO = 250
F_FIM = 273
PISO = 64          # o y dos pés dentro do quarto (o topo do piso de tábuas)


def _limpar(nome):
    sc = bpy.data.scenes.get(nome)
    if sc:
        for o in list(sc.collection.all_objects):
            bpy.data.objects.remove(o, do_unlink=True)
        for c in list(sc.collection.children_recursive):
            bpy.data.collections.remove(c)
        if bpy.context.window.scene == sc:
            bpy.context.window.scene = bpy.data.scenes["Scene"]
        bpy.data.scenes.remove(sc)
    sc = bpy.data.scenes.new(nome)
    bpy.context.window.scene = sc
    return sc


def _material_vidro(nome="DD_vidro_janela"):
    """O vidro da janela com a textura do jogo (glass.png): o caixilho e a sujeira opacos; o limpo quase transparente e liso."""
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out = nt.nodes.new("ShaderNodeOutputMaterial")
    out.location = (600, 0)
    bsdf = nt.nodes.new("ShaderNodeBsdfPrincipled")
    bsdf.location = (300, 0)
    nt.links.new(bsdf.outputs[0], out.inputs["Surface"])
    tex = nt.nodes.new("ShaderNodeTexImage")
    tex.location = (-300, 0)
    tex.interpolation = "Closest"
    tex.extension = "EXTEND"
    tex.image = bpy.data.images.load(os.path.join(PASTA, "texturas", "glass.png"), check_existing=True)
    nt.links.new(tex.outputs["Color"], bsdf.inputs["Base Color"])
    mx = nt.nodes.new("ShaderNodeMath")
    mx.operation = "MAXIMUM"
    mx.location = (0, -200)
    mx.inputs[1].default_value = 0.14
    nt.links.new(tex.outputs["Alpha"], mx.inputs[0])
    nt.links.new(mx.outputs[0], bsdf.inputs["Alpha"])
    bsdf.inputs["Roughness"].default_value = 0.04
    m.surface_render_method = "DITHERED"
    m.use_backface_culling = False
    return m


def _material_caco(nome="DD_caco"):
    """O caco que voa: vidro claro e liso, bem transparente, com o reflexo (o desfoque de movimento faz o rastro)."""
    m = bpy.data.materials.get(nome)
    if m:
        return m
    m = bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    bsdf = [n for n in nt.nodes if n.bl_idname == "ShaderNodeBsdfPrincipled"]
    if not bsdf:
        nt.nodes.clear()
        out = nt.nodes.new("ShaderNodeOutputMaterial")
        b = nt.nodes.new("ShaderNodeBsdfPrincipled")
        nt.links.new(b.outputs[0], out.inputs["Surface"])
        bsdf = [b]
    b = bsdf[0]
    b.inputs["Base Color"].default_value = (0.85, 0.9, 0.92, 1)
    b.inputs["Roughness"].default_value = 0.02
    b.inputs["Alpha"].default_value = 0.3
    m.surface_render_method = "DITHERED"
    m.use_backface_culling = False
    return m


def _vidraca(sc, col):
    """As 6 vidraças (3 x 2) no vão da parede norte, no meio do bloco (z 0,5 do jogo), e os cacos de cada uma (escondidos)."""
    mat = _material_vidro()
    paineis, cacos = [], []
    rnd = random.Random(7)
    for bx in (-1, 0, 1):
        for by in (PISO + 1, PISO + 2):
            # o painel: um quadrado de 1 x 1 bloco
            pts = [(bx, by, 0.5), (bx + 1, by, 0.5), (bx + 1, by + 1, 0.5), (bx, by + 1, 0.5)]
            uvs = [(0, 0), (1, 0), (1, 1), (0, 1)]
            me = bpy.data.meshes.new(f"vidraca_{bx}_{by}")
            vs = [BM.jogo_para_blender(*p, CENTRO) for p in pts]
            me.from_pydata(vs, [], [(0, 1, 2, 3)])
            uv = me.uv_layers.new(name="UVMap")
            for i, l in enumerate(me.loops):
                uv.data[i].uv = uvs[i]
            me.materials.append(mat)
            ob = bpy.data.objects.new(me.name, me)
            col.objects.link(ob)
            paineis.append(ob)
            # os cacos: a grade 4 x 4 sacudida, cada célula em 2 triângulos (⛑ 17/10/2026: com 3 x 3 os cacos enchiam a tela)
            n = 4
            grade = {}
            for i in range(n + 1):
                for j in range(n + 1):
                    u = i / n + (rnd.uniform(-0.08, 0.08) if 0 < i < n else 0)
                    v = j / n + (rnd.uniform(-0.08, 0.08) if 0 < j < n else 0)
                    grade[(i, j)] = (u, v)
            for i in range(n):
                for j in range(n):
                    a, b, c, d = grade[(i, j)], grade[(i + 1, j)], grade[(i + 1, j + 1)], grade[(i, j + 1)]
                    for tri in ((a, b, c), (a, c, d)):
                        cu = sum(t[0] for t in tri) / 3
                        cv = sum(t[1] for t in tri) / 3
                        centro_j = BM.jogo_para_blender(bx + cu, by + cv, 0.5, CENTRO)
                        vs = []
                        for (u, v) in tri:
                            p = BM.jogo_para_blender(bx + u, by + v, 0.5, CENTRO)
                            vs.append((p[0] - centro_j[0], p[1] - centro_j[1], p[2] - centro_j[2]))
                        me2 = bpy.data.meshes.new(f"caco_{bx}_{by}_{len(cacos)}")
                        me2.from_pydata(vs, [], [(0, 1, 2)])
                        uv2 = me2.uv_layers.new(name="UVMap")
                        for k in range(3):
                            uv2.data[k].uv = tri[k]
                        me2.materials.append(_material_caco())
                        o2 = bpy.data.objects.new(me2.name, me2)
                        col.objects.link(o2)
                        o2.location = centro_j
                        cacos.append(o2)
    return paineis, cacos


def _estoura(sc, paineis, cacos, cam_bl):
    """No quadro F_VIDRO os painéis somem e os cacos voam para a câmera (e um pouco para os lados), girando e caindo."""
    for p in paineis:
        p.hide_render = False
        p.keyframe_insert("hide_render", frame=F_VIDRO - 1)
        p.hide_viewport = False
        p.keyframe_insert("hide_viewport", frame=F_VIDRO - 1)
        p.hide_render = True
        p.keyframe_insert("hide_render", frame=F_VIDRO)
        p.hide_viewport = True
        p.keyframe_insert("hide_viewport", frame=F_VIDRO)
    rnd = random.Random(11)
    fps = sc.render.fps
    for c in cacos:
        c.hide_render = True
        c.keyframe_insert("hide_render", frame=F_VIDRO - 1)
        c.hide_render = False
        c.keyframe_insert("hide_render", frame=F_VIDRO)
        p0 = np.array(c.location)
        # para a câmera (-Y do Blender é o sul do jogo, para dentro do quarto) e espalhado
        alvo = np.array(cam_bl) - p0
        alvo /= np.linalg.norm(alvo)
        vel = alvo * rnd.uniform(9.0, 16.0) + np.array([rnd.uniform(-3, 3), rnd.uniform(-1, 1), rnd.uniform(-1.5, 3.0)])
        giro = np.array([rnd.uniform(-25, 25), rnd.uniform(-25, 25), rnd.uniform(-25, 25)])
        for k in range(0, 18):
            t = k / fps
            pos = p0 + vel * t + np.array([0, 0, -4.9 * t * t])
            c.location = tuple(pos)
            c.rotation_euler = tuple(giro * t)
            c.keyframe_insert("location", frame=F_VIDRO + k)
            c.keyframe_insert("rotation_euler", frame=F_VIDRO + k)
        c.location = tuple(p0)
        c.rotation_euler = (0, 0, 0)
        c.keyframe_insert("location", frame=F_VIDRO - 1)
        c.keyframe_insert("rotation_euler", frame=F_VIDRO - 1)


def _clarao(sc, col):
    """O clarão da segunda explosão (a noroeste, no horizonte): a luz que pisca e some, e a bola que brilha lá longe."""
    ld = bpy.data.lights.new("DD_clarao", "SUN")
    ld.color = (1.0, 0.82, 0.62)
    ld.angle = math.radians(3)
    ob = bpy.data.objects.new("DD_clarao", ld)
    col.objects.link(ob)
    az, el = 318.0, 2.0
    ob.rotation_euler = (math.radians(90 - el), 0, math.radians(180 - az))
    for f, e in ((0, 0.0), (F_FLASH - 1, 0.0), (F_FLASH, 60.0), (F_FLASH + 2, 35.0), (F_FLASH + 6, 12.0), (F_FLASH + 16, 3.0),
                 (F_FLASH + 40, 0.6), (F_FLASH + 90, 0.0)):
        ld.energy = e
        ld.keyframe_insert("energy", frame=f)
    # a bola de fogo: uma esfera que brilha, a 3 km
    me = bpy.data.meshes.new("DD_bola")
    bm = bmesh.new()
    bmesh.ops.create_uvsphere(bm, u_segments=24, v_segments=12, radius=1.0)
    bm.to_mesh(me)
    bm.free()
    m = bpy.data.materials.new("DD_bola")
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    out = nt.nodes.new("ShaderNodeOutputMaterial")
    emi = nt.nodes.new("ShaderNodeEmission")
    emi.inputs["Color"].default_value = (1.0, 0.75, 0.45, 1)
    nt.links.new(emi.outputs[0], out.inputs["Surface"])
    for f, e in ((0, 0.0), (F_FLASH - 1, 0.0), (F_FLASH, 400.0), (F_FLASH + 4, 160.0), (F_FLASH + 14, 40.0), (F_FLASH + 60, 8.0),
                 (F_FLASH + 108, 4.0)):
        emi.inputs["Strength"].default_value = e
        emi.inputs["Strength"].keyframe_insert("default_value", frame=f)
    me.materials.append(m)
    bola = bpy.data.objects.new("DD_bola", me)
    col.objects.link(bola)
    d = 3000.0
    a = math.radians(az)
    bola.location = (d * math.sin(a), d * math.cos(a), 20.0)
    bola.scale = (90, 90, 70)
    for f, s in ((F_FLASH, 0.4), (F_FLASH + 20, 1.0), (F_FLASH + 108, 1.25)):
        bola.scale = (90 * s, 90 * s, 70 * s)
        bola.keyframe_insert("scale", frame=f)


def _onda(sc, col):
    """A parede de poeira da onda de choque: entra no horizonte norte e chega à janela no quadro F_ONDA1."""
    ob = BC.poeira_em_caixa(sc, (0.0, 240.0, 20.0), tamanho=(420.0, 30.0, 44.0), densidade=0.35, cor=(0.55, 0.45, 0.36),
                            anisotropia=0.2, nome="DD_onda")
    if ob.name not in col.objects:
        col.objects.link(ob)
    for f, y in ((0, 900.0), (F_ONDA0, 240.0), (F_ONDA1, 2.0), (F_ONDA1 + 10, -40.0)):
        ob.location = (0.0, y, 20.0)
        ob.keyframe_insert("location", frame=f)
    # a poeira do quarto engrossa quando o vidro estoura
    m = bpy.data.materials.get("DD_poeira_quarto")
    if m:
        vol = [n for n in m.node_tree.nodes if n.bl_idname == "ShaderNodeVolumePrincipled"][0]
        for f, d in ((F_VIDRO - 1, 0.012), (F_VIDRO + 2, 0.25), (F_FIM, 0.6)):
            vol.inputs["Density"].default_value = d
            vol.inputs["Density"].keyframe_insert("default_value", frame=f)
    return ob


def _camera(sc):
    """A câmera: anda do fundo do quarto até a janela (0 a 240), o tremor do clarão, e o empurrão da onda (250 a 273)."""
    cam = BC.camera_jogo(sc, 0.5, PISO, 5.8, yaw=180, pitch=-1, centro=CENTRO, angulo_vertical=72)
    info = BCam.caminhar(sc, cam, None, CENTRO, [(0.5, PISO, 5.8), (0.5, PISO, 4.2), (0.5, PISO, 2.6), (0.5, PISO, 1.75)],
                         [(0.0, 180.0, -1.0), (0.5, 181.0, -4.0), (1.0, 183.0, -7.5)], 0, F_VIDRO - 1, cadencia=1.2,
                         balanco=0.012, lateral=0.006, tremor=0.12, semente=4)
    # o tremor do clarão: somado à rotação (os quadros-chave já existem; mexe no valor de cada um)
    rnd = random.Random(5)
    for f in range(F_FLASH, F_FLASH + 14):
        sc.frame_set(f)
        k = math.exp(-(f - F_FLASH) / 4.0)
        r = cam.rotation_euler
        cam.rotation_euler = (r[0] + math.radians(rnd.uniform(-1.2, 1.2)) * k, r[1] + math.radians(rnd.uniform(-0.8, 0.8)) * k,
                              r[2] + math.radians(rnd.uniform(-1.2, 1.2)) * k)
        cam.keyframe_insert("rotation_euler", frame=f)
    # o empurrão: a câmera recua ~1,6 m e treme forte
    sc.frame_set(F_VIDRO - 1)
    base_loc = np.array(cam.location)
    base_rot = np.array(cam.rotation_euler)
    for f in range(F_VIDRO, F_FIM + 1):
        t = (f - F_VIDRO) / (F_FIM - F_VIDRO)
        recua = 1.6 * (1 - (1 - t) ** 3)
        k = 1.0 - 0.6 * t
        cam.location = tuple(base_loc + np.array([rnd.uniform(-0.06, 0.06) * k, -recua, rnd.uniform(-0.05, 0.05) * k]))
        cam.rotation_euler = tuple(base_rot + np.radians([rnd.uniform(-3, 3) * k + 4 * t, rnd.uniform(-2, 2) * k, rnd.uniform(-3, 3) * k]))
        cam.keyframe_insert("location", frame=f)
        cam.keyframe_insert("rotation_euler", frame=f)
    return cam, info


def montar(salvar=True, amostras=48):
    sc = _limpar("DD_intro")
    sc.frame_start, sc.frame_end = 0, F_FIM
    col = bpy.data.collections.new("DD_intro_extras")
    sc.collection.children.link(col)
    BM.carregar(MUNDO, colecao="intro_casa", centro=CENTRO)
    BC.qualidade(sc, 1080, 1920, amostras=amostras, por_cento=100)
    BC.ceu_poeira(sc, horizonte=(0.95, 0.55, 0.28), meio=(0.62, 0.45, 0.42), zenite=(0.22, 0.28, 0.42), forca=1.2, elevacao=6.0,
                  azimute=300.0, forca_sol=4.5, cor_sol=(1.0, 0.6, 0.32), halo=(1.0, 0.7, 0.4), forca_halo=4.0)
    BC.poeira_em_caixa(sc, (0, -100, 20), tamanho=(300, 320, 80), densidade=0.002, cor=(0.95, 0.75, 0.55), queda=25)
    BC.poeira_em_caixa(sc, BM.jogo_para_blender(0, PISO + 2.5, 3.5, CENTRO), tamanho=(7.8, 6.8, 4.8), densidade=0.012,
                       cor=(1.0, 0.9, 0.8), nome="DD_poeira_quarto")
    sc.view_settings.exposure = -0.3
    # o desfoque de movimento (o obturador de cinema): o rastro dos cacos e do tremor
    sc.render.use_motion_blur = True
    sc.render.motion_blur_shutter = 0.5
    ee = sc.eevee
    ee.volumetric_end = 1600.0
    ee.volumetric_tile_size = "4"
    # a lanterna do teto: a luz quente do quarto
    ll = bpy.data.lights.new("DD_lanterna", "POINT")
    ll.energy = 35.0
    ll.color = (1.0, 0.7, 0.4)
    ll.shadow_soft_size = 0.15
    lo = bpy.data.objects.new("DD_lanterna", ll)
    col.objects.link(lo)
    lo.location = BM.jogo_para_blender(0.5, PISO + 3.4, 3.5, CENTRO)
    paineis, cacos = _vidraca(sc, col)
    cam, info = _camera(sc)
    olho = BM.jogo_para_blender(0.5, PISO + BC.OLHO, 3.0, CENTRO)
    _estoura(sc, paineis, cacos, olho)
    _clarao(sc, col)
    _onda(sc, col)
    pasta_cog = os.path.join(PASTA, "cogumelo")
    if os.path.isdir(pasta_cog) and any(f.endswith(".png") for f in os.listdir(pasta_cog)):
        BG.placa(sc, pasta_cog, olho, azimute=11.0, distancia=1300.0, f_ini=0)
    sc.render.image_settings.file_format = "PNG"
    sc.render.image_settings.color_mode = "RGB"
    sc.render.filepath = os.path.join(PASTA, "quadros", "intro", "i_")
    sc.render.use_overwrite = False
    sc.render.use_placeholder = True
    caminho = os.path.join(PASTA, "blend", "intro.blend")
    if salvar:
        bpy.ops.wm.save_as_mainfile(filepath=caminho, copy=True)
    return {"cena": sc.name, "camera": info, "cacos": len(cacos), "blend": caminho if salvar else None}
