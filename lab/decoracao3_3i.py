# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 3I (a onda 3, 05/11/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.6, 3.8, 3.11 e 3.12): os móveis
novos da 3I, a decoração de fora (a indústria por dentro: a prensa excêntrica, o posto de solda, a esteira de roletes, o relógio de ponto,
os EPIs largados; a rua: o saco de lixo rasgado, o casco de garrafa, o copo descartável, a embalagem de comida, a sacola enganchada, o lixo
acumulado, o guarda-chuva e os objetos perdidos, o guarda-sol das mesas na calçada e a folha de jornal presa), que o lab/gera_decoracao.py
junta ao MOVEIS dele (moveis); as variantes desenhadas (variantes: as dos novos e as de hoje que a 3I acrescenta: a prateleira porta-pallet
com o andar caído e o dominó, o colchão no chão em pé, o tapete enrolado) e as texturas (materiais, o prefixo "d3i_"). Só a 3I mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono: nada
de letra nem de marca (as embalagens lisas, os rótulos sem nada escrito, o relógio de ponto só com os traços); nada aceso; nada se mexe (a
esteira, a prensa e o guarda-sol parados); NADA FLUTUANDO (01/11/2026): o que se prende encosta de verdade no que o segura (a sacola e a
folha no plano da grade, z = 23: a grade, o alambrado, o portão e a vidraça são o plano de 7 a 9 px do bloco de trás; no tronco e na parede,
z = 16; no poste, o cano de 6 a 10 px: z = 22; o relógio de ponto na parede, z = 16; o guarda-sol no pé ou na mesa); A PEÇA ABERTA TEM O
LADO DE DENTRO (a caixa de pizza, a marmita, a máquina de solda aberta, o porta-cartões, o saco aberto pelo nó, o guarda-chuva de boca para
cima, o capacete emborcado, o copo: as faces de dentro desenhadas, nenhum furo transparente). Os desenhos que vão para o chão da célula de
baixo (os cartões e o relógio arrancado, no relógio de ponto) descem até y = -16 (o piso da célula de baixo).
"""

import calcado
import decoracao3_2a
import decoracao3_fora

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 3I no Mobilia
IDS = {
    "prensa_excentrica": ("Prensa excêntrica (parada)", "Eccentric press (stopped)", False, "pickaxe"),
    "posto_de_solda": ("Posto de solda", "Welding station", False, "pickaxe"),
    "esteira_de_roletes": ("Esteira de roletes (parada)", "Roller conveyor (stopped)", False, "pickaxe"),
    "relogio_de_ponto": ("Relógio de ponto", "Time clock", False, "pickaxe"),
    "epis_largados": ("EPIs largados", "Dropped safety gear", False, "pickaxe"),
    "saco_de_lixo_rasgado": ("Saco de lixo rasgado", "Torn trash bag", False, "axe"),
    "casco_de_garrafa": ("Casco de garrafa", "Glass bottle", False, "pickaxe"),
    "copo_descartavel": ("Copo descartável", "Disposable cup", False, "axe"),
    "embalagem_de_comida": ("Embalagem de comida", "Food packaging", False, "axe"),
    "sacola_enganchada": ("Sacola enganchada", "Snagged plastic bag", False, "axe"),
    "lixo_acumulado": ("Lixo acumulado pelo vento", "Wind-blown trash", False, "axe"),
    "guarda_chuva": ("Guarda-chuva perdido", "Lost umbrella", False, "axe"),
    "objeto_perdido": ("Objeto perdido", "Lost item", False, "axe"),
    "guarda_sol": ("Guarda-sol", "Patio umbrella", False, "axe"),
    "folha_presa": ("Folha de jornal presa", "Snagged newspaper sheet", False, "axe"),
}


# ======================================================================================================== as texturas (16 x 16)


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def tinta(cor):
        """A TINTA DE MÁQUINA (a prensa): a cor lisa, a tinta lascada nas quinas (o ferro nu escuro), a graxa velha no pé."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 7)
            t.riscos(m, r, 4, 18)
            for (y, x) in ((0, 0), (0, 15), (15, 0), (15, 15), (0, 7), (15, 8)):
                m[y, x, :3] = (70, 66, 62)
            t.manchas(m, r, 2, (40, 38, 34), (1, 2.5), 0.5)
            if gasto:
                t.manchas(m, r, 6, (112, 62, 34), (1.5, 3.5), 0.7)
                t.manchas(m, r, 3, (60, 40, 26), (1, 2), 0.6)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def zebra(nome, gasto):
        """A LISTRA de segurança amarela e preta, em diagonal (a borda do martelo)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((214, 176, 40), r, 6)
        for y in range(N):
            for x in range(N):
                if ((x + y) // 4) % 2 == 0:
                    m[y, x, :3] = (34, 32, 30)
        if gasto:
            t.manchas(m, r, 5, (120, 100, 60), (1.5, 3), 0.5)
            t.poeira(m, r, 0.15)
        return t.fim(m)

    def volante(nome, gasto):
        """O VOLANTE da prensa de lado: o aro de ferro, o cubo e os quatro raios (o fundo entre os raios mais escuro: o vão sombreado)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((40, 40, 42), r, 5)
        c = 7.5
        for y in range(N):
            for x in range(N):
                d = ((x - c) ** 2 + (y - c) ** 2) ** 0.5
                raio = abs(x - c) < 1.2 or abs(y - c) < 1.2
                if d > 6.2 or d < 1.8 or raio:
                    m[y, x, :3] = (82, 82, 84) if d > 6.2 else (96, 96, 98)
        t.riscos(m, r, 3, 20)
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1, 2.5), 0.7)
        return t.fim(m)

    def tiras(cor, faltam=()):
        """A CORTINA DE SOLDA: as tiras de PVC de 3 px na vertical, a dobra mais escura entre elas, a fuligem de baixo; as que faltam (a
        rasgada) ficam vazadas (é cortina de tiras: vê-se através de propósito) e as outras com a ponta rasgada."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 8)
            for x in range(N):
                if x % 3 == 2:
                    m[:, x, :3] *= 0.65
            for y in range(10, N):
                m[y, :, :3] *= 1 - 0.03 * (y - 9)
            for k in faltam:
                x0 = k * 3
                m[:, x0:x0 + 3, 3] = 0
            if faltam:
                for x in range(N):
                    if m[0, x, 3] > 0 and r.random() < 0.4:
                        m[N - 1 - r.integers(0, 4):, x, 3] = 0
            if gasto:
                t.manchas(m, r, 4, (40, 34, 30), (1, 3), 0.4)
            return t.fim(m)
        return gerar

    def venezianas(cor):
        """A MÁQUINA DE SOLDA (o lado): a chapa pintada com as venezianas de ventilação (as fendas escuras em fileira)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            for y in range(3, 13, 2):
                m[y, 3:13, :3] = (30, 30, 32)
            t.riscos(m, r, 3, 20)
            if gasto:
                t.manchas(m, r, 5, (112, 62, 34), (1, 3), 0.6)
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def cobre(nome, gasto):
        """As BOBINAS de cobre do transformador da máquina aberta: as espiras de fio em listras."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((178, 104, 56), r, 8)
        for y in range(0, N, 2):
            m[y, :, :3] *= 0.75
        if gasto:
            t.manchas(m, r, 5, (70, 120, 96), (1, 2.5), 0.5)
        return t.fim(m)

    def ponto(cor):
        """A CAIXA do relógio de ponto (a chapa pintada bege ou cinza, o canto amassado)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            m[0, :, :3] *= 0.85
            m[:, 0, :3] *= 0.85
            if gasto:
                t.manchas(m, r, 4, (120, 104, 80), (1.5, 3), 0.45)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def porta_cartoes(cheios):
        """O PORTA-CARTÕES: a grade de 2 colunas de 6 bolsos (as bordas de chapa) e os cartões bege sem nada escrito (2 x 3 px) nos bolsos
        que 'cheios' diz (os outros, o fundo vazio do bolso)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((120, 122, 124), r, 5)
            for k in range(12):
                coluna = k % 2
                linha = k // 2
                x0 = 1 + coluna * 7
                y0 = 1 + linha * 2 + (linha // 2)
                m[y0 + 1, x0:x0 + 6, :3] = (70, 72, 74)
                if k in cheios:
                    m[y0 - 1:y0 + 1, x0 + 1:x0 + 5, :3] = (222, 210, 172) if not gasto else (196, 180, 140)
            if gasto:
                t.manchas(m, r, 3, (112, 62, 34), (1, 2), 0.5)
            return t.fim(m)
        return gerar

    def furos(nome, gasto):
        """A MARCA do relógio de ponto arrancado: o retângulo mais limpo da parede (a sombra de onde ele ficou) e os 4 furos dos parafusos;
        o resto vazado (é decalque na parede)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = np.zeros((N, N, 4), float)
        m[2:14, 2:14, :3] = (168, 164, 150)
        m[2:14, 2:14, 3] = 255
        for (y, x) in ((3, 3), (3, 12), (12, 3), (12, 12)):
            m[y:y + 2, x:x + 2, :3] = (24, 22, 20)
        if gasto:
            t.manchas(m, r, 3, (120, 110, 90), (1, 2), 0.4)
            m[:, :, 3] = np.where(m[:, :, 3] > 0, 255, 0)
        return t.fim(m)

    def cartao(nome, gasto):
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((222, 212, 178) if not gasto else (196, 182, 142), r, 5)
        for y in (4, 8, 12):
            m[y, 2:14, :3] *= 0.9
        return t.fim(m)

    def capacete(cor):
        """O CAPACETE de obra: a casca lisa e brilhante, sem nada escrito; o gasto desbotado e riscado."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            m[2:4, :, :3] = np.clip(m[2:4, :, :3] * 1.15, 0, 255)
            if gasto:
                t.manchas(m, r, 5, (150, 140, 120), (2, 4), 0.4)
                t.riscos(m, r, 6, -30)
                t.poeira(m, r, 0.15)
            return t.fim(m)
        return gerar

    def tecido_liso(cor, grao=8):
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, grao)
            if gasto:
                t.manchas(m, r, 5, (110, 100, 84), (1.5, 3), 0.45)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def rasgo(nome, gasto):
        """O RASGO do saco: a boca escura com as beiras do plástico em dentes (o lado de dentro do saco, preto fosco); vazado em volta."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = np.zeros((N, N, 4), float)
        for y in range(N):
            for x in range(N):
                borda = abs(x - 7.5) / 7.5 + abs(y - 7.5) / 7.5 + 0.15 * ((x * 7 + y * 3) % 3)
                if borda < 1.0:
                    m[y, x, :3] = (12, 12, 12) if borda < 0.75 else (46, 46, 48)
                    m[y, x, 3] = 255
        return t.fim(m)

    def vidro_liso(cor):
        """O vidro da garrafa: a cor lisa, o brilho de 1 px na vertical, o fundo mais escuro."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            m[:, 4, :3] = np.clip(m[:, 4, :3] + 70, 0, 255)
            m[12:, :, :3] *= 0.8
            if gasto:
                t.poeira(m, r, 0.2, (160, 150, 130))
            return t.fim(m)
        return gerar

    def rotulo(nome, gasto):
        """O RÓTULO de papel liso, bege, sem letra: a faixa de cor no meio e a borda rasgada."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((218, 204, 162), r, 6)
        m[6:10, :, :3] = (176, 50, 40)
        if gasto:
            t.manchas(m, r, 5, (150, 130, 90), (1.5, 3), 0.5)
        return t.fim(m)

    def americano(nome, gasto):
        """O COPO AMERICANO: o vidro quase incolor com as facetas em linhas claras de 1 px na vertical."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((176, 190, 186), r, 4)
        for x in range(1, N, 3):
            m[:, x, :3] = np.clip(m[:, x, :3] + 40, 0, 255)
        m[0:2, :, :3] = np.clip(m[0:2, :, :3] + 25, 0, 255)
        if gasto:
            t.poeira(m, r, 0.2, (150, 144, 130))
        return t.fim(m)

    def copo(cor):
        """O COPO de papel da lanchonete: o branco com a faixa de cor lisa (sem marca); o gasto pardo e mole."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((230, 228, 220) if not gasto else (204, 194, 170), r, 5)
            m[5:11, :, :3] = cor
            m[7, :, :3] = np.clip(np.array(cor, float) * 0.8, 0, 255)
            if gasto:
                t.manchas(m, r, 4, (170, 150, 110), (1.5, 3), 0.5)
            return t.fim(m)
        return gerar

    def dentro_do_copo(nome, gasto):
        """O LADO DE DENTRO do copinho e do copo (visto de cima): a borda clara e o fundo com a marca seca do café."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((214, 210, 200), r, 4)
        for y in range(N):
            for x in range(N):
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                if d < 6:
                    m[y, x, :3] = (150, 144, 134)
                if 3.5 < d < 4.5:
                    m[y, x, :3] = (110, 80, 52)
        return t.fim(m)

    def papelao_da_pizza(nome, gasto):
        """A CAIXA DE PIZZA de papelão pardo por fora: o canelado leve e a mancha de gordura que passou; sem marca."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((170, 136, 96), r, 6)
        for y in range(0, N, 3):
            m[y, :, :3] *= 0.93
        t.manchas(m, r, 2, (120, 92, 58), (2, 4), 0.5)
        if gasto:
            t.manchas(m, r, 4, (110, 90, 64), (1.5, 3), 0.5)
        return t.fim(m)

    def dentro_da_pizza(nome, gasto):
        """O LADO DE DENTRO da caixa de pizza: o papelão claro, a mancha redonda de gordura e as migalhas secas."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((206, 184, 146), r, 5)
        for y in range(N):
            for x in range(N):
                d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                if 4.5 < d < 6.5:
                    m[y, x, :3] *= 0.72
        for _ in range(8):
            y, x = r.integers(2, 14), r.integers(2, 14)
            m[y, x, :3] = (120, 80, 46)
        return t.fim(m)

    def isopor(dentro):
        """O ISOPOR da marmita: o branco amarelado com o grão das bolinhas; por dentro, os gomos e a mancha seca."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((232, 228, 206), r, 4)
            for _ in range(40):
                y, x = r.integers(N), r.integers(N)
                m[y, x, :3] = np.clip(m[y, x, :3] - 18, 0, 255)
            if dentro:
                m[:, 10, :3] *= 0.85
                t.manchas(m, r, 2, (176, 150, 100), (2, 3.5), 0.5)
            if gasto:
                t.manchas(m, r, 4, (170, 156, 120), (1.5, 3), 0.5)
            return t.fim(m)
        return gerar

    def caixinha(cor):
        """A CAIXINHA de suco: o branco com o painel de cor lisa e o furinho do canudo; sem letra."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base((226, 226, 220), r, 4)
            m[4:13, 2:14, :3] = cor
            m[1:3, 11:13, :3] = (60, 60, 60)
            if gasto:
                t.manchas(m, r, 4, (170, 160, 130), (1.5, 3), 0.5)
            return t.fim(m)
        return gerar

    def sacola(cor):
        """A SACOLA plástica fina: a cor com as rugas mais claras e mais escuras em diagonal; a gasta desbotada e suja."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            for y in range(N):
                for x in range(N):
                    if (x + 2 * y) % 7 == 0:
                        m[y, x, :3] = np.clip(m[y, x, :3] * 0.82, 0, 255)
                    elif (2 * x + y) % 9 == 0:
                        m[y, x, :3] = np.clip(m[y, x, :3] * 1.1 + 6, 0, 255)
            if gasto:
                t.manchas(m, r, 5, (130, 120, 96), (1.5, 3), 0.45)
                t.poeira(m, r, 0.15)
            return t.fim(m)
        return gerar

    def acumulado(cor_do_chao, gravetos=False):
        """O LIXO ACUMULADO pelo vento: o chão do bioma (a areia, o pó, a terra, a cinza) com os papéis, os plásticos e as latinhas
        misturados em pontos de cor (sem letra); nos gravetos, os riscos escuros."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor_do_chao, r, 12)
            cores = ((214, 210, 196), (40, 40, 42), (176, 46, 40), (44, 82, 138), (200, 170, 60), (176, 214, 206), (92, 54, 24))
            for _ in range(26):
                y, x = r.integers(N), r.integers(N)
                c = cores[r.integers(len(cores))]
                m[y, x, :3] = c
                if r.random() < 0.4:
                    m[y, (x + 1) % N, :3] = c
            if gravetos:
                for _ in range(5):
                    y, x = r.integers(N), r.integers(N - 4)
                    m[y, x:x + 4, :3] = (54, 44, 34)
            if gasto:
                t.poeira(m, r, 0.2, cor_do_chao)
            return t.fim(m)
        return gerar

    def pano(cor, listrado=False, tiras_faltando=False):
        """O PANO do guarda-chuva (o náilon): a cor com as varetas em raios mais escuros; o listrado colorido; o rasgado com as tiras
        faltando (o pano em tiras: o vazado é o rasgo)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            if listrado:
                for x in range(N):
                    if (x // 4) % 2:
                        m[:, x, :3] = (200, 190, 60) if (x // 8) % 2 else (176, 46, 40)
            for k in range(N):
                m[k, k, :3] *= 0.7
                m[k, N - 1 - k, :3] *= 0.7
            if tiras_faltando:
                for x in range(N):
                    if (x * 5) % 7 < 2:
                        m[r.integers(4, 10):, x, 3] = 0
            if gasto:
                t.manchas(m, r, 4, (120, 110, 96), (1.5, 3), 0.4)
            return t.fim(m)
        return gerar

    def lona(cor, rasgada=False):
        """A LONA do guarda-sol: os gomos alternados (a cor e a cor mais clara do sol), desbotada; sem marca; a rasgada com os rasgos."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 6)
            for y in range(N):
                for x in range(N):
                    if (x < 8) != (y < 8):
                        m[y, x, :3] = np.clip(np.array(cor, float) * 0.55 + 110, 0, 255)
            m[7:9, :, :3] *= 0.8
            m[:, 7:9, :3] *= 0.8
            if rasgada:
                for (y0, x0) in ((2, 10), (11, 3)):
                    m[y0:y0 + 3, x0:x0 + 3, 3] = 0
            t.manchas(m, r, 3, (200, 196, 180), (2, 4), 0.35)
            if gasto:
                t.manchas(m, r, 4, (120, 110, 96), (1.5, 3), 0.4)
            return t.fim(m)
        return gerar

    def borracha_de_chinelo(cor):
        """A BORRACHA do chinelo: a sola de cima clara com a marca do pé e o lado na cor."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            m = t.base(cor, r, 5)
            m[:, 0, :3] = m[:, 15, :3] = (220, 216, 206)
            if gasto:
                t.manchas(m, r, 4, (110, 100, 84), (1.5, 3), 0.45)
            return t.fim(m)
        return gerar

    def folha(amarelo):
        """A FOLHA DE JORNAL presa: as colunas em blocos de cinza e a "foto" escura (nunca letra), a beira amassada; a amarelada."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            fundo = (206, 204, 196) if not amarelo else (214, 198, 150)
            m = t.base(fundo, r, 6)
            for x0 in (1, 6, 11):
                for y0 in range(1, N - 1, 5):
                    alto = r.integers(2, 5)
                    m[y0:y0 + alto, x0:x0 + 4, :3] = m[y0:y0 + alto, x0:x0 + 4, :3] * 0.8
            m[2:6, 6:10, :3] = (90, 88, 84)
            if gasto:
                t.manchas(m, r, 6, (190, 170, 110), (2, 4), 0.5)
            return t.fim(m)
        return gerar

    def rafia(nome, gasto):
        """O SACO DE RÁFIA (a sacaria do pallet): o branco encardido com a trama em xadrez."""
        r = t.rng(nome + ("_g" if gasto else ""))
        m = t.base((214, 208, 190), r, 5)
        for y in range(N):
            for x in range(N):
                if (x + y) % 2 == 0:
                    m[y, x, :3] *= 0.93
        if gasto:
            t.manchas(m, r, 4, (150, 140, 110), (1.5, 3), 0.4)
        return t.fim(m)

    return {
        "d3i_tinta_verde": tinta((96, 116, 98)),
        "d3i_tinta_laranja": tinta((198, 120, 58)),
        "d3i_tinta_petroleo": tinta((46, 92, 102)),
        "d3i_zebra": zebra,
        "d3i_volante": volante,
        "d3i_cortina_vermelha": tiras((122, 34, 30)),
        "d3i_cortina_ambar": tiras((176, 112, 36)),
        "d3i_cortina_verde": tiras((40, 74, 52)),
        "d3i_cortina_vermelha_rasgada": tiras((122, 34, 30), faltam=(1, 3)),
        "d3i_cortina_ambar_rasgada": tiras((176, 112, 36), faltam=(0, 2, 4)),
        "d3i_solda_azul": t.metal((46, 84, 140)),
        "d3i_solda_azul_vz": venezianas((46, 84, 140)),
        "d3i_solda_laranja": t.metal((196, 108, 42)),
        "d3i_solda_laranja_vz": venezianas((196, 108, 42)),
        "d3i_cobre": cobre,
        "d3i_cilindro_preto": t.metal((34, 34, 36)),
        "d3i_cilindro_vinho": t.metal((92, 30, 36)),
        "d3i_mangueira_verde": t.plastico((44, 110, 60)),
        "d3i_mangueira_vermelha": t.plastico((150, 40, 36)),
        "d3i_ponto_bege": ponto((196, 184, 150)),
        "d3i_ponto_cinza": ponto((138, 140, 142)),
        "d3i_cartoes_cheio": porta_cartoes(set(range(12))),
        "d3i_cartoes_metade": porta_cartoes({0, 1, 3, 6, 9, 10}),
        "d3i_cartoes_vazio": porta_cartoes(set()),
        "d3i_furos": furos,
        "d3i_cartao": cartao,
        "d3i_capacete_branco": capacete((222, 222, 216)),
        "d3i_capacete_amarelo": capacete((214, 176, 40)),
        "d3i_capacete_azul": capacete((44, 86, 160)),
        "d3i_capacete_verde": capacete((52, 120, 64)),
        "d3i_capacete_vermelho": capacete((170, 44, 38)),
        "d3i_carneira": tecido_liso((46, 46, 48)),
        "d3i_raspa": tecido_liso((168, 150, 112), 12),
        "d3i_abafador_laranja": t.plastico((214, 112, 36)),
        "d3i_abafador_verde": t.plastico((80, 140, 60)),
        "d3i_couro_botina": tecido_liso((52, 40, 30)),
        "d3i_bico_de_aco": t.metal((150, 152, 156)),
        "d3i_rasgo": rasgo,
        "d3i_dentro_do_saco": tecido_liso((14, 14, 16), 4),
        "d3i_vidro_incolor": vidro_liso((176, 196, 188)),
        "d3i_vidro_vinho": vidro_liso((30, 58, 34)),
        "d3i_vidro_dentro": tecido_liso((36, 22, 12), 4),
        "d3i_rotulo": rotulo,
        "d3i_copinho": tecido_liso((232, 230, 224), 4),
        "d3i_copo_dentro": dentro_do_copo,
        "d3i_copo_vermelho": copo((176, 46, 40)),
        "d3i_copo_amarelo": copo((214, 176, 40)),
        "d3i_copo_azul": copo((44, 82, 150)),
        "d3i_copo_branco": copo((210, 210, 204)),
        "d3i_tampa_de_copo": t.plastico((214, 214, 208)),
        "d3i_canudo_vermelho": t.plastico((200, 40, 40)),
        "d3i_canudo_azul": t.plastico((40, 110, 200)),
        "d3i_vidro_americano": americano,
        "d3i_pizza": papelao_da_pizza,
        "d3i_pizza_dentro": dentro_da_pizza,
        "d3i_isopor": isopor(False),
        "d3i_isopor_dentro": isopor(True),
        "d3i_papel_pardo": tecido_liso((164, 128, 86), 8),
        "d3i_caixinha_laranja": caixinha((222, 120, 40)),
        "d3i_caixinha_verde": caixinha((60, 140, 70)),
        "d3i_caixinha_azul": caixinha((50, 96, 176)),
        "d3i_sacola_branca": sacola((222, 220, 210)),
        "d3i_sacola_azul": sacola((60, 96, 170)),
        "d3i_sacola_preta": sacola((38, 38, 40)),
        "d3i_sacola_leitosa": sacola((196, 200, 196)),
        "d3i_acumulado_areia": acumulado((176, 146, 104)),
        "d3i_acumulado_po": acumulado((132, 130, 126)),
        "d3i_acumulado_terra": acumulado((112, 84, 60)),
        "d3i_acumulado_cinza": acumulado((86, 82, 78), gravetos=True),
        "d3i_pano_preto": pano((34, 34, 38)),
        "d3i_pano_marinho": pano((32, 40, 72)),
        "d3i_pano_cinza": pano((112, 114, 118)),
        "d3i_pano_listrado": pano((214, 210, 196), listrado=True),
        "d3i_pano_preto_tiras": pano((34, 34, 38), tiras_faltando=True),
        "d3i_chinelo_azul": borracha_de_chinelo((50, 90, 170)),
        "d3i_chinelo_preto": borracha_de_chinelo((40, 40, 42)),
        "d3i_chinelo_amarelo": borracha_de_chinelo((214, 182, 50)),
        "d3i_chinelo_verde": borracha_de_chinelo((60, 140, 70)),
        "d3i_tenis_branco": tecido_liso((222, 222, 216), 5),
        "d3i_tenis_azul": tecido_liso((52, 70, 128), 6),
        "d3i_sola_branca": t.plastico((232, 230, 222)),
        "d3i_couro_preto": t.plastico((28, 26, 26)),
        "d3i_bone_vermelho": tecido_liso((156, 50, 44)),
        "d3i_bone_azul": tecido_liso((46, 66, 120)),
        "d3i_bone_cinza": tecido_liso((120, 120, 118)),
        "d3i_lona_vermelha": lona((176, 44, 40)),
        "d3i_lona_amarela": lona((214, 176, 40)),
        "d3i_lona_azul": lona((44, 86, 160)),
        "d3i_lona_branca": lona((222, 220, 210)),
        "d3i_lona_vermelha_rasgada": lona((176, 44, 40), rasgada=True),
        "d3i_folha": folha(False),
        "d3i_folha_amarela": folha(True),
        "d3i_rafia": rafia,
        "d3i_bombona_azul": t.plastico((40, 80, 160)),
        "d3i_saco_de_papel": tecido_liso((196, 176, 132), 6),
    }


# ======================================================================================================== os auxiliares


def _giro(angulo, cx=8, cz=8, cy=0):
    return {"origin": [cx, cy, cz], "axis": "y", "angle": angulo} if angulo else None


def _giro_z(angulo, cx, cy, cz=8):
    return {"origin": [cx, cy, cz], "axis": "z", "angle": angulo} if angulo else None


def _giro_x(angulo, cy, cz, cx=8):
    return {"origin": [cx, cy, cz], "axis": "x", "angle": angulo} if angulo else None


def _rodar(caixas, rot):
    """As caixas com a mesma rotação (só as que ainda não têm uma)."""
    return [{**c, "rot": c["rot"] or rot} for c in caixas]


def _moldura(g, x0, y0, z0, x1, y1, z1, mat, e=1.0):
    """O anel quadrado deitado (o rolo do cabo de solda, a boca do copo): as 4 barras de espessura 'e' no plano y0..y1."""
    B = g.B
    return [B((x0, y0, z0), (x1, y1, z0 + e), mat), B((x0, y0, z1 - e), (x1, y1, z1), mat), B((x0, y0, z0 + e), (x0 + e, y1, z1 - e), mat),
            B((x1 - e, y0, z0 + e), (x1, y1, z1 - e), mat)]


# ======================================================================================================== a indústria por dentro


TINTAS = ("d3i_tinta_verde", "d3i_tinta_laranja", "d3i_tinta_petroleo")


def _volante(g, tinta, correia=True):
    """O VOLANTE de 12 px de pé no lado leste (o aro, o cubo e os raios pintados na face), a correia até o motor no pé."""
    B = g.B
    a = B((13.5, 16.8, 2), (15, 25.2, 14), "ferro_escuro", {"east": "d3i_volante", "west": "d3i_volante"},
          uvs={"east": [0, 2.4, 16, 13.6], "west": [0, 2.4, 16, 13.6]})
    b = B((13.6, 15, 3.8), (14.9, 27, 12.2), "ferro_escuro", {"east": "d3i_volante", "west": "d3i_volante"},
          uvs={"east": [2.4, 0, 13.6, 16], "west": [2.4, 0, 13.6, 16]})
    c = [a, b, B((13, 20, 7), (15.5, 22, 9), "cromado")]
    if correia:
        c += [B((13.9, 6, 9.6), (14.5, 15.4, 10.2), "borracha"), B((13.9, 6, 12.4), (14.5, 16.2, 13), "borracha")]
    return c


def _prensa(g, tinta, colunas=False, correia=True, volante=True, grade="lugar", chapa=False):
    """A PRENSA EXCÊNTRICA (IN 3, ⚑): de corpo em C (a coluna de trás, a cabeça em cima, a mesa embaixo; a garganta aberta na frente com o
    martelo parado a meio curso e a borda listrada) ou de duas colunas (a hidráulica, o cilindro na coroa); o VOLANTE de pé no lado com a
    correia até o motor, sem a correia (caída no chão) ou sem o volante (o eixo nu); o pedal; a GRADE da frente no lugar, aberta (presa no
    batente) ou arrancada no chão (na célula da frente, o corredor do operador); a chapa esquecida debaixo do martelo."""
    B = g.B
    c = []
    if not colunas:
        c += [B((2.5, 0, 3), (13, 2, 14.5), tinta), B((3, 2, 9), (13, 21, 14.5), tinta), B((3, 20, 3), (13, 27.5, 14.5), tinta),
              B((4, 2, 3.2), (12, 11, 9), tinta), B((4.5, 11, 3.5), (11.5, 12, 8.5), "ferro_escuro"),
              B((5.5, 15, 3.8), (10.5, 20, 8.5), "ferro_escuro", {"north": "d3i_zebra"}),
              # o motor no pé, do lado do volante
              B((12.5, 2, 10.5), (15.5, 7, 14), "ferro_escuro"),
              # o pedal e a haste
              B((6, 0, 0.5), (10, 1, 3), "ferro_escuro"), B((7.5, 1, 2.2), (8.5, 4, 3.2), "ferro_escuro")]
        if volante:
            c += _volante(g, tinta, correia)
        else:
            c.append(B((13, 20, 7), (14.6, 22, 9), "cromado"))
        if chapa:
            c.append(B((5, 12, 4), (11, 12.4, 8), "aco_cinza"))
        if grade == "lugar":
            c += [B((3, 2, 2), (4, 17, 3), "ferro_escuro"), B((4, 11, 2.1), (12, 16, 2.4), "grade", {"north": "grade", "south": "grade"})]
        elif grade == "aberta":
            c += [B((3, 2, 2), (4, 17, 3), "ferro_escuro"), B((3.1, 11, -6), (3.4, 16, 2), "grade", {"east": "grade", "west": "grade"})]
        else:
            c += [B((3, 2, 2), (4, 17, 3), "ferro_escuro"), B((4, 0, -9), (12, 0.3, -3), "grade", {"up": "grade", "down": "grade"})]
        if not correia and volante:
            c += _moldura(g, 13.2, 0, 1, 16, 0.3, 7, "borracha", 0.6)
        return c
    # a de duas colunas (a hidráulica)
    c += [B((2, 0, 3), (14, 3, 13), tinta), B((2.5, 3, 7), (4.5, 26, 9), tinta), B((11.5, 3, 7), (13.5, 26, 9), tinta),
          B((2, 24, 4), (14, 29, 12), tinta), B((6, 29, 6), (10, 31, 10), "cromado"), B((4, 3, 4), (12, 9, 12), "ferro_escuro"),
          B((4.6, 16, 4.6), (11.4, 20, 11.4), "ferro_escuro", {"north": "d3i_zebra", "south": "d3i_zebra"}),
          B((7.4, 20, 7.4), (8.6, 24, 8.6), "cromado")]
    if chapa:
        c.append(B((5, 9, 5), (11, 9.4, 11), "aco_cinza"))
    return c


def variantes_da_prensa(g):
    v, l, p = TINTAS
    return [lambda: _prensa(g, l, correia=False), lambda: _prensa(g, p, volante=False, grade="aberta"),
            lambda: _prensa(g, v, grade="chao", chapa=True), lambda: _prensa(g, l, chapa=True), lambda: _prensa(g, p, colunas=True),
            lambda: _prensa(g, l, colunas=True, chapa=True), lambda: _prensa(g, p, grade="aberta")]


def _cortina(g, tiras, caida=False):
    """A CORTINA DE SOLDA (IN 4): o quadro de cano de 1 px nos pés em T com as rodinhas e as tiras de PVC no meio; a CAÍDA, o quadro deitado
    no chão em diagonal (cabe no bloco)."""
    B = g.B
    c = []
    for x in (0.4, 14.6):
        c += [B((x, 0, 4), (x + 1, 1, 5.5), "borracha"), B((x, 0, 10.5), (x + 1, 1, 12), "borracha"), B((x, 1, 4), (x + 1, 2, 12), "cromado"),
              B((x, 2, 7.5), (x + 1, 26, 8.5), "cromado")]
    c += [B((0.4, 25, 7.5), (15.6, 26, 8.5), "cromado"),
          B((1.4, 3, 7.8), (14.6, 25, 8.2), tiras, uvs={"north": [0, 0, 16, 16], "south": [0, 0, 16, 16]})]
    if not caida:
        return c
    # deitada: o mesmo quadro, com o alto (y) virado para o leste no chão; depois girado 45 graus em volta do meio
    deitado = []
    for k in c:
        a, b = k["de"], k["ate"]
        de = [a[1] * 0.7 - 1, a[2] - 7.6, a[0] * 0.7 + 2.5]
        ate = [b[1] * 0.7 - 1, b[2] - 7.6, b[0] * 0.7 + 2.5]
        lo = [min(de[i], ate[i]) for i in range(3)]
        hi = [max(de[i], ate[i]) for i in range(3)]
        lo[1] = max(0, lo[1])
        hi[1] = max(lo[1] + 0.4, hi[1])
        faces = dict(k["faces"])
        nova = B(tuple(lo), tuple(hi), k["mat"], faces, rot=_giro(45))
        if k.get("uvs"):
            nova["uvs"] = {"up": [0, 0, 16, 16], "down": [0, 0, 16, 16]}
        deitado.append(nova)
    return deitado


def _maquina_de_solda(g, cor="azul", cabos=True, aberta=False):
    """A MÁQUINA DE SOLDA (IN 4) nas rodinhas, com as venezianas, a alça; os dois cabos pretos enrolados em cima com a garra; sem os cabos
    (o cobre levado: os bornes nus); ABERTA, sem o painel do leste (caído no chão ao lado): o transformador e as bobinas de cobre à mostra e
    as faces de dentro das paredes desenhadas."""
    B = g.B
    liso = "d3i_solda_" + cor
    vz = liso + "_vz"
    c = [B((3.5, 0, 4.5), (5, 1.5, 6), "borracha"), B((11, 0, 4.5), (12.5, 1.5, 6), "borracha"), B((3.5, 0, 10), (5, 1.5, 11.5), "borracha"),
         B((11, 0, 10), (12.5, 1.5, 11.5), "borracha")]
    if not aberta:
        c += [B((3, 1.5, 4), (13, 10.5, 12), liso, {"east": vz, "west": vz}), B((5, 10.5, 7.5), (11, 11.5, 8.5), "ferro_escuro"),
              B((5, 6.5, 3.6), (6, 7.5, 4), "cromado"), B((10, 6.5, 3.6), (11, 7.5, 4), "cromado")]
        if cabos:
            c += _moldura(g, 3.5, 10.5, 4.5, 7.5, 11.6, 11.5, "borracha") + _moldura(g, 8.5, 10.5, 4.5, 12.5, 11.4, 11.5, "borracha")
            c += [B((12.5, 6, 3), (13.5, 10.5, 4), "borracha"), B((12.3, 5, 2.6), (13.7, 6.2, 4.2), "cromado")]
        return c
    # aberta: a casca de 5 lados (as faces de dentro também desenhadas) e o miolo
    c += [B((3, 1.5, 4), (12.6, 2.5, 12), liso), B((3, 2.5, 4), (4, 10.5, 12), liso, {"west": vz}), B((4, 2.5, 4), (12.6, 10.5, 5), liso),
          B((4, 2.5, 11), (12.6, 10.5, 12), liso), B((3, 9.5, 5), (12.6, 10.5, 11), liso),
          B((6.5, 2.5, 6.5), (9.5, 8, 9.5), "ferro_escuro"), B((5.5, 3, 6), (6.5, 7.5, 10), "d3i_cobre"), B((9.5, 3, 6), (10.5, 7.5, 10), "d3i_cobre"),
          # o painel do leste caído no chão, ao lado
          B((12.8, 0, 3.5), (16, 0.6, 12.5), liso, {"up": vz})]
    return c


def _carrinho_de_oxicorte(g, dois=True):
    """O CARRINHO DE OXICORTE (IN 4; a arte do cilindro da enfermaria, a mesma caixa de pé): as rodas atrás, a base, os dois montantes com a
    alça, os cilindros preto e vinho com a válvula e as mangueiras verde e vermelha penduradas no gancho; com um cilindro faltando."""
    B = g.B
    c = [B((2.5, 1, 5), (13.5, 2, 11), "ferro_escuro"), B((3, 2, 10), (4, 16, 11), "ferro_escuro"), B((12, 2, 10), (13, 16, 11), "ferro_escuro"),
         B((3, 15, 10), (13, 16, 11), "ferro_escuro"), B((1, 0, 9), (2.5, 4, 13), "borracha"), B((13.5, 0, 9), (15, 4, 13), "borracha"),
         B((2.5, 1.5, 10.5), (13.5, 2.5, 11.5), "cromado"),
         B((4, 2, 6), (8, 14, 10), "d3i_cilindro_preto"), B((5, 14, 7), (7, 15, 9), "cromado"),
         B((13, 8, 10.4), (14, 9, 11), "cromado"), B((13.2, 4, 10.6), (14, 9, 11.2), "d3i_mangueira_verde"),
         B((13.4, 3, 11.2), (14.2, 9, 11.8), "d3i_mangueira_vermelha")]
    if dois:
        c += [B((8.5, 2, 6), (12, 13, 10), "d3i_cilindro_vinho"), B((9.3, 13, 7), (11.2, 14, 9), "cromado")]
    return c


def _tombado_no_chao(g, caixas):
    """O desenho caído de costas no chão (o tombar do gerador: a frente para baixo)."""
    return g.tombar(caixas)


def variantes_do_posto(g):
    return [lambda: _cortina(g, "d3i_cortina_ambar"), lambda: _cortina(g, "d3i_cortina_verde"),
            lambda: _cortina(g, "d3i_cortina_vermelha_rasgada"), lambda: _cortina(g, "d3i_cortina_ambar_rasgada"),
            lambda: _cortina(g, "d3i_cortina_vermelha", caida=True),
            lambda: _maquina_de_solda(g, "azul"), lambda: _maquina_de_solda(g, "laranja"), lambda: _maquina_de_solda(g, "azul", cabos=False),
            lambda: _maquina_de_solda(g, "laranja", aberta=True), lambda: _carrinho_de_oxicorte(g),
            lambda: _carrinho_de_oxicorte(g, dois=False), lambda: _tombado_no_chao(g, _carrinho_de_oxicorte(g))]


def _esteira(g, carga=None, faltando=(), ponta=False, caida=False, caixa_do_lado=False):
    """A ESTEIRA DE ROLETES (IN 7, ⚑; a família de desenho da esteira de bagagem da 2A: os perfis, os roletes, os pés), a reta ao longo de x:
    os dois perfis de chapa galvanizada (2 px) a 8 px do chão, os 7 roletes de través nos pés de cantoneira (as vizinhas emendam: o perfil
    corre o bloco inteiro); a carga parada em cima (a caixa de papelão, o saco de papel, a bombona); a PONTA com o batente; GASTA (os
    roletes faltando); CAÍDA (o pé do leste dobrado, o trecho inclinado até o chão); a caixa caída do lado, no chão."""
    B = g.B
    trecho = [B((0, 8, 3), (16, 10, 4), "d3a_galvanizado"), B((0, 8, 12), (16, 10, 13), "d3a_galvanizado")]
    for i in range(7):
        if i in faltando:
            continue
        x = 0.8 + i * 2.2
        trecho.append(B((x, 8.3, 4), (x + 1.5, 9.8, 12), "cromado"))
    if carga == "caixa":
        trecho.append(B((4, 9.8, 5), (11, 14.8, 11), "papelao"))
    elif carga == "saco":
        trecho += [B((3, 9.8, 5), (12, 13, 11), "d3i_saco_de_papel"), B((11.5, 9.8, 6), (12.5, 12, 10), "d3i_saco_de_papel")]
    elif carga == "bombona":
        trecho += decoracao3_fora._cil_y(g, 8, 8, 5, 9.8, 16.5, "d3i_bombona_azul") + [B((7, 16.5, 7), (9, 17.2, 9), "d3i_bombona_azul")]
    if ponta:
        trecho.append(B((14.5, 8, 3), (16, 12, 13), "ferro_escuro"))
    pes = []
    for x in (1, 14):
        if caida and x == 14:
            pes += [B((14, 0, 3), (15, 2.6, 4), "ferro_escuro"), B((14, 0, 12), (15, 2.6, 13), "ferro_escuro"),
                    B((13, 0, 4), (16, 0.6, 5), "ferro_escuro", rot=_giro(22.5, 14.5, 4.5))]
            continue
        pes += [B((x, 0, 3), (x + 1, 8, 4), "ferro_escuro"), B((x, 0, 12), (x + 1, 8, 13), "ferro_escuro"),
                B((x, 2, 4), (x + 1, 3, 12), "ferro_escuro")]
    if caida:
        trecho = _rodar(trecho, _giro_z(-22.5, 1.5, 8))
    c = trecho + pes
    if caixa_do_lado:
        c.append(B((5, 0, 13.2), (10.5, 4.5, 16), "papelao", rot=_giro(22.5, 7.75, 14.6)))
    return c


def _esteira_curva(g):
    """A CURVA de 90 graus (vem do oeste e vira para o sul): os perfis de fora e de dentro, os roletes em leque."""
    B = g.B
    c = [B((0, 8, 3), (13, 10, 4), "d3a_galvanizado"), B((12, 8, 4), (13, 10, 16), "d3a_galvanizado"),
         B((0, 8, 12), (4, 10, 13), "d3a_galvanizado"), B((3, 8, 13), (4, 10, 16), "d3a_galvanizado")]
    for x in (0.8, 3):
        c.append(B((x, 8.3, 4), (x + 1.5, 9.8, 12), "cromado"))
    for z in (14.5, 12.3):
        c.append(B((4, 8.3, z - 1.5), (12, 9.8, z), "cromado"))
    for ang in (-22.5, -45):
        c.append(B((5.2, 8.35, 4), (6.7, 9.75, 11.5), "cromado", rot=_giro(ang, 4, 12, 9)))
    for (x, z) in ((1, 3), (11.5, 3), (11.5, 14.5), (1, 11.5)):
        c.append(B((x, 0, z), (x + 1, 8, z + 1), "ferro_escuro"))
    return c


def _esteira_solta(g):
    """O TRECHO SOLTO largado de lado no chão: os perfis um sobre o outro, os roletes de pé entre eles, os pés deitados."""
    B = g.B
    c = [B((0, 0, 6), (16, 2, 8), "d3a_galvanizado"), B((0, 8, 6), (16, 10, 8), "d3a_galvanizado")]
    for i in range(7):
        x = 0.8 + i * 2.2
        c.append(B((x, 2, 6.3), (x + 1.5, 8, 7.7), "cromado"))
    for x in (1, 14):
        c += [B((x, 0, 8), (x + 1, 1, 15), "ferro_escuro"), B((x, 8, 8), (x + 1, 9, 15), "ferro_escuro")]
    return c


def variantes_da_esteira(g):
    return [lambda: _esteira(g, "caixa"), lambda: _esteira(g, "saco"), lambda: _esteira(g, "bombona"), lambda: _esteira_curva(g),
            lambda: _esteira(g, ponta=True), lambda: _esteira(g, faltando=(1, 4, 5)), lambda: _esteira(g, caida=True, faltando=(3,)),
            lambda: _esteira(g, caixa_do_lado=True), lambda: _esteira_solta(g)]


def _relogio_de_ponto(g, cor="bege", cartoes="cheio", sem_vidro=False, arrancado=False):
    """O RELÓGIO DE PONTO (IN 22) na parede (o CIMA: o bloco de cima do piso, as costas em z = 16): a caixa bege ou cinza com o mostrador
    do relógio de parede de hoje (o mesmo desenho, só os traços), a fenda do cartão e a alavanca; ao lado, o PORTA-CARTÕES (cheio, pela
    metade, vazio); sem o vidro (o mostrador fundo, a moldura); ARRANCADO (só a marca e os 4 furos na parede: o relógio caído e os cartões
    no chão são as variantes do chão, postas na célula de baixo; o de parede não desce para o bloco do chão, a regra da 2A)."""
    B = g.B
    caixa = "d3i_ponto_" + cor
    c = [B((10, 0.5, 15), (15.5, 15.5, 16), caixa, {"north": "d3i_cartoes_" + cartoes}, uvs={"north": [0, 0, 16, 16]})]
    if not arrancado:
        c += [B((1, 2, 12), (8.5, 14, 16), caixa), B((2.5, 4.5, 11.8), (7, 5, 12), "ferro_escuro"), B((8.5, 9, 13), (9.3, 12, 14), "ferro_escuro")]
        if sem_vidro:
            c += [B((2, 7, 11.6), (7.5, 7.6, 12), "ferro_escuro"), B((2, 12, 11.6), (7.5, 12.6, 12), "ferro_escuro"),
                  B((2.4, 7.6, 12.2), (7.1, 12, 12.4), "plastico_preto", {"north": "mostrador_2"}, uvs={"north": [0, 0, 16, 16]})]
        else:
            c.append(B((2, 7, 11.8), (7.5, 12.5, 12), "plastico_preto", {"north": "mostrador_0"}, uvs={"north": [0, 0, 16, 16]}))
    else:
        c.append(B((0.5, 1.5, 15.9), (9, 14.5, 16), "d3i_furos", sem=("south", "east", "west", "up", "down"), uvs={"north": [0, 0, 16, 16]}))
    return c


def _relogio_no_chao(g, cartoes=2, relogio=None):
    """O QUE CAIU DO RELÓGIO DE PONTO no chão (a variante do chão, na célula debaixo dele): os cartões bege espalhados (de 1 a 6) e, no
    arrancado, o relógio caído de costas com o mostrador para cima."""
    B = g.B
    c = []
    if relogio:
        c.append(B((1.5, 0, 3), (9, 3.5, 11), "d3i_ponto_" + relogio, {"up": "mostrador_1"}, uvs={"up": [0, 0, 16, 16]}, rot=_giro(22.5, 5, 7)))
    lugares = ((3, 2), (6, 7), (9.5, 4), (12, 9), (2, 10), (7.5, 12))
    for k in range(cartoes):
        x, z = lugares[k]
        c.append(B((x, 0, z), (x + 2, 0.2, z + 4), "d3i_cartao", rot=_giro((-22.5, 22.5, 45, 0, -45, 22.5)[k], x + 1, z + 2)))
    return c


def variantes_do_relogio_de_ponto(g):
    return [lambda: _relogio_de_ponto(g, cartoes="metade"), lambda: _relogio_de_ponto(g, "cinza"),
            lambda: _relogio_de_ponto(g, "cinza", "vazio"), lambda: _relogio_de_ponto(g, cartoes="metade", sem_vidro=True),
            lambda: _relogio_de_ponto(g, "cinza", "metade", sem_vidro=True), lambda: _relogio_de_ponto(g, cartoes="cheio", arrancado=True),
            lambda: _relogio_de_ponto(g, "cinza", "vazio", arrancado=True),
            # os do chão (8 a 11)
            lambda: _relogio_no_chao(g, 2), lambda: _relogio_no_chao(g, 5), lambda: _relogio_no_chao(g, 1, "bege"),
            lambda: _relogio_no_chao(g, 6, "cinza")]


def _deslocar(g, caixas, dx):
    """As caixas 'dx' px para o lado (x), com a UV de antes (a de cada face fica a do lugar de onde saíram: a textura não espreme na beira)."""
    novas = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        uvs = dict(c.get("uvs") or {})
        for f in ("north", "south", "east", "west", "up", "down"):
            uvs.setdefault(f, g.uv(f, [a[0], a[1] - c.get("uvdy", 0), a[2]], [b[0], b[1] - c.get("uvdy", 0), b[2]]))
        rot = dict(c["rot"], origin=[c["rot"]["origin"][0] + dx, c["rot"]["origin"][1], c["rot"]["origin"][2]]) if c["rot"] else None
        novas.append({**c, "de": [a[0] + dx, a[1], a[2]], "ate": [b[0] + dx, b[1], b[2]], "rot": rot, "uvs": uvs})
    return novas


# o dominó: a prateleira inclinada 22,5 graus sobre a beira de baixo do lado para onde cai, com o pé escorregado o bastante para o canto de
# cima encostar na beira do bloco (onde está a seguinte): 26 px de montante × sen 22,5°
TOPO_NA_SEGUINTE = 26 * 0.38268343236508984


def _porta_pallet(g, caido=None, carga="caixas", inclinada=0):
    """A PRATELEIRA PORTA-PALLET de hoje (os montantes laranja, as longarinas azuis, os dois estrados) e o ANDAR CAÍDO (IN 21, a variante): a
    longarina da frente do andar solta de um lado e pendurada (presa no montante do oeste) ou caída inteira no chão, o estrado escorregado e
    caído de frente no chão (na célula da frente: o corredor) com as caixas, os sacos de ráfia ou vazio; o DOMINÓ ('inclinada' 1 para o
    leste, -1 para o oeste): a prateleira tombada de lado 22,5 graus, de pé só na beira de baixo do lado para onde cai, o pé escorregado e o
    canto de cima apoiado na seguinte (na beira do bloco); a de trás, do mesmo jeito, apoiada nela."""
    B = g.B
    c = []
    for x in (0, 14.5):
        for z in (1, 13.5):
            c.append(B((x, 0, z), (x + 1.5, 26, z + 1.5), "aco_laranja"))
    niveis = {"baixo": 8, "cima": 21}
    for nome, y in niveis.items():
        c.append(B((0, y, 13.5), (16, y + 1.5, 15), "aco_azul"))
        if caido == nome:
            # a longarina da frente presa só no montante do oeste, pendurada
            c.append(B((0.6, y, 1), (16, y + 1.5, 2.5), "aco_azul", rot=_giro_z(-22.5, 0.75, y + 0.75, 1.75)))
            continue
        if caido == "inteira" and nome == "baixo":
            c.append(B((0, 0, -1.5), (16, 1.5, 0), "aco_azul"))
            continue
        c += [B((0, y, 1), (16, y + 1.5, 2.5), "aco_azul"), B((1.5, y + 1.5, 2), (14.5, y + 2.5, 14), "madeira_clara")]
    if caido is None:
        c.append(B((3, 10, 4), (9, 15, 11), "papelao"))
    elif caido == "inteira":
        # o estrado do andar de baixo descendo da longarina de trás até o chão
        c.append(B((1.5, 0.5, 2), (14.5, 1.5, 14), "madeira_clara", rot=_giro_x(-22.5, 1, 14)))
    else:
        # o estrado caído de frente no chão, metade na célula da frente, e a carga em volta
        # o giro de 22,5 (o jogo só aceita 0, 22,5 e 45 graus: o de 12 virava o cubo roxo do modelo que falta); o estrado de 12 × 12 cabe
        # na largura do bloco depois do giro
        c.append(B((2, 0, -6.5), (14, 1, 5.5), "madeira_clara", rot=_giro(-22.5, 8, -0.5)))
        if carga == "caixas":
            c += [B((2, 1, -5), (7, 6, 0), "papelao", rot=_giro(22.5, 4.5, -2.5)), B((9, 0, -9), (14, 4, -4), "papelao", rot=_giro(-22.5, 11.5, -6.5)),
                  B((8, 1, 1), (12, 5, 5), "papelao")]
        elif carga == "sacos":
            c += [B((2, 1, -6), (8, 4, -1), "d3i_rafia", rot=_giro(22.5, 5, -3.5)), B((8.5, 0, -8), (14.5, 3, -3), "d3i_rafia"),
                  B((7, 1, 0), (13, 4, 4.5), "d3i_rafia", rot=_giro(-22.5, 10, 2.25))]
    if inclinada > 0:
        # para o leste: o giro negativo em z (o topo vai para +x) sobre a beira de baixo do leste; o pé escorrega para o oeste
        c = _deslocar(g, _rodar(c, _giro_z(-22.5, 16, 0)), -TOPO_NA_SEGUINTE)
    elif inclinada < 0:
        c = _deslocar(g, _rodar(c, _giro_z(22.5, 0, 0)), TOPO_NA_SEGUINTE)
    return c


def variantes_da_porta_pallet(g):
    """As variantes 1 a 7 (a 0 é a de hoje): o andar caído (1 o de baixo com as caixas, 2 o de cima, 3 a longarina caída inteira, 4 o de
    baixo com os sacos, 5 o de cima vazio) e o dominó (6 tombada para o leste, 7 para o oeste)."""
    return [lambda: _porta_pallet(g, "baixo"), lambda: _porta_pallet(g, "cima"), lambda: _porta_pallet(g, "inteira"),
            lambda: _porta_pallet(g, "baixo", "sacos"), lambda: _porta_pallet(g, "cima", None),
            lambda: _porta_pallet(g, inclinada=1), lambda: _porta_pallet(g, inclinada=-1)]


BOTINA = {"sola": "borracha", "couro": "d3i_couro_botina", "bico": "d3i_bico_de_aco", "dentro": "d3i_dentro_do_saco"}


def _capacete_emborcado(g, cor, x=4.5, z=4.5, carneira=True, ang=0):
    """O CAPACETE EMBORCADO (IN 24; o de obra dos capacetes no gancho de hoje): a casca de boca para cima, com a aba, as faces de dentro
    desenhadas e a CARNEIRA à mostra (as fitas cruzadas e a coroa de dentro); o gasto sem a carneira."""
    B = g.B
    mat = "d3i_capacete_" + cor
    c = [B((x + 0.5, 0, z + 0.5), (x + 6.5, 1, z + 6.5), mat), B((x, 1, z), (x + 7, 3.5, z + 1), mat), B((x, 1, z + 6), (x + 7, 3.5, z + 7), mat),
         B((x, 1, z + 1), (x + 1, 3.5, z + 6), mat), B((x + 6, 1, z + 1), (x + 7, 3.5, z + 6), mat),
         B((x - 0.5, 3.5, z - 2), (x + 7.5, 4, z + 0.5), mat), B((x - 0.4, 3.5, z + 6.6), (x + 7.4, 3.9, z + 7.4), mat)]
    if carneira:
        c += [B((x + 1, 1.6, z + 3.1), (x + 6, 2, z + 3.9), "d3i_carneira"), B((x + 3.1, 1.6, z + 1), (x + 3.9, 2, z + 6), "d3i_carneira"),
              B((x + 1, 2, z + 1), (x + 6, 2.6, z + 1.5), "d3i_carneira")]
    return _rodar(c, _giro(ang, x + 3.5, z + 3.5))


def _luvas(g, x=3, z=3, ang=0):
    """As LUVAS DE RASPA (o par cinza-amarelado encolhido, os dedos dobrados)."""
    B = g.B
    c = [B((x, 0, z), (x + 4, 1.5, z + 4.5), "d3i_raspa"), B((x + 0.3, 0, z - 1.5), (x + 3.7, 1, z), "d3i_raspa"),
         B((x + 4.5, 0, z + 1), (x + 8, 1.2, z + 5), "d3i_raspa"), B((x + 4.8, 0, z + 5), (x + 7.6, 0.9, z + 6.4), "d3i_raspa")]
    return _rodar(c, _giro(ang, x + 4, z + 2))


def _abafador(g, cor, x=3.5, z=5, ang=0):
    """O ABAFADOR de concha (o protetor auricular): as duas conchas e a haste em U deitadas no chão."""
    B = g.B
    mat = "d3i_abafador_" + cor
    c = [B((x, 0, z), (x + 3, 2.5, z + 5), mat), B((x + 6, 0, z), (x + 9, 2.5, z + 5), mat), B((x + 1, 0.3, z - 1.6), (x + 8, 1.1, z - 0.8), "plastico_preto"),
         B((x + 1, 0.3, z - 0.8), (x + 1.8, 1.1, z + 0.4), "plastico_preto"), B((x + 7.2, 0.3, z - 0.8), (x + 8, 1.1, z + 0.4), "plastico_preto")]
    return _rodar(c, _giro(ang, x + 4.5, z + 2.5))


def _botinas(g, x=3, z=5, uma=False, rachada=False):
    """O PAR DE BOTINAS de segurança (o módulo do calçado: a botina, com o bico de aço aparecendo no couro gasto): uma em pé, a outra
    deitada; a gasta sozinha."""
    els = calcado.botina(x, z, de_pe=True, rachada=rachada)
    if not uma:
        els += calcado.botina(x + 5.5, z + 1, de_pe=False, giro=22.5)
    return decoracao3_2a._do_calcado(g, els, BOTINA)


def variantes_dos_epis(g):
    return [lambda: _capacete_emborcado(g, "branco"), lambda: _capacete_emborcado(g, "amarelo", ang=22.5),
            lambda: _capacete_emborcado(g, "azul", ang=-22.5), lambda: _capacete_emborcado(g, "verde"), lambda: _capacete_emborcado(g, "vermelho", ang=45),
            lambda: _luvas(g, ang=22.5), lambda: _abafador(g, "laranja"), lambda: _abafador(g, "verde", ang=-22.5),
            lambda: _botinas(g, 1.5, 8, uma=True) + _capacete_emborcado(g, "amarelo", 7.5, 2.5),
            lambda: _luvas(g, 1, 1) + _abafador(g, "laranja", 5, 9),
            lambda: _botinas(g, 0.5, 9) + _capacete_emborcado(g, "branco", 8, 1.5) + _luvas(g, 1, 2, ang=-22.5),
            lambda: _botinas(g, 6, 5, uma=True, rachada=True) + _capacete_emborcado(g, "amarelo", 1, 1, carneira=False)]


# ======================================================================================================== a rua: o lixo de verdade


SACOS = ("saco", "saco_verde", "saco_azul")


def _saco_rasgado(g, mat):
    """O SACO RASGADO DE LADO (RU 8): o saco mais baixo do lado do rasgo (murcho), a boca escura do rasgo com as beiras em dentes e o LEQUE
    do que saiu dele no chão (a latinha deitada, o copinho, a garrafa, o papel amassado)."""
    B = g.B
    return [B((3, 0, 4), (9.5, 7, 12), mat), B((4, 7, 5), (8.5, 8, 11), mat), B((5.5, 8, 7), (7.5, 10, 9), mat), B((9.5, 0, 4.5), (11.5, 4.5, 11.5), mat),
            B((11.5, 0.6, 6), (11.55, 3.8, 10), "d3i_rasgo", sem=("north", "south", "west", "up", "down"), uvs={"east": [0, 0, 16, 16]}),
            B((12, 0, 4.5), (14.8, 1.6, 6.1), "lata_vermelha", rot=_giro(22.5, 13.4, 5.3)), B((12.5, 0, 9.5), (14, 1.5, 11), "d3i_copinho"),
            B((12.2, 0, 7.2), (16, 1.4, 8.6), "pet", rot=_giro(-22.5, 14, 7.9)), B((12.6, 0, 11.6), (14.8, 0.9, 13.6), "jornal")]


def _saco_pelo_no(g, mat):
    """O SACO ABERTO PELO NÓ (RU 8), tombado: o saco deitado com a boca desamarrada aberta (o lado de dentro preto à mostra) e o lixo
    saindo por ela no chão."""
    B = g.B
    return [B((2, 0, 4.5), (10.5, 6, 11.5), mat), B((10.5, 0.5, 5.5), (11.5, 5.5, 10.5), "d3i_dentro_do_saco"),
            B((10.5, 5.5, 5.5), (11.8, 6.3, 10.5), mat), B((10.5, 0, 5), (11.8, 0.5, 11), mat),
            B((11.5, 0, 6), (15, 0.6, 10.5), "lixo"), B((13, 0, 4), (15.5, 1.6, 5.6), "lata", rot=_giro(45, 14.25, 4.8)),
            B((12, 0.6, 7), (14, 2.6, 9), "d3i_copinho")]


def _saco_murcho(g, mat):
    """O SACO MURCHO e vazio que o vento deixou: o plástico chato com a dobra."""
    B = g.B
    return [B((3, 0, 3), (13, 1.2, 13), mat, rot=_giro(22.5)), B((5, 1.2, 5), (10, 2, 8), mat, rot=_giro(22.5))]


def _sacos_com_um_rasgado(g, mat):
    """O GRUPO de sacos de hoje com um deles rasgado (o rasgo e o lixo do lado dele)."""
    B = g.B
    return [B((1, 0, 2), (8, 7, 9), mat), B((8, 0, 1), (15, 6, 8), mat), B((4, 0, 8), (12, 6, 15), mat), B((5, 6, 4), (11, 10, 10), mat),
            B((11.95, 0.6, 9.5), (12.02, 3.6, 13.5), "d3i_rasgo", sem=("north", "south", "west", "up", "down"), uvs={"east": [0, 0, 16, 16]}),
            B((12.2, 0, 9), (15.5, 0.5, 14.5), "lixo"), B((13, 0.5, 10), (15.5, 1.9, 11.6), "lata", rot=_giro(22.5, 14.25, 10.8))]


def variantes_do_saco(g):
    v = []
    for f in (_saco_rasgado, _saco_pelo_no, _saco_murcho, _sacos_com_um_rasgado):
        for mat in SACOS:
            v.append(lambda f=f, mat=mat: f(g, mat))
    return v[1:]


def _garrafa(g, vidro, x=8, z=8, deitada=False, corpo=7.0, d=3.0, gargalo=3.0, rotulo=True, tampinha=False, ang=0):
    """Uma GARRAFA DE VIDRO (RU 3): o corpo de seção oitavada, o ombro, o gargalo e a tampinha; o rótulo de papel liso; de pé ou deitada (ao
    longo de x) e girada."""
    B = g.B
    r = d / 2
    if not deitada:
        c = decoracao3_fora._cil_y(g, x, z, d, 0, corpo, vidro) + [B((x - r * 0.8, corpo, z - r * 0.8), (x + r * 0.8, corpo + 1, z + r * 0.8), vidro),
                                                                  B((x - 0.75, corpo + 1, z - 0.75), (x + 0.75, corpo + 1 + gargalo, z + 0.75), vidro)]
        if rotulo:
            c.append(B((x - r - 0.1, corpo * 0.3, z - r - 0.1), (x + r + 0.1, corpo * 0.65, z + r + 0.1), "d3i_rotulo"))
        if tampinha:
            c.append(B((x - 1, corpo + 1 + gargalo, z - 1), (x + 1, corpo + 1.5 + gargalo, z + 1), "lata"))
        return _rodar(c, _giro(ang, x, z))
    x0 = x - (corpo + 1 + gargalo) / 2
    c = [B((x0, r * 0.3, z - r), (x0 + corpo, d - r * 0.3, z + r), vidro), B((x0 + 0.1, 0, z - r * 0.7), (x0 + corpo - 0.1, d, z + r * 0.7), vidro),
          B((x0 + corpo, 0.3, z - r * 0.8), (x0 + corpo + 1, d - 0.3, z + r * 0.8), vidro),
          B((x0 + corpo + 1, d / 2 - 0.75, z - 0.75), (x0 + corpo + 1 + gargalo, d / 2 + 0.75, z + 0.75), vidro)]
    if rotulo:
        c.append(B((x0 + corpo * 0.3, 0.2, z - r - 0.1), (x0 + corpo * 0.62, d - 0.2, z + r + 0.1), "d3i_rotulo"))
    return _rodar(c, _giro(ang, x, z))


def _cacos(g, vidro, lugares=((4, 4, 22.5), (9, 6, -45), (6, 10, 45), (11, 11, 0))):
    """Os CACOS DA COR da garrafa (não os de janela): as lascas chatas no chão."""
    B = g.B
    return [B((x, 0, z), (x + 1.2, 0.3, z + 2), vidro, rot=_giro(a, x + 0.6, z + 1)) for (x, z, a) in lugares]


def _gargalo_partido(g, vidro):
    """O GARGALO PARTIDO: a 600 de pé sem o alto, a beira com os dentes de vidro e o FUNDO DE DENTRO à mostra (a boca aberta: o escuro do
    vidro por dentro), e os cacos em volta."""
    B = g.B
    c = [B((6.5, 0, 6.5), (9.5, 1, 9.5), vidro)]
    for (x0, z0, x1, z1) in ((6.5, 6.5, 9.5, 7.1), (6.5, 8.9, 9.5, 9.5), (6.5, 7.1, 7.1, 8.9), (8.9, 7.1, 9.5, 8.9)):
        c.append(B((x0, 1, z0), (x1, 5, z1), vidro))
    c += [B((7.1, 0.9, 7.1), (8.9, 1.05, 8.9), "d3i_vidro_dentro"), B((6.6, 5, 6.6), (7.3, 6.2, 7.2), vidro), B((8.7, 5, 8.8), (9.4, 6.6, 9.4), vidro),
          B((6.6, 5, 8.6), (7.2, 5.8, 9.3), vidro), B((6.5, 1.6, 6.4), (9.5, 3.4, 9.6), "d3i_rotulo")]
    return c + _cacos(g, vidro)


def _fundo_com_dentes(g, vidro):
    """O FUNDO da garrafa com os dentes (o anel de baixo com as pontas de vidro), o lado de dentro escuro, e os cacos."""
    B = g.B
    c = [B((6.5, 0, 6.5), (9.5, 0.8, 9.5), vidro), B((7.1, 0.75, 7.1), (8.9, 0.85, 8.9), "d3i_vidro_dentro")]
    for (x, z, h) in ((6.5, 6.5, 2.2), (8.7, 6.5, 1.5), (6.5, 8.8, 1.2), (8.8, 8.8, 2.5)):
        c.append(B((x, 0.8, z), (x + 0.7, h, z + 0.7), vidro))
    return c + _cacos(g, vidro, ((3, 5, 22.5), (11, 3, -45), (4, 11, 45)))


def variantes_do_casco(g):
    m, v = "vidro_marrom", "vidro_verde"
    return [lambda: _garrafa(g, m, deitada=True, ang=22.5), lambda: _garrafa(g, v, corpo=5.5, d=2.5, gargalo=2.5, tampinha=True),
            lambda: _garrafa(g, m, deitada=True, corpo=5.5, d=2.5, gargalo=2.5, ang=-45),
            lambda: _garrafa(g, "d3i_vidro_vinho", corpo=8, gargalo=3.5, rotulo=False), lambda: _garrafa(g, "d3i_vidro_incolor", deitada=True, ang=45),
            lambda: _gargalo_partido(g, m), lambda: [g.B((4, 0, 7.25), (9, 1.5, 8.75), m, rot=_giro(22.5)), g.B((8.5, 0, 6.5), (10, 1.6, 9.5), m,
                                                                                                                     rot=_giro(22.5))] + _cacos(g, m),
            lambda: _fundo_com_dentes(g, m), lambda: _cacos(g, m, ((3, 3, 22.5), (8, 5, -45), (5, 9, 45), (11, 10, 0), (12, 4, 22.5))),
            lambda: _cacos(g, v, ((4, 4, -22.5), (9, 7, 45), (6, 11, 0), (12, 12, -45))),
            lambda: _garrafa(g, m, x=6, z=5, deitada=True, ang=22.5) + _garrafa(g, m, x=9, z=10, deitada=True, ang=-45, rotulo=False)
            + _cacos(g, m, ((12, 3, 45),))]


def _copinho(g, x=7, z=7, ang=0):
    """O COPINHO DE CAFÉ de plástico branco, de pé: a borda frisada e o lado de dentro visto de cima (o fundo com a marca seca)."""
    B = g.B
    return _rodar([B((x, 0, z), (x + 2, 2.5, z + 2), "d3i_copinho", {"up": "d3i_copo_dentro"}, uvs={"up": [0, 0, 16, 16]}),
                   B((x - 0.15, 2.2, z - 0.15), (x + 2.15, 2.5, z + 2.15), "d3i_copinho", sem=("up", "down"))], _giro(ang, x + 1, z + 1))


def _copo_de_tampa(g, cor, x=6.5, z=6.5, canudo="vermelho"):
    """O COPO DE REFRIGERANTE da lanchonete (RU 4): os dois andares (o de cima mais largo), a faixa de cor sem marca, a tampa clara com o
    domo e o CANUDO de cor torto."""
    B = g.B
    mat = "d3i_copo_" + cor
    return [B((x, 0, z), (x + 3, 3, z + 3), mat), B((x - 0.25, 3, z - 0.25), (x + 3.25, 5, z + 3.25), mat),
            B((x - 0.4, 5, z - 0.4), (x + 3.4, 5.5, z + 3.4), "d3i_tampa_de_copo"), B((x + 0.8, 5.5, z + 0.8), (x + 2.2, 5.9, z + 2.2), "d3i_tampa_de_copo"),
            B((x + 1.8, 5.5, z + 1.2), (x + 2.3, 8.5, z + 1.7), "d3i_canudo_" + canudo, rot=_giro_z(-22.5, x + 2, 5.5, z + 1.5))]


def _copo_tombado(g, cor, canudo="vermelho"):
    """O COPO TOMBADO: deitado com a boca aberta (o lado de dentro à mostra), a tampa solta ao lado e o canudo fora, no chão."""
    B = g.B
    mat = "d3i_copo_" + cor
    return [B((3, 0, 6.5), (6, 3, 9.5), mat), B((6, 0, 6.25), (8, 3.5, 9.75), mat, {"east": "d3i_copo_dentro"}, uvs={"east": [0, 0, 16, 16]}),
            B((10, 0, 4.5), (13.5, 0.5, 8), "d3i_tampa_de_copo", rot=_giro(22.5, 11.75, 6.25)),
            B((5, 0, 11), (11, 0.5, 11.5), "d3i_canudo_" + canudo, rot=_giro(-22.5, 8, 11.25))]


def _copo_americano(g, quebrado=False):
    """O COPO AMERICANO do boteco (as facetas em linhas claras): inteiro de pé (o lado de dentro de cima) ou quebrado (o fundo e os cacos
    facetados)."""
    B = g.B
    if not quebrado:
        return [B((6.75, 0, 6.75), (9.25, 3.5, 9.25), "d3i_vidro_americano", {"up": "d3i_copo_dentro"}, uvs={"up": [0, 0, 16, 16]}),
                B((6.6, 3.1, 6.6), (9.4, 3.6, 9.4), "d3i_vidro_americano", sem=("up", "down"))]
    return [B((6.75, 0, 6.75), (9.25, 1, 9.25), "d3i_vidro_americano", {"up": "d3i_copo_dentro"}, uvs={"up": [0, 0, 16, 16]})] + _cacos(
        g, "d3i_vidro_americano", ((3, 5, 22.5), (10, 4, -45), (5, 11, 45), (11.5, 10, 0)))


def variantes_do_copo(g):
    B = g.B
    return [lambda: [B((6, 0, 6), (10, 1, 9), "d3i_copinho", rot=_giro(22.5)), B((6.5, 1, 6.5), (9.2, 1.4, 8.6), "d3i_copinho", rot=_giro(22.5))],
            lambda: [B((6, 0, 7), (8.5, 2, 9), "d3i_copinho", rot=_giro(22.5, 7.25, 8)),
                     B((8.5, 0, 7), (8.6, 2, 9), "d3i_copinho", {"east": "d3i_copo_dentro"}, rot=_giro(22.5, 7.25, 8))],
            lambda: [B((3, 0, 7), (12, 2, 9), "d3i_copinho", rot=_giro(-22.5)), B((12, 0, 7), (12.1, 2, 9), "d3i_copo_dentro", rot=_giro(-22.5))]
            + [B((3 + 2 * k, 2, 7), (3.4 + 2 * k, 2.2, 9), "d3i_copinho", rot=_giro(-22.5)) for k in range(4)],
            lambda: _copo_de_tampa(g, "vermelho"), lambda: _copo_de_tampa(g, "amarelo", canudo="azul"), lambda: _copo_de_tampa(g, "azul"),
            lambda: _copo_de_tampa(g, "branco", canudo="azul"), lambda: _copo_tombado(g, "vermelho"), lambda: _copo_tombado(g, "azul", "azul"),
            lambda: [B((5.5, 0, 6), (10.5, 1.5, 10), "d3i_copo_amarelo", rot=_giro(22.5)), B((9, 0, 4), (12.5, 0.5, 7.5), "d3i_tampa_de_copo")],
            lambda: _copo_americano(g), lambda: _copo_americano(g, quebrado=True),
            lambda: _copinho(g, 4, 5) + [B((9, 0, 9), (11.5, 2, 11), "d3i_copinho", rot=_giro(45, 10.25, 10)),
                                         B((11.5, 0, 9), (11.6, 2, 11), "d3i_copo_dentro", rot=_giro(45, 10.25, 10))]]


def _pizza(g, x=3.5, z=3.5, lado=9, y=0, ang=0):
    """A CAIXA DE PIZZA fechada: quadrada e chata, o papelão pardo com a mancha de gordura que passou."""
    return [g.B((x, y, z), (x + lado, y + 1.5, z + lado), "d3i_pizza", rot=_giro(ang, x + lado / 2, z + lado / 2, y))]


def _pizza_aberta(g, meio=False):
    """A CAIXA DE PIZZA ENTREABERTA (a tampa a 45 graus, presa atrás) ou ABERTA (a tampa deitada atrás): o fundo com as quatro paredes e o LADO
    DE DENTRO (o papelão claro, a mancha redonda de gordura, as migalhas) no fundo e na face de dentro da tampa."""
    B = g.B
    lado = 7 if not meio else 9
    x, z = (4.5, 1) if not meio else (3.5, 3.5)
    c = [B((x, 0, z), (x + lado, 0.5, z + lado), "d3i_pizza", {"up": "d3i_pizza_dentro"}, uvs={"up": [0, 0, 16, 16]})]
    for (a, b) in (((x, 0.5, z), (x + lado, 1.5, z + 0.4)), ((x, 0.5, z + lado - 0.4), (x + lado, 1.5, z + lado)),
                   ((x, 0.5, z + 0.4), (x + 0.4, 1.5, z + lado - 0.4)), ((x + lado - 0.4, 0.5, z + 0.4), (x + lado, 1.5, z + lado - 0.4))):
        c.append(B(a, b, "d3i_pizza"))
    if meio:
        c.append(B((x, 1.5, z), (x + lado, 1.9, z + lado), "d3i_pizza", {"down": "d3i_pizza_dentro"}, uvs={"down": [0, 0, 16, 16]},
                   rot=_giro_x(-45, 1.7, z + lado)))
    else:
        c.append(B((x, 0, z + lado), (x + lado, 0.4, z + 2 * lado), "d3i_pizza", {"up": "d3i_pizza_dentro"}, uvs={"up": [0, 0, 16, 16]}))
    return c


def _marmita(g, aberta=False, partida=False):
    """A MARMITA DE ISOPOR: fechada (a dobradiça), ABERTA (as duas metades lado a lado, o lado de dentro com os gomos e a mancha seca para
    cima) ou partida (os pedaços)."""
    B = g.B
    if not aberta and not partida:
        return [B((5, 0, 5.5), (11, 2.5, 10.5), "d3i_isopor"), B((5, 2.5, 10.3), (11, 2.9, 10.7), "d3i_isopor")]
    if aberta:
        c = []
        for x0 in (2.5, 8.5):
            c += [B((x0, 0, 5), (x0 + 5, 0.5, 10), "d3i_isopor", {"up": "d3i_isopor_dentro"}, uvs={"up": [0, 0, 16, 16]})]
            c += [B((x0, 0.5, 5), (x0 + 5, 1.5, 5.5), "d3i_isopor"), B((x0, 0.5, 9.5), (x0 + 5, 1.5, 10), "d3i_isopor"),
                  B((x0, 0.5, 5.5), (x0 + 0.5, 1.5, 9.5), "d3i_isopor"), B((x0 + 4.5, 0.5, 5.5), (x0 + 5, 1.5, 9.5), "d3i_isopor")]
        return c
    return [B((3, 0, 4), (8, 1.5, 8), "d3i_isopor", {"up": "d3i_isopor_dentro"}, rot=_giro(22.5, 5.5, 6)),
            B((9, 0, 7), (13, 1.2, 11), "d3i_isopor", rot=_giro(-45, 11, 9)), B((5, 0, 10), (7.5, 0.8, 12.5), "d3i_isopor")]


def _caixinha(g, cor, de_pe=True, pisada=False, x=7, z=7, ang=0):
    """A CAIXINHA DE SUCO (o painel de cor lisa, o furinho do canudo): de pé, deitada ou pisada."""
    B = g.B
    mat = "d3i_caixinha_" + cor
    if pisada:
        return [B((x - 1, 0, z - 1), (x + 4, 0.9, z + 3.5), mat, rot=_giro(ang, x + 1.5, z + 1.25))]
    if de_pe:
        return [B((x, 0, z), (x + 2.5, 5, z + 2.5), mat, rot=_giro(ang, x + 1.25, z + 1.25))]
    return [B((x - 1, 0, z), (x + 4, 2.5, z + 2.5), mat, {"east": mat, "west": mat}, rot=_giro(ang, x + 1.5, z + 1.25))]


def variantes_da_embalagem(g):
    B = g.B
    return [lambda: _pizza_aberta(g, meio=True), lambda: _pizza_aberta(g),
            lambda: _pizza(g, 3, 3, 9) + _pizza(g, 3.5, 3.2, 9, 1.5, 22.5) + _pizza(g, 3, 3.8, 9, 3, -22.5),
            lambda: _marmita(g), lambda: _marmita(g, aberta=True), lambda: _marmita(g, partida=True),
            lambda: [B((6, 0, 6.5), (10, 5, 9.5), "d3i_papel_pardo"), B((6.2, 5, 7), (9.8, 5.6, 9), "d3i_papel_pardo")],
            lambda: [B((4.5, 0, 6), (11, 2, 10), "d3i_papel_pardo", rot=_giro(-22.5)), B((6, 2, 7), (9, 2.8, 9), "d3i_papel_pardo", rot=_giro(-22.5))],
            lambda: _caixinha(g, "laranja"), lambda: _caixinha(g, "verde", ang=22.5), lambda: _caixinha(g, "azul", de_pe=False, ang=-22.5),
            lambda: _caixinha(g, "laranja", pisada=True, ang=45), lambda: _pizza_aberta(g) + _caixinha(g, "verde", x=12, z=3)]


# a sacola enganchada: o plano do que a segura, no quadro do bloco dela (as costas para o sul): a grade, o alambrado, o portão e a
# vidraça (o painel de 7 a 9 px do bloco de trás) em z = 23; o tronco e o muro (o bloco inteiro) em z = 16
NA_GRADE = 23.0
NO_BLOCO = 16.0


def _sacola_na_grade(g, cor, x=5, y=0.5, z=NA_GRADE, alta=False):
    """A SACOLA ENGANCHADA (RU 7): a chapa irregular de plástico apertada no plano da grade (encosta nele de verdade), as duas alças em laço,
    as tiras rasgadas caindo; na base da cerca, ou mais alta."""
    B = g.B
    mat = "d3i_sacola_" + cor
    if alta:
        y += 5
    return [B((x, y, z - 0.5), (x + 6, y + 8, z), mat), B((x + 0.5, y + 8, z - 0.4), (x + 1.5, y + 10, z), mat),
            B((x + 4.5, y + 8, z - 0.4), (x + 5.5, y + 10, z), mat), B((x + 1, y + 2, z - 1.2), (x + 5, y + 6, z - 0.5), mat),
            B((x + 1, y - 0.5, z - 0.3), (x + 1.5, y, z), mat), B((x + 4, y - 0.5, z - 0.3), (x + 4.5, y, z), mat)]


def _sacola_cheia(g, cor, pendurada=False):
    """A SACOLA CHEIA AMARRADA (o lixo de casa posto para fora): a bola de plástico com o nó e as orelhas; PENDURADA pelas alças na grade do
    portão (as alças encostam no plano dele, z = 23) ou no chão encostada no muro (z = 16)."""
    B = g.B
    mat = "d3i_sacola_" + cor
    if pendurada:
        z = NA_GRADE
        return [B((5.5, 1.5, z - 5.5), (10.5, 7, z - 0.5), mat), B((6.5, 7, z - 4.5), (9.5, 8, z - 1.5), mat),
                B((7, 8, z - 2), (8, 11, z), mat), B((8.5, 8, z - 2.5), (9.3, 10.5, z), mat)]
    z = NO_BLOCO
    return [B((5, 0, z - 5.5), (11, 6, z), mat), B((6.5, 6, z - 4), (9.5, 7, z - 1.5), mat), B((7, 7, z - 3.2), (8, 8.5, z - 2.2), mat),
            B((8.3, 7, z - 3.4), (9.3, 8, z - 2.4), mat)]


def _sacola_no_tronco(g, cor):
    """A SACOLA ENROLADA NO TRONCO morto (o plástico apertado na casca, as pontas soltas), encostada na face dele (z = 16)."""
    B = g.B
    mat = "d3i_sacola_" + cor
    return [B((4, 5, NO_BLOCO - 0.5), (12, 11, NO_BLOCO), mat), B((5, 11, NO_BLOCO - 0.4), (7, 13, NO_BLOCO), mat),
            B((9, 3, NO_BLOCO - 0.4), (10, 5, NO_BLOCO), mat), B((5, 6, NO_BLOCO - 1.3), (10, 10, NO_BLOCO - 0.5), mat)]


def _sacola_na_concertina(g):
    """A SACOLA RASGADA NAS FARPAS da concertina: o plástico em tiras presas no plano, mais alta."""
    B = g.B
    mat = "d3i_sacola_branca"
    c = [B((4, 8, NA_GRADE - 0.4), (12, 12, NA_GRADE), mat)]
    for k, x in enumerate((4.5, 6.5, 8.5, 10.5)):
        c.append(B((x, 3 + k % 2, NA_GRADE - 0.3), (x + 1, 8, NA_GRADE), mat))
    return c


def variantes_da_sacola(g):
    return [lambda: _sacola_na_grade(g, "azul"), lambda: _sacola_na_grade(g, "preta"), lambda: _sacola_na_grade(g, "leitosa"),
            lambda: _sacola_na_grade(g, "branca", alta=True), lambda: _sacola_na_grade(g, "branca", 1.5) + _sacola_na_grade(g, "azul", 9, 1),
            lambda: _sacola_na_concertina(g), lambda: _sacola_no_tronco(g, "branca"), lambda: _sacola_no_tronco(g, "preta"),
            lambda: _sacola_cheia(g, "preta", pendurada=True), lambda: _sacola_cheia(g, "azul"), lambda: _sacola_cheia(g, "branca")]


CHAOS_DO_ACUMULADO = ("areia", "po", "terra", "cinza")


def _acumulado(g, chao, canto=False, alto=True, grade=False):
    """O LIXO ACUMULADO pelo vento (RU 9): a rampa de lixo misturado com o chão do bioma, alta junto da parede (as costas, z = 16) e fina para
    fora, em degraus de 2 px (como a neve que o vento encosta); NO CANTO, o quarto de cone das duas paredes (a de trás e a do leste); o alto
    (10 px) e o baixo (4 px); meio enterrados, o gargalo de uma garrafa, a ponta de um jornal e uma latinha. NA GRADE (o alambrado, a grade,
    o portão de aço, a concertina, o vidro do abrigo: o plano a 7 px do bloco de trás), o baixo encostado no plano (z = NA_GRADE): o lixo
    passa a beira do bloco e para no painel, sem o vão de 7 px."""
    B = g.B
    mat = "d3i_acumulado_" + chao
    alturas = (10, 8, 6, 4, 2.4, 1.2) if alto else (4, 3, 2, 1.2, 0.6)
    fundo = NA_GRADE if grade else 16.0
    c = []
    for k, h in enumerate(alturas):
        if canto:
            w = 3 + 2 * k
            c.append(B((16 - w, 0, 16 - w), (16, h, 16), mat))
        else:
            z0 = fundo - 2 - 2 * k
            x0 = 0.5 * (k % 2) + (1 if k >= 4 else 0)
            c.append(B((x0, 0, z0), (16 - x0 * 0.5, h, z0 + 2), mat))
    if grade:
        return c + [B((7, 2, fundo - 3.5), (9.5, 2.7, fundo - 2), "lata_vermelha"), B((2, 1.2, fundo - 7.5), (4.5, 1.6, fundo - 6), "jornal")]
    if alto:
        c += [B((5, 5, 11.5), (6.5, 9, 13), "vidro_marrom"), B((10, 3.6, 10.2), (12.5, 4.4, 11.8), "lata_vermelha"),
              B((2, 2, 8.6), (5, 2.6, 10.6), "jornal")]
        if canto:
            c = [k for k in c if k["mat"] == mat] + [B((12.5, 6, 12.5), (14, 9.5, 14), "vidro_marrom"),
                                                    B((8, 2.2, 13), (10.5, 3, 14.5), "lata_vermelha"), B((13, 1.1, 6.5), (15.5, 1.7, 8.5), "jornal")]
    else:
        c += [B((7, 2, 12.5), (9.5, 2.7, 14), "lata_vermelha"), B((2, 1, 10.5), (4.5, 1.4, 12), "jornal")]
    return c


def variantes_do_acumulado(g):
    """As 16 variantes: por chão (a areia queimada, o pó, a terra, a cinza: 4 × o chão), a forma: 0 o alto na parede, 1 o baixo na parede,
    2 o alto no canto, 3 o baixo na grade (encostado no painel a 7 px do bloco de trás)."""
    v = []
    for chao in CHAOS_DO_ACUMULADO:
        for (canto, alto, grade) in ((False, True, False), (False, False, False), (True, True, False), (False, False, True)):
            v.append(lambda chao=chao, canto=canto, alto=alto, grade=grade: _acumulado(g, chao, canto, alto, grade))
    return v[1:]


def _guarda_chuva_fechado(g, pano, ang=22.5):
    """O GUARDA-CHUVA FECHADO no chão (RU 10): a haste, o pano enrolado mais grosso no meio, a ponteira e o cabo em J."""
    B = g.B
    c = [B((1, 0.6, 7.5), (14.5, 1.6, 8.5), "ferro_escuro"), B((3, 0, 6.6), (11, 2.8, 9.4), pano), B((11, 0.2, 7), (13, 2.2, 9), pano),
         B((0, 0.8, 7.7), (1, 1.4, 8.3), "cromado"), B((14.5, 0, 7.4), (16, 1.2, 8.6), "plastico_preto"),
         B((15, 0, 8.6), (16, 1.2, 10.4), "plastico_preto")]
    return _rodar(c, _giro(ang))


def _guarda_chuva_aberto(g, pano, virado=False, armacao=False):
    """O GUARDA-CHUVA ABERTO DE BOCA PARA CIMA (apoiado na copa: o lado de dentro do pano à mostra, as varetas, a haste e o cabo em J para
    cima, inclinados); VIRADO PELO VENTO (as varetas para fora, o pano em tiras, a haste deitada); SÓ A ARMAÇÃO (as varetas tortas)."""
    B = g.B
    c = []
    if not armacao:
        c.append(B((6, 0, 6), (10, 1, 10), pano))
        abas = (((2, 0.5, 2), (14, 1, 6.5), "x", 6.5, 22.5), ((2, 0.5, 9.5), (14, 1, 14), "x", 9.5, -22.5),
                ((2, 0.5, 6.5), (6.5, 1, 9.5), "z", 6.5, -22.5), ((9.5, 0.5, 6.5), (14, 1, 9.5), "z", 9.5, 22.5))
        for (de, ate, eixo, o, ang) in abas:
            if virado:
                ang = -ang
            rot = {"origin": [8 if eixo == "x" else o, 0.75, o if eixo == "x" else 8], "axis": eixo, "angle": ang}
            c.append(B(de, ate, pano, {"up": pano, "down": pano}, rot=rot))
    for (x0, z0, x1, z1) in ((7.8, 1, 8.2, 15), (1, 7.8, 15, 8.2)):
        c.append(B((x0, 1.1, z0), (x1, 1.5, z1), "ferro_escuro", rot=_giro(45 if armacao else 0)))
    if armacao:
        c += [B((6.5, 0, 6.5), (9.5, 1.2, 9.5), "ferro_escuro"), B((7.6, 0.5, 2), (8.4, 1.3, 14), "ferro_escuro", rot=_giro_x(-22.5, 1, 8))]
    if virado or armacao:
        c += [B((8, 0.5, 7.5), (16, 1.5, 8.5), "ferro_escuro"), B((15, 0, 7.4), (16, 1.2, 10), "plastico_preto")]
    else:
        c += [B((7.5, 1, 7.5), (8.5, 12, 8.5), "ferro_escuro", rot=_giro_z(-22.5, 8, 1)), B((7.4, 11, 7.4), (8.6, 12.4, 10), "plastico_preto",
                                                                                           rot=_giro_z(-22.5, 8, 1))]
    return c


def variantes_do_guarda_chuva(g):
    return [lambda: _guarda_chuva_fechado(g, "d3i_pano_marinho", -45), lambda: _guarda_chuva_aberto(g, "d3i_pano_preto"),
            lambda: _guarda_chuva_aberto(g, "d3i_pano_cinza"), lambda: _guarda_chuva_aberto(g, "d3i_pano_listrado"),
            lambda: _guarda_chuva_aberto(g, "d3i_pano_preto_tiras", virado=True), lambda: _guarda_chuva_aberto(g, "d3i_pano_marinho", virado=True),
            lambda: _guarda_chuva_aberto(g, "d3i_pano_preto", armacao=True)]


TENIS = {"sola": "d3i_sola_branca", "couro": "d3i_tenis_branco", "detalhe": "d3i_tenis_azul", "dentro": "d3i_dentro_do_saco"}
TENIS_ESCURO = {"sola": "d3i_sola_branca", "couro": "d3i_tenis_azul", "detalhe": "d3i_tenis_branco", "dentro": "d3i_dentro_do_saco"}
SAPATO = {"sola": "borracha", "couro": "d3i_couro_preto", "detalhe": "d3i_couro_preto", "dentro": "d3i_dentro_do_saco"}


def _chinelo(g, cor, ang=22.5, x=6, z=4):
    """O CHINELO de borracha (RU 10): a sola com o lado de cor e a tira em Y; sem marca."""
    B = g.B
    mat = "d3i_chinelo_" + cor
    c = [B((x, 0, z), (x + 3.5, 0.8, z + 8), mat), B((x + 1.55, 0.8, z + 1.5), (x + 1.95, 1.3, z + 4.5), mat),
         B((x + 0.2, 0.8, z + 4.3), (x + 3.3, 1.6, z + 4.8), mat), B((x + 0.2, 0.8, z + 4.8), (x + 0.6, 1.4, z + 6), mat),
         B((x + 2.9, 0.8, z + 4.8), (x + 3.3, 1.4, z + 6), mat)]
    return _rodar(c, _giro(ang, x + 1.75, z + 4))


def _bone(g, cor, virado=False):
    """O BONÉ desbotado (a copa, o botão e a aba), sem emblema; VIRADO (de aba para cima: o lado de dentro da copa à mostra, a fita)."""
    B = g.B
    mat = "d3i_bone_" + cor
    if not virado:
        return [B((5, 0, 5), (11, 3, 11), mat), B((5.5, 3, 5.5), (10.5, 3.6, 10.5), mat), B((7.6, 3.6, 7.6), (8.4, 4, 8.4), mat),
                B((5.5, 0, 1.5), (10.5, 0.5, 5), mat)]
    return [B((5.5, 0, 5.5), (10.5, 0.6, 10.5), mat), B((5, 0.6, 5), (11, 3, 5.6), mat), B((5, 0.6, 10.4), (11, 3, 11), mat),
            B((5, 0.6, 5.6), (5.6, 3, 10.4), mat), B((10.4, 0.6, 5.6), (11, 3, 10.4), mat), B((5.6, 1.6, 5.6), (10.4, 2.2, 6.1), "d3i_carneira"),
            B((5.5, 2.5, 1.5), (10.5, 3, 5), mat)]


def variantes_dos_objetos(g):
    def calcado_(f, mats, *a, **k):
        return lambda: decoracao3_2a._do_calcado(g, f(*a, **k), mats)
    return [lambda: _chinelo(g, "preto", -22.5), lambda: _chinelo(g, "amarelo", 45), lambda: _chinelo(g, "verde", 0),
            calcado_(calcado.tenis, TENIS, 6, 4, de_lado=True, giro=22.5), calcado_(calcado.tenis, TENIS_ESCURO, 6, 4, de_lado=True, giro=-22.5),
            calcado_(calcado.tenis, TENIS, 6, 4, sola_para_cima=True, giro=45), calcado_(calcado.sapato, SAPATO, 6, 4, giro=22.5),
            lambda: _bone(g, "vermelho"), lambda: _bone(g, "azul"), lambda: _bone(g, "cinza", virado=True)]


def _lona(g, mat, y=26, rasgada=False):
    """A LONA do guarda-sol aberta (as duas caixas cruzadas, o octógono visto de cima, 20 px), o pináculo e as pontas das varetas."""
    B = g.B
    c = [B((-2, y, 1), (18, y + 1, 15), mat, {"up": mat, "down": mat}), B((1, y + 0.1, -2), (15, y + 1.1, 18), mat, {"up": mat, "down": mat}),
         B((7.4, y + 1.1, 7.4), (8.6, y + 2, 8.6), "cromado")]
    for (x0, z0) in ((-2, 7.6), (17.2, 7.6), (7.6, -2), (7.6, 17.2)):
        c.append(B((x0, y - 0.8, z0), (x0 + 0.8, y, z0 + 0.8), "cromado"))
    return c


def _guarda_sol(g, cor="vermelha", estado="aberto", na_mesa=False):
    """O GUARDA-SOL (CO 23, o bloco novo): o mastro cromado na base redonda de plástico (no pé) ou atravessando o tampo da mesa de bar
    amarela de hoje (na mesa); a lona ABERTA (o octógono de 20 px, desbotada), RASGADA, FECHADA (enrolada no mastro) ou SÓ AS VARETAS."""
    B = g.B
    mat = "d3i_lona_" + cor
    c = []
    if na_mesa:
        c += [B((1, 11, 1), (15, 12, 15), "plastico_amarelo"), B((1.5, 10, 1.5), (14.5, 11, 14.5), "plastico_amarelo")]
        for x, z in ((2, 2), (13, 2), (2, 13), (13, 13)):
            c.append(B((x, 0, z), (x + 1, 10, z + 1), "cromado"))
        c.append(B((7.5, 0, 7.5), (8.5, 26, 8.5), "cromado"))
    else:
        c += decoracao3_fora._cil_y(g, 8, 8, 6, 0, 1.5, "plastico_branco") + [B((7.5, 1.5, 7.5), (8.5, 26, 8.5), "cromado")]
    if estado in ("aberto", "rasgado"):
        c += _lona(g, mat if estado == "aberto" else "d3i_lona_vermelha_rasgada")
    elif estado == "fechado":
        c += [B((6.6, 12, 6.6), (9.4, 24, 9.4), mat), B((7, 24, 7), (9, 26, 9), mat), B((7.4, 26, 7.4), (8.6, 27, 8.6), "cromado")]
    else:
        for (x0, z0, x1, z1) in ((-2, 7.6, 18, 8.4), (7.6, -2, 8.4, 18)):
            c.append(B((x0, 25.6, z0), (x1, 26.2, z1), "cromado"))
        c.append(B((2, 25.6, 7.6), (14, 26.2, 8.4), "cromado", rot=_giro(45, 8, 8, 25.9)))
    return c


def _guarda_sol_caido(g, cor):
    """O GUARDA-SOL CAÍDO ATRAVESSADO no chão (o mastro deitado em diagonal, a lona meio fechada amontoada na ponta, a base tombada)."""
    B = g.B
    mat = "d3i_lona_" + cor
    c = [B((-3, 0.5, 7.5), (19, 1.5, 8.5), "cromado"), B((-4, 0, 5), (-2.5, 6, 11), "plastico_branco"),
         B((8, 0, 4.5), (18, 4, 11.5), mat), B((12, 0, 3.5), (17, 2.5, 12.5), mat), B((5, 0, 6.5), (8, 2.5, 9.5), mat)]
    return _rodar(c, _giro(45))


def variantes_do_guarda_sol(g):
    return [lambda: _guarda_sol(g, "amarela"), lambda: _guarda_sol(g, "azul"), lambda: _guarda_sol(g, "branca"),
            lambda: _guarda_sol(g, "vermelha", "rasgado"), lambda: _guarda_sol(g, "vermelha", "fechado"), lambda: _guarda_sol(g, "azul", "fechado"),
            lambda: _guarda_sol(g, "vermelha", "varetas"), lambda: _guarda_sol_caido(g, "amarela"), lambda: _guarda_sol_caido(g, "branca"),
            lambda: _guarda_sol(g, "vermelha", na_mesa=True), lambda: _guarda_sol(g, "azul", na_mesa=True),
            lambda: _guarda_sol(g, "amarela", "fechado", na_mesa=True)]


# a folha de jornal presa (a 1F deixou para a onda 3, com o vento): o plano do que a segura no quadro do bloco dela; o poste é o cano de 6
# a 10 px no meio do bloco de trás (z = 22 a 26)
NO_POSTE = 22.0


def _folha(g, mat="d3i_folha", z=NA_GRADE, larga=8.0, alta=10.0, x=4.0):
    """A FOLHA DE JORNAL PRESA pelo vento (RU 6, a folha presa; ⚑ o jornal da rua): a folha fina de pé apertada no plano do que a segura (a
    grade, o alambrado, a vidraça do abrigo, a parede), com a ponta de cima dobrada para fora; sem letra."""
    B = g.B
    return [B((x, 0, z - 0.25), (x + larga, alta, z), mat, {"north": mat, "south": mat}, uvs={"north": [0, 0, 16, 16], "south": [0, 0, 16, 16]}),
            B((x + 1, alta - 2, z - 1.1), (x + larga - 1, alta, z - 0.25), mat)]


def _folha_no_poste(g, mat="d3i_folha"):
    """A FOLHA ENROLADA NO PÉ DO POSTE: a frente apertada no cano e as abas dobradas em volta dos lados dele (encostam: x = 6 e 10)."""
    B = g.B
    return _folha(g, mat, NO_POSTE, 8, 9) + [B((3.75, 0, NO_POSTE), (4, 9, NO_POSTE + 2), mat), B((12, 0, NO_POSTE), (12.25, 9, NO_POSTE + 2), mat),
                                            B((4, 0, NO_POSTE + 1.75), (6, 9, NO_POSTE + 2), mat), B((10, 0, NO_POSTE + 1.75), (12, 9, NO_POSTE + 2), mat)]


def variantes_da_folha(g):
    return [lambda: _folha(g, "d3i_folha_amarela"), lambda: _folha(g, "d3i_folha", larga=6, alta=7, x=5),
            lambda: _folha_no_poste(g), lambda: _folha_no_poste(g, "d3i_folha_amarela"), lambda: _folha(g, "d3i_folha_amarela", NO_BLOCO)]


# ======================================================================================================== o que o gerador lê


# o colchão em pé (a cena bota-fora, o abrigo no metrô): inclinado 22,5 graus sobre a beira de baixo de trás, longe da parede o bastante para
# o canto de cima de trás encostar nela (z = 16): 15,5 px de altura × sen 22,5°
COLCHAO_NA_PAREDE = 15.5 * 0.38268343236508984


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {
        "prensa_excentrica": lambda: _prensa(g, TINTAS[0]),
        "posto_de_solda": lambda: _cortina(g, "d3i_cortina_vermelha"),
        "esteira_de_roletes": lambda: _esteira(g),
        "relogio_de_ponto": lambda: _relogio_de_ponto(g),
        "epis_largados": lambda: _botinas(g),
        "saco_de_lixo_rasgado": lambda: _saco_rasgado(g, "saco"),
        "casco_de_garrafa": lambda: _garrafa(g, "vidro_marrom", tampinha=True),
        "copo_descartavel": lambda: _copinho(g),
        "embalagem_de_comida": lambda: _pizza(g),
        "sacola_enganchada": lambda: _sacola_na_grade(g, "branca"),
        "lixo_acumulado": lambda: _acumulado(g, "areia"),
        "guarda_chuva": lambda: _guarda_chuva_fechado(g, "d3i_pano_preto"),
        "objeto_perdido": lambda: _chinelo(g, "azul"),
        "guarda_sol": lambda: _guarda_sol(g),
        "folha_presa": lambda: _folha(g),
    }
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 3I no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje na prateleira porta-pallet, no colchão e no tapete)."""
    B = g.B
    return {
        "prensa_excentrica": variantes_da_prensa(g),
        "posto_de_solda": variantes_do_posto(g),
        "esteira_de_roletes": variantes_da_esteira(g),
        "relogio_de_ponto": variantes_do_relogio_de_ponto(g),
        "prateleira_porta_pallet": variantes_da_porta_pallet(g),
        "epis_largados": variantes_dos_epis(g),
        "saco_de_lixo_rasgado": variantes_do_saco(g),
        "casco_de_garrafa": variantes_do_casco(g),
        "copo_descartavel": variantes_do_copo(g),
        "embalagem_de_comida": variantes_da_embalagem(g),
        "sacola_enganchada": variantes_da_sacola(g),
        "lixo_acumulado": variantes_do_acumulado(g),
        "guarda_chuva": variantes_do_guarda_chuva(g),
        "objeto_perdido": variantes_dos_objetos(g),
        "guarda_sol": variantes_do_guarda_sol(g),
        "folha_presa": variantes_da_folha(g),
        # o colchão no chão da 1D ganha o EM PÉ (a lista §4: a forma em pé é do colchão; a cena bota-fora e o abrigo no metrô): encostado na
        # parede de trás (z = 16), inclinado, até 24 px (o bloco de cima livre)
        "colchao_no_chao": list(g.VARIANTES["colchao_no_chao"]) + [
            lambda: [B((1, 0, 16 - COLCHAO_NA_PAREDE - 3), (15, 15.5, 16 - COLCHAO_NA_PAREDE), "colchao_listrado",
                       rot=_giro_x(22.5, 0, 16 - COLCHAO_NA_PAREDE))]],
        # o tapete de hoje ganha o ENROLADO (o rolo de 3 x 3 x 14 px, amarrado: a cena bota-fora)
        "tapete_sujo": [lambda: [B((1, 0, 6.5), (15, 3, 9.5), "tapete"), B((1.2, 0.4, 6), (14.8, 2.6, 10), "tapete"),
                                 B((4, 0, 6.3), (4.6, 3.2, 9.7), "ferro_escuro"), B((11, 0, 6.3), (11.6, 3.2, 9.7), "ferro_escuro")]],
    }
