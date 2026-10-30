# -*- coding: utf-8 -*-
"""O MODULO DO CALCADO (a decoracao parte 3, a lista secao 4: "o calcado, um modulo do lab, cada calcado no seu desenho"; a frente 2B,
30/10/2026; proposta do agente). Quem desenha primeiro e' o dono da arte: os COTURNOS (2B). Depois usam: as botas do epi_de_prontidao (2A),
as botinas dos epis_largados e os objetos_perdidos (3I), o tenis do preso_no_fio (4R). Cada calcado e' uma funcao que devolve os elementos
do modelo (o JSON do Minecraft: from, to, faces) e uma que pinta as texturas 16 x 16 (por codigo, nenhuma copiada). Sem marca, sem letra.

    import calcado
    calcado.texturas_do_coturno(salvar, rng)          # couro_preto, couro_areia, sola_de_borracha
    els = calcado.coturno(x, z, de_pe=True, cano_dobrado=False)   # um pe' (4 x 7 px de base, 7 de alto), virado para o norte
"""
import numpy as np


def _couro(salvar, rng, nome, base):
    """O couro fosco rachado e cinza de po: o grao, as rachaduras de 1 px mais claras, o po na metade de baixo, a costura."""
    r = rng(nome)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array(base, float) + (r.random() - 0.5) * 10
            if r.random() < 0.07:
                v = v * 1.35 + 18
            if y > 9:
                v = v * 0.85 + np.array((120, 112, 98)) * 0.15
            t[y, x, :3] = v
            t[y, x, 3] = 255
    for x in range(0, 16, 2):
        t[4, x, :3] = t[4, x, :3] * 0.7
    salvar(t, nome)


def texturas_do_coturno(salvar, rng):
    _couro(salvar, rng, "couro_preto", (34, 33, 32))
    _couro(salvar, rng, "couro_areia", (132, 108, 76))
    r = rng("sola_de_borracha")
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            v = np.array((40, 38, 36), float) + (r.random() - 0.5) * 8
            # os cravos da sola (o quadriculado)
            if x % 3 == 0 or y % 3 == 0:
                v = v * 0.7
            t[y, x, :3] = v
            t[y, x, 3] = 255
    salvar(t, "sola_de_borracha")


def _el(de, ate, tex, faces="nsewud", rot=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    e = {"from": list(de), "to": list(ate), "faces": {nomes[f]: {"texture": "#" + tex} for f in faces}}
    if rot:
        e["rotation"] = rot
    return e


def coturno(x, z, de_pe=True, cano_dobrado=False, giro=0.0):
    """Um pe' do coturno com o bico para o norte, o canto em (x, z): a sola de 1 px com os cravos, o pe', o cano de 4 px (dobrado: a aba
    caida de 2 px) e o cadarco solto (as duas pontas no chao). Deitado: o pe' de lado (a sola para o leste), o cano para o sul. 'giro' gira
    tudo em volta do meio do pe' (graus, 22.5 ou 45)."""
    els = []
    rot = {"origin": [x + 2, 0, z + 3.5], "axis": "y", "angle": giro} if giro else None
    if de_pe:
        els.append(_el((x, 0, z), (x + 4, 1, z + 7), "sola", rot=rot))
        els.append(_el((x, 1, z), (x + 4, 3, z + 7), "couro", rot=rot))
        alto = 5 if cano_dobrado else 7
        els.append(_el((x + 0.25, 3, z + 3), (x + 3.75, alto, z + 7), "couro", rot=rot))
        if cano_dobrado:
            els.append(_el((x + 0.25, 4, z + 6.9), (x + 3.75, 5, z + 8.4), "couro", rot=rot))
        # o cadarco: as duas pontas no chao, na frente do pe'
        els.append(_el((x + 1, 0, z - 1), (x + 1.5, 0.3, z + 1), "sola", "u", rot=rot))
        els.append(_el((x + 2.5, 0, z - 1.5), (x + 3, 0.3, z + 1), "sola", "u", rot=rot))
    else:
        els.append(_el((x + 3, 0, z), (x + 4, 4, z + 7), "sola", rot=rot))
        els.append(_el((x, 0, z), (x + 3, 4, z + 4), "couro", rot=rot))
        els.append(_el((x, 0.25, z + 4), (x + 3, 3.75, z + 9), "couro", rot=rot))
    return els
