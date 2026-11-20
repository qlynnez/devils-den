# -*- coding: utf-8 -*-
"""O CORPO DA CRIATURA no jogo (a frente V1, o pacote 1, 19/11/2026): a conversão do corpo do Trailer 3 para a biblioteca de peças.

O corpo de partida é o do Trailer 3, que o dono aprovou (a folha das poses, trailer-03/conferencia/criatura_folha.png): o
lab/video/criatura.py, da sessão "Conteúdo e Divulgação", que este módulo SÓ LÊ (o texto executado num módulo à parte: sem o bpy e sem
gravar o .pyc em lab/video/). Daqui saem a árvore que o jogo monta (a biblioteca em .bbmodel que o lab/gera_criatura.py escreve e a
BibliotecaDePecas do pacote 2 lê) e a conta do jogo em Python (o espelho do leitor e do ModelPart), que os testes e a prévia usam.

*** AS CONVENÇÕES (o jogo depende delas; o doc 21, "O formato da biblioteca") ***

- O trailer (o Blender): x para a ESQUERDA da criatura, y para trás, z para cima, os pés na origem, em pixels do corpo (PX = 0,9375/16 m,
  o pixel do jogador). A rotação de uma pose vem nos eixos do corpo, em Euler YXZ (criatura.py, o _q).
- O .bbmodel (o Blockbench, como o Carros): X para a DIREITA da criatura, Y para cima, Z para trás (a frente em -Z, o norte), o chão em
  Y = 0. Do trailer: X = -x, Y = z, Z = y. As posições são absolutas, como o Blockbench guarda.
- O modelo do jogo (o ModelPart): X para a esquerda, Y para BAIXO, Z para trás, o chão em Y = 24. O leitor troca o X e o Y de sinal (o
  ModeloDoCarro.grupo) e põe a raiz em Y = 24 - y. Do trailer direto: X = x, Y = 24 - z, Z = y (o levantamento da criatura, 4).
- O jogo gira cada parte por Rz·Ry·Rx em volta do pivô, em relação ao pai (ModelPart.translateAndRotate: Quaternionf.rotationZYX).
  A rotação do trailer passa por MATRIZ (C·R·Cᵀ e a decomposição em Z, Y, X), nunca copiando os ângulos.
- As formas A, B e C e as poses vão no .bbmodel como "animações" de um quadro (no tempo 0), com os valores na entrada do
  KeyframeAnimations do jogo: a rotação em graus (o degreeVec, somada ao xRot, yRot e zRot), a posição pelo posVec (o Y trocado de sinal)
  e a escala pelo scaleVec. A escala 0 é o "não existe": no jogo vira visible = false, nunca o PoseStack.scale(0).
"""
import hashlib
import json
import math
import os
import re
import types
import uuid

import numpy as np

AQUI = os.path.dirname(os.path.abspath(__file__))
LAB = os.path.dirname(AQUI)
RAIZ = os.path.dirname(LAB)
TRAILER = os.path.join(LAB, "video", "criatura.py")
ASSADO = os.path.join(AQUI, "corpo_assado.json")      # as poses assadas no Blender (python lab/gera_criatura.py --assar)
MOD_ID = "devilsden_criaturas"
BIBLIOTECA = os.path.join(RAIZ, "mods", "criaturas", "src", "main", "resources", "assets", MOD_ID, "models", "criatura")
NOME_DO_CORPO = "corpo_trailer"
ARQUIVO_DO_CORPO = os.path.join(BIBLIOTECA, NOME_DO_CORPO + ".bbmodel")

FORMATO = 1                     # a versão do formato da biblioteca (o doc 21); o leitor do pacote 2 confere
FORMAS = ("a", "b", "c")
POSES = ("de_pe", "rastejar", "rastejar_meio", "teto")      # as do criatura.py (POSES), na mesma ordem
# os nomes das animações de um quadro no .bbmodel: o contrato com o pacote 2, a V2 e a V3 (o doc 21, 2.4)
ANIMACOES_DAS_FORMAS = ("forma_a", "forma_b", "forma_c")
ANIMACOES_DAS_POSES = ("pose_de_pe", "pose_rastejar", "pose_rastejar_meio", "pose_teto")
assert ANIMACOES_DAS_FORMAS == tuple("forma_" + f for f in FORMAS) and ANIMACOES_DAS_POSES == tuple("pose_" + p for p in POSES)
LADO_UV = 128                   # a textura da pele (o pacote 2: 4 a 8 de 128 x 128 por código)
CHAO = 24.0                     # o Y do chão no modelo do jogo
ESCALA = 0.9375                 # o desenho do jogador (PlayerRenderer.java:153-155) e o da criatura (o DesenhistaDaCriatura, o pacote 2)
DESCE = 1.501                   # LivingEntityRenderer.java:100 (o translate depois do scale(-1, -1, 1))
NS = uuid.uuid5(uuid.NAMESPACE_URL, "devilsden/criaturas/" + NOME_DO_CORPO)

