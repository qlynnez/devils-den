# -*- coding: utf-8 -*-
"""GERA os carros abandonados (M4): o modelo de cada tipo no formato do Blockbench (.bbmodel) e as
texturas, por codigo.

O pedido do dono (03/10/2026): "carros enferrujados e abandonados no meio da estrada". A memoria
arte-texturas-e-modelos: "modelos complexos (carros, postes) passam pelo Blockbench" -> o modelo sai
num .bbmodel que o dono pode abrir no Blockbench; o jogo le o mesmo arquivo (ModelosDosCarros).

*** AS CONVENCOES (o jogo depende delas) ***

- Coordenadas em pixels (1/16 de bloco), Y para cima, a FRENTE do carro para -Z (norte), a direita do
  carro para +X. O chao e' y = 0; o meio do carro, x = 0 e z = 0.
- Cada cubo tem o "uv_offset", a caixa de UV de entidade do Blockbench (e do jogo, que monta o modelo
  como os mobs, com X e Y invertidos e desenhado de cabeca para baixo): a face de cima em (u+d, v), a
  de baixo em (u+d+w, v), a direita do carro (+X, leste) em (u, v+d), a frente (-Z) em (u+d, v+d), a
  esquerda (-X, oeste) em (u+d+w, v+d) e a de tras (+Z) em (u+2d+w, v+d). O alto de cada regiao e' o
  alto da face.
- Os grupos: "carro" (a raiz), "porta_esquerda", "porta_direita", "porta_malas", "rodas" e "aros" (a
  roda sem o pneu); o "origin" de cada grupo e' o pivo (a dobradica da porta).
- As texturas, por tipo (256 de largura; a altura, a que couber): <tipo>_pintura.png (cinza claro, o jogo tinge com a cor do carro;
  transparente onde nao e' pintura), <tipo>_detalhes_<vidro>.png (vidro, pneu, farol, interior...;
  transparente onde e' so' pintura) com os vidros inteiro, trincado e sem, e
  <tipo>_ferrugem_<1..3>.png (manchas por cima da pintura).
- Arte NOSSA, do zero: nada copiado da Mojang.

    python lab/gera_carros.py            escreve os .bbmodel e as texturas no mod
    python lab/gera_carros.py --previa   tambem salva uma previa (as texturas lado a lado) no scratchpad
"""
import base64
import io
import json
import os
import sys
import uuid
import zlib

import numpy as np
from PIL import Image

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(RAIZ, "mods", "carros", "src", "main", "resources", "assets", "devilsden_carros")
MODELOS = os.path.join(ASSETS, "models", "carro")
TEXTURAS = os.path.join(ASSETS, "textures", "carro")
LADO = 256          # a textura de cada tipo (a lataria sozinha pede 158 de largura)
VIDROS = ("inteiro", "trincado", "sem")

# ------------------------------------------------------------------------------------- a geometria


class Modelo:
    """Os cubos de um carro: cada um com o grupo, o 'de' e o 'ate' (pixels) e o material de cada face."""

    def __init__(self, nome):
        self.nome = nome
        self.cubos = []
        self.grupos = {"carro": (0, 0, 0)}

    def grupo(self, nome, pivo):
        self.grupos[nome] = pivo

    def cubo(self, nome, de, ate, material="pintura", faces=None, grupo="carro"):
        """'material' vale para todas as faces; 'faces' troca o de algumas (n, s, l, o, c, b: norte, sul,
        leste (+X), oeste (-X), cima, baixo)."""
        m = {f: material for f in "nslocb"}
        if faces:
            m.update(faces)
        self.cubos.append({"nome": nome, "de": list(de), "ate": list(ate), "faces": m, "grupo": grupo})


