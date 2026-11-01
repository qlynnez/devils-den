# -*- coding: utf-8 -*-
"""GERA OS BLOCOS MIÚDOS DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026; mod Carros): as texturas (por código, 16 x 16), os modelos de
bloco, os blockstates, os nomes e a tag da picareta dos quatro BlocoMiudo novos (a FORMA de 0 a 2, a COR de 0 a 3, a FACING; o molde é o
lab/gera_miudos_2c.py). Arte NOSSA, do zero; sem letra, sem marca, sem número de série.

- `cedulas` (o carro-forte arrombado, LA 23): ⚑ A NOTA DE DINHEIRO, o desenho compartilhado (a lista §4: a 3D usa esta arte nas
  cedulas_espalhadas e a costura da caixa registradora também): a nota de papel moeda sem letra nem número, a moldura clara, o guilloché em
  linhas finas, o medalhão oval do meio com o bicho estilizado e as faixas de segurança; UMA ARTE SÓ (nota_de_dinheiro), tingida nas 4 cores
  das notas (a verde, a azul, a laranja e a roxa). As formas: ESPALHADAS no chão (4 notas soltas, de través), o MAÇO com a cinta, AMASSADAS;
- `malote` (o carro-forte: a porta aberta e o arrombado): o saco de lona de valores com o lacre; as formas: fechado, aberto e vazio (murcho),
  rasgado; as cores: o cinza, o bege, o azul e o preto;
- `luminoso_de_taxi` (o táxi, RU 20: o luminoso CAÍDO ao lado do carro): a caixinha do teto com a faixa xadrez preta e branca, sem palavra;
  as formas: de pé, de lado, quebrado (a tampa solta); as cores: o branco, o amarelo, o laranja e o azul-claro;
- `peca_de_bicicleta` (a bicicleta depenada, RU 17: as peças que sobram): a RODA SOLTA deitada (o aro, os raios e o pneu), a RODA EMPENADA e o
  SELIM solto; as cores (o quadro e o selim): o preto, o vermelho, o azul e o verde.

    python lab/gera_miudos_3c.py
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
NS = "devilsden_carros:"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
ESCRITOS = []

BLOCOS = {
    "cedulas": (("espalhadas", "maco", "amassadas"),
                (("verde", (96, 150, 104)), ("azul", (92, 128, 176)), ("laranja", (214, 150, 84)), ("roxa", (150, 112, 168))),
                ("Cédulas", "Banknotes")),
    "malote": (("fechado", "aberto", "rasgado"),
               (("cinza", (128, 128, 124)), ("bege", (176, 160, 124)), ("azul", (60, 80, 120)), ("preto", (46, 46, 46))),
               ("Malote", "Cash bag")),
    "luminoso_de_taxi": (("de_pe", "de_lado", "quebrado"),
                         (("branco", (228, 228, 222)), ("amarelo", (226, 186, 52)), ("laranja", (222, 128, 48)), ("azul_claro", (130, 186, 214))),
                         ("Luminoso de táxi", "Taxi roof sign")),
    "peca_de_bicicleta": (("roda", "roda_empenada", "selim"),
                          (("preta", (40, 40, 40)), ("vermelha", (142, 50, 40)), ("azul", (46, 74, 110)), ("verde", (60, 100, 66))),
                          ("Peça de bicicleta", "Bicycle part")),
}
DE_METAL = ("peca_de_bicicleta",)


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    caminho = os.path.join(pasta, nome + ".json")
    with open(caminho, "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(caminho)


def tex(nome):
    return NS + "block/" + nome


def salvar(arr, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"))


def rng(nome):
    return np.random.default_rng(zlib.crc32(("miudos_3c/" + nome).encode("utf-8")))


def base(nome, cor, grao=10):
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    t[..., :3] = np.array(cor, float) + (r.random((16, 16, 1)) - 0.5) * grao
    t[..., 3] = 255
    return t


def nota_de_dinheiro(cor, nome):
    """⚑ A NOTA DE DINHEIRO (o desenho compartilhado da lista §4: a 3D usa esta função): 16 x 16, a nota inteira no meio (14 x 8 px), sem letra
    nem número: a moldura clara, o fundo na cor da nota com o guilloché, o medalhão oval com o bicho (a silhueta escura de um peixe-boi, sem
    rosto) e a faixa de segurança; fora da nota, transparente."""
    r = rng("nota/" + nome)
    t = np.zeros((16, 16, 4), float)
    c = np.array(cor, float)
    y0, y1, x0, x1 = 4, 12, 1, 15
    t[y0:y1, x0:x1, :3] = c + (r.random((y1 - y0, x1 - x0, 1)) - 0.5) * 8
    t[y0:y1, x0:x1, 3] = 255
    # a moldura clara e o guilloché (as linhas finas onduladas, um tom mais claro)
    t[y0, x0:x1, :3] = t[y1 - 1, x0:x1, :3] = np.minimum(255, c * 1.3)
    t[y0:y1, x0, :3] = t[y0:y1, x1 - 1, :3] = np.minimum(255, c * 1.3)
    for x in range(x0 + 1, x1 - 1):
        y = y0 + 2 + int(round(1.2 * np.sin(x * 0.9)))
        t[y, x, :3] = np.minimum(255, c * 1.18)
    # o medalhão oval à direita, mais claro, com o bicho escuro
    yy, xx = np.mgrid[0:16, 0:16]
    oval = ((xx - 10.5) / 2.6) ** 2 + ((yy - 7.5) / 2.4) ** 2 <= 1
    t[oval, :3] = np.minimum(255, c * 1.35 + 20)
    bicho = (((xx - 10.5) / 1.6) ** 2 + ((yy - 8.0) / 0.9) ** 2 <= 1)
    t[bicho, :3] = c * 0.45
    # a faixa de segurança (a tira escura vertical) e o quadradinho do canto
    t[y0 + 1:y1 - 1, 5, :3] = c * 0.6
    t[y0 + 1:y0 + 3, 2:4, :3] = c * 0.7
    # o desgaste: uns pixels mais claros (o papel gasto)
    gasto = (r.random((16, 16)) < 0.06) & (t[..., 3] > 0)
    t[gasto, :3] = np.minimum(255, t[gasto, :3] + 30)
    return t


def textura(bloco, nome_cor, cor):
    if bloco == "cedulas":
        return nota_de_dinheiro(cor, nome_cor)
    r = rng(bloco + "/" + nome_cor)
    t = base(bloco + nome_cor, cor, 12)
    yy, xx = np.mgrid[0:16, 0:16]
    if bloco == "malote":
        # a lona: a trama fina e o lacre vermelho no meio de cima
        trama = (yy + xx) % 2 == 0
        t[trama, :3] *= 0.92
        t[1:3, 6:10, :3] = (168, 40, 34)
    elif bloco == "luminoso_de_taxi":
        # a faixa xadrez preta e branca no meio, sem palavra
        for x in range(16):
            for y in (6, 7, 8, 9):
                t[y, x, :3] = (236, 236, 230) if (x // 2 + (y - 6) // 2) % 2 == 0 else (32, 32, 32)
    else:
        # a peça de bicicleta: o quadro na cor, o aro de alumínio e o pneu preto (a borda)
        d = np.hypot(xx - 7.5, yy - 7.5)
        t[(d > 6.2), :3] = (30, 30, 32)
        t[(d > 5.2) & (d <= 6.2), :3] = (168, 170, 172)
    poeira = r.random((16, 16)) < 0.08
    t[poeira, :3] = t[poeira, :3] * 0.7 + np.array((150, 144, 132)) * 0.3
    return t


def caixa(de, ate, textura, faces=("north", "south", "east", "west", "up", "down"), rot=None):
    """Um elemento do modelo de bloco: o UV de cada face recortado da caixa (o molde do gera_miudos_2c)."""
    x0, y0, z0 = de
    x1, y1, z1 = ate
    uv = {"north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0],
          "west": [z0, 16 - y1, z1, 16 - y0], "up": [x0, z0, x1, z1], "down": [x0, 16 - z1, x1, 16 - z0]}
    e = {"from": list(de), "to": list(ate), "faces": {f: {"texture": textura, "uv": [round(v, 3) for v in uv[f]]} for f in faces}}
    if rot:
        e["rotation"] = rot
    return e


def formas(bloco):
    t = "#" + bloco
    if bloco == "cedulas":
        nota = lambda x, z, ang: caixa((x, 0, z), (x + 7, 0.2, z + 4), t, ("up", "down"),
                                         {"origin": [x + 3.5, 0, z + 2], "axis": "y", "angle": ang})
        return {"espalhadas": [nota(1, 2, 22.5), nota(7, 4, -22.5), nota(3, 9, 0), nota(8, 10, 22.5)],
                "maco": [caixa((4, 0, 5), (12, 2, 9.5), t, ("up", "down", "north", "south", "east", "west")),
                         caixa((7, 0, 4.8), (9, 2.2, 9.7), "#cinta")],
                "amassadas": [caixa((3, 0, 4), (6, 1.5, 7), t), caixa((8, 0, 6), (11, 1.2, 9), t), caixa((5, 0, 10), (7.5, 1, 12.5), t)]}
    if bloco == "malote":
        return {"fechado": [caixa((4, 0, 5), (12, 6, 11), t), caixa((6.5, 6, 7.5), (9.5, 7, 8.5), t)],
                "aberto": [caixa((3, 0, 4), (13, 1.5, 12), t)],
                "rasgado": [caixa((4, 0, 5), (12, 3.5, 11), t), caixa((10, 0, 9), (14, 0.5, 13), t)]}
    if bloco == "luminoso_de_taxi":
        return {"de_pe": [caixa((4, 0, 6), (12, 3, 10), t)],
                "de_lado": [caixa((5, 0, 6), (8, 8, 10), t)],
                "quebrado": [caixa((4, 0, 6), (12, 1.5, 10), t), caixa((9, 0, 2), (13, 0.5, 5), t, rot={"origin": [11, 0, 3.5], "axis": "y",
                                                                                                   "angle": 22.5})]}
    roda = [caixa((1, 0, 7.5), (15, 1, 8.5), t), caixa((7.5, 0, 1), (8.5, 1, 15), t), caixa((2, 0, 2), (14, 1, 14), t, ("up", "down"))]
    empenada = [caixa((2, 0, 2), (14, 1, 14), t, ("up", "down"), {"origin": [8, 0, 8], "axis": "x", "angle": 22.5}),
                caixa((1, 0, 7.5), (15, 1, 8.5), t, rot={"origin": [8, 0, 8], "axis": "z", "angle": -22.5})]
    selim = [caixa((5, 0, 5), (11, 2, 12), "#selim"), caixa((7.5, 0, 11), (8.5, 1, 15), "#aco")]
    return {"roda": roda, "roda_empenada": empenada, "selim": selim}


def gerar():
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    cinta = base("cinta", (214, 206, 180), 6)
    salvar(cinta, "m3c_cinta")
    aco = base("aco", (150, 150, 146), 10)
    salvar(aco, "m3c_aco")
    for bloco, (nomes_formas, cores, _) in BLOCOS.items():
        for nome_cor, cor in cores:
            salvar(textura(bloco, nome_cor, cor), f"{bloco}_{nome_cor}")
        fs = formas(bloco)
        variantes = {}
        for i, forma in enumerate(nomes_formas):
            escrever(pasta_m, f"{bloco}_{forma}", {"parent": "minecraft:block/block", "textures": {"particle": "#" + bloco}, "elements": fs[forma]})
            for j, (nome_cor, cor) in enumerate(cores):
                t = {bloco: tex(f"{bloco}_{nome_cor}"), "cinta": tex("m3c_cinta"), "aco": tex("m3c_aco"), "selim": tex(f"{bloco}_{nome_cor}")}
                escrever(pasta_m, f"{bloco}_{forma}_{nome_cor}", {"parent": NS + f"block/{bloco}_{forma}", "textures": t})
                for facing, y in FACINGS.items():
                    v = {"model": NS + f"block/{bloco}_{forma}_{nome_cor}"}
                    if y:
                        v["y"] = y
                    variantes[f"cor={j},facing={facing},forma={i}"] = v
        escrever(pasta_bs, bloco, {"variants": variantes})


def nomes_e_tag():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, (_, _, nomes) in BLOCOS.items():
            dados.setdefault("block.devilsden_carros." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag_p = os.path.join(DESTINO, "data", "minecraft", "tags", "blocks", "mineable", "pickaxe.json")
    tag = json.load(open(tag_p, encoding="utf-8"))
    for bloco in DE_METAL:
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(tag_p, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


if __name__ == "__main__":
    gerar()
    nomes_e_tag()
    print(f"{len(ESCRITOS)} JSON escritos")
