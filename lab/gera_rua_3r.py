# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA FRENTE 3R DA DECORACAO PARTE 3 (a onda 3, 31/10/2026; mod Ruinas, a familia Rc; proposta do agente): as texturas
16 x 16 (por codigo, nada da Mojang), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us) e as tags de:
- o CARTAZ COLADO (o lambe-lambe: as 12 imagens do painel de anuncio, o mesmo jogo de imagens, e os 6 pictogramas de saude; inteiro,
  girado, rasgado ate a altura da mao, em camadas, desbotado, enrugado) e o CARTAZ NO POSTE (o anel de papel no cano do poste de luz);
- o TAPUME de obra (o compensado, o zinco, o compensado pintado; a tabua arrancada);
- o ANDAIME (o tubo de pe, as travessas, a prancha e a tela verde, azul ou laranja: inteira, em tiras, furada) e o ANDAIME CAIDO (os
  tubos, as pranchas e a tela embolada no chao);
- a CACAMBA DE ENTULHO de aco (3 x 2 blocos, as pontas inclinadas, as alcas; cheia, pela metade, vazia, tombada, furada);
- a COLUNA DO CORETO (o cano de ferro pintado, o capitel, o toco);
- o PNEU-PLACA da borracharia (o pneu comum pintado de branco: a arte de hoje, os pneus_topo e pneus_lado, pintada; nenhum desenho novo
  de pneu) e o poste de madeira dele;
- a DEFENSA METALICA (a lamina de duas ondas no poste C; os 4 angulos finos de 22,5 graus; inteira, amassada, a lamina no chao, o poste
  torto, so o poste, a ponta, pendurada; a ferrugem forte);
- a CRUZ DE BEIRA DE ESTRADA (a de madeira branca, a de cano, a sem tinta, duas, caida com as flores; a capelinha com e sem o vidro);
- a GUARITA DO TAXI (inteira, sem a porta, tombada) e a VAGA PINTADA (a linha, o canto, o carro, a moto, o fundo; na laje; apagada).
Nenhuma letra em nenhuma textura (a regra do dono: so os numeros e o STOP): o cartaz e so imagem, a cruz sem nome nem data, a guarita sem
"TAXI". As cores da cacamba, da tela e da coluna sao o tinto do cliente (a face com "tintindex": 0; a textura em cinza). Os arquivos
novos levam o id ou o prefixo r3_. As convencoes sao as do lab/gera_rua.py (o desenho olha para o norte; a facing gira o modelo em y).

    python lab/gera_rua_3r.py
