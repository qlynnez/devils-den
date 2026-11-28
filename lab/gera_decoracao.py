# -*- coding: utf-8 -*-
"""GERA OS JSON DA DECORAÇÃO (o mod devilsden_decoracao, a 1ª e a 2ª leva: 15/10/2026; a 3ª: 16/10/2026; o plano em docs/design/estudos/expansao/decoracao.md):
os modelos de cubos de cada móvel, os blockstates, os modelos de item, os nomes (pt_br e en_us), o loot de cada bloco (solta a si mesmo)
e as tags da picareta e do machado. As texturas saem antes, do lab/gera_texturas_decoracao.py (este script o chama).

*** AS CONVENÇÕES ***
- A frente do modelo olha para o NORTE (z = 0); o blockstate gira y = 90 a cada quarto de volta (a facing é para onde a frente olha).
  Os móveis ENCOSTADOS (o arquivo, a prateleira, a geladeira, o quadro, o armário) têm as costas em z = 16: a parede fica atrás.
  Na mesa, a frente é o lado de quem senta (o monitor olha para ele); na cadeira, para onde quem senta olha.
- Cada móvel tem cinco estados (a propriedade "estado" do BlocoMovel; o aberto e o quebrado desde a parte 3, 18/10/2026): INTEIRO (as texturas de sempre, que já são velhas), GASTO (as
  mesmas peças com as texturas "_gasto": a ferrugem, o amarelado, o rasgo; a cama gasta perde o colchão) e TOMBADO (o móvel caído de
  frente: as caixas giradas 90 graus em x, deitadas no chão, com as texturas gastas). O que não tomba (a mesa, o balcão, a cama, o
  banco de praça) tem o tombado igual ao gasto: o Interiores nunca o pede. ABERTO (as portas e as gavetas abertas: ABERTOS) e QUEBRADO (a mesa
  manca, a TV estourada: QUEBRADOS), com as texturas gastas; nos que não abrem nem quebram, o aberto é o inteiro e o quebrado é o gasto.
- Os de dois blocos (DUPLOS: a cama hospitalar e, desde a 2ª leva, as camas da casa, a escada rolante e a sinuca) têm a propriedade
  "parte": a cabeceira (encostada na parede) e os pés, à frente dela.
- Nada de palavra nem letra (o nome de marca nunca escrito; os números pintados e pichados e o STOP valem; o objeto que lembra uma marca,
  sem o nome, vale: as regras do dono de 18/10/2026, a memória sem-restricoes-inventadas); sem água (o galão vazio, o bebedouro seco); nada
  aceso.
- A conferência do fim reprova o estado sem chave, o modelo citado que não existe, a textura citada que não existe e a UV fora de 0..16.

    python lab/gera_decoracao.py
"""
import json
import math
import os
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_texturas_decoracao as texturas                              # noqa: E402
import mistura_das_caixas                                                  # noqa: E402 (a F3 da rota nova: a mistura das caixas)

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RECURSOS = os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources")
ASSETS = os.path.join(RECURSOS, "assets", "devilsden_decoracao")
DADOS = os.path.join(RECURSOS, "data")
MOD = "devilsden_decoracao"
NS = MOD + ":"
FACINGS = {"north": 0, "east": 90, "south": 180, "west": 270}
# a parte 3 (a 1D, 18/10/2026): o ABERTO e o QUEBRADO no fim (os de antes não mudam): o modelo desenhado nos que abrem e nos que quebram
# (ABERTOS e QUEBRADOS, dos módulos das famílias); nos outros, o aberto é o inteiro e o quebrado é o gasto
ESTADOS = ("inteiro", "gasto", "tombado", "aberto", "quebrado")
ESCRITOS = []


def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


# ======================================================================================================== a caixa


def B(de, ate, mat, faces=None, sem=(), rot=None, uvdy=0, uvs=None):
    """Uma caixa de 'de' a 'ate' (px) com o material 'mat' em todas as faces; 'faces' troca o de algumas; 'sem' tira faces (o plano
    de uma face só: a planta, a corrente). 'uvdy' (a 4ª leva): a UV é a da caixa 'uvdy' px abaixo (o quadro e o espelho no alto da
    parede, de 16 a 30; o lixo descido para a meia-laje, -8): a textura não fica espremida pela UV cortada em 0..16. 'uvs' (a parte 2,
    17/10/2026): a UV dada de uma face (o mostrador inteiro do relógio na face de 10 px)."""
    c = {"de": list(de), "ate": list(ate), "mat": mat, "faces": dict(faces or {}), "sem": tuple(sem), "rot": rot, "uvdy": uvdy}
    if uvs:
        c["uvs"] = dict(uvs)
    return c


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
    dy = c.get("uvdy", 0)
    a = [c["de"][0], c["de"][1] - dy, c["de"][2]]
    b = [c["ate"][0], c["ate"][1] - dy, c["ate"][2]]
    for f in ("north", "south", "east", "west", "up", "down"):
        if f in c["sem"]:
            continue
        e["faces"][f] = {"uv": c.get("uvs", {}).get(f) or uv(f, a, b), "texture": "#" + c["faces"].get(f, c["mat"])}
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
        nova = {"de": de, "ate": ate, "mat": c["mat"], "faces": faces, "sem": sem, "rot": None, "uvdy": 0}
        if c.get("uvs"):
            nova["uvs"] = {VIRA[f]: u for f, u in c["uvs"].items()}
        novas.append(nova)
    return novas


def descer(caixas, dy):
    """As mesmas caixas 'dy' px mais baixas, com a mesma UV (o lixo de volume na meia-laje, a 4ª leva)."""
    return [{**c, "de": [c["de"][0], c["de"][1] - dy, c["de"][2]], "ate": [c["ate"][0], c["ate"][1] - dy, c["ate"][2]],
             "uvdy": c.get("uvdy", 0) - dy} for c in caixas]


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
    """A gôndola dupla (a 4ª leva: de lado ela parecia uma caixa): o rodapé, o painel do meio e, dos dois lados, três prateleiras finas
    com os pacotes em cima (o desenho dos pacotes também nas pontas: de lado se veem as prateleiras e o vão entre elas); os montantes só
    junto do painel."""
    caixas = [B((0, 0, 1.5), (16, 1.5, 14.5), "aco_cinza"), B((0, 1.5, 7.5), (16, 16, 8.5), "aco_cinza"),
              B((0, 15.4, 7), (16, 16.2, 9), "aco_cinza"), B((0, 0, 6.8), (0.6, 16, 9.2), "aco_cinza"), B((15.4, 0, 6.8), (16, 16, 9.2), "aco_cinza")]
    for y in (1.5, 6.5, 11.5):
        caixas.append(B((0.2, y, 1.4), (15.8, y + 0.5, 7.5), "aco_cinza"))
        caixas.append(B((0.2, y, 8.5), (15.8, y + 0.5, 14.6), "aco_cinza"))
        caixas.append(B((0.2, y - 0.6, 1.2), (15.8, y + 0.6, 1.5), "aco_branco"))
        caixas.append(B((0.2, y - 0.6, 14.5), (15.8, y + 0.6, 14.8), "aco_branco"))
        alto = 3.6 if y < 11 else 3.2
        caixas.append(B((0.6, y + 0.5, 2.2), (15.4, y + 0.5 + alto, 7.3), "pacotes"))
        caixas.append(B((0.6, y + 0.5, 8.7), (15.4, y + 0.5 + alto, 13.8), "pacotes"))
    return caixas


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


# ======================================================================================================== a 2ª leva (15/10/2026)
# o shopping


def manequim():
    """O manequim SEM ROSTO (a cabeça lisa, sem olho nem boca): o pé de ferro, a haste, o quadril, o tronco com a blusa e os braços
    retos; passa de um bloco de altura (o modelo vai até 28 px; o formato fica em 16)."""
    return [B((5, 0, 5), (11, 1, 11), "ferro_escuro"), B((7.5, 1, 7.5), (8.5, 10, 8.5), "cromado"),
            B((5, 10, 6.5), (11, 14, 9.5), "manequim"), B((4.5, 14, 6.5), (11.5, 21, 9.5), "tecido_vermelho"),
            B((3.5, 20, 7), (12.5, 22, 9), "tecido_vermelho"), B((3, 13, 7.5), (4.5, 20, 8.5), "manequim"),
            B((11.5, 13, 7.5), (13, 20, 8.5), "manequim"), B((7.25, 22, 7.5), (8.75, 23, 8.5), "manequim"),
            B((6, 23, 6), (10, 28, 10), "manequim")]


def arara_de_roupas():
    return [B((0.5, 0, 5), (1.5, 15, 6), "cromado"), B((14.5, 0, 5), (15.5, 15, 6), "cromado"), B((0.5, 14, 7.5), (15.5, 15, 8.5), "cromado"),
            B((0.5, 0, 5), (1.5, 1, 11), "cromado"), B((14.5, 0, 5), (15.5, 1, 11), "cromado"),
            B((0.5, 14, 5), (1.5, 15, 8), "cromado"), B((14.5, 14, 5), (15.5, 15, 8), "cromado"),
            B((1.5, 2, 8), (14.5, 14, 8), "roupas", sem=("east", "west", "up", "down"))]


def banco_de_shopping():
    return [B((0, 0, 4), (2, 7, 12), "cromado"), B((14, 0, 4), (16, 7, 12), "cromado"), B((0, 7, 3), (16, 9, 13), "tecido_cinza")]


def escada_rolante(parte):
    """A escada rolante PARADA, de dois blocos: os pés (a boca de baixo, à frente) e a cabeceira (a de cima, encostada). Os degraus sobem
    de 2 em 2 px a cada 4 px, e as laterais acompanham com o corrimão de borracha."""
    caixas = []
    for k in range(4):
        h = (2 + 2 * k) if parte == "pes" else (10 + 2 * k)
        z0, z1 = 4 * k, 4 * k + 4
        caixas.append(B((3, 0, z0), (13, h, z1), "aco_cinza", {"up": "degraus"}))
        caixas.append(B((1, 0, z0), (3, h + 6, z1), "aco_cinza", {"up": "borracha"}))
        caixas.append(B((13, 0, z0), (15, h + 6, z1), "aco_cinza", {"up": "borracha"}))
    return caixas


def mesa_de_lanchonete():
    return [B((5, 0, 5), (11, 1, 11), "cromado"), B((7, 1, 7), (9, 11, 9), "cromado"), B((1, 11, 1), (15, 12, 15), "plastico_branco")]


def cadeira_de_plastico():
    caixas = [B((3, 7, 3), (13, 8, 12), "plastico_branco"), B((3, 8, 12), (13, 15, 13.5), "plastico_branco"),
              B((2.5, 8, 4), (3.5, 11, 12), "plastico_branco"), B((12.5, 8, 4), (13.5, 11, 12), "plastico_branco")]
    for x, z in ((3, 3), (11.5, 3), (3, 11.5), (11.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1.5, 7, z + 1.5), "plastico_branco"))
    return caixas


def balcao_de_vidro():
    """O expositor de vidro (a loja de eletrônicos, a de relógios): a base de aço, o vidro sujo na frente, nos lados e em cima, e o que
    sobrou dentro (as caixinhas pretas, o cromado), sem marca."""
    return [B((1, 0, 2), (15, 4, 14), "aco_branco"), B((1, 4, 13), (15, 12, 14), "aco_branco"),
            B((1, 4, 2), (15, 12, 2), "vidro", sem=("east", "west", "up", "down")),
            B((1, 12, 2), (15, 12, 13), "vidro", sem=("north", "south", "east", "west")),
            B((1, 4, 2), (1, 12, 13), "vidro", sem=("north", "south", "up", "down")),
            B((15, 4, 2), (15, 12, 13), "vidro", sem=("north", "south", "up", "down")),
            B((3, 4, 5), (6, 6, 8), "plastico_preto"), B((8, 4, 4), (12, 5, 9), "cromado"), B((4, 4, 10), (11, 6, 12), "plastico_vermelho")]


# o restaurante e o bar


def mesa_de_bar():
    caixas = [B((1, 11, 1), (15, 12, 15), "plastico_amarelo"), B((1.5, 10, 1.5), (14.5, 11, 14.5), "plastico_amarelo")]
    for x, z in ((2, 2), (13, 2), (2, 13), (13, 13)):
        caixas.append(B((x, 0, z), (x + 1, 10, z + 1), "cromado"))
    return caixas


def cadeiras_empilhadas():
    caixas = []
    for x, z in ((3, 3), (11.5, 3), (3, 11.5), (11.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1.5, 7, z + 1.5), "plastico_branco"))
    for k in range(4):
        caixas.append(B((3, 7 + 2 * k, 3), (13, 8 + 2 * k, 12), "plastico_branco"))
        caixas.append(B((3, 8 + 2 * k, 12 + 0.3 * k), (13, 15 + 2 * k, 13.5 + 0.3 * k), "plastico_branco"))
    return caixas


def mesa_de_sinuca(parte):
    """A mesa de sinuca, de dois blocos (a cabeceira e os pés): o feltro verde gasto, a borda de madeira e os pés grossos; sem bola."""
    fim_z = (14.5, 16) if parte == "cabeceira" else (0, 1.5)
    perna_z = 12 if parte == "cabeceira" else 1
    return [B((0, 8, 0), (16, 11, 16), "madeira_escura", {"up": "feltro"}), B((0, 11, 0), (1.5, 12.5, 16), "madeira_escura"),
            B((14.5, 11, 0), (16, 12.5, 16), "madeira_escura"), B((1.5, 11, fim_z[0]), (14.5, 12.5, fim_z[1]), "madeira_escura"),
            B((1, 0, perna_z), (4, 8, perna_z + 3), "madeira_escura"), B((12, 0, perna_z), (15, 8, perna_z + 3), "madeira_escura")]


def garrafas_quebradas():
    return [B((0, 0, 0), (16, 0.25, 16), "cacos", sem=("north", "south", "east", "west"))]


def fogao_industrial():
    return [B((0, 0, 2), (16, 12, 15), "cromado", {"up": "fogao_topo"}), B((1, 8, 1.5), (15, 10, 2), "ferro_escuro"),
            B((0, 12, 14), (16, 16, 16), "cromado"), B((2, 2, 1.6), (14, 7, 2), "ferro_escuro")]


def mesa_de_restaurante():
    return [B((7, 0, 7), (9, 11, 9), "madeira_escura"), B((5, 0, 5), (11, 1, 11), "madeira_escura"), B((1, 11, 1), (15, 12, 15), "toalha"),
            B((1, 7, 1), (15, 11, 1.5), "toalha"), B((1, 7, 14.5), (15, 11, 15), "toalha"), B((1, 7, 1.5), (1.5, 11, 14.5), "toalha"),
            B((14.5, 7, 1.5), (15, 11, 14.5), "toalha")]


def cadeira_de_madeira():
    caixas = [B((3, 7, 3), (13, 8, 13), "madeira_media"), B((3, 8, 12), (4.5, 16, 13.5), "madeira_media"),
              B((11.5, 8, 12), (13, 16, 13.5), "madeira_media"), B((4.5, 11, 12.5), (11.5, 12, 13), "madeira_media"),
              B((4.5, 14, 12.5), (11.5, 15.5, 13), "madeira_media")]
    for x, z in ((3, 3), (11.5, 3), (3, 11.5), (11.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1.5, 7, z + 1.5), "madeira_media"))
    return caixas


