# -*- coding: utf-8 -*-
"""O TRAILER 3, o posto (os planos 8 a 11; 23/10/2026, o lote 3a da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md, a
seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_posto.py montar        # monta a cena e salva <trailer-03>\\blend\\posto.blend
    python lab/video/trailer03_posto.py conferir      # 3 quadros em baixa por plano e a folha (a VN com a prévia verde ao lado)

O LUGAR (lido nos dados do mundo, 23/10/2026): o posto 0 da metrópole do centro. A cobertura com as 2 bombas fica a oeste (as bombas em
(-2268, 71, -4898), viradas para o oeste, e (-2268, 71, -4893), para o leste; 2 blocos de altura); a LOJA a leste: o miolo de x -2261 a
-2256 e z -4898 a -4894, o piso em 70, o teto em 73, a fachada de vidro (quebrado) no norte (z -4899) com o vão da porta em x -2260 a
-2257; as prateleiras de parede no leste (x -2256, z -4898 a -4896) e uma no canto noroeste; o balcão no meio (z -4896, x -2260 a
-2257: o freezer, o caixa, o balcão); atrás dele o corredor de 1 m (z -4895) e, encostados na parede sul, a geladeira tombada (-2260) e
os 2 ARMÁRIOS DE AÇO (-2259, o inteiro, e -2257, o gasto; 0,875 x 1,625 m, 2 portas, viradas para o norte). O telhado (a laje em 73, o
topo em 74) tem a platibanda vermelha de 1 m na frente (y 74, z -4899).

OS PLANOS: 8, no preto, o clique: a lanterna acende de perto na bomba (1ª pessoa, sem o braço); 9, a 1ª pessoa atrás do balcão: o feixe
varre as prateleiras, ele se agacha, o pé de cabra força a porta do armário (o _1, separado pelo --separar: a folha da porta sai da
malha dele e o miolo se abre), a mão tira a bateria (o modelo nosso); 10, a VISÃO NOTURNA de longe, pela vitrine: o soldado inteiro,
pequeno, com o feixe, e no telhado a criatura que não estava lá (o vazio: dd_vn = 1); 11, a mão guarda a bateria na mochila e o feixe
vira para a porta. As peças comuns (a noite, a lanterna, a VN, as câmeras, o motor) vêm do lab/video/trailer03.py.
"""
import json
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = os.path.join(PASTA, "blend", "posto.blend")
NPZ = os.path.join(PASTA, "mundo", "posto", "posto.npz")
CENTRO = (-2260, 70, -4896)
PLANOS = [8, 9, 10, 11]
ARMARIO = (-2259, 70, -4894)            # o canto do bloco do armário que o pé de cabra força (o inteiro, virado para o norte)
SOLDADO = (-2258.4, 70.0, -4894.78)     # os pés do soldado no plano 10 (no corredor atrás do balcão, olhando o armário)
CRIATURA = (-2258.2, 74.0, -4897.6)     # os pés da criatura no telhado (1,4 m atrás da platibanda)
VN_IR_GRAUS = 7.0                       # (5b) o iluminador do 10 mira acima da lente: o entulho perto, no pé do quadro, fica fora do cone


def b(p):
    return T.para_blender(p, CENTRO)


def mpx(mx, my, mz):
    """Um ponto do modelo do armário (em pixels de 1/16 de bloco) no Blender."""
    return b((ARMARIO[0] + mx / 16.0, ARMARIO[1] + my / 16.0, ARMARIO[2] + mz / 16.0))


