# -*- coding: utf-8 -*-
"""A MONTAGEM da decoração parte 3 (01/11/2026): as fotos das pranchas das ondas 2 e 3 (o zip do dono) cortadas na batida de
"I Believe You, But My Tommy Gun Don't" (Ghostemane), agrupadas em 11 temas, com o texto do tema, o VHS de vez em quando, os cortes
secos e as rajadas. Python (numpy, Pillow) e ffmpeg, no molde do pos_t3.py; o documento é docs/video/montagem-decoracao-3.md.

    python lab/video/montagem_d3.py mapa          a linha do tempo: os temas, as batidas de cada um, as fotos e os cortes
    python lab/video/montagem_d3.py fotos         as folhas de contato das fotos na ordem do vídeo (decoracao-3\\folhas\\)
    python lab/video/montagem_d3.py teste Q ...   quadros de teste (decoracao-3\\teste\\) e a folha deles
    python lab/video/montagem_d3.py render        o vídeo inteiro direto para o mp4 (com e sem a música) e a prévia leve

A grade da música (medida em 01/11/2026 pelo fluxo espectral): 119,99 bpm, a batida 0 em 0,086 s, uma batida a cada 12 quadros. A
pancada na batida 32 (16,09 s), a pausa da batida 160 à 168 (80,09 a 84,09 s), a queda na 264 (132,1 s). A onda 2 ocupa as batidas
32 a 160 (32 compassos) e a onda 3, as 168 a 264 (24 compassos): a pausa da música é a virada de onda.

As durações saem em quartos de batida (3 quadros): a foto sozinha vale 2 de peso, a do par (o mesmo objeto de dois lados) 1,5 e a
da família grande (as variantes: os coretos, as sirenes, as tampas) 1; o arredondamento acumulado põe os cortes na meia batida e,
dentro das famílias grandes, no quarto de batida (a rajada). A primeira foto de cada tema fica 2 batidas, com o texto entrando.
"""
import math
import os
import re
import subprocess
import sys
from collections import OrderedDict

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pos as P  # noqa: E402
import titulos as T  # noqa: E402

PASTA = os.path.join(P.VIDEO, "decoracao-3")
FOTOS = os.path.join(PASTA, "fotos", "Conteúdo")
MUSICA = os.path.join(PASTA, "musica.mp3")
RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DESTINO = os.path.join(RAIZ, "docs", "video", "reels", "montagem-decoracao-3")
FPS, W, H = 24, 1080, 1920
BAT0, BAT = 0.0860, 0.50005
DURACAO = 151.795
N = int(DURACAO * FPS)                    # 3643 quadros
B_PANCADA, B_PAUSA, B_VOLTA, B_FIM = 32, 160, 168, 264
T_APAGA = (146.0, 151.4)                  # o fim apaga junto com a música
AMARELO, BRANCO = (0.96, 0.78, 0.12), (0.95, 0.95, 0.93)
_cache = {}


def qb(b):
    """O quadro da batida b (b pode ser fracionário: o quarto de batida é b + 0,25)."""
    return int(round((BAT0 + BAT * b) * FPS))


# ------------------------------------------------------------------------------------------- os temas
TEMAS = [(2, "Bases militares"), (2, "Ruas e metrô"), (2, "Ambulâncias e viaturas"), (2, "Hospitais"),
         (2, "Bombeiros, delegacias e presídios"), (2, "Aeroportos"),
         (3, "Indústria e energia"), (3, "Mineradoras"), (3, "Rodovias"), (3, "Obras, praças e barricadas"),
         (3, "Táxis, bicicletas e carroças")]
_AERO = r"esteira|raio_x$|raio_x_arr|bandejas|portico|balcao_do_portao|painel|monitor|placa_caida|placa_na_parede|" \
        r"placa_pendurada|carrinho|organizador|serpentina|fila_do_ultimo|saguao|check_in"
_BASE_S = r"_b_bau|_b_beliche|_b_partida|_b_paiol|_f_beliche|_f_paiol"
_C_AERO = r"caca|rebocador|_c_esteira|_k_|motor_no_berco|_i_pertences|_b_gerador|cena_atendimento|_b_barra"
_R2 = r"sirene|poste_de_descida|banca|abrigo|_c_tampa|calcada|estacao|catraca|maquina|guiche|sanfonado|delegacia_de_cima|" \
      r"poco|praca_pedra|rotatoria_pedra|portao_de_servico|_b_caixa"
