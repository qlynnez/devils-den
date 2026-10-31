# -*- coding: utf-8 -*-
"""A CARROÇA DE CATADOR (a decoração parte 3, a onda 3, a frente 3C, 31/10/2026; a linha `carroca_de_catador` da lista, RU 13, com o
`carrinho_de_catador` fundido): o carrinho de empurrar de quem vivia da reciclagem. Proposta do agente; a palavra final é a foto no jogo.
Sem letra nem frase.

- a CAIXA de tábuas (16 x 22 px: 1 x 1,4 m) de laterais baixas, pintada à mão numa cor desbotada (a cor 1: o azul, o verde, o vermelho), sobre
  o EIXO com as DUAS RODAS DE CARRO velhas (a arte comum do pneu: o pneu e a roda dos carros), e os dois VARAIS de 20 px com a travessa da
  pega. A caixa, os varais e a carga ficam no grupo "junta_lanca", que gira em volta do eixo das rodas (a base 9): DESCANSANDO NOS VARAIS
  (a frente desce até as pontas dos varais no chão) ou NIVELADA num CAIXOTE (o acessório "caixote", debaixo da pega);
- a CARGA (os acessórios: quem liga é o lugar, Carrocas): o BAG de ráfia branco cheio, com as garrafas PET e as latinhas na boca ("bag");
  o PAPELÃO desmontado em camadas amarradas ("papelao"); o SACO DE LATINHAS ("latinhas"); a CADEIRA QUEBRADA por cima ("cadeira"); a de
  SUCATA (o ferro velho: "sucata") e a de GARRAFAS ("garrafas"), do carrinho de catador fundido; vazia, nenhum;
- SEM UMA RODA: a roda esquerda no "falta_0" (o eixo no chão).

Medidas: 42 x 26 px (2,6 x 1,6 m). Não amassa. Não tem portas.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

L = 21
EIXO = (0, 5, 4)             # o eixo das rodas (o pivô da caixa; no arquivo, 3 px para trás: z 7)
RAIO = 5
X_RODA = 11
Y_CAIXA = 7                  # o fundo da caixa

META = {
    "tipo": "CARROCA_DE_CATADOR",
    "categoria": "MAQUINA",
    "comprimento": 2 * L,
    "largura": 26,
    "perfil": [[-18, -4, 9], [-4, 18, 16]],
    "alturaMaxima": 16,
    "eixoFrente": 0,
    "eixoTras": 8,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.08,
    "amassa": False,
    "fundoSemRodas": 0,
    "foraDaCaixa": [],
    # o alto de cada carga (o do arquivo: a cadeira virada, girada, conta pelo alto do bag)
    "perfilExtras": {"bag": [-4, 18, 23], "papelao": [-4, 18, 15], "cadeira": [-4, 18, 23], "sucata": [-4, 18, 17], "garrafas": [-4, 18, 15],
                     "latinhas": [-4, 18, 14]},
    "extras": {"bag": 0.0, "caixote": 0.0, "cadeira": 0.0, "garrafas": 0.0, "latinhas": 0.0, "papelao": 0.0, "sucata": 0.0},
}


def modelo():
    m = gc.Modelo("carroca_de_catador", lado=256)
    m.amassa = False
    # sem vidro: um PNG de detalhes só (a memória da placa de vídeo)
    m.detalhe_unico = True
    # o eixo e as rodas (a arte comum do pneu: o pneu e a roda dos carros)
    m.cubo("eixo", (-X_RODA, EIXO[1] - 0.5, EIXO[2] - 0.5), (X_RODA, EIXO[1] + 0.5, EIXO[2] + 0.5), "aco_escuro")
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    m.grupo("falta_0", (0, 0, 0), pai="rodas")
    for ld, s in (("e", -1), ("d", 1)):
        x = s * X_RODA
        g = "falta_0" if ld == "e" else "rodas"
        m.cubo(f"roda_{ld}", (x - 1.5, 0, EIXO[2] - RAIO), (x + 1.5, 2 * RAIO, EIXO[2] + RAIO), "pneu", faces={"l": "roda", "o": "roda"}, grupo=g)
        m.cubo(f"aro_{ld}", (x - 1, 1.5, EIXO[2] - RAIO + 1.5), (x + 1, 2 * RAIO - 1.5, EIXO[2] + RAIO - 1.5), "aro",
               faces={"l": "aro_lado", "o": "aro_lado"}, grupo="aros")
    # a caixa de tábuas, os varais e a carga, no grupo que gira em volta do eixo
    m.grupo("junta_lanca", EIXO)
    g = "junta_lanca"
    m.cubo("caixa_fundo", (-8, Y_CAIXA, -7), (8, Y_CAIXA + 1, 15), "madeira", grupo=g)
    for ld, x in (("e", -8), ("d", 7)):
        m.cubo(f"caixa_lado_{ld}", (x, Y_CAIXA + 1, -7), (x + 1, Y_CAIXA + 6, 15), "pintura", faces={"l" if ld == "e" else "o": "madeira"}, grupo=g)
    m.cubo("caixa_frente", (-7, Y_CAIXA + 1, -7), (7, Y_CAIXA + 6, -6), "pintura", faces={"s": "madeira"}, grupo=g)
    m.cubo("caixa_tras", (-7, Y_CAIXA + 1, 14), (7, Y_CAIXA + 4, 15), "pintura", faces={"n": "madeira"}, grupo=g)
    for ld, x in (("e", -7.5), ("d", 6.5)):
        m.cubo(f"varal_{ld}", (x, Y_CAIXA + 1, -L), (x + 1, Y_CAIXA + 2, -7), "madeira", grupo=g)
    m.cubo("pega", (-7.4, Y_CAIXA + 0.9, -L + 0.1), (7.4, Y_CAIXA + 2.1, -L + 1.1), "madeira", grupo=g)
    m.cubo("pe_tras", (-6, 2, 13), (-5, Y_CAIXA, 14), "madeira", grupo=g)
    m.cubo("pe_tras_d", (5, 2, 13), (6, Y_CAIXA, 14), "madeira", grupo=g)
    # a carga
    yb = Y_CAIXA + 1
    m.grupo("extra_bag", EIXO, pai=g)
    m.cubo("bag", (-6.5, yb, -5), (6.5, yb + 14, 8), "bag", faces={"c": "reciclavel", "b": "nada"}, grupo="extra_bag")
    m.cubo("bag_alca_f", (-1, yb + 14, -5), (1, yb + 15, -4), "bag", grupo="extra_bag")
    m.cubo("bag_alca_t", (-1, yb + 14, 7), (1, yb + 15, 8), "bag", grupo="extra_bag")
    m.grupo("extra_papelao", EIXO, pai=g)
    m.cubo("papelao_pilha", (-6.5, yb, 8), (6.5, yb + 7, 14), "papelao_camadas", faces={"c": "papelao", "b": "nada"}, grupo="extra_papelao")
    m.grupo("extra_latinhas", EIXO, pai=g)
    m.cubo("saco_latinhas", (-6, yb, -6), (0, yb + 6, 0), "saco", faces={"c": "reciclavel", "b": "nada"}, grupo="extra_latinhas")
    m.grupo("extra_cadeira", EIXO, pai=g)
    m.grupo("cadeira_virada", (0, yb + 14, 2), pai="extra_cadeira", rotacao=(0, 0, 160))
    m.cubo("cadeira_assento", (-4, yb + 14, -1), (4, yb + 15, 6), "plastico", grupo="cadeira_virada")
    m.cubo("cadeira_encosto", (-4, yb + 15, 5), (4, yb + 21, 6), "plastico", grupo="cadeira_virada")
    for k, (x, z) in enumerate(((-4, -1), (3, -1), (-4, 5), (3, 5))):
        m.cubo(f"cadeira_pe_{k}", (x, yb + 9, z), (x + 1, yb + 14, z + 1), "aco", grupo="cadeira_virada")
    m.grupo("extra_sucata", EIXO, pai=g)
    m.cubo("sucata_0", (-6.5, yb, -5), (6.5, yb + 5, 13), "aco", faces={"c": "estrutura", "b": "nada"}, grupo="extra_sucata")
    m.cubo("sucata_cano", (-5, yb + 5, -6), (-3, yb + 7, 12), "aco_escuro", grupo="extra_sucata")
    m.cubo("sucata_chapa", (0, yb + 5, 2), (6, yb + 9, 3), "chapa_cinza" if False else "aco", grupo="extra_sucata")
    m.grupo("extra_garrafas", EIXO, pai=g)
    m.cubo("garrafas", (-6.5, yb, -5), (6.5, yb + 7, 13), "reciclavel", faces={"b": "nada"}, grupo="extra_garrafas")
    # o caixote debaixo da pega (a nivelada)
    m.grupo("extra_caixote", (0, 0, 0))
    m.cubo("caixote", (-4, 0, -L - 1), (4, Y_CAIXA + 1, -L + 6), "caixote", grupo="extra_caixote")
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    # o meio do veículo no meio do comprimento (a pega em -18, a traseira da caixa em 18): tudo 3 px para trás
    for c in m.cubos:
        c["de"][2] += 3
        c["ate"][2] += 3
    for g, pv in list(m.grupos.items()):
        m.grupos[g] = (pv[0], pv[1], pv[2] + 3) if g != "carro" else pv
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
