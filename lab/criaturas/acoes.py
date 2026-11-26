# -*- coding: utf-8 -*-
"""AS AÇÕES DA CRIATURA no jogo (a frente V3 da Alpha jogável, 20/11/2026): as ações do Trailer 3 e as novas, assadas no Blender e
gravadas como DADO (um JSON por ação em assets/devilsden_criaturas/acoes/, lido pelo jogo no recarregar dos recursos e montado com o
AnimationDefinition.Builder). Nunca Java gerado: só o "sair da terra" assado por osso e por quadro passa do limite de 64 KB por método.

O corpo e as ações de partida são os do Trailer 3, que o dono aprovou: o lab/video/criatura.py (da sessão "Conteúdo e Divulgação"), que
aqui SÓ SE LÊ (pelo corpo.trailer(): o texto executado num módulo à parte). As ações novas (o atordoado, o levantar, o grito, as esperas...)
são escritas aqui no MESMO formato das do trailer (os ossos de FK em graus, Euler Y, X, Z nos eixos do corpo; o "quadril_loc"; os "alvos" do
IK em px no espaço do esqueleto) e passam pelo mesmo IK do Blender.

*** O CAMINHO ***

1. As chaves (o quadro e a pose) de cada ação: as do trailer (_acao_terra, _acao_bote, _acao_cabeca, _acao_recuo, o p_rastejar) e as novas.
   Em todas: (a) os apoios que o trailer deixou no ar no rastejar(0) descem para a casa (a espera e o aviso são parados); (b) NO LUGAR (o bote
   e o recuo perdem o avanço do quadril e os alvos andam junto: a entidade anda sozinha); (c) SEM o giro de base da cabeça (o ry) nem a quebra
   do tronco_b da pose de base (o contrato da V2: os dois vêm do genoma).
2. O assado (--assar, o Blender em segundo plano com o --factory-startup e o NOSSO script; o criatura.py só é lido; nada da sessão de vídeo é
   aberto nem gravado): por ação e por quadro, a matriz e a cabeça de cada osso como o Blender resolve (o IK das cadeias). O cru vai para fora
   do Git; a conversão (os números do jogo de cada quadro) vai para lab/criaturas/acoes_assadas.json.gz.
3. A conversão: a rotação local de cada osso (Δ = O_pose·O_repouso⁻¹, L = Δ_pai⁻¹·Δ, C·L·Cᵀ em Z, Y, X: o pose_do_assado do corpo.py),
   DESENROLADA quadro a quadro (das duas soluções Z, Y, X e dos 360°, a mais perto do quadro anterior); a posição do quadril; os alvos no
   espaço da raiz do jogo (X para a esquerda, Y para BAIXO, Z para trás, a origem no pivô da raiz, no chão).
4. O corte: fica o quadro onde a interpolação CATMULLROM do jogo (a Mth.catmullrom com as pontas presas, o espelho do KeyframeAnimations)
   erra mais de 0,5° (a rotação) ou 0,05 px (a posição, os alvos) contra o assado; o 1º e o último sempre ficam.
5. Os JSON (o formato 1 das ações, o doc 21): os valores na entrada do KeyframeAnimations (graus pelo degreeVec; o posVec troca o Y).

*** COMO RODAR ***

    python lab/criaturas/acoes.py --assar      o Blender assa as ações (pela trava maquina-sozinha: bash maquina_sozinha.sh V3 python ...);
                                               antes olha o tasklist: com um blender.exe aberto (o render da sessão de vídeo), para
    python lab/criaturas/acoes.py              escreve os JSON no mod a partir do assado
    python lab/criaturas/acoes.py --conferir   só confere: os JSON do mod iguais aos que sairiam; o assado da versão atual do trailer
    python -m pytest lab/criaturas -q -p no:cacheprovider
"""
import copy
import gzip
import json
import math
import os
import re
import subprocess
import sys
import time

AQUI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(AQUI))
from criaturas import corpo as CP  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

FORMATO = 1                    # o formato das ações (o doc 21); o LeitorDeAcoes do jogo confere
QPS = 24                       # os quadros por segundo do trailer
TOL_ROT = 0.5                  # graus: o erro máximo da interpolação contra o assado (o pedido)
TOL_POS = 0.05                 # px
PASTA_DAS_ACOES = os.path.join(CP.RAIZ, "mods", "criaturas", "src", "main", "resources", "assets", CP.MOD_ID, "acoes")
ASSADO = os.path.join(AQUI, "acoes_assadas.json.gz")
CRU = os.path.join(os.path.expanduser("~"), ".devilsden-build", "previas", "criaturas", "acoes_cru.json")
BLENDER = r"C:\Program Files\Blender Foundation\Blender 5.2\blender.exe"
APOIOS = ("a_e", "a_d", "b_e", "b_d", "pe_e", "pe_d")
_NUMEROS = re.compile(r"\[\s*(-?[\d.eE+-]+(?:\s*,\s*-?[\d.eE+-]+)*)\s*\]")


# ======================================================================================== as chaves de cada ação (o formato do trailer)
def _s(u, k=1.0, f=0.0):
    return math.sin(2 * math.pi * (k * u + f))


def _mistura(p, **mud):
    q = copy.deepcopy(p)
    q.update(copy.deepcopy(mud))
    return q


def plantada(tr, p):
    """A pose com os 6 apoios no chão, na casa do passo (o meio da passada): as mãos a 0,7 px e a -85°, os pés a 1,2 px."""
    q = copy.deepcopy(p)
    al, rot = dict(q.get("alvos", {})), dict(q.get("alvos_rot", {}))
    for k, (hx, hy) in tr.CASA.items():
        al[k] = (hx, hy, 1.2 if k.startswith("pe") else 0.7)
        rot[k] = (0.0, 0.0, 0.0) if k.startswith("pe") else (-85.0, 0.0, 0.0)
    q["alvos"], q["alvos_rot"] = al, rot
    return q


