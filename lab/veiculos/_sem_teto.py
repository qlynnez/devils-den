# -*- coding: utf-8 -*-
"""O CARRO DO TETO CORTADO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.2, `carro_do_teto_cortado`, EM 39): a FUNÇÃO DE
CORTE do hatch e do sedã. O "_" do nome: o gerador não lê este arquivo como um veículo.

cortar(base) pega o carro inteiro (gera_carros.hatch ou seda) e tira o que o desencarcerador cortou: o TETO, as COLUNAS acima dos tocos de
2 px (cortadas rente, na linha da cintura y 13 + 2), os VIDROS dos lados e o de trás, e as PORTAS (tiradas: elas ficam encostadas ou no chão,
as PECA_PORTA_DE_CARRO de hoje); o PARA-BRISA fica DOBRADO PARA A FRENTE, deitado no capô (o grupo girado na dobradiça de baixo). Os bancos
ficam à mostra. Sem os acessórios do teto (a carga da atualização de variação). A frente amassa como a do carro (o resgate é o carro batido
de frente: as formas da frente de hoje); o resto, não. O teto cortado é a PECA_TETO_DE_CARRO, jogada ao lado. Proposta do agente.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)

CINTURA = 13                # a linha de baixo das janelas
TOCO = 2                    # o toco das colunas que fica (px)
# o para-brisa de cada um: o z do plano (gera_carros.cabine: z0 + 0.5)
PARA_BRISA = {"hatch": -8.5, "seda": -10.5}
PERMITIDAS = {"frente": ("normal", "leve", "parede", "quina_e", "quina_d", "leve_b", "parede_b"), "traseira": ("normal",),
              "teto": ("normal",), "lado_e": ("normal",), "lado_d": ("normal",)}


def cortar(base):
    import gera_carros as gc
    m = gc.hatch() if base == "hatch" else gc.seda()
    m.nome = f"{base}_sem_teto"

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
        nome = c["nome"]
        de, ate = c["de"], c["ate"]
        # o teto, os vidros dos lados e o de trás, o vidro da tampa do hatch e a moldura dele (⛑ 22/11/2026, a frente B5: as colunas e a
        # travessa iriam em pé até y 22, sem o teto): fora
        if nome == "teto" or nome.startswith(("vidro_e_", "vidro_d_", "vidro_traseiro", "tampa_vidro", "tampa_coluna_", "tampa_travessa")):
            continue
        # as portas (as da frente, nos grupos das portas; a de trás do sedã): tiradas
        if c["grupo"] in ("porta_esquerda", "porta_direita") or nome.startswith("porta_tras"):
            continue
        # as colunas: cortadas no toco
        if nome.startswith("coluna_"):
            if de[1] >= CINTURA + TOCO:
                continue
            ate[1] = min(ate[1], CINTURA + TOCO)
            c["faces"]["c"] = "interior"
        ficam.append(c)
    m.cubos = ficam
    # o para-brisa dobrado para a frente, deitado no capô (girado na dobradiça de baixo: o alto vai para -Z)
    z = PARA_BRISA[base]
    vidro = [c for c in m.cubos if c["nome"] == "para_brisa"]
    m.grupo("para_brisa_dobrado", (0, CINTURA, z), rotacao=(-78, 0, 0))
    for c in vidro:
        c["grupo"] = "para_brisa_dobrado"
    # a beira cortada das colunas e do alto da porta de trás (o aço vivo, mais claro) e o forro rasgado nos bancos de trás
    for c in m.cubos:
        if c["nome"].startswith("coluna_"):
            c["faces"]["c"] = "aco"
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita")
    m.permitidas = PERMITIDAS
    # as divisas das zonas do carro de origem (lab/amassados.py, PARAMS: o zonear acha a frente do mesmo jeito)
    import amassados
    amassados.PARAMS.setdefault(m.nome, amassados.PARAMS[base])
    return m


def meta(base):
    largura = 28
    if base == "hatch":
        # a abertura 0 (⛑ 22/11/2026, a frente B5 dos ajustes da Alpha): a dobradiça da tampa do hatch fica no teto, que foi cortado; a
        # meia tampa que levantava boiava no ar (7 px acima dos tocos). Ela não levanta mais: o porta-malas abre só pela tela (o
        # CarroRenderer só lê a abertura). Proposta do integrador
        return {"tipo": "HATCH_SEM_TETO", "categoria": "MAQUINA", "comprimento": 58, "largura": largura, "portas": 4, "abertura": 0.0,
                "eixoFrente": -18, "eixoTras": 17, "massa": 0.9, "fundoSemRodas": 3, "perfil": [[-29, -9, 13], [-9, 25, 22], [25, 29, 13]],
                "amassa": True}
    return {"tipo": "SEDA_SEM_TETO", "categoria": "MAQUINA", "comprimento": 68, "largura": largura, "portas": 4, "abertura": 1.2,
            "eixoFrente": -22, "eixoTras": 22, "massa": 1.1, "fundoSemRodas": 3, "perfil": [[-34, -11, 13], [-11, 18, 22], [18, 34, 14]],
            "amassa": True}
