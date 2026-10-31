# -*- coding: utf-8 -*-
"""A PÁ CARREGADEIRA DE RODAS (a decoração parte 3, a onda 3, a frente 3C, 31/10/2026; a linha `pa_carregadeira` da lista, IN 38 ⚑: fecha o
ciclo da mina, a pilha e a expedição). Proposta do agente; a palavra final é a foto no jogo. Nenhuma letra nem nome de marca; o número da
frota pintado atrás, no contrapeso (a resposta 1 do dono).

- O CORPO DE TRÁS (fixo): o chassi, a CABINE no meio (os vidros em volta), o capô do motor com as grades, o CONTRAPESO atrás com as faixas
  de alerta, o eixo de trás (as rodas no grupo "rodas");
- a FRENTE ARTICULADA (o grupo "articulada", que gira em volta da junta do meio, à vista: a base 9, Mecanismo.Base9.articulacao): o chassi
  da frente, o eixo da frente (as rodas no "rodas_frente"; a da frente esquerda no "falta_0": a pá SEM UMA RODA), os dois BRAÇOS
  ("junta_lanca", com o pivô alto na frente da cabine) com os cilindros, e a CAÇAMBA larga e rasa de lâmina reta ("junta_cacamba", na
  ponta dos braços; a caçamba mesmo no "falta_1": a pá SEM A CAÇAMBA). No arquivo, os braços em linha reta para a frente, girados -30 graus
  (a caçamba no chão) e a caçamba +30 (de nível): o jogo soma a junta do Mecanismo por cima;
- os ACESSÓRIOS (a chance da ficha é 0: quem liga é o lugar, NaMineradora3C): a CARGA de brita na caçamba (o "carga"), o CALÇO de madeira
  debaixo do eixo da roda que falta (o "pneu_calco") e o NÚMERO DA FROTA atrás (as dezenas "frota_d0" a "frota_d9" e as unidades "frota_u0" a
  "frota_u9").

Medidas: o corpo 100 x 48 px (6,3 x 3 m) com as rodas de raio 13 (1,6 m); com a caçamba, 8,5 m; a cabine a 56 px (3,5 m). A colisão é a
do corpo (os braços e a caçamba são só desenho: foraDaCaixa). Não amassa. Não tem portas.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

L = 50
JUNTA_Z = -6                 # a junta do meio
PIVO_ARTICULADA = (0, 0, JUNTA_Z)
PIVO_BRACOS = (0, 36, -14)
L_BRACOS = 56
PIVO_CACAMBA = (0, 36, -14 - L_BRACOS)
ROT_BRACOS = -30.0
ROT_CACAMBA = 30.0
RAIO = 13
LARGURA_RODA = 9
X_RODA = 19.5
EIXO_FRENTE = -32
EIXO_TRAS = 26
TINTA = "2E2C28"
FORA = 0.3

META = {
    "tipo": "PA_CARREGADEIRA",
    "categoria": "MAQUINA",
    "comprimento": 2 * L,
    "largura": 48,
    "perfil": [[-L, -6, 2 * RAIO + 2], [-6, 18, 56], [18, L, 40]],
    "alturaMaxima": 56,
    "eixoFrente": EIXO_FRENTE,
    "eixoTras": EIXO_TRAS,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 24.0,
    "amassa": False,
    "fundoSemRodas": 0,
    "foraDaCaixa": ["junta_lanca"],
    # a carga fica na caçamba (só desenho): não sobe o perfil
    "perfilExtras": {"carga": [-L, -6, 2 * RAIO + 2]},
    "extras": dict({"carga": 0.0, "pneu_calco": 0.0}, **{f"frota_{p}{d}": 0.0 for p in "du" for d in range(10)}),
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


def roda(m, nome, z, x_meio, grupo, grupo_aro):
    """Um pneu grande (a banda e o flanco com o aro) e o aro sem o pneu (o jogo mostra um ou o outro)."""
    xa, xb = x_meio - LARGURA_RODA / 2, x_meio + LARGURA_RODA / 2
    m.cubo(nome, (xa, 0, z - RAIO), (xb, 2 * RAIO, z + RAIO), "pneu", faces={"l": "roda", "o": "roda"}, grupo=grupo)
    fora = 1 if x_meio > 0 else -1
    xc = x_meio + fora * 0.5
    r = RAIO - 1.5
    m.cubo("aro_" + nome, (xc - 1.5, RAIO - r, z - r), (xc + 1.5, RAIO + r, z + r), "aro", faces={"l": "aro_lado", "o": "aro_lado"},
           grupo=grupo_aro)


def corpo(m):
    # o chassi de trás, a cabine, o capô e o contrapeso
    m.cubo("chassi_tras", (-14, 12, JUNTA_Z), (14, 24, L - 6), "pintura", faces={"b": "aco_escuro"})
    m.cubo("cabine_base", (-13, 24, -4), (13, 30, 18), "pintura")
    m.cubo("cabine_vidro", (-13, 30, -4), (13, 54, 18), "pintura",
           faces={"n": "vidro", "s": "vidro", "l": "vidro", "o": "vidro", "c": "nada", "b": "nada"})
    m.cubo("cabine_teto", (-14, 54, -5), (14, 56, 19), "pintura", faces={"b": "interior"})
    m.cubo("cabine_banco", (-5, 30, 6), (5, 36, 14), "banco")
    m.cubo("cabine_painel", (-8, 30, -3), (8, 35, 0), "interior")
    m.cubo("capo", (-15, 24, 18), (15, 40, L - 6), "pintura", faces={"l": "grade", "o": "grade"})
    m.cubo("contrapeso", (-18, 10, L - 6), (18, 36, L), "pintura", faces={"s": "pintura+listras:2E2C28", "b": "aco_escuro"})
    m.cubo("escapamento", (8, 40, 34), (11, 48, 37), "aco_escuro")
    m.cubo("filtro", (-11, 40, 24), (-4, 44, 31), "aco")
    for ld, x0 in (("e", -24), ("d", 15)):
        m.cubo(f"para_lama_tras_{ld}", (x0, 28, EIXO_TRAS - 15), (x0 + 9, 29, EIXO_TRAS + 15), "pintura")
        m.cubo(f"degrau_{ld}", (x0 + (5 if ld == "e" else 0), 12, 2), (x0 + (9 if ld == "e" else 4), 30, 6), "escada")
    m.cubo("eixo_tras", (-15, 11, EIXO_TRAS - 3), (15, 15, EIXO_TRAS + 3), "aco_escuro")
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    for ld, s in (("e", -1), ("d", 1)):
        roda(m, f"roda_t{ld}", EIXO_TRAS, s * X_RODA, "rodas", "aros")
    # o número da frota atrás, no contrapeso
    for pos in "du":
        for d in range(10):
            gr = f"extra_frota_{pos}{d}"
            m.grupo(gr, (0, 0, 0))
            xs = (-6, -1) if pos == "d" else (1, 6)
            numero(m, f"frota_{pos}{d}_t", gr, "s", L, (xs, (16, 24)), d)


def frente(m):
    m.grupo("articulada", PIVO_ARTICULADA)
    g = "articulada"
    m.cubo("chassi_frente", (-12, 12, -L), (12, 26, JUNTA_Z), "pintura", faces={"b": "aco_escuro"}, grupo=g)
    m.cubo("junta_do_meio", (-6, 14, JUNTA_Z - 3), (6, 23.8, JUNTA_Z + 3), "aco_escuro", grupo=g)
    m.cubo("eixo_frente", (-15, 11, EIXO_FRENTE - 3), (15, 15, EIXO_FRENTE + 3), "aco_escuro", grupo=g)
    for ld, x0 in (("e", -24), ("d", 15)):
        m.cubo(f"para_lama_frente_{ld}", (x0, 28, EIXO_FRENTE - 14), (x0 + 9, 29, EIXO_FRENTE + 12), "pintura", grupo=g)
    # as torres dos braços, na frente da cabine
    for ld, x in (("e", -18), ("d", 13)):
        m.cubo(f"torre_braco_{ld}", (x, 24, -18), (x + 5, 40, -10), "pintura", grupo=g)
    m.grupo("rodas_frente", (0, 0, 0), pai=g)
    m.grupo("aros_frente", (0, 0, 0), pai=g, oculto=True)
    m.grupo("falta_0", (0, 0, 0), pai="rodas_frente")
    roda(m, "roda_fe", EIXO_FRENTE, -X_RODA, "falta_0", "aros_frente")
    roda(m, "roda_fd", EIXO_FRENTE, X_RODA, "rodas_frente", "aros_frente")
    # o calço de madeira debaixo da ponta do eixo sem a roda
    m.grupo("extra_pneu_calco", (0, 0, 0), pai=g)
    m.cubo("calco_baixo", (-21, 0.1, EIXO_FRENTE - 5), (-13, 5, EIXO_FRENTE + 5), "madeira_de_pallet", faces={"b": "nada"},
           grupo="extra_pneu_calco")
    m.cubo("calco_cima", (-20, 5, EIXO_FRENTE - 4), (-14, 11, EIXO_FRENTE + 4), "madeira_de_pallet", grupo="extra_pneu_calco")
    # os braços (em linha reta para a frente no arquivo) com os cilindros e o elo do meio
    m.grupo("junta_lanca", PIVO_BRACOS, pai=g, rotacao=(ROT_BRACOS, 0, 0))
    y = PIVO_BRACOS[1]
    for ld, x in (("e", -17), ("d", 13)):
        gc.seg(m, f"braco_{ld}", (x, y - 3, PIVO_CACAMBA[2] - 2), (x + 4, y + 3, PIVO_BRACOS[2] + 4), "pintura", grupo="junta_lanca", passo=30)
        m.cubo(f"braco_cilindro_{ld}", (x + 0.5, y - 7, -44), (x + 3.5, y - 3, -18), "pintura", grupo="junta_lanca")
        m.cubo(f"braco_haste_{ld}", (x + 1, y - 6.5, -52), (x + 3, y - 3.5, -44), "aco", grupo="junta_lanca")
    m.cubo("braco_travessa", (-13, y - 3, -46), (13, y + 2, -40), "pintura", grupo="junta_lanca")
    m.cubo("elo_do_meio", (-2, y + 2, -60), (2, y + 6, -30), "pintura", grupo="junta_lanca")
    m.cubo("elo_cilindro", (-2.5, y + 2, -30), (2.5, y + 6, -16), "aco_escuro", grupo="junta_lanca")
    # a caçamba larga e rasa de lâmina reta (no falta_1), com a carga de brita
    m.grupo("junta_cacamba", PIVO_CACAMBA, pai="junta_lanca", rotacao=(ROT_CACAMBA, 0, 0))
    m.grupo("falta_1", PIVO_CACAMBA, pai="junta_cacamba")
    z0 = PIVO_CACAMBA[2]
    gb = "falta_1"
    m.cubo("cacamba_costas", (-26, y - 8, z0 - 2), (26, y + 10, z0 + 1), "pintura", faces={"n": "aco_escuro"}, grupo=gb)
    m.cubo("cacamba_fundo", (-26, y - 8, z0 - 22), (26, y - 6, z0 - 2), "pintura", faces={"c": "aco_escuro"}, grupo=gb)
    for ld, x in (("e", -26), ("d", 25)):
        m.cubo(f"cacamba_lado_{ld}", (x, y - 6, z0 - 22), (x + 1, y + 4, z0 - 2), "pintura", faces={"l" if ld == "e" else "o": "aco_escuro"},
               grupo=gb)
    m.cubo("cacamba_lamina", (-26, y - 8, z0 - 24), (26, y - 6.5, z0 - 22), "aco", grupo=gb)
    m.cubo("cacamba_orelha_e", (-15, y - 4, z0 - 1), (-12, y + 6, z0 + 2), "aco_escuro", grupo=gb)
    m.cubo("cacamba_orelha_d", (12, y - 4, z0 - 1), (15, y + 6, z0 + 2), "aco_escuro", grupo=gb)
    m.grupo("extra_carga", PIVO_CACAMBA, pai=gb)
    m.cubo("carga_0", (-25, y - 6, z0 - 21), (25, y - 1, z0 - 2), "rachao", faces={"b": "nada"}, grupo="extra_carga")
    m.cubo("carga_1", (-20, y - 1, z0 - 17), (20, y + 3, z0 - 3), "rachao", faces={"b": "nada"}, grupo="extra_carga")


def modelo():
    m = gc.Modelo("pa_carregadeira", lado=512)
    m.amassa = False
    corpo(m)
    frente(m)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
