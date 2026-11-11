# -*- coding: utf-8 -*-
"""GERA OS BLOCOS DA FRENTE 4R DA DECORACAO PARTE 3 (a onda 4, 06/11/2026; mod Ruinas, as familias Rc e Ro; proposta do agente): as
texturas 16 x 16 (por codigo, nada da Mojang), os modelos de bloco e de item, os blockstates, o loot, os nomes (pt_br e en_us) e as tags
dos 33 blocos do BlocosDa4R. Letras, numeros, simbolos e cores valem (o dono, 01/11/2026): o "UBS" do letreiro do posto de saude. Nada
aceso; nada flutuando: o pendurado encosta no que o segura (a teresa na grade da janela, a corda no peitoril, as mangueiras no teto da
torre, o letreiro na parede). O giro dos elementos so em -45, -22,5, 0, 22,5 e 45 graus (a licao do cubo roxo); a origem do giro na
beira que fica (a licao do tombado). As convencoes sao as do lab/gera_rua_3r.py (o desenho olha para o norte; a facing gira o modelo em
y; o que encosta na parede tem a parede no sul, z = 16). As cores da gaiola, da corda, da faixa da cabine e do volante sao o tinto do
cliente (a face com "tintindex": 0; a textura em cinza). Os arquivos novos levam o id ou o prefixo r4_.

    python lab/gera_4r.py            (DEVILSDEN_PREVIAS=pasta: a previa ampliada das texturas)
"""
import itertools
import json
import math
import os
import zlib

import numpy as np

import calcado
import gera_rua as g
from gera_rua import ASSETS, FACINGS, LOOT, NS, TAG_PICARETA, TEXTURAS, item, loot, tex, variante

NOMES = {
    "teresa": ("Teresa (Lençóis Amarrados)", "Knotted Bedsheet Rope"),
    "escada_prolongavel": ("Escada Prolongável", "Extension Ladder"),
    "mangueira_da_torre": ("Mangueira da Torre de Treino", "Training Tower Hose"),
    "corda_de_rapel": ("Corda de Rapel", "Rappelling Rope"),
    "porta_giratoria": ("Porta Giratória", "Revolving Door"),
    "porta_objetos": ("Porta-Objetos", "Security Locker Box"),
    "gaiola_de_botijoes": ("Gaiola de Botijões", "Gas Cylinder Cage"),
    "tabela_de_basquete": ("Tabela de Basquete", "Basketball Hoop"),
    "parede_da_cabine": ("Parede da Cabine da Polícia", "Police Booth Wall"),
    "giroflex": ("Giroflex", "Police Light Bar"),
    "rampa_de_skate": ("Rampa de Skate", "Skate Ramp"),
    "letreiro_do_posto": ("Letreiro do Posto de Saúde", "Health Post Sign"),
    "fita_de_pregos": ("Fita de Pregos", "Spike Strip"),
    "cones_empilhados": ("Cones Empilhados", "Stacked Cones"),
    "cavalete_com_pisca": ("Cavalete com Pisca", "Barricade with Lamp"),
    "pilarete": ("Pilarete", "Bollard"),
    "manilha": ("Manilha de Concreto", "Concrete Pipe"),
    "pipa_presa": ("Pipa Presa", "Stuck Kite"),
    "obstaculo_de_treino": ("Obstáculo de Treino", "Obstacle Course Piece"),
    "maca_de_lona": ("Maca de Lona", "Canvas Stretcher"),
    "cadeira_de_campanha": ("Cadeira de Campanha", "Camp Chair"),
    "extintor_sobre_rodas": ("Extintor sobre Rodas", "Wheeled Extinguisher"),
    "tombador_de_caminhao": ("Tombador de Caminhão", "Truck Tipper"),
    "valvula_de_volante": ("Válvula de Volante", "Handwheel Valve"),
    "cacamba_de_escavadeira": ("Caçamba de Escavadeira", "Excavator Bucket"),
    "dentes_soltos": ("Dentes de Caçamba", "Bucket Teeth"),
    "furo_da_malha": ("Furo da Malha", "Blast Hole"),
    "fardo_de_reciclavel": ("Fardo de Reciclável", "Recycling Bale"),
    "miudos_do_patio": ("Miúdos do Pátio", "Apron Litter"),
    "terceiro_trilho": ("Terceiro Trilho", "Third Rail"),
    "sinal_do_tunel": ("Sinal do Túnel", "Tunnel Signal"),
    "cabeca_do_sinal": ("Cabeça do Sinal", "Signal Head"),
    "mastro_do_sinal": ("Mastro do Sinal", "Signal Mast"),
}

