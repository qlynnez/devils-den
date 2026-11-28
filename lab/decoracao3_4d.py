# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 4D (a onda 4, 13/11/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.12 a 3.17, e os cortes que
vieram para a 4D): os móveis novos da 4D, o comércio, o escritório, a casa, a praça, a igreja e a estação por dentro (o trilho de ganchos
do açougue, o expositor de pães, o carrinho de assadeiras, as latas de tinta, a bancada de inox, a coifa, a garapeira, as roupas no chão; a
persiana, as caixas de arquivo, o cofre arrombado, o forro caído e o pendurado, o computador no chão; a gaveta no chão e os cacos de
louça; a mesa de pingue-pongue, o confessionário, o velário e a fuligem dele, o pneu pintado do parquinho, a balança decimal e o skate
largado), que o lab/gera_decoracao.py junta ao MOVEIS dele (moveis); as variantes desenhadas (variantes: as dos novos e as de hoje que a
4D acrescenta: o carrinho de compras encaixado, com as compras, sem uma roda e amassado; a chopeira e a máquina de café do balcão; a lata
de conserva da latinha); os de dois blocos (duplos: a mesa de pingue-pongue e o confessionário), o tombado desenhado (tombados: a coifa
caída no chão) e as texturas (materiais, o prefixo "d4d_"; o "d3d_" é da 1D). Só a 4D mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono:
letras, números, símbolos e cores livres, sem marca de verdade (as etiquetas das caixas, os números da balança e dos pesos, o rótulo das
latas, o dial do cofre, as 6 cores dos pneus); NADA ACESO (o velário apagado, os tocos e a fuligem velha; a coifa só com a fuligem; a
cafeteira apagada); nada se mexe; SEM ÁGUA (a chopeira, a cafeteira e a garapeira secas; a tinta é crosta, nada líquido); NADA FLUTUANDO
(o que se prende encosta de verdade no que o segura: o trilho de ganchos pelas mãos-francesas e a fuligem na parede de trás, z = 16; a
coifa e a placa do forro no teto, y = 16 do bloco debaixo do teto; a persiana no alto da janela, y = 32; cada gancho no trilho); A PEÇA
ABERTA TEM O LADO DE DENTRO (o cofre aberto, o gabinete esvaziado, o confessionário sem a porta, a gaveta, a lata aberta: as faces de dentro
desenhadas). Os giros só de 0, 22,5 e 45 graus (o GiroDosModelosTest): no eixo x, o ângulo negativo leva o alto para a FRENTE (e a ponta de
trás de uma peça deitada para CIMA); no eixo z, o positivo levanta o lado do leste. A UV fora do quadro (a lição da 4R): o elemento que passa
do bloco (o alto do carrinho, do confessionário e da balança, o pneu enterrado, o tombado que avança na célula da frente) é partido na beira
do bloco, e cada pedaço tem a UV dele de 0 a 16 (_partir).

