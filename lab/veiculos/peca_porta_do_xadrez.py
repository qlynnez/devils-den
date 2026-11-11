# -*- coding: utf-8 -*-
"""A PORTA ARRANCADA DO XADREZ DO CAMBURÃO (a 2ª parte da frente 4C, 10/11/2026; o corte da 2C, a ficha EM 2: a porta do xadrez "arrancada no
chão atrás (10%: a peça solta)"): a folha da porta de trás do xadrez (lab/veiculos/picape_dupla.py, xadrez: a chapa na cor 1 da farda, a
grade no alto e o ferrolho) deitada no chão a 1 a 3 blocos do camburão, com o lado de fora para cima; as duas dobradiças arrancadas na beira
da esquerda (a da dobradiça) e, por baixo, o lado de dentro (o escuro do xadrez). Quem a põe: mods/carros Pecas4C2 (o caminho das peças
soltas, JuntoDosCarros). Proposta do agente.
28 x 8 x 2 px (a folha de 1,75 x 0,5 m; a do camburão tem 6,5 px de alto, a de cá 8: a Ficha é de px inteiros), na cor do camburão.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

META = {
    "tipo": "PECA_PORTA_DO_XADREZ",
    "categoria": "PECA",
    "comprimento": 8,
    "largura": 28,
    "perfil": [[-4, 4, 2]],
    "alturaMaxima": 2,
    "eixoFrente": -2,
    "eixoTras": 2,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.15,
    "amassa": False,
    "fundoSemRodas": 0,
}


def modelo():
    m = gc.Modelo("peca_porta_do_xadrez", lado=128)
    m.amassa = False
    # sem vidro: um PNG de detalhes só (o TrensTest, oQueNaoTemVidroTemUmDetalheSo)
    m.detalhe_unico = True
    # a folha: o lado de fora (a pintura da farda) para cima, o de dentro (o escuro do xadrez) por baixo
    m.cubo("folha", (-14, 0, -4), (14, 1, 4), "pintura", faces={"b": "interior"})
    # a grade do alto da porta (as barras escuras, 0,3 px acima da chapa: nunca no plano dela)
    m.cubo("grade", (-6, 1.3, -2.5), (6, 1.3, 1.5), "nada", faces={"c": "grade"})
    # o ferrolho (a face de baixo, encostada na chapa, escondida)
    m.cubo("ferrolho", (8, 1, -0.5), (11, 2, 1), "aco", faces={"b": "nada"})
    # as dobradiças arrancadas na beira da esquerda (a chapa torta delas, sobrando da quina)
    for k, (z0, z1) in enumerate(((-3.2, -1.6), (1.6, 3.2))):
        m.cubo(f"dobradica_{k}", (-14, 1, z0), (-11.5, 1.6, z1), "aco_escuro", faces={"b": "nada"})
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