def caixa_px(x0, y0, z0, x1, y1, z1):
    """A caixa do modelo (px) como (centro, tamanho) no Blender (x = x; y = -z do jogo; z = y do jogo)."""
    return mpx((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2), ((x1 - x0) / 16.0, (z1 - z0) / 16.0, (y1 - y0) / 16.0)


# ======================================================================================== os objetos (arte nossa)
def pe_de_cabra(col):
    """O pé de cabra (~70 cm): a barra pintada de vermelho escuro, gasta, as pontas de aço nu; a unha (o gancho) atrás, junto do punho, e
    a ponta chata dobrada na frente. Nasce ao longo de -Z (a frente), o punho na origem."""
    tinta = T.mat_simples("DD_pe_de_cabra_tinta", (0.20, 0.025, 0.018), 0.48, 0.2, relevo=0.25, escala_relevo=90.0)
    aco = T.mat_simples("DD_pe_de_cabra_aco", (0.42, 0.41, 0.39), 0.32, 1.0, relevo=0.2, escala_relevo=140.0)
    s = 0.021
    lista = [((0, 0, -0.27), (s, s, 0.56), 0), ((0, 0, -0.585), (s * 1.05, s * 0.7, 0.07), 1),
             ((0, -0.012, -0.64), (s * 1.1, s * 0.45, 0.05), 1),                                   # a ponta chata, dobrada
             ((0, 0, 0.04), (s, s, 0.08), 1), ((0, 0.03, 0.095), (s, 0.05, s), 1), ((0, 0.06, 0.075), (s * 0.9, s, 0.05), 1)]
    ob = T.caixas("DD_pe_de_cabra", lista, col, tinta, mats=[tinta, aco])
    return ob


def textura_rotulo():
    """O rótulo da bateria (32 x 12): o amarelo gasto em cima, a faixa preta com '12V' em branco, o cinza embaixo."""
    import numpy as np
    im = np.zeros((12, 32, 3), np.uint8)
    im[:4] = (176, 142, 24)
    im[4:9] = (18, 18, 18)
    im[9:] = (92, 92, 88)
    letras = {"1": ["010", "110", "010", "010", "111"], "2": ["111", "001", "111", "100", "111"], "V": ["101", "101", "101", "101", "010"]}
    x = 11
    for ch in "12V":
        for j, linha in enumerate(letras[ch]):
            for i, c in enumerate(linha):
                if c == "1":
                    im[4 + j, x + i] = (230, 230, 222)
        x += 4
    rng = np.random.default_rng(3)
    im = np.clip(im.astype(float) * (1 + rng.normal(0, 0.08, (12, 32, 1))), 0, 255).astype(np.uint8)
    return im


def bateria(col, nome="DD_bateria"):
    """A bateria de carro (o modelo nosso, simples): a caixa de plástico preto (26 x 17,5 x 17 cm), a tampa, os 2 polos de chumbo com as
    capas (vermelha no +, preta no -), a alça e o rótulo na frente. A origem no meio do fundo."""
    bpy = T._bpy()
    plast = T.mat_simples("DD_bateria_plastico", (0.028, 0.028, 0.03), 0.42, relevo=0.15, escala_relevo=70.0)
    tampa = T.mat_simples("DD_bateria_tampa", (0.045, 0.045, 0.048), 0.5)
    chumbo = T.mat_simples("DD_bateria_chumbo", (0.33, 0.33, 0.32), 0.38, 0.85, relevo=0.3, escala_relevo=200.0)
    verm = T.mat_simples("DD_bateria_capa_vermelha", (0.42, 0.02, 0.015), 0.4)
    lista = [((0, 0, 0.085), (0.26, 0.175, 0.17), 0), ((0, 0, 0.18), (0.262, 0.177, 0.02), 1),
             ((0.085, 0.045, 0.2), (0.024, 0.024, 0.022), 2), ((-0.085, 0.045, 0.2), (0.024, 0.024, 0.022), 2),
             ((0.085, 0.045, 0.214), (0.03, 0.03, 0.01), 3), ((-0.085, 0.045, 0.214), (0.03, 0.03, 0.01), 1),
             ((0.0, -0.02, 0.198), (0.16, 0.014, 0.007), 1), ((0.075, -0.02, 0.193), (0.012, 0.014, 0.012), 1),
             ((-0.075, -0.02, 0.193), (0.012, 0.014, 0.012), 1)]
    ob = T.caixas(nome, lista, col, plast, mats=[plast, tampa, chumbo, verm])
    # o rótulo: uma lâmina na face da frente (-Y), com a textura
    m, nt = T.mat_novo("DD_bateria_rotulo")
    out = T.no(nt, "ShaderNodeOutputMaterial", 500, 0)
    bs = T.no(nt, "ShaderNodeBsdfPrincipled", 250, 0)
    bs.inputs["Roughness"].default_value = 0.55
    tx = T.no(nt, "ShaderNodeTexImage", -100, 0, interpolation="Closest")
    tx.image = T.imagem("DD_bateria_rotulo", textura_rotulo())
    nt.links.new(tx.outputs["Color"], bs.inputs["Base Color"])
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    me = bpy.data.meshes.new(nome + "_rotulo")
    w, h, y = 0.2, 0.075, -0.0878
    me.from_pydata([(-w / 2, y, 0.05), (w / 2, y, 0.05), (w / 2, y, 0.05 + h), (-w / 2, y, 0.05 + h)], [], [(0, 1, 2, 3)])
    uv = me.uv_layers.new(name="UVMap")
    for li, c in zip(range(4), ((0, 0), (1, 0), (1, 1), (0, 1))):
        uv.data[li].uv = c
    me.materials.append(m)
    rot = bpy.data.objects.new(nome + "_rotulo", me)
    col.objects.link(rot)
    rot.parent = ob
    return ob


def armario(col, sep):
    """O armário que o pé de cabra força (o _1 do --separar): a folha da porta da DIREITA (vista de frente: a do oeste, x 1,5 a 7,8 px,
    a dobradiça na borda oeste) sai da malha dele para um objeto filho de um vazio na dobradiça; a face da frente do corpo (inteira, atrás
    das duas portas) sai, e o miolo nosso entra: o fundo, os lados, o teto, o piso e as 2 prateleiras (as do modelo aberto do jogo, em
    y 9 e 17 px), o aço escuro. Devolve o vazio da dobradiça."""
    bpy = T._bpy()
    import bmesh
    from mathutils import Matrix
    ob = bpy.data.objects[sep["armario_de_aco_1"]]
    bpy.context.view_layer.update()            # ⛑ o objeto recém-criado ainda tem a matriz do mundo vazia
    mw = ob.matrix_basis.copy()

    def modelo(co):
        w = mw @ co
        gx, gy, gz = w.x + CENTRO[0], w.z + CENTRO[1], -w.y + CENTRO[2]
        return (gx - ARMARIO[0]) * 16, (gy - ARMARIO[1]) * 16, (gz - ARMARIO[2]) * 16

    def eh_porta(f):
        mx, my, mz = modelo(f.calc_center_median())
        return 1.4 <= mx <= 7.9 and 0.9 <= my <= 25.1 and 2.1 <= mz <= 3.05

    def eh_frente(f):
        xs = [modelo(v.co)[0] for v in f.verts]
        zs = [modelo(v.co)[2] for v in f.verts]
        return max(abs(z - 3.0) for z in zs) < 0.05 and min(xs) < 1.45 and max(xs) > 14.5

    me_porta = ob.data.copy()
    bm2 = bmesh.new()
    bm2.from_mesh(me_porta)
    bmesh.ops.delete(bm2, geom=[f for f in bm2.faces if not eh_porta(f)], context="FACES")
    bm2.to_mesh(me_porta)
    bm2.free()
    bm = bmesh.new()
    bm.from_mesh(ob.data)
    tirar = [f for f in bm.faces if eh_porta(f) or eh_frente(f)]
    print("ARMARIO porta", len(bm.faces) - len([f for f in bm.faces if not eh_porta(f)]), "faces; a frente:",
          len([f for f in bm.faces if eh_frente(f)]), flush=True)
    bmesh.ops.delete(bm, geom=tirar, context="FACES")
    bm.to_mesh(ob.data)
    bm.free()
    dob = bpy.data.objects.new("DD_armario_dobradica", None)
    col.objects.link(dob)
    dob.empty_display_size = 0.1
    dob.location = mpx(1.5, 0.0, 2.8)
    porta = bpy.data.objects.new("DD_armario_porta", me_porta)
    col.objects.link(porta)
    porta.parent = dob
    porta.matrix_parent_inverse = Matrix.Translation(dob.location).inverted()
    porta.matrix_basis = mw
    # o miolo (o aço escuro, gasto) e as prateleiras
    aco = T.mat_simples("DD_armario_miolo", (0.035, 0.045, 0.055), 0.55, 0.6, relevo=0.35, escala_relevo=50.0)
    T.caixas("DD_armario_miolo", [caixa_px(1.6, 0.8, 14.9, 14.4, 25.2, 15.0), caixa_px(1.6, 0.8, 3.0, 2.0, 25.2, 15.0),
                                  caixa_px(14.0, 0.8, 3.0, 14.4, 25.2, 15.0), caixa_px(1.6, 24.9, 3.0, 14.4, 25.3, 15.0),
                                  caixa_px(1.6, 0.7, 3.0, 14.4, 1.0, 15.0), caixa_px(2.0, 9.0, 3.5, 14.0, 9.5, 14.4),
                                  caixa_px(2.0, 17.0, 3.5, 14.0, 17.5, 14.4)], col, aco)
    # o que mais tem lá dentro: uma caixa de papelão em cima, uma lata, um pano
    papelao = T.mat_simples("DD_papelao", (0.20, 0.13, 0.07), 0.9)
    lata = T.mat_simples("DD_lata", (0.25, 0.2, 0.12), 0.45, 0.8, relevo=0.3)
    pano = T.mat_simples("DD_pano", (0.11, 0.1, 0.08), 0.95)
    T.caixas("DD_armario_coisas", [(*caixa_px(2.5, 17.5, 5.0, 7.0, 21.5, 10.0), 0), (*caixa_px(9.5, 9.5, 5.5, 11.5, 12.5, 7.5), 1),
                                   (*caixa_px(10.0, 1.0, 4.0, 13.5, 1.9, 9.0), 2)], col, papelao, mats=[papelao, lata, pano])
    return dob, porta


# ======================================================================================== o braço da 1ª pessoa: as poses deste plano
POSES_POSTO = {
    # (o ombro no espaço da câmera, o giro do braço em graus): o mesmo jeito do lab/video/braco.py
    "encaixe": ((0.20, -0.36, -0.22), (30.0, 24.0, -6.0)),       # a ponta do pé de cabra na fresta entre as portas
    "forca": ((0.27, -0.40, -0.12), (24.0, 36.0, -14.0)),        # o tranco: puxa para a direita e para trás
    "pegar": ((0.06, -0.25, -0.54), (34.0, 10.0, -2.0)),         # a mão dentro do armário, na bateria
    "tirar": ((0.16, -0.27, -0.26), (24.0, 18.0, -6.0)),         # a bateria vindo para a luz
    "guardar": ((0.36, -0.52, 0.05), (-30.0, 40.0, -30.0)),      # para trás e para baixo: a mochila (fora do quadro)
}


def _soldado(col):
    """O soldado inteiro do plano 10 (no corredor atrás do balcão, olhando o armário) e a lanterna dele (o núcleo e o espalhado presos
    ao osso da mão esquerda, na lente da lanterna)."""
    bpy = T._bpy()
    import soldado as SD
    from mathutils import Matrix
    arm = SD.criar(col)
    SD.itens(arm, lanterna=True, pe_de_cabra=False)
    osso = arm.data.bones["mao_e"]
    pai = arm.matrix_world @ osso.matrix_local @ Matrix.Translation((0, osso.length, 0))
    luzes = T.lanterna(col, arm, "soldado", 40.0, 28.0, lugar=(0, 0, 0), giro=(0, 0, 0), osso="mao_e")
    for l in luzes:
        l.matrix_parent_inverse = Matrix.Identity(4)
        l.matrix_basis = pai.inverted() @ Matrix.Translation((6 * SD.PX, 0.0, 5.9 * SD.PX))
    arm.location = b(SOLDADO)
    pose = dict(SD.POSES["em_pe_alerta"])
    # ⛑ 23/10/2026: com o braço esticado a lanterna entrava no armário e o feixe sumia; o cotovelo dobrado (a lanterna junto do peito)
    pose.update({"tronco": (12, 0, -6), "cabeca": (18, 0, 4), "braco_e": (-28, -10, 0), "antebraco_e": (-58, 0, 0),
                 "braco_d": (-40, 8, 0), "antebraco_d": (-50, 0, 0)})
    SD.pose(arm, pose)
    return arm, luzes


def _criatura(col):
    import criatura as CR
    arm = CR.criar(col)
    CR.forma(arm, "c")
    arm.location = b(CRIATURA)
    arm.rotation_euler = (0, 0, math.radians(172))
    CR.visao_noturna(arm, True)
    arm.animation_data_create()
    arm.animation_data.action = T._bpy().data.actions.new("posto_criatura")
    p = dict(CR.POSES["de_pe"])
    for f, cab in ((361, (0, 150, 10)), (368, (0, 152, 12)), (370, (10, 172, 34)), (372, (6, 166, 28)), (377, (5, 165, 27))):
        CR.pose(arm, dict(p, cabeca=cab), f)
    return arm


# ======================================================================================== a montagem
def montar_no_blender():
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    from mathutils import Matrix, Vector
    sc = bpy.context.scene
    sc.name = "DD_posto"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ, colecao="posto", centro=CENTRO)
    col = bpy.data.collections.new("DD_posto")
    sc.collection.children.link(col)
    f8, f9, f10, f11 = (T.quadros(n) for n in PLANOS)
    T.noite(sc, col, lua=0.06, lua_azimute=200.0, lua_elevacao=15.0, f_ini=f8[0] - 2, f_fim=f11[1] + 2)
    T.chao_longe(col, 68.9 - CENTRO[1])
    # o ar da loja (a poeira fina que o feixe acende) e os ciscos; os da bomba
    ar = T.caixa("DD_ar_loja", (6.0, 5.0, 3.0), col, T.mat_poeira("DD_ar_loja", 0.035, 0.5))
    ar.location = b((-2258.5, 71.5, -4895.5))
    ar.display_type = "BOUNDS"
    T.ciscos(col, "loja", b((-2258.2, 71.2, -4895.3)), (4.5, 3.6, 2.4), n=520, semente=3, f_ini=f8[0], f_fim=f11[1])
    T.ciscos(col, "bomba", b((-2268.8, 72.2, -4897.6)), (1.6, 1.6, 1.4), n=160, semente=8, f_ini=f8[0], f_fim=f8[1])
    # o armário forçado, a bateria e o resto
    dob, porta = armario(col, res["separados"])
    bat = bateria(col, "DD_bateria")
    bat.location = b((ARMARIO[0] + 4.9 / 16, ARMARIO[1] + 9.5 / 16, ARMARIO[2] + 4.6 / 16 + 0.0875))
    bat.rotation_euler = (0, 0, math.radians(4))
    # ---------------------------------------------------------------- o plano 8: a bomba no preto, o clique
    cam8 = T.camera(col, "DD_cam_p08", 26)
    T.trilha(cam8, [(f8[0], (-2269.3, 72.42, -4897.7), (-2267.95, 72.2, -4897.5)),
                    (f8[1], (-2269.15, 72.40, -4897.65), (-2267.95, 72.18, -4897.48))], CENTRO, tremor=0.35, semente=8)
    T.marcar(sc, "p08_bomba", f8[0], cam8)
    luz8 = T.lanterna(col, cam8, "p08", 40.0, 28.0)
    po8 = T.poeira_na_camera(col, cam8, "p08", 0.03)
    T.acender(luz8, [(f8[0], 0.0), (301, 1.0), (302, 0.15), (303, 1.0), (f8[1] + 1, 0.0)])
    T.chave_vis(po8, [(301, f8[1])], f8[0], f11[1])
    T.foco(cam8, 2.8, [(f8[0], 1.3), (f8[1], 1.2)])
    # ---------------------------------------------------------------- os planos 9 e 11: a 1ª pessoa na loja (uma câmera só)
    cam = T.camera(col, "DD_cam_1p", 24)
    olho_em_pe, olho_agachado = 71.62, 71.08
    # ⛑ (o lote 5b) as prateleiras de parede têm 1 bloco (y 70 a 71, o `fatia`): o alvo em 71,0 já pega o alto delas; mais alto (71,35)
    # o feixe ia para a parede vazia. O chão aceso no pé do quadro é o feixe de quem olha para baixo (fica); o que faltava era a
    # exposição (abaixo)
    T.trilha(cam, [(f9[0], (-2257.1, olho_em_pe, -4894.72), (-2255.85, 71.0, -4896.7)),
                   (322, (-2257.4, olho_em_pe, -4894.70), (-2255.85, 70.7, -4895.9)),
                   (326, (-2258.0, 71.5, -4894.66), (-2256.6, 70.7, -4894.2)),
                   (331, (-2258.42, olho_agachado, -4894.45), (-2258.42, 70.78, -4893.84)),
                   (339, (-2258.42, olho_agachado, -4894.44), (-2258.45, 70.80, -4893.84)),
                   (342, (-2258.47, olho_agachado + 0.03, -4894.48), (-2258.62, 70.78, -4893.84)),
                   (348, (-2258.45, olho_agachado, -4894.42), (-2258.66, 70.66, -4893.62)),
                   (353, (-2258.44, olho_agachado + 0.02, -4894.44), (-2258.62, 70.70, -4893.70)),
                   (f9[1], (-2258.42, 71.28, -4894.55), (-2258.52, 70.86, -4893.95)),
                   (f10[1], (-2258.42, 71.30, -4894.55), (-2258.52, 70.86, -4893.95)),
                   (f11[0], (-2258.42, 71.34, -4894.56), (-2258.50, 70.88, -4893.96)),
                   (384, (-2258.44, 71.40, -4894.60), (-2258.95, 70.62, -4894.25)),
                   (387, (-2258.43, 71.48, -4894.66), (-2256.2, 71.15, -4894.75)),
                   (391, (-2258.41, 71.58, -4894.70), (-2256.7, 71.25, -4897.4)),
                   (394, (-2258.40, olho_em_pe, -4894.72), (-2259.15, 71.0, -4899.1)),
                   (f11[1], (-2258.40, olho_em_pe, -4894.72), (-2258.85, 71.0, -4899.1))], CENTRO, tremor=0.3, semente=9)
    T.marcar(sc, "p09_loja", f9[0], cam)
    T.marcar(sc, "p11_loja", f11[0], cam)
    BR.POSES.update(POSES_POSTO)
    br = BR.criar(cam, nome="DD_braco_1p")
    BR.animar(br, [(f9[0], "fora"), (326, "fora"), (330, "recuo"), (334, "encaixe"), (338, "encaixe"), (341, "forca"), (344, "soltar"),
                   (346, "fora"), (349, "pegar"), (353, "pegar"), (357, "tirar"), (f9[1], "tirar"), (f10[1], "tirar"), (f11[0], "tirar"),
                   (382, "tirar"), (386, "guardar"), (f11[1], "guardar")])
    luz1p = T.lanterna(col, cam, "1p", 26.0, 18.0)            # ⛑ com 40 + 28 W a bateria a 30 cm saía cinza clara
    T.acender(luz1p, [(f8[0], 0.0), (f9[0], 1.0), (f10[0], 0.0), (f11[0], 1.0), (f11[1] + 1, 0.0)])
    pc = pe_de_cabra(col)
    pc.parent = br
    pc.location = (0.0, 0.0, -0.80)
    pc.rotation_euler = (0.0, 0.0, 0.0)
    pc.scale = (2.0, 2.0, 2.0)
    T.chave_vis(pc, [(328, 345)], f8[0], f11[1])
    T.chave_vis(br, [f9, f11], f8[0], f11[1])
    # a porta do armário: o tranco no 340 (a lingueta cede), abre de uma vez, bate e volta um pouco
    for f, a in ((f8[0], 0.0), (339, 0.0), (340, 3.0), (341, 34.0), (343, 96.0), (345, 104.0), (347, 95.0), (350, 99.0),
                 (f11[1], 99.0)):
        dob.rotation_euler = (0, 0, math.radians(a))
        dob.keyframe_insert("rotation_euler", frame=f)
    T.interpolar(dob, "LINEAR")
    # a bateria passa para a mão no 353: a cópia presa ao braço nasce onde a do armário está
    bat_mao = bateria(col, "DD_bateria_mao")
    sc.frame_set(353)
    bpy.context.view_layer.update()
    mao_fim = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    alvo = mao_fim + Vector((0.0, 0.0, -0.13))                     # a mão pega pela alça: a bateria fica embaixo dela
    lo, hi = mpx(2.0 + 4.3, 9.5, 3.5 + 1.6), mpx(7.6 - 4.3, 9.5, 14.0 - 1.6)
    bat.location = (min(max(alvo.x, min(lo[0], hi[0])), max(lo[0], hi[0])),
                    min(max(alvo.y, min(lo[1], hi[1])), max(lo[1], hi[1])), lo[2])
    bpy.context.view_layer.update()
    print("BATERIA a mão no 353 em", tuple(round(v, 3) for v in mao_fim), "; a bateria em", tuple(round(v, 3) for v in bat.location),
          "; a distância da alça à mão", round((bat.location + Vector((0, 0, 0.205)) - mao_fim).length, 3), flush=True)
    bat_mao.parent = br
    bat_mao.matrix_parent_inverse = Matrix.Identity(4)
    bat_mao.matrix_basis = br.matrix_world.inverted() @ bat.matrix_world
    for o in (bat, *bat.children):
        T.chave_vis(o, [(f8[0], 352)], f8[0], f11[1])
    for o in (bat_mao, *bat_mao.children):
        T.chave_vis(o, [(353, f9[1]), (f11[0], 386)], f8[0], f11[1])
    # ---------------------------------------------------------------- o plano 10: a visão noturna de longe, pela vitrine
    import criatura as CR  # noqa: F401
    sold, luz_sold = _soldado(col)
    for o in [sold] + list(sold.children):
        T.chave_vis(o, [f10], f8[0], f11[1])
    T.acender(luz_sold, [(f8[0], 0.0), (f10[0], 1.0), (f10[1] + 1, 0.0)])
    cri = _criatura(col)
    for o in [cri] + list(cri.children):
        T.chave_vis(o, [f10], f8[0], f11[1])
    cam10 = T.camera(col, "DD_cam_p10", 50, perto=0.1, longe=1500.0)
    xc, zc = -2259.5, -4918.0            # ⛑ de z -4911,5 os blocos soltos da frente tomavam o pé do quadro
    import trailer03_intro as TI
    ch = TI.chao("posto", xc, zc)
    # ⛑ (o lote 5b, a resolução cheia) a tira da fileira de entulho da frente da loja (z -4910 a -4908, a ~9 m da câmera) ainda
    # entrava acesa no pé do quadro: o infravermelho a ~9 m dá ~5 vezes a luz da loja a ~21 m. A câmera inclina mais ~1,8 grau para
    # cima (o alvo 0,7 m mais alto: a tira sai do quadro) e o iluminador mira 7 graus acima da lente (VN_IR_GRAUS: o pé do quadro
    # cai fora do cone de 60 graus, a loja e o telhado continuam no miolo)
    T.trilha(cam10, [(f10[0], (xc, ch + 5.0, zc), (-2258.6, 74.9, -4896.0)),
                     (f10[1], (xc + 0.05, ch + 5.0, zc + 0.35), (-2258.6, 74.92, -4896.0))], CENTRO, tremor=0.04, semente=10)
    T.marcar(sc, "p10_vn", f10[0], cam10)
    # o iluminador alinhado com a lente, de 60 graus: a borda do quadro (os blocos soltos da frente) cai na penumbra do cone
    ir = T.visao_noturna(col, cam10, "p10", energia=700.0, cone=60.0)
    ir.rotation_euler = (math.radians(VN_IR_GRAUS), 0.0, 0.0)
    ir["dd_watts"] = 700.0
    T.acender([ir], [(f8[0], 0.0), (f10[0], 1.0), (f10[1] + 1, 0.0)])
    T.foco(cam10, 4.0, [(f10[0], (Vector(b((xc, ch + 5.0, zc))) - Vector(b((-2258.4, 72.0, -4895.5)))).length)])
    # ---------------------------------------------------------------- o foco e a exposição
    T.foco(cam, 2.8, [(f9[0], 2.4), (322, 1.6), (327, 1.0), (331, 0.62), (342, 0.62), (348, 0.7), (353, 0.62), (f9[1], 0.5),
                      (f11[0], 0.5), (384, 0.55), (388, 1.4), (394, 4.0)])
    # a exposição acompanha a distância do que o feixe acha (a câmera que se acostuma): as prateleiras a ~3 m, o armário a ~0,6 m,
    # a bateria a ~0,3 m, a porta a ~4 m; a VN alta
    # ⛑ (o lote 5b, a harmonia da noite) na resolução cheia as prateleiras do começo do 9 ficavam fracas (1,0), a bateria escura
    # (-0,8: o plástico preto): 1,8 -> 1,4 nas prateleiras e -0,4 na bateria (a regra: o que o feixe acha lê com o mesmo brilho,
    # perto ou longe; ver T.HARMONIA); a porta do fim do 11 já lia (1,2)
    T.exposicao(sc, [(f8[0], 0.0), (f9[0], 1.8, "rampa"), (322, 1.4, "rampa"), (330, 0.0), (350, 0.0, "rampa"), (356, -0.4),
                     (f10[0], 3.4), (f11[0], -0.4, "rampa"), (384, 0.0, "rampa"), (392, 1.2)])
    sc.camera = cam8
    T.preparar_cena(sc, PLANOS, "posto")
    vis = conferir_visao(sc, cam10, cri, sold)
    os.makedirs(os.path.dirname(BLEND), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "separados", res["separados"], "quadros", sc.frame_start, sc.frame_end,
          flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)


