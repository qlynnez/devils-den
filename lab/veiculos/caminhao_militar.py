# -*- coding: utf-8 -*-
"""O CAMINHÃO MILITAR (M4A4, 15/10/2026; o dono, 08/10/2026: "caminhões militares"; o plano dos militares, 1.2): o 6x6 de
tropa, de cabine avançada e carroceria com a LONA, 128 x 40 x 50 px (8,0 x 2,5 x 3,1 m; o comprimento x 0,9, como a frota).

- a CABINE avançada dos caminhões (lab/veiculos/_caminhao.py: a frente reta, a grade de tela, as portas, os bancos), na cor 1;
- o 6x6: o eixo da frente e o tandem de trás, todos de RODA SIMPLES e de tração (os diferenciais); o chassi alto;
- a CARROCERIA de tropa: o assoalho, as guardas de aço (na cor 1), a guarda de trás que cai (o porta_malas, presa embaixo), os
  dois BANCOS compridos de frente um para o outro e os ARCOS de tubo (cinco), que seguram a lona;
- os ACESSÓRIOS (o lugar sorteia: Pinturas.militar): a LONA inteira ("lona": os lados, o teto e a frente; atrás, enrolada em
  cima da abertura) ou a RASGADA ("lona_rasgada": a mesma, com os furos e a beira comida), no máximo uma, e sem as duas só
  sobram os arcos; os ESPELHOS e o QUEBRA-SOL da cabine; o NÚMERO PINTADO ("numero_a" nas guardas, "numero_b" no para-choque);
- AMASSA como os caminhões (a frente reta, os lados e o teto leve).

A camuflagem e a pintura lisa: _militar.camuflagem (a cabine e as guardas). Nada escrito, nenhuma insígnia.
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

L = 64
Z_CABINE = -36
EIXOS = [-50, 22, 42]
ZC0, ZC1 = -34, 63          # a carroceria
Y_ASSOALHO = 20
Y_GUARDA = 31
Y_ARCO = 46                 # o alto dos arcos (o topo da barra)
ARCOS = (-31, -8, 15, 38, 60)

META = {
    "tipo": "CAMINHAO_MILITAR",
    "categoria": "MILITAR",
    "comprimento": 128,
    "largura": 40,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[-1],
    "raio": 8,
    # a guarda de trás, presa embaixo, cai para trás (o sinal do caminhão aberto)
    "abertura": -1.5,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 10.0,
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"lona": 0.6, "lona_rasgada": 0.25, "espelhos": 0.7, "quebra_sol": 0.3, "numero_a": 0.35, "numero_b": 0.3},
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def lona(m, nome, material):
    """A lona (inteira ou rasgada): os lados por fora das guardas (meio px), o ombro e o teto por cima dos arcos, a frente
    contra a cabine e, atrás, enrolada em cima da abertura."""
    g = f"extra_{nome}"
    m.grupo(g, (0, 0, 0))
    z0, z1 = ZC0, ZC1
    for ld, x0, x1 in (("e", -cam.MEIO - 0.5, -cam.MEIO), ("d", cam.MEIO, cam.MEIO + 0.5)):
        gc.seg(m, f"{nome}_lado_{ld}", (x0, Y_GUARDA - 1, z0), (x1, Y_ARCO, z1), material, grupo=g, passo=25)
    # o ombro e o teto em cima da barra dos arcos (y 46: as faces de baixo não brigam com a de baixo da barra)
    for ld, x0, x1 in (("e", -cam.MEIO - 0.5, -cam.MEIO + 4), ("d", cam.MEIO - 4, cam.MEIO + 0.5)):
        gc.seg(m, f"{nome}_ombro_{ld}", (x0, Y_ARCO, z0), (x1, Y_ARCO + 1.5, z1), material, grupo=g, passo=25)
    gc.seg(m, f"{nome}_teto", (-cam.MEIO + 4, Y_ARCO, z0), (cam.MEIO - 4, Y_ARCO + 2, z1), material, grupo=g, passo=25)
    m.cubo(f"{nome}_frente", (-cam.MEIO, Y_GUARDA, z0 - 0.5), (cam.MEIO, Y_ARCO - 1, z0), material, grupo=g)
    m.cubo(f"{nome}_rolo", (-cam.MEIO + 1, Y_ARCO - 5, z1), (cam.MEIO - 1, Y_ARCO - 1, z1 + 3), material, grupo=g)


def carregado(m):
    """O CAMINHÃO DE TROPA CARREGADO (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `viaturas_carregadas`, MI 39): a
    chance 0 (o lugar liga, NaBase4C; os nomes depois dos de antes, "tropa_*"):
    - as MOCHILAS e os capacetes largados nos bancos ("tropa_mochilas");
    - a LONA ENROLADA nos lados ("tropa_lona_enrolada": o rolo amarrado em cima de cada lado, os arcos à mostra; sem a lona inteira);
    - a CARGA ESCORREGADA ("tropa_carga_caida", com a guarda de trás caída: as caixas e os galões escorregados até a ponta da carroceria e os
      que caíram no chão atrás)."""
    g = "extra_tropa_mochilas"
    m.grupo(g, (0, 0, 0))
    yb = Y_ASSOALHO + 7
    for k, (ld, z, cor) in enumerate((("e", -26, "56603A"), ("e", -2, "4E5A3C"), ("d", -16, "5C6440"), ("d", 22, "56603A"), ("e", 40, "4E5A3C"))):
        x0 = -cam.MEIO + 1 if ld == "e" else cam.MEIO - 6
        m.cubo(f"tropa_mochila_{k}", (x0, yb, z), (x0 + 5, yb + 6, z + 5), f"cor:{cor}", grupo=g)
        m.cubo(f"tropa_mochila_alca_{k}", (x0 + 1, yb + 6, z + 1), (x0 + 4, yb + 7, z + 2), "cor:2E2E2A", grupo=g)
    for k, (ld, z) in enumerate((("d", 4), ("e", 16))):
        x0 = -cam.MEIO + 1 if ld == "e" else cam.MEIO - 6
        m.cubo(f"tropa_capacete_{k}", (x0, yb, z), (x0 + 5, yb + 3, z + 5), "cor:4A5236", grupo=g)
    g = "extra_tropa_lona_enrolada"
    m.grupo(g, (0, 0, 0))
    for ld, x0, x1 in (("e", -cam.MEIO - 1.5, -cam.MEIO + 2.5), ("d", cam.MEIO - 2.5, cam.MEIO + 1.5)):
        # (o fundo do rolo 0,3 px acima do de baixo da barra do arco: as duas faces não dividem o plano)
        gc.seg(m, f"tropa_rolo_{ld}", (x0, Y_ARCO - 0.7, ZC0), (x1, Y_ARCO + 3, ZC1), "lona", grupo=g, passo=25)
        for k, z in enumerate((ZC0 + 8, 14, ZC1 - 10)):
            # (o alto no px inteiro: a altura do perfil é a do modelo, o CarrosTest)
            m.cubo(f"tropa_amarra_{ld}{k}", (x0 - 0.3, Y_ARCO - 1.3, z), (x1 + 0.3, Y_ARCO + 4, z + 1), "cor:2E2E2A", grupo=g)
    g = "extra_tropa_carga_caida"
    m.grupo(g, (0, 0, 0))
    for k, (x0, z0, w, h, cor) in enumerate(((-16, ZC1 - 14, 9, 7, "56603A"), (-4, ZC1 - 10, 8, 6, "4E5A3C"), (6, ZC1 - 16, 8, 9, "5C6440"))):
        m.cubo(f"tropa_caixa_{k}", (x0, Y_ASSOALHO + 2, z0), (x0 + w, Y_ASSOALHO + 2 + h, z0 + 8), f"cor:{cor}", grupo=g)
    m.cubo("tropa_galao_0", (-12, Y_ASSOALHO + 2, ZC1 - 4), (-7, Y_ASSOALHO + 11, ZC1 - 1), "pintura", grupo=g)
    # no chão atrás (a guarda caída deixa a carga escorregar): duas caixas e um galão deitado
    for k, (x0, z0, w, h, cor) in enumerate(((-13, L + 6, 9, 7, "56603A"), (2, L + 3, 8, 6, "4E5A3C"))):
        m.cubo(f"tropa_caixa_chao_{k}", (x0, 0, z0), (x0 + w, h, z0 + 8), f"cor:{cor}", grupo=g)
    m.cubo("tropa_galao_chao", (11, 0, L + 12), (16, 3, L + 21), "pintura", grupo=g)


def numeros(m):
    g = "extra_numero_a"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_a_e", g, "o", -cam.MEIO, ((Y_ASSOALHO + 3, Y_GUARDA - 2), (-24, -6)), "3107")
    mil.numero(m, "numero_a_d", g, "l", cam.MEIO, ((Y_ASSOALHO + 3, Y_GUARDA - 2), (-24, -6)), "3107")
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b_f", g, "n", -L, ((-19, -7), (cam.FUNDO + 0.5, 10.5)), "52", mil.TINTA_AMARELA)


def modelo():
    m = gc.Modelo("caminhao_militar", lado=512)
    m.abertura = META["abertura"]
    m.amassa = META["amassa"]
    m.pos_pintura = mil.camuflagem
    cam.cabine(m, L, Z_CABINE, EIXOS[0], grade="grade_aco")
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, 16, nome="longarina_tras")
    # --- a carroceria: as travessas, o assoalho de chapa, a cabeceira
    for k, z in enumerate(range(ZC0 + 2, ZC1 - 2, 12)):
        m.cubo(f"travessa_{k}", (-cam.MEIO + 1, 16, z), (cam.MEIO - 1, Y_ASSOALHO, z + 2), "chassi")
    gc.seg(m, "assoalho", (-cam.MEIO, Y_ASSOALHO, ZC0), (cam.MEIO, Y_ASSOALHO + 2, ZC1), "chassi", faces={"c": "interior"}, passo=25)
    m.cubo("cabeceira", (-cam.MEIO + 1, Y_ASSOALHO + 2, ZC0), (cam.MEIO - 1, Y_GUARDA, ZC0 + 1), "pintura", faces={"s": "interior"})
    # --- as guardas de aço (os lados), com os fueiros por fora
    for lado, sx, x, interno, zona in cam.lados():
        gc.seg(m, f"guarda_{lado}", (x, Y_ASSOALHO + 2, ZC0), (x + 1, Y_GUARDA, ZC1 - 1), "pintura", faces={interno: "interior"}, passo=25,
               zona=zona)
        # os dois bancos compridos (de frente um para o outro) e o encosto na guarda
        xb0, xb1 = (-cam.MEIO + 1, -cam.MEIO + 6) if lado == "e" else (cam.MEIO - 6, cam.MEIO - 1)
        gc.seg(m, f"banco_{lado}", (xb0, Y_ASSOALHO + 6, ZC0 + 2), (xb1, Y_ASSOALHO + 7, ZC1 - 4), "madeira_de_pallet", passo=25)
        for k, z in enumerate((ZC0 + 6, 14, ZC1 - 8)):
            m.cubo(f"pe_banco_{k}{lado}", (xb0 + 2, Y_ASSOALHO + 2, z), (xb0 + 3, Y_ASSOALHO + 6, z + 1), "aco_escuro")
    # --- os arcos de tubo (os pés por dentro das guardas e a barra de cima)
    for k, z in enumerate(ARCOS):
        for ld, x0 in (("e", -cam.MEIO + 1), ("d", cam.MEIO - 2)):
            m.cubo(f"arco_pe_{k}{ld}", (x0, Y_GUARDA, z), (x0 + 1, Y_ARCO - 1, z + 1), "aco_escuro")
        m.cubo(f"arco_alto_{k}", (-cam.MEIO + 1, Y_ARCO - 1, z), (cam.MEIO - 1, Y_ARCO, z + 1), "aco_escuro")
    # --- a guarda de trás (porta_malas), presa embaixo: cai para trás
    m.grupo("porta_malas", (0, Y_ASSOALHO + 2, ZC1))
    m.cubo("guarda_tras", (-cam.MEIO + 1, Y_ASSOALHO + 2, ZC1 - 1), (cam.MEIO - 1, Y_GUARDA, ZC1), "pintura", faces={"n": "interior"},
           grupo="porta_malas", zona="traseira")
    for ld, xa in (("e", -14), ("d", 12)):
        m.cubo(f"trinco_{ld}", (xa, Y_GUARDA - 4, ZC1), (xa + 2, Y_GUARDA - 2, ZC1 + 1), "aco_escuro", grupo="porta_malas", zona="traseira")
    # --- embaixo: o diesel, as baterias, o para-choque de trás (sem as faixas de alerta: a lanterna e a placa lisa)
    cam.tanque_diesel(m, -33, -18)
    cam.baterias(m, -33, -25)
    m.cubo("para_choque_t", (-cam.MEIO + 2, 6, L - 2), (cam.MEIO - 2, 11, L), "aco_escuro", zona="traseira")
    for ld, xa in (("e", -cam.MEIO + 3), ("d", cam.MEIO - 9)):
        m.cubo(f"lanterna_{ld}", (xa, 11, L - 1), (xa + 6, 14, L), "aco_escuro", faces={"s": "lanterna"}, zona="traseira")
        xs = -9 if ld == "e" else 7
        m.cubo(f"suporte_para_choque_{ld}", (xs, 11, L - 3), (xs + 2, 16, L - 1), "chassi")
    for ld, x0, x1 in (("e", -cam.MEIO + 1, -cam.MEIO + 7), ("d", cam.MEIO - 7, cam.MEIO - 1)):
        m.cubo(f"para_barro_{ld}", (x0, cam.FUNDO, EIXOS[-1] + cam.RAIO + 2), (x1, cam.Y_PISO, EIXOS[-1] + cam.RAIO + 3), "plastico")
    # --- os acessórios
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    lona(m, "lona", "lona")
    lona(m, "lona_rasgada", "lona_rasgada")
    numeros(m)
    carregado(m)
    cam.rodas(m, EIXOS, duplas=(), tracao={0, 1, 2})
    # as peças do _caminhao.py que dividiam a face de cima com o assoalho da cabine (y 17) e o para-barro com a travessa: um pixel
    # abaixo (a regra das faces que não se cobrem: o TrensTest procura os pares; os caminhões da rua não mudam)
    for c in m.cubos:
        if c["nome"].startswith(("degraus_fundo_", "para_barro_")) and c["ate"][1] >= cam.Y_PISO:
            c["ate"][1] = cam.Y_PISO - 1
        if c["nome"].startswith("caixa_de_roda_0"):
            # nem no alto do pneu (y 16)
            c["ate"][1] = cam.Y_PISO - 2
    return m


META["notas"] = (
    "CAMINHÃO MILITAR (M4A4): a cabine avançada do _caminhao.py (L 64, a parede de trás em z -36, o eixo da frente em -50) e a "
    "carroceria de tropa de z -34 a 63 (o assoalho em y 20..22, as guardas até 31, os arcos até 46). 6x6: os eixos -50, 22, 42, "
    "as rodas simples de raio 8, todos de tração. Abrem: as portas da cabine e a GUARDA DE TRÁS (porta_malas, presa embaixo: "
    "pivô (0, 22, 63), xRot -1,5). A lona (lona ou lona_rasgada, no máximo uma) sobe o alto a 48; sem ela, os arcos (46). Amassa: "
    "a frente reta (FRENTE_RETA), os lados (as portas, as guardas), o teto leve; a traseira (a guarda de trás) não "
    "(PERMITIDAS: a dos caminhões). Textura 512."
)
