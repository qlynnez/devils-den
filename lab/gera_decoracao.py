# -*- coding: utf-8 -*-
"""GERA OS JSON DA DECORAÇÃO (o mod devilsden_decoracao, a 1ª leva: 15/10/2026; o plano em docs/design/estudos/expansao/decoracao.md):
os modelos de cubos de cada móvel, os blockstates, os modelos de item, os nomes (pt_br e en_us), o loot de cada bloco (solta a si mesmo)
e as tags da picareta e do machado. As texturas saem antes, do lab/gera_texturas_decoracao.py (este script o chama).

*** AS CONVENÇÕES ***
- A frente do modelo olha para o NORTE (z = 0); o blockstate gira y = 90 a cada quarto de volta (a facing é para onde a frente olha).
  Os móveis ENCOSTADOS (o arquivo, a prateleira, a geladeira, o quadro, o armário) têm as costas em z = 16: a parede fica atrás.
  Na mesa, a frente é o lado de quem senta (o monitor olha para ele); na cadeira, para onde quem senta olha.
- Cada móvel tem três estados (a propriedade "estado" do BlocoMovel): INTEIRO (as texturas de sempre, que já são velhas), GASTO (as
  mesmas peças com as texturas "_gasto": a ferrugem, o amarelado, o rasgo; a cama gasta perde o colchão) e TOMBADO (o móvel caído de
  frente: as caixas giradas 90 graus em x, deitadas no chão, com as texturas gastas). O que não tomba (a mesa, o balcão, a cama, o
  banco de praça) tem o tombado igual ao gasto: o Interiores nunca o pede.
- A cama hospitalar tem dois blocos (a propriedade "parte": a cabeceira, encostada na parede, e os pés, à frente dela).
- Nada de palavra, letra nem logo; sem água (o galão vazio, o bebedouro seco); nada aceso.
- A conferência do fim reprova o estado sem chave, o modelo citado que não existe, a textura citada que não existe e a UV fora de 0..16.

    python lab/gera_decoracao.py
"""
import json
import os
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_texturas_decoracao as texturas                              # noqa: E402

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RECURSOS = os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources")
ASSETS = os.path.join(RECURSOS, "assets", "devilsden_decoracao")
DADOS = os.path.join(RECURSOS, "data")
MOD = "devilsden_decoracao"
NS = MOD + ":"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
ESTADOS = ("inteiro", "gasto", "tombado")
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


# ======================================================================================================== a caixa


def B(de, ate, mat, faces=None, sem=(), rot=None):
    """Uma caixa de 'de' a 'ate' (px) com o material 'mat' em todas as faces; 'faces' troca o de algumas; 'sem' tira faces (o plano
    de uma face só: a planta, a corrente)."""
    return {"de": list(de), "ate": list(ate), "mat": mat, "faces": dict(faces or {}), "sem": tuple(sem), "rot": rot}


def uv(face, a, b):
    if face in ("north", "south"):
        u = [a[0], 16 - b[1], b[0], 16 - a[1]]
    elif face in ("east", "west"):
        u = [a[2], 16 - b[1], b[2], 16 - a[1]]
    else:
        u = [a[0], a[2], b[0], b[2]]
    return [round(min(16.0, max(0.0, v)), 3) for v in u]


def elemento(c):
    e = {"from": c["de"], "to": c["ate"], "faces": {}}
    a, b = c["de"], c["ate"]
    for f in ("north", "south", "east", "west", "up", "down"):
        if f in c["sem"]:
            continue
        e["faces"][f] = {"uv": uv(f, a, b), "texture": "#" + c["faces"].get(f, c["mat"])}
    if c["rot"]:
        e["rotation"] = c["rot"]
    return e


# o móvel tombado: caído de frente (a frente desce ao chão), as costas para cima; x fica, y' = z - zmin, z' = 16 - y
VIRA = {"north": "down", "up": "north", "south": "up", "down": "south", "east": "east", "west": "west"}


def tombar(caixas):
    zmin = min(c["de"][2] for c in caixas)
    novas = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        de = [a[0], a[2] - zmin, 16 - b[1]]
        ate = [b[0], b[2] - zmin, 16 - a[1]]
        faces = {VIRA[f]: m for f, m in c["faces"].items()}
        sem = tuple(VIRA[f] for f in c["sem"])
        novas.append({"de": de, "ate": ate, "mat": c["mat"], "faces": faces, "sem": sem, "rot": None})
    return novas


