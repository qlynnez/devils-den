# -*- coding: utf-8 -*-
"""O TRAILER 3, a base militar (os planos 7 e 18; 23/10/2026, o lote 3b2a da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md,
a seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_base.py montar      # monta a cena e salva <trailer-03>\\blend\\base.blend
    python lab/video/trailer03_base.py conferir    # quadros em baixa de cada plano e a folha conferencia\\lote3b2a.png

O LUGAR (lido nos dados do mundo pelo `fatia`, 23/10/2026): a base (posto) da metrópole do centro, o chão do pátio em 74 (os pés em 75).
A cerca é um ALAMBRADO com a CONCERTINA em cima (não há muro). A PORTARIA fica na cerca LESTE (x -3360): o PORTÃO DE AÇO (5 blocos, z -4593
a -4589) com o vão aberto ao lado (z -4588 a -4585, mato seco), entre DUAS GUARITAS de concreto (x -3365 a -3362; a norte em z -4598 a
-4595, a sul em z -4583 a -4580): o térreo com a cadeira, a laje em 78 com o parapeito em 79 e um HOLOFOTE apagado em cada uma; os sacos
de areia na frente; a cerca de fora em x -3357. ⚠ Não há torre de vigia nos dados: o ponto "torre" (-3422, 75, -4621) do lote 1 são VIGAS
DE METAL deitadas no chão (2 fileiras de 9); quem faz a "torre de vigia" do 7 são as guaritas com o holofote na laje; nada é inventado.
O PAIOL: o bunker de concreto x -3391 a -3385, z -4580 a -4572 (o vão de dentro x -3390 a -3386, z -4579 a -4573; o teto em 78), a
PORTA DE AÇO no lado leste (x -3385, z -4577 e -4576); dentro, o ARMÁRIO DE ARMAS (-3390, 75, -4578) na parede oeste, a prateleira
porta-pallet (-3389 e -3388, 75, -4579), as caixas de papelão, os engradados e o extintor. O PÁTIO DAS VIATURAS (a "garagem" do roteiro: a
garagem militar só existe na base aérea a 16,8 km), a oeste do paiol: o blindado (-3420,5; a porta aberta), o jipe (-3415,5) e o caminhão
militar (-3405,5), em fila em z -4574,5, as frentes para o norte. ⚠ As 5 caixas militares dos dados ficam no pátio aberto a ~40 m do
paiol (-3411 a -3406, z -4619 a -4611): a caixa que a mão pega é a NOSSA lata de munição (verde-oliva, a alça, o fecho, o estêncil),
no pé do armário (como a bateria no armário do posto); se o dono quiser a caixa do jogo, o 18a corta para a pilha do pátio.

OS PLANOS: 7 (a introdução, 254 a 294), a câmera de cinema baixa e parada a 17 m da cerca, do lado de fora: o portão de aço e as duas
guaritas com o holofote, a concertina correndo para os lados e os prédios da base atrás, em silhueta contra a faixa do horizonte; o
luar baixo do oeste, atrás da base. 18 (664 a 726), a 1ª pessoa em DUAS câmeras com o corte na batida (k = 19, o quadro 707): 18a, dentro
do paiol: o feixe varre a prateleira e acha o armário de armas aberto, agacha e a mão pega a lata de munição no pé dele (a pega no 691) e
a traz para a luz; 18b, o pátio das viaturas: com a lata na mão, o feixe passa do jipe para o blindado de porta aberta. As peças
comuns vêm do lab/video/trailer03.py; o braço do lab/video/braco.py.
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = os.path.join(PASTA, "blend", "base.blend")
NPZ = os.path.join(PASTA, "mundo", "base", "base.npz")
CENTRO = (-3390, 75, -4600)
PLANOS = [7, 18]
CORTE_18 = 707                            # a batida k = 19 (13,165 + 19 x 0,857143 = 29,451 s): do paiol para o pátio
PEGA = 691                                # a mão fecha na alça da lata
CONFERIR = {7: [256, 275, 293], 18: [674, 693, 716]}
NICHO = ((-3388.88, -3388.12), (-4577.86, -4577.14))   # o vão de 1 bloco no pé do armário (entre a prateleira e a caixa de papelão)

POSES_BASE = {
    # (o ombro no espaço da câmera, o giro do braço em graus): o mesmo jeito do lab/video/braco.py e do posto
    "pegar": ((0.06, -0.25, -0.54), (34.0, 10.0, -2.0)),         # a mão no chão, na alça da lata
    "tirar": ((0.16, -0.27, -0.26), (24.0, 18.0, -6.0)),         # a lata vindo para a luz
    "carregar": ((0.22, -0.40, -0.30), (14.0, 8.0, -6.0)),       # a lata pendurada na mão, no canto de baixo à direita
}


def b(p):
    return T.para_blender(p, CENTRO)


def chao(x, z):
    import trailer03_intro as TI
    return TI.chao("base", x, z)


def lata_de_municao(col, nome):
    """A lata de munição (a de .50: 30 x 15,5 x 19 cm), a pintura verde-oliva gasta, a alça, o fecho e o estêncil amarelo; a origem é o
    topo da alça (a mão a pega por ali). Devolve o vazio pai."""
    bpy = T._bpy()
    raiz = bpy.data.objects.new(nome, None)
    col.objects.link(raiz)
    raiz.empty_display_size = 0.05
    oliva = T.mat_simples(nome + "_oliva", (0.052, 0.060, 0.032), asp=0.62, metal=0.0, relevo=0.25, escala_relevo=90.0)
    aco = T.mat_simples(nome + "_aco", (0.10, 0.095, 0.085), asp=0.45, metal=0.85)
    tinta = T.mat_simples(nome + "_estencil", (0.42, 0.33, 0.06), asp=0.7)
    pecas = [("corpo", (0.30, 0.155, 0.17), (0.0, 0.0, -0.142), oliva),
             ("tampa", (0.305, 0.16, 0.025), (0.0, 0.0, -0.0445), oliva),
             ("alca", (0.12, 0.022, 0.012), (0.0, 0.0, -0.006), aco),
             ("pe_alca_a", (0.012, 0.012, 0.022), (0.055, 0.0, -0.021), aco),
             ("pe_alca_b", (0.012, 0.012, 0.022), (-0.055, 0.0, -0.021), aco),
             ("fecho", (0.012, 0.06, 0.05), (0.156, 0.0, -0.065), aco),
             ("estencil_a", (0.20, 0.157, 0.028), (0.0, 0.0, -0.11), tinta),
             ("estencil_b", (0.13, 0.157, 0.016), (-0.035, 0.0, -0.165), tinta)]
    for parte, tam, onde, mat in pecas:
        ob = T.caixa(f"{nome}_{parte}", tam, col, mat)
        ob.parent = raiz
        ob.location = onde
    return raiz


def trilha_18a(cam, dz=0.0):
    """O 18a: o feixe na prateleira, acha o armário, agacha (dz acerta a altura do agachado para a mão chegar na alça), pega e sobe."""
    T.trilha(cam, [(664, (-3386.0, 76.62, -4575.2), (-3388.4, 76.0, -4579.3)),
                   (674, (-3386.3, 76.60, -4575.7), (-3389.4, 76.1, -4577.6)),
                   (682, (-3386.9, 76.25 + dz * 0.5, -4576.5), (-3389.2, 75.6 + dz * 0.5, -4577.6)),
                   (PEGA, (-3387.95, 75.85 + dz, -4577.35), (-3388.85, 75.05 + dz, -4577.5)),
                   (696, (-3387.85, 75.95 + dz * 0.6, -4577.3), (-3389.0, 75.4 + dz * 0.6, -4577.5)),
                   (CORTE_18 - 1, (-3387.5, 76.4, -4576.9), (-3389.5, 76.3, -4577.4))], CENTRO, tremor=0.3, semente=18)


def montar_no_blender():
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    from mathutils import Matrix, Vector
    sc = bpy.context.scene
    sc.name = "DD_base"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ, colecao="base", centro=CENTRO)
    col = bpy.data.collections.new("DD_base")
    sc.collection.children.link(col)
    f7, f18 = (T.quadros(n) for n in PLANOS)
    ini, fim = f7[0], f18[1]
    # a lua baixa do oeste: atrás da base no 7; no 18 ela vem do sudoeste e contorna as viaturas (dentro do paiol só a lanterna)
    # ⛑ (o lote 5b) com a lua atrás da base (268 graus) o portão de aço era uma faixa escura igual à cerca (a lua mais ao norte ou
    # mais alta não mudava nada: tudo de costas para ela); a lua do nor-nordeste, rasante (30 graus, 9 de altura, 0,09), pega de
    # lado a chapa do portão (as ripas e o brilho do aço) e a frente da guarita, e a cerca fina continua escura; o céu igual ao dos
    # outros planos de silhueta pela exposição 2,6 (T.HARMONIA)
    _w, lua = T.noite(sc, col, lua=0.09, lua_azimute=30.0, lua_elevacao=9.0, f_ini=ini - 2, f_fim=fim + 2)
    for f, e, az, el in ((ini, 0.09, 30.0, 9.0), (f18[0], 0.08, 235.0, 15.0)):
        a, h = math.radians(az), math.radians(el)
        de_onde = Vector((math.sin(a) * math.cos(h), math.cos(a) * math.cos(h), math.sin(h)))
        lua.rotation_euler = (-de_onde).to_track_quat("-Z", "Y").to_euler()
        lua.keyframe_insert("rotation_euler", frame=f)
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua, "CONSTANT")
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 59.9 - CENTRO[1])            # abaixo do ponto mais baixo da área (60): o 7 olha a cerca de baixo

    # ---------------------------------------------------------------- o plano 7: o portão e as guaritas em silhueta
    cam7 = T.camera(col, "DD_cam_p07", 24, perto=0.05, longe=3500.0)
    # ⛑ (a 1ª conferência) de 17,4 m com 28 mm o portão e as guaritas ficavam pequenos e o chão tomava o terço de baixo: 12,8 m
    xa, za = -3347.2, -4588.7
    ca = chao(xa, za)
    # ⛑ (a 2ª conferência) o quadro é em pé (9:16): as duas guaritas a +-25 graus não cabem; o enquadramento é a guarita norte (a
    # "torre" com o holofote na laje) e o portão de aço ao lado dela, a cerca com a concertina correndo para a esquerda
    alvo = (-3361.5, 78.6, -4593.6)
    T.trilha(cam7, [(f7[0], (xa, ca + 0.45, za), alvo),
                    (f7[1], (xa - 0.25, ca + 0.48, za + 0.04), (alvo[0], alvo[1] + 0.05, alvo[2]))], CENTRO, tremor=0.02, semente=7)
    T.marcar(sc, "p07_base", f7[0], cam7)
    T.foco(cam7, 4.0, [(f7[0], 13.0)])

    # ---------------------------------------------------------------- o plano 18a: o paiol, o armário, a lata
    cam = T.camera(col, "DD_cam_p18a", 24)
    trilha_18a(cam)
    T.marcar(sc, "p18_paiol", f18[0], cam)
    BR.POSES.update(POSES_BASE)
    br = BR.criar(cam, nome="DD_braco_p18a")
    BR.animar(br, [(f18[0], "fora"), (678, "fora"), (685, "pegar"), (PEGA + 1, "pegar"), (698, "tirar"), (CORTE_18 - 1, "tirar")])
    T.chave_vis(br, [(f18[0], CORTE_18 - 1)], ini, fim)
    # a lata no pé do armário; a cópia da mão nasce onde ela está (a altura do agachado acertada para a mão chegar na alça)
    lata = lata_de_municao(col, "DD_lata")
    sc.frame_set(PEGA)
    bpy.context.view_layer.update()
    mao = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    alca = 75.0 + 0.227                                              # o topo da alça com a lata no chão (no jogo)
    dz = (b((0, alca, 0))[2] + 0.02) - mao.z                         # ⛑ a mão está no Blender: comparar no Blender
    trilha_18a(cam, dz)
    sc.frame_set(PEGA)
    bpy.context.view_layer.update()
    mao = br.matrix_world @ Vector((0.0, 0.0, -0.78))
    (x0, x1), (z0, z1) = NICHO
    lo, hi = Vector(b((x0, 75.0, z0))), Vector(b((x1, 75.0, z1)))
    lata.location = (min(max(mao.x, min(lo.x, hi.x)), max(lo.x, hi.x)), min(max(mao.y, min(lo.y, hi.y)), max(lo.y, hi.y)),
                     b((0, alca, 0))[2])
    lata.rotation_euler = (0.0, 0.0, math.radians(84.0))          # a lata de comprido junto da parede do armário
    bpy.context.view_layer.update()
    print("LATA o agachado acertado em", round(dz, 3), "m; a mão no", PEGA, "em", tuple(round(v, 3) for v in mao), "; a lata em",
          tuple(round(v, 3) for v in lata.location), "; da alça à mão", round((lata.location - mao).length, 3), flush=True)
    lata_mao = lata_de_municao(col, "DD_lata_mao")
    lata_mao.parent = br
    lata_mao.matrix_parent_inverse = Matrix.Identity(4)
    lata_mao.matrix_basis = br.matrix_world.inverted() @ lata.matrix_world
    for o in lata.children:
        T.chave_vis(o, [(ini, PEGA - 1)], ini, fim)
    for o in lata_mao.children:
        T.chave_vis(o, [(PEGA, CORTE_18 - 1)], ini, fim)
    luz = T.lanterna(col, cam, "p18a", 26.0, 18.0)              # a medida do 3b1: 26 + 18 W com o que o feixe acha a 1 a 3 m
    T.acender(luz, [(ini, 0.0), (f18[0], 1.0), (CORTE_18, 0.0)])
    po = T.poeira_na_camera(col, cam, "p18a", 0.03)
    T.chave_vis(po, [(f18[0], CORTE_18 - 1)], ini, fim)
    ar = T.caixa("DD_ar_paiol", (4.8, 6.8, 2.9), col, T.mat_poeira("DD_ar_paiol", 0.02, 0.5))
    ar.location = b((-3387.5, 76.5, -4576.0))
    ar.display_type = "BOUNDS"
    T.chave_vis(ar, [(f18[0], CORTE_18 - 1)], ini, fim)
    T.ciscos(col, "paiol", b((-3387.6, 76.3, -4576.2)), (4.2, 6.0, 2.5), n=420, semente=18, f_ini=f18[0], f_fim=CORTE_18 - 1)
    # ⛑ (o lote 5b) na resolução cheia a lata do 694 (subindo para a luz) saía mole: o foco segue a lata medida na cena (o meio do
    # corpo, 14 cm abaixo da alça), não um chute
    dist = {}
    for fq in (694, 698, 702, CORTE_18 - 1):
        sc.frame_set(fq)
        bpy.context.view_layer.update()
        dist[fq] = round((lata_mao.matrix_world @ Vector((0.0, 0.0, -0.14)) - cam.matrix_world.translation).length, 3)
    print("LATA o foco na lata:", dist, flush=True)
    T.foco(cam, 2.8, [(f18[0], 3.4), (674, 2.5), (682, 1.3), (PEGA, 0.85), (694, dist[694]), (698, dist[698]), (702, dist[702]),
                      (CORTE_18 - 1, dist[CORTE_18 - 1])])

    # ---------------------------------------------------------------- o plano 18b: o pátio das viaturas, a lata na mão
    cam2 = T.camera(col, "DD_cam_p18b", 24, longe=800.0)
    T.trilha(cam2, [(CORTE_18, (-3412.4, 76.62, -4582.6), (-3416.0, 76.0, -4577.6)),
                    (716, (-3412.7, 76.62, -4582.3), (-3418.6, 76.2, -4577.9)),
                    (f18[1], (-3413.0, 76.62, -4582.0), (-3421.0, 76.3, -4578.2))], CENTRO, tremor=0.3, semente=28,
             passo_olho=(14, 0.025))
    T.marcar(sc, "p18_patio", CORTE_18, cam2)
    br2 = BR.criar(cam2, nome="DD_braco_p18b")
    BR.animar(br2, [(CORTE_18, "carregar"), (f18[1], "carregar")])
    T.chave_vis(br2, [(CORTE_18, f18[1])], ini, fim)
    lata2 = lata_de_municao(col, "DD_lata_mao_b")
    sc.frame_set(CORTE_18)
    bpy.context.view_layer.update()
    mao2 = br2.matrix_world @ Vector((0.0, 0.0, -0.78))
    giro = cam2.matrix_world.to_euler().z
    mw = Matrix.Translation(mao2 + Vector((0.0, 0.0, -0.01))) @ Matrix.Rotation(giro + math.radians(90.0), 4, "Z")
    lata2.parent = br2
    lata2.matrix_parent_inverse = Matrix.Identity(4)
    lata2.matrix_basis = br2.matrix_world.inverted() @ mw
    for o in lata2.children:
        T.chave_vis(o, [(CORTE_18, f18[1])], ini, fim)
    luz2 = T.lanterna(col, cam2, "p18b", 340.0, 14.0)           # ⛑ com 160 W as viaturas a 6 a 9 m sumiam; 5a: com 260 W o 18b lia escuro
    T.acender(luz2, [(ini, 0.0), (CORTE_18, 1.0), (f18[1] + 1, 0.0)])
    po2 = T.poeira_na_camera(col, cam2, "p18b", 0.009)            # 5a: 0,012 -> 0,009 com o feixe mais forte (sem virar neblina)
    T.chave_vis(po2, [(CORTE_18, f18[1])], ini, fim)
    T.foco(cam2, 2.8, [(CORTE_18, 6.2), (716, 7.6), (f18[1], 9.0)])

    # ---------------------------------------------------------------- a exposição
    # ⛑ (a 1ª conferência) o 7 com 2,6 lia como fim de tarde (o céu claro, o chão aceso): 2,0; no 18a o armário a 3,5 m sumia com
    # 0,7 e o chão a 0,8 m estourava com 0,0: a câmera que se acostuma de 1,9 a -0,7 (a lanterna fica a mesma, 26 + 18 W)
    # ⛑ (o lote 5b, a harmonia da noite, na resolução cheia) o 7 com 2,0 tinha o céu 1/3 mais escuro que o dos outros planos de
    # silhueta (1, 2, 4, 5, 6) e o portão sumia: 2,6 (o chão continua escuro: a lua rasante de lado não o acende); o armário a 3,5 m
    # 1,9 -> 2,6; a lata do 18a na luz lia escura (-0,5 a -0,7: o verde-oliva quase não devolve luz): 0,2; o pátio do 18b
    # 2,0 -> 2,3
    T.exposicao(sc, [(ini, 2.6), (f18[0], 2.6, "rampa"), (676, 2.3, "rampa"), (686, 0.8, "rampa"), (PEGA, 0.2, "rampa"),
                     (698, 0.2), (CORTE_18, 2.3)])
    sc.camera = cam7
    T.preparar_cena(sc, PLANOS, "base")
    vis = conferir_visao(sc, [(cam7, f7[0] + 2, [("o holofote da guarita norte", (-3362.5, 79.5, -4594.5)),
                                                  ("o portão de aço", (-3359.5, 76.2, -4591.0))]),
                              (cam, 676, [("o armário de armas", (-3389.4, 76.0, -4577.5))]),
                              (cam2, 712, [("o jipe", (-3416.0, 76.0, -4577.2)), ("o blindado", (-3421.0, 76.4, -4578.0))])])
    os.makedirs(os.path.dirname(BLEND), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, flush=True)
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
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos", "DD_braco", "DD_lata")):
                    ini = onde + d.normalized() * 0.002
                    continue
                achou = (ob.name, (onde - o).length)
                break
            out.append(f"{cam.name} q{f}: {nome} a {d.length:.1f} m: " + (f"BATE em {achou[0]} a {achou[1]:.1f} m" if achou else "livre"))
    return out


def conferir(planos=None):
    pasta = os.path.join(PASTA, "conferencia", "lote3b2a")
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
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "LATA", "rror", "Traceback",
                                                                                     "line "))))
        elif pedido[:1] == ["conferir"]:
            itens = conferir([int(x) for x in pedido[1:]] or None)
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b2a.png"),
                                                "Trailer 3 · lote 3b2a · a base militar (planos 7 e 18) · em baixa (25 %, 16 amostras)"))
        else:
            print(__doc__)
