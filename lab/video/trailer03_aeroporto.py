# -*- coding: utf-8 -*-
"""O TRAILER 3, o aeroporto (os planos 5, 14 e 15; 23/10/2026, o lote 3b1 da produção; o roteiro: docs/video/trailer-03-fora-das-cidades.md,
a seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_aeroporto.py montar      # monta a cena e salva <trailer-03>\\blend\\aeroporto.blend
    python lab/video/trailer03_aeroporto.py conferir    # quadros em baixa de cada plano e a folha (a VN com a prévia verde ao lado)

O LUGAR (lido nos dados do mundo, 23/10/2026): o aeroporto internacional de (7542, 3417), o chão em 69 (a face de cima). A TORRE DE
CONTROLE: a base de 16 x 16 (x 7438 a 7453, z 3633 a 3648, o topo em 73; a sala de operações no térreo, com os painéis de controle na
parede oeste) e o fuste de 12 x 12 (x 7440 a 7451, z 3635 a 3646) até a laje do teto em 108 (a face de cima em 109). No meio, o NÚCLEO
da escada (as paredes em x 7443 e 7448, z 3638 e 3643; o vão de entrada no sul, em (7445, 69, 3643)): a escada de concreto de 32
degraus (os outros 5 dos 37 ficam no terminal e no hangar) sobe em tesoura num poço de 2 x 4, um lance de 4 degraus para o NORTE na
coluna x 7447 (69 a 72, 77 a 80, 85 a 88, 93 a 96, 101 a 104) e um para o SUL na x 7446 (73 a 76, 81 a 84, 89 a 92, 97 a 100); ao lado
dos lances, o vão aberto de 2 x 4 (x 7444 e 7445) desce até o térreo. Em cima, a CABINE (os pés em 105, o teto em 108): as vidraças
quebradas em volta (x 7441 a 7450, z 3636 a 3645; no norte, os vãos sem vidro em x 7446 a 7448 (y 105), 7444 a 7446 (106) e 7444 e
7445 (107)). O HANGAR do meio (x 7502 a 7563, z 3532 a 3593, a boca para o norte): o jato regional (as peças "aviao_jr", a ferrugem 1 a
3) com o eixo em x 7531,3, o nariz em z ~3542 (para a boca) e a cauda em ~3572, os motores em (7527,4 e 7535,4; 3555,4), as asas em z 3555
a 3559. A PISTA de 864 de leste a oeste, de z 3388 a 3443 (o eixo em 3417), a ~220 m ao norte da torre.

OS PLANOS: 5 (a introdução, 172 a 212), a câmera de cinema BAIXA a 46 m ao norte da torre, olhando para o sul e para cima: a torre
apagada em silhueta contra a faixa do horizonte, o luar baixo atrás dela (do sul-sudeste: só um fio de luz na face leste); 14 (474 a
527), a 1ª pessoa com a lanterna, DUAS câmeras com o corte na batida de 501: o hangar (o feixe acha o nariz do jato na boca do hangar e
corre pelas janelas até o motor, andando rápido) e a escada da torre, subindo correndo (um lance inteiro para o norte, a volta de 180
graus no alto com a mão na parede, o começo do lance para o sul); 15 (528 a 541, o 3º buraco da batida), a VISÃO NOTURNA do alto da
torre: a câmera dentro da cabine, no vão sem vidro da parede norte, a lente longa (100 mm) inclinada para baixo: a pista escura no terço
de cima, o pátio embaixo; a criatura (o vazio, a forma B, o rastejar acelerado) cruza a pista de leste a oeste, rápida demais (~36 m/s).
As peças comuns vêm do lab/video/trailer03.py.
"""
import json
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
BLEND = os.path.join(PASTA, "blend", "aeroporto.blend")
NPZ = os.path.join(PASTA, "mundo", "aeroporto", "aeroporto.npz")
CENTRO = (7480, 69, 3600)
PLANOS = [5, 14, 15]
CORTE_14 = 501                      # a batida k = 9 (28,88 s da música): o hangar -> a escada
TORRE = (7446.0, 3641.0)            # o meio da torre
CONFERIR = {5: [173, 192, 211], 14: [477, 489, 499, 504, 514, 524], 15: [529, 535, 540]}


def b(p):
    return T.para_blender(p, CENTRO)


def chao(x, z):
    import trailer03_intro as TI
    return TI.chao("aeroporto", x, z)