def _plantar_o_rastejar(tr, chaves):
    """Nas ações do trailer feitas do rastejar(0): o apoio que ficou como no rastejar(0) (no meio do passo, às vezes no ar) desce para a casa."""
    c = tr.p_rastejar(0.0)
    pl = plantada(tr, c)
    saida = []
    for f, p in chaves:
        q = copy.deepcopy(p)
        al, rot = dict(q.get("alvos", {})), dict(q.get("alvos_rot", {}))
        for k in APOIOS:
            if al.get(k) == c["alvos"][k]:
                al[k] = pl["alvos"][k]
            if rot.get(k, (0, 0, 0)) == c["alvos_rot"].get(k, (0, 0, 0)):
                rot[k] = pl["alvos_rot"][k]
        q["alvos"], q["alvos_rot"] = al, rot
        saida.append((f, q))
    return saida


def no_lugar(p, faixa=(-2.0, 3.0)):
    """A pose sem o avanço: o quadril fica na faixa de y (o recuo pequeno e o embalo ficam) e os alvos andam junto (os braços seguem
    alcançando o mesmo lugar em relação ao corpo). A entidade anda sozinha no jogo."""
    q = copy.deepcopy(p)
    x, y, z = q.get("quadril_loc", (0.0, 0.0, 0.0))
    dy = y - min(max(y, faixa[0]), faixa[1])
    if dy:
        q["quadril_loc"] = (x, y - dy, z)
        q["alvos"] = {k: (v[0], v[1] - dy, v[2]) for k, v in q.get("alvos", {}).items()}
    return q


def sem_giro_nem_quebra(p, base):
    """O contrato da V2: tira o giro de base da cabeça (o ry da pose de base) e a quebra do tronco_b (os três ângulos da pose de base). O que
    a ação mexe em cima disso fica (o tranco do aviso, o tremor)."""
    q = copy.deepcopy(p)
    rx, ry, rz = q.get("cabeca", (0.0, 0.0, 0.0))
    q["cabeca"] = (rx, ry - base["cabeca"][1], rz)
    q["tronco_b"] = tuple(a - b for a, b in zip(q.get("tronco_b", (0.0, 0.0, 0.0)), base["tronco_b"]))
    return q


def _base(tr):
    """O rastejar(0) com os apoios plantados: a pose de partida das ações novas."""
    return plantada(tr, tr.p_rastejar(0.0))


def _caida(tr):
    """O corpo desabado do atordoado: rente ao chão, os braços abertos, a cabeça caída de lado, a boca frouxa."""
    return _mistura(_base(tr), quadril_loc=(0.5, 2.0, -10.5), quadril=(4, -3, 10), tronco_a=(86, 4, 8), tronco_b=(46, 30, 34),
                    pescoco_a=(-18, -12, 0), pescoco_b=(14, 10, 26), cabeca=(34, 118, 46), mandibula=(34, 0, 0),
                    braco_c_d_1=(-15, 40, 0), braco_c_d_2=(-10, 0, 25), braco_c_d_3=(-20, 0, 0),
                    braco_c_e_1=(-10, -35, 0), braco_c_e_2=(-15, 0, -20), braco_c_e_3=(-25, 0, 0), broto_1=(0, -20, 30), broto_2=(0, -15, 20),
                    alvos={"a_e": (16, -21, 0.7), "a_d": (-14, -19, 0.7), "b_e": (20, -5, 0.7), "b_d": (-19, -7, 0.7),
                           "pe_e": (9, 8, 1.2), "pe_d": (-8, 7, 1.2)},
                    alvos_rot={"a_e": (-88, 0, 25), "a_d": (-88, 0, -20), "b_e": (-80, 0, 30), "b_d": (-82, 0, -30), "pe_e": (10, 0, 0),
                               "pe_d": (10, 0, 0)})


# o tremor do atordoado: (o quadro depois do cair, o sinal, a força) em passos de 2 e 3 quadros (irregular, como o recuo do trailer)
_TREMOR = [(0, 0, 0.0), (2, 1, 0.8), (5, -1, 1.0), (7, 1, 0.6), (9, -1, 0.9), (12, 1, 0.5), (14, -1, 1.0), (17, 1, 0.7), (19, -1, 0.4),
           (22, 1, 1.0), (24, -1, 0.8), (27, 1, 0.6), (29, -1, 1.0), (31, 1, 0.5), (34, -1, 0.7), (36, 0, 0.0)]


def acao_atordoado(tr):
    """O atordoado: desaba (q1 a q12, 0,46 s) e treme em laço (q12 a q48, 1,5 s; o fim igual ao começo do laço)."""
    b, cai = _base(tr), _caida(tr)
    meio = _mistura(cai, quadril_loc=(0.3, 1.2, -8.0), tronco_a=(80, 2, 4), pescoco_a=(-35, -10, 0), cabeca=(22, 110, 36), mandibula=(40, 0, 0))
    passou = _mistura(cai, quadril_loc=(0.6, 2.2, -11.4), cabeca=(38, 122, 52), mandibula=(30, 0, 0))
    chaves = [(1, b), (5, meio), (9, passou)]
    for dq, t, a in _TREMOR:
        q = 12 + dq
        al = dict(cai["alvos"])
        if dq in (14, 29):                       # um espasmo de uma mão de vez em quando
            k = "a_d" if dq == 14 else "b_e"
            al[k] = (al[k][0], al[k][1], al[k][2] + 1.8)
        chaves.append((q, _mistura(cai, quadril_loc=(0.5 + 0.3 * t * a, 2.0, -10.5), tronco_b=(46 + 3 * t * a, 30, 34 - 2 * t * a),
                                   cabeca=(34 + 3 * t * a, 118, 46 + 5 * t * a), mandibula=(34 + 4 * a, 0, 0),
                                   braco_c_d_2=(-10, 0, 25 + 12 * t * a), braco_c_e_2=(-15, 0, -20 - 10 * t * a), alvos=al)))
    return chaves


