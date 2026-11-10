# -*- coding: utf-8 -*-
"""O CAMINHÃO BAÚ (truck 6x2, M4a): 152 x 40 x 58 px (9,5 x 2,5 x 3,6 m; o comprimento x 0,9, como a frota).

A cabine avançada (lab/veiculos/_caminhao.py) na cor 1; o BAÚ na cor 2 (branco, alumínio, às vezes uma cor):
os painéis do lado um pixel para dentro, com os montantes e os frisos de alumínio por fora (cor fixa), o
teto, a frente, e atrás as duas folhas com os trincos e as dobradiças (material porta_bau). Abre: as duas
portas da cabine e a FOLHA DIREITA do baú (porta_malas), que gira em volta da dobradiça vertical do canto
direito (TipoDeCarro.tampaDeLado), como a porta de trás da ambulância.

Três eixos: o da frente simples, os dois de trás com roda dupla (o primeiro de trás é o de tração). Por baixo:
as longarinas, o tanque de diesel, as baterias, os para-barros e o para-choque de trás com as faixas de alerta.

Os acessórios (extra_*): os espelhos, o quebra-sol, o defletor de ar em cima da cabine, os protetores laterais
entre os eixos e a carga dentro do baú (caixotes perto da porta: só aparece com a folha aberta).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402

L = 76              # meio comprimento
Z_CABINE = -48      # a parede de trás da cabine
EIXOS = [-62, 36, 57]
ZB0, ZB1 = -46, L   # o baú: da frente à face de trás das folhas
YB0, YB1 = 17, 58   # o baú: do friso de baixo ao teto
ALUMINIO = "cor:A9ABAA"     # os montantes e os frisos (alumínio sujo; não tinge)

META = {
    "tipo": "CAMINHAO_BAU",
    "comprimento": 152,
    "largura": 40,
    "perfil": [[-76, -48, 46], [-48, 76, 58]],
    "alturaMaxima": 58,
    "eixoFrente": -62,
    "eixoTras": 46,
    "raio": 8,
    "abertura": -1.9,
    "tampaDeLado": True,
    "portas": 7,
    "massa": 10.0,
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.8, "quebra_sol": 0.35, "defletor": 0.35, "protetor": 0.6, "carga": 0.5, "rede_de_dormir": 0.0},
    # a cabine (cor 1): os pesos da "cabine de caminhão" (desenho_veiculos.md, seção 6)
    "cores": [["D8D6CE", 300], ["E2DFD6", 120], ["CEC6B0", 80], ["8E3328", 70], ["A65038", 50], ["3F5C80", 60],
              ["2E4262", 50], ["A9ABAD", 90], ["C8A640", 50], ["556B4A", 40], ["B0652F", 40], ["2E2F31", 30], ["6B6E72", 20]],
    # o baú (cor 2): branco 420, alumínio 380, cinza 60, azul 40, vermelho 40, amarelo 30, verde 30
    "cores2": [["D8D6CE", 260], ["E2DFD6", 160], ["B4B6B4", 200], ["A6A9AA", 180], ["6B6E72", 60], ["3F5C80", 40],
               ["8E3328", 40], ["C8A640", 30], ["556B4A", 30]],
    "perfilExtras": {"defletor": [-70, -50, 57]},
    "notas": "",
}


def modelo():
    m = gc.Modelo("caminhao_bau", lado=512)
    m.abertura = META["abertura"]
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    # as longarinas: embaixo da cabine e, atrás dela, mais altas (com o contrachassi em que o baú se apoia)
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, YB0 + 1, nome="longarina_tras")
    # --- o baú: o friso de baixo e o de cima, os montantes (alumínio, por fora), os painéis (1 px para dentro).
    # Os painéis, o teto e o piso vão em pedaços de 12 px cortados nos montantes (a junta fica atrás do
    # montante, e a caixa de UV de um pedaço curto gasta bem menos da textura)
    for lado, sx, x, interno, _zona in cam.lados():
        # o baú não amassa dos lados (só a cabine): as formas dos painéis altos levavam a textura a 512 x 1024
        # (a revisão de 06/10/2026)
        zona = None
        xi = x - sx                     # o painel, 1 px para dentro
        gc.seg(m, f"friso_baixo_{lado}", (x, YB0, ZB0), (x + 1, YB0 + 2, ZB1), ALUMINIO, {interno: "chassi"}, zona=zona, passo=16)
        gc.seg(m, f"friso_alto_{lado}", (x, YB1 - 3, ZB0), (x + 1, YB1, ZB1), ALUMINIO, {interno: "interior"}, zona=zona, passo=16)
        gc.seg(m, f"bau_lado_{lado}", (xi, YB0 + 2, ZB0 + 1), (xi + 1, YB1 - 1, ZB1 - 1), "pintura2", {interno: "interior"}, zona=zona,
               passo=12)
        # os montantes: os cantos (2 px) e um a cada 12 px
        m.cubo(f"canto_frente_{lado}", (x, YB0 + 2, ZB0), (x + 1, YB1 - 3, ZB0 + 2), ALUMINIO, faces={interno: "interior"}, zona=zona)
        m.cubo(f"canto_tras_{lado}", (x, YB0 + 2, ZB1 - 2), (x + 1, YB1 - 3, ZB1), ALUMINIO, faces={interno: "interior"}, zona="traseira")
        for z in range(ZB0 + 13, ZB1 - 4, 12):
            m.cubo(f"montante_{lado}{z}", (x, YB0 + 2, z), (x + 1, YB1 - 3, z + 1), ALUMINIO, faces={interno: "interior"}, zona=zona)
    gc.seg(m, "bau_piso", (-cam.MEIO + 1, YB0 + 1, ZB0 + 1), (cam.MEIO - 1, YB0 + 2, ZB1 - 1), "chassi", {"c": "interior"}, passo=12)
    gc.seg(m, "bau_teto", (-cam.MEIO + 1, YB1 - 1, ZB0 + 1), (cam.MEIO - 1, YB1, ZB1 - 1), "pintura2", {"b": "interior"}, zona="teto",
           passo=12)
    m.cubo("bau_frente", (-cam.MEIO + 1, YB0 + 2, ZB0), (cam.MEIO - 1, YB1, ZB0 + 1), "pintura2", faces={"s": "interior"})
    m.cubo("bau_frente_friso", (-cam.MEIO + 1, YB0, ZB0), (cam.MEIO - 1, YB0 + 2, ZB0 + 1), ALUMINIO)
    # --- atrás: a soleira, a travessa de cima e as duas folhas; a direita abre (porta_malas, dobradiça vertical
    # no canto direito, na face de trás)
    m.cubo("soleira", (-cam.MEIO + 1, YB0, ZB1 - 1), (cam.MEIO - 1, YB0 + 2, ZB1), "aco_escuro", zona="traseira")
    m.cubo("travessa_tras", (-cam.MEIO + 1, YB1 - 3, ZB1 - 1), (cam.MEIO - 1, YB1, ZB1), ALUMINIO, zona="traseira")
    m.cubo("folha_esquerda", (-cam.MEIO + 1, YB0 + 2, ZB1 - 1), (0, YB1 - 3, ZB1), "pintura2", faces={"s": "porta_bau", "n": "interior"},
           zona="traseira")
    m.grupo("porta_malas", (cam.MEIO - 1, 37, ZB1))
    m.cubo("folha_direita", (0, YB0 + 2, ZB1 - 1), (cam.MEIO - 1, YB1 - 3, ZB1), "pintura2", faces={"s": "porta_bau", "n": "interior"},
           grupo="porta_malas", zona="traseira")
    # --- embaixo: o tanque, as baterias, os para-barros, o para-choque
    cam.tanque_diesel(m, -45, -29)
    cam.baterias(m, -45, -36)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    cam.para_choque_tras(m, L - 1)
    # --- os acessórios
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    # o defletor de ar em cima da cabine: a chapa inclinada (subindo para trás, 27 graus: o grupo girado) e as
    # duas laterais em degraus embaixo dela
    m.grupo("extra_defletor", (0, 0, 0))
    m.grupo("defletor_chapa", (0, cam.ALTO, -70), pai="extra_defletor", rotacao=(-27, 0, 0))
    m.cubo("defletor", (-16, cam.ALTO, -70), (16, cam.ALTO + 1, -49), "pintura", faces={"b": "plastico"}, grupo="defletor_chapa")
    for lado, xa in (("e", -16), ("d", 15)):
        for k, (z0, z1, h) in enumerate(((-66, -62, 2), (-62, -58, 4), (-58, -54, 6), (-54, -51, 8))):
            m.cubo(f"defletor_lado_{k}{lado}", (xa, cam.ALTO, z0), (xa + 1, cam.ALTO + h, z1), "pintura", grupo="extra_defletor")
    # os protetores laterais entre o tanque e as rodas de trás (as duas barras e os suportes)
    m.grupo("extra_protetor", (0, 0, 0))
    za, zb = -27, EIXOS[1] - cam.RAIO - 2
    for lado, sx, x, interno, zona in cam.lados():
        for k, y in enumerate((7, 12)):
            gc.seg(m, f"protetor_{k}{lado}", (x, y, za), (x + 1, y + 2, zb), "aco", grupo="extra_protetor", passo=16)
        for k, z in enumerate((za + 2, (za + zb) // 2, zb - 3)):
            m.cubo(f"suporte_protetor_{k}{lado}", (x - sx, 7, z), (x - sx + 1, YB0, z + 1), "chassi", grupo="extra_protetor")
    # a carga: caixotes empilhados perto da porta (só aparecem com a folha aberta)
    m.grupo("extra_carga", (0, 0, 0))
    for k, (x0, z0, w, h, d) in enumerate(((2, 62, 12, 10, 11), (-14, 64, 13, 12, 10), (3, 51, 11, 9, 10), (4, 63, 9, 8, 9))):
        y0 = YB0 + 2 + (10 if k == 3 else 0)
        m.cubo(f"carga_{k}", (x0, y0, z0), (x0 + w, y0 + h, z0 + d), "caixote", grupo="extra_carga")
    # a 2ª parte da 4C (10/11/2026; o corte da 3D: a REDE DO CAMINHONEIRO, a rede de dormir armada debaixo do caminhão parado): entre o tanque e
    # o eixo de trás, presa nas longarinas pelas cordas das pontas; o pano listrado cai em barriga (os degraus de 1 px, o meio a ~5 px do
    # chão). As cordas por dentro das longarinas (x -5 e 5), o pano por dentro das cordas: nada no mesmo plano
    g = "extra_rede_de_dormir"
    m.grupo(g, (0, 0, 0))
    pano = "cor:B8402E+faixa:E0B84A:1:3"
    corda = "cor:C8B890"
    z0, z1 = -22, 20
    for k, z in enumerate((z0, z1 - 1)):
        for lado, x in (("e", -4.5), ("d", 4)):
            m.cubo(f"rede_corda_{k}{lado}", (x, 8.5, z), (x + 0.5, 10, z + 1), corda, grupo=g)
        m.cubo(f"rede_punho_{k}", (-4.5, 7.5, z), (4.5, 8.5, z + 1), corda, grupo=g)
    for k, (za, zb, y) in enumerate(((z0 + 1, z0 + 8, 6.5), (z0 + 8, z0 + 16, 5.5), (z0 + 16, z1 - 16, 4.5), (z1 - 16, z1 - 8, 5.5), (z1 - 8, z1 - 1, 6.5))):
        m.cubo(f"rede_pano_{k}", (-4, y, za), (4, y + 1, zb), pano, grupo=g)
    cam.rodas(m, EIXOS, duplas={1, 2}, tracao={1})
    return m


META["notas"] = (
"CABINE (comum aos 4, _caminhao.py): avançada, cor 1 (pintura); portas da frente com a dobradiça na frente, pivô "
    "(±20, 30, eixo da frente - 8), abrem com o yRot de sempre (±1,1). Sem as rodas, o caminhão apoia nos tambores de "
    "freio (y 5): fundoSemRodas 5 (a caixa de roda escura só no eixo da frente, começando em y 5). Só os aros: o fundo "
    "de sempre (1,5). Os extras espelhos (saem 4 px de cada lado: largura 48 com eles) e quebra_sol são "
    "independentes e não mudam o perfil. A carroceria pinta com a cor 2 (pintura2: precisa da 4ª passada no "
    "CarroRenderer, com o <tipo>_pintura2.png). Textura 512 x 512. Zonas da cabine: frente = para-choque, a frente "
    "de baixo (até y 26, todas as peças começando no mesmo plano) e o canto de baixo; lado_e/lado_d = a coluna do "
    "para-brisa, a porta e o painel atrás dela (y 17..42); teto = a faixa de cima (y 42..46: testeira, alto das "
    "portas e dos painéis) e o teto. "
    "BAÚ: cor 2 (branco, alumínio...); montantes, frisos e travessa em alumínio fixo (cor:A9ABAA). A porta_malas é a "
    "FOLHA DIREITA de trás e gira em volta de Y (tampaDeLado = true): pivô no canto direito da face de trás, "
    "(19, 37, 76); no renderer, portaMalas.yRot = abertura = -1,9 (no espaço do modelo, X e Y invertidos), conferido "
    "na prévia: abre para fora, para trás e para a direita, encostando quase no lado. A folha esquerda é fixa. Rodas: "
    "3 eixos (-62, 36, 57), duplas nos dois de trás (o 36 é o de tração); eixoTras = 46, o meio do tandem. Extras "
    "independentes: espelhos 80%, quebra_sol 35%, defletor 35% (a chapa inclinada em cima da cabine: o subgrupo "
    "defletor_chapa, girado -27 graus em X, filho de extra_defletor; sobe o trecho da cabine até 57, perfilExtras), "
    "protetor 60% (as barras dos lados entre o diesel e as rodas de trás) e carga 50% (caixotes dentro do baú, perto "
    "da porta: só aparecem com a folha aberta). Zonas do baú: lado_e/lado_d = painéis, frisos, montantes; teto = o "
    "teto do baú; traseira = folhas, travessa, soleira, cantos de trás, para-choque, lanternas e placa."
)
