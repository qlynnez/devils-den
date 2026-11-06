# -*- coding: utf-8 -*-
"""O CAMINHÃO DE BOMBEIRO (M4a, os veículos novos; proposta do agente): o auto bomba tanque, de cabine
dupla avançada (o motorista em cima do eixo da frente), sem palavra escrita ("sem palavras, sem país",
pedido do dono). O que diz "bombeiro" é o vermelho, a FAIXA na cor 2 (branca ou amarela), as PERSIANAS
de alumínio dos compartimentos, a CHAMA nas portas e os acessórios do teto.

- a cabine: a frente chata com a grade e os faróis, o para-brisa, a testa e o teto na cor 2; as portas da
  frente (abrem) com o degrau à frente da roda; atrás delas, a cabine da tripulação (a janela fixa);
- o corpo: embaixo, a saia vermelha (some sobre as rodas de trás); a faixa; os quatro compartimentos de
  cada lado com a persiana; em cima, a borda vermelha e o piso de alumínio do teto;
- atrás: as lanternas, a persiana de trás (porta_malas, presa no alto: levanta) e, dentro, o painel da
  bomba e os dois carretéis de mangueira;
- os ACESSÓRIOS (o jogo liga ou desliga cada um por caminhão): a escada deitada no teto, o giroflex (a
  barra da cabine e as luzes das quinas de trás) e o canhão d'água.

Medidas: 128 x 40 x 44 px sem os acessórios (8,0 x 2,5 x 2,75 m); com eles, 46 (2,9 m: cabe na garagem do
quartel, de 3 de pé-direito). Rodas de raio 8, a de trás dupla. Sem as rodas, o caminhão desce 5 px e
apoia nos eixos (y 5), como o para-choque.

A CHAMA (o material "chama") é do gerador desde 05/11/2026 (a frente 4C): gera_carros.MATERIAIS_FIXOS, _chama.

As PERSIANAS ABERTAS (a frente 4C, 05/11/2026; EM 37): cada persiana fechada é a peça "falta_k" da base 9, com o compartimento por dentro
e a carga no acessório "persianas_carga" (lab/veiculos/_persianas.py).
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402
import _persianas  # noqa: E402

MEIO = 20           # a metade da largura (px)
L = 64              # a metade do comprimento

META = {
    "tipo": "BOMBEIRO",
    "comprimento": 128,
    "largura": 40,
    "perfil": [[-64, 64, 44]],
    "alturaMaxima": 44,
    "eixoFrente": -46,
    "eixoTras": 34,
    "raio": 8,
    # a persiana de trás, presa no alto, levanta para trás (o mesmo sentido da tampa do hatch, +1,5)
    "abertura": 1.4,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 12.0,          # o auto bomba tanque com a água (~13 t) contra o hatch (~1,1 t)
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"escada": 0.75, "giroflex": 0.80, "canhao": 0.40, "persianas_carga": 0.0},
    "cores": [["A0342A", 70], ["8E2E28", 20], ["B8B848", 10]],
    "cores2": [["D8D6CE", 75], ["C8A640", 25]],
    "notas": (
        "A cor é a lataria (vermelho A0342A 70%, 8E2E28 20%, o verde-limão desbotado B8B848 10%, por cidade); a cor 2 "
        "(pintura2: branco D8D6CE 75%, amarelo C8A640 25%) pinta a faixa (y 17..20, na cabine e no corpo), a testa e o "
        "teto da cabine e a borda de cima da cabine (y 40..44). As persianas (alumínio), a escada, o piso do teto e o "
        "painel da bomba são materiais fixos (não tingem). Rodas: rodas_eixos(17, [-46, 34], raio 8, largura 5, dupla "
        "atrás); os eixos (y 5..8) ficam no corpo, para o caminhão sem rodas apoiar neles: fundoSemRodas 5 (as caixas de "
        "roda do gerador sobem para y 8, o fundo da saia). A porta_malas é a persiana de trás, pivô "
        "(0, 40, 64), xRot +1,4 (levanta). Extras: extra_escada (75%: a escada no teto, z -44..50, até y 46, com o "
        "suporte), extra_giroflex (80%: a barra na cabine, z -61..-57, e as luzes das quinas de trás, até y 46), "
        "extra_canhao (40%: o canhão d'água atrás, até y 46). A CHAMA das portas é o material 'chama' do gerador "
        "(gera_carros._chama, as cores do letreiro dos bombeiros D8782E/E8C04A/F0E0A0; desde 05/11/2026, a frente 4C). "
        "As persianas dos lados: os grupos falta_0 a falta_7 (a base 9) e o extra_persianas_carga. As portas da frente estão 0,2 px para "
        "dentro (o adesivo da chama fica rente à lataria; a largura não passa de 40). As zonas: zF -61, zR 44, yc 17, "
        "ycT = ycL = yT = 40."
    ),
}

# A CHAMA (o material "chama") mora no gerador desde 05/11/2026 (a frente 4C: "a chama do lab/veiculos/bombeiro.py vai para o gerador";
# gera_carros.MATERIAIS_FIXOS, _chama: o mesmo desenho e o mesmo sorteio, o bombeiro sai igual), para a frota dos bombeiros inteira.


def parede(m, nome, z0, z1, y0, y1, material="pintura", zona=True, grupo="carro", recuo=0.0, passo=16):
    """Um painel do lado (1 px), nos dois lados, em pedaços de até 'passo' px (a caixa de UV de um painel fino
    e comprido gasta o quadrado do comprimento); zona True vira o lado (lado_e, lado_d); 'recuo' afunda o
    painel para dentro (a porta da frente, por causa do adesivo da chama)."""
    for ld, x, interno in (("e", -MEIO + recuo, "l"), ("d", MEIO - 1 - recuo, "o")):
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        z = f"lado_{ld}" if zona is True else zona
        gc.seg(m, f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, {interno: "interior"}, g, passo=passo, zona=z)


def modelo():
    m = gc.Modelo("bombeiro", lado=512)
    m.abertura = META["abertura"]
    meio = MEIO
    # ================================================================ a cabine (z -64..-28)
    m.cubo("para_choque_f", (-meio, 5, -L), (meio, 10, -L + 1), "plastico", zona="frente")
    m.cubo("frente", (-meio, 8, -L + 1), (meio, 24, -L + 2), faces={"n": "frente", "s": "interior"}, zona="frente")
    for ld, x in (("e", -meio), ("d", meio - 2)):
        m.cubo(f"coluna_frente_{ld}", (x, 24, -L + 1), (x + 2, 38, -L + 2))
    # o para-brisa é da zona da frente: a frente batida trinca ou estoura o dela (lab/amassados.py, frente_reta)
    m.cubo("para_brisa", (-meio + 2, 24, -L + 1.5), (meio - 2, 38, -L + 1.5), "vidro", zona="frente")
    m.cubo("testa", (-meio, 38, -L + 1), (meio, 44, -L + 2), "pintura2", faces={"s": "interior"}, zona="teto")
    gc.seg(m, "teto_cabine", (-meio, 43, -L + 2), (meio, 44, -28), "pintura2", {"b": "interior"}, passo=18, zona="teto")
    # o RADIADOR, 1 px atrás da grade pintada na frente (x -7..7, y 10..22; fora das zonas): a frente batida arranca ou
    # dobra a grade e ele aparece (o dono, 07/10/2026: "o motor/radiador expostos"); a parte de baixo da cabine
    # começa atrás dele
    m.cubo("radiador", (-7, 10, -L + 3), (7, 22, -L + 4), "aco_escuro", faces={"n": "radiador", "s": "nada"})
    m.cubo("cabine_baixo", (-meio + 1, 8, -L + 4), (meio - 1, 17, -28), "chassi", faces={"c": "interior"})
    m.cubo("cabine_fundo", (-meio + 1, 17, -29), (meio - 1, 43, -28), "interior")
    # os lados da cabine: a quina da frente, o degrau (à frente da roda), a faixa de cima (cor 2)
    parede(m, "quina_baixo", -L + 1, -61, 8, 17, zona="frente")
    parede(m, "quina", -L + 1, -61, 17, 40, zona=None)
    parede(m, "degrau", -61, -56, 8, 17, "escada", zona=None)
    parede(m, "cabine_borda", -L + 1, -28, 40, 44, "pintura2", zona="teto", passo=18)
    # as portas da frente (a dobradiça na frente, z -61): a faixa, o painel, o vidro com a coluna, o alto
    m.grupo("porta_esquerda", (-meio, 28, -61))
    m.grupo("porta_direita", (meio, 28, -61))
    parede(m, "porta_faixa", -61, -45, 17, 20, "pintura2", grupo="porta_LADO", recuo=0.2)
    parede(m, "porta_painel", -61, -45, 20, 25, grupo="porta_LADO", recuo=0.2)
    parede(m, "porta_coluna", -46, -45, 25, 38, grupo="porta_LADO", recuo=0.2)
    parede(m, "porta_alto", -61, -45, 38, 40, grupo="porta_LADO", recuo=0.2)
    m.cubo("vidro_porta_e", (-meio + 0.5, 25, -61), (-meio + 0.5, 38, -46), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, 25, -61), (meio - 0.5, 38, -46), "vidro", grupo="porta_direita")
    # a chama na porta: o adesivo plano, rente à lataria (a porta está 0,2 px para dentro); abre com a porta
    m.cubo("chama_e", (-meio, 17, -57), (-meio, 25, -49), "nada", faces={"o": "chama"}, grupo="porta_esquerda")
    m.cubo("chama_d", (meio, 17, -57), (meio, 25, -49), "nada", faces={"l": "chama"}, grupo="porta_direita")
    # a cabine da tripulação (fixa): o painel de baixo (atrás da roda), a faixa, o painel, a janela, o alto
    parede(m, "tripulacao_baixo", -37, -28, 8, 17)
    parede(m, "tripulacao_faixa", -45, -28, 17, 20, "pintura2")
    parede(m, "tripulacao_painel", -45, -28, 20, 25)
    parede(m, "tripulacao_coluna_b", -45, -44, 25, 38)
    parede(m, "tripulacao_coluna_c", -29, -28, 25, 38)
    parede(m, "tripulacao_alto", -45, -28, 38, 40)
    m.cubo("vidro_tripulacao_e", (-meio + 0.5, 25, -44), (-meio + 0.5, 38, -29), "vidro")
    m.cubo("vidro_tripulacao_d", (meio - 0.5, 25, -44), (meio - 0.5, 38, -29), "vidro")
    gc.bancos(m, 17, -53, -40, meio)
    # ================================================================ o corpo (z -28..64)
    gc.seg(m, "piso", (-meio + 1, 8, -28), (meio - 1, 9, L - 1), "chassi", {"c": "interior"}, passo=23)
    gc.seg(m, "teto_corpo", (-meio + 1, 43, -28), (meio - 1, 44, L - 1), "aco", {"b": "interior"}, passo=23, zona="teto")
    # os lados: a saia (some sobre as rodas de trás), a faixa, os compartimentos com a persiana e os
    # montantes vermelhos entre eles, e a borda de cima
    parede(m, "saia", -28, 44, 8, 17)
    parede(m, "saia_tras", 44, L, 8, 17, zona="traseira")
    parede(m, "faixa", -28, 44, 17, 20, "pintura2")
    parede(m, "faixa_tras", 44, L, 17, 20, "pintura2", zona="traseira")
    montantes = (-28, -5, 24, 43, 63)
    # ⛑ 05/11/2026 (a frente 4C, as persianas abertas, EM 37): cada persiana fechada é a peça "falta_k" da base 9 (0 a 3 as da esquerda, 4
    # a 7 as da direita, da frente para trás: aberta é a escondida), com o compartimento por dentro (o fundo, o piso, o teto, as divisórias,
    # a prateleira e a caixa do rolo) e a carga no acessório "persianas_carga" (lab/veiculos/_persianas.py); o compartimento de trás acaba
    # no painel da bomba (z 52). Os de antes saem com a base 9 vazia: todas fechadas, como eram
    trechos = [(montantes[i] + 1, montantes[i + 1]) for i in range(len(montantes) - 1)]
    trechos[-1] = (trechos[-1][0], trechos[-1][1], 52)
    _persianas.compartimentos(m, meio, 20, 40, trechos, lambda z0: "traseira" if z0 >= 44 else True, carga="persianas_carga")
    for z in montantes:
        parede(m, f"montante_{z}", z, z + 1, 20, 40, zona="traseira" if z >= 44 else True)
    parede(m, "borda", -28, L, 40, 44, zona="teto")
    # ================================================================ a traseira
    m.cubo("traseira_baixo", (-meio + 1, 5, L - 1), (meio - 1, 12, L), faces={"s": "traseira", "n": "interior"}, zona="traseira")
    for ld, x in (("e", -meio + 1), ("d", meio - 3)):
        m.cubo(f"traseira_coluna_{ld}", (x, 12, L - 1), (x + 2, 40, L), zona="traseira")
    m.cubo("traseira_alto", (-meio + 1, 40, L - 1), (meio - 1, 43, L), zona="teto")
    m.grupo("porta_malas", (0, 40, L))
    m.cubo("persiana_tras", (-meio + 3, 12, L - 1), (meio - 3, 40, L), "persiana", faces={"n": "interior"}, grupo="porta_malas",
           zona="traseira")
    # dentro do compartimento de trás: o painel da bomba e os dois carretéis de mangueira
    m.cubo("painel_bomba", (-meio + 1, 9, 52), (meio - 1, 43, 53), "aco_escuro", faces={"s": "aco"})
    m.cubo("carretel_e", (-16, 12, 54), (-3, 25, 61), "pneu")
    m.cubo("carretel_d", (3, 12, 54), (16, 25, 61), "pneu")
    # ================================================================ embaixo: os eixos (o caminhão sem rodas apoia neles)
    m.cubo("eixo_frente", (-15, 5, -48), (15, 8, -44), "chassi")
    m.cubo("eixo_tras", (-15, 5, 32), (15, 8, 36), "chassi")
    # ================================================================ os acessórios
    # a escada deitada no teto, no suporte (três travessas), passando por cima da cabine
    m.grupo("extra_escada", (0, 44, 0))
    for k, z in enumerate((-36, 2, 40)):
        m.cubo(f"escada_suporte_{k}", (-17, 44, z), (-3, 45, z + 2), "aco_escuro", grupo="extra_escada")
    gc.seg(m, "escada_trilho_e", (-15, 45, -44), (-14, 46, 50), "aco", grupo="extra_escada", passo=24)
    gc.seg(m, "escada_trilho_d", (-6, 45, -44), (-5, 46, 50), "aco", grupo="extra_escada", passo=24)
    gc.seg(m, "escada_degraus", (-14, 45, -44), (-6, 46, 50), "escada", grupo="extra_escada", passo=24)
    # o giroflex: a barra na frente do teto da cabine e as luzes das quinas de trás
    m.grupo("extra_giroflex", (0, 44, 0))
    m.cubo("giroflex_e", (-16, 44, -61), (-4, 46, -57), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_meio", (-4, 44, -61), (4, 46, -57), "luz:E8E4D8", grupo="extra_giroflex")
    m.cubo("giroflex_d", (4, 44, -61), (16, 46, -57), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_tras_e", (-meio + 1, 44, L - 4), (-meio + 5, 46, L - 1), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_tras_d", (meio - 5, 44, L - 4), (meio - 1, 46, L - 1), "luz:B02A22", grupo="extra_giroflex")
    # o canhão d'água (o monitor): a base e o cano apontando para a frente, atrás no teto
    m.grupo("extra_canhao", (0, 44, 0))
    m.cubo("canhao_base", (4, 44, 50), (10, 45, 56), "aco_escuro", grupo="extra_canhao")
    m.cubo("canhao_corpo", (5, 45, 51), (9, 46, 55), "aco", grupo="extra_canhao")
    m.cubo("canhao_cano", (6, 45, 43), (8, 46, 51), "aco", grupo="extra_canhao")
    gc.rodas_eixos(m, meio - 3, [-46, 34], raio=8, largura=5, duplas={1})
    # a caixa de roda do gerador começa em y 3 (o fundo dos carros); no caminhão o fundo é a saia (y 8): abaixo
    # dela a caixa pendurava como um bloco preto no caminhão sem rodas
    for c in m.cubos:
        if c["nome"].startswith("caixa_de_roda"):
            c["de"][1] = 8
    return m