"""
import json
import os
import zlib

import numpy as np
from PIL import Image

import gera_rua as g
from gera_rua import ASSETS, FACINGS, LOOT, NS, TAG_PICARETA, TEXTURAS, item, loot, tex, variante

NOMES = {
    "cartaz_colado": ("Cartaz Colado", "Pasted Poster"),
    "cartaz_no_poste": ("Cartaz no Poste", "Poster on Pole"),
    "tapume": ("Tapume de Obra", "Construction Hoarding"),
    "andaime": ("Andaime", "Scaffolding"),
    "andaime_caido": ("Andaime Caído", "Fallen Scaffolding"),
    "cacamba_de_entulho": ("Caçamba de Entulho", "Rubble Skip"),
    "coluna_do_coreto": ("Coluna do Coreto", "Bandstand Column"),
    "pneu_placa": ("Pneu-Placa", "White Tire Sign"),
    "defensa_metalica": ("Defensa Metálica", "Guardrail"),
    "cruz_de_beira_de_estrada": ("Cruz de Beira de Estrada", "Roadside Cross"),
    "guarita_de_taxi": ("Guarita do Táxi", "Taxi Booth"),
    "vaga_pintada": ("Vaga Pintada", "Painted Parking Bay"),
}


def rng(nome):
    return np.random.default_rng(zlib.crc32(("rua3r/" + nome).encode("utf-8")))


def vazia():
    return np.zeros((16, 16, 4), float)


def opaca(rgb):
    return np.concatenate([rgb, np.full(rgb.shape[:2] + (1,), 255.0)], axis=2)


def salvar(t, nome):
    g.salvar(t, "r3_" + nome)


def chapa(nome, cor, grao=10, manchas=0.08, escuro=0.12):
    return opaca(g.chapada("r3/" + nome, cor, grao, manchas, escuro=escuro))


def carregar(nome):
    return np.array(Image.open(os.path.join(TEXTURAS, nome + ".png")).convert("RGBA")).astype(float)


# ================================================================================================= o cartaz
def pictograma_de_saude(k):
    """Os 6 pictogramas de saude (sem letra, sem rosto): a cruz, o coracao, a seringa, a gota, o mosquito riscado, a mascara."""
    c = g.canvas(10, 14, (236, 236, 228))
    g.ret(c, 0, 0, 10, 2, [(46, 140, 80), (196, 52, 60), (52, 110, 180), (196, 52, 60), (60, 60, 64), (52, 110, 180)][k])
    if k == 0:
        g.ret(c, 4, 4, 6, 12, (46, 140, 80))
        g.ret(c, 2, 7, 8, 9, (46, 140, 80))
    elif k == 1:
        g.elipse(c, 3.5, 6.5, 2, 2, (196, 52, 60))
        g.elipse(c, 6.5, 6.5, 2, 2, (196, 52, 60))
        for y in range(7, 12):
            g.ret(c, 1.5 + (y - 7) * 0.7, y, 8.5 - (y - 7) * 0.7, y + 1, (196, 52, 60))
    elif k == 2:
        g.ret(c, 2, 9, 8, 11, (52, 110, 180))
        g.ret(c, 3, 8, 7, 9, (180, 200, 220))
        g.ret(c, 8, 9.5, 10, 10.5, (90, 90, 96))
        g.ret(c, 1, 8, 2, 12, (52, 110, 180))
        g.ret(c, 4, 4, 6, 6, (52, 110, 180))
    elif k == 3:
        g.elipse(c, 5, 9, 3, 3, (196, 52, 60))
        for y in range(3, 7):
            g.ret(c, 5 - (y - 3) * 0.6, y, 5 + (y - 3) * 0.6, y + 1, (196, 52, 60))
    elif k == 4:
        g.elipse(c, 5, 8, 4, 4, (196, 52, 60))
        g.elipse(c, 5, 8, 3, 3, (236, 236, 228))
        g.ret(c, 4, 7, 6, 9, (40, 40, 44))
        g.ret(c, 2, 6, 4, 7, (40, 40, 44))
        g.ret(c, 6, 6, 8, 7, (40, 40, 44))
        for d in range(-3, 4):
            g.ret(c, 5 + d, 8 + d, 6 + d, 9 + d, (196, 52, 60))
    else:
        g.ret(c, 2, 6, 8, 11, (110, 160, 210))
        g.ret(c, 1, 7, 2, 8, (200, 200, 196))
        g.ret(c, 8, 7, 9, 8, (200, 200, 196))
        g.ret(c, 2, 8, 8, 9, (90, 140, 196))
    return c


def imagem_do_cartaz(i):
    if i < 12:
        c = g.IMAGENS[i](10, 14, rng("cartaz/%d" % i))
    else:
        c = pictograma_de_saude(i - 12)
    return g.envelhecer(c, "r3/cartaz/%d" % i)


def colar(t, img, x0, y0, rasgo=None, nome=""):
    """Cola a imagem (h, w, 3) na textura em (x0, y0); 'rasgo' (a linha de cada coluna abaixo da qual o papel saiu) ou None."""
    h, w = img.shape[:2]
    r = rng("cola/" + nome)
    for y in range(h):
        for x in range(w):
            if rasgo is not None and y >= rasgo[x]:
                continue
            tx, ty = x0 + x, y0 + y
            if 0 <= tx < 16 and 0 <= ty < 16:
                cor = img[y, x]
                if (x in (0, w - 1) or y in (0, h - 1)) and r.random() < 0.35:
                    cor = cor * 0.86 + np.array((150, 140, 120)) * 0.14
                t[ty, tx, :3] = cor
                t[ty, tx, 3] = 255


def linha_do_rasgo(w, base, amplitude, nome):
    r = rng("rasgo/" + nome)
    linha = []
    y = base
    for _ in range(w):
        y = int(np.clip(y + r.integers(-1, 2), base - amplitude, base + amplitude))
        linha.append(y)
    return linha


def texturas_do_cartaz():
    for i in range(18):
        img = imagem_do_cartaz(i)
        t = vazia()
        colar(t, img, 3, 1, nome="%d" % i)
        salvar(t, "cartaz_%d" % i)
        # rasgado ate a altura da mao: a parte de baixo arrancada; sobram os farrapos brancos na beira do rasgo e os pontos de cola embaixo
        t = vazia()
        linha = linha_do_rasgo(10, 7, 2, "mao/%d" % i)
        colar(t, img, 3, 1, rasgo=linha, nome="r%d" % i)
        r = rng("farrapo/%d" % i)
        for x in range(10):
            yy = 1 + linha[x]
            if yy < 16 and r.random() < 0.55:
                t[yy, 3 + x] = (224, 220, 206, 255)
            for y in range(yy + 1, 15):
                if r.random() < 0.08:
                    t[y, 3 + x] = (206, 200, 186, 255)
        salvar(t, "cartaz_%d_rasgado" % i)
        # em camadas: o cartaz velho por baixo (outra imagem, rasgado), o novo por cima com o canto arrancado
        t = vazia()
        velho = imagem_do_cartaz((i * 7 + 3) % 12)
        velho = g.desbotar(velho, 0.35, "r3/velho/%d" % i)
        colar(t, velho, 1, 2, rasgo=linha_do_rasgo(10, 9, 3, "velho/%d" % i), nome="v%d" % i)
        novo = linha_do_rasgo(10, 13, 1, "novo/%d" % i)
        novo = [min(14, v + (0 if x < 6 else -(x - 5) * 2)) for x, v in enumerate(novo)]
        colar(t, img, 5, 0, rasgo=novo, nome="n%d" % i)
        salvar(t, "cartaz_%d_camadas" % i)
        t = vazia()
        colar(t, g.desbotar(img, 0.55, "r3/desbota/%d" % i), 3, 1, nome="d%d" % i)
        salvar(t, "cartaz_%d_desbotado" % i)
        # enrugado (a chuva acida): as dobras em linhas claras e escuras e o papel mais palido
        t = vazia()
        e = g.desbotar(img, 0.2, "r3/enruga/%d" % i)
        r = rng("ruga/%d" % i)
        for _ in range(4):
            y0, inc = int(r.integers(1, 13)), r.uniform(-0.4, 0.4)
            for x in range(10):
                y = int(round(y0 + inc * x))
                if 0 <= y < 14:
                    e[y, x] = e[y, x] * 0.74
                    if y + 1 < 14:
                        e[y + 1, x] = np.minimum(255, e[y + 1, x] * 1.12)
        colar(t, e, 3, 1, nome="e%d" % i)
        salvar(t, "cartaz_%d_enrugado" % i)
    # o anel do poste: a faixa da imagem em volta do cano (as 4 faces mostram pedacos diferentes)
    for i in range(12):
        faixa = g.envelhecer(g.IMAGENS[i](16, 8, rng("anel/%d" % i)), "r3/anel/%d" % i)
        t = vazia()
        t[0:8, :, :3] = faixa
        t[0:8, :, 3] = 255
        salvar(t, "anel_%d" % i)
        linha = linha_do_rasgo(16, 4, 2, "anel/%d" % i)
        for x in range(16):
            t[linha[x]:8, x, 3] = 0
        salvar(t, "anel_%d_rasgado" % i)


# ================================================================================================= o tapume
def texturas_do_tapume():
    r = rng("tapume")
    t = chapa("tapume_compensado", (176, 142, 98), 14, 0.06)
    for y in range(16):
        if r.random() < 0.3:
            t[y, :, :3] *= 0.93
    for x in (0, 8):
        t[:, x, :3] *= 0.7
    for y in (2, 13):
        for x in (2, 6, 10, 14):
            t[y, x, :3] = (70, 66, 60)
    salvar(t, "tapume_0")
    z = chapa("tapume_zinco", (150, 152, 150), 8, 0.05)
    for x in range(16):
        z[:, x, :3] *= 1.08 if x % 3 == 0 else 0.9 if x % 3 == 2 else 1.0
    z = opaca(g.ferrugem(z[..., :3].copy(), 2, "r3/tapume_zinco"))
    salvar(z, "tapume_1")
    p = t.copy()
    p[..., :3] = p[..., :3] * 0.25 + np.array((52, 118, 150)) * 0.75
    p[..., :3] = g.desbotar(p[..., :3], 0.3, "r3/tapume_pintado")
    for _ in range(9):
        x, y = int(r.integers(0, 15)), int(r.integers(0, 15))
        p[y:y + 2, x:x + 2, :3] = t[y:y + 2, x:x + 2, :3]
    salvar(p, "tapume_2")


# ================================================================================================= o andaime
def malha(t, y0=0, y1=16, buracos=()):
    for y in range(y0, y1):
        for x in range(16):
            dentro = any((x - bx) ** 2 + (y - by) ** 2 <= br * br for bx, by, br in buracos)
            if dentro:
                continue
            if y % 8 == 0 or (x + y) % 2 == 0:
                v = 214 if y % 8 == 0 else 196
                t[y, x] = (v, v, v, 255)


def texturas_do_andaime():
    tubo = chapa("tubo", (150, 154, 158), 8, 0.06, 0.05)
    for x in range(16):
        tubo[:, x, :3] *= 1.15 if x % 4 == 1 else 0.88 if x % 4 == 3 else 1.0
    salvar(tubo, "tubo")
    pr = chapa("prancha", (150, 116, 76), 14, 0.08)
    for y in (4, 8, 12):
        pr[y, :, :3] *= 0.55
    for x in (0, 1, 14, 15):
        pr[:, x, :3] = (128, 130, 134)
    salvar(pr, "prancha")
    t = vazia()
    malha(t)
    salvar(t, "tela_inteira")
    t = vazia()
    malha(t, 0, 5)
    r = rng("tiras")
    for x0 in (0, 3, 6, 10, 13):
        fim = int(r.integers(8, 16))
        for x in range(x0, min(16, x0 + 2)):
            for y in range(5, fim):
                if (x + y) % 2 == 0 or y % 8 == 0:
                    t[y, x] = (200, 200, 200, 255)
    salvar(t, "tela_tiras")
    t = vazia()
    malha(t, buracos=((4, 5, 3), (11, 11, 3.5), (12, 2, 1.5)))
    salvar(t, "tela_furada")
    t = vazia()
    r = rng("embolada")
    for y in range(16):
        for x in range(16):
            v = 150 + 70 * np.sin(x * 0.9 + y * 0.4 + r.random()) * 0.5 + r.integers(-20, 20)
            t[y, x] = (v, v, v, 255)
    salvar(t, "tela_embolada")


# ================================================================================================= a cacamba
def texturas_da_cacamba():
    c = chapa("cacamba", (212, 212, 210), 10, 0.06, 0.18)
    for x in range(16):
        if x % 5 == 1:
            c[:, x, :3] *= 1.12
        elif x % 5 == 2:
            c[:, x, :3] *= 0.82
    r = rng("arranhao")
    for _ in range(6):
        x, y = int(r.integers(0, 14)), int(r.integers(0, 16))
        c[y, x:x + 3, :3] *= 0.7
    salvar(c, "cacamba_chapa")
    f = c.copy()
    for bx, by, br in ((4, 6, 1.6), (11, 10, 2.2), (8, 13, 1.2)):
        for y in range(16):
            for x in range(16):
                d = ((x - bx) ** 2 + (y - by) ** 2) ** 0.5
                if d <= br:
                    f[y, x, 3] = 0
                elif d <= br + 1.2:
                    f[y, x, :3] *= 0.55
    for y in range(16):
        f[y, :, :3] *= 1.0 - 0.18 * abs(np.sin(y * 0.7))
    salvar(f, "cacamba_furada")
    d = chapa("cacamba_dentro", (112, 72, 46), 16, 0.12)
    d = opaca(g.ferrugem(d[..., :3].copy(), 3, "r3/cacamba_dentro"))
    salvar(d, "cacamba_dentro")
    e = chapa("entulho_da_cacamba", (128, 126, 122), 24, 0.1)
    r = rng("entulho")
    for _ in range(26):
        x, y = int(r.integers(0, 15)), int(r.integers(0, 15))
        cor = [(150, 74, 56), (170, 168, 160), (96, 72, 48), (60, 90, 150), (220, 220, 214), (88, 88, 86)][int(r.integers(0, 6))]
        e[y:y + int(r.integers(1, 3)), x:x + int(r.integers(1, 3)), :3] = cor
    salvar(e, "cacamba_entulho")
    a = chapa("alca", (74, 72, 70), 6, 0.05)
    salvar(a, "cacamba_alca")


# ================================================================================================= o coreto, o pneu, a defensa, a cruz, a guarita e a vaga
def texturas_do_resto():
    col = chapa("coluna", (214, 214, 212), 6, 0.04, 0.1)
    for y in range(16):
        col[y, 5, :3] = np.minimum(255, col[y, 5, :3] * 1.18)
    r = rng("coluna")
    for _ in range(7):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        col[y, x, :3] = (96, 92, 88)
    salvar(col, "coluna")
    toco = col.copy()
    for x in range(16):
        toco[0:int(r.integers(1, 4)), x] = (110, 72, 46, 255)
    salvar(toco, "coluna_toco")
    # o pneu-placa: a arte comum do pneu (pneus_topo e pneus_lado) pintada de branco, com os escorridos e a poeira
    branco = np.array((236, 234, 226), float)
    fl = carregar("pneus_topo")
    fl[..., :3] = fl[..., :3] * 0.22 + branco * 0.78
    for y in range(16):
        for x in range(16):
            if ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5 < 3.0:
                fl[y, x, :3] = (52, 50, 48)
    r = rng("pneu")
    for _ in range(10):
        x, y = int(r.integers(0, 16)), int(r.integers(8, 16))
        fl[y, x, :3] = (176, 170, 156)
    salvar(fl, "pneu_flanco_branco")
    bd = carregar("pneus_lado")
    bd[..., :3] = bd[..., :3] * 0.3 + branco * 0.7
    salvar(bd, "pneu_banda_branca")
    # a defensa: a lamina de duas ondas (as faixas claras e escuras), os parafusos e os escorridos
    la = chapa("lamina", (172, 176, 178), 6, 0.04, 0.05)
    faixas = [1.12, 1.12, 1.0, 0.8, 0.72, 0.85, 1.1, 1.18, 1.1, 0.85, 0.72, 0.8, 1.0, 1.12, 1.12, 1.0]
    for y in range(16):
        la[y, :, :3] *= faixas[y]
    for bx in (3, 12):
        la[7:9, bx:bx + 2, :3] = (70, 70, 72)
        for y in range(9, 9 + int(r.integers(3, 7))):
            if y < 16:
                la[y, bx, :3] = la[y, bx, :3] * 0.5 + np.array((128, 76, 42)) * 0.5
    salvar(la, "lamina")
    lf = la.copy()
    lf[..., :3] = lf[..., :3] * 0.4 + np.array((124, 74, 44)) * 0.6
    lf = opaca(g.ferrugem(lf[..., :3].copy(), 3, "r3/lamina_ferrugem"))
    salvar(lf, "lamina_ferrugem")
    am = la.copy()
    for y in range(16):
        for x in range(16):
            am[y, x, :3] *= 0.8 + 0.3 * abs(np.sin((x * 0.8 + y * 0.5)))
    salvar(am, "lamina_amassada")
    pc = chapa("poste_c", (84, 86, 88), 6, 0.05)
    pc[:, 0, :3] *= 1.3
    pc[:, 15, :3] *= 1.3
    salvar(pc, "poste_c")
    # a cruz: a madeira branca, o cano, a madeira crua; as pedras, as flores de plastico desbotadas
    cb = chapa("cruz_branca", (228, 226, 216), 8, 0.06)
    for _ in range(8):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        cb[y, x, :3] = (146, 138, 124)
    salvar(cb, "cruz_branca")
    cc = chapa("cruz_cano", (222, 222, 218), 5, 0.04)
    for x in range(16):
        cc[:, x, :3] *= 1.1 if x % 4 == 1 else 0.9 if x % 4 == 3 else 1.0
    salvar(cc, "cruz_cano")
    cr = chapa("cruz_crua", (136, 128, 116), 16, 0.08)
    for y in range(0, 16, 3):
        cr[y, :, :3] *= 0.85
    salvar(cr, "cruz_crua")
    pe = vazia()
    for y in range(16):
        for x in range(16):
            v = r.integers(96, 160)
            pe[y, x] = (v + 8, v, v - 10, 255)
    salvar(pe, "pedras")
    fo = vazia()
    cores = [(214, 120, 132), (222, 204, 112), (140, 162, 212), (232, 230, 220), (204, 96, 96)]
    for _ in range(16):
        x, y = int(r.integers(1, 15)), int(r.integers(1, 15))
        cor = cores[int(r.integers(0, len(cores)))]
        fo[y:y + 2, x:x + 2] = cor + (255,)
    for _ in range(14):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        if fo[y, x, 3] == 0:
            fo[y, x] = (108, 136, 86, 255)
    salvar(fo, "flores")
    ca = chapa("capelinha", (224, 220, 208), 8, 0.08, 0.2)
    for _ in range(5):
        x, y = int(r.integers(0, 15)), int(r.integers(0, 15))
        ca[y, x, :3] *= 0.75
    salvar(ca, "capelinha")
    frente = ca.copy()
    for y in range(3, 12):
        for x in range(5, 11):
            if y > 4 or (x - 7.5) ** 2 + (y - 5) ** 2 <= 6.5:
                frente[y, x, :3] = (42, 38, 36)
    sem = frente.copy()
    for y in range(4, 12):
        for x in (5, 10):
            frente[y, x, :3] = (168, 180, 182)
    for k in range(5, 11):
        frente[8, k, :3] = np.minimum(255, frente[8, k, :3] + 60)
    salvar(frente, "capelinha_frente")
    for x in (6, 8, 9):
        sem[10:12, x, :3] = (232, 228, 210)
    for x in (6, 7, 9, 10):
        for y in range(12, 12 + int(r.integers(2, 4))):
            if y < 16:
                sem[y, x, :3] = (236, 226, 182)
    salvar(sem, "capelinha_sem_vidro")
    te = chapa("telhadinho", (150, 78, 58), 12, 0.08)
    for y in range(0, 16, 4):
        te[y, :, :3] *= 0.75
    salvar(te, "telhadinho")
    # a guarita: a chapa branca suja, a faixa xadrez no alto (sem letra), a janela, a porta e o dentro
    gb = chapa("guarita", (216, 214, 206), 8, 0.08, 0.25)
    salvar(gb, "guarita_baixo")
    gc = chapa("guarita_cima", (216, 214, 206), 8, 0.08, 0.05)
    for y in range(11, 15):
        for x in range(16):
            gc[y, x, :3] = (30, 30, 32) if ((x // 2) + (y // 2)) % 2 == 0 else (232, 232, 228)
    salvar(gc, "guarita_cima")
    ja = gc.copy()
    ja[1:10, 2:14, :3] = (104, 122, 128)
    for k in range(9):
        ja[1 + k, 2 + k, :3] = (150, 166, 170)
    ja[1:10, 2, :3] = ja[1:10, 13, :3] = (70, 70, 72)
    salvar(ja, "guarita_janela")
    jq = gc.copy()
    jq[1:10, 2:14, 3] = 0
    for (x, y) in ((2, 1), (3, 1), (2, 2), (12, 9), (13, 9), (13, 8), (2, 9)):
        jq[y, x] = (130, 146, 150, 255)
    salvar(jq, "guarita_janela_quebrada")
    po = chapa("guarita_porta", (204, 202, 194), 8, 0.08, 0.2)
    po[7:9, 11:13, :3] = (60, 60, 62)
    po[:, 0, :3] = po[:, 15, :3] = (120, 120, 118)
    salvar(po, "guarita_porta")
    salvar(chapa("guarita_dentro", (58, 56, 54), 6, 0.04), "guarita_dentro")
    # a vaga: a tinta branca no asfalto (sem letra); a apagada, com as falhas
    for nome, desenho in (("lado", "lado"), ("canto", "canto"), ("carro", "carro"), ("moto", "moto"), ("fundo", "fundo")):
        t = vazia()
        b = (226, 224, 214, 255)
        if desenho == "lado":
            t[0:2, :] = b
        elif desenho == "fundo":
            t[14:16, :] = b
        elif desenho == "canto":
            t[0:2, :] = b
            t[:, 0:2] = b
        elif desenho == "carro":
            t[3:13, 5] = t[3:13, 10] = b
            t[3, 5:11] = t[12, 5:11] = b
            t[5, 5:11] = t[10, 5:11] = b
            t[2, 6:10] = t[13, 6:10] = b
        else:
            t[3:13, 7:9] = b
            t[5, 5:11] = b
            t[3, 6:10] = t[12, 6:10] = b
        salvar(t, "vaga_" + nome)
        a = t.copy()
        r = rng("vaga/" + nome)
        a[..., 3] = np.where(r.random((16, 16)) < 0.45, 0, a[..., 3])
        a[..., :3] = a[..., :3] * 0.85 + 25
        salvar(a, "vaga_%s_apagada" % nome)


# ================================================================================================= os modelos
def F(textura, uv=None, tinto=False, cull=None):
    f = {"texture": "#" + textura}
    if uv is not None:
        f["uv"] = list(uv)
    if tinto:
        f["tintindex"] = 0
    if cull:
        f["cullface"] = cull
    return f


def E(de, ate, faces, rot=None):
    el = {"from": [float(v) for v in de], "to": [float(v) for v in ate], "faces": faces}
    if rot:
        el["rotation"] = rot
    return el


def caixa(de, ate, textura, tinto=False, lados="nsewud"):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    return E(de, ate, {nomes[k]: F(textura, tinto=tinto) for k in lados})


def rotacao(eixo, angulo, origem, escala=False):
    r = {"origin": [float(v) for v in origem], "axis": eixo, "angle": angulo}
    if escala:
        r["rescale"] = True
    return r


def girar(els, eixo, angulo, origem, escala=False):
    if angulo:
        for e in els:
            e["rotation"] = rotacao(eixo, angulo, origem, escala)
    return els


def modelo(nome, texturas_, elementos, particula):
    g.modelo(nome, {k: (v if ":" in v else tex(v)) for k, v in texturas_.items()}, elementos, particula)


def estados(nome, variantes):
    g.escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


def modelos_do_cartaz():
    variantes = {}
    sufixo = {0: "", 1: "", 2: "_rasgado", 3: "_camadas", 4: "_desbotado", 5: "_enrugado"}
    for i in range(18):
        for forma in range(6):
            nome = "cartaz_colado_%d_%d" % (i, forma)
            el = E((0, 0, 15.9), (16, 16, 15.9), {"north": F("papel", (0, 0, 16, 16))})
            if forma == 1:
                el["rotation"] = rotacao("z", 22.5 if i % 2 == 0 else -22.5, (8, 8, 15.9))
            modelo(nome, {"papel": "r3_cartaz_%d%s" % (i, sufixo[forma])}, [el], "r3_cartaz_%d" % i)
            for f, y in FACINGS.items():
                variantes["facing=%s,forma=%d,imagem=%d" % (f, forma, i)] = variante(nome, y)
    estados("cartaz_colado", variantes)
    item("cartaz_colado", "cartaz_colado_0_0")
    variantes = {}
    for i in range(12):
        for estado in range(2):
            nome = "cartaz_no_poste_%d_%d" % (i, estado)
            papel = "r3_anel_%d%s" % (i, "_rasgado" if estado else "")
            els = [E((6, 0, 6), (10, 16, 10), {k: F("poste", (6, 0, 10, 16)) for k in ("north", "south", "east", "west")}
                     | {"up": F("poste", (6, 6, 10, 10), cull="up"), "down": F("poste", (6, 6, 10, 10), cull="down")}),
                   E((5.6, 5, 5.6), (10.4, 12, 10.4), {"north": F("papel", (0, 0, 5, 7)), "east": F("papel", (5, 0, 10, 7)),
                                                         "south": F("papel", (10, 0, 15, 7)), "west": F("papel", (3, 1, 8, 8))})]
            modelo(nome, {"poste": "poste", "papel": papel}, els, "poste")
            for f, y in FACINGS.items():
                variantes["estado=%d,facing=%s,imagem=%d" % (estado, f, i)] = variante(nome, y)
    estados("cartaz_no_poste", variantes)
    item("cartaz_no_poste", "cartaz_no_poste_0_0")


def modelos_do_tapume():
    partes = []
    for cima in (False, True):
        for material in range(3):
            for estado in range(2):
                nome = "tapume_%d_%d_%d" % (int(cima), material, estado)
                faces = {"north": F("chapa"), "south": F("chapa"), "east": F("chapa"), "west": F("chapa"), "up": F("chapa"), "down": F("chapa")}
                if estado == 1 and not cima:
                    els = [E((0, 0, 14), (6, 16, 15.5), faces), E((10, 0, 14), (16, 16, 15.5), faces)]
                elif estado == 1:
                    els = [E((0, 0, 14), (16, 9, 15.5), faces)]
                else:
                    els = [E((0, 0, 14), (16, 16, 15.5), faces)]
                # as ripas de tras (o sarrafo de madeira): a do meio no de baixo, a do alto no de cima
                ripa = {k: F("ripa") for k in ("north", "south", "east", "west", "up", "down")}
                if not cima:
                    els.append(E((0, 7, 15.5), (16, 9, 16), ripa))
                elif estado == 0:
                    els.append(E((0, 13, 15.5), (16, 15, 16), ripa))
                modelo(nome, {"chapa": "r3_tapume_%d" % material, "ripa": "poste_de_madeira"}, els, "r3_tapume_%d" % material)
                for f, y in FACINGS.items():
                    partes.append({"when": {"facing": f, "cima": str(cima).lower(), "material": str(material), "estado": str(estado)},
                                   "apply": variante(nome, y)})
    # o cartaz colado por cima da chapa (a imagem 1 a 12): o de baixo rasgado ate a altura da mao, o de cima inteiro
    for i in range(1, 13):
        for cima in (False, True):
            nome = "tapume_cartaz_%d_%d" % (i, int(cima))
            papel = "r3_cartaz_%d%s" % (i - 1, "" if cima else "_rasgado")
            modelo(nome, {"papel": papel}, [E((0, 0, 13.94), (16, 16, 13.94), {"north": F("papel", (0, 0, 16, 16))})], papel)
            for f, y in FACINGS.items():
                partes.append({"when": {"facing": f, "cartaz": str(i), "cima": str(cima).lower()}, "apply": variante(nome, y)})
    g.escrever(os.path.join(ASSETS, "blockstates"), "tapume", {"multipart": partes})
    item("tapume", "tapume_0_0_0")


def modelos_do_andaime():
    tubo = {"tubo": "r3_tubo"}
    t = lambda de, ate: caixa(de, ate, "tubo")
    modelo("andaime_tubo", tubo, [t((0, 0, 0.5), (1.5, 16, 2)), t((0, 0, 14), (1.5, 16, 15.5)), t((0, 14.5, 2), (1.5, 16, 14))], "r3_tubo")
    modelo("andaime_travessa", tubo, [t((0, 14.5, 0.5), (16, 16, 2)), t((0, 14.5, 14), (16, 16, 15.5)), t((0, 7, 0.5), (16, 8, 1.5))], "r3_tubo")
    modelo("andaime_prancha", {"prancha": "r3_prancha"}, [caixa((0, 0, 2), (16, 1, 14), "prancha")], "r3_prancha")
    for k, nome in ((1, "inteira"), (2, "tiras"), (3, "furada")):
        modelo("andaime_tela_" + nome, {"tela": "r3_tela_" + nome},
               [E((0, 0, 0.2), (16, 16, 0.2), {"north": F("tela", (0, 0, 16, 16), True), "south": F("tela", (16, 0, 0, 16), True)})], "r3_tela_" + nome)
    partes = []
    for f, y in FACINGS.items():
        partes.append({"when": {"facing": f, "tubo": "true"}, "apply": variante("andaime_tubo", y)})
        partes.append({"when": {"facing": f}, "apply": variante("andaime_travessa", y)})
        partes.append({"when": {"facing": f, "prancha": "true"}, "apply": variante("andaime_prancha", y)})
        for k, nome in ((1, "inteira"), (2, "tiras"), (3, "furada")):
            partes.append({"when": {"facing": f, "tela": str(k)}, "apply": variante("andaime_tela_" + nome, y)})
    g.escrever(os.path.join(ASSETS, "blockstates"), "andaime", {"multipart": partes})
    item("andaime", "andaime_travessa")
    # o caido: os tubos tortos no chao, as pranchas, a tela embolada
    modelo("andaime_caido_0", tubo, girar([t((1, 0, 3), (15, 1.5, 4.5))], "y", 22.5, (8, 0, 8)) + [t((2, 0, 9), (16, 1.5, 10.5))]
           + girar([t((0, 1.5, 6), (12, 3, 7.5))], "y", -22.5, (8, 0, 8)), "r3_tubo")
    modelo("andaime_caido_1", {"prancha": "r3_prancha"}, [caixa((1, 0, 2), (15, 1, 7), "prancha")]
           + girar([caixa((2, 1, 8), (16, 2, 13), "prancha")], "y", 22.5, (8, 0, 8)), "r3_prancha")
    em = {"tela": "r3_tela_embolada"}
    modelo("andaime_caido_2", em, [caixa((2, 0, 3), (13, 3, 12), "tela", True), caixa((4, 3, 5), (10, 5, 10), "tela", True),
                                   caixa((9, 0, 9), (15, 2, 15), "tela", True)], "r3_tela_embolada")
    variantes = {}
    for forma in range(3):
        for cor in range(3):
            for f, y in FACINGS.items():
                variantes["cor=%d,facing=%s,forma=%d" % (cor, f, forma)] = variante("andaime_caido_%d" % forma, y)
    estados("andaime_caido", variantes)
    item("andaime_caido", "andaime_caido_0")


def recortar(els, dx, dz):
    """Os elementos da cacamba inteira (no sistema da parte 0: x de 0 a 48, z de 0 a 32) que caem na celula (dx, dz), deslocados para ela."""
    saida = []
    for e in els:
        x0, y0, z0 = e["from"]
        x1, y1, z1 = e["to"]
        if "rotation" in e:
            # o elemento girado nao se recorta: fica na celula do meio dele
            cx, cz = (x0 + x1) / 2, (z0 + z1) / 2
            if not (dx <= cx < dx + 16 and dz <= cz < dz + 16):
                continue
            n = json.loads(json.dumps(e))
            n["from"] = [x0 - dx, y0, z0 - dz]
            n["to"] = [x1 - dx, y1, z1 - dz]
            o = n["rotation"]["origin"]
            n["rotation"]["origin"] = [o[0] - dx, o[1], o[2] - dz]
            saida.append(n)
            continue
        a0, a1 = max(x0, dx), min(x1, dx + 16)
        b0, b1 = max(z0, dz), min(z1, dz + 16)
        if a1 <= a0 or b1 <= b0:
            continue
        n = json.loads(json.dumps(e))
        n["from"] = [a0 - dx, y0, b0 - dz]
        n["to"] = [a1 - dx, y1, b1 - dz]
        saida.append(n)
    return saida


def cacamba_inteira(estado):
    """A cacamba inteira (48 x 32 no chao, 20 de alto), a boca para cima; as pontas inclinadas (o trapezio), as nervuras na textura, as alcas."""
    furada = estado == 4
    chapa_ = "furada" if furada else "chapa"
    lado = {k: F(chapa_, tinto=True) for k in ("north", "south", "east", "west", "up", "down")}
    dentro = {k: F("dentro") for k in ("north", "south", "east", "west", "up", "down")}
    els = [
        E((6, 0, 2), (42, 2, 30), dentro),
        E((4, 0, 1), (44, 10, 3), lado), E((1, 10, 0.5), (47, 20, 2.5), lado),
        E((4, 0, 29), (44, 10, 31), lado), E((1, 10, 29.5), (47, 20, 31.5), lado),
    ]
    # as pontas: a chapa inclinada (o fundo mais estreito que a boca)
    els.append(E((4, 0, 2), (6, 21, 16), lado, rotacao("z", 22.5, (6, 0, 9))))
    els.append(E((4, 0, 16), (6, 21, 30), lado, rotacao("z", 22.5, (6, 0, 23))))
    els.append(E((42, 0, 2), (44, 21, 16), lado, rotacao("z", -22.5, (42, 0, 9))))
    els.append(E((42, 0, 16), (44, 21, 30), lado, rotacao("z", -22.5, (42, 0, 23))))
    alca = {k: F("alca") for k in ("north", "south", "east", "west", "up", "down")}
    for x0 in (2, 44):
        for z0 in (-0.5, 31.5):
            els.append(E((x0, 15, z0), (x0 + 2, 18, z0 + 1), alca))
    if estado in (0, 1, 4):
        topo = 18 if estado == 0 else 10
        ent = {k: F("entulho") for k in ("north", "south", "east", "west", "up", "down")}
        els.append(E((5, 2, 3), (43, topo, 29), ent))
        if estado == 0:
            for x0, z0, h in ((10, 6, 3), (20, 14, 2), (30, 8, 3), (36, 20, 2), (14, 22, 2)):
                els.append(E((x0, topo, z0), (x0 + 6, topo + h, z0 + 5), ent))
    return els


def cacamba_tombada():
    """Tombada de lado (a chapa do fundo para o norte? nao: deitada sobre o lado de tras), a boca para o norte, o entulho saindo."""
    lado = {k: F("chapa", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}
    dentro = {k: F("dentro") for k in ("north", "south", "east", "west", "up", "down")}
    ent = {k: F("entulho") for k in ("north", "south", "east", "west", "up", "down")}
    els = [
        E((4, 0, 0.5), (44, 2, 20), lado),
        E((4, 30, 0.5), (44, 32, 20), lado),
        E((6, 2, 18), (42, 30, 20), dentro),
        E((2, 0, 0.5), (4, 32, 20), lado),
        E((44, 0, 0.5), (46, 32, 20), lado),
        E((6, 2, 8), (42, 7, 18), ent),
        E((10, 2, 1), (36, 4, 8), ent),
    ]
    return els


def modelos_da_cacamba():
    variantes = {}
    for estado in range(5):
        inteira = cacamba_tombada() if estado == 3 else cacamba_inteira(estado)
        for parte in range(6):
            dx, dz = 16 * (parte % 3), 16 * (parte // 3)
            nome = "cacamba_de_entulho_%d_%d" % (estado, parte)
            els = recortar(inteira, dx, dz)
            if not els:
                els = [E((0, 0, 0), (0.01, 0.01, 0.01), {"up": F("dentro")})]
            modelo(nome, {"chapa": "r3_cacamba_chapa", "furada": "r3_cacamba_furada", "dentro": "r3_cacamba_dentro",
                          "entulho": "r3_cacamba_entulho", "alca": "r3_cacamba_alca"}, els, "r3_cacamba_chapa")
            for cor in range(5):
                for f, y in FACINGS.items():
                    variantes["cor=%d,estado=%d,facing=%s,parte=%d" % (cor, estado, f, parte)] = variante(nome, y)
    estados("cacamba_de_entulho", variantes)
    item("cacamba_de_entulho", "cacamba_de_entulho_0_0")


def modelos_do_coreto():
    variantes = {}
    c = {"coluna": "r3_coluna"}
    modelo("coluna_do_coreto_0", c, [caixa((6.5, 0, 6.5), (9.5, 16, 9.5), "coluna", True), caixa((6, 0, 6), (10, 1.5, 10), "coluna", True)], "r3_coluna")
    modelo("coluna_do_coreto_1", c, [caixa((6.5, 0, 6.5), (9.5, 16, 9.5), "coluna", True), caixa((5.5, 12, 5.5), (10.5, 13.5, 10.5), "coluna", True),
                                     caixa((5, 14.5, 5), (11, 16, 11), "coluna", True)]
          + girar([caixa((9.5, 9, 7.5), (14, 10.5, 8.5), "coluna", True)], "z", 45, (9.5, 9, 8))
          + girar([caixa((2, 9, 7.5), (6.5, 10.5, 8.5), "coluna", True)], "z", -45, (6.5, 9, 8)), "r3_coluna")
    modelo("coluna_do_coreto_2", {"coluna": "r3_coluna", "toco": "r3_coluna_toco"},
           [caixa((6.5, 0, 6.5), (9.5, 6, 9.5), "coluna", True), E((6.5, 6, 6.5), (9.5, 7, 9.5), {"up": F("toco")}),
            caixa((6, 0, 6), (10, 1.5, 10), "coluna", True)], "r3_coluna")
    for forma in range(3):
        for cor in range(3):
            for f, y in FACINGS.items():
                variantes["cor=%d,facing=%s,forma=%d" % (cor, f, forma)] = variante("coluna_do_coreto_%d" % forma, y)
    estados("coluna_do_coreto", variantes)
    item("coluna_do_coreto", "coluna_do_coreto_0")


def anel(x0, y0, z0, plano):
    """O pneu em pe (o flanco para o norte) ou deitado: 8 caixas em volta do furo (o anel de 14 de fora e 6 de dentro)."""
    pedacos = [(4, 1, 12, 4), (4, 12, 12, 15), (1, 4, 4, 12), (12, 4, 15, 12), (2, 2, 4, 4), (12, 2, 14, 4), (2, 12, 4, 14), (12, 12, 14, 14)]
    els = []
    for a0, b0, a1, b1 in pedacos:
        if plano == "xy":
            els.append(E((a0, b0 + y0, z0), (a1, b1 + y0, z0 + 4), {
                "north": F("flanco", (a0, 16 - b1, a1, 16 - b0)), "south": F("flanco", (a1, 16 - b1, a0, 16 - b0)),
                "east": F("banda"), "west": F("banda"), "up": F("banda"), "down": F("banda")}))
        else:
            els.append(E((a0, y0, b0), (a1, y0 + 4, b1), {
                "up": F("flanco", (a0, b0, a1, b1)), "down": F("flanco", (a0, b0, a1, b1)),
                "north": F("banda"), "south": F("banda"), "east": F("banda"), "west": F("banda")}))
    return els


def modelos_do_pneu():
    t = {"flanco": "r3_pneu_flanco_branco", "banda": "r3_pneu_banda_branca", "poste": "poste_de_madeira", "prego": "r3_poste_c"}
    poste = caixa((6, 0, 9), (10, 16, 13), "poste")
    modelo("pneu_placa_0", t, anel(0, 0, 1, "xy") + [poste, caixa((7.5, 12, 5), (8.5, 13, 9), "prego")], "r3_pneu_flanco_branco")
    modelo("pneu_placa_1", t, [poste], "poste_de_madeira")
    modelo("pneu_placa_2", t, anel(0, 0, 0, "xz"), "r3_pneu_flanco_branco")
    modelo("pneu_placa_3", t, [caixa((6, 0, 0), (10, 4, 16), "poste")], "poste_de_madeira")
    variantes = {}
    for forma in range(4):
        for f, y in FACINGS.items():
            variantes["facing=%s,forma=%d" % (f, forma)] = variante("pneu_placa_%d" % forma, y)
    estados("pneu_placa", variantes)
    item("pneu_placa", "pneu_placa_0")


ANGULOS = [45, 22.5, 0, -22.5]


def defensa(forma, lamina):
    """A defensa de frente para o norte (a pista ao norte): a lamina W a 3 da face, o poste C atras."""
    L = lambda de, ate: E(de, ate, {k: F(lamina) for k in ("north", "south", "east", "west", "up", "down")})
    P = lambda de, ate: caixa(de, ate, "poste")
    if forma == 0:
        return [L((0, 5, 3), (16, 10, 5)), P((7, 0, 5), (9, 11, 7))]
    if forma == 1:
        return [E((0, 3, 5), (16, 8, 7), {k: F("amassada") for k in ("north", "south", "east", "west", "up", "down")}), P((7, 0, 7), (9, 8, 9))]
    if forma == 2:
        return [L((0, 0, 0), (16, 1.5, 5)), P((7, 0, 5), (9, 11, 7))]
    if forma == 3:
        return [L((0, 2, 4), (16, 7, 6)), P((7, 0, 6), (9, 8, 8))]
    if forma == 4:
        return [P((7, 0, 5), (9, 11, 7))]
    if forma == 5:
        return [L((0, 5, 3), (11, 10, 5)), L((11, 1, 3), (16, 6, 5)), P((7, 0, 5), (9, 11, 7))]
    # o pedaco pendurado na encosta: a lamina caida por cima da beira de fora (a coluna da defensa), descendo pelo talude
    return girar([L((0, -9, 13), (16, -4, 15))], "x", 22.5, (8, 0, 16)) + [P((7, 0, 5), (9, 4, 7))]


def modelos_da_defensa():
    variantes = {}
    for j, ang in enumerate(ANGULOS):
        for forma in range(7):
            for ferrugem in (False, True):
                nome = "defensa_metalica_%d_%d_%d" % (j, forma, int(ferrugem))
                els = girar(defensa(forma, "lamina"), "y", ang, (8, 8, 8), True)
                modelo(nome, {"lamina": "r3_lamina_ferrugem" if ferrugem else "r3_lamina", "amassada": "r3_lamina_amassada", "poste": "r3_poste_c"},
                       els, "r3_lamina")
                for f, y in FACINGS.items():
                    variantes["angulo=%d,continua=false,facing=%s,ferrugem=%s,forma=%d" % (j, f, str(ferrugem).lower(), forma)] = variante(nome, y)
    # a defensa CONTINUA (a frente B3 dos ajustes da Alpha, 22/11/2026): a lamina e do block entity (o DefensaRenderer desenha a ficha);
    # o modelo do estado e vazio (so a particula, a da quebra). Os de antes ficam para o estado de antes (os saves velhos, a vitrine, o item)
    modelo("defensa_metalica_continua", {"lamina": "r3_lamina"}, [], "r3_lamina")
    variantes["continua=true"] = variante("defensa_metalica_continua", 0)
    estados("defensa_metalica", variantes)
    item("defensa_metalica", "defensa_metalica_2_0_0")


def cruz(x, z, madeira, alto=16.0, braco=5.0, fina=2.0):
    m = madeira
    h = fina / 2
    return [caixa((x - h, 2, z - h), (x + h, alto, z + h), m), caixa((x - braco, alto - 5, z - h), (x + braco, alto - 3, z + h), m)]


def coroa(x, z, alto):
    fl = {"north": F("flores"), "south": F("flores")}
    return [E((x - 3, alto - 8, z - 1.2), (x + 3, alto - 2, z - 1.2), fl)]


def modelos_da_cruz():
    t = {"branca": "r3_cruz_branca", "cano": "r3_cruz_cano", "crua": "r3_cruz_crua", "pedras": "r3_pedras", "flores": "r3_flores",
         "capelinha": "r3_capelinha", "frente": "r3_capelinha_frente", "semvidro": "r3_capelinha_sem_vidro", "telhado": "r3_telhadinho"}
    monte = [caixa((4, 0, 4), (12, 2, 12), "pedras"), caixa((5.5, 2, 5.5), (10.5, 3, 10.5), "pedras")]
    modelo("cruz_de_beira_de_estrada_0", t, monte + cruz(8, 8, "branca") + coroa(8, 8, 16), "r3_cruz_branca")
    modelo("cruz_de_beira_de_estrada_1", t, monte + cruz(8, 8, "cano", fina=1.5) + coroa(8, 8, 16), "r3_cruz_cano")
    modelo("cruz_de_beira_de_estrada_2", t, monte + cruz(8, 8, "crua"), "r3_cruz_crua")
    modelo("cruz_de_beira_de_estrada_3", t, [caixa((1, 0, 5), (15, 2, 11), "pedras")] + cruz(4.5, 8, "branca", 15, 3.5)
           + cruz(11.5, 8, "crua", 13, 3) + coroa(4.5, 8, 15), "r3_cruz_branca")
    fl = {"up": F("flores"), "down": F("flores")}
    modelo("cruz_de_beira_de_estrada_4", t, [caixa((4, 0, 4), (12, 1.5, 12), "pedras"), caixa((7, 0, 1), (9, 1.5, 15), "branca"),
                                             caixa((3, 0, 9), (13, 1.5, 11), "branca"), E((1, 0.2, 1), (7, 0.2, 7), fl),
                                             E((9, 0.2, 10), (15, 0.2, 15), fl), E((10, 0.2, 2), (14, 0.2, 6), fl)], "r3_cruz_branca")
    for k, frente in ((5, "frente"), (6, "semvidro")):
        corpo = {"north": F(frente), "south": F("capelinha"), "east": F("capelinha"), "west": F("capelinha"), "up": F("capelinha"), "down": F("capelinha")}
        els = [caixa((3, 0, 3), (13, 2, 13), "capelinha"), E((4, 2, 4), (12, 12, 12), corpo)]
        els += girar([caixa((2.5, 12, 3), (8.5, 13.5, 13), "telhado")], "z", 22.5, (8, 12, 8))
        els += girar([caixa((7.5, 12, 3), (13.5, 13.5, 13), "telhado")], "z", -22.5, (8, 12, 8))
        els += [caixa((7.5, 14, 7.5), (8.5, 18, 8.5), "branca"), caixa((6.5, 16, 7.5), (9.5, 17, 8.5), "branca")]
        modelo("cruz_de_beira_de_estrada_%d" % k, t, els, "r3_capelinha")
    variantes = {}
    for forma in range(7):
        for f, y in FACINGS.items():
            variantes["facing=%s,forma=%d" % (f, forma)] = variante("cruz_de_beira_de_estrada_%d" % forma, y)
    estados("cruz_de_beira_de_estrada", variantes)
    item("cruz_de_beira_de_estrada", "cruz_de_beira_de_estrada_0")


def modelos_da_guarita():
    t = {"baixo": "r3_guarita_baixo", "cima": "r3_guarita_cima", "janela": "r3_guarita_janela", "quebrada": "r3_guarita_janela_quebrada",
         "porta": "r3_guarita_porta", "dentro": "r3_guarita_dentro"}
    for estado in range(3):
        for cima in (False, True):
            nome = "guarita_de_taxi_%d_%d" % (estado, int(cima))
            pele = "cima" if cima else "baixo"
            parede = lambda de, ate, frente=None: E(de, ate, {"north": F(frente or pele), "south": F(pele), "east": F(pele), "west": F(pele),
                                                              "up": F(pele), "down": F(pele)})
            if not cima:
                els = [parede((1, 0, 14), (15, 16, 15)), parede((1, 0, 1), (2, 16, 14)), parede((14, 0, 1), (15, 16, 14)),
                       E((2, 0, 2), (14, 0.5, 14), {"up": F("dentro")}), caixa((3, 5, 10), (13, 6.5, 14), "dentro"), caixa((10, 12, 12), (14, 13, 14), "dentro")]
                if estado == 0:
                    els.append(parede((2, 0, 1), (14, 16, 2), "porta"))
            else:
                els = [parede((1, 0, 14), (15, 12, 15)), parede((1, 0, 1), (2, 12, 14)), parede((14, 0, 1), (15, 12, 14)),
                       parede((1, 0, 1), (15, 12, 2), "quebrada" if estado else "janela"), parede((0.5, 12, 0.5), (15.5, 14, 15.5))]
            if estado == 2:
                # tombada de costas: o desenho de pe deitado para o sul (a frente para cima); o de baixo e o de cima um depois do outro
                for e in els:
                    e["rotation"] = rotacao("x", -45, (8, 0, 8))
                els = [E((0, 0, 1), (16, 13, 15) if not cima else (16, 12, 15), {k: F(pele) for k in ("north", "south", "east", "west", "down")}
                         | {"up": F("porta" if not cima else "janela")})]
            modelo(nome, t, els, "r3_guarita_baixo")
    variantes = {}
    for estado in range(3):
        for cima in (False, True):
            for f, y in FACINGS.items():
                variantes["cima=%s,estado=%d,facing=%s" % (str(cima).lower(), estado, f)] = variante("guarita_de_taxi_%d_%d" % (estado, int(cima)), y)
    estados("guarita_de_taxi", variantes)
    item("guarita_de_taxi", "guarita_de_taxi_0_0")


def modelos_da_vaga():
    variantes = {}
    nomes = ["lado", "canto", "carro", "moto", "fundo"]
    for forma, n in enumerate(nomes):
        for laje in (False, True):
            for apagada in (False, True):
                nome = "vaga_pintada_%d_%d_%d" % (forma, int(laje), int(apagada))
                y = -7.95 if laje else 0.05
                modelo(nome, {"tinta": "r3_vaga_%s%s" % (n, "_apagada" if apagada else "")},
                       [E((0, y, 0), (16, y, 16), {"up": F("tinta", (0, 0, 16, 16))})], "r3_vaga_" + n)
                for f, yy in FACINGS.items():
                    variantes["apagada=%s,facing=%s,forma=%d,laje=%s" % (str(apagada).lower(), f, forma, str(laje).lower())] = variante(nome, yy)
    estados("vaga_pintada", variantes)
    item("vaga_pintada", "vaga_pintada_2_0_0")


# ================================================================================================= os nomes, as tags e a conferencia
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
        if bloco in ("cartaz_colado", "vaga_pintada"):
            continue
        if NS + bloco not in tag["values"]:
            tag["values"].append(NS + bloco)
    with open(TAG_PICARETA, "w", encoding="utf-8", newline="\n") as f:
        json.dump(tag, f, indent=2, ensure_ascii=False)
        f.write("\n")


def conferir():
    erros = []
    esperados = {"cartaz_colado": 4 * 18 * 6, "cartaz_no_poste": 4 * 12 * 2, "andaime_caido": 4 * 3 * 3,
                 "cacamba_de_entulho": 4 * 6 * 5 * 5, "coluna_do_coreto": 4 * 3 * 3, "pneu_placa": 4 * 4, "defensa_metalica": 4 * 4 * 7 * 2 + 1,
                 "cruz_de_beira_de_estrada": 4 * 7, "guarita_de_taxi": 4 * 2 * 3, "vaga_pintada": 4 * 5 * 2 * 2}
    for nome in NOMES:
        bs = json.load(open(os.path.join(ASSETS, "blockstates", nome + ".json"), encoding="utf-8"))
        if "variants" in bs:
            if len(bs["variants"]) != esperados[nome]:
                erros.append("%s: %d estados, esperava %d" % (nome, len(bs["variants"]), esperados[nome]))
            modelos = set(v["model"] for v in bs["variants"].values())
        else:
            modelos = set(p["apply"]["model"] for p in bs["multipart"])
        for m in modelos:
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
                        erros.append("%s: o elemento passa de -16 a 32: %s %s" % (m, el["from"], el["to"]))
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
    print("ok: %d blocos da 3R" % len(NOMES))


def previa():
    """A previa ampliada das texturas da 3R (no scratchpad, fora do mod): para julgar a olho, ao lado da foto do jogo."""
    destino = os.environ.get("DEVILSDEN_PREVIAS")
    if not destino:
        return
    os.makedirs(destino, exist_ok=True)
    nomes = sorted(n for n in os.listdir(TEXTURAS) if n.startswith("r3_") and not (n.startswith("r3_cartaz_") and not n.startswith("r3_cartaz_0")
                                                                                   and not n.startswith("r3_cartaz_1") and not n.startswith("r3_cartaz_7")))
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
    Image.fromarray(folha).resize((folha.shape[1] * 5, folha.shape[0] * 5), Image.NEAREST).save(os.path.join(destino, "r3_texturas.png"))
    print("previa em", destino, len(nomes))


if __name__ == "__main__":
    texturas_do_cartaz()
    texturas_do_tapume()
    texturas_do_andaime()
    texturas_da_cacamba()
    texturas_do_resto()
    modelos_do_cartaz()
    modelos_do_tapume()
    modelos_do_andaime()
    modelos_da_cacamba()
    modelos_do_coreto()
    modelos_do_pneu()
    modelos_da_defensa()
    modelos_da_cruz()
    modelos_da_guarita()
    modelos_da_vaga()
    for nome in NOMES:
        loot(nome)
    nomes_e_tags()
    conferir()
    previa()
