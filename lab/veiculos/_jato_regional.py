# -*- coding: utf-8 -*-
"""AJUDA da família JATO_REGIONAL (M4A2c, 08/10/2026: o NACIONAL). O "_" do nome: o gerador não lê este arquivo como um veículo
(lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são os aviao_jr_*.py desta pasta.

O pedido do dono (08/10/2026, docs/design/01-capitulo-1-ambientacao.md, "Os ajustes vistos pelo dono, e o pedido do M4A2"): os aviões
comerciais por tipo de voo (o intermunicipal, o NACIONAL e o internacional), com as cores e os modelos variados, a ferrugem, os
amassados e a destruição literal. O plano (docs/design/estudos/m4a2/plano.md, 3.1 e 8.3, M4A2c) e a crítica dele (critica.md: vale
onde diverge): o jato_regional, a classe E175/E190 (sem marca nem nome), asa baixa, 2 jatos debaixo da asa, a cauda convencional, 2
comprimentos e a ESCADA EMBUTIDA na porta 1 (em 50% das portas abertas). Tudo aqui é proposta do agente; a palavra final é a foto no
jogo.

*** AS MEDIDAS (o manual de planejamento de aeroporto do E190, APM 1901, rev. 21, 27/05/2022, seção 02; o plano manda conferir no
manual do fabricante antes de modelar) ***
- o E190: 36,24 m de comprimento, 28,72 de envergadura, 10,57 de altura; a bitola 5,94; o trem do nariz a 4,13 m da ponta e o
  principal 13,83 m atrás dele; a porta 1E com a beira da frente a 4,27 m da ponta, 0,85 x 1,89 m, a SOLEIRA a 2,59 m do chão (a
  tabela 2.2); a nacele a 0,49 m do chão; as portas de trás a 27,60 m da ponta; o profundor com 12,08 m; a seção da fuselagem 3,01 x
  3,35 m, o piso a 0,94 + 0,14 m da barriga; a cabine 2 + 2;
- o E175 (o plano, 3.1): 31,7 x 26,0 x 9,7 m.
⛑ 08/10/2026, a TRAVA DE COERÊNCIA: o estudo dos tipos (docs/design/estudos/m4a2/estudo-tipos.md, linhas 18 e 77) diz a soleira
"~2,0-2,3" m, abaixo da escada do pátio (2,51 a 3,79 m: NoAeroporto.lancaPara); o manual diz 2,59 m (a tabela 2.2, as 6 linhas de
peso). Vale o manual (o plano manda conferir nele), e a soleira daqui é 2,5625 m (41 px): DENTRO da faixa da escada do pátio. O plano
(6.4) diz que o jato_regional só tem a escada parada; quem decide é o dono (a pergunta está no doc 13, "A família nacional").

*** A FAMÍLIA ***
As SEÇÕES (o mesmo jeito do jato_medio, lab/veiculos/_aviao.py): o nariz (9,6 m: o radome, a cabine, a porta 1E e as primeiras
janelas), os tonéis curtos (2,25 m, 3 janelas: o E175 tem 1 na frente e 1 atrás da asa, o E190, 2 e 2), o tonel da asa (5,25 m), a
cauda (12,4 m), a deriva, os 2 profundores, as 2 ASAS (uma peça só por lado, da raiz à ponta: o papel ASA_EXT, a ponta arrancada ou
torta na ponta e a ruptura na raiz) e os 2 motores. O E175 tem 12 seções e o E190, 14. A mesma asa e a mesma deriva nos dois
comprimentos (como o jato_medio: o E190 de verdade tem a asa de 28,7 m e a deriva mais alta; aqui, os dois com as do E175).
Cada seção cabe na esfera de 10 m (o ALCANCE 11). As janelas ficam a cada 12 px no espaço do avião (o z múltiplo de 12): por isso o
tonel da asa tem 84 px (o tonel de trás fica a 120 do da frente) e as juntas do nariz e da cauda caem no z = 6 (módulo 12).

*** O QUE VEM DO _aviao.py ***
A regra técnica toda (as placas, o anel, a cinta, o vidro, o desgaste do dono "Mais fina e menos", o destroço, a fuligem do
queimado, os amassados, a meia escala das peças planas): esta família só põe a GEOMETRIA dela. As funções do _aviao.py que leem as
medidas do jato_medio direto (o nariz, os tonéis, a cauda, as asas, o motor, o trem) têm a versão daqui; as formas dos amassados
(_aviao.forma_propria: as cavernas no raio R - T, a carenagem aberta no R_NACELE) rodam com o raio desta família (_geometria), e as
peças novas delas que têm as medidas do jato_medio (o fundo do cone arrancado, o prato e a antena do radar) são refeitas no perfil
desta família (tampas_no_perfil; ⛑ 08/10/2026, a revisão), sem os planos de dentro que a forma deixa sem a placa (sem_orfaos).
"""
import contextlib
import copy
import math
import os
import sys

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
_RAIZ = os.path.dirname(_LAB)

# ⚠ as constantes vêm ANTES do import do _aviao (o mesmo aviso do _aviao.py e do _trem.py: o gerador, rodando como script, lê esta
# pasta de novo durante o import, e o _aviao ainda está pela metade). Nada abaixo usa o _aviao fora de uma função.
FAMILIA = "jato_regional"
SIGLA = "jr"
R = 25.5            # o raio de fora da fuselagem (Ø 51 px = 3,19 m: a seção de verdade é 3,01 x 3,35, a "bolha dupla")
T = 2               # a grossura das placas do casco (a do jato_medio)
N = 30              # as placas da volta (a do jato_medio: a cinta e as cavernas do _aviao usam o N)
Y_EIXO = 50         # a altura do eixo da fuselagem acima do chão (D0): a soleira a 41 px (2,5625 m; o APM do E190: 2,59)
SOLEIRA = -9.0      # o piso da cabine e a soleira das portas, do eixo (o piso fica abaixo do meio: a bolha de baixo é o porão)
Y_JANELA = 7.0      # o meio das janelas, do eixo (1,0 m acima do piso)
PASSO_JANELA = 12   # uma janela a cada 12 px (0,75 m)
PONTA = 12          # a ponta de cada seção que vira a ruptura (px)
# os comprimentos das seções do casco (px): o E175 (2 tonéis) tem 507 px (31,69 m) e o E190 (4 tonéis), 579 (36,19 m)
L_NARIZ, L_TONEL, L_TONEL_ASA, L_CAUDA = 153, 36, 84, 198
# os tonéis à frente e atrás da asa, por quantos tonéis o avião tem (o E190 alonga dos dois lados da asa)
TONEIS = {2: (1, 1), 4: (2, 2)}
# a asa (uma peça por lado): a raiz em s = 16 (dentro da fuselagem), a ponta em s = 204 (12,75 m; a ponta curva leva a 13,0: a
# envergadura do E175, 26,0 m); s ao longo do plano do diedro; o bordo de ataque com 28 graus de flecha
DIEDRO = 5.0
Y_RAIZ = 34.0       # o plano da corda na raiz, do chão (a asa baixa: 16 px abaixo do eixo)
S_RAIZ, S_PONTA = 16, 204
LE_RAIZ, TE_RAIZ = -41.0, 41.0
FLECHA = 28.0
CORDA_PONTA = 21.0
T_ASA = 8
# o motor (a nacele de 1,5 x 3,3 m) e o trem
X_MOTOR, Y_MOTOR, Z_MOTOR = 64.0, 19.0, -24.0
R_NACELE = 12.0
X_PRINCIPAL, Z_PRINCIPAL = 46.0, 22.0
RAIO_PRINCIPAL, RAIO_NARIZ = 8, 5
D_TREM_NARIZ = 66   # o trem do nariz a 66 px (4,13 m) da ponta
# a porta 1E (e a 1D, do serviço, do outro lado): a beira da frente a 68 px da ponta (4,27 m), 14 de largo, 30 de alto
D_PORTA, L_PORTA, ALTO_PORTA = 68, 14, 30
# o profundor (10,5 m de envergadura; o diedro de 6 graus) e a deriva (o topo a 9,75 m do chão)
DIEDRO_P = 6.0
Y_PROFUNDOR = 8.0   # o plano do profundor na raiz, do eixo
# a escada embutida: o ângulo dela (graus, do chão) e os degraus
ANGULO_DA_ESCADA = 48.0
DEGRAUS = 10
# as massas (o centro de massa da pose pelos 3 apoios: PoseNosApoios; relativas, como as do jato_medio)
MASSAS = {"nariz": 30.0, "tonel": 7.0, "tonel_asa": 20.0, "cauda": 18.0, "deriva": 3.5, "profundor": 1.5, "asa": 12.0, "motor": 4.0}
# as referências (o plano, 3.1; o APM): C x E x A do E175 e o C do E190 (m); a tolerância do teste, 3% (o plano, 8.3)
REFERENCIA = {"E175": (31.68, 26.00, 9.73), "E190": (36.24,)}

if _LAB not in sys.path:
    sys.path.insert(0, _LAB)
if _AQUI not in sys.path:
    sys.path.insert(0, _AQUI)
import _aviao as av  # noqa: E402
import gera_carros as gc  # noqa: E402

TIPOS = ("aviao_jr_nariz", "aviao_jr_tonel_a", "aviao_jr_tonel_b", "aviao_jr_tonel_asa", "aviao_jr_cauda", "aviao_jr_deriva",
         "aviao_jr_profundor", "aviao_jr_asa", "aviao_jr_motor")


# ============================================================================================= a geometria desta família


@contextlib.contextmanager
def _geometria():
    """As formas dos amassados do _aviao (forma_propria) leem o R, o T, o N e o R_NACELE do jato_medio direto (as cavernas à mostra no
    raio R - T, a carenagem aberta do motor no R_NACELE): rodam com os desta família, e voltam no fim."""
    antes = (av.R, av.T, av.N, av.R_NACELE)
    av.R, av.T, av.N, av.R_NACELE = R, T, N, R_NACELE
    try:
        yield
    finally:
        av.R, av.T, av.N, av.R_NACELE = antes


