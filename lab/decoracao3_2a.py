# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 2A (a onda 2, 31/10/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.1, 3.2 e 3.5): os móveis novos
da 2A (a emergência: a mesa chumbada do interrogatório, a central de rádio, o quadro da investigação, os riscos na parede, o EPI de
prontidão, a roupa de produtos perigosos, a mancha da baia; o aeroporto: a esteira de bagagem, o raio-x com as bandejas, o pórtico, o
balcão do portão, o painel de palhetas, o monitor de voo, a placa de pictograma, o carrinho de bagagem), que o lab/gera_decoracao.py junta
ao MOVEIS dele (moveis); as variantes desenhadas (variantes: as dos novos, as do ORGANIZADOR DE FILA de hoje e o 7º desenho da MESA DE
ESCRITÓRIO, o rádio de base; o raio-x de dois blocos tem as duas partes em cada variante: a base 6); o de dois blocos (duplos); os
tombados desenhados (tombados: o caído no chão dos pendurados, a roupa amontoada) e as texturas (materiais, o prefixo "d3a_"). Só a 2A
mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono: nada
de letra (o painel de palhetas vazio, as telas apagadas, a placa só com os pictogramas, o quadro só com o mapa sem palavra, as fotos sem
rosto, os alfinetes e o barbante); nada aceso (o rádio, o pórtico e o raio-x desligados); nada se mexe (a esteira parada). O que vai no TETO
(a base 1: o monitor, a placa suspensa, o painel suspenso) é desenhado no bloco debaixo do teto, colado em cima (y = 16); o que vai NA
PAREDE NO ALTO (a base 2: o painel, a placa de parede) é desenhado encostado (z = 16). O raio-x é de dois blocos: a cabeceira (o túnel, a
que fica no lugar sorteado) e os pés (a mesa de roletes, à frente dela).
"""

import calcado

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 2A no Mobilia
IDS = {
    "mesa_de_interrogatorio": ("Mesa de interrogatório", "Interrogation table", False, "pickaxe"),
    "central_de_radio": ("Central de rádio (muda)", "Radio station (dead)", True, "pickaxe"),
    "quadro_de_investigacao": ("Quadro da investigação", "Investigation board", False, "axe"),
    "riscos_na_parede": ("Riscos na parede", "Wall tally marks", False, "axe"),
    "epi_de_prontidao": ("EPI de prontidão", "Turnout gear", True, "axe"),
    "roupa_de_protecao_quimica": ("Roupa de proteção química", "Hazmat suit", True, "axe"),
    "mancha_na_baia": ("Mancha de óleo e calços", "Oil stain and chocks", False, "pickaxe"),
    "esteira_de_bagagem": ("Esteira de bagagem (parada)", "Baggage conveyor (stopped)", False, "pickaxe"),
    "esteira_de_raio_x": ("Raio-x da revista (desligado)", "Security X-ray (off)", False, "pickaxe"),
    "bandejas_da_revista": ("Bandejas da revista", "Security trays", False, "pickaxe"),
    "portico_detector": ("Pórtico detector (desligado)", "Walk-through detector (off)", True, "pickaxe"),
    "balcao_do_portao": ("Balcão do portão", "Gate podium", True, "pickaxe"),
    "painel_de_palhetas": ("Painel de palhetas (vazio)", "Split-flap board (blank)", True, "pickaxe"),
    "monitor_de_voo": ("Monitor de voo (apagado)", "Flight monitor (off)", True, "pickaxe"),
    "placa_de_pictograma": ("Placa de pictograma", "Pictogram sign", True, "pickaxe"),
    "carrinho_de_bagagem": ("Carrinho de bagagem", "Luggage trolley", True, "pickaxe"),
}


# ======================================================================================================== as texturas (16 x 16)


# os pictogramas da placa (o VAR 0 a 5): 8 linhas por 12 colunas, postos nas linhas 4 a 11 e nas colunas 2 a 13 da textura (a face da placa
# é a faixa de y 4 a 12 do bloco); só as figuras, sem palavra nem número
PICTOS = {
    0: ["..........##", "........####", "......####..", "#...######..", "##.#####....", ".######.....", "...###......", "..##........"],
    1: ["..##........", "...###......", ".######.....", "##.#####....", "#...######..", "......####..", "........####", "..........##"],
    2: ["....####....", "....#..#....", "..########..", "..########..", "..########..", "..########..", "............", "############"],
    3: ["..##....##..", "..##....##..", ".####..####.", ".####..####.", ".####.######", "..##..######", "..##....##..", "..##....##.."],
    4: [".#.#.#...##.", ".#.#.#...##.", ".#####...##.", "..###....##.", "...#.....##.", "...#......#.", "...#......#.", "...#......#."],
    5: ["........#...", "........##..", "........###.", "############", "############", "........###.", "........##..", "........#..."],
}


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def vazia():
        return np.zeros((N, N, 4), float)

    def ponto(m, y, x, cor, a=255):
        if 0 <= y < N and 0 <= x < N:
            m[y, x, :3] = cor
            m[y, x, 3] = a

    def linha(m, y0, x0, y1, x1, cor):
        passos = max(abs(y1 - y0), abs(x1 - x0), 1)
        for k in range(passos + 1):
            ponto(m, int(round(y0 + (y1 - y0) * k / passos)), int(round(x0 + (x1 - x0) * k / passos)), cor)

    def cortica(nome, gasto):
        """A cortiça do quadro: o marrom claro com os grãos escuros e claros."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((168, 126, 84), r, 14)
        for _ in range(40):
            y, x = r.integers(N), r.integers(N)
            m[y, x, :3] *= 0.7 if r.random() < 0.5 else 1.25
        if gasto:
            t.manchas(m, r, 4, (90, 70, 50), (1, 3), 0.5)
        return t.fim(m)

    def mapa(r, gasto):
        """O MAPA da cidade, sem palavra: o bege, as ruas em linhas brancas de 1 px, os quarteirões em manchas de cor, nenhum rio."""
        m = t.base((214, 202, 166), r, 6)
        for y in range(N):
            for x in range(N):
                q = (y // 4) * 5 + (x // 5)
                if (q * 7) % 5 == 0:
                    m[y, x, :3] = (176, 196, 150)
                elif (q * 3) % 7 == 0:
                    m[y, x, :3] = (214, 170, 150)
        for y in (3, 7, 11, 15):
            m[y, :, :3] = (244, 242, 236)
        for x in (4, 9, 14):
            m[:, x, :3] = (244, 242, 236)
        linha(m, 0, 0, 15, 12, (236, 230, 214))
        if gasto:
            t.manchas(m, r, 4, (170, 150, 110), (1.5, 3), 0.45)
            t.poeira(m, r, 0.1)
        return m

    def quadro(alfinetes=False, fotos=False, rasgado=False):
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = mapa(r, gasto)
            pinos = [(2, 3), (5, 11), (9, 6), (12, 13), (13, 2), (6, 1)]
            if fotos:
                for (y, x) in ((1, 1), (8, 10), (10, 2)):
                    m[y:y + 4, x:x + 3, :3] = (150, 146, 136) if (x + y) % 2 else (168, 142, 104)
                    m[y + 1:y + 3, x + 1, :3] = (60, 56, 50)
                for a, b in ((0, 2), (2, 3), (3, 5)):
                    linha(m, pinos[a][0], pinos[a][1], pinos[b][0], pinos[b][1], (176, 30, 30))
            if alfinetes or fotos:
                for k, (y, x) in enumerate(pinos):
                    ponto(m, y, x, ((206, 40, 40), (40, 90, 200), (230, 200, 40), (40, 160, 70))[k % 4])
            if rasgado:
                for y in range(N):
                    for x in range(N):
                        if x + y > 18 + (x * 7 + y * 3) % 3:
                            m[y, x, :3] = (168, 126, 84)
                            if (x + y) % 3 == 0:
                                m[y, x, :3] *= 0.8
            return t.fim(m)
        return gerar

    def foto(nome, gasto):
        """Uma foto solta (o retângulo cinza e sépia com a mancha escura indistinta: nenhum rosto)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((160, 150, 132), r, 8)
        m[0, :, :3] = m[-1, :, :3] = m[:, 0, :3] = m[:, -1, :3] = (232, 228, 218)
        m[4:11, 5:11, :3] = (70, 64, 56)
        if gasto:
            t.manchas(m, r, 3, (120, 100, 70), (1, 3), 0.5)
        return t.fim(m)

    def riscos(tipo):
        """Os RISCOS arranhados no reboco (o vazado em volta): os grupos de 4 traços com o 5º atravessado; risco não é letra nem número."""
        def gerar(nome, gasto):
            m = vazia()
            # o arranhado fundo no reboco claro: o sulco escuro de sujeira (o claro de antes sumia na parede cinza); o apagado, mais fraco
            cor = {"carvao": (30, 28, 26), "apagados": (112, 106, 98)}.get(tipo, (72, 66, 60))
            # os grupos de 4 traços com 1 px de vão entre eles (colados, viravam um borrão) e o 5º atravessado; 2 grupos por fileira
            grupos = {"poucos": [(2, 1), (2, 9)], "cheia": [(y, x) for y in (1, 6, 11) for x in (1, 9)],
                      "x": [(3, 1), (3, 9), (9, 1), (9, 9)], "carvao": [(2, 1), (2, 9), (8, 1)], "apagados": [(2, 1), (2, 9), (8, 1), (8, 9)],
                      "desenho": [(10, 1), (10, 9)], "altura": []}[tipo]
            for k, (y, x) in enumerate(grupos):
                if tipo == "apagados" and k % 2 == 1:
                    continue
                for j in range(4):
                    linha(m, y, x + 2 * j, y + 4, x + 2 * j, cor)
                linha(m, y + 3, max(0, x - 1), y + 1, x + 7, cor)
            if tipo == "x":
                linha(m, 1, 1, 14, 14, cor)
                linha(m, 1, 14, 14, 1, cor)
            if tipo == "desenho":
                for k in range(8):
                    a = k * np.pi / 4
                    linha(m, 4, 4, int(round(4 + 3 * np.sin(a))), int(round(4 + 3 * np.cos(a))), cor)
                linha(m, 2, 12, 5, 9, cor)
                linha(m, 2, 12, 5, 15, cor)
                for y in range(5, 9):
                    ponto(m, y, 9, cor)
                    ponto(m, y, 15, cor)
                linha(m, 8, 9, 8, 15, cor)
            if tipo == "altura":
                # as marcas de altura da criança no batente: os traços curtos subindo, com a ponta de cada um mais forte
                for k, y in enumerate((14, 11, 9, 6, 4, 2)):
                    linha(m, y, 6, y, 10, (60, 70, 120) if k % 2 else (40, 38, 36))
                    ponto(m, y, 11, (60, 70, 120))
            if gasto:
                r = t.rng(nome + "_g")
                for _ in range(10):
                    y, x = r.integers(N), r.integers(N)
                    m[y, x, 3] = 0
            return m
        return gerar

    def faixas(cor, linhas):
        """O tecido de combate com as faixas refletivas de 1 px (o casaco, a calça)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 8)
            for y in range(N):
                for x in range(N):
                    if (x + y) % 2 == 0:
                        m[y, x, :3] *= 0.93
            for y in linhas:
                m[y, :, :3] = (196, 204, 158) if not gasto else (150, 150, 120)
            t.poeira(m, r, 0.08)
            if gasto:
                t.manchas(m, r, 5, (70, 60, 44), (1.5, 3), 0.5)
            return t.fim(m)
        return gerar

    def borracha_da_roupa(cor):
        """A borracha da roupa encapsulada: a cor lisa com as dobras de sombra e o zíper de 1 px no meio."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            for y in range(0, N, 5):
                m[y, :, :3] *= 0.85
            m[:, 7, :3] = np.array(cor) * 0.55
            m[:, 8, :3] = (120, 120, 116)
            t.poeira(m, r, 0.06)
            if gasto:
                t.manchas(m, r, 5, (90, 70, 40), (1.5, 3), 0.5)
                t.rachaduras(m, r, 3, np.array(cor) * 0.5)
            return t.fim(m)
        return gerar

    def visor(nome, gasto):
        """O visor de plástico amarelado (a parede atrás dele: nenhum rosto), com o reflexo em diagonal."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((196, 188, 132), r, 6)
        for i in range(N):
            for j in range(2):
                m[i, (i + j + 4) % N, :3] = (226, 222, 190)
        if gasto:
            t.rachaduras(m, r, 2, (120, 114, 80))
        return t.fim(m)

    def mostrador(nome, gasto):
        """O mostrador de agulha do contador de radiação, só com os traços, apagado (a agulha no zero)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((224, 214, 170), r, 4)
        for k in range(7):
            a = np.pi * (0.15 + 0.7 * k / 6)
            ponto(m, int(round(11 - 7 * np.sin(a))), int(round(8 - 7 * np.cos(a))), (40, 40, 40))
        linha(m, 11, 8, 8, 2, (30, 30, 30))
        m[12:, :, :3] = (214, 180, 40)
        if gasto:
            t.manchas(m, r, 3, (150, 130, 80), (1, 2.5), 0.5)
        return t.fim(m)

    def radio(nome, gasto):
        """A frente do rádio de base: o preto, os dois botões, o mostrador verde apagado e a grade do alto-falante."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((38, 38, 40), r, 4)
        m[3:7, 2:9, :3] = (44, 64, 52)
        for (y, x) in ((10, 3), (10, 7)):
            m[y:y + 3, x:x + 2, :3] = (150, 150, 146)
        for y in range(3, 13, 2):
            m[y, 11:15, :3] = (22, 22, 24)
        if gasto:
            t.poeira(m, r, 0.15)
        return t.fim(m)

    def oleo(nome, gasto):
        """A MANCHA DE ÓLEO no piso da baia (o vazado em volta): o preto de óleo com o brilho azulado, o contorno irregular."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = vazia()
        cy, cx = 7.5 + r.uniform(-1, 1), 7.5 + r.uniform(-1, 1)
        for y in range(N):
            for x in range(N):
                d = np.hypot((y - cy) / 6.5, (x - cx) / 7.2) + 0.12 * np.sin(x * 1.3 + y * 0.7)
                if d < 1:
                    m[y, x, :3] = (26, 24, 22) if r.random() < 0.85 else (62, 60, 72)
                    m[y, x, 3] = 255
        if gasto:
            t.poeira(m, r, 0.2, (90, 84, 74))
        return m

    def tiras(cor, faltam=()):
        """A CORTINA DE TIRAS (o vazado nas que faltam): as 7 tiras de 2 px, a borda de cada uma mais escura."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            for k in range(7):
                x = 1 + 2 * k
                m[:, x, :3] *= 0.78
                if k in faltam:
                    m[:, x:x + 2, 3] = 0
            m[:, 0, 3] = m[:, 15, 3] = 0
            if gasto:
                for _ in range(6):
                    y, x = r.integers(8, N), r.integers(N)
                    m[y:, x, 3] = 0
            return t.fim(m)
        return gerar

    def roletes(nome, gasto):
        """A mesa de roletes: os roletes cinzas de 1 px a cada 2, a fresta escura entre eles."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((150, 152, 154), r, 6)
        for y in range(0, N, 2):
            m[y, :, :3] = (52, 52, 54)
        if gasto:
            t.manchas(m, r, 4, (110, 70, 40), (1, 2.5), 0.6)
        return t.fim(m)

    def portico(cor):
        """O painel do pórtico: o plástico bege ou cinza com as fileiras de furinhos do sensor."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            for y in range(1, N, 3):
                for x in range(2, N - 1, 3):
                    m[y, x, :3] = np.array(cor) * 0.45
            t.poeira(m, r, 0.05)
            if gasto:
                t.manchas(m, r, 5, (150, 130, 80), (2, 4), 0.35)
                t.rachaduras(m, r, 2, np.array(cor) * 0.5)
            return t.fim(m)
        return gerar

    def luzes(nome, gasto):
        """A trave do pórtico: o preto com a coluna de luzinhas apagadas (o vermelho e o verde escuros)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((34, 34, 36), r, 4)
        for x in range(2, N - 1, 3):
            ponto(m, 7, x, (90, 30, 30))
            ponto(m, 9, x, (30, 80, 40))
        return t.fim(m)

    def palhetas(tipo):
        """As PALHETAS do painel (sem letra nem número): 4 fileiras por bloco, cada palheta de 2 x 3 px, preta, com a linha fina da dobra;
        as faltando mostram o fundo cinza e o eixo; as tortas, o branco e o amarelo lisos de trás; a moldura vazia, só os eixos."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((26, 26, 28), r, 3)
            for f in range(4):
                y0 = f * 4
                m[y0 + 3, :, :3] = (70, 70, 74)                  # o eixo
                for k in range(8):
                    x0 = 2 * k
                    m[y0:y0 + 3, x0 + 1, :3] *= 0.6               # a fresta entre as palhetas
                    m[y0 + 1, x0, :3] = (58, 58, 62)              # a dobra
                    u = r.random()
                    if tipo == "vazia" or tipo == "faltando" and u < 0.3:
                        m[y0:y0 + 3, x0:x0 + 2, :3] = (92, 92, 96)
                    elif tipo == "tortas" and u < 0.22:
                        m[y0:y0 + 3, x0:x0 + 2, :3] = (232, 230, 222) if u < 0.14 else (222, 188, 60)
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def palhetas_no_chao(nome, gasto):
        """As palhetas CAÍDAS no chão (o vazado em volta): os quadradinhos pretos e brancos espalhados."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = vazia()
        for _ in range(22):
            y, x = r.integers(N - 1), r.integers(N - 1)
            cor = (28, 28, 30) if r.random() < 0.7 else (228, 226, 218)
            m[y:y + 2, x:x + 2, :3] = cor
            m[y:y + 2, x:x + 2, 3] = 255
        return m

    def tela_trincada(nome, gasto):
        """A tela apagada TRINCADA em teia (o monitor de voo: a variante; o gasto, mais suja)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((26, 30, 34), r, 6)
        for i in range(N):
            m[i, (i + 3) % N, :3] += 14
        cy, cx = 6, 9
        for k in range(7):
            a = k * 2 * np.pi / 7 + 0.3
            linha(m, cy, cx, int(round(cy + 9 * np.sin(a))), int(round(cx + 9 * np.cos(a))), (150, 154, 156))
        for rr in (2, 4):
            for k in range(16):
                a = k * 2 * np.pi / 16
                ponto(m, int(round(cy + rr * np.sin(a))), int(round(cx + rr * np.cos(a))), (120, 124, 126))
        if gasto:
            t.poeira(m, r, 0.12, (90, 90, 86))
        return t.fim(m)

    def picto(numero, azul):
        """A PLACA DE PICTOGRAMA (o fundo amarelo com a figura preta, ou o azul-escuro com a figura branca): a figura nas linhas 4 a 11; o
        gasto desbota e descola a película num canto."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            fundo = (34, 62, 118) if azul else (236, 188, 40)
            figura = (236, 236, 232) if azul else (22, 22, 22)
            m = t.base(fundo, r, 4)
            for y, linha_ in enumerate(PICTOS[numero]):
                for x, c in enumerate(linha_):
                    if c == "#":
                        m[4 + y, 2 + x, :3] = figura
            m[4, :, :3] *= 0.85
            m[11, :, :3] *= 0.85
            if gasto:
                m[..., :3] = m[..., :3] * 0.75 + np.array((200, 196, 186)) * 0.25
                m[4:7, 12:16, :3] = (200, 198, 190)
                t.manchas(m, r, 3, (110, 70, 40), (1, 2), 0.5)
            return t.fim(m)
        return gerar

    def galvanizado(nome, gasto):
        """A chapa galvanizada ranhurada do carrinho de bagagem: o cinza claro, as ranhuras, a mancha do galvanizado."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((158, 162, 160), r, 8)
        for x in range(1, N, 3):
            m[:, x, :3] *= 0.75
        t.manchas(m, r, 3, (190, 194, 190), (1.5, 3), 0.4)
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1, 2.5), 0.7)
        return t.fim(m)

    return {
        "d3a_cortica": cortica,
        "d3a_quadro_mapa": quadro(),
        "d3a_quadro_alfinetes": quadro(alfinetes=True),
        "d3a_quadro_fotos": quadro(fotos=True),
        "d3a_quadro_rasgado": quadro(alfinetes=True, rasgado=True),
        "d3a_foto": foto,
        "d3a_riscos_poucos": riscos("poucos"),
        "d3a_riscos_cheia": riscos("cheia"),
        "d3a_riscos_desenho": riscos("desenho"),
        "d3a_riscos_x": riscos("x"),
        "d3a_riscos_carvao": riscos("carvao"),
        "d3a_riscos_apagados": riscos("apagados"),
        "d3a_riscos_altura": riscos("altura"),
        "d3a_casaco": faixas((146, 124, 82), (5, 10)),
        "d3a_casaco_preto": faixas((40, 40, 42), (5, 10)),
        "d3a_calca": faixas((140, 120, 80), (12,)),
        "d3a_refletivo": t.plastico((196, 204, 158)),
        "d3a_roupa_amarela": borracha_da_roupa((214, 180, 40)),
        "d3a_roupa_laranja": borracha_da_roupa((214, 110, 40)),
        "d3a_visor": visor,
        "d3a_mostrador": mostrador,
        "d3a_radio": radio,
        "d3a_oleo": oleo,
        "d3a_tiras": tiras((212, 204, 156)),
        "d3a_tiras_faltando": tiras((212, 204, 156), faltam=(1, 3, 4)),
        "d3a_chumbo": tiras((32, 32, 34)),
        "d3a_chumbo_rasgado": tiras((32, 32, 34), faltam=(0, 1, 3, 5, 6)),
        "d3a_gabinete": t.plastico((190, 184, 166)),
        "d3a_roletes": roletes,
        "d3a_bandeja": t.plastico((118, 120, 124)),
        "d3a_portico": portico((206, 198, 172)),
        "d3a_portico_cinza": portico((178, 180, 182)),
        "d3a_luzes": luzes,
        "d3a_palhetas": palhetas("cheia"),
        "d3a_palhetas_faltando": palhetas("faltando"),
        "d3a_palhetas_tortas": palhetas("tortas"),
        "d3a_palhetas_vazias": palhetas("vazia"),
        "d3a_palhetas_chao": palhetas_no_chao,
        "d3a_moldura": t.metal((44, 44, 46)),
        "d3a_tela_trincada": tela_trincada,
        "d3a_pasta": t.plastico((170, 140, 92)),
        "d3a_galvanizado": galvanizado,
        "d3a_lona_bolsa": t.tecido((54, 62, 84)),
        **{f"d3a_picto_{n}_{'azul' if azul else 'amarela'}": picto(n, azul) for n in PICTOS for azul in (False, True)},
    }


