# -*- coding: utf-8 -*-
"""AJUDA do INTERMUNICIPAL (M4A2b, 08/10/2026): as três famílias dos voos de até uma hora (o pedido do dono: "intermunicipal (voos
de até uma hora, aviões 'teco-teco')"), o teco_teco, o bimotor e o turboelice_regional. O "_" do nome: o gerador não lê este
arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos); os tipos são os aviao_tt_*.py, aviao_bm_*.py e aviao_tr_*.py
desta pasta. A base (a seção, a montagem, o desgaste, a pintura 2 em variantes) é a do M4A2a (lab/veiculos/_aviao.py e
docs/arquitetura/13-os-avioes.md); aqui ficam a geometria das três famílias, as formas dos amassados delas, a ficha da família
(FamiliasIntermunicipais.java: python lab/veiculos/_intermunicipal.py --familia) e a prévia do avião montado (--previa FAMILIA).
Tudo é proposta do agente; a palavra final é a foto no jogo.

*** AS FAMÍLIAS ***
- teco_teco (o Cessna 172 de referência, sem marca nem nome: 8,3 x 11,0 x 2,7 m): asa alta, um motor, hélice de 2 pás no triciclo
  e de 3 na bequilha (o "comprimento" 1 é o triciclo, o 2 é a bequilha, parada de nariz ~10 graus para cima); 3 seções (a crítica
  do M4A2, 10: o teco-teco também se destrói): a CABINE (o papel NARIZ: o motor, a hélice, a cabine, o trem e as escoras), a ASA
  inteira (o papel TONEL_ASA: as duas metades numa seção só, sem diedro, a lona rasgada é a forma "sem_coroa" do teto) e a CAUDA (o
  cone, a deriva e o profundor).
- bimotor (o Baron 58 de referência: 9,1 x 11,5 x 3,0 m): asa baixa com diedro, dois motores de hélice de 3 pás; 5 seções: a CABINE
  (NARIZ), a ASA (TONEL_ASA, com o trem principal), a CAUDA e os dois MOTORES.
- turboelice_regional (o ATR 72 e o ATR 42 de referência: 27,2 e 22,7 m, envergadura de 27,1 m): asa alta, cauda em T, dois
  turbo-hélices de 6 pás; o comprimento 1 (um tonel) e o 2 (dois tonéis); 9 e 10 seções: o NARIZ, os TONÉIS (a e b), o TONEL DA ASA
  (a carenagem da asa em cima e as dos trens embaixo, com o trem principal), a CAUDA (a porta de trás com a escada embutida), a
  DERIVA (com o profundor em T: meia escala), as ASAS (uma por lado, a direita é a esquerda girada 180 graus) e os MOTORES.

*** A HÉLICE ***
A hélice e o spinner são o ACESSÓRIO "helice" (o grupo "extra_helice"), com as caixas do disco no bit dele: a hélice que falta
desliga o desenho e a colisão juntos (⛑ 08/10/2026, a revisão do M4A2b: ela morava no grupo "porta_direita" dos motores, a "porta
que falta" escondia o desenho, e as caixas do disco, 3,4 x 3,9 m no turbo-hélice, ficavam como uma parede invisível). Quem liga é o
acabamento (Intermunicipais.acabamento: a inteira e a torta; a Montagem sozinha monta o avião sem hélice). A torta é a forma
"bocal_amassado" da frente dos MOTORES e a "radome_rachado" da cabine do teco-teco; no teco-teco, a que falta é ainda a forma
"radome_arrancado" (o capô arrancado, o motor à mostra), e o Intermunicipais.coerente desliga o acessório com ela.

*** O CASCO DOS PEQUENOS ***
O teco-teco e o bimotor têm o casco de anéis de placas giradas como o jato (o _aviao.py), mas a seção é uma SUPERELIPSE (a meia
largura, o y de baixo, o y de cima e o expoente: o "caixote arredondado" da fuselagem dos pequenos) e não um círculo. As
convenções são as de lab/gera_carros.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X. Sem palavra, sem
letra, sem número, sem matrícula, sem logotipo, sem bandeira.
"""
import copy
import math
import os
import sys
import zlib

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)

# ⚠ só constantes antes dos imports (o aviso do _aviao.py e do _trem.py: o gerador, rodando como script, lê esta pasta de novo
# durante o import, e o _aviao pode estar no meio do carregamento): nada do _aviao é usado na carga deste arquivo
FAMILIAS = ("teco_teco", "bimotor", "turboelice_regional")

# ======================================================================================== o teco-teco (o Cessna 172)
# d: a distância da ponta do spinner (px); o z do avião é d - TT_Z0 (o z = 0 no meio da corda da asa)
TT_Z0 = 46
TT_N = 12                    # as placas da volta do casco
TT_EIXO_HELICE = 20.0        # a altura do eixo da hélice (y do avião)
TT_RAIO_HELICE = 15          # o raio da hélice (Ø 1,9 m)
TT_JUNTA = 72                # a junta da cabine com a cauda (d)
# as estações do casco (d, a meia largura, o y de baixo, o y de cima, o expoente da superelipse)
TT_ESTACOES = (
    (6, 6.0, 13.0, 26.0, 2.2), (10, 7.6, 11.0, 27.0, 2.6), (18, 8.8, 9.6, 27.4, 3.0), (28, 9.0, 9.0, 27.6, 3.0),
    (31, 9.0, 8.6, 29.0, 3.0), (35, 9.0, 8.3, 31.0, 3.0), (40, 9.0, 8.0, 32.6, 3.0), (42, 9.0, 8.0, 33.0, 3.0),
    (62, 9.0, 8.0, 33.0, 3.0), (66, 8.7, 9.4, 31.4, 3.0), (70, 8.4, 11.0, 30.0, 3.0), (72, 8.4, 11.0, 30.0, 3.0),
    (74, 8.4, 11.0, 30.0, 3.0), (86, 7.6, 13.2, 28.6, 3.0), (100, 6.4, 15.6, 27.2, 2.8), (114, 5.0, 18.0, 26.2, 2.6),
    (126, 3.6, 20.0, 25.6, 2.4), (132, 2.4, 21.2, 25.2, 2.2),
)
TT_ASA_Y = 35.0              # o plano do meio da asa (y do avião): a pele de baixo em 33 (o teto da cabine), a de cima em 37
TT_ASA_T = 4
TT_ENVERGADURA = 88          # a meia envergadura (px: 11,0 m)
TT_LE, TT_TE = -13.0, 13.0   # o bordo de ataque e o de fuga na raiz (z do avião)
TT_TE_PONTA = 5.0            # o bordo de fuga na ponta (a corda da ponta, 18 px)
TT_X_AFILA = 40.0            # onde a asa começa a afilar
TT_ESCORA = ((8.0, 12.0, 0.0), (42.0, 33.0, -6.0))   # a escora: o pé na fuselagem e a cabeça na asa (x, y, z do avião)
# o trem: o do nariz em d 18 e o principal em d 48 (o triciclo); o principal em d 30 e a bequilha em d 128 (a bequilha)
TT_NARIZ_D, TT_PRINCIPAL_D, TT_X_PRINCIPAL = 18, 48, 20.0
TT_B_PRINCIPAL_D, TT_B_BEQUILHA_D = 30, 128
TT_RODA_NARIZ, TT_RODA_PRINCIPAL, TT_RODA_B, TT_RODA_BEQUILHA = 3, 4, 4.5, 2.5
TT_RODA_QUEBRADA_B = 8.1     # o meio da roda caída de lado da bequilha quebrada (y do avião): o fundo dela a 5,5 px do chão

# ============================================================================================ o bimotor (o Baron 58)
BM_Z0 = 66                   # o z = 0 do avião (d): o meio da corda da raiz da asa
BM_N = 12
BM_JUNTA = 90
BM_ESTACOES = (
    (0, 1.4, 17.0, 20.0, 2.0), (3, 4.4, 15.0, 22.4, 2.2), (8, 6.6, 13.8, 24.4, 2.4), (16, 8.4, 13.0, 25.8, 2.6),
    (26, 9.4, 12.6, 26.8, 2.8), (32, 9.6, 12.4, 27.4, 3.0), (36, 9.6, 12.2, 29.6, 3.0), (40, 9.6, 12.0, 31.8, 3.0),
    (44, 9.6, 12.0, 33.2, 3.0), (48, 9.6, 12.0, 33.6, 3.0), (82, 9.6, 12.0, 33.6, 3.0), (86, 9.2, 12.8, 32.6, 3.0),
    (88, 9.0, 13.4, 32.0, 3.0), (90, 9.0, 13.4, 32.0, 3.0), (92, 9.0, 13.4, 32.0, 3.0), (104, 7.8, 15.4, 30.6, 3.0),
    (118, 6.2, 18.0, 29.4, 2.8), (132, 4.4, 20.6, 28.6, 2.6), (142, 3.0, 22.2, 28.2, 2.4), (146, 2.2, 22.8, 28.0, 2.2),
)
BM_ASA_Y = 13.5              # o plano do meio da asa na raiz (y do avião)
BM_ASA_T = 4
BM_ENVERGADURA = 92
BM_DIEDRO = 6.0
BM_LE_RAIZ, BM_TE_RAIZ = -17.0, 17.0   # a corda da raiz, 34 px (2,1 m)
BM_LE_PONTA, BM_TE_PONTA = -8.0, 8.0   # a corda da ponta, 16 px
BM_X_MOTOR = 42.0            # o meio da nacele (x)
BM_EIXO_HELICE = 21.0
BM_RAIO_HELICE = 15
BM_NACELE = (6.5, 7.5)       # a meia largura e a meia altura da nacele
BM_X_PRINCIPAL = 23.0
BM_NARIZ_D, BM_PRINCIPAL_D = 16, 70
BM_RODA_NARIZ, BM_RODA_PRINCIPAL = 3.5, 4.0

# =================================================================================== o turbo-hélice regional (o ATR 72)
TR_R = 23.0                  # o raio de fora da fuselagem (Ø 46 px = 2,88 m)
TR_T = 2
TR_N = 30
TR_EIXO = 30.0               # a altura do eixo da fuselagem (y do avião)
TR_SOLEIRA = 19.0 - TR_EIXO  # o piso e a soleira das portas, do eixo (1,19 m do chão)
TR_Y_JANELA = 8.0            # o meio das janelas, do eixo
# os comprimentos (px): a fuselagem de 22,0 m (o ATR 42) e 26,5 m (o 72); o profundor em T passa 0,75 m do fim do cone (o
# comprimento de fora a fora, 22,75 e 27,25 m: a referência, 22,67 e 27,17)
TR_L_NARIZ, TR_L_TONEL, TR_L_TONEL_ASA, TR_L_CAUDA = 88, 72, 80, 112
TR_TONEIS = {1: (1, 0), 2: (1, 1)}
TR_ASA_Y = TR_EIXO + TR_R + 3.5        # o plano do meio da asa na raiz (em cima da fuselagem)
TR_ASA_T = 7
TR_RAIZ_X, TR_PONTA_X = 12.0, 216.0    # a raiz (dentro da carenagem, de meia largura 16,5) e a ponta da asa (13,5 m do eixo)
TR_DERIVA_D = 44.0                     # onde a raiz da deriva começa (a distância da junta da frente da cauda: o começo do cone)
TR_DERIVA_Y = 83.0                     # o meio da deriva (y do avião): a raiz em 48, dentro do casco do cone
TR_LE_RAIZ, TR_TE_RAIZ = -16.0, 25.0   # a corda da raiz, 41 px (2,57 m), z do avião (o 0 no meio do tonel da asa)
TR_LE_PONTA, TR_TE_PONTA = -4.0, 18.0  # a corda da ponta, 22 px (1,41 m)
TR_DIEDRO = 2.0
TR_X_MOTOR = 66.0
TR_EIXO_HELICE = 44.0                  # a altura do eixo da hélice (y do avião): a ponta da pá a 0,8 m do chão
TR_RAIO_HELICE = 31
TR_NACELE = 10.5
TR_X_PRINCIPAL = 33.0
TR_RODA_NARIZ, TR_RODA_PRINCIPAL = 5, 7
# o meio das rodas do trem do nariz QUEBRADO, recolhidas no poço (y do eixo): o fundo delas em -23, na linha da barriga (o fundo das
# caixas do nariz ali), 7 px acima do chão do trem inteiro
TR_RODA_RECOLHIDA = -18.0

_AV = None


def av():
    """O _aviao (importado na hora: o gerador lê esta pasta enquanto o _aviao ainda carrega)."""
    global _AV
    if _AV is None:
        import _aviao
        _AV = _aviao
        _remendar_fuligem(_aviao)
    return _AV


def _remendar_fuligem(a):
    """A fuligem das peças planas conta da raiz (a asa esquerda: a raiz em +x, m.planta[0][0]); a ASA INTEIRA do teco-teco e do bimotor
    (as duas metades numa seção só, com a raiz em x = 0) conta do |x|: o ponto do lado direito vira o do esquerdo. Os outros tipos
    (o jato médio) não mudam: o remendo só olha o m.asa_inteira."""
    if getattr(a.fuligem, "_intermunicipal", False):
        return
    original = a.fuligem

    def fuligem(m, c, face, P, classe):
        if getattr(m, "asa_inteira", False):
            P = P.copy()
            P[..., 0] = -np.abs(P[..., 0])
        return original(m, c, face, P, classe)
    fuligem._intermunicipal = True
    a.fuligem = fuligem


def unit(v):
    v = np.asarray(v, float)
    return v / np.linalg.norm(v)


# ===================================================================================================== o casco poligonal


def vertices(est, n):
    """Os vértices da seção (a superelipse da estação: (d, a, y de baixo, y de cima, expoente)), no sentido do relógio a partir do
    alto: o vértice j fica no ângulo (j - 0,5)·360/n, e a placa k (entre o vértice k e o k + 1) tem o meio no ângulo k·360/n (a
    convenção do _aviao: a placa 0 é a do alto)."""
    _, a, yb, yt, p = est
    yc, b = (yb + yt) / 2, (yt - yb) / 2
    vs = []
    for j in range(n):
        f = math.radians((j - 0.5) * 360.0 / n)
        s, c = math.sin(f), math.cos(f)
        vs.append(np.array([a * math.copysign(abs(s) ** (2.0 / p), s), yc + b * math.copysign(abs(c) ** (2.0 / p), c)]))
    return vs


def secao_em(estacoes, d):
    """A estação interpolada em d (linear em cada número)."""
    for e0, e1 in zip(estacoes, estacoes[1:]):
        if e0[0] <= d <= e1[0]:
            f = 0.0 if e1[0] == e0[0] else (d - e0[0]) / (e1[0] - e0[0])
            return tuple([d] + [e0[i] + (e1[i] - e0[i]) * f for i in range(1, 5)])
    return estacoes[0] if d < estacoes[0][0] else estacoes[-1]


def anel_poligonal(m, nome, estacoes, n, z_de, y0, zona_de=None, grupo_de=None, cortes=(), fora="casco", dentro="interior_aviao",
                   espessura=1, ancoras=None):
    """O CASCO de anéis de placas giradas (o anel do _aviao com a seção em superelipse): entre cada par de estações, n placas (a
    placa k entre os vértices k e k + 1), cada uma um cubo girado com a face de fora ("c") na linha dos vértices (a pintura) e a de
    dentro num plano à parte (o interior). 'z_de(d)': o z da seção; 'y0': o y do avião que vira o 0 da seção. 'cortes': os d onde
    as placas se dividem (as zonas e as portas; inteiros na placa: a caixa de UV usa a medida inteira). 'ancoras': por trecho, "a" (a
    placa começa exata na estação de cá; a sobra do comprimento inteiro vai para lá) ou "b" (o contrário: a ponta exata é a de lá;
    na junta com a seção vizinha, a ponta exata é a da junta). Devolve os pedaços (com o "k", o "n_anel", o "d0" e o "d1")."""
    a_ = av()
    feitos = []
    for i in range(len(estacoes) - 1):
        e0, e1 = estacoes[i], estacoes[i + 1]
        za, zb = z_de(e0[0]), z_de(e1[0])
        Va, Vb = vertices(e0, n), vertices(e1, n)
        ancora = (ancoras[i] if ancoras else "a")
        for k in range(n):
            ma = (Va[k] + Va[(k + 1) % n]) / 2
            mb = (Vb[k] + Vb[(k + 1) % n]) / 2
            pa = np.array([ma[0], ma[1] - y0, za])
            pb = np.array([mb[0], mb[1] - y0, zb])
            ax = unit(pb - pa)
            ea = Va[(k + 1) % n] - Va[k]
            eb = Vb[(k + 1) % n] - Vb[k]
            no = unit(np.array([-ea[1], ea[0]])) + unit(np.array([-eb[1], eb[0]]))
            er = np.array([no[0], no[1], 0.0])
            n3 = unit(er - er.dot(ax) * ax)
            t = np.cross(n3, ax)
            L_real = float(np.linalg.norm(pb - pa))
            L = math.ceil(L_real - 1e-6)
            W = math.ceil(max(np.linalg.norm(ea), np.linalg.norm(eb)) - 1e-6)
            inicio = pa if ancora == "a" else pb - ax * L
            centro = inicio + ax * L / 2 - n3 * espessura / 2
            Rm = np.column_stack([t, n3, ax])
            off = 0.0 if ancora == "a" else L - L_real
            marcas = [0]
            for dc in cortes:
                if e0[0] < dc < e1[0]:
                    s = int(round((dc - e0[0]) / (e1[0] - e0[0]) * L_real + off))
                    if 0 < s < L:
                        marcas.append(s)
            marcas = sorted(set(marcas + [L]))
            for j in range(len(marcas) - 1):
                s0, s1 = marcas[j], marcas[j + 1]
                # o d do começo e do fim do pedaço (para a zona e as portas)
                d0 = e0[0] + (e1[0] - e0[0]) * max(0.0, (s0 - off)) / L_real
                d1 = e0[0] + (e1[0] - e0[0]) * min(L_real, (s1 - off)) / L_real
                g = grupo_de(k, d0, d1) if grupo_de else "carro"
                zn = zona_de(k, d0, d1) if zona_de else None
                if g is None:
                    continue
                nome_p = f"{nome}{i}_{k}" if len(marcas) == 2 else f"{nome}{i}_{k}_{j}"
                z_loc = (-L / 2 + s0, -L / 2 + s1) if len(marcas) > 2 else None
                c = a_.peca(m, nome_p, centro, (W, espessura, L), Rm, {"c": fora}, g, zn, z_local=z_loc, casco=True, k=k, n_anel=n,
                            base_nome=nome_p, d0=d0, d1=d1)
                feitos.append(c)
                if dentro != "nada":
                    ci = a_.peca(m, nome_p + "_dentro", centro - n3 * espessura / 2, (W, 0, L), Rm, {"b": dentro}, g, zn, z_local=z_loc,
                                 uv=f"dentro/{W}x{(s1 - s0) if z_loc else L}", casco=True, dentro=True, k=k, n_anel=n, base_nome=nome_p,
                                 d0=d0, d1=d1)
                    ci.pop("fonte", None)
                    feitos.append(ci)
    return feitos


def tampa_poligonal(m, nome, est, n, z, y0, normal_z, material="casco", zona=None, grupo="carro", recorte=None):
    """A tampa da ponta do casco (o fim da cauda, a frente do capô): um plano de pé na caixa da seção, recortado pela superelipse
    (o alfa) e virado para 'normal_z' (-1 a frente, +1 trás)."""
    a_ = av()
    _, a, yb, yt, p = est
    w = 2 * math.ceil(a - 1e-6)
    h = math.ceil(yt - yb - 1e-6)
    yc = (yb + yt) / 2 - y0
    face = "n" if normal_z < 0 else "s"

    def dentro(P, Pu, a=a, b=(yt - yb) / 2, yc=yc, p=p, extra=recorte):
        x = np.abs(P[..., 0]) / max(a, 1e-6)
        y = np.abs(P[..., 1] - yc) / max(b, 1e-6)
        ok = x ** p + y ** p <= 1.0
        return ok & extra(P, Pu) if extra else ok
    return a_.peca(m, nome, (0, yc, z), (w, h, 0), None, {face: material}, grupo, zona, recorte=dentro, pintavel=material == "casco")


def zona_por_angulo(k, n, teto=36.0, lados=True):
    """A zona da placa k pelo ângulo do meio dela: o teto (|ângulo| até 'teto' graus), os lados (de teto a 180 - teto) ou nada (a
    barriga)."""
    ang = (k * 360.0 / n) % 360
    if ang <= teto or ang >= 360 - teto:
        return "teto"
    if not lados:
        return None
    if teto < ang < 180 - teto:
        return "lado_d"
    if 180 + teto < ang < 360 - teto:
        return "lado_e"
    return None


# ============================================================================================== a hélice, as rodas, o trem


def helice(m, nome, centro, raio, pas, angulo0, grupo, zona="frente", raio_cubo=3.0, corda=3, passo=18.0, ponta=4):
    """A HÉLICE: 'pas' pás (o cubo girado de cada uma, de 'raio_cubo' até 'raio' do eixo, 'corda' px de largura e 1 de espessura,
    torcida pelo 'passo' em volta do comprimento dela), a primeira no ângulo 'angulo0' (graus a partir do alto, para a direita) e as
    outras a 360/pas; a ponta de cada pá (os últimos 'ponta' px) na cor da ponta (a faixa da hélice, sem letra). O plano da hélice é
    o z do 'centro', o eixo em z. Cada pá tem o "cubo_da_helice" (o ponto do eixo) para a forma da hélice torta."""
    a_ = av()
    cx, cy, cz = centro
    feitas = []
    for i in range(pas):
        al = math.radians(angulo0 + i * 360.0 / pas)
        u = np.array([math.sin(al), math.cos(al), 0.0])              # ao longo da pá
        corda_dir = np.array([math.cos(al), -math.sin(al), 0.0])     # a corda, no plano da hélice
        pp = math.radians(passo)
        x_ = corda_dir * math.cos(pp) + np.array([0, 0, 1.0]) * math.sin(pp)
        z_ = np.cross(x_, u)
        Rm = np.column_stack([x_, u, z_])
        comprimento = raio - raio_cubo
        for parte, (r0, r1, mat) in enumerate(((raio_cubo, raio - ponta, "cor:2F3032"), (raio - ponta, raio, "cor:B89C46"))):
            meio = np.array([cx, cy, cz]) + u * (r0 + r1) / 2
            c = a_.peca(m, f"{nome}_pa{i}_{parte}", meio, (corda, int(round(r1 - r0)), 1), Rm, {f: mat for f in "nslocb"}, grupo, zona,
                        cubo_da_helice=[cx, cy, cz], pa_da_helice=i, raio_da_pa=[r0, r1])
            feitas.append(c)
        del comprimento
    return feitas


def spinner(m, nome, centro, raio, comprimento, grupo, zona="frente", material="casco"):
    """O SPINNER (o cone da frente da hélice): três discos que afinam (cubos de pé), do plano da hélice para a frente."""
    a_ = av()
    cx, cy, cz = centro
    feitos = []
    passos = [(1.0, 0.45), (0.72, 0.3), (0.42, 0.25)]
    z = cz
    for i, (f, frac) in enumerate(passos):
        L = max(1, int(round(comprimento * frac)))
        lado = max(1, int(round(2 * raio * f)))
        faces = {"n": material, "l": material, "o": material, "c": material, "b": material}
        c = a_.peca(m, f"{nome}{i}", (cx, cy, z - L / 2), (lado, lado, L), None, faces, grupo, zona, pintavel=material == "casco")
        feitos.append(c)
        if lado >= 3:
            # o mesmo disco girado 45 graus, 1 px mais curto e meio px para trás (a frente dele não fica no plano da do outro: o
            # spinner de oito lados)
            lado2 = max(1, lado - 1)
            c2 = a_.peca(m, f"{nome}{i}g", (cx, cy, z - L / 2 + 0.5), (lado2, lado2, max(1, L - 1)), a_.rot_z(math.radians(45)), faces, grupo,
                         zona, pintavel=material == "casco")
            feitos.append(c2)
        z -= L
    return feitos


def roda(m, nome, centro, raio, largura, grupo_pneu, grupo_aro):
    """A roda (o pneu e o aro: o _aviao.roda_de_aviao), com o raio inteiro ou de meio px."""
    av().roda_de_aviao(m, nome, centro, raio, largura, grupo_pneu, grupo_aro)