def forma_propria(pecas, zona, forma, m, meio):
    """As formas dos amassados (o FORMAS_AVIAO do lab/amassados.py e o _aviao.forma_propria), com o raio desta família, e as TAMPAS
    no perfil dela (tampas_no_perfil), sem os planos de dentro que a forma deixou sem a placa (sem_orfaos)."""
    with _geometria():
        final = av.forma_propria(pecas, zona, forma, m, meio)
    return tampas_no_perfil(sem_orfaos(pecas, final), m.papel)


def sem_orfaos(pecas, final):
    """⛑ 08/10/2026 (a revisão do M4A2c): o cone arrancado do _aviao.forma_propria tira as peças que começam a 32 px do fim (o z do
    "de" de cada uma), e no cone desta família 13 planos de dentro do anel cone15 (a metade de baixo) começam ~0,2 px antes da placa
    deles: a placa saía e o plano de dentro, escuro, ficava pendurado 7 px atrás do corte (uma aba escura debaixo da cauda arrancada;
    no jato_medio, nenhum). Aqui o plano de dentro sai junto com a placa que a forma tirou (só a que estava nas peças da zona)."""
    antes = {c["nome"] for c in pecas}
    ficam = {c["nome"] for c in final}
    return [c for c in final if not (c["nome"].endswith("_dentro") and c["nome"][:-len("_dentro")] in antes
                                     and c["nome"][:-len("_dentro")] not in ficam)]


def quadrado_no_perfil(perfil, d, z0, z1, meia_x=None, meia_y=None):
    """O quadrado (de, até) que cabe no perfil (a distância, o raio de fora, o centro do eixo) de z0 a z1, com o z0 à distância d do
    começo do perfil: o canto a T/2 por dentro do raio de fora (dentro da grossura das placas) no menor raio do pedaço e o meio no
    centro do eixo (em meio px). 'meia_x' e 'meia_y': a meia largura e a meia altura, se menores (a antena do radar)."""
    r = min(_perfil_em(perfil, d)[0], _perfil_em(perfil, d + (z1 - z0))[0])
    c = _perfil_em(perfil, d + (z1 - z0) / 2)[1]
    meia = math.floor((r - T / 2) / math.sqrt(2))
    mx = meia if meia_x is None else min(meia, meia_x)
    my = meia if meia_y is None else min(meia, meia_y)
    yc = round(c * 2) / 2
    return [-mx, yc - my, z0], [mx, yc + my, z1]


def tampas_no_perfil(pecas, papel):
    """⛑ 08/10/2026 (a revisão do M4A2c): as peças novas das formas do _aviao.forma_propria têm as medidas do jato_medio (o fundo do
    cone arrancado, um quadrado de 20 px de y 4 a 24, e o prato do radar, de 22 px): no cone da cauda desta família o fundo saía
    ~5 px para fora do casco (uma aba escura em volta da cauda arrancada) e o prato do radar, ~0,8 px para fora do radome. Aqui elas
    são refeitas no perfil desta família (quadrado_no_perfil), no mesmo z, com as mesmas faces; o _aviao.py não muda (o jato_medio
    fica byte a byte). O NacionalTest confere (asTampasDasFormasFicamDentroDoCasco)."""
    for c in pecas:
        nome = c["nome"]
        if papel == "cauda" and nome == "fundo_do_cone":
            z = c["de"][2]
            c["de"], c["ate"] = quadrado_no_perfil(PERFIL_CAUDA, z + L_CAUDA / 2, z, z)
        elif papel == "nariz" and nome in ("radar", "radar_antena"):
            # a antena fica menor que o prato, na frente dele (a do jato_medio: 12 x 10 px, o prato de 22): aqui 10 x 8
            z0, z1 = c["de"][2], c["ate"][2]
            antena = nome == "radar_antena"
            c["de"], c["ate"] = quadrado_no_perfil(PERFIL_NARIZ, z0 + L_NARIZ / 2, z0, z1, 5 if antena else None, 4 if antena else None)
    return pecas


def regra():
    """A geometria do desgaste desta família (as chances são as do _aviao.GRAUS, iguais para todas: "O desgaste" do doc 13)."""
    return av.RegraDoDesgaste(raio=R, lado=10.0, cada_placa=5, passo_z=24, fontes_y=(-4.0, 14.0), limiar_do_destroco=0.51,
                              raio_da_nacele=R_NACELE, alcance_da_fuligem=150.0)


def preparar(m, papel):
    """As chaves de todo tipo de avião (_aviao.preparar) com a geometria desta família: a forma dos amassados, o desgaste e a altura
    das janelas."""
    av.preparar(m, papel)
    m.forma_propria = forma_propria
    m.desgaste = regra()
    m.arte.y_janela = Y_JANELA
    return m


def barra_entre(m, nome, p0, p1, grosso, largo, faces, grupo="carro", **marcas):
    """Uma barra (a perna de uma escada, a prancha do escorregador) de p0 a p1, no plano x-y (z do p0), girada em z: o y da peça ao
    longo dela (o comprimento inteiro), o x da peça (a face "l") para cima e para fora, o z de lado ('largo')."""
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    e = av.unit(p1 - p0)
    n = np.array([e[1], -e[0], 0.0])
    if n[1] < 0:
        n = -n
        e = -e
    L = int(round(float(np.linalg.norm(p1 - p0))))
    Rm = np.column_stack([n, e, [0.0, 0.0, 1.0]])
    return av.peca(m, nome, (p0 + p1) / 2, (grosso, L, largo), Rm, faces, grupo, **marcas)


# ============================================================================================================== o nariz

# o perfil do nariz (a distância da ponta, o raio de fora, o centro do eixo; px): o do jato_medio em 0,81 (o diâmetro), o radome que
# desce ~0,45 m
PERFIL_NARIZ = ((0, 1.6, -7.3), (2.5, 5.7, -6.9), (7.5, 10.5, -5.7), (14, 15.0, -4.2), (22, 19.0, -2.8), (32, 22.3, -1.5), (43, 24.5, -0.6),
                (54, 25.4, -0.2), (65, R, 0.0))
# os vidros da cabine: (de, até) da ponta e (de, até) do ângulo (graus a partir do alto, + à direita)
CABINE = ((23, 30, 2, 26), (23, 30, -26, -2), (27, 33, 30, 52), (27, 33, -52, -30), (34, 40, 46, 64), (34, 40, -64, -46))
# as janelas do nariz, da ponta: o z do avião múltiplo de 12 (a junta de trás do nariz cai no z = 6, módulo 12)
JANELAS_NARIZ = (87, 99, 111, 123, 135, 147)
# a porta do porão da frente (só a linha, do lado direito: o APM, a 6,82 m da ponta)
PORAO_NARIZ = (105, 122, -22.0, -11.0)


def _angulo_do_nariz(P, z_ponta):
    d = P[..., 2] - z_ponta
    cy = np.interp(d, [p[0] for p in PERFIL_NARIZ], [p[2] for p in PERFIL_NARIZ])
    return d, np.degrees(np.arctan2(P[..., 0], P[..., 1] - cy))


def cabine_furo(P, z_ponta):
    d, ang = _angulo_do_nariz(P, z_ponta)
    f = np.zeros(P.shape[:2], bool)
    for d0, d1, a0, a1 in CABINE:
        f |= (d >= d0) & (d <= d1) & (ang >= a0) & (ang <= a1)
    return f


def cabine_moldura(P, z_ponta):
    d, ang = _angulo_do_nariz(P, z_ponta)
    mo = np.zeros(P.shape[:2], bool)
    for d0, d1, a0, a1 in CABINE:
        mo |= (d >= d0 - 1.0) & (d <= d1 + 1.0) & (ang >= a0 - 3) & (ang <= a1 + 3)
    return mo


def padroes_do_casco(z_min=None):
    """As VARIANTES da pintura 2 do casco (as mesmas do jato_medio: 1 a faixa das janelas, 2 a baixa larga com a barriga), pelo y do
    ponto (do eixo), na altura das janelas desta família; no nariz, a faixa só atrás da cabine (z_min)."""
    def atras(P):
        return np.ones(P.shape[:2], bool) if z_min is None else P[..., 2] >= z_min
    return [lambda P: atras(P) & (P[..., 1] >= Y_JANELA - 4.5) & (P[..., 1] <= Y_JANELA + 4.5) & (np.abs(P[..., 0]) > 4),
            lambda P: P[..., 1] <= 1.0]


def porta(z_ponta):
    """O vão da porta 1E (e da 1D): (z0, z1, y0, y1), do eixo."""
    return (z_ponta + D_PORTA, z_ponta + D_PORTA + L_PORTA, SOLEIRA, SOLEIRA + ALTO_PORTA)


