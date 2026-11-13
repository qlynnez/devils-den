# -*- coding: utf-8 -*-
"""O CAMINHÃO FORA DE ESTRADA (a decoração parte 3, a frente 1C, 18/10/2026; a linha `caminhao_fora_de_estrada` da lista, IN 36: o
caminhão rígido da mina, de 40 t, com o NÚMERO DA FROTA pintado, a resposta 1 do dono). Proposta do agente; a palavra final é a foto
no jogo. Nenhuma letra nem nome de marca (a regra do dono); o número da frota, sim (os números valem em qualquer lugar).

- a FRENTE: o para-choque alto, o nariz do radiador com a grade, o motor atrás dele entre as rodas da frente, o DECK de cima (a
  passarela) por cima das rodas, o guarda-corpo, a escada vertical na ponta esquerda e os faróis debaixo do deck;
- a CABINE à esquerda do deck, com os vidros em volta, e os armários do filtro de ar à direita;
- a CAÇAMBA (a cor 2): o piso, os lados com as nervuras por fora, o rebordo, a parede da frente e a CANOPLA que cobre a cabine e o
  deck, o rabo levantado atrás; as vigas de baixo e os dois cilindros do basculamento;
- o chassi, o eixo de trás, os tanques de diesel e do hidráulico dos lados; as rodas GIGANTES (raio 15: 1,9 m), a dupla atrás;
- os ACESSÓRIOS (a chance da ficha é 0: quem liga é o lugar, NaMineradora): a CARGA de rachão na caçamba (o carregado) e o NÚMERO DA
  FROTA, os algarismos pintados em dois grupos de dez (as dezenas "frota_d0" a "frota_d9" e as unidades "frota_u0" a "frota_u9": o
  número de 1 a 99 liga um de cada, ou só a unidade), nos dois lados da caçamba e no para-choque, na ordem de quem lê de fora.

Medidas: 140 x 64 x 62 px (8,75 x 4 x 3,9 m). Não amassa. Não tem portas (os grupos das portas e o porta-malas são vazios).

A BASE 9 (a frente 3C, 31/10/2026; os cubos de antes, na mesma ordem: a textura sai igual): a CAÇAMBA com a canopla no grupo "basculante",
presa atrás (o pivô no rabo dela): a caçamba BASCULADA (Mecanismo.Base9.basculada) sobe a frente; os algarismos dos lados da caçamba no
"extra_frota_*__b9", filho dela (o jogo liga com o acessório: o do para-choque fica no "extra_frota_*"); o pneu da frente esquerda no
"falta_0" (o caminhão SEM UM PNEU, com o eixo no CALÇO: o acessório "pneu_calco", o novo, depois dos de antes; o pneu gigante da 3O no chão
ao lado é do NaMineradora3C).

A 2ª PARTE DA 4C (12/11/2026; o corte da 1C: "na oficina sem os pneus de trás, nos cavaletes"): os quatro pneus de trás no "falta_1" e o
acessório "tras_nos_cavaletes" (os dois cavaletes debaixo do eixo de trás e os cubos das rodas à mostra; o nome depois de "pneu_calco": o
bit 22, abaixo do 24 dos aviões); o caminhão da oficina e os pneus gigantes de pé encostados na parede são do OficinaDaMina4C2. Não amassa
(o corte da 1C fica: as formas do lab/amassados.py nascem das peças dos carros e da frente reta, e a caçamba do fora de estrada é da base 9).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

MEIO = 32
L = 70
RAIO = 15
X_RODA = 27
LARGURA_RODA = 10
EIXOS = (-42, 30)
TINTA = "2E2C28"          # o número da frota: o preto de estêncil
FORA = 0.3                # o plano do número fica fora da face (como o adesivo dos amassados)

META = {
    "tipo": "CAMINHAO_FORA_DE_ESTRADA",
    "categoria": "MAQUINA",
    "comprimento": 140,
    "largura": 64,
    "perfil": [[-70, -38, 62], [-38, 66, 58], [66, 70, 36]],
    "alturaMaxima": 62,
    "eixoFrente": -42,
    "eixoTras": 30,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 40.0,
    "amassa": False,
    "fundoSemRodas": 10,
    "extras": dict({"carga": 0.0, "pneu_calco": 0.0, "tras_nos_cavaletes": 0.0}, **{f"frota_{p}{d}": 0.0 for p in "du" for d in range(10)}),
}


def numero(m, nome, grupo, face, plano, retangulo, digito):
    """Um algarismo pintado num plano a FORA px da face (o molde do _militar.numero): 'face' a face que se vê, 'plano' a coordenada da
    face da peça e 'retangulo' os dois outros eixos ((a0, a1), (b0, b1)) na ordem x, y, z sem o eixo do plano."""
    eixo = {"l": 0, "o": 0, "n": 2, "s": 2}[face]
    sinal = 1 if face in ("l", "s") else -1
    p = plano + sinal * FORA
    outros = [i for i in range(3) if i != eixo]
    de = [0.0, 0.0, 0.0]
    ate = [0.0, 0.0, 0.0]
    de[eixo] = ate[eixo] = p
    for i, (a, b) in zip(outros, retangulo):
        de[i], ate[i] = a, b
    faces = {f: "nada" for f in "nslocb"}
    faces[face] = f"nada+numero:{TINTA}:{digito}"
    m.cubo(nome, tuple(de), tuple(ate), "nada", faces=faces, grupo=grupo)


def modelo():
    m = gc.Modelo("caminhao_fora_de_estrada", lado=512)
    m.amassa = False
    # ---------------------------------------------------------------- o chassi, os eixos e os tanques
    for ld, x in (("e", -12), ("d", 6)):
        gc.seg(m, f"longarina_{ld}", (x, 10, -64), (x + 6, 18, 62), "aco_escuro", passo=48)
    m.cubo("eixo_tras", (-22, 13, 27), (22, 17, 33), "aco_escuro")
    m.cubo("eixo_frente", (-20, 13, -45), (20, 17, -39), "aco_escuro")
    m.cubo("tanque_diesel", (-30, 14, -24), (-14, 28, -6), faces={"b": "chassi"})
    m.cubo("tanque_hidraulico", (14, 14, -24), (30, 28, -6), faces={"b": "chassi"})
    for ld, x in (("e", -12), ("d", 8)):
        m.cubo(f"lanterna_{ld}", (x, 14, 62), (x + 4, 16, 63), "lanterna")
    # ---------------------------------------------------------------- a frente: o para-choque, o nariz, o motor, o deck
    m.cubo("para_choque", (-28, 6, -69), (28, 16, -65), faces={"b": "chassi", "s": "chassi"})
    m.cubo("nariz", (-14, 16, -68), (14, 40, -46), faces={"n": "radiador", "b": "chassi"})
    m.cubo("motor", (-10, 18, -46), (10, 32, -30), "motor")
    m.cubo("deck", (-32, 40, -69), (32, 42, -40), "aco_escuro", faces={"c": "grade"})
    for k, (x, z) in enumerate(((-32, -69), (30, -69), (-32, -42), (30, -42))):
        m.cubo(f"pe_do_deck_{k}", (x, 30, z), (x + 2, 40, z + 2), "aco_escuro")
    m.cubo("guarda_corpo", (-31, 46, -69), (31, 47, -68), "aco_escuro")
    for k, x in enumerate((-31, -16, 15, 30)):
        m.cubo(f"guarda_corpo_pe_{k}", (x, 42, -69), (x + 1, 46, -68), "aco_escuro")
    for ld, x in (("e", -31), ("d", 30)):
        m.cubo(f"guarda_corpo_lado_{ld}", (x, 46, -68), (x + 1, 47, -42), "aco_escuro")
    # a escada vertical na ponta esquerda, do chão ao deck
    for k, x in enumerate((-31, -26)):
        m.cubo(f"escada_trilho_{k}", (x, 2, -70), (x + 1, 46, -69), "aco_escuro")
    for k, y in enumerate(range(4, 40, 5)):
        m.cubo(f"escada_degrau_{k}", (-30, y, -70), (-26, y + 1, -69), "aco")
    for ld, x in (("e", -28), ("d", 22)):
        m.cubo(f"farol_{ld}", (x, 35, -69), (x + 6, 39, -68), "plastico", faces={"n": "farol"})
    # ---------------------------------------------------------------- a cabine à esquerda e os armários à direita
    m.cubo("cabine_baixo", (-30, 42, -64), (-10, 48, -42), faces={"b": "chassi"})
    m.cubo("cabine_vidro", (-30, 48, -64), (-10, 58, -42), "pintura", faces={"n": "vidro", "s": "vidro", "l": "vidro", "o": "vidro",
                                                                              "b": "nada"})
    m.cubo("cabine_teto", (-30, 58, -64), (-10, 59, -42), faces={"b": "nada"})
    m.cubo("armario", (12, 42, -66), (30, 52, -48), faces={"b": "nada", "o": "pintura+faixa:2E2C28:2:3"})
    m.cubo("filtro_de_ar", (14, 52, -64), (20, 56, -58), "aco")
    # ---------------------------------------------------------------- a caçamba (a cor 2) e a canopla, no "basculante" (a base 9)
    m.grupo("basculante", (0, 32, 70))
    antes = len(m.cubos)
    gc.seg(m, "cacamba_piso", (-31, 32, -38), (31, 34, 66), "pintura2", {"b": "chassi"}, passo=26)
    for ld, x in (("e", -31), ("d", 30)):
        gc.seg(m, f"cacamba_lado_{ld}", (x, 34, -38), (x + 1, 56, 66), "pintura2", {"l" if ld == "e" else "o": "interior"}, passo=26)
        xr = x - 1 if ld == "e" else x + 1
        gc.seg(m, f"cacamba_rebordo_{ld}", (min(x, xr), 56, -38), (max(x, xr) + 1, 58, 66), "pintura2", passo=26)
        for k, z in enumerate((-36, -4, 18, 40, 62)):
            m.cubo(f"nervura_{ld}{k}", (xr, 34, z), (xr + 1, 56, z + 2), "pintura2", {"l" if ld == "e" else "o": "nada"})
    m.cubo("cacamba_frente", (-31, 34, -40), (31, 60, -38), "pintura2")
    m.cubo("canopla", (-32, 60, -70), (32, 62, -38), "pintura2")
    m.cubo("cacamba_rabo", (-31, 32, 66), (31, 36, 70), "pintura2", {"b": "chassi"})
    for c in m.cubos[antes:]:
        c["grupo"] = "basculante"
    for ld, x in (("e", -24), ("d", 20)):
        gc.seg(m, f"viga_{ld}", (x, 30, -36), (x + 4, 32, 64), "aco_escuro", passo=48)
        xc = -20 if ld == "e" else 16
        m.cubo(f"cilindro_{ld}", (xc, 18, -36), (xc + 4, 32, -32), "aco")
    # ---------------------------------------------------------------- a carga de rachão (o carregado)
    m.grupo("extra_carga", (0, 0, 0))
    for k, (mx, z0, z1, a, b) in enumerate(((29, -36, 62, 34, 44), (22, -28, 52, 44, 50), (14, -16, 36, 50, 54))):
        gc.seg(m, f"carga_{k}", (-mx, a, z0), (mx, b, z1), "rachao", {"b": "nada"}, grupo="extra_carga", passo=34)
    # ---------------------------------------------------------------- o número da frota: as dezenas e as unidades
    # (o lado esquerdo se lê da frente para trás; o direito, de trás para a frente; a frente, da direita do caminhão para a esquerda)
    lados = {"d": ((-32, -20), (-18, -6)), "u": ((-18, -6), (-32, -20))}
    for pos in "du":
        for d in range(10):
            g = f"extra_frota_{pos}{d}"
            m.grupo(g, (0, 0, 0))
            ze, zd = lados[pos]
            # os dos lados da caçamba no __b9, filho do basculante (sobem com ela)
            m.grupo(g + "__b9", (0, 32, 70), pai="basculante")
            numero(m, f"frota_{pos}{d}_e", g + "__b9", "o", -MEIO + 1, ((38, 54), ze), d)
            numero(m, f"frota_{pos}{d}_d", g + "__b9", "l", MEIO - 1, ((38, 54), zd), d)
            xs = (2, 10) if pos == "d" else (-10, -2)
            numero(m, f"frota_{pos}{d}_f", g, "n", -L + 1, (xs, (7, 15)), d)
    # ---------------------------------------------------------------- as rodas gigantes (a dupla atrás)
    gc.rodas_eixos(m, X_RODA, EIXOS, raio=RAIO, largura=LARGURA_RODA, duplas=(1,))
    # a base 9: o pneu da frente esquerda no falta_0 (o sem pneu) e o calço debaixo da ponta do eixo (o acessório pneu_calco)
    m.grupo("falta_0", (0, 0, 0), pai="rodas")
    for c in m.cubos:
        if c["nome"] == "roda_00e":
            c["grupo"] = "falta_0"
    m.grupo("extra_pneu_calco", (0, 0, 0))
    xc = -X_RODA
    # (nenhuma face no plano das do pneu, que ele substitui: o TrensTest confere)
    m.cubo("calco_baixo", (xc - 4.5, 0.1, EIXOS[0] - 6.5), (xc + 4.5, 6, EIXOS[0] + 6.5), "madeira_de_pallet", faces={"b": "nada"}, grupo="extra_pneu_calco")
    m.cubo("calco_meio", (xc - 3.5, 6, EIXOS[0] - 5.5), (xc + 3.5, 11, EIXOS[0] + 5.5), "madeira_de_pallet", grupo="extra_pneu_calco")
    m.cubo("calco_cima", (xc - 2.5, 11, EIXOS[0] - 3.5), (xc + 2.5, 14, EIXOS[0] + 3.5), "madeira_de_pallet", grupo="extra_pneu_calco")
    # a 2ª parte da 4C (12/11/2026; a lista: "na oficina sem os pneus de trás, nos cavaletes"): os quatro pneus de trás (a dupla de cada lado)
    # e as caixas de roda deles no "falta_1" (o caminhão da oficina da mina, OficinaDaMina4C2, os esconde) e, no acessório "tras_nos_cavaletes" (o novo, depois dos de
    # antes na ordem alfabética: os bits de antes não andam), os dois CAVALETES debaixo do eixo de trás, onde ficava o pneu de dentro (a base
    # larga, as pernas, a coluna de aço e a sela, que entra 1 px no eixo: nenhuma face no plano da de baixo dele), e o CUBO DA RODA à mostra na
    # ponta do eixo (o flange que segurava a dupla). Os cubos novos vão depois de todos (os de antes, na mesma ordem: a pintura igual); nenhuma
    # face no plano das do pneu de dentro (11,5 e 21,5), do de fora (22 e 32), do aro (15,5 e 18,5) nem das longarinas (o TrensTest confere)
    m.grupo("falta_1", (0, 0, 0), pai="rodas")
    for c in m.cubos:
        # (as caixas de roda de trás saem junto: sem o pneu em volta, a chapa preta delas ficava à mostra, uma placa até 3 px do chão)
        if c["nome"] in ("roda_10e", "roda_11e", "roda_10d", "roda_11d", "caixa_de_roda_1e", "caixa_de_roda_1d"):
            c["grupo"] = "falta_1"
    m.grupo("extra_tras_nos_cavaletes", (0, 0, 0))
    zt = EIXOS[1]
    cavalete = "cor:B4472C"   # o vermelho-alaranjado gasto do cavalete de oficina (a tinta com o desbote, a sujeira e a ferrugem da pintura)
    for ld, sx in (("e", -1), ("d", 1)):
        xm = sx * 16.75
        m.cubo(f"cavalete_base_{ld}", (xm - 4.5, 0.1, zt - 4.75), (xm + 4.5, 2, zt + 4.75), cavalete, faces={"b": "nada"},
               grupo="extra_tras_nos_cavaletes")
        m.cubo(f"cavalete_pernas_{ld}", (xm - 3.25, 2, zt - 3.25), (xm + 3.25, 6, zt + 3.25), cavalete, faces={"b": "nada"},
               grupo="extra_tras_nos_cavaletes")
        m.cubo(f"cavalete_coluna_{ld}", (xm - 1.5, 6, zt - 1.5), (xm + 1.5, 11.5, zt + 1.5), "aco", faces={"b": "nada"},
               grupo="extra_tras_nos_cavaletes")
        m.cubo(f"cavalete_sela_{ld}", (xm - 2.75, 11.5, zt - 2.75), (xm + 2.75, 14, zt + 2.75), cavalete, faces={"b": "nada"},
               grupo="extra_tras_nos_cavaletes")
        xa, xb = sorted((sx * 21.7, sx * 24.3))
        m.cubo(f"cubo_da_roda_{ld}", (xa, 9, zt - 5), (xb, 21, zt + 5), "aco_escuro", grupo="extra_tras_nos_cavaletes")
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