_TAXI_R = r"taxi|mototaxi"


def tema(nome):
    """O índice do tema da foto (0 a 10), pelo nome do arquivo e pelo LEIA da decoração 3; None para as pranchas e as vitrines
    (as 'blocos' da 2B também são vitrines: os objetos em fila no asfalto)."""
    n = nome[:-4]
    if n.startswith("prancha") or "vitrine" in n or "_blocos_" in n:
        return None
    p = n.split("_")[0]
    if p == "d3b":
        return 0
    if p == "d3s":
        return 0 if re.search(_BASE_S, n) else 3
    if p == "d3r":
        if re.search(_R2, n):
            return 1
        if re.search(_TAXI_R, n):
            return 10
        return 8 if re.search(r"defensa|cruz|borracharia", n) else 9
    if p == "d3c":
        return 5 if re.search(_C_AERO, n) else 2
    if p == "d3a":
        return 5 if re.search(_AERO, n) else 4
    if p == "d3o":
        if re.search(r"peneiramento|pneu|bomba_de_drenagem", n):
            return 7
        return 8 if re.search(r"cerca|porteira", n) else 6
    if p.startswith("d3c3"):
        return 7 if re.search(r"escavadeira|_pa_|fora_de_estrada", n) else 10
    return None


_RODADA = re.compile(r"^d3[a-z]+\d*[a-z]?_(?:[a-n]_)?")
_ANGULO = re.compile(r"(_(?:de_)?cima|_outro_lado|_diagonal|_(?:de_)?lado|_(?:de_)?frente|_perto|_atras|_\d|_[bc]\d?)+$")


def familia(nome):
    """A família da foto: o objeto sem a rodada e sem o ângulo (os coretos, as sirenes, as tampas são uma família só)."""
    return _ANGULO.sub("", _RODADA.sub("", nome[:-4])).split("_")[0]


# as escolhas da conferência das folhas de contato (o agente, 01/11/2026): a foto que abre cada tema, as da introdução e as do fim
ABRE = {0: "d3b_queda_de_nariz_lado.png", 1: "d3r_praca_pedra.png", 2: "d3c_b_caminhao_na_baia.png",
        3: "d3s_b_farmacia_saqueada.png", 4: "d3a_garagem.png", 5: "d3c_c_caca_em_manutencao_1.png",
        6: "d3o_bobina_pendurada.png", 7: "d3c3b_escavadeira_carregando.png", 8: "d3r_defensa_seguindo_a_pista.png",
        9: "d3r_andaime_inteiro.png", 10: "d3c3_taxi_na_rua.png"}
INTRO = ["d3b_acampamento_desmontado.png", "d3r_e_sirene_da_torre.png", "d3a_saguao_sem_teto.png", "d3s_d_corredor_lotado.png",
         "d3c3_escavadeira_lado.png", "d3o_cerca_arrebentada.png", "d3r_coreto_parque.png", "d3c3b_vagao_por_dentro.png"]
FIM = ["d3a_fila_do_ultimo_voo.png", "d3b_rede_no_patio.png", "d3r_abrigo.png", "d3s_farmacia_interna.png",
       "d3c3e_carro_na_defensa_de_frente.png", "d3o_torre_de_peneiramento_2.png", "d3c3_carro_forte_arrombado_atras.png",
       "d3r_andaime_dois_niveis.png"]


def fotos_por_tema():
    """{tema: [famílias]} na ordem do vídeo; cada família é uma lista de fotos (as grandes partidas em pedaços de até 6)."""
    if "temas" in _cache:
        return _cache["temas"]
    nomes = sorted(n for n in os.listdir(FOTOS) if n.endswith(".png"))
    fora = set(INTRO) | set(FIM)
    por = {i: OrderedDict() for i in range(len(TEMAS))}
    for n in nomes:
        t = tema(n)
        if t is None or n in fora:
            continue
        por[t].setdefault(familia(n), []).append(n)
    out = {}
    for t, fams in por.items():
        lista = []
        for f in fams.values():
            for i in range(0, len(f), 6):
                lista.append(f[i:i + 6])
        abre = ABRE.get(t)
        if abre:
            for f in lista:
                if abre in f:
                    f.remove(abre)
            lista = [[abre]] + [f for f in lista if f]
        else:
            primeira = lista[0]
            lista = [[primeira[0]]] + ([primeira[1:]] if len(primeira) > 1 else []) + lista[1:]
        out[t] = lista
    _cache["temas"] = out
    return out


