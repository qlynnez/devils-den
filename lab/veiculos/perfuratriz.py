# -*- coding: utf-8 -*-
"""A PERFURATRIZ DE BANCADA (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.7, `perfuratriz`, IN 39 ⚑: o objeto que o dono
pediu): a perfuratriz de esteiras da mina a céu aberto, a que fura a malha da bancada para o desmonte. Proposta do agente, para o dono julgar.

- o CARRO DE ESTEIRA (as duas esteiras com as sapatas, os roletes, a motriz e a guia; o chassi do meio), 120 x 40 px (7,5 x 2,5 m);
- em cima: o piso de chapa, a CASA do compressor e do motor atrás (as venezianas, o escape), a CABINE do operador na frente, à esquerda (os
  vidros, a porta), o corrimão;
- a TORRE na frente (11 m: o mastro de treliça, o pé no chão, a cabeça rotativa no alto da haste, a haste descendo até o furo, o cilindro que
  levanta), na BASE 9 (Mecanismo.Base9): a "casa" (yRot, só o pé da torre: o plano em que ela cai) e a "torre" (xRot, de 0 a 90 graus: 0 em pé
  na malha de furos, 90 deitada ao longo do carro, o transporte, com a EXTENSÃO 84 que sobe o mastro, o "lance_1", 28 px, por cima da cabine
  até o descanso; a torta, caída para um lado, é a casa de lado com a torre a 15 a 30 graus);
  só desenho (o META "foraDaCaixa": a colisão é a do carro; em pé, ela sobe a 11 m: a exceção do raio, o "desenho");
- o CARROSSEL ao lado do mastro (os dois discos e o eixo) e as HASTES nele ("hastes"; sem elas, o carrossel vazio) ou deitadas no chão do lado
  ("hastes_no_chao"); a MALHA DE FUROS na frente ("malha": os furos escuros com o pó de perfuração em volta);
- as cores das frotas de mineração: o amarelo, o laranja e o branco gasto.
Não amassa; nada aceso; nada escrito (o número da frota pintado vale: "numero").
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _militar as mil  # noqa: E402

L = 60                      # o meio comprimento do carro
X_ESTEIRA = (10, 20)
Y_ESTEIRA = 14
Y_PISO = 18
PIVO_CASA = (0, Y_PISO, -58)
PIVO_TORRE = (0, 26, -63)
Z_TORRE = (-68.5, -58.5)    # o mastro (8 px de lado, um pouco à frente do carro: 0,5 px da frente do piso, nenhuma face no plano dela)
ALTO_TORRE = 176

META = {
    "tipo": "PERFURATRIZ",
    "categoria": "MAQUINA",
    "comprimento": 120,
    "largura": 40,
    "eixoFrente": -40,
    "eixoTras": 40,
    "raio": 0,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 1,
    "massa": 22.0,
    "amassa": False,
    "fundoSemRodas": 0,
    "extras": {"hastes": 0.0, "hastes_no_chao": 0.0, "malha": 0.0, "numero": 0.0},
    "foraDaCaixa": ["casa"],
    # as hastes do carrossel sobem com a torre (no "lance_1": só desenho); as do chão e a malha, no chão
    "semPerfil": ["hastes", "hastes_no_chao", "malha"],
    "desenho": 210,
    "cores": [["C8A030", 55], ["D07A2A", 30], ["D8D6CE", 15]],
    "notas": "",
}


def esteiras(m):
    for ld, s in (("e", -1), ("d", 1)):
        xa, xb = sorted((s * X_ESTEIRA[0], s * X_ESTEIRA[1]))
        gc.seg(m, f"esteira_cima_{ld}", (xa, Y_ESTEIRA - 3, -L + 6), (xb, Y_ESTEIRA, L - 6), "esteira", passo=34)
        gc.seg(m, f"esteira_baixo_{ld}", (xa, 0, -L + 8), (xb, 3, L - 8), "esteira", passo=34)
        m.cubo(f"esteira_frente_{ld}", (xa, 2, -L), (xb, Y_ESTEIRA - 2, -L + 6), "esteira")
        m.cubo(f"esteira_tras_{ld}", (xa, 2, L - 6), (xb, Y_ESTEIRA - 2, L), "esteira")
        m.cubo(f"esteira_frente_baixo_{ld}", (xa + 0.1, 1, -L + 4), (xb - 0.1, 3, -L + 8), "esteira")
        m.cubo(f"esteira_tras_baixo_{ld}", (xa + 0.1, 1, L - 8), (xb - 0.1, 3, L - 4), "esteira")
        xq = (xa + 2, xb - 2)
        gc.seg(m, f"quadro_{ld}", (xq[0], 3, -L + 6), (xq[1], Y_ESTEIRA - 3, L - 6), "pintura", {"l": "aco_escuro", "o": "aco_escuro"},
               passo=34)
        for k, z in enumerate(range(-L + 10, L - 8, 10)):
            xr = xb + 0.2 if s > 0 else xa - 0.2
            m.cubo(f"rolete_{ld}{k}", (min(xr, xr + s * 0.6), 3, z), (max(xr, xr + s * 0.6), 6, z + 4), "aco_escuro")
        xr0, xr1 = (xb, xb + 1) if s > 0 else (xa - 1, xa)
        m.cubo(f"motriz_{ld}", (xr0, 4, L - 9), (xr1, 12, L - 1), "aco", faces={"l": "roda_raios", "o": "roda_raios"})
        m.cubo(f"guia_{ld}", (xr0, 4, -L + 1), (xr1, 11, -L + 8), "aco_escuro")
    gc.seg(m, "chassi_meio", (-10, 6, -L + 8), (10, Y_PISO - 2, L - 8), "pintura", {"b": "aco_escuro"}, passo=34)


def carro(m):
    """O piso, a casa do compressor, a cabine e o corrimão."""
    gc.seg(m, "piso", (-20, Y_PISO - 2, -L + 2), (20, Y_PISO, L), "aco_escuro", {"c": "aco_escuro+listras:3A3A36"}, passo=30)
    # a casa do compressor e do motor (atrás): as venezianas dos lados, a grade de trás, o escape e o filtro
    gc.seg(m, "casa_motor", (-18, Y_PISO, 8), (18, 42, L - 2), "pintura",
           {"l": "pintura+faixa:3A3A36:6:30", "o": "pintura+faixa:3A3A36:6:30", "s": "grade_aco"}, passo=26)
    m.cubo("casa_motor_teto", (-17, 42, 10), (17, 43, L - 4), "pintura")
    for ld, x in (("e", -18.3), ("d", 18.3)):
        so = {f: "nada" for f in "nslocb"}
        so["o" if ld == "e" else "l"] = "grade_aco"
        m.cubo(f"venezianas_{ld}", (x, 24, 16), (x, 38, 44), "nada", faces=so)
    # o escape e o filtro à esquerda do mastro (deitado, ele passa por cima da casa, de x -5 a 13)
    m.cubo("escape", (-16, 43, 44), (-13, 56, 47), "aco_escuro")
    m.cubo("filtro", (-16, 43, 20), (-9, 48, 28), "aco")
    # a cabine do operador (na frente, à esquerda): as colunas, os vidros, o teto, a porta da esquerda
    c0, c1, x0, x1, y1 = -40, -14, -20, -3, 48
    m.cubo("cabine_teto", (x0, y1 - 1, c0), (x1, y1, c1), "pintura", faces={"b": "interior"})
    for k, (xa, za) in enumerate(((x0, c0), (x1 - 1, c0), (x0, c1 - 1), (x1 - 1, c1 - 1))):
        m.cubo(f"cabine_coluna_{k}", (xa, Y_PISO, za), (xa + 1, y1 - 1, za + 1), "pintura")
    m.cubo("cabine_vidro_frente", (x0 + 1, 24, c0 + 0.5), (x1 - 1, y1 - 1, c0 + 0.5), "vidro")
    m.cubo("cabine_vidro_tras", (x0 + 1, 24, c1 - 0.5), (x1 - 1, y1 - 1, c1 - 0.5), "vidro")
    m.cubo("cabine_vidro_d", (x1 - 0.5, 24, c0 + 1), (x1 - 0.5, y1 - 1, c1 - 1), "vidro")
    for nome, xa in (("cabine_baixo_frente", None), ("cabine_baixo_tras", None)):
        pass
    m.cubo("cabine_baixo_frente", (x0 + 1, Y_PISO, c0), (x1 - 1, 24, c0 + 1), "pintura", faces={"s": "interior"})
    m.cubo("cabine_baixo_tras", (x0 + 1, Y_PISO, c1 - 1), (x1 - 1, 24, c1), "pintura", faces={"n": "interior"})
    m.cubo("cabine_baixo_d", (x1 - 1, Y_PISO, c0 + 1), (x1, 24, c1 - 1), "pintura", faces={"o": "interior"})
    m.grupo("porta_esquerda", (x0, 30, c0 + 1))
    m.cubo("porta", (x0, Y_PISO, c0 + 1), (x0 + 1, 24, c1 - 1), "pintura", faces={"l": "interior"}, grupo="porta_esquerda")
    m.cubo("porta_vidro", (x0 + 0.5, 24, c0 + 1), (x0 + 0.5, y1 - 1, c1 - 1), "vidro", grupo="porta_esquerda")
    m.cubo("banco", (-15, Y_PISO, -24), (-8, 24, -17), "banco")
    m.cubo("painel", (-18, Y_PISO, -39), (-5, 28, -36), "interior")
    # o corrimão em volta do piso da frente (à direita da cabine) e a escada de subir
    # (os pés até embaixo do corrimão: nenhuma face no plano dele)
    for k, z in enumerate((-50, -30, -10)):
        m.cubo(f"corrimao_pe_{k}", (19, Y_PISO, z), (20, Y_PISO + 11, z + 1), "cor:C8A030")
    m.cubo("corrimao", (19, Y_PISO + 11, -50), (20, Y_PISO + 12, 8), "cor:C8A030")
    # a escada de subir, rente ao lado esquerdo: os dois montantes encostados no piso e na esteira (nada solto), os degraus entre eles, acima
    # dos roletes (⛑ 06/11/2026: a de antes ficava a 3 px da máquina, e o degrau de baixo no plano do rolete)
    for k, z in enumerate((-13, -4)):
        m.cubo(f"degrau_pe_{k}", (-22, 5, z), (-20, Y_PISO, z + 1), "aco_escuro")
    for k, y in enumerate((6.5, 11)):
        m.cubo(f"degrau_{k}", (-22, y, -12), (-20, y + 1, -4), "aco_escuro")
    # o berço da torre deitada (o descanso atrás, em cima da casa do motor)
    m.cubo("descanso_torre", (-5, 43, L - 8), (5, 49, L - 4), "aco_escuro")


def torre(m):
    """A torre na base 9: a casa (o pé, yRot) e a torre (xRot), em pé no arquivo."""
    m.grupo("casa", PIVO_CASA)
    # a mesa em cima do piso (de antes, no plano de baixo dele)
    m.cubo("mesa_torre", (-8, Y_PISO, -L + 2), (8, Y_PISO + 4, -L + 6), "aco_escuro", grupo="casa")
    m.cubo("braco_torre", (-6, 20, -L - 2), (6, 30, -L + 2), "pintura", grupo="casa")
    m.grupo("torre", PIVO_TORRE, pai="casa")
    # o mastro inteiro no "lance_1", filho da torre: deitada (torre 90), a EXTENSÃO da base 9 o sobe por cima da cabine e da casa do
    # motor até o descanso (o eixo z da torre deitada é o de pé do mundo)
    m.grupo("lance_1", PIVO_TORRE, pai="torre")
    za, zb = Z_TORRE
    # o pé no chão (o centralizador) e o mastro de treliça: os quatro cantos e as faces de grade
    m.cubo("torre_pe", (-6, 0, za - 2), (6, 6, zb + 2), "aco_escuro", grupo="lance_1")
    for k, (x0, z0) in enumerate(((-4, za), (2.5, za), (-4, zb - 1.5), (2.5, zb - 1.5))):
        gc.seg(m, f"torre_canto_{k}", (x0, 6, z0), (x0 + 1.5, ALTO_TORRE, z0 + 1.5), "pintura", grupo="lance_1", passo=30)
    so = {f: "nada" for f in "nslocb"}
    for ld, x, face in (("e", -4, "o"), ("d", 4, "l")):
        f = dict(so)
        f[face] = "grade_aco"
        gc.seg(m, f"torre_grade_{ld}", (x, 6, za + 1.5), (x, ALTO_TORRE - 2, zb - 1.5), "nada", faces=f, grupo="lance_1", passo=30)
    for k, (z, face) in enumerate(((za, "n"), (zb, "s"))):
        f = dict(so)
        f[face] = "grade_aco"
        m.cubo(f"torre_grade_f{k}", (-2.5, 6, z), (2.5, ALTO_TORRE - 2, z), "nada", faces=f, grupo="lance_1")
    m.cubo("torre_topo", (-5, ALTO_TORRE, za - 1), (5, ALTO_TORRE + 4, zb + 1), "aco_escuro", grupo="lance_1")
    m.cubo("torre_polia", (-1, ALTO_TORRE + 4, za + 2), (1, ALTO_TORRE + 8, zb - 2), "aco", grupo="lance_1")
    # a cabeça rotativa (na frente do mastro, a 7 m) e a haste descendo até o pé
    m.cubo("cabeca", (-5, 112, za - 6), (5, 126, za + 1), "aco_escuro", grupo="lance_1")
    m.cubo("cabeca_motor", (-3, 126, za - 5), (3, 132, za - 0.5), "pintura", grupo="lance_1")
    m.cubo("haste", (-1, 2, za - 3.5), (1, 112, za - 1.5), "aco", grupo="lance_1")
    # o cilindro que levanta a torre (do braço até o meio do mastro, preso nela)
    m.cubo("torre_cilindro", (-1.5, 30, zb - 0.5), (1.5, 70, zb + 3), "aco", grupo="lance_1")
    # o carrossel (à direita do mastro): os dois discos e o eixo
    for k, y in enumerate((50, 146)):
        m.cubo(f"carrossel_disco_{k}", (5, y, za - 1), (13, y + 2, zb + 1), "aco_escuro", grupo="lance_1")
    m.cubo("carrossel_eixo", (8.5, 52, za + 3.5), (9.5, 146, zb - 3.5), "aco_escuro", grupo="lance_1")
    for k, y in enumerate((60, 136)):
        # o braço entra no mastro (x 2,5): preso nele, sem face no plano da grade (x 4)
        m.cubo(f"carrossel_braco_{k}", (2.5, y, za + 3), (8.5, y + 2, za + 5), "aco_escuro", grupo="lance_1")
    g = "extra_hastes"
    m.grupo(g, (0, 0, 0), pai="lance_1")
    for k, (x0, z0) in enumerate(((5.5, za + 0.5), (10.5, za + 0.5), (5.5, zb - 2.5), (10.5, zb - 2.5), (5.5, za + 3.5))):
        m.cubo(f"haste_carrossel_{k}", (x0, 52, z0), (x0 + 2, 146, z0 + 2), "aco", grupo=g)


def chao(m):
    """O que fica no chão: as hastes deitadas do lado direito e a malha de furos na frente (o furo escuro com o pó em volta)."""
    g = "extra_hastes_no_chao"
    m.grupo(g, (0, 0, 0))
    for k, (x0, z0, z1) in enumerate(((24, -44, 50), (27, -40, 54), (30, -46, 48), (25.5, -42, 52))):
        y0 = 0 if k < 3 else 2
        gc.seg(m, f"haste_chao_{k}", (x0, y0, z0), (x0 + 2, y0 + 2, z1), "aco", grupo=g, passo=32)
    g = "extra_malha"
    m.grupo(g, (0, 0, 0))
    for k, (x, z) in enumerate(((-20, -86), (0, -92), (20, -86), (-10, -108), (12, -110), (-28, -104))):
        m.cubo(f"po_{k}", (x - 4, 0, z - 4), (x + 4, 0.8, z + 4), "cor:A89C88", grupo=g)
        m.cubo(f"po_alto_{k}", (x - 2.5, 0.8, z - 2.5), (x + 2.5, 1.4, z + 2.5), "cor:B4A894", grupo=g)
        m.cubo(f"furo_{k}", (x - 1, 1.4, z - 1), (x + 1, 1.45, z + 1), "cor:141412", grupo=g)


def numero(m):
    g = "extra_numero"
    m.grupo(g, (0, 0, 0))
    mil.numero(m, "numero_e", g, "o", -18, ((26, 36), (46, 56)), "14", "2A2A2A")
    mil.numero(m, "numero_d", g, "l", 18, ((26, 36), (46, 56)), "14", "2A2A2A")


def modelo():
    m = gc.Modelo("perfuratriz", lado=512)
    m.amassa = False
    esteiras(m)
    carro(m)
    torre(m)
    chao(m)
    numero(m)
    gc.grupos_vazios(m, "porta_direita", "porta_malas", "rodas", "aros")
    return m


META["notas"] = (
    "PERFURATRIZ (a frente 4C): o carro de esteira de z -60 a 60 (as esteiras de |x| 10 a 20), o piso em y 18, a casa do motor de z 8 a 58, a "
    "cabine de -40 a -14; a casa (pivô (0, 18, -58)) e a torre (pivô (0, 26, -63)): em pé no arquivo, o mastro de z -68 a -58 até y 176; "
    "a torre 90 a deita para trás, no descanso. Só desenho (foraDaCaixa casa). Não amassa."
)
