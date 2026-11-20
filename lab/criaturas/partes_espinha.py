# -*- coding: utf-8 -*-
"""A família ESPINHA (a V2, pacote 2, 20/11/2026): as vértebras saltadas pelas costas, os espinhos em cima delas e as costelas para fora.

O fenótipo dá as vértebras (0 a 10, desalinhadas pelas costas dos dois troncos, 1,5 a 2,5 px), os espinhos (1 a ~5 px) e as 3 costelas de
cada lado (3 a 5 px). Cada peça tem 3 variantes (PROPOSTA):
- `vertebra_v<k>` (1 cubo): o calombo, o alongado e o achatado;
- `espinho_v<k>` (2 cubos): o reto que afina, o torto e o de ponta em gancho;
- `costela_v<k>`: a que curva para a frente, a que curva para trás e a quebrada (a ponta solta). A curva é um subgrupo girado (a parte
  `<nome>_ponta`): o cubo do formato 1 não gira, o grupo gira.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "espinha"
VARIANTES = 3


def _vertebra(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    medidas = ((2.4, 1.6 * j("h", 0.9, 1.2), 2.0), (1.5, 2.4, 2.2), (2.5, 1.0, 1.4))[k]
    return Grupo(nome, cubos=[caixa("vertebra", (0, 0, 0), medidas, base=0)])


def _espinho(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    base = caixa("base", (0, 0, 0), (1.4, 2.4, 1.4), base=0)
    if k == 2:                                       # o farpado: a ponta em gancho, um subgrupo girado
        return Grupo(nome, cubos=[base], filhos=[Grupo("gancho", origem=(0, 2.3, 0), rotacao=(0, 0, 38.0 * j("g", 0.8, 1.2)),
                                                        cubos=[caixa("ponta", (0, 0, 0), (0.7, 2.4, 0.7), base=2.3)])])
    torto = 0.55 if k == 1 else j("t", -0.1, 0.1)
    return Grupo(nome, cubos=[base, caixa("ponta", (torto, 0, 0), (0.7, 2.3, 0.7), base=2.3)])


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
    for base, forma, notas in (("vertebra", _vertebra, ("o calombo", "o alongado", "o achatado")),
                               ("espinho", _espinho, ("o reto", "o torto", "o de ponta em gancho")),
                               ("costela", _costela, ("a curva para a frente", "a curva para trás", "a quebrada"))):
        for k in range(VARIANTES):
            nome = f"{base}_v{k}"
            saida.append(Peca(nome, FAMILIA, forma(nome, k), nota=notas[k]))
    return saida