# ======================================================================================================== os desenhos


def _do_calcado(g, elementos, mats):
    """Os elementos do módulo do calçado (o JSON: from, to, faces) como as caixas do gerador, com os materiais da decoração ('mats': a textura
    do calçado para o material daqui)."""
    caixas = []
    for e in elementos:
        tex = next(iter(e["faces"].values()))["texture"][1:]
        todas = ("north", "south", "east", "west", "up", "down")
        caixas.append(g.B(e["from"], e["to"], mats[tex], sem=tuple(f for f in todas if f not in e["faces"]), rot=e.get("rotation")))
    return caixas


BOTA = {"sola": "plastico_preto", "couro": "borracha", "faixa": "d3a_refletivo"}


def mesa_de_interrogatorio(g, algemas=False, pasta=False):
    """A MESA CHUMBADA (EM 10): o tampo de aço de 16 x 14 a 12 px, os pés soldados nas sapatas com os parafusos, a ARGOLA de ferro soldada no
    meio do tampo; as algemas abertas presas na argola (os dois aros e a corrente); a pasta parda fechada e o copinho de plástico amassado."""
    B = g.B
    c = [B((0, 11, 1), (16, 12, 15), "aco_cinza")]
    for x, z in ((1, 2), (13.5, 2), (1, 12.5), (13.5, 12.5)):
        c += [B((x, 0.6, z), (x + 1.5, 11, z + 1.5), "aco_cinza"), B((x - 0.6, 0, z - 0.6), (x + 2.1, 0.6, z + 2.1), "ferro_escuro")]
    c += [B((6.8, 12, 7), (9.2, 12.3, 9), "ferro_escuro"), B((7.2, 12.3, 7.8), (8.8, 13.8, 8.2), "ferro_escuro"),
          B((7.2, 13.4, 7.6), (8.8, 13.8, 8.4), "ferro_escuro")]
    if algemas:
        c += [B((8.6, 12.3, 7.7), (10.4, 12.5, 8.3), "cromado"), B((10.2, 12, 6.4), (12.6, 12.5, 7.2), "cromado"),
              B((10.2, 12, 8.6), (12.6, 12.5, 9.4), "cromado"), B((12, 12, 7.2), (12.6, 12.5, 8.6), "cromado")]
    if pasta:
        c += [B((1.5, 12, 3), (6.5, 12.5, 10), "d3a_pasta"), B((12, 12, 10.5), (13.6, 13.6, 12.1), "plastico_branco", rot={"origin": [12.8, 12, 11.3], "axis": "y", "angle": 22.5})]
    return c