def barra_entre(m, nome, p0, p1, largura, espessura, material, grupo="carro", zona=None, faces=None, **marcas):
    """Uma barra reta de p0 a p1 (um cubo girado com o comprimento inteiro mais perto, a 'largura' em x e a 'espessura' em y do
    cubo, o y do cubo o mais perto possível do +y do mundo): a escora, a perna do trem, a mola."""
    a_ = av()
    p0, p1 = np.asarray(p0, float), np.asarray(p1, float)
    ax = unit(p1 - p0)
    ref = np.array([0.0, 1.0, 0.0]) if abs(ax[1]) < 0.9 else np.array([1.0, 0.0, 0.0])
    y_ = unit(ref - ref.dot(ax) * ax)
    x_ = np.cross(y_, ax)
    L = max(1, int(round(np.linalg.norm(p1 - p0))))
    meio = (p0 + p1) / 2
    fs = faces or {f: material for f in "nslocb"}
    return a_.peca(m, nome, meio, (largura, espessura, L), np.column_stack([x_, y_, ax]), fs, grupo, zona, **marcas)


def caixa_de(pontos, folga=0.0, bit=None):
    """A caixa da colisão (px, inteira para fora) que cobre os pontos."""
    pts = np.asarray(pontos, float)
    lo = [math.floor(v - folga + 1e-6) for v in pts.min(axis=0)]
    hi = [math.ceil(v + folga - 1e-6) for v in pts.max(axis=0)]
    return lo + hi + ([bit] if bit else [])