def materiais(caixas):
    usados = []
    for c in caixas:
        for m in [c["mat"], *c["faces"].values()]:
            if m not in usados:
                usados.append(m)
    return usados


# ======================================================================================================== os móveis
# (as medidas em px; a frente no norte)


def monitor(z):
    return [B((6, 12, z), (10, 12.5, z + 3), "plastico_preto"), B((7.5, 12.5, z + 1), (8.5, 13.5, z + 2), "plastico_preto"),
            B((3.5, 13.5, z + 0.5), (12.5, 19, z + 1.5), "plastico_preto", {"north": "tela"})]


def mesa_de_escritorio():
    return [B((0, 11, 1), (16, 12, 15), "madeira_clara"), B((11, 0, 2), (15, 11, 14), "aco_cinza"),
            B((1, 0, 2), (2, 11, 14), "aco_cinza"), B((2, 3, 13), (11, 11, 14), "aco_cinza"),
            B((5, 12, 3), (11, 12.4, 5.5), "plastico_preto")] + monitor(10)


def mesa_de_baia():
    return [B((0, 0, 14), (16, 16, 16), "tecido_cinza", {"up": "cromado"}), B((0, 0, 0), (1, 16, 14), "tecido_cinza", {"up": "cromado"}),
            B((1, 11, 1), (16, 12, 14), "madeira_clara"), B((14, 0, 2), (15, 11, 13), "aco_cinza"),
            B((5, 12, 3), (11, 12.4, 5.5), "plastico_preto")] + monitor(9.5)


def cadeira_giratoria():
    return [B((3, 0, 7.5), (13, 1, 8.5), "cromado"), B((7.5, 0, 3), (8.5, 1, 13), "cromado"), B((7.5, 1, 7.5), (8.5, 6, 8.5), "cromado"),
            B((3, 6, 3), (13, 8, 13), "tecido_cinza"), B((3, 8, 12), (13, 16, 14), "tecido_cinza"),
            B((2, 8, 5), (3, 10, 11), "plastico_preto"), B((13, 8, 5), (14, 10, 11), "plastico_preto")]


def gavetas(x0, x1, z, alturas, mat):
    caixas = []
    for y0, y1 in alturas:
        caixas.append(B((x0 + 0.5, y0 + 0.3, z - 0.4), (x1 - 0.5, y1 - 0.3, z), mat))
        caixas.append(B(((x0 + x1) / 2 - 2, (y0 + y1) / 2, z - 0.8), ((x0 + x1) / 2 + 2, (y0 + y1) / 2 + 0.6, z - 0.4), "cromado"))
    return caixas


def arquivo_de_aco():
    return [B((2, 0, 3), (14, 15, 16), "aco_bege")] + gavetas(2, 14, 3, ((0, 3.75), (3.75, 7.5), (7.5, 11.25), (11.25, 15)), "aco_bege")


def bebedouro_de_galao():
    return [B((4, 0, 4), (12, 10, 12), "plastico_branco"), B((7, 7, 3), (9, 8, 4), "plastico_azul"),
            B((4.5, 3, 3.5), (11.5, 3.5, 4), "plastico_preto"), B((5, 10, 5), (11, 16, 11), "galao")]


def copiadora():
    return [B((1, 0, 2), (15, 10, 14), "plastico_bege", {"up": "tela"}), B((10, 10, 2), (14, 11, 5), "plastico_preto"),
            B((0, 5, 5), (1, 6, 11), "plastico_bege"), B((2, 1, 1.6), (14, 4, 2), "plastico_bege")]


def vaso_de_planta_seca():
    return [B((5, 0, 5), (11, 5, 11), "concreto_escuro"), B((5.5, 5, 5.5), (10.5, 5.2, 10.5), "madeira_escura"),
            B((3, 5, 8), (13, 15, 8), "planta_seca", sem=("east", "west", "up", "down")),
            B((8, 5, 3), (8, 15, 13), "planta_seca", sem=("north", "south", "up", "down"))]


def quadro_branco():
    return [B((1, 4, 15), (15, 14, 16), "cromado", {"north": "quadro"}), B((2, 4, 14), (14, 4.5, 15), "cromado")]


def papelada():
    return [B((0, 0, 0), (16, 0.25, 16), "papel", sem=("north", "south", "east", "west"))]


