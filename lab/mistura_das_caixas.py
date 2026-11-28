# -*- coding: utf-8 -*-
"""A MISTURA DAS CAIXAS PELO CLIENTE (a F3 da rota nova, 28/11/2026; o pedido em docs/design/estudos/rota-nova/pedidos/F3.md).

O dono, 14/11/2026: "Aplicar o mesmo princípio às caixas de papelão e a qualquer tipo de caixa" (o rasgado, o amarelado, o marrom de
umidade do papel) e "o objetivo é variação, não deteriorar tudo. Alguns itens continuam inteiros". A P3 ("Exatamente"): só os desgastes do
MESMO VOLUME, pela lista do blockstate (a caixa murcha pela conta e as caixas de metal ficam de fora). É o piloto da F1 (o relógio): a lista
com o PESO, que o CLIENTE sorteia pela posição ao desenhar (o MisturaDoClienteTest replica a conta do jogo e do Sodium). A conta do mundo,
o loot e as digitais não mudam: o estado e a variante do servidor são os mesmos.

*** COMO FUNCIONA ***
- Um motor só para os três mods (a decoração, as Ruínas e o Carros): cada gerador escreve os blockstates e os modelos dele como sempre e,
  no fim, chama misturar(...) com a tabela das caixas dele. O motor LÊ os JSON escritos (o blockstate, os modelos e os pais) e, em cada
  chave de cada caixa, troca o modelo pela LISTA: o de antes (o inteiro) e os desgastes, com o peso da família.
- A família vem da TEXTURA (a tabela TEXTURAS: o nome sem o "_gasto"), e a troca é POR MODELO: só as texturas da tabela da caixa trocam
  (o plastico_vermelho é de dezenas de blocos; só os engradados o trocam).
- Os desgastes de TEXTURA são modelos-filho: o "parent" e só as texturas trocadas pelas de desgaste. A textura de desgaste sai do PNG de
  base pelo pintor do desgaste, com a semente do nome dela (rodar de novo dá o mesmo PNG).
- Os DESENHADOS são modelos inteiros, com os mesmos elementos:
  - o RASGADO (o papelão solto): no elemento de papelão mais alto (e maior), a face de cima mostra o DE DENTRO (a borda do corte, as
    paredes por dentro e o fundo escuro) e a da frente o RASGO (o buraco com o escuro de dentro e a borda clara), pintados na região da UV
    da própria face, sem esticar a textura: "a peça aberta mostra o de dentro", como a d4d_caixa_aberta; nenhum furo de recorte;
  - o SEM CANTO (o plástico e o isopor): o canto de cima da caixa (um terço da largura e da fundura, até 4 px) sai dos elementos do
    material, cada um partido em até 6 caixas contidas nele; as faces do corte no mesmo material, a UV das outras pela regra do jogo
    (o BlockElement do 1.20.1: a textura não anda).
  Nenhum passa da caixa do de antes nem baixa o topo dele: a colisão não muda (o MisturaDoClienteTest confere).
- UMA lista por material em TODOS os estados (o inteiro, o gasto, o tombado, o aberto e o quebrado): a caixa não troca de desgaste ao
  abrir (o baú de pé de cama vai do INTEIRO e do GASTO para o ABERTO; a caixa de papelão 1 vira a 5), porque a mesma posição sorteia o
  mesmo índice com a mesma ordem e os mesmos pesos.
- Os nomes: o modelo-filho é "<modelo>__<desgaste><n>" (o "__" não existe em outro nome; o medidor lê o desgaste por ele); a textura,
  "<textura>__<desgaste><n>" (e, no rasgado, a região da face no fim).

    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_decoracao", ASSETS, {"caixa_de_papelao": ("papelao", "solto"), ...})
    python lab/mistura_das_caixas.py --previa      a prévia ampliada (8x) dos desgastes de cada textura de base, no TEMP

--sem-mistura (na linha de comando do gerador): o motor não faz nada (os blockstates de antes).
"""
import json
import os
import sys
import zlib

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SEM_MISTURA = "--sem-mistura" in sys.argv
ASSETS_DO_NS = {
    "devilsden_decoracao": os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources", "assets", "devilsden_decoracao"),
    "devilsden_ruinas": os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas"),
    "devilsden_carros": os.path.join(RAIZ, "mods", "carros", "src", "main", "resources", "assets", "devilsden_carros"),
}
SEP = "__"

