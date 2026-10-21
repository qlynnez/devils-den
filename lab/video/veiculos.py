# -*- coding: utf-8 -*-
"""Os VEÍCULOS do mundo salvo para o importador (lab/video/mundo.py), como o jogo os desenha (17/10/2026).

Cada veículo é um bloco com ficha (o CarroBlockEntity): o tipo, o deslocamento, o rumo, a inclinação, a rolagem, a cor e a cor 2,
a ferrugem, o vidro, as rodas, a porta aberta e a que falta, os amassados e os acessórios. A conta é a do mod Carros, lida do
código dele:
- o modelo: o .bbmodel do tipo, montado como o ModeloDoCarro (cada grupo uma parte com o pivô no "origin", X e Y trocados, o cubo
  girado vira sub-parte "<cubo>_r"); os polígonos de cada cubo saem da lab/previa_carros.py (poligonos_do_cubo, a conta do
  ModelPart.Cube conferida nas fotos);
- o que aparece: o CarroRenderer (a forma de cada zona amassada, os acessórios pelos bits, as rodas ou os aros, o vidro inteiro ou
  o trincado do avião, as portas abertas e a que falta, o porta-malas, as folhas da porta do ônibus, as peças que se mexem);
- a pose: a Postura (o rumo, a inclinação, o assento pela seção do TipoDeCarro e a rolagem; a seção de avião não assenta), a
  escala dos tipos em meia escala e a escala (-1, -1, 1);
- a textura: as passadas do CarroRenderer numa só (lab/previa_carros.py, textura_composta), com as propriedades de cada texel
  (a pintura brilha, a ferrugem é áspera, o vidro reflete).
As fichas de cada tipo (a largura, o perfil, os acessórios, a escala, a abertura) são lidas do TipoDeCarro.java.
"""
import json
import math
import os
import re
import sys

import numpy as np
from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
LAB = os.path.dirname(AQUI)
RAIZ = os.path.dirname(LAB)
sys.path.insert(0, LAB)
import previa_carros as pc  # noqa: E402

CARROS = os.path.join(RAIZ, "mods", "carros", "src", "main")
JAVA = os.path.join(CARROS, "java", "com", "devilsden", "carros", "TipoDeCarro.java")
MODELOS = os.path.join(CARROS, "resources", "assets", "devilsden_carros", "models", "carro")
TEXTURAS = os.path.join(CARROS, "resources", "assets", "devilsden_carros", "textures", "carro")
ZONAS = ["frente", "traseira", "teto", "lado_e", "lado_d"]
FOLHA_ABERTA = 1.45
BIT_DA_PINTURA2 = 24
LETRA = {"up": "c", "down": "b", "north": "n", "south": "s", "east": "l", "west": "o"}


# ------------------------------------------------------------------------------------------- as fichas (TipoDeCarro.java)
def _ints(texto):
    return [[int(v) for v in re.findall(r"-?\d+", g)] for g in re.findall(r"\{([-\d,\s]+)\}", texto)]