def acao_levantar(tr):
    """O levantar (1 s, o aviso de que ela volta): o tremor cresce (q1 a q11), as mãos firmam e o corpo se empurra (q14 a q19, passa do
    ponto) e chega ao rastejar(0) plantado no q25, igual ao começo do andar."""
    b, cai = _base(tr), _caida(tr)
    chaves = [(1, cai)]
    for i, q in enumerate((3, 5, 7, 9, 11)):
        t, a = (1 if i % 2 else -1), 1.0 + 0.6 * i
        chaves.append((q, _mistura(cai, quadril_loc=(0.5 + 0.3 * t * a, 2.0, -10.5), tronco_b=(46 + 3 * t * a, 30, 34 - 2 * t * a),
                                   cabeca=(34 + 3 * t * a, 118, 46 + 6 * t * a), mandibula=(34 + 4 * a, 0, 0))))
    firma = _mistura(b, quadril_loc=(0, 1.0, -8.5), tronco_a=(80, 2, 4), tronco_b=(42, 29, 28), pescoco_a=(-40, -10, 0), cabeca=(18, 108, 34),
                     mandibula=(30, 0, 0))
    sobe = _mistura(b, quadril_loc=(0, 0.0, -5.0), tronco_a=(70, 0, 0), pescoco_a=(-62, -8, 0), mandibula=(26, 0, 0))
    chaves += [(14, firma), (19, sobe), (25, b)]
    return chaves


def acao_grito(tr):
    """O grito (0,8 s): o pescoço sobe, a cabeça vai para trás contra o céu, a boca a ~62°, o corpo tenso e trêmulo; volta ao rastejar."""
    b = _base(tr)
    alto = _mistura(b, quadril_loc=(0, 1, -5), tronco_a=(62, 0, 0), tronco_b=(30, 26, 18), pescoco_a=(-82, -6, 0), pescoco_b=(-46, 4, 8),
                    cabeca=(-34, 100, 22), mandibula=(62, 0, 0), braco_c_d_1=(-80, 40, 0), braco_c_e_1=(-75, -35, 0), broto_1=(0, -50, 40))
    chaves = [(1, b), (5, alto)]
    for i, q in enumerate(range(7, 16, 2)):
        t = 1 if i % 2 else -1
        chaves.append((q, _mistura(alto, cabeca=(-34 + 3 * t, 100, 22 + 5 * t), mandibula=(64 + 3 * t, 0, 0), tronco_b=(30 + 2 * t, 26, 18),
                                   pescoco_b=(-46, 4, 8 + 3 * t))))
    chaves.append((20, b))
    return chaves


def acao_sem_efeito(tr):
    """O golpe sem efeito (0,33 s): um tranco curto para trás e a cabeça que sacode; quase nada."""
    b = _base(tr)
    tranco = _mistura(b, quadril_loc=(0.4, 1.5, -6.5), tronco_b=(42, 28, 30), pescoco_b=(-22, 6, 22), cabeca=(14, 100, 40), mandibula=(32, 0, 0))
    volta = _mistura(b, quadril_loc=(-0.2, -0.5, -5.8), tronco_b=(36, 28, 21), cabeca=(8, 100, 18))
    return [(1, b), (3, tranco), (6, volta), (9, b)]


def acao_roer(tr):
    """O roer (0,63 s, a cada evento do abrigo): a cabeça baixa no bloco da frente e 3 mordidas com o tranco da cabeça."""
    b = _base(tr)
    baixa = _mistura(b, quadril_loc=(0, -1, -7), tronco_a=(80, 0, 0), pescoco_a=(-22, -8, 0), pescoco_b=(-6, 6, 10), cabeca=(38, 100, 20),
                     mandibula=(10, 0, 0))
    chaves = [(1, b), (3, baixa)]
    for i, q in enumerate((5, 7, 9, 11, 13, 14)):
        aberta = i % 2 == 0
        chaves.append((q, _mistura(baixa, mandibula=(48 if aberta else 4, 0, 0), cabeca=(44 if aberta else 34, 100, 29 if aberta else 14),
                                   pescoco_b=(-2 if aberta else -8, 6, 10))))
    chaves.append((16, b))
    return chaves


def acao_bater(tr):
    """O bater (0,8 s, a porta e a parede): o braço da frente (a_e; o espelho usa o a_d) sobe alto, bate, volta um pouco e bate de novo."""
    b = _base(tr)
    al, rot = b["alvos"], b["alvos_rot"]
    erguido = _mistura(b, tronco_a=(64, -4, -6), tronco_b=(34, 26, 20), pescoco_a=(-48, -8, 0), quadril_loc=(0, 1.5, -5.5),
                       alvos=dict(al, a_e=(13, -24, 24)), alvos_rot=dict(rot, a_e=(-160, 0, 40)))
    golpe = _mistura(b, tronco_a=(78, 2, 4), quadril_loc=(0, -2, -6.5), mandibula=(36, 0, 0), alvos=dict(al, a_e=(10, -33, 7)),
                     alvos_rot=dict(rot, a_e=(-100, 0, 20)))
    rebote = _mistura(golpe, alvos=dict(al, a_e=(10.5, -31, 10)))
    return [(1, b), (7, erguido), (10, golpe), (12, rebote), (14, golpe), (20, b)]


