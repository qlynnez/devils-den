# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 3D (a onda 3, 05/11/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.9 e 3.12 a 3.16): os móveis
novos da 3D, a decoração de dentro (o comércio: o balcão refrigerado, o forno de padaria, o manequim desmontado, as cédulas; a casa: o
armário aéreo, a cadeira de fio, a rede, a churrasqueira, o baú e os brinquedos, a mesinha; a obra: a betoneira, o carrinho de mão, o
material de obra; a praça e a escola: as bandeirinhas, a lenha apagada, o carrinho ambulante, a estante de partitura), que o
lab/gera_decoracao.py junta ao MOVEIS dele (moveis); as variantes desenhadas (variantes: as dos novos e as de hoje que a 3D acrescenta: a
colcha e o estrado da cama de solteiro, o balanço, o escorregador e a gangorra quebrados) e as texturas (materiais, o prefixo "d33_"). Só a
3D mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono: letras,
números, símbolos e cores livres, sem marca de verdade (as notas sem número, os sacos sem nome); NADA ACESO (o forno frio, a churrasqueira com o
carvão e a cinza frios, a lenha da fogueira só empilhada: "não haverá fogo"); nada se mexe; NADA FLUTUANDO (01/11/2026): o que se prende
encosta de verdade no que o segura (o armário aéreo na parede de trás, z = 16; a rede no gancho da parede, x = 0, o lado oeste do modelo; o
cordão das bandeirinhas no plano do alambrado, x = -7: o plano de 7 a 9 px do bloco do apoio; o tronco do manequim no plano da vidraça,
z = -7; o carrinho de mão encostado com as alças na parede, z = 16; o guarda-sol do carrinho no corpo dele); A PEÇA ABERTA TEM O LADO DE
DENTRO (o forno aberto com o refratário, o baú aberto, a caçamba do carrinho de mão, a boca da betoneira, a caixa de isopor aberta, a
gaveta do balcão: as faces de dentro desenhadas, nenhum furo transparente). Os giros só de 0, 22,5 e 45 graus (o GiroDosModelosTest).