# do trailer (x, y, z) para o modelo do jogo (X, Y, Z) = (x, -z, y), sem o 24 do chão: a troca de eixos, uma rotação própria (det +1)
C = np.array([[1.0, 0.0, 0.0], [0.0, 0.0, -1.0], [0.0, 1.0, 0.0]])


# ======================================================================================== o trailer, lido como dado
_CACHE = {}


def trailer(caminho=TRAILER):
    """O lab/video/criatura.py como DADO: o texto executado num módulo à parte (sem o bpy; nada é gravado em lab/video/). O módulo ganha o
    SHA256 do texto (com o fim de linha em LF: o checkout com CRLF dá o mesmo), para o assado e a biblioteca dizerem de qual versão do
    trailer saíram."""
    if caminho not in _CACHE:
        with open(caminho, "rb") as fh:
            bruto = fh.read().replace(b"\r\n", b"\n")
        mod = types.ModuleType("criatura_do_trailer")
        mod.__file__ = caminho
        exec(compile(bruto, caminho, "exec"), mod.__dict__)
        mod.SHA256 = hashlib.sha256(bruto).hexdigest()
        _CACHE[caminho] = mod
    return _CACHE[caminho]


def _mesma(c1, c2, tol=1e-9):
    return c1 is not None and c2 is not None and all(abs(p - q) <= tol for p, q in zip(c1, c2))


class Bloco:
    """Um bloco do trailer: o índice na lista do criatura.py (o _blocos, de 0 a 148), o osso e a caixa (x0, y0, z0, x1, y1, z1) em cada forma
    (None = o bloco não existe naquela forma)."""

    def __init__(self, indice, osso, formas):
        self.indice, self.osso, self.formas = indice, osso, tuple(formas)

    @property
    def fixo(self):
        a, b, c = self.formas
        return _mesma(a, b) and _mesma(a, c)

    @property
    def some(self):
        return any(f is None for f in self.formas)

    @property
    def referencia(self):
        """A caixa de referência: a da 1ª forma em que o bloco existe (a mesma escolha do criatura.py, o _malha)."""
        return next(f for f in self.formas if f is not None)


def ossos_do_trailer(tr=None):
    """Os 44 ossos que o jogo monta: os 50 do criatura.py menos os 6 alvos do IK, que só existem no Blender. (nome, pai, cabeça em px)."""
    tr = tr or trailer()
    return [(n, p, tuple(float(v) for v in cab)) for n, p, cab, _cauda in tr._ossos_todos() if not n.startswith("alvo_")]


def ossos_de_ik(tr=None):
    """Os ossos que o IK do Blender põe (as cadeias dos 4 braços grandes e das 2 pernas) e os que copiam a rotação do alvo (as mãos e os
    pés): a pose deles só sai do assado. Os outros são de FK: a pose sai da conta (rotacao_do_jogo)."""
    tr = tr or trailer()
    ik = set()
    for n in tr.IK:
        ik |= {f"braco_{n}_{k}" for k in range(1, 5)} | {f"mao_{n}"}
    for lado in tr.PERNAS:
        ik |= {f"coxa_{lado}", f"canela_{lado}", f"pe_{lado}"}
    return ik


def blocos_do_trailer(tr=None):
    tr = tr or trailer()
    saida = []
    for i, b in enumerate(tr._blocos()):
        if len(b) != 4:
            raise ValueError(f"o bloco {i} do trailer tem a transformação T (só a mão do close tem): a conversão do corpo não a conhece")
        saida.append(Bloco(i, b[0], b[1:]))
    return saida


def bracos_de_forma(tr, blocos):
    """Os braços que, inteiros, só existem em algumas formas (no trailer, o 6º: o c_e, só na B e na C): todos os blocos dos ossos dele com o
    mesmo padrão de existência e iguais nas formas em que existem. Viram o estado do osso do ombro (braco_<encaixe>_1): o braço some e
    cresce do ombro de uma vez, e o visible desse osso esconde a cadeia inteira. {osso do ombro: (existe na A, na B, na C)}."""
    res = {}
    for nome, _pai, _ombro, juntas, *_resto in tr.BRACOS:
        ossos = {f"braco_{nome}_{k + 1}" for k in range(len(juntas))} | {f"mao_{nome}"}
        bs = [b for b in blocos if b.osso in ossos]
        padroes = {tuple(f is not None for f in b.formas) for b in bs}
        if len(padroes) != 1:
            continue
        pad = padroes.pop()
        if all(pad) or not any(pad):
            continue
        if all(all(_mesma(b.referencia, f) for f in b.formas if f is not None) for b in bs):
            res[f"braco_{nome}_1"] = (pad, ossos)
    return res