def acao_debater(tr):
    """O debater da fuga do fogo (0,5 s, em laço, SOMADO ao rastejar): a cabeça, o pescoço, a boca e os braços da barriga."""
    b = _base(tr)
    chaves = []
    for q, a in ((1, 0.0), (3, 1.0), (5, -1.0), (7, 0.6), (9, -0.8), (11, 0.4), (13, 0.0)):
        chaves.append((q, _mistura(b, cabeca=(10 + 10 * a, 100, 25 + 30 * a), pescoco_b=(-28, 6, 12 - 14 * a), pescoco_a=(-55 + 8 * abs(a), -8 + 10 * a, 0),
                                   mandibula=(22 + 30 * abs(a), 0, 0), braco_c_d_1=(-50 + 30 * a, 30, 0), braco_c_e_1=(-45 - 30 * a, -25, 0))))
    return chaves


def acao_espera(tr):
    """A espera (3,17 s, laço): o rastejar parado e vivo: a respiração da bacia e do tronco, a cabeça que balança devagar, a boca que abre."""
    b = _base(tr)
    chaves = []
    for i in range(0, 77, 4):
        u = i / 76.0
        chaves.append((1 + i, _mistura(b, quadril_loc=(0, 0, -6 + 0.5 * _s(u)), tronco_a=(75 + 2 * _s(u, 1, 0.1), 0, 0),
                                       tronco_b=(38 + 1.5 * _s(u, 1, 0.2), 28, 24), pescoco_b=(-28 + 2 * _s(u, 1, 0.3), 6, 12),
                                       cabeca=(10, 100, 25 + 3 * _s(u, 2)), mandibula=(22 + 6 * max(0.0, _s(u, 1, 0.6)), 0, 0),
                                       braco_c_d_1=(-50 + 6 * _s(u, 2), 30, 0), braco_c_e_1=(-45 + 6 * _s(u, 2, 0.3), -25, 0),
                                       broto_1=(0, -30 + 6 * _s(u, 3), 15))))
    return chaves


def acao_espera_baixa(tr):
    """A espera baixa (4 s, laço): a espreita rente ao chão, a cabeça baixa varrendo de um lado ao outro (farejando)."""
    b = _base(tr)
    chaves = []
    for i in range(0, 97, 4):
        u = i / 96.0
        chaves.append((1 + i, _mistura(b, quadril_loc=(0, 1, -9 + 0.4 * _s(u, 2)), tronco_a=(82, 0, 0), tronco_b=(40, 28, 26),
                                       pescoco_a=(-24, -8 + 6 * _s(u, 1, 0.1), 0), pescoco_b=(-8, 6, 12 + 10 * _s(u, 1, 0.05)),
                                       cabeca=(32, 100, 25 + 22 * _s(u) + 6 * _s(u, 3, 0.2)), mandibula=(16 + 5 * _s(u, 2), 0, 0))))
    return chaves


def acao_de_pe(tr):
    """De pé (3,17 s, laço; a marca DE_PE): a pose erguida do trailer com a respiração e os braços pendurados balançando pouco."""
    p = tr.p_de_pe()
    chaves = []
    for i in range(0, 77, 4):
        u = i / 76.0
        al = {k: (v[0] + (0.8 * _s(u, 1, 0.1 * j) if not k.startswith("pe") else 0.0), v[1], v[2]) for j, (k, v) in enumerate(p["alvos"].items())}
        chaves.append((1 + i, _mistura(p, quadril_loc=(0, 0, 0.6 * _s(u)), tronco_a=(12 + 2 * _s(u, 1, 0.15), -10, 0),
                                       pescoco_b=(10 + 3 * _s(u, 1, 0.3), -25, 20), cabeca=(0, 150, 10 + 4 * _s(u, 2)),
                                       mandibula=(35 + 6 * _s(u, 1, 0.5), 0, 0), alvos=al)))
    return chaves


# ======================================================================================== o registro das ações
class Acao:
    """Uma ação: as chaves (o formato do trailer) e o que o jogo precisa saber dela (o JSON)."""

    def __init__(self, nome, chaves, base, gatilhos, laco=False, de=None, ate=None, entra=0.12, sai=0.2, cabeca="acao", apoios=False,
                 espelhavel=False, camada="corpo", sem_ik=False, inverter_para=None, ik_alvos=False, tremor=None):
        self.nome, self.chaves, self.base, self.gatilhos = nome, chaves, base, gatilhos
        self.laco, self.de, self.ate = laco, de, ate
        self.entra, self.sai, self.cabeca, self.apoios, self.espelhavel, self.camada = entra, sai, cabeca, apoios, espelhavel, camada
        self.sem_ik = sem_ik                 # só os ossos de FK no JSON (os de IK ficam com o IK do jogo)
        self.tremor = tremor                 # (de, ate) em s: a parte do tremor, que o jogo escala pela semente (× 0,7 a 1,3 em volta da média;
                                             # o conserto da revisão independente, 21/11/2026)
        self.ik_alvos = ik_alvos             # as cadeias pelo IK do JOGO até os alvos assados (sem a rotação assada delas: o IK do Blender
                                             # sem polo virava a dobra nas chaves novas; o IK do jogo tem o polo)
        self.inverter_para = inverter_para   # (nome, duração): a ação ao contrário, comprimida (o enterrar)


