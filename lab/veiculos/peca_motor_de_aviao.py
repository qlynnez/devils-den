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
    "perfilExtras": {"carenagem": [-28, 28, 34], "lona": [-28, 28, 34], "motor": [-28, 28, 33], "turbina": [-28, 28, 23]},
    "amassa": False,
}
AMARELO = "cor:C8A23A"
ALUMINIO = "cor:9EA0A0"
TITANIO = "cor:6C6E78"


def cilindro(m, nome, cx, cy, r, z0, z1, material, grupo, faces=None, passo=2.0, oco=0.0, so_acima=None):
    """O CORPO REDONDO deitado em z, em degraus de octógono: as fatias em pé (de 'passo' px de alto), o x de cada uma pelo círculo de raio r
    (arredondado a meio pixel). Com 'oco' (o raio de dentro), o ANEL: a fatia que passa pelo buraco vira duas, uma de cada lado. Com
    'so_acima', só as fatias de cima desse y (a lona)."""
    import math
    import _peca as pc
    n = max(1, int(round(2 * r / passo)))
    for i in range(n):
        y0 = cy - r + i * (2 * r / n)
        y1 = y0 + 2 * r / n
        if so_acima is not None and y0 < so_acima - 1e-6:
            continue
        ym = (y0 + y1) / 2 - cy
        meia = max(0.5, round(math.sqrt(max(0.0, r * r - ym * ym)) * 2) / 2)
        dentro = round(math.sqrt(oco * oco - ym * ym) * 2) / 2 if oco and abs(ym) < oco else 0.0
        a, b = round(y0, 3), round(y1, 3)
        if dentro >= meia - 0.25:
            continue
        if dentro > 0:
            pc.cubo(m, f"{nome}_{i}e", (cx - meia, a, z0), (cx - dentro, b, z1), material, faces, grupo)
            pc.cubo(m, f"{nome}_{i}d", (cx + dentro, a, z0), (cx + meia, b, z1), material, faces, grupo)
        else:
            pc.cubo(m, f"{nome}_{i}", (cx - meia, a, z0), (cx + meia, b, z1), material, faces, grupo)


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
    # ⛑ 30/10/2026 (a revisão do integrador: "parece uma caixa, ou uma torradeira, sobre o berço"): o motor a jato é um CILINDRO deitado em z,
    # em degraus de octógono (as fatias em pé, o x de cada altura pelo círculo: cilindro()), com a BOCA na frente (o lábio em anel, o fan
    # com as pás no disco de dentro) e o CONE DE SAÍDA atrás
    cy = 21.5
    g = "extra_motor"
    m.grupo(g, (0, 0, 0))
    cilindro(m, "labio", 0, cy, 11.5, -27, -25, ALUMINIO, g, oco=9.5)
    pc.cubo(m, "fan", (-9.5, cy - 9.5, -25.6), (9.5, cy + 9.5, -25.6), "aco_escuro", {"n": "fan", "s": "nada"}, g)
    cilindro(m, "carcaca_do_fan", 0, cy, 11, -25, -14, ALUMINIO, g, faces={"n": "nada"})
    # o núcleo em pedaços e os anéis entre eles (o anel por cima do núcleo dividia o plano das faces dele: o TrensTest)
    for k, (za, zb) in enumerate(((-14, -9), (-7.6, 1), (2.4, 12))):
        cilindro(m, f"nucleo{k}", 0, cy, 8, za, zb, ALUMINIO, g)
    for k, z in enumerate((-9, 1)):
        cilindro(m, f"anel{k}", 0, cy, 8.6, z, z + 1.4, "aco", g)
    pc.cubo(m, "caixa_de_acessorios", (8, cy - 6, -10), (10, cy - 1, 3), "aco_escuro", None, g)
    pc.cubo(m, "tubo", (-8.6, cy + 2, -13.5), (-7.8, cy + 2.8, 11.5), "aco", None, g)
    cilindro(m, "bocal", 0, cy, 6, 12, 18, "escape", g)
    cilindro(m, "cone_de_saida", 0, cy, 3, 18, 23, "escape", g, passo=1.5)
    cilindro(m, "cone_ponta", 0, cy, 1.5, 23, 25, "escape", g, passo=1.5)
    # os dois apoios do núcleo nas selas do berço (o núcleo é mais fino que o fan)
    for k, z in enumerate((-10, 8)):
        pc.cubo(m, f"apoio{k}", (-3, 10, z + 0.5), (3, cy - 7.5, z + 2.5), "aco_escuro", {"b": "nada"}, g, uv="motor/apoio")
    # a carenagem (a nacele OCA por cima do motor: o lábio em anel e, pela boca, o fan do motor lá dentro; as fatias inteiras pintavam
    # as faces de dentro na frente do fan, a revisão do integrador)
    g = "extra_carenagem"
    m.grupo(g, (0, 0, 0))
    cilindro(m, "nacele_labio", 0, cy, 12.5, -29, -27.4, "cor:D2D0C8", g, oco=10.5)
    cilindro(m, "nacele", 0, cy, 12.5, -27.4, 12, "cor:D2D0C8", g, oco=11.6)
    # a lona rasgada por cima do motor (a metade de cima do cilindro e as abas caídas dos lados)
    g = "extra_lona"
    m.grupo(g, (0, 0, 0))
    cilindro(m, "lona", 0, cy, 12.4, -24, 10, "lona_rasgada", g, so_acima=cy - 3)
    for lado, s_ in (("e", -1), ("d", 1)):
        xa, xb = sorted((s_ * 12.3, s_ * 12.8))
        pc.cubo(m, f"lona_aba_{lado}", (xa, 15, -24), (xb, cy - 3, 10), "lona_rasgada", None, g, uv="motor/lona_aba")
    # a turbina fina do caça (deitada no berço, mais comprida que ele): a boca com o fan, o corpo, os anéis, a tubeira de pétalas
    g = "extra_turbina"
    m.grupo(g, (0, 0, 0))
    ct = 16.5
    cilindro(m, "turbina_labio", 0, ct, 6.5, -32, -30, TITANIO, g, oco=5)
    pc.cubo(m, "turbina_fan", (-5, ct - 5, -30.6), (5, ct + 5, -30.6), "aco_escuro", {"n": "fan", "s": "nada"}, g)
    for k, (za, zb) in enumerate(((-30, -18), (-16.5, -6), (-4.5, 6), (7.5, 22))):
        cilindro(m, f"turbina_corpo{k}", 0, ct, 6, za, zb, TITANIO, g, faces={"n": "nada"} if k == 0 else None, passo=1.5)
    for k, z in enumerate((-18, -6, 6)):
        cilindro(m, f"turbina_anel{k}", 0, ct, 6.5, z, z + 1.5, "aco", g, passo=1.5)
    cilindro(m, "tubeira", 0, ct, 5.5, 22, 26, "cor:4A5068", g, passo=1.5)
    cilindro(m, "tubeira_ponta", 0, ct, 4.5, 26, 30, "cor:4A5068", g, faces={"s": "escape"}, passo=1.5)
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
