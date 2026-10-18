# -*- coding: utf-8 -*-
"""O PATINETE ELÉTRICO (a decoração parte 3, a frente 1C, 18/10/2026; a linha `patinete` da lista, RU 14: o elétrico de aluguel e o
particular, largados nas calçadas da metrópole). Proposta do agente; a palavra final é a foto no jogo. Nenhuma letra nem nome de
marca (a regra do dono): a frota de aluguel é a cor (Pinturas.patinete: a cor da frota da cidade, ou a cor comum no particular).

- o DECK baixo com a lixa preta em cima e, por baixo, o COMPARTIMENTO DA BATERIA (as quatro paredes); a bateria é o acessório
  "bateria": sem ela, a caixa vazia (a energia é a moeda: a ideia só mostra a falta, nada mais);
- a HASTE inclinada 10 graus para trás (o grupo girado no eixo da frente), o guidão com as manoplas e o visor apagado, o garfo;
- as rodas pequenas (8 polegadas: raio 2), o para-lama de trás na cor, o pescoço do deck;
- o DESCANSO lateral à esquerda, aberto (o de pé se apoia nele).

Medidas: 20 x 9 px de caixa (1,25 x 0,56 m; o guidão dá a largura), 21 de alto (o visor). Não amassa. Não tem portas.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_carros as gc  # noqa: E402
import _duas_rodas as dr  # noqa: E402

EIXO_F, EIXO_T = -8, 8
HASTE = 10.0              # a inclinação da haste (graus; o topo vai para trás)
DESCANSO = -55.0

META = {
    "tipo": "PATINETE",
    "categoria": "MAQUINA",
    "comprimento": 20,
    "largura": 9,
    "perfil": [[-10, 10, 20]],
    "alturaMaxima": 20,
    "eixoFrente": -8,
    "eixoTras": 8,
    "raio": 2,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.01,
    "amassa": False,
    "fundoSemRodas": 1,
    "extras": {"bateria": 0.0},
    "secao": [[-4.5, 18.0], [-3.9, 1.3], [-3.4, 0.4], [-1.0, 0.0], [1.0, 0.0], [2.0, 1.0], [4.5, 18.0], [4.5, 19.0], [1.0, 20.0],
              [-1.0, 20.0], [-4.5, 19.0]],
    # as poses em que ele para sozinho (_duas_rodas.assentos): no descanso -9,5 graus, deitado -87,9 (a manopla e o descanso) ou +81,6
    "poses": {"descanso": -9.5, "esquerda": -87.9, "direita": 81.6},
}


def modelo():
    m = gc.Modelo("patinete", lado=64)
    m.amassa = False
    m.ferrugem_fina = True
    # ---------------------------------------------------------------- o deck e o compartimento da bateria
    m.cubo("deck", (-2, 2, -5), (2, 3, 6), "pintura", faces={"c": "cor:2A2A2A", "b": "chassi"})
    for ld, x in (("e", -2), ("d", 1)):
        m.cubo(f"parede_{ld}", (x, 1, -5), (x + 1, 2, 8), "pintura", faces={"l" if ld == "e" else "o": "chassi"})
    m.cubo("parede_f", (-1, 1, -5), (1, 2, -4), "chassi")
    m.cubo("parede_t", (-1, 1, 5), (1, 2, 6), "chassi")
    m.grupo("extra_bateria", (0, 0, 0))
    m.cubo("bateria", (-1, 1, -4), (1, 2, 5), "cor:3A3C40", grupo="extra_bateria")
    # o pescoço (do deck à haste) e o para-lama de trás
    m.cubo("pescoco", (-1.5, 1, -7), (1.5, 3, -5), "aco_escuro")
    m.cubo("para_lama_t", (-1, 4, 6), (1, 5, 10), "pintura", faces={"b": "chassi"})
    # ---------------------------------------------------------------- a haste inclinada, o garfo, o guidão e o visor
    m.grupo("haste", (0, 2, EIXO_F), rotacao=(HASTE, 0, 0))
    m.cubo("garfo", (-1, 1, -8.5), (1, 4, -7.5), "aco_escuro", grupo="haste")
    m.cubo("haste", (-0.5, 4, -8.5), (0.5, 18, -7.5), "pintura", grupo="haste")
    # o guidão, as manoplas e o visor fora do grupo girado (no topo da haste girada: y 18,7, z -5,0), para a caixa da ficha os ver
    m.cubo("guidao", (-3, 18, -5.5), (3, 19, -4.5), "aco_escuro")
    for ld, x in (("e", -4.5), ("d", 3)):
        m.cubo(f"manopla_{ld}", (x, 18, -5.5), (x + 1.5, 19, -4.5), "plastico")
    m.cubo("visor_vidro", (-1, 19, -5.5), (1, 20, -4.5), "cor:22252A", faces={"c": "vidro"})
    m.cubo("farol", (-0.5, 16, -9.5), (0.5, 17, -8.5), "farol", grupo="haste")
    # ---------------------------------------------------------------- o descanso
    m.grupo("descanso", (-2, 2, 1.5), rotacao=(0, 0, DESCANSO))
    m.cubo("descanso", (-2.5, 0, 1), (-1.5, 2, 2), "aco_escuro", grupo="descanso")
    # ---------------------------------------------------------------- as rodas pequenas (e os aros, sem o pneu)
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    for eixo, z in (("f", EIXO_F), ("t", EIXO_T)):
        m.cubo(f"roda_{eixo}", (-1, 0, z - 2), (1, 4, z + 2), "pneu", faces={"l": "roda", "o": "roda"}, grupo="rodas")
        m.cubo(f"aro_{eixo}", (-0.5, 0.5, z - 1.5), (0.5, 3.5, z + 1.5), "aro", faces={"l": "aro_lado", "o": "aro_lado"}, grupo="aros")
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    mm = modelo()
    med = dr.medir(mm, META["perfil"])
    print({k: v for k, v in med.items() if k != "secao"})
    print("secao:", [list(p) for p in med["secao"]])
    print("assentos:", dr.assentos(med["secao"]))
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
