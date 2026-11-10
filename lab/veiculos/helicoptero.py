# -*- coding: utf-8 -*-
"""O HELICÓPTERO MILITAR (M4A4, 15/10/2026; o dono, 08/10/2026: "helicópteros"; o plano dos militares, 1.2): o utilitário
médio de rotor de duas pás, sem marca nem modelo de verdade, numa peça só: a cabine de 12,7 m com a cauda, o rotor de 14 m.

A RÉGUA DOS 10 m (a das seções de avião, TipoDeCarro.raio): todo canto de cubo e de caixa a no máximo 160 px da origem (o meio
do veículo no chão, com o mastro 1 m à frente dela): o rotor de 7 m de raio cabe (o canto mais longe a ~142 px), e o ALCANCE do
enum continua 11. A colisão é a das CAIXAS explícitas (como a das seções de avião: o perfil dos carros faria um bloco maciço
da largura do rotor), tiradas daqui (m.caixas) pelo lab/tipos_java.py; o rotor não tem caixa (só desenho: dá para passar
debaixo das pás). Ao contrário da seção de avião, a origem fica NO CHÃO (os esquis em y = 0): a Postura assenta o helicóptero
como os carros (o de lado deita na lateral da cabine).

- a CABINE: o nariz em degraus com o vidro grande do piloto (o para-brisa, os lados de vidro, o painel e os dois bancos), o corpo
  de carga com as PORTAS DE CORRER dos dois lados (porta_esquerda e porta_direita: correm para trás, TipoDeCarro.corre; atrás
  delas, o escuro de dentro), a carenagem do motor em cima, o escape, o mastro e o cubo do rotor;
- os ESQUIS de tubo (os dois pés, as travessas, a ponta de cima na frente);
- os ACESSÓRIOS (o lugar sorteia: Pinturas.militar): o ROTOR inteiro ("rotor") ou TORTO ("rotor_torto": as duas pás caídas, uma
  mais que a outra), no máximo um, e sem os dois, arrancado; a CAUDA inteira ("cauda": o cone, a deriva, os estabilizadores e o
  rotor de cauda) ou PARTIDA ("cauda_partida": o toco rasgado), no máximo uma; e o NÚMERO PINTADO ("numero_a" atrás da cabine,
  "numero_b" no cone da cauda, só com a cauda inteira);
- NÃO AMASSA (a chapa fina do helicóptero mostra o estrago nas peças: o rotor torto, a cauda partida).

A camuflagem e a pintura lisa: _militar.camuflagem. Nada escrito, nenhuma insígnia.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import amassados  # noqa: E402
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402

MEIO = 16           # a meia largura da cabine
Y_PISO = 10
Y_ALTO = 38         # o alto da cabine (o teto em cima, até 40)
Z_MASTRO = -16
Y_CUBO = 56         # o cubo do rotor (de 56 a 59)
R_ROTOR = 112       # o raio do rotor (7 m)
Z_PORTA0, Z_PORTA1 = -40, -14
CORRE = 26          # o quanto a porta corre para trás

META = {
    "tipo": "HELICOPTERO",
    "categoria": "MILITAR",
    "caixas": True,
    "eixoFrente": 0,
    "eixoTras": 0,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "corre": CORRE,
    "massa": 5.0,
    "amassa": False,
    "fundoSemRodas": 0,
    "extras": {"rotor": 0.7, "rotor_torto": 0.2, "cauda": 0.8, "cauda_partida": 0.15, "numero_a": 0.3, "numero_b": 0.3},
    # a frente 4C (05/11/2026): socorro_*, travas_*, tropa_bancos com a chance 0 (o lugar liga: NaBase4C)
    "cores": [[mil.OLIVA, 70], [mil.CINZA_AZULADO, 20], [mil.AREIA, 10]],
    "notas": "",
}


def nariz(m):
    """O nariz em degraus, o vidro do piloto (de frente e dos lados), o painel e os bancos."""
    m.cubo("nariz_a", (-15, 12, -72), (15, 30, -60), "pintura", faces={"b": "chassi"})
    m.cubo("nariz_b", (-13, 13, -82), (13, 30, -72), "pintura", faces={"b": "chassi"})
    m.cubo("nariz_c", (-10, 15, -88), (10, 26, -82), "pintura", faces={"b": "chassi"})
    m.cubo("teto_piloto", (-15, Y_ALTO, -72), (15, Y_ALTO + 2, -60), "pintura", faces={"b": "interior"})
    for ld, x0 in (("e", -15), ("d", 14)):
        m.cubo(f"coluna_piloto_{ld}", (x0, 30, -72), (x0 + 1, Y_ALTO, -71), "pintura")
    m.cubo("para_brisa", (-14, 30, -71.5), (14, Y_ALTO, -71.5), "vidro")
    m.cubo("vidro_piloto_e", (-14.5, 30, -71), (-14.5, Y_ALTO, -60), "vidro")
    m.cubo("vidro_piloto_d", (14.5, 30, -71), (14.5, Y_ALTO, -60), "vidro")
    # o vidro do queixo: em cima do degrau do meio, deitado
    m.cubo("vidro_queixo", (-12, 30.5, -81), (12, 30.5, -73), "vidro")
    m.cubo("painel", (-13, 30, -71), (13, 32, -68), "interior")
    for ld, x0 in (("e", -12), ("d", 3)):
        m.cubo(f"banco_piloto_{ld}", (x0, 30, -63), (x0 + 9, 36, -61), "banco")


def cabine(m):
    """O corpo da cabine (em três pedaços: o da frente, o das portas, com o escuro de dentro nos lados, e o de trás), o teto,
    as portas de correr, a carenagem do motor, o escape, o mastro e o cubo."""
    m.cubo("cabine_frente", (-MEIO, Y_PISO, -60), (MEIO, Y_ALTO, Z_PORTA0), "pintura", faces={"n": "interior", "b": "chassi"})
    # ⛑ 05/11/2026 (a frente 4C, o helicóptero de resgate e as portas abertas, MI 27): o corpo das portas é OCO (a peça aberta tem o lado de
    # dentro: o piso, o teto, as paredes da frente e de trás, de cor escura), e não mais o cubo maciço com a face escura no vão; os bancos de
    # lona e as macas são acessórios (tropa_bancos, socorro_macas)
    m.cubo("cabine_portas_piso", (-MEIO, Y_PISO, Z_PORTA0), (MEIO, Y_PISO + 1, Z_PORTA1), "pintura", faces={"c": "chassi", "b": "chassi"})
    m.cubo("cabine_portas_teto", (-MEIO, Y_ALTO - 1, Z_PORTA0), (MEIO, Y_ALTO, Z_PORTA1), "pintura", faces={"b": "interior"})
    m.cubo("cabine_portas_frente", (-MEIO + 1, Y_PISO + 1, Z_PORTA0), (MEIO - 1, Y_ALTO - 1, Z_PORTA0 + 1), "interior", faces={"n": "nada"})
    m.cubo("cabine_portas_fundo", (-MEIO + 1, Y_PISO + 1, Z_PORTA1 - 1), (MEIO - 1, Y_ALTO - 1, Z_PORTA1), "interior", faces={"s": "nada"})
    m.cubo("cabine_tras", (-MEIO, Y_PISO, Z_PORTA1), (MEIO, Y_ALTO, 8), "pintura", faces={"b": "chassi"})
    gc.seg(m, "teto", (-15, Y_ALTO, -60), (15, Y_ALTO + 2, 8), "pintura", passo=34)
    m.cubo("carenagem", (-9, Y_ALTO + 2, -44), (9, 50, 6), "pintura")
    m.cubo("tomada_de_ar", (-6, 50, -40), (6, 52, -28), "aco_escuro")
    m.cubo("escape", (-4, 42, 6), (4, 48, 12), "escape")
    m.cubo("mastro", (-2, 50, Z_MASTRO - 2), (2, Y_CUBO, Z_MASTRO + 2), "aco_escuro")
    m.cubo("cubo_rotor", (-3, Y_CUBO, Z_MASTRO - 3), (3, Y_CUBO + 3, Z_MASTRO + 3), "aco_escuro")
    # as portas de correr (o batente de baixo, os dois montantes, a beira de cima e o vidro no meio)
    for ld, x0, porta in (("e", -MEIO - 1, "porta_esquerda"), ("d", MEIO, "porta_direita")):
        m.grupo(porta, (x0, Y_PISO, Z_PORTA0))
        m.cubo(f"porta_baixo_{ld}", (x0, 12, Z_PORTA0), (x0 + 1, 24, Z_PORTA1), "pintura", grupo=porta)
        m.cubo(f"porta_frente_{ld}", (x0, 24, Z_PORTA0), (x0 + 1, 34, Z_PORTA0 + 2), "pintura", grupo=porta)
        m.cubo(f"porta_tras_{ld}", (x0, 24, Z_PORTA1 - 2), (x0 + 1, 34, Z_PORTA1), "pintura", grupo=porta)
        m.cubo(f"porta_alto_{ld}", (x0, 34, Z_PORTA0), (x0 + 1, 36, Z_PORTA1), "pintura", grupo=porta)
        m.cubo(f"porta_vidro_{ld}", (x0 + 0.5, 24, Z_PORTA0 + 2), (x0 + 0.5, 34, Z_PORTA1 - 2), "vidro", grupo=porta)
        # o trilho da porta, em cima (fixo)
        m.cubo(f"trilho_porta_{ld}", (x0, 36, Z_PORTA0), (x0 + 1, 37, Z_PORTA1 + CORRE), "aco_escuro")


def esquis(m):
    """Os esquis de tubo: os dois pés, a ponta de cima na frente, as duas travessas e os pés até a cabine."""
    for ld, x0 in (("e", -17), ("d", 15)):
        gc.seg(m, f"esqui_{ld}", (x0, 0, -70), (x0 + 2, 2, 12), "aco_escuro", passo=28)
        m.cubo(f"esqui_ponta_{ld}", (x0, 2, -74), (x0 + 2, 5, -70), "aco_escuro")
        for k, z in enumerate((-50, -6)):
            xa = x0 + (1 if ld == "e" else -1)
            m.cubo(f"esqui_pe_{k}{ld}", (xa, 2, z), (xa + 2, Y_PISO - 2, z + 2), "aco_escuro")
    for k, z in enumerate((-50, -6)):
        m.cubo(f"travessa_{k}", (-16, Y_PISO - 2, z), (16, Y_PISO, z + 2), "aco_escuro")


def rotor(m, nome, torto=False):
    """As duas pás (8 px de corda, em pedaços ao longo do eixo), giradas em volta do mastro; a torta tem as duas caídas."""
    g = f"extra_{nome}"
    m.grupo(g, (0, Y_CUBO + 2, Z_MASTRO), rotacao=(0, 62 if torto else 28, 0))
    y0, y1 = Y_CUBO + 2, Y_CUBO + 3
    for k, (za, zb) in enumerate(((Z_MASTRO - R_ROTOR, Z_MASTRO - 3), (Z_MASTRO + 3, Z_MASTRO + R_ROTOR))):
        antes = len(m.cubos)
        gc.seg(m, f"{nome}_pa_{k}", (-4, y0, za), (4, y1, zb), "aco_escuro", grupo=g, passo=28)
        if torto:
            # a pá caída: a ponta desce (a da frente 14 px, a de trás 30), em volta do cubo
            ponta = (za - Z_MASTRO) if k == 0 else (zb - Z_MASTRO)
            rx = amassados.ang_x(ponta, -14 if k == 0 else -30)
            for c in m.cubos[antes:]:
                amassados.girar(c, (0, y0, Z_MASTRO), rx=rx)


def cauda(m):
    """A cauda inteira: o cone em dois troncos, a deriva em degraus, os estabilizadores, o rotor de cauda e o patim."""
    g = "extra_cauda"
    m.grupo(g, (0, 0, 0))
    m.cubo("cone_a", (-7, 24, 8), (7, Y_ALTO, 50), "pintura", faces={"n": "nada"}, grupo=g)
    gc.seg(m, "cone_b", (-5, 28, 50), (5, Y_ALTO, 96), "pintura", faces={"n": "nada"}, grupo=g, passo=24)
    m.cubo("deriva_a", (-1.5, Y_ALTO, 80), (1.5, 48, 100), "pintura", grupo=g)
    m.cubo("deriva_b", (-1.5, 48, 86), (1.5, 60, 100), "pintura", grupo=g)
    for ld, x0, x1 in (("e", -18, -5), ("d", 5, 18)):
        m.cubo(f"estabilizador_{ld}", (x0, 32, 66), (x1, 33, 74), "pintura", grupo=g)
    m.cubo("rotor_cauda_cubo", (-4, 52, 92), (-1.5, 55, 95), "aco_escuro", grupo=g)
    m.cubo("rotor_cauda_pa_0", (-4.5, 53, 79), (-4, 54, 108), "aco_escuro", grupo=g)
    m.cubo("rotor_cauda_pa_1", (-5, 39, 93), (-4.5, 68, 94), "aco_escuro", grupo=g)
    m.cubo("patim", (-0.5, 20, 92), (0.5, 28, 96), "aco_escuro", grupo=g)


def cauda_partida(m):
    """O toco da cauda partida: o cone rasgado, com as beiras tortas e o de dentro à mostra."""
    g = "extra_cauda_partida"
    m.grupo(g, (0, 0, 0))
    m.cubo("toco_a", (-7, 24, 8), (7, Y_ALTO, 34), "pintura", faces={"n": "nada", "s": "interior"}, grupo=g)
    m.cubo("toco_b", (-5, 26, 34), (6, 36, 38), "pintura", faces={"n": "nada", "s": "interior"}, grupo=g)
    m.cubo("toco_c", (-3, 29, 38), (4, 34, 41), "pintura", faces={"n": "nada", "s": "interior"}, grupo=g)


def numeros(m):
    g = "extra_numero_a"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_a_e", g, "o", -MEIO, ((16, 28), (-12, 6)), "71")
    mil.numero(m, "numero_a_d", g, "l", MEIO, ((16, 28), (-12, 6)), "71")
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b_e", g, "o", -5, ((29.5, 36.5), (51, 64)), "305")
    mil.numero(m, "numero_b_d", g, "l", 5, ((29.5, 36.5), (51, 64)), "305")


def acessorios_4c(m):
    """O HELICÓPTERO AMARRADO, O DE RESGATE E O ESCORADO (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3,
    `helicoptero_amarrado_e_de_resgate`, MI 27): a chance 0 (o lugar liga, NaBase4C; os nomes depois dos de antes):
    - o ROTOR AMARRADO ("travas_rotor", no lugar do rotor: o par do Pinturas): as duas pás quase ao comprido (8 graus, a de trás passa ao
      lado da deriva), a MEIA de lona em cada ponta e a CORDA de 1 px da ponta até a argola no chão;
    - as CAPAS de lona cinza ("travas_capas") na tomada de ar do motor e no vidro do piloto;
    - a CAUDA PARTIDA ESCORADA ("travas_escora", só com a cauda partida): o cavalete de tubo debaixo do toco;
    - o DE RESGATE: a CRUZ vermelha no quadrado branco ("socorro_cruz", nos lados do nariz e de trás da cabine: nunca nas portas, que correm),
      o GUINCHO sobre a porta da direita ("socorro_guincho": o braço, o cabo e o gancho) e as MACAS de lona em dois andares dentro da cabine
      ("socorro_macas");
    - os BANCOS DE LONA da tropa ("tropa_bancos": o banco comprido na parede de trás da cabine, o encosto e os cintos)."""
    g = "extra_travas_rotor"
    m.grupo(g, (0, Y_CUBO + 2, Z_MASTRO), rotacao=(0, 8, 0))
    y0, y1 = Y_CUBO + 2, Y_CUBO + 3
    for k, (za, zb) in enumerate(((Z_MASTRO - R_ROTOR, Z_MASTRO - 3), (Z_MASTRO + 3, Z_MASTRO + R_ROTOR))):
        gc.seg(m, f"travas_pa_{k}", (-4, y0, za), (4, y1, zb), "aco_escuro", grupo=g, passo=28)
        # a meia de lona na ponta (o saco que cobre os últimos 8 px) e a corda até a argola no chão
        # (a da frente começa 1 px antes da ponta: a ponta da pá fica no raio de antes, 141 px)
        # (a de trás passa 0,3 px da ponta: a face dela não divide o plano com a da ponta da pá)
        zm0, zm1 = (za + 1, za + 9) if k == 0 else (zb - 8, zb + 0.3)
        m.cubo(f"travas_meia_{k}", (-5, y0 - 1, zm0), (5, y1 + 1, zm1), "lona", grupo=g)
        zc = zm0 + 3 if k == 0 else zm1 - 4
        m.cubo(f"travas_corda_{k}", (-0.5, 1, zc), (0.5, y0 - 1, zc + 1), "cor:3A3428", grupo=g)
        m.cubo(f"travas_argola_{k}", (-1.5, 0, zc - 1), (1.5, 1, zc + 2), "aco_escuro", grupo=g)
    g = "extra_travas_capas"
    m.grupo(g, (0, 0, 0))
    m.cubo("travas_capa_motor", (-7, 52, -41), (7, 53, -27), "cor:6E706C", grupo=g)
    for ld, x0 in (("e", -7.5), ("d", 7)):
        m.cubo(f"travas_capa_motor_aba_{ld}", (x0, 49, -41), (x0 + 0.5, 52, -27), "cor:6E706C", grupo=g)
    m.cubo("travas_capa_brisa", (-15, 30, -72.8), (15, 38.5, -72.3), "cor:6E706C", grupo=g)
    m.cubo("travas_capa_queixo", (-12.5, 30.8, -82), (12.5, 31.3, -72.8), "cor:6E706C", grupo=g)
    g = "extra_travas_escora"
    m.grupo(g, (0, 0, 0))
    for ld, x0 in (("e", -5), ("d", 4)):
        # a perna entra no pé e no berço (0,3 px: as faces não dividem o plano com as deles)
        m.cubo(f"travas_escora_perna_{ld}", (x0, 0.3, 30), (x0 + 1, 23.7, 31), "aco_escuro", grupo=g)
        m.cubo(f"travas_escora_pe_{ld}", (x0 - 1, 0, 28), (x0 + 2, 1, 33), "aco_escuro", grupo=g)
    m.cubo("travas_escora_berco", (-6, 23, 29), (6, 24, 32), "aco", grupo=g)
    g = "extra_socorro_cruz"
    m.grupo(g, (0, 0, 0))
    cruz = "cor:E2E0D8+cruz:B02A22:7"
    for ld, x, face in (("e", -MEIO - 0.3, "o"), ("d", MEIO + 0.3, "l")):
        m.cubo(f"socorro_cruz_tras_{ld}", (x, 18, -10), (x, 30, 2), "nada", faces={face: cruz}, grupo=g)
        xn = -15.3 if ld == "e" else 15.3
        m.cubo(f"socorro_cruz_nariz_{ld}", (xn, 15, -70), (xn, 25, -62), "nada", faces={face: cruz}, grupo=g)
    g = "extra_socorro_guincho"
    m.grupo(g, (0, 0, 0))
    m.cubo("socorro_guincho_base", (12, Y_ALTO + 2, -37), (16, Y_ALTO + 5, -33), "aco_escuro", grupo=g)
    m.cubo("socorro_guincho_braco", (16, Y_ALTO + 3, -36), (23, Y_ALTO + 4, -34), "aco", grupo=g)
    m.cubo("socorro_guincho_tambor", (20, Y_ALTO + 1, -36.5), (23, Y_ALTO + 3, -33.5), "aco_escuro", grupo=g)
    m.cubo("socorro_guincho_cabo", (21, 26, -35.5), (22, Y_ALTO + 1, -34.5), "cor:2A2A2A", grupo=g)
    m.cubo("socorro_guincho_gancho", (20.5, 23, -36), (22.5, 26, -34), "aco", grupo=g)
    g = "extra_socorro_macas"
    m.grupo(g, (0, 0, 0))
    for ld, x0, x1 in (("e", -MEIO + 1, -MEIO + 8), ("d", MEIO - 8, MEIO - 1)):
        for k, y in enumerate((16, 26)):
            m.cubo(f"socorro_maca_{ld}{k}", (x0, y, Z_PORTA0 + 2), (x1, y + 1, Z_PORTA1 - 2), "cor:4E5A3C", grupo=g)
            for j, z in enumerate((Z_PORTA0 + 2, Z_PORTA1 - 3)):
                m.cubo(f"socorro_maca_tubo_{ld}{k}{j}", (x0, y - 1, z), (x1, y, z + 1), "aco", grupo=g)
        for j, z in enumerate((Z_PORTA0 + 1, Z_PORTA1 - 2)):
            xa = x0 + 3
            m.cubo(f"socorro_maca_pe_{ld}{j}", (xa, Y_PISO + 1, z), (xa + 1, Y_ALTO - 1, z + 1), "aco", grupo=g)
    g = "extra_tropa_bancos"
    m.grupo(g, (0, 0, 0))
    m.cubo("tropa_banco", (-MEIO + 1, 17, Z_PORTA1 - 6), (MEIO - 1, 18, Z_PORTA1 - 1), "cor:4E5A3C", grupo=g)
    m.cubo("tropa_encosto", (-MEIO + 1, 18, Z_PORTA1 - 2), (MEIO - 1, 30, Z_PORTA1 - 1), "cor:4E5A3C", grupo=g)
    for k, x in enumerate((-13, -1, 11)):
        m.cubo(f"tropa_pe_{k}", (x, Y_PISO + 1, Z_PORTA1 - 5), (x + 1, 17, Z_PORTA1 - 4), "aco", grupo=g)
        m.cubo(f"tropa_cinto_{k}", (x - 1, 18, Z_PORTA1 - 2.3), (x + 2, 28, Z_PORTA1 - 2), "cor:2E2E2A", grupo=g)


def caixas(m):
    """As caixas da colisão (px, a origem no chão no meio): a cabine com os esquis, o nariz, a carenagem, o mastro; a cauda e o
    toco pelo acessório. O rotor e os estabilizadores não têm (só desenho)."""
    m.caixas = []
    mil.caixa(m, (-17, 0, -60), (17, Y_ALTO + 2, 8))
    mil.caixa(m, (-15, 10, -72), (15, Y_ALTO + 2, -60))
    mil.caixa(m, (-13, 13, -88), (13, 30, -72))
    mil.caixa(m, (-9, Y_ALTO + 2, -44), (9, 50, 6))
    mil.caixa(m, (-4.5, 50, Z_MASTRO - 4.5), (4.5, Y_CUBO + 3, Z_MASTRO + 4.5))
    mil.caixa(m, (-7, 24, 8), (7, Y_ALTO, 50), "cauda")
    mil.caixa(m, (-5, 28, 50), (5, Y_ALTO, 96), "cauda")
    mil.caixa(m, (-4.5, Y_ALTO, 80), (4.5, 60, 100), "cauda")
    mil.caixa(m, (-7, 24, 8), (7, Y_ALTO, 41), "cauda_partida")


def modelo():
    m = gc.Modelo("helicoptero", lado=512)
    m.amassa = META["amassa"]
    m.pos_pintura = mil.camuflagem
    nariz(m)
    cabine(m)
    esquis(m)
    rotor(m, "rotor")
    rotor(m, "rotor_torto", torto=True)
    cauda(m)
    cauda_partida(m)
    numeros(m)
    acessorios_4c(m)
    caixas(m)
    gc.grupos_vazios(m, "porta_malas", "rodas", "aros")
    return m


META["notas"] = (
    "HELICÓPTERO (M4A4): a origem no chão (os esquis em y 0), no meio da cabine; o nariz em z -88, a cabine até z 8, a cauda até "
    "z 108 (o rotor de cauda). O rotor (raio 112, em volta do mastro em z -16, o cubo em y 56..59) e a cauda são acessórios; a "
    "colisão: as caixas (m.caixas). Abrem as portas de correr (portas 3, corre 26). Não amassa."
)
