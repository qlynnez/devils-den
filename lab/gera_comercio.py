# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DO COMERCIO DAS CIDADES (a ressalva 5 do dono, 16/10/2026: os bancos, as oficinas mecanicas e as feirinhas; mod
Ruinas; proposta do agente): as texturas 16 x 16 (por codigo), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e
en_us) e as tags da picareta e do machado de:
- o CAIXA ELETRONICO arrombado (dois blocos de alto: embaixo o cofre do caixa, em cima a tela e o teclado; ABERTO: a porta do cofre
  pendurada aberta e o cofre vazio; ARRANCADO: a frente arrancada, a tela estourada, o buraco escuro);
- a PORTA DO COFRE redonda (o disco de 2 m em 2 x 2 blocos, meio metro de grosso, os pinos da tranca na borda, o volante, a dobradica);
- as GAVETAS DO COFRE (a parede de portinhas abertas e vazias, algumas penduradas);
- a COLUNA DO ELEVADOR de carro (a de baixo com a sapata e os bracos baixados, a do meio, a de cima com a polia);
- a PORTA DE ACO AMASSADA (o portao de enrolar torto e furado: um painel, como a porta de aco);
- a BANCA DA FEIRA (a mesa de tabuas nos cavaletes com os caixotes: as frutas podres, as secas, vazia, a balanca; a tombada; os caixotes
  no chao);
- a LONA DA FEIRA desbotada da barraca (cinco cores; inteira, rasgada, caida na beira do teto). O bloco, os modelos e as texturas
  se chamam lona_da_feira (16/10/2026): a lona_verde e a lona_areia sao as barracas dos soldados, do lab/gera_militar.py.
Sem palavra, sem logo, envelhecido; nada e comida de verdade. A arte e toda por codigo (nunca da Mojang).

*** AS CONVENCOES ***
- O desenho olha para o NORTE (a facing); o blockstate gira y = 90 a cada quarto de volta.
- As UV vao escritas (a fatia da face na caixa, como o jogo faria), para a previa (lab/previa_blocos.py) desenhar igual ao jogo.
- A conferencia do fim reprova o estado sem chave, o modelo ou a textura citada que nao existe e a UV fora de 0..16.

    python lab/gera_comercio.py
