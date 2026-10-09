# -*- coding: utf-8 -*-
"""O CONTÊINER DE PORÃO SOLTO (M4A2e2, 08/10/2026): o contêiner de bagagem do porão de um jato (o do tipo LD3: a base de 1,56 m, o
alto de 1,63 m e, em cima, 2,0 m de largura, com o canto chanfrado de um lado, o que encaixa na curva do porão), caído do avião
partido ou deixado no pátio. A chapa de alumínio com as juntas (a pintura: o jogo tinge com o cinza do metal ou com a cor da
companhia), a base de alumínio, o quadro da porta e a cortina de lona rasgada na frente (a porta do contêiner: por trás dela, o
escuro de dentro), as duas cintas soltas. De pé (rolagem 0), tombado de lado (±90) ou de boca para baixo (180). 24 x 32 x 26 px.
Proposta do agente; as peças e o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_CONTEINER",
    "categoria": "PECA",
    "comprimento": 24,
    "largura": 32,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.12,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "perfil": [[-12, 12, 26]],
    "amassa": False,
}

CHAPA = "juntas:6"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_conteiner", lado=256)
    pc.preparar(m)
    # a base de alumínio (o pé da carga), debaixo do corpo
    pc.cubo(m, "base", (-16.0, 0.0, -10.2), (9.0, 1.5, 12.0), "aluminio")
    # o corpo (a chapa com as juntas) e o canto chanfrado em dois degraus do lado direito (+x)
    pc.cubo(m, "corpo", (-16.0, 1.5, -10.2), (9.0, 26.0, 11.0), CHAPA, {"n": "interior_aviao", "b": "nada"})
    pc.cubo(m, "chanfro_1", (9.0, 4.0, -10.2), (12.5, 26.0, 11.0), CHAPA, {"n": "interior_aviao"})
    pc.cubo(m, "chanfro_2", (12.5, 8.0, -10.2), (16.0, 26.0, 11.0), CHAPA, {"n": "interior_aviao"})
    # a cortina de lona rasgada na frente (um plano: a face de fora pinta, a de dentro não) e o quadro da porta por fora dela
    pc.cubo(m, "cortina", (-15.0, 2.5, -10.5), (15.0, 25.0, -10.5), "lona_rasgada", {"s": "nada"})
    pc.cubo(m, "quadro_e", (-16.0, 1.5, -12.0), (-15.0, 26.0, -11.0), "aluminio")
    pc.cubo(m, "quadro_d", (15.0, 8.0, -12.0), (16.0, 26.0, -11.0), "aluminio")
    pc.cubo(m, "quadro_cima", (-15.0, 25.0, -12.0), (15.0, 26.0, -11.0), "aluminio")
    pc.cubo(m, "quadro_baixo", (-15.0, 1.5, -12.0), (9.0, 2.5, -11.0), "aluminio")
    pc.cubo(m, "quadro_chanfro", (9.0, 2.5, -12.0), (15.0, 3.5, -11.0), "aluminio")
    # as cintas soltas, penduradas do quadro de cima (a lona escura)
    for i, x in enumerate((-9.0, 4.0)):
        pc.cubo(m, f"cinta_{i}", (x, 8.0, -10.8), (x + 1.2, 25.0, -10.8), "cor:3A3C40", {"s": "nada"}, uv="conteiner/cinta")
    # os cantos de alumínio de trás (as cantoneiras, por fora da chapa de trás)
    for i, (x0, x1) in enumerate(((-16.0, -14.5), (14.5, 16.0))):
        pc.cubo(m, f"canto_{i}", (x0, 8.0 if i else 1.5, 11.0), (x1, 26.0, 12.0), "aluminio", {"n": "nada"})
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
