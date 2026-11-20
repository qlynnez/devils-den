# -*- coding: utf-8 -*-
"""A família VESTÍGIOS (a V2, pacote 2, 20/11/2026): o que sobrou do hospedeiro, engolido pela massa (a Q31: raro, 4% ao todo; preto como
o resto: a pele é a mesma).

O fenótipo dá o tipo (a bota, o capacete, a alça de mochila), o osso, o lugar e o giro; o tamanho é 5 px (a bota e o capacete) ou 6 (a
alça). A peça sai da carne pela normal (PROPOSTA): a BOTA com o cano enterrado e a sola para fora; o CAPACETE com a copa para fora e a aba; a
ALÇA deitada na pele, com a fivela. Duas variantes de cada (a 1: a bota tombada com o bico torto; o capacete amassado de lado; a alça
arrebentada, a ponta solta). O objeto lembra o de verdade; nenhum nome de marca (as regras do dono).
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "vestigios"
VARIANTES = 2


def _bota(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    cano = caixa("cano", (0, 0, 0.6), (2.4, 2.4, 2.4), base=0)
    pe = caixa("pe", (0, 0, -0.2 if k == 0 else -0.5), (2.4, 1.8, 4.6), base=2.2)
    sola = caixa("sola", (0, 0, -0.2 if k == 0 else -0.5), (2.6, 0.7, 5.0), base=4.0)
    bico = caixa("bico", (0.4 * (k * 2 - 1) * j("b", 0.5, 1.0), 0, -2.6), (1.8, 1.4, 1.0), base=2.5)
    return Grupo(nome, cubos=[pe, cano, sola, bico])


def _capacete(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    amassa = 0.0 if k == 0 else 0.7
    return Grupo(nome, cubos=[caixa("copa", (0, 0, 0), (5.0, 1.6, 5.0), base=0),
                              caixa("meio", (amassa * 0.6, 0, 0), (4.2 - amassa, 1.3, 4.2), base=1.5),
                              caixa("topo", (amassa, 0, j("z", -0.3, 0.3)), (2.8 - amassa, 0.8, 2.8), base=2.7),
                              caixa("aba", (0, 0, -2.9), (5.6, 0.4, 1.3), base=0.2)])


def _alca(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    cubos = [caixa("tira_e", (-1.4, 0, 0), (1.5, 0.5, 5.6), base=0),
             caixa("travessa", (0, 0, -2.5), (4.2, 0.6, 0.9), base=0.05)]
    if k == 0:
        cubos.append(caixa("tira_d", (1.4, 0, 0), (1.5, 0.5, 5.6), base=0))
    else:
        cubos.append(caixa("tira_d", (1.6, 0, 1.0 * j("z", 0.8, 1.2)), (1.4, 0.5, 3.4), base=0.4))
    cubos.append(caixa("fivela", (-1.4, 0, 0.6), (1.6, 0.9, 1.2), base=0.2))
    return Grupo(nome, cubos=cubos)


def pecas():
    saida = []
    for base, forma, notas in (("bota", _bota, ("a bota de sola para fora", "a bota tombada, o bico torto")),
                               ("capacete", _capacete, ("o capacete com a aba", "o capacete amassado de lado")),
                               ("alca", _alca, ("a alça com a fivela", "a alça arrebentada"))):
        for k in range(VARIANTES):
            nome = f"{base}_v{k}"
            saida.append(Peca(nome, FAMILIA, forma(nome, k), nota=notas[k]))
    return saida