def balcao():
    return [B((0, 0, 3), (16, 13, 16), "madeira_clara"), B((0, 13, 2), (16, 14, 16), "plastico_bege"),
            B((0, 0, 2.5), (16, 1, 3), "plastico_preto")]


def balcao_com_caixa():
    return balcao() + [B((3, 14, 6), (11, 17, 12), "plastico_bege", {"north": "plastico_preto"}),
                       B((4, 17, 10), (10, 20, 11), "plastico_preto", {"north": "tela"}), B((4, 14, 3), (10, 14.5, 6), "plastico_preto")]


def estante(mat, miolo, tabuas):
    """A prateleira encostada: as costas, os lados, o teto e as tábuas na frente (onde a textura do miolo desenha as tábuas)."""
    caixas = [B((0, 0, 14), (16, 16, 16), mat), B((0, 0, 6), (1, 16, 14), mat), B((15, 0, 6), (16, 16, 14), mat),
              B((1, 15, 6), (15, 16, 14), mat), B((1, 0, 7), (15, 15, 14), mat, {"north": miolo}, sem=("up", "down"))]
    for y in tabuas:
        caixas.append(B((1, y, 6), (15, y + 1, 7), mat))
    return caixas


def prateleira_de_parede():
    return estante("aco_cinza", "produtos", (0, 8))


def prateleira_de_remedios():
    return estante("aco_branco", "remedios", (1, 6, 11))


def freezer_horizontal():
    return [B((1, 0, 3), (15, 4, 15), "plastico_branco", {"up": "aco_branco"}), B((1, 4, 3), (15, 11, 4), "plastico_branco"),
            B((1, 4, 14), (15, 11, 15), "plastico_branco"), B((1, 4, 4), (2, 11, 14), "plastico_branco"),
            B((14, 4, 4), (15, 11, 14), "plastico_branco"), B((1, 11, 14.6), (15, 19, 15.6), "vidro")]


def geladeira_de_bebidas():
    return [B((1, 0, 15), (15, 16, 16), "plastico_branco"), B((1, 0, 3), (2, 16, 15), "plastico_branco"),
            B((14, 0, 3), (15, 16, 15), "plastico_branco"), B((2, 14, 3), (14, 16, 15), "plastico_branco", {"north": "plastico_vermelho"}),
            B((2, 0, 3), (14, 2, 15), "plastico_branco"), B((2, 2, 9), (14, 14, 9), "garrafas", sem=("east", "west", "up", "down")),
            B((2, 7.5, 4), (14, 8, 15), "aco_branco"), B((2, 2, 3), (14, 14, 3.5), "vidro", sem=("east", "west", "up", "down"))]


def engradados():
    return [B((2, 0, 2), (14, 4.5, 14), "plastico_vermelho"), B((2.5, 4.5, 2), (13.5, 9, 13.5), "plastico_amarelo"),
            B((2, 9, 3), (14, 13.5, 15), "plastico_vermelho")]


def banquinho():
    caixas = [B((4, 9, 4), (12, 10, 12), "madeira_clara")]
    for x, z in ((4.5, 4.5), (10.5, 4.5), (4.5, 10.5), (10.5, 10.5)):
        caixas.append(B((x, 0, z), (x + 1, 9, z + 1), "cromado"))
    caixas.append(B((5, 4, 5), (11, 4.5, 11), "cromado"))
    return caixas


def gondola():
    return [B((0, 0, 1), (16, 1, 15), "aco_cinza"), B((0, 0, 7.5), (16, 16, 8.5), "aco_cinza"), B((0, 15, 1.5), (16, 16, 14.5), "aco_cinza"),
            B((0, 1, 2), (16, 15, 7.5), "aco_cinza", {"north": "produtos"}, sem=("up", "down", "south")),
            B((0, 1, 8.5), (16, 15, 14), "aco_cinza", {"south": "produtos"}, sem=("up", "down", "north")),
            B((0, 8, 1.5), (16, 9, 2), "aco_cinza"), B((0, 8, 14), (16, 9, 14.5), "aco_cinza")]


def caixa_de_mercado():
    return [B((0, 0, 2), (16, 11, 14), "plastico_bege", {"up": "aco_cinza"}), B((0, 11, 3), (10, 11.5, 13), "esteira"),
            B((11, 11, 4), (15, 15, 10), "plastico_preto"), B((11.5, 15, 7), (14.5, 18, 8), "plastico_preto", {"north": "tela"}),
            B((10, 11, 2), (10.5, 12.5, 14), "aco_cinza")]


