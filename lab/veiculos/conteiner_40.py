# -*- coding: utf-8 -*-
"""O CONTÊINER DE 40 PÉS (M4A1b): 194 x 39 x 41 px (12.12 x 2,44 x 2,59 m; o ISO tem 12,19 m: o
comprimento fica em um piso de plataforma, o mesmo de dois de 20 pés com a folga).
Um veículo à parte (a crítica do M4A1, 2.7): em cima da PLATAFORMA (o chão dele no piso dela) e na garra do REACH_STACKER; a
pilha do pátio é de blocos, nas Ruínas. O modelo é o do lab/veiculos/_trem.py (conteiner): a chapa ondulada, as duas folhas
da porta de trás (a da direita abre de lado: o loot do M4b), os cantos e as quinas. Uma cor (Pinturas.conteiner). Os
amassados: os lados e o teto leve. Sem vidro. Sem letreiro, sem logotipo, sem número.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

COMPRIMENTO = 194
META = tr.meta_do_conteiner("CONTEINER_40", COMPRIMENTO)


def modelo():
    return tr.conteiner("conteiner_40", COMPRIMENTO)


if __name__ == "__main__":
    print(tr.medir(modelo()))
