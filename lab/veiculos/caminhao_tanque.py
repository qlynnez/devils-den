# -*- coding: utf-8 -*-
"""O CAMINHÃO TANQUE (truck 6x2, M4a): 152 x 40 x 49 px (9,5 x 2,5 x 3,1 m; o comprimento x 0,9, como a frota).

A cabine avançada (lab/veiculos/_caminhao.py) na cor 1; o TANQUE na cor 2 (inox, branco, às vezes uma cor),
de seção quase elíptica: cinco camadas (a do meio a mais larga), as três cintas de reforço, os tampos da
frente e de trás (o de trás com o losango de risco e o painel laranja LISOS, sem número: material
tampo_tanque), a passarela de grade em cima, as três bocas de visita e a escada de trás. Abre: as duas portas
da cabine e a TAMPA DA BOCA DE VISITA DO MEIO (porta_malas, dobradiça na frente dela, levanta como a tampa
do porta-malas do sedã).

Três eixos: o da frente simples, os dois de trás com roda dupla (o primeiro de trás é o de tração). Por baixo:
as longarinas, o berço do tanque, os para-lamas em cima das rodas de trás, os tubos dos mangotes nos dois
lados, a caixa das válvulas de descarga (com a persiana), o tanque de diesel, as baterias, os para-barros e o
para-choque de trás.

Os acessórios (extra_*): os espelhos e o quebra-sol.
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
ZT0, ZT1 = -44, 70  # o corpo do tanque (sem os tampos)
CINTAS = (-14, 20, 50)
# as camadas do tanque: (meia largura, y de baixo, y de cima), de baixo para cima
CAMADAS = ((14, 18, 20), (18, 20, 23), (20, 23, 41), (18, 41, 44), (14, 44, 46))
BOCAS = (-30, 10, 46)   # a frente de cada boca de visita (a do meio abre)

META = {
    "tipo": "CAMINHAO_TANQUE",
    "comprimento": 152,
    "largura": 40,
    "perfil": [[-76, -48, 46], [-48, 72, 49], [72, 76, 46]],
    "alturaMaxima": 49,
    "eixoFrente": -62,
    "eixoTras": 46,
    "raio": 8,
    "abertura": 1.4,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 10.0,
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"espelhos": 0.8, "quebra_sol": 0.3},
    # a cabine (cor 1): os pesos da "cabine de caminhão" (desenho_veiculos.md, seção 6)
    "cores": [["D8D6CE", 300], ["E2DFD6", 120], ["CEC6B0", 80], ["8E3328", 70], ["A65038", 50], ["3F5C80", 60],
              ["2E4262", 50], ["A9ABAD", 90], ["C8A640", 50], ["556B4A", 40], ["B0652F", 40], ["2E2F31", 30], ["6B6E72", 20]],
    # o tanque (cor 2): inox 550, branco 250, amarelo 70, vermelho 50, verde 40, laranja 40
    "cores2": [["B8BAB8", 300], ["A6A8A6", 250], ["D8D6CE", 160], ["E2DFD6", 90], ["C8A640", 70], ["8E3328", 50],
               ["556B4A", 40], ["B0652F", 40]],
    "perfilExtras": {},
    "notas": "",
}


def modelo():
    m = gc.Modelo("caminhao_tanque", lado=512)
    m.abertura = META["abertura"]
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, 18, nome="longarina_tras")
    # --- o tanque: as camadas, cortadas nas cintas (as cintas de aço passam em volta das três camadas do meio)
    cortes = [ZT0] + [c for z in CINTAS for c in (z, z + 1)] + [ZT1]
    trechos = [(cortes[i], cortes[i + 1]) for i in range(0, len(cortes), 2)]
    for k, (meia, y0, y1) in enumerate(CAMADAS):
        passo = 30 if meia == 20 else 16
        cintada = 1 <= k <= 3
        for t, (za, zb) in enumerate(trechos if cintada else [(ZT0, ZT1)]):
            gc.seg(m, f"tanque_{k}_{t}", (-meia, y0, za), (meia, y1, zb), "pintura2", passo=passo)
        if cintada:
            for z in CINTAS:
                m.cubo(f"cinta_{k}_{z}", (-meia, y0, z), (meia, y1, z + 1), "aco")
    # os tampos (o de trás com o losango e o painel de risco, lisos)
    m.cubo("tampo_frente", (-17, 21, ZT0 - 2), (17, 43, ZT0), "pintura2")
    m.cubo("tampo_tras", (-17, 21, ZT1), (17, 43, ZT1 + 2), "pintura2", faces={"s": "tampo_tanque"}, zona="traseira")
    # o berço: as duas sapatas em que o tanque se apoia no chassi
    for k, z in enumerate((-40, 60)):
        m.cubo(f"berco_{k}", (-12, 16, z), (12, 18, z + 4), "chassi")
    # --- em cima: a passarela de grade, as bocas de visita (o aro escuro e a tampa); a do meio abre
    gc.seg(m, "passarela", (-6, 46, ZT0 + 4), (6, 47, ZT1 - 4), "grade_aco", passo=16)
    for k, zm in enumerate(BOCAS):
        m.cubo(f"boca_aro_{k}", (-4, 47, zm), (4, 48, zm + 8), "aco", faces={"c": "aco_escuro"})
        if k == 1:
            m.grupo("porta_malas", (0, 49, zm + 1))
            m.cubo("boca_tampa", (-3, 48, zm + 1), (3, 49, zm + 7), "aco", grupo="porta_malas")
        else:
            m.cubo(f"boca_tampa_{k}", (-3, 48, zm + 1), (3, 49, zm + 7), "aco")
    # --- atrás: a escada (do para-choque até a passarela, do lado esquerdo: o meio do tampo é o do losango) e
    # o para-choque
    m.cubo("escada", (-15, 15, ZT1 + 2), (-9, 46, ZT1 + 3), "escada", zona="traseira")
    cam.para_choque_tras(m, L, y_chassi=18)
    # --- embaixo: os para-lamas das rodas de trás, os tubos dos mangotes, a caixa das válvulas, o diesel, as
    # baterias, os para-barros
    for lado, sx, x, interno, zona in cam.lados():
        xa, xb = (-cam.MEIO, -9) if lado == "e" else (9, cam.MEIO)
        gc.seg(m, f"para_lama_{lado}", (xa, 17, EIXOS[1] - 10), (xb, 18, EIXOS[2] + 10), "plastico", passo=21)
        xt = -cam.MEIO if lado == "e" else cam.MEIO - 3
        z0 = -27 if lado == "e" else -34
        z1 = 12 if lado == "e" else EIXOS[1] - cam.RAIO - 2
        gc.seg(m, f"tubo_mangote_{lado}", (xt, 14, z0), (xt + 3, 17, z1), "aco", passo=16)
    m.cubo("caixa_valvulas", (-cam.MEIO, 7, 14), (-cam.MEIO + 6, 17, EIXOS[1] - cam.RAIO - 2), "aco_escuro", faces={"o": "persiana"})
    cam.tanque_diesel(m, -45, -29)
    cam.baterias(m, -45, -36)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    # --- os acessórios
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    pipa(m)
    socorro(m)
    cam.rodas(m, EIXOS, duplas={1, 2}, tracao={1})
    return m


def pipa(m):
    """O CAMINHÃO-PIPA da mina, VAZIO E SECO (a decoração parte 3, a frente 4C, 05/11/2026; a lista §3.7, `caminhao_pipa`, IN 40): os extras novos
    (a chance 0: o lugar liga, NaMineradora4C; os nomes depois dos de antes: "rega_*"):
    - a BARRA DE ASPERSÃO atrás, embaixo do para-choque (o cano de 1 px de través, os 6 bicos em leque, as duas mãos-francesas no para-choque):
      inteira ("rega_barra"), TORTA ("rega_barra_torta": a ponta direita caída 20 graus) ou CAÍDA ("rega_barra_caida": solta da mão-francesa da
      direita, pendurada pela da esquerda até o chão);
    - o PIVÔ do canhão em cima da cabine ("rega_pivo": a base e o anel; sozinho, o pivô vazio) e o CANHÃO de aspersão nele, para a frente
      ("rega_canhao") ou de lado ("rega_canhao_lado");
    - a MANGUEIRA DE ENCHIMENTO caída do lado ("rega_mangueira": da boca de visita da frente, descendo o tanque até o chão);
    - o PÓ DE PEDRA grudado na metade de baixo do tanque ("rega_po": a camada de pó, na cor da rocha clara, no tanque de sempre).
    Nada de água: a ferrugem escorrida dos bicos é a da ferrugem de sempre."""
    # a barra: as duas mãos-francesas presas no para-choque (y 6, z 74..76) descendo até o cano (y 3..4, z 75..76)
    for nome, rot in (("rega_barra", None), ("rega_barra_torta", (0, 0, -20)), ("rega_barra_caida", (0, 0, -62))):
        g = f"extra_{nome}"
        m.grupo(g, (0, 0, 0))
        for k, x in enumerate((-12, 11)):
            if nome == "rega_barra_caida" and k == 1:
                continue
            m.cubo(f"{nome}_mao_{k}", (x, 4, 74.5), (x + 1, 6, 75.5), "aco_escuro", grupo=g)
        sub = g if rot is None else f"{nome}_cano"
        if rot is not None:
            # gira em volta da mão-francesa da esquerda (x -12): a ponta direita desce
            m.grupo(sub, (-11.5, 3.5, 75), pai=g, rotacao=rot)
        m.cubo(f"{nome}_cano_0", (-18, 3, 74.5), (0, 4, 75.5), "aco", grupo=sub)
        m.cubo(f"{nome}_cano_1", (0, 3, 74.5), (18, 4, 75.5), "aco", grupo=sub)
        for k, x in enumerate((-15, -9, -3, 3, 9, 15)):
            m.cubo(f"{nome}_bico_{k}", (x - 0.5, 1.5, 75.5), (x + 0.5, 3, 76.5), "aco_escuro", grupo=sub)
    # o pivô (a base no teto da cabine) e o canhão (o cano grosso e o bocal), para a frente ou de lado
    g = "extra_rega_pivo"
    m.grupo(g, (0, cam.ALTO, -66))
    m.cubo("rega_pivo_base", (-3, cam.ALTO, -69), (3, cam.ALTO + 1, -63), "aco_escuro", grupo=g)
    m.cubo("rega_pivo_anel", (-2, cam.ALTO + 1, -68), (2, cam.ALTO + 3, -64), "aco", grupo=g)
    for nome, rot in (("rega_canhao", 0), ("rega_canhao_lado", 90)):
        g = f"extra_{nome}"
        m.grupo(g, (0, cam.ALTO + 3, -66), rotacao=(0, rot, 0))
        m.cubo(f"{nome}_corpo", (-1.5, cam.ALTO + 3, -67.5), (1.5, cam.ALTO + 6, -64.5), "aco", grupo=g)
        m.cubo(f"{nome}_cano", (-1, cam.ALTO + 4, -76), (1, cam.ALTO + 6, -67.5), "aco", grupo=g)
        # o bocal até o px inteiro de cima (a altura do perfil é a do modelo: o CarrosTest)
        m.cubo(f"{nome}_bocal", (-1.5, cam.ALTO + 3.5, -78), (1.5, cam.ALTO + 7, -76), "aco_escuro", grupo=g)
    # a mangueira de enchimento: da boca da frente (z -30, y 48) pelo lado esquerdo do tanque até o chão, deitada um pouco no chão
    g = "extra_rega_mangueira"
    m.grupo(g, (0, 0, 0))
    m.cubo("rega_mangueira_alto", (-6, 47, -27), (-4, 49, -25), "pneu", grupo=g)
    m.cubo("rega_mangueira_ombro", (-20, 46, -27), (-6, 48, -25), "pneu", grupo=g)
    m.cubo("rega_mangueira_desce", (-22, 0, -27), (-20, 48, -25), "pneu", grupo=g)
    m.cubo("rega_mangueira_chao", (-30, 0, -28), (-22, 2, -24), "pneu", grupo=g)
    # o pó de pedra: a camada clara a 0,3 px da face de baixo do tanque (a camada larga, y 23..30), dos dois lados
    g = "extra_rega_po"
    m.grupo(g, (0, 0, 0))
    for ld, x0, face in (("e", -20.3, "o"), ("d", 20.3, "l")):
        m.cubo(f"rega_po_{ld}", (x0, 23, ZT0 + 2), (x0, 31, ZT1 - 2), "nada", faces={face: "nada+fuligem:B8B2A4"}, grupo=g)


def socorro(m):
    """O AUTO-TANQUE DOS BOMBEIROS (a frente 4C, 05/11/2026; a lista §3.2, `frota_dos_bombeiros`, EM 35): o caminhão-tanque de hoje na pintura
    dos bombeiros (a cor 1 e a cor 2 vermelhas da cidade: o Pinturas.autoTanque) com os extras novos (a chance 0; "socorro_*"):
    - a CHAMA nas portas da cabine (no grupo de cada porta: abre com ela; o material "chama" do gerador);
    - a FAIXA na cor dos bombeiros da cidade, a branca ou a amarela, no tanque (a camada larga) e na cabine (embaixo dos vidros, fora das
      portas), meio px por fora da chapa;
    - o GIROFLEX na cabine (a barra vermelha e branca, apagada) e as luzes das quinas de trás;
    - o CARRETEL DE MANGUEIRA atrás, do lado direito da escada (o tambor no suporte, a mangueira de lona enrolada)."""
    for ld, x, face, porta in (("e", -cam.MEIO, "o", "porta_esquerda"), ("d", cam.MEIO, "l", "porta_direita")):
        g = f"extra_socorro_chama_{ld}"
        m.grupo(g, (x, 30, EIXOS[0] - cam.RAIO), pai=porta)
        z0 = EIXOS[0] - cam.RAIO + 3
        m.cubo(f"socorro_chama_{ld}", (x + (-0.3 if ld == "e" else 0.3), cam.Y_PISO + 1, z0), (x + (-0.3 if ld == "e" else 0.3), cam.Y_CINTURA - 1, z0 + 10),
               "nada", faces={face: "chama"}, grupo=g)
    for cor_nome, cor in (("branca", "D8D6CE"), ("amarela", "C8A640")):
        g = f"extra_socorro_faixa_{cor_nome}"
        m.grupo(g, (0, 0, 0))
        for ld, x0, x1 in (("e", -20.5, -20), ("d", 20, 20.5)):
            gc.seg(m, f"socorro_faixa_{cor_nome}_{ld}", (x0, 30, ZT0 + 1), (x1, 33, ZT1 - 1), f"cor:{cor}", grupo=g, passo=38)
            xc0, xc1 = (-cam.MEIO - 0.5, -cam.MEIO) if ld == "e" else (cam.MEIO, cam.MEIO + 0.5)
            m.cubo(f"socorro_faixa_{cor_nome}_cab_{ld}", (xc0, 22, EIXOS[0] + cam.RAIO), (xc1, 25, Z_CABINE), f"cor:{cor}", grupo=g)
    g = "extra_socorro_giroflex"
    m.grupo(g, (0, cam.ALTO, 0))
    m.cubo("socorro_giroflex_e", (-14, cam.ALTO, -60), (-3, cam.ALTO + 2, -56), "luz:B02A22", grupo=g)
    m.cubo("socorro_giroflex_meio", (-3, cam.ALTO, -60), (3, cam.ALTO + 2, -56), "luz:E8E4D8", grupo=g)
    m.cubo("socorro_giroflex_d", (3, cam.ALTO, -60), (14, cam.ALTO + 2, -56), "luz:B02A22", grupo=g)
    for ld, x0 in (("e", -16), ("d", 12)):
        m.cubo(f"socorro_giroflex_tras_{ld}", (x0, 46, ZT1 - 3), (x0 + 4, 48, ZT1), "luz:B02A22", grupo=g)
    g = "extra_socorro_carretel"
    m.grupo(g, (0, 0, 0))
    m.cubo("socorro_carretel_suporte_e", (1, 18, ZT1 + 2), (2, 34, ZT1 + 6), "aco_escuro", grupo=g)
    m.cubo("socorro_carretel_suporte_d", (17, 18, ZT1 + 2), (18, 34, ZT1 + 6), "aco_escuro", grupo=g)
    m.cubo("socorro_carretel_tambor", (2, 21, ZT1 + 2), (17, 31, ZT1 + 6), "rolo_lona", faces={"l": "aco", "o": "aco"}, grupo=g)
    # o eixo entra nos suportes (as pontas dentro deles: nenhuma face no plano do tambor nem do suporte)
    m.cubo("socorro_carretel_eixo", (1.5, 25, ZT1 + 3.5), (17.5, 27, ZT1 + 4.5), "aco_escuro", grupo=g)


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
    "TANQUE: cor 2 (inox, branco...), seção em 5 camadas e 3 cintas de aço; o tampo de trás com tampo_tanque (losango "
    "e painel laranja LISOS, sem número); a escada de trás fica do lado esquerdo (o meio do tampo é o do losango). A "
    "porta_malas é a TAMPA DA BOCA DE VISITA DO MEIO, em cima do tanque: pivô (0, 49, 11), na borda da frente dela; "
    "xRot = abertura = +1,4 levanta a borda de trás (como a tampa do sedã); conferido na prévia. Rodas: 3 eixos (-62, "
    "36, 57), duplas nos de trás (o 36 é o de tração); eixoTras = 46. Extras: espelhos 80%, quebra_sol 30%. Zonas: a "
    "cabine e a traseira (o tampo de trás, a escada, o para-choque, as lanternas, a placa); o corpo do tanque não tem "
    "zona (cada camada é um cubo de lado a lado, aço grosso: não amassa como lataria)."
)
