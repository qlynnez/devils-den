# -*- coding: utf-8 -*-
"""O TRAILER 3, a ferrovia (os planos 12 e 13; 23/10/2026, o lote 3b2b da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md,
a seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_ferrovia.py montar      # monta a cena e salva <trailer-03>\\blend\\ferrovia.blend
    python lab/video/trailer03_ferrovia.py conferir    # quadros em baixa de cada plano (conferencia\\lote3b2b\\) e a folha lote3b2b_ferrovia.png

O LUGAR (lido nos dados do mundo pelo `fatia`, 23/10/2026): o terminal de carga da metrópole de (-2385, -8151). O TREM parado no trilho
de z -8147 (o eixo em z -8146,5; os vagões de 3 de largura, de x -2993 a -2915): a gôndola, a plataforma com o contêiner de 40, o vagão
tanque, a gôndola, o vagão fechado (-2937,4) e o vagão fechado (-2922,2, uma porta aberta). Ao sul dele, a PLATAFORMA de concreto (a laje
de baixo em y 69, o topo em 69,5; z -8145 a -8143), e o pátio de asfalto e concreto (o chão em 69). A PILHA DE CONTÊINERES (os blocos
`conteiner` do jogo: cada um tem 2 x 2 de seção, 6 ou 12 de comprimento, e a face da PORTA com as barras de trava na textura): o grupo
norte, o de 40 (12 de comprimento: x -2922 a -2911, z -8135 a -8134; azul, azul e marrom, 3 de altura, o topo em 75), com as portas no
oeste (x -2922); o grupo sul, a pilha de 3 de 20 (x -2923 a -2918, z -8127 a -8126; laranja, vermelho e marrom, o topo em 75); entre os
dois, o corredor de z -8133 a -8128. ⚠ O contêiner de 40 do trem (o veículo) tem a folha separável (o porta-malas do modelo), mas a
ferrugem 3 comeu as paredes dele (só o esqueleto): a porta que a mão abre é a do contêiner de blocos azul, a folha da DIREITA (a do sul,
z -8134), cortada da malha do mundo na cena (as 2 faces de porta) e presa a uma dobradiça na quina sul (x -2922, z -8133); atrás dela,
o MIOLO nosso (o piso de compensado, as paredes de aço escuro, a carga: caixas de papelão, um engradado, um saco), porque o bloco do jogo
é maciço.

OS PLANOS: 12 (398 a 453), a 1ª pessoa em DUAS câmeras com o corte na batida (k = 5, o quadro 419): 12a, andando na plataforma, o feixe
corre pelo vagão fechado e pelo trem e vira para a pilha de contêineres; 12b, na porta do contêiner azul: a mão pega a trava, puxa e a
folha abre; o feixe entra e acha a carga. 13 (454 a 473), a VISÃO NOTURNA de cima: a câmera alta sobre o trem, olhando para o sul; o
soldado na porta aberta, com a lanterna para dentro; em cima da pilha de 3 (o "contêiner de trás"), a CRIATURA agachada gira a cabeça
para ele nos dois golpes do ataque duplo (19,585 e 19,736 s do trailer: os quadros 470 e 473,7; o 2º cai no último quadro do plano, o
corte para o 14 vem no 474). As peças comuns vêm do lab/video/trailer03.py; o braço do lab/video/braco.py.
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = os.path.join(PASTA, "blend", "ferrovia.blend")
NPZ = os.path.join(PASTA, "mundo", "ferrovia", "ferrovia.npz")
CENTRO = (-2922, 69, -8136)
PLANOS = [12, 13]
CORTE_12 = 419                        # a batida k = 5 (13,165 + 5 x 0,857143 = 17,451 s = 418,8): da plataforma para a porta
PEGA = 427                            # a mão fecha na trava
GOLPES = (470, 473)                   # o ataque duplo (19,585 e 19,736 s; o 2º no último quadro do 13)
CONFERIR = {12: [402, 411, 418, 427, 437, 451], 13: [458, 470, 473]}
TOPO_PLATAFORMA = 69.5                # a laje de baixo (o mapa de alturas diz 70: conta o bloco inteiro)
CHAO = 69.0                           # o asfalto na frente da porta
DOBRA = (-2922.0, -8133.0)            # a dobradiça da folha que abre (a quina sul da porta do contêiner azul)
TRAVA = (-2922.03, 70.47, -8133.80)   # a manopla da barra de trava da folha, perto da junta (a mão pega aqui)
SOLDADO_13 = (-2923.55, CHAO, -8134.3)
CRIATURA_13 = (-2919.6, 75.0, -8134.0)   # em cima da pilha do contêiner de 40 (o topo em 75), virada para a beira oeste, sobre a porta

POSES_FERROVIA = {
    # (o ombro no espaço da câmera, o giro do braço em graus): o mesmo jeito do lab/video/braco.py
    "alcancar_trava": ((0.12, -0.21, -0.26), (38.0, 14.0, -4.0)),
    "pega_trava": ((0.10, -0.17, -0.30), (46.0, 12.0, -4.0)),     # a mão na manopla, no meio de baixo do quadro
    "tranco_trava": ((0.11, -0.20, -0.29), (40.0, 13.0, -6.0)),   # a manopla gira: o tranco que solta a trava
    "puxar_folha": ((0.26, -0.22, -0.14), (30.0, 32.0, -12.0)),   # trazendo a folha para trás e para a direita
}


def b(p):
    return T.para_blender(p, CENTRO)


def caixa_jogo(x0, y0, z0, x1, y1, z1):
    """A caixa do jogo (x, y, z de um canto ao outro) como (centro, tamanho) no Blender."""
    c = b(((x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2))
    return c, (abs(x1 - x0), abs(z1 - z0), abs(y1 - y0))


# ======================================================================================== a porta e o miolo do contêiner
def cortar_faces(colecao, dentro, nome):
    """Tira da malha do mundo as faces cujo meio cai na caixa 'dentro' (no Blender: ((x0, x1), (y0, y1), (z0, z1)), com a normal) e
    as devolve num objeto novo (as UV e o material do atlas vão juntos), com a mesma matriz do ladrilho de onde saíram."""
    bpy = T._bpy()
    import bmesh
    bpy.context.view_layer.update()            # ⛑ o objeto recém-criado pelo importador tem a matriz do mundo vazia até aqui
    (x0, x1), (y0, y1), (z0, z1), normal = dentro
    achados = []
    for ob in list(colecao.objects):
        if ob.type != "MESH":
            continue
        mw = ob.matrix_world.copy()
        rot = mw.to_3x3()

        def serve(f):
            c = mw @ f.calc_center_median()
            n = rot @ f.normal
            return (x0 < c.x < x1 and y0 < c.y < y1 and z0 < c.z < z1 and n.normalized().dot(normal) > 0.9)

        bm = bmesh.new()
        bm.from_mesh(ob.data)
        sel = [f for f in bm.faces if serve(f)]
        if not sel:
            bm.free()
            continue
        me = ob.data.copy()
        bm2 = bmesh.new()
        bm2.from_mesh(me)
        bmesh.ops.delete(bm2, geom=[f for f in bm2.faces if not serve(f)], context="FACES")
        bm2.to_mesh(me)
        bm2.free()
        bmesh.ops.delete(bm, geom=sel, context="FACES")
        bm.to_mesh(ob.data)
        bm.free()
        novo = bpy.data.objects.new(nome, me)
        colecao.objects.link(novo)
        novo.matrix_world = mw
        achados.append((ob.name, len(sel)))
        return novo, achados
    return None, achados


def folha_e_miolo(col, colecao_mundo):
    """A folha da direita da porta do contêiner azul (as 2 faces da textura de porta, x -2922, z -8134 a -8133, y 69 a 71) sai da malha
    para um objeto preso ao vazio da dobradiça (o giro em Z abre para fora, para o oeste); a espessura de 3,5 mm de chapa vira 3,5 cm; o
    miolo nosso atrás dela. Devolve o vazio da dobradiça."""
    bpy = T._bpy()
    from mathutils import Matrix, Vector
    dentro = ((-0.03, 0.03), (-3.0, -2.0), (0.0, 2.0), Vector((-1.0, 0.0, 0.0)))
    folha, achados = cortar_faces(colecao_mundo, dentro, "DD_folha_conteiner")
    print("FOLHA", achados, flush=True)
    dob = bpy.data.objects.new("DD_conteiner_dobradica", None)
    col.objects.link(dob)
    dob.empty_display_size = 0.2
    dob.location = b((DOBRA[0], CHAO, DOBRA[1]))
    if folha is not None:
        mw = folha.matrix_world.copy()
        folha.parent = dob
        folha.matrix_parent_inverse = Matrix.Translation(dob.location).inverted()
        folha.matrix_basis = mw
        sol = folha.modifiers.new("Chapa", "SOLIDIFY")
        sol.thickness, sol.offset = 0.035, -1.0
    # o miolo: o piso de compensado, as paredes e o teto de aço escuro, o fundo; a carga
    aco = T.mat_simples("DD_conteiner_miolo", (0.022, 0.034, 0.05), 0.5, 0.55, relevo=0.4, escala_relevo=24.0)
    piso = T.mat_simples("DD_conteiner_piso", (0.12, 0.08, 0.05), 0.82, relevo=0.3, escala_relevo=40.0)
    xa, xb = -2921.96, -2917.5
    T.caixas("DD_conteiner_casca", [caixa_jogo(xa, 70.97, -8134.98, xb, 71.0, -8133.02),        # o teto
                                    caixa_jogo(xa, 69.0, -8135.0, xb, 71.0, -8134.97),          # a parede norte
                                    caixa_jogo(xa, 69.0, -8133.03, xb, 71.0, -8133.0),          # a parede sul
                                    caixa_jogo(xb, 69.0, -8135.0, xb + 0.03, 71.0, -8133.0)], col, aco)
    T.caixas("DD_conteiner_piso", [caixa_jogo(xa, 69.0, -8134.97, xb, 69.03, -8133.03)], col, piso)
    papelao = T.mat_simples("DD_carga_papelao", (0.19, 0.125, 0.065), 0.9, relevo=0.2, escala_relevo=30.0)
    papelao2 = T.mat_simples("DD_carga_papelao_b", (0.15, 0.10, 0.055), 0.92, relevo=0.25, escala_relevo=30.0)
    madeira = T.mat_simples("DD_carga_madeira", (0.16, 0.11, 0.06), 0.8, relevo=0.35, escala_relevo=18.0)
    saco = T.mat_simples("DD_carga_saco", (0.075, 0.07, 0.05), 0.96, relevo=0.4, escala_relevo=60.0)
    carga = [
        (*caixa_jogo(-2920.75, 69.03, -8134.95, -2920.15, 69.58, -8134.35), 0),
        (*caixa_jogo(-2920.8, 69.03, -8134.3, -2920.2, 69.6, -8133.7), 1),
        (*caixa_jogo(-2920.65, 69.03, -8133.65, -2920.05, 69.5, -8133.06), 0),
        (*caixa_jogo(-2920.7, 69.6, -8134.9, -2920.1, 70.12, -8134.2), 1),
        (*caixa_jogo(-2920.75, 69.62, -8134.15, -2920.2, 70.2, -8133.5), 0),
        (*caixa_jogo(-2920.6, 70.22, -8134.62, -2920.1, 70.62, -8134.0), 1),
        (*caixa_jogo(-2919.95, 69.03, -8133.92, -2919.05, 69.92, -8133.06), 2),
        (*caixa_jogo(-2921.55, 69.03, -8133.75, -2921.1, 69.38, -8133.3), 1),       # a caixa caída perto da porta
        (*caixa_jogo(-2921.32, 69.03, -8134.85, -2920.86, 69.27, -8134.36), 3),     # o saco
    ]
    T.caixas("DD_conteiner_carga", carga, col, papelao, mats=[papelao, papelao2, madeira, saco])
    return dob, folha


# ======================================================================================== o soldado e a criatura do plano 13
def _soldado(col):
    """O soldado inteiro do 13 (na porta aberta, a lanterna para dentro: o núcleo e o espalhado presos ao osso da mão esquerda)."""
    import soldado as SD
    from mathutils import Matrix
    arm = SD.criar(col)
    SD.itens(arm, lanterna=True, pe_de_cabra=False)
    osso = arm.data.bones["mao_e"]
    pai = arm.matrix_world @ osso.matrix_local @ Matrix.Translation((0, osso.length, 0))
    luzes = T.lanterna(col, arm, "soldado13", 40.0, 28.0, lugar=(0, 0, 0), giro=(0, 0, 0), osso="mao_e")
    for l in luzes:
        l.matrix_parent_inverse = Matrix.Identity(4)
        l.matrix_basis = pai.inverted() @ Matrix.Translation((6 * SD.PX, 0.0, 5.9 * SD.PX))
    arm.location = b(SOLDADO_13)
    # ele olha para dentro da abertura (o leste, um pouco para o sul): o -Y do esqueleto vai para lá
    alvo = (-2921.0, -8133.6)
    dx, dz = alvo[0] - SOLDADO_13[0], alvo[1] - SOLDADO_13[2]
    arm.rotation_euler = (0.0, 0.0, math.atan2(dx, dz))
    pose = dict(SD.POSES["em_pe_alerta"])
    pose.update({"tronco": (6, 0, 4), "cabeca": (4, 0, 6), "braco_e": (-74, -6, 0), "antebraco_e": (-16, 0, 0),
                 "braco_d": (-30, 12, 0), "antebraco_d": (-30, 0, 0)})
    SD.pose(arm, pose)
    return arm, luzes


def _criatura(col, sold, f0, f1):
    """A criatura agachada em cima da pilha do contêiner de 40 (a forma C, o vazio da VN), virada para a beira oeste, sobre a porta:
    parada, a cabeça deitada de lado olhando para longe; nos dois golpes, o TRANCO para o soldado lá embaixo: o 'Damped Track' do osso
    da cabeça para a cabeça dele, com a força em degraus (0 até o 469; 0,62 no 470, passa do ponto no 471, volta no 472; 1 no 473),
    por cima do giro da ação criatura_girar_cabeca (a cabeça torce junto) e da boca que abre."""
    bpy = T._bpy()
    import criatura as CR
    arm = CR.criar(col)
    CR.forma(arm, "c")
    arm.location = b(CRIATURA_13)
    arm.rotation_euler = (0.0, 0.0, math.radians(-90.0))       # o -Y dela (a frente) para o oeste (-X): a beira sobre a porta
    CR.visao_noturna(arm, True)
    arm.animation_data_create()
    arm.animation_data.action = bpy.data.actions.new("ferrovia_criatura")
    c = CR.p_rastejar(0.0)
    g1, g2 = GOLPES
    chaves = [(f0, (10, 100, 25), 20), (g1 - 1, (10, 100, 27), 20), (g1, (12, 104, 60), 40), (g1 + 1, (10, 100, 70), 32),
              (g2 - 1, (10, 100, 62), 22), (g2, (-15, 150, 40), 44), (f1 + 1, (-18, 156, 44), 36)]
    for f, cab, boca in chaves:
        p = dict(c)
        p["cabeca"] = cab
        p["mandibula"] = (boca, 0, 0)
        CR.pose(arm, p, f)
    # o eixo do osso da cabeça que aponta para onde a mandíbula aponta (o rosto), no descanso
    ossos = arm.data.bones
    rosto = (ossos["mandibula"].tail_local - ossos["mandibula"].head_local).normalized()
    loc = ossos["cabeca"].matrix_local.to_3x3().inverted() @ rosto
    k = max(range(3), key=lambda i: abs(loc[i]))
    eixo = ("TRACK_" if loc[k] > 0 else "TRACK_NEGATIVE_") + "XYZ"[k]
    bpy.context.view_layer.update()
    alvo = bpy.data.objects.new("DD_alvo_olhar_soldado", None)
    col.objects.link(alvo)
    alvo.location = sold.matrix_world @ sold.pose.bones["cabeca"].tail
    ct = arm.pose.bones["cabeca"].constraints.new("DAMPED_TRACK")
    ct.target, ct.track_axis = alvo, eixo
    for f, forca in ((f0, 0.0), (g1 - 1, 0.0), (g1, 0.62), (g1 + 1, 0.8), (g2 - 1, 0.7), (g2, 1.0), (f1 + 1, 1.0)):
        ct.influence = forca
        ct.keyframe_insert("influence", frame=f)
    for fc in T.curvas_de(arm.animation_data):
        for kp in fc.keyframe_points:
            kp.interpolation = "CONSTANT"                     # parada e os trancos secos, sem rampa
    sc = bpy.context.scene
    for f in (g1 - 1, g1, g2):
        sc.frame_set(f)
        bpy.context.view_layer.update()
        pb = arm.pose.bones["mandibula"]
        dirc = arm.matrix_world.to_3x3() @ (pb.tail - pb.head)
        para = alvo.location - arm.matrix_world @ arm.pose.bones["cabeca"].head
        print("CRIATURA no", f, "o rosto a", round(math.degrees(dirc.angle(para)), 1), "graus do soldado (o eixo", eixo, ")", flush=True)
    return arm


# ======================================================================================== a montagem
def trilha_12b(cam, d=(0.0, 0.0, 0.0)):
    """O 12b: na porta; 'd' (no jogo) leva o olho e o alvo das chaves da pega para a mão cair na manopla."""
    def m(p, k=1.0):
        return (p[0] + d[0] * k, p[1] + d[1] * k, p[2] + d[2] * k)
    T.trilha(cam, [(CORTE_12, (-2923.45, 70.64, -8133.95), (-2922.0, 70.42, -8133.7)),
                   (423, m((-2922.95, 70.62, -8133.92), 0.6), m((-2921.9, 70.4, -8133.78), 0.6)),
                   (PEGA, m((-2922.62, 70.58, -8133.9)), m((-2921.6, 70.32, -8133.78))),
                   (431, m((-2922.66, 70.59, -8133.93)), m((-2921.62, 70.34, -8133.76))),
                   (435, (-2922.98, 70.61, -8134.08), (-2921.75, 70.34, -8133.55)),
                   # ⛑ (a 1ª conferência) olhando de lado, o feixe estourava a folha fechada a 1 m: ele vai para a frente da abertura
                   (440, (-2923.35, 70.62, -8134.0), (-2921.2, 70.2, -8133.5)),
                   (446, (-2923.45, 70.6, -8133.75), (-2920.4, 70.0, -8133.55)),
                   (T.quadros(12)[1], (-2923.4, 70.58, -8133.65), (-2919.9, 69.95, -8133.55))],
            CENTRO, tremor=0.3, semente=12)


def montar_no_blender():
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    from mathutils import Matrix, Vector
    sc = bpy.context.scene
    sc.name = "DD_ferrovia"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ, colecao="ferrovia", centro=CENTRO)
    col = bpy.data.collections.new("DD_ferrovia")
    sc.collection.children.link(col)
    f12, f13 = (T.quadros(n) for n in PLANOS)
    ini, fim = f12[0], f13[1]
    # a lua: baixa no oés-sudoeste no 12 (o trem e a pilha recortados); no 13 (a VN) o luar sobe a 0,35 W/m² (a VN amplifica a luz)
    _w, lua = T.noite(sc, col, lua=0.08, lua_azimute=250.0, lua_elevacao=13.0, f_ini=ini - 2, f_fim=fim + 2)
    for f, e, az, el in ((ini, 0.08, 250.0, 13.0), (f13[0], 0.35, 205.0, 32.0)):
        a, h = math.radians(az), math.radians(el)
        de_onde = Vector((math.sin(a) * math.cos(h), math.cos(a) * math.cos(h), math.sin(h)))
        lua.rotation_euler = (-de_onde).to_track_quat("-Z", "Y").to_euler()
        lua.keyframe_insert("rotation_euler", frame=f)
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua, "CONSTANT")
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 66.5 - CENTRO[1])            # abaixo do leito do trilho (67): só fecha o horizonte
    mundo_col = bpy.data.collections["ferrovia"]
    dob, folha = folha_e_miolo(col, mundo_col)

    # ---------------------------------------------------------------- o plano 12a: a plataforma, o feixe no trem e na pilha
    olho = TOPO_PLATAFORMA + 1.62
    cam = T.camera(col, "DD_cam_p12a", 24, longe=600.0)
    # ⛑ (a 1ª conferência) andando no meio da plataforma com o feixe ao longo do trem, a luz pegava a lateral de raspão e sumia: ele
    # anda na beira sul e o feixe bate no vagão a ~45 graus, a 3 a 5 m
    T.trilha(cam, [(f12[0], (-2912.6, olho, -8142.6), (-2915.6, 70.6, -8145.2)),
                   (405, (-2913.4, olho, -8142.65), (-2919.5, 70.5, -8145.2)),
                   (411, (-2914.2, olho, -8142.7), (-2925.0, 70.7, -8145.2)),
                   (414, (-2914.6, olho, -8142.7), (-2924.0, 71.0, -8139.5)),
                   (CORTE_12 - 1, (-2915.0, olho, -8142.7), (-2921.5, 71.3, -8135.2))], CENTRO, tremor=0.35, semente=21,
             passo_olho=(8, 0.03))
    T.marcar(sc, "p12_trem", f12[0], cam)
    # ⛑ (as conferências) com 90 + 20 W o vagão a 4 m e a pilha a 9 m sumiam; o vagão fechado do jogo está comido pela ferrugem (só
    # o esqueleto: os montantes e o teto): o feixe passa por ele e acende os montantes um a um, como costelas
    luz = T.lanterna(col, cam, "p12a", 260.0, 16.0)
    T.acender(luz, [(ini, 1.0), (CORTE_12, 0.0)])
    po = T.poeira_na_camera(col, cam, "p12a", 0.008)
    T.chave_vis(po, [(f12[0], CORTE_12 - 1)], ini, fim)
    T.foco(cam, 2.8, [(f12[0], 3.8), (405, 5.0), (411, 7.5), (CORTE_12 - 1, 8.5)])

    # ---------------------------------------------------------------- o plano 12b: a porta do contêiner
    cam2 = T.camera(col, "DD_cam_p12b", 24, longe=600.0)
    trilha_12b(cam2)
    T.marcar(sc, "p12_porta", CORTE_12, cam2)
    BR.POSES.update(POSES_FERROVIA)
    br = BR.criar(cam2, nome="DD_braco_p12b")
    BR.animar(br, [(CORTE_12, "fora"), (421, "fora"), (424, "alcancar_trava"), (PEGA, "pega_trava"), (429, "pega_trava"),
                   (431, "tranco_trava"), (433, "pega_trava"), (437, "puxar_folha"), (440, "soltar"), (f12[1], "fora")])
    T.chave_vis(br, [(CORTE_12, f12[1])], ini, fim)
    # a mão na manopla: a câmera da pega se acerta para a mão cair nela (duas passadas; comparar sempre no Blender)
    sc.frame_set(PEGA)
    bpy.context.view_layer.update()
    mao = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    alvo = Vector(b(TRAVA))
    dd = alvo - mao
    trilha_12b(cam2, (dd.x, dd.z, -dd.y))                          # o desvio do Blender de volta ao jogo: (x, y, z) = (x, z, -y)
    sc.frame_set(PEGA)
    bpy.context.view_layer.update()
    mao = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    print("TRAVA a mão no", PEGA, "a", round((mao - alvo).length, 3), "m da manopla (o acerto", tuple(round(v, 3) for v in dd), ")",
          flush=True)
    # a folha: parada até a trava soltar (431), o tranco, abre puxada até ~45 graus e segue sozinha até bater em ~104 e voltar a 98
    for f, a in ((ini, 0.0), (430, 0.0), (431, 2.5), (433, 6.0), (435, 22.0), (437, 48.0), (439, 78.0), (441, 98.0), (443, 106.0),
                 (446, 99.0), (449, 101.0), (fim, 101.0)):
        dob.rotation_euler = (0.0, 0.0, math.radians(a))
        dob.keyframe_insert("rotation_euler", frame=f)
    T.interpolar(dob, "BEZIER")
    luz2 = T.lanterna(col, cam2, "p12b", 26.0, 18.0)           # a porta a 0,5 a 1,5 m, a carga a 1,5 a 2,5 m
    T.acender(luz2, [(ini, 0.0), (CORTE_12, 1.0), (f12[1] + 1, 0.0)])
    po2 = T.poeira_na_camera(col, cam2, "p12b", 0.03)
    T.chave_vis(po2, [(CORTE_12, f12[1])], ini, fim)
    ar = T.caixa("DD_ar_conteiner", (4.4, 1.9, 1.9), col, T.mat_poeira("DD_ar_conteiner", 0.025, 0.5))
    ar.location = b((-2919.75, 70.0, -8134.0))
    ar.display_type = "BOUNDS"
    T.chave_vis(ar, [(CORTE_12, f12[1])], ini, fim)
    T.ciscos(col, "conteiner", b((-2920.4, 70.0, -8134.0)), (3.0, 1.8, 1.8), n=360, semente=12, f_ini=CORTE_12, f_fim=f12[1])
    T.ciscos(col, "porta", b((-2922.8, 70.3, -8133.9)), (1.4, 1.6, 1.4), n=160, semente=13, f_ini=CORTE_12, f_fim=f12[1])
    T.foco(cam2, 2.8, [(CORTE_12, 1.4), (423, 0.85), (PEGA, 0.6), (433, 0.62), (437, 0.9), (441, 1.6), (446, 2.4),
                       (f12[1], 2.9)])

    # ---------------------------------------------------------------- o plano 13: a visão noturna de cima
    import criatura as CR  # noqa: F401
    sold, luz_sold = _soldado(col)
    for o in [sold] + list(sold.children):
        T.chave_vis(o, [f13], ini, fim)
    T.acender(luz_sold, [(ini, 0.0), (f13[0], 1.0), (f13[1] + 1, 0.0)])
    cri = _criatura(col, sold, f13[0], f13[1])
    for o in [cri] + list(cri.children):
        T.chave_vis(o, [f13], ini, fim)
    # ⛑ (a 1ª conferência) de cima do trem, olhando para o sul, a pilha de 3 tomava o quadro, o soldado ficava no canto e a criatura
    # recortava contra o escuro: a câmera foi para o oés-sudoeste, alta (48 graus para baixo), 60 mm; o soldado na frente, a pilha do
    # contêiner de 40 atrás dele (o "contêiner de trás") e a criatura em cima dela, contra o teto aceso pelo infravermelho
    cam13 = T.camera(col, "DD_cam_p13", 60, perto=0.1, longe=1500.0)
    olho13 = (-2933.0, 86.5, -8127.0)
    T.trilha(cam13, [(f13[0], olho13, (-2922.6, 71.9, -8134.1)),
                     (f13[1], (olho13[0] + 0.1, olho13[1] - 0.06, olho13[2] - 0.08), (-2922.6, 71.88, -8134.1))], CENTRO,
             tremor=0.04, semente=13)
    T.marcar(sc, "p13_vn", f13[0], cam13)
    ir = T.visao_noturna(col, cam13, "p13", energia=700.0, cone=60.0)
    ir["dd_watts"] = 700.0
    T.acender([ir], [(ini, 0.0), (f13[0], 1.0), (f13[1] + 1, 0.0)])
    T.foco(cam13, 4.0, [(f13[0], (Vector(b(olho13)) - Vector(b((-2922.3, 72.3, -8134.0)))).length)])

    # ---------------------------------------------------------------- a exposição
    # ⛑ (o lote 5b, a harmonia da noite, na resolução cheia) o 12a lia escuro (o céu 1/3 mais escuro que o dos planos de silhueta e
    # os montantes do vagão apagados): +0,5 (2,1 -> 2,5); a carga do 12b, quando a folha abre (437 a 446), ficava no preto (77 % do
    # quadro): 0,6 -> 1,5 -> 1,7 (a borda azul da folha a 0,3 m não estoura); a VN do 13 ficava 1 ponto abaixo das outras VN (o
    # 10 e o 17): 3,4 -> 4,2
    T.exposicao(sc, [(ini, 2.1, "rampa"), (411, 2.3, "rampa"), (CORTE_12 - 1, 2.5), (CORTE_12, 0.7, "rampa"), (PEGA, 0.0, "rampa"),
                     (433, 0.6, "rampa"), (441, 1.5, "rampa"), (f12[1], 1.7), (f13[0], 4.2)])
    sc.camera = cam
    T.preparar_cena(sc, PLANOS, "ferrovia")
    cab_cri = cri.matrix_world @ cri.pose.bones["cabeca"].head
    cab_sold = sold.matrix_world @ sold.pose.bones["cabeca"].tail
    vis = conferir_visao(sc, [(cam13, f13[0] + 4, [("a cabeça da criatura", tuple(cab_cri)), ("a cabeça do soldado", tuple(cab_sold))])],
                         blender=True)
    vis += conferir_visao(sc, [(cam2, 446, [("a carga", (-2920.5, 69.6, -8133.9))]),
                               (cam, 404, [("o vagão fechado", (-2924.0, 70.5, -8145.1))]),
                               (cam, CORTE_12 - 1, [("a pilha de contêineres", (-2922.2, 71.6, -8135.1))])])
    os.makedirs(os.path.dirname(BLEND), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)


def conferir_visao(sc, pedidos, blender=False):
    """O raio de cada câmera até os pontos pedidos (do jogo, ou do Blender com blender=True): o que bate antes aparece."""
    bpy = T._bpy()
    from mathutils import Vector
    out = []
    for cam, f, alvos in pedidos:
        sc.frame_set(f)
        dg = bpy.context.evaluated_depsgraph_get()
        o = cam.matrix_world.translation.copy()
        for nome, p in alvos:
            d = (Vector(p) if blender else Vector(b(p))) - o
            ini, achou = o.copy(), None
            for _ in range(16):
                resta = d.length - (ini - o).length - 0.3
                if resta <= 0:
                    break
                ok, onde, _n, _i, ob, _m = sc.ray_cast(dg, ini, d.normalized(), distance=resta)
                if not ok:
                    break
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos", "DD_braco", "DD_soldado")):
                    ini = onde + d.normalized() * 0.002
                    continue
                achou = (ob.name, (onde - o).length)
                break
            out.append(f"{cam.name} q{f}: {nome} a {d.length:.1f} m: " + (f"BATE em {achou[0]} a {achou[1]:.1f} m" if achou else "livre"))
    return out


def conferir(planos=None):
    pasta = os.path.join(PASTA, "conferencia", "lote3b2b")
    todos = [f for n in (planos or PLANOS) for f in CONFERIR[n]]
    for l in T.renderizar(BLEND, todos, pasta):
        print(l, flush=True)
    return [(n, f, os.path.join(pasta, f"q{f}.png")) for n in (planos or PLANOS) for f in CONFERIR[n]]


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar_no_blender()
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = T.rodar_no_blender(os.path.abspath(__file__), "montar")
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "FOLHA", "TRAVA", "CRIATURA",
                                                                                     "rror", "Traceback", "line "))))
        elif pedido[:1] == ["conferir"]:
            itens = conferir([int(x) for x in pedido[1:]] or None)
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b2b_ferrovia.png"),
                                                "Trailer 3 · lote 3b2b · a ferrovia (planos 12 e 13) · em baixa (25 %, 16 amostras)",
                                                vn=(13,)))
        else:
            print(__doc__)