def central_de_radio(g, radios=True, carregador=6, microfone_no_chao=False, militar=False):
    """A CENTRAL DE RÁDIO (EM 12), encostada, toda muda e apagada: a estante baixa de aço com 2 rádios de base nos nichos, em cima o
    CARREGADOR dos rádios de mão (de pé, com a antena de borracha; os que faltam deixam o buraco), o microfone de mesa e o fio da antena
    subindo pela parede; os nichos vazios com os cabos soltos; o microfone pendurado pelo fio até o chão; a militar (o oliva, a chave de
    Morse)."""
    B = g.B
    caixa = "d3s_oliva" if militar else "aco_cinza"
    c = [B((0, 0, 6), (1, 12, 16), caixa), B((15, 0, 6), (16, 12, 16), caixa), B((0, 11, 6), (16, 12, 16), caixa),
         B((0, 0, 6), (16, 1, 16), caixa), B((1, 1, 15), (15, 11, 16), caixa), B((1, 5.5, 6.5), (15, 6.5, 16), caixa)]
    frente = "d3s_oliva" if militar else "plastico_preto"
    if radios:
        c += [B((2, 1, 7.5), (14, 5, 15), frente, {"north": "d3a_radio"}), B((2, 6.5, 7.5), (14, 10.5, 15), frente, {"north": "painel_de_botoes"})]
    else:
        c += [B((4, 2.5, 8), (4.4, 5.5, 8.4), "plastico_preto"), B((9, 1, 9), (9.4, 5.5, 9.4), "plastico_preto"),
              B((6, 7.5, 8), (6.4, 10.5, 8.4), "plastico_vermelho"), B((11, 6.5, 9), (11.4, 10.5, 9.4), "plastico_preto")]
    c.append(B((1, 12, 8), (15, 13, 15), "plastico_preto"))
    for k, x in enumerate((1.6, 3.9, 6.2, 8.5, 10.8, 13.1)):
        if k < carregador:
            c += [B((x, 13, 10), (x + 1.4, 18, 11.6), "plastico_preto"), B((x + 0.5, 18, 10.5), (x + 0.9, 19.6, 10.9), "borracha")]
    if militar:
        c += [B((2, 12, 6.2), (6, 12.6, 7.8), "ferro_escuro"), B((3.5, 12.6, 6.6), (6.5, 13.2, 7.4), "cromado")]
    if microfone_no_chao:
        c += [B((12.6, 1, 5.3), (12.9, 12, 5.6), "plastico_preto"), B((12, 0, 4.4), (13.6, 1.2, 6), "ferro_escuro")]
    else:
        c += [B((11.5, 12, 6.2), (13, 12.4, 7.8), "ferro_escuro"), B((12.1, 12.4, 6.8), (12.4, 14.5, 7.2), "ferro_escuro"),
              B((11.8, 14.5, 6.4), (12.8, 15.6, 7.6), "ferro_escuro")]
    c.append(B((14.6, 12, 15.4), (15, 20, 15.8), "plastico_preto"))
    return c


