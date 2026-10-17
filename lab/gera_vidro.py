# -*- coding: utf-8 -*-
"""GERA A VIDRACA QUE TRINCA NO PONTO DO GOLPE (a atualizacao de variacao, a frente 2G, 17/10/2026; mod Ruinas; o pedido do dono, item 4:
"gerar formas circulares/geometricas no ponto exato do impacto -- com niveis de quebra"; o resto e' proposta do agente): as texturas 16 x 16
(por codigo), o modelo da placa e os filhos de cada estagio, os blockstates, os itens, o loot (so' o inteiro, com toque de seda) e os nomes
(pt_br e en_us, pelo setdefault) dos dois materiais:
- a VIDRACA (o vidro comum, sujo: a arte inteira e' a do vidro sujo de antes, lab/gera_texturas.py) e a VIDRACA_FUME (o escuro do comercio e
  das torres: a do vidro fume de antes);
- os cinco estagios: INTEIRO; TRINCADO (5 a 8 linhas tortas, de tamanhos diferentes, saindo do ponto, e 1 ou 2 aneis quebrados; no fume, o
  craquelado miudo do temperado em volta do ponto); FURADO (o trincado com o buraco serrilhado de 2 a 3 px no ponto); METADE (a metade com o
  ponto caiu, pela linha torta no meio; ficam os cacos presos no caixilho e as trincas saindo da quebra); ESTILHACADO (so' os cacos presos
  nas 4 bordas, 3 artes);
- os 9 PONTOS de dentro (4, 8 e 12 px nos dois sentidos; o ponto p e' a coluna p % 3 e a fileira p / 3, o 0 embaixo, no u menor do modelo:
  QuebraDoVidro.java); 31 texturas por material, mais a borda.
A placa e' o elemento de 16 x 16 x 2 no meio do bloco (z de 7 a 9); a face de tras tem a UV espelhada (o furo de dentro bate com o de
fora); as bordas tem o cullface (o VidroQuebravel.skipRendering esconde as de duas placas coladas no mesmo plano). Nada simetrico (a
estrela le como simbolo: a licao do icone pequeno, conferida na previa ampliada). Os arquivos levam o id do bloco ou o prefixo vidraca_
(o plano da variacao, 2.5: nenhum gerador reescreve um arquivo que ja' existe).

    python lab/gera_vidro.py              escreve as texturas e os JSON
    python lab/gera_vidro.py --previa     tambem salva a previa ampliada (10x, sobre o tijolo) no TEMP
"""
import json
import math
import os
import sys
import zlib

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_texturas as gt  # noqa: E402  (a arte do vidro de antes: o inteiro de cada material)

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
TEXTURAS = os.path.join(ASSETS, "textures", "block")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
NS = "devilsden_ruinas:"
N = 16
PONTOS = 9
ESTAGIOS = ("inteiro", "trincado", "furado", "metade", "estilhacado")
NOMES = {
    "vidraca": ("Vidraça", "Window Pane"),
    "vidraca_fume": ("Vidraça Fumê", "Tinted Window Pane"),
}
ESCRITOS = []


# ================================================================================================= o ponto e a metade (= QuebraDoVidro.java)
def centro(p):
    """O ponto p em px da TEXTURA (a face da frente: a coluna e' 16 - u, a linha e' 16 - v do modelo)."""
    i, j = p % 3, p // 3
    return 12.0 - 4 * i, 12.0 - 4 * j


def metade_vertical(p):
    i, j = p % 3, p // 3
    return j == 1 or (i != 1 and i == j)


def metade_cai_no_menor(p):
    """Caiu a parte do u (vertical) ou do v (horizontal) menor que 8, em px do MODELO?"""
    return p % 3 <= 1 if metade_vertical(p) else p // 3 == 0


