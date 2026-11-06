# -*- coding: utf-8 -*-
"""O JIPE MILITAR (M4A4, 15/10/2026; o dono, 08/10/2026: "jeeps"; o plano dos militares, 1.2): o utilitário 4x4 leve, de
caçamba aberta, 66 x 30 x 17 px (4,1 x 1,9 x 1,06 m até a borda da caçamba; o santo-antônio e o para-brisa a 1,6 m; o comprimento
na escala 0,9 da frota: o de verdade, ~4,5 m).

- a FRENTE: o capô reto e estreito (x ±10), a grade de frisos em pé, os faróis nos cantos, os para-lamas chatos por cima das
  rodas (as chapas que saem até x ±14) e o para-choque de aço, alto (o número pintado vai nele);
- a CAÇAMBA aberta, sem teto: o assoalho, os lados com o recorte das MEIAS-PORTAS (os grupos porta_esquerda e porta_direita, a
  dobradiça na frente), a parede de trás fixa com o ESTEPE preso nela, os bancos e o volante;
- os ACESSÓRIOS (o lugar sorteia: Pinturas.militar): o PARA-BRISA em pé ("para_brisa", a moldura e o vidro) ou DOBRADO em cima
  do capô ("para_brisa_dobrado"), no máximo um; o SANTO-ANTÔNIO de tubo ("santo_antonio"); a CAPOTA de lona ("capota", só com o para-brisa em pé: a lona presa nele); os
  GALÕES atrás ("galoes"); e o NÚMERO PINTADO, um de três ("numero_a" nos lados da caçamba, "numero_b" no para-choque,
  "numero_c" no capô, cada um com os algarismos dele);
- AMASSA como os carros na frente e nos lados (sem teto: o capotado fica com os lados e a frente); a traseira não (o estepe e os
  galões presos nela ficariam no ar com a parede batida).

A pintura é a cor 1 (o verde-oliva, o areia ou o cinza, desbotados) com a CAMUFLAGEM em duas variantes da pintura 2
(lab/veiculos/_militar.py, camuflagem); a lona é a de sempre (o material "lona", que não tinge). Nada escrito, nenhuma insígnia.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402

MEIO = 13           # a meia largura da caçamba (os lados de 1 px em ±12..±13)
EIXOS = (-22, 19)
RAIO = 6            # a roda de 0,75 m (o pneu de terra)
X_RODA = 12
Z_PAINEL = -15      # a parede do painel (o pé do para-brisa)
Z_TRAS = 28         # a face de trás da caçamba
Y_PISO = 7
Y_LADO = 17         # o alto dos lados
Y_CAPO = 17
Y_ARCO = 26         # o alto do santo-antônio e do para-brisa
# a grade: os frisos em pé, escuros, na face da frente (12 px de largura)
GRADE = "pintura" + "".join(f"+coluna:24231E:{x}:{x + 1}" for x in range(1, 12, 2))

META = {
    "tipo": "JIPE",
    "categoria": "MILITAR",
    "comprimento": 66,
    "largura": 30,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "raio": RAIO,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 3,
    "massa": 1.5,
    "amassa": True,
    "fundoSemRodas": 3,
    # as chances da prévia (o jogo: Pinturas.militar sorteia, com as exclusões)
    "extras": {"para_brisa": 0.75, "para_brisa_dobrado": 0.15, "capota": 0.45, "santo_antonio": 0.8, "galoes": 0.35, "numero_a": 0.3, "numero_b": 0.25, "numero_c": 0.2},
    "cores": [[mil.OLIVA, 60], [mil.AREIA, 25], [mil.CINZA, 15]],
    "notas": "",
}


def lado(m, nome, z0, z1, y0, y1, grupo="carro", zona="LADO", material="pintura"):
    """Um painel do lado (1 px) nos dois lados; 'grupo' e 'zona' com LADO viram os do lado."""
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        z = zona.replace("LADO", f"lado_{ld}") if zona else None
        m.cubo(f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, faces={interno: "interior"}, grupo=g, zona=z)


def para_brisa(m):
    """O para-brisa em pé (a moldura de chapa e o vidro) e o dobrado, deitado em cima do capô: dois acessórios, no máximo um."""
    g = "extra_para_brisa"
    m.grupo(g, (0, 0, 0))
    z0, z1 = Z_PAINEL, Z_PAINEL + 1
    for ld, x0 in (("e", -MEIO), ("d", MEIO - 1)):
        m.cubo(f"brisa_coluna_{ld}", (x0, Y_CAPO, z0), (x0 + 1, Y_ARCO, z1), "pintura", grupo=g)
    m.cubo("brisa_alto", (-MEIO + 1, Y_ARCO - 1, z0), (MEIO - 1, Y_ARCO, z1), "pintura", grupo=g)
    m.cubo("brisa_baixo", (-MEIO + 1, Y_CAPO, z0), (MEIO - 1, Y_CAPO + 1, z1), "pintura", grupo=g)
    m.cubo("para_brisa", (-MEIO + 1, Y_CAPO + 1, z0 + 0.5), (MEIO - 1, Y_ARCO - 1, z0 + 0.5), "vidro", grupo=g)
    g = "extra_para_brisa_dobrado"
    m.grupo(g, (0, 0, 0))
    # deitado para a frente, a dobradiça no pé: a moldura de 9 px de comprido em cima do capô (y 17)
    zf = Z_PAINEL - 9
    for ld, x0 in (("e", -MEIO + 2), ("d", MEIO - 3)):
        m.cubo(f"dobrado_coluna_{ld}", (x0, Y_CAPO, zf), (x0 + 1, Y_CAPO + 1, Z_PAINEL), "pintura", grupo=g)
    m.cubo("dobrado_ponta", (-MEIO + 3, Y_CAPO, zf), (MEIO - 3, Y_CAPO + 1, zf + 1), "pintura", grupo=g)
    m.cubo("dobrado_pe", (-MEIO + 3, Y_CAPO, Z_PAINEL - 1), (MEIO - 3, Y_CAPO + 1, Z_PAINEL), "pintura", grupo=g)
    m.cubo("vidro_dobrado", (-MEIO + 3, Y_CAPO + 0.5, zf + 1), (MEIO - 3, Y_CAPO + 0.5, Z_PAINEL - 1), "vidro", grupo=g)


def santo_antonio(m):
    """O santo-antônio de tubo (os dois pés em cima dos lados e a barra de cima): um acessório (o tubo fino não entra na altura da
    base: a colisão dele é a do perfil com o acessório)."""
    g = "extra_santo_antonio"
    m.grupo(g, (0, 0, 0))
    for ld, x0 in (("e", -MEIO), ("d", MEIO - 1)):
        m.cubo(f"arco_pe_{ld}", (x0, Y_LADO, 4), (x0 + 1, Y_ARCO, 5), "aco_escuro", grupo=g)
    m.cubo("arco_alto", (-MEIO + 1, Y_ARCO - 1, 4), (MEIO - 1, Y_ARCO, 5), "aco_escuro", grupo=g)


def capota(m):
    """A capota de lona: o teto e os lados por fora do santo-antônio (meio px para fora: não brigam com os tubos), a cortina de
    trás. Presa na moldura do para-brisa em pé."""
    g = "extra_capota"
    m.grupo(g, (0, 0, 0))
    gc.seg(m, "capota_teto", (-MEIO - 0.5, Y_ARCO, Z_PAINEL), (MEIO + 0.5, Y_ARCO + 1, Z_TRAS + 0.5), "lona", grupo=g, passo=22)
    for ld, x0, x1 in (("e", -MEIO - 0.5, -MEIO), ("d", MEIO, MEIO + 0.5)):
        gc.seg(m, f"capota_lado_{ld}", (x0, Y_LADO, Z_PAINEL + 1), (x1, Y_ARCO, Z_TRAS + 0.5), "lona", grupo=g, passo=22)
    m.cubo("capota_tras", (-MEIO, Y_LADO, Z_TRAS), (MEIO, Y_ARCO, Z_TRAS + 0.5), "lona", grupo=g)


def galoes(m):
    """Os dois galões de combustível presos atrás, de cada lado do estepe (pintados da cor do jipe)."""
    g = "extra_galoes"
    m.grupo(g, (0, 0, 0))
    for ld, x0 in (("e", -12), ("d", 7)):
        # meio px fora da parede (a cinta): a face da frente não briga com a da lanterna
        m.cubo(f"galao_{ld}", (x0, 9, Z_TRAS + 0.5), (x0 + 5, 18, Z_TRAS + 3.5), "pintura", grupo=g)
        m.cubo(f"galao_alca_{ld}", (x0 + 1, 18, Z_TRAS + 1.5), (x0 + 4, 19, Z_TRAS + 2.5), "aco_escuro", grupo=g)


def carregado(m):
    """O JIPE CARREGADO (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.3, `viaturas_carregadas`, MI 39): a chance 0 (o
    lugar liga, NaBase4C; os nomes depois dos de antes):
    - a ANTENA DE CHICOTE ("transmissao_antena"): a base no para-choque de trás, o tubo de 1 px dobrado em arco para a frente, a ponta presa no
      gancho do capô (nada solto no ar);
    - as FERRAMENTAS DE SAPA ("sapa_ferramentas"): a pá e a picareta presas na lateral esquerda pelas duas presilhas (o cabo de madeira);
    - o JIPE AMBULÂNCIA ("socorro_macas": o suporte de tubo atrás com as 2 macas de lona atravessadas, sem o santo-antônio; "socorro_cruz": o
      quadrado branco com a cruz vermelha nos lados da caçamba e no capô)."""
    madeira = "cor:8A6A44"
    g = "extra_transmissao_antena"
    m.grupo(g, (0, 0, 0))
    m.cubo("antena_base", (10, 7, Z_TRAS + 2), (12, 9, Z_TRAS + 4), "aco_escuro", grupo=g)
    m.cubo("antena_pe", (10.5, 9, Z_TRAS + 2.5), (11.5, 30, Z_TRAS + 3.5), "aco_escuro", grupo=g)
    # o arco: o tubo deitado por cima da caçamba até a frente, descendo até o gancho do capô
    m.cubo("antena_arco", (10.5, 30, -24), (11.5, 31, Z_TRAS + 3.5), "aco_escuro", grupo=g)
    m.cubo("antena_desce", (10.5, Y_CAPO + 1, -24), (11.5, 30, -23), "aco_escuro", grupo=g)
    m.cubo("antena_gancho", (10, Y_CAPO, -25), (12, Y_CAPO + 1, -22), "aco_escuro", grupo=g)
    g = "extra_sapa_ferramentas"
    m.grupo(g, (0, 0, 0))
    x0 = -MEIO - 1.5
    # entre as rodas, na frente do para-lama de trás (a aba amassada não encosta nelas); a pá e a picareta sem dividir plano
    m.cubo("sapa_pa_cabo", (x0, 11, -9), (x0 + 1, 12, 2), madeira, grupo=g)
    m.cubo("sapa_pa_lamina", (x0, 9.5, 2), (x0 + 1, 13.5, 6.5), "aco", grupo=g)
    m.cubo("sapa_picareta_cabo", (x0, 14, -8), (x0 + 1, 15, 9), madeira, grupo=g)
    m.cubo("sapa_picareta_cabeca", (x0, 12, 9), (x0 + 1, 17, 10), "aco", grupo=g)
    for k, z in enumerate((-6, 7)):
        m.cubo(f"sapa_presilha_{k}", (-MEIO - 0.5, 10.5, z), (-MEIO, 15.5, z + 1), "aco_escuro", grupo=g)
        m.cubo(f"sapa_presilha_fora_{k}", (x0 - 0.5, 10.5, z), (x0, 15.5, z + 1), "aco_escuro", grupo=g)
    g = "extra_socorro_macas"
    m.grupo(g, (0, 0, 0))
    for ld, x0 in (("e", -MEIO + 1), ("d", MEIO - 2)):
        m.cubo(f"macas_pe_{ld}", (x0, Y_LADO, 4), (x0 + 1, 27, 5), "aco_escuro", grupo=g)
        m.cubo(f"macas_pe_t_{ld}", (x0, Y_LADO, Z_TRAS - 2), (x0 + 1, 27, Z_TRAS - 1), "aco_escuro", grupo=g)
        m.cubo(f"macas_trav_{ld}", (x0, 26, 5), (x0 + 1, 27, Z_TRAS - 2), "aco_escuro", grupo=g)
    for k, (z0, y) in enumerate(((7, 27), (17, 27))):
        m.cubo(f"maca_{k}", (-MEIO - 2, y, z0), (MEIO + 2, y + 1, z0 + 7), "cor:4E5A3C", grupo=g)
        for j, x in enumerate((-MEIO - 2, MEIO + 1)):
            m.cubo(f"maca_cabo_{k}{j}", (x, y + 1, z0), (x + 1, y + 2, z0 + 7), "aco", grupo=g)
    g = "extra_socorro_cruz"
    m.grupo(g, (0, 0, 0))
    cruz = "cor:E2E0D8+cruz:B02A22:5"
    m.cubo("cruz_e", (-MEIO - 0.3, 9, 6), (-MEIO - 0.3, 16, 13), "nada", faces={"o": cruz}, grupo=g)
    m.cubo("cruz_d", (MEIO + 0.3, 9, 6), (MEIO + 0.3, 16, 13), "nada", faces={"l": cruz}, grupo=g)
    m.cubo("cruz_capo", (-4, Y_CAPO + 0.3, -29), (4, Y_CAPO + 0.3, -21), "nada", faces={"c": cruz}, grupo=g)


def numeros(m):
    """Os três números pintados (um de cada vez): nos lados da caçamba, no para-choque, no capô."""
    g = "extra_numero_a"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_a_e", g, "o", -MEIO, ((9, 15), (0, 12)), "214")
    mil.numero(m, "numero_a_d", g, "l", MEIO, ((9, 15), (0, 12)), "214")
    g = "extra_numero_b"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_b", g, "n", -34, ((-13, -3), (3.5, 8.5)), "08", mil.TINTA_AMARELA)
    g = "extra_numero_c"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_c", g, "c", Y_CAPO, ((-8, 8), (-29, -18)), "45")


def modelo():
    m = gc.Modelo("jipe")
    m.amassa = META["amassa"]
    m.pos_pintura = mil.camuflagem
    # a traseira não amassa: o estepe e os galões presos nela ficariam soltos no ar com a parede batida para dentro
    m.permitidas = {"traseira": ("normal",)}

    # ---------------------------------------------------------------- a frente
    m.cubo("para_choque_f", (-14, 3, -34), (14, 9, -32), "pintura", faces={"s": "chassi"}, zona="frente")
    # o capô: a tampa (2 px) desde a ponta e o corpo atrás da frente; a frente em blocos de 2 px (os faróis, a grade, os enchimentos),
    # todos na ponta (z -32): a frente batida os empurra juntos (lab/amassados.py, ponta), como a lataria dos carros
    m.cubo("capo_tampa", (-10, 15, -32), (10, Y_CAPO, Z_PAINEL), "pintura", faces={"b": "chassi"}, zona="frente")
    m.cubo("capo", (-10, 8, -30), (10, 15, Z_PAINEL), "pintura", faces={"b": "chassi", "n": "chassi"}, zona="frente")
    m.cubo("grade", (-6, 9, -32), (6, 15, -30), "pintura", faces={"n": GRADE, "s": "nada"}, zona="frente")
    m.cubo("grade_baixo", (-6, 8, -32), (6, 9, -30), "pintura", faces={"s": "nada"}, zona="frente")
    for ld, x0 in (("e", -10), ("d", 6)):
        m.cubo(f"farol_{ld}", (x0, 11, -32), (x0 + 4, 14, -30), "pintura", faces={"n": "farol", "s": "nada"}, zona="frente")
        m.cubo(f"farol_baixo_{ld}", (x0, 8, -32), (x0 + 4, 11, -30), "pintura", faces={"s": "nada"}, zona="frente")
        m.cubo(f"farol_cima_{ld}", (x0, 14, -32), (x0 + 4, 15, -30), "pintura", faces={"s": "nada"}, zona="frente")
    # os para-lamas chatos da frente (por cima da roda da frente, até a parede do painel) e o vão do motor embaixo do capô
    # (na ponta, z -32: a frente batida os empurra junto com a grade; o alto em 14, acima da caixa de roda)
    for ld, x0, x1 in (("e", -15, -10), ("d", 10, 15)):
        m.cubo(f"para_lama_{ld}", (x0, 12, -32), (x1, 14, Z_PAINEL), "pintura", faces={"b": "chassi"}, zona="frente")
        m.cubo(f"para_lama_frente_{ld}", (x0, 9, -32), (x1, 12, -30), "pintura", faces={"s": "chassi"}, zona="frente")
    m.cubo("motor", (-9, 6, -30), (9, 8, -17), "motor")
    # a parede do painel (o pé do para-brisa)
    m.cubo("painel_frente", (-MEIO + 1, Y_PISO + 1, Z_PAINEL), (MEIO - 1, Y_CAPO, Z_PAINEL + 1), "pintura", faces={"s": "interior"})

    # ---------------------------------------------------------------- a caçamba aberta
    m.cubo("assoalho", (-MEIO + 1, Y_PISO, Z_PAINEL), (MEIO - 1, Y_PISO + 1, Z_TRAS), "chassi", faces={"c": "interior"})
    m.grupo("porta_esquerda", (-MEIO, 12, -12))
    m.grupo("porta_direita", (MEIO, 12, -12))
    lado(m, "coluna_frente", Z_PAINEL, -12, Y_PISO, Y_LADO)
    lado(m, "meia_porta", -12, -1, Y_PISO + 1, 15, grupo="porta_LADO")
    lado(m, "lado", -1, Z_TRAS, Y_PISO, Y_LADO)
    m.cubo("parede_tras", (-MEIO + 1, Y_PISO + 1, Z_TRAS - 1), (MEIO - 1, Y_LADO, Z_TRAS), "pintura", faces={"n": "interior"}, zona="traseira")
    # as abas dos para-lamas de trás (por cima do arco)
    for ld, x0, x1 in (("e", -15, -MEIO), ("d", MEIO, 15)):
        m.cubo(f"aba_tras_{ld}", (x0, 13, EIXOS[1] - 7), (x1, 14, EIXOS[1] + 7), "pintura", zona=f"lado_{ld}")
    # as lanternas e os para-choques de trás (os dois pedaços, o estepe no meio)
    for ld, x0 in (("e", -11), ("d", 8)):
        m.cubo(f"lanterna_{ld}", (x0, 13, Z_TRAS), (x0 + 3, 15, Z_TRAS + 1), "aco_escuro", faces={"s": "lanterna"}, zona="traseira")
    for ld, x0, x1 in (("e", -13, -6), ("d", 6, 13)):
        m.cubo(f"para_choque_t_{ld}", (x0, 3, Z_TRAS), (x1, 7, Z_TRAS + 2), "pintura", faces={"n": "chassi"}, zona="traseira")
    # o estepe preso na parede de trás (sem zona: não amassa com ela)
    m.cubo("estepe", (-5, 5, Z_TRAS), (5, 17, Z_TRAS + 3), "pneu", faces={"s": "roda", "n": "roda"})
    m.cubo("estepe_suporte", (-1, 10, Z_TRAS + 3), (1, 12, Z_TRAS + 4), "aco_escuro")

    # ---------------------------------------------------------------- por dentro
    gc.bancos(m, Y_PISO + 1, -6, None, MEIO)
    # o banco de trás, mais estreito que o dos carros (as rodas de trás entram na caçamba dos lados)
    m.cubo("banco_tras", (-9, Y_PISO + 1, 12), (9, Y_PISO + 5, 17), "interior")
    m.cubo("encosto_tras", (-9, Y_PISO + 5, 16), (9, Y_PISO + 10, 18), "interior")
    m.cubo("volante", (-9, 14, -11), (-4, 18, -10), "plastico")

    # ---------------------------------------------------------------- embaixo: o chassi e os eixos
    gc.seg(m, "longarina_e", (-8, 4, -31), (-5, 7, Z_TRAS), "chassi", passo=16)
    gc.seg(m, "longarina_d", (5, 4, -31), (8, 7, Z_TRAS), "chassi", passo=16)
    for i, z in enumerate(EIXOS):
        m.cubo(f"eixo_{i}", (-10, 5, z - 1), (-8, 7, z + 1), "chassi")
        m.cubo(f"eixo_d_{i}", (8, 5, z - 1), (10, 7, z + 1), "chassi")
        m.cubo(f"diferencial_{i}", (-3, 3, z - 2), (3, 7, z + 2), "chassi")

    # ---------------------------------------------------------------- os acessórios
    para_brisa(m)
    santo_antonio(m)
    capota(m)
    galoes(m)
    numeros(m)
    carregado(m)
    m.grupo("porta_malas", (0, 0, 0))
    gc.rodas_eixos(m, X_RODA, list(EIXOS), raio=RAIO, largura=5)
    # a caixa de roda da frente fica abaixo do para-lama (as faces de trás dividiam o plano z -15) e do alto do pneu
    for c in m.cubos:
        if c["nome"].startswith("caixa_de_roda_0"):
            c["ate"][1] = 11.5
    return m


META["notas"] = (
    "JIPE (M4A4): 66 x 30 px; a altura da base 17 (a borda da caçamba); o santo-antônio e o para-brisa a 26, a capota a 27. Abrem as duas MEIAS-PORTAS (a dobradiça na "
    "frente, em z -12; y 8..15); a parede de trás é fixa (o estepe preso nela): o porta_malas é um grupo vazio. Rodas de raio 6 "
    "(eixos -22 e 19). Os extras: para_brisa e para_brisa_dobrado (no máximo um), santo_antonio, capota (só com o para-brisa em pé), galoes, "
    "numero_a/b/c (no máximo um). Amassa: frente (o para-choque, a grade, o capô, os para-lamas, os faróis), lado_e/lado_d (os "
    "lados e as meias-portas); a traseira não (m.permitidas: o estepe preso nela); sem teto. A camuflagem: as "
    "variantes 1 e 2 da pintura 2 (_militar.camuflagem)."
)
