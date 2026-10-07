# -*- coding: utf-8 -*-
"""O TRUQUE SOLTO (M4A1b): o truque de dois eixos do vagão, arrancado no descarrilamento e jogado ao lado (o estudo dos
trens, 4.2: o vagão sem o truque apoia o estrado no chão, e o truque fica de 1 a 4 blocos ao lado; o pedido do dono de peças
perto dos veículos, [[props-junto-dos-veiculos]]). O mesmo desenho do truque dos vagões (lab/veiculos/_trem.py, truque):
as quatro rodas de aço na bitola larga, os eixos, os quadros laterais com as molas, as caixas de mancal, a travessa e o pião.
42 x 35 x 16 px. O chão do modelo é o pé das rodas (no chão, como os carros).

Preto enferrujado (a "cor:" do aço, nos detalhes): não tem pintura nem vidro; um PNG de detalhes só. Não amassa.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

META = {
    "tipo": "TRUQUE",
    "categoria": "PECA",
    "comprimento": 42,
    "largura": 35,
    "portas": 0,
    "abertura": 0.0,
    "massa": 2.5,
    "eixoFrente": -13,
    "eixoTras": 13,
    "fundoSemRodas": 0,
    "perfil": [[-21, 21, 16]],
    "amassa": False,
}


def modelo():
    m = tr.gc.Modelo("truque", lado=256)
    tr.preparar(m, tr.NADA, vidro=False)
    m.amassa = False
    tr.truque(m, 0, 0, tr.EIXOS_VAGAO, tr.RAIO_VAGAO, grupo="carro")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