# ================================================================================================= as cores
CORES = {
    False: {"trinca": gt.hexa("#CFCABE"), "a_trinca": 215, "beira": gt.hexa("#B4AEA2"), "a_beira": 225, "caco": gt.hexa("#8E897D")},
    True: {"trinca": gt.hexa("#93A3AF"), "a_trinca": 225, "beira": gt.hexa("#7A8996"), "a_beira": 235, "caco": gt.hexa("#46525C")},
}


def rng(nome):
    return np.random.default_rng(zlib.crc32(("vidro/" + nome).encode("utf-8")))


def base(fume):
    """O vidro inteiro de cada material: a arte de antes (lab/gera_texturas.py), a mesma."""
    return (gt.vidro_fume() if fume else gt.vidro_sujo()).astype(float)


def borda(fume):
    return (gt.vidro_fume_borda() if fume else gt.vidro_sujo_borda()).astype(float)


def pintar(img, x, y, cor, alfa, forca=1.0):
    """Clareia o pixel (x, y) para a cor da trinca, se ele ainda tem vidro."""
    xi, yi = int(math.floor(x)), int(math.floor(y))
    if 0 <= xi < N and 0 <= yi < N and img[yi, xi, 3] > 0:
        img[yi, xi, :3] = img[yi, xi, :3] * (1 - forca) + cor * forca
        img[yi, xi, 3] = max(img[yi, xi, 3], alfa * forca + img[yi, xi, 3] * (1 - forca))


def linha_torta(img, r, x, y, angulo, comprimento, cor, alfa, galho=True, saida=0.0):
    """Uma trinca fina: o passeio de 0,6 px com o angulo torcendo um pouco a cada passo, mais apagada na ponta; as vezes um galho curto.
    'saida': comeca a essa distancia do ponto (o miolo esmagado e' do trincar, um ou dois pixels: senao as linhas juntas viram a mancha)."""
    x += saida * math.cos(angulo)
    y += saida * math.sin(angulo)
    passos = int(comprimento / 0.6)
    feitos = set()
    for k in range(passos):
        x += 0.6 * math.cos(angulo)
        y += 0.6 * math.sin(angulo)
        angulo += r.normal(0, 0.22)
        if x < -1 or y < -1 or x > N + 1 or y > N + 1:
            return
        pixel = (int(math.floor(x)), int(math.floor(y)))
        if pixel not in feitos:
            feitos.add(pixel)
            pintar(img, x, y, cor, alfa, 0.62 if k < passos * 0.6 else 0.42)
        if galho and k > 3 and r.random() < 0.04:
            linha_torta(img, r, x, y, angulo + r.choice((-1, 1)) * r.uniform(0.5, 1.1), r.uniform(1.5, 3.0), cor, alfa, galho=False)


def angulos_tortos(r, n):
    """n angulos em volta, desiguais (nunca a estrela: a separacao varia de 0,5 a 1,6 da media)."""
    pesos = r.uniform(0.5, 1.6, n)
    passos = pesos / pesos.sum() * 2 * math.pi
    inicio = r.uniform(0, 2 * math.pi)
    return [inicio + passos[:k].sum() + r.normal(0, 0.08) for k in range(n)]


def aneis(img, r, cx, cy, cor, alfa):
    """1 ou 2 aneis quebrados em volta do ponto: arcos de 2 a 4,5 px de raio, com falhas."""
    for _ in range(1 if r.random() < 0.65 else 2):
        raio = r.uniform(2.0, 4.5)
        a0 = r.uniform(0, 2 * math.pi)
        cobre = r.uniform(0.3, 0.55) * 2 * math.pi
        t = 0.0
        while t < cobre:
            if r.random() < 0.18:
                t += r.uniform(0.3, 0.8)
                continue
            rr = raio + r.normal(0, 0.25)
            pintar(img, cx + rr * math.cos(a0 + t), cy + rr * math.sin(a0 + t), cor, alfa, 0.5)
            t += 0.5 / raio