def rodas(m, x_meio, zf, zr, raio=4, largura=4):
    """As quatro rodas: x_meio e' o meio da roda (a direita, +X), zf e zr os eixos. E os AROS, a roda sem o
    pneu (1,5 pixel menor de raio, no mesmo eixo): o jogo mostra um grupo ou o outro, e o carro sem pneu
    desce 1,5 pixel (Carro.baixar). No Blockbench, os aros ficam escondidos (e dentro dos pneus)."""
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0))
    cortar_arcos(m, x_meio, (zf, zr), raio)
    r = raio - 1.5
    for lado, x in (("e", -x_meio), ("d", x_meio)):
        fora = -1 if lado == "e" else 1
        for eixo, z in (("f", zf), ("t", zr)):
            m.cubo(f"roda_{eixo}{lado}", (x - largura / 2, 0, z - raio), (x + largura / 2, 2 * raio, z + raio), "pneu",
                   faces={"l": "roda", "o": "roda"}, grupo="rodas")
            # o aro, encostado do lado de fora (onde a roda aparece, no arco)
            xa = x + fora * 0.5
            m.cubo(f"aro_{eixo}{lado}", (xa - 1.5, raio - r, z - r), (xa + 1.5, raio + r, z + r), "aro",
                   faces={"l": "aro_lado", "o": "aro_lado"}, grupo="aros")
            # a caixa de roda, escura, dentro do arco (o carro sem a roda mostra o buraco)
            xc = x_meio + 1.05
            m.cubo(f"caixa_de_roda_{eixo}{lado}", (-xc if lado == "e" else xc - 1, 3, z - raio - 1),
                   (-xc + 1 if lado == "e" else xc, 2 * raio + 1, z + raio + 1), "chassi")


def cortar_arcos(m, x_meio, eixos, raio):
    """Os ARCOS das rodas (⛑ 06/10/2026, rodada m4a-retoques: a lateral cobria a roda inteira, e o aro
    nem aparecia): cada painel do lado (o para-lama, a porta, a traseira) que passa por cima de uma roda
    é cortado em volta dela, até 1 pixel acima do pneu."""
    topo = 2 * raio + 1
    arcos = [(z - raio - 1, z + raio + 1) for z in eixos]
    novos = []
    for c in m.cubos:
        de, ate = c["de"], c["ate"]
        do_lado = ate[0] - de[0] <= 1 and (de[0] <= -(x_meio + 1) or ate[0] >= x_meio + 1)
        pedacos = [c]
        if do_lado and de[1] < topo:
            for z0, z1 in arcos:
                proximos = []
                for p in pedacos:
                    a, b = p["de"], p["ate"]
                    if b[2] <= z0 or a[2] >= z1 or a[1] >= topo:
                        proximos.append(p)
                        continue
                    partes = []
                    if a[2] < z0:
                        partes.append(((a[0], a[1], a[2]), (b[0], b[1], z0)))
                    if b[2] > z1:
                        partes.append(((a[0], a[1], z1), (b[0], b[1], b[2])))
                    if b[1] > topo:
                        partes.append(((a[0], topo, max(a[2], z0)), (b[0], b[1], min(b[2], z1))))
                    for de2, ate2 in partes:
                        proximos.append({"nome": p["nome"], "de": list(de2), "ate": list(ate2), "faces": dict(p["faces"]), "grupo": p["grupo"]})
                pedacos = proximos
        novos.extend(pedacos)
    # os nomes, únicos (o uuid do Blockbench sai do nome)
    vistos = {}
    for c in novos:
        n = vistos.get(c["nome"], 0)
        vistos[c["nome"]] = n + 1
        if n:
            c["nome"] = f"{c['nome']}_{n}"
    m.cubos = novos


def cabine(m, z0, z1, x_meio, y0, y1, colunas, vidro_tras=True, vidro_frente=True, laterais=None):
    """A cabine oca: o teto, as colunas e os vidros (planos), com o banco dentro."""
    m.cubo("teto", (-x_meio + 1, y1 - 1, z0 + 1), (x_meio - 1, y1, z1 - 1), faces={"b": "interior"})
    for i, z in enumerate(colunas):
        for lado, x in (("e", -x_meio), ("d", x_meio - 1)):
            m.cubo(f"coluna_{i}{lado}", (x, y0, z), (x + 1, y1 - 1, z + 1))
    if vidro_frente:
        m.cubo("para_brisa", (-x_meio + 1, y0, z0 + 0.5), (x_meio - 1, y1 - 1, z0 + 0.5), "vidro")
    if vidro_tras:
        m.cubo("vidro_traseiro", (-x_meio + 1, y0, z1 - 0.5), (x_meio - 1, y1 - 1, z1 - 0.5), "vidro")
    for (za, zb, grupo_e, grupo_d) in (laterais or []):
        m.cubo(f"vidro_e_{za}", (-x_meio + 0.5, y0, za), (-x_meio + 0.5, y1 - 1, zb), "vidro", grupo=grupo_e)
        m.cubo(f"vidro_d_{za}", (x_meio - 0.5, y0, za), (x_meio - 0.5, y1 - 1, zb), "vidro", grupo=grupo_d)