Os DESENHOS COMPARTILHADOS (a lista §4): o copo americano dos cacos é o da 3I (decoracao3_3i._copo_americano), a bandeja do bandejão do
carrinho de assadeiras é a da 4S (decoracao3_4s._bandeja), a roda do pneu é a arte comum (o anel de oito pedaços do pneu solto e da roda
da 3D), a lata de conserva é a dos produtos no chão da 1D (decoracao3_dentro.lata, a textura d3d_lata).
"""

import math

import decoracao3_3d
import decoracao3_3i
import decoracao3_4s
import decoracao3_dentro

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 4D no Mobilia
IDS = {
    "trilho_de_ganchos": ("Trilho de ganchos", "Butcher hook rail", False, "pickaxe"),
    "expositor_de_paes": ("Expositor de pães", "Bread basket rack", True, "axe"),
    "carrinho_de_assadeiras": ("Carrinho de assadeiras", "Bakery sheet pan rack", False, "pickaxe"),
    "latas_de_tinta": ("Latas de tinta", "Paint buckets", False, "pickaxe"),
    "bancada_de_inox": ("Bancada de inox", "Stainless steel work table", False, "pickaxe"),
    "coifa": ("Coifa", "Range hood", True, "pickaxe"),
    "moenda_de_cana": ("Garapeira (moenda de cana)", "Sugarcane press", False, "pickaxe"),
    "roupas_no_chao": ("Roupas no chão", "Clothes on the floor", False, "axe"),
    "persiana": ("Persiana", "Venetian blind", False, "pickaxe"),
    "caixas_de_arquivo": ("Caixas de arquivo", "Archive boxes", False, "axe"),
    "cofre_arrombado": ("Cofre", "Small safe", False, "pickaxe"),
    "forro_caido": ("Forro caído", "Fallen ceiling tiles", False, "pickaxe"),
    "forro_pendurado": ("Placa de forro pendurada", "Hanging ceiling tile", False, "pickaxe"),
    "computador_no_chao": ("Computador no chão", "Gutted computer on the floor", False, "pickaxe"),
    "gaveta_no_chao": ("Gaveta no chão", "Pulled-out drawer", False, "axe"),
    "cacos_de_louca": ("Cacos de louça", "Broken dishes", False, "pickaxe"),
    "mesa_de_pingue_pongue": ("Mesa de pingue-pongue", "Concrete ping-pong table", False, "pickaxe"),
    "confessionario": ("Confessionário", "Confessional", False, "axe"),
    "velario": ("Velário (apagado)", "Votive candle stand (unlit)", False, "pickaxe"),
    "fuligem_na_parede": ("Fuligem na parede", "Soot on the wall", False, "pickaxe"),
    "pneu_pintado": ("Pneu pintado", "Painted playground tire", False, "pickaxe"),
    "balanca_decimal": ("Balança decimal", "Platform beam scale", False, "pickaxe"),
    "skate": ("Skate largado", "Abandoned skateboard", False, "axe"),
}

# a fonte de 3 x 5 dos números (a da 4S: a balança, os pesos, as etiquetas)
DIGITOS = decoracao3_4s.DIGITOS

# as cores (o nome e o RGB) das latas de tinta, dos pneus e do skate
CORES_DA_TINTA = {"azul": (46, 92, 168), "vermelha": (176, 46, 40), "verde": (52, 140, 66), "amarela": (226, 186, 40),
                  "branca": (232, 230, 222), "cinza": (128, 130, 132)}
CORES_DO_PNEU = {"amarelo": (230, 190, 36), "vermelho": (196, 50, 40), "azul": (48, 96, 182), "verde": (56, 150, 70),
                 "branco": (236, 234, 228), "laranja": (232, 120, 34)}
ORDEM_DO_PNEU = ("amarelo", "vermelho", "azul", "verde", "branco", "laranja")


# ======================================================================================================== as texturas (16 x 16)


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def rng(nome, gasto):
        return t.rng(nome + ("_g" if gasto else ""))

    def liso(cor, grao=6, gasto_cor=(120, 104, 80), riscos=0):
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(cor, r, grao)
            if riscos:
                t.riscos(m, r, riscos, 18)
            if gasto:
                t.manchas(m, r, 4, gasto_cor, (1.5, 3), 0.4)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def ferro(cor):
        """O ferro pintado (o fundido da garapeira e da balança, o cofre): a tinta lascada mostrando o ferro escuro; o gasto, a ferrugem."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(cor, r, 8)
            t.manchas(m, r, 3, (52, 50, 48), (0.8, 1.6), 0.7)
            t.riscos(m, r, 4, -26)
            t.poeira(m, r, 0.06)
            if gasto:
                t.manchas(m, r, 7, (116, 64, 34), (1.2, 3.2), 0.75)
                t.manchas(m, r, 2, (66, 40, 24), (1, 2), 0.7)
            return t.fim(m)
        return gerar

    def numero(m, texto, y, x, cor):
        for k, ch in enumerate(texto):
            for dy, linha in enumerate(DIGITOS[ch]):
                for dx, b in enumerate(linha):
                    yy, xx = y + dy, x + 4 * k + dx
                    if b == "1" and 0 <= yy < N and 0 <= xx < N:
                        m[yy, xx, :3] = cor

    def vazado(m, r, fracao):
        """Fura a textura (o recorte: o alfa 0 nos furos)."""
        buraco = r.random((N, N)) < fracao
        m[buraco, 3] = 0
        return m

    tex = {}

    # ---------------------------------------------------------------------------------------------------- os metais e o inox
    tex["d4d_aluminio"] = liso((186, 188, 190), 6, (130, 126, 112), riscos=4)
    tex["d4d_trilho"] = liso((196, 198, 200), 4, (138, 132, 116), riscos=2)
    tex["d4d_ferro_verde"] = ferro((44, 84, 58))
    tex["d4d_ferro_vermelho"] = ferro((128, 40, 34))
    tex["d4d_ferro_preto"] = ferro((40, 40, 42))
    tex["d4d_motor_cinza"] = ferro((96, 104, 110))
    tex["d4d_cofre_verde"] = ferro((40, 70, 54))
    tex["d4d_cofre_cinza"] = ferro((96, 98, 100))

    def coifa(jeito):
        """A COIFA de inox: o escovado claro, a fuligem velha subindo da boca (o queimado estático, de baixo para cima); a gordura escorrida
        em fios amarelos-escuros; o filtro de grelha em ranhuras; sem o filtro, os buracos escuros."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((176, 178, 178), r, 5)
            for x in range(N):
                m[:, x, :3] += (x % 3 == 0) * 6
            for y in range(N):
                f = max(0.0, (y - 7) / 9.0) * (0.75 if gasto else 0.5)
                m[y, :, :3] = m[y, :, :3] * (1 - f) + np.array((34, 30, 26)) * f
            if jeito == "gordura" or gasto:
                for _ in range(5 if jeito == "gordura" else 2):
                    x = int(r.integers(1, N - 1))
                    y0 = int(r.integers(0, 6))
                    for y in range(y0, min(N, y0 + int(r.integers(5, 11)))):
                        m[y, x, :3] = (118, 92, 40)
            if jeito == "filtro":
                for y in range(1, N - 1):
                    for x in range(1, N - 1):
                        if y % 3 != 0 and x % 5 != 0:
                            m[y, x, :3] = m[y, x, :3] * 0.55
                m[0, :, :3] = m[N - 1, :, :3] = (120, 120, 118)
            if jeito == "sem_filtro":
                for y0 in (2, 9):
                    m[y0:y0 + 5, 1:7, :3] = (22, 20, 18)
                    m[y0:y0 + 5, 9:15, :3] = (24, 22, 20)
            return t.fim(m)
        return gerar

    tex["d4d_coifa"] = coifa("liso")
    tex["d4d_coifa_gordura"] = coifa("gordura")
    tex["d4d_filtro"] = coifa("filtro")
    tex["d4d_coifa_sem_filtro"] = coifa("sem_filtro")

    def ferrugem_escorrida(nome, gasto):
        """A FERRUGEM ESCORRIDA na parede, debaixo do trilho (o recorte): os fios de ferrugem descendo das mãos-francesas e dos ganchos."""
        r = rng(nome, gasto)
        m = np.zeros((N, N, 4), float)
        for x0 in (1, 2, 6, 9, 13, 14):
            comp = int(r.integers(7, 16))
            for y in range(comp):
                x = x0 + (1 if r.random() < 0.15 else 0)
                if x < N:
                    a = 1 - y / (comp + 2)
                    m[y, x, :3] = np.array((112, 58, 30)) * (0.8 + 0.3 * r.random())
                    m[y, x, 3] = 255 if a > 0.25 else 0
        return t.fim(m)

    tex["d4d_ferrugem_escorrida"] = ferrugem_escorrida

    def latao(nome, gasto):
        """O TRAVESSÃO DE LATÃO da balança: o latão escuro com os traços da escala e os números (5 em 5) em cima."""
        r = rng(nome, gasto)
        m = t.base((168, 136, 64) if not gasto else (118, 98, 52), r, 8)
        for x in range(0, N, 2):
            m[4:8, x, :3] = (52, 40, 18)
        for x in range(0, N, 8):
            m[2:8, x, :3] = (40, 30, 14)
        numero(m, "50", 9, 2, (42, 32, 14))
        return t.fim(m)

    tex["d4d_latao"] = latao

    def chapa_xadrez(nome, gasto):
        """A CHAPA XADREZ da plataforma da balança (os relevos em diagonal)."""
        r = rng(nome, gasto)
        m = t.base((92, 94, 96), r, 6)
        for y in range(N):
            for x in range(N):
                if (x + 2 * y) % 8 == 0 or (x - 2 * y) % 8 == 4:
                    m[y, x, :3] += 30
        if gasto:
            t.manchas(m, r, 6, (112, 62, 34), (1.5, 3), 0.6)
        return t.fim(m)

    tex["d4d_chapa_xadrez"] = chapa_xadrez

    def peso(nome, gasto):
        """O PESO de ferro (o disco preto com o número do quilo, em relevo claro)."""
        r = rng(nome, gasto)
        m = t.base((44, 44, 46), r, 6)
        numero(m, "10", 5, 4, (150, 150, 146))
        if gasto:
            t.manchas(m, r, 4, (112, 62, 34), (1, 2.5), 0.6)
        return t.fim(m)

    tex["d4d_peso"] = peso

    def juta(nome, gasto):
        """O SACO DE JUTA (a trama grossa, a costura escura)."""
        r = rng(nome, gasto)
        m = t.base((156, 128, 86), r, 10)
        for y in range(N):
            for x in range(N):
                if (x + y) % 2 == 0:
                    m[y, x, :3] -= 16
        m[:, 7, :3] = (96, 74, 44)
        if gasto:
            t.manchas(m, r, 4, (90, 76, 56), (1.5, 3), 0.5)
        return t.fim(m)

    tex["d4d_juta"] = juta

    # ---------------------------------------------------------------------------------------------------- o açougue e a padaria
    def cesto_dentro(nome, gasto):
        """O CESTO DE VIME por dentro, visto de cima: a trama, a borda clara e o farelo seco no fundo."""
        r = rng(nome, gasto)
        m = t.base((150, 112, 62), r, 10)
        for y in range(N):
            for x in range(N):
                if (x // 2 + y // 2) % 2 == 0:
                    m[y, x, :3] -= 22
        m[0, :, :3] = m[N - 1, :, :3] = (178, 140, 86)
        m[:, 0, :3] = (178, 140, 86)
        m[:, N - 1, :3] = (178, 140, 86)
        for _ in range(10 if not gasto else 4):
            y, x = int(r.integers(3, 13)), int(r.integers(3, 13))
            m[y, x, :3] = (214, 186, 132)
        if gasto:
            t.poeira(m, r, 0.15)
        return t.fim(m)

    tex["d4d_cesto_dentro"] = cesto_dentro
    tex["d4d_acrilico"] = liso((206, 204, 186), 4, (150, 140, 112))

    def panela_dentro(nome, gasto):
        """A PANELA de alumínio por dentro (o fundo escuro, o anel da borda claro)."""
        r = rng(nome, gasto)
        m = t.base((120, 120, 118), r, 6)
        m[0, :, :3] = m[N - 1, :, :3] = (196, 196, 194)
        m[:, 0, :3] = m[:, N - 1, :3] = (196, 196, 194)
        t.manchas(m, r, 2, (60, 58, 54), (2, 4), 0.5)
        return t.fim(m)

    tex["d4d_panela_dentro"] = panela_dentro

    # ---------------------------------------------------------------------------------------------------- as latas de tinta
    def lata_de_tinta(cor):
        """A LATA DE 18 LITROS: a folha de flandres encardida, a faixa do rótulo na cor da tinta (o friso mais escuro no meio, sem letra nem
        marca), o escorrido seco da tinta descendo da boca. O desenho cabe na face de 7 px da lata (as linhas 9 a 15: a borda, o escorrido, a
        faixa, o fundo; a UV dos lados é dada no _lata) e se repete nas linhas 2 a 8 (a lata deitada mostra as de cima)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((196, 196, 192), r, 5)
            for y0 in (2, 9):
                m[y0, :, :3] = (160, 160, 156)
                m[y0 + 3:y0 + 6, :, :3] = c * 0.92 + 10
                m[y0 + 4, :, :3] = c * 0.78
                m[y0 + 6, :, :3] = (172, 172, 168)
                # um escorrido só na janela de cada face (as colunas 6 a 9 e 5 a 10 da UV do _lata: a coluna 8)
                for x in (1, 4, 8, 12):
                    comp = int(r.integers(1, 3))
                    m[y0 + 1:y0 + 1 + comp, x, :3] = c * 0.95
            if gasto:
                t.manchas(m, r, 5, (122, 72, 40), (1, 2.5), 0.6)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    for nome_cor, cor in CORES_DA_TINTA.items():
        tex["d4d_lata_" + nome_cor] = lata_de_tinta(cor)

    def tampa(nome, gasto):
        """A TAMPA da lata (o anel de fecho e o miolo, a ferrugem no gasto)."""
        r = rng(nome, gasto)
        m = t.base((180, 180, 176), r, 5)
        yy, xx = np.mgrid[0:N, 0:N]
        d = np.sqrt((yy - 7.5) ** 2 + (xx - 7.5) ** 2)
        m[(d > 5.5) & (d < 6.6), :3] = (132, 132, 128)
        if gasto:
            t.manchas(m, r, 4, (118, 66, 36), (1, 2.5), 0.6)
        return t.fim(m)

    tex["d4d_lata_tampa"] = tampa

    def crosta(cor):
        """A CROSTA de tinta seca na boca da lata aberta (rachada, sem brilho: nada líquido)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c * 0.85), r, 10)
            t.rachaduras(m, r, 5, tuple(c * 0.55))
            m[0, :, :3] = m[N - 1, :, :3] = m[:, 0, :3] = m[:, N - 1, :3] = (190, 190, 186)
            return t.fim(m)
        return gerar

    for nome_cor in ("cinza", "amarela", "azul", "verde"):
        tex["d4d_crosta_" + nome_cor] = crosta(CORES_DA_TINTA[nome_cor])

    def mancha(cor):
        """A MANCHA DE TINTA SECA no chão (o recorte: a poça que endureceu, a borda irregular, as rachaduras)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c * 0.8), r, 8)
            yy, xx = np.mgrid[0:N, 0:N]
            d = np.sqrt(((yy - 8) / 7.5) ** 2 + ((xx - 6.5) / 6.0) ** 2) + 0.18 * np.sin(xx * 1.7) * np.cos(yy * 1.3)
            m[..., 3] = np.where(d < 1.0, 255, 0)
            t.rachaduras(m, r, 3, tuple(c * 0.5))
            return t.fim(m)
        return gerar

    tex["d4d_mancha_azul"] = mancha(CORES_DA_TINTA["azul"])
    tex["d4d_mancha_verde"] = mancha(CORES_DA_TINTA["verde"])

    def cerdas(nome, gasto):
        """As CERDAS duras do pincel (o pelo empedrado de tinta)."""
        r = rng(nome, gasto)
        m = t.base((172, 150, 108), r, 12)
        for x in range(0, N, 2):
            m[:, x, :3] -= 26
        t.manchas(m, r, 3, (128, 130, 132), (1.5, 3), 0.6)
        return t.fim(m)

    tex["d4d_cerdas"] = cerdas

    def lata_amassada(nome, gasto):
        """A LATA VAZIA AMASSADA (a folha vincada com os escorridos)."""
        r = rng(nome, gasto)
        m = t.base((200, 198, 190), r, 8)
        t.riscos(m, r, 9, -40)
        m[6:10, :, :3] = (52, 140, 66)
        t.manchas(m, r, 4, (120, 70, 40), (1, 2.5), 0.6)
        return t.fim(m)

    tex["d4d_lata_amassada"] = lata_amassada

    # ---------------------------------------------------------------------------------------------------- a garapeira
    def cana(nome, gasto):
        """A CANA seca (o colmo palha com os nós escuros)."""
        r = rng(nome, gasto)
        m = t.base((196, 176, 106), r, 10)
        for y in (2, 7, 12):
            m[y, :, :3] = (110, 90, 46)
        for x in range(N):
            m[:, x, :3] -= (x % 4 == 0) * 14
        if gasto:
            t.poeira(m, r, 0.15, (150, 138, 110))
        return t.fim(m)

    tex["d4d_cana"] = cana

    def bagaco(nome, gasto):
        """O BAGAÇO seco espalhado (o recorte: as fibras palha amassadas)."""
        r = rng(nome, gasto)
        m = t.base((200, 184, 132), r, 18)
        for _ in range(12):
            y, x = int(r.integers(N)), int(r.integers(N))
            for k in range(int(r.integers(3, 7))):
                m[y % N, (x + k) % N, :3] = (150, 130, 80)
        return t.fim(vazado(m, r, 0.25))

    tex["d4d_bagaco"] = bagaco

    def rolo(nome, gasto):
        """O ROLO da moenda (as ranhuras do ferro, sem tinta)."""
        r = rng(nome, gasto)
        m = t.base((84, 82, 80), r, 6)
        for x in range(0, N, 2):
            m[:, x, :3] -= 20
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1, 2.5), 0.6)
        return t.fim(m)

    tex["d4d_rolo"] = rolo

    # ---------------------------------------------------------------------------------------------------- a chopeira e a cafeteira
    def cafeteira(nome, gasto):
        """A FRENTE DA MÁQUINA DE CAFÉ expresso (apagada): os dois grupos escuros, os botões redondos, o manômetro sem ponteiro."""
        r = rng(nome, gasto)
        m = t.base((188, 188, 186), r, 5)
        for x0 in (2, 10):
            m[9:14, x0:x0 + 4, :3] = (52, 52, 54)
            m[13:15, x0 + 1:x0 + 3, :3] = (30, 30, 30)
        for x in (3, 6, 9, 12):
            m[3:5, x:x + 2, :3] = (34, 34, 36)
        m[2:6, 7:9, :3] = (226, 224, 214)
        if gasto:
            t.manchas(m, r, 5, (120, 104, 70), (1, 2.5), 0.5)
        return t.fim(m)

    tex["d4d_cafeteira"] = cafeteira

    def xicara_dentro(nome, gasto):
        """A XÍCARA por dentro (a louça branca e o fundo com a mancha seca do café)."""
        r = rng(nome, gasto)
        m = t.base((232, 230, 224), r, 4)
        m[5:11, 5:11, :3] = (110, 78, 50)
        return t.fim(m)

    tex["d4d_xicara_dentro"] = xicara_dentro

    # ---------------------------------------------------------------------------------------------------- as roupas
    def blusa(cor):
        """A BLUSA ABERTA no chão (a gola, a carreira de botões, as dobras)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c), r, 10)
            m[0:2, 5:11, :3] = c * 0.7
            for y in range(2, N, 3):
                m[y, 7:9, :3] = (226, 224, 216)
            t.riscos(m, r, 6, -24)
            if gasto:
                t.manchas(m, r, 5, (110, 100, 84), (1.5, 3), 0.5)
                t.poeira(m, r, 0.15)
            return t.fim(m)
        return gerar

    tex["d4d_blusa_azul"] = blusa((62, 96, 150))
    tex["d4d_blusa_vermelha"] = blusa((160, 48, 50))

    def monte_de_roupa(cores):
        """O MONTE DE ROUPA (as peças dobradas e emboladas, cada faixa de uma cor)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = np.zeros((N, N, 4), float)
            y = 0
            k = 0
            while y < N:
                h = int(r.integers(2, 5))
                c = np.array(cores[k % len(cores)], float)
                m[y:y + h, :, :3] = c + (r.random((min(h, N - y), N, 1)) - 0.5) * 18
                m[y:y + h, :, 3] = 255
                y += h
                k += 1
            t.riscos(m, r, 8, -28)
            if gasto:
                t.manchas(m, r, 5, (112, 100, 80), (1.5, 3), 0.5)
            return t.fim(m)
        return gerar

    tex["d4d_roupa_quente"] = monte_de_roupa(((168, 52, 46), (210, 186, 140), (218, 120, 44), (120, 40, 60)))
    tex["d4d_roupa_fria"] = monte_de_roupa(((52, 82, 140), (120, 124, 128), (56, 110, 74), (30, 34, 48)))

    # ---------------------------------------------------------------------------------------------------- a persiana
    def laminas(cor, bolo=False):
        """As LÂMINAS DA PERSIANA (o recorte: uma lâmina de 1 px a cada 1,5, o vão de luz entre elas; o gasto, as tortas e as faltando); o
        BOLO das lâminas recolhidas no alto (sem vão)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = np.zeros((N, N, 4), float)
            for y in range(N):
                if bolo or y % 3 != 2:
                    m[y, :, :3] = c * (0.92 if y % 3 == 0 else 1.0) + (r.random((N, 1)) - 0.5) * 10
                    m[y, :, 3] = 255
            if gasto and not bolo:
                for _ in range(3):
                    y = int(r.integers(N))
                    x0 = int(r.integers(0, 8))
                    m[y, x0:x0 + int(r.integers(4, 9)), 3] = 0
                t.manchas(m, r, 4, (120, 110, 90), (1, 2.5), 0.5)
            return t.fim(m)
        return gerar

    tex["d4d_laminas_bege"] = laminas((206, 192, 160))
    tex["d4d_laminas_branca"] = laminas((222, 222, 216))
    tex["d4d_laminas_cinza"] = laminas((150, 154, 158))
    tex["d4d_laminas_bolo"] = laminas((200, 196, 184), True)

    # ---------------------------------------------------------------------------------------------------- as caixas de arquivo
    def polionda(cor, frente=False, mofo=False):
        """A CAIXA-ARQUIVO de polionda (ou de papelão pardo mofado): a canaleta do plástico; a frente com a etiqueta clara (o ano escrito à
        mão) e a alça vazada."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c), r, 6)
            if not mofo:
                for x in range(0, N, 2):
                    m[:, x, :3] -= 8
            if frente:
                m[3:9, 3:13, :3] = (236, 232, 214)
                numero(m, ("87", "92", "98", "03")[int(r.integers(0, 4))], 4, 5, (60, 60, 72))
                m[11:13, 5:11, :3] = (18, 18, 20)
            if mofo or gasto:
                t.manchas(m, r, 6 if mofo else 3, (66, 74, 52), (1, 2.5), 0.55)
                t.manchas(m, r, 3, (90, 80, 60), (1.5, 3), 0.4)
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    tex["d4d_polionda_azul"] = polionda((54, 96, 168))
    tex["d4d_polionda_amarela"] = polionda((218, 182, 52))
    tex["d4d_papelao_mofado"] = polionda((150, 116, 76), mofo=True)
    tex["d4d_arquivo_azul_frente"] = polionda((54, 96, 168), True)
    tex["d4d_arquivo_amarelo_frente"] = polionda((218, 182, 52), True)
    tex["d4d_arquivo_pardo_frente"] = polionda((150, 116, 76), True, True)

    def pastas(nome, gasto):
        """As PASTAS e as folhas saindo (de cima: as capas de cor e o branco das folhas)."""
        r = rng(nome, gasto)
        m = t.base((228, 224, 210), r, 6)
        for k, c in enumerate(((180, 60, 50), (60, 110, 60), (60, 80, 150), (200, 170, 60))):
            m[k * 4:k * 4 + 2, :, :3] = c
        if gasto:
            t.manchas(m, r, 4, (150, 130, 90), (1.5, 3), 0.5)
        return t.fim(m)

    tex["d4d_pastas"] = pastas

    def caixa_aberta(nome, gasto):
        """A CAIXA-ARQUIVO ABERTA vista de cima (o lado de dentro: as pastas em pé, as folhas)."""
        r = rng(nome, gasto)
        m = t.base((54, 96, 168), r, 6)
        m[1:N - 1, 1:N - 1, :3] = (226, 222, 206)
        for x in range(2, N - 2, 3):
            m[1:N - 1, x, :3] = (150, 120, 70)
        return t.fim(m)

    tex["d4d_caixa_aberta"] = caixa_aberta

    # ---------------------------------------------------------------------------------------------------- o cofre
    def porta_do_cofre(cor, dial=True, broca=False):
        """A PORTA DO COFRE (o dial de anel serrilhado com os números, a manopla, a moldura); o arrombado com o furo da broca junto da
        fechadura; o sem dial, o buraco e os riscos."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c), r, 6)
            m[0, :, :3] = m[N - 1, :, :3] = m[:, 0, :3] = m[:, N - 1, :3] = c * 0.6
            yy, xx = np.mgrid[0:N, 0:N]
            d = np.sqrt((yy - 6.5) ** 2 + (xx - 6.5) ** 2)
            if dial:
                m[d < 3.6, :3] = (178, 176, 168)
                m[(d >= 3.6) & (d < 4.4), :3] = (70, 70, 66)
                m[(d < 3.6) & ((yy + xx) % 2 == 0) & (d > 2.6), :3] = (120, 118, 112)
                m[3, 6:8, :3] = (30, 30, 30)
            else:
                m[d < 2.2, :3] = (14, 14, 14)
                t.riscos(m, r, 8, 50)
            if broca:
                m[9:11, 9:11, :3] = (12, 12, 12)
                m[8:12, 8:12, :3] = np.maximum(m[8:12, 8:12, :3], 0) * 0.6
            m[11:13, 9:14, :3] = (190, 188, 180)
            if gasto:
                t.manchas(m, r, 5, (112, 62, 34), (1, 2.5), 0.6)
            return t.fim(m)
        return gerar

    tex["d4d_cofre_porta_verde"] = porta_do_cofre((40, 70, 54))
    tex["d4d_cofre_porta_cinza"] = porta_do_cofre((96, 98, 100))
    tex["d4d_cofre_porta_sem_dial"] = porta_do_cofre((96, 98, 100), dial=False)
    tex["d4d_cofre_porta_furada"] = porta_do_cofre((40, 70, 54), broca=True)

    def cofre_dentro(nome, gasto):
        """O COFRE POR DENTRO (aberto e vazio: as paredes grossas, a prateleira do meio vazia, o fundo escuro)."""
        r = rng(nome, gasto)
        m = t.base((40, 42, 42), r, 6)
        m[:2, :, :3] = m[N - 2:, :, :3] = (120, 122, 120)
        m[:, :2, :3] = m[:, N - 2:, :3] = (120, 122, 120)
        m[7:9, 2:N - 2, :3] = (96, 98, 96)
        return t.fim(m)

    tex["d4d_cofre_dentro"] = cofre_dentro

    def porta_dentro(nome, gasto):
        """A PORTA DO COFRE POR DENTRO (a chapa do mecanismo, os pinos da tranca, o furo da broca atravessado)."""
        r = rng(nome, gasto)
        m = t.base((110, 112, 110), r, 6)
        m[2:14, 2:14, :3] = (84, 86, 84)
        for y in (4, 8, 12):
            m[y, 12:16, :3] = (190, 186, 170)
        m[8:10, 6:8, :3] = (10, 10, 10)
        return t.fim(m)

    tex["d4d_cofre_porta_dentro"] = porta_dentro

    # ---------------------------------------------------------------------------------------------------- o forro
    def forro(nome, gasto):
        """A PLACA DE FORRO de fibra mineral (o branco-bege com os furinhos, a borda lascada, a mancha amarela de infiltração)."""
        r = rng(nome, gasto)
        m = t.base((222, 216, 200), r, 6)
        for _ in range(40):
            y, x = int(r.integers(N)), int(r.integers(N))
            m[y, x, :3] -= 40
        t.manchas(m, r, 2, (196, 170, 108), (2.5, 4.5), 0.5)
        if gasto:
            t.manchas(m, r, 3, (120, 104, 70), (2, 4), 0.55)
        return t.fim(m)

    tex["d4d_forro"] = forro

    def po(nome, gasto):
        """O PÓ BRANCO da placa esfarelada (o recorte)."""
        r = rng(nome, gasto)
        m = t.base((232, 228, 216), r, 8)
        return t.fim(vazado(m, r, 0.45))

    tex["d4d_po"] = po

    # ---------------------------------------------------------------------------------------------------- o computador
    tex["d4d_gabinete_bege"] = liso((206, 198, 176), 5, (150, 130, 90))

    def gabinete_frente(nome, gasto):
        """A FRENTE DO GABINETE (as baias vazias e escuras, o botão, sem marca)."""
        r = rng(nome, gasto)
        m = t.base((206, 198, 176), r, 5)
        for y0 in (2, 5):
            m[y0:y0 + 2, 2:14, :3] = (34, 34, 34)
        m[10, 3:5, :3] = (90, 90, 90)
        if gasto:
            t.manchas(m, r, 4, (150, 130, 90), (1.5, 3), 0.5)
        return t.fim(m)

    tex["d4d_gabinete_frente"] = gabinete_frente

    def gabinete_dentro(nome, gasto):
        """O GABINETE ABERTO E ESVAZIADO (a chapa do fundo, os furos dos parafusos, os fios cortados: a placa e as peças foram levadas)."""
        r = rng(nome, gasto)
        m = t.base((132, 134, 132), r, 6)
        for y, x in ((3, 3), (3, 12), (12, 3), (12, 12), (7, 7)):
            m[y, x, :3] = (40, 40, 40)
        for x0, c in ((5, (190, 40, 40)), (8, (230, 210, 60)), (10, (40, 40, 40))):
            m[1:5, x0, :3] = c
        return t.fim(m)

    tex["d4d_gabinete_dentro"] = gabinete_dentro
    tex["d4d_monitor_costas"] = liso((48, 48, 50), 5, (100, 96, 86))

    def tela_estourada(nome, gasto):
        """A TELA ESTOURADA (o furo em estrela no escuro, as trincas)."""
        r = rng(nome, gasto)
        m = t.base((26, 28, 32), r, 4)
        for ang in range(0, 360, 45):
            for k in range(1, 8):
                y = int(round(7.5 + k * math.sin(math.radians(ang))))
                x = int(round(7.5 + k * math.cos(math.radians(ang))))
                if 0 <= y < N and 0 <= x < N:
                    m[y, x, :3] = (150, 156, 160)
        m[6:9, 6:9, :3] = (6, 6, 8)
        return t.fim(m)

    tex["d4d_tela_estourada"] = tela_estourada

    def teclado(nome, gasto):
        """O TECLADO (as teclas em fileiras)."""
        r = rng(nome, gasto)
        m = t.base((60, 60, 62), r, 4)
        for y in range(1, N, 3):
            for x in range(1, N, 2):
                m[y:y + 2, x, :3] = (176, 174, 168)
        if gasto:
            t.poeira(m, r, 0.2)
        return t.fim(m)

    tex["d4d_teclado"] = teclado

    def estabilizador(nome, gasto):
        """O ESTABILIZADOR (a frente com as tomadas e a chave, apagado)."""
        r = rng(nome, gasto)
        m = t.base((40, 40, 42), r, 4)
        for x0 in (2, 7, 12):
            m[6:10, x0:x0 + 3, :3] = (190, 188, 180)
            m[7, x0 + 1, :3] = (20, 20, 20)
        m[2:4, 2:4, :3] = (120, 40, 36)
        return t.fim(m)

    tex["d4d_estabilizador"] = estabilizador

    # ---------------------------------------------------------------------------------------------------- a gaveta e a louça
    def gaveta_dentro(jeito):
        """A GAVETA por dentro (vazia: o fundo de compensado e as laterais; com as pastas: o aço do arquivo e as capas em pé); o FUNDO de fora
        (a de boca para baixo)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            if jeito == "aco":
                m = t.base((196, 186, 160), r, 5)
                for x in range(2, N - 2, 2):
                    m[2:N - 2, x, :3] = ((180, 60, 50), (60, 110, 60), (60, 80, 150))[x % 3]
            elif jeito == "fundo":
                m = t.base((176, 150, 108), r, 10)
                for y in range(0, N, 4):
                    m[y, :, :3] -= 18
            else:
                m = t.base((150, 112, 72), r, 8)
                m[2:N - 2, 2:N - 2, :3] = (178, 150, 108)
            if gasto:
                t.manchas(m, r, 3, (100, 86, 64), (1.5, 3), 0.5)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    tex["d4d_gaveta_dentro"] = gaveta_dentro("vazia")
    tex["d4d_gaveta_pastas"] = gaveta_dentro("aco")
    tex["d4d_fundo_de_gaveta"] = gaveta_dentro("fundo")

    def louca(cor):
        """A LOUÇA DE FRISO (o branco do prato com o friso de cor perto da borda)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((236, 234, 228), r, 4)
            m[1, :, :3] = c
            m[N - 2, :, :3] = c
            m[:, 1, :3] = c
            m[:, N - 2, :3] = c
            if gasto:
                t.manchas(m, r, 3, (150, 140, 120), (1, 2), 0.5)
            return t.fim(m)
        return gerar

    tex["d4d_louca_azul"] = louca((46, 84, 160))
    tex["d4d_louca_verde"] = louca((52, 128, 76))

    # ---------------------------------------------------------------------------------------------------- a praça e a escola
    def tampo(jeito):
        """O TAMPO DA MESA DE PINGUE-PONGUE de concreto (o verde desbotado com as linhas brancas gastas: a borda e a do meio); sem tinta,
        o cinza do concreto; rachado, a trinca atravessada."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            if jeito == "cinza":
                m = t.base((150, 150, 146), r, 12)
                m[:, 0, :3] = m[:, N - 1, :3] = (170, 172, 168)
            else:
                m = t.base((60, 112, 84) if not gasto else (98, 128, 108), r, 10)
                m[:, 0, :3] = m[:, N - 1, :3] = (220, 222, 214)
                m[:, 7:9, :3] = (214, 216, 208)
                t.manchas(m, r, 4, (150, 150, 146), (1, 2.5), 0.55)
            if jeito == "rachado":
                t.rachaduras(m, r, 3, (30, 34, 30))
            return t.fim(m)
        return gerar

    tex["d4d_tampo_verde"] = tampo("verde")
    tex["d4d_tampo_cinza"] = tampo("cinza")
    tex["d4d_tampo_rachado"] = tampo("rachado")

    def rede(nome, gasto):
        """A REDE DE CHAPA PERFURADA (o recorte: os furos redondos em quincôncio)."""
        r = rng(nome, gasto)
        m = t.base((70, 74, 72), r, 6)
        for y in range(N):
            for x in range(N):
                if (y % 3 == 1) and ((x + (y // 3) % 2 * 2) % 4 == 1):
                    m[y, x, 3] = 0
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1, 2.5), 0.6)
        return t.fim(m)

    tex["d4d_rede"] = rede

    def pneu_pintado(cor):
        """O PNEU PINTADO do parquinho (a tinta lascada mostrando a borracha preta; o gasto, a tinta quase branca de tanto sol)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            base_cor = c if not gasto else c * 0.3 + np.array((226, 224, 216)) * 0.7
            m = t.base(tuple(base_cor), r, 10)
            t.manchas(m, r, 5, (30, 30, 32), (0.6, 1.4), 0.85)
            for x in range(0, N, 4):
                m[:, x, :3] = m[:, x, :3] * 0.9
            return t.fim(m)
        return gerar

    for nome_cor in ORDEM_DO_PNEU:
        tex["d4d_pneu_" + nome_cor] = pneu_pintado(CORES_DO_PNEU[nome_cor])

    def lixa(nome, gasto):
        """A LIXA do shape (o preto granulado de cima)."""
        r = rng(nome, gasto)
        m = t.base((34, 34, 36), r, 14)
        if gasto:
            t.manchas(m, r, 4, (90, 88, 80), (1, 2.5), 0.5)
        return t.fim(m)

    tex["d4d_lixa"] = lixa

    def shape(cor):
        """O FUNDO DO SHAPE (as listras e os campos de cor, sem marca; o gasto, raspado até a madeira)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c), r, 8)
            m[:, 5:7, :3] = (236, 232, 220)
            m[:, 9:11, :3] = c * 0.5
            if gasto:
                t.manchas(m, r, 6, (190, 160, 110), (1, 3), 0.7)
            return t.fim(m)
        return gerar

    tex["d4d_shape_azul"] = shape((40, 90, 170))
    tex["d4d_shape_vermelho"] = shape((180, 40, 40))
    tex["d4d_shape_amarelo"] = shape((224, 190, 40))
    tex["d4d_shape_preto"] = shape((30, 30, 32))
    tex["d4d_rodinha"] = liso((232, 228, 210), 4, (140, 130, 110))

    def patins(nome, gasto):
        """O PATINS de bota branca (os cadarços em X, o cano)."""
        r = rng(nome, gasto)
        m = t.base((226, 224, 218), r, 5)
        for y in range(2, 12, 2):
            m[y, 6:10, :3] = (180, 40, 60)
        if gasto:
            t.manchas(m, r, 4, (130, 120, 100), (1.5, 3), 0.5)
        return t.fim(m)

    tex["d4d_patins"] = patins

    def capacete(nome, gasto):
        """O CAPACETE fosco (as entradas de ar escuras)."""
        r = rng(nome, gasto)
        m = t.base((56, 130, 170), r, 6)
        for x in (3, 7, 11):
            m[5:11, x:x + 2, :3] = (20, 22, 24)
        if gasto:
            t.riscos(m, r, 6, 40)
        return t.fim(m)

    tex["d4d_capacete"] = capacete

    # ---------------------------------------------------------------------------------------------------- a igreja
    def verniz(rachada=False):
        """A MADEIRA ESCURA ENVERNIZADA do confessionário (os veios, o brilho gasto); a rachada e comida (as rachas e os furos de cupim)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((92, 56, 34), r, 8)
            for y in range(N):
                m[y, :, :3] += 6 * math.sin(y * 1.3)
            if rachada or gasto:
                t.rachaduras(m, r, 4 if rachada else 2, (34, 20, 12))
            if rachada:
                for _ in range(14):
                    y, x = int(r.integers(N)), int(r.integers(N))
                    m[y, x, :3] = (26, 16, 10)
            if gasto:
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    tex["d4d_madeira_verniz"] = verniz()
    tex["d4d_madeira_rachada"] = verniz(True)

    def cortina_de_veludo(cor, rasgada=False):
        """A CORTINA de veludo do confessionário (as pregas verticais; a rasgada, o recorte com o rasgo em diagonal)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c), r, 6)
            for x in range(N):
                m[:, x, :3] = m[:, x, :3] * (0.8 + 0.2 * math.cos(x * 1.6))
            if rasgada:
                for y in range(N):
                    x = int(4 + y * 0.5)
                    m[y, x:x + 3, 3] = 0
                m[N - 4:, 10:, 3] = 0
            if gasto:
                t.manchas(m, r, 4, (120, 110, 100), (1.5, 3), 0.5)
                t.poeira(m, r, 0.15)
            return t.fim(m)
        return gerar

    tex["d4d_cortina_roxa"] = cortina_de_veludo((92, 40, 112))
    tex["d4d_cortina_vinho"] = cortina_de_veludo((120, 44, 52))
    tex["d4d_cortina_rasgada"] = cortina_de_veludo((96, 44, 108), True)

    def trelica(nome, gasto):
        """A TRELIÇA do confessionário (o recorte: as ripas cruzadas em losango)."""
        r = rng(nome, gasto)
        m = t.base((84, 52, 32), r, 6)
        for y in range(N):
            for x in range(N):
                if (x + y) % 4 != 0 and (x - y) % 4 != 0:
                    m[y, x, 3] = 0
        return t.fim(m)

    tex["d4d_trelica"] = trelica

    def confessionario_dentro(nome, gasto):
        """O CONFESSIONÁRIO POR DENTRO (sem a porta: o banco do padre, o fundo escuro, a treliça do lado)."""
        r = rng(nome, gasto)
        m = t.base((40, 26, 18), r, 6)
        m[9:11, 2:14, :3] = (92, 56, 34)
        m[11:N, 3:5, :3] = (80, 48, 30)
        m[11:N, 11:13, :3] = (80, 48, 30)
        m[3:8, 12:15, :3] = (70, 44, 28)
        return t.fim(m)

    tex["d4d_confessionario_dentro"] = confessionario_dentro
    tex["d4d_almofada_vinho"] = liso((118, 42, 50), 8, (90, 80, 70))

    def copinho(cor):
        """O COPINHO DE VELA de vidro (o vermelho e o transparente, sujos da fuligem; a cera derretida por dentro)."""
        c = np.array(cor, float)

        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(tuple(c), r, 8)
            m[:3, :, :3] = (52, 46, 42)
            m[N - 4:, :, :3] = (226, 214, 180)
            if gasto:
                t.manchas(m, r, 4, (40, 36, 32), (1.5, 3), 0.6)
            return t.fim(m)
        return gerar

    tex["d4d_copinho_vermelho"] = copinho((168, 40, 40))
    tex["d4d_copinho_claro"] = copinho((196, 202, 200))

    def toco(nome, gasto):
        """O TOCO DE VELA visto de cima (a cera branca derretida com o pavio queimado no meio, apagado)."""
        r = rng(nome, gasto)
        m = t.base((228, 216, 184), r, 8)
        m[7:9, 7:9, :3] = (24, 22, 20)
        m[0, :, :3] = m[N - 1, :, :3] = m[:, 0, :3] = m[:, N - 1, :3] = (120, 40, 40)
        return t.fim(m)

    tex["d4d_toco"] = toco

    def cera(nome, gasto):
        """A CERA derretida e escorrida (o branco-amarelado em gotas)."""
        r = rng(nome, gasto)
        m = t.base((230, 220, 190), r, 10)
        t.manchas(m, r, 3, (206, 190, 150), (1, 2.5), 0.5)
        if gasto:
            t.manchas(m, r, 3, (80, 70, 60), (1, 2), 0.5)
        return t.fim(m)

    tex["d4d_cera"] = cera

    def fuligem(jeito):
        """A FULIGEM NA PAREDE (o recorte: a mancha preta que subiu das velas, mais escura embaixo; a larga; a com os pingos de cera)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = np.zeros((N, N, 4), float)
            yy, xx = np.mgrid[0:N, 0:N]
            larg = 6.5 if jeito == "larga" else 4.0
            for y in range(N):
                meia = larg * (0.45 + 0.55 * (y / N)) if jeito != "larga" else larg * (0.8 + 0.2 * y / N)
                for x in range(N):
                    d = abs(x - 7.5) / max(0.5, meia)
                    a = (1 - d) * (0.35 + 0.65 * y / N) + (r.random() - 0.5) * 0.25
                    if a > 0.22:
                        k = 20 + 40 * (1 - y / N)
                        m[y, x, :3] = (k, k * 0.95, k * 0.9)
                        m[y, x, 3] = 255
            if jeito == "cera":
                for x0 in (3, 6, 10, 12):
                    for y in range(N - 5, N):
                        m[y, x0, :3] = (226, 214, 180)
                        m[y, x0, 3] = 255
            return t.fim(m)
        return gerar

    tex["d4d_fuligem_alta"] = fuligem("alta")
    tex["d4d_fuligem_larga"] = fuligem("larga")
    tex["d4d_fuligem_cera"] = fuligem("cera")

    # ---------------------------------------------------------------------------------------------------- o carrinho e a lata de conserva
    def grade_amassada(nome, gasto):
        """A GRADE DO CARRINHO AMASSADA (o recorte: os arames tortos, uma malha rompida)."""
        r = rng(nome, gasto)
        m = np.zeros((N, N, 4), float)
        for y in range(N):
            for x in range(N):
                dx = int(round(1.2 * math.sin(y * 0.7)))
                if (x + dx) % 3 == 0 or y % 3 == 0:
                    m[y, x, :3] = (176, 178, 182) if not gasto else (140, 112, 84)
                    m[y, x, 3] = 255
        m[5:9, 6:10, 3] = 0
        return t.fim(m)

    tex["d4d_grade_amassada"] = grade_amassada

    def lata_aberta(nome, gasto):
        """A LATA DE CONSERVA ABERTA vista de cima (a borda em dentes, o fundo escuro com o resto seco)."""
        r = rng(nome, gasto)
        m = t.base((60, 50, 40), r, 10)
        m[0, :, :3] = m[N - 1, :, :3] = m[:, 0, :3] = m[:, N - 1, :3] = (190, 190, 186)
        for x in range(0, N, 2):
            m[1, x, :3] = (170, 170, 166)
        t.manchas(m, r, 2, (110, 70, 40), (2, 4), 0.6)
        return t.fim(m)

    tex["d4d_lata_aberta"] = lata_aberta

    def lata_enferrujada(nome, gasto):
        """A LATA DE CONSERVA ENFERRUJADA, sem o rótulo (os frisos e a ferrugem escorrendo)."""
        r = rng(nome, gasto)
        m = t.base((150, 120, 96), r, 10)
        for y in (3, 12):
            m[y, :, :3] = (96, 70, 50)
        t.manchas(m, r, 7, (120, 62, 30), (1.5, 3.5), 0.7)
        return t.fim(m)

    tex["d4d_lata_enferrujada"] = lata_enferrujada
    return tex


# ======================================================================================================== os auxiliares


_giro_x = decoracao3_3d._giro_x      # (o ângulo, o cy, o cz, o cx = 8)
_giro_z = decoracao3_3d._giro_z      # (o ângulo, o cx, o cy, o cz = 8)
_giro = decoracao3_3d._giro          # (o ângulo, o cx = 8, o cz = 8, o cy = 0): no eixo y
_mover = decoracao3_3d._mover        # (as caixas, o dx, o dy, o dz)


def _rodar(caixas, rot):
    """As caixas (as que ainda não têm giro) com o mesmo giro: a peça inteira inclinada."""
    return [{**c, "rot": c["rot"] or rot} for c in caixas]


def _faixa(lo, hi):
    """O deslocamento (múltiplo de 16) que leva o intervalo [lo, hi] para dentro de 0..16, ou None (atravessa a beira do bloco)."""
    k = math.floor(lo / 16.0 + 1e-9)
    if hi - 16 * k <= 16 + 1e-9:
        return -16 * k
    return None


def _cortes(lo, hi):
    """Os pedaços de [lo, hi] partidos nas beiras dos blocos (os múltiplos de 16)."""
    pontos = [lo]
    k = math.floor(lo / 16.0) + 1
    while 16 * k < hi - 1e-9:
        if 16 * k > lo + 1e-9:
            pontos.append(16 * k)
        k += 1
    pontos.append(hi)
    return list(zip(pontos[:-1], pontos[1:]))


def _partir(g, caixas):
    """A UV FORA DO QUADRO (a lição da 4R): o elemento que passa do bloco (abaixo de 0 ou acima de 16 em y; fora de 0..16 em x e z) é
    partido na beira do bloco, e cada pedaço leva a UV dele trazida para 0..16 (as faces que já têm a UV dada ficam como estão)."""
    novas = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        dentro = all(a[k] >= -1e-9 and b[k] <= 16 + 1e-9 for k in range(3))
        if dentro:
            novas.append(c)
            continue
        for x0, x1 in _cortes(a[0], b[0]):
            for y0, y1 in _cortes(a[1], b[1]):
                for z0, z1 in _cortes(a[2], b[2]):
                    d = (_faixa(x0, x1), _faixa(y0, y1), _faixa(z0, z1))
                    p = {**c, "de": [x0, y0, z0], "ate": [x1, y1, z1], "uvdy": 0}
                    lo = [x0 + d[0], y0 + d[1], z0 + d[2]]
                    hi = [x1 + d[0], y1 + d[1], z1 + d[2]]
                    uvs = dict(c.get("uvs", {}))
                    for f in ("north", "south", "east", "west", "up", "down"):
                        uvs.setdefault(f, g.uv(f, lo, hi))
                    p["uvs"] = uvs
                    novas.append(p)
    return novas


def _todas(g, desenho):
    """O desenho (a função sem argumento) com as caixas partidas na beira do bloco."""
    return lambda: _partir(g, desenho())


def _octogono(g, x0, x1, cy, cz, raio, e, mat, eixo="x"):
    """O ANEL DE OITO PEDAÇOS (a arte comum do pneu: os quatro retos e os quatro girados 45 graus), com o eixo em x (de x0 a x1), o meio em
    (cy, cz) e a banda de espessura e; sem o cubo (o pneu do parquinho não tem a roda)."""
    B = g.B
    a = raio * math.tan(math.radians(22.5))
    flanco = {"east": mat, "west": mat}
    c = [B((x0, cy + raio - e, cz - a), (x1, cy + raio, cz + a), mat, flanco),
         B((x0, cy - raio, cz - a), (x1, cy - raio + e, cz + a), mat, flanco),
         B((x0, cy - a, cz - raio), (x1, cy + a, cz - raio + e), mat, flanco),
         B((x0, cy - a, cz + raio - e), (x1, cy + a, cz + raio), mat, flanco)]
    for angulo in (45, -45):
        giro = {"origin": [x0, cy, cz], "axis": "x", "angle": angulo}
        c += [B((x0, cy + raio - e, cz - a), (x1, cy + raio, cz + a), mat, flanco, rot=giro),
              B((x0, cy - raio, cz - a), (x1, cy - raio + e, cz + a), mat, flanco, rot=giro)]
    return c


def _anel_deitado(g, cx, cz, raio, e, altura, mat, y0=0.0):
    """O ANEL DE OITO PEDAÇOS DEITADO (o pneu solto de hoje, no chão), o meio em (cx, cz)."""
    B = g.B
    a = raio * math.tan(math.radians(22.5))
    c = [B((cx - a, y0, cz - raio), (cx + a, y0 + altura, cz - raio + e), mat),
         B((cx - a, y0, cz + raio - e), (cx + a, y0 + altura, cz + raio), mat),
         B((cx - raio, y0, cz - a), (cx - raio + e, y0 + altura, cz + a), mat),
         B((cx + raio - e, y0, cz - a), (cx + raio, y0 + altura, cz + a), mat)]
    for angulo in (45, -45):
        giro = {"origin": [cx, y0, cz], "axis": "y", "angle": angulo}
        c += [B((cx - a, y0, cz - raio), (cx + a, y0 + altura, cz - raio + e), mat, rot=giro),
              B((cx - a, y0, cz + raio - e), (cx + a, y0 + altura, cz + raio), mat, rot=giro)]
    return c


# ======================================================================================================== o comércio (§3.12)


def _gancho(g, x, y=4.5, z=12.6):
    """Um GANCHO EM S vazio (o aço escuro): a haste, a volta de cima por cima da barra (y 8 a 9, z 14 a 15) e a volta de baixo com a ponta."""
    B = g.B
    k = "ferro_escuro"
    return [B((x, y, z + 0.8), (x + 0.7, 9.2, z + 1.5), k), B((x, 9.2, z + 0.8), (x + 0.7, 9.8, 15.0), k),
            B((x, y, z), (x + 0.7, y + 0.6, z + 0.8), k), B((x, y + 0.6, z), (x + 0.7, y + 1.8, z + 0.5), k)]


def _trilho(g, jeito="tres"):
    """O TRILHO DE GANCHOS do açougue (CO 9), na parede, no bloco de cima do piso: a barra de inox a 24 px do chão (y 8 a 9 do bloco) presa nas
    duas mãos-francesas encostadas na parede (z 16); os ganchos em S vazios, sem carne. A barra solta de uma ponta pende presa na
    mão-francesa da direita (o giro em z, a ponta da esquerda embaixo), com os ganchos escorregados para a ponta baixa."""
    B = g.B
    i = "d33_inox"
    maos = [B((1, 6.5, 14), (2.5, 9.5, 16), i), B((13.5, 6.5, 14), (15, 9.5, 16), i)]
    barra = [B((0.5, 8, 14), (15.5, 9, 15), i)]
    if jeito == "solta":
        giro = {"origin": [14.25, 8.5, 14.5], "axis": "z", "angle": 22.5}
        c = maos + _rodar(barra, giro)
        # os ganchos pendem no prumo da barra inclinada (o y dela em cada x), escorregados para a ponta baixa
        for x in (2.0, 3.0, 4.0):
            yb = 8.5 - (14.25 - x) * math.tan(math.radians(22.5))
            c += [B((x, yb - 3.0, 13.8), (x + 0.7, yb + 0.6, 14.5), "ferro_escuro"),
                  B((x, yb - 3.0, 13.0), (x + 0.7, yb - 2.4, 13.8), "ferro_escuro"),
                  B((x, yb - 2.4, 13.0), (x + 0.7, yb - 1.4, 13.5), "ferro_escuro")]
        return c
    c = maos + barra
    xs = {"tres": (3.5, 7.5, 11.5), "cinco": (2.6, 5.0, 7.4, 9.8, 12.2), "faltando": (4.0, 11.0), "ferrugem": (3.0, 6.2, 9.4, 12.6),
          "vazia": ()}[jeito]
    for x in xs:
        c += _gancho(g, x)
    if jeito == "ferrugem":
        c += [B((0.5, 0, 15.9), (15.5, 8, 16), "d4d_ferrugem_escorrida", sem=("south", "east", "west", "up", "down"))]
    return c


def _ganchos_no_chao(g):
    """Os GANCHOS CAÍDOS NO CHÃO (a variante do chão do trilho: o bloco do piso, debaixo da barra vazia)."""
    B = g.B
    c = []
    for x, z, ang in ((3, 9, 22.5), (7, 11.5, -45), (10, 8.5, 45), (12.5, 12, 0)):
        c += _rodar([B((x, 0, z), (x + 1.0, 0.6, z + 4.6), "ferro_escuro"), B((x - 0.8, 0, z), (x, 0.6, z + 1.0), "ferro_escuro"),
                     B((x + 1.0, 0, z + 3.6), (x + 1.8, 0.6, z + 4.6), "ferro_escuro")], _giro(ang, x + 0.5, z + 2.3))
    return c


def variantes_do_trilho(g):
    """1 cinco ganchos; 2 faltando; 3 solta de uma ponta; 4 a ferrugem escorrida; 5 os ganchos no chão; 6 a barra vazia."""
    return [lambda: _trilho(g, "cinco"), lambda: _trilho(g, "faltando"), lambda: _trilho(g, "solta"), lambda: _trilho(g, "ferrugem"),
            lambda: _ganchos_no_chao(g), lambda: _trilho(g, "vazia")]


def _cesto(g, y, caido=False):
    """Um CESTO DE VIME inclinado para o freguês (o giro em x: a frente mais baixa), vazio (o farelo no fundo); o caído, de boca para baixo
    no chão da frente."""
    B = g.B
    if caido:
        return _rodar([B((3, 0, 1), (13, 3, 7), "vime", {"down": "d4d_cesto_dentro"})], _giro(22.5, 8, 4))
    return [B((1.5, y, 9), (14.5, y + 3, 15), "vime", {"up": "d4d_cesto_dentro"}, rot=_giro_x(-22.5, y, 15))]


def _expositor(g, jeito="cheio"):
    """O EXPOSITOR DE PÃES (CO 11): a estante de madeira encostada (as laterais, o fundo e a base) com três cestos de vime inclinados,
    vazios, e a chapa de acrílico encardida em cima."""
    B = g.B
    m = "madeira_clara"
    c = [B((0.5, 0, 8), (1.5, 16, 16), m), B((14.5, 0, 8), (15.5, 16, 16), m), B((1.5, 0, 15), (14.5, 16, 16), m),
         B((1.5, 0, 8), (14.5, 1, 15), m), B((1.5, 15.4, 8.5), (14.5, 16, 15), "d4d_acrilico")]
    alturas = {"cheio": (2.8, 7, 11.2), "faltando": (2.8, 11.2), "caido": (2.8, 11.2)}[jeito]
    for y in alturas:
        c += _cesto(g, y)
    if jeito == "caido":
        c += _cesto(g, 0, True)
    return c


def _montantes(g, z0=1.5, z1=15.5, y1=26.0):
    """Os quatro montantes, o quadro de cima e as rodinhas do carrinho de assadeiras (o alumínio)."""
    B = g.B
    a = "d4d_aluminio"
    c = []
    for x in (1, 14):
        for z in (z0, z1 - 1):
            c.append(B((x, 1.5, z), (x + 1, y1, z + 1), a))
            c.append(B((x - 0.2, 0, z - 0.2), (x + 1.2, 1.5, z + 1.2), "borracha"))
    c += [B((1, y1 - 1, z0), (15, y1, z0 + 1), a), B((1, y1 - 1, z1 - 1), (15, y1, z1), a), B((1, 1.5, z0), (15, 2.5, z0 + 1), a),
          B((1, 1.5, z1 - 1), (15, 2.5, z1), a)]
    return c


def _carrinho_de_assadeiras(g, quantas=7, bandejas=False):
    """O CARRINHO DE ASSADEIRAS (CO 12): a estante alta de rodinhas (os quatro montantes, os trilhos de cada lado a cada 3 px), com as
    assadeiras escuras enfiadas nos trilhos (uma meio para fora); o porta-bandejas do refeitório tem as prateleiras de grade e as BANDEJAS
    DO BANDEJÃO empilhadas (o desenho da 4S)."""
    B = g.B
    a = "d4d_aluminio"
    c = _montantes(g)
    if bandejas:
        for k, y in enumerate((4.5, 10.5, 16.5, 22.5)):
            c.append(B((2, y, 1.5), (14, y + 0.5, 15.5), "grade"))
            pilha = 3 if k < quantas else 0
            for n in range(pilha):
                c += decoracao3_4s._bandeja(g, 3.5 + (n % 2) * 0.4, 1.5 + n * 0.3, y + 0.5 + n * 0.7)
        return c
    ys = [3.5 + 3 * k for k in range(8)]
    for y in ys:
        c += [B((2, y, 1.5), (2.6, y + 0.4, 15.5), a), B((13.4, y, 1.5), (14, y + 0.4, 15.5), a)]
    for k, y in enumerate(ys[:quantas]):
        z0 = 0.5 if k == 3 and quantas >= 6 else 2.5
        c.append(B((2.6, y + 0.4, z0), (13.4, y + 0.9, z0 + 12), "d33_assadeira"))
    return c


def _assadeiras_em_leque(g, bandejas=False):
    """O CARRINHO TOMBADO DE FRENTE (deitado, avançando na célula da frente) com as assadeiras (ou as bandejas) escorregadas em leque no chão."""
    B = g.B
    a = "d4d_aluminio"
    c = []
    for x in (1, 14):
        for y in (0, 13):
            c.append(B((x, y, -9.5), (x + 1, y + 1, 15.5), a))
    for z in (-9.5, 14.5):
        c += [B((1, 0, z), (15, 1, z + 1), a), B((1, 13, z), (15, 14, z + 1), a)]
    for z in range(-6, 14, 4):
        c += [B((1, 1, z), (2.6, 13, z + 0.4), a), B((13.4, 1, z), (15, 13, z + 0.4), a)]
    leque = ((3, -12, -45), (5, -8, -22.5), (7, -4, 0), (9, 0, 22.5)) if not bandejas else ((3, -12, -45), (6, -7, -22.5), (8, -2, 22.5))
    for x, z, ang in leque:
        if bandejas:
            c += decoracao3_4s._bandeja(g, x, z, 0.0, _giro(ang, x + 4.5, z + 6.5))
        else:
            c.append(B((x, 0, z), (x + 11, 0.5, z + 9), "d33_assadeira", rot=_giro(ang, x + 5.5, z + 4.5)))
    return c


def _adernado(g):
    """O CARRINHO ADERNADO SEM UMA RODA (a da frente da esquerda): a estante inteira inclinada para a frente (o giro em x), apoiada na beira
    da frente, as rodas de trás no ar; as assadeiras pela metade."""
    giro = _giro_x(-22.5, 0, 1.3)
    c = [x for x in _carrinho_de_assadeiras(g, 4)]
    c = [x for x in c if not (x["mat"] == "borracha" and x["de"][0] < 4 and x["de"][2] < 4)]
    return _rodar(c, giro)


def variantes_do_carrinho_de_assadeiras(g):
    """1 pela metade; 2 vazio; 3 tombado com as assadeiras em leque; 4 adernado; 5 cheio de bandejas; 6 as bandejas pela metade; 7 tombado
    com as bandejas."""
    return [_todas(g, lambda: _carrinho_de_assadeiras(g, 3)), _todas(g, lambda: _carrinho_de_assadeiras(g, 0)),
            _todas(g, lambda: _assadeiras_em_leque(g)), _todas(g, lambda: _adernado(g)),
            _todas(g, lambda: _carrinho_de_assadeiras(g, 4, True)), _todas(g, lambda: _carrinho_de_assadeiras(g, 2, True)),
            _todas(g, lambda: _assadeiras_em_leque(g, True))]


def _lata(g, x, y, z, cor, aberta=None, alca=True):
    """A LATA DE 18 LITROS (6 x 7 x 6, o octógono de duas caixas): a folha com o rótulo e o escorrido da cor; a tampa com o anel; a alça de
    arame deitada; aberta, a crosta seca na boca."""
    B = g.B
    corpo = "d4d_lata_" + cor
    topo = "d4d_lata_tampa" if aberta is None else "d4d_crosta_" + aberta
    seis, quatro = [5, 9, 11, 16], [6, 9, 10, 16]
    c = [B((x, y, z + 1), (x + 6, y + 7, z + 5), corpo, {"up": topo, "down": "lata"},
           uvs={"north": seis, "south": seis, "east": quatro, "west": quatro}),
         B((x + 1, y, z), (x + 5, y + 7, z + 6), corpo, {"up": topo, "down": "lata"},
           uvs={"north": quatro, "south": quatro, "east": seis, "west": seis})]
    if alca and aberta is None:
        c.append(B((x + 0.5, y + 7, z + 2.8), (x + 5.5, y + 7.3, z + 3.2), "cromado"))
    return c


def _latas(g, jeito):
    """As LATAS DE TINTA (CO 15): a pilha de 2 fechadas; três de cores diferentes; a aberta com a crosta e o pincel duro espetado; tombada
    com a mancha seca no chão (a crosta chata, nada líquido); a vazia amassada."""
    B = g.B
    if jeito in ("pilha_azul", "pilha_vermelha"):
        cor = "azul" if jeito == "pilha_azul" else "vermelha"
        return _lata(g, 5, 0, 5, cor, alca=False) + _lata(g, 5.4, 7, 4.6, "branca" if cor == "azul" else "cinza")
    if jeito == "tres":
        return _lata(g, 1, 0, 2, "verde") + _lata(g, 8.5, 0, 3, "amarela") + _lata(g, 4.5, 0, 9, "branca")
    if jeito in ("aberta_cinza", "aberta_amarela"):
        cor = "cinza" if jeito == "aberta_cinza" else "amarela"
        x, z = (5, 5) if cor == "cinza" else (3, 6)
        return (_lata(g, x, 0, z, cor, aberta=cor)
                + [B((x + 2.5, 3.5, z + 2.5), (x + 3.5, 12, z + 3.5), "madeira_clara", rot=_giro_z(22.5, x + 3, 6.5, z + 3)),
                   B((x + 2, 5.5, z + 2.2), (x + 4, 7.4, z + 3.8), "d4d_cerdas", rot=_giro_z(22.5, x + 3, 6.5, z + 3)),
                   B((10.5, 0, 9), (15.5, 0.5, 14), "d4d_lata_tampa", rot=_giro(22.5, 13, 11.5))])
    if jeito in ("tombada_azul", "tombada_verde"):
        cor = "azul" if jeito == "tombada_azul" else "verde"
        return [B((2, 0, 5), (9, 6, 11), "d4d_lata_" + cor, {"east": "d4d_crosta_" + cor, "west": "d4d_lata_tampa"}),
                B((3, 6, 7.5), (8, 6.3, 8.5), "cromado"),
                B((9, 0, 2), (16, 0.35, 15), "d4d_mancha_" + cor, sem=("north", "south", "east", "west", "down"))]
    # a vazia amassada e a tampa torta ao lado
    return [B((4, 0, 4), (11, 3.5, 10), "d4d_lata_amassada", {"up": "d4d_lata_aberta"}, rot=_giro(22.5, 7.5, 7)),
            B((11, 0, 10), (15, 0.5, 14), "d4d_lata_tampa", rot=_giro(-22.5, 13, 12))]


def variantes_das_latas(g):
    """1 a pilha vermelha; 2 três; 3 a aberta cinza; 4 a aberta amarela; 5 a tombada azul; 6 a tombada verde; 7 a vazia amassada."""
    return [lambda j=j: _latas(g, j) for j in ("pilha_vermelha", "tres", "aberta_cinza", "aberta_amarela", "tombada_azul", "tombada_verde",
                                               "amassada")]


def _panela(g, x, z, y=5.0, alta=4.0):
    B = g.B
    return [B((x, y, z), (x + 5, y + alta, z + 5), "d4d_aluminio", {"up": "d4d_panela_dentro"}),
            B((x - 1, y + alta - 1.2, z + 2), (x, y + alta - 0.6, z + 3), "plastico_preto")]


def _bancada(g, jeito="panelas"):
    """A BANCADA DE INOX (CO 19): o tampo com o espelho de trás, os quatro pés quadrados, a prateleira de baixo a 5 px com as panelas de
    alumínio amassadas e a frigideira; vazia; com a tábua de corte e o escorredor em cima; a prateleira de baixo caída torta (um canto no
    chão); uma panela tombada no chão."""
    B = g.B
    i = "d33_inox"
    c = [B((0.5, 13, 2), (15.5, 14, 16), i), B((0.5, 14, 15), (15.5, 16, 16), i)]
    for x in (1, 14):
        for z in (2.5, 14.5):
            c.append(B((x, 0, z), (x + 1, 13, z + 1), i))
    if jeito == "caida":
        c.append(B((1, 5.36, 2.5), (15, 5.96, 15.5), i, rot=_giro_z(22.5, 15, 5.36, 9)))
        return c + [B((3, 0, 4), (8, 4, 9), "d4d_aluminio", {"up": "d4d_panela_dentro"})]
    c.append(B((2, 5, 2.5), (14, 5.6, 15.5), i))
    if jeito == "panelas":
        c += _panela(g, 2.5, 4) + _panela(g, 3, 4.5, 9, 2.5) + [B((8.5, 5.6, 6), (13.5, 6.4, 11), "ferro_escuro"),
                                                                B((13.5, 5.8, 8), (15, 6.2, 9), "ferro_escuro")]
    if jeito == "tabua":
        c += [B((2, 14, 4), (8, 14.6, 11), "madeira_clara", rot=_giro(22.5, 5, 7.5)), B((9.5, 14, 5), (14.5, 16, 10), "grade")]
    if jeito == "panela_no_chao":
        c += _panela(g, 8, 6) + [B((2.5, 0, 0.5), (7.5, 5, 5.5), "d4d_aluminio", {"west": "d4d_panela_dentro"}, rot=_giro(22.5, 5, 3))]
    return c


def variantes_da_bancada(g):
    """1 vazia; 2 a tábua e o escorredor; 3 a prateleira caída; 4 a panela no chão."""
    return [lambda j=j: _bancada(g, j) for j in ("vazia", "tabua", "caida", "panela_no_chao")]


def _coifa(g, jeito="inteira"):
    """A COIFA de inox (CO 20), PENDURADA NO TETO (a base 1: no bloco debaixo do teto, o modelo desce 4 px no de baixo, a boca a ~28 px do
    chão, em cima do fogão industrial): a caixa em trapézio encostada na parede de trás (z 16), o duto até o teto (y 16), os filtros de
    grelha na boca (de baixo) e a fuligem velha; torta, um lado despencado (presa pelo duto); sem os filtros; a gordura escorrida."""
    B = g.B
    frente = "d4d_coifa_gordura" if jeito == "gordura" else "d4d_coifa"
    boca = "d4d_coifa_sem_filtro" if jeito == "sem_filtro" else "d4d_filtro"
    caixa = [B((1, -4, 6), (15, 2, 16), "d4d_coifa", {"north": frente, "down": boca}), B((3, 2, 9), (13, 6, 16), "d4d_coifa", {"north": frente})]
    duto = [B((5.5, 4, 11), (10.5, 16, 16), "d4d_coifa")]
    if jeito == "torta":
        return duto + _rodar(caixa, _giro_z(22.5, 13, 6, 12))
    return caixa + duto


def _coifa_caida(g, jeito="inteira"):
    """A COIFA CAÍDA NO CHÃO ao lado do fogão (o tombado: de lado, a boca para a frente, o duto arrancado); a de cada variante com a frente
    dela (sem os filtros, a gordura escorrida)."""
    B = g.B
    boca = "d4d_coifa_sem_filtro" if jeito == "sem_filtro" else "d4d_filtro"
    lado = "d4d_coifa_gordura" if jeito == "gordura" else "d4d_coifa"
    return [B((1, 0, 3), (15, 7, 13), "d4d_coifa", {"north": boca, "up": lado}, rot=_giro(22.5)), B((4, 0, 13), (9, 4, 16), "d4d_coifa")]


def variantes_da_coifa(g):
    """1 torta; 2 sem os filtros; 3 a gordura escorrida."""
    return [_todas(g, lambda j=j: _coifa(g, j)) for j in ("torta", "sem_filtro", "gordura")]


def _moenda(g, cor="verde", motor=True, feixe=False, bagaco=False, manual=False):
    """A GARAPEIRA (LA 24): o cavalete de ferro fundido com as bochechas e os três rolos, o volante grande no lado (Ø 14) com a manivela, a
    bica seca, a caixa do motor no pé; o feixe de cana seca encostado; o bagaço espalhado em volta. Seca. A manual não tem o motor (a
    manivela maior)."""
    B = g.B
    f = "d4d_ferro_" + cor
    c = [B((2, 0, 3), (14, 2, 13), f), B((4, 2, 4), (5, 15, 12), f), B((11, 2, 4), (12, 15, 12), f), B((4, 15, 5), (12, 16.5, 11), f),
         B((5, 10, 5), (11, 13, 8), "d4d_rolo"), B((5, 10, 8.5), (11, 13, 11.5), "d4d_rolo"), B((5, 6, 6.5), (11, 9, 9.5), "d4d_rolo"),
         B((7, 6.5, 1), (9, 7.5, 6.8), f, rot=_giro_x(-22.5, 7, 6.8))]
    c += _octogono(g, 12, 13.2, 11.5, 8, 6.5, 1.6, f)
    c += [B((12.3, 11.2, 1.5), (12.9, 11.8, 14.5), f), B((12.3, 5.0, 7.7), (12.9, 18.0, 8.3), f)]
    c += [B((11.5, 10.9, 7.4), (13.7, 12.1, 8.6), "cromado"), B((13.2, 15.5, 7.6), (14.4, 16.5, 8.4), f),
          B((14.4, 15.5 if not manual else 14.5, 7.6), (15.6, 19.5 if not manual else 20, 8.6), "madeira_escura")]
    if motor:
        c += [B((0.5, 0, 9), (4, 5, 14), "d4d_motor_cinza"), B((1.5, 5, 10), (3, 6, 13), "d4d_motor_cinza")]
    if feixe:
        for k, (x, z) in enumerate(((0.6, 1.2), (1.6, 1.0), (1.1, 2.1), (2.1, 2.2))):
            c.append(B((x, 0, z), (x + 0.9, 19, z + 0.9), "d4d_cana", rot=_giro_z(-22.5, x + 0.9, 0, z + 0.45)))
        c.append(B((0.6, 6, 0.8), (3.2, 7, 3.3), "d3f_barbante", rot=_giro_z(-22.5, 1.9, 0, 2)))
    if bagaco:
        for x, z, ang in ((0.5, 0.5, 22.5), (12, 13, -45), (13, 1, 0), (1, 13.5, 45)):
            c.append(B((x, 0, z), (x + 3, 0.6, z + 2), "d4d_bagaco", rot=_giro(ang, x + 1.5, z + 1)))
    return c


def _moenda_tombada(g):
    """A GARAPEIRA TOMBADA (deitada de lado) com o VOLANTE SOLTO encostado nela."""
    B = g.B
    f = "d4d_ferro_verde"
    c = [B((1, 0, 3), (15, 4, 13), f), B((3, 4, 5), (13, 9, 11), f), B((4, 4.5, 4.5), (12, 8.5, 6.5), "d4d_rolo"),
         B((4, 4.5, 9.5), (12, 8.5, 11.5), "d4d_rolo")]
    c += _octogono(g, 14, 15.2, 7, 8, 6.5, 1.6, f)
    return c + [B((0.5, 0, 14), (3.5, 0.6, 15.5), "d4d_bagaco")]


def variantes_da_moenda(g):
    """1 a vermelha sem o motor; 2 tombada; 3 a manual vermelha; 4 a verde com o bagaço; 5 a vermelha com o feixe; 6 a manual verde com o
    bagaço."""
    return [_todas(g, lambda: _moenda(g, "vermelho", motor=False)), _todas(g, lambda: _moenda_tombada(g)),
            _todas(g, lambda: _moenda(g, "vermelho", motor=False, manual=True)), _todas(g, lambda: _moenda(g, "verde", bagaco=True)),
            _todas(g, lambda: _moenda(g, "vermelho", feixe=True)), _todas(g, lambda: _moenda(g, "verde", motor=False, bagaco=True, manual=True))]


def _balcao_novo(g, jeito):
    """O BALCÃO com a CHOPEIRA (a coluna cromada, as duas torneiras de alça preta, a bandeja de grelha; seca) ou a MÁQUINA DE CAFÉ (a caixa
    de inox com os dois grupos, as xícaras brancas em cima; apagada): o 5º ao 8º desenho do balcão (CO 21)."""
    B = g.B
    c = g.balcao()
    if jeito in ("chopeira", "chopeira_sem"):
        c += [B((5, 14, 5.5), (11, 14.5, 8.5), "grade"), B((7, 14, 9), (9, 19, 11), "cromado"), B((6.5, 19, 8.5), (9.5, 19.6, 11.5), "cromado"),
              B((6.3, 17, 8.2), (6.9, 17.6, 9.2), "cromado"), B((6.3, 17.6, 8.4), (6.9, 20, 9.0), "plastico_preto")]
        if jeito == "chopeira":
            c += [B((9.1, 17, 8.2), (9.7, 17.6, 9.2), "cromado"), B((9.1, 17.6, 8.4), (9.7, 20, 9.0), "plastico_preto")]
        else:
            c.append(B((9, 17, 9.4), (9.4, 17.4, 9.8), "ferro_escuro"))
        return c
    # (a passada de juiz de 13/11/2026: a caixa de inox sozinha lia como um micro-ondas; os porta-filtros com os cabos pretos e a bandeja de
    # grelha embaixo dos grupos dizem máquina de café)
    c += [B((4, 14, 8.5), (12, 18.5, 13.5), "d33_inox", {"north": "d4d_cafeteira"}), B((5, 15.6, 7.7), (7, 17, 8.5), "cromado"),
          B((9, 15.6, 7.7), (11, 17, 8.5), "cromado"), B((4.5, 14, 6.5), (11.5, 14.4, 8.5), "grade")]
    if jeito == "cafe":
        for x0 in (5, 9):
            c += [B((x0 + 0.3, 15, 7.2), (x0 + 1.7, 15.6, 8.5), "cromado"), B((x0 + 0.6, 15.1, 4.6), (x0 + 1.4, 15.5, 7.2), "plastico_preto")]
        for x in (5, 7.4, 9.8):
            c.append(B((x, 18.5, 10), (x + 1.6, 20, 11.6), "louca", {"up": "d4d_xicara_dentro"}))
    else:
        c += [B((9, 14, 4), (12, 14.8, 6), "cromado"), B((12, 14.2, 4.6), (14.5, 14.7, 5.4), "plastico_preto")]
    return c


def _roupas(g, jeito):
    """As ROUPAS NO CHÃO (CO 18): só os cabides (a loja varrida); o monte com os cabides; uma blusa aberta; o monte alto encostado (no
    guarda-roupa aberto, atrás); os cabides e a blusa. Os cabides: o de plástico preto e o de arame."""
    B = g.B

    def cabide(x, z, ang, mat="plastico_branco"):
        # deitado no chão: a barra de baixo, os ombros em degraus de 1 até o meio (o triângulo de 6 por 3, a proporção do cabide de
        # verdade) e o gancho em cima, virado; de plástico claro ou de arame (a passada de juiz de 13/11/2026: o T de antes e o triângulo
        # achatado de 1,5, pretos, liam como pistolas no chão)
        e = [B((x, 0, z), (x + 6, 0.4, z + 0.5), mat)]
        for k in range(3):
            e.append(B((x + k, 0, z - (k + 1)), (x + k + 1, 0.4, z - k), mat))
            e.append(B((x + 5 - k, 0, z - (k + 1)), (x + 6 - k, 0.4, z - k), mat))
        e += [B((x + 2.75, 0, z - 4.2), (x + 3.25, 0.4, z - 3), mat), B((x + 3.25, 0, z - 4.7), (x + 4.3, 0.4, z - 4.2), mat),
              B((x + 3.8, 0, z - 4.2), (x + 4.3, 0.4, z - 3.7), mat)]
        return _rodar(e, _giro(ang, x + 3, z - 2))
    if jeito == "cabides":
        return cabide(2, 6, 22.5) + cabide(8.5, 8, -45, "cromado") + cabide(2.5, 13.5, 0, "plastico_azul") + cabide(9, 15, 45, "cromado")
    if jeito in ("monte_quente", "monte_frio"):
        roupa = "d4d_roupa_quente" if jeito == "monte_quente" else "d4d_roupa_fria"
        return ([B((3, 0, 4), (11, 1.4, 11), roupa), B((4.5, 1.4, 5), (10, 2.4, 9.5), roupa, rot=_giro(22.5, 7, 7))]
                + cabide(9, 15, -22.5) + cabide(1, 5, 45, "cromado"))
    if jeito == "blusa":
        b = "d4d_blusa_azul"
        return _rodar([B((4, 0, 4), (12, 0.4, 12), b), B((1, 0, 4), (4, 0.4, 7), b), B((12, 0, 4), (15, 0.4, 7), b)], _giro(22.5))
    if jeito == "alto":
        r = "d4d_roupa_quente"
        return [B((1.5, 0, 9), (14.5, 2, 16), r), B((3, 2, 11), (13, 3.5, 16), "d4d_roupa_fria"), B((5, 0, 6), (11, 0.8, 9), r)] + cabide(2, 5, 22.5)
    b = "d4d_blusa_vermelha"
    return (_rodar([B((6, 0, 6), (13, 0.4, 13), b), B((3.5, 0, 6), (6, 0.4, 9), b), B((13, 0, 6), (15.5, 0.4, 9), b)], _giro(-22.5, 9.5, 9.5))
            + cabide(1, 5, 0) + cabide(2, 13, -45, "cromado"))


def variantes_das_roupas(g):
    """1 o monte quente; 2 a blusa; 3 o monte frio; 4 o alto encostado; 5 os cabides e a blusa."""
    return [lambda j=j: _roupas(g, j) for j in ("monte_quente", "blusa", "monte_frio", "alto", "cabides_e_blusa")]


# ======================================================================================================== o escritório e o banco (§3.13)


def _persiana(g, cor="bege", jeito="baixada"):
    """A PERSIANA de alumínio (CO 24), na janela, como a cortina (o bloco do piso e o de cima: de 2 a 32 px): o trilho de cima encostado no
    alto da janela (y 30,5 a 32: preso na verga), as lâminas (o recorte), a régua de baixo e as duas cordinhas; a meia altura, o bolo das
    lâminas recolhidas no meio; torta (uma cordinha partida: a metade de baixo pendurada em diagonal, no plano da janela); caída (o trilho
    solto de uma ponta, preso pela outra, e o pé amassado no chão)."""
    B = g.B
    lam = "d4d_laminas_" + cor
    plano = ("east", "west", "up", "down")
    trilho = B((0, 30.5, 13.8), (16, 32, 15.6), "d4d_trilho")
    if jeito == "caida":
        giro = _giro_z(22.5, 16, 32, 14.7)
        pendurado = [trilho, B((0.3, 12, 14.4), (15.7, 30.5, 14.6), lam, sem=plano), B((0.3, 11, 14), (15.7, 12, 15), "d4d_trilho")]
        return _rodar(pendurado, giro) + [B((1, 0, 9), (12, 1.6, 15), "d4d_laminas_bolo", rot=_giro(22.5, 6.5, 12)),
                                         B((2, 0, 13.5), (11, 0.5, 15), "d4d_trilho", rot=_giro(22.5, 6.5, 12))]
    c = [trilho, B((3, 3, 14.2), (3.3, 30.5, 14.3), "plastico_branco")]
    if jeito == "baixada":
        c += [B((0.3, 2, 14.4), (15.7, 30.5, 14.6), lam, sem=plano), B((0.3, 2, 14), (15.7, 3, 15), "d4d_trilho"),
              B((12.7, 3, 14.2), (13, 30.5, 14.3), "plastico_branco")]
    elif jeito == "meia":
        c += [B((0.3, 17.5, 14.4), (15.7, 30.5, 14.6), lam, sem=plano), B((0.3, 15.5, 13.8), (15.7, 17.5, 15), "d4d_laminas_bolo"),
              B((12.7, 6, 14.2), (13, 30.5, 14.3), "plastico_branco")]
    else:
        # torta: a metade de cima reta, a de baixo pendurada pela cordinha que ficou (a da esquerda), em diagonal no plano da janela
        c += [B((0.3, 17, 14.4), (15.7, 30.5, 14.6), lam, sem=plano)]
        baixo = [B((1.5, 6, 14.4), (13.5, 17, 14.6), lam, sem=plano), B((1.5, 5, 14), (13.5, 6, 15), "d4d_trilho")]
        c += _rodar(baixo, _giro_z(-22.5, 1.5, 17, 14.5))
    return c


def variantes_da_persiana(g):
    """1 branca a meia altura; 2 cinza torta; 3 bege caída; 4 branca baixada; 5 cinza a meia altura."""
    return [_todas(g, lambda c=c, j=j: _persiana(g, c, j)) for c, j in (("branca", "meia"), ("cinza", "torta"), ("bege", "caida"),
                                                                          ("branca", "baixada"), ("cinza", "meia"))]


def _caixa_de_arquivo(g, x, y, cor, z0=10.0, rot=None):
    B = g.B
    lado = {"azul": "d4d_polionda_azul", "amarela": "d4d_polionda_amarela", "parda": "d4d_papelao_mofado"}[cor]
    frente = {"azul": "d4d_arquivo_azul_frente", "amarela": "d4d_arquivo_amarelo_frente", "parda": "d4d_arquivo_pardo_frente"}[cor]
    return [B((x, y, z0), (x + 7.8, y + 3.9, z0 + 6), lado, {"north": frente}, rot=rot)]


def _caixas_de_arquivo(g, jeito="azul"):
    """As CAIXAS DE ARQUIVO (CO 27): a pilha de 6 caixas-arquivo encostada (2 de largo, 3 de alto), de polionda azul ou amarela ou de
    papelão pardo mofado, a etiqueta com o ano escrito à mão e a alça vazada; a desabada (3 de pé, 2 no chão, uma aberta com as pastas e
    as folhas saindo); a mista."""
    c = []
    if jeito == "desabada":
        for x, y in ((0.2, 0), (8.1, 0), (0.6, 4)):
            c += _caixa_de_arquivo(g, x, y, "azul")
        B = g.B
        c += _caixa_de_arquivo(g, 1, 0, "azul", 2, _giro(22.5, 5, 5))
        c += [B((9, 0, 2), (15, 4, 9), "d4d_polionda_azul", {"up": "d4d_caixa_aberta"}, rot=_giro(-22.5, 12, 5.5)),
              B((8, 0, 0.5), (13, 0.6, 5), "d4d_pastas", rot=_giro(45, 10.5, 2.75))]
        return c
    # a F3 da rota nova (28/11/2026, a revisão): as duas de cima encostadas de costas em x 8,1, sem os 0,2 px sobrepostos (as frentes piscavam)
    for k, (x, y) in enumerate(((0.2, 0), (8.1, 0), (0.2, 4), (8.1, 4), (0.3, 8), (8.1, 8))):
        cor = jeito if jeito != "mista" else ("azul" if k % 3 != 1 else "amarela")
        c += _caixa_de_arquivo(g, x, y, cor)
    return c


def variantes_das_caixas(g):
    """1 a amarela; 2 a parda mofada; 3 a desabada; 4 a mista."""
    return [lambda j=j: _caixas_de_arquivo(g, j) for j in ("amarela", "parda", "desabada", "mista")]


def _cofre(g, jeito="fechado", cor="verde"):
    """O COFRE PEQUENO de aço (CO 28): o corpo de 10 x 13 x 10 nos pés, a porta com o dial de anel serrilhado e a manopla; arrombado, a porta
    aberta a 90 graus para a célula da frente (o lado de dentro dela e o cofre por dentro vazios, o furo da broca); a porta arrancada no chão
    da frente; virado de costas (arrastado, a porta para cima); o dial arrancado (o buraco e os riscos); fechado e intacto. Pesado: não
    tomba."""
    B = g.B
    corpo = "d4d_cofre_" + cor
    porta = "d4d_cofre_porta_" + cor
    if jeito == "virado":
        return [B((3, 0, 2), (13, 10, 15), corpo, {"up": porta}), B((3.2, 10, 2.2), (12.8, 10.6, 14.8), corpo, {"up": porta})]
    pes = [B((x, 0, z), (x + 1.5, 1, z + 1.5), "ferro_escuro") for x in (3.5, 11) for z in (5.5, 13)]
    aberto = jeito in ("aberto", "arrancada")
    c = pes + [B((3, 1, 5), (13, 14, 15), corpo, {"north": "d4d_cofre_dentro"} if aberto else None)]
    if jeito == "aberto":
        return c + [B((2.2, 1.2, -4.6), (3.2, 13.8, 5.2), corpo, {"east": "d4d_cofre_porta_dentro", "west": "d4d_cofre_porta_furada"})]
    if jeito == "arrancada":
        # a porta arrancada de cara para cima (o dial à vista: lê-se cofre de longe)
        return c + [B((3, 0, -6.5), (13, 0.8, 3.5), corpo, {"up": porta, "down": "d4d_cofre_porta_dentro"}, rot=_giro(22.5, 8, -1.5))]
    face = "d4d_cofre_porta_sem_dial" if jeito == "sem_dial" else porta
    c.append(B((3.2, 1.2, 4.4), (12.8, 13.8, 5), corpo, {"north": face}))
    if jeito != "sem_dial":
        c += [B((5.5, 8, 3.8), (7.5, 10, 4.4), "cromado"), B((9.5, 5.5, 3.8), (11.5, 6.1, 4.4), "cromado")]
    return c


def variantes_do_cofre(g):
    """1 a porta arrancada; 2 virado de costas; 3 o dial arrancado; 4 fechado e intacto."""
    return [_todas(g, lambda: _cofre(g, "arrancada", "cinza")), lambda: _cofre(g, "virado"), lambda: _cofre(g, "sem_dial", "cinza"),
            lambda: _cofre(g, "fechado")]


def _forro(g, jeito="uma"):
    """O FORRO CAÍDO (CO 25): as placas de fibra mineral no chão (a borda lascada, a mancha de infiltração); duas sobrepostas; os pedaços
    com o pó branco; o perfil de alumínio em T torto por cima; a placa e os pedaços."""
    B = g.B
    f = "d4d_forro"
    if jeito == "uma":
        return [B((3, 0, 3), (13, 0.5, 13), f, rot=_giro(22.5))]
    if jeito == "duas":
        return [B((2, 0, 2), (12, 0.5, 12), f, rot=_giro(22.5, 7, 7)), B((5, 0.5, 4), (15, 1, 14), f, rot=_giro(-22.5, 10, 9))]
    pedacos = [B((2, 0, 3), (6, 0.5, 6), f, rot=_giro(22.5, 4, 4.5)), B((8, 0, 2), (11, 0.5, 6), f, rot=_giro(-45, 9.5, 4)),
               B((4, 0, 9), (8, 0.5, 13), f, rot=_giro(45, 6, 11)), B((10, 0, 9), (14, 0.5, 12), f)]
    po = [B((1, 0, 1), (15, 0.2, 15), "d4d_po", sem=("north", "south", "east", "west", "down"))]
    if jeito == "pedacos":
        return pedacos + po
    if jeito == "perfil":
        return [B((3, 0, 3), (13, 0.5, 13), f, rot=_giro(22.5)), B((0, 0.5, 7), (8, 1.5, 8), "aco_branco", rot=_giro(22.5, 8, 7.5)),
                B((8, 0.5, 7), (16, 1.5, 8), "aco_branco", rot=_giro(-22.5, 8, 7.5))]
    return [B((1, 0, 1), (11, 0.5, 11), f, rot=_giro(-22.5, 6, 6))] + pedacos[2:] + po


def variantes_do_forro(g):
    """1 duas; 2 os pedaços com o pó; 3 com o perfil; 4 a placa e os pedaços."""
    return [lambda j=j: _forro(g, j) for j in ("duas", "pedacos", "perfil", "placa_e_pedacos")]


def _forro_pendurado(g, jeito="canto"):
    """A PLACA DE FORRO PENDURADA (CO 25, a base 1: no bloco debaixo do teto, presa de verdade no teto, y 16): o perfil em T colado no teto e
    a placa pendurada por um canto (o losango no prumo); pelo perfil torto (a metade do T despencada a 45 graus, a placa apoiada nele); meio
    solta (a borda de trás ainda no perfil, a da frente caída)."""
    B = g.B
    f = "d4d_forro"
    perfil = B((0, 15, 7.5), (16, 16, 8.5), "aco_branco")
    if jeito == "canto":
        return [perfil, B((3, 3.9, 8), (13, 13.9, 8.5), f, rot={"origin": [8, 8.9, 8.25], "axis": "z", "angle": 45})]
    if jeito == "perfil":
        return [B((8, 15, 7.5), (16, 16, 8.5), "aco_branco"), B((0, 15, 7.5), (8, 16, 8.5), "aco_branco", rot=_giro_z(45, 8, 15.5, 8)),
                B((0, 14.5, 3), (8, 15, 13), f, rot=_giro_z(45, 8, 15.5, 8))]
    return [perfil, B((0, 15.5, 6), (16, 16, 16), "aco_branco"), B((1, 15, 6), (15, 15.5, 16), f, rot=_giro_x(-22.5, 15.25, 16))]


def _computador(g, jeito="de_pe"):
    """O COMPUTADOR NO CHÃO, esvaziado (CO 26): o gabinete bege de pé, sem a tampa do lado (o lado de dentro vazio: o que valia foi levado), a
    tampa no chão; deitado com o monitor de bruços; o monitor de tela estourada para cima; só o teclado e o estabilizador; os outros
    arranjos. Sem marca."""
    B = g.B

    def gabinete(x, z, deitado=False, rot=None):
        # a CAIXA OCA sem a tampa do lado (a passada de juiz de 13/11/2026: o bloco cheio lia como uma caixa bege, e a frente e o lado de dentro
        # pegavam um pedaço liso da textura): a chapa de dentro à mostra (a textura inteira), as baias escuras e o botão em relevo na frente
        cheia = [0, 0, 16, 16]
        if deitado:
            return [B((x, 0, z), (x + 9, 0.6, z + 9), "d4d_gabinete_bege", {"up": "d4d_gabinete_dentro"}, rot=rot, uvs={"up": cheia}),
                    B((x, 0.6, z), (x + 9, 4, z + 0.6), "d4d_gabinete_bege", rot=rot),
                    B((x, 0.6, z + 8.4), (x + 9, 4, z + 9), "d4d_gabinete_bege", rot=rot),
                    B((x, 0.6, z + 0.6), (x + 0.6, 4, z + 8.4), "d4d_gabinete_bege", rot=rot),
                    B((x + 8.4, 0.6, z + 0.6), (x + 9, 4, z + 8.4), "d4d_gabinete_bege", rot=rot),
                    B((x + 1, 1.2, z - 0.2), (x + 4, 2.2, z), "plastico_preto", rot=rot), B((x + 1, 2.6, z - 0.2), (x + 4, 3.4, z), "plastico_preto", rot=rot),
                    B((x + 6.5, 1.6, z - 0.2), (x + 7.5, 2.6, z), "cromado", rot=rot)]
        return [B((x, 0, z), (x + 0.6, 9, z + 9), "d4d_gabinete_bege", {"east": "d4d_gabinete_dentro"}, rot=rot, uvs={"east": cheia}),
                B((x + 0.6, 8.4, z), (x + 4, 9, z + 9), "d4d_gabinete_bege", rot=rot),
                B((x + 0.6, 0, z), (x + 4, 0.6, z + 9), "d4d_gabinete_bege", rot=rot),
                B((x + 0.6, 0.6, z), (x + 4, 8.4, z + 0.6), "d4d_gabinete_bege", rot=rot),
                B((x + 0.6, 0.6, z + 8.4), (x + 4, 8.4, z + 9), "d4d_gabinete_bege", rot=rot),
                B((x + 0.8, 6.6, z - 0.2), (x + 3.2, 7.6, z), "plastico_preto", rot=rot),
                B((x + 0.8, 5.2, z - 0.2), (x + 3.2, 6.2, z), "plastico_preto", rot=rot),
                B((x + 1.6, 2.4, z - 0.2), (x + 2.4, 3.2, z), "cromado", rot=rot)]

    def monitor(x, z, de_brucos=True, rot=None):
        """O monitor deitado: de bruços (as costas e o pé para cima) ou de costas (a tela estourada para cima, o pé quebrado ao lado)."""
        if de_brucos:
            return [B((x, 0, z), (x + 8, 1.6, z + 6), "plastico_preto", {"up": "d4d_monitor_costas"}, rot=rot),
                    B((x + 3, 1.6, z + 2), (x + 5, 2.6, z + 4), "plastico_preto", rot=rot)]
        return [B((x, 0, z), (x + 8, 1.6, z + 6), "plastico_preto", {"up": "d4d_tela_estourada"}, rot=rot)]

    def teclado(x, z, rot=None):
        return [B((x, 0, z), (x + 8, 0.6, z + 3), "d4d_teclado", rot=rot)]

    def estabilizador(x, z):
        return [B((x, 0, z), (x + 3, 2, z + 4), "plastico_preto", {"north": "d4d_estabilizador"})]
    if jeito == "de_pe":
        return gabinete(6, 3) + [B((10.5, 0, 2), (15.5, 0.4, 11), "d4d_gabinete_bege")]
    if jeito == "deitado":
        return gabinete(1, 1, True) + monitor(7, 9, rot=_giro(22.5, 11, 12))
    if jeito == "tela":
        return monitor(3, 4, False, _giro(-22.5, 7, 7)) + [B((10, 0, 10), (15, 0.3, 10.4), "plastico_preto", rot=_giro(45, 12.5, 10.2))]
    if jeito == "teclado":
        return teclado(2, 3, _giro(22.5, 6, 4.5)) + estabilizador(10, 9)
    if jeito == "deitado_teclado":
        return gabinete(6, 6, True, _giro(-22.5, 10.5, 10.5)) + teclado(1, 1)
    return monitor(1, 2, rot=_giro(-22.5, 5, 5)) + estabilizador(11, 10)


def variantes_do_computador(g):
    """1 deitado com o monitor; 2 a tela estourada; 3 o teclado e o estabilizador; 4 o gabinete deitado e o teclado; 5 o monitor e o
    estabilizador."""
    return [lambda j=j: _computador(g, j) for j in ("deitado", "tela", "teclado", "deitado_teclado", "monitor_estabilizador")]


# ======================================================================================================== a casa (§3.14)


def _gaveta(g, jeito="boca"):
    """A GAVETA NO CHÃO (CO 32): arrancada, de boca para baixo (o fundo de compensado para cima); de lado com a roupa saindo (o lado de
    dentro à mostra); duas empilhadas tortas; a de aço do arquivo com as pastas; a clara de boca para baixo."""
    B = g.B
    if jeito in ("boca", "boca_clara"):
        m = "madeira_media" if jeito == "boca" else "madeira_clara"
        return [B((2.5, 0, 3.5), (13.5, 3, 12.5), m, {"up": "d4d_fundo_de_gaveta"}, rot=_giro(22.5))]
    if jeito == "lado":
        return [B((4, 0, 3), (6.5, 9, 13), "madeira_media", {"east": "d4d_gaveta_dentro"}),
                B((6.5, 0, 4), (12, 1.6, 12), "d4d_roupa_fria", rot=_giro(-22.5, 9, 8))]
    if jeito == "duas":
        return [B((2, 0, 2), (13, 3, 11), "madeira_media", {"up": "d4d_gaveta_dentro"}, rot=_giro(22.5, 7.5, 6.5)),
                B((4, 3, 5), (14, 5.5, 14), "madeira_clara", {"up": "d4d_fundo_de_gaveta"}, rot=_giro(-22.5, 9, 9.5))]
    return [B((3, 0, 3), (12, 3.5, 14), "aco_bege", {"up": "d4d_gaveta_pastas"}, rot=_giro(22.5, 7.5, 8.5))]


def variantes_da_gaveta(g):
    """1 de lado com a roupa; 2 duas empilhadas; 3 a de aço com as pastas; 4 a clara."""
    return [lambda j=j: _gaveta(g, j) for j in ("lado", "duas", "aco", "boca_clara")]


def _cacos(g, jeito="leque_azul"):
    """OS CACOS DE LOUÇA (CO 22): o prato de friso quebrado em leque (os pedaços no chão, dois levantados); a xícara inteira e os cacos; o
    copo americano e os cacos (o desenho da 3I); a pilha de três pratos escorregada; o leque do friso verde; a xícara deitada."""
    B = g.B

    def leque(mat, dx=0.0):
        return [B((2 + dx, 0, 4), (6 + dx, 0.3, 7), mat, rot=_giro(22.5, 4 + dx, 5.5)), B((6 + dx, 0, 3), (9 + dx, 0.3, 7), mat),
                B((9 + dx, 0, 4), (12 + dx, 0.3, 7), mat, rot=_giro(-22.5, 10.5 + dx, 5.5)),
                B((4 + dx, 0, 8), (7 + dx, 1.1, 8.3), mat, rot=_giro_x(-22.5, 0, 8, 5.5 + dx)),
                B((8 + dx, 0, 9), (11 + dx, 0.3, 12), mat, rot=_giro(45, 9.5 + dx, 10.5))]

    def xicara(x, z, deitada=False):
        if deitada:
            return [B((x, 0, z), (x + 2.2, 2.4, z + 2.6), "louca", {"north": "d4d_xicara_dentro"}, rot=_giro(22.5, x + 1.1, z + 1.3)),
                    B((x + 2.2, 0.8, z + 0.8), (x + 2.9, 1.8, z + 1.6), "louca", rot=_giro(22.5, x + 1.1, z + 1.3))]
        return [B((x, 0, z), (x + 2.6, 2.2, z + 2.6), "louca", {"up": "d4d_xicara_dentro"}), B((x + 2.6, 0.6, z + 0.9), (x + 3.3, 1.7, z + 1.7), "louca")]
    if jeito == "leque_azul":
        return leque("d4d_louca_azul")
    if jeito == "leque_verde":
        return leque("d4d_louca_verde", 1)
    if jeito == "xicara":
        return xicara(8, 8) + leque("d4d_louca_azul")[:3]
    if jeito == "copo":
        return _mover(decoracao3_3i._copo_americano(g, False), 2, 0, 2) + _mover(decoracao3_3i._copo_americano(g, True), -3, 0, -3)
    if jeito == "pilha":
        return [B((3, 0, 4), (11, 0.6, 12), "d4d_louca_azul"), B((4, 0.6, 4.5), (12, 1.2, 12.5), "d4d_louca_azul", rot=_giro(22.5, 8, 8.5)),
                B((5, 1.2, 5), (13, 1.8, 13), "d4d_louca_azul", rot=_giro(45, 9, 9))]
    return xicara(3, 9, True) + leque("d4d_louca_verde")[2:]


def variantes_dos_cacos(g):
    """1 a xícara; 2 o copo americano; 3 a pilha; 4 o leque verde; 5 a xícara deitada."""
    return [lambda j=j: _cacos(g, j) for j in ("xicara", "copo", "pilha", "leque_verde", "xicara_deitada")]


# ======================================================================================================== a praça, a escola e a igreja (§3.16)


def _mesa_cabeceira(g, jeito="inteira"):
    """A MESA DE PINGUE-PONGUE de concreto (LA 26), a CABECEIRA (a metade de trás, com a rede na junta das duas, z 0): o tampo verde
    desbotado com as linhas brancas a 12 px, o pé grosso de concreto; sem tinta; rachada (a trinca); com os miúdos do lixo em cima."""
    B = g.B
    tampo = {"inteira": "d4d_tampo_verde", "sem_rede": "d4d_tampo_verde", "rachada": "d4d_tampo_rachado", "sem_tinta": "d4d_tampo_cinza",
             "lixo": "d4d_tampo_verde"}[jeito]
    c = [B((0.5, 11, 0), (15.5, 12.5, 15.5), "concreto", {"up": tampo}), B((4, 0, 5), (12, 11, 10), "concreto")]
    if jeito not in ("sem_rede", "rachada"):
        c.append(B((0, 12.5, 0), (16, 15, 0.5), "d4d_rede", {"up": "concreto", "down": "concreto"}))
    if jeito == "lixo":
        c += [B((3, 12.5, 5), (5, 15.5, 7), "lata_vermelha", {"up": "lata"}), B((9, 12.5, 8), (13, 12.7, 12), "jornal", rot=_giro(22.5, 11, 10)),
              B((6, 12.5, 10), (7.5, 14, 14), "pet", rot=_giro(-45, 6.75, 12))]
    return c


def _mesa_pes(g, jeito="inteira"):
    """A MESA DE PINGUE-PONGUE, os PÉS (a metade da frente); rachada ao meio, esta metade caída: o tampo dela deitado do chão até o pé."""
    B = g.B
    tampo = {"sem_tinta": "d4d_tampo_cinza"}.get(jeito, "d4d_tampo_verde")
    if jeito == "rachada":
        return [B((4, 0, 6), (12, 11, 11), "concreto"), B((0.5, 0, 1), (15.5, 1.5, 16), "concreto", {"up": "d4d_tampo_rachado"},
                                                         rot=_giro_x(-45, 0, 1))]
    c = [B((0.5, 11, 0.5), (15.5, 12.5, 16), "concreto", {"up": tampo}), B((4, 0, 6), (12, 11, 11), "concreto")]
    if jeito == "lixo":
        c += [B((4, 12.5, 4), (9, 12.6, 9), "lixo")]
    return c


def _mesa(g, jeito):
    return {"cabeceira": lambda: _mesa_cabeceira(g, jeito), "pes": lambda: _mesa_pes(g, jeito)}


def _conf_cabeceira(g, jeito="roxa"):
    """O CONFESSIONÁRIO (LA 31), a CABECEIRA (a cabine do padre): de dois blocos ao longo da parede (o rumo do de dois blocos corre ao longo
    dela) e alto (28 px), a madeira escura envernizada; as costas no leste do modelo (x 16: a parede), a frente no oeste (x 0: a nave), a
    porta com a cortina de veludo em cima, o telhadinho com a moldura. A cortina roxa, a vinho desbotada, a rasgada; sem a porta (o lado de
    dentro: o banco do padre), a porta encostada; a madeira rachada e comida; tombado de costas (deitado, a frente para cima, o alto
    avançando no lado das costas)."""
    B = g.B
    m = "d4d_madeira_rachada" if jeito == "rachada" else "d4d_madeira_verniz"
    if jeito == "tombado":
        return [B((0, 0, 0.5), (26, 13, 16), m, {"up": "d4d_cortina_roxa"}), B((26, 0, 0), (28, 14, 16), m)]
    cortina = {"roxa": "d4d_cortina_roxa", "vinho": "d4d_cortina_vinho", "rasgada": "d4d_cortina_rasgada", "sem_porta": None,
               "sem_genuflexorio": "d4d_cortina_roxa", "rachada": "d4d_cortina_vinho"}[jeito]
    dentro = cortina is None or jeito == "rasgada"
    c = [B((4, 0, 0.5), (16, 26, 16), m, {"west": "d4d_confessionario_dentro"} if dentro else None),
         B((3, 26, 0), (16, 28, 16), m)]
    if cortina is not None:
        c += [B((3.5, 0, 1.5), (4, 13, 14.5), m), B((3.4, 13, 1.5), (4.0, 24.5, 14.5), cortina, sem=("east", "up", "down"))]
    else:
        c.append(B((0.5, 0, 2), (1.5, 24, 14), m, rot=_giro_z(-22.5, 1.5, 0, 8)))
    return c


def _conf_pes(g, jeito="roxa"):
    """O CONFESSIONÁRIO, os PÉS (o lado do penitente): o fundo e a ponta de madeira, o telhadinho, a treliça na divisa com a cabine (z 16) e
    o genuflexório com a almofada vinho; sem o genuflexório."""
    B = g.B
    m = "d4d_madeira_rachada" if jeito == "rachada" else "d4d_madeira_verniz"
    if jeito == "tombado":
        return [B((0, 0, 0), (26, 13, 1.5), m), B((14, 0, 1.5), (26, 13, 16), m, {"up": "d4d_trelica"}), B((26, 0, 0), (28, 14, 16), m)]
    c = [B((14, 0, 0), (16, 26, 16), m), B((4, 0, 0), (14, 26, 1.5), m), B((3, 26, 0), (16, 28, 16), m),
         B((4, 14, 15.2), (14, 24, 16), "d4d_trelica")]
    if jeito != "sem_genuflexorio":
        c += [B((6, 0, 5), (12, 2.5, 13), m), B((6.5, 2.5, 5.5), (11.5, 3.5, 12.5), "d4d_almofada_vinho"),
              B((10, 2.5, 6), (12, 9, 12), m)]
    return c


def _conf(g, jeito):
    return {"cabeceira": _todas(g, lambda: _conf_cabeceira(g, jeito)), "pes": _todas(g, lambda: _conf_pes(g, jeito))}


def _velario(g, jeito="cheio"):
    """O VELÁRIO APAGADO (LA 32): a estante de ferro de três degraus inclinados com os copinhos de vidro (o vermelho e o claro, sujos) com
    os tocos de cera; a cera escorrida pelos degraus; vazio (só a cera velha); tombado com os copinhos quebrados no chão; as velas derretidas
    direto no chão de um canto, sem a estante. Nada aceso."""
    B = g.B
    f = "d4d_ferro_preto"
    if jeito == "chao":
        c = []
        for x, z in ((1, 12), (3.5, 13.5), (2, 9.5), (5.5, 11), (1.5, 14.5)):
            c += [B((x, 0, z), (x + 1.2, 1.8, z + 1.2), "d4d_cera", {"up": "d4d_toco"})]
        return c + [B((0.5, 0, 8.5), (8, 0.4, 15.5), "d4d_cera")]
    degraus = [B((1, 3 + 4 * k, 3 + 3.5 * k), (15, 3.8 + 4 * k, 7 + 3.5 * k), f) for k in range(3)]
    pes = [B((x, 0, 3), (x + 1, 4, 4), f) for x in (1, 14)] + [B((x, 0, 13.5), (x + 1, 12, 14.5), f) for x in (1, 14)]
    pes += [B((1, 11, 10), (15, 12, 14.5), f)] + [B((x, 0, 7), (x + 1, 7, 8), f) for x in (1, 14)]
    c = degraus + pes
    if jeito == "tombado":
        # deitado de frente: as duas laterais no chão e os três degraus de pé entre elas (os copinhos quebrados em volta)
        c = [B((1, 0, 1), (2, 1.5, 15), f), B((14, 0, 1), (15, 1.5, 15), f)] + [B((1, 0, z), (15, 3, z + 0.8), f) for z in (3, 7, 11)]
        for x, z, ang in ((2, 1, 22.5), (6, 0.5, -45), (10, 2, 0), (12.5, 0.5, 45)):
            c.append(B((x, 0, z), (x + 2, 0.6, z + 1.5), "d4d_copinho_vermelho", rot=_giro(ang, x + 1, z + 0.75)))
        return c
    if jeito == "cheio":
        for k in range(3):
            for i in range(5):
                x = 1.8 + i * 2.7
                z = 3.6 + 3.5 * k
                copo = "d4d_copinho_vermelho" if (i + k) % 2 == 0 else "d4d_copinho_claro"
                c.append(B((x, 3.8 + 4 * k, z), (x + 2, 5.8 + 4 * k, z + 2), copo, {"up": "d4d_toco"}))
    for k in range(3):
        c.append(B((3 + 4 * k, 1 + 4 * k, 2.9 + 3.5 * k), (4 + 4 * k, 3.8 + 4 * k, 3.1 + 3.5 * k), "d4d_cera"))
    return c


def variantes_do_velario(g):
    """1 vazio; 2 tombado; 3 as velas no chão."""
    return [lambda j=j: _velario(g, j) for j in ("vazio", "tombado", "chao")]


def _fuligem(g, jeito="alta"):
    """A FULIGEM NA PAREDE em cima do velário (o queimado estático, no bloco de cima do piso, colada na parede de trás, z 16)."""
    B = g.B
    if jeito == "larga":
        return [B((0.5, 0, 15.9), (15.5, 13, 16), "d4d_fuligem_larga", sem=("south", "east", "west", "up", "down"))]
    tex = "d4d_fuligem_cera" if jeito == "cera" else "d4d_fuligem_alta"
    return [B((2, 0, 15.9), (14, 16, 16), tex, sem=("south", "east", "west", "up", "down"))]


def _pneu_pintado(g, cor, desloca=0.0, deitado=False):
    """O PNEU PINTADO do parquinho (LA 28): o pneu comum (o anel de oito pedaços, sem a roda) de pé, meio enterrado (o modelo descido meio
    bloco: o meio no y 0, 7 px à mostra), pintado de uma cor viva, lascada; deslocado 4 px para o lado (a minhoca da fileira); arrancado e
    deitado ao lado (o pneu solto de hoje, pintado)."""
    mat = "d4d_pneu_" + cor
    if deitado:
        return _anel_deitado(g, 8, 8, 6.5, 2.4, 4, mat)
    return _octogono(g, 5 + desloca, 11 + desloca, 0, 8, 7, 2.6, mat)


def variantes_do_pneu(g):
    """0 a 5 as cores de pé; 6 a 11 deslocados; 12 a 15 deitados (o amarelo, o azul, o vermelho, o verde)."""
    v = [_todas(g, lambda c=c: _pneu_pintado(g, c)) for c in ORDEM_DO_PNEU[1:]]
    v += [_todas(g, lambda c=c: _pneu_pintado(g, c, 4.0)) for c in ORDEM_DO_PNEU]
    v += [lambda c=c: _pneu_pintado(g, c, deitado=True) for c in ("amarelo", "azul", "vermelho", "verde")]
    return v


def _skate(g, jeito="rodas", cor="azul"):
    """O SKATE LARGADO (RU 39): o shape (a lixa preta em cima, o fundo de listras sem marca), as pontas levantadas, os dois trucks e as quatro
    rodinhas; de rodas no chão; de cabeça para baixo; partido ao meio; sem as rodas; os patins de quatro rodas; o capacete fosco."""
    B = g.B
    fundo = "d4d_shape_" + cor
    if jeito == "patins":
        c = []
        for x, z, ang in ((3, 3, 22.5), (9, 6, -22.5)):
            bota = [B((x, 1.2, z), (x + 3, 6, z + 6), "d4d_patins"), B((x, 0.6, z - 0.5), (x + 3, 1.2, z + 6.5), "plastico_preto")]
            for zz in (z - 0.2, z + 5.2):
                bota += [B((x - 0.4, 0, zz), (x + 0.6, 1, zz + 1), "d4d_rodinha"), B((x + 2.4, 0, zz), (x + 3.4, 1, zz + 1), "d4d_rodinha")]
            c += _rodar(bota, _giro(ang, x + 1.5, z + 3))
        return c
    if jeito == "capacete":
        k = "d4d_capacete"
        return [B((4.5, 0, 5.5), (11.5, 2, 10.5), k), B((5.5, 0, 4.5), (10.5, 2, 11.5), k),
                B((5, 2, 6), (11, 3.5, 10), k), B((6, 2, 5), (10, 3.5, 11), k),
                B((6, 3.5, 6.5), (10, 4.5, 9.5), k), B((6.5, 3.5, 6), (9.5, 4.5, 10), k),
                B((5.5, 1.4, 3.3), (10.5, 2, 4.5), k), B((11.5, 0, 7), (14, 0.3, 7.6), "plastico_preto")]

    def shape(y, de_cabeca=False):
        """O shape ao comprido (em z), com as pontas: de pé, as pontas levantadas (a da frente sobe com o giro positivo, a de trás com o
        negativo); de cabeça para baixo, as pontas retas (apoiado no chão pela lixa)."""
        cima = fundo if de_cabeca else "d4d_lixa"
        baixo = "d4d_lixa" if de_cabeca else fundo
        f = {"up": cima, "down": baixo}
        c = [B((6, y, 3.5), (10, y + 0.6, 12.5), fundo, f)]
        if de_cabeca:
            return c + [B((6, y, 2), (10, y + 0.6, 3.5), fundo, f), B((6, y, 12.5), (10, y + 0.6, 14), fundo, f)]
        return c + [B((6, y, 2), (10, y + 0.6, 3.6), fundo, f, rot=_giro_x(22.5, y + 0.3, 3.6)),
                    B((6, y, 12.4), (10, y + 0.6, 14), fundo, f, rot=_giro_x(-22.5, y + 0.3, 12.4))]

    def trucks(y, rodas=True, para_cima=False):
        c = []
        for z in (4, 11):
            c.append(B((5.5, y, z), (10.5, y + 0.6, z + 1), "cromado"))
            if rodas:
                y0, y1 = (y + 0.6, y + 1.9) if para_cima else (0, 1.3)
                c += [B((4.6, y0, z - 0.2), (5.8, y1, z + 1.2), "d4d_rodinha"), B((10.2, y0, z - 0.2), (11.4, y1, z + 1.2), "d4d_rodinha")]
        return c
    if jeito == "rodas":
        return trucks(1.3) + shape(1.9)
    if jeito == "cabeca":
        return shape(0, True) + trucks(0.6, para_cima=True)
    if jeito == "partido":
        # partido ao meio: a metade de trás de rodas no chão, a da frente virada, os dois lados lascados (o shape sem as pontas da quebra)
        tras = [B((6, 1.9, 8.4), (10, 2.5, 12.5), fundo, {"up": "d4d_lixa", "down": fundo}),
                B((6, 1.9, 12.4), (10, 2.5, 14), fundo, {"up": "d4d_lixa", "down": fundo}, rot=_giro_x(-22.5, 2.2, 12.4)),
                B((5.5, 1.3, 11), (10.5, 1.9, 12), "cromado"), B((4.6, 0, 10.8), (5.8, 1.3, 12.2), "d4d_rodinha"),
                B((10.2, 0, 10.8), (11.4, 1.3, 12.2), "d4d_rodinha"), B((7, 0, 9), (9, 1.9, 10), "cromado")]
        frente = [B((3, 0, 2), (7, 0.6, 7.5), fundo, {"up": fundo, "down": "d4d_lixa"}, rot=_giro(-45, 5, 4.75)),
                  B((3.5, 0.6, 3.5), (6.5, 1.2, 4.5), "cromado", rot=_giro(-45, 5, 4.75))]
        return tras + frente
    return trucks(0, rodas=False) + shape(0.6)


def variantes_do_skate(g):
    """1 de cabeça para baixo (o vermelho); 2 partido; 3 sem as rodas; 4 os patins; 5 o capacete; 6 de rodas no chão (o amarelo); 7 de
    cabeça para baixo (o preto)."""
    return [lambda: _skate(g, "cabeca", "vermelho"), lambda: _skate(g, "partido"), lambda: _skate(g, "sem_rodas", "amarelo"),
            lambda: _skate(g, "patins"), lambda: _skate(g, "capacete"), lambda: _skate(g, "rodas", "amarelo"),
            lambda: _skate(g, "cabeca", "preto")]


# ======================================================================================================== a estação (§3.17)


def _balanca(g, cor="verde", jeito="pesos"):
    """A BALANÇA DECIMAL de ferro (LA 10): a plataforma de chapa xadrez, a coluna atrás, o travessão de latão com os traços e os números, o
    cursor e os pesos redondos no gancho (o número do quilo); sem os pesos (os 3 no chão); tombada (a plataforma de pé na beira, a coluna
    deitada em diagonal); a coluna partida com o travessão no chão; com o saco de juta em cima."""
    B = g.B
    f = "d4d_ferro_" + cor
    plataforma = B((2, 0, 1), (14, 3, 11), f, {"up": "d4d_chapa_xadrez"})
    if jeito == "tombada":
        return [B((2, 0, 11), (14, 10, 14), f, {"north": "d4d_chapa_xadrez"}),
                B((-1.5, 0, 7), (17.5, 2, 9), f, rot=_giro(45)), B((3, 0, 3), (11, 1, 4), "d4d_latao", rot=_giro(-22.5, 7, 3.5))]
    c = [plataforma, B((5, 0, 11), (11, 3, 14), f)]
    if jeito == "partida":
        return c + [B((7, 3, 11.5), (9, 12, 13.5), f), B((1, 0, 12), (12, 2, 14), f, rot=_giro(22.5, 6.5, 13)),
                    B((3, 3, 2), (13, 4, 3), "d4d_latao", rot=_giro(-22.5, 8, 2.5))]
    # (a passada de juiz de 13/11/2026: a haste comprida com o peso lá embaixo lia como uma forca; agora o gancho curto e os pesos empilhados
    # logo embaixo da ponta do travessão)
    c += [B((7, 3, 11.5), (9, 22, 13.5), f), B((3, 19, 11.9), (14.5, 20, 13.1), "d4d_latao"), B((9, 18.6, 11.7), (10, 20.4, 13.3), "cromado"),
          B((14, 16.5, 12.2), (14.5, 19, 12.8), "cromado")]
    if jeito == "sem_pesos":
        for x, z in ((1, 13), (3.5, 14), (12.5, 13.5)):
            c.append(B((x, 0, z), (x + 2.5, 1, z + 2.5), "d4d_peso"))
        return c
    c += [B((12.6, 15.5, 11.1), (15.8, 16.5, 13.9), "d4d_peso"), B((12.9, 14.5, 11.4), (15.5, 15.5, 13.6), "d4d_peso"),
          B((13.2, 13.5, 11.7), (15.2, 14.5, 13.3), "d4d_peso")]
    if jeito == "saco":
        c += [B((3, 3, 2), (13, 7, 10), "d4d_juta"), B((5, 7, 3), (11, 8, 8), "d4d_juta")]
    return c


def variantes_da_balanca(g):
    """1 sem os pesos (a preta); 2 tombada; 3 a coluna partida; 4 com o saco; 5 com os pesos (a preta)."""
    return [_todas(g, lambda: _balanca(g, "preto", "sem_pesos")), _todas(g, lambda: _balanca(g, "verde", "tombada")),
            _todas(g, lambda: _balanca(g, "preto", "partida")), _todas(g, lambda: _balanca(g, "verde", "saco")),
            _todas(g, lambda: _balanca(g, "preto", "pesos"))]


# ======================================================================================================== as de hoje


def _carrinho_encaixado(g, quantos=3, torta=False):
    """A FILA DE CARRINHOS ENCAIXADOS (CO 5): os cestos de grade sobrepostos com o recuo, as alças vermelhas em degrau atrás, as rodinhas (a
    arte do carrinho de hoje); a de dois (o vão na fila); a torta (o último girado)."""
    B = g.B
    c = []
    for k in range(quantos):
        dz = 2.6 * k
        dy = 0.5 * k
        caixas = [B((2, 5 + dy, 0.5 + dz), (14, 13.5 + dy, 9.5 + dz), "grade"), B((2, 13 + dy, 9.5 + dz), (14, 14.5 + dy, 10.6 + dz), "plastico_vermelho"),
                  B((2.2, 5 + dy, 9.5 + dz), (2.8, 13 + dy, 10 + dz), "cromado"), B((13.2, 5 + dy, 9.5 + dz), (13.8, 13 + dy, 10 + dz), "cromado")]
        for x in (2, 13):
            caixas += [B((x, 1, 1 + dz), (x + 1, 5 + dy, 2 + dz), "cromado"), B((x - 0.3, 0, 0.7 + dz), (x + 1.3, 1, 2.3 + dz), "borracha")]
        if torta and k == quantos - 1:
            caixas = _rodar(caixas, _giro(22.5, 8, 8 + dz))
        c += caixas
    return c


def _carrinho_solto(g, jeito):
    """O CARRINHO SOLTO de hoje: com as compras (as latas, as caixinhas e o pacote dos produtos no chão da 1D, dentro do cesto); sem uma roda
    (inclinado para o lado das rodas que faltam); amassado (a grade vincada, um lado para dentro)."""
    B = g.B
    c = g.carrinho_de_compras()
    if jeito == "compras":
        c += decoracao3_dentro.lata(g, 4, 3, y=5.5) + decoracao3_dentro.lata(g, 8, 8, deitada=True, y=5.5)
        c += decoracao3_dentro.caixinha(g, 9, 3, y=5.5) + [B((4, 5.5, 8), (8, 7.5, 12), "pacotes")]
        return c
    if jeito == "sem_roda":
        c = [x for x in c if not (x["mat"] == "borracha" and x["de"][0] > 10)]
        c += [B((13, 0, 2), (14, 1, 3), "cromado"), B((13, 0, 13), (14, 1, 14), "cromado")]
        return _rodar(c, _giro_z(-22.5, 14, 0))
    c = [x for x in c if x["mat"] != "grade"]
    return c + [B((2, 5, 1), (14, 14, 14), "d4d_grade_amassada"), B((9, 6, 0.4), (13, 12, 1.2), "d4d_grade_amassada", rot=_giro_x(-22.5, 12, 1))]


def variantes_do_carrinho_de_compras(g):
    """1 a fila de três; 2 a de dois; 3 a torta; 4 com as compras; 5 sem uma roda; 6 amassado."""
    return [lambda: _carrinho_encaixado(g, 3), lambda: _carrinho_encaixado(g, 2), lambda: _carrinho_encaixado(g, 3, True),
            lambda: _carrinho_solto(g, "compras"), lambda: _carrinho_solto(g, "sem_roda"), lambda: _carrinho_solto(g, "amassado")]


def _conserva(g, jeito):
    """A LATA DE CONSERVA (a latinha da 1F, RU 1; a arte da lata dos produtos no chão da 1D): aberta, a tampa cortada levantada a 45 graus
    (o lado de dentro escuro); deitada aberta; amassada; enferrujada, sem o rótulo."""
    B = g.B
    if jeito == "aberta":
        return [B((6, 0, 6), (10, 5, 10), "d3d_lata", {"up": "d4d_lata_aberta", "down": "lata"}),
                B((6, 5, 6), (10, 5.25, 10), "lata", rot=_giro_x(45, 5.125, 10))]
    if jeito == "deitada":
        return [B((4, 0, 6), (9, 4, 10), "d3d_lata", {"east": "d4d_lata_aberta", "west": "lata"}),
                B((9, 0, 6.2), (9.25, 3.6, 9.8), "lata", rot=_giro_z(-22.5, 9.25, 0, 8))]
    if jeito == "amassada":
        return [B((5, 0, 6), (11, 2.2, 10), "d3d_lata", {"up": "lata"}, rot=_giro(-22.5)), B((6, 2.2, 7), (10, 2.6, 9), "lata", rot=_giro(-22.5))]
    return [B((6, 0, 6), (10, 5, 10), "d4d_lata_enferrujada", {"up": "d4d_lata_aberta", "down": "d4d_lata_enferrujada"}),
            B((6, 5, 6), (10, 5.25, 10), "d4d_lata_enferrujada", rot=_giro_x(45, 5.125, 10))]


# ======================================================================================================== o registro


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {
        "trilho_de_ganchos": lambda: _trilho(g),
        "expositor_de_paes": lambda: _expositor(g),
        "carrinho_de_assadeiras": _todas(g, lambda: _carrinho_de_assadeiras(g)),
        "latas_de_tinta": lambda: _latas(g, "pilha_azul"),
        "bancada_de_inox": lambda: _bancada(g),
        "coifa": _todas(g, lambda: _coifa(g)),
        "moenda_de_cana": _todas(g, lambda: _moenda(g, "verde", feixe=True)),
        "roupas_no_chao": lambda: _roupas(g, "cabides"),
        "persiana": _todas(g, lambda: _persiana(g)),
        "caixas_de_arquivo": lambda: _caixas_de_arquivo(g),
        "cofre_arrombado": _todas(g, lambda: _cofre(g, "aberto")),
        "forro_caido": lambda: _forro(g),
        "forro_pendurado": lambda: _forro_pendurado(g),
        "computador_no_chao": lambda: _computador(g),
        "gaveta_no_chao": lambda: _gaveta(g),
        "cacos_de_louca": lambda: _cacos(g),
        "mesa_de_pingue_pongue": lambda: _mesa_cabeceira(g),
        "confessionario": _todas(g, lambda: _conf_cabeceira(g)),
        "velario": lambda: _velario(g),
        "fuligem_na_parede": lambda: _fuligem(g),
        "pneu_pintado": _todas(g, lambda: _pneu_pintado(g, "amarelo")),
        "balanca_decimal": _todas(g, lambda: _balanca(g)),
        "skate": lambda: _skate(g),
    }
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 4D no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje no carrinho de compras, no balcão e na latinha)."""
    return {
        "trilho_de_ganchos": variantes_do_trilho(g),
        "expositor_de_paes": [lambda: _expositor(g, "faltando"), lambda: _expositor(g, "caido")],
        "carrinho_de_assadeiras": variantes_do_carrinho_de_assadeiras(g),
        "latas_de_tinta": variantes_das_latas(g),
        "bancada_de_inox": variantes_da_bancada(g),
        "coifa": variantes_da_coifa(g),
        "moenda_de_cana": variantes_da_moenda(g),
        "roupas_no_chao": variantes_das_roupas(g),
        "persiana": variantes_da_persiana(g),
        "caixas_de_arquivo": variantes_das_caixas(g),
        "cofre_arrombado": variantes_do_cofre(g),
        "forro_caido": variantes_do_forro(g),
        "forro_pendurado": [lambda: _forro_pendurado(g, "perfil"), lambda: _forro_pendurado(g, "meio")],
        "computador_no_chao": variantes_do_computador(g),
        "gaveta_no_chao": variantes_da_gaveta(g),
        "cacos_de_louca": variantes_dos_cacos(g),
        "mesa_de_pingue_pongue": [_mesa(g, j) for j in ("sem_rede", "rachada", "sem_tinta", "lixo")],
        "confessionario": [_conf(g, j) for j in ("vinho", "rasgada", "sem_porta", "sem_genuflexorio", "rachada", "tombado")],
        "velario": variantes_do_velario(g),
        "fuligem_na_parede": [lambda: _fuligem(g, "larga"), lambda: _fuligem(g, "cera")],
        "pneu_pintado": variantes_do_pneu(g),
        "balanca_decimal": variantes_da_balanca(g),
        "skate": variantes_do_skate(g),
        # as de hoje: o carrinho de compras (a fila encaixada e o solto), o balcão (a chopeira e a cafeteira: o 5º ao 8º desenho) e a latinha
        # (a lata de conserva: o 7º ao 10º)
        "carrinho_de_compras": variantes_do_carrinho_de_compras(g),
        "balcao": list(g.VARIANTES["balcao"]) + [lambda j=j: _balcao_novo(g, j) for j in ("chopeira", "chopeira_sem", "cafe", "cafe_sem")],
        "latinha": list(g.VARIANTES["latinha"]) + [lambda j=j: _conserva(g, j) for j in ("aberta", "deitada", "amassada", "enferrujada")],
    }