# ======================================================================================== a árvore do corpo
def ilha_da_uv(caixa):
    """A pegada da UV de caixa do jogo (ModelPart.Cube): 2(d + w) de largura e d + h de altura, com w = o tamanho em X do modelo (o x do
    trailer), h = em Y (o z) e d = em Z (o y)."""
    x0, y0, z0, x1, y1, z1 = caixa
    w, h, d = x1 - x0, z1 - z0, y1 - y0
    return 2.0 * (d + w), d + h


class Cubo:
    """Um cubo de uma parte: o índice do bloco no trailer, a caixa no trailer (px, absoluta), a ilha da UV reservada (largura, altura; nos
    caroços, a maior entre as formas) e o uv_offset (u, v) depois do empacotamento."""

    def __init__(self, bloco, caixa, ilha):
        self.bloco, self.caixa, self.ilha, self.uv = bloco, tuple(caixa), ilha, None


class Parte:
    """Uma parte da árvore (um grupo do .bbmodel; um ModelPart no jogo): um OSSO do trailer, com os blocos fixos dele, ou um CAROÇO (um bloco
    que muda com a forma, sozinho numa parte com o pivô no meio da caixa de referência). Os estados: {forma: None (não existe) ou (a escala
    (kx, ky, kz) e o deslocamento (dx, dy, dz), nos eixos e em px do trailer)}; None nas partes que não mudam."""

    def __init__(self, nome, pai, pivo, tipo):
        self.nome, self.pai, self.pivo, self.tipo = nome, pai, tuple(float(v) for v in pivo), tipo
        self.cubos = []
        self.estados = None
        self.filhos = []


class Corpo:
    def __init__(self, tr, partes, blocos, bracos):
        self.trailer, self.partes, self.blocos, self.bracos = tr, partes, blocos, bracos
        self.sha256 = tr.SHA256

    @property
    def ossos(self):
        return [p for p in self.partes.values() if p.tipo == "osso"]

    @property
    def carocos(self):
        return [p for p in self.partes.values() if p.tipo == "caroco"]

    def cubos(self):
        return [c for p in self.partes.values() for c in p.cubos]


def _centro(c):
    return tuple((c[i] + c[i + 3]) / 2.0 for i in range(3))


def _estado(ref, caixa):
    """O estado de uma forma de um caroço: None se não existe; senão a escala por eixo (o tamanho na forma / o da referência) e o
    deslocamento do meio, nos eixos do trailer."""
    if caixa is None:
        return None
    escala = tuple((caixa[i + 3] - caixa[i]) / (ref[i + 3] - ref[i]) for i in range(3))
    desloc = tuple(a - b for a, b in zip(_centro(caixa), _centro(ref)))
    return escala, desloc


def empacotar_uv(cubos, lado=LADO_UV):
    """As ilhas da UV de caixa em prateleiras, das mais altas para as mais baixas, com o uv_offset inteiro (o texOffs) e o tamanho
    arredondado para cima (a pegada fracionária nunca invade a vizinha). Recusa a ilha que passa do quadro (a lição
    a-uv-fora-do-quadro-le-o-vizinho). Devolve a altura usada."""
    def tam(c):
        return math.ceil(c.ilha[0] - 1e-9), math.ceil(c.ilha[1] - 1e-9)
    ordem = sorted(cubos, key=lambda c: (-tam(c)[1], -tam(c)[0], c.bloco))
    x = y = alto = 0
    for c in ordem:
        w, h = tam(c)
        if w > lado:
            raise ValueError(f"a ilha do bloco {c.bloco} ({w} de largura) não cabe na textura de {lado}")
        if x + w > lado:
            x, y, alto = 0, y + alto, 0
        if y + h > lado:
            raise ValueError(f"as ilhas da UV não cabem em {lado} x {lado} (o bloco {c.bloco} iria para a linha {y})")
        c.uv = (x, y)
        x += w
        alto = max(alto, h)
    return y + alto