def _compassos(temas, total):
    """Os compassos de cada tema, proporcionais ao número de fotos, pelo maior resto (no mínimo 2)."""
    n = {t: sum(len(f) for f in fotos_por_tema()[t]) for t in temas}
    s = sum(n.values())
    ideal = {t: total * n[t] / s for t in temas}
    base = {t: max(2, int(ideal[t])) for t in temas}
    while sum(base.values()) < total:
        t = max(temas, key=lambda t: ideal[t] - base[t])
        base[t] += 1
    while sum(base.values()) > total:
        t = max((t for t in temas if base[t] > 2), key=lambda t: base[t] - ideal[t])
        base[t] -= 1
    return base


def _durações(fams, unidades):
    """As durações (em quartos de batida) das fotos das famílias, somando exatamente 'unidades'."""
    pesos, grade, fotos = [], [], []
    for f in fams:
        w = 2.0 if len(f) == 1 else (1.5 if len(f) == 2 else 1.0)
        for j, p in enumerate(f):
            fotos.append(p)
            pesos.append(w)
            grade.append(1 if len(f) >= 3 and j < len(f) - 1 else 2)   # a rajada fecha na meia batida
    tot = sum(pesos)
    pos, acum, out = 0, 0.0, []
    for k, (p, w, g) in enumerate(zip(fotos, pesos, grade)):
        acum += w
        alvo = unidades if k == len(fotos) - 1 else round(unidades * acum / tot / g) * g
        alvo = max(alvo, pos + 1)
        out.append((p, alvo - pos))
        pos = alvo
    assert pos == unidades, (pos, unidades)
    return out


def b_logo():
    """A batida em que o letreiro do fim entra: depois das fotos do fim (2 batidas cada, desde a queda)."""
    return B_FIM + 2 * len(FIM)


def linha_do_tempo():
    """Os trechos [(q0, q1, tipo, dados)] do vídeo inteiro, em ordem."""
    if "linha" in _cache:
        return _cache["linha"]
    b_intro = B_PANCADA - 2 * len(INTRO)                     # as fotos da introdução: 2 batidas cada, até a pancada
    seg = [(0, qb(b_intro), "logo", {"fim": False})]
    for k, p in enumerate(INTRO):
        seg.append((qb(b_intro + 2 * k), qb(b_intro + 2 * k + 2), "foto",
                    {"foto": p, "tema": None, "onda": None, "batida": True, "abre": k == 0, "intro": True}))
    for onda, b0, total in ((2, B_PANCADA, 32), (3, B_VOLTA, 24)):
        temas = [t for t in range(len(TEMAS)) if TEMAS[t][0] == onda]
        comp = _compassos(temas, total)
        b = b0
        for t in temas:
            fams = fotos_por_tema()[t]
            uni = 4 * 4 * comp[t]
            plano = [(fams[0][0], 8)] + _durações(fams[1:], uni - 8)
            u = 0
            for k, (p, d) in enumerate(plano):
                q0, q1 = qb(b + u / 4), qb(b + (u + d) / 4)
                seg.append((q0, q1, "foto", {"foto": p, "tema": t, "onda": onda, "batida": u % 4 == 0, "abre": k == 0,
                                             "bat": b + u / 4}))
                u += d
            b += 4 * comp[t]
        if onda == 2:
            seg.append((qb(B_PAUSA), qb(B_VOLTA), "pausa", {"foto": seg[-1][3]["foto"], "tema": seg[-1][3]["tema"]}))
    for k, p in enumerate(FIM):
        seg.append((qb(B_FIM + 2 * k), qb(B_FIM + 2 * k + 2), "foto",
                    {"foto": p, "tema": None, "onda": None, "batida": True, "abre": False, "fim": k}))
    seg.append((qb(b_logo()), N, "logo", {"fim": True}))
    for (a0, a1, *_), (b0_, *_) in zip(seg, seg[1:]):
        assert a1 == b0_, (a0, a1, b0_)
    _cache["linha"] = seg
    return seg