def conferir_visao(sc, cam, cri, sold):
    """O raio da câmera da VN até a cabeça da criatura e até a cabeça do soldado: o que bate antes aparece."""
    bpy = T._bpy()
    out = []
    sc.frame_set(T.quadros(10)[0] + 4)
    dg = bpy.context.evaluated_depsgraph_get()
    o = cam.matrix_world.translation.copy()
    for nome, alvo in (("a cabeça da criatura", cri.matrix_world @ cri.pose.bones["cabeca"].head),
                       ("a cabeça do soldado", sold.matrix_world @ sold.pose.bones["cabeca"].tail),
                       ("o peito do soldado", sold.matrix_world @ sold.pose.bones["tronco"].tail)):
        d = alvo - o
        ini, achou = o.copy(), None
        for _ in range(12):
            resta = d.length - (ini - o).length - 0.08
            if resta <= 0:
                break
            ok, onde, _n, _i, ob, _m = sc.ray_cast(dg, ini, d.normalized(), distance=resta)
            if not ok:
                break
            if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos")):
                ini = onde + d.normalized() * 0.002
                continue
            achou = (ob.name, (onde - o).length)
            break
        out.append(f"plano 10: {nome} a {d.length:.2f} m: " + (f"BATE em {achou[0]} a {achou[1]:.2f} m" if achou else "livre"))
    return out


