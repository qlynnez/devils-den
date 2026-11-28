# -*- coding: utf-8 -*-
"""GERA OS BLOCOS MIÚDOS DA FRENTE 4C (a decoração parte 3, a onda 4, 05/11/2026; mod Carros): as texturas (por código, 16 x 16), os modelos de
bloco, os blockstates, os nomes e a tag da picareta dos quatro BlocoMiudo novos (a FORMA de 0 a 2, a COR de 0 a 3, a FACING; o molde é o
lab/gera_miudos_3c.py). Arte NOSSA, do zero; sem letra, sem marca, sem número de série.

- `caixa_de_isopor` (AE 27; ⚑ o desenho compartilhado: o BlocoMiudo no Carros, a decoração empresta pelo BlocosCarros): a caixa de isopor
  branca com as bolinhas do isopor e a FITA marrom na tampa; as formas: FECHADA com a fita, ABERTA (a tampa encostada do lado, o fundo à
  mostra), QUEBRADA com os farelos (os cacos e as bolinhas soltas); as cores: a branca, a encardida, a amarelada e a cinza (a velha);
- `calco_de_roda` (AE 29; o desenho nasce no `caca_em_manutencao`): o par de calços de cunha (3 degraus) com a CORDA entre eles; as formas: o
  PAR AMARRADO, o PAR SOLTO (os dois de través, a corda largada) e UM SÓ; as cores: a madeira, o amarelo, a borracha preta e o laranja;
- `rolo_de_mangueira` (EM 37, o que caiu da persiana): o rolo da mangueira de lona com as voltas e o engate de metal; as formas: DEITADO, EM
  PÉ (de lado) e DESENROLADO (o rolo e a ponta solta); as cores: a lona bege, a branca, a vermelha e a amarela;
- `cilindro_de_ar` (EM 37): o cilindro do ar respirável com a válvula e o manômetro; as formas: DEITADO, EM PÉ e COM A MÁSCARA (deitado, a
  máscara caída ao lado); as cores: o branco, o amarelo, o cinza e o vermelho.

    python lab/gera_miudos_4c.py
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
    "caixa_de_isopor": (("fechada", "aberta", "quebrada"),
                        (("branca", (232, 232, 226)), ("encardida", (196, 192, 178)), ("amarelada", (222, 208, 160)), ("cinza", (170, 170, 164))),
                        ("Caixa de isopor", "Styrofoam box")),
    "calco_de_roda": (("par_amarrado", "par_solto", "um_so"),
                      (("madeira", (150, 110, 70)), ("amarelo", (214, 178, 52)), ("borracha", (44, 44, 44)), ("laranja", (214, 108, 40))),
                      ("Calço de roda", "Wheel chock")),
    "rolo_de_mangueira": (("deitado", "em_pe", "desenrolado"),
                          (("bege", (190, 168, 128)), ("branca", (222, 220, 210)), ("vermelha", (170, 52, 42)), ("amarela", (214, 182, 60))),
                          ("Rolo de mangueira", "Hose roll")),
    "cilindro_de_ar": (("deitado", "em_pe", "com_mascara"),
                       (("branco", (220, 218, 208)), ("amarelo", (210, 176, 54)), ("cinza", (140, 142, 140)), ("vermelho", (168, 48, 40))),
                       ("Cilindro de ar", "Air cylinder")),
}
DE_METAL = ("cilindro_de_ar",)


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
    return np.random.default_rng(zlib.crc32(("miudos_4c/" + nome).encode("utf-8")))


def base(nome, cor, grao=10):
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    t[..., :3] = np.array(cor, float) + (r.random((16, 16, 1)) - 0.5) * grao
    t[..., 3] = 255
    return t


def textura(bloco, nome_cor, cor):
    r = rng(bloco + "/" + nome_cor)
    t = base(bloco + nome_cor, cor, 10)
    yy, xx = np.mgrid[0:16, 0:16]
    c = np.array(cor, float)
    if bloco == "caixa_de_isopor":
        # as bolinhas do isopor (os pontos um pouco mais claros e mais escuros) e a fita marrom no meio
        bolinhas = r.random((16, 16)) < 0.35
        t[bolinhas, :3] = np.minimum(255, t[bolinhas, :3] * 1.06)
        sombra = r.random((16, 16)) < 0.12
        t[sombra, :3] *= 0.88
        t[7:9, :, :3] = (150, 110, 64)
    elif bloco == "calco_de_roda":
        if nome_cor == "madeira":
            # os veios da madeira
            veio = (yy * 3 + (xx // 5)) % 5 == 0
            t[veio, :3] *= 0.82
        elif nome_cor == "borracha":
            # as ranhuras da borracha
            t[(xx % 3) == 0, :3] *= 0.7
        else:
            # o calço pintado, as faixas de alerta escuras na diagonal
            t[((xx + yy) // 3) % 3 == 0, :3] = (40, 40, 40)
    elif bloco == "rolo_de_mangueira":
        # as voltas da mangueira: os anéis concêntricos (a linha escura de cada volta) e o miolo escuro
        d = np.hypot(yy - 7.5, xx - 7.5)
        volta = (np.floor(d * 1.3) % 2 == 1)
        t[volta, :3] *= 0.74
        t[d < 2.2, :3] = (52, 48, 42)
    else:
        # o cilindro: a faixa do ombro mais escura, a etiqueta clara sem letra e o brilho do metal
        t[2:4, :, :3] = c * 0.62
        t[8:12, 4:12, :3] = np.minimum(255, c * 0.3 + 160)
        t[:, 13, :3] = np.minimum(255, t[:, 13, :3] + 26)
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


def cunha(x0, z0, t, giro=None):
    """O calço de cunha (3 degraus, 3 x 5 x 3 px), a face alta para +z (a roda)."""
    r = {"origin": [x0 + 1.5, 0, z0 + 2.5], "axis": "y", "angle": giro} if giro else None
    return [caixa((x0, 0, z0), (x0 + 3, 1, z0 + 5), t, rot=r), caixa((x0, 1, z0 + 1.5), (x0 + 3, 2, z0 + 5), t, rot=r),
            caixa((x0, 2, z0 + 3), (x0 + 3, 3, z0 + 5), t, rot=r)]


def formas(bloco):
    t = "#" + bloco
    if bloco == "caixa_de_isopor":
        return {"fechada": [caixa((3, 0, 4), (13, 7, 12), t), caixa((3.5, 7, 4.5), (12.5, 8, 11.5), t)],
                "aberta": [caixa((3, 0, 4), (13, 1, 12), t), caixa((3, 1, 4), (4, 7, 12), t), caixa((12, 1, 4), (13, 7, 12), t),
                           caixa((4, 1, 4), (12, 7, 5), t), caixa((4, 1, 11), (12, 7, 12), t), caixa((4, 1, 5), (12, 1.5, 11), "#fundo"),
                           caixa((13.5, 0, 3), (14.5, 9, 13), t, rot={"origin": [14, 0, 8], "axis": "z", "angle": -22.5})],
                "quebrada": [caixa((3, 0, 4), (11, 4, 11), t), caixa((11, 0, 9), (14, 2.5, 13), t, rot={"origin": [12.5, 0, 11], "axis": "y",
                                                                                                         "angle": 22.5}),
                             caixa((2, 0, 12), (5, 1.5, 14.5), t), caixa((7, 0, 12.5), (8, 0.6, 13.5), t), caixa((12, 0, 3), (13, 0.6, 4), t),
                             caixa((5, 0, 2), (6, 0.6, 3), t)]}
    if bloco == "calco_de_roda":
        corda = caixa((5, 0, 7.5), (11, 0.5, 8.5), "#corda")
        return {"par_amarrado": cunha(2, 5.5, t) + cunha(11, 5.5, t) + [corda],
                "par_solto": cunha(2, 2, t, 22.5) + cunha(10, 8, t, -22.5) + [caixa((5, 0, 5), (10, 0.5, 6), "#corda", rot={"origin": [7.5, 0, 5.5],
                                                                                                                           "axis": "y", "angle": 22.5})],
                "um_so": cunha(6.5, 5.5, t)}
    if bloco == "rolo_de_mangueira":
        deitado = [caixa((4, 0, 4), (12, 2.5, 12), t, ("up", "down", "north", "south", "east", "west")), caixa((5, 0, 3), (11, 2.5, 4), t),
                   caixa((5, 0, 12), (11, 2.5, 13), t), caixa((3, 0, 5), (4, 2.5, 11), t), caixa((12, 0, 5), (13, 2.5, 11), t),
                   caixa((12.5, 0, 7), (14.5, 1.5, 9), "#engate")]
        em_pe = [caixa((6.5, 0, 4), (9.5, 10, 12), t), caixa((6.5, 1, 3), (9.5, 9, 4), t), caixa((6.5, 1, 12), (9.5, 9, 13), t),
                 caixa((7, 0, 12.5), (9, 2, 14.5), "#engate")]
        solto = [caixa((2, 0, 3), (9, 2.5, 10), t), caixa((9, 0, 6), (15, 1, 7.5), t), caixa((13.5, 0, 7.5), (15, 1, 13), t),
                 caixa((13, 0, 13), (15.5, 1.5, 15), "#engate")]
        return {"deitado": deitado, "em_pe": em_pe, "desenrolado": solto}
    deitado = [caixa((3, 0, 6), (12, 3.5, 9.5), t), caixa((12, 0.5, 6.5), (13.5, 3, 9), "#metal"), caixa((13.5, 1, 7), (15, 2.5, 8.5), "#metal")]
    em_pe = [caixa((6, 0, 6), (9.5, 10, 9.5), t), caixa((6.5, 10, 6.5), (9, 11.5, 9), "#metal"), caixa((7, 11.5, 7), (8.5, 13, 8.5), "#metal")]
    mascara = deitado + [caixa((3, 0, 11), (7, 1.5, 14.5), "#mascara"), caixa((4, 0, 10), (5, 0.6, 11), "#metal")]
    return {"deitado": deitado, "em_pe": em_pe, "com_mascara": mascara}


def gerar():
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    extras = {
        "m4c_corda": base("corda", (176, 156, 108), 8),
        "m4c_engate": base("engate", (160, 160, 154), 10),
        "m4c_metal": base("metal", (120, 122, 120), 10),
        "m4c_mascara": base("mascara", (36, 36, 38), 6),
        "m4c_fundo_isopor": base("fundo", (206, 204, 196), 8),
    }
    for nome, arr in extras.items():
        salvar(arr, nome)
    for bloco, (nomes_formas, cores, _) in BLOCOS.items():
        for nome_cor, cor in cores:
            salvar(textura(bloco, nome_cor, cor), f"{bloco}_{nome_cor}")
        fs = formas(bloco)
        variantes = {}
        for i, forma in enumerate(nomes_formas):
            escrever(pasta_m, f"{bloco}_{forma}", {"parent": "minecraft:block/block", "textures": {"particle": "#" + bloco}, "elements": fs[forma]})
            for j, (nome_cor, cor) in enumerate(cores):
                t = {bloco: tex(f"{bloco}_{nome_cor}"), "corda": tex("m4c_corda"), "engate": tex("m4c_engate"), "metal": tex("m4c_metal"),
                     "mascara": tex("m4c_mascara"), "fundo": tex("m4c_fundo_isopor")}
                escrever(pasta_m, f"{bloco}_{forma}_{nome_cor}", {"parent": NS + f"block/{bloco}_{forma}", "textures": t})
                for facing, y in FACINGS.items():
                    v = {"model": NS + f"block/{bloco}_{forma}_{nome_cor}"}
                    if y:
                        v["y"] = y
                    variantes[f"cor={j},facing={facing},forma={i}"] = v
        escrever(pasta_bs, bloco, {"variants": variantes})
    # a F3 da rota nova (28/11/2026): a caixa de isopor (as 4 cores: o rachado e o sem canto) na mistura pelo cliente (os desgastes do mesmo volume; o lab/mistura_das_caixas.py)
    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_carros", ASSETS, {"caixa_de_isopor": (tuple(f"caixa_de_isopor_{c}" for c, _ in BLOCOS["caixa_de_isopor"][1]), "solto")})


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
