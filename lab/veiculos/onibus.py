# -*- coding: utf-8 -*-
"""O ÔNIBUS urbano (M4a, os veículos novos): 176 x 40 x 46 px (11 x 2,5 x 2,9 m; 50 px com o ar-condicionado).

O desenho (scratchpad desenho_veiculos.md, 2.3), com os retoques vistos na prévia:
- AS DUAS CORES DA CIDADE: a saia (y 3..18), a frente, a tampa do motor e o teto na cor 1 (pintura); o friso
  embaixo das janelas, as colunas, a testeira (a faixa de cima, y 40..46) e as colunas da frente e de trás
  na cor 2 (pintura2). O ESCOLAR é uma pintura deste modelo (amarelo e preto), não outro modelo: com a cor 2
  preta, a faixa das janelas e a testeira ficam pretas e o teto continua amarelo (por isso o teto é cor 1).
- AS PORTAS no lado DIREITO (+X, o da calçada): a da frente (porta_direita) e a do meio (porta_esquerda), cada
  uma de DUAS FOLHAS que dobram para dentro do ônibus (o dono, 07/10/2026; antes abriam para fora, como a de um
  carro): portas() e o TipoDeCarro.portasDobraveis.
- O LETREIRO de itinerário apagado (sem texto) na frente, no lado da porta e atrás.
- O MOTOR atrás: a tampa (porta_malas) presa no alto, sobe (xRot +1,3, o mesmo sinal da van e do hatch).
- Os acessórios (grupos extra_*): o ar-condicionado no teto, os espelhos "orelha de coelho" (um de cada
  lado, cada um com a sua chance: o que caiu some) e o braço de parada dobrado no lado esquerdo (só no
  escolar; o octógono vermelho de borda branca, sem palavra).
- Os painéis do lado são cortados nas colunas das janelas (as juntas das chapas caem onde caem num ônibus de
  verdade), e cada pedaço cabe na textura de 512.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

MEIO = 20                       # a meia largura: a lataria vai de x -20 a +20
L = 88                          # o meio comprimento: de para-choque a para-choque, z -88 a +88
EIXOS = [-50, 46]
RAIO = 8
PORTA_FRENTE = (-82, -66)       # no lado direito, à frente do eixo da frente
PORTA_MEIO = (-4, 12)           # no lado direito, entre os eixos
# as colunas das janelas (o z onde começa cada uma, 1 px): à esquerda, de ponta a ponta; à direita, entre as portas
COLUNAS_E = [-85, -64, -42, -20, 2, 24, 46, 68, 85]
COLUNAS_D = ([-66, -44, -22, -5], [12, 34, 56, 78, 85])
# as juntas das chapas do lado (os cortes da saia, do friso e da testeira), nas colunas
JUNTAS_E = [-85, -64, -42, -20, 2, 24, 46, 68, 86]
JUNTAS_D = ([-85, -82], [-66, -44, -22, -4], [12, 34, 56, 78, 86])
# o vidro do lado com o caixilho da janela de correr (a linha escura 8 px abaixo do alto); quebrado, o caixilho fica
VIDRO_JANELA = "vidro+faixa:3A3A38:8:9"


def painel(m, nome, lado, cortes, y0, y1, material="pintura", zona=None, grupo="carro"):
    """Um painel do lado (1 px de grossura) em pedaços entre os 'cortes' (z): as faces de dentro das juntas
    não pintam; a de dentro do ônibus é o interior."""
    x = -MEIO if lado == "e" else MEIO - 1
    interno = "l" if lado == "e" else "o"
    for i in range(len(cortes) - 1):
        f = {interno: "interior"}
        if i > 0:
            f["n"] = "nada"
        if i < len(cortes) - 2:
            f["s"] = "nada"
        m.cubo(f"{nome}_{lado}{i}", (x, y0, cortes[i]), (x + 1, y1, cortes[i + 1]), material, f, grupo, zona or f"lado_{lado}")


def janelas(m, lado, colunas, y0=20, y1=40):
    """As colunas (1 px, na cor 2) e o vidro (plano) entre elas."""
    x = -MEIO if lado == "e" else MEIO - 1
    xv = -MEIO + 0.5 if lado == "e" else MEIO - 0.5
    interno = "l" if lado == "e" else "o"
    for z in colunas:
        m.cubo(f"coluna_{lado}{z}", (x, y0, z), (x + 1, y1, z + 1), "pintura2", {interno: "interior"}, zona=f"lado_{lado}")
    for a, b in zip(colunas, colunas[1:]):
        if b - (a + 1) >= 2:
            m.cubo(f"janela_{lado}{a + 1}", (xv, y0, a + 1), (xv, y1, b), VIDRO_JANELA)


def frente(m):
    z = -L
    m.cubo("para_choque_f", (-MEIO, 3, z), (MEIO, 6, z + 1), "plastico", zona="frente")
    # o painel da frente: a grade e os faróis (o material "frente" desenha) acima do para-choque
    m.cubo("frente", (-MEIO, 3, z + 1), (MEIO, 14, z + 2), faces={"n": "frente", "s": "interior"}, zona="frente")
    # o para-brisa de duas folhas, a coluna do meio
    # o para-brisa é da zona da frente: a frente batida trinca ou estoura o dela (lab/amassados.py, frente_reta)
    m.cubo("para_brisa", (-MEIO + 1, 14, z + 1.5), (MEIO - 1, 38, z + 1.5), "vidro", zona="frente")
    # a ESTRUTURA atrás da chapa da frente, embaixo do painel (fora das zonas): a batida de parede rasga a chapa e
    # ela aparece (o motor do ônibus fica atrás; o dono, 07/10/2026: "o motor/radiador expostos")
    m.cubo("estrutura_frente", (-MEIO + 1, 6, z + 2), (MEIO - 1, 11, z + 3), "chassi", faces={"n": "estrutura"})
    m.cubo("para_brisa_meio", (-0.5, 14, z + 1), (0.5, 38, z + 2), "plastico")
    m.cubo("letreiro", (-MEIO + 1, 38, z + 1), (MEIO - 1, 44, z + 2), "letreiro", faces={"s": "interior"})
    m.cubo("tampa_frente", (-MEIO + 1, 44, z + 1), (MEIO - 1, 46, z + 2), "pintura2", faces={"s": "interior"}, zona="teto")
    for lado, x, s in (("e", -MEIO, -1), ("d", MEIO - 1, 1)):
        m.cubo(f"coluna_a_{lado}", (x, 14, z + 1), (x + 1, 46, z + 3), "pintura2", zona="frente")
        # o canto de baixo, entre o painel da frente e a saia (sem ele ficava uma fresta de 1 px, de y 3 a 14,
        # que deixava ver através do ônibus: a revisão de 06/10/2026)
        m.cubo(f"canto_frente_{lado}", (x, 3, z + 2), (x + 1, 14, z + 3), faces={"l" if lado == "e" else "o": "interior"},
               zona="frente")
        # os faróis nos cantos de baixo, a seta âmbar do lado de fora (1 px saltados do painel, na frente do
        # para-choque; a medida inteira: o jogo calcula a caixa de UV com o tamanho exato)
        xa, xb = sorted((s * 12, s * 17))
        m.cubo(f"farol_{lado}", (xa, 7, z), (xb, 10, z + 1), "farol")
        xa, xb = sorted((s * 17, s * 19))
        m.cubo(f"seta_frente_{lado}", (xa, 7, z), (xb, 10, z + 1), "luz:C07A26")


def lados(m):
    # à esquerda (o lado do motorista), de ponta a ponta
    painel(m, "saia", "e", JUNTAS_E, 3, 18)
    painel(m, "friso", "e", JUNTAS_E, 18, 20, "pintura2")
    painel(m, "testeira", "e", JUNTAS_E, 40, 46, "pintura2", zona="teto")
    janelas(m, "e", COLUNAS_E)
    # à direita (o lado da calçada): a saia e o friso cortados pelas portas, a testeira inteira por cima delas
    for trecho in JUNTAS_D:
        painel(m, f"saia{trecho[0]}", "d", trecho, 3, 18)
        painel(m, f"friso{trecho[0]}", "d", trecho, 18, 20, "pintura2")
    painel(m, "testeira", "d", [-85, -66], 40, 46, "pintura2", zona="teto")
    painel(m, "testeira_tras", "d", [-44, -22, -4, 12, 34, 56, 78, 86], 40, 46, "pintura2", zona="teto")
    # o letreiro do lado, na testeira, logo depois da porta da frente (encaixado na chapa, sem passar da largura)
    x = MEIO - 1
    for nome, de, ate in (("a", (x, 40, -66), (MEIO, 46, -63)), ("b", (x, 40, -47), (MEIO, 46, -44)),
                          ("baixo", (x, 40, -63), (MEIO, 41, -47)), ("alto", (x, 45, -63), (MEIO, 46, -47))):
        m.cubo(f"testeira_letreiro_{nome}", de, ate, "pintura2", {"o": "interior"}, zona="teto")
    m.cubo("letreiro_lado", (x, 41, -63), (MEIO, 45, -47), "letreiro", {"o": "interior"})
    m.cubo("coluna_d_frente", (MEIO - 1, 20, -85), (MEIO, 40, -82), "pintura2", {"o": "interior"}, zona="lado_d")
    for colunas in COLUNAS_D:
        janelas(m, "d", colunas)


def portas(m):
    """As duas portas do lado direito, cada uma de DUAS FOLHAS que dobram PARA DENTRO (o dono, 07/10/2026: "um
    ônibus normalmente abre para dentro, em duas partes"; antes, a porta abria para fora, como a de um carro). O
    grupo da porta (porta_direita, porta_esquerda) não gira: guarda as folhas, cada uma num grupo filho com a
    dobradiça na beira do vão (_f0 a da frente, presa em a; _f1 a de trás, presa em b), na face de dentro (x 19:
    dobrada, a folha fica dentro do vão, em z a..a+1 e b-1..b, sem entrar no batente). O jogo gira as folhas
    (TipoDeCarro.giroDaFolha, o sinal num lugar só); a prévia também. Cada folha: o painel de baixo na cor 1 (de y 5:
    dobrada, não corta o degrau, que vai até 5), o vidro com o caixilho escuro nas duas beiras, o alto na cor 2.
    Dentro, o degrau e o balaústre (no meio do vão: a 8,7 px das dobradiças, fora do giro das folhas de 8)."""
    x = MEIO - 1
    for nome, (a, b), grupo in (("porta_frente", PORTA_FRENTE, "porta_direita"), ("porta_meio", PORTA_MEIO, "porta_esquerda")):
        mz = (a + b) // 2
        m.grupo(grupo, (MEIO, 22, a))
        for k, (za, zb) in enumerate(((a, mz), (mz, b))):
            folha = f"{grupo}_f{k}"
            m.grupo(folha, (x, 22, a if k == 0 else b), pai=grupo)
            m.cubo(f"{nome}_f{k}_baixo", (x, 5, za), (MEIO, 12, zb), faces={"o": "interior"}, grupo=folha, zona="lado_d")
            m.cubo(f"{nome}_f{k}_alto", (x, 38, za), (MEIO, 40, zb), "pintura2", {"o": "interior"}, grupo=folha, zona="lado_d")
            for i, z in enumerate((za, zb - 1)):
                m.cubo(f"{nome}_f{k}_caixilho{i}", (x, 12, z), (MEIO, 38, z + 1), "plastico", grupo=folha)
            m.cubo(f"{nome}_f{k}_vidro", (MEIO - 0.5, 12, za + 1), (MEIO - 0.5, 38, zb - 1), "vidro", grupo=folha)
        m.cubo(f"{nome}_degrau", (MEIO - 6, 3, a), (MEIO - 1, 5, b), "chassi")
        m.cubo(f"{nome}_balaustre", (MEIO - 4, 6, mz - 0.5), (MEIO - 3, 45, mz + 0.5), "aco")


def traseira(m):
    z = L - 2                   # a chapa de trás vai de z 86 a 87; o para-choque, de 87 a 88
    m.cubo("para_choque_t", (-MEIO, 3, L - 1), (MEIO, 6, L), "plastico", zona="traseira")
    m.cubo("traseira_baixo", (-MEIO, 3, z), (MEIO, 6, z + 1), "chassi", zona="traseira")
    for lado, x0, x1, s in (("e", -MEIO, -17, -1), ("d", 17, MEIO, 1)):
        m.cubo(f"traseira_canto_{lado}", (x0, 6, z), (x1, 22, z + 1), faces={"n": "interior"}, zona="traseira")
        # as lanternas de pé nos cantos: a seta âmbar embaixo, a vermelha em cima (1 px saltadas da chapa; as
        # medidas inteiras, como as de todas as peças)
        xa, xb = sorted((s * 17.5, s * 19.5))
        m.cubo(f"seta_{lado}", (xa, 9, z + 1), (xb, 12, z + 2), "luz:C07A26")
        m.cubo(f"lanterna_{lado}", (xa, 12, z + 1), (xb, 21, z + 2), "lanterna")
    # a tampa do motor, presa no alto: a grelha de ventilação e a placa lisa (1 px saltadas da tampa)
    m.grupo("porta_malas", (0, 22, z + 1))
    m.cubo("tampa_motor", (-17, 6, z), (17, 22, z + 1), faces={"n": "interior"}, grupo="porta_malas", zona="traseira")
    m.cubo("tampa_grelha", (-12, 14, z + 1), (12, 20, z + 2), "motor", grupo="porta_malas")
    m.cubo("placa", (-4, 8, z + 1), (4, 11, z + 2), "cor:CFCBBA", grupo="porta_malas")
    m.cubo("motor", (-14, 6, z - 8), (14, 21, z), "motor")
    m.cubo("traseira_meio", (-MEIO, 22, z), (MEIO, 26, z + 1), faces={"n": "interior"}, zona="traseira")
    m.cubo("vidro_traseiro", (-MEIO + 1, 26, z + 0.5), (MEIO - 1, 40, z + 0.5), "vidro")
    for lado, x in (("e", -MEIO), ("d", MEIO - 1)):
        m.cubo(f"coluna_t_{lado}", (x, 26, z), (x + 1, 40, z + 1), "pintura2", zona="traseira")
    m.cubo("traseira_alto", (-MEIO, 40, z), (MEIO, 46, z + 1), "pintura2", faces={"n": "interior"}, zona="teto")
    m.cubo("letreiro_tras", (-6, 41, z + 1), (6, 45, z + 2), "letreiro")


def teto(m):
    """O teto na cor 1 (o escolar fica com o teto amarelo), em pedaços, com as duas escotilhas."""
    cortes = [-86, -64, -58, -48, -42, -20, 2, 24, 36, 46, 68, 86]
    escotilhas = ((-58, -48), (36, 46))
    for a, b in zip(cortes, cortes[1:]):
        if (a, b) in escotilhas:
            m.cubo(f"teto_{a}_e", (-MEIO + 1, 45, a), (-6, 46, b), faces={"b": "interior"}, zona="teto")
            m.cubo(f"escotilha_{a}", (-6, 45, a), (6, 46, b), "cor:8E8C86", faces={"b": "interior"}, zona="teto")
            m.cubo(f"teto_{a}_d", (6, 45, a), (MEIO - 1, 46, b), faces={"b": "interior"}, zona="teto")
        else:
            m.cubo(f"teto_{a}", (-MEIO + 1, 45, a), (MEIO - 1, 46, b), faces={"b": "interior"}, zona="teto")


def dentro(m):
    """O piso, o posto do motorista, a roleta, as caixas das rodas e os bancos (aparecem com o vidro quebrado
    e pelas portas abertas)."""
    cortes = [-86, -64, -42, -20, 2, 24, 46, 68, 86]
    for a, b in zip(cortes, cortes[1:]):
        m.cubo(f"piso_{a}", (-MEIO + 2, 5, a), (MEIO - 2, 6, b), "chassi", {"c": "plastico"})
    m.cubo("painel", (-MEIO + 1, 11, -L + 2), (MEIO - 1, 15, -L + 6), "interior")
    m.cubo("volante", (-15, 15, -81), (-10, 19, -80), "plastico")
    m.cubo("banco_motorista", (-17, 6, -77), (-9, 12, -71), "banco")
    m.cubo("encosto_motorista", (-17, 12, -71), (-9, 22, -69), "banco")
    m.cubo("roleta", (3, 6, -61), (9, 14, -59), "aco")
    for lado, x0, x1 in (("e", -MEIO + 3, -9), ("d", 9, MEIO - 3)):
        for z0 in EIXOS:
            m.cubo(f"caixa_interna_{lado}{z0}", (x0, 6, z0 - 9), (x1, 17, z0 + 9), "interior")
    # os bancos duplos, de frente para a frente, a cada 12 px; em cima das caixas das rodas, mais altos
    fileiras = [(-56, 17), (-46, 17), (-36, 11), (-24, 11), (-12, 11), (0, 11), (12, 11), (24, 11), (40, 17), (50, 17), (60, 11),
                (70, 11)]
    for lado, x0, x1 in (("e", -MEIO + 2, -5), ("d", 5, MEIO - 2)):
        for z0, y in fileiras:
            if lado == "d" and (z0 + 6 > PORTA_MEIO[0] - 2 and z0 < PORTA_MEIO[1] + 2):
                continue        # o vão da porta do meio
            m.cubo(f"banco_{lado}{z0}", (x0, y, z0), (x1, y + 2, z0 + 5), "banco")
            m.cubo(f"encosto_{lado}{z0}", (x0, y + 2, z0 + 5), (x1, y + 11, z0 + 6), "banco")
    m.cubo("banco_fundo", (-MEIO + 2, 21, 76), (MEIO - 2, 23, 81), "banco")
    m.cubo("encosto_fundo", (-MEIO + 2, 23, 81), (MEIO - 2, 32, 82), "banco")


def extras(m):
    # o AR-CONDICIONADO no teto: a caixa de fibra e as duas grelhas dos ventiladores (o fundo escuro aparece
    # pelos buracos da tampa)
    m.grupo("extra_ar", (0, 46, 0))
    ar = "cor:B4B2AA"
    m.cubo("ar_base", (-14, 46, -30), (14, 49, 14), ar, {"c": "motor"}, grupo="extra_ar")
    for i, (z0, z1, xs) in enumerate(((-29, -24, [(-13, 13)]), (-24, -14, [(-13, -5), (5, 13)]), (-14, -2, [(-13, 13)]),
                                      (-2, 8, [(-13, -5), (5, 13)]), (8, 13, [(-13, 13)]))):
        for j, (x0, x1) in enumerate(xs):
            m.cubo(f"ar_tampa_{i}{j}", (x0, 49, z0), (x1, 50, z1), ar, grupo="extra_ar")
    # os ESPELHOS "orelha de coelho": o braço sai do alto da coluna da frente, desce na frente do para-brisa
    for lado, s in (("e", -1), ("d", 1)):
        g = f"extra_espelho_{lado}"
        m.grupo(g, (s * MEIO, 44, -L + 1))

        def caixa(nome, x0, x1, de_y, ate_y, de_z, ate_z, material="plastico", faces=None):
            xa, xb = sorted((s * x0, s * x1))
            m.cubo(f"espelho_{lado}_{nome}", (xa, de_y, de_z), (xb, ate_y, ate_z), material, faces, grupo=g)

        caixa("braco", 20, 21, 43, 44, -93, -86)
        caixa("descida", 20, 21, 37, 43, -93, -92)
        caixa("cabeca", 19, 22, 30, 37, -93.5, -92.5, faces={"s": "vidro"})
    # o BRAÇO DE PARADA do escolar, dobrado no lado esquerdo embaixo da janela do motorista: o octógono
    # vermelho de borda branca, sem palavra, e a caixinha do mecanismo
    m.grupo("extra_braco_parada", (-MEIO, 12, -73))
    z0, y0 = -80, 9
    for i, (u0, u1, v0, v1) in enumerate(((2, 5, 0, 7), (0, 7, 2, 5), (1, 6, 1, 6))):
        m.cubo(f"parada_borda{i}", (-MEIO - 0.5, y0 + v0, z0 + u0), (-MEIO, y0 + v1, z0 + u1), "farol", grupo="extra_braco_parada")
    for i, (u0, u1, v0, v1) in enumerate(((2, 5, 1, 6), (1, 6, 2, 5))):
        m.cubo(f"parada_placa{i}", (-MEIO - 1, y0 + v0, z0 + u0), (-MEIO - 0.5, y0 + v1, z0 + u1), "lanterna", grupo="extra_braco_parada")
    m.cubo("parada_mecanismo", (-MEIO - 1, 10, -73), (-MEIO, 15, -71), "aco_escuro", grupo="extra_braco_parada")
    grades(m)


def grades(m):
    """As GRADES do ônibus de presos (M4A3, 15/10/2026; só a pintura de presídio liga: chance 0, como o braço de parada): as barras de
    aço escuro por fora das janelas dos dois lados (duas em pé e a travessa em cada janela) e a grade atravessada atrás do motorista
    (z -63), do piso ao teto. Meio pixel de grossura, encostadas na chapa (x -20,5 e +20,5): só desenho, fora da caixa. Poucas peças de
    propósito: a textura de 512 tinha 27 linhas livres (com as barras a cada 5 px, ela passava de 512 e dobrava)."""
    m.grupo("extra_grades", (0, 30, 0))
    for lado, x0, x1, colunas in (("e", -MEIO - 0.5, -MEIO, [COLUNAS_E]), ("d", MEIO, MEIO + 0.5, list(COLUNAS_D))):
        for cols in colunas:
            for a, b in zip(cols, cols[1:]):
                vao = b - (a + 1)
                if vao < 6:
                    continue
                # duas barras em pé (a um terço e a dois terços do vão) e a travessa no meio da janela
                for k in (1, 2):
                    z = a + 1 + round(vao * k / 3) - 0.5
                    m.cubo(f"grade_{lado}{a}_{k}", (x0, 20, z), (x1, 40, z + 1), "aco_escuro", grupo="extra_grades")
                m.cubo(f"grade_trav_{lado}{a}", (x0, 30, a + 1), (x1, 31, b), "aco_escuro", grupo="extra_grades")
    for x in range(-16, 17, 8):
        m.cubo(f"grade_motorista{x}", (x, 18, -63), (x + 1, 44, -62.5), "aco_escuro", grupo="extra_grades")
    m.cubo("grade_motorista_trav", (-19, 31, -63), (19, 32, -62.5), "aco_escuro", grupo="extra_grades")


def modelo():
    m = gc.Modelo("onibus", lado=512)
    m.abertura = META["abertura"]       # a prévia (lab/previa_carros.py) lê
    frente(m)
    lados(m)
    portas(m)
    traseira(m)
    teto(m)
    dentro(m)
    # as rodas (cortam os arcos da saia): a de trás dupla
    gc.rodas_eixos(m, MEIO - 3, EIXOS, raio=RAIO, largura=5, duplas={1})
    extras(m)
    return m


# as cores de ônibus da cidade (a cor 1): cada metrópole escolhe a dela (Povoados.mistura(semente ^ 0x0B05))
CIDADE = [["3E5E8E", 1], ["4C7A4A", 1], ["A0402E", 1], ["C0743A", 1], ["C8A040", 1], ["7E3036", 1], ["5A8AAE", 1],
          ["4E8A80", 1], ["6A4E7C", 1], ["5A5E62", 1]]

META = {
    "tipo": "ONIBUS",
    "comprimento": 176,
    "largura": 40,
    "perfil": [[-88, 88, 46]],
    "alturaMaxima": 46,
    "eixoFrente": -50,
    "eixoTras": 46,
    "raio": 8,
    "abertura": 1.3,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 11.0,
    # as portas de duas folhas que dobram para dentro (portas(); o TipoDeCarro.portasDobraveis do jogo)
    "portasDobraveis": True,
    "amassa": True,
    "fundoSemRodas": 3,
    "extras": {"ar": 0.6, "espelho_e": 0.75, "espelho_d": 0.7, "braco_parada": 0.0, "grades": 0.0},
    "cores": CIDADE,
    "cores2": [["D8D2C0", 60], ["B0B2B0", 20], ["A*0.65", 20]],
    "pinturas": {
        "cidade": {"cor": "uma de CIDADE por metrópole (80% a pintura da cidade, 12% a 'outra empresa', 8% fretamento)",
                   "cor2": [["D8D2C0", 60], ["B0B2B0", 20], ["A*0.65", 20]]},
        "escolar": {"cor": [["C8A23A", 1], ["D0AC48", 1], ["BC9632", 1]], "cor2": [["2E2C2A", 1]],
                    "extras": {"braco_parada": 0.5, "ar": 0.15}},
        "rodoviario": {"cor": [["D8D6CE", 1], ["A9ABAD", 1]], "cor2": "uma cor viva de CIDADE"},
        "presidio": {"cor": [["D8D6CE", 1], ["B4B6B4", 1]], "cor2": "a faixa da farda da polícia da cidade", "extras": {"grades": 1.0}},
    },
    "notas": (
        "PORTAS: as duas ficam no lado DIREITO (TipoDeCarro.portasADireita: deitado, as duas travam com o lado direito "
        "embaixo, e a do lado amassado emperra pelo lado direito). porta_direita = a da frente, porta_esquerda = a do "
        "MEIO. Cada uma tem DUAS FOLHAS que dobram para dentro (o dono, 07/10/2026): os grupos porta_direita_f0/_f1 e "
        "porta_esquerda_f0/_f1, filhos da porta, com a dobradiça na beira do vão, na face de dentro (x 19); a _f0 presa "
        "na frente do vão gira +1,45 em Y no modelo, a _f1 presa atrás gira -1,45 (TipoDeCarro.giroDaFolha; a conta: no "
        "modelo, o ponto a dz da dobradiça vai para x = -dz·sen(yRot) no gerador, as duas pontas vão para -X, para "
        "dentro). O grupo da porta não gira. portaAberta 1 = a porta da frente (a do ponto de ônibus), 0 = a do meio, "
        "2 = a tampa do motor. portaFaltando 0 some com a do meio (as duas folhas). "
        "TAMPA DO MOTOR: porta_malas presa no alto (pivô 0, 22, 87), xRot +1,3, o mesmo sinal da van; tampaDeLado false. "
        "ZONAS: as peças das duas portas são lado_d (as duas portas estão à direita, mesmo a do grupo porta_esquerda); "
        "testeira, teto, tampa de cima da frente e de trás = teto; para-choque, painel da frente e colunas da frente = "
        "frente; para-choque de trás, cantos, tampa do motor, faixa do meio e colunas de trás = traseira. "
        "EXTRAS (bits em ordem alfabética: ar=0, braco_parada=1, espelho_d=2, espelho_e=3): o ar sobe a altura a 50 em z "
        "-30..14 (a entrada do perfil {-30, 14, 50, bit do ar}); os espelhos passam da caixa (até z -93,5 na frente e x "
        "+-22 dos lados), só desenho; o braço de parada sai 1 px do lado esquerdo (x -21). O braço de parada é só do "
        "ESCOLAR (chance 0 no da cidade; 0,5 no escolar, em 'pinturas'): é o octógono vermelho de borda branca, SEM "
        "palavra; é coisa de ônibus escolar americano, se o dono achar que tem 'cara de país', basta deixar a chance 0. "
        "PINTURAS: cor 1 = saia, frente, tampa do motor e TETO; cor 2 = friso, colunas, testeira e as colunas da frente e "
        "de trás. Diverge do desenho (que punha o teto na cor 2): com a cor 2 preta do escolar o teto ficaria preto; na "
        "cor 1 o escolar fica amarelo em cima e o da cidade mostra a cor da cidade de cima. O ar-condicionado é cor fixa "
        "(cor:B4B2AA). O ESCOLAR é a pintura: cor amarela, cor 2 preta (2E2C2A), braco_parada 0,5, ar 0,15. "
        "TEXTURA: Modelo(lado=512), 512x512 (485 linhas usadas com as formas da frente reta, 07/10/2026; passar de 512 "
        "dobra a memória do tipo: conferir m.linhas_usadas). A prévia escreve 'textura 256x512' no "
        "título porque imprime gc.LADO, não m.lado (só o rótulo). Duas coisas da lab/previa_carros.py que achei: com "
        "--rodas 1 ela esconde também os aros (o ocultos_padrao tem 'aros'), e ela não tem a vista do lado direito; "
        "conferi os aros, o lado direito e as portas com um script meu no scratchpad (previa_onibus_extra.py). "
        "O vidro das janelas do lado é 'vidro+faixa:3A3A38:8:9': o caixilho da janela de correr continua lá quando o "
        "vidro está quebrado. Nenhuma ajuda nova no gerador: painel() e janelas() estão neste arquivo."
    ),
}
