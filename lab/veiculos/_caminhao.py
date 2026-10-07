# -*- coding: utf-8 -*-
"""AJUDA dos CAMINHÕES (caminhao_bau.py, caminhao_tanque.py, caminhao_aberto.py e basculante.py, nesta pasta):
a cabine avançada comum e as peças de baixo que todos têm. O "_" do nome: o gerador não lê este arquivo como
um veículo (lab/gera_carros.py, tipos_de_lab_veiculos).

A CABINE AVANÇADA (a frente chata, o motor embaixo dela, como os caminhões médios e pesados da cidade): o
para-choque, a frente com a grade e os faróis, o para-brisa grande, a testeira, o teto; a roda da frente fica
EMBAIXO DA PORTA (a porta começa acima do arco) e os degraus logo atrás da roda. Por dentro: o assoalho, o
túnel do motor, o painel, o volante e os dois bancos (só aparecem sem o vidro ou com a porta aberta).

O CHASSI: as longarinas até a traseira, os eixos com os tambores de freio (sem as rodas, o caminhão desce até
o fundo dos tambores: FUNDO, o "fundoSemRodas" do META) e o diferencial nos eixos de tração; o tanque de
diesel (lado esquerdo), as baterias (lado direito), os para-barros atrás do último eixo e o para-choque de
trás contra a entrada por baixo, com as faixas de alerta e as lanternas por cima.

Os ACESSÓRIOS que variam de um caminhão para outro (os grupos extra_*, que o jogo liga ou desliga): os
espelhos (o braço com o espelho, para fora da largura; quebram) e o quebra-sol em cima do para-brisa.

As convenções são as de lab/gera_carros.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita do
veículo em +X, o chão em y = 0, o meio em x = z = 0. A cabine pinta com a cor 1 ("pintura"); a carroceria
de cada caminhão, com a cor 2 ("pintura2").
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
if os.path.dirname(_AQUI) not in sys.path:
    sys.path.insert(0, os.path.dirname(_AQUI))
import gera_carros as gc  # noqa: E402

MEIO = 20           # a meia largura (40 px = 2,5 m)
ALTO = 46           # o teto da cabine (2,9 m)
RAIO = 8            # a roda (1,0 m de diâmetro)
X_RODA = 17         # o meio da roda de fora (o pneu de 14,5 a 19,5: dentro da largura)
LARGURA_RODA = 5
FUNDO = 5           # o fundo dos tambores de freio: sem as rodas, o caminhão desce até aqui
Y_PISO = 17         # o assoalho da cabine e o pé da porta (o alto do arco da roda: 2 x RAIO + 1)
Y_CINTURA = 29      # onde começa o vidro da porta
Y_BRISA = 26        # o pé do para-brisa
Y_TESTEIRA = 42     # o alto do para-brisa e do vidro da porta

# as faixas de alerta do para-choque de trás (o branco sujo e o vermelho), pintura fixa: não tinge
FAIXAS_ALERTA = "cor:D2CFC6+listras:A23A2E"


def lados():
    """Os dois lados: o nome ("e", "d"), o sinal do x, o x do painel de 1 px, a face de dentro e a zona."""
    return (("e", -1, -MEIO, "l", "lado_e"), ("d", 1, MEIO - 1, "o", "lado_d"))


def cabine(m, L, z_tras, eixo, grade="escada"):
    """A cabine avançada: o para-choque na frente do veículo (z = -L), a face da cabine em -L + 2, a parede de
    trás em z_tras; a roda da frente (eixo) embaixo da porta. As portas: "porta_esquerda" e "porta_direita",
    com a dobradiça na frente da porta (como as dos carros). 'grade': o material da face da grade ("escada", as
    barras deitadas; "grade_aco", a tela), para os tipos não terem a mesma cara."""
    zf = -L                     # a frente do para-choque
    zc = -L + 2                 # a face da cabine (o para-choque fica 2 px à frente)
    zp0 = eixo - RAIO           # a porta: da frente do arco...
    zp1 = eixo + RAIO           # ...ao fim dele (a roda inteira embaixo da porta)
    # --- a frente: o para-choque (com as pontas dobrando para os lados) e, 1 px à frente do para-brisa, a frente
    # de baixo: todas as peças dela começam no mesmo plano (zg), a ponta que os amassados empurram junta: os
    # painéis na cor, os faróis e as setas âmbar nos cantos de baixo e a grade (as barras claras na face da
    # frente; entre elas, transparente, aparece o fundo escuro, a face de trás do mesmo cubo)
    zg = zc - 1
    m.cubo("para_choque_f", (-MEIO, FUNDO, zf), (MEIO, 11, zc), "plastico", zona="frente")
    for lado, sx, x, interno, zona in lados():
        m.cubo(f"para_choque_ponta_{lado}", (x, FUNDO, zc), (x + 1, 11, zc + 2), "plastico", faces={interno: "chassi"}, zona="frente")
    frente = [("frente_baixo", -MEIO, MEIO, 11, 12, "pintura"), ("frente_faixa", -MEIO, MEIO, 15, 16, "pintura"),
              ("frente_meio", -13, 13, 12, 15, "pintura"), ("frente_alto", -MEIO, MEIO, Y_BRISA - 1, Y_BRISA, "pintura")]
    for lado, sx, x, interno, zona in lados():
        a = -1 if lado == "e" else 1
        frente += [(f"frente_canto_{lado}", min(a * MEIO, a * (MEIO - 1)), max(a * MEIO, a * (MEIO - 1)), 12, 15, "pintura"),
                   (f"seta_{lado}", min(a * (MEIO - 1), a * (MEIO - 2)), max(a * (MEIO - 1), a * (MEIO - 2)), 12, 15, "luz:C8862A"),
                   (f"farol_{lado}", min(a * (MEIO - 2), a * 13), max(a * (MEIO - 2), a * 13), 12, 15, "farol"),
                   (f"frente_lado_{lado}", min(a * MEIO, a * 14), max(a * MEIO, a * 14), 16, Y_BRISA - 1, "pintura")]
    for nome, x0, x1, y0, y1, mat in frente:
        m.cubo(nome, (x0, y0, zg), (x1, y1, zc), mat, faces={"s": "interior"} if mat == "pintura" else None, zona="frente")
    # a grade vazada mostra, 1 px atrás, o RADIADOR (fora das zonas: a frente batida arranca ou dobra a grade e ele
    # aparece; o dono, 07/10/2026: "o motor/radiador expostos"); o assoalho, o túnel e o painel começam atrás dele
    m.cubo("grade", (-14, 16, zg), (14, Y_BRISA - 1, zc), "plastico", faces={"n": grade, "s": "nada"}, zona="frente")
    m.cubo("radiador", (-14, 16, zc + 1), (14, Y_BRISA - 1, zc + 2), "aco_escuro", faces={"n": "radiador", "s": "nada"})
    # o para-brisa é da zona da frente: a frente batida trinca ou estoura o dela (lab/amassados.py, frente_reta)
    m.cubo("para_brisa", (-MEIO + 1, Y_BRISA, zc + 0.5), (MEIO - 1, Y_TESTEIRA, zc + 0.5), "vidro", zona="frente")
    # --- a faixa de cima (a zona do teto, como a dos carros): a testeira em cima do para-brisa e o teto
    m.cubo("testeira", (-MEIO + 1, Y_TESTEIRA, zc), (MEIO - 1, ALTO - 1, zc + 1), "pintura", faces={"s": "interior"}, zona="teto")
    m.cubo("teto_cabine", (-MEIO, ALTO - 1, zc), (MEIO, ALTO, z_tras), "pintura", faces={"b": "interior"}, zona="teto")
    m.cubo("parede_cabine", (-MEIO + 1, Y_PISO, z_tras - 1), (MEIO - 1, ALTO - 1, z_tras), "pintura", faces={"n": "interior"})
    # --- os lados: o canto da frente (embaixo, até o pé do para-brisa, é da zona da frente; a coluna do
    # para-brisa, do lado; a faixa de cima, do teto), a porta, o painel atrás da porta e os degraus
    m.grupo("porta_esquerda", (-MEIO, 30, zp0))
    m.grupo("porta_direita", (MEIO, 30, zp0))
    for lado, sx, x, interno, zona in lados():
        gp = "porta_esquerda" if lado == "e" else "porta_direita"
        f = {interno: "interior"}
        m.cubo(f"canto_baixo_{lado}", (x, 11, zc), (x + 1, Y_BRISA, zp0), "pintura", faces=f, zona="frente")
        m.cubo(f"canto_{lado}", (x, Y_BRISA, zc), (x + 1, Y_TESTEIRA, zp0), "pintura", faces=f, zona=zona)
        m.cubo(f"canto_alto_{lado}", (x, Y_TESTEIRA, zc), (x + 1, ALTO - 1, zp0), "pintura", faces=f, zona="teto")
        m.cubo(f"porta_{lado}", (x, Y_PISO, zp0), (x + 1, Y_CINTURA, zp1), "pintura", faces=f, grupo=gp, zona=zona)
        m.cubo(f"porta_coluna_f_{lado}", (x, Y_CINTURA, zp0), (x + 1, Y_TESTEIRA, zp0 + 1), "pintura", faces=f, grupo=gp, zona=zona)
        m.cubo(f"porta_coluna_t_{lado}", (x, Y_CINTURA, zp1 - 1), (x + 1, Y_TESTEIRA, zp1), "pintura", faces=f, grupo=gp, zona=zona)
        m.cubo(f"porta_alto_{lado}", (x, Y_TESTEIRA, zp0), (x + 1, ALTO - 1, zp1), "pintura", faces=f, grupo=gp, zona="teto")
        xv = x + 0.5
        m.cubo(f"porta_vidro_{lado}", (xv, Y_CINTURA, zp0 + 1), (xv, Y_TESTEIRA, zp1 - 1), "vidro", grupo=gp)
        m.cubo(f"cabine_lado_{lado}", (x, Y_PISO, zp1), (x + 1, Y_TESTEIRA, z_tras), "pintura", faces=f, zona=zona)
        m.cubo(f"cabine_lado_alto_{lado}", (x, Y_TESTEIRA, zp1), (x + 1, ALTO - 1, z_tras), "pintura", faces=f, zona="teto")
        # os degraus, atrás da roda: a chapa escura do fundo e os dois pisos de aço
        xd = -MEIO + 2 if lado == "e" else MEIO - 3
        m.cubo(f"degraus_fundo_{lado}", (xd, FUNDO, zp1 + 1), (xd + 1, Y_PISO, z_tras), "chassi")
        xp0, xp1 = (-MEIO, -MEIO + 2) if lado == "e" else (MEIO - 2, MEIO)
        for k, y in enumerate((FUNDO, 11)):
            m.cubo(f"degrau_{k}{lado}", (xp0, y, zp1 + 1), (xp1, y + 1, z_tras), "aco_escuro")
    # --- por dentro: o assoalho, o túnel do motor, o painel, o volante e os bancos
    m.cubo("assoalho_cabine", (-MEIO + 1, Y_PISO - 1, zc + 2), (MEIO - 1, Y_PISO, z_tras - 1), "chassi", faces={"c": "interior"})
    m.cubo("tunel_motor", (-5, Y_PISO, zc + 2), (5, 22, z_tras - 9), "interior")
    m.cubo("painel", (-MEIO + 1, 24, zc + 2), (MEIO - 1, 29, zc + 5), "interior")
    m.cubo("volante", (-15, 28, zc + 6), (-7, 35, zc + 7), "plastico")
    m.cubo("coluna_volante", (-12, 27, zc + 5), (-10, 30, zc + 6), "plastico")
    for nome, x0, x1 in (("motorista", -MEIO + 3, -6), ("passageiro", 6, MEIO - 3)):
        m.cubo(f"base_{nome}", (x0 + 2, Y_PISO, z_tras - 12), (x1 - 2, 23, z_tras - 6), "chassi")
        m.cubo(f"banco_{nome}", (x0, 23, z_tras - 13), (x1, 27, z_tras - 5), "banco")
        m.cubo(f"encosto_{nome}", (x0, 27, z_tras - 5), (x1, 39, z_tras - 3), "banco")


def chassi(m, z0, z1, y0=10, y1=16, nome="longarina"):
    """As duas longarinas do chassi (de z0 a z1), entre as rodas de dentro; em pedaços de 16 px (a caixa de UV
    de um cubo comprido e fino gasta muito da textura: 2 x d x (d + h))."""
    for lado, sx, x, interno, zona in lados():
        xa = -8 if lado == "e" else 5
        gc.seg(m, f"{nome}_{lado}", (xa, y0, z0), (xa + 3, y1, z1), "chassi", passo=16)


def eixo(m, i, z, tracao=False):
    """O eixo i (em z): a viga, os tambores de freio (sem as rodas, o caminhão apoia neles: FUNDO) e, nos de
    tração, o diferencial no meio."""
    m.cubo(f"eixo_{i}", (-11, 7, z - 1), (11, 9, z + 1), "chassi")
    for lado, sx, x, interno, zona in lados():
        xa, xb = (-15, -11) if lado == "e" else (11, 15)
        m.cubo(f"tambor_{i}{lado}", (xa, FUNDO, z - 3), (xb, 2 * RAIO - FUNDO, z + 3), "aco_escuro")
    if tracao:
        m.cubo(f"diferencial_{i}", (-4, FUNDO, z - 3), (4, 11, z + 3), "chassi")


def rodas(m, eixos, duplas=(), tracao=()):
    """As rodas (gera_carros.rodas_eixos: os arcos cortados, os pneus, os aros) e os eixos. A caixa de roda escura
    só fica na roda da frente (embaixo da cabine); as de trás ficam soltas embaixo da carroceria, sem caixa.
    Chamar DEPOIS dos painéis do lado (o corte dos arcos só vê os cubos que já existem)."""
    gc.rodas_eixos(m, X_RODA, eixos, raio=RAIO, largura=LARGURA_RODA, duplas=duplas)
    novos = []
    for c in m.cubos:
        if c["nome"].startswith("caixa_de_roda_"):
            if not c["nome"].startswith("caixa_de_roda_0"):
                continue
            c["de"][1] = max(c["de"][1], FUNDO)
        novos.append(c)
    m.cubos = novos
    for i, z in enumerate(eixos):
        eixo(m, i, z, i in tracao)


def tanque_diesel(m, z0, z1):
    """O tanque de diesel no lado esquerdo, entre a cabine e as rodas de trás, com as duas cintas."""
    m.cubo("tanque_diesel", (-MEIO + 1, 6, z0), (-MEIO + 7, 14, z1), "aco")
    for k, z in enumerate((z0 + 2, z1 - 3)):
        m.cubo(f"cinta_diesel_{k}", (-MEIO, 6, z), (-MEIO + 1, 14, z + 1), "aco_escuro")
        # a cinta passa por cima do tanque e vai até a longarina (x -8): sem ela o tanque ficava solto, 5 px
        # longe do chassi (a revisão de 06/10/2026)
        m.cubo(f"cinta_diesel_alto_{k}", (-MEIO, 14, z), (-8, 15, z + 1), "aco_escuro")


def baterias(m, z0, z1):
    """A caixa das baterias no lado direito, com a tampa e os dois braços até a longarina."""
    m.cubo("caixa_baterias", (MEIO - 6, 7, z0), (MEIO - 1, 13, z1), "chassi")
    m.cubo("tampa_baterias", (MEIO - 1, 7, z0), (MEIO, 13, z1), "aco_escuro")
    for k, z in enumerate((z0 + 1, z1 - 2)):
        m.cubo(f"braco_baterias_{k}", (8, 11, z), (MEIO - 6, 12, z + 1), "aco_escuro")


def para_barros(m, z):
    """Os para-barros de borracha atrás do último eixo (z: a frente deles)."""
    for lado, sx, x, interno, zona in lados():
        xa, xb = (-MEIO + 1, -MEIO + 7) if lado == "e" else (MEIO - 7, MEIO - 1)
        m.cubo(f"para_barro_{lado}", (xa, FUNDO, z), (xb, Y_PISO, z + 1), "plastico")


def para_choque_tras(m, z, y_chassi=16):
    """O para-choque de trás contra a entrada por baixo (z: a face de trás dele), com as faixas de alerta, as
    duas lanternas e a placa (lisa, sem nada escrito) por cima, e os dois suportes até o chassi."""
    m.cubo("para_choque_t", (-MEIO + 2, 6, z - 2), (MEIO - 2, 11, z), "aco_escuro", faces={"s": FAIXAS_ALERTA}, zona="traseira")
    for lado, sx, x, interno, zona in lados():
        xa = -MEIO + 3 if lado == "e" else MEIO - 9
        m.cubo(f"lanterna_{lado}", (xa, 11, z - 1), (xa + 6, 14, z), "aco_escuro", faces={"s": "lanterna"}, zona="traseira")
        xs = -9 if lado == "e" else 7
        m.cubo(f"suporte_para_choque_{lado}", (xs, 11, z - 3), (xs + 2, y_chassi, z - 1), "chassi")
    m.cubo("placa", (-4, 11, z - 1), (4, 15, z), "cor:C9C4B2", zona="traseira")


def espelhos(m, z):
    """O acessório "espelhos": os dois retrovisores grandes, presos na coluna do para-brisa por dois braços
    (z: a frente do espelho). Saem 4 px para cada lado: não entram na largura do META."""
    m.grupo("extra_espelhos", (0, 0, 0))
    for lado, sx, x, interno, zona in lados():
        xa, xb = (-MEIO - 4, -MEIO - 2) if lado == "e" else (MEIO + 2, MEIO + 4)
        m.cubo(f"espelho_{lado}", (xa, 28, z), (xb, 39, z + 2), "plastico", faces={"s": "vidro"}, grupo="extra_espelhos")
        ba, bb = (-MEIO - 2, -MEIO) if lado == "e" else (MEIO, MEIO + 2)
        for k, y in enumerate((30, 37)):
            m.cubo(f"braco_espelho_{k}{lado}", (ba, y, z), (bb, y + 1, z + 1), "aco_escuro", grupo="extra_espelhos")


def quebra_sol(m, L):
    """O acessório "quebra_sol": a aba em cima do para-brisa, na frente da testeira (até a frente do veículo)."""
    m.grupo("extra_quebra_sol", (0, 0, 0))
    m.cubo("quebra_sol", (-MEIO + 1, Y_TESTEIRA + 1, -L), (MEIO - 1, Y_TESTEIRA + 2, -L + 2), "pintura", faces={"b": "plastico"},
           grupo="extra_quebra_sol")
    for lado, sx, x, interno, zona in lados():
        xa = -MEIO + 3 if lado == "e" else MEIO - 4
        m.cubo(f"suporte_quebra_sol_{lado}", (xa, Y_TESTEIRA + 2, -L + 1), (xa + 1, ALTO - 1, -L + 2), "aco_escuro", grupo="extra_quebra_sol")


# ------------------------------------------------------------------------------------- as conferências


def medidas(m):
    """As medidas do modelo (para conferir o META): a largura e o comprimento sem os extras, a altura de cada z
    e o fundo sem as rodas. Só para a conferência (o jogo lê o META)."""
    def de_extra(g):
        while g is not None and g != "carro":
            if g.startswith("extra_"):
                return True
            g = m.pais.get(g, "carro")
        return False

    corpo = [c for c in m.cubos if not de_extra(c["grupo"])]
    xs = [c["de"][0] for c in corpo] + [c["ate"][0] for c in corpo]
    zs = [c["de"][2] for c in corpo] + [c["ate"][2] for c in corpo]
    sem_rodas = [c for c in corpo if c["grupo"] not in ("rodas", "aros")]
    return {
        "largura": max(xs) - min(xs),
        "z": (min(zs), max(zs)),
        "altura": max(c["ate"][1] for c in corpo),
        "fundoSemRodas": min(c["de"][1] for c in sem_rodas),
        "largura_com_extras": max(max(c["ate"][0] for c in m.cubos), -min(c["de"][0] for c in m.cubos)) * 2,
    }


def altura_em(m, z0, z1, com_extras=False):
    """A altura maior dos cubos que passam entre z0 e z1 (para conferir o perfil)."""
    alto = 0
    for c in m.cubos:
        g = c["grupo"]
        if not com_extras and (g.startswith("extra_") or m.pais.get(g, "carro").startswith("extra_")):
            continue
        if c["ate"][2] > z0 and c["de"][2] < z1:
            alto = max(alto, c["ate"][1])
    return alto