# a escola


def carteira():
    """A carteira com a cadeira presa (uma peça): o tampo na frente (o norte, para onde o aluno olha) e o assento atrás, nos tubos de
    aço azul."""
    return [B((2, 11, 1), (14, 12, 7), "madeira_clara"), B((2.5, 9, 1.5), (13.5, 11, 6.5), "aco_azul"),
            B((2.5, 0, 3), (3.5, 9, 4), "aco_azul"), B((12.5, 0, 3), (13.5, 9, 4), "aco_azul"),
            B((3, 7, 8), (13, 8, 14), "madeira_clara"), B((3, 8, 14), (13, 14, 15), "madeira_clara"),
            B((2.5, 0, 9), (3.5, 7, 10), "aco_azul"), B((12.5, 0, 9), (13.5, 7, 10), "aco_azul"),
            B((2.5, 0, 13.5), (3.5, 14, 14.5), "aco_azul"), B((12.5, 0, 13.5), (13.5, 14, 14.5), "aco_azul"),
            B((2.5, 0.5, 3), (3.5, 1.5, 14), "aco_azul"), B((12.5, 0.5, 3), (13.5, 1.5, 14), "aco_azul")]


def mesa_do_professor():
    return [B((0, 11, 1), (16, 12, 15), "madeira_media"), B((1, 0, 2), (5, 11, 14), "madeira_media"), B((11, 0, 2), (15, 11, 14), "madeira_media"),
            B((5, 3, 13), (11, 11, 14), "madeira_media"), B((2, 12, 4), (7, 12.3, 9), "papel", sem=("north", "south", "east", "west"))] + \
        gavetas(1, 5, 2, ((1, 5), (5, 8), (8, 11)), "madeira_media")


def quadro_negro():
    return [B((0, 4, 15), (16, 14, 16), "madeira_media", {"north": "quadro_negro"}), B((0, 4, 14), (16, 4.5, 15), "madeira_media")]


def armario_de_aco():
    """O armário de aço da escola (o de duas portas, mais alto que um bloco: o modelo vai a 26 px), encostado."""
    return [B((1, 0, 3), (15, 26, 16), "aco_azul"), B((1.5, 1, 2.6), (7.8, 25, 3), "aco_azul"), B((8.2, 1, 2.6), (14.5, 25, 3), "aco_azul"),
            B((2.5, 21, 2.4), (6.8, 23, 2.6), "ferro_escuro"), B((9.2, 21, 2.4), (13.5, 23, 2.6), "ferro_escuro"),
            B((6.5, 11, 2.2), (7.3, 14, 2.6), "cromado"), B((8.7, 11, 2.2), (9.5, 14, 2.6), "cromado")]


def estante_de_livros():
    return estante("madeira_escura", "livros", (0, 8))


# a igreja


def banco_de_igreja():
    """O banco de igreja: um bloco de banco (os vizinhos lado a lado fazem o banco comprido); a frente olha para o altar."""
    return [B((0, 6, 3), (16, 7.5, 11), "madeira_media"), B((0, 7.5, 11), (16, 15, 12.5), "madeira_media"),
            B((0, 2, 11), (16, 7.5, 12.5), "madeira_media"), B((1, 0, 4), (2.5, 6, 12), "madeira_media"),
            B((13.5, 0, 4), (15, 6, 12), "madeira_media"), B((0, 1, 15), (16, 2, 16), "madeira_escura")]


def altar():
    """O altar simples: a mesa de madeira com a toalha branca encardida; nenhum símbolo, nenhuma letra."""
    return [B((1, 0, 3), (15, 14, 13), "madeira_escura"), B((0.5, 14, 2.5), (15.5, 15, 13.5), "toalha"),
            B((1, 9, 2.4), (15, 14, 3), "toalha")]


def ambao():
    giro = {"origin": [8, 11.5, 8], "axis": "x", "angle": -22.5}
    return [B((5, 0, 5), (11, 1, 11), "madeira_escura"), B((6.5, 1, 6.5), (9.5, 11, 9.5), "madeira_escura"),
            B((4, 11, 4), (12, 12.5, 12), "madeira_escura", rot=giro)]


def castical():
    """O castiçal de pé, apagado (a vela é um toco frio)."""
    return [B((5, 0, 5), (11, 1, 11), "latao"), B((7.5, 1, 7.5), (8.5, 14, 8.5), "latao"), B((6.5, 14, 6.5), (9.5, 15, 9.5), "latao"),
            B((7, 15, 7), (9, 17, 9), "louca")]


def pia_batismal():
    """A pia batismal SECA (sem água): o pé e a bacia de concreto."""
    return [B((6, 0, 6), (10, 9, 10), "concreto"), B((5, 0, 5), (11, 1, 11), "concreto_escuro"),
            B((3, 9, 3), (13, 11, 13), "concreto", {"up": "concreto_escuro"}), B((3, 11, 3), (13, 13, 4), "concreto"),
            B((3, 11, 12), (13, 13, 13), "concreto"), B((3, 11, 4), (4, 13, 12), "concreto"), B((12, 11, 4), (13, 13, 12), "concreto")]


# a casa


def cama_de_casa(parte, x0, x1, travesseiros):
    if parte == "cabeceira":
        caixas = [B((x0, 0, 14.5), (x1, 15, 16), "madeira_media"), B((x0, 0, 0), (x1, 6, 14.5), "madeira_media"),
                  B((x0 + 0.5, 6, 0), (x1 - 0.5, 9, 14.5), "colchao_listrado"), B((x0 + 0.5, 9, 0), (x1 - 0.5, 9.5, 6), "tecido_azul")]
        for a, b in travesseiros:
            caixas.append(B((a, 9, 9), (b, 10.5, 13.5), "toalha"))
        return caixas
    return [B((x0, 0, 0), (x1, 9, 1.5), "madeira_media"), B((x0, 0, 1.5), (x1, 6, 16), "madeira_media"),
            B((x0 + 0.5, 6, 1.5), (x1 - 0.5, 9, 16), "colchao_listrado"), B((x0 + 0.5, 9, 1.5), (x1 - 0.5, 9.5, 16), "tecido_azul")]


def cama_de_casal(parte):
    return cama_de_casa(parte, 0, 16, ((1.5, 7.5), (8.5, 14.5)))


def cama_de_solteiro(parte):
    return cama_de_casa(parte, 2, 14, ((4, 12),))


def criado_mudo():
    return [B((2, 0, 3), (14, 10, 15), "madeira_media"), B((5, 10, 7), (8, 11, 10), "louca"), B((6, 11, 8), (7, 14, 9), "latao"),
            B((4.5, 14, 6.5), (8.5, 17, 10.5), "tecido_bege")] + gavetas(2, 14, 3, ((5, 9.5),), "madeira_media")


def guarda_roupa():
    """O guarda-roupa de duas portas (o modelo vai a 29 px, mais alto que o bloco), encostado."""
    return [B((0, 0, 4), (16, 28, 16), "madeira_media"), B((0, 28, 3.5), (16, 29, 16), "madeira_escura"),
            B((7.8, 1, 3.6), (8.2, 27, 4), "madeira_escura"), B((6.5, 12, 3.4), (7.3, 16, 4), "latao"), B((8.7, 12, 3.4), (9.5, 16, 4), "latao")]


def sofa():
    """Um bloco de sofá, sem braço (os vizinhos lado a lado fazem o sofá comprido)."""
    return [B((0, 0, 3), (16, 6, 15), "tecido_marrom"), B((0, 6, 2), (16, 8, 13), "tecido_marrom"), B((0, 6, 13), (16, 15, 16), "tecido_marrom")]


def poltrona():
    return [B((1, 0, 2), (15, 6, 15), "tecido_bege"), B((3, 6, 2), (13, 8, 13), "tecido_bege"), B((1, 6, 13), (15, 16, 15.5), "tecido_bege"),
            B((1, 6, 2), (3, 11, 13), "tecido_bege"), B((13, 6, 2), (15, 11, 13), "tecido_bege")]


def tv_de_tubo():
    """A TV de tubo, apagada, em cima do rack de madeira: a caixa funda, a tela escura com o reflexo e os botões de lado."""
    return [B((1, 0, 3), (15, 6, 14), "madeira_escura"), B((3, 6, 4), (13, 15, 13), "plastico_preto"),
            B((4, 7, 3.6), (11, 14, 4), "plastico_preto", {"north": "tela"}), B((11.5, 11, 3.7), (12.3, 12, 4), "cromado"),
            B((11.5, 9, 3.7), (12.3, 10, 4), "cromado"), B((5, 7, 13), (11, 13, 15), "plastico_preto")]


def mesa_de_centro():
    caixas = [B((1, 5, 3), (15, 6, 13), "madeira_escura")]
    for x, z in ((1.5, 3.5), (13.5, 3.5), (1.5, 11.5), (13.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1, 5, z + 1), "madeira_escura"))
    return caixas


def tapete_sujo():
    return [B((1, 0, 0), (15, 0.5, 16), "tapete")]


def fogao():
    return [B((1, 0, 2), (15, 14, 15), "plastico_branco", {"up": "fogao_topo"}), B((3, 3, 1.6), (13, 10, 2), "plastico_preto"),
            B((3, 10.6, 1.4), (13, 11.2, 1.8), "cromado"), B((2, 12, 1.6), (14, 13.5, 2), "plastico_branco"),
            B((1, 14, 14), (15, 17, 15), "plastico_branco")]


def geladeira():
    """A geladeira de casa (vazia, a porta fechada; o modelo vai a 28 px), encostada."""
    return [B((1, 0, 3), (15, 28, 16), "plastico_branco"), B((1, 20, 2.6), (15, 20.4, 3), "plastico_bege"),
            B((12, 8, 2), (13, 18, 2.6), "cromado"), B((12, 22, 2), (13, 26, 2.6), "cromado")]


def pia_de_cozinha():
    """A pia SECA (sem água): o gabinete, o tampo de inox, a cuba escura e a torneira."""
    return [B((0, 0, 3), (16, 13, 16), "madeira_clara"), B((0, 13, 2), (16, 14, 16), "cromado"),
            B((3, 14, 4), (13, 14.05, 12), "ferro_escuro", sem=("north", "south", "east", "west", "down")),
            B((7.5, 14, 13), (8.5, 17, 14), "cromado"), B((7.5, 16, 10), (8.5, 17, 13), "cromado"),
            B((7.8, 1, 2.6), (8.2, 12, 3), "madeira_escura")]


def mesa_de_jantar():
    caixas = [B((0, 11, 1), (16, 12.5, 15), "madeira_media")]
    for x, z in ((1, 2), (13.5, 2), (1, 12.5), (13.5, 12.5)):
        caixas.append(B((x, 0, z), (x + 1.5, 11, z + 1.5), "madeira_media"))
    return caixas


def privada():
    """A privada SECA, encostada (a caixa na parede)."""
    return [B((5, 0, 4), (11, 6, 12), "louca"), B((4, 6, 2), (12, 9, 12), "louca"), B((4, 9, 2), (12, 9.6, 12), "plastico_branco"),
            B((4, 6, 12), (12, 15, 15.5), "louca"), B((3.5, 15, 11.5), (12.5, 16, 16), "louca")]


def pia_de_banheiro():
    return [B((6, 0, 9), (10, 10, 13), "louca"), B((3, 10, 5), (13, 13, 15), "louca"), B((7.5, 13, 13), (8.5, 15, 14), "cromado"),
            B((7.5, 14.5, 11), (8.5, 15, 13), "cromado")]


def box_de_banheiro():
    """O box: o piso de azulejo, o vidro sujo na frente e no lado e o chuveiro seco na parede (o encostado)."""
    return [B((0, 0, 0), (16, 1, 16), "azulejo"), B((0, 1, 0.5), (16, 16, 0.5), "vidro", sem=("east", "west", "up", "down")),
            B((15.5, 1, 0.5), (15.5, 16, 16), "vidro", sem=("north", "south", "up", "down")),
            B((7, 13, 14), (9, 14, 16), "cromado"), B((6.5, 12.5, 12), (9.5, 13, 15), "cromado")]


# o lixo das ruas


def saco_de_lixo():
    return [B((4, 0, 4), (12, 7, 12), "saco"), B((5, 7, 5), (11, 8, 11), "saco"), B((7, 8, 7), (9, 10, 9), "saco")]


def sacos_de_lixo():
    return [B((1, 0, 2), (8, 7, 9), "saco"), B((8, 0, 1), (15, 6, 8), "saco"), B((4, 0, 8), (12, 8, 15), "saco"),
            B((5, 6, 4), (11, 11, 10), "saco")]


def entulho_solto():
    return [B((1, 0, 2), (7, 4, 8), "concreto"), B((7, 0, 5), (14, 3, 13), "concreto_escuro"), B((3, 0, 9), (8, 5, 14), "concreto"),
            B((5, 3, 5), (9, 6, 9), "concreto_escuro"), B((2, 4, 6), (13, 4.6, 6.6), "ferro_escuro")]


def lixo_espalhado():
    return [B((0, 0, 0), (16, 0.25, 16), "lixo", sem=("north", "south", "east", "west"))]


def pneu_solto():
    """O pneu solto deitado (a arte comum do pneu, o plano da variação §9.7, 17/10/2026): o anel REDONDO de oito pedaços (os quatro retos
    e os quatro girados 45 graus), a banda cinza nos lados e o flanco com o talão em cima; o vão do aro no meio (antes, o quadrado de
    quatro barras)."""
    flanco = {"up": "pneu_flanco", "down": "pneu_flanco"}
    caixas = [B((5, 0, 1.5), (11, 4, 4.5), "pneu", flanco), B((5, 0, 11.5), (11, 4, 14.5), "pneu", flanco),
              B((1.5, 0, 5), (4.5, 4, 11), "pneu", flanco), B((11.5, 0, 5), (14.5, 4, 11), "pneu", flanco)]
    for angulo in (45, -45):
        giro = {"origin": [8, 0, 8], "axis": "y", "angle": angulo}
        caixas += [B((5, 0, 1.5), (11, 4, 4.5), "pneu", flanco, rot=giro), B((5, 0, 11.5), (11, 4, 14.5), "pneu", flanco, rot=giro)]
    return caixas


def caixa_de_papelao():
    return [B((3, 0, 3), (13, 8, 13), "papelao"), B((3, 8, 2.6), (13, 11, 3), "papelao"), B((3, 8, 13), (13, 11, 13.4), "papelao")]


# ---------------------------------------------------------------- a 3ª leva (16/10/2026)
# os guardados novos (o baú e o barril viram o móvel do cômodo; o inventário é do BlocoGuardado)


def gaveteiro():
    """O gaveteiro de madeira (a cômoda de três gavetas), encostado."""
    return ([B((1, 0, 4), (15, 13, 16), "madeira_media"), B((0.5, 13, 3.5), (15.5, 13.6, 16), "madeira_escura")]
            + gavetas(1, 15, 4, ((0.5, 4.3), (4.5, 8.5), (8.7, 12.7)), "madeira_media"))


