# -*- coding: utf-8 -*-
"""O CAMINHÃO-TANQUE MILITAR (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `caminhao_tanque_militar`, MI 36): o 6 x 6
de combustível das bases, o mesmo chassi e a mesma cabine do caminhão militar (caminhao_militar.py: L 64, a cabine em z -36, os eixos -50, 22 e
42, a camuflagem), com o TANQUE elíptico no lugar da carroceria. Proposta do agente.

- o TANQUE de seção elíptica (34 x 24 px: 2,1 x 1,5 m) de z -32 a 50, deitado nos três berços, com o passadiço de grade em cima, as duas
  BOCAS de visita (o aro e o furo escuro) e as tampas ("tampas": fechadas; "tampas_abertas": as duas em pé, abertas para trás), a PLACA
  LARANJA com os números de risco (o número pintado vale) atrás e dos lados;
- atrás do tanque, o ARMÁRIO da bomba e o CARRETEL com a mangueira preta enrolada (o "de pé com a mangueira enrolada"); com a "mangueira_puxada",
  o carretel quase vazio e a mangueira descendo até o chão e correndo 3,5 blocos para trás (até o caça da linha de voo: o lugar põe o caça
  ali; a mangueira é só desenho, "semPerfil", e passa da caixa: o "desenho" do META);
- os acessórios de sempre dos militares: os espelhos, o quebra-sol e o número pintado ("numero_a" no armário, "numero_b" no para-choque).
O avariado e o destruído são os graus de hoje (Militares.montar: a ferrugem, o vidro, as rodas, o queimado). Amassa não (nesta onda).
"""
import math
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402
import _militar as mil  # noqa: E402

L = 64
Z_CABINE = -36
EIXOS = [-50, 22, 42]
# o tanque: o meio (y), as meias medidas e o comprido
Y_TANQUE = 30
MEIA_LARGURA = 17
MEIA_ALTURA = 12
ZT0, ZT1 = -32, 44
FATIAS = 8

META = {
    "tipo": "CAMINHAO_TANQUE_MILITAR",
    "categoria": "MILITAR",
    "comprimento": 128,
    "largura": 40,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[-1],
    "raio": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 12.0,
    "amassa": False,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.7, "mangueira_puxada": 0.0, "numero_a": 0.35, "numero_b": 0.3, "quebra_sol": 0.3, "tampas": 0.0,
               "tampas_abertas": 0.0},
    "semPerfil": ["mangueira_puxada"],
    "desenho": 140,
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def base_6x6(m, rodas=True):
    """A cabine, o chassi, o diesel, as baterias, o para-choque de trás e as rodas do caminhão militar (o desenho do caminhao_militar.py,
    sem a carroceria): para o tanque e para o shelter."""
    m.pos_pintura = mil.camuflagem
    cam.cabine(m, L, Z_CABINE, EIXOS[0], grade="grade_aco")
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, 16, nome="longarina_tras")
    cam.tanque_diesel(m, -33, -18)
    cam.baterias(m, -33, -25)
    m.cubo("para_choque_t", (-cam.MEIO + 2, 6, L - 2), (cam.MEIO - 2, 11, L), "aco_escuro")
    for ld, xa in (("e", -cam.MEIO + 3), ("d", cam.MEIO - 9)):
        m.cubo(f"lanterna_{ld}", (xa, 11, L - 1), (xa + 6, 14, L), "aco_escuro", faces={"s": "lanterna"})
        xs = -9 if ld == "e" else 7
        m.cubo(f"suporte_para_choque_{ld}", (xs, 11, L - 3), (xs + 2, 16, L - 1), "chassi")
    for ld, x0, x1 in (("e", -cam.MEIO + 1, -cam.MEIO + 7), ("d", cam.MEIO - 7, cam.MEIO - 1)):
        m.cubo(f"para_barro_{ld}", (x0, cam.FUNDO, EIXOS[-1] + cam.RAIO + 2), (x1, cam.Y_PISO - 1, EIXOS[-1] + cam.RAIO + 3), "plastico")
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)


