# -*- coding: utf-8 -*-
"""O HATCH DO TETO CORTADO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.2, `carro_do_teto_cortado`, EM 39): o carro de
treino dos bombeiros e o do resgate interrompido, cortado pela função do lab/veiculos/_sem_teto.py (o teto, as colunas no toco, as portas
tiradas, o para-brisa dobrado no capô). Na cor, na ferrugem e nas rodas do sorteio (mods/carros Resgates). Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _sem_teto  # noqa: E402

META = _sem_teto.meta("hatch")


def modelo():
    return _sem_teto.cortar("hatch")
