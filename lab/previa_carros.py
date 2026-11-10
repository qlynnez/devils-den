# -*- coding: utf-8 -*-
"""A PRÉVIA dos veículos sem abrir o jogo: desenha um tipo de lab/gera_carros.py visto de lado (o lado
esquerdo), de frente, de cima e de trás, com as texturas que o gerador faz e do mesmo jeito que o jogo
monta o modelo (ModeloDoCarro + CarroRenderer): cada grupo é uma parte com o pivô no "origin", cada cubo
uma caixa com a caixa de UV de entidade (a conta dos polígonos é a do ModelPart.Cube do 1.20.1), X e Y
trocados de sinal na montagem e desvirados no desenho.

O modelo é o que o gerador escreve (gera_carros.gerar: os amassados, as caixas de UV e as texturas); o cubo
girado (a chapa dobrada do amassado) vira uma sub-parte, como no ModeloDoCarro.

Serve para conferir a forma, as proporções e a textura de um modelo novo (o agente lê o PNG); a palavra
final é a foto dentro do jogo. No ônibus, --aberta direita (a porta da frente) e --aberta esquerda (a do meio)
dobram as duas folhas da porta para dentro (pose_das_portas).

    python lab/previa_carros.py TIPO [--cor RRGGBB] [--cor2 RRGGBB] [--vidro inteiro|trincado|sem] [--ferrugem 0..3 (os aviões, 0..5)]
                                     [--rodas 0|1|2] [--aberta esquerda|direita|malas] [--extras todos|nenhum|a,b]
                                     [--amassado frente=2,teto=1] [--saida ARQ.png] [--escala N]
                                     [--folha trem] [--trilho] [--hatch] [--truques G0,G1] [--soltos 0,1]
                                     [--corrida F] [--garfo PX] [--lanca GRAUS] [--camuflagem K]

A FOLHA DOS TRENS (M4A1b, --folha trem): o lado, o 3/4 (de cima, pela frente e pela esquerda) e de cima. Com --trilho, os
veículos de trilho (os que têm "truque_0" ou o META "passo") ficam em cima de um pedaço da via de 3 blocos (o lastro, os
dormentes e os trilhos com as texturas de verdade das Ruínas, a MEIA_BITOLA do GeometriaDoTrilho); com --hatch, o hatch
do lado, para a escala. As peças que se mexem (o que o CarroRenderer faz com o "mecanismo" da ficha): --truques (o giro de
cada truque, graus), --soltos (os truques que faltam), --corrida (a porta que corre, de 0 a 1), --garfo (a altura do garfo
da empilhadeira, px) e --lanca (o quanto a lança do reach stacker sobe, graus).
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_carros as gc  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

LUZ = {"c": 1.0, "b": 0.5, "n": 0.8, "s": 0.8, "l": 0.65, "o": 0.65}


def arg(nome, padrao):
    if f"--{nome}" in sys.argv:
        i = sys.argv.index(f"--{nome}")
        if i + 1 < len(sys.argv):
            return sys.argv[i + 1]
    return padrao


# ------------------------------------------------------------------------------ a conta do jogo


def rot_x(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def rot_y(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rot_z(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def poligonos_do_cubo(de, ate, o, u, v):
    """Os 6 polígonos do cubo como o ModelPart.Cube monta: a caixa no espaço do modelo (X e Y trocados,
    como no ModeloDoCarro.grupo), os 4 vértices de cada face e o (u, v) de cada vértice, em pixels."""
    x0 = -(ate[0] - o[0])
    y0 = -(ate[1] - o[1])
    z0 = de[2] - o[2]
    w, h, d = ate[0] - de[0], ate[1] - de[1], ate[2] - de[2]
    f, g, hh = x0, y0, z0
    s, t, uu = x0 + w, y0 + h, z0 + d
    V = [None,
         (f, g, hh), (s, g, hh), (s, t, hh), (f, t, hh),
         (f, g, uu), (s, g, uu), (s, t, uu), (f, t, uu)]
    # as larguras da caixa de UV usam as medidas arredondadas, como empacotar/regioes
    wi, hi, di = (int(round(x)) for x in (w, h, d))
    us = [u, u + di, u + di + wi, u + di + wi + wi, u + di + wi + di, u + di + wi + di + wi]
    vs = [v, v + di, v + di + hi]
    faces = {
        # face do gerador: (vértices na ordem do jogo, u0, v0, u1, v1)
        # o DOWN do jogo é o y menor do modelo, que é o ALTO no mundo (o Y está trocado): a face "c"
        "c": ((6, 5, 1, 2), us[1], vs[0], us[2], vs[1]),
        "b": ((3, 4, 8, 7), us[2], vs[1], us[3], vs[0]),
        "o_jogo": ((1, 5, 8, 4), us[0], vs[1], us[1], vs[2]),
        "n": ((2, 1, 4, 3), us[1], vs[1], us[2], vs[2]),
        "l_jogo": ((6, 2, 3, 7), us[2], vs[1], us[4], vs[2]),
        "s": ((5, 6, 7, 8), us[4], vs[1], us[5], vs[2]),
    }
    saida = []
    for nome, (idx, a0, b0, a1, b1) in faces.items():
        uvs = [(a1, b0), (a0, b0), (a0, b1), (a1, b1)]
        pts = [np.array(V[i], float) for i in idx]
        # no espaço do modelo o X está trocado: a face WEST do jogo é a do +X do gerador (leste, "l")
        face = {"o_jogo": "l", "l_jogo": "o"}.get(nome, nome)
        saida.append((face, pts, uvs))
    return saida


def montar(m, pose):
    """Os polígonos do modelo inteiro, já no espaço do gerador (Y para cima, a frente em -Z), com as
    partes giradas pela pose (as portas abertas) e os grupos escondidos fora."""
    pais = getattr(m, "pais", {})
    # as rotações do arquivo (graus, no espaço do gerador, como o Blockbench) viram as do modelo como o
    # ModeloDoCarro faz: X e Y trocam de sinal; as da pose (as portas abertas, em radianos, já no espaço do
    # modelo, como o CarroRenderer põe) substituem
    rotacoes = {g: (-math.radians(r[0]), -math.radians(r[1]), math.radians(r[2])) for g, r in getattr(m, "rotacoes", {}).items()}
    rotacoes.update(pose.get("rotacoes", {}))
    ocultos = set(pose.get("ocultos", ()))
    # o deslocamento de um grupo (a porta que corre, o garfo), no espaço do gerador: no modelo, X e Y trocam de sinal
    desloc = {g: np.array([-d[0], -d[1], d[2]], float) for g, d in pose.get("desloc", {}).items()}

    def matriz_do_grupo(nome):
        """A matriz e a translação do grupo até a raiz (o espaço do modelo, antes da escala -1,-1,1)."""
        cadeia = []
        g = nome
        while g is not None:
            cadeia.append(g)
            g = pais.get(g, "carro" if g != "carro" else None)
        R = np.eye(3)
        T = np.zeros(3)
        for g in reversed(cadeia):
            o = m.grupos[g]
            p = m.grupos[pais.get(g, "carro")] if g != "carro" else (0, 0, 0)
            off = np.array([-(o[0] - p[0]), -(o[1] - p[1]), o[2] - p[2]], float)
            if g in desloc:
                off = off + desloc[g]
            T = T + R @ off
            rx, ry, rz = rotacoes.get(g, (0, 0, 0))
            R = R @ (rot_z(rz) @ rot_y(ry) @ rot_x(rx))
        return R, T

    def visivel(g):
        while g is not None:
            if g in ocultos:
                return False
            g = pais.get(g, "carro" if g != "carro" else None)
        return True

    polis = []
    cache = {}
    for c in m.cubos:
        g = c["grupo"]
        if not visivel(g):
            continue
        if g not in cache:
            cache[g] = matriz_do_grupo(g)
        R, T = cache[g]
        o = m.grupos[g]
        for face, pts, uvs in poligonos_do_cubo(c["de"], c["ate"], o, *c["uv"]):
            # a face "nada" não se desenha: nos aviões (M4A2a) ela nem tem lugar na textura (o jogo não a monta: "texture": null)
            if c["faces"].get(face) == "nada":
                continue
            mundo = []
            for p in pts:
                q = R @ p + T
                mundo.append(np.array([-q[0], -q[1], q[2]]))   # a escala (-1, -1, 1) do CarroRenderer
            polis.append((face, mundo, uvs))
    return polis


# --------------------------------------------------------------------------------- o desenho


VISTAS = {
    # nome: (direita da tela, cima da tela, para onde se olha)
    "lado esquerdo": (np.array([0, 0, 1.0]), np.array([0, 1.0, 0]), np.array([1.0, 0, 0])),
    "lado direito": (np.array([0, 0, -1.0]), np.array([0, 1.0, 0]), np.array([-1.0, 0, 0])),
    "frente": (np.array([-1.0, 0, 0]), np.array([0, 1.0, 0]), np.array([0, 0, 1.0])),
    "cima": (np.array([1.0, 0, 0]), np.array([0, 0, -1.0]), np.array([0, -1.0, 0])),
    "trás": (np.array([1.0, 0, 0]), np.array([0, 1.0, 0]), np.array([0, 0, -1.0])),
}


def vista_obliqua(azimute, elevacao):
    """A vista de cima, pela frente e pela esquerda (graus: o azimute a partir do lado esquerdo, para a frente; a elevação
    acima do horizonte). Ortográfica, como as outras."""
    az, el = math.radians(azimute), math.radians(elevacao)
    olhar = np.array([math.cos(el) * math.cos(az), -math.sin(el), math.cos(el) * math.sin(az)])
    direita = np.cross(olhar, np.array([0, 1.0, 0]))
    direita /= np.linalg.norm(direita)
    cima = np.cross(direita, olhar)
    return direita, cima, olhar


VISTAS["3/4"] = vista_obliqua(32, 26)


def desenhar(polis, textura, vista, escala):
    """Cada polígono é (face, pontos, uvs) ou (face, pontos, uvs, textura própria, repete): a via e o hatch da folha dos
    trens trazem a textura deles (a da via se repete a cada 16 px)."""
    direita, cima, olhar = VISTAS[vista]
    todos = np.array([p for poli in polis for p in poli[1]])
    sx = todos @ direita
    sy = todos @ cima
    minx, maxx, miny, maxy = sx.min() - 2, sx.max() + 2, sy.min() - 2, sy.max() + 2
    W = int((maxx - minx) * escala) + 1
    H = int((maxy - miny) * escala) + 1
    img = np.zeros((H, W, 3), float)
    img[:] = (226, 224, 218)
    zbuf = np.full((H, W), np.inf)
    for poli in polis:
        face, pts, uvs = poli[:3]
        tex = poli[3] if len(poli) > 3 else textura
        repete = len(poli) > 4 and poli[4]
        th, tw = tex.shape[:2]
        P = np.array([[(p @ direita - minx) * escala, (maxy - p @ cima) * escala, p @ olhar] for p in pts])
        UV = np.array(uvs, float)
        for tri in ((0, 1, 2), (0, 2, 3)):
            a, b, c = P[list(tri)]
            ua, ub, uc = UV[list(tri)]
            x0 = int(max(0, math.floor(min(a[0], b[0], c[0]))))
            x1 = int(min(W - 1, math.ceil(max(a[0], b[0], c[0]))))
            y0 = int(max(0, math.floor(min(a[1], b[1], c[1]))))
            y1 = int(min(H - 1, math.ceil(max(a[1], b[1], c[1]))))
            if x1 < x0 or y1 < y0:
                continue
            det = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
            if abs(det) < 1e-9:
                continue
            yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1]
            px, py = xx + 0.5, yy + 0.5
            l1 = ((b[1] - c[1]) * (px - c[0]) + (c[0] - b[0]) * (py - c[1])) / det
            l2 = ((c[1] - a[1]) * (px - c[0]) + (a[0] - c[0]) * (py - c[1])) / det
            l3 = 1 - l1 - l2
            dentro = (l1 >= -1e-6) & (l2 >= -1e-6) & (l3 >= -1e-6)
            if not dentro.any():
                continue
            z = l1 * a[2] + l2 * b[2] + l3 * c[2]
            u = l1 * ua[0] + l2 * ub[0] + l3 * uc[0]
            v = l1 * ua[1] + l2 * ub[1] + l3 * uc[1]
            if not repete:
                # o ponto bem na borda do polígono cai no texel de fora da região da face (a prévia desenhava uma linha fina
                # da peça vizinha da textura; 08/10/2026, M4A2a): fica dentro da região
                u = np.clip(u, UV[:, 0].min(), UV[:, 0].max() - 1e-3)
                v = np.clip(v, UV[:, 1].min(), UV[:, 1].max() - 1e-3)
            if repete:
                ui = np.floor(u).astype(int) % tw
                vi = np.floor(v).astype(int) % th
            else:
                ui = np.clip(np.floor(u).astype(int), 0, tw - 1)
                vi = np.clip(np.floor(v).astype(int), 0, th - 1)
            texel = tex[vi, ui]
            opaco = texel[..., 3] > 25
            sub = zbuf[y0:y1 + 1, x0:x1 + 1]
            vence = dentro & opaco & (z < sub - 1e-6)
            if not vence.any():
                continue
            sub[vence] = z[vence]
            alvo = img[y0:y1 + 1, x0:x1 + 1]
            alvo[vence] = texel[..., :3][vence] * LUZ.get(face, 0.8)
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8))


def camada_da_ferrugem(ferr, ferrugem, destroco=None, queimado=None):
    """A camada da ferrugem que o CarroRenderer desenha: a 1, a 2 ou a 3; nos aviões (⛑ 08/10/2026, o desgaste refeito), a 4 (o
    destroço) é o <tipo>_ferrugem_4.png em meia resolução (cada texel cobre 2 x 2), tingido com a tinta da ferrugem, e a 5 (o
    queimado) é o <tipo>_ferrugem_5.png em um quarto (cada texel cobre 4 x 4: a fuligem com a regra dela, a revisão do desgaste),
    tingido com a da fuligem (lab/veiculos/_aviao.py: TINTA_DO_DESTROCO e TINTA_DO_QUEIMADO; o PinturasDeAviao.tinta). Sem a 5, o
    queimado cai na 4 tingida com a fuligem (o CarroRenderer faz o mesmo)."""
    if ferrugem <= 0:
        return None
    if ferrugem >= 4 and (destroco is not None or queimado is not None):
        sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "veiculos"))
        import _aviao as av
        tinta = np.array(av.TINTA_DO_QUEIMADO if ferrugem >= 5 else av.TINTA_DO_DESTROCO, float) / 255.0
        camada, fator = (queimado, av.FULIGEM_FATOR) if ferrugem >= 5 and queimado is not None else (destroco, 2)
        if camada is None:
            return ferr[2]
        cheia = np.repeat(np.repeat(camada, fator, axis=0), fator, axis=1).astype(float)
        cheia[..., :3] *= tinta
        alto, largo = ferr[0].shape[:2]
        saida = np.zeros((alto, largo, 4), float)
        saida[:cheia.shape[0], :cheia.shape[1]] = cheia[:alto, :largo]
        return saida
    return ferr[min(3, ferrugem) - 1]


def textura_composta(base, det, ferr, cor, vidro, ferrugem, base2=None, cor2=None, destroco=None, queimado=None):
    """As passadas do CarroRenderer numa textura só: a pintura tingida com a cor, a pintura 2 tingida com a cor 2
    (se o modelo tem), os detalhes do vidro e a ferrugem (camada_da_ferrugem: a 4 dos aviões pelo 'destroco', a 5 pelo
    'queimado')."""
    t = base.astype(float).copy()
    t[..., :3] *= np.array(cor, float) / 255.0
    if base2 is not None:
        b2 = base2.astype(float)
        b2[..., :3] *= np.array(cor2 or cor, float) / 255.0
        a = b2[..., 3:4] > 0
        t[..., :3] = np.where(a, b2[..., :3], t[..., :3])
        t[..., 3:4] = np.maximum(t[..., 3:4], b2[..., 3:4])
    camada = camada_da_ferrugem(ferr, ferrugem, destroco, queimado)
    for camada in [det[vidro]] + ([camada] if camada is not None else []):
        a = camada[..., 3:4] > 0
        t[..., :3] = np.where(a, camada[..., :3], t[..., :3])
        t[..., 3:4] = np.maximum(t[..., 3:4], camada[..., 3:4])
    return t


# o quanto a folha da porta dobrável gira aberta (radianos): o TipoDeCarro.FOLHA_ABERTA do jogo
FOLHA_ABERTA = 1.45


def no_grupo(m, c, grupo):
    """O cubo está no grupo (ou num filho dele: a forma amassada, a sub-parte do cubo girado)?"""
    g = c["grupo"]
    while g is not None:
        if g == grupo:
            return True
        g = m.pais.get(g, "carro" if g != "carro" else None)
    return False


def giro_da_folha(m, folha):
    """O yRot (radianos, no modelo) da folha aberta da porta dobrável (o ônibus: porta_*_f0, _f1): o que leva a ponta
    da folha para dentro do veículo. No modelo, o ponto a dz da dobradiça vai para x = -dz·sen(yRot) no gerador (o X
    invertido: lição o-modelo-invertido-inverte-a-rotacao); a prévia tira o sinal da geometria (a ponta vai para o
    lado contrário ao da dobradiça), e o CarrosTest confere o do jogo (TipoDeCarro.giroDaFolha) do mesmo jeito."""
    px, _, pz = m.grupos[folha]
    zs = [z for c in m.cubos if no_grupo(m, c, folha) for z in (c["de"][2], c["ate"][2])]
    dz = max(zs, key=lambda z: abs(z - pz)) - pz
    return FOLHA_ABERTA if dz * px > 0 else -FOLHA_ABERTA


def pose_das_portas(m, meta, aberta):
    """As rotações (radianos, no espaço do modelo, como o CarroRenderer põe) da porta aberta: 'esquerda', 'direita' ou
    'malas'. A porta de duas folhas (o ônibus) não gira: as folhas dobram para dentro."""
    rot = {}
    porta = {"esquerda": "porta_esquerda", "direita": "porta_direita"}.get(aberta)
    abertura = meta.get("abertura", getattr(m, "abertura", 1.2))
    if porta and f"{porta}_f0" in m.grupos:
        for k in (0, 1):
            rot[f"{porta}_f{k}"] = (0, giro_da_folha(m, f"{porta}_f{k}"), 0)
    elif aberta == "esquerda":
        rot["porta_esquerda"] = (0, 1.1, 0)
    elif aberta == "direita":
        rot["porta_direita"] = (0, -1.1, 0)
    elif aberta == "malas":
        # a porta de trás da ambulância e a do baú abrem de lado (em Y), como o CarroRenderer
        rot["porta_malas"] = (0, abertura, 0) if meta.get("tampaDeLado") else (abertura, 0, 0)
    return rot


def subpartes(m):
    """O cubo girado vira uma sub-parte, com o pivô dele (como o ModeloDoCarro faz)."""
    for c in m.cubos:
        if "rot" in c:
            sub = c["nome"] + "_r"
            m.grupos[sub] = tuple(c["pivo"])
            m.pais[sub] = c["grupo"]
            m.rotacoes[sub] = tuple(c["rot"])
            c["grupo"] = sub


def esconder_formas(m, pose, formas, pedidos="todos"):
    """Esconde as formas dos amassados que não são as pedidas (a normal nas outras zonas), os grupos escondidos de saída
    (menos os aros, que a pose decide) e os acessórios que não foram pedidos."""
    for g in m.grupos:
        if "__" in g and not g.endswith("_r") and not g.endswith("__b9"):
            zona, i = g.split("__")[1].rsplit("_", 1)
            if int(i) != formas.get(zona, 0):
                pose["ocultos"].append(g)
        elif g in getattr(m, "ocultos_padrao", ()) and g != "aros":
            pose["ocultos"].append(g)
    for g in m.grupos:
        # as formas amassadas de um acessório ("extra_porta_e0__lado_e_1": as folhas do vagão do metrô) vão com ele (o pai)
        # (a base 9, a frente 3C: o "extra_<nome>__b9", a parte do acessório que sobe com o basculante, vai com o nome dele)
        if g.startswith("extra_") and ("__" not in g or g.endswith("__b9")):
            if pedidos == "nenhum" or (pedidos != "todos" and g[6:].split("__")[0] not in pedidos.split(",")):
                pose["ocultos"].append(g)


def mecanismo(m, meta, pose, aberta):
    """As peças que se mexem (a conta do CarroRenderer com o "mecanismo" da ficha, M4A1b): o giro dos truques (graus, yRot no
    modelo) e os que faltam, a porta que corre (corre px para trás, +z), o garfo da empilhadeira (px para cima) e a lança do
    reach stacker (graus a mais na subida da ponta; a garra gira o contrário e fica de nível)."""
    giros = [float(g) for g in arg("truques", "").split(",") if g]
    for k, giro in enumerate(giros):
        pose["rotacoes"][f"truque_{k}"] = (0, math.radians(giro), 0)
    for k in filter(None, arg("soltos", "").split(",")):
        pose["ocultos"].append(f"truque_{k}")
    corre = meta.get("corre", 0)
    porta = {"esquerda": "porta_esquerda", "direita": "porta_direita"}.get(aberta)
    if corre and porta:
        pose["rotacoes"].pop(porta, None)
        pose.setdefault("desloc", {})[porta] = (0, 0, corre * float(arg("corrida", "1")))
    if "garfo_de_carga" in m.grupos:
        # o da empilhadeira (o "garfo" da moto e da bicicleta é o da roda da frente, que não se mexe)
        pose.setdefault("desloc", {})["garfo_de_carga"] = (0, float(arg("garfo", "0")), 0)
    if "lanca" in m.grupos:
        d = math.radians(float(arg("lanca", "0")))
        r = m.rotacoes.get("lanca", (0, 0, 0))
        pose["rotacoes"]["lanca"] = (-math.radians(r[0]) - d, -math.radians(r[1]), math.radians(r[2]))
        if "spreader" in m.grupos:
            r = m.rotacoes.get("spreader", (0, 0, 0))
            pose["rotacoes"]["spreader"] = (-math.radians(r[0]) + d, -math.radians(r[1]), math.radians(r[2]))
    # a base 9 (a frente 3C, 31/10/2026; Mecanismo.Base9 e o CarroRenderer): --casa G e --articulacao A em yRot (+), --juntas L,B,C, --torre T e
    # --basculada B em xRot (-), por cima da rotação do arquivo; --faltas 0,1 esconde os "falta_k"
    def girar(grupo, dx=0.0, dy=0.0):
        r = m.rotacoes.get(grupo, (0, 0, 0))
        pose["rotacoes"][grupo] = (-math.radians(r[0]) - math.radians(dx), -math.radians(r[1]) + math.radians(dy), math.radians(r[2]))
    if "casa" in m.grupos:
        girar("casa", dy=float(arg("casa", "0")))
    if "articulada" in m.grupos:
        girar("articulada", dy=float(arg("articulacao", "0")))
    juntas = [float(j) for j in arg("juntas", "0,0,0").split(",")] + [0, 0, 0]
    for k, g in enumerate(("junta_lanca", "junta_braco", "junta_cacamba")):
        if g in m.grupos:
            girar(g, dx=juntas[k])
    if "torre" in m.grupos:
        girar("torre", dx=float(arg("torre", "0")))
    if "basculante" in m.grupos:
        girar("basculante", dx=float(arg("basculada", "0")))
    for k in filter(None, arg("faltas", "").split(",")):
        pose["ocultos"].append(f"falta_{k}")
    # a extensão da escada (a frente 4C, 05/11/2026: o auto-escada; Mecanismo.Base9.extensao): --extensao PX, cada lance um terço para a frente
    ext = float(arg("extensao", "0"))
    for k in (1, 2, 3):
        if f"lance_{k}" in m.grupos and ext:
            pose.setdefault("desloc", {})[f"lance_{k}"] = (0, 0, -ext / 3)


def _textura_de(nome):
    caminho = os.path.join(gc.RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas", "textures", "block", nome)
    return np.array(Image.open(caminho).convert("RGBA"), float)


def caixa_repetida(de, ate, tex):
    """Os polígonos de uma caixa do mundo (a via) com a textura repetida a cada 16 px: o u e o v são as coordenadas do
    mundo (em cima: x e z; dos lados: z ou x e -y)."""
    x0, y0, z0 = de
    x1, y1, z1 = ate
    faces = {
        "c": ([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], lambda p: (p[0], p[2])),
        "b": ([(x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1)], lambda p: (p[0], p[2])),
        "o": ([(x0, y0, z0), (x0, y1, z0), (x0, y1, z1), (x0, y0, z1)], lambda p: (p[2], -p[1])),
        "l": ([(x1, y0, z0), (x1, y1, z0), (x1, y1, z1), (x1, y0, z1)], lambda p: (p[2], -p[1])),
        "n": ([(x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)], lambda p: (p[0], -p[1])),
        "s": ([(x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)], lambda p: (p[0], -p[1])),
    }
    return [(face, [np.array(p, float) for p in pts], [uv(p) for p in pts], tex, True) for face, (pts, uv) in faces.items()]


def via(z0, z1, y_topo=0.0):
    """Um pedaço da via de 3 blocos (M4A1a, a bitola larga): o lastro de 48 px, os dormentes de 40 px (1 px acima do lastro)
    e os dois trilhos a MEIA_BITOLA do eixo, com o topo em y_topo (o chão dos veículos de trilho)."""
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "veiculos"))
    import _trem as tr
    lastro, dormente, trilho = _textura_de("lastro.png"), _textura_de("dormente_madeira.png"), _textura_de("trilho.png")
    topo_lastro = y_topo - 3
    polis = caixa_repetida((-24, topo_lastro - 12, z0), (24, topo_lastro, z1), lastro)
    z = z0 + 2
    while z + 4 <= z1:
        polis += caixa_repetida((-20, topo_lastro, z), (20, topo_lastro + 1, z + 4), dormente)
        z += 9
    for s in (-1, 1):
        polis += caixa_repetida((s * tr.MEIA_BITOLA - 1, topo_lastro + 1, z0), (s * tr.MEIA_BITOLA + 1, y_topo, z1), trilho)
    return polis


def hatch_do_lado(dx, dy, dz):
    """O hatch (vermelho desbotado, de rodas) ao lado, para a escala: os polígonos dele com a textura dele."""
    mh = gc.gerar("hatch")
    subpartes(mh)
    b, dt, fe = mh.texturas
    pose = {"ocultos": ["aros"], "rotacoes": {}}
    esconder_formas(mh, pose, {}, "nenhum")
    tex = textura_composta(b, dt, fe, (142, 64, 52), "trincado", 2, getattr(mh, "pintura2", None))
    desl = np.array([dx, dy, dz], float)
    return [(f, [p + desl for p in pts], uvs, tex, False) for f, pts, uvs in montar(mh, pose)]


# ------------------------------------------------------------------------------------------- o avião montado (M4A2a)


def _vista_livre(azimute, elevacao):
    """Uma vista de qualquer lado (graus: o azimute a partir do lado esquerdo, para a frente; a elevação; negativa olha de
    baixo)."""
    return vista_obliqua(azimute, elevacao)


def montado(familia):
    """O AVIÃO MONTADO (M4A2a; python lab/previa_carros.py --montado jato_medio): as seções da família (lab/veiculos/_aviao.py,
    secoes) postas no espaço do avião como o jogo põe (o Montagem.java: o meio de cada seção em o, a rolagem a mais do diedro e
    do lado direito, que é o esquerdo girado 180 graus), com a pintura (--cor, --cor2), a variante da pintura 2 do casco
    (--faixa 0..3), a da deriva (--cauda 0..6), a da nacele (--nacele 0..1), os tonéis (--toneis 1..3), a ponta curva (--ponta
    0|1), o vidro e a ferrugem (--ferrugem 0..5: de 1 a 3 o parado, 4 o destroço, 5 o queimado, com as cores desbotadas pelo
    calor: _aviao.queimada). As vistas: o lado esquerdo, o 3/4 da frente, o 3/4 de trás, de cima, de frente e de baixo.
    ⛑ 08/10/2026: o --casco degraus saiu com o tonel em degraus (o dono escolheu as placas)."""
    sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "veiculos"))
    import _aviao as av
    if familia != av.FAMILIA:
        raise SystemExit(f"família desconhecida: {familia}")
    n = int(arg("toneis", "2"))
    ponta = arg("ponta", "1") == "1"
    vidro = arg("vidro", "inteiro")
    ferrugem = int(arg("ferrugem", "1"))
    escala = float(arg("escala", "1.5"))
    cor = tuple(int(arg("cor", "D8D6CE")[i:i + 2], 16) for i in (0, 2, 4))
    cor2 = tuple(int(arg("cor2", "3F5C80")[i:i + 2], 16) for i in (0, 2, 4))
    cor_asa = tuple(int(arg("cor_asa", "A9ABAD")[i:i + 2], 16) for i in (0, 2, 4))
    variantes = {"casco": int(arg("faixa", "1")), "deriva": int(arg("cauda", "3")), "motor": int(arg("nacele", "1"))}
    if ferrugem >= 5:
        # o queimado: as cores desbotadas pelo calor (o PinturasDeAviao.queimada)
        cor, cor2, cor_asa = av.queimada(cor), av.queimada(cor2), av.queimada(cor_asa)
    cache = {}
    polis = []
    lista = av.secoes(n)
    fuselagem = [s for s in lista if s[0] in ("NARIZ", "TONEL", "TONEL_ASA", "CAUDA")]
    j_tonel = 0
    so = [v for v in arg("so", "").split(",") if v]
    for i, (papel, tipo, x, y, z, rol, lado, viravel) in enumerate(lista):
        if so and papel not in so:
            continue
        if tipo == "TONEL":
            tipo = "AVIAO_JM_TONEL_A" if j_tonel % 2 == 0 else "AVIAO_JM_TONEL_B"
            j_tonel += 1
        nome = tipo.lower()
        if nome not in cache:
            mm = gc.gerar(nome)
            subpartes(mm)
            cache[nome] = mm
        m = cache[nome]
        base, det, ferr = m.texturas
        # os acessórios de cada seção: a cinta de trás de cada junta (a da seção da frente), o trem, a ponta curva e as
        # carenagens pelo lado (a direita é a esquerda girada: o "_cima" fica embaixo)
        ligar = set()
        if papel in ("NARIZ", "TONEL", "TONEL_ASA") and (papel, tipo) != fuselagem[-1][:2]:
            ligar.add("cinta_tras")
        ligar |= {"trem", "trem_e", "trem_d"}
        if lado != 0:
            ligar.add("carenagens_baixo" if lado < 0 else "carenagens_cima")
            if ponta:
                ligar.add("ponta_curva_cima" if lado < 0 else "ponta_curva_baixo")
        pose = {"ocultos": [], "rotacoes": {}}
        esconder_formas(m, pose, {}, ",".join(sorted(ligar)) or "nenhum")
        pose["ocultos"] += ["aros", "aros_n", "aros_e", "aros_d", "vidro_trincado" if vidro != "trincado" else "vidro_inteiro"]
        if vidro == "sem":
            pose["ocultos"] += ["vidro_inteiro", "vidro_trincado"]
        k = variantes["deriva"] if papel == "DERIVA" else variantes["motor"] if papel == "MOTOR" else variantes["casco"]
        vs = getattr(m, "pintura2_variantes", [])
        base2 = vs[k - 1] if 0 < k <= len(vs) else None
        c1 = cor_asa if papel in ("ASA_INT", "ASA_EXT", "PROFUNDOR") else cor
        tex = textura_composta(base, det, ferr, c1, "inteiro", ferrugem, base2, cor2, getattr(m, "ferrugem_destroco", None),
                               getattr(m, "ferrugem_queimado", None))
        Rr = rot_z(math.radians(-rol))
        desl = np.array([x, y, z], float)
        # a luz da prévia é pelo nome da face: na seção virada (o lado direito da asa, girado 180 graus) o cima é o baixo
        troca = {"c": "b", "b": "c", "l": "o", "o": "l"} if abs(rol) > 90 else {}
        esc = getattr(m, "escala", 1)
        for face, pts, uvs in montar(m, pose):
            # a peça em meia escala (as asas, o profundor, a deriva) o jogo desenha x2 (TipoDeCarro.escala)
            mundo = [Rr @ (p * esc) + desl for p in pts]
            polis.append((troca.get(face, face), mundo, uvs, tex, False))
    # o chão (uma linha de referência) e a escada do pátio na porta 1E, para a escala
    nome_da_ferrugem = {0: "nenhuma", 1: "pouca", 2: "média", 3: "muita", 4: "o destroço", 5: "o queimado"}.get(ferrugem, str(ferrugem))
    titulo = (f"{familia}: {n} tonéis, ponta curva {'sim' if ponta else 'não'}, vidro {vidro}, ferrugem {ferrugem} ({nome_da_ferrugem}),"
              f" faixa {variantes['casco']}, cauda {variantes['deriva']}")
    nomes = [("lado esquerdo", VISTAS["lado esquerdo"]), ("3/4 da frente", _vista_livre(35, 22)), ("3/4 de trás", _vista_livre(150, 25)),
             ("cima", VISTAS["cima"]), ("frente", VISTAS["frente"]), ("de baixo", _vista_livre(60, -30))]
    imagens = []
    for nome_v, v in nomes:
        VISTAS["_tmp"] = v
        imagens.append((nome_v, desenhar(polis, None, "_tmp", escala)))
    margem = 10
    largura = margem + max(im.width for _, im in imagens[:3]) + margem + max(im.width for _, im in imagens[3:]) + margem
    col1 = 34 + sum(im.height + 14 + margem for _, im in imagens[:3])
    col2 = 34 + sum(im.height + 14 + margem for _, im in imagens[3:])
    folha = Image.new("RGB", (largura, max(col1, col2)), (200, 198, 192))
    d = ImageDraw.Draw(folha)
    d.text((margem, 4), titulo, fill=(20, 20, 20))
    x0 = margem
    for coluna in (imagens[:3], imagens[3:]):
        y = 34
        for nome_v, im in coluna:
            d.text((x0, y - 14), nome_v, fill=(20, 20, 20))
            folha.paste(im, (x0, y))
            y += im.height + 14 + margem
        x0 += max(im.width for _, im in coluna) + margem
    destino = arg("saida", os.path.join(os.environ.get("TEMP", "."), f"previa_{familia}_montado.png"))
    folha.save(destino)
    print("prévia:", destino, folha.size)


def main():
    if "--montado" in sys.argv:
        montado(arg("montado", "jato_medio"))
        return
    if len(sys.argv) < 2 or sys.argv[1].startswith("--"):
        print(__doc__)
        sys.exit(1)
    nome = sys.argv[1]
    m = gc.gerar(nome)
    base, det, ferr = m.texturas
    meta = gc.METAS.get(nome, {})
    subpartes(m)
    # as formas pedidas de cada zona (--amassado frente=2,teto=1); as outras zonas, a normal
    formas = {}
    for par in filter(None, arg("amassado", "").split(",")):
        zona, forma = par.split("=")
        formas[zona] = int(forma)
    cor_hex = arg("cor", "A8AAAC")
    cor = tuple(int(cor_hex[i:i + 2], 16) for i in (0, 2, 4))
    cor2_hex = arg("cor2", "D8D2C0")
    cor2 = tuple(int(cor2_hex[i:i + 2], 16) for i in (0, 2, 4))
    # os acessórios (os grupos extra_*): todos, nenhum, ou os nomes pedidos (--extras giroflex,escada)
    pedidos = arg("extras", "todos")
    vidro = arg("vidro", "inteiro")
    ferrugem = int(arg("ferrugem", "1"))
    rodas = int(arg("rodas", "0"))
    aberta = arg("aberta", "")
    escala = int(arg("escala", "6"))
    pose = {"ocultos": [], "rotacoes": {}}
    pose["ocultos"] += ["aros"] if rodas != 1 else ["rodas"]
    if rodas == 2:
        pose["ocultos"] += ["rodas", "aros"]
    pose["rotacoes"].update(pose_das_portas(m, meta, aberta))
    esconder_formas(m, pose, formas, pedidos)
    mecanismo(m, meta, pose, aberta)
    pintura2 = getattr(m, "pintura2", None)
    camuflagem = int(arg("camuflagem", "0"))
    if getattr(m, "pintura2_variantes", None) is not None and not getattr(m, "aviao", False):
        # os militares (M4A4): a camuflagem é a variante k da pintura 2 (--camuflagem K; 0, a pintura lisa)
        vs = m.pintura2_variantes
        pintura2 = vs[camuflagem - 1] if 0 < camuflagem <= len(vs) else None
    textura = textura_composta(base, det, ferr, cor, vidro, ferrugem, pintura2, cor2, getattr(m, "ferrugem_destroco", None),
                               getattr(m, "ferrugem_queimado", None))
    polis = montar(m, pose)
    titulo = (f"{nome}: cor {cor_hex}, vidro {vidro}, ferrugem {ferrugem}, rodas {rodas}, aberta {aberta or '-'}"
              f"{', amassado ' + arg('amassado', '') if formas else ''}  ({len(m.cubos)} cubos, textura {m.lado}x{m.altura_textura})")
    destino = arg("saida", os.path.join(os.environ.get("TEMP", "."), f"previa_{nome}.png"))
    if arg("folha", "") == "trem":
        folha_do_trem(m, meta, polis, textura, escala, titulo, destino)
        return
    nomes = ("lado esquerdo", "lado direito", "frente", "cima", "trás")
    vistas = [desenhar(polis, textura, v, escala) for v in nomes]
    margem = 10
    lado, direito, frente, cima, tras = vistas
    topo = 34
    linha2 = topo + lado.height + margem + 14
    linha3 = linha2 + direito.height + margem + 14
    esquerda_larg = max(lado.width, direito.width, frente.width + margem + tras.width)
    largura = margem + esquerda_larg + margem + cima.width + margem
    altura = max(linha3 + max(frente.height, tras.height), topo + cima.height) + margem
    folha = Image.new("RGB", (largura, altura), (200, 198, 192))
    d = ImageDraw.Draw(folha)
    d.text((margem, 4), titulo, fill=(20, 20, 20))
    posicoes = [(margem, topo), (margem, linha2), (margem, linha3), (margem + esquerda_larg + margem, topo),
                (margem + frente.width + margem, linha3)]
    for (px, py), img, nome_vista in zip(posicoes, vistas, nomes):
        d.text((px, py - 14), nome_vista, fill=(20, 20, 20))
        folha.paste(img, (px, py))
    folha.save(destino)
    print("prévia:", destino, folha.size)


def folha_do_trem(m, meta, polis, textura, escala, titulo, destino):
    """A folha dos trens (M4A1b): o lado esquerdo, o 3/4 e de cima; com --trilho, na via (os de trilho: o chão do modelo é
    o topo do trilho; os outros, no chão do lado dela); com --hatch, o hatch ao lado, para a escala (no topo do lastro)."""
    zs = [p[2] for _, pts, _ in polis for p in pts]
    xs = [p[0] for _, pts, _ in polis for p in pts]
    de_trilho = "truque_0" in m.grupos or "passo" in meta
    extras = []
    if "--trilho" in sys.argv and de_trilho:
        extras += via(min(zs) - 24, max(zs) + 24)
    if "--hatch" in sys.argv:
        extras += hatch_do_lado(min(xs) - 30, -3.0 if de_trilho else 0.0, min(zs) - 34)
    todos = polis + extras
    margem = 10
    vistas = [(v, desenhar(todos, textura, v, escala)) for v in ("lado esquerdo", "3/4", "cima")]
    largura = margem + max(img.width for _, img in vistas) + margem
    altura = 34 + sum(img.height + 14 + margem for _, img in vistas)
    folha = Image.new("RGB", (largura, altura), (200, 198, 192))
    d = ImageDraw.Draw(folha)
    d.text((margem, 4), titulo, fill=(20, 20, 20))
    y = 34
    for nome_vista, img in vistas:
        d.text((margem, y - 14), nome_vista, fill=(20, 20, 20))
        folha.paste(img, (margem, y))
        y += img.height + 14 + margem
    folha.save(destino)
    print("prévia:", destino, folha.size)


if __name__ == "__main__":
    main()