def fichas():
    fonte = open(JAVA, encoding="utf-8").read()
    corpo = fonte[fonte.index("public enum TipoDeCarro"):]
    corpo = corpo[:corpo.index(";\n")]
    inicios = [(m.start(), m.group(1)) for m in re.finditer(r"^\t([A-Z][A-Z0-9_]+)\(new Ficha\(", corpo, re.M)]
    saida = {}
    for i, (ini, nome) in enumerate(inicios):
        t = corpo[ini:inicios[i + 1][0] if i + 1 < len(inicios) else len(corpo)]
        m = re.search(r"new Ficha\(Categoria\.(\w+),\s*(\d+),\s*(\d+)\)", t)
        f = {"categoria": m.group(1), "comprimento": int(m.group(2)), "largura": int(m.group(3)), "afunda": 3, "semRodas": 3.0,
             "extras": [], "perfil": None, "secao": None, "escala": 1, "abertura": 0.0, "tampaDeLado": False,
             "portasADireita": ".portasADireita()" in t, "portasDobraveis": ".portasDobraveis()" in t, "corre": 0}
        if (x := re.search(r"\.afunda\((\d+)\)", t)):
            f["afunda"] = int(x.group(1))
        if (x := re.search(r"\.semRodas\(([-\d.]+)\)", t)):
            f["semRodas"] = float(x.group(1))
        if (x := re.search(r"\.extras\(new String\[\]\s*\{([^}]*)\}", t)):
            f["extras"] = re.findall(r'"([^"]+)"', x.group(1))
        if (x := re.search(r"\.perfil\(new int\[\]\[\]\s*\{(.*?)\}\)\)", t, re.S)):
            f["perfil"] = _ints(x.group(1) + "}")
        if (x := re.search(r"\.secao\(new double\[\]\[\]\s*\{(.*?)\}\)\)", t, re.S)):
            f["secao"] = [[float(v) for v in re.findall(r"-?\d+(?:\.\d+)?", g)] for g in re.findall(r"\{([-\d.,\s]+)\}", x.group(1) + "}")]
        if (x := re.search(r"\.escala\((\d+)\)", t)):
            f["escala"] = int(x.group(1))
        if (x := re.search(r"\.abertura\(([-\d.]+)F(?:,\s*(true|false))?\)", t)):
            f["abertura"] = float(x.group(1))
            f["tampaDeLado"] = x.group(2) == "true"
        if (x := re.search(r"\.corre\((\d+)\)", t)):
            f["corre"] = int(x.group(1))
        saida[nome.lower()] = f
    return saida


# ------------------------------------------------------------------------------------------- o modelo (ModeloDoCarro)
class Parte:
    def __init__(self, nome, origem, rot, pai):
        self.nome, self.origem, self.rot, self.pai = nome, np.array(origem, float), rot, pai
        self.filhos, self.cubos = [], []
        po = pai.origem if pai is not None else np.zeros(3)
        # a pose do arquivo (pixels; X e Y trocados): o offset e a rotação em radianos (xRot, yRot, zRot)
        self.off0 = np.array([-(self.origem[0] - po[0]), -(self.origem[1] - po[1]), self.origem[2] - po[2]], float)
        self.rot0 = (math.radians(-rot[0]), math.radians(-rot[1]), math.radians(rot[2]))


class Modelo:
    def __init__(self, tipo):
        caminho = os.path.join(MODELOS, tipo + ".bbmodel")
        j = json.load(open(caminho, encoding="utf-8"))
        self.tipo = tipo
        self.largura_tex, self.altura_tex = j["resolution"]["width"], j["resolution"]["height"]
        elementos = {e["uuid"]: e for e in j["elements"]}
        self.partes = {}
        self.raiz = Parte("__raiz__", (0, 0, 0), (0, 0, 0), None)
        for g in j["outliner"]:
            if isinstance(g, dict):
                self._grupo(g, self.raiz, elementos)

    def _grupo(self, g, pai, elementos):
        p = Parte(g["name"], g.get("origin", [0, 0, 0]), g.get("rotation") or [0, 0, 0], pai)
        pai.filhos.append(p)
        self.partes[p.nome] = p
        for filho in g.get("children", []):
            if isinstance(filho, str):
                e = elementos.get(filho)
                if e is None:
                    continue
                nulas = {LETRA[k] for k, v in e.get("faces", {}).items() if isinstance(v, dict) and "texture" in v and v["texture"] is None}
                rot = e.get("rotation") or [0, 0, 0]
                cubo = {"de": e["from"], "ate": e["to"], "uv": e["uv_offset"], "nulas": nulas}
                if any(abs(v) > 1e-4 for v in rot):
                    sub = Parte(e["name"] + "_r", e.get("origin", [0, 0, 0]), rot, p)
                    p.filhos.append(sub)
                    self.partes.setdefault(sub.nome, sub)
                    sub.cubos.append(cubo)
                else:
                    p.cubos.append(cubo)
            elif isinstance(filho, dict):
                self._grupo(filho, p, elementos)


_MODELOS = {}


def modelo(tipo):
    if tipo not in _MODELOS:
        _MODELOS[tipo] = Modelo(tipo)
    return _MODELOS[tipo]


