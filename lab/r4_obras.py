# -*- coding: utf-8 -*-
"""As texturas e os modelos da RUA e das OBRAS da frente 4R (o lab/gera_4r.py os chama): a fita de pregos, os cones empilhados e o
esmagado, o cavalete com o pisca, o pilarete e o frade, a manilha, a pipa presa (e o tenis, a sacola, a linha); o obstaculo da pista de
treino, a maca de lona, a cadeira de campanha, o extintor sobre rodas, o tombador de caminhao, a valvula de volante, a cacamba de
escavadeira e os dentes, o furo da malha, o fardo de reciclavel. O desenho olha para o norte; o que encosta na parede tem a parede no sul."""
import math

import numpy as np

import calcado
import gera_rua as g
from r4_base import B, E, F, R, bloco, deitar_x, modelo, mover, opaca, rng, rodar, salvar, vazia
from r4_base import chapa as _chapa
from r4_cidade import _recortar


def chapa(nome, cor, grao=10, manchas=0.08, escuro=0.10, poeira=(150, 140, 120)):
    return _chapa(nome, cor, grao, manchas, escuro, poeira)


def listras(nome, a, b, passo=3, diag=True):
    r = rng(nome)
    t = vazia()
    for y in range(16):
        for x in range(16):
            k = ((x + y) if diag else y) // passo % 2
            c = np.array(a if k == 0 else b, float) + (r.random() - 0.5) * 12
            if r.random() < 0.10:
                c = c * 0.8 + np.array((120, 110, 92)) * 0.2
            t[y, x] = (*c, 255)
    return t