def corpo_do_trailer(tr=None):
    """A árvore do corpo para a biblioteca: os 44 ossos (com os blocos fixos, os 93 iguais nas 3 formas e os 9 do 6º braço), os caroços (os
    outros blocos que mudam: um por parte, caroco_1 a caroco_N na ordem do trailer) e os estados das formas, com a UV empacotada."""
    tr = tr or trailer()
    ossos = ossos_do_trailer(tr)
    blocos = blocos_do_trailer(tr)
    bracos = bracos_de_forma(tr, blocos)
    partes = {}
    for nome, pai, cab in ossos:
        partes[nome] = Parte(nome, pai, cab, "osso")
    ossos_dos_bracos = set()
    for ombro, (pad, ossos_do_braco) in bracos.items():
        partes[ombro].estados = {f: (((1.0, 1.0, 1.0), (0.0, 0.0, 0.0)) if existe else None) for f, existe in zip(FORMAS, pad)}
        ossos_dos_bracos |= ossos_do_braco
    k = 0
    for b in blocos:
        if b.osso not in partes:
            raise ValueError(f"o bloco {b.indice} está no osso {b.osso}, que o jogo não monta")
        if b.fixo or b.osso in ossos_dos_bracos:
            partes[b.osso].cubos.append(Cubo(b.indice, b.referencia, ilha_da_uv(b.referencia)))
            continue
        k += 1
        ref = b.referencia
        p = Parte(f"caroco_{k}", b.osso, _centro(ref), "caroco")
        ilhas = [ilha_da_uv(f) for f in b.formas if f is not None]
        p.cubos.append(Cubo(b.indice, ref, (max(i[0] for i in ilhas), max(i[1] for i in ilhas))))
        p.estados = {f: _estado(ref, caixa) for f, caixa in zip(FORMAS, b.formas)}
        partes[p.nome] = p
    for p in partes.values():
        if p.pai is not None:
            partes[p.pai].filhos.append(p.nome)
    corpo = Corpo(tr, partes, blocos, bracos)
    empacotar_uv(corpo.cubos())
    return corpo


# ======================================================================================== a rotação e a pose (a conta do jogo)
def _rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1.0, 0.0, 0.0], [0.0, c, -s], [0.0, s, c]])


def _ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0.0, s], [0.0, 1.0, 0.0], [-s, 0.0, c]])


def _rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0.0], [s, c, 0.0], [0.0, 0.0, 1.0]])


def rot_do_jogo(x, y, z):
    """A matriz que o ModelPart aplica (radianos): Quaternionf.rotationZYX(zRot, yRot, xRot) = Rz·Ry·Rx (o Rx age primeiro; conferido em
    19/11/2026 rodando o JOML 1.10.5 do jogo contra esta conta num vetor torto)."""
    return _rz(z) @ _ry(y) @ _rx(x)


def zyx_de(R):
    """Os ângulos (x, y, z) em radianos com R = Rz(z)·Ry(y)·Rx(x): a decomposição na ordem do ModelPart."""
    s = max(-1.0, min(1.0, -R[2][0]))
    y = math.asin(s)
    if abs(s) < 1.0 - 1e-9:
        return math.atan2(R[2][1], R[2][2]), y, math.atan2(R[1][0], R[0][0])
    # a trava do cardã (y = ±90 graus): o z fica 0 e o x leva o resto
    return (math.atan2(R[0][1], R[1][1]) if s > 0 else math.atan2(-R[0][1], R[1][1])), y, 0.0


def euler_do_trailer(graus):
    """A matriz da rotação de uma pose do trailer, nos eixos do corpo: mathutils.Euler(graus, "YXZ").to_matrix() (criatura.py, o _q) =
    Rz·Rx·Ry (o Ry age primeiro). A convenção é conferida contra o Blender pelo assado (test_corpo: o FK do trailer bate com o assado)."""
    rx, ry, rz = (math.radians(g) for g in graus)
    return _rz(rz) @ _rx(rx) @ _ry(ry)


def rotacao_do_jogo(graus):
    """A rotação de um osso de FK do trailer (rx, ry, rz em graus, Euler YXZ nos eixos do corpo, em relação ao pai) nos números do jogo:
    (xRot, yRot, zRot) em graus, o que o KeyframeAnimations.degreeVec recebe. Por matriz: C·R·Cᵀ e a decomposição Z, Y, X."""
    return tuple(math.degrees(a) for a in zyx_de(C @ euler_do_trailer(graus) @ C.T))


def posicao_do_jogo(px):
    """Um deslocamento do trailer (dx, dy, dz em px, nos eixos do pai) na entrada do KeyframeAnimations.posVec: o modelo recebe (dx, -dz, dy)
    e o posVec troca o sinal do Y, então a entrada é (dx, dz, dy)."""
    dx, dy, dz = px
    return dx, dz, dy


def escala_do_jogo(k):
    """Uma escala por eixo do trailer (kx, ky, kz) nos eixos do modelo (a entrada do scaleVec): (kx, kz, ky)."""
    kx, ky, kz = k
    return kx, kz, ky


