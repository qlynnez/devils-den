# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 2S (a onda 2, 30/10/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.3 e 3.4): os móveis novos da
2S (a saúde: o carrinho da limpeza, a régua de gases, a cortina de trilho, a maca de exame, a bancada de laboratório e a capela, a mesa
cirúrgica e o foco, os remédios espalhados e a faixa-guia do piso; a base: o baú de pé de cama), que o lab/gera_decoracao.py junta ao MOVEIS
dele (moveis), as variantes desenhadas (variantes: as dos novos e as do BELICHE de hoje, o do quartel), o aberto e o quebrado (o baú aberto
e o arrombado, a mesa cirúrgica com o braço caído), o de dois blocos (duplos: a mesa cirúrgica), o tombado desenhado (tombados: o foco
caído no chão) e as texturas, que o lab/gera_texturas_decoracao.py junta ao MATERIAIS (materiais). Os materiais levam o prefixo "d3s_". Só
a 2S mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono: nada
de letra (a placa de piso só com o pictograma; as caixinhas de remédio só com a faixa de cor); nada aceso (o foco e a luz de cabeceira
apagados); sem água (o balde e o copo do umidificador secos e vazios). O que vai no TETO (a base 1: o foco, a cortina) é desenhado no bloco
dele: o foco no bloco debaixo do teto, descendo até 4 px no de baixo; a cortina, de 3 de alto, no bloco do meio do pé-direito de 3 (de 4 px
do chão, y = -12, até o teto, y = 32).
"""

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 2S no Mobilia
IDS = {
    "bau_de_pe_de_cama": ("Baú de pé de cama", "Footlocker", True, "axe"),
    "carro_de_limpeza": ("Carrinho de limpeza (seco)", "Janitor cart (dry)", True, "pickaxe"),
    "regua_de_gases": ("Régua de gases (vazia)", "Bedhead gas panel", False, "pickaxe"),
    "cortina_de_trilho": ("Cortina de trilho", "Hospital track curtain", False, "axe"),
    "maca_de_exame": ("Maca de exame", "Examination couch", False, "pickaxe"),
    "bancada_de_laboratorio": ("Bancada de laboratório", "Laboratory bench", False, "pickaxe"),
    "capela_de_exaustao": ("Capela de exaustão", "Fume hood", False, "pickaxe"),
    "mesa_cirurgica": ("Mesa cirúrgica", "Operating table", False, "pickaxe"),
    "foco_cirurgico": ("Foco cirúrgico (apagado)", "Surgical light (off)", True, "pickaxe"),
    "remedios_espalhados": ("Remédios espalhados", "Scattered medicine", False, "axe"),
    "faixa_guia_no_piso": ("Faixa-guia no piso", "Floor guide line", False, "axe"),
}


# ======================================================================================================== as texturas (16 x 16)


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def oliva(nome, gasto):
        """O compensado pintado de verde-oliva do baú: a tinta lisa, o veio do compensado por baixo; o gasto lasca até a madeira clara."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((84, 94, 58), r, 6)
        for y in range(0, N, 5):
            m[y, :, :3] *= 0.9
        t.poeira(m, r, 0.05)
        if gasto:
            for _ in range(7):                                      # as lascas: a madeira clara aparece
                y, x = r.integers(N), r.integers(N)
                m[y, x:x + 2, :3] = (176, 150, 108)
            t.manchas(m, r, 3, (60, 54, 40), (1, 2.5), 0.5)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def molas(nome, gasto):
        """O estrado NU de molas do beliche: a grade de arame escuro com os anéis, vazado entre eles (o recorte)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = np.zeros((N, N, 4), float)
        cor = np.array((70, 70, 72) if not gasto else (98, 64, 40), float)
        for k in range(0, N, 4):
            m[k, :, :3] = cor
            m[k, :, 3] = 255
            m[:, k, :3] = cor
            m[:, k, 3] = 255
        for y in range(2, N, 4):
            for x in range(2, N, 4):
                for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    m[y + dy, x + dx, :3] = cor * 1.2
                    m[y + dy, x + dx, 3] = 255
        if gasto:
            for _ in range(3):                                      # as molas soltas
                y, x = r.integers(N), r.integers(N)
                m[y, x, 3] = 0
        return t.fim(m)

    def pregas(cor, xadrez=False):
        """O pano pregueado da cortina: as pregas de 1 px de luz e sombra, de cima a baixo (o xadrez de quadradinhos no bege); o gasto
        rasga (os buracos vazados) e desfia a barra."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            for x in range(N):
                m[:, x, :3] *= (1.08, 1.0, 0.86, 0.94)[x % 4]
            if xadrez:
                for y in range(N):
                    for x in range(N):
                        if (x // 2 + y // 2) % 2 == 0:
                            m[y, x, :3] *= 0.86
            t.poeira(m, r, 0.04)
            if gasto:
                t.manchas(m, r, 4, (120, 110, 84), (1.5, 3.5), 0.45)
                for _ in range(3):                                  # os rasgos
                    y, x = r.integers(1, N - 3), r.integers(0, N - 2)
                    m[y:y + r.integers(2, 4), x:x + 2, 3] = 0
                for x in range(N):                                  # a barra desfiada
                    if r.random() < 0.4:
                        m[N - 1, x, 3] = 0
            return t.fim(m)
        return gerar

    def tela(nome, gasto):
        """A faixa de tela furada do alto da cortina (a rede por onde o ar passa): o branco com os furos em grade, vazados."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((214, 214, 206), r, 4)
        for y in range(1, N, 2):
            for x in range(1, N, 2):
                m[y, x, 3] = 0
        if gasto:
            t.manchas(m, r, 4, (150, 140, 110), (1.5, 3), 0.5)
        return t.fim(m)

    def colchonete(nome, gasto):
        """O colchonete preto da mesa cirúrgica, em seções (as emendas de 1 px); o gasto rasga o vinil (a espuma amarela aparece)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((40, 42, 48), r, 5)
        for y in (5, 10):
            m[y, :, :3] = (20, 20, 24)
        if gasto:
            for _ in range(3):
                y, x = r.integers(1, N - 3), r.integers(1, N - 4)
                m[y:y + 2, x:x + 3, :3] = (196, 170, 96)
            t.poeira(m, r, 0.1)
        return t.fim(m)

    def favo(nome, gasto):
        """As LENTES apagadas do foco, em favo: os círculos cinza-escuros em fileiras, no branco-acinzentado."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((200, 202, 198), r, 4)
        for y in range(1, N, 4):
            for x in range(1 + (y // 4 % 2) * 2, N, 4):
                m[y:y + 2, x:x + 2, :3] = (70, 74, 80)
        if gasto:
            t.rachaduras(m, r, 2, (40, 40, 42))
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def placa(nome, gasto):
        """A placa amarela de piso escorregadio, SÓ COM O PICTOGRAMA (sem letra): o triângulo e o boneco caindo para trás, sem rosto."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((222, 184, 36), r, 5)
        preto = (24, 22, 20)
        for y in range(3, 14):                                       # o triângulo (a borda)
            meia = (y - 3) * 7 // 11
            m[y, 8 - meia, :3] = preto
            m[y, 7 + meia, :3] = preto
        m[13, 1:15, :3] = preto
        for y, x in ((6, 9), (7, 8), (8, 7), (8, 8), (9, 6), (9, 9), (10, 5), (10, 10), (11, 6), (11, 11), (12, 4), (12, 9)):
            m[y, x, :3] = preto                                      # o boneco escorregando
        m[5, 9:11, :3] = preto                                       # a cabeça (um círculo cheio, sem rosto)
        if gasto:
            t.manchas(m, r, 4, (120, 100, 50), (1.5, 3), 0.45)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def caixinhas(nome, gasto):
        """As caixinhas de remédio deitadas, SEM LETRA: o branco com a faixa de cor (vermelha, azul, verde, amarela, laranja) pela coluna:
        cada caixinha do desenho pega a cor de onde ela fica."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((228, 228, 222), r, 4)
        cores = [(184, 48, 44), (54, 96, 168), (60, 140, 80), (214, 176, 48), (210, 120, 44)]
        for x in range(N):
            m[5:9, x, :3] = cores[(x // 3) % len(cores)]
        if gasto:
            t.manchas(m, r, 4, (170, 150, 100), (1.5, 3), 0.4)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def cartela(nome, gasto):
        """A cartela de comprimido prateada: os alvéolos em fileiras (alguns furados: o buraco escuro), vazia."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((186, 190, 196), r, 6)
        for y in range(2, N, 4):
            for x in range(2, N, 4):
                furado = r.random() < 0.6
                m[y:y + 2, x:x + 2, :3] = (90, 92, 96) if furado else (216, 220, 224)
        if gasto:
            t.manchas(m, r, 3, (140, 120, 80), (1, 2.5), 0.4)
        return t.fim(m)

    def faixa(cor):
        """O vinil da faixa-guia do piso, desbotado; o gasto descasca (os buracos vazados e a cola amarela à mostra)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            t.manchas(m, r, 3, (200, 196, 186), (2, 4), 0.25)       # o desbotado
            if gasto:
                for _ in range(6):
                    y, x = r.integers(N), r.integers(N)
                    largura = r.integers(1, 4)
                    m[y, x:x + largura, :3] = (198, 176, 96)        # a cola amarela
                    if r.random() < 0.5:
                        m[y, x:x + largura, 3] = 0                   # o buraco
                t.poeira(m, r, 0.15)
            return t.fim(m)
        return gerar

    def vidro_quebrado(nome, gasto):
        """O vidro ESTILHAÇADO da janela da capela: o claro trincado com os cacos que faltam (vazados)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((180, 200, 206), r, 5)
        m[..., 3] = 150
        t.rachaduras(m, r, 5, (230, 236, 238))
        for _ in range(4):
            y, x = r.integers(N), r.integers(N)
            m[y:y + r.integers(2, 4), x:x + r.integers(2, 4), 3] = 0
        return t.fim(m)

    def portinhas(nome, gasto):
        """O rodapé de armário da bancada: duas portinhas de aço bege, a fresta do meio e os puxadores; o gasto, a ferrugem."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((176, 166, 138), r, 6)
        m[:, 7:9, :3] = (110, 104, 88)
        m[0, :, :3] *= 0.8
        m[N - 1, :, :3] *= 0.8
        for x in (5, 10):
            m[6:9, x, :3] = (70, 70, 72)
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1.5, 3), 0.6)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def formica_manchada(nome, gasto):
        """O tampo de fórmica branca VAZIO, só com as manchas (os aros dos frascos, o respingo seco)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((222, 222, 216), r, 4)
        yy, xx = np.mgrid[0:N, 0:N]
        for _ in range(3):
            cy, cx, rr = r.integers(3, 13), r.integers(3, 13), r.uniform(1.5, 3)
            aro = np.abs(np.sqrt((yy - cy) ** 2 + (xx - cx) ** 2) - rr) < 0.6
            m[aro, :3] = (160, 140, 110)
        t.manchas(m, r, 3, (150, 120, 90), (1, 2.5), 0.5)
        if gasto:
            t.rachaduras(m, r, 3, (150, 146, 136))
        return t.fim(m)

    return {
        "d3s_oliva": oliva,
        "d3s_forro": t.tecido((40, 42, 36)),
        "d3s_corda": t.tecido((150, 132, 96)),
        "d3s_cobertor": t.tecido((86, 94, 58)),
        "d3s_espuma": t.tecido((150, 152, 148)),
        "d3s_molas": molas,
        "d3s_vinil": t.plastico((34, 86, 98)),
        "d3s_papel": t.plastico((232, 226, 204)),
        "d3s_formica": t.plastico((224, 224, 218)),
        "d3s_formica_manchada": formica_manchada,
        "d3s_portinhas": portinhas,
        "d3s_ambar": t.plastico((150, 82, 28)),
        "d3s_roxo": t.plastico((112, 62, 142)),
        "d3s_cortina_verde": pregas((150, 198, 186)),
        "d3s_cortina_azul": pregas((156, 184, 214)),
        "d3s_cortina_xadrez": pregas((206, 190, 156), xadrez=True),
        "d3s_tela": tela,
        "d3s_colchonete": colchonete,
        "d3s_braco": t.metal((110, 112, 114)),
        "d3s_creme": t.metal((206, 196, 166)),
        "d3s_cupula": t.metal((214, 214, 208)),
        "d3s_favo": favo,
        "d3s_calha": t.plastico((206, 196, 168)),
        "d3s_placa": placa,
        "d3s_caixinhas": caixinhas,
        "d3s_cartela": cartela,
        "d3s_faixa_azul": faixa((58, 98, 166)),
        "d3s_faixa_verde": faixa((60, 146, 92)),
        "d3s_faixa_amarela": faixa((214, 178, 54)),
        "d3s_vidro_quebrado": vidro_quebrado,
    }


# ======================================================================================================== as peças dos desenhos


def _tudo_menos(*faces):
    return tuple(f for f in ("north", "south", "east", "west", "up", "down") if f not in faces)


def _pano(g, x0, x1, z0, z1, mat, y0=-12, y1=27):
    """O pano da cortina em fatias de até 16 px de alto (a UV de cada uma no lugar dela: 'uvdy'), de y0 a y1."""
    B = g.B
    caixas = []
    for base in (-16, 0, 16):
        a = max(y0, base)
        b = min(y1, base + 16)
        if a < b:
            caixas.append(B((x0, a, z0), (x1, b, z1), mat, uvdy=base))
    return caixas


def _trilho(g, x0=0, x1=16):
    """O trilho de alumínio colado no teto e a faixa de tela furada logo abaixo dele (os ganchos)."""
    B = g.B
    return [B((x0, 31, 0.3), (x1, 32, 1.7), "cromado"), B((x0, 27, 0.8), (x1, 31, 1.2), "d3s_tela", sem=("up", "down"))]


def cortina(g, mat, aberta=False, caida=False, so_trilho=False):
    """A CORTINA DE TRILHO, de 3 de alto (o bloco do meio do pé-direito de 3): o trilho no teto, a tela e o pano pregueado até 4 px do chão;
    a meio aberta, o pano amontoado numa ponta; a caída, o trilho torto meio solto, um resto do pano no gancho e o pano amontoado no chão; só
    o trilho, o pano amontoado no chão."""
    B = g.B
    if so_trilho:
        return _trilho(g) + [B((1, -16, 0.2), (15, -14.5, 4.5), mat, uvdy=-16), B((3, -14.5, 0.8), (12, -13.5, 3.4), mat, uvdy=-16)]
    if aberta:
        return _trilho(g) + _pano(g, 0, 5, 0.1, 1.9, mat)
    if caida:
        # a revisão do integrador (31/10/2026): a de antes (o pano na metade do trilho e a dobra pequena) não lia como caída. Agora o
        # trilho meio solto, torto (preso numa ponta, a outra 6 px abaixo), um resto do pano ainda no gancho da ponta presa e o pano
        # amontoado no chão, para o lado do leito
        return [B((0, 31, 0.3), (16, 32, 1.7), "cromado", rot={"origin": [0, 31.5, 1], "axis": "z", "angle": -22.5}),
                B((0, 27, 0.8), (3, 31, 1.2), "d3s_tela", sem=("up", "down"))] + _pano(g, 0, 3, 0.6, 1.4, mat, y0=10, y1=27) + [
                B((0.5, -16, 0.5), (15.5, -13.5, 7.5), mat, uvdy=-16), B((2, -13.5, 1), (13, -11.5, 6.5), mat, uvdy=-16),
                B((4, -11.5, 2), (10, -10, 5.5), mat, uvdy=-16), B((11, -13.5, 3), (15, -12, 8.5), mat, uvdy=-16)]
    return _trilho(g) + _pano(g, 0, 16, 0.6, 1.4, mat)


def bau(g, aberto=False, arrombado=False):
    """O BAÚ DE PÉ DE CAMA: o compensado oliva (14 x 8, 9 de alto), as sapatas, as cantoneiras de chapa nas quinas, as alças de corda nas
    pontas, o fecho de pressão com a argola do cadeado; o aberto, a tampa em pé atrás e o forro vazio; o arrombado, a tampa caída
    encostada na frente e o fecho arrancado."""
    B = g.B
    vazio = aberto or arrombado
    c = [B((1.5, 0, 4.5), (3, 0.5, 11.5), "ferro_escuro"), B((13, 0, 4.5), (14.5, 0.5, 11.5), "ferro_escuro"),
         B((1, 0.5, 4), (15, 7.5, 12), "d3s_oliva", {"up": "d3s_forro"} if vazio else None)]
    topo = 7.7 if vazio else 9.2
    for x, z in ((0.6, 3.6), (13.9, 3.6), (0.6, 10.9), (13.9, 10.9)):
        c.append(B((x, 0.5, z), (x + 1.5, topo, z + 1.5), "ferro_escuro"))
    for x0, x1 in ((0.2, 0.8), (15.2, 15.8)):
        c += [B((x0, 3.6, 6.4), (x1, 4.3, 9.6), "d3s_corda"), B((x0, 4.3, 6.4), (x1, 5.8, 7.0), "d3s_corda"),
              B((x0, 4.3, 9.0), (x1, 5.8, 9.6), "d3s_corda")]
    if aberto:
        c.append(B((0.8, 7.5, 12), (15.2, 15.9, 13.4), "d3s_oliva"))
    elif arrombado:
        c.append(B((0.8, 0, 1.4), (15.2, 8.4, 2.8), "d3s_oliva", rot={"origin": [8, 0, 2.1], "axis": "x", "angle": 22.5}))
    else:
        c += [B((0.8, 7.5, 3.8), (15.2, 9, 12.2), "d3s_oliva"), B((7, 6, 3.5), (9, 8.5, 3.8), "ferro_escuro"),
              B((7.5, 4.6, 3.3), (8.5, 6, 3.5), "cromado")]
    return c


def carrinho(g, esfregao=True):
    """O CARRINHO DA LIMPEZA: as quatro rodinhas, a bandeja de baixo, os montantes e a prateleira de cima (o plástico cinza-escuro), o
    balde amarelo SECO com o espremedor, o esfregão de pé (o cabo de alumínio), o saco preto pendurado no aro e os frascos sem rótulo."""
    B = g.B
    c = []
    for x, z in ((1.5, 3.5), (13, 3.5), (1.5, 11), (13, 11)):
        c.append(B((x, 0, z), (x + 1.5, 1.5, z + 1.5), "borracha"))
    c += [B((1, 1.5, 3), (15, 2.5, 13), "plastico_preto"), B((1, 2.5, 12), (2, 14, 13), "plastico_preto"),
          B((14, 2.5, 12), (15, 14, 13), "plastico_preto"), B((1, 13, 9), (15, 14, 13), "plastico_preto"),
          B((9.5, 4, 9), (14.5, 12.5, 12.5), "saco"), B((9, 12.5, 8.6), (15, 13, 12.9), "cromado"),
          B((2, 2.5, 4), (8, 7.5, 9), "plastico_amarelo"), B((2.6, 7.4, 4.6), (7.4, 7.5, 8.4), "plastico_preto", sem=_tudo_menos("up")),
          B((2.5, 7.5, 5.5), (7.5, 9, 7.5), "plastico_amarelo"), B((4.5, 9, 6), (5.5, 11, 7), "plastico_preto"),
          B((2, 14, 10), (3.5, 17, 11.5), "plastico_azul"), B((4, 14, 10), (5.5, 16.5, 11.5), "plastico_verde"),
          B((6, 14, 10), (7.5, 17, 11.5), "plastico_branco")]
    if esfregao:
        c += [B((5.6, 4, 7.6), (6.4, 19, 8.4), "cromado"), B((4.6, 2.6, 6.6), (7.4, 4, 9.4), "toalha")]
    return c


def placa_de_piso(g, caida=False):
    """A PLACA amarela de piso escorregadio (o cavalete dobrável de 6 x 4 x 10, SÓ COM O PICTOGRAMA): aberta em A, de pé; ou caída, as duas
    folhas deitadas no chão."""
    B = g.B
    if caida:
        return [B((4, 0, 3), (10, 0.7, 13), "plastico_amarelo", {"up": "d3s_placa"}),
                B((4.3, 0.7, 3.3), (9.7, 1.2, 12.7), "plastico_amarelo", {"up": "d3s_placa"})]
    return [B((5, 0, 6), (11, 10, 6.6), "plastico_amarelo", {"north": "d3s_placa"}, rot={"origin": [8, 0, 6.3], "axis": "x", "angle": -22.5}),
            B((5, 0, 9.4), (11, 10, 10), "plastico_amarelo", {"south": "d3s_placa"}, rot={"origin": [8, 0, 9.7], "axis": "x", "angle": 22.5}),
            B((5, 9.2, 7.4), (11, 9.9, 8.6), "plastico_amarelo")]


def regua(g, tomadas=True, aparelhos=True, rachada=False, pendurada=False, furos=False):
    """A RÉGUA DE GASES da cabeceira (de parede, no bloco de cima do piso, as costas em z = 16): a calha bege, as tomadas de gás de cor (o
    bico verde, o amarelo e o cinza, sem letra), o fluxômetro com a bolinha, o copo do umidificador VAZIO, o interruptor e a luz apagada."""
    B = g.B
    if furos:
        c = [B((11, 5, 13.5), (16, 9, 16), "d3s_calha")]
        for x in (2.5, 5, 7.5):
            c.append(B((x, 6.5, 15.9), (x + 1.2, 7.7, 16), "ferro_escuro"))
        return c
    giro = {"origin": [16, 9, 15], "axis": "z", "angle": -22.5} if pendurada else None
    if rachada:
        c = [B((0, 4.6, 13.5), (7.6, 8.6, 16), "d3s_calha"), B((8, 5, 13.5), (16, 9, 16), "d3s_calha")]
    else:
        c = [B((0, 5, 13.5), (16, 9, 16), "d3s_calha", rot=giro)]
    dy = -0.4 if rachada else 0
    if tomadas:
        for x, mat in ((3, "plastico_verde"), (5.5, "plastico_amarelo"), (8, "aco_cinza")):
            c.append(B((x, 6.5 + (dy if x < 7.6 else 0), 13), (x + 1, 7.5 + (dy if x < 7.6 else 0), 13.5), mat, rot=giro))
    if aparelhos and not pendurada:
        c += [B((3, 3, 12.6), (4, 6.5 + dy, 13.4), "vidro"), B((3.2, 4.5, 12.8), (3.8, 5.1, 13.2), "plastico_verde"),
              B((5.5, 3, 12.4), (7, 6.5 + dy, 13.4), "vidro")]
    c += [B((11, 6.5, 13.2), (12, 7.5, 13.5), "plastico_branco", rot=giro), B((12.5, 8, 12.8), (15, 9, 13.5), "plastico_branco", rot=giro)]
    return c


def maca_de_exame(g, papel=True, rasgado=False, estofado=True):
    """A MACA DE EXAME do consultório (encostada pelo comprido): os pés e a armação de aço branco, a gaveta sob o assento, o estofado de
    vinil azul-petróleo com o terço da cabeceira erguido, o rolo de papel na ponta e o lençol de papel até o meio."""
    B = g.B
    c = []
    for x, z in ((1, 9), (14, 9), (1, 14.5), (14, 14.5)):
        c.append(B((x, 0, z), (x + 1, 6.5, z + 1), "aco_branco"))
    c += [B((0.5, 6.5, 8.5), (15.5, 7.5, 15.5), "aco_branco"), B((5, 3.5, 8.8), (11, 6.5, 15), "aco_branco"),
          B((7.5, 4.8, 8.6), (8.5, 5.2, 8.8), "cromado")]
    if estofado:
        c += [B((0.5, 7.5, 8.7), (11, 9, 15.3), "d3s_vinil"),
              B((11, 7.5, 8.7), (15.5, 9, 15.3), "d3s_vinil", rot={"origin": [11, 8.25, 12], "axis": "z", "angle": 22.5})]
    if papel and estofado:
        c += [B((0.2, 9, 9.6), (1.8, 10.6, 14.4), "d3s_papel"), B((1.8, 9, 9), (8, 9.2, 15), "d3s_papel")]
        if rasgado:
            c.append(B((3, 0.4, 8.4), (6, 9, 8.6), "d3s_papel"))
    return c


def escadinha(g, tombada=False):
    """A ESCADINHA de dois degraus da maca (o aço cromado com a borracha preta nos degraus), de pé ou tombada de lado: deitada sobre um dos
    lados, o perfil de escada dele no chão e o do outro lado 10 px acima, os degraus em pé entre os dois com a borracha virada para o lado
    (a foto de 31/10/2026: a tombada chapada no chão lia como um ralo)."""
    B = g.B
    if tombada:
        c = [B((6.5, 0, 4), (7.5, 10, 9), "cromado", {"east": "borracha"}), B((10.5, 0, 8), (11.5, 10, 13), "cromado", {"east": "borracha"})]
        for y in (0, 9):
            c += [B((3, y, 4), (6.5, y + 1, 5), "cromado"), B((3, y, 8), (10.5, y + 1, 9), "cromado"), B((3, y, 12), (10.5, y + 1, 13), "cromado")]
        return c
    c = [B((3, 3.5, 4), (13, 4.5, 9), "cromado", {"up": "borracha"}), B((3, 7.5, 8), (13, 8.5, 13), "cromado", {"up": "borracha"})]
    for x in (3, 12):
        c += [B((x, 0, 4), (x + 1, 3.5, 5), "cromado"), B((x, 0, 12), (x + 1, 7.5, 13), "cromado"), B((x, 0, 8), (x + 1, 7.5, 9), "cromado")]
    return c


def bancada(g):
    """A BANCADA DE LABORATÓRIO (encostada): o rodapé de armário com as portinhas de aço bege e o tampo de fórmica branca."""
    B = g.B
    return [B((0, 0, 3), (16, 12, 16), "aco_bege", {"north": "d3s_portinhas"}), B((0, 12, 2), (16, 13, 16), "d3s_formica")]


def capela(g, janela="fechada"):
    """A CAPELA DE EXAUSTÃO (encostada, 28 px): o armário de baixo, a câmara de aço branco com a bancada dentro, a janela de guilhotina de
    vidro (fechada, meio aberta ou estilhaçada) e o duto subindo ao teto."""
    B = g.B
    c = [B((0, 0, 4), (16, 12, 16), "aco_bege", {"north": "d3s_portinhas"}), B((1, 12, 5), (15, 12.5, 15), "d3s_formica"),
         B((0, 12, 15), (16, 26, 16), "aco_branco"), B((0, 12, 4), (1, 26, 15), "aco_branco"), B((15, 12, 4), (16, 26, 15), "aco_branco"),
         B((0, 24, 4), (16, 26, 15), "aco_branco"), B((6, 26, 9), (10, 28, 13), "aco_cinza")]
    if janela == "meio":
        c += [B((1, 18, 4.2), (15, 24, 4.8), "vidro"), B((1, 17.5, 4.1), (15, 18, 4.9), "aco_branco")]
    elif janela == "estilhacada":
        c += [B((1, 12.5, 4.2), (15, 24, 4.8), "d3s_vidro_quebrado"), B((1, 12.5, 4.1), (15, 13, 4.9), "aco_branco")]
    else:
        c += [B((1, 12.5, 4.2), (15, 24, 4.8), "vidro"), B((1, 12.5, 4.1), (15, 13, 4.9), "aco_branco")]
    return c


def mesa_cirurgica(parte, g, braco_caido=False):
    """A MESA CIRÚRGICA (dois blocos no rumo: a cabeceira e os pés à frente dela): a base de aço creme e a coluna cromada larga no meio
    (metade em cada bloco), o tampo estreito, o colchonete preto em seções, as pranchas de braço abertas em T (na cabeceira) e a
    manivela; o gasto perde as pranchas (os braços recolhidos: o material d3s_braco); o quebrado, um braço caído no chão."""
    B = g.B
    if parte == "cabeceira":
        c = [B((3, 0, 0), (13, 1, 5), "d3s_creme"), B((5, 1, 0), (11, 10, 3), "cromado"), B((4, 10, 0), (12, 11, 14), "aco_cinza"),
             B((4.3, 11, 0), (11.7, 12.5, 13.5), "d3s_colchonete"), B((5, 11, 13.5), (11, 12.8, 15.5), "d3s_colchonete")]
        if braco_caido:
            c += [B((12, 10.5, 6), (16, 11.3, 9), "d3s_braco"), B((12, 11.3, 6.2), (16, 12, 8.8), "d3s_colchonete"),
                  B((0, 0, 4), (4, 0.8, 7), "d3s_braco", rot={"origin": [2, 0, 5.5], "axis": "y", "angle": 22.5})]
        else:
            c += [B((0, 10.5, 6), (4, 11.3, 9), "d3s_braco"), B((12, 10.5, 6), (16, 11.3, 9), "d3s_braco"),
                  B((0, 11.3, 6.2), (4, 12, 8.8), "d3s_colchonete"), B((12, 11.3, 6.2), (16, 12, 8.8), "d3s_colchonete")]
        return c
    c = [B((3, 0, 11), (13, 1, 16), "d3s_creme"), B((5, 1, 13), (11, 10, 16), "cromado"), B((4, 10, 2), (12, 11, 16), "aco_cinza"),
         B((4.3, 11, 2.5), (11.7, 12.5, 16), "d3s_colchonete"), B((12, 6, 14), (13.5, 7, 15), "cromado"), B((13.5, 6.2, 14.2), (14, 8.5, 14.8), "cromado")]
    if braco_caido:
        c[3] = B((4.3, 11, 7), (11.7, 12.5, 16), "d3s_colchonete")
        c.append(B((4.3, 9.4, 1.8), (11.7, 10.9, 7), "d3s_colchonete", rot={"origin": [8, 10.9, 7], "axis": "x", "angle": -22.5}))
    return c


def foco(g, cupulas=1, torto=False):
    """O FOCO CIRÚRGICO no teto, APAGADO (o bloco debaixo do teto): a cúpula de fixação, o braço vertical, o braço articulado e 1 ou 2
    cúpulas redondas com as lentes em favo; o torto, o braço partido e a cúpula pendurada, inclinada e mais baixa."""
    B = g.B
    c = [B((6, 15, 6), (10, 16, 10), "aco_branco"), B((7.5, 10, 7.5), (8.5, 15, 8.5), "cromado")]
    lados = [(1, 0)] if cupulas == 1 else [(1, 0), (-1, 1)]
    for i, (s, k) in enumerate(lados):
        quebrado = torto and i == 0
        bx0, bx1 = (8.5, 13) if s > 0 else (3, 7.5)
        c.append(B((bx0, 10, 7.5), (bx1, 11, 8.5), "cromado"))
        ex = 12 if s > 0 else 3
        giro = {"origin": [ex + 0.5, 10, 8], "axis": "x", "angle": 22.5} if quebrado else None
        baixo = -3 if quebrado else 0
        c.append(B((ex, 6 + baixo, 7.5), (ex + 1, 10, 8.5), "cromado", rot=giro))
        cx0 = 8.5 if s > 0 else 0.5
        c += [B((cx0, 2 + baixo, 4.5), (cx0 + 7, 4 + baixo, 11.5), "d3s_cupula", {"down": "d3s_favo"}, rot=giro),
              B((cx0 + 1.5, 4 + baixo, 6), (cx0 + 5.5, 5.4 + baixo, 10), "d3s_cupula", rot=giro),
              B((cx0 + 3, 5.4 + baixo, 7.5), (cx0 + 4, 6.2 + baixo, 8.5), "cromado", rot=giro)]
    return c


def foco_caido(g):
    """O FOCO CAÍDO no chão (o tombado do foco: ao pé da mesa): a cúpula de lado, as lentes para cima, o braço partido ao lado."""
    B = g.B
    giro = {"origin": [7, 0, 8], "axis": "x", "angle": 22.5}
    return [B((3, 0, 4), (11, 2.5, 11), "d3s_cupula", {"up": "d3s_favo"}, rot=giro), B((4.5, 2.5, 5.5), (9.5, 3.6, 9.5), "d3s_cupula", rot=giro),
            B((10, 0, 9), (16, 1, 10), "cromado"), B((11, 0, 3), (12, 1, 9), "cromado", rot={"origin": [11.5, 0, 6], "axis": "y", "angle": 22.5})]


def remedios(g, monte=True, rastro=False, caixas=True):
    """Os REMÉDIOS ESPALHADOS no chão (a camada passável, com volume): as caixinhas deitadas e abertas (SEM LETRA: a faixa de cor), as
    cartelas prateadas, os frascos âmbar vazios com a tampa branca ao lado e a bula dobrada; o monte, o rastro (saindo da parede de trás),
    só as cartelas e os frascos."""
    B = g.B
    c = []
    if caixas:
        lugares = ((2, 3), (6, 2), (9.5, 4), (4, 7), (8, 8.5), (12, 9)) if monte else ((7, 1), (8.5, 4.5), (7.5, 8), (9, 11.5))
        if rastro:
            lugares = ((7, 0.5), (8.5, 3.5), (7.5, 7), (9, 10.5))
        for i, (x, z) in enumerate(lugares):
            giro = {"origin": [x + 1.5, 0, z + 1], "axis": "y", "angle": (22.5, -22.5, 0, 45, -45, 22.5)[i % 6]}
            c.append(B((x, 0, z), (x + 3, 1, z + 2), "d3s_caixinhas", rot=giro if (giro["angle"] and i % 2 == 0) else None))
    for x, z in ((3, 11), (11, 3)) if monte or not caixas else ((11, 6),):
        c.append(B((x, 0, z), (x + 3, 0.4, z + 2), "d3s_cartela"))
    for x, z in ((12, 12.5),) if caixas else ((5, 6), (9, 10)):
        c += [B((x, 0, z), (x + 3, 1.5, z + 1.5), "d3s_ambar"), B((x - 1.4, 0, z + 0.2), (x - 0.4, 1, z + 1.2), "plastico_branco")]
    if monte:
        c.append(B((1, 0, 13), (4, 0.3, 15), "d3s_papel"))
    return c


def faixa(g, mat, seta=False):
    """A FAIXA-GUIA de vinil colada no piso (0,25 px; sem palavra), na beira da frente da célula (2 px de largo): a reta, ou a ponta com a
    seta (o triângulo de 3 px). As paralelas (uma cor para cada setor) são as das duas células do meio do corredor, cada uma na sua beira."""
    B = g.B
    if seta:
        return [B((0, 0, 0.5), (10, 0.25, 2.5), mat, sem=("down",)), B((10, 0, 0), (12, 0.25, 3), mat, sem=("down",)),
                B((12, 0, 0.5), (13.5, 0.25, 2.5), mat, sem=("down",)), B((13.5, 0, 1), (14.7, 0.25, 2), mat, sem=("down",))]
    return [B((0, 0, 0.5), (16, 0.25, 2.5), mat, sem=("down",))]


# ======================================================================================================== os móveis novos


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {"bau_de_pe_de_cama": lambda: bau(g), "carro_de_limpeza": lambda: carrinho(g),
                "regua_de_gases": lambda: regua(g), "cortina_de_trilho": lambda: cortina(g, "d3s_cortina_verde"),
                "maca_de_exame": lambda: maca_de_exame(g), "bancada_de_laboratorio": lambda: microscopio(g),
                "capela_de_exaustao": lambda: capela(g), "mesa_cirurgica": lambda: mesa_cirurgica("cabeceira", g),
                "foco_cirurgico": lambda: foco(g), "remedios_espalhados": lambda: remedios(g),
                "faixa_guia_no_piso": lambda: faixa(g, "d3s_faixa_azul")}
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def microscopio(g):
    """A bancada com o MICROSCÓPIO (a variante 0, o laboratório do hospital: cinza e preto, a base, a platina, o braço e o tubo) e a
    estantinha de tubos ao lado."""
    B = g.B
    return bancada(g) + [B((5, 13, 6), (10, 13.8, 10), "ferro_escuro"), B((8.5, 13.8, 7), (9.5, 18.5, 9), "aco_cinza"),
                         B((5.5, 15, 6.5), (9, 15.6, 9.5), "ferro_escuro"), B((6.5, 16.5, 7.5), (7.5, 20, 8.5), "ferro_escuro"),
                         B((6.3, 18.8, 7.3), (7.7, 19.4, 8.7), "aco_cinza"), B((11, 13, 4), (15, 14.5, 6), "cromado"),
                         B((11.5, 14.5, 4.6), (12.1, 16.5, 5.4), "vidro"), B((13, 14.5, 4.6), (13.6, 16.5, 5.4), "vidro")]


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 2S no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje no beliche)."""
    B = g.B

    def beliche(cama_de_cima, cama_de_baixo):
        """O beliche de ferro de hoje (os quatro pés e os dois estrados) com o que fica em cima de cada estrado."""
        c = []
        for x, z in ((0, 0), (14.5, 0), (0, 14.5), (14.5, 14.5)):
            c.append(B((x, 0, z), (x + 1.5, 16, z + 1.5), "ferro_escuro"))
        c.append(B((0, 3, 0), (16, 4.5, 16), "ferro_escuro"))
        c += cama_de_baixo(4.5)
        c += cama_de_cima(11.5)
        return c

    def arrumada(y):
        """O colchão de espuma cinza com o cobertor oliva esticado, a dobra de 2 px na cabeceira e o travesseiro achatado."""
        return [B((0.6, y, 0.6), (15.4, y + 2, 15.4), "d3s_espuma"), B((0.4, y + 2, 0.4), (15.6, y + 2.3, 11.6), "d3s_cobertor"),
                B((0.4, y + 2, 11), (15.6, y + 2.9, 12.6), "d3s_cobertor"), B((3, y + 2, 12.9), (13, y + 3.1, 15), "toalha")]

    def enrolada(y):
        """O estrado nu de molas com o colchão enrolado e amarrado no pé (o rolo de 4 px, o barbante)."""
        return [B((0.6, y - 0.6, 0.6), (15.4, y - 0.2, 15.4), "d3s_molas"), B((1, y - 0.2, 0.8), (15, y + 3.8, 5.2), "d3s_espuma"),
                B((4, y - 0.25, 0.6), (4.6, y + 3.85, 5.4), "d3s_corda"), B((11.4, y - 0.25, 0.6), (12, y + 3.85, 5.4), "d3s_corda")]

    def desfeita(y, pendurado=False):
        """O colchão com o cobertor embolado e, na cama de cima, a ponta pendurada para fora."""
        c = [B((0.6, y, 0.6), (15.4, y + 2, 15.4), "d3s_espuma"), B((2, y + 2, 3), (9, y + 3.5, 9), "d3s_cobertor"),
             B((8, y + 2, 6), (14, y + 3.1, 13), "d3s_cobertor", rot={"origin": [11, y + 2, 9.5], "axis": "y", "angle": 22.5})]
        if pendurado:
            c.append(B((15.4, y - 3.5, 4), (15.8, y + 2.6, 10), "d3s_cobertor"))
        return c

    def antes(y):
        """O colchão listrado nu da cela (o de hoje)."""
        return [B((0.6, y, 0.6), (15.4, y + 1.5, 15.4), "colchao_listrado")]

    def despencado():
        """O DESPENCADO: o estrado de cima solto de um lado, em diagonal de canto a canto, a ponta em cima do colchão de baixo, amassado; a
        outra ponta presa nas colunas do fundo; o colchão de cima escorregado."""
        c = []
        for x, z in ((0, 0), (14.5, 0), (0, 14.5), (14.5, 14.5)):
            c.append(B((x, 0, z), (x + 1.5, 16 if z > 0 else 11, z + 1.5), "ferro_escuro"))
        giro = {"origin": [8, 11, 15], "axis": "x", "angle": -22.5}
        c += [B((0, 3, 0), (16, 4.5, 16), "ferro_escuro"), B((0.6, 4.5, 0.6), (15.4, 5.3, 15.4), "colchao_listrado"),
              B((1.5, 10, 1), (14.5, 11.5, 15), "ferro_escuro", rot=giro), B((2, 11.5, 2), (14, 13, 14.5), "colchao_listrado", rot=giro)]
        return c

    def remedios_espelhados():
        return g.espelhar(remedios(g))

    return {
        "beliche": [lambda: beliche(arrumada, arrumada), lambda: beliche(enrolada, enrolada),
                    lambda: beliche(lambda y: desfeita(y, True), desfeita), despencado],
        "carro_de_limpeza": [lambda: carrinho(g, esfregao=False), lambda: placa_de_piso(g), lambda: placa_de_piso(g, caida=True)],
        "regua_de_gases": [lambda: regua(g, aparelhos=False), lambda: regua(g, rachada=True), lambda: regua(g, pendurada=True),
                           lambda: regua(g, furos=True)],
        "cortina_de_trilho": [lambda: cortina(g, "d3s_cortina_azul"), lambda: cortina(g, "d3s_cortina_xadrez"),
                              lambda: cortina(g, "d3s_cortina_verde", aberta=True), lambda: cortina(g, "d3s_cortina_azul", caida=True),
                              lambda: cortina(g, "d3s_cortina_verde", so_trilho=True)],
        "maca_de_exame": [lambda: maca_de_exame(g, papel=False), lambda: maca_de_exame(g, rasgado=True),
                          lambda: maca_de_exame(g, estofado=False), lambda: escadinha(g), lambda: escadinha(g, tombada=True)],
        "bancada_de_laboratorio": [
            # 1 os tubos de ensaio vazios na estante, com as tampinhas de cor (a vermelha, a roxa, a azul e a amarela)
            lambda: bancada(g) + [B((3, 13, 6), (13, 14, 9), "cromado")]
            + [B((x, 14, 7), (x + 0.8, 17.5, 7.8), "vidro") for x in (3.6, 4.9, 6.2, 7.5, 8.8, 10.1, 11.4)]
            + [B((x, 17.5, 7), (x + 0.8, 18, 7.8), ("plastico_vermelho", "d3s_roxo", "plastico_azul", "plastico_amarelo")[k % 4])
               for k, x in enumerate((3.6, 4.9, 6.2, 7.5, 8.8, 10.1, 11.4))],
            # 2 a vidraria (o erlenmeyer, o béquer), os frascos âmbar e a pipeta deitada
            lambda: bancada(g) + [B((3, 13, 5), (6, 14.5, 8), "vidro"), B((3.7, 14.5, 5.7), (5.3, 16, 7.3), "vidro"),
                                  B((4.2, 16, 6.2), (4.8, 17.5, 6.8), "vidro"), B((7, 13, 5), (9.5, 16, 7.5), "vidro"),
                                  B((11, 13, 5), (12.5, 16, 6.5), "d3s_ambar"), B((11.2, 16, 5.2), (12.3, 16.6, 6.3), "plastico_branco"),
                                  B((13, 13, 6), (14.5, 15.5, 7.5), "d3s_ambar"), B((3, 13, 10), (12, 13.4, 10.4), "vidro")],
            # 3 a balança de precisão na caixinha de vidro
            lambda: bancada(g) + [B((5, 13, 5), (11, 13.8, 10), "plastico_branco"), B((5.3, 13.8, 5.3), (10.7, 17, 9.7), "vidro"),
                                  B((7, 13.8, 6.8), (9, 14, 8.8), "cromado"), B((6, 13, 4.5), (10, 13.6, 5), "ferro_escuro")],
            # 4 a centrífuga redonda de tampa, com o painel
            lambda: bancada(g) + [B((4, 13, 4), (11, 16, 11), "plastico_branco"), B((4.5, 16, 4.5), (10.5, 16.6, 10.5), "aco_cinza"),
                                  B((9.5, 13, 3.4), (11, 15, 4), "ferro_escuro")],
            # 5 a vazia, só as manchas
            lambda: [B((0, 0, 3), (16, 12, 16), "aco_bege", {"north": "d3s_portinhas"}), B((0, 12, 2), (16, 13, 16), "d3s_formica_manchada")]],
        "capela_de_exaustao": [lambda: capela(g, "meio"), lambda: capela(g, "estilhacada")],
        "foco_cirurgico": [lambda: foco(g, 2), lambda: foco(g, 1, torto=True), lambda: foco(g, 2, torto=True)],
        "remedios_espalhados": [lambda: remedios(g, monte=False, rastro=True), lambda: remedios(g, monte=False, caixas=False),
                                remedios_espelhados],
        "faixa_guia_no_piso": [lambda: faixa(g, "d3s_faixa_verde"), lambda: faixa(g, "d3s_faixa_amarela"),
                               lambda: faixa(g, "d3s_faixa_azul", seta=True), lambda: faixa(g, "d3s_faixa_verde", seta=True),
                               lambda: faixa(g, "d3s_faixa_amarela", seta=True)],
    }


def abertos(g):
    """O ABERTO da família: o baú com a tampa em pé e o forro vazio."""
    return {"bau_de_pe_de_cama": lambda: bau(g, aberto=True)}


def quebrados(g):
    """O QUEBRADO da família: o baú ARROMBADO (a tampa caída na frente, o fecho arrancado) e a mesa cirúrgica com um braço caído no chão e o
    colchonete escorregado (as duas partes)."""
    return {"bau_de_pe_de_cama": lambda: bau(g, arrombado=True),
            "mesa_cirurgica": {"cabeceira": lambda: mesa_cirurgica("cabeceira", g, braco_caido=True),
                               "pes": lambda: mesa_cirurgica("pes", g, braco_caido=True)}}


def duplos(g):
    """O de dois blocos da família: a mesa cirúrgica (o gasto perde as pranchas de braço: recolhidas)."""
    return {"mesa_cirurgica": {"cabeceira": lambda: mesa_cirurgica("cabeceira", g), "pes": lambda: mesa_cirurgica("pes", g),
                               "tira": {"d3s_braco"}}}


def tombados(g):
    """O tombado desenhado da família: o foco caído no chão."""
    return {"foco_cirurgico": lambda: foco_caido(g)}
