# -*- coding: utf-8 -*-
"""O TRAILER 3, a introdução: as estruturas em silhueta (os planos 1 a 4; 23/10/2026, o lote 3a da produção; o roteiro:
docs/video/trailer-03-fora-das-cidades.md, a seção 5; o diário: C:\\Users\\pedro\\.devilsden-build-video\\video\\trailer-03\\producao.md).

    python lab/video/trailer03_intro.py montar [PLANO ...]     # monta cada plano e salva <trailer-03>\\blend\\intro_pNN_<locação>.blend
    python lab/video/trailer03_intro.py conferir [PLANO ...]   # 3 quadros em baixa por plano (o começo, o meio, o fim) e a folha

A CÂMERA DE CINEMA, um plano por grave (~1,71 s). O LUAR só para as silhuetas, nada aceso nas estruturas: o céu quase preto com a faixa
do horizonte um pouco mais clara (é contra ela que as torres, o lixo, a borda da cava e a cauda do avião recortam), as nuvens escuras
passando devagar, o chão longe fechando o horizonte. As peças comuns (a noite, a câmera, o foco, o motor) vêm do lab/video/trailer03.py.
Cada plano tem a sua locação importada pelo lote 1 (a "linha" ganhou a faixa "linha_norte", com a 6ª torre, no lote 3a) e o que se
mexe nele (cinema, arte nossa): 1, os cabos entre as torres (os "fios" do jogo não vêm no importador) e o cabo solto que balança; 2, o
saco plástico que voa; 3, a pedrinha que cai da borda; 4, nada (o avião caído, só o queimado, sem fogo).
O lote 3b herda o jeito: os planos 5 a 7 (o aeroporto, o presídio, a base) entram na tabela PLANOS com a câmera e a lua de cada um.
"""
import math
import os
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, AQUI)
import trailer03 as T  # noqa: E402

PASTA = T.PASTA
MUNDO = os.path.join(PASTA, "mundo")


def npz(loc):
    return os.path.join(MUNDO, loc, f"{loc}.npz")


def chao(loc, x, z):
    """A altura do chão (a face de cima do bloco mais alto) na coluna (x, z) do jogo, pelo mapa de alturas do importador."""
    import json
    import numpy as np
    a = np.load(os.path.join(MUNDO, loc, f"{loc}_altura.npy"))
    o = json.load(open(os.path.join(MUNDO, loc, f"{loc}.json"), encoding="utf-8"))["origem"]
    return float(a[int(math.floor(x)) - o[0], int(math.floor(z)) - o[2]]) + 1.0


def _direcao(rumo, inclinacao, d=12.0):
    """Um ponto a 'd' metros na direção (rumo em graus: 0 = norte do jogo (-z), 90 = leste (+x); inclinação em graus: + para cima)."""
    r, i = math.radians(rumo), math.radians(inclinacao)
    return (math.sin(r) * math.cos(i) * d, math.sin(i) * d, -math.cos(r) * math.cos(i) * d)


def _olhar(olho, rumo, inclinacao, d=12.0):
    dx, dy, dz = _direcao(rumo, inclinacao, d)
    return (olho[0] + dx, olho[1] + dy, olho[2] + dz)