# ============================================================================================ as famílias, os desgastes e os pesos
# (PROPOSTA do agente; o número medido no jogo vale). Cada desgaste: (o nome, o jeito, os pesos de cada desenho). O jeito: "tex" (a textura
# trocada), "rasgo" (o rasgado desenhado) ou "canto" (o sem canto desenhado). Os pesos somam 40 (a lista solta, 2 desenhos) ou 20 (a de
# dentro de outro móvel, 1 desenho).
FAMILIAS = {
    # o papelão SOLTO (a caixa de papelão, a da laje, a pilha parda do arquivo): inteiro 20, desbotado 25, úmido 25, rasgado 15, desmanchando 15
    ("papelao", "solto"): [("inteiro", None, (8,)), ("desbotado", "tex", (5, 5)), ("umido", "tex", (5, 5)), ("rasgado", "rasgo", (3, 3)),
                           ("desmanchando", "tex", (3, 3))],
    # o papelão DENTRO de outro móvel (o pedido: "só com a troca de textura"; um desenho: o detalhe é pequeno): 20, 30, 25, 25
    ("papelao", "dentro"): [("inteiro", None, (4,)), ("desbotado", "tex", (6,)), ("umido", "tex", (5,)), ("desmanchando", "tex", (5,))],
    # a madeira: inteiro 30, cinza 25, podre 25, lascado (a ripa quebrada ou faltando) 20
    ("madeira", "solto"): [("inteiro", None, (12,)), ("cinza", "tex", (5, 5)), ("podre", "tex", (5, 5)), ("lascado", "tex", (4, 4))],
    # o plástico: inteiro 35, desbotado 30, rachado 20, sem canto 15
    ("plastico", "solto"): [("inteiro", None, (14,)), ("desbotado", "tex", (6, 6)), ("rachado", "tex", (4, 4)), ("sem_canto", "canto", (3, 3))],
    # o isopor (a cor do servidor já dá o encardido e o amarelado): inteiro 45, rachado 30, sem canto 25
    ("isopor", "solto"): [("inteiro", None, (18,)), ("rachado", "tex", (6, 6)), ("sem_canto", "canto", (5, 5))],
}
# a família de cada textura de base (o nome sem o "_gasto"; a mesma tabela nos três mods)
TEXTURAS = {
    # o papelão: a caixa, a pilha parda do arquivo, a pizza, os pacotes e as caixinhas dos produtos
    "papelao": "papelao", "d4d_papelao_mofado": "papelao", "d4d_arquivo_pardo_frente": "papelao", "d3i_pizza": "papelao",
    "d3i_pizza_dentro": "papelao", "pacotes": "papelao", "produtos": "papelao", "d3d_ultimos": "papelao", "d3d_caixinha": "papelao",
    "d3d_pacote": "papelao",
    # a madeira: o caixote, o baú, a caixa militar, a caixa dos dentes de caçamba
    "caixote": "madeira", "banca_caixote": "madeira", "caixote_fundo": "madeira", "caixa_militar": "madeira", "caixa_dentro": "madeira",
    "r4_caixa_de_madeira": "madeira", "d3s_oliva": "madeira", "d34_madeira_crua": "madeira", "d33_bau_azul": "madeira",
    "d33_bau_rosa": "madeira", "d33_bau_amarelo": "madeira", "d33_bau_verde": "madeira", "d33_bau_dentro": "madeira",
    # o plástico: os engradados, a polionda do arquivo
    "plastico_vermelho": "plastico", "plastico_amarelo": "plastico", "d4d_polionda_azul": "plastico", "d4d_polionda_amarela": "plastico",
    "d4d_arquivo_azul_frente": "plastico", "d4d_arquivo_amarelo_frente": "plastico",
    # o isopor do Carros (as 4 cores do servidor)
    "caixa_de_isopor_branca": "isopor", "caixa_de_isopor_encardida": "isopor", "caixa_de_isopor_amarelada": "isopor",
    "caixa_de_isopor_cinza": "isopor",
}
DIRECOES = ("north", "south", "east", "west", "up", "down")


def _base(nome):
    return nome[:-6] if nome.endswith("_gasto") else nome


# ============================================================================================ os pintores das texturas de desgaste


def _rng(nome):
    return np.random.default_rng(zlib.crc32(("mistura/" + nome).encode("utf-8")))


def _vazado(t):
    """A textura de recorte com o vão (o caixote: as frestas entre as ripas)."""
    return bool((t[..., 3] < 128).any())


def _mistura(t, cor, forca, mascara=None):
    c = np.array(cor, float)
    m = forca if mascara is None else mascara * forca
    if np.ndim(m):
        m = m[..., None]
    t[..., :3] = t[..., :3] * (1 - m) + c * m
    return t


def _manchas_suaves(r, h, w, quantas, raio):
    """Uma máscara de 0 a 1 com manchas redondas de borda mole (o desbotado por partes, o mofo)."""
    yy, xx = np.mgrid[0:h, 0:w]
    m = np.zeros((h, w))
    for _ in range(quantas):
        cy, cx = r.uniform(0, h), r.uniform(0, w)
        rr = r.uniform(*raio)
        m = np.maximum(m, np.clip(1 - np.hypot(yy - cy, xx - cx) / rr, 0, 1))
    return m


def _trinca(t, r, passos, escura, clara=None, cor_clara=(236, 232, 224)):
    """Uma trinca de 1 px (o passeio aleatório), com a marca clara ao lado (o esforço do plástico) se 'clara'."""
    h, w = t.shape[:2]
    y, x = int(r.integers(0, h)), int(r.integers(0, w))
    dy, dx = (0, 1) if r.random() < 0.5 else (1, 0)
    for _ in range(passos):
        if t[y, x, 3] > 0:
            t[y, x, :3] = t[y, x, :3] * escura
            if clara:
                yy, xx = (y + dx) % h, (x + dy) % w
                if t[yy, xx, 3] > 0:
                    t[yy, xx, :3] = t[yy, xx, :3] * (1 - clara) + np.array(cor_clara, float) * clara
        if r.random() < 0.35:
            dy, dx = (dy + int(r.choice((-1, 1)))) % 2, (dx + 1) % 2
        y, x = (y + dy) % h, (x + dx) % w


