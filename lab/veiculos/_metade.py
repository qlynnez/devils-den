# -*- coding: utf-8 -*-
"""O CARRO PARTIDO AO MEIO (a decoração parte 3, a frente 1C, 18/10/2026; a pendência da variação aprovada pelo dono: "o carro cortado ao
meio", o plano da variação §5.2): a FUNÇÃO DE CORTE do sedã. O "_" do nome: o gerador não lê este arquivo como um veículo.

cortar(lado) pega o sedã inteiro (gera_carros.seda), corta no CORTE (a coluna do meio, z 5: a porta da frente fica com a frente, a de trás
com a traseira), apara cada cubo que passa do corte (a face do corte vira o "interior", o oco escuro do carro) e acrescenta o que a batida
deixou: o ASSOALHO RASGADO dobrado até o chão (a ponta cortada apoia nele: as duas metades ficam de pé, cada uma nas duas rodas e no
assoalho) e as LASCAS da lataria para fora do corte. Depois centra a metade (o meio da caixa no z 0, por um número inteiro: a Pegada e a
coluna do meio pedem o modelo em volta da origem). Não amassa (a batida já é o corte). Proposta do agente.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

CORTE = 5
# o deslocamento que centra cada metade (a dianteira vai de -34 a 5: +15 dá -19 a 20; a traseira, de 5 a 34: -19 dá -14 a 15)
DESLOCA = {"dianteira": 15, "traseira": -19}


def cortar(lado):
    import gera_carros as gc
    m = gc.seda()
    m.nome = f"peca_metade_{lado}"
    m.amassa = False
    frente = lado == "dianteira"
    # sem os acessórios do sedã (a carga do teto da atualização de variação, com a bicicleta embutida): a metade é só a lataria

    def de_acessorio(g):
        while g and g != "carro":
            if g.startswith(("extra_", "tb_", "tbb_")):
                return True
            g = m.pais.get(g, "carro")
        return False

    m.cubos = [c for c in m.cubos if not de_acessorio(c["grupo"])]
    for g in [g for g in m.grupos if de_acessorio(g)]:
        m.grupos.pop(g)
        m.pais.pop(g, None)
        m.rotacoes.pop(g, None)
        m.ocultos_padrao.discard(g)
    ficam = []
    for c in m.cubos:
        z0, z1 = c["de"][2], c["ate"][2]
        if frente and z0 >= CORTE or not frente and z1 <= CORTE:
            continue
        if frente and z1 > CORTE:
            c["ate"][2] = CORTE
            c["faces"]["s"] = "interior"
        if not frente and z0 < CORTE:
            c["de"][2] = CORTE
            c["faces"]["n"] = "interior"
        c["zona"] = None
        c.pop("fonte", None)
        # o aro (a roda só com o aro) 0,5 px para dentro, e sem a caixa de roda: no sedã, a face de fora do aro e a do pneu, e o pé da caixa e o
        # da lataria, ficam no mesmo plano (o sedã é da rua e não é conferido; a peça é: o TrensTest, as faces no mesmo plano)
        if c["nome"].startswith("caixa_de_roda"):
            continue
        if c["grupo"] == "aros":
            dentro = 0.5 if c["de"][0] < 0 else -0.5
            c["de"][0] += dentro
            c["ate"][0] += dentro
        ficam.append(c)
    m.cubos = ficam
    if frente:
        m.cubo("assoalho_rasgado", (-12, 0, 2), (12, 3, CORTE), "chassi")
        m.cubo("lasca_a", (-10, 13, CORTE), (-6, 14, CORTE + 2), "pintura", faces={"n": "nada"})
        m.cubo("lasca_b", (4, 18, CORTE), (9, 19, CORTE + 1), "pintura", faces={"n": "nada"})
    else:
        m.cubo("assoalho_rasgado", (-12, 0, CORTE), (12, 3, CORTE + 3), "chassi")
        m.cubo("lasca_a", (5, 13, CORTE - 2), (9, 14, CORTE), "pintura", faces={"s": "nada"})
        m.cubo("lasca_b", (-9, 18, CORTE - 1), (-4, 19, CORTE), "pintura", faces={"s": "nada"})
    d = DESLOCA[lado]
    for c in m.cubos:
        c["de"][2] += d
        c["ate"][2] += d
    for g, (x, y, z) in list(m.grupos.items()):
        m.grupos[g] = (x, y, z + d)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


def meta(lado):
    frente = lado == "dianteira"
    return {
        "tipo": "PECA_METADE_" + lado.upper(),
        "categoria": "PECA",
        "comprimento": 39 if frente else 29,
        "largura": 28,
        "portas": 0,
        "abertura": 0.0,
        "massa": 0.6,
        "eixoFrente": -7 if frente else 3,
        "eixoTras": -7 if frente else 3,
        "fundoSemRodas": 3,
        "perfil": [[-19, 4, 13], [4, 20, 23]] if frente else [[-14, -1, 23], [-1, 15, 14]],
        "amassa": False,
    }
