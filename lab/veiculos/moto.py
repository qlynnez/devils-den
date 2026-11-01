# -*- coding: utf-8 -*-
"""A MOTO (M4a, os veículos novos; proposta do agente): a moto de rua de 150 cc, a mais comum, abandonada no
descanso ou deitada. Sem palavra nenhuma escrita ("sem palavras, sem país", pedido do dono): a placa é lisa.

- o MOTOR de um cilindro inclinado para a frente (as aletas), o cárter, o cano de escape pela direita e o
  silencioso subindo para trás;
- o TANQUE, as tampas laterais, o para-lama da frente e a rabeta na cor da moto; a lanterna na rabeta, os
  piscas âmbar, a placa lisa;
- o BANCO, que abre (o "porta_malas": preso na frente, levanta atrás), com a bandeja escura embaixo;
- o GARFO inclinado 25 graus (um grupo girado em volta do eixo da roda da frente: o garfo, o farol, o painel,
  o para-lama e o disco de freio), o guidão com as manoplas e os espelhos;
- a BALANÇA, os dois amortecedores, as pedaleiras e o DESCANSO lateral (à esquerda, aberto: a moto em pé se
  apoia nele, inclinada para a esquerda);
- as RODAS raiadas e redondas (lab/veiculos/_duas_rodas.py: os raios nos planos dos lados, a banda em
  octógono); sem o pneu, os aros (raio 3,5: a moto desce 1,5 px, como os carros);
- os ACESSÓRIOS (o jogo liga ou desliga cada um por moto): o baú de entrega na cor 2 e a carenagem do farol.

Medidas: 30 x 12 x 18 px (1,9 x 0,75 x 1,1 m; o guidão dá a largura, os espelhos a altura); o eixo da frente
em z -10, o de trás em +10, raio 5. Não amassa (sem zonas). Não tem portas: os grupos das portas são vazios.
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_carros as gc  # noqa: E402
import _duas_rodas as dr  # noqa: E402

GARFO = 25.0              # a inclinação do garfo (graus; o topo vai para trás)
EIXO_F, EIXO_T = -10, 10  # os eixos (z, px)
RAIO = 5                  # o raio da roda (px)
DESCANSO = -39.0          # o giro do descanso em Z (graus): o pé dele vai para a esquerda (-X)
AMBAR = "C27A2C"          # os piscas
PLACA = "C8C4B8"          # a placa lisa (sem letra nenhuma)

META = {
    "tipo": "MOTO",
    "comprimento": 30,
    "largura": 12,
    "perfil": [[-15, 15, 18]],
    "alturaMaxima": 18,
    "eixoFrente": -10,
    "eixoTras": 10,
    "raio": 5,
    # o banco, preso na frente (a quina de cima), levanta atrás: o mesmo sentido da tampa do sedã (+, xRot)
    "abertura": 0.8,
    "tampaDeLado": False,
    "portas": 4,
    "massa": 0.12,
    "amassa": False,
    "fundoSemRodas": 3,
    "extras": {"bau": 0.25, "carenagem": 0.15, "entrega": 0.0},
    # o bauleto (o extra_bau) ficou menor, mas a ficha guarda o trecho de antes: a colisão e o sorteio dos mundos de hoje não mudam
    "perfilExtras": {"bau": [8, 15, 19]},
    "cores": [["2E2F31", 260], ["A23A2E", 220], ["D8D6CE", 130], ["A9ABAD", 60], ["6B6E72", 60], ["34548C", 120],
              ["C8A640", 40], ["4E7A44", 40], ["C0703A", 40], ["5E4870", 15], ["B9788C", 15]],
    # a cor 2 só aparece no baú de entrega (extra_bau)
    "cores2": [["2E2F31", 300], ["A23A2E", 250], ["D8D6CE", 200], ["C0703A", 120], ["C8A640", 80], ["34548C", 50]],
    # o corte de lado a lado (x, y em px; o contorno convexo da moto com as rodas, sem os extras), medido com
    # _duas_rodas.medir (rodar este arquivo sozinho imprime)
    "secao": [[-1.0, 0.0], [1.0, 0.0], [5.0, 4.0], [6.0, 15.0], [6.0, 18.0], [-6.0, 18.0], [-6.0, 15.0], [-5.5, 1.4],
              [-4.8, 0.8]],
    "notas": "(preenchidas abaixo)",
}


def no_garfo(y, z):
    """Onde um ponto (y, z) do garfo (desenhado em pé) vai parar com o giro do garfo em volta do eixo da frente."""
    a = math.radians(GARFO)
    dy, dz = y - RAIO, z - EIXO_F
    return (RAIO + dy * math.cos(a) - dz * math.sin(a), EIXO_F + dy * math.sin(a) + dz * math.cos(a))


def modelo():
    m = gc.Modelo("moto", lado=128)
    m.abertura = META["abertura"]          # a prévia (lab/previa_carros.py) abre o banco com este ângulo
    m.amassa = META["amassa"]              # lab/amassados.py: o que não amassa passa direto
    # a ferrugem fina (gera_carros.FERRUGEM_FINA): as peças finas sem o a mais das bordas e o aço enferrujando pelo
    # grau (o dono, 07/10/2026: a ferrugem também na moto e na bicicleta, com os três graus diferentes)
    m.ferrugem_fina = True

    # ---------------------------------------------------------------- o motor, o quadro e o escape
    m.cubo("carter", (-2, 3, -4), (2, 7, 2), "aco", faces={"c": "motor"})
    m.grupo("cilindro", (0, 7, -3), rotacao=(-15, 0, 0))           # o cilindro inclinado para a frente
    m.cubo("cilindro", (-1.5, 6, -5), (1.5, 10, -1), "motor", grupo="cilindro")
    m.cubo("quadro_pescoco", (-1, 10, -7), (1, 12, -5), "aco_escuro")   # do cabeçote ao tanque
    m.cubo("quadro_frente", (-0.5, 4, -7), (0.5, 10, -6), "aco_escuro")  # o tubo da frente do motor (o berço)
    # o escape: desce na frente do motor, passa por baixo pela direita e sobe no silencioso
    m.cubo("escape_desce", (2, 4, -6), (3, 7, -5), "aco_escuro")
    m.cubo("escape_baixo", (2, 3, -6), (3, 4, 4), "aco_escuro")
    m.grupo("silencioso", (4, 5, 3), rotacao=(-10, 0, 0))
    m.cubo("silencioso", (3, 4, 3), (5, 6, 13), "aco", faces={"s": "aco_escuro"}, grupo="silencioso")

    # ---------------------------------------------------------------- o tanque, as tampas, o banco
    m.cubo("tanque", (-3, 10, -5), (3, 13, 1))
    m.cubo("tanque_alto", (-2, 13, -4), (2, 14, 0))
    m.cubo("tampa_lateral", (-3, 8, 1), (3, 11, 5), faces={"c": "chassi"})
    m.cubo("bandeja", (-2, 10, 5), (2, 11, 8), "chassi")              # debaixo do banco (aparece com ele aberto)
    m.grupo("porta_malas", (0, 13, 1))                                 # o banco: preso na quina da frente
    m.cubo("banco", (-2.5, 11, 1), (2.5, 13, 12), "banco", faces={"b": "chassi"}, grupo="porta_malas")
    m.cubo("rabeta", (-2, 9, 8), (2, 11, 14), faces={"s": "lanterna", "b": "chassi"})
    for ld, x in (("e", -3), ("d", 2)):
        m.cubo(f"alca_{ld}", (x, 11, 9), (x + 1, 12, 14), "aco_escuro")   # a alça do garupa
        m.cubo(f"pisca_t_{ld}", (x, 9, 13), (x + 1, 10, 14), f"cor:{AMBAR}")
    m.cubo("alca_tras", (-3, 11, 14), (3, 12, 15), "aco_escuro")
    m.cubo("placa", (-1.5, 7, 14), (1.5, 9, 15), f"cor:{PLACA}")      # atrás do pneu, embaixo da lanterna

    # ---------------------------------------------------------------- a balança, os amortecedores, as pedaleiras
    for ld, x in (("e", -2), ("d", 1)):
        m.cubo(f"balanca_{ld}", (x, 4.5, 2), (x + 1, 5.5, 11), "aco_escuro")
    m.cubo("protetor_corrente", (-2, 5.5, 2), (-1, 6.5, 9), "plastico")
    for ld, x in (("e", -3), ("d", 2)):
        m.cubo(f"amortecedor_{ld}", (x, 5, 8), (x + 1, 11, 9), "aco")
    for ld, x in (("e", -4), ("d", 2)):
        m.cubo(f"pedaleira_{ld}", (x, 4, 1), (x + 2, 5, 2), "aco_escuro")
        m.cubo(f"pedaleira_garupa_{ld}", (x, 7, 7), (x + 2, 8, 8), "aco_escuro")
    # o descanso lateral, aberto: gira em Z em volta do pé da pedaleira esquerda
    m.grupo("descanso", (-2, 5, 2.5), rotacao=(0, 0, DESCANSO))
    m.cubo("descanso", (-2.5, 0, 2), (-1.5, 5, 3), "aco_escuro", grupo="descanso")

    # ---------------------------------------------------------------- o garfo (desenhado em pé, girado no eixo)
    m.grupo("garfo", (0, RAIO, EIXO_F), rotacao=(GARFO, 0, 0))
    for ld, x in (("e", -2), ("d", 1)):
        m.cubo(f"garfo_{ld}", (x, 4, -10.5), (x + 1, 16, -9.5), "aco", grupo="garfo")
    m.cubo("cabecote", (-1, 13, -10.5), (1, 15, -9.5), "aco_escuro", grupo="garfo")
    m.cubo("mesa", (-2, 15, -11), (2, 16, -9), "aco_escuro", grupo="garfo")
    m.cubo("farol", (-1.5, 12, -12.5), (1.5, 15, -10.5), "plastico", faces={"n": "farol"}, grupo="garfo")
    m.cubo("painel", (-1.5, 16, -11), (1.5, 17, -9), "plastico", faces={"c": "vidro"}, grupo="garfo")
    for ld, x in (("e", -3.5), ("d", 2.5)):
        m.cubo(f"pisca_f_{ld}", (x, 13, -11.5), (x + 1, 14, -10.5), f"cor:{AMBAR}", grupo="garfo")
    # o para-lama da frente, rente à roda (em volta do alto do pneu), e o disco de freio à esquerda
    m.cubo("para_lama_f", (-1, 10.5, -13), (1, 11.5, -7), faces={"b": "chassi"})
    m.cubo("para_lama_bico", (-1, 9.5, -14), (1, 10.5, -13), faces={"b": "chassi"})
    m.cubo("para_lama_rabo", (-1, 9.5, -7), (1, 10.5, -6), faces={"b": "chassi"})
    m.cubo("disco_freio", (-1.5, RAIO - 2.5, EIXO_F - 2.5), (-1.5, RAIO + 2.5, EIXO_F + 2.5), "aro_lado")

    # ---------------------------------------------------------------- o guidão e os espelhos (presos no topo do garfo)
    yt, zt = no_garfo(16.5, -9.0)                                       # o topo da mesa, onde o guidão se apoia
    zg = round(zt + 0.3, 1)
    m.cubo("guidao", (-4, 15, zg - 0.5), (4, 16, zg + 0.5), "aco")
    for ld, x in (("e", -6), ("d", 4)):
        m.cubo(f"manopla_{ld}", (x, 15, zg - 0.5), (x + 2, 16, zg + 0.5), "plastico")
    for ld, x in (("e", -5), ("d", 4)):
        m.cubo(f"espelho_haste_{ld}", (x, 16, zg - 0.5), (x + 1, 17, zg + 0.5), "aco_escuro")
    for ld, x in (("e", -6), ("d", 4)):
        m.cubo(f"espelho_{ld}", (x, 17, zg - 0.5), (x + 2, 18, zg + 0.5), "plastico", faces={"s": "vidro"})

    # ---------------------------------------------------------------- o MOTOTÁXI (a frente 3C, 31/10/2026; a linha `taxi`, RU 20): o COLETE
    # laranja pendurado no guidão ("mototaxi") e o NÚMERO pintado nas costas dele ("mototaxi_n0" a "mototaxi_n9": a resposta 1 do dono, os
    # números valem); os nomes depois dos de antes, fora do sorteio da pintura (quem liga é o ponto de mototáxi: Taxis)
    m.grupo("extra_mototaxi", (0, 0, 0))
    m.cubo("colete", (-3, 9.5, zg + 0.5), (3, 15, zg + 1.5), "colete", grupo="extra_mototaxi")
    m.cubo("colete_gola", (-1.5, 15, zg + 0.5), (1.5, 16, zg + 1.5), "colete", grupo="extra_mototaxi")
    for d in range(10):
        g = f"extra_mototaxi_n{d}"
        m.grupo(g, (0, 0, 0))
        faces = {f: "nada" for f in "nslocb"}
        faces["s"] = f"nada+numero:2A2A2A:{d}"
        m.cubo(f"colete_numero_{d}", (-2, 10.5, zg + 1.8), (2, 14.5, zg + 1.8), "nada", faces=faces, grupo=g)

    # ---------------------------------------------------------------- os acessórios
    # o BAULETO (o baú de hoje, 25% das motos: a atualização de variação, 17/10/2026, o padrão da pergunta 1 do plano; o mesmo sorteio):
    # o comum, menor e arredondado, na cor 2, no bagageiro em cima da rabeta; a tampa mais estreita em cima (o arredondado) e a linha dela
    m.grupo("extra_bau", (0, 0, 0))
    m.cubo("bagageiro", (-2, 12, 11), (2, 13, 15), "aco_escuro", grupo="extra_bau")
    tampa = "pintura2+faixa:2A2826:1:2"
    m.cubo("bau", (-3, 13, 9), (3, 17, 14.5), "pintura2", faces={"n": tampa, "s": tampa, "l": tampa, "o": tampa, "b": "chassi"},
           grupo="extra_bau")
    m.cubo("bau_tampa", (-2.5, 17, 9.5), (2.5, 18, 14), "pintura2", faces={"b": "nada"}, grupo="extra_bau")
    # o BAÚ DE ENTREGA (a atualização de variação, 17/10/2026: o pedido do dono, "a moto com baú de entrega"; raro, ligado pelo decorador
    # mods/carros Variacoes, a chance 0 na ficha): o cubo grande e quadrado, LISO (sem marca nem palavra: a regra do projeto), na cor 2, com a
    # faixa refletiva cinza em volta, a tampa e o bagageiro largo
    m.grupo("extra_entrega", (0, 0, 0))
    m.cubo("entrega_bagageiro", (-3, 12, 12), (3, 13, 15), "aco_escuro", grupo="extra_entrega")
    lado = "pintura2+faixa:B4B6B2:4:5"
    m.cubo("entrega", (-4.5, 13, 7), (4.5, 22, 15.5), "pintura2", faces={"n": lado, "s": lado, "l": lado, "o": lado, "b": "chassi",
           "c": "pintura2+faixa:2A2826:0:1"}, grupo="extra_entrega")
    # a carenagem do farol (na cor da moto) com o para-brisa fumê: gira com o garfo
    m.grupo("extra_carenagem", (0, RAIO, EIXO_F), rotacao=(GARFO, 0, 0))
    m.cubo("carenagem_alto", (-2.5, 15, -13), (2.5, 16, -10), faces={"b": "chassi"}, grupo="extra_carenagem")
    for ld, x in (("e", -2.5), ("d", 1.5)):
        m.cubo(f"carenagem_{ld}", (x, 11, -13), (x + 1, 15, -10), faces={"l" if ld == "e" else "o": "chassi"}, grupo="extra_carenagem")
    m.cubo("carenagem_baixo", (-1.5, 11, -13), (1.5, 12, -10), faces={"c": "chassi"}, grupo="extra_carenagem")
    m.cubo("para_brisa", (-2, 16, -12), (2, 18, -12), "vidro", grupo="extra_carenagem")

    # ---------------------------------------------------------------- as rodas (e os aros, sem o pneu)
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    for eixo, z in (("f", EIXO_F), ("t", EIXO_T)):
        dr.roda(m, f"roda_{eixo}", z, RAIO, 2, "rodas")
        dr.roda(m, f"aro_{eixo}", z, 3.5, 1, "aros", lado="aro_raios", banda="aro", y=RAIO, raio_lado=4.5)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita")
    return m


META["notas"] = (
    "Moto de rua de 150 cc, 30 x 12 x 18 px (1,9 x 0,75 x 1,1 m; o guidão e os espelhos dão a largura e a "
    "altura). O desenho pedia 32 de comprido, mas com os eixos em -10/+10 e o raio 5 o pneu da frente acaba em "
    "z -15 e a placa em +15 (a moto de verdade passa só 7 cm do entre-eixos mais uma roda): ficou 30, simétrico, "
    "sem o 'para-choque' de 1 px do rascunho. Não tem portas: porta_esquerda e porta_direita são grupos vazios "
    "(portas = 4, só o banco). O BANCO é o porta_malas: preso na quina da frente (0, 13, 1), levanta atrás com "
    "xRot +0,8 (o sentido da tampa do sedã; conferido na prévia); embaixo aparece a bandeja escura. Com o baú "
    "(extra_bau) o banco aberto entra no baú: não sortear o banco aberto quando o baú estiver ligado. NÃO AMASSA "
    "(sem zonas). As RODAS são planos com 'roda_raios' + a banda em octógono (_duas_rodas.roda): de lado, o "
    "círculo vazado; os AROS (rodas = 1) têm raio 3,5 (a moto desce 1,5, como TipoDeCarro.fundo(1)); sem as "
    "rodas (rodas = 2, que o desenho manda nunca sortear) o fundo é o cárter, a 3 px. Os GRUPOS GIRADOS (o jogo "
    "já lê a rotação dos grupos): garfo (25 graus em X, no eixo da frente: o garfo, a mesa, o farol, o painel, os "
    "piscas), cilindro (-15), silencioso (-10), descanso (-39 em Z) e extra_carenagem (25, como o garfo). O "
    "DESCANSO fica sempre aberto, à esquerda: a moto 'em pé' para sozinha com rolagem -12 graus (o pneu e o pé "
    "do descanso no chão, conferido na prévia girada). Deitada, para sozinha em -88 graus (à esquerda: a manopla "
    "e o pé do descanso) e +85 graus (à direita: a manopla e o silencioso). A 'secao' é a das rodas com pneu; "
    "com os aros (rodas = 1) os dois pontos de baixo, (-1, 0) e (1, 0), viram (-0,5, 1,5) e (0,5, 1,5): o pé do "
    "descanso fica mais baixo que o aro e a moto em pé quase não inclina (melhor deitar a moto sem pneu). "
    "EXTRAS: extra_bau (25%; o baú de entrega na cor 2, com a linha da tampa; sobe a altura para 19 em "
    "z 8..15, 7 de largura) e extra_carenagem (15%; a carenagem do farol na cor e o para-brisa fumê; fica dentro "
    "da caixa). A cor 2 (pintura2) só existe no baú: moto_pintura2.png. Piscas âmbar e placa lisa são cor fixa "
    "(cor:). Textura 128 x 64 no gerador (95 cubos; o empacotador da prévia, mais simples, pede 128 x 128). PRÉVIA: lab/previa_carros.py --rodas 1 esconde também os aros (ela "
    "junta todos os ocultos_padrao, e 'aros' é um deles); os aros foram conferidos com uma prévia à parte."
)


if __name__ == "__main__":
    mm = modelo()
    med = dr.medir(mm, META["perfil"])
    print({k: v for k, v in med.items() if k != "secao"})
    print("secao:", [list(p) for p in med["secao"]])
    print("assentos:", dr.assentos(med["secao"]))
    print("com extras:", {k: v for k, v in dr.medir(mm, META["perfil"], extras=True).items() if k != "secao"})
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
