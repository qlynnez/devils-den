# -*- coding: utf-8 -*-
"""A BICICLETA DE PEÇAS (a decoração parte 3, a onda 3, a frente 3C, 31/10/2026; a linha `bicicleta_estados_novos` da lista, RU 17): a bicicleta
de hoje (lab/veiculos/bicicleta.py: a mesma geometria e as mesmas medidas) com cada peça que some à parte, para os estados novos que a de hoje,
sempre inteira, não tem. Proposta do agente; a palavra final é a foto no jogo.

- as PEÇAS QUE FALTAM (a base 9, Mecanismo.Base9.faltando): a roda da frente ("falta_0"), a de trás ("falta_1"), o selim ("falta_2") e o
  guidão com as manoplas ("falta_3"): a PRESA E DEPENADA (sem a roda da frente, sem as duas, sem o selim, sem o guidão);
- os ACESSÓRIOS novos (a chance da ficha é 0: quem liga é o lugar, Bicicletas3C): o CADEADO EM U no quadro ("trava_u") ou o CABO enrolado
  ("trava_cabo"), a CORRENTE CAÍDA ("corrente_caida"), a roda da frente EMPENADA em S ("roda_empenada", com a do falta_0 escondida: a
  atropelada) e a CAIXA TÉRMICA de entrega na garupa (a cor 2 com a faixa refletiva: "caixa" fechada, "caixa_aberta" com a tampa aberta e
  vazia); a cesta e a garupa de hoje continuam.

Medidas: as da bicicleta (28 x 10 x 16 px). MAQUINA (fora da rua: a Mistura nunca a sorteia).
"""
import importlib.util
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402

_spec = importlib.util.spec_from_file_location("veiculos_bicicleta_base", os.path.join(_AQUI, "bicicleta.py"))
_bici = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(_bici)

META = dict(_bici.META)
META.update({
    "tipo": "BICICLETA_DEPENADA",
    "categoria": "MAQUINA",
    "extras": {"cesta": 0.0, "garupa": 0.0, "caixa": 0.0, "caixa_aberta": 0.0, "corrente_caida": 0.0, "roda_empenada": 0.0, "trava_cabo": 0.0,
               "trava_u": 0.0},
})
META.pop("cores", None)


def modelo():
    m = _bici.modelo()
    m.nome = "bicicleta_depenada"
    # sem vidro: um PNG de detalhes só
    m.detalhe_unico = True
    # as peças que faltam: cada uma num falta_k filho do grupo dela
    def faltar(k, prefixos):
        pais = {c["grupo"] for c in m.cubos if any(c["nome"].startswith(p) for p in prefixos) and c["grupo"] != "aros"}
        assert len(pais) == 1, (k, pais)
        pai = pais.pop()
        m.grupo(f"falta_{k}", m.grupos.get(pai, (0, 0, 0)), pai=pai)
        for c in m.cubos:
            if any(c["nome"].startswith(p) for p in prefixos) and c["grupo"] == pai:
                c["grupo"] = f"falta_{k}"
    faltar(0, ("roda_f",))
    faltar(1, ("roda_t",))
    faltar(2, ("selim",))
    faltar(3, ("guidao", "manopla"))
    # o eixo da frente e o de trás (as rodas), para os acessórios
    zf = min(c["de"][2] for c in m.cubos if c["nome"].startswith("roda_f")) + 5
    zt = min(c["de"][2] for c in m.cubos if c["nome"].startswith("roda_t")) + 5
    # o cadeado em U no tubo de baixo, e o cabo enrolado
    m.grupo("extra_trava_u", (0, 0, 0))
    m.cubo("trava_u_arco", (-1.5, 6, -1), (1.5, 9, -0.5), "aco", grupo="extra_trava_u")
    m.cubo("trava_u_barra", (-1.5, 5, -1.5), (1.5, 6, 0), "aco_escuro", grupo="extra_trava_u")
    m.grupo("extra_trava_cabo", (0, 0, 0))
    m.cubo("trava_cabo", (-1, 6, -2), (1, 9, 1), "borracha", grupo="extra_trava_cabo")
    # a corrente caída da coroa até o chão
    m.grupo("extra_corrente_caida", (0, 0, 0))
    m.cubo("corrente_caida", (1.2, 0, zt - 1), (1.6, 4, zt + 9), "aco_escuro", grupo="extra_corrente_caida")
    # a roda da frente empenada: a mesma roda torta (girada em volta do eixo vertical e do comprimento)
    m.grupo("extra_roda_empenada", (0, 5, zf), rotacao=(0, 14, 9))
    for c in [c for c in m.cubos if c["grupo"] == "falta_0"]:
        novo = dict(c)
        novo["nome"] = "empenada_" + c["nome"]
        novo["grupo"] = "extra_roda_empenada"
        novo["faces"] = dict(c["faces"])
        m.cubos.append(novo)
    # a caixa térmica na garupa (a cor 2, a faixa refletiva cinza): fechada ou com a tampa aberta
    for nome, aberta in (("caixa", False), ("caixa_aberta", True)):
        g = f"extra_{nome}"
        m.grupo(g, (0, 0, 0))
        m.cubo(f"{nome}_corpo", (-4, 12, zt - 4), (4, 19, zt + 4), "pintura2+faixa:B4B6B4:4:5", faces={"c": "interior" if aberta else "pintura2"},
               grupo=g)
        if aberta:
            m.grupo(f"{nome}_tampa", (0, 19, zt + 4), pai=g, rotacao=(-110, 0, 0))
            m.cubo(f"{nome}_tampa_chapa", (-4, 19, zt - 4), (4, 20, zt + 4), "pintura2", grupo=f"{nome}_tampa")
        else:
            m.cubo(f"{nome}_tampa_chapa", (-4, 19, zt - 4), (4, 20, zt + 4), "pintura2", grupo=g)
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
