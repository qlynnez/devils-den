# -*- coding: utf-8 -*-
"""A PORTA DE CARRO CAÍDA (16/10/2026; o pedido do dono de 06/10/2026: "portas caídas"): a porta que falta no carro (a ficha dele,
portaFaltando), deitada no chão do lado de onde saiu, de face para fora para cima: a folha pintada (o jogo tinge com a cor do carro e
mostra a ferrugem do grau dele), o forro escuro embaixo, a maçaneta, e a MOLDURA DA JANELA vazia (o vidro estourou na queda: vê-se o
chão pelo vão). 1 x 1,25 bloco (16 x 20 px: a folha de 11 e a janela de 9; a porta do hatch tem 15 de comprimento e 10 de altura até
a linha da janela), 1 px de chapa, a ponta de trás um pouco levantada (torta). Proposta do agente; a ajuda está em
lab/veiculos/_peca_carro.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PORTA_DE_CARRO",
    "categoria": "PECA",
    "comprimento": 16,
    "largura": 20,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.03,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-8, 8, 2]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_porta_de_carro", lado=128)
    pcc.preparar(m)
    baixo = {"b": "interior"}
    # a folha (x de -10 a 1: a parte de baixo da porta, até a linha da janela), a ponta de trás 0,5 px mais alta (torta)
    pc.cubo(m, "folha", (-10.0, 0.0, -8.0), (1.0, 1.0, 4.0), "pintura", baixo)
    pc.cubo(m, "folha_ponta", (-10.0, 0.0, 4.0), (1.0, 1.5, 8.0), "pintura", baixo)
    # a maçaneta (o plástico escuro) e o friso de borracha na linha da janela
    pc.cubo(m, "macaneta", (-4.0, 1.0, 1.0), (-2.5, 2.0, 3.5), "plastico", {"b": "nada"})
    pc.cubo(m, "friso", (0.0, 1.0, -7.5), (1.0, 1.5, 4.0), "plastico", {"b": "nada"})
    # a moldura da janela vazia: as duas colunas e a de cima, pintadas, mais finas que a folha
    pc.cubo(m, "coluna_f", (1.0, 0.0, -8.0), (9.0, 0.75, -7.0), "pintura", baixo)
    pc.cubo(m, "coluna_t", (1.0, 0.0, 7.0), (9.0, 0.75, 8.0), "pintura", baixo)
    pc.cubo(m, "moldura_cima", (9.0, 0.0, -8.0), (10.0, 0.75, 8.0), "pintura", baixo)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