def ler_assado(caminho=ASSADO):
    with open(caminho, encoding="utf-8") as fh:
        return json.load(fh)


def pose_do_assado(assado, nome, ossos=None):
    """A pose assada no Blender (as matrizes de cada osso no espaço do esqueleto, em px) nos números do jogo: {osso: (rotação (x, y, z) em
    graus, posição (a entrada do posVec) ou None)}. A rotação local: Δ = O_pose·O_repouso⁻¹ de cada osso, L = Δ_pai⁻¹·Δ, e C·L·Cᵀ na ordem
    Z, Y, X. A posição: a cabeça posta contra a que a corrente rígida do pai daria (só o quadril sai do lugar), nos eixos do pai."""
    ossos = ossos or ossos_do_trailer()
    rep, pos = assado["repouso"], assado["poses"][nome]["ossos"]
    delta = {}
    for n, _pai, _cab in ossos:
        delta[n] = np.array(pos[n]["matriz"]) @ np.linalg.inv(np.array(rep[n]["matriz"]))
    saida = {}
    for n, pai, _cab in ossos:
        Dp = delta[pai] if pai else np.eye(3)
        L = np.linalg.inv(Dp) @ delta[n]
        rot = tuple(math.degrees(a) for a in zyx_de(C @ L @ C.T))
        cab = np.array(pos[n]["cabeca"])
        if pai:
            esperada = np.array(pos[pai]["cabeca"]) + Dp @ (np.array(rep[n]["cabeca"]) - np.array(rep[pai]["cabeca"]))
        else:
            esperada = np.array(rep[n]["cabeca"])
        d = np.linalg.inv(Dp) @ (cab - esperada)
        saida[n] = (rot, posicao_do_jogo(tuple(d)) if float(np.abs(d).max()) > 1e-4 else None)
    return saida


# ======================================================================================== o .bbmodel (o Blockbench, lido pelo jogo)
def bb_ponto(p):
    """Um ponto do trailer (px) no espaço do .bbmodel: X = -x, Y = z, Z = y."""
    x, y, z = p
    return [-x, z, y]


def bb_caixa(c):
    """Uma caixa do trailer no .bbmodel: o "from" e o "to" (o menor e o maior canto)."""
    x0, y0, z0, x1, y1, z1 = c
    return [-x1, z0, y0], [-x0, z1, y1]


def _r(v, n=4):
    v = round(float(v), n)
    return 0.0 if v == 0 else v          # sem o -0.0


def _uuid(chave):
    return str(uuid.uuid5(NS, chave))


def _faces_da_caixa(u, v, w, h, d):
    """A UV de cada face, na disposição da UV de caixa (a mesma do Carros e do ModelPart.Cube): o Blockbench recalcula pelo uv_offset."""
    return {
        "north": {"uv": [u + d, v + d, u + d + w, v + d + h], "texture": 0},
        "east": {"uv": [u, v + d, u + d, v + d + h], "texture": 0},
        "south": {"uv": [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h], "texture": 0},
        "west": {"uv": [u + d + w, v + d, u + 2 * d + w, v + d + h], "texture": 0},
        "up": {"uv": [u + d + w, v + d, u + d, v], "texture": 0},
        "down": {"uv": [u + d + 2 * w, v, u + d + w, v + d], "texture": 0},
    }


def _quadro(canal, valores, chave):
    return {"channel": canal, "data_points": [{"x": _r(valores[0], 5), "y": _r(valores[1], 5), "z": _r(valores[2], 5)}],
            "uuid": _uuid(chave), "time": 0, "color": -1, "interpolation": "linear"}


def _animacao(nome, animadores):
    return {"uuid": _uuid("@" + nome), "name": nome, "loop": "hold", "override": False, "length": 0, "snapping": 24, "selected": False,
            "anim_time_update": "", "blend_weight": "", "start_delay": "", "loop_delay": "", "animators": animadores}


def animacao_da_forma(corpo, f):
    """A forma f como animação de um quadro: a escala e a posição de cada caroço e de cada osso de braço de forma (o 0 = não existe)."""
    anim = {}
    for p in corpo.partes.values():
        if p.estados is None:
            continue
        est = p.estados[f]
        escala, desloc = ((0.0, 0.0, 0.0), (0.0, 0.0, 0.0)) if est is None else est
        anim[_uuid("#" + p.nome)] = {"name": p.nome, "type": "bone", "keyframes": [
            _quadro("scale", escala_do_jogo(escala), f"forma_{f}/{p.nome}/escala"),
            _quadro("position", posicao_do_jogo(desloc), f"forma_{f}/{p.nome}/posicao")]}
    return _animacao("forma_" + f, anim)