def nariz(nome):
    """O NARIZ (9,6 m): o radome, a cabine com os vidros, o anel reto com as portas 1E e 1D (abrem: os grupos "porta_esquerda" e
    "porta_direita", a dobradiça na frente), as primeiras janelas, a linha da porta do porão, o trem do nariz (o acessório "trem", e o
    quebrado), o escorregador, a ESCADA EMBUTIDA (o acessório "escada_embutida", da soleira da porta 1E ao chão) e a cinta de trás. A
    origem: o eixo, no meio do comprimento."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "nariz")
    zp = -L_NARIZ / 2
    zt = L_NARIZ / 2
    a = m.arte
    vao = porta(zp)
    a.portas = [vao + (-1,), vao + (1,)]
    a.janelas = [zp + d for d in JANELAS_NARIZ]
    a.contornos = [(zp + PORAO_NARIZ[0], zp + PORAO_NARIZ[1], PORAO_NARIZ[2], PORAO_NARIZ[3], 1)]
    a.furos = [lambda P: cabine_furo(P, zp)]
    a.molduras = [lambda P: cabine_moldura(P, zp)]
    a.padroes = padroes_do_casco(zp + 37)
    cascos = []
    perfil = av.subdividir(PERFIL_NARIZ)
    fim_do_cone = PERFIL_NARIZ[-1][0]
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 15 if max(r0, r1) < 11 else N
        zona = (lambda k, z0, z1, d1=d1, n=n: "frente" if d1 <= 43 else ("teto" if (k * 360.0 / n) % 360 <= 36 or (k * 360.0 / n) % 360 >= 324
                                                                          else None))
        cascos += av.anel(m, f"cone{i}_", zp + d0, zp + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="b")
    av.peca(m, "radome_ponta", (0, PERFIL_NARIZ[0][2], zp + 0.5), (3, 3, 1), None, {"n": "casco"}, zona="frente", pintavel=True)
    # o anel reto: cortado na porta e na ponta de trás (a ruptura); começa 1 px dentro do cone (cobre a fresta da junta)
    d0 = fim_do_cone - 1
    cortes = av.faixas_de_z(L_NARIZ - d0, [D_PORTA - d0, D_PORTA + L_PORTA - d0, L_NARIZ - PONTA - d0])
    # as placas que o vão da porta pega (o ângulo da placa, ± a meia largura dela, contra o ângulo da soleira e do alto da porta)
    a_baixo = math.degrees(math.acos(max(-1.0, min(1.0, vao[2] / R))))
    a_cima = math.degrees(math.acos(max(-1.0, min(1.0, vao[3] / R))))
    meio_passo = 180.0 / N + 1
    porta_k = {k for k in range(N) if a_cima - meio_passo <= k * 360.0 / N <= a_baixo + meio_passo
               or 360 - a_baixo - meio_passo <= k * 360.0 / N <= 360 - a_cima + meio_passo}

    def zona(k, z0, z1):
        return av.zona_do_casco(k, z0, z1, None, zt - PONTA)

    feitas = av.anel(m, "reto_", zp + d0, zt, R, R, 0, 0, cortes=cortes, zona_de=zona, ancora="b")
    for c in feitas:
        z_meio = (c["de"][2] + c["ate"][2]) / 2
        if c["k"] in porta_k and vao[0] <= z_meio <= vao[1]:
            lado = -1 if c["k"] * 360.0 / N > 180 else 1
            P, _ = av.pontos_da_face(c, "c")
            dentro, _ = av.contorno(P, vao[0], vao[1], vao[2], vao[3], lado)
            if dentro.any():
                p = copy.deepcopy(c)
                p["nome"] = c["nome"] + "_porta"
                p["grupo"] = "porta_esquerda" if lado < 0 else "porta_direita"
                p["porta"] = vao + (lado,)
                p["zona"] = None
                m.cubos.append(p)
                cascos.append(p)
            if dentro.all():
                m.cubos.remove(c)
                continue
            c["em_volta_da_porta"] = True
        cascos.append(c)
    y_meio = SOLEIRA + ALTO_PORTA / 2
    xm = math.sqrt(R ** 2 - y_meio ** 2)
    m.grupo("porta_esquerda", (-xm, y_meio, zp + D_PORTA))
    m.grupo("porta_direita", (xm, y_meio, zp + D_PORTA))
    for c in cascos:
        c["pintavel"] = True
    av.vidros(m, [c for c in cascos if c in m.cubos])
    piso(m, zp + 32, zt)
    poltronas(m, zp + 86, zt)
    av.peca(m, "divisoria", (0, SOLEIRA + 13, zp + 46), (28, 26, 0), None, {"n": "interior_aviao"})
    av.peca(m, "painel", (0, SOLEIRA + 8, zp + 27), (18, 5, 4), None, {"c": "interior_aviao", "n": "interior_aviao", "s": "interior_aviao"})
    av.cinta(m, zt, r=R, lado="tras")
    trem_do_nariz(m, zp + D_TREM_NARIZ)
    escorregador(m, vao)
    escada_embutida(m, vao)
    av.grupos_do_carro(m)
    m.caixas = (av.caixas_do_cone(PERFIL_NARIZ, zp, zt) + [av.nucleo()] + caixas_do_trem_do_nariz(zp + D_TREM_NARIZ)
                + [av.caixa_do_grupo(m, "extra_trem_quebrado", "trem_quebrado")])
    return m


def trem_do_nariz(m, z):
    """O trem do nariz (o acessório "trem": a perna e as duas rodas, os pneus e os aros nos grupos "rodas_n" e "aros_n") e o QUEBRADO
    (o acessório "trem_quebrado": a perna deitada para trás e as rodas tortas debaixo do nariz)."""
    chao = -Y_EIXO
    m.grupo("extra_trem", (0, 0, z))
    m.grupo("rodas_n", (0, 0, z), pai="extra_trem")
    m.grupo("aros_n", (0, 0, z), pai="extra_trem", oculto=True)
    topo = -R + 3
    av.peca(m, "perna_n", (0, (chao + RAIO_NARIZ + topo) / 2, z), (2, int(round(topo - (chao + RAIO_NARIZ))), 2), None,
            {f: "aluminio" for f in "nslocb"}, "extra_trem")
    for lado, x in (("e", -3.5), ("d", 3.5)):
        av.roda_de_aviao(m, f"roda_n{lado}", (x, chao + RAIO_NARIZ, z), RAIO_NARIZ, 3, "rodas_n", "aros_n")
    m.grupo("extra_trem_quebrado", (0, 0, z))
    av.peca(m, "perna_nq", (0, -R - 1.5, z + 8), (2, 18, 2), av.rot_x(math.radians(-72)), {f: "aluminio" for f in "nslocb"}, "extra_trem_quebrado")
    for lado, x in (("e", -3.5), ("d", 3.5)):
        av.peca(m, f"roda_nq{lado}", (x, -R - 3.5, z + 15), (3, 10, 10), av.rot_x(math.radians(-20)),
                {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda", "o": "roda"}, "extra_trem_quebrado", uv="roda5q/pneu")


def caixas_do_trem_do_nariz(z):
    chao = -Y_EIXO
    return [[-6, chao, z - 5, 6, chao + 10, z + 5, "trem"]]


def escorregador(m, vao):
    """O escorregador murcho (o acessório "escorregador"), da soleira da porta 1E até o chão: a lona amarela desbotada em duas pranchas
    tortas (sem caixa, como o do jato_medio: serve só ao avião de rodas). Desce da mesma soleira que a escada embutida: as duas nunca
    juntas (FamiliasNacionais.comEscada)."""
    m.grupo("extra_escorregador", (0, 0, 0))
    z0, z1, y0, _ = vao
    zc = (z0 + z1) / 2
    x0 = -math.sqrt(R ** 2 - y0 ** 2) - 1.5
    a = (x0, y0 - 1, zc + 2)
    b = (x0 - 9, y0 - 17, zc + 2)
    c = (x0 - 33, -Y_EIXO + 1.5, zc + 3)
    faces = {"l": "cor:B8963E", "o": "cor:9A7A34", "n": "cor:9A7A34", "s": "cor:9A7A34"}
    barra_entre(m, "escorregador_0", a, b, 2, 12, faces, "extra_escorregador")
    barra_entre(m, "escorregador_1", (b[0], b[1], zc + 3), c, 2, 14, faces, "extra_escorregador")


def pontos_da_escada(vao):
    """A linha da ESCADA EMBUTIDA no espaço do nariz (px, do eixo): o topo (na soleira, encostado no casco) e o pé (no chão do D0), e o
    meio dela em z."""
    z0, z1, y0, _ = vao
    x_topo = -math.sqrt(R ** 2 - y0 ** 2) - 0.5
    queda = y0 + Y_EIXO
    x_pe = x_topo - queda / math.tan(math.radians(ANGULO_DA_ESCADA))
    return (x_topo, y0), (x_pe, -Y_EIXO), (z0 + z1) / 2


def escada_embutida(m, vao):
    """A ESCADA EMBUTIDA da porta 1E (o acessório "escada_embutida"; a do E-Jet, na porta da frente): as duas longarinas da soleira ao
    chão, a 48 graus, os degraus de borracha e os corrimãos só na metade de fora (a porta aberta, girada na dobradiça da frente, fica
    na metade de dentro). Sem caixa (como o escorregador): a montagem só a liga com a porta 1E aberta, o trem do nariz de pé, sem o
    escorregador e com o pé dela no chão da pose (FamiliasNacionais.comEscada: 50% das portas abertas)."""
    g = "extra_escada_embutida"
    m.grupo(g, (0, 0, 0))
    (xt, yt), (xp, yp), zc = pontos_da_escada(vao)
    meia = L_PORTA / 2 - 1.5
    for lado, s in (("e", -1), ("d", 1)):
        z = zc + s * meia
        barra_entre(m, f"escada_longarina_{lado}", (xt, yt - 1.0, z), (xp, yp + 1.0, z), 2, 1, {f: "aluminio" for f in "lonsbc"}, g)
    # os degraus (a superfície de cima, de borracha), da soleira para baixo
    for i in range(1, DEGRAUS):
        f = i / DEGRAUS
        x = xt + (xp - xt) * f
        y = yt + (yp - yt) * f
        av.peca(m, f"escada_degrau_{i}", (x - 1.5, y - 0.5, zc), (4, 1, int(2 * meia - 1)), None,
                {"c": "borracha", "n": "aluminio", "s": "aluminio", "l": "aluminio", "o": "aluminio", "b": "aluminio"}, g, uv="escada/degrau")
    # os corrimãos: os postes (de pé) e a barra paralela à escada, 14 px acima dela, só de x_corrimao para fora
    x_corrimao = xt - 16
    alto = 14.0
    for lado, s in (("e", -1), ("d", 1)):
        z = zc + s * (meia + 1)
        pts = []
        for nome, x in (("pe", xp + 2), ("meio", x_corrimao)):
            f = (x - xt) / (xp - xt)
            y = yt + (yp - yt) * f
            av.peca(m, f"escada_poste_{nome}_{lado}", (x, y + alto / 2, z), (1, int(alto), 1), None, {k: "aluminio" for k in "nslocb"}, g,
                    uv="escada/poste")
            pts.append((x, y + alto, z))
        barra_entre(m, f"escada_corrimao_{lado}", pts[1], pts[0], 1, 1, {k: "aluminio" for k in "lonsbc"}, g)


# ============================================================================================================== os tonéis


def piso(m, z0, z1, nome="piso"):
    """O piso da cabine (na soleira), visto pelas janelas, pelas portas e pela ponta rasgada: faixas de 8 px que dividem a caixa de UV."""
    meia = math.floor(math.sqrt((R - T) ** 2 - SOLEIRA ** 2)) - 1
    z = z0
    i = 0
    while z < z1 - 1e-6:
        passo = min(8, z1 - z)
        av.peca(m, f"{nome}_{i}", (0, SOLEIRA, z + passo / 2), (2 * meia, 0, passo), None, {"c": "interior_aviao"}, uv=f"piso/{passo}")
        z += passo
        i += 1


def poltronas(m, z0, z1, nome="poltrona"):
    """As fileiras de poltronas (2 + 2, o corredor de 0,5 m), só de perto: o grupo "perto_poltronas" some a mais de 48 m."""
    m.grupo("perto_poltronas", (0, 0, 0))
    z = z0 + 3
    i = 0
    while z + 8 <= z1 - 2:
        for lado, x in (("e", -12.5), ("d", 12.5)):
            av.peca(m, f"{nome}_{i}{lado}", (x, SOLEIRA + 3, z + 2.5), (15, 6, 5), None, {f: "assento" for f in "nslocb" if f != "b"},
                    "perto_poltronas", uv="poltrona/assento")
            av.peca(m, f"{nome}_encosto_{i}{lado}", (x, SOLEIRA + 9, z + 6), (15, 6, 2), None, {f: "assento" for f in "nslocb" if f != "b"},
                    "perto_poltronas", uv="poltrona/encosto")
        z += 13
        i += 1


def tonel(nome, variante="a"):
    """O TONEL (2,25 m, 3 janelas): o pedaço reto da fuselagem, 2 ou 4 por avião (o comprimento). Duas variantes (a crítica, 12): o
    "a" com as 3 janelas, o "b" com a de trás cega e a antena de baixo, e outra semente de ferrugem e de pintura (o nome). A montagem
    ainda gira o tonel 180 graus em parte das vezes (ele é simétrico)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "fuselagem")
    z0, z1 = -L_TONEL / 2, L_TONEL / 2
    a = m.arte
    a.janelas = [-12.0, 0.0, 12.0] if variante == "a" else [-12.0, 0.0]
    a.padroes = padroes_do_casco()
    cortes = av.faixas_de_z(L_TONEL, [PONTA, L_TONEL - PONTA])
    pecas = av.anel(m, "placa_", z0, z1, R, R, 0, 0, cortes=cortes,
                    zona_de=lambda k, za, zb: av.zona_do_casco(k, za, zb, z0 + PONTA, z1 - PONTA))
    for c in pecas:
        c["pintavel"] = True
    av.vidros(m, pecas)
    piso(m, z0, z1)
    poltronas(m, z0, z1)
    av.cinta(m, z0, r=R, lado="frente")
    av.cinta(m, z1, r=R, lado="tras")
    if variante == "b":
        # a antena de baixo (só no "b": nada com cara de padrão)
        av.peca(m, "antena", (0, -R - 2, 2), (1, 4, 6), av.rot_x(math.radians(14)), {f: "aluminio" for f in "nslocb" if f != "c"})
    av.grupos_do_carro(m)
    m.caixas = av.caixas_do_cilindro(z0, z1, 0.0, R) + [av.nucleo()]
    return m


