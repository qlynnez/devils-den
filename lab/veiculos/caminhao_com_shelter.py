# -*- coding: utf-8 -*-
"""O CAMINHÃO COM O SHELTER (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `caminhao_com_shelter`, MI 37): o 6 x 6 do
caminhão militar (a cabine, o chassi, as rodas e a camuflagem: caminhao_tanque_militar.base_6x6) com a PLATAFORMA e os quatro travadores, e o
SHELTER, a caixa de aço das comunicações ou da ambulância, preso nela. Proposta do agente.

- o SHELTER ("shelter"): a caixa oca de 2,4 x 1,7 x 5,6 m (as chapas de 1 px, as nervuras e os cantos de aço), a PORTA de trás de uma folha
  à esquerda ("shelter_porta": fechada; "shelter_porta_aberta": aberta para o lado, a 100 graus; sem nenhuma das duas, a ARROMBADA: o vão e a
  porta no chão atrás, "shelter_porta_no_chao"), a escadinha;
- por dentro (com a porta aberta se vê): o piso, as paredes e o teto claros; a AMBULÂNCIA, as duas MACAS nos suportes ("shelter_macas"); as
  COMUNICAÇÕES, os RACKS dos rádios com os painéis e a mesa ("shelter_racks");
- a CRUZ vermelha no quadrado branco nos lados e atrás ("shelter_cruz": a ambulância) e o MASTRO deitado no teto com as antenas curtas
  ("shelter_mastro": as comunicações);
- sem o "shelter", a plataforma vazia (o shelter apeado: a PECA_SHELTER, a caixa nos macacos, ao lado).
O lugar liga os acessórios (NaBase4C); o destruído é o grau de hoje (Militares.montar). Não amassa nesta onda.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402
import _militar as mil  # noqa: E402
import caminhao_tanque_militar as ctm  # noqa: E402

L = ctm.L
Y_PLATAFORMA = 21          # o topo da plataforma
# o shelter: a meia largura, o alto (a partir da base), o começo e o fim em z
MEIA = 19
ALTO = 27
ZS0, ZS1 = -31, 59
CLARO = "cor:B8B6A8"       # o de dentro do shelter (a chapa pintada de claro)

META = {
    "tipo": "CAMINHAO_COM_SHELTER",
    "categoria": "MILITAR",
    "comprimento": 128,
    "largura": 40,
    "eixoFrente": ctm.EIXOS[0],
    "eixoTras": ctm.EIXOS[-1],
    "raio": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 11.0,
    "amassa": False,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.7, "numero_b": 0.3, "quebra_sol": 0.3, "shelter": 0.0, "shelter_cruz": 0.0, "shelter_macas": 0.0,
               "shelter_mastro": 0.0, "shelter_porta": 0.0, "shelter_porta_aberta": 0.0, "shelter_porta_no_chao": 0.0, "shelter_racks": 0.0},
    # a porta aberta (o grupo girado) e a do chão: só desenho
    "semPerfil": ["shelter_porta_aberta", "shelter_porta_no_chao"],
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def shelter(m, g, y0, z0, z1, porta_grupo=True, escadinha=True):
    """A caixa do shelter (de y0, de z0 a z1) no grupo g: as chapas de 1 px (as faces de dentro claras), as nervuras dos lados, os cantos, o
    vão da porta atrás (à esquerda, de x -16 a -2) e a escadinha. 'porta_grupo': a porta fechada no acessório (no caminhão) ou fixa (na peça).
    Os CANTOS de aço saem 0,5 px para baixo e para cima da caixa (o shelter apoia neles: nos travadores do caminhão; nenhuma face no plano do
    piso nem do teto). 'escadinha': a pendurada debaixo da porta (na peça; no caminhão a porta dá na beira da plataforma)."""
    y1 = y0 + ALTO
    m.cubo(f"{g}_piso", (-MEIA, y0, z0), (MEIA, y0 + 1, z1), "pintura", faces={"c": CLARO}, grupo=g)
    m.cubo(f"{g}_teto", (-MEIA, y1 - 1, z0), (MEIA, y1, z1), "pintura", faces={"b": CLARO}, grupo=g)
    for ld, x, interno in (("e", -MEIA, "l"), ("d", MEIA - 1, "o")):
        gc.seg(m, f"{g}_lado_{ld}", (x, y0 + 1, z0), (x + 1, y1 - 1, z1), "pintura", {interno: CLARO}, g, passo=30)
        # as nervuras por fora (de 15 em 15 px)
        for k, z in enumerate(range(z0 + 8, z1 - 4, 15)):
            xa = x - 0.5 if ld == "e" else x + 1
            m.cubo(f"{g}_nervura_{ld}{k}", (xa, y0 + 1, z), (xa + 0.5, y1 - 1, z + 1), "pintura", grupo=g)
    m.cubo(f"{g}_frente", (-MEIA + 1, y0 + 1, z0), (MEIA - 1, y1 - 1, z0 + 1), "pintura", faces={"s": CLARO}, grupo=g)
    # a parede de trás com o vão da porta (x -16 a -2, de y0 + 1 a y0 + 23)
    zt = z1 - 1
    m.cubo(f"{g}_tras_e", (-MEIA + 1, y0 + 1, zt), (-16, y1 - 1, z1), "pintura", faces={"n": CLARO}, grupo=g)
    m.cubo(f"{g}_tras_d", (-2, y0 + 1, zt), (MEIA - 1, y1 - 1, z1), "pintura", faces={"n": CLARO}, grupo=g)
    m.cubo(f"{g}_tras_cima", (-16, y0 + 23, zt), (-2, y1 - 1, z1), "pintura", faces={"n": CLARO}, grupo=g)
    # os cantos de aço (os oito: os travadores pegam os de baixo)
    for k, (xa, za) in enumerate(((-MEIA - 0.5, z0 - 0.5), (MEIA - 2.5, z0 - 0.5), (-MEIA - 0.5, z1 - 2.5), (MEIA - 2.5, z1 - 2.5))):
        m.cubo(f"{g}_canto_baixo_{k}", (xa, y0 - 0.5, za), (xa + 3, y0 + 2, za + 3), "aco_escuro", grupo=g)
        m.cubo(f"{g}_canto_alto_{k}", (xa, y1 - 2, za), (xa + 3, y1 + 0.5, za + 3), "aco_escuro", grupo=g)
    # a escadinha de dois degraus pendurada debaixo da porta
    if escadinha:
        for k, (xa, xb) in enumerate(((-16, -15), (-3, -2))):
            m.cubo(f"{g}_escadinha_lado_{k}", (xa, y0 - 8, z1), (xb, y0, z1 + 1), "aco_escuro", grupo=g)
        for k, y in enumerate((y0 - 7, y0 - 3)):
            m.cubo(f"{g}_escadinha_degrau_{k}", (-15, y, z1), (-3, y + 1, z1 + 2), "aco_escuro", grupo=g)
    if not porta_grupo:
        m.cubo(f"{g}_porta", (-16, y0 + 1, z1 - 0.7), (-2, y0 + 23, z1 - 0.2), "pintura", faces={"n": CLARO}, grupo=g)
        m.cubo(f"{g}_macaneta", (-5, y0 + 11, z1 - 0.2), (-3, y0 + 12, z1 + 0.5), "aco_escuro", grupo=g)


def cruz(m, g, y0, z0, z1):
    """A cruz vermelha no quadrado branco (a ambulância), a 0,3 px da chapa: nos dois lados e atrás (na parede da direita)."""
    so = {f: "nada" for f in "nslocb"}
    ym = y0 + ALTO / 2
    zm = (z0 + z1) / 2
    for ld, x, face in (("e", -MEIA - 0.8, "o"), ("d", MEIA + 0.8, "l")):
        f = dict(so)
        f[face] = "cor:D8D4C8+cruz:A82A22:10"
        m.cubo(f"{g}_{ld}", (x, ym - 7, zm - 7), (x, ym + 7, zm + 7), "nada", faces=f, grupo=g)
    f = dict(so)
    f["s"] = "cor:D8D4C8+cruz:A82A22:10"
    m.cubo(f"{g}_tras", (2, ym - 7, z1 + 0.3), (16, ym + 7, z1 + 0.3), "nada", faces=f, grupo=g)


def mastro(m, g, y0, z0, z1):
    """O mastro telescópico deitado no teto (nos dois berços) e as três antenas curtas de pé."""
    y1 = y0 + ALTO
    for k, z in enumerate((z0 + 10, z1 - 12)):
        m.cubo(f"{g}_berco_{k}", (6, y1, z), (12, y1 + 3, z + 2), "aco_escuro", grupo=g)
    m.cubo(f"{g}_tubo", (7.5, y1 + 3, z0 + 4), (10.5, y1 + 6, z1 - 4), "pintura", grupo=g)
    m.cubo(f"{g}_ponta", (8, y1 + 3.5, z0 + 1), (10, y1 + 5.5, z0 + 4), "aco", grupo=g)
    for k, (x, z, h) in enumerate(((-12, z0 + 6, 18), (-6, z0 + 30, 12), (-12, z1 - 10, 22))):
        m.cubo(f"{g}_antena_base_{k}", (x - 1, y1, z - 1), (x + 1, y1 + 2, z + 1), "aco_escuro", grupo=g)
        m.cubo(f"{g}_antena_{k}", (x - 0.5, y1 + 2, z - 0.5), (x + 0.5, y1 + 2 + h, z + 0.5), "aco_escuro", grupo=g)


def macas(m, g, y0, z0, z1):
    """As duas macas nos suportes da parede da esquerda (uma em cima da outra) e a da direita no chão, depois do armário, com o lençol; cada
    maca com 2 m (32 px: ⛑ 06/11/2026, o julgamento da 4C: eram 70 px, 4,4 m)."""
    for k, (x0, y, za) in enumerate(((-MEIA + 1, y0 + 6, z0 + 10), (-MEIA + 1, y0 + 15, z0 + 10), (MEIA - 11, y0 + 1, z0 + 20))):
        m.cubo(f"{g}_maca_{k}", (x0 + 0.5, y, za), (x0 + 9.5, y + 1, za + 32), "cor:4A5236", grupo=g)
        m.cubo(f"{g}_lencol_{k}", (x0 + 1.5, y + 1, za + 2), (x0 + 8.5, y + 1.5, za + 24), "cor:C8C6BC", grupo=g)
        if k < 2:
            for j, z in enumerate((za, za + 31)):
                m.cubo(f"{g}_suporte_{k}{j}", (x0, y - 1, z), (x0 + 10, y, z + 1), "aco_escuro", grupo=g)
    m.cubo(f"{g}_armario", (MEIA - 7, y0 + 1, z0 + 1), (MEIA - 1, y0 + 20, z0 + 14), CLARO, faces={"o": "cor:8A8A80"}, grupo=g)


def racks(m, g, y0, z0, z1):
    """Os racks dos rádios na parede da direita (os painéis escuros com os mostradores apagados) e a mesa com a cadeira."""
    for k, z in enumerate(range(z0 + 4, z1 - 20, 14)):
        m.cubo(f"{g}_rack_{k}", (MEIA - 8, y0 + 1, z), (MEIA - 1, y0 + 22, z + 12), "cor:3A3C38", faces={"o": "painel"}, grupo=g)
    m.cubo(f"{g}_mesa", (-MEIA + 1, y0 + 9, z0 + 6), (-MEIA + 9, y0 + 10, z0 + 40), "cor:5A5C54", grupo=g)
    for k, z in enumerate((z0 + 7, z0 + 38)):
        m.cubo(f"{g}_pe_mesa_{k}", (-MEIA + 7, y0 + 1, z), (-MEIA + 8, y0 + 9, z + 1), "aco_escuro", grupo=g)
    m.cubo(f"{g}_radio", (-MEIA + 2, y0 + 10, z0 + 10), (-MEIA + 8, y0 + 14, z0 + 20), "cor:3A3C38", faces={"l": "painel"}, grupo=g)
    m.cubo(f"{g}_cadeira", (-MEIA + 10, y0 + 1, z0 + 14), (-MEIA + 15, y0 + 6, z0 + 19), "cor:2E2E2C", grupo=g)
    m.cubo(f"{g}_cadeira_encosto", (-MEIA + 14, y0 + 6, z0 + 14), (-MEIA + 15, y0 + 12, z0 + 19), "cor:2E2E2C", grupo=g)


def portas(m, y0, z1):
    """A porta do shelter: a fechada, a aberta (a dobradiça na beira de fora, x -16: abre para o lado esquerdo) e a do chão (deitada atrás)."""
    g = "extra_shelter_porta"
    m.grupo(g, (0, 0, 0))
    m.cubo("shelter_porta", (-16, y0 + 1, z1 - 0.7), (-2, y0 + 23, z1 - 0.2), "pintura", faces={"n": CLARO}, grupo=g)
    m.cubo("shelter_macaneta", (-5, y0 + 11, z1 - 0.2), (-3, y0 + 12, z1 + 0.5), "aco_escuro", grupo=g)
    g = "extra_shelter_porta_aberta"
    m.grupo(g, (0, 0, 0))
    m.grupo("shelter_folha", (-16, y0, z1), pai=g, rotacao=(0, -120, 0))
    m.cubo("shelter_porta_aberta", (-16, y0 + 1, z1 - 0.7), (-2, y0 + 23, z1 - 0.2), "pintura", faces={"n": CLARO}, grupo="shelter_folha")
    m.cubo("shelter_macaneta_aberta", (-5, y0 + 11, z1 - 0.2), (-3, y0 + 12, z1 + 0.5), "aco_escuro", grupo="shelter_folha")
    g = "extra_shelter_porta_no_chao"
    m.grupo(g, (0, 0, 0))
    m.cubo("shelter_porta_chao", (-14, 0, L + 6), (8, 0.5, L + 20), "pintura", faces={"b": CLARO}, grupo=g)


def plataforma(m):
    """A plataforma de chapa em cima do chassi, as guardas baixas e os quatro travadores nos cantos do shelter."""
    gc.seg(m, "plataforma", (-cam.MEIO, 16, ZS0 - 3), (cam.MEIO, Y_PLATAFORMA, L - 2), "pintura", faces={"c": "chassi+listras:4A4A44"},
           passo=25)
    for k, (x, z) in enumerate(((-MEIA + 1, ZS0 + 1), (MEIA - 1, ZS0 + 1), (-MEIA + 1, ZS1 - 1), (MEIA - 1, ZS1 - 1))):
        m.cubo(f"travador_{k}", (x - 1, Y_PLATAFORMA, z - 1), (x + 1, Y_PLATAFORMA + 0.5, z + 1), "aco")


def modelo():
    m = gc.Modelo("caminhao_com_shelter", lado=512)
    m.amassa = False
    ctm.base_6x6(m)
    plataforma(m)
    # a caixa 1 px acima da plataforma: os cantos de baixo (0,5 px abaixo dela) em cima dos travadores (0,5 px)
    y0 = Y_PLATAFORMA + 1
    m.grupo("extra_shelter", (0, 0, 0))
    shelter(m, "extra_shelter", y0, ZS0, ZS1, escadinha=False)
    m.grupo("extra_shelter_cruz", (0, 0, 0))
    cruz(m, "extra_shelter_cruz", y0, ZS0, ZS1)
    m.grupo("extra_shelter_mastro", (0, 0, 0))
    mastro(m, "extra_shelter_mastro", y0, ZS0, ZS1)
    m.grupo("extra_shelter_macas", (0, 0, 0))
    macas(m, "extra_shelter_macas", y0, ZS0, ZS1)
    m.grupo("extra_shelter_racks", (0, 0, 0))
    racks(m, "extra_shelter_racks", y0, ZS0, ZS1)
    portas(m, y0, ZS1)
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b_f", g, "n", -L, ((-19, -7), (cam.FUNDO + 0.5, 10.5)), "38", mil.TINTA_AMARELA)
    gc.grupos_vazios(m, "porta_malas")
    ctm.fim_6x6(m)
    return m


META["notas"] = (
    "CAMINHÃO COM O SHELTER (a frente 4C): a cabine e o chassi do caminhão militar, a plataforma (o topo em y 21) de z -34 a 62 e o shelter de "
    "z -31 a 59 (38 x 27 px, oco; a porta atrás à esquerda, de x -16 a -2). Tudo do shelter é acessório (o lugar liga). Não amassa."
)