def trecho(q):
    seg = linha_do_tempo()
    lo, hi = 0, len(seg) - 1
    while lo < hi:
        m = (lo + hi + 1) // 2
        if seg[m][0] <= q:
            lo = m
        else:
            hi = m - 1
    return seg[lo]


# ------------------------------------------------------------------------------------------- as imagens
def _lru(chave, fazer, n=4):
    c = _cache.setdefault("lru", OrderedDict())
    if chave in c:
        c.move_to_end(chave)
        return c[chave]
    v = fazer()
    c[chave] = v
    while len(c) > n:
        c.popitem(last=False)
    return v


def _abre(nome):
    return Image.open(os.path.join(FOTOS, nome)).convert("RGB")


def fundo(nome):
    """A mesma foto cobrindo a tela inteira, desfocada, escurecida e um pouco sem cor (atrás da foto inteira)."""
    def fazer():
        im = _abre(nome)
        w, h = im.size
        s = max(270 / w, 480 / h)
        im = im.resize((math.ceil(w * s), math.ceil(h * s)), Image.BILINEAR)
        x0, y0 = (im.width - 270) // 2, (im.height - 480) // 2
        im = im.crop((x0, y0, x0 + 270, y0 + 480)).filter(ImageFilter.GaussianBlur(7)).resize((W, H), Image.BILINEAR)
        a = np.asarray(im, np.float32) / 255.0
        cinza = a.mean(-1, keepdims=True)
        return (cinza + (a - cinza) * 0.7) * 0.34
    return _lru(("fundo", nome), fazer)


def foto(nome, escala):
    """A foto na largura do vídeo vezes 'escala' (float RGB)."""
    larg = int(round(W * escala))
    def fazer():
        im = _abre(nome)
        alt = int(round(larg * im.height / im.width))
        return np.asarray(im.resize((larg, alt), Image.LANCZOS), np.float32) / 255.0
    return _lru(("foto", nome, larg), fazer, n=8)


def cola_foto(base, img, cy=960):
    h, w = img.shape[:2]
    x0, y0 = (W - w) // 2, cy - h // 2
    sx0, sy0 = max(0, -x0), max(0, -y0)
    dx0, dy0 = max(0, x0), max(0, y0)
    ww, hh = min(w - sx0, W - dx0), min(h - sy0, H - dy0)
    # a sombra embaixo da foto (a foto descola do fundo)
    sombra = slice(min(H, dy0 + hh), min(H, dy0 + hh + 26))
    base[sombra] *= np.linspace(0.55, 1.0, sombra.stop - sombra.start, dtype=np.float32)[:, None, None]
    base[dy0:dy0 + hh, dx0:dx0 + ww] = img[sy0:sy0 + hh, sx0:sx0 + ww]
    return base


