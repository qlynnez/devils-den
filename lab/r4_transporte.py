# -*- coding: utf-8 -*-
"""As texturas e os modelos dos TRANSPORTES da frente 4R (o lab/gera_4r.py os chama): os miudos do patio do aeroporto (o colete, o
abafador, os bastoes, as etiquetas, a luva e a cinta, o monte), o terceiro trilho do metro (com a tabua de protecao), o sinal do tunel, a
cabeca e o mastro do sinal da ferrovia. A cabeca do sinal com as lentes e um desenho so (a do tunel e a do mastro: a lista secao 4). O
abafador e o desenho dos epis_largados da 3I (as duas conchas e a haste em U deitadas no chao, nas mesmas cores)."""
import numpy as np

from r4_base import B, E, F, R, bloco, chapa, espelhar_x, mover, rng, rodar, salvar, vazia

DIGITOS = {
    "1": ["010", "110", "010", "010", "111"], "2": ["111", "001", "111", "100", "111"], "3": ["111", "001", "111", "001", "111"],
    "4": ["101", "101", "111", "001", "001"], "7": ["111", "001", "010", "010", "010"],
}


def texturas():
    # os miudos do patio: o colete laranja com as faixas cinza-prata, o abafador (as cores da 3I), os bastoes, as etiquetas, a luva, a cinta
    t = chapa("colete", (226, 108, 34), 12, 0.12)
    for y in (4, 5, 10, 11):
        t[y, :, :3] = (196, 198, 196)
    salvar(t, "colete")
    salvar(chapa("abafador_laranja", (214, 112, 36), 8, 0.08), "abafador_laranja")
    salvar(chapa("abafador_amarelo", (222, 184, 44), 8, 0.08), "abafador_amarelo")
    salvar(chapa("plastico_preto", (34, 34, 36), 6, 0.06), "plastico_preto")
    salvar(chapa("bastao", (232, 120, 40), 6, 0.06, 0.0), "bastao")
    t = chapa("etiqueta", (232, 232, 226), 4, 0.05, 0.0)
    t[:, 12:, :3] = (70, 150, 90)
    salvar(t, "etiqueta")
    salvar(chapa("luva", (150, 120, 84), 14, 0.12), "luva")
    t = chapa("cinta_de_carga", (218, 176, 40), 8, 0.10)
    t[:, 7:9, :3] = t[:, 7:9, :3] * 0.8
    salvar(t, "cinta_de_carga")
    # o terceiro trilho: o aco enferrujado, o isolador de ceramica, a tabua amarela desbotada
    salvar(chapa("trilho_de_energia", (108, 92, 80), 12, 0.15, 0.08, poeira=(110, 70, 44)), "trilho_de_energia")
    salvar(chapa("isolador", (226, 224, 216), 6, 0.08, 0.06), "isolador")
    t = chapa("tabua_de_protecao", (208, 180, 70), 12, 0.20, 0.08)
    for x in range(0, 16, 5):
        t[:, x, :3] = t[:, x, :3] * 0.85
    salvar(t, "tabua_de_protecao")
    # o sinal: a caixa preta, as lentes apagadas (o vermelho, o amarelo e o verde escuros), a lente quebrada, a placa do numero, a pa
    salvar(chapa("caixa_do_sinal", (38, 38, 40), 6, 0.06, 0.04), "caixa_do_sinal")
    salvar(chapa("lente_do_sinal_vermelha", (92, 24, 22), 6, 0.04, 0.0), "lente_do_sinal_vermelha")
    salvar(chapa("lente_do_sinal_amarela", (110, 84, 20), 6, 0.04, 0.0), "lente_do_sinal_amarela")
    salvar(chapa("lente_do_sinal_verde", (22, 70, 40), 6, 0.04, 0.0), "lente_do_sinal_verde")
    t = vazia()
    r = rng("lente_quebrada")
    for y in range(16):
        for x in range(16):
            if r.random() < 0.35:
                t[y, x] = (120, 130, 126, 230)
    salvar(t, "lente_quebrada")
    for k, num in enumerate(("12", "34", "71")):
        t = chapa("placa_numero_%d" % k, (230, 230, 224), 4, 0.05, 0.0)
        for i, ch in enumerate(num):
            for y, linha in enumerate(DIGITOS[ch]):
                for x, v in enumerate(linha):
                    if v == "1":
                        t[5 + y, 3 + i * 6 + x, :3] = (24, 24, 24)
        salvar(t, "placa_numero_%d" % k)
    t = chapa("pa_do_sinal", (180, 40, 34), 8, 0.08)
    t[:, 9:12, :3] = (226, 226, 220)
    salvar(t, "pa_do_sinal")
    salvar(chapa("mastro_preto", (34, 34, 36), 8, 0.08, 0.06), "mastro_preto")


