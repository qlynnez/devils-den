# -*- coding: utf-8 -*-
"""A LOCOMOTIVA diesel-elétrica (M4A1b): a de manobra e linha ("road switcher"), com a cabine numa ponta, o nariz curto na
frente dela e o capô comprido atrás; dois truques C-C (três eixos motores cada). 304 x 46 x 68 px de corpo (19,0 x 2,9 x
4,25 m), 320 px de engate a engate (20,0 m). O chão do modelo (y = 0) é o TOPO DO TRILHO (lab/veiculos/_trem.py).

Duas cores (o estudo dos trens, 2.3: a "companhia" de cada linha, Pinturas.locomotiva): a cor 1 no capô, no nariz e na
cabine; a cor 2 nas longarinas do estrado, na faixa de baixo do capô e no teto da cabine. O capô tem as portas de inspeção
desenhadas (as juntas a cada 24 px) e, atrás, a grade do radiador e os dois ventiladores; no teto, a chaminé e a caixa do
freio dinâmico. Por baixo: o tanque de diesel entre os truques. As pontas: o limpa-trilhos e a ponta do estrado com as faixas
de alerta, os degraus e os engates. Os corrimãos dos passadiços, amarelos.

Abre: as duas portas da cabine (porta_esquerda e porta_direita, a dobradiça na frente). Os acessórios: a antena, a buzina
e o quebra-sol. Os amassados: os lados, o teto leve e a frente (leve e batida: _trem.frente_da_locomotiva).
Sem número, sem letreiro, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

M = tr.MEIO
Z0, Z1 = -152, 152          # as cabeceiras
Y_ESTRADO, Y_PASSADICO = 16, 24
CAPO = 16                   # a meia largura do capô e do nariz (os passadiços de 6 px dos dois lados)
Z_NARIZ = (-147, -128)
Z_CABINE = (-128, -92)
Z_CAPO = (-92, 148)
Z_RADIADOR = 100            # daqui para trás, a grade do radiador
Y_CAPO = 62
Y_TETO = 68
TRUQUES = (-104, 104)
EIXOS = (-30, 0, 30)
RAIO = 8                    # a roda de 1,0 m
AMARELO = "cor:B8A040"      # os corrimãos

META = {
    "tipo": "LOCOMOTIVA",
    "categoria": "TREM",
    "comprimento": 304,
    "largura": 46,
    "passo": 320,
    "truque": TRUQUES[1],
    "raio": RAIO,
    "portas": 3,
    "abertura": 0.0,
    "massa": 120.0,
    "eixoFrente": -104,
    "eixoTras": 104,
    "fundoSemRodas": 3,
    "perfil": [[-152, -147, 24], [-147, -128, 46], [-128, -92, 68], [-92, 152, 62]],
    "extras": {"antena": 0.6, "buzina": 0.8, "quebra_sol": 0.4},
    "amassa": True,
}


def estrado(m):
    """O estrado: as longarinas de 8 px (cor 2), os passadiços (as tiras dos lados do capô), as pontas com as faixas de
    alerta, o limpa-trilhos, os degraus dos cantos e os engates."""
    for lado, s, _ in tr.lados():
        tr.painel(m, "longarina", s * M, Y_ESTRADO, Y_PASSADICO, Z0 + 2, Z1 - 2, "pintura2", lado, passo=150, zona=None, uv="loco/longarina")
        xa, xb = sorted((s * CAPO, s * M))
        tr.chapa(m, f"passadico_{lado}", xa, xb, Y_PASSADICO, Z0 + 2, Z1 - 2, tr.PRETO, passo=150, uv="loco/passadico")
    # as plataformas das pontas (entre os passadiços), na frente do nariz e atrás do capô, e o fundo delas
    tr.chapa(m, "plataforma_f", -CAPO, CAPO, Y_PASSADICO, Z0 + 2, Z_NARIZ[0], tr.PRETO)
    tr.chapa(m, "plataforma_t", -CAPO, CAPO, Y_PASSADICO, Z_CAPO[1], Z1 - 2, tr.PRETO)
    # o fundo fica a FOLGA acima do pé das longarinas: no plano delas ficam o topo do tanque, dos reservatórios, dos piões e
    # das rodas dos truques (o tanque não tem a face de baixo: por ela se via o topo dele brigando com o fundo)
    tr.chapa(m, "fundo", -M, M, Y_ESTRADO + tr.FOLGA, Z0 + 2, Z1 - 2, tr.PRETO, passo=150)
    for z, s, nome, zona in ((Z0, -1, "f", "frente"), (Z1, 1, "t", "traseira")):
        za, zb = sorted((z, z - s * 2))
        tr.cubo(m, f"ponta_{nome}", (-M, Y_ESTRADO, za), (M, Y_PASSADICO, zb), tr.ALERTA, zona=zona, uv="loco/ponta")
        # o limpa-trilhos (o "para-choque" da locomotiva para os amassados: lab/amassados.py, classe)
        tr.cubo(m, f"para_choque_{nome}", (-M + 2, 3, za), (M - 2, Y_ESTRADO, zb), tr.ALERTA, zona=zona, uv="loco/limpa")
    tr.escadas(m, Z0, Z1, 4, Y_PASSADICO - 1, recuo=3)
    tr.engates(m, Z0, Z1)


def nariz(m):
    za, zb = Z_NARIZ
    tr.cubo(m, "nariz", (-CAPO, Y_PASSADICO, za), (CAPO, 45, zb), "pintura", zona="frente")
    tr.cubo(m, "nariz_chapa", (-CAPO, 45, za), (CAPO, 46, zb), "pintura", zona="frente")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 4, s * 10))
        tr.cubo(m, f"farol_{lado}", (xa, 37, za - 0.5), (xb, 42, za), "farol", zona="frente")


def cabine(m):
    za, zb = Z_CABINE
    # a frente: a chapa de baixo (aparece dos lados do nariz), o para-brisa de duas folhas, a testeira
    # o pé das peças que ficam em cima do passadiço é "nada" (no plano dele; embaixo, o estrado é fechado)
    tr.cubo(m, "cabine_frente", (-M, Y_PASSADICO, za), (M, 46, za + 1), "pintura", {"s": "interior", "b": "nada"}, zona="frente")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 1, s * (M - 1)))
        tr.cubo(m, f"para_brisa_{lado}", (xa, 46, za + 0.5), (xb, 60, za + 0.5), "vidro", zona="frente")
        xa, xb = sorted((s * (M - 1), s * M))
        tr.cubo(m, f"coluna_a_{lado}", (xa, 46, za), (xb, 60, za + 1), "pintura", zona="frente", uv="loco/coluna_a")
    tr.cubo(m, "coluna_meio", (-1, 46, za), (1, 60, za + 1), "pintura", zona="frente")
    tr.cubo(m, "testeira", (-M, 60, za), (M, Y_TETO - 1, za + 1), "pintura", {"s": "interior"}, zona="frente")
    # os lados: a chapa de baixo, a janela da frente (com as colunas), a de cima; a porta atrás (dobradiça na frente dela)
    zp0, zp1 = -110, -96
    for lado, s, zona in tr.lados():
        xf = -M if s < 0 else M
        x0 = -M if s < 0 else M - 1
        dentro = {"l" if s < 0 else "o": "interior"}
        tr.cubo(m, f"cabine_baixo_{lado}", (x0, Y_PASSADICO, za + 1), (x0 + 1, 46, zp0), "pintura", dict(dentro, b="nada"), zona=zona)
        tr.cubo(m, f"cabine_alto_{lado}", (x0, 60, za + 1), (x0 + 1, Y_TETO - 1, zp0), "pintura", dentro, zona=zona)
        for k, (c0, c1) in enumerate(((za + 1, za + 3), (zp0 - 2, zp0))):
            tr.cubo(m, f"cabine_coluna_{lado}{k}", (x0, 46, c0), (x0 + 1, 60, c1), "pintura", zona=zona, uv="loco/coluna_lado")
        xv = xf + (0.5 if s < 0 else -0.5)
        tr.cubo(m, f"cabine_janela_{lado}", (xv, 46, za + 3), (xv, 60, zp0 - 2), "vidro")
        tr.cubo(m, f"cabine_tras_{lado}", (x0, Y_PASSADICO, zp1), (x0 + 1, Y_TETO - 1, zb), "pintura", dict(dentro, b="nada"), zona=zona)
        # a porta
        g = "porta_esquerda" if s < 0 else "porta_direita"
        m.grupo(g, (xf, 44, zp0))
        tr.cubo(m, f"porta_baixo_{lado}", (x0, Y_PASSADICO, zp0), (x0 + 1, 48, zp1), "pintura", dict(dentro, b="nada"), g, zona=zona)
        tr.cubo(m, f"porta_alto_{lado}", (x0, 60, zp0), (x0 + 1, Y_TETO - 1, zp1), "pintura", dentro, g, zona=zona)
        for k, (c0, c1) in enumerate(((zp0, zp0 + 2), (zp1 - 2, zp1))):
            tr.cubo(m, f"porta_coluna_{lado}{k}", (x0, 48, c0), (x0 + 1, 60, c1), "pintura", None, g, zona=zona, uv="loco/porta_coluna")
        tr.cubo(m, f"porta_vidro_{lado}", (xv, 48, zp0 + 2), (xv, 60, zp1 - 2), "vidro", None, g)
    # o fundo da cabine entre as chapas dos lados (passando por elas, as faces de fora dos cantos brigavam)
    tr.cubo(m, "cabine_fundo", (-M + 1, Y_PASSADICO, zb - 1), (M - 1, Y_TETO - 1, zb), "pintura", {"n": "interior", "b": "nada"})
    tr.cubo(m, "cabine_teto", (-M, Y_TETO - 1, za), (M, Y_TETO, zb), "pintura2", {"b": "interior"}, zona="teto")
    # dentro: o console e as duas poltronas (aparecem pelas janelas e pela porta aberta)
    tr.cubo(m, "console", (-M + 2, Y_PASSADICO, za + 1), (M - 2, 42, za + 7), "interior", {"b": "nada"})
    tr.cubo(m, "poltrona_e", (-19, Y_PASSADICO, za + 14), (-9, 38, za + 22), "banco", {"b": "nada"})
    tr.cubo(m, "encosto_e", (-19, 38, za + 20), (-9, 50, za + 23), "banco")
    tr.cubo(m, "poltrona_d", (9, Y_PASSADICO, za + 14), (19, 38, za + 22), "banco", {"b": "nada"})
    tr.cubo(m, "encosto_d", (9, 38, za + 20), (19, 50, za + 23), "banco")


def capo(m):
    """O capô comprido: os lados (as portas de inspeção desenhadas e a faixa de baixo na cor 2; atrás, a grade do radiador),
    o teto em chapas, a chaminé, a caixa do freio dinâmico, os ventiladores do radiador e o fundo com os faróis de trás."""
    za, zb = Z_CAPO
    for lado, s, zona in tr.lados():
        xf = -CAPO if s < 0 else CAPO
        tr.painel(m, "capo", xf, 30, Y_CAPO, za, Z_RADIADOR, "juntas:24", lado, passo=64, uv="loco/capo")
        tr.painel(m, "capo_faixa", xf, Y_PASSADICO, 30, za, Z_RADIADOR, "pintura2", lado, passo=96, uv="loco/capo_faixa")
        # o radiador para no fundo do capô (o lado do fundo, no plano dele, brigava com a ponta do radiador)
        tr.painel(m, "radiador", xf, 30, Y_CAPO, Z_RADIADOR, zb - 1, "motor", lado, passo=48, uv="loco/radiador")
        tr.painel(m, "radiador_faixa", xf, Y_PASSADICO, 30, Z_RADIADOR, zb - 1, "pintura2", lado, passo=48, uv="loco/radiador_faixa")
    tr.chapa(m, "capo_teto", -CAPO, CAPO, Y_CAPO, za, zb, "juntas:16", passo=48, zona="teto")
    # o que fica em cima do teto do capô: o pé, no plano dele, é "nada"
    tr.cubo(m, "chamine", (-3, Y_CAPO, -66), (3, 66, -56), tr.PRETO, {"b": "nada"})
    tr.cubo(m, "freio_dinamico", (-12, Y_CAPO, -44), (12, 64, -12), "pintura", {"c": "grade_aco", "b": "nada"})
    for k, z in enumerate((106, 126)):
        tr.cubo(m, f"ventilador_{k}", (-11, Y_CAPO, z), (11, 63.5, z + 18), tr.PRETO, {"c": "grade_aco", "b": "nada"}, uv="loco/ventilador")
    # o topo do fundo do capô fica embaixo do teto do capô
    tr.cubo(m, "capo_fundo", (-CAPO, Y_PASSADICO, zb - 1), (CAPO, Y_CAPO, zb), "pintura", {"n": "motor", "c": "nada"}, zona="traseira")
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 4, s * 9))
        tr.cubo(m, f"farol_t_{lado}", (xa, 52, zb), (xb, 56, zb + 0.5), "farol", uv="loco/farol_t")
        xa, xb = sorted((s * 11, s * 14))
        tr.cubo(m, f"lanterna_t_{lado}", (xa, 44, zb), (xb, 47, zb + 0.5), "lanterna", uv="loco/lanterna_t")


def corrimao(m):
    """Os corrimãos dos passadiços: o tubo a 0,9 m do piso e os balaústres a cada 40 px (amarelos)."""
    for lado, s, _ in tr.lados():
        x0 = -M + 1 if s < 0 else M - 2
        tr.seg(m, f"corrimao_{lado}", (x0, 37, Z_CABINE[1]), (x0 + 1, 38, Z_CAPO[1] + 2), AMARELO, None, passo=124, uv="loco/corrimao")
        for k, z in enumerate(range(Z_CABINE[1] + 16, Z_CAPO[1] + 2, 40)):
            tr.cubo(m, f"balaustre_{lado}{k}", (x0, Y_PASSADICO, z), (x0 + 1, 37, z + 1), AMARELO, {"b": "nada"}, uv="loco/balaustre")
        # o da frente, nos cantos da plataforma do nariz
        tr.cubo(m, f"balaustre_f_{lado}", (x0, Y_PASSADICO, Z0 + 3), (x0 + 1, 38, Z0 + 4), AMARELO, {"b": "nada"}, uv="loco/balaustre_f")
        tr.cubo(m, f"corrimao_f_{lado}", (x0, 37, Z0 + 4), (x0 + 1, 38, Z_NARIZ[0]), AMARELO, uv="loco/corrimao_f")


def tanque(m):
    """O tanque de diesel entre os truques e os dois reservatórios de ar do lado dele."""
    tr.seg(m, "tanque", (-18, 4, -56), (18, Y_ESTRADO, 56), tr.PRETO, {"b": "nada"}, passo=56)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 18, s * 21))
        tr.seg(m, f"reservatorio_{lado}", (xa, 10, -40), (xb, Y_ESTRADO, 40), "cor:6A6A66", None, passo=80, uv="loco/reservatorio")


def extras(m):
    m.grupo("extra_buzina", (0, Y_TETO, -112))
    tr.cubo(m, "buzina_base", (-3, Y_TETO, -114), (3, Y_TETO + 1, -108), tr.PRETO, None, "extra_buzina")
    # as duas cornetas, lado a lado, viradas para a frente
    for k, x in enumerate((-2.5, 0.5)):
        tr.cubo(m, f"buzina_{k}", (x, Y_TETO + 1, -116), (x + 2, Y_TETO + 3, -109), "aco", None, "extra_buzina")
    m.grupo("extra_antena", (12, Y_TETO, -100))
    tr.cubo(m, "antena_base", (10, Y_TETO, -102), (14, Y_TETO + 1, -98), tr.PRETO, None, "extra_antena")
    tr.cubo(m, "antena", (11.5, Y_TETO + 1, -100.5), (12.5, Y_TETO + 10, -99.5), "aco_escuro", None, "extra_antena")
    m.grupo("extra_quebra_sol", (0, 60, Z_CABINE[0]))
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 1, s * (M - 1)))
        tr.cubo(m, f"quebra_sol_{lado}", (xa, 60, Z_CABINE[0] - 3), (xb, 61, Z_CABINE[0]), tr.PRETO, None, "extra_quebra_sol")


def modelo():
    m = tr.gc.Modelo("locomotiva", lado=512)
    tr.preparar(m, dict(tr.TREM, frente=("normal", "leve", "parede")), vidro=True)
    m.frente_propria = tr.frente_da_locomotiva
    estrado(m)
    nariz(m)
    cabine(m)
    capo(m)
    corrimao(m)
    tanque(m)
    for k, zc in enumerate(TRUQUES):
        tr.truque(m, k, zc, EIXOS, RAIO, motor=True, y_topo=Y_ESTRADO)
    tr.gc.grupos_vazios(m, "porta_malas", "rodas", "aros")
    extras(m)
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
