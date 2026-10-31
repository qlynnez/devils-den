# -*- coding: utf-8 -*-
"""A PORTA ARRANCADA DO CARRO-FORTE (a decoração parte 3, a onda 3, a frente 3C, 31/10/2026; o arrombado da estrada, LA 23): a folha pesada
de trás, com os rebites, a tranca e o visor, deitada no chão a 1 a 3 blocos do carro; a borda torta e a fuligem do queimado. Proposta do agente.
36 x 34 x 3 px (a folha de 2,3 x 2,1 m), na cor do carro.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

META = {
    "tipo": "PECA_PORTA_DO_CARRO_FORTE",
    "categoria": "PECA",
    "comprimento": 34,
    "largura": 36,
    "perfil": [[-17, 17, 3]],
    "alturaMaxima": 3,
    "eixoFrente": -8,
    "eixoTras": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.5,
    "amassa": False,
    "fundoSemRodas": 0,
}


def modelo():
    m = gc.Modelo("peca_porta_do_carro_forte", lado=256)
    m.amassa = False
    m.cubo("folha", (-18, 0, -17), (18, 2, 17), "pintura+rebites:3A3A38", faces={"c": "pintura+fuligem:1E1C1A", "b": "interior"})
    m.cubo("tranca", (-4, 2, -2), (4, 3, 2), "aco")
    m.cubo("vidro_visor", (-3, 2, 8), (3, 2.3, 11), "vidro")
    m.cubo("borda_torta", (15, 2, -17), (18, 3, 17), "aco_escuro")
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