def grao(img, q, forca=0.018):
    if "vinheta" not in _cache:
        yy, xx = np.mgrid[0:H, 0:W]
        r = np.hypot((xx - W / 2) / (W / 2), (yy - H / 2) / (H / 2))
        _cache["vinheta"] = (1.0 - 0.24 * np.clip(r - 0.5, 0, 1) ** 1.5)[..., None].astype(np.float32)
    g = np.random.default_rng(q).standard_normal((H // 2, W // 2, 1)).astype(np.float32)
    g = np.repeat(np.repeat(g, 2, 0), 2, 1)
    return np.clip(img * _cache["vinheta"] + g * forca, 0, 1)


def estatica(q):
    """O chiado da fita sem sinal (o começo)."""
    rng = np.random.default_rng(q * 31 + 7)
    e = rng.random((H // 4, W // 4, 1)).astype(np.float32)
    e = np.repeat(np.repeat(e, 4, 0), 4, 1)
    return np.repeat(e * 0.55 + 0.05, 3, -1)


# ------------------------------------------------------------------------------------------- os textos
def _quebra(texto, escala, larg_max=940):
    linhas, atual = [], ""
    for p in texto.split():
        prova = (atual + " " + p).strip()
        if atual and T.mascara_do_texto(prova).shape[1] * escala > larg_max:
            linhas.append(atual)
            atual = p
        else:
            atual = prova
    return linhas + [atual]


def textos_do_tema(t):
    """O texto do tema (branco, até 2 linhas) e a etiqueta da onda (amarela), em RGBA, guardados."""
    chave = ("tema", t)
    if chave not in _cache:
        onda, nome = TEMAS[t]
        linhas = [T.texto_rgba(s, 7, BRANCO) for s in _quebra(nome, 7)]
        _cache[chave] = (T.texto_rgba(f"Onda {onda}", 5, AMARELO, sombra=(0.30, 0.20, 0.0)), linhas)
    return _cache[chave]


def poe_textos(base, t, q, k, tremor=0.0):
    """A etiqueta da onda em y 330 e o texto do tema logo acima da foto (a base da última linha em y 548)."""
    onda, linhas = textos_do_tema(t)
    rng = np.random.default_rng(q * 13 + 5)
    dx = int(rng.integers(-40, 41) * tremor) if tremor > 0 else 0
    T.cola(base, onda, (W - onda.shape[1]) // 2, 330)
    y = 548 - sum(l.shape[0] + 8 for l in linhas) + 8
    for l in linhas:
        T.cola(base, l, (W - l.shape[1]) // 2 + dx, y, opacidade=min(1.0, (k + 1) / 2.0))
        y += l.shape[0] + 8
    return base


def texto_intro():
    if "intro_txt" not in _cache:
        _cache["intro_txt"] = T.texto_rgba("Decoração · parte 3", 7, AMARELO, sombra=(0.30, 0.20, 0.0))
    return _cache["intro_txt"]


# ------------------------------------------------------------------------------------------- o letreiro (o do Trailer 3)
def letreiro(q, fim):
    """A caveira na frente do símbolo nuclear pulsando na batida, MINECRAFT, DEVILS DEN com o sangue, 'Decoração · parte 3'
    inclinado e, no fim, 'Em desenvolvimento'. O fundo: a foto da abertura (ou da última do fim), escura."""
    q0 = qb(b_logo()) if fim else qb(2)
    i = max(0, q - q0)
    ref = (FIM[-1] if FIM else None) if fim else (INTRO[0] if INTRO else None)
    base = (fundo(ref) * 0.55).copy() if ref else np.zeros((H, W, 3), np.float32)
    t = q / FPS
    pulso = math.exp(-(((t - BAT0) % BAT) / BAT) * 6.0)
    if "trifolio" not in _cache:
        _cache["trifolio"] = T.simbolo_radioativo(560)
    entra = min(1.0, (i + 1) / 3.0)
    esc = 1.18 - 0.18 * (1 - (1 - min(1.0, i / 6.0)) ** 3)
    tri = Image.fromarray((_cache["trifolio"] * 255).astype(np.uint8), "RGBA").rotate(-i * 0.35, Image.BICUBIC)
    tri = P._escala_rgba(np.asarray(tri, np.float32) / 255.0, esc)
    cy = 590
    halo = P._brilho(tri, 26, 0.55 + 0.45 * pulso, (1.0, 0.8, 0.2), chave=("d3", 26, round(esc, 4)))
    T.cola(base, halo, (W - halo.shape[1]) // 2, cy - halo.shape[0] // 2, opacidade=entra)
    T.cola(base, tri, (W - tri.shape[1]) // 2, cy - tri.shape[0] // 2, opacidade=entra)
    verde = (0.30 + 0.5 * pulso, 1.0, 0.20 + 0.3 * pulso)
    cav = P._escala_rgba(T.caveira_rgba(14, olho=verde), esc)
    T.cola(base, cav, (W - cav.shape[1]) // 2, cy - cav.shape[0] // 2 + 20, opacidade=entra)

    def surge(atraso, dur=4.0):
        return min(1.0, max(0.0, (i - atraso) / dur))
    if "minecraft" not in _cache:
        _cache["minecraft"] = T.texto_rgba("MINECRAFT", 11, (0.95, 0.95, 0.93))
        t2 = T.texto_rgba("DEVILS DEN", 16, (0.70, 0.04, 0.06), sombra=(0.16, 0.0, 0.0))
        _cache["devils"] = (t2, T.gotas(T.mascara_do_texto("DEVILS DEN"), 16, n=13))
        s = T.texto_rgba("Decoração · parte 3", 7, AMARELO, sombra=(0.30, 0.20, 0.0))
        _cache["sub"] = np.asarray(Image.fromarray((s * 255).astype(np.uint8), "RGBA").rotate(5, Image.BICUBIC, expand=True),
                                   np.float32) / 255
        _cache["dev"] = T.texto_rgba("Em desenvolvimento", 5, (0.93, 0.93, 0.90))
    t1 = _cache["minecraft"]
    T.cola(base, t1, (W - t1.shape[1]) // 2, 905, opacidade=surge(2))
    t2, gs = _cache["devils"]
    camada = np.zeros((H, W, 4), np.float32)
    x2, y2 = (W - t2.shape[1]) // 2, 1005
    camada[y2:y2 + t2.shape[0], x2:x2 + t2.shape[1]] = t2
    T.desenha_gotas(camada, (x2, y2), gs, 16, min(1.0, max(0.0, (i - 6) / 70.0)))
    camada[..., 3] *= surge(4)
    T.cola(base, camada, 0, 0)
    s = _cache["sub"]
    T.cola(base, s, (W - s.shape[1]) // 2, 1236, opacidade=surge(12))
    if fim:
        d = _cache["dev"]
        T.cola(base, d, (W - d.shape[1]) // 2, 1370, opacidade=surge(30, 8))
    return base


# ------------------------------------------------------------------------------------------- os efeitos
def efeitos(q, seg):
    """(vhs, corte, clarão, empurrão) do quadro: o VHS forte na introdução, na pausa e no fim; nos temas, a falha na entrada de
    cada tema, um compasso de VHS a cada 4 (o 2º) e um clarão a cada 4 (o 1º); o empurrão curto em cada corte."""
    q0, q1, tipo, d = seg
    k = q - q0
    if tipo == "logo":
        return (0.0, 0.0, 0.0, 0.0)
    if tipo == "pausa":
        u = k / max(1, q1 - q0)
        return (0.7 + 0.3 * u, 0.25 + 0.6 * abs(math.sin(k * 0.45)), 0.0, 0.0)
    if d.get("intro"):
        return (0.85, (1.0 if d["abre"] else 0.6) * math.exp(-k / 2.5), 0.0, 0.05 * math.exp(-k / 3.0))
    if "fim" in d:
        u = (q - qb(B_FIM)) / max(1, qb(b_logo()) - qb(B_FIM))
        return (0.3 + 0.6 * u, 0.5 * math.exp(-k / 3.0), 0.0, 0.03 * math.exp(-k / 3.0))
    empurra = (0.045 if d["batida"] else 0.018) * math.exp(-k / 2.2)
    if d["abre"]:
        return (1.0 if k < 6 else 0.0, max(0.0, 1.0 - k / 6.0), 0.0, 0.06 * math.exp(-k / 2.5))
    b0 = B_PANCADA if d["onda"] == 2 else B_VOLTA
    comp = int((d["bat"] - b0) // 4)                         # o compasso em que a foto começa (contado do começo da onda)
    dq = q - qb(b0 + 4 * comp)                               # quadros desde o começo desse compasso
    if comp % 4 == 2 and 0 <= dq < 12:
        return (0.85, 0.8 * math.exp(-dq / 3.0), 0.0, empurra)
    if comp % 4 == 0 and d["bat"] == b0 + 4 * comp and 0 <= dq < 5:
        return (0.0, 0.0, 0.6 * math.exp(-dq / 1.4), empurra)
    return (0.0, 0.0, 0.0, empurra)


# ------------------------------------------------------------------------------------------- o quadro
def quadro(q):
    seg = trecho(q)
    q0, q1, tipo, d = seg
    k = q - q0
    vhs, corte, clarao, empurra = efeitos(q, seg)
    if tipo == "logo":
        if not d["fim"] and q < qb(2):
            img = P.vhs(estatica(q), q, 1.0, 1.0, semente=9)
        else:
            img = letreiro(q, d["fim"])
            if not d["fim"] and q < qb(4):
                u = (q - qb(2)) / (qb(4) - qb(2))
                img = img * u + estatica(q) * (1 - u)
                img = P.vhs(img, q, 1.0, 1.0 - u, semente=9)
            else:
                img = P.vhs(img, q, 0.45, 0.0, semente=9)
            img = grao(img, q)
        if d["fim"]:
            t = q / FPS
            img = img * (1.0 - min(1.0, max(0.0, (t - T_APAGA[0]) / (T_APAGA[1] - T_APAGA[0]))))
        return P._com_marca(np.clip(img, 0, 1))
    nome = d["foto"]
    if tipo == "pausa":
        k_ultimo = 99
        img = cola_foto(fundo(nome).copy(), foto(nome, 1.13))
        cinza = img.mean(-1, keepdims=True)
        u = k / max(1, q1 - q0)
        img = (cinza + (img - cinza) * (1 - 0.6 * u)) * (1 - 0.25 * u)
        img = grao(img, q)
        if d["tema"] is not None:
            img = poe_textos(img, d["tema"], q, k_ultimo)
        img = P.vhs(img, q, vhs, corte, semente=11)
        if q >= qb(B_PAUSA + 4):
            t3 = _cache.setdefault("onda3", T.texto_rgba("Onda 3", 12, AMARELO, sombra=(0.30, 0.20, 0.0)))
            pisca = 1.0 if (q // 3) % 4 else 0.35
            T.cola(img, t3, (W - t3.shape[1]) // 2, 960 - t3.shape[0] // 2, opacidade=pisca)
        return P._com_marca(np.clip(img, 0, 1))
    dur = q1 - q0
    esc = 1.10 + 0.025 * (k / max(1, dur)) + empurra          # 10% maior que a largura: as bordas saem, a foto enche a tela
    img = cola_foto(fundo(nome).copy(), foto(nome, round(esc, 3)))
    img = grao(img, q)
    texto_antes = d["abre"] and k < 6
    if d.get("intro") or "fim" in d:
        if d.get("intro"):
            t = texto_intro()
            T.cola(img, t, (W - t.shape[1]) // 2, 548 - t.shape[0])
    elif texto_antes:
        img = poe_textos(img, d["tema"], q, k, tremor=max(0.0, 1.0 - k / 5.0))
    if vhs > 0:
        img = P.vhs(img, q, vhs, corte, semente=5)
    if clarao > 0:
        img = img + (1.0 - img) * clarao
    if d.get("tema") is not None and not texto_antes:
        img = poe_textos(img, d["tema"], q, 99)
    return P._com_marca(np.clip(img, 0, 1))


# ------------------------------------------------------------------------------------------- os comandos
def mapa():
    seg = linha_do_tempo()
    usadas = [s[3]["foto"] for s in seg if s[2] == "foto"]
    print(f"{N} quadros ({N / FPS:.2f} s); {len(usadas)} fotos ({len(set(usadas))} diferentes)")
    atual = None
    for q0, q1, tipo, d in seg:
        chave = (tipo, d.get("tema"), bool(d.get("intro")), "fim" in d)
        if chave != atual:
            atual = chave
            fotos_t = [s for s in seg if s[2] == "foto" and (s[2], s[3].get("tema"), bool(s[3].get("intro")), "fim" in s[3]) == chave]
            if tipo == "foto" and d.get("tema") is not None:
                durs = [s[1] - s[0] for s in fotos_t]
                print(f"  {q0 / FPS:6.2f} s  {TEMAS[d['tema']][1]:<36} {len(fotos_t):3d} fotos  "
                      f"{(fotos_t[-1][1] - q0) / FPS:5.1f} s  quadros por foto: mín {min(durs)} méd {sum(durs) / len(durs):.1f} máx {max(durs)}")
            else:
                fim = d["fim"] if tipo == "logo" else "fim" in d
                print(f"  {q0 / FPS:6.2f} s  {tipo}{' intro' if d.get('intro') else ''}{' fim' if fim else ''}")
    nomes = sorted(n for n in os.listdir(FOTOS) if n.endswith(".png") and tema(n) is not None)
    faltam = sorted(set(nomes) - set(usadas))
    print("fotos de cena fora do vídeo:", len(faltam), faltam[:10])


def folhas_de_fotos():
    """As fotos na ordem do vídeo, 8 por linha, com o nome e a duração em quadros; uma folha por tema (e a da introdução e do fim)."""
    pasta = os.path.join(PASTA, "folhas")
    os.makedirs(pasta, exist_ok=True)
    grupos = OrderedDict()
    for q0, q1, tipo, d in linha_do_tempo():
        if tipo != "foto":
            continue
        g = "intro" if d.get("intro") else ("fim" if "fim" in d else f"{d['tema']:02d}")
        grupos.setdefault(g, []).append((d["foto"], q1 - q0))
    tw, th, col = 200, 125, 8
    for g, itens in grupos.items():
        lin = math.ceil(len(itens) / col)
        folha = Image.new("RGB", (col * tw, lin * (th + 14) + 20), (20, 20, 20))
        dr = ImageDraw.Draw(folha)
        titulo = g if not g.isdigit() else TEMAS[int(g)][1]
        dr.text((4, 4), f"{titulo} ({len(itens)})", fill=(255, 220, 60))
        for k, (n, d) in enumerate(itens):
            im = _abre(n).resize((tw, th), Image.BILINEAR)
            x, y = (k % col) * tw, 20 + (k // col) * (th + 14)
            folha.paste(im, (x, y))
            dr.text((x + 2, y + th), f"{n[:-4][:26]} {d}", fill=(200, 200, 200))
        folha.save(os.path.join(pasta, f"folha_{g}.jpg"), quality=82)
    print("folhas em", pasta, list(grupos))


def testes(qs):
    pasta = os.path.join(PASTA, "teste")
    os.makedirs(pasta, exist_ok=True)
    ims = []
    for q in qs:
        img = quadro(q)
        P.gravar(img, os.path.join(pasta, f"q_{q:04d}.png"))
        ims.append(Image.fromarray((img * 255).astype(np.uint8)).resize((270, 480), Image.BILINEAR))
    col = min(6, len(ims))
    lin = math.ceil(len(ims) / col)
    folha = Image.new("RGB", (col * 270, lin * 480), (0, 0, 0))
    for k, im in enumerate(ims):
        folha.paste(im, ((k % col) * 270, (k // col) * 480))
    folha.save(os.path.join(pasta, "folha_teste.jpg"), quality=85)
    print("ok", os.path.join(pasta, "folha_teste.jpg"))


def _gera(q):
    return q, (np.clip(quadro(q), 0, 1) * 255 + 0.5).astype(np.uint8).tobytes()


def render():
    import multiprocessing as mp
    import time
    os.makedirs(DESTINO, exist_ok=True)
    com = os.path.join(DESTINO, "montagem-decoracao-3.mp4")
    sem = os.path.join(DESTINO, "montagem-decoracao-3-sem-musica.mp4")
    previa = os.path.join(PASTA, "previa_540x960.mp4")
    linha_do_tempo()
    cmd = ["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-",
           "-i", MUSICA, "-map", "0:v", "-map", "1:a", "-c:v", "libx264", "-preset", "medium", "-crf", "21", "-maxrate", "16M",
           "-bufsize", "32M", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "192k", "-t", f"{N / FPS:.3f}",
           "-movflags", "+faststart", com]
    ff = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    t0 = time.time()
    with mp.Pool(max(2, (os.cpu_count() or 4) - 1)) as pool:
        for k, (q, dados) in enumerate(pool.imap(_gera, range(N), chunksize=6)):
            ff.stdin.write(dados)
            if k % 240 == 0:
                print(f"  quadro {q} de {N} ({time.time() - t0:.0f} s)", flush=True)
    ff.stdin.close()
    ff.wait()
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", com, "-map", "0:v", "-c", "copy", "-movflags", "+faststart", sem], check=True)
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", com, "-vf", "scale=540:960", "-c:v", "libx264", "-crf", "27",
                    "-c:a", "aac", "-b:a", "128k", "-movflags", "+faststart", previa], check=True)
    print(f"pronto em {time.time() - t0:.0f} s:", com, sem, previa)


def main():
    a = sys.argv[1:]
    if not a or a[0] == "mapa":
        mapa()
    elif a[0] == "fotos":
        folhas_de_fotos()
    elif a[0] == "teste":
        testes([int(x) for x in a[1:]])
    elif a[0] == "render":
        render()
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