ESPERADOS = {}


def rng(nome):
    return np.random.default_rng(zlib.crc32(("rua4r/" + nome).encode("utf-8")))


def vazia():
    return np.zeros((16, 16, 4), float)


def opaca(rgb):
    return np.concatenate([rgb, np.full(rgb.shape[:2] + (1,), 255.0)], axis=2)


def salvar(t, nome):
    g.salvar(t, "r4_" + nome)


def chapa(nome, cor, grao=10, manchas=0.08, escuro=0.10, poeira=(150, 140, 120)):
    return opaca(g.chapada("r4/" + nome, cor, grao, manchas, poeira=poeira, escuro=escuro))


def pontos(t, cor, n, nome, y0=0, y1=16, x0=0, x1=16):
    r = rng("pontos/" + nome)
    for _ in range(n):
        x, y = int(r.integers(x0, x1)), int(r.integers(y0, y1))
        t[y, x, :3] = cor
        t[y, x, 3] = 255
    return t


def T(nome):
    """A referencia de uma textura da 4R (ou a de outro gerador, com o prefixo dele, ou do jogo com ':')."""
    if ":" in nome:
        return nome
    return tex(nome if nome.startswith(("r3_", "rua_", "r2_", "cone_", "cavalete_")) else "r4_" + nome)


# ================================================================================================= os elementos
def F(textura, uv=None, tinto=False, cull=None, rot=None):
    f = {"texture": "#" + textura}
    if uv is not None:
        f["uv"] = [float(v) for v in uv]
    if tinto:
        f["tintindex"] = 0
    if cull:
        f["cullface"] = cull
    if rot:
        f["rotation"] = rot
    return f


def E(de, ate, faces, rot=None):
    el = {"from": [round(float(v), 4) for v in de], "to": [round(float(v), 4) for v in ate], "faces": faces}
    if rot:
        el["rotation"] = rot
    return el