def bancos(m, y, z_frente, z_tras, x_meio):
    m.cubo("banco_e", (-x_meio + 3, y, z_frente), (-2, y + 5, z_frente + 5), "interior")
    m.cubo("encosto_e", (-x_meio + 3, y + 5, z_frente + 4), (-2, y + 10, z_frente + 6), "interior")
    m.cubo("banco_d", (2, y, z_frente), (x_meio - 3, y + 5, z_frente + 5), "interior")
    m.cubo("encosto_d", (2, y + 5, z_frente + 4), (x_meio - 3, y + 10, z_frente + 6), "interior")
    m.cubo("painel", (-x_meio + 2, y + 3, z_frente - 6), (x_meio - 2, y + 6, z_frente - 3), "interior")
    if z_tras is not None:
        m.cubo("banco_tras", (-x_meio + 3, y, z_tras), (x_meio - 3, y + 4, z_tras + 5), "interior")
        m.cubo("encosto_tras", (-x_meio + 3, y + 4, z_tras + 4), (x_meio - 3, y + 9, z_tras + 6), "interior")


def lateral(m, z0, z1, x_meio, y0, y1, nome, grupo="carro"):
    """Um painel do lado (a porta ou o para-lama), 1 pixel de grossura, nos dois lados."""
    for lado, x, interno in (("e", -x_meio, "l"), ("d", x_meio - 1, "o")):
        g = grupo.replace("LADO", "esquerda" if lado == "e" else "direita")
        m.cubo(f"{nome}_{lado}", (x, y0, z0), (x + 1, y1, z1), faces={interno: "interior"}, grupo=g)


def hatch():
    m = Modelo("hatch")
    meio = 14
    m.cubo("lataria", (-meio + 1, 3, -28), (meio - 1, 13, 25), faces={"n": "frente", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -29), (meio, 6, -28), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 28), (meio, 6, 29), "plastico")
    lateral(m, -28, -7, meio, 3, 13, "para_lama")
    m.grupo("porta_esquerda", (-meio, 8, -7))
    m.grupo("porta_direita", (meio, 8, -7))
    lateral(m, -7, 8, meio, 3, 13, "porta", grupo="porta_LADO")
    lateral(m, 8, 28, meio, 3, 13, "traseira")
    cabine(m, -9, 25, meio, 13, 23, colunas=(-9, 7, 24), vidro_tras=False,
           laterais=[(-7, 7, "porta_esquerda", "porta_direita"), (8, 24, "carro", "carro")])
    bancos(m, 13, 0, 13, meio)
    # a tampa traseira (vidro e porta), presa no alto do teto
    m.grupo("porta_malas", (0, 22, 25))
    m.cubo("tampa_vidro", (-meio + 1, 13, 25), (meio - 1, 22, 25), "vidro", grupo="porta_malas")
    m.cubo("tampa", (-meio + 1, 3, 25), (meio - 1, 13, 28), faces={"s": "traseira", "n": "interior", "b": "chassi"},
           grupo="porta_malas")
    rodas(m, meio - 2, -18, 17)
    return m


def seda():
    m = Modelo("seda")
    meio = 14
    m.cubo("lataria", (-meio + 1, 3, -33), (meio - 1, 13, 33), faces={"n": "frente", "s": "traseira", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -34), (meio, 6, -33), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 33), (meio, 6, 34), "plastico")
    lateral(m, -33, -9, meio, 3, 13, "para_lama")
    m.grupo("porta_esquerda", (-meio, 8, -9))
    m.grupo("porta_direita", (meio, 8, -9))
    lateral(m, -9, 5, meio, 3, 13, "porta", grupo="porta_LADO")
    lateral(m, 5, 18, meio, 3, 13, "porta_tras")
    lateral(m, 18, 33, meio, 3, 13, "traseira")
    cabine(m, -11, 18, meio, 13, 23, colunas=(-11, 5, 17),
           laterais=[(-9, 5, "porta_esquerda", "porta_direita"), (5, 17, "carro", "carro")])
    bancos(m, 13, -3, 9, meio)
    # a tampa do porta-malas, presa na frente dela
    m.grupo("porta_malas", (0, 14, 19))
    m.cubo("tampa", (-meio + 1, 13, 19), (meio - 1, 14, 33), faces={"b": "interior"}, grupo="porta_malas")
    rodas(m, meio - 2, -22, 22)
    return m