# ======================================================================================== o braço da 1ª pessoa: as poses deste plano
POSES_AERO = {
    # (o ombro no espaço da câmera, o giro do braço em graus): o jeito do lab/video/braco.py
    "corre_a": ((0.22, -0.40, -0.26), (22.0, 14.0, -10.0)),      # o braço que bombeia na corrida: a mão sobe no canto de baixo
    "corre_b": ((0.30, -0.62, -0.20), (4.0, 2.0, -8.0)),         # e desce para fora do quadro
    "parede": ((0.10, -0.22, -0.30), (30.0, 22.0, -2.0)),        # a mão espalmada na parede do patamar, na volta
}


# ======================================================================================== a montagem
def montar_no_blender():
    bpy = T._bpy()
    import blender_mundo as BM
    import braco as BR
    import criatura as CR
    sc = bpy.context.scene
    sc.name = "DD_aeroporto"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    res = BM.carregar(NPZ, colecao="aeroporto", centro=CENTRO)
    col = bpy.data.collections.new("DD_aeroporto")
    sc.collection.children.link(col)
    f5, f14, f15 = (T.quadros(n) for n in PLANOS)
    ini, fim = f5[0], f15[1]
    # a lua baixa do sul-sudeste (atrás da torre no 5; atrás da câmera no 15, acendendo a pista para a VN)
    _w, lua = T.noite(sc, col, lua=0.10, lua_azimute=155.0, lua_elevacao=12.0, f_ini=ini - 2, f_fim=fim + 2)
    for f, e in ((ini, 0.10), (f14[0], 0.06), (f15[0], 0.35)):
        lua.data.energy = e
        lua.data.keyframe_insert("energy", frame=f)
    T.interpolar(lua.data, "CONSTANT")
    T.chao_longe(col, 68.9 - CENTRO[1])

    # ---------------------------------------------------------------- o plano 5: a torre em silhueta, a câmera baixa
    cam5 = T.camera(col, "DD_cam_p05", 24, perto=0.05, longe=3500.0)
    x0, z0 = 7449.0, 3595.0
    c0 = chao(x0, z0)
    T.trilha(cam5, [(f5[0], (x0, c0 + 0.45, z0), (7446.4, 86.0, 3641.0)),
                    (f5[1], (x0 - 0.25, c0 + 0.58, z0 + 2.5), (7446.3, 86.6, 3641.0))], CENTRO, tremor=0.02, semente=5)
    T.marcar(sc, "p05_torre", f5[0], cam5)
    T.foco(cam5, 4.0, [(f5[0], 46.0), (f5[1], 43.5)])

    # ---------------------------------------------------------------- o plano 14a: o hangar (474 a 500)
    cam_h = T.camera(col, "DD_cam_p14_hangar", 24)
    olho = chao(7538.4, 3540.0) + 1.62
    T.trilha(cam_h, [(f14[0], (7538.3, olho, 3539.0), (7531.0, 72.2, 3544.0)),
                     (483, (7538.45, olho, 3540.4), (7531.4, 72.2, 3547.5)),
                     (492, (7538.6, olho, 3541.8), (7532.6, 71.9, 3552.5)),
                     (CORTE_14 - 1, (7538.7, olho, 3543.0), (7535.4, 70.6, 3555.6))], CENTRO, tremor=0.35, semente=14,
             passo_olho=(8, 0.035))
    T.marcar(sc, "p14_hangar", f14[0], cam_h)
    # ⛑ (a 1ª conferência) com 40 + 28 W o jato a 8 a 13 m ficava no escuro e o halo largo estourava o entulho perto: o núcleo forte e o
    # halo fraco (a lanterna tática de verdade: o feixe a 8 m é centenas de vezes o luar)
    luz_h = T.lanterna(col, cam_h, "p14_hangar", 320.0, 14.0)
    T.acender(luz_h, [(ini, 0.0), (f14[0], 1.0), (CORTE_14, 0.0)])
    po_h = T.poeira_na_camera(col, cam_h, "p14_hangar", 0.008)   # ⛑ com 0,03 o feixe de 320 W virava neblina
    T.chave_vis(po_h, [(f14[0], CORTE_14 - 1)], ini, fim)
    T.ciscos(col, "hangar", b((7535.0, 71.0, 3546.0)), (8.0, 9.0, 3.0), n=420, semente=14, f_ini=f14[0], f_fim=CORTE_14)
    T.foco(cam_h, 2.8, [(f14[0], 8.4), (483, 8.6), (492, 11.0), (CORTE_14 - 1, 12.6)])

    # ---------------------------------------------------------------- o plano 14b: a escada da torre, subindo correndo (501 a 527)
    # os lances (os pés no meio do degrau: o de y Y tem o topo em Y + 1 no fundo e Y + 0,5 na frente; a escada sobe a 45 graus): o lance
    # NORTE (x 7447) de 85 a 88, a volta no alto (o degrau (7446, 89, 3639)), o lance SUL (x 7446) de 89 a 92; o olho a 1,5 m dos pés
    # (correndo, curvado), olhando para cima, para os degraus que sobem na frente
    # ⛑ (a 1ª conferência) começando no alto de um lance a parede do patamar enchia o quadro e estourava: agora ele pega o lance inteiro
    def pe_norte(z):
        return 85.75 + (3642.5 - z)

    def pe_sul(z):
        return 89.75 + (z - 3639.5)

    cam_e = T.camera(col, "DD_cam_p14_escada", 24)
    T.trilha(cam_e, [(CORTE_14, (7447.5, pe_norte(3642.4) + 1.5, 3642.4), (7447.5, 88.1, 3639.4)),
                     (507, (7447.52, pe_norte(3641.3) + 1.5, 3641.3), (7447.45, 89.0, 3638.6)),
                     (513, (7447.5, pe_norte(3639.95) + 1.5, 3639.95), (7445.4, 90.6, 3639.4)),
                     (516, (7447.0, 90.35, 3639.6), (7446.2, 91.0, 3642.2)),
                     (519, (7446.5, pe_sul(3639.6) + 1.5, 3639.6), (7446.5, 92.9, 3642.6)),
                     (f14[1], (7446.5, pe_sul(3641.2) + 1.5, 3641.2), (7446.45, 94.0, 3644.0))], CENTRO, tremor=0.35, semente=15,
             passo_olho=(5, 0.04))
    T.marcar(sc, "p14_escada", CORTE_14, cam_e)
    # ⛑ 26 + 18 W estourava a parede a 0,5 m; 12 + 8 W, tudo escuro. (o lote 5b, a resolução cheia) com o feixe na linha da lente o
    # disco caía na parede do patamar e os degraus não liam: a lanterna aponta 18 graus abaixo da lente (quem sobe correndo ilumina
    # os degraus da frente), o disco anda pelos degraus e a parede fica com o espalhado
    luz_e = T.lanterna(col, cam_e, "p14_escada", 30.0, 9.0, giro=(-18.0, -5.0, 0.0))
    T.acender(luz_e, [(ini, 0.0), (CORTE_14, 1.0), (f14[1] + 1, 0.0)])
    po_e = T.poeira_na_camera(col, cam_e, "p14_escada", 0.02)
    T.chave_vis(po_e, [(CORTE_14, f14[1])], ini, fim)
    T.ciscos(col, "escada", b((7446.5, 87.0, 3641.0)), (3.6, 4.2, 6.0), n=320, semente=15, f_ini=CORTE_14, f_fim=f14[1])
    BR.POSES.update(POSES_AERO)
    br = BR.criar(cam_e, nome="DD_braco_p14")
    BR.animar(br, [(CORTE_14, "corre_b"), (504, "corre_a"), (507, "corre_b"), (510, "corre_a"), (513, "corre_b"), (516, "corre_b"),
                   (519, "corre_b"), (522, "corre_a"), (525, "corre_b"), (f14[1], "corre_b")])
    T.chave_vis(br, [(CORTE_14, f14[1])], ini, fim)
    T.foco(cam_e, 4.0, [(CORTE_14, 2.0), (507, 1.8), (513, 1.1), (516, 1.4), (519, 2.0), (f14[1], 1.9)])

    # ---------------------------------------------------------------- o plano 15: a VN do alto da torre, a pista e a forma
    # ⛑ (a 1ª conferência) de x 7445,5 as vidraças de baixo (y 105) tomavam o pé do quadro e o céu estourava no alto: a câmera foi para a
    # coluna x 7448 (os vãos de 105 e 106 sem vidro) e inclinou mais (o centro a -13 graus): a pista no terço de cima, o pátio embaixo
    cam15 = T.camera(col, "DD_cam_p15", 100, perto=0.05, longe=3000.0)
    olho15 = (7448.5, 106.3, 3637.1)
    T.trilha(cam15, [(f15[0], olho15, (7447.4, 69.2, 3478.0)),
                     (f15[1], (olho15[0] + 0.01, olho15[1], olho15[2]), (7447.0, 69.2, 3478.0))], CENTRO, tremor=0.05, semente=16)
    T.marcar(sc, "p15_vn", f15[0], cam15)
    ir = T.visao_noturna(col, cam15, "p15", energia=40.0, cone=70.0)   # o iluminador da câmera: só acende a vidraça perto
    ir["dd_watts"] = 40.0
    T.acender([ir], [(ini, 0.0), (f15[0], 1.0), (fim + 1, 0.0)])
    T.foco(cam15, 5.6, [(f15[0], 222.0)])
    # a criatura: a forma B, o vazio da VN, o rastejar acelerado (uma volta a cada 4 quadros), cruzando a pista de leste a oeste
    cri = CR.criar(col)
    CR.forma(cri, "b")
    CR.visao_noturna(cri, True)
    cri.rotation_euler = (0.0, 0.0, math.radians(-90.0))           # o -Y dela (a frente do rastejar) para o oeste (-X)
    cri.animation_data_create()
    cri.animation_data.action = bpy.data.actions.new("aeroporto_criatura")
    zc = 3421.5
    for f in range(f15[0] - 3, f15[1] + 4):
        x = 7468.0 - 1.5 * (f - (f15[0] + 1))                          # ~36 m/s (130 km/h): rápida demais, mas ainda uma forma
        cri.location = b((x, chao(x, zc), zc + 0.35 * math.sin(f * 0.9)))
        cri.keyframe_insert("location", frame=f)
        CR.pose(cri, CR.p_rastejar(((f - f15[0]) * 0.25) % 1.0), f)
    for o in [cri] + list(cri.children):
        T.chave_vis(o, [f15], ini, fim)

    # ---------------------------------------------------------------- a exposição (sem rampa entre os planos)
    # ⛑ (o lote 5b, a harmonia da noite, na resolução cheia) o jato do 14a lia escuro e o céu pelo teto do hangar ficava a 1/2 do
    # céu dos planos de silhueta: +0,8 (1,8 -> 2,4); a VN do 15 ficava 2 pontos abaixo das outras VN (a pista a 220 m só com o
    # luar): 3,4 -> 4,9, e a forma preta passa contra a pista mais clara (a lente continua a de 100 mm: a escolha é do dono)
    T.exposicao(sc, [(ini, 2.6), (f14[0], 1.8, "rampa"), (CORTE_14 - 1, 2.4), (CORTE_14, 0.6), (f15[0], 4.9)])
    sc.camera = cam5
    T.preparar_cena(sc, PLANOS, "aeroporto")
    vis = conferir_visao(sc, [(cam5, f5[0] + 2, [("o pé da torre", (7446.0, 71.0, 3633.0)), ("o topo da torre", (7446.0, 108.5, 3641.0))]),
                              (cam5, f5[1] - 2, [("o topo da torre", (7446.0, 108.5, 3641.0))]),
                              (cam15, f15[0] + 6, [("a pista onde a forma passa", (7456.8, 69.6, 3421.5)),
                                                    ("o eixo da pista", (7446.5, 69.3, 3417.0))]),
                              (cam_h, 483, [("o nariz do jato", (7531.0, 71.6, 3544.5))])])
    os.makedirs(os.path.dirname(BLEND), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=BLEND, compress=True)
    print("MONTADA", BLEND, "faces do mundo", res["faces"], "quadros", sc.frame_start, sc.frame_end, flush=True)
    for linha in vis:
        print("VISAO", linha, flush=True)


def conferir_visao(sc, pedidos):
    """O raio de cada câmera até os pontos pedidos (do jogo): o que bate antes aparece. pedidos = [(câmera, quadro, [(nome, ponto)])]."""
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
                if ob.name.startswith(("DD_ar", "DD_poeira", "DD_ciscos", "DD_criatura")):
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


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar_no_blender()
    else:
        pedido = sys.argv[1:]
        if pedido[:1] == ["montar"]:
            saida = T.rodar_no_blender(os.path.abspath(__file__), "montar")
            print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "VISAO", "rror", "Traceback", "line "))))
        elif pedido[:1] == ["conferir"]:
            itens = conferir([int(x) for x in pedido[1:]] or None)
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3b1_aeroporto.png"),
                                                "Trailer 3 · lote 3b1 · o aeroporto (planos 5, 14 e 15) · em baixa", vn=(15,)))
        else:
            print(__doc__)