def quadro(g, tex="d3a_quadro_mapa", fotos=False, despencado=0, no_chao=False):
    """O QUADRO DA INVESTIGAÇÃO (EM 13), no bloco de cima do piso, encostado na parede: o painel de cortiça com o MAPA da cidade (sem
    palavra), os alfinetes, as fotos sem rosto e o barbante vermelho (pela textura e pelas fotos soltas, em relevo); despencado, preso por
    um canto (o giro); o despencado de vez (45 graus), com as fotos soltas escorregando na beira de baixo (o de parede não desce para o
    bloco do chão: as fotos caídas no chão são os papéis espalhados que o pós-passe põe embaixo dele)."""
    B = g.B
    giro = {"origin": [1, 14, 15.5], "axis": "z", "angle": -22.5 if despencado == 1 else -45} if despencado else None
    c = [B((1, 2, 15), (15, 14, 16), "d3a_cortica", {"north": tex}, rot=giro),
         B((0.5, 13.5, 14.6), (15.5, 14.5, 16), "madeira_media", rot=giro), B((0.5, 1.5, 14.6), (15.5, 2.5, 16), "madeira_media", rot=giro),
         B((0.5, 2.5, 14.6), (1.5, 13.5, 16), "madeira_media", rot=giro), B((14.5, 2.5, 14.6), (15.5, 13.5, 16), "madeira_media", rot=giro)]
    if fotos:
        c += [B((2, 9, 14.7), (5, 13, 15), "d3a_foto", rot=giro), B((10, 3, 14.7), (13, 7, 15), "d3a_foto", rot=giro)]
    if no_chao:
        c += [B((3, 0.5, 14.4), (6, 4.5, 14.7), "d3a_foto", rot={"origin": [4.5, 2.5, 14.5], "axis": "z", "angle": 22.5}),
              B((9, 0.2, 14.4), (12, 4.2, 14.7), "d3a_foto", rot={"origin": [10.5, 2.2, 14.5], "axis": "z", "angle": -22.5})]
    return c


def riscos_na_parede(g, tex):
    """Os RISCOS (EM 17): a camada rente à parede, no bloco de cima do piso (o vazado da textura: só os traços)."""
    return [g.B((1, 1, 15.6), (15, 15, 15.9), tex, sem=("south", "east", "west", "up", "down"))]


def _casaco(g, x, mat, giro=None):
    """Um casaco de combate pendurado (o tronco e as mangas, as faixas refletivas na textura), de 4,4 px de largura a partir de x."""
    B = g.B
    return [B((x, 11, 6.5), (x + 4.4, 24, 11.5), mat, rot=giro), B((x - 0.4, 14, 7), (x + 0.4, 23.5, 11), mat, rot=giro),
            B((x + 4, 14, 7), (x + 4.8, 23.5, 11), mat, rot=giro)]


def epi_cabideiro(g, casacos=3, capacetes=("plastico_amarelo", "plastico_vermelho", "plastico_branco")):
    """O CABIDEIRO DE PRONTIDÃO (EM 23): a estante aberta de tubo de aço vermelho (16 x 28 x 12), os ganchos, os casacos de combate
    pendurados (o caqui e o preto, as 2 faixas refletivas), os capacetes na prateleira de cima, as botas de borracha na de baixo."""
    B = g.B
    c = []
    for x in (0.5, 14.5):
        for z in (3.5, 14):
            c.append(B((x, 0, z), (x + 1, 28, z + 1), "aco_vermelho"))
    c += [B((0.5, 26, 3.5), (15.5, 27, 15), "aco_vermelho"), B((0.5, 2, 3.5), (15.5, 3, 15), "aco_vermelho"),
          B((1.5, 24.5, 8.6), (14.5, 25.2, 9.4), "aco_vermelho")]
    for k, x in enumerate((1.8, 6.2, 10.6)):
        c.append(B((x + 2, 23.5, 8.8), (x + 2.6, 24.6, 9.2), "ferro_escuro"))
        if k < casacos:
            c += _casaco(g, x, "d3a_casaco" if k != 1 else "d3a_casaco_preto")
    for k, x in enumerate((1.5, 6, 10.5)):
        if k < len(capacetes):
            c += [B((x, 27, 5.5), (x + 4, 28.6, 10.5), capacetes[k]), B((x + 0.6, 28.6, 6.2), (x + 3.4, 29.8, 9.8), capacetes[k])]
    for k in range(min(casacos, 3)):
        c += _do_calcado(g, calcado.bota_de_bombeiro(1.5 + 4.6 * k, 4.5), BOTA)
    return c


def epi_kit(g, tombada=False, casaco=False):
    """O KIT DE SAÍDA RÁPIDA (EM 23), no chão ao lado da baia: o par de botas de borracha (o módulo do calçado) com a calça de combate
    arriada em volta do cano (a sanfona) e os suspensórios por cima, caídos; com uma bota tombada; com o casaco jogado em cima. A farda vazia."""
    B = g.B
    c = _do_calcado(g, calcado.bota_de_bombeiro(3.5, 4), BOTA)
    c += _do_calcado(g, calcado.bota_de_bombeiro(9, 4.5, de_pe=not tombada, giro=22.5 if tombada else 0.0), BOTA)
    c += [B((2.5, 3.5, 6.5), (8.5, 7.5, 13), "d3a_calca"), B((2.2, 5, 6.2), (8.8, 6.5, 13.3), "d3a_calca")]
    if not tombada:
        c += [B((8, 3.5, 7), (14, 7.5, 13.5), "d3a_calca"), B((7.7, 5, 6.7), (14.3, 6.5, 13.8), "d3a_calca")]
    c += [B((3.5, 0, 13.5), (4.3, 0.4, 16), "plastico_vermelho"), B((11.5, 0, 13.5), (12.3, 0.4, 16), "plastico_vermelho")]
    if casaco:
        giro = {"origin": [8, 8, 8], "axis": "y", "angle": 22.5}
        c += [B((2, 7.5, 3), (14, 9, 13), "d3a_casaco", rot=giro), B((0.5, 7.5, 5), (2.5, 8.6, 12), "d3a_casaco", rot=giro)]
    return c


def _roupa(g, x0, x1, mat, rasgada=False):
    """A ROUPA ENCAPSULADA pendurada (EM 25), de x0 a x1: o capuz com o VISOR largo (a parede atrás: nenhum rosto), o macacão inteiro de
    borracha, as luvas e as botas pretas presas, o zíper na textura; a rasgada, a manga caída e o rasgo."""
    B = g.B
    w = x1 - x0
    m = x0 + w / 2
    c = [B((m - w * 0.3, 20, 9.5), (m + w * 0.3, 26, 14), mat), B((m - w * 0.25, 21, 9.1), (m + w * 0.25, 25, 9.5), "d3a_visor"),
         B((x0 + w * 0.12, 8, 10), (x1 - w * 0.12, 20.5, 14), mat),
         B((x0, 10 if not rasgada else 7, 10.5), (x0 + w * 0.13, 20, 13.5), mat),
         B((x1 - w * 0.13, 10, 10.5), (x1, 20, 13.5), mat),
         B((x0, 8 if not rasgada else 5, 10.8), (x0 + w * 0.13, 10 if not rasgada else 7, 13.2), "plastico_preto"),
         B((x1 - w * 0.13, 8, 10.8), (x1, 10, 13.2), "plastico_preto"),
         B((x0 + w * 0.15, 0.5, 10.5), (m - 0.2, 8, 13.6), mat), B((m + 0.2, 0.5, 10.5), (x1 - w * 0.15, 8, 13.6), mat),
         B((x0 + w * 0.13, 0.5, 10), (m - 0.1, 3, 14), "plastico_preto"), B((m + 0.1, 0.5, 10), (x1 - w * 0.13, 3, 14), "plastico_preto")]
    if rasgada:
        c.append(B((m - w * 0.2, 12, 9.8), (m + w * 0.1, 16, 10.05), "ferro_escuro"))
    return c