"""
import json
import math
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
CORES = ("azul", "laranja", "verde", "amarela", "vermelha")
NOMES = {
    "caixa_eletronico": ("Caixa Eletrônico Arrombado", "Broken-Open ATM"),
    "porta_do_cofre": ("Porta do Cofre", "Vault Door"),
    "gavetas_do_cofre": ("Gavetas do Cofre", "Safe Deposit Boxes"),
    "coluna_do_elevador": ("Coluna do Elevador de Carro", "Car Lift Column"),
    "porta_de_aco_amassada": ("Porta de Aço Amassada", "Dented Roller Shutter"),
    "banca_da_feira": ("Banca da Feira", "Market Stall Table"),
    "lona_da_feira": ("Lona da Feira", "Market Stall Canvas"),
}
DE_MADEIRA = {"banca_da_feira"}
SEM_FERRAMENTA = {"lona_da_feira"}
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
    return np.random.default_rng(zlib.crc32(("comercio/" + nome).encode("utf-8")))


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


def ferrugem(t, nome, quantas, cor=(122, 74, 44)):
    r = rng(nome + "_ferrugem")
    for _ in range(quantas):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        for dx, dy in ((0, 0), (1, 0), (0, 1)):
            if 0 <= x + dx < 16 and 0 <= y + dy < 16 and r.random() < 0.7:
                t[y + dy, x + dx, :3] = np.array(cor) + (r.random() - 0.5) * 20
    return t


def riscos(t, nome, quantos, delta=26):
    r = rng(nome + "_riscos")
    for _ in range(quantos):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        comprimento = int(r.integers(2, 6))
        dx, dy = (1, 0) if r.random() < 0.5 else (1, 1)
        for k in range(comprimento):
            xx, yy = x + dx * k, y + dy * k
            if 0 <= xx < 16 and 0 <= yy < 16:
                t[yy, xx, :3] = np.clip(t[yy, xx, :3] + delta, 0, 255)
    return t


def texturas():
    # ---- o caixa eletrônico: o gabinete de aço pintado (o cinza azulado), a tela apagada e trincada, o teclado, o vão escuro, a porta
    t = chapada("caixa_aco", (92, 98, 108), 12, 0.14)
    t = riscos(t, "caixa_aco", 7)
    salvar(ferrugem(t, "caixa_aco", 6), "caixa_aco")
    t = chapada("caixa_tela", (22, 26, 30), 6, 0.05, poeira=(90, 90, 86))
    for k in range(9):
        t[3 + k // 2, 4 + k, :3] = (120, 128, 132)
    for k in range(6):
        t[9 - k, 10 + k // 2, :3] = (110, 118, 120)
    for x in range(16):
        t[0, x, :3] = (60, 64, 70)
        t[15, x, :3] = (60, 64, 70)
    salvar(t, "caixa_tela")
    t = chapada("caixa_teclado", (120, 124, 128), 8, 0.1)
    r = rng("caixa_teclado_botoes")
    for i in range(4):
        for j in range(3):
            x0, y0 = 2 + j * 4, 2 + i * 3
            falta = r.random() < 0.3
            for dx in range(3):
                for dy in range(2):
                    t[y0 + dy, x0 + dx, :3] = (30, 30, 32) if falta else (54, 56, 60)
    salvar(t, "caixa_teclado")
    t = chapada("caixa_vazio", (24, 22, 22), 8, 0.06, poeira=(60, 54, 48))
    salvar(ferrugem(t, "caixa_vazio", 4, (70, 46, 32)), "caixa_vazio")
    t = chapada("caixa_porta", (78, 82, 88), 10, 0.12)
    for y in range(16):
        t[y, 0, :3] *= 0.7
        t[y, 15, :3] *= 0.7
    # a fechadura arrombada (o buraco) e as marcas do pé de cabra
    for y in range(6, 10):
        for x in range(10, 13):
            t[y, x, :3] = (20, 20, 22)
    for k in range(5):
        t[4 + k, 13, :3] = (150, 154, 158)
        t[11 + k // 3, 12 - k, :3] = (150, 154, 158)
    salvar(ferrugem(t, "caixa_porta", 5), "caixa_porta")

    # ---- a porta do cofre: o aço escovado gasto (os anéis), a borda com os pinos, o volante cromado
    t = np.zeros((16, 16, 4), float)
    r = rng("cofre_aco")
    for y in range(16):
        for x in range(16):
            anel = math.hypot(x - 7.5, y - 7.5)
            v = 150 + 14 * math.sin(anel * 1.7) + (r.random() - 0.5) * 12
            t[y, x, :3] = (v, v + 2, v + 6)
            t[y, x, 3] = 255
    t = riscos(t, "cofre_aco", 6, -30)
    salvar(ferrugem(t, "cofre_aco", 3, (110, 84, 62)), "cofre_aco")
    t = chapada("cofre_borda", (112, 116, 122), 10, 0.1)
    for y in range(0, 16, 4):
        for x in range(16):
            t[y, x, :3] *= 0.78
    salvar(t, "cofre_borda")
    t = chapada("cofre_volante", (186, 188, 192), 10, 0.08)
    salvar(ferrugem(t, "cofre_volante", 2, (120, 96, 70)), "cofre_volante")

    # ---- as gavetas do cofre: as portinhas em grade (2 x 3 px cada), muitas abertas (o fundo escuro), algumas penduradas tortas
    t = chapada("gavetas_frente", (128, 124, 112), 8, 0.1)
    r = rng("gavetas_portinhas")
    for i in range(4):
        for j in range(4):
            x0, y0 = j * 4, i * 4
            for x in range(x0, x0 + 4):
                t[y0, x, :3] = (82, 80, 74)
            for y in range(y0, y0 + 4):
                t[y, x0, :3] = (82, 80, 74)
            s = r.random()
            if s < 0.7:
                # aberta: o vão escuro e vazio
                for x in range(x0 + 1, x0 + 4):
                    for y in range(y0 + 1, y0 + 4):
                        t[y, x, :3] = (26, 24, 22)
                if s < 0.3:
                    # a portinha pendurada torta na beira
                    for y in range(y0 + 1, y0 + 4):
                        t[y, x0 + 1, :3] = (150, 146, 132)
            else:
                t[y0 + 2, x0 + 2, :3] = (60, 58, 52)
    salvar(t, "gavetas_frente")
    t = chapada("gavetas_lado", (118, 114, 104), 8, 0.12)
    salvar(riscos(t, "gavetas_lado", 4), "gavetas_lado")

    # ---- o elevador de carro: a coluna pintada (o vermelho desbotado, a tinta descascada), o braço de aço escuro, a sapata de borracha
    t = chapada("elevador_coluna", (150, 52, 40), 14, 0.16)
    t = riscos(t, "elevador_coluna", 6, -40)
    salvar(ferrugem(t, "elevador_coluna", 8, (96, 60, 40)), "elevador_coluna")
    t = chapada("elevador_braco", (70, 72, 74), 10, 0.1)
    salvar(ferrugem(t, "elevador_braco", 6), "elevador_braco")
    salvar(chapada("elevador_sapata", (34, 32, 30), 8, 0.08), "elevador_sapata")

    # ---- a porta de aço amassada: as lâminas (o cinza, as sombras das dobras), as lâminas tortas, os furos (o transparente)
    t = np.zeros((16, 16, 4), float)
    r = rng("porta_amassada")
    deslocado = [int(r.integers(-1, 2)) if r.random() < 0.4 else 0 for _ in range(8)]
    for y in range(16):
        lamina = y // 2
        for x in range(16):
            v = 128 + (r.random() - 0.5) * 18 - (20 if y % 2 == 1 else 0)
            # a lâmina amassada: a sombra desloca, a cor fica mais escura no meio da dobra
            if deslocado[lamina] and 5 <= x <= 11:
                v -= 22
            t[y, x, :3] = (v, v + 2, v + 4)
            t[y, x, 3] = 255
    for _ in range(4):
        x, y = int(r.integers(1, 15)), int(r.integers(1, 15))
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            if r.random() < 0.8:
                t[y + dy, x + dx, 3] = 0
    t = ferrugem(t, "porta_amassada", 9)
    salvar(t, "porta_amassada")
    borda = np.zeros((16, 16, 4), float)
    for y in range(16):
        borda[y, 7:9, :3] = (96, 98, 100)
        borda[y, 7:9, 3] = 255
    salvar(borda, "porta_amassada_borda")

    # ---- a banca da feira: as tábuas gastas (o cinza da madeira velha), o cavalete, as ripas do caixote (os vãos), as frutas
    t = np.zeros((16, 16, 4), float)
    r = rng("banca_tabua")
    for y in range(16):
        for x in range(16):
            v = np.array((128, 112, 92), float) + (r.random() - 0.5) * 16
            if y % 4 == 3:
                v *= 0.7
            if (x + 3 * (y // 4)) % 7 == 0:
                v *= 0.88
            t[y, x, :3] = v
            t[y, x, 3] = 255
    salvar(t, "banca_tabua")
    salvar(chapada("banca_cavalete", (104, 92, 78), 14, 0.12), "banca_cavalete")
    t = np.zeros((16, 16, 4), float)
    r = rng("banca_caixote")
    for y in range(16):
        for x in range(16):
            ripa = y % 5 != 4
            if not ripa and 2 < x < 13:
                continue
            v = np.array((164, 140, 100), float) + (r.random() - 0.5) * 18
            if x in (0, 1, 14, 15):
                v *= 0.82
            t[y, x, :3] = v
            t[y, x, 3] = 255
    salvar(t, "banca_caixote")
    t = chapada("caixote_fundo", (138, 116, 82), 12, 0.1)
    for y in range(16):
        if y % 4 == 3:
            t[y, :, :3] = (40, 34, 26)
    salvar(t, "caixote_fundo")
    # as frutas podres: os montes escuros, o marrom, o mofo esverdeado e o branco
    t = np.zeros((16, 16, 4), float)
    r = rng("fruta_podre")
    for y in range(16):
        for x in range(16):
            s = r.random()
            cor = (74, 52, 34) if s < 0.45 else (46, 36, 26) if s < 0.75 else (96, 104, 70) if s < 0.9 else (176, 170, 150)
            t[y, x, :3] = np.array(cor) + (r.random() - 0.5) * 14
            t[y, x, 3] = 255
    for _ in range(8):
        cx, cy = r.integers(1, 15), r.integers(1, 15)
        for dx in range(-1, 2):
            for dy in range(-1, 2):
                if abs(dx) + abs(dy) < 2:
                    t[cy + dy, cx + dx, :3] = (64, 44, 30)
    salvar(t, "fruta_podre")
    # as frutas secas: o laranja e o marrom murchos, enrugados
    t = np.zeros((16, 16, 4), float)
    r = rng("fruta_seca")
    for y in range(16):
        for x in range(16):
            s = r.random()
            cor = (150, 92, 44) if s < 0.4 else (118, 70, 38) if s < 0.75 else (166, 128, 70) if s < 0.92 else (84, 56, 34)
            v = np.array(cor, float) + (r.random() - 0.5) * 16
            if (x + y) % 3 == 0:
                v *= 0.85
            t[y, x, :3] = v
            t[y, x, 3] = 255
    salvar(t, "fruta_seca")
    t = chapada("balanca", (150, 140, 112), 10, 0.14)
    salvar(ferrugem(t, "balanca", 4, (96, 84, 50)), "balanca")

    # ---- a lona: cinco cores desbotadas (a sujeira, as manchas de chuva, a trama), a rasgada com os rasgos e os furos (transparentes)
    cores = {"azul": (70, 98, 132), "laranja": (178, 112, 60), "verde": (84, 118, 80), "amarela": (186, 160, 84), "vermelha": (150, 66, 56)}
    for nome, cor in cores.items():
        r = rng("lona_" + nome)
        t = np.zeros((16, 16, 4), float)
        for y in range(16):
            for x in range(16):
                v = np.array(cor, float) * 0.86 + np.array((170, 160, 140)) * 0.14 + (r.random() - 0.5) * 12
                if (x + y) % 2 == 0:
                    v *= 0.96
                t[y, x, :3] = v
                t[y, x, 3] = 255
        # as manchas da chuva escorrida e da poeira
        for _ in range(5):
            cx = int(r.integers(0, 16))
            for y in range(int(r.integers(0, 8)), 16):
                if r.random() < 0.8:
                    t[y, cx, :3] = t[y, cx, :3] * 0.84 + np.array((110, 100, 84)) * 0.16
        salvar(t, "lona_da_feira_" + nome)
        t2 = t.copy()
        r2 = rng("lona_rasgo_" + nome)
        # o rasgo comprido na diagonal e os furos
        x0, y0 = int(r2.integers(2, 8)), int(r2.integers(2, 6))
        for k in range(int(r2.integers(6, 11))):
            xx, yy = x0 + k, y0 + k // 2
            if 0 <= xx < 16 and 0 <= yy < 16:
                t2[yy, xx, 3] = 0
                if yy + 1 < 16 and r2.random() < 0.5:
                    t2[yy + 1, xx, 3] = 0
        for _ in range(3):
            cx, cy = int(r2.integers(1, 15)), int(r2.integers(8, 15))
            for dx, dy in ((0, 0), (1, 0), (0, 1)):
                t2[cy + dy, cx + dx, 3] = 0
        # a beira de baixo puída (a aba caída)
        for x in range(16):
            if r2.random() < 0.45:
                t2[15, x, 3] = 0
                if r2.random() < 0.4:
                    t2[14, x, 3] = 0
        salvar(t2, "lona_da_feira_" + nome + "_rasgada")


# ======================================================================================================== os modelos


def uv(face, a, b):
    """A UV da face (a fatia da caixa, como o jogo faria), presa em 0..16."""
    if face in ("north", "south"):
        u = [a[0], 16 - b[1], b[0], 16 - a[1]]
    elif face in ("east", "west"):
        u = [a[2], 16 - b[1], b[2], 16 - a[1]]
    else:
        u = [a[0], a[2], b[0], b[2]]
    u = [min(16.0, max(0.0, v)) for v in u]
    if u[2] - u[0] < 0.01:
        u[2] = min(16.0, u[0] + 1)
        u[0] = u[2] - 1
    if u[3] - u[1] < 0.01:
        u[3] = min(16.0, u[1] + 1)
        u[1] = u[3] - 1
    return [round(v, 3) for v in u]


def caixa(de, ate, textura, faces="nsewud", outras=None, rot=None):
    """Uma caixa (px) com a textura em todas as faces de 'faces'; 'outras' troca a de algumas (n s e w u d)."""
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    outras = outras or {}
    e = {"from": [round(v, 3) for v in de], "to": [round(v, 3) for v in ate], "faces": {}}
    for f in faces:
        e["faces"][nomes[f]] = {"uv": uv(nomes[f], de, ate), "texture": "#" + outras.get(f, textura)}
    if rot:
        e["rotation"] = rot
    return e


def modelo(nome, texturas_, elementos, particula):
    t = dict(texturas_)
    t["particle"] = tex(particula)
    escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": t, "elements": elementos})


def item(nome, pai):
    escrever(os.path.join(ASSETS, "models", "item"), nome, {"parent": pai})


def loot(nome, condicao=None):
    condicoes = [{"condition": "minecraft:survives_explosion"}]
    if condicao:
        condicoes.append({"condition": "minecraft:block_state_property", "block": NS + nome, "properties": condicao})
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + nome}], "conditions": condicoes}]})


def estados(nome, props, qual_modelo):
    """O blockstate: cada combinação das propriedades (e a facing) aponta para o modelo de 'qual_modelo(props)', girado pela facing."""
    variantes = {}
    chaves = list(props.keys())

    def andar(i, atual):
        if i == len(chaves):
            for f, y in FACINGS.items():
                v = {"model": NS + "block/" + qual_modelo(atual)}
                if y:
                    v["y"] = y
                partes = {**atual, "facing": f}
                variantes[",".join(f"{k}={partes[k]}" for k in sorted(partes))] = v
            return
        for valor in props[chaves[i]]:
            andar(i + 1, {**atual, chaves[i]: valor})

    andar(0, {})
    escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


def caixa_eletronico():
    t = {"aco": tex("caixa_aco"), "tela": tex("caixa_tela"), "teclado": tex("caixa_teclado"), "vazio": tex("caixa_vazio"),
         "porta": tex("caixa_porta")}
    # embaixo: o gabinete com o vão do cofre (a moldura, o fundo escuro); o ABERTO tem a porta pendurada a 45 graus na dobradiça
    gabinete = [caixa((0, 0, 6), (16, 16, 16), "aco", outras={"n": "vazio"}), caixa((0, 0, 0), (2, 16, 6), "aco"),
                caixa((14, 0, 0), (16, 16, 6), "aco"), caixa((2, 0, 0), (14, 2, 6), "aco", outras={"u": "vazio"}),
                caixa((2, 13, 0), (14, 16, 6), "aco", outras={"d": "vazio"})]
    porta = caixa((2.5, 2.5, -1.5), (13, 12.5, 0), "porta", rot={"origin": [2, 8, 0], "axis": "y", "angle": 45})
    modelo("caixa_eletronico_baixo_aberto", t, gabinete + [porta], "caixa_aco")
    modelo("caixa_eletronico_baixo_arrancado", t, gabinete + [caixa((3, 2, 4), (8, 3, 6), "porta")], "caixa_aco")
    # em cima: o corpo, a tela inclinada, o teclado na prateleira, a boca do cartão e o capuz de cima
    capuz = [caixa((0, 14, 0), (16, 16, 16), "aco"), caixa((0, 0, 0), (1.5, 14, 3), "aco"), caixa((14.5, 0, 0), (16, 14, 3), "aco")]
    aberto = capuz + [caixa((0, 0, 3), (16, 14, 16), "aco"), caixa((2, 6.5, 2), (14, 13, 3), "aco", outras={"n": "tela"}),
                      caixa((2, 2.5, 0), (14, 4, 3), "aco", outras={"u": "teclado"}),
                      caixa((10, 5, 2.4), (13, 5.6, 3), "vazio")]
    # a frente arrancada: o buraco escuro até o fundo, as beiradas, um pedaço da tela pendurado torto e os fios soltos
    arrancado = capuz + [caixa((0, 0, 10), (16, 14, 16), "aco", outras={"n": "vazio"}), caixa((0, 0, 3), (1.5, 14, 10), "aco"),
                         caixa((14.5, 0, 3), (16, 14, 10), "aco"), caixa((1.5, 0, 0), (14.5, 1.5, 10), "aco", outras={"u": "vazio"}),
                         caixa((2.5, 9, 4), (9, 13, 4.6), "tela", rot={"origin": [2.5, 13, 4], "axis": "z", "angle": -22.5}),
                         caixa((6, 1.5, 7), (6.5, 10, 7.5), "teclado"), caixa((10, 3, 8), (10.5, 12, 8.5), "teclado")]
    modelo("caixa_eletronico_cima_aberto", t, aberto, "caixa_aco")
    modelo("caixa_eletronico_cima_arrancado", t, arrancado, "caixa_aco")
    estados("caixa_eletronico", {"half": ["lower", "upper"], "forma": ["aberto", "arrancado"]},
            lambda p: "caixa_eletronico_" + ("baixo" if p["half"] == "lower" else "cima") + "_" + p["forma"])
    item("caixa_eletronico", NS + "block/caixa_eletronico_cima_aberto")
    loot("caixa_eletronico", {"half": "lower"})


def porta_do_cofre():
    """O disco de raio 15,5 px no meio (16, 16) dos 32 x 32 das quatro partes, de z 4 a 12; a borda saliente na frente, os pinos da tranca,
    o volante no meio da face de fora (o norte), a dobradiça na beira oeste. Cada parte, o quarto dela, cortado no bloco."""
    t = {"aco": tex("cofre_aco"), "borda": tex("cofre_borda"), "volante": tex("cofre_volante")}
    raio = 15.5
    for parte in range(4):
        col, fila = parte & 1, parte >> 1
        ox, oy = col * 16, fila * 16
        el = []

        def cortar(x0, y0, x1, y1, z0, z1, textura, faces="nsewud", outras=None):
            a0, b0 = max(x0, ox), max(y0, oy)
            a1, b1 = min(x1, ox + 16), min(y1, oy + 16)
            if a1 - a0 >= 0.3 and b1 - b0 >= 0.3:
                el.append(caixa((a0 - ox, b0 - oy, z0), (a1 - ox, b1 - oy, z1), textura, faces, outras))

        # o disco em faixas de 2 px
        for y in range(0, 32, 2):
            meio = y + 1 - 16
            meia = math.sqrt(max(0.0, raio * raio - meio * meio))
            cortar(16 - meia, y, 16 + meia, y + 2, 4, 12, "borda", outras={"n": "aco", "s": "aco"})
        # a borda saliente da face de fora (o anel de 13 a 15,5 px), de z 3 a 4
        for y in range(0, 32, 2):
            meio = y + 1 - 16
            fora = math.sqrt(max(0.0, raio * raio - meio * meio))
            dentro = math.sqrt(max(0.0, 13 * 13 - meio * meio)) if abs(meio) < 13 else 0
            if dentro > 0:
                cortar(16 - fora, y, 16 - dentro, y + 2, 3, 4, "borda")
                cortar(16 + dentro, y, 16 + fora, y + 2, 3, 4, "borda")
            else:
                cortar(16 - fora, y, 16 + fora, y + 2, 3, 4, "borda")
        # os pinos da tranca na beira (seis, saindo do lado de fora do disco)
        for ang in range(30, 360, 60):
            a = math.radians(ang)
            px, py = 16 + 17 * math.cos(a), 16 + 17 * math.sin(a)
            cortar(px - 1.2, py - 1.2, px + 1.2, py + 1.2, 6, 10, "volante")
        # o volante: o cubo e os três raios cruzados, na face de fora
        cortar(13.5, 13.5, 18.5, 18.5, 0.5, 3, "volante")
        cortar(7, 15.2, 25, 16.8, 1.2, 2.2, "volante")
        cortar(15.2, 7, 16.8, 25, 1.2, 2.2, "volante")
        # a dobradiça na beira oeste (a coluna 0), de cima a baixo
        if col == 0:
            for y0 in (6, 20):
                if oy <= y0 < oy + 16:
                    el.append(caixa((-1.5, y0 - oy, 5), (1.5, y0 - oy + 6, 11), "borda"))
        modelo(f"porta_do_cofre_{parte}", t, el, "cofre_aco")
    estados("porta_do_cofre", {"parte": ["0", "1", "2", "3"]}, lambda p: "porta_do_cofre_" + p["parte"])
    item("porta_do_cofre", NS + "block/porta_do_cofre_0")
    loot("porta_do_cofre", {"parte": "0"})


def gavetas_do_cofre():
    t = {"frente": tex("gavetas_frente"), "lado": tex("gavetas_lado")}
    modelo("gavetas_do_cofre", t, [caixa((0, 0, 0), (16, 16, 16), "lado", outras={"n": "frente"})], "gavetas_lado")
    estados("gavetas_do_cofre", {}, lambda p: "gavetas_do_cofre")
    item("gavetas_do_cofre", NS + "block/gavetas_do_cofre")
    loot("gavetas_do_cofre")


def coluna_do_elevador():
    t = {"coluna": tex("elevador_coluna"), "braco": tex("elevador_braco"), "sapata": tex("elevador_sapata")}
    coluna = caixa((5, 0, 6), (11, 16, 12), "coluna")
    trilho = caixa((7, 0, 5.4), (9, 16, 6), "braco")
    baixo = [caixa((3, 0, 3), (13, 1, 13), "braco"), caixa((5, 1, 6), (11, 16, 12), "coluna"), caixa((7, 1, 5.4), (9, 16, 6), "braco"),
             # o carro do braço e os dois braços baixados para a frente (para debaixo do carro), com as sapatas
             caixa((4.5, 2, 3.5), (11.5, 5, 6), "braco"),
             caixa((4.5, 2.2, -11), (6.5, 3.6, 4), "braco"), caixa((9.5, 2.2, -8), (11.5, 3.6, 4), "braco"),
             caixa((4, 3.6, -11), (7, 4.4, -8), "sapata"), caixa((9, 3.6, -8), (12, 4.4, -5), "sapata")]
    meio = [coluna, trilho, caixa((10.6, 0, 11), (11.2, 16, 11.6), "sapata")]
    cima = [caixa((5, 0, 6), (11, 12, 12), "coluna"), caixa((7, 0, 5.4), (9, 12, 6), "braco"), caixa((4, 12, 5), (12, 13.5, 13), "braco"),
            caixa((6.5, 13.5, 7), (9.5, 15.5, 11), "braco")]
    modelo("coluna_do_elevador_baixo", t, baixo, "elevador_coluna")
    modelo("coluna_do_elevador_meio", t, meio, "elevador_coluna")
    modelo("coluna_do_elevador_cima", t, cima, "elevador_coluna")
    estados("coluna_do_elevador", {"parte": ["baixo", "meio", "cima"]}, lambda p: "coluna_do_elevador_" + p["parte"])
    item("coluna_do_elevador", NS + "block/coluna_do_elevador_baixo")
    loot("coluna_do_elevador")


def porta_de_aco_amassada():
    for parte in ("post", "side", "side_alt", "noside", "noside_alt"):
        escrever(os.path.join(ASSETS, "models", "block"), "porta_de_aco_amassada_" + parte, {
            "parent": "minecraft:block/template_glass_pane_" + parte,
            "textures": {"pane": tex("porta_amassada"), "edge": tex("porta_amassada_borda")}})
    partes = [{"apply": {"model": NS + "block/porta_de_aco_amassada_post"}}]
    for lado, modelo_, y in (("north", "side", 0), ("east", "side", 90), ("south", "side_alt", 0), ("west", "side_alt", 90)):
        a = {"model": NS + "block/porta_de_aco_amassada_" + modelo_}
        if y:
            a["y"] = y
        partes.append({"when": {lado: "true"}, "apply": a})
    for lado, modelo_, y in (("north", "noside", 0), ("east", "noside_alt", 0), ("south", "noside_alt", 90), ("west", "noside", 270)):
        a = {"model": NS + "block/porta_de_aco_amassada_" + modelo_}
        if y:
            a["y"] = y
        partes.append({"when": {lado: "false"}, "apply": a})
    escrever(os.path.join(ASSETS, "blockstates"), "porta_de_aco_amassada", {"multipart": partes})
    escrever(os.path.join(ASSETS, "models", "item"), "porta_de_aco_amassada", {"parent": "minecraft:item/generated",
                                                                                 "textures": {"layer0": tex("porta_amassada")}})
    loot("porta_de_aco_amassada")


def caixote(x0, y0, z0, x1, y1, z1, conteudo):
    """Um caixote de ripas (os vãos recortados) com o conteúdo 1 px abaixo da borda (as frutas ou o fundo vazio)."""
    return [caixa((x0, y0, z0), (x1, y1, z1), "caixote", faces="nsewd"),
            caixa((x0 + 0.4, y0 + 0.4, z0 + 0.4), (x1 - 0.4, y1 - 1, z1 - 0.4), conteudo, faces="u")]


def banca_da_feira():
    t = {"tabua": tex("banca_tabua"), "cavalete": tex("banca_cavalete"), "caixote": tex("banca_caixote"), "fundo": tex("caixote_fundo"),
         "podre": tex("fruta_podre"), "seca": tex("fruta_seca"), "balanca": tex("balanca")}
    mesa = [caixa((0, 10.5, 1.5), (16, 11.5, 15), "tabua"),
            caixa((1, 0, 3), (2.2, 10.5, 4.2), "cavalete"), caixa((1, 0, 12.3), (2.2, 10.5, 13.5), "cavalete"),
            caixa((13.8, 0, 3), (15, 10.5, 4.2), "cavalete"), caixa((13.8, 0, 12.3), (15, 10.5, 13.5), "cavalete"),
            caixa((1, 4, 4.2), (2.2, 5, 12.3), "cavalete"), caixa((13.8, 4, 4.2), (15, 5, 12.3), "cavalete")]
    for forma, conteudo in (("podre", "podre"), ("seca", "seca"), ("vazia", "fundo")):
        el = mesa + caixote(1, 11.5, 2.5, 7.5, 15.5, 8.5, conteudo) + caixote(8.5, 11.5, 3, 15, 15.5, 9, conteudo)
        el += caixote(3, 11.5, 9, 9.5, 14.5, 14.5, "fundo" if conteudo == "fundo" else conteudo)
        modelo("banca_da_feira_" + forma, t, el, "banca_tabua")
    # a balança de pratos e um caixote
    el = mesa + caixote(1.5, 11.5, 3, 8, 15.5, 9, "seca") + [
        caixa((9.5, 11.5, 5), (14.5, 12.5, 10), "balanca"), caixa((11.5, 12.5, 7), (12.5, 15, 8), "balanca"),
        caixa((9.5, 15, 5.5), (14.5, 15.6, 9.5), "balanca"), caixa((11, 15.6, 7), (13, 17, 8), "balanca")]
    modelo("banca_da_feira_balanca", t, el, "banca_tabua")
    # a tombada: o tampo de pé na frente (a mesa caiu de lado), os cavaletes no chão, um caixote virado e as frutas esparramadas
    el = [caixa((0, 0, 1), (16, 13.5, 2), "tabua"), caixa((1, 0, 2), (15, 1.2, 3.2), "cavalete"), caixa((1, 0, 10), (15, 1.2, 11.2), "cavalete"),
          caixa((2, 0, 4), (8, 6.5, 10), "caixote", faces="nsewu"), caixa((2.4, 0.3, 4.4), (2.8, 6, 9.6), "podre", faces="e"),
          caixa((8.5, 0, 4), (15, 0.6, 14), "podre", faces="u"), caixa((9, 0, 11), (13, 4, 15), "caixote")]
    modelo("banca_da_feira_tombada", t, el, "banca_tabua")
    # no chão: dois caixotes empilhados, um virado e o resto esparramado
    el = caixote(1.5, 0, 2, 8, 4.5, 8.5, "fundo") + caixote(2, 4.5, 2.5, 8.5, 9, 9, "podre") + [
        caixa((9, 0, 6), (15, 4.5, 12), "caixote", faces="nsewu"), caixa((8, 0, 10), (15.5, 0.5, 15.5), "podre", faces="u")]
    modelo("banca_da_feira_chao", t, el, "banca_tabua")
    estados("banca_da_feira", {"forma": ["podre", "seca", "vazia", "balanca", "tombada", "chao"]}, lambda p: "banca_da_feira_" + p["forma"])
    item("banca_da_feira", NS + "block/banca_da_feira_podre")
    loot("banca_da_feira")


def lona():
    # o nome lona_da_feira (16/10/2026): a lona_verde e a lona_areia sao as barracas dos soldados (lab/gera_militar.py); o sorteio da
    # textura continua pelo nome "lona_COR" (a mesma arte de antes)
    for cor in CORES:
        t = {"lona": tex("lona_da_feira_" + cor), "rasgada": tex("lona_da_feira_" + cor + "_rasgada")}
        # o pano fino no pé do bloco: no alto dos canos, o teto; no chão, a lona caída
        modelo(f"lona_da_feira_{cor}_inteira", t, [caixa((0, 0, 0), (16, 1, 16), "lona")], "lona_da_feira_" + cor)
        modelo(f"lona_da_feira_{cor}_rasgada", t, [caixa((0, 0, 0), (16, 1, 16), "rasgada")], "lona_da_feira_" + cor)
        # a aba pendurada na face do norte, de cima a baixo, com a ponta puída
        modelo(f"lona_da_feira_{cor}_caida", t, [caixa((0, 2, 0), (16, 16, 1), "rasgada")], "lona_da_feira_" + cor)
    estados("lona_da_feira", {"cor": list(CORES), "forma": ["inteira", "rasgada", "caida"]},
            lambda p: f"lona_da_feira_{p['cor']}_{p['forma']}")
    item("lona_da_feira", NS + "block/lona_da_feira_azul_inteira")
    loot("lona_da_feira")


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    picareta = [b for b in NOMES if b not in DE_MADEIRA and b not in SEM_FERRAMENTA]
    for caminho, blocos in ((TAG_PICARETA, picareta), (TAG_MACHADO, sorted(DE_MADEIRA))):
        tag = json.load(open(caminho, encoding="utf-8"))
        for bloco in blocos:
            if NS + bloco not in tag["values"]:
                tag["values"].append(NS + bloco)
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(tag, f, indent=2, ensure_ascii=False)
            f.write("\n")


def conferir():
    """Cada estado tem uma chave; cada modelo citado existe; cada textura citada existe; nenhuma UV sai de 0..16."""
    esperados = {"caixa_eletronico": 16, "porta_do_cofre": 16, "gavetas_do_cofre": 4, "coluna_do_elevador": 12, "banca_da_feira": 24,
                 "lona_da_feira": 60}
    erros = []
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if "variants" in bs:
            citados = [v["model"] for v in bs["variants"].values()]
            if len(bs["variants"]) != esperados[nome]:
                erros.append(f"{nome}: {len(bs['variants'])} estados, esperava {esperados[nome]}")
        else:
            citados = [p["apply"]["model"] for p in bs["multipart"]]
        for m in set(citados):
            caminho = os.path.join(ASSETS, "models", "block", m.split("/")[-1] + ".json")
            if not os.path.exists(caminho):
                erros.append(f"{nome}: falta o modelo {m}")
                continue
            dados = json.load(open(caminho, encoding="utf-8"))
            for t in dados.get("textures", {}).values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append(f"{m}: falta a textura {t}")
            for e in dados.get("elements", []):
                if any(v < -16 or v > 32 for v in e["from"] + e["to"]):
                    erros.append(f"{m}: a caixa sai de -16..32: {e['from']} {e['to']}")
                for f in e["faces"].values():
                    if any(v < 0 or v > 16 for v in f["uv"]):
                        erros.append(f"{m}: a UV {f['uv']} fora de 0..16")
                    if f["texture"][1:] not in dados["textures"]:
                        erros.append(f"{m}: a face cita {f['texture']} sem textura")
    if erros:
        raise SystemExit("\n".join(erros[:30]))
    print(f"ok: {len(NOMES)} blocos, {len(ESCRITOS)} arquivos JSON")


if __name__ == "__main__":
    texturas()
    caixa_eletronico()
    porta_do_cofre()
    gavetas_do_cofre()
    coluna_do_elevador()
    porta_de_aco_amassada()
    banca_da_feira()
    lona()
    nomes_e_tags()
    conferir()
    # a F3 da rota nova (28/11/2026): o caixote da banca da feira na mistura pelo cliente (os desgastes do mesmo volume; o lab/mistura_das_caixas.py) (depois do conferir: ele lê a chave de um modelo só)
    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_ruinas", ASSETS, {"banca_da_feira": (("banca_caixote", "caixote_fundo"), "solto")})
