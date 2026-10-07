# -*- coding: utf-8 -*-
"""AJUDA dos VEÍCULOS DE SERVIÇO (o ajuste do M4A1 pedido pelo dono em 07/10/2026, antes do M4A2): o caminhão da escada de
embarque, o trator e a carreta de bagagem do pátio do aeroporto e a paleteira da logística (os arquivos desta pasta). O "_" do
nome: o gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos).

O dono, 07/10/2026: "A escada do carrinho parece ridiculamente pequena em relação ao restante da imagem" (era um bloco de 1 m
ao lado da pista de 45 m). Agora são veículos de verdade, na escala de 1 bloco = 1 m (16 px por metro), com as regras dos
veículos novos do M4A1b (lab/veiculos/_trem.py): as peças encostadas a FOLGA umas das outras ou com a face escondida "nada" (o
TrensTest procura as faces pintadas no mesmo plano), as peças iguais dividindo a caixa de UV, a textura da altura que couber.

As convenções são as de lab/gera_carros.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X, o chão em
y = 0, o meio em x = z = 0. Sem palavra, sem logotipo, sem número.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402


def rodas(m, x_meio, eixos, raio, largura, chave, aro=True):
    """As rodas de borracha nos eixos (z de cada um), o meio a x_meio do eixo do veículo, e os AROS (a roda sem o pneu, 1,5 px
    menor de raio, encostada do lado de fora: o jogo mostra um grupo ou o outro, e o veículo de pneu furado desce 1,5 px). As
    quatro dividem a caixa de UV ('chave'). Sem 'aro' (a roda maciça da paleteira), o grupo "aros" fica vazio."""
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    r = raio - 1.5
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * (x_meio - largura / 2), s * (x_meio + largura / 2)))
        for i, z in enumerate(eixos):
            tr.cubo(m, f"roda_{lado}{i}", (xa, 0, z - raio), (xb, 2 * raio, z + raio), "pneu", {"l": "roda", "o": "roda"}, "rodas",
                    uv=f"{chave}/pneu")
            if aro:
                xc = s * (x_meio + 0.5)
                ya, yb = raio - r, raio + r
                meia = min(1.5, largura / 2 - 0.5 - tr.FOLGA)
                xa2, xb2 = sorted((xc - meia, xc + meia))
                tr.cubo(m, f"aro_{lado}{i}", (xa2, ya, z - r), (xb2, yb, z + r), "aro", {"l": "aro_lado", "o": "aro_lado"}, "aros",
                        uv=f"{chave}/aro")


def medir(m):
    """As medidas da geometria normal (sem os acessórios, as formas amassadas e os grupos girados): para conferir o META."""
    def girado(g):
        while g and g != "carro":
            if g in m.rotacoes or g.startswith("extra_"):
                return True
            g = m.pais.get(g, "carro")
        return False

    cs = [c for c in m.cubos if not girado(c["grupo"]) and "__" not in c["grupo"] and c.get("classe") != "adesivo"]
    return {"largura": max(c["ate"][0] for c in cs) - min(c["de"][0] for c in cs),
            "comprimento": max(c["ate"][2] for c in cs) - min(c["de"][2] for c in cs),
            "z": (min(c["de"][2] for c in cs), max(c["ate"][2] for c in cs)),
            "alto": max(c["ate"][1] for c in cs)}