def roupa_de_protecao(g, mat="d3a_roupa_amarela", duas=False, so_contador=False, contador=False, rasgada=False):
    """A ROUPA DE PRODUTOS PERIGOSOS no cabide da parede (EM 25): o gancho e o cabide, a roupa (a amarela, a laranja, a rasgada, duas lado a
    lado); o CONTADOR DE RADIAÇÃO na prateleirinha (a caixa amarela com a sonda no cabo espiral e o mostrador de agulha, mudo)."""
    B = g.B
    c = [B((7, 27, 14), (9, 28, 16), "ferro_escuro"), B((3, 25.5, 13), (13, 26.5, 14), "ferro_escuro")]
    if not so_contador:
        if duas:
            c += _roupa(g, 0.5, 7.5, "d3a_roupa_amarela") + _roupa(g, 8.5, 15.5, "d3a_roupa_laranja")
        else:
            c += _roupa(g, 1.5, 14.5, mat, rasgada)
    if so_contador or contador:
        y = 14 if so_contador else 15.5
        xs = 4 if so_contador else 12
        c += [B((xs - 2, y - 1, 12), (xs + 4, y, 16), "aco_cinza"), B((xs - 1, y, 12.5), (xs + 3, y + 3, 15.5), "plastico_amarelo", {"north": "d3a_mostrador"}),
              B((xs + 3, y, 13), (xs + 3.8, y + 1, 15), "plastico_preto"), B((xs + 3.2, y - 1, 13.5), (xs + 3.6, y, 13.9), "plastico_preto")]
    return c


def roupa_amontoada(g, mat="d3a_roupa_amarela", so_contador=False):
    """A roupa CAÍDA AMONTOADA no chão (o tombado: o macacão murcho, o visor para cima); só o contador, o contador caído."""
    B = g.B
    if so_contador:
        return [B((5, 0, 5), (11, 3, 8), "plastico_amarelo", {"up": "d3a_mostrador"}), B((11, 0, 6), (13, 1, 7), "plastico_preto")]
    return [B((2, 0, 3), (14, 2.5, 14), mat), B((3.5, 2.5, 4.5), (12, 4, 12.5), mat), B((5, 2.5, 9), (11, 5.5, 14), mat, {"up": "d3a_visor"}),
            B((0.5, 0, 6), (3, 1.5, 9), "plastico_preto"), B((12.5, 0, 2), (15, 2, 5), "plastico_preto")]


def mancha_na_baia(g, calcos=2):
    """A MANCHA DE ÓLEO no piso da baia vazia (a camada) com os CALÇOS amarelos do caminhão que saiu: os dois, nenhum, um caído de lado."""
    B = g.B
    c = [B((0, 0, 0), (16, 0.1, 16), "d3a_oleo", sem=("north", "south", "east", "west", "down"))]
    if calcos == 2:
        for x in (2, 10):
            c += [B((x, 0, 3), (x + 4, 1.2, 6.5), "plastico_amarelo"),
                  B((x, 1, 3.4), (x + 4, 2.4, 5.6), "plastico_amarelo", rot={"origin": [x + 2, 1, 6.5], "axis": "x", "angle": -22.5})]
    elif calcos == 1:
        c += [B((3, 0, 9), (5.5, 4, 12.5), "plastico_amarelo", rot={"origin": [4, 0, 10.5], "axis": "y", "angle": 22.5})]
    return c


def _lateral(g, z0, x0=0, x1=16):
    return [g.B((x0, 0, z0), (x1, 8, z0 + 1), "cromado")]


def esteira_reta(g, lona=True, mala=False):
    """A ESTEIRA DE BAGAGEM (AE 2, ⚑) PARADA, a reta (ao longo de x): a lona de borracha preta de 8 px sobre os roletes, as laterais de chapa
    de inox, os pés de cantoneira; sem a lona (só os roletes); com a mala esquecida em cima (a rígida deitada)."""
    B = g.B
    c = _lateral(g, 3) + _lateral(g, 12) + [B((0, 5, 4), (16, 6.5, 12), "d3a_roletes")]
    for x in (1, 14):
        c += [B((x, 0, 4.5), (x + 1, 5, 5.5), "ferro_escuro"), B((x, 0, 10.5), (x + 1, 5, 11.5), "ferro_escuro")]
    if lona:
        c.append(B((0, 6.5, 4), (16, 7.5, 12), "esteira"))
    if mala:
        c += [B((3, 7.5, 5), (13, 10.5, 11), "plastico_azul"), B((7, 10.5, 7.5), (9, 11.2, 8.5), "plastico_preto"),
              B((3, 7.5, 7.7), (13, 10.6, 8.3), "ferro_escuro")]
    return c


def esteira_curva(g):
    """A CURVA da esteira (a lona em leque): vem do oeste (x = 0) e vira para o sul (z = 16), a quina de fora no nordeste."""
    B = g.B
    return [B((0, 0, 3), (13, 8, 4), "cromado"), B((12, 0, 4), (13, 8, 16), "cromado"), B((0, 0, 12), (4, 8, 13), "cromado"),
            B((3, 0, 13), (4, 8, 16), "cromado"), B((0, 5, 4), (12, 6.5, 12), "d3a_roletes"), B((4, 5, 12), (12, 6.5, 16), "d3a_roletes"),
            B((0, 6.5, 4), (12, 7.5, 12), "esteira"), B((4, 6.5, 12), (12, 7.5, 16), "esteira"), B((10, 0, 5), (11, 5, 6), "ferro_escuro")]


def esteira_boca(g, tiras="d3a_tiras"):
    """A BOCA da esteira: vem do norte (z = 0), desce numa rampa e some no rasgo escuro do piso (só desenho: nada é cavado), com a CORTINA DE
    TIRAS pendurada no arco de inox (as 7 tiras amareladas; com as tiras faltando)."""
    B = g.B
    rampa = {"origin": [8, 7, 0], "axis": "x", "angle": -22.5}
    return [B((3, 0, 0), (4, 8, 10), "cromado"), B((12, 0, 0), (13, 8, 10), "cromado"),
            B((4, 6.5, 0), (12, 7.5, 10), "esteira", rot=rampa), B((4, 5, 0), (12, 6.5, 6), "d3a_roletes"),
            B((4, 0, 9.5), (12, 0.1, 15), "plastico_preto", sem=("north", "south", "east", "west", "down")),
            B((3, 0, 9), (4, 14, 10), "cromado"), B((12, 0, 9), (13, 14, 10), "cromado"), B((3, 13, 9), (13, 14, 10), "cromado"),
            B((4, 3, 9.35), (12, 13, 9.65), tiras, sem=("east", "west", "up", "down"))]


def _tunel(g, cortina="d3a_chumbo", arrombado=False, mala=False):
    """O TÚNEL do raio-x (AE 5), a cabeceira, DESLIGADO: o gabinete bege-acinzentado de 20 px, o vão com as cortinas de chumbo de tiras pretas
    nas duas bocas, a esteira por dentro, o painel do operador de lado com o monitor apagado; arrombado (a tampa caída de lado, os fios para
    fora: o saque do cobre); a mala presa no túnel, meio para fora."""
    B = g.B
    c = [B((0, 0, 1), (3, 20, 15), "d3a_gabinete"), B((13, 0, 1), (16, 20, 15), "d3a_gabinete"), B((3, 14, 1), (13, 20, 15), "d3a_gabinete"),
         B((3, 0, 1), (13, 4, 15), "d3a_gabinete"), B((3, 4, 0), (13, 5, 16), "esteira"),
         B((3, 5, 1.2), (13, 14, 1.5), cortina, sem=("east", "west", "up", "down")),
         B((3, 5, 14.5), (13, 14, 14.8), cortina, sem=("east", "west", "up", "down"))]
    if arrombado:
        c += [B((16, 0, 3), (16.6, 9, 12), "d3a_gabinete", rot={"origin": [16, 0, 7.5], "axis": "z", "angle": -45}),
              B((15.4, 10, 5), (16, 16, 11), "plastico_preto"), B((15.9, 11, 6), (16.8, 11.4, 6.4), "plastico_vermelho"),
              B((15.9, 12.5, 8), (17, 12.9, 8.4), "plastico_amarelo"), B((15.9, 13.6, 9.5), (16.6, 14, 9.9), "plastico_azul")]
    else:
        c += [B((15.2, 10, 4), (16, 15, 10), "plastico_preto", {"east": "tela"}), B((15.2, 8, 5), (16.4, 9, 9), "plastico_preto")]
    if mala:
        c += [B((4, 5, -3), (12, 10, 4), "plastico_vermelho"), B((7, 10, -1), (9, 10.6, 1), "plastico_preto")]
    return c


