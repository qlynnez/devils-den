# -*- coding: utf-8 -*-
"""GERA OS BLOCOS MIÚDOS DOS DESTROÇOS (M4A2e2, 08/10/2026; mod Carros): as texturas (por código), os modelos de bloco, os blockstates,
os nomes (pt_br e en_us) e a tag da picareta dos dois blocos que o Avioes espalha em volta do avião partido e do destroçado (o plano do
M4A2, 4.3: "de 4 a 12 peças soltas e blocos miúdos" no D2, "de 30 a 90 blocos miúdos" no D3), por último no chunk (Estacionar):
- a MALA (o pedido do dono: as partes "espalhadas pelo ambiente"): a mala de mão de 0,7 x 0,45 x 0,25 m (11 x 7 x 4 px) deitada, de pé
  (no lado comprido) ou ABERTA (a tampa caída para trás e a roupa por dentro, um pano jogado do lado); as quatro cores desbotadas
  (o cinza, o preto, o azul e o vermelho: a "cor"), com a costura do zíper, as cantoneiras e a alça;
- a CHAPA RETORCIDA: um pedaço da chapa de alumínio do casco, DOBRADA (em V, a metade levantada), ENROLADA (a ponta virada para cima)
  ou RASGADA (deitada, com a ponta levantada); o alumínio à mostra ou a pintura branca suja (a "pintura").
Sem palavra, sem marca, sem etiqueta. Os blocos não têm item (como o CARRO e a PARTE: nascem com o mundo) e não soltam nada (o loot do
M4c); a chapa pede picareta, a mala sai com a mão. Os números são proposta do agente.

*** AS CONVENÇÕES ***
- A facing é para onde a frente do modelo (a north) olha; o blockstate gira y = 90 a cada quarto de volta (como o letreiro das Ruínas).
- A forma e a cor de cada bloco são propriedades (BlocoMiudo: FORMA de 0 a 2, COR de 0 a 3); o modelo de cada par é o filho do pai da
  forma, com a textura da cor.
- As texturas são 16 x 16 (uma por cor): a mala tem a face de cima em (0, 0)-(11, 7), o lado comprido em (0, 8)-(11, 12), o lado curto
  em (11, 8)-(15, 12) e o lado curto alto (a mala de pé) em (11, 0)-(15, 7); a roupa tem a dela.
- A rotação do elemento (o modelo de bloco): o ângulo negativo em x levanta a ponta de +z; o positivo em z levanta a de +x.
- A conferência do fim reprova o estado sem chave e o modelo ou a textura citada que não existe.

    python lab/gera_destrocos.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "carros", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_carros")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
TAG = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
NS = "devilsden_carros:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}

# as cores da mala (desbotadas: o sol de anos) e as pinturas da chapa (a ordem é a da propriedade COR do BlocoMiudo)
CORES_DA_MALA = (("cinza", (92, 94, 98)), ("preta", (46, 46, 48)), ("azul", (54, 80, 110)), ("vermelha", (122, 58, 52)))
FORMAS_DA_MALA = ("deitada", "de_pe", "aberta")
PINTURAS_DA_CHAPA = (("aluminio", None), ("branca", (206, 204, 196)))
FORMAS_DA_CHAPA = ("dobrada", "enrolada", "rasgada")
NOMES = {"mala": ("Mala abandonada", "Abandoned suitcase"), "chapa_retorcida": ("Chapa retorcida", "Twisted sheet metal")}
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def tex(nome):
    return NS + "block/" + nome


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(arr.astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


def rng(nome):
    return np.random.default_rng(zlib.crc32(("destrocos/" + nome).encode("utf-8")))


# ======================================================================================================== as texturas


def textura_da_mala(nome, cor):
    """A mala de uma cor: o couro sintético (o grão, o desbote em manchas, mais claro em cima), a costura do zíper em volta da face de
    cima, as cantoneiras escuras e o puído das quinas."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    grao = (r.random((16, 16)) - 0.5) * 14
    desbote = r.random((16, 16)) * 0.12
    for k in range(3):
        t[..., k] = np.clip(c[k] * (1.0 + desbote) + grao, 0, 255)
    t[..., 3] = 255
    escuro = np.clip(c * 0.55, 0, 255)
    # a face de cima (0..11 x 0..7): o zíper a 1 px da beira e as cantoneiras
    for x in range(1, 10):
        t[1, x, :3] = escuro
        t[5, x, :3] = escuro
    for y in range(1, 6):
        t[y, 1, :3] = escuro
        t[y, 9, :3] = escuro
    for (y, x) in ((0, 0), (0, 10), (6, 0), (6, 10)):
        t[y, x, :3] = (40, 38, 36)
    # o lado comprido (0..11 x 8..12) e o curto (11..15 x 8..12): a costura no meio da altura
    for x in range(0, 11):
        t[10, x, :3] = escuro
    for x in range(11, 15):
        t[10, x, :3] = escuro
    # o lado curto alto (a mala de pé: 11..15 x 0..7): a costura em pé
    for y in range(0, 7):
        t[y, 13, :3] = escuro
    # o puído (o couro gasto, mais claro) nas quinas
    for _ in range(10):
        y, x = int(r.integers(16)), int(r.integers(16))
        t[y, x, :3] = np.clip(t[y, x, :3] + 30, 0, 255)
    # a poeira em cima
    po = r.random((7, 11)) < 0.1
    t[0:7, 0:11, :3][po] = (150, 146, 138)
    return t