def fim_6x6(m):
    """As rodas (depois dos painéis: o corte dos arcos) e os ajustes do caminhão militar (as faces que não se cobrem)."""
    cam.rodas(m, EIXOS, duplas=(), tracao={0, 1, 2})
    for c in m.cubos:
        if c["nome"].startswith(("degraus_fundo_", "para_barro_")) and c["ate"][1] >= cam.Y_PISO:
            c["ate"][1] = cam.Y_PISO - 1
        if c["nome"].startswith("caixa_de_roda_0"):
            c["ate"][1] = cam.Y_PISO - 2


def meia_largura(y):
    """A meia largura do tanque na altura y (a elipse)."""
    dy = (y - Y_TANQUE) / MEIA_ALTURA
    return MEIA_LARGURA * math.sqrt(max(0.0, 1 - dy * dy))


def tanque(m):
    passo = 2 * MEIA_ALTURA / FATIAS
    for i in range(FATIAS):
        y0 = Y_TANQUE - MEIA_ALTURA + i * passo
        y1 = y0 + passo
        # a meia largura da fatia: a da linha mais larga dela (a de perto do meio), arredondada a meio px
        ym = y1 if y1 <= Y_TANQUE else (y0 if y0 >= Y_TANQUE else Y_TANQUE)
        hw = max(3.0, round(meia_largura(ym) * 2) / 2)
        faces = {}
        if i > 0:
            faces["b"] = "nada"
        if i < FATIAS - 1:
            faces["c"] = "nada"
        gc.seg(m, f"tanque_{i}", (-hw, y0, ZT0), (hw, y1, ZT1), "pintura", faces, passo=28)
    # os berços
    for k, z in enumerate((-27, 2, 38)):
        # o berço 1 px mais largo que a fatia de baixo do tanque (x 11): a sela, sem face no plano dela
        m.cubo(f"berco_{k}", (-12, 16, z), (12, Y_TANQUE - MEIA_ALTURA + 0.5, z + 3), "chassi")
    yt = Y_TANQUE + MEIA_ALTURA
    # o passadiço e o corrimão baixo
    # (interrompido nas bocas de visita: elas ficam no teto do tanque, sem face no plano dele)
    for k, (za, zb) in enumerate(((ZT0 + 4, -12), (-4, 24), (32, ZT1 - 4))):
        gc.seg(m, f"passadico_{k}", (-4, yt, za), (4, yt + 0.5, zb), "grade_aco", passo=28)
    # as bocas de visita: o aro e o furo escuro
    for k, z in enumerate((-12, 24)):
        # o aro (quatro lados) e, 0,5 px abaixo da borda dele, o furo escuro
        for j, (a, b, c, d) in enumerate(((-4, -2.5, z, z + 8), (2.5, 4, z, z + 8), (-2.5, 2.5, z, z + 1.5), (-2.5, 2.5, z + 6.5, z + 8))):
            m.cubo(f"boca_aro_{k}{j}", (a, yt, c), (b, yt + 1.5, d), "aco")
        m.cubo(f"boca_furo_{k}", (-2.5, yt, z + 1.5), (2.5, yt + 1, z + 6.5), "cor:1A1A1A")
    # a PLACA LARANJA dos números de risco (o número pintado vale): nos lados, na faixa do tanque de largura inteira (y 27 a 33), só o número
    # do produto; atrás, no armário, os dois (o do risco em cima). A placa é um plano a 0,3 px da face; os números, mais 0,3 px para fora
    for ld, x, face in (("e", -MEIA_LARGURA, "o"), ("d", MEIA_LARGURA, "l")):
        sinal = -1 if face == "o" else 1
        so = {f: "nada" for f in "nslocb"}
        so[face] = "cor:D8782E"
        m.cubo(f"placa_risco_{ld}", (x + sinal * 0.3, 27.2, 4), (x + sinal * 0.3, 32.8, 20), "nada", faces=so)
        mil.numero(m, f"risco_{ld}", "carro", face, x + sinal * 0.3, ((27.5, 32.5), (4.5, 19.5)), "1863", "2A2A2A")