def acoes(tr=None):
    """As ações da V3, na ordem da lista (lista-v3.md, a tabela 3). As chaves já plantadas, no lugar e sem o giro nem a quebra."""
    tr = tr or CP.trailer()
    rast = tr.p_rastejar(0.0)
    de_pe = tr.p_de_pe()

    def prep(chaves, base=rast, lugar=False, plantar=True):
        if plantar:
            chaves = _plantar_o_rastejar(tr, chaves)
        if lugar:
            chaves = [(f, no_lugar(p)) for f, p in chaves]
        return [(f, sem_giro_nem_quebra(p, base)) for f, p in chaves]

    andar = [(1 + i, tr.p_rastejar(i / tr.VOLTA)) for i in range(0, tr.VOLTA + 1, 2)]
    return [
        Acao("rastejar", prep(andar, plantar=False), rast, ["andar"], laco=True, entra=0.25, sai=0.25, cabeca="jogador", apoios=True, sem_ik=True,
             espelhavel=True),
        Acao("espera", prep(acao_espera(tr), plantar=False), rast, ["espera"], laco=True, entra=0.25, sai=0.25, cabeca="jogador", apoios=True,
             sem_ik=True, espelhavel=True),
        Acao("espera_baixa", prep(acao_espera_baixa(tr), plantar=False), rast, ["espera"], laco=True, entra=0.3, sai=0.25, cabeca="jogador",
             apoios=True, sem_ik=True, espelhavel=True),
        # o de pé, o sair da terra e o enterrar espelham (o LADO da criatura: toda ação sai da base e volta a ela do mesmo lado; a 2ª onda, o N12)
        Acao("de_pe", prep(acao_de_pe(tr), base=de_pe, plantar=False), de_pe, ["marca:DE_PE"], laco=True, entra=0.3, sai=0.3, cabeca="jogador",
             espelhavel=True),
        Acao("sair_da_terra", prep(tr._acao_terra()), rast, ["fase:EMERGINDO"], entra=0.0, sai=0.2,
             espelhavel=True, inverter_para=("enterrar", 2.0)),
        Acao("aviso", prep(tr._acao_cabeca()), rast, ["evento:102"], entra=0.08, sai=0.2, espelhavel=True),
        Acao("bote", prep(tr._acao_bote(), lugar=True), rast, ["evento:100"], entra=0.06, sai=0.2, espelhavel=True),
        Acao("recuo", prep(tr._acao_recuo(), lugar=True), rast, ["evento:104", "marca:RECUANDO"], de=7 / QPS, ate=35 / QPS, entra=0.08, sai=0.25,
             espelhavel=True, ik_alvos=True, tremor=(7 / QPS, 35 / QPS)),
        Acao("atordoado", prep(acao_atordoado(tr), plantar=False), rast, ["fase:ATORDOADA"], de=11 / QPS, ate=47 / QPS, entra=0.08, sai=0.15,
             espelhavel=True, ik_alvos=True, tremor=(11 / QPS, 47 / QPS)),
        Acao("levantar", prep(acao_levantar(tr), plantar=False), rast, ["fase:LEVANTANDO", "evento:103"], entra=0.1, sai=0.15, espelhavel=True, ik_alvos=True,
             tremor=(0.0, 11 / QPS)),
        Acao("grito", prep(acao_grito(tr), plantar=False), rast, ["evento:101", "evento:108"], entra=0.1, sai=0.2, espelhavel=True, ik_alvos=True),
        Acao("sem_efeito", prep(acao_sem_efeito(tr), plantar=False), rast, ["evento:105"], entra=0.04, sai=0.12, cabeca="jogador", apoios=True,
             espelhavel=True, sem_ik=True),
        Acao("roer", prep(acao_roer(tr), plantar=False), rast, ["evento:106"], entra=0.1, sai=0.15, espelhavel=True, ik_alvos=True),
        Acao("bater", prep(acao_bater(tr), plantar=False), rast, ["evento:107"], entra=0.1, sai=0.2, espelhavel=True, ik_alvos=True),
        Acao("debater", prep(acao_debater(tr), plantar=False), rast, ["fase:FUGINDO"], laco=True, entra=0.15, sai=0.2, cabeca="acao", apoios=True,
             espelhavel=True, camada="soma", sem_ik=True),
    ]


# ======================================================================================== dentro do Blender (o assado)
def _assar_no_blender(saida):
    """Roda DENTRO do Blender (blender -b --factory-startup -P este arquivo -- assar SAIDA): monta a criatura pelo criatura.py (lido como
    dado), grava as chaves de cada ação (o pose() do trailer, a interpolação do Blender) e lê, quadro a quadro, cada osso como o Blender o
    resolve (o IK das cadeias e as mãos e os pés que copiam o alvo)."""
    import bpy
    tr = CP.trailer()
    for ob in list(bpy.data.objects):
        bpy.data.objects.remove(ob, do_unlink=True)
    arm = tr.criar()
    assert all(abs(arm.matrix_world[i][j] - (1.0 if i == j else 0.0)) < 1e-9 for i in range(4) for j in range(4))
    PX = tr.PX
    sc = bpy.context.scene

    def m3(m):
        return [[round(m[i][j], 7) for j in range(3)] for i in range(3)]

    def ponto(v):
        return [round(c / PX, 5) for c in v]

    lista = acoes(tr)
    arm.animation_data_create()
    for a in lista:
        act = bpy.data.actions.new("v3_" + a.nome)
        act.use_fake_user = True
        arm.animation_data.action = act
        for f, p in a.chaves:
            tr.pose(arm, p, f)
    arm.animation_data.action = None
    dado = {"fonte": "lab/video/criatura.py", "sha256": tr.SHA256, "blender": bpy.app.version_string, "px_m": PX,
            "assado_em": time.strftime("%d/%m/%Y %H:%M"),
            "repouso": {b.name: {"cabeca": ponto(b.head_local), "matriz": m3(b.matrix_local.to_3x3())} for b in arm.data.bones},
            "acoes": {}}
    for a in lista:
        tr.usar_acao(arm, "v3_" + a.nome)
        f0, f1 = a.chaves[0][0], a.chaves[-1][0]
        quadros = []
        for f in range(f0, f1 + 1):
            sc.frame_set(f)
            dg = bpy.context.evaluated_depsgraph_get()
            ev = arm.evaluated_get(dg)
            quadros.append({pb.name: [ponto(pb.head), m3(pb.matrix.to_3x3())] for pb in ev.pose.bones})
        dado["acoes"][a.nome] = {"q0": f0, "q1": f1, "quadros": quadros}
        print("ASSADA", a.nome, f1 - f0 + 1, "quadros", flush=True)
    arm.animation_data.action = None
    os.makedirs(os.path.dirname(saida), exist_ok=True)
    with open(saida, "w", encoding="utf-8") as fh:
        json.dump(dado, fh, separators=(",", ":"))
    print("SALVO", saida, flush=True)


