# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA ENERGIA (a atualizacao de variacao, a frente 1E, 17/10/2026; mod Ruinas; proposta do agente): a textura 16 x 16
(por codigo), o modelo de bloco e de item, o blockstate, o loot, os nomes (pt_br e en_us) e as tags de ferramenta de:
- o POSTE DE MADEIRA (o eucalipto tratado de 6 px, cinza do sol, as rachaduras ao comprido; o toco com as lascas claras; o deitado no
  chao), e o alto dele dobrado (o POSTE DE MADEIRA TORTO, meia e forte, no molde do poste_torto de metal);
- a CRUZETA (a travessa de madeira escura de 3 blocos, com os isoladores de porcelana encardida: o meio com o alto do tronco e a ponta);
- o ISOLADOR do poste de metal da rede (a mao-francesa curta com os dois isoladores, no alto do cotovelo);
- a VIGA DIAGONAL dos bracos da torre de alta tensao (a viga de metal girada 45 graus, de canto a canto) e a PONTA DA TORRE (o mastro
  do para-raios), com a textura da viga_de_metal de hoje (o mesmo objeto: um desenho por objeto real).
Os arquivos novos levam o id do bloco ou o prefixo energia_ (o plano da variacao, 2.5): nenhum arquivo que ja existe e' reescrito (as
tags e os nomes so' acrescentam, pelo setdefault). Sem palavra, sem pictograma, sem fogo.

    python lab/gera_energia.py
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
TAGS = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable")
NS = "devilsden_ruinas:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
NOMES = {
    "poste_de_madeira": ("Poste de Madeira", "Wooden Utility Pole"),
    "poste_de_madeira_torto": ("Poste de Madeira Torto", "Leaning Wooden Pole"),
    "cruzeta": ("Cruzeta", "Crossarm"),
    "isolador_do_poste": ("Isolador do Poste", "Pole Insulator"),
    "viga_diagonal": ("Viga Diagonal", "Diagonal Beam"),
    "ponta_da_torre": ("Ponta da Torre", "Tower Peak"),
}
FERRAMENTA = {"poste_de_madeira": "axe", "poste_de_madeira_torto": "axe", "cruzeta": "axe", "isolador_do_poste": "pickaxe",
              "viga_diagonal": "pickaxe", "ponta_da_torre": "pickaxe"}
# quantos estados cada blockstate tem (a conferencia)
ESTADOS = {"poste_de_madeira": 6, "poste_de_madeira_torto": 8, "cruzeta": 8, "isolador_do_poste": 4, "viga_diagonal": 4, "ponta_da_torre": 4}
ESCRITOS = []
# os arquivos que ja' existiam antes deste gerador (os de hoje): nunca reescritos
NOVOS_TEXTURAS = ["poste_de_madeira", "poste_de_madeira_topo", "energia_lascas", "cruzeta", "energia_porcelana", "isolador_do_poste"]


def escrever(pasta, nome, obj):
    # a autoauditoria final da decoracao parte 3 (13/11/2026): a UV de fora do quadro le o vizinho no atlas (o roxo e preto); o modelo sai
    # com a UV explicita nas faces de fora e e' recusado se ainda sobrar uma (docs/aprendizados/a-uv-fora-do-quadro-le-o-vizinho.md)
    uv_no_quadro.no_escritor(nome, obj)
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def rng(nome):
    return np.random.default_rng(zlib.crc32(("energia/" + nome).encode("utf-8")))


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