def tampas(m):
    yt = Y_TANQUE + MEIA_ALTURA
    g = "extra_tampas"
    m.grupo(g, (0, 0, 0))
    for k, z in enumerate((-12, 24)):
        m.cubo(f"tampa_{k}", (-3.5, yt + 1.5, z + 0.5), (3.5, yt + 2.5, z + 7.5), "aco", grupo=g)
    # as abertas EM PÉ na dobradiça de trás (o cubo de pé, sem giro: a medida da altura e o perfil saem do próprio cubo; ⛑ 06/11/2026, o
    # CarrosTest: a girada ficava fora da medida e o perfil dela era à mão)
    g = "extra_tampas_abertas"
    m.grupo(g, (0, 0, 0))
    for k, z in enumerate((-12, 24)):
        m.cubo(f"tampa_aberta_{k}", (-3.5, yt + 1.5, z + 7.5), (3.5, yt + 9, z + 8.5), "aco", grupo=g)


def armario_e_carretel(m):
    """Atrás do tanque: o armário da bomba (de z 45 a 53, com a placa de risco atrás) e o carretel com a mangueira preta enrolada na ponta do
    chassi (de z 54 a 63)."""
    m.cubo("armario", (-cam.MEIO + 1, 16, ZT1 + 1), (cam.MEIO - 1, 40, ZT1 + 9), "pintura")
    m.cubo("armario_porta", (-cam.MEIO + 3, 18, ZT1 + 9), (-2, 29, ZT1 + 9.5), "aco_escuro")
    so = {f: "nada" for f in "nslocb"}
    so["s"] = "cor:D8782E"
    zp = ZT1 + 9.3
    m.cubo("placa_risco_tras", (-8, 29.5, zp), (8, 39.5, zp), "nada", faces=so)
    mil.numero(m, "risco_tras_cima", "carro", "s", zp, ((-8, 8), (34.5, 39.5)), "30", "2A2A2A")
    mil.numero(m, "risco_tras_baixo", "carro", "s", zp, ((-8, 8), (29.5, 34.5)), "1863", "2A2A2A")
    # o eixo passa 0,5 px dos discos (a ponta à vista: nenhuma face no plano do disco)
    m.cubo("carretel_eixo", (-13.5, 22, 58), (13.5, 24, 60), "aco_escuro")
    for k, x0 in enumerate((-13, 11)):
        m.cubo(f"carretel_disco_{k}", (x0, 16, 54), (x0 + 2, 29, 63), "pintura")
    m.cubo("carretel_rolo", (-11, 16.5, 54.5), (11, 28.5, 62.5), "rolo_borracha")
    g = "extra_mangueira_puxada"
    m.grupo(g, (0, 0, 0))
    # a mangueira: do pé do carretel, por trás do para-choque, até o chão, e deitada no chão para trás, 56 px
    m.cubo("mangueira_desce", (-1, 0, 64), (1, 17, 66), "cor:2A2A2A", grupo=g)
    gc.seg(m, "mangueira_chao", (-1, 0, 66), (1, 1.5, 120), "cor:2A2A2A", grupo=g, passo=24)
    m.cubo("mangueira_bico", (-1.5, 0, 120), (1.5, 2.5, 124), "aco", grupo=g)


def numeros(m):
    g = "extra_numero_a"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_a_e", g, "o", -cam.MEIO + 1, ((22, 32), (ZT1 + 1.5, ZT1 + 8.5)), "64")
    mil.numero(m, "numero_a_d", g, "l", cam.MEIO - 1, ((22, 32), (ZT1 + 1.5, ZT1 + 8.5)), "64")
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b_f", g, "n", -L, ((-19, -7), (cam.FUNDO + 0.5, 10.5)), "71", mil.TINTA_AMARELA)


def modelo():
    m = gc.Modelo("caminhao_tanque_militar", lado=512)
    m.amassa = False
    base_6x6(m)
    tanque(m)
    tampas(m)
    armario_e_carretel(m)
    numeros(m)
    gc.grupos_vazios(m, "porta_malas")
    fim_6x6(m)
    return m


META["notas"] = (
    "CAMINHÃO-TANQUE MILITAR (a frente 4C): a cabine e o chassi do caminhão militar, o tanque elíptico de z -32 a 44 (o meio em y 30, 34 x 24), "
    "o armário de 45 a 53 e o carretel de 54 a 63; a mangueira puxada corre no chão até z 124 (só desenho). Não amassa."
)