def p_desbotado_papelao(t, r):
    """O papelão desbotado: o pardo lavado pelo sol e pela chuva, puxado para o bege acinzentado, por partes, com os escorridos claros."""
    h, w = t.shape[:2]
    m = 0.35 + 0.3 * _manchas_suaves(r, h, w, 3, (3, 7))
    _mistura(t, (206, 194, 168), 1.0, m)
    for _ in range(int(r.integers(2, 4))):
        x, y0 = int(r.integers(0, w)), int(r.integers(0, h // 2))
        y1 = min(h, y0 + int(r.integers(4, 9)))
        t[y0:y1, x, :3] = np.minimum(255, t[y0:y1, x, :3] * 1.08)
    t[..., :3] += (r.random((h, w, 1)) - 0.5) * 6
    return t


def p_umido(t, r):
    """O úmido escurecido: a água subiu do chão (o de baixo mais escuro), a linha da maré ondulada e mais escura, o mofo em pontos e um
    escorrido acima da linha."""
    h, w = t.shape[:2]
    nivel = r.uniform(0.35, 0.6) * h
    fase, amp = r.uniform(0, 6.3), r.uniform(0.6, 1.4)
    for x in range(w):
        linha = int(round(h - nivel + amp * np.sin(x * 0.9 + fase)))
        linha = max(1, min(h - 1, linha))
        t[linha:, x, :3] = t[linha:, x, :3] * 0.6 + np.array((52, 44, 30), float) * 0.12
        t[linha, x, :3] *= 0.72                                       # a linha da maré
        if linha - 1 >= 0:
            t[linha - 1, x, :3] = np.minimum(255, t[linha - 1, x, :3] * 1.04)
    for _ in range(int(r.integers(3, 6))):                            # o mofo
        y, x = int(r.integers(int(h - nivel), h)), int(r.integers(0, w))
        t[y, x, :3] = (58, 64, 46)
        if x + 1 < w and r.random() < 0.5:
            t[y, x + 1, :3] = (70, 74, 54)
    x = int(r.integers(0, w))                                         # o escorrido
    y1 = int(h - nivel)
    t[max(0, y1 - int(r.integers(2, 5))):y1, x, :3] *= 0.8
    return t


def p_desmanchando(t, r):
    """O papelão desmanchando: a capa de fora descolou por partes e mostra a ONDA do miolo (as listras do papelão ondulado), com a borda
    clara rasgada; as beiradas da textura mais escuras e moles."""
    h, w = t.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w]
    for _ in range(int(r.integers(2, 4))):
        cy, cx = r.uniform(0, h), r.uniform(0, w)
        ry, rx = r.uniform(1.6, 3.6), r.uniform(1.8, 4.2)
        d = ((yy - cy) / ry) ** 2 + ((xx - cx) / rx) ** 2 + (r.random((h, w)) - 0.5) * 0.5
        dentro = d < 1
        borda = (d >= 1) & (d < 1.6) & (r.random((h, w)) < 0.7)
        onda = np.where(xx % 2 == 0, 0, 1)[..., None]
        miolo = np.where(onda, np.array((130, 100, 66), float), np.array((166, 132, 88), float))
        t[..., :3] = np.where(dentro[..., None] & (t[..., 3:4] > 0), miolo, t[..., :3])
        t[..., :3] = np.where(borda[..., None] & (t[..., 3:4] > 0), np.array((214, 196, 158), float), t[..., :3])
    beira = (yy == 0) | (yy == h - 1) | (xx == 0) | (xx == w - 1)
    mole = beira & (r.random((h, w)) < 0.45)
    t[mole, :3] *= 0.78
    return t


def p_cinza(t, r):
    """A madeira cinza do tempo: a cor quase some (fica um quinto dela), fica o veio em prata acinzentada, com fios mais claros."""
    lum = t[..., 0] * 0.3 + t[..., 1] * 0.59 + t[..., 2] * 0.11
    cinza = lum * 0.55 + 66
    # um resto da cor de antes (a tinta do baú some quase toda, não toda)
    t[..., 0], t[..., 1], t[..., 2] = (cinza * 0.8 + t[..., 0] * 0.2, cinza * 0.98 * 0.8 + t[..., 1] * 0.2, cinza * 0.93 * 0.8 + t[..., 2] * 0.2)
    h, w = t.shape[:2]
    for _ in range(int(r.integers(2, 4))):
        y = int(r.integers(0, h))
        x0 = int(r.integers(0, w))
        t[y, x0:min(w, x0 + int(r.integers(3, 8))), :3] *= 1.12
    return t


def p_podre(t, r):
    """A madeira apodrecida: escura e úmida, o mofo verde-escuro e os pontos pretos, mais carregados embaixo."""
    h, w = t.shape[:2]
    t[..., :3] = t[..., :3] * 0.55 + np.array((34, 26, 18), float) * 0.3
    m = _manchas_suaves(r, h, w, int(r.integers(2, 4)), (2, 4.5))
    baixo = np.clip((np.mgrid[0:h, 0:w][0] - h * 0.4) / (h * 0.6), 0, 1)
    _mistura(t, (46, 56, 38), 0.75, np.clip(m + 0.5 * baixo, 0, 1))
    for _ in range(int(r.integers(4, 8))):
        y, x = int(r.integers(0, h)), int(r.integers(0, w))
        t[y, x, :3] = (26, 24, 20)
    return t


def p_lascado(t, r):
    """A ripa quebrada ou faltando. No caixote VAZADO (as frestas de hoje): um pedaço de uma ripa some (o vão, como as frestas), com a
    ponta quebrada mais escura. Na tábua CHEIA: a rachadura ao longo do veio e o lasco na beirada, pintados com o escuro de dentro (nenhum
    furo para o vazio: a peça aberta mostra o de dentro)."""
    h, w = t.shape[:2]
    if _vazado(t):
        cheias = [y for y in range(h) if (t[y, :, 3] > 128).mean() > 0.8]
        faixas, atual = [], []
        for y in cheias:
            if atual and y != atual[-1] + 1:
                faixas.append(atual)
                atual = []
            atual.append(y)
        if atual:
            faixas.append(atual)
        faixa = faixas[int(r.integers(0, len(faixas)))] if faixas else [h // 2]
        n = int(r.integers(4, 9))
        x0 = int(r.integers(1, max(2, w - n - 1)))
        for y in faixa:
            t[y, x0:x0 + n, 3] = 0
            for x in (x0 - 1, x0 + n):
                if 0 <= x < w and t[y, x, 3] > 0:
                    t[y, x, :3] *= 0.6
        return t
    escuro = np.array((44, 34, 24), float)
    for _ in range(int(r.integers(1, 3))):
        y = int(r.integers(1, h - 1))
        x0 = int(r.integers(0, w - 6))
        n = int(r.integers(6, 12))
        t[y, x0:min(w, x0 + n), :3] = escuro
        t[y - 1, x0:min(w, x0 + n), :3] = np.minimum(255, t[y - 1, x0:min(w, x0 + n), :3] * 1.1)
    canto = int(r.integers(0, 4))
    ys = slice(0, 2) if canto < 2 else slice(h - 2, h)
    xs = slice(0, 3) if canto % 2 == 0 else slice(w - 3, w)
    t[ys, xs, :3] = escuro * 1.1
    return t


def p_desbotado_plastico(t, r):
    """O plástico desbotado do sol: calcário, a cor puxada para o branco-acinzentado, mais forte por cima."""
    h, w = t.shape[:2]
    cima = np.clip(1 - np.mgrid[0:h, 0:w][0] / h, 0, 1)
    m = 0.32 + 0.18 * cima + 0.15 * _manchas_suaves(r, h, w, 3, (3, 6))
    _mistura(t, (222, 216, 206), 1.0, m)
    t[..., :3] += (r.random((h, w, 1)) - 0.5) * 8
    return t


def p_rachado(t, r):
    """O plástico rachado: 2 ou 3 trincas escuras de 1 px, com a marca branca do esforço ao lado."""
    for _ in range(int(r.integers(2, 4))):
        _trinca(t, r, int(r.integers(5, 11)), 0.38, 0.5)
    return t


def p_rachado_isopor(t, r):
    """O isopor rachado: as trincas cinzentas que quebram as bolinhas, e umas bolinhas que caíram (os pontinhos fundos)."""
    for _ in range(int(r.integers(2, 4))):
        _trinca(t, r, int(r.integers(5, 11)), 0.6)
    h, w = t.shape[:2]
    for _ in range(int(r.integers(3, 6))):
        y, x = int(r.integers(0, h)), int(r.integers(0, w))
        t[y, x, :3] *= 0.78
    return t


PINTORES = {
    ("papelao", "desbotado"): p_desbotado_papelao, ("papelao", "umido"): p_umido, ("papelao", "desmanchando"): p_desmanchando,
    ("madeira", "cinza"): p_cinza, ("madeira", "podre"): p_podre, ("madeira", "lascado"): p_lascado,
    ("plastico", "desbotado"): p_desbotado_plastico, ("plastico", "rachado"): p_rachado, ("isopor", "rachado"): p_rachado_isopor,
}


def _regiao(uv):
    """A região da face na textura (as colunas e as linhas, inteiras), pela UV da face (a ordem pode vir trocada)."""
    u0, v0, u1, v1 = uv
    a, b = sorted((u0, u1)), sorted((v0, v1))
    return int(np.floor(a[0])), int(np.floor(b[0])), int(np.ceil(a[1])), int(np.ceil(b[1]))


def p_rasgo(t, r, uv):
    """O RASGO na face da frente (o papelão solto): na região da UV da face, o buraco de borda irregular com o escuro de dentro (a parede de
    trás iluminada por ele, mais clara embaixo), a borda clara do papel rasgado e um farrapo pendurado em cima."""
    h, w = t.shape[:2]
    x0, y0, x1, y1 = _regiao(uv)
    x0, y0, x1, y1 = max(0, x0), max(0, y0), min(w, x1), min(h, y1)
    lw, lh = x1 - x0, y1 - y0
    bw, bh = max(3, int(round(lw * r.uniform(0.4, 0.6)))), max(2, int(round(lh * r.uniform(0.4, 0.55))))
    bx = x0 + int(r.integers(1, max(2, lw - bw)))
    by = y0 + int(r.integers(1, max(2, lh - bh)))
    buraco = np.zeros((h, w), bool)
    for x in range(bx, min(w, bx + bw)):
        cima = by + int(r.integers(0, 2)) if x not in (bx, bx + bw - 1) else by + 1
        baixo = by + bh - int(r.integers(0, 2))
        buraco[max(0, cima):min(h, baixo), x] = True
    ys, xs = np.nonzero(buraco)
    if len(ys):
        topo, fundo = ys.min(), ys.max()
        for y, x in zip(ys, xs):
            f = (y - topo) / max(1, fundo - topo)
            t[y, x, :3] = np.array((38, 29, 20), float) * (1 - f) + np.array((84, 64, 42), float) * f
    borda = np.zeros((h, w), bool)
    for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1)):
        borda |= np.roll(np.roll(buraco, dy, 0), dx, 1)
    borda &= ~buraco & (r.random((h, w)) < 0.75)
    t[borda, :3] = (212, 190, 150)
    if len(ys):
        fx = int(xs[int(r.integers(0, len(xs)))])
        for y in range(ys.min(), min(h, ys.min() + int(r.integers(1, 3)))):
            t[y, fx, :3] = (196, 170, 122)
    return t