# ======================================================================================== os planos
# (os pontos são do JOGO; o centro da cena vai para a origem do Blender)
def p01():
    # as linhas de alta tensão: a 7ª torre (a ponta em (-1355, 101, -3776), os braços ao longo do x, as correntes dos isoladores em x
    # -1362 e -1348, y 89 a 95) e a 6ª, a 228 m para o norte-noroeste (a ponta em (-1437, 96, -3989)). A câmera a 36 m ao sul da 7ª,
    # perto do chão, olha para o norte-noroeste, para cima: a 7ª alta à direita, a 6ª pequena no horizonte à esquerda, os cabos entre
    # elas; ela SOBE devagar (1 m -> 3,2 m), e o morrinho da frente vai descobrindo a linha
    # ⛑ 23/10/2026 (a 1ª conferência): de (-1350, -3740) o morro do leste tapava a torre; o lugar novo saiu da busca de visada nos
    # mapas de altura (a 7ª livre até o pé, a 6ª acima de 77; as duas no quadro de 24 mm)
    x, z = -1355.0, -3745.0
    c = chao("linha", x, z)
    olho0, olho1 = (x, c + 1.0, z), (x - 0.3, c + 3.2, z - 0.4)
    alvo = (-1359.7, c + 9.3, -3775.6)
    return dict(loc="linha", extra=["linha_norte"], centro=(-1354, 65, -3760), lente=24, fstop=4.0, foco=37.0,
                trilha=[(0, olho0, alvo), (48, olho1, (alvo[0], alvo[1] + 0.4, alvo[2]))], tremor=0.02,
                lua=0.10, lua_azimute=292.0, lua_elevacao=16.0, chao_longe=62.0, expo=2.6, extras="cabos")


def p02():
    # o aterro (o topo em 79 a 80; a encosta sul desce em degraus de z -8975 até a base em 70, em z -8952): a câmera no pé da encosta,
    # baixa (0,7 m), de longe (~48 m do topo): os degraus, o carro velho (x -2496 a -2493, até y 83), os respiros de gás (os postes com
    # as tampas, x -2474 a -2459, até 84), os sacos de lixo, em silhueta contra a faixa do horizonte; o saco plástico voa da direita
    # para a esquerda, a ~11 m, contra o céu
    # ⛑ 23/10/2026 (a 1ª conferência): do pé da encosta o aterro era uma parede escura de topo reto; a câmera sobe para a BEIRA do
    # topo e olha para o norte, rente ao lixo: os sacos, o carro velho e os respiros recortam contra a faixa do horizonte
    x, z = -2487.0, -8976.5
    c = chao("aterro", x, z)
    olho0, olho1 = (x, c + 1.55, z), (x - 0.5, c + 1.62, z - 0.25)
    alvo0 = (-2490.5, c + 1.55 + 30 * math.tan(math.radians(5)), -9006.0)
    return dict(loc="aterro", centro=(-2488, 79, -8990), lente=28, fstop=3.2, foco=[(49, 3.8), (89, 4.2)],
                trilha=[(49, olho0, alvo0), (89, olho1, (alvo0[0] - 0.6, alvo0[1], alvo0[2]))], tremor=0.025,
                lua=0.10, lua_azimute=15.0, lua_elevacao=12.0, chao_longe=68.5, expo=2.6, extras="saco")


def p03():
    # a mineradora: a câmera parada na borda norte da cava (x 4700: o topo em 64 até z -6108, um degrau em 60, o fundo em 57), olhando
    # para o sul; ela INCLINA para baixo (de -8 a -64 graus) seguindo a pedrinha que rola da borda (98), bate no degrau (~123) e some no
    # preto. A lua baixa vem do norte, de trás da câmera: a parede norte faz a sombra que engole o fundo da cava; a parede do sul, a
    # 66 m, pega um pouco de luar
    x, z = 4700.5, -6109.6
    c = chao("mineradora", x, z)
    olho = (x, c + 1.45, z)
    chaves = [(90, olho, _olhar(olho, 182, -20)), (100, olho, _olhar(olho, 182, -25)), (112, olho, _olhar(olho, 181, -42)),
              (123, olho, _olhar(olho, 180, -62)), (130, (x, c + 1.44, z + 0.03), _olhar(olho, 180, -67))]
    return dict(loc="mineradora", centro=(4700, 62, -6090), lente=24, fstop=2.8, foco=[(90, 2.3), (100, 2.1), (118, 3.4), (130, 6.0)],
                trilha=chaves, tremor=0.03, lua=0.30, lua_azimute=0.0, lua_elevacao=12.0, chao_longe=55.0, expo=0.9,
                extras="pedrinha", topo=c)