def armario_de_cozinha():
    """O paneleiro de duas portas (o tampo de fórmica bege), encostado."""
    return [B((0, 0, 3), (16, 16, 16), "madeira_clara"), B((0, 16, 2.5), (16, 17, 16), "plastico_bege"),
            B((0.5, 1, 2.6), (7.8, 15, 3), "madeira_clara"), B((8.2, 1, 2.6), (15.5, 15, 3), "madeira_clara"),
            B((6.5, 8, 2.2), (7.3, 11, 2.6), "cromado"), B((8.7, 8, 2.2), (9.5, 11, 2.6), "cromado")]


def armario_de_armas():
    """O armário de armas da delegacia, VAZIO e FECHADO (as portas inteiras, nada à mostra; o cadeado de latão), mais alto que o bloco
    (o modelo vai a 26 px), encostado."""
    return [B((1, 0, 3), (15, 26, 16), "aco_verde"),
            B((1.5, 1, 2.6), (7.8, 25, 3), "aco_verde", {"north": "veneziana_verde"}),
            B((8.2, 1, 2.6), (14.5, 25, 3), "aco_verde", {"north": "veneziana_verde"}),
            B((7.4, 12, 2.0), (8.6, 14.5, 2.6), "latao"), B((6.8, 13, 2.3), (9.2, 13.6, 2.6), "ferro_escuro")]


def armario_de_bombeiro():
    """Os três armários estreitos do vestiário dos bombeiros (o vermelho com as frestas no alto), encostados; o modelo vai a 26 px."""
    caixas = [B((0, 0, 3), (16, 26, 16), "aco_vermelho")]
    for x0 in (0.4, 5.6, 10.8):
        caixas.append(B((x0, 1, 2.6), (x0 + 4.8, 25, 3), "aco_vermelho", {"north": "veneziana_vermelha"}))
        caixas.append(B((x0 + 3.6, 11, 2.2), (x0 + 4.2, 14, 2.6), "cromado"))
    return caixas


def bancada_de_ferramentas():
    """A bancada do galpão: o tampo grosso de madeira, o gaveteiro de aço embaixo, a prateleira de baixo, a morsa e o painel de
    ferramentas VAZIO atrás (só os ganchos)."""
    caixas = [B((0, 12, 1), (16, 14, 15), "madeira_escura"), B((10, 1, 2), (15, 12, 14), "aco_cinza"),
              B((1, 3, 2), (10, 4, 14), "aco_cinza"), B((2, 14, 2), (6, 16, 5), "ferro_escuro"), B((3, 14.5, 1), (5, 15.5, 2), "ferro_escuro"),
              B((0, 14, 15), (16, 24, 16), "madeira_clara")]
    for x, z in ((1, 2), (1, 13), (9, 13)):
        caixas.append(B((x, 0, z), (x + 1, 12, z + 1), "aco_cinza"))
    for x in (3, 7, 11):
        caixas.append(B((x, 19, 14.4), (x + 0.6, 19.6, 15), "ferro_escuro"))
    caixas += gavetas(10, 15, 2, ((1, 4.5), (4.7, 8.2), (8.4, 11.9)), "aco_cinza")
    return caixas


def tambor_():
    """O tambor de 200 litros, VAZIO e fechado (sem rótulo): o corpo, os dois aros e o bujão da tampa."""
    return [B((3, 0, 3), (13, 15, 13), "tambor", {"up": "aco_azul", "down": "aco_azul"}),
            B((2.6, 4.5, 2.6), (13.4, 5.5, 13.4), "aco_azul"), B((2.6, 10.5, 2.6), (13.4, 11.5, 13.4), "aco_azul"),
            B((3.4, 15, 3.4), (12.6, 15.4, 12.6), "aco_azul"), B((9, 15.4, 5), (10.5, 16, 6.5), "ferro_escuro")]


# a delegacia e o presídio


def grade_de_cela():
    """A grade da cela: as barras de ferro de pé (o plano corre ao longo de x, no meio do bloco), a travessa de baixo, a do meio e a de
    cima."""
    caixas = [B((0, 0, 7), (16, 1, 9), "ferro_escuro"), B((0, 15, 7), (16, 16, 9), "ferro_escuro"), B((0, 8, 7.4), (16, 9, 8.6), "ferro_escuro")]
    for x in (0.2, 3.3, 6.4, 9.5, 12.6, 14.8):
        caixas.append(B((x, 1, 7.4), (x + 1.2, 15, 8.6), "ferro_escuro"))
    return caixas


def porta_de_cela():
    """A porta da cela ABERTA: a travessa de cima e o batente na linha da grade; a folha de grade girada na dobradiça, encostada no lado,
    aberta para a frente (o vão livre para passar)."""
    caixas = [B((0, 15, 7), (16, 16, 9), "ferro_escuro"), B((0, 0, 7), (1.2, 15, 9), "ferro_escuro"), B((14.8, 0, 7), (16, 15, 9), "ferro_escuro"),
              B((0.2, 1, 0), (1.4, 2, 7), "ferro_escuro"), B((0.2, 13, 0), (1.4, 14, 7), "ferro_escuro"), B((0.2, 7, 0), (1.4, 8, 7), "ferro_escuro")]
    for z in (0.3, 3, 5.6):
        caixas.append(B((0.2, 1, z), (1.4, 14, z + 1.1), "ferro_escuro"))
    return caixas


def beliche():
    """O beliche de ferro da cela (as duas camas num bloco, os colchões finos e manchados), encostado."""
    caixas = []
    for x, z in ((0, 0), (14.5, 0), (0, 14.5), (14.5, 14.5)):
        caixas.append(B((x, 0, z), (x + 1.5, 16, z + 1.5), "ferro_escuro"))
    for y in (3, 10):
        caixas.append(B((0, y, 0), (16, y + 1.5, 16), "ferro_escuro"))
        caixas.append(B((0.6, y + 1.5, 0.6), (15.4, y + 3, 15.4), "colchao_listrado"))
    return caixas


def privada_de_aco():
    """A privada de aço inox da cela, SECA (o vaso e a pia juntos na parede), encostada."""
    return [B((4, 0, 6), (12, 4, 15), "cromado"), B((3.5, 4, 3.5), (12.5, 8, 14), "cromado"), B((5, 8, 5), (11, 8.05, 12), "ferro_escuro"),
            B((3, 4, 13), (13, 11, 16), "cromado"), B((5, 11, 11.5), (11, 12, 16), "cromado"), B((7.6, 11.5, 14), (8.4, 12, 15), "ferro_escuro")]


# os bombeiros


def mangueira_enrolada():
    """A mangueira de incêndio enrolada, SECA, DE PÉ (a 4ª leva: a deitada parecia uma bandeja): o rolo redondo (as fatias de 1 px
    seguindo o círculo, com a espiral da lona na frente e atrás), encostado, e o esguicho de latão no chão."""
    caixas = []
    for k in range(13):
        y0 = k
        meio = y0 + 0.5 - 6.5
        meia = (6.5 ** 2 - meio ** 2) ** 0.5
        if meia < 1:
            continue
        caixas.append(B((8 - meia, y0, 9), (8 + meia, y0 + 1, 13.5), "lona", {"north": "mangueira", "south": "mangueira"}))
    caixas += [B((6.5, 0, 6), (13, 1.4, 7.6), "lona"), B((11.5, 0, 4), (13, 1.4, 6), "lona"), B((10.5, 0, 2.5), (14, 1.8, 4.2), "latao")]
    return caixas


def capacetes_no_gancho():
    """O cabide de parede dos bombeiros: a tábua com os ganchos e os capacetes pendurados (o amarelo e o vermelho, sem emblema)."""
    caixas = [B((0, 9, 15), (16, 13, 16), "madeira_escura")]
    for x0, mat in ((1.5, "plastico_amarelo"), (9.5, "plastico_vermelho")):
        caixas.append(B((x0 + 2, 10, 13.5), (x0 + 3, 11, 15), "ferro_escuro"))
        caixas.append(B((x0, 5, 9.5), (x0 + 5, 10, 14.5), mat))
        caixas.append(B((x0 - 0.5, 5, 8.5), (x0 + 5.5, 5.8, 15), mat))
    return caixas


# a indústria: o galpão e o refeitório


def prateleira_porta_pallet():
    """A prateleira porta-pallet do galpão, quase vazia (o modelo vai a 26 px): os montantes laranja, as longarinas azuis, os dois
    estrados de madeira e uma caixa de papelão esquecida embaixo."""
    caixas = []
    for x in (0, 14.5):
        for z in (1, 13.5):
            caixas.append(B((x, 0, z), (x + 1.5, 26, z + 1.5), "aco_laranja"))
    for y in (8, 21):
        caixas.append(B((0, y, 1), (16, y + 1.5, 2.5), "aco_azul"))
        caixas.append(B((0, y, 13.5), (16, y + 1.5, 15), "aco_azul"))
        caixas.append(B((1.5, y + 1.5, 2), (14.5, y + 2.5, 14), "madeira_clara"))
    caixas.append(B((3, 10, 4), (9, 15, 11), "papelao"))
    return caixas


def mesa_de_refeitorio():
    """Um pedaço da mesa comprida do refeitório (os vizinhos lado a lado fazem a mesa inteira): o tampo de fórmica, o pé de aço e os dois
    bancos presos, um de cada lado."""
    return [B((0, 10, 4), (16, 11, 12), "plastico_bege"), B((7, 0, 6.5), (9, 10, 9.5), "aco_cinza"), B((0, 1, 7.4), (16, 2, 8.6), "aco_cinza"),
            B((0, 6, 0.5), (16, 7, 3), "plastico_bege"), B((0, 6, 13), (16, 7, 15.5), "plastico_bege"),
            B((7.5, 0, 1), (8.5, 6, 2.5), "aco_cinza"), B((7.5, 0, 13.5), (8.5, 6, 15), "aco_cinza")]


# o lixo na calçada de meia-laje (a camada fina, meio bloco abaixo: o bloco fica em cima da laje e o desenho desce até ela)


def lixo_na_laje():
    return [B((0, -8, 0), (16, -7.75, 16), "lixo", sem=("north", "south", "east", "west"))]


def papelada_na_laje():
    return [B((0, -8, 0), (16, -7.75, 16), "papel", sem=("north", "south", "east", "west"))]


# ---------------------------------------------------------------- a 4ª leva (16/10/2026)
# a sala de controle da indústria


def painel_de_controle():
    """O painel de controle da sala de controle (o console), APAGADO: o gabinete de aço, o tampo inclinado com os botões e os mostradores
    (sem letra nem número) e o painel de pé atrás, com os mostradores redondos; encostado (o operador fica na frente)."""
    return [B((0.5, 0, 5), (15.5, 9, 16), "aco_cinza", {"north": "aco_bege"}), B((0.5, 9, 13), (15.5, 16, 16), "aco_cinza", {"north": "painel_de_botoes"}),
            B((0.5, 8.6, 5), (15.5, 9.6, 13.2), "aco_cinza", {"up": "painel_de_botoes"}, rot={"origin": [8, 9, 13], "axis": "x", "angle": -22.5}),
            B((0.5, 9.8, 4.4), (15.5, 10.4, 5.2), "ferro_escuro"), B((0, 15.6, 12.6), (16, 16.4, 16), "aco_cinza")]


def quadro_eletrico():
    """O quadro elétrico de parede (desligado): a caixa de aço com a porta, a fresta, a maçaneta e o eletroduto subindo; encostado."""
    return [B((2, 2, 12), (14, 15, 16), "aco_cinza"), B((2.4, 2.4, 11.6), (13.6, 14.6, 12), "aco_cinza", {"north": "veneziana_verde"}),
            B((11.5, 7.5, 11.2), (12.5, 9.5, 11.6), "ferro_escuro"), B((7, 15, 13.5), (9, 16, 15.5), "ferro_escuro"),
            B((7, 0, 13.5), (9, 2, 15.5), "ferro_escuro")]


# a oficina do posto


def pilha_de_pneus():
    """A pilha de pneus velhos (quatro, cada um um pouco torto): a banda e o miolo escuro de cima."""
    caixas = []
    for k, (dx, dz) in enumerate(((0, 0), (0.6, -0.4), (-0.5, 0.5), (0.3, 0.6))):
        y = k * 4
        caixas.append(B((3 + dx, y + 0.5, 1.5 + dz), (13 + dx, y + 3.5, 14.5 + dz), "pneu", {"up": "pneu_flanco", "down": "pneu_flanco"}))
        caixas.append(B((1.5 + dx, y + 0.5, 3 + dz), (14.5 + dx, y + 3.5, 13 + dz), "pneu", {"up": "pneu_flanco", "down": "pneu_flanco"}))
        caixas.append(B((4 + dx, y, 4 + dz), (12 + dx, y + 0.5, 12 + dz), "ferro_escuro"))
        caixas.append(B((4 + dx, y + 3.5, 4 + dz), (12 + dx, y + 4, 12 + dz), "ferro_escuro"))
    caixas.append(B((5.5, 15.8, 5.5), (10.5, 16, 10.5), "ferro_escuro"))
    return caixas


def pilha_de_pneus_tombada():
    """A pilha de pneus TOMBADA (o plano da variação §5.3 A, 17/10/2026): três pneus escorregados e deitados, o de cima apoiado na beira do
    outro (antes, o tombar da pilha punha os quatro de pé em fila, como uma parede de pneus)."""
    caixas = []
    flanco = {"up": "pneu_flanco", "down": "pneu_flanco"}
    for dx, dy, dz, inclina in ((-2, 0, -2, 0), (2.5, 0, 2, 0), (0.5, 3.4, -0.5, 22.5)):
        rot = {"origin": [8 + dx, dy, 8 + dz], "axis": "x", "angle": inclina} if inclina else None
        caixas.append(B((3 + dx, dy, 1.5 + dz), (13 + dx, dy + 3.5, 14.5 + dz), "pneu", flanco, rot=rot))
        caixas.append(B((1.5 + dx, dy, 3 + dz), (14.5 + dx, dy + 3.5, 13 + dz), "pneu", flanco, rot=rot))
    return caixas


def macaco_hidraulico():
    """O macaco jacaré da oficina, largado: o corpo vermelho baixo, as rodinhas, o braço com o prato e o cabo."""
    caixas = [B((4, 1, 3), (12, 3.5, 13), "plastico_vermelho"), B((5.5, 3.5, 2), (10.5, 5, 6), "ferro_escuro"),
              B((6, 5, 2.5), (10, 5.6, 5.5), "ferro_escuro"), B((7.4, 2, 13), (8.6, 3, 16), "cromado")]
    for x, z in ((4, 3), (10.5, 3), (4, 11.5), (10.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1.5, 1.2, z + 1.5), "borracha"))
    return caixas