def p_dentro(t, r, uv):
    """O DE DENTRO na face de cima (o papelão solto aberto pelo rasgo): na região da UV, a borda do corte (o pardo claro, comida em uns
    pontos), as paredes por dentro (a de trás mais clara, a da frente mais escura) e o fundo escuro com uns farelos."""
    h, w = t.shape[:2]
    x0, y0, x1, y1 = _regiao(uv)
    x0, y0, x1, y1 = max(0, x0), max(0, y0), min(w, x1), min(h, y1)
    if x1 - x0 < 3 or y1 - y0 < 3:
        return t
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = min(x - x0, x1 - 1 - x, y - y0, y1 - 1 - y)
            if d == 0:
                c = (198, 166, 118) if r.random() < 0.8 else (120, 92, 60)
            elif d == 1:
                if y - y0 == 1:
                    c = (150, 118, 80)
                elif y1 - 1 - y == 1:
                    c = (92, 70, 46)
                else:
                    c = (120, 94, 62)
            else:
                c = np.array((64, 49, 33), float) * (0.9 + 0.2 * r.random())
            t[y, x, :3] = c
    for _ in range(int(r.integers(1, 4))):
        y, x = int(r.integers(y0 + 2, max(y0 + 3, y1 - 2))), int(r.integers(x0 + 2, max(x0 + 3, x1 - 2)))
        if y < h and x < w:
            t[y, x, :3] = (150, 124, 86)
    return t