def p04():
    # o avião caído no ermo (as peças de x 6190 a 6217, z -5792 a -5766; a deriva de pé, até y ~103; o chão em 94): o travelling
    # lateral lento, a câmera baixa a ~25 m, do oeste para o norte (3 m em 1,7 s), olhando para o leste: a cauda partida e a asa no chão
    # contra a faixa do horizonte; a lua baixa atrás do avião (leste-nordeste). Só o queimado: nada de fogo
    x0, z0 = 6182.0, -5785.0
    c = chao("aviao", x0, z0)
    olho0, olho1 = (x0, c + 0.9, z0), (x0 + 0.4, c + 0.95, z0 + 3.0)
    alvo0, alvo1 = (6198.0, c + 5.0, -5777.2), (6198.2, c + 5.0, -5775.2)
    return dict(loc="aviao", centro=(6200, 94, -5778), lente=28, fstop=2.8, foco=17.0,
                trilha=[(131, olho0, alvo0), (171, olho1, alvo1)], tremor=0.02,
                lua=0.10, lua_azimute=70.0, lua_elevacao=14.0, chao_longe=92.0, expo=2.6, extras=None)


PLANOS = {1: p01, 2: p02, 3: p03, 4: p04}
NOMES = {1: "linha", 2: "aterro", 3: "mineradora", 4: "aviao"}


def blend_do(n):
    return os.path.join(PASTA, "blend", f"intro_p{n:02d}_{NOMES[n]}.blend")


# ======================================================================================== o que se mexe (cinema, arte nossa)
def _curva_obj(col, nome, pontos, raio, mat):
    bpy = T._bpy()
    cu = bpy.data.curves.new(nome, "CURVE")
    cu.dimensions = "3D"
    cu.bevel_depth = raio
    cu.bevel_resolution = 2
    cu.use_fill_caps = True
    sp = cu.splines.new("POLY")
    sp.points.add(len(pontos) - 1)
    for p, c in zip(sp.points, pontos):
        p.co = (c[0], c[1], c[2], 1.0)
    cu.materials.append(mat)
    ob = bpy.data.objects.new(nome, cu)
    col.objects.link(ob)
    return ob, sp


def _vao(a, b, flecha, n=48):
    """Os pontos do cabo entre a e b (Blender), com a flecha (a barriga) no meio: a parábola."""
    out = []
    for k in range(n):
        u = k / (n - 1)
        out.append((a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u, a[2] + (b[2] - a[2]) * u - 4 * flecha * u * (1 - u)))
    return out