def tonel_asa(nome):
    """O TONEL DA ASA (5,25 m): o tonel reto com a carenagem da barriga (a raiz da asa entra nela), as duas saídas de emergência sobre a
    asa de cada lado (a linha), o trem principal (os acessórios "trem_e" e "trem_d": a perna e as duas rodas de cada lado; e o
    quebrado de cada lado) e as cintas. A "chefe": a origem dela é o meio do avião (z = 0)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "fuselagem")
    z0, z1 = -L_TONEL_ASA / 2, L_TONEL_ASA / 2
    a = m.arte
    saidas = (-12.0, 0.0)
    a.janelas = [float(z) for z in range(-36, 37, PASSO_JANELA)]
    a.contornos = [(s - 4.0, s + 4.0, SOLEIRA + 2, SOLEIRA + 17, lado) for s in saidas for lado in (-1, 1)]
    a.padroes = padroes_do_casco()
    cortes = av.faixas_de_z(L_TONEL_ASA, [PONTA, L_TONEL_ASA - PONTA])
    pecas = av.anel(m, "placa_", z0, z1, R, R, 0, 0, cortes=cortes,
                    zona_de=lambda k, za, zb: av.zona_do_casco(k, za, zb, z0 + PONTA, z1 - PONTA))
    for c in pecas:
        c["pintavel"] = True
    av.vidros(m, pecas)
    piso(m, z0, z1)
    poltronas(m, z0, z1)
    av.cinta(m, z0, r=R, lado="frente")
    av.cinta(m, z1, r=R, lado="tras")
    # a carenagem da barriga (a raiz da asa entra nela), em duas metades ao longo do z: inteira, a caixa de UV dela pedia 86 linhas
    # (o fundo de 72 px mais o lado de 14) e a textura do tonel da asa ia a 96; o desenho é o mesmo (as metades no mesmo plano, ponta
    # com ponta)
    for j, (za, zb) in enumerate(((-38, 2), (2, 40))):
        faces = {"b": "casco", "l": "casco", "o": "casco", "n": "casco" if j == 0 else "nada", "s": "casco" if j == 1 else "nada"}
        av.peca(m, f"carenagem_{j}", (0, -20.5, (za + zb) / 2), (58, 13, zb - za), None, faces, pintavel=True, face_pintavel="b")
    trem_principal(m)
    av.grupos_do_carro(m)
    m.caixas = (av.caixas_do_cilindro(z0, z1, 0.0, R) + [[-29, -27, -38, 29, -14, 40], av.nucleo()] + caixas_do_trem_principal()
                + [av.caixa_do_grupo(m, f"extra_trem_quebrado_{lado}", f"trem_quebrado_{lado}", TOPO_DO_TREM_QUEBRADO) for lado in ("e", "d")])
    return m


# o topo da caixa do trem quebrado (px, do eixo): 2 px abaixo do fundo da caixa da asa em cima dele
TOPO_DO_TREM_QUEBRADO = -21
# a perna quebrada do trem principal: o ângulo para trás a partir do pé do toco (graus; proposta do agente, a do jato_medio)
PERNA_CAIDA = 55.0


def trem_principal(m):
    chao = -Y_EIXO
    y_eixo = chao + RAIO_PRINCIPAL
    topo = -18
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_trem_{lado}"
        m.grupo(g, (s * X_PRINCIPAL, 0, Z_PRINCIPAL))
        m.grupo(f"rodas_{lado}", (0, 0, 0), pai=g)
        m.grupo(f"aros_{lado}", (0, 0, 0), pai=g, oculto=True)
        av.peca(m, f"perna_{lado}", (s * X_PRINCIPAL, (y_eixo + topo) / 2, Z_PRINCIPAL), (3, int(topo - y_eixo), 3), None,
                {f: "aluminio" for f in "nslocb"}, g, uv="trem/perna")
        # o eixo com 11 px: as pontas dele ficam dentro dos aros (com 12, no plano da face de fora deles: o TrensTest pega)
        av.peca(m, f"eixo_{lado}", (s * X_PRINCIPAL, y_eixo, Z_PRINCIPAL), (11, 2, 2), None, {f: "aluminio" for f in "nslocb"}, g, uv="trem/eixo")
        for j, dx in enumerate((-4, 4)):
            av.roda_de_aviao(m, f"roda_{lado}{j}", (s * X_PRINCIPAL + dx, y_eixo, Z_PRINCIPAL), RAIO_PRINCIPAL, 5, f"rodas_{lado}", f"aros_{lado}")
        # o quebrado: o toco e a perna dobrada para trás, pendurada nele (a do jato_medio, menor)
        gq = f"extra_trem_quebrado_{lado}"
        m.grupo(gq, (s * X_PRINCIPAL, 0, Z_PRINCIPAL))
        a_toco = math.radians(s * 18)
        av.peca(m, f"toco_{lado}", (s * X_PRINCIPAL, topo - 4, Z_PRINCIPAL), (3, 8, 3), av.rot_z(a_toco), {f: "aluminio" for f in "nslocb"},
                gq, uv="trem/toco")
        pe = (s * X_PRINCIPAL + 4 * math.sin(a_toco), topo - 4 - 4 * math.cos(a_toco), Z_PRINCIPAL)
        a_perna = math.radians(PERNA_CAIDA)
        meio = (pe[0], pe[1] - 10 * math.cos(a_perna), pe[2] + 10 * math.sin(a_perna))
        av.peca(m, f"perna_caida_{lado}", meio, (3, 20, 3), av.rot_x(-a_perna), {f: "aluminio" for f in "nslocb"}, gq, uv="trem/caida")


def caixas_do_trem_principal():
    chao = -Y_EIXO
    return [[-X_PRINCIPAL - 8, chao, Z_PRINCIPAL - 9, -X_PRINCIPAL + 8, chao + 16, Z_PRINCIPAL + 9, "trem_e"],
            [X_PRINCIPAL - 8, chao, Z_PRINCIPAL - 9, X_PRINCIPAL + 8, chao + 16, Z_PRINCIPAL + 9, "trem_d"]]


# ============================================================================================================== a cauda

# o perfil da cauda (a distância da junta da frente, o raio de fora, o centro do eixo): reta até a porta de trás, depois a barriga
# sobe (o cone do jato_medio em 0,81 no raio e 0,75 no comprimento)
PERFIL_CAUDA = ((0, R, 0.0), (76, R, 0.0), (106, 23.5, 1.6), (132, 19.0, 5.7), (154, 14.2, 9.3), (173, 9.7, 12.1), (188, 5.7, 14.6),
                (196, 3.2, 15.8))
JANELAS_CAUDA = (6, 18, 30, 42, 54)
PORTA_DE_TRAS = (60, 72)
PORAO_CAUDA = (12, 29, -22.0, -11.0)


def cauda(nome):
    """A CAUDA (12,4 m): o anel reto com as últimas janelas, as portas de trás (a linha, dos dois lados; não abrem) e a do porão (do
    lado direito), o cone que sobe, a saída da unidade auxiliar e a cinta da frente. A deriva e os profundores são seções à parte."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "cauda")
    zj = -L_CAUDA / 2
    a = m.arte
    a.janelas = [zj + d for d in JANELAS_CAUDA]
    pz0, pz1 = PORTA_DE_TRAS
    a.contornos = [(zj + pz0, zj + pz1, SOLEIRA, SOLEIRA + 28, -1), (zj + pz0, zj + pz1, SOLEIRA, SOLEIRA + 28, 1),
                   (zj + PORAO_CAUDA[0], zj + PORAO_CAUDA[1], PORAO_CAUDA[2], PORAO_CAUDA[3], 1)]
    a.padroes = padroes_do_casco()
    pecas = []
    perfil = [PERFIL_CAUDA[0]] + av.subdividir(PERFIL_CAUDA[1:])
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 15 if max(r0, r1) < 11 else N
        if i == 0:
            d1 = d1 + 1
            cortes = av.faixas_de_z(d1 - d0, [PONTA, pz0, pz1])

            def zona(k, za, zb):
                return av.zona_do_casco(k, za, zb, zj + PONTA, None)
            feitas = av.anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, cortes=cortes, zona_de=zona, ancora="a")
        else:
            def zona(k, za, zb, d1=d1, n=n):
                if d1 > 150:
                    return "traseira"
                ang = (k * 360.0 / n) % 360
                return "lado_d" if 36 < ang < 144 else "lado_e" if 216 < ang < 324 else None
            feitas = av.anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="a")
        pecas += feitas
    for c in pecas:
        c["pintavel"] = True
    av.peca(m, "apu", (0, PERFIL_CAUDA[-1][2], zj + PERFIL_CAUDA[-1][0] + 1), (5, 5, 2),
            None, {"s": "escape", "c": "escape", "b": "escape", "l": "escape", "o": "escape"}, zona="traseira")
    av.vidros(m, pecas)
    piso(m, zj, zj + 80)
    poltronas(m, zj, zj + 58)
    # a antepara de pressão (o escuro que se vê pelas janelas de trás): o quadrado dentro do cone (o canto a 24 px do eixo; a 25 px, o
    # raio ali, ele furaria o casco)
    av.peca(m, "antepara", (0, 0, zj + 82), (34, 34, 0), None, {"n": "interior_aviao"})
    av.cinta(m, zj, r=R, lado="frente")
    av.grupos_do_carro(m)
    m.caixas = av.caixas_do_cone(PERFIL_CAUDA, zj, L_CAUDA / 2, passo=L_CAUDA / 12) + [av.nucleo()]
    return m


