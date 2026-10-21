# -*- coding: utf-8 -*-
"""O TRAILER 2, as cenas (21/10/2026; o roteiro: docs/video/trailer-02-decoracoes.md; o molde: lab/video/reel01_corpo.py).

Três passos, cada um pela linha de comando (o Blender sempre em segundo plano, sem a janela):

    python lab/video/trailer02.py importar [LOCACAO ...]     # escreve o locacoes.json, os pedidos do --separar e importa as áreas
    blender -b --factory-startup -P lab/video/trailer02.py -- montar LOCACAO    # monta a cena e salva <trailer-02>\\blend\\LOCACAO.blend
    python lab/video/trailer02.py conferir [LOCACAO ...]     # um quadro de cada plano em baixa (teste_rapido.py) e a folha

O mundo é o video_t2 (a semente 20261003, o código do ae607b95), da rodada de locação lab/video/trailer02_locacoes.txt. As posições são
do JOGO (x, y, z; y = os pés, como o log da rodada escreve "câmera de NOME em (x, y, z), yaw, pitch"). Os quadros são os do vídeo
final (24 por segundo, os tempos do roteiro). Cada LOCAÇÃO é uma área importada e uma cena; os marcadores trocam a câmera no corte.
⚑ No -b não existe bpy.context.window: cada locação roda num Blender só dela, na cena padrão (renomeada).
"""
import json
import math
import os
import subprocess
import sys

AQUI = os.path.dirname(os.path.abspath(__file__))
VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "trailer-02")
MUNDO = "video_t2"
PYTHON = r"C:\Users\pedro\AppData\Local\Programs\Python\Python314\python.exe"
BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
FPS = 24


def q(t):
    """O quadro do segundo t do vídeo final."""
    return int(round(t * FPS))


# os planos do roteiro: o número, o começo e o fim em segundos (o quadro final é o do começo do seguinte menos 1)
TEMPOS = {1: (0.0, 3.0), 2: (3.0, 6.5), 3: (6.5, 10.0), 4: (10.0, 13.0), 5: (13.0, 16.5), 6: (16.5, 20.5), 7: (20.5, 22.5),
          8: (22.5, 24.5), 9: (24.5, 26.5), 10: (26.5, 28.5), 11: (28.5, 30.0), 12: (30.0, 31.5), 13: (31.5, 34.0), 14: (34.0, 37.0),
          15: (37.0, 40.0), 16: (40.0, 46.0)}


def quadros(n):
    a, b = TEMPOS[n]
    return q(a), q(b) - 1


# ------------------------------------------------------------------------------------------- as locações (a rodada de 21/10/2026)
# Os achados da rodada (o log rodada-20261021-154053.log e o palco.json do lab/video/trailer02_palco.py):
# - o palco: a caçamba INTEIRA (-2909, 74, -4730), virada a oeste, na calçada da lavanderia (o lote (-2906, -4742) a (-2892, -4727));
#   a vitrine da lavanderia na parede x -2905 (as vidraças de y 74 a 76; a do golpe: (-2905, 75, -4735), inteira, ponto 4); o seda
#   (-2898, 73, -4720), de pé, as portas fechadas, a ferrugem 1, na rua do sul;
# - a farmácia (-2599, -4519) a (-2585, -4503); a escola (-2666, -4564) a (-2630, -4531); o cabeleireiro (-2646, -4519) a (-2630, -4506);
#   o banco (a câmera do /dd comercio ir banco 0 dentro: (-2564, 75, -4604));
# - o shopping com os manequins e a escada rolante (-4603, -4927) a (-4583, -4907), noutra cidade, a 1,9 km;
# - o mercado saqueado (-2762, -4708) a (-2729, -4675); a igreja (-2762, -4663) a (-2729, -4627); o hidrante (-2692, 67, -4618); o orelhão
#   (-2755, 65, -4618); o painel (-2712, 56, -4572) e o mapa do metrô (-2728, 57, -4573) na estação embaixo da praça;
# - a última rodada: o bar (-2376, -8517) a (-2360, -8502), a 4 km, com 10 mesas de bar, as cadeiras tombadas e as duas TVs no suporte.
FOTOS = {   # a câmera de cada foto da rodada: (x, y, z) dos pés, yaw, pitch
    "farmacia": ((-2598, 75, -4517), -42, 12), "escola": ((-2644, 68, -4560), 86, 12), "banco": ((-2564, 75, -4604), -90, 3),
    "shopping": ((-4585, 66, -4909), 136, 12), "loja_de_roupa": ((-2690, 65, -4611), 71, 12), "lavanderia": ((-2904, 74, -4740), -38, 12),
    "cabeleireiro": ((-2636, 72, -4517), 46, 12), "igreja": ((-2749, 66, -4642), -124, 12), "mercado_saqueado": ((-2738, 68, -4706), 33, 12),
    "ultima_rodada": ((-2374, 77, -8506), -29, 12), "ultima_rodada_mesa": ((-2373, 77, -8503), -180, 32),
    "hidrante": ((-2695, 68, -4621), -45, 33), "orelhao": ((-2752, 66, -4616), 135, 33), "painel": ((-2717, 56, -4572), -90, 18),
    "mapa_do_metro": ((-2724, 57, -4573), 90, 22), "cacamba_palco": ((-2909, 74, -4730), 0, 0),
}

CARRO = [-2898, 73, -4720]
CACAMBA = [-2909, 74, -4730]
VIDRACA = [-2905, 75, -4735]

# os pedidos do --separar de cada locação (lab/video/mundo.py): os props que se mexem só no vídeo
SEPARAR = {
    "palco": [
        {"rotulo": "porta", "carro": CARRO, "parte": "porta_esquerda", "fechar": True},
        {"rotulo": "porta_malas", "carro": CARRO, "parte": "porta_malas", "fechar": True},
        {"rotulo": "aros", "carro": CARRO, "parte": "aros"},          # o seda está só com os aros: dão o lugar das rodas
        {"rotulo": "tampa", "bloco": CACAMBA, "textura": "tampa", "pivo_modelo": [8, 18, 14.5], "eixo_modelo": "x", "angulo": 78},
        {"rotulo": "vidro_0", "bloco": VIDRACA},
        {"rotulo": "vidro_1", "modelo": "devilsden_ruinas:block/vidraca_trincado_4", "no_bloco": VIDRACA, "y": 90},
        {"rotulo": "vidro_2", "modelo": "devilsden_ruinas:block/vidraca_furado_4", "no_bloco": VIDRACA, "y": 90},
        {"rotulo": "vidro_3", "modelo": "devilsden_ruinas:block/vidraca_metade_4", "no_bloco": VIDRACA, "y": 90},
        {"rotulo": "vidro_4", "modelo": "devilsden_ruinas:block/vidraca_estilhacado_1", "no_bloco": VIDRACA, "y": 90},
        {"rotulo": "garrafa", "modelo": "devilsden_decoracao:block/garrafas_de_vidro", "elementos": [0, 1], "sem_giro": True,
         "em": [-2900, 74, -4716], "eixo": [0, 0, 1]},
    ] + [{"rotulo": f"jornal_{k}", "modelo": "devilsden_decoracao:block/jornal_no_chao", "elementos": [k % 2],
          "em": [-2912 + k, 74, -4722]} for k in range(1, 7)]
      + [{"rotulo": f"sacola_{k}", "modelo": "devilsden_decoracao:block/sacola_rasgada", "elementos": [0, 1],
          "em": [-2912 + k, 74, -4724]} for k in range(1, 3)],
    "bar": [
        {"rotulo": "garrafa_bar", "modelo": "devilsden_decoracao:block/garrafas_de_vidro", "elementos": [0, 1], "sem_giro": True,
         "em": [-2373, 78, -8505], "eixo": [0, 0, 1]},
    ],
}