def cabos(col, centro, f0, f1):
    """Os cabos da linha (os 'fios' do jogo não vêm no importador): os vãos da 7ª para a 6ª torre e para a 8ª (fora da área), o cabo
    de guarda das pontas e o CABO SOLTO: o vão oeste da 7ª para a 6ª arrebentou; o pedaço pendurado no isolador oeste da 7ª (13 m)
    balança devagar no vento."""
    b = lambda p: T.para_blender(p, centro)  # noqa: E731
    m = T.mat_simples("DD_cabo", (0.03, 0.03, 0.03), 0.42, 0.7)
    t7, t6, t8 = (-1354.5, -3775.5), (-1436.5, -3988.5), (-1274.5, -3574.5)
    y7, y6, y8 = 101.0, 96.0, 104.0                                   # as pontas
    vaos = []
    for lado in (-7.0, 7.0):
        a = (t7[0] + lado, y7 - 12.0, t7[1])
        if lado > 0:
            vaos.append((a, (t6[0] + lado, y6 - 12.0, t6[1]), 6.0))   # o vão leste, inteiro
        else:
            vaos.append(((t6[0] + lado, y6 - 12.0, t6[1]), (t6[0] + lado + 1.2, y6 - 19.0, t6[1] + 3.0), 0.6))   # o pedaço da 6ª
        vaos.append((a, (t8[0] + lado, y8 - 12.0, t8[1]), 5.5))      # para a 8ª (fora da área)
    vaos.append(((t7[0], y7 + 1.0, t7[1]), (t6[0], y6 + 1.0, t6[1]), 4.0))   # o cabo de guarda
    vaos.append(((t7[0], y7 + 1.0, t7[1]), (t8[0], y8 + 1.0, t8[1]), 4.0))
    for k, (a, c, flecha) in enumerate(vaos):
        _curva_obj(col, f"DD_cabo_{k}", _vao(b(a), b(c), flecha), 0.025, m)
    # o cabo solto: sai do isolador leste da 7ª ainda na direção da 6ª (a curva do vão), cai e balança (o pêndulo de ~3,4 s, a ponta
    # anda ~1,1 m; a onda desce pelo cabo com atraso)
    topo = b((t7[0] - 7.0, y7 - 12.0, t7[1]))                       # (o braço oeste: o leste fica na beira do quadro)
    rumo = (b((t6[0] - 7.0, 0, t6[1]))[0] - topo[0], b((t6[0] - 7.0, 0, t6[1]))[1] - topo[1])
    nr = math.hypot(*rumo)
    rumo = (rumo[0] / nr, rumo[1] / nr)
    lado = (-rumo[1], rumo[0])
    n, comp = 30, 13.0
    ob, sp = _curva_obj(col, "DD_cabo_solto", [topo] * n, 0.025, m)
    for f in range(f0 - 2, f1 + 3):
        t = f / T.FPS
        for k, p in enumerate(sp.points):
            s = comp * k / (n - 1)
            sai = 2.2 * (1 - math.exp(-s / 1.6))                     # o pedaço que ainda segue o vão
            bal = (s / comp) ** 1.3 * 1.1 * math.sin(2 * math.pi * t / 3.4 - 0.22 * s + 0.7)
            gira = (s / comp) ** 1.5 * 0.35 * math.sin(2 * math.pi * t / 2.3 - 0.3 * s + 2.0)
            x = topo[0] + rumo[0] * sai + lado[0] * bal + rumo[0] * gira
            y = topo[1] + rumo[1] * sai + lado[1] * bal + rumo[1] * gira
            zz = topo[2] - 0.4 * sai - max(0.0, s - 0.5 * sai) + 0.02 * (s / comp) * bal * bal
            p.co = (x, y, zz, 1.0)
            p.keyframe_insert("co", frame=f)
    T.interpolar(ob.data, "LINEAR")
    return ob


