# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026; mod Ruinas; proposta do agente): as texturas 16 x 16 (por
código), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us, pelo setdefault) e as tags de:
- a ROCHA DA CAVA nas três pedras (cava_granito, cava_basalto, cava_calcario): o lado com as MEIAS-CANAS dos furos de desmonte (os sulcos de
  2 px de cima a baixo, a cada 5 px, a pedra mais clara entre eles) e o escorrido escuro; o topo liso, só a pedra;
- o PÓ DE PEDRA (o fino, em camadas de 2 px como o cascalho das Ruínas: a pilha sem degrau) e o RACHÃO (as pedras de 5 a 8 px com as
  sombras entre elas), os dois nas 3 cores de rocha (a propriedade rocha: 0 o granito cinza-claro, 1 o basalto escuro, 2 o calcário bege; a
  revisão de 18/10/2026, "as 3 cores de rocha" da lista 3.7);
- o MINÉRIO DE FERRO EMPOBRECIDO do dono (18/10/2026): a pedra comum com POUCAS pintas de ferro (4 a 6 manchinhas ocre e ferrugem de 1 a 2
  px: "a textura de ferro é reduzida, representando pouca quantidade de ferro na pedra"); a 1C copia a textura para a carga da gôndola;
- o VOLANTE DO BRITADOR (o disco de ferro de 2 m com o aro, o cubo e 6 raios, nas 4 partes de 2 x 2 blocos, no molde da porta do cofre);
- o TRECHO DE CORREIA: a plana (o nível 0, nos pezinhos) e a inclinada a 22,5 graus (os níveis 1 a 16: o meio a nível + 3 px, o giro em x com o
  rescale, a linha sem emenda), nos estados inteira, esqueleto, rasgada (o vão e a tira pendurada) e com a brita no V, e a correia caída no
  chão.
Sem palavra e sem logo (a regra do dono: nenhuma letra nem marca; os números pintados valem, mas nenhum bloco daqui precisa deles: o número
da frota é pintado no caminhão, pelo Carros). Os arquivos de material levam o prefixo mina_ ou o id (o plano-onda1, 2.1).

    python lab/gera_mineradora.py            gera, confere e desenha a prévia (na pasta do TEMP ou em --saida PASTA)