# as áreas a importar (x0, z0, x1, z1; o y0 quando o metrô precisa) e o centro de cada cena
AREAS = {
    "palco": dict(area=(-2965, -4790, -2845, -4680), centro=(-2905, 74, -4730)),
    "comercio": dict(area=(-2680, -4625, -2550, -4490), centro=(-2615, 72, -4555)),
    "centro": dict(area=(-2775, -4720, -2665, -4560), centro=(-2720, 64, -4640), y0=46),
    "shopping": dict(area=(-4625, -4950, -4560, -4885), centro=(-4593, 66, -4917)),
    "bar": dict(area=(-2395, -8535, -2340, -8485), centro=(-2368, 77, -8510)),
}

# os planos de cada locação (o número do roteiro, como a câmera anda, e o que se anima); as contas que dependem da malha (o chão, os
# pivôs dos props) são feitas dentro do Blender, na montagem
PLANOS = {
    "palco": [1, 2, 3, 4, 5, 6, 11],
    "comercio": [7, 8, 9, 12],
    "centro": [13, 14, 15],
    "shopping": [10],
    "bar": [16],
}


def locacoes_json():
    """O locacoes.json da etapa 1: por plano, o mundo, a locação, a área, o centro, os quadros e a câmera de referência da foto."""
    ref = {1: "cacamba_palco", 2: "cacamba_palco", 3: "cacamba_palco", 4: "cacamba_palco", 5: "cacamba_palco", 6: "cacamba_palco",
           7: "farmacia", 8: "escola", 9: "banco", 10: "shopping", 11: "lavanderia", 12: "cabeleireiro", 13: "mercado_saqueado",
           14: "igreja", 15: "hidrante", 16: "ultima_rodada_mesa"}
    saida = {"mundo": MUNDO, "semente": 20261003, "codigo": "ae607b95", "rodada": "lab/video/trailer02_locacoes.txt",
             "fotos": os.path.join(PASTA, "fotos"), "planos": {}}
    for loc, ns in PLANOS.items():
        for n in ns:
            (x, y, z), yaw, pitch = FOTOS[ref[n]]
            a = AREAS[loc]
            saida["planos"][str(n)] = {"locacao": loc, "quadros": list(quadros(n)), "segundos": list(TEMPOS[n]),
                                       "area": list(a["area"]), "y0": a.get("y0"), "centro": list(a["centro"]),
                                       "foto": f"t2_{ref[n]}.png" if ref[n] != "cacamba_palco" else "t2_vitrine_loja_0.png",
                                       "camera_da_foto": {"pos": [x, y, z], "yaw": yaw, "pitch": pitch}}
    saida["planos"]["15"]["insertos"] = {k: {"pos": list(FOTOS[k][0]), "yaw": FOTOS[k][1], "pitch": FOTOS[k][2]}
                                         for k in ("hidrante", "orelhao", "painel", "mapa_do_metro")}
    saida["palco"] = {"carro": CARRO, "cacamba": CACAMBA, "vidraca_do_golpe": VIDRACA}
    saida["separar"] = SEPARAR
    os.makedirs(PASTA, exist_ok=True)
    with open(os.path.join(PASTA, "locacoes.json"), "w", encoding="utf-8") as f:
        json.dump(saida, f, ensure_ascii=False, indent=1)
    return saida


def importar(locs):
    """O importador em cada área (lab/video/mundo.py), com o --separar dos props; a malha vai para <trailer-02>\\mundo\\LOCACAO."""
    locacoes_json()
    for loc in locs:
        a = AREAS[loc]
        x0, z0, x1, z1 = a["area"]
        saida = os.path.join(PASTA, "mundo", loc)
        os.makedirs(saida, exist_ok=True)
        cmd = [PYTHON, os.path.join(AQUI, "mundo.py"), MUNDO, str(x0), str(z0), str(x1), str(z1), "--nome", loc, "--saida", saida]
        if a.get("y0") is not None:
            cmd += ["--y0", str(a["y0"])]
        if loc in SEPARAR:
            pedido = os.path.join(saida, "separar.json")
            with open(pedido, "w", encoding="utf-8") as f:
                json.dump(SEPARAR[loc], f, ensure_ascii=False, indent=1)
            cmd += ["--separar", pedido]
        print(">>", loc, flush=True)
        subprocess.run(cmd, check=True)


# ======================================================================================== a conferência (fora do Blender)
# o quadro de conferência de cada plano (o momento que mais diz: a garrafa chegando, a porta aberta, a tampa no alto, a trinca...)
CONFERIR = {1: 50, 2: 125, 3: 222, 4: 300, 5: 352, 6: 452, 7: 520, 8: 566, 9: 620, 10: 670, 11: 704, 12: 744, 13: 790, 14: 860,
            "15a": 897, "15b": 915, "15c": 933, "15d": 951, 16: 1080}


