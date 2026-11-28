# -*- coding: utf-8 -*-
"""GERA OS BLOCOS MILITARES (as bases e os bloqueios das rodovias, 16/10/2026; mod Ruinas; proposta do agente): a textura 16 x 16
(por codigo), o modelo de bloco e de item, o blockstate, o loot, os nomes (pt_br e en_us) e a tag da pa de:
- os SACOS DE AREIA: a parede de sacos empilhados em tres fiadas desencontradas (a lona desbotada, a costura, a poeira), ao longo
  do eixo x quando a facing e' north (como a barreira de concreto do lab/gera_policia.py).
- O ACAMPAMENTO DOS SOLDADOS (16/10/2026; a ressalva do dono: "senti a falta da adicao de algumas tendas improvisadas dos soldados"):
  a LONA das barracas, verde-oliva e areia (a rampa de 45 graus, subindo para o norte quando a facing e' north; a rampa rasgada, com
  os furos; a parede de pe, ao longo de x), a VARA (o pau da estrutura, de pe ou deitado: axis), o CATRE de lona, a MESA dobravel,
  os GALOES, a CAIXA militar, o VARAL com os panos (ao longo de x) e o LIXO do acampamento (latas, papel, embalagens no chao).
Sem palavra, sem logo, sem insignia, envelhecido (nada de estencil nas caixas nem nos galoes).

    python lab/gera_militar.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

import uv_no_quadro

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
TAG_PA = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "shovel.json")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "sacos_de_areia": ("Sacos de Areia", "Sandbags"),
    "lona_verde": ("Lona Verde", "Green Canvas"),
    "lona_areia": ("Lona Areia", "Sand Canvas"),
    "vara": ("Vara", "Tent Pole"),
    "catre": ("Catre", "Cot"),
    "mesa_dobravel": ("Mesa Dobrável", "Folding Table"),
    "galoes": ("Galões", "Jerry Cans"),
    "caixa_militar": ("Caixa Militar", "Military Crate"),
    "varal": ("Varal", "Clothesline"),
    "lixo_de_acampamento": ("Lixo de Acampamento", "Camp Litter"),
}
# a ferramenta de cada bloco (a tag mineable); os sem ferramenta quebram na mao
FERRAMENTA = {"sacos_de_areia": "shovel", "vara": "axe", "catre": "axe", "mesa_dobravel": "axe", "caixa_militar": "axe",
              "galoes": "pickaxe"}
# os blocos de estado so' com a facing (4 estados); a lona tem a forma junto (12) e a vara o axis (3)
ESTADOS = {"lona_verde": 12, "lona_areia": 12, "vara": 3}
ESCRITOS = []


def escrever(pasta, nome, obj):
    # a autoauditoria final da decoracao parte 3 (13/11/2026): a UV de fora do quadro le o vizinho no atlas (o roxo e preto); o modelo sai
    # com a UV explicita nas faces de fora e e' recusado se ainda sobrar uma (docs/aprendizados/a-uv-fora-do-quadro-le-o-vizinho.md)
    uv_no_quadro.no_escritor(nome, obj)
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def tex(nome):
    return NS + "block/" + nome


def rng(nome):
    return np.random.default_rng(zlib.crc32(("militar/" + nome).encode("utf-8")))


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


def texturas():
    """A lona dos sacos: o caqui desbotado, o grao do tecido, a costura escura nas pontas e a poeira em manchas."""
    r = rng("sacos")
    t = np.zeros((16, 16, 4), float)
    base = np.array((150, 134, 98), float)
    for y in range(16):
        for x in range(16):
            v = base + (r.random() - 0.5) * 16
            # a trama do tecido: as linhas alternadas um pouco mais escuras
            if (x + 2 * y) % 3 == 0:
                v = v * 0.93
            # a poeira e o barro em manchas
            if r.random() < 0.12:
                v = v * 0.7 + np.array((110, 96, 72)) * 0.3
            t[y, x, :3] = v
            t[y, x, 3] = 255
    # a costura das pontas (a lateral do saco) e a sombra da dobra embaixo
    for y in range(16):
        t[y, 0, :3] = t[y, 0, :3] * 0.72
        t[y, 15, :3] = t[y, 15, :3] * 0.72
    for x in range(16):
        t[15, x, :3] = t[15, x, :3] * 0.8
        t[14, x, :3] = t[14, x, :3] * 0.9
    salvar(t, "sacos_de_areia")
    # a ponta do saco (a face de fora da fiada): a lona amarrada
    t2 = t.copy()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d > 6.5:
                t2[y, x, :3] = t2[y, x, :3] * 0.78
            if 2.5 < d < 3.5 and r.random() < 0.6:
                t2[y, x, :3] = t2[y, x, :3] * 0.82
    salvar(t2, "sacos_de_areia_ponta")


def caixa(de, ate, textura, faces="nsewud"):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    return {"from": list(de), "to": list(ate), "faces": {nomes[f]: {"texture": "#" + textura} for f in faces}}


def modelos():
    # tres fiadas de sacos ao longo de x, desencontradas (a do meio deslocada meio saco), cada saco um pouco mais estreito em cima
    t = {"lona": tex("sacos_de_areia"), "ponta": tex("sacos_de_areia_ponta"), "particle": tex("sacos_de_areia")}
    elementos = []
    fiadas = [(0, 5, 0), (5, 10, 4), (10, 15, 0)]
    for y0, y1, desvio in fiadas:
        xs = [0, 8, 16] if desvio == 0 else [0, 4, 12, 16]
        for i in range(len(xs) - 1):
            a, b = xs[i], xs[i + 1]
            if b - a < 2:
                continue
            elementos.append({"from": [a, y0, 2], "to": [b, y1, 14], "faces": {
                "north": {"texture": "#lona"}, "south": {"texture": "#lona"}, "up": {"texture": "#lona"}, "down": {"texture": "#lona"},
                "east": {"texture": "#ponta"}, "west": {"texture": "#ponta"}}})
    # o saco de cima, mais baixo e mais estreito (a pilha nao e' um cubo perfeito)
    elementos.append({"from": [2, 15, 4], "to": [14, 16, 12], "faces": {"north": {"texture": "#lona"}, "south": {"texture": "#lona"},
                                                                    "up": {"texture": "#lona"}, "east": {"texture": "#ponta"},
                                                                    "west": {"texture": "#ponta"}}})
    escrever(os.path.join(ASSETS, "models", "block"), "sacos_de_areia", {"parent": "minecraft:block/block", "textures": t,
                                                                          "elements": elementos})
    variantes = {}
    for f, y in FACINGS.items():
        v = {"model": NS + "block/sacos_de_areia"}
        if y:
            v["y"] = y
        variantes[f"facing={f}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), "sacos_de_areia", {"variants": variantes})
    escrever(os.path.join(ASSETS, "models", "item"), "sacos_de_areia", {"parent": NS + "block/sacos_de_areia"})
    escrever(LOOT, "sacos_de_areia", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + "sacos_de_areia"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


# =========================================================================================== o acampamento (16/10/2026)
VERDE = np.array((84, 92, 56), float)
AREIA = np.array((164, 146, 106), float)


def lona(base, nome, rasgada):
    """A lona da barraca: a trama do tecido grosso, o desbotado em faixas (o sol), as manchas de barro e de chuva, a costura de
    remendo; a rasgada tem os furos (transparentes) com a beira desfiada mais escura."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        desbota = 1.0 + 0.06 * np.sin(y / 2.3)
        for x in range(16):
            v = base * desbota + (r.random() - 0.5) * 12
            if (x + y) % 2 == 0:
                v = v * 0.95
            if r.random() < 0.10:
                v = v * 0.78 + np.array((96, 82, 60)) * 0.22
            t[y, x, :3] = v
            t[y, x, 3] = 255
    # a costura (uma linha de pontos atravessada) e a mancha escura de chuva escorrida
    for x in range(16):
        if x % 2 == 0:
            t[5, x, :3] = t[5, x, :3] * 0.8
    for y in range(9, 16):
        for x in range(10, 13):
            t[y, x, :3] = t[y, x, :3] * (0.86 + 0.01 * y)
    if rasgada:
        furos = [(4, 11, 2.6), (11, 3, 2.0), (12, 12, 1.6)]
        for y in range(16):
            for x in range(16):
                for cx, cy, raio in furos:
                    d = ((x - cx) ** 2 + ((y - cy) * 0.8) ** 2) ** 0.5
                    if d < raio:
                        t[y, x, 3] = 0
                    elif d < raio + 1.1:
                        t[y, x, :3] = t[y, x, :3] * 0.7
    salvar(t, nome)