def carrinho_de_compras():
    caixas = [B((2, 5, 1), (14, 14, 14), "grade"), B((2, 13, 14), (14, 15, 15.5), "plastico_vermelho"),
              B((3, 1, 3), (13, 1.5, 13), "grade", sem=("north", "south", "east", "west"))]
    for x, z in ((2, 2), (13, 2), (2, 13), (13, 13)):
        caixas.append(B((x, 1, z), (x + 1, 5, z + 1), "cromado"))
        caixas.append(B((x - 0.3, 0, z - 0.3), (x + 1.3, 1, z + 1.3), "borracha"))
    return caixas


def cesta():
    return [B((4, 0, 4), (12, 5, 5), "plastico_vermelho"), B((4, 0, 11), (12, 5, 12), "plastico_vermelho"),
            B((4, 0, 5), (5, 5, 11), "plastico_vermelho"), B((11, 0, 5), (12, 5, 11), "plastico_vermelho"),
            B((5, 0, 5), (11, 0.5, 11), "plastico_vermelho"), B((7.5, 5, 4), (8.5, 6.5, 12), "plastico_preto")]


def banca_de_caixotes():
    return [B((1, 0, 2), (15, 6, 14), "madeira_escura"), B((1.5, 6, 2.5), (7.5, 11, 8), "caixote"), B((8.5, 6, 2.5), (14.5, 11, 8), "caixote"),
            B((2, 6, 8.5), (8, 11, 14), "caixote"), B((9, 6, 8.5), (14, 10, 13.5), "caixote")]


def balanca_de_farmacia():
    return [B((4, 0, 4), (12, 2, 12), "aco_branco", {"up": "borracha"}), B((7, 2, 11), (9, 13, 13), "aco_branco"),
            B((5, 13, 10), (11, 16, 13), "aco_branco"), B((6, 13.5, 9.6), (10, 15.5, 10), "aco_branco", {"north": "tela"})]


def cadeira_de_espera():
    caixas = [B((2, 6, 3), (14, 7.5, 13), "plastico_azul"), B((2, 7.5, 12), (14, 14, 13.5), "plastico_azul")]
    for x, z in ((2.5, 3.5), (12.5, 3.5), (2.5, 11.5), (12.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1, 6, z + 1), "cromado"))
    return caixas


def cama_cabeceira():
    return [B((1, 0, 14), (15, 13, 15.5), "aco_branco"), B((1, 5, 0), (15, 7, 14), "aco_branco"),
            B((1.5, 7, 0), (14.5, 10, 14), "colchao"), B((3, 10, 9), (13, 11.5, 13), "plastico_branco"),
            B((1.5, 0, 12), (2.5, 5, 13), "cromado"), B((13.5, 0, 12), (14.5, 5, 13), "cromado"),
            B((0.5, 7, 4), (1.5, 11, 12), "cromado"), B((14.5, 7, 4), (15.5, 11, 12), "cromado")]


def cama_pes():
    return [B((1, 0, 0.5), (15, 11, 2), "aco_branco"), B((1, 5, 2), (15, 7, 16), "aco_branco"), B((1.5, 7, 2), (14.5, 10, 16), "colchao"),
            B((1.5, 0, 2), (2.5, 5, 3), "cromado"), B((13.5, 0, 2), (14.5, 5, 3), "cromado")]


def cadeira_de_rodas():
    return [B((3, 6, 3), (13, 7, 12), "tecido_cinza"), B((3, 7, 12), (13, 15, 13), "tecido_cinza"),
            B((1, 0, 4), (2, 11, 15), "borracha"), B((14, 0, 4), (15, 11, 15), "borracha"),
            B((3.5, 0, 1), (4.5, 2, 2), "borracha"), B((11.5, 0, 1), (12.5, 2, 2), "borracha"),
            B((2, 10, 4), (3, 11, 12), "cromado"), B((13, 10, 4), (14, 11, 12), "cromado"),
            B((3, 14, 13), (4, 15, 15), "plastico_preto"), B((12, 14, 13), (13, 15, 15), "plastico_preto"),
            B((4, 2, 1), (12, 2.5, 3), "cromado"), B((2, 2, 2), (3, 6, 3), "cromado"), B((13, 2, 2), (14, 6, 3), "cromado")]


