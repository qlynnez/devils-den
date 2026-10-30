# -*- coding: utf-8 -*-
"""OS BLOCOS DA FRENTE 2B DA DECORACAO PARTE 3 (as bases por fora, 30/10/2026; a lista em docs/design/estudos/decoracao3/lista.md, 3.3;
proposta do agente), chamados pelo lab/gera_militar.py (gerar(g), com g o proprio gera_militar): as texturas 16 x 16 por codigo, os
modelos, os blockstates com a FORMA (a PecaComForma: facing x forma 0 a 7; a forma 0 e' a de antes nos blocos que ja existiam), os
modelos de item, o loot, os nomes e as tags de:
- as FORMAS NOVAS: a caixa militar (aberta, a tampa no chao, arrombada, desmanchada), os sacos de areia (a baixa, a rasgada com a areia
  escorrida, o saco solto, a murcha), o catre (dobrado, sem a lona), a mesa dobravel (fechada, tombada) e a lona (a cruz vermelha da
  barraca hospital, a dobrada, a arriada no chao e a arriada sobre o catre);
- os BLOCOS NOVOS: o ourico e o dente de concreto, a rede de camuflagem (verde e areia), o mapa de operacoes (sem letra nem numero), o
  gerador de campanha (oliva e amarelo), os coturnos (o modulo lab/calcado.py), o equipamento do soldado (o lab/mochila.py), o radio e o
  telefone de campanha, os cunhetes vazios, a concertina cortada, a barreira tombada, o mastro de trelica, a ancora do estai e o no dos
  fios (o bloco invisivel da base 7).
Sem palavra, sem marca, sem estencil, sem insignia; nada aceso.
"""
import json
import os

import numpy as np

import calcado
import mochila

G = None


def T(nome):
    return G.NS + "block/" + nome


def el(de, ate, tex, faces="nsewud", rot=None, uvs=None):
    nomes = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}
    e = {"from": list(de), "to": list(ate), "faces": {}}
    for f in faces:
        face = {"texture": "#" + tex}
        if uvs and f in uvs:
            face["uv"] = uvs[f]
        e["faces"][nomes[f]] = face
    if rot:
        e["rotation"] = rot
    return e


def rot(eixo, angulo, origem, escala=False):
    r = {"origin": list(origem), "axis": eixo, "angle": angulo}
    if escala:
        r["rescale"] = True
    return r


