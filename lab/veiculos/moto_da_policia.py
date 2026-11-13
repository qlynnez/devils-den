# -*- coding: utf-8 -*-
"""A MOTO DA POLÍCIA (a decoração parte 3, a frente 1C, 18/10/2026; o pedido do dono: a moto de patrulha, a TRAIL ALTA, com os
batedores; a linha `moto_da_policia` da lista, EM 1). Proposta do agente; a palavra final é a foto no jogo. Sem palavra nenhuma
escrita (a placa lisa; a farda é só a cor).

- a TRAIL: as rodas maiores (raio 5,5), o garfo longo inclinado 26 graus, o PARA-LAMA ALTO da frente (preso na mesa, longe do pneu),
  o farol pequeno no garfo, o banco comprido e reto, a rabeta alta, o escape alto pela direita, o protetor de cárter e o PROTETOR DE
  MOTOR (as barras dos dois lados do motor);
- a FARDA: o tanque, os para-lamas e a rabeta na cor 1 (a da farda da cidade: Pinturas.motoDaPolicia), as tampas laterais e os
  alforjes na cor 2 (a outra cor da farda);
- os ACESSÓRIOS (a chance da ficha é 0: quem liga é o lugar, MotosDaPolicia): o para-brisa alto, o giroflex no mastro atrás do banco
  (as lentes vermelha e azul, apagadas: nada aceso), a sirene no protetor de motor, os ALFORJES rígidos (o da esquerda e o da direita,
  cada um o seu: o arrancado é o que falta), o bauleto, a antena e o CAVALETE CENTRAL (a pose em pé, a rolagem 0);
- o DESCANSO lateral, aberto à esquerda, como o da moto (a moto em pé se apoia nele).

Medidas: 34 x 14 px de caixa (2,1 x 0,9 m; o guidão largo dá a largura), o eixo da frente em z -11,5 e o de trás em +11,5. Não amassa.
Não tem portas (os grupos das portas e o porta-malas são vazios).
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_carros as gc  # noqa: E402
import _duas_rodas as dr  # noqa: E402

GARFO = 26.0              # a inclinação do garfo (graus; o topo vai para trás)
EIXO_F, EIXO_T = -11.5, 11.5
RAIO = 5.5                # a roda de trail (0,69 m)
DESCANSO = -40.0          # o giro do descanso em Z (o pé vai para a esquerda, -X)
AMBAR = "C27A2C"
PLACA = "C8C4B8"
LENTE_VERMELHA = "8E3A32"  # as lentes do giroflex, apagadas
LENTE_AZUL = "34507E"

META = {
    "tipo": "MOTO_DA_POLICIA",
    "categoria": "MAQUINA",
    "comprimento": 34,
    "largura": 14,
    "perfil": [[-17, 17, 21]],
    "alturaMaxima": 21,
    "eixoFrente": -11,
    "eixoTras": 11,
    "raio": 5.5,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.16,
    "amassa": False,
    "fundoSemRodas": 3,
    "extras": {"alforje_d": 0.0, "alforje_e": 0.0, "antena": 0.0, "bauleto": 0.0, "cavalete": 0.0, "giroflex": 0.0, "para_brisa": 0.0,
               "sirene": 0.0, "socorro_chama": 0.0, "socorro_cruz": 0.0},
    # o corte de lado a lado, medido com _duas_rodas.medir (rodar este arquivo sozinho imprime)
    # o para-brisa fica no grupo girado do garfo (a conta do tipos_java não gira): o trecho dele, medido com a rotação
    "perfilExtras": {"para_brisa": [-8, -5, 24]},
    "secao": [[-7.0, 18.0], [-6.2, 1.7], [-5.5, 1.1], [-1.0, 0.0], [1.0, 0.0], [5.0, 6.0], [7.0, 18.0], [7.0, 19.0], [6.0, 21.0],
              [-6.0, 21.0], [-7.0, 19.0]],
    # as poses em que ela para sozinha (_duas_rodas.assentos): no descanso -13,7 graus (o pneu e o pé do descanso), deitada -87,2 (a
    # manopla e o descanso) ou +80,5 (a manopla e o silencioso); no cavalete, 0
    "poses": {"descanso": -13.7, "esquerda": -87.2, "direita": 80.5, "cavalete": 0.0},
}


def no_garfo(y, z):
    """Onde um ponto (y, z) do garfo (desenhado em pé) vai parar com o giro do garfo em volta do eixo da frente."""
    a = math.radians(GARFO)
    dy, dz = y - RAIO, z - EIXO_F
    return (RAIO + dy * math.cos(a) - dz * math.sin(a), EIXO_F + dy * math.sin(a) + dz * math.cos(a))


def modelo():
    m = gc.Modelo("moto_da_policia", lado=128)
    m.amassa = False
    m.ferrugem_fina = True

    # ---------------------------------------------------------------- o motor, o quadro, os protetores e o escape
    m.cubo("carter", (-2, 4, -5), (2, 8, 1), "aco", faces={"c": "motor"})
    m.cubo("protetor_carter", (-2, 3, -5), (2, 4, 2), "aco_escuro")
    m.grupo("cilindro", (0, 8, -4), rotacao=(-12, 0, 0))
    m.cubo("cilindro", (-1.5, 7, -6), (1.5, 11, -2), "motor", grupo="cilindro")
    m.cubo("quadro_pescoco", (-1, 12, -9), (1, 14, -7), "aco_escuro")
    m.cubo("quadro_frente", (-0.5, 4, -6), (0.5, 12, -5), "aco_escuro")
    # o protetor de motor: as barras dos dois lados, na frente do motor, e a travessa
    for ld, x in (("e", -4), ("d", 3)):
        m.cubo(f"protetor_{ld}", (x, 5, -7), (x + 1, 11, -6), "aco_escuro")
    m.cubo("protetor_travessa", (-3, 10, -7), (3, 11, -6), "aco_escuro")
    # o escape pela direita: desce na frente do motor, passa do lado dele e vai até debaixo do alforje
    m.cubo("escape_desce", (2, 4, -6), (3, 8, -5), "aco_escuro")
    m.cubo("escape_meio", (2, 7, -5), (3, 8, 3), "aco_escuro")
    m.grupo("silencioso", (4, 7, 4), rotacao=(-6, 0, 0))
    m.cubo("silencioso", (3, 6, 4), (5, 8, 13), "aco", faces={"s": "aco_escuro"}, grupo="silencioso")

    # ---------------------------------------------------------------- o tanque, as tampas, o banco, a rabeta
    m.cubo("tanque", (-3, 12, -7), (3, 15, 0))
    m.cubo("tanque_alto", (-2, 15, -6), (2, 16, -1))
    m.cubo("tampa_lateral", (-3, 10, 0), (3, 13, 5), "pintura2", faces={"c": "chassi"})
    m.cubo("banco", (-2, 14, -1), (2, 16, 11), "banco", faces={"b": "chassi"})
    m.cubo("rabeta", (-1.5, 13, 9), (1.5, 15, 17), faces={"s": "lanterna", "b": "chassi"})
    for ld, x in (("e", -2.5), ("d", 1.5)):
        m.cubo(f"pisca_t_{ld}", (x, 13, 15), (x + 1, 14, 16), f"cor:{AMBAR}")
    m.cubo("placa", (-1.5, 10, 16), (1.5, 12, 17), f"cor:{PLACA}")
    m.cubo("suporte_placa", (-0.5, 12, 15), (0.5, 13, 17), "aco_escuro")

    # ---------------------------------------------------------------- a balança, o amortecedor, as pedaleiras, o descanso
    for ld, x in (("e", -2.5), ("d", 1.5)):
        m.cubo(f"balanca_{ld}", (x, 5, 1), (x + 1, 6, 12), "aco_escuro")
    m.cubo("amortecedor", (-0.5, 6, 2), (0.5, 12, 3), "aco")
    for ld, x in (("e", -4), ("d", 2)):
        m.cubo(f"pedaleira_{ld}", (x, 5, 0), (x + 2, 6, 1), "aco_escuro")
    m.grupo("descanso", (-2, 6, 1.5), rotacao=(0, 0, DESCANSO))
    m.cubo("descanso", (-2.5, 0, 1), (-1.5, 6, 2), "aco_escuro", grupo="descanso")

    # ---------------------------------------------------------------- o garfo longo (desenhado em pé, girado no eixo)
    m.grupo("garfo", (0, RAIO, EIXO_F), rotacao=(GARFO, 0, 0))
    for ld, x in (("e", -2), ("d", 1)):
        m.cubo(f"garfo_{ld}", (x, 4, -12), (x + 1, 18, -11), "aco", grupo="garfo")
    m.cubo("cabecote", (-1, 16, -12), (1, 18, -11), "aco_escuro", grupo="garfo")
    m.cubo("mesa", (-2.5, 18, -12.5), (2.5, 19, -10.5), "aco_escuro", grupo="garfo")
    m.cubo("mesa_baixa", (-2.5, 14, -12.5), (2.5, 15, -10.5), "aco_escuro", grupo="garfo")
    m.cubo("farol", (-1.5, 15, -14), (1.5, 18, -12), "plastico", faces={"n": "farol"}, grupo="garfo")
    m.cubo("painel", (-1.5, 19, -12.5), (1.5, 20, -10.5), "plastico", faces={"c": "vidro"}, grupo="garfo")
    for ld, x in (("e", -3.5), ("d", 2.5)):
        m.cubo(f"pisca_f_{ld}", (x, 16, -13), (x + 1, 17, -12), f"cor:{AMBAR}", grupo="garfo")
    # o PARA-LAMA ALTO da trail, preso na mesa de baixo, longe do pneu
    m.cubo("para_lama_alto", (-1.5, 13, -16), (1.5, 14, -8), faces={"b": "chassi"}, grupo="garfo")
    m.cubo("disco_freio", (-1.5, RAIO - 2.5, EIXO_F - 2.5), (-1.5, RAIO + 2.5, EIXO_F + 2.5), "aro_lado")

    # ---------------------------------------------------------------- o guidão largo, os protetores de mão e os espelhos
    yt, zt = no_garfo(19.5, -11.5)
    zg = round(zt, 1)
    yg = math.floor(yt)
    m.cubo("guidao", (-5, yg, zg - 0.5), (5, yg + 1, zg + 0.5), "aco")
    for ld, x in (("e", -7), ("d", 5)):
        m.cubo(f"manopla_{ld}", (x, yg, zg - 0.5), (x + 2, yg + 1, zg + 0.5), "plastico")
        m.cubo(f"protetor_mao_{ld}", (x, yg, zg - 1.5), (x + 2, yg + 1, zg - 0.5), "pintura2")
    for ld, x in (("e", -5), ("d", 4)):
        m.cubo(f"espelho_haste_{ld}", (x, yg + 1, zg - 0.5), (x + 1, yg + 2, zg + 0.5), "aco_escuro")
    for ld, x in (("e", -6), ("d", 4)):
        m.cubo(f"espelho_{ld}", (x, yg + 2, zg - 0.5), (x + 2, yg + 3, zg + 0.5), "plastico", faces={"s": "vidro"})

    # ---------------------------------------------------------------- os acessórios da polícia
    m.grupo("extra_para_brisa", (0, RAIO, EIXO_F), rotacao=(GARFO, 0, 0))
    m.cubo("para_brisa", (-2.5, 20, -14), (2.5, 24, -14), "vidro", grupo="extra_para_brisa")
    m.cubo("para_brisa_moldura", (-2.5, 19, -14.5), (2.5, 20, -13.5), "plastico", grupo="extra_para_brisa")
    m.grupo("extra_giroflex", (0, 0, 0))
    m.cubo("giroflex_mastro", (-0.5, 15, 13), (0.5, 19, 14), "aco_escuro", grupo="extra_giroflex")
    m.cubo("giroflex_vermelha", (-2, 19, 13), (0, 20, 14), f"cor:{LENTE_VERMELHA}", grupo="extra_giroflex")
    m.cubo("giroflex_azul", (0, 19, 13), (2, 20, 14), f"cor:{LENTE_AZUL}", grupo="extra_giroflex")
    m.grupo("extra_sirene", (0, 0, 0))
    m.cubo("sirene", (4, 7, -8), (6, 9, -6), "aco_escuro", faces={"n": "grade"}, grupo="extra_sirene")
    tampa = "pintura2+faixa:2A2826:1:2"
    for ld, x in (("e", -6), ("d", 3)):
        m.grupo(f"extra_alforje_{ld}", (0, 0, 0))
        m.cubo(f"alforje_{ld}", (x, 9, 7), (x + 3, 14, 14), "pintura2", faces={"n": tampa, "s": tampa, "l": tampa, "o": tampa, "b": "chassi"},
               grupo=f"extra_alforje_{ld}")
    # a 2ª parte da 4C (10/11/2026; o corte da 1C, a ficha EM 1: a PINTURA DE RESGATE, a moto vermelha dos bombeiros com os alforjes brancos):
    # a CHAMA nos dois lados do tanque e a CRUZ vermelha no quadrado branco do lado de fora de cada alforje; o decalque 0,3 px por fora da
    # chapa (nada no mesmo plano), nos nomes depois dos de antes (os bits de antes não andam)
    m.grupo("extra_socorro_chama", (0, 0, 0))
    for ld, x, face in (("e", -3.3, "o"), ("d", 3.3, "l")):
        m.cubo(f"socorro_chama_{ld}", (x, 12.3, -6.5), (x, 14.7, -0.5), "nada", faces={face: "chama"}, grupo="extra_socorro_chama")
    m.grupo("extra_socorro_cruz", (0, 0, 0))
    for ld, x, face in (("e", -6.3, "o"), ("d", 6.3, "l")):
        m.cubo(f"socorro_cruz_{ld}", (x, 9.5, 8.5), (x, 13.5, 12.5), "nada", faces={face: "cor:D8D6CE+cruz:A8302A:12"}, grupo="extra_socorro_cruz")
    m.grupo("extra_bauleto", (0, 0, 0))
    m.cubo("bauleto_bagageiro", (-2, 15, 11), (2, 16, 16), "aco_escuro", grupo="extra_bauleto")
    m.cubo("bauleto", (-3, 16, 11), (3, 20, 16), faces={"b": "chassi", "n": "pintura+faixa:2A2826:1:2"}, grupo="extra_bauleto")
    m.grupo("extra_antena", (0, 0, 0))
    m.cubo("antena", (-2, 15, 15), (-1, 27, 16), "aco_escuro", grupo="extra_antena")
    m.grupo("extra_cavalete", (0, 0, 0))
    for ld, x in (("e", -2), ("d", 1)):
        m.cubo(f"cavalete_{ld}", (x, 0, 2), (x + 1, 5, 3), "aco_escuro", grupo="extra_cavalete")
    m.cubo("cavalete_pe", (-2, 0, 1), (2, 1, 2), "aco_escuro", grupo="extra_cavalete")

    # ---------------------------------------------------------------- as rodas (com cravos: a banda escura) e os aros
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    for eixo, z in (("f", EIXO_F), ("t", EIXO_T)):
        dr.roda(m, f"roda_{eixo}", z, RAIO, 2, "rodas")
        dr.roda(m, f"aro_{eixo}", z, 4, 1, "aros", lado="aro_raios", banda="aro", y=RAIO, raio_lado=5)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


def medir():
    mm = modelo()
    med = dr.medir(mm, META["perfil"])
    return mm, med


if __name__ == "__main__":
    mm, med = medir()
    print({k: v for k, v in med.items() if k != "secao"})
    print("secao:", [list(p) for p in med["secao"]])
    print("assentos:", dr.assentos(med["secao"]))
    print("com extras:", {k: v for k, v in dr.medir(mm, META["perfil"], extras=True).items() if k != "secao"})
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