def blender_aberto():
    """Os blender.exe que estão rodando (o tasklist): o render da sessão de vídeo; com um aberto, o assado espera."""
    r = subprocess.run(["tasklist", "/FI", "IMAGENAME eq blender.exe", "/FO", "CSV", "/NH"], capture_output=True, text=True,
                       encoding="utf-8", errors="replace")
    return [l for l in r.stdout.splitlines() if l.lower().startswith('"blender.exe"')]


def assar(forcar=False):
    abertos = blender_aberto()
    if abertos and not forcar:
        print("  *** há um blender.exe aberto (a sessão de vídeo?): o assado espera. Rode de novo depois, ou --forcar.")
        return 1
    t0 = time.time()
    r = subprocess.run([BLENDER, "-b", "--factory-startup", "-P", os.path.abspath(__file__), "--", "assar", CRU],
                       capture_output=True, text=True, encoding="utf-8", errors="replace")
    linhas = (r.stdout + r.stderr).splitlines()
    print("\n".join(l for l in linhas if any(k in l for k in ("ASSADA", "SALVO", "Error", "rror", "Traceback", "line "))))
    print(f"  o Blender levou {time.time() - t0:.0f} s (o código {r.returncode})")
    if r.returncode != 0 or not os.path.exists(CRU):
        return 1
    with open(CRU, encoding="utf-8") as fh:
        cru = json.load(fh)
    conv = converter(cru)
    with gzip.open(ASSADO, "wt", encoding="utf-8") as fh:
        json.dump(conv, fh, separators=(",", ":"))
    print(f"  o assado convertido: {ASSADO} ({os.path.getsize(ASSADO) // 1024} KB)")
    return 0


# ======================================================================================== a conversão (os números do jogo de cada quadro)
def _zyx_perto(R, antes):
    """Os ângulos Z, Y, X (graus) de R mais perto de 'antes': as duas soluções (x, y, z) e (x+180, 180-y, z+180), cada uma com os 360°."""
    x, y, z = (math.degrees(a) for a in CP.zyx_de(R))
    cands = [(x, y, z), (x + 180.0, 180.0 - y, z + 180.0)]
    if antes is None:
        return cands[0]
    melhor, dist = None, None
    for c in cands:
        c = tuple(v + 360.0 * round((a - v) / 360.0) for v, a in zip(c, antes))
        d = sum((v - a) ** 2 for v, a in zip(c, antes))
        if dist is None or d < dist:
            melhor, dist = c, d
    return melhor


def converter(cru, tr=None):
    """O cru do Blender nos números do jogo: por ação, por quadro, a rotação local de cada osso (Z, Y, X em graus, desenrolada), a posição do
    osso que sai da corrente rígida do pai (o quadril; a entrada do posVec) e os alvos dos apoios no espaço da raiz do jogo."""
    import numpy as np
    tr = tr or CP.trailer()
    ossos = CP.ossos_do_trailer(tr)
    rep = cru["repouso"]
    rep_inv = {n: np.linalg.inv(np.array(rep[n]["matriz"])) for n, _p, _c in ossos}
    saida = {"fonte": cru["fonte"], "sha256": cru["sha256"], "blender": cru["blender"], "assado_em": cru["assado_em"], "acoes": {}}
    for nome, a in cru["acoes"].items():
        rot = {n: [] for n, _p, _c in ossos}
        pos = {n: [] for n, _p, _c in ossos}
        alvos = {k: [] for k in APOIOS}
        antes = {n: None for n, _p, _c in ossos}
        for q in a["quadros"]:
            delta = {n: np.array(q[n][1]) @ rep_inv[n] for n, _p, _c in ossos}
            for n, pai, _c in ossos:
                Dp = delta[pai] if pai else np.eye(3)
                L = np.linalg.inv(Dp) @ delta[n]
                r = _zyx_perto(CP.C @ L @ CP.C.T, antes[n])
                antes[n] = r
                rot[n].append([round(v, 4) for v in r])
                cab = np.array(q[n][0])
                if pai:
                    esperada = np.array(q[pai][0]) + Dp @ (np.array(rep[n]["cabeca"]) - np.array(rep[pai]["cabeca"]))
                else:
                    esperada = np.array(rep[n]["cabeca"])
                d = np.linalg.inv(Dp) @ (cab - esperada)
                pos[n].append([round(v, 5) for v in CP.posicao_do_jogo(tuple(d))])
            for k in APOIOS:
                x, y, z = q["alvo_" + k][0]
                alvos[k].append([round(x, 4), round(-z, 4), round(y, 4)])
        saida["acoes"][nome] = {"q0": a["q0"], "q1": a["q1"], "rotacao": rot, "posicao": pos, "alvos": alvos}
    return saida


def ler_assado(caminho=ASSADO):
    with gzip.open(caminho, "rt", encoding="utf-8") as fh:
        return json.load(fh)


# ======================================================================================== o espelho do KeyframeAnimations e o corte
def catmullrom(f, a, b, c, d):
    """Mth.catmullrom (Mth.java:504-506)."""
    return 0.5 * (2.0 * b + (c - a) * f + (2.0 * a - 5.0 * b + 4.0 * c - d) * f * f + (3.0 * b - a - 3.0 * c + d) * f * f * f)