def modelo(nome, texturas, elementos):
    t = dict(texturas)
    t.setdefault("particle", list(texturas.values())[0])
    G.escrever(os.path.join(G.ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": t, "elements": elementos})


def estados_com_forma(bloco, modelos):
    """O blockstate da PecaComForma: as 4 facings x as 8 formas (a forma acima das que o bloco tem usa a ultima)."""
    variantes = {}
    for forma in range(8):
        m = modelos[min(forma, len(modelos) - 1)]
        for f, y in G.FACINGS.items():
            v = {"model": G.NS + "block/" + m}
            if y:
                v["y"] = y
            variantes[f"facing={f},forma={forma}"] = v
    G.escrever(os.path.join(G.ASSETS, "blockstates"), bloco, {"variants": variantes})


def item_e_loot(nome, modelo_do_item):
    G.item_e_loot(nome, modelo_do_item)


def textura(nome, base, ruido=10, f=None):
    """Uma textura de base com ruido; f(t, r) acrescenta o desenho."""
    r = G.rng(nome)
    t = np.zeros((16, 16, 4), float)
    for y in range(16):
        for x in range(16):
            t[y, x, :3] = np.array(base, float) + (r.random() - 0.5) * ruido
            t[y, x, 3] = 255
    if f:
        f(t, r)
    G.salvar(t, nome)
    return t


# =========================================================================================================== as texturas
def texturas():
    # a palha de embalagem (as fibras cor de palha) e o escuro de dentro da caixa
    def palha(t, r):
        for k in range(70):
            x, y = r.integers(0, 16), r.integers(0, 16)
            comp = r.integers(2, 5)
            for i in range(comp):
                xx = (x + i) % 16
                yy = (y + (i if r.random() < 0.5 else 0)) % 16
                t[yy, xx, :3] = np.array((196, 168, 104)) + (r.random() - 0.5) * 30
    textura("palha", (150, 124, 74), 20, palha)
    textura("caixa_dentro", (46, 42, 34), 8)
    # a areia escorrida (a da cor do saco cheio, mais clara) e o saco rasgado (a juta aberta em boca)
    textura("areia_escorrida", (176, 158, 116), 22)

    def rasgo(t, r):
        for y in range(5, 12):
            for x in range(3, 13):
                if abs(x - 8) + abs(y - 8) * 1.4 < 5:
                    t[y, x, :3] = (172, 154, 112)
        for x in range(16):
            if x % 2 == 0:
                t[4, x, :3] = t[4, x, :3] * 0.6
    textura("saco_rasgado", (140, 124, 90), 16, rasgo)
    # o aco enferrujado do ourico (o laranja pesado nas pontas), o concreto do dente e o vergalhao

    def ferrugem(t, r):
        for y in range(16):
            for x in range(16):
                if r.random() < 0.35:
                    t[y, x, :3] = np.array((132, 68, 30)) + (r.random() - 0.5) * 30
    textura("aco_do_ourico", (92, 72, 58), 14, ferrugem)

    def rachas(t, r):
        for k in range(3):
            x, y = r.integers(2, 14), 0
            while y < 16:
                t[y, x % 16, :3] = t[y, x % 16, :3] * 0.6
                y += 1
                x += r.integers(-1, 2)
    textura("concreto_do_dente", (146, 142, 134), 16, rachas)
    textura("vergalhao_2b", (110, 62, 34), 18)
    # a rede de camuflagem (a malha em losango e os retalhos; os buracos transparentes) verde e areia, e a rasgada
    for cor, tons in (("verde", [(70, 80, 46), (96, 86, 56), (58, 62, 40)]), ("areia", [(170, 150, 108), (140, 118, 82), (186, 170, 130)])):
        for rasgada in (False, True):
            nome = "rede_" + cor + ("_rasgada" if rasgada else "")
            r = G.rng(nome)
            t = np.zeros((16, 16, 4), float)
            for y in range(16):
                for x in range(16):
                    malha = (x + y) % 4 == 0 or (x - y) % 4 == 0
                    retalho = r.random() < 0.55
                    if malha:
                        t[y, x, :3] = np.array((54, 52, 40)) + (r.random() - 0.5) * 8
                        t[y, x, 3] = 255
                    elif retalho:
                        c = tons[(x // 4 + y // 3 + int(r.random() * 2)) % 3]
                        t[y, x, :3] = np.array(c, float) + (r.random() - 0.5) * 14
                        t[y, x, 3] = 255
            if rasgada:
                for y in range(16):
                    for x in range(16):
                        if ((x - 9) ** 2 + ((y - 7) * 0.8) ** 2) ** 0.5 < 4.2:
                            t[y, x, 3] = 0
            G.salvar(t, nome)
    # o mapa de operacoes: o fundo creme, as curvas de nivel, a quadricula, as estradas vermelhas, as manchas verdes, as setas e os alfinetes

    def mapa(t, r, cava=False):
        for y in range(16):
            for x in range(16):
                t[y, x, :3] = np.array((214, 202, 160)) + (r.random() - 0.5) * 10
        if cava:
            # a planta da cava: os aneis das bancadas e a foto aerea (os cinzas)
            for y in range(16):
                for x in range(16):
                    d = ((x - 8) ** 2 + (y - 8) ** 2) ** 0.5
                    if int(d) % 2 == 0 and d < 7:
                        t[y, x, :3] = (150, 140, 128)
                    if d < 1.6:
                        t[y, x, :3] = (96, 92, 86)
        else:
            for y in range(16):
                for x in range(16):
                    d = ((x - 5) ** 2 + (y - 9) ** 2) ** 0.5
                    if abs(d - 3) < 0.45 or abs(d - 5.5) < 0.45:
                        t[y, x, :3] = (168, 134, 92)
                    if x % 4 == 0 or y % 4 == 0:
                        t[y, x, :3] = t[y, x, :3] * 0.9
            for x in range(16):
                t[(x // 2 + 3) % 16, x, :3] = (176, 52, 40)
            for (x, y) in ((11, 3), (12, 4), (10, 4), (12, 3)):
                t[y, x, :3] = (88, 132, 70)
            # a seta a pincel (azul) e o circulo (vermelho), so formas
            for i in range(5):
                t[11 - i // 2, 9 + i, :3] = (52, 74, 150)
            for (x, y) in ((13, 9), (14, 10), (12, 10), (13, 11)):
                t[y, x, :3] = (52, 74, 150)
        for (x, y, c) in ((3, 3, (200, 40, 40)), (13, 12, (40, 60, 180)), (7, 13, (220, 190, 40)), (12, 6, (200, 40, 40))):
            t[y, x, :3] = c
        for i in range(16):
            t[0, i, :3] = t[0, i, :3] * 0.8
            t[15, i, :3] = t[15, i, :3] * 0.8
            t[i, 0, :3] = t[i, 0, :3] * 0.8
            t[i, 15, :3] = t[i, 15, :3] * 0.8
    textura("mapa_de_operacoes", (214, 202, 160), 0, lambda t, r: mapa(t, r))
    textura("mapa_da_cava", (214, 202, 160), 0, lambda t, r: mapa(t, r, True))
    # as pontas da carta emendada (30/10/2026, a foto da vitrine: as duas pontas eram o mesmo desenho, lado a lado): UM desenho só, de 32 x 16,
    # cortado no meio; a esquerda leva a borda de fora à esquerda e a direita à direita (nenhuma borda na emenda). Os dois morros, a estrada e
    # o mato passam a emenda; os alfinetes e a seta, um em cada ponta.
    carta = {}

    def desenho_da_carta(r):
        c = np.zeros((16, 32, 3), float)
        for y in range(16):
            for x in range(32):
                c[y, x] = np.array((214, 202, 160)) + (r.random() - 0.5) * 10
        for (cx, cy, raios) in ((8, 9, (3, 5.5)), (19, 5, (2.5, 4.5, 6.5))):
            for y in range(16):
                for x in range(32):
                    d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
                    if any(abs(d - rr) < 0.45 for rr in raios):
                        c[y, x] = (168, 134, 92)
        for y in range(16):
            for x in range(32):
                if x % 4 == 0 or y % 4 == 0:
                    c[y, x] = c[y, x] * 0.9
        for x in range(32):
            c[min(14, 2 + (x * 3) // 8), x] = (176, 52, 40)
        for (x, y) in ((14, 12), (15, 13), (16, 12), (17, 13), (16, 14)):
            c[y, x] = (88, 132, 70)
        for i in range(5):
            c[11 - i // 2, 3 + i] = (52, 74, 150)
        for (x, y) in ((26, 10), (27, 11), (25, 11), (26, 12)):
            c[y, x] = (52, 74, 150)
        for (x, y, cor) in ((3, 3, (200, 40, 40)), (12, 6, (40, 60, 180)), (22, 13, (220, 190, 40)), (29, 4, (200, 40, 40))):
            c[y, x] = cor
        return c

    for lado, de in (("esq", 0), ("dir", 16)):
        def emenda(t, r, de=de, lado=lado):
            if "c" not in carta:
                carta["c"] = desenho_da_carta(r)
            t[:, :, :3] = carta["c"][:, de:de + 16]
            fora = 0 if lado == "esq" else 15
            for i in range(16):
                t[0, i, :3] = t[0, i, :3] * 0.8
                t[15, i, :3] = t[15, i, :3] * 0.8
                t[i, fora, :3] = t[i, fora, :3] * 0.8
        textura("mapa_" + lado, (214, 202, 160), 0, emenda)

    def rasgado(t, r):
        mapa(t, r)
        for y in range(16):
            for x in range(16):
                if x + (15 - y) > 22:
                    t[y, x, 3] = 0
    textura("mapa_rasgado", (214, 202, 160), 0, rasgado)

    def arrancado(t, r):
        for y in range(16):
            for x in range(16):
                t[y, x, :3] = np.array((176, 172, 160)) + (r.random() - 0.5) * 8
                t[y, x, 3] = 255 if 1 <= x <= 14 and 1 <= y <= 14 else 0
        for (x, y, c) in ((2, 2, (200, 40, 40)), (13, 3, (40, 60, 180)), (3, 12, (220, 190, 40)), (12, 13, (200, 40, 40))):
            t[y, x, :3] = c
    textura("mapa_arrancado", (176, 172, 160), 0, arrancado)
    textura("tubo_do_cavalete", (110, 112, 108), 10)
    # o gerador: a chapa oliva ou amarela queimada de sol, o escapamento enferrujado; o painel (as tomadas e o mostrador, sem numero); o cabo
    for nome, base in (("gerador_oliva", (78, 86, 54)), ("gerador_amarelo", (186, 152, 46))):
        def chapa(t, r):
            for y in range(16):
                for x in range(16):
                    if r.random() < 0.06:
                        t[y, x, :3] = np.array((120, 78, 44)) + (r.random() - 0.5) * 20
                    if y % 5 == 4:
                        t[y, x, :3] = t[y, x, :3] * 0.8
        textura(nome, base, 12, chapa)

    def painel(t, r):
        for (x, y) in ((3, 4), (7, 4), (3, 9), (7, 9)):
            t[y:y + 2, x:x + 2, :3] = (30, 30, 30)
        for y in range(3, 8):
            for x in range(10, 14):
                if ((x - 11.5) ** 2 + (y - 5) ** 2) ** 0.5 < 2:
                    t[y, x, :3] = (190, 196, 180)
    textura("gerador_painel", (66, 66, 62), 8, painel)

    def cabo(t, r):
        for y in range(16):
            if y % 3 == 0:
                t[y, :, :3] = t[y, :, :3] * 0.7
    textura("cabo_preto", (34, 34, 36), 8, cabo)
    # o radio de mochila (os botoes, o mostrador sem numero), o couro do telefone, o carretel com o fio, as placas do radio aberto

    def radio(t, r):
        for (x, y) in ((3, 3), (7, 3), (11, 3)):
            t[y:y + 2, x:x + 2, :3] = (34, 34, 30)
        t[8:12, 4:12, :3] = (150, 160, 140)
        for x in range(16):
            t[15, x, :3] = t[15, x, :3] * 0.7
    textura("radio_de_campanha", (74, 82, 52), 10, radio)
    textura("couro_do_telefone", (92, 80, 52), 12)

    def carretel(t, r):
        for y in range(16):
            if y % 2 == 0:
                t[y, 2:14, :3] = (28, 28, 28)
    textura("carretel", (80, 84, 60), 8, carretel)

    def placas(t, r):
        for y in range(16):
            for x in range(16):
                if r.random() < 0.2:
                    t[y, x, :3] = (176, 150, 70)
                if x % 5 == 0:
                    t[y, x, :3] = (40, 40, 40)
    textura("placas_do_radio", (40, 86, 50), 10, placas)
    textura("plastico_preto", (28, 28, 30), 6)
    # o cunhete (a lata de aco oliva com as nervuras e a ferrugem nas bordas), o de dentro escuro

    def cunhete(t, r):
        for y in range(16):
            for x in range(16):
                if x % 4 == 0:
                    t[y, x, :3] = t[y, x, :3] * 1.15
                if (y < 2 or y > 13) and r.random() < 0.4:
                    t[y, x, :3] = np.array((120, 72, 40)) + (r.random() - 0.5) * 20
    textura("cunhete", (70, 78, 50), 10, cunhete)
    # o capacete (oliva fosco, a capa de 2 tons, a rede), o de piloto (branco gasto) e a viseira escura
    textura("capacete_oliva", (76, 84, 56), 12)

    def capa(t, r):
        for y in range(16):
            for x in range(16):
                if (x // 3 + y // 2) % 3 == 0:
                    t[y, x, :3] = (104, 96, 66)
                if (x + y) % 4 == 0:
                    t[y, x, :3] = (40, 40, 32)
    textura("capacete_rede", (76, 84, 56), 10, capa)
    textura("capacete_piloto", (196, 196, 188), 14)
    textura("viseira", (34, 36, 40), 6)
    # o mastro de trelica (o aco galvanizado com a ferrugem nas emendas) e o concreto da ancora com o olhal

    def galvanizado(t, r):
        for y in range(16):
            for x in range(16):
                if r.random() < 0.05:
                    t[y, x, :3] = np.array((128, 80, 46)) + (r.random() - 0.5) * 20
    textura("trelica_galvanizada", (150, 152, 150), 12, galvanizado)
    textura("concreto_da_ancora", (136, 134, 128), 14, rachas)
    # a lona com a CRUZ vermelha no quadrado branco (a barraca hospital), verde e areia
    for cor, base in (("verde", G.VERDE), ("areia", G.AREIA)):
        def cruz(t, r, base=base):
            for y in range(16):
                for x in range(16):
                    v = np.array(base, float) * (1.0 + 0.06 * np.sin(y / 2.3)) + (r.random() - 0.5) * 12
                    t[y, x, :3] = v
            for y in range(3, 13):
                for x in range(3, 13):
                    t[y, x, :3] = np.array((214, 210, 198)) + (r.random() - 0.5) * 10
            for i in range(4, 12):
                for j in (7, 8):
                    t[i, j, :3] = (170, 36, 30)
                    t[j, i, :3] = (170, 36, 30)
        textura("lona_" + cor + "_cruz", base, 0, cruz)


# =========================================================================================================== os modelos
def modelos():
    ns = G.NS
    # ---- a caixa militar (as formas 1 a 4; a 0 e' a de antes)
    tc = {"caixa": T("caixa_militar"), "ferro": T("ferro_verde"), "palha": T("palha"), "dentro": T("caixa_dentro")}
    corpo = [el((1, 0, 3), (15, 8, 4), "caixa"), el((1, 0, 12), (15, 8, 13), "caixa"), el((1, 0, 4), (2, 8, 12), "caixa"),
             el((14, 0, 4), (15, 8, 12), "caixa"), el((2, 0, 4), (14, 1, 12), "dentro"), el((2, 1, 4), (14, 4, 12), "palha", "u"),
             el((0, 4, 6), (1, 5, 10), "ferro"), el((15, 4, 6), (16, 5, 10), "ferro")]
    modelo("caixa_militar_aberta", tc, corpo + [el((0.5, 8, 12.5), (15.5, 16, 13.5), "caixa", rot=rot("x", 22.5, (8, 8, 13)))])
    modelo("caixa_militar_tampa_no_chao", tc, corpo + [el((1, 0, 13.6), (15, 1, 16), "caixa")])
    arrombada = [e for e in corpo if e["from"] != [1, 0, 3]] + [el((1, 0, 3), (5, 8, 4), "caixa"), el((8, 0, 3), (15, 8, 4), "caixa"),
                                                                  el((1, 0, 0), (15, 0.4, 3), "palha", "u"), el((5, 1, 3.2), (8, 3, 3.6), "palha")]
    modelo("caixa_militar_arrombada", tc, arrombada)
    modelo("caixa_militar_desmanchada", tc, [el((1, 0, 2), (15, 1, 4), "caixa", rot=rot("y", 22.5, (8, 0, 3))),
                                            el((2, 0, 6), (14, 1, 8), "caixa", rot=rot("y", -22.5, (8, 0, 7))),
                                            el((0, 0, 10), (13, 1, 12), "caixa"), el((3, 0, 13), (13, 1.5, 14), "ferro"),
                                            el((4, 0, 14.5), (5, 2, 15.5), "ferro")])
    estados_com_forma("caixa_militar", ["caixa_militar", "caixa_militar_aberta", "caixa_militar_tampa_no_chao", "caixa_militar_arrombada",
                                        "caixa_militar_desmanchada"])
    # ---- os sacos de areia (as formas 1 a 4)
    ts = {"lona": T("sacos_de_areia"), "ponta": T("sacos_de_areia_ponta"), "areia": T("areia_escorrida"), "rasgo": T("saco_rasgado")}

    def fiada(y0, y1, desvio):
        xs = [0, 8, 16] if desvio == 0 else [0, 4, 12, 16]
        return [{"from": [xs[i], y0, 2], "to": [xs[i + 1], y1, 14], "faces": {"north": {"texture": "#lona"}, "south": {"texture": "#lona"},
                 "up": {"texture": "#lona"}, "down": {"texture": "#lona"}, "east": {"texture": "#ponta"}, "west": {"texture": "#ponta"}}}
                for i in range(len(xs) - 1) if xs[i + 1] - xs[i] >= 2]
    modelo("sacos_de_areia_baixa", ts, fiada(0, 5, 0) + fiada(5, 10, 4) + [el((2, 10, 4), (14, 11, 12), "lona", "nsewu")])
    modelo("sacos_de_areia_rasgada", ts, fiada(0, 5, 0) + fiada(5, 10, 4) + [el((0, 10, 2), (8, 13, 14), "lona"),
                                                                           el((8, 10, 3), (16, 12, 13), "rasgo"),
                                                                           el((4, 0, 0), (12, 3, 2), "areia"), el((5.5, 3, 0.5), (10.5, 4, 2), "areia")])
    modelo("sacos_de_areia_solto", ts, [el((2, 0, 5), (14, 5, 11), "lona", "nsud"), el((1.5, 0.5, 5.5), (2, 4.5, 10.5), "ponta", "w"),
                                        el((14, 0.5, 5.5), (14.5, 4.5, 10.5), "ponta", "e")])
    modelo("sacos_de_areia_murcha", ts, [el((0, 0, 2), (16, 4, 14), "lona"), el((1, 4, 3), (15, 6, 13), "lona", "nsewu")])
    estados_com_forma("sacos_de_areia", ["sacos_de_areia", "sacos_de_areia_baixa", "sacos_de_areia_rasgada", "sacos_de_areia_solto",
                                         "sacos_de_areia_murcha"])
    # ---- o catre (o dobrado de pe' encostado, sem a lona) e a mesa dobravel (fechada, tombada)
    tk = {"lona": T("lona_verde"), "ferro": T("ferro_verde")}
    modelo("catre_dobrado", tk, [el((2, 0, 7), (14, 14, 8.5), "lona", rot=rot("x", -22.5, (8, 0, 8))),
                                 el((2, 0, 6), (3, 14, 7), "ferro", rot=rot("x", -22.5, (8, 0, 8))),
                                 el((13, 0, 6), (14, 14, 7), "ferro", rot=rot("x", -22.5, (8, 0, 8)))])
    modelo("catre_sem_lona", tk, [el((0, 5, 2), (16, 6.5, 3), "ferro"), el((0, 5, 13), (16, 6.5, 14), "ferro"),
                                  el((1, 0, 2.25), (2, 5, 3), "ferro"), el((14, 0, 2.25), (15, 5, 3), "ferro"),
                                  el((1, 0, 13), (2, 5, 13.75), "ferro"), el((14, 0, 13), (15, 5, 13.75), "ferro"),
                                  el((1, 1.5, 3), (2, 2.5, 13), "ferro"), el((14, 1.5, 3), (15, 2.5, 13), "ferro")])
    estados_com_forma("catre", ["catre", "catre_dobrado", "catre_sem_lona"])
    tm = {"tampo": T("mesa_tampo"), "ferro": T("ferro_verde")}
    modelo("mesa_dobravel_fechada", tm, [el((0, 0, 7), (16, 15, 8.5), "tampo"), el((2, 1, 8.5), (3, 14, 9.5), "ferro"),
                                         el((13, 1, 8.5), (14, 14, 9.5), "ferro")])
    modelo("mesa_dobravel_tombada", tm, [el((0, 0, 0), (16, 14, 1), "tampo"), el((2, 1, 1), (3, 2, 13), "ferro"), el((13, 1, 1), (14, 2, 13), "ferro"),
                                         el((2, 11, 1), (3, 12, 13), "ferro"), el((13, 11, 1), (14, 12, 13), "ferro")])
    estados_com_forma("mesa_dobravel", ["mesa_dobravel", "mesa_dobravel_fechada", "mesa_dobravel_tombada"])
    # ---- a lona: as formas novas (a cruz, a dobrada, a arriada e a arriada sobre o catre), verde e areia
    for cor in ("verde", "areia"):
        nome = "lona_" + cor
        tl = {"lona": T(nome), "corda": T("corda"), "ferro": T("ferro_verde")}
        rampa = {"from": [0, 7.5, 0], "to": [16, 8.5, 16], "rotation": {"origin": [8, 8, 8], "axis": "x", "angle": 45, "rescale": True},
                 "faces": {"up": {"texture": "#lona"}, "down": {"texture": "#lona"}, "north": {"texture": "#lona", "uv": [0, 0, 16, 1]},
                           "south": {"texture": "#lona", "uv": [0, 15, 16, 16]}, "east": {"texture": "#lona", "uv": [0, 0, 16, 1]},
                           "west": {"texture": "#lona", "uv": [0, 0, 16, 1]}}}
        bainha = el((0, 15, 0), (16, 16, 1), "lona")
        modelo(nome + "_cruz", {"lona": T(nome + "_cruz")}, [rampa, bainha])
        modelo(nome + "_dobrada", tl, [el((2, 0, 4), (14, 5, 12), "lona"), el((5, -0.05, 3.9), (6, 5.1, 12.1), "corda"),
                                       el((10, -0.05, 3.9), (11, 5.1, 12.1), "corda")])
        modelo(nome + "_arriada", tl, [el((0, 0, 0), (16, 1, 16), "lona"), el((3, 1, 4), (9, 2.5, 10), "lona", "nsewu"),
                                       el((10, 1, 8), (14, 2, 14), "lona", "nsewu")])
        modelo(nome + "_arriada_sobre", tl, [el((0, 6, 1), (16, 8, 15), "lona"), el((0, 1, 1), (16, 6, 2), "lona", "nsew"),
                                             el((0, 1, 14), (16, 6, 15), "lona", "nsew"), el((1, 0, 2.25), (2, 1, 3), "ferro"),
                                             el((14, 0, 13), (15, 1, 13.75), "ferro")])
        variantes = {}
        formas = ["rampa", "rasgada", "parede", "cruz", "dobrada", "arriada", "arriada_sobre"]
        for forma in formas:
            for f, y in G.FACINGS.items():
                v = {"model": ns + f"block/{nome}_{forma}"}
                if y:
                    v["y"] = y
                variantes[f"facing={f},forma={forma}"] = v
        G.escrever(os.path.join(G.ASSETS, "blockstates"), nome, {"variants": variantes})
    # ---- o ourico e o dente de concreto
    to = {"aco": T("aco_do_ourico"), "concreto": T("concreto_do_dente"), "vergalhao": T("vergalhao_2b")}
    estrela = [el((0, 7, 7), (16, 9, 9), "aco", rot=rot("z", 45, (8, 8, 8), True)), el((0, 7, 7), (16, 9, 9), "aco", rot=rot("z", -45, (8, 8, 8), True)),
               el((7, 7, 0), (9, 9, 16), "aco", rot=rot("x", 45, (8, 8, 8), True)), el((6.5, 6.5, 6.5), (9.5, 9.5, 9.5), "aco")]
    modelo("ourico", to, estrela)
    modelo("ourico_tombado", to, [el((0, 1, 7), (16, 3, 9), "aco", rot=rot("y", 45, (8, 2, 8), True)),
                                  el((0, 1, 7), (16, 3, 9), "aco", rot=rot("y", -45, (8, 2, 8), True)),
                                  el((7, 0, 4), (9, 2, 12), "aco", rot=rot("x", 45, (8, 6, 8), True)), el((6.5, 1, 6.5), (9.5, 4, 9.5), "aco")])
    enterrado = []
    for e in estrela:
        n = json.loads(json.dumps(e))
        n["from"][1] -= 4
        n["to"][1] -= 4
        if "rotation" in n:
            n["rotation"]["origin"][1] -= 4
        enterrado.append(n)
    modelo("ourico_enterrado", to, enterrado)
    modelo("ourico_dente", to, [el((1, 0, 1), (15, 4, 15), "concreto"), el((2.5, 4, 2.5), (13.5, 8, 13.5), "concreto"),
                                el((4, 8, 4), (12, 12, 12), "concreto")])
    modelo("ourico_dente_partido", to, [el((1, 0, 1), (15, 4, 15), "concreto"), el((2.5, 4, 2.5), (11, 7, 13.5), "concreto"),
                                        el((9.5, 7, 9.5), (10.5, 12, 10.5), "vergalhao", rot=rot("x", 22.5, (10, 7, 10))),
                                        el((5, 7, 4), (6, 10, 5), "vergalhao")])
    estados_com_forma("ourico", ["ourico", "ourico_tombado", "ourico_enterrado", "ourico_dente", "ourico_dente_partido"])
    item_e_loot("ourico", "ourico")
    # ---- a rede de camuflagem (a cor x 4 + o jeito)
    redes = []
    for cor in ("verde", "areia"):
        tr = {"rede": T("rede_" + cor)}
        trr = {"rede": T("rede_" + cor + "_rasgada")}
        modelo("rede_" + cor + "_teto", tr, [el((0, 1, 0), (16, 2, 16), "rede", "ud"), el((4, 0, 4), (12, 1, 12), "rede", "ud")])
        modelo("rede_" + cor + "_rasgada", trr, [el((0, 1, 0), (16, 2, 16), "rede", "ud"), el((10, -6, 7.5), (14, 1, 8.5), "rede", "ns")])
        modelo("rede_" + cor + "_parede", tr, [el((0, 0, 7.5), (16, 16, 8.5), "rede", "ns")])
        modelo("rede_" + cor + "_caida", tr, [el((1, 0, 1), (15, 2, 15), "rede"), el((3, 2, 3), (12, 4, 11), "rede")])
        redes += ["rede_" + cor + "_teto", "rede_" + cor + "_rasgada", "rede_" + cor + "_parede", "rede_" + cor + "_caida"]
    estados_com_forma("rede_de_camuflagem", redes)
    item_e_loot("rede_de_camuflagem", "rede_verde_caida")
    # ---- o mapa de operacoes (na parede: o painel no lado sul do bloco, virado para o norte)
    tp = {"mapa": T("mapa_de_operacoes"), "tubo": T("tubo_do_cavalete")}
    painel = lambda tx: [el((0, 2, 15), (16, 14, 16), tx, "nsewud", uvs={"n": [0, 2, 16, 14], "s": [0, 2, 16, 14]})]
    modelo("mapa_de_operacoes", tp, painel("mapa"))
    modelo("mapa_de_operacoes_esq", {"mapa": T("mapa_esq")}, painel("mapa"))
    modelo("mapa_de_operacoes_dir", {"mapa": T("mapa_dir")}, painel("mapa"))
    modelo("mapa_de_operacoes_rasgado", {"mapa": T("mapa_rasgado")}, painel("mapa") + [el((12, 0, 14.6), (16, 3, 15), "mapa", "ns",
                                                                                         rot=rot("z", 22.5, (14, 2, 15)))])
    modelo("mapa_de_operacoes_arrancado", {"mapa": T("mapa_arrancado")}, [el((0, 2, 15.6), (16, 14, 16), "mapa", "n")])
    cavalete = [el((2, 0, 7.5), (3, 16, 8.5), "tubo", rot=rot("x", -22.5, (2.5, 0, 8))), el((13, 0, 7.5), (14, 16, 8.5), "tubo", rot=rot("x", -22.5, (13.5, 0, 8))),
                el((7.5, 0, 8.5), (8.5, 15, 9.5), "tubo", rot=rot("x", 22.5, (8, 0, 9))), el((1, 9, 6), (15, 23, 7), "mapa", "nsewud",
                                                                                         uvs={"n": [0, 2, 16, 14], "s": [0, 2, 16, 14]})]
    modelo("mapa_de_operacoes_cavalete", tp, cavalete)
    modelo("mapa_de_operacoes_cavalete_caido", tp, [el((1, 0, 1), (15, 1, 13), "mapa", "nsewud", uvs={"u": [0, 2, 16, 14]}),
                                                    el((2, 0, 13), (3, 1, 16), "tubo"), el((12, 0, 13), (13, 1, 16), "tubo"),
                                                    el((7, 0, 13.5), (8, 1, 16), "tubo")])
    modelo("mapa_da_cava", {"mapa": T("mapa_da_cava")}, painel("mapa"))
    estados_com_forma("mapa_de_operacoes", ["mapa_de_operacoes", "mapa_de_operacoes_esq", "mapa_de_operacoes_dir", "mapa_de_operacoes_rasgado",
                                            "mapa_de_operacoes_arrancado", "mapa_de_operacoes_cavalete", "mapa_de_operacoes_cavalete_caido",
                                            "mapa_da_cava"])
    item_e_loot("mapa_de_operacoes", "mapa_de_operacoes_cavalete")
    # ---- o gerador de campanha
    geradores = []
    for cor in ("oliva", "amarelo"):
        tg = {"g": T("gerador_" + cor), "painel": T("gerador_painel"), "cabo": T("cabo_preto"), "ferro": T("ferro_verde")}
        armacao = [el((0, 0, 3), (1, 11, 4), "ferro"), el((15, 0, 3), (16, 11, 4), "ferro"), el((0, 0, 12), (1, 11, 13), "ferro"),
                   el((15, 0, 12), (16, 11, 13), "ferro"), el((0, 10, 3), (16, 11, 4), "ferro"), el((0, 10, 12), (16, 11, 13), "ferro")]
        motor = [el((2, 0, 4), (10, 8, 12), "g"), el((3, 8, 5), (13, 10.5, 11), "g"), el((10.5, 2, 4.2), (11.5, 3, 4.6), "cabo")]
        alternador = [el((10, 1, 5), (14.5, 7, 11), "g"), el((14.5, 2, 6), (15, 7, 10), "painel", "e")]
        rolo = [el((11, 8.5, 6), (14, 10.5, 10), "cabo")]
        modelo("gerador_" + cor, tg, armacao + motor + alternador + rolo)
        modelo("gerador_" + cor + "_sem_cabo", tg, armacao + motor + alternador)
        modelo("gerador_" + cor + "_saqueado", tg, armacao + motor + [el((10, 2, 7), (12.5, 2.6, 7.6), "cabo"), el((10, 4, 8), (13, 4.6, 8.6), "cabo")])
        modelo("gerador_" + cor + "_tombado", tg, [el((0, 0, 0), (16, 1, 11), "ferro"), el((0, 9, 0), (16, 10, 11), "ferro"),
                                                   el((2, 1, 1), (10, 9, 8), "g"), el((10, 2, 2), (14.5, 8, 7), "g"), el((3, 1, 8), (13, 7, 10.5), "g")])
        geradores += ["gerador_" + cor, "gerador_" + cor + "_sem_cabo", "gerador_" + cor + "_saqueado", "gerador_" + cor + "_tombado"]
    modelo("gerador_coberto", {"lona": T("lona_verde"), "corda": T("corda")}, [el((0, 0, 2), (16, 12, 14), "lona"),
                                                                             el((7, -0.05, 1.9), (8, 12.1, 14.1), "corda")])
    estados_com_forma("gerador_de_campanha", ["gerador_oliva", "gerador_oliva_sem_cabo", "gerador_oliva_saqueado", "gerador_oliva_tombado",
                                              "gerador_coberto", "gerador_amarelo", "gerador_amarelo_saqueado", "gerador_amarelo_tombado"])
    item_e_loot("gerador_de_campanha", "gerador_oliva")
    # ---- os coturnos (o modulo do calcado)
    nomes = []
    for cor in ("preto", "areia"):
        tt = {"couro": T("couro_" + cor), "sola": T("sola_de_borracha")}
        modelo("coturnos_" + cor + "_par", tt, calcado.coturno(3, 5) + calcado.coturno(9, 4))
        modelo("coturnos_" + cor + "_um_caido", tt, calcado.coturno(3, 5) + calcado.coturno(9, 4, de_pe=False, giro=22.5))
        modelo("coturnos_" + cor + "_cruzados", tt, calcado.coturno(4, 4, de_pe=False, giro=45) + calcado.coturno(8, 5, de_pe=False, giro=-22.5))
        modelo("coturnos_" + cor + "_dobrado", tt, calcado.coturno(3, 5, cano_dobrado=True) + calcado.coturno(9, 4, cano_dobrado=True))
        nomes.append(cor)
    modelo("coturnos_preto_um_so", {"couro": T("couro_preto"), "sola": T("sola_de_borracha")}, calcado.coturno(6, 5, giro=22.5))
    estados_com_forma("coturnos", ["coturnos_preto_par", "coturnos_preto_um_caido", "coturnos_preto_cruzados", "coturnos_preto_um_so",
                                   "coturnos_areia_par", "coturnos_preto_dobrado", "coturnos_areia_um_caido", "coturnos_areia_cruzados"])
    item_e_loot("coturnos", "coturnos_preto_par")
    # ---- o equipamento do soldado (a mochila de campanha, o saco de lona, os capacetes)
    te = {"mochila": T("mochila_oliva"), "isolante": T("isolante")}
    modelo("equipamento_mochila_de_pe", te, mochila.de_pe())
    modelo("equipamento_mochila_de_brucos", te, mochila.de_brucos())
    modelo("equipamento_saco_de_lona", {"lona": T("mochila_oliva"), "corda": T("corda")}, [el((2, 0, 5), (14, 5, 11), "lona"),
                                                                                         el((14, 1, 6), (15, 4, 10), "lona"),
                                                                                         el((15, 2, 7.5), (15.6, 3, 8.5), "corda"),
                                                                                         el((5, 5, 7.5), (11, 5.5, 8.5), "corda")])
    casco = lambda tx: [el((4, 0, 4), (12, 1, 12), tx), el((4, 1, 4), (12, 4, 5), tx), el((4, 1, 11), (12, 4, 12), tx), el((4, 1, 5), (5, 4, 11), tx),
                        el((11, 1, 5), (12, 4, 11), tx)]
    modelo("equipamento_capacete_boca", {"c": T("capacete_oliva"), "jug": T("ferro_verde")}, casco("c") + [el((5, 0, 12), (6, 0.4, 15), "jug", "u")])
    modelo("equipamento_capacete_de_lado", {"c": T("capacete_rede")}, [el((4, 0, 4), (12, 7, 11), "c"), el((5, 1, 3), (11, 6, 4), "c", "nsewu")])
    modelo("equipamento_capacete_de_piloto", {"c": T("capacete_piloto"), "v": T("viseira"), "cabo": T("plastico_preto")},
           [el((4, 0, 4), (12, 7, 12), "c"), el((5, 2, 3.4), (11, 5, 4), "v"), el((7.5, 0, 0.5), (8.5, 0.6, 4), "cabo", "u")])
    estados_com_forma("equipamento_de_soldado", ["equipamento_mochila_de_pe", "equipamento_mochila_de_brucos", "equipamento_saco_de_lona",
                                                 "equipamento_capacete_boca", "equipamento_capacete_de_lado", "equipamento_capacete_de_piloto"])
    item_e_loot("equipamento_de_soldado", "equipamento_mochila_de_pe")
    # ---- o radio e o telefone de campanha
    trd = {"r": T("radio_de_campanha"), "ferro": T("ferro_verde"), "preto": T("plastico_preto"), "couro": T("couro_do_telefone"),
           "carretel": T("carretel"), "placas": T("placas_do_radio"), "cabo": T("cabo_preto")}
    caixa_r = [el((4, 0, 5), (12, 9, 10), "r"), el((4, 0, 10), (5, 9, 11), "ferro"), el((11, 0, 10), (12, 9, 11), "ferro")]
    modelo("radio_de_pe", trd, caixa_r + [el((10, 9, 7), (10.6, 14, 7.6), "preto"), el((10, 13.4, 7), (15, 14, 7.6), "preto"),
                                          el((5, 1, 4.5), (8, 2.5, 5), "preto")])
    modelo("radio_deitado", trd, [el((2, 0, 4), (11, 4, 12), "r"), el((11, 0.2, 7.6), (16, 0.7, 8.4), "preto"), el((0, 0, 6), (2, 1, 9), "preto")])
    tel = [el((5, 0, 5), (11, 5, 10), "couro"), el((11, 2, 7), (12.5, 3, 8), "ferro"), el((12, 1, 7.2), (12.6, 3, 7.8), "ferro")]
    modelo("telefone_no_gancho", trd, tel + [el((5.5, 5, 6), (10.5, 6.5, 8), "preto")])
    modelo("telefone_fora_do_gancho", trd, tel + [el((1, 0, 10), (6, 1.5, 12), "preto"), el((4, 1, 8), (5, 1.4, 10), "preto", "u")])
    modelo("carretel_de_fio", trd, [el((5, 2, 5), (11, 8, 11), "carretel"), el((4, 0, 7.5), (5, 8, 8.5), "ferro"), el((11, 0, 7.5), (12, 8, 8.5), "ferro"),
                                    el((7.5, 0, 0), (8.5, 0.5, 5), "cabo", "u"), el((11, 5, 7.6), (13, 5.6, 8.4), "ferro")])
    modelo("radio_aberto", trd, [el((2, 0, 3), (14, 1, 13), "placas"), el((2, 1, 3), (14, 6, 4), "r"), el((2, 1, 12), (14, 6, 13), "r"),
                                 el((2, 1, 4), (3, 6, 12), "r"), el((13, 1, 4), (14, 6, 12), "r"), el((3, 1, 4), (13, 3, 12), "placas", "u"),
                                 el((9, 3, 6), (11, 3.5, 7), "cabo"), el((0, 0, 13.5), (8, 1, 16), "r")])
    estados_com_forma("radio_de_campanha", ["radio_de_pe", "radio_deitado", "telefone_no_gancho", "telefone_fora_do_gancho", "carretel_de_fio",
                                            "radio_aberto"])
    item_e_loot("radio_de_campanha", "radio_de_pe")
    # ---- os cunhetes vazios
    tu = {"c": T("cunhete"), "d": T("caixa_dentro"), "ferro": T("ferro_verde")}
    lata = lambda x, y, z, aberta=False: ([el((x, y, z), (x + 10, y + 5, z + 6), "c")] if not aberta else
                                          [el((x, y, z), (x + 10, y + 5, z + 1), "c"), el((x, y, z + 5), (x + 10, y + 5, z + 6), "c"),
                                           el((x, y, z + 1), (x + 1, y + 5, z + 5), "c"), el((x + 9, y, z + 1), (x + 10, y + 5, z + 5), "c"),
                                           el((x + 1, y, z + 1), (x + 9, y + 0.5, z + 5), "d")])
    modelo("cunhetes_pilha", tu, lata(3, 0, 5) + lata(3.5, 5, 5) + lata(3, 10, 5) + [el((7, 15, 7.5), (9, 15.5, 8.5), "ferro")])
    modelo("cunhetes_pilha_aberta", tu, lata(3, 0, 5) + lata(3, 5, 5, True) + [el((3, 10, 4.4), (13, 15, 5), "c")])
    modelo("cunhetes_deitada", tu, [el((2, 0, 4), (14, 5, 10), "c"), el((8, 0, 10.5), (14, 0.5, 14), "c")])
    modelo("cunhetes_espalhadas", tu, [el((1, 0, 1), (7, 5, 5), "c", rot=rot("y", 22.5, (4, 0, 3))), el((9, 0, 3), (15, 5, 7), "c"),
                                       el((4, 0, 9), (10, 5, 13), "c", rot=rot("y", -22.5, (7, 0, 11)))])
    modelo("cunhetes_amassada", tu, [el((3, 0, 4), (13, 4, 12), "c"), el((5, 3, 4.2), (9, 4.5, 5.5), "c"), el((4, 3.5, 5), (12, 4, 11), "d", "u")])
    estados_com_forma("cunhetes_vazios", ["cunhetes_pilha", "cunhetes_pilha_aberta", "cunhetes_deitada", "cunhetes_espalhadas", "cunhetes_amassada"])
    item_e_loot("cunhetes_vazios", "cunhetes_pilha")
    # ---- a concertina cortada e a barreira tombada (o bloqueio rompido)
    tz = {"c": T("concertina")}
    modelo("concertina_cortada", tz, [el((0, 0, 2), (16, 3, 14), "c", "nsewud"), el((0, 0.5, 6), (16, 4, 10), "c", "nsud", rot=rot("x", 22.5, (8, 2, 8)))])
    G.estados_da_facing("concertina_cortada", "concertina_cortada")
    item_e_loot("concertina_cortada", "concertina_cortada")
    tb = {"c": T("barreira_de_concreto")}
    modelo("barreira_tombada", tb, [el((0, 0, 1.5), (16, 10, 5.5), "c"), el((0, 2, 5.5), (16, 8, 14.5), "c")])
    G.estados_da_facing("barreira_tombada", "barreira_tombada")
    item_e_loot("barreira_tombada", "barreira_tombada")
    # ---- o mastro de trelica (os 4 montantes, os aneis e o X das 4 faces), de pe' ou deitado
    tt = {"t": T("trelica_galvanizada")}
    m = [el((4, 0, 4), (5, 16, 5), "t"), el((11, 0, 4), (12, 16, 5), "t"), el((4, 0, 11), (5, 16, 12), "t"), el((11, 0, 11), (12, 16, 12), "t"),
         el((4, 0, 4), (12, 1, 5), "t"), el((4, 0, 11), (12, 1, 12), "t"), el((4, 0, 5), (5, 1, 11), "t"), el((11, 0, 5), (12, 1, 11), "t")]
    for yc, ang in ((4, 45), (12, -45)):
        m.append(el((4.5, yc - 0.5, 4.2), (11.5, yc + 0.5, 4.8), "t", rot=rot("z", ang, (8, yc, 4.5), True)))
        m.append(el((4.5, yc - 0.5, 11.2), (11.5, yc + 0.5, 11.8), "t", rot=rot("z", -ang, (8, yc, 11.5), True)))
        m.append(el((4.2, yc - 0.5, 4.5), (4.8, yc + 0.5, 11.5), "t", rot=rot("x", ang, (4.5, yc, 8), True)))
        m.append(el((11.2, yc - 0.5, 4.5), (11.8, yc + 0.5, 11.5), "t", rot=rot("x", -ang, (11.5, yc, 8), True)))
    modelo("mastro_de_trelica", tt, m)
    G.escrever(os.path.join(G.ASSETS, "blockstates"), "mastro_de_trelica", {"variants": {
        "axis=y": {"model": ns + "block/mastro_de_trelica"}, "axis=z": {"model": ns + "block/mastro_de_trelica", "x": 90},
        "axis=x": {"model": ns + "block/mastro_de_trelica", "x": 90, "y": 90}}})
    item_e_loot("mastro_de_trelica", "mastro_de_trelica")
    # ---- a ancora do estai (o concreto e o olhal) e o no dos fios (o bloco que nao se ve: so a particula)
    modelo("ancora_do_estai", {"c": T("concreto_da_ancora"), "aco": T("trelica_galvanizada")},
           [el((2, 0, 2), (14, 8, 14), "c"), el((7, 8, 7.5), (9, 9, 8.5), "aco"), el((6.5, 9, 7.5), (7, 10.5, 8.5), "aco"),
            el((9, 9, 7.5), (9.5, 10.5, 8.5), "aco"), el((6.5, 10.5, 7.5), (9.5, 11, 8.5), "aco")])
    G.escrever(os.path.join(G.ASSETS, "blockstates"), "ancora_do_estai", {"variants": {"": {"model": ns + "block/ancora_do_estai"}}})
    item_e_loot("ancora_do_estai", "ancora_do_estai")
    G.escrever(os.path.join(G.ASSETS, "models", "block"), "no_dos_fios", {"textures": {"particle": T("corda")}, "elements": []})
    G.escrever(os.path.join(G.ASSETS, "blockstates"), "no_dos_fios", {"variants": {"": {"model": ns + "block/no_dos_fios"}}})


NOMES = {
    "ourico": ("Ouriço", "Czech Hedgehog"),
    "rede_de_camuflagem": ("Rede de Camuflagem", "Camouflage Net"),
    "mapa_de_operacoes": ("Mapa de Operações", "Operations Map"),
    "gerador_de_campanha": ("Gerador de Campanha", "Field Generator"),
    "coturnos": ("Coturnos", "Combat Boots"),
    "equipamento_de_soldado": ("Equipamento de Soldado", "Soldier Gear"),
    "radio_de_campanha": ("Rádio de Campanha", "Field Radio"),
    "cunhetes_vazios": ("Cunhetes Vazios", "Empty Ammo Cans"),
    "concertina_cortada": ("Concertina Cortada", "Cut Razor Wire"),
    "barreira_tombada": ("Barreira Tombada", "Toppled Barrier"),
    "mastro_de_trelica": ("Mastro de Treliça", "Lattice Mast"),
    "ancora_do_estai": ("Âncora do Estai", "Guy Wire Anchor"),
}
FERRAMENTA = {"ourico": "pickaxe", "gerador_de_campanha": "pickaxe", "cunhetes_vazios": "pickaxe", "concertina_cortada": "pickaxe",
              "barreira_tombada": "pickaxe", "mastro_de_trelica": "pickaxe", "ancora_do_estai": "pickaxe", "mapa_de_operacoes": "axe"}
# os estados de cada bloco (o conferir do gera_militar): as formas (32: 4 facings x 8), a lona (28: 4 x 7), o mastro (3), a ancora (1)
ESTADOS = {"ourico": 32, "rede_de_camuflagem": 32, "mapa_de_operacoes": 32, "gerador_de_campanha": 32, "coturnos": 32, "equipamento_de_soldado": 32,
           "radio_de_campanha": 32, "cunhetes_vazios": 32, "mastro_de_trelica": 3, "ancora_do_estai": 1,
           "caixa_militar": 32, "sacos_de_areia": 32, "catre": 32, "mesa_dobravel": 32, "lona_verde": 28, "lona_areia": 28}


def gerar(g):
    """Tudo da frente 2B (chamado pelo gera_militar depois dos blocos de antes: os blockstates das formas trocam os de antes)."""
    global G
    G = g
    texturas()
    calcado.texturas_do_coturno(g.salvar, g.rng)
    mochila.texturas(g.salvar, g.rng, "mochila_oliva", (88, 92, 60))
    modelos()
    g.NOMES.update(NOMES)
    g.FERRAMENTA.update(FERRAMENTA)
    # o nó dos fios não tem item nem loot (o conferir pede os dois a quem está nos NOMES): o nome direto nos dois idiomas (o
    # NomesDosBlocosTest pede o nome de todo blockstate)
    for arquivo, nome in (("pt_br.json", "Nó dos Fios"), ("en_us.json", "Wire Knot")):
        caminho = os.path.join(g.ASSETS, "lang", arquivo)
        dados = json.load(open(caminho, encoding="utf-8"))
        dados.setdefault("block.devilsden_ruinas.no_dos_fios", nome)
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(dados, f, indent=2, ensure_ascii=False)
            f.write("\n")
    g.ESTADOS.update(ESTADOS)
