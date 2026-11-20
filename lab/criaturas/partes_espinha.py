# -*- coding: utf-8 -*-
"""A família ESPINHA (a V2, pacote 2, 20/11/2026): as vértebras saltadas pelas costas, os espinhos em cima delas e as costelas para fora.

O fenótipo dá as vértebras (0 a 10, desalinhadas pelas costas dos dois troncos, 1,5 a 2,5 px), os espinhos (1 a ~5 px) e as 3 costelas de
cada lado (3 a 5 px). Cada peça tem 3 variantes (PROPOSTA):
- `vertebra_v<k>`: o calombo, o alongado e o partido em dois;
- `espinho_v<k>`: o reto que afina, o torto e o farpado (a farpa é FINO: some de meia distância);
- `costela_v<k>`: a que curva para a frente, a que curva para trás e a quebrada (a ponta solta). A curva é um subgrupo girado (a parte
  `<nome>_ponta`): o cubo do formato 1 não gira, o grupo gira.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "espinha"
VARIANTES = 3


def _vertebra(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    if k == 0:
        return Grupo(nome, cubos=[caixa("calombo", (0, 0, 0), (2.4, 1.6 * j("h", 0.9, 1.2), 2.0), base=0),
                                  caixa("tampa", (j("x", -0.3, 0.3), 0, 0), (1.4, 0.8, 1.4), base=1.5)])
    if k == 1:
        return Grupo(nome, cubos=[caixa("alongado", (0, 0, 0), (1.6, 2.2, 2.5), base=0),
                                  caixa("nodulo", (0.9, 0, j("z", -0.6, 0.6)), (0.9, 1.0, 0.9), base=0.6)])
    return Grupo(nome, cubos=[caixa("ponte", (0, 0, 0), (2.5, 0.8, 1.6), base=0),
                              caixa("nodulo_e", (-0.7, 0, 0), (1.1, 1.8 * j("he", 0.9, 1.2), 1.3), base=0.4),
                              caixa("nodulo_d", (0.7, 0, 0.2), (1.0, 1.5 * j("hd", 0.9, 1.2), 1.2), base=0.4)])


def _espinho(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    torto = (0.35, 0.8) if k == 1 else (j("t1", -0.15, 0.15), j("t2", -0.2, 0.2))
    cubos = [caixa("base", (0, 0, 0), (1.4, 1.8, 1.4), base=0),
             caixa("meio", (torto[0], 0, 0), (1.0, 1.6, 1.0), base=1.7),
             caixa("ponta", (torto[1], 0, 0.1), (0.6, 1.5, 0.6), base=3.2)]
    if k == 2:
        cubos.append(caixa("fino_farpa", (0.75, 0, 0), (0.5, 1.0, 0.5), base=2.2))
    return Grupo(nome, cubos=cubos)


def _costela(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    h1 = 2.6 * j("h1", 0.9, 1.1)
    base = caixa("arco", (0, 0, 0), (1.2, h1, 1.2), base=0)
    if k == 2:                                       # a quebrada: a ponta solta, desalinhada, sem curva
        solta = caixa("lasca", (0.5, 0, -0.4), (0.8, 1.6, 0.8), base=h1 + 0.5)
        return Grupo(nome, cubos=[base, solta])
    ang = 38.0 if k == 0 else -34.0                  # para a frente (o −Z do Blockbench) ou para trás
    ponta = Grupo("ponta", origem=(0, h1, 0), rotacao=(ang * j("a", 0.8, 1.2), 0, 0),
                  cubos=[caixa("ponta", (0, 0, 0), (1.0, 2.4, 1.0), base=h1)])
    return Grupo(nome, cubos=[base], filhos=[ponta])


def pecas():
    saida = []
    for base, forma, notas in (("vertebra", _vertebra, ("o calombo", "o alongado", "a partida em dois")),
                               ("espinho", _espinho, ("o reto", "o torto", "o farpado")),
                               ("costela", _costela, ("a curva para a frente", "a curva para trás", "a quebrada"))):
        for k in range(VARIANTES):
            nome = f"{base}_v{k}"
            saida.append(Peca(nome, FAMILIA, forma(nome, k), nota=notas[k]))
    return saida