def animacao_da_pose(corpo, assado, nome):
    """A pose do trailer como animação de um quadro: a rotação de cada osso que sai do repouso (e a posição do quadril)."""
    pose = pose_do_assado(assado, nome)
    anim = {}
    for p in corpo.ossos:
        rot, pos = pose[p.nome]
        quadros = []
        if max(abs(a) for a in rot) > 1e-6:
            quadros.append(_quadro("rotation", rot, f"pose_{nome}/{p.nome}/rotacao"))
        if pos is not None:
            quadros.append(_quadro("position", pos, f"pose_{nome}/{p.nome}/posicao"))
        if quadros:
            anim[_uuid("#" + p.nome)] = {"name": p.nome, "type": "bone", "keyframes": quadros}
    return _animacao("pose_" + nome, anim)


def bbmodel(corpo, assado, textura_png=None):
    """O .bbmodel da biblioteca (o formato 1, o doc 21): os grupos na árvore do jogo (os nomes únicos), os cubos com o uv_offset, as formas e
    as poses como animações de um quadro. 'textura_png' (bytes): a textura de conferência das ilhas, só para o Blockbench (o jogo usa a pele
    do pacote 2)."""
    if assado.get("sha256") != corpo.sha256:
        raise ValueError("o lab/video/criatura.py (da sessão de vídeo) mudou desde o assado: o corpo do jogo só segue o trailer novo com o "
                         "sim (a trava de coerência); com ele, python lab/gera_criatura.py --assar")
    elementos = []
    ids = {}

    def grupo(nome):
        p = corpo.partes[nome]
        filhos = []
        for k, c in enumerate(p.cubos):
            de, ate = bb_caixa(c.caixa)
            w, h, d = ate[0] - de[0], ate[1] - de[1], ate[2] - de[2]
            u, v = c.uv
            ident = _uuid(f"bloco/{c.bloco}")
            elementos.append({
                "name": f"bloco_{c.bloco}", "box_uv": True, "rescale": False, "locked": False, "render_order": "default",
                "allow_mirror_modeling": False, "from": [_r(a) for a in de], "to": [_r(a) for a in ate], "autouv": 0, "color": k % 8,
                "origin": [_r(a) for a in bb_ponto(p.pivo)], "uv_offset": [u, v], "faces": _faces_da_caixa(u, v, _r(w), _r(h), _r(d)),
                "type": "cube", "uuid": ident})
            filhos.append(ident)
        ids[nome] = _uuid("#" + nome)
        filhos += [grupo(f) for f in p.filhos]
        return {"name": nome, "origin": [_r(a) for a in bb_ponto(p.pivo)], "color": 0 if p.tipo == "osso" else 3, "uuid": ids[nome],
                "export": True, "mirror_uv": False, "isOpen": p.tipo == "osso", "locked": False, "visibility": True, "autouv": 0,
                "children": filhos}

    raizes = [p.nome for p in corpo.partes.values() if p.pai is None]
    outliner = [grupo(n) for n in raizes]
    animacoes = [animacao_da_forma(corpo, f) for f in FORMAS] + [animacao_da_pose(corpo, assado, n) for n in POSES]
    texturas = []
    if textura_png is not None:
        import base64
        texturas.append({
            "path": "", "name": NOME_DO_CORPO + "_ilhas.png", "folder": "", "namespace": "", "id": "0", "width": LADO_UV, "height": LADO_UV,
            "uv_width": LADO_UV, "uv_height": LADO_UV, "particle": False, "render_mode": "default", "visible": True, "mode": "bitmap",
            "saved": True, "uuid": _uuid("@textura"), "source": "data:image/png;base64," + base64.b64encode(textura_png).decode("ascii")})
    return {
        "meta": {"format_version": "4.5", "model_format": "modded_entity", "box_uv": True},
        "name": NOME_DO_CORPO, "model_identifier": NOME_DO_CORPO, "modded_entity_version": "1.17", "visible_box": [2, 3, 0],
        "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
        "resolution": {"width": LADO_UV, "height": LADO_UV},
        "elements": elementos,
        "outliner": outliner,
        "textures": texturas,
        "animations": animacoes,
        "devilsden": {"formato": FORMATO, "peca": NOME_DO_CORPO, "fonte": "lab/video/criatura.py", "sha256": corpo.sha256,
                      "gerado_por": "lab/gera_criatura.py", "formas": list(FORMAS), "poses": list(POSES),
                      "raiz_no_chao": CHAO, "escala_do_desenho": ESCALA},
    }


