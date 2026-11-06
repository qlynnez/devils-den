# -*- coding: utf-8 -*-
"""O AUTO-ESCADA (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.2, `auto_escada`, EM 36): o caminhão da escada mecânica
dos bombeiros, 168 x 40 px (10,5 x 2,5 m), sem palavra escrita. Proposta do agente, para o dono julgar nas fotos.

- a CABINE DUPLA vermelha do caminhão de bombeiro (a frente chata, a faixa na cor 2, a CHAMA nas portas: o material do gerador), 3 eixos (o
  de trás duplo, os dois de trás em tandem);
- o CORPO: os armários baixos de persiana dos dois lados (fechados: as persianas que abrem são as do bombeiro e do auto-resgate), o piso de
  chapa em cima e as quatro CAIXAS DAS SAPATAS (as sapatas recolhidas);
- a MESA GIRATÓRIA atrás (a "casa" da base 9: o giro em yRot) com o pé da escada, as orelhas da dobradiça e o console do operador;
- a ESCADA de 4 lances de aço (o de baixo, na "junta_lanca": a elevação, xRot; e os três que correm, "lance_1" a "lance_3", um dentro do outro:
  a EXTENSÃO da base 9, Mecanismo.Base9.extensao), recolhida deitada em cima do caminhão, a ponta apoiada no berço da cabine; o último lance
  na "junta_braco" (a "erguida e torta": o lance dobrado pendurado); o CESTO na ponta ("extra_cesto", na "junta_cacamba": fica de nível);
- a escada inteira mora na "falta_0" (a partida: a escada some e os lances ficam na rua, as PECA_LANCE_DE_ESCADA);
- as SAPATAS BAIXADAS ("extra_sapatas_baixadas"): as quatro vigas para fora, as pernas e as patas no chão.

A escada é SÓ DESENHO (o META "foraDaCaixa": a colisão é a do caminhão; erguida, ela passa dos 10 m: a exceção do raio, TipoDeCarro.desenho).
Não amassa nesta onda (como o fora de estrada e o carro-forte). Nada aceso: o giroflex apagado.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402

MEIO = 20
L = 84
EIXOS = [-64, 38, 56]
Z_CAB = -48                 # a parede de trás da cabine
Y_DECK = 36                 # o piso em cima do corpo
# a mesa giratória (o pivô da casa) e a dobradiça do pé da escada (o pivô da junta_lanca)
PIVO_CASA = (0, Y_DECK, 48)
PIVO_LANCA = (0, 46, 54)
# a escada: o lance de baixo (do pé, z 54, até a ponta, z -76) e os três que correm (cada um mais estreito, um pouco mais curto, dentro do de
# antes); a extensão de cada um é um terço da Base9.extensao (até 120 px cada: 30 m com tudo)
LANCE_BASE = (54, -76, 10, 46, 52)          # (z do pé, z da ponta, a meia largura dos trilhos, y de baixo, y de cima)
LANCES = ((50, -75, 8.5, 46.5, 51), (46, -74, 7, 47, 50), (42, -73, 5.5, 47.5, 49))

META = {
    "tipo": "AUTO_ESCADA",
    "categoria": "MAQUINA",
    "comprimento": 168,
    "largura": 40,
    "eixoFrente": EIXOS[0],
    "eixoTras": 47,
    "raio": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 18.0,
    "amassa": False,
    "fundoSemRodas": 5,
    "extras": {"cesto": 0.0, "giroflex": 0.0, "sapatas_baixadas": 0.0},
    "foraDaCaixa": ["casa"],
    # o cesto sobe com a escada: sem o trecho do perfil (a colisão do caminhão não muda com ele)
    "semPerfil": ["cesto"],
    # a exceção do raio (a base 9): até onde a escada erguida e estendida vai (px, da origem); o cesto na ponta
    "desenho": 560,
    "cores": [["A0342A", 70], ["8E2E28", 20], ["B8B848", 10]],
    "cores2": [["D8D6CE", 75], ["C8A640", 25]],
    "notas": "",
}


def parede(m, nome, z0, z1, y0, y1, material="pintura", grupo="carro", recuo=0.0, passo=16):
    """Um painel do lado (1 px), nos dois lados, em pedaços de até 'passo' px; 'grupo' com LADO vira a porta do lado."""
    for ld, x, interno in (("e", -MEIO + recuo, "l"), ("d", MEIO - 1 - recuo, "o")):
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        gc.seg(m, f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, {interno: "interior"}, g, passo=passo)


def cabine(m):
    """A cabine dupla do caminhão de bombeiro (o desenho do bombeiro.py, de z -84 a -48): a frente chata, o para-brisa, a testa e o teto na
    cor 2, as portas da frente com a chama, a cabine da tripulação, o radiador atrás da grade."""
    meio = MEIO
    zf = -L
    m.cubo("para_choque_f", (-meio, 5, zf), (meio, 10, zf + 1), "plastico")
    m.cubo("frente", (-meio, 8, zf + 1), (meio, 24, zf + 2), faces={"n": "frente", "s": "interior"})
    for ld, x in (("e", -meio), ("d", meio - 2)):
        m.cubo(f"coluna_frente_{ld}", (x, 24, zf + 1), (x + 2, 38, zf + 2))
    m.cubo("para_brisa", (-meio + 2, 24, zf + 1.5), (meio - 2, 38, zf + 1.5), "vidro")
    m.cubo("testa", (-meio, 38, zf + 1), (meio, 44, zf + 2), "pintura2", faces={"s": "interior"})
    gc.seg(m, "teto_cabine", (-meio, 43, zf + 2), (meio, 44, Z_CAB), "pintura2", {"b": "interior"}, passo=18)
    m.cubo("radiador", (-7, 10, zf + 3), (7, 22, zf + 4), "aco_escuro", faces={"n": "radiador", "s": "nada"})
    # o miolo de baixo 0,5 px para dentro da lataria do lado (x 19): o aro da roda da frente (x 16 a 19) não divide o plano com ele
    m.cubo("cabine_baixo", (-meio + 1.5, 8, zf + 4), (meio - 1.5, 17, Z_CAB), "chassi", faces={"c": "interior"})
    m.cubo("cabine_fundo", (-meio + 1, 17, Z_CAB - 1), (meio - 1, 43, Z_CAB), "interior")
    # as quinas do lado atrás da chapa da frente (a frente, as colunas e a testa vão de z -83 a -82: nada no mesmo plano)
    parede(m, "quina_baixo", zf + 2, zf + 4, 8, 17)
    parede(m, "quina", zf + 2, zf + 4, 17, 40)
    parede(m, "degrau", zf + 4, zf + 9, 8, 17, "escada")
    # a borda de cima do lado, embaixo do teto (o teto vai de y 43 a 44, de lado a lado) e atrás da testa
    parede(m, "cabine_borda", zf + 2, Z_CAB, 40, 43, "pintura2", passo=18)
    zp0, zp1 = zf + 4, zf + 20
    m.grupo("porta_esquerda", (-meio, 28, zp0))
    m.grupo("porta_direita", (meio, 28, zp0))
    parede(m, "porta_faixa", zp0, zp1, 17, 20, "pintura2", grupo="porta_LADO", recuo=0.2)
    parede(m, "porta_painel", zp0, zp1, 20, 25, grupo="porta_LADO", recuo=0.2)
    parede(m, "porta_coluna", zp1 - 1, zp1, 25, 38, grupo="porta_LADO", recuo=0.2)
    parede(m, "porta_alto", zp0, zp1, 38, 40, grupo="porta_LADO", recuo=0.2)
    m.cubo("vidro_porta_e", (-meio + 0.5, 25, zp0), (-meio + 0.5, 38, zp1 - 1), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, 25, zp0), (meio - 0.5, 38, zp1 - 1), "vidro", grupo="porta_direita")
    m.cubo("chama_e", (-meio, 17, zp0 + 4), (-meio, 25, zp0 + 12), "nada", faces={"o": "chama"}, grupo="porta_esquerda")
    m.cubo("chama_d", (meio, 17, zp0 + 4), (meio, 25, zp0 + 12), "nada", faces={"l": "chama"}, grupo="porta_direita")
    parede(m, "tripulacao_baixo", zp1, Z_CAB, 8, 17)
    parede(m, "tripulacao_faixa", zp1, Z_CAB, 17, 20, "pintura2")
    parede(m, "tripulacao_painel", zp1, Z_CAB, 20, 25)
    parede(m, "tripulacao_coluna_b", zp1, zp1 + 1, 25, 38)
    parede(m, "tripulacao_coluna_c", Z_CAB - 1, Z_CAB, 25, 38)
    parede(m, "tripulacao_alto", zp1, Z_CAB, 38, 40)
    m.cubo("vidro_tripulacao_e", (-meio + 0.5, 25, zp1 + 1), (-meio + 0.5, 38, Z_CAB - 1), "vidro")
    m.cubo("vidro_tripulacao_d", (meio - 0.5, 25, zp1 + 1), (meio - 0.5, 38, Z_CAB - 1), "vidro")
    gc.bancos(m, 17, -73, -60, meio)
    # o berço da ponta da escada, em cima da cabine (a escada recolhida apoia nele: nada no ar)
    for ld, x0 in (("e", -11), ("d", 9)):
        m.cubo(f"berco_pe_{ld}", (x0, 44, -71), (x0 + 2, 46, -67), "aco_escuro")
    m.cubo("berco_trav", (-9, 45, -70), (9, 46, -68), "aco_escuro")


def corpo(m):
    """O corpo: o piso de chapa, os armários de persiana dos dois lados entre os montantes, a faixa na cor 2, a saia e as caixas das sapatas."""
    meio = MEIO
    # o piso 0,5 px para dentro da lataria (o aro das rodas de trás) e até a traseira (z 83: a traseira é de 83 a 84)
    gc.seg(m, "piso_corpo", (-meio + 1.5, 8, Z_CAB), (meio - 1.5, 9, L - 1), "chassi", {"c": "interior"}, passo=24)
    gc.seg(m, "deck", (-meio, Y_DECK - 1, Z_CAB), (meio, Y_DECK, L), "aco", {"b": "interior"}, passo=24)
    for k, (a, b) in enumerate(((Z_CAB, -44), (-36, 64), (72, L))):
        parede(m, f"saia{k}", a, b, 8, 14)
    parede(m, "faixa", Z_CAB, L, 14, 17, "pintura2")
    montantes = (Z_CAB, -22, 4, 28, 60, L - 1)
    for i in range(len(montantes) - 1):
        a, b = montantes[i] + 1, montantes[i + 1]
        parede(m, f"persiana_{i}", a, b, 17, Y_DECK - 1, "persiana")
    for z in montantes:
        parede(m, f"montante_{z}", z, z + 1, 17, Y_DECK - 1)
    m.cubo("traseira", (-meio + 1, 5, L - 1), (meio - 1, Y_DECK - 1, L), faces={"s": "traseira", "n": "interior"})
    # as caixas das sapatas recolhidas (as quatro, nos cantos do corpo, embaixo da faixa)
    for ld, x0, face in (("e", -meio, "o"), ("d", meio - 1, "l")):
        for k, z in enumerate((-44, 64)):
            m.cubo(f"sapata_caixa_{ld}{k}", (x0, 8, z), (x0 + 1, 14, z + 8), "aco_escuro", faces={face: "cor:3A3C3A+listras:C8A640"})
    m.cubo("eixo_frente", (-15, 5, EIXOS[0] - 2), (15, 8, EIXOS[0] + 2), "chassi")
    for k, z in enumerate(EIXOS[1:]):
        m.cubo(f"eixo_tras_{k}", (-15, 5, z - 2), (15, 8, z + 2), "chassi")


def lance(m, nome, grupo, z_pe, z_ponta, meia, y0, y1):
    """Um lance da escada (só desenho): os dois trilhos de treliça (1 px de grossura) e os degraus de grade entre eles, no fundo."""
    for ld, x in (("e", -meia - 1), ("d", meia)):
        gc.seg(m, f"{nome}_trilho_{ld}", (x, y0, z_ponta), (x + 1, y1, z_pe), "aco", grupo=grupo, passo=26)
    gc.seg(m, f"{nome}_degraus", (-meia, y0, z_ponta), (meia, y0 + 1, z_pe), "escada", faces={"b": "escada"}, grupo=grupo, passo=26)


def escada(m):
    """A mesa giratória (a casa), a escada (a falta_0: a escada inteira some na partida), a junta da lança, os lances, o cesto."""
    m.grupo("casa", PIVO_CASA)
    # a mesa em cruz: o miolo e os dois braços da frente e de trás (pedaços que não se cobrem: nada no mesmo plano)
    m.cubo("mesa", (-12, Y_DECK, 38), (12, Y_DECK + 3, 58), "aco_escuro", grupo="casa")
    m.cubo("mesa_f", (-8, Y_DECK, 34), (8, Y_DECK + 3, 38), "aco_escuro", grupo="casa")
    m.cubo("mesa_t", (-8, Y_DECK, 58), (8, Y_DECK + 3, 62), "aco_escuro", grupo="casa")
    m.cubo("console", (12, Y_DECK + 3, 38), (17, Y_DECK + 9, 44), "aco", faces={"n": "cor:3A3C3A"}, grupo="casa")
    # as orelhas da dobradiça por fora dos trilhos do lance de baixo (x 10 a 11): encostadas, sem dividir o plano
    for ld, x0 in (("e", -13), ("d", 11)):
        m.cubo(f"orelha_{ld}", (x0, Y_DECK + 3, 50), (x0 + 2, PIVO_LANCA[1] + 2, 58), "pintura", grupo="casa")
    m.grupo("falta_0", PIVO_LANCA, pai="casa")
    m.grupo("junta_lanca", PIVO_LANCA, pai="falta_0")
    zp, zt, meia, y0, y1 = LANCE_BASE
    lance(m, "base", "junta_lanca", zp, zt, meia, y0, y1)
    m.cubo("pe_da_escada", (-meia - 1, y0 - 2, zp - 6), (meia + 1, y0, zp), "aco_escuro", grupo="junta_lanca")
    pai = "junta_lanca"
    for k, (zp, zt, meia, y0, y1) in enumerate(LANCES, 1):
        if k == 3:
            # o último lance pende da ponta do de antes (a junta do braço: a erguida e torta)
            zt2 = LANCES[1][1]
            m.grupo("junta_braco", (0, LANCES[1][3], zt2), pai=pai)
            pai = "junta_braco"
        g = f"lance_{k}"
        m.grupo(g, (0, y0, zp), pai=pai)
        lance(m, f"lance{k}", g, zp, zt, meia, y0, y1)
        pai = g
    # o cesto na ponta do último lance (a junta da caçamba: fica de nível). Recolhida, a ponta do último lance (z -73) fica dentro do lance de
    # baixo (até z -76): o cesto mora na frente dele (de z -85 a -76, 1 px além da frente da cabine, por cima dela), no nível do último lance
    # (o piso em y 47,5), preso na ponta pelo suporte; aberto em cima (o corrimão nos lados, na frente e atrás)
    zt = LANCES[-1][1]
    y = LANCES[-1][3]
    zc = LANCE_BASE[1]
    m.grupo("junta_cacamba", (0, y, zt), pai=pai)
    m.grupo("extra_cesto", (0, y, zt), pai="junta_cacamba")
    g = "extra_cesto"
    m.cubo("cesto_suporte", (-2, y, zc), (2, y + 1, zt), "aco_escuro", grupo=g)
    m.cubo("cesto_piso", (-9, y, zc - 9), (9, y + 1, zc), "grade_aco", grupo=g)
    for ld, x in (("e", -9), ("d", 8)):
        m.cubo(f"cesto_lado_{ld}", (x, y + 1, zc - 9), (x + 1, y + 9, zc), "grade_aco", grupo=g)
    m.cubo("cesto_frente", (-8, y + 1, zc - 9), (8, y + 9, zc - 8), "grade_aco", grupo=g)
    m.cubo("cesto_corrimao", (-8, y + 8, zc - 1), (8, y + 9, zc), "aco", grupo=g)


def acessorios(m):
    """As sapatas baixadas (as vigas para fora, as pernas, as patas no chão) e o giroflex da cabine."""
    g = "extra_sapatas_baixadas"
    m.grupo(g, (0, 0, 0))
    for ld, s in (("e", -1), ("d", 1)):
        for k, z in enumerate((-44, 64)):
            xa, xb = sorted((s * 21, s * 34))
            m.cubo(f"sapata_viga_{ld}{k}", (xa, 10, z + 1), (xb, 13, z + 7), "aco", grupo=g)
            xp = s * 32
            xa, xb = sorted((xp, xp + s * 2))
            m.cubo(f"sapata_perna_{ld}{k}", (xa, 1, z + 3), (xb, 10, z + 5), "aco_escuro", grupo=g)
            xa, xb = sorted((xp - s * 2, xp + s * 4))
            m.cubo(f"sapata_pata_{ld}{k}", (xa, 0, z + 1), (xb, 1, z + 7), "aco_escuro", grupo=g)
    g = "extra_giroflex"
    m.grupo(g, (0, 44, 0))
    m.cubo("giroflex_e", (-16, 44, -82), (-4, 46, -78), "luz:B02A22", grupo=g)
    m.cubo("giroflex_meio", (-4, 44, -82), (4, 46, -78), "luz:E8E4D8", grupo=g)
    m.cubo("giroflex_d", (4, 44, -82), (16, 46, -78), "luz:B02A22", grupo=g)


def modelo():
    m = gc.Modelo("auto_escada", lado=512)
    m.abertura = META["abertura"]
    cabine(m)
    corpo(m)
    escada(m)
    acessorios(m)
    gc.grupos_vazios(m, "porta_malas")
    gc.rodas_eixos(m, MEIO - 3, EIXOS, raio=8, largura=5, duplas={2})
    # as caixas das rodas de trás em cima do piso do corpo (y 9: encostadas, sem dividir o plano); as da frente ficariam dentro do miolo de
    # baixo da cabine (escondidas, no plano de cima dele): saem
    m.cubos = [c for c in m.cubos if c["nome"] not in ("caixa_de_roda_0e", "caixa_de_roda_0d")]
    for c in m.cubos:
        if c["nome"].startswith("caixa_de_roda"):
            c["de"][1] = 9
    return m


META["notas"] = (
    "AUTO-ESCADA (a frente 4C): a cabine dupla de z -84 a -48, o corpo até z 84, a mesa giratória (casa) em (0, 36, 48), a dobradiça da "
    "escada (junta_lanca) em (0, 46, 54); a escada recolhida em cima, do pé (z 54) à ponta (z -76, no berço da cabine). Os lances lance_1 a "
    "lance_3 correm a extensão da base 9 (um terço cada); a junta_braco dobra o último; a junta_cacamba põe o cesto de nível. A escada é "
    "foraDaCaixa (a casa e os filhos): só desenho; a exceção do raio, o desenho 560. Abrem as portas da cabine (portas 3). Não amassa."
)