def _rx(a):
    return pc.rot_x(a)


def _ry(a):
    return pc.rot_y(a)


def _rz(a):
    return pc.rot_z(a)


# ------------------------------------------------------------------------------------------- a pose (Postura)
def secao(f, rodas, amassado, extras):
    b = (1.5 if rodas == 1 else f["semRodas"] if rodas == 2 else 0.0) / 16.0
    if f["secao"]:
        return [[s[0] / 16.0, max(b, s[1] / 16.0)] for s in f["secao"]]
    w = f["largura"] / 32.0
    teto = (amassado >> (3 * 2)) & 7
    afunda = f["afunda"] if teto == 2 else 1 if teto in (3, 4) else 0
    alto = 0
    for trecho in f["perfil"] or []:
        if len(trecho) < 4 or (extras >> trecho[3] & 1) != 0:
            alto = max(alto, trecho[2] - afunda if len(trecho) < 4 else trecho[2])
    h = alto / 16.0
    return [[-w, b], [w, b], [w, h], [-w, h]]


def assento(f, rolagem, rodas, amassado, extras):
    r = math.radians(-rolagem)
    c, s = math.cos(r), math.sin(r)
    xs, ys = [], []
    for x, y in secao(f, rodas, amassado, extras):
        xs.append(x * c - y * s)
        ys.append(x * s + y * c)
    return -(min(xs) + max(xs)) / 2, -min(ys)


def matriz_da_postura(f, ficha):
    """A Postura.aplicar numa matriz 4x4 (blocos): Ry(180 - rumo) · Rx(inclinação) · T(assento) · Rz(-rolagem)."""
    M = np.eye(4)

    def gira(R):
        nonlocal M
        G = np.eye(4)
        G[:3, :3] = R
        M = M @ G

    gira(_ry(math.radians(180 - ficha["rumo"])))
    gira(_rx(math.radians(ficha["inclinacao"])))
    if f["categoria"] != "AVIAO":
        ax, ay = assento(f, ficha["rolagem"], ficha["rodas"], ficha["amassado"], ficha["extras"])
        T = np.eye(4)
        T[:3, 3] = (ax, ay, 0)
        M = M @ T
    gira(_rz(math.radians(-ficha["rolagem"])))
    return M