# ======================================================================================== o espelho do jogo (o leitor e o ModelPart)
class ParteDoJogo:
    """O ModelPart que o leitor monta: o PartPose (o pivô em relação ao pai, em px do modelo, e a rotação em radianos), as caixas do addBox
    (em relação ao pivô: x, y, z, w, h, d, u, v) e o estado da vez (a posição, a rotação, a escala e o visible), como no jogo."""

    def __init__(self, nome, pos, rot):
        self.nome, self.pose_inicial = nome, (tuple(pos), tuple(rot))
        self.caixas, self.blocos, self.filhos = [], [], {}
        self.redefinir()

    def redefinir(self):
        """O resetPose (ModelPart.loadPose): a posição e a rotação do PartPose, a escala de volta a 1; o visible volta a true."""
        (self.x, self.y, self.z), (self.xr, self.yr, self.zr) = self.pose_inicial
        self.xs = self.ys = self.zs = 1.0
        self.visivel = True

    def todas(self):
        yield self
        for f in self.filhos.values():
            yield from f.todas()


def montar(bb):
    """O que a BibliotecaDePecas (o pacote 2) monta do .bbmodel, em Python: as regras do ModeloDoCarro.grupo (o X e o Y trocados, a rotação
    do grupo com o X e o Y trocados de sinal) e a raiz em Y = 24 - y. O nome repetido é erro (o PartDefinition.addOrReplaceChild trocaria o
    filho de mesmo nome em silêncio, PartDefinition.java:26-30). Devolve a raiz da malha (sem nome, como o MeshDefinition.getRoot)."""
    elementos = {e["uuid"]: e for e in bb["elements"]}
    raiz = ParteDoJogo("", (0.0, 0.0, 0.0), (0.0, 0.0, 0.0))
    vistos = set()

    def grupo(pai, g, origem_pai, de_cima):
        nome = g["name"]
        if nome in vistos:
            raise ValueError(f"o nome {nome} aparece duas vezes na árvore: o addOrReplaceChild trocaria um pelo outro em silêncio")
        vistos.add(nome)
        o = g["origin"]
        r = g.get("rotation", [0.0, 0.0, 0.0])
        pos = (-(o[0] - origem_pai[0]), -(o[1] - origem_pai[1]) + (CHAO if de_cima else 0.0), o[2] - origem_pai[2])
        p = ParteDoJogo(nome, pos, (math.radians(-r[0]), math.radians(-r[1]), math.radians(r[2])))
        for filho in g["children"]:
            if isinstance(filho, str):
                e = elementos[filho]
                if any(abs(a) > 1e-6 for a in e.get("rotation", [0, 0, 0])):
                    raise ValueError(f"o cubo {e['name']} é girado: a biblioteca do formato 1 não tem cubo girado (o grupo gira)")
                de, ate = e["from"], e["to"]
                p.caixas.append((-(ate[0] - o[0]), -(ate[1] - o[1]), de[2] - o[2], ate[0] - de[0], ate[1] - de[1], ate[2] - de[2],
                                 e["uv_offset"][0], e["uv_offset"][1]))
                m = re.fullmatch(r"bloco_(\d+)", e["name"])
                p.blocos.append(int(m.group(1)) if m else None)
            else:
                grupo(p, filho, o, False)
        pai.filhos[nome] = p

    for g in bb["outliner"]:
        grupo(raiz, g, [0.0, 0.0, 0.0], True)
    return raiz


def _animacoes(bb):
    return {a["name"]: a for a in bb.get("animations", [])}


def aplicar(raiz, animacao):
    """Uma animação de um quadro aplicada como o HierarchicalModel.applyStatic (KeyframeAnimations.animate no tempo 0): a rotação pelo
    degreeVec, a posição pelo posVec (o Y trocado) e a escala pelo scaleVec, SOMADAS ao estado da parte. A escala 0 esconde a parte
    (visible = false: nunca o PoseStack.scale(0), que divide por zero na normal, PoseStack.java:30-45)."""
    por_nome = {p.nome: p for p in raiz.todas()}
    for an in animacao["animators"].values():
        p = por_nome.get(an["name"])
        if p is None:
            continue                     # a animação pula o osso que falta (KeyframeAnimations.java:19-21)
        for q in an["keyframes"]:
            v = [float(q["data_points"][0][k]) for k in "xyz"]
            if q["channel"] == "rotation":
                p.xr, p.yr, p.zr = p.xr + math.radians(v[0]), p.yr + math.radians(v[1]), p.zr + math.radians(v[2])
            elif q["channel"] == "position":
                p.x, p.y, p.z = p.x + v[0], p.y - v[1], p.z + v[2]
            elif q["channel"] == "scale":
                p.xs, p.ys, p.zs = p.xs + (v[0] - 1.0), p.ys + (v[1] - 1.0), p.zs + (v[2] - 1.0)
    for p in por_nome.values():
        if min(abs(p.xs), abs(p.ys), abs(p.zs)) < 1e-9:
            p.visivel = False


