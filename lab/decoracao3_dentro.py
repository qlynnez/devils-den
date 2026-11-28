# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FAMÍLIA D-dentro (a frente 1D da onda 1, 18/10/2026; o plano: docs/design/estudos/decoracao3/plano-onda1.md): os
móveis novos da 1D, que o lab/gera_decoracao.py junta ao MOVEIS dele (moveis), as variantes desenhadas (variantes: as dos novos e as da
gôndola, das prateleiras e dos caixas de hoje), os desenhos dos estados novos (abertos: as portas e as gavetas abertas, o aberto é o vazio;
quebrados: as mesas mancas, a cadeira desmontada, o sofá afundado, a TV estourada, a privada sem a tampa, o box sem o vidro, o balcão de
vidro estourado, as camas de estrado partido) e as texturas dela, que o lab/gera_texturas_decoracao.py junta ao MATERIAIS (materiais). Os
materiais da família levam o prefixo "d3d_". Só a 1D mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px; nada de letra (o nome de
marca nunca escrito: as latas, as caixinhas e os pacotes só com as faixas de cor; o que lembra uma marca sem o nome vale, e os números
pintados também: as regras do dono de 18/10/2026), nada aceso, sem água. O desenho do armário de armas aberto é da 1F (o
abertos dela, no lab/decoracao3_fora.py).
"""

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 1D no Mobilia
IDS = {
    "buffet": ("Buffet (balcão térmico, vazio)", "Buffet counter (empty)", False, "pickaxe"),
    "maca": ("Maca", "Gurney", True, "pickaxe"),
    "tv_no_suporte": ("TV no suporte (apagada)", "Wall-mounted TV (off)", False, "pickaxe"),
    "colchao_no_chao": ("Colchão no chão", "Mattress on the floor", False, "axe"),
    "tanque_de_lavar": ("Tanque de lavar (seco)", "Laundry sink (dry)", False, "pickaxe"),
    "balcao_de_check_in": ("Balcão do check-in", "Check-in counter", False, "pickaxe"),
    "assento_de_embarque": ("Assento de embarque", "Departure lounge seats", True, "pickaxe"),
    "prateleiras_caidas": ("Prateleiras caídas", "Fallen shelves", False, "pickaxe"),
    "produtos_no_chao": ("Produtos no chão", "Products on the floor", False, "pickaxe"),
    "berco": ("Berço (vazio)", "Crib (empty)", True, "axe"),
}


# ======================================================================================================== as texturas (16 x 16)


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def perfurado(nome, gasto):
        """O aço perfurado do assento de embarque: o cinza com os furinhos escuros em grade (a 2 px)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((122, 126, 130), r, 6)
        for y in range(1, N, 2):
            for x in range((y // 2) % 2, N, 2):
                m[y, x, :3] = (40, 42, 44)
        t.poeira(m, r, 0.05)
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1.5, 3), 0.6)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def tanque(nome, gasto):
        """O tampo do tanque de cimento: a tábua de esfregar (os sulcos deitados) e a beira lisa."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((166, 164, 156), r, 12)
        for y in range(2, N - 2, 2):
            m[y, 1:N - 1, :3] *= 0.78
        t.poeira(m, r, 0.08, (120, 114, 104))
        if gasto:
            t.rachaduras(m, r, 3, (80, 78, 72))
            t.manchas(m, r, 4, (96, 104, 84), (1.5, 3.5), 0.4)      # o limo seco
        return t.fim(m)

    def lata(nome, gasto):
        """O rótulo da lata de conserva, SEM letra: as beiras de metal, a faixa larga de cor e o filete claro (a cor pela coluna)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((168, 170, 174), r, 6)
        cores = [(170, 48, 40), (200, 160, 50), (60, 110, 60), (60, 90, 150)]
        for x in range(N):
            c = np.array(cores[(x // 4) % len(cores)], float)
            m[3:13, x, :3] = c
            m[7, x, :3] = np.clip(c * 1.6, 0, 255)
        m[2, :, :3] *= 0.7
        m[13, :, :3] *= 0.7
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1, 2.5), 0.7)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def caixinha(nome, gasto):
        """A caixinha de longa vida, SEM letra: o branco, a faixa azul embaixo e o quadradinho de cor (o leite, o suco)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((222, 222, 214), r, 5)
        m[10:14, :, :3] = (52, 92, 160)
        m[3:7, 4:9, :3] = (210, 170, 60)
        m[3:7, 10:13, :3] = (190, 70, 60)
        if gasto:
            t.manchas(m, r, 5, (150, 130, 90), (1.5, 3), 0.45)
            t.rachaduras(m, r, 2, (120, 116, 104))
        return t.fim(m)

    def pacote(nome, gasto):
        """O pacote de arroz (o plástico branco), SEM letra: a janelinha do grão e a faixa de cor."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((228, 226, 218), r, 5)
        m[2:5, :, :3] = (200, 60, 50)
        m[7:12, 4:12, :3] = (236, 230, 206)
        for _ in range(14):
            m[7 + r.integers(5), 4 + r.integers(8), :3] = (210, 200, 170)
        if gasto:
            t.manchas(m, r, 4, (150, 136, 100), (1.5, 3), 0.45)
        return t.fim(m)

    def grao(nome, gasto):
        """O grão espalhado no chão (recorte): os pontinhos do arroz e do feijão, o resto vazado."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = np.zeros((N, N, 4), float)
        for _ in range(46 if not gasto else 30):
            y, x = r.integers(N), r.integers(N)
            m[y, x, :3] = (232, 226, 206) if r.random() < 0.7 else (86, 50, 36)
            m[y, x, 3] = 255
        return t.fim(m)

    def mosquiteiro(nome, gasto):
        """O tule do mosquiteiro (recorte): a trama branca a cada 2 px; o gasto, rasgado (os buracos grandes)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = np.zeros((N, N, 4), float)
        for y in range(N):
            for x in range(N):
                if y % 2 == 0 or x % 2 == 0:
                    m[y, x, :3] = (226, 228, 222)
                    m[y, x, 3] = 255
        for _ in range(2 if not gasto else 5):
            cy, cx = r.integers(2, N - 2), r.integers(2, N - 2)
            m[cy - 2:cy + 2, cx - 1:cx + 3, 3] = 0
        return t.fim(m)

    def tela_estourada(nome, gasto):
        """A tela da TV estourada: o buraco preto do tubo e as lascas do vidro em volta."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((24, 26, 30), r, 4)
        yy, xx = np.mgrid[0:N, 0:N]
        d = np.sqrt((yy - 8) ** 2 + (xx - 7) ** 2)
        m[d < 5.5, :3] = (6, 6, 8)
        for _ in range(12):
            y, x = r.integers(N), r.integers(N)
            if 4.5 < d[y, x] < 8:
                m[y, x, :3] = (150, 156, 160)
        t.rachaduras(m, r, 3, (120, 126, 130))
        return t.fim(m)

    def ralo(cores, fundo, altura, alturas, larguras):
        """A frente da prateleira quase vazia (a do gasto de hoje, as caixinhas raras), nas duas versões."""
        def gerar(nome, gasto):
            return t._caixinhas(nome + ("" if gasto else "_i"), True, cores, fundo, altura, alturas, larguras)
        return gerar

    def filme(nome, gasto):
        """O plástico do fardo (recorte): os brilhos brancos riscados, o resto vazado; o gasto rasgado."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = np.zeros((N, N, 4), float)
        for _ in range(9):
            y, x = r.integers(N), r.integers(N)
            for i in range(r.integers(2, 6)):
                m[(y + i) % N, (x + i) % N, :3] = (236, 238, 240)
                m[(y + i) % N, (x + i) % N, 3] = 255
        for i in range(N):
            m[0, i, :3] = (220, 222, 224)
            m[0, i, 3] = 255
        return t.fim(m)

    produtos_cores = [(170, 50, 40), (60, 100, 160), (210, 180, 60), (80, 140, 70), (220, 220, 210), (200, 110, 40)]
    remedios_cores = [(225, 225, 220), (210, 214, 220), (230, 220, 200), (120, 170, 200), (200, 120, 120), (140, 190, 140)]
    return {
        "d3d_lencol": t.tecido((196, 206, 200)),
        "d3d_aco_perfurado": perfurado,
        "d3d_estofado_preto": t.tecido((40, 40, 46)),
        "d3d_laminado": t.plastico((118, 128, 140)),
        "d3d_fosco": t.plastico((204, 210, 212)),
        "d3d_tanque": tanque,
        "d3d_lata": lata,
        "d3d_caixinha": caixinha,
        "d3d_pacote": pacote,
        "d3d_grao": grao,
        "d3d_oleo": t.plastico((214, 176, 56)),
        "d3d_mosquiteiro": mosquiteiro,
        "d3d_tela_estourada": tela_estourada,
        "d3d_ultimos": ralo(produtos_cores, (54, 52, 50), 8, (3, 4, 5, 6), (2, 3, 3, 4)),
        "d3d_remedios_ralo": ralo(remedios_cores, (200, 200, 196), 5, (2, 3, 3), (1, 2, 2, 3)),
        "d3d_madeira_berco": t.madeira((206, 184, 146)),
        "d3d_filme": filme,
    }


# ======================================================================================================== os móveis novos


def _tudo_menos(*faces):
    return tuple(f for f in ("north", "south", "east", "west", "up", "down") if f not in faces)


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    B = g.B
    so_em_cima = _tudo_menos("up")
    lados = ("east", "west")

    def buffet():
        """O BUFFET do "por quilo": o corpo de inox (as vizinhas emendam), o tampo com as duas cubas VAZIAS (o fundo escuro), o vidro de
        proteção na frente (o lado do cliente) e em cima, nos montantes; nada quente, nada aceso."""
        c = [B((0, 0, 3), (16, 9, 15), "cromado", sem=lados), B((0, 9, 2.5), (16, 10, 15.5), "cromado", sem=lados),
             B((0, 0, 2.6), (16, 1, 3), "ferro_escuro", sem=lados), B((0, 5, 2.6), (16, 5.6, 3), "ferro_escuro", sem=lados),
             B((0, 10.5, 2.5), (16, 13.6, 2.5), "vidro", sem=("east", "west", "up", "down")),
             B((0, 13.6, 2.5), (16, 13.6, 9), "vidro", sem=("north", "south", "east", "west"))]
        for x0 in (1, 8.5):
            c.append(B((x0, 9.6, 4), (x0 + 6.5, 10.05, 13.5), "ferro_escuro", sem=so_em_cima))
        for x in (0.5, 15):
            c.append(B((x, 10, 8.5), (x + 0.5, 13.6, 9), "cromado"))
        return c

    def maca():
        """A MACA de rodas: os quatro pés com as rodinhas, o estrado, o colchão, o lençol (a ponta caída de um lado), o travesseiro e as
        grades baixas dos lados."""
        c = []
        for x, z in ((2.5, 2), (12.5, 2), (2.5, 13), (12.5, 13)):
            c.append(B((x, 1.5, z), (x + 1, 7, z + 1), "cromado"))
            c.append(B((x - 0.5, 0, z - 0.5), (x + 1.5, 1.5, z + 1.5), "borracha"))
        c += [B((2, 7, 1), (14, 8, 15), "cromado"), B((2.5, 8, 1.5), (13.5, 9.5, 14.5), "colchao"),
              B((2.3, 9.5, 1.3), (13.7, 9.9, 14.7), "d3d_lencol"), B((13.7, 6, 2), (14.1, 9.9, 12.5), "d3d_lencol"),
              B((3.5, 9.9, 11), (12.5, 11.2, 14), "plastico_branco"), B((1.5, 9, 3), (2, 11, 12), "cromado")]
        return c

    def tv_no_suporte():
        """A TV DE TUBO no suporte de parede, apagada (no bloco de cima do piso, encostada atrás): a chapa e o braço do suporte, a caixa
        funda, a tela escura e o botão."""
        return [B((5, 6, 15.4), (11, 12, 16), "ferro_escuro"), B((7.5, 8, 12), (8.5, 9, 15.4), "ferro_escuro"),
                B((3, 3, 5), (13, 13, 12), "plastico_preto"), B((4.5, 4.5, 12), (11.5, 11.5, 14), "plastico_preto"),
                B((4, 4, 4.6), (12, 12, 5), "plastico_preto", {"north": "tela"}), B((10.5, 3.4, 4.7), (11.5, 4, 5), "cromado")]

    def colchao_no_chao():
        """O COLCHÃO largado no chão (2 px): o de casal listrado, sem lençol."""
        return [B((1, 0, 0.5), (15, 2, 15.5), "colchao_listrado")]

    def tanque_de_lavar():
        """O TANQUE de cimento, SECO, encostado: o pé, a cuba com a tábua de esfregar no tampo, o fundo seco da cuba e a torneira."""
        return [B((4, 0, 8), (12, 9, 15), "concreto"), B((1, 9, 2), (15, 14, 16), "concreto", {"up": "d3d_tanque"}),
                B((2, 13.2, 3), (8.5, 14.05, 15), "concreto_escuro", sem=so_em_cima),
                B((7.5, 14, 15), (8.5, 17, 16), "cromado"), B((7.5, 16, 12.5), (8.5, 17, 15), "cromado")]

    def assento_de_embarque():
        """O ASSENTO DE EMBARQUE: a fileira dupla, de costas (dois assentos de cada lado no bloco: as vizinhas emendam a viga), o aço
        perfurado, os braços, a viga e o pé do meio."""
        return assento(g, "d3d_aco_perfurado", True, True, True)

    def prateleiras_caidas():
        """As PRATELEIRAS CAÍDAS: duas tábuas da gôndola soltas no chão, cruzadas (o aço e o friso branco)."""
        return tabua(g, 0, 22.5) + tabua(g, 0.5, -22.5)

    def produtos_no_chao():
        """Os PRODUTOS NO CHÃO: as latas de conserva (duas de pé, uma deitada, uma amassada), sem rótulo escrito."""
        return lata(g, 3, 3) + lata(g, 7.5, 4.5) + lata(g, 9, 9.5, deitada=True) + lata(g, 3.5, 10, amassada=True)

    def berco():
        """O BERÇO vazio: os quatro pés, o estrado com o colchãozinho, as grades de ripas dos lados compridos e as cabeceiras lisas."""
        return berco_de(g)

    desenhos = {"buffet": buffet, "maca": maca, "tv_no_suporte": tv_no_suporte, "colchao_no_chao": colchao_no_chao,
                "tanque_de_lavar": tanque_de_lavar, "balcao_de_check_in": lambda: check_in(g, monitor=True, balanca=True),
                "assento_de_embarque": assento_de_embarque, "prateleiras_caidas": prateleiras_caidas, "produtos_no_chao": produtos_no_chao,
                "berco": berco}
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


# ---------------------------------------------------------------------------------------------- as peças dos desenhos


def check_in(g, monitor=False, balanca=False, furo=False, impressora=False, sem_balanca=False, divisoria=False):
    """O BALCÃO DO CHECK-IN: o corpo de laminado (as vizinhas emendam), o painel alto do lado do passageiro (a frente, no norte), o tampo do
    atendente atrás; o monitor virado para o atendente, a balança no chão na frente, a impressora de etiquetas, a divisória de vidro fosco."""
    B = g.B
    lados = ("east", "west")
    c = [B((0, 0, 5), (16, 11, 16), "d3d_laminado", sem=lados), B((0, 0, 3.5), (16, 14, 5), "d3d_laminado", sem=lados),
         B((0, 14, 3), (16, 14.6, 5.5), "plastico_bege", sem=lados), B((0, 11, 5), (16, 11.6, 16), "plastico_bege", sem=lados),
         B((0, 0, 3.1), (16, 1, 3.5), "plastico_preto", sem=lados)]
    if monitor:
        c += [B((5, 11.6, 10), (11, 12.2, 13), "plastico_preto"), B((7.5, 12.2, 11), (8.5, 13, 12), "plastico_preto"),
              B((4.5, 13, 10.5), (11.5, 16, 11.3), "plastico_preto", {"south": "tela"})]
    if furo:
        # sem o monitor: o furo no tampo e os cabos soltos
        c += [B((6.5, 11.6, 10.5), (9.5, 11.65, 12.5), "ferro_escuro", sem=_tudo_menos("up")),
              B((6, 11.6, 11.2), (10.5, 11.95, 11.6), "plastico_preto"), B((8.6, 11.6, 9.5), (9, 11.9, 12.8), "plastico_preto")]
    if balanca:
        c += [B((10, 0, 0.2), (15.8, 2.5, 3.1), "aco_cinza", {"up": "borracha"}), B((11, 9, 3.2), (14, 11, 3.5), "plastico_preto", {"north": "tela"})]
    if sem_balanca:
        # a balança arrancada: o buraco no chão e o fio
        c += [B((10, 0, 0.2), (15.8, 0.25, 3.1), "ferro_escuro", sem=_tudo_menos("up")), B((12, 0, 2.4), (12.5, 0.6, 3.1), "plastico_preto")]
    if impressora:
        # a impressora de etiquetas com o rolo caindo pelo painel do passageiro
        c += [B((1, 11.6, 9), (4.5, 14, 13), "plastico_bege"), B((1.5, 14, 8.6), (4, 14.8, 9.4), "plastico_branco"),
              B((1.8, 5, 2.8), (3.6, 14.6, 3.05), "plastico_branco")]
    if divisoria:
        c.append(B((0, 11.6, 3.5), (0.6, 16, 16), "d3d_fosco"))
    return c


def assento(g, mat, frente, tras, assentos):
    """A fileira de assentos de embarque (o bloco: a viga, o pé e os braços; com 'assentos', os dois de cada lado que se pedir)."""
    B = g.B
    c = [B((0, 2.5, 7), (16, 4, 9), "ferro_escuro", sem=("east", "west")), B((7.2, 0, 7.2), (8.8, 2.5, 8.8), "ferro_escuro"),
         B((6, 0, 3), (10, 0.6, 13), "ferro_escuro")]
    for x in (0, 7.75, 15.5):
        c.append(B((x, 4, 2), (x + 0.5, 9, 14), "cromado"))
        c.append(B((x - 0.2, 9, 2.5), (x + 0.7, 9.6, 13.5), "plastico_preto"))
    if not assentos:
        return c
    for x0 in (0.5, 8.25):
        if frente:
            c += [B((x0, 5, 1.5), (x0 + 7.25, 6.2, 7), mat), B((x0, 6.2, 6.4), (x0 + 7.25, 13, 7.4), mat),
                  B((x0 + 3, 4, 3), (x0 + 4, 5, 7), "ferro_escuro")]
        if tras:
            c += [B((x0, 5, 9), (x0 + 7.25, 6.2, 14.5), mat), B((x0, 6.2, 8.6), (x0 + 7.25, 13, 9.6), mat),
                  B((x0 + 3, 4, 9), (x0 + 4, 5, 13), "ferro_escuro")]
    return c


def tabua(g, y, angulo, x0=0.5, x1=15.5, z0=5, z1=11, eixo="y", origem=None):
    """Uma tábua da gôndola solta (o aço e o friso branco), girada no eixo dado em volta da origem (o meio, se não se diz)."""
    B = g.B
    o = origem or [8, y, 8]
    giro = {"origin": o, "axis": eixo, "angle": angulo} if angulo else None
    return [B((x0, y, z0), (x1, y + 0.5, z1), "aco_cinza", rot=giro), B((x0, y, z0 - 0.3), (x1, y + 1.1, z0), "aco_branco", rot=giro)]


def lata(g, x, z, deitada=False, amassada=False, y=0):
    """A lata de conserva (o rótulo de faixas, sem letra): de pé, deitada (o eixo em x) ou amassada."""
    B = g.B
    if amassada:
        return [B((x, y, z), (x + 3.6, y + 1.6, z + 3.2), "d3d_lata", {"up": "lata"})]
    if deitada:
        return [B((x, y, z), (x + 4, y + 3, z + 3), "d3d_lata", {"east": "lata", "west": "lata"})]
    return [B((x, y, z), (x + 3, y + 4, z + 3), "d3d_lata", {"up": "lata", "down": "lata"})]


def caixinha(g, x, z, deitada=False, amassada=False, y=0):
    """A caixinha de longa vida (sem letra): de pé, deitada ou esmagada."""
    B = g.B
    if amassada:
        return [B((x, y, z), (x + 4, y + 1, z + 3.4), "d3d_caixinha")]
    if deitada:
        return [B((x, y, z), (x + 6, y + 2, z + 3), "d3d_caixinha")]
    return [B((x, y, z), (x + 3, y + 6, z + 2), "d3d_caixinha")]


def berco_de(g, ripa_faltando=False, mosquiteiro=False):
    """O berço (os pés, o estrado, o colchãozinho, as grades de ripas dos lados compridos, as cabeceiras lisas)."""
    B = g.B
    m = "d3d_madeira_berco"
    c = []
    for x in (1, 13.5):
        for z in (2, 12.5):
            c.append(B((x, 0, z), (x + 1.5, 14, z + 1.5), m))
    c += [B((2.5, 4, 3.5), (13.5, 5, 12.5), m), B((2.5, 5, 3.5), (13.5, 7, 12.5), "toalha")]
    for z0 in (2.4, 13.1):
        c += [B((2.5, 13, z0), (13.5, 14, z0 + 0.8), m), B((2.5, 4, z0), (13.5, 5, z0 + 0.8), m)]
        for k, x in enumerate(range(3, 13, 2)):
            if ripa_faltando and z0 < 3 and k == 2:
                continue
            c.append(B((x + 0.4, 5, z0 + 0.1), (x + 1.2, 13, z0 + 0.7), m))
    for x0 in (1.2, 13.8):
        c.append(B((x0, 4, 3.5), (x0 + 1, 13, 12.5), m))
    if ripa_faltando:
        c.append(B((4, 7, 6), (12, 7.6, 6.8), m))
    if mosquiteiro:
        c += [B((2.5, 7.5, 2.1), (13.5, 16, 2.1), "d3d_mosquiteiro", sem=("east", "west", "up", "down")),
              B((2.5, 15.9, 2.1), (13.5, 15.9, 13.9), "d3d_mosquiteiro", sem=("north", "south", "east", "west")),
              B((2.5, 9, 13.9), (13.5, 16, 13.9), "d3d_mosquiteiro", sem=("east", "west", "up", "down"))]
    return c


# ======================================================================================================== as variantes


def _da_gondola(c, lado, nivel):
    """A caixa da gôndola de hoje é do lado ('f' a frente, 't' o fundo) e da prateleira de altura 'nivel' (1.5, 6.5, 11.5)?"""
    de, ate = c["de"], c["ate"]
    if c["mat"] not in ("aco_cinza", "aco_branco", "pacotes") or de[1] < nivel - 0.7 or de[1] > nivel + 0.6:
        return False
    if ate[0] - de[0] < 14.5:
        return False
    return ate[2] <= 7.6 if lado == "f" else de[2] >= 8.4


def _sem(caixas, *pedidos):
    """As caixas sem as prateleiras pedidas ({lado}{nivel}: 'f11.5' a de cima da frente) e, com 'p', só os pacotes delas."""
    fora = []
    for c in caixas:
        for p in pedidos:
            so_pacotes = p.endswith("p")
            q = p[:-1] if so_pacotes else p
            if _da_gondola(c, q[0], float(q[1:])) and (not so_pacotes or c["mat"] == "pacotes"):
                fora.append(id(c))
    return [c for c in caixas if id(c) not in fora]


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 1D no Mobilia: a 0 é o desenho de
    hoje, que o gerador já escreve)."""
    B = g.B

    def gondola_andar_caido():
        """A gôndola com o andar de cima da frente CAÍDO no do meio (a prateleira despencada e inclinada, os pacotes caídos, um no chão)."""
        c = _sem(g.gondola(), "f11.5", "f6.5p")
        c += tabua(g, 8.6, -22.5, z0=1.6, z1=7.5, eixo="x", origem=[8, 11, 7.5])
        c += [B((2, 7.1, 2.4), (6.5, 9.6, 6.6), "pacotes", rot={"origin": [4, 7, 4], "axis": "y", "angle": 22.5}),
              B((9, 7.1, 3), (13.5, 8.6, 7), "pacotes"), B((3, 0, 0.1), (7, 1.4, 1.4), "pacotes")]
        return c

    def gondola_em_v():
        """A gôndola com os DOIS andares de cima da frente quebrados em V (um caído para a frente, o outro para o painel)."""
        c = _sem(g.gondola(), "f11.5", "f6.5")
        c += tabua(g, 6.5, -22.5, z0=1.6, z1=7.5, eixo="x", origem=[8, 7, 7.5])
        c += tabua(g, 9.5, 22.5, z0=1.6, z1=7.5, eixo="x", origem=[8, 12, 1.6])
        # a F3 da rota nova (28/11/2026, a revisão): sem o pacote (4..9, 2,1..4,6, 2,2..6,4), que ficava inteiro dentro do bloco de pacotes
        # da prateleira de baixo e só mostrava a frente no mesmo plano dele (z 2,2): as duas faces piscavam
        c += [B((10, 0, 0.1), (14, 1.2, 1.4), "pacotes")]
        return c

    def gondola_esqueleto():
        """O ESQUELETO da gôndola: o rodapé, o painel, o topo e os montantes; as prateleiras de cima levadas, só a de baixo, vazia."""
        return _sem(g.gondola(), "f11.5", "f6.5", "t11.5", "t6.5", "f1.5p", "t1.5p")

    def gondola_ultimos():
        """A gôndola com os ÚLTIMOS PRODUTOS: as prateleiras inteiras e vazias, umas latas e caixinhas contadas aqui e ali."""
        c = _sem(g.gondola(), "f1.5p", "f6.5p", "f11.5p", "t1.5p", "t6.5p", "t11.5p")
        c += lata(g, 2, 3, y=2) + lata(g, 5.5, 3, y=2) + caixinha(g, 11, 4, y=7) + lata(g, 9, 10, y=12) + caixinha(g, 3, 11, y=2)
        c += lata(g, 12, 10.5, y=7, deitada=True)
        return c

    def gondola_ultimo():
        """A gôndola com o ÚLTIMO PRODUTO sozinho (uma lata na prateleira do meio da frente)."""
        c = _sem(g.gondola(), "f1.5p", "f6.5p", "f11.5p", "t1.5p", "t6.5p", "t11.5p")
        return c + lata(g, 6.5, 3.5, y=7)

    def tabua_pendurada(y, mat):
        """A tábua da frente da prateleira solta de um lado (pendurada pelo outro, girada em z)."""
        return [B((1, y, 6), (15, y + 1, 7), mat, rot={"origin": [1, y + 0.5, 6.5], "axis": "z", "angle": -22.5})]

    def parede_tabua():
        return g.estante("aco_cinza", "d3d_ultimos", (0,)) + tabua_pendurada(8, "aco_cinza")

    def parede_ultimos():
        return g.estante("aco_cinza", "d3d_ultimos", (0, 8))

    def remedios_meio():
        return g.estante("aco_branco", "d3d_remedios_ralo", (1, 11)) + tabua_pendurada(6, "aco_branco")

    def remedios_cima():
        return g.estante("aco_branco", "d3d_remedios_ralo", (1, 6)) + tabua_pendurada(11, "aco_branco")

    def remedios_dois():
        return g.estante("aco_branco", "d3d_remedios_ralo", (1,)) + tabua_pendurada(6, "aco_branco") + tabua_pendurada(11, "aco_branco")

    def caixa_gaveta_puxada():
        """O balcão com caixa com a GAVETA puxada para o lado do caixa, vazia (o fundo escuro)."""
        return g.balcao_com_caixa() + [B((3.5, 14, 12), (10.5, 15.4, 15.5), "plastico_bege"),
                                       B((4, 15.35, 12.4), (10, 15.45, 15.1), "ferro_escuro", sem=_tudo_menos("up"))]

    def caixa_gaveta_caida():
        """O balcão com caixa com a gaveta ARRANCADA (o vão escuro na registradora) e caída de boca para baixo no tampo."""
        return g.balcao_com_caixa() + [B((3.5, 14.2, 11.95), (10.5, 15.3, 12.05), "ferro_escuro"),
                                       B((10.5, 14, 11), (15.5, 15.2, 15.5), "plastico_bege",
                                         rot={"origin": [13, 14, 13], "axis": "y", "angle": 22.5})]

    def caixa_arrancada():
        """O balcão sem a registradora (ARRANCADA): só o pé no tampo e o fio pendurado atrás."""
        return g.balcao() + [B((4, 14, 7), (10, 14.4, 11), "ferro_escuro"), B((6.8, 14, 11), (7.4, 14.3, 16.2), "plastico_preto"),
                             B((6.8, 8, 16), (7.4, 14.3, 16.3), "plastico_preto")]

    def mercado_cortado():
        """O caixa de mercado com a ESTEIRA CORTADA (a ponta pendurada na frente) e a gaveta pendurada embaixo da registradora."""
        c = [x for x in g.caixa_de_mercado() if x["mat"] != "esteira"]
        c += [B((0, 11, 3), (4, 11.5, 13), "esteira"), B((6.5, 11, 3), (10, 11.5, 13), "esteira"),
              B((4.2, 7, 1.6), (6.3, 11.4, 2), "esteira"),
              B((11, 8.5, 1.4), (15, 10.5, 4), "plastico_preto", rot={"origin": [13, 10.5, 4], "axis": "x", "angle": 22.5})]
        return c

    def check_in_v(**k):
        return lambda: check_in(g, **k)

    def assento_v(mat=None, frente=True, tras=True, assentos=True, mesinha=False):
        def fazer():
            c = assento(g, mat or "d3d_aco_perfurado", frente, tras, assentos)
            if mesinha:
                # a mesinha entre os assentos da frente (no lugar do segundo) e a lixeira embaixo dela
                c = [x for x in c if not (x["de"][0] >= 8 and x["ate"][2] <= 7.5 and x["de"][1] >= 4 and x["mat"] != "cromado"
                                          and x["mat"] != "plastico_preto")]
                c += [B((8.5, 6, 1.5), (15.5, 6.8, 7), "plastico_bege"), B((11.5, 4, 3.5), (12.5, 6, 4.5), "ferro_escuro"),
                      B((9.5, 0, 2), (12.5, 4, 5), "aco_cinza")]
            return c
        return fazer

    def caidas_leque():
        """As prateleiras caídas em LEQUE (três tábuas) com os produtos no meio."""
        return tabua(g, 0, -45) + tabua(g, 0.5, 0, z0=4, z1=10) + tabua(g, 1, 45) + lata(g, 7, 7, y=1.5) + caixinha(g, 3, 2.5, deitada=True)

    def caidas_mao_francesa():
        """A tábua caída com a MÃO-FRANCESA ainda presa (o esquadro de pé numa ponta)."""
        return tabua(g, 0, 0, z0=5, z1=11) + [B((1, 0.5, 5), (1.6, 6, 5.6), "aco_cinza"), B((1, 0.5, 5.6), (1.6, 1.1, 10.5), "aco_cinza")]

    def caidas_em_v():
        """A tábua DOBRADA EM V (as duas metades, a quina para cima)."""
        return (tabua(g, 0, 22.5, x0=0.5, x1=8, eixo="z", origem=[8, 0, 8]) +
                tabua(g, 0, -22.5, x0=8, x1=15.5, eixo="z", origem=[8, 0, 8]))

    def produtos_pacote():
        """O PACOTE RASGADO com o grão espalhado no chão."""
        return [B((4.5, 0, 4), (10.5, 2.2, 12), "d3d_pacote", rot={"origin": [7.5, 0, 8], "axis": "y", "angle": 22.5}),
                B((1, 0, 1), (15, 0.12, 15), "d3d_grao", sem=_tudo_menos("up"))]

    def produtos_caixinhas():
        """As CAIXINHAS de longa vida (duas de pé, uma deitada, uma esmagada)."""
        return caixinha(g, 3, 3) + caixinha(g, 7, 2.5) + caixinha(g, 8, 8, deitada=True) + caixinha(g, 3, 10.5, amassada=True)

    def produtos_mistura():
        """A MISTURA: a lata, a caixinha, o pacote e a garrafa de óleo deitada (a tampa vermelha)."""
        return (lata(g, 2.5, 3) + caixinha(g, 11, 2.5) + [B((3, 0, 8.5), (8, 2, 13), "d3d_pacote"),
                                                         B((8, 0, 10), (14, 2.4, 12.4), "d3d_oleo"),
                                                         B((14, 0.5, 10.7), (15, 1.9, 11.7), "plastico_vermelho")])

    def produtos_fardo():
        """O FARDO de longa vida com o plástico rasgado e uma caixinha caída fora dele."""
        return [B((3, 0, 4), (13, 6, 10), "d3d_caixinha"), B((2.8, 0, 3.8), (13.2, 6.2, 10.2), "d3d_filme", sem=("down",))] + caixinha(
            g, 9, 11.5, deitada=True)

    def tv_suporte_vazio():
        """O SUPORTE sem a TV (levaram): a chapa, o braço e o fio pendurado."""
        return [B((5, 6, 15.4), (11, 12, 16), "ferro_escuro"), B((7.5, 8, 12), (8.5, 9, 15.4), "ferro_escuro"),
                B((6, 7.6, 11.6), (10, 9.4, 12.4), "ferro_escuro"), B((8.6, 1, 15), (9, 8, 15.4), "plastico_preto")]

    def colchao_dobrado():
        """O colchão DOBRADO ao meio, largado."""
        return [B((1, 0, 6), (15, 2, 15.5), "colchao_listrado"), B((1, 2, 6.5), (15, 4, 15.5), "colchao_listrado"),
                B((1, 0.4, 5), (15, 3.6, 6.5), "colchao_listrado")]

    return {
        # a gôndola de hoje: 1 o andar de cima caído, 2 os dois em V, 3 o esqueleto, 4 os últimos produtos, 5 o último sozinho
        "gondola": [gondola_andar_caido, gondola_em_v, gondola_esqueleto, gondola_ultimos, gondola_ultimo],
        "prateleira_de_parede": [parede_tabua, parede_ultimos],
        "prateleira_de_remedios": [remedios_meio, remedios_cima, remedios_dois],
        "balcao_com_caixa": [caixa_gaveta_puxada, caixa_gaveta_caida, caixa_arrancada],
        "caixa_de_mercado": [mercado_cortado],
        # o check-in: 0 o monitor e a balança; 1 sem o monitor (o furo e os cabos); 2 a impressora com o rolo; 3 a balança arrancada;
        # 4 a ponta com a divisória de vidro fosco; 5 sem nada
        "balcao_de_check_in": [check_in_v(furo=True, balanca=True), check_in_v(monitor=True, balanca=True, impressora=True),
                               check_in_v(monitor=True, sem_balanca=True), check_in_v(monitor=True, balanca=True, divisoria=True),
                               check_in_v()],
        # o assento: 0 o perfurado; 1 o estofado azul; 2 o estofado preto; 3 com a mesinha e a lixeira; 4 sem os assentos; 5 de um lado só
        "assento_de_embarque": [assento_v("tecido_azul"), assento_v("d3d_estofado_preto"), assento_v(mesinha=True),
                                assento_v(assentos=False), assento_v(tras=False)],
        "prateleiras_caidas": [caidas_leque, caidas_mao_francesa, caidas_em_v],
        "produtos_no_chao": [produtos_pacote, produtos_caixinhas, produtos_mistura, produtos_fardo],
        "berco": [lambda: berco_de(g, ripa_faltando=True), lambda: berco_de(g, mosquiteiro=True)],
        "tv_no_suporte": [tv_suporte_vazio],
        "colchao_no_chao": [colchao_dobrado],
    }


# ======================================================================================================== o estado ABERTO


def _giro_y(x, z, angulo):
    return {"origin": [x, 8, z], "axis": "y", "angle": angulo}


def abertos(g):
    """Os desenhos do estado ABERTO (as portas e as gavetas abertas; o aberto é o VAZIO: o fundo de dentro sem nada), um por móvel que
    abre (Mobilia.abre); as portas a 45 graus, presas na dobradiça. O armário de armas aberto é da 1F."""
    B = g.B

    def geladeira():
        c = [B((1, 0, 15), (15, 28, 16), "plastico_branco"), B((1, 0, 3), (2, 28, 15), "plastico_branco"),
             B((14, 0, 3), (15, 28, 15), "plastico_branco"), B((2, 27, 3), (14, 28, 15), "plastico_branco"),
             B((2, 0, 3), (14, 1, 15), "plastico_branco"), B((2, 20, 3.2), (14, 20.6, 15), "plastico_branco"),
             B((2, 1, 14.4), (14, 27, 15), "plastico_bege")]
        for y in (7, 13):
            c.append(B((2, y, 4), (14, y + 0.4, 14.4), "grade", sem=("north", "south", "east", "west")))
        giro = _giro_y(1, 3, 45)
        c += [B((1, 0.5, 1.6), (15, 27.5, 3), "plastico_branco", rot=giro), B((2, 6, 3), (14, 6.8, 4.4), "plastico_branco", rot=giro),
              B((12, 8, 1.0), (13, 18, 1.6), "cromado", rot=giro)]
        return c

    def geladeira_de_bebidas():
        giro = _giro_y(2, 3, 45)
        return [B((1, 0, 15), (15, 16, 16), "plastico_branco"), B((1, 0, 3), (2, 16, 15), "plastico_branco"),
                B((14, 0, 3), (15, 16, 15), "plastico_branco"), B((2, 14, 3), (14, 16, 15), "plastico_branco", {"north": "plastico_vermelho"}),
                B((2, 0, 3), (14, 2, 15), "plastico_branco"), B((2, 7.5, 4), (14, 8, 15), "aco_branco"),
                B((2, 2, 14.4), (14, 14, 15), "plastico_bege"),
                B((2, 2, 2.6), (14, 14, 3.1), "vidro", sem=("east", "west", "up", "down"), rot=giro),
                B((2, 2, 2.6), (2.8, 14, 3.1), "plastico_branco", rot=giro), B((13.2, 2, 2.6), (14, 14, 3.1), "plastico_branco", rot=giro)]

    def guarda_roupa():
        return [B((0, 0, 15), (16, 28, 16), "madeira_media"), B((0, 0, 4), (1, 28, 15), "madeira_media"),
                B((15, 0, 4), (16, 28, 15), "madeira_media"), B((1, 27, 4), (15, 28, 15), "madeira_media"),
                B((1, 0, 4), (15, 1, 15), "madeira_media"), B((0, 28, 3.5), (16, 29, 16), "madeira_escura"),
                B((1, 1, 14.4), (15, 27, 15), "madeira_escura"), B((1, 8, 4.5), (15, 8.5, 14.4), "madeira_media"),
                B((1, 24, 9), (15, 24.6, 9.6), "cromado"), B((2, 13, 9.3), (8, 24, 9.3), "roupas", sem=("east", "west", "up", "down")),
                B((0, 1, 3.6), (8, 27, 4), "madeira_media", rot=_giro_y(0, 4, 45)),
                B((8, 1, 3.6), (16, 27, 4), "madeira_media", rot=_giro_y(16, 4, -45))]

    def armario_de_aco():
        return [B((1, 0, 15), (15, 26, 16), "aco_azul"), B((1, 0, 3), (2, 26, 15), "aco_azul"), B((14, 0, 3), (15, 26, 15), "aco_azul"),
                B((2, 25, 3), (14, 26, 15), "aco_azul"), B((2, 0, 3), (14, 1, 15), "aco_azul"), B((2, 1, 14.4), (14, 25, 15), "aco_cinza"),
                B((2, 9, 3.5), (14, 9.5, 14.4), "aco_azul"), B((2, 17, 3.5), (14, 17.5, 14.4), "aco_azul"),
                B((1.5, 1, 2.6), (7.8, 25, 3), "aco_azul", rot=_giro_y(1.5, 3, 45)),
                B((8.2, 1, 2.6), (14.5, 25, 3), "aco_azul", rot=_giro_y(14.5, 3, -22.5))]

    def armario_de_cozinha():
        return [B((0, 0, 15), (16, 16, 16), "madeira_clara"), B((0, 0, 3), (1, 16, 15), "madeira_clara"),
                B((15, 0, 3), (16, 16, 15), "madeira_clara"), B((1, 15, 3), (15, 16, 15), "madeira_clara"),
                B((1, 0, 3), (15, 1, 15), "madeira_clara"), B((0, 16, 2.5), (16, 17, 16), "plastico_bege"),
                B((1, 1, 14.4), (15, 15, 15), "madeira_escura"), B((1, 8, 3.5), (15, 8.5, 14.4), "madeira_clara"),
                B((0.5, 1, 2.6), (7.8, 15, 3), "madeira_clara", rot=_giro_y(0.5, 3, 45)), B((8.2, 1, 2.6), (15.5, 15, 3), "madeira_clara"),
                B((8.7, 8, 2.2), (9.5, 11, 2.6), "cromado")]

    def gaveta_puxada(x0, x1, y0, y1, z, mat, fundo):
        """A gaveta puxada para a frente até 'z' (a frente com o puxador, os lados e o fundo de dentro, vazio)."""
        return (g.gavetas(x0, x1, z, ((y0, y1),), mat) +
                [B((x0 + 0.5, y0 + 0.3, z), (x1 - 0.5, y1 - 0.6, z + 6), mat),
                 B((x0 + 1, y1 - 0.65, z + 0.4), (x1 - 1, y1 - 0.6, z + 5.6), fundo, sem=_tudo_menos("up"))])

    def gaveteiro():
        return ([B((1, 0, 4), (15, 13, 16), "madeira_media"), B((0.5, 13, 3.5), (15.5, 13.6, 16), "madeira_escura")]
                + g.gavetas(1, 15, 4, ((0.5, 4.3), (8.7, 12.7)), "madeira_media") + gaveta_puxada(1, 15, 4.5, 8.5, -1, "madeira_media", "madeira_escura"))

    def arquivo_de_aco():
        return ([B((2, 0, 3), (14, 15, 16), "aco_bege")] + g.gavetas(2, 14, 3, ((0, 3.75), (7.5, 11.25)), "aco_bege")
                + gaveta_puxada(2, 14, 3.75, 7.5, -2, "aco_bege", "ferro_escuro") + gaveta_puxada(2, 14, 11.25, 15, -3, "aco_bege", "ferro_escuro"))

    def criado_mudo():
        base = [c for c in g.criado_mudo() if not (c["de"][2] < 3 and c["de"][1] >= 4.5)]
        return base + gaveta_puxada(2, 14, 5, 9.5, -1, "madeira_media", "madeira_escura")

    def armario_de_remedios():
        giro = _giro_y(2, 4, 45)
        return [B((1, 0, 15), (15, 16, 16), "aco_branco"), B((1, 0, 4), (2, 16, 15), "aco_branco"), B((14, 0, 4), (15, 16, 15), "aco_branco"),
                B((2, 15, 4), (14, 16, 15), "aco_branco"), B((2, 0, 4), (14, 1, 15), "aco_branco"),
                B((2, 1, 10), (14, 15, 10), "d3d_remedios_ralo", sem=("east", "west", "up", "down")),
                B((2, 1, 3.6), (8, 15, 4.1), "vidro", sem=("east", "west", "up", "down"), rot=giro),
                B((7.6, 1, 3.6), (8, 15, 4.2), "aco_branco", rot=giro),
                B((8, 1, 4), (14, 15, 4.5), "vidro", sem=("east", "west", "up", "down"))]

    def armario_de_bombeiro():
        c = [B((0, 0, 3), (5.4, 26, 16), "aco_vermelho"), B((10.6, 0, 3), (16, 26, 16), "aco_vermelho"),
             B((5.4, 0, 15), (10.6, 26, 16), "aco_vermelho"), B((5.4, 0, 3), (10.6, 1, 15), "aco_vermelho"),
             B((5.4, 25, 3), (10.6, 26, 15), "aco_vermelho"), B((5.4, 1, 14.4), (10.6, 25, 15), "ferro_escuro"),
             B((7.6, 20, 12), (8.4, 21, 14.4), "cromado")]
        for x0 in (0.4, 10.8):
            c += [B((x0, 1, 2.6), (x0 + 4.8, 25, 3), "aco_vermelho", {"north": "veneziana_vermelha"}),
                  B((x0 + 3.6, 11, 2.2), (x0 + 4.2, 14, 2.6), "cromado")]
        c.append(B((5.6, 1, 2.6), (10.4, 25, 3), "aco_vermelho", {"north": "veneziana_vermelha"}, rot=_giro_y(5.6, 3, 45)))
        return c

    def espelho_de_banheiro():
        return [B((2, 1.5, 14), (14, 15, 16), "plastico_branco", {"north": "plastico_bege"}), B((2.5, 8, 14), (13.5, 8.4, 15.8), "plastico_branco"),
                B((3, 1, 12.4), (13, 1.5, 16), "plastico_branco"),
                B((2, 1.5, 13.4), (14, 15, 14), "plastico_branco", {"north": "espelho", "south": "espelho"}, rot=_giro_y(2, 14, 45))]

    return {"geladeira": geladeira, "geladeira_de_bebidas": geladeira_de_bebidas, "guarda_roupa": guarda_roupa,
            "armario_de_aco": armario_de_aco, "armario_de_cozinha": armario_de_cozinha, "gaveteiro": gaveteiro,
            "arquivo_de_aco": arquivo_de_aco, "criado_mudo": criado_mudo, "armario_de_remedios": armario_de_remedios,
            "armario_de_bombeiro": armario_de_bombeiro, "espelho_de_banheiro": espelho_de_banheiro}


# ======================================================================================================== o estado QUEBRADO


def quebrados(g):
    """Os desenhos do estado QUEBRADO (o terceiro jeito de o tempo agir), um por móvel que quebra (Mobilia.quebra); o de dois blocos, as
    duas partes ({"cabeceira": ..., "pes": ...})."""
    B = g.B

    def mesa_de_jantar():
        """A mesa de jantar MANCA: um pé partido (o toco), o outro caído no chão, o tampo inclinado até o toco."""
        giro = {"origin": [16, 11, 8], "axis": "z", "angle": 22.5}
        return [B((0, 11, 1), (16, 12.5, 15), "madeira_media", rot=giro), B((13.5, 0, 2), (15, 11, 3.5), "madeira_media"),
                B((13.5, 0, 12.5), (15, 11, 14), "madeira_media"), B((1, 0, 2), (2.5, 4.5, 3.5), "madeira_media"),
                B((1, 0, 9), (12, 1.5, 10.5), "madeira_media", rot={"origin": [6, 0, 10], "axis": "y", "angle": 22.5})]

    def mesa_de_restaurante():
        """A mesa do restaurante MANCA: o tampo com a toalha torto no pé do meio (um lado no alto, o outro baixo)."""
        giro = {"origin": [8, 11, 8], "axis": "z", "angle": 22.5}
        return [B((7, 0, 7), (9, 10.5, 9), "madeira_escura"), B((5, 0, 5), (11, 1, 11), "madeira_escura"),
                B((1, 11, 1), (15, 12, 15), "toalha", rot=giro), B((1, 7, 1), (15, 11, 1.5), "toalha", rot=giro),
                B((1, 7, 14.5), (15, 11, 15), "toalha", rot=giro), B((1, 7, 1.5), (1.5, 11, 14.5), "toalha", rot=giro),
                B((14.5, 7, 1.5), (15, 11, 14.5), "toalha", rot=giro)]

    def mesa_de_bar():
        """A mesa de bar MANCA: sem um pé (caído no chão), o outro do mesmo lado entortado, o tampo inclinado."""
        giro = {"origin": [16, 11, 8], "axis": "z", "angle": 22.5}
        return [B((1, 11, 1), (15, 12, 15), "plastico_amarelo", rot=giro), B((1.5, 10, 1.5), (14.5, 11, 14.5), "plastico_amarelo", rot=giro),
                B((13, 0, 2), (14, 10, 3), "cromado"), B((13, 0, 13), (14, 10, 14), "cromado"), B((2, 0, 13), (3, 5, 14), "cromado"),
                B((3, 0, 4), (13, 1, 5), "cromado", rot={"origin": [8, 0, 4.5], "axis": "y", "angle": -22.5})]

    def cadeira_de_madeira():
        """A cadeira DESMONTADA: o assento no chão, o encosto deitado, os pés espalhados."""
        return [B((3, 0, 3), (13, 1, 13), "madeira_media", rot={"origin": [8, 0, 8], "axis": "y", "angle": 22.5}),
                B((2, 0, 11), (14, 1.5, 12.5), "madeira_media", rot={"origin": [8, 0, 12], "axis": "y", "angle": -22.5}),
                B((3, 1.5, 11.5), (12, 2.5, 12.2), "madeira_media", rot={"origin": [8, 0, 12], "axis": "y", "angle": -22.5}),
                B((1, 0, 2), (2.5, 1.5, 9), "madeira_media"), B((12, 0, 1), (13.5, 1.5, 7.5), "madeira_media",
                                                                  rot={"origin": [12, 0, 4], "axis": "y", "angle": 45})]

    def sofa():
        """O sofá AFUNDADO: o assento caído no estrado, a mola para fora, o encosto de pé."""
        return [B((0, 0, 3), (16, 3.5, 15), "tecido_marrom", sem=("east", "west")), B((0, 3.5, 2), (16, 5, 13), "tecido_marrom", sem=("east", "west")),
                B((0, 6, 13), (16, 15, 16), "tecido_marrom", sem=("east", "west")), B((0, 3.5, 13), (16, 6, 15), "tecido_marrom", sem=("east", "west")),
                B((7, 5, 6), (7.4, 7.5, 6.4), "cromado"), B((9.5, 5, 9), (9.9, 6.8, 9.4), "cromado")]

    def tv_de_tubo():
        """A TV de tubo ESTOURADA no rack: o buraco do tubo no lugar da tela e os cacos no rack."""
        return [B((1, 0, 3), (15, 6, 14), "madeira_escura"), B((3, 6, 4), (13, 15, 13), "plastico_preto"),
                B((4, 7, 3.9), (11, 14, 4), "plastico_preto", {"north": "d3d_tela_estourada"}), B((11.5, 11, 3.7), (12.3, 12, 4), "cromado"),
                B((5, 7, 13), (11, 13, 15), "plastico_preto"), B((1.5, 6, 2.6), (14.5, 6.05, 4), "cacos_de_janela", sem=_tudo_menos("up"))]

    def privada():
        """A privada SEM A TAMPA (a do assento e a da caixa: a da caixa caída do lado), seca."""
        return [B((5, 0, 4), (11, 6, 12), "louca"), B((4, 6, 2), (12, 9, 12), "louca"),
                B((5, 8.96, 3), (11, 9.02, 11), "ferro_escuro", sem=_tudo_menos("up")),
                B((4, 6, 12), (12, 15, 15.5), "louca"), B((4.6, 14.96, 12.6), (11.4, 15.02, 14.9), "ferro_escuro", sem=_tudo_menos("up")),
                B((12.5, 0, 2), (15.5, 1, 10), "louca", rot={"origin": [14, 0, 6], "axis": "y", "angle": 22.5})]

    def box_de_banheiro():
        """O box SEM O VIDRO: o perfil do caixilho, o chuveiro seco e os cacos do vidro no piso."""
        return [B((0, 0, 0), (16, 1, 16), "azulejo"), B((0, 1, 0.3), (16, 1.6, 0.8), "cromado"), B((15.3, 1, 0.3), (15.8, 16, 0.8), "cromado"),
                B((15.3, 1, 0.8), (15.8, 1.6, 16), "cromado"), B((0, 1.02, 0.8), (15.3, 1.08, 16), "cacos_de_janela", sem=_tudo_menos("up")),
                B((7, 13, 14), (9, 14, 16), "cromado"), B((6.5, 12.5, 12), (9.5, 13, 15), "cromado")]

    def balcao_de_vidro():
        """O balcão de vidro ESTOURADO: a base, o fundo, os montantes do caixilho; os cacos dentro e no chão da frente; o que sobrou dentro."""
        return [B((1, 0, 2), (15, 4, 14), "aco_branco"), B((1, 4, 13), (15, 12, 14), "aco_branco"),
                B((1, 4, 2), (1.6, 12, 2.6), "aco_branco"), B((14.4, 4, 2), (15, 12, 2.6), "aco_branco"), B((1, 11.4, 2), (15, 12, 2.6), "aco_branco"),
                B((1.6, 4.02, 2.6), (14.4, 4.08, 13), "cacos_de_janela", sem=_tudo_menos("up")),
                B((1, 0.02, 0), (15, 0.08, 2), "cacos_de_janela", sem=_tudo_menos("up")), B((3, 4, 5), (6, 6, 8), "plastico_preto")]

    def cama_quebrada(x0, x1, travesseiros):
        """A cama de ESTRADO PARTIDO, as duas partes: os lados de pé, o colchão e o lençol afundados na junta (a do meio da cama)."""
        def cabeceira():
            giro = {"origin": [8, 6, 14.5], "axis": "x", "angle": -22.5}
            c = [B((x0, 0, 14.5), (x1, 15, 16), "madeira_media"), B((x0, 0, 0), (x0 + 1, 6, 14.5), "madeira_media"),
                 B((x1 - 1, 0, 0), (x1, 6, 14.5), "madeira_media"), B((x0 + 1, 4, 13), (x1 - 1, 6, 14.5), "madeira_media"),
                 B((x0 + 1.2, 6, 0.5), (x1 - 1.2, 9, 14.5), "colchao_listrado", rot=giro),
                 B((x0 + 1.2, 9, 0.5), (x1 - 1.2, 9.5, 6), "tecido_azul", rot=giro),
                 B((x0 + 2, 1, 2), (x0 + 6, 1.6, 3), "madeira_media", rot={"origin": [x0 + 4, 1, 2.5], "axis": "z", "angle": 22.5})]
            for a, b in travesseiros:
                c.append(B((a, 9, 9), (b, 10.5, 13.5), "toalha", rot=giro))
            return c

        def pes():
            giro = {"origin": [8, 6, 1.5], "axis": "x", "angle": 22.5}
            return [B((x0, 0, 0), (x1, 9, 1.5), "madeira_media"), B((x0, 0, 1.5), (x0 + 1, 6, 16), "madeira_media"),
                    B((x1 - 1, 0, 1.5), (x1, 6, 16), "madeira_media"), B((x0 + 1, 4, 1.5), (x1 - 1, 6, 3), "madeira_media"),
                    B((x0 + 1.2, 6, 1.5), (x1 - 1.2, 9, 15.5), "colchao_listrado", rot=giro),
                    B((x0 + 1.2, 9, 1.5), (x1 - 1.2, 9.5, 15.5), "tecido_azul", rot=giro)]
        return {"cabeceira": cabeceira, "pes": pes}

    return {"mesa_de_jantar": mesa_de_jantar, "mesa_de_restaurante": mesa_de_restaurante, "mesa_de_bar": mesa_de_bar,
            "cadeira_de_madeira": cadeira_de_madeira, "sofa": sofa, "tv_de_tubo": tv_de_tubo, "privada": privada,
            "box_de_banheiro": box_de_banheiro, "balcao_de_vidro": balcao_de_vidro,
            "cama_de_casal": cama_quebrada(0, 16, ((1.5, 7.5), (8.5, 14.5))), "cama_de_solteiro": cama_quebrada(2, 14, ((4, 12),))}
