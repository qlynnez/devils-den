# -*- coding: utf-8 -*-
"""O DESENHO DA MOCHILA (a decoracao parte 3, a lista secao 4: "a mochila", o primeiro e' a de campanha do equipamento_de_soldado; a
frente 2B, 30/10/2026; proposta do agente). Depois usa: a mochila (a escolar e a cargueira, 4A), com a cor e o isolante de cada uma. Os
elementos do modelo (o JSON do Minecraft) e a textura da lona da mochila (16 x 16, por codigo). Sem emblema, sem letra.

    import mochila
    mochila.texturas(salvar, rng, "mochila_oliva", (88, 92, 60))   # a lona com os bolsos e as costuras
    els = mochila.de_pe(x, z) ou mochila.de_brucos(x, z)
"""
import numpy as np


def texturas(salvar, rng, nome, base):
    """A lona grossa desbotada com a costura dos bolsos, o furo de 2 px e o desbote no alto (o sol)."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array(base, float) * (1.06 - 0.01 * y) + (r.random() - 0.5) * 12
            if (x + y) % 2 == 0:
                v = v * 0.95
            t[y, x, :3] = v
            t[y, x, 3] = 255
    for x in range(2, 14):
        t[6, x, :3] = t[6, x, :3] * 0.72
    for y in range(6, 15):
        t[y, 2, :3] = t[y, 2, :3] * 0.75
        t[y, 13, :3] = t[y, 13, :3] * 0.75
    # o furo de 2 px (o escuro de dentro)
    t[10:12, 9:11, :3] = (34, 32, 28)
    salvar(t, nome)
    r2 = rng(nome + "_isolante")
    s = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((112, 114, 108), float) + (r2.random() - 0.5) * 10
            if y % 4 == 0:
                v = v * 0.8
            s[y, x, :3] = v
            s[y, x, 3] = 255
    salvar(s, "isolante")


def _el(de, ate, tex, faces="nsewud", rot=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    e = {"from": list(de), "to": list(ate), "faces": {nomes[f]: {"texture": "#" + tex} for f in faces}}
    if rot:
        e["rotation"] = rot
    return e


def de_pe(x=4, z=5):
    """A mochila de campanha de pe' (8 x 5 px, 11 de alto): o corpo, os bolsos dos lados, o isolante enrolado em cima, as alcas atras."""
    return [_el((x, 0, z), (x + 8, 9, z + 5), "mochila"),
            _el((x - 1, 1, z + 1), (x, 6, z + 4), "mochila"), _el((x + 8, 1, z + 1), (x + 9, 6, z + 4), "mochila"),
            _el((x, 9, z + 1), (x + 8, 11, z + 4), "isolante"),
            _el((x + 1, 2, z + 5), (x + 2, 9, z + 5.6), "mochila"), _el((x + 6, 2, z + 5), (x + 7, 9, z + 5.6), "mochila")]


def de_brucos(x=3, z=4):
    """A mochila tombada de brucos (deitada, as alcas para cima)."""
    return [_el((x, 0, z), (x + 10, 5, z + 8), "mochila"),
            _el((x + 2, 5, z + 1), (x + 3, 5.6, z + 7), "mochila"), _el((x + 7, 5, z + 1), (x + 8, 5.6, z + 7), "mochila"),
            _el((x + 10, 0, z + 2), (x + 12, 3, z + 6), "isolante")]
