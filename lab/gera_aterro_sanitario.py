# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DO ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026; mod Ruinas; proposta do agente): as texturas
16 x 16 (por código), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us, pelo setdefault) e as tags de:
- o LIXO COMPACTADO do maciço (o cubo: a terra escura com os pedaços de plástico, papel e lata prensados, sem rótulo);
- a MANTA de PEAD das lagoas de chorume SECAS (a camada de 1 px, preta, com as rugas e o pó; nada líquido);
- o LODO SECO rachado do fundo delas (o cubo: o cinza-marrom com as placas e as rachaduras);
- a TAMPA DO DRENO de gás em cima do tubo: o flange, a chaminé curta e o chapéu de chuva do queimador APAGADO (sem fuligem, nada aceso).
Sem palavra, sem logo, sem número. Os arquivos de material levam o prefixo aterro_ (o plano da variação, 2.5).

    python lab/gera_aterro_sanitario.py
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
TAGS = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "lixo_compactado": ("Lixo Compactado", "Compacted Waste"),
    "manta_de_pead": ("Manta de PEAD", "HDPE Liner"),
    "lodo_seco": ("Lodo Seco", "Dried Sludge"),
    "tampa_de_dreno": ("Tampa de Dreno de Gás", "Gas Vent Cap"),
}
FERRAMENTA = {"lixo_compactado": "shovel", "lodo_seco": "shovel", "tampa_de_dreno": "pickaxe"}
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def rng(nome):
    return np.random.default_rng(zlib.crc32(("aterro_sanitario/" + nome).encode("utf-8")))


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


def base(cor, r, grao):
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    for y in range(16):
        for x in range(16):
            t[y, x, :3] = c + (r.random() - 0.5) * grao
            t[y, x, 3] = 255
    return t


def lixo_compactado():
    """A terra escura do aterro com os pedaços prensados (o plástico, o papel, a lata), de 1 a 3 px, sem rótulo nem letra."""
    r = rng("lixo_compactado")
    t = base((92, 80, 66), r, 18)
    pecas = [(196, 192, 180), (172, 150, 104), (140, 142, 148), (116, 44, 38), (46, 76, 118), (54, 54, 54), (70, 106, 64), (186, 160, 92)]
    for _ in range(22):
        w, h = r.integers(1, 4), r.integers(1, 3)
        y0, x0 = r.integers(0, 16 - h + 1), r.integers(0, 16 - w + 1)
        c = np.array(pecas[r.integers(len(pecas))], float) * (0.7 + 0.3 * r.random())
        t[y0:y0 + h, x0:x0 + w, :3] = c
    for _ in range(10):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] *= 0.6
    return t


def manta():
    """A manta de PEAD: o preto fosco com as rugas (as linhas mais claras, onde a manta dobrou ao sol) e o pó por cima."""
    r = rng("manta")
    t = base((28, 28, 30), r, 6)
    for _ in range(4):
        y, x = r.integers(16), r.integers(16)
        for i in range(r.integers(5, 11)):
            t[(y + i // 3) % 16, (x + i) % 16, :3] += 22
    for _ in range(20):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] = t[y, x, :3] * 0.5 + np.array((128, 118, 100)) * 0.5
    return t


def lodo_seco():
    """O lodo seco do fundo da lagoa: as placas cinza-marrom levantadas nas bordas, as rachaduras escuras entre elas (o barro rachado)."""
    r = rng("lodo_seco")
    t = base((104, 96, 84), r, 10)
    # as rachaduras: as divisas de uma grade torta de placas (Voronoi pelos centros sorteados)
    centros = [(r.uniform(0, 16), r.uniform(0, 16)) for _ in range(7)]
    for y in range(16):
        for x in range(16):
            d = sorted(min(((x - cx) % 16) ** 2, ((cx - x) % 16) ** 2) + min(((y - cy) % 16) ** 2, ((cy - y) % 16) ** 2) for cx, cy in centros)
            if d[1] - d[0] < 6:
                t[y, x, :3] = (58, 52, 46)
            elif d[0] < 3:
                t[y, x, :3] *= 1.08
    return t


def metal(cor, nome, ferrugem):
    r = rng(nome)
    t = base(cor, r, 8)
    for _ in range(ferrugem):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] = (118, 64, 34)
    for _ in range(2):
        x = r.integers(16)
        for y in range(r.integers(0, 5), 16):
            if r.random() < 0.5:
                t[y, x, :3] = t[y, x, :3] * 0.6 + np.array((118, 64, 34)) * 0.4
    return t


