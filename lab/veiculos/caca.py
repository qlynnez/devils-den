# -*- coding: utf-8 -*-
"""O CAÇA (M4A4, 15/10/2026; o dono, 08/10/2026: "aviões militares"; o plano dos militares, 1.2): o avião de combate leve,
monomotor, de asa média enflechada, sem marca nem modelo de verdade, numa peça só: 14,5 x 9,5 m (232 x 152 px).

A RÉGUA DOS 10 m (como o helicóptero: TipoDeCarro.raio): todo canto a no máximo 160 px da origem (no chão, no meio do avião);
o mais longe é o topo da deriva, a ~138 px. A colisão é a das CAIXAS explícitas (m.caixas; lab/tipos_java.py): a fuselagem com as
tomadas de ar, o nariz, as asas e os estabilizadores em fatias finas (dá para passar debaixo da asa), a deriva; o trem e o
canopi pelo acessório. A origem fica NO CHÃO (as rodas em y = 0): sem o trem, a Postura assenta o caça de barriga.

- a FUSELAGEM: o nariz em degraus até a ponta do radar, o casco com a lombada em cima, as TOMADAS DE AR dos lados (a boca escura),
  a tubeira atrás (o aço queimado do motor, sem fogo);
- as ASAS enflechadas (o bordo de ataque em fatias), os ESTABILIZADORES e a DERIVA (em degraus);
- os ACESSÓRIOS (o lugar sorteia: Pinturas.militar): o TREM de pouso ("trem": o do nariz e os dois principais, com as rodas; sem
  ele, o caça fica de barriga); o CANOPI fechado ("canopi") ou ABERTO ("canopi_aberto", levantado na dobradiça de trás), no
  máximo um (sem os dois, a cabine aberta, o assento à mostra); o TANQUE subalar no meio da barriga ("tanque", só com o trem);
  e o NÚMERO PINTADO ("numero_a" na deriva, "numero_b" no nariz);
- NÃO AMASSA (o estrago fica no acessório: o trem quebrado é o caça de barriga; o destroço no chão é das cenas das próximas
  etapas). Nenhuma arma pendurada, nenhum míssil.

A camuflagem e a pintura lisa: _militar.camuflagem (o cinza-azulado em dois tons). Nada escrito, nenhuma insígnia.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402

Y_ASA0, Y_ASA1 = 30, 33
X_RAIZ, X_PONTA = 12, 76
Z_BORDO_RAIZ, Z_BORDO_PONTA = -30, 26
Z_FUGA = 40

META = {
    "tipo": "CACA",
    "categoria": "MILITAR",
    "caixas": True,
    "eixoFrente": 0,
    "eixoTras": 0,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 9.0,
    "amassa": False,
    "fundoSemRodas": 0,
    "extras": {"trem": 0.7, "canopi": 0.6, "canopi_aberto": 0.2, "tanque": 0.25, "numero_a": 0.35, "numero_b": 0.25,
               # a decoração parte 3, a frente 2C (30/10/2026): o caça em manutenção (chance 0: quem liga é o lugar, mods/carros NaBase); os
               # nomes vêm depois de "trem" (o bit é a ordem alfabética: os de antes não andam)
               "trem_calcos": 0, "trem_macaco": 0, "tubeira_aberta": 0, "vedacao_do_canopi": 0, "vedacoes": 0, "via_escada": 0},
    # o que é só desenho (a escada encostada, os macacos, as fitas): a colisão continua a das caixas
    "perfilExtras": {"trem_calcos": [-90, 20, 3], "trem_macaco": [-80, 20, 26], "tubeira_aberta": [60, 100, 44], "vedacao_do_canopi": [-80, -57, 50],
                     "vedacoes": [-60, 112, 42], "via_escada": [-80, -60, 47]},
    "cores": [[mil.CINZA_AZULADO, 60], [mil.CINZA, 25], [mil.OLIVA, 15]],
    "notas": "",
}


def bordo(x, raiz, ponta):
    """O z do bordo (de ataque) na envergadura x (a reta da raiz à ponta)."""
    return raiz + (x - X_RAIZ) * (ponta - raiz) / (X_PONTA - X_RAIZ)


def fuselagem(m):
    gc.seg(m, "casco", (-12, 24, -60), (12, 44, 96), "pintura", faces={"b": "chassi"}, passo=40)
    gc.seg(m, "lombada", (-9, 44, -58), (9, 47, 90), "pintura", passo=40)
    gc.seg(m, "barriga", (-9, 21, -56), (9, 24, 92), "pintura", passo=40)
    m.cubo("nariz_a", (-10, 26, -80), (10, 42, -60), "pintura")
    m.cubo("nariz_b", (-8, 28, -96), (8, 40, -80), "pintura")
    m.cubo("nariz_c", (-5, 30, -110), (5, 37, -96), "pintura")
    m.cubo("radar", (-2, 32, -120), (2, 35, -110), "aco_escuro")
    # a cabine aberta (o assento e o painel, vistos sem o canopi)
    m.cubo("assento", (-4, 42, -66), (4, 48, -62), "banco")
    m.cubo("painel_caca", (-5, 42, -79), (5, 44, -76), "interior")
    # as tomadas de ar (a boca escura na frente)
    for ld, x0, x1 in (("e", -18, -12), ("d", 12, 18)):
        m.cubo(f"tomada_{ld}", (x0, 26, -56), (x1, 40, -10), "pintura", faces={"n": "escape"})
    # a tubeira: o anel de aço e o fundo escuro
    m.cubo("tubeira", (-8, 26, 96), (8, 42, 110), "aco_escuro", faces={"s": "escape", "n": "nada"})


def asas(m):
    """As asas em fatias de 8 px de envergadura (o bordo de ataque enflechado, o de fuga reto) e os estabilizadores."""
    for ld, sx in (("e", -1), ("d", 1)):
        for i, x in enumerate(range(X_RAIZ, X_PONTA, 8)):
            z0 = round(bordo(x + 4, Z_BORDO_RAIZ, Z_BORDO_PONTA))
            xa, xb = (x, x + 8) if sx > 0 else (-x - 8, -x)
            # a face da raiz (dentro da tomada de ar e do casco) não pinta
            raiz = {("o" if sx > 0 else "l"): "nada"} if i == 0 else None
            m.cubo(f"asa_{i}{ld}", (xa, Y_ASA0, z0), (xb, Y_ASA1, Z_FUGA), "pintura", faces=raiz)
            # as fatias recortam a pintura da asa inteira (a tinta, o desbote e a ferrugem correm sem emenda: gera_carros.seg)
            m.cubos[-1]["fonte"] = {"nome": f"asa_{ld}", "de": [min(sx * X_RAIZ, sx * X_PONTA), Y_ASA0, Z_BORDO_RAIZ],
                                    "ate": [max(sx * X_RAIZ, sx * X_PONTA), Y_ASA1, Z_FUGA]}
        for i, x in enumerate(range(X_RAIZ, 44, 8)):
            z0 = round(84 + (x + 4 - X_RAIZ) * 0.5)
            xa, xb = (x, x + 8) if sx > 0 else (-x - 8, -x)
            m.cubo(f"estabilizador_{i}{ld}", (xa, 34, z0), (xb, 36, 108), "pintura")
            m.cubos[-1]["fonte"] = {"nome": f"estabilizador_{ld}", "de": [min(sx * X_RAIZ, sx * 44), 34, 84], "ate": [max(sx * X_RAIZ, sx * 44), 36, 108]}
    # a deriva em degraus (o bordo de ataque enflechado para trás, a ponta arredondada)
    for i, (y0, y1, z0, z1) in enumerate(((47, 55, 66, 112), (55, 63, 74, 111), (63, 71, 82, 110), (71, 79, 90, 109), (79, 86, 98, 108))):
        m.cubo(f"deriva_{i}", (-1.5, y0, z0), (1.5, y1, z1), "pintura")
        m.cubos[-1]["fonte"] = {"nome": "deriva", "de": [-1.5, 47, 66], "ate": [1.5, 86, 112]}


def trem(m):
    g = "extra_trem"
    m.grupo(g, (0, 0, 0))
    m.cubo("perna_nariz", (-1, 7, -78), (1, 26, -76), "aco", grupo=g)
    m.cubo("roda_nariz", (-2, 0, -81), (2, 7, -74), "pneu", faces={"l": "roda", "o": "roda"}, grupo=g)
    for ld, x0 in (("e", -16), ("d", 14)):
        m.cubo(f"perna_{ld}", (x0, 9, 6), (x0 + 2, Y_ASA0, 8), "aco", grupo=g)
        xr = x0 - 2 if ld == "e" else x0 + 1
        m.cubo(f"roda_{ld}", (xr, 0, 2), (xr + 3, 10, 12), "pneu", faces={"l": "roda", "o": "roda"}, grupo=g)
        xp = x0 + 2 if ld == "e" else x0 - 1
        m.cubo(f"porta_trem_{ld}", (xp, 12, 0), (xp + 1, Y_ASA0, 14), "pintura", grupo=g)


def canopi(m):
    """O canopi fechado (o vidro em dois degraus, a moldura) e o aberto, levantado na dobradiça de trás."""
    for nome, rot in (("canopi", None), ("canopi_aberto", (33, 0, 0))):
        g = f"extra_{nome}"
        m.grupo(g, (0, 49, -58), rotacao=rot)
        m.cubo(f"{nome}_vidro_frente", (-6, 42.5, -80), (6, 47, -74), "vidro", grupo=g)
        m.cubo(f"{nome}_vidro_bolha", (-6, 42.5, -74), (6, 49, -58), "vidro", grupo=g)
        m.cubo(f"{nome}_arco", (-6.5, 47, -74.5), (6.5, 49.5, -73.5), "pintura", grupo=g)


def tanque(m):
    g = "extra_tanque"
    m.grupo(g, (0, 0, 0))
    mil.cilindro_em_z(m, "tanque", 0, 16, 5, -30, 16, "pintura", grupo=g)
    m.cubo("tanque_ponta", (-2, 14, -36), (2, 18, -30), "pintura", grupo=g)


def numeros(m):
    g = "extra_numero_a"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_a_e", g, "o", -1.5, ((57, 69), (90, 106)), "4021")
    mil.numero(m, "numero_a_d", g, "l", 1.5, ((57, 69), (90, 106)), "4021")
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b_e", g, "o", -8, ((30, 38), (-94, -82)), "12", mil.TINTA_AMARELA)
    mil.numero(m, "numero_b_d", g, "l", 8, ((30, 38), (-94, -82)), "12", mil.TINTA_AMARELA)


def manutencao(m):
    """O CAÇA EM MANUTENÇÃO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.3, `caca_em_manutencao`, MI 24): os acessórios
    de solo, cada um sorteado pelo lugar (nunca o mesmo kit; mods/carros NaBase): os CALÇOS amarelos nas três rodas (o desenho compartilhado
    do lab/veiculos/_patio.py, que o `calco_de_roda` da 4C usa), os três MACACOS TRIPÉ debaixo do nariz e das asas, com a cabeça encostada
    na barriga e no intradorso (o desenho do `macaco_de_aviao` da 4A; a origem do caça fica no chão: o MilitaresTest), a TUBEIRA ABERTA (sem a turbina: as tampas do
    compartimento do motor levantadas e o vão escuro), as VEDAÇÕES vermelhas nas tomadas de ar e na tubeira com as fitas penduradas (pano
    liso, sem letra), a VEDAÇÃO DO CANOPI (a lona cinza amarrada sobre o vidro) e a ESCADA de embarque amarela encostada na cabine."""
    import _patio as pt
    g = "extra_trem_calcos"
    m.grupo(g, (0, 0, 0))
    pt.par_de_calcos(m, "calcos_nariz", 0, -77.5, 3.5, grupo=g)
    for ld, x in (("e", -16.5), ("d", 16.5)):
        pt.par_de_calcos(m, f"calcos_{ld}", x, 7, 5, grupo=g)
    g = "extra_trem_macaco"
    m.grupo(g, (0, 0, 0))
    pt.macaco_tripe(m, "macaco_nariz", 0, -68, 26, pai=g)
    for ld, x in (("e", -40), ("d", 40)):
        pt.macaco_tripe(m, f"macaco_{ld}", x, 18, Y_ASA0, pai=g)
    g = "extra_tubeira_aberta"
    m.grupo(g, (0, 0, 0))
    for ld, sx in (("e", -1), ("d", 1)):
        x = sx * 12.3
        # o vão escuro do compartimento (o motor tirado) e a tampa levantada na dobradiça de cima
        m.cubo(f"vao_motor_{ld}", (x, 27, 70), (x, 42, 96), "interior", grupo=g)
        gt = f"tampa_motor_{ld}"
        m.grupo(gt, (sx * 12, 44, 70), pai=g, rotacao=(0, 0, sx * -110))
        m.cubo(f"tampa_{ld}", (min(sx * 12, sx * 12.8), 28, 70), (max(sx * 12, sx * 12.8), 44, 96), "pintura", grupo=gt)
    m.cubo("tubeira_vazia", (-7.7, 26.5, 110.3), (7.7, 41.5, 110.3), "interior", grupo=g)
    g = "extra_vedacoes"
    m.grupo(g, (0, 0, 0))
    vermelho = "tecido:A8302A"
    for ld, x0, x1 in (("e", -18, -12), ("d", 12, 18)):
        m.cubo(f"vedacao_tomada_{ld}", (x0 + 0.3, 26.3, -56.4), (x1 - 0.3, 39.7, -56.4), vermelho, grupo=g)
        m.cubo(f"fita_tomada_{ld}", ((x0 + x1) / 2 - 0.5, 14, -56.6), ((x0 + x1) / 2 + 0.5, 27, -56.6), vermelho, grupo=g)
    m.cubo("vedacao_tubeira", (-7.5, 26.5, 110.5), (7.5, 41.5, 110.5), vermelho, grupo=g)
    m.cubo("fita_tubeira", (-0.5, 12, 110.7), (0.5, 27, 110.7), vermelho, grupo=g)
    g = "extra_vedacao_do_canopi"
    m.grupo(g, (0, 0, 0))
    m.cubo("lona_canopi", (-6.8, 42.3, -80.8), (6.8, 49.8, -57.2), "lona", grupo=g)
    for k, z in enumerate((-75, -64)):
        m.cubo(f"cinta_canopi{k}", (-7.1, 41, z), (7.1, 50.1, z + 1), "tecido:2E2C2A", grupo=g)
    # a escada amarela encostada do lado esquerdo da cabine: o pé no chão, o alto no bordo da cabine (girada em Z: o pé longe do casco)
    g = "extra_via_escada"
    m.grupo(g, (0, 0, 0))
    ge = "escada_encostada"
    m.grupo(ge, (-27, 0, -70), pai=g, rotacao=(0, 0, -21))
    for k, z in enumerate((-72, -67)):
        m.cubo(f"escada_banzo{k}", (-27.5, 0, z), (-26.5, 50, z + 1), pt.AMARELO_DE_PATIO, grupo=ge)
    for k in range(6):
        y = 6 + k * 8
        m.cubo(f"escada_degrau{k}", (-27.5, y, -71), (-26.5, y + 1, -67), "aco", grupo=ge)
    m.cubo("escada_ganchos", (-27.4, 49, -73), (-25.5, 51, -65), "aco", grupo=ge)


def caixas(m):
    m.caixas = []
    mil.caixa(m, (-12, 21, -60), (12, 47, 110))
    mil.caixa(m, (-18, 26, -56), (18, 40, -10))
    mil.caixa(m, (-10, 26, -80), (10, 42, -60))
    mil.caixa(m, (-8, 28, -96), (8, 40, -80))
    mil.caixa(m, (-5, 29, -120), (5, 38, -96))
    for sx in (-1, 1):
        for x in range(X_RAIZ, X_PONTA, 16):
            z0 = round(bordo(x + 8, Z_BORDO_RAIZ, Z_BORDO_PONTA))
            xa, xb = (x, x + 16) if sx > 0 else (-x - 16, -x)
            mil.caixa(m, (xa, 27, z0), (xb, 36, Z_FUGA))
        xa, xb = (12, 44) if sx > 0 else (-44, -12)
        mil.caixa(m, (xa, 30, 88), (xb, 39, 108))
    mil.caixa(m, (-4.5, 47, 74), (4.5, 86, 112))
    mil.caixa(m, (-6, 40, -80), (6, 49, -58), "canopi")
    mil.caixa(m, (-4.5, 0, -82), (4.5, 26, -73), "trem")
    mil.caixa(m, (-20, 0, 2), (-11, 30, 12), "trem")
    mil.caixa(m, (11, 0, 2), (20, 30, 12), "trem")


def modelo():
    m = gc.Modelo("caca", lado=512)
    m.amassa = META["amassa"]
    m.pos_pintura = mil.camuflagem
    fuselagem(m)
    asas(m)
    trem(m)
    canopi(m)
    tanque(m)
    numeros(m)
    manutencao(m)
    caixas(m)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


META["notas"] = (
    "CAÇA (M4A4): a origem no chão (as rodas em y 0), no meio do avião; o nariz em z -120, a tubeira em z 110; as asas em y "
    "30..33, a envergadura ±76; a deriva até y 86. Nada abre (portas 0). O trem, o canopi (fechado ou aberto), o tanque e os "
    "números são acessórios; a colisão: as caixas (m.caixas). Não amassa."
)
