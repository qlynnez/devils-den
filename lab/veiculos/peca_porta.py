# -*- coding: utf-8 -*-
"""A PORTA SOLTA (M4A2e2, 08/10/2026): a porta de passageiros de um jato (a 1E do jato_medio: 1,85 x 0,81 m), caída ao pé da porta
aberta (o avião parado, 8% das posições: o plano, 5) ou arrancada no acidente. Deitada de face para cima (a pintura por fora: o jogo
tinge com a cor do avião, com a janelinha sem vidro e o rebaixo da maçaneta), apoiada no que fica por dentro dela: a caixa do
escorregador embaixo e o braço da dobradiça do lado; os batentes de alumínio nas beiradas. O ESCORREGADOR (o acessório "escorregador":
quem sorteia é o lugar) é a lona amarela murcha que escapou da caixa e caiu por cima da porta. Só de face para cima (rolagem 0: a
peça de 0,38 m, a mais fina das soltas, fica sempre deitada no chão plano, com a célula da colisão em cada coluna). 30 x 14 x 6 px
(8 com o escorregador). Proposta do agente; as peças e o desgaste estão em lab/veiculos/_peca.py.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

META = {
    "tipo": "PECA_PORTA",
    "categoria": "PECA",
    "comprimento": 30,
    "largura": 14,
    "portas": 0,
    "abertura": 0.0,
    "massa": 0.06,
    "eixoFrente": 0,
    "eixoTras": 0,
    "fundoSemRodas": 0,
    "extras": {"escorregador": 0.0},
    "perfil": [[-15, 15, 6]],
    "amassa": False,
}

LONA = "cor:B89A3E"


def modelo():
    import _peca as pc
    import gera_carros as gc
    m = gc.Modelo("peca_porta", lado=128)
    pc.preparar(m)
    # a folha da porta (a pintura em cima, o forro embaixo, o alumínio na beirada) com a janelinha e o rebaixo da maçaneta
    marcas = [(-2.5, 2.5, -10.0, -5.0, "janela"), (-5.0, -1.0, 2.0, 5.0, "linha")]
    pc.cubo(m, "folha", (-7.0, 3.0, -15.0), (7.0, 6.0, 15.0), "pintura", {"b": "interior_aviao", "n": "aluminio", "s": "aluminio",
                                                                         "l": "aluminio", "o": "aluminio"}, marcas=marcas)
    # a caixa do escorregador (embaixo, perto do pé da porta) e o braço da dobradiça (embaixo, do lado)
    pc.cubo(m, "caixa", (-6.0, 0.0, 7.0), (6.0, 3.0, 13.0), "cor:8C8A84", {"c": "nada"})
    pc.cubo(m, "braco", (-6.5, 0.0, -11.0), (-2.5, 3.0, -2.0), "aluminio", {"c": "nada"})
    pc.cubo(m, "braco_pino", (-2.5, 0.5, -8.0), (-1.0, 2.5, -5.0), "aluminio", {"c": "nada"})
    # os batentes de alumínio nas beiradas compridas, por baixo da folha
    for lado, s in (("e", -1), ("d", 1)):
        for k, z in enumerate((-13.0, -7.5, 1.5, 4.0)):
            if s < 0 and -11.5 < z < -1.0:
                continue
            x0, x1 = sorted((s * 7.0, s * 5.8))
            pc.cubo(m, f"batente_{lado}{k}", (x0, 1.5, z), (x1, 3.0, z + 1.5), "aluminio", {"c": "nada"}, uv="porta/batente")
    # o escorregador murcho (o acessório): a lona dobrada por cima da folha, saindo da caixa, e a dobra caída do lado
    m.grupo("extra_escorregador", (0, 0, 0))
    pc.cubo(m, "lona_a", (-5.0, 6.0, 4.0), (5.5, 7.5, 14.5), LONA, {"b": "nada"}, "extra_escorregador")
    pc.cubo(m, "lona_b", (-3.0, 7.5, 6.0), (4.0, 8.0, 12.5), LONA, {"b": "nada"}, "extra_escorregador")
    pc.cubo(m, "lona_c", (-6.5, 6.0, -3.0), (0.5, 7.0, 4.0), LONA, {"b": "nada"}, "extra_escorregador")
    pc.cubo(m, "lona_d", (7.3, 0.5, 5.0), (8.1, 6.6, 13.5), LONA, {"o": "nada"}, "extra_escorregador")
    pc.grupos_do_carro(m)
    return m


if __name__ == "__main__":
    import _peca as pc
    print(pc.medir(modelo()))