def _mesa_de_roletes(g, bandejas=0, pertences=False):
    """A MESA DE ROLETES da saída (os pés do raio-x): os roletes, as guardas de inox, o batente no fim, os pés; as bandejas em pilha; a
    bandeja com os pertences (o cinto, as chaves, as moedas: só formas)."""
    B = g.B
    c = [B((3, 4, 0), (13, 5, 16), "d3a_roletes"), B((2, 0, 0), (3, 6, 16), "cromado"), B((13, 0, 0), (14, 6, 16), "cromado"),
         B((3, 5, 0), (13, 7, 1), "cromado")]
    for z in (1, 14):
        c += [B((3.5, 0, z), (4.5, 4, z + 1), "ferro_escuro"), B((11.5, 0, z), (12.5, 4, z + 1), "ferro_escuro")]
    if bandejas:
        c.append(B((4, 5, 4), (12, 5 + bandejas, 12), "d3a_bandeja"))
    if pertences:
        c += [B((4, 5, 6), (12, 6, 12), "d3a_bandeja"), B((5, 6, 7), (11, 6.3, 7.6), "couro"), B((8, 6, 9), (9.5, 6.5, 10.5), "cromado"),
              B((5.5, 6, 10), (6.3, 6.2, 10.8), "latao"), B((6.6, 6, 9.6), (7.4, 6.2, 10.4), "latao")]
    return c


def raio_x(g, **k):
    """As duas partes do raio-x numa variante (a base 6: o de dois blocos com a variante)."""
    t = {a: k[a] for a in ("cortina", "arrombado", "mala") if a in k}
    m = {a: k[a] for a in ("bandejas", "pertences") if a in k}
    return {"cabeceira": lambda: _tunel(g, **t), "pes": lambda: _mesa_de_roletes(g, **m)}


def bandejas(g, forma="pilha"):
    """As BANDEJAS da revista (AE 5; a camada passável): a pilha alta de bandejas de plástico cinza, a baixa, caídas em leque, a com os
    pertences, a virada."""
    B = g.B
    if forma == "pilha":
        return [B((1, 0, 3), (15, 6, 13), "d3a_bandeja"), B((1.5, 6, 3.5), (14.5, 6.5, 12.5), "d3a_bandeja")]
    if forma == "baixa":
        return [B((1, 0, 3), (15, 2.5, 13), "d3a_bandeja")]
    if forma == "leque":
        c = []
        for k, a in enumerate((-22.5, 0, 22.5, 45)):
            c.append(B((2 + k, 0.4 * k, 3), (12 + k, 0.4 * k + 1, 10), "d3a_bandeja", rot={"origin": [7 + k, 0, 8], "axis": "y", "angle": a} if a else None))
        return c
    if forma == "pertences":
        return [B((1, 0, 3), (15, 1.5, 13), "d3a_bandeja"), B((3, 1.5, 5), (13, 1.8, 6), "couro"), B((9, 1.5, 8), (11, 2.1, 10), "cromado"),
                B((4, 1.5, 9), (5, 1.8, 10), "latao"), B((5.5, 1.5, 10.5), (6.5, 1.8, 11.5), "latao")]
    return [B((1, 0, 3), (15, 1.5, 13), "d3a_bandeja", {"up": "plastico_preto"})]


def portico(g, mat="d3a_portico", sem_painel=False, fita=False):
    """O PÓRTICO DETECTOR (AE 6), DESLIGADO: o arco de 30 px, os dois painéis laterais com as fileiras de furinhos do sensor, a trave de cima
    com a coluna de luzinhas apagadas, o tapete de borracha entre os pés; o vão do meio passa. Sem um painel (a trave torta, pendurada); com a
    fita de interdição amarrada de lado a lado."""
    B = g.B
    c = [B((0, 0, 5), (2.5, 26, 11), mat), B((0, 0, 3.5), (2.5, 1, 12.5), "ferro_escuro"), B((2.5, 0, 4), (13.5, 0.4, 12), "borracha")]
    if sem_painel:
        c.append(B((0, 25, 4.5), (15, 28.5, 11.5), "plastico_preto", {"north": "d3a_luzes", "south": "d3a_luzes"},
                   rot={"origin": [1, 26, 8], "axis": "z", "angle": -22.5}))
    else:
        c += [B((13.5, 0, 5), (16, 26, 11), mat), B((13.5, 0, 3.5), (16, 1, 12.5), "ferro_escuro"),
              B((0, 26, 4.5), (16, 30, 11.5), "plastico_preto", {"north": "d3a_luzes", "south": "d3a_luzes"})]
    if fita:
        c.append(B((2.5, 12, 7.8), (13.5, 13.4, 8.2), "tecido_vermelho"))
    return c


def balcao_do_portao(g, monitor=True, papeis=False, microfone_torto=False):
    """O BALCÃO DO PORTÃO (AE 11), o púlpito: a caixa de laminado cinza-escuro com o tampo inclinado, o monitor embutido apagado, o leitor do
    cartão de embarque, o microfone de haste; sem o monitor (o furo e os cabos); com os papéis sem letra no tampo; o microfone torto."""
    B = g.B
    inclinado = {"origin": [8, 15, 8], "axis": "x", "angle": -22.5}
    # a 1ª rodada (31/10/2026): a caixa cinza inteira lia como uma lixeira; o rodapé escuro recuado, a faixa azul da companhia na frente (sem
    # letra) e as quinas de alumínio fazem o púlpito
    c = [B((3, 0, 5), (13, 1.5, 11), "ferro_escuro"), B((2, 1.5, 4), (14, 15, 12), "d3d_laminado"),
         B((1.8, 6, 3.6), (14.2, 11, 4), "aco_azul", sem=("south",)),
         B((1.6, 1.5, 3.6), (2.2, 15, 4.2), "cromado"), B((13.8, 1.5, 3.6), (14.4, 15, 4.2), "cromado"),
         B((1.5, 14.6, 3.5), (14.5, 15.6, 12.5), "d3d_laminado", rot=inclinado),
         B((10, 15.6, 4.4), (13, 17, 6.2), "plastico_preto", {"north": "tela"})]
    if monitor:
        c.append(B((4, 15.6, 6), (12, 16, 11), "plastico_preto", {"up": "tela"}, rot=inclinado))
    else:
        c += [B((4, 15.6, 6), (12, 15.7, 11), "plastico_preto", rot=inclinado), B((6, 13, 7.5), (6.4, 16.2, 7.9), "plastico_preto"),
              B((9, 13.5, 8.5), (9.4, 16.3, 8.9), "plastico_vermelho")]
    if papeis:
        c.append(B((3.5, 16.05, 5), (8, 16.3, 10), "papel", rot=inclinado))
    haste = {"origin": [3.2, 16, 9], "axis": "z", "angle": 45} if microfone_torto else None
    c += [B((3, 15.6, 9), (3.4, 18.4, 9.4), "ferro_escuro", rot=haste), B((2.9, 18.2, 8.2), (3.5, 18.6, 9.4), "ferro_escuro", rot=haste)]
    return c


def painel(g, tex="d3a_palhetas", torto=False, suspenso=False, tortas=False):
    """O PAINEL DE PALHETAS (AE 14, ⚑), VAZIO (sem letra nem número): o bloco de 16 x 16 que emenda com os vizinhos, a moldura de alumínio
    preto em cima e embaixo, as 4 fileiras de palhetas; na PAREDE NO ALTO (encostado: a base 2) ou SUSPENSO no teto (no bloco debaixo dele:
    a base 1; desde 05/11/2026 encostado no teto pelo perfil de fixação, sem ar entre ele e o teto); pendurado torto (preso por uma ponta);
    as palhetas tortas saltando."""
    B = g.B
    if suspenso:
        # ⛑ 05/11/2026 (as respostas do dono: nada flutuando, "se puder apoiá-lo... seria aceitável"): o painel ENCOSTADO no teto pelo perfil
        # de fixação da largura toda; antes, dois cabos de 0,4 px (que somem de longe) e 2,5 px de ar entre o painel e o teto. A UV é a de
        # antes (uvdy): as palhetas não mudam
        return [B((0, 4, 7), (16, 15, 9), "d3a_moldura", {"north": tex, "south": tex}, uvdy=2),
                B((0, 14.5, 6.6), (16, 15.5, 9.4), "d3a_moldura", uvdy=2), B((0, 3.5, 6.6), (16, 4.5, 9.4), "d3a_moldura", uvdy=2),
                B((0, 15.5, 7.2), (16, 16, 8.8), "ferro_escuro")]
    giro = {"origin": [0, 15, 15], "axis": "z", "angle": -22.5} if torto else None
    c = [B((0, 1, 14), (16, 15, 16), "d3a_moldura", {"north": tex}, rot=giro), B((0, 14.5, 13.5), (16, 15.5, 16), "d3a_moldura", rot=giro),
         B((0, 0.5, 13.5), (16, 1.5, 16), "d3a_moldura", rot=giro)]
    if tortas:
        c += [B((3, 7, 13.4), (5, 10, 13.8), "plastico_branco", rot={"origin": [4, 10, 13.8], "axis": "x", "angle": 22.5}),
              B((11, 3, 13.4), (13, 6, 13.8), "plastico_amarelo", rot={"origin": [12, 6, 13.8], "axis": "x", "angle": 22.5})]
    return c