def duplos(g):
    """Os de dois blocos da família: a mesa de pingue-pongue (a cabeceira com a rede; os pés) e o confessionário (a cabine do padre; o lado
    do penitente)."""
    return {"mesa_de_pingue_pongue": {"cabeceira": lambda: _mesa_cabeceira(g), "pes": lambda: _mesa_pes(g), "tira": None},
            "confessionario": {"cabeceira": _todas(g, lambda: _conf_cabeceira(g)), "pes": _todas(g, lambda: _conf_pes(g)), "tira": None}}


def tombados(g):
    """Os tombados desenhados: a coifa caída no chão ao lado do fogão (o pendurado: o tombado dele é o caído)."""
    return {"coifa": lambda: _coifa_caida(g), "coifa_v1": lambda: _coifa_caida(g), "coifa_v2": lambda: _coifa_caida(g, "sem_filtro"),
            "coifa_v3": lambda: _coifa_caida(g, "gordura"), "expositor_de_paes": lambda: g.tombar(_expositor(g, "cheio")),
            # (o gerador procura o tombado pelo nome do modelo: o da variante tem o dele)
            "expositor_de_paes_v1": lambda: g.tombar(_expositor(g, "faltando")),
            "expositor_de_paes_v2": lambda: g.tombar(_expositor(g, "faltando"))}