# ================================================================================================= os miudos do patio
def _colete(x, z):
    return [B((x, 0, z), (x + 6, 0.8, z + 7), "c"), B((x + 0.5, 0.8, z + 1), (x + 3, 1.6, z + 5), "c"), B((x + 3.5, 0.8, z + 2), (x + 6, 1.4, z + 6), "c")]


def _abafador(x, z, cor="l"):
    """O abafador de concha (o desenho dos epis_largados da 3I): as duas conchas e a haste em U deitadas no chao."""
    return [B((x, 0, z), (x + 3, 2.5, z + 5), cor), B((x + 6, 0, z), (x + 9, 2.5, z + 5), cor), B((x + 1, 0.3, z - 1.6), (x + 8, 1.1, z - 0.8), "k"),
            B((x + 1, 0.3, z - 0.8), (x + 1.8, 1.1, z + 0.4), "k"), B((x + 7.2, 0.3, z - 0.8), (x + 8, 1.1, z + 0.4), "k")]


def _bastoes(x, z):
    return [B((x, 0, z), (x + 1.2, 1.2, z + 6.5), "b"), B((x + 2, 0, z + 1), (x + 3.2, 1.2, z + 7.5), "b", rot=R("y", 22.5, (x + 2.6, 0, z + 4)))]


def _etiquetas(x, z):
    return [B((x, 0, z), (x + 1.5, 0.2, z + 5), "e"), B((x + 2.5, 0, z + 1), (x + 4, 0.2, z + 6), "e", rot=R("y", -22.5, (x + 3, 0, z + 3))),
            B((x + 5, 0, z), (x + 6.5, 0.2, z + 4.5), "e")]


def miudos(e):
    forma, espelho = e["forma"], e["espelho"]
    t = {"c": "colete", "l": "abafador_laranja", "a": "abafador_amarelo", "k": "plastico_preto", "b": "bastao", "e": "etiqueta", "v": "luva",
         "n": "cinta_de_carga"}
    if forma == 0:
        els = _colete(5, 4)
    elif forma == 1:
        els = _abafador(3.5, 5, "a")
    elif forma == 2:
        els = _bastoes(6, 4)
    elif forma == 3:
        els = _etiquetas(4, 5)
    elif forma == 4:
        els = [B((3, 0, 3), (7, 1.5, 7.5), "v"), B((3.3, 0, 1.5), (6.7, 1, 3), "v"), B((8, 0, 6), (14, 0.6, 8), "n"), B((8, 0, 8), (10, 0.6, 13), "n")]
    else:
        els = _colete(1, 1) + mover(_bastoes(0, 0), 9, 0, 8) + _etiquetas(8, 2)
    if espelho:
        els = espelhar_x(els)
    return "miudos_do_patio_%d_%d" % (forma, int(espelho)), t, els, "colete"