def palhetas_caidas(g):
    """As PALHETAS CAÍDAS no chão (o tombado do painel: a camada dos quadradinhos pretos e brancos, e umas soltas em relevo)."""
    B = g.B
    return [B((0, 0, 0), (16, 0.15, 16), "d3a_palhetas_chao", sem=("north", "south", "east", "west", "down")),
            B((4, 0, 5), (6, 0.4, 8), "plastico_preto"), B((10, 0, 9), (12, 0.4, 12), "plastico_branco")]


def monitor_de_voo(g, telas=(True, True), trincada=False, torto=False):
    """O MONITOR DE VOO (AE 15, ⚑), APAGADO, pendurado no teto (a base 1: o bloco debaixo dele): o tubo de 1 px, o suporte e as duas telas
    planas de costas uma para a outra (a moldura preta fina, o preto-azulado com o reflexo); uma trincada em teia; uma ou as duas faltando (o
    suporte com os cabos pendurados); o torto, pendurado por um cabo (de 1 px, com a braçadeira no teto: 05/11/2026)."""
    B = g.B
    giro = {"origin": [2, 10, 8], "axis": "z", "angle": 22.5} if torto else None
    c = [B((6.5, 15.6, 6.5), (9.5, 16, 9.5), "aco_cinza")]
    if torto:
        # ⛑ 05/11/2026 (nada flutuando): o cabo que segura o torto com 1 px (o de 0,3 px sumia de longe e a tela parecia solta no ar) e a
        # braçadeira dele no teto
        c += [B((1.5, 10, 7.5), (2.5, 16, 8.5), "plastico_preto"), B((1, 15.4, 7), (3, 16, 9), "aco_cinza"),
              B((12, 8, 7.8), (12.3, 11, 8.1), "plastico_preto")]
    else:
        c.append(B((7.5, 10.6, 7.5), (8.5, 15.6, 8.5), "aco_cinza"))
    c.append(B((1, 10, 7.2), (15, 10.6, 8.8), "ferro_escuro", rot=giro))
    if telas[0]:
        c.append(B((1, 2, 7), (15, 10, 8), "plastico_preto", {"north": "d3a_tela_trincada" if trincada else "tela"}, rot=giro))
    if telas[1]:
        c.append(B((1, 2, 8), (15, 10, 9), "plastico_preto", {"south": "tela"}, rot=giro))
    if not telas[0] or not telas[1]:
        c += [B((4, 5.5, 7.7), (4.3, 10, 8), "plastico_preto", rot=giro), B((11, 7, 7.7), (11.3, 10, 8), "plastico_vermelho", rot=giro)]
    return c


def monitor_caido(g):
    """O MONITOR CAÍDO no chão (o tombado: as telas estilhaçadas, o suporte e o tubo do lado)."""
    B = g.B
    return [B((1, 0, 3), (15, 1, 11), "plastico_preto", {"up": "d3a_tela_trincada"}), B((2, 0, 11.5), (14, 0.6, 13), "ferro_escuro"),
            B((3, 0, 13.5), (13, 1, 14.5), "aco_cinza"), B((10, 0, 1), (11, 0.2, 2), "vidro")]


def placa(g, tex, forma="suspensa"):
    """A PLACA DE PICTOGRAMA (AE 16): a caixa de 16 x 8 x 2 px com a figura nas duas faces (o fundo amarelo com a figura preta, ou o azul
    com a branca); suspensa no teto (a base 1; desde 05/11/2026 encostada nele pelo perfil de fixação), pendurada por uma ponta (inclinada,
    presa no pedaço do perfil), na parede (encostada: a base 2)."""
    B = g.B
    if forma == "parede":
        return [B((0, 4, 14), (16, 12, 16), "plastico_preto", {"north": tex})]
    # ⛑ 05/11/2026 (as respostas do dono: nada flutuando): a placa ENCOSTADA no teto pelo perfil de fixação (antes, dois cabos de 0,3 px e
    # 4 px de ar entre ela e o teto); a pendurada, presa por uma ponta no pedaço do perfil que ficou (antes, um cabo de 0,3 px no ar). A UV é
    # a de antes (uvdy): a figura não muda
    if forma == "pendurada":
        giro = {"origin": [0.5, 15, 8], "axis": "z", "angle": -22.5}
        return [B((0, 7, 7), (16, 15, 9), "plastico_preto", {"north": tex, "south": tex}, rot=giro, uvdy=3),
                B((0, 15, 7.3), (4, 16, 8.7), "ferro_escuro")]
    return [B((0, 7, 7), (16, 15, 9), "plastico_preto", {"north": tex, "south": tex}, uvdy=3), B((0, 15, 7.3), (16, 16, 8.7), "ferro_escuro")]


def placa_caida(g, tex):
    """A PLACA CAÍDA no chão (o tombado: a figura para cima) e o cabo solto."""
    B = g.B
    return [B((0, 0, 4), (16, 1.5, 12), "plastico_preto", {"up": tex}), B((2, 0, 12.5), (10, 0.3, 12.8), "ferro_escuro")]


def carrinho(g, mala=False, mochila=False, fila=False, sem_roda=False, sem_cesta=False):
    """O CARRINHO DE BAGAGEM (AE 21): a plataforma baixa de chapa ranhurada, a cestinha de arame na frente do alto, o puxador em U com a
    barra do freio de borracha, as duas rodas grandes atrás e as rodinhas da frente; com a mala e a bolsa; com a mochila na cestinha; a fila
    de três encaixados (as vizinhas emendam a fila); sem uma roda (caído para um canto)."""
    B = g.B
    if fila:
        c = [B((3.5, 2, 0), (12.5, 2.6, 16), "d3a_galvanizado")]
        for z in (3, 8.5, 14):
            c += [B((3.5, 2, z), (4.3, 15, z + 0.8), "d3a_galvanizado"), B((11.7, 2, z), (12.5, 15, z + 0.8), "d3a_galvanizado"),
                  B((3.5, 14.2, z), (12.5, 15, z + 0.8), "d3a_galvanizado"), B((3.2, 13.6, z + 0.8), (12.8, 14.4, z + 1.6), "borracha"),
                  B((2.5, 0, z - 1), (3.5, 4, z + 2), "borracha"), B((12.5, 0, z - 1), (13.5, 4, z + 2), "borracha")]
        return c
    giro = {"origin": [3, 0, 12], "axis": "z", "angle": 22.5} if sem_roda else None
    c = [B((3.5, 2, 1), (12.5, 2.6, 11), "d3a_galvanizado", rot=giro), B((3.5, 2, 11), (4.3, 15, 11.8), "d3a_galvanizado", rot=giro),
         B((11.7, 2, 11), (12.5, 15, 11.8), "d3a_galvanizado", rot=giro), B((3.5, 14.2, 11), (12.5, 15, 11.8), "d3a_galvanizado", rot=giro),
         B((3.2, 13.6, 11.8), (12.8, 14.4, 12.6), "borracha", rot=giro), B((4, 0, 1), (5, 2, 2.5), "borracha", rot=giro),
         B((11, 0, 1), (12, 2, 2.5), "borracha", rot=giro), B((12.5, 0, 10.5), (13.5, 4, 14.5), "borracha", rot=giro)]
    if not sem_roda:
        c.append(B((2.5, 0, 10.5), (3.5, 4, 14.5), "borracha"))
    if not sem_cesta:
        c.append(B((4, 9, 9), (12, 11, 11), "grade", rot=giro))
    if mala:
        c += [B((4.5, 2.6, 1.5), (11.5, 8, 9.5), "plastico_azul"), B((5, 8, 2.5), (11, 10.5, 8.5), "d3a_lona_bolsa")]
    if mochila:
        c.append(B((5.5, 10, 8.5), (10.5, 14, 11), "tecido_vermelho"))
    return c


def organizador(g, fita="tecido_azul", arrebentada=False, sem_fita=False, so_base=False):
    """As VARIANTES DO ORGANIZADOR DE FILA (AE 9; o 0 é o de hoje: a fita azul): a vermelha, a preta, a arrebentada pendurada até o chão
    (enrolada), sem a fita (o cassete vazio, o puxador na boca), só a base (o poste arrancado: o disco de ferro)."""
    B = g.B
    if so_base:
        return [B((4.5, 0, 4.5), (11.5, 1, 11.5), "ferro_escuro"), B((7, 1, 7), (9, 1.8, 9), "cromado")]
    c = [B((5, 0, 5), (11, 1, 11), "ferro_escuro"), B((6, 1, 6), (10, 1.5, 10), "ferro_escuro"), B((7.2, 1.5, 7.2), (8.8, 14, 8.8), "cromado"),
         B((6.8, 14, 6.8), (9.2, 15, 9.2), "cromado"), B((8.8, 12, 7.5), (9.8, 13.6, 8.5), "ferro_escuro")]
    if arrebentada:
        c += [B((9.8, 1, 7.8), (10.4, 12.4, 8.2), fita), B((10, 0, 6), (13, 0.4, 9.5), fita)]
    elif sem_fita:
        c.append(B((9.8, 12.5, 7.7), (10.4, 13.3, 8.3), "ferro_escuro"))
    else:
        c.append(B((9.8, 12.2, 7.8), (16, 13.4, 8.2), fita))
    return c


