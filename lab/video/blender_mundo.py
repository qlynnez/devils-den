# -*- coding: utf-8 -*-
"""Leva para o Blender a malha que o importador do mundo escreveu (lab/video/mundo.py), com os materiais (17/10/2026).

Roda DENTRO do Blender (pelo MCP ou pelo blender -b -P):

    import sys; sys.path.insert(0, r"...\\lab\\video"); import blender_mundo as BM
    BM.carregar(r"...\\.devilsden-build\\video\\mundo\\NOME\\NOME.npz", colecao="cena_x")

O eixo: o jogo tem x leste, y para cima e z sul; o Blender tem z para cima. O ponto (x, y, z) do jogo vai para (x, -z, y),
uma rotação (a face continua virada para fora). 1 bloco = 1 metro.

Os materiais (um por tipo de superfície, para o EEVEE compilar poucos shaders):
- DD_blocos: o atlas dos blocos com o filtro "Closest" (o pixel nítido do jogo), as propriedades de cada texel (a aspereza, o
  metal, o brilho próprio e o vidro, do NOME_props.png), um relevo leve pelo brilho do texel (o ar de "pacote de texturas PBR") e o
  vidro de verdade: o vidro inteiro vira lâmina que reflete e refrata; o furo do vidro quebrado continua furo;
- DD_liquidos: o atlas na lâmina dos líquidos, lisa e com reflexo;
- DD_veiculos: o atlas dos veículos (a pintura com brilho, a ferrugem áspera, os vidros que refletem).
⚑ O Blender do dono está em português: os nós novos nascem com o nome traduzido; o código acha o nó pelo tipo, nunca pelo nome.
"""
import os

import bpy
import numpy as np


def _img(caminho, nao_cor=False):
    nome = os.path.basename(caminho)
    im = bpy.data.images.get(nome)
    if im is None or im.filepath != caminho:
        im = bpy.data.images.load(caminho, check_existing=True)
    im.colorspace_settings.name = "Non-Color" if nao_cor else "sRGB"
    try:
        im.alpha_mode = "STRAIGHT"
    except Exception:  # noqa: BLE001
        pass
    return im


def _no(nt, tipo, x, y, **kw):
    n = nt.nodes.new(tipo)
    n.location = (x, y)
    for k, v in kw.items():
        setattr(n, k, v)
    return n


def _entrada(n, *nomes):
    for nome in nomes:
        if nome in n.inputs:
            return n.inputs[nome]
    raise KeyError(f"{n.bl_idname}: nenhuma entrada {nomes}")


