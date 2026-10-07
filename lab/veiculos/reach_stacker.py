# -*- coding: utf-8 -*-
"""O REACH STACKER (M4A1b, o maquinário do pátio de contêineres das metrópoles): a empilhadeira de contêiner, com a LANÇA
telescópica e a GARRA ("spreader") na ponta. 176 x 66 x 66 px de chassi (11,0 x 4,1 x 4,1 m na cabine); a lança tem uns 12
blocos do pivô (em z = 52) à ponta (em -150) e passa uns 4 blocos da frente do chassi (a garra, até -152; a frente, em -88), e a
garra, de 6 m, fica atravessada na ponta dela. O chão do modelo é o pé dos pneus (no chão, como os carros); a frente (a lança)
em -Z.

O chassi, os quatro pneus da frente (de 1,6 m, duplos), os de trás (o eixo que esterça), os para-lamas, o contrapeso atrás
com as faixas de alerta, a casa do motor com as grades, o pedestal da lança, a CABINE de vidro do lado esquerdo (a porta da
cabine abre: porta_esquerda) e a LANÇA (o grupo "lanca", com o pivô no pedestal: o jogo a sobe pelo "mecanismo" da ficha) com
a GARRA (o grupo "spreader", filho dela: gira o contrário da lança e fica sempre de nível). A lança e a garra são só desenho
(como os espelhos do ônibus): a colisão é a do chassi. O contêiner que a garra segura é outro veículo (CONTEINER_20/40).

A cor 1 (amarelo, laranja, vermelho, azul: Pinturas.maquina) no chassi, na cabine e na lança; o resto em preto. Não amassa.
Sem letreiro, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

W = 33
Z0, Z1 = -88, 88
PIVO = (0, 56, 52)          # o pivô da lança, no alto do pedestal
REPOUSO = -4.0              # a lança abaixada (graus: a ponta 4° abaixo da horizontal)
PONTA = -146                # o z da ponta da lança (a garra)

META = {
    "tipo": "REACH_STACKER",
    "categoria": "MAQUINA",
    "comprimento": 176,
    "largura": 66,
    "portas": 1,
    "abertura": 0.0,
    "massa": 70.0,
    "eixoFrente": -53,
    "eixoTras": 62,
    "fundoSemRodas": 10,
    "foraDaCaixa": ["lanca"],
    "amassa": False,
}


def lanca(m):
    """A lança (o grupo "lanca", girado REPOUSO no arquivo) e a garra na ponta (o "spreader", filho dela, girado o contrário:
    de nível)."""
    m.grupo("lanca", PIVO, rotacao=(REPOUSO, 0, 0))
    y = PIVO[1]
    tr.seg(m, "lanca_base", (-7, y - 7, -70), (7, y + 7, PIVO[2] + 6), "pintura", None, "lanca", passo=64)
    tr.seg(m, "lanca_meio", (-5, y - 5, PONTA + 4), (5, y + 5, -70), "pintura", None, "lanca", passo=40)
    # a haste do cilindro de levantar (sai da camisa, que fica no chassi: lanca_camisa, em modelo())
    tr.cubo(m, "lanca_haste", (-2, 24, -37), (2, y - 7, -33), "aco", None, "lanca")
    tr.cubo(m, "lanca_cabeca", (-6, y - 8, PONTA - 4), (6, y + 2, PONTA + 4), tr.PRETO, None, "lanca")
    m.grupo("spreader", (0, y - 8, PONTA), pai="lanca", rotacao=(-REPOUSO, 0, 0))
    yb = y - 8
    tr.cubo(m, "spreader_rotor", (-6, yb - 6, PONTA - 4), (6, yb, PONTA + 4), tr.PRETO, None, "spreader")
    tr.cubo(m, "spreader_viga", (-48, yb - 12, PONTA - 4), (48, yb - 6, PONTA + 4), "pintura", {"b": tr.PRETO}, "spreader")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 44, s * 50))
        tr.cubo(m, f"spreader_ponta_{lado}", (xa, yb - 16, PONTA - 6), (xb, yb - 10, PONTA + 6), tr.ALERTA, None, "spreader",
                uv="reach/ponta")


def cabine(m):
    xa, xb = -W + 1, -9
    za, zb = -30, 2
    # a cabine assenta na base, a FOLGA acima do topo do chassi (no mesmo plano, o piso da cabine brigava com ele, visto pelo
    # vidro)
    y0, y1 = 30 + tr.FOLGA, 66
    tr.cubo(m, "cabine_base", (xa, y0 - 2, za), (xb, y0, zb), tr.PRETO)
    tr.cubo(m, "cabine_teto", (xa - 1, y1 - 2, za - 1), (xb + 1, y1, zb + 1), "pintura", {"b": "interior"})
    for k, (x, z) in enumerate(((xa, za), (xb - 1, za), (xa, zb - 1), (xb - 1, zb - 1))):
        tr.cubo(m, f"cabine_coluna_{k}", (x, y0, z), (x + 1, y1 - 2, z + 1), "pintura", uv="reach/coluna")
    tr.cubo(m, "vidro_frente", (xa + 1, y0, za + 0.5), (xb - 1, y1 - 2, za + 0.5), "vidro")
    tr.cubo(m, "vidro_tras", (xa + 1, y0 + 8, zb - 0.5), (xb - 1, y1 - 2, zb - 0.5), "vidro")
    tr.cubo(m, "cabine_tras_baixo", (xa + 1, y0, zb - 1), (xb - 1, y0 + 8, zb), "pintura")
    tr.cubo(m, "vidro_d", (xb - 0.5, y0, za + 1), (xb - 0.5, y1 - 2, zb - 1), "vidro")
    # a porta, do lado de fora (o esquerdo): o vidro com a moldura, a dobradiça na frente
    m.grupo("porta_esquerda", (xa, 44, za + 1))
    tr.cubo(m, "porta_moldura_baixo", (xa, y0, za + 1), (xa + 1, y0 + 3, zb - 1), "pintura", None, "porta_esquerda")
    tr.cubo(m, "porta_moldura_alto", (xa, y1 - 4, za + 1), (xa + 1, y1 - 2, zb - 1), "pintura", None, "porta_esquerda")
    tr.cubo(m, "porta_vidro", (xa + 0.5, y0 + 3, za + 1), (xa + 0.5, y1 - 4, zb - 1), "vidro", None, "porta_esquerda")
    tr.cubo(m, "cabine_banco", (-26, y0, -12), (-16, y0 + 8, -4), "banco")
    tr.cubo(m, "cabine_encosto", (-26, y0 + 8, -6), (-16, y0 + 20, -3), "banco")
    tr.cubo(m, "cabine_console", (-28, y0, -28), (-14, y0 + 10, -22), "interior")


def modelo():
    m = tr.gc.Modelo("reach_stacker", lado=512)
    tr.preparar(m, tr.NADA, vidro=True)
    m.amassa = False
    preto = tr.PRETO
    # o chassi, os eixos, os para-lamas
    tr.seg(m, "chassi", (-20, 12, Z0 + 14), (20, 30, Z1 - 14), "pintura", {"b": preto}, passo=74)
    tr.cubo(m, "chassi_frente", (-24, 12, Z0), (24, 28, Z0 + 14), "pintura", {"n": tr.ALERTA, "b": preto})
    tr.cubo(m, "eixo_frente", (-W + 6, 10, -59), (W - 6, 16, -47), preto)
    tr.cubo(m, "eixo_tras", (-24, 8, 58), (24, 14, 66), preto)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 19, s * W))
        tr.cubo(m, f"para_lama_{lado}", (xa, 27, -70), (xb, 28, -36), "pintura", uv="reach/para_lama")
        xa, xb = sorted((s * 20, s * 24))
        tr.cubo(m, f"degrau_{lado}", (xa, 14, -32), (xb, 28, -26), "escada", uv="reach/degrau")
    # o contrapeso, a casa do motor e o pedestal da lança
    tr.cubo(m, "contrapeso", (-30, 14, Z1 - 14), (30, 46, Z1 - 0.4), "pintura", {"s": "pintura+listras:2E2C2A", "b": preto})
    tr.cubo(m, "motor_casa", (-22, 30, 26), (22, 50, Z1 - 14), "pintura", {"l": "motor", "o": "motor"})
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 10, s * 16))
        tr.cubo(m, f"lanterna_{lado}", (xa, 38, Z1 - 0.4), (xb, 42, Z1), "lanterna", uv="reach/lanterna")
    # o pedestal sai do teto da casa do motor (antes ficava dentro dela, com o topo no plano do teto dela: brigava)
    tr.cubo(m, "pedestal", (-9, 50, 44), (9, PIVO[1] - 1, 60), "pintura", {"b": "nada"})
    # a camisa do cilindro de levantar a lança (a haste, no grupo da lança, sai dela quando a lança sobe)
    tr.cubo(m, "lanca_camisa", (-3, 30, -38), (3, 52, -32), tr.PRETO)
    tr.cubo(m, "escapamento", (16, 50, 66), (19, 58, 69), preto)
    cabine(m)
    lanca(m)
    # os pneus: os da frente duplos (1,6 m), os de trás simples (o eixo que esterça)
    m.grupo("rodas", (0, 0, 0))
    for lado, s, _ in tr.lados():
        for k, (a, b) in enumerate(((W - 7, W), (W - 14, W - 7))):
            xa, xb = sorted((s * a, s * b))
            tr.cubo(m, f"pneu_f_{lado}{k}", (xa, 0, -66), (xb, 26, -40), "pneu", {"l": "roda", "o": "roda"}, "rodas", uv="reach/pneu_f")
        xa, xb = sorted((s * 21, s * 29))
        tr.cubo(m, f"pneu_t_{lado}", (xa, 0, 52), (xb, 20, 72), "pneu", {"l": "roda", "o": "roda"}, "rodas", uv="reach/pneu_t")
    tr.gc.grupos_vazios(m, "porta_direita", "porta_malas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
