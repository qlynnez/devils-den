# -*- coding: utf-8 -*-
"""A BICICLETA INFANTIL ARO 16 COM AS RODINHAS (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.10, `bicicleta_infantil`,
RU 16): a bicicleta de criança de quadro baixo (o tubo de cima rebaixado), as rodas pequenas (aro 16), as duas RODINHAS DE APOIO atrás (a única
bicicleta que fica de pé sozinha), o guidão alto com as fitas, o selim baixo, o para-lama e o protetor da corrente. MAQUINA (fora da Mistura:
quem põe é o lugar, Calcada4C). Proposta do agente.

Os acessórios (o lugar liga): "rodinha_e" e "rodinha_d" (as duas, quase sempre; "tombada sem uma rodinha": uma só), "cestinha" (a cestinha de
plástico na frente do guidão). As 5 cores (o rosa, o azul, o vermelho, o verde e o roxo, no tom: Calcada4C). De pé nas rodinhas (rolagem 0),
apoiada numa rodinha (a rolagem pequena), tombada, encostada no muro (a Postura). 18 x 12 x 11 px (1,1 x 0,75 x 0,7 m).
"""
import math
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _duas_rodas as dr  # noqa: E402

RAIO = 3.5
EIXO_F, EIXO_T = -6, 6
DIRECAO = 18.0
SELIM = 14.0
X_RODINHA = 5.0
Z_RODINHA = 7.5
R_RODINHA = 1.5

META = {
    "tipo": "BICICLETA_INFANTIL",
    "categoria": "MAQUINA",
    "comprimento": 19,
    "largura": 12,
    "eixoFrente": EIXO_F,
    "eixoTras": EIXO_T,
    "raio": RAIO,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.008,
    "amassa": False,
    "fundoSemRodas": 1,
    "extras": {"cestinha": 0.0, "rodinha_d": 0.0, "rodinha_e": 0.0},
    "cores": [["D86A9A", 20], ["3A8AD0", 20], ["D8402A", 20], ["8AC040", 20], ["8A5AC0", 20]],
    "cores2": None,
    # o corte de lado a lado com as rodinhas (_duas_rodas.medir com os extras): de pé, apoiada nas duas
    "secao": [[-5.5, 10.5], [-5.0, 1.5], [-4.0, 0.0], [4.0, 0.0], [5.0, 1.5], [5.5, 10.5], [5.5, 14.0], [-5.5, 14.0]],
    "notas": "",
}


def _ponto(p, ang, n):
    import math
    a = math.radians(ang)
    return (p[0] + n * math.cos(a), p[1] + n * math.sin(a))