def textura_da_roupa():
    """A roupa jogada dentro da mala aberta: os panos de cores desbotadas, dobrados em faixas."""
    r = rng("roupa")
    t = np.zeros((16, 16, 4), float)
    cores = [(150, 140, 120), (90, 100, 120), (130, 80, 70), (170, 170, 160), (80, 90, 70)]
    y = 0
    while y < 16:
        h = int(r.integers(2, 5))
        cor = np.array(cores[int(r.integers(len(cores)))], float)
        for k in range(3):
            t[y:y + h, :, k] = np.clip(cor[k] + (r.random((min(h, 16 - y), 16)) - 0.5) * 18, 0, 255)
        y += h
    t[..., 3] = 255
    return t


def textura_da_chapa(nome, pintura):
    """A chapa: o alumínio à mostra (o cinza claro riscado, as manchas do óxido) ou a pintura branca suja por cima dele, descascada nas
    beiras; os rebites numa fileira e a beira rasgada mais escura."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    base = np.array((150, 150, 146), float)
    for k in range(3):
        t[..., k] = np.clip(base[k] + (r.random((16, 16)) - 0.5) * 16, 0, 255)
    t[..., 3] = 255
    for _ in range(6):
        y = int(r.integers(16))
        x0 = int(r.integers(10))
        t[y, x0:x0 + int(r.integers(3, 7)), :3] = (172, 172, 168)
    oxido = r.random((16, 16)) < 0.08
    t[oxido, :3] = (178, 178, 172)
    if pintura is not None:
        p = np.array(pintura, float)
        descascado = r.random((16, 16))
        borda = np.zeros((16, 16))
        borda[0, :] = borda[-1, :] = borda[:, 0] = borda[:, -1] = 0.5
        pinta = descascado > 0.12 + borda
        for k in range(3):
            t[..., k] = np.where(pinta, np.clip(p[k] * (0.9 + 0.1 * r.random((16, 16))), 0, 255), t[..., k])
        suja = r.random((16, 16)) < 0.12
        t[suja & pinta, :3] = (150, 144, 134)
    for x in range(2, 16, 4):
        t[3, x, :3] = (96, 96, 92)
    t[15, :, :3] = np.clip(t[15, :, :3] * 0.7, 0, 255)
    return t


# ========================================================================================================== os modelos


def caixa(de, ate, textura, uv=None, rot=None, faces=("north", "south", "east", "west", "up", "down")):
    """Um elemento; a UV de cada face: a dada ('uv': face -> [u0, v0, u1, v1]) ou a do tamanho dela (dentro do 0..16)."""
    e = {"from": list(de), "to": list(ate), "faces": {}}
    for f in faces:
        if uv and f in uv:
            u = uv[f]
        elif f in ("north", "south"):
            u = [de[0], 16 - ate[1], ate[0], 16 - de[1]]
        elif f in ("east", "west"):
            u = [de[2], 16 - ate[1], ate[2], 16 - de[1]]
        else:
            u = [de[0], de[2], ate[0], ate[2]]
        u = [round(min(16.0, max(0.0, v)), 3) for v in u]
        e["faces"][f] = {"uv": u, "texture": textura}
    if rot:
        e["rotation"] = rot
    return e


TOPO = [0, 0, 11, 7]
LADO_COMPRIDO = [0, 8, 11, 12]
LADO_CURTO = [11, 8, 15, 12]
LADO_CURTO_ALTO = [11, 0, 15, 7]


def mala_deitada():
    corpo = caixa((2.5, 0, 4.5), (13.5, 4, 11.5), "#mala", {"up": TOPO, "down": TOPO, "north": LADO_COMPRIDO, "south": LADO_COMPRIDO,
                                                            "east": LADO_CURTO, "west": LADO_CURTO})
    alca = caixa((6.5, 1.5, 3.7), (9.5, 2.5, 4.5), "#mala", {f: [0, 1, 1, 2] for f in ("north", "south", "east", "west", "up", "down")},
                 faces=("north", "east", "west", "up", "down"))
    return [corpo, alca]


def mala_de_pe():
    corpo = caixa((2.5, 0, 6), (13.5, 7, 10), "#mala", {"north": TOPO, "south": TOPO, "up": LADO_COMPRIDO, "down": LADO_COMPRIDO,
                                                        "east": LADO_CURTO_ALTO, "west": LADO_CURTO_ALTO})
    alca = caixa((6.5, 7, 7.5), (9.5, 8, 8.5), "#mala", {f: [0, 1, 1, 2] for f in ("north", "south", "east", "west", "up")},
                 faces=("north", "south", "east", "west", "up"))
    return [corpo, alca]


def mala_aberta():
    fundo = caixa((1.5, 0, 1.5), (12.5, 2, 8.5), "#mala", {"up": TOPO, "down": TOPO, "north": [0, 8, 11, 10], "south": [0, 8, 11, 10],
                                                           "east": [11, 8, 15, 10], "west": [11, 8, 15, 10]})
    roupa = caixa((2.0, 2, 2.0), (12.0, 2.6, 8.0), "#roupa", faces=("north", "south", "east", "west", "up"))
    tampa = caixa((1.5, 0, 8.8), (12.5, 1.5, 15.8), "#mala", {"up": TOPO, "down": TOPO, "north": [0, 10, 11, 12], "south": [0, 10, 11, 12],
                                                              "east": [11, 10, 15, 12], "west": [11, 10, 15, 12]})
    pano = caixa((12.8, 0, 3.0), (15.5, 0.6, 9.5), "#roupa", faces=("north", "south", "east", "west", "up"))
    return [fundo, roupa, tampa, pano]


def chapa_dobrada():
    a = caixa((1, 0, 2), (15, 0.5, 9), "#chapa")
    b = caixa((1, 0, 9), (15, 0.5, 15), "#chapa", rot={"origin": [8, 0, 9], "axis": "x", "angle": -22.5})
    return [a, b]


def chapa_enrolada():
    a = caixa((2, 0, 3), (14, 0.5, 8), "#chapa")
    b = caixa((2, 0, 8), (14, 0.5, 12), "#chapa", rot={"origin": [8, 0, 8], "axis": "x", "angle": -45})
    c = caixa((2, 2.8, 10.6), (14, 6.6, 11.1), "#chapa", rot={"origin": [8, 2.8, 10.6], "axis": "x", "angle": -22.5})
    return [a, b, c]


def chapa_rasgada():
    a = caixa((1, 0, 1), (13, 0.5, 11), "#chapa")
    b = caixa((8, 0, 11), (15, 0.5, 15), "#chapa", rot={"origin": [8, 0, 11], "axis": "x", "angle": -22.5})
    c = caixa((13, 0, 2), (15, 0.5, 9), "#chapa", rot={"origin": [13, 0, 5], "axis": "z", "angle": 22.5})
    return [a, b, c]


def gerar():
    for nome, cor in CORES_DA_MALA:
        salvar(textura_da_mala("mala_" + nome, cor), "mala_" + nome)
    salvar(textura_da_roupa(), "mala_roupa")
    for nome, pintura in PINTURAS_DA_CHAPA:
        salvar(textura_da_chapa("chapa_" + nome, pintura), "chapa_" + nome)
    pasta_m = os.path.join(ASSETS, "models", "block")
    pais = {"deitada": mala_deitada, "de_pe": mala_de_pe, "aberta": mala_aberta}
    for forma, fazer in pais.items():
        escrever(pasta_m, "mala_" + forma, {"parent": "minecraft:block/block", "textures": {"particle": "#mala"}, "elements": fazer()})
        for cor, _ in CORES_DA_MALA:
            escrever(pasta_m, f"mala_{forma}_{cor}", {"parent": NS + "block/mala_" + forma,
                                                      "textures": {"mala": tex("mala_" + cor), "roupa": tex("mala_roupa")}})
    pais = {"dobrada": chapa_dobrada, "enrolada": chapa_enrolada, "rasgada": chapa_rasgada}
    for forma, fazer in pais.items():
        escrever(pasta_m, "chapa_retorcida_" + forma, {"parent": "minecraft:block/block", "textures": {"particle": "#chapa"},
                                                        "elements": fazer()})
        for pintura, _ in PINTURAS_DA_CHAPA:
            escrever(pasta_m, f"chapa_retorcida_{forma}_{pintura}", {"parent": NS + "block/chapa_retorcida_" + forma,
                                                                     "textures": {"chapa": tex("chapa_" + pintura)}})
    pasta_bs = os.path.join(ASSETS, "blockstates")
    variantes = {}
    for i, forma in enumerate(FORMAS_DA_MALA):
        for j, (cor, _) in enumerate(CORES_DA_MALA):
            for facing, y in FACINGS.items():
                v = {"model": NS + f"block/mala_{forma}_{cor}"}
                if y:
                    v["y"] = y
                variantes[f"cor={j},facing={facing},forma={i}"] = v
    escrever(pasta_bs, "mala", {"variants": variantes})
    variantes = {}
    for i, forma in enumerate(FORMAS_DA_CHAPA):
        for j in range(4):
            pintura = PINTURAS_DA_CHAPA[j % len(PINTURAS_DA_CHAPA)][0]
            for facing, y in FACINGS.items():
                v = {"model": NS + f"block/chapa_retorcida_{forma}_{pintura}"}
                if y:
                    v["y"] = y
                variantes[f"cor={j},facing={facing},forma={i}"] = v
    escrever(pasta_bs, "chapa_retorcida", {"variants": variantes})


def nomes_e_tag():
    """Os nomes (pt_br e en_us) e a tag da picareta (só a chapa): acrescenta os que faltam, sem mexer nos outros."""
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_carros." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag = json.load(open(TAG, encoding="utf-8"))
    if NS + "chapa_retorcida" not in tag["values"]:
        tag["values"].append(NS + "chapa_retorcida")
    with open(TAG, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


def conferir():
    """Todo estado tem chave (forma 0..2 x cor 0..3 x facing), todo modelo citado existe e toda textura citada existe."""
    erros = []
    for bloco in ("mala", "chapa_retorcida"):
        bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))["variants"]
        for i in range(3):
            for j in range(4):
                for facing in FACINGS:
                    k = f"cor={j},facing={facing},forma={i}"
                    if k not in bs:
                        erros.append(f"{bloco}: falta o estado {k}")
                        continue
                    nome = bs[k]["model"].split("block/")[1]
                    caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
                    if not os.path.exists(caminho):
                        erros.append(f"{bloco}: o modelo {nome} não existe")
                        continue
                    m = json.load(open(caminho, encoding="utf-8"))
                    for t in m.get("textures", {}).values():
                        if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("block/")[1] + ".png")):
                            erros.append(f"{bloco}: a textura {t} não existe")
    print("conferência:", "ok" if not erros else erros)
    return not erros


if __name__ == "__main__":
    gerar()
    nomes_e_tag()
    ok = conferir()
    tamanho = sum(os.path.getsize(os.path.join(TEXTURAS, f)) for f in os.listdir(TEXTURAS) if f.startswith(("mala_", "chapa_")))
    print(f"{len(ESCRITOS)} JSON escritos; as texturas dos miúdos: {len([f for f in os.listdir(TEXTURAS) if f.startswith(('mala_', 'chapa_'))])}"
          f" PNG de 16 x 16 ({tamanho} bytes no disco, {7 * 16 * 16 * 4} bytes na placa de vídeo)")
    raise SystemExit(0 if ok else 1)