# ============================================================================================== as texturas
def madeira_tratada():
    """O lado do poste: o eucalipto tratado que o sol deixou cinza-acastanhado, as fibras ao comprido (as colunas um pouco desencontradas),
    as rachaduras finas de cima a baixo (2 ou 3, nunca retas de ponta a ponta: param e recomecam) e os pontos de sujeira em baixo."""
    r = rng("madeira")
    t = np.zeros((16, 16, 4), float)
    base = np.array((112, 100, 84), float)
    tons = [0.9 + 0.2 * r.random() for _ in range(16)]
    for y in range(16):
        for x in range(16):
            v = base * tons[x] + (r.random() - 0.5) * 10
            # o veio: uma ondinha que corre ao comprido
            if (x * 3 + y // 4) % 7 == 0:
                v = v * 0.9
            t[y, x, :3] = v
            t[y, x, 3] = 255
    for cx in (3, 9, 13):
        y0 = int(r.integers(0, 5))
        y1 = int(r.integers(10, 16))
        for y in range(y0, y1):
            x = cx + (1 if (y // 5) % 2 and cx < 15 else 0)
            t[y, x, :3] = t[y, x, :3] * 0.55
    # a sujeira de baixo (os respingos de barro: pontos, nunca mancha grande)
    for _ in range(9):
        x = int(r.integers(0, 16))
        y = int(r.integers(11, 16))
        t[y, x, :3] = t[y, x, :3] * 0.78
    salvar(t, "poste_de_madeira")


def topo_da_madeira():
    """O topo (a ponta serrada): os aneis em volta do meio, o cerne mais escuro e uma rachadura do meio para fora."""
    r = rng("topo")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            anel = 0.88 if int(d * 1.3) % 2 == 0 else 1.0
            cerne = 0.8 if d < 2.2 else 1.0
            v = np.array((128, 112, 90), float) * anel * cerne + (r.random() - 0.5) * 8
            t[y, x, :3] = v
            t[y, x, 3] = 255
    for i in range(7):
        t[7 + i // 3, 8 + i, :3] *= 0.6
    salvar(t, "poste_de_madeira_topo")


def lascas():
    """As lascas do toco (a madeira de dentro, mais clara e amarelada, com as fibras arrancadas)."""
    r = rng("lascas")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((168, 146, 108), float) * (0.85 + 0.25 * r.random())
            if x % 3 == 0:
                v = v * 0.85
            t[y, x, :3] = v
            t[y, x, 3] = 255
    salvar(t, "energia_lascas")


def cruzeta():
    """A travessa: madeira mais escura (o creosoto antigo), o veio deitado, os furos dos parafusos com o escorrido de ferrugem (linha, nunca
    mancha)."""
    r = rng("cruzeta")
    t = np.zeros((16, 16, 4), float)
    base = np.array((86, 72, 58), float)
    for y in range(16):
        for x in range(16):
            v = base * (0.92 + 0.16 * r.random())
            if (y * 2 + x // 5) % 5 == 0:
                v = v * 0.88
            t[y, x, :3] = v
            t[y, x, 3] = 255
    for fx in (4, 11):
        t[7, fx, :3] = (40, 34, 30)
        for y in range(8, 8 + int(r.integers(2, 5))):
            t[y, fx, :3] = t[y, fx, :3] * 0.5 + np.array((120, 60, 30)) * 0.5
    salvar(t, "cruzeta")


def porcelana():
    """O isolador: a porcelana branco-encardida, as saias com a sombra embaixo, o pó marrom na parte de cima."""
    r = rng("porcelana")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((198, 194, 182), float) * (0.92 + 0.1 * r.random())
            if y % 4 == 3:
                v = v * 0.72
            if y < 3 and r.random() < 0.5:
                v = v * 0.8 + np.array((90, 70, 50)) * 0.2
            t[y, x, :3] = v
            t[y, x, 3] = 255
    salvar(t, "energia_porcelana")


def isolador():
    """A mao-francesa do isolador: o aco galvanizado gasto (cinza), os pontos de ferrugem e um escorrido fino."""
    r = rng("isolador")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((132, 134, 132), float) * (0.88 + 0.16 * r.random())
            t[y, x, :3] = v
            t[y, x, 3] = 255
    for _ in range(10):
        x = int(r.integers(0, 16))
        y = int(r.integers(0, 16))
        t[y, x, :3] = (118, 74, 44)
    for y in range(6, 12):
        t[y, 10, :3] = t[y, 10, :3] * 0.5 + np.array((112, 70, 40)) * 0.5
    salvar(t, "isolador_do_poste")


# ============================================================================================== os modelos
def face(tex, uv=None):
    f = {"texture": "#" + tex}
    if uv:
        f["uv"] = uv
    return f


def el(de, ate, tex, faces="nsewud", rot=None, uvs=None, tex_topo=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    e = {"from": list(de), "to": list(ate), "faces": {}}
    for f in faces:
        t = tex_topo if tex_topo and f in "ud" else tex
        e["faces"][nomes[f]] = face(t, (uvs or {}).get(f))
    if rot:
        e["rotation"] = rot
    return e


def modelo(nome, texturas, elementos, particula=None):
    tx = {k: NS + "block/" + v for k, v in texturas.items()}
    tx["particle"] = NS + "block/" + (particula or list(texturas.values())[0])
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": tx, "elements": elementos})


def item_e_loot(nome, modelo_do_item):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": NS + "block/" + modelo_do_item})
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def isolador_de_porcelana(cx, y0, cz):
    """Um isolador de pino: o corpo de 2 px e duas saias de 3 px (a de baixo maior)."""
    return [el((cx - 1, y0, cz - 1), (cx + 1, y0 + 4, cz + 1), "porcelana"),
            el((cx - 1.5, y0 + 1, cz - 1.5), (cx + 1.5, y0 + 1.75, cz + 1.5), "porcelana"),
            el((cx - 1.25, y0 + 2.5, cz - 1.25), (cx + 1.25, y0 + 3.1, cz + 1.25), "porcelana")]


def modelos():
    # ------------------------------------------------------------------ o poste de madeira: em pe, o toco, o deitado
    modelo("poste_de_madeira", {"lado": "poste_de_madeira", "topo": "poste_de_madeira_topo"},
           [el((5, 0, 5), (11, 16, 11), "lado", "nsew", uvs={f: [5, 0, 11, 16] for f in "nsew"}),
            el((5, 0, 5), (11, 16, 11), "topo", "ud", uvs={f: [5, 5, 11, 11] for f in "ud"})])
    # o toco: o tronco ate 11 e as lascas de 1 px subindo das beiras, desencontradas
    toco = [el((5, 0, 5), (11, 11, 11), "lado", "nsew", uvs={f: [5, 5, 11, 16] for f in "nsew"}),
            el((5, 0, 5), (11, 11, 11), "lascas", "ud", uvs={f: [5, 5, 11, 11] for f in "ud"}),
            el((5, 11, 5), (7, 14, 6.5), "lascas"), el((8.5, 11, 9.5), (11, 13, 11), "lascas"),
            el((9.5, 11, 5), (11, 12.5, 7.5), "lascas"), el((5, 11, 8.5), (6.5, 12, 11), "lascas")]
    modelo("poste_de_madeira_toco", {"lado": "poste_de_madeira", "lascas": "energia_lascas"}, toco)
    # o deitado (ao longo de z): no chao (y de 0 a 6), as pontas com os aneis
    modelo("poste_de_madeira_deitado", {"lado": "poste_de_madeira", "topo": "poste_de_madeira_topo"},
           [el((5, 0, 0), (11, 6, 16), "lado", "ewud", uvs={"e": [0, 5, 16, 11], "w": [0, 5, 16, 11], "u": [5, 0, 11, 16], "d": [5, 0, 11, 16]}),
            el((5, 0, 0), (11, 6, 16), "topo", "ns", uvs={f: [5, 5, 11, 11] for f in "ns"})])
    variantes = {}
    for forma in ("reto", "toco"):
        variantes[f"axis=y,forma={forma}"] = {"model": NS + "block/" + ("poste_de_madeira" if forma == "reto" else "poste_de_madeira_toco")}
        variantes[f"axis=z,forma={forma}"] = {"model": NS + "block/poste_de_madeira_deitado"}
        variantes[f"axis=x,forma={forma}"] = {"model": NS + "block/poste_de_madeira_deitado", "y": 90}
    escrever(os.path.join(ASSETS, "blockstates"), "poste_de_madeira", {"variants": variantes})
    item_e_loot("poste_de_madeira", "poste_de_madeira")
    # ------------------------------------------------------------------ o alto torto (o molde do poste_torto: 22,5 e 45 graus para o norte)
    for incl, ang, alto in (("meia", -22.5, 24), ("forte", -45, 22.63)):
        modelo(f"poste_de_madeira_torto_{incl}", {"lado": "poste_de_madeira", "topo": "poste_de_madeira_topo", "lascas": "energia_lascas"}, [
            el((5, 0, 5), (11, 16, 11), "lado", "nsew", rot={"origin": [8, 0, 8], "axis": "x", "angle": ang}, uvs={f: [5, 0, 11, 16] for f in "nsew"}),
            el((5, 16, 5), (11, alto, 11), "lado", "nsewu", rot={"origin": [8, 0, 8], "axis": "x", "angle": ang},
               uvs={**{f: [5, 0, 11, alto - 16] for f in "nsew"}, "u": [5, 5, 11, 11]}),
            el((4.5, -0.5, 4.5), (11.5, 2, 11.5), "lascas", "nsewu")])
    variantes = {}
    for f, y in FACINGS.items():
        for incl in ("meia", "forte"):
            v = {"model": NS + f"block/poste_de_madeira_torto_{incl}"}
            if y:
                v["y"] = y
            variantes[f"facing={f},inclinacao={incl}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), "poste_de_madeira_torto", {"variants": variantes})
    item_e_loot("poste_de_madeira_torto", "poste_de_madeira_torto_meia")
    # ------------------------------------------------------------------ a cruzeta (olhando para o norte: a travessa ao longo de z)
    meio = [el((5, 0, 5), (11, 13, 11), "lado", "nsew", uvs={f: [5, 3, 11, 16] for f in "nsew"}),
            el((5, 0, 5), (11, 13, 11), "topo", "ud", uvs={f: [5, 5, 11, 11] for f in "ud"}),
            el((6.5, 9, 0), (9.5, 12, 16), "travessa")] + isolador_de_porcelana(8, 13, 8)
    modelo("cruzeta_meio", {"lado": "poste_de_madeira", "topo": "poste_de_madeira_topo", "travessa": "cruzeta", "porcelana": "energia_porcelana"}, meio,
           particula="cruzeta")
    # a mao-francesa da ponta: a escora fina que desce da travessa para o lado de dentro
    ponta = [el((6.5, 9, 3), (9.5, 12, 16), "travessa")] + isolador_de_porcelana(8, 12, 8)
    modelo("cruzeta_ponta", {"travessa": "cruzeta", "porcelana": "energia_porcelana"}, ponta, particula="cruzeta")
    variantes = {}
    for f, y in FACINGS.items():
        for parte in ("meio", "ponta"):
            v = {"model": NS + f"block/cruzeta_{parte}"}
            if y:
                v["y"] = y
            variantes[f"facing={f},parte={parte}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), "cruzeta", {"variants": variantes})
    item_e_loot("cruzeta", "cruzeta_meio")
    # ------------------------------------------------------------------ o isolador do poste de metal (a mao-francesa ao longo de z)
    iso = [el((6, 0, 6), (10, 3, 10), "ferro"), el((7, 3, 2), (9, 5, 14), "ferro")] + isolador_de_porcelana(8, 5, 4) + isolador_de_porcelana(8, 5, 12)
    modelo("isolador_do_poste", {"ferro": "isolador_do_poste", "porcelana": "energia_porcelana"}, iso)
    estados_da_facing("isolador_do_poste", "isolador_do_poste")
    item_e_loot("isolador_do_poste", "isolador_do_poste")
    # ------------------------------------------------------------------ a viga diagonal (a viga de 4 px de canto a canto: 45 graus em y)
    modelo("viga_diagonal", {"viga": "viga_de_metal"}, [
        el((6, 6, -3.31), (10, 10, 19.31), "viga", "nsewud", rot={"origin": [8, 8, 8], "axis": "y", "angle": 45},
           uvs={"n": [6, 6, 10, 10], "s": [6, 6, 10, 10], "e": [0, 6, 16, 10], "w": [0, 6, 16, 10], "u": [6, 0, 10, 16], "d": [6, 0, 10, 16]})])
    estados_da_facing("viga_diagonal", "viga_diagonal")
    item_e_loot("viga_diagonal", "viga_diagonal")
    # ------------------------------------------------------------------ a ponta da torre (o mastro e o para-raios)
    modelo("ponta_da_torre", {"viga": "viga_de_metal"}, [
        el((6, 0, 6), (10, 12, 10), "viga", uvs={f: [6, 0, 10, 12] for f in "nsew"}),
        el((7, 12, 7), (9, 16, 9), "viga"), el((5.5, 10, 5.5), (10.5, 11, 10.5), "viga")])
    estados_da_facing("ponta_da_torre", "ponta_da_torre")
    item_e_loot("ponta_da_torre", "ponta_da_torre")


def estados_da_facing(nome, modelo_):
    variantes = {}
    for f, y in FACINGS.items():
        v = {"model": NS + "block/" + modelo_}
        if y:
            v["y"] = y
        variantes[f"facing={f}"] = v
    escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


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
        os.makedirs(os.path.dirname(caminho), exist_ok=True)
        with open(caminho, "w", encoding="utf-8", newline="\n") as arq:
            json.dump(tag, arq, indent=2, ensure_ascii=False)
            arq.write("\n")


def conferir():
    erros = []
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if len(bs["variants"]) != ESTADOS[nome]:
            erros.append(f"{nome}: {len(bs['variants'])} estados, esperava {ESTADOS[nome]}")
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
    print(f"ok: {len(NOMES)} blocos, {len(ESCRITOS)} arquivos JSON, {len(NOVOS_TEXTURAS)} texturas")


if __name__ == "__main__":
    madeira_tratada()
    topo_da_madeira()
    lascas()
    cruzeta()
    porcelana()
    isolador()
    modelos()
    # a frente 3O da decoracao parte 3 (31/10/2026): a industria e a energia por fora, a mina e a cerca (o lab/obras_3o.py)
    import sys

    import obras_3o

    obras_3o.gerar(sys.modules[__name__])
    nomes_e_tags()
    conferir()
