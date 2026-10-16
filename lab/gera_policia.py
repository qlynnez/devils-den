# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA POLICIA E DO PRESIDIO (M4A3, 15/10/2026; mod Ruinas; proposta do agente): as texturas 16 x 16 (por codigo), os
modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us) e as tags da picareta e do machado de:
- a CONCERTINA: o arame farpado em rolo por cima da muralha e do alambrado do presidio (o painel do jogo, como o alambrado);
- o HOLOFOTE apagado da guarita: o pe de aco, a caixa e a lente escura (sem luz: o mundo nao tem energia);
- o CONE de transito (em pe ou caido, a ponta para a facing) e o CAVALETE listrado (em pe ou deitado);
- a BARREIRA de concreto do bloqueio (o "new jersey"), ao longo do eixo x quando a facing e' north.
Sem palavra, sem logo, envelhecido: a tinta desbotada, a poeira, a ferrugem no aco.

*** AS CONVENCOES ***
- A facing gira o modelo em y = 90 a cada quarto de volta (como o letreiro). O desenho olha para o norte.
- As UV sao as automaticas do jogo (sem "uv"): o lado de um elemento pega a fatia da textura na altura dele.
- A conferencia do fim reprova o estado sem chave e o modelo ou a textura citada que nao existe.

    python lab/gera_policia.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
TAG_PICARETA = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
TAG_MACHADO = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "axe.json")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "concertina": ("Concertina", "Razor Wire Coil"),
    "holofote": ("Holofote Apagado", "Dead Floodlight"),
    "cone": ("Cone de Trânsito", "Traffic Cone"),
    "cavalete": ("Cavalete de Bloqueio", "Barricade Sawhorse"),
    "barreira_de_concreto": ("Barreira de Concreto", "Concrete Barrier"),
}
DE_MADEIRA = {"cavalete"}
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def tex(nome):
    return NS + "block/" + nome


def rng(nome):
    return np.random.default_rng(zlib.crc32(("policia/" + nome).encode("utf-8")))


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


# ======================================================================================================== as texturas