# ------------------------------------------------------------------------------------------- o que aparece (CarroRenderer)
def estado_das_partes(m, f, ficha):
    """As partes escondidas e as rotações/deslocamentos trocados, como o CarroRenderer põe."""
    oculto = set()
    rot = {}       # nome -> (xRot, yRot, zRot) inteira trocada
    desl = {}      # nome -> deslocamento a mais (pixels, no modelo)
    amassado, extras, rodas, vidro = ficha["amassado"], ficha["extras"], ficha["rodas"], ficha["vidro"]
    # a forma de cada zona
    padrao = re.compile(r"__(frente|traseira|teto|lado_e|lado_d)_(\d)$")
    formas = {}
    for nome in m.partes:
        x = padrao.search(nome)
        if x:
            formas.setdefault(x.group(1), set()).add(int(x.group(2)))
    for nome in m.partes:
        x = padrao.search(nome)
        if x:
            z = x.group(1)
            fz = (amassado >> (3 * ZONAS.index(z))) & 7
            if fz not in formas[z]:
                fz = 0
            if int(x.group(2)) != fz:
                oculto.add(nome)
    # os acessórios
    for i, e in enumerate(f["extras"]):
        if (extras >> i & 1) == 0:
            oculto.add("extra_" + e)
    # as rodas e os aros
    for nome in m.partes:
        if nome == "rodas" or nome.startswith("rodas_"):
            if rodas != 0:
                oculto.add(nome)
        elif nome == "aros" or nome.startswith("aros_"):
            if rodas != 1:
                oculto.add(nome)
    if "vidro_inteiro" in m.partes and vidro != 0:
        oculto.add("vidro_inteiro")
    if "vidro_trincado" in m.partes and vidro != 1:
        oculto.add("vidro_trincado")
    tem_portas = all(n in m.partes for n in ("porta_esquerda", "porta_direita", "porta_malas"))
    esquerda_travada = direita_embaixo = False
    if tem_portas:
        if ficha["porta_faltando"] == 0:
            oculto.add("porta_esquerda")
        if ficha["porta_faltando"] == 1:
            oculto.add("porta_direita")
        rol = ficha["rolagem"]
        direita_embaixo = 30 <= rol < 150
        esquerda_embaixo = -150 < rol <= -30
        abre_de_lado = 1.9 if 60 <= abs(rol) < 120 else 1.1
        esquerda_travada = direita_embaixo if f["portasADireita"] else esquerda_embaixo
        pe, pd = m.partes["porta_esquerda"], m.partes["porta_direita"]
        if f["portasDobraveis"]:
            rot["porta_esquerda"] = (pe.rot0[0], 0.0, pe.rot0[2])
            rot["porta_direita"] = (pd.rot0[0], 0.0, pd.rot0[2])
            for porta in range(2):
                abre = ficha["porta_aberta"] == porta and not (esquerda_travada if porta == 0 else direita_embaixo)
                for folha in range(2):
                    nome = ("porta_esquerda" if porta == 0 else "porta_direita") + f"_f{folha}"
                    if nome in m.partes:
                        p = m.partes[nome]
                        rot[nome] = (p.rot0[0], (FOLHA_ABERTA if folha == 0 else -FOLHA_ABERTA) if abre else 0.0, p.rot0[2])
        else:
            rot["porta_esquerda"] = (pe.rot0[0], abre_de_lado if ficha["porta_aberta"] == 0 and not esquerda_travada else 0.0, pe.rot0[2])
            rot["porta_direita"] = (pd.rot0[0], -abre_de_lado if ficha["porta_aberta"] == 1 and not direita_embaixo else 0.0, pd.rot0[2])
        malas = f["abertura"] if ficha["porta_aberta"] == 2 and abs(rol) < 30 else 0.0
        pm = m.partes["porta_malas"]
        rot["porta_malas"] = (0.0 if f["tampaDeLado"] else malas, malas if f["tampaDeLado"] else 0.0, pm.rot0[2])
    # as peças que se mexem (trens e máquinas)
    mec = ficha.get("mecanismo") or {}
    for k in range(2):
        nome = f"truque_{k}"
        if nome in m.partes:
            if (mec.get("soltos", 0) >> k & 1) != 0 or rodas == 2:
                oculto.add(nome)
            rot[nome] = (-math.radians(mec.get(f"inclina{k}", 0.0)), math.radians(mec.get(f"truque{k}", 0.0)), m.partes[nome].rot0[2])
    if f["corre"] > 0 and tem_portas:
        rot.pop("porta_esquerda", None)
        rot.pop("porta_direita", None)
        if ficha["porta_aberta"] == 0 and not esquerda_travada:
            desl["porta_esquerda"] = np.array([0, 0, f["corre"] * mec.get("corrida", 0.0)])
        if ficha["porta_aberta"] == 1 and not direita_embaixo:
            desl["porta_direita"] = np.array([0, 0, f["corre"] * mec.get("corrida", 0.0)])
    if "garfo_de_carga" in m.partes:
        desl["garfo_de_carga"] = np.array([0, -mec.get("garfo", 0.0), 0])
    if "lanca" in m.partes:
        sobe = math.radians(mec.get("lanca", 0.0))
        p = m.partes["lanca"]
        rot["lanca"] = (p.rot0[0] - sobe, p.rot0[1], p.rot0[2])
        if "spreader" in m.partes:
            q = m.partes["spreader"]
            rot["spreader"] = (q.rot0[0] + sobe, q.rot0[1], q.rot0[2])
    return oculto, rot, desl