def pe_de_estrela():
    return [B((4, 0, 7.5), (12, 1, 8.5), "cromado"), B((7.5, 0, 4), (8.5, 1, 12), "cromado")]


def suporte_de_soro():
    return pe_de_estrela() + [B((7.5, 1, 7.5), (8.5, 16, 8.5), "cromado"), B((5, 15, 7.5), (11, 15.5, 8.5), "cromado"),
                              B((9, 10, 7), (11, 14.5, 8), "plastico_branco")]


def biombo():
    return [B((0, 1, 7), (5, 15, 8), "colchao"), B((5.5, 1, 8), (10.5, 15, 9), "colchao"), B((11, 1, 7), (16, 15, 8), "colchao"),
            B((0.5, 0, 7.2), (1.5, 1, 7.8), "cromado"), B((14.5, 0, 7.2), (15.5, 1, 7.8), "cromado"), B((7.5, 0, 8.2), (8.5, 1, 8.8), "cromado")]


def armario_de_remedios():
    return [B((1, 0, 15), (15, 16, 16), "aco_branco"), B((1, 0, 4), (2, 16, 15), "aco_branco"), B((14, 0, 4), (15, 16, 15), "aco_branco"),
            B((2, 15, 4), (14, 16, 15), "aco_branco"), B((2, 0, 4), (14, 1, 15), "aco_branco"),
            B((2, 1, 10), (14, 15, 10), "remedios", sem=("east", "west", "up", "down")),
            B((2, 1, 4), (14, 15, 4.5), "vidro", sem=("east", "west", "up", "down")), B((7.8, 1, 3.8), (8.2, 15, 4.6), "aco_branco")]


def carrinho_de_emergencia():
    caixas = [B((2, 1, 3), (14, 13, 13), "aco_vermelho"), B((1.5, 13, 2.5), (14.5, 14, 13.5), "cromado"),
              B((14, 11, 5), (15, 12, 11), "cromado")]
    caixas += gavetas(2, 14, 3, ((1, 4), (4, 7), (7, 10), (10, 13)), "aco_vermelho")
    for x, z in ((2.5, 3.5), (12, 3.5), (2.5, 11), (12, 11)):
        caixas.append(B((x, 0, z), (x + 1.5, 1, z + 1.5), "borracha"))
    return caixas


def cilindro_de_oxigenio():
    return [B((6, 0, 6), (10, 13, 10), "aco_verde"), B((6.5, 13, 6.5), (9.5, 14, 9.5), "aco_verde"),
            B((7.5, 14, 7.5), (8.5, 15.5, 8.5), "cromado"), B((7, 14.5, 8.5), (9, 15, 9.5), "cromado")]


def monitor_hospitalar():
    return pe_de_estrela() + [B((7.5, 1, 7.5), (8.5, 10, 8.5), "cromado"), B((3, 10, 6), (13, 16, 10), "plastico_bege"),
                              B((4, 11, 5.8), (12, 15, 6), "plastico_bege", {"north": "tela"})]


def banco_de_praca():
    caixas = [B((1, 0, 4), (3, 6, 12), "concreto"), B((13, 0, 4), (15, 6, 12), "concreto")]
    for z0, z1 in ((4, 6.5), (7, 9.5), (10, 12.5)):
        caixas.append(B((0, 6, z0), (16, 7, z1), "madeira_escura"))
    caixas += [B((0, 8, 13), (16, 10, 14), "madeira_escura"), B((0, 11, 13), (16, 13, 14), "madeira_escura"),
               B((1.5, 6, 12.5), (2.5, 13, 13), "ferro_escuro"), B((13.5, 6, 12.5), (14.5, 13, 13), "ferro_escuro")]
    return caixas


def lixeira_de_poste():
    return [B((7.5, 0, 13), (8.5, 14, 14), "ferro_escuro"), B((4, 5, 6), (12, 13, 13), "plastico_laranja"),
            B((4.5, 12.6, 6.5), (11.5, 13, 12.5), "borracha", sem=("north", "south", "east", "west", "down"))]


def balanco():
    return [B((0, 0, 7), (1, 16, 8), "aco_azul"), B((15, 0, 7), (16, 16, 8), "aco_azul"), B((1, 15, 7), (15, 16, 8.5), "aco_azul"),
            B((5, 5, 7), (5, 15, 9), "corrente", sem=("north", "south", "up", "down")),
            B((11, 5, 7), (11, 15, 9), "corrente", sem=("north", "south", "up", "down")),
            B((4.5, 4, 7), (11.5, 5, 9), "borracha")]


