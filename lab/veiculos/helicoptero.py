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
    m.cubo("cabine_portas", (-MEIO, Y_PISO, Z_PORTA0), (MEIO, Y_ALTO, Z_PORTA1), "pintura",
           faces={"l": "interior", "o": "interior", "b": "chassi"})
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
    caixas(m)
    gc.grupos_vazios(m, "porta_malas", "rodas", "aros")
    return m


META["notas"] = (
    "HELICÓPTERO (M4A4): a origem no chão (os esquis em y 0), no meio da cabine; o nariz em z -88, a cabine até z 8, a cauda até "
    "z 108 (o rotor de cauda). O rotor (raio 112, em volta do mastro em z -16, o cubo em y 56..59) e a cauda são acessórios; a "
    "colisão: as caixas (m.caixas). Abrem as portas de correr (portas 3, corre 26). Não amassa."
)