def caixas_do_casco(estacoes, n, z_de, y0, d0, d1, passo=12, topo=None, encolhe=0.4):
    """As caixas da colisão de um trecho do casco (de d0 a d1): a cada 'passo' px, a caixa dos vértices das duas estações (a seção
    toda, para dentro 'encolhe' px nos cantos), com o topo cortado em 'topo' (y do avião: a asa alta passa por cima da cabine)."""
    caixas = []
    # os trechos iguais (nenhum mais curto que 9 px: a caixa fina cresceria para fora da ponta da seção, e o tipos_java a corta)
    quantos = max(1, int((d1 - d0) // passo))
    passo = (d1 - d0) / quantos
    d = d0
    while d < d1 - 1e-6:
        e = min(d1, d + passo)
        if d1 - e < 1e-6:
            e = d1
        pts = []
        for dd in (d, e):
            est = secao_em(estacoes, dd)
            for v in vertices(est, n):
                pts.append([v[0], v[1], dd])
        pts = np.array(pts)
        lo_y = pts[:, 1].min() + encolhe
        hi_y = pts[:, 1].max() - encolhe
        if topo is not None:
            hi_y = min(hi_y, topo)
        a = np.abs(pts[:, 0]).max() - encolhe
        caixas.append([-a, lo_y - y0, z_de(d), a, hi_y - y0, z_de(e)])
        d = e
    return caixas


def grupos_do_carro(m):
    av().gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")


# ============================================================================================================ a arte


def _janela_do_tt(P, d_de, y0):
    """As janelas do teco-teco (a máscara do furo): o para-brisa (de d 29 a 41, por cima do capô, sem as colunas do canto), a janela
    de trás do lado (d 56 a 66) e a de trás de cima (d 63 a 70: a "omni-vision"), no espaço da seção (y0: o y do avião do 0)."""
    x, y, z = P[..., 0], P[..., 1] + y0, P[..., 2]
    d = d_de(z)
    furo = np.zeros(P.shape[:2], bool)
    furo |= (d >= 29.5) & (d <= 40.6) & (y > 27.6) & (np.abs(x) < 7.4)
    lado = np.abs(x) > 7.0
    furo |= lado & (d >= 56.5) & (d <= 65.5) & (y >= 21.0) & (y <= 29.6) & ~((d > 63.5) & (y < 23.5))
    return furo


def _moldura(furo_fn, P, borda=1.0):
    """A moldura de borracha de um furo: os pontos a até 'borda' px dele que não são o furo (pela grade da face)."""
    f = furo_fn(P)
    if not f.any():
        return np.zeros(P.shape[:2], bool)
    h, w = f.shape
    perto = f.copy()
    for dv in (-1, 0, 1):
        for du in (-1, 0, 1):
            perto[max(0, dv):h + min(0, dv), max(0, du):w + min(0, du)] |= f[max(0, -dv):h + min(0, -dv), max(0, -du):w + min(0, -du)]
    return perto & ~f


def pos_pintura(m):
    """Depois da pintura: o pos_pintura do _aviao (os furos, o vidro, o desgaste, as variantes, o espelho, as camadas 4 e 5) e, nos
    pequenos, o vidro pintado das portas (a janela da porta é o vidro escuro nos detalhes, que abre com a porta: o vidro dos grupos
    "vidro_*" não anda com a porta) sem a ferrugem por cima."""
    a_ = av()
    a_.pos_pintura(m)
    base, det, ferr = m.texturas
    d = det["inteiro"]
    for c in m.cubos:
        jp = c.get("janela_da_porta")
        if not jp or "uv_de" in c or c["faces"].get("c", "nada") == "nada":
            continue
        reg = a_.gc.regioes(c)["c"]
        u0, v0, u1, v1 = reg
        if u1 <= u0 or v1 <= v0:
            continue
        P, _ = a_.pontos_da_face(c, "c")
        z0, z1, y0_, y1_ = jp
        y0m = c.get("y0_do_aviao", 0.0)
        dz = m.d_de(P[..., 2])
        yy = P[..., 1] + y0m
        vid = (dz >= z0) & (dz <= z1) & (yy >= y0_) & (yy <= y1_) & (base[v0:v1, u0:u1, 3] > 0)
        if not vid.any():
            continue
        cor = np.array([46, 56, 62], np.uint8)
        refl = ((np.floor(dz * 1.0) + np.floor(yy)) % 7) == 0
        sl = (slice(v0, v1), slice(u0, u1))
        d[sl][vid, :3] = cor
        d[sl][vid & refl, :3] = (80, 94, 102)
        d[sl][vid, 3] = 255
        for f in ferr:
            f[sl][vid, 3] = 0


def arte_de_furos(m, furos, molduras=True):
    """A Arte da seção com os furos dados (funções P -> máscara): o _aviao.Arte sem as janelas de lista (as dos pequenos são outras)."""
    a = av().Arte()
    a.janelas = []
    a.furos = list(furos)
    if molduras:
        a.molduras = [lambda P, fn=fn: _moldura(fn, P) for fn in furos]
    return a


# ===================================================================================================== a preparação


def preparar(m, papel_das_formas, familia, papel_do_desgaste=None):
    """As chaves de todo tipo destas famílias: o _aviao.preparar (as formas do papel, o desgaste, a meia escala das peças planas),
    a forma própria destas famílias (forma_propria, abaixo) e o pos_pintura com o vidro das portas dos pequenos."""
    a_ = av()
    a_.preparar(m, papel_das_formas)
    m.familia_im = familia
    m.formas_chave = papel_das_formas
    m.forma_propria = forma_propria
    m.pos_pintura = pos_pintura
    if papel_do_desgaste:
        m.papel = papel_do_desgaste
    return m


def regra(raio, lado, cada_placa, passo_z, fontes_y, raio_da_nacele=10.0, alcance=120.0):
    return av().RegraDoDesgaste(raio=raio, lado=lado, cada_placa=cada_placa, passo_z=passo_z, fontes_y=fontes_y, raio_da_nacele=raio_da_nacele,
                                alcance_da_fuligem=alcance)


def portas_no_casco(m, pecas, porta, k_porta, grupo, janela=None, y0=0.0):
    """As PORTAS no casco (o jeito do nariz do _aviao): o pedaço da placa que cai no vão vira a porta (o grupo dela, recortado pelo
    contorno: "porta"), e o que sobra fica no casco com o furo (em_volta_da_porta). 'porta': (z0, z1, y0, y1, lado) no espaço da
    seção; 'k_porta': as placas do lado da porta; 'janela': (d0, d1, y0, y1) do vidro pintado da porta (y do avião)."""
    a_ = av()
    saida = []
    z0, z1, py0, py1, lado = porta
    for c in pecas:
        if c.get("dentro") or c["k"] not in k_porta:
            saida.append(c)
            continue
        zm = (c["de"][2] + c["ate"][2]) / 2
        if not (z0 - 0.5 <= zm <= z1 + 0.5):
            saida.append(c)
            continue
        P, _ = a_.pontos_da_face(c, "c")
        dentro, _ = a_.contorno(P, z0, z1, py0, py1, lado)
        if dentro.any():
            p = copy.deepcopy(c)
            p["nome"] = c["nome"] + "_porta"
            p["grupo"] = grupo
            p["porta"] = porta
            p["zona"] = None
            if janela is not None:
                p["janela_da_porta"] = janela
                p["y0_do_aviao"] = y0
            m.cubos.append(p)
            saida.append(p)
        if dentro.all():
            m.cubos.remove(c)
            continue
        c["em_volta_da_porta"] = True
        saida.append(c)
    return saida


def piso_e_bancos(m, z0, z1, y_piso, meia, bancos, y0):
    """O piso da cabine dos pequenos (o escuro que se vê pelas janelas) e os bancos (só de perto: o grupo "perto_poltronas")."""
    a_ = av()
    z = z0
    i = 0
    while z < z1 - 1e-6:
        passo = min(8, z1 - z)
        a_.peca(m, f"piso_{i}", (0, y_piso - y0, z + passo / 2), (2 * meia, 0, passo), None, {"c": "interior_aviao"}, uv=f"piso/{passo}")
        z += passo
        i += 1
    m.grupo("perto_poltronas", (0, 0, 0))
    for j, (zb, xs) in enumerate(bancos):
        for x in xs:
            a_.peca(m, f"banco_{j}_{int(x) + 50}", (x, y_piso - y0 + 2, zb), (5, 4, 5), None, {f: "assento" for f in "nslocb" if f != "b"},
                    "perto_poltronas", uv="poltrona/assento")
            a_.peca(m, f"encosto_{j}_{int(x) + 50}", (x, y_piso - y0 + 6, zb + 3), (5, 6, 1), None, {f: "assento" for f in "nslocb" if f != "b"},
                    "perto_poltronas", uv="poltrona/encosto")


# ============================================================================================================ o teco-teco


TT_PORTA = (36.0, 54.0, 10.0, 31.0)          # d0, d1, y0, y1 (y do avião)
TT_JANELA_PORTA = (38.0, 52.0, 21.0, 30.4)


def variantes_dos_pequenos(d_de, y0, junta, estacoes=None, faixa_y=17.0, barriga_y=15.0):
    """As variantes da pintura 2 da fuselagem do teco-teco e do bimotor (os padrões das pinturas particulares, sem palavra): 1 a
    FAIXA dupla do lado (do capô à cauda, subindo para a deriva), 2 a BARRIGA (as duas cores: a de baixo é a cor 2), 3 o CAPÔ (a
    frente e o spinner). Pelo ponto no avião (o y do avião e o d), para correr sem emenda da cabine para a cauda; a cauda tem ainda a
    DERIVA (4) e as PONTAS (5)."""
    def y_(P):
        return P[..., 1] + y0

    def d_(P):
        return d_de(P[..., 2])

    def sobe(P):
        return np.clip((d_(P) - junta) * 0.10, 0, 6)

    est = estacoes or TT_ESTACOES
    ds = np.array([e[0] for e in est], float)
    meias = np.array([e[1] for e in est], float)

    def no_casco(P):
        # só a fuselagem (o profundor e a deriva ficam de fora): |x| até a meia largura da estação, mais 0,6 px
        return np.abs(P[..., 0]) <= np.interp(d_(P), ds, meias) + 0.6

    def faixa(P):
        y = y_(P) - sobe(P)
        return ((d_(P) >= 7) & (((y >= faixa_y) & (y <= faixa_y + 2.2)) | ((y >= faixa_y + 3.2) & (y <= faixa_y + 4.2)))
                & (np.abs(P[..., 0]) > 3) & no_casco(P))

    def barriga(P):
        return (y_(P) <= barriga_y + sobe(P) * 0.9) & (d_(P) >= 4) & no_casco(P)

    def capo(P):
        return d_(P) <= 27.0
    return faixa, barriga, capo


def tt_cabine(nome, bequilha=False):
    """A CABINE do teco-teco (de d 0 a 72: 4,5 m): o spinner e a hélice (o acessório "helice": 2 pás deitadas no triciclo; 3 na
    bequilha), o capô com as bocas do ar, o para-brisa, as portas (abrem: a dobradiça na frente; a janela da porta é o vidro pintado),
    as janelas de trás (e a de cima, no triciclo), as escoras da asa (no teto, com caixas), o piso e os bancos, o trem ("trem": o do
    nariz e o principal de mola no triciclo; o principal mais à frente na bequilha, cuja bequilha fica na cauda), o trem quebrado e a
    carenagem das rodas (acessório).
    Debaixo da asa (de d 40 a 60), a placa do alto não existe: o teto da cabine é a asa. A origem: o meio do comprimento (d 36), na
    altura 20 do avião."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "nariz", "teco_teco")
    D_MEIO, Y0 = 36.0, 20.0
    m.d_de = lambda z: z + D_MEIO
    m.y0_do_aviao = Y0

    def z_de(d):
        return d - D_MEIO
    m.desgaste = regra(raio=12.5, lado=6.0, cada_placa=3, passo_z=24, fontes_y=(-8.0, 6.0), alcance=90.0)

    def furo(P):
        f = _janela_do_tt(P, m.d_de, Y0)
        if bequilha:
            f &= m.d_de(P[..., 2]) < 62.0
        return f
    m.arte = arte_de_furos(m, [furo])
    porta_e = (z_de(TT_PORTA[0]), z_de(TT_PORTA[1]), TT_PORTA[2] - Y0, TT_PORTA[3] - Y0, -1)
    porta_d = porta_e[:4] + (1,)
    m.arte.portas = [porta_e, porta_d]
    faixa, barriga, capo = variantes_dos_pequenos(m.d_de, Y0, TT_JUNTA)
    m.arte.padroes = [faixa, barriga, capo]
    estacoes = [e for e in TT_ESTACOES if e[0] <= TT_JUNTA]

    def zona(k, d0, d1):
        ang = (k * 360.0 / TT_N) % 360
        if d1 <= 26.6:
            return "frente"
        if d1 <= 42.6 and (ang <= 75 or ang >= 285):
            return "frente"
        if d0 >= 61.4:
            return "traseira"
        if ang <= 36 or ang >= 324:
            return "teto"
        return None

    def grupo(k, d0, d1):
        # debaixo da asa, a placa do alto não existe (o teto é a asa: as faces no mesmo plano brigariam)
        if k == 0 and d0 >= 39.5 and d1 <= 60.5:
            return None
        return "carro"
    ancoras = ["a"] * (len(estacoes) - 2) + ["b"]
    pecas = anel_poligonal(m, "casco_", estacoes, TT_N, z_de, Y0, zona_de=zona, grupo_de=grupo, cortes=(26.6, 36, 40, 42.6, 54, 60, 61.4),
                           ancoras=ancoras)
    for c in pecas:
        c["pintavel"] = True
    k_lado_e = {k for k in range(TT_N) if 200 <= (k * 360.0 / TT_N) % 360 <= 340}
    k_lado_d = {k for k in range(TT_N) if 20 <= (k * 360.0 / TT_N) % 360 <= 160}
    m.grupo("porta_esquerda", (-9.0, (TT_PORTA[2] + TT_PORTA[3]) / 2 - Y0, porta_e[0]))
    m.grupo("porta_direita", (9.0, (TT_PORTA[2] + TT_PORTA[3]) / 2 - Y0, porta_e[0]))
    pecas = portas_no_casco(m, pecas, porta_e, k_lado_e, "porta_esquerda", TT_JANELA_PORTA, Y0)
    pecas = portas_no_casco(m, pecas, porta_d, k_lado_d, "porta_direita", TT_JANELA_PORTA, Y0)
    a_.vidros(m, [c for c in pecas if c in m.cubos and c["grupo"] == "carro"])
    # a frente do capô (de pé em d 6) com as duas bocas de ar escuras dos lados do spinner
    tampa_poligonal(m, "capo_frente", TT_ESTACOES[0], TT_N, z_de(6), Y0, -1, zona="frente")
    for s in (-1, 1):
        a_.peca(m, f"boca_{'ed'[s > 0]}", (s * 3.5, TT_EIXO_HELICE - 4.5 - Y0, z_de(6) - 0.4), (3, 2, 0), None, {"n": "escape"}, zona="frente")
    # o spinner e a hélice (a deitada no triciclo; a de 3 pás na bequilha): o acessório "helice" (a que falta desliga o desenho e a
    # caixa juntos; a revisão do M4A2b)
    cubo = (0.0, TT_EIXO_HELICE - Y0, z_de(5))
    m.grupo("extra_helice", cubo)
    spinner(m, "spinner", cubo, 3.0, 5.0, "extra_helice")
    helice(m, "helice", cubo, TT_RAIO_HELICE, 3 if bequilha else 2, 0.0 if bequilha else 90.0, "extra_helice")
    # o painel, o piso e os bancos (2 + 2)
    a_.peca(m, "painel", (0, 22 - Y0, z_de(30.5)), (16, 5, 2), None, {"s": "interior_aviao", "c": "interior_aviao"})
    piso_e_bancos(m, z_de(29), z_de(68), 10.0, 8, [(z_de(42), (-4, 4)), (z_de(54), (-4, 4))], Y0)
    # as escoras da asa (no teto: na forma "afundado" entortam, na "sem_coroa" quebram)
    (xa, ya, za), (xb, yb, zb) = TT_ESCORA
    for s in (-1, 1):
        barra_entre(m, f"escora_{'ed'[s > 0]}", (s * xa, ya - Y0, za + TT_Z0 - D_MEIO), (s * xb, yb - Y0 - 0.5, zb + TT_Z0 - D_MEIO), 3, 1,
                    "casco", zona="teto", pintavel=True, escora=True)
    _tt_trem(m, bequilha, z_de, Y0)
    grupos_do_carro(m)
    # as caixas da colisão: o casco (o topo em 27: a asa passa por cima, com a caixa dela de 30,5 a 39,5; no capotado, de rodas
    # para cima no topo das asas, o topo da cabine fica 10 px acima do chão e a primeira célula dela é a de cima da da asa: em 30, as
    # duas ficavam com a célula do chão, e a cabine ganhava a coluna do meio da asa), a hélice, o trem, o trem quebrado, a carenagem
    # das rodas
    caixas = caixas_do_casco(estacoes, TT_N, z_de, Y0, 6, TT_JUNTA, topo=27.0)
    caixas += [av().nucleo()]
    caixas += _tt_caixas_da_helice(bequilha, z_de, Y0)
    caixas += _tt_caixas_das_escoras(m, Y0)
    caixas += _tt_caixas_do_trem(m, bequilha, z_de, Y0)
    m.caixas = caixas
    return m


def _tt_caixas_da_helice(bequilha, z_de, y0):
    """As caixas da hélice (a deitada: a faixa de lado a lado; a de 3 pás: a pá de cima e a faixa das duas de baixo), na espessura
    mínima de 9 px, com o spinner; no bit do acessório "helice" (a que falta não deixa a caixa: a revisão do M4A2b)."""
    y = TT_EIXO_HELICE - y0
    z = z_de(5)
    r = TT_RAIO_HELICE
    if not bequilha:
        return [[-r, y - 4.5, z - 5, r, y + 4.5, z + 4, "helice"]]
    return [[-4.5, y + 4.5, z - 5, 4.5, y + r, z + 4, "helice"], [-math.ceil(r * 0.87), y - math.ceil(r * 0.5) - 0.5, z - 5, math.ceil(r * 0.87),
                                                                    y + 4.5, z + 4, "helice"]]


# as escoras: as caixas em 3 trechos ao longo do x (o topo no fundo da caixa da asa, y 30 do avião: as caixas de seções vizinhas não
# se cruzam; o pedaço de cima de cada escora, de x ~38 a 42, fica dentro da caixa da asa)
TT_ESCORA_TRECHOS = ((8.0, 18.0), (18.0, 28.0), (28.0, 38.0))


def _tt_caixas_das_escoras(m, y0):
    """As CAIXAS DAS ESCORAS da asa (⛑ 08/10/2026, a revisão do M4A2b: a escora de 2,5 m, desenhada, não tinha colisão; a regra das peças
    finas, 9 px ou mais em cada eixo): os pontos da barra (o eixo dela, de 0,5 em 0,5 px, com os 4 cantos da seção de 3 x 1 px)
    divididos pelos TT_ESCORA_TRECHOS do |x|, cada trecho numa caixa inteira para fora, de 9 px no mínimo em cada eixo (crescendo
    para cima e para baixo por igual), com o topo no fundo da caixa da asa (y 30 do avião) e, se ficou baixa, o fundo 9 px abaixo do
    topo. Sem bit: as escoras são da cabine (somem na forma "sem_coroa", e a caixa fica)."""
    a_ = av()
    topo = TT_ASA_Y - 5.0 - y0
    caixas = []
    for c in m.cubos:
        if not c.get("escora"):
            continue
        Rm = a_.matriz(c.get("rot"))
        pv = np.asarray(c.get("pivo") or [0, 0, 0], float)
        de, ate = np.asarray(c["de"], float), np.asarray(c["ate"], float)
        pts = []
        for t in np.linspace(0.0, 1.0, int(math.ceil((ate[2] - de[2]) * 2)) + 1):
            z = de[2] + (ate[2] - de[2]) * t
            for x in (de[0], ate[0]):
                for y in (de[1], ate[1]):
                    pts.append(pv + Rm @ (np.array([x, y, z]) - pv))
        pts = np.array(pts)
        for x0, x1 in TT_ESCORA_TRECHOS:
            sel = pts[(np.abs(pts[:, 0]) >= x0) & (np.abs(pts[:, 0]) <= x1) & (pts[:, 1] <= topo)]
            if len(sel) == 0:
                continue
            lo = [math.floor(v + 1e-6) for v in sel.min(axis=0)]
            hi = [math.ceil(v - 1e-6) for v in sel.max(axis=0)]
            for i in range(3):
                if hi[i] - lo[i] < 9:
                    meio = (lo[i] + hi[i]) / 2
                    lo[i], hi[i] = math.floor(meio - 4.5), math.ceil(meio + 4.5)
            if hi[1] > topo:
                hi[1] = math.floor(topo + 1e-6)
                lo[1] = min(lo[1], hi[1] - 9)
            caixas.append(lo + hi)
    return caixas


def _tt_trem(m, bequilha, z_de, y0):
    """O TREM do teco-teco ("trem"): no triciclo, a perna do nariz (com a roda) e as duas molas do principal (a lâmina de aço da
    fuselagem até o eixo, com a roda); na bequilha, as molas do principal mais à frente (a bequilha é da cauda). O QUEBRADO
    ("trem_quebrado"): no triciclo, a perna do nariz deitada para trás, sem a roda, rente à barriga debaixo do capô (o avião desce
    até o capô encostar); na bequilha, a mola esquerda dobrada para cima e a roda caída de lado, 5,5 px acima do chão (o cavalo-de-pau:
    a asa esquerda desce). ⛑ 08/10/2026, a revisão do M4A2b: a roda torta do triciclo ficava 1 px acima da inteira (o nariz descia 1,7
    grau) e a da bequilha chegava ao chão como uma roda inteira (o avião ficava reto). A CARENAGEM DAS RODAS ("carenagem_das_rodas", a
    polaina): a casca pintada em volta de cada roda, por cima do pneu; sem o trem inteiro, ela sai junto (o Intermunicipais.coerente)."""
    a_ = av()
    m.grupo("extra_trem", (0, 0, 0))
    m.grupo("extra_trem_quebrado", (0, 0, 0))
    m.grupo("extra_carenagem_das_rodas", (0, 0, 0))
    d_pr = TT_B_PRINCIPAL_D if bequilha else TT_PRINCIPAL_D
    r_pr = TT_RODA_B if bequilha else TT_RODA_PRINCIPAL
    # o trem principal inteiro: no "trem" e, no quebrado, as pernas que ficaram (o quebrado é o trem todo, com a perna que quebrou:
    # a Montagem só liga o "trem", e a cena troca um pelo outro)
    for grupo, sufixo, lados in (("extra_trem", "", ("e", "d")), ("extra_trem_quebrado", "q", ("d",) if bequilha else ("e", "d"))):
        for lado in lados:
            s = -1 if lado == "e" else 1
            m.grupo(f"rodas_{lado}{sufixo}", (0, 0, 0), pai=grupo)
            m.grupo(f"aros_{lado}{sufixo}", (0, 0, 0), pai=grupo, oculto=True)
            eixo = (s * TT_X_PRINCIPAL, r_pr - y0, z_de(d_pr))
            barra_entre(m, f"mola_{lado}{sufixo}", (s * 7.0, 9.4 - y0, z_de(d_pr) - (2 if bequilha else 0)),
                        (s * (TT_X_PRINCIPAL - 1.6), r_pr - y0 + 0.5, z_de(d_pr)), 3, 1, "aluminio", grupo, uv=f"trem/mola{lado}")
            roda(m, f"roda_{lado}{sufixo}", eixo, r_pr, 3, f"rodas_{lado}{sufixo}", f"aros_{lado}{sufixo}")
    for lado, s in (("e", -1), ("d", 1)):
        eixo = (s * TT_X_PRINCIPAL, r_pr - y0, z_de(d_pr))
        rr = int(math.ceil(r_pr))
        a_.peca(m, f"polaina_{lado}", (eixo[0], eixo[1] + 1.5, eixo[2] - 1), (5, 2 * rr - 1, 2 * rr + 6), None,
                {"c": "casco", "l": "casco", "o": "casco", "n": "casco", "s": "casco"}, "extra_carenagem_das_rodas", pintavel=True)
    if not bequilha:
        m.grupo("rodas_n", (0, 0, 0), pai="extra_trem")
        m.grupo("aros_n", (0, 0, 0), pai="extra_trem", oculto=True)
        eixo = (0.0, TT_RODA_NARIZ - y0, z_de(TT_NARIZ_D))
        barra_entre(m, "perna_n", (0.0, 11.0 - y0, z_de(TT_NARIZ_D) - 1.5), (0.0, TT_RODA_NARIZ - y0 + 1.0, z_de(TT_NARIZ_D)), 2, 2, "aluminio",
                    "extra_trem")
        roda(m, "roda_n", eixo, TT_RODA_NARIZ, 2, "rodas_n", "aros_n")
        a_.peca(m, "polaina_n", (0.0, eixo[1] + 1.0, eixo[2] - 0.5), (4, 5, 9), None,
                {"c": "casco", "l": "casco", "o": "casco", "n": "casco", "s": "casco"}, "extra_carenagem_das_rodas", pintavel=True)
        # a perna do nariz quebrada, deitada para trás rente à barriga (o pé dela 1 px abaixo da barriga; quase reta: a caixa dela, um
        # retângulo, tem o fundo do pé na frente também, 8 px acima do chão), sem a roda: o capô encosta primeiro (o avião de nariz no
        # chão desce ~13 graus, o capô no chão e a cauda para o alto)
        barra_entre(m, "perna_nq", (0.0, 9.9 - y0, z_de(TT_NARIZ_D) - 1.5), (0.0, 9.1 - y0, z_de(TT_NARIZ_D) + 8.5), 2, 2, "aluminio",
                    "extra_trem_quebrado")
    else:
        # a mola esquerda dobrada para cima e para trás, e a roda caída de lado (o eixo quase em pé) debaixo da raiz da asa: o fundo dela
        # 5,5 px acima do chão (a asa esquerda desce até ela encostar)
        barra_entre(m, "mola_eq", (-7.0, 9.4 - y0, z_de(d_pr) - 2), (-12.0, 8.6 - y0, z_de(d_pr) + 4), 3, 1, "aluminio", "extra_trem_quebrado")
        a_.peca(m, "roda_eq", (-14.5, TT_RODA_QUEBRADA_B - y0, z_de(d_pr) + 6), (3, 9, 9), a_.rot_z(math.radians(75)),
                {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda", "o": "roda"}, "extra_trem_quebrado", uv="roda45q/pneu")


def _tt_caixas_do_trem(m, bequilha, z_de, y0):
    """As caixas do trem (com o bit dele): cada roda com a perna, a do quebrado pelo desenho (caixa_pelo_fundo: o fundo no do desenho)
    e a da carenagem."""
    d_pr = TT_B_PRINCIPAL_D if bequilha else TT_PRINCIPAL_D
    caixas = []
    for s in (-1, 1):
        x0, x1 = sorted((s * (TT_X_PRINCIPAL - 4.5), s * (TT_X_PRINCIPAL + 4.5)))
        caixas.append([x0, -y0, z_de(d_pr) - 4.5, x1, 9 - y0, z_de(d_pr) + 4.5, "trem"])
        caixas.append([x0, 0.5 - y0, z_de(d_pr) - 5.5, x1, 9.5 - y0, z_de(d_pr) + 4.5, "carenagem_das_rodas"])
        if not bequilha or s > 0:
            # a perna que ficou no quebrado
            caixas.append([x0, -y0, z_de(d_pr) - 4.5, x1, 9 - y0, z_de(d_pr) + 4.5, "trem_quebrado"])
    if not bequilha:
        caixas.append([-4.5, -y0, z_de(TT_NARIZ_D) - 4.5, 4.5, 9 - y0, z_de(TT_NARIZ_D) + 4.5, "trem"])
        caixas.append([-4.5, 0.5 - y0, z_de(TT_NARIZ_D) - 5, 4.5, 9.5 - y0, z_de(TT_NARIZ_D) + 4.5, "carenagem_das_rodas"])
        caixas.append(caixa_pelo_fundo(m, ("perna_nq",), "trem_quebrado"))
    else:
        caixas.append(caixa_pelo_fundo(m, ("mola_eq", "roda_eq"), "trem_quebrado"))
    return caixas


def _cantos_dos_cubos(m, nomes):
    """Os cantos girados (px, o espaço da seção) dos cubos com esses nomes."""
    a_ = av()
    pts = []
    for c in m.cubos:
        if c["nome"] not in nomes or c["de"] == c["ate"]:
            continue
        Rm = a_.matriz(c.get("rot"))
        pv = c.get("pivo") or [0, 0, 0]
        for i in range(8):
            p = np.array([c["ate"][k] if (i >> k) & 1 else c["de"][k] for k in range(3)], float) - np.asarray(pv, float)
            pts.append(np.asarray(pv, float) + Rm @ p)
    return pts


def caixa_pelo_fundo(m, nomes, acessorio):
    """A caixa do TREM QUEBRADO pelo desenho (os cubos com esses nomes, girados: o grupo do trem quebrado também tem as pernas que
    ficaram, com as caixas delas), com o FUNDO no do desenho (⛑ 08/10/2026, a revisão do M4A2b): a caixa dos cubos, inteira para fora,
    e a que fica baixa (menos de 9 px) cresce PARA CIMA, para dentro da seção (o lab/tipos_java.py cresceria para os dois lados, e o
    fundo da caixa, abaixo do desenho, seria o apoio da pose; cortada no topo, a do _aviao.caixa_do_grupo também crescia para baixo:
    o trem quebrado do turbo-hélice descia 2 px abaixo do inteiro e o nariz SUBIA); no x e no z, a fina cresce para os dois lados."""
    pts = _cantos_dos_cubos(m, nomes)
    lo = [math.floor(min(p[k] for p in pts) + 1e-6) for k in range(3)]
    hi = [math.ceil(max(p[k] for p in pts) - 1e-6) for k in range(3)]
    for i in (0, 2):
        if hi[i] - lo[i] < 9:
            meio = (lo[i] + hi[i]) / 2
            lo[i], hi[i] = math.floor(meio - 4.5), math.ceil(meio + 4.5)
    hi[1] = max(hi[1], lo[1] + 9)
    return lo + hi + [acessorio]


# ======================================================================================== a asa inteira (o teco-teco, o bimotor)


def _girar_ponto(p, diedro, s):
    """O ponto da metade da asa (o lado s) girado pelo diedro em volta do eixo do avião (a raiz em x = 0)."""
    th = math.radians(s * diedro)
    x, y, z = p
    return (x * math.cos(th) - y * math.sin(th), x * math.sin(th) + y * math.cos(th), z)


def _asa_pecas(m, S, T, le, te, diedro, superficies, x_motor=None, meia_nacele=0.0):
    """As peças da ASA INTEIRA (as duas metades), no espaço da seção (a origem no meio da asa): por metade, os trechos ao longo da
    envergadura (cortados nas superfícies e, no bimotor, no motor), cada um com a pele de cima (o teto), a de baixo (o lado da metade:
    a face de cima dela é o escuro de dentro, que se vê pelos rasgos da lona e debaixo da cabine), o bordo de ataque (a frente); a
    superfície que se mexe (o flap, o aileron: a traseira, com a dobradiça) e a tampa da ponta (o lado). O diedro gira cada metade em
    volta da raiz."""
    a_ = av()
    for s, lado, zona_lado in ((-1, "e", "lado_e"), (1, "d", "lado_d")):
        cortes = {0.0, float(S)}
        for (x0, x1, _) in superficies:
            cortes |= {x0, x1}
        if x_motor is not None:
            cortes |= {x_motor - meia_nacele, x_motor + meia_nacele}
        xs = sorted(cortes)
        R = a_.rot_z(math.radians(s * diedro))

        def hinge_de(x):
            for (x0, x1, frac) in superficies:
                if x0 - 1e-6 <= abs(x) <= x1 + 1e-6:
                    return te(x) - frac * (te(x) - le(x))
            return None

        def recorte(P, Pu, s=s):
            x = P[..., 0] * s
            zz = P[..., 2]
            fim = np.broadcast_to(te(x), P.shape[:2]).astype(float).copy()
            for (x0, x1, frac) in superficies:
                dentro = (x >= x0) & (x <= x1)
                h = te(x) - frac * (te(x) - le(x)) + 2.0
                fim = np.where(dentro, h, fim)
            return (zz >= le(x) + 1.0) & (zz <= fim)
        for j in range(len(xs) - 1):
            xa, xb = xs[j], xs[j + 1]
            lo, hi = xa, xb
            zmin = math.floor(min(le(np.array([xa, xb]))) - 1e-6)
            zmax = math.ceil(max(te(np.array([xa, xb]))) + 1e-6)
            # as medidas pares (a meia escala: a peça de medida ímpar cresce 1 px e encosta na vizinha no mesmo plano)
            zmax += (zmax - zmin) % 2
            mx = s * (lo + hi) / 2
            w = int(round(hi - lo))
            cima = a_.peca(m, f"asa_{lado}{j}_cima", _girar_ponto((mx, T / 2, (zmin + zmax) / 2), diedro, s), (w, 0, zmax - zmin), R,
                           {"c": "casco"}, "carro", "teto", recorte=recorte, pintavel=True, pele_de_asa=True)
            baixo = a_.peca(m, f"asa_{lado}{j}_baixo", _girar_ponto((mx, -T / 2, (zmin + zmax) / 2), diedro, s), (w, 0, zmax - zmin), R,
                            {"b": "casco", "c": "interior_aviao"}, "carro", zona_lado, recorte=recorte, pintavel=True)
            del cima, baixo
            # o bordo de ataque (a barra 1 px mais alta que a pele de cada lado, 3 px para trás da linha)
            p0 = np.array(_girar_ponto((s * xa, 0.0, float(le(np.array(xa)))), diedro, s))
            p1 = np.array(_girar_ponto((s * xb, 0.0, float(le(np.array(xb)))), diedro, s))
            _barra_do_bordo(m, f"asa_{lado}{j}_bordo", p0, p1, 3, T + 2, R, "frente")
        for i, (x0, x1, frac) in enumerate(superficies):
            _superficie(m, f"asa_{lado}_superficie{i}", s, x0, x1, frac, le, te, T, diedro, "traseira")
        # a tampa da ponta (de pé, no lado de fora)
        zl0, zl1 = math.floor(float(le(np.array(S)))), math.ceil(float(te(np.array(S))))
        a_.peca(m, f"asa_{lado}_tampa", _girar_ponto((s * S, 0.0, (zl0 + zl1) / 2), diedro, s), (0, T, zl1 - zl0), R,
                {("l" if s > 0 else "o"): "casco"}, "carro", zona_lado,
                recorte=lambda P, Pu, S=S: (P[..., 2] >= le(np.array(S)) + 1) & (P[..., 2] <= te(np.array(S))), pintavel=True)


def _barra_do_bordo(m, nome, p0, p1, profundo, alto, R, zona):
    """O bordo de ataque de um trecho da asa (a barra do _aviao, girada pelo diedro: o cubo segue a linha de p0 a p1)."""
    a_ = av()
    e = unit(p1 - p0)
    y_ = R @ np.array([0.0, 1.0, 0.0])
    z_ = np.cross(e, y_)
    if z_[2] < 0:
        e = -e
        z_ = np.cross(e, y_)
    L = int(round(np.linalg.norm(p1 - p0)))
    L -= L % 2
    centro = (p0 + p1) / 2 + z_ * profundo / 2
    faces = {"c": "casco", "b": "casco", "n": "casco", "o": "nada", "l": "nada"}
    return a_.peca(m, nome, centro, (L, alto, profundo), np.column_stack([e, y_, z_]), faces, "carro", zona, pintavel=True)


def _superficie(m, nome, s, x0, x1, frac, le, te, T, diedro, zona):
    """A superfície que se mexe (o flap, o aileron): a caixa de dobradiça a dobradiça, 1 px mais fina que a asa de cada lado, que entra
    2 px debaixo da pele, recortada até o bordo de fuga; a dobradiça para a ferrugem (o _aviao.perto_das_dobradicas)."""
    a_ = av()
    R = a_.rot_z(math.radians(s * diedro))

    def h(x):
        return float(te(np.array(x)) - frac * (te(np.array(x)) - le(np.array(x))))
    h0 = np.array(_girar_ponto((s * x0, 0.0, h(x0)), diedro, s))
    h1 = np.array(_girar_ponto((s * x1, 0.0, h(x1)), diedro, s))
    e = unit(h1 - h0)
    y_ = R @ np.array([0.0, 1.0, 0.0])
    zz = np.cross(e, y_)
    if zz[2] < 0:
        e = -e
        zz = np.cross(e, y_)
    L = int(round(np.linalg.norm(h1 - h0)))
    prof = int(math.ceil(max(float(te(np.array(x0))) - h(x0), float(te(np.array(x1))) - h(x1)) + 2))
    centro = (h0 + h1) / 2 + zz * (prof / 2 - 2)

    def dentro(P, Pu, s=s):
        return P[..., 2] <= te(P[..., 0] * s)
    return a_.peca(m, nome, centro, (L, T - 2, prof), np.column_stack([e, y_, zz]), {"c": "casco", "b": "casco", "s": "aluminio"}, "carro",
                   zona, recorte=dentro, espelho_cb=True, pintavel=True, dobradica=(list(h0), list(h1)))


def _asa_caixas(S, T, le, te, diedro, x_motor=None, meia_nacele=0.0, passo=16):
    """As caixas da asa inteira: por metade, em faixas de 'passo' px ao longo da envergadura, do bordo de ataque ao de fuga, 9 px de
    grossura em volta do plano da asa (subindo com o diedro); no bimotor, sem a faixa do motor: de x_motor - meia_nacele a x_motor +
    meia_nacele, a meia largura do bloco do meio do motor (8; a caixa da nacele e o bloco do meio cobrem ali), e os trechos de cada
    lado em faixas iguais (nenhuma fina: a de 4 px crescia para 10 e entrava na nacele)."""
    caixas = []
    for s in (-1, 1):
        x = 0.0
        marcos = [0.0, float(S)]
        if x_motor is not None:
            marcos += [x_motor - meia_nacele, x_motor + meia_nacele]
        trechos = []
        pontos = sorted(set(marcos))
        for a, b in zip(pontos, pontos[1:]):
            if x_motor is not None and a >= x_motor - meia_nacele - 1e-6 and b <= x_motor + meia_nacele + 1e-6:
                continue
            if x_motor is not None:
                quantas = max(1, math.ceil((b - a) / passo - 1e-6))
                trechos += [(a + (b - a) * i / quantas, a + (b - a) * (i + 1) / quantas) for i in range(quantas)]
                continue
            x = a
            while x < b - 1e-6:
                x1 = min(b, x + passo)
                trechos.append((x, x1))
                x = x1
        for (a, b) in trechos:
            zs = [float(le(np.array(v))) for v in (a, b)] + [float(te(np.array(v))) for v in (a, b)]
            ys = [abs(v) * math.tan(math.radians(diedro)) for v in (a, b)]
            x0, x1 = sorted((s * a, s * b))
            caixas.append([round(x0, 3), min(ys) - 4.5, math.floor(min(zs)), round(x1, 3), max(ys) + 4.5, math.ceil(max(zs))])
    return caixas


def tt_asa(nome, bimotor=False):
    """A ASA INTEIRA do teco-teco (as duas metades numa seção só: o papel TONEL_ASA, com as formas da fuselagem): a pele de cima (o
    teto: "afundado", o teto do hangar caído em cima; "sem_coroa", a LONA RASGADA, as nervuras à mostra), a de baixo (os lados: a mossa
    e o raspado de cada metade), o bordo de ataque (a frente: a ruptura), o flap e o aileron (a traseira: a ruptura do bordo de fuga)
    e as tampas das pontas. Sem diedro. A origem: o meio da asa (x 0, y 34,5, o z 0 do avião). No bimotor (o Baron), a asa baixa com o
    diedro de 6 graus, cortada nas naceles (os motores são seções à parte), o trem principal ("trem_e" e "trem_d", que a Montagem
    liga) e os tanques das pontas (acessório)."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    familia = "bimotor" if bimotor else "teco_teco"
    preparar(m, "fuselagem", familia, papel_do_desgaste="asa_int")
    m.asa_inteira = True
    m.s_da_raiz = a_.S_RAIZ
    # a meia escala das peças planas grandes (a textura cai a um quarto; o _aviao.meia_escala: as medidas pares para o desenho x2
    # cair exato, como as rodas do trem do bimotor)
    m.antes_de_empacotar = a_.meia_escala
    if bimotor:
        Y0, T, S, diedro = BM_ASA_Y, BM_ASA_T, BM_ENVERGADURA, BM_DIEDRO

        def le(x):
            return BM_LE_RAIZ + (BM_LE_PONTA - BM_LE_RAIZ) * np.abs(x) / S

        def te(x):
            return BM_TE_RAIZ + (BM_TE_PONTA - BM_TE_RAIZ) * np.abs(x) / S
        superficies = ((12.0, 34.0, 0.27), (52.0, 84.0, 0.28))
        meia = 6.0
    else:
        Y0, T, S, diedro = TT_ASA_Y, TT_ASA_T, TT_ENVERGADURA, 0.0

        def le(x):
            return TT_LE + 0.0 * np.asarray(x, float)

        def te(x):
            x = np.abs(np.asarray(x, float))
            return np.where(x <= TT_X_AFILA, TT_TE, TT_TE + (TT_TE_PONTA - TT_TE) * (x - TT_X_AFILA) / (S - TT_X_AFILA))
        superficies = ((10.0, 40.0, 0.26), (44.0, 80.0, 0.30))
        meia = 0.0
    m.y0_do_aviao = Y0
    m.le_asa, m.te_asa, m.envergadura, m.diedro, m.espessura_asa = le, te, S, diedro, T
    m.planta = [(0.0, float(le(np.array(0.0))))]
    m.desgaste = regra(raio=6.0, lado=60.0, cada_placa=99, passo_z=99, fontes_y=(-2.0, 2.0), alcance=float(S) + 10)
    m.arte = arte_de_furos(m, [])
    # as variantes: 1 as pontas das asas, 2 a faixa atrás do bordo de ataque (os padrões das pinturas particulares)
    m.arte.padroes = [lambda P: np.abs(P[..., 0]) >= S - 14,
                      lambda P: (P[..., 2] >= le(P[..., 0]) + 2.5) & (P[..., 2] <= le(P[..., 0]) + 5.5)]
    _asa_pecas(m, S, T, le, te, diedro, superficies, x_motor=BM_X_MOTOR if bimotor else None, meia_nacele=meia)
    caixas = _asa_caixas(S, T, le, te, diedro, x_motor=BM_X_MOTOR if bimotor else None, meia_nacele=8.0 if bimotor else 0.0)
    if bimotor:
        # debaixo da cabine, o bordo de ataque das caixas do meio fica atrás do bloco do meio da cabine (o z -13 do avião)
        for k in caixas:
            if k[0] < 8 and k[3] > -8:
                k[2] = max(k[2], 45.0 - BM_Z0 + 8)
    caixas.append([-8, -4.5, -8, 8, 4.5, 8])
    if bimotor:
        caixas += _bm_trem_principal(m, Y0)
        caixas += _bm_tanques(m, S, le, te, diedro)
    grupos_do_carro(m)
    m.caixas = caixas
    return m


# ================================================================================================= a cauda dos pequenos


def _painel_horizontal(m, nome, s, x0, x1, le, te, y, T, frac, zona, zona_bordo):
    """Um lado do PROFUNDOR dos pequenos (a planta em x de x0 a x1 do lado s, no plano y): as duas peles (a de baixo copia a arte da
    de cima), o bordo de ataque, o leme de profundidade (a superfície, com a dobradiça) e a tampa da ponta; tudo na zona do lado."""
    a_ = av()

    def h(x):
        return te(x) - frac * (te(x) - le(x))

    def recorte(P, Pu, s=s):
        x = np.abs(P[..., 0])
        return (P[..., 2] >= le(x) + 1.0) & (P[..., 2] <= h(x) + 2.0)
    zmin = math.floor(min(le(x0), le(x1)) - 1e-6)
    zmax = math.ceil(max(te(x0), te(x1)) + 1e-6)
    mx = s * (x0 + x1) / 2
    w = int(round(x1 - x0))
    a_.peca(m, f"{nome}_cima", (mx, y + T / 2, (zmin + zmax) / 2), (w, 0, zmax - zmin), None, {"c": "casco"}, "carro", zona, recorte=recorte,
            pintavel=True, par_pele=f"{nome}_pele")
    a_.peca(m, f"{nome}_baixo", (mx, y - T / 2, (zmin + zmax) / 2), (w, 0, zmax - zmin), None, {"b": "casco"}, "carro", zona, recorte=recorte,
            pintavel=True, par_pele=f"{nome}_pele", copia=True)
    _barra_do_bordo(m, f"{nome}_bordo", np.array([s * x0, y, le(x0)]), np.array([s * x1, y, le(x1)]), 2, T + 2, np.eye(3), zona_bordo)
    h0 = np.array([s * x0, y, h(x0)])
    h1 = np.array([s * x1, y, h(x1)])
    e = unit(h1 - h0)
    zz = np.cross(e, np.array([0.0, 1.0, 0.0]))
    if zz[2] < 0:
        e = -e
        zz = np.cross(e, np.array([0.0, 1.0, 0.0]))
    L = int(round(np.linalg.norm(h1 - h0)))
    prof = int(math.ceil(max(te(x0) - h(x0), te(x1) - h(x1)) + 2))
    a_.peca(m, f"{nome}_leme", (h0 + h1) / 2 + zz * (prof / 2 - 2), (L, max(1, T - 1), prof), np.column_stack([e, [0, 1.0, 0], zz]),
            {"c": "casco", "b": "casco", "s": "aluminio"}, "carro", zona, recorte=lambda P, Pu: P[..., 2] <= te(np.abs(P[..., 0])),
            espelho_cb=True, pintavel=True, dobradica=(list(h0), list(h1)))
    zl0, zl1 = math.floor(le(x1)), math.ceil(te(x1))
    a_.peca(m, f"{nome}_tampa", (s * x1, y, (zl0 + zl1) / 2), (0, T, zl1 - zl0), None, {("l" if s > 0 else "o"): "casco"}, "carro", zona,
            recorte=lambda P, Pu, x1=x1: (P[..., 2] >= le(x1) + 1) & (P[..., 2] <= te(x1)), pintavel=True)


def _deriva_dos_pequenos(m, le, te, y0f, y1f, T, frac, zona_alta, y_corte, nome="deriva"):
    """A DERIVA dos pequenos (no plano x = 0, de y0f a y1f; 'le(y)' e 'te(y)' o z do bordo de ataque e do de fuga): as duas peles de
    pé (cada uma pinta a face de fora), o bordo de ataque (a barra de pé do _aviao), o leme de direção (a superfície de pé, com a
    dobradiça) e a tampa do topo. Acima de 'y_corte', a zona alta (o leme e o topo)."""
    a_ = av()

    def leme(y):
        return te(y) - frac * (te(y) - le(y))
    for j, (ya, yb, zona) in enumerate(((y0f, y_corte, None), (y_corte, y1f, zona_alta))):
        zmin = math.floor(min(le(ya), le(yb), te(ya), te(yb)) - 1e-6)
        zmax = math.ceil(max(le(ya), le(yb), te(ya), te(yb)) + 1e-6)
        for s, f in ((-1, "o"), (1, "l")):
            def dentro(P, Pu):
                y = P[..., 1]
                return (P[..., 2] >= le(y) + 1) & (P[..., 2] <= leme(y) + 2)
            a_.peca(m, f"{nome}_pele{j}{'ed'[s > 0]}", (s * T / 2, (ya + yb) / 2, (zmin + zmax) / 2), (0, int(round(yb - ya)), zmax - zmin), None,
                    {f: "casco"}, "carro", zona, recorte=dentro, pintavel=True, face_pintavel=f)
        a_.barra_de_pe(m, f"{nome}_bordo{j}", np.array([0.0, ya, le(ya)]), np.array([0.0, yb, le(yb)]), 2, T + 2, "casco",
                       zona=zona, topo=j == 1)
        a_.superficie_de_pe(m, f"{nome}_leme{j}", np.array([0.0, ya, leme(ya)]), np.array([0.0, yb, leme(yb)]), max(1, T - 1), te,
                            zona if zona else None)
    zt0, zt1 = math.floor(le(y1f)), math.ceil(te(y1f))
    a_.peca(m, f"{nome}_tampa", (0, y1f, (zt0 + zt1) / 2), (T, 0, zt1 - zt0), None, {"c": "casco"}, "carro", zona_alta,
            recorte=lambda P, Pu: (P[..., 2] >= le(y1f) + 1) & (P[..., 2] <= te(y1f)), pintavel=True)


def tt_cauda(nome, bequilha=False):
    """A CAUDA do teco-teco (de d 72 a 132, mais a deriva e o profundor): o cone (a frente: a ruptura da junta; a traseira, de d 118
    em diante, com o leme de direção e a tampa: o cone arrancado e o toque de cauda; os lados: a mossa e o raspado), o profundor (cada
    lado na zona do lado) e a deriva com o leme. A bequilha (bequilha=True: o trem convencional) tem a deriva mais em pé, de topo
    redondo, e a bequilha (a roda de cauda na mola, base: fica com a cauda no destroço). A origem: d 102, na altura 24 do avião."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "cauda", "teco_teco")
    D_MEIO, Y0 = 102.0, 24.0
    m.d_de = lambda z: z + D_MEIO
    m.y0_do_aviao = Y0

    def z_de(d):
        return d - D_MEIO
    # as fontes dos escorridos abaixo do profundor (no plano dele, o fio do escorrido virava uma linha de ponta a ponta)
    m.desgaste = regra(raio=6.0, lado=3.0, cada_placa=3, passo_z=24, fontes_y=(-6.0, -3.5), alcance=90.0)
    m.arte = arte_de_furos(m, [])
    faixa, barriga, capo = variantes_dos_pequenos(m.d_de, Y0, TT_JUNTA)
    del capo
    y_estab = 23.0 - Y0
    if bequilha:
        le_f = lambda y: z_de(104.0) + (y + Y0 - 27.0) * (14.0 / 14.0)  # noqa: E731
        te_f = lambda y: z_de(132.0) - (y + Y0 - 25.5) * (1.5 / 15.5)  # noqa: E731
        y1f = 41.0 - Y0
    else:
        le_f = lambda y: z_de(99.0) + (y + Y0 - 27.4) * (23.0 / 15.6)  # noqa: E731
        te_f = lambda y: z_de(132.0) - (y + Y0 - 25.4) * (1.0 / 17.6)  # noqa: E731
        y1f = 43.0 - Y0
    # a raiz da deriva dentro do cone, a uma altura inteira do topo (as peles de pé com as alturas inteiras: as de cima e as de
    # baixo não se cobrem no mesmo plano)
    y0f = 25.0 - Y0

    def deriva(P):
        return (P[..., 1] >= y0f - 0.5) & (np.abs(P[..., 0]) <= 2.5)

    def pontas(P):
        return ((P[..., 1] >= y1f - 4) & (np.abs(P[..., 0]) <= 2.5)) | (np.abs(P[..., 0]) >= 21.0)
    # as variantes da cauda: 1 a faixa, 2 a barriga (as da cabine, que continuam), 3 a deriva inteira, 4 as pontas
    m.arte.padroes = [faixa, barriga, deriva, pontas]
    estacoes = [e for e in TT_ESTACOES if e[0] >= TT_JUNTA]

    def zona(k, d0, d1):
        if d1 <= 82.6:
            return "frente"
        if d0 >= 117.4:
            return "traseira"
        ang = (k * 360.0 / TT_N) % 360
        if 36 < ang < 144:
            return "lado_d"
        if 216 < ang < 324:
            return "lado_e"
        return None
    pecas = anel_poligonal(m, "casco_", estacoes, TT_N, z_de, Y0, zona_de=zona, cortes=(82.6, 117.4), ancoras=["a"] * (len(estacoes) - 1))
    for c in pecas:
        c["pintavel"] = True
    tampa_poligonal(m, "cone_fim", TT_ESTACOES[-1], TT_N, z_de(132), Y0, 1, zona="traseira")
    # o profundor (a raiz dentro do cone), cada lado na zona do lado
    def le_p(x):
        return z_de(108.0) + 5.0 * (x - 4.0) / 23.0

    def te_p(x):
        return z_de(130.0) - 2.0 * (x - 4.0) / 23.0
    for s, zl in ((-1, "lado_e"), (1, "lado_d")):
        _painel_horizontal(m, f"prof_{'ed'[s > 0]}", s, 4.0, 27.0, le_p, te_p, y_estab, 2, 0.4, zl, zl)
    _deriva_dos_pequenos(m, le_f, te_f, y0f, y1f, 2, 0.35, "traseira", y1f - 8)
    if bequilha:
        m.grupo("rodas_b", (0, 0, 0))
        m.grupo("aros_b", (0, 0, 0), oculto=True)
        eixo = (0.0, 18.9 - Y0, z_de(TT_B_BEQUILHA_D))
        barra_entre(m, "mola_bequilha", (0.0, 21.0 - Y0, z_de(121.0)), (0.0, 19.4 - Y0, z_de(TT_B_BEQUILHA_D)), 2, 1, "aluminio", zona="traseira")
        roda(m, "bequilha", eixo, TT_RODA_BEQUILHA, 2, "rodas_b", "aros_b")
    grupos_do_carro(m)
    caixas = caixas_do_casco(estacoes, TT_N, z_de, Y0, TT_JUNTA, 132)
    caixas.append(av().nucleo())
    # o profundor e a deriva (9 px de grossura; a deriva acima do cone)
    for s in (-1, 1):
        x0, x1 = sorted((s * 3.0, s * 27.0))
        caixas.append([x0, y_estab - 4.5, math.floor(le_p(4.0)), x1, y_estab + 4.5, math.ceil(te_p(4.0))])
    yy = y0f
    while yy < y1f - 1e-6:
        y1b = min(y1f, yy + 8)
        zs = [le_f(yy), le_f(y1b), te_f(yy), te_f(y1b)]
        caixas.append([-4.5, round(max(yy, y_estab + 4.5), 3), math.floor(min(zs)), 4.5, round(y1b, 3), math.ceil(max(zs))])
        yy = y1b
    if bequilha:
        caixas.append([-4.5, 16.4 - Y0, z_de(123.0), 4.5, 25.4 - Y0, z_de(132.0)])
    m.caixas = [k for k in caixas if k[4] - k[1] > 0.5]
    return m


# ==================================================================================================== as formas (amassados)
#
# As formas destas famílias têm os NOMES do papel da seção (o FORMAS_AVIAO do lab/amassados.py e o AmassadoDoAviao.java: a tabela é
# por papel, e a do jato não muda), com o desenho de cada família (proposta do agente):
# - a CABINE dos pequenos (o papel NARIZ): "radome_rachado" é a hélice torta e o capô amassado; "radome_arrancado", o capô
#   arrancado (o motor à mostra, sem a hélice; no bimotor, o nariz arrancado com o bagageiro à mostra); "cabine_estourada", o
#   para-brisa estourado (e a hélice torta no teco-teco); o teto "afundado" (o capotado: o teto e as escoras entortam) e "sem_coroa"
#   (o queimado: o teto e as escoras somem, ficam as cavernas);
# - a ASA INTEIRA dos pequenos (o papel TONEL_ASA): a frente "ruptura" é o bordo de ataque rasgado; a traseira "ruptura", o bordo de
#   fuga sem o flap e o aileron; o teto "afundado", a pele de cima afundada; "sem_coroa", a LONA RASGADA (a pele de cima em farrapos,
#   as nervuras e a longarina à mostra); os lados (a pele de baixo e a ponta de cada metade): a mossa e o raspado;
# - os MOTORES: "bocal_amassado" é a hélice torta e o bocal amassado; "carenagem_aberta", as tampas do lado da nacele abertas para
#   cima (o motor à mostra);
# - as outras formas (a ruptura das pontas da fuselagem, o cone arrancado, os flaps, as pontas, o topo partido...) seguem as do jato.


def cavernas_poligonais(ref, nome, est, n, z, y0, angulos_de=None, recuo=1.5):
    """As CAVERNAS à mostra no casco poligonal (o anel de dentro): pedaços de 2 x 2 px no meio de cada placa da estação, 'recuo' px
    para dentro, só nos ângulos pedidos."""
    a_ = av()
    vs = vertices(est, n)
    pecas = []
    for k in range(n):
        ang = k * 360.0 / n
        if angulos_de is not None and not angulos_de(ang):
            continue
        p0, p1 = vs[k], vs[(k + 1) % n]
        e = p1 - p0
        nn = unit(np.array([-e[1], e[0]]))
        mid = (p0 + p1) / 2 - nn * recuo
        t = np.array([e[0], e[1], 0.0]) / max(1e-9, np.linalg.norm(e))
        n3 = np.array([nn[0], nn[1], 0.0])
        Rm = np.column_stack([t, n3, [0, 0, 1.0]])
        larg = max(1, int(math.ceil(np.linalg.norm(e))))
        centro = np.array([mid[0], mid[1] - y0, z])
        de = [centro[0] - larg / 2, centro[1] - 1, centro[2] - 1]
        ate = [centro[0] + larg / 2, centro[1] + 1, centro[2] + 1]
        p = {"nome": f"{nome}{k}", "de": [round(v, 4) for v in de], "ate": [round(v, 4) for v in ate],
             "grupo": ref["grupo"] if ref else "carro", "zona": None, "faces": {f: "aluminio" for f in "nslocb"},
             "rot": a_.angulos(Rm), "pivo": [round(v, 4) for v in centro], "dano": {"caverna": True}, "uv_chave": f"caverna{larg}"}
        p["arte"] = (list(p["rot"]), list(p["pivo"]))
        pecas.append(p)
    return pecas


def _estacoes_do_modelo(m):
    """As estações do casco poligonal da seção (o teco-teco ou o bimotor), ou None (o turbo-hélice, de anéis redondos)."""
    if m.familia_im == "teco_teco":
        return TT_ESTACOES, TT_N
    if m.familia_im == "bimotor":
        return BM_ESTACOES, BM_N
    return None, None


def _caverna_na_ponta(m, ref, nome, z_secao):
    """Uma caverna à mostra no z da seção (a borda rasgada): a poligonal dos pequenos ou a redonda do turbo-hélice."""
    a_ = av()
    est, n = _estacoes_do_modelo(m)
    if est is not None:
        e = secao_em(est, m.d_de(z_secao))
        return cavernas_poligonais(ref, nome, e, n, z_secao, m.y0_do_aviao)
    return a_.anel_de_caverna(ref, nome, z_secao, TR_R - TR_T, TR_N)


def _helice_torta(out, m, rng, forte=1.0):
    """A HÉLICE TORTA (a pá que bateu no chão): cada pá dobra para trás na raiz, de 12 a 55 graus (uma delas mais), e às vezes torce."""
    a_ = av()
    pas = {}
    for c in out:
        if c.get("cubo_da_helice") is not None:
            pas.setdefault(c["pa_da_helice"], []).append(c)
    if not pas:
        return False
    mais = int(rng.integers(len(pas)))
    for i, lista in pas.items():
        ang = float(rng.uniform(12, 30) if i != mais else rng.uniform(38, 55)) * forte
        for c in lista:
            r0 = c["raio_da_pa"][0]
            # a raiz da pá (o ponto do raio do cubo no eixo y do cubo, sem girar), em volta do x do cubo (a corda): a ponta vai para trás
            cubo = np.asarray(c["cubo_da_helice"], float)
            Rm = a_.matriz(c.get("rot"))
            u = Rm[:, 1]
            raiz = cubo + u * 3.0
            pv = a_.pivo_de(c)
            H_local = pv + Rm.T @ (raiz - pv)
            # o giro positivo em volta da corda leva a ponta para o +z do cubo (o eixo da hélice: para trás, para o motor)
            a_.girar_em_volta(c, H_local, a_.rot_x(math.radians(ang)))
            del r0
    return True


def _ruptura_do_casco(out, zona, m, dano, novos, rng):
    """A PONTA RASGADA do casco (a ruptura da fuselagem do _aviao, com as cavernas desta família): as placas da zona encurtadas de 0 a
    8 px (a borda do alumínio à mostra), uma em quatro dobrada para fora ou para dentro, o vidro some; uma caverna logo atrás da borda."""
    a_ = av()
    sinal = "-" if zona == "frente" else "+"
    ref = None
    zs = []
    for c in out:
        if c.get("vidro_de"):
            c["_tirar"] = True
            continue
        if c.get("casco"):
            ref = ref or c
            zs += [c["de"][2], c["ate"][2]]
            r = a_._rng(m, zona, "ruptura", c.get("base_nome", c["nome"]))
            corte = float(r.integers(0, 9))
            dobra = r.random() < 0.25
            ang = math.radians(float(r.uniform(12, 38)) * (1 if r.random() < 0.7 else -1))
            vinco = r.random() < 0.3
            a_.encurtar(c, sinal, corte)
            if c.get("dentro"):
                c["faces"]["n"] = c["faces"]["s"] = "nada"
            if dobra:
                z_h = c["de"][2] if sinal == "+" else c["ate"][2]
                H = [(c["de"][0] + c["ate"][0]) / 2, (c["de"][1] + c["ate"][1]) / 2, z_h]
                a_.girar_em_volta(c, H, a_.rot_x(ang if sinal == "+" else -ang))
            if vinco and not c.get("dentro"):
                novos.append(a_.marca(c, "c", **dict(dano, vinco=True)))
    if ref is not None and zs:
        z_c = (min(zs) + 4) if sinal == "-" else (max(zs) - 4)
        for p in _caverna_na_ponta(m, ref, "caverna", z_c):
            p["zona"] = zona
            novos.append(p)


def _sem_coroa_do_casco(out, zona, m, dano, novos):
    """A COROA QUEIMADA do casco: as placas de cima (e as escoras) somem; ficam as cavernas à mostra, de 12 em 12 px."""
    zs = [v for c in out for v in (c["de"][2], c["ate"][2]) if c.get("casco")]
    for c in out:
        c["_tirar"] = True
    if out and zs:
        z = min(zs) + 4
        est, n = _estacoes_do_modelo(m)
        while z < max(zs) - 2:
            if est is not None:
                e = secao_em(est, m.d_de(z))
                cav = cavernas_poligonais(out[0], f"caverna_coroa{int(z + 200)}", e, n, z, m.y0_do_aviao, angulos_de=lambda a: a <= 50 or a >= 310)
            else:
                cav = av().anel_de_caverna(out[0], f"caverna_coroa{int(z + 200)}", z, TR_R - TR_T, TR_N, angulos_de=lambda a: a <= 40 or a >= 320)
            for p in cav:
                p["zona"] = zona
            novos += cav
            z += 12


def _afundado_do_casco(out, zona, m, dano, novos):
    """O TETO AFUNDADO (o teto do hangar caído em cima, o capotado): a coroa desce de 1 a 3 px (mais no meio), com os vincos; as
    escoras do teco-teco entortam (giram 10 a 16 graus em volta do pé)."""
    a_ = av()
    for c in out:
        if c.get("escora"):
            r = a_._rng(m, zona, "afundado", c["nome"])
            Rm = a_.matriz(c.get("rot"))
            pv = a_.pivo_de(c)
            L = c["ate"][2] - c["de"][2]
            pe = pv + Rm @ np.array([0.0, 0.0, -L / 2])
            H_local = pv + Rm.T @ (pe - pv)
            a_.girar_em_volta(c, H_local, a_.rot_x(math.radians(float(r.uniform(10, 16)))))
            novos.append(a_.marca(c, "c", **dict(dano, vinco=True)))
            continue
        n = c.get("n_anel") or 12
        k = c.get("k", 0)
        ang = min((k * 360.0 / n) % 360, 360 - (k * 360.0 / n) % 360)
        a_.empurrar(c, -(3.0 - ang / 24.0) if not c.get("pele_de_asa") else -1.0)
        if a_._rng(m, zona, "afundado", c.get("base_nome", c["nome"])).random() < 0.5 and not c.get("vidro_de") and not c.get("dentro"):
            face = "c" if c["faces"].get("c", "nada") != "nada" else next((f for f, v in c["faces"].items() if v != "nada"), "c")
            novos.append(a_.marca(c, face, **dict(dano, vinco=True)))


def _lona_rasgada(out, zona, m, dano, novos):
    """A LONA RASGADA da asa dos pequenos (o "sem_coroa" do teto da asa inteira): a pele de cima em farrapos (os furos pelo ruído, a
    beira comida), e as nervuras (a cada 10 px da envergadura) e a longarina (a 25% da corda) à mostra por baixo; a pele de baixo, de
    dentro escura, aparece pelos rasgos."""
    a_ = av()
    s = zlib.crc32(m.nome.encode("utf-8")) & 0xFFFF
    for c in out:
        if c.get("pele_de_asa") is None and c["faces"].get("c", "nada") == "nada":
            continue
        rec = c.get("recorte")

        def rasgo(P, Pu, rec=rec):
            r = a_.ruido3d(P, 5.0, s + 91) * 0.7 + a_.ruido3d(P, 2.0, s + 92) * 0.3
            ok = r < 0.56
            return ok & rec(P, Pu) if rec is not None else ok
        c["recorte"] = rasgo
        c["dano"] = dict(dano, lona=True)
    S, T, le, te, diedro = m.envergadura, m.espessura_asa, m.le_asa, m.te_asa, m.diedro
    for sl in (-1, 1):
        R = a_.rot_z(math.radians(sl * diedro))
        x = 6.0
        i = 0
        while x < S - 2:
            zl, zt = float(le(np.array(x))) + 1, float(te(np.array(x))) - 1
            centro = _girar_ponto((sl * x, 0.0, (zl + zt) / 2), diedro, sl)
            p = {"nome": f"nervura_{'ed'[sl > 0]}{i}", "de": [], "ate": [], "grupo": "carro", "zona": zona,
                 "faces": {f: "aluminio" for f in "nslocb"}, "dano": dict(dano, caverna=True)}
            L = max(1, int(round(zt - zl)))
            p["de"] = [round(centro[0] - 0.5, 3), round(centro[1] - (T - 1) / 2, 3), round(centro[2] - L / 2, 3)]
            p["ate"] = [p["de"][0] + 1, p["de"][1] + (T - 1), p["de"][2] + L]
            if diedro:
                p["rot"] = a_.angulos(R)
                p["pivo"] = [round(v, 4) for v in centro]
                p["arte"] = (list(p["rot"]), list(p["pivo"]))
            p["uv_chave"] = f"nervura{L}"
            novos.append(p)
            x += 10.0
            i += 1
        # a longarina (a 25% da corda)
        zl = float(le(np.array(S / 2)))
        zt = float(te(np.array(S / 2)))
        zz = zl + 0.25 * (zt - zl)
        Lr = int(round(S - 4))
        centro = _girar_ponto((sl * (S / 2), 0.0, zz), diedro, sl)
        p = {"nome": f"longarina_{'ed'[sl > 0]}", "de": [round(centro[0] - Lr / 2, 3), round(centro[1] - (T - 1) / 2, 3), round(zz - 1, 3)],
             "ate": [], "grupo": "carro", "zona": zona, "faces": {f: "aluminio" for f in "nslocb"}, "dano": dict(dano, caverna=True)}
        p["ate"] = [p["de"][0] + Lr, p["de"][1] + (T - 1), p["de"][2] + 2]
        if diedro:
            p["rot"] = a_.angulos(R)
            p["pivo"] = [round(v, 4) for v in centro]
            p["arte"] = (list(p["rot"]), list(p["pivo"]))
        novos.append(p)


def _capo_arrancado(out, zona, m, dano, novos):
    """O CAPÔ ARRANCADO do teco-teco (o "radome_arrancado"): o capô (até d 27), a frente dele, o spinner e a hélice somem; fica o
    MOTOR à mostra (o bloco, os quatro cilindros de cada lado, deitados, e o berço), na parede de fogo."""
    a_ = av()
    for c in out:
        d1 = m.d_de(max(c["de"][2], c["ate"][2]))
        if c.get("cubo_da_helice") is not None or c["nome"].startswith(("spinner", "capo_frente", "boca_")) or (c.get("casco") and d1 <= 27.2):
            c["_tirar"] = True
    y = TT_EIXO_HELICE - m.y0_do_aviao
    z0 = -36.0 + 27.0
    novos.append({"nome": "parede_de_fogo", "de": [-8, y - 10, z0], "ate": [8, y + 7, z0], "grupo": "carro", "zona": zona,
                  "faces": {"n": "aluminio", "s": "nada", "c": "nada", "b": "nada", "l": "nada", "o": "nada"}, "dano": dict(dano)})
    novos.append({"nome": "motor_bloco", "de": [-3, y - 3, z0 - 16], "ate": [3, y + 3, z0], "grupo": "carro", "zona": zona,
                  "faces": {f: "escape" for f in "nslocb"}, "dano": dict(dano)})
    for s in (-1, 1):
        for i in range(2):
            z = z0 - 13 + i * 6
            novos.append({"nome": f"cilindro_{'ed'[s > 0]}{i}", "de": [s * 3 if s > 0 else -8, y - 2, z], "ate": [8 if s > 0 else -3, y + 2, z + 4],
                          "grupo": "carro", "zona": zona, "faces": {f: "aluminio" for f in "nslocb"}, "dano": dict(dano),
                          "uv_chave": "cilindro"})
    novos.append({"nome": "eixo_do_motor", "de": [-1, y - 1, z0 - 21], "ate": [1, y + 1, z0 - 16], "grupo": "carro", "zona": zona,
                  "faces": {f: "aluminio" for f in "nslocb"}, "dano": dict(dano)})


def _nariz_arrancado(out, zona, m, dano, novos, ate_d):
    """O NARIZ ARRANCADO (o "radome_arrancado" do bimotor e do turbo-hélice): o casco até 'ate_d' some e fica a parede de dentro (o
    bagageiro, o radar) à mostra."""
    a_ = av()
    zcorte = ate_d - m.d_de(0.0)
    for c in out:
        if max(c["de"][2], c["ate"][2]) <= zcorte + 0.6 or c["nome"].startswith(("radome_ponta", "nariz_ponta")):
            c["_tirar"] = True
    if m.familia_im == "bimotor":
        e = secao_em(BM_ESTACOES, ate_d)
        _, a, yb, yt, _ = e
        y0 = m.y0_do_aviao
        w, h = 2 * math.floor(a - 1.5), math.floor(yt - yb - 3.0)
        y_b = round(yb - y0 + 1.5, 3)
        novos.append({"nome": "bagageiro", "de": [-w / 2, y_b, zcorte], "ate": [w / 2, y_b + h, zcorte], "grupo": "carro",
                      "zona": zona, "faces": {"n": "interior_aviao", "s": "nada", "c": "nada", "b": "nada", "l": "nada", "o": "nada"},
                      "dano": dict(dano)})
        novos.append({"nome": "mala_do_bagageiro", "de": [-4, yb - y0 + 1.5, zcorte - 5], "ate": [2, yb - y0 + 5.5, zcorte], "grupo": "carro",
                      "zona": zona, "faces": {f: "interior_aviao" for f in "nslocb"}, "dano": dict(dano)})
    else:
        novos.append({"nome": "radar", "de": [-9, -12, zcorte], "ate": [9, 6, zcorte + 2], "grupo": "carro", "zona": zona,
                      "faces": {"n": "radar", "s": "nada", "c": "radar", "b": "radar", "l": "radar", "o": "radar"}, "dano": dict(dano)})
        novos.append({"nome": "radar_antena", "de": [-5, -7, zcorte - 3], "ate": [5, 1, zcorte], "grupo": "carro", "zona": zona,
                      "faces": {f: "aluminio" for f in "nslocb"}, "dano": dict(dano)})
    del a_


def _carenagem_aberta(out, zona, m, dano, novos):
    """As TAMPAS DO LADO DA NACELE abertas para cima (a "carenagem_aberta" dos motores destas famílias): as placas do lado giram 95 a
    110 graus em volta da linha de cima da nacele."""
    a_ = av()
    topo = m.topo_da_nacele
    for c in out:
        if not c.get("tampa_da_nacele"):
            continue
        lado = 1 if (c["de"][0] + c["ate"][0]) > 0 else -1
        Rm = a_.matriz(c.get("rot"))
        pv = a_.pivo_de(c)
        Hw = np.array([lado * 1.0, topo, (c["de"][2] + c["ate"][2]) / 2])
        H_local = pv + Rm.T @ (Hw - pv)
        ang = float(a_._rng(m, zona, "aberta", c["nome"]).uniform(95, 110))
        a_.girar_em_volta(c, H_local, Rm.T @ a_.rot_z(math.radians(-lado * ang)) @ Rm)


def _cone_arrancado(out, zona, m, dano, novos):
    """O CONE ARRANCADO (a cauda): a ponta da cauda (o fim do cone, o leme de direção, o topo da deriva) some; no lugar, o fundo
    escuro na borda."""
    zs = [c["de"][2] for c in out if c.get("casco")]
    for c in out:
        c["_tirar"] = True
    if not zs:
        return
    zc = min(zs)
    est, n = _estacoes_do_modelo(m)
    if est is not None:
        _, a, yb, yt, _ = secao_em(est, m.d_de(zc))
        y0 = m.y0_do_aviao
        w, h = 2 * math.floor(a - 0.6), math.floor(yt - yb - 1.2)
        yc = (yb + yt) / 2 - y0
        de, ate = [-w / 2, round(yc - h / 2, 3), zc], [w / 2, round(yc - h / 2, 3) + h, zc]
    else:
        de, ate = [-TR_R + 3, -TR_R + 6, zc], [TR_R - 3, TR_R - 3, zc]
    novos.append({"nome": "fundo_do_cone", "de": de, "ate": ate, "grupo": "carro", "zona": zona,
                  "faces": {"s": "escape", "n": "nada", "c": "nada", "b": "nada", "l": "nada", "o": "nada"}, "dano": dict(dano)})


def forma_propria(pecas, zona, forma, m, meio):
    """As formas dos amassados destas famílias (os nomes do papel: o FORMAS_AVIAO), com o desenho de cada uma (o comentário acima);
    as que não dependem da geometria vão para o _aviao.forma_propria."""
    a_ = av()
    chave = m.formas_chave
    especiais = {
        ("nariz", "frente", "radome_rachado"), ("nariz", "frente", "radome_arrancado"), ("nariz", "frente", "cabine_estourada"),
        ("nariz", "traseira", "ruptura"), ("nariz", "teto", "afundado"), ("nariz", "teto", "sem_coroa"),
        ("fuselagem", "frente", "ruptura"), ("fuselagem", "traseira", "ruptura"), ("fuselagem", "teto", "afundado"),
        ("fuselagem", "teto", "sem_coroa"), ("fuselagem", "lado_e", "mossa"), ("fuselagem", "lado_d", "mossa"),
        ("cauda", "frente", "ruptura"), ("cauda", "traseira", "cone_arrancado"),
        ("motor", "frente", "bocal_amassado"), ("motor", "lado_e", "carenagem_aberta"), ("motor", "lado_d", "carenagem_aberta"),
    }
    if forma == "normal" or (chave, zona, forma) not in especiais or (forma == "mossa" and not getattr(m, "asa_inteira", False)):
        return a_.forma_propria(pecas, zona, forma, m, meio)
    out = [copy.deepcopy(c) for c in pecas]
    for c in out:
        c["origem"] = c["nome"]
    rng = a_._rng(m, zona, forma)
    dano = {"zona": zona, "forma": forma, "proprio": True}
    novos = []
    asa = getattr(m, "asa_inteira", False)
    if forma == "ruptura" and asa:
        # a asa inteira: o bordo de ataque (a frente) rasgado em pedaços, ou o bordo de fuga (a traseira) sem as superfícies
        for c in out:
            r = a_._rng(m, zona, forma, c["nome"])
            if zona == "traseira":
                if "superficie" in c["nome"] and r.random() < 0.7:
                    c["_tirar"] = True
                elif "superficie" in c["nome"]:
                    h0, h1 = (np.asarray(v, float) for v in c["dobradica"])
                    Rm = a_.matriz(c.get("rot"))
                    pv = a_.pivo_de(c)
                    H_local = pv + Rm.T @ ((h0 + h1) / 2 - pv)
                    a_.girar_em_volta(c, H_local, a_.rot_x(math.radians(-float(r.uniform(25, 45)))))
            else:
                if r.random() < 0.35:
                    c["_tirar"] = True
                else:
                    a_.encurtar(c, "-" if r.random() < 0.5 else "+", float(r.integers(2, 9)))
                    novos.append(a_.marca(c, "c", **dict(dano, vinco=True)))
    elif forma == "ruptura":
        _ruptura_do_casco(out, zona, m, dano, novos, rng)
    elif forma == "sem_coroa" and asa:
        _lona_rasgada(out, zona, m, dano, novos)
    elif forma == "sem_coroa":
        _sem_coroa_do_casco(out, zona, m, dano, novos)
    elif forma == "afundado":
        _afundado_do_casco(out, zona, m, dano, novos)
    elif forma == "mossa":
        # a mossa da pele de baixo da asa (e da ponta): marcas em uma em três peças, e a tampa da ponta entra 1,5 px
        escolhidas = [c for c in out if c.get("pintavel")]
        rng.shuffle(escolhidas)
        for c in escolhidas[: max(1, len(escolhidas) // 3)]:
            face = c.get("face_pintavel") or next((f for f, v in c["faces"].items() if v not in ("nada", "interior_aviao")), "b")
            novos.append(a_.marca(c, face, **dict(dano, mossa=True)))
            if "tampa" in c["nome"]:
                lado = 1 if c["de"][0] > 0 else -1
                for i in (0,):
                    c["de"][i] = round(c["de"][i] - lado * 1.5, 3)
                    c["ate"][i] = round(c["ate"][i] - lado * 1.5, 3)
    elif forma == "radome_rachado":
        if not _helice_torta(out, m, rng):
            return a_.forma_propria(pecas, zona, forma, m, meio)
        cascos = [c for c in out if c.get("casco") and not c.get("dentro")]
        rng.shuffle(cascos)
        for c in cascos[: max(1, len(cascos) // 4)]:
            novos.append(a_.marca(c, "c", **dict(dano, vinco=True, mossa=True)))
    elif forma == "radome_arrancado":
        if m.familia_im == "teco_teco":
            _capo_arrancado(out, zona, m, dano, novos)
        elif m.familia_im == "bimotor":
            _nariz_arrancado(out, zona, m, dano, novos, 12.0)
        else:
            _nariz_arrancado(out, zona, m, dano, novos, 18.0)
    elif forma == "cabine_estourada":
        _helice_torta(out, m, rng, forte=0.8)
        for c in out:
            if c.get("vidro_de"):
                c["_tirar"] = True
                continue
            if c.get("casco") and not c.get("dentro") and m.d_de(c["ate"][2]) >= 27.5:
                r = a_._rng(m, zona, forma, c.get("base_nome", c["nome"]))
                if r.random() < 0.45:
                    ang = math.radians(float(r.uniform(6, 16)))
                    H = [(c["de"][0] + c["ate"][0]) / 2, (c["de"][1] + c["ate"][1]) / 2, c["ate"][2]]
                    a_.girar_em_volta(c, H, a_.rot_x(-ang))
                    novos.append(a_.marca(c, "c", **dict(dano, vinco=True)))
    elif forma == "bocal_amassado":
        _helice_torta(out, m, rng)
        outros = [c for c in out if c.get("cubo_da_helice") is None and not c.get("dentro") and c["faces"].get("c", "nada") != "nada"]
        rng.shuffle(outros)
        for c in outros[: max(1, len(outros) // 3)]:
            novos.append(a_.marca(c, "c", **dict(dano, mossa=True)))
    elif forma == "carenagem_aberta":
        _carenagem_aberta(out, zona, m, dano, novos)
    elif forma == "cone_arrancado":
        _cone_arrancado(out, zona, m, dano, novos)
    final = [c for c in out if not c.get("_tirar")] + [c for c in novos if c is not None]
    if pecas:
        ref = pecas[0]
        final.append({"nome": f"marcador_{zona}", "de": list(ref["de"]), "ate": list(ref["de"]), "grupo": ref["grupo"].split("__")[0],
                      "zona": zona, "faces": {f: "nada" for f in "nslocb"}, "dano": {"marcador": True}})
    return final


# ============================================================================================================== o bimotor


BM_PORTA_E = (62.0, 80.0, 14.5, 32.6)      # a porta de trás, do lado esquerdo (d0, d1, y0, y1: y do avião)
BM_PORTA_D = (44.0, 60.0, 14.5, 32.6)      # a porta da frente, do lado direito
BM_JANELA_E = (64.0, 78.0, 23.0, 30.4)
BM_JANELA_D = (46.0, 58.0, 23.0, 30.4)


def _janela_do_bm(P, d_de, y0):
    """As janelas do bimotor (a máscara do furo): o para-brisa (de d 37 a 45, por cima do nariz) e as janelas do lado fora das portas
    (a de trás do lado direito, de d 64 a 78, e a do meio do lado esquerdo, de d 47 a 59), no espaço da seção."""
    x, y, z = P[..., 0], P[..., 1] + y0, P[..., 2]
    d = d_de(z)
    furo = (d >= 37.0) & (d <= 45.2) & (y > 27.6) & (np.abs(x) < 8.2)
    lado = np.abs(x) > 7.5
    furo |= lado & (x > 0) & (d >= 64.5) & (d <= 77.5) & (y >= 23.0) & (y <= 30.4)
    furo |= lado & (x < 0) & (d >= 47.5) & (d <= 58.5) & (y >= 23.0) & (y <= 30.4)
    return furo


def bm_cabine(nome):
    """A CABINE do bimotor (de d 0 a 90: 5,6 m): o nariz (o bagageiro, a tampa dele riscada dos dois lados), o para-brisa, a porta
    da frente do lado direito e a de trás do lado esquerdo (abrem; o vidro delas pintado), as janelas, o piso e os 6 bancos, e o trem
    do nariz ("trem"; o quebrado deitado). A asa passa por baixo da cabine (a seção da asa). A origem: d 45, na altura 22."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "nariz", "bimotor")
    D_MEIO, Y0 = 45.0, 22.0
    m.d_de = lambda z: z + D_MEIO
    m.y0_do_aviao = Y0

    def z_de(d):
        return d - D_MEIO
    m.desgaste = regra(raio=11.0, lado=6.5, cada_placa=3, passo_z=24, fontes_y=(-6.0, 6.0), alcance=96.0)
    m.arte = arte_de_furos(m, [lambda P: _janela_do_bm(P, m.d_de, Y0)])
    porta_e = (z_de(BM_PORTA_E[0]), z_de(BM_PORTA_E[1]), BM_PORTA_E[2] - Y0, BM_PORTA_E[3] - Y0, -1)
    porta_d = (z_de(BM_PORTA_D[0]), z_de(BM_PORTA_D[1]), BM_PORTA_D[2] - Y0, BM_PORTA_D[3] - Y0, 1)
    bagageiro = [(z_de(8.0), z_de(24.0), 15.0 - Y0, 21.5 - Y0, s) for s in (-1, 1)]
    m.arte.portas = [porta_e, porta_d]
    m.arte.contornos = bagageiro
    faixa, barriga, capo = variantes_dos_pequenos(m.d_de, Y0, BM_JUNTA, BM_ESTACOES, faixa_y=18.6, barriga_y=18.6)
    m.arte.padroes = [faixa, barriga, lambda P: m.d_de(P[..., 2]) <= 30.0]
    estacoes = [e for e in BM_ESTACOES if e[0] <= BM_JUNTA]

    def zona(k, d0, d1):
        ang = (k * 360.0 / BM_N) % 360
        if d1 <= 30.6:
            return "frente"
        if d1 <= 46.6 and (ang <= 75 or ang >= 285):
            return "frente"
        if d0 >= 79.4:
            return "traseira"
        if ang <= 36 or ang >= 324:
            return "teto"
        return None
    ancoras = ["a"] * (len(estacoes) - 2) + ["b"]
    pecas = anel_poligonal(m, "casco_", estacoes, BM_N, z_de, Y0, zona_de=zona, cortes=(30.6, 44, 46.6, 60, 62, 79.4, 80), ancoras=ancoras)
    for c in pecas:
        c["pintavel"] = True
    k_lado_e = {k for k in range(BM_N) if 200 <= (k * 360.0 / BM_N) % 360 <= 340}
    k_lado_d = {k for k in range(BM_N) if 20 <= (k * 360.0 / BM_N) % 360 <= 160}
    m.grupo("porta_esquerda", (-9.6, 23.5 - Y0, porta_e[0]))
    m.grupo("porta_direita", (9.6, 23.5 - Y0, porta_d[0]))
    pecas = portas_no_casco(m, pecas, porta_e, k_lado_e, "porta_esquerda", BM_JANELA_E, Y0)
    pecas = portas_no_casco(m, pecas, porta_d, k_lado_d, "porta_direita", BM_JANELA_D, Y0)
    a_.vidros(m, [c for c in pecas if c in m.cubos and c["grupo"] == "carro"])
    a_.peca(m, "nariz_ponta", (0, 18.5 - Y0, z_de(0) - 0.5), (3, 3, 1), None, {"n": "casco"}, "carro", "frente", pintavel=True)
    a_.peca(m, "painel", (0, 26 - Y0, z_de(39)), (16, 5, 2), None, {"s": "interior_aviao", "c": "interior_aviao"})
    piso_e_bancos(m, z_de(38), z_de(86), 14.5, 8, [(z_de(48), (-4, 4)), (z_de(62), (-4, 4)), (z_de(74), (-4, 4))], Y0)
    # o trem do nariz ("trem": a perna e a roda; o quebrado, a perna deitada para trás)
    m.grupo("extra_trem", (0, 0, 0))
    m.grupo("extra_trem_quebrado", (0, 0, 0))
    m.grupo("rodas_n", (0, 0, 0), pai="extra_trem")
    m.grupo("aros_n", (0, 0, 0), pai="extra_trem", oculto=True)
    eixo = (0.0, BM_RODA_NARIZ - Y0, z_de(BM_NARIZ_D))
    barra_entre(m, "perna_n", (0.0, 13.6 - Y0, z_de(BM_NARIZ_D) - 1), (0.0, BM_RODA_NARIZ - Y0 + 1, z_de(BM_NARIZ_D)), 2, 2, "aluminio", "extra_trem")
    roda(m, "roda_n", eixo, BM_RODA_NARIZ, 2, "rodas_n", "aros_n")
    barra_entre(m, "perna_nq", (0.0, 13.2 - Y0, z_de(BM_NARIZ_D) - 2), (0.0, 9.6 - Y0, z_de(BM_NARIZ_D) + 8), 2, 2, "aluminio", "extra_trem_quebrado")
    a_.peca(m, "roda_nq", (0.0, 8.8 - Y0, z_de(BM_NARIZ_D) + 10), (2, 7, 7), a_.rot_x(math.radians(-25)),
            {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda", "o": "roda"}, "extra_trem_quebrado", uv="roda35q/pneu")
    grupos_do_carro(m)
    caixas = caixas_do_casco(estacoes, BM_N, z_de, Y0, 0, BM_JUNTA)
    # a asa passa por baixo da cabine: as caixas da cabine começam em cima das da asa (de d 47 a 85, y 21: a caixa da asa no meio vai
    # até 20,5)
    for k in caixas:
        if k[5] > z_de(46.5) and k[2] < z_de(85.5):
            k[1] = max(k[1], 21.0 - Y0)
    caixas += [a_.nucleo()]
    caixas.append([-4.5, -Y0, z_de(BM_NARIZ_D) - 4.5, 4.5, 12.6 - Y0, z_de(BM_NARIZ_D) + 4.5, "trem"])
    # o quebrado: uma caixa para a perna e outra para a roda, com o fundo no desenho (⛑ 08/10/2026, a revisão do M4A2b: a caixa do
    # grupo inteiro tinha o fundo da roda e a frente da perna, e o canto da frente, no ar, era o apoio do nariz no chão)
    caixas.append(caixa_pelo_fundo(m, ("perna_nq",), "trem_quebrado"))
    caixas.append(caixa_pelo_fundo(m, ("roda_nq",), "trem_quebrado"))
    m.caixas = caixas
    return m


def _bm_trem_principal(m, y0):
    """O trem principal do bimotor (na seção da asa: "trem_e" e "trem_d", que a Montagem liga): a perna da asa até o eixo e a roda; o
    quebrado de cada lado ("trem_quebrado_e/_d"): o toco e a perna dobrada para trás. Devolve as caixas."""
    a_ = av()
    caixas = []
    z = BM_PRINCIPAL_D - BM_Z0
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_trem_{lado}"
        m.grupo(g, (s * BM_X_PRINCIPAL, 0, z))
        m.grupo(f"rodas_{lado}", (0, 0, 0), pai=g)
        m.grupo(f"aros_{lado}", (0, 0, 0), pai=g, oculto=True)
        y_asa = BM_ASA_Y + BM_X_PRINCIPAL * math.tan(math.radians(BM_DIEDRO)) - BM_ASA_T / 2 - y0
        eixo = (s * BM_X_PRINCIPAL, BM_RODA_PRINCIPAL - y0, z)
        barra_entre(m, f"perna_{lado}", (s * BM_X_PRINCIPAL, y_asa + 1, z - 1), (s * BM_X_PRINCIPAL, eixo[1] + 1, z), 2, 2, "aluminio", g)
        # a largura ímpar (5): na meia escala o pneu fica com 6 e o aro com 4 (com a par, os dois com a mesma largura brigavam)
        roda(m, f"roda_{lado}", (eixo[0] + s * 2.0, eixo[1], eixo[2]), BM_RODA_PRINCIPAL, 5, f"rodas_{lado}", f"aros_{lado}")
        x0, x1 = sorted((s * (BM_X_PRINCIPAL - 4.5), s * (BM_X_PRINCIPAL + 6.0)))
        # o fundo meio px acima do chão (a origem da asa fica em y 13,5: o -13,5 arredondava para -14, e a caixa meio px abaixo das
        # rodas inclinava o avião de rodas, o nariz 0,6 grau para baixo)
        caixas.append([x0, -y0 + 0.5, z - 4.5, x1, y_asa - 4.6, z + 4.5, f"trem_{lado}"])
        gq = f"extra_trem_quebrado_{lado}"
        m.grupo(gq, (s * BM_X_PRINCIPAL, 0, z))
        barra_entre(m, f"toco_{lado}", (s * BM_X_PRINCIPAL, y_asa + 1, z - 1), (s * BM_X_PRINCIPAL, y_asa - 3, z), 2, 2, "aluminio", gq)
        barra_entre(m, f"perna_caida_{lado}", (s * BM_X_PRINCIPAL, y_asa - 3, z), (s * BM_X_PRINCIPAL, y_asa - 6.5, z + 7.5), 2, 2, "aluminio", gq)
        # a caixa com o fundo no desenho (⛑ 08/10/2026, a revisão do M4A2b: cortada no topo, ela crescia para baixo até 0,5 px do chão,
        # e o avião da perna quebrada ficava reto): a ponta da perna caída a ~6 px do chão, a asa desce ~7 graus
        caixas.append(caixa_pelo_fundo(m, (f"toco_{lado}", f"perna_caida_{lado}"), f"trem_quebrado_{lado}"))
    return caixas


def _bm_tanques(m, S, le, te, diedro):
    """Os tanques das pontas do bimotor (o acessório "tanques_de_ponta": nada com cara de padrão, a montagem sorteia): um charuto de
    caixas que afinam na ponta da asa, de cada lado. Devolve as caixas."""
    a_ = av()
    g = "extra_tanques_de_ponta"
    m.grupo(g, (0, 0, 0))
    caixas = []
    for s in (-1, 1):
        zl, zt = float(le(np.array(S))), float(te(np.array(S)))
        cx, cy, _ = _girar_ponto((s * (S + 2.5), 0.0, 0.0), diedro, s)
        zm = (zl + zt) / 2 - 1
        for i, (L, lado) in enumerate(((14, 6), (6, 4), (4, 4))):
            off = (-L / 2 - 7 if i == 1 else L / 2 + 7) if i else 0.0
            if i == 2:
                off = L / 2 + 7
            if i == 1:
                off = -L / 2 - 7
            a_.peca(m, f"tanque_{'ed'[s > 0]}{i}", (cx, cy, zm + off), (lado, lado, L), None,
                    {f: "casco" for f in "nslocb"}, g, None, pintavel=True)
        caixas.append([round(cx - 4.5, 3), round(cy - 4.5, 3), math.floor(zm - 14), round(cx + 4.5, 3), round(cy + 4.5, 3), math.ceil(zm + 14),
                       "tanques_de_ponta"])
    return caixas


def bm_asa(nome):
    """A ASA do bimotor (o papel TONEL_ASA: tt_asa com bimotor=True)."""
    return tt_asa(nome, bimotor=True)


BM_NACELE_ESTACOES = (
    (24, 3.2, 17.8, 24.2, 2.2), (27, 5.6, 15.0, 26.6, 2.4), (32, 6.5, 13.6, 28.0, 2.6), (46, 6.5, 13.4, 28.4, 2.6),
    (66, 6.0, 14.2, 28.0, 2.6), (80, 4.6, 16.0, 27.0, 2.4), (90, 2.6, 18.6, 25.6, 2.2), (94, 1.2, 20.0, 24.6, 2.0),
)
BM_NACELE_N = 10


def bm_motor(nome):
    """O MOTOR do bimotor (a nacele de d 24 a 94, o lado esquerdo e o direito são o mesmo tipo): o spinner e a hélice de 3 pás (o
    acessório "helice", com as caixas do disco), as bocas de ar, as tampas do lado do capô ("carenagem_aberta" e
    "carenagem_faltando"; o motor por dentro), o escape do lado de fora, o fim da nacele. A origem: o meio da nacele (d 59, y 21)."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "motor", "bimotor")
    D_MEIO, Y0 = 59.0, BM_EIXO_HELICE
    m.d_de = lambda z: z + D_MEIO
    m.y0_do_aviao = Y0
    m.topo_da_nacele = 28.2 - Y0

    def z_de(d):
        return d - D_MEIO
    m.desgaste = regra(raio=7.0, lado=4.0, cada_placa=5, passo_z=20, fontes_y=(-3.0, 3.0), raio_da_nacele=7.0, alcance=60.0)
    m.arte = arte_de_furos(m, [])
    m.arte.padroes = [lambda P: (m.d_de(P[..., 2]) <= 46.0) & (m.d_de(P[..., 2]) >= 24.0)]
    m.arte.fuligem = lambda P: (m.d_de(P[..., 2]) > 40) & (m.d_de(P[..., 2]) < 70) & (P[..., 1] < 0)

    def zona(k, d0, d1):
        ang = (k * 360.0 / BM_NACELE_N) % 360
        if d1 <= 32.6:
            return "frente"
        if d0 >= 79.4:
            return "traseira"
        if ang <= 36 or ang >= 324:
            return "teto"
        if d1 <= 46.6 and 36 < ang < 144:
            return "lado_d"
        if d1 <= 46.6 and 216 < ang < 324:
            return "lado_e"
        return None
    pecas = anel_poligonal(m, "nacele_", BM_NACELE_ESTACOES, BM_NACELE_N, z_de, Y0, zona_de=zona, cortes=(32.6, 46.6, 79.4))
    for c in pecas:
        c["pintavel"] = True
        if c.get("zona") in ("lado_e", "lado_d"):
            c["tampa_da_nacele"] = True
    # o motor por dentro (aparece com as tampas abertas ou faltando)
    a_.peca(m, "motor_dentro", (0, 0, z_de(39)), (8, 9, 12), None, {f: "escape" for f in "nslocb"})
    for s in (-1, 1):
        a_.peca(m, f"boca_{'ed'[s > 0]}", (s * 2.6, -3.6, z_de(27.1)), (2, 2, 0), None, {"n": "escape"}, zona="frente")
        a_.peca(m, f"escape_{'ed'[s > 0]}", (s * 6.4, -3.0, z_de(52)), (1, 2, 6), None, {"l" if s > 0 else "o": "escape", "b": "escape"},
                zona=None)
    tampa_poligonal(m, "fim", BM_NACELE_ESTACOES[-1], BM_NACELE_N, z_de(94), Y0, 1, zona="traseira")
    # a hélice e o spinner: o acessório "helice" (a que falta desliga o desenho e as caixas do disco juntos)
    cubo = (0.0, 0.0, z_de(24))
    m.grupo("extra_helice", cubo)
    spinner(m, "spinner", cubo, 2.8, 4.0, "extra_helice")
    helice(m, "helice", cubo, BM_RAIO_HELICE, 3, 0.0, "extra_helice")
    grupos_do_carro(m)
    est = BM_NACELE_ESTACOES
    caixas = []
    d = est[0][0]
    for d0, d1 in ((24, 46), (46, 70), (70, 94)):
        pts = [v for dd in (d0, d1) for v in vertices(secao_em(est, dd), BM_NACELE_N)]
        xs = [abs(p[0]) for p in pts]
        ys = [p[1] for p in pts]
        caixas.append([-max(xs) + 0.3, min(ys) - Y0 + 0.3, z_de(d0), max(xs) - 0.3, max(ys) - Y0 - 0.3, z_de(d1)])
    del d
    r = BM_RAIO_HELICE
    caixas += [[-4.5, 4.5, z_de(24) - 5, 4.5, r, z_de(24) + 4, "helice"], [-math.ceil(r * 0.87), -math.ceil(r * 0.5) - 0.5, z_de(24) - 5,
                                                                           math.ceil(r * 0.87), 4.5, z_de(24) + 4, "helice"]]
    caixas.append(a_.nucleo())
    m.caixas = caixas
    return m


def bm_cauda(nome):
    """A CAUDA do bimotor (de d 90 a 146, mais a deriva enflechada e o profundor de 4,2 m), como a do teco-teco."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "cauda", "bimotor")
    D_MEIO, Y0 = 118.0, 26.0
    m.d_de = lambda z: z + D_MEIO
    m.y0_do_aviao = Y0

    def z_de(d):
        return d - D_MEIO
    m.desgaste = regra(raio=7.0, lado=3.5, cada_placa=3, passo_z=24, fontes_y=(-7.0, -4.5), alcance=96.0)
    m.arte = arte_de_furos(m, [])
    faixa, barriga, _ = variantes_dos_pequenos(m.d_de, Y0, BM_JUNTA, BM_ESTACOES, faixa_y=18.6, barriga_y=18.6)
    y_estab = 28.0 - Y0
    le_f = lambda y: z_de(114.0) + (y + Y0 - 30.4) * (24.0 / 17.0)  # noqa: E731
    te_f = lambda y: z_de(146.0) - (y + Y0 - 28.2) * (3.0 / 19.3)  # noqa: E731
    y0f, y1f = 28.5 - Y0, 47.5 - Y0
    m.arte.padroes = [faixa, barriga, lambda P: (P[..., 1] >= y0f - 0.5) & (np.abs(P[..., 0]) <= 2.5),
                      lambda P: ((P[..., 1] >= y1f - 4) & (np.abs(P[..., 0]) <= 2.5)) | (np.abs(P[..., 0]) >= 28.0)]
    estacoes = [e for e in BM_ESTACOES if e[0] >= BM_JUNTA]

    def zona(k, d0, d1):
        if d1 <= 100.6:
            return "frente"
        if d0 >= 131.4:
            return "traseira"
        ang = (k * 360.0 / BM_N) % 360
        if 36 < ang < 144:
            return "lado_d"
        if 216 < ang < 324:
            return "lado_e"
        return None
    pecas = anel_poligonal(m, "casco_", estacoes, BM_N, z_de, Y0, zona_de=zona, cortes=(100.6, 131.4), ancoras=["a"] * (len(estacoes) - 1))
    for c in pecas:
        c["pintavel"] = True
    tampa_poligonal(m, "cone_fim", BM_ESTACOES[-1], BM_N, z_de(146), Y0, 1, zona="traseira")

    def le_p(x):
        return z_de(122.0) + 6.0 * (x - 4.0) / 30.0

    def te_p(x):
        return z_de(144.0) - 3.0 * (x - 4.0) / 30.0
    for s, zl in ((-1, "lado_e"), (1, "lado_d")):
        _painel_horizontal(m, f"prof_{'ed'[s > 0]}", s, 4.0, 34.0, le_p, te_p, y_estab, 2, 0.38, zl, zl)
    _deriva_dos_pequenos(m, le_f, te_f, y0f, y1f, 2, 0.35, "traseira", y1f - 9)
    grupos_do_carro(m)
    caixas = caixas_do_casco(estacoes, BM_N, z_de, Y0, BM_JUNTA, 146)
    caixas.append(a_.nucleo())
    for s in (-1, 1):
        x0, x1 = sorted((s * 3.0, s * 34.0))
        caixas.append([x0, y_estab - 4.5, math.floor(le_p(4.0)), x1, y_estab + 4.5, math.ceil(te_p(4.0))])
    yy = y0f
    while yy < y1f - 1e-6:
        y1b = min(y1f, yy + 9)
        zs = [le_f(yy), le_f(y1b), te_f(yy), te_f(y1b)]
        caixas.append([-4.5, round(max(yy, y_estab + 4.5), 3), math.floor(min(zs)), 4.5, round(y1b, 3), math.ceil(max(zs))])
        yy = y1b
    m.caixas = [k for k in caixas if k[4] - k[1] > 0.5]
    return m


# =================================================================================================== o turbo-hélice regional


# o perfil do nariz (a distância da ponta, o raio de fora, o centro do eixo; px): o nariz curto e rombudo do ATR, que desce
TR_PERFIL_NARIZ = ((0, 1.5, -6.5), (2, 5.0, -6.0), (7, 9.5, -5.0), (13, 13.5, -3.8), (21, 17.2, -2.5), (30, 20.2, -1.4), (40, 22.0, -0.6),
                   (50, 22.8, -0.1), (58, TR_R, 0.0))
# os vidros da cabine: (de, até) da ponta e (de, até) do ângulo (graus a partir do alto, + à direita)
TR_CABINE = ((22, 29, 3, 27), (22, 29, -27, -3), (26, 34, 32, 54), (26, 34, -54, -32), (34, 40, 58, 72), (34, 40, -72, -58))
# o perfil da cauda (a distância da junta da frente, o raio de fora, o centro do eixo): a barriga sobe
TR_PERFIL_CAUDA = ((0, TR_R, 0.0), (22, TR_R, 0.0), (48, 21.4, 1.8), (70, 17.6, 5.2), (88, 12.8, 8.6), (102, 8.0, 11.4), (109, 5.0, 12.8),
                   (112, 3.2, 13.4))
TR_PORTA_TRAS = (8.0, 20.0)      # a porta de trás (com a escada embutida): de, até (da junta da frente da cauda)


def _tr_variantes(z_min=None):
    """As variantes da pintura 2 do casco do turbo-hélice (as do jato: a faixa das janelas e a barriga), pelo y do eixo."""
    def atras(P):
        return np.ones(P.shape[:2], bool) if z_min is None else P[..., 2] >= z_min
    return [lambda P: atras(P) & (P[..., 1] >= TR_Y_JANELA - 5.5) & (P[..., 1] <= TR_Y_JANELA + 5.5) & (np.abs(P[..., 0]) > 4),
            lambda P: P[..., 1] <= TR_SOLEIRA + 0.5]


def _tr_preparar(m, papel, regra_raio=TR_R):
    m.desgaste = regra(raio=regra_raio, lado=12.0, cada_placa=5, passo_z=24, fontes_y=(-12.0, 13.0), raio_da_nacele=TR_NACELE, alcance=200.0)
    m.arte.y_janela = TR_Y_JANELA
    m.y0_do_aviao = TR_EIXO


def _tr_piso(m, z0, z1):
    a_ = av()
    meia = math.floor(math.sqrt((TR_R - TR_T) ** 2 - TR_SOLEIRA ** 2)) - 1
    z = z0
    i = 0
    while z < z1 - 1e-6:
        passo = min(8, z1 - z)
        a_.peca(m, f"piso_{i}", (0, TR_SOLEIRA, z + passo / 2), (2 * meia, 0, passo), None, {"c": "interior_aviao"}, uv=f"piso/{passo}")
        z += passo
        i += 1


def _tr_poltronas(m, z0, z1):
    """As fileiras de poltronas (2 + 2), só de perto."""
    a_ = av()
    m.grupo("perto_poltronas", (0, 0, 0))
    z = z0 + 3
    i = 0
    while z + 8 <= z1 - 1:
        for lado, x in (("e", -12), ("d", 12)):
            a_.peca(m, f"poltrona_{i}{lado}", (x, TR_SOLEIRA + 3, z + 2.5), (14, 6, 5), None, {f: "assento" for f in "nslocb" if f != "b"},
                    "perto_poltronas", uv="poltrona/assento")
            a_.peca(m, f"poltrona_encosto_{i}{lado}", (x, TR_SOLEIRA + 9, z + 6), (14, 6, 2), None, {f: "assento" for f in "nslocb" if f != "b"},
                    "perto_poltronas", uv="poltrona/encosto")
        z += 12
        i += 1


def _tr_cabine_furo(P, z_ponta):
    d = P[..., 2] - z_ponta
    cy = np.interp(d, [p[0] for p in TR_PERFIL_NARIZ], [p[2] for p in TR_PERFIL_NARIZ])
    ang = np.degrees(np.arctan2(P[..., 0], P[..., 1] - cy))
    f = np.zeros(P.shape[:2], bool)
    for d0, d1, a0, a1 in TR_CABINE:
        f |= (d >= d0) & (d <= d1) & (ang >= a0) & (ang <= a1)
    return f


def tr_nariz(nome):
    """O NARIZ do turbo-hélice (5,5 m): o radome curto, a cabine com os vidros, a porta de carga da frente do lado esquerdo e a de
    serviço do lado direito (abrem), a primeira janela, o trem do nariz de duas rodas ("trem"; o quebrado) e a cinta de trás. A
    origem: o eixo, no meio do comprimento."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "nariz", "turboelice_regional")
    _tr_preparar(m, "nariz")
    zp, zt = -TR_L_NARIZ / 2, TR_L_NARIZ / 2
    m.d_de = lambda z: z - zp
    a = m.arte
    porta_e = (zp + 60, zp + 76, TR_SOLEIRA, TR_SOLEIRA + 24)
    porta_d = (zp + 58, zp + 68, TR_SOLEIRA, TR_SOLEIRA + 22)
    a.portas = [porta_e + (-1,), porta_d + (1,)]
    a.janelas = [zp + 82.0]
    a.furos = [lambda P: _tr_cabine_furo(P, zp)]
    a.molduras = [lambda P: _moldura(lambda Q: _tr_cabine_furo(Q, zp), P, 1.0)]
    a.padroes = _tr_variantes(zp + 44)
    cascos = []
    perfil = a_.subdividir(TR_PERFIL_NARIZ)
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 15 if max(r0, r1) < 11 else TR_N
        zona = (lambda k, z0, z1, d1=d1, n=n: "frente" if d1 <= 42 else ("teto" if (k * 360.0 / n) % 360 <= 36 or (k * 360.0 / n) % 360 >= 324 else None))
        cascos += a_.anel(m, f"cone{i}_", zp + d0, zp + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="b")
    a_.peca(m, "radome_ponta", (0, TR_PERFIL_NARIZ[0][2], zp + 0.5), (3, 3, 1), None, {"n": "casco"}, zona="frente", pintavel=True)
    d0 = 57
    cortes = a_.faixas_de_z(TR_L_NARIZ - d0, [58 - d0, 60 - d0, 68 - d0, 76 - d0, 80 - d0])

    def zona(k, z0, z1):
        return a_.zona_do_casco(k, z0, z1, None, zt - 10, n=TR_N)
    feitas = a_.anel(m, "reto_", zp + d0, zt, TR_R, TR_R, 0, 0, n=TR_N, cortes=cortes, zona_de=zona, ancora="b")
    for porta, lado, grupo in ((porta_e, -1, "porta_esquerda"), (porta_d, 1, "porta_direita")):
        novas = []
        for c in feitas:
            z_meio = (c["de"][2] + c["ate"][2]) / 2
            ang = (c["k"] * 360.0 / TR_N) % 360
            certo = (lado < 0 and 200 <= ang <= 340) or (lado > 0 and 20 <= ang <= 160)
            if certo and not c.get("dentro") and porta[0] <= z_meio <= porta[1]:
                P, _ = a_.pontos_da_face(c, "c")
                dentro, _ = a_.contorno(P, porta[0], porta[1], porta[2], porta[3], lado)
                if dentro.any():
                    p = copy.deepcopy(c)
                    p["nome"] = c["nome"] + "_porta"
                    p["grupo"] = grupo
                    p["porta"] = porta + (lado,)
                    p["zona"] = None
                    m.cubos.append(p)
                    novas.append(p)
                if dentro.all():
                    m.cubos.remove(c)
                    continue
                c["em_volta_da_porta"] = True
            novas.append(c)
        feitas = novas
    cascos += feitas
    xm = math.sqrt(TR_R ** 2 - (TR_SOLEIRA + 12) ** 2)
    m.grupo("porta_esquerda", (-xm, TR_SOLEIRA + 12, zp + 60))
    m.grupo("porta_direita", (xm, TR_SOLEIRA + 12, zp + 58))
    for c in cascos:
        c["pintavel"] = True
    a_.vidros(m, [c for c in cascos if c in m.cubos])
    _tr_piso(m, zp + 34, zt)
    _tr_poltronas(m, zp + 76, zt)
    a_.peca(m, "divisoria", (0, TR_SOLEIRA + 12, zp + 44), (30, 24, 0), None, {"n": "interior_aviao"})
    a_.peca(m, "painel", (0, TR_SOLEIRA + 6, zp + 24), (18, 5, 3), None, {"c": "interior_aviao", "n": "interior_aviao", "s": "interior_aviao"})
    a_.cinta(m, zt, r=TR_R, lado="tras")
    # o trem do nariz: a perna e as duas rodas; o QUEBRADO, a perna dobrada para trás para dentro do poço e as rodas recolhidas, o
    # fundo delas na linha da barriga (⛑ 08/10/2026, a revisão do M4A2b: as rodas tortas desciam 2 px abaixo do chão do trem inteiro,
    # e o nariz no chão SUBIA 0,7 grau; agora a barriga do nariz encosta: o nariz desce ~2,4 graus, o que a barriga de 0,44 m deixa)
    z = zp + 30
    chao = -TR_EIXO
    m.grupo("extra_trem", (0, 0, z))
    m.grupo("rodas_n", (0, 0, z), pai="extra_trem")
    m.grupo("aros_n", (0, 0, z), pai="extra_trem", oculto=True)
    a_.peca(m, "perna_n", (0, (chao + TR_RODA_NARIZ - 18) / 2, z), (3, int(round(-18 - (chao + TR_RODA_NARIZ))), 3), None,
            {f: "aluminio" for f in "nslocb"}, "extra_trem")
    for lado, x in (("e", -3.5), ("d", 3.5)):
        roda(m, f"roda_n{lado}", (x, chao + TR_RODA_NARIZ, z), TR_RODA_NARIZ, 3, "rodas_n", "aros_n")
    m.grupo("extra_trem_quebrado", (0, 0, z))
    barra_entre(m, "perna_nq", (0.0, -18.0, z), (0.0, -19.5, z + 9.0), 3, 3, "aluminio", "extra_trem_quebrado")
    for lado, x in (("e", -3.5), ("d", 3.5)):
        a_.peca(m, f"roda_nq{lado}", (x, TR_RODA_RECOLHIDA, z + 11), (3, 10, 10), None,
                {"n": "pneu", "s": "pneu", "c": "pneu", "b": "pneu", "l": "roda", "o": "roda"}, "extra_trem_quebrado", uv="roda5q/pneu")
    grupos_do_carro(m)
    m.caixas = (a_.caixas_do_cone(TR_PERFIL_NARIZ, zp, zt) + [a_.nucleo()] + [[-6, chao, z - 6, 6, chao + 12, z + 6, "trem"]]
                + [caixa_pelo_fundo(m, ("perna_nq", "roda_nqe", "roda_nqd"), "trem_quebrado")])
    return m


def tr_tonel(nome, variante="a"):
    """O TONEL do turbo-hélice (4,5 m; 1 no ATR 42, 2 no ATR 72): as janelas a cada 12 px (6 por lado; as cegas mudam com a
    variante), a antena de cima só na "b", o piso, as poltronas e as cintas."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "fuselagem", "turboelice_regional")
    _tr_preparar(m, "fuselagem")
    z0, z1 = -TR_L_TONEL / 2, TR_L_TONEL / 2
    m.d_de = lambda z: z
    a = m.arte
    centros = [-30 + 12 * i for i in range(6)]
    cegas = (1,) if variante == "a" else (4,)
    a.janelas = [z for i, z in enumerate(centros) if i not in cegas]
    a.padroes = _tr_variantes()
    cortes = a_.faixas_de_z(TR_L_TONEL, [a_.PONTA, TR_L_TONEL - a_.PONTA])
    pecas = a_.anel(m, "placa_", z0, z1, TR_R, TR_R, 0, 0, n=TR_N, cortes=cortes,
                    zona_de=lambda k, za, zb: a_.zona_do_casco(k, za, zb, z0 + a_.PONTA, z1 - a_.PONTA, n=TR_N))
    for c in pecas:
        c["pintavel"] = True
    a_.vidros(m, pecas)
    _tr_piso(m, z0, z1)
    _tr_poltronas(m, z0, z1)
    a_.cinta(m, z0, r=TR_R, lado="frente")
    a_.cinta(m, z1, r=TR_R, lado="tras")
    if variante == "b":
        a_.peca(m, "antena", (0, TR_R + 3, 6), (1, 6, 7), a_.rot_x(math.radians(-14)), {f: "aluminio" for f in "nslocb" if f != "b"}, zona="teto")
    grupos_do_carro(m)
    m.caixas = a_.caixas_do_cilindro(z0, z1, 0.0, TR_R) + [a_.nucleo()]
    return m


TR_CARENAGEM_ESTACOES = (
    (-44, 4.0, 47.0, 53.5, 2.2), (-36, 12.0, 44.0, 58.0, 2.6), (-24, 16.5, 42.0, 61.0, 3.0), (20, 16.5, 42.0, 61.0, 3.0),
    (32, 14.0, 43.5, 59.5, 2.8), (40, 6.0, 47.0, 55.0, 2.4),
)
TR_SPONSON_ESTACOES = (
    (-36, 3.0, 15.0, 22.0, 2.4), (-28, 5.4, 13.6, 23.4, 2.8), (16, 5.4, 13.6, 23.4, 2.8), (30, 3.4, 15.4, 22.6, 2.4),
    (38, 1.4, 17.4, 21.4, 2.2),
)
TR_SPONSON_X = 24.0


def tr_tonel_asa(nome):
    """O TONEL DA ASA do turbo-hélice (5,0 m): o tonel reto com as janelas, a CARENAGEM da asa em cima (o caixote arredondado que
    abraça a raiz das asas), as duas CARENAGENS dos trens embaixo (os sponsons, dos lados da barriga), o trem principal (os acessórios
    "trem_e" e "trem_d": a perna e as duas rodas; o quebrado de cada lado) e as cintas. É a "chefe": a origem é o meio do avião."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "fuselagem", "turboelice_regional")
    _tr_preparar(m, "fuselagem")
    z0, z1 = -TR_L_TONEL_ASA / 2, TR_L_TONEL_ASA / 2
    m.d_de = lambda z: z
    a = m.arte
    a.janelas = [-30 + 12 * i for i in range(6) if i not in (2,)]
    a.padroes = _tr_variantes()
    cortes = a_.faixas_de_z(TR_L_TONEL_ASA, [a_.PONTA, TR_L_TONEL_ASA - a_.PONTA])
    pecas = a_.anel(m, "placa_", z0, z1, TR_R, TR_R, 0, 0, n=TR_N, cortes=cortes,
                    zona_de=lambda k, za, zb: a_.zona_do_casco(k, za, zb, z0 + a_.PONTA, z1 - a_.PONTA, n=TR_N))
    for c in pecas:
        c["pintavel"] = True
    a_.vidros(m, pecas)
    _tr_piso(m, z0, z1)
    _tr_poltronas(m, z0, z1)
    a_.cinta(m, z0, r=TR_R, lado="frente")
    a_.cinta(m, z1, r=TR_R, lado="tras")
    # a carenagem da asa (em cima: o teto) e os sponsons (embaixo, dos lados: sem zona)
    car = anel_poligonal(m, "carenagem_asa_", TR_CARENAGEM_ESTACOES, 16, lambda d: d, TR_EIXO, zona_de=lambda k, d0, d1: "teto",
                         dentro="nada", espessura=1)
    for c in car:
        c["pintavel"] = True
    for s in (-1, 1):
        est = [(d, a_x, yb, yt, p) for (d, a_x, yb, yt, p) in TR_SPONSON_ESTACOES]
        sp = anel_poligonal(m, f"sponson_{'ed'[s > 0]}_", est, 12, lambda d: d, TR_EIXO, dentro="nada", espessura=1)
        for c in sp:
            # o sponson do lado s: a seção dele em volta de x = s·TR_SPONSON_X
            for i in (0,):
                c["de"][i] = round(c["de"][i] + s * TR_SPONSON_X, 3)
                c["ate"][i] = round(c["ate"][i] + s * TR_SPONSON_X, 3)
            if c.get("pivo"):
                c["pivo"][0] = round(c["pivo"][0] + s * TR_SPONSON_X, 4)
                c["arte"] = (c["arte"][0], [c["pivo"][0], c["pivo"][1], c["pivo"][2]])
            if c.get("fonte"):
                c["fonte"] = dict(c["fonte"], de=[c["fonte"]["de"][0] + s * TR_SPONSON_X] + c["fonte"]["de"][1:],
                                  ate=[c["fonte"]["ate"][0] + s * TR_SPONSON_X] + c["fonte"]["ate"][1:])
            c["pintavel"] = True
    _tr_trem_principal(m)
    grupos_do_carro(m)
    caixas = a_.caixas_do_cilindro(z0, z1, 0.0, TR_R) + [a_.nucleo()]
    caixas.append([-16, TR_R, -36, 16, 61 - TR_EIXO, 32])
    for s in (-1, 1):
        x0, x1 = sorted((s * 18.6, s * 29.4))
        caixas.append([x0, 13.8 - TR_EIXO, -30, x1, 23.2 - TR_EIXO, 18])
    caixas += _tr_caixas_do_trem_principal(m)
    m.caixas = caixas
    return m


def _tr_trem_principal(m):
    """O trem principal do turbo-hélice (debaixo dos sponsons: "trem_e" e "trem_d", a perna e as duas rodas; o quebrado, o toco e a
    perna dobrada para trás)."""
    a_ = av()
    chao = -TR_EIXO
    z = 4.0
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_trem_{lado}"
        m.grupo(g, (s * TR_X_PRINCIPAL, 0, z))
        m.grupo(f"rodas_{lado}", (0, 0, 0), pai=g)
        m.grupo(f"aros_{lado}", (0, 0, 0), pai=g, oculto=True)
        y_eixo = chao + TR_RODA_PRINCIPAL
        topo = 14.0 - TR_EIXO
        a_.peca(m, f"perna_{lado}", (s * TR_X_PRINCIPAL, (y_eixo + topo) / 2, z), (2, int(round(topo - y_eixo)), 3), None,
                {f: "aluminio" for f in "nslocb"}, g)
        for j, dx in enumerate((-3.5, 3.5)):
            roda(m, f"roda_{lado}{j}", (s * TR_X_PRINCIPAL + dx, y_eixo, z), TR_RODA_PRINCIPAL, 4, f"rodas_{lado}", f"aros_{lado}")
        gq = f"extra_trem_quebrado_{lado}"
        m.grupo(gq, (s * TR_X_PRINCIPAL, 0, z))
        a_.peca(m, f"toco_{lado}", (s * TR_X_PRINCIPAL, topo - 3, z), (3, 6, 3), None, {f: "aluminio" for f in "nslocb"}, gq)
        # a perna caída dobrada para trás, quase deitada debaixo do sponson: a ponta 7 px acima do chão (⛑ 08/10/2026, a revisão do
        # M4A2b: ela descia até 0,5 px abaixo do chão do trem inteiro, e o lado da perna quebrada SUBIA)
        barra_entre(m, f"perna_caida_{lado}", (s * TR_X_PRINCIPAL, topo - 5, z), (s * TR_X_PRINCIPAL, topo - 5.5, z + 10), 3, 3, "aluminio", gq)


def _tr_caixas_do_trem_principal(m):
    chao = -TR_EIXO
    caixas = []
    for lado, s in (("e", -1), ("d", 1)):
        x0, x1 = sorted((s * (TR_X_PRINCIPAL - 8), s * (TR_X_PRINCIPAL + 8)))
        caixas.append([x0, chao, -4, x1, 13.6 - TR_EIXO, 12, f"trem_{lado}"])
        caixas.append(caixa_pelo_fundo(m, (f"toco_{lado}", f"perna_caida_{lado}"), f"trem_quebrado_{lado}"))
    return caixas


def tr_cauda(nome):
    """A CAUDA do turbo-hélice (7,0 m): o anel reto com a porta de trás do lado esquerdo (a de embarque: o grupo "porta_esquerda",
    que a ficha tira, a "porta que falta", quando a ESCADA EMBUTIDA desce: o acessório "escada", a porta deitada até o chão com os
    degraus e o corrimão) e a de serviço do lado direito, as últimas janelas, o cone que sobe, o fim e a cinta da frente. A deriva é a
    seção de cima (a raiz dela começa em TR_DERIVA_D)."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "cauda", "turboelice_regional")
    _tr_preparar(m, "cauda")
    zj = -TR_L_CAUDA / 2
    m.d_de = lambda z: z - zj
    a = m.arte
    porta = (zj + TR_PORTA_TRAS[0], zj + TR_PORTA_TRAS[1], TR_SOLEIRA, TR_SOLEIRA + 27)
    a.portas = [porta + (-1,), porta + (1,)]
    a.janelas = [zj + d for d in (26, 38)]
    a.padroes = _tr_variantes()
    pecas = []
    perfil = [TR_PERFIL_CAUDA[0]] + a_.subdividir(TR_PERFIL_CAUDA[1:])
    d_traseira = TR_PERFIL_CAUDA[-1][0] - 28
    for i in range(len(perfil) - 1):
        d0, r0, c0 = perfil[i]
        d1, r1, c1 = perfil[i + 1]
        n = 15 if max(r0, r1) < 10 else TR_N
        if i == 0:
            d1 = d1 + 1
            cortes = a_.faixas_de_z(d1 - d0, [a_.PONTA, TR_PORTA_TRAS[0], TR_PORTA_TRAS[1]])

            def zona(k, za, zb):
                return a_.zona_do_casco(k, za, zb, zj + a_.PONTA, None, n=TR_N)
            feitas = a_.anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, cortes=cortes, zona_de=zona, ancora="a")
            novas = []
            for c in feitas:
                z_meio = (c["de"][2] + c["ate"][2]) / 2
                ang = (c["k"] * 360.0 / TR_N) % 360
                lado = -1 if ang > 180 else 1
                if not c.get("dentro") and porta[0] <= z_meio <= porta[1] and (20 <= ang <= 160 or 200 <= ang <= 340):
                    P, _ = a_.pontos_da_face(c, "c")
                    dentro, _ = a_.contorno(P, porta[0], porta[1], porta[2], porta[3], lado)
                    if dentro.any():
                        p = copy.deepcopy(c)
                        p["nome"] = c["nome"] + "_porta"
                        p["grupo"] = "porta_esquerda" if lado < 0 else "porta_direita"
                        p["porta"] = porta + (lado,)
                        p["zona"] = None
                        m.cubos.append(p)
                        novas.append(p)
                    if dentro.all():
                        m.cubos.remove(c)
                        continue
                    c["em_volta_da_porta"] = True
                novas.append(c)
            feitas = novas
        else:
            def zona(k, za, zb, d1=d1, n=n):
                if d1 > d_traseira:
                    return "traseira"
                ang = (k * 360.0 / n) % 360
                return "lado_d" if 36 < ang < 144 else "lado_e" if 216 < ang < 324 else None
            feitas = a_.anel(m, f"cone{i}_", zj + d0, zj + d1, r0, r1, c0, c1, n=n, zona_de=zona, ancora="a")
        pecas += feitas
    xm = math.sqrt(TR_R ** 2 - (TR_SOLEIRA + 13) ** 2)
    m.grupo("porta_esquerda", (-xm, TR_SOLEIRA + 13, zj + TR_PORTA_TRAS[0]))
    m.grupo("porta_direita", (xm, TR_SOLEIRA + 13, zj + TR_PORTA_TRAS[0]))
    for c in pecas:
        c["pintavel"] = True
    a_.peca(m, "apu", (0, TR_PERFIL_CAUDA[-1][2], zj + TR_PERFIL_CAUDA[-1][0] + 0.5), (4, 4, 1), None,
            {"s": "escape", "c": "escape", "b": "escape", "l": "escape", "o": "escape"}, zona="traseira")
    a_.vidros(m, [c for c in pecas if c in m.cubos and c["grupo"] == "carro"])
    _tr_piso(m, zj, zj + TR_DERIVA_D)
    _tr_poltronas(m, zj + 22, zj + TR_DERIVA_D)
    # a antepara do fim da cabine (28 x 28: os cantos ficam dentro do casco do cone, de raio 21,5 ali)
    a_.peca(m, "antepara", (0, 0, zj + TR_DERIVA_D + 2), (28, 28, 0), None, {"n": "interior_aviao"})
    a_.cinta(m, zj, r=TR_R, lado="frente")
    _tr_escada(m, porta)
    grupos_do_carro(m)
    m.caixas = a_.caixas_do_cone(TR_PERFIL_CAUDA, zj, TR_L_CAUDA / 2) + [a_.nucleo()] + [_tr_caixa_da_escada(porta)]
    return m


def _tr_escada(m, porta):
    """A ESCADA EMBUTIDA da porta de trás (o acessório "escada"): a porta aberta deitada da soleira até o chão, para fora do lado
    esquerdo, com os 5 degraus por cima e o corrimão de cada lado (proposta do agente: a porta do ATR desce com a escada por dentro).
    A ficha mostra a escada e tira a porta (a "porta que falta" é a esquerda)."""
    a_ = av()
    g = "extra_escada"
    m.grupo(g, (0, 0, 0))
    z0, z1, y0, _ = porta
    xs = -math.sqrt(TR_R ** 2 - y0 ** 2)
    chao = -TR_EIXO
    p0 = np.array([xs - 0.5, y0, 0.0])
    p1 = np.array([xs - (y0 - chao) * 0.95, chao + 0.6, 0.0])
    largura = int(round(z1 - z0)) - 2
    zc = (z0 + z1) / 2
    ax = unit(p1 - p0)
    comp = int(round(np.linalg.norm(p1 - p0)))
    # a porta deitada (a face de baixo é a de fora da porta: a pintura; a de cima, o piso da escada)
    y_ = np.cross(np.array([0.0, 0.0, 1.0]), ax)
    if y_[1] < 0:
        y_ = -y_
    x_ = np.cross(y_, np.array([0.0, 0.0, 1.0])) * 0 + ax
    Rm = np.column_stack([x_, y_, np.cross(x_, y_)])
    meio = (p0 + p1) / 2 - y_ * 0.5
    a_.peca(m, "escada_porta", (meio[0], meio[1], zc), (comp, 1, largura), Rm, {"c": "borracha", "b": "casco", "n": "casco", "s": "casco"}, g,
            pintavel=True)
    for i in range(5):
        f = (i + 0.5) / 5
        p = p0 + (p1 - p0) * f + y_ * 0.5
        a_.peca(m, f"escada_degrau{i}", (p[0], p[1] + 0.5, zc), (3, 1, largura - 2), None, {f_: "aluminio" for f_ in "nslocb" if f_ != "b"}, g,
                uv="escada/degrau")
    for s in (-1, 1):
        q0 = np.array([p0[0], p0[1] + 6, zc + s * (largura / 2 - 0.5)])
        q1 = np.array([p1[0], p1[1] + 6, zc + s * (largura / 2 - 0.5)])
        barra_entre(m, f"escada_corrimao{'ed'[s > 0]}", q0, q1, 1, 1, "aluminio", g)
        barra_entre(m, f"escada_pe{'ed'[s > 0]}", np.array([p1[0] + 1, p1[1] + 0.5, q1[2]]), q1, 1, 1, "aluminio", g)
    m.escada = (p0.tolist(), p1.tolist(), z0, z1)


def _tr_caixa_da_escada(porta):
    z0, z1, y0, _ = porta
    xs = -math.sqrt(TR_R ** 2 - y0 ** 2)
    chao = -TR_EIXO
    return [math.floor(xs - (y0 - chao) * 0.95 - 1), chao, math.floor(z0), math.ceil(xs) - 1, round(y0, 3), math.ceil(z1), "escada"]


def tr_deriva(nome):
    """A DERIVA do turbo-hélice com o profundor em T (meia escala): a deriva enflechada (com a raiz no cone da cauda), o leme de
    direção, e no topo o profundor (as duas metades, com os lemes de profundidade). As zonas: o bordo de ataque (a frente), o leme (a
    traseira) e o topo com o profundor (o teto: o "topo_partido" arranca o T inteiro). A pintura 2: os 4 padrões da cauda do jato."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "deriva", "turboelice_regional")
    m.desgaste = regra(raio=6.0, lado=3.0, cada_placa=99, passo_z=99, fontes_y=(-3.0, 3.0), alcance=140.0)
    # no espaço do avião: a raiz da deriva em y 48 (TR_DERIVA_Y - 35: de TR_DERIVA_D a TR_DERIVA_D + 64 da junta da frente da
    # cauda), o topo em 118 e o profundor em cima
    y0r, y1r = 0.0, 70.0
    h = y1r - y0r
    LE0, TE0, LE1, TE1 = 0.0, 64.0, 46.0, 72.0     # a corda da raiz 64 e a do topo 26 (z da peça, da frente da raiz)
    z_meio = (LE0 + TE1) / 2
    yc = (y0r + y1r) / 2

    def le(y):
        return (LE0 + (LE1 - LE0) * (y + h / 2) / h) - z_meio

    def te(y):
        return (TE0 + (TE1 - TE0) * (y + h / 2) / h) - z_meio
    del yc
    frac = 0.32

    def leme(y):
        return te(y) - frac * (te(y) - le(y))
    t = 6
    a = m.arte

    def hn(P):
        return (P[..., 1] + h / 2) / h

    def cc(P):
        lo, hi = le(P[..., 1]), te(P[..., 1])
        return (P[..., 2] - lo) / np.maximum(1e-6, hi - lo)
    a.padroes = [lambda P: np.abs(P[..., 0]) < 3.5 + 0 * P[..., 1],
                 lambda P: (cc(P) >= (1 - hn(P)) * 0.55) & (np.abs(P[..., 0]) < 3.5),
                 lambda P: (hn(P) >= 0.66) | (np.abs(P[..., 0]) >= 3.5),
                 lambda P: (cc(P) >= 0.5) & (np.abs(P[..., 0]) < 3.5)]
    y_corte = h / 2 - 16
    for j, (ya, yb, zona) in enumerate(((-h / 2, y_corte, None), (y_corte, h / 2, "teto"))):
        zmin = math.floor(min(le(ya), le(yb), te(ya), te(yb)))
        zmax = math.ceil(max(le(ya), le(yb), te(ya), te(yb)))
        for s, f in ((-1, "o"), (1, "l")):
            def dentro(P, Pu):
                y = P[..., 1]
                return (P[..., 2] >= le(y) + 1) & (P[..., 2] <= leme(y) + 2)
            a_.peca(m, f"pele{j}{'ed'[s > 0]}", (s * t / 2, (ya + yb) / 2, (zmin + zmax) / 2), (0, int(round(yb - ya)), zmax - zmin), None,
                    {f: "casco"}, zona=zona, recorte=dentro, pintavel=True, face_pintavel=f)
        a_.barra_de_pe(m, f"bordo{j}", np.array([0.0, ya, le(ya)]), np.array([0.0, yb, le(yb)]), 4, t + 4, "aluminio",
                       zona="frente" if zona is None else zona, topo=False)
        a_.superficie_de_pe(m, f"leme{j}", np.array([0.0, ya, leme(ya)]), np.array([0.0, yb, leme(yb)]), t - 2, te,
                            "traseira" if zona is None else zona)
    # o profundor em T (no topo: o teto), as duas metades
    yp = h / 2 + 3

    def le_p(x):
        return le(h / 2) + 4.0 + 10.0 * (x - 3.0) / 55.0

    def te_p(x):
        return le_p(x) + 30.0 - 12.0 * (x - 3.0) / 55.0
    for s in (-1, 1):
        _painel_horizontal(m, f"prof_{'ed'[s > 0]}", s, 3.0, 58.0, le_p, te_p, yp, 4, 0.36, "teto", "teto")
    grupos_do_carro(m)
    caixas = []
    # as caixas da deriva começam em cima das do cone da cauda (o alto do casco, y 54 do avião): a raiz, mais abaixo, fica dentro do
    # casco
    yy = TR_EIXO + TR_R + 1 - TR_DERIVA_Y
    while yy < h / 2 - 1e-6:
        y1b = min(h / 2, yy + 16)
        zs = [le(yy), le(y1b), te(yy), te(y1b)]
        caixas.append([-5, round(yy, 3), math.floor(min(zs)), 5, round(y1b, 3), math.ceil(max(zs))])
        yy = y1b
    for s in (-1, 1):
        x0, x1 = sorted((s * 5.0, s * 58.0))
        caixas.append([x0, yp - 4.5, math.floor(le_p(3.0)), x1, yp + 4.5, math.ceil(te_p(3.0))])
    caixas.append(a_.nucleo())
    m.caixas = caixas
    m.planta_deriva = (y0r, y1r, LE0, LE1, TE0, TE1, (y0r + y1r) / 2, z_meio)
    m.deriva_dims = (h, z_meio, yp)
    return m


def tr_planta_da_asa():
    """A planta da asa do turbo-hélice (s: a distância do eixo do avião; z: o do avião): a raiz em s 12 (em cima da fuselagem,
    dentro da carenagem), a ponta em 216; o bordo de ataque e o de fuga retos de ponta a ponta (o afilamento todo)."""
    return TR_RAIZ_X, TR_PONTA_X, TR_LE_RAIZ, TR_LE_PONTA, TR_TE_RAIZ, TR_TE_PONTA


def tr_painel_local():
    """O Painel da asa no espaço da peça (a asa esquerda: x_local = s_meio - s; o z, o do avião menos o meio da caixa) e o
    deslocamento (s_meio, z_meio)."""
    a_ = av()
    s0, s1, le0, le1, te0, te1 = tr_planta_da_asa()
    s_meio = (s0 + s1) / 2
    zmin = math.floor(min(le0, le1))
    zmax = math.ceil(max(te0, te1))
    z_meio = (zmin + zmax) / 2
    return a_.Painel(s_meio - s0, s_meio - s1, le0 - z_meio, le1 - z_meio, te0 - z_meio, te1 - z_meio, TR_ASA_T), s_meio, z_meio


def tr_asa(nome):
    """A ASA do turbo-hélice (uma por lado, a direita é a esquerda girada 180 graus; meia escala): de s 12 (a raiz, dentro da
    carenagem) a 216 (13,5 m), as peles, o bordo de ataque, o flap e o aileron (uma superfície), a ponta (a zona da ponta arrancada ou
    torta) e a tampa; a raiz é a "ruptura" (a asa arrancada). O motor é a seção de baixo."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "asa_ext", "turboelice_regional")
    m.desgaste = regra(raio=6.0, lado=3.0, cada_placa=99, passo_z=99, fontes_y=(-3.0, 3.0), alcance=200.0)
    p, s_meio, z_meio = tr_painel_local()
    m.s_da_raiz = a_.S_RAIZ
    a_.painel_de_asa(m, "asa", p, "lado_d", "lado_e", superficie=(p.xr - 10, p.xp + 22, 0.28), corte_raiz=p.xr - 12, corte_ponta=p.xp + 24)
    grupos_do_carro(m)
    m.planta = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
    # as caixas começam a 6 px da raiz (s 18): mais para dentro ficam as da carenagem da asa; as faixas iguais (a última de 6 px
    # crescia para 10, até s 16, e entrava na caixa da carenagem)
    quantas = math.ceil((p.xr - 6 - p.xp) / 16)
    m.caixas = a_.caixas_do_painel(p, p.xr - 6, p.xp, passo=(p.xr - 6 - p.xp) / quantas) + [a_.nucleo()]
    return m


TR_NACELE_ESTACOES = (
    (6, 6.5, 37.0, 50.0, 2.2), (12, 9.4, 34.6, 53.4, 2.4), (30, 10.4, 33.0, 55.4, 2.6), (64, 10.4, 33.0, 55.4, 2.6),
    (84, 8.6, 35.6, 55.4, 2.6), (100, 5.4, 40.0, 54.6, 2.4), (110, 2.0, 46.0, 52.4, 2.2),
)
TR_NACELE_N = 14
TR_NACELE_D0 = -64.0     # o plano da hélice (z do avião): 2,9 m à frente do bordo de ataque da asa no motor


def tr_motor(nome):
    """O MOTOR do turbo-hélice (a nacele debaixo da asa, de d 6 a 110 do plano da hélice; o esquerdo e o direito são o mesmo tipo): o
    spinner e a hélice de 6 pás (o acessório "helice", com as caixas do disco; a torta, a forma "bocal_amassado"), a
    boca de ar debaixo do spinner, as tampas do lado do capô ("carenagem_aberta" e "carenagem_faltando"; o motor por dentro), o escape
    do lado de fora e o fim da nacele. A origem: o meio da nacele (d 55), no eixo da hélice."""
    a_ = av()
    m = a_.gc.Modelo(nome, lado=512)
    preparar(m, "motor", "turboelice_regional")
    D_MEIO, Y0 = 55.0, TR_EIXO_HELICE
    m.d_de = lambda z: z + D_MEIO
    m.y0_do_aviao = Y0
    m.topo_da_nacele = 54.0 - Y0

    def z_de(d):
        return d - D_MEIO
    m.desgaste = regra(raio=10.4, lado=6.0, cada_placa=7, passo_z=24, fontes_y=(-6.0, 4.0), raio_da_nacele=10.4, alcance=110.0)
    m.arte = arte_de_furos(m, [])
    m.arte.padroes = [lambda P: (m.d_de(P[..., 2]) >= 6.0) & (m.d_de(P[..., 2]) <= 64.0)]
    m.arte.fuligem = lambda P: (m.d_de(P[..., 2]) > 44) & (m.d_de(P[..., 2]) < 90) & (P[..., 0] * 0 + P[..., 1] < 2)

    def zona(k, d0, d1):
        ang = (k * 360.0 / TR_NACELE_N) % 360
        if d1 <= 12.6:
            return "frente"
        if d0 >= 83.4:
            return "traseira"
        if ang <= 30 or ang >= 330:
            return "teto"
        if d1 <= 50.6 and 40 < ang < 140:
            return "lado_d"
        if d1 <= 50.6 and 220 < ang < 320:
            return "lado_e"
        return None
    pecas = anel_poligonal(m, "nacele_", TR_NACELE_ESTACOES, TR_NACELE_N, z_de, Y0, zona_de=zona, cortes=(12.6, 50.6, 83.4))
    for c in pecas:
        c["pintavel"] = True
        if c.get("zona") in ("lado_e", "lado_d"):
            c["tampa_da_nacele"] = True
    tampa_poligonal(m, "frente_da_nacele", TR_NACELE_ESTACOES[0], TR_NACELE_N, z_de(6), Y0, -1, zona="frente")
    tampa_poligonal(m, "fim", TR_NACELE_ESTACOES[-1], TR_NACELE_N, z_de(110), Y0, 1, zona="traseira")
    a_.peca(m, "motor_dentro", (0, 0, z_de(32)), (12, 13, 30), None, {f: "escape" for f in "nslocb"})
    a_.peca(m, "boca_de_ar", (0, 36.6 - Y0, z_de(12.5)), (8, 4, 1), None, {"n": "escape", "c": "casco", "l": "casco", "o": "casco", "b": "casco"},
            zona="frente", pintavel=True)
    for s in (-1, 1):
        a_.peca(m, f"escape_{'ed'[s > 0]}", (s * 10.3, 46.0 - Y0, z_de(58)), (1, 4, 10), None, {"l" if s > 0 else "o": "escape"})
    cubo = (0.0, 0.0, z_de(4))
    m.grupo("extra_helice", cubo)
    spinner(m, "spinner", cubo, 5.0, 8.0, "extra_helice")
    helice(m, "helice", cubo, TR_RAIO_HELICE, 6, 0.0, "extra_helice", raio_cubo=4.5, corda=4, passo=24.0, ponta=5)
    grupos_do_carro(m)
    caixas = []
    # o topo das caixas da nacele: abaixo do fundo da caixa da asa (a meia grossura 5) no lado de dentro da nacele, inteiro para baixo
    lado_de_dentro = TR_X_MOTOR - 11.5 - TR_RAIZ_X
    topo_da_asa = math.floor(TR_ASA_Y + lado_de_dentro * math.tan(math.radians(TR_DIEDRO)) - 5.1 - Y0) + Y0
    for d0, d1 in ((6, 30), (30, 64), (64, 90), (90, 110)):
        pts = [v for dd in (d0, d1) for v in vertices(secao_em(TR_NACELE_ESTACOES, dd), TR_NACELE_N)]
        xs = [abs(q[0]) for q in pts]
        ys = [q[1] for q in pts]
        topo = min(max(ys), topo_da_asa)
        caixas.append([-max(xs) + 0.3, min(ys) - Y0 + 0.3, z_de(d0), max(xs) - 0.3, topo - Y0, z_de(d1)])
    r = TR_RAIO_HELICE
    caixas += [[-4.5, -r, z_de(4) - 8, 4.5, r, z_de(4) + 4, "helice"], [-math.ceil(r * 0.866), -math.ceil(r * 0.5), z_de(4) - 8,
                                                                        math.ceil(r * 0.866), math.ceil(r * 0.5), z_de(4) + 4, "helice"]]
    caixas.append(a_.nucleo())
    m.caixas = caixas
    return m


# ============================================================================================================ as famílias
#
# A FICHA DE CADA FAMÍLIA (o FamiliasIntermunicipais.java, gerado: python lab/veiculos/_intermunicipal.py --familia): as seções de
# cada "comprimento" (o papel, o tipo, o meio no espaço do avião, a rolagem a mais, o lado, se vira), os apoios, a porta da escada
# do pátio, o meio do avião e as plantas das asas. O espaço do avião é o do _aviao: px, x para a direita, y para cima com o chão em
# 0 debaixo das rodas principais, a frente em -z, o z = 0 no meio da asa (o teco-teco, o bimotor) ou do tonel da asa (o
# turbo-hélice). O "comprimento" do teco-teco é o MODELO: 1 o triciclo, 2 a bequilha (sem tonel: a Montagem só escolhe a variante
# do papel TONEL); o do turbo-hélice, os tonéis (1 o ATR 42, 2 o ATR 72); o bimotor tem um só.


def comprimentos(familia):
    return {"teco_teco": (1, 2), "bimotor": (1,), "turboelice_regional": (1, 2)}[familia]


def secoes(familia, n):
    """As seções do avião (o papel, o tipo, x, y, z do meio no espaço do avião, a rolagem a mais, o lado, se vira), na ordem da
    fuselagem (da frente para trás) e depois as outras. A ORDEM é o desempate do dono da célula disputada (Montagem.donos: no
    empate de raios, a ordem menor ganha): nos pequenos, a asa inteira vem antes da cabine (a asa passa por cima dela no teco-teco e
    por baixo no bimotor, na mesma coluna; sem isso, a cabine ganhava a única célula da coluna do meio da asa: no capotado, no de
    nariz no chão e no rumo de 90 graus), e no bimotor os motores vêm antes da asa (a coluna do meio do motor tem a ponta da asa
    do lado). A casca da fuselagem (a cabine e a cauda) segue da frente para trás."""
    if familia == "teco_teco":
        b = "_B" if n == 2 else ""
        return [("TONEL_ASA", "AVIAO_TT_ASA", 0.0, TT_ASA_Y, 0.0, 0.0, 0, False),
                ("NARIZ", f"AVIAO_TT_CABINE{b}", 0.0, 20.0, 36.0 - TT_Z0, 0.0, 0, False),
                ("CAUDA", f"AVIAO_TT_CAUDA{b}", 0.0, 24.0, 102.0 - TT_Z0, 0.0, 0, False)]
    if familia == "bimotor":
        return [("MOTOR", "AVIAO_BM_MOTOR", -BM_X_MOTOR, BM_EIXO_HELICE, 59.0 - BM_Z0, 0.0, -1, False),
                ("MOTOR", "AVIAO_BM_MOTOR", BM_X_MOTOR, BM_EIXO_HELICE, 59.0 - BM_Z0, 0.0, 1, False),
                ("TONEL_ASA", "AVIAO_BM_ASA", 0.0, BM_ASA_Y, 0.0, 0.0, 0, False),
                ("NARIZ", "AVIAO_BM_CABINE", 0.0, 22.0, 45.0 - BM_Z0, 0.0, 0, False),
                ("CAUDA", "AVIAO_BM_CAUDA", 0.0, 26.0, 118.0 - BM_Z0, 0.0, 0, False)]
    f, t = TR_TONEIS[n]
    lista = []
    z_frente = -TR_L_TONEL_ASA / 2 - f * TR_L_TONEL
    lista.append(("NARIZ", "AVIAO_TR_NARIZ", 0.0, TR_EIXO, z_frente - TR_L_NARIZ / 2, 0.0, 0, False))
    for j in range(f):
        lista.append(("TONEL", "TONEL", 0.0, TR_EIXO, z_frente + TR_L_TONEL / 2 + j * TR_L_TONEL, 0.0, 0, True))
    lista.append(("TONEL_ASA", "AVIAO_TR_TONEL_ASA", 0.0, TR_EIXO, 0.0, 0.0, 0, False))
    for j in range(t):
        lista.append(("TONEL", "TONEL", 0.0, TR_EIXO, TR_L_TONEL_ASA / 2 + TR_L_TONEL / 2 + j * TR_L_TONEL, 0.0, 0, True))
    z_cauda = TR_L_TONEL_ASA / 2 + t * TR_L_TONEL
    lista.append(("CAUDA", "AVIAO_TR_CAUDA", 0.0, TR_EIXO, z_cauda + TR_L_CAUDA / 2, 0.0, 0, False))
    lista.append(("DERIVA", "AVIAO_TR_DERIVA", 0.0, TR_DERIVA_Y, z_cauda + TR_DERIVA_D + 36.0, 0.0, 0, False))
    p, s_meio, z_meio = tr_painel_local()
    u_meio = s_meio - TR_RAIZ_X
    d = math.radians(TR_DIEDRO)
    for lado in (-1, 1):
        lista.append(("ASA_EXT", "AVIAO_TR_ASA", lado * (TR_RAIZ_X + u_meio * math.cos(d)), TR_ASA_Y + u_meio * math.sin(d), z_meio,
                      TR_DIEDRO if lado < 0 else 180 - TR_DIEDRO, lado, False))
    for lado in (-1, 1):
        lista.append(("MOTOR", "AVIAO_TR_MOTOR", lado * TR_X_MOTOR, TR_EIXO_HELICE, TR_NACELE_D0 + 55.0, 0.0, lado, False))
    return lista


def _z_tt(d):
    return d - TT_Z0


def apoios(familia, n):
    """Os APOIOS (px, no espaço do avião, na pose de rodas): os nomes de toda família (a roda do nariz, as principais, o radome, as
    barrigas, as naceles, as pontas, o cone da cauda) e os do avião virado (o topo das asas, da deriva e do capô). Na bequilha, a
    "roda_nariz" é a BEQUILHA (a terceira roda: o "de rodas" das contas que não sabem do modelo sai certo), e a "bequilha" é a
    mesma."""
    if familia == "teco_teco":
        z_ponta_asa = (TT_LE + TT_TE_PONTA) / 2
        lista = []
        if n == 2:
            bq = (0.0, 18.9 - TT_RODA_BEQUILHA, _z_tt(TT_B_BEQUILHA_D))
            lista += [("roda_nariz",) + bq, ("principal_e", -TT_X_PRINCIPAL, 0.0, _z_tt(TT_B_PRINCIPAL_D)),
                      ("principal_d", TT_X_PRINCIPAL, 0.0, _z_tt(TT_B_PRINCIPAL_D)), ("bequilha",) + bq]
        else:
            lista += [("roda_nariz", 0.0, 0.0, _z_tt(TT_NARIZ_D)), ("principal_e", -TT_X_PRINCIPAL, 0.0, _z_tt(TT_PRINCIPAL_D)),
                      ("principal_d", TT_X_PRINCIPAL, 0.0, _z_tt(TT_PRINCIPAL_D))]
        lista += [("radome", 0.0, TT_EIXO_HELICE, _z_tt(0)), ("barriga_nariz", 0.0, 9.6, _z_tt(18)), ("barriga", 0.0, 8.0, 0.0),
                  ("nacele_e", -7.0, 8.6, 0.0), ("nacele_d", 7.0, 8.6, 0.0), ("ponta_e", -TT_ENVERGADURA, TT_ASA_Y - TT_ASA_T / 2, z_ponta_asa),
                  ("ponta_d", TT_ENVERGADURA, TT_ASA_Y - TT_ASA_T / 2, z_ponta_asa), ("barriga_cauda", 0.0, 18.0, _z_tt(114)),
                  ("cone_cauda", 0.0, 21.2, _z_tt(132)), ("topo_asa_e", -(TT_ENVERGADURA - 8), TT_ASA_Y + TT_ASA_T / 2, z_ponta_asa),
                  ("topo_asa_d", TT_ENVERGADURA - 8, TT_ASA_Y + TT_ASA_T / 2, z_ponta_asa),
                  ("topo_deriva", 0.0, 41.0 if n == 2 else 43.0, _z_tt(127)), ("topo_capo", 0.0, 27.2, _z_tt(14))]
        return lista
    if familia == "bimotor":
        dd = math.radians(BM_DIEDRO)
        y_ponta = BM_ASA_Y + BM_ENVERGADURA * math.tan(dd)
        return [("roda_nariz", 0.0, 0.0, BM_NARIZ_D - BM_Z0), ("principal_e", -(BM_X_PRINCIPAL + 2.0), 0.0, BM_PRINCIPAL_D - BM_Z0),
                ("principal_d", BM_X_PRINCIPAL + 2.0, 0.0, BM_PRINCIPAL_D - BM_Z0), ("radome", 0.0, 18.5, -BM_Z0),
                ("barriga_nariz", 0.0, 13.0, BM_NARIZ_D - BM_Z0), ("barriga", 0.0, BM_ASA_Y - BM_ASA_T / 2, 0.0),
                ("nacele_e", -BM_X_MOTOR, 13.4, 46 - BM_Z0), ("nacele_d", BM_X_MOTOR, 13.4, 46 - BM_Z0),
                ("ponta_e", -BM_ENVERGADURA, y_ponta - BM_ASA_T / 2, 0.0), ("ponta_d", BM_ENVERGADURA, y_ponta - BM_ASA_T / 2, 0.0),
                ("barriga_cauda", 0.0, 18.0, 118 - BM_Z0), ("cone_cauda", 0.0, 22.8, 146 - BM_Z0),
                ("topo_asa_e", -(BM_ENVERGADURA - 8), BM_ASA_Y + (BM_ENVERGADURA - 8) * math.tan(dd) + BM_ASA_T / 2, 0.0),
                ("topo_asa_d", BM_ENVERGADURA - 8, BM_ASA_Y + (BM_ENVERGADURA - 8) * math.tan(dd) + BM_ASA_T / 2, 0.0),
                ("topo_deriva", 0.0, 47.5, 143 - BM_Z0), ("topo_capo", 0.0, 33.6, 60 - BM_Z0)]
    f, t = TR_TONEIS[n]
    z_ponta = -TR_L_TONEL_ASA / 2 - f * TR_L_TONEL - TR_L_NARIZ
    z_cauda = TR_L_TONEL_ASA / 2 + t * TR_L_TONEL
    d = math.radians(TR_DIEDRO)
    x_ponta = TR_RAIZ_X + (TR_PONTA_X - TR_RAIZ_X) * math.cos(d)
    y_ponta = TR_ASA_Y + (TR_PONTA_X - TR_RAIZ_X) * math.sin(d)
    z_ponta_asa = (TR_LE_PONTA + TR_TE_PONTA) / 2
    return [("roda_nariz", 0.0, 0.0, z_ponta + 30), ("principal_e", -TR_X_PRINCIPAL, 0.0, 4.0), ("principal_d", TR_X_PRINCIPAL, 0.0, 4.0),
            ("radome", 0.0, TR_EIXO - 6.5, z_ponta), ("barriga_nariz", 0.0, TR_EIXO - 0.6 - 22.0, z_ponta + 40),
            ("barriga", 0.0, TR_EIXO - TR_R, 0.0), ("nacele_e", -TR_X_MOTOR, 33.0, TR_NACELE_D0 + 47), ("nacele_d", TR_X_MOTOR, 33.0, TR_NACELE_D0 + 47),
            ("ponta_e", -x_ponta, y_ponta - TR_ASA_T / 2, z_ponta_asa), ("ponta_d", x_ponta, y_ponta - TR_ASA_T / 2, z_ponta_asa),
            ("barriga_cauda", 0.0, TR_EIXO + 3.4 - 20.0, z_cauda + TR_DERIVA_D + 14),
            ("cone_cauda", 0.0, TR_EIXO + 13.4 - 3.2, z_cauda + TR_L_CAUDA),
            ("topo_asa_e", -(x_ponta - 20), y_ponta + TR_ASA_T / 2 - 1, z_ponta_asa), ("topo_asa_d", x_ponta - 20, y_ponta + TR_ASA_T / 2 - 1, z_ponta_asa),
            ("topo_deriva", 0.0, TR_DERIVA_Y + 40.0, z_cauda + TR_DERIVA_D + 52), ("topo_capo", 0.0, TR_EIXO + TR_R, z_ponta + 50),
            ("helice_e", -TR_X_MOTOR, TR_EIXO_HELICE - TR_RAIO_HELICE, TR_NACELE_D0 + 4),
            ("helice_d", TR_X_MOTOR, TR_EIXO_HELICE - TR_RAIO_HELICE, TR_NACELE_D0 + 4),
            ("sponson_e", -TR_SPONSON_X, 13.8, -4.0), ("sponson_d", TR_SPONSON_X, 13.8, -4.0)]


def porta(familia, n):
    """A porta da escada (a de embarque: o x do casco na soleira, a altura da soleira e o z do meio do vão; px)."""
    if familia == "teco_teco":
        return (-9.0, TT_PORTA[2], _z_tt((TT_PORTA[0] + TT_PORTA[1]) / 2))
    if familia == "bimotor":
        return (-9.6, BM_PORTA_E[2], (BM_PORTA_E[0] + BM_PORTA_E[1]) / 2 - BM_Z0)
    f, t = TR_TONEIS[n]
    z_cauda = TR_L_TONEL_ASA / 2 + t * TR_L_TONEL
    return (-math.sqrt(TR_R ** 2 - TR_SOLEIRA ** 2), TR_EIXO + TR_SOLEIRA, z_cauda + (TR_PORTA_TRAS[0] + TR_PORTA_TRAS[1]) / 2)


def centro(familia, n):
    """O meio do avião (px): entre a ponta e o fim da cauda, na altura do eixo (o "grupo" da ficha: a distância do desenho conta dele)."""
    if familia == "teco_teco":
        return (0.0, 20.0, _z_tt(66))
    if familia == "bimotor":
        return (0.0, 22.0, 73 - BM_Z0)
    f, t = TR_TONEIS[n]
    z_ponta = -TR_L_TONEL_ASA / 2 - f * TR_L_TONEL - TR_L_NARIZ
    z_fim = TR_L_TONEL_ASA / 2 + t * TR_L_TONEL + TR_L_CAUDA
    return (0.0, TR_EIXO, (z_ponta + z_fim) / 2)


def comprimento_total(familia, n):
    """O comprimento do avião (m), da ponta ao fim da cauda, e a referência (o plano, 3.1)."""
    if familia == "teco_teco":
        return 132 / 16, 8.28
    if familia == "bimotor":
        return 146 / 16, 9.09
    f, t = TR_TONEIS[n]
    return (TR_L_NARIZ + (f + t) * TR_L_TONEL + TR_L_TONEL_ASA + TR_L_CAUDA) / 16, (22.67 if n == 1 else 27.17)


TONEIS_DA_FAMILIA = {"teco_teco": (), "bimotor": (), "turboelice_regional": ("AVIAO_TR_TONEL_A", "AVIAO_TR_TONEL_B")}
NOME_JAVA = {"teco_teco": "tecoTeco", "bimotor": "bimotor", "turboelice_regional": "turboeliceRegional"}


def _n(v):
    return f"{v:.4f}".rstrip("0").rstrip(".") if abs(v - round(v)) > 1e-9 else str(int(round(v)))


def familia_java():
    """O FamiliasIntermunicipais.java (GERADO): as três famílias, cada uma no seu método (as seções, os apoios, a porta, o meio, os
    tonéis e a planta da asa do turbo-hélice)."""
    L = ["package com.devilsden.carros;", "", "import com.devilsden.carros.FamiliaDeAviao.Papel;", "", "/**",
         " * AS FAMÍLIAS DO INTERMUNICIPAL (M4A2b, 08/10/2026; o pedido do dono: os voos de até uma hora, o \"teco-teco\"): o teco_teco, o",
         " * bimotor e o turboelice_regional (o Cessna 172 e o 180, o Baron 58, o ATR 42 e o 72 de referência, sem marca nem nome). GERADO por",
         " * {@code python lab/veiculos/_intermunicipal.py --familia}, de lab/veiculos/_intermunicipal.py (secoes, apoios, porta, centro):",
         " * não editar à mão; mudou o _intermunicipal.py, gere de novo (o IntermunicipalTest confere as seções contra os modelos). Em px (16",
         " * por bloco), no espaço do avião: x para a direita, y para cima com o chão em 0 (debaixo das rodas principais), a frente em -z.",
         " * O \"comprimento\" do teco-teco é o modelo (1 o triciclo, 2 a bequilha); o do turbo-hélice, os tonéis (1 o ATR 42, 2 o 72).",
         " */", "final class FamiliasIntermunicipais {", "\tprivate FamiliasIntermunicipais() {", "\t}"]
    for familia in FAMILIAS:
        L += ["", f"\tstatic FamiliaDeAviao {NOME_JAVA[familia]}() {{", f"\t\tFamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor(\"{familia}\");"]
        if TONEIS_DA_FAMILIA[familia]:
            L.append("\t\tf.toneis(" + ", ".join(f"TipoDeCarro.{t}" for t in TONEIS_DA_FAMILIA[familia]) + ");")
        for n in comprimentos(familia):
            m_, ref = comprimento_total(familia, n)
            L.append(f"\t\t// {n}: {m_:.2f} m (a referência, {ref:.2f} m)")
            for papel, tipo, x, y, z, rol, lado, viravel in secoes(familia, n):
                t = "null" if tipo == "TONEL" else f"TipoDeCarro.{tipo}"
                L.append(f"\t\tf.secao({n}, Papel.{papel}, {t}, {_n(x)}, {_n(y)}, {_n(z)}, {_n(rol)}F, {lado}, {str(viravel).lower()});")
            for nome, x, y, z in apoios(familia, n):
                L.append(f"\t\tf.apoio({n}, \"{nome}\", {_n(x)}, {_n(y)}, {_n(z)});")
            px, py, pz = porta(familia, n)
            L.append(f"\t\tf.porta({n}, {_n(px)}, {_n(py)}, {_n(pz)});")
            cx, cy, cz = centro(familia, n)
            L.append(f"\t\tf.centro({n}, {_n(cx)}, {_n(cy)}, {_n(cz)});")
        if familia == "turboelice_regional":
            p, _, _ = tr_painel_local()
            pts = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
            L.append("\t\tf.planta(TipoDeCarro.AVIAO_TR_ASA, new double[][] {" + ", ".join(f"{{{_n(a)}, {_n(b)}}}" for a, b in pts) + "});")
        L += ["\t\treturn f.pronta();", "\t}"]
    L += ["}"]
    destino = os.path.join(_LAB, "..", "mods", "carros", "src", "main", "java", "com", "devilsden", "carros", "FamiliasIntermunicipais.java")
    destino = os.path.normpath(destino)
    with open(destino, "w", encoding="utf-8", newline="\n") as arq:
        arq.write("\n".join(L) + "\n")
    print("escrito:", destino)


# ================================================================================================= a prévia do avião montado


def previa(familia, n, ferrugem=1, cor=(216, 214, 206), cor2=(63, 92, 128), cor_asa=None, variantes=None, saida=None, so=None, extras_mais=(),
           formas=None, escala=1.5, vidro="inteiro", sem_helice=(), extras_menos=()):
    """O AVIÃO MONTADO das famílias do intermunicipal (como o --montado do lab/previa_carros.py faz com o jato médio): as seções
    postas no espaço do avião como o jogo põe (o meio de cada uma, a rolagem a mais), com a pintura, a variante da pintura 2 por
    tipo ('variantes': {tipo: k}), os acessórios da montagem (o trem, a cinta de trás de cada junta), a hélice (o acessório que o
    Intermunicipais.acabamento liga; 'sem_helice': os tipos sem ela), os pedidos ('extras_mais') e os tirados ('extras_menos': o
    "trem" com o "trem_quebrado" no lugar), e as formas ('formas': {tipo: {zona: k}}). As vistas: o lado esquerdo, o 3/4 da frente, o 3/4 de trás, de cima, de frente e de baixo."""
    import previa_carros as pc
    from PIL import Image, ImageDraw
    a_ = av()
    if ferrugem >= 5:
        cor, cor2 = a_.queimada(cor), a_.queimada(cor2)
        cor_asa = a_.queimada(cor_asa) if cor_asa else None
    cache = {}
    polis = []
    lista = secoes(familia, n)
    j_tonel = 0
    for (papel, tipo, x, y, z, rol, lado, viravel) in lista:
        if so and papel not in so:
            continue
        if tipo == "TONEL":
            tipo = TONEIS_DA_FAMILIA[familia][j_tonel % 2]
            j_tonel += 1
        nome = tipo.lower()
        if nome not in cache:
            mm = a_.gc.gerar(nome)
            pc.subpartes(mm)
            cache[nome] = mm
        m = cache[nome]
        base, det, ferr = m.texturas
        ligar = ({"trem", "trem_e", "trem_d", "cinta_tras"} | set(extras_mais) | ({"helice"} if tipo not in sem_helice else set())) - set(extras_menos)
        pose = {"ocultos": [], "rotacoes": {}}
        pc.esconder_formas(m, pose, (formas or {}).get(tipo, {}), ",".join(sorted(ligar)))
        pose["ocultos"] += [g for g in m.grupos if g.startswith("aros")] + ["vidro_trincado" if vidro != "trincado" else "vidro_inteiro"]
        if vidro == "sem":
            pose["ocultos"] += ["vidro_inteiro", "vidro_trincado"]
        k = (variantes or {}).get(tipo, 0)
        vs = getattr(m, "pintura2_variantes", [])
        base2 = vs[k - 1] if 0 < k <= len(vs) else None
        c1 = (cor_asa or cor) if papel in ("ASA_INT", "ASA_EXT", "PROFUNDOR") else cor
        tex = pc.textura_composta(base, det, ferr, c1, "inteiro", ferrugem, base2, cor2, getattr(m, "ferrugem_destroco", None),
                                  getattr(m, "ferrugem_queimado", None))
        Rr = pc.rot_z(math.radians(-rol))
        desl = np.array([x, y, z], float)
        troca = {"c": "b", "b": "c", "l": "o", "o": "l"} if abs(rol) > 90 else {}
        esc = getattr(m, "escala", 1)
        for face, pts, uvs in pc.montar(m, pose):
            mundo = [Rr @ (p * esc) + desl for p in pts]
            polis.append((troca.get(face, face), mundo, uvs, tex, False))
    nomes = [("lado esquerdo", pc.VISTAS["lado esquerdo"]), ("3/4 da frente", pc.vista_obliqua(35, 22)), ("3/4 de trás", pc.vista_obliqua(150, 25)),
             ("cima", pc.VISTAS["cima"]), ("frente", pc.VISTAS["frente"]), ("de baixo", pc.vista_obliqua(60, -30))]
    imagens = []
    for nome_v, v in nomes:
        pc.VISTAS["_tmp"] = v
        imagens.append((nome_v, pc.desenhar(polis, None, "_tmp", escala)))
    margem = 10
    largura = margem + max(im.width for _, im in imagens[:3]) + margem + max(im.width for _, im in imagens[3:]) + margem
    col1 = 34 + sum(im.height + 14 + margem for _, im in imagens[:3])
    col2 = 34 + sum(im.height + 14 + margem for _, im in imagens[3:])
    folha = Image.new("RGB", (largura, max(col1, col2)), (200, 198, 192))
    dw = ImageDraw.Draw(folha)
    dw.text((margem, 4), f"{familia} {n}: ferrugem {ferrugem}, variantes {variantes or {}}, formas {formas or {}}", fill=(20, 20, 20))
    x0 = margem
    for coluna in (imagens[:3], imagens[3:]):
        yy = 34
        for nome_v, im in coluna:
            dw.text((x0, yy - 14), nome_v, fill=(20, 20, 20))
            folha.paste(im, (x0, yy))
            yy += im.height + 14 + margem
        x0 += max(im.width for _, im in coluna) + margem
    destino = saida or os.path.join(os.environ.get("TEMP", "."), f"previa_{familia}_{n}.png")
    folha.save(destino)
    print("prévia:", destino, folha.size)
    return destino


def _arg(nome, padrao):
    if f"--{nome}" in sys.argv:
        i = sys.argv.index(f"--{nome}")
        if i + 1 < len(sys.argv):
            return sys.argv[i + 1]
    return padrao


if __name__ == "__main__":
    try:
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    except Exception:                                                  # noqa: BLE001
        pass
    if "--familia" in sys.argv:
        familia_java()
    elif "--previa" in sys.argv:
        fam = _arg("previa", "teco_teco")
        hexa = lambda s: tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))  # noqa: E731
        var = {}
        for par in filter(None, _arg("variantes", "").split(",")):
            t, k = par.split("=")
            var[t.upper()] = int(k)
        previa(fam, int(_arg("n", "1")), ferrugem=int(_arg("ferrugem", "1")), cor=hexa(_arg("cor", "D8D6CE")), cor2=hexa(_arg("cor2", "3F5C80")),
               variantes=var, saida=_arg("saida", None), extras_mais=[e for e in _arg("extras", "").split(",") if e],
               extras_menos=[e for e in _arg("sem", "").split(",") if e],
               escala=float(_arg("escala", "1.5")), vidro=_arg("vidro", "inteiro"))
    else:
        print(__doc__)