def escorregador():
    caixas = [B((3, 0, 14), (4, 16, 15), "aco_azul"), B((12, 0, 14), (13, 16, 15), "aco_azul"),
              B((3, 12, 11), (13, 13, 15), "plastico_amarelo")]
    for y in (3, 7, 11):
        caixas.append(B((4, y, 14), (12, y + 1, 15), "cromado"))
    giro = {"origin": [8, 6, 6], "axis": "x", "angle": -45}
    caixas += [B((4.5, 5.5, -1), (11.5, 6.5, 13), "plastico_amarelo", rot=giro),
               B((4, 6.5, -1), (4.5, 8, 13), "plastico_vermelho", rot=giro), B((11.5, 6.5, -1), (12, 8, 13), "plastico_vermelho", rot=giro)]
    return caixas


def gangorra():
    giro = {"origin": [8, 3.5, 8], "axis": "z", "angle": 22.5}
    return [B((7, 0, 6), (9, 3, 10), "aco_azul"), B((0, 3, 7), (16, 4, 9), "madeira_escura", rot=giro),
            B((2, 4, 7.5), (3, 7, 8.5), "cromado", rot=giro), B((13, 4, 7.5), (14, 7, 8.5), "cromado", rot=giro)]


def mesa_de_jogos():
    return [B((6, 0, 6), (10, 10, 10), "concreto"), B((1, 10, 1), (15, 12, 15), "concreto", {"up": "tabuleiro"}),
            B((5, 0, 5), (11, 1, 11), "concreto_escuro")]


def bebedouro_seco():
    return [B((5, 0, 5), (11, 10, 11), "concreto"), B((4, 10, 4), (12, 12, 12), "cromado"), B((7.5, 12, 7.5), (8.5, 13, 9), "cromado")]


