# -*- coding: utf-8 -*-
"""O CAPÔ AMASSADO (16/10/2026; o pedido do dono de 06/10/2026: "rodas, pneus e peças jogados perto"; redesenhado na atualização de
variação, 17/10/2026: o plano §5.2 B, "o capô em tenda"): o capô que a batida de frente arrancou (a frente amassada de grau pesado), caído na
frente do carro, dobrado em TENDA (a mesma dobra do amassado do carro): as duas águas de chapa pintada (o jogo tinge com a cor do carro e
mostra a ferrugem do grau dele) subindo até a crista atravessada, a 5 px do chão, com o brilho; por baixo, à mostra pela ponta e pelos lados
que levantaram, o ESQUELETO de reforço (o primer escuro com o X); as dobradiças atrás e o fecho na frente. 24 x 17 px (o capô do hatch tem
26 de largura e ~19 de comprimento: dobrado, encolhe). As águas são grupos girados em X (o jogo lê a rotação dos grupos); a crista, o fecho e
as dobradiças, retos (as medidas da ficha). Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

import math

META = {
    "tipo": "PECA_CAPO",
    "categoria": "PECA",
    "comprimento": 17,
    "largura": 24,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.03,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-9, -4, 3], [-4, 5, 5], [5, 9, 3]],
    "amassa": False,
}
CRISTA_Z = 1.0
CRISTA_Y = 5.0
FRENTE_Z = -8.5
TRAS_Z = 8.5


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_capo", lado=128)
    pcc.preparar(m)
    # a água da frente: do fecho (z -8,5, no chão) até a crista; a de trás, da crista às dobradiças (z 8,5); cada uma num grupo girado em X
    # em volta da beira dela no chão (o sinal: o fim da chapa sobe)
    lf = math.hypot(CRISTA_Z - FRENTE_Z, CRISTA_Y)
    lt = math.hypot(TRAS_Z - CRISTA_Z, CRISTA_Y)
    af = math.degrees(math.atan2(CRISTA_Y, CRISTA_Z - FRENTE_Z))
    at = math.degrees(math.atan2(CRISTA_Y, TRAS_Z - CRISTA_Z))
    m.grupo("agua_frente", (0.0, 0.0, FRENTE_Z), rotacao=(round(-af, 2), 0, 0))
    pc.cubo(m, "agua_frente", (-12.0, 0.0, FRENTE_Z), (12.0, 1.0, FRENTE_Z + round(lf * 2) / 2), "pintura", {"b": "esqueleto", "n": "esqueleto"},
            "agua_frente")
    m.grupo("agua_tras", (0.0, 0.0, TRAS_Z), rotacao=(round(at, 2), 0, 0))
    pc.cubo(m, "agua_tras", (-12.0, 0.0, TRAS_Z - round(lt * 2) / 2), (12.0, 1.0, TRAS_Z), "pintura", {"b": "esqueleto", "s": "esqueleto"},
            "agua_tras")
    # a crista (o vinco da dobra, com o brilho: a chapa esticada) e o fecho na frente e as dobradiças atrás, no chão
    pc.cubo(m, "crista", (-12.0, CRISTA_Y - 0.5, CRISTA_Z - 0.5), (12.0, CRISTA_Y, CRISTA_Z + 0.5), "pintura", {"b": "nada"})
    pc.cubo(m, "fecho", (-1.0, 0.0, FRENTE_Z), (1.0, 1.0, FRENTE_Z + 1.0), "aco_escuro", {"b": "nada"})
    for k, x in enumerate((-9.0, 7.0)):
        pc.cubo(m, f"dobradica_{k}", (x, 0.0, TRAS_Z - 1.0), (x + 2.0, 1.0, TRAS_Z), "aco_escuro", {"b": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
