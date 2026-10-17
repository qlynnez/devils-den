# -*- coding: utf-8 -*-
"""A PORTA DE CARRO CAÍDA (16/10/2026; o pedido do dono de 06/10/2026: "portas caídas"; redesenhada na atualização de variação, 17/10/2026:
as peças "indistinguíveis — parecem blocos pretos genéricos", o plano da variação §5.2 B): a porta que falta no carro (a ficha dele,
portaFaltando), deitada no chão do lado de onde saiu. A chapa de 2 px: a face de fora pintada (o jogo tinge com a cor do carro e mostra a
ferrugem do grau dele), com a maçaneta cromada e as duas dobradiças na beira da frente; a de dentro é o FORRO (o painel cinza-bege com o
descanso de braço, a maçaneta de dentro, a manivela e o alto-falante: a porta caída de cara no chão, 50%, mostra ele, JuntoDosCarros); a
MOLDURA DA JANELA vazia com as LASCAS do vidro presas na beira; a ponta de trás torta, levantada. 16 x 19 px (de 16 x 20: a porta do
hatch tem 15 de comprimento e 10 de altura até a linha da janela). Proposta do agente; a ajuda está em lab/veiculos/_peca_carro.py."""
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
    "largura": 19,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.03,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-8, 5, 2], [5, 8, 3]],
    "amassa": False,
}


def modelo():
    import _peca as pc
    import _peca_carro as pcc
    import gera_carros as gc
    m = gc.Modelo("peca_porta_de_carro", lado=128)
    pcc.preparar(m)
    # a folha (x de -10 a 1: a parte de baixo da porta, até a linha da janela): 2 px, a de fora pintada e a de dentro o forro
    pc.cubo(m, "folha", (-10.0, 0.0, -8.0), (1.0, 2.0, 5.0), "pintura", {"b": "forro"})
    # a ponta de trás torta: levantada 1 px (o vão escuro embaixo)
    pc.cubo(m, "folha_ponta", (-10.0, 1.0, 5.0), (1.0, 3.0, 8.0), "pintura", {"b": "forro"})
    # a maçaneta de fora (o cromo) e o friso de borracha na linha da janela
    pc.cubo(m, "macaneta", (-4.0, 2.0, 1.0), (-1.5, 2.5, 3.5), "cor:B4B6B2", {"b": "nada"})
    pc.cubo(m, "friso", (0.0, 2.0, -7.5), (1.0, 2.5, 4.5), "plastico", {"b": "nada"})
    # as duas dobradiças cromadas na beira da frente
    pc.cubo(m, "dobradica_0", (-8.0, 2.0, -8.0), (-6.0, 2.5, -7.0), "cor:B4B6B2", {"b": "nada"})
    pc.cubo(m, "dobradica_1", (-3.5, 2.0, -8.0), (-1.5, 2.5, -7.0), "cor:B4B6B2", {"b": "nada"})
    # a moldura da janela vazia: as duas colunas e a de cima, pintadas, de 1,5 px; as lascas do vidro presas na beira de dentro
    pc.cubo(m, "coluna_f", (1.0, 0.0, -8.0), (9.0, 1.5, -6.5), "pintura", {"b": "forro"})
    pc.cubo(m, "coluna_t", (1.0, 0.0, 6.5), (9.0, 1.5, 8.0), "pintura", {"b": "forro"})
    pc.cubo(m, "moldura_cima", (7.5, 0.0, -6.5), (9.0, 1.5, 6.5), "pintura", {"b": "forro"})
    for i, (x0, z0, x1, z1) in enumerate(((1.5, -6.5, 3.0, -5.0), (4.0, -6.5, 5.0, -5.5), (6.0, -4.0, 7.5, -2.5), (6.5, 1.0, 7.5, 3.0),
                                          (2.0, 5.5, 3.5, 6.5), (5.0, 5.0, 6.0, 6.5))):
        pc.cubo(m, f"lasca_{i}", (x0, 0.0, z0), (x1, 0.75, z1), "lasca", {"b": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
