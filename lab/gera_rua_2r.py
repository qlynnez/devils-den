# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA FRENTE 2R DA DECORACAO PARTE 3 (a onda 2, 30/10/2026; mod Ruinas, a familia Rc; proposta do agente): as texturas
16 x 16 (por codigo, nada da Mojang), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us) e as tags de:
- a SIRENE DE ALERTA (as 4 cornetas, as 3, o cogumelo, a cabeca caida, a corneta caida; a ferrugem de 1 a 3) e a CAIXA DE COMANDO;
- a BANCA DE JORNAL de chapa (3 x 2 blocos, 2 de alto e o teto; fechada, aberta e revirada, arrombada, queimada, so a armacao; 3 cores e
  as desbotadas; a porta arrancada no chao);
- o PICTOGRAMA PINTADO na parede (o onibus, a bicicleta, o patinete) e a PINTURA NO CHAO da zona dos patinetes;
- a TRAVA DE BICICLETA, o TOTEM DE ALUGUEL (dois blocos, o painel solar) e o POSTE DE RECARGA da estacao dos compartilhados;
- a TAMPA DE BUEIRO (a tampa de ferro, a grelha da sarjeta, a tampa da caixa da calcada, nos 4 asfaltos e na calcada) e o FUNDO DO BUEIRO;
- o POSTE DE DESCIDA dos bombeiros (o cano de latao, o tapete, o guarda-corpo do furo, o deitado);
- a CATRACA, o PORTAO DE SERVICO, a MAQUINA DE BILHETES (dois blocos) e o GUICHE da bilheteria do metro;
- o PORTAO SANFONADO (a grade pantografica de 3 de largura, 2 ou 3 de alto);
- a CALCADA DE CADA LOTE (o bloco e a laje: o ladrilho hidraulico em 4 desenhos e 3 cores, a pedra portuguesa das ondas e a geometrica, a
  lajota, o caco, o concreto com as juntas e a terra batida dos 4 chaos; inteira, com as pecas faltando, rachada, remendada).
Nenhuma letra em nenhuma textura (a regra do dono: so os numeros e o STOP). Os arquivos novos levam o id ou o prefixo r2_. As convencoes sao
as do lab/gera_rua.py (o desenho olha para o norte; a facing gira o modelo em y; as UV automaticas). A conferencia do fim reprova o estado sem
modelo e o modelo ou a textura citada que nao existe.

    python lab/gera_rua_2r.py