def carrinho_de_ferramentas():
    """O carrinho de ferramentas vermelho (as gavetas fechadas, vazias), as rodinhas, a bandeja de cima e a alça."""
    caixas = [B((2, 2, 4), (14, 13, 13), "aco_vermelho"), B((2, 13, 4), (14, 14, 13), "ferro_escuro"),
              B((3, 11.5, 13), (13, 12.5, 14.6), "cromado")]
    caixas += gavetas(2, 14, 4, ((2, 4.5), (4.5, 7), (7, 9.5), (9.5, 12.5)), "aco_vermelho")
    for x, z in ((2.5, 4.5), (11.5, 4.5), (2.5, 10.5), (11.5, 10.5)):
        caixas.append(B((x, 0, z), (x + 2, 2, z + 2), "borracha"))
    return caixas


# a lavanderia e o cabeleireiro


def maquina_de_lavar():
    """A máquina de lavar de abrir na frente, SECA e parada: o gabinete branco, a porta redonda (o vidro escuro, sem água) e o painel
    de cima com os botões redondos (sem letra); encostada."""
    return [B((1, 0, 2), (15, 15, 16), "plastico_branco", {"north": "maquina_frente"}),
            B((3.5, 2.5, 1.5), (12.5, 11.5, 2), "cromado", {"north": "porta_da_maquina"})]


def cesto_de_roupa():
    """O cesto de vime com a roupa velha amontoada (o pano sem estampa)."""
    return [B((3, 0, 3), (13, 8, 4), "vime"), B((3, 0, 12), (13, 8, 13), "vime"), B((3, 0, 4), (4, 8, 12), "vime"),
            B((12, 0, 4), (13, 8, 12), "vime"), B((4, 0, 4), (12, 0.5, 12), "vime"), B((4, 5, 4), (12, 8.5, 12), "tecido_azul"),
            B((5, 8.5, 6), (10, 9, 11), "tecido_bege")]


def cadeira_de_cabeleireiro():
    """A cadeira de cabeleireiro: o pé redondo cromado, a coluna, o descanso dos pés, o assento e o encosto de couro rachado e os
    braços."""
    return [B((4, 0, 4), (12, 1, 12), "cromado"), B((7, 1, 7), (9, 6, 9), "cromado"), B((5, 1.5, 0.5), (11, 2.5, 4), "cromado"),
            B((3, 6, 3), (13, 9, 13), "couro"), B((3, 9, 11.5), (13, 19, 13.5), "couro"), B((5.5, 19, 11.8), (10.5, 21.5, 13.2), "couro"),
            B((1.8, 9, 4), (3, 11.5, 12), "couro"), B((13, 9, 4), (14.2, 11.5, 12), "couro"),
            B((2, 6.5, 6), (2.6, 9, 7), "cromado"), B((13.4, 6.5, 6), (14, 9, 7), "cromado")]


def bancada_com_espelho():
    """A bancada do cabeleireiro: o balcão encostado e, na parede em cima dele, o espelho manchado (de 14 a 30 px: o reflexo é só a
    mancha, nada desenhado)."""
    return [B((0, 0, 9), (16, 12, 16), "madeira_clara"), B((0, 12, 8.4), (16, 13, 16), "plastico_bege"),
            B((0.5, 1, 8.6), (15.5, 11, 9), "madeira_clara"), B((1, 14, 15), (15, 30, 16), "cromado", {"north": "espelho"}, uvdy=14),
            B((2, 13, 13), (5, 14, 15), "plastico_preto")]


def secador_de_cabelo():
    """O secador de capacete do salão: a cadeira, a haste atrás e o capacete branco por cima (o modelo vai a 24 px)."""
    caixas = [B((3, 6, 3), (13, 8, 13), "couro"), B((3, 8, 11.5), (13, 15, 13), "couro"), B((7.4, 0, 13.4), (8.6, 21, 14.6), "cromado"),
              B((4, 17, 5.5), (12, 24, 13.5), "plastico_branco", uvdy=8), B((5, 16.4, 6.5), (11, 17, 12.5), "plastico_preto")]
    for x, z in ((3.5, 3.5), (11.5, 3.5), (3.5, 11.5), (11.5, 11.5)):
        caixas.append(B((x, 0, z), (x + 1, 6, z + 1), "cromado"))
    return caixas


# as paredes e as janelas


def quadro_na_parede():
    """O quadro pendurado na parede: a moldura de madeira e a tela com as manchas de cor (sem desenho que se reconheça, sem letra); não
    tem colisão. A revisão da 4ª leva (16/10/2026): o bloco fica NA ALTURA DO QUADRO (o Mobiliar põe no bloco de cima do piso), de 0 a
    10 px; antes ficava no bloco do chão, desenhado de 16 a 26, e a mira, que só testa o bloco por onde passa, não achava o quadro."""
    return [B((2, 0, 15), (14, 10, 16), "madeira_escura", {"north": "quadro_abstrato"}),
            B((7.5, 10, 15.5), (8.5, 11, 16), "ferro_escuro")]


def vaso_decorativo():
    """O vaso de cerâmica de enfeite, vazio e seco: o pé, a barriga com a faixa escura, o gargalo e a boca (sem pintura que se
    reconheça)."""
    return [B((5, 0, 5), (11, 1.5, 11), "ceramica"), B((4, 1.5, 4), (12, 8, 12), "ceramica"), B((3.9, 4.5, 3.9), (12.1, 5.5, 12.1), "madeira_escura"),
            B((5.5, 8, 5.5), (10.5, 10.5, 10.5), "ceramica"), B((5, 10.5, 5), (11, 12, 11), "ceramica")]


def cortina_rasgada():
    """A cortina rasgada na janela (o pano com os rasgos e os buracos, de recorte): o varão no alto, o pano da esquerda inteiro até
    embaixo e o da direita mais curto, rasgado; sem colisão."""
    return [B((0, 30, 14.4), (16, 31, 15.2), "cromado", uvdy=16),
            B((0, 16, 14.6), (7.5, 30, 14.6), "cortina", sem=("east", "west", "up", "down"), uvdy=16),
            B((0, 2, 14.6), (7.5, 16, 14.6), "cortina", sem=("east", "west", "up", "down")),
            B((10, 16, 14.6), (16, 30, 14.6), "cortina", sem=("east", "west", "up", "down"), uvdy=16),
            B((10, 9, 14.6), (16, 16, 14.6), "cortina", sem=("east", "west", "up", "down"))]


# o lixo de volume na calçada de meia-laje (meio bloco abaixo)


def saco_na_laje():
    return descer(saco_de_lixo(), 8)


def sacos_na_laje():
    return descer(sacos_de_lixo(), 8)


def caixa_na_laje():
    return descer(caixa_de_papelao(), 8)


def entulho_na_laje():
    return descer(entulho_solto(), 8)


def pneu_na_laje():
    return descer(pneu_solto(), 8)


# ---------------------------------------------------------------- o comércio das cidades (a ressalva 5 do dono, 16/10/2026)


# ---------------------------------------------------------------- a atualização de variação (a frente 1L, 17/10/2026): o lixo novo das ruas
# os miúdos passáveis (sem colisão), cada um com dois arranjos pela posição (o espelhado: ARRANJOS)


def sacola_rasgada():
    """A sacola plástica rasgada: o saquinho murcho (6 × 3 × 5 px) e o que saiu dele na camada fina (a casca, o papel, a embalagem)."""
    return [B((5, 0, 6), (11, 3, 11), "sacola"), B((6, 3, 7), (9, 3.5, 9), "sacola"),
            B((1, 0, 1), (15, 0.25, 15), "lixo_da_sacola", sem=("north", "south", "east", "west"))]


def jornal_no_chao():
    """O jornal no chão: duas folhas na camada (uma girada) e uma dobrada (1 px); as colunas em blocos de cinza, nunca letra."""
    lados = ("north", "south", "east", "west")
    return [B((1, 0, 2), (10, 0.25, 9), "jornal", sem=lados),
            B((6, 0.25, 7), (14, 0.5, 14), "jornal", sem=lados, rot={"origin": [10, 0, 10], "axis": "y", "angle": 22.5}),
            B((3, 0, 10), (8, 1, 13), "jornal")]


def garrafa_pet():
    """A garrafa PET deitada (2,5 × 2,5 × 7 px), com o gargalo e a tampa, sem rótulo."""
    giro = {"origin": [8, 0, 8], "axis": "y", "angle": 22.5}
    return [B((6.75, 0, 4.5), (9.25, 2.5, 11), "pet", rot=giro), B((7.25, 0.4, 11), (8.75, 1.9, 12.2), "pet", rot=giro),
            B((7.4, 0.5, 12.2), (8.6, 1.8, 13), "pet_tampa", rot=giro)]


def garrafas_de_vidro():
    """Duas garrafas de vidro deitadas (a marrom e a verde, sem rótulo) e um caco."""
    giro = {"origin": [5, 0, 7], "axis": "y", "angle": -22.5}
    return [B((3.5, 0, 3), (6, 2.5, 9.5), "vidro_marrom", rot=giro), B((4.1, 0.5, 9.5), (5.4, 1.9, 12), "vidro_marrom", rot=giro),
            B((9, 0, 7), (11.5, 2.5, 13.5), "vidro_verde"), B((9.6, 0.5, 4.5), (10.9, 1.9, 7), "vidro_verde"),
            B((12, 0, 2), (14, 0.5, 4), "vidro_verde")]


def latas_amassadas():
    """Três latas achatadas: o alumínio e uma cor lisa, sem marca."""
    return [B((3, 0, 4), (6, 1.5, 6.5), "lata"),
            B((9, 0, 9), (12, 2, 11), "lata_vermelha", rot={"origin": [10.5, 0, 10], "axis": "y", "angle": 22.5}),
            B((6, 0, 11), (8.5, 1, 14), "lata")]


def cacos_de_vidro():
    """Os cacos do vidro de janela no chão (a camada fina; as garrafas quebradas são os cacos de garrafa)."""
    return [B((0, 0, 0), (16, 0.25, 16), "cacos_de_janela", sem=("north", "south", "east", "west"))]


def espelhar(caixas):
    """As mesmas caixas espelhadas em x (o segundo arranjo de um miúdo: o jogo sorteia pela posição): o giro em y e em z troca o sinal."""
    troca = {"east": "west", "west": "east"}
    novas = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        rot = None
        if c["rot"]:
            rot = dict(c["rot"])
            rot["origin"] = [16 - rot["origin"][0], rot["origin"][1], rot["origin"][2]]
            if rot["axis"] in ("y", "z"):
                rot["angle"] = -rot["angle"]
        novas.append({**c, "de": [16 - b[0], a[1], a[2]], "ate": [16 - a[0], b[1], b[2]], "rot": rot,
                      "faces": {troca.get(f, f): m for f, m in c["faces"].items()}, "sem": tuple(troca.get(f, f) for f in c["sem"])})
    return novas


def organizador_de_fila():
    """O organizador de fila do salão do banco: a base redonda de ferro, o poste cromado e a fita (sem letra) indo até o próximo, a leste."""
    return [B((5, 0, 5), (11, 1, 11), "ferro_escuro"), B((6, 1, 6), (10, 1.5, 10), "ferro_escuro"),
            B((7.2, 1.5, 7.2), (8.8, 14, 8.8), "cromado"), B((6.8, 14, 6.8), (9.2, 15, 9.2), "cromado"),
            B((8.8, 12, 7.5), (9.8, 13.6, 8.5), "ferro_escuro"), B((9.8, 12.2, 7.8), (16, 13.4, 8.2), "tecido_azul")]


def motor_no_cavalete():
    """O motor de carro tirado e posto no cavalete da oficina: o cavalete vermelho com as rodinhas, o bloco, a tampa de válvulas, as polias
    e o coletor (sem marca)."""
    caixas = [B((3, 6, 4), (13, 7, 12), "aco_vermelho"), B((4, 7, 5), (12, 12, 11), "ferro_escuro"),
              B((4.5, 12, 6), (11.5, 13.5, 10), "aco_cinza"), B((6, 8, 4), (9, 11, 5), "borracha"),
              B((9.5, 9, 4.2), (11, 10.5, 5), "cromado"), B((12, 8.5, 6), (13, 11, 10), "ferro_escuro"),
              B((5, 6.5, 11), (11, 10, 12), "aco_cinza")]
    for x, z in ((3, 4), (12, 4), (3, 11), (12, 11)):
        caixas.append(B((x, 1.2, z), (x + 1, 6, z + 1), "aco_vermelho"))
        caixas.append(B((x - 0.2, 0, z - 0.2), (x + 1.2, 1.2, z + 1.2), "borracha"))
    return caixas


def compressor_de_ar():
    """O compressor de ar da oficina: o tanque deitado, os pés, o cabeçote com o volante de polia, o manômetro e a alça."""
    return [B((2, 2, 4), (14, 7, 12), "aco_vermelho"), B((2, 1, 5), (14, 8, 11), "aco_vermelho"),
            B((3, 0, 5), (4, 1.5, 11), "ferro_escuro"), B((12, 0, 5), (13, 1.5, 11), "ferro_escuro"),
            B((4, 8, 5), (9, 12, 10), "ferro_escuro"), B((9, 7.5, 6), (10, 12.5, 11), "cromado"),
            B((11, 8, 7), (12.5, 9.5, 8.5), "cromado"), B((1, 7, 7.5), (2, 10, 8.5), "cromado"),
            B((5, 12, 6), (8, 13, 9), "aco_cinza")]


# ---------------------------------------------------------------- a atualização de variação, a parte 2 da decoração (a frente 2D, 17/10/2026)
# o pedido do dono (16/10/2026): "identificar itens complementares aos já existentes"; no escritório, a impressora, o notebook, os papéis no
# chão ou empilhados nas mesas, "a cadeira do chefe diferente da dos funcionários". O plano §6.2 com o corte 2 (10 blocos de prioridade A,
# as variantes desenhadas da mesa, da giratória, do balcão e da mesa de bar). Nada de letra, número nem marca; nada aceso.


def mesa_lisa():
    """A mesa de escritório sem nada em cima (o tampo, os pés de chapa e o painel de trás): a base das variantes."""
    return [B((0, 11, 1), (16, 12, 15), "madeira_clara"), B((11, 0, 2), (15, 11, 14), "aco_cinza"),
            B((1, 0, 2), (2, 11, 14), "aco_cinza"), B((2, 3, 13), (11, 11, 14), "aco_cinza")]


def mesa_notebook():
    """A mesa com o NOTEBOOK aberto (a tela apagada, inclinada para trás) e o mouse."""
    return mesa_lisa() + [B((4, 12, 3.5), (12, 12.6, 9), "aco_cinza", {"up": "plastico_preto"}),
                          B((4, 12.6, 9), (12, 18, 9.6), "aco_cinza", {"north": "tela"}, rot={"origin": [8, 12.6, 9.3], "axis": "x", "angle": 22.5}),
                          B((13, 12, 4), (14.2, 12.6, 5.6), "plastico_preto")]


def mesa_papeis():
    """A mesa com os PAPÉIS EMPILHADOS e as pastas (o pedido do dono: "papéis ... empilhados nas mesas"): duas pilhas e as pastas coloridas."""
    return mesa_lisa() + [B((2, 12, 3), (7, 14.5, 8), "resma"), B((2.4, 14.5, 3.6), (6.6, 15.2, 7.4), "resma"),
                          B((8, 12, 2.5), (13, 13, 8), "plastico_azul"), B((8.4, 13, 3), (12.6, 13.7, 7.6), "plastico_vermelho"),
                          B((3, 12, 10), (9, 12.4, 13.5), "resma", rot={"origin": [6, 12, 11.75], "axis": "y", "angle": 22.5})]