def modelo():
    m = gc.Modelo("bicicleta_infantil", lado=64)
    # sem vidro: um PNG de detalhes só (o TrensTest)
    m.detalhe_unico = True
    m.amassa = False
    m.ferrugem_fina = True
    F, R = (RAIO, EIXO_F), (RAIO, EIXO_T)
    B = (3.0, 1.0)                              # o movimento central (baixo: a criança alcança o chão)
    cx_baixo = _ponto(F, DIRECAO, 4)
    cx_alto = _ponto(F, DIRECAO, 6.5)
    S = _ponto(B, SELIM, 5.5)
    centro = [(-0.5, 0.5)]
    pares = [(-1.5, -0.5), (0.5, 1.5)]
    # o quadro baixo: o tubo do selim, o de cima rebaixado (do selim ao pé da caixa de direção), o de baixo
    dr.tubo(m, "tubo_selim", B, S, centro)
    m.cubo("canote", (-0.5, B[0] + 5.5, B[1] - 0.5), (0.5, B[0] + 7.5, B[1] + 0.5), "aco", grupo="tubo_selim")
    dr.tubo(m, "tubo_alto", (S[0] - 1, S[1] - 0.3), (cx_baixo[0] + 1.5, cx_baixo[1] + 0.5), centro)
    dr.tubo(m, "tubo_baixo", B, cx_baixo, centro)
    dr.tubo(m, "caixa_direcao", cx_baixo, cx_alto, centro)
    dr.tubo(m, "garfo", F, cx_baixo, pares)
    dr.tubo(m, "tirantes", B, R, pares)
    dr.tubo(m, "escoras", R, S, pares)
    # o guidão alto (a haste sobe da caixa de direção), as manoplas com as fitas
    # (o alto do guidão num px inteiro: 14; a ficha e o CarrosTest medem a altura em px inteiros)
    yg, zg = math.ceil(cx_alto[0] + 4) - 1, cx_alto[1] + 0.5
    m.cubo("haste_guidao", (-0.5, cx_alto[0], cx_alto[1] - 0.5), (0.5, yg, cx_alto[1] + 0.5), "aco", grupo="caixa_direcao")
    m.cubo("guidao", (-3.5, yg, zg - 0.5), (3.5, yg + 1, zg + 0.5), "aco")
    for ld, x in (("e", -5.5), ("d", 3.5)):
        m.cubo(f"manopla_{ld}", (x, yg, zg - 0.5), (x + 2, yg + 1, zg + 0.5), "cor:E8E4D8")
        m.cubo(f"fita_{ld}", (x + (0 if ld == "e" else 1.5), yg - 2.5, zg - 0.3), (x + (0.5 if ld == "e" else 2), yg, zg + 0.3), "cor:E05A9A")
    # o selim no topo do canote (o canote gira com o tubo do selim: o topo dele no mundo)
    ys, zs = _ponto(B, SELIM, 7.5)
    m.cubo("selim", (-1, ys, zs - 1.5), (1, ys + 1, zs + 2), "banco")
    # o movimento: a coroa coberta pelo protetor da corrente, os pedivelas e os pedais
    m.cubo("protetor_corrente", (1.3, B[0] - 2, B[1] - 2), (1.8, B[0] + 2, R[1] + 0.5), "pintura")
    pd = dr.tubo(m, "pedivela_d", B, _ponto(B, -120, 2), [(1.8, 2.6)], "aco_escuro")
    pe = dr.tubo(m, "pedivela_e", B, _ponto(B, 60, 2), [(-2.6, -1.8)], "aco_escuro")
    m.cubo("pedal_d", (2.6, max(0.2, pd[0] - 0.5), pd[1] - 0.5), (4, max(1.2, pd[0] + 0.5), pd[1] + 0.5), "plastico")
    m.cubo("pedal_e", (-4, pe[0] - 0.5, pe[1] - 0.5), (-2.6, pe[0] + 0.5, pe[1] + 0.5), "plastico")
    # o para-lama de trás
    m.cubo("para_lama", (-1, 2 * RAIO + 0.3, EIXO_T - 2), (1, 2 * RAIO + 0.8, EIXO_T + 3), "pintura")
    # as rodinhas de apoio (o suporte do eixo de trás para fora e para baixo; a rodinha no chão)
    for ld, s in (("e", -1), ("d", 1)):
        g = f"extra_rodinha_{ld}"
        m.grupo(g, (0, 0, 0))
        xr = s * X_RODINHA
        x0, x1 = sorted((s * 1.5, xr))
        m.cubo(f"rodinha_braco_{ld}", (x0, RAIO - 0.5, EIXO_T - 0.5), (x1, RAIO + 0.5, EIXO_T + 0.5), "aco", grupo=g)
        xa, xb = sorted((xr, xr - s * 1))
        m.cubo(f"rodinha_perna_{ld}", (xa, R_RODINHA, EIXO_T + 0.5), (xb, RAIO + 0.5, Z_RODINHA - 0.2), "aco", grupo=g)
        xc, xd = sorted((xr - s * 1, xr - s * 2))
        m.cubo(f"rodinha_{ld}", (xc, 0, Z_RODINHA - R_RODINHA), (xd, 2 * R_RODINHA, Z_RODINHA + R_RODINHA), "pneu",
               faces={"l": "roda", "o": "roda"}, grupo=g)
    # a cestinha de plástico na frente do guidão, com o suporte
    g = "extra_cestinha"
    m.grupo(g, (0, 0, 0))
    m.cubo("cestinha", (-2.5, yg - 3.5, zg - 4.5), (2.5, yg, zg - 1), "cor:E8E4D8", faces={"c": "nada"}, grupo=g)
    # o fundo de dentro (visto pela boca aberta), 0,1 px para dentro das paredes: nenhuma face no plano das de fora
    m.cubo("cestinha_fundo", (-2.4, yg - 3.4, zg - 4.4), (2.4, yg - 3, zg - 1.1), "cor:E8E4D8", grupo=g)
    m.cubo("cestinha_suporte", (-0.5, yg - 1, zg - 1), (0.5, yg, zg - 0.5), "aco_escuro", grupo=g)
    # as rodas aro 16 (e os aros, sem o pneu)
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    for eixo, z in (("f", EIXO_F), ("t", EIXO_T)):
        dr.roda(m, f"roda_{eixo}", z, RAIO, 1, "rodas")
        dr.roda(m, f"aro_{eixo}", z, 2.5, 1, "aros", lado="aro_raios", banda="aro", y=RAIO, raio_lado=3)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


META["notas"] = (
    "BICICLETA INFANTIL (a frente 4C): aro 16 (raio 3,5), os eixos em z -6 e 6; as rodinhas (raio 1,5) em x ±4 a ±5, z 7,5, no chão "
    "(com as duas, para de pé na rolagem 0). Sem amassar."
)

if __name__ == "__main__":
    mm = modelo()
    med = dr.medir(mm)
    print({k: v for k, v in med.items() if k != "secao"}, med.get("secao"))