LADOS = {"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}


def B(de, ate, textura, lados="nsewud", tinto=False, rot=None, uv=None):
    """A caixa com a mesma textura em todos os lados pedidos (a UV pela posicao, a do jogo: o recorte da face)."""
    return E(de, ate, {LADOS[k]: F(textura, uv=uv, tinto=tinto) for k in lados}, rot)


def R(eixo, angulo, origem, escala=False):
    assert angulo in (-45, -22.5, 0, 22.5, 45), angulo
    r = {"origin": [round(float(v), 4) for v in origem], "axis": eixo, "angle": angulo}
    if escala:
        r["rescale"] = True
    return r


def rodar(els, eixo, angulo, origem, escala=False):
    """Gira os elementos (que ainda nao tem giro) em volta da origem; os que ja tem ficam (o jogo so aceita um giro por elemento)."""
    if angulo:
        for e in els:
            if "rotation" not in e:
                e["rotation"] = R(eixo, angulo, origem, escala)
    return els


def mover(els, dx=0.0, dy=0.0, dz=0.0):
    for e in els:
        e["from"] = [round(e["from"][0] + dx, 4), round(e["from"][1] + dy, 4), round(e["from"][2] + dz, 4)]
        e["to"] = [round(e["to"][0] + dx, 4), round(e["to"][1] + dy, 4), round(e["to"][2] + dz, 4)]
        if "rotation" in e:
            o = e["rotation"]["origin"]
            e["rotation"]["origin"] = [round(o[0] + dx, 4), round(o[1] + dy, 4), round(o[2] + dz, 4)]
    return els


def espelhar_x(els):
    """O mesmo desenho espelhado em x (o lado de la): as faces leste e oeste trocam, o giro em y e em z inverte."""
    for e in els:
        a, b = e["from"][0], e["to"][0]
        e["from"][0], e["to"][0] = round(16 - b, 4), round(16 - a, 4)
        f = e["faces"]
        if "east" in f or "west" in f:
            le, lw = f.pop("east", None), f.pop("west", None)
            if le is not None:
                f["west"] = le
            if lw is not None:
                f["east"] = lw
        if "rotation" in e:
            r = e["rotation"]
            r["origin"][0] = round(16 - r["origin"][0], 4)
            if r["axis"] in ("y", "z"):
                r["angle"] = -r["angle"]
    return els


def deitar_x(els, sentido=1):
    """Os elementos deitados 90 graus em volta do eixo x, pela origem (0, 0, 0) (o de pe vira o deitado; so caixa sem giro): y vai para z.
    sentido 1: o alto vai para o norte (z negativo vira o alto); a conta exata, sem o giro do jogo."""
    saida = []
    for e in els:
        assert "rotation" not in e
        (x0, y0, z0), (x1, y1, z1) = e["from"], e["to"]
        if sentido == 1:
            n0, n1 = (x0, z0, -y1), (x1, z1, -y0)
            troca = {"up": "north", "north": "down", "down": "south", "south": "up"}
        else:
            n0, n1 = (x0, -z1, y0), (x1, -z0, y1)
            troca = {"up": "south", "south": "down", "down": "north", "north": "up"}
        faces = {}
        for k, v in e["faces"].items():
            faces[troca.get(k, k)] = v
        saida.append(E(n0, n1, faces))
    return saida


def uv_auto(el, lado):
    """A UV que o jogo da a face sem "uv" (o BlockElement.uvsByFace do 1.20.1): o recorte da face pela posicao do elemento."""
    (x0, y0, z0), (x1, y1, z1) = el["from"], el["to"]
    return {"down": [x0, 16 - z1, x1, 16 - z0], "up": [x0, z0, x1, z1],
            "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0],
            "west": [z0, 16 - y1, z1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[lado]


def _no_quadro(a, b):
    """O trecho [a, b] da UV dentro de 0 a 16: o que cabe desliza para dentro, o maior que 16 encolhe para o quadro inteiro."""
    if 0 <= a and b <= 16:
        return a, b
    w = b - a
    if w >= 16:
        return 0.0, 16.0
    return (0.0, w) if a < 0 else (16.0 - w, 16.0)


def uv_dentro(els):
    """A licao da porta giratoria (10/11/2026): a face sem "uv" de um elemento que passa do bloco (de -16 a 32) pega a UV pela posicao,
    fora de 0 a 16, e o jogo le o vizinho dela no atlas (o roxo e preto na metade de baixo das folhas da porta). A UV vai explicita, dentro
    do quadro; a face que ja cabe fica como estava (nenhum outro modelo muda)."""
    for el in els:
        for lado, f in el["faces"].items():
            if "uv" in f:
                continue
            u0, v0, u1, v1 = uv_auto(el, lado)
            if 0 <= min(u0, v0) and max(u1, v1) <= 16:
                continue
            a, b = _no_quadro(u0, u1)
            c, d = _no_quadro(v0, v1)
            f["uv"] = [round(a, 4), round(c, 4), round(b, 4), round(d, 4)]
    return els


def modelo(nome, texturas_, elementos, particula):
    t = {k: T(v) for k, v in texturas_.items()}
    t["particle"] = T(particula)
    uv_dentro(elementos)
    g.escrever(os.path.join(ASSETS, "models", "block"), nome, {"parent": "minecraft:block/block", "textures": t, "elements": elementos})


def estados(nome, variantes):
    g.escrever(os.path.join(ASSETS, "blockstates"), nome, {"variants": variantes})


def bloco(nome, props, fazer, item_de=None):
    """O blockstate de um bloco PecaDaRua3 (a facing e as propriedades, todas as combinacoes): fazer(estado) -> (modelo, texturas,
    elementos, particula), um modelo por nome (o mesmo nome nao se escreve de novo)."""
    feitos = set()
    variantes = {}
    chaves = sorted(props)
    for combo in itertools.product(*[props[k] for k in chaves]):
        e = dict(zip(chaves, combo))
        m, t, els, part = fazer(e)
        if m not in feitos:
            modelo(m, t, els, part)
            feitos.add(m)
        for f, y in FACINGS.items():
            kv = dict(e)
            kv["facing"] = f
            texto = ",".join("%s=%s" % (k, str(v).lower()) for k, v in sorted(kv.items()))
            variantes[texto] = variante(m, y)
    estados(nome, variantes)
    primeiro = fazer(dict(zip(chaves, [props[k][0] for k in chaves])))[0]
    item(nome, item_de or primeiro)
    ESPERADOS[nome] = 4 * int(np.prod([len(props[k]) for k in chaves])) if chaves else 4
