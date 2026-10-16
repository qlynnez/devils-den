# -*- coding: utf-8 -*-
"""GERA OS BLOCOS MILITARES (as bases e os bloqueios das rodovias, 16/10/2026; mod Ruinas; proposta do agente): a textura 16 x 16
(por codigo), o modelo de bloco e de item, o blockstate, o loot, os nomes (pt_br e en_us) e a tag da pa de:
- os SACOS DE AREIA: a parede de sacos empilhados em tres fiadas desencontradas (a lona desbotada, a costura, a poeira), ao longo
  do eixo x quando a facing e' north (como a barreira de concreto do lab/gera_policia.py).
Sem palavra, sem logo, sem insignia, envelhecido.

    python lab/gera_militar.py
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
TAG_PA = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "shovel.json")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "sacos_de_areia": ("Sacos de Areia", "Sandbags"),
}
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


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    if os.path.exists(TAG_PA):
        tag = json.load(open(TAG_PA, encoding="utf-8"))
    else:
        tag = {"replace": False, "values": []}
    for bloco in NOMES:
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    os.makedirs(os.path.dirname(TAG_PA), exist_ok=True)
    with open(TAG_PA, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


def conferir():
    erros = []
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if len(bs["variants"]) != 4:
            erros.append(f"{nome}: {len(bs['variants'])} estados, esperava 4")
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
    texturas()
    modelos()
    nomes_e_tags()
    conferir()
