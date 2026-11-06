# -*- coding: utf-8 -*-
"""O CCI DO AEROPORTO (o carro contra incêndio de aeródromo; a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.5,
`cci_do_aeroporto`, EM 38): o 6 x 6 baixo e largo do quartel do aeroporto, 176 x 48 px (11 x 3 m), MAQUINA. Proposta do agente.

- a CABINE avançada larga, na frente do eixo da frente, com o PARA-BRISA panorâmico de três vidros (as colunas finas), as portas grandes, o
  para-choque largo com o CANHÃO DO PARA-CHOQUE (o bico baixo no meio, "extra_canhao_baixo": sem ele, o arrancado, o suporte torto);
- o CORPO do tanque: os armários de persiana fechados dos dois lados (a persiana que abre é a dos bombeiros da cidade), a FAIXA REFLETIVA
  (vermelha e branca) na saia, o teto de chapa com o passadiço de grade, a escada de trás, as lanternas;
- o CANHÃO DO TETO em cima da cabine, na mesa que gira ("casa" da base 9, yRot: 0 o canhão para a frente, 90 de lado): o pé, a junta e o cano
  comprido com o bico; só desenho (o META "foraDaCaixa": de lado, ele passa da largura);
- as rodas grandes (raio 9: 1,15 m) de três eixos, simples, o eixo da frente atrás da cabine e o tandem atrás;
- a cor: o amarelo-limão (60%) ou o vermelho (40%), a do quartel (o lugar sorteia uma por aeroporto).
Nada aceso, nada escrito; não amassa nesta onda.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402

MEIO = 24
L = 88
EIXOS = [-40, 34, 58]
RAIO = 9
X_RODA = 20
Z_CAB = -52            # a parede de trás da cabine
Y_TETO = 50            # o teto do corpo
PIVO_CASA = (0, 50, -72)

META = {
    "tipo": "CCI_DO_AEROPORTO",
    "categoria": "MAQUINA",
    "comprimento": 176,
    "largura": 48,
    "eixoFrente": EIXOS[0],
    "eixoTras": 46,
    "raio": RAIO,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 26.0,
    "amassa": False,
    "fundoSemRodas": 6,
    "extras": {"canhao_baixo": 0.0, "espelhos": 0.0},
    "foraDaCaixa": ["casa"],
    # a exceção do raio (a base 9): o canhão do teto, só desenho, vai até ~110 px da origem
    "desenho": 112,
    "cores": [["C8D43A", 60], ["B8302A", 40]],
    "notas": "",
}


def parede(m, nome, z0, z1, y0, y1, material="pintura", grupo="carro", passo=16):
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        gc.seg(m, f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, {interno: "interior"}, g, passo=passo)


def cabine(m):
    """A cabine larga: a frente baixa inclinada em dois degraus, o para-brisa de três vidros, o teto, as portas grandes e os bancos."""
    zf = -L
    m.cubo("para_choque_f", (-MEIO, 6, zf), (MEIO, 13, zf + 2), "aco_escuro")
    m.cubo("frente_baixo", (-MEIO + 1, 13, zf + 1), (MEIO - 1, 24, zf + 3), "pintura", faces={"s": "interior"})
    for ld, x0 in (("e", -MEIO + 3), ("d", MEIO - 9)):
        m.cubo(f"farol_{ld}", (x0, 16, zf + 0.7), (x0 + 6, 20, zf + 1), "farol")
    m.cubo("grade", (-8, 15, zf + 0.7), (8, 22, zf + 1), "aco_escuro", faces={"n": "grade_aco"})
    # o para-brisa panorâmico: a moldura, as duas colunas finas e os três vidros (inclinado: dois degraus para trás)
    m.cubo("painel_frente", (-MEIO + 1, 24, zf + 3), (MEIO - 1, 27, zf + 5), "pintura", faces={"s": "interior"})
    for k, (x0, x1) in enumerate(((-MEIO + 1, -8), (-8, 8), (8, MEIO - 1))):
        m.cubo(f"para_brisa_{k}", (x0 + (0.5 if k == 0 else 0), 27, zf + 5.5), (x1 - (0.5 if k == 2 else 0), 45, zf + 5.5), "vidro")
    for k, x0 in enumerate((-8.5, 7.5)):
        m.cubo(f"coluna_brisa_{k}", (x0, 27, zf + 5), (x0 + 1, 45, zf + 6), "pintura")
    m.cubo("testa", (-MEIO + 1, 45, zf + 4), (MEIO - 1, 48, zf + 7), "pintura", faces={"s": "interior"})
    m.cubo("teto_cabine", (-MEIO, 48, zf + 4), (MEIO, 50, Z_CAB), "pintura", faces={"b": "interior"})
    m.cubo("parede_cabine", (-MEIO + 1, 14, Z_CAB - 1), (MEIO - 1, 48, Z_CAB), "pintura", faces={"n": "interior"})
    m.cubo("assoalho_cabine", (-MEIO + 1, 13, zf + 3), (MEIO - 1, 14, Z_CAB - 1), "chassi", faces={"c": "interior"})
    # os lados: o canto da frente, a porta (a dobradiça na frente) e o painel atrás dela
    zp0, zp1 = -80, -60
    m.grupo("porta_esquerda", (-MEIO, 30, zp0))
    m.grupo("porta_direita", (MEIO, 30, zp0))
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        gp = "porta_esquerda" if ld == "e" else "porta_direita"
        f = {interno: "interior"}
        m.cubo(f"canto_{ld}", (x, 13, zf + 1), (x + 1, 48, zp0), "pintura", faces=f)
        m.cubo(f"porta_{ld}", (x, 13, zp0), (x + 1, 28, zp1), "pintura", faces=f, grupo=gp)
        m.cubo(f"porta_alto_{ld}", (x, 44, zp0), (x + 1, 48, zp1), "pintura", faces=f, grupo=gp)
        for k, (za, zb) in enumerate(((zp0, zp0 + 1), (zp1 - 1, zp1))):
            m.cubo(f"porta_coluna_{k}{ld}", (x, 28, za), (x + 1, 44, zb), "pintura", faces=f, grupo=gp)
        xv = x + 0.5
        m.cubo(f"porta_vidro_{ld}", (xv, 28, zp0 + 1), (xv, 44, zp1 - 1), "vidro", grupo=gp)
        m.cubo(f"cabine_lado_{ld}", (x, 13, zp1), (x + 1, 48, Z_CAB), "pintura", faces=f)
        # o degrau embaixo da porta
        xd0, xd1 = (-MEIO, -MEIO + 3) if ld == "e" else (MEIO - 3, MEIO)
        m.cubo(f"degrau_{ld}", (xd0, 7, zp0 + 2), (xd1, 8, zp1 - 2), "aco_escuro")
        # os dois braços que penduram o degrau na cabine (nada flutua)
        xb = xd0 + 1 if ld == "e" else xd1 - 2
        for k, z in enumerate((zp0 + 3, zp1 - 4)):
            m.cubo(f"braco_degrau_{k}{ld}", (xb, 8, z), (xb + 1, 13, z + 1), "aco_escuro")
    # por dentro: o painel, o volante no meio (o CCI tem o motorista no meio) e os bancos
    m.cubo("painel", (-MEIO + 1, 22, zf + 7), (MEIO - 1, 27, zf + 10), "interior")
    m.cubo("volante", (-4, 26, zf + 11), (4, 33, zf + 12), "plastico")
    for k, (x0, x1) in enumerate(((-MEIO + 3, -7), (-5, 5), (7, MEIO - 3))):
        m.cubo(f"banco_{k}", (x0, 14, Z_CAB - 14), (x1, 20, Z_CAB - 6), "banco")
        m.cubo(f"encosto_{k}", (x0, 20, Z_CAB - 6), (x1, 34, Z_CAB - 3), "banco")


def corpo(m):
    """O corpo do tanque: a saia com a faixa refletiva, os armários de persiana fechados, o teto com o passadiço e a traseira."""
    z0, z1 = Z_CAB + 2, L
    # as longarinas: embaixo do assoalho da cabine (até y 13) e do piso do corpo (até y 14), sem face no plano deles
    for ld, xa in (("e", -10), ("d", 6)):
        gc.seg(m, f"longarina_{ld}", (xa, 9, -L + 4), (xa + 4, 13, Z_CAB - 1), "chassi", passo=24)
        gc.seg(m, f"longarina_tras_{ld}", (xa, 9, Z_CAB - 1), (xa + 4, 14, L - 2), "chassi", passo=24)
    # o piso do corpo meio px antes da caixa da roda da frente (z -50): nenhuma face no plano dela
    gc.seg(m, "piso_corpo", (-MEIO + 1, 14, z0 - 0.5), (MEIO - 1, 15, z1 - 1), "chassi", {"c": "interior"}, passo=24)
    parede(m, "saia", z0, z1, 12, 20)
    # os armários: as persianas fechadas entre os montantes (do fim da cabine ao fim do corpo)
    montantes = (z0, -22, 10, 44, 66, z1 - 1)
    for i in range(len(montantes) - 1):
        a, b = montantes[i] + 1, montantes[i + 1]
        for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
            gc.seg(m, f"persiana_{ld}{i}", (x, 20, a), (x + 1, 46, b), "persiana", {interno: "aluminio"}, passo=16)
    for z in montantes:
        for ld, x in (("e", -MEIO), ("d", MEIO - 1)):
            m.cubo(f"montante_{z}{ld}", (x, 20, z), (x + 1, 46, z + 1), "pintura")
    # a borda de cima dos lados embaixo do teto (o teto vai de y 49 a 50, de lado a lado)
    parede(m, "borda", z0, z1, 46, Y_TETO - 1)
    # o miolo do tanque (atrás das persianas: o que se vê é a persiana)
    m.cubo("tanque", (-MEIO + 2, 15, z0 + 1), (MEIO - 2, Y_TETO - 1, z1 - 2), "aco_escuro",
           faces={"n": "nada", "s": "nada", "l": "nada", "o": "nada", "b": "nada"})
    gc.seg(m, "teto_corpo", (-MEIO, Y_TETO - 1, z0), (MEIO, Y_TETO, z1), "pintura", {"b": "interior"}, passo=24)
    # o passadiço de grade no meio do teto e as duas bocas de enchimento
    gc.seg(m, "passadico", (-6, Y_TETO, z0 + 4), (6, Y_TETO + 0.5, z1 - 6), "grade_aco", passo=24)
    for k, z in enumerate((0, 40)):
        m.cubo(f"boca_{k}", (8, Y_TETO, z), (14, Y_TETO + 2, z + 6), "aco")
    # a traseira: a parede, as lanternas, a escada de subir
    m.cubo("traseira", (-MEIO + 1, 12, z1 - 1), (MEIO - 1, Y_TETO - 1, z1), "pintura", faces={"n": "nada"})
    for ld, x0 in (("e", -MEIO + 2), ("d", MEIO - 6)):
        m.cubo(f"lanterna_{ld}", (x0, 16, z1), (x0 + 4, 22, z1 + 0.5), "lanterna")
    for k, x0 in enumerate((-14, -9)):
        m.cubo(f"escada_tras_{k}", (x0, 10, z1), (x0 + 1, Y_TETO + 2, z1 + 1), "aco")
    for k, y in enumerate(range(14, Y_TETO, 6)):
        m.cubo(f"degrau_tras_{k}", (-13, y, z1), (-9, y + 1, z1 + 1), "aco")
    # a faixa refletiva na saia (o decalque a 0,3 px, em pedaços entre os arcos das rodas) e na traseira
    so = {f: "nada" for f in "nslocb"}
    # os trechos: a cabine (o da porta no grupo dela: abre com ela), o corpo entre os arcos das rodas; nada no vão entre a cabine e o corpo
    trechos = ((-L + 2, -80, "carro"), (-80, -60, "PORTA"), (-60, Z_CAB - 1, "carro"),
               (EIXOS[0] + RAIO + 1, EIXOS[1] - RAIO - 1, "carro"), (EIXOS[2] + RAIO + 1, L, "carro"))
    for ld, x, face in (("e", -MEIO, "o"), ("d", MEIO, "l")):
        for k, (a, b, g) in enumerate(trechos):
            faces = dict(so)
            faces[face] = "refletiva"
            g = g.replace("PORTA", "porta_esquerda" if ld == "e" else "porta_direita")
            m.cubo(f"faixa_{ld}{k}", (x, 14, a), (x, 19, b), "nada", faces=faces, grupo=g)
    faces = dict(so)
    faces["s"] = "refletiva"
    m.cubo("faixa_tras", (-MEIO + 7, 12, L + 0.3), (MEIO - 7, 15, L + 0.3), "nada", faces=faces)


def canhoes(m):
    """O canhão do teto (a "casa" da base 9, em cima da cabine) e o do para-choque (o acessório: sem ele, o arrancado)."""
    m.grupo("casa", PIVO_CASA)
    x, y, z = PIVO_CASA
    m.cubo("canhao_mesa", (x - 5, y, z - 5), (x + 5, y + 2, z + 5), "aco_escuro", grupo="casa")
    m.cubo("canhao_pe", (x - 2, y + 2, z - 2), (x + 2, y + 6, z + 2), "pintura", grupo="casa")
    m.cubo("canhao_junta", (x - 2.5, y + 5, z - 3), (x + 2.5, y + 8, z + 3), "aco", grupo="casa")
    m.cubo("canhao_cano", (x - 1.5, y + 5.5, z - 15), (x + 1.5, y + 7.5, z - 3), "aco", grupo="casa")
    m.cubo("canhao_bico", (x - 2, y + 5, z - 18), (x + 2, y + 8, z - 15), "aco_escuro", grupo="casa")
    m.cubo("canhao_alavanca", (x - 0.5, y + 8, z + 2), (x + 0.5, y + 12, z + 3), "aco_escuro", grupo="casa")
    # o canhão do para-choque: o suporte (fixo) e o bico (acessório)
    m.cubo("canhao_baixo_suporte", (-3, 4, -L - 1), (3, 6, -L), "aco_escuro")
    g = "extra_canhao_baixo"
    m.grupo(g, (0, 0, 0))
    m.cubo("canhao_baixo_pe", (-2, 6, -L - 1.5), (2, 9, -L), "aco", grupo=g)
    m.cubo("canhao_baixo_cano", (-1, 7, -L - 7), (1, 9, -L - 1.5), "aco", grupo=g)
    m.cubo("canhao_baixo_bico", (-1.5, 6.5, -L - 8.5), (1.5, 9.5, -L - 7), "aco_escuro", grupo=g)


def espelhos(m):
    g = "extra_espelhos"
    m.grupo(g, (0, 0, 0))
    for ld, xa, xb, ba, bb in (("e", -MEIO - 4, -MEIO - 2, -MEIO - 2, -MEIO), ("d", MEIO + 2, MEIO + 4, MEIO, MEIO + 2)):
        m.cubo(f"espelho_{ld}", (xa, 32, -L + 6), (xb, 42, -L + 8), "plastico", faces={"s": "vidro"}, grupo=g)
        for k, y in enumerate((34, 40)):
            m.cubo(f"braco_espelho_{k}{ld}", (ba, y, -L + 6), (bb, y + 1, -L + 7), "aco_escuro", grupo=g)


def recuar(m, prefixos, folga=0.3):
    """A lataria debaixo dos decalques recua 'folga' px para dentro (a face de fora): o decalque fica rente à largura (a Ficha de px inteiros e
    o CarrosTest medem a mesma largura) sem dividir o plano com a chapa (a lição das faces no mesmo plano)."""
    for c in m.cubos:
        if not c["nome"].startswith(prefixos):
            continue
        if c["de"][0] <= -MEIO + 1e-6:
            c["de"][0] += folga
        if c["ate"][0] >= MEIO - 1e-6:
            c["ate"][0] -= folga


def modelo():
    m = gc.Modelo("cci_do_aeroporto", lado=512)
    m.amassa = False
    cabine(m)
    corpo(m)
    recuar(m, ("saia_", "canto_e", "canto_d", "porta_e", "porta_d", "cabine_lado_"))
    canhoes(m)
    espelhos(m)
    gc.grupos_vazios(m, "porta_malas")
    gc.rodas_eixos(m, X_RODA, EIXOS, raio=RAIO, largura=7)
    for i, z in enumerate(EIXOS):
        m.cubo(f"eixo_{i}", (-14, 8, z - 1), (14, 10, z + 1), "chassi")
        m.cubo(f"diferencial_{i}", (-4, 6, z - 3), (4, 12, z + 3), "chassi")
    return m


META["notas"] = (
    "CCI DO AEROPORTO (a frente 4C): a cabine de z -88 a -52 (as portas de -80 a -60), o corpo de -50 a 88 (a saia de 12 a 20 com a faixa "
    "refletiva, as persianas fechadas de 20 a 46, o teto em 50), 3 eixos (-40, 34, 58) de raio 9. A casa (yRot) é o canhão do teto, pivô "
    "(0, 50, -72): 0 para a frente, 90 de lado; só desenho. O canhão do para-choque é o extra_canhao_baixo (sem ele, o arrancado). Não amassa."
)