def picape():
    m = Modelo("picape")
    meio = 15
    m.cubo("lataria", (-meio + 1, 3, -36), (meio - 1, 13, 35), faces={"n": "frente", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -37), (meio, 6, -36), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 36), (meio, 6, 37), "plastico")
    lateral(m, -36, -12, meio, 3, 13, "para_lama")
    m.grupo("porta_esquerda", (-meio, 8, -12))
    m.grupo("porta_direita", (meio, 8, -12))
    lateral(m, -12, 4, meio, 3, 13, "porta", grupo="porta_LADO")
    lateral(m, 4, 36, meio, 3, 13, "traseira")
    cabine(m, -14, 6, meio, 13, 24, colunas=(-14, 4),
           laterais=[(-12, 4, "porta_esquerda", "porta_direita")])
    bancos(m, 13, -6, None, meio)
    # a cacamba: as paredes e a tampa, presa embaixo
    for lado, x in (("e", -meio), ("d", meio - 1)):
        m.cubo(f"cacamba_{lado}", (x, 13, 7), (x + 1, 18, 35), faces={"l" if lado == "e" else "o": "interior"})
    m.cubo("cacamba_frente", (-meio + 1, 13, 7), (meio - 1, 18, 8), faces={"s": "interior"})
    m.grupo("porta_malas", (0, 13, 35))
    m.cubo("tampa", (-meio + 1, 13, 35), (meio - 1, 18, 36), faces={"n": "interior", "s": "traseira"}, grupo="porta_malas")
    rodas(m, meio - 2, -24, 23, raio=5)
    return m


def van():
    m = Modelo("van")
    meio = 15
    m.cubo("lataria", (-meio + 1, 3, -33), (meio - 1, 12, 33), faces={"n": "frente", "b": "chassi"})
    m.cubo("para_choque_f", (-meio, 3, -34), (meio, 6, -33), "plastico")
    m.cubo("para_choque_t", (-meio, 3, 33), (meio, 6, 34), "plastico")
    lateral(m, -33, -26, meio, 3, 12, "para_lama")
    m.grupo("porta_esquerda", (-meio, 12, -26))
    m.grupo("porta_direita", (meio, 12, -26))
    lateral(m, -26, -12, meio, 3, 15, "porta", grupo="porta_LADO")
    lateral(m, -26, -12, meio, 26, 27, "porta_alto", grupo="porta_LADO")
    for lado, x in (("e", -meio), ("d", meio - 1)):
        g = "porta_esquerda" if lado == "e" else "porta_direita"
        m.cubo(f"porta_coluna_{lado}", (x, 15, -13), (x + 1, 26, -12), grupo=g)
    # o corpo alto: a frente com o para-brisa, o teto, as laterais de carga (sem janela) e o vidro da porta
    m.cubo("teto", (-meio + 1, 28, -28), (meio - 1, 30, 32), faces={"b": "interior"})
    m.cubo("para_brisa", (-meio + 1, 12, -28), (meio - 1, 28, -28), "vidro")
    for lado, x in (("e", -meio), ("d", meio - 1)):
        m.cubo(f"coluna_a_{lado}", (x, 12, -28), (x + 1, 28, -26))
        m.cubo(f"carga_{lado}", (x, 3, -12), (x + 1, 28, 32), faces={"l" if lado == "e" else "o": "interior"})
        m.cubo(f"acima_porta_{lado}", (x, 27, -26), (x + 1, 28, -12))
    m.cubo("vidro_porta_e", (-meio + 0.5, 15, -26), (-meio + 0.5, 26, -13), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, 15, -26), (meio - 0.5, 26, -13), "vidro", grupo="porta_direita")
    m.cubo("divisoria", (-meio + 1, 12, -10), (meio - 1, 28, -9), "interior")
    bancos(m, 12, -18, None, meio)
    # as portas de tras (uma peca so', presa no alto)
    m.grupo("porta_malas", (0, 28, 32))
    m.cubo("tampa", (-meio + 1, 3, 32), (meio - 1, 28, 33), faces={"n": "interior", "s": "traseira_alta"}, grupo="porta_malas")
    rodas(m, meio - 2, -21, 21, raio=5)
    return m


TIPOS = {"hatch": hatch, "seda": seda, "picape": picape, "van": van}

# ---------------------------------------------------------------------------------- as caixas de UV


def tamanho(c):
    return [abs(c["ate"][i] - c["de"][i]) for i in range(3)]