# ================================================================================================= o terceiro trilho
def terceiro(e):
    forma = e["forma"]
    # a autoauditoria final (13/11/2026, o item B.5): o NIVEL (0 a 15 px) sobe o desenho ate o trilho da via ao lado (o lastro da via fica
    # de 2 a 17 px no bloco dele, pelo greide; o desenho de antes, o nivel 0, so batia com o nivel 2, e no nivel 16 da maioria das linhas o
    # terceiro trilho ficava afundado 12 a 14 px na beira); o lastro enche a coluna ate o pe dos isoladores
    nivel = e.get("nivel", 0)
    t = {"r": "trilho_de_energia", "i": "isolador", "t": "tabua_de_protecao", "g": "ferro_escuro"}
    # ao longo de x; o trilho da linha fica no sul (a facing aponta para longe dele). A volta do integrador (13/11/2026): o trilho de fora da
    # via (o do bloco dono, de bitola larga) corre de 11 a 13 px no sul desta coluna, onde o desenho de antes punha o terceiro trilho (de 11
    # a 14): com o nivel do B.5, ele subia para cima do trilho de fora. Agora as pecas ficam do lado de fora dele, de 5 a 10 px (nada passa
    # de 11: as rodas do auto de linha correm de 11 a 13); os suportes da tabua em cima dos isoladores de fora. A reverificacao do integrador
    # (14/11/2026): os isoladores de x 1-3 e 13-15 entram nas pontas dos dormentes da via (ate 20 px do eixo), e o topo deles batia no dos
    # dormentes (o mesmo plano: as manchas piscavam); agora o topo fica 0,5 px acima
    isoladores = [B((x, 0, 6.5), (x + 2, 3.5, 9.5), "i") for x in (1, 7, 13)]
    if forma == 3:
        # arrancado: so os isoladores nus (levaram o aco)
        els, nome, particula = isoladores, "terceiro_trilho_3", "isolador"
    else:
        if forma == 4:
            # o torto: girado em volta de um ponto 1 px mais para fora (a ponta girada vai ate 11, encostada no trilho de fora)
            trilho = [B((0, 3, 6), (16, 5, 8), "r")]
            rodar(trilho, "y", 22.5, (8, 4, 7))
        else:
            trilho = [B((0, 3, 7), (16, 5, 9), "r")]
        els = isoladores + trilho
        if forma == 0:
            # a tabua de protecao por cima do trilho, nos suportes (em cima dos isoladores de fora, do lado de fora do trilho). A reverificacao
            # (14/11/2026): a tabua 2 px acima do topo do trilho encostava na corda de baixo do truque dos vagoes do metro (de 14 a 16 px do
            # eixo, 2 px acima do trilho) e, nas rampas, entrava ate 1 px nela; agora fica deitada no trilho, 1 px acima do topo dele
            els += [B((0, 5, 5), (16, 6, 10), "t"), B((1.5, 3.5, 6.5), (2.5, 5, 7), "g"), B((13.5, 3.5, 6.5), (14.5, 5, 7), "g")]
        elif forma == 2:
            # a tabua caida no lastro, do lado de fora (longe do trilho da via). A reverificacao (14/11/2026): a laje do lastro do dono (a via)
            # cobre a beira inteira (MEIA_LAJE, 24,5 px do eixo) com o topo 2 px acima do pe dos isoladores, e a tabua de 0 a 1 ficava dentro
            # dela (a forma 2 saia igual a forma 1); agora de 1 a 3: o pe dentro da laje em toda rampa, o topo 1 px acima dela
            els.append(B((4, 1, 1.5), (12, 3, 3.5), "t", rot=R("y", 22.5, (8, 1, 2.5))))
        nome, particula = "terceiro_trilho_%d" % forma, "trilho_de_energia"
    if nivel:
        els = mover(els, 0, nivel, 0)
        t = dict(t, l="devilsden_ruinas:block/lastro")
        els = [B((0, 0, 0), (16, nivel, 16), "l", lados="nsewu")] + els
        nome = "%s_n%d" % (nome, nivel)
    return nome, t, els, particula


# ================================================================================================= a cabeca do sinal (um desenho so)
def _cabeca(lentes=3, quebrada=-1, x=5.0, y=2.0, z=12.0):
    """A caixa preta com as lentes (de baixo para cima: o verde, o amarelo, o vermelho) e as palas, a frente para o norte (z = z)."""
    alto = 4 + 3.5 * lentes
    els = [B((x, y, z), (x + 6, y + alto, z + 3), "cx")]
    cores = ["lv", "la", "lr"][3 - lentes:]
    for k, cor in enumerate(cores):
        ly = y + 2 + k * 3.5
        els.append(B((x + 1.5, ly, z - 0.3), (x + 4.5, ly + 3, z), "lq" if k == quebrada else cor, "n"))
        els.append(B((x + 1, ly + 3, z - 2), (x + 5, ly + 3.4, z), "cx"))
    return els, alto


def sinal_do_tunel(e):
    forma, tres = e["forma"], e["tres"]
    t = {"cx": "caixa_do_sinal", "lr": "lente_do_sinal_vermelha", "la": "lente_do_sinal_amarela", "lv": "lente_do_sinal_verde",
         "lq": "lente_quebrada", "g": "ferro_escuro", "p": "placa_numero_0"}
    lentes = 3 if tres else 2
    nome = "sinal_do_tunel_%d_%d" % (forma, int(tres))
    if forma == 3:
        # caido no lastro: a caixa deitada de costas, as lentes para o ceu
        cab, alto = _cabeca(lentes, 0, 5, 0, 0)
        els = [B((5, 0, 2), (11, 3, 2 + alto), "cx")] + [B((6.5, 3, 4 + k * 3.5), (9.5, 3.3, 7 + k * 3.5), c, "u")
                                                          for k, c in enumerate(["lv", "la", "lr"][3 - lentes:])]
        return nome, t, els, "caixa_do_sinal"
    cab, alto = _cabeca(lentes, 1 if forma == 1 else -1, 5, 3, 12)
    # o suporte na parede (o sul) e a placa do numero embaixo
    els = cab + [B((7, 3 + alto - 2, 15), (9, 3 + alto, 16), "g"), B((7, 4, 15), (9, 6, 16), "g"), E((5.5, 0.5, 14.6), (10.5, 2.8, 15),
                                                                                                     {"north": F("p"), "south": F("g")})]
    if forma == 2:
        # torto, pendurado: preso so pelo parafuso de cima, a caixa girada 22,5 graus em volta dele
        els = [el for el in els if not (el["from"][1] == 4 and el["to"][1] == 6)]
        rodar(els, "z", 22.5, (8, 3 + alto - 1, 15.5))
    return nome, t, els, "caixa_do_sinal"