# ===================================================================================================== as peças planas


def planta_da_asa():
    """A planta da asa (uma peça por lado; px; s: a distância do eixo do avião ao longo do plano do diedro, z: o do avião): a raiz
    em s = 16 (dentro da fuselagem), a ponta em s = 204; o bordo de ataque com 28 graus de flecha; as linhas de comprimento inteiro
    (as barras)."""
    tan_le = math.tan(math.radians(FLECHA))
    le_p = LE_RAIZ + av._len_int(S_PONTA - S_RAIZ, (S_PONTA - S_RAIZ) * tan_le)
    te_p = TE_RAIZ + av._len_int(S_PONTA - S_RAIZ, le_p + CORDA_PONTA - TE_RAIZ)
    return (S_RAIZ, S_PONTA, LE_RAIZ, le_p, TE_RAIZ, te_p)


def painel_da_asa():
    """O Painel no espaço da peça (a asa esquerda: x_local = s_meio - s; o z, o do avião menos o meio da caixa) e o deslocamento."""
    s0, s1, le0, le1, te0, te1 = planta_da_asa()
    s_meio = (s0 + s1) / 2
    z_meio = (math.floor(min(le0, le1)) + math.ceil(max(te0, te1))) / 2
    p = av.Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, T_ASA)
    return p, s_meio, z_meio


def asa(nome):
    """A ASA (uma peça por lado, da raiz dentro da fuselagem à ponta: o papel ASA_EXT, a ponta arrancada ou torta na ponta e a ruptura
    na raiz): as peles, o bordo de ataque, o flap e o aileron (uma superfície), a tampa da ponta, as carenagens dos trilhos do flap e a
    PONTA CURVA (o acessório "ponta_curva_cima", que sobe na asa esquerda, e "ponta_curva_baixo", o mesmo virado, para a direita)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "asa_ext")
    p, s_meio, z_meio = painel_da_asa()
    # a fuligem do queimado conta da raiz da asa (o _aviao.fuligem desconta o S_RAIZ dele: a peça começa na raiz)
    m.s_da_raiz = av.S_RAIZ
    av.painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 14, p.xp + 12, 0.27), corte_raiz=p.xr - 12, corte_ponta=p.xp + 24)
    av.carenagens(m, "asa", p, [p.xr - 36, p.xr - 76, p.xr - 116], "jr")
    ponta_curva(m, p)
    av.grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    m.caixas = av.caixas_do_painel(p, p.xr - 20, p.xp) + [av.nucleo()] + caixas_da_ponta_curva(p)
    return m


# a ponta curva desta família: a curva (px) e a aleta (1,25 m de alto, a corda de 14 a 6 px)
L_CURVA, L_ALETA, PROF_ALETA = 6, 20, 14


def ponta_curva(m, p):
    """A PONTA CURVA da asa (sem nome de marca: a crítica, 22), menor que a do jato_medio: a curva que sai da ponta para fora e para cima
    e a aleta de pé, com flecha, que afina. Dois acessórios: "_cima" (para +y) e "_baixo" (o espelho em y)."""
    xt = p.xp
    le_t, te_t = p.le(xt), p.te(xt)
    corda = te_t - le_t
    for lado, s in (("cima", 1), ("baixo", -1)):
        g = f"extra_ponta_curva_{lado}"
        m.grupo(g, (0, 0, 0))
        e1 = av.unit([-1.0, s * 1.0, 0.0])
        n1 = av.unit(np.cross([0, 0, 1.0], e1)) * (1 if s > 0 else -1)
        a1 = np.cross(e1, n1)
        c1 = np.array([xt, 0, (le_t + te_t) / 2 + 1]) + e1 * L_CURVA / 2
        av.peca(m, f"ponta_curva_{lado}0", c1, (L_CURVA, 4, 2 * int(round((corda - 4) / 2))), np.column_stack([e1, n1, a1]),
                {"c": "casco", "b": "casco", "n": "aluminio", "s": "aluminio"}, g, espelho_cb=True, pintavel=True)
        base = np.array([xt, 0, (le_t + te_t) / 2 + 1]) + e1 * L_CURVA
        e2 = av.unit([-0.16, s * 0.84, 0.52])
        a2 = av.unit(np.array([0, 0, 1.0]) - e2[2] * e2)
        n2 = np.cross(a2, e2)
        c2 = base + e2 * L_ALETA / 2

        def afina(P, Pu, L2=L_ALETA, prof=PROF_ALETA):
            frac = (Pu[..., 0] + L2 / 2) / L2
            meia = prof / 2 - frac * 4
            return (Pu[..., 2] >= -meia + frac * 2) & (Pu[..., 2] <= meia + frac * 2)
        av.peca(m, f"ponta_curva_{lado}1", c2, (L_ALETA, 4, PROF_ALETA + 4), np.column_stack([e2, n2, a2]), {"c": "casco", "b": "casco", "o": "aluminio"},
                g, espelho_cb=True, pintavel=True, recorte=afina)


def caixas_da_ponta_curva(p):
    xt = p.xp
    z0, z1 = math.floor(p.le(xt)) + 1, math.ceil(p.te(xt)) + 12
    return [[xt - 12, 0, z0, xt + 1, 24, z1, "ponta_curva_cima"], [xt - 12, -24, z0, xt + 1, 0, z1, "ponta_curva_baixo"]]


def planta_do_profundor():
    """O profundor (10,5 m de envergadura, a corda de 3,1 a 0,8 m, a flecha de 33 graus): a raiz em s = 4 (dentro do cone da
    cauda), a ponta em s = 84; z a partir da junta da frente da cauda."""
    s0, s1 = 4, 84
    le0 = 128.0
    le1 = le0 + av._len_int(s1 - s0, (s1 - s0) * math.tan(math.radians(33)))
    te0 = le0 + 50
    te1 = te0 + av._len_int(s1 - s0, le1 + 13 - te0)
    return s0, s1, le0, le1, te0, te1


def profundor(nome):
    """O PROFUNDOR (um lado; o outro é ele girado 180 graus): as peles, o bordo de ataque, o leme de profundidade, a tampa da ponta. A
    raiz fica dentro do cone da cauda."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "profundor")
    s0, s1, le0, le1, te0, te1 = planta_do_profundor()
    m.s_da_raiz = s0
    s_meio = (s0 + s1) / 2
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    p = av.Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, 6)
    av.painel_de_asa(m, "prof", p, "lado_d", "lado_e", superficie=(p.xr - 12, p.xp + 8, 0.28), corte_raiz=p.xr - 10, corte_ponta=p.xp + 14)
    av.grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    # as caixas começam fora do cone da cauda (a crítica, 4: a célula de lá teria dois donos)
    m.caixas = av.caixas_do_painel(p, p.xr - S_CAIXA_DO_PROFUNDOR, p.xp) + [av.nucleo()]
    return m