# ============================================================================================ os modelos


class Mod:
    """Os JSON de um mod (o namespace e a pasta dos assets), com o cache dos modelos lidos."""

    def __init__(self, ns, assets=None):
        self.ns = ns
        self.assets = assets or ASSETS_DO_NS[ns]
        self.cache = {}
        self.escritos = []
        self.texturas_feitas = {}

    def caminho_do_modelo(self, ref):
        ns, nome = ref.split(":", 1) if ":" in ref else (self.ns, ref)
        return os.path.join(ASSETS_DO_NS.get(ns, self.assets) if ns != self.ns else self.assets, "models", nome + ".json")

    def modelo(self, ref):
        if ref not in self.cache:
            with open(self.caminho_do_modelo(ref), encoding="utf-8") as f:
                self.cache[ref] = json.load(f)
        return self.cache[ref]

    def resolvido(self, ref):
        """O modelo com os pais (os do nosso namespace): as texturas juntas (a do filho por cima), os elementos do mais perto, o pai do
        jogo e as outras chaves (o ambientocclusion, o display)."""
        cadeia = []
        atual = ref
        while atual and atual.split(":")[0] in ASSETS_DO_NS:
            d = self.modelo(atual)
            cadeia.append(d)
            atual = d.get("parent")
        texturas, elementos, extra = {}, None, {}
        for d in reversed(cadeia):
            texturas.update(d.get("textures", {}))
            for k, v in d.items():
                if k not in ("parent", "textures", "elements"):
                    extra[k] = v
        for d in cadeia:
            if "elements" in d:
                elementos = d["elements"]
                break
        return {"pai": atual or "minecraft:block/block", "texturas": texturas, "elementos": elementos or [], "extra": extra}

    def textura_png(self, ref):
        ns, nome = ref.split(":", 1)
        return os.path.join(ASSETS_DO_NS[ns], "textures", nome + ".png")

    def escrever_modelo(self, nome, obj):
        caminho = os.path.join(self.assets, "models", "block", nome + ".json")
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(obj, f, indent=2, ensure_ascii=False)
            f.write("\n")
        self.cache[self.ns + ":block/" + nome] = obj
        self.escritos.append(nome)

    def textura_de_desgaste(self, ref, desgaste, n, familia, uv=None, jeito="tex"):
        """A textura de desgaste da textura 'ref' (o PNG de base, pintado); devolve a referência dela (o mesmo namespace)."""
        ns, nome = ref.split(":", 1)
        base = nome.split("/")[-1]
        sufixo = f"{SEP}{desgaste}{n}"
        if uv is not None:
            u0, v0, u1, v1 = _regiao(uv)
            sufixo += f"_{u0}-{v0}-{u1}-{v1}"
        novo = f"{ns}:block/{base}{sufixo}"
        if novo in self.texturas_feitas:
            return novo
        arr = np.array(Image.open(self.textura_png(ref)).convert("RGBA"), dtype=float)
        r = _rng(base + sufixo)
        if jeito == "rasgo":
            arr = p_rasgo(arr, r, uv)
        elif jeito == "dentro":
            arr = p_dentro(arr, r, uv)
        else:
            arr = PINTORES[(familia, desgaste)](arr, r)
        arr[..., :3] = np.clip(arr[..., :3], 0, 255)
        Image.fromarray(arr.astype(np.uint8), "RGBA").save(self.textura_png(novo), optimize=True)
        self.texturas_feitas[novo] = (ref, desgaste, n)
        return novo


def _troca(mod, res, permitidas):
    """As chaves do modelo resolvido cuja textura é da tabela da caixa E aparece em alguma face (o pallet vazio leva o papelão no mapa sem
    nenhuma face de papelão: ficaria com um desgaste que não se vê): {chave: (a referência, a família)}."""
    usadas = {_face_ref(e, d, res)[1] for e in res["elementos"] for d in e["faces"]}
    saida = {}
    for k, v in res["texturas"].items():
        if v.startswith("#") or ":" not in v or v not in usadas:
            continue
        b = _base(v.split("/")[-1])
        if b in permitidas and b in TEXTURAS:
            saida[k] = (v, TEXTURAS[b])
    return saida


def _familia_do_modelo(trocas):
    contagem = {}
    for _, fam in trocas.values():
        contagem[fam] = contagem.get(fam, 0) + 1
    return max(sorted(contagem), key=lambda f: contagem[f]) if contagem else None


def _filho_de_textura(mod, modelo, res, trocas, desgaste, n, familia):
    nome = modelo.split("/")[-1] + f"{SEP}{desgaste}{n}"
    texturas = {k: mod.textura_de_desgaste(ref, desgaste, n, fam) for k, (ref, fam) in trocas.items() if fam == familia}
    mod.escrever_modelo(nome, {"parent": modelo, "textures": texturas})
    return mod.ns + ":block/" + nome