def mesa_impressora():
    """A mesa com a IMPRESSORA de mesa (a bege, a bandeja do papel atrás e a saída na frente) e o teclado largado."""
    return mesa_lisa() + [B((3, 12, 6), (12, 15.5, 12.5), "plastico_bege", {"up": "plastico_preto"}),
                          B((4, 15.5, 10.5), (11, 16, 13), "resma"), B((4, 12.6, 3.5), (11, 13.2, 6), "plastico_preto"),
                          B((4.5, 13.2, 4), (10.5, 13.4, 5.6), "resma"), B((12.5, 12, 3), (15, 12.4, 9), "plastico_preto")]


def mesa_telefone():
    """A mesa com o TELEFONE de mesa (o fone no gancho), os papéis soltos e a caneca."""
    return mesa_lisa() + [B((9, 12, 3), (13, 13.4, 7.5), "plastico_bege"), B((9.2, 13.4, 3.6), (12.8, 14.2, 5), "plastico_preto"),
                          B((10, 13.4, 5.8), (12, 13.6, 7), "plastico_preto"), B((2, 12, 2), (7, 12.3, 8.5), "resma"),
                          B((3, 12, 10), (5, 14, 12), "louca")]


def mesa_vazia():
    """A mesa vazia (levaram tudo): só uma folha esquecida no tampo."""
    return mesa_lisa() + [B((6, 12, 6), (10, 12.2, 11), "resma", rot={"origin": [8, 12, 8.5], "axis": "y", "angle": -22.5})]


# o vidro inteiro (o caixilho em volta e a sujeira) espremido na face baixa da estufa, do pote e do copo (a revisão da 2D, 17/10/2026): a UV
# da caixa cortada em 0..16 pegava só a linha do caixilho, esticada, e o vidro saía cinza e cheio, como um bloco
VIDRO_INTEIRO = {f: [0, 0, 16, 16] for f in ("north", "south", "east", "west")}


def balcao_estufa():
    """O balcão com a ESTUFA de salgados (o vidro sujo, a prateleira de dentro, vazia) em cima."""
    return balcao() + [B((1.5, 14, 4), (14.5, 14.5, 13.5), "cromado"),
                       B((1.5, 14.5, 4), (14.5, 19.5, 13.5), "vidro", sem=("down", "up"), uvs=VIDRO_INTEIRO),
                       B((2, 16.8, 4.5), (14, 17.2, 13), "cromado"), B((1.5, 19.5, 4), (14.5, 20, 13.5), "cromado")]


def balcao_baleiro():
    """O balcão com o BALEIRO (o pote de vidro com a tampa vermelha e as balas no fundo, sem rótulo) e a caixinha de chiclete."""
    # as balas a 0,3 px para dentro do vidro do pote (no mesmo plano, as faces piscariam: a lição duas-faces-no-mesmo-plano-piscam)
    return balcao() + [B((5.8, 14, 6.3), (10.2, 15.8, 10.7), "plastico_amarelo", sem=("down",)),
                       B((5.8, 15.8, 6.3), (10.2, 16.6, 10.7), "plastico_verde"),
                       B((5.5, 14, 6), (10.5, 19, 11), "vidro", sem=("down", "up"), uvs=VIDRO_INTEIRO),
                       B((5.2, 19, 5.7), (10.8, 20, 11.3), "plastico_vermelho"), B((11.5, 14, 4), (14, 15.2, 6.5), "plastico_azul")]


def balcao_recepcao():
    """O balcão da RECEPÇÃO: os papéis, a prancheta e o telefone de mesa."""
    return balcao() + [B((10, 14, 4), (14, 15.4, 8.5), "plastico_bege"), B((10.2, 15.4, 4.6), (13.8, 16.2, 6), "plastico_preto"),
                       B((2, 14, 4), (8, 14.3, 11), "resma"), B((3, 14.3, 5), (7.5, 14.6, 9), "madeira_escura")]


def mesa_de_bar_garrafas():
    """A mesa de bar com as GARRAFAS (a verde e a marrom, sem rótulo) e os copos da última rodada."""
    return mesa_de_bar() + [B((4, 12, 4), (5.6, 17, 5.6), "vidro_verde"), B((4.4, 17, 4.4), (5.2, 19, 5.2), "vidro_verde"),
                            B((10, 12, 9.5), (11.6, 16.5, 11.1), "vidro_marrom"), B((10.4, 16.5, 9.9), (11.2, 18.5, 10.7), "vidro_marrom"),
                            B((8, 12, 4.5), (9.4, 14, 5.9), "vidro", sem=("down",), uvs=VIDRO_INTEIRO),
                            B((4.5, 12, 10), (5.9, 14, 11.4), "vidro", sem=("down",), uvs=VIDRO_INTEIRO)]


def cadeira_de_diretor():
    """A CADEIRA DE DIRETOR (o pedido do dono: "a cadeira do chefe diferente da dos funcionários"): a base de estrela cromada, o assento
    largo e o encosto alto de couro preto com o apoio da cabeça, os braços estofados."""
    return [B((2.5, 0, 7.5), (13.5, 1, 8.5), "cromado"), B((7.5, 0, 2.5), (8.5, 1, 13.5), "cromado"), B((7.4, 1, 7.4), (8.6, 6, 8.6), "cromado"),
            B((2.5, 6, 2.5), (13.5, 8.5, 13.5), "couro"), B((2.5, 8.5, 12), (13.5, 18.5, 14.5), "couro"),
            B((3.5, 18.5, 12.2), (12.5, 20, 14.3), "couro"), B((1.5, 8.5, 4), (2.5, 11, 11), "couro"), B((13.5, 8.5, 4), (14.5, 11, 11), "couro"),
            B((1.7, 6.5, 9), (2.3, 8.5, 10), "cromado"), B((13.7, 6.5, 9), (14.3, 8.5, 10), "cromado")]


def cadeira_fixa():
    """A CADEIRA FIXA (a da visita e da reunião): os quatro pés de tubo, o assento e o encosto estofados em azul."""
    caixas = [B((3, 6, 3), (13, 7.5, 13), "tecido_azul"), B((3, 7.5, 12), (13, 15, 13.5), "tecido_azul"),
              B((3, 5.5, 3), (13, 6, 13), "ferro_escuro")]
    for x, z in ((3, 3), (12, 3), (3, 12), (12, 12)):
        caixas.append(B((x, 0, z), (x + 1, 5.5, z + 1), "ferro_escuro"))
    return caixas


def arquivo_revirado():
    """O ARQUIVO REVIRADO (a sala saqueada; não guarda nada): as gavetas de cima puxadas, as pastas e as folhas saindo, a de baixo torta."""
    return [B((2, 0, 3), (14, 15, 16), "aco_bege"), B((2.6, 11.4, -1), (13.4, 14.6, 3), "aco_bege", {"up": "resma"}),
            B((3.2, 14.6, -0.5), (12.8, 15.8, 2.5), "resma"), B((2.6, 7.7, 0.5), (13.4, 10.9, 3), "aco_bege", {"up": "resma"}),
            B((7, 12.8, -1.4), (9, 13.4, -1), "cromado"), B((7, 9, 0.1), (9, 9.6, 0.5), "cromado"),
            B((2.5, 0.3, 2.6), (13.5, 3.5, 3), "aco_bege"), B((2.5, 3.9, 2.6), (13.5, 7.3, 3), "aco_bege")]


def papeis_espalhados():
    """As FOLHAS SOLTAS no chão (o pedido do dono: os papéis no chão; a papelada de hoje é o monte): a camada fina, passável."""
    return [B((0, 0, 0), (16, 0.25, 16), "folhas_soltas", sem=("north", "south", "east", "west"))]


def relogio_de_parede(hora=0, desgaste="", forma="reto"):
    """O RELÓGIO DE PAREDE parado (a mesma arte do mostrador do relógio da estação das Ruínas: os traços, nenhum número), na caixa preta
    redonda de cantos, encostado na parede de trás, no bloco de cima do piso; quatro horas paradas, sorteadas pela posição.
    Desde a F1 da rota nova (27/11/2026; o dono: "todos aparecem perfeitos"), o vidro do mostrador ('desgaste': "" o inteiro, "rachado",
    "quebrado", "sem_ponteiro") e a FORMA, todas no mesmo volume e encostadas na parede (z 16), sorteadas pela posição com o peso:
    "reto" (o de antes); "torto" e "torto_espelho" (o quadrado de 7,6 px girado +22,5 e -22,5 graus no plano da parede, em volta do meio
    do reto: cabe no envelope dele, de x 3 a 13 e de y 5 a 15, e a caixa real não cresce, a revisão da F1; o prego no meio da beira de
    cima); "sem_vidro" (a receita do relógio de ponto da 3I: a moldura de 1 px na frente e o mostrador 0,5 px fundo)."""
    face = "mostrador_%d" % hora + ("_" + desgaste if desgaste else "")
    if forma in ("torto", "torto_espelho"):
        a = 22.5 if forma == "torto" else -22.5
        giro = {"origin": [8, 10, 15.5], "axis": "z", "angle": a}
        px = 8 - 3.8 * math.sin(math.radians(a))
        py = 10 + 3.8 * math.cos(math.radians(a))
        return [B((4.2, 6.2, 15), (11.8, 13.8, 16), "plastico_preto", {"north": face}, uvs={"north": [0, 0, 16, 16]}, rot=giro),
                B((round(px - 0.5, 3), round(py - 0.1, 3), 15.4), (round(px + 0.5, 3), round(py + 0.5, 3), 16), "ferro_escuro")]
    if forma == "sem_vidro":
        return [B((3, 5, 15.5), (13, 15, 16), "plastico_preto", {"north": face}, uvs={"north": [0, 0, 16, 16]}),
                B((3, 14, 15), (13, 15, 15.5), "plastico_preto", sem=("south",)), B((3, 5, 15), (13, 6, 15.5), "plastico_preto", sem=("south",)),
                B((3, 6, 15), (4, 14, 15.5), "plastico_preto", sem=("south", "up", "down")),
                B((12, 6, 15), (13, 14, 15.5), "plastico_preto", sem=("south", "up", "down")),
                B((7.5, 15, 15.4), (8.5, 15.6, 16), "ferro_escuro")]
    return [B((3, 5, 15), (13, 15, 16), "plastico_preto", {"north": face}, uvs={"north": [0, 0, 16, 16]}),
            B((7.5, 15, 15.4), (8.5, 15.6, 16), "ferro_escuro")]


def extintor():
    """O EXTINTOR vermelho no suporte da parede (sem rótulo), no bloco de cima do piso, embaixo: o cilindro, a válvula, o gatilho e a
    mangueira."""
    return [B((7, 1, 15.2), (9, 11, 16), "ferro_escuro"), B((6, 0, 11.4), (10, 9, 15.2), "aco_vermelho"),
            B((7, 9, 12.4), (9, 10.4, 14.2), "cromado"), B((6.6, 10.4, 12.8), (9.6, 11, 13.8), "plastico_preto"),
            B((10, 1.5, 12.8), (10.8, 9.8, 13.6), "plastico_preto")]


def espelho_de_banheiro():
    """O ESPELHO DO BANHEIRO: o armarinho branco com a porta de espelho (sujo, sem reflexo desenhado) e a prateleirinha embaixo."""
    return [B((2, 1.5, 13.5), (14, 15, 16), "plastico_branco", {"north": "espelho"}), B((3, 1, 12.4), (13, 1.5, 16), "plastico_branco"),
            B((12.6, 7.5, 13.2), (13.2, 9, 13.5), "cromado")]


def botijao_de_gas():
    """O BOTIJÃO de gás de cozinha (o de 13 kg: o pé, o corpo redondo, o ombro, a alça e a válvula), liso, sem marca; três cores pela
    posição (CORES)."""
    return [B((5, 0, 5), (11, 1, 11), "ferro_escuro"), B((4.5, 1, 5.5), (11.5, 7.5, 10.5), "aco_azul"),
            B((5.5, 1, 4.5), (10.5, 7.5, 11.5), "aco_azul"), B((5.5, 7.5, 5.5), (10.5, 8.5, 10.5), "aco_azul"),
            B((5, 8.5, 7.4), (11, 9.2, 8.6), "ferro_escuro"), B((7.5, 8.5, 7.5), (8.5, 9.5, 8.5), "latao")]


def cadeira_em_longarina():
    """A CADEIRA EM LONGARINA (a de espera presa na barra): o assento e o encosto de plástico azul em cima da barra de ferro, que corre
    o bloco inteiro: as vizinhas emendam (a barra sem as pontas, nada no mesmo plano)."""
    return [B((0, 3, 6.5), (16, 4.5, 8.5), "ferro_escuro", sem=("east", "west")), B((7, 4.5, 6), (9, 6, 9), "ferro_escuro"),
            B((1.5, 6, 3), (14.5, 7.5, 13), "plastico_azul"), B((1.5, 7.5, 12), (14.5, 14, 13.5), "plastico_azul"),
            B((7, 0, 2), (9, 0.8, 13), "ferro_escuro"), B((7.4, 0.8, 7), (8.6, 3, 8), "ferro_escuro")]