def empacotar(m):
    """Arruma a caixa de UV de cada cubo na textura de LADO de largura (prateleiras, os mais altos
    primeiro); a altura da textura e' a potencia de 2 que couber (a van pede 512)."""
    caixas = []
    for c in m.cubos:
        w, h, d = (int(round(v)) for v in tamanho(c))
        caixas.append((c, 2 * (d + w), d + h))
    caixas.sort(key=lambda x: -x[2])
    x = y = altura = 0
    for c, largura, alt in caixas:
        if x + largura > LADO:
            x, y, altura = 0, y + altura, 0
        c["uv"] = [x, y]
        x += largura
        altura = max(altura, alt)
    usado = y + altura
    m.altura_textura = LADO
    while m.altura_textura < usado:
        m.altura_textura *= 2


def regioes(c):
    """As regioes de cada face na textura (a caixa de UV de entidade): face -> (u0, v0, u1, v1)."""
    w, h, d = (int(round(v)) for v in tamanho(c))
    u, v = c["uv"]
    return {
        "c": (u + d, v, u + d + w, v + d),
        "b": (u + d + w, v, u + d + 2 * w, v + d),
        "l": (u, v + d, u + d, v + d + h),
        "n": (u + d, v + d, u + d + w, v + d + h),
        "o": (u + d + w, v + d, u + 2 * d + w, v + d + h),
        "s": (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h),
    }

# ------------------------------------------------------------------------------------ as texturas


def ruido(semente, forma, escala=4):
    """Um ruido suave 0..1 (blocos de 'escala' pixels interpolados)."""
    r = np.random.default_rng(semente)
    gh, gw = forma[0] // escala + 2, forma[1] // escala + 2
    g = r.random((gh, gw))
    ys = np.arange(forma[0]) / escala
    xs = np.arange(forma[1]) / escala
    y0 = ys.astype(int)
    x0 = xs.astype(int)
    fy = (ys - y0)[:, None]
    fx = (xs - x0)[None, :]
    a = g[y0][:, x0] * (1 - fx) + g[y0][:, x0 + 1] * fx
    b = g[y0 + 1][:, x0] * (1 - fx) + g[y0 + 1][:, x0 + 1] * fx
    return a * (1 - fy) + b * fy


# a ferrugem: do laranja (onde começa) ao marrom-escuro (onde comeu mais)
FERRUGEM_CLARA = np.array([156, 84, 36], float)
FERRUGEM_ESCURA = np.array([78, 40, 22], float)


def propensao(face, h, w, rng):
    """Onde a lataria enferruja primeiro (0..1): embaixo das laterais, nas bordas, e em placas no capô e no teto."""
    grossa = ruido(int(rng.integers(1 << 30)), (h, w), escala=7)
    fina = ruido(int(rng.integers(1 << 30)), (h, w), escala=2)
    p = 0.62 * grossa + 0.38 * fina
    yy, xx = np.mgrid[0:h, 0:w]
    if face in ("l", "n", "o", "s"):
        # a face de pé: a parte de baixo (a saia, o pé da porta) enferruja antes
        p = p + 0.30 * ((yy + 0.5) / h) ** 2
    elif face == "c":
        # o teto e o capô: o sol e a chuva descascam a pintura (de cima, o carro tem de parecer enferrujado)
        p = p + 0.06
    borda = np.minimum(np.minimum(xx, w - 1 - xx), np.minimum(yy, h - 1 - yy))
    p = p + 0.12 * (borda < 1) + 0.05 * (borda < 2)
    return p