def saco(col, centro, caminho):
    """O saco plástico (arte nossa): a folha amassada de 42 x 34 cm, a onda que ondula o plástico (o modificador Wave), o material
    meio translúcido (o luar de trás o acende de leve); o voo pelas chaves [(quadro, ponto do jogo)], girando e caindo de lado."""
    bpy = T._bpy()
    import bmesh
    import random
    rng = random.Random(5)
    bm = bmesh.new()
    nx, ny, L, W = 15, 12, 0.42, 0.34
    vs = []
    for j in range(ny):
        for i in range(nx):
            u, v = i / (nx - 1), j / (ny - 1)
            zz = 0.05 * math.sin(7.3 * u + 1.1) * math.cos(5.1 * v) + 0.03 * math.sin(13 * u * v) + rng.uniform(-0.01, 0.01)
            vs.append(bm.verts.new(((u - 0.5) * L * (1 - 0.18 * v), (v - 0.5) * W, zz)))
    for j in range(ny - 1):
        for i in range(nx - 1):
            bm.faces.new((vs[j * nx + i], vs[j * nx + i + 1], vs[(j + 1) * nx + i + 1], vs[(j + 1) * nx + i]))
    me = bpy.data.meshes.new("DD_saco")
    bm.to_mesh(me)
    bm.free()
    for p in me.polygons:
        p.use_smooth = True
    m, nt = T.mat_novo("DD_saco_plastico")
    out = T.no(nt, "ShaderNodeOutputMaterial", 600, 0)
    mix = T.no(nt, "ShaderNodeMixShader", 400, 0)
    mix.inputs["Fac"].default_value = 0.45
    bs = T.no(nt, "ShaderNodeBsdfPrincipled", 100, 150)
    bs.inputs["Base Color"].default_value = (0.62, 0.62, 0.60, 1)
    bs.inputs["Roughness"].default_value = 0.38
    tr = T.no(nt, "ShaderNodeBsdfTranslucent", 100, -200)
    tr.inputs["Color"].default_value = (0.7, 0.7, 0.66, 1)
    nt.links.new(bs.outputs[0], mix.inputs[1])
    nt.links.new(tr.outputs[0], mix.inputs[2])
    nt.links.new(mix.outputs[0], out.inputs["Surface"])
    me.materials.append(m)
    ob = bpy.data.objects.new("DD_saco", me)
    col.objects.link(ob)
    onda = ob.modifiers.new("Onda", "WAVE")
    onda.height, onda.width, onda.narrowness, onda.speed = 0.045, 0.16, 1.1, 0.07
    onda.use_cyclic = True
    ob.rotation_mode = "XYZ"
    f0, f1 = caminho[0][0], caminho[-1][0]
    # ⛑ (o lote 5b, a resolução cheia) o saco subia e descia 3 m/s e girava ~260 graus/s: com o borrão de movimento (o obturador
    # 0,5) ele virava um FIAPO DE FUMAÇA vertical. Agora o sobe e desce é de 0,9 m/s e o giro ~3 vezes mais lento: lê como a folha
    # amassada que o vento leva
    for f in range(f0, f1 + 1):
        p = [T.curva([(k[0], k[1][i]) for k in caminho], f) for i in range(3)]
        p[1] += 0.12 * math.sin(f * 0.3)                               # o sobe e desce da rajada
        ob.location = T.para_blender(p, centro)
        ob.rotation_euler = (0.5 * math.sin(f * 0.12) + 0.008 * f, 0.35 * math.sin(f * 0.1 + 1.0), 0.045 * f)
        ob.keyframe_insert("location", frame=f)
        ob.keyframe_insert("rotation_euler", frame=f)
    return ob


def pedrinha(col, centro, borda, f_solta, f_fim):
    """A pedrinha (granito, ~7 cm) e 4 grãos: parada na borda, rola no 'f_solta', cai 4 m, bate no degrau (y 60) e pula para o fundo
    da cava (a queda livre de verdade: 9,8 m/s²; ela sai do quadro no preto)."""
    bpy = T._bpy()
    import bmesh
    import random
    rng = random.Random(11)
    mat = T.mat_simples("DD_granito", (0.30, 0.29, 0.28), 0.85, relevo=0.6, escala_relevo=180.0)
    obs = []
    for k, (raio, atraso, desvio) in enumerate(((0.055, 0, 0.0), (0.016, 2, 0.07), (0.012, 4, -0.06), (0.017, 1, 0.11),
                                                (0.01, 5, -0.09))):
        bm = bmesh.new()
        bmesh.ops.create_icosphere(bm, subdivisions=2, radius=raio)
        for v in bm.verts:
            v.co *= rng.uniform(0.78, 1.18)
            v.co.z *= 0.72
        me = bpy.data.meshes.new(f"DD_pedrinha_{k}")
        bm.to_mesh(me)
        bm.free()
        me.materials.append(mat)
        ob = bpy.data.objects.new(f"DD_pedrinha_{k}", me)
        col.objects.link(ob)
        ob.rotation_mode = "XYZ"
        x0, y0, z0 = borda[0] + desvio, borda[1] + raio * 0.7, borda[2] - 0.05 - 0.04 * k
        g = 9.8 / T.FPS ** 2
        fs = f_solta + atraso
        x, y, z, vz, vy = x0, y0, z0, 0.0, 0.0
        no_ar, quicou = False, False
        for f in range(f_solta - 8, f_fim + 3):
            if f >= fs:
                if not no_ar:
                    z += 0.03                                         # rola para a frente (o sul é +z no jogo)
                    if z >= borda[2] + 0.12:
                        no_ar, vz = True, 0.021
                else:
                    vy -= g
                    y += vy
                    z += vz
                    if not quicou and y <= 60.0 + raio and z < borda[2] + 1.0:
                        y, vy, vz, quicou = 60.0 + raio, abs(vy) * 0.32, 0.05, True
            ob.location = T.para_blender((x, y, z), centro)
            ob.rotation_euler = (0.31 * max(0, f - fs), 0.17 * max(0, f - fs), 0.0)
            ob.keyframe_insert("location", frame=f)
            ob.keyframe_insert("rotation_euler", frame=f)
        obs.append(ob)
    return obs


