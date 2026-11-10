# -*- coding: utf-8 -*-
"""O REBOQUE DE UM EIXO (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `reboque_militar`, MI 38, com o
`reboque_de_sinalizacao` fundido): o chassi baixo de um eixo com a lança em A e o olhal, o pé de apoio, os para-lamas, e os CORPOS como
acessórios (o lugar liga um: NaBase4C, Reboques4C). Proposta do agente.

- "carga": a caçamba de guardas baixas com as caixas e os galões dentro; "carga_lona": a lona esticada nos arcos por cima (com a carga);
- "tanque": o tanque d'água deitado (vazio: nada muda por fora; a boca e a torneira atrás);
- "gerador": o gerador rebocável (a caixa com as venezianas, o escape, o painel apagado atrás);
- "cozinha": a cozinha de campanha (a caixa com as tampas das panelas e as duas chaminés);
- "torre_de_luz": a torre de iluminação com o mastro DEITADO (a cabeça com os quatro refletores atrás); "torre_de_luz_de_pe": o mastro EM PÉ
  (5 m), a cabeça no alto (só desenho: o grupo "casa", o "foraDaCaixa"); a tombada é a pose (o lugar deita o reboque de lado);
- "seta_e" e "seta_d": o PAINEL DE SETA (a sinalização de obra e da polícia, o fundido): o painel preto no poste, com as lentes apagadas
  desenhando a seta para a esquerda ou para a direita (nada aceso).
Sem corpo, o chassi vazio. A cor: a militar (Pinturas.militar) ou a da obra e a da polícia (o lugar). Não amassa.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402

MEIO = 15
Z0, Z1 = -16, 22          # o estrado
Y_ESTRADO = 14            # o topo do estrado
EIXO = 6
RAIO = 6
X_RODA = 17

META = {
    "tipo": "REBOQUE_MILITAR",
    "categoria": "MILITAR",
    "comprimento": 64,
    "largura": 38,
    "eixoFrente": EIXO,
    "eixoTras": EIXO,
    "raio": RAIO,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 1.2,
    "amassa": False,
    "fundoSemRodas": 4,
    "extras": {"carga": 0.0, "carga_lona": 0.0, "cozinha": 0.0, "gerador": 0.0, "seta_d": 0.0, "seta_e": 0.0, "tanque": 0.0,
               "torre_de_luz": 0.0, "torre_de_luz_de_pe": 0.0},
    # o mastro em pé da torre de luz (5 m) é só desenho: o grupo "casa" dentro do acessório (o CarrosTest não o mede; a exceção do raio, o
    # "desenho"); o perfil do acessório é o da caixa do gerador (o tipos_java conta o acessório inteiro: o trecho medido à mão)
    "foraDaCaixa": ["casa"],
    "perfilExtras": {"torre_de_luz_de_pe": [-14, 6, 32]},
    "desenho": 120,
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def chassi(m):
    """O estrado de chapa, as longarinas, a lança em A até o olhal, o pé de apoio dobrado embaixo da lança, os para-lamas e as lanternas."""
    m.cubo("estrado", (-MEIO, Y_ESTRADO - 2, Z0), (MEIO, Y_ESTRADO, Z1), "pintura", faces={"c": "chassi+listras:4A4A44"})
    for ld, x0 in (("e", -9), ("d", 6)):
        m.cubo(f"longarina_{ld}", (x0, 8, Z0), (x0 + 3, Y_ESTRADO - 2, Z1), "chassi")
    # a lança em A: os dois braços de cada canto da frente até o olhal
    for ld, x0 in (("e", -9), ("d", 6)):
        m.cubo(f"lanca_{ld}", (x0, 8, Z0 - 10), (x0 + 3, 11, Z0), "pintura")
    for ld, x0 in (("e", -6), ("d", 3)):
        m.cubo(f"lanca_meio_{ld}", (x0, 8, Z0 - 18), (x0 + 3, 11, Z0 - 10), "pintura")
    m.cubo("lanca_ponta", (-2, 8, -40), (2, 11, Z0 - 18), "pintura")
    m.cubo("olhal", (-2, 8.5, -44), (2, 10.5, -40), "aco_escuro")
    # o pé de apoio (a roda pequena levantada, presa no braço)
    m.cubo("pe_apoio", (2, 3, -32), (4, 8, -30), "aco_escuro")
    m.cubo("pe_apoio_roda", (1.5, 1, -33), (4.5, 4, -29), "pneu")
    # o eixo e os para-lamas por cima das rodas
    m.cubo("eixo", (-15, RAIO - 1, EIXO - 1), (15, RAIO + 1, EIXO + 1), "chassi")
    # os para-lamas por fora do estrado (de antes, o pedaço de dentro no plano de cima dele), e o suporte embaixo de cada um, no lado do estrado
    for ld, xa, xb in (("e", -X_RODA - 3.5, -MEIO), ("d", MEIO, X_RODA + 3.5)):
        m.cubo(f"para_lama_{ld}", (xa, 2 * RAIO + 1, EIXO - RAIO - 2), (xb, 2 * RAIO + 2, EIXO + RAIO + 2), "pintura")
        xs = -MEIO - 0.5 if ld == "e" else MEIO
        m.cubo(f"para_lama_suporte_{ld}", (xs, Y_ESTRADO - 3, EIXO - 1), (xs + 0.5, 2 * RAIO + 1, EIXO + 1), "aco_escuro")
    for ld, x0 in (("e", -MEIO + 1), ("d", MEIO - 5)):
        m.cubo(f"lanterna_{ld}", (x0, 9, Z1), (x0 + 4, 12, Z1 + 1), "lanterna")


def carga(m):
    g = "extra_carga"
    m.grupo(g, (0, 0, 0))
    y0, y1 = Y_ESTRADO, Y_ESTRADO + 10
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        m.cubo(f"carga_guarda_{ld}", (x, y0, Z0), (x + 1, y1, Z1), "pintura", faces={interno: "interior"}, grupo=g)
    for k, z in enumerate((Z0, Z1 - 1)):
        m.cubo(f"carga_cabeceira_{k}", (-MEIO + 1, y0, z), (MEIO - 1, y1, z + 1), "pintura", faces={("s" if k == 0 else "n"): "interior"},
               grupo=g)
    for k, (x0, z0, w, d, h, cor) in enumerate(((-13, -14, 10, 9, 7, "56603A"), (-1, -14, 9, 12, 9, "4E5A3C"), (-13, -3, 9, 10, 5, "5C6440"),
                                               (2, 2, 10, 9, 6, "4A5236"))):
        m.cubo(f"carga_caixa_{k}", (x0, y0, z0), (x0 + w, y0 + h, z0 + d), f"cor:{cor}", grupo=g)
    for k, x0 in enumerate((-12, -7)):
        m.cubo(f"carga_galao_{k}", (x0, y0, 12), (x0 + 4, y0 + 8, 19), "pintura", grupo=g)
    g = "extra_carga_lona"
    m.grupo(g, (0, 0, 0))
    for k, z in enumerate((Z0 + 1, 3, Z1 - 2)):
        for ld, x0 in (("e", -MEIO + 1), ("d", MEIO - 2)):
            m.cubo(f"lona_arco_pe_{k}{ld}", (x0, y1, z), (x0 + 1, y1 + 6, z + 1), "aco_escuro", grupo=g)
    m.cubo("lona_teto", (-MEIO - 0.5, y1 + 6, Z0 - 0.5), (MEIO + 0.5, y1 + 7.5, Z1 + 0.5), "lona", grupo=g)
    for ld, x0 in (("e", -MEIO - 0.5), ("d", MEIO)):
        m.cubo(f"lona_lado_{ld}", (x0, y1 - 2, Z0 - 0.5), (x0 + 0.5, y1 + 6, Z1 + 0.5), "lona", grupo=g)
    for k, z in enumerate((Z0 - 0.5, Z1)):
        m.cubo(f"lona_ponta_{k}", (-MEIO, y1 - 2, z), (MEIO, y1 + 6, z + 0.5), "lona", grupo=g)


def tanque(m):
    g = "extra_tanque"
    m.grupo(g, (0, 0, 0))
    for k, z in enumerate((-12, 14)):
        m.cubo(f"tanque_berco_{k}", (-10, Y_ESTRADO, z), (10, Y_ESTRADO + 3, z + 3), "aco_escuro", grupo=g)
    mil.cilindro_em_z(m, "tanque_corpo", 0, Y_ESTRADO + 11, 10, Z0 + 1, Z1 - 2, "pintura", grupo=g, passo=2.5)
    m.cubo("tanque_boca", (-3, Y_ESTRADO + 21, -2), (3, Y_ESTRADO + 23, 4), "aco", grupo=g)
    m.cubo("tanque_torneira", (-1, Y_ESTRADO + 3, Z1 - 2), (1, Y_ESTRADO + 5, Z1 + 1), "aco", grupo=g)


def gerador(m):
    g = "extra_gerador"
    m.grupo(g, (0, 0, 0))
    m.cubo("gerador_caixa", (-13, Y_ESTRADO, -12), (13, Y_ESTRADO + 18, 18), "pintura", faces={"l": "pintura+faixa:3A3C38:3:15",
                                                                                              "o": "pintura+faixa:3A3C38:3:15"}, grupo=g)
    m.cubo("gerador_venezianas_e", (-13.3, Y_ESTRADO + 4, -8), (-13.3, Y_ESTRADO + 14, 4), "nada", faces={"o": "grade_aco"}, grupo=g)
    m.cubo("gerador_venezianas_d", (13.3, Y_ESTRADO + 4, -8), (13.3, Y_ESTRADO + 14, 4), "nada", faces={"l": "grade_aco"}, grupo=g)
    m.cubo("gerador_painel", (-8, Y_ESTRADO + 5, 18), (8, Y_ESTRADO + 14, 18.5), "cor:2E2E2C", faces={"s": "painel"}, grupo=g)
    m.cubo("gerador_escape", (8, Y_ESTRADO + 18, -8), (10, Y_ESTRADO + 26, -6), "aco_escuro", grupo=g)
    m.cubo("gerador_alca", (-4, Y_ESTRADO + 18, 0), (4, Y_ESTRADO + 19, 2), "aco_escuro", grupo=g)


def cozinha(m):
    g = "extra_cozinha"
    m.grupo(g, (0, 0, 0))
    m.cubo("cozinha_caixa", (-14, Y_ESTRADO, -14), (14, Y_ESTRADO + 15, 20), "pintura", grupo=g)
    for k, (x0, z0) in enumerate(((-11, -11), (1, -11), (-11, 4), (1, 4))):
        m.cubo(f"cozinha_tampa_{k}", (x0, Y_ESTRADO + 15, z0), (x0 + 10, Y_ESTRADO + 16, z0 + 12), "aco", grupo=g)
        m.cubo(f"cozinha_pegador_{k}", (x0 + 4, Y_ESTRADO + 16, z0 + 5), (x0 + 6, Y_ESTRADO + 17, z0 + 7), "aco_escuro", grupo=g)
    for k, x0 in enumerate((-13, 10)):
        m.cubo(f"cozinha_chamine_{k}", (x0, Y_ESTRADO + 15, 16), (x0 + 3, Y_ESTRADO + 31, 19), "aco_escuro", grupo=g)
        m.cubo(f"cozinha_chapeu_{k}", (x0 - 1, Y_ESTRADO + 31, 15), (x0 + 4, Y_ESTRADO + 32, 20), "aco_escuro", grupo=g)
    m.cubo("cozinha_fornalha", (-8, Y_ESTRADO + 2, 20), (8, Y_ESTRADO + 9, 20.5), "cor:1E1E1C", grupo=g)


def torre(m):
    """A torre de iluminação: a caixa do gerador na frente, o mastro deitado (ou em pé) e a cabeça com os quatro refletores apagados."""
    for nome, de_pe in (("torre_de_luz", False), ("torre_de_luz_de_pe", True)):
        g = f"extra_{nome}"
        m.grupo(g, (0, 0, 0))
        p = "torre_pe" if de_pe else "torre"
        m.cubo(f"{p}_caixa", (-12, Y_ESTRADO, -14), (12, Y_ESTRADO + 14, 6), "pintura", grupo=g)
        m.cubo(f"{p}_base_mastro", (-3, Y_ESTRADO + 14, -6), (3, Y_ESTRADO + 18, 0), "aco_escuro", grupo=g)
        if not de_pe:
            # deitado para trás, no descanso do fundo
            m.cubo(f"{p}_descanso", (-2, Y_ESTRADO, 17), (2, Y_ESTRADO + 17, 19), "aco_escuro", grupo=g)
            m.cubo(f"{p}_mastro", (-1.5, Y_ESTRADO + 16, -4), (1.5, Y_ESTRADO + 19, 26), "aco", grupo=g)
            yc, zc = Y_ESTRADO + 15, 26
            m.cubo(f"{p}_barra", (-10, yc, zc), (10, yc + 2, zc + 2), "aco_escuro", grupo=g)
            for k, x0 in enumerate((-10, -4.5, 1, 6.5)):
                m.cubo(f"{p}_refletor_{k}", (x0, yc - 3, zc + 2), (x0 + 4, yc + 3, zc + 5), "aco_escuro", faces={"s": "farol"}, grupo=g)
        else:
            # o mastro em pé e a cabeça: só desenho (a "casa", foraDaCaixa)
            m.grupo("casa", (0, Y_ESTRADO + 18, -3), pai=g)
            m.cubo(f"{p}_mastro", (-1.5, Y_ESTRADO + 18, -4.5), (1.5, Y_ESTRADO + 80, -1.5), "aco", grupo="casa")
            m.cubo(f"{p}_mastro_fino", (-1, Y_ESTRADO + 80, -4), (1, Y_ESTRADO + 88, -2), "aco", grupo="casa")
            yc = Y_ESTRADO + 88
            m.cubo(f"{p}_barra", (-10, yc, -4), (10, yc + 2, -2), "aco_escuro", grupo="casa")
            for k, x0 in enumerate((-10, -4.5, 1, 6.5)):
                m.cubo(f"{p}_refletor_{k}", (x0, yc + 2, -5), (x0 + 4, yc + 7, -1), "aco_escuro", faces={"s": "farol"}, grupo="casa")
            # os quatro braços de apoio abertos (as patolas: o mastro em pé pede)
            for k, (x0, x1) in enumerate(((-MEIO - 8, -MEIO), (MEIO, MEIO + 8))):
                m.cubo(f"{p}_patola_{k}", (x0, 5, -10), (x1, 7, -8), "aco_escuro", grupo=g)
                xp = x0 if k == 0 else x1 - 2
                m.cubo(f"{p}_patola_pe_{k}", (xp, 0, -10), (xp + 2, 5, -8), "aco_escuro", grupo=g)


def seta(m):
    for nome, material in (("seta_e", "seta_e"), ("seta_d", "seta_d")):
        g = f"extra_{nome}"
        m.grupo(g, (0, 0, 0))
        # o poste em cima da caixa da bateria e até embaixo da borda do painel (nenhuma face no plano delas)
        m.cubo(f"{nome}_poste", (-1.5, Y_ESTRADO + 8, -10), (1.5, Y_ESTRADO + 21, -7), "aco_escuro", grupo=g)
        m.cubo(f"{nome}_caixa", (-6, Y_ESTRADO, -14), (6, Y_ESTRADO + 8, -2), "pintura", grupo=g)
        m.cubo(f"{nome}_painel", (-15, Y_ESTRADO + 22, -8), (15, Y_ESTRADO + 40, -7), "cor:1E1E1C", faces={"s": material}, grupo=g)
        so = {f: "nada" for f in "nslocb"}
        so["s"] = "refletiva"
        for k, (y0, y1) in enumerate(((Y_ESTRADO + 21, Y_ESTRADO + 22), (Y_ESTRADO + 40, Y_ESTRADO + 41))):
            m.cubo(f"{nome}_borda_{k}", (-15, y0, -8), (15, y1, -7), "pintura", faces={"s": "refletiva"}, grupo=g)


def modelo():
    m = gc.Modelo("reboque_militar", lado=256)
    # sem vidro: um PNG de detalhes só (o TrensTest)
    m.detalhe_unico = True
    m.amassa = False
    m.pos_pintura = mil.camuflagem
    chassi(m)
    carga(m)
    tanque(m)
    gerador(m)
    cozinha(m)
    torre(m)
    seta(m)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    gc.rodas_eixos(m, X_RODA, [EIXO], raio=RAIO, largura=5)
    return m


META["notas"] = (
    "REBOQUE DE UM EIXO (a frente 4C): o estrado de z -16 a 22 (o topo em y 14), a lança até o olhal em z -44 (y 8,5 a 10,5), o eixo em z 6 "
    "(raio 6). Os corpos são os acessórios (um de cada vez; a lona só com a carga). A torre em pé sobe até y 109 (só desenho). Não amassa."
)