def craquelado(img, r, cx, cy, cor, alfa):
    """O temperado (o fume): a rede miuda de cacos em volta do ponto (as celulas de ~2 px pela conta do vizinho mais perto), sumindo longe."""
    raio = r.uniform(3.5, 5.0)
    sementes = []
    while len(sementes) < 12:
        a, d = r.uniform(0, 2 * math.pi), raio * math.sqrt(r.random()) * 1.15
        sementes.append((cx + d * math.cos(a), cy + d * math.sin(a)))
    sementes = np.array(sementes)
    for yy in range(N):
        for xx in range(N):
            d = math.hypot(xx + 0.5 - cx, yy + 0.5 - cy)
            if d > raio + 1 or img[yy, xx, 3] == 0:
                continue
            dist = np.sort(np.hypot(sementes[:, 0] - (xx + 0.5), sementes[:, 1] - (yy + 0.5)))
            if dist[1] - dist[0] < 0.45 and r.random() < 1.1 - d / raio:
                pintar(img, xx, yy, cor, alfa, 0.65)
            elif d < 1.2:
                pintar(img, xx, yy, cor, alfa, 0.4)


def trincar(img, r, cx, cy, fume, forca=1.0):
    """O trincado: o miolo esmagado (um ou dois pixels), as linhas tortas saindo dele (5 a 8 no comum; no fume, 3 ou 4 e o craquelado do
    temperado em volta) e, no comum, 1 ou 2 aneis quebrados."""
    c = CORES[fume]
    for dx, dy in ((0, 0), (-1, 0), (0, -1), (-1, -1)):
        if r.random() < 0.6:
            pintar(img, cx + dx, cy + dy, c["trinca"], c["a_trinca"], 0.6)
    if fume:
        craquelado(img, r, cx, cy, c["trinca"], c["a_trinca"])
        n = int(r.integers(3, 5))
    else:
        n = int(r.integers(5, 9))
    for a in angulos_tortos(r, n):
        comprimento = r.uniform(2.5, 5.5) if r.random() < 0.45 else r.uniform(6.5, 14.0)
        linha_torta(img, r, cx, cy, a, comprimento * forca, c["trinca"], c["a_trinca"], saida=r.uniform(0.6, 1.2))
    if not fume:
        aneis(img, r, cx, cy, c["trinca"], c["a_trinca"])


def furar(img, r, cx, cy, fume):
    """O buraco serrilhado: o raio de 2 a 3 px com o serrilhado (a soma de tres ondas de fase sorteada); a beira clara, o vidro partido."""
    c = CORES[fume]
    raio = r.uniform(2.0, 3.0)
    ondas = [(int(r.integers(3, 8)), r.uniform(0, 2 * math.pi), r.uniform(0.15, 0.35)) for _ in range(3)]
    for yy in range(N):
        for xx in range(N):
            dx, dy = xx + 0.5 - cx, yy + 0.5 - cy
            d = math.hypot(dx, dy)
            phi = math.atan2(dy, dx)
            limite = raio + sum(a * math.sin(k * phi + f) for k, f, a in ondas)
            if d < limite:
                img[yy, xx, 3] = 0
            elif d < limite + 1.0 and img[yy, xx, 3] > 0:
                pintar(img, xx, yy, c["beira"], c["a_beira"], 0.9)