def conferir(locs, por_cento=25, amostras=8):
    """Um quadro de cada plano em baixa (o teste_rapido.py, um Blender por locação, todos os quadros dela de uma vez) e a folha
    conferencia.png com todos, na ordem do roteiro."""
    from PIL import Image, ImageDraw
    pasta = os.path.join(PASTA, "conferencia")
    os.makedirs(pasta, exist_ok=True)
    for loc in locs:
        blend = os.path.join(PASTA, "blend", loc + ".blend")
        if not os.path.exists(blend):
            print("falta o", blend)
            continue
        qs = [CONFERIR[k] for k in CONFERIR if str(k).rstrip("abcd").isdigit() and int(str(k).rstrip("abcd")) in PLANOS[loc]]
        cmd = [BLENDER, "-b", blend, "--python", os.path.join(AQUI, "teste_rapido.py"), "--",
               ",".join(str(x) for x in qs), os.path.join(pasta, "q{q}.png"), str(por_cento), str(amostras)]
        print(">>", loc, qs, flush=True)
        r = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
        print("\n".join(l for l in r.stdout.splitlines() if "TESTE" in l or "Error" in l or "Traceback" in l))
    # a folha: os quadros na ordem do roteiro, com o número do plano
    itens = [(k, os.path.join(pasta, f"q{v}.png")) for k, v in CONFERIR.items()]
    itens = [(k, p) for k, p in itens if os.path.exists(p)]
    if not itens:
        return
    w, h = 216, 384
    cols = 7
    linhas = (len(itens) + cols - 1) // cols
    folha = Image.new("RGB", (cols * w, linhas * (h + 18)), (16, 16, 16))
    d = ImageDraw.Draw(folha)
    for i, (k, p) in enumerate(itens):
        x, y = (i % cols) * w, (i // cols) * (h + 18)
        folha.paste(Image.open(p).convert("RGB").resize((w, h)), (x, y + 18))
        d.text((x + 4, y + 3), f"plano {k} (quadro {CONFERIR[k]})", fill=(255, 220, 0))
    folha.save(os.path.join(PASTA, "conferencia.png"))
    print("folha:", os.path.join(PASTA, "conferencia.png"), len(itens), "quadros")


# ======================================================================================== dentro do Blender
# a luz do Trailer 2: o fim da manhã, depois da neblina; o sol alto e quente, de lado; a poeira clara no ar
LUZ_MANHA = dict(horizonte=(0.88, 0.70, 0.50), meio=(0.70, 0.60, 0.48), zenite=(0.44, 0.43, 0.42), forca=1.25, elevacao=52.0,
                 azimute=120.0, forca_sol=4.6, cor_sol=(1.0, 0.86, 0.68), halo=(1.0, 0.88, 0.70), forca_halo=1.3)
# o que muda em cada locação: o lado do sol (para entrar pelas janelas e pegar a poeira contra a luz), a exposição e a poeira de fora
CENAS = {
    "palco": dict(azimute=235.0, elevacao=48.0, exposicao=-0.2, poeira=dict(tamanho=(130, 120, 70), densidade=0.012, queda=14.0)),
    "comercio": dict(azimute=140.0, elevacao=46.0, exposicao=0.6, poeira=dict(tamanho=(140, 145, 60), densidade=0.018, queda=12.0)),
    "centro": dict(azimute=150.0, elevacao=50.0, exposicao=0.5, poeira=dict(tamanho=(120, 170, 60), densidade=0.016, queda=12.0)),
    "shopping": dict(azimute=200.0, elevacao=50.0, exposicao=0.7, poeira=dict(tamanho=(70, 70, 50), densidade=0.02, queda=10.0)),
    "bar": dict(azimute=300.0, elevacao=24.0, exposicao=0.7, cor_sol=(1.0, 0.70, 0.45), poeira=dict(tamanho=(60, 55, 40),
                densidade=0.03, queda=8.0)),
}


class Ctx:
    """O que os planos de uma locação dividem: a cena, a malha, o centro, os objetos separados e os pivôs."""

    def __init__(self, sc, col, centro, sep, grupos):
        self.sc, self.col, self.centro, self.sep, self.grupos = sc, col, centro, sep, grupos

    def b(self, p):
        """Um ponto do jogo (x, y, z) no Blender."""
        import blender_mundo as BM
        return BM.jogo_para_blender(p[0], p[1], p[2], self.centro)

    def j(self, v):
        """Um ponto do Blender de volta ao jogo."""
        return (v[0] + self.centro[0], v[2] + self.centro[1], -v[1] + self.centro[2])

    def raio(self, origem, direcao, alcance=500.0):
        """O primeiro ponto da malha do MUNDO no raio (no jogo), ou None. ⛑ 21/10/2026: o ray_cast de cada objeto (o do
        blender_cena.chao) furava a face de cima do asfalto na rua inclinada do palco e achava o chão 0,5 abaixo (a garrafa
        sumia embaixo do asfalto); o da cena, com o depsgraph, acha certo, mas bate também na caixa de poeira e nos props: esses
        são pulados (o raio continua do outro lado)."""
        import bpy
        from mathutils import Vector
        dg = bpy.context.evaluated_depsgraph_get()
        o = Vector(self.b(origem))
        d = Vector((direcao[0], -direcao[2], direcao[1])).normalized()
        andou = 0.0
        for _ in range(24):
            ok, onde, _n, _i, ob, _m = self.sc.ray_cast(dg, o, d, distance=alcance - andou)
            if not ok:
                return None
            if ob is not None and ob.name in self.col.objects and "dd_rotulo" not in ob:
                return self.j(onde)
            andou += (onde - o).length + 0.002
            o = onde + d * 0.002
        return None

    def chao(self, x, z, acima=None, raio=0.0):
        """O chão em (x, z); com 'raio', o mais alto dos cinco pontos da pegada (o meio e as quatro pontas): a rua do palco é
        feita de degraus de meio bloco, e o ponto em cima da junta caía no degrau de baixo (⛑ 21/10/2026, a garrafa enterrada)."""
        alto = 400.0 if acima is None else acima
        pts = [(x, z)] + ([(x + dx, z + dz) for dx in (-raio, raio) for dz in (-raio, raio)] if raio else [])
        ys = [p[1] for p in (self.raio((a, alto, b), (0, -1, 0)) for a, b in pts) if p]
        return max(ys) if ys else None


def _np():
    import numpy as np
    return np


def _suave(u):
    return u * u * (3 - 2 * u)


def _camera(ctx, nome, lente=None, angulo=74.0):
    """A câmera de um plano: a lente em mm (o sensor de 36 mm no lado comprido do quadro em pé) ou o ângulo vertical."""
    import bpy
    cd = bpy.data.cameras.new(nome)
    cd.sensor_fit = "VERTICAL"
    if lente:
        cd.lens_unit = "MILLIMETERS"
        cd.sensor_height = 36.0
        cd.lens = lente
    else:
        cd.angle_y = math.radians(angulo)
    cd.clip_start = 0.02
    cd.clip_end = 2000
    cam = bpy.data.objects.new(nome, cd)
    ctx.sc.collection.objects.link(cam)
    return cam


def _olhar(cam_b, alvo_b):
    from mathutils import Vector
    d = Vector(alvo_b) - Vector(cam_b)
    return d.to_track_quat("-Z", "Y").to_euler()


def trilha(ctx, cam, f0, f1, pos, alvo, tremor=0.12, semente=1, foco=None, suave=True):
    """A câmera de cinema: pos e alvo são listas [(t, (x, y, z) do OLHO no jogo)] com t de 0 a 1 (alvo: o ponto que a câmera
    encara); entre as chaves, a curva suave; o tremor leve da mão (graus). foco: [(t, distância em m)] para puxar o foco."""
    import blender_camera as BCam
    np = _np()
    n = f1 - f0 + 1
    fps = ctx.sc.render.fps

    def interp(chaves, u):
        ts = [c[0] for c in chaves]
        k = max(0, min(int(np.searchsorted(ts, u, side="right")) - 1, len(chaves) - 1))
        k2 = min(k + 1, len(chaves) - 1)
        a = 0.0 if k2 == k else (u - ts[k]) / max(1e-9, ts[k2] - ts[k])
        a = _suave(a) if suave else a
        p, q2 = np.array(chaves[k][1], float), np.array(chaves[k2][1], float)
        return p + (q2 - p) * a

    tr = math.radians(tremor)
    rx, ry = BCam._ruido(n, fps, 0.5, semente) * tr, BCam._ruido(n, fps, 0.45, semente + 3) * tr
    cam.animation_data_clear()
    for i in range(n):
        u = i / max(1, n - 1)
        p = interp(pos, u)
        a = interp(alvo, u)
        pb, ab = ctx.b(p), ctx.b(a)
        cam.location = pb
        e = _olhar(pb, ab)
        cam.rotation_euler = (e.x + rx[i], e.y, e.z + ry[i])
        cam.keyframe_insert("location", frame=f0 + i)
        cam.keyframe_insert("rotation_euler", frame=f0 + i)
        if foco is not None:
            cam.data.dof.focus_distance = float(interp([(t, (d, 0, 0)) for t, d in foco], u)[0])
            cam.data.dof.keyframe_insert("focus_distance", frame=f0 + i)
    return {"quadros": n}


def _fixa(ctx, cam, olho, alvo, fa, fb, tremor=0.2, semente=3, tranco=None):
    """A câmera parada na mão, de fa a fb, SEM apagar as chaves de antes (o caminhar e o parada do blender_camera limpam tudo):
    olho (o OLHO, no jogo), alvo(fr) -> o ponto encarado; tranco(fr) -> graus a mais no pitch (o susto do golpe, a batida)."""
    import blender_camera as BCam
    n = fb - fa + 1
    tr = math.radians(tremor)
    rx, rz = BCam._ruido(n, FPS, 0.5, semente) * tr, BCam._ruido(n, FPS, 0.45, semente + 5) * tr
    for i in range(n):
        fr = fa + i
        sobe = 0.01 * math.sin(2 * math.pi * 0.25 * fr / FPS)
        cam.location = ctx.b((olho[0], olho[1] + sobe, olho[2]))
        e = _olhar(cam.location, ctx.b(alvo(fr)))
        extra = math.radians(tranco(fr)) if tranco else 0.0
        cam.rotation_euler = (e.x + rx[i] + extra, e.y, e.z + rz[i])
        cam.keyframe_insert("location", frame=fr)
        cam.keyframe_insert("rotation_euler", frame=fr)


def _desfoque(cam, fstop, objeto=None, distancia=None):
    cam.data.dof.use_dof = True
    cam.data.dof.aperture_fstop = fstop
    if objeto is not None:
        cam.data.dof.focus_object = objeto
    if distancia is not None:
        cam.data.dof.focus_distance = distancia


def _marcar(ctx, nome, f0, cam):
    m = ctx.sc.timeline_markers.new(nome, frame=f0)
    m.camera = cam


def _gira(ob, ang, f):
    """O prop separado girado 'ang' radianos no eixo dele (o dd_eixo), no quadro f."""
    ax = ob["dd_eixo"]
    ob.rotation_mode = "AXIS_ANGLE"
    ob.rotation_axis_angle = (ang, ax[0], ax[1], ax[2])
    ob.keyframe_insert("rotation_axis_angle", frame=f)


def _visivel(ob, faixas, f_ini, f_fim):
    """O objeto só aparece nos quadros das faixas [(a, b)]: as chaves só nas viradas (a interpolação do hide é constante)."""
    estado = None
    for f in range(f_ini, f_fim + 1):
        v = any(a <= f <= b for a, b in faixas)
        if v != estado:
            ob.hide_render = not v
            ob.keyframe_insert("hide_render", frame=f)
            estado = v


def _vol(ctx, nome, centro_b, tamanho, densidade, cor=(0.86, 0.74, 0.60)):
    import blender_cena as BC
    return BC.poeira_em_caixa(ctx.sc, centro_b, tamanho=tamanho, densidade=densidade, cor=cor, nome=nome)


# ------------------------------------------------------------------------------------------- o carro do palco (pelos props)
def carro(ctx):
    """O chão do carro: a frente (f), o lado do motorista (n) e as quatro rodas, pelos pivôs da porta e do porta-malas e pela malha
    dos aros (tudo no jogo, no plano do chão)."""
    import bpy
    bpy.context.view_layer.update()
    np = _np()
    pp = np.array(ctx.grupos["porta"]["pivo"])
    pm = np.array(ctx.grupos["porta_malas"]["pivo"])
    ob = ctx.sep["aros"]
    mw = ob.matrix_world
    vs = np.array([ctx.j(mw @ v.co) for v in ob.data.vertices])
    meio = vs.mean(0)
    # o eixo comprido do carro: a direção de maior espalhamento dos aros no chão
    xz = vs[:, [0, 2]] - meio[[0, 2]]
    _w, V = np.linalg.eigh(xz.T @ xz)
    f = np.array([V[0, 1], 0.0, V[1, 1]])
    if np.dot(pp - pm, f) < 0:            # a frente: do porta-malas para a porta
        f = -f
    lado = np.array([-f[2], 0.0, f[0]])
    if np.dot(pp - meio, lado) < 0:       # o lado do motorista: o da porta
        lado = -lado
    rodas = {}
    for nome, sf, sl in (("tras_motorista", -1, 1), ("frente_motorista", 1, 1), ("tras_outro", -1, -1), ("frente_outro", 1, -1)):
        sel = vs[(np.sign((vs - meio) @ f) == sf) & (np.sign((vs - meio) @ lado) == sl)]
        rodas[nome] = sel.mean(0) if len(sel) else meio
    return {"f": f, "lado": lado, "meio": meio, "rodas": rodas, "porta": pp, "malas": pm}


# ------------------------------------------------------------------------------------------- os planos do palco
def plano_1(ctx, C):
    """A garrafa rolando pelo asfalto até a câmera, parando no aro do carro; a câmera rente ao chão, 24 mm, o foco nela."""
    np = _np()
    f0, f1 = quadros(1)
    roda = C["rodas"]["tras_motorista"]
    S = roda + C["lado"] * 0.40 + C["f"] * 0.25
    S[1] = (ctx.chao(S[0], S[2], acima=roda[1] + 1.5, raio=0.22) or roda[1]) + 0.078
    B = S + C["f"] * 3.0 + C["lado"] * 1.6
    B[1] = (ctx.chao(B[0], B[2], acima=S[1] + 1.8, raio=0.22) or S[1]) + 0.078
    g = ctx.sep["garrafa"]
    v = (S - B)
    dist = float(np.linalg.norm(v[[0, 2]]))
    vb = np.array(ctx.b(S)) - np.array(ctx.b(B))
    vb[2] = 0
    vb /= np.linalg.norm(vb)
    eixo_b = np.array([-vb[1], vb[0], 0.0])                 # o comprido da garrafa: deitado, de través para o caminho
    psi = math.atan2(-eixo_b[0], eixo_b[1])
    sinal = 1.0 if np.dot(np.cross([0, 0, 1], vb), eixo_b) > 0 else -1.0
    r = 0.078
    g.rotation_mode = "XYZ"
    chegada = f0 + 52
    caminho = []
    for fr in range(f0, f1 + 1):
        u = min(1.0, max(0.0, (fr - (f0 + 4)) / (chegada - (f0 + 4))))
        s = 1 - (1 - u) ** 2.2                                  # chega freando
        recuo = 0.0
        if fr > chegada:                                        # o toque no aro: volta 3 cm e assenta
            k = min(1.0, (fr - chegada) / 6.0)
            recuo = 0.03 * math.sin(math.pi * k)
        p = B + v * s - (v / max(dist, 1e-6)) * recuo
        p[1] = (ctx.chao(p[0], p[2], acima=S[1] + 1.8, raio=0.22) or p[1]) + r
        caminho.append((fr, p, s, recuo))
    ys = np.array([c[1][1] for c in caminho])
    ys = np.maximum(ys, np.convolve(np.pad(ys, 2, mode="edge"), np.ones(5) / 5, mode="valid"))   # o degrau vira um quique curto
    for (fr, p, s, recuo), y in zip(caminho, ys):
        p[1] = y
        g.location = ctx.b(p)
        g.rotation_euler = (0.0, sinal * (dist * s - recuo) / r, psi)
        g.keyframe_insert("location", frame=fr)
        g.keyframe_insert("rotation_euler", frame=fr)
    cam = _camera(ctx, "cam_p01", lente=24)
    olho = S - C["f"] * 1.6 + C["lado"] * 0.35
    olho[1] = (ctx.chao(olho[0], olho[2], acima=S[1] + 1.5) or S[1]) + 0.13
    alvo = S + (B - S) * 0.45
    alvo[1] = S[1] + 0.05
    alvo2 = S + (B - S) * 0.15
    alvo2[1] = S[1] + 0.03
    trilha(ctx, cam, f0, f1, [(0, olho), (1, olho + (S - olho) * 0.1)], [(0, alvo), (1, alvo2)], tremor=0.08, semente=11)
    _desfoque(cam, 1.6, objeto=g)
    _marcar(ctx, "p01_garrafa", f0, cam)
    return {"S": S, "B": B, "olho": olho, "cam": cam}


def plano_2(ctx, C, p1):
    """A grua: do chão até a altura do olho, revelando a rua; a rajada levanta os jornais e as sacolas que cruzam o quadro."""
    np = _np()
    f0, f1 = quadros(2)
    o0 = p1["olho"]
    rua = p1["B"] - p1["S"]
    rua[1] = 0
    rua /= np.linalg.norm(rua)
    lado = np.array([-rua[2], 0.0, rua[0]])
    o1 = o0 - rua * 1.4 + np.array([0, 2.3, 0])
    a0 = p1["S"] + rua * 1.5
    a1 = p1["S"] + rua * 16.0
    a1[1] = o1[1] - 0.8
    cam = _camera(ctx, "cam_p02", lente=24)
    trilha(ctx, cam, f0, f1, [(0, o0), (1, o1)], [(0, a0), (1, a1)], tremor=0.1, semente=12)
    _marcar(ctx, "p02_grua", f0, cam)
    # a rajada: cada papel sai do chão à frente da câmera e atravessa o quadro de um lado para o outro, subindo e girando
    rng = np.random.default_rng(21)
    papeis = [k for k in ("jornal_1", "jornal_2", "jornal_3", "jornal_4", "sacola_1", "sacola_2") if k in ctx.sep]
    for i, k in enumerate(papeis):
        ob = ctx.sep[k]
        ob.rotation_mode = "XYZ"
        ini = f0 + 10 + i * 6 + int(rng.integers(0, 5))
        dur = int(rng.integers(34, 50))
        frente = rng.uniform(3.0, 9.0)
        p0 = p1["S"] + rua * frente - lado * rng.uniform(3.0, 5.0)
        p0[1] = (ctx.chao(p0[0], p0[2], acima=p0[1] + 2.0) or p0[1]) + 0.02
        vel = lado * rng.uniform(5.5, 8.0) / FPS + rua * rng.uniform(-0.6, 0.6) / FPS
        sobe = rng.uniform(1.0, 2.6)
        giro = rng.uniform(-0.5, 0.5, size=3)
        for fr in range(f0, f1 + 1, 2):
            t = max(0, fr - ini)
            u = min(1.0, t / dur)
            p = p0 + vel * t + np.array([0, sobe * math.sin(min(1.0, u * 1.3) * math.pi / 2) + 0.15 * math.sin(t * 0.5), 0])
            ob.location = ctx.b(p)
            ob.rotation_euler = tuple(giro * t + np.array([0.3 * math.sin(t * 0.37), 0, 0]))
            ob.keyframe_insert("location", frame=fr)
            ob.keyframe_insert("rotation_euler", frame=fr)
    return {"cam": cam}


def plano_3(ctx, C):
    """Primeira pessoa: anda até a porta do motorista; a mão puxa; a porta abre pesada, passa do ponto e volta; papéis caem."""
    import blender_camera as BCam
    import braco as BR
    np = _np()
    f0, f1 = quadros(3)
    porta = ctx.sep["porta"]
    vs = np.array([ctx.j(porta.matrix_world @ v.co) for v in porta.data.vertices])
    meio_porta = vs.mean(0)
    puxador = meio_porta - C["f"] * 0.28 + np.array([0, 0.35, 0])
    chao = (ctx.chao(puxador[0] + C["lado"][0] * 1.0, puxador[2] + C["lado"][2] * 1.0, acima=puxador[1] + 0.5) or 73.0)
    fim = puxador + C["lado"] * 0.8 - C["f"] * 0.8
    ini = puxador + C["lado"] * 3.6 - C["f"] * 1.6
    cam = _camera(ctx, "cam_p03", angulo=72.0)
    chega = f0 + 40
    BCam.caminhar(ctx.sc, cam, ctx.col, ctx.centro, [(ini[0], chao, ini[2]), (fim[0], chao, fim[2])],
                  [(0.0, tuple(puxador)), (1.0, tuple(puxador + C["lado"] * 0.3))], f0, chega, cadencia=1.7, balanco=0.04,
                  tremor=0.3, semente=31)
    alvo_aberta = C["porta"] + C["lado"] * 0.7 - C["f"] * 0.1 + np.array([0, 0.55, 0])
    olho = np.array([fim[0], chao + 1.62, fim[2]])
    _fixa(ctx, cam, olho, lambda fr: puxador + (alvo_aberta - puxador) * _suave(min(1.0, (fr - chega) / 34.0)), chega + 1, f1,
          tremor=0.3, semente=33)
    # a porta: fechada; puxada em chega+8; passa do ponto (108 %) e volta a 96 %, assenta em 100 %
    a = porta["dd_angulo"]
    for fr, k in ((f0, 0.0), (chega + 8, 0.0), (chega + 14, 0.25), (chega + 22, 1.08), (chega + 30, 0.95), (chega + 38, 1.0), (f1, 1.0)):
        _gira(porta, a * k, fr)
    arm = BR.criar(cam, nome="DD_braco_p03")
    BR.animar(arm, [(f0, "fora"), (f0 + 24, "descanso"), (chega, "alcancar"), (chega + 8, "segurar"), (chega + 20, "puxar"),
                    (chega + 30, "soltar"), (f1, "fora")])
    # os papéis que escorregam pelo vão da porta
    for i, k in enumerate(("jornal_5", "jornal_6")):
        ob = ctx.sep.get(k)
        if ob is None:
            continue
        ob.rotation_mode = "XYZ"
        p0 = C["porta"] - C["f"] * (0.4 + 0.25 * i) + np.array([0, 0.45, 0]) - C["lado"] * 0.2
        p1_ = p0 + C["lado"] * (0.9 + 0.3 * i) - C["f"] * 0.2
        p1_[1] = chao + 0.02
        t0 = chega + 16 + 4 * i
        for fr in range(f0, f1 + 1, 2):
            u = min(1.0, max(0.0, (fr - t0) / 14.0))
            p = p0 + (p1_ - p0) * u
            p[1] = p0[1] + (p1_[1] - p0[1]) * (u * u)
            ob.location = ctx.b(p)
            ob.rotation_euler = (0.6 * u * (1 if i else -1), 0.0, 0.4 * u)
            ob.keyframe_insert("location", frame=fr)
            ob.keyframe_insert("rotation_euler", frame=fr)
    _marcar(ctx, "p03_porta", f0, cam)
    return {"cam": cam, "chega": chega}


def plano_4(ctx, C):
    """Atrás do carro, baixa, 35 mm: o porta-malas sobe devagar e ocupa o quadro; o corte vem antes de mostrar o interior."""
    np = _np()
    f0, f1 = quadros(4)
    malas = ctx.sep["porta_malas"]
    pm = C["malas"]
    chao = ctx.chao(*(pm - C["f"] * 2.4)[[0, 2]], acima=pm[1] + 0.5) or (pm[1] - 0.6)
    o0 = pm - C["f"] * 3.1 + C["lado"] * 0.3
    o0[1] = chao + 0.95
    o1 = pm - C["f"] * 2.4 + C["lado"] * 0.25
    o1[1] = chao + 1.0
    alvo = pm - C["f"] * 0.2 + np.array([0, 0.05, 0])
    cam = _camera(ctx, "cam_p04", lente=35)
    trilha(ctx, cam, f0, f1, [(0, o0), (1, o1)], [(0, alvo - np.array([0, 0.25, 0])), (1, alvo + np.array([0, 0.25, 0]))],
           tremor=0.1, semente=41)
    a = malas["dd_angulo"]
    for fr in range(f0, f1 + 1, 2):
        u = _suave(min(1.0, max(0.0, (fr - (f0 + 8)) / 60.0)))
        _gira(malas, a * 0.62 * u, fr)
    _marcar(ctx, "p04_porta_malas", f0, cam)
    return {"cam": cam}


def plano_5(ctx):
    """Primeira pessoa na caçamba: a mão levanta a tampa pesada, solta; a tampa bate com a nuvem de poeira e o tranco."""
    import blender_camera as BCam
    import braco as BR
    np = _np()
    f0, f1 = quadros(5)
    tampa = ctx.sep["tampa"]
    piv = np.array(ctx.grupos["tampa"]["pivo"])
    meio = np.array(CACAMBA, float) + np.array([0.5, 0.0, 0.5])
    frente = meio - piv
    frente[1] = 0
    frente /= np.linalg.norm(frente)
    olho = meio + frente * 1.3
    olho[1] = max(meio[1], ctx.chao(olho[0], olho[2], acima=meio[1] + 1.0) or meio[1])
    borda = meio + frente * 0.4 + np.array([0, 1.05, 0])
    cam = _camera(ctx, "cam_p05", angulo=72.0)
    batida = f0 + 58

    def alvo5(fr):
        u = _suave(min(1.0, max(0.0, (fr - (f0 + 16)) / 26.0)))
        return borda + np.array([0, 0.5 * u, 0]) - frente * 0.2 * u
    # o tranco da batida: a câmera sacode e assenta
    _fixa(ctx, cam, olho + np.array([0, 1.62, 0]), alvo5, f0, f1, tremor=0.3, semente=51,
          tranco=lambda fr: 1.6 * math.exp(-(fr - batida) / 3.0) * math.sin((fr - batida) * 2.4) if fr >= batida else 0.0)
    a = tampa["dd_angulo"]
    sobe, solta = f0 + 22, f0 + 50
    for fr in range(f0, f1 + 1):
        if fr < sobe:
            k = 0.0
        elif fr < sobe + 20:
            k = _suave((fr - sobe) / 20.0)
        elif fr < solta:
            k = 1.0 - 0.02 * math.sin((fr - sobe) * 0.8)       # o rangido: a tampa treme lá em cima
        elif fr < batida:
            u = (fr - solta) / (batida - solta)
            k = 1.0 - u * u                                    # cai acelerando
        else:
            j = fr - batida
            k = 0.05 * math.exp(-j / 2.0) * abs(math.sin(j * 1.6))   # o quique
        _gira(tampa, a * k, fr)
    arm = BR.criar(cam, nome="DD_braco_p05")
    BR.animar(arm, [(f0, "fora"), (f0 + 14, "alcancar"), (sobe, "segurar"), (sobe + 20, "levantar"), (solta, "levantar"),
                    (solta + 6, "soltar"), (f1, "fora")])
    # a nuvem de poeira da batida: uma caixa de volume que cresce e some
    nuvem = _vol(ctx, "DD_poeira_tampa", ctx.b(meio + frente * 0.5 + np.array([0, 1.15, 0])), (0.4, 0.4, 0.3), 0.0,
                 cor=(0.78, 0.70, 0.60))
    no = [n for n in nuvem.active_material.node_tree.nodes if n.bl_idname == "ShaderNodeVolumePrincipled"][0]
    for fr, dens, esc in ((batida - 1, 0.0, 0.4), (batida, 0.0, 0.5), (batida + 2, 1.6, 1.0), (batida + 10, 0.7, 1.7), (f1, 0.0, 2.3)):
        no.inputs["Density"].default_value = dens
        no.inputs["Density"].keyframe_insert("default_value", frame=fr)
        nuvem.scale = (esc * 1.4, esc * 1.4, esc * 0.8)
        nuvem.keyframe_insert("scale", frame=fr)
    _marcar(ctx, "p05_cacamba", f0, cam)
    return {"cam": cam}


def plano_6(ctx):
    """Primeira pessoa na vitrine: três golpes (a trinca do jogo cresce a cada um) e, no quarto, o vidro estoura para dentro e a
    câmera entra pelo buraco."""
    import bpy
    import braco as BR
    np = _np()
    f0, f1 = quadros(6)
    vx, vy, vz = VIDRACA
    meio = np.array([vx + 0.5, vy + 0.5, vz + 0.5])
    # a rua fica a oeste da vitrine (a caçamba e a calçada); a câmera olha para o leste, para dentro da loja
    dentro = np.array([1.0, 0.0, 0.0])
    chao = ctx.chao(vx - 1.0, vz + 0.5, acima=vy + 1.5) or (vy - 1.0)
    olho0 = np.array([vx + 0.5 - 1.25, chao, vz + 0.5])
    golpes = [f0 + 14, f0 + 32, f0 + 50, f0 + 70]
    entra = golpes[3] + 6
    olho1 = olho0 + dentro * 2.6
    cam = _camera(ctx, "cam_p06", angulo=72.0)

    def tranco6(fr):                                           # o tranco de cada golpe
        k = min((fr - g for g in golpes if fr >= g), default=99)
        return 0.9 * math.exp(-k / 2.0) if k < 8 else 0.0
    _fixa(ctx, cam, olho0 + np.array([0, 1.62, 0]), lambda fr: meio + np.array([0, -0.15, 0]), f0, entra, tremor=0.28, semente=61,
          tranco=tranco6)
    for fr in range(entra + 1, f1 + 1):                        # a câmera entra pelo buraco
        u = _suave((fr - entra) / (f1 - entra))
        p = olho0 + (olho1 - olho0) * u
        cam.location = ctx.b(p + np.array([0, 1.62, 0]))
        cam.rotation_euler = _olhar(cam.location, ctx.b(meio + dentro * 6 + np.array([0, -0.2, 0])))
        cam.keyframe_insert("location", frame=fr)
        cam.keyframe_insert("rotation_euler", frame=fr)
    # os estágios do jogo: o inteiro até o 1º golpe, o trincado, o furado, a metade; o estilhaçado no 4º, por 2 quadros, e o buraco
    est = [ctx.sep.get(f"vidro_{k}") for k in range(5)]
    faixas = [(0, golpes[0] - 1), (golpes[0], golpes[1] - 1), (golpes[1], golpes[2] - 1), (golpes[2], golpes[3] - 1),
              (golpes[3], golpes[3] + 1)]
    for ob, fx in zip(est, faixas):
        if ob is not None:
            _visivel(ob, [fx], 0, 1200)
    # os cacos: a vidraça em 4 x 4 x 2 triângulos que voam para dentro, girando e caindo
    rng = np.random.default_rng(66)
    mat = bpy.data.materials.new("DD_caco_t2")
    mat.use_nodes = True
    b = [n for n in mat.node_tree.nodes if n.bl_idname == "ShaderNodeBsdfPrincipled"][0]
    b.inputs["Base Color"].default_value = (0.85, 0.9, 0.92, 1)
    b.inputs["Roughness"].default_value = 0.03
    b.inputs["Alpha"].default_value = 0.35
    mat.surface_render_method = "DITHERED"
    mat.use_backface_culling = False
    n = 4
    grade = {(i, j): (i / n + (rng.uniform(-0.08, 0.08) if 0 < i < n else 0), j / n + (rng.uniform(-0.08, 0.08) if 0 < j < n else 0))
             for i in range(n + 1) for j in range(n + 1)}
    estoura = golpes[3] + 1
    for i in range(n):
        for j in range(n):
            a_, b_, c_, d_ = grade[(i, j)], grade[(i + 1, j)], grade[(i + 1, j + 1)], grade[(i, j + 1)]
            for tri in ((a_, b_, c_), (a_, c_, d_)):
                cu, cv = sum(t[0] for t in tri) / 3, sum(t[1] for t in tri) / 3
                cj = np.array([vx + 0.5, vy + cv, vz + cu])
                cb = np.array(ctx.b(cj))
                vs = [tuple(np.array(ctx.b((vx + 0.5, vy + t[1], vz + t[0]))) - cb) for t in tri]
                me = bpy.data.meshes.new("caco_t2")
                me.from_pydata(vs, [], [(0, 1, 2)])
                me.materials.append(mat)
                ob = bpy.data.objects.new("caco_t2", me)
                ctx.col.objects.link(ob)
                _visivel(ob, [(estoura, 1200)], 0, 1200)
                vel = dentro * rng.uniform(3.0, 6.5) + np.array([0, rng.uniform(-0.5, 1.2), rng.uniform(-1.2, 1.2)])
                giro = rng.uniform(-22, 22, size=3)
                for k in range(0, 30):
                    t = k / FPS
                    p = cj + vel * t + np.array([0, -4.9 * t * t, 0])
                    p[1] = max(p[1], (vy - 1) + 0.02)
                    ob.location = ctx.b(p)
                    ob.rotation_euler = tuple(giro * t)
                    ob.keyframe_insert("location", frame=estoura + k)
                    ob.keyframe_insert("rotation_euler", frame=estoura + k)
                ob.location = ctx.b(cj)
                ob.keyframe_insert("location", frame=estoura - 1)
    arm = BR.criar(cam, nome="DD_braco_p06")
    chaves = [(f0, "fora"), (f0 + 6, "recuo")]
    for g in golpes:
        chaves += [(g - 4, "recuo"), (g, "golpe"), (g + 6, "recuo")]
    chaves += [(golpes[3] + 10, "soltar"), (f1, "fora")]
    BR.animar(arm, chaves)
    _marcar(ctx, "p06_vitrine", f0, cam)
    return {"cam": cam}


def _vista_livre(ctx, olho, yaw, livre=4.0):
    """O yaw mais perto do pedido (de 8 em 8 graus, até 48 para cada lado) em que o olhar anda 'livre' metros sem bater."""
    melhor, dist_melhor = yaw, -1.0
    for k in range(0, 7):
        for sinal in ((1,) if k == 0 else (1, -1)):
            y = yaw + sinal * 8 * k
            p = ctx.raio(olho, _dir(y, 4.0), alcance=40.0)
            d = 40.0 if p is None else float(_np().linalg.norm(np_array(p) - olho))
            if d >= livre:
                return y
            if d > dist_melhor:
                melhor, dist_melhor = y, d
    return melhor


def _foto(nome):
    (x, y, z), yaw, pitch = FOTOS[nome]
    return np_array((x + 0.5, y, z + 0.5)), yaw, pitch


def np_array(v):
    return _np().array(v, float)


def _dir(yaw, pitch=0.0):
    """A direção do olhar do jogo (o yaw 0 olha para o sul, +z; 90 para o oeste)."""
    y, p = math.radians(yaw), math.radians(pitch)
    return np_array((-math.sin(y) * math.cos(p), -math.sin(p), math.cos(y) * math.cos(p)))


def dentro(ctx, n, foto, tipo, lente=35, passo=2.0, alto0=1.62, alto1=1.62, pitch0=None, pitch1=None, recua=1.0, desfoque=None,
           tremor=0.1):
    """Os planos de dentro, a partir da câmera da foto da rodada (ela já está dentro do cômodo, olhando para o meio dele):
    'frente' (o travelling), 'lado' (o deslize lateral), 'sobe' (de baixo para cima) e 'desce' (de cima, descendo)."""
    np = _np()
    f0, f1 = quadros(n) if isinstance(n, int) else n
    pe, yaw, pitch = _foto(foto)
    yaw = _vista_livre(ctx, pe + np_array((0, 1.62, 0)), yaw)
    pitch0 = pitch if pitch0 is None else pitch0
    pitch1 = pitch0 if pitch1 is None else pitch1
    d = _dir(yaw)
    lado = np_array((-d[2], 0.0, d[0]))
    if tipo == "frente":
        p0, p1 = pe - d * recua, pe - d * recua + d * passo
    elif tipo == "lado":
        p0, p1 = pe + d * 1.2 - lado * passo / 2, pe + d * 1.2 + lado * passo / 2
    else:
        p0, p1 = pe - d * recua, pe - d * recua + d * passo * 0.5
    o0 = p0 + np_array((0, alto0, 0))
    o1 = p1 + np_array((0, alto1, 0))
    a0 = o0 + _dir(yaw, pitch0) * 6.0
    a1 = o1 + _dir(yaw, pitch1) * 6.0
    cam = _camera(ctx, f"cam_p{str(n if isinstance(n, int) else foto).zfill(2)}", lente=lente)
    trilha(ctx, cam, f0, f1, [(0, o0), (1, o1)], [(0, a0), (1, a1)], tremor=tremor, semente=f0 % 97,
           foco=desfoque)
    if desfoque:
        _desfoque(cam, 2.0, distancia=desfoque[0][1])
    return cam


# ------------------------------------------------------------------------------------------- a montagem
def montar(loc, salvar=True):
    import bpy
    sys.path.insert(0, AQUI)
    import blender_cena as BC
    import blender_mundo as BM
    sc = bpy.context.scene
    sc.name = "DD_" + loc
    for o in list(bpy.data.objects):
        bpy.data.objects.remove(o, do_unlink=True)
    a = AREAS[loc]
    centro = a["centro"]
    npz = os.path.join(PASTA, "mundo", loc, loc + ".npz")
    res = BM.carregar(npz, colecao=loc, centro=centro)
    col = bpy.data.collections[res["colecao"]]
    sep = {k: bpy.data.objects[v] for k, v in res.get("separados", {}).items()}
    with open(os.path.join(PASTA, "mundo", loc, loc + ".json"), encoding="utf-8") as f:
        grupos = {g["rotulo"]: g for g in json.load(f).get("grupos", [])}
    ctx = Ctx(sc, col, centro, sep, grupos)
    cfg = CENAS[loc]
    BC.qualidade(sc, 1080, 1920, amostras=48, por_cento=100)
    luz = dict(LUZ_MANHA, azimute=cfg["azimute"], elevacao=cfg["elevacao"])
    if "cor_sol" in cfg:
        luz["cor_sol"] = cfg["cor_sol"]
    BC.ceu_poeira(sc, **luz)
    p = cfg["poeira"]
    BC.poeira_em_caixa(sc, (0, 0, p["tamanho"][2] / 2 - 12), tamanho=p["tamanho"], densidade=p["densidade"], cor=(0.88, 0.76, 0.62),
                       queda=p["queda"])
    sc.view_settings.exposure = cfg["exposicao"]
    sc.render.use_motion_blur = True
    sc.render.motion_blur_shutter = 0.5
    info = {}
    if loc == "palco":
        C = carro(ctx)
        p1 = plano_1(ctx, C)
        info[1] = "ok"
        plano_2(ctx, C, p1)
        info[2] = "ok"
        plano_3(ctx, C)
        info[3] = "ok"
        plano_4(ctx, C)
        info[4] = "ok"
        plano_5(ctx)
        info[5] = "ok"
        plano_6(ctx)
        info[6] = "ok"
        cam = dentro(ctx, 11, "lavanderia", "lado", lente=35, passo=1.6, pitch0=10)
        _marcar(ctx, "p11_lavanderia", quadros(11)[0], cam)
        info[11] = "ok"
    elif loc == "comercio":
        _marcar(ctx, "p07_farmacia", quadros(7)[0], dentro(ctx, 7, "farmacia", "frente", lente=28, passo=1.6, recua=0.0, pitch0=12))
        _marcar(ctx, "p08_escola", quadros(8)[0], dentro(ctx, 8, "escola", "frente", lente=35, passo=1.8, recua=0.0, pitch0=10))
        _marcar(ctx, "p09_banco", quadros(9)[0], dentro(ctx, 9, "banco", "frente", lente=35, passo=1.0, recua=0.0, pitch0=14,
                                                         desfoque=[(0, 1.6), (0.45, 1.6), (1, 5.0)]))
        _marcar(ctx, "p12_cabeleireiro", quadros(12)[0], dentro(ctx, 12, "cabeleireiro", "frente", lente=28, passo=1.0, recua=0.0,
                                                                pitch0=8, tremor=0.3))
        info.update({7: "ok", 8: "ok", 9: "ok", 12: "ok"})
    elif loc == "centro":
        _marcar(ctx, "p13_mercado", quadros(13)[0], dentro(ctx, 13, "mercado_saqueado", "desce", lente=24, passo=1.6, recua=0.0,
                                                           alto0=4.2, alto1=1.7, pitch0=58, pitch1=14))
        _marcar(ctx, "p14_igreja", quadros(14)[0], dentro(ctx, 14, "igreja", "frente", lente=28, passo=2.4, recua=0.0, pitch0=6))
        insertos(ctx)
        info.update({13: "ok", 14: "ok", 15: "ok"})
    elif loc == "shopping":
        _marcar(ctx, "p10_shopping", quadros(10)[0], dentro(ctx, 10, "shopping", "sobe", lente=24, passo=1.2, recua=0.0,
                                                            alto0=0.45, alto1=2.4, pitch0=-6, pitch1=12))
        info[10] = "ok"
    elif loc == "bar":
        plano_16(ctx)
        info[16] = "ok"
    sc.frame_start = min(quadros(n)[0] for n in PLANOS[loc])
    sc.frame_end = max(quadros(n)[1] for n in PLANOS[loc])
    sc["dd_planos"] = json.dumps({str(n): quadros(n) for n in PLANOS[loc]})
    marc = sorted(sc.timeline_markers, key=lambda m: m.frame)
    if marc:
        sc.camera = marc[0].camera
    sc.render.image_settings.file_format = "PNG"
    sc.render.image_settings.color_mode = "RGB"
    sc.render.filepath = os.path.join(PASTA, "quadros", loc, "f_")
    sc.render.use_overwrite = False
    sc.render.use_placeholder = True
    caminho = os.path.join(PASTA, "blend", loc + ".blend")
    if salvar:
        os.makedirs(os.path.dirname(caminho), exist_ok=True)
        bpy.ops.wm.save_as_mainfile(filepath=caminho)
    return {"cena": sc.name, "planos": info, "blend": caminho, "quadros": [sc.frame_start, sc.frame_end], "faces": res["faces"],
            "separados": sorted(sep)}


def insertos(ctx):
    """O plano 15: quatro insertos de ~0,75 s (o hidrante, o orelhão, o painel e o mapa do metrô), cada um empurrando um pouco, com o
    desfoque raso. O painel e o mapa ficam na estação embaixo da terra: uma luz suave do lado da escada faz a luz do dia que desce."""
    import bpy
    np = _np()
    f0, f1 = quadros(15)
    n = (f1 - f0 + 1) // 4
    alvos = {"hidrante": ((-2692, 67, -4618), (0.5, 0.55, 0.5)), "orelhao": ((-2755, 65, -4618), (0.5, 1.3, 0.5)),
             "painel": ((-2712, 56, -4572), (0.5, 1.4, 0.5)), "mapa_do_metro": ((-2728, 57, -4573), (0.5, 1.0, 0.5))}
    for i, nome in enumerate(("hidrante", "orelhao", "painel", "mapa_do_metro")):
        a, b = f0 + i * n, (f0 + (i + 1) * n - 1) if i < 3 else f1
        pe, yaw, pitch = _foto(nome)
        alvo = np_array(alvos[nome][0]) + np_array(alvos[nome][1])
        olho = pe + np_array((0, 1.62, 0))
        dist = float(np.linalg.norm(alvo - olho))
        perto = 1.7 if nome in ("hidrante", "orelhao") else 2.4
        o0 = alvo + (olho - alvo) / dist * perto
        o1 = alvo + (olho - alvo) / dist * (perto - 0.35)
        cam = _camera(ctx, f"cam_p15_{nome}", lente=50)
        trilha(ctx, cam, a, b, [(0, o0), (1, o1)], [(0, alvo), (1, alvo)], tremor=0.15, semente=70 + i)
        _desfoque(cam, 2.2, distancia=perto - 0.15)
        _marcar(ctx, f"p15_{nome}", a, cam)
        if nome in ("painel", "mapa_do_metro"):
            ld = bpy.data.lights.new(f"DD_luz_{nome}", "AREA")
            ld.energy = 260.0
            ld.size = 3.0
            ld.color = (1.0, 0.9, 0.78)
            ob = bpy.data.objects.new(f"DD_luz_{nome}", ld)
            ctx.sc.collection.objects.link(ob)
            ob.location = ctx.b(o0 + (o0 - alvo) * 0.6 + np_array((0, 1.2, 0)))
            ob.rotation_euler = _olhar(ob.location, ctx.b(alvo))


def plano_16(ctx):
    """O bar da última rodada: o travelling muito lento entre as mesas, a câmera para numa mesa; a garrafa da beira tomba e rola."""
    np = _np()
    f0, f1 = quadros(16)
    mesa = np_array((-2367.5, 77.0, -8507.5))                 # a mesa de bar inteira (-2368, 77, -8508), virada a oeste
    topo = ctx.chao(mesa[0], mesa[2], acima=mesa[1] + 1.5) or (mesa[1] + 0.9)
    o0 = np_array((-2372.5, 77 + 1.45, -8503.5))
    o1 = mesa + np_array((-0.9, 0.0, 1.35))
    o1[1] = 77 + 1.35
    cam = _camera(ctx, "cam_p16", lente=35)
    chega = f0 + 100
    alvo1 = np_array((mesa[0] + 0.1, topo + 0.1, mesa[2] - 0.1))
    trilha(ctx, cam, f0, chega, [(0, o0), (1, o1)], [(0, np_array((-2366.0, 78.0, -8512.0))), (1, alvo1)], tremor=0.08, semente=16)
    _fixa(ctx, cam, o1, lambda fr: alvo1, chega + 1, f1, tremor=0.1, semente=17)
    _desfoque(cam, 2.0, distancia=float(np.linalg.norm(alvo1 - o1)))
    # a garrafa: de pé na beira da mesa; tomba (gira 90 graus na base) e sai rolando até cair da mesa
    g = ctx.sep.get("garrafa_bar")
    if g is not None:
        r, meia = 0.078, 0.28
        base = np_array((mesa[0] - 0.05, topo, mesa[2] + 0.38))
        tomba = f1 - 34
        cai = tomba + 8 + int(0.47 / 0.045)                  # sai da beira da mesa e cai
        g.rotation_mode = "XYZ"
        for fr in range(f0, f1 + 1):
            if fr < tomba:
                inc, rola = 0.0, 0.0
            elif fr < tomba + 8:
                u = (fr - tomba) / 8.0
                inc, rola = (math.pi / 2) * u * u, 0.0
            else:
                inc, rola = math.pi / 2, (fr - tomba - 8) * 0.045
            p = base + np_array((0, r + (meia - r) * math.cos(inc), 0)) + np_array((-rola, 0, 0))
            if fr > cai:
                t = (fr - cai) / FPS
                p[1] = max(77.0 + r, p[1] - 4.9 * t * t)
            g.location = ctx.b(p)
            g.rotation_euler = (math.pi / 2 - inc, rola / r, 0.0)
            g.keyframe_insert("location", frame=fr)
            g.keyframe_insert("rotation_euler", frame=fr)
    _marcar(ctx, "p16_bar", f0, cam)


if __name__ == "__main__":
    if "bpy" in sys.modules and "--" in sys.argv:
        args = sys.argv[sys.argv.index("--") + 1:]
        if args and args[0] == "montar":
            r = montar(args[1])
            print("MONTADO", json.dumps(r, ensure_ascii=False))
    elif "bpy" not in sys.modules:
        pedido = sys.argv[1:]
        if pedido and pedido[0] == "importar":
            importar(pedido[1:] or list(AREAS))
        elif pedido and pedido[0] == "conferir":
            conferir(pedido[1:] or list(AREAS))
        else:
            print(__doc__)