# ======================================================================================== a montagem
def montar_no_blender(n):
    bpy = T._bpy()
    import blender_mundo as BM
    P = PLANOS[n]()
    sc = bpy.context.scene
    sc.name = f"DD_intro_p{n:02d}"
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    sc.render.fps = T.FPS
    c = P["centro"]
    faces = 0
    for loc in [P["loc"]] + P.get("extra", []):
        faces += BM.carregar(npz(loc), colecao=loc, centro=c)["faces"]
    col = bpy.data.collections.new(f"DD_intro_p{n:02d}")
    sc.collection.children.link(col)
    f0, f1 = T.quadros(n)
    T.noite(sc, col, lua=P["lua"], lua_azimute=P["lua_azimute"], lua_elevacao=P["lua_elevacao"], f_ini=f0 - 2, f_fim=f1 + 2)
    T.chao_longe(col, P["chao_longe"] - c[1])
    cam = T.camera(col, f"DD_cam_p{n:02d}", P["lente"], perto=0.05, longe=3500.0)
    T.trilha(cam, P["trilha"], c, tremor=P.get("tremor", 0.0), semente=n)
    T.marcar(sc, f"p{n:02d}_{NOMES[n]}", f0, cam)
    fo = P["foco"]
    T.foco(cam, P["fstop"], fo if isinstance(fo, list) else [(f0, fo)])
    if P["extras"] == "cabos":
        cabos(col, c, f0, f1)
    elif P["extras"] == "saco":
        saco(col, c, [(f0, (-2484.6, 80.15, -8980.3)), (70, (-2487.4, 80.75, -8980.0)), (f1, (-2490.3, 81.3, -8979.6))])
    elif P["extras"] == "pedrinha":
        pedrinha(col, c, (4700.62, P["topo"], -6108.12), 98, f1)
    T.exposicao(sc, [(f0, P["expo"])])
    sc.camera = cam
    T.preparar_cena(sc, [n], f"intro_p{n:02d}_{NOMES[n]}")
    os.makedirs(os.path.dirname(blend_do(n)), exist_ok=True)
    bpy.ops.wm.save_as_mainfile(filepath=blend_do(n), compress=True)
    print("MONTADA", n, blend_do(n), "faces do mundo", faces, "quadros", sc.frame_start, sc.frame_end, flush=True)


def conferir(planos):
    itens = []
    for n in planos:
        a, b = T.quadros(n)
        lista = [a + 1, (a + b) // 2, b - 1]
        pasta = os.path.join(PASTA, "conferencia", "lote3a")
        for l in T.renderizar(blend_do(n), lista, pasta):
            print(l, flush=True)
        itens += [(n, f, os.path.join(pasta, f"q{f}.png")) for f in lista]
    return itens


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args[0] == "montar":
            montar_no_blender(int(args[1]))
    else:
        pedido = sys.argv[1:]
        planos = [int(x) for x in pedido[1:]] or sorted(PLANOS)
        if pedido[:1] == ["montar"]:
            for n in planos:
                saida = T.rodar_no_blender(os.path.abspath(__file__), "montar", n)
                print("\n".join(l for l in saida.splitlines() if any(k in l for k in ("MONTADA", "rror", "Traceback", "line "))),
                      flush=True)
        elif pedido[:1] == ["conferir"]:
            itens = conferir(planos)
            print("folha:", T.folha_conferencia(itens, os.path.join(PASTA, "conferencia", "lote3a_intro.png"),
                                                "Trailer 3 · lote 3a · a introdução (planos 1 a 4) · em baixa"))
        else:
            print(__doc__)