# o id -> (o nome em português, em inglês, o desenho, tomba?, a ferramenta). A ORDEM é a do enum Mobilia.java (o teste confere).
MOVEIS = {
    # o escritório
    "mesa_de_escritorio": ("Mesa de escritório", "Office desk", mesa_de_escritorio, False, "axe"),
    "mesa_de_baia": ("Mesa de baia", "Cubicle desk", mesa_de_baia, False, "axe"),
    "cadeira_giratoria": ("Cadeira giratória", "Swivel chair", cadeira_giratoria, True, "pickaxe"),
    "arquivo_de_aco": ("Arquivo de aço", "Steel filing cabinet", arquivo_de_aco, True, "pickaxe"),
    "bebedouro_de_galao": ("Bebedouro de galão (vazio)", "Water cooler (empty)", bebedouro_de_galao, True, "pickaxe"),
    "copiadora": ("Copiadora", "Copier", copiadora, False, "pickaxe"),
    "vaso_de_planta_seca": ("Vaso com planta seca", "Pot with dead plant", vaso_de_planta_seca, True, "pickaxe"),
    "quadro_branco": ("Quadro branco", "Whiteboard", quadro_branco, True, "pickaxe"),
    "papelada": ("Papelada no chão", "Scattered paperwork", papelada, False, "axe"),
    # a vendinha e a loja
    "balcao": ("Balcão", "Counter", balcao, False, "axe"),
    "balcao_com_caixa": ("Balcão com caixa registradora", "Counter with cash register", balcao_com_caixa, False, "axe"),
    "prateleira_de_parede": ("Prateleira de parede", "Wall shelf", prateleira_de_parede, True, "pickaxe"),
    "freezer_horizontal": ("Freezer horizontal", "Chest freezer", freezer_horizontal, False, "pickaxe"),
    "geladeira_de_bebidas": ("Geladeira de bebidas", "Drinks fridge", geladeira_de_bebidas, True, "pickaxe"),
    "engradados": ("Engradados", "Crates", engradados, True, "pickaxe"),
    "banquinho": ("Banquinho", "Stool", banquinho, True, "axe"),
    # o mercado
    "gondola": ("Gôndola", "Gondola shelf", gondola, True, "pickaxe"),
    "caixa_de_mercado": ("Caixa de mercado", "Checkout counter", caixa_de_mercado, False, "pickaxe"),
    "carrinho_de_compras": ("Carrinho de compras", "Shopping cart", carrinho_de_compras, True, "pickaxe"),
    "cesta": ("Cesta de compras", "Shopping basket", cesta, False, "pickaxe"),
    "banca_de_caixotes": ("Banca de caixotes", "Produce crate stand", banca_de_caixotes, False, "axe"),
    # a farmácia
    "prateleira_de_remedios": ("Prateleira de remédios", "Pharmacy shelf", prateleira_de_remedios, True, "pickaxe"),
    "balanca_de_farmacia": ("Balança de farmácia", "Pharmacy scale", balanca_de_farmacia, True, "pickaxe"),
    "cadeira_de_espera": ("Cadeira de espera", "Waiting chair", cadeira_de_espera, True, "pickaxe"),
    # o hospital
    "cama_hospitalar": ("Cama hospitalar", "Hospital bed", None, False, "pickaxe"),
    "cadeira_de_rodas": ("Cadeira de rodas", "Wheelchair", cadeira_de_rodas, True, "pickaxe"),
    "suporte_de_soro": ("Suporte de soro", "IV stand", suporte_de_soro, True, "pickaxe"),
    "biombo": ("Biombo", "Folding screen", biombo, True, "pickaxe"),
    "armario_de_remedios": ("Armário de remédios", "Medicine cabinet", armario_de_remedios, True, "pickaxe"),
    "carrinho_de_emergencia": ("Carrinho de emergência", "Crash cart", carrinho_de_emergencia, True, "pickaxe"),
    "cilindro_de_oxigenio": ("Cilindro de oxigênio (vazio)", "Oxygen cylinder (empty)", cilindro_de_oxigenio, True, "pickaxe"),
    "monitor_hospitalar": ("Monitor hospitalar (apagado)", "Patient monitor (dead)", monitor_hospitalar, True, "pickaxe"),
    # a praça
    "banco_de_praca": ("Banco de praça", "Park bench", banco_de_praca, False, "pickaxe"),
    "lixeira_de_poste": ("Lixeira de poste", "Post bin", lixeira_de_poste, True, "pickaxe"),
    "balanco": ("Balanço", "Swing", balanco, False, "pickaxe"),
    "escorregador": ("Escorregador", "Slide", escorregador, False, "pickaxe"),
    "gangorra": ("Gangorra", "Seesaw", gangorra, False, "pickaxe"),
    "mesa_de_jogos": ("Mesa de jogos", "Concrete game table", mesa_de_jogos, False, "pickaxe"),
    "bebedouro_seco": ("Bebedouro seco", "Dry drinking fountain", bebedouro_seco, False, "pickaxe"),
}
DUPLOS = {"cama_hospitalar": {"cabeceira": cama_cabeceira, "pes": cama_pes}}
SEM_NO_GASTO = {"colchao"}          # a cama gasta perde o colchão (e o travesseiro, que é o plastico_branco em cima dele)


def textura(m, gasto):
    return NS + "block/" + m + ("_gasto" if gasto else "")


def modelos_do_desenho(pasta, nome, caixas, tomba, duplo=False):
    """Escreve o inteiro, o gasto e o tombado de um desenho; devolve o nome de cada estado."""
    mats = materiais(caixas)
    escrever(pasta, nome, {"parent": "minecraft:block/block",
                           "textures": {"particle": textura(mats[0], False), **{m: textura(m, False) for m in mats}},
                           "elements": [elemento(c) for c in caixas]})
    if duplo:
        gastas = [c for c in caixas if c["mat"] not in SEM_NO_GASTO and not (c["mat"] == "plastico_branco" and c["de"][1] >= 10)]
        mg = materiais(gastas)
        escrever(pasta, nome + "_gasto", {"parent": "minecraft:block/block",
                                          "textures": {"particle": textura(mg[0], True), **{m: textura(m, True) for m in mg}},
                                          "elements": [elemento(c) for c in gastas]})
    else:
        escrever(pasta, nome + "_gasto", {"parent": NS + "block/" + nome,
                                          "textures": {"particle": textura(mats[0], True), **{m: textura(m, True) for m in mats}}})
    if tomba:
        deitado = tombar(caixas)
        escrever(pasta, nome + "_tombado", {"parent": "minecraft:block/block",
                                            "textures": {"particle": textura(mats[0], True), **{m: textura(m, True) for m in mats}},
                                            "elements": [elemento(c) for c in deitado]})
        return {"inteiro": nome, "gasto": nome + "_gasto", "tombado": nome + "_tombado"}
    return {"inteiro": nome, "gasto": nome + "_gasto", "tombado": nome + "_gasto"}