def mesa_radio(g):
    """O 7º desenho da MESA DE ESCRITÓRIO (a central_de_radio, a variante na mesa; a base 6): o RÁDIO DE BASE mudo (a caixa preta com os
    botões e o mostrador verde apagado), o microfone de mesa no pedestal, a caixinha do alto-falante e o fio da antena subindo."""
    B = g.B
    return g.mesa_lisa() + [B((2.5, 12, 3), (10.5, 15.5, 9), "plastico_preto", {"north": "d3a_radio"}),
                            B((12, 12, 4.5), (13.6, 12.5, 6.1), "ferro_escuro"), B((12.6, 12.5, 5), (13, 15, 5.6), "ferro_escuro"),
                            B((12.2, 15, 4.8), (13.4, 16.2, 5.8), "ferro_escuro"), B((11, 12, 8), (14.5, 15, 10.5), "plastico_preto"),
                            B((1, 12, 13.6), (1.4, 16, 14), "plastico_preto")]


# ======================================================================================================== os móveis novos


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {
        "mesa_de_interrogatorio": lambda: mesa_de_interrogatorio(g),
        "central_de_radio": lambda: central_de_radio(g),
        "quadro_de_investigacao": lambda: quadro(g),
        "riscos_na_parede": lambda: riscos_na_parede(g, "d3a_riscos_poucos"),
        "epi_de_prontidao": lambda: epi_cabideiro(g),
        "roupa_de_protecao_quimica": lambda: roupa_de_protecao(g),
        "mancha_na_baia": lambda: mancha_na_baia(g),
        "esteira_de_bagagem": lambda: esteira_reta(g),
        "esteira_de_raio_x": lambda: _tunel(g),
        "bandejas_da_revista": lambda: bandejas(g),
        "portico_detector": lambda: portico(g),
        "balcao_do_portao": lambda: balcao_do_portao(g),
        "painel_de_palhetas": lambda: painel(g),
        "monitor_de_voo": lambda: monitor_de_voo(g),
        "placa_de_pictograma": lambda: placa(g, "d3a_picto_0_amarela"),
        "carrinho_de_bagagem": lambda: carrinho(g),
    }
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 2A no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje no organizador de fila e na mesa de escritório). O raio-x (de dois blocos) tem as duas partes em cada uma."""
    pictos = [(n, cor) for cor in ("amarela", "azul") for n in range(6)]
    return {
        "mesa_de_escritorio": list(g.VARIANTES["mesa_de_escritorio"]) + [lambda: mesa_radio(g)],
        "organizador_de_fila": [lambda: organizador(g, "tecido_vermelho"), lambda: organizador(g, "plastico_preto"),
                                lambda: organizador(g, arrebentada=True), lambda: organizador(g, sem_fita=True), lambda: organizador(g, so_base=True)],
        "mesa_de_interrogatorio": [lambda: mesa_de_interrogatorio(g, algemas=True), lambda: mesa_de_interrogatorio(g, pasta=True),
                                   lambda: mesa_de_interrogatorio(g, algemas=True, pasta=True)],
        "central_de_radio": [lambda: central_de_radio(g, radios=False, carregador=2), lambda: central_de_radio(g, carregador=3, microfone_no_chao=True),
                             lambda: central_de_radio(g, militar=True, carregador=4), lambda: central_de_radio(g, radios=False, carregador=0, militar=True)],
        "quadro_de_investigacao": [lambda: quadro(g, "d3a_quadro_alfinetes"), lambda: quadro(g, "d3a_quadro_fotos", fotos=True),
                                   lambda: quadro(g, "d3a_quadro_fotos", fotos=True, despencado=1), lambda: quadro(g, "d3a_quadro_rasgado"),
                                   lambda: quadro(g, "d3a_quadro_fotos", despencado=2, no_chao=True)],
        "riscos_na_parede": [lambda t=t: riscos_na_parede(g, t) for t in ("d3a_riscos_cheia", "d3a_riscos_desenho", "d3a_riscos_x",
                                                                          "d3a_riscos_carvao", "d3a_riscos_apagados", "d3a_riscos_altura")],
        "epi_de_prontidao": [lambda: epi_cabideiro(g, 1, ("plastico_amarelo",)), lambda: epi_cabideiro(g, 0, ("plastico_branco",)),
                             lambda: epi_kit(g), lambda: epi_kit(g, tombada=True), lambda: epi_kit(g, casaco=True)],
        "roupa_de_protecao_quimica": [lambda: roupa_de_protecao(g, "d3a_roupa_laranja"), lambda: roupa_de_protecao(g, rasgada=True),
                                      lambda: roupa_de_protecao(g, duas=True), lambda: roupa_de_protecao(g, so_contador=True),
                                      lambda: roupa_de_protecao(g, contador=True)],
        "mancha_na_baia": [lambda: mancha_na_baia(g, 0), lambda: mancha_na_baia(g, 1)],
        "esteira_de_bagagem": [lambda: esteira_curva(g), lambda: esteira_boca(g), lambda: esteira_boca(g, "d3a_tiras_faltando"),
                               lambda: esteira_reta(g, lona=False), lambda: esteira_reta(g, mala=True)],
        "esteira_de_raio_x": [raio_x(g, cortina="d3a_chumbo_rasgado"), raio_x(g, arrombado=True), raio_x(g, mala=True), raio_x(g, bandejas=3),
                              raio_x(g, pertences=True)],
        "bandejas_da_revista": [lambda: bandejas(g, "leque"), lambda: bandejas(g, "pertences"), lambda: bandejas(g, "virada"),
                                lambda: bandejas(g, "baixa")],
        "portico_detector": [lambda: portico(g, "d3a_portico_cinza"), lambda: portico(g, sem_painel=True), lambda: portico(g, fita=True)],
        "balcao_do_portao": [lambda: balcao_do_portao(g, monitor=False), lambda: balcao_do_portao(g, papeis=True),
                             lambda: balcao_do_portao(g, microfone_torto=True)],
        "painel_de_palhetas": [lambda: painel(g, "d3a_palhetas_faltando"), lambda: painel(g, "d3a_palhetas_tortas", tortas=True),
                               lambda: painel(g, "d3a_palhetas_vazias"), lambda: painel(g, "d3a_palhetas_faltando", torto=True),
                               lambda: painel(g, suspenso=True), lambda: painel(g, "d3a_palhetas_faltando", suspenso=True)],
        "monitor_de_voo": [lambda: monitor_de_voo(g, trincada=True), lambda: monitor_de_voo(g, (False, True)),
                           lambda: monitor_de_voo(g, (False, False)), lambda: monitor_de_voo(g, torto=True)],
        "placa_de_pictograma": [lambda n=n, c=c: placa(g, f"d3a_picto_{n}_{c}") for (n, c) in pictos[1:]]
        + [lambda: placa(g, "d3a_picto_5_amarela", "pendurada"), lambda: placa(g, "d3a_picto_5_azul", "pendurada"),
           lambda: placa(g, "d3a_picto_3_amarela", "parede"), lambda: placa(g, "d3a_picto_3_azul", "parede")],
        "carrinho_de_bagagem": [lambda: carrinho(g, mala=True), lambda: carrinho(g, mochila=True), lambda: carrinho(g, fila=True),
                                lambda: carrinho(g, sem_roda=True), lambda: carrinho(g, sem_cesta=True)],
    }


def duplos(g):
    """O de dois blocos da família: o raio-x (a cabeceira é o túnel; os pés, a mesa de roletes)."""
    return {"esteira_de_raio_x": {"cabeceira": lambda: _tunel(g), "pes": lambda: _mesa_de_roletes(g), "tira": None}}


def tombados(g):
    """Os tombados desenhados da família (o caído no chão de cada variante dos pendurados; a roupa amontoada; o EPI)."""
    t = {}
    for v in [""] + [f"_v{k}" for k in range(1, 7)]:
        t["painel_de_palhetas" + v] = lambda: palhetas_caidas(g)
    for v in [""] + [f"_v{k}" for k in range(1, 5)]:
        t["monitor_de_voo" + v] = lambda: monitor_caido(g)
    pictos = [(n, cor) for cor in ("amarela", "azul") for n in range(6)] + [(5, "amarela"), (5, "azul"), (3, "amarela"), (3, "azul")]
    for k, (n, c) in enumerate(pictos):
        t["placa_de_pictograma" + (f"_v{k}" if k else "")] = lambda n=n, c=c: placa_caida(g, f"d3a_picto_{n}_{c}")
    for k, mat in enumerate(("d3a_roupa_amarela", "d3a_roupa_laranja", "d3a_roupa_amarela", "d3a_roupa_laranja")):
        t["roupa_de_protecao_quimica" + (f"_v{k}" if k else "")] = lambda mat=mat: roupa_amontoada(g, mat)
    t["roupa_de_protecao_quimica_v4"] = lambda: roupa_amontoada(g, so_contador=True)
    t["roupa_de_protecao_quimica_v5"] = lambda: roupa_amontoada(g)
    return t