def livros_caidos():
    """Os LIVROS CAÍDOS no chão: um aberto (a capa e as folhas), um fechado torto e outro aberto, sem nada escrito; passáveis."""
    giro = {"origin": [11, 0, 11.5], "axis": "y", "angle": 22.5}
    return [B((2, 0, 3), (9, 0.6, 8), "tecido_vermelho"), B((2.4, 0.6, 3.4), (8.6, 1.3, 7.6), "resma"),
            B((9, 0, 9), (13, 1.6, 14), "plastico_azul", rot=giro), B((4, 0, 10), (8, 0.5, 14.5), "tecido_marrom"),
            B((4.3, 0.5, 10.3), (7.7, 1.0, 14.2), "resma")]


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
    # ---------------------------------------------------------------- a 2ª leva (15/10/2026)
    # o shopping
    "manequim": ("Manequim", "Mannequin", manequim, True, "pickaxe"),
    "arara_de_roupas": ("Arara de roupas", "Clothes rack", arara_de_roupas, True, "pickaxe"),
    "banco_de_shopping": ("Banco de shopping", "Mall bench", banco_de_shopping, False, "pickaxe"),
    "escada_rolante": ("Escada rolante (parada)", "Escalator (stopped)", None, False, "pickaxe"),
    "mesa_de_lanchonete": ("Mesa de lanchonete", "Food court table", mesa_de_lanchonete, True, "pickaxe"),
    "cadeira_de_plastico": ("Cadeira de plástico", "Plastic chair", cadeira_de_plastico, True, "pickaxe"),
    "balcao_de_vidro": ("Balcão de vidro", "Glass display counter", balcao_de_vidro, False, "pickaxe"),
    # o restaurante e o bar
    "mesa_de_bar": ("Mesa de bar", "Bar table", mesa_de_bar, True, "pickaxe"),
    "cadeiras_empilhadas": ("Cadeiras empilhadas", "Stacked chairs", cadeiras_empilhadas, True, "pickaxe"),
    "mesa_de_sinuca": ("Mesa de sinuca", "Pool table", None, False, "axe"),
    "garrafas_quebradas": ("Garrafas quebradas", "Broken bottles", garrafas_quebradas, False, "pickaxe"),
    "fogao_industrial": ("Fogão industrial (apagado)", "Industrial stove (cold)", fogao_industrial, False, "pickaxe"),
    "mesa_de_restaurante": ("Mesa de restaurante", "Restaurant table", mesa_de_restaurante, True, "axe"),
    "cadeira_de_madeira": ("Cadeira de madeira", "Wooden chair", cadeira_de_madeira, True, "axe"),
    # a escola
    "carteira": ("Carteira escolar", "School desk", carteira, True, "pickaxe"),
    "mesa_do_professor": ("Mesa do professor", "Teacher's desk", mesa_do_professor, False, "axe"),
    "quadro_negro": ("Quadro-negro", "Chalkboard", quadro_negro, True, "axe"),
    "armario_de_aco": ("Armário de aço", "Steel locker", armario_de_aco, True, "pickaxe"),
    "estante_de_livros": ("Estante de livros", "Bookcase", estante_de_livros, True, "axe"),
    # a igreja
    "banco_de_igreja": ("Banco de igreja", "Church pew", banco_de_igreja, True, "axe"),
    "altar": ("Altar", "Altar", altar, False, "axe"),
    "ambao": ("Ambão", "Lectern", ambao, True, "axe"),
    "castical": ("Castiçal (apagado)", "Candlestick (unlit)", castical, True, "pickaxe"),
    "pia_batismal": ("Pia batismal (seca)", "Baptismal font (dry)", pia_batismal, False, "pickaxe"),
    # a casa
    "cama_de_casal": ("Cama de casal", "Double bed", None, False, "axe"),
    "cama_de_solteiro": ("Cama de solteiro", "Single bed", None, False, "axe"),
    "criado_mudo": ("Criado-mudo", "Nightstand", criado_mudo, True, "axe"),
    "guarda_roupa": ("Guarda-roupa", "Wardrobe", guarda_roupa, True, "axe"),
    "sofa": ("Sofá", "Sofa", sofa, True, "axe"),
    "poltrona": ("Poltrona", "Armchair", poltrona, True, "axe"),
    "tv_de_tubo": ("TV de tubo (apagada)", "CRT television (dead)", tv_de_tubo, True, "pickaxe"),
    "mesa_de_centro": ("Mesa de centro", "Coffee table", mesa_de_centro, True, "axe"),
    "tapete_sujo": ("Tapete sujo", "Dirty rug", tapete_sujo, False, "axe"),
    "fogao": ("Fogão (apagado)", "Stove (cold)", fogao, True, "pickaxe"),
    "geladeira": ("Geladeira", "Refrigerator", geladeira, True, "pickaxe"),
    "pia_de_cozinha": ("Pia de cozinha (seca)", "Kitchen sink (dry)", pia_de_cozinha, False, "axe"),
    "mesa_de_jantar": ("Mesa de jantar", "Dining table", mesa_de_jantar, True, "axe"),
    "privada": ("Privada (seca)", "Toilet (dry)", privada, False, "pickaxe"),
    "pia_de_banheiro": ("Pia de banheiro (seca)", "Bathroom sink (dry)", pia_de_banheiro, False, "pickaxe"),
    "box_de_banheiro": ("Box de banheiro (seco)", "Shower stall (dry)", box_de_banheiro, False, "pickaxe"),
    # o lixo das ruas
    "saco_de_lixo": ("Saco de lixo", "Trash bag", saco_de_lixo, False, "axe"),
    "sacos_de_lixo": ("Sacos de lixo", "Trash bags", sacos_de_lixo, False, "axe"),
    "entulho_solto": ("Entulho solto", "Loose rubble", entulho_solto, False, "pickaxe"),
    "lixo_espalhado": ("Lixo espalhado", "Scattered litter", lixo_espalhado, False, "axe"),
    "pneu_solto": ("Pneu solto", "Loose tire", pneu_solto, False, "pickaxe"),
    "caixa_de_papelao": ("Caixa de papelão", "Cardboard box", caixa_de_papelao, True, "axe"),
    # ---------------------------------------------------------------- a 3ª leva (16/10/2026)
    # os guardados novos
    "gaveteiro": ("Gaveteiro", "Chest of drawers", gaveteiro, True, "axe"),
    "armario_de_cozinha": ("Armário de cozinha", "Kitchen cupboard", armario_de_cozinha, True, "axe"),
    "armario_de_armas": ("Armário de armas", "Gun locker", armario_de_armas, True, "pickaxe"),
    "armario_de_bombeiro": ("Armário de bombeiro", "Firefighter locker", armario_de_bombeiro, True, "pickaxe"),
    "bancada_de_ferramentas": ("Bancada de ferramentas", "Workbench", bancada_de_ferramentas, False, "axe"),
    "tambor": ("Tambor (vazio)", "Steel drum (empty)", tambor_, True, "pickaxe"),
    # a delegacia e o presídio
    "grade_de_cela": ("Grade de cela", "Cell bars", grade_de_cela, False, "pickaxe"),
    "porta_de_cela": ("Porta de cela (aberta)", "Cell door (open)", porta_de_cela, False, "pickaxe"),
    "beliche": ("Beliche", "Bunk bed", beliche, False, "pickaxe"),
    "privada_de_aco": ("Privada de aço (seca)", "Steel toilet (dry)", privada_de_aco, False, "pickaxe"),
    # os bombeiros
    "mangueira_enrolada": ("Mangueira enrolada (seca)", "Coiled fire hose (dry)", mangueira_enrolada, False, "pickaxe"),
    "capacetes_no_gancho": ("Capacetes no gancho", "Helmets on hooks", capacetes_no_gancho, True, "pickaxe"),
    # o galpão e o refeitório
    "prateleira_porta_pallet": ("Prateleira porta-pallet", "Pallet rack", prateleira_porta_pallet, False, "pickaxe"),
    "mesa_de_refeitorio": ("Mesa de refeitório", "Canteen table", mesa_de_refeitorio, False, "pickaxe"),
    # o lixo na calçada de meia-laje
    "lixo_na_laje": ("Lixo espalhado (na laje)", "Scattered litter (on slab)", lixo_na_laje, False, "axe"),
    "papelada_na_laje": ("Papelada (na laje)", "Scattered paperwork (on slab)", papelada_na_laje, False, "axe"),
    # ---------------------------------------------------------------- a 4ª leva (16/10/2026)
    # a sala de controle da indústria
    "painel_de_controle": ("Painel de controle (apagado)", "Control console (dead)", painel_de_controle, False, "pickaxe"),
    "quadro_eletrico": ("Quadro elétrico (desligado)", "Electrical panel (dead)", quadro_eletrico, True, "pickaxe"),
    # a oficina do posto
    "pilha_de_pneus": ("Pilha de pneus", "Tire stack", pilha_de_pneus, True, "pickaxe"),
    "macaco_hidraulico": ("Macaco hidráulico", "Floor jack", macaco_hidraulico, True, "pickaxe"),
    "carrinho_de_ferramentas": ("Carrinho de ferramentas", "Tool cart", carrinho_de_ferramentas, True, "pickaxe"),
    # a lavanderia e o cabeleireiro
    "maquina_de_lavar": ("Máquina de lavar (seca)", "Washing machine (dry)", maquina_de_lavar, True, "pickaxe"),
    "cesto_de_roupa": ("Cesto de roupa", "Laundry basket", cesto_de_roupa, True, "axe"),
    "cadeira_de_cabeleireiro": ("Cadeira de cabeleireiro", "Barber chair", cadeira_de_cabeleireiro, True, "pickaxe"),
    "bancada_com_espelho": ("Bancada com espelho", "Mirror counter", bancada_com_espelho, False, "axe"),
    "secador_de_cabelo": ("Secador de capacete", "Hood hair dryer", secador_de_cabelo, True, "pickaxe"),
    # as paredes e as janelas
    "quadro_na_parede": ("Quadro na parede", "Wall painting", quadro_na_parede, False, "axe"),
    "vaso_decorativo": ("Vaso de cerâmica", "Ceramic vase", vaso_decorativo, True, "pickaxe"),
    "cortina_rasgada": ("Cortina rasgada", "Torn curtain", cortina_rasgada, False, "axe"),
    # o lixo de volume na meia-laje
    "saco_na_laje": ("Saco de lixo (na laje)", "Trash bag (on slab)", saco_na_laje, False, "axe"),
    "sacos_na_laje": ("Sacos de lixo (na laje)", "Trash bags (on slab)", sacos_na_laje, False, "axe"),
    "caixa_na_laje": ("Caixa de papelão (na laje)", "Cardboard box (on slab)", caixa_na_laje, False, "axe"),
    "entulho_na_laje": ("Entulho solto (na laje)", "Loose rubble (on slab)", entulho_na_laje, False, "pickaxe"),
    "pneu_na_laje": ("Pneu solto (na laje)", "Loose tire (on slab)", pneu_na_laje, False, "pickaxe"),
    # ---------------------------------------------------------------- o comércio (16/10/2026)
    "organizador_de_fila": ("Organizador de fila", "Queue stanchion", organizador_de_fila, True, "pickaxe"),
    "motor_no_cavalete": ("Motor no cavalete", "Engine on a stand", motor_no_cavalete, True, "pickaxe"),
    "compressor_de_ar": ("Compressor de ar", "Air compressor", compressor_de_ar, True, "pickaxe"),
    # a atualização de variação (a frente 1L, 17/10/2026): o lixo novo das ruas (no fim da Mobilia, na ordem do plano §9.2)
    "sacola_rasgada": ("Sacola rasgada", "Torn plastic bag", sacola_rasgada, False, "axe"),
    "jornal_no_chao": ("Jornal no chão", "Newspaper on the ground", jornal_no_chao, False, "axe"),
    "garrafa_pet": ("Garrafa PET", "Plastic bottle", garrafa_pet, False, "pickaxe"),
    "garrafas_de_vidro": ("Garrafas de vidro", "Glass bottles", garrafas_de_vidro, False, "pickaxe"),
    "latas_amassadas": ("Latas amassadas", "Crushed cans", latas_amassadas, False, "pickaxe"),
    "cacos_de_vidro": ("Cacos de vidro", "Broken window glass", cacos_de_vidro, False, "pickaxe"),
    # a parte 2 da decoração (a frente 2D, 17/10/2026; no fim da Mobilia, na ordem do plano §9.2, com o corte 2)
    "cadeira_de_diretor": ("Cadeira de diretor", "Executive chair", cadeira_de_diretor, True, "pickaxe"),
    "cadeira_fixa": ("Cadeira fixa", "Guest chair", cadeira_fixa, True, "pickaxe"),
    "arquivo_revirado": ("Arquivo revirado", "Ransacked filing cabinet", arquivo_revirado, True, "pickaxe"),
    "papeis_espalhados": ("Papéis espalhados", "Loose papers", papeis_espalhados, False, "axe"),
    "relogio_de_parede": ("Relógio de parede (parado)", "Wall clock (stopped)", relogio_de_parede, False, "pickaxe"),
    "extintor": ("Extintor (vazio)", "Fire extinguisher (empty)", extintor, False, "pickaxe"),
    "espelho_de_banheiro": ("Espelho de banheiro", "Bathroom mirror cabinet", espelho_de_banheiro, False, "pickaxe"),
    "botijao_de_gas": ("Botijão de gás (vazio)", "Gas cylinder (empty)", botijao_de_gas, True, "pickaxe"),
    "cadeira_em_longarina": ("Cadeira em longarina", "Beam seating", cadeira_em_longarina, False, "pickaxe"),
    "livros_caidos": ("Livros caídos", "Fallen books", livros_caidos, False, "axe"),
}
# os miúdos com dois arranjos (o segundo espelhado; o blockstate tem a lista e o jogo sorteia pela posição: nada com cara de padrão)
ARRANJOS = ("sacola_rasgada", "jornal_no_chao", "garrafa_pet", "garrafas_de_vidro", "latas_amassadas", "cacos_de_vidro",
            # a parte 2 (17/10/2026): as camadas novas também
            "papeis_espalhados", "livros_caidos")
# as três cores do saco de lixo (o preto de sempre, o verde-escuro e o azul-acinzentado; o plano §5.3 A): o mesmo desenho com a textura
# trocada, na lista do blockstate (o jogo sorteia pela posição)
CORES_DO_SACO = ("saco_de_lixo", "sacos_de_lixo", "saco_na_laje", "sacos_na_laje")
# os tombados desenhados à mão (o tombar de antes punha a pilha de pneus de pé em fila)
TOMBADOS = {"pilha_de_pneus": pilha_de_pneus_tombada}
# a parte 2 (17/10/2026): as VARIANTES desenhadas (a propriedade "variante" do BlocoMovelComVariante, de 0 a 5; a 0 é o desenho de antes, e
# a variante que o móvel não tem repete a 0): o desenho de cada uma, ou o material trocado (a cor da cadeira giratória). O número de cada
# lista é o Mobilia.variantes do Java (o BlocosDaDecoracaoTest confere os modelos).
VARIANTES = {"mesa_de_escritorio": [mesa_notebook, mesa_papeis, mesa_impressora, mesa_telefone, mesa_vazia],
             "cadeira_giratoria": [("tecido_cinza", "tecido_azul"), ("tecido_cinza", "tecido_vermelho")],
             "balcao": [balcao_estufa, balcao_baleiro, balcao_recepcao],
             "mesa_de_bar": [mesa_de_bar_garrafas]}
# a decoração parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): os móveis e as variantes de cada família, no módulo dela (a 1D, a 1F);
# cada frente mexe só no seu
import decoracao3_dentro  # noqa: E402
import decoracao3_fora  # noqa: E402
# a onda 2 (a frente 2S, 30/10/2026): a saúde e os interiores da base (o lab/decoracao3_saude.py), no fim
import decoracao3_saude  # noqa: E402
# a onda 2 (a frente 2A, 31/10/2026): a emergência e o aeroporto por dentro (o lab/decoracao3_2a.py), no fim
import decoracao3_2a  # noqa: E402
# a onda 3 (a frente 3I, 05/11/2026): a decoração de fora (a indústria por dentro, o lixo de verdade, o guarda-sol; o lab/decoracao3_3i.py), no fim
import decoracao3_3i  # noqa: E402
# a onda 3 (a frente 3D, 05/11/2026): a decoração de dentro (o comércio, a casa, a obra, a praça e a escola; o lab/decoracao3_3d.py), no fim
import decoracao3_3d  # noqa: E402
# a onda 4 (a frente 4A, 06 e 10/11/2026): o aeroporto por dentro, a base, a indústria por dentro e a lixeira seletiva (o lab/decoracao3_4a.py), no fim
import decoracao3_4a  # noqa: E402
# a onda 4 (a frente 4S, 12/11/2026): a saúde e a emergência por dentro (o lab/decoracao3_4s.py), no fim
import decoracao3_4s  # noqa: E402
# a onda 4 (a frente 4D, 13/11/2026): o comércio, o escritório, a casa, a praça, a igreja e a estação por dentro (o lab/decoracao3_4d.py), no fim
import decoracao3_4d  # noqa: E402
FAMILIAS_DA_PARTE_3 = (decoracao3_dentro, decoracao3_fora, decoracao3_saude, decoracao3_2a, decoracao3_3i, decoracao3_3d, decoracao3_4a,
                       decoracao3_4s, decoracao3_4d)
