# -*- coding: utf-8 -*-
"""O REBOCADOR DE AVIÕES (o trator de reboque do pátio; a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.5,
`rebocador_de_avioes`, AE 32): o trator baixo e pesado que empurrava o avião para trás. 104 x 44 px (6,5 x 2,75 m): o corpo chato de lastro
até 1,1 m, as 4 rodas grandes encaixadas nele (os para-lamas por cima), os para-choques de borracha nas duas pontas, os engates no meio
delas, a cabine baixa no canto da frente esquerda (até 2,1 m, os vidros dos quatro lados) e a escadinha dela. A cor 1: as cores do pátio
(Pinturas.daLogistica).

Os acessórios (quem sorteia é o lugar, mods/carros AtendimentoDeSolo; a chance da ficha é 0):
- a BARRA DE REBOQUE amarela de 4,5 m (72 x 4 px, as duas rodinhas no meio e a cabeça do engate na ponta): `barra_frente` (engatada na
  frente: com o rebocador de frente para o nariz, a cabeça chega na roda do nariz do avião) ou `barra_tras` (engatada atrás, puxada);
  sem as duas, o rebocador solto; a barra solta no chão é a PECA_BARRA_DE_REBOQUE;
- o `giroflex` âmbar apagado no teto da cabine.
A cabine sem os vidros é o vidro "sem" do sorteio. Amassa nos lados. Sem palavra, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402
import _servico as sv  # noqa: E402

W = 22                      # a meia largura (44 px)
Z0, Z1 = -52, 52            # com os para-choques
EIXOS = (-32, 32)
RAIO = 8                    # a roda (1 m)
X_RODA = 17                 # o pneu de 14 a 20
Y_BASE = 3                  # o fundo do corpo
Y_CORPO = 18                # o topo do corpo (1,1 m)
MIOLO = 13                  # o miolo entre as rodas (de -13 a 13)
CABINE = (-W, -4, Z0 + 2, Z0 + 22)  # x0, x1, z0, z1
Y_CABINE = 34               # o teto da cabine (2,1 m)
AMARELO = "cor:C8A23A"
BARRA = 72                  # a barra de reboque (4,5 m)

META = {
    "tipo": "REBOCADOR_DE_AVIOES",
    "categoria": "MAQUINA",
    "comprimento": 104,
    "largura": 44,
    "portas": 0,
    "abertura": 0.0,
    "massa": 14.0,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 5,
    "extras": {"barra_frente": 0, "barra_tras": 0, "giroflex": 0},
    "amassa": True,
}


def corpo(m):
    preto = tr.PRETO
    zf, zt = Z0 + 2, Z1 - 2
    # o miolo de lastro entre as rodas, de ponta a ponta
    tr.seg(m, "miolo", (-MIOLO, Y_BASE, zf), (MIOLO, Y_CORPO, zt), "pintura", {"c": "nada"}, passo=52, zona=None)
    tr.chapa(m, "conves", -W, W, Y_CORPO, zf, zt, "pintura", zona="teto", passo=52)
    # as abas dos lados, fora dos vãos das rodas: a da frente, a do meio e a de trás; e o para-lama por cima de cada vão
    vaos = [(z - RAIO - 2, z + RAIO + 2) for z in EIXOS]
    trechos = [(zf, vaos[0][0]), (vaos[0][1], vaos[1][0]), (vaos[1][1], zt)]
    for lado, s, zona in tr.lados():
        xa, xb = sorted((s * MIOLO, s * W))
        for k, (za, zb) in enumerate(trechos):
            tr.cubo(m, f"aba_{lado}{k}", (xa, Y_BASE, za), (xb, Y_CORPO - tr.FOLGA, zb), "pintura", {"c": "nada"}, zona=zona)
        for k, (za, zb) in enumerate(vaos):
            tr.cubo(m, f"para_lama_{lado}{k}", (xa, 2 * RAIO + 1, za), (xb, Y_CORPO - tr.FOLGA, zb), "pintura", {"c": "nada"}, zona=zona,
                    uv="rebocador/para_lama")
            # o fundo escuro do vão (a caixa de roda): a parede de dentro, encostada no miolo
            xc = s * (MIOLO + tr.FOLGA)
            xa2, xb2 = sorted((xc, s * (MIOLO + 0.8)))
            tr.cubo(m, f"caixa_de_roda_{lado}{k}", (xa2, Y_BASE + 1, za + 1), (xb2, 2 * RAIO + 1, zb - 1), "chassi", None,
                    uv="rebocador/caixa_de_roda")
    # os para-choques de borracha e os engates no meio deles
    tr.cubo(m, "para_choque_f", (-W + 2, 5, Z0), (W - 2, 14, zf), "borracha", {"s": "nada"}, uv="rebocador/para_choque")
    tr.cubo(m, "para_choque_t", (-W + 2, 5, zt), (W - 2, 14, Z1), "borracha", {"n": "nada"}, uv="rebocador/para_choque")
    tr.cubo(m, "engate_f", (-3, 6, Z0 - 2), (3, 10, Z0), preto, {"s": "nada"}, uv="rebocador/engate")
    tr.cubo(m, "engate_t", (-3, 6, Z1), (3, 10, Z1 + 2), preto, {"n": "nada"}, uv="rebocador/engate")
    # as faixas de alerta nas quinas da frente e de trás do convés (o preto e o amarelo)
    for k, z in enumerate((zf, zt - 4)):
        tr.cubo(m, f"alerta{k}", (CABINE[1] + 2, Y_CORPO + tr.FOLGA, z), (W - 2, Y_CORPO + tr.FOLGA, z + 4), tr.ALERTA, None,
                uv="rebocador/alerta")
    # os faróis na frente (no para-choque) e as lanternas atrás
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 12, s * 17))
        tr.cubo(m, f"farol_{lado}", (xa, 15, Z0 + 2 - tr.FOLGA), (xb, 17, Z0 + 2 - tr.FOLGA), "farol", None, uv="rebocador/farol")
        tr.cubo(m, f"lanterna_{lado}", (xa, 15, Z1 - 2 + tr.FOLGA), (xb, 17, Z1 - 2 + tr.FOLGA), "lanterna", None, uv="rebocador/lanterna")


def cabine(m):
    """A cabine baixa no canto da frente esquerda: os quatro montantes, o teto, os vidros dos quatro lados, o banco e o volante."""
    x0, x1, z0, z1 = CABINE
    y0 = Y_CORPO
    for k, (x, z) in enumerate(((x0, z0), (x1 - 1.5, z0), (x0, z1 - 1.5), (x1 - 1.5, z1 - 1.5))):
        tr.cubo(m, f"montante{k}", (x, y0 + tr.FOLGA, z), (x + 1.5, Y_CABINE - 1, z + 1.5), "pintura", {"b": "nada", "c": "nada"},
                uv="rebocador/montante")
    tr.cubo(m, "teto_cabine", (x0, Y_CABINE - 1, z0), (x1, Y_CABINE, z1), "pintura", {"b": "interior"}, zona="teto")
    tr.cubo(m, "vidro_f", (x0 + 1.5, y0 + 4, z0 + 0.75), (x1 - 1.5, Y_CABINE - 1.5, z0 + 0.75), "vidro", None)
    tr.cubo(m, "vidro_t", (x0 + 1.5, y0 + 4, z1 - 0.75), (x1 - 1.5, Y_CABINE - 1.5, z1 - 0.75), "vidro", None)
    tr.cubo(m, "vidro_e", (x0 + 0.75, y0 + 4, z0 + 1.5), (x0 + 0.75, Y_CABINE - 1.5, z1 - 1.5), "vidro", None)
    tr.cubo(m, "vidro_d", (x1 - 0.75, y0 + 4, z0 + 1.5), (x1 - 0.75, Y_CABINE - 1.5, z1 - 1.5), "vidro", None)
    # a chapa de baixo da cabine (até a linha dos vidros), dos dois lados de fora
    tr.cubo(m, "saia_f", (x0 + 1.5, y0 + tr.FOLGA, z0), (x1 - 1.5, y0 + 4, z0 + 0.5), "pintura", {"s": "interior"}, uv="rebocador/saia_fx")
    tr.cubo(m, "saia_e", (x0, y0 + tr.FOLGA, z0 + 1.5), (x0 + 0.5, y0 + 4, z1 - 1.5), "pintura", {"l": "interior"}, uv="rebocador/saia_ez")
    tr.cubo(m, "banco", (x0 + 4, y0 + tr.FOLGA, z0 + 10), (x1 - 4, y0 + 5, z0 + 15), "banco", {"b": "nada"})
    tr.cubo(m, "encosto", (x0 + 4, y0 + 5, z0 + 14), (x1 - 4, y0 + 11, z0 + 15), "banco")
    tr.cubo(m, "coluna_volante", (-13.5, y0 + tr.FOLGA, z0 + 4), (-12.5, y0 + 7, z0 + 5), "plastico", {"b": "nada"})
    tr.cubo(m, "volante", (-16, y0 + 7, z0 + 3), (-10, y0 + 7.6, z0 + 6), "plastico")
    # a escadinha da cabine, do lado de fora (na aba da frente)
    tr.cubo(m, "degrau", (-W - 1, 9, z0 + 12), (-W - tr.FOLGA, 10, z0 + 17), "aco", {"l": "nada"})
    # o giroflex âmbar apagado no teto
    g = "extra_giroflex"
    m.grupo(g, (0, Y_CABINE, 0))
    tr.cubo(m, "giroflex_base", ((x0 + x1) / 2 - 2, Y_CABINE, (z0 + z1) / 2 - 2), ((x0 + x1) / 2 + 2, Y_CABINE + 1, (z0 + z1) / 2 + 2),
            "aco_escuro", {"b": "nada"}, g)
    tr.cubo(m, "giroflex_lente", ((x0 + x1) / 2 - 1.5, Y_CABINE + 1, (z0 + z1) / 2 - 1.5), ((x0 + x1) / 2 + 1.5, Y_CABINE + 3,
            (z0 + z1) / 2 + 1.5), "luz:B87420", {"b": "nada"}, g)


def barra(m, nome, frente):
    """A barra de reboque engatada: da ponta do engate até a cabeça, 72 px, no chão (y 2 a 5), com as duas rodinhas no meio."""
    g = f"extra_{nome}"
    m.grupo(g, (0, 0, 0))
    s = -1 if frente else 1
    za = (Z0 - 2) if frente else (Z1 + 2)
    zb = za + s * BARRA
    z0, z1 = sorted((za, zb))
    tr.cubo(m, f"{nome}_tubo", (-1.5, 4, z0), (1.5, 6.5, z1), AMARELO, None, g)
    zm = za + s * BARRA * 0.45
    for lado, sx, _ in tr.lados():
        xa, xb = sorted((sx * 1.5, sx * 3.5))
        tr.cubo(m, f"{nome}_roda_{lado}", (xa, 0.3, zm - 2.2), (xb, 4.7, zm + 2.2), "pneu", {"l": "roda", "o": "roda"}, g,
                uv=f"rebocador/{nome}_roda")
    zc0, zc1 = sorted((zb, zb + s * 4))
    tr.cubo(m, f"{nome}_cabeca", (-3, 2, zc0), (3, 7, zc1), AMARELO, None, g)
    tr.cubo(m, f"{nome}_pino", (-0.75, 7, (zc0 + zc1) / 2 - 0.75), (0.75, 9, (zc0 + zc1) / 2 + 0.75), "aco", {"b": "nada"}, g)


def modelo():
    m = tr.gc.Modelo("rebocador_de_avioes", lado=256)
    tr.preparar(m, tr.SO_LADOS, vidro=True)
    corpo(m)
    cabine(m)
    barra(m, "barra_frente", True)
    barra(m, "barra_tras", False)
    sv.rodas(m, X_RODA, EIXOS, RAIO, 6, "rebocador")
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    print(sv.medir(modelo()))
