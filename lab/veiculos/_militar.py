# -*- coding: utf-8 -*-
"""AJUDA dos VEÍCULOS MILITARES (M4A4, 15/10/2026; o pedido do dono de 08/10/2026: "bases militares e os veículos associados:
jeeps, helicópteros, aviões militares e caminhões militares"; o plano: docs/design/estudos/expansao/militares.md, 1.2). O "_" do
nome: o gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos).

Os tipos (lab/veiculos/): jipe.py, caminhao_militar.py, blindado.py, helicoptero.py, caca.py. O avião de transporte não tem
modelo novo: é a família do turbo-hélice regional (aviao_tr_*.py) com a pintura militar (Militares.java, no mod Carros).

O que vem daqui:
- a CAMUFLAGEM (camuflagem, o pos_pintura dos militares): a pintura 2 em VARIANTES, como a dos aviões (<tipo>_pintura2_<k>.png,
  o k nos bits 24 a 27 dos acessórios: TipoDeCarro.variantePintura2), só onde a face é da pintura (a cor 1). Cada variante tem
  dois tons de manchas: o claro (o cinza da pintura, que o jogo tinge com a cor 2) e o escuro (o mesmo cinza x 0,6: a cor 2
  escura, o terceiro tom). As manchas saem de um ruído no ESPAÇO do veículo (não no da textura): correm de uma face para a
  outra sem emenda, e nenhum veículo tem a mancha no mesmo lugar do outro tipo. k = 1, as manchas grandes; k = 2, as miúdas e
  recortadas. A variante 0 é a pintura lisa (sem a passada). Nada de insígnia, estrela nem palavra (a regra dos logos);
- o NÚMERO PINTADO (numero): um plano a 0,3 px da face (como os adesivos dos amassados), no acessório "numero_*" do tipo: o
  lugar sorteia um (ou nenhum), e cada um tem outros algarismos (dois veículos da base não ficam com o mesmo). A tinta é a do
  "numero" do gera_carros.decalque, o branco sujo ou o amarelo de estêncil, lascada;
- as CORES de cada um no META (só a prévia: o jogo sorteia pelo Pinturas.militar).

Tudo é proposta do agente; os números se ajustam pelas fotos.
"""
import math
import os
import sys
import zlib

import numpy as np

_AQUI = os.path.dirname(os.path.abspath(__file__))
if os.path.dirname(_AQUI) not in sys.path:
    sys.path.insert(0, os.path.dirname(_AQUI))
import gera_carros as gc  # noqa: E402

# as cores da prévia (o jogo: Pinturas.MILITAR, desbotadas pelo tom): o verde-oliva, o areia, o cinza e o cinza-azulado das aeronaves
OLIVA = "56603A"
AREIA = "A89A72"
CINZA = "6C7072"
CINZA_AZULADO = "707C86"
# a tinta do número: o branco sujo e o amarelo de estêncil
TINTA_BRANCA = "D2CDB8"
TINTA_AMARELA = "C8B048"
# o quanto o plano do número fica fora da face (o ADESIVO dos amassados)
FORA = 0.3


def numero(m, nome, grupo, face, plano, retangulo, texto, tinta=TINTA_BRANCA):
    """O número pintado num plano a FORA px da face: 'face' é a face que se vê (n, s, l, o, c), 'plano' a coordenada da face
    da peça (o x da lateral, o z da frente, o y do topo) e 'retangulo' os dois outros eixos ((a0, a1), (b0, b1)), na ordem x, y,
    z sem o eixo do plano. O plano fica no acessório 'grupo' (extra_numero_*)."""
    eixo = {"l": 0, "o": 0, "c": 1, "b": 1, "n": 2, "s": 2}[face]
    sinal = 1 if face in ("l", "c", "s") else -1
    p = plano + sinal * FORA
    outros = [i for i in range(3) if i != eixo]
    de = [0.0, 0.0, 0.0]
    ate = [0.0, 0.0, 0.0]
    de[eixo] = ate[eixo] = p
    for i, (a, b) in zip(outros, retangulo):
        de[i], ate[i] = a, b
    faces = {f: "nada" for f in "nslocb"}
    # o jeito de ler (medido na prévia, 15/10/2026, com "47" sem lascas): a face em pé sai certa; a de cima sai girada, e o decalque
    # desgira ("hv": gera_carros.decalque)
    giro = ":hv" if face in ("c", "b") else ""
    faces[face] = f"nada+numero:{tinta}:{texto}{giro}"
    m.cubo(nome, tuple(de), tuple(ate), "nada", faces=faces, grupo=grupo)


# ------------------------------------------------------------------------------------------------ a camuflagem