def material_de_atlas(nome, atlas, props, liquido=False, veiculo=False):
    m = bpy.data.materials.get(nome) or bpy.data.materials.new(nome)
    m.use_nodes = True
    nt = m.node_tree
    nt.nodes.clear()
    saida = _no(nt, "ShaderNodeOutputMaterial", 900, 0)
    bsdf = _no(nt, "ShaderNodeBsdfPrincipled", 550, 0)
    nt.links.new(bsdf.outputs[0], saida.inputs["Surface"])
    uv = _no(nt, "ShaderNodeUVMap", -900, 0)
    tex = _no(nt, "ShaderNodeTexImage", -650, 200, interpolation="Closest", extension="EXTEND")
    tex.image = _img(atlas)
    pr = _no(nt, "ShaderNodeTexImage", -650, -200, interpolation="Closest", extension="EXTEND")
    pr.image = _img(props, nao_cor=True)
    nt.links.new(uv.outputs[0], tex.inputs[0])
    nt.links.new(uv.outputs[0], pr.inputs[0])
    sep = _no(nt, "ShaderNodeSeparateColor", -380, -200)
    nt.links.new(pr.outputs["Color"], sep.inputs[0])
    # a aspereza e o metal
    nt.links.new(sep.outputs[0], _entrada(bsdf, "Roughness"))
    nt.links.new(sep.outputs[1], _entrada(bsdf, "Metallic"))
    # o brilho próprio (a lava, a luz acesa): a cor do texel, forte
    emi = _no(nt, "ShaderNodeMath", -150, -380, operation="MULTIPLY")
    emi.inputs[1].default_value = 6.0
    nt.links.new(sep.outputs[2], emi.inputs[0])
    nt.links.new(tex.outputs["Color"], _entrada(bsdf, "Emission Color"))
    nt.links.new(emi.outputs[0], _entrada(bsdf, "Emission Strength"))
    # o vidro: o alfa do props marca o texel de vidro
    vid = pr.outputs["Alpha"]
    # a cor: no vidro limpo (alfa 0 da textura), um cinza claro esverdeado; no resto, a do texel
    mix = _no(nt, "ShaderNodeMix", -150, 260, data_type="RGBA")
    mix.inputs["Factor"].default_value = 1.0
    nt.links.new(tex.outputs["Alpha"], mix.inputs["Factor"])
    mix.inputs[6].default_value = (0.82, 0.86, 0.84, 1.0)
    nt.links.new(tex.outputs["Color"], mix.inputs[7])
    nt.links.new(mix.outputs[2], _entrada(bsdf, "Base Color"))
    # ⛑ 17/10/2026: o vidro por TRANSMISSÃO saiu leitoso (a refração por tela do EEVEE não acha o que está atrás da vidraça e
    # devolve só o céu). O vidro limpo agora é o de jogo atual: quase transparente (alfa 0,14), liso e com reflexo; o caixilho e
    # a sujeira da textura continuam opacos; o furo do vidro quebrado continua furo (o props sem a marca de vidro ali).
    corte = _no(nt, "ShaderNodeMath", -150, 450, operation="GREATER_THAN")
    corte.inputs[1].default_value = 0.5
    nt.links.new(tex.outputs["Alpha"], corte.inputs[0])
    vidcorte = _no(nt, "ShaderNodeMath", -150, 600, operation="GREATER_THAN")
    vidcorte.inputs[1].default_value = 0.5
    nt.links.new(vid, vidcorte.inputs[0])
    lamina = _no(nt, "ShaderNodeMath", 60, 600, operation="MULTIPLY")
    lamina.inputs[1].default_value = 0.14
    nt.links.new(vidcorte.outputs[0], lamina.inputs[0])
    junta = _no(nt, "ShaderNodeMath", 60, 450, operation="MAXIMUM")
    nt.links.new(corte.outputs[0], junta.inputs[0])
    nt.links.new(lamina.outputs[0], junta.inputs[1])
    nt.links.new(junta.outputs[0], _entrada(bsdf, "Alpha"))
    # o relevo do pixel (a luminância vira altura): o ar de pacote de texturas com relevo
    if not liquido:
        lum = _no(nt, "ShaderNodeRGBToBW", -150, -60)
        nt.links.new(tex.outputs["Color"], lum.inputs[0])
        bump = _no(nt, "ShaderNodeBump", 300, -250)
        bump.inputs["Strength"].default_value = 0.22 if not veiculo else 0.08
        bump.inputs["Distance"].default_value = 0.02
        nt.links.new(lum.outputs[0], bump.inputs["Height"])
        nt.links.new(bump.outputs[0], _entrada(bsdf, "Normal"))
    else:
        bsdf.inputs["Roughness"].default_value = 0.05
        for l in list(nt.links):
            if l.to_node == bsdf and l.to_socket.name == "Roughness":
                nt.links.remove(l)
    m.surface_render_method = "DITHERED"
    m.use_raytrace_refraction = True
    m.thickness_mode = "SLAB"
    m.use_backface_culling = False
    return m


def _malha(nome, v, faces, uv, mat, materiais):
    """Uma malha com as faces pedidas (os vértices que elas usam, renumerados)."""
    usados, inv = np.unique(faces.reshape(-1), return_inverse=True)
    vv = v[usados]
    ff = inv.reshape(-1, 4)
    me = bpy.data.meshes.new(nome)
    me.vertices.add(len(vv))
    me.vertices.foreach_set("co", vv.reshape(-1))
    n = len(ff)
    me.loops.add(n * 4)
    me.loops.foreach_set("vertex_index", ff.reshape(-1).astype(np.int32))
    me.polygons.add(n)
    me.polygons.foreach_set("loop_start", np.arange(0, n * 4, 4, dtype=np.int32))
    me.polygons.foreach_set("loop_total", np.full(n, 4, np.int32))
    camada = me.uv_layers.new(name="UVMap")
    camada.data.foreach_set("uv", uv.reshape(-1).astype(np.float32))
    me.polygons.foreach_set("material_index", mat.astype(np.int32))
    me.validate(clean_customdata=False)
    me.update()
    for m in materiais:
        me.materials.append(m)
    return me