# de onde (px a partir da raiz do profundor) começam as caixas dele: fora das do cone da cauda
S_CAIXA_DO_PROFUNDOR = 17

DERIVA_RAIZ, DERIVA_TOPO = 18.0, 106.0      # o y da raiz (dentro da cauda) e do topo, do eixo da cauda: o topo a 9,75 m do chão
DERIVA_LE0, DERIVA_TE0, DERIVA_CORDA_TOPO = 107.0, 174.0, 22.0  # da junta da frente da cauda
DERIVA_FLECHA = 38.0


def planta_da_deriva():
    h = DERIVA_TOPO - DERIVA_RAIZ
    le1 = DERIVA_LE0 + av._len_int(h, h * math.tan(math.radians(DERIVA_FLECHA)))
    te1 = DERIVA_TE0 + av._len_int(h, le1 + DERIVA_CORDA_TOPO - DERIVA_TE0)
    return DERIVA_RAIZ, DERIVA_TOPO, DERIVA_LE0, le1, DERIVA_TE0, te1


def deriva(nome):
    """A DERIVA (o leme de direção é a superfície de trás): as duas peles de pé, o bordo de ataque, o leme, a tampa do topo; o topo (a
    zona do teto: o topo partido) é outra peça. A pintura 2: as 4 variantes do jato_medio (inteira, diagonal, ponta, dividida)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "deriva")
    y0, y1, le0, le1, te0, te1 = planta_da_deriva()
    y_meio = (y0 + y1) / 2
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    h = y1 - y0

    def le(y):
        return (le0 + (le1 - le0) * (y + h / 2) / h) - z_meio

    def te(y):
        return (te0 + (te1 - te0) * (y + h / 2) / h) - z_meio
    frac = 0.3

    def leme(y):
        return te(y) - frac * (te(y) - le(y))
    t = 6
    a = m.arte

    def hn(P):
        return (P[..., 1] + h / 2) / h

    def cc(P):
        lo, hi = le(P[..., 1]), te(P[..., 1])
        return (P[..., 2] - lo) / np.maximum(1e-6, hi - lo)
    a.padroes = [lambda P: np.ones(P.shape[:2], bool),
                 lambda P: cc(P) >= (1 - hn(P)) * 0.55,
                 lambda P: hn(P) >= 0.66,
                 lambda P: cc(P) >= 0.5]
    y_corte = h / 2 - 22
    for j, (ya, yb, zona) in enumerate(((-h / 2, y_corte, None), (y_corte, h / 2, "teto"))):
        for s, f in ((-1, "o"), (1, "l")):
            def dentro(P, Pu):
                y = P[..., 1]
                return (P[..., 2] >= le(y) + 1) & (P[..., 2] <= leme(y) + 2)
            av.peca(m, f"pele{j}{'ed'[s > 0]}", (s * t / 2, (ya + yb) / 2, (zmin + zmax) / 2 - z_meio), (0, yb - ya, zmax - zmin), None, {f: "casco"},
                    zona=zona, recorte=dentro, pintavel=True, face_pintavel=f)
        p0 = np.array([0.0, ya, le(ya)])
        p1 = np.array([0.0, yb, le(yb)])
        av.barra_de_pe(m, f"bordo{j}", p0, p1, 4, t + 4, "aluminio", zona="frente" if zona is None else zona, topo=j == 1)
        h0 = np.array([0.0, ya, leme(ya)])
        h1 = np.array([0.0, yb, leme(yb)])
        av.superficie_de_pe(m, f"leme{j}", h0, h1, t - 2, te, "traseira" if zona is None else zona)
    zt0, zt1 = math.floor(le(h / 2)), math.ceil(te(h / 2))
    av.peca(m, "tampa", (0, h / 2, (zt0 + zt1) / 2), (t, 0, zt1 - zt0), None, {"c": "casco"}, zona="teto",
            recorte=lambda P, Pu: (P[..., 2] >= le(h / 2) + 1) & (P[..., 2] <= te(h / 2)), pintavel=True)
    av.grupos_do_carro(m)
    m.planta_deriva = (y0, y1, le0, le1, te0, te1, y_meio, z_meio)
    caixas = []
    yy = -h / 2 + 8
    while yy < h / 2 - 1e-6:
        y1b = min(h / 2, yy + 16)
        zs = [le(yy), le(y1b), te(yy), te(y1b)]
        caixas.append([-5, round(yy, 3), math.floor(min(zs)), 5, round(y1b, 3), math.ceil(max(zs))])
        yy = y1b
    m.caixas = caixas + [av.nucleo()]
    return m


# ============================================================================================================== o motor


def motor(nome):
    """O MOTOR (a nacele de 1,5 x 3,3 m e o pilone; o do jato_medio em 0,69 no raio e 0,74 no comprimento): o lábio da entrada, o fan,
    a carenagem do fan e a de trás, o bocal e o cone do escape, o núcleo e o pilone em cima (entra na asa). Simétrico de lado: o
    direito é o mesmo tipo. A fuligem: só na ferrugem 3. A pintura 2: a carenagem."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, "motor")
    a = m.arte
    a.padroes = [lambda P: (P[..., 2] > -23.5) & (P[..., 2] < 17.5)]
    a.fuligem = lambda P: (P[..., 2] > 10) & (P[..., 1] < 1.5)
    n = 20
    rN = R_NACELE

    def zona_lado(k, za, zb, n=n):
        ang = (k * 360.0 / n) % 360
        return "lado_d" if ang < 180 else "lado_e"
    lab = av.anel(m, "labio_", -26, -23, rN - 1.0, rN, 0, 0, n=n, dentro="aluminio", zona_de=lambda k, za, zb: "frente")
    car = av.anel(m, "carenagem_", -23, 9, rN, rN, 0, 0, n=n, dentro="escape", zona_de=zona_lado)
    tras = av.anel(m, "tras_", 9, 18, rN, 9.8, 0, 0, n=n, dentro="escape", zona_de=lambda k, za, zb: "traseira")
    bocal = av.anel(m, "bocal_", 18, 25, 8.4, 6.6, 0, 0, n=n, fora="escape", dentro="escape", zona_de=lambda k, za, zb: "traseira")
    for c in lab + car + tras:
        c["pintavel"] = True
        c.pop("casco", None)
    for c in bocal:
        c.pop("casco", None)
    av.peca(m, "cone_escape", (0, 0, 26), (6, 6, 6), None, {f: "escape" for f in "nslocb"}, zona="traseira")
    av.peca(m, "fan", (0, 0, -22), (22, 22, 0), None, {"n": "fan"})
    av.peca(m, "fundo", (0, 0, 18), (14, 14, 0), None, {"s": "escape"})
    # o núcleo com 32 px (a placa da carenagem também): a textura do motor cabe em 32 linhas (com 36, ia a 48)
    for c in av.anel(m, "nucleo_", -18, 14, 7.0, 7.0, 0, 0, n=12, fora="escape", dentro="nada"):
        c.pop("casco", None)
    av.peca(m, "pilone", (0, rN + 2, 9), (4, 8, 38), None, {"l": "casco", "o": "casco", "n": "casco", "s": "casco"}, zona="teto",
            pintavel=True, face_pintavel="l")
    av.grupos_do_carro(m)
    m.caixas = av.caixas_do_cilindro(-26, 18, 0, rN - 0.5) + [[-7, -7, 18, 7, 7, 29], av.nucleo()]
    return m


# ============================================================================================================ a família


def secoes(n_toneis):
    """As seções do avião de n tonéis (2 ou 4), na ordem da fuselagem e depois as outras: (o papel, o tipo, o x, o y, o z do meio no
    espaço do avião (px), a rolagem a mais (graus), o lado (-1, 0, 1), se pode virar 180 graus)."""
    f, t = TONEIS[n_toneis]
    lista = []
    z_frente = -L_TONEL_ASA / 2 - f * L_TONEL
    lista.append(("NARIZ", "AVIAO_JR_NARIZ", 0.0, Y_EIXO, z_frente - L_NARIZ / 2, 0.0, 0, False))
    for j in range(f):
        lista.append(("TONEL", "TONEL", 0.0, Y_EIXO, z_frente + L_TONEL / 2 + j * L_TONEL, 0.0, 0, True))
    lista.append(("TONEL_ASA", "AVIAO_JR_TONEL_ASA", 0.0, Y_EIXO, 0.0, 0.0, 0, False))
    for j in range(t):
        lista.append(("TONEL", "TONEL", 0.0, Y_EIXO, L_TONEL_ASA / 2 + L_TONEL / 2 + j * L_TONEL, 0.0, 0, True))
    z_cauda = L_TONEL_ASA / 2 + t * L_TONEL
    lista.append(("CAUDA", "AVIAO_JR_CAUDA", 0.0, Y_EIXO, z_cauda + L_CAUDA / 2, 0.0, 0, False))
    y0, y1, le0, le1, te0, te1 = planta_da_deriva()
    zmin, zmax = math.floor(min(le0, le1)), math.ceil(max(te0, te1))
    lista.append(("DERIVA", "AVIAO_JR_DERIVA", 0.0, Y_EIXO + (y0 + y1) / 2, z_cauda + (zmin + zmax) / 2, 0.0, 0, False))
    s0, s1, ple0, ple1, pte0, pte1 = planta_do_profundor()
    meia = (s1 - s0) / 2
    pz = z_cauda + (math.floor(min(ple0, ple1)) + math.ceil(max(pte0, pte1))) / 2
    py = Y_EIXO + Y_PROFUNDOR
    dp = math.radians(DIEDRO_P)
    for lado in (-1, 1):
        x = lado * (s0 + meia * math.cos(dp))
        lista.append(("PROFUNDOR", "AVIAO_JR_PROFUNDOR", x, py + meia * math.sin(dp), pz, DIEDRO_P if lado < 0 else 180 - DIEDRO_P, lado, False))
    d = math.radians(DIEDRO)
    p, s_meio, z_meio = painel_da_asa()
    u_meio = s_meio - S_RAIZ
    for lado in (-1, 1):
        x = lado * (S_RAIZ + u_meio * math.cos(d))
        y = Y_RAIZ + u_meio * math.sin(d)
        lista.append(("ASA_EXT", "AVIAO_JR_ASA", x, y, z_meio, DIEDRO if lado < 0 else 180 - DIEDRO, lado, False))
    for lado in (-1, 1):
        lista.append(("MOTOR", "AVIAO_JR_MOTOR", lado * X_MOTOR, Y_MOTOR, Z_MOTOR, 0.0, lado, False))
    return lista


