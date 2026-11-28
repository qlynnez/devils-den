# -*- coding: utf-8 -*-
"""O MODULO DO CALCADO (a decoracao parte 3, a lista secao 4: "o calcado, um modulo do lab, cada calcado no seu desenho"; a frente 2B,
30/10/2026; proposta do agente). Quem desenha primeiro e' o dono da arte: os COTURNOS (2B). Depois usam: as botas do epi_de_prontidao (2A),
as botinas dos epis_largados e os objetos_perdidos (3I); o tenis pendurado no poste da rua da vila (a 4R, refeito na F1 da rota nova:
o tenis_pendurado). Cada calcado e' uma funcao que devolve os elementos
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


def bota_de_bombeiro(x, z, de_pe=True, giro=0.0):
    """A BOTA DE BORRACHA do bombeiro (a frente 2A, 31/10/2026: as botas do epi_de_prontidao, o kit de saida rapida; proposta do agente): um
    pe' com o bico para o norte, o canto em (x, z): a sola de 1 px, o pe' de 4 x 8 px, o cano alto de borracha ate' 11 px com a faixa
    refletiva de 1 px perto da boca ("faixa") e a alca de puxar atras. Deitada: o pe' de lado (a sola para o leste), o cano para o sul. As
    texturas sao as de quem chama ("sola", "couro" = a borracha do cano, "faixa")."""
    els = []
    rot = {"origin": [x + 2, 0, z + 4], "axis": "y", "angle": giro} if giro else None
    if de_pe:
        els.append(_el((x, 0, z), (x + 4, 1, z + 8), "sola", rot=rot))
        els.append(_el((x + 0.2, 1, z), (x + 3.8, 3, z + 8), "couro", rot=rot))
        els.append(_el((x + 0.3, 3, z + 3.5), (x + 3.7, 11, z + 8), "couro", rot=rot))
        els.append(_el((x + 0.25, 9, z + 3.45), (x + 3.75, 10, z + 8.05), "faixa", rot=rot))
        els.append(_el((x + 1.6, 9.5, z + 8), (x + 2.4, 11.5, z + 8.6), "sola", "nsewu", rot=rot))
    else:
        els.append(_el((x + 3, 0, z), (x + 4, 4, z + 8), "sola", rot=rot))
        els.append(_el((x, 0, z), (x + 3, 3.6, z + 4), "couro", rot=rot))
        els.append(_el((x, 0.2, z + 4), (x + 3.4, 3.8, z + 12), "couro", rot=rot))
        els.append(_el((x, 0.15, z + 10), (x + 3.45, 3.85, z + 11), "faixa", rot=rot))
    return els


def botina(x, z, de_pe=True, rachada=False, giro=0.0):
    """A BOTINA DE SEGURANCA (a frente 3I, 05/11/2026: os epis_largados; proposta do agente): um pe' com o bico para o norte, o canto em
    (x, z): a sola de borracha de 1 px, o BICO DE ACO aparecendo na frente do couro gasto ("bico"), o pe' e o cano curto com a boca aberta
    (o lado de dentro escuro, "dentro"); a rachada com o cano mais baixo. Deitada: o pe' de lado (a sola para o leste), o cano para o sul."""
    els = []
    rot = {"origin": [x + 2, 0, z + 3.5], "axis": "y", "angle": giro} if giro else None
    if de_pe:
        alto = 4.6 if rachada else 5.6
        els.append(_el((x, 0, z), (x + 4, 1, z + 6.5), "sola", rot=rot))
        els.append(_el((x + 0.1, 1, z - 0.1), (x + 3.9, 2.8, z + 2), "bico", rot=rot))
        els.append(_el((x + 0.2, 1, z + 2), (x + 3.8, 3, z + 6.5), "couro", rot=rot))
        els.append(_el((x + 0.3, 3, z + 3), (x + 3.7, alto, z + 6.5), "couro", "nsewd", rot=rot))
        els.append(_el((x + 0.8, alto - 0.6, z + 3.5), (x + 3.2, alto - 0.5, z + 6), "dentro", "u", rot=rot))
    else:
        els.append(_el((x + 3, 0, z), (x + 4, 4, z + 6.5), "sola", rot=rot))
        els.append(_el((x - 0.1, 0, z - 0.1), (x + 3, 3.4, z + 2), "bico", rot=rot))
        els.append(_el((x, 0, z + 2), (x + 3, 3.6, z + 6.5), "couro", rot=rot))
        els.append(_el((x, 0.2, z + 6.5), (x + 3, 3.4, z + 9), "couro", "newud", rot=rot))
        els.append(_el((x + 0.5, 0.7, z + 8.9), (x + 2.5, 2.9, z + 9), "dentro", "s", rot=rot))
    return els


