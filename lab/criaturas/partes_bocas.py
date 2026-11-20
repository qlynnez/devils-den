# -*- coding: utf-8 -*-
"""A família BOCAS (a V2, pacote 2, 20/11/2026): a mandíbula PARTIDA em duas metades (no lugar da mandíbula do trailer) e a boca VERTICAL no
peito (a da criatura sem cabeça, ou a do gene).

- `mandibula_partida_e_v<k>` e `mandibula_partida_d_v<k>` (3,5 px): a metade da mandíbula, uma barra que sai da cabeça com 3 dentes do lado de
  dentro (FINO); a variante 1 tem o gancho na ponta (um subgrupo girado). A direita é o espelho da esquerda.
- `boca_vertical_v<k>` (4 a 6 px): a fenda em pé no peito, os dois lábios (ao longo do Z do Blockbench, que a normal da frente põe em pé no
  corpo) e os dentes entre eles (FINO); a 0 fechada, a 1 escancarada, a 2 torta, com a pele do lábio caída.
Tudo PROPOSTA.
"""
from criaturas.partes_base import Grupo, Peca, caixa, jitter

FAMILIA = "bocas"


def _metade(nome, lado, k):
    """lado = 1 a esquerda (os dentes para o +X, o centro), -1 a direita (o espelho)."""
    j = lambda c, a, b: jitter(nome.replace("_d_", "_e_") + c, a, b)   # noqa: E731  o espelho tem os mesmos números
    barra = caixa("barra", (0, 0, 0), (1.2, 3.5, 1.0), base=0)
    dentes = [caixa(f"fino_dente_{i}", (lado * 0.75, 0, 0), (0.4, 0.5 * j(f"d{i}", 0.8, 1.3), 0.5), base=0.8 + 0.9 * i) for i in range(3)]
    filhos = []
    if k == 1:
        filhos.append(Grupo("gancho", origem=(0, 3.4, 0), rotacao=(0, 0, -lado * 40.0),
                            cubos=[caixa("gancho", (0, 0, 0), (0.8, 1.4, 0.8), base=3.4)]))
    return Grupo(nome, cubos=[barra] + dentes, filhos=filhos)


def _vertical(nome, k):
    j = lambda c, a, b: jitter(nome + c, a, b)   # noqa: E731
    abre = (0.8, 1.4, 1.0)[k]
    cubos = [caixa("labio_e", (-abre, 0, 0), (0.9, 1.2, 5.6), base=0),
             caixa("labio_d", (abre, 0, j("z", -0.4, 0.4) if k == 2 else 0), (0.9, 1.2 * (1.3 if k == 2 else 1.0), 5.0 if k == 2 else 5.6), base=0)]
    for i in range(4 if k == 1 else 3):
        z = -2.0 + 1.35 * i
        cubos.append(caixa(f"fino_dente_{i}", (-abre + 0.6, 0, z), (0.4, 0.8, 0.4), base=0.2))
        if k == 1:
            cubos.append(caixa(f"fino_dente_d_{i}", (abre - 0.6, 0, z + 0.6), (0.4, 0.8, 0.4), base=0.2))
    if k == 2:
        cubos.append(caixa("pele_caida", (abre + 0.9, 0, 1.6), (1.4, 0.5, 2.2), base=0.1))
    return Grupo(nome, cubos=cubos)


def pecas():
    saida = []
    for k in range(2):
        for lado, letra in ((1, "e"), (-1, "d")):
            nome = f"mandibula_partida_{letra}_v{k}"
            saida.append(Peca(nome, FAMILIA, _metade(nome, lado, k), nota="a metade " + ("com o gancho" if k else "reta")))
    notas = ("a fenda fechada", "a escancarada", "a torta, com a pele do lábio caída")
    for k in range(3):
        nome = f"boca_vertical_v{k}"
        saida.append(Peca(nome, FAMILIA, _vertical(nome, k), nota=notas[k]))
    return saida
