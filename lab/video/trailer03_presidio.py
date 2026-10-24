# -*- coding: utf-8 -*-
"""O TRAILER 3, o presídio (os planos 6 e 19; 23/10/2026, o lote 3b1 da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md, a
seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_presidio.py montar      # monta a cena e salva <trailer-03>\\blend\\presidio.blend
    python lab/video/trailer03_presidio.py conferir    # quadros em baixa de cada plano e a folha

O LUGAR (lido nos dados do mundo, 23/10/2026): o presídio da metrópole de (-2385, -8151), o chão em 67 (a face de cima). O "MURO" é um
ALAMBRADO de 4 de altura (y 67 a 70) com os postes, x -2520 a -2465 e z -8839 a -8749, e a CONCERTINA em cima (y 71, 531 blocos); nos 4
cantos, 2 blocos para dentro, um POSTE de 8 (67 a 74) com o HOLOFOTE em 75 (apagado). ⚠ Não há torre de vigia nos dados: no 6, quem faz a
"torre" é o poste do holofote do canto; nada é inventado. O PAVILHÃO (x -2511 a -2474, z -8830 a -8782; 3 andares, o teto quebrado de 74 a
78): o térreo com os pés em 67 e o teto em 70; no meio, o pátio de sol a céu aberto (o alambrado em x -2496 e -2489); a ALA LESTE tem o
CORREDOR DAS CELAS (x -2482 a -2480, de z -8801 a -8821; a foto t3_presidio_celas é dele), as celas de 3 x 3 dos dois lados (as grades
enferrujadas em x -2483 e -2479, umas sem a porta: as "celas abertas"; os beliches, as privadas de aço, os colchões no chão, o entulho; as
janelinhas gradeadas em y 69 na parede de fora, x -2475) e, no fim do corredor, o SAGUÃO NORTE (z -8828 a -8822) com a escada para o 2º
andar e a cela da PORTA 4 (a porta_de_cela inteira, virada para o oeste, em (-2478, 67, -8823), separada pelo --separar; as outras 3
ficam no 2º andar e no bloco do sul).

OS PLANOS: 6 (a introdução, 213 a 253), a câmera de cinema aberta e baixa, na vala a noroeste do canto: o alambrado com a concertina
correndo para os dois lados, o poste do holofote no canto e o pavilhão quebrado atrás, tudo em silhueta contra a faixa do horizonte, o
luar baixo do sudeste; um travelling lateral lento. 19 (727 a 809), a 1ª pessoa DEVAGAR pelo corredor das celas (~1,2 m/s, 4 m): o feixe
entra numa cela da esquerda pelas grades (as sombras das barras), olha o corredor, entra na cela da direita (o beliche, a privada); A
LANTERNA FALHA NA BATIDA (a grade da música: as batidas k = 21, 22 e 23 caem nos quadros 748, 768,5 e 789,1: uma piscada, duas, e no 789 ela
morre por 7 quadros); quando volta, o feixe acha a PORTA 4, que se mexe sozinha (abre devagar, com um tremido). O luar entra pelas
janelinhas gradeadas das celas da direita (o leste). As peças comuns vêm do lab/video/trailer03.py.
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = os.path.join(PASTA, "blend", "presidio.blend")
NPZ = os.path.join(PASTA, "mundo", "presidio", "presidio.npz")
CENTRO = (-2495, 67, -8815)
PLANOS = [6, 19]
BATIDAS = [748, 768, 789]                 # as batidas dentro do 19 (13,165 + k x 0,857143 s, k = 21, 22, 23)
CONFERIR = {6: [214, 233, 252], 19: [730, 750, 762, 785, 800, 808]}


def b(p):
    return T.para_blender(p, CENTRO)


def chao(x, z):
    import trailer03_intro as TI
    return TI.chao("presidio", x, z)


def porta_que_se_mexe(col, sep):
    """A porta 4 (a inteira, virada para o oeste): um vazio na dobradiça (a borda norte da folha) e a folha filha dele; o giro negativo em
    Z leva a borda solta para o oeste, para o saguão (para fora da cela). Devolve o vazio."""
    bpy = T._bpy()
    from mathutils import Matrix, Vector
    ob = bpy.data.objects[sep["porta_de_cela_4"]]
    bpy.context.view_layer.update()             # ⛑ o objeto recém-criado ainda tem a matriz do mundo vazia
    mw = ob.matrix_world.copy()
    vs = [mw @ v.co for v in ob.data.vertices]
    xs, ys, zs = [v.x for v in vs], [v.y for v in vs], [v.z for v in vs]
    print("PORTA 4 a caixa (Blender):", [round(min(xs), 3), round(max(xs), 3)], [round(min(ys), 3), round(max(ys), 3)],
          [round(min(zs), 3), round(max(zs), 3)], flush=True)
    dob = bpy.data.objects.new("DD_porta_cela_dobradica", None)
    col.objects.link(dob)
    dob.empty_display_size = 0.1
    dob.location = Vector(((min(xs) + max(xs)) / 2, max(ys) - 0.04, min(zs)))
    mb = ob.matrix_basis.copy()
    ob.parent = dob
    ob.matrix_parent_inverse = Matrix.Translation(dob.location).inverted()
    ob.matrix_basis = mb
    return dob


def montar_no_blender():
    bpy = T._bpy()
    import blender_mundo as BM
    sc = bpy.context.scene
    sc.name = "DD_presidio"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ, colecao="presidio", centro=CENTRO)
    col = bpy.data.collections.new("DD_presidio")
    sc.collection.children.link(col)
    f6, f19 = (T.quadros(n) for n in PLANOS)
    ini, fim = f6[0], f19[1]
    # a lua baixa do sudeste: atrás do canto no 6; no 19 ela entra pelas janelinhas gradeadas do leste
    _w, lua = T.noite(sc, col, lua=0.10, lua_azimute=140.0, lua_elevacao=10.0, f_ini=ini - 2, f_fim=fim + 2)
    from mathutils import Vector
    for f, e, el in ((ini, 0.10, 10.0), (f19[0], 0.09, 22.0)):
        az = math.radians(140.0 if f == ini else 100.0)
        de_onde = Vector((math.sin(az) * math.cos(math.radians(el)), math.cos(az) * math.cos(math.radians(el)), math.sin(math.radians(el))))
        lua.rotation_euler = (-de_onde).to_track_quat("-Z", "Y").to_euler()
        lua.keyframe_insert("rotation_euler", frame=f)
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua, "CONSTANT")
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 60.9 - CENTRO[1])            # ⛑ em 66,9 o chão longe passava por cima da câmera da vala (o 6)

    # ---------------------------------------------------------------- o plano 6: o canto noroeste em silhueta
    cam6 = T.camera(col, "DD_cam_p06", 24, perto=0.05, longe=3500.0)
    xa, za = -2531.0, -8853.0
    ca = chao(xa, za)
    # ⛑ (a 1ª conferência) o travelling para a esquerda trazia um vulto enferrujado para o canto do quadro: agora a câmera avança
    # devagar para o canto (1,5 m) e sobe um pouco, inclinada para cima (o chão da vala tomava a metade de baixo)
    alvo = (-2516.5, ca + 9.6, -8832.0)
    T.trilha(cam6, [(f6[0], (xa, ca + 0.55, za), alvo),
                    (f6[1], (xa + 0.95, ca + 0.75, za + 1.15), (alvo[0], alvo[1] + 0.2, alvo[2]))], CENTRO, tremor=0.02, semente=6)
    T.marcar(sc, "p06_presidio", f6[0], cam6)
    T.foco(cam6, 4.0, [(f6[0], 20.0)])

    # ---------------------------------------------------------------- o plano 19: o corredor das celas, devagar
    cam = T.camera(col, "DD_cam_p19", 24)
    y = 68.6
    T.trilha(cam, [(f19[0], (-2479.75, y, -8816.0), (-2484.8, 67.8, -8818.6)),
                   (744, (-2479.8, y, -8816.9), (-2481.2, 68.4, -8824.5)),
                   (758, (-2479.9, y + 0.02, -8817.7), (-2476.8, 67.6, -8819.2)),
                   (776, (-2480.1, y, -8818.6), (-2480.3, 68.5, -8825.5)),
                   (792, (-2480.3, y + 0.02, -8819.6), (-2478.6, 68.2, -8823.8)),
                   (797, (-2480.4, y, -8820.0), (-2477.9, 68.0, -8823.2)),
                   (f19[1], (-2480.45, y, -8820.2), (-2477.8, 67.95, -8823.0))], CENTRO, tremor=0.3, semente=19,
             passo_olho=(14, 0.025))
    T.marcar(sc, "p19_celas", f19[0], cam)
    luz = T.lanterna(col, cam, "p19", 90.0, 20.0)       # ⛑ com 26 + 18 W o fundo do corredor e a porta a 4 m sumiam
    # a lanterna falha na batida: uma piscada (748), duas (768) e no 789 ela morre e volta engasgando (os fatores sem rampa)
    T.acender(luz, [(ini, 0.0), (f19[0], 1.0),
                    (748, 0.06), (749, 1.0),
                    (768, 0.04), (769, 0.75), (770, 0.03), (772, 1.0),
                    (789, 0.0), (794, 0.25), (795, 0.0), (797, 0.6), (798, 1.0),
                    (f19[1] + 1, 0.0)])
    po = T.poeira_na_camera(col, cam, "p19", 0.012)        # ⛑ com 0,03 e o ar de 0,02 o feixe virava neblina
    T.chave_vis(po, [f19], ini, fim)
    ar = T.caixa("DD_ar_corredor", (3.2, 9.0, 3.0), col, T.mat_poeira("DD_ar_corredor", 0.008, 0.5))
    ar.location = b((-2480.5, 68.5, -8820.5))
    ar.display_type = "BOUNDS"
    T.chave_vis(ar, [f19], ini, fim)
    T.ciscos(col, "corredor", b((-2480.5, 68.4, -8819.0)), (3.0, 8.0, 2.6), n=420, semente=19, f_ini=f19[0], f_fim=f19[1])
    T.foco(cam, 4.0, [(f19[0], 4.6), (744, 6.0), (758, 2.6), (776, 5.0), (792, 4.4), (797, 4.0), (f19[1], 3.8)])
    # a porta 4 se mexe sozinha: começa no escuro, antes da batida do 789, e ainda abre devagar quando a luz volta (com o tremido)
    dob = porta_que_se_mexe(col, res["separados"])
    for f, a in ((ini, 0.0), (781, 0.0), (783, -2.0), (786, -3.5), (790, -7.0), (795, -10.0), (799, -15.5), (801, -16.0),
                 (802, -18.5), (805, -27.0), (808, -36.0), (f19[1] + 2, -41.0)):
        dob.rotation_euler = (0.0, 0.0, math.radians(a))
        dob.keyframe_insert("rotation_euler", frame=f)
    T.interpolar(dob, "BEZIER")

    # ---------------------------------------------------------------- a exposição
    # ⛑ (o lote 5b, a harmonia da noite, na resolução cheia) o corredor do 19 lia mais escuro que os outros planos da lanterna (o
    # feixe nas grades a 2 a 4 m quase não passava da metade do brilho): 1,6 -> 2,1 (a noite continua escura; a falha da batida
    # continua o preto)
    T.exposicao(sc, [(ini, 2.6), (f19[0], 2.1)])
    sc.camera = cam6
    T.preparar_cena(sc, PLANOS, "presidio")
    vis = conferir_visao(sc, [(cam6, f6[0] + 2, [("o holofote do canto", (-2517.5, 75.5, -8836.5)),
                                                  ("a concertina do canto", (-2519.5, 71.5, -8838.5))]),
                              (cam, 800, [("a porta 4", (-2477.6, 68.0, -8822.6))])])
    os.makedirs(os.path.dirname(BLEND), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "separados", res["separados"], "quadros", sc.frame_start, sc.frame_end,
          flush=True)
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
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos")):
                    ini = onde + d.normalized() * 0.002
                    continue
                achou = (ob.name, (onde - o).length)
                break
            out.append(f"{cam.name} q{f}: {nome} a {d.length:.1f} m: " + (f"BATE em {achou[0]} a {achou[1]:.1f} m" if achou else "livre"))
    return out


def conferir(planos=None):
    itens = []
    pasta = os.path.join(PASTA, "conferencia", "lote3b1")
    todos = [f for n in (planos or PLANOS) for f in CONFERIR[n]]
    for l in T.renderizar(BLEND, todos, pasta):
        print(l, flush=True)
    for n in (planos or PLANOS):
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in CONFERIR[n]]
    return itens


def folha_lote():
    """A folha do lote 3b1 (conferencia\\lote3b1.png): 3 quadros de cada plano (o 14 tem 6: o hangar e a escada; o 19 tem 6: as falhas
    da lanterna e a porta), a VN com a prévia verde ao lado."""
    import trailer03_aeroporto as TA
    pasta = os.path.join(PASTA, "conferencia", "lote3b1")
    itens = []
    for n, lista in ((5, TA.CONFERIR[5]), (6, CONFERIR[6]), (14, TA.CONFERIR[14]), (15, TA.CONFERIR[15]), (19, CONFERIR[19])):
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in lista]
    return T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b1.png"),
                               "Trailer 3 · lote 3b1 · o aeroporto (5, 14, 15) e o presídio (6, 19) · em baixa (25 %, 16 amostras)",
                               vn=(15,))


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar_no_blender()
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = T.rodar_no_blender(os.path.abspath(__file__), "montar")
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "PORTA", "rror", "Traceback",
                                                                                     "line "))))
        elif pedido[:1] == ["conferir"]:
            itens = conferir([int(x) for x in pedido[1:]] or None)
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b1_presidio.png"),
                                                "Trailer 3 · lote 3b1 · o presídio (planos 6 e 19) · em baixa"))
        elif pedido[:1] == ["folha"]:
            print("folha:", folha_lote())
        else:
            print(__doc__)