def chapada(nome, cor, grao=10, manchas=0.10, poeira=(150, 140, 120), escuro=0.0):
    """Uma cor com o grao, as manchas de poeira e o escurecido de baixo (o envelhecido)."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    g = (r.random((16, 16)) - 0.5) * grao
    p = r.random((16, 16)) * manchas
    for y in range(16):
        for x in range(16):
            v = c + g[y, x]
            v = v * (1 - p[y, x]) + np.array(poeira) * p[y, x]
            v = v * (1 - escuro * y / 15)
            t[y, x, :3] = v
            t[y, x, 3] = 255
    return t


def texturas():
    # o cone: o laranja desbotado, a faixa refletiva branca encardida e a base de borracha preta
    salvar(chapada("cone_corpo", (196, 92, 40), 14, 0.22), "cone_corpo")
    salvar(chapada("cone_faixa", (206, 204, 192), 12, 0.25), "cone_faixa")
    salvar(chapada("cone_base", (40, 38, 36), 8, 0.15), "cone_base")
    # o cavalete: a tábua com as listras diagonais (o laranja e o branco gastos) e o pé de madeira cinzenta
    r = rng("cavalete_listra")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            faixa = ((x + y) // 4) % 2 == 0
            cor = np.array((190, 96, 44) if faixa else (204, 200, 186), float)
            gasto = r.random() < 0.18
            if gasto:
                cor = cor * 0.55 + np.array((120, 104, 84)) * 0.45
            t[y, x, :3] = cor + (r.random() - 0.5) * 12
            t[y, x, 3] = 255
    salvar(t, "cavalete_listra")
    salvar(chapada("cavalete_pe", (112, 100, 86), 18, 0.2), "cavalete_pe")
    # a barreira de concreto: o cinza, as manchas escuras de chuva e as lascas
    t = chapada("barreira", (150, 148, 142), 18, 0.12, poeira=(110, 104, 96))
    r = rng("barreira_lascas")
    for _ in range(9):
        x, y = r.integers(0, 16), r.integers(0, 16)
        t[y, x, :3] = (118, 114, 108)
    for x in range(16):
        if r.random() < 0.6:
            t[15, x, :3] = t[15, x, :3] * 0.8
    salvar(t, "barreira_de_concreto")
    # o holofote: a caixa de aço com a ferrugem, a lente escura e trincada (apagada)
    t = chapada("holofote_caixa", (88, 92, 94), 14, 0.08)
    r = rng("holofote_ferrugem")
    for _ in range(24):
        x, y = r.integers(0, 16), r.integers(0, 16)
        t[y, x, :3] = (120, 72, 44)
    salvar(t, "holofote_caixa")
    t = chapada("holofote_lente", (62, 66, 64), 8, 0.05)
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                t[y, x, :3] = (52, 54, 56)
            elif (x - 8) ** 2 + (y - 8) ** 2 < 30:
                t[y, x, :3] = t[y, x, :3] + 18
    for k in range(6):
        t[4 + k, 6 + k // 2, :3] = (96, 100, 98)
    salvar(t, "holofote_lente")
    # a concertina: os anéis do arame (o cinza do aço galvanizado, a ferrugem em pontos) e as farpas, o resto transparente
    r = rng("concertina")
    t = np.zeros((16, 16, 4), float)
    for k, cx in enumerate((3.5, 8.0, 12.5)):
        for a in np.linspace(0, 2 * np.pi, 80):
            x = int(round(cx + 3.6 * np.cos(a)))
            y = int(round(8 + 5.6 * np.sin(a)))
            if 0 <= x < 16 and 0 <= y < 16:
                ferrugem = r.random() < 0.18
                t[y, x, :3] = (128, 84, 52) if ferrugem else np.array((150, 152, 150)) + (r.random() - 0.5) * 20
                t[y, x, 3] = 255
    for _ in range(10):
        x, y = r.integers(0, 16), r.integers(1, 15)
        if t[y, x, 3] > 0:
            for dx, dy in ((1, -1), (-1, 1)):
                if 0 <= x + dx < 16 and 0 <= y + dy < 16:
                    t[y + dy, x + dx, :3] = (170, 170, 166)
                    t[y + dy, x + dx, 3] = 255
    salvar(t, "concertina")
    borda = np.zeros((16, 16, 4), float)
    for y in range(16):
        if y % 3 != 1:
            borda[y, 7:9, :3] = (140, 142, 140)
            borda[y, 7:9, 3] = 255
    salvar(borda, "concertina_borda")


# ======================================================================================================== os modelos


def caixa(de, ate, textura, faces="nsewud"):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    return {"from": list(de), "to": list(ate), "faces": {nomes[f]: {"texture": "#" + textura} for f in faces}}


def modelo(nome, texturas_, elementos, particula):
    t = dict(texturas_)
    t["particle"] = tex(particula)
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": t, "elements": elementos})


def loot(nome):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def item(nome, pai):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": pai})


def virado(nome, modelos):
    """O blockstate pela facing (e, se 'modelos' é um dict, pela chave extra: caido)."""
    variantes = {}
    for f, y in FACINGS.items():
        if isinstance(modelos, dict):
            for chave, m in modelos.items():
                v = {"model": NS + "block/" + m}
                if y:
                    v["y"] = y
                variantes[f"caido={chave},facing={f}"] = v
        else:
            v = {"model": NS + "block/" + modelos}
            if y:
                v["y"] = y
            variantes[f"facing={f}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


def modelos():
    # --- o CONE: em pé (a base de borracha, o corpo em degraus com a faixa) e caído (a ponta para o norte, a base de pé no sul)
    t = {"corpo": tex("cone_corpo"), "faixa": tex("cone_faixa"), "base": tex("cone_base")}
    modelo("cone", t, [
        caixa((3, 0, 3), (13, 1, 13), "base"),
        caixa((4, 1, 4), (12, 4, 12), "corpo", "nsewu"),
        caixa((5, 4, 5), (11, 7, 11), "faixa", "nsewu"),
        caixa((6, 7, 6), (10, 10, 10), "corpo", "nsewu"),
        caixa((7, 10, 7), (9, 12, 9), "corpo", "nsewu"),
    ], "cone_corpo")
    modelo("cone_caido", t, [
        caixa((3, 0, 14), (13, 10, 15), "base"),
        caixa((4, 1, 11), (12, 9, 14), "corpo", "ewudn"),
        caixa((5, 2, 8), (11, 8, 11), "faixa", "ewudn"),
        caixa((6, 3, 5), (10, 7, 8), "corpo", "ewudn"),
        caixa((7, 4, 3), (9, 6, 5), "corpo", "ewudn"),
    ], "cone_corpo")
    virado("cone", {"false": "cone", "true": "cone_caido"})
    item("cone", NS + "block/cone")
    # --- o CAVALETE: os dois pés em A e as duas tábuas listradas, ao longo de x; deitado, tudo no chão
    t = {"listra": tex("cavalete_listra"), "pe": tex("cavalete_pe")}
    modelo("cavalete", t, [
        caixa((1, 0, 5), (3, 14, 6), "pe"), caixa((1, 0, 10), (3, 14, 11), "pe"),
        caixa((13, 0, 5), (15, 14, 6), "pe"), caixa((13, 0, 10), (15, 14, 11), "pe"),
        caixa((0, 10, 7), (16, 14, 9), "listra"),
        caixa((0, 4, 7), (16, 7, 9), "listra"),
    ], "cavalete_listra")
    modelo("cavalete_caido", t, [
        caixa((1, 0, 1), (3, 2, 15), "pe"), caixa((13, 0, 1), (15, 2, 15), "pe"),
        caixa((0, 2, 4), (16, 4, 8), "listra"),
        caixa((0, 2, 10), (16, 3, 13), "listra"),
    ], "cavalete_listra")
    virado("cavalete", {"false": "cavalete", "true": "cavalete_caido"})
    item("cavalete", NS + "block/cavalete")
    # --- a BARREIRA de concreto: a base larga e a parede de cima, ao longo de x
    t = {"c": tex("barreira_de_concreto")}
    modelo("barreira_de_concreto", t, [
        caixa((0, 0, 3), (16, 4, 13), "c"),
        caixa((0, 4, 5), (16, 13, 11), "c"),
    ], "barreira_de_concreto")
    virado("barreira_de_concreto", "barreira_de_concreto")
    item("barreira_de_concreto", NS + "block/barreira_de_concreto")
    # --- o HOLOFOTE: o pé, o garfo e a caixa com a lente para o norte
    t = {"caixa": tex("holofote_caixa"), "lente": tex("holofote_lente")}
    elementos = [
        caixa((4, 0, 6), (12, 1, 10), "caixa"),
        caixa((7, 1, 7), (9, 3, 9), "caixa"),
        caixa((3, 3, 2), (13, 13, 11), "caixa", "sewud"),
    ]
    elementos.append({"from": [3, 3, 1], "to": [13, 13, 2], "faces": {"north": {"texture": "#lente"}, "east": {"texture": "#caixa"},
                                                                         "west": {"texture": "#caixa"}, "up": {"texture": "#caixa"},
                                                                         "down": {"texture": "#caixa"}}})
    modelo("holofote", t, elementos, "holofote_caixa")
    virado("holofote", "holofote")
    item("holofote", NS + "block/holofote")
    # --- a CONCERTINA: o painel do jogo (como o alambrado), com o rolo do arame
    for parte in ("post", "side", "side_alt", "noside", "noside_alt"):
        escrever(os.path.join(ASSETS, "models", "block"), "concertina_" + parte, {
            "parent": "minecraft:block/template_glass_pane_" + parte,
            "textures": {"pane": tex("concertina"), "edge": tex("concertina_borda")}})
    partes = [{"apply": {"model": NS + "block/concertina_post"}}]
    for lado, modelo_, y in (("north", "side", 0), ("east", "side", 90), ("south", "side_alt", 0), ("west", "side_alt", 90)):
        a = {"model": NS + "block/concertina_" + modelo_}
        if y:
            a["y"] = y
        partes.append({"when": {lado: "true"}, "apply": a})
    for lado, modelo_, y in (("north", "noside", 0), ("east", "noside_alt", 0), ("south", "noside_alt", 90), ("west", "noside", 270)):
        a = {"model": NS + "block/concertina_" + modelo_}
        if y:
            a["y"] = y
        partes.append({"when": {lado: "false"}, "apply": a})
    escrever(os.path.join(ASSETS, "blockstates"), "concertina", {"multipart": partes})
    escrever(os.path.join(ASSETS, "models", "item"), "concertina", {"parent": "minecraft:item/generated",
                                                                       "textures": {"layer0": tex("concertina")}})
    for nome in NOMES:
        loot(nome)


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    for caminho, blocos in ((TAG_PICARETA, [b for b in NOMES if b not in DE_MADEIRA]), (TAG_MACHADO, sorted(DE_MADEIRA))):
        tag = json.load(open(caminho, encoding="utf-8"))
        for bloco in blocos:
            if NS + bloco not in tag["values"]:
                tag["values"].append(NS + bloco)
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(tag, f, indent=2, ensure_ascii=False)
            f.write("\n")


def conferir():
    """Cada estado tem uma chave; cada modelo citado existe; cada textura citada existe."""
    erros = []
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        citados = []
        if "variants" in bs:
            citados = [v["model"] for v in bs["variants"].values()]
            n = len(bs["variants"])
            esperado = 8 if nome in ("cone", "cavalete") else 4
            if n != esperado:
                erros.append(f"{nome}: {n} estados, esperava {esperado}")
        else:
            citados = [p["apply"]["model"] for p in bs["multipart"]]
        for m in set(citados):
            caminho = os.path.join(ASSETS, "models", "block", m.split("/")[-1] + ".json")
            if not os.path.exists(caminho):
                erros.append(f"{nome}: falta o modelo {m}")
                continue
            for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append(f"{m}: falta a textura {t}")
    if erros:
        raise SystemExit("\n".join(erros))
    print(f"ok: {len(NOMES)} blocos, {len(ESCRITOS)} arquivos JSON")


if __name__ == "__main__":
    texturas()
    modelos()
    nomes_e_tags()
    conferir()