def poligonos(m, oculto, rot, desl, marcas=None, poses=None):
    """Os polígonos do modelo (pixels, no espaço do gerador: depois da escala (-1, -1, 1)), com a face de cada um.
    marcas (21/10/2026, o Trailer 2): {nome da parte: rótulo}; cada polígono leva o rótulo da parte marcada de que descende (None no
    resto). poses: um dicionário que recebe {nome: (R, T)} de cada parte marcada (o giro e o pivô, antes da escala (-1, -1, 1))."""
    saida = []
    marcas = marcas or {}

    def desce(p, R, T, rotulo):
        if p.nome in oculto:
            return
        off = p.off0 + desl.get(p.nome, 0)
        T2 = T + R @ off
        rx, ry, rz = rot.get(p.nome, p.rot0)
        R2 = R @ (_rz(rz) @ _ry(ry) @ _rx(rx))
        if p.nome in marcas:
            rotulo = marcas[p.nome]
            if poses is not None:
                poses[p.nome] = (R2, T2)
        for c in p.cubos:
            for face, pts, uvs in pc.poligonos_do_cubo(c["de"], c["ate"], p.origem, *c["uv"]):
                if face in c["nulas"]:
                    continue
                mundo = [R2 @ q + T2 for q in pts]
                saida.append((face, [np.array([-q[0], -q[1], q[2]]) for q in mundo], uvs, rotulo))
        for filho in p.filhos:
            desce(filho, R2, T2, rotulo)

    for filho in m.raiz.filhos:
        desce(filho, np.eye(3), np.zeros(3), None)
    return saida


# ------------------------------------------------------------------------------------------- a textura (as passadas)
def _png(nome):
    p = os.path.join(TEXTURAS, nome + ".png")
    return np.array(Image.open(p).convert("RGBA"), float) if os.path.exists(p) else None


_TEX = {}


def texturas_do_tipo(tipo):
    if tipo not in _TEX:
        base = _png(f"{tipo}_pintura")
        p2 = _png(f"{tipo}_pintura2")
        unico = not os.path.exists(os.path.join(TEXTURAS, f"{tipo}_detalhes_trincado.png"))
        det = {v: _png(f"{tipo}_detalhes_{'inteiro' if unico else v}") for v in ("inteiro", "trincado", "sem")}
        ferr = [_png(f"{tipo}_ferrugem_{k}") for k in (1, 2, 3)]
        variantes = []
        k = 1
        while k <= 15 and os.path.exists(os.path.join(TEXTURAS, f"{tipo}_pintura2_{k}.png")):
            variantes.append(_png(f"{tipo}_pintura2_{k}"))
            k += 1
        _TEX[tipo] = {"base": base, "p2": p2, "det": det, "ferr": ferr, "variantes": variantes,
                      "destroco": _png(f"{tipo}_ferrugem_4"), "queimado": _png(f"{tipo}_ferrugem_5")}
    return _TEX[tipo]


def _rgb(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)


def textura_e_props(tipo, ficha):
    t = texturas_do_tipo(tipo)
    vidro = ["inteiro", "trincado", "sem"][max(0, min(2, ficha["vidro"]))]
    segunda = t["p2"]
    if t["variantes"]:
        k = (ficha["extras"] >> BIT_DA_PINTURA2) & 0xF
        segunda = t["variantes"][k - 1] if 0 < k <= len(t["variantes"]) else None
    cor2 = ficha["cor2"] if ficha["cor2"] >= 0 else 0xB0B2B0
    ferrugem = ficha["ferrugem"]
    tex = pc.textura_composta(t["base"], t["det"], t["ferr"], _rgb(ficha["cor"]), vidro, ferrugem, segunda, _rgb(cor2),
                              t["destroco"], t["queimado"])
    # as propriedades de cada texel: a camada que venceu (a pintura brilha; a ferrugem é áspera; o vidro reflete)
    h, w = tex.shape[:2]
    props = np.zeros((h, w, 4), np.uint8)
    props[..., 0] = int(0.34 * 255)
    props[..., 1] = int(0.20 * 255)
    det = t["det"][vidro]
    if det is not None:
        dmask = det[..., 3] > 0
        props[dmask, 0] = int(0.62 * 255)
        props[dmask, 1] = 0
        # o vidro dos detalhes: o texel azulado/acinzentado e liso; fica com reflexo de vidro (sem atravessar: o carro não tem
        # o interior desenhado)
        r, g, b = det[..., 0], det[..., 1], det[..., 2]
        vid = dmask & (b >= r) & (np.abs(r - g) < 40) & (det[..., 3] > 0)
        props[vid, 0] = int(0.07 * 255)
    camada = pc.camada_da_ferrugem(t["ferr"], ferrugem, t["destroco"], t["queimado"])
    if camada is not None:
        fm = camada[..., 3] > 0
        props[fm, 0] = int(0.92 * 255)
        props[fm, 1] = int(0.08 * 255)
    return np.clip(tex, 0, 255).astype(np.uint8), props