def _perfil_em(perfil, d):
    return (float(np.interp(d, [p[0] for p in perfil], [p[1] for p in perfil])), float(np.interp(d, [p[0] for p in perfil], [p[2] for p in perfil])))


def apoios(n_toneis):
    """Os APOIOS do avião de n tonéis (px, no espaço do avião, na pose D0): os pontos que a pose pelos 3 apoios pode encostar no chão
    (os mesmos nomes do jato_medio: a vitrine e a parte e2 pedem por eles)."""
    f, t = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    z_cauda = L_TONEL_ASA / 2 + t * L_TONEL
    _, _, le0, le_p, te0, te_p = planta_da_asa()
    y_ponta = Y_RAIZ + (S_PONTA - S_RAIZ) * math.sin(math.radians(DIEDRO)) - T_ASA / 2
    x_ponta = S_RAIZ + (S_PONTA - S_RAIZ) * math.cos(math.radians(DIEDRO))
    r_rad, c_rad = _perfil_em(PERFIL_NARIZ, 7.5)
    r_cone, c_cone = _perfil_em(PERFIL_CAUDA, 120)
    return [("roda_nariz", 0.0, 0.0, z_ponta + D_TREM_NARIZ), ("principal_e", -X_PRINCIPAL, 0.0, Z_PRINCIPAL),
            ("principal_d", X_PRINCIPAL, 0.0, Z_PRINCIPAL), ("radome", 0.0, round(Y_EIXO + c_rad - r_rad, 4), z_ponta + 7.5),
            ("barriga_nariz", 0.0, Y_EIXO - R, z_ponta + 54), ("barriga", 0.0, Y_EIXO - 27.0, 0.0),
            ("nacele_e", -X_MOTOR, Y_MOTOR - R_NACELE, Z_MOTOR), ("nacele_d", X_MOTOR, Y_MOTOR - R_NACELE, Z_MOTOR),
            ("ponta_e", -x_ponta, y_ponta, (le_p + te_p) / 2), ("ponta_d", x_ponta, y_ponta, (le_p + te_p) / 2),
            ("barriga_cauda", 0.0, Y_EIXO - R, z_cauda + PERFIL_CAUDA[1][0]), ("cone_cauda", 0.0, round(Y_EIXO + c_cone - r_cone, 4), z_cauda + 120)]


def porta_1e(n_toneis):
    """A porta 1E: o x do casco na soleira, a altura da soleira e o z do meio do vão (px, espaço do avião)."""
    f, _ = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    return (-math.sqrt(R ** 2 - SOLEIRA ** 2), Y_EIXO + SOLEIRA, z_ponta + D_PORTA + L_PORTA / 2)


def centro(n_toneis):
    """O meio do avião (px): entre a ponta do nariz e o fim da cauda, na altura do eixo."""
    f, t = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    z_fim = L_TONEL_ASA / 2 + t * L_TONEL + L_CAUDA
    return (0.0, Y_EIXO, (z_ponta + z_fim) / 2)


def escada_no_aviao(n_toneis):
    """O pé e o topo da escada embutida no espaço do avião (px): {o x do pé, o x do topo, a altura do topo (a soleira), o z do meio, a
    meia largura} (o FamiliasNacionais e o NacionalTest)."""
    f, _ = TONEIS[n_toneis]
    z_ponta = -L_TONEL_ASA / 2 - f * L_TONEL - L_NARIZ
    (xt, yt), (xp, yp), zc = pontos_da_escada(porta(0.0))
    return (xp, xt, Y_EIXO + yt, z_ponta + zc, L_PORTA / 2)


# ======================================================================================================== as ferramentas


def _n(v):
    return f"{v:.4f}".rstrip("0").rstrip(".") if abs(v - round(v)) > 1e-9 else str(int(round(v)))


def familia_java():
    """O FamiliaJatoRegional.java (gerado): as seções de cada comprimento, os apoios, a porta 1E, o meio, os tonéis e as plantas."""
    L = ["package com.devilsden.carros;", "", "import com.devilsden.carros.FamiliaDeAviao.Papel;", "", "/**",
         " * A FAMÍLIA jato_regional (M4A2c, 08/10/2026; a classe E175/E190, sem marca nem nome: o NACIONAL). GERADO por {@code python",
         " * lab/veiculos/_jato_regional.py --familia}, de lab/veiculos/_jato_regional.py (secoes, apoios, porta_1e, centro): não editar à",
         " * mão; mudou o _jato_regional.py, gere de novo (o NacionalTest confere as seções contra os modelos). Em px (16 por bloco), no",
         " * espaço do avião: x para a direita, y para cima com o chão em 0 (o D0, com os pneus), a frente em -z, o z = 0 no meio do tonel da",
         " * asa. A asa é uma peça só por lado (o papel ASA_EXT).", " */", "final class FamiliaJatoRegional {",
         "\tprivate FamiliaJatoRegional() {", "\t}", "", "\tstatic FamiliaDeAviao criar() {",
         f"\t\tFamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor(\"{FAMILIA}\");",
         "\t\tf.toneis(TipoDeCarro.AVIAO_JR_TONEL_A, TipoDeCarro.AVIAO_JR_TONEL_B);"]
    for n in sorted(TONEIS):
        L.append(f"\t\t// {n} tonéis: {(L_NARIZ + n * L_TONEL + L_TONEL_ASA + L_CAUDA) / 16:.2f} m")
        for papel, tipo, x, y, z, rol, lado, viravel in secoes(n):
            t = "null" if tipo == "TONEL" else f"TipoDeCarro.{tipo}"
            L.append(f"\t\tf.secao({n}, Papel.{papel}, {t}, {_n(x)}, {_n(y)}, {_n(z)}, {_n(rol)}F, {lado}, {str(viravel).lower()});")
        for nome, x, y, z in apoios(n):
            L.append(f"\t\tf.apoio({n}, \"{nome}\", {_n(x)}, {_n(y)}, {_n(z)});")
        px, py, pz = porta_1e(n)
        L.append(f"\t\tf.porta({n}, {_n(px)}, {_n(py)}, {_n(pz)});")
        cx, cy, cz = centro(n)
        L.append(f"\t\tf.centro({n}, {_n(cx)}, {_n(cy)}, {_n(cz)});")
    p, _, _ = painel_da_asa()
    pts = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    L.append("\t\tf.planta(TipoDeCarro.AVIAO_JR_ASA, new double[][] {" + ", ".join(f"{{{_n(a)}, {_n(b)}}}" for a, b in pts) + "});")
    L += ["\t\treturn f.pronta();", "\t}", "",
          "\t/**",
          "\t * A ESCADA EMBUTIDA da porta 1E no avião de 'toneis' tonéis (px, no espaço do avião, o D0): {o x do pé, o x do topo, a altura do",
          "\t * topo (a soleira), o z do meio, a meia largura do vão}. Ela não tem caixa (como o escorregador): quem põe um veículo na porta",
          "\t * não entra nela (FamiliasNacionais.peDaEscada).",
          "\t */",
          "\tstatic double[] escada(int toneis) {",
          "\t\treturn switch (toneis) {"]
    for n in sorted(TONEIS):
        L.append(f"\t\t\tcase {n} -> new double[] {{" + ", ".join(_n(round(v, 4)) for v in escada_no_aviao(n)) + "};")
    L += ["\t\t\tdefault -> throw new IllegalArgumentException(\"jato_regional: não tem \" + toneis + \" tonéis\");", "\t\t};", "\t}", "}"]
    destino = os.path.join(_RAIZ, "mods", "carros", "src", "main", "java", "com", "devilsden", "carros", "FamiliaJatoRegional.java")
    with open(destino, "w", encoding="utf-8", newline="\n") as arq:
        arq.write("\n".join(L) + "\n")
    print("escrito:", destino)


