# -*- coding: utf-8 -*-
"""A PICAPE DE CABINE DUPLA (M4a, os veículos novos; proposta do agente): a picape média de quatro portas, a
de trabalho e a de família, da mesma família da picape de lab/gera_carros.py (o capô na altura 13, o para-brisa
reto), mais comprida, com a cabine de dois bancos e a caçamba funda.

- a CABINE dupla: as portas da frente abrem (as de trás ficam fechadas), a coluna do meio, o teto inteiro; a
  linha de baixo das janelas (y 18) na altura da borda da caçamba, como nas picapes de verdade (a lateral corre
  reta da porta até a traseira), e o vidro de trás em cima da chapa da cabine;
- a CAÇAMBA funda (o piso em y 10, as paredes até 18, as caixas das rodas por dentro) e a TAMPA presa embaixo,
  que cai para trás e fica no nível do piso;
- a TRASEIRA: as lanternas em pé nos cantos, a chapa debaixo da tampa, o para-choque com a placa lisa no meio;
- os ACESSÓRIOS (o jogo liga ou desliga cada um por picape): o santo antônio (o arco de aço atrás da cabine,
  com a luz de freio) e a capota marítima (a lona escura por cima da caçamba).

Medidas: 80 x 30 x 25 px (5,0 x 1,9 x 1,56 m: o comprimento na escala 0,9 da frota, a altura da família da
picape); os eixos em z -27 e +27, raio 5. As zonas dos amassados (scratchpad desenho_amassados.md, seção 3):
à frente da dobradiça da porta (z -18) é a frente; de z 11 (o fim da porta de trás) para trás, a traseira (a
caçamba inteira, até a borda em y 18); as portas são os lados; o teto e o alto das colunas (y >= 21), o teto.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

MEIO = 15                 # a metade da largura (px)
PLACA = "C8C4B8"          # a placa lisa (sem letra nenhuma)
CINTURA = 18              # a linha de baixo das janelas, na altura da borda da caçamba
# o piso da caçamba: a chapa na cor com os vincos (as nervuras) escuros, ao comprido, simétricos
PISO = "pintura" + "".join(f"+coluna:34322E:{x}:{x + 1}" for x in (3, 7, 11, 16, 20, 24))

META = {
    "tipo": "PICAPE_DUPLA",
    "comprimento": 80,
    "largura": 30,
    "perfil": [[-40, -20, 13], [-20, 13, 25], [13, 40, 18]],
    "alturaMaxima": 25,
    "eixoFrente": -27,
    "eixoTras": 27,
    "raio": 5,
    # a tampa da caçamba, presa embaixo, cai para trás: o sinal da PICAPE (-1.5F)
    "abertura": -1.5,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 2.0,
    "amassa": True,
    "fundoSemRodas": 3,
    "extras": {"santo_antonio": 0.45, "capota": 0.20,
               # o CAMBURÃO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026): chance 0, a pintura de camburão liga (Pinturas.camburao); os
               # nomes vêm depois dos de antes (o bit é a ordem alfabética: os de antes não andam)
               "xadrez": 0, "xadrez_farol": 0, "xadrez_frestas": 0, "xadrez_giroflex": 0, "xadrez_porta": 0, "xadrez_porta_aberta": 0},
    # as cores comuns (Frota.PALETA e PESOS), com o branco x1,5: a picape de trabalho (frota de empresa)
    "cores": [["D8D6CE", 405], ["A9ABAD", 240], ["2E2F31", 230], ["6B6E72", 180], ["8E3328", 32], ["3F5C80", 32],
              ["556B4A", 4], ["B0652F", 4], ["5E4870", 4], ["B9788C", 4]],
    "cores2": None,
    "notas": (
        "Da família da PICAPE (capô em 13, para-brisa reto), 80 x 30 x 25 px; as janelas começam em y 18, na altura "
        "da borda da caçamba (na PICAPE começam no capô, em 13): a lateral corre reta da porta à traseira. Abrem as duas "
        "portas da frente (dobradiça em z -18, x ±15: os sinais das portas do CarroRenderer) e a tampa da caçamba "
        "(porta_malas, presa na quina de baixo de trás, (0, 10, 39); xRot -1,5 como a PICAPE: cai para trás e "
        "fica deitada no nível do piso da caçamba, de z 39 a 47). As portas de trás são fixas. A caçamba é funda "
        "(piso em y 10, borda em 18, os vincos escuros no piso) com as caixas das rodas por dentro. Lanternas em pé nos "
        "cantos de trás (material lanterna, y 11..17), placa lisa (cor fixa) no meio do para-choque. EXTRAS: "
        "extra_santo_antonio (45%; o arco de aço em z 15..16 nas bordas da caçamba, com a luz de freio em cima: sobe "
        "a altura da caçamba para 25 em z 15..16) e extra_capota (20%; a capota marítima escura, rente à borda, "
        "y 17..18, z 14..38: não muda a altura). Sem cor 2. AMASSA: zona= marcada em cada cubo de lataria; as "
        "divisas para Zonas(...): zF -18, zR 11, yc 13, ycT 18, ycL 18, yT 21, zPB -20, fatias (-5, 5), folga 2 "
        "(m.meio = 15, m.y1 = 25). As portas (lado_e/lado_d) vão de y 3 a 18; as colunas estão cortadas em y 21 "
        "(o alto é teto, o baixo fica sem zona). Cores: a paleta comum (Frota.PALETA/PESOS) com o branco x1,5 "
        "(a picape de trabalho, de frota de empresa)."
    ),
}


def lado(m, nome, z0, z1, y0, y1, grupo="carro", zona="LADO", material="pintura"):
    """Um painel do lado (1 px), nos dois lados; 'grupo' e 'zona' com LADO viram o do lado (porta_esquerda,
    lado_e...); a face de dentro é o interior."""
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        z = zona.replace("LADO", f"lado_{ld}") if zona else None
        m.cubo(f"{nome}_{ld}", (x, y0, z0), (x + 1, y1, z1), material, faces={interno: "interior"}, grupo=g, zona=z)


def coluna(m, nome, z0, z1, y0=13):
    """Uma coluna da cabine (de y0 ao teto), cortada em y 21: o alto é o teto (amassa com ele)."""
    for ld, x, interno in (("e", -MEIO, "l"), ("d", MEIO - 1, "o")):
        m.cubo(f"{nome}_{ld}", (x, y0, z0), (x + 1, 21, z1), faces={interno: "interior"})
        m.cubo(f"{nome}_alto_{ld}", (x, 21, z0), (x + 1, 24, z1), faces={interno: "interior"}, zona="teto")


def modelo():
    m = gc.Modelo("picape_dupla")
    m.abertura = META["abertura"]          # a prévia (lab/previa_carros.py) abre a tampa com este ângulo
    m.amassa = META["amassa"]              # lab/amassados.py: o que não amassa passa direto
    m.meio, m.y1 = MEIO, 25                # para os amassados (as divisas estão nas notas)
    meio = MEIO

    # ---------------------------------------------------------------- a lataria: frente, miolo, traseira
    m.cubo("lataria_frente", (-meio + 1, 3, -39), (meio - 1, 13, -18), faces={"n": "frente", "s": "chassi", "b": "chassi"}, zona="frente")
    # os lados do miolo na cor (como a lataria da picape): a porta amassada afunda 2 px para dentro dele, e com
    # o chassi ali a mossa virava um buraco preto (a revisão de 06/10/2026)
    m.cubo("lataria_miolo", (-meio + 1, 3, -18), (meio - 1, 13, 13), "chassi", faces={"c": "interior", "l": "pintura", "o": "pintura"})
    m.cubo("lataria_tras", (-meio + 1, 3, 13), (meio - 1, 10, 38), faces={"n": "chassi", "b": "chassi", "c": PISO}, zona="traseira")
    m.cubo("para_choque_f", (-meio, 3, -40), (meio, 6, -39), "plastico", zona="frente")

    # ---------------------------------------------------------------- os lados
    m.grupo("porta_esquerda", (-meio, 8, -18))
    m.grupo("porta_direita", (meio, 8, -18))
    lado(m, "para_lama", -39, -18, 3, 13, zona="frente")
    lado(m, "porta", -18, -3, 3, CINTURA, grupo="porta_LADO")
    lado(m, "porta_tras", -3, 11, 3, CINTURA)
    lado(m, "quarto", 11, 13, 3, CINTURA, zona="traseira")
    lado(m, "cacamba", 13, 38, 3, 18, zona="traseira")

    # ---------------------------------------------------------------- a cabine
    m.cubo("teto", (-meio, 24, -20), (meio, 25, 13), faces={"b": "interior"}, zona="teto")
    coluna(m, "coluna_a", -20, -18)
    coluna(m, "coluna_b", -3, -2, CINTURA)
    coluna(m, "coluna_c", 11, 13, CINTURA)
    m.cubo("para_brisa", (-meio + 1, 13, -19.5), (meio - 1, 24, -19.5), "vidro")
    m.cubo("cabine_tras", (-meio + 1, 13, 12), (meio - 1, CINTURA, 13), faces={"n": "interior"})
    m.cubo("vidro_traseiro", (-meio + 1, CINTURA, 12.5), (meio - 1, 24, 12.5), "vidro")
    m.cubo("vidro_porta_e", (-meio + 0.5, CINTURA, -18), (-meio + 0.5, 24, -3), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, CINTURA, -18), (meio - 0.5, 24, -3), "vidro", grupo="porta_direita")
    m.cubo("vidro_tras_e", (-meio + 0.5, CINTURA, -2), (-meio + 0.5, 24, 11), "vidro")
    m.cubo("vidro_tras_d", (meio - 0.5, CINTURA, -2), (meio - 0.5, 24, 11), "vidro")
    gc.bancos(m, 13, -12, 3, meio)

    # ---------------------------------------------------------------- a caçamba e a traseira
    m.cubo("cacamba_frente", (-meio + 1, 10, 13), (meio - 1, 18, 14), zona="traseira")
    for ld, x0, x1 in (("e", -meio + 1, -10), ("d", 10, meio - 1)):
        m.cubo(f"caixa_interna_{ld}", (x0, 10, 21), (x1, 12, 33), zona="traseira")
    # os postes de trás (as lanternas em pé), os cantos debaixo deles e a chapa debaixo da tampa
    for ld, x0 in (("e", -meio), ("d", meio - 2)):
        m.cubo(f"canto_{ld}", (x0, 3, 38), (x0 + 2, 11, 39), faces={"n": "chassi"}, zona="traseira")
        m.cubo(f"lanterna_{ld}", (x0, 11, 38), (x0 + 2, 17, 39), faces={"s": "lanterna", "n": "interior"}, zona="traseira")
        m.cubo(f"poste_{ld}", (x0, 17, 38), (x0 + 2, 18, 39), faces={"n": "interior"}, zona="traseira")
    m.cubo("chapa_tras", (-meio + 2, 7, 38), (meio - 2, 10, 39), faces={"n": "chassi"}, zona="traseira")
    # a tampa: presa na quina de baixo de trás, cai para trás e fica no nível do piso
    m.grupo("porta_malas", (0, 10, 39))
    m.cubo("tampa", (-meio + 2, 10, 38), (meio - 2, 18, 39), grupo="porta_malas", zona="traseira")
    # o para-choque de trás com a placa lisa no meio
    m.cubo("para_choque_t_e", (-meio, 3, 39), (-3, 7, 40), "plastico", zona="traseira")
    m.cubo("para_choque_t_d", (3, 3, 39), (meio, 7, 40), "plastico", zona="traseira")
    m.cubo("para_choque_t_baixo", (-3, 3, 39), (3, 4, 40), "plastico", zona="traseira")
    m.cubo("para_choque_t_alto", (-3, 6, 39), (3, 7, 40), "plastico", zona="traseira")
    m.cubo("placa", (-3, 4, 39), (3, 6, 40), f"cor:{PLACA}", zona="traseira")

    # ---------------------------------------------------------------- os acessórios
    # o santo antônio: os dois pés nas bordas, a barra de cima e a luz de freio
    m.grupo("extra_santo_antonio", (0, 0, 0))
    for ld, x in (("e", -meio), ("d", meio - 1)):
        m.cubo(f"santo_antonio_pe_{ld}", (x, 18, 15), (x + 1, 24, 16), "aco", grupo="extra_santo_antonio")
    m.cubo("santo_antonio_barra", (-meio + 1, 23, 15), (meio - 1, 24, 16), "aco", grupo="extra_santo_antonio")
    m.cubo("santo_antonio_luz", (-2, 24, 15), (2, 25, 16), "plastico", faces={"s": "lanterna"}, grupo="extra_santo_antonio")
    # a capota marítima: a lona escura esticada por cima da caçamba, rente à borda
    m.grupo("extra_capota", (0, 0, 0))
    m.cubo("capota", (-meio + 1, 17, 14), (meio - 1, 18, 38), "plastico", grupo="extra_capota")

    xadrez(m)
    gc.rodas(m, meio - 2, -27, 27, raio=5)
    # os acessórios do teto da atualização de variação (17/10/2026: o bagageiro, as malas, a lona, a bicicleta; chance 0, o decorador
    # mods/carros Variacoes liga): o teto da cabine em y 25, de z -20 a 13
    gc._teto(m, meio, 25, -19, 12)
    return m


ESTRELA = "C9A440"      # o ouro da estrela (o mesmo da viatura e do letreiro da delegacia)


def xadrez(m):
    """O XADREZ DO CAMBURÃO (a decoração parte 3, a onda 2, a frente 2C, 30/10/2026; a lista §3.1, `camburao`, EM 2): a caixa de chapa de aço do
    tamanho da caçamba (o comprimento dela, a largura de dentro, o topo 1 px acima do teto da cabine: y 26), na cor 1 (a lataria da farda), com
    a FAIXA da farda (a pintura 2) e a ESTRELA dourada nos lados, as duas janelinhas gradeadas de cada lado (4 x 3 px, as barras escuras) e o
    estribo atrás. Os outros acessórios do camburão (cada um sorteado pela pintura de camburão, Pinturas.camburao): a porta de trás FECHADA
    (a grade e o ferrolho) ou PENDURADA aberta (girada na dobradiça da esquerda; sem as duas, a porta arrancada: o vão aberto), as FRESTAS de
    ventilação no alto, o GIROFLEX comprido da cabine (o de hoje, apagado) e o FAROL de busca em cima do xadrez. Por dentro, o escuro."""
    meio = MEIO
    z0, z1 = 14, 38
    y0, y1 = CINTURA - 0.3, 26
    g = "extra_xadrez"
    m.grupo(g, (0, 0, 0))
    # as paredes dos lados (planos por cima da borda da caçamba), a da frente e o teto; o de dentro escuro
    for ld, x, fora in (("e", -meio + 0.7, "o"), ("d", meio - 0.7, "l")):
        dentro = "l" if fora == "o" else "o"
        m.cubo(f"xadrez_lado_{ld}", (x, y0, z0), (x, y1, z1), "pintura", faces={dentro: "interior"}, grupo=g)
        m.cubo(f"xadrez_faixa_{ld}", (x + (-0.3 if ld == "e" else 0.3), 19.5, z0), (x + (-0.3 if ld == "e" else 0.3), 21.5, z1), "pintura2",
               grupo=g)
        for k, z in enumerate((17, 28)):
            m.cubo(f"xadrez_janela_{ld}{k}", (x + (-0.6 if ld == "e" else 0.6), 22, z), (x + (-0.6 if ld == "e" else 0.6), 25, z + 4), "grade",
                   grupo=g)
        m.cubo(f"xadrez_estrela_{ld}", (x + (-0.6 if ld == "e" else 0.6), 14, 24), (x + (-0.6 if ld == "e" else 0.6), 19, 29), "nada",
               faces={fora: f"nada+estrela:{ESTRELA}"}, grupo=g)
    m.cubo("xadrez_frente", (-meio + 0.7, 18, z0 + 0.3), (meio - 0.7, y1, z0 + 0.3), "pintura", faces={"s": "interior"}, grupo=g)
    m.cubo("xadrez_teto", (-meio + 0.4, y1, z0), (meio - 0.4, y1 + 0.6, z1 + 0.3), "pintura", faces={"b": "interior"}, grupo=g)
    m.cubo("xadrez_estribo", (-8, 7, z1 + 1.2), (8, 8, z1 + 3), "aco", grupo=g)
    m.cubo("xadrez_alto_tras", (-meio + 0.7, 18, z1 - 0.3), (meio - 0.7, 19.5, z1 - 0.3), "pintura", grupo=g)
    # a porta de trás fechada: a chapa com a grade no alto e o ferrolho
    g = "extra_xadrez_porta"
    m.grupo(g, (0, 0, 0))
    m.cubo("porta_xadrez", (-meio + 1, 19.5, z1 + 0.6), (meio - 1, y1, z1 + 0.6), "pintura", faces={"n": "interior"}, grupo=g)
    m.cubo("porta_xadrez_grade", (-6, 21.5, z1 + 0.9), (6, 25, z1 + 0.9), "grade", grupo=g)
    m.cubo("porta_xadrez_ferrolho", (8, 21, z1 + 0.9), (11, 22.5, z1 + 1.3), "aco", grupo=g)
    # a porta pendurada aberta (girada 115 graus na dobradiça da esquerda, para fora)
    g = "extra_xadrez_porta_aberta"
    m.grupo(g, (0, 0, 0))
    gp = "porta_xadrez_girada"
    m.grupo(gp, (-meio + 1, 0, z1 + 0.6), pai=g, rotacao=(0, -160, 0))
    m.cubo("porta_xadrez_ab", (-meio + 1, 19.5, z1 + 0.6), (meio - 1, y1, z1 + 0.6), "pintura", faces={"n": "interior"}, grupo=gp)
    m.cubo("porta_xadrez_ab_grade", (-6, 21.5, z1 + 0.9), (6, 25, z1 + 0.9), "grade", grupo=gp)
    # as frestas de ventilação no alto dos lados (as fendas escuras)
    g = "extra_xadrez_frestas"
    m.grupo(g, (0, 0, 0))
    for ld, x in (("e", -meio + 0.1), ("d", meio - 0.1)):
        for k, z in enumerate((21, 25, 33)):
            m.cubo(f"fresta_{ld}{k}", (x, 23.2, z), (x, 24.4, z + 3), "cor:1E1C1A", grupo=g)
    # o giroflex comprido no teto da cabine (o vermelho e o azul, apagados) e o farol de busca em cima do xadrez
    g = "extra_xadrez_giroflex"
    m.grupo(g, (0, 25, 0))
    m.cubo("xgiroflex_vermelho", (-11, 25, -9), (-1, 27, -5), "luz:B02A22", grupo=g)
    m.cubo("xgiroflex_meio", (-1, 25, -9), (1, 27, -5), "aco_escuro", grupo=g)
    m.cubo("xgiroflex_azul", (1, 25, -9), (11, 27, -5), "luz:2A4AA0", grupo=g)
    g = "extra_xadrez_farol"
    m.grupo(g, (0, 26, 0))
    m.cubo("xfarol_base", (6, 26.6, 15), (9, 27.6, 18), "aco_escuro", grupo=g)
    m.cubo("xfarol", (5.5, 27.6, 14.5), (9.5, 30, 18), "aco_escuro", faces={"n": "farol"}, grupo=g)


if __name__ == "__main__":
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import _duas_rodas as dr
    mm = modelo()
    med = dr.medir(mm, META["perfil"])
    print({k: v for k, v in med.items() if k != "secao"})
    print("com extras:", {k: v for k, v in dr.medir(mm, META["perfil"], extras=True).items() if k != "secao"})
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
    print("sem zona:", sorted({c["nome"] for c in mm.cubos if not c.get("zona") and c["grupo"] not in ("rodas", "aros")}))