# ------------------------------------------------------------------------------------------- tudo junto
def ler_ficha(be):
    mec = be.get("mecanismo")
    return {"tipo": be.get("tipo", "hatch"), "x": be["x"], "y": be["y"], "z": be["z"], "dx": be.get("dx", 0.0), "dy": be.get("dy", 0.0),
            "dz": be.get("dz", 0.0), "rumo": be.get("rumo", 0.0), "inclinacao": be.get("inclinacao", 0.0), "rolagem": be.get("rolagem", 0.0),
            "cor": be.get("cor", 0xA8AAAC), "cor2": be.get("cor2", 0xB0B2B0) if "cor2" in be else -1, "ferrugem": be.get("ferrugem", 0),
            "vidro": be.get("vidro", 0), "rodas": be.get("rodas", 0), "porta_aberta": be.get("porta_aberta", -1),
            "porta_faltando": be.get("porta_faltando", -1), "amassado": be.get("amassado", 0), "extras": be.get("extras", 0),
            "mecanismo": mec}


# a ficha que abre cada parte que se separa (o porta_aberta do CarroRenderer: 0 a esquerda, 1 a direita, 2 o porta-malas)
ABRE = {"porta_esquerda": 0, "porta_direita": 1, "porta_malas": 2}
_F = np.diag([-1.0, -1.0, 1.0])


def eixo_e_angulo(D):
    """O eixo (unitário) e o ângulo (radianos) de uma matriz de giro 3 x 3."""
    c = max(-1.0, min(1.0, (np.trace(D) - 1) / 2))
    a = math.acos(c)
    if a < 1e-6:
        return [0.0, 1.0, 0.0], 0.0
    e = np.array([D[2, 1] - D[1, 2], D[0, 2] - D[2, 0], D[1, 0] - D[0, 1]]) / (2 * math.sin(a))
    return [float(v) for v in e / np.linalg.norm(e)], float(a)


def montar_veiculo(fichas_java, ficha, separar=None):
    """O veículo montado. separar (21/10/2026, o Trailer 2): {nome da parte: rótulo} das partes que saem como objetos à parte (a porta,
    o porta-malas): os polígonos levam o rótulo, e 'abre' diz, de cada uma, o pivô e o eixo (no mundo do jogo) e o ângulo do giro que
    a leva da pose do mundo à pose aberta do jogo (o mesmo CarroRenderer)."""
    tipo = ficha["tipo"].lower()
    f = fichas_java.get(tipo)
    if f is None or not os.path.exists(os.path.join(MODELOS, tipo + ".bbmodel")):
        return None
    m = modelo(tipo)
    oculto, rot, desl = estado_das_partes(m, f, ficha)
    poses = {}
    polis = poligonos(m, oculto, rot, desl, marcas=separar, poses=poses)
    if not polis:
        return None
    M = matriz_da_postura(f, ficha)
    esc = f["escala"] / 16.0
    base = np.array([ficha["x"] + ficha["dx"], ficha["y"] + ficha["dy"], ficha["z"] + ficha["dz"]], float)
    pts = np.array([[p for p in poli[1]] for poli in polis], float) * esc            # (Q, 4, 3) em blocos, no modelo
    pts = pts @ M[:3, :3].T + M[:3, 3] + base
    uv = np.array([poli[2] for poli in polis], float)                              # (Q, 4, 2) em pixels da textura
    tex, props = textura_e_props(tipo, ficha)
    abre = {}
    for nome, rotulo in (separar or {}).items():
        if nome not in poses:
            continue
        R1, T1 = poses[nome]
        aberta = dict(ficha, porta_aberta=ABRE.get(nome, -1))
        o2, r2, d2 = estado_das_partes(m, f, aberta)
        poses2 = {}
        poligonos(m, set(), r2, d2, marcas={nome: rotulo}, poses=poses2)
        R2 = poses2[nome][0]
        D = _F @ (R2 @ R1.T) @ _F                         # o giro no espaço do gerador (depois da escala (-1, -1, 1))
        M3 = M[:3, :3]
        Dw = M3 @ D @ M3.T
        pivo = M3 @ ((_F @ T1) * esc) + M[:3, 3] + base
        eixo, ang = eixo_e_angulo(Dw)
        abre[rotulo] = {"pivo": [float(v) for v in pivo], "eixo": eixo, "angulo": ang, "parte": nome}
    rotulos = [poli[3] for poli in polis]
    return {"pts": pts, "uv": uv, "tex": tex, "props": props, "tam": (m.largura_tex, m.altura_tex), "tipo": tipo,
            "rotulos": rotulos, "abre": abre}