def conferir():
    itens = []
    pasta = os.path.join(PASTA, "conferencia", "lote3a")
    lista = {8: [299, 305, 314], 9: [318, 340, 358], 10: [362, 369, 376], 11: [379, 389, 396]}
    todos = [f for n in PLANOS for f in lista[n]]
    for l in T.renderizar(BLEND, todos, pasta):
        print(l, flush=True)
    for n in PLANOS:
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in lista[n]]
    return itens


def folha_lote():
    """A folha do lote 3a inteiro (conferencia\\lote3a.png): os planos 1 a 4 (os quadros do trailer03_intro conferir) e 8 a 11, 3 quadros
    de cada (o começo, o meio, o fim), a VN com a prévia verde ao lado."""
    pasta = os.path.join(PASTA, "conferencia", "lote3a")
    itens = []
    for n in (1, 2, 3, 4):
        a, c = T.quadros(n)
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in (a + 1, (a + c) // 2, c - 1)]
    lista = {8: [299, 305, 314], 9: [318, 340, 358], 10: [362, 369, 376], 11: [379, 389, 396]}
    for n in PLANOS:
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in lista[n]]
    return T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3a.png"),
                               "Trailer 3 · lote 3a · os planos 1 a 4 e 8 a 11 · em baixa (25 %, 16 amostras)", vn=(10,))


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar_no_blender()
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = T.rodar_no_blender(os.path.abspath(__file__), "montar")
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "ARMARIO", "BATERIA", "rror",
                                                                                     "Traceback", "line "))))
        elif pedido[:1] == ["conferir"]:
            itens = conferir()
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3a_posto.png"),
                                                "Trailer 3 · lote 3a · o posto (planos 8 a 11) · em baixa", vn=(10,)))
        elif pedido[:1] == ["folha"]:
            print("folha:", folha_lote())
        else:
            print(__doc__)