def madeira(nome, base, veio):
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array(base, float) + (r.random() - 0.5) * 14
            if (x * 3 + y // 4) % veio == 0:
                v = v * 0.82
            t[y, x, :3] = v
            t[y, x, 3] = 255
    return t


def texturas_do_acampamento():
    lona(VERDE, "lona_verde", False)
    lona(VERDE, "lona_verde_rasgada", True)
    lona(AREIA, "lona_areia", False)
    lona(AREIA, "lona_areia_rasgada", True)
    # a vara: o pau descascado e acinzentado pelo tempo (o veio ao comprido), e a ponta cortada
    t = madeira("vara", (112, 98, 78), 5)
    salvar(t, "vara")
    r = rng("vara_ponta")
    p = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            v = np.array((132, 116, 90), float) * (0.85 if int(d) % 3 == 0 else 1.0) + (r.random() - 0.5) * 8
            p[y, x, :3] = v
            p[y, x, 3] = 255
    salvar(p, "vara_ponta")
    # o ferro pintado de verde e gasto (o catre, a mesa, os galoes): a tinta oliva com o ferro aparecendo nas quinas e a ferrugem
    r = rng("ferro_verde")
    f = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((70, 78, 48), float) + (r.random() - 0.5) * 10
            if r.random() < 0.08:
                v = np.array((116, 70, 40), float) + (r.random() - 0.5) * 16
            elif r.random() < 0.06:
                v = np.array((92, 92, 88), float)
            f[y, x, :3] = v
            f[y, x, 3] = 255
    salvar(f, "ferro_verde")
    # o galao: a chapa oliva com o X em relevo (a luz e a sombra das nervuras, sem letra), a ferrugem na base
    g = f.copy()
    for y in range(16):
        for x in range(16):
            if abs(x - y) <= 0 or abs(x - (15 - y)) <= 0:
                g[y, x, :3] = g[y, x, :3] * 1.18
            elif abs(x - y) == 1 or abs(x - (15 - y)) == 1:
                g[y, x, :3] = g[y, x, :3] * 0.8
            if y >= 14:
                g[y, x, :3] = g[y, x, :3] * 0.75 + np.array((110, 64, 36)) * 0.25
    salvar(g, "galao")
    # a caixa: as tabuas pintadas de oliva (a tinta descascando, a madeira por baixo), os frisos das tabuas e as cintas de ferro
    c = madeira("caixa_militar", (76, 82, 50), 7)
    r = rng("caixa_tinta")
    for y in range(16):
        for x in range(16):
            if r.random() < 0.09:
                c[y, x, :3] = np.array((120, 100, 74)) + (r.random() - 0.5) * 10
            if y % 5 == 4:
                c[y, x, :3] = c[y, x, :3] * 0.7
            if x in (2, 13):
                c[y, x, :3] = np.array((64, 60, 56)) + (r.random() - 0.5) * 8
    salvar(c, "caixa_militar")
    # o tampo da mesa: o compensado gasto (cinza-oliva), as lascas
    m = madeira("mesa_tampo", (118, 112, 88), 6)
    salvar(m, "mesa_tampo")
    # o varal: a corda (o sisal claro e sujo) e os panos pendurados (o oliva, o cinza e o caqui desbotados, a barra rasgada)
    r = rng("corda")
    k = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((150, 136, 104), float) * (0.85 if (x + y) % 3 == 0 else 1.0) + (r.random() - 0.5) * 10
            k[y, x, :3] = v
            k[y, x, 3] = 255
    salvar(k, "corda")
    for nome, base in (("pano_oliva", (96, 100, 70)), ("pano_cinza", (120, 118, 112)), ("pano_caqui", (150, 134, 100))):
        r = rng(nome)
        pn = np.zeros((16, 16, 4), float)
        for y in range(16):
            for x in range(16):
                v = np.array(base, float) * (1 - 0.012 * y) + (r.random() - 0.5) * 12
                pn[y, x, :3] = v
                pn[y, x, 3] = 255
                # a barra de baixo desfiada (os furos na ultima linha)
                if y == 15 and r.random() < 0.4:
                    pn[y, x, 3] = 0
        salvar(pn, nome)
    # o lixo: a lata enferrujada, o papel amassado, a embalagem de racao (oliva e marrom, sem letra)
    r = rng("lixo")
    lx = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            u = r.random()
            if u < 0.3:
                v = np.array((128, 76, 44), float)
            elif u < 0.55:
                v = np.array((190, 184, 168), float)
            elif u < 0.8:
                v = np.array((86, 90, 58), float)
            else:
                v = np.array((110, 86, 60), float)
            lx[y, x, :3] = v + (r.random() - 0.5) * 14
            lx[y, x, 3] = 255
    salvar(lx, "lixo_de_acampamento")


def face(tex, uv=None):
    f = {"texture": "#" + tex}
    if uv:
        f["uv"] = uv
    return f


def el(de, ate, tex, faces="nsewud", rot=None, uvs=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    e = {"from": list(de), "to": list(ate), "faces": {nomes[f]: face(tex, (uvs or {}).get(f)) for f in faces}}
    if rot:
        e["rotation"] = rot
    return e


def estados_da_facing(nome, modelo):
    variantes = {}
    for f, y in FACINGS.items():
        v = {"model": NS + "block/" + modelo}
        if y:
            v["y"] = y
        variantes[f"facing={f}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


def item_e_loot(nome, modelo):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": NS + "block/" + modelo})
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def modelos_do_acampamento():
    # ------------------------------------------------------------------ a lona: a rampa (inteira e rasgada) e a parede
    # a rampa: o pano fino de 1 px atravessado a 45 graus pelo meio do bloco (o rescale estica de canto a canto): de baixo no sul
    # ao alto no norte quando a facing e' north. Sem cullface (a diagonal nunca encosta numa face inteira).
    for cor in ("verde", "areia"):
        nome = "lona_" + cor
        for forma, tex in (("rampa", nome), ("rasgada", nome + "_rasgada")):
            rampa = {"from": [0, 7.5, 0], "to": [16, 8.5, 16], "rotation": {"origin": [8, 8, 8], "axis": "x", "angle": 45, "rescale": True},
                     "faces": {"up": face("lona"), "down": face("lona"), "north": face("lona", [0, 0, 16, 1]),
                               "south": face("lona", [0, 15, 16, 16]), "east": face("lona", [0, 0, 16, 1]), "west": face("lona", [0, 0, 16, 1])}}
            # a beira de cima reforcada (a bainha dobrada que encosta na outra agua ou na vara)
            bainha = {"from": [0, 15, 0], "to": [16, 16, 1], "faces": {"up": face("lona"), "north": face("lona"), "south": face("lona"),
                                                                      "down": face("lona"), "east": face("lona"), "west": face("lona")}}
            escrever(os.path.join(ASSETS, "models", "block"), f"{nome}_{forma}", {
                "parent": "minecraft:block/block", "textures": {"lona": NS + "block/" + tex, "particle": NS + "block/" + nome},
                "elements": [rampa, bainha]})
        parede = el((0, 0, 7.5), (16, 16, 8.5), "lona")
        escrever(os.path.join(ASSETS, "models", "block"), f"{nome}_parede", {
            "parent": "minecraft:block/block", "textures": {"lona": NS + "block/" + nome, "particle": NS + "block/" + nome}, "elements": [parede]})
        variantes = {}
        for forma in ("rampa", "rasgada", "parede"):
            for f, y in FACINGS.items():
                v = {"model": NS + f"block/{nome}_{forma}"}
                if y:
                    v["y"] = y
                variantes[f"facing={f},forma={forma}"] = v
        escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})
        item_e_loot(nome, nome + "_rampa")
    # ------------------------------------------------------------------ a vara (o pau de 3 px, de pe; deitado pelo axis)
    vara = [el((6.5, 0, 6.5), (9.5, 16, 9.5), "lado", "nsew"), el((6.5, 0, 6.5), (9.5, 16, 9.5), "ponta", "ud"),
            el((9.5, 11, 7), (11, 12.5, 8.5), "lado")]
    escrever(os.path.join(ASSETS, "models", "block"), "vara", {"parent": "minecraft:block/block",
                                                              "textures": {"lado": NS + "block/vara", "ponta": NS + "block/vara_ponta",
                                                                           "particle": NS + "block/vara"}, "elements": vara})
    escrever(os.path.join(ASSETS, "blockstates"), "vara", {"variants": {
        "axis=y": {"model": NS + "block/vara"}, "axis=z": {"model": NS + "block/vara", "x": 90},
        "axis=x": {"model": NS + "block/vara", "x": 90, "y": 90}}})
    item_e_loot("vara", "vara")
    # ------------------------------------------------------------------ o catre (o comprido ao longo de x quando a facing e' north)
    catre = [el((1, 5, 3), (15, 5.5, 13), "lona"),
             el((0, 5, 2), (16, 6.5, 3), "ferro"), el((0, 5, 13), (16, 6.5, 14), "ferro"),
             el((1, 0, 2.25), (2, 5, 3), "ferro"), el((14, 0, 2.25), (15, 5, 3), "ferro"),
             el((1, 0, 13), (2, 5, 13.75), "ferro"), el((14, 0, 13), (15, 5, 13.75), "ferro"),
             el((1, 1.5, 3), (2, 2.5, 13), "ferro"), el((14, 1.5, 3), (15, 2.5, 13), "ferro")]
    escrever(os.path.join(ASSETS, "models", "block"), "catre", {"parent": "minecraft:block/block", "textures": {
        "lona": NS + "block/lona_verde", "ferro": NS + "block/ferro_verde", "particle": NS + "block/lona_verde"}, "elements": catre})
    estados_da_facing("catre", "catre")
    item_e_loot("catre", "catre")
    # ------------------------------------------------------------------ a mesa dobravel (o tampo e as pernas em X dos dois lados)
    mesa = [el((0, 12.5, 1), (16, 13.5, 15), "tampo"),
            el((0.5, 11.5, 1.5), (15.5, 12.5, 2.5), "ferro"), el((0.5, 11.5, 13.5), (15.5, 12.5, 14.5), "ferro")]
    for x0 in (2, 13):
        mesa.append(el((x0, 0, 3), (x0 + 1, 12.5, 4), "ferro", rot={"origin": [x0 + 0.5, 6, 8], "axis": "x", "angle": 22.5}))
        mesa.append(el((x0, 0, 12), (x0 + 1, 12.5, 13), "ferro", rot={"origin": [x0 + 0.5, 6, 8], "axis": "x", "angle": -22.5}))
    escrever(os.path.join(ASSETS, "models", "block"), "mesa_dobravel", {"parent": "minecraft:block/block", "textures": {
        "tampo": NS + "block/mesa_tampo", "ferro": NS + "block/ferro_verde", "particle": NS + "block/mesa_tampo"}, "elements": mesa})
    estados_da_facing("mesa_dobravel", "mesa_dobravel")
    item_e_loot("mesa_dobravel", "mesa_dobravel")
    # ------------------------------------------------------------------ os galoes (dois de pe, um meio de lado; a alca e a tampa)
    galoes = [el((2, 0, 4), (6, 9, 12), "galao"), el((2.5, 9, 6), (5.5, 10.5, 10), "ferro"), el((3, 9, 10.5), (5, 10, 11.5), "ferro"),
              el((8, 0, 3), (12, 9, 11), "galao", rot={"origin": [10, 0, 7], "axis": "y", "angle": 22.5}),
              el((8.5, 9, 5), (11.5, 10.5, 9), "ferro", rot={"origin": [10, 0, 7], "axis": "y", "angle": 22.5})]
    escrever(os.path.join(ASSETS, "models", "block"), "galoes", {"parent": "minecraft:block/block", "textures": {
        "galao": NS + "block/galao", "ferro": NS + "block/ferro_verde", "particle": NS + "block/galao"}, "elements": galoes})
    estados_da_facing("galoes", "galoes")
    item_e_loot("galoes", "galoes")
    # ------------------------------------------------------------------ a caixa militar (as alcas de corda nas pontas, a tampa)
    caixa = [el((1, 0, 3), (15, 8, 13), "caixa"), el((0.5, 8, 2.5), (15.5, 9, 13.5), "caixa"),
             el((0, 4, 6), (1, 5, 10), "ferro"), el((15, 4, 6), (16, 5, 10), "ferro")]
    escrever(os.path.join(ASSETS, "models", "block"), "caixa_militar", {"parent": "minecraft:block/block", "textures": {
        "caixa": NS + "block/caixa_militar", "ferro": NS + "block/ferro_verde", "particle": NS + "block/caixa_militar"}, "elements": caixa})
    estados_da_facing("caixa_militar", "caixa_militar")
    item_e_loot("caixa_militar", "caixa_militar")
    # ------------------------------------------------------------------ o varal (a corda ao longo de x e dois panos pendurados)
    varal = [el((0, 13, 7.75), (16, 13.5, 8.25), "corda"),
             el((2, 7, 7.9), (6.5, 13, 8.1), "pano1", "nsud"), el((9, 8.5, 7.9), (14, 13, 8.1), "pano2", "nsud")]
    escrever(os.path.join(ASSETS, "models", "block"), "varal", {"parent": "minecraft:block/block", "textures": {
        "corda": NS + "block/corda", "pano1": NS + "block/pano_oliva", "pano2": NS + "block/pano_caqui", "particle": NS + "block/corda"},
        "elements": varal})
    estados_da_facing("varal", "varal")
    item_e_loot("varal", "varal")
    # ------------------------------------------------------------------ o lixo (a lata deitada, o papel amassado, a embalagem, o papelao)
    lixo = [el((3, 0, 4), (5.5, 2, 8.5), "lixo", rot={"origin": [4, 0, 6], "axis": "y", "angle": 22.5}),
            el((9, 0, 9), (12, 1.5, 12), "lixo"), el((3.5, 0, 11), (8, 0.5, 14), "lixo"),
            el((8, 0, 2), (14, 0.25, 7), "lixo", rot={"origin": [11, 0, 4], "axis": "y", "angle": -22.5})]
    escrever(os.path.join(ASSETS, "models", "block"), "lixo_de_acampamento", {"parent": "minecraft:block/block", "textures": {
        "lixo": NS + "block/lixo_de_acampamento", "particle": NS + "block/lixo_de_acampamento"}, "elements": lixo})
    estados_da_facing("lixo_de_acampamento", "lixo_de_acampamento")
    item_e_loot("lixo_de_acampamento", "lixo_de_acampamento")


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    for ferramenta in sorted(set(FERRAMENTA.values())):
        caminho = os.path.join(os.path.dirname(TAG_PA), ferramenta + ".json")
        if os.path.exists(caminho):
            tag = json.load(open(caminho, encoding="utf-8"))
        else:
            tag = {"replace": False, "values": []}
        for bloco, f in FERRAMENTA.items():
            if f == ferramenta and NS + bloco not in tag["values"]:
                tag["values"].append(NS + bloco)
        os.makedirs(os.path.dirname(caminho), exist_ok=True)
        with open(caminho, "w", encoding="utf-8", newline="\n") as arq:
            json.dump(tag, arq, indent=2, ensure_ascii=False)
            arq.write("\n")


def conferir():
    erros = []
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if len(bs["variants"]) != ESTADOS.get(nome, 4):
            erros.append(f"{nome}: {len(bs['variants'])} estados, esperava {ESTADOS.get(nome, 4)}")
        if not os.path.exists(os.path.join(LOOT, nome + ".json")):
            erros.append(f"{nome}: falta o loot")
        for v in bs["variants"].values():
            caminho = os.path.join(ASSETS, "models", "block", v["model"].split("/")[-1] + ".json")
            if not os.path.exists(caminho):
                erros.append(f"{nome}: falta o modelo {v['model']}")
                continue
            for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append(f"{caminho}: falta a textura {t}")
    if erros:
        raise SystemExit("\n".join(erros))
    print(f"ok: {len(NOMES)} bloco, {len(ESCRITOS)} arquivos JSON")


if __name__ == "__main__":
    import sys

    import militar_2b

    texturas()
    modelos()
    texturas_do_acampamento()
    modelos_do_acampamento()
    # a frente 2B da decoracao parte 3 (30/10/2026): as formas novas e os blocos novos (lab/militar_2b.py; os blockstates das formas trocam os
    # de antes da caixa, dos sacos, do catre, da mesa e da lona)
    militar_2b.gerar(sys.modules[__name__])
    nomes_e_tags()
    conferir()
    # a F3 da rota nova (28/11/2026): a caixa militar (a madeira e o de dentro) na mistura pelo cliente (os desgastes do mesmo volume; o lab/mistura_das_caixas.py) (depois do conferir: ele lê a chave de um modelo só)
    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_ruinas", ASSETS, {"caixa_militar": (("caixa_militar", "caixa_dentro"), "solto")})