def avaliar(chaves, g):
    """O valor de um canal no tempo g (s), como o KeyframeAnimations.animate faz (o binarySearch, o i e o j, a fração presa, a CATMULLROM do
    quadro-chave de chegada, com as pontas presas). chaves: [(t, (x, y, z)), ...] em ordem."""
    n = len(chaves)
    lo, hi = 0, n
    while lo < hi:                                # o 1º índice com g <= t (o Mth.binarySearch)
        m = (lo + hi) // 2
        if g <= chaves[m][0]:
            hi = m
        else:
            lo = m + 1
    i = max(0, lo - 1)
    j = min(n - 1, i + 1)
    h = g - chaves[i][0]
    k = min(1.0, max(0.0, h / (chaves[j][0] - chaves[i][0]))) if j != i else 0.0
    p0, p1, p2, p3 = chaves[max(0, i - 1)][1], chaves[i][1], chaves[j][1], chaves[min(n - 1, j + 1)][1]
    return tuple(catmullrom(k, p0[e], p1[e], p2[e], p3[e]) for e in range(3))


def cortar(valores, tol, qps=QPS, t0=0.0, fixos=()):
    """Os quadros-chave que ficam: o 1º e o último, os fixos (as pontas da parte em laço: a volta fecha no quadro exato, sem o erro do
    corte) e, um a um, o quadro de maior erro enquanto ele passar de tol (o erro de cada componente contra o valor assado em cada quadro).
    Devolve [(t, (x, y, z))]."""
    n = len(valores)
    ts = [t0 + i / qps for i in range(n)]
    ficam = {0, n - 1} | {i for i in fixos if 0 <= i < n}
    while True:
        chaves = [(ts[i], tuple(valores[i])) for i in sorted(ficam)]
        pior, onde = 0.0, None
        for i in range(n):
            if i in ficam:
                continue
            v = avaliar(chaves, ts[i])
            e = max(abs(a - b) for a, b in zip(v, valores[i]))
            if e > pior:
                pior, onde = e, i
        if onde is None or pior <= tol:
            return chaves
        ficam.add(onde)


def laco_fechado(valores, i0, i1):
    """A PARTE EM LAÇO QUE FECHA NAS PONTAS (o pedido do integrador, 21/11/2026): tira de um alvo a deriva da parte em laço (a reta do quadro
    i0 ao i1), para o fim ser igual ao começo. No recuo, as mãos e os pés andavam 6 px em relação à raiz no laço (o corpo que se afastava
    das mãos plantadas, uma vez só no trailer); no jogo o laço volta, e eles pulavam 6 px na volta e outra vez quando a marca acabava depois
    de uma volta (o tempo vai ao fim da ação). No jogo a entidade foge sozinha na velocidade da caça: as mãos não ficavam plantadas de todo
    jeito. Os quadros depois do laço seguem com a mesma diferença (nada pula). Só os alvos: a rotação desenrolada de um osso pode fechar num
    Euler equivalente (o test_as_pontas_das_acoes_novas), e a reta a desfaria; os ossos do recuo e do atordoado já fecham no assado."""
    if i0 is None or not 0 <= i0 < i1 < len(valores):
        return valores
    d = [b - a for a, b in zip(valores[i0], valores[i1])]
    saida = [list(v) for v in valores[:i0]]
    for i in range(i0, len(valores)):
        u = min(1.0, (i - i0) / (i1 - i0))
        saida.append([x - dx * u for x, dx in zip(valores[i], d)])
    return saida


def _mexe(valores, zero, tol):
    return any(max(abs(a - b) for a, b in zip(v, zero)) > tol for v in valores)


# ======================================================================================== os JSON
def _r(v, n):
    v = round(float(v), n)
    return 0.0 if v == 0 else v


def json_da_acao(a, assada, tr):
    """O JSON de uma ação (o formato 1, o doc 21) a partir do assado convertido."""
    n = assada["q1"] - assada["q0"] + 1
    ik = CP.ossos_de_ik(tr)
    ossos = {}
    base_rot = base_pos = None
    if a.camada == "soma":                     # a camada somada: a diferença para a pose de base (o 1º quadro)
        base_rot = {o: v[0] for o, v in assada["rotacao"].items()}
        base_pos = {o: v[0] for o, v in assada["posicao"].items()}
    # a parte em laço (o recuo, o atordoado): as pontas são quadros-chave e os alvos fecham nelas (laco_fechado: a volta não pula)
    i0 = i1 = None
    if a.de is not None and not a.laco:
        i0, i1 = int(round(a.de * QPS)), int(round(a.ate * QPS))
    fixos = () if i0 is None else (i0, i1)
    for o, _p, _c in CP.ossos_do_trailer(tr):
        if o == "raiz" or ((a.sem_ik or a.ik_alvos) and o in ik):
            continue
        canais = {}
        rot = assada["rotacao"][o]
        pos = assada["posicao"][o]
        if base_rot is not None:
            rot = [[x - y for x, y in zip(v, base_rot[o])] for v in rot]
            pos = [[x - y for x, y in zip(v, base_pos[o])] for v in pos]
        if _mexe(rot, (0.0, 0.0, 0.0), 1e-3):
            canais["rotacao"] = [[_r(t, 5)] + [_r(x, 3) for x in v] for t, v in cortar(rot, TOL_ROT, fixos=fixos)]
        if _mexe(pos, (0.0, 0.0, 0.0), 1e-4):
            canais["posicao"] = [[_r(t, 5)] + [_r(x, 4) for x in v] for t, v in cortar(pos, TOL_POS, fixos=fixos)]
        if canais:
            ossos[o] = canais
    alvos = {}
    if not a.sem_ik or a.ik_alvos:
        for k in APOIOS:
            alvos[k] = [[_r(t, 5)] + [_r(x, 3) for x in v]
                        for t, v in cortar(laco_fechado(assada["alvos"][k], i0, i1), TOL_POS * 4, fixos=fixos)]
    duracao = (n - 1) / QPS
    laco = True if a.laco else ({"de": _r(a.de, 5), "ate": _r(a.ate, 5)} if a.de is not None else False)
    dado = {
        "devilsden": {"formato": FORMATO, "acao": a.nome, "fonte": "lab/video/criatura.py", "sha256": tr.SHA256, "gerador": "lab/criaturas/acoes.py"},
        "duracao": _r(duracao, 5), "laco": laco, "qps": QPS, "interpolacao": "catmullrom", "gatilhos": a.gatilhos,
        "mistura": {"entra": a.entra, "sai": a.sai}, "cabeca": a.cabeca, "apoios": a.apoios, "ik": "alvos" if a.ik_alvos else "assado",
        "espelhavel": a.espelhavel, "camada": a.camada,
        "ossos": ossos, "alvos": alvos,
    }
    if a.tremor is not None:
        dado["tremor"] = {"de": _r(a.tremor[0], 5), "ate": _r(a.tremor[1], 5)}
    return dado