"""
import json
import math
import os
import sys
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
    "cava_granito": ("Bancada de Granito", "Granite Quarry Face"),
    "cava_basalto": ("Bancada de Basalto", "Basalt Quarry Face"),
    "cava_calcario": ("Bancada de Calcário", "Limestone Quarry Face"),
    "po_de_pedra": ("Pó de Pedra", "Stone Dust"),
    "rachao": ("Rachão", "Rip-Rap Stone"),
    "volante_do_britador": ("Volante do Britador", "Crusher Flywheel"),
    "trecho_de_correia": ("Trecho de Correia", "Conveyor Belt Section"),
    "minerio_de_ferro_empobrecido": ("Minério de Ferro Empobrecido", "Low-Grade Iron Ore"),
}
FERRAMENTA = {n: "pickaxe" for n in NOMES}
FERRAMENTA["po_de_pedra"] = "shovel"
ESTADOS = ("inteira", "esqueleto", "rasgada", "com_brita", "no_chao")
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


def rng(nome):
    return np.random.default_rng(zlib.crc32(("mineradora/" + nome).encode("utf-8")))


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


# =================================================================================== as texturas
ROCHAS = {
    # a cor, o grão, as pintas (a cor e quantas): o granito cinza-claro com as pintas, o basalto cinza-escuro, o calcário bege
    "granito": ((150, 148, 144), 16, [((70, 68, 66), 26), ((206, 204, 198), 18), ((122, 104, 96), 6)]),
    "basalto": ((66, 66, 70), 12, [((44, 44, 48), 22), ((92, 92, 96), 12)]),
    "calcario": ((178, 166, 138), 12, [((150, 138, 112), 20), ((204, 194, 168), 14)]),
}


def pedra(nome):
    cor, grao, pintas = ROCHAS[nome]
    r = rng(nome)
    t = base(cor, r, grao)
    for c, n in pintas:
        for _ in range(n):
            y, x = r.integers(16), r.integers(16)
            t[y, x, :3] = np.array(c, float) + (r.random() - 0.5) * 8
    return t


def face(nome):
    """O lado da bancada: a pedra com as MEIAS-CANAS (o sulco de 2 px de cima a baixo a cada 5: a sombra à esquerda, o brilho à direita, a
    pedra mais clara entre eles, o corte fresco) e o escorrido escuro de 1 px descendo de cima em duas colunas."""
    r = rng("face_" + nome)
    t = pedra(nome)
    for x0 in (1, 6, 11):
        x0 += int(r.integers(0, 2))
        for y in range(16):
            if x0 < 16:
                t[y, x0, :3] *= 0.62
            if x0 + 1 < 16:
                t[y, x0 + 1, :3] = t[y, x0 + 1, :3] * 0.82 + 18
            if x0 + 2 < 16:
                t[y, x0 + 2, :3] = np.minimum(255, t[y, x0 + 2, :3] * 1.07)
        # o sulco interrompido aqui e ali (a meia-cana quebrada)
        if r.random() < 0.5:
            y = int(r.integers(4, 12))
            t[y:y + 2, x0:x0 + 2, :3] = t[y:y + 2, min(15, x0 + 3), :3][:, None, :] if x0 + 3 < 16 else t[y:y + 2, x0:x0 + 2, :3]
    for _ in range(2):
        x = int(r.integers(16))
        for y in range(0, int(r.integers(6, 15))):
            t[y, x, :3] = t[y, x, :3] * 0.72
    return t


# o pó e o rachão de cada rocha (o índice da propriedade rocha): o sufixo do arquivo, a cor do pó, a das pedrinhas dele, a do rachão e a da
# sombra entre as pedras; o granito fica sem sufixo (os arquivos de antes da revisão)
CORES_DA_ROCHA = [
    ("", (164, 162, 156), (196, 194, 188), (128, 126, 122), (78, 76, 72)),
    ("_basalto", (96, 96, 100), (122, 122, 126), (84, 84, 88), (46, 46, 50)),
    ("_calcario", (198, 188, 162), (220, 212, 190), (176, 166, 140), (118, 110, 90)),
]


def po_de_pedra(cor=(164, 162, 156), claro=(196, 194, 188), semente="po_de_pedra"):
    """O pó de pedra: o fino liso da rocha, com o grão miúdo e umas pedrinhas claras."""
    r = rng(semente)
    t = base(cor, r, 12)
    for _ in range(10):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] = claro
    for _ in range(8):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] *= 0.86
    return t


def rachao(cor=(128, 126, 122), sombra=(78, 76, 72), semente="rachao"):
    """O rachão: as pedras de 5 a 8 px (Voronoi pelos centros), cada uma com a luz de cima à esquerda, e a sombra escura entre elas."""
    r = rng(semente)
    t = np.zeros((16, 16, 4), float)
    t[:, :, 3] = 255
    centros = [(r.uniform(0, 16), r.uniform(0, 16)) for _ in range(6)]
    tons = [np.array(cor, float) * (0.9 + 0.16 * r.random()) for _ in centros]
    for y in range(16):
        for x in range(16):
            d = []
            for i, (cx, cy) in enumerate(centros):
                dx = min(abs(x - cx), 16 - abs(x - cx))
                dy = min(abs(y - cy), 16 - abs(y - cy))
                d.append((dx * dx + dy * dy, i, x - cx, y - cy))
            d.sort()
            if d[1][0] - d[0][0] < 5:
                t[y, x, :3] = sombra
            else:
                luz = 1.0 + 0.018 * (-d[0][2] - d[0][3])
                t[y, x, :3] = tons[d[0][1]] * max(0.9, min(1.1, luz)) + (r.random() - 0.5) * 8
    return t


def minerio():
    """O minério de ferro empobrecido: a pedra comum (o cinza do jogo) com só 4 a 6 manchinhas de ferro de 1 a 2 px, ocre e ferrugem, e um
    ponto mais claro em cada (pouca pinta: o dono pediu o ferro reduzido)."""
    r = rng("minerio_de_ferro_empobrecido")
    t = base((124, 124, 124), r, 14)
    for _ in range(14):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] *= 0.84
    cores = [(160, 104, 66), (138, 82, 50), (176, 128, 86)]
    usados = []
    while len(usados) < 5:
        y, x = int(r.integers(1, 14)), int(r.integers(1, 14))
        if any(abs(y - a) + abs(x - b) < 5 for a, b in usados):
            continue
        usados.append((y, x))
        c = np.array(cores[len(usados) % 3], float)
        t[y, x, :3] = c
        if r.random() < 0.6:
            t[y, x + 1, :3] = c * 0.86
        if r.random() < 0.4:
            t[y + 1, x, :3] = c * 0.78
    return t


def metal(cor, nome, ferrugem, grao=8):
    r = rng(nome)
    t = base(cor, r, grao)
    for _ in range(ferrugem):
        y, x = r.integers(16), r.integers(16)
        t[y, x, :3] = (118, 64, 34)
    for _ in range(2):
        x = r.integers(16)
        for y in range(r.integers(0, 5), 16):
            if r.random() < 0.5:
                t[y, x, :3] = t[y, x, :3] * 0.6 + np.array((118, 64, 34)) * 0.4
    return t


def borracha():
    """A correia: a borracha preta gasta e rachada (as linhas mais claras) e a lona aparecendo em dois rasgos."""
    r = rng("correia")
    t = base((42, 42, 44), r, 8)
    for _ in range(5):
        y, x = r.integers(16), r.integers(16)
        for i in range(r.integers(3, 7)):
            t[(y + i // 2) % 16, (x + i) % 16, :3] += 20
    for _ in range(2):
        y, x = r.integers(1, 14), r.integers(1, 13)
        t[y:y + 2, x:x + 3, :3] = (112, 98, 74)
    return t


def texturas():
    for nome in ROCHAS:
        salvar(face(nome), "cava_" + nome)
        salvar(pedra(nome), "cava_" + nome + "_topo")
    for sufixo, po, claro, pedras, sombra in CORES_DA_ROCHA:
        salvar(po_de_pedra(po, claro, "po_de_pedra" + sufixo), "po_de_pedra" + sufixo)
        salvar(rachao(pedras, sombra, "rachao" + sufixo), "rachao" + sufixo)
    salvar(minerio(), "minerio_de_ferro_empobrecido")
    salvar(metal((86, 100, 92), "aco", 9), "mina_aco")
    salvar(metal((138, 140, 142), "rolete", 7), "mina_rolete")
    salvar(metal((70, 70, 74), "volante", 14, 10), "mina_volante")
    salvar(borracha(), "mina_correia")


# =================================================================================== os modelos
def el(de, ate, textura, faces="nsewud", giro=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    e = {"from": [round(v, 3) for v in de], "to": [round(v, 3) for v in ate], "faces": {nomes[f]: {"texture": "#" + textura} for f in faces}}
    if giro:
        e["rotation"] = giro
    return e


def modelo(nome, obj):
    escrever(os.path.join(ASSETS, "models", "block"), nome, obj)


def estados(nome, obj):
    escrever(os.path.join(ASSETS, "blockstates"), nome, obj)


def item(nome, pai):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": pai})


def girados(m):
    return [{"model": m}, {"model": m, "y": 90}, {"model": m, "y": 180}, {"model": m, "y": 270}]


def loot_simples(nome):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})


def rochas():
    for nome in ROCHAS:
        b = "cava_" + nome
        modelo(b, {"parent": "minecraft:block/cube_column", "textures": {"end": NS + "block/" + b + "_topo", "side": NS + "block/" + b}})
        estados(b, {"variants": {"": girados(NS + "block/" + b)}})
        item(b, NS + "block/" + b)
        loot_simples(b)
    b = "minerio_de_ferro_empobrecido"
    modelo(b, {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + b}})
    estados(b, {"variants": {"": girados(NS + "block/" + b)}})
    item(b, NS + "block/" + b)
    loot_simples(b)
    # o rachão nas 3 cores de rocha (a propriedade rocha)
    variantes = {}
    for i, (sufixo, *_cores) in enumerate(CORES_DA_ROCHA):
        m = "rachao" + sufixo
        modelo(m, {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + m}})
        variantes[f"rocha={i}"] = girados(NS + "block/" + m)
    estados("rachao", {"variants": variantes})
    item("rachao", NS + "block/rachao")
    loot_simples("rachao")


def camadas(nome):
    """O pó de pedra: 7 modelos de camada (como o cascalho das Ruínas) e o bloco cheio, nas 3 cores de rocha; quebrado, solta uma por
    camada."""
    variantes = {}
    for i, (sufixo, *_cores) in enumerate(CORES_DA_ROCHA):
        cheio = nome + sufixo
        modelo(cheio, {"parent": "minecraft:block/cube_all", "textures": {"all": NS + "block/" + cheio}})
        for n in range(1, 9):
            if n < 8:
                alto = 2 * n
                lado = {"uv": [0, 16 - alto, 16, 16], "texture": "#texture"}
                modelo(f"{cheio}_camadas_{n}", {"parent": "minecraft:block/thin_block", "textures": {"particle": NS + "block/" + cheio,
                                                                                                    "texture": NS + "block/" + cheio},
                                                "elements": [{"from": [0, 0, 0], "to": [16, alto, 16], "faces": {
                                                    "down": {"uv": [0, 0, 16, 16], "texture": "#texture", "cullface": "down"},
                                                    "up": {"uv": [0, 0, 16, 16], "texture": "#texture"},
                                                    **{d: dict(lado, cullface=d) for d in ("north", "south", "west", "east")}}}]})
            variantes[f"camadas={n},rocha={i}"] = {"model": NS + "block/" + (cheio if n == 8 else f"{cheio}_camadas_{n}")}
    estados(nome, {"variants": variantes})
    item(nome, NS + "block/" + nome)
    funcoes = [{"function": "minecraft:set_count", "count": float(n), "add": False, "conditions": [{
        "condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"camadas": str(n)}}]} for n in range(2, 9)]
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome, "functions": funcoes + [{"function": "minecraft:explosion_decay"}]}]}]})


def disco():
    """O volante em 32 x 32 px (o meio em 16, 16; y para cima): 'a' o aro, 'c' o cubo, 'r' os 6 raios."""
    m = {}
    for j in range(32):
        for i in range(32):
            x, y = i + 0.5 - 16, j + 0.5 - 16
            r = math.hypot(x, y)
            if 12.4 <= r <= 15.6:
                m[(i, j)] = "a"
            elif r <= 3.6:
                m[(i, j)] = "c"
            elif r < 12.4:
                for k in range(6):
                    ang = math.radians(15 + 60 * k)
                    dx, dy = math.cos(ang), math.sin(ang)
                    if x * dx + y * dy > 0 and abs(-x * dy + y * dx) <= 1.25:
                        m[(i, j)] = "r"
                        break
    return m


def caixas_do_disco(m, col, fila, escala=1.0, deslocar=(0, 0)):
    """As caixas (uma por corrida de pixels de uma linha e do mesmo tipo) da parte (col, fila), no quadro do bloco dela."""
    saida = []
    for j in range(fila * 16, fila * 16 + 16):
        i = col * 16
        while i < col * 16 + 16:
            t = m.get((i, j))
            if t is None:
                i += 1
                continue
            k = i
            while k < col * 16 + 16 and m.get((k, j)) == t:
                k += 1
            z0, z1 = (4, 12) if t == "c" else (6, 10)
            x0 = (i - col * 16) * escala + deslocar[0]
            x1 = (k - col * 16) * escala + deslocar[0]
            y0 = (j - fila * 16) * escala + deslocar[1]
            y1 = (j + 1 - fila * 16) * escala + deslocar[1]
            if escala != 1.0:
                z0, z1 = 8 - (8 - z0) * escala, 8 + (z1 - 8) * escala
            saida.append(el((x0, y0, z0), (x1, y1, z1), "ferro"))
            i = k
    return saida


def volante():
    m = disco()
    tex = {"ferro": NS + "block/mina_volante", "particle": NS + "block/mina_volante"}
    variantes = {}
    for parte in range(4):
        col, fila = parte & 1, parte >> 1
        nome = f"volante_do_britador_{parte}"
        modelo(nome, {"parent": "minecraft:block/block", "textures": tex, "elements": caixas_do_disco(m, col, fila)})
        for f, y in FACINGS.items():
            v = {"model": NS + "block/" + nome}
            if y:
                v["y"] = y
            variantes[f"facing={f},parte={parte}"] = v
    estados("volante_do_britador", {"variants": variantes})
    # o item: o disco inteiro na metade do tamanho
    elementos = []
    for parte in range(4):
        col, fila = parte & 1, parte >> 1
        elementos += caixas_do_disco(m, col, fila, 0.5, (col * 8, fila * 8))
    escrever(os.path.join(ASSETS, "models", "item"), "volante_do_britador", {"parent": "minecraft:block/block", "textures": tex,
                                                                             "elements": elementos, "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]}}})
    loot_simples("volante_do_britador")


def correia(estado, nivel):
    """Os elementos do trecho de correia para o norte (a linha ao longo de z; a inclinada SOBE para o norte, o −z)."""
    c = 9 if nivel == 0 else nivel + 3
    giro = None if nivel == 0 else {"origin": [8, c, 8], "axis": "x", "angle": 22.5, "rescale": True}
    if estado == "no_chao":
        return [el((3, 0, 0), (13, 1, 16), "correia")]
    e = [el((2, c - 3, 0), (3, c - 1, 16), "aco", giro=giro), el((13, c - 3, 0), (14, c - 1, 16), "aco", giro=giro),
         el((3, c - 1.5, 3), (13, c - 0.5, 5), "rolete", giro=giro), el((4, c - 5, 7), (12, c - 4, 9), "rolete", giro=giro)]
    if estado != "esqueleto":
        e.append(el((3, c - 1.5, 11), (13, c - 0.5, 13), "rolete", giro=giro))
    if nivel == 0:
        e += [el((2, 0, 7), (3, c - 3, 9), "aco"), el((13, 0, 7), (14, c - 3, 9), "aco")]
    if estado in ("inteira", "com_brita"):
        e += [el((4, c - 0.5, 0), (12, c + 0.5, 16), "correia", giro=giro), el((3, c - 0.5, 0), (4, c + 1.5, 16), "correia", giro=giro),
              el((12, c - 0.5, 0), (13, c + 1.5, 16), "correia", giro=giro)]
    if estado == "com_brita":
        e.append(el((5, c + 0.5, 2), (11, c + 2, 14), "brita", giro=giro))
    if estado == "rasgada":
        # o pedaço de correia do lado de cima e a tira pendurada no vão (de pé, sem o giro)
        e += [el((4, c - 0.5, 0), (12, c + 0.5, 6), "correia", giro=giro), el((3, c - 0.5, 0), (4, c + 1.5, 6), "correia", giro=giro),
              el((12, c - 0.5, 0), (13, c + 1.5, 6), "correia", giro=giro), el((5, c - 11, 6), (11, c + 0.5, 6.5), "correia")]
    return e


def trecho():
    tex = {"aco": NS + "block/mina_aco", "rolete": NS + "block/mina_rolete", "correia": NS + "block/mina_correia",
           "brita": NS + "block/po_de_pedra", "particle": NS + "block/mina_aco"}
    variantes = {}
    modelo("trecho_de_correia_no_chao", {"parent": "minecraft:block/block", "textures": tex, "elements": correia("no_chao", 0)})
    for est in ESTADOS[:4]:
        for nivel in range(17):
            nome = f"trecho_de_correia_{est}_{nivel}"
            modelo(nome, {"parent": "minecraft:block/block", "textures": tex, "elements": correia(est, nivel)})
    for f, y in FACINGS.items():
        for est in ESTADOS:
            for nivel in range(17):
                nome = "trecho_de_correia_no_chao" if est == "no_chao" else f"trecho_de_correia_{est}_{nivel}"
                v = {"model": NS + "block/" + nome}
                if y:
                    v["y"] = y
                variantes[f"estado={est},facing={f},nivel={nivel}"] = v
    estados("trecho_de_correia", {"variants": variantes})
    item("trecho_de_correia", NS + "block/trecho_de_correia_inteira_0")
    loot_simples("trecho_de_correia")


def modelos():
    rochas()
    camadas("po_de_pedra")
    volante()
    trecho()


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
                md = json.load(open(caminho, encoding="utf-8"))
                for t in md.get("textures", {}).values():
                    if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                        erros.append(f"{caminho}: falta a textura {t}")
                for e in md.get("elements", []):
                    for k in range(3):
                        if not (-16 <= e["from"][k] <= 32 and -16 <= e["to"][k] <= 32):
                            erros.append(f"{caminho}: elemento fora de -16..32 {e['from']} {e['to']}")
                    g = e.get("rotation")
                    if g and g["angle"] not in (-45, -22.5, 0, 22.5, 45):
                        erros.append(f"{caminho}: giro {g['angle']}")
        if not os.path.exists(os.path.join(LOOT, nome + ".json")):
            erros.append(f"{nome}: falta o loot")
        if not os.path.exists(os.path.join(ASSETS, "models", "item", nome + ".json")):
            erros.append(f"{nome}: falta o modelo de item")
    if erros:
        raise SystemExit("\n".join(sorted(set(erros))))
    print(f"ok: {len(NOMES)} blocos, {len(ESCRITOS)} arquivos JSON")


# =================================================================================== a prévia
def niveis_da_linha(n):
    """Os níveis e os y de uma linha inclinada de n blocos, como a PlantaDaMineradora.correias (o meio a 9 px no primeiro, 6,6 por bloco)."""
    saida = []
    for k in range(n):
        meio = 9 + 16 * math.tan(math.radians(22.5)) * k
        dy = math.floor((meio - 4) / 16)
        nivel = round(meio - 16 * dy) - 3
        if nivel > 16:
            dy, nivel = dy + 1, 1
        saida.append((dy, max(1, nivel)))
    return saida


def previa(pasta):
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import previa_blocos as pb
    cena = [("cascalho", {"camadas": "8"}, (x, -1, z)) for x in range(-1, 26) for z in range(-2, 9)]
    for i, nome in enumerate(ROCHAS):
        for y in range(2):
            cena.append(("cava_" + nome, {}, (i * 2, y, 0)))
    cena += [("minerio_de_ferro_empobrecido", {}, (8, 0, 0)), ("minerio_de_ferro_empobrecido", {}, (8, 1, 0))]
    for i in range(3):
        # o rachão e o pó cheio nas 3 rochas, ao lado da face da mesma rocha
        cena += [("rachao", {"rocha": str(i)}, (i * 2, 0, 1)), ("po_de_pedra", {"camadas": "8", "rocha": str(i)}, (i * 2 + 1, 0, 0))]
    for n in range(1, 9):
        cena.append(("po_de_pedra", {"camadas": str(n), "rocha": "0"}, (10 + n, 0, 0)))
    for parte in range(4):
        cena.append(("volante_do_britador", {"facing": "east", "parte": str(parte)}, (2, parte >> 1, 3 + (parte & 1))))
    # a linha inclinada subindo para o leste (o +x), do bloco plano em x = 5
    cena.append(("trecho_de_correia", {"estado": "inteira", "facing": "east", "nivel": "0"}, (5, 0, 6)))
    estados_da_linha = ["inteira", "com_brita", "inteira", "rasgada", "inteira", "inteira", "com_brita", "inteira", "inteira", "inteira"]
    for k, (dy, nivel) in enumerate(niveis_da_linha(len(estados_da_linha))):
        cena.append(("trecho_de_correia", {"estado": estados_da_linha[k], "facing": "east", "nivel": str(nivel)}, (6 + k, dy, 6)))
    for k, est in enumerate(("inteira", "esqueleto", "rasgada", "com_brita", "no_chao")):
        cena.append(("trecho_de_correia", {"estado": est, "facing": "north", "nivel": "0"}, (18 + k, 0, 3)))
    polis = []
    for bloco, props, pos in cena:
        polis += pb.poligonos(bloco, props, pos)
    os.makedirs(pasta, exist_ok=True)
    for vista in ("3/4", "lado"):
        img = pb.desenhar(polis, vista, 7)
        caminho = os.path.join(pasta, "mina_blocos_" + vista.replace("/", "_") + ".png")
        img.save(caminho)
        print(caminho, img.size)


if __name__ == "__main__":
    texturas()
    modelos()
    nomes_e_tags()
    conferir()
    saida = os.environ.get("TEMP", ".")
    if "--saida" in sys.argv:
        saida = sys.argv[sys.argv.index("--saida") + 1]
    previa(saida)
