# -*- coding: utf-8 -*-
"""OS DESENHOS COMPARTILHADOS DO PÁTIO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §4, "um desenho por objeto real"):
o CALÇO DE RODA e o MACACO TRIPÉ nascem aqui, como extras do caça em manutenção (lab/veiculos/caca.py); quem vem depois usa as mesmas
funções: o `calco_de_roda` (4C, o BlocoMiudo do pátio) e o `macaco_de_aviao` (4A, o móvel do hangar). A MALA PARADA da esteira de porão
(lab/veiculos/esteira_de_porao.py) é a mala rígida e a bolsa de viagem do lab/gera_miudos_2c.py, em escala de veículo. O "_" do nome: o
gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos).

As convenções são as de lab/gera_carros.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X. Sem palavra, sem logotipo,
sem número. Proposta do agente; a palavra final é a foto no jogo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

# as cores (fixas: o calço e o macaco não tingem com a cor do veículo)
AMARELO_DE_PATIO = "cor:C8A23A"
BORRACHA_PRETA = "cor:2E2C2A"
CORDA = "tecido:C8C0A8"
ACO = "aco"


def calco(m, nome, x, z, ao_longo_de_x=False, grupo="carro", cor=AMARELO_DE_PATIO, folga=0.3):
    """UM CALÇO (a cunha de 0,45 x 0,2 x 0,15 m: 7 x 3 x 2,4 px), em dois degraus (a rampa da face côncava para a roda): o pé de 7 de
    comprimento e 1,4 de alto e o degrau de cima, de 4, até 2,4. O meio em (x, z), no chão (y 0); ao comprido em z (ou em x). 'folga': a
    distância para o chão (as faces não se cobrem)."""
    if ao_longo_de_x:
        m.cubo(f"{nome}_pe", (x - 3.5, folga, z - 1.5), (x + 3.5, 1.4, z + 1.5), cor, grupo=grupo)
        m.cubo(f"{nome}_degrau", (x - 2.5, 1.4, z - 1.5), (x + 1.5, 2.4, z + 1.5), cor, {"b": "nada"}, grupo=grupo)
    else:
        m.cubo(f"{nome}_pe", (x - 1.5, folga, z - 3.5), (x + 1.5, 1.4, z + 3.5), cor, grupo=grupo)
        m.cubo(f"{nome}_degrau", (x - 1.5, 1.4, z - 2.5), (x + 1.5, 2.4, z + 1.5), cor, {"b": "nada"}, grupo=grupo)


def par_de_calcos(m, nome, x, z, raio_da_roda, grupo="carro", cor=AMARELO_DE_PATIO):
    """O PAR DE CALÇOS de uma roda (o meio da roda em (x, z), o raio dela): um na frente e um atrás do pneu, e a corda de náilon de 1 px que os
    liga, passando do lado de fora da roda."""
    zf = z - raio_da_roda - 2.2
    zt = z + raio_da_roda + 2.2
    calco(m, f"{nome}_f", x, zf, grupo=grupo, cor=cor)
    calco(m, f"{nome}_t", x, zt, grupo=grupo, cor=cor)
    m.cubo(f"{nome}_corda", (x + 1.8, 0.3, zf), (x + 2.3, 0.7, zt), CORDA, grupo=grupo)


def macaco_tripe(m, nome, x, z, altura, pai="carro", cor=AMARELO_DE_PATIO, y0=0.0):
    """O MACACO TRIPÉ de avião (o tripé de aço amarelo: as três pernas abertas com as sapatas, o cilindro hidráulico no meio com o fuso e a
    cabeça redonda): o pé no chão em (x, z), a cabeça em 'altura' (px; o tripé de 28 px tem a cabeça a 1,75 m). Cada perna é um grupo com o
    giro em Y (a direção dela) e um filho com a inclinação em X (os giros de um eixo só: nada de ordem de Euler). 'y0': o chão (o caça erguido
    no macaco tem o chão do modelo 6 px abaixo das rodas)."""
    g = f"{nome}"
    m.grupo(g, (x, y0, z), pai=pai)
    altura = altura - y0
    colar = max(6.0, altura * 0.42)
    # o cilindro (a camisa grossa embaixo, o fuso fino em cima) e a cabeça redonda
    m.cubo(f"{nome}_camisa", (x - 1.5, y0 + 2, z - 1.5), (x + 1.5, y0 + colar + 4, z + 1.5), cor, grupo=g)
    m.cubo(f"{nome}_fuso", (x - 0.75, y0 + colar + 4, z - 0.75), (x + 0.75, y0 + altura - 1, z + 0.75), ACO, {"b": "nada"}, grupo=g)
    m.cubo(f"{nome}_cabeca", (x - 2, y0 + altura - 1, z - 2), (x + 2, y0 + altura, z + 2), ACO, grupo=g)
    m.cubo(f"{nome}_bomba", (x + 1.5, y0 + colar - 1, z - 0.5), (x + 3.5, y0 + colar + 1, z + 0.5), BORRACHA_PRETA, {"l": "nada"}, grupo=g)
    # as três pernas: do colar ao chão, abertas 30 graus da vertical, a 120 graus uma da outra
    comprimento = colar / 0.866
    for k, giro in enumerate((0, 120, 240)):
        gy = f"{nome}_perna{k}"
        m.grupo(gy, (x, y0 + colar, z), pai=g, rotacao=(0, giro, 0))
        gx = f"{nome}_perna{k}_inclinada"
        m.grupo(gx, (x, y0 + colar, z), pai=gy, rotacao=(30, 0, 0))
        m.cubo(f"{nome}_perna{k}_tubo", (x - 0.75, y0 + colar - comprimento, z - 0.75), (x + 0.75, y0 + colar, z + 0.75), cor, grupo=gx)
        m.cubo(f"{nome}_perna{k}_sapata", (x - 1.5, y0 + colar - comprimento - 0.6, z - 1.5), (x + 1.5, y0 + colar - comprimento, z + 1.5), ACO,
               grupo=gx)
    return g