def metade(img, r, p, fume):
    """A metade com o ponto caiu (a linha torta perto do meio); os cacos presos no caixilho do lado que caiu; as trincas da quebra."""
    c = CORES[fume]
    vertical = metade_vertical(p)
    menor = metade_cai_no_menor(p)
    # em px da textura, o u do modelo e' 16 - coluna e o v e' 16 - linha: "caiu o u menor" e' caiu a coluna MAIOR
    linha = 8.0
    corte = []
    for t in range(N):
        linha += r.normal(0, 0.55)
        linha = min(10.5, max(5.5, linha))
        corte.append(linha)
    for yy in range(N):
        for xx in range(N):
            ao_longo, atraves = (yy, xx) if vertical else (xx, yy)
            caiu = atraves + 0.5 > corte[ao_longo] if menor else atraves + 0.5 < corte[ao_longo]
            if caiu:
                img[yy, xx, 3] = 0
            elif abs(atraves + 0.5 - corte[ao_longo]) < 1.0:
                pintar(img, xx, yy, c["beira"], c["a_beira"], 0.85)
    cacos(img, r, fume, lados=_lados_da_metade(vertical, menor), fundo=1.6, pontas=0.05)
    # as trincas que saem da quebra para a metade que ficou
    for _ in range(int(r.integers(2, 5))):
        t = r.uniform(2, 14)
        lin = corte[int(t)]
        x, y = (lin, t) if vertical else (t, lin)
        para = (math.pi if menor else 0.0) if vertical else (-math.pi / 2 if menor else math.pi / 2)
        linha_torta(img, r, x, y, para + r.normal(0, 0.6), r.uniform(2.5, 7.0), c["trinca"], c["a_trinca"], galho=False)


def _lados_da_metade(vertical, menor):
    """As bordas da textura do lado que caiu (0 cima, 1 baixo, 2 esquerda, 3 direita): o caixilho que segura os cacos."""
    if vertical:
        return (0, 1, 3) if menor else (0, 1, 2)
    return (1, 2, 3) if menor else (0, 2, 3)


def cacos(img, r, fume, lados=(0, 1, 2, 3), fundo=3.2, pontas=0.09):
    """Os cacos presos no caixilho: em cada borda, a fundura em dente (0 a 'fundo' px, as vezes um caco comprido em ponta), so' onde a
    textura ja' esta' vazia; o caco mais escuro na ponta."""
    c = CORES[fume]
    for lado in lados:
        f = r.uniform(0.3, 1.2)
        ponta = -1
        for t in range(N):
            if ponta < 0 and r.random() < pontas:
                ponta = int(r.integers(2, 4))
                pico = r.uniform(3.0, fundo + 2.5)
            f += r.normal(0, 0.7)
            f = min(fundo, max(0.0, f))
            prof = f if ponta < 0 else pico * (1 - abs(ponta - 1.5) / 2.5)
            ponta = ponta - 1 if ponta >= 0 else -1
            for k in range(int(round(prof))):
                xx, yy = {0: (t, k), 1: (t, N - 1 - k), 2: (k, t), 3: (N - 1 - k, t)}[lado]
                if img[yy, xx, 3] == 0:
                    img[yy, xx, :3] = BASES[fume][yy, xx, :3]
                    img[yy, xx, 3] = BASES[fume][yy, xx, 3]
                    if k == int(round(prof)) - 1:
                        pintar(img, xx, yy, c["beira"], c["a_beira"], 0.8)


def estilhacado(fume, arte):
    """So' os cacos presos nas 4 bordas (3 artes): o vidro todo caiu."""
    r = rng(f"{'fume' if fume else 'comum'}/estilhacado/{arte}")
    img = BASES[fume].copy()
    img[..., 3] = 0
    cacos(img, r, fume, fundo=(3.2, 2.4, 4.0)[arte])
    c = CORES[fume]
    for _ in range(3):
        lado = int(r.integers(0, 4))
        t = r.uniform(1, 15)
        x, y = {0: (t, 0.5), 1: (t, 15.5), 2: (0.5, t), 3: (15.5, t)}[lado]
        para = {0: math.pi / 2, 1: -math.pi / 2, 2: 0.0, 3: math.pi}[lado]
        linha_torta(img, r, x, y, para + r.normal(0, 0.5), r.uniform(1.5, 3.0), c["trinca"], c["a_trinca"], galho=False)
    return img


BASES = {False: base(False), True: base(True)}