def texturas():
    # a fita de pregos: os gomos amarelo e preto (e o amarelo desbotado), o aço das pontas
    salvar(chapa("fita_amarela", (214, 178, 40), 12, 0.12), "fita_amarela")
    salvar(chapa("fita_amarela_desbotada", (220, 212, 168), 12, 0.15), "fita_amarela_desbotada")
    salvar(chapa("fita_preta", (40, 40, 42), 8, 0.10), "fita_preta")
    salvar(chapa("prego", (168, 170, 172), 8, 0.05, 0.0), "prego")
    # o pisca do cavalete (a lente ambar apagada) e o quebrado
    salvar(chapa("pisca", (176, 118, 30), 10, 0.06, 0.0), "pisca")
    # o pilarete: as listras amarela e preta, o cinza com a faixa refletiva, o concreto do frade com a faixa amarela
    salvar(listras("pilarete", (214, 176, 38), (36, 36, 38), 3), "pilarete_listrado")
    t = chapa("pilarete_cinza", (120, 124, 128), 10, 0.10)
    for x in range(16):
        for y in range(3, 7):
            t[y, x, :3] = (226, 226, 222) if (x // 3) % 2 == 0 else (190, 44, 40)
    salvar(t, "pilarete_cinza")
    salvar(chapa("concreto_do_frade", (164, 162, 156), 16, 0.18, 0.12), "concreto_do_frade")
    t = chapa("concreto_do_frade_faixa", (164, 162, 156), 16, 0.18, 0.12)
    for x in range(16):
        for y in range(5, 9):
            if (x * 3 + y) % 7:
                t[y, x, :3] = (204, 176, 64)
    salvar(t, "concreto_do_frade_faixa")
    salvar(chapa("chapa_do_pe", (82, 84, 86), 10, 0.10), "chapa_do_pe")
    # a manilha: o concreto de fora (as manchas de terra) e o escuro de dentro; a rachada
    salvar(chapa("manilha", (156, 154, 146), 16, 0.20, 0.16, poeira=(120, 100, 76)), "manilha")
    salvar(chapa("manilha_dentro", (64, 62, 58), 10, 0.10), "manilha_dentro")
    t = chapa("manilha_rachada", (156, 154, 146), 16, 0.20, 0.16, poeira=(120, 100, 76))
    y = 2
    for x in range(16):
        y = max(1, min(14, y + (1 if x % 3 == 0 else 0)))
        t[y, x, :3] = (60, 58, 54)
    salvar(t, "manilha_rachada")
    # a pipa (o papel colorido desbotado em quatro partes), a vareta, a linha; a sacola branca; o tenis (o modulo do calcado)
    t = vazia()
    for y in range(16):
        for x in range(16):
            c = [(196, 52, 50), (226, 196, 60), (52, 96, 176), (226, 196, 60)][(x >= 8) + 2 * (y >= 8)]
            t[y, x] = (*g.desbotar(np.array([[c]], float), 0.25, "pipa%d" % (x + 16 * y))[0, 0], 255)
    salvar(t, "pipa_papel")
    salvar(chapa("vareta", (190, 166, 112), 10, 0.08, 0.0), "vareta")
    # a linha da pipa: o barbante velho, bege-cinza de 200 anos (a revisão da F1: o branco limpo de antes parecia uma abraçadeira nova)
    salvar(chapa("linha", (172, 164, 146), 6, 0.12, 0.06, poeira=(120, 110, 92)), "linha")
    t = chapa("sacola", (220, 218, 208), 10, 0.10, 0.0)
    for y in range(16):
        for x in range(16):
            if (x * 7 + y * 3) % 11 == 0:
                t[y, x, :3] = t[y, x, :3] * 0.85
    salvar(t, "sacola")
    # a sola: a borracha clara amarelada de 200 anos, com o SOLADO desenhado onde a UV explícita do tênis pendurado lê (as linhas 0 a 4 e as
    # colunas 5 a 10: a face da sola tem 2 x 4,5 px e passa do bloco; a revisão da F1: a chapa lisa lia como uma placa branca): o salto um
    # tom mais escuro (a linha 0, junto da boca), duas ranhuras escuras de 1 px atravessadas (as linhas 1 e 3) e a borda escura (as colunas
    # 5, 7, 8 e 10: as beiradas das 4 faces); o conjunto um pouco mais escuro, a sola ainda clara
    t = chapa("tenis_sola", (188, 182, 164), 8, 0.10)
    for x in range(16):
        t[0, x, :3] = t[0, x, :3] * 0.86
        for y in (1, 3):
            t[y, x, :3] = t[y, x, :3] * 0.52
    for x in (5, 7, 8, 10):
        for y in range(5):
            t[y, x, :3] = t[y, x, :3] * 0.82
    salvar(t, "tenis_sola")
    salvar(chapa("tenis_couro", (52, 74, 120), 10, 0.10), "tenis_couro")
    salvar(chapa("tenis_detalhe", (210, 210, 206), 6, 0.06, 0.0), "tenis_detalhe")
    salvar(chapa("tenis_dentro", (40, 38, 36), 6, 0.06, 0.0), "tenis_dentro")
    # o cadarco (a F1 da rota nova, 27/11/2026; o dono: "duas linhas finas, iguais as da fiacao eletrica"; a P1: o cinza do cabo, 1 px): o
    # cinza do CABO do FiosRenderer (0,22 = RGB 56), com o grao leve
    salvar(chapa("cadarco", (56, 56, 56), 4, 0.05, 0.0, poeira=(70, 68, 64)), "cadarco")
    # a pista de obstaculos: as tabuas cinzentas de tempo, o tubo galvanizado, a malha do arame baixo, a corrente
    t = chapa("tabua_de_treino", (132, 120, 104), 16, 0.18, 0.08)
    for x in range(0, 16, 4):
        t[:, x, :3] = t[:, x, :3] * 0.72
    salvar(t, "tabua_de_treino")
    salvar(chapa("tubo_de_treino", (148, 152, 154), 8, 0.08, 0.08), "tubo_de_treino")
    t = vazia()
    for y in range(16):
        for x in range(16):
            if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                t[y, x] = (146, 148, 146, 255)
    salvar(t, "malha_de_arame")
    t = vazia()
    for y in range(16):
        for x in range(6, 10):
            if (y % 4 in (0, 3) and x in (6, 9)) or (y % 4 in (1, 2) and x in (7, 8)):
                t[y, x] = (92, 92, 96, 255)
    salvar(t, "corrente")
    # a maca e a cadeira de campanha: a lona verde-oliva (e a rasgada), a areia; o aluminio
    salvar(chapa("lona_oliva", (92, 100, 62), 12, 0.14), "lona_oliva")
    salvar(chapa("lona_areia", (178, 160, 118), 12, 0.14), "lona_areia")
    t = chapa("lona_rasgada", (92, 100, 62), 12, 0.14)
    for y in range(5, 11):
        for x in range(5, 12):
            if (x - 8.5) ** 2 / 9 + (y - 8) ** 2 / 6 < 1:
                t[y, x, 3] = 0
    salvar(t, "lona_rasgada")
    salvar(chapa("aluminio_fosco", (160, 164, 166), 8, 0.08, 0.06), "aluminio_fosco")
    # o extintor sobre rodas: o vermelho (e o desbotado quase rosa), a borracha da mangueira, o pneu
    salvar(chapa("extintor", (176, 40, 34), 10, 0.10), "extintor")
    salvar(chapa("extintor_rosa", (206, 132, 128), 12, 0.14), "extintor_rosa")
    salvar(chapa("borracha_preta", (34, 34, 36), 6, 0.06), "borracha_preta")
    # o tombador: a chapa xadrez, a grelha, o concreto do fosso, o cilindro cromado, a viga amarela
    t = chapa("chapa_xadrez", (118, 120, 120), 10, 0.10, 0.06)
    for y in range(16):
        for x in range(16):
            if (x % 4 == 1 and y % 4 == 1) or (x % 4 == 3 and y % 4 == 3):
                t[y, x, :3] = t[y, x, :3] * 1.25
    salvar(t, "chapa_xadrez")
    t = vazia()
    for y in range(16):
        for x in range(16):
            if x % 3 == 0 or y % 8 == 0:
                t[y, x] = (96, 96, 94, 255)
    salvar(t, "grelha")
    salvar(chapa("concreto_do_fosso", (150, 148, 140), 16, 0.18, 0.15), "concreto_do_fosso")
    salvar(chapa("cromado", (190, 194, 196), 6, 0.04, 0.10), "cromado")
    salvar(listras("mureta_listrada", (210, 172, 40), (40, 40, 42), 4), "mureta_listrada")
    salvar(chapa("viga_amarela", (196, 164, 52), 12, 0.15, 0.10), "viga_amarela")
    # a valvula: o ferro fundido, o volante (o tinto), a crosta branca seca
    salvar(chapa("ferro_fundido", (78, 80, 82), 12, 0.10), "ferro_fundido")
    t = vazia()
    t[:, :] = (210, 210, 210, 255)
    salvar(t, "volante")
    t = chapa("ferro_com_crosta", (78, 80, 82), 12, 0.10)
    r = rng("crosta")
    for _ in range(60):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        t[y, x, :3] = (218, 216, 206)
    salvar(t, "ferro_com_crosta")
    # a cacamba de escavadeira: o amarelo descascado ate o ferro ruivo, o aco gasto dos dentes, a madeira da caixa
    t = chapa("cacamba_amarela", (204, 160, 40), 16, 0.12, 0.12)
    r = rng("descascado")
    for _ in range(30):
        x, y = int(r.integers(0, 15)), int(r.integers(0, 16))
        t[y, x:x + 2, :3] = (124, 70, 40) if r.random() < 0.6 else (84, 70, 60)
    salvar(t, "cacamba_amarela")
    salvar(chapa("aco_gasto", (82, 84, 84), 10, 0.10), "aco_gasto")
    salvar(chapa("caixa_de_madeira", (124, 100, 70), 16, 0.20, 0.10), "caixa_de_madeira")
    # o furo da malha: o po de pedra do montinho, o furo escuro, a tampinha laranja, a haste de aco
    t = vazia()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 1.6:
                t[y, x] = (30, 28, 26, 255)
            elif d < 7.5:
                v = 196 - d * 6 + (rng("po").random() - 0.5) * 10
                t[y, x] = (v, v - 2, v - 8, 255 if d < 6.5 or (x + y) % 2 else 0)
    salvar(t, "furo_com_po")
    t = vazia()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d < 1.6:
                t[y, x] = (30, 28, 26, 255)
            elif d < 6 and (x * 5 + y * 3) % 4 == 0:
                t[y, x] = (186, 182, 172, 255)
    salvar(t, "furo_levado")
    salvar(chapa("tampinha", (214, 112, 40), 6, 0.08, 0.0), "tampinha")
    salvar(chapa("haste", (110, 112, 114), 8, 0.08), "haste")
    # o fardo: o papelao (as camadas desfiadas), a PET (o mosaico), a lata, o filme, a sucata de carro; a cinta; o queimado
    t = chapa("fardo_papelao", (156, 122, 82), 12, 0.12)
    for y in range(0, 16, 2):
        t[y, :, :3] = t[y, :, :3] * (0.85 if y % 4 else 1.1)
    salvar(t, "fardo_papelao")
    r = rng("pet")
    t = vazia()
    for y in range(16):
        for x in range(16):
            c = [(150, 196, 190), (70, 130, 70), (120, 80, 40), (70, 110, 170), (190, 214, 210)][int(((x // 3) * 7 + (y // 2) * 3) % 5)]
            t[y, x] = (*(np.array(c) + (r.random() - 0.5) * 20), 255)
    salvar(t, "fardo_pet")
    r = rng("lata")
    t = vazia()
    for y in range(16):
        for x in range(16):
            v = 168 + ((x * 3 + y * 5) % 7) * 6 + (r.random() - 0.5) * 20
            t[y, x] = (v, v + 2, v + 4, 255)
            if r.random() < 0.08:
                t[y, x, :3] = (180, 40, 40)
    salvar(t, "fardo_lata")
    r = rng("filme")
    t = vazia()
    for y in range(16):
        for x in range(16):
            v = 214 + (r.random() - 0.5) * 16
            t[y, x] = (v, v, v - 4, 255)
            if r.random() < 0.06:
                t[y, x, :3] = [(60, 110, 170), (200, 60, 50), (60, 150, 80)][int(r.integers(0, 3))]
    salvar(t, "fardo_filme")
    r = rng("sucata")
    t = vazia()
    for y in range(16):
        for x in range(16):
            c = [(180, 44, 40), (220, 220, 214), (52, 80, 140), (168, 170, 172), (40, 40, 42)][int(((x // 4) * 3 + (y // 3) * 2) % 5)]
            if r.random() < 0.18:
                c = (122, 70, 40)
            t[y, x] = (*(np.array(c, float) + (r.random() - 0.5) * 16), 255)
    salvar(t, "fardo_sucata")
    salvar(chapa("cinta", (40, 40, 40), 6, 0.06), "cinta")
    t = chapa("fardo_queimado", (40, 36, 32), 12, 0.20, 0.0)
    r = rng("queimado")
    for _ in range(30):
        x, y = int(r.integers(0, 16)), int(r.integers(0, 16))
        t[y, x, :3] = (80, 70, 60)
    salvar(t, "fardo_queimado")


# ================================================================================================= a fita de pregos
def fita(e):
    forma, desbotada = e["forma"], e["desbotada"]
    t = {"a": "fita_amarela_desbotada" if desbotada else "fita_amarela", "p": "fita_preta", "s": "prego", "c": "corda"}
    els = []

    def gomos(x0, x1, z, dz=0.0):
        saida = []
        x = x0
        k = 0
        while x < x1 - 0.1:
            w = min(3, x1 - x)
            zz = z + (0.6 if k % 2 else -0.6) + dz
            saida.append(B((x, 0, zz), (x + w, 1.6, zz + 4), "a" if k % 2 == 0 else "p", "nsewu"))
            saida.append(B((x + w / 2 - 0.3, 1.6, zz + 0.8), (x + w / 2 + 0.3, 2.6, zz + 1.4), "s", "nsewu"))
            saida.append(B((x + w / 2 - 0.3, 1.6, zz + 2.6), (x + w / 2 + 0.3, 2.6, zz + 3.2), "s", "nsewu"))
            x += 3
            k += 1
        return saida

    if forma == 0:
        els = gomos(0, 16, 6)
    elif forma == 1:
        # a ponta: a fita acaba no x 10, o cabo de puxar enrolado no chao
        els = gomos(0, 10, 6) + [B((11, 0, 4), (15, 0.8, 5), "c"), B((11, 0, 9), (15, 0.8, 10), "c"), B((11, 0, 5), (12, 0.8, 9), "c"),
                                  B((14, 0, 5), (15, 0.8, 9), "c"), B((10, 0, 7), (11, 0.6, 8), "c")]
    elif forma == 2:
        # sanfonada (meio recolhida): os gomos dobrados num monte de um bloco
        for k in range(5):
            els.append(B((3 + k * 0.4, k * 1.1, 4), (13 - k * 0.4, k * 1.1 + 1.1, 12), "a" if k % 2 == 0 else "p", "nsewu"))
        els += [B((5, 5.5, 6), (5.6, 6.5, 6.6), "s"), B((9, 5.5, 9), (9.6, 6.5, 9.6), "s")]
    elif forma == 3:
        # arrastada torta: a fita na diagonal (22,5 graus)
        els = gomos(-1, 17, 6)
        rodar(els, "y", 22.5, (8, 0, 8))
    else:
        # partida: o pedaço rasgado e os gomos soltos
        els = gomos(0, 8, 6) + [B((10, 0, 4), (13, 1.2, 8), "a"), B((12, 0, 10), (15, 1.2, 13), "p")]
    return "fita_de_pregos_%d_%d" % (forma, int(desbotada)), t, els, t["a"]


# ================================================================================================= os cones e o cavalete
CONE_T = {"corpo": "cone_corpo", "faixa": "cone_faixa", "base": "cone_base"}


def _cone(x=0.0, y=0.0, z=0.0):
    return mover([B((3, 0, 3), (13, 1, 13), "base"), B((4, 1, 4), (12, 4, 12), "corpo", "nsewu"), B((5, 4, 5), (11, 7, 11), "faixa", "nsewu"),
                  B((6, 7, 6), (10, 10, 10), "corpo", "nsewu"), B((7, 10, 7), (9, 12, 9), "corpo", "nsewu")], x, y, z)


def _pilha(n):
    """A pilha de n cones encaixados: a de baixo inteira, cada um a mais sobe 2 px (o anel da base aparece, a ponta sobe)."""
    els = _cone()
    for k in range(1, n):
        els += [B((3.2, 2 * k, 3.2), (12.8, 2 * k + 1, 12.8), "base", "nsewu"), B((7, 10 + 2 * (k - 1), 7), (9, 12 + 2 * k, 9), "corpo", "nsewu")]
    return els


def cones(e):
    forma = e["forma"]
    t = dict(CONE_T)
    if forma <= 2:
        els = _pilha(forma + 2)
    elif forma in (3, 4):
        # a pilha tombada de lado (a ponta para o norte), deitada em volta da beira de baixo; com um cone caido ao lado
        n = 3 if forma == 3 else 2
        els = deitar_x(mover(_pilha(n), 0, 0, -13), 1)
        # o deitar leva o z para o y: a pilha deitada fica de -10 a 0 e sobe 10, a beira da base no chao (o conserto de 12/11/2026: a
        # tombada e a com um caido saiam enterradas na calcada, so uma lasca a vista na foto)
        mover(els, 0, 10, 13 + 3)
        if forma == 4:
            els = mover(els, -3, 0, 0)
            els += mover(deitar_x(mover(_cone(), 0, 0, -13), 1), 7, 10, 15)
        for el in els:
            el["from"][0] = max(-1.0, el["from"][0])
    else:
        # o esmagado: o disco achatado por um carro (3 px), a borracha da base e a faixa amassada
        els = [B((2, 0, 2), (14, 1, 14), "base"), B((3, 1, 3), (13, 2.5, 13), "corpo"), B((5, 2.5, 4), (12, 3, 11), "faixa", "u")]
    return "cones_empilhados_%d" % forma, t, els, "cone_corpo"


def cavalete(e):
    forma = e["forma"]
    t = {"listra": "cavalete_listra", "pe": "cavalete_pe", "l": "pisca", "g": "ferro_escuro"}
    els = [B((1, 0, 5), (3, 14, 6), "pe"), B((1, 0, 10), (3, 14, 11), "pe"), B((13, 0, 5), (15, 14, 6), "pe"), B((13, 0, 10), (15, 14, 11), "pe"),
           B((0, 4, 7), (16, 7, 9), "listra")]
    if forma == 2:
        # partido: a tabua de cima quebrada no meio, a metade da esquerda no lugar, a da direita pendurada do pe dela
        els += [B((0, 10, 7), (8, 14, 9), "listra"), B((8, 10, 7), (16, 14, 9), "listra", rot=R("z", -45, (15, 12, 8)))]
    else:
        els.append(B((0, 10, 7), (16, 14, 9), "listra"))
        # o pisca: a lanterna ambar redonda na ponta da tabua de cima (apagada); a de lente quebrada so com a base e um caco
        els += [B((12.5, 14, 6.8), (15.5, 15, 9.2), "g")]
        if forma == 0:
            els += [B((12.8, 15, 6.5), (15.2, 18, 9.5), "l"), B((13.3, 18, 7), (14.7, 18.6, 9), "l")]
        else:
            els += [B((12.8, 15, 6.5), (15.2, 16, 9.5), "g"), B((13, 16, 8.6), (14, 17.5, 9.4), "l")]
    return "cavalete_com_pisca_%d" % forma, t, els, "cavalete_listra"


# ================================================================================================= o pilarete e o frade
def _poste_do_pilarete(tex):
    return [B((6.5, 1, 6.5), (9.5, 13, 9.5), tex), B((7, 13, 7), (9, 14, 9), tex, "nsewu"), B((5, 0, 5), (11, 1, 11), "pe"),
            B((5.3, 1, 5.3), (6, 1.6, 6), "g"), B((10, 1, 5.3), (10.7, 1.6, 6), "g"), B((5.3, 1, 10), (6, 1.6, 10.7), "g"),
            B((10, 1, 10), (10.7, 1.6, 10.7), "g")]


def _frade(forma, tex="f"):
    if forma in (5, 8):
        els = [B((4.5, 0, 4.5), (11.5, 3, 11.5), tex), B((5, 3, 5), (11, 6, 11), "fx"), B((5.5, 6, 5.5), (10.5, 9, 10.5), tex),
               B((6.5, 9, 6.5), (9.5, 10, 9.5), tex, "nsewu")]
        if forma == 8:
            els[2] = B((5.5, 6, 5.5), (8.5, 9, 10.5), tex)
            els += [B((9, 0, 12), (11, 1.5, 14), tex), B((12, 0, 9), (13.5, 1, 11), tex)]
        return els
    if forma in (6, 9):
        return [B((4, 0, 4), (12, 3, 12), "fx"), B((4.5, 3, 4.5), (11.5, 5, 11.5), tex), B((6, 5, 6), (10, 6, 10), tex, "nsewu")]
    return [B((5, 0, 5), (11, 8, 11), "fx"), B((5.5, 8, 5.5), (10.5, 9, 10.5), tex, "nsewu")]


def pilarete(e):
    forma = e["forma"]
    t = {"p": "pilarete_listrado" if forma != 1 else "pilarete_cinza", "pe": "chapa_do_pe", "g": "ferro_escuro", "f": "concreto_do_frade",
         "fx": "concreto_do_frade_faixa"}
    if forma in (0, 1):
        els = _poste_do_pilarete("p")
    elif forma == 2:
        # torto (batido): o poste deitado 22,5 graus em volta do pe, a chapa no chao
        poste = _poste_do_pilarete("p")
        els = poste[2:] + rodar(poste[:2], "x", -22.5, (8, 1, 6.5))
    elif forma == 3:
        # arrancado: a chapa com os quatro tocos de parafuso
        els = [B((5, 0, 5), (11, 1, 11), "pe"), B((5.3, 1, 5.3), (6, 2.2, 6), "g"), B((10, 1, 5.3), (10.7, 2.4, 6), "g"),
               B((5.3, 1, 10), (6, 1.8, 10.7), "g"), B((10, 1, 10), (10.7, 2, 10.7), "g")]
    elif forma == 4:
        # caido: o poste deitado no chao (ao longo de z) com a chapa arrancada na ponta
        els = [B((6.5, 0, 1), (9.5, 3, 13), "p"), B((7, 0.5, 13), (9, 2.5, 14), "p", "nsewu"), B((5, 0, -0.5), (11, 6, 0.5), "pe")]
    elif forma == 9:
        # o frade rolado: a meia bola deitada de lado, fora da fila
        els = deitar_x(mover(_frade(6), 0, 0, -12), 1)
        # de -8 a 0 depois do deitar: sobe 8, a meia bola no chao (antes, +4: metade enterrada na calcada; 12/11/2026)
        mover(els, 0, 8, 12)
    else:
        els = _frade(forma)
    return "pilarete_%d" % forma, t, els, t["p"] if forma <= 4 else "concreto_do_frade"


# ================================================================================================= a manilha
def _anel(z0, z1, r_fora, r_dentro, tex, dentro):
    """O tubo de concreto deitado ao longo de z (o octogono de fora e o vao de dentro), o meio em (8, r_fora)."""
    cx, cy = 8.0, r_fora
    a = r_fora * 0.42
    els = [E((cx - a, cy + r_dentro, z0), (cx + a, cy + r_fora, z1), {s: F(tex) for s in ("up", "north", "south")} | {"down": F(dentro)}),
           E((cx - a, cy - r_fora, z0), (cx + a, cy - r_dentro, z1), {s: F(tex) for s in ("down", "north", "south")} | {"up": F(dentro)}),
           E((cx - r_fora, cy - a, z0), (cx - r_dentro, cy + a, z1), {s: F(tex) for s in ("west", "north", "south")} | {"east": F(dentro)}),
           E((cx + r_dentro, cy - a, z0), (cx + r_fora, cy + a, z1), {s: F(tex) for s in ("east", "north", "south")} | {"west": F(dentro)})]
    for sx in (-1, 1):
        for sy in (-1, 1):
            mx = cx + sx * (r_fora + r_dentro) / 2 * 0.707
            my = cy + sy * (r_fora + r_dentro) / 2 * 0.707
            w = (r_fora - r_dentro)
            ang = 45 if sx * sy > 0 else -45
            els.append(E((mx - a * 0.9, my - w / 2, z0), (mx + a * 0.9, my + w / 2, z1), {s: F(tex) for s in ("up", "down", "north", "south")},
                         R("z", -ang, (mx, my, (z0 + z1) / 2))))
    return els


def manilha(e):
    forma = e["forma"]
    t = {"m": "manilha_rachada" if forma == 1 else "manilha", "d": "manilha_dentro"}
    if forma in (0, 1):
        els = _anel(0, 16, 7, 5, "m", "d")
    elif forma == 2:
        # a ponta da bolsa: o tubo e o anel mais largo na ponta do norte
        els = _anel(4, 16, 7, 5, "m", "d") + _anel(0, 4, 7.9, 5.6, "m", "d")
        for el in els:
            el["from"][1] = max(0, el["from"][1])
    else:
        # a quebrada: a metade de baixo e os cacos
        els = [el for el in _anel(2, 14, 7, 5, "m", "d") if el["to"][1] <= 7.5 or ("rotation" in el and el["from"][1] < 6)]
        els += [B((1, 0, 0), (4, 2, 3), "m"), B((11, 0, 13), (14, 1.5, 16), "m")]
    return "manilha_%d" % forma, t, els, "manilha"


# ================================================================================================= a pipa presa
# O APOIO DE VERDADE (a F1 da rota nova, 27/11/2026; o levantamento das ressalvas, 1.2): o pendurado encosta no apoio, nao na divisa do bloco.
# O poste de metal e' a barra de 4 x 4 px no MEIO do bloco (de 6 a 10): o BRACO deitado, no bloco de cima do tenis e da sacola, fica em
# y 22 a 26 e z 6 a 10 (ao longo do x: o tenis e a sacola ficam de traves, Rua4R.pipasNosPostes); o CANO em pe', no bloco ao sul da pipa e da
# armacao, em x 6 a 10 e z 22 a 26. Antes (a 4R), o desenho supunha o apoio no y 16 e no z 16: o tenis, a sacola, a pipa e a armacao
# ficavam a 6 px dele, no ar. A volta no apoio: os lados a 0,3 px das faces dele (a licao duas-faces-no-mesmo-plano-piscam) e o lado do
# peso deitado na face (o de cima no braco; o de tras no cano, puxado pela pipa): dois solidos de costas nao piscam.
BRACO = (22, 26, 6, 10)    # o braco: y de 22 a 26, z de 6 a 10
CANO = (6, 10, 22, 26)     # o cano: x de 6 a 10, z de 22 a 26
FOLGA_DO_APOIO = 0.3


def _subida(x, y0, z0, y1, z1, t):
    """O fio de 1 x 1 px de (y0, z0) a (y1, z1) na fatia x (de x a x + 1), girado em volta do eixo x (o eixo do braco) pelo angulo de 22,5
    mais perto da inclinacao (o jogo so aceita 0, 22,5 e 45: a licao do cubo roxo); o comprido acerta a altura y1."""
    ang = -22.5 if z1 < z0 else 22.5 if z1 > z0 else 0
    c = math.cos(math.radians(ang))
    comprido = (y1 - y0) / c
    el = B((x, y0, z0 - 0.5), (x + 1, y0 + comprido, z0 + 0.5), t)
    if ang:
        el["rotation"] = R("x", ang, (x + 0.5, y0, z0))
    return el


def _volta_no_braco(x0, x1, t, lados="ns", de=None, ate=None):
    """A volta por cima do braco (na fatia de x0 a x1, 1 px de grosso): o lado do norte e o do sul a 0,3 px das faces dele (z 4,7 a 5,7 e 10,3
    a 11,3), do y 21,5 ao 26, e a travessa deitada na face de cima (y 26 a 27), de 'de' a 'ate' em z (sem eles, de um lado ao outro). 'lados':
    os lados que descem ("ns" a volta inteira, a alca da sacola; "n" ou "s" a meia volta, o cadarco de um pe' so', que vai ate o no')."""
    y0, y1, z0, z1 = BRACO
    f = FOLGA_DO_APOIO
    els = []
    if "n" in lados:
        els.append(B((x0, 21.5, z0 - f - 1), (x1, y1, z0 - f), t))
    if "s" in lados:
        els.append(B((x0, 21.5, z1 + f), (x1, y1, z1 + f + 1), t))
    els.append(B((x0, y1, z0 - f - 1 if de is None else de), (x1, y1 + 1, z1 + f + 1 if ate is None else ate), t))
    return els


def _volta_no_cano(y0, t):
    """A volta da linha no cano (de y0 a y0 + 1): os lados e a frente a 0,3 px das faces dele (o vao de x 5,7 a 10,3 e de z 21,7 a 26,3) e o
    de tras deitado na face de tras (z 26), puxado pela pipa; 1 px de grosso."""
    x0, x1, z0, z1 = CANO
    f = FOLGA_DO_APOIO
    y1 = y0 + 1
    return [B((x0 - f - 1, y0, z0 - f - 1), (x1 + f + 1, y1, z0 - f), t), B((x0 - f - 1, y0, z0 - f), (x0 - f, y1, z1 + 1), t),
            B((x1 + f, y0, z0 - f), (x1 + f + 1, y1, z1 + 1), t), B((x0 - f, y0, z1), (x1 + f, y1, z1 + 1), t)]


def pipa(e):
    forma = e["forma"]
    t = {"p": "pipa_papel", "v": "vareta", "l": "linha", "s": "sacola", "sola": "tenis_sola", "couro": "tenis_couro", "detalhe": "tenis_detalhe",
         "dentro": "tenis_dentro", "c": "cadarco"}
    if forma in (0, 1):
        # a pipa enroscada (o losango de papel de pe, de costas para o que a segura, no sul), as varetas em cruz, a rabiola e a linha: as voltas
        # na frente dela (na arvore, o tronco e' cheio e comeca no z 16: o resto fica dentro dele) e a linha esticada ate o cano do poste, com
        # a volta nele (um modelo so' serve aos dois apoios)
        els = [B((7.75, 1, 13.4), (8.25, 15, 13.9), "v"), B((2, 9.5, 13.4), (14, 10, 13.9), "v")]
        if forma == 0:
            els.append(E((3.8, 3.8, 14), (12.2, 12.2, 14.2), {"north": F("p"), "south": F("p")}, R("z", 45, (8, 8, 14.1))))
            els += [B((7.8, -1, 13.8), (8.2, 1, 14.2), "l"), B((7.2, -3, 13.6), (8.8, -1, 14.4), "p"), B((7.8, -5, 13.8), (8.2, -3, 14.2), "l"),
                    B((7.4, -7, 13.6), (8.6, -5, 14.4), "p")]
        else:
            # os restos do papel rasgado presos nas varetas (a F1: antes, os dois pedaços boiavam longe delas, o PresosDa4RTest os achou soltos)
            els += [B((9.5, 8.6, 13.9), (12.5, 10.8, 14.1), "p"), B((7.1, 3.2, 13.9), (9.0, 6.0, 14.1), "p")]
        els += [B((5.5, 14, 13.4), (10.5, 15, 16), "l"), B((6, 10, 14), (7, 15, 16), "l")]
        # a linha esticada da pipa ao cano (1 px) e a volta nele
        els += [B((7.5, 14, 16), (8.5, 15, CANO[2] - FOLGA_DO_APOIO - 1), "l")] + _volta_no_cano(14, "l")
        return "pipa_presa_%d" % forma, t, els, "pipa_papel"
    if forma == 2:
        # o par de tenis pendurado pelos cadarcos: um pe' de cada lado do meio do braco, de bico para baixo, a boca a 4 e a 4,5 px abaixo dele;
        # cada cadarco (1 px, o cinza do cabo) sobe da lingua do pe' ate o lado do braco, girado 22,5 graus, da' a volta por cima e os dois se
        # juntam no no' em cima do braco (y 26,2 a 27,4, preso pelas travessas deitadas na face de cima)
        # cada pe' torcido 22,5 graus no cadarco (em volta do eixo de pe', pelo meio da boca), um para cada lado: de qualquer lado se ve um
        # pedaco da sola e um do cabedal (de chapado, a sola sozinha lia como uma placa branca)
        els = rodar(calcado.tenis_pendurado(5.5, 13.5, 5.0, sola_ao_norte=True), "y", 22.5, (6.5, 18.0, 6.0))
        els += rodar(calcado.tenis_pendurado(8.6, 13.0, 9.0, sola_ao_norte=False), "y", -22.5, (9.6, 17.5, 10.0))
        lado_n = BRACO[2] - FOLGA_DO_APOIO - 0.5
        lado_s = BRACO[3] + FOLGA_DO_APOIO + 0.5
        els += [_subida(6.6, 17.9, 6.85, 21.6, lado_n, "c"), _subida(8.4, 17.4, 9.15, 21.6, lado_s, "c")]
        els += _volta_no_braco(6.6, 7.6, "c", "n", ate=8.3) + _volta_no_braco(8.4, 9.4, "c", "s", de=7.7)
        # o no': os dois cadarcos amarrados em cima do braco
        els.append(B((7.1, 26.2, 7.3), (8.9, 27.4, 8.7), "c"))
        return "pipa_presa_2", t, els, "tenis_couro"
    if forma == 3:
        # a sacola presa pela alca no braco: amarrotada logo embaixo dele (a boca a 3 px), as alcas subindo dos dois lados e a volta por cima
        els = [B((5.4, 11.6, 6.3), (10.6, 17.2, 9.7), "s"), B((6.1, 10.4, 6.8), (9.6, 11.6, 9.2), "s"), B((6.4, 17.2, 6.9), (9.4, 19, 9.1), "s"),
               B((4.8, 13, 5.7), (6.6, 15.6, 6.3), "s"), B((9.6, 15.2, 9.7), (11.2, 16.8, 10.3), "s")]
        lado_n = BRACO[2] - FOLGA_DO_APOIO - 0.5
        lado_s = BRACO[3] + FOLGA_DO_APOIO + 0.5
        els += [_subida(7.0, 18.6, 6.9, 21.6, lado_n, "s"), _subida(8.0, 18.6, 9.1, 21.6, lado_s, "s")]
        els += _volta_no_braco(7.0, 9.0, "s")
        return "pipa_presa_3", t, els, "sacola"
    # a linha da pipa ate o chao (o fio fino de cima a baixo, uma volta no pe; nenhuma conta a poe no mundo)
    return "pipa_presa_4", t, [B((7.7, 0.5, 7.7), (8.3, 16, 8.3), "l"), B((5, 0, 6), (11, 0.5, 10), "l")], "linha"


# ================================================================================================= a pista de obstaculos
def obstaculo(e):
    forma = e["forma"]
    t = {"t": "tabua_de_treino", "u": "tubo_de_treino", "m": "malha_de_arame", "c": "corrente"}
    if forma == 0:
        # o muro de tabuas (o de baixo): as tabuas de pe, a travessa e a escora de tras
        els = [B((0, 0, 6), (16, 16, 8.5), "t"), B((0, 10, 8.5), (16, 12, 10), "t"), B((7, 0, 9), (9, 16, 10.5), "t", rot=R("x", 22.5, (8, 0, 9)))]
    elif forma == 1:
        # o de cima: as tabuas ate o y 12 e o caibro de cima
        els = [B((0, 0, 6), (16, 12, 8.5), "t"), B((0, 12, 5.5), (16, 14, 9), "t"), B((7, 0, 8.5), (9, 10, 10), "t")]
    elif forma == 2:
        # as barras: os dois tubos de pe e a barra na altura do peito
        els = [B((1, 0, 7), (3, 16, 9), "u"), B((13, 0, 7), (15, 16, 9), "u"), B((0, 12, 7.5), (16, 13.5, 8.5), "u")]
    elif forma == 3:
        # a trave de equilibrio: a viga deitada a 1 do chao, nos cavaletes
        els = [B((0, 8, 6), (16, 12, 10), "t"), B((2, 0, 4), (4, 8, 5), "u"), B((2, 0, 11), (4, 8, 12), "u"), B((12, 0, 4), (14, 8, 5), "u"),
               B((12, 0, 11), (14, 8, 12), "u"), B((2, 6, 4), (4, 8, 12), "u"), B((12, 6, 4), (14, 8, 12), "u")]
    elif forma == 4:
        # o arame baixo de rastejar: a malha deitada a 1 do chao nos piquetes de tubo
        els = [E((0, 12, 0), (16, 12.2, 16), {"up": F("m"), "down": F("m")}), B((0, 0, 0), (1.5, 13, 1.5), "u"), B((14.5, 0, 0), (16, 13, 1.5), "u"),
               B((0, 0, 14.5), (1.5, 13, 16), "u"), B((14.5, 0, 14.5), (16, 13, 16), "u")]
    elif forma == 5:
        # a escada horizontal: os dois tubos do lado no alto e os degraus, no pilar de tubo
        els = [B((0, 14, 2), (16, 15.5, 3.5), "u"), B((0, 14, 12.5), (16, 15.5, 14), "u"), B((7, 0, 7), (9, 14, 9), "u")]
        for x in (1, 5, 9, 13):
            els.append(B((x, 14.2, 3.5), (x + 1.2, 15.3, 12.5), "u"))
    elif forma == 6:
        # o portico caido: a viga deitada no chao e as correntes amontoadas
        els = [B((0, 0, 6), (16, 3, 9), "u"), B((3, 0, 9.5), (8, 1.5, 13), "c"), B((10, 0, 2), (14, 1.2, 5.5), "c")]
    else:
        # a tabua podre caida
        els = [B((1, 0, 4), (15, 1.5, 8), "t", rot=R("y", 22.5, (8, 0, 6))), B((4, 0, 10), (11, 1, 13), "t")]
    return "obstaculo_de_treino_%d" % forma, t, els, "tabua_de_treino"


# ================================================================================================= a maca, a cadeira e o extintor
def _maca(y, lona="l"):
    return [B((0.5, y, 3.5), (15.5, y + 1.2, 4.7), "a"), B((0.5, y, 11.3), (15.5, y + 1.2, 12.5), "a"), B((2, y + 0.2, 4.7), (14, y + 0.8, 11.3), lona),
            B((2.5, y - 0.2, 4.7), (3.5, y + 0.4, 11.3), "a"), B((12.5, y - 0.2, 4.7), (13.5, y + 0.4, 11.3), "a")]


def maca(e):
    forma = e["forma"]
    t = {"a": "aluminio_fosco", "l": "lona_oliva", "r": "lona_rasgada", "u": "tubo_de_treino"}
    if forma == 0:
        els = _maca(1.4) + [B((2, 0, 3.6), (3, 1.4, 4.6), "a"), B((13, 0, 3.6), (14, 1.4, 4.6), "a"), B((2, 0, 11.4), (3, 1.4, 12.4), "a"),
                            B((13, 0, 11.4), (14, 1.4, 12.4), "a")]
    elif forma == 1:
        # nos cavaletes (as duas tesouras de tubo em X)
        els = _maca(8)
        for x in (2.5, 12.5):
            els += [B((x, 0, 3), (x + 1, 11, 4), "u", rot=R("x", 22.5, (x, 4, 8))), B((x, 0, 12), (x + 1, 11, 13), "u", rot=R("x", -22.5, (x, 4, 8)))]
    elif forma in (2, 3):
        # de pe encostada na parede (o sul) ou dobrada (os varoes juntos, a lona enrolada)
        if forma == 2:
            els = [B((3.5, 0, 14), (4.7, 16, 15.2), "a"), B((11.3, 0, 14), (12.5, 16, 15.2), "a"), B((4.7, 1, 14.3), (11.3, 15, 14.9), "l")]
        else:
            els = [B((6.5, 0, 14), (7.7, 16, 15.2), "a"), B((8.3, 0, 14), (9.5, 16, 15.2), "a"), B((6, 3, 12.6), (10, 13, 14), "l")]
    else:
        els = _maca(1.4, "r") + [B((2, 0, 3.6), (3, 1.4, 4.6), "a"), B((13, 0, 11.4), (14, 1.4, 12.4), "a")]
    return "maca_de_lona_%d" % forma, t, els, "lona_oliva"


def cadeira(e):
    forma, cor = e["forma"], e["cor"]
    t = {"u": "aluminio_fosco", "l": "lona_oliva" if cor == 0 else "lona_areia"}
    nome = "cadeira_de_campanha_%d_%d" % (forma, cor)
    if forma in (0, 4):
        # aberta: as pernas em X dos lados, o assento de lona a 7, o encosto atras, os bracos
        els = []
        for x in (2, 13):
            els += [B((x, 0, 3), (x + 1, 10, 4), "u", rot=R("x", 22.5, (x, 0, 3))), B((x, 0, 12), (x + 1, 10, 13), "u", rot=R("x", -22.5, (x, 0, 13))),
                    B((x, 10, 3), (x + 1, 11, 12), "u"), B((x, 7, 12), (x + 1, 15, 13), "u")]
        if forma == 0:
            els += [B((3, 6.5, 3.5), (13, 7.3, 12), "l"), B((3, 8, 12.2), (13, 14, 12.8), "l")]
        else:
            els += [B((3, 6.8, 3.6), (13, 7.4, 4.4), "u"), B((3, 6.8, 11.2), (13, 7.4, 12), "u")]
        return nome, t, els, t["l"]
    if forma == 1:
        # tombada de costas: o encosto no chao, as pernas para o alto (a cadeira de pe deitada para o sul)
        els = [B((2, 0, 1), (14, 1, 12), "l"), B((2, 1, 2), (3, 9, 3), "u"), B((13, 1, 2), (14, 9, 3), "u"), B((2, 1, 9), (3, 7, 10), "u"),
               B((13, 1, 9), (14, 7, 10), "u"), B((2, 8, 2.5), (14, 9, 3.5), "u")]
        return nome, t, els, t["l"]
    if forma == 2:
        # dobrada encostada na parede (o sul): o pacote chato de pe
        els = [B((4, 0, 13.5), (12, 15, 15.5), "l"), B((3.5, 0, 13.2), (4.5, 16, 15.8), "u"), B((11.5, 0, 13.2), (12.5, 16, 15.8), "u")]
        return nome, t, els, t["l"]
    # dobrada deitada no chao
    els = [B((1, 0, 4), (15, 2, 12), "l"), B((0.5, 0, 3.5), (15.5, 2.4, 4.5), "u"), B((0.5, 0, 11.5), (15.5, 2.4, 12.5), "u")]
    return nome, t, els, t["l"]


def extintor(e):
    forma, desbotada = e["forma"], e["desbotada"]
    t = {"v": "extintor_rosa" if desbotada else "extintor", "b": "borracha_preta", "u": "aluminio_fosco", "g": "ferro_escuro"}

    def de_pe():
        return [B((4.5, 3, 5.5), (11.5, 19, 12.5), "v"), B((5.5, 3, 4.5), (10.5, 19, 13.5), "v"), B((6, 19, 6), (10, 20, 12), "v"),
                B((7, 20, 8), (9, 22, 10), "g"), B((7.5, 21, 5), (8.5, 22, 8), "g"),
                B((3, 0, 12), (4.5, 6, 18), "b"), B((11.5, 0, 12), (13, 6, 18), "b"),
                B((4.5, 2.5, 14.5), (11.5, 3.5, 15.5), "u"), B((4.5, 3, 13), (5.5, 18, 14), "u"), B((10.5, 3, 13), (11.5, 18, 14), "u"),
                B((4.5, 17, 13), (11.5, 18, 14), "u"), B((7, 0, 3), (9, 3, 5), "u")]

    if forma in (0, 3):
        els = de_pe()
        els += [B((11.5, 8, 7), (13.5, 12, 11), "b"), B((12, 7, 8), (13, 8, 10), "b")]
        if forma == 3:
            els = [el for el in els if el["from"][0] < 11.5 or el["from"][1] > 6]
            rodar(els, "z", -22.5, (4, 0, 8))
    elif forma == 1:
        els = de_pe() + [B((8, 0, 0), (9, 1, 6), "b"), B((4, 0, -4), (9, 1, 0), "b"), B((3, 0, -6), (5, 1.5, -4), "g")]
        for el in els:
            el["from"][2] = max(-16, el["from"][2])
    else:
        # tombado de costas: o cilindro deitado (o alto para o sul), as rodas para o alto
        els = [B((4.5, 0, 0), (11.5, 7, 15), "v"), B((5.5, 0.5, -1), (10.5, 6.5, 0), "v"), B((7, 2, 15), (9, 4, 17), "g"),
               B((3, 5, -3), (4.5, 11, 3), "b"), B((11.5, 5, -3), (13, 11, 3), "b"), B((7, 7, 9), (9, 9, 12), "u")]
    return "extintor_sobre_rodas_%d_%d" % (forma, int(desbotada)), t, els, t["v"]


# ================================================================================================= o tombador
TAN = math.tan(math.radians(22.5)) * 16


def tombador(e):
    forma, altura = e["forma"], e["altura"]
    t = {"x": "chapa_xadrez", "g": "grelha", "c": "concreto_do_fosso", "k": "cromado", "m": "mureta_listrada", "y": "viga_amarela",
         "f": "ferro_escuro"}
    if forma not in (1, 6):
        altura = 0
    nome = "tombador_de_caminhao_%d_%d" % (forma, altura)
    if forma == 0:
        # deitado: a placa no nivel do chao, por cima do fosso
        els = [B((0, 14, 0), (16, 16, 16), "x")]
    elif forma == 1:
        # a placa inclinada (22,5 graus, subindo para o sul): a beira do norte na 'altura' (px), a do sul 6,6 px acima; a viga de baixo
        els = [E((0, altura - 2, 0), (16, altura, 16), {s: F("x") for s in ("up", "down", "east", "west", "north", "south")},
                 R("x", -22.5, (0, altura - 2, 0), True)),
               E((6, altura - 5, 0), (10, altura - 2, 16), {s: F("y") for s in ("down", "east", "west", "north", "south")},
                 R("x", -22.5, (0, altura - 2, 0), True))]
    elif forma == 2:
        # a grelha por cima do fosso (o vão de 2 em 2 px) e a cantoneira
        els = [E((0, 15, 0), (16, 16, 16), {s: F("g") for s in ("up", "down")}), B((0, 14, 0), (16, 16, 1), "f"), B((0, 14, 15), (16, 16, 16), "f")]
    elif forma == 3:
        # sem a grelha: só a cantoneira da beira do fosso aberto
        els = [B((0, 14, 0), (16, 16, 1.5), "f"), B((0, 14, 14.5), (16, 16, 16), "f")]
    elif forma == 4:
        # o cilindro hidraulico esticado (de baixo do fosso ate a placa): o tubo grosso e a haste cromada, a 45 graus
        els = [B((6, -4, 4), (10, 12, 8), "y", rot=R("x", -45, (8, -4, 6))), B((6.8, 12, 4.8), (9.2, 22, 7.2), "k", rot=R("x", -45, (8, -4, 6)))]
    elif forma == 5:
        # a mureta de concreto com as listras
        els = [B((0, 0, 12), (16, 16, 16), "m")]
    elif forma == 6:
        # a placa torta (a plataforma torcida, caida de lado no fosso)
        els = [E((0, altura - 2, 0), (16, altura, 16), {s: F("x") for s in ("up", "down", "east", "west", "north", "south")},
                 R("z", 22.5, (0, altura - 2, 8), True))]
    else:
        # o pivo (a articulacao na ponta do fosso: o eixo grosso deitado e os mancais)
        els = [B((0, 10, 5), (16, 14, 9), "k"), B((1, 0, 3), (4, 12, 11), "y"), B((12, 0, 3), (15, 12, 11), "y")]
    return nome, t, els, "chapa_xadrez"


# ================================================================================================= a valvula de volante
def _volante(y, tinto=True):
    ext = [B((4, y, 4), (12, y + 1, 5), "w"), B((4, y, 11), (12, y + 1, 12), "w"), B((4, y, 5), (5, y + 1, 11), "w"), B((11, y, 5), (12, y + 1, 11), "w"),
           B((7.5, y, 5), (8.5, y + 0.8, 11), "w"), B((5, y, 7.5), (11, y + 0.8, 8.5), "w")]
    for el in ext:
        for f in el["faces"].values():
            f["tintindex"] = 0
    return ext


def valvula(e):
    forma, crosta = e["forma"], e["crosta"]
    corpo = "ferro_com_crosta" if crosta else "ferro_fundido"
    t = {"c": corpo, "f": "ferro_fundido", "w": "volante", "p": "tubo_de_treino"}
    nome = "valvula_de_volante_%d_%d" % (forma, int(crosta))
    if forma == 4:
        return nome, t, _volante(0), "volante"
    if forma == 3:
        # a de canto: o cano sobe do chao e vira para o norte; a valvula no lance deitado
        els = [B((6, 0, 6), (10, 10, 10), "p"), B((6, 6, 0), (10, 10, 6), "p"), B((5, 5, 1), (11, 11, 2.5), "c"), B((5.5, 10, 1.5), (10.5, 12, 5), "c"),
               B((7.5, 12, 2.5), (8.5, 16, 3.5), "f")]
        els += mover(_volante(16), 0, 0, -5)
        return nome, t, els, corpo
    # no tubo (ao longo de z, no meio): o corpo entre os flanges, a haste e o volante (aberta: 4 px mais alta)
    els = [B((6, 6, 0), (10, 10, 4), "p"), B((6, 6, 12), (10, 10, 16), "p"), B((4.5, 4.5, 4), (11.5, 11.5, 5.5), "c"), B((4.5, 4.5, 10.5), (11.5, 11.5, 12), "c"),
           B((5, 5, 5.5), (11, 11, 10.5), "c"), B((6, 11, 6.5), (10, 13, 9.5), "c")]
    topo = 13 + (4 if forma == 1 else 0)
    els.append(B((7.5, 13, 7.5), (8.5, topo + 2, 8.5), "f"))
    if forma == 2:
        els.append(B((7, topo + 1, 7), (9, topo + 2.5, 9), "f"))
    else:
        els += _volante(topo + 2)
    return nome, t, els, corpo


# ================================================================================================= a cacamba e os dentes
def _cacamba_inteira(forma, dentes, pa):
    """A cacamba no quadro de 32 x 16 x 32 (a lamina para o norte): o casco, as orelhas e os dentes."""
    els = []
    larg0, larg1 = (2, 30) if pa else (5, 27)
    if forma == 0:
        # de boca para cima: o fundo curvo no chao, o casco subindo atras, as orelhas em cima, a lamina na frente
        els += [B((larg0, 0, 4), (larg1, 2, 28), "y"), B((larg0, 2, 22), (larg1, 9, 26), "y"), B((larg0, 2, 26), (larg1, 7, 29), "y"),
                B((larg0, 0, 2), (larg1, 4, 4), "a"), B((larg0 - 1, 0, 4), (larg0, 10, 26), "y"), B((larg1, 0, 4), (larg1 + 1, 10, 26), "y")]
        if not pa:
            els += [B((10, 9, 20), (13, 14, 26), "y"), B((19, 9, 20), (22, 14, 26), "y"), B((9.5, 11, 22), (22.5, 12.5, 23.5), "f")]
    elif forma == 1:
        # de boca para baixo: o casco como um teto curvo, a lamina e os dentes no chao
        els += [B((larg0, 8, 6), (larg1, 10, 28), "y"), B((larg0, 2, 26), (larg1, 9, 29), "y"), B((larg0, 0, 4), (larg1, 2, 7), "a"),
                B((larg0 - 1, 0, 4), (larg0, 10, 28), "y"), B((larg1, 0, 4), (larg1 + 1, 10, 28), "y")]
        if not pa:
            els += [B((10, 10, 14), (13, 14, 22), "y"), B((19, 10, 14), (22, 14, 22), "y")]
    else:
        # de lado: deitada numa orelha, a boca para o norte
        els += [B((larg0, 0, 8), (larg1, 12, 10), "y"), B((larg0, 0, 10), (larg1, 2, 26), "y"), B((larg0, 10, 10), (larg1, 12, 26), "y"),
                B((larg0, 0, 4), (larg1, 12, 8), "a")]
    # os dentes na lamina (5, 3 ou nenhum; a pa carregadeira tem a lamina reta sem dentes)
    if not pa and dentes < 2:
        xs = [7, 11.5, 16, 20.5, 25] if dentes == 0 else [7, 16, 25]
        for x in xs:
            if forma == 2:
                els.append(B((x - 1.5, 4, 1), (x + 1.5, 8, 4), "a"))
            else:
                els.append(B((x - 1.5, 0, -2), (x + 1.5, 3, 2.5), "a"))
    return els


def cacamba(e):
    parte, forma, dentes, pa = e["parte"], e["forma"], e["dentes"], e["pa"]
    t = {"y": "cacamba_amarela", "a": "aco_gasto", "f": "ferro_escuro"}
    if pa:
        dentes = 2
    px, pz = parte % 2, parte // 2
    els = _recortar(_cacamba_inteira(forma, dentes, pa), px, 0, pz)
    if not els:
        els = [B((7, 0, 7), (9, 0.2, 9), "a")]
    return "cacamba_de_escavadeira_%d_%d_%d_%d" % (parte, forma, dentes, int(pa)), t, els, "cacamba_amarela"


def dentes(e):
    forma = e["forma"]
    t = {"a": "aco_gasto", "m": "caixa_de_madeira"}
    d = lambda x, z, y=0.0: B((x, y, z), (x + 3, y + 3, z + 5), "a")
    if forma == 0:
        els = [d(3, 3), d(7, 4), d(5, 8), d(9, 9), d(5.5, 5, 3), d(8, 6.5, 3)]
    elif forma == 1:
        els = [B((2, 0, 3), (14, 1, 13), "m"), B((2, 1, 3), (14, 6, 4), "m"), B((2, 1, 12), (14, 6, 13), "m"), B((2, 1, 4), (3, 6, 12), "m"),
               B((13, 1, 4), (14, 6, 12), "m"), d(4, 5, 1), d(8, 6, 1), d(5, 8, 3)]
    else:
        els = [d(2, 3), B((10, 0, 9), (13, 3, 14), "a", rot=R("y", 45, (11.5, 0, 11.5)))]
    return "dentes_soltos_%d" % forma, t, els, "aco_gasto"


def furo(e):
    forma = e["forma"]
    t = {"p": "furo_com_po" if forma != 2 else "furo_levado", "t": "tampinha", "h": "haste"}
    els = [E((0, 0, 0), (16, 0.6, 16), {"up": F("p"), "down": F("p")}), B((5, 0.6, 5), (11, 1.4, 11), "p", "u") if forma == 0 else None]
    els = [el for el in els if el]
    if forma == 1:
        els.append(B((6.6, 0.6, 6.6), (9.4, 1.6, 9.4), "t"))
    if forma == 3:
        els = [B((0, 0, 5), (16, 1, 6), "h"), B((1, 0, 9), (15, 1, 10), "h", rot=R("y", 22.5, (8, 0, 9.5))), B((2, 0, 12), (14, 1, 13), "h")]
    return "furo_da_malha_%d" % forma, t, els, "furo_com_po"


# ================================================================================================= o fardo
FARDO = ["fardo_papelao", "fardo_pet", "fardo_lata", "fardo_filme", "fardo_sucata"]


def fardo(e):
    materia, estado = e["materia"], e["estado"]
    t = {"m": FARDO[materia] if estado != 3 else "fardo_queimado", "c": "cinta"}
    nome = "fardo_de_reciclavel_%d_%d" % (materia, estado)
    cintas = lambda y1: [B((0.8, 0, 3), (15.2, y1 + 0.2, 4), "c", "nsewu"), B((0.8, 0, 7.5), (15.2, y1 + 0.2, 8.5), "c", "nsewu"),
                         B((0.8, 0, 12), (15.2, y1 + 0.2, 13), "c", "nsewu")]
    if estado in (0, 3):
        els = [B((1, 0, 1), (15, 12, 15), "m")] + cintas(12)
        if estado == 3:
            els[0] = B((1, 0, 1), (15, 10, 15), "m")
            els = els[:1] + [B((1, 10, 1), (9, 12, 9), "m")] + cintas(10)[:2]
    elif estado == 1:
        # desmanchado: a cinta arrebentada, o fardo arriado e o que espalhou em volta
        els = [B((2, 0, 2), (14, 6, 14), "m"), B((0, 0, 0), (5, 2, 4), "m"), B((11, 0, 12), (16, 1.5, 16), "m"), B((12, 0, 0), (16, 1, 3), "m"),
               B((1.8, 0, 7), (14.2, 6.2, 8), "c", "nsewu"), B((14, 0, 7), (16, 0.4, 8), "c")]
    else:
        # tombado: o fardo de lado (as cintas na outra direcao)
        els = [B((1, 0, 2), (15, 14, 14), "m"), B((3, 0, 1.8), (4, 14.2, 14.2), "c", "nsewu"), B((7.5, 0, 1.8), (8.5, 14.2, 14.2), "c", "nsewu"),
               B((12, 0, 1.8), (13, 14.2, 14.2), "c", "nsewu")]
    return nome, t, els, t["m"]


def modelos():
    bloco("fita_de_pregos", {"forma": range(5), "desbotada": (False, True)}, fita)
    bloco("cones_empilhados", {"forma": range(6)}, cones)
    bloco("cavalete_com_pisca", {"forma": range(3)}, cavalete)
    bloco("pilarete", {"forma": range(10)}, pilarete)
    bloco("manilha", {"forma": range(4)}, manilha)
    bloco("pipa_presa", {"forma": range(5)}, pipa, item_de="pipa_presa_item")
    # o ICONE do item (a revisão da F1): a pipa inteira sem a linha esticada ate' o cano e sem a volta nele (o que passa do z 16 saia do slot)
    nome, t, els, part = pipa({"forma": 0})
    modelo("pipa_presa_item", t, [e for e in els if e["to"][2] <= 16.0001], part)
    bloco("obstaculo_de_treino", {"forma": range(8)}, obstaculo)
    bloco("maca_de_lona", {"forma": range(5)}, maca)
    bloco("cadeira_de_campanha", {"forma": range(5), "cor": range(2)}, cadeira)
    bloco("extintor_sobre_rodas", {"forma": range(4), "desbotada": (False, True)}, extintor)
    bloco("tombador_de_caminhao", {"forma": range(8), "altura": range(16)}, tombador, item_de="tombador_de_caminhao_0_0")
    bloco("valvula_de_volante", {"forma": range(5), "cor": range(3), "crosta": (False, True)}, valvula)
    bloco("cacamba_de_escavadeira", {"parte": range(4), "forma": range(3), "dentes": range(3), "pa": (False, True)}, cacamba)
    bloco("dentes_soltos", {"forma": range(3)}, dentes)
    bloco("furo_da_malha", {"forma": range(4)}, furo)
    bloco("fardo_de_reciclavel", {"materia": range(5), "estado": range(4)}, fardo)
