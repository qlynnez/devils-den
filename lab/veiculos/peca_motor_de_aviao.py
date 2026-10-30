# -*- coding: utf-8 -*-
"""O MOTOR DE AVIÃO NO BERÇO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.5, `motor_no_berco`, AE 37, com a
`turbina_no_berco` fundida, MI 22): o berço de transporte amarelo (o quadro de viga, as duas selas, as 4 rodinhas, a barra de puxar), 3,2 x 2
m (52 x 32 px), e em cima dele, pelos acessórios (quem sorteia é o lugar, mods/carros NoHangar; a chance da ficha é 0):
- o `motor`: o TURBOFAN sem a carenagem (o fan na boca, o casco de alumínio com os tubos e as caixas por fora, o cone de saída escuro), 2,8 m
  e 1,9 m de alto; com a `carenagem`, a nacele inteira por cima (o branco de companhia);
- a `turbina`: a TURBINA FINA do caça (1 x 4 m, o anel da entrada com o fan, os anéis do corpo, a tubeira de pétalas com o tom azulado de
  calor e a fuligem: o queimado estático, sem chama);
- a `lona` rasgada por cima do motor;
sem nenhum, o BERÇO VAZIO (alguém levou o motor inteiro). As cores são fixas (o metal, o amarelo do berço). Proposta do agente."""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_MOTOR_DE_AVIAO",
    "categoria": "PECA",
    "comprimento": 56,
    "largura": 32,
    "portas": 0,
    "abertura": 0.0,
    "massa": 3.0,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "extras": {"carenagem": 0, "lona": 0, "motor": 0, "turbina": 0},
    "perfil": [[-28, 28, 10]],
    "perfilExtras": {"carenagem": [-28, 28, 33], "lona": [-28, 28, 33], "motor": [-28, 28, 31], "turbina": [-28, 28, 23]},
    "amassa": False,
}
AMARELO = "cor:C8A23A"
ALUMINIO = "cor:9EA0A0"
TITANIO = "cor:6C6E78"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_motor_de_aviao", lado=256)
    pc.preparar(m)
    # o berço: as duas vigas compridas, as travessas, as duas selas, as rodinhas e a barra
    for lado, x in (("e", -14), ("d", 11)):
        pc.cubo(m, f"viga_{lado}", (x, 2.5, -26), (x + 3, 5, 26), AMARELO, uv="berco/viga")
        for k, z in enumerate((-22, 20)):
            pc.cubo(m, f"roda_{lado}{k}", (x + 0.5, 0, z - 2), (x + 2.5, 2.5, z + 2), "pneu", {"l": "roda", "o": "roda"}, uv="berco/roda")
    for k, z in enumerate((-25, 23)):
        pc.cubo(m, f"travessa{k}", (-11, 2.5, z), (11, 5, z + 2), AMARELO, uv="berco/travessa")
    for k, z in enumerate((-10, 8)):
        pc.cubo(m, f"sela{k}", (-9, 5, z), (9, 9, z + 3), AMARELO, {"b": "nada"}, uv="berco/sela")
        pc.cubo(m, f"forro{k}", (-7, 9, z), (7, 10, z + 3), "borracha", {"b": "nada"}, uv="berco/forro")
    pc.cubo(m, "barra", (-1, 3, -36), (1, 5, -26), AMARELO, {"s": "nada"})
    pc.cubo(m, "olhal", (-2, 2.5, -38), (2, 5.5, -36), "aco_escuro")
    # o turbofan sem a carenagem: o anel do fan e a boca, o casco com os tubos e as caixas, o cone de saída
    g = "extra_motor"
    m.grupo(g, (0, 0, 0))
    pc.cubo(m, "fan_anel", (-12, 10, -26), (12, 31, -16), ALUMINIO, {"n": "fan"}, g)
    pc.cubo(m, "casco", (-9, 12, -16), (9, 28, 12), ALUMINIO, None, g)
    for k, (x0, y0, z0, z1) in enumerate(((-10.5, 14, -12, 4), (9, 16, -8, 8), (-6, 28, -10, 6))):
        pc.cubo(m, f"caixa{k}", (x0, y0, z0), (x0 + 1.5, y0 + 6, z1), "aco_escuro", None, g, uv=f"motor/caixa{k}")
    for k, z in enumerate((-12, -4, 4)):
        pc.cubo(m, f"anel{k}", (-9.5, 11.5, z), (9.5, 28.5, z + 1), "aco", None, g, uv="motor/anel")
    pc.cubo(m, "cone_saida", (-5, 15, 12), (5, 25, 22), "escape", None, g)
    pc.cubo(m, "cone_ponta", (-2, 18, 22), (2, 22, 26), "escape", None, g)
    # a carenagem (a nacele inteira por cima do motor)
    g = "extra_carenagem"
    m.grupo(g, (0, 0, 0))
    pc.cubo(m, "nacele", (-13, 9.5, -27), (13, 32, 12), "cor:D2D0C8", {"n": "nada"}, g)
    pc.cubo(m, "nacele_boca", (-13, 9.5, -27.3), (13, 32, -27.3), "cor:3A3A3C", None, g)
    # a lona rasgada por cima (cai pelos lados até a metade)
    g = "extra_lona"
    m.grupo(g, (0, 0, 0))
    pc.cubo(m, "lona_cima", (-13.5, 32.5, -24), (13.5, 33, 10), "lona_rasgada", None, g)
    for lado, x in (("e", -13.8), ("d", 13.3)):
        pc.cubo(m, f"lona_lado_{lado}", (x, 20, -24), (x + 0.5, 32.5, 10), "lona_rasgada", None, g, uv="motor/lona_lado")
    # a turbina fina do caça (deitada no berço, mais comprida que ele)
    g = "extra_turbina"
    m.grupo(g, (0, 0, 0))
    pc.cubo(m, "turbina_entrada", (-7, 9, -32), (7, 23, -26), TITANIO, {"n": "fan"}, g)
    pc.cubo(m, "turbina_corpo", (-6, 10, -26), (6, 22, 22), TITANIO, None, g)
    for k, z in enumerate((-18, -6, 6)):
        pc.cubo(m, f"turbina_anel{k}", (-6.5, 9.5, z), (6.5, 22.5, z + 1.5), "aco", None, g, uv="turbina/anel")
    pc.cubo(m, "tubeira_petalas", (-5.5, 10.5, 22), (5.5, 21.5, 32), "cor:4A5068", {"s": "escape"}, g)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