Os DESENHOS COMPARTILHADOS (a lista §4): o SACO EMPEDRADO (saco_empedrado: a 4A o usa nos miúdos dos silos), a CAIXA DE ISOPOR
(caixa_de_isopor: a 4C a usa na caixa_de_isopor), a RODA (a arte comum do pneu, de pé: o carrinho de mão, a betoneira e o carrinho
ambulante); a nota de dinheiro da 3C (gera_miudos_3c.nota_de_dinheiro) nas cédulas; o guarda-sol da 3I (decoracao3_3i._lona) no carrinho.
"""

import math

import decoracao3_3i
import decoracao3_fora
import gera_miudos_3c

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 3D no Mobilia
IDS = {
    "balcao_refrigerado": ("Balcão refrigerado", "Refrigerated display counter", False, "pickaxe"),
    "forno_de_padaria": ("Forno de padaria (frio)", "Bakery deck oven (cold)", False, "pickaxe"),
    "manequim_desmontado": ("Manequim desmontado", "Dismantled mannequin", False, "pickaxe"),
    "cedulas_espalhadas": ("Cédulas espalhadas", "Scattered banknotes", False, "axe"),
    "armario_aereo": ("Armário aéreo de cozinha", "Kitchen wall cabinet", False, "axe"),
    "cadeira_de_fio": ("Cadeira de fio", "Cord lounge chair", True, "pickaxe"),
    "rede_de_dormir": ("Rede de dormir", "Hammock", False, "axe"),
    "churrasqueira": ("Churrasqueira (fria)", "Barbecue grill (cold)", False, "pickaxe"),
    "bau_de_brinquedos": ("Baú de brinquedos", "Toy chest", True, "axe"),
    "brinquedos_no_chao": ("Brinquedos no chão", "Toys on the floor", False, "axe"),
    "mesinha_infantil": ("Mesinha infantil", "Kids' table", True, "pickaxe"),
    "betoneira": ("Betoneira (parada)", "Cement mixer (stopped)", False, "pickaxe"),
    "carrinho_de_mao": ("Carrinho de mão", "Wheelbarrow", True, "pickaxe"),
    "material_de_obra": ("Material de obra", "Building materials", False, "pickaxe"),
    "bandeirinhas": ("Bandeirinhas", "Festival bunting", False, "axe"),
    "lenha_empilhada": ("Lenha empilhada (apagada)", "Stacked firewood (unlit)", False, "axe"),
    "carrinho_ambulante": ("Carrinho ambulante", "Street vendor cart", False, "pickaxe"),
    "estante_de_partitura": ("Estante de partitura", "Music stand", True, "pickaxe"),
}

# as notas da 3C (as mesmas quatro cores do Carros: a mesma arte)
CORES_DAS_NOTAS = (("verde", (96, 150, 104)), ("azul", (92, 128, 176)), ("laranja", (214, 150, 84)), ("roxa", (150, 112, 168)))
# o plano da vidraça, da grade e do alambrado: de 7 a 9 px do bloco do lado (o bloco do lado vai de -16 a 0 no quadro do modelo)
PLANO_DO_LADO = -7.0


# ======================================================================================================== as texturas (16 x 16)


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def liso(cor, grao=6, gasto_cor=(120, 104, 80)):
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, grao)
            if gasto:
                t.manchas(m, r, 4, gasto_cor, (1.5, 3), 0.4)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def tijolo(cor, rachado=False):
        """O TIJOLO à vista (a churrasqueira de alvenaria, o refratário do forno): as fiadas de 4 px com a junta clara, desencontradas; o
        rachado com as trincas; a mancha escura antiga do uso (o forno e a churrasqueira frios há duzentos anos)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 14)
            for y in range(N):
                for x in range(N):
                    fiada = y // 4
                    if y % 4 == 3 or (x + (4 if fiada % 2 else 0)) % 8 == 7:
                        m[y, x, :3] = (176, 168, 152)
            if rachado or gasto:
                t.rachaduras(m, r, 3 if rachado else 2, (60, 44, 36))
            if gasto:
                t.manchas(m, r, 4, (54, 48, 44), (1.5, 3.5), 0.45)
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def nota(cor, nome_cor):
        """A NOTA DE DINHEIRO da 3C (o desenho compartilhado: a mesma função, sem letra nem número); o gasto, a nota suja e amassada."""
        def gerar(nome, gasto):
            m = gera_miudos_3c.nota_de_dinheiro(cor, nome_cor)
            if gasto:
                r = t.rng(nome + "_g")
                vis = m[..., 3] > 0
                m[vis, :3] = m[vis, :3] * 0.78 + np.array((120, 110, 90), float) * 0.22
                for _ in range(3):
                    y, x = r.integers(4, 12), r.integers(1, 15)
                    m[y, x, :3] *= 0.7
            return t.fim(m)
        return gerar

    def maco(nome, gasto):
        """O LADO DO MAÇO (as beiradas das notas empilhadas): as linhas finas claras e escuras, deitadas."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((186, 196, 176), r, 6)
        for y in range(0, N, 2):
            m[y, :, :3] *= 0.86
        if gasto:
            t.manchas(m, r, 3, (120, 110, 90), (1, 2.5), 0.4)
        return t.fim(m)

    def fio(cor):
        """A TRAMA DA CADEIRA DE FIO: os fios de plástico de 1 px deitados, com o vão vazado entre eles (é trama: vê-se através de propósito),
        um fio mais claro de vez em quando; o gasto desbotado, com fios partidos."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 10)
            for y in range(N):
                if y % 2 == 1:
                    m[y, :, 3] = 0
                elif r.random() < 0.2:
                    m[y, :, :3] = np.minimum(255, m[y, :, :3] * 1.18)
            if gasto:
                m[..., :3] = m[..., :3] * 0.7 + np.array((200, 196, 186), float) * 0.3
                for _ in range(3):
                    y = r.integers(0, N // 2) * 2
                    x = r.integers(0, N - 4)
                    m[y, x:x + r.integers(2, 5), 3] = 0
            return t.fim(m)
        return gerar

    def rede(fundo, listras):
        """O PANO DA REDE: o fundo cru com as listras coloridas largas (de 2 px), a trama fina; o gasto desbotado e manchado."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(fundo, r, 8)
            for x in range(N):
                k = (x // 2) % (len(listras) * 2)
                if k % 2 == 1:
                    m[:, x, :3] = listras[k // 2]
            for y in range(N):
                for x in range(N):
                    if (x + y) % 2 == 0:
                        m[y, x, :3] *= 0.93
            if gasto:
                m[..., :3] = m[..., :3] * 0.72 + np.array((196, 186, 160), float) * 0.28
                t.manchas(m, r, 5, (90, 76, 56), (1.5, 3), 0.45)
            return t.fim(m)
        return gerar

    def grelha(nome, gasto):
        """A GRELHA de ferro (recorte): as barras de 1 px em pé com o vão vazado e a moldura; a gasta com a ferrugem."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((58, 56, 54), r, 8)
        for y in range(N):
            for x in range(N):
                borda = x == 0 or x == N - 1 or y == 0 or y == N - 1
                if not borda and x % 2 == 1:
                    m[y, x, 3] = 0
        if gasto:
            t.manchas(m, r, 6, (112, 62, 34), (1.5, 3), 0.7)
        return t.fim(m)

    def carvao(nome, gasto):
        """O CARVÃO E A CINZA, frios: os pedaços pretos com a quina mais clara e a cinza cinza-clara entre eles (nada aceso, nenhuma brasa)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((132, 128, 124), r, 18)
        for _ in range(9):
            y, x = r.integers(0, N - 2), r.integers(0, N - 2)
            m[y:y + 2, x:x + 3, :3] = (30, 28, 28)
            m[y, x, :3] = (70, 68, 66)
        if gasto:
            t.poeira(m, r, 0.2, (160, 156, 150))
        return t.fim(m)

    def bau(cor, desenho):
        """O BAÚ DE BRINQUEDOS pintado: a cor lisa com os bichinhos e as formas simples em claro (a bola, a estrela, o quadrado), a borda mais
        escura; o gasto descascado."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            claro = np.minimum(255, np.array(cor, float) * 0.4 + 160)
            m[0, :, :3] *= 0.8
            m[N - 1, :, :3] *= 0.8
            if desenho == "estrela":
                for (cy, cx) in ((5, 4), (10, 11)):
                    m[cy, cx - 2:cx + 3, :3] = claro
                    m[cy - 2:cy + 3, cx, :3] = claro
            elif desenho == "bola":
                yy, xx = np.mgrid[0:N, 0:N]
                for (cy, cx) in ((5, 5), (10, 11)):
                    m[((yy - cy) ** 2 + (xx - cx) ** 2) <= 4, :3] = claro
            else:
                m[4:7, 3:6, :3] = claro
                m[9:12, 10:13, :3] = claro
            if gasto:
                t.manchas(m, r, 5, (150, 136, 112), (1, 2.5), 0.55)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def bola(cor):
        """A BOLA de plástico: a cor com a faixa branca no meio e o brilho."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            m[7:9, :, :3] = (226, 224, 216)
            m[3, 4:6, :3] = np.minimum(255, np.array(cor, float) + 60)
            if gasto:
                t.manchas(m, r, 4, (110, 100, 80), (1, 2.5), 0.5)
            return t.fim(m)
        return gerar

    def xilofone(nome, gasto):
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((60, 60, 60), r, 4)
        cores = ((190, 50, 44), (220, 140, 40), (214, 196, 60), (70, 150, 70), (50, 100, 190), (130, 70, 160))
        for k, c in enumerate(cores):
            m[1:15, 1 + k * 2 + k // 2:3 + k * 2 + k // 2, :3] = c
        if gasto:
            t.manchas(m, r, 3, (120, 110, 90), (1, 2), 0.4)
        return t.fim(m)

    def eva(nome, gasto):
        """O TAPETE DE EVA de quebra-cabeça: as quatro placas de cor, as bordas com os dentes de encaixe; o gasto desbotado e sujo."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((200, 60, 56), r, 6)
        cores = (((200, 60, 56), (60, 110, 200)), ((214, 186, 56), (70, 156, 80)))
        for y in range(N):
            for x in range(N):
                cy, cx = y // 8, x // 8
                dente = (x % 8 in (3, 4) and y % 8 in (0, 7)) or (y % 8 in (3, 4) and x % 8 in (0, 7))
                c = cores[cy][cx]
                if dente:
                    c = cores[cy][1 - cx]
                m[y, x, :3] = c
        if gasto:
            m[..., :3] = m[..., :3] * 0.75 + np.array((190, 184, 170), float) * 0.25
            t.manchas(m, r, 5, (90, 80, 64), (1.5, 3), 0.45)
        return t.fim(m)

    def massa(nome, gasto):
        """A MASSA EMPEDRADA (o concreto que secou na betoneira, no carrinho e no saco): o cinza grosso com as pedrinhas e as trincas."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((146, 142, 134), r, 22)
        for _ in range(8):
            y, x = r.integers(N), r.integers(N)
            m[y, x, :3] = (96, 92, 86)
        t.rachaduras(m, r, 2, (90, 86, 80))
        if gasto:
            t.manchas(m, r, 3, (110, 100, 86), (1.5, 3), 0.4)
        return t.fim(m)

    def entulho(nome, gasto):
        """O ENTULHO (o carrinho de mão, a churrasqueira desmoronada): os cacos de reboco cinza, os pedaços de tijolo e a poeira."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((150, 146, 138), r, 20)
        for _ in range(7):
            y, x = r.integers(0, N - 2), r.integers(0, N - 2)
            m[y:y + 2, x:x + 2, :3] = (150, 82, 60)
        for _ in range(6):
            y, x = r.integers(N), r.integers(N)
            m[y, x, :3] = (90, 86, 80)
        return t.fim(m)

    def saco_de_cimento(empedrado):
        """O SACO DE CIMENTO de papel (o kraft acinzentado, a faixa de cor de cima a baixo e as costuras; sem nome nem marca); o EMPEDRADO
        (o desenho compartilhado: o saco que pegou umidade e virou pedra): o papel rasgado em placas, o cimento duro aparecendo, as trincas."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((176, 166, 146), r, 8)
            m[:, 6:9, :3] = (66, 112, 70)
            m[1, :, :3] *= 0.8
            m[N - 2, :, :3] *= 0.8
            if empedrado:
                for _ in range(5):
                    y, x = r.integers(0, N - 4), r.integers(0, N - 5)
                    h, w = r.integers(2, 5), r.integers(3, 6)
                    m[y:y + h, x:x + w, :3] = (140, 138, 132) + (r.random((h, w, 1)) - 0.5) * 20
                t.rachaduras(m, r, 3, (96, 92, 86))
            if gasto:
                t.manchas(m, r, 4, (110, 100, 80), (1.5, 3), 0.45)
                t.poeira(m, r, 0.12, (170, 168, 160))
            return t.fim(m)
        return gerar

    def tijolo_baiano(frente):
        """O TIJOLO BAIANO (o de 8 furos): a frente com os furos escuros em grade; o lado com os frisos."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((168, 88, 58), r, 12)
            if frente:
                for y in (2, 6, 10):
                    for x in (2, 6, 10):
                        m[y:y + 3, x:x + 3, :3] = (52, 30, 22)
            else:
                for y in range(1, N, 3):
                    m[y, :, :3] *= 0.82
            if gasto:
                t.rachaduras(m, r, 2, (90, 50, 36))
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def bloco_de_concreto(frente):
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((144, 142, 136), r, 18)
            if frente:
                m[3:13, 2:7, :3] = (60, 58, 56)
                m[3:13, 9:14, :3] = (60, 58, 56)
            if gasto:
                t.rachaduras(m, r, 2, (90, 88, 84))
            return t.fim(m)
        return gerar

    def telha(nome, gasto):
        """A TELHA DE FIBROCIMENTO (a ondulada cinza): as ondas claras e escuras de 2 px; a gasta com o limo seco e as manchas."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((158, 156, 150), r, 8)
        for x in range(N):
            m[:, x, :3] *= 0.84 + 0.16 * math.sin(x * math.pi / 2)
        if gasto:
            t.manchas(m, r, 5, (90, 92, 76), (1.5, 3.5), 0.45)
        return t.fim(m)

    def bandeira(cor):
        """A BANDEIRINHA de papel de seda (a cor lisa, a dobra do barbante no alto); a gasta DESBOTADA (a cor quase branca) e manchada."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 8)
            m[0:2, :, :3] *= 0.85
            if gasto:
                m[..., :3] = m[..., :3] * 0.45 + np.array((228, 224, 212), float) * 0.55
                t.manchas(m, r, 3, (150, 140, 120), (1, 2.5), 0.4)
            return t.fim(m)
        return gerar

    def lenha(corte):
        """A LENHA: a casca escura com os veios em pé; o CORTE com os anéis claros e o miolo (seca, nunca queimada)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            if corte:
                m = t.base((176, 140, 96), r, 8)
                yy, xx = np.mgrid[0:N, 0:N]
                d = np.sqrt((yy - 7.5) ** 2 + (xx - 7.5) ** 2)
                m[(d.astype(int) % 3) == 0, :3] *= 0.8
                m[d > 6.5, :3] = (92, 66, 42)
            else:
                m = t.base((92, 68, 46), r, 14)
                for x in range(N):
                    if r.random() < 0.3:
                        m[:, x, :3] *= 0.75
            if gasto:
                m[..., :3] = m[..., :3] * 0.7 + np.array((128, 120, 108), float) * 0.3
                t.rachaduras(m, r, 2, (50, 40, 30))
            return t.fim(m)
        return gerar

    def pipoca(nome, gasto):
        """A PIPOCA que sobrou no fundo da caixa: os flocos brancos e amarelados, irregulares."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((214, 196, 150), r, 18)
        for _ in range(16):
            y, x = r.integers(0, N - 1), r.integers(0, N - 1)
            m[y:y + 2, x:x + 2, :3] = (236, 230, 210)
        if gasto:
            m[..., :3] = m[..., :3] * 0.7 + np.array((150, 130, 90), float) * 0.3
        return t.fim(m)

    def partitura(nome, gasto):
        """A PARTITURA: o papel claro com as duas pautas de 5 linhas e as notas (os pontos e as hastes); a gasta amarelada e manchada."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((232, 228, 214), r, 4)
        for base_y in (2, 9):
            for k in range(5):
                if base_y + k < N:
                    m[base_y + k, 1:15, :3] = (120, 116, 110)
            for x in range(2, 14, 3):
                y = base_y + r.integers(0, 4)
                m[y, x, :3] = (30, 30, 30)
                m[max(0, y - 3):y, x + 1, :3] = (40, 40, 40)
        if gasto:
            m[..., :3] = m[..., :3] * 0.8 + np.array((196, 170, 110), float) * 0.2
            t.manchas(m, r, 3, (150, 130, 90), (1, 2.5), 0.45)
        return t.fim(m)

    def colcha(fundo, desenho):
        """A COLCHA INFANTIL (a base 6: a variante da cama de solteiro): as estrelas amarelas no azul, os quadrados rosa e brancos, as listras
        verdes, brancas e amarelas; a gasta desbotada e manchada."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(fundo, r, 8)
            if desenho == "estrelas":
                for (cy, cx) in ((3, 3), (3, 11), (8, 7), (12, 2), (12, 12)):
                    m[cy, cx - 1:cx + 2, :3] = (230, 200, 70)
                    m[cy - 1:cy + 2, cx, :3] = (230, 200, 70)
            elif desenho == "quadrados":
                for y in range(N):
                    for x in range(N):
                        if (x // 4 + y // 4) % 2 == 0:
                            m[y, x, :3] = (230, 226, 218)
            else:
                for y in range(N):
                    k = (y // 3) % 3
                    m[y, :, :3] = ((90, 160, 96), (232, 228, 218), (226, 196, 76))[k]
            for y in range(N):
                for x in range(N):
                    if (x + y) % 2 == 0:
                        m[y, x, :3] *= 0.94
            if gasto:
                m[..., :3] = m[..., :3] * 0.75 + np.array((190, 180, 160), float) * 0.25
                t.manchas(m, r, 4, (90, 76, 56), (1.5, 3), 0.45)
            return t.fim(m)
        return gerar

    tex = {
        "d33_balcao_branco": t.metal((214, 214, 208)),
        "d33_inox": t.metal((180, 184, 186)),
        "d33_bandeja": t.metal((146, 150, 152)),
        "d33_forno_esmalte": t.metal((56, 56, 58)),
        "d33_refratario": tijolo((150, 84, 60)),
        "d33_pedra_do_forno": t.concreto((100, 94, 88)),
        "d33_assadeira": t.metal((94, 96, 98)),
        "d33_visor": liso((34, 38, 42)),
        "d33_blusa_branca": t.tecido((222, 220, 212)),
        "d33_maco": maco,
        "d33_formica_bege": t.plastico((214, 204, 178)),
        "d33_fio_vermelho": fio((190, 50, 44)),
        "d33_fio_azul": fio((50, 96, 190)),
        "d33_fio_amarelo": fio((224, 186, 56)),
        "d33_fio_verde": fio((64, 150, 76)),
        "d33_dentro_do_armario": liso((156, 146, 124)),
        "d33_rede_listrada": rede((226, 214, 180), ((176, 50, 44), (214, 170, 50), (60, 90, 160))),
        "d33_rede_verde": rede((228, 226, 216), ((60, 130, 76), (60, 130, 76))),
        "d33_tijolo": tijolo((158, 82, 58)),
        "d33_tijolo_rachado": tijolo((150, 80, 58), rachado=True),
        "d33_grelha": grelha,
        "d33_carvao": carvao,
        "d33_tambor_preto": t.metal((46, 44, 42)),
        "d33_bau_azul": bau((60, 100, 176), "estrela"),
        "d33_bau_rosa": bau((206, 120, 150), "bola"),
        "d33_bau_amarelo": bau((214, 182, 60), "quadrado"),
        "d33_bau_verde": bau((76, 150, 90), "estrela"),
        "d33_bau_dentro": liso((128, 100, 72)),
        "d33_bola_vermelha": bola((196, 52, 46)),
        "d33_bola_azul": bola((52, 96, 196)),
        "d33_bloco_vermelho": t.plastico((196, 52, 46)),
        "d33_bloco_amarelo": t.plastico((222, 186, 56)),
        "d33_bloco_azul": t.plastico((52, 96, 196)),
        "d33_bloco_verde": t.plastico((70, 156, 80)),
        "d33_xilofone": xilofone,
        "d33_eva": eva,
        "d33_eva_peca": t.plastico((60, 110, 200)),
        "d33_betoneira_laranja": t.metal((214, 116, 40)),
        "d33_betoneira_amarela": t.metal((222, 184, 46)),
        "d33_betoneira_vermelha": t.metal((176, 46, 40)),
        "d33_motor": t.metal((70, 96, 72)),
        "d33_massa": massa,
        "d33_entulho": entulho,
        "d33_saco_de_cimento": saco_de_cimento(False),
        "d33_saco_empedrado": saco_de_cimento(True),
        "d33_tijolo_baiano": tijolo_baiano(True),
        "d33_tijolo_baiano_lado": tijolo_baiano(False),
        "d33_bloco_de_concreto": bloco_de_concreto(True),
        "d33_bloco_de_concreto_lado": bloco_de_concreto(False),
        "d33_telha": telha,
        "d33_bandeira_vermelha": bandeira((200, 50, 46)),
        "d33_bandeira_amarela": bandeira((228, 196, 60)),
        "d33_bandeira_azul": bandeira((56, 100, 200)),
        "d33_bandeira_verde": bandeira((70, 160, 80)),
        "d33_bandeira_laranja": bandeira((230, 130, 50)),
        "d33_bandeira_branca": bandeira((234, 232, 224)),
        "d33_lenha": lenha(False),
        "d33_lenha_corte": lenha(True),
        "d33_carrinho_vermelho": t.metal((180, 46, 42)),
        "d33_carrinho_azul": t.metal((48, 96, 170)),
        "d33_pipoca": pipoca,
        "d33_partitura": partitura,
        "d33_colcha_estrelas": colcha((52, 80, 150), "estrelas"),
        "d33_colcha_quadrados": colcha((214, 130, 160), "quadrados"),
        "d33_colcha_listras": colcha((90, 160, 96), "listras"),
    }
    for nome_cor, cor in CORES_DAS_NOTAS:
        tex["d33_nota_" + nome_cor] = nota(cor, nome_cor)
    return tex


# ======================================================================================================== os auxiliares


def _B(g):
    return g.B


def _giro_x(angulo, cy, cz, cx=8):
    return decoracao3_3i._giro_x(angulo, cy, cz, cx)


def _giro_z(angulo, cx, cy, cz=8):
    return decoracao3_3i._giro_z(angulo, cx, cy, cz)


def _giro(angulo, cx=8, cz=8, cy=0):
    return decoracao3_3i._giro(angulo, cx, cz, cy)


def _mover(caixas, dx=0.0, dy=0.0, dz=0.0):
    """As mesmas caixas deslocadas (a origem do giro junto)."""
    novas = []
    for c in caixas:
        rot = None
        if c["rot"]:
            rot = dict(c["rot"])
            o = rot["origin"]
            rot["origin"] = [o[0] + dx, o[1] + dy, o[2] + dz]
        novas.append({**c, "de": [c["de"][0] + dx, c["de"][1] + dy, c["de"][2] + dz],
                      "ate": [c["ate"][0] + dx, c["ate"][1] + dy, c["ate"][2] + dz], "rot": rot})
    return novas


def _sem_giro(caixas, rot):
    """As caixas que ainda não têm giro, todas com o mesmo (o modelo inteiro inclinado)."""
    return [{**c, "rot": c["rot"] or rot} for c in caixas]


def roda(g, cx, cy, cz, raio, largura=1.5, mat="pneu"):
    """⚑ A RODA DE PÉ (a arte comum do pneu, a lista §4: o carrinho de mão, a betoneira e o carrinho ambulante): o anel de oito pedaços de
    pneu (os quatro retos e os quatro girados 45 graus em x), com o eixo em x, de largura 'largura' a partir de 'cx'; o cubo cromado no meio
    (o vão do aro mostra o cubo e o outro lado, como o pneu solto de hoje)."""
    B = g.B
    flanco = {"east": "pneu_flanco", "west": "pneu_flanco"}
    e = raio * 0.45
    # o meio lado do octógono regular (tan 22,5): os pedaços girados 45 graus chegam ao raio exato (nem acima nem abaixo do chão)
    a = raio * math.tan(math.radians(22.5))
    x0, x1 = cx, cx + largura
    caixas = [B((x0, cy + raio - e, cz - a), (x1, cy + raio, cz + a), mat, flanco),
              B((x0, cy - raio, cz - a), (x1, cy - raio + e, cz + a), mat, flanco),
              B((x0, cy - a, cz - raio), (x1, cy + a, cz - raio + e), mat, flanco),
              B((x0, cy - a, cz + raio - e), (x1, cy + a, cz + raio), mat, flanco)]
    for angulo in (45, -45):
        giro = {"origin": [x0, cy, cz], "axis": "x", "angle": angulo}
        caixas += [B((x0, cy + raio - e, cz - a), (x1, cy + raio, cz + a), mat, flanco, rot=giro),
                   B((x0, cy - raio, cz - a), (x1, cy - raio + e, cz + a), mat, flanco, rot=giro)]
    # o cubo e os dois raios em cruz (o aro: ligam o cubo ao pneu, nada solto dentro da roda)
    caixas += [B((x0 - 0.2, cy - 0.6, cz - 0.6), (x1 + 0.2, cy + 0.6, cz + 0.6), "cromado"),
               B((x0 + 0.3, cy - 0.3, cz - raio + e * 0.5), (x1 - 0.3, cy + 0.3, cz + raio - e * 0.5), "ferro_escuro"),
               B((x0 + 0.3, cy - raio + e * 0.5, cz - 0.3), (x1 - 0.3, cy + raio - e * 0.5, cz + 0.3), "ferro_escuro")]
    return caixas


def caixa_de_isopor(g, x0, y0, z0, x1, y1, z1, aberta=False, tampa_ao_lado=False):
    """⚑ A CAIXA DE ISOPOR (o desenho compartilhado da lista §4: o carrinho de picolé da 3D e a caixa_de_isopor da 4C): a caixa branca de
    parede grossa (1,2 px), a tampa de encaixe com a borda; ABERTA, o lado de dentro (o fundo e as paredes de dentro, mais escuros) e a tampa
    encostada atrás (ou caída ao lado: 'tampa_ao_lado')."""
    B = g.B
    p = 1.2
    dentro = "d3i_isopor_dentro"
    if not aberta:
        return [B((x0, y0, z0), (x1, y1 - 1, z1), "d3i_isopor"), B((x0 - 0.3, y1 - 1, z0 - 0.3), (x1 + 0.3, y1, z1 + 0.3), "d3i_isopor")]
    c = [B((x0, y0, z0), (x1, y0 + p, z1), "d3i_isopor", {"up": dentro}),
         B((x0, y0 + p, z0), (x1, y1 - 1, z0 + p), "d3i_isopor", {"south": dentro}),
         B((x0, y0 + p, z1 - p), (x1, y1 - 1, z1), "d3i_isopor", {"north": dentro}),
         B((x0, y0 + p, z0 + p), (x0 + p, y1 - 1, z1 - p), "d3i_isopor", {"east": dentro}),
         B((x1 - p, y0 + p, z0 + p), (x1, y1 - 1, z1 - p), "d3i_isopor", {"west": dentro})]
    if tampa_ao_lado:
        c.append(B((x0, 0, z0 - 1.6), (x1, 1, z0 - 0.2), "d3i_isopor", {"up": dentro}))
    else:
        c.append(B((x0 - 0.3, y1 - 1, z1), (x1 + 0.3, y1 - 1 + (z1 - z0) * 0.5, z1 + 1), "d3i_isopor", {"north": dentro},
                   rot=_giro_x(-22.5, y1 - 1, z1)))
    return c


def saco_empedrado(g, x0, y0, z0, comprido=7.0, largo=5.0, alto=3.0, mat="d33_saco_empedrado", giro=None):
    """⚑ O SACO EMPEDRADO (o desenho compartilhado da lista §4: o material de obra da 3D e os miúdos dos silos da 4A): o saco de cimento
    deitado que virou pedra (a caixa com as quinas desfeitas: o miolo inteiro e as beiradas mais baixas, o papel rasgado em placas na
    textura)."""
    B = g.B
    return [B((x0 + 0.4, y0, z0 + 0.4), (x0 + comprido - 0.4, y0 + alto, z0 + largo - 0.4), mat, rot=giro),
            B((x0, y0, z0 + 0.8), (x0 + comprido, y0 + alto - 0.6, z0 + largo - 0.8), mat, rot=giro),
            B((x0 + 0.8, y0, z0), (x0 + comprido - 0.8, y0 + alto - 0.6, z0 + largo), mat, rot=giro)]


# ======================================================================================================== o comércio


def _balcao_refrigerado(g, estado=0, ponta=0):
    """O BALCÃO REFRIGERADO (CO 8): o corpo branco com o rodapé, o leito de inox, a borda de trás do atendente, o vidro curvo da frente (o
    vidro inclinado 22,5 graus e o de cima); o estado (0 com as bandejas vazias, 1 sem elas, 2 o vidro estourado com os cacos no leito e no
    chão da frente, 3 a borracha da porta de trás pendurada) e a ponta (0 o módulo do meio, aberto dos dois lados para emendar, 1 a chapa no
    oeste, 2 no leste, 3 as duas)."""
    B = g.B
    oeste = ponta in (1, 3)
    leste = ponta in (2, 3)
    lados = tuple(f for f, fecha in (("west", oeste), ("east", leste)) if not fecha)
    vidro = "d3s_vidro_quebrado" if estado == 2 else "vidro"
    c = [B((0, 0, 3.5), (16, 1.5, 15.5), "ferro_escuro", sem=lados),
         B((0, 1.5, 2.5), (16, 9, 16), "d33_balcao_branco", sem=lados),
         B((0, 9, 3), (16, 9.4, 13.5), "d33_inox", sem=lados),
         B((0, 9, 13.5), (16, 11.5, 16), "d33_balcao_branco", sem=lados),
         B((0, 9, 2.5), (16, 16.4, 2.8), vidro, sem=lados, rot=_giro_x(22.5, 9, 2.5)),
         B((0, 15.6, 5.2), (16, 15.9, 13.5), vidro, sem=lados)]
    if estado == 0:
        for x0 in (1, 6, 11):
            c.append(B((x0, 9.4, 4.5), (x0 + 4, 10.1, 11.5), "d33_bandeja"))
    if estado == 2:
        # o vidro ESTOURADO: sem o vidro inteiro da frente e o de cima; os cacos que ficaram presos no caixilho (a faixa de baixo do vidro
        # da frente e duas pontas quebradas, no plano dele, giradas na mesma dobradiça) e os do leito e do chão da frente
        del c[4:6]
        giro = _giro_x(22.5, 9, 2.5)
        c += [B((0, 9, 2.5), (16, 11.2, 2.8), vidro, sem=lados, rot=giro), B((0, 11.2, 2.5), (3.5, 14.6, 2.8), vidro, sem=("east",), rot=giro),
              B((11.5, 11.2, 2.5), (16, 13.4, 2.8), vidro, sem=("west",), rot=giro),
              B((1, 9.4, 3.5), (15, 9.5, 13), "cacos", sem=("north", "south", "east", "west", "down")),
              B((1, 0, 0), (15, 0.1, 2.5), "cacos", sem=("north", "south", "east", "west", "down"))]
    if estado == 3:
        # a borracha solta pendurada do vidro de cima, caindo para o leste (o giro de -22,5 em z: a ponta solta desce)
        c.append(B((2, 12.2, 13.3), (12, 15.6, 13.5), "borracha", rot=_giro_z(-22.5, 2, 15.6, 13.4)))
    for x0, fecha in ((0, oeste), (15.4, leste)):
        if fecha:
            c += [B((x0, 0, 2.5), (x0 + 0.6, 11.5, 16), "d33_balcao_branco"), B((x0 + 0.1, 11.5, 5.4), (x0 + 0.5, 15.6, 13.5), "vidro")]
    return c


def variantes_do_refrigerado(g):
    return [(lambda e=e, p=p: _balcao_refrigerado(g, e, p)) for e in range(4) for p in range(4) if (e, p) != (0, 0)]


def _forno(g, aberta=None, pequeno=False, caida=False):
    """O FORNO DE LASTRO (CO 10), FRIO: o corpo de esmalte preto nos pés de ferro, as câmaras (três; o pequeno, uma) com a porta de inox e o
    puxador; por dentro (a porta aberta mostra), o refratário nas paredes e no teto, a pedra no chão da câmara. A porta aberta ('aberta': a
    câmara 0 de baixo, 1 do meio, 2 de cima) cai para a frente na dobradiça de baixo (deitada, presa nela); a assadeira vazia na do meio; a
    de cima CAÍDA ('caida'): a porta encostada na frente do forno, do chão até a porta de baixo."""
    B = g.B
    camaras = ((5, 15),) if pequeno else ((5, 11), (12, 18), (19, 25))
    topo = 16 if pequeno else 26
    lajes = (4, 14.6) if pequeno else (4, 11, 18, 25)
    c = [B((0.5, 0, 1.5), (2, 4, 3), "ferro_escuro"), B((14, 0, 1.5), (15.5, 4, 3), "ferro_escuro"),
         B((0.5, 0, 13.5), (2, 4, 15), "ferro_escuro"), B((14, 0, 13.5), (15.5, 4, 15), "ferro_escuro"),
         B((0, 4, 1), (1.5, topo, 16), "d33_forno_esmalte", {"east": "d33_refratario"}),
         B((14.5, 4, 1), (16, topo, 16), "d33_forno_esmalte", {"west": "d33_refratario"}),
         B((1.5, 4, 15), (14.5, topo, 16), "d33_forno_esmalte", {"north": "d33_refratario"})]
    for k, y in enumerate(lajes):
        y1 = topo if k == len(lajes) - 1 else y + 1
        c.append(B((1.5, y if k < len(lajes) - 1 else topo - 1, 1), (14.5, y1, 15), "d33_forno_esmalte",
                   {"up": "d33_pedra_do_forno" if k < len(lajes) - 1 else "d33_forno_esmalte", "down": "d33_refratario" if k > 0 else "d33_forno_esmalte"}))
    for k, (y0, y1) in enumerate(camaras):
        if aberta == k or (caida and k == len(camaras) - 1):
            if aberta == k:
                # a porta deitada na dobradiça de baixo (o pé da câmara), para a frente; o puxador embaixo dela; o visor na face de cima
                h = y1 - y0
                c += [B((1.5, y0 - 0.6, 1 - h), (14.5, y0, 1), "d33_inox"),
                      B((3, y0 - 1.1, 1 - h + 0.8), (13, y0 - 0.6, 1 - h + 1.4), "cromado"),
                      B((4, y0, 1 - h + 2.2), (12, y0 + 0.15, 0), "d33_visor")]
            if k == 1 and not pequeno:
                c.append(B((3, 12, 3), (13, 12.6, 12), "d33_assadeira"))
            continue
        # a porta fechada: o inox, o VISOR escuro (o vidro da câmara) e o puxador cromado em cima dele
        c += [B((1.5, y0, 0.4), (14.5, y1, 1), "d33_inox"), B((4, y0 + 1, 0.2), (12, y1 - 2.2, 0.4), "d33_visor"),
              B((3, y1 - 1.6, 0), (13, y1 - 1, 0.4), "cromado")]
    if caida:
        # a porta de cima encostada na frente: do chão, a 4,2 px para fora, até tocar a frente do forno (z = 0,4) na altura de 10 px
        h = 11.0
        z0 = 0.4 - h * math.sin(math.radians(22.5))
        c += [B((1.5, 0, z0 - 0.6), (14.5, h, z0), "d33_inox", rot=_giro_x(22.5, 0, z0)),
              B((4, 3, z0 - 0.8), (12, 8, z0 - 0.6), "d33_visor", rot=_giro_x(22.5, 0, z0)),
              B((3, 1, z0 - 1.0), (13, 1.6, z0 - 0.6), "cromado", rot=_giro_x(22.5, 0, z0))]
    return c


def variantes_do_forno(g):
    return [lambda: _forno(g, aberta=1), lambda: _forno(g, aberta=0), lambda: _forno(g, caida=True), lambda: _forno(g, pequeno=True),
            lambda: _forno(g, aberta=0, pequeno=True)]


def _manequim_desmontado(g, blusa="tecido_vermelho", braco=False, so_o_pe=False, contra_o_vidro=False):
    """O MANEQUIM DESMONTADO (CO 17; sem rosto, a cabeça lisa): o tronco deitado com a blusa, o quadril, a cabeça rolada longe; com o braço
    solto; só o pé com a haste; o tronco caído CONTRA A VIDRAÇA (a frente: o alto do tronco no plano dela, z = -7, e o pé no chão)."""
    B = g.B
    if so_o_pe:
        return [B((5, 0, 5), (11, 1, 11), "ferro_escuro"), B((7.5, 1, 7.5), (8.5, 10, 8.5), "cromado"), B((7, 9.5, 7), (9, 10.5, 9), "cromado")]
    if contra_o_vidro:
        h = 12.0
        z0 = PLANO_DO_LADO + h * math.sin(math.radians(45))
        giro = _giro_x(-45, 0, z0)
        return [B((4, 0, z0), (12, h - 3, z0 + 3), blusa, rot=giro), B((4.5, h - 3, z0), (11.5, h, z0 + 2.4), "manequim", rot=giro),
                B((10, 0, 9), (13, 3, 12), "manequim", rot=_giro(22.5, 11.5, 10.5)),
                B((5, 0, 5), (11, 1, 11), "ferro_escuro"), B((7.5, 1, 7.5), (8.5, 4, 8.5), "cromado")]
    c = [B((2.5, 0, 5), (8.5, 3, 11), blusa), B((8.5, 0, 5.5), (11, 2.6, 10.5), "manequim"), B((1.5, 0.6, 7.3), (2.5, 2.2, 8.7), "manequim"),
         B((12.5, 0, 10.5), (15.5, 3, 13.5), "manequim", rot=_giro(22.5, 14, 12))]
    if braco:
        c.append(B((9, 0, 1.5), (15, 1.5, 3), "manequim", rot=_giro(-22.5, 12, 2.25)))
    return c


def variantes_do_manequim(g):
    return [lambda: _manequim_desmontado(g, "tecido_azul"), lambda: _manequim_desmontado(g, "d33_blusa_branca"),
            lambda: _manequim_desmontado(g, "tecido_vermelho", braco=True), lambda: _manequim_desmontado(g, "tecido_azul", braco=True),
            lambda: _manequim_desmontado(g, "d33_blusa_branca", braco=True), lambda: _manequim_desmontado(g, so_o_pe=True),
            lambda: _manequim_desmontado(g, "tecido_vermelho", contra_o_vidro=True), lambda: _manequim_desmontado(g, "tecido_azul", contra_o_vidro=True)]


def _nota(g, x, z, cor, ang=0.0, y=0.0):
    """Uma nota no chão (a textura inteira na face de cima da caixa de 7 x 4 px: o resto da textura é vazado)."""
    giro = _giro(ang, x + 3.5, z + 2, y) if ang else None
    return g.B((x - 0.5, y, z - 2), (x + 7.5, y + 0.1, z + 6), "d33_nota_" + cor, sem=("north", "south", "east", "west", "down"),
               rot=giro, uvs={"up": [0, 0, 16, 16]})


def _cedulas(g, quantas):
    """As CÉDULAS ESPALHADAS (LA 22): as notas soltas no chão, de través e uma por cima da outra (0 poucas, 1 algumas, 2 muitas, cobrindo o
    chão), nas quatro cores; os MAÇOS empilhados (3); o maço aberto com as soltas (4); com a papelada (5)."""
    B = g.B
    cores = [c for c, _ in CORES_DAS_NOTAS]
    # o canto de cada nota (a nota de 7 x 4 px fica dentro do bloco: x até 8,5, z até 11,5)
    lugares = ((1, 2, 22.5), (7, 9, -45), (3, 10, 0), (8, 2, 45), (5, 6, -22.5), (0.5, 11, 45), (8.5, 11.5, 22.5), (6, 0.5, 0), (8, 6, -45),
               (2, 6, 45), (6.5, 11.5, -22.5), (8.5, 0.5, 22.5))
    c = []
    for k in range(quantas):
        x, z, ang = lugares[k % len(lugares)]
        c.append(_nota(g, x, z, cores[k % 4], ang, 0.02 * (k // len(lugares)) + 0.01 * k))
    return c


def _macos(g, aberto=False, papelada=False):
    B = g.B
    if papelada:
        return _cedulas(g, 4) + [B((1, 0, 1), (15, 0.25, 15), "papel", sem=("north", "south", "east", "west", "down"))]
    c = []
    if aberto:
        c += [B((5, 0, 5), (12, 1.6, 9), "d33_maco", {"up": "d33_nota_verde"}, uvs={"up": [0, 0, 16, 16]}),
              B((7.5, 0, 4.8), (8.5, 1.8, 9.2), "papel")]
        c += _cedulas(g, 5)
        return c
    for k, (x, z, y) in enumerate(((2, 3, 0), (9, 3, 0), (2, 9, 0), (9, 9, 0), (5.5, 6, 1.6))):
        cor = CORES_DAS_NOTAS[k % 4][0]
        c += [B((x, y, z), (x + 6, y + 1.6, z + 3.4), "d33_maco", {"up": "d33_nota_" + cor}, uvs={"up": [0, 0, 16, 16]}),
              B((x + 2.6, y, z - 0.1), (x + 3.4, y + 1.7, z + 3.5), "papel")]
    return c


def variantes_das_cedulas(g):
    return [lambda: _cedulas(g, 7), lambda: _cedulas(g, 24), lambda: _macos(g), lambda: _macos(g, aberto=True), lambda: _macos(g, papelada=True)]


# ======================================================================================================== a casa


def _armario_aereo(g, mat="d33_formica_bege", estado="fechado"):
    """O ARMÁRIO AÉREO (CO 29) na parede de trás (z = 16), no bloco de cima do piso, de 4 a 16 px (acima da torneira): a caixa de 7 px de
    fundo com as duas portas e os puxadores; uma porta PENDURADA (a da esquerda caída de lado, presa na dobradiça de cima); SEM AS PORTAS (o
    lado de dentro, a prateleira e a louça que ficou); DESPENCADO de um lado (o lado leste caído 3 px, a caixa girada na quina oeste, que
    segue presa na parede); CAÍDO NO CHÃO com os cacos (o desenho do chão)."""
    B = g.B
    dentro = "d33_dentro_do_armario"
    if estado == "caido":
        return [B((1, 0, 3), (15, 7, 15), mat, rot=_giro(22.5)), B((2, 7, 4), (14, 7.5, 14), mat, rot=_giro(22.5)),
                B((0, 0, 0), (16, 0.1, 16), "cacos", sem=("north", "south", "east", "west", "down")),
                B((10, 0, 1), (13, 1.2, 4), "louca", rot=_giro(45, 11.5, 2.5))]
    # o despencado é 0,6 px mais baixo (de 4,6 a 16): girado na quina de cima do oeste, a quina de baixo do leste fica acima do pé do bloco
    y0 = 4.6 if estado == "despencado" else 4.0
    caixa = [B((1, y0, 9), (15, y0 + 1, 16), mat, {"up": dentro}), B((1, 15, 9), (15, 16, 16), mat, {"down": dentro}),
             B((1, y0 + 1, 9), (2, 15, 16), mat, {"east": dentro}), B((14, y0 + 1, 9), (15, 15, 16), mat, {"west": dentro}),
             B((2, y0 + 1, 15.4), (14, 15, 16), dentro), B((2, 9.6, 9.5), (14, 10.2, 15.4), mat, {"up": dentro})]
    portas = []
    if estado in ("fechado", "despencado"):
        portas = [B((1.2, y0 + 0.2, 8.4), (7.9, 15.8, 9), mat), B((8.1, y0 + 0.2, 8.4), (14.8, 15.8, 9), mat),
                  B((6.6, 6, 8), (7.2, 9, 8.4), "cromado"), B((8.8, 6, 8), (9.4, 9, 8.4), "cromado")]
    elif estado == "pendurada":
        # a porta do oeste presa só na dobradiça de cima (a quina de cima do oeste): caída de lado 22,5 graus, na frente da caixa
        portas = [B((8.1, 4.2, 8.4), (14.8, 15.8, 9), mat), B((8.8, 6, 8), (9.4, 9, 8.4), "cromado"),
                  B((1.2, 9.2, 8.4), (7.9, 15.8, 9), mat, rot=_giro_z(-22.5, 1.2, 15.8, 8.7))]
    louca = []
    if estado in ("sem_portas", "sem_portas_madeira"):
        louca = [B((3, 5, 11), (6, 8, 14), "louca"), B((9, 5, 12), (12, 6, 15), "louca"), B((4, 10.2, 11.5), (7, 13, 14.5), "louca")]
    c = caixa + portas + louca
    if estado == "despencado":
        # a quina de cima do oeste segue presa na parede (o giro nela, em z): o lado leste desce 5,4 px, sem sair do bloco (o fundo, z = 16,
        # segue na parede: o giro em z não o tira dela)
        c = _sem_giro(c, _giro_z(-22.5, 1, 16, 12.5))
    return c


def variantes_do_armario(g):
    return [lambda: _armario_aereo(g, "madeira_clara"), lambda: _armario_aereo(g, estado="pendurada"),
            lambda: _armario_aereo(g, estado="sem_portas"), lambda: _armario_aereo(g, "madeira_clara", "sem_portas"),
            lambda: _armario_aereo(g, estado="despencado"), lambda: _armario_aereo(g, estado="caido")]


def _cadeira_de_fio(g, fio="d33_fio_vermelho", so_a_armacao=False):
    """A CADEIRA DE FIO (CO 37): o quadro de tubo de ferro (as pernas, o assento, os braços e o encosto inclinado para trás), a trama de fio
    de plástico colorido no assento e no encosto (vazada entre os fios); só a armação, sem o fio."""
    B = g.B
    t = "ferro_escuro"
    giro = _giro_x(22.5, 7, 11.5)
    c = []
    for x in (2, 13):
        c += [B((x, 0, 3), (x + 1, 6, 4), t), B((x, 0, 11), (x + 1, 6, 12), t), B((x, 7, 3.5), (x + 1, 10.5, 4.5), t),
              B((x, 10.5, 3.5), (x + 1, 11.5, 12), t)]
    c += [B((2, 6, 3), (14, 7, 4), t), B((2, 6, 11), (14, 7, 12), t), B((2, 6, 4), (3, 7, 11), t), B((13, 6, 4), (14, 7, 11), t),
          B((2, 7, 11), (3, 18, 12), t, rot=giro), B((13, 7, 11), (14, 18, 12), t, rot=giro), B((2, 17, 11), (14, 18, 12), t, rot=giro)]
    if not so_a_armacao:
        c += [B((3, 6.4, 4), (13, 6.6, 11), fio, sem=("north", "south", "east", "west")),
              B((3, 7, 11.4), (13, 17, 11.6), fio, rot=giro, sem=("east", "west", "up", "down"))]
    return c


def variantes_da_cadeira_de_fio(g):
    return [lambda: _cadeira_de_fio(g, "d33_fio_azul"), lambda: _cadeira_de_fio(g, "d33_fio_amarelo"), lambda: _cadeira_de_fio(g, "d33_fio_verde"),
            lambda: _cadeira_de_fio(g, so_a_armacao=True)]


# a rede: o gancho na parede do oeste (x = 0) a 26 px, a corda a 45 graus até o punho, o pano descendo até o meio (y 11,25 em x = 16)
REDE_NO_MEIO = 11.0


def _rede(g, pano="d33_rede_listrada", parte="ponta"):
    """A REDE DE DORMIR (CO 38) de parede a parede, pedaço a pedaço (o modelo corre em x; o lado oeste é o da parede do gancho): a PONTA (o
    gancho de ferro encostado na parede, x = 0, a corda a 45 graus até o punho, o pano descendo até o meio); o MEIO (a barriga, deitada); o
    meio RASGADO (o rasgo com as abas penduradas); a ponta SOLTA (a outra ponta caiu: o pano desce do punho até o chão e deita); o PANO NO
    CHÃO; o MONTE (a rede caída)."""
    B = g.B
    corda = "d3s_corda"
    if parte == "chao":
        return [B((0, 0, 3), (16, 0.5, 13), pano), B((3, 0.5, 4), (9, 1.2, 9), pano), B((10, 0.5, 8), (14, 1, 12), pano)]
    if parte == "monte":
        return [B((3, 0, 3), (13, 3, 13), pano), B((4.5, 3, 5), (11, 4.5, 11), pano), B((1, 0, 7), (4, 0.8, 9), corda),
                B((12, 0, 2), (15, 0.8, 4), corda)]
    if parte in ("meio", "rasgado"):
        if parte == "rasgado":
            return [B((0, REDE_NO_MEIO, 3), (6, REDE_NO_MEIO + 0.5, 13), pano), B((10, REDE_NO_MEIO, 3), (16, REDE_NO_MEIO + 0.5, 13), pano),
                    B((6, REDE_NO_MEIO - 3, 4), (6.5, REDE_NO_MEIO, 9), pano, rot=_giro_z(22.5, 6, REDE_NO_MEIO, 6.5)),
                    B((9.5, REDE_NO_MEIO - 2.5, 8), (10, REDE_NO_MEIO, 12), pano, rot=_giro_z(-22.5, 10, REDE_NO_MEIO, 10))]
        return [B((0, REDE_NO_MEIO, 3), (16, REDE_NO_MEIO + 0.5, 13), pano)]
    c = [B((0, 25, 7), (1.2, 27, 9), "ferro_escuro"), B((0.5, 25.5, 7.5), (9, 26.5, 8.5), corda, rot=_giro_z(-45, 0.5, 26, 8)),
         B((5.6, 19, 6.5), (7.4, 21, 9.5), corda)]
    if parte == "solta":
        c += [B((6, 0.5, 3.5), (6.5, 19.5, 12.5), pano), B((6.5, 0, 3), (16, 0.5, 13), pano)]
        return c
    c += [B((6.5, 19.7, 3), (17.5, 20.2, 13), pano, rot=_giro_z(-45, 6.5, 20, 8)),
          B((14, 11.95, 3), (16.061, 12.45, 13), pano, rot=_giro_z(-22.5, 14, 12.2, 8))]
    # o encontro com o meio: o pano chega a y 11,25 em x = 16; o pedaço deitado liga o fim do pano ao meio
    c.append(B((15.2, REDE_NO_MEIO, 3), (16, REDE_NO_MEIO + 0.5, 13), pano))
    return c


def variantes_da_rede(g):
    return [lambda: _rede(g, parte="meio"), lambda: _rede(g, parte="rasgado"), lambda: _rede(g, "d33_rede_verde"),
            lambda: _rede(g, "d33_rede_verde", "meio"), lambda: _rede(g, parte="solta"), lambda: _rede(g, parte="chao"),
            lambda: _rede(g, parte="monte")]


def _churrasqueira_de_alvenaria(g, tijolo="d33_tijolo", grelha=True, espeto=False, pre_moldada=False):
    """A CHURRASQUEIRA DE ALVENARIA (CO 39), FRIA: a base de tijolo com a boca da fornalha (o lado de dentro de tijolo, o carvão e a cinza
    frios no chão dela), a grelha nas paredes, o tampo de concreto, a coifa e a chaminé até 28 px; sem a grelha; com o espeto e a grelha
    largados no tampo; a PRÉ-MOLDADA (o concreto, a chaminé mais baixa)."""
    B = g.B
    mat = "concreto" if pre_moldada else tijolo
    topo = 26 if pre_moldada else 28
    c = [B((1, 0, 3), (3, 10, 16), mat), B((13, 0, 3), (15, 10, 16), mat), B((3, 0, 14), (13, 10, 16), mat), B((3, 0, 3), (13, 3, 14), mat),
         B((3.5, 3, 4), (12.5, 3.6, 13.5), "d33_carvao"), B((1, 10, 2.5), (15, 11.5, 16), "concreto"),
         B((1, 11.5, 6), (2.5, 20, 16), mat), B((13.5, 11.5, 6), (15, 20, 16), mat), B((2.5, 11.5, 14.5), (13.5, 20, 16), mat),
         B((1, 16, 5), (15, 20, 6.5), mat), B((1, 20, 5), (15, 21, 16), "concreto"), B((5, 21, 9), (11, topo - 1, 15), mat),
         B((4.5, topo - 1, 8.5), (11.5, topo, 15.5), "concreto")]
    if grelha:
        c.append(B((3, 7, 3.5), (13, 7.4, 13.8), "d33_grelha", sem=("north", "south", "east", "west")))
    if espeto:
        c += [B((3, 11.5, 3), (12, 11.9, 9), "d33_grelha", sem=("north", "south", "east", "west"), rot=_giro(22.5, 7.5, 6, 11.5)),
              B((2, 11.5, 10), (14, 12, 10.5), "cromado", rot=_giro(-22.5, 8, 10.25, 11.5)),
              B((3, 11.5, 12), (14, 12, 12.5), "cromado")]
    return c


def _churrasqueira_desmoronada(g):
    B = g.B
    return [B((1, 0, 3), (3, 6, 16), "d33_tijolo_rachado"), B((13, 0, 3), (15, 9, 16), "d33_tijolo_rachado"),
            B((3, 0, 14), (13, 7, 16), "d33_tijolo_rachado"), B((3, 0, 3), (13, 4, 14), "d33_entulho"),
            B((5, 4, 6), (9, 6, 8), "d33_tijolo_rachado", rot=_giro(22.5, 7, 7, 4)), B((9, 4, 9), (13, 5.5, 11), "d33_tijolo_rachado"),
            B((3.5, 0, 0.5), (7.5, 2, 2.5), "d33_tijolo_rachado", rot=_giro(-22.5, 5.5, 1.5)), B((9, 0, 0), (13, 1, 2.6), "d33_carvao")]


def _meio_tambor(pz, py, deitado):
    """O PERFIL DO MEIO TAMBOR (o corte no plano z-y do tambor de 200 L cortado ao meio no comprido, o eixo em x): o fundo, as duas
    diagonais de 45 graus e os dois lados, as chapas de 0,6 px, a boca de 9,2 px; e as duas tampas das pontas (o octógono em degraus). De pé
    ('deitado' falso): a boca para cima, o pivô (pz, py) no meio da boca. Deitado de lado: o mesmo perfil girado 90 graus no x (a boca para o
    norte, o fundo para o sul), o pivô no meio da boca. Devolve as caixas do perfil (z0, y0, z1, y1, giro) e as das tampas (z0, y0, z1, y1)."""
    r = 4.6
    t = r * math.tan(math.radians(22.5))
    # a diagonal com a face de fora na linha do octógono (o meio 0,3 px para dentro, na normal)
    d = (r + t) / 2
    e = 0.3 / math.sqrt(2)
    perfil = [(0.0, -r + 0.3, 2 * t, 0.6, 0), (-r + 0.3, -t / 2, 0.6, t, 0), (r - 0.3, -t / 2, 0.6, t, 0),
              (-d + e, -d + e, math.hypot(r - t, r - t), 0.6, 45), (d - e, -d + e, math.hypot(r - t, r - t), 0.6, -45)]
    tampas = [(-t, -r + 0.6, t, 0.0), (-r + 0.6, -t, r - 0.6, 0.0)]
    caixas = []
    for cz, cy, lz, ly, ang in perfil:
        if deitado:
            # +y vai para -z e +z vai para +y (a boca para o norte): o comprido troca de eixo (z por y) e o giro fica o mesmo
            cz, cy, lz, ly = -cy, cz, ly, lz
        caixas.append((pz + cz - lz / 2, py + cy - ly / 2, pz + cz + lz / 2, py + cy + ly / 2, ang))
    tps = []
    for z0, y0, z1, y1 in tampas:
        if deitado:
            z0, y0, z1, y1 = -y1, z0, -y0, z1
        tps.append((pz + z0, py + y0, pz + z1, py + y1))
    return caixas, tps


def _churrasqueira_de_tambor(g, tombada=False):
    """A DE TAMBOR (o meio tambor de 200 L deitado no comprido, a boca para cima, nos quatro pés de ferro; o carvão frio no fundo, a grelha
    na boca, a alça na tampa); a TOMBADA (o meio tambor caído de lado no chão, a boca para a frente: o carvão e a cinza derramados na frente,
    a grelha caída no chão, os pés para trás)."""
    B = g.B
    c = []
    if tombada:
        pz, py = 4.6, 4.6
    else:
        pz, py = 8.0, 11.6
    perfil, tampas = _meio_tambor(pz, py, tombada)
    for z0, y0, z1, y1, ang in perfil:
        c.append(B((2, y0, z0), (14, y1, z1), "d33_tambor_preto", rot=_giro_x(ang, (y0 + y1) / 2, (z0 + z1) / 2) if ang else None))
    for z0, y0, z1, y1 in tampas:
        c += [B((1.5, y0, z0), (2, y1, z1), "d33_tambor_preto"), B((14, y0, z0), (14.5, y1, z1), "d33_tambor_preto")]
    if tombada:
        # o carvão e a cinza derramados na frente da boca, a grelha caída no chão, os pés deitados atrás
        c += [B((3, 0, 0.4), (13, 0.6, 4.6), "d33_carvao"), B((2.5, 0.6, 1), (12.5, 0.9, 4.2), "d33_grelha", sem=("north", "south", "east", "west")),
              B((3, 0, 9.2), (4, 1, 15.5), "ferro_escuro"), B((12, 0, 9.2), (13, 1, 15.5), "ferro_escuro")]
        return c
    for x in (2.5, 12.5):
        for z in (6.4, 8.6):
            c.append(B((x, 0, z), (x + 1, 7.05, z + 1), "ferro_escuro"))
    c += [B((2.4, 7.6, 6.2), (13.6, 8.3, 9.8), "d33_carvao"),
          B((2.4, 11.0, 4.0), (13.6, 11.3, 12.0), "d33_grelha", sem=("north", "south", "east", "west")),
          B((14.5, 9.5, 7.2), (15.5, 10.5, 8.8), "ferro_escuro")]
    return c


def _churrasqueira_de_ferro(g, tombada=False):
    """A DE FERRO (a caixinha quadrada nos pés finos, o carvão frio e a grelha); a TOMBADA (de pernas para o ar no chão)."""
    B = g.B
    c = []
    for x, z in ((3.5, 4.5), (11.5, 4.5), (3.5, 10.5), (11.5, 10.5)):
        c.append(B((x, 0, z), (x + 1, 9, z + 1), "ferro_escuro"))
    c += [B((3, 9, 4), (13, 10, 12), "ferro_escuro"), B((3, 10, 4), (13, 13, 4.8), "ferro_escuro"), B((3, 10, 11.2), (13, 13, 12), "ferro_escuro"),
          B((3, 10, 4.8), (3.8, 13, 11.2), "ferro_escuro"), B((12.2, 10, 4.8), (13, 13, 11.2), "ferro_escuro"),
          B((3.8, 10, 4.8), (12.2, 10.6, 11.2), "d33_carvao"), B((3.5, 12.6, 4.5), (12.5, 13, 11.5), "d33_grelha", sem=("north", "south", "east", "west"))]
    if tombada:
        # de pernas para o ar: a caixa emborcada no chão (a boca para baixo, o fundo em cima), os pés tortos para cima, o carvão derramado
        c = [B((3, 0, 4), (13, 3, 4.8), "ferro_escuro"), B((3, 0, 11.2), (13, 3, 12), "ferro_escuro"), B((3, 0, 4.8), (3.8, 3, 11.2), "ferro_escuro"),
             B((12.2, 0, 4.8), (13, 3, 11.2), "ferro_escuro"), B((3, 3, 4), (13, 4, 12), "ferro_escuro")]
        for x, z in ((3.5, 4.5), (11.5, 4.5), (3.5, 10.5), (11.5, 10.5)):
            c.append(B((x, 4, z), (x + 1, 6, z + 1), "ferro_escuro"))
        return c + [B((1, 0, 1), (6, 0.5, 4), "d33_carvao"), B((10, 0, 12.5), (15, 0.5, 15), "d33_carvao")]
    return c


def variantes_da_churrasqueira(g):
    return [lambda: _churrasqueira_de_alvenaria(g, "d33_tijolo_rachado", grelha=False), lambda: _churrasqueira_desmoronada(g),
            lambda: _churrasqueira_de_alvenaria(g, pre_moldada=True), lambda: _churrasqueira_de_tambor(g),
            lambda: _churrasqueira_de_tambor(g, tombada=True), lambda: _churrasqueira_de_ferro(g), lambda: _churrasqueira_de_ferro(g, tombada=True),
            lambda: _churrasqueira_de_alvenaria(g, grelha=False, espeto=True)]


CORES_DO_BAU = ("azul", "rosa", "amarelo", "verde")


def _bau_de_brinquedos(g, cor="azul", aberto=False, cheio=False):
    """O BAÚ DE BRINQUEDOS (CO 34): a caixa pintada com os bichinhos, a tampa; ABERTO (a tampa em pé na dobradiça de trás, encostada; o lado
    de dentro de madeira), com os brinquedos amontoados dentro ('cheio') ou vazio."""
    B = g.B
    mat = "d33_bau_" + cor
    dentro = "d33_bau_dentro"
    if not aberto:
        # o fecho encostado na frente da caixa (z de 3,6 a 4: a frente é z = 4)
        return [B((2, 0, 4), (14, 8.5, 14), mat), B((1.6, 8.5, 3.6), (14.4, 9.5, 14.4), mat), B((7, 6, 3.6), (9, 7.5, 4), "cromado")]
    c = [B((2, 0, 4), (14, 1, 14), mat, {"up": dentro}), B((2, 1, 4), (14, 8.5, 5), mat, {"south": dentro}),
         B((2, 1, 13), (14, 8.5, 14), mat, {"north": dentro}), B((2, 1, 5), (3, 8.5, 13), mat, {"east": dentro}),
         B((13, 1, 5), (14, 8.5, 13), mat, {"west": dentro}),
         # a tampa em pé, presa na dobradiça de trás (o pé dela entra meio px na parede de trás: encosta de verdade)
         B((1.6, 8, 13.6), (14.4, 18.3, 14.6), mat, {"north": dentro})]
    if cheio:
        c += [B((3.5, 1, 6), (6.5, 4, 9), "d33_bloco_vermelho"), B((7, 1, 6.5), (10, 3, 9.5), "d33_bloco_azul"),
              B((10, 1, 9), (12.5, 3.5, 12), "d33_bloco_amarelo"), B((4, 1, 9.5), (8, 5, 12.5), "d33_bola_vermelha"),
              B((7.5, 3, 7), (10.5, 6, 10), "d33_bloco_verde"), B((3.5, 4, 6.5), (6, 6, 8.5), "d33_bloco_amarelo")]
    return c


def variantes_do_bau(g):
    v = [(lambda cor=cor: _bau_de_brinquedos(g, cor)) for cor in CORES_DO_BAU[1:]]
    v += [(lambda cor=cor: _bau_de_brinquedos(g, cor, True, True)) for cor in CORES_DO_BAU]
    v += [(lambda cor=cor: _bau_de_brinquedos(g, cor, True)) for cor in CORES_DO_BAU]
    return v


def _bola(g, cor, x=5, z=5):
    B = g.B
    m = "d33_bola_" + cor
    return [B((x, 0.2, z + 1), (x + 6, 5.8, z + 5), m), B((x + 1, 0.2, z), (x + 5, 5.8, z + 6), m), B((x + 1, 0, z + 1), (x + 5, 6, z + 5), m)]


def _blocos(g):
    B = g.B
    return [B((2, 0, 3), (5, 3, 6), "d33_bloco_vermelho"), B((2.3, 3, 3.3), (4.7, 5.4, 5.7), "d33_bloco_azul"),
            B((8, 0, 9), (11, 3, 12), "d33_bloco_amarelo", rot=_giro(22.5, 9.5, 10.5)), B((11, 0, 3), (13.5, 2.5, 5.5), "d33_bloco_verde")]


def _carrinho_e_xilofone(g):
    B = g.B
    return [B((2, 1, 3), (8, 3, 6), "plastico_vermelho"), B((3, 3, 3.5), (6, 4.5, 5.5), "plastico_vermelho"),
            B((2.5, 0, 2.5), (3.5, 1.5, 3), "borracha"), B((6.5, 0, 2.5), (7.5, 1.5, 3), "borracha"),
            B((2.5, 0, 6), (3.5, 1.5, 6.5), "borracha"), B((6.5, 0, 6), (7.5, 1.5, 6.5), "borracha"),
            B((8, 0, 9), (15, 1, 14), "d33_xilofone", rot=_giro(-22.5, 11.5, 11.5))]


def _tapete_de_eva(g, faltando=False):
    B = g.B
    if not faltando:
        return [B((0, 0, 0), (16, 0.6, 16), "d33_eva")]
    return [B((0, 0, 0), (16, 0.6, 8), "d33_eva", uvs={"up": [0, 0, 16, 8]}),
            B((0, 0, 8), (8, 0.6, 16), "d33_eva", uvs={"up": [0, 8, 8, 16]}),
            B((10, 0, 9), (15, 0.6, 14), "d33_eva_peca", rot=_giro(22.5, 12.5, 11.5))]


def variantes_dos_brinquedos(g):
    return [lambda: _bola(g, "azul"), lambda: _blocos(g), lambda: _carrinho_e_xilofone(g), lambda: _tapete_de_eva(g),
            lambda: _tapete_de_eva(g, True), lambda: _bola(g, "vermelha", 9, 1) + _blocos(g)[:2], lambda: _carrinho_e_xilofone(g)[:6] + _bola(g, "azul", 8, 8)]


def _mesinha(g, tampo="plastico_vermelho", pes="plastico_amarelo"):
    """A MESINHA INFANTIL de plástico: o tampo com a borda e os quatro pés grossos."""
    B = g.B
    c = [B((2, 9, 2), (14, 10, 14), tampo), B((2.5, 8.5, 2.5), (13.5, 9, 13.5), tampo)]
    for x, z in ((2.5, 2.5), (11.5, 2.5), (2.5, 11.5), (11.5, 11.5)):
        c.append(B((x, 0, z), (x + 2, 8.5, z + 2), pes))
    return c


def variantes_da_mesinha(g):
    return [lambda: _mesinha(g, "plastico_azul", "plastico_branco"), lambda: _mesinha(g, "plastico_amarelo", "plastico_verde")]


# ======================================================================================================== a obra


def _betoneira(g, tinta="d33_betoneira_laranja", boca="cima", motor=True):
    """A BETONEIRA PARADA (LA 1): o chassi nas duas rodas de trás e no pé da frente, o garfo em U, o tambor (o cilindro de oito lados) com a
    boca de lado, a massa empedrada dentro (o lado de dentro da boca), o motor na lateral; de BOCA PARA CIMA (inclinada para a frente e para
    cima, 45 graus), de BOCA PARA BAIXO (o monte de massa empedrada no chão da frente, debaixo da boca); sem o motor."""
    B = g.B
    c = [B((2, 4, 3), (14, 5, 13), "ferro_escuro"), B((7, 0, 2.5), (9, 4, 4.5), "ferro_escuro"),
         B((3, 5, 7), (4, 13, 9), "ferro_escuro"), B((12, 5, 7), (13, 13, 9), "ferro_escuro"),
         B((4, 11.5, 7.4), (12, 12.5, 8.6), "ferro_escuro")]
    c += roda(g, 0.5, 3.5, 11.5, 3.5) + roda(g, 14, 3.5, 11.5, 3.5)
    # o tambor de pé (o eixo em y), com a boca no alto (de boca para cima, girado -45 graus: a boca para a frente e para cima) ou no pé (de
    # boca para baixo, girado 45 graus: a boca para a frente e para baixo); o giro só vai a 45 graus, então a boca muda de ponta no desenho
    ang = -45 if boca == "cima" else 45
    giro = _giro_x(ang, 15, 8)
    tambor = decoracao3_fora._cil_y(g, 8, 8, 9, 10, 20, tinta, rot=giro)
    if boca == "cima":
        anel = decoracao3_3i._moldura(g, 5.2, 20, 5.2, 10.8, 22, 10.8, tinta, e=1.0)
        massa = [B((6.2, 20, 6.2), (9.8, 20.4, 9.8), "d33_massa", rot=giro)]
    else:
        anel = decoracao3_3i._moldura(g, 5.2, 8, 5.2, 10.8, 10, 10.8, tinta, e=1.0)
        massa = [B((6.2, 9.6, 6.2), (9.8, 10, 9.8), "d33_massa", rot=giro)]
    anel = _sem_giro(anel, giro)
    c += tambor + anel + massa
    if motor:
        c += [B((13, 5, 2), (16, 9, 6), "d33_motor"), B((14, 9, 3), (15, 10, 5), "ferro_escuro"), B((13, 12.5, 7.5), (16, 13.5, 8.5), "cromado")]
    if boca == "baixo":
        c += [B((4, 0, 0.5), (12, 2.5, 6), "d33_massa"), B((5.5, 2.5, 1.5), (10.5, 4, 5), "d33_massa")]
    return c


def _betoneira_tombada(g):
    """A BETONEIRA TOMBADA (o chassi caído de lado no chão, a panela solta rolada ao lado, de boca para o lado)."""
    B = g.B
    # o chassi e o garfo deitados no chão, o motor de lado; a panela solta deitada (o cilindro de oito lados com o eixo em x), a boca no
    # oeste com a massa empedrada dentro (a face de dentro)
    tinta = "d33_betoneira_laranja"
    return [B((2, 0, 1), (14, 1, 7), "ferro_escuro"), B((3, 1, 2), (11, 2, 4), "ferro_escuro"), B((13, 0, 1), (16, 4, 5), "d33_motor"),
            B((1, 0.9, 8), (10, 7.1, 16), tinta, {"west": "d33_massa"}), B((1, 0, 8.9), (10, 8, 15.1), tinta, {"west": "d33_massa"}),
            B((10, 1.5, 9.5), (11.5, 6.5, 14.5), tinta)]


def variantes_da_betoneira(g):
    return [lambda: _betoneira(g, "d33_betoneira_amarela"), lambda: _betoneira(g, "d33_betoneira_vermelha"),
            lambda: _betoneira(g, boca="baixo"), lambda: _betoneira(g, "d33_betoneira_amarela", "baixo"), lambda: _betoneira_tombada(g),
            lambda: _betoneira(g, motor=False), lambda: _betoneira(g, "d33_betoneira_vermelha", "baixo", motor=False)]


def _carrinho_de_mao(g, carga=None, roda_=True, garfo_no_chao=False):
    """O CARRINHO DE MÃO (CO 16; a roda na frente, as alças atrás): a caçamba de chapa galvanizada (as paredes e o fundo: o lado de dentro
    à mostra), o garfo da roda, os pés de trás, as alças com as manoplas; a carga: o entulho, a massa empedrada, o saco de cimento; sem a roda
    (o garfo apoiado no chão)."""
    B = g.B
    gal = "d3a_galvanizado"
    c = [B((3, 4, 1), (13, 4.8, 11), gal), B((3, 4.8, 1), (13, 9, 1.8), gal), B((3, 4.8, 10.2), (13, 9, 11), gal),
         B((3, 4.8, 1.8), (3.8, 9, 10.2), gal), B((12.2, 4.8, 1.8), (13, 9, 10.2), gal),
         B((3.5, 4.5, 9), (4.5, 5.5, 16), "ferro_escuro"), B((11.5, 4.5, 9), (12.5, 5.5, 16), "ferro_escuro"),
         B((3.3, 4.3, 13), (4.7, 5.7, 16), "borracha"), B((11.3, 4.3, 13), (12.7, 5.7, 16), "borracha"),
         B((4, 0, 9), (5, 4.5, 10), "ferro_escuro"), B((11, 0, 9), (12, 4.5, 10), "ferro_escuro"),
         B((6.5, 2 if not garfo_no_chao else 0, 1.5), (7.2, 4.5, 3), "ferro_escuro"), B((8.8, 2 if not garfo_no_chao else 0, 1.5), (9.5, 4.5, 3), "ferro_escuro")]
    if roda_:
        c += roda(g, 7.2, 3, 2.2, 3, 1.6)
    if carga == "entulho":
        c += [B((3.8, 4.8, 1.8), (12.2, 8, 10.2), "d33_entulho"), B((5, 8, 3), (9, 9.5, 7), "d33_entulho")]
    elif carga == "massa":
        c.append(B((3.8, 4.8, 1.8), (12.2, 7.5, 10.2), "d33_massa"))
    elif carga == "saco":
        c.append(B((4.5, 4.8, 3), (11.5, 8, 9.5), "d33_saco_de_cimento", rot=_giro(22.5, 8, 6.25, 4.8)))
    return c


def _girado_x(c, ang, oy, oz):
    """Os 8 cantos da caixa girada em x (graus; a regra do jogo) no quadro do modelo: o maior z e o menor y dela."""
    t = math.radians(ang)
    zs, ys = [], []
    for y in (c["de"][1], c["ate"][1]):
        for z in (c["de"][2], c["ate"][2]):
            dy, dz = y - oy, z - oz
            ys.append(oy + dy * math.cos(t) - dz * math.sin(t))
            zs.append(oz + dy * math.sin(t) + dz * math.cos(t))
    return max(zs), min(ys)


def _carrinho_encostado(g):
    """O CARRINHO DE MÃO ENCOSTADO DE PÉ: o desenho de pé (sem a roda) girado 45 graus no eixo da roda, deslocado para que a ponta das alças
    encoste NA parede de trás (z = 16, exato: a conta abaixo), e a roda de pé no eixo (o anel inteiro, no chão)."""
    sem_roda = _carrinho_de_mao(g, roda_=False)
    # o z mais fundo do desenho girado, com o eixo na roda (y 3, z 2,2): o deslocamento leva esse z a 16
    fundo = max(_girado_x(c, -45, 3, 2.2)[0] for c in sem_roda)
    dz = 16 - fundo
    caixas = _sem_giro(_mover(sem_roda, dz=dz), _giro_x(-45, 3, 2.2 + dz))
    return caixas + roda(g, 7.2, 3, 2.2 + dz, 3, 1.6)


def _carrinho_de_cabeca_para_baixo(g):
    """DE CABEÇA PARA BAIXO: a caçamba emborcada no chão (a boca para baixo, o fundo para cima), a roda no alto da frente, as alças no chão."""
    B = g.B
    gal = "d3a_galvanizado"
    c = [B((3, 4.2, 1), (13, 5, 11), gal), B((3, 0, 1), (13, 4.2, 1.8), gal), B((3, 0, 10.2), (13, 4.2, 11), gal),
         B((3, 0, 1.8), (3.8, 4.2, 10.2), gal), B((12.2, 0, 1.8), (13, 4.2, 10.2), gal),
         B((3.5, 0, 9), (4.5, 1, 16), "ferro_escuro"), B((11.5, 0, 9), (12.5, 1, 16), "ferro_escuro"),
         B((4, 5, 9), (5, 9, 10), "ferro_escuro"), B((11, 5, 9), (12, 9, 10), "ferro_escuro"),
         B((6.5, 5, 1.5), (7.2, 7.5, 3), "ferro_escuro"), B((8.8, 5, 1.5), (9.5, 7.5, 3), "ferro_escuro")]
    return c + roda(g, 7.2, 8, 2.2, 3, 1.6)


def _carrinho_tombado(g, carga=None):
    """O CARRINHO DE MÃO TOMBADO (o desenho próprio: o tombar de antes perde o giro da roda): emborcado no chão, com a carga derramada ao lado."""
    B = g.B
    c = _carrinho_de_cabeca_para_baixo(g)
    if carga == "entulho":
        c.append(B((13, 0, 1), (16, 2, 7), "d33_entulho"))
    elif carga == "massa":
        c.append(B((13, 0, 2), (16, 1.5, 8), "d33_massa"))
    elif carga == "saco":
        c.append(B((12.5, 0, 1), (16, 3, 8), "d33_saco_de_cimento"))
    return c


def tombados(g):
    """Os tombados desenhados da família (o TOMBADOS do gerador, pelo nome do modelo): o carrinho de mão, em cada variante."""
    cargas = {0: None, 1: "entulho", 2: "massa", 3: "saco"}
    t = {}
    for v in range(7):
        nome = "carrinho_de_mao" + ("" if v == 0 else "_v%d" % v)
        t[nome] = (lambda carga=cargas.get(v): _carrinho_tombado(g, carga))
    return t


def variantes_do_carrinho_de_mao(g):
    return [lambda: _carrinho_de_mao(g, "entulho"), lambda: _carrinho_de_mao(g, "massa"), lambda: _carrinho_de_mao(g, "saco"),
            lambda: _carrinho_encostado(g), lambda: _carrinho_de_cabeca_para_baixo(g), lambda: _carrinho_de_mao(g, roda_=False, garfo_no_chao=True)]


def _sacos(g, camadas=4, pallet=False):
    """A PILHA DE SACOS EMPEDRADOS (as camadas de dois sacos deitados, cruzadas de uma camada para a outra), no chão ou no pallet."""
    c = []
    y = 0.0
    B = g.B
    if pallet:
        c += [B((1, 0, 1), (15, 0.8, 3), "madeira_clara"), B((1, 0, 7), (15, 0.8, 9), "madeira_clara"), B((1, 0, 13), (15, 0.8, 15), "madeira_clara"),
              B((1, 0.8, 1), (15, 1.6, 15), "madeira_clara")]
        y = 1.6
    for k in range(camadas):
        if k % 2 == 0:
            c += saco_empedrado(g, 1, y, 1.5, 14, 6, 3) + saco_empedrado(g, 1, y, 8.5, 14, 6, 3)
        else:
            c += saco_empedrado(g, 1.5, y, 1, 6, 14, 3) + saco_empedrado(g, 8.5, y, 1, 6, 14, 3)
        y += 3
    return c


def _saco_desfeito(g):
    B = g.B
    return saco_empedrado(g, 2, 0, 3, 9, 7, 4) + [B((1, 0, 1), (15, 1.2, 15), "d33_massa"), B((10, 0, 9), (14, 2, 14), "d33_massa"),
                                                 B((3, 4, 4), (8, 4.2, 8), "d33_saco_de_cimento", rot=_giro(22.5, 5.5, 6, 4))]


def _leque(g):
    return (saco_empedrado(g, 1, 0, 2, 9, 6, 3, giro=_giro(22.5, 5.5, 5)) + saco_empedrado(g, 6, 0, 8, 9, 6, 3, giro=_giro(-22.5, 10.5, 11))
            + saco_empedrado(g, 4, 3, 5, 8, 6, 3))


def _tijolos(g, camadas=3, pallet=False, metade=False):
    """A PILHA DE TIJOLO BAIANO (as fiadas de 3 tijolos de 4 x 4 x 9 px deitados, com os furos para a frente), pela metade ('metade': a
    pilha desmanchada de um lado), no chão ou no pallet."""
    B = g.B
    c = []
    y = 0.0
    if pallet:
        c += [B((1, 0, 1), (15, 0.8, 3), "madeira_clara"), B((1, 0, 7), (15, 0.8, 9), "madeira_clara"), B((1, 0, 13), (15, 0.8, 15), "madeira_clara"),
              B((1, 0.8, 1), (15, 1.6, 15), "madeira_clara")]
        y = 1.6
    for k in range(camadas):
        for j, x in enumerate((1.5, 6, 10.5)):
            if metade and k == camadas - 1 and j > 0:
                continue
            c.append(B((x, y, 2), (x + 4, y + 3, 14), "d33_tijolo_baiano_lado", {"north": "d33_tijolo_baiano", "south": "d33_tijolo_baiano"}))
        y += 3
    if metade:
        c += [B((10, 0, 0), (14, 3, 4), "d33_tijolo_baiano_lado", {"north": "d33_tijolo_baiano"}, rot=_giro(22.5, 12, 2))]
    return c


def _blocos_de_concreto(g):
    B = g.B
    c = []
    for k in range(3):
        for x in (1, 8.5):
            c.append(B((x, k * 4, 3), (x + 6.5, k * 4 + 4, 13), "d33_bloco_de_concreto_lado", {"north": "d33_bloco_de_concreto"},
                       uvs={"north": [0, 0, 16, 16]}))
    return c


def _telhas(g):
    B = g.B
    return [B((0.5, k * 1.2, 1), (15.5, k * 1.2 + 1, 15), "d33_telha") for k in range(4)]


def _desmoronada(g):
    B = g.B
    return (saco_empedrado(g, 1, 0, 1, 7, 5, 3, giro=_giro(45, 4.5, 3.5)) + saco_empedrado(g, 8, 0, 8, 7, 5, 3, giro=_giro(-22.5, 11.5, 10.5))
            + [B((6, 0, 3), (10, 3, 12), "d33_tijolo_baiano_lado", {"north": "d33_tijolo_baiano"}, rot=_giro(22.5, 8, 7.5)),
               B((1, 0, 10), (5, 3, 15), "d33_tijolo_baiano_lado"), B((3, 3, 4), (9, 4, 10), "d33_entulho")])


def variantes_do_material(g):
    return [lambda: _sacos(g, 2), lambda: _saco_desfeito(g), lambda: _leque(g), lambda: _tijolos(g, 4), lambda: _tijolos(g, 2, metade=True),
            lambda: _blocos_de_concreto(g), lambda: _telhas(g), lambda: _desmoronada(g), lambda: _sacos(g, 3, pallet=True),
            lambda: _tijolos(g, 3, pallet=True)]


# ======================================================================================================== a praça e a escola


# o cordão: a altura do barbante (no topo do pedaço) em cada nível: o alto, o do meio e o de baixo
NIVEIS_DO_CORDAO = {"alto": 14.0, "meio": 12.0, "baixo": 9.0}
CORES_DAS_BANDEIRAS = ("vermelha", "amarela", "azul", "verde", "laranja", "branca")


def _barbante(g, x0, x1, y):
    return g.B((x0, y - 0.7, 7.75), (x1, y, 8.25), "d3f_barbante")


def _bandeira(g, x, y, cor):
    """Uma BANDEIRINHA (o triângulo de papel em três faixas, pendurado do barbante, no plano do cordão: z = 7,9 a 8,1)."""
    B = g.B
    m = "d33_bandeira_" + cor
    return [B((x, y - 1.5, 7.9), (x + 3, y - 0.6, 8.1), m), B((x + 0.5, y - 2.4, 7.9), (x + 2.5, y - 1.5, 8.1), m),
            B((x + 1, y - 3.2, 7.9), (x + 2, y - 2.4, 8.1), m)]


def _pedaco_do_cordao(g, de, ate, bandeiras=True, ponta=False, desloca=0):
    """Um PEDAÇO DO CORDÃO (o modelo corre em x: o lado oeste é o do apoio, o leste é o do meio do cordão): o barbante em degraus de 4 px do
    nível 'de' (em x = 0) ao 'ate' (em x = 16), as bandeirinhas a cada 4 px; a PONTA começa no plano do apoio (x = -7) com o nó."""
    c = []
    h0 = NIVEIS_DO_CORDAO[de]
    h1 = NIVEIS_DO_CORDAO[ate]
    passos = 4
    for k in range(passos):
        y = h0 + (h1 - h0) * k / (passos - 1)
        x0 = 4 * k
        c.append(_barbante(g, x0 - (0.2 if k else 0), x0 + 4.2 if k < passos - 1 else 16, y + (0.15 if k < passos - 1 and h1 != h0 else 0)))
        if bandeiras:
            # a bandeirinha pendurada no barbante: a faixa de cima começa 0,6 px abaixo do topo dele (o barbante tem 0,7: elas se tocam)
            c += _bandeira(g, x0 + 0.5, y, CORES_DAS_BANDEIRAS[(k + desloca) % len(CORES_DAS_BANDEIRAS)])
    if ponta:
        c += [_barbante(g, PLANO_DO_LADO, 0, h0), g.B((PLANO_DO_LADO, h0 - 1.2, 7.4), (PLANO_DO_LADO + 1.2, h0 + 0.4, 8.6), "d3f_barbante")]
    return c


def _cordao(g, qual, bandeiras=True):
    if qual == 0:
        return _pedaco_do_cordao(g, "alto", "alto", bandeiras, ponta=True)
    de, ate = {1: ("alto", "alto"), 2: ("alto", "meio"), 3: ("meio", "meio"), 4: ("meio", "baixo"), 5: ("baixo", "baixo")}[qual]
    return _pedaco_do_cordao(g, de, ate, bandeiras, desloca=qual)


def _cordao_partido(g, parte):
    """O CORDÃO PARTIDO pendurado do apoio: o pedaço do alto (o nó no plano do apoio, o barbante até x = 3 e a queda reta até o pé do bloco,
    com as bandeirinhas penduradas de lado); o PENDURADO no bloco de baixo (a queda reta do alto do bloco até 4 px do chão: a ponta solta);
    o EMBOLADO no pé do apoio e o EMBOLADO no chão (o barbante enrolado com as bandeirinhas amassadas)."""
    B = g.B
    h0 = NIVEIS_DO_CORDAO["alto"]
    if parte == "alto":
        c = [_barbante(g, PLANO_DO_LADO, 3.4, h0), B((PLANO_DO_LADO, h0 - 1.2, 7.4), (PLANO_DO_LADO + 1.2, h0 + 0.4, 8.6), "d3f_barbante"),
             B((2.7, 0, 7.75), (3.4, h0, 8.25), "d3f_barbante")]
        for k, y in enumerate((h0 - 2, h0 - 7, h0 - 11)):
            c += [B((3.4, y - 2.6, 7.9), (4.4, y, 8.1), "d33_bandeira_" + CORES_DAS_BANDEIRAS[k]),
                  B((4.4, y - 1.8, 7.9), (5.2, y - 0.8, 8.1), "d33_bandeira_" + CORES_DAS_BANDEIRAS[k])]
        return c
    if parte == "pendurado":
        c = [B((2.7, 4, 7.75), (3.4, 16, 8.25), "d3f_barbante")]
        for k, y in enumerate((14, 9)):
            c += [B((3.4, y - 2.6, 7.9), (4.4, y, 8.1), "d33_bandeira_" + CORES_DAS_BANDEIRAS[k + 3]),
                  B((4.4, y - 1.8, 7.9), (5.2, y - 0.8, 8.1), "d33_bandeira_" + CORES_DAS_BANDEIRAS[k + 3])]
        return c
    c = [B((3, 0, 4), (9, 1.2, 10), "d3f_barbante", rot=_giro(22.5, 6, 7)), B((8, 0, 7), (13, 0.8, 11), "d3f_barbante")]
    for k, (x, z, ang) in enumerate(((2, 9, 45), (6, 2, 0), (10, 4, -22.5), (11, 11, 22.5), (4, 12, -45))):
        c.append(B((x, 0, z), (x + 3, 0.15, z + 2.5), "d33_bandeira_" + CORES_DAS_BANDEIRAS[k], rot=_giro(ang, x + 1.5, z + 1.25)))
    return c


def variantes_das_bandeirinhas(g):
    v = [(lambda q=q: _cordao(g, q)) for q in range(1, 6)]
    v += [(lambda q=q: _cordao(g, q, bandeiras=False)) for q in range(6)]
    v += [lambda: _cordao_partido(g, "alto"), lambda: _cordao_partido(g, "pendurado"), lambda: _cordao_partido(g, "embolado"),
          lambda: _cordao_partido(g, "embolado")[1:]]
    return v


def _lenha(g, jeito="cruzada"):
    """A LENHA DA FOGUEIRA (LA 30, a ?10: "não haverá fogo"), APAGADA e nunca acesa: a CRUZADA (as achas em três camadas trançadas, os
    gravetos no meio), a PIRÂMIDE (as achas em pé encostadas umas nas outras) e a DESMANCHADA (as achas espalhadas no chão)."""
    B = g.B
    corte = {"east": "d33_lenha_corte", "west": "d33_lenha_corte"}
    corte_z = {"north": "d33_lenha_corte", "south": "d33_lenha_corte"}
    if jeito == "cruzada":
        return [B((1, 0, 3), (15, 2.5, 5.5), "d33_lenha", corte), B((1, 0, 10.5), (15, 2.5, 13), "d33_lenha", corte),
                B((3, 2.5, 1), (5.5, 5, 15), "d33_lenha", corte_z), B((10.5, 2.5, 1), (13, 5, 15), "d33_lenha", corte_z),
                B((1, 5, 4), (15, 7.5, 6.5), "d33_lenha", corte), B((1, 5, 9.5), (15, 7.5, 12), "d33_lenha", corte),
                B((6.5, 0, 6.5), (9.5, 3, 9.5), "d33_lenha")]
    if jeito == "piramide":
        # as achas encostadas umas nas outras no meio; cada uma levantada 1,25 x sen 22,5 (a quina de baixo do lado da queda fica no chão)
        y0 = 1.25 * math.sin(math.radians(22.5))
        c = []
        for ang, (x, z) in zip((22.5, -22.5), ((3, 6.5), (10, 6.5))):
            c.append(B((x, y0, z), (x + 2.5, y0 + 9.5, z + 2.5), "d33_lenha", rot=_giro_z(-ang, x + 1.25, y0, z + 1.25)))
        for ang, (x, z) in zip((22.5, -22.5), ((6.75, 3), (6.75, 10.5))):
            c.append(B((x, y0, z), (x + 2.5, y0 + 9.5, z + 2.5), "d33_lenha", rot=_giro_x(ang, y0, z + 1.25, x + 1.25)))
        return c
    return [B((1, 0, 2), (13, 2.5, 4.5), "d33_lenha", corte, rot=_giro(22.5, 7, 3.25)), B((4, 0, 9), (15, 2.5, 11.5), "d33_lenha", corte),
            B((2, 0, 12), (8, 2, 14), "d33_lenha", corte, rot=_giro(-45, 5, 13)), B((9, 0, 5), (12, 2, 7.5), "d33_lenha", corte)]


def variantes_da_lenha(g):
    return [lambda: _lenha(g, "piramide"), lambda: _lenha(g, "desmanchada")]


def _guarda_sol_no_poste(g, cor, estado, cx=8.0, cz=12.5, y0=12.0):
    """O GUARDA-SOL DO CARRINHO (o desenho da 3I, a lona de _lona): o mastro preso no corpo do carrinho (de y0, o alto do corpo) e a lona
    aberta, rasgada ou fechada (enrolada no mastro); centrado no mastro."""
    B = g.B
    mat = "d3i_lona_" + cor
    c = [B((cx - 0.5, y0, cz - 0.5), (cx + 0.5, 26, cz + 0.5), "cromado")]
    if estado in ("aberto", "rasgado"):
        c += _mover(decoracao3_3i._lona(g, mat if estado == "aberto" else "d3i_lona_vermelha_rasgada"), dx=cx - 8, dz=cz - 8)
    else:
        c += [B((cx - 1.4, 15, cz - 1.4), (cx + 1.4, 24, cz + 1.4), mat), B((cx - 1, 24, cz - 1), (cx + 1, 26, cz + 1), mat),
              B((cx - 0.6, 26, cz - 0.6), (cx + 0.6, 27, cz + 0.6), "cromado")]
    return c


def _botijao_pequeno(g, x, z):
    """O BOTIJÃO PEQUENO (o de hoje, botijao_de_gas, encolhido a 65%: o carrinho leva o de 5 kg), de pé no chão."""
    caixas = g.botijao_de_gas()
    s = 0.5
    novas = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        novas.append({**c, "de": [x + (a[0] - 8) * s + 8 - 8, a[1] * s, z + (a[2] - 8) * s], "ate": [x + (b[0] - 8) * s, b[1] * s, z + (b[2] - 8) * s]})
    return novas


def _pipoca(g, estado="fechado"):
    """O CARRINHO DE PIPOCA (RU 18): o corpo vermelho de chapa nas duas rodas de lado, a alça de trás, o botijão pequeno embaixo, a caixa de
    vidro em cima com a panela e a pipoca velha no fundo, o teto de chapa; ABERTO e vazio (a porta de vidro da frente aberta de lado, a 45
    graus na dobradiça); o VIDRO QUEBRADO (os cacos no fundo); SEM AS RODAS (o corpo baixado num tijolo em cada canto)."""
    B = g.B
    sem_rodas = estado == "sem_rodas"
    dy = -3 if sem_rodas else 0
    vidro = "d3s_vidro_quebrado" if estado == "quebrado" else "vidro"
    c = [B((2, 5 + dy, 3), (14, 13 + dy, 13), "d33_carrinho_vermelho"), B((2, 11 + dy, 2.9), (14, 11.8 + dy, 3), "plastico_branco"),
         B((3, 12 + dy, 13), (4, 13 + dy, 16), "cromado"), B((12, 12 + dy, 13), (13, 13 + dy, 16), "cromado"),
         B((3, 12 + dy, 15), (13, 13 + dy, 16), "cromado")]
    if sem_rodas:
        for x, z in ((2.5, 3.5), (10.5, 3.5), (2.5, 9.5), (10.5, 9.5)):
            c.append(B((x, 0, z), (x + 3, 3, z + 3), "d33_tijolo"))
    else:
        c += roda(g, 0.4, 5, 8, 5, 1.4) + roda(g, 14.2, 5, 8, 5, 1.4)
        c += [B((7.5, 0, 3.5), (8.5, 6, 4.5), "ferro_escuro")]
        c += _botijao_pequeno(g, 8, 8.5)
    y = 13 + dy
    for x, z in ((3, 4), (12.4, 4), (3, 11.4), (12.4, 11.4)):
        c.append(B((x, y, z), (x + 0.6, y + 9, z + 0.6), "cromado"))
    c += [B((3, y + 9, 4), (13, y + 10, 12), "d33_carrinho_vermelho"),
          B((6, y, 6), (10, y + 3, 10), "d33_inox"), B((7.6, y + 3, 7.6), (8.4, y + 6, 8.4), "cromado")]
    if estado == "quebrado":
        # o VIDRO QUEBRADO: os cacos presos nos caixilhos (a faixa de baixo de cada lado e as pontas, uma pendurada do teto), os do fundo e
        # os do chão da frente
        c += [B((3.6, y, 11.6), (12.4, y + 2.5, 11.8), vidro), B((3.6, y + 2.5, 11.6), (6.5, y + 6, 11.8), vidro),
              B((3.2, y, 4.6), (3.4, y + 3, 11.4), vidro), B((3.2, y + 3, 8.5), (3.4, y + 7.5, 11.4), vidro),
              B((12.6, y, 4.6), (12.8, y + 2, 11.4), vidro), B((12.6, y + 6.5, 4.6), (12.8, y + 9, 7.5), vidro),
              B((3.6, y, 4.2), (12.4, y + 1.5, 4.4), vidro), B((9.5, y + 1.5, 4.2), (12.4, y + 4, 4.4), vidro),
              B((3.6, y, 4.6), (12.4, y + 0.1, 11.4), "cacos", sem=("north", "south", "east", "west", "down")),
              B((4, 0, 0.5), (12, 0.1, 2.5), "cacos", sem=("north", "south", "east", "west", "down"))]
        return c
    c += [B((3.6, y, 11.6), (12.4, y + 9, 11.8), vidro), B((3.2, y, 4.6), (3.4, y + 9, 11.4), vidro),
          B((12.6, y, 4.6), (12.8, y + 9, 11.4), vidro)]
    if estado == "aberto":
        c.append(B((3.6, y, 3.8), (12.4, y + 9, 4.0), vidro, rot=_giro(-45, 3.6, 3.9, y)))
    else:
        c.append(B((3.6, y, 4.2), (12.4, y + 9, 4.4), vidro))
        if estado == "fechado":
            c.append(B((3.6, y, 4.6), (12.4, y + 1.5, 11.4), "d33_pipoca"))
    return c


def _pipoca_tombado(g):
    """O CARRINHO DE PIPOCA TOMBADO DE FRENTE: o corpo caído com a tampa para a frente (a caixa de vidro estourada: os cacos no chão da frente),
    as rodas de lado, a alça para cima."""
    B = g.B
    c = [B((2, 0, 3), (14, 10, 10), "d33_carrinho_vermelho"), B((2, 0, 10), (14, 10, 11), "d33_carrinho_vermelho", {"south": "plastico_branco"}),
         B((3, 9, 9), (4, 12, 10), "cromado"), B((12, 9, 9), (13, 12, 10), "cromado"), B((3, 11, 9), (13, 12, 10), "cromado"),
         B((1, 0, 0), (15, 0.1, 3), "cacos", sem=("north", "south", "east", "west", "down")),
         B((3, 0, 1), (13, 0.6, 2.6), "d33_carrinho_vermelho")]
    c += roda(g, 0.6, 5, 6.5, 5, 1.4) + roda(g, 14, 5, 6.5, 5, 1.4)
    return c


def _cachorro_quente(g, aberto=False, guarda_sol="fechado"):
    """O CARRINHO DE CACHORRO-QUENTE: a caixa de inox nas quatro rodinhas, as três tampas (ABERTO: as tampas em pé na dobradiça de trás, as
    cubas vazias à mostra), a prateleira do lado, o botijão pequeno embaixo, o guarda-sol no mastro preso no corpo (fechado ou rasgado)."""
    B = g.B
    c = [B((2, 3, 3), (14, 12, 13), "d33_inox"), B((2, 5, 2.4), (14, 6, 3), "d33_carrinho_vermelho")]
    for x, z in ((2.5, 3.5), (12, 3.5), (2.5, 11), (12, 11)):
        c += [B((x, 0, z), (x + 1.5, 2.5, z + 1.5), "borracha"), B((x + 0.5, 2.5, z + 0.5), (x + 1, 3, z + 1), "ferro_escuro")]
    for k, x in enumerate((2.5, 6.5, 10.5)):
        if aberto:
            c += [B((x + 0.3, 11.4, 4), (x + 2.7, 12, 11), "ferro_escuro"),
                  B((x, 12, 11), (x + 3, 19, 11.6), "d33_inox")]
        else:
            c += [B((x, 12, 3.5), (x + 3, 12.8, 11), "d33_inox"), B((x + 1, 12.8, 4), (x + 2, 13.3, 5), "cromado")]
    c += [B((14, 8, 4), (16, 8.6, 12), "d33_inox"), B((14, 6, 4), (14.6, 8, 4.6), "cromado"), B((14, 6, 11.4), (14.6, 8, 12), "cromado")]
    c += _guarda_sol_no_poste(g, "vermelha" if guarda_sol == "fechado" else "vermelha", guarda_sol, 8, 12.3, 12)
    return c


def _picole(g, guarda_sol="aberto", revirado=False):
    """O CARRINHO DE PICOLÉ: a CAIXA DE ISOPOR (o desenho compartilhado) no quadro de ferro com as duas rodas de trás, o pé da frente e a
    alça; o guarda-sol aberto ou fechado no mastro preso no quadro; REVIRADO (a caixa aberta, a tampa caída ao lado, sem o guarda-sol)."""
    B = g.B
    c = [B((3, 4, 3.5), (13, 5, 12.5), "ferro_escuro"), B((3.5, 0, 4), (4.5, 4, 5), "ferro_escuro"), B((11.5, 0, 4), (12.5, 4, 5), "ferro_escuro"),
         B((3, 5, 12.5), (4, 12, 13.5), "ferro_escuro"), B((12, 5, 12.5), (13, 12, 13.5), "ferro_escuro"), B((3, 11, 13.5), (13, 12, 15.5), "cromado")]
    c += roda(g, 1.8, 2.5, 11, 2.5, 1.2) + roda(g, 13.0, 2.5, 11, 2.5, 1.2)
    c += [B((3, 2, 10.4), (3.6, 4, 11.6), "ferro_escuro"), B((12.4, 2, 10.4), (13, 4, 11.6), "ferro_escuro")]
    c += caixa_de_isopor(g, 3.5, 5, 4, 12.5, 12, 12, aberta=revirado, tampa_ao_lado=revirado)
    if not revirado:
        c += _guarda_sol_no_poste(g, "azul", guarda_sol, 12.5, 13, 12)
    return c


def variantes_do_carrinho_ambulante(g):
    return [lambda: _pipoca(g, "aberto"), lambda: _pipoca(g, "quebrado"), lambda: _pipoca(g, "sem_rodas"), lambda: _cachorro_quente(g),
            lambda: _cachorro_quente(g, aberto=True), lambda: _cachorro_quente(g, guarda_sol="rasgado"), lambda: _picole(g),
            lambda: _picole(g, "fechado"), lambda: _picole(g, revirado=True), lambda: _pipoca_tombado(g)]


def _estante_de_partitura(g, partitura=False, torta=False):
    """A ESTANTE DE PARTITURA do coreto: o tripé (os três pés deitados), a haste, o porta-partitura inclinado para trás com a aba de baixo;
    com a partitura apoiada na aba; a HASTE TORTA (a de cima dobrada para o lado, o porta-partitura caído junto)."""
    B = g.B
    c = [B((7.5, 0, 2.5), (8.5, 0.8, 8), "ferro_escuro"), B((7.5, 0, 8), (8.5, 0.8, 13.5), "ferro_escuro", rot=_giro(45, 8, 8)),
         B((7.5, 0, 8), (8.5, 0.8, 13.5), "ferro_escuro", rot=_giro(-45, 8, 8)), B((7.4, 0, 7.4), (8.6, 1.5, 8.6), "ferro_escuro")]
    if torta:
        # a haste dobrada no meio (a de cima girada 22,5 graus para o leste) e o porta-partitura girado junto, preso no alto dela
        dobra = _giro_z(-22.5, 8, 8)
        c += [B((7.5, 1.5, 7.5), (8.5, 8, 8.5), "cromado"), B((7.5, 8, 7.5), (8.5, 14, 8.5), "cromado", rot=dobra),
              B((2, 13.5, 7.8), (14, 18, 8.3), "ferro_escuro", rot=dobra), B((2, 13.5, 7.0), (14, 14.3, 8.3), "ferro_escuro", rot=dobra)]
        return c
    giro = _giro_x(22.5, 12, 8)
    c += [B((7.5, 1.5, 7.5), (8.5, 12.5, 8.5), "cromado"), B((2, 12, 7.8), (14, 19, 8.3), "ferro_escuro", rot=giro),
          B((2, 12, 7.0), (14, 12.8, 8.3), "ferro_escuro", rot=giro)]
    if partitura:
        c.append(B((3, 12.8, 7.6), (13, 18.4, 7.8), "d33_partitura", rot=giro))
    return c


def variantes_da_estante(g):
    return [lambda: _estante_de_partitura(g, partitura=True), lambda: _estante_de_partitura(g, torta=True)]


# ======================================================================================================== as de hoje (as variantes que a 3D acrescenta)


def _cama_com_colcha(g, colcha):
    """A CAMA DE SOLTEIRO com a COLCHA INFANTIL (a base 6): a colcha cobre a cama dos pés até o travesseiro e cai dos lados."""
    B = g.B
    x0, x1 = 2, 14

    def cabeceira():
        return [B((x0, 0, 14.5), (x1, 15, 16), "madeira_media"), B((x0, 0, 0), (x1, 6, 14.5), "madeira_media"),
                B((x0 + 0.5, 6, 0), (x1 - 0.5, 9, 14.5), "colchao_listrado"), B((x0 + 0.5, 9, 0), (x1 - 0.5, 9.6, 8.5), colcha),
                B((x0 + 0.3, 6.5, 0), (x0 + 0.5, 9.6, 8.5), colcha), B((x1 - 0.5, 6.5, 0), (x1 - 0.3, 9.6, 8.5), colcha),
                B((4, 9, 9), (12, 10.5, 13.5), "toalha")]

    def pes():
        return [B((x0, 0, 0), (x1, 9, 1.5), "madeira_media"), B((x0, 0, 1.5), (x1, 6, 16), "madeira_media"),
                B((x0 + 0.5, 6, 1.5), (x1 - 0.5, 9, 16), "colchao_listrado"), B((x0 + 0.5, 9, 1.5), (x1 - 0.5, 9.6, 16), colcha),
                B((x0 + 0.3, 6, 1.5), (x0 + 0.5, 9.6, 16), colcha), B((x1 - 0.5, 6, 1.5), (x1 - 0.3, 9.6, 16), colcha)]
    return {"cabeceira": cabeceira, "pes": pes}


def _estrado(g):
    """O ESTRADO SEM O COLCHÃO (o quarto meio esvaziado): a cabeceira, os pés, os lados e as ripas atravessadas (vê-se o chão entre elas)."""
    B = g.B
    x0, x1 = 2, 14

    def cabeceira():
        c = [B((x0, 0, 14.5), (x1, 15, 16), "madeira_media"), B((x0, 0, 0), (x0 + 1, 6, 14.5), "madeira_media"),
             B((x1 - 1, 0, 0), (x1, 6, 14.5), "madeira_media")]
        for z in (1, 4.5, 8, 11.5):
            c.append(B((x0 + 1, 5, z), (x1 - 1, 5.6, z + 1.6), "madeira_clara"))
        return c

    def pes():
        c = [B((x0, 0, 0), (x1, 9, 1.5), "madeira_media"), B((x0, 0, 1.5), (x0 + 1, 6, 16), "madeira_media"),
             B((x1 - 1, 0, 1.5), (x1, 6, 16), "madeira_media")]
        for z in (3, 6.5, 10, 13.5):
            c.append(B((x0 + 1, 5, z), (x1 - 1, 5.6, z + 1.6), "madeira_clara"))
        return c
    return {"cabeceira": cabeceira, "pes": pes}


def _balanco(g, jeito):
    """O BALANÇO QUEBRADO (RU 40; o de hoje: os dois postes, a trave, as correntes e o assento): POR UMA CORRENTE (a da direita partida no alto,
    o assento pendurado na outra, de lado); O ASSENTO NO CHÃO (as correntes partidas penduradas da trave); SEM AS CORRENTES; A TRAVE TORTA
    (afundada no meio, as correntes na beira dela); O PÓRTICO TOMBADO (o quadro caído para trás, deitado no chão com a corrente e o assento)."""
    B = g.B
    postes = [B((0, 0, 7), (1, 16, 8), "aco_azul"), B((15, 0, 7), (16, 16, 8), "aco_azul")]
    corrente = ("north", "south", "up", "down")
    if jeito == "uma_corrente":
        return postes + [B((1, 15, 7), (15, 16, 8.5), "aco_azul"), B((5, 5, 7), (5, 15, 9), "corrente", sem=corrente),
                         B((11, 13, 7), (11, 15, 9), "corrente", sem=corrente),
                         B((5, 0.5, 7.4), (6, 5, 8.6), "borracha", rot=_giro_z(22.5, 5, 5, 8))]
    if jeito == "no_chao":
        return postes + [B((1, 15, 7), (15, 16, 8.5), "aco_azul"), B((5, 10, 7), (5, 15, 9), "corrente", sem=corrente),
                         B((11, 9, 7), (11, 15, 9), "corrente", sem=corrente), B((4.5, 0, 6.5), (11.5, 1, 9.5), "borracha", rot=_giro(22.5, 8, 8))]
    if jeito == "sem_correntes":
        return postes + [B((1, 15, 7), (15, 16, 8.5), "aco_azul")]
    if jeito == "torta":
        return postes + [B((1, 14.6, 7), (8.4, 15.6, 8.5), "aco_azul", rot=_giro_z(-22.5, 1, 15.6, 7.75)),
                         B((7.6, 14.6, 7), (15, 15.6, 8.5), "aco_azul", rot=_giro_z(22.5, 15, 15.6, 7.75)),
                         B((3, 4, 7), (3, 14.6, 9), "corrente", sem=corrente), B((13, 4, 7), (13, 14.6, 9), "corrente", sem=corrente),
                         B((2.5, 3, 7), (13.5, 4, 9), "borracha")]
    # o pórtico tombado para trás: os postes deitados no chão (de z 0 a 16), a trave no fundo, a corrente e o assento no chão
    return [B((0, 0, 0), (1, 1, 16), "aco_azul"), B((15, 0, 0), (16, 1, 16), "aco_azul"), B((1, 0, 14.5), (15, 1.5, 16), "aco_azul"),
            B((5, 0, 5), (6, 0.3, 14.5), "corrente", sem=("north", "south", "east", "west", "down")),
            B((10.5, 0, 6), (11.5, 0.3, 14.5), "corrente", sem=("north", "south", "east", "west", "down")),
            B((4.5, 0, 3), (11.5, 1, 5), "borracha", rot=_giro(-22.5, 8, 4))]


def _escorregador(g, jeito):
    """O ESCORREGADOR QUEBRADO (o de hoje: os postes, a escada, a plataforma e a rampa a 45 graus): a RAMPA SOLTA (deitada no chão na frente
    da escada); FURADO (a rampa com o rasgo no meio); SEM A ESCADA (sem os degraus); TOMBADO DE LADO (a escada e a plataforma deitadas no
    chão, a rampa caída ao lado)."""
    B = g.B
    giro = {"origin": [8, 6, 6], "axis": "x", "angle": -45}
    postes = [B((3, 0, 14), (4, 16, 15), "aco_azul"), B((12, 0, 14), (13, 16, 15), "aco_azul"), B((3, 12, 11), (13, 13, 15), "plastico_amarelo")]
    degraus = [B((4, y, 14), (12, y + 1, 15), "cromado") for y in (3, 7, 11)]
    # a rampa 1 px mais comprida em cada ponta que a de hoje: a de cima encosta na plataforma, a de baixo no chão (nada solto)
    rampa = [B((4.5, 5.5, -2), (11.5, 6.5, 14), "plastico_amarelo", rot=giro),
             B((4, 6.5, -2), (4.5, 8, 14), "plastico_vermelho", rot=giro), B((11.5, 6.5, -2), (12, 8, 14), "plastico_vermelho", rot=giro)]
    if jeito == "rampa_solta":
        return postes + degraus + [B((4.5, 0, 0), (11.5, 1, 10.5), "plastico_amarelo"), B((4, 0, 0), (4.5, 1.6, 10.5), "plastico_vermelho"),
                                   B((11.5, 0, 0), (12, 1.6, 10.5), "plastico_vermelho")]
    if jeito == "furado":
        return postes + degraus + [B((4.5, 5.5, -2), (11.5, 6.5, 4), "plastico_amarelo", rot=giro),
                                   B((4.5, 5.5, 6.5), (11.5, 6.5, 14), "plastico_amarelo", rot=giro),
                                   B((4.5, 5.5, 4), (7, 6.5, 6.5), "plastico_amarelo", rot=giro)] + rampa[1:]
    if jeito == "sem_escada":
        return postes + rampa
    # tombado de lado: a escada e a plataforma deitadas no chão (os postes deitados em x), a rampa caída ao lado
    return [B((0, 0, 14), (16, 1, 15), "aco_azul"), B((0, 0, 4.5), (16, 1, 5.5), "aco_azul"),
            B((3, 0, 5.5), (4, 0.6, 14), "cromado"), B((7, 0, 5.5), (8, 0.6, 14), "cromado"), B((11, 0, 5.5), (12, 0.6, 14), "cromado"),
            B((12, 0, 5.5), (16, 2, 14), "plastico_amarelo"),
            B((1, 0, 0), (13, 1, 4), "plastico_amarelo", rot=_giro(22.5, 7, 2)), B((1, 1, 0), (13, 1.8, 0.5), "plastico_vermelho", rot=_giro(22.5, 7, 2))]


def _gangorra(g, jeito):
    """A GANGORRA QUEBRADA (o de hoje: o pé, a tábua inclinada e as alças): PARTIDA (a metade de cá ainda no pé, a outra caída no chão); SEM UM
    ASSENTO (sem a alça de um lado); CAÍDA DO EIXO (a tábua inteira no chão, ao lado do pé)."""
    B = g.B
    giro = {"origin": [8, 3.5, 8], "axis": "z", "angle": 22.5}
    pe = [B((7, 0, 6), (9, 3, 10), "aco_azul")]
    if jeito == "partida":
        return pe + [B((0.05, 3, 7), (8.5, 4, 9), "madeira_escura", rot=giro), B((2, 4, 7.5), (3, 7, 8.5), "cromado", rot=giro),
                     B((9.5, 0, 6.5), (16, 1, 8.5), "madeira_escura", rot=_giro(22.5, 12.75, 7.5)),
                     B((13, 1, 7), (14, 4, 8), "cromado", rot=_giro(22.5, 12.75, 7.5))]
    if jeito == "sem_assento":
        return pe + [B((0.05, 3, 7), (16, 4, 9), "madeira_escura", rot=giro), B((2, 4, 7.5), (3, 7, 8.5), "cromado", rot=giro),
                     B((13.3, 4, 7.7), (13.7, 4.6, 8.3), "cromado", rot=giro)]
    return pe + [B((0, 0, 11), (16, 1, 13), "madeira_escura", rot=_giro(-22.5, 8, 12)), B((2, 1, 11.5), (3, 4, 12.5), "cromado", rot=_giro(-22.5, 8, 12)),
                 B((13, 1, 11.5), (14, 4, 12.5), "cromado", rot=_giro(-22.5, 8, 12))]


# ======================================================================================================== o registro


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {
        "balcao_refrigerado": lambda: _balcao_refrigerado(g),
        "forno_de_padaria": lambda: _forno(g),
        "manequim_desmontado": lambda: _manequim_desmontado(g),
        "cedulas_espalhadas": lambda: _cedulas(g, 3),
        "armario_aereo": lambda: _armario_aereo(g),
        "cadeira_de_fio": lambda: _cadeira_de_fio(g),
        "rede_de_dormir": lambda: _rede(g),
        "churrasqueira": lambda: _churrasqueira_de_alvenaria(g),
        "bau_de_brinquedos": lambda: _bau_de_brinquedos(g),
        "brinquedos_no_chao": lambda: _bola(g, "vermelha"),
        "mesinha_infantil": lambda: _mesinha(g),
        "betoneira": lambda: _betoneira(g),
        "carrinho_de_mao": lambda: _carrinho_de_mao(g),
        "material_de_obra": lambda: _sacos(g, 4),
        "bandeirinhas": lambda: _cordao(g, 0),
        "lenha_empilhada": lambda: _lenha(g),
        "carrinho_ambulante": lambda: _pipoca(g),
        "estante_de_partitura": lambda: _estante_de_partitura(g),
    }
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 3D no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje na cama de solteiro, no balanço, no escorregador e na gangorra)."""
    return {
        "balcao_refrigerado": variantes_do_refrigerado(g),
        "forno_de_padaria": variantes_do_forno(g),
        "manequim_desmontado": variantes_do_manequim(g),
        "cedulas_espalhadas": variantes_das_cedulas(g),
        "armario_aereo": variantes_do_armario(g),
        "cadeira_de_fio": variantes_da_cadeira_de_fio(g),
        "rede_de_dormir": variantes_da_rede(g),
        "churrasqueira": variantes_da_churrasqueira(g),
        "bau_de_brinquedos": variantes_do_bau(g),
        "brinquedos_no_chao": variantes_dos_brinquedos(g),
        "mesinha_infantil": variantes_da_mesinha(g),
        "betoneira": variantes_da_betoneira(g),
        "carrinho_de_mao": variantes_do_carrinho_de_mao(g),
        "material_de_obra": variantes_do_material(g),
        "bandeirinhas": variantes_das_bandeirinhas(g),
        "lenha_empilhada": variantes_da_lenha(g),
        "carrinho_ambulante": variantes_do_carrinho_ambulante(g),
        "estante_de_partitura": variantes_da_estante(g),
        # as de hoje: a colcha infantil (as estrelas, os quadrados, as listras) e o estrado na cama de solteiro (a base 6: as duas partes)
        "cama_de_solteiro": [_cama_com_colcha(g, "d33_colcha_estrelas"), _cama_com_colcha(g, "d33_colcha_quadrados"),
                             _cama_com_colcha(g, "d33_colcha_listras"), _estrado(g)],
        "balanco": [lambda j=j: _balanco(g, j) for j in ("uma_corrente", "no_chao", "sem_correntes", "torta", "tombado")],
        "escorregador": [lambda j=j: _escorregador(g, j) for j in ("rampa_solta", "furado", "sem_escada", "tombado")],
        "gangorra": [lambda j=j: _gangorra(g, j) for j in ("partida", "sem_assento", "caida")],
    }