def gerar():
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_i = os.path.join(ASSETS, "models", "item")
    pasta_loot = os.path.join(DADOS, MOD, "loot_tables", "blocks")
    for nome, (_, _, fazer, tomba, _) in MOVEIS.items():
        variantes = {}
        if nome in DUPLOS:
            for parte, desenho in DUPLOS[nome].items():
                est = modelos_do_desenho(pasta_m, nome + "_" + parte, desenho(), False, duplo=True)
                for estado in ESTADOS:
                    for facing, y in FACINGS.items():
                        v = {"model": NS + "block/" + est[estado]}
                        if y:
                            v["y"] = y
                        variantes[f"estado={estado},facing={facing},parte={parte}"] = v
            item = nome + "_cabeceira"
        else:
            est = modelos_do_desenho(pasta_m, nome, fazer(), tomba)
            for estado in ESTADOS:
                for facing, y in FACINGS.items():
                    v = {"model": NS + "block/" + est[estado]}
                    if y:
                        v["y"] = y
                    variantes[f"estado={estado},facing={facing}"] = v
            item = nome
        escrever(pasta_bs, nome, {"variants": variantes})
        escrever(pasta_i, nome, {"parent": NS + "block/" + item})
        condicoes = [{"condition": "minecraft:survives_explosion"}]
        if nome in DUPLOS:
            # o móvel de dois blocos solta UM item, pela cabeceira (os pés não soltam nada: senão quebrar as duas metades dava dois)
            condicoes.append({"condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"parte": "cabeceira"}})
        escrever(pasta_loot, nome, {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": NS + nome}],
                                                                          "conditions": condicoes}]})


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        dados = {"itemGroup." + MOD: ("Devils Den: Decoração", "Devils Den: Decoration")[i]}
        for bloco, info in MOVEIS.items():
            dados["block." + MOD + "." + bloco] = info[i]
        escrever(os.path.join(ASSETS, "lang"), arquivo[:-5], dados)
    for ferramenta in ("pickaxe", "axe"):
        escrever(os.path.join(DADOS, "minecraft", "tags", "blocks", "mineable"), ferramenta,
                 {"replace": False, "values": [NS + b for b, info in MOVEIS.items() if info[4] == ferramenta]})


def conferir():
    erros = []
    pasta_t = texturas.TEXTURAS
    for bloco in MOVEIS:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))["variants"]
        partes = list(DUPLOS[bloco]) if bloco in DUPLOS else [None]
        for parte in partes:
            for estado in ESTADOS:
                for facing in FACINGS:
                    k = f"estado={estado},facing={facing}" + (f",parte={parte}" if parte else "")
                    if k not in bs:
                        erros.append(f"{bloco}: falta o estado {k}")
                        continue
                    nome = bs[k]["model"].split("block/")[1]
                    while nome:
                        caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
                        if not os.path.exists(caminho):
                            erros.append(f"{bloco}: o modelo {nome} não existe")
                            break
                        m = json.load(open(caminho, encoding="utf-8"))
                        for t in m.get("textures", {}).values():
                            if t.startswith(NS) and not os.path.exists(os.path.join(pasta_t, t.split("block/")[1] + ".png")):
                                erros.append(f"{bloco}: a textura {t} não existe")
                        for e in m.get("elements", []):
                            for f in e["faces"].values():
                                if any(v < 0 or v > 16 for v in f["uv"]):
                                    erros.append(f"{bloco}: a UV {f['uv']} fora de 0..16 em {nome}")
                                if f["texture"][1:] not in m["textures"]:
                                    erros.append(f"{bloco}: a face cita {f['texture']} sem textura em {nome}")
                        pai = m.get("parent", "")
                        nome = pai.split("block/")[1] if pai.startswith(NS) else None
    print("conferência:", "ok" if not erros else erros[:20])
    return not erros


if __name__ == "__main__":
    texturas.gerar()
    gerar()
    nomes_e_tags()
    ok = conferir()
    print(f"{len(MOVEIS)} móveis; {len(ESCRITOS)} JSON escritos")
    raise SystemExit(0 if ok else 1)
