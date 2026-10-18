# -*- coding: utf-8 -*-
"""A METADE DIANTEIRA DO CARRO PARTIDO (a decoração parte 3, a frente 1C, 18/10/2026; a pendência da variação aprovada pelo dono: "o
carro cortado ao meio"). O sedã cortado pela função do lab/veiculos/_metade.py (o corte, o assoalho rasgado, as lascas); na cor, na ferrugem
e no vidro do carro que partiu (CarroPartido, no mod Carros). Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _metade  # noqa: E402

META = _metade.meta("dianteira")


def modelo():
    return _metade.cortar("dianteira")