def pintar_face(base, det, ferr, reg, material, vidro, rng, face="n"):
    u0, v0, u1, v1 = reg
    if u1 <= u0 or v1 <= v0:
        return
    w, h = u1 - u0, v1 - v0
    if material in ("pintura", "frente", "traseira", "traseira_alta"):
        # o cinza que o jogo tinge com a cor do carro: desbotado em manchas largas (mais no que pega sol)
        desbote = ruido(int(rng.integers(1 << 30)), (h, w), escala=6)
        tom = 0.84 + 0.06 * (rng.random((h, w)) - 0.5) + 0.10 * (desbote - 0.5) + (0.05 if face == "c" else 0)
        if face in ("l", "n", "o", "s"):
            # a sujeira (poeira e lama secas) que escurece a parte de baixo das laterais, em qualquer cor
            sujeira = ruido(int(rng.integers(1 << 30)), (h, w), escala=3)
            tom = tom - 0.16 * ((np.arange(h)[:, None] + 0.5) / h) ** 1.5 * (0.4 + sujeira)
        cinza = np.clip(tom, 0, 1)
        base[v0:v1, u0:u1, :3] = (cinza[..., None] * 255).astype(np.uint8)
        base[v0:v1, u0:u1, 3] = 255
        # a junta da lataria nas bordas da face
        if w > 2 and h > 2:
            base[v0:v1, u0, :3] = (base[v0:v1, u0, :3] * 0.8).astype(np.uint8)
            base[v0, u0:u1, :3] = (base[v0, u0:u1, :3] * 0.85).astype(np.uint8)
        p = propensao(face, h, w, rng)
        escorridos = []
        if face in ("l", "n", "o", "s") and h >= 5:
            # os escorridos: a ferrugem que a chuva levou para baixo, a partir de um ponto enferrujado
            for _ in range(max(1, w // 9)):
                escorridos.append((int(rng.integers(w)), int(rng.integers(max(1, h // 2))), int(rng.integers(3, max(4, h - 1)))))
        for k, ferrugem in enumerate(ferr):
            limite = (0.80, 0.69, 0.57)[k]
            alvo = p > limite
            fundo = np.clip((p - limite) / 0.25, 0, 1)[..., None]
            cor = FERRUGEM_CLARA * (1 - fundo) + FERRUGEM_ESCURA * fundo + (rng.random((h, w, 1)) * 24 - 12)
            if k >= 1:
                for ex, ey, comprimento in escorridos[: len(escorridos) * k // 2 + 1]:
                    for y in range(ey, min(h, ey + comprimento)):
                        alvo[y, ex] = True
                        cor[y, ex] = FERRUGEM_CLARA * 0.85
            ferrugem[v0:v1, u0:u1, :3][alvo] = np.clip(cor, 0, 255).astype(np.uint8)[alvo]
            ferrugem[v0:v1, u0:u1, 3][alvo] = 255
        if material == "frente" and w >= 12 and h >= 6:
            # a grade no meio e os farois dos lados (a face da frente: da esquerda do carro para a direita)
            g0, g1 = u0 + w // 3, u1 - w // 3
            det[v0 + 2:v1 - 2, g0:g1, :3] = 40
            det[v0 + 2:v1 - 2:2, g0:g1, :3] = 70
            det[v0 + 2:v1 - 2, g0:g1, 3] = 255
            for fx in (u0 + 2, u1 - 2 - max(3, w // 6)):
                det[v1 - 6:v1 - 3, fx:fx + max(3, w // 6), :3] = (208, 206, 170)
                det[v1 - 6:v1 - 3, fx:fx + max(3, w // 6), 3] = 255
        if material in ("traseira", "traseira_alta") and w >= 12 and h >= 6:
            alto = v0 + 2 if material == "traseira_alta" else v1 - 6
            for fx in (u0 + 1, u1 - 1 - max(3, w // 7)):
                det[alto:alto + 3, fx:fx + max(3, w // 7), :3] = (120, 24, 22)
                det[alto:alto + 3, fx:fx + max(3, w // 7), 3] = 255
            # a placa, sem nada escrito
            pm = (u0 + u1) // 2
            det[v1 - 5:v1 - 2, pm - 4:pm + 4, :3] = (200, 196, 180)
            det[v1 - 5:v1 - 2, pm - 4:pm + 4, 3] = 255
        return
    cores = {
        "plastico": (52, 50, 48), "interior": (58, 50, 44), "chassi": (26, 24, 22), "pneu": (30, 30, 32),
        "roda": (30, 30, 32),
    }
    if material == "vidro":
        if vidro == "sem":
            return
        vid = np.zeros((h, w, 4), np.uint8)
        vid[..., :3] = (42, 52, 58)
        vid[..., 3] = 255
        # o reflexo em diagonal
        for i in range(-h, w, 7):
            for j in range(h):
                x = i + j
                if 0 <= x < w:
                    vid[h - 1 - j, x, :3] = (78, 92, 100)
        if vidro == "trincado":
            # ⛑ 06/10/2026 — com muitos pontos de impacto e as linhas claras, o vidro parecia camuflagem
            # (rodada m4a-carros): agora 1 ou 2 por vidro, as linhas finas e acinzentadas
            for _ in range(1 + w * h // 160):
                cx, cy = int(rng.integers(w)), int(rng.integers(h))
                vid[cy, cx, :3] = (150, 160, 164)
                for _ in range(5):
                    ang = rng.random() * 6.283
                    for t in range(1, 1 + int(rng.integers(2, 6))):
                        x = int(round(cx + np.cos(ang) * t))
                        y = int(round(cy + np.sin(ang) * t))
                        if 0 <= x < w and 0 <= y < h:
                            vid[y, x, :3] = (118, 128, 132)
        det[v0:v1, u0:u1] = vid
        return
    if material in ("aro", "aro_lado"):
        # o aro sem o pneu: aço enferrujado; de lado, o disco com o cubo escuro no meio (os cantos vazados)
        aco = np.clip(np.array((96, 84, 72), float) + (rng.random((h, w, 1)) - 0.5) * 22, 0, 255)
        mancha = ruido(int(rng.integers(1 << 30)), (h, w), escala=2) > 0.6
        aco[mancha] = np.array((112, 60, 30), float) + (rng.random((int(mancha.sum()), 3)) - 0.5) * 16
        alfa = np.full((h, w), 255, np.uint8)
        if material == "aro_lado":
            cy, cx = h / 2 - 0.5, w / 2 - 0.5
            yy, xx = np.mgrid[0:h, 0:w]
            d2 = (yy - cy) ** 2 + (xx - cx) ** 2
            alfa[d2 > (min(w, h) / 2) ** 2 + 0.5] = 0
            aco[d2 <= (min(w, h) * 0.18) ** 2 + 0.3] = (44, 40, 36)
        det[v0:v1, u0:u1, :3] = np.clip(aco, 0, 255).astype(np.uint8)
        det[v0:v1, u0:u1, 3] = alfa
        return
    cor = np.array(cores.get(material, (90, 90, 90)), float)
    bloco = np.clip(cor + (rng.random((h, w, 1)) - 0.5) * 14, 0, 255).astype(np.uint8)
    det[v0:v1, u0:u1, :3] = bloco
    det[v0:v1, u0:u1, 3] = 255
    if material == "roda" and w >= 4 and h >= 4:
        # o aro no meio do pneu
        cy, cx = h / 2 - 0.5, w / 2 - 0.5
        yy, xx = np.mgrid[0:h, 0:w]
        aro = (yy - cy) ** 2 + (xx - cx) ** 2 <= (min(w, h) * 0.3) ** 2
        det[v0:v1, u0:u1, :3][aro] = (112, 110, 104)
    if material == "pneu" and h >= 2:
        det[v0:v1:2, u0:u1, :3] = (22, 22, 24)


def texturas(m):
    """A pintura, os detalhes (um por vidro) e a ferrugem (3 graus) do modelo."""
    rng = np.random.default_rng(zlib.crc32(m.nome.encode("utf-8")))
    forma = (m.altura_textura, LADO, 4)
    base = np.zeros(forma, np.uint8)
    ferr = [np.zeros(forma, np.uint8) for _ in range(3)]
    det = {vid: np.zeros(forma, np.uint8) for vid in VIDROS}
    for c in m.cubos:
        reg = regioes(c)
        for face, material in c["faces"].items():
            semente = int(rng.integers(1 << 30))
            for vid in VIDROS:
                r = np.random.default_rng(semente)
                pintar_face(base if vid == "inteiro" else np.zeros_like(base), det[vid],
                            ferr if vid == "inteiro" else [np.zeros_like(base)] * 3, reg[face], material, vid, r, face)
    # a ferrugem de cada grau tem a do grau de baixo
    for k in (1, 2):
        menor = ferr[k - 1][..., 3] > 0
        ferr[k][menor] = ferr[k - 1][menor]
    return base, det, ferr

# ------------------------------------------------------------------------------------- o .bbmodel


def bbmodel(m, previa_png):
    elementos = []
    ids = {}
    for c in m.cubos:
        ident = str(uuid.uuid5(uuid.NAMESPACE_URL, m.nome + "/" + c["nome"]))
        ids[c["nome"]] = ident
        nomes_face = {"n": "north", "s": "south", "l": "east", "o": "west", "c": "up", "b": "down"}
        reg = regioes(c)
        faces = {nome: {"uv": list(reg[f]), "texture": 0} for f, nome in nomes_face.items()}
        elementos.append({
            "name": c["nome"], "box_uv": True, "rescale": False, "locked": False, "render_order": "default",
            "allow_mirror_modeling": True, "from": c["de"], "to": c["ate"], "autouv": 0, "color": 0,
            "origin": list(m.grupos[c["grupo"]]), "uv_offset": c["uv"], "faces": faces, "type": "cube", "uuid": ident,
        })
    filhos = {g: [] for g in m.grupos}
    for c in m.cubos:
        filhos[c["grupo"]].append(ids[c["nome"]])

    def grupo(nome, filhos_extra=()):
        return {"name": nome, "origin": list(m.grupos[nome]), "color": 0, "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, m.nome + "#" + nome)),
                "export": True, "mirror_uv": False, "isOpen": True, "locked": False, "visibility": nome != "aros", "autouv": 0,
                "children": filhos[nome] + list(filhos_extra)}

    sub = [grupo(g) for g in m.grupos if g != "carro"]
    return {
        "meta": {"format_version": "4.5", "model_format": "modded_entity", "box_uv": True},
        "name": m.nome, "model_identifier": m.nome, "modded_entity_version": "1.17", "visible_box": [4, 2, 0],
        "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
        "resolution": {"width": LADO, "height": m.altura_textura},
        "elements": elementos,
        "outliner": [grupo("carro", sub)],
        "textures": [{
            "path": "", "name": m.nome + "_previa.png", "folder": "", "namespace": "", "id": "0", "width": LADO,
            "height": m.altura_textura, "uv_width": LADO, "uv_height": m.altura_textura, "particle": False, "render_mode": "default", "visible": True, "mode": "bitmap",
            "saved": True, "uuid": str(uuid.uuid5(uuid.NAMESPACE_URL, m.nome + "@textura")),
            "source": "data:image/png;base64," + base64.b64encode(previa_png).decode("ascii"),
        }],
    }


def salvar(arr, caminho):
    Image.fromarray(arr, "RGBA").save(caminho, optimize=True)


def main():
    os.makedirs(MODELOS, exist_ok=True)
    os.makedirs(TEXTURAS, exist_ok=True)
    previas = []
    for nome, fazer in TIPOS.items():
        m = fazer()
        empacotar(m)
        base, det, ferr = texturas(m)
        salvar(base, os.path.join(TEXTURAS, f"{nome}_pintura.png"))
        for vid in VIDROS:
            salvar(det[vid], os.path.join(TEXTURAS, f"{nome}_detalhes_{vid}.png"))
        for k in range(3):
            salvar(ferr[k], os.path.join(TEXTURAS, f"{nome}_ferrugem_{k + 1}.png"))
        # a previa do Blockbench: a pintura num vermelho desbotado, os detalhes e a ferrugem media
        previa = base.astype(float)
        previa[..., :3] *= np.array([0.62, 0.30, 0.26])
        for camada in (det["inteiro"], ferr[1]):
            a = camada[..., 3:4] / 255.0
            previa[..., :3] = previa[..., :3] * (1 - a) + camada[..., :3] * a
            previa[..., 3] = np.maximum(previa[..., 3], camada[..., 3])
        previa = previa.clip(0, 255).astype(np.uint8)
        buf = io.BytesIO()
        Image.fromarray(previa, "RGBA").save(buf, "PNG")
        with open(os.path.join(MODELOS, f"{nome}.bbmodel"), "w", encoding="utf-8", newline="\n") as f:
            json.dump(bbmodel(m, buf.getvalue()), f, ensure_ascii=False, indent=1)
        previas.append(previa)
        print(f"{nome}: {len(m.cubos)} cubos, grupos {sorted(m.grupos)}")
    # a particula de quebrar o carro: metal pintado e ferrugem, 16x16
    rng = np.random.default_rng(16)
    particula = np.zeros((16, 16, 4), np.uint8)
    cinza = 150 + (rng.random((16, 16)) * 30).astype(int)
    particula[..., 0] = cinza
    particula[..., 1] = cinza
    particula[..., 2] = cinza + 4
    particula[..., 3] = 255
    mancha = ruido(7, (16, 16), escala=4) > 0.55
    particula[mancha, :3] = (np.array([118, 62, 30]) + rng.integers(-20, 20, (int(mancha.sum()), 3))).clip(0, 255)
    pasta_bloco = os.path.join(ASSETS, "textures", "block")
    os.makedirs(pasta_bloco, exist_ok=True)
    salvar(particula, os.path.join(pasta_bloco, "carro_particula.png"))
    if "--previa" in sys.argv:
        destino = os.environ.get("PREVIA", os.path.join(RAIZ, "lab", "previa_carros.png"))
        alto = max(p.shape[0] for p in previas)
        lado = np.concatenate([np.pad(p, ((0, alto - p.shape[0]), (0, 0), (0, 0))) for p in previas], axis=1)
        Image.fromarray(lado, "RGBA").resize((lado.shape[1] * 4, lado.shape[0] * 4), Image.NEAREST).save(destino)
        print("previa:", destino)


if __name__ == "__main__":
    main()
