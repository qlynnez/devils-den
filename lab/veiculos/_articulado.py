# -*- coding: utf-8 -*-
"""AJUDA do ÔNIBUS ARTICULADO (a 2ª parte da frente 4C, 12/11/2026; a lista, a linha `onibus_articulado`, RU 19; o dono: "o articulado vai
para a 2ª parte"). O "_" do nome: o gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são o
onibus_articulado.py (a CAIXA DA FRENTE, com o motorista) e o onibus_articulado_tras.py (a CAIXA DE TRÁS, com a SANFONA), DOIS TIPOS LIGADOS
como os vagões (a lista: "dois tipos ligados como os vagões, o engate adaptado à rua"): cada caixa é um veículo do jogo, com a colisão dela
no rumo dela (a Pegada de uma caixa reta só serve à caixa reta: o giro de até 20 graus no meio levaria a ponta de trás a 2,8 m da caixa de
um tipo só). O jogo (Articulados.java) põe a de trás com o pivô dela no pivô da da frente.

*** AS MEDIDAS (px; 16 por bloco; o ônibus de hoje é a régua: lab/veiculos/onibus.py) ***
O articulado de 18 m (288 px) dos corredores das metrópoles brasileiras: a caixa da frente de 150 px (o para-choque em z -75; o eixo da
frente em -37 e o do meio em +55, de rodas duplas), o PIVÔ (o anel giratório no piso, o meio da sanfona) 4 px atrás da ponta dela (z +79 na
caixa da frente), a SANFONA de 8 px à vista e a caixa de trás de 130 px (z -65 a +65 nela; o pivô em z -69; o eixo de trás em +13, de rodas
duplas, o motor atrás, como no ônibus de hoje). A largura e as alturas são as do ônibus de hoje (a saia de y 3 a 18, o friso, as janelas de
20 a 40, a testeira até 46; o teto de 45 a 46; o piso de 5 a 6).

*** A JUNTA (sem buraco nem face no mesmo plano) ***
A ponta de cada caixa no pivô é o ANEL (o batente de 2 px na cor 2, aberto no meio: a passagem dos passageiros) e a SANFONA mora na caixa de
trás, no grupo "casa" (a base 9: o giro da casa), com o pivô no pivô: o jogo a gira de -giro/2 em relação à de trás, e ela fica no MEIO do
ângulo entre as duas caixas. A sanfona é oca (as duas paredes e o teto de borracha preta canelada, o material "sanfona", e as DOBRAS em
relevo; o anel giratório no piso) e mais comprida que o vão: entra 5 px em cada caixa, por dentro do anel; com o giro de até 20 graus (10
de cada lado), a quina de fora sai no máximo 3,3 px do anel (fica dentro dele) e a de dentro entra mais 3,5 px (atrás da parede da caixa).
Os planos dela são de quarto e de meio px (x ±18,5 e ±19,25: ⛑ 12/11/2026, o TrensTest, de ±19,5 ela ficava no plano do vidro das janelas;
y 4,5 a 44,5), os das caixas são de px inteiros e o vidro, de ±19,5; as pontas (z ±9 do pivô) ficam dentro das
caixas, longe de qualquer face delas: nenhuma face no mesmo plano (o TrensTest acusa). No CANIVETE (a F6, 28/11/2026), a junta fecha
assim até ~27 graus: a parede de fora da sanfona inteira sai do anel a 27,2 graus e as faixas da rasgada a 28,4 (o Articulados vai até 27
até o dono decidir); acima de 22,6 graus as quinas das caixas se cruzam e a caixa da frente sobe 1/8 de px (os tetos fora do mesmo plano).

Sem letra, sem número, sem marca: o letreiro de itinerário apagado, como o do ônibus de hoje. Tudo é proposta do agente; a palavra final é
a foto no jogo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)

MEIO = 20                       # a meia largura (a do ônibus de hoje)
RAIO = 8                        # o raio das rodas
VIDRO_JANELA = "vidro+faixa:3A3A38:8:9"
# a caixa da frente (z de -75 a +75) e o pivô
FRENTE_Z0 = -75
FRENTE_Z1 = 75
PIVO_NA_FRENTE = 79
# a caixa de trás (z de -65 a +65) e o pivô
TRAS_Z0 = -65
TRAS_Z1 = 65
PIVO_NA_TRAS = -69
# a sanfona: a meia largura das paredes (de fora e de dentro), o alto, a meia profundidade (entra 5 px em cada caixa)
SANFONA_X1 = 19.25
SANFONA_X0 = 18.5
SANFONA_Y0 = 4.5
SANFONA_Y1 = 44.5
SANFONA_MEIA = 9
# o anel da ponta (o batente): de 2 px, a passagem de x -17 a 17, de y 6 a 42
ANEL = 2
PASSAGEM_X = 17
PASSAGEM_Y = (6, 42)


def painel(m, nome, lado, cortes, y0, y1, material="pintura", zona=None, grupo="carro"):
    """Um painel do lado (1 px de grossura) em pedaços entre os 'cortes' (z), como o do ônibus de hoje: as faces de dentro das juntas não
    pintam; a de dentro do ônibus é o interior."""
    x = -MEIO if lado == "e" else MEIO - 1
    interno = "l" if lado == "e" else "o"
    for i in range(len(cortes) - 1):
        f = {interno: "interior"}
        if i > 0:
            f["n"] = "nada"
        if i < len(cortes) - 2:
            f["s"] = "nada"
        m.cubo(f"{nome}_{lado}{i}", (x, y0, cortes[i]), (x + 1, y1, cortes[i + 1]), material, f, grupo, zona or f"lado_{lado}")


def janelas(m, lado, colunas, y0=20, y1=40):
    """As colunas (1 px, na cor 2) e o vidro (plano) entre elas, como as do ônibus de hoje."""
    x = -MEIO if lado == "e" else MEIO - 1
    xv = -MEIO + 0.5 if lado == "e" else MEIO - 0.5
    interno = "l" if lado == "e" else "o"
    for z in colunas:
        m.cubo(f"coluna_{lado}{z}", (x, y0, z), (x + 1, y1, z + 1), "pintura2", {interno: "interior"}, zona=f"lado_{lado}")
    for a, b in zip(colunas, colunas[1:]):
        if b - (a + 1) >= 2:
            m.cubo(f"janela_{lado}{a + 1}", (xv, y0, a + 1), (xv, y1, b), VIDRO_JANELA)


def porta(m, nome, grupo, a, b):
    """Uma porta do lado direito de DUAS FOLHAS que dobram para dentro (a regra das portas do ônibus de hoje, o dono, 07/10/2026; o
    TipoDeCarro.portasDobraveis): o grupo da porta não gira, as folhas '<grupo>_f0' (presa em a) e '_f1' (presa em b) giram na dobradiça da
    beira do vão, na face de dentro. Dentro, o degrau e o balaústre no meio do vão (fora do giro das folhas)."""
    x = MEIO - 1
    mz = (a + b) // 2
    m.grupo(grupo, (MEIO, 22, a))
    for k, (za, zb) in enumerate(((a, mz), (mz, b))):
        folha = f"{grupo}_f{k}"
        m.grupo(folha, (x, 22, a if k == 0 else b), pai=grupo)
        m.cubo(f"{nome}_f{k}_baixo", (x, 5, za), (MEIO, 12, zb), faces={"o": "interior"}, grupo=folha, zona="lado_d")
        m.cubo(f"{nome}_f{k}_alto", (x, 38, za), (MEIO, 40, zb), "pintura2", {"o": "interior"}, grupo=folha, zona="lado_d")
        for i, z in enumerate((za, zb - 1)):
            m.cubo(f"{nome}_f{k}_caixilho{i}", (x, 12, z), (MEIO, 38, z + 1), "plastico", grupo=folha)
        m.cubo(f"{nome}_f{k}_vidro", (MEIO - 0.5, 12, za + 1), (MEIO - 0.5, 38, zb - 1), "vidro", grupo=folha)
    m.cubo(f"{nome}_degrau", (MEIO - 6, 3, a), (MEIO - 1, 5, b), "chassi")
    m.cubo(f"{nome}_balaustre", (MEIO - 4, 6, mz - 0.5), (MEIO - 3, 45, mz + 0.5), "aco")


def anel(m, nome, z0, z1, dentro):
    """O ANEL da ponta da caixa no pivô (o batente de 2 px, de z0 a z1): os dois montantes de cima a baixo, a viga de cima e a soleira,
    abertos no meio (a passagem). 'dentro' é a face voltada para dentro da caixa (n ou s): o interior. A face de fora (a da sanfona) e as da
    passagem na cor 2."""
    fora = "s" if dentro == "n" else "n"
    for lado, x0, x1, interno in (("e", -MEIO, -PASSAGEM_X, "o"), ("d", PASSAGEM_X, MEIO, "l")):
        m.cubo(f"{nome}_montante_{lado}", (x0, 3, z0), (x1, 46, z1), "pintura2", {dentro: "interior"}, zona=f"lado_{lado}")
    m.cubo(f"{nome}_viga", (-PASSAGEM_X, PASSAGEM_Y[1], z0), (PASSAGEM_X, 46, z1), "pintura2", {dentro: "interior"}, zona="teto")
    m.cubo(f"{nome}_soleira", (-PASSAGEM_X, 3, z0), (PASSAGEM_X, PASSAGEM_Y[0], z1), "chassi", {fora: "chassi", "c": "plastico"})


def teto(m, cortes, escotilhas):
    """O teto na cor 1, em pedaços, com as escotilhas (como o do ônibus de hoje)."""
    for a, b in zip(cortes, cortes[1:]):
        if (a, b) in escotilhas:
            m.cubo(f"teto_{a}_e", (-MEIO + 1, 45, a), (-6, 46, b), faces={"b": "interior"}, zona="teto")
            m.cubo(f"escotilha_{a}", (-6, 45, a), (6, 46, b), "cor:8E8C86", faces={"b": "interior"}, zona="teto")
            m.cubo(f"teto_{a}_d", (6, 45, a), (MEIO - 1, 46, b), faces={"b": "interior"}, zona="teto")
        else:
            m.cubo(f"teto_{a}", (-MEIO + 1, 45, a), (MEIO - 1, 46, b), faces={"b": "interior"}, zona="teto")


def piso(m, cortes):
    for a, b in zip(cortes, cortes[1:]):
        m.cubo(f"piso_{a}", (-MEIO + 2, 5, a), (MEIO - 2, 6, b), "chassi", {"c": "plastico"})


def bancos(m, fileiras, vaos=()):
    """Os bancos duplos, de frente para a frente, nos dois lados ('fileiras': (z, y) de cada um); 'vaos' são os (a, b) das portas da
    direita, onde não há banco."""
    for lado, x0, x1 in (("e", -MEIO + 2, -5), ("d", 5, MEIO - 2)):
        for z0, y in fileiras:
            if lado == "d" and any(z0 + 6 > a - 2 and z0 < b + 2 for a, b in vaos):
                continue
            m.cubo(f"banco_{lado}{z0}", (x0, y, z0), (x1, y + 2, z0 + 5), "banco")
            m.cubo(f"encosto_{lado}{z0}", (x0, y + 2, z0 + 5), (x1, y + 11, z0 + 6), "banco")


def caixas_internas(m, eixos):
    # de x 8 a 17 (⛑ 12/11/2026, o TrensTest: de 9, a face de dentro da caixa ficava no plano do pneu de dentro da roda dupla)
    for lado, x0, x1 in (("e", -MEIO + 3, -8), ("d", 8, MEIO - 3)):
        for z0 in eixos:
            m.cubo(f"caixa_interna_{lado}{z0}", (x0, 6, z0 - 9), (x1, 17, z0 + 9), "interior")


def ar(m, z0, z1):
    """O AR-CONDICIONADO no teto (o do ônibus de hoje): a caixa de fibra e as grelhas dos ventiladores; de z0 a z1 (44 px)."""
    m.grupo("extra_ar", (0, 46, 0))
    cor = "cor:B4B2AA"
    m.cubo("ar_base", (-14, 46, z0), (14, 49, z1), cor, {"c": "motor"}, grupo="extra_ar")
    passos = ((1, 6, [(-13, 13)]), (6, 16, [(-13, -5), (5, 13)]), (16, 28, [(-13, 13)]), (28, 38, [(-13, -5), (5, 13)]), (38, 43, [(-13, 13)]))
    for i, (a, b, xs) in enumerate(passos):
        for j, (x0, x1) in enumerate(xs):
            m.cubo(f"ar_tampa_{i}{j}", (x0, 49, z0 + a), (x1, 50, z0 + b), cor, grupo="extra_ar")


def sanfona(m, pivo):
    """A SANFONA no grupo "casa" (o pivô no pivô, y 0): as duas paredes e o teto de borracha preta canelada (o material "sanfona": as dobras
    de 1 px), as DOBRAS em relevo (as três costelas à vista, meio px para fora, até a largura das caixas, no material dela) e o ANEL GIRATÓRIO do piso (a chapa de aço
    redonda em degraus). Oca: a passagem fica livre entre as caixas. Os planos são de meio px (nenhum no plano das caixas).

    A frente F6 da rota nova (28/11/2026): as paredes, o teto e as dobras moram no "falta_0" (filho da "casa": a base 9 o esconde, o bit 0
    das peças que faltam) e os restos da SANFONA RASGADA no acessório "sanfona_rasgada" (sanfona_rasgada, abaixo). Sem o bit e sem o
    acessório, o desenho é o de antes: o anel giratório fica na "casa" nos dois."""
    m.grupo("casa", (0, 0, pivo))
    m.grupo("falta_0", (0, 0, pivo), pai="casa")
    za, zb = pivo - SANFONA_MEIA, pivo + SANFONA_MEIA
    for lado, s in (("e", -1), ("d", 1)):
        xa, xb = sorted((s * SANFONA_X0, s * SANFONA_X1))
        m.cubo(f"sanfona_parede_{lado}", (xa, SANFONA_Y0, za), (xb, SANFONA_Y1 - 1, zb), "sanfona", grupo="falta_0")
    m.cubo("sanfona_teto", (-SANFONA_X1, SANFONA_Y1 - 1, za), (SANFONA_X1, SANFONA_Y1, zb), "sanfona", grupo="falta_0")
    # as dobras em relevo: só no vão à vista (de -3,5 a +3,5 do pivô), meio px de largura, meio px para fora das paredes e do teto (até a
    # largura das caixas: a ficha da de trás fica com 40 px)
    for k, dz in enumerate((-2.75, 0.25, 3.25)):
        z0, z1 = pivo + dz - 0.5, pivo + dz
        for lado, s in (("e", -1), ("d", 1)):
            xa, xb = sorted((s * SANFONA_X1, s * MEIO))
            m.cubo(f"sanfona_dobra_{k}{lado}", (xa, SANFONA_Y0 + 0.5, z0), (xb, SANFONA_Y1, z1), "sanfona", grupo="falta_0")
        m.cubo(f"sanfona_dobra_{k}c", (-MEIO, SANFONA_Y1, z0), (MEIO, SANFONA_Y1 + 0.5, z1), "sanfona", grupo="falta_0")
    # o anel giratório do piso: a chapa redonda (três chapas em degrau, a de cima menor) por cima do piso das duas caixas
    for k, (r, y0, y1) in enumerate(((15.5, 5.25, 6.25), (12.5, 6.25, 6.5), (6.5, 6.5, 6.75))):
        m.cubo(f"anel_giratorio_{k}", (-r, y0, pivo - min(r, SANFONA_MEIA - 0.75)), (r, y1, pivo + min(r, SANFONA_MEIA - 0.75)), "aco", grupo="casa")
    sanfona_rasgada(m, pivo)


# os planos da rasgada: de quarto de px, longe dos da inteira (x 18,5 e 19,25; o teto de 43,5 a 44,5; as dobras), dos das caixas (os px
# inteiros) e do vidro (19,5): as duas nunca aparecem juntas, mas o TrensTest não sabe disso
RASGADA_X0 = 18.25
RASGADA_X1 = 18.75
RASGADA_CIMA = 33.75            # a faixa de cima das paredes, até o teto
RASGADA_BAIXO = 9.25            # a faixa de baixo, de cima do piso até aqui
RASGADA_TETO = (43.25, 44.25)


def sanfona_rasgada(m, pivo):
    """A SANFONA RASGADA (a frente F6 da rota nova, 28/11/2026; o C5 da lista, "a sanfona rasgada"): o acessório "sanfona_rasgada" (a chance 0:
    quem liga é o Articulados, junto com o bit 0 das peças que faltam, que esconde a inteira). Os restos ficam no grupo
    "extra_sanfona_rasgada__b9", filho da "casa" (giram com ela, no meio do ângulo); o "extra_sanfona_rasgada" de fora fica vazio (o jogo liga
    os dois pelo mesmo bit). A borracha de 200 anos rasgada no vão à vista entre as caixas:
    - SEMPRE: a faixa de cima e a de baixo das duas paredes e a frente do teto;
    - os 5 PEDAÇOS que podem faltar (os bits 1 a 5 das peças que faltam, sorteados pelo Articulados: nenhuma rasgada igual à outra): a tira
      da frente da parede esquerda (falta_1), a aba descolada da DIREITA, pendurada da faixa de cima e aberta para dentro (falta_2), a tira do
      meio da parede direita (falta_3), o pedaço de trás do teto (falta_4) e o toco de uma dobra no alto da direita (falta_5; a revisão da F6,
      28/11/2026: nenhum detalhe em toda rasgada, a regra 6 do dono).
    A aba fica na direita, o lado de fora das dobras do mundo (o giro do mundo é positivo; a revisão da F6: na esquerda, o lado de dentro, ela
    atravessava a caixa de trás a partir de ~1 grau); o Articulados a esconde com o giro abaixo de -1 grau e na tombada (pedacosNaPose).
    Tudo preso: cada tira e a aba saem de uma faixa que sai da parede de antes. No canivete acima de ~28 graus, as faixas do lado de fora deixam
    de encostar nas caixas e a de baixo fica presa pela tira daquele lado: ali o Articulados mantém as duas tiras (nada solto no ar). Proposta
    do agente; a foto decide."""
    m.grupo("extra_sanfona_rasgada", (0, 0, pivo))
    g = "extra_sanfona_rasgada__b9"
    m.grupo(g, (0, 0, pivo), pai="casa")
    # as pontas a um quarto de px para dentro das da inteira (o TrensTest: as faces de z no plano das dela)
    za, zb = pivo - SANFONA_MEIA + 0.25, pivo + SANFONA_MEIA - 0.25
    for lado, s in (("e", -1), ("d", 1)):
        xa, xb = sorted((s * RASGADA_X0, s * RASGADA_X1))
        m.cubo(f"rasgada_cima_{lado}", (xa, RASGADA_CIMA, za), (xb, RASGADA_TETO[0], zb), "sanfona", grupo=g)
        m.cubo(f"rasgada_baixo_{lado}", (xa, SANFONA_Y0 + 0.25, za), (xb, RASGADA_BAIXO, zb), "sanfona", grupo=g)
    m.cubo("rasgada_teto_frente", (-RASGADA_X1, RASGADA_TETO[0], za), (RASGADA_X1, RASGADA_TETO[1], pivo - 0.75), "sanfona", grupo=g)
    # os pedaços que podem faltar
    m.grupo("falta_1", (0, 0, pivo), pai=g)
    m.cubo("rasgada_tira_e", (-RASGADA_X1, RASGADA_BAIXO, za), (-RASGADA_X0, RASGADA_CIMA, pivo - 1.25), "sanfona", grupo="falta_1")
    # a aba: a dobradiça no pé da faixa de cima da direita, aberta 22,5 graus para DENTRO (o giro em z do Blockbench, a mão direita: o - leva a
    # ponta de baixo para -x, para dentro; a reverificação da F6, 28/11/2026: aberta para fora, ela passava do meio-fio, sobre a calçada e o
    # banco do ponto)
    m.grupo("falta_2", (RASGADA_X1, RASGADA_CIMA, pivo), pai=g, rotacao=(0, 0, -22.5))
    m.cubo("rasgada_aba_d", (RASGADA_X0, 17.25, pivo + 0.25), (RASGADA_X1, RASGADA_CIMA, pivo + 3.75), "sanfona", grupo="falta_2")
    m.grupo("falta_3", (0, 0, pivo), pai=g)
    m.cubo("rasgada_tira_d", (RASGADA_X0, RASGADA_BAIXO, pivo - 2.25), (RASGADA_X1, RASGADA_CIMA, pivo + 1.75), "sanfona", grupo="falta_3")
    m.grupo("falta_4", (0, 0, pivo), pai=g)
    m.cubo("rasgada_teto_tras", (-RASGADA_X1, RASGADA_TETO[0], pivo + 2.25), (RASGADA_X1, RASGADA_TETO[1], zb), "sanfona", grupo="falta_4")
    # o toco da dobra do meio, no alto da direita (planos de quarto de px, fora dos das dobras inteiras)
    m.grupo("falta_5", (0, 0, pivo), pai=g)
    m.cubo("rasgada_dobra_d", (RASGADA_X1, RASGADA_CIMA + 0.25, pivo + 0.5), (19.75, RASGADA_TETO[0] - 0.25, pivo + 1.0), "sanfona", grupo="falta_5")