"""
import itertools
import json
import os
import zlib

import numpy as np
from PIL import Image

import gera_rua as g
from gera_rua import ASSETS, FACINGS, LOOT, NS, TAG_PICARETA, TEXTURAS, caixa, item, loot, modelo, tex, variante

NOMES = {
    "sirene_de_alerta": ("Sirene de Alerta", "Civil Defense Siren"),
    "caixa_de_comando": ("Caixa de Comando da Sirene", "Siren Control Box"),
    "banca_de_jornal": ("Banca de Jornal", "Newsstand"),
    "pictograma_pintado": ("Pictograma Pintado", "Painted Pictogram"),
    "pintura_no_chao": ("Pintura no Chão", "Ground Marking"),
    "trava_de_bicicleta": ("Trava de Bicicleta", "Bike Dock"),
    "totem_de_aluguel": ("Totem de Aluguel", "Rental Kiosk"),
    "poste_de_recarga": ("Poste de Recarga", "Charging Post"),
    "tampa_de_bueiro": ("Tampa de Bueiro", "Manhole Cover"),
    "fundo_de_bueiro": ("Fundo de Bueiro", "Manhole Bottom"),
    "poste_de_descida": ("Poste de Descida", "Fire Pole"),
    "catraca": ("Catraca", "Turnstile"),
    "portao_de_servico": ("Portão de Serviço", "Service Gate"),
    "maquina_de_bilhetes": ("Máquina de Bilhetes", "Ticket Machine"),
    "guiche": ("Guichê", "Ticket Window"),
    "portao_sanfonado": ("Portão Sanfonado", "Folding Gate"),
    "calcada_do_lote": ("Calçada do Lote", "Lot Sidewalk"),
    "laje_da_calcada_do_lote": ("Laje da Calçada do Lote", "Lot Sidewalk Slab"),
}
CORES_DA_FROTA = [(208, 58, 46), (46, 108, 196), (64, 160, 80), (236, 184, 40)]
CORES_DAS_LINHAS = g.CORES_DAS_LINHAS


def rng(nome):
    return np.random.default_rng(zlib.crc32(("rua2r/" + nome).encode("utf-8")))


def rgba(cor, a=255):
    return np.array(tuple(cor[:3]) + (a,), float)


def opaca(t):
    """A textura RGB float com o alfa inteiro."""
    return np.concatenate([t, np.full(t.shape[:2] + (1,), 255.0)], axis=2) if t.shape[2] == 3 else t


def vazia():
    return np.zeros((16, 16, 4), float)


def chapa(nome, cor, grao=10, manchas=0.08, escuro=0.15):
    return opaca(g.chapada("r2/" + nome, cor, grao, manchas, escuro=escuro))


def ferro(t, grau, nome):
    """A ferrugem em ponto e escorrido (a licao da pele de onca: nunca a mancha grande)."""
    return g.ferrugem(t, grau, "r2/" + nome) if grau > 0 else t


def pontos(t, n, cor, nome, y0=0, y1=16):
    r = rng("pontos/" + nome)
    for _ in range(n):
        x, y = int(r.integers(0, 16)), int(r.integers(y0, y1))
        t[y, x, :3] = cor[:3]
    return t


def carregar(nome, padrao=(120, 120, 120)):
    caminho = os.path.join(TEXTURAS, nome + ".png")
    if os.path.exists(caminho):
        return np.array(Image.open(caminho).convert("RGBA")).astype(float)
    return opaca(g.chapada("r2/falta/" + nome, padrao, 10, 0.1))


def desbotada(t, nome, q=0.42):
    d = t.copy()
    d[..., :3] = g.desbotar(t[..., :3], q, "r2/" + nome)
    return d


# ================================================================================================= as texturas
def texturas_da_sirene():
    for f in (1, 2, 3):
        t = chapa("sirene/%d" % f, (138, 140, 142), 10, 0.06, 0.2)
        g.salvar(ferro(t, f, "sirene/%d" % f), "r2_sirene_corpo_%d" % f)
        t = chapa("cogumelo/%d" % f, (150, 150, 146), 10, 0.06, 0.15)
        for x in range(1, 16, 3):
            t[3:13, x, :3] = (40, 40, 42)
        g.salvar(ferro(t, f, "cogumelo/%d" % f), "r2_sirene_cogumelo_%d" % f)
    t = chapa("boca", (30, 30, 32), 6, 0.04, 0.0)
    yy, xx = np.mgrid[0:16, 0:16]
    t[np.hypot(xx - 7.5, yy - 7.5) < 3.0, :3] = (14, 14, 16)
    g.salvar(t, "r2_sirene_boca")
    t = chapa("comando", (112, 124, 112), 10, 0.08, 0.2)
    t[2:14, 1, :3] = (70, 74, 70)
    t[8:11, 12:14, :3] = (60, 60, 60)
    t[9, 12, :3] = (190, 170, 60)
    g.salvar(ferro(t, 2, "comando"), "r2_caixa_chapa")
    t = chapa("comando_dentro", (36, 38, 40), 6, 0.04, 0.0)
    for k, cor in enumerate([(180, 40, 30), (40, 80, 170), (220, 200, 60), (30, 130, 60)]):
        t[3 + 2 * k, 4:9, :3] = cor
        t[3 + 2 * k, 9, :3] = (190, 120, 60)
    g.salvar(t, "r2_caixa_aberta")


BANCA = [(52, 120, 70), (44, 86, 150), (122, 126, 128)]


def cor_da_banca(c):
    base = BANCA[c % 3]
    return base, c >= 3


def texturas_da_banca():
    for c in range(6):
        base, desb = cor_da_banca(c)
        t = chapa("banca/%d" % c, base, 8, 0.06, 0.1)
        for x in range(0, 16, 3):
            t[:, x, :3] = t[:, x, :3] * 0.78
        t = ferro(t, 1, "banca/%d" % c)
        g.salvar(desbotada(t, "banca/%d" % c) if desb else t, "r2_banca_chapa_%d" % c)
        p = chapa("banca_porta/%d" % c, base, 8, 0.06, 0.1)
        for y in range(1, 16, 2):
            p[y, :, :3] = p[y, :, :3] * 0.8
        p[12:15, 7:9, :3] = (70, 70, 72)
        p[11, 7:9, :3] = (150, 150, 150)
        p = ferro(p, 2, "banca_porta/%d" % c)
        g.salvar(desbotada(p, "banca_porta/%d" % c) if desb else p, "r2_banca_porta_%d" % c)
        f = chapa("banca_faixa/%d" % c, tuple(min(255, v + 40) for v in base), 4, 0.03, 0.0)
        g.salvar(desbotada(f, "banca_faixa/%d" % c, 0.5) if desb else f, "r2_banca_faixa_%d" % c)
    t = chapa("banca_queimada", (44, 34, 28), 14, 0.2, 0.0)
    pontos(t, 30, (90, 60, 40), "banca_queimada")
    pontos(t, 20, (18, 16, 14), "banca_queimada_preto")
    g.salvar(t, "r2_banca_queimada")
    g.salvar(chapa("banca_teto", (70, 72, 74), 8, 0.1, 0.0), "r2_banca_teto")
    g.salvar(chapa("banca_armacao", (58, 60, 62), 8, 0.06, 0.0), "r2_banca_armacao")
    # o expositor do fundo: as prateleiras de arame, quase vazias; poucas revistas desbotadas (nenhuma letra: so a cor da capa)
    t = chapa("expositor", (34, 34, 36), 6, 0.04, 0.0)
    for y in (4, 9, 14):
        t[y, 1:15, :3] = (128, 128, 124)
    r = rng("expositor")
    for k in range(5):
        x = int(r.integers(1, 13))
        y = (3, 8, 13)[k % 3]
        cor = np.array([(180, 80, 70), (80, 120, 170), (200, 180, 90), (120, 160, 110), (170, 110, 160)][k], float) * 0.75 + 50
        t[y - 2:y, x:x + 2, :3] = cor
    g.salvar(t, "r2_banca_expositor")


def pictograma(desenho):
    """O pictograma branco num fundo transparente (sem letra): o onibus, a bicicleta, o patinete."""
    t = vazia()
    b = rgba((236, 234, 226))
    if desenho == 0:
        t[4:11, 3:13] = b
        t[5:7, 4:7] = rgba((60, 70, 80))
        t[5:7, 8:12] = rgba((60, 70, 80))
        t[11:13, 4:6] = b
        t[11:13, 10:12] = b
    elif desenho == 1:
        yy, xx = np.mgrid[0:16, 0:16]
        for cx in (4.5, 11.5):
            d = np.hypot(xx - cx, yy - 10.5)
            t[(d > 1.8) & (d < 3.0)] = b
        for i in range(5):
            t[10 - i, 5 + i] = b
            t[6, 6 + i] = b
        t[5:7, 10:13] = b
    else:
        t[12:14, 3:13] = b
        t[3:12, 11:13] = b
        t[3, 9:13] = b
        yy, xx = np.mgrid[0:16, 0:16]
        for cx in (4, 12):
            t[np.hypot(xx - cx, yy - 13.5) < 1.6] = b
    return t


def texturas_das_pinturas():
    for d in range(3):
        t = pictograma(d)
        g.salvar(t, "r2_pictograma_%d_0" % d)
        a = t.copy()
        r = rng("apagado/%d" % d)
        a[..., 3] = a[..., 3] * (r.random((16, 16)) < 0.55)
        g.salvar(a, "r2_pictograma_%d_1" % d)
    for e in (0, 1):
        q = 0.45 if e else 1.0
        r = rng("zona/%d" % e)
        branco = rgba((232, 230, 220))
        borda = vazia()
        borda[0:2, :] = branco
        canto = vazia()
        canto[0:2, :] = branco
        canto[:, 0:2] = branco
        pic = pictograma(2)
        for t, n in ((borda, "borda"), (canto, "canto"), (pic, "patinete")):
            t = t.copy()
            t[..., 3] = t[..., 3] * (r.random((16, 16)) < q)
            g.salvar(t, "r2_zona_%s_%d" % (n, e))


def texturas_da_estacao():
    for c, cor in enumerate(CORES_DA_FROTA):
        t = chapa("trava/%d" % c, (150, 152, 156), 8, 0.06, 0.1)
        t[5:8, :, :3] = cor
        g.salvar(ferro(t, 1, "trava/%d" % c), "r2_trava_%d" % c)
        t = chapa("totem/%d" % c, (160, 162, 164), 8, 0.06, 0.1)
        t[0:3, :, :3] = cor
        t[13:16, :, :3] = np.array(cor, float) * 0.8
        g.salvar(ferro(t, 1, "totem/%d" % c), "r2_totem_%d" % c)
        t = chapa("recarga/%d" % c, (176, 178, 176), 8, 0.06, 0.15)
        t[2:4, :, :3] = cor
        g.salvar(ferro(t, 1, "recarga/%d" % c), "r2_recarga_%d" % c)
    t = chapa("chapa_base", (96, 98, 100), 10, 0.1, 0.0)
    for x, y in ((2, 2), (13, 2), (2, 13), (13, 13)):
        t[y, x, :3] = (190, 190, 186)
    g.salvar(ferro(t, 2, "chapa_base"), "r2_chapa_base")
    t = chapa("tela", (20, 24, 30), 4, 0.02, 0.0)
    for i in range(4):
        t[2 + i, 10 + i, :3] = (70, 80, 92)
    g.salvar(t, "r2_tela")
    t = g.np.array(t)
    r = rng("tela_quebrada")
    x, y = 6.0, 6.0
    for _ in range(40):
        t[int(y) % 16, int(x) % 16, :3] = (150, 156, 160)
        x += r.random() * 2 - 1
        y += r.random() * 2 - 1
    g.salvar(t, "r2_tela_quebrada")
    t = chapa("painel_solar", (26, 40, 90), 4, 0.02, 0.0)
    for k in range(0, 16, 4):
        t[k, :, :3] = (150, 154, 160)
        t[:, k, :3] = (150, 154, 160)
    g.salvar(t, "r2_painel_solar")
    t = chapa("leitor", (40, 40, 44), 4, 0.02, 0.0)
    t[6:10, 4:12, :3] = (90, 90, 96)
    t[7:9, 6:10, :3] = (210, 210, 200)
    g.salvar(t, "r2_leitor")


PISOS = ["asfalto", "asfalto_rachado", "asfalto_arenoso", "asfalto_empoeirado", "calcada"]


def ferro_fundido(t, x0, y0, d, desloca=0, afunda=False, racha=False, nome=""):
    """A tampa de ferro fundido: o aro, os aneis e a grade de quadradinhos (nenhuma letra), no disco de diametro d."""
    yy, xx = np.mgrid[0:16, 0:16]
    cx, cy = x0 + d / 2 + desloca, y0 + d / 2
    r = np.hypot(xx + 0.5 - cx, yy + 0.5 - cy)
    if desloca:
        # a borda escura do poco aparecendo de um lado
        po = np.hypot(xx + 0.5 - (x0 + d / 2), yy + 0.5 - cy)
        t[po < d / 2, :3] = (14, 12, 12)
    disco = r < d / 2
    base = np.array((62, 58, 56), float)
    t[disco, :3] = base
    xi = (xx // 2 + yy // 2) % 2 == 0
    t[disco & xi, :3] = base * 1.18
    t[disco & (np.abs(r - d / 2 + 0.6) < 0.6), :3] = (40, 36, 34)
    t[disco & (np.abs(r - d / 4) < 0.5), :3] = (44, 40, 38)
    if afunda:
        t[(r >= d / 2) & (r < d / 2 + 1.4), :3] = (26, 24, 24)
    if racha:
        rr = rng("racha/" + nome)
        x, y = cx - 3, cy - 3
        for _ in range(9):
            if 0 <= int(y) < 16 and 0 <= int(x) < 16:
                t[int(y), int(x), :3] = (22, 20, 20)
            x += 0.7 + rr.random() * 0.6
            y += 0.4 + rr.random() * 0.8
    return t


def textura_da_tampa(piso, forma, estado):
    base = carregar(PISOS[piso]).copy()
    t = base
    nome = "%d_%d_%d" % (piso, forma, estado)
    if forma == 0:
        # a tampa de ferro: inteira, rachada, afundada (o anel escuro), deslocada (meio fora, a borda do poco)
        ferro_fundido(t, 2, 2, 12, desloca=3 if estado == 3 else 0, afunda=estado == 2, racha=estado == 1, nome=nome)
        if estado != 2:
            yy, xx = np.mgrid[0:16, 0:16]
            rr = np.hypot(xx - 7.5, yy - 7.5)
            t[(rr > 6.0) & (rr < 7.0), :3] = t[(rr > 6.0) & (rr < 7.0), :3] * 0.7
    elif forma == 1:
        # a grelha da sarjeta: as barras de ferro, os vaos escuros
        t[2:14, 5:11, :3] = (16, 14, 14)
        for y in range(2, 14, 2):
            if not (estado == 2 and y == 8):
                t[y, 5:11, :3] = (70, 66, 62)
        t[2:14, 5, :3] = (52, 50, 48)
        t[2:14, 10, :3] = (52, 50, 48)
        if estado == 1:
            # entupida: a sacola e o papel por cima
            t[3:8, 6:10, :3] = (210, 206, 196)
            t[8:12, 5:9, :3] = (150, 40, 36)
            t[10:13, 8:11, :3] = (120, 104, 80)
    else:
        # a tampa de concreto da caixa da calcada: o quadrado de 8 com a borda de ferro; rachada; aberta e vazia (o buraco escuro)
        t[4:12, 4:12, :3] = (156, 154, 148)
        t[4, 4:12, :3] = (70, 66, 62)
        t[11, 4:12, :3] = (70, 66, 62)
        t[4:12, 4, :3] = (70, 66, 62)
        t[4:12, 11, :3] = (70, 66, 62)
        if estado == 1:
            for i in range(7):
                t[5 + i, 5 + (i * 5) // 7, :3] = (60, 58, 54)
        if estado == 2:
            t[5:11, 5:11, :3] = (20, 18, 18)
            t[6:8, 6:8, :3] = (40, 34, 30)
    t[..., 3] = 255
    return t


def texturas_da_tampa():
    for piso in range(5):
        for forma in range(3):
            for estado in range(4):
                g.salvar(textura_da_tampa(piso, forma, estado), "r2_tampa_%d_%d_%d" % (piso, forma, estado))
    t = chapa("fundo", (70, 64, 58), 18, 0.2, 0.0)
    r = rng("fundo")
    for _ in range(26):
        x, y = int(r.integers(0, 15)), int(r.integers(0, 15))
        t[y:y + 2, x:x + 2, :3] = [(150, 40, 36), (200, 196, 186), (90, 120, 160), (120, 100, 70), (60, 60, 64)][int(r.integers(0, 5))]
    g.salvar(t, "r2_fundo_lixo")
    g.salvar(ferro(chapa("degrau", (88, 84, 80), 8, 0.1, 0.0), 3, "degrau"), "r2_degrau")


def texturas_da_descida():
    t = chapa("latao", (176, 138, 62), 8, 0.05, 0.1)
    r = rng("azinhavre")
    for _ in range(14):
        t[int(r.integers(0, 16)), int(r.integers(0, 16)), :3] = (92, 140, 110)
    for x in range(16):
        t[:, x, :3] = t[:, x, :3] * (0.82 + 0.3 * np.sin(x / 15 * np.pi))
    g.salvar(t, "r2_latao")
    t = vazia()
    yy, xx = np.mgrid[0:16, 0:16]
    rr = np.hypot(xx - 7.5, yy - 7.5)
    t[rr < 7.6] = rgba((30, 30, 32))
    t[(rr < 7.6) & ((xx + yy) % 3 == 0)] = rgba((40, 40, 42))
    t[rr < 1.2] = rgba((60, 60, 62))
    g.salvar(t, "r2_tapete")
    t = chapa("corrimao", (176, 40, 34), 8, 0.06, 0.1)
    g.salvar(ferro(t, 2, "corrimao"), "r2_corrimao")
    g.salvar(chapa("flange", (70, 70, 72), 8, 0.06, 0.0), "r2_flange")


def texturas_do_metro():
    t = chapa("inox", (178, 182, 186), 6, 0.04, 0.12)
    for y in range(0, 16, 2):
        t[y, :, :3] = t[y, :, :3] * 1.04
    g.salvar(t, "r2_inox")
    t = chapa("validador", (24, 28, 34), 4, 0.02, 0.0)
    t[6:10, 5:11, :3] = (200, 200, 190)
    t[7:9, 5:11, :3] = (90, 96, 104)
    g.salvar(t, "r2_validador")
    t = chapa("pictos", (40, 42, 46), 4, 0.02, 0.0)
    for i in range(4):
        t[6 + i, 2 + i, :3] = (70, 120, 80)
        t[9 - i, 2 + i + 3, :3] = (70, 120, 80)
    for i in range(4):
        t[5 + i, 10 + i, :3] = (140, 60, 56)
        t[8 - i, 10 + i, :3] = (140, 60, 56)
    g.salvar(t, "r2_pictos")
    t = chapa("dentro", (30, 30, 32), 6, 0.04, 0.0)
    t[8:14, 3:13, :3] = (70, 72, 76)
    t[9:13, 4:12, :3] = (22, 22, 24)
    g.salvar(t, "r2_catraca_dentro")
    t = vazia()
    t[0:2, :] = rgba((150, 154, 158))
    t[14:16, :] = rgba((150, 154, 158))
    t[:, 0:2] = rgba((150, 154, 158))
    t[:, 14:16] = rgba((150, 154, 158))
    t[7:9, :] = rgba((150, 154, 158))
    t[3:6, 4:7] = rgba((120, 130, 140, 255))
    g.salvar(t, "r2_portao_vidro")
    for c, cor in enumerate(CORES_DAS_LINHAS):
        t = chapa("maquina/%d" % c, (168, 172, 176), 6, 0.05, 0.12)
        t[0:3, :, :3] = cor
        g.salvar(t, "r2_maquina_%d" % c)
    t = chapa("teclado", (60, 62, 66), 4, 0.02, 0.0)
    for i in range(3):
        for j in range(3):
            t[3 + 3 * j:5 + 3 * j, 3 + 3 * i:5 + 3 * i, :3] = (150, 152, 150)
    t[13, 2:14, :3] = (20, 20, 22)
    g.salvar(t, "r2_teclado")
    t = chapa("frente_aberta", (40, 40, 42), 6, 0.04, 0.0)
    t[4:12, 3:13, :3] = (24, 24, 26)
    t[11, 3:13, :3] = (90, 92, 96)
    g.salvar(t, "r2_maquina_aberta")
    # sem a frente (a 2ª rodada de fotos, 30/10/2026: a de antes parecia os botões da inteira): o oco escuro, a placa verde do circuito e os
    # fios soltos pendurados, sem tela nem teclado
    t = chapa("sem_frente", (22, 22, 24), 6, 0.05, 0.0)
    t[0, :, :3] = (90, 92, 96)
    t[15, :, :3] = (90, 92, 96)
    t[:, 0, :3] = (90, 92, 96)
    t[:, 15, :3] = (90, 92, 96)
    t[2:7, 3:9, :3] = (40, 96, 52)
    t[3:6, 4:8, :3] = (56, 120, 66)
    for k, (cor, col, de, ate) in enumerate([((180, 40, 30), 10, 2, 12), ((40, 80, 170), 12, 3, 9), ((220, 200, 60), 5, 8, 14)]):
        t[de:ate, col, :3] = cor
    g.salvar(t, "r2_maquina_sem_frente")
    t = np.zeros((16, 16, 4), float)
    t[..., :3] = (150, 170, 176)
    t[..., 3] = 110
    t[0, :, 3] = 220
    t[15, :, 3] = 220
    g.salvar(t, "r2_guiche_vidro")
    tt = t.copy()
    r = rng("guiche_trincado")
    x, y = 4.0, 3.0
    for _ in range(36):
        tt[int(y) % 16, int(x) % 16] = (230, 236, 240, 230)
        x += r.random() * 1.6 - 0.5
        y += r.random() * 1.6 - 0.5
    g.salvar(tt, "r2_guiche_trincado")
    t = vazia()
    yy, xx = np.mgrid[0:16, 0:16]
    rr = np.hypot(xx - 7.5, yy - 7.5)
    t[(rr < 7.5) & ((xx + yy) % 2 == 0)] = rgba((150, 152, 156))
    t[(rr > 6.6) & (rr < 7.5)] = rgba((120, 122, 126))
    g.salvar(t, "r2_guiche_furo")
    g.salvar(chapa("moldura", (110, 112, 116), 6, 0.06, 0.0), "r2_moldura")


SANFONADO = [(116, 118, 120), (52, 96, 64), (34, 34, 36)]


def texturas_do_sanfonado():
    for c, cor in enumerate(SANFONADO):
        for n, denso in (("x", False), ("denso", True)):
            t = vazia()
            passo = 2 if denso else 4
            for x in range(0, 16, passo):
                t[:, x] = rgba(cor)
            for k in range(0, 16, 8 if not denso else 4):
                for i in range(16):
                    t[(i + k) % 16, i] = rgba(cor)
                    t[(k - i) % 16, i] = rgba(cor)
            t = g.ferrugem(t, 2, "r2/sanf/%s/%d" % (n, c))
            g.salvar(t, "r2_sanfonado_%s_%d" % (n, c))
        t = vazia()
        for x in range(0, 16):
            if x % 2 == 0 or x > 11:
                t[:, x] = rgba(cor)
        g.salvar(g.ferrugem(t, 2, "r2/sanf/feixe/%d" % c), "r2_sanfonado_feixe_%d" % c)
    t = chapa("trilho_sanf", (80, 82, 84), 8, 0.06, 0.0)
    g.salvar(ferro(t, 2, "trilho_sanf"), "r2_sanfonado_trilho")
    t = chapa("cadeado", (150, 128, 60), 6, 0.04, 0.0)
    t[0:6, 4:12, :3] = (130, 132, 136)
    t[2:6, 6:10, :3] = (40, 40, 40)
    g.salvar(t, "r2_cadeado")


# --------------------------------------------------------------------------------------------- a calcada de cada lote
LADRILHO_CORES = [((214, 196, 170), (152, 46, 38)), ((220, 204, 160), (190, 140, 40)), ((196, 196, 192), (76, 78, 82))]
TERRAS = [(186, 150, 104), (138, 132, 124), (140, 112, 84), (100, 78, 58)]


def ladrilho(desenho, cor):
    claro, escuro = (np.array(c, float) for c in LADRILHO_CORES[cor])
    t = np.zeros((16, 16, 3), float) + claro
    for oy in (0, 8):
        for ox in (0, 8):
            yy, xx = np.mgrid[0:8, 0:8]
            m = np.zeros((8, 8), bool)
            if desenho == 0:
                # as quatro folhas
                for cx, cy in ((3.5, 1.5), (3.5, 5.5), (1.5, 3.5), (5.5, 3.5)):
                    m |= np.hypot(xx - cx, yy - cy) < 1.5
            elif desenho == 1:
                m |= np.hypot(xx - 3.5, yy - 3.5) < 1.6
                for cx, cy in ((0, 0), (7, 0), (0, 7), (7, 7)):
                    m |= np.hypot(xx - cx, yy - cy) < 1.2
            elif desenho == 2:
                m |= np.abs(xx - 3.5) + np.abs(yy - 3.5) < 2.6
            else:
                m |= (xx + yy) % 4 < 2
            t[oy:oy + 8, ox:ox + 8][m] = escuro
    t[7, :] = t[7, :] * 0.8
    t[15, :] = t[15, :] * 0.8
    t[:, 7] = t[:, 7] * 0.8
    t[:, 15] = t[:, 15] * 0.8
    r = rng("ladrilho/%d/%d" % (desenho, cor))
    return t * (0.94 + 0.08 * r.random((16, 16, 1)))


def pedra_portuguesa(ondas):
    t = np.zeros((16, 16, 3), float)
    r = rng("pedra/%d" % ondas)
    for y in range(0, 16, 2):
        for x in range(0, 16, 2):
            if ondas:
                preta = abs(np.sin((x + 1) / 16 * 2 * np.pi) * 4 + 8 - (y + 1)) < 2.2
            else:
                preta = abs((x + 1) - 8) + abs((y + 1) - 8) in (6, 8) or (x in (6, 8) and y in (6, 8))
            c = np.array((44, 44, 46) if preta else (226, 222, 210), float) * (0.9 + 0.15 * r.random())
            t[y:y + 2, x:x + 2] = c
            t[y + 1, x:x + 2] = t[y + 1, x:x + 2] * 0.86
            t[y:y + 2, x + 1] = t[y:y + 2, x + 1] * 0.92
    return t


def material_da_calcada(m):
    if m < 12:
        return ladrilho(m // 3, m % 3)
    if m == 12:
        return pedra_portuguesa(True)
    if m == 13:
        return pedra_portuguesa(False)
    r = rng("mat/%d" % m)
    if m == 14:
        t = np.zeros((16, 16, 3), float) + (168, 74, 52)
        t = t * (0.92 + 0.1 * r.random((16, 16, 1)))
        t[7, :] = (110, 96, 86)
        t[15, :] = (110, 96, 86)
        t[0:8, 7] = (110, 96, 86)
        t[8:16, 15] = (110, 96, 86)
        return t
    if m == 15:
        t = np.zeros((16, 16, 3), float) + (128, 126, 120)
        cores = [(170, 70, 50), (200, 170, 60), (40, 38, 38), (176, 90, 64)]
        for k in range(16):
            x, y = int(r.integers(0, 14)), int(r.integers(0, 14))
            w, h = int(r.integers(2, 5)), int(r.integers(2, 4))
            t[y:y + h, x:x + w] = cores[k % 4]
        return t
    if m == 16:
        t = np.zeros((16, 16, 3), float) + (150, 148, 142)
        t = t * (0.94 + 0.07 * r.random((16, 16, 1)))
        t[0, :] = (104, 102, 98)
        t[8, :] = (110, 108, 104)
        t[:, 0] = (104, 102, 98)
        return t
    base = np.array(TERRAS[m - 17], float)
    t = np.zeros((16, 16, 3), float) + base
    t = t * (0.86 + 0.2 * r.random((16, 16, 1)))
    for _ in range(10):
        t[int(r.integers(0, 16)), int(r.integers(0, 16))] = base * 0.7
    return t


def desgaste(t, d, nome):
    t = t.copy()
    r = rng("desgaste/%s/%d" % (nome, d))
    if d == 1:
        # as pecas que faltam: os buracos com a areia de baixo
        for _ in range(3):
            x, y = int(r.integers(0, 14)), int(r.integers(0, 14))
            t[y:y + 2, x:x + 2] = (150, 132, 104)
            t[y + 1, x:x + 2] = (120, 104, 82)
    elif d == 2:
        x, y = float(r.integers(1, 5)), float(r.integers(1, 5))
        for _ in range(16):
            if 0 <= int(y) < 16 and 0 <= int(x) < 16:
                t[int(y), int(x)] = t[int(y), int(x)] * 0.45
            x += 0.6 + r.random() * 0.7
            y += 0.3 + r.random() * 0.9
    elif d == 3:
        # o remendo de cimento
        x, y = int(r.integers(2, 8)), int(r.integers(2, 9))
        w, h = int(r.integers(5, 8)), int(r.integers(4, 6))
        t[y:y + h, x:x + w] = (146, 144, 138)
        t[y:y + h, x] = (120, 118, 112)
        t[y + h - 1, x:x + w] = (124, 122, 116)
    return t


def texturas_da_calcada():
    for m in range(21):
        base = material_da_calcada(m)
        for d in range(4):
            g.salvar(desgaste(base, d, str(m)), "r2_calcada_%d_%d" % (m, d))


# =================================================================================================== os modelos
def com_y(variantes, chave, n, extra=None):
    for f, y in FACINGS.items():
        variantes[chave(f)] = variante(n, y)


def escrever_estados(nome, variantes):
    g.escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


def plano_norte(de, ate, textura, uv=(0, 0, 16, 16)):
    return {"from": list(de), "to": list(ate), "faces": {"north": {"texture": "#" + textura, "uv": list(uv)},
                                                          "south": {"texture": "#" + textura, "uv": [uv[2], uv[1], uv[0], uv[3]]}}}


def plano_cima(de, ate, textura):
    return {"from": list(de), "to": list(ate), "faces": {"up": {"texture": "#" + textura, "uv": [0, 0, 16, 16]},
                                                          "down": {"texture": "#" + textura, "uv": [0, 0, 16, 16]}}}


def girar(els, eixo, angulo, origem):
    for e in els:
        e["rotation"] = {"origin": list(origem), "axis": eixo, "angle": angulo}
    return els


def modelos_da_sirene():
    v = {}
    for forma in range(5):
        for f in (1, 2, 3):
            corpo = "corpo"
            if forma in (0, 1):
                els = [caixa((7, 0, 7), (9, 4, 9), corpo), caixa((5, 4, 5), (11, 9, 11), corpo), caixa((6.5, 9, 6.5), (9.5, 11, 9.5), corpo)]
                cornetas = [((6, 4.5, 0), (10, 8.5, 5), "n"), ((11, 4.5, 6), (16, 8.5, 10), "e"), ((6, 4.5, 11), (10, 8.5, 16), "s"),
                            ((0, 4.5, 6), (5, 8.5, 10), "w")]
                if forma == 1:
                    cornetas = cornetas[:3]
                for de, ate, boca in cornetas:
                    el = caixa(de, ate, corpo)
                    el["faces"][{"n": "north", "e": "east", "s": "south", "w": "west"}[boca]] = {"texture": "#boca"}
                    els.append(el)
            elif forma == 2:
                els = [caixa((7, 0, 7), (9, 2, 9), "corpo"), caixa((4, 2, 4), (12, 8, 12), "cogumelo"), caixa((3, 8, 3), (13, 10, 13), "corpo"),
                       caixa((6, 10, 6), (10, 11, 10), "corpo")]
            elif forma == 3:
                els = [caixa((4, 0, 5), (12, 6, 11), corpo)]
                for de, ate, boca in (((0, 1, 6), (4, 5, 10), "west"), ((12, 1, 6), (16, 5, 10), "east"), ((6, 1, 0), (10, 5, 5), "north"),
                                      ((6, 6, 6), (10, 8, 10), "up")):
                    el = caixa(de, ate, corpo)
                    el["faces"][boca] = {"texture": "#boca"}
                    els.append(el)
            else:
                el = caixa((5, 0, 3), (11, 5, 11), "corpo")
                el["faces"]["north"] = {"texture": "#boca"}
                els = [el]
            n = "sirene_de_alerta_%d_%d" % (forma, f)
            modelo(n, {"corpo": tex("r2_sirene_corpo_%d" % f), "cogumelo": tex("r2_sirene_cogumelo_%d" % f), "boca": tex("r2_sirene_boca")}, els,
                   "r2_sirene_corpo_%d" % f)
            com_y(v, lambda fc, forma=forma, f=f: "facing=%s,ferrugem=%d,forma=%d" % (fc, f, forma), n)
    escrever_estados("sirene_de_alerta", v)
    item("sirene_de_alerta", "sirene_de_alerta_0_1")
    v = {}
    for estado in (0, 1):
        els = [caixa((6, 0, 6), (10, 16, 10), "poste"), caixa((4, 3, 1), (12, 13, 6), "chapa")]
        if estado == 1:
            els[1]["faces"]["north"] = {"texture": "#dentro"}
            els.append(caixa((3.5, 3, -4), (4, 13, 1), "chapa"))
        n = "caixa_de_comando_%d" % estado
        modelo(n, {"poste": tex("poste"), "chapa": tex("r2_caixa_chapa"), "dentro": tex("r2_caixa_aberta")}, els, "r2_caixa_chapa")
        com_y(v, lambda fc, estado=estado: "estado=%d,facing=%s" % (estado, fc), n)
    escrever_estados("caixa_de_comando", v)
    item("caixa_de_comando", "caixa_de_comando_0")


def elementos_da_banca(parte, cima, estado):
    col, frente = parte % 3, parte < 3
    els = []
    queimada = estado == 3
    parede = "queimada" if queimada else "chapa"
    alto = 13 if cima else 16
    if estado == 4:
        # so a armacao: os cantos e o quadro do teto
        for x0 in ((0,) if col == 0 else ()) + ((14,) if col == 2 else ()):
            z0 = 0 if frente else 14
            els.append(caixa((x0, 0, z0), (x0 + 2, alto, z0 + 2), "armacao"))
        if cima:
            if frente:
                els.append(caixa((0, 13, 0), (16, 15, 1), "armacao"))
            else:
                els.append(caixa((0, 13, 15), (16, 15, 16), "armacao"))
            if col == 0:
                els.append(caixa((0, 13, 0), (1, 15, 16), "armacao"))
            if col == 2:
                els.append(caixa((15, 13, 0), (16, 15, 16), "armacao"))
        return els or [caixa((7.5, 0, 7.5), (8.5, 0.5, 8.5), "armacao")]
    if col == 0:
        els.append(caixa((0, 0, 0), (2, alto, 16), parede))
    if col == 2:
        els.append(caixa((14, 0, 0), (16, alto, 16), parede))
    if not frente:
        els.append(caixa((0, 0, 14), (16, alto, 16), parede))
        if estado in (1, 2, 3):
            els.append(plano_norte((2, 1, 13.9), (14, alto - 1, 13.9), "expositor"))
    else:
        fechada = estado == 0 or queimada or estado == 2 and col != 1
        if fechada:
            els.append(caixa((0, 0, 0), (16, alto if not cima else 10, 1.5), "queimada" if queimada else "porta"))
        if cima:
            els.append(caixa((0, 10, -0.5), (16, 13, 0), "queimada" if queimada else "faixa"))
            if estado in (1, 2) and not (estado == 2 and col != 1):
                # a porta de fole erguida: o toldo da frente
                els += girar([caixa((0, 12, -7), (16, 13, 0), "porta")], "x", 22.5, (8, 13, 0))
        if estado == 1 and not cima and col in (0, 2):
            # as portas do lado abertas como expositores
            x = -6 if col == 0 else 16
            els.append(caixa((x, 1, 0.5), (x + 6, 15, 1.5), "porta"))
    if cima:
        x0 = -1 if col == 0 else 0
        x1 = 17 if col == 2 else 16
        z0 = -1 if frente else 0
        z1 = 17 if not frente else 16
        els.append(caixa((x0, 13, z0), (x1, 15, z1), "queimada" if queimada else "teto"))
    return els or [caixa((7.5, 0, 7.5), (8.5, 0.5, 8.5), parede)]


def modelos_da_banca():
    v = {}
    for c in range(6):
        texturas = {"chapa": tex("r2_banca_chapa_%d" % c), "porta": tex("r2_banca_porta_%d" % c), "faixa": tex("r2_banca_faixa_%d" % c),
                    "queimada": tex("r2_banca_queimada"), "teto": tex("r2_banca_teto"), "armacao": tex("r2_banca_armacao"),
                    "expositor": tex("r2_banca_expositor")}
        for parte in range(6):
            for cima in (False, True):
                for estado in range(5):
                    n = "banca_de_jornal_%d_%d_%d_%d" % (parte, int(cima), estado, c)
                    modelo(n, texturas, elementos_da_banca(parte, cima, estado), "r2_banca_chapa_%d" % c)
                    com_y(v, lambda fc, parte=parte, cima=cima, estado=estado, c=c: "cima=%s,cor=%d,estado=%d,facing=%s,parte=%d" % (
                        "true" if cima else "false", c, estado, fc, parte), n)
        n = "banca_de_jornal_porta_%d" % c
        modelo(n, texturas, [caixa((0, 0, 0), (16, 1, 16), "porta")], "r2_banca_porta_%d" % c)
        for cima in (False, True):
            for estado in range(5):
                com_y(v, lambda fc, cima=cima, estado=estado, c=c: "cima=%s,cor=%d,estado=%d,facing=%s,parte=6" % (
                    "true" if cima else "false", c, estado, fc), n)
    escrever_estados("banca_de_jornal", v)
    item("banca_de_jornal", "banca_de_jornal_1_0_0_0")


def modelos_das_pinturas():
    v = {}
    for d in range(3):
        for e in (0, 1):
            n = "pictograma_pintado_%d_%d" % (d, e)
            modelo(n, {"p": tex("r2_pictograma_%d_%d" % (d, e))}, [plano_norte((1, 1, 15.9), (15, 15, 15.9), "p")], "r2_pictograma_%d_0" % d)
            com_y(v, lambda fc, d=d, e=e: "desenho=%d,estado=%d,facing=%s" % (d, e, fc), n)
    escrever_estados("pictograma_pintado", v)
    g.escrever(os.path.join(ASSETS, "models", "item"), "pictograma_pintado", {"parent": "minecraft:item/generated",
                                                                               "textures": {"layer0": tex("r2_pictograma_0_0")}})
    v = {}
    nomes = ["borda", "canto", "patinete"]
    for forma in range(3):
        for e in (0, 1):
            for laje in (False, True):
                y = -7.9 if laje else 0.1
                n = "pintura_no_chao_%d_%d_%d" % (forma, e, int(laje))
                modelo(n, {"p": tex("r2_zona_%s_%d" % (nomes[forma], e))}, [plano_cima((0, y, 0), (16, y, 16), "p")], "r2_zona_borda_0")
                com_y(v, lambda fc, forma=forma, e=e, laje=laje: "estado=%d,facing=%s,forma=%d,laje=%s" % (e, fc, forma, "true" if laje else "false"), n)
    escrever_estados("pintura_no_chao", v)
    g.escrever(os.path.join(ASSETS, "models", "item"), "pintura_no_chao", {"parent": "minecraft:item/generated",
                                                                            "textures": {"layer0": tex("r2_zona_patinete_0")}})


def modelos_da_estacao():
    v = {}
    for e in range(3):
        for c in range(4):
            els = [caixa((0, 0, 5), (16, 2, 11), "chapa")]
            if e < 2:
                els += [caixa((7, 2, 6), (9, 12, 10), "aco"), caixa((7.5, 11, 5.9), (8.5, 11.5, 6), "tela", "n")]
                els.append(caixa((6.5, 6, 3), (9.5, 10 if e == 0 else 8, 6), "aco"))
            n = "trava_de_bicicleta_%d_%d" % (e, c)
            modelo(n, {"chapa": tex("r2_chapa_base"), "aco": tex("r2_trava_%d" % c), "tela": tex("r2_tela")}, els, "r2_trava_%d" % c)
            com_y(v, lambda fc, e=e, c=c: "cor=%d,estado=%d,facing=%s" % (c, e, fc), n)
    escrever_estados("trava_de_bicicleta", v)
    item("trava_de_bicicleta", "trava_de_bicicleta_0_0")
    v = {}
    for cima in (False, True):
        for e in range(4):
            for c in range(4):
                tx = {"corpo": tex("r2_totem_%d" % c), "tela": tex("r2_tela_quebrada" if e == 1 else "r2_tela"), "painel": tex("r2_painel_solar"),
                      "chapa": tex("r2_chapa_base"), "leitor": tex("r2_leitor")}
                if e == 3:
                    els = [caixa((3, 0, 0), (13, 6, 16), "corpo"), plano_cima((4, 6.01, 3), (12, 6.01, 12), "tela")] if cima else [
                        caixa((2, 0, 2), (14, 2, 14), "chapa"), caixa((4, 2, 6), (12, 4, 10), "corpo")]
                elif cima:
                    els = [caixa((3, 0, 5), (13, 12, 11), "corpo"), plano_norte((4, 3, 4.95), (12, 10, 4.95), "tela")]
                    if e != 2:
                        els += girar([caixa((2, 12, 4), (14, 13, 12), "painel")], "x", 22.5, (8, 12.5, 8))
                    else:
                        els.append(caixa((7, 12, 7), (9, 13, 9), "corpo"))
                else:
                    els = [caixa((3, 0, 5), (13, 16, 11), "corpo"), plano_norte((5, 8, 4.95), (11, 12, 4.95), "leitor")]
                n = "totem_de_aluguel_%d_%d_%d" % (int(cima), e, c)
                modelo(n, tx, els, "r2_totem_%d" % c)
                com_y(v, lambda fc, cima=cima, e=e, c=c: "cima=%s,cor=%d,estado=%d,facing=%s" % ("true" if cima else "false", c, e, fc), n)
    escrever_estados("totem_de_aluguel", v)
    item("totem_de_aluguel", "totem_de_aluguel_1_0_0")
    v = {}
    for e in (0, 1):
        for c in range(4):
            els = [caixa((6, 0, 6), (10, 14, 10), "corpo"), caixa((6.5, 9, 5.9), (9.5, 12, 6), "tela", "n")]
            if e == 1:
                girar(els, "x", 22.5, (8, 0, 8))
            n = "poste_de_recarga_%d_%d" % (e, c)
            modelo(n, {"corpo": tex("r2_recarga_%d" % c), "tela": tex("r2_tela")}, els, "r2_recarga_%d" % c)
            com_y(v, lambda fc, e=e, c=c: "cor=%d,estado=%d,facing=%s" % (c, e, fc), n)
    escrever_estados("poste_de_recarga", v)
    item("poste_de_recarga", "poste_de_recarga_0_0")


def modelos_da_tampa():
    v = {}
    for piso in range(5):
        for forma in range(3):
            for estado in range(4):
                n = "tampa_de_bueiro_%d_%d_%d" % (piso, forma, estado)
                g.escrever(os.path.join(ASSETS, "models", "block"), n, {"parent": "minecraft:block/cube_bottom_top", "textures": {
                    "top": tex("r2_tampa_%d_%d_%d" % (piso, forma, estado)), "bottom": tex(PISOS[piso]), "side": tex(PISOS[piso]),
                    "particle": tex(PISOS[piso])}})
                com_y(v, lambda fc, piso=piso, forma=forma, estado=estado: "estado=%d,facing=%s,forma=%d,piso=%d" % (estado, fc, forma, piso), n)
    escrever_estados("tampa_de_bueiro", v)
    item("tampa_de_bueiro", "tampa_de_bueiro_0_0_0")
    v = {}
    for e in (0, 1):
        if e == 0:
            els = [caixa((0, 0, 0), (16, 3, 16), "lixo"), caixa((3, 3, 4), (8, 5, 9), "lixo"), caixa((9, 3, 9), (13, 4, 13), "lixo")]
        else:
            els = [caixa((3, 6, 13), (13, 8, 15), "degrau"), caixa((3, 6, 15), (4, 8, 16), "degrau"), caixa((12, 6, 15), (13, 8, 16), "degrau")]
        n = "fundo_de_bueiro_%d" % e
        modelo(n, {"lixo": tex("r2_fundo_lixo"), "degrau": tex("r2_degrau")}, els, "r2_fundo_lixo")
        com_y(v, lambda fc, e=e: "estado=%d,facing=%s" % (e, fc), n)
    escrever_estados("fundo_de_bueiro", v)
    item("fundo_de_bueiro", "fundo_de_bueiro_0")


def corrimao(torto=False):
    els = []
    for x, z in ((0, 0), (15, 0), (0, 15), (15, 15)):
        els.append(caixa((x, 0, z), (x + 1, 15, z + 1), "corrimao"))
    for y in (7, 14):
        els += [caixa((0, y, 1), (1, y + 1, 15), "corrimao"), caixa((15, y, 1), (16, y + 1, 15), "corrimao"), caixa((1, y, 15), (15, y + 1, 16), "corrimao")]
    if torto:
        girar(els[1:2] + els[5:6] + els[8:9], "z", -22.5, (16, 0, 8))
    return els


def modelos_da_descida():
    v = {}
    cano = caixa((7, 0, 7), (9, 16, 9), "latao")
    for forma in range(8):
        if forma == 0:
            els = [dict(cano)]
        elif forma == 1:
            els = [caixa((2, 0, 2), (14, 1, 14), "tapete"), caixa((7, 1, 7), (9, 16, 9), "latao")]
        elif forma == 2:
            els = [caixa((2, 0, 2), (14, 1, 14), "tapete")]
        elif forma in (3, 5):
            els = corrimao(forma == 5) + [caixa((7, 0, 7), (9, 16, 9), "latao")]
        elif forma == 4:
            els = corrimao()
        elif forma == 6:
            els = [caixa((7, 0, 7), (9, 15, 9), "latao"), caixa((5.5, 15, 5.5), (10.5, 16, 10.5), "flange")]
        else:
            els = [caixa((7, 0, 0), (9, 2, 16), "latao")]
        n = "poste_de_descida_%d" % forma
        modelo(n, {"latao": tex("r2_latao"), "tapete": tex("r2_tapete"), "corrimao": tex("r2_corrimao"), "flange": tex("r2_flange")}, els, "r2_latao")
        com_y(v, lambda fc, forma=forma: "facing=%s,forma=%d" % (fc, forma), n)
    escrever_estados("poste_de_descida", v)
    item("poste_de_descida", "poste_de_descida_1")


def modelos_do_metro():
    v = {}
    tx = {"inox": tex("r2_inox"), "validador": tex("r2_validador"), "pictos": tex("r2_pictos"), "dentro": tex("r2_catraca_dentro"),
          "chapa": tex("r2_chapa_base")}
    for e in range(6):
        if e == 4:
            els = [caixa((0, 0, 1), (5, 1, 15), "chapa"), caixa((1, 1, 3), (2, 2, 4), "inox"), caixa((3, 1, 12), (4, 2, 13), "inox")]
        elif e == 5:
            els = [caixa((0, 0, 1), (15, 5, 15), "inox"), plano_cima((1, 5.01, 4), (5, 5.01, 12), "validador")]
        else:
            ped = caixa((0, 0, 1), (5, 15, 15), "inox")
            ped["faces"]["north"] = {"texture": "#pictos"}
            ped["faces"]["up"] = {"texture": "#validador"}
            if e == 3:
                ped["faces"]["east"] = {"texture": "#dentro"}
            els = [ped, caixa((5, 9, 7), (6, 11, 9), "inox")]
            if e == 0:
                els.append(caixa((6, 9.5, 7.5), (13, 10.5, 8.5), "inox"))
            elif e == 1:
                els.append(caixa((5.5, 3, 7.5), (6.5, 9.5, 8.5), "inox"))
            elif e == 3:
                els += girar([caixa((5, 2, 2), (5.5, 13, 14), "inox")], "z", -22.5, (5, 2, 8))
        n = "catraca_%d" % e
        modelo(n, tx, els, "r2_inox")
        com_y(v, lambda fc, e=e: "estado=%d,facing=%s" % (e, fc), n)
    escrever_estados("catraca", v)
    item("catraca", "catraca_0")
    v = {}
    for e in range(3):
        els = [caixa((0, 0, 7), (2, 16, 9), "inox")]
        if e == 0:
            els.append(caixa((2, 0, 7.5), (16, 14, 8.5), "vidro"))
        elif e == 1:
            els.append(caixa((0.5, 0, 9), (1.5, 14, 23), "vidro"))
        else:
            els.append(plano_cima((2, 0.6, 2), (16, 0.6, 14), "vidro"))
            els.append(caixa((2, 0, 2), (16, 0.5, 3), "inox"))
        n = "portao_de_servico_%d" % e
        modelo(n, {"inox": tex("r2_inox"), "vidro": tex("r2_portao_vidro")}, els, "r2_inox")
        com_y(v, lambda fc, e=e: "estado=%d,facing=%s" % (e, fc), n)
    escrever_estados("portao_de_servico", v)
    item("portao_de_servico", "portao_de_servico_0")
    v = {}
    for cima in (False, True):
        for e in range(5):
            for c in range(4):
                txm = {"corpo": tex("r2_maquina_%d" % c), "tela": tex("r2_tela_quebrada" if e == 1 else "r2_tela"), "teclado": tex("r2_teclado"),
                       "aberta": tex("r2_maquina_aberta"), "sem": tex("r2_maquina_sem_frente"), "leitor": tex("r2_leitor")}
                if e == 3:
                    els = [caixa((1, 0, 0), (15, 8, 16), "corpo")] if not cima else [caixa((1, 0, 0), (15, 8, 12), "corpo"),
                                                                                    caixa((0.5, 0, 12), (15.5, 9, 13), "corpo")]
                elif not cima:
                    corpo = caixa((1, 0, 4), (15, 16, 12), "corpo")
                    corpo["faces"]["north"] = {"texture": "#" + ("aberta" if e == 2 else "sem" if e == 4 else "leitor")}
                    els = [corpo]
                    if e not in (2, 4):
                        els += [caixa((4, 3, 3), (12, 5, 4), "corpo"), plano_norte((4, 11, 3.95), (12, 15, 3.95), "teclado")]
                    if e == 2:
                        els.append(caixa((0, 0, -9), (1, 16, 4), "corpo"))
                else:
                    corpo = caixa((1, 0, 4), (15, 12, 12), "corpo")
                    if e == 4:
                        corpo["faces"]["north"] = {"texture": "#sem"}
                    els = [corpo, caixa((0.5, 12, 3), (15.5, 13, 12), "corpo")]
                    if e != 4:
                        els.append(plano_norte((3, 3, 3.95), (13, 10, 3.95), "tela"))
                n = "maquina_de_bilhetes_%d_%d_%d" % (int(cima), e, c)
                modelo(n, txm, els, "r2_maquina_%d" % c)
                com_y(v, lambda fc, cima=cima, e=e, c=c: "cima=%s,cor=%d,estado=%d,facing=%s" % ("true" if cima else "false", c, e, fc), n)
    escrever_estados("maquina_de_bilhetes", v)
    item("maquina_de_bilhetes", "maquina_de_bilhetes_1_0_0")
    v = {}
    for cima in (False, True):
        for e in range(3):
            vid = "r2_guiche_trincado" if e == 1 else "r2_guiche_vidro"
            els = []
            if e < 2:
                els.append(caixa((0, 0, 7.5), (16, 16, 8.5), "vidro", "ns"))
            if not cima:
                els += [caixa((0, 0, 7), (16, 1, 9), "moldura"), caixa((5, 0, 6), (11, 2, 10), "moldura")]
            elif e < 2:
                els.append(plano_norte((5, 1, 7.4), (11, 7, 7.4), "furo"))
            if not els:
                els = [caixa((0, 15, 7.5), (16, 16, 8.5), "moldura")]
            n = "guiche_%d_%d" % (int(cima), e)
            modelo(n, {"vidro": tex(vid), "moldura": tex("r2_moldura"), "furo": tex("r2_guiche_furo")}, els, "r2_moldura")
            com_y(v, lambda fc, cima=cima, e=e: "cima=%s,estado=%d,facing=%s" % ("true" if cima else "false", e, fc), n)
    escrever_estados("guiche", v)
    item("guiche", "guiche_0_0")


def elementos_do_sanfonado(parte, linha, e):
    if e == 4:
        return [plano_cima((0, 0.5, 0), (16, 0.5, 16), "x"), caixa((0, 0, 0), (16, 0.4, 1), "trilho")]
    els = []
    if e == 2:
        if parte == 2:
            els.append(caixa((12, 0, 6), (16, 16, 10), "feixe"))
        if linha == 2:
            els.append(caixa((0, 14, 7), (16, 16, 9), "trilho"))
        return els or [caixa((0, 0, 7.5), (16, 0.5, 8.5), "trilho")]
    if e == 3 and parte == 1:
        els += girar([plano_norte((0, 0, 8), (8, 16, 8), "x")], "y", 22.5, (0, 8, 8))
        els += girar([plano_norte((8, 0, 8), (16, 16, 8), "x")], "y", -22.5, (16, 8, 8))
    else:
        els.append(plano_norte((0, 0, 8), (16, 16, 8), "denso" if e == 1 else "x"))
    if linha == 2:
        els.append(caixa((0, 14, 7), (16, 16, 9), "trilho"))
    if linha == 0:
        els.append(caixa((0, 0, 7), (16, 1, 9), "trilho"))
    if parte == 0 and e in (0, 5) and linha == 1 or parte == 0 and e in (0, 5) and linha == 0:
        els.append(caixa((0, 6, 6.5), (2, 9, 9.5), "cadeado") if e == 0 else caixa((0.5, 1, 6.6), (1.5, 8, 7.4), "trilho"))
    return els


def modelos_do_sanfonado():
    v = {}
    for c in range(3):
        tx = {"x": tex("r2_sanfonado_x_%d" % c), "denso": tex("r2_sanfonado_denso_%d" % c), "feixe": tex("r2_sanfonado_feixe_%d" % c),
              "trilho": tex("r2_sanfonado_trilho"), "cadeado": tex("r2_cadeado")}
        for parte in range(3):
            for linha in range(3):
                for e in range(6):
                    n = "portao_sanfonado_%d_%d_%d_%d" % (parte, linha, e, c)
                    modelo(n, tx, elementos_do_sanfonado(parte, linha, e), "r2_sanfonado_trilho")
                    com_y(v, lambda fc, parte=parte, linha=linha, e=e, c=c: "cor=%d,estado=%d,facing=%s,linha=%d,parte=%d" % (c, e, fc, linha, parte), n)
    escrever_estados("portao_sanfonado", v)
    item("portao_sanfonado", "portao_sanfonado_1_1_0_0")


def modelos_da_calcada():
    v = {}
    vl = {}
    for m in range(21):
        for d in range(4):
            t = tex("r2_calcada_%d_%d" % (m, d))
            n = "calcada_do_lote_%d_%d" % (m, d)
            g.escrever(os.path.join(ASSETS, "models", "block"), n, {"parent": "minecraft:block/cube_all", "textures": {"all": t}})
            g.escrever(os.path.join(ASSETS, "models", "block"), "laje_da_" + n, {"parent": "minecraft:block/slab",
                                                                                  "textures": {"bottom": t, "top": t, "side": t}})
            g.escrever(os.path.join(ASSETS, "models", "block"), "laje_da_" + n + "_top", {"parent": "minecraft:block/slab_top",
                                                                                           "textures": {"bottom": t, "top": t, "side": t}})
            v["desgaste=%d,material=%d" % (d, m)] = {"model": NS + "block/" + n}
            for tipo, mod in (("bottom", "laje_da_" + n), ("top", "laje_da_" + n + "_top"), ("double", n)):
                for w in ("false", "true"):
                    vl["desgaste=%d,material=%d,type=%s,waterlogged=%s" % (d, m, tipo, w)] = {"model": NS + "block/" + mod}
    escrever_estados("calcada_do_lote", v)
    escrever_estados("laje_da_calcada_do_lote", vl)
    item("calcada_do_lote", "calcada_do_lote_12_0")
    item("laje_da_calcada_do_lote", "laje_da_calcada_do_lote_0_0")


def lajes_no_loot():
    """A laje dupla solta duas (o loot da laje do jogo)."""
    g.escrever(LOOT, "laje_da_calcada_do_lote", {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [
        {"type": "minecraft:item", "name": NS + "laje_da_calcada_do_lote", "functions": [{"function": "minecraft:set_count", "count": 2.0,
                                                                                            "add": False, "conditions": [
                {"condition": "minecraft:block_state_property", "block": NS + "laje_da_calcada_do_lote", "properties": {"type": "double"}}]},
                                                                                           {"function": "minecraft:explosion_decay"}]}]}]})


def nomes_e_tags():
    for arquivo, i in (("pt_br.json", 0), ("en_us.json", 1)):
        caminho = os.path.join(ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        for bloco, nomes in NOMES.items():
            dados.setdefault("block.devilsden_ruinas." + bloco, nomes[i])
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    tag = json.load(open(TAG_PICARETA, encoding="utf-8"))
    for bloco in NOMES:
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(TAG_PICARETA, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")
    # o degrau de ferro do poco fundo e de subir (como a escada de mao do jogo)
    caminho = os.path.join(os.path.dirname(TAG_PICARETA), "..", "climbable.json")
    caminho = os.path.normpath(caminho)
    dados = json.load(open(caminho, encoding="utf-8")) if os.path.exists(caminho) else {"replace": False, "values": []}
    if NS + "fundo_de_bueiro" not in dados["values"]:
        dados["values"].append(NS + "fundo_de_bueiro")
    with open(caminho, "w", encoding="utf-8", newline="\n") as f:
        json.dump(dados, f, indent=2, ensure_ascii=False)
        f.write("\n")


# ================================================================================================= a conferencia
def conferir():
    erros = []
    esperados = {"sirene_de_alerta": 5 * 3 * 4, "caixa_de_comando": 2 * 4, "banca_de_jornal": 7 * 2 * 5 * 6 * 4, "pictograma_pintado": 3 * 2 * 4,
                 "pintura_no_chao": 3 * 2 * 2 * 4, "trava_de_bicicleta": 3 * 4 * 4, "totem_de_aluguel": 2 * 4 * 4 * 4, "poste_de_recarga": 2 * 4 * 4,
                 "tampa_de_bueiro": 5 * 3 * 4 * 4, "fundo_de_bueiro": 2 * 4, "poste_de_descida": 8 * 4, "catraca": 6 * 4, "portao_de_servico": 3 * 4,
                 "maquina_de_bilhetes": 2 * 5 * 4 * 4, "guiche": 2 * 3 * 4, "portao_sanfonado": 3 * 3 * 6 * 3 * 4, "calcada_do_lote": 21 * 4,
                 "laje_da_calcada_do_lote": 21 * 4 * 3 * 2}
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if len(bs["variants"]) != esperados[nome]:
            erros.append("%s: %d estados, esperava %d" % (nome, len(bs["variants"]), esperados[nome]))
        for m in set(v["model"] for v in bs["variants"].values()):
            caminho = os.path.join(ASSETS, "models", "block", m.split("/")[-1] + ".json")
            if not os.path.exists(caminho):
                erros.append("%s: falta o modelo %s" % (nome, m))
                continue
            dados = json.load(open(caminho, encoding="utf-8"))
            for t in dados.get("textures", {}).values():
                if t.startswith(NS) and not os.path.exists(os.path.join(TEXTURAS, t.split("/")[-1] + ".png")):
                    erros.append("%s: falta a textura %s" % (m, t))
            for el in dados.get("elements", []):
                for k in range(3):
                    if not (-16 <= el["from"][k] <= 32 and -16 <= el["to"][k] <= 32):
                        erros.append("%s: o elemento passa de -16 a 32" % m)
                if "rotation" in el and el["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                    erros.append("%s: o giro %s" % (m, el["rotation"]["angle"]))
                for f in el["faces"].values():
                    if f["texture"][1:] not in dados["textures"]:
                        erros.append("%s: a face cita #%s, que nao esta nas texturas" % (m, f["texture"][1:]))
        if not os.path.exists(os.path.join(ASSETS, "models", "item", nome + ".json")):
            erros.append("%s: falta o modelo do item" % nome)
        if not os.path.exists(os.path.join(LOOT, nome + ".json")):
            erros.append("%s: falta o loot" % nome)
    if erros:
        raise SystemExit("\n".join(erros[:40]))
    print("ok: %d blocos da 2R" % len(NOMES))


def previa():
    """A previa ampliada das texturas da 2R (no scratchpad, fora do mod): para julgar a olho, ao lado da foto do jogo."""
    destino = os.environ.get("DEVILSDEN_PREVIAS")
    if not destino:
        return
    os.makedirs(destino, exist_ok=True)
    nomes = sorted(n for n in os.listdir(TEXTURAS) if n.startswith("r2_") and not n.startswith("r2_tampa_") and not n.startswith("r2_calcada_"))
    nomes += ["r2_tampa_0_0_0.png", "r2_tampa_0_0_3.png", "r2_tampa_1_1_1.png", "r2_tampa_4_2_2.png"]
    nomes += ["r2_calcada_%d_0.png" % m for m in range(21)] + ["r2_calcada_0_%d.png" % d for d in range(1, 4)]
    por = 16
    linhas = (len(nomes) + por - 1) // por
    folha = np.full((linhas * 18 + 2, por * 18 + 2, 4), 90, np.uint8)
    folha[..., 3] = 255
    for k, n in enumerate(nomes):
        t = np.array(Image.open(os.path.join(TEXTURAS, n)).convert("RGBA")).astype(float)
        a = t[..., 3:4] / 255
        y0, x0 = 2 + (k // por) * 18, 2 + (k % por) * 18
        fundo = folha[y0:y0 + 16, x0:x0 + 16, :3].astype(float)
        folha[y0:y0 + 16, x0:x0 + 16, :3] = (t[..., :3] * a + fundo * (1 - a)).astype(np.uint8)
    Image.fromarray(folha).resize((folha.shape[1] * 5, folha.shape[0] * 5), Image.NEAREST).save(os.path.join(destino, "r2_texturas.png"))
    print("previa em", destino)


if __name__ == "__main__":
    texturas_da_sirene()
    texturas_da_banca()
    texturas_das_pinturas()
    texturas_da_estacao()
    texturas_da_tampa()
    texturas_da_descida()
    texturas_do_metro()
    texturas_do_sanfonado()
    texturas_da_calcada()
    modelos_da_sirene()
    modelos_da_banca()
    modelos_das_pinturas()
    modelos_da_estacao()
    modelos_da_tampa()
    modelos_da_descida()
    modelos_do_metro()
    modelos_do_sanfonado()
    modelos_da_calcada()
    for nome in NOMES:
        if nome != "laje_da_calcada_do_lote":
            loot(nome)
    lajes_no_loot()
    nomes_e_tags()
    conferir()
    previa()