for _familia in FAMILIAS_DA_PARTE_3:
    MOVEIS.update(_familia.moveis(sys.modules[__name__]))
    VARIANTES.update(_familia.variantes(sys.modules[__name__]))
# a parte 3 (a 1D): os desenhos dos estados novos de cada família (o da 1F por cima: o armário de armas aberto é dela)
ABERTOS = {}
QUEBRADOS = {}
for _familia in FAMILIAS_DA_PARTE_3:
    for _tabela, _nome in ((ABERTOS, "abertos"), (QUEBRADOS, "quebrados")):
        _desenhos = getattr(_familia, _nome, None)
        if _desenhos:
            _tabela.update(_desenhos(sys.modules[__name__]))
# a base 6 (a frente 2A, 31/10/2026: a variante maior): o BlocoMovelComVariante.MAXIMO subiu de 5 para 15 (a chave "variante" de 0 a 15)
MAXIMO_DA_VARIANTE = 15
# as cores pela posição (a lista do blockstate; o jogo sorteia): o botijão azul, verde ou cinza (sem marca)
CORES = {"botijao_de_gas": ("aco_azul", ("aco_verde", "aco_cinza"))}
# o relógio de parede nas quatro horas paradas do relógio da estação (a mesma arte: as texturas são as das Ruínas, sem cópia)
HORAS_DO_RELOGIO = 4
EXTERNAS = {"mostrador_%d" % h: "devilsden_ruinas:block/relogio_%d" % h for h in range(HORAS_DO_RELOGIO)}
# a F1 da rota nova (27/11/2026): os desgastes do vidro (as texturas das Ruínas, lab/gera_texturas.py, o _relogio)
DESGASTES_DO_RELOGIO = ("rachado", "quebrado", "sem_ponteiro")
EXTERNAS.update({"mostrador_%d_%s" % (h, d): "devilsden_ruinas:block/relogio_%d_%s" % (h, d) for h in range(HORAS_DO_RELOGIO)
                 for d in DESGASTES_DO_RELOGIO})
# A MISTURA PELO CLIENTE (a F1 da rota nova; o dono: "alguns itens continuam inteiros"): a lista do blockstate com o PESO de cada modelo (o
# "weight" do jogo, no molde do var(m, y, peso) do lab/gera_mobiliario.py); o cliente sorteia pela posição (o MisturaDoClienteTest replica a
# conta: o Mth.getSeed e o WeightedBakedModel). Os pesos são PROPOSTA do plano (o medido no jogo vale). Por estado da lista: a forma, o
# desgaste e o peso em cada hora. O relógio de parede: INTEIRO, o inteiro 50%, o rachado 30%, o torto 10%, o quebrado 10%; GASTO, o inteiro
# 15%, o rachado 35%, o quebrado 30%, o sem vidro 20%. O torto pende para os dois lados (a revisão da F1: um só lado tinha cara de padrão),
# 5% cada; o de +22,5 leva o vidro inteiro nas horas 0 e 2 e o rachado nas 1 e 3, o espelho ao contrário; o sem vidro, sem os ponteiros nas
# horas 0 e 2.
MISTURA_DO_RELOGIO = {
    "inteiro": [("reto", "", 10), ("reto", "rachado", 6), ("torto", None, 1), ("torto_espelho", None, 1), ("reto", "quebrado", 2)],
    "gasto": [("reto", "", 3), ("reto", "rachado", 7), ("reto", "quebrado", 6), ("sem_vidro", None, 4)],
}
# o ABERTO usa a lista do inteiro; o TOMBADO e o QUEBRADO, a do gasto (como antes: o relógio de parede não tomba)
LISTA_DO_ESTADO = {"inteiro": "inteiro", "aberto": "inteiro", "gasto": "gasto", "tombado": "gasto", "quebrado": "gasto"}
# o RELÓGIO DE PONTO (a ⚑ P4 do dono: as rachaduras também nos outros relógios): a mesma troca da face nas variantes de VIDRO (0 a 3 e as que
# repetem a 0) e no relógio CAÍDO no chão (10 e 11, o mostrador para cima); o sem vidro (4 e 5), o arrancado e os cartões ficam. Os pesos
# (PROPOSTA do agente): o de vidro como o de parede sem as formas (INTEIRO 50/30/20, GASTO 20/40/40); o caído, mais quebrado (15/40/45).
# Desde a revisão da F1, a face sorteia também a HORA (as 4 do mostrador; antes, todo ponto de vidro tinha a da hora 0 e a mesma trinca).
FACES_DO_PONTO = {"vidro": {"inteiro": [("", 5), ("rachado", 3), ("quebrado", 2)], "gasto": [("", 2), ("rachado", 4), ("quebrado", 4)]},
                  "caido": {"inteiro": [("", 3), ("rachado", 8), ("quebrado", 9)], "gasto": [("", 3), ("rachado", 8), ("quebrado", 9)]}}
VIDRO_DO_PONTO = {0: "vidro", 1: "vidro", 2: "vidro", 3: "vidro", 10: "caido", 11: "caido"}
# o nome do vidro no modelo (a face "mostrador_N_quebrado" é a textura relogio_N_quebrado das Ruínas; o modelo da decoração não pode terminar
# em "_quebrado", que é o do estado QUEBRADO da parte 3)
NOME_DO_VIDRO = {"quebrado": "estilhacado"}
# --sem-mistura (a PROPOSTA do plano): as listas de antes (só as quatro horas do relógio de parede, sem peso), para isolar um defeito
SEM_MISTURA = "--sem-mistura" in sys.argv
# A F3 DA ROTA NOVA (28/11/2026; o dono: "o mesmo princípio às caixas de papelão e a qualquer tipo de caixa"; a P3: só os desgastes do mesmo
# volume): as caixas na MISTURA PELO CLIENTE e as texturas de cada uma que trocam pelas de desgaste (a troca é POR MODELO: o
# plastico_vermelho só nos engradados). "solto" é a caixa ela mesma (o papelão com o rasgado; dois desenhos de cada desgaste), "dentro" a
# caixa desenhada dentro de outro móvel (só a textura, um desenho). O motor, a tabela das famílias e os pesos: o lab/mistura_das_caixas.py.
# Ficam de fora as caixas de metal (a P3: o quadro elétrico, a caixa de comando, o armário de armas com o cunhete de metal).
CAIXAS_NA_MISTURA = {
    # o papelão solto (a caixa de papelão: os desenhos 0 a 3 e 5; o 4, embrulhado no filme, não mostra o papelão)
    "caixa_de_papelao": (("papelao",), "solto"),
    "caixa_na_laje": (("papelao",), "solto"),
    # a pilha de arquivo: a parda no papelão; a azul, a amarela e a mista no plástico (a polionda: o lado e a frente)
    "caixas_de_arquivo": (("d4d_papelao_mofado", "d4d_arquivo_pardo_frente", "d4d_polionda_azul", "d4d_polionda_amarela",
                           "d4d_arquivo_azul_frente", "d4d_arquivo_amarelo_frente"), "solto"),
    # o papelão dentro de outro móvel: a caixa esquecida da porta-pallet, as da esteira, a pizza, os pacotes e as caixinhas dos produtos
    # (o pacote de arroz dos produtos no chão, o d3d_pacote, é plástico: a família 'pacote' do motor, o desbotado do plástico e o úmido)
    "prateleira_porta_pallet": (("papelao",), "dentro"),
    "esteira_de_roletes": (("papelao",), "dentro"),
    "embalagem_de_comida": (("d3i_pizza", "d3i_pizza_dentro"), "dentro"),
    "gondola": (("pacotes", "d3d_caixinha"), "dentro"),
    "prateleira_de_parede": (("produtos", "d3d_ultimos"), "dentro"),
    "prateleiras_caidas": (("d3d_caixinha",), "dentro"),
    "produtos_no_chao": (("d3d_caixinha", "d3d_pacote"), "dentro"),
    "carrinho_de_compras": (("pacotes", "d3d_caixinha"), "dentro"),
    # a madeira: o caixote da banca, o baú de pé de cama (o oliva e a madeira crua da variante 1), o baú de brinquedos (as 4 cores e o dentro)
    "banca_de_caixotes": (("caixote",), "solto"),
    "bau_de_pe_de_cama": (("d3s_oliva", "d34_madeira_crua"), "solto"),
    "bau_de_brinquedos": (("d33_bau_azul", "d33_bau_rosa", "d33_bau_amarelo", "d33_bau_verde", "d33_bau_dentro"), "solto"),
    # o plástico: os engradados
    "engradados": (("plastico_vermelho", "plastico_amarelo"), "solto"),
}
ASSETS_DAS_RUINAS = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas")
# os de dois blocos: as partes e os materiais que o gasto perde (a cama hospitalar gasta fica sem o colchão e sem o travesseiro, que é o
# plastico_branco em cima dele; as outras só trocam as texturas)
DUPLOS = {"cama_hospitalar": {"cabeceira": cama_cabeceira, "pes": cama_pes, "tira": {"colchao"}},
          "escada_rolante": {"cabeceira": lambda: escada_rolante("cabeceira"), "pes": lambda: escada_rolante("pes"), "tira": None},
          "mesa_de_sinuca": {"cabeceira": lambda: mesa_de_sinuca("cabeceira"), "pes": lambda: mesa_de_sinuca("pes"), "tira": None},
          "cama_de_casal": {"cabeceira": lambda: cama_de_casal("cabeceira"), "pes": lambda: cama_de_casal("pes"), "tira": None},
          "cama_de_solteiro": {"cabeceira": lambda: cama_de_solteiro("cabeceira"), "pes": lambda: cama_de_solteiro("pes"), "tira": None}}
# a onda 2 (a frente 2S, 30/10/2026): os de dois blocos e os tombados desenhados das famílias (a mesa cirúrgica; o foco caído no chão)
for _familia in FAMILIAS_DA_PARTE_3:
    DUPLOS.update(getattr(_familia, "duplos", lambda g: {})(sys.modules[__name__]))
    TOMBADOS.update(getattr(_familia, "tombados", lambda g: {})(sys.modules[__name__]))
PARTES = ("cabeceira", "pes")


def textura(m, gasto):
    if m in EXTERNAS:
        # a arte das Ruínas (o mostrador do relógio da estação): a mesma no inteiro e no gasto
        return EXTERNAS[m]
    return NS + "block/" + m + ("_gasto" if gasto else "")


def trocar_material(pasta, nome, base, de, para):
    """Os modelos de uma cor (ou de um material) trocada: o inteiro, o gasto e o tombado (se há) do desenho 'base', com o 'de' no lugar do
    'para'; devolve os nomes de cada estado."""
    escrever(pasta, nome, {"parent": NS + "block/" + base, "textures": {de: textura(para, False)}})
    escrever(pasta, nome + "_gasto", {"parent": NS + "block/" + base + "_gasto", "textures": {de: textura(para, True)}})
    if os.path.exists(os.path.join(pasta, base + "_tombado.json")):
        escrever(pasta, nome + "_tombado", {"parent": NS + "block/" + base + "_tombado", "textures": {de: textura(para, True)}})
        return {"inteiro": nome, "gasto": nome + "_gasto", "tombado": nome + "_tombado"}
    return {"inteiro": nome, "gasto": nome + "_gasto", "tombado": nome + "_gasto"}


def modelo_gasto(pasta, nome, caixas):
    """Um modelo só, com as texturas gastas (o aberto e o quebrado da parte 3); devolve o nome."""
    mats = materiais(caixas)
    escrever(pasta, nome, {"parent": "minecraft:block/block",
                           "textures": {"particle": textura(mats[0], True), **{m: textura(m, True) for m in mats}},
                           "elements": [elemento(c) for c in caixas]})
    return nome


def com_os_novos(pasta, nome, est, parte=None):
    """O dicionário dos estados com o aberto e o quebrado (a parte 3): o desenhado (o modelo novo, escrito uma vez por móvel e parte) ou o
    inteiro e o gasto de 'est'."""
    e = dict(est)
    if nome in ABERTOS and parte is None:
        e["aberto"] = nome + "_aberto"
    if nome in QUEBRADOS:
        e["quebrado"] = (nome + "_" + parte if parte else nome) + "_quebrado"
    e.setdefault("aberto", e["inteiro"])
    e.setdefault("quebrado", e["gasto"])
    return e


def novos_do_movel(pasta, nome, parte=None):
    """Escreve os modelos do aberto e do quebrado do móvel (ou da parte do de dois blocos), se ele os tem."""
    if nome in ABERTOS and parte is None:
        modelo_gasto(pasta, nome + "_aberto", ABERTOS[nome]())
    if nome in QUEBRADOS:
        desenho = QUEBRADOS[nome][parte] if parte else QUEBRADOS[nome]
        modelo_gasto(pasta, (nome + "_" + parte if parte else nome) + "_quebrado", desenho())


def modelos_do_desenho(pasta, nome, caixas, tomba, tira=None):
    """Escreve o inteiro, o gasto e o tombado de um desenho; devolve o nome de cada estado. 'tira': os materiais que o gasto perde."""
    mats = materiais(caixas)
    escrever(pasta, nome, {"parent": "minecraft:block/block",
                           "textures": {"particle": textura(mats[0], False), **{m: textura(m, False) for m in mats}},
                           "elements": [elemento(c) for c in caixas]})
    if tira:
        gastas = [c for c in caixas if c["mat"] not in tira and not (c["mat"] == "plastico_branco" and c["de"][1] >= 10)]
        mg = materiais(gastas)
        escrever(pasta, nome + "_gasto", {"parent": "minecraft:block/block",
                                          "textures": {"particle": textura(mg[0], True), **{m: textura(m, True) for m in mg}},
                                          "elements": [elemento(c) for c in gastas]})
    else:
        escrever(pasta, nome + "_gasto", {"parent": NS + "block/" + nome,
                                          "textures": {"particle": textura(mats[0], True), **{m: textura(m, True) for m in mats}}})
    if tomba:
        deitado = TOMBADOS[nome]() if nome in TOMBADOS else tombar(caixas)
        # a 2A (31/10/2026): o tombado desenhado pode usar materiais que o de pé não usa (o caído no chão dos pendurados)
        md = materiais(caixas + deitado)
        escrever(pasta, nome + "_tombado", {"parent": "minecraft:block/block",
                                            "textures": {"particle": textura(mats[0], True), **{m: textura(m, True) for m in md}},
                                            "elements": [elemento(c) for c in deitado]})
        return {"inteiro": nome, "gasto": nome + "_gasto", "tombado": nome + "_tombado"}
    return {"inteiro": nome, "gasto": nome + "_gasto", "tombado": nome + "_gasto"}