def carregar(npz, colecao="mundo_importado", nome=None, centro=(0, 0, 0), ladrilhos=True):
    """Cria os objetos da malha (um por ladrilho de 64 x 64 blocos, ou um só), com os três materiais, e devolve o resumo.
    'centro' (x, y, z do jogo) vai para a origem do Blender: a cena fica perto do zero (as coordenadas de 17 mil metros tiram
    precisão da sombra e da profundidade)."""
    pasta = os.path.dirname(npz)
    base = os.path.splitext(os.path.basename(npz))[0]
    nome = nome or base
    d = np.load(npz)
    verts, faces, uv, mat = d["verts"], d["faces"], d["uv"], d["mat"]
    origem = d["origem"]
    # o eixo do jogo para o do Blender: (x, y, z) -> (x, -z, y)
    v = np.empty_like(verts)
    v[:, 0] = verts[:, 0]
    v[:, 1] = -verts[:, 2]
    v[:, 2] = verts[:, 1]
    atlas = os.path.join(pasta, f"{base}_atlas.png")
    props = os.path.join(pasta, f"{base}_props.png")
    materiais = [material_de_atlas(f"DD_blocos_{base}", atlas, props), material_de_atlas(f"DD_liquidos_{base}", atlas, props, liquido=True)]
    va = os.path.join(pasta, f"{base}_veiculos.png")
    if os.path.exists(va):
        materiais.append(material_de_atlas(f"DD_veiculos_{base}", va, os.path.join(pasta, f"{base}_veiculos_props.png"), veiculo=True))
    else:
        materiais.append(materiais[0])
    col = bpy.data.collections.get(colecao)
    if col is None:
        col = bpy.data.collections.new(colecao)
        bpy.context.scene.collection.children.link(col)
    uv4 = uv.reshape(-1, 4, 2)
    lugar = jogo_para_blender(origem[0], origem[1], origem[2], centro)
    objetos = []
    separados = {}
    lad = d["ladrilho"] if "ladrilho" in d.files else None
    if "grupo" in d.files and int(d["grupo"].max(initial=0)) > 0:
        # (21/10/2026, o Trailer 2) os objetos separados pelo --separar do importador: cada grupo vira um objeto com a origem no
        # pivô dele; o eixo (no Blender) e o ângulo de aberto ficam nas propriedades dd_eixo e dd_angulo, para a cena animar
        import json
        resumo = json.load(open(os.path.join(pasta, f"{base}.json"), encoding="utf-8"))
        grp = d["grupo"]
        for g in resumo.get("grupos", []):
            idx = np.flatnonzero(grp == g["id"])
            if not len(idx):
                continue
            px, py, pz = g["pivo"]
            rel = np.array([px - origem[0], -(pz - origem[2]), py - origem[1]], np.float32)
            me = _malha(f"{nome}_{g['rotulo']}", v - rel, faces[idx], uv4[idx], mat[idx], materiais)
            ob = bpy.data.objects.new(me.name, me)
            col.objects.link(ob)
            ob.location = (lugar[0] + float(rel[0]), lugar[1] + float(rel[1]), lugar[2] + float(rel[2]))
            ex, ey, ez = g["eixo"]
            ob["dd_eixo"] = (float(ex), float(-ez), float(ey))
            ob["dd_angulo"] = float(g["angulo"])
            ob["dd_rotulo"] = g["rotulo"]
            separados[g["rotulo"]] = ob.name
        manter = grp == 0
        faces, uv4, mat = faces[manter], uv4[manter], mat[manter]
        lad = lad[manter] if lad is not None else None
    if ladrilhos and lad is not None:
        ordem = np.argsort(lad, kind="stable")
        valores, inicios = np.unique(lad[ordem], return_index=True)
        fins = list(inicios[1:]) + [len(ordem)]
        for val, a, b in zip(valores, inicios, fins):
            idx = ordem[a:b]
            me = _malha(f"{nome}_{int(val)}", v, faces[idx], uv4[idx], mat[idx], materiais)
            ob = bpy.data.objects.new(me.name, me)
            col.objects.link(ob)
            ob.location = lugar
            objetos.append(ob.name)
    else:
        me = _malha(nome, v, faces, uv4, mat, materiais)
        ob = bpy.data.objects.new(nome, me)
        col.objects.link(ob)
        ob.location = lugar
        objetos.append(ob.name)
    return {"objetos": len(objetos), "primeiro": objetos[0], "faces": int(len(faces)), "vertices": int(len(v)),
            "origem_jogo": [int(x) for x in origem], "colecao": col.name, "separados": separados}


def jogo_para_blender(x, y, z, centro=(0, 0, 0)):
    """Um ponto do jogo (x, y, z) no Blender, com o 'centro' da cena na origem."""
    return (float(x - centro[0]), float(-(z - centro[2])), float(y - centro[1]))