def cabeca(e):
    forma = e["forma"]
    t = {"cx": "caixa_do_sinal", "lr": "lente_do_sinal_vermelha", "la": "lente_do_sinal_amarela", "lv": "lente_do_sinal_verde",
         "lq": "lente_quebrada", "m": "mastro_preto", "pa": "pa_do_sinal"}
    if forma in (0, 1, 4):
        # no alto do mastro (o mastro no bloco de baixo, de 4 px, no meio): o encaixe e a caixa com as lentes
        cab, alto = _cabeca(2 if forma == 1 else 3, 0 if forma == 4 else -1, 5, 1, 8.5)
        els = [B((6, 0, 6), (10, 1, 10), "m")] + cab
        if forma == 4:
            els.append(B((5.5, 9, 8), (10.5, 10, 8.5), "lq", "n"))
    elif forma in (2, 3):
        # o semaforo de braco: o pivo no alto do mastro e a pa vermelha de faixa branca (na horizontal ou a 45 graus)
        els = [B((6, 0, 6), (10, 9, 10), "m"), B((6.5, 8, 5), (9.5, 11, 6), "m")]
        pa = [B((-4, 8.5, 4.5), (8, 10.5, 5), "pa")]
        if forma == 3:
            rodar(pa, "z", 45, (8, 9.5, 4.75))
        els += pa
    else:
        # a cabeca partida no chao: a caixa deitada, a pala torta
        els = [B((3, 0, 4), (13, 4, 12), "cx"), B((4, 4, 5), (7, 4.3, 8), "lr", "u"), B((8, 4, 5), (11, 4.3, 8), "lq", "u"),
               B((2, 0, 12), (6, 1, 15), "cx", rot=R("y", 22.5, (4, 0, 13.5)))]
    return "cabeca_do_sinal_%d" % forma, t, els, "caixa_do_sinal"


def mastro(e):
    forma = e["forma"]
    t = {"m": "mastro_preto", "g": "ferro_escuro", "c": "concreto_do_fosso"}
    escada = [B((9.5, 0, 10), (10.3, 16, 10.8), "g"), B((12.5, 0, 10), (13.3, 16, 10.8), "g")] + \
             [B((10.3, y, 10.1), (12.5, y + 0.7, 10.7), "g") for y in (2, 6, 10, 14)] + [B((10, 4, 8.5), (11, 5, 10), "g"), B((10, 12, 8.5), (11, 13, 10), "g")]
    if forma == 0:
        els = [B((6, 0, 6), (10, 16, 10), "m")] + escada
    elif forma == 1:
        # o alto: o mastro, a plataformazinha de grade e o guarda-corpo, a escada chegando
        els = [B((6, 0, 6), (10, 16, 10), "m"), B((3, 12, 5), (14, 13, 14), "g"), B((3, 13, 13), (14, 16, 14), "g"), B((13, 13, 5), (14, 16, 14), "g")] + \
              [el for el in escada if el["to"][1] <= 12.5]
    elif forma == 2:
        # o pe: a sapata de concreto, a chapa e o mastro
        els = [B((4, 0, 4), (12, 3, 12), "c"), B((5, 3, 5), (11, 3.6, 11), "g"), B((6, 3.6, 6), (10, 16, 10), "m")] + \
              [el for el in escada if el["from"][1] >= 2]
    elif forma == 3:
        # torto: o mastro deitado 22,5 graus para o norte, em volta do pe
        els = rodar([B((6, 0, 6), (10, 16, 10), "m")] + escada, "x", -22.5, (8, 0, 8))
    else:
        # caido no lastro: o mastro deitado ao longo de z
        els = [B((6, 0, 0), (10, 4, 16), "m"), B((10, 0, 2), (13, 1, 14), "g")]
    return "mastro_do_sinal_%d" % forma, t, els, "mastro_preto"


def modelos():
    bloco("miudos_do_patio", {"forma": range(6), "espelho": (False, True)}, miudos)
    bloco("terceiro_trilho", {"forma": range(5), "nivel": range(16)}, terceiro)
    bloco("sinal_do_tunel", {"forma": range(4), "tres": (False, True)}, sinal_do_tunel)
    bloco("cabeca_do_sinal", {"forma": range(6)}, cabeca)
    bloco("mastro_do_sinal", {"forma": range(5)}, mastro)