def com_peso(modelo, y, peso):
    """Uma entrada da lista do blockstate com o peso (o "weight" do jogo; 1 é o padrão e não se escreve)."""
    v = {"model": modelo}
    if y:
        v["y"] = y
    if peso != 1:
        v["weight"] = peso
    return v


def desgaste_da_forma(forma, h):
    """O vidro das formas da lista (a revisão da F1): o torto, o inteiro nas horas pares e o rachado nas ímpares; o espelho, ao contrário; o
    sem vidro, sem os ponteiros nas horas pares."""
    if forma == "torto":
        return "" if h % 2 == 0 else "rachado"
    if forma == "torto_espelho":
        return "rachado" if h % 2 == 0 else ""
    return "sem_ponteiro" if h % 2 == 0 else ""


def lista_do_relogio_de_parede(pasta, nome, tomba):
    """As listas do relógio de parede (a F1 da rota nova): por estado e facing, as quatro horas, cada uma com as formas e os desgastes da
    MISTURA_DO_RELOGIO e o peso; escreve os modelos novos (o inteiro e o gasto de cada desenho)."""
    feitos = {}
    for h in range(HORAS_DO_RELOGIO):
        base = nome if h == 0 else f"{nome}_{h}"
        for lista in MISTURA_DO_RELOGIO.values():
            for forma, desgaste, _ in lista:
                if desgaste is None:
                    desgaste = desgaste_da_forma(forma, h)
                chave = (h, forma, desgaste)
                if chave in feitos:
                    continue
                if forma == "reto" and not desgaste:
                    feitos[chave] = {"inteiro": base, "gasto": base + "_gasto"}
                    continue
                # o vidro quebrado se chama "estilhacado" no nome do modelo: o "_quebrado" no fim do nome é o do estado QUEBRADO da parte 3
                # (o BlocosDaDecoracaoTest confere que só o móvel que quebra o tem)
                sufixo = "_".join(x for x in (forma if forma != "reto" else "", NOME_DO_VIDRO.get(desgaste, desgaste)) if x)
                feitos[chave] = modelos_do_desenho(pasta, f"{base}_{sufixo}", relogio_de_parede(h, desgaste, forma), tomba)
    variantes = {}
    for estado in ESTADOS:
        for facing, y in FACINGS.items():
            lista = []
            for h in range(HORAS_DO_RELOGIO):
                for forma, desgaste, peso in MISTURA_DO_RELOGIO[LISTA_DO_ESTADO[estado]]:
                    if desgaste is None:
                        desgaste = desgaste_da_forma(forma, h)
                    e = feitos[(h, forma, desgaste)]
                    lista.append(com_peso(NS + "block/" + e["inteiro" if LISTA_DO_ESTADO[estado] == "inteiro" else "gasto"], y, peso))
            variantes[f"estado={estado},facing={facing}"] = lista
    return variantes


def _troca_a_face(caixas, desgaste, hora):
    """O mesmo desenho com o mostrador trocado pela hora e pelo desgaste (a face "mostrador_N" vira "mostrador_H" ou "mostrador_H_desgaste")."""
    face = "mostrador_%d" % hora + ("_" + desgaste if desgaste else "")
    novas = []
    for c in caixas:
        n = dict(c)
        n["faces"] = {f: (face if m in EXTERNAS and m.count("_") == 1 else m) for f, m in c["faces"].items()}
        novas.append(n)
    return novas


def _hora_da_face(caixas):
    """A hora do mostrador do desenho (a face "mostrador_N")."""
    for c in caixas:
        for m in c["faces"].values():
            if m in EXTERNAS and m.count("_") == 1:
                return int(m.split("_")[1])
    raise ValueError("o desenho sem mostrador")


def faces_do_ponto(pasta, nome, tomba):
    """As listas do relógio de ponto (a ⚑ P4): para cada variante de vidro e do caído, o inteiro, o gasto e o peso de cada face; escreve os
    modelos do rachado e do quebrado (o mesmo desenho, a face trocada)."""
    desenhos = [MOVEIS[nome][2]] + list(VARIANTES[nome])
    saida = {}
    for v, tipo in VIDRO_DO_PONTO.items():
        base = nome if v == 0 else f"{nome}_v{v}"
        caixas = desenhos[v]()
        h0 = _hora_da_face(caixas)
        ests = {}
        for h in range(HORAS_DO_RELOGIO):
            for d in ("", "rachado", "quebrado"):
                if h == h0 and not d:
                    ests[(h, d)] = {"inteiro": base, "gasto": base + "_gasto"}
                    continue
                n = base + ("" if h == h0 else f"_h{h}") + ("_" + NOME_DO_VIDRO.get(d, d) if d else "")
                ests[(h, d)] = modelos_do_desenho(pasta, n, _troca_a_face(caixas, d, h), tomba)
        saida[v] = {lista: [(ests[(h, d)], peso) for h in range(HORAS_DO_RELOGIO) for d, peso in pesos]
                    for lista, pesos in FACES_DO_PONTO[tipo].items()}
    return saida


def gerar():
    pasta_m = os.path.join(ASSETS, "models", "block")
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_i = os.path.join(ASSETS, "models", "item")
    pasta_loot = os.path.join(DADOS, MOD, "loot_tables", "blocks")
    for nome, (_, _, fazer, tomba, _) in MOVEIS.items():
        variantes = {}
        if nome in DUPLOS:
            # a base 6 (a 2A): o de dois blocos com as VARIANTES (o raio-x): cada variante tem as duas partes; a chave "variante" de 0 a 15
            dv = VARIANTES.get(nome)
            for parte in PARTES:
                est = modelos_do_desenho(pasta_m, nome + "_" + parte, DUPLOS[nome][parte](), False, tira=DUPLOS[nome]["tira"])
                novos_do_movel(pasta_m, nome, parte)
                est = com_os_novos(pasta_m, nome, est, parte)
                ests = [est]
                for v, desenho in enumerate(dv or [], start=1):
                    e = modelos_do_desenho(pasta_m, f"{nome}_{parte}_v{v}", desenho[parte](), False, tira=DUPLOS[nome]["tira"])
                    ests.append(com_os_novos(pasta_m, nome, e, parte))
                for estado in ESTADOS:
                    for facing, y in FACINGS.items():
                        if dv:
                            for v in range(MAXIMO_DA_VARIANTE + 1):
                                modelo = {"model": NS + "block/" + ests[v if v < len(ests) else 0][estado]}
                                if y:
                                    modelo["y"] = y
                                variantes[f"estado={estado},facing={facing},parte={parte},variante={v}"] = modelo
                            continue
                        v = {"model": NS + "block/" + est[estado]}
                        if y:
                            v["y"] = y
                        variantes[f"estado={estado},facing={facing},parte={parte}"] = v
            item = nome + "_cabeceira"
        elif nome in VARIANTES:
            # a parte 2: a variante desenhada (a chave "variante" de 0 a 5; a que o móvel não tem repete a 0)
            est = [modelos_do_desenho(pasta_m, nome, fazer(), tomba)]
            for v, desenho in enumerate(VARIANTES[nome], start=1):
                if isinstance(desenho, tuple):
                    est.append(trocar_material(pasta_m, f"{nome}_v{v}", nome, desenho[0], desenho[1]))
                else:
                    est.append(modelos_do_desenho(pasta_m, f"{nome}_v{v}", desenho(), tomba))
            # a parte 3: o aberto e o quebrado desenhados valem em toda variante (a mesa de bar manca perde as garrafas)
            novos_do_movel(pasta_m, nome)
            est = [com_os_novos(pasta_m, nome, e) for e in est]
            faces = faces_do_ponto(pasta_m, nome, tomba) if nome == "relogio_de_ponto" and not SEM_MISTURA else {}
            for estado in ESTADOS:
                for facing, y in FACINGS.items():
                    for v in range(MAXIMO_DA_VARIANTE + 1):
                        dv = v if v < len(est) else 0
                        modelo = {"model": NS + "block/" + est[dv][estado]}
                        if y:
                            modelo["y"] = y
                        if dv in faces:
                            lista = LISTA_DO_ESTADO[estado]
                            modelo = [com_peso(NS + "block/" + e["inteiro" if lista == "inteiro" else "gasto"], y, peso) for e, peso in faces[dv][lista]]
                        variantes[f"estado={estado},facing={facing},variante={v}"] = modelo
            item = nome
        else:
            est = modelos_do_desenho(pasta_m, nome, fazer(), tomba)
            novos_do_movel(pasta_m, nome)
            est = com_os_novos(pasta_m, nome, est)
            outros = [modelos_do_desenho(pasta_m, nome + "_b", espelhar(fazer()), tomba)] if nome in ARRANJOS else []
            if nome in CORES:
                for cor in CORES[nome][1]:
                    outros.append(trocar_material(pasta_m, f"{nome}_{cor}", nome, CORES[nome][0], cor))
            if nome == "relogio_de_parede":
                for h in range(1, HORAS_DO_RELOGIO):
                    outros.append(modelos_do_desenho(pasta_m, f"{nome}_{h}", relogio_de_parede(h), tomba))
                if not SEM_MISTURA:
                    variantes.update(lista_do_relogio_de_parede(pasta_m, nome, tomba))
            if nome in CORES_DO_SACO:
                for cor in ("verde", "azul"):
                    for estado_base, sufixo in ((est["inteiro"], ""), (est["gasto"], "_gasto")):
                        escrever(pasta_m, f"{nome}_{cor}{sufixo}", {"parent": NS + "block/" + nome, "textures": {
                            "particle": textura("saco_" + cor, bool(sufixo)), "saco": textura("saco_" + cor, bool(sufixo))}})
                    outros.append({"inteiro": f"{nome}_{cor}", "gasto": f"{nome}_{cor}_gasto", "tombado": f"{nome}_{cor}_gasto"})
            # a parte 3: o aberto e o quebrado de cada desenho da lista (o desenhado, igual em todos; senão o inteiro e o gasto de cada um)
            outros = [com_os_novos(pasta_m, nome, e) for e in outros]
            for estado in ESTADOS:
                for facing, y in FACINGS.items():
                    if f"estado={estado},facing={facing}" in variantes:
                        continue
                    lista = []
                    for e in [est] + outros:
                        v = {"model": NS + "block/" + e[estado]}
                        if y:
                            v["y"] = y
                        lista.append(v)
                    variantes[f"estado={estado},facing={facing}"] = lista[0] if len(lista) == 1 else lista
            item = nome
        escrever(pasta_bs, nome, {"variants": variantes})
        escrever(pasta_i, nome, {"parent": NS + "block/" + item})
        condicoes = [{"condition": "minecraft:survives_explosion"}]
        if nome in DUPLOS:
            # o móvel de dois blocos solta UM item, pela cabeceira (os pés não soltam nada: senão quebrar as duas metades dava dois)
            condicoes.append({"condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"parte": "cabeceira"}})
        escrever(pasta_loot, nome, {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": NS + nome}],
                                                                          "conditions": condicoes}]})
    # a F3 da rota nova (28/11/2026): as caixas na mistura pelo cliente, sobre os blockstates e os modelos acabados de escrever (o
    # --sem-mistura-das-caixas deixa as de antes; o --sem-mistura é o dos relógios da F1)
    mistura_das_caixas.misturar(MOD, ASSETS, CAIXAS_NA_MISTURA)


# As MENSAGENS ao jogador (a revisão independente da Alpha, 21/11/2026: nenhuma fica fixa em português no código; o Java usa a chave, e o
# ChavesDeTraducaoTest confere que toda chave do código está nas duas línguas). Os textos são PROPOSTA (a cama: a Q22 do dono).
MENSAGENS = {
    MOD + ".cama.vai_acordar_aqui": ("Você vai acordar aqui.", "You will wake up here."),
    MOD + ".cama.sem_lugar_livre": ("Não há lugar livre ao lado.", "There is no free space beside it."),
}


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        dados = {"itemGroup." + MOD: ("Devils Den: Decoração", "Devils Den: Decoration")[i]}
        for bloco, info in MOVEIS.items():
            dados["block." + MOD + "." + bloco] = info[i]
        for chave, textos in MENSAGENS.items():
            dados[chave] = textos[i]
        escrever(os.path.join(ASSETS, "lang"), arquivo[:-5], dados)
    for ferramenta in ("pickaxe", "axe"):
        escrever(os.path.join(DADOS, "minecraft", "tags", "blocks", "mineable"), ferramenta,
                 {"replace": False, "values": [NS + b for b, info in MOVEIS.items() if info[4] == ferramenta]})


def conferir():
    erros = []
    pasta_t = texturas.TEXTURAS
    for bloco in MOVEIS:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))["variants"]
        partes = list(PARTES) if bloco in DUPLOS else [None]
        # a parte 2: os de variante têm a chave "variante" de 0 a 5
        extras = [f",variante={v}" for v in range(MAXIMO_DA_VARIANTE + 1)] if bloco in VARIANTES else [""]
        for parte in partes:
            for estado in ESTADOS:
                for facing in FACINGS:
                    for extra in extras:
                        k = f"estado={estado},facing={facing}" + (f",parte={parte}" if parte else "") + extra
                        if k not in bs:
                            erros.append(f"{bloco}: falta o estado {k}")
                            continue
                        for modelo in (bs[k] if isinstance(bs[k], list) else [bs[k]]):
                            erros += conferir_modelo(bloco, modelo["model"].split("block/")[1], pasta_t)
    print("conferência:", "ok" if not erros else erros[:20])
    return not erros


def conferir_modelo(bloco, nome, pasta_t):
    """O modelo citado existe, com as texturas, a UV dentro de 0..16 e as faces com a textura; e o pai dele, até o do jogo."""
    erros = []
    while nome:
        caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
        if not os.path.exists(caminho):
            erros.append(f"{bloco}: o modelo {nome} não existe")
            break
        m = json.load(open(caminho, encoding="utf-8"))
        for t in m.get("textures", {}).values():
            if t.startswith(NS) and not os.path.exists(os.path.join(pasta_t, t.split("block/")[1] + ".png")):
                erros.append(f"{bloco}: a textura {t} não existe")
            if t.startswith("devilsden_ruinas:") and not os.path.exists(os.path.join(ASSETS_DAS_RUINAS, "textures", "block",
                                                                                     t.split("block/")[1] + ".png")):
                erros.append(f"{bloco}: a textura das Ruínas {t} não existe")
        for e in m.get("elements", []):
            for f in e["faces"].values():
                if any(v < 0 or v > 16 for v in f["uv"]):
                    erros.append(f"{bloco}: a UV {f['uv']} fora de 0..16 em {nome}")
                if f["texture"][1:] not in m["textures"]:
                    erros.append(f"{bloco}: a face cita {f['texture']} sem textura em {nome}")
        pai = m.get("parent", "")
        nome = pai.split("block/")[1] if pai.startswith(NS) else None
    return erros


if __name__ == "__main__":
    texturas.gerar()
    gerar()
    nomes_e_tags()
    ok = conferir()
    print(f"{len(MOVEIS)} móveis; {len(ESCRITOS)} JSON escritos")
    raise SystemExit(0 if ok else 1)
