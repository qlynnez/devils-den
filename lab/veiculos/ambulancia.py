# -*- coding: utf-8 -*-
"""A AMBULÂNCIA (M4a, os veículos novos; proposta do agente): o furgão de teto alto com o baú do paciente.
Sem palavra escrita ("sem palavras, sem país", pedido do dono). O que diz "ambulância" é a cor branca, a FAIXA
na cor 2 (a da cidade) embaixo, ao longo do lado e da traseira, e no alto do baú, a CRUZ VERMELHA no lado do baú e
no teto, o giroflex e a forma. ⛑ 07/10/2026 — no lugar da cruz ficava a linha do batimento (a cruz vermelha em
fundo branco é emblema protegido); o dono: "estamos tratando de um jogo quadrado para crianças. Não é necessário
usar o batimento cardíaco na ambulância; basta colocar a cruz vermelha".

- a frente curta (o capô baixo), o para-brisa reto e, em cima dele, a testa do teto alto;
- as portas da frente com o vidro; o baú comprido, com uma janela pequena de cada lado;
- atrás, as duas folhas: a da esquerda fica fechada, a da DIREITA abre de lado (porta_malas, a dobradiça
  em pé na quina da direita: TipoDeCarro.tampaDeLado), como a porta do baú do caminhão;
- dentro: os bancos da cabine, a divisória, a maca, o banco do lado e o armário;
- os ACESSÓRIOS (o jogo liga ou desliga por veículo): o giroflex (as luzes da frente e as das quinas de
  trás) e a caixa do ar no teto.

Medidas: 88 x 32 x 40 px sem os acessórios (5,5 x 2,0 x 2,5 m: o comprimento na escala 0,9 da frota);
com o giroflex, 42 de alto. As zonas dos amassados: a frente até a dobradiça da porta (z -34) abaixo da
cintura (y 13); a traseira de z 30 para trás, abaixo do teto alto; o teto é tudo de y 32 para cima (a
faixa do teto alto e a chapa); o resto do lado é lado_e / lado_d.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

MEIO = 16           # a metade da largura (px)
L = 44              # a metade do comprimento
CRUZ = "A8302A"        # a cruz vermelha, desbotada (fixa, nos detalhes; a faixa da cidade varia)

META = {
    "tipo": "AMBULANCIA",
    "comprimento": 88,
    "largura": 32,
    "perfil": [[-44, -38, 16], [-38, 44, 40]],
    "alturaMaxima": 40,
    "eixoFrente": -30,
    "eixoTras": 30,
    "raio": 5,
    # a folha da direita gira em volta de Y, na quina da direita (x 13, z 44): no modelo (X invertido) o
    # ângulo negativo leva a folha para fora e para trás (conferido na prévia com o giro em Y)
    "abertura": -1.7,
    "tampaDeLado": True,
    "portas": 7,
    "massa": 3.2,           # o furgão equipado (~3,5 t) contra o hatch (~1,1 t)
    "amassa": True,
    "fundoSemRodas": 3,
    # o armário de dentro aberto (a 2ª parte da frente 4C, 10/11/2026): chance 0, o lugar liga (Pecas4C2: a van do socorro do hospital); o
    # nome vem depois dos de antes (o bit é a ordem alfabética: os de antes não andam)
    "extras": {"giroflex": 0.80, "ar": 0.45, "van_armario_aberto": 0.0},
    "cores": [["D8D6CE", 50], ["E2DFD6", 30], ["CEC6B0", 20]],
    # a faixa da cidade (o laranja da especificação saiu: com a ferrugem por cima, a faixa laranja lia como
    # uma tira de ferrugem; o verde entrou no lugar)
    "cores2": [["9C3A2E", 50], ["3F5C80", 30], ["4E7A4A", 20]],
    "notas": (
        "A porta de trás é a folha DIREITA (x 0..13), presa em pé na quina da direita (pivô (13, 22, 44)): o "
        "renderer precisa de tampaDeLado (portaMalas.yRot = abertura, -1,7, em vez do xRot). A folha esquerda é "
        "fixa. As faixas são pintura2: a de baixo (y 14..18) na cabine, no baú e nas folhas de trás; a de cima "
        "(y 33..35) no baú. A cor 2 é a da cidade (vermelho 9C3A2E 50%, azul 3F5C80 30%, verde 4E7A4A 20%; o "
        "laranja da especificação lia como ferrugem); a lataria é branca (D8D6CE 50%, gelo E2DFD6 30%, branco "
        "amarelado de sol CEC6B0 20%). A CRUZ vermelha (A8302A, fixa, nos detalhes; a ferrugem passa por cima): "
        "12 px, os braços de 4, no painel do lado do baú (os dois lados), e 14 px no teto, atrás da caixa do ar (o "
        "dono, 07/10/2026: 'basta colocar a cruz vermelha'; antes, a linha do batimento). Extras: extra_giroflex (80%: a barra da frente em z "
        "-37..-33 e as duas luzes das quinas de trás, até y 42) e extra_ar (45%: a caixa do ar no teto, z 4..18, "
        "até y 42). As zonas: zF -34, zR 30, yc 13, ycT = ycL = yT = 32."
    ),
}


def parede(m, nome, z0, z1, y0, y1, material="pintura", zona=True, lados="ed", grupo="carro", passo=16):
    """Um painel do lado (1 px), em pedaços de até 'passo' px (16: a caixa de UV de um painel fino e comprido
    gasta o quadrado do comprimento, e o baú não caberia na textura), nos lados pedidos; zona True vira o
    lado. As juntas dos pedaços aparecem como as emendas das chapas."""
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        if ld not in lados:
            continue
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        z = f"lado_{ld}" if zona is True else zona
        gc.seg(m, f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, {interno: "interior"}, g, passo=passo, zona=z)


def modelo():
    # 512 de largura: com as formas amassadas (lab/amassados.py) a textura de 256 pedia 1024 de altura; com 512,
    # fica 512 x 512 (a revisão de 06/10/2026)
    m = gc.Modelo("ambulancia", lado=512)
    m.abertura = META["abertura"]
    meio = MEIO
    # ---- a lataria de baixo (y 3..13): a frente (com a grade e os faróis), o miolo e a traseira
    m.cubo("para_choque_f", (-meio, 3, -L), (meio, 6, -L + 1), "plastico", zona="frente")
    m.cubo("lataria_frente", (-meio + 1, 3, -L + 1), (meio - 1, 13, -34), faces={"n": "frente", "b": "chassi", "c": "interior"},
           zona="frente")
    m.cubo("capo", (-meio + 1, 13, -L + 1), (meio - 1, 16, -38), faces={"b": "interior", "s": "interior"}, zona="frente")
    # os lados do miolo na cor: a porta e o baú amassados afundam 2 px para dentro dele, e com o chassi ali a
    # mossa virava um buraco preto (a revisão de 06/10/2026)
    gc.seg(m, "lataria_miolo", (-meio + 1, 3, -34), (meio - 1, 13, 30), "chassi", {"c": "interior", "l": "pintura", "o": "pintura"},
           passo=16)
    m.cubo("lataria_tras", (-meio + 1, 3, 30), (meio - 1, 13, L - 1), "chassi", faces={"c": "interior"}, zona="traseira")
    m.cubo("para_choque_t", (-meio, 3, L - 1), (meio, 6, L), "plastico", zona="traseira")
    # ---- a frente de cima: as colunas do para-brisa, o vidro e a testa do teto alto
    for ld, x in (("e", -meio + 1), ("d", meio - 3)):
        m.cubo(f"coluna_frente_{ld}", (x, 16, -38), (x + 2, 31, -37))
    m.cubo("para_brisa", (-meio + 3, 16, -37.5), (meio - 3, 31, -37.5), "vidro")
    m.cubo("testa", (-meio + 1, 31, -38), (meio - 1, 39, -37), faces={"s": "interior"}, zona="teto")
    # ---- os lados da cabine: o para-lama (até o capô), a coluna A e, em cima, o teto alto
    parede(m, "para_lama", -L + 1, -34, 3, 16, zona="frente")
    parede(m, "coluna_a", -L + 6, -34, 16, 32, zona=None)
    parede(m, "acima_porta", -L + 6, -20, 32, 39, zona="teto")
    # ---- as portas da frente (abrem na dobradiça da frente, z -34): o baixo, a faixa, o vidro e o alto
    m.grupo("porta_esquerda", (-meio, 18, -34))
    m.grupo("porta_direita", (meio, 18, -34))
    parede(m, "porta_baixo", -34, -20, 3, 14, grupo="porta_LADO")
    parede(m, "porta_faixa", -34, -20, 14, 18, "pintura2", grupo="porta_LADO")
    parede(m, "porta_coluna", -21, -20, 18, 30, grupo="porta_LADO")
    parede(m, "porta_alto", -34, -20, 30, 32, grupo="porta_LADO")
    m.cubo("vidro_porta_e", (-meio + 0.5, 18, -34), (-meio + 0.5, 30, -21), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, 18, -34), (meio - 0.5, 30, -21), "vidro", grupo="porta_direita")
    # ---- o baú: o baixo e a faixa (lado até z 30, traseira depois), a janela pequena, o painel da cruz
    parede(m, "bau_baixo", -20, 30, 3, 14)
    parede(m, "bau_faixa", -20, 30, 14, 18, "pintura2")
    parede(m, "bau_baixo_tras", 30, L, 3, 14, zona="traseira")
    parede(m, "bau_faixa_tras", 30, L, 14, 18, "pintura2", zona="traseira")
    parede(m, "bau_frente", -20, -17, 18, 32)
    parede(m, "bau_sob_janela", -17, -8, 18, 21)
    parede(m, "bau_sobre_janela", -17, -8, 29, 32)
    m.cubo("janela_bau_e", (-meio + 0.5, 21, -17), (-meio + 0.5, 29, -8), "vidro")
    m.cubo("janela_bau_d", (meio - 0.5, 21, -17), (meio - 0.5, 29, -8), "vidro")
    # o painel da cruz: uma chapa só, 38 x 14 px; a cruz de 12 px no meio dela (os braços de 4: lê de longe), com 1 px
    # de branco em cima e embaixo
    for ld, x, interno, fora in (("e", -meio, "l", "o"), ("d", meio - 1, "o", "l")):
        m.cubo(f"bau_cruz_{ld}", (x, 18, -8), (x + 1, 32, 30), faces={interno: "interior", fora: f"pintura+cruz:{CRUZ}:12"},
               zona=f"lado_{ld}")
    parede(m, "bau_alto_tras", 30, L, 18, 32, zona="traseira")
    # a faixa de cima do baú (2 px na cor 2, como a de baixo) no teto alto
    parede(m, "bau_teto_alto", -20, L, 32, 33, zona="teto")
    parede(m, "bau_faixa_alta", -20, L, 33, 35, "pintura2", zona="teto")
    parede(m, "bau_beiral", -20, L, 35, 39, zona="teto")
    # ---- o teto (a chapa de cima, cobre as paredes), com a cruz de 14 px vista de cima: atrás da caixa do ar (z 4..18)
    # e na frente das luzes de trás, com o meio em z 30 (a face de cima conta o v a partir de trás: v = 44 - 30 = 14);
    # os pedaços recortam a face inteira, a cruz atravessa a emenda
    gc.seg(m, "teto", (-meio, 39, -38), (meio, 40, L), faces={"b": "interior", "c": f"pintura+cruz:{CRUZ}:14:{meio}:{L - 30}"}, passo=21,
           zona="teto")
    # ---- dentro: os bancos, a divisória, a maca, o banco do lado e o armário
    gc.bancos(m, 13, -30, None, meio)
    m.cubo("divisoria", (-meio + 1, 13, -20), (meio - 1, 32, -19), "interior")
    m.cubo("maca_pe", (0, 13, 6), (9, 16, 32), "aco")
    m.cubo("maca", (0, 16, 6), (9, 18, 32), "cor:9C988E")
    gc.seg(m, "banco_lado", (-meio + 1, 13, -6), (-10, 17, 22), "interior", passo=14)
    m.cubo("armario", (meio - 6, 13, -18), (meio - 1, 30, -9), "plastico")
    # ---- a traseira: as quinas com as lanternas, as duas folhas (a direita abre de lado)
    for ld, x in (("e", -meio + 1), ("d", meio - 3)):
        m.cubo(f"quina_baixo_{ld}", (x, 6, L - 1), (x + 2, 8, L), zona="traseira")
        m.cubo(f"quina_lanterna_{ld}", (x, 8, L - 1), (x + 2, 14, L), faces={"s": "lanterna"}, zona="traseira")
        m.cubo(f"quina_faixa_{ld}", (x, 14, L - 1), (x + 2, 18, L), "pintura2", zona="traseira")
        m.cubo(f"quina_alto_{ld}", (x, 18, L - 1), (x + 2, 32, L), zona="traseira")
        m.cubo(f"quina_teto_{ld}", (x, 32, L - 1), (x + 2, 39, L), zona="teto")
    m.grupo("porta_malas", (meio - 3, 22, L))
    for ld, x0, x1, g in (("e", -meio + 3, 0, "carro"), ("d", 0, meio - 3, "porta_malas")):
        zt = "traseira"
        m.cubo(f"folha_baixo_{ld}", (x0, 6, L - 1), (x1, 14, L), faces={"n": "interior"}, grupo=g, zona=zt)
        m.cubo(f"folha_faixa_{ld}", (x0, 14, L - 1), (x1, 18, L), "pintura2", faces={"n": "interior"}, grupo=g, zona=zt)
        m.cubo(f"folha_meio_{ld}", (x0, 18, L - 1), (x1, 24, L), faces={"n": "interior"}, grupo=g, zona=zt)
        m.cubo(f"folha_coluna_a_{ld}", (x0, 24, L - 1), (x0 + 2, 32, L), faces={"n": "interior"}, grupo=g, zona=zt)
        m.cubo(f"folha_coluna_b_{ld}", (x1 - 2, 24, L - 1), (x1, 32, L), faces={"n": "interior"}, grupo=g, zona=zt)
        m.cubo(f"folha_vidro_{ld}", (x0 + 2, 24, L - 0.5), (x1 - 2, 32, L - 0.5), "vidro", grupo=g)
        m.cubo(f"folha_alto_{ld}", (x0, 32, L - 1), (x1, 39, L), faces={"n": "interior"}, grupo=g, zona="teto")
    # ---- os acessórios: o giroflex (a barra da frente e as luzes das quinas de trás) e a caixa do ar
    m.grupo("extra_giroflex", (0, 40, 0))
    m.cubo("giroflex_e", (-12, 40, -37), (-3, 42, -33), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_meio", (-3, 40, -37), (3, 42, -33), "luz:E8E4D8", grupo="extra_giroflex")
    m.cubo("giroflex_d", (3, 40, -37), (12, 42, -33), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_tras_e", (-meio + 1, 40, L - 4), (-meio + 5, 42, L - 1), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_tras_d", (meio - 5, 40, L - 4), (meio - 1, 42, L - 1), "luz:B02A22", grupo="extra_giroflex")
    m.grupo("extra_ar", (0, 40, 0))
    m.cubo("ar", (-7, 40, 4), (7, 42, 18), "aco", grupo="extra_ar")
    gc.rodas(m, meio - 2, -30, 30, raio=5)
    armario_aberto(m)
    return m


def armario_aberto(m):
    """O ARMÁRIO DE DENTRO ABERTO (a 2ª parte da frente 4C, 10/11/2026; o corte da 2C, a ficha SA 37 do socorro interrompido: "o armário de
    dentro está aberto"; extra_van_armario_aberto, a chance 0: quem liga é o lugar, mods/carros Pecas4C2). O armário é o cubo fixo de antes
    (x 10 a 15, y 13 a 30, z -18 a -9, a face aberta em x 10, para o corredor): por cima da face, o LADO DE DENTRO (o fundo escuro, 0,3 px para
    fora dela) com as três PRATELEIRAS VAZIAS de aço, e a PORTINHA aberta, presa na quina da frente (z -18) e girada 80 graus para o corredor:
    pela porta de trás aberta, vê-se a face de dentro dela e o armário vazio. Os cubos depois de todos os de antes (o sorteio das texturas dos
    de antes não anda). A maca e o resto ficam (a maca é cubo fixo do modelo). Proposta do agente."""
    g = "extra_van_armario_aberto"
    m.grupo(g, (0, 0, 0))
    # o lado de dentro: o fundo escuro, um plano a 0,3 px da face do armário (só a face do corredor pintada)
    m.cubo("armario_fundo", (9.7, 14, -17), (9.7, 29, -10), "nada", faces={"o": "cor:2A2826"}, grupo=g)
    # as prateleiras vazias: as chapas finas saindo do fundo (a face encostada nele, escondida)
    for k, y in enumerate((17.5, 21.5, 25.5)):
        m.cubo(f"armario_prateleira_{k}", (8.2, y, -17), (9.7, y + 0.6, -10), "cor:8A8A84", faces={"l": "nada"}, grupo=g)
    # a portinha: fechada, cobriria a face (x 9,5 a 10); aberta, girada na quina da frente (o pivô em x 10, z -18) para o corredor
    gp = "armario_portinha"
    m.grupo(gp, (10, 13, -18), pai=g, rotacao=(0, -80, 0))
    m.cubo("armario_porta", (9.5, 13.5, -18), (10, 29.5, -9), "plastico", faces={"l": "cor:6E6C66"}, grupo=gp)