def textura(fume, estagio, p):
    nome = f"{'fume' if fume else 'comum'}/{estagio}/{p}"
    r = rng(nome)
    img = BASES[fume].copy()
    if estagio == "inteiro":
        return img
    if estagio == "estilhacado":
        return estilhacado(fume, p)
    cx, cy = centro(p)
    # o ponto um pouco fora da grade (o impacto nunca cai no mesmo pixel em dois desenhos)
    cx += r.uniform(-0.4, 0.4)
    cy += r.uniform(-0.4, 0.4)
    if estagio == "trincado":
        trincar(img, r, cx, cy, fume)
    elif estagio == "furado":
        trincar(img, r, cx, cy, fume, forca=1.1)
        furar(img, r, cx, cy, fume)
    else:
        trincar(img, r, cx, cy, fume, forca=0.7)
        metade(img, r, p, fume)
    return img


def prefixo(fume):
    return "vidraca_fume" if fume else "vidraca"


def nome_da_textura(fume, estagio, p):
    if estagio == "inteiro":
        return f"{prefixo(fume)}_inteiro"
    return f"{prefixo(fume)}_{estagio}_{p}"


def salvar(img, nome):
    os.makedirs(TEXTURAS, exist_ok=True)
    Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEXTURAS, nome + ".png"), optimize=True)


def pontos_do(estagio):
    return [0] if estagio == "inteiro" else range(3) if estagio == "estilhacado" else range(PONTOS)


def texturas():
    feitas = []
    for fume in (False, True):
        for estagio in ESTAGIOS:
            for p in pontos_do(estagio):
                img = textura(fume, estagio, p)
                salvar(img, nome_da_textura(fume, estagio, p))
                feitas.append((fume, estagio, p, img))
        salvar(borda(fume), prefixo(fume) + "_borda")
    return feitas


# ================================================================================================= os JSON
def escrever(pasta, nome, obj):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS.append(nome)


def modelos():
    pasta = os.path.join(ASSETS, "models", "block")
    # a placa: 16 x 16 x 2 no meio do bloco; a face de tras espelhada; as bordas com o cullface
    escrever(pasta, "vidraca_placa", {"ambientocclusion": False, "elements": [{
        "from": [0, 0, 7], "to": [16, 16, 9], "faces": {
            "north": {"uv": [0, 0, 16, 16], "texture": "#vidro"},
            "south": {"uv": [16, 0, 0, 16], "texture": "#vidro"},
            "east": {"uv": [7, 0, 9, 16], "texture": "#borda", "cullface": "east"},
            "west": {"uv": [7, 0, 9, 16], "texture": "#borda", "cullface": "west"},
            "up": {"uv": [0, 7, 16, 9], "texture": "#borda", "cullface": "up"},
            "down": {"uv": [0, 7, 16, 9], "texture": "#borda", "cullface": "down"}}}]})
    for fume in (False, True):
        bloco = prefixo(fume)
        variantes = {}
        for estagio in ESTAGIOS:
            for p in range(PONTOS):
                arte = 0 if estagio == "inteiro" else p % 3 if estagio == "estilhacado" else p
                nome = nome_da_textura(fume, estagio, arte)
                if estagio == "inteiro" and p == 0 or estagio == "estilhacado" and p < 3 or estagio not in ("inteiro", "estilhacado"):
                    escrever(pasta, nome, {"parent": NS + "block/vidraca_placa", "textures": {
                        "vidro": NS + "block/" + nome, "borda": NS + "block/" + bloco + "_borda",
                        "particle": NS + "block/" + nome_da_textura(fume, "inteiro", 0)}})
                for eixo in ("x", "z"):
                    v = {"model": NS + "block/" + nome}
                    if eixo == "z":
                        v["y"] = 90
                    variantes[f"axis={eixo},estagio={estagio},ponto={p}"] = v
        escrever(os.path.join(ASSETS, "blockstates"), bloco, {"variants": variantes})
        escrever(os.path.join(ASSETS, "models", "item"), bloco, {"parent": "minecraft:item/generated",
                                                                 "textures": {"layer0": NS + "block/" + nome_da_textura(fume, "inteiro", 0)}})
        escrever(LOOT, bloco, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{
            "type": "minecraft:item", "name": NS + bloco, "conditions": [
                {"condition": "minecraft:match_tool", "predicate": {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}},
                {"condition": "minecraft:block_state_property", "block": NS + bloco, "properties": {"estagio": "inteiro"}}]}]}]})