def texturas():
    salvar(lixo_compactado(), "lixo_compactado")
    salvar(manta(), "manta_de_pead")
    salvar(lodo_seco(), "lodo_seco")
    salvar(metal((124, 126, 128), "tubo", 6), "aterro_tubo")
    salvar(metal((96, 98, 100), "chapeu", 9), "aterro_chapeu")


def el(de, ate, textura, faces="nsewud"):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    return {"from": list(de), "to": list(ate), "faces": {nomes[f]: {"texture": "#" + textura} for f in faces}}


def cubo(nome):
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + nome}})
    escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": {"": [{"model": NS + "block/" + nome}, {"model": NS + "block/" + nome, "y": 90},
                                                                           {"model": NS + "block/" + nome, "y": 180},
                                                                           {"model": NS + "block/" + nome, "y": 270}]}})
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": NS + "block/" + nome})


def virado(nome, elementos, texturas_do_modelo):
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": texturas_do_modelo,
                                                              "elements": elementos})
    variantes = {}
    for f, y in FACINGS.items():
        v = {"model": NS + "block/" + nome}
        if y:
            v["y"] = y
        variantes[f"facing={f}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": NS + "block/" + nome})


def modelos():
    cubo("lixo_compactado")
    cubo("lodo_seco")
    virado("manta_de_pead", [el((0, 0, 0), (16, 1, 16), "manta")], {"manta": NS + "block/manta_de_pead", "particle": NS + "block/manta_de_pead"})
    tampa = [el((5, 0, 5), (11, 4, 11), "tubo"), el((3.5, 4, 3.5), (12.5, 5, 12.5), "tubo"), el((6, 5, 6), (10, 7.5, 10), "tubo"),
             el((4.5, 7.5, 4.5), (11.5, 8.5, 11.5), "chapeu"), el((6.5, 7.5, 6.5), (9.5, 8, 9.5), "chapeu", "d")]
    virado("tampa_de_dreno", tampa, {"tubo": NS + "block/aterro_tubo", "chapeu": NS + "block/aterro_chapeu", "particle": NS + "block/aterro_tubo"})
    for nome in NOMES:
        escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
            {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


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
        caminho = os.path.join(TAGS, ferramenta + ".json")
        tag = json.load(open(caminho, encoding="utf-8")) if os.path.exists(caminho) else {"replace": False, "values": []}
        for bloco, f in FERRAMENTA.items():
            if f == ferramenta and NS + bloco not in tag["values"]:
                tag["values"].append(NS + bloco)
        with open(caminho, "w", encoding="utf-8", newline="\n") as arq:
            json.dump(tag, arq, indent=2, ensure_ascii=False)
            arq.write("\n")


def conferir():
    erros = []
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        for v in bs["variants"].values():
            for m in v if isinstance(v, list) else [v]:
                caminho = os.path.join(ASSETS, "models", "block", m["model"].split("/")[-1] + ".json")
                if not os.path.exists(caminho):
                    erros.append(f"{nome}: falta o modelo {m['model']}")
                    continue
                for t in json.load(open(caminho, encoding="utf-8")).get("textures", {}).values():
                    if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                        erros.append(f"{caminho}: falta a textura {t}")
        if not os.path.exists(os.path.join(LOOT, nome + ".json")):
            erros.append(f"{nome}: falta o loot")
    if erros:
        raise SystemExit("\n".join(sorted(set(erros))))
    print(f"ok: {len(NOMES)} blocos, {len(ESCRITOS)} arquivos JSON")


if __name__ == "__main__":
    texturas()
    modelos()
    nomes_e_tags()
    conferir()
