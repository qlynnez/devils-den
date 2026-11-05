# -*- coding: utf-8 -*-
"""O CARRO-FORTE (a decoração parte 3, a onda 3, a frente 3C, 31/10/2026; a linha `carro_forte` da lista, LA 23): o caminhão blindado de
valores. Proposta do agente; a palavra final é a foto no jogo. Sem logo, sem letra, sem nome de empresa (a regra do dono).

- a CABINE avançada (lab/veiculos/_caminhao.py) na cor 1 (o cinza, o branco, o preto), com o para-choque reforçado;
- o BAÚ BLINDADO na mesma cor, com a FAIXA escura (a cor 2), as JANELINHAS GROSSAS e as SETEIRAS redondas dos lados, os rebites, e atrás a
  PORTA PESADA de uma folha (a "porta_malas", que abre de lado; a folha no "falta_0": o ARROMBADO tem a porta ARRANCADA, a peça solta é o
  PECA_PORTA_DO_CARRO_FORTE no chão);
- os ACESSÓRIOS (a chance da ficha é 0: quem liga é o lugar, CarrosFortes): os FUROS DE BALA na lataria ("furos", como nas placas), a LATERAL
  RASGADA (o buraco na chapa do lado esquerdo: "lateral_rasgada"), o QUEIMADO estático em volta da porta (a fuligem: "queimado"; nada aceso)
  e os MALOTES no piso do baú, vistos pela porta aberta ("malotes").

O CONSERTO DAS RESPOSTAS DO DONO (05/11/2026; o dono, sobre a prancha da 3C: a traseira do arrombado "invisível", "isso precisa ser
corrigido"): o DE DENTRO do baú é o "cofre" (a chapa de aço escura com as juntas e os rebites, o piso de chapa xadrez), com os SUPORTES DOS
MALOTES (duas prateleiras de aço de cada lado, os montantes do piso ao teto; os malotes também em cima delas); o batente fecha a fresta de
1 px ao lado da porta; e nenhum decalque fica no ar: os furos e a fuligem de trás eram planos no lugar da porta, e o arrombado está sempre
sem ela. Agora a fuligem fica na moldura, no batente, na soleira e nos cantos de trás (por fora e por dentro), os furos de trás vão na
porta arrancada (PECA_PORTA_DO_CARRO_FORTE), e o rasgo é um buraco opaco e escuro com a chapa rasgada em volta.

Medidas: 104 x 40 x 52 px (6,5 x 2,5 x 3,25 m). A blindagem não amassa. Abre as duas portas da cabine e a de trás.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402

L = 52
Z_CABINE = -24
EIXOS = [-38, 32]
ZB0, ZB1 = -22, L
YB0, YB1 = 17, 52

META = {
    "tipo": "CARRO_FORTE",
    "categoria": "MAQUINA",
    "comprimento": 2 * L,
    "largura": 40,
    "perfil": [[-L, -24, 46], [-24, L, 52]],
    "alturaMaxima": 52,
    "eixoFrente": -38,
    "eixoTras": 32,
    "abertura": -1.9,
    "tampaDeLado": True,
    "portas": 7,
    "massa": 9.0,
    "amassa": False,
    "fundoSemRodas": 5,
    "extras": {"furos": 0.0, "lateral_rasgada": 0.0, "malotes": 0.0, "queimado": 0.0},
}


def modelo():
    m = gc.Modelo("carro_forte", lado=512)
    m.abertura = META["abertura"]
    # a blindagem não amassa (o arrombado tem os furos, o rasgo e a fuligem)
    m.amassa = False
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, L - 3, 10, YB0 + 1, nome="longarina_tras")
    meio = cam.MEIO
    # o baú blindado: os lados com os rebites, a faixa escura (a cor 2), as janelinhas e as seteiras; o DE DENTRO é o "cofre" (o conserto
    # das respostas do dono, 05/11/2026: a chapa de aço escura com as juntas e os rebites, o piso de chapa xadrez; não tinge com a cor)
    for lado, sx, x, interno, _zona in cam.lados():
        gc.seg(m, f"bau_lado_{lado}", (x, YB0, ZB0), (x + 1, YB1 - 1, ZB1), "pintura+rebites:3A3A38", {interno: "cofre"}, passo=26)
        gc.seg(m, f"faixa_{lado}", (x + sx * 0.3, 30, ZB0 + 2), (x + 1 + sx * 0.3, 34, ZB1 - 2), "pintura2", {interno: "nada"}, passo=26)
        xv = x + (1.3 if sx > 0 else -0.3)
        for k, z in enumerate((-12, 10, 32)):
            m.cubo(f"janelinha_{lado}{k}", (xv - 0.5, 38, z), (xv + 0.5, 42, z + 6), "vidro")
            m.cubo(f"moldura_{lado}{k}", (xv - 0.6, 37, z - 1), (xv + 0.6, 38, z + 7), "aco_escuro")
        for k, z in enumerate((-4, 21, 44)):
            m.cubo(f"seteira_{lado}{k}", (xv - 0.5, 26, z), (xv + 0.5, 28, z + 2), "aco_escuro")
    gc.seg(m, "bau_teto", (-meio, YB1 - 1, ZB0), (meio, YB1, ZB1), "pintura+rebites:3A3A38", {"b": "cofre"}, passo=26)
    gc.seg(m, "bau_piso", (-meio + 1, YB0 + 1, ZB0 + 1), (meio - 1, YB0 + 2, ZB1 - 1), "chassi", {"c": "cofre"}, passo=26)
    m.cubo("bau_frente", (-meio + 1, YB0, ZB0), (meio - 1, YB1 - 1, ZB0 + 1), "pintura", faces={"s": "cofre"})
    m.cubo("bau_moldura_tras", (-meio + 1, YB1 - 4, ZB1 - 1), (meio - 1, YB1 - 1, ZB1), "aco_escuro")
    m.cubo("bau_soleira", (-meio + 1, YB0, ZB1 - 1), (meio - 1, YB0 + 2, ZB1), "aco_escuro")
    # o batente da esquerda: fecha a fresta de 1 px entre o lado e a porta (por ela se via o de dentro com a porta fechada)
    m.cubo("bau_batente", (-meio + 1, YB0 + 2, ZB1 - 1), (-meio + 2, YB1 - 4, ZB1), "aco_escuro")
    # os SUPORTES DOS MALOTES (o conserto de 05/11/2026): as duas prateleiras de aço de cada lado, com os montantes do piso ao teto
    for lado, sx, x, interno, _zona in cam.lados():
        xi = x + 1 if sx < 0 else x
        x0, x1 = (xi, xi + 7) if sx < 0 else (xi - 7, xi)
        for k, y in enumerate((YB0 + 11, YB0 + 22)):
            m.cubo(f"prateleira_{lado}{k}", (x0, y, ZB0 + 4), (x1, y + 1, ZB1 - 5), "aco_escuro")
            m.cubo(f"aba_{lado}{k}", (x0 if sx > 0 else x1 - 1, y + 1, ZB0 + 4), (x0 + 1 if sx > 0 else x1, y + 2.5, ZB1 - 5), "aco_escuro")
        # os montantes na frente da beira das prateleiras (encostados de costas nela: nenhuma face pintada no mesmo plano, o TrensTest)
        for k, z in enumerate((ZB0 + 4, ZB0 + 32, ZB1 - 6)):
            m.cubo(f"montante_{lado}{k}", (x0 - 1 if sx > 0 else x1, YB0 + 2, z), (x0 if sx > 0 else x1 + 1, YB1 - 1, z + 1), "aco_escuro")
    # a porta pesada de trás: uma folha, a dobradiça no canto direito (porta_malas, abre de lado); a folha no falta_0 (o arrombado)
    m.grupo("porta_malas", (meio - 1, 34, ZB1))
    m.grupo("falta_0", (meio - 1, 34, ZB1), pai="porta_malas")
    m.cubo("porta_tras", (-meio + 2, YB0 + 2, ZB1 - 1), (meio - 1, YB1 - 4, ZB1), "pintura+rebites:3A3A38",
           faces={"s": "porta_bau", "n": "cofre"}, grupo="falta_0")
    m.cubo("porta_tranca", (-4, 30, ZB1), (4, 34, ZB1 + 1), "aco", grupo="falta_0")
    m.cubo("porta_visor", (-3, 40, ZB1), (3, 43, ZB1 + 0.3), "vidro", grupo="falta_0")
    # o para-choque reforçado e o de trás
    m.cubo("para_choque_reforco", (-meio - 1, 5.1, -L - 1), (meio + 1, 12, -L + 1), "aco_escuro", faces={"b": "nada"})
    cam.para_choque_tras(m, L - 1)
    cam.tanque_diesel(m, -21, -10)
    cam.espelhos(m, -L + 2)
    # os acessórios. ⛑ 05/11/2026 (as respostas do dono: a traseira do arrombado "invisível"): os furos e a fuligem de trás eram planos soltos
    # no lugar da porta, e o arrombado está sempre sem ela (a falta_0): ficavam no ar, e o resto do plano, transparente, deixava ver o vazio.
    # Agora todo decalque fica a menos de 1 px de uma chapa que aparece junto com ele (o Frente3CTest confere): os furos nos lados, a fuligem
    # na moldura, no batente, na soleira, nos cantos de trás dos lados e por dentro, em volta da boca do baú; a porta solta tem os furos dela
    m.grupo("extra_furos", (0, 0, 0))
    for lado, sx, x, interno, _zona in cam.lados():
        xf = x + (1.4 if sx > 0 else -0.4)
        m.cubo(f"furos_{lado}", (xf, YB0 + 4, ZB0 + 4), (xf, YB1 - 6, ZB1 - 6), "nada", faces={"l" if sx > 0 else "o": "nada+furos:262422"},
               grupo="extra_furos")
    m.grupo("extra_lateral_rasgada", (0, 0, 0))
    # o rasgo: o buraco opaco e escuro com a chapa rasgada em volta (0,3 px fora dos furos: nada de dois decalques no mesmo plano)
    m.cubo("rasgo", (-meio - 0.7, 24, 6), (-meio - 0.7, 40, 24), "nada", faces={"o": "nada+fuligem:1E1C1A+rasgo:161618"},
           grupo="extra_lateral_rasgada")
    m.cubo("rasgo_chapa", (-meio - 3, 30.2, 22), (-meio, 31.2, 30), "aco", grupo="extra_lateral_rasgada")
    m.grupo("extra_queimado", (0, 0, 0))
    zq = ZB1 + 0.4
    for nome, de, ate in (("queimado_moldura", (-meio, YB1 - 4, zq), (meio, YB1, zq)), ("queimado_soleira", (-meio, YB0, zq), (meio, YB0 + 2, zq)),
                          ("queimado_batente", (-meio, YB0 + 2, zq), (-meio + 2, YB1 - 4, zq)),
                          ("queimado_canto_d", (meio - 1, YB0 + 2, zq), (meio, YB1 - 4, zq))):
        m.cubo(nome, de, ate, "nada", faces={"s": "nada+fuligem:1E1C1A"}, grupo="extra_queimado")
    for lado, sx, x, interno, _zona in cam.lados():
        # o canto de trás de cada lado, por fora (0,7 px: 0,3 fora dos furos) e por dentro (0,3 px da chapa)
        xq = x + (1.7 if sx > 0 else -0.7)
        m.cubo(f"queimado_fora_{lado}", (xq, YB0, ZB1 - 12), (xq, YB1 - 1, ZB1), "nada", faces={"l" if sx > 0 else "o": "nada+fuligem:1E1C1A"},
               grupo="extra_queimado")
        xd = x + (-0.3 if sx > 0 else 1.3)
        m.cubo(f"queimado_dentro_{lado}", (xd, YB0 + 2, ZB1 - 10), (xd, YB1 - 1, ZB1 - 1), "nada",
               faces={"o" if sx > 0 else "l": "nada+fuligem:1E1C1A"}, grupo="extra_queimado")
    m.cubo("queimado_teto", (-meio + 1, YB1 - 1.3, ZB1 - 10), (meio - 1, YB1 - 1.3, ZB1 - 1), "nada", faces={"b": "nada+fuligem:1E1C1A"},
           grupo="extra_queimado")
    m.grupo("extra_malotes", (0, 0, 0))
    for k, (x0, z0) in enumerate(((-12, 36), (2, 40), (-6, 44), (6, 30))):
        m.cubo(f"malote_{k}", (x0, YB0 + 2, z0), (x0 + 8, YB0 + 7, z0 + 6), "saco", grupo="extra_malotes")
    # os malotes nas prateleiras (o conserto de 05/11/2026), em cima de cada uma, atrás da aba
    for k, (sx, y, z0) in enumerate(((-1, YB0 + 12, -10), (-1, YB0 + 12, 22), (-1, YB0 + 23, 0), (1, YB0 + 12, -6), (1, YB0 + 12, 36),
                                     (1, YB0 + 23, 18))):
        x0 = -meio + 1.5 if sx < 0 else meio - 6.5
        m.cubo(f"malote_prateleira_{k}", (x0, y, z0), (x0 + 5, y + 4, z0 + 6), "saco", grupo="extra_malotes")
    cam.rodas(m, EIXOS, duplas={1}, tracao={1})
    return m


if __name__ == "__main__":
    mm = modelo()
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