def nomes():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, n in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, n[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")


def conferir(feitas):
    erros = []
    for bloco in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", bloco + ".json"), encoding="utf-8"))
        if len(bs["variants"]) != 2 * len(ESTAGIOS) * PONTOS:
            erros.append(f"{bloco}: {len(bs['variants'])} estados, esperava {2 * len(ESTAGIOS) * PONTOS}")
        for v in bs["variants"].values():
            nome = v["model"].split("/")[-1]
            caminho = os.path.join(ASSETS, "models", "block", nome + ".json")
            if not os.path.exists(caminho):
                erros.append(f"{bloco}: falta o modelo {nome}")
                continue
            for t in json.load(open(caminho, encoding="utf-8"))["textures"].values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append(f"{nome}: falta a textura {t}")
    for fume, estagio, p, img in feitas:
        alfa = img[..., 3] > 0
        if estagio == "inteiro" and not alfa.all():
            erros.append(f"o inteiro com furo ({fume})")
        if estagio == "furado":
            cx, cy = centro(p)
            if alfa[int(cy) - 1:int(cy) + 1, int(cx) - 1:int(cx) + 1].all():
                erros.append(f"o furado {p} ({fume}) sem o buraco no ponto")
        if estagio == "metade" and not 0.3 < alfa.mean() < 0.75:
            erros.append(f"a metade {p} ({fume}) com {alfa.mean():.2f} de vidro")
        if estagio == "estilhacado" and not 0.05 < alfa.mean() < 0.5:
            erros.append(f"o estilhacado {p} ({fume}) com {alfa.mean():.2f} de vidro")
    if erros:
        raise SystemExit("\n".join(sorted(set(erros))[:30]))
    print(f"ok: {len(NOMES)} blocos, {len(feitas)} texturas (+2 bordas), {len(ESCRITOS)} arquivos JSON")


def previa(feitas, destino):
    """Cada textura ampliada 10x sobre o tijolo (para ver o furo, a metade e os cacos), em fileiras: o comum, depois o fume; um estagio
    por fileira, os pontos na ordem."""
    escala, folga = 10, 6
    fileiras = [(f, e) for f in (False, True) for e in ESTAGIOS]
    lado = N * escala
    folha = Image.new("RGB", (PONTOS * (lado + folga) + folga, len(fileiras) * (lado + folga) + folga), (40, 40, 40))
    tijolo = np.zeros((N, N, 3))
    for yy in range(N):
        for xx in range(N):
            junta = yy % 4 == 3 or (xx + (4 if (yy // 4) % 2 else 0)) % 8 == 7
            tijolo[yy, xx] = (150, 146, 140) if junta else (128, 64, 48)
    for fi, (fume, estagio) in enumerate(fileiras):
        for fume_, estagio_, p, img in feitas:
            if fume_ != fume or estagio_ != estagio:
                continue
            a = img[..., 3:] / 255.0
            rgb = img[..., :3] * a + tijolo * (1 - a)
            quadro = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB").resize((lado, lado), Image.NEAREST)
            folha.paste(quadro, (folga + p * (lado + folga), folga + fi * (lado + folga)))
    folha.save(destino)
    return destino


if __name__ == "__main__":
    feitas = texturas()
    modelos()
    nomes()
    if "--previa" in sys.argv:
        destino = os.path.join(os.environ.get("TEMP", RAIZ), "devilsden_previa_vidraca.png")
        print(f"  previa: {previa(feitas, destino)}")
    conferir(feitas)