def montar_todos(bes, separar=None):
    """Todos os veículos da área: as pontas (blocos), a UV no atlas dos veículos e o atlas (a textura e as propriedades).
    separar (21/10/2026): {(x, y, z) do bloco do veículo: {"partes": {nome: rótulo}, "fechar": bool}}; devolve também o rótulo de
    cada polígono ('rotulos', None no resto) e o giro de cada parte separada ('abre')."""
    import mundo as MU
    fj = fichas()
    feitos = []
    separar = separar or {}
    for be in bes:
        ficha = ler_ficha(be)
        pedido = separar.get((be["x"], be["y"], be["z"]))
        if pedido and pedido.get("fechar"):
            ficha["porta_aberta"] = -1
        v = montar_veiculo(fj, ficha, separar=pedido["partes"] if pedido else None)
        if v is not None:
            feitos.append(v)
    if not feitos:
        return {"pts": np.zeros((0, 4, 3)), "uv": np.zeros((0, 4, 2)), "atlas": np.zeros((16, 16, 4), np.uint8),
                "props": np.zeros((16, 16, 4), np.uint8), "rotulos": [], "abre": {}}
    # as texturas iguais (o mesmo tipo com a mesma ficha de pintura) entram uma vez só
    chaves, imagens, props, qual = {}, [], [], []
    for v in feitos:
        k = (v["tipo"], v["tex"].tobytes()[:0], hash(v["tex"].tobytes()))
        if k not in chaves:
            chaves[k] = len(imagens)
            imagens.append(v["tex"])
            props.append(v["props"])
        qual.append(chaves[k])
    atlas, lugares = MU.empacotar(imagens, borda=1, largura=4096)
    patlas = np.zeros_like(atlas)
    for i, (px, py, w, h) in enumerate(lugares):
        patlas[py - 1:py + h + 1, px - 1:px + w + 1] = np.pad(props[i], ((1, 1), (1, 1), (0, 0)), mode="edge")
    AH, AW = atlas.shape[:2]
    todos_pts, todos_uv = [], []
    for v, i in zip(feitos, qual):
        px, py, w, h = lugares[i]
        tw, th = v["tam"]
        # a UV do modelo vai de 0 ao tamanho do .bbmodel (o LayerDefinition): o PNG pode ser maior (escala) ou menor (o destroço
        # mora noutra camada); aqui a textura composta tem o tamanho da pintura
        u = np.clip(v["uv"][..., 0] / tw, 0.0005, 0.9995)
        vv = np.clip(v["uv"][..., 1] / th, 0.0005, 0.9995)
        au = (px + u * w) / AW
        av = 1.0 - (py + vv * h) / AH
        todos_pts.append(v["pts"])
        todos_uv.append(np.stack([au, av], -1))
    rotulos = [r for v in feitos for r in v["rotulos"]]
    abre = {k: x for v in feitos for k, x in v["abre"].items()}
    return {"pts": np.concatenate(todos_pts), "uv": np.concatenate(todos_uv), "atlas": atlas, "props": patlas, "rotulos": rotulos,
            "abre": abre}
