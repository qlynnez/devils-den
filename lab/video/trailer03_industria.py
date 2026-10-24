# -*- coding: utf-8 -*-
"""O TRAILER 3, a indústria (os planos 16 e 17; 23/10/2026, o lote 3b2b da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md,
a seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_industria.py montar      # monta a cena e salva <trailer-03>\\blend\\industria.blend
    python lab/video/trailer03_industria.py conferir    # quadros em baixa (conferencia\\lote3b2b\\) e a folha lote3b2b_industria.png
    python lab/video/trailer03_industria.py folha       # a folha do lote inteiro (conferencia\\lote3b2b.png: os planos 12, 13, 16 e 17)

O LUGAR (lido nos dados do mundo pelo `fatia`, 23/10/2026): o distrito industrial da metrópole de (-2385, -8151), o chão em 62 (os pés
em 63). A SALA DE CONTROLE é uma casinha de concreto no meio de um PÁTIO DE CASCALHO cercado de alambrado (x -2860 a -2818, z -8684 a
-8655: o "pátio de terra" do 17): as paredes de x -2830 a -2823 e z -8681 a -8676, o vão da porta no norte (x -2826), o teto em 66, as
vidraças em y 64; dentro (x -2829 a -2824, z -8680 a -8677), os 2 PAINÉIS DE CONTROLE na parede oeste ((-2829, 63, -8679) e -8678,
virados para o leste) com as 2 cadeiras giratórias na frente, a papelada no chão e os 3 QUADROS ELÉTRICOS na parede leste ((-2824, 63,
-8679 a -8677), virados para o oeste: a caixa de aço baixa, de 12 a 94 cm do chão, a frente em x -2823,25). Os outros 8 painéis do
distrito ficam na casa de comando (-2716, 66, -8674). OS TANQUES DA QUÍMICA (os "silos" do roteiro: o distrito não tem silos) em 2
fileiras de 3, de raio ~5 e de 9 a 14 de altura, os meios em z -8628 e -8611 e x -2800, -2783,5 e -2765; o corredor entre as fileiras em
z -8620 a -8618.

OS PLANOS: 16 (542 a 640), a 1ª pessoa em DUAS câmeras com o corte na batida (k = 14, o quadro 604): 16a, a sala de controle: o feixe
corre pelos painéis apagados, gira para a parede dos quadros, ele se agacha e a mão arranca um FUSÍVEL grande (o NH de faca, o modelo
nosso, na base de baquelite presa à frente do quadro elétrico) e o traz para a luz; 16b, os tanques vistos de baixo: o feixe sobe pela
parede curva até a borda contra o céu. 17 (641 a 663), a VISÃO NOTURNA de longe, do outro lado da rua: ele atravessa o pátio de cascalho
para o oeste com o feixe na frente; atrás dele, o chão se estufa, racha, os torrões pulam e a CRIATURA sai de dentro da terra (a ação
criatura_sair_da_terra, os quadros 1 a 42 em 16). As peças comuns vêm do lab/video/trailer03.py; o braço do lab/video/braco.py.
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = os.path.join(PASTA, "blend", "industria.blend")
NPZ = os.path.join(PASTA, "mundo", "industria", "industria.npz")
CENTRO = (-2826, 63, -8679)
PLANOS = [16, 17]
CORTE_16 = 604                        # a batida k = 14 (13,165 + 14 x 0,857143 = 25,165 s = 604,0): da sala para os tanques
PEGA = 588                            # a mão fecha no fusível do meio
CONFERIR = {16: [550, 570, 588, 598, 612, 636], 17: [644, 654, 662]}
CHAO = 63.0
FUSIVEIS = (-2823.30, 63.62, -8678.5)  # o meio da base dos fusíveis, na frente do quadro elétrico de (-2824, 63, -8679)
TERRA = (-2827.6, -8682.7)             # onde o chão se estufa e a criatura sai (atrás dele, no caminho por onde ele passou)

POSES_INDUSTRIA = {
    # (o ombro no espaço da câmera, o giro do braço em graus): o mesmo jeito do lab/video/braco.py
    "alcancar_fusivel": ((0.12, -0.24, -0.27), (32.0, 12.0, -4.0)),
    "pega_fusivel": ((0.09, -0.21, -0.31), (38.0, 10.0, -3.0)),
    "arranca": ((0.20, -0.25, -0.18), (22.0, 22.0, -8.0)),          # o puxão: para trás e para a direita
    "mostra": ((0.14, -0.22, -0.22), (26.0, 14.0, -5.0)),           # o fusível vindo para a luz
}


def b(p):
    return T.para_blender(p, CENTRO)


def chao(x, z):
    import trailer03_intro as TI
    return TI.chao("industria", x, z)


# ======================================================================================== os objetos (arte nossa)
def fusivel(col, nome):
    """O fusível NH grande (o de faca, ~16 cm com as facas): o corpo de cerâmica bege, as 2 facas de cobre, as 2 orelhas de pega de aço no
    alto e o ponto vermelho do indicador. Nasce ao longo de X (as facas nas pontas), a origem no meio do corpo."""
    ceram = T.mat_simples(nome + "_ceramica", (0.55, 0.50, 0.40), 0.62, relevo=0.15, escala_relevo=120.0)
    cobre = T.mat_simples(nome + "_cobre", (0.50, 0.25, 0.12), 0.34, 1.0, relevo=0.2, escala_relevo=160.0)
    aco = T.mat_simples(nome + "_aco", (0.30, 0.30, 0.30), 0.4, 1.0)
    verm = T.mat_simples(nome + "_indicador", (0.45, 0.03, 0.02), 0.45)
    lista = [((0, 0, 0), (0.09, 0.055, 0.06), 0),
             ((0.07, 0, 0), (0.05, 0.006, 0.035), 1), ((-0.07, 0, 0), (0.05, 0.006, 0.035), 1),
             ((0.035, 0, 0.038), (0.012, 0.03, 0.018), 2), ((-0.035, 0, 0.038), (0.012, 0.03, 0.018), 2),
             ((0.0, -0.028, 0.012), (0.012, 0.004, 0.012), 3)]
    return T.caixas(nome, lista, col, ceram, mats=[ceram, cobre, aco, verm])


def base_dos_fusiveis(col):
    """A base de baquelite (34 x 26 cm) presa à frente do quadro elétrico, as 3 garras de cobre de cada lado e os 3 fusíveis de pé; o do
    meio é o que a mão arranca (devolvido à parte)."""
    bpy = T._bpy()
    baq = T.mat_simples("DD_baquelite", (0.06, 0.035, 0.02), 0.5, relevo=0.2, escala_relevo=80.0)
    cobre = T.mat_simples("DD_garra_cobre", (0.45, 0.22, 0.1), 0.35, 1.0)
    fx, fy, fz = FUSIVEIS
    pecas = [(caixa(fx + 0.012, fy, fz, 0.024, 0.34, 0.26), 0)]
    for dz in (-0.1, 0.0, 0.1):
        for dy in (-0.075, 0.075):
            pecas.append((caixa(fx - 0.012, fy + dy, fz + dz, 0.03, 0.03, 0.025), 1))
    T.caixas("DD_base_fusiveis", [(c, t, i) for (c, t), i in pecas], col, baq, mats=[baq, cobre])
    lado = []
    for dz in (-0.1, 0.1, 0.0):
        f = fusivel(col, f"DD_fusivel_{'meio' if dz == 0.0 else ('a' if dz < 0 else 'b')}")
        f.location = b((fx - 0.045, fy, fz + dz))
        f.rotation_euler = (0.0, math.radians(90.0), math.radians(90.0))   # as facas na vertical, a frente para o oeste
        lado.append(f)
    bpy.context.view_layer.update()
    return lado[-1]


def caixa(x, y, z, sx, sy, sz):
    """A caixa do jogo (o meio em x, y, z; o tamanho no x, no y e no z do jogo) como (centro, tamanho) no Blender."""
    return b((x, y, z)), (sx, sz, sy)


def mat_terra_remexida():
    """(o lote 5b) O cascalho revolvido do remendo do 17, em TEXELS: a posição do mundo projetada de cima (x, y) presa à grade de 1/16 de
    bloco, um ruído branco por texel e a rampa de 5 tons de cinza (constante, como a textura do jogo), a média ~0,15; o relevo do texel."""
    m, nt = T.mat_novo("DD_terra_remexida")
    out = T.no(nt, "ShaderNodeOutputMaterial", 900, 0)
    bs = T.no(nt, "ShaderNodeBsdfPrincipled", 650, 0)
    bs.inputs["Roughness"].default_value = 0.95
    geo = T.no(nt, "ShaderNodeNewGeometry", -900, 0)
    sep = T.no(nt, "ShaderNodeSeparateXYZ", -700, 0)
    nt.links.new(geo.outputs["Position"], sep.inputs[0])
    plano = T.no(nt, "ShaderNodeCombineXYZ", -520, 0)
    nt.links.new(sep.outputs["X"], plano.inputs["X"])
    nt.links.new(sep.outputs["Y"], plano.inputs["Y"])
    grade = T.no(nt, "ShaderNodeVectorMath", -340, 0, operation="SNAP")
    grade.inputs[1].default_value = (1 / 16, 1 / 16, 1.0)
    nt.links.new(plano.outputs[0], grade.inputs[0])
    ruido = T.no(nt, "ShaderNodeTexWhiteNoise", -160, 0)
    ruido.noise_dimensions = "3D"
    nt.links.new(grade.outputs[0], ruido.inputs["Vector"])
    rampa = T.no(nt, "ShaderNodeValToRGB", 60, 0)
    rampa.color_ramp.interpolation = "CONSTANT"
    tons = [(0.0, (0.070, 0.064, 0.056)), (0.22, (0.105, 0.097, 0.085)), (0.5, (0.150, 0.140, 0.124)),
            (0.76, (0.205, 0.193, 0.172)), (0.93, (0.280, 0.266, 0.240))]
    els = rampa.color_ramp.elements             # (os 2 de fábrica viram o 1º e o último; os do meio nascem no lugar)
    els[0].position, els[0].color = tons[0][0], (*tons[0][1], 1.0)
    els[1].position, els[1].color = tons[-1][0], (*tons[-1][1], 1.0)
    for pos, cor in tons[1:-1]:
        els.new(pos).color = (*cor, 1.0)
    nt.links.new(ruido.outputs["Value"], rampa.inputs["Fac"])
    nt.links.new(rampa.outputs["Color"], bs.inputs["Base Color"])
    lum = T.no(nt, "ShaderNodeRGBToBW", 300, -250)
    nt.links.new(rampa.outputs["Color"], lum.inputs[0])
    bump = T.no(nt, "ShaderNodeBump", 470, -250)
    bump.inputs["Strength"].default_value = 0.3
    bump.inputs["Distance"].default_value = 0.004
    nt.links.new(lum.outputs[0], bump.inputs["Height"])
    nt.links.new(bump.outputs["Normal"], bs.inputs["Normal"])
    nt.links.new(bs.outputs[0], out.inputs["Surface"])
    return m


def chao_que_se_mexe(col, f0, f1):
    """O remendo de cascalho (3,2 x 3,2 m, 40 x 40) por cima do chão do pátio: a chave de forma 'monte' estufa o meio (com as rachaduras
    do ruído) do f0 ao f0 + 9 e segue; os 14 torrões pulam do meio e caem (a queda de verdade)."""
    bpy = T._bpy()
    import random
    from mathutils import Vector
    n, lado = 30, 2.4
    vs, fs = [], []
    for j in range(n + 1):
        for i in range(n + 1):
            vs.append((-lado / 2 + lado * i / n, -lado / 2 + lado * j / n, 0.0))
    # ⛑ 5a (23/10/2026): o remendo inteiro (o quadrado de 2,4 m, plano além de r = 1,1 m, onde o monte não estufa) se via como um
    # QUADRADO no cascalho do jogo: ficam só as faces dentro de um contorno irregular perto de 1,1 m (a terra revolvida em volta do monte)
    for j in range(n):
        for i in range(n):
            a = j * (n + 1) + i
            cx, cy = -lado / 2 + lado * (i + 0.5) / n, -lado / 2 + lado * (j + 0.5) / n
            th = math.atan2(cy, cx)
            if math.hypot(cx, cy) < 1.02 + 0.1 * math.sin(3 * th + 0.7) + 0.06 * math.sin(7 * th + 2.1) + 0.03 * math.sin(13 * th):
                fs.append((a, a + 1, a + n + 2, a + n + 1))
    me = bpy.data.meshes.new("DD_terra_monte")
    me.from_pydata(vs, [], fs)
    # ⛑ (as conferências) com o albedo 0,085 o remendo virava um quadrado escuro no cascalho do jogo e com 0,30 um quadrado claro: 0,15
    terra = T.mat_simples("DD_terra_cascalho", (0.15, 0.142, 0.13), 0.95, relevo=0.6, escala_relevo=34.0)
    # ⛑ (o lote 5b, a resolução cheia) com a cor lisa o remendo virava uma POÇA CINZA sem textura no meio dos texels do cascalho do
    # jogo: o remendo ganha os TEXELS de 1/16 de bloco, alinhados com os do mundo (a posição projetada de cima, sem o z: o monte que
    # sobe não faz a textura piscar), a média de albedo 0,15 de antes e a terra revolvida um pouco mais escura e parda
    me.materials.append(mat_terra_remexida())
    ob = bpy.data.objects.new("DD_terra_monte", me)
    col.objects.link(ob)
    ob.location = Vector(b((TERRA[0], CHAO + 0.006, TERRA[1])))
    ob.shape_key_add(name="base")
    k = ob.shape_key_add(name="monte")
    rng = random.Random(17)
    fases = [rng.uniform(0, 6.28) for _ in range(6)]
    for i, v in enumerate(k.data):
        x, y = vs[i][0], vs[i][1]
        r = math.hypot(x, y)
        borda = max(0.0, 1.0 - r / 1.1)
        racha = 0.5 + 0.5 * math.sin(5.0 * math.atan2(y, x) + fases[0]) * math.sin(7.0 * r + fases[1])
        v.co = (x, y, 0.32 * borda ** 1.6 * (0.6 + 0.4 * racha) - (0.06 if 0.15 < r < 0.9 and racha > 0.88 else 0.0))
    for f, val in ((f0 - 1, 0.0), (f0, 0.0), (f0 + 3, 0.35), (f0 + 5, 0.3), (f0 + 9, 1.0), (f1, 1.15)):
        k.value = val
        k.keyframe_insert("value", frame=f)
    # os torrões
    lista = []
    for _ in range(14):
        s = rng.uniform(0.03, 0.08)
        lista.append((s, rng.uniform(0, 6.28), rng.uniform(0.6, 2.2), rng.uniform(1.2, 3.0), f0 + rng.randint(4, 10)))
    for i, (s, ang, vh, vz, fsai) in enumerate(lista):
        t = T.caixa(f"DD_torrao_{i}", (s, s * 0.8, s * 0.7), col, terra)
        p0 = Vector(b((TERRA[0], CHAO + 0.1, TERRA[1])))
        for f in range(f0 - 1, f1 + 2):
            dt = max(0.0, (f - fsai) / T.FPS)
            z = p0.z + vz * dt - 4.9 * dt * dt
            if z < p0.z - 0.08:
                z = p0.z - 0.08 + 0.02
            t.location = (p0.x + math.cos(ang) * vh * dt * 0.6, p0.y + math.sin(ang) * vh * dt * 0.6, z)
            t.rotation_euler = (dt * 9.0, dt * 6.0, ang)
            t.keyframe_insert("location", frame=f)
            t.keyframe_insert("rotation_euler", frame=f)
        T.chave_vis(t, [(fsai, f1 + 1)], f0 - 1, f1 + 1)
    return ob


# ======================================================================================== o soldado e a criatura do plano 17
def _soldado(col, f0, f1):
    """O soldado inteiro do 17: atravessa o pátio para o oeste, andando, com a lanterna na mão esquerda (o feixe na frente)."""
    import soldado as SD
    from mathutils import Matrix
    arm = SD.criar(col)
    SD.itens(arm, lanterna=True, pe_de_cabra=False)
    osso = arm.data.bones["mao_e"]
    pai = arm.matrix_world @ osso.matrix_local @ Matrix.Translation((0, osso.length, 0))
    luzes = T.lanterna(col, arm, "soldado17", 40.0, 28.0, lugar=(0, 0, 0), giro=(0, 0, 0), osso="mao_e")
    for l in luzes:
        l.matrix_parent_inverse = Matrix.Identity(4)
        l.matrix_basis = pai.inverted() @ Matrix.Translation((6 * SD.PX, 0.0, 5.9 * SD.PX))
    arm.rotation_euler = (0.0, 0.0, math.radians(-90.0))        # o -Y dele para o oeste (-X)
    for f in range(f0 - 1, f1 + 2):
        x = -2829.2 - 1.25 * (f - f0) / T.FPS                     # o passo cauteloso, ~1,25 m/s
        arm.location = b((x, CHAO, -8682.55))
        arm.keyframe_insert("location", frame=f)
    SD.ciclo(arm, "andar", f0 - 1, f1 + 1)
    return arm, luzes


def _criatura(col, f0, f1):
    """A criatura (a forma B, o vazio da VN) saindo da terra atrás dele: a ação criatura_sair_da_terra (os quadros 1 a 42 dela, as mãos
    rompendo o chão uma de cada vez e o corpo se puxando) comprimida nos quadros f0 a f1, virada para o oeste (para as costas dele)."""
    bpy = T._bpy()
    import criatura as CR
    arm = CR.criar(col)
    CR.forma(arm, "b")
    CR.visao_noturna(arm, True)
    arm.location = b((TERRA[0], CHAO, TERRA[1]))
    arm.rotation_euler = (0.0, 0.0, math.radians(-90.0))
    arm.animation_data_create()
    arm.animation_data.action = bpy.data.actions.new("industria_criatura")
    chaves = CR._acao_terra()
    for fa, p in chaves:
        if fa > 42:
            continue
        f = f0 + (fa - 1) * (f1 - f0) / 41.0
        CR.pose(arm, p, int(round(f)))
    CR.pose(arm, chaves[0][1], f0 - 6)
    return arm


# ======================================================================================== a montagem
def trilha_16a(cam, d=(0.0, 0.0, 0.0)):
    """O 16a: a porta, os painéis, o giro para os quadros, agacha; 'd' (no jogo) leva as chaves da pega para a mão cair no fusível."""
    def m(p, k=1.0):
        return (p[0] + d[0] * k, p[1] + d[1] * k, p[2] + d[2] * k)
    o = CHAO + 1.62
    # ⛑ (a 1ª montagem) de x -2826 a câmera ficava dentro da parede: o vão da porta é o bloco x -2826 (de -2826 a -2825)
    # ⛑ (a 1ª conferência) no vão da porta o batente a 0,2 m estourava de branco: ele já começa um passo para dentro
    T.trilha(cam, [(T.quadros(16)[0], (-2825.5, o, -8680.45), (-2829.0, 63.9, -8678.6)),
                   (556, (-2825.7, o, -8680.2), (-2829.0, 64.0, -8678.0)),
                   (564, (-2826.1, o - 0.02, -8679.8), (-2828.4, 63.9, -8677.0)),
                   (571, (-2825.8, o - 0.1, -8679.4), (-2824.0, 63.7, -8678.3)),
                   (579, m((-2824.85, 64.02, -8678.75), 0.5), m((-2823.3, 63.5, -8678.55), 0.5)),
                   (PEGA, m((-2824.25, 63.95, -8678.6)), m((-2823.2, 63.45, -8678.5))),
                   (591, m((-2824.3, 63.97, -8678.6)), m((-2823.25, 63.5, -8678.5))),
                   (596, (-2824.75, 64.15, -8678.75), (-2823.6, 63.85, -8678.4)),
                   (CORTE_16 - 1, (-2824.95, 64.3, -8678.85), (-2823.9, 64.05, -8678.3))], CENTRO, tremor=0.3, semente=16)


def montar_no_blender():
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    from mathutils import Matrix, Vector
    sc = bpy.context.scene
    sc.name = "DD_industria"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ, colecao="industria", centro=CENTRO)
    col = bpy.data.collections.new("DD_industria")
    sc.collection.children.link(col)
    f16, f17 = (T.quadros(n) for n in PLANOS)
    ini, fim = f16[0], f17[1]
    # a lua: do noroeste, baixa, no 16 (atrás dos tanques no 16b: a borda deles recorta); no 17 (a VN) o luar sobe a 0,35 W/m²
    _w, lua = T.noite(sc, col, lua=0.08, lua_azimute=315.0, lua_elevacao=24.0, f_ini=ini - 2, f_fim=fim + 2)
    for f, e, az, el in ((ini, 0.08, 315.0, 24.0), (f17[0], 0.35, 160.0, 34.0)):
        a, h = math.radians(az), math.radians(el)
        de_onde = Vector((math.sin(a) * math.cos(h), math.cos(a) * math.cos(h), math.sin(h)))
        lua.rotation_euler = (-de_onde).to_track_quat("-Z", "Y").to_euler()
        lua.keyframe_insert("rotation_euler", frame=f)
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua, "CONSTANT")
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 61.5 - CENTRO[1])

    # ---------------------------------------------------------------- o plano 16a: a sala de controle, o fusível
    cam = T.camera(col, "DD_cam_p16a", 24)
    trilha_16a(cam)
    T.marcar(sc, "p16_sala", f16[0], cam)
    BR.POSES.update(POSES_INDUSTRIA)
    br = BR.criar(cam, nome="DD_braco_p16a")
    BR.animar(br, [(f16[0], "fora"), (576, "fora"), (582, "alcancar_fusivel"), (PEGA, "pega_fusivel"), (590, "pega_fusivel"),
                   (593, "arranca"), (598, "mostra"), (CORTE_16 - 1, "mostra")])
    T.chave_vis(br, [(f16[0], CORTE_16 - 1)], ini, fim)
    meio = base_dos_fusiveis(col)
    sc.frame_set(PEGA)
    bpy.context.view_layer.update()
    mao = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    alvo = meio.matrix_world.translation + Vector((0.0, 0.0, 0.05))      # a mão nas orelhas de pega, no alto do corpo
    dd = alvo - mao
    trilha_16a(cam, (dd.x, dd.z, -dd.y))
    sc.frame_set(PEGA)
    bpy.context.view_layer.update()
    mao = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    print("FUSIVEL a mão no", PEGA, "a", round((mao - alvo).length, 3), "m do fusível (o acerto", tuple(round(v, 3) for v in dd), ")",
          flush=True)
    # o fusível passa para a mão na pega: a cópia presa ao braço nasce onde ele está
    na_mao = fusivel(col, "DD_fusivel_mao")
    na_mao.parent = br
    na_mao.matrix_parent_inverse = Matrix.Identity(4)
    na_mao.matrix_basis = br.matrix_world.inverted() @ meio.matrix_world
    T.chave_vis(meio, [(ini, PEGA)], ini, fim)
    T.chave_vis(na_mao, [(PEGA + 1, CORTE_16 - 1)], ini, fim)
    luz = T.lanterna(col, cam, "p16a", 26.0, 18.0)            # os painéis a ~3 m, o fusível a 0,4 m
    T.acender(luz, [(ini, 1.0), (CORTE_16, 0.0)])
    po = T.poeira_na_camera(col, cam, "p16a", 0.03)
    T.chave_vis(po, [(f16[0], CORTE_16 - 1)], ini, fim)
    ar = T.caixa("DD_ar_sala", (6.0, 4.0, 2.9), col, T.mat_poeira("DD_ar_sala", 0.02, 0.5))
    ar.location = b((-2826.5, 64.5, -8678.5))
    ar.display_type = "BOUNDS"
    T.chave_vis(ar, [(f16[0], CORTE_16 - 1)], ini, fim)
    T.ciscos(col, "sala", b((-2826.4, 64.3, -8678.5)), (5.6, 3.6, 2.6), n=420, semente=16, f_ini=f16[0], f_fim=CORTE_16 - 1)
    T.foco(cam, 2.8, [(f16[0], 3.4), (556, 2.9), (564, 2.4), (571, 1.9), (579, 0.9), (PEGA, 0.55), (593, 0.5), (598, 0.45),
                      (CORTE_16 - 1, 0.5)])

    # ---------------------------------------------------------------- o plano 16b: os tanques vistos de baixo
    cam2 = T.camera(col, "DD_cam_p16b", 24, longe=800.0)
    o2 = CHAO + 1.62
    T.trilha(cam2, [(CORTE_16, (-2777.6, o2, -8619.2), (-2781.2, 66.0, -8623.2)),
                    (614, (-2777.9, o2, -8619.4), (-2781.6, 70.0, -8623.8)),
                    (624, (-2778.2, o2 - 0.05, -8619.6), (-2782.0, 74.5, -8624.4)),
                    (f16[1], (-2778.45, o2 - 0.1, -8619.75), (-2782.3, 78.5, -8625.0))], CENTRO, tremor=0.3, semente=26,
             passo_olho=(10, 0.02))
    T.marcar(sc, "p16_tanques", CORTE_16, cam2)
    luz2 = T.lanterna(col, cam2, "p16b", 320.0, 14.0)         # a medida do 3b1: 320 + 14 W com a parede a 5 a 13 m
    T.acender(luz2, [(ini, 0.0), (CORTE_16, 1.0), (f16[1] + 1, 0.0)])
    po2 = T.poeira_na_camera(col, cam2, "p16b", 0.008)
    T.chave_vis(po2, [(CORTE_16, f16[1])], ini, fim)
    T.foco(cam2, 2.8, [(CORTE_16, 5.0), (624, 9.0), (f16[1], 13.0)])

    # ---------------------------------------------------------------- o plano 17: a visão noturna de longe, o chão que se mexe
    import criatura as CR  # noqa: F401
    sold, luz_sold = _soldado(col, f17[0], f17[1])
    for o in [sold] + list(sold.children):
        T.chave_vis(o, [f17], ini, fim)
    T.acender(luz_sold, [(ini, 0.0), (f17[0], 1.0), (f17[1] + 1, 0.0)])
    monte = chao_que_se_mexe(col, f17[0], f17[1])
    T.chave_vis(monte, [f17], ini, fim)
    cri = _criatura(col, f17[0] + 6, f17[1])
    for o in [cri] + list(cri.children):
        T.chave_vis(o, [f17], ini, fim)
    cam17 = T.camera(col, "DD_cam_p17", 40, perto=0.1, longe=1500.0)
    # ⛑ (as conferências) em z -8704 a câmera ficava dentro de um prédio; de fora do pátio (do norte, do nordeste) o alambrado tapava o
    # chão que se mexe: ela ficou DENTRO do pátio, no canto nordeste, a 6 m do chão, olhando para o oeste pela faixa entre a cerca e a
    # sala: o chão se estufa na frente (a 7 m) e ele anda para longe (a 9,5 m), de costas
    olho17 = (-2820.5, 69.0, -8682.8)
    T.trilha(cam17, [(f17[0], olho17, (-2828.8, 63.6, -8682.6)),
                     (f17[1], (olho17[0] - 0.06, olho17[1], olho17[2] + 0.03), (-2829.2, 63.6, -8682.6))], CENTRO, tremor=0.04,
             semente=17)
    T.marcar(sc, "p17_vn", f17[0], cam17)
    ir = T.visao_noturna(col, cam17, "p17", energia=300.0, cone=60.0)    # ⛑ 700 W estourava o chão perto: a 7 a 10 m, 300 W
    ir["dd_watts"] = 300.0
    T.acender([ir], [(ini, 0.0), (f17[0], 1.0), (f17[1] + 1, 0.0)])
    T.foco(cam17, 4.0, [(f17[0], (Vector(b(olho17)) - Vector(b((-2829.0, 64.0, -8682.6)))).length)])

    # ---------------------------------------------------------------- a exposição
    # ⛑ (o lote 5b, a harmonia da noite, na resolução cheia) os painéis a ~3 m e o fusível mostrado (598, fora do núcleo do feixe)
    # liam escuros, e os tanques do 16b (o disco do feixe a 8 m e a borda contra o céu) quase sumiam: os painéis 1,6 -> 2,0, o
    # fusível na mão -0,5 -> 0,3 (a pega, com o quadro a 0,4 m no núcleo, já lia), os tanques +1 (2,2 -> 2,8)
    T.exposicao(sc, [(ini, 2.0, "rampa"), (564, 1.9, "rampa"), (576, 0.8, "rampa"), (PEGA, -0.2, "rampa"), (598, 0.3),
                     (CORTE_16, 2.2, "rampa"), (f16[1], 2.8), (f17[0], 3.0)])
    sc.camera = cam
    T.preparar_cena(sc, PLANOS, "industria")
    cab_cri = cri.matrix_world @ cri.pose.bones["cabeca"].head
    vis = conferir_visao(sc, [(cam, 552, [("o painel de controle", (-2828.6, 63.9, -8678.5))]),
                              (cam2, 630, [("o alto do tanque", (-2782.4, 76.0, -8624.6))]),
                              (cam17, f17[0] + 2, [("o chão que se mexe", (TERRA[0], CHAO + 0.1, TERRA[1])),
                                                   ("o soldado", (-2829.5, 64.2, -8682.55))])])
    os.makedirs(os.path.dirname(BLEND), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, "a cabeça da criatura no fim",
          tuple(round(v, 2) for v in cab_cri), flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)


def conferir_visao(sc, pedidos):
    """O raio de cada câmera até os pontos pedidos (do jogo): o que bate antes aparece."""
    bpy = T._bpy()
    from mathutils import Vector
    out = []
    for cam, f, alvos in pedidos:
        sc.frame_set(f)
        dg = bpy.context.evaluated_depsgraph_get()
        o = cam.matrix_world.translation.copy()
        for nome, p in alvos:
            d = Vector(b(p)) - o
            ini, achou = o.copy(), None
            for _ in range(16):
                resta = d.length - (ini - o).length - 0.3
                if resta <= 0:
                    break
                ok, onde, _n, _i, ob, _m = sc.ray_cast(dg, ini, d.normalized(), distance=resta)
                if not ok:
                    break
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos", "DD_braco", "DD_soldado", "DD_criatura", "DD_torrao")):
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


def folha_lote():
    """A folha do lote 3b2b (conferencia\\lote3b2b.png): 3 quadros de cada plano (o 12 com 6: o trem e a porta), a VN com a prévia."""
    import trailer03_ferrovia as TF
    pasta = os.path.join(PASTA, "conferencia", "lote3b2b")
    itens = [(n, f, os.path.join(pasta, f"q{f}.png")) for n in TF.PLANOS for f in TF.CONFERIR[n]]
    itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for n in PLANOS for f in CONFERIR[n]]
    return T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b2b.png"),
                               "Trailer 3 · lote 3b2b · a ferrovia (12 e 13) e a indústria (16 e 17) · em baixa (25 %, 16 amostras)",
                               vn=(13, 17))


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar_no_blender()
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = T.rodar_no_blender(os.path.abspath(__file__), "montar")
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "FUSIVEL", "rror", "Traceback",
                                                                                     "line "))))
        elif pedido[:1] == ["conferir"]:
            itens = conferir([int(x) for x in pedido[1:]] or None)
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b2b_industria.png"),
                                                "Trailer 3 · lote 3b2b · a indústria (planos 16 e 17) · em baixa (25 %, 16 amostras)",
                                                vn=(17,)))
        elif pedido[:1] == ["folha"]:
            print("folha:", folha_lote())
        else:
            print(__doc__)