def tenis(x, z, de_lado=False, sola_para_cima=False, giro=0.0):
    """O TENIS perdido (a frente 3I: os objetos_perdidos; o do poste da 4R, desde a F1 da rota nova, e' o tenis_pendurado): a sola branca, o cabedal na
    cor ("couro"), a faixa do lado ("detalhe") e a boca com o lado de dentro escuro ("dentro"); de lado (a sola para o leste) ou de sola
    para cima. O bico para o norte, o canto em (x, z)."""
    els = []
    rot = {"origin": [x + 1.75, 0, z + 3.5], "axis": "y", "angle": giro} if giro else None
    if de_lado:
        els.append(_el((x + 2.5, 0, z), (x + 3.5, 3.5, z + 7), "sola", rot=rot))
        els.append(_el((x, 0, z + 0.5), (x + 2.5, 3.1, z + 7), "couro", "nseud", rot=rot))
        els.append(_el((x + 0.5, 3.1, z + 2), (x + 2.2, 3.3, z + 5), "detalhe", rot=rot))
        els.append(_el((x - 0.1, 0.6, z + 4.2), (x, 2.6, z + 6.4), "dentro", "w", rot=rot))
    elif sola_para_cima:
        els.append(_el((x + 0.2, 0, z + 0.5), (x + 3.3, 2, z + 7), "couro", rot=rot))
        els.append(_el((x, 2, z), (x + 3.5, 3, z + 7), "sola", rot=rot))
    else:
        els.append(_el((x, 0, z), (x + 3.5, 1, z + 7), "sola", rot=rot))
        els.append(_el((x + 0.2, 1, z + 0.5), (x + 3.3, 3, z + 7), "couro", rot=rot))
        els.append(_el((x + 0.15, 1.5, z + 2), (x + 3.35, 2.2, z + 5), "detalhe", rot=rot))
        els.append(_el((x + 0.6, 3, z + 4.2), (x + 2.9, 3.1, z + 6.4), "dentro", "u", rot=rot))
    return els


def tenis_pendurado(x, y, z, sola_ao_norte=True):
    """O TENIS PENDURADO pelo cadarco (a frente F1 da rota nova, 27/11/2026: o do poste da rua da vila; o dono, 14/11/2026, "refazer para parecer
    um tenis de verdade" e "reduzir para uma escala coerente"): um pe' de BICO PARA BAIXO, na medida de um tenis (~28 cm: 4,5 px de comprido,
    2 de largo, 2 de alto no calcanhar, afinando para o bico), o calcanhar e a boca em cima. O canto de baixo do pe' em (x, y, z): a largura em
    x (de x a x + 2), o comprido em y (o bico em y, a boca em y + 4,5) e a altura em z (a sola de 0,75 px do lado de fora, o peito do pe' e a
    lingua do lado de dentro, por onde sai o cadarco). As texturas: "sola" (a borracha clara), "couro" (o cabedal na cor), "detalhe" (a
    biqueira e a lingua, claras) e "dentro" (a boca escura). O calcado.tenis da 3I (o tenis perdido no chao) nao muda."""
    s = 1 if sola_ao_norte else -1

    def zz(a, b):
        # a altura do pe' (de 0, a sola de fora, a 2, o peito de dentro) no z do mundo
        return (z + a, z + b) if s == 1 else (z + 2 - b, z + 2 - a)

    els = []
    a, b = zz(0, 0.75)
    els.append(_el((x, y, a), (x + 2, y + 4.5, b), "sola"))
    # o cabedal: alto no calcanhar (de cima), baixo no bico (de baixo)
    a, b = zz(0.75, 2)
    els.append(_el((x + 0.1, y + 2.2, a), (x + 1.9, y + 4.3, b), "couro", "nsewd"))
    a, b = zz(0.75, 1.55)
    els.append(_el((x + 0.1, y + 0.5, a), (x + 1.9, y + 2.2, b), "couro", "nsewd"))
    # a biqueira clara no bico
    a, b = zz(0.75, 1.45)
    els.append(_el((x + 0.15, y, a), (x + 1.85, y + 0.5, b), "detalhe", "nsewd"))
    # a lingua clara no peito do pe' (do lado de dentro, por onde o cadarco sai), perto da boca
    a, b = zz(2, 2.25)
    els.append(_el((x + 0.55, y + 2.6, a), (x + 1.45, y + 4.2, b), "detalhe"))
    # o colarinho do calcanhar: em cima, a boca escura (a face de cima com o "dentro": nenhuma face por cima de outra)
    a, b = zz(0.75, 2)
    gola = _el((x + 0.1, y + 4.3, a), (x + 1.9, y + 4.5, b), "couro", "nsewud")
    gola["faces"]["up"] = {"texture": "#dentro"}
    els.append(gola)
    return els


def sapato(x, z, giro=0.0):
    """O SAPATO SOCIAL preto perdido (a frente 3I): a sola fina, o cabedal baixo e a boca com o lado de dentro escuro."""
    rot = {"origin": [x + 1.75, 0, z + 3.5], "axis": "y", "angle": giro} if giro else None
    return [_el((x, 0, z), (x + 3.5, 0.8, z + 7), "sola", rot=rot), _el((x + 0.2, 0.8, z + 0.5), (x + 3.3, 2.5, z + 7), "couro", rot=rot),
            _el((x + 0.6, 2.5, z + 4), (x + 2.9, 2.6, z + 6.5), "dentro", "u", rot=rot)]