def _hash3(ix, iy, iz, semente):
    h = (ix * 374761393 + iy * 668265263 + iz * 2147483647 + semente * 144665) & 0xFFFFFFFF
    h = ((h ^ (h >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((h ^ (h >> 16)) & 0xFFFF) / 65535.0


def ruido3(p, semente):
    """O ruído de valor em 3D (p: ... x 3, em células), trilinear, com a curva suave: de 0 a 1."""
    f = np.floor(p).astype(np.int64)
    t = p - f
    t = t * t * (3 - 2 * t)
    saida = np.zeros(p.shape[:-1])
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                v = _hash3(f[..., 0] + dx, f[..., 1] + dy, f[..., 2] + dz, semente)
                w = (t[..., 0] if dx else 1 - t[..., 0]) * (t[..., 1] if dy else 1 - t[..., 1]) * (t[..., 2] if dz else 1 - t[..., 2])
                saida += v * w
    return saida


# o eixo do mundo de cada face e onde ela fica (a face do cubo: o de ou o ate), e os eixos do u e do v (amassados.EIXOS_UV)
_FIXO = {"c": (1, "ate"), "b": (1, "de"), "l": (0, "ate"), "o": (0, "de"), "n": (2, "de"), "s": (2, "ate")}


def _pontos(c, face, w, h):
    """O ponto do veículo (px) no meio de cada texel da face (h x w x 3), pela caixa de UV de entidade (amassados.EIXOS_UV)."""
    import amassados
    eu, su, ev, sv = amassados.EIXOS_UV[face]
    eixo, lado = _FIXO[face]
    de, ate = c["de"], c["ate"]
    p = np.zeros((h, w, 3))
    p[..., eixo] = ate[eixo] if lado == "ate" else de[eixo]
    tu = (np.arange(w) + 0.5) / max(w, 1)
    tv = (np.arange(h) + 0.5) / max(h, 1)
    cu = de[eu] + tu * (ate[eu] - de[eu]) if su > 0 else ate[eu] - tu * (ate[eu] - de[eu])
    cv = de[ev] + tv * (ate[ev] - de[ev]) if sv > 0 else ate[ev] - tv * (ate[ev] - de[ev])
    p[..., eu] = cu[None, :]
    p[..., ev] = cv[:, None]
    return p


# as variantes: (o tamanho da célula do ruído em px, o limiar da mancha clara, o da escura, o peso da oitava fina)
VARIANTES = ((26.0, 0.50, 0.66, 0.30), (12.0, 0.52, 0.67, 0.45))


def camuflagem(m):
    """O pos_pintura dos militares: as variantes da pintura 2 (m.pintura2_variantes), as manchas só onde a face é da pintura."""
    base = m.texturas[0]
    semente = zlib.crc32(("camuflagem/" + m.nome).encode("utf-8")) & 0xFFFF
    variantes = []
    for k, (cel, lim_a, lim_b, fina) in enumerate(VARIANTES):
        arr = np.zeros_like(base)
        for c in m.cubos:
            if "uv_de" in c or c.get("classe") == "adesivo":
                continue
            reg = gc.regioes(c)
            for face in c["faces"]:
                u0, v0, u1, v1 = reg[face]
                w, h = u1 - u0, v1 - v0
                if w <= 0 or h <= 0:
                    continue
                pintado = base[v0:v1, u0:u1, 3] > 0
                if not pintado.any():
                    continue
                p = _pontos(c, face, w, h)
                n = (1 - fina) * ruido3(p / cel, semente + 17 * k) + fina * ruido3(p / (cel / 2.7), semente + 17 * k + 5)
                clara = (n > lim_a) & pintado
                escura = (n > lim_b) & pintado
                alvo = arr[v0:v1, u0:u1]
                alvo[clara] = base[v0:v1, u0:u1][clara]
                tom = (base[v0:v1, u0:u1, :3].astype(float) * 0.60).astype(np.uint8)
                alvo[..., :3][escura] = tom[escura]
                alvo[..., 3][escura] = 255
        variantes.append(arr)
    m.pintura2_variantes = variantes


def caixa(m, de, ate, acessorio=None):
    """Uma caixa da colisão (os de caixas explícitas: o helicóptero e o caça; lab/tipos_java.py, ficha_militar)."""
    k = [float(v) for v in de] + [float(v) for v in ate]
    if acessorio:
        k.append(acessorio)
    m.caixas.append(k)


def cilindro_em_z(m, nome, cx, cy, r, z0, z1, material, grupo="carro", zona=None, passo=1.0, faces=None):
    """O corpo redondo em z (o tubo do helicóptero, o tanque, a fuselagem do caça) em degraus de 'passo' px: as fatias em pé
    (o x de cada altura pelo círculo). Devolve os nomes dos cubos."""
    nomes = []
    n = max(1, int(round(2 * r / passo)))
    for i in range(n):
        y0 = cy - r + i * (2 * r / n)
        y1 = y0 + 2 * r / n
        ym = (y0 + y1) / 2 - cy
        meia = math.sqrt(max(0.0, r * r - ym * ym))
        meia = max(0.5, round(meia * 2) / 2)
        nm = f"{nome}_{i}"
        m.cubo(nm, (cx - meia, round(y0, 3), z0), (cx + meia, round(y1, 3), z1), material, faces=faces, grupo=grupo, zona=zona)
        nomes.append(nm)
    return nomes