def _volume(e):
    return float(np.prod([b - a for a, b in zip(e["from"], e["to"])]))


def _face_ref(e, d, res):
    """A textura de verdade da face (segue o '#')."""
    f = e["faces"].get(d)
    if not f:
        return None, None
    k = f["texture"].lstrip("#")
    v = res["texturas"].get(k)
    while v and v.startswith("#"):
        k = v[1:]
        v = res["texturas"].get(k)
    return k, v


def _uv_da_face(f, d, e):
    return f.get("uv") or _uv_do_jogo(d, e["from"], e["to"])


def _rasgado(mod, modelo, res, trocas, n):
    """O RASGADO desenhado (o papelão solto): o CORPO (o elemento de papelão maior; no empate, o mais alto) leva o RASGO na face da frente;
    o DE DENTRO vai na face de cima do elemento de papelão mais alto que cobre ao menos 60% da planta do corpo (o próprio corpo, ou a tampa
    da caixa amarrada; a aba em pé e a meia tampa não cobrem). Cada um pintado na região da UV da própria face. None sem o corpo."""
    chaves = {k for k, (_, fam) in trocas.items() if fam == "papelao"}
    candidatos = []
    for i, e in enumerate(res["elementos"]):
        ks = {_face_ref(e, d, res)[0] for d in e["faces"]}
        if ks & chaves:
            candidatos.append(i)
    if not candidatos:
        return None
    els = res["elementos"]
    corpo = max(candidatos, key=lambda i: (_volume(els[i]), els[i]["to"][1], -i))
    c0, c1 = els[corpo]["from"], els[corpo]["to"]
    planta = (c1[0] - c0[0]) * (c1[2] - c0[2])

    def cobre(i):
        a, b = els[i]["from"], els[i]["to"]
        sx = max(0.0, min(b[0], c1[0]) - max(a[0], c0[0]))
        sz = max(0.0, min(b[2], c1[2]) - max(a[2], c0[2]))
        return planta > 0 and sx * sz >= 0.6 * planta

    topo = max((i for i in candidatos if cobre(i) and "up" in els[i]["faces"]), key=lambda i: (els[i]["to"][1], _volume(els[i]), -i),
               default=corpo)
    elementos = json.loads(json.dumps(els))
    texturas = dict(res["texturas"])
    for alvo, d, jeito in ((topo, "up", "dentro"), (corpo, "north", "rasgo")):
        e = elementos[alvo]
        f = e["faces"].get(d)
        if not f:
            continue
        k, v = _face_ref(e, d, res)
        if k not in chaves:
            continue
        nova = f"{k}{SEP}{jeito}{n}"
        texturas[nova] = mod.textura_de_desgaste(v, jeito, n, "papelao", uv=_uv_da_face(f, d, e), jeito=jeito)
        f["texture"] = "#" + nova
    nome = modelo.split("/")[-1] + f"{SEP}rasgado{n}"
    mod.escrever_modelo(nome, {"parent": res["pai"], **res["extra"], "textures": texturas, "elements": elementos})
    return mod.ns + ":block/" + nome