def medir_textura(imprimir=True):
    """A soma da memória dos PNG desta família (RGBA, sem mipmap: a largura x a altura x 4 de cada PNG, pelos cabeçalhos), em MB
    (10^6 bytes, como o doc 13 mede o jato_medio)."""
    import struct
    pasta = os.path.join(_RAIZ, "mods", "carros", "src", "main", "resources", "assets", "devilsden_carros", "textures", "carro")
    total = 0
    por_tipo = {}
    for arq in sorted(os.listdir(pasta)):
        dono = next((t for t in TIPOS if arq.startswith(t + "_")), None)
        if dono is None or not arq.endswith(".png"):
            continue
        with open(os.path.join(pasta, arq), "rb") as f:
            cab = f.read(24)
        w, h = struct.unpack(">II", cab[16:24])
        por_tipo[dono] = por_tipo.get(dono, 0) + w * h * 4
        total += w * h * 4
    if imprimir:
        for t in TIPOS:
            print(f"{t}: {por_tipo.get(t, 0) / 1e6:.2f} MB")
        print(f"a família {FAMILIA}: {total / 1e6:.2f} MB")
    return total / 1e6


def medidas():
    """O comprimento, a envergadura (com e sem a ponta curva) e a altura de cada comprimento, contra a referência (m)."""
    for n in sorted(TONEIS):
        comp = (L_NARIZ + n * L_TONEL + L_TONEL_ASA + L_CAUDA) / 16
        p, _, _ = painel_da_asa()
        x_ponta = S_RAIZ + (S_PONTA - S_RAIZ) * math.cos(math.radians(DIEDRO))
        alto = (Y_EIXO + DERIVA_TOPO) / 16
        print(f"{n} tonéis: {comp:.2f} m de comprimento, {2 * x_ponta / 16:.2f} m de envergadura sem a ponta curva, {alto:.2f} m de altura")


def previa_montado():
    """O AVIÃO MONTADO (python lab/veiculos/_jato_regional.py --montado): as seções (secoes) postas como o jogo põe (o Montagem.java),
    com a pintura (--cor, --cor2), a faixa (--faixa 0..2), a cauda (--cauda 0..4), a nacele (--nacele 0..1), os tonéis (--toneis 2|4),
    a ponta curva (--ponta 0|1), a porta 1E aberta com a escada embutida (--escada 0|1), o vidro e a ferrugem (--ferrugem 0..5). As
    vistas: o lado esquerdo, o 3/4 da frente, o 3/4 de trás, de cima, de frente e de baixo (o previa_carros.py desenha)."""
    import previa_carros as pc
    from PIL import Image, ImageDraw
    arg = pc.arg
    n = int(arg("toneis", "2"))
    ponta = arg("ponta", "1") == "1"
    escada = arg("escada", "0") == "1"
    vidro = arg("vidro", "inteiro")
    ferrugem = int(arg("ferrugem", "1"))
    escala = float(arg("escala", "1.8"))
    cor = tuple(int(arg("cor", "D8D6CE")[i:i + 2], 16) for i in (0, 2, 4))
    cor2 = tuple(int(arg("cor2", "2E4262")[i:i + 2], 16) for i in (0, 2, 4))
    cor_asa = tuple(int(arg("cor_asa", "A9ABAD")[i:i + 2], 16) for i in (0, 2, 4))
    variantes = {"casco": int(arg("faixa", "1")), "deriva": int(arg("cauda", "1")), "motor": int(arg("nacele", "1"))}
    if ferrugem >= 5:
        cor, cor2, cor_asa = av.queimada(cor), av.queimada(cor2), av.queimada(cor_asa)
    cache = {}
    polis = []
    lista = secoes(n)
    fuselagem = [s for s in lista if s[0] in ("NARIZ", "TONEL", "TONEL_ASA", "CAUDA")]
    j_tonel = 0
    so = [v for v in arg("so", "").split(",") if v]
    for papel, tipo, x, y, z, rol, lado, viravel in lista:
        if so and papel not in so:
            continue
        if tipo == "TONEL":
            tipo = "AVIAO_JR_TONEL_A" if j_tonel % 2 == 0 else "AVIAO_JR_TONEL_B"
            j_tonel += 1
        nome = tipo.lower()
        if nome not in cache:
            mm = gc.gerar(nome)
            pc.subpartes(mm)
            cache[nome] = mm
        m = cache[nome]
        base, det, ferr = m.texturas
        ligar = set()
        if papel in ("NARIZ", "TONEL", "TONEL_ASA") and (papel, tipo) != fuselagem[-1][:2]:
            ligar.add("cinta_tras")
        ligar |= {"trem", "trem_e", "trem_d"}
        if papel == "NARIZ" and escada:
            ligar.add("escada_embutida")
        if lado != 0 and papel != "MOTOR":
            ligar.add("carenagens_baixo" if lado < 0 else "carenagens_cima")
            if ponta:
                ligar.add("ponta_curva_cima" if lado < 0 else "ponta_curva_baixo")
        pose = {"ocultos": [], "rotacoes": {}}
        pc.esconder_formas(m, pose, {}, ",".join(sorted(ligar)) or "nenhum")
        pose["ocultos"] += ["aros", "aros_n", "aros_e", "aros_d", "vidro_trincado" if vidro != "trincado" else "vidro_inteiro"]
        if vidro == "sem":
            pose["ocultos"] += ["vidro_inteiro", "vidro_trincado"]
        if papel == "NARIZ" and escada:
            # a porta 1E aberta (o CarroRenderer: 1,1 rad em volta da dobradiça; no modelo, o Y trocado: a esquerda gira +)
            pose["rotacoes"]["porta_esquerda"] = (0, 1.1, 0)
        k = variantes["deriva"] if papel == "DERIVA" else variantes["motor"] if papel == "MOTOR" else variantes["casco"]
        vs = getattr(m, "pintura2_variantes", [])
        base2 = vs[k - 1] if 0 < k <= len(vs) else None
        c1 = cor_asa if papel in ("ASA_EXT", "PROFUNDOR") else cor
        tex = pc.textura_composta(base, det, ferr, c1, "inteiro", ferrugem, base2, cor2, getattr(m, "ferrugem_destroco", None),
                                  getattr(m, "ferrugem_queimado", None))
        Rr = pc.rot_z(math.radians(-rol))
        desl = np.array([x, y, z], float)
        troca = {"c": "b", "b": "c", "l": "o", "o": "l"} if abs(rol) > 90 else {}
        esc = getattr(m, "escala", 1)
        for face, pts, uvs in pc.montar(m, pose):
            polis.append((troca.get(face, face), [Rr @ (q * esc) + desl for q in pts], uvs, tex, False))
    nome_da_ferrugem = {0: "nenhuma", 1: "pouca", 2: "média", 3: "muita", 4: "o destroço", 5: "o queimado"}.get(ferrugem, str(ferrugem))
    titulo = (f"{FAMILIA}: {n} tonéis, ponta curva {'sim' if ponta else 'não'}, escada embutida {'sim' if escada else 'não'}, vidro {vidro},"
              f" ferrugem {ferrugem} ({nome_da_ferrugem}), faixa {variantes['casco']}, cauda {variantes['deriva']}")
    vistas = arg("vistas", "")
    nomes = [("lado esquerdo", pc.VISTAS["lado esquerdo"]), ("3/4 da frente", pc.vista_obliqua(35, 22)), ("3/4 de trás", pc.vista_obliqua(150, 25)),
             ("cima", pc.VISTAS["cima"]), ("frente", pc.VISTAS["frente"]), ("de baixo", pc.vista_obliqua(60, -30))]
    if vistas == "porta":
        nomes = [("a porta 1E, 3/4 da frente", pc.vista_obliqua(40, 12)), ("a porta 1E, de lado", pc.vista_obliqua(5, 4)),
                 ("a porta 1E, de cima", pc.vista_obliqua(20, 55))]
        # só o nariz e o tonel da frente (a escada de perto)
        zs = [p[2] for _, pts, _, _, _ in polis for p in pts]
        corte = min(zs) + 190
        polis = [q for q in polis if max(p[2] for p in q[1]) < corte]
    imagens = []
    for nome_v, v in nomes:
        pc.VISTAS["_tmp"] = v
        imagens.append((nome_v, pc.desenhar(polis, None, "_tmp", escala)))
    margem = 10
    meio = (len(imagens) + 1) // 2
    largura = margem + max(im.width for _, im in imagens[:meio]) + margem + (max(im.width for _, im in imagens[meio:]) + margem if imagens[meio:] else 0)
    col1 = 34 + sum(im.height + 14 + margem for _, im in imagens[:meio])
    col2 = 34 + sum(im.height + 14 + margem for _, im in imagens[meio:])
    folha = Image.new("RGB", (largura, max(col1, col2)), (200, 198, 192))
    d = ImageDraw.Draw(folha)
    d.text((margem, 4), titulo, fill=(20, 20, 20))
    x0 = margem
    for coluna in (imagens[:meio], imagens[meio:]):
        if not coluna:
            continue
        y = 34
        for nome_v, im in coluna:
            d.text((x0, y - 14), nome_v, fill=(20, 20, 20))
            folha.paste(im, (x0, y))
            y += im.height + 14 + margem
        x0 += max(im.width for _, im in coluna) + margem
    destino = arg("saida", os.path.join(os.environ.get("TEMP", "."), f"previa_{FAMILIA}_montado.png"))
    folha.save(destino)
    print("prévia:", destino, folha.size)


def meta(tipo, papel, massa, extras=None):
    """O META de um tipo desta família (o lab/tipos_java.py escreve a ficha)."""
    return {"tipo": tipo, "categoria": "AVIAO", "familia": FAMILIA, "papel": papel, "massa": massa, "portas": 3 if papel == "NARIZ" else 0,
            "fundoSemRodas": 0, "amassa": True, "extras": extras or {}}


if __name__ == "__main__":
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:                                                  # noqa: BLE001
        pass
    if "--familia" in sys.argv:
        familia_java()
    elif "--montado" in sys.argv:
        previa_montado()
    elif "--textura" in sys.argv:
        medir_textura()
    elif "--medidas" in sys.argv:
        medidas()
    else:
        print(__doc__)
        print("    python lab/veiculos/_jato_regional.py --familia | --montado [...] | --textura | --medidas")