def invertida(assada, duracao):
    """A ação ao contrário, comprimida (ou esticada) para a duração dada: os quadros do assado lidos de trás para a frente e reamostrados
    a 24 por segundo (o enterrar é o sair da terra ao contrário)."""
    n = assada["q1"] - assada["q0"] + 1
    m = int(round(duracao * QPS)) + 1

    def reamostra(lista):
        saida = []
        for j in range(m):
            x = (n - 1) * (1.0 - j / (m - 1))
            i0 = min(n - 2, int(math.floor(x)))
            f = x - i0
            saida.append([a + (b - a) * f for a, b in zip(lista[i0], lista[i0 + 1])])
        return saida

    return {"q0": 1, "q1": m, "rotacao": {o: reamostra(v) for o, v in assada["rotacao"].items()},
            "posicao": {o: reamostra(v) for o, v in assada["posicao"].items()}, "alvos": {k: reamostra(v) for k, v in assada["alvos"].items()}}


def gerar(assado=None, tr=None):
    """{nome do arquivo: o JSON} de todas as ações."""
    tr = tr or CP.trailer()
    assado = assado or ler_assado()
    saida = {}
    for a in acoes(tr):
        assada = assado["acoes"][a.nome]
        saida[a.nome] = json_da_acao(a, assada, tr)
        if a.inverter_para:
            nome, dur = a.inverter_para
            b = Acao(nome, a.chaves, a.base, ["fase:ENTERRANDO", "fase:SUMIDA"], entra=0.12, sai=0.0, cabeca="acao", espelhavel=a.espelhavel)
            saida[nome] = json_da_acao(b, invertida(assada, dur), tr)
    return saida


def texto_json(dado):
    """O JSON com o recuo de 1 e cada lista só de números numa linha (o jeito do gera_criatura: a diferença do Git legível)."""
    txt = json.dumps(dado, ensure_ascii=False, indent=1)
    return _NUMEROS.sub(lambda m: "[" + ", ".join(p.strip() for p in m.group(1).split(",")) + "]", txt) + "\n"


def escrever(destino=PASTA_DAS_ACOES):
    tr = CP.trailer()
    assado = ler_assado()
    if assado["sha256"] != tr.SHA256:
        print("  *** o assado é de outra versão do criatura.py: rode --assar (com o sim do dono, se a sessão de vídeo mudou o trailer)")
        return 1
    os.makedirs(destino, exist_ok=True)
    total = 0
    for nome, dado in gerar(assado, tr).items():
        txt = texto_json(dado)
        with open(os.path.join(destino, nome + ".json"), "w", encoding="utf-8", newline="\n") as fh:
            fh.write(txt)
        chaves = sum(len(c) for o in dado["ossos"].values() for c in o.values()) + sum(len(c) for c in dado["alvos"].values())
        total += len(txt.encode("utf-8"))
        print(f"  {nome:14s} {dado['duracao']:5.2f} s  {len(dado['ossos']):2d} ossos  {chaves:4d} quadros-chave  {len(txt.encode('utf-8')) / 1024:5.1f} KB")
    print(f"  {total / 1024:.1f} KB ao todo, em {destino}")
    return 0


def conferir():
    tr = CP.trailer()
    assado = ler_assado()
    erros = []
    if assado["sha256"] != tr.SHA256:
        erros.append("o assado é de outra versão do criatura.py")
    for nome, dado in gerar(assado, tr).items():
        cam = os.path.join(PASTA_DAS_ACOES, nome + ".json")
        if not os.path.exists(cam):
            erros.append(f"falta {cam}")
            continue
        with open(cam, encoding="utf-8") as fh:
            if fh.read() != texto_json(dado):
                erros.append(f"{nome}.json não está em dia (rode python lab/criaturas/acoes.py)")
    for e in erros:
        print("  ***", e)
    print("  as ações estão em dia" if not erros else f"  {len(erros)} problema(s)")
    return 1 if erros else 0


def principal(args):
    if args[:1] == ["--assar"]:
        return assar("--forcar" in args)
    if args[:1] == ["--conferir"]:
        return conferir()
    return escrever()


if __name__ == "__main__":
    if "--" in sys.argv:
        resto = sys.argv[sys.argv.index("--") + 1:]
        if resto[:1] == ["assar"]:
            _assar_no_blender(resto[1])
            sys.exit(0)
    sys.exit(principal(sys.argv[1:]))