def posar(raiz, bb, forma="a", pose=None):
    """O resetPose de todas as partes, a forma e, se pedida, a pose (o que o setupAnim do pacote 2 faz a cada quadro)."""
    for p in raiz.todas():
        p.redefinir()
    an = _animacoes(bb)
    aplicar(raiz, an["forma_" + forma])
    if pose is not None:
        aplicar(raiz, an["pose_" + pose])
    return raiz


def _m4(R=None, t=(0.0, 0.0, 0.0), s=(1.0, 1.0, 1.0)):
    M = np.eye(4)
    M[:3, :3] = (np.eye(3) if R is None else R) @ np.diag(s)
    M[:3, 3] = t
    return M


def cantos_no_modelo(raiz):
    """Os 8 cantos de cada caixa visível no espaço do modelo, em px (o render do ModelPart: translate(x/16), rotationZYX, scale, e os
    vértices /16; aqui tudo em px). Devolve [(parte, bloco do trailer ou None, array 8 x 3)]."""
    saida = []

    def visitar(p, M):
        if not p.visivel:
            return
        M = M @ _m4(rot_do_jogo(p.xr, p.yr, p.zr), (p.x, p.y, p.z), (p.xs, p.ys, p.zs))
        for (x, y, z, w, h, d, _u, _v), bloco in zip(p.caixas, p.blocos):
            cantos = np.array([[x + i * w, y + j * h, z + k * d, 1.0] for i in (0, 1) for j in (0, 1) for k in (0, 1)])
            saida.append((p.nome, bloco, (M @ cantos.T).T[:, :3]))
        for f in p.filhos.values():
            visitar(f, M)

    visitar(raiz, np.eye(4))
    return saida


def modelo_para_trailer(pts):
    """Do modelo do jogo (X, Y, Z) de volta ao trailer (x, y, z) = (X, Z, 24 - Y), em px."""
    pts = np.asarray(pts)
    return np.stack([pts[..., 0], pts[..., 2], CHAO - pts[..., 1]], axis=-1)


def no_mundo(pts):
    """Do modelo do jogo para o mundo, em blocos (= metros), com a criatura olhando para o sul (o giro de 180 - rumo com o rumo 0):
    scale(-1, -1, 1), o scale(0,9375) do desenhista e o translate(0, -1,501, 0) do LivingEntityRenderer; o Ry(180) desvira o X e o Z."""
    pts = np.asarray(pts)
    x = ESCALA * pts[..., 0] / 16.0
    y = -ESCALA * (pts[..., 1] / 16.0 - DESCE)
    z = -ESCALA * pts[..., 2] / 16.0
    return np.stack([x, y, z], axis=-1)


def medida_no_jogo(raiz):
    """O alto, o largo e o fundo do desenho no mundo (m), das caixas visíveis: {"min": (x, y, z), "max": (x, y, z), "altura": max - min do y}."""
    todos = np.concatenate([c for _p, _b, c in cantos_no_modelo(raiz)])
    w = no_mundo(todos)
    mn, mx = w.min(axis=0), w.max(axis=0)
    return {"min": tuple(mn), "max": tuple(mx), "altura": float(mx[1] - mn[1])}


# ======================================================================================== o lado do Blender (para conferir)
def cantos_no_blender(corpo, assado, pose, forma):
    """Os cantos de cada bloco como o Blender os desenha (o modificador do esqueleto, peso 1 num osso só): v' = O_pose·O_repouso⁻¹·(v -
    cabeça_repouso) + cabeça_posta, com a caixa da forma (as chaves de forma agem antes do esqueleto). {bloco: array 8 x 3} em px do trailer;
    só os blocos que existem na forma."""
    rep = assado["repouso"]
    pos = assado["poses"][pose]["ossos"] if pose else None
    i = FORMAS.index(forma)
    saida = {}
    for b in corpo.blocos:
        caixa = b.formas[i]
        if caixa is None:
            continue
        x0, y0, z0, x1, y1, z1 = caixa
        v = np.array([[x, y, z] for x in (x0, x1) for y in (y0, y1) for z in (z0, z1)])
        if pos is None:
            saida[b.indice] = v
            continue
        Or, hr = np.array(rep[b.osso]["matriz"]), np.array(rep[b.osso]["cabeca"])
        Op, hp = np.array(pos[b.osso]["matriz"]), np.array(pos[b.osso]["cabeca"])
        D = Op @ np.linalg.inv(Or)
        saida[b.indice] = (D @ (v - hr).T).T + hp
    return saida
