# -*- coding: utf-8 -*-
"""A ESCAVADEIRA HIDRÁULICA DE ESTEIRAS (a decoração parte 3, a onda 3, a frente 3C, 31/10/2026; a linha `escavadeira_hidraulica` da lista,
IN 37 ⚑: a máquina que diz "mina"). Proposta do agente; a palavra final é a foto no jogo. Nenhuma letra nem nome de marca; o número da
frota pintado no contrapeso (a resposta 1 do dono: os números valem).

- O MATERIAL RODANTE (fixo): as duas ESTEIRAS (as sapatas com as garras, os roletes, a roda motriz atrás e a guia na frente), o chassi do
  meio e o anel de giro;
- a CASA (o grupo "casa", que gira em volta do eixo do anel: a base 9, Mecanismo.Base9.giroCasa): a plataforma, a CABINE à esquerda da
  lança (os vidros em volta), o capô do motor com a grade, o CONTRAPESO atrás, a caixa de ferramentas à direita, o escapamento;
- a LANÇA ("junta_lanca", filha da casa, com o pivô no pé dela), o BRAÇO ("junta_braco", filho da lança, na ponta dela) e a CAÇAMBA
  ("junta_cacamba", filha do braço, na ponta dele; a caçamba mesmo no "falta_0": a escavadeira SEM A CAÇAMBA tem só os pinos), cada um com
  o cilindro hidráulico de cromo enferrujado. No arquivo, desenhados em linha reta para a frente (-z) e GIRADOS na pose de descanso
  (ROT_*): o jogo soma a junta do Mecanismo por cima (a conta em Java é a Escavadeiras, com os mesmos números: o Frente3CTest confere
  com este .bbmodel);
- os ACESSÓRIOS (a chance da ficha é 0: quem liga é o lugar, NaMineradora3C): a LANÇA PARTIDA (os tocos dos cilindros arrancados na
  frente da casa e a chapa rasgada no pé da lança) e o NÚMERO DA FROTA (as dezenas "frota_d0" a "frota_d9" e as unidades "frota_u0" a
  "frota_u9", nos dois lados e atrás no contrapeso).

Medidas: as esteiras 74 x 54 px (4,6 x 3,4 m), a cabine a 48 px (3 m); a lança 92 px, o braço 46, a caçamba ~22 (o alcance de ~9 m:
dentro do RAIO de 10 m). A colisão é a do material rodante e da casa sem girar (a lança, o braço e a caçamba são só desenho: foraDaCaixa,
como a lança do reach stacker). Não amassa. Não tem portas.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

L = 37                       # o meio comprimento (as esteiras e o contrapeso)
X_ESTEIRA = (15, 27)         # as esteiras: |x| de 15 a 27
Y_ESTEIRA = 14
PIVO_CASA = (0, 18, 0)
X_LANCA = 4                  # a lança um pouco à direita do meio (a cabine fica à esquerda)
PIVO_LANCA = (X_LANCA, 26, -16)
L_LANCA = 92
L_BRACO = 46
PIVO_BRACO = (X_LANCA, 26, -16 - L_LANCA)
PIVO_CACAMBA = (X_LANCA, 26, -16 - L_LANCA - L_BRACO)
# a pose do arquivo (o descanso alto): a lança a 38 graus, o braço -118 sobre ela, a caçamba -52 sobre o braço (graus; o positivo sobe a ponta
# da frente). A Escavadeiras (Java) usa os mesmos.
ROT_LANCA = 38.0
ROT_BRACO = -118.0
ROT_CACAMBA = -52.0
TINTA = "2E2C28"
FORA = 0.3

META = {
    "tipo": "ESCAVADEIRA_HIDRAULICA",
    "categoria": "MAQUINA",
    "comprimento": 2 * L,
    "largura": 2 * X_ESTEIRA[1],
    "perfil": [[-L, -22, Y_ESTEIRA], [-22, L, 48]],
    "alturaMaxima": 48,
    "eixoFrente": -24,
    "eixoTras": 24,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 36.0,
    "amassa": False,
    "fundoSemRodas": 0,
    "foraDaCaixa": ["junta_lanca"],
    "extras": dict({"lanca_partida": 0.0}, **{f"frota_{p}{d}": 0.0 for p in "du" for d in range(10)}),
}


def numero(m, nome, grupo, face, plano, retangulo, digito):
    """Um algarismo pintado a FORA px da face (o molde do caminhao_fora_de_estrada.numero)."""
    eixo = {"l": 0, "o": 0, "n": 2, "s": 2}[face]
    sinal = 1 if face in ("l", "s") else -1
    p = plano + sinal * FORA
    outros = [i for i in range(3) if i != eixo]
    de = [0.0, 0.0, 0.0]
    ate = [0.0, 0.0, 0.0]
    de[eixo] = ate[eixo] = p
    for i, (a, b) in zip(outros, retangulo):
        de[i], ate[i] = a, b
    faces = {f: "nada" for f in "nslocb"}
    faces[face] = f"nada+numero:{TINTA}:{digito}"
    m.cubo(nome, tuple(de), tuple(ate), "nada", faces=faces, grupo=grupo)


def esteiras(m):
    for ld, s in (("e", -1), ("d", 1)):
        xa, xb = sorted((s * X_ESTEIRA[0], s * X_ESTEIRA[1]))
        # a esteira: a correia de sapatas por cima, por baixo e nas pontas; o quadro do meio com os roletes
        gc.seg(m, f"esteira_cima_{ld}", (xa, Y_ESTEIRA - 3, -L + 6), (xb, Y_ESTEIRA, L - 6), "esteira", passo=34)
        gc.seg(m, f"esteira_baixo_{ld}", (xa, 0, -L + 8), (xb, 3, L - 8), "esteira", passo=34)
        m.cubo(f"esteira_frente_{ld}", (xa, 2, -L), (xb, Y_ESTEIRA - 2, -L + 6), "esteira")
        m.cubo(f"esteira_tras_{ld}", (xa, 2, L - 6), (xb, Y_ESTEIRA - 2, L), "esteira")
        m.cubo(f"esteira_frente_baixo_{ld}", (xa + 0.1, 1, -L + 4), (xb - 0.1, 3, -L + 8), "esteira")
        m.cubo(f"esteira_tras_baixo_{ld}", (xa + 0.1, 1, L - 8), (xb - 0.1, 3, L - 4), "esteira")
        xq = (xa + 2, xb - 2)
        gc.seg(m, f"quadro_{ld}", (xq[0], 3, -L + 6), (xq[1], Y_ESTEIRA - 3, L - 6), "pintura", {"l": "aco_escuro", "o": "aco_escuro"},
               passo=34)
        for k, z in enumerate(range(-L + 10, L - 8, 9)):
            xr = xb + 0.2 if s > 0 else xa - 0.2
            m.cubo(f"rolete_{ld}{k}", (min(xr, xr + s * 0.6), 3, z), (max(xr, xr + s * 0.6), 6, z + 4), "aco_escuro")
        # a roda motriz atrás (os dentes) e a guia na frente
        xr0, xr1 = (xb, xb + 1) if s > 0 else (xa - 1, xa)
        m.cubo(f"motriz_{ld}", (xr0, 4, L - 9), (xr1, 12, L - 1), "aco", faces={"l": "roda_raios", "o": "roda_raios"})
        m.cubo(f"guia_{ld}", (xr0, 4, -L + 1), (xr1, 11, -L + 8), "aco_escuro")
    m.cubo("chassi_meio", (-15, 6, -18), (15, 15, 18), "pintura", faces={"b": "aco_escuro"})
    m.cubo("anel_de_giro", (-11, 15, -11), (11, 18, 11), "aco_escuro")


def casa(m):
    m.grupo("casa", PIVO_CASA)
    g = "casa"
    m.cubo("plataforma", (-24, 18, -22), (24, 22, 30), "pintura", faces={"b": "aco_escuro"}, grupo=g)
    # a cabine à esquerda da lança: a base, os vidros, o teto
    m.cubo("cabine_base", (-24, 22, -22), (-8, 26, -2), "pintura", grupo=g)
    m.cubo("cabine_vidro", (-24, 26, -22), (-8, 46, -2), "pintura",
           faces={"n": "vidro", "o": "vidro", "l": "vidro", "s": "pintura", "c": "nada", "b": "nada"}, grupo=g)
    m.cubo("cabine_teto", (-24.5, 46, -22.5), (-7.5, 48, -1.5), "pintura", faces={"b": "interior"}, grupo=g)
    m.cubo("cabine_banco", (-20, 26, -10), (-12, 31, -4), "banco", grupo=g)
    m.cubo("cabine_painel", (-22, 26, -21), (-10, 30, -18), "interior", grupo=g)
    # a caixa de ferramentas e o tanque à direita da lança
    m.cubo("caixa_direita", (10, 22, -22), (24, 32, 4), "pintura", faces={"n": "pintura+faixa:2E2C28:7:8"}, grupo=g)
    # o capô do motor (a grade dos lados), o contrapeso atrás
    m.cubo("capo", (-24, 22, 4), (24, 36, 28), "pintura", faces={"l": "grade", "o": "grade", "c": "pintura"}, grupo=g)
    m.cubo("contrapeso", (-23.8, 16, 28), (23.8, 36, L), "pintura", faces={"s": "pintura+listras:2E2C28", "b": "aco_escuro"}, grupo=g)
    m.cubo("escapamento", (14, 36, 14), (17, 44, 17), "aco_escuro", grupo=g)
    m.cubo("filtro", (-6, 36, 10), (2, 40, 18), "aco", grupo=g)
    # o pé da lança: as duas orelhas na frente da casa
    for ld, x in (("e", X_LANCA - 6), ("d", X_LANCA + 4)):
        m.cubo(f"orelha_{ld}", (x, 20, -22.2), (x + 2, 30, -12), "aco_escuro", grupo=g)
    # os tocos dos cilindros arrancados (a lança partida)
    m.grupo("extra_lanca_partida", PIVO_CASA, pai="casa")
    for ld, x in (("e", X_LANCA - 5), ("d", X_LANCA + 3)):
        m.grupo(f"toco_{ld}", (x + 1, 22, -22), pai="extra_lanca_partida", rotacao=(58, 0, 0))
        m.cubo(f"toco_camisa_{ld}", (x, 20, -36), (x + 2, 24, -22), "aco_escuro", grupo=f"toco_{ld}")
        m.cubo(f"toco_ponta_{ld}", (x - 0.5, 19.5, -38), (x + 2.5, 24.5, -36), "lasca", grupo=f"toco_{ld}")
    # o número da frota no contrapeso: os dois lados e atrás
    lados = {"d": ((29, 32), (33, 36)), "u": ((33, 36), (29, 32))}
    for pos in "du":
        for d in range(10):
            gr = f"extra_frota_{pos}{d}"
            m.grupo(gr, PIVO_CASA, pai="casa")
            ze, zd = lados[pos]
            numero(m, f"frota_{pos}{d}_e", gr, "o", -24, ((24, 32), (ze[0] - 0.5, ze[1] + 0.5)), d)
            numero(m, f"frota_{pos}{d}_d", gr, "l", 24, ((24, 32), (zd[0] - 0.5, zd[1] + 0.5)), d)
            xs = (1, 5) if pos == "d" else (-5, -1)
            numero(m, f"frota_{pos}{d}_t", gr, "s", L, (xs, (26, 33)), d)


def lanca(m):
    """A lança, o braço e a caçamba, em linha reta para a frente no arquivo (cada grupo girado na pose de descanso)."""
    x0, x1 = X_LANCA - 4, X_LANCA + 4
    y = PIVO_LANCA[1]
    m.grupo("junta_lanca", PIVO_LANCA, pai="casa", rotacao=(ROT_LANCA, 0, 0))
    gc.seg(m, "lanca", (x0, y - 5, PIVO_BRACO[2]), (x1, y + 5, PIVO_LANCA[2] + 2), "pintura", {"b": "pintura"}, grupo="junta_lanca", passo=32)
    m.cubo("lanca_pe", (x0 - 1, y - 6, PIVO_LANCA[2] - 4), (x1 + 1, y + 6, PIVO_LANCA[2] + 4), "aco_escuro", grupo="junta_lanca")
    # os cilindros de levantar (por baixo) e o do braço (por cima), a camisa pintada e a haste de cromo velho
    for ld, x in (("e", x0 - 2), ("d", x1)):
        m.cubo(f"lanca_cilindro_{ld}", (x, y - 9, -58), (x + 2, y - 5, -22), "pintura", grupo="junta_lanca")
        m.cubo(f"lanca_haste_{ld}", (x + 0.5, y - 8.5, -76), (x + 1.5, y - 5.5, -58), "aco", grupo="junta_lanca")
    m.cubo("braco_cilindro", (X_LANCA - 1.5, y + 5, -90), (X_LANCA + 1.5, y + 9, -52), "pintura", grupo="junta_lanca")
    m.cubo("braco_haste", (X_LANCA - 1, y + 5.5, -106), (X_LANCA + 1, y + 8.5, -90), "aco", grupo="junta_lanca")
    m.cubo("lanca_tubos", (x0 + 0.5, y + 5, -60), (x0 + 2, y + 6, -24), "borracha", grupo="junta_lanca")
    # o braço
    m.grupo("junta_braco", PIVO_BRACO, pai="junta_lanca", rotacao=(ROT_BRACO, 0, 0))
    gc.seg(m, "braco", (x0 + 1, y - 4, PIVO_CACAMBA[2]), (x1 - 1, y + 4, PIVO_BRACO[2] + 3), "pintura", grupo="junta_braco", passo=24)
    m.cubo("braco_pe", (x0, y - 5, PIVO_BRACO[2] - 3), (x1, y + 5, PIVO_BRACO[2] + 4), "aco_escuro", grupo="junta_braco")
    m.cubo("cacamba_cilindro", (X_LANCA - 1.5, y + 4, -146), (X_LANCA + 1.5, y + 7, -114), "pintura", grupo="junta_braco")
    m.cubo("cacamba_haste", (X_LANCA - 1, y + 4.5, -154), (X_LANCA + 1, y + 6.5, -146), "aco", grupo="junta_braco")
    m.cubo("braco_ponta", (x0, y - 3, PIVO_CACAMBA[2] - 2), (x1, y + 3, PIVO_CACAMBA[2] + 2), "aco_escuro", grupo="junta_braco")
    # a caçamba (no falta_0: sem ela, ficam os pinos da ponta do braço)
    m.grupo("junta_cacamba", PIVO_CACAMBA, pai="junta_braco", rotacao=(ROT_CACAMBA, 0, 0))
    m.grupo("falta_0", PIVO_CACAMBA, pai="junta_cacamba")
    z0 = PIVO_CACAMBA[2]
    g = "falta_0"
    xa, xb = X_LANCA - 8, X_LANCA + 8
    m.cubo("cacamba_costas", (xa, y - 8, z0 - 4), (xb, y + 4, z0 + 1), "pintura", faces={"n": "aco_escuro"}, grupo=g)
    m.cubo("cacamba_fundo", (xa, y - 8, z0 - 20), (xb, y - 6, z0 - 4), "pintura", faces={"c": "aco_escuro"}, grupo=g)
    for ld, x in (("e", xa), ("d", xb - 1)):
        m.cubo(f"cacamba_lado_{ld}", (x, y - 6, z0 - 20), (x + 1, y + 2, z0 - 4), "pintura", faces={"l" if ld == "e" else "o": "aco_escuro"},
               grupo=g)
    m.cubo("cacamba_labio", (xa, y - 8, z0 - 22), (xb, y - 5, z0 - 20), "aco_escuro", grupo=g)
    for k in range(5):
        xd = xa + 1 + k * 3
        m.cubo(f"dente_{k}", (xd, y - 8, z0 - 25), (xd + 2, y - 6, z0 - 22), "aco", grupo=g)


def modelo():
    m = gc.Modelo("escavadeira_hidraulica", lado=512)
    m.amassa = False
    esteiras(m)
    casa(m)
    lanca(m)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