def _uv_do_jogo(d, a, b):
    """A UV que o jogo dá à face sem UV (o BlockElement.uvsByFace do 1.20.1): a textura presa à posição."""
    x0, y0, z0 = a
    x1, y1, z1 = b
    uv = {"down": [x0, 16 - z1, x1, 16 - z0], "up": [x0, z0, x1, z1], "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0],
          "south": [x0, 16 - y1, x1, 16 - y0], "west": [z0, 16 - y1, z1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[d]
    return [round(min(16.0, max(0.0, v)), 4) for v in uv]


# os eixos da face no plano: (o eixo do u, o u0 no máximo dele?, o eixo do v, o v0 no máximo dele?) pela orientação do jogo
EIXOS_DA_FACE = {"north": (0, True, 1, True), "south": (0, False, 1, True), "west": (2, False, 1, True), "east": (2, True, 1, True),
                 "up": (0, False, 2, False), "down": (0, False, 2, True)}
PLANO_DA_FACE = {"north": (2, 0), "south": (2, 1), "west": (0, 0), "east": (0, 1), "down": (1, 0), "up": (1, 1)}


def _uv_parcial(uv, d, E0, E1, p0, p1):
    """A UV do pedaço [p0, p1] da face d do elemento [E0, E1]: o mesmo pedaço da textura (a interpolação na orientação do jogo)."""
    eu, u_inv, ev, v_inv = EIXOS_DA_FACE[d]
    u0, v0, u1, v1 = uv

    def t(eixo, inv, x):
        L = E1[eixo] - E0[eixo]
        return (E1[eixo] - x) / L if inv else (x - E0[eixo]) / L

    a_u, b_u = (p1[eu], p0[eu]) if u_inv else (p0[eu], p1[eu])
    a_v, b_v = (p1[ev], p0[ev]) if v_inv else (p0[ev], p1[ev])
    return [round(u0 + t(eu, u_inv, a_u) * (u1 - u0), 4), round(v0 + t(ev, v_inv, a_v) * (v1 - v0), 4),
            round(u0 + t(eu, u_inv, b_u) * (u1 - u0), 4), round(v0 + t(ev, v_inv, b_v) * (v1 - v0), 4)]


def _menos(E0, E1, I0, I1):
    """A caixa [E0, E1] menos a [I0, I1] (contida nela): até 6 caixas disjuntas."""
    pedacos = []
    if I0[0] > E0[0]:
        pedacos.append(([E0[0], E0[1], E0[2]], [I0[0], E1[1], E1[2]]))
    if I1[0] < E1[0]:
        pedacos.append(([I1[0], E0[1], E0[2]], [E1[0], E1[1], E1[2]]))
    if I0[1] > E0[1]:
        pedacos.append(([I0[0], E0[1], E0[2]], [I1[0], I0[1], E1[2]]))
    if I1[1] < E1[1]:
        pedacos.append(([I0[0], I1[1], E0[2]], [I1[0], E1[1], E1[2]]))
    if I0[2] > E0[2]:
        pedacos.append(([I0[0], I0[1], E0[2]], [I1[0], I1[1], I0[2]]))
    if I1[2] < E1[2]:
        pedacos.append(([I0[0], I0[1], I1[2]], [I1[0], I1[1], E1[2]]))
    return [(a, b) for a, b in pedacos if all(b[i] - a[i] > 1e-6 for i in range(3))]


def _sem_canto(mod, modelo, res, trocas, n):
    """O SEM CANTO desenhado (o plástico e o isopor): o canto de cima (o da frente, à esquerda no 1º desenho e à direita no 2º) sai dos
    elementos do material sem giro; cada um vira até 6 caixas contidas nele. None se nada se corta (ou se um elemento de outro material
    ficaria sem apoio no canto)."""
    chaves = {k for k in trocas}
    mats, outros = [], []
    for i, e in enumerate(res["elementos"]):
        ks = {_face_ref(e, d, res)[0] for d in e["faces"]}
        livre = "rotation" not in e and not any("rotation" in f for f in e["faces"].values())
        (mats if ks & chaves and livre else outros).append(i)
    if not mats:
        return None
    els = res["elementos"]
    lo = [min(els[i]["from"][k] for i in mats) for k in range(3)]
    hi = [max(els[i]["to"][k] for i in mats) for k in range(3)]
    h = min(4.0, max(1.5, (hi[1] - lo[1]) * 0.45))
    # o canto da planta de todo o material; se ele não corta nada (a pilha desabada: nenhuma caixa no canto de cima à direita), o canto da
    # caixa mais alta do material (e maior)
    topo = max(mats, key=lambda i: (els[i]["to"][1], _volume(els[i]), -i))
    R0 = R1 = None
    for a, b in ((lo, hi), (els[topo]["from"], els[topo]["to"])):
        w = min(4.0, max(1.5, (b[0] - a[0]) / 3))
        dz = min(4.0, max(1.5, (b[2] - a[2]) / 3))
        r0 = [a[0] if n == 1 else b[0] - w, b[1] - h, a[2]]
        r1 = [a[0] + w if n == 1 else b[0], b[1], a[2] + dz]
        if any(all(min(els[i]["to"][k], r1[k]) - max(els[i]["from"][k], r0[k]) > 0.05 for k in range(3)) for i in outros):
            continue
        if any(all(min(els[i]["to"][k], r1[k]) - max(els[i]["from"][k], r0[k]) > 0.05 for k in range(3)) for i in mats):
            R0, R1 = r0, r1
            break
    if R0 is None:
        return None
    elementos = []
    cortou = False
    for i, e in enumerate(els):
        if i not in mats:
            elementos.append(json.loads(json.dumps(e)))
            continue
        E0, E1 = e["from"], e["to"]
        I0 = [max(E0[k], R0[k]) for k in range(3)]
        I1 = [min(E1[k], R1[k]) for k in range(3)]
        if not all(I1[k] - I0[k] > 0.05 for k in range(3)):
            elementos.append(json.loads(json.dumps(e)))
            continue
        cortou = True
        # o material das faces do corte: a textura da face de cima do elemento (ou a primeira)
        mat = (e["faces"].get("up") or next(iter(e["faces"].values())))["texture"]
        for a, b in _menos(E0, E1, I0, I1):
            faces = {}
            for d in DIRECOES:
                eixo, lado = PLANO_DA_FACE[d]
                plano = b[eixo] if lado else a[eixo]
                original = E1[eixo] if lado else E0[eixo]
                if abs(plano - original) < 1e-6:
                    f = e["faces"].get(d)
                    if not f:
                        continue
                    nf = dict(f)
                    nf["uv"] = _uv_parcial(_uv_da_face(f, d, e), d, E0, E1, a, b)
                    faces[d] = nf
                else:
                    faces[d] = {"uv": _uv_do_jogo(d, a, b), "texture": mat}
            elementos.append({"from": [round(v, 4) for v in a], "to": [round(v, 4) for v in b], "faces": faces})
    if not cortou:
        return None
    nome = modelo.split("/")[-1] + f"{SEP}sem_canto{n}"
    mod.escrever_modelo(nome, {"parent": res["pai"], **res["extra"], "textures": dict(res["texturas"]), "elements": elementos})
    return mod.ns + ":block/" + nome


def lista_do_modelo(mod, modelo, permitidas, jeito):
    """A lista (o modelo e o peso) que troca o modelo de antes, ou None se ele não tem textura da tabela da caixa."""
    res = mod.resolvido(modelo)
    trocas = _troca(mod, res, permitidas)
    familia = _familia_do_modelo(trocas)
    if familia is None:
        return None
    tabela = FAMILIAS.get((familia, jeito)) or FAMILIAS[(familia, "solto")]
    lista = []
    for desgaste, como, pesos in tabela:
        for n, peso in enumerate(pesos, start=1):
            if como is None:
                lista.append((modelo, peso))
                continue
            if como == "tex":
                m = _filho_de_textura(mod, modelo, res, trocas, desgaste, n, familia)
            elif como == "rasgo":
                m = _rasgado(mod, modelo, res, trocas, n)
            else:
                m = _sem_canto(mod, modelo, res, trocas, n)
                if m is None:
                    # o canto não se corta (nada do material sem giro no canto): o rachado no lugar, com o mesmo peso (e o aviso: a lista
                    # deixa de ser a mesma das outras chaves, e o MisturaDoClienteTest reprova)
                    print(f"[mistura] AVISO: {modelo}: o sem canto {n} não se corta; o rachado no lugar")
                    m = _filho_de_textura(mod, modelo, res, trocas, "rachado", n, familia)
            if m is None:
                raise SystemExit(f"[mistura] {modelo}: o desgaste {desgaste} não se desenha")
            lista.append((m, peso))
    return lista


def misturar(ns, assets, caixas):
    """Troca, em cada chave dos blockstates das 'caixas' ({bloco: (as texturas da tabela que trocam, o jeito "solto" ou "dentro")}), o
    modelo pela lista com o peso. Devolve a contagem (os blocos, as chaves com lista, os modelos e as texturas escritos)."""
    if SEM_MISTURA:
        print("[mistura] --sem-mistura: as caixas ficam sem lista")
        return {}
    mod = Mod(ns, assets)
    feitos = {}
    chaves = 0
    for bloco, (permitidas, jeito) in caixas.items():
        caminho = os.path.join(mod.assets, "blockstates", bloco + ".json")
        with open(caminho, encoding="utf-8") as f:
            bs = json.load(f)
        variantes = bs["variants"]
        for k, v in variantes.items():
            if isinstance(v, list):
                continue
            modelo = v["model"]
            if modelo not in feitos:
                feitos[modelo] = lista_do_modelo(mod, modelo, set(permitidas), jeito)
            lista = feitos[modelo]
            if lista is None:
                continue
            extra = {a: b for a, b in v.items() if a != "model"}
            variantes[k] = [{"model": m, **extra, **({"weight": p} if p != 1 else {})} for m, p in lista]
            chaves += 1
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(bs, f, indent=2, ensure_ascii=False)
            f.write("\n")
    erros = conferir(mod)
    print(f"[mistura] {ns}: {len(caixas)} caixas, {chaves} chaves com lista, {len(mod.escritos)} modelos e "
          f"{len(mod.texturas_feitas)} texturas de desgaste; conferência: {'ok' if not erros else erros[:10]}")
    if erros:
        raise SystemExit(1)
    return {"caixas": len(caixas), "chaves": chaves, "modelos": len(mod.escritos), "texturas": len(mod.texturas_feitas)}


def conferir(mod):
    """Os modelos escritos: o pai existe, as texturas citadas existem (o PNG), a face cita uma textura do próprio modelo (o que tem
    elementos) e a UV fica em 0..16."""
    erros = []
    for nome in mod.escritos:
        d = mod.modelo(mod.ns + ":block/" + nome)
        pai = d.get("parent", "")
        if pai.split(":")[0] in ASSETS_DO_NS and not os.path.exists(mod.caminho_do_modelo(pai)):
            erros.append(f"{nome}: o pai {pai} não existe")
        for t in d.get("textures", {}).values():
            if ":" in t and t.split(":")[0] in ASSETS_DO_NS and not os.path.exists(mod.textura_png(t)):
                erros.append(f"{nome}: a textura {t} não existe")
        for e in d.get("elements", []):
            for f in e["faces"].values():
                if any(v < 0 or v > 16 for v in f.get("uv", [0, 0, 16, 16])):
                    erros.append(f"{nome}: a UV {f['uv']} fora de 0..16")
                if f["texture"][1:] not in d["textures"]:
                    erros.append(f"{nome}: a face cita {f['texture']} sem textura")
    return erros


def previa(saida=None):
    """A prévia ampliada (8x): para cada textura de base da tabela que existe, a de base e as de desgaste (os dois desenhos) lado a lado;
    o rasgado e o de dentro na região da caixa de papelão (a frente 3..13 x 8..16 e o topo 3..13 x 3..13)."""
    linhas = []
    for ns in ASSETS_DO_NS:
        mod = Mod(ns)
        pasta = os.path.join(mod.assets, "textures", "block")
        for base, fam in TEXTURAS.items():
            if not os.path.exists(os.path.join(pasta, base + ".png")):
                continue
            ref = f"{ns}:block/{base}"
            linha = [np.array(Image.open(mod.textura_png(ref)).convert("RGBA"), dtype=float)]
            for (f, desgaste), pintor in PINTORES.items():
                if f != fam:
                    continue
                for n in (1, 2):
                    arr = np.array(linha[0])
                    linha.append(pintor(arr, _rng(f"{base}{SEP}{desgaste}{n}")))
            if fam == "papelao":
                for n in (1, 2):
                    linha.append(p_rasgo(np.array(linha[0]), _rng(f"{base}{SEP}rasgo{n}"), [3, 8, 13, 16]))
                    linha.append(p_dentro(np.array(linha[0]), _rng(f"{base}{SEP}dentro{n}"), [3, 3, 13, 13]))
            linhas.append(linha)
    if not linhas:
        return None
    E, M = 8, 4
    largura = max(len(l) for l in linhas)
    img = Image.new("RGBA", (largura * (16 * E + M) + M, len(linhas) * (16 * E + M) + M), (70, 70, 70, 255))
    for j, linha in enumerate(linhas):
        for i, arr in enumerate(linha):
            arr = np.clip(arr, 0, 255).astype(np.uint8)
            im = Image.fromarray(arr, "RGBA").resize((arr.shape[1] * E, arr.shape[0] * E), Image.NEAREST)
            img.paste(im, (M + i * (16 * E + M), M + j * (16 * E + M)), im)
    saida = saida or os.path.join(os.environ.get("TEMP", "."), "previa_mistura_das_caixas.png")
    img.save(saida)
    return saida


if __name__ == "__main__":
    if "--previa" in sys.argv:
        print(previa(next((a for a in sys.argv[1:] if a.endswith(".png")), None)))
