# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 4S (a onda 4, 12 e 13/11/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.1, 3.2 e 3.4):
os móveis novos da 4S, a saúde e a emergência por dentro (o armário de provas, o espelho do interrogatório, a régua de altura e o tripé da
identificação, a máquina de costura, a bandeja da cela; o suporte de EPR, o abrigo de mangueira, a mangueira estendida; a cadeira de aferir
pressão, a geladeira de vacinas, o expositor giratório, o corrimão de parede, o porta-prontuários, o carro de medicação, o respirador, o
carrinho de curativo, o negatoscópio, o aparelho de raio-x, a cadeira de coleta, o carro de anestesia, o lavabo cirúrgico, a lavadora
industrial, a câmara fria de gavetas, a balança antropométrica, a cadeira de dentista e a lixeira de pedal), que o lab/gera_decoracao.py
junta ao MOVEIS dele (moveis); as variantes desenhadas (variantes: as dos novos e as de hoje que a 4S acrescenta: a grade e a porta da cela
arrombadas, a máquina de escrever na mesa de escritório, a cadeira de rodas dobrada, o leito de UTI na cama hospitalar, as bombas no
suporte de soro, o desfibrilador no carrinho de emergência); os de dois blocos (duplos: o aparelho de raio-x e a cadeira de dentista) e as
texturas (materiais, o prefixo "d4s_"). Só a 4S mexe aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono:
letras, números, símbolos e cores livres, sem marca de verdade (a régua com os números da altura, as pastas de cor, a máquina sem nome);
NADA ACESO (o negatoscópio, o respirador, a tela da cadeira de pressão, o monitor do carro de anestesia e o desfibrilador apagados); nada
se mexe; SEM ÁGUA (o lavabo, a lavadora e a geladeira secos e vazios); NADA FLUTUANDO (o que se prende encosta de verdade no que o segura:
o espelho, o abrigo de mangueira, o porta-prontuários, o negatoscópio e o corrimão na parede de trás, z = 16; o cabeçote do raio-x
pendurado pelos cabos do braço; a bandeja de pé encostada); A PEÇA ABERTA TEM O LADO DE DENTRO (as gavetas da câmara fria, a geladeira
entreaberta, a boca da lavadora, o abrigo aberto: as faces de dentro desenhadas). Os ESQUELETOS nos sacos pretos e os OSSOS dos filmes de
raio-x valem (o dono, as respostas 3 e 4 de 18/10/2026). Os giros só de 0, 22,5 e 45 graus (o GiroDosModelosTest): no eixo x, o ângulo
negativo leva o alto para a FRENTE (e a ponta de trás de uma peça deitada para CIMA); no eixo y, a porta presa à esquerda abre com +45 e a
presa à direita com -45; no eixo z, o positivo levanta o lado do leste.

Os DESENHOS COMPARTILHADOS (a lista §4): a BANDEJA DO BANDEJÃO é desta frente (a bandeja_da_cela: o _bandeja daqui), e o carrinho de
assadeiras da 4D a usa depois.
"""

import decoracao3_3d
import decoracao3_dentro

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 4S no Mobilia
IDS = {
    "armario_de_provas": ("Armário de provas", "Evidence cage locker", True, "pickaxe"),
    "espelho_falso": ("Espelho do interrogatório", "One-way mirror", False, "pickaxe"),
    "regua_de_altura": ("Régua de altura", "Height chart", False, "axe"),
    "tripe_de_camera": ("Tripé com a câmera", "Camera tripod", False, "pickaxe"),
    "maquina_de_costura": ("Máquina de costura", "Sewing machine", True, "pickaxe"),
    "bandeja_da_cela": ("Bandeja do bandejão", "Prison food tray", False, "pickaxe"),
    "suporte_de_epr": ("Suporte de EPR", "SCBA rack", False, "pickaxe"),
    "abrigo_de_mangueira": ("Abrigo de mangueira", "Fire hose cabinet", False, "pickaxe"),
    "mangueira_estendida": ("Mangueira estendida", "Laid-out fire hose", False, "axe"),
    "cadeira_de_pressao": ("Cadeira de aferir pressão", "Blood pressure kiosk", True, "pickaxe"),
    "geladeira_de_vacinas": ("Geladeira de vacinas", "Vaccine refrigerator", True, "pickaxe"),
    "expositor_giratorio": ("Expositor giratório", "Spinner display rack", False, "pickaxe"),
    "corrimao_de_parede": ("Corrimão de parede", "Wall handrail", False, "pickaxe"),
    "porta_prontuarios": ("Porta-prontuários", "Chart holder rack", False, "pickaxe"),
    "carro_de_medicacao": ("Carro de medicação", "Medication cart", True, "pickaxe"),
    "respirador": ("Respirador (apagado)", "Mechanical ventilator (off)", True, "pickaxe"),
    "carrinho_de_curativo": ("Carrinho de curativo", "Dressing trolley", True, "pickaxe"),
    "negatoscopio": ("Negatoscópio (apagado)", "X-ray film viewer (off)", False, "pickaxe"),
    "aparelho_de_raio_x": ("Aparelho de raio-x", "X-ray table", False, "pickaxe"),
    "cadeira_de_coleta": ("Cadeira de coleta", "Phlebotomy chair", True, "pickaxe"),
    "carro_de_anestesia": ("Carro de anestesia", "Anesthesia machine", True, "pickaxe"),
    "lavabo_cirurgico": ("Lavabo cirúrgico (seco)", "Surgical scrub sink (dry)", False, "pickaxe"),
    "lavadora_industrial": ("Lavadora industrial (seca)", "Industrial washer (dry)", False, "pickaxe"),
    "camara_fria_de_gavetas": ("Câmara fria de gavetas", "Morgue drawer cabinet", False, "pickaxe"),
    "balanca_antropometrica": ("Balança antropométrica", "Physician beam scale", True, "pickaxe"),
    "cadeira_de_dentista": ("Cadeira de dentista", "Dental chair", False, "pickaxe"),
    "lixeira_de_pedal": ("Lixeira de pedal", "Pedal bin", True, "pickaxe"),
}

# a fonte de 3 x 5 dos números (a régua de altura, as plaquetas): cada dígito, 5 linhas de 3 bits
DIGITOS = {
    "0": ("111", "101", "101", "101", "111"), "1": ("010", "110", "010", "010", "111"), "2": ("111", "001", "111", "100", "111"),
    "3": ("111", "001", "011", "001", "111"), "4": ("101", "101", "111", "001", "001"), "5": ("111", "100", "111", "001", "111"),
    "6": ("111", "100", "111", "101", "111"), "7": ("111", "001", "010", "010", "010"), "8": ("111", "101", "111", "101", "111"),
    "9": ("111", "101", "111", "001", "111"),
}


# ======================================================================================================== as texturas (16 x 16)


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    np = t.np
    N = t.N

    def rng(nome, gasto):
        return t.rng(nome + ("_g" if gasto else ""))

    def liso(cor, grao=6, gasto_cor=(120, 104, 80)):
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(cor, r, grao)
            if gasto:
                t.manchas(m, r, 4, gasto_cor, (1.5, 3), 0.4)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def sujo(m, r, gasto, cor=(96, 84, 66)):
        if gasto:
            t.manchas(m, r, 4, cor, (1.5, 3), 0.45)
            t.poeira(m, r, 0.14)

    def numero(m, texto, y, x, cor):
        """Escreve o número (a fonte 3 x 5) com o canto de cima à esquerda em (y, x)."""
        for k, ch in enumerate(texto):
            for dy, linha in enumerate(DIGITOS[ch]):
                for dx, b in enumerate(linha):
                    yy, xx = y + dy, x + 4 * k + dx
                    if b == "1" and 0 <= yy < N and 0 <= xx < N:
                        m[yy, xx, :3] = cor

    # ---------------------------------------------------------------------------------------------------- a polícia e o presídio

    def tela_de_arame(rasgada):
        """A TELA DE ARAME do armário de provas (o recorte): o arame cinza em losango a cada 4 px, o vão vazado (os sacos aparecem atrás);
        a rasgada com o buraco grande no meio e as pontas de arame soltas para dentro."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = np.zeros((N, N, 4), float)
            cor = np.array((150, 152, 156) if not gasto else (124, 92, 64), float)
            for y in range(N):
                for x in range(N):
                    if (x + y) % 4 == 0 or (x - y) % 4 == 0:
                        m[y, x, :3] = cor * (0.85 + 0.3 * r.random())
                        m[y, x, 3] = 255
            m[0, :, :3] = cor * 0.7
            m[0, :, 3] = 255
            m[N - 1, :, :3] = cor * 0.7
            m[N - 1, :, 3] = 255
            if rasgada:
                yy, xx = np.mgrid[0:N, 0:N]
                buraco = ((yy - 9) / 4.5) ** 2 + ((xx - 7) / 3.5) ** 2 < 1
                m[buraco, 3] = 0
                for y, x in ((5, 6), (6, 9), (12, 5), (13, 9), (9, 3), (8, 11)):
                    m[y, x, :3] = cor
                    m[y, x, 3] = 255
            return t.fim(m)
        return gerar

    def saco_pardo(nome, gasto):
        """O SACO DE PROVAS de papel pardo: a dobra da boca grampeada no alto, a fita vermelha de lacre e a etiqueta branca com o
        número (as linhas e os algarismos, sem palavra)."""
        r = rng(nome, gasto)
        m = t.base((168, 132, 86), r, 10)
        m[0:3, :, :3] *= 0.82
        m[3, :, :3] = (150, 40, 36)
        m[7:13, 3:13, :3] = (226, 222, 210)
        numero(m, "47", 8, 5, (40, 40, 44))
        m[12, 4:12, :3] = (120, 120, 120)
        sujo(m, r, gasto, (110, 86, 56))
        return t.fim(m)

    def saco_arma(nome, gasto):
        """O SACO PLÁSTICO DE PROVA com a ARMA apreendida (a resposta do dono, 18/10/2026: as armas valem): o plástico leitoso com o brilho,
        a faixa vermelha do lacre no alto e a silhueta preta do revólver dentro."""
        r = rng(nome, gasto)
        m = t.base((196, 200, 198), r, 8)
        for k in range(0, N, 5):
            for i in range(N):
                if 0 <= i + k - 4 < N:
                    m[i, i + k - 4, :3] = np.clip(m[i, i + k - 4, :3] + 30, 0, 255)
        m[0:2, :, :3] = (170, 44, 40)
        arma = ("..............", ".XXXXXXXXXXX..", ".XXXXXXXXXXXX.", "...XXXXX......", "...XX.XX......", "...XX..X......",
                "..XXX.........", "..XXX.........", "..XX..........")
        for dy, linha in enumerate(arma):
            for dx, ch in enumerate(linha):
                if ch == "X":
                    m[4 + dy, 1 + dx, :3] = (34, 34, 38)
        sujo(m, r, gasto, (120, 110, 90))
        return t.fim(m)

    def espelho(jeito):
        """O VIDRO ESPELHADO ESCURO do interrogatório: o cinza-azulado quase preto, os reflexos foscos em diagonal; o trincado com as
        rachaduras claras; o estilhaçado com o furo do impacto vazado (a parede de trás aparece) e as rachaduras em estrela."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((38, 44, 52), r, 4)
            for k in (-6, 3, 9):
                for i in range(N):
                    for w in (0, 1):
                        x = i + k + w
                        if 0 <= x < N:
                            m[N - 1 - i, x, :3] = np.clip(m[N - 1 - i, x, :3] + 18, 0, 255)
            if jeito == "trincado":
                t.rachaduras(m, r, 4, (150, 158, 166))
            elif jeito == "estilhacado":
                for ang in range(0, 360, 40):
                    a = np.radians(ang + r.uniform(-12, 12))
                    for d in range(2, 9):
                        y, x = int(round(7 + d * np.sin(a))), int(round(8 + d * np.cos(a)))
                        if 0 <= y < N and 0 <= x < N:
                            m[y, x, :3] = (170, 176, 182)
                yy, xx = np.mgrid[0:N, 0:N]
                m[((yy - 7) ** 2 + (xx - 8) ** 2) < 5, 3] = 0
                for _ in range(5):
                    y, x = r.integers(N), r.integers(N)
                    m[y, x, 3] = 0
            if gasto:
                t.poeira(m, r, 0.1, (90, 88, 84))
            return t.fim(m)
        return gerar

    def regua(alto, faixas=False):
        """A RÉGUA DE ALTURA da identificação (os números valem: o dono, 01/11/2026): a de baixo (o pé até 1 m) e a de cima (de 1 m a
        2 m), as linhas a cada 2 px (12,5 cm) e as grossas a cada 4, com os números em cm à esquerda; a de FAIXAS é o fundo
        cinza-azulado com as listras pretas de parede a parede (a parede da foto de frente). A gasta descasca (o branco sai)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            fundo = (150, 160, 170) if faixas else (226, 226, 220)
            m = t.base(fundo, r, 5)
            tinta = (24, 24, 28)
            base_cm = 100 if alto else 0
            for y in range(N - 1, -1, -2):
                grossa = (N - 1 - y) % 4 == 0
                if faixas:
                    m[y, :, :3] = tinta if grossa else (70, 76, 84)
                else:
                    m[y, (12 if grossa else 13):N, :3] = tinta
            # os números (em cm) acima de cada linha grossa de 8 em 8 px: 0 e 50 na de baixo, 100 e 150 na de cima (a régua mostra as
            # colunas 1 a 15: os números de 1 a 11, as linhas de 12 a 15)
            for y in (N - 1, N - 9):
                cm = base_cm + (N - 1 - y) * 100 // N
                numero(m, str(cm), y - 6, 1, tinta if not faixas else (226, 226, 220))
            if gasto:
                for _ in range(6):                                  # o descascado: a massa cinza aparece
                    y, x = r.integers(N), r.integers(N)
                    m[y:y + 2, x:x + 3, :3] = (130, 126, 118)
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def retalhos(nome, gasto):
        """Os RETALHOS de pano no chão (o recorte): as tiras e os triângulos de cor espalhados, o resto vazado."""
        r = rng(nome, gasto)
        m = np.zeros((N, N, 4), float)
        cores = ((168, 44, 40), (44, 82, 150), (214, 196, 150), (60, 120, 70), (220, 160, 40), (230, 230, 226))
        for _ in range(9):
            y, x = r.integers(N - 2), r.integers(N - 3)
            cor = cores[int(r.integers(len(cores)))]
            h, w = int(r.integers(1, 3)), int(r.integers(2, 5))
            m[y:y + h, x:x + w, :3] = cor
            m[y:y + h, x:x + w, 3] = 255
        if gasto:
            t.poeira(m, r, 0.1)
        return t.fim(m)

    def maquina_preta(nome, gasto):
        """A CABEÇA DA MÁQUINA DE PEDAL: o ferro pintado de preto brilhante com os frisos dourados (os arabescos sem nome)."""
        r = rng(nome, gasto)
        m = t.base((22, 22, 24), r, 4)
        for x in range(1, N, 4):
            m[6:9, x, :3] = (176, 146, 70)
            m[7, x + 1 if x + 1 < N else x, :3] = (176, 146, 70)
        m[3, :, :3] = (150, 124, 60)
        sujo(m, r, gasto)
        return t.fim(m)

    def ferro_fundido(nome, gasto):
        """O PÉ DE FERRO FUNDIDO da máquina de pedal: o preto fosco com o rendado vazado (os furos do desenho)."""
        r = rng(nome, gasto)
        m = t.base((34, 34, 36), r, 5)
        for y in range(2, N, 4):
            for x in range(2, N, 4):
                m[y:y + 2, x:x + 2, 3] = 0
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1.5, 3), 0.6)
        return t.fim(m)

    def bandeja(nome, gasto):
        """A BANDEJA DO BANDEJÃO (o desenho compartilhado: a 4D usa no carrinho de assadeiras), vista de cima: o inox estampado com a
        cavidade grande do prato, as três pequenas e a da caneca, a borda clara."""
        r = rng(nome, gasto)
        m = t.base((178, 182, 186), r, 6)
        m[0, :, :3] = m[N - 1, :, :3] = (214, 216, 220)
        m[:, 0, :3] = m[:, N - 1, :3] = (214, 216, 220)
        for y0, y1, x0, x1 in ((2, 9, 2, 14), (10, 14, 2, 6), (10, 14, 7, 10), (10, 14, 11, 14)):
            m[y0:y1, x0:x1, :3] = (138, 142, 146)
            m[y0, x0:x1, :3] = (110, 114, 118)
            m[y0:y1, x0, :3] = (110, 114, 118)
        if gasto:
            t.manchas(m, r, 4, (100, 96, 86), (1, 2.5), 0.45)
            t.riscos(m, r, 5, -24)
        return t.fim(m)

    # ---------------------------------------------------------------------------------------------------- os bombeiros

    def cilindro_epr(nome, gasto):
        """O CILINDRO DO EPR de composto: o amarelo com a faixa preta e as fibras enroladas (as linhas finas em diagonal)."""
        r = rng(nome, gasto)
        m = t.base((216, 182, 40), r, 8)
        for i in range(N):
            for k in range(0, N, 3):
                x = (i + k) % N
                m[i, x, :3] *= 0.9
        m[3:5, :, :3] = (30, 30, 30)
        sujo(m, r, gasto)
        return t.fim(m)

    def visor(trincado):
        """O VISOR DA MÁSCARA panorâmica: o policarbonato escuro com o reflexo e a borracha preta em volta; o trincado com a rachadura."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((26, 26, 28), r, 4)
            m[2:13, 2:14, :3] = (70, 86, 96)
            for i in range(4):
                m[3 + i, 4 + i, :3] = (140, 160, 170)
            m[11:14, 6:10, :3] = (40, 40, 42)
            if trincado:
                t.rachaduras(m, r, 3, (200, 210, 214))
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def abrigo_vidro(quebrado, desbotado=False):
        """O VIDRO DA PORTA DO ABRIGO DE MANGUEIRA: o fundo vermelho de dentro com a mangueira de lona enrolada no carretel (o espiral
        creme) e o esguicho; o reflexo do vidro; o quebrado com o vidro estourado (o furo vazado e as pontas)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            fundo = (196, 120, 116) if desbotado else (120, 26, 24)
            m = t.base(fundo, r, 6)
            yy, xx = np.mgrid[0:N, 0:N]
            d = np.sqrt((yy - 8) ** 2 + (xx - 7) ** 2)
            for raio in (2.5, 4.0, 5.5):
                m[np.abs(d - raio) < 0.6, :3] = (220, 210, 186) if not desbotado else (226, 220, 206)
            m[np.abs(d - 3.25) < 0.4, :3] = (180, 168, 140)
            m[d < 1.3, :3] = (60, 60, 64)
            m[2:5, 13:15, :3] = (150, 120, 60)
            for i in range(5):
                m[1 + i, 9 + i, :3] = np.clip(m[1 + i, 9 + i, :3] + 60, 0, 255)
            if quebrado:
                m[((yy - 6) / 4) ** 2 + ((xx - 9) / 5) ** 2 < 1, 3] = 0
                t.rachaduras(m, r, 3, (210, 214, 216))
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def mangueira_chao(jeito):
        """A MANGUEIRA DE LONA achatada no chão (vista de cima, ao longo de z): o creme da lona com as linhas da trama e a costura; a suja
        com a terra; a rasgada com os rasgos (o vazado, a borracha preta de dentro aparece na beira)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((214, 204, 176), r, 8)
            for y in range(0, N, 2):
                m[y, :, :3] *= 0.9
            m[:, 7, :3] *= 0.8
            if jeito == "suja":
                t.manchas(m, r, 8, (110, 84, 52), (1.5, 3.5), 0.75)
            elif jeito == "rasgada":
                for y0 in (3, 10):
                    m[y0:y0 + 3, 4:11, :3] = (30, 30, 30)
                    m[y0 + 1, 5:10, 3] = 0
            if gasto:
                t.manchas(m, r, 4, (120, 100, 70), (1.5, 3), 0.5)
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def rolo_de_lona(nome, gasto):
        """O ROLO DA MANGUEIRA MEIO ENROLADA visto de cima: a espiral da lona creme (a mesma cor da mangueira estendida) em volta do meio
        (8, 8), as frestas escuras entre as voltas e o furo do meio; opaca (o rolo é um octógono no modelo, os cantos ficam fora dele)."""
        r = rng(nome, gasto)
        m = t.base((214, 204, 176), r, 8)
        for y in range(N):
            for x in range(N):
                dx = x + 0.5 - 8
                dy = y + 0.5 - 8
                d = (dx * dx + dy * dy) ** 0.5
                ang = np.arctan2(dy, dx) / (2 * np.pi)
                if d < 1.3:
                    m[y, x, :3] = (70, 62, 50)
                elif (d / 2.0 + ang) % 1.0 < 0.3:
                    m[y, x, :3] *= 0.62
        if gasto:
            t.manchas(m, r, 4, (120, 100, 70), (1.5, 3), 0.5)
            t.poeira(m, r, 0.12)
        return t.fim(m)

    # ---------------------------------------------------------------------------------------------------- a saúde

    def vinil(cor, rasgado=False):
        """O VINIL do estofado (a cadeira de pressão, a de coleta, a de dentista): o liso com as costuras; o rasgado com a espuma amarela
        aparecendo nos rasgos."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(cor, r, 6)
            m[:, 0, :3] *= 0.8
            m[:, N - 1, :3] *= 0.8
            m[7, :, :3] *= 0.86
            if rasgado:
                for y0, x0 in ((2, 3), (9, 8)):
                    m[y0:y0 + 3, x0:x0 + 5, :3] = (214, 190, 120)
                    m[y0 + 1, x0 + 1:x0 + 4, :3] = (190, 160, 90)
            if gasto:
                t.manchas(m, r, 5, (120, 110, 90), (1.5, 3), 0.4)
                t.rachaduras(m, r, 2, np.clip(np.array(cor, float) * 0.5, 0, 255))
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def frascos(nome, gasto):
        """Os FRASCOS VAZIOS da geladeira de vacinas, de frente: as fileiras de frasquinhos de vidro com as tampas de cor (vermelha,
        azul, laranja, cinza), o vão escuro entre eles; vazios, sem líquido."""
        r = rng(nome, gasto)
        m = t.base((64, 70, 74), r, 4)
        cores = ((176, 50, 44), (50, 90, 170), (210, 120, 40), (150, 150, 150))
        for x in range(1, N - 1, 3):
            m[6:15, x:x + 2, :3] = (190, 200, 204)
            m[5, x:x + 2, :3] = cores[(x // 3) % len(cores)]
        if gasto:
            t.poeira(m, r, 0.12)
        return t.fim(m)

    def oculos(poucos):
        """Os ÓCULOS DE SOL no expositor: as armações pretas, tartaruga e vermelhas com as lentes escuras, de 3 em 3 linhas; o meio vazio
        com os ganchos de arame à mostra."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((210, 210, 206), r, 4)
            cores = ((24, 24, 26), (110, 66, 34), (160, 40, 38), (40, 60, 120))
            k = 0
            for y in range(1, N - 2, 4):
                for x in range(0, N - 3, 5):
                    k += 1
                    if poucos and k % 3:
                        m[y + 1, x + 1:x + 3, :3] = (120, 120, 124)
                        continue
                    cor = cores[k % len(cores)]
                    m[y:y + 2, x:x + 2, :3] = (34, 34, 40)
                    m[y:y + 2, x + 2:x + 4, :3] = (34, 34, 40)
                    m[y, x:x + 4, :3] = cor
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def pentes(poucos):
        """Os PENTES E AS ESCOVAS no expositor: os pentes de cor em pé (os dentes) e as escovas de cabo, nas cartelas; o meio vazio."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((200, 196, 186), r, 4)
            cores = ((40, 40, 44), (190, 60, 120), (50, 120, 190), (200, 160, 40), (110, 70, 40))
            k = 0
            for y in range(1, N - 3, 5):
                for x in range(1, N - 1, 4):
                    k += 1
                    if poucos and k % 2:
                        continue
                    cor = cores[k % len(cores)]
                    if k % 3:
                        m[y:y + 1, x:x + 3, :3] = cor
                        for d in range(3):
                            m[y + 1:y + 3, x + d, :3] = cor if d % 2 == 0 else m[y + 1:y + 3, x + d, :3]
                    else:
                        m[y:y + 2, x:x + 3, :3] = cor
                        m[y + 2:y + 4, x + 1, :3] = cor
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def no_chao(cores, fundo_vazado=True):
        """Os MIÚDOS caídos no chão (o recorte): os óculos e os pentes espalhados do expositor tombado, as pastas do porta-prontuários."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = np.zeros((N, N, 4), float)
            for _ in range(10):
                y, x = r.integers(N - 2), r.integers(N - 3)
                cor = cores[int(r.integers(len(cores)))]
                m[y:y + 2, x:x + 3, :3] = cor
                m[y:y + 2, x:x + 3, 3] = 255
            if gasto:
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def pasta(cor):
        """A PASTA DE PRONTUÁRIO de cor (o papelão plastificado): a lombada com a etiqueta branca e o número do leito."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(cor, r, 6)
            m[5:10, 4:12, :3] = (228, 226, 218)
            numero(m, str(10 + int(r.integers(30)))[:2], 5, 5, (40, 40, 44))
            sujo(m, r, gasto)
            return t.fim(m)
        return gerar

    def gavetinhas(vazias):
        """A FRENTE DO CARRO DE MEDICAÇÃO: as gavetinhas de cor (azul, amarela, vermelha, verde) em grade de 3 colunas por 5 linhas, os
        puxadores e a etiqueta de cada uma; as vazias são os nichos escuros sem as gavetas."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((200, 198, 190), r, 4)
            cores = ((52, 96, 176), (220, 184, 44), (186, 52, 46), (60, 140, 80))
            for row in range(5):
                for col in range(3):
                    y0, x0 = 1 + row * 3, 1 + col * 5
                    if vazias:
                        m[y0:y0 + 2, x0:x0 + 4, :3] = (30, 30, 32)
                    else:
                        m[y0:y0 + 2, x0:x0 + 4, :3] = cores[(row + col) % 4]
                        m[y0 + 1, x0 + 1:x0 + 3, :3] = (230, 230, 226)
            if gasto:
                t.manchas(m, r, 4, (120, 110, 90), (1.5, 3), 0.4)
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def traqueia(nome, gasto):
        """O TUBO CORRUGADO do respirador: o plástico azul-claro com os anéis a cada 2 px."""
        r = rng(nome, gasto)
        m = t.base((150, 190, 214), r, 6)
        for y in range(0, N, 2):
            m[y, :, :3] *= 0.78
        sujo(m, r, gasto, (120, 120, 110))
        return t.fim(m)

    def negatoscopio(rachado):
        """O NEGATOSCÓPIO APAGADO: o acrílico leitoso cinza-claro (a luz desligada) com a moldura e os prendedores no alto; o rachado."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((196, 200, 202), r, 4)
            m[0:2, :, :3] = (120, 124, 128)
            m[1, 3:5, :3] = (60, 60, 64)
            m[1, 11:13, :3] = (60, 60, 64)
            if rachado:
                t.rachaduras(m, r, 4, (110, 112, 114))
            if gasto:
                t.manchas(m, r, 4, (150, 140, 110), (1.5, 3), 0.4)
            return t.fim(m)
        return gerar

    def raio_x(qual):
        """O FILME DE RAIO-X COM OS OSSOS (a resposta 4 do dono, 18/10/2026: é a função do raio-x): o preto azulado do filme com os ossos
        em branco acinzentado; o TÓRAX (a coluna, as costelas em arco, as clavículas), a MÃO (os dedos e os ossinhos do punho) e o
        JOELHO (o fêmur, a patela, a tíbia e a fíbula)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((20, 24, 32), r, 4)
            osso = (206, 210, 214)
            meio_osso = (130, 136, 146)
            yy, xx = np.mgrid[0:N, 0:N]
            if qual == "torax":
                # o tórax: o tecido cinza-azulado, os dois PULMÕES escuros, o mediastino e a coluna claros no meio, as COSTELAS em arco
                # descendo para fora por cima dos pulmões e as CLAVÍCULAS no alto
                # (13/11/2026, a foto da vitrine: as costelas de 2 em 2 linhas faziam uma escada; agora finas, de 3 em 3, cada uma
                # saindo reta da coluna e caindo para fora, com duas linhas escuras do pulmão entre elas)
                m[..., :3] = (62, 68, 82)
                for cx in (4.2, 11.8):
                    m[((xx - cx) / 3.0) ** 2 + ((yy - 8.2) / 5.4) ** 2 < 1, :3] = (16, 18, 26)
                coracao = ((xx - 9.6) / 2.6) ** 2 + ((yy - 10.6) / 2.4) ** 2 < 1
                m[coracao, :3] = np.maximum(m[coracao, :3], (96, 102, 116))
                m[1:15, 7:9, :3] = (176, 182, 192)
                for y in range(2, 15, 2):
                    m[y, 7:9, :3] = (136, 142, 154)
                for y0 in (4, 7, 10):
                    for d in range(1, 7):
                        y = y0 + (0 if d <= 2 else 1 if d <= 5 else 2)
                        for x in (7 - d, 8 + d):
                            if 0 <= x < N and y < N:
                                m[y, x, :3] = (150, 158, 170) if d <= 4 else meio_osso
                m[2, 2:7, :3] = osso
                m[2, 9:14, :3] = osso
                m[3, 1, :3] = meio_osso
                m[3, 14, :3] = meio_osso
            elif qual == "mao":
                # a mão: o rádio e a ulna do antebraço embaixo, os ossinhos do punho, os metacarpos abrindo em leque e os dedos com as
                # falanges (as juntas escuras); o polegar de lado
                # a carne em volta dos ossos (o cinza do tecido: a palma, os dedos e o polegar), para ler como mão e não como letra
                pele = (50, 56, 70)
                m[8:16, 4:13, :3] = pele
                for x, topo in ((5, 3), (7, 1), (9, 2), (11, 4)):
                    m[max(topo - 1, 0):9, x - 1:x + 2, :3] = pele
                for k in range(4):
                    m[10 - k, max(3 - k, 0):7 - k, :3] = pele
                m[13:16, 6:8, :3] = osso
                m[13:16, 9:11, :3] = osso
                m[11:13, 6:11, :3] = meio_osso
                for x, topo in ((5, 3), (7, 1), (9, 2), (11, 4)):
                    for y in range(topo, 11):
                        if y not in (topo + 2, topo + 5, 7):
                            m[y, x, :3] = osso
                for k in range(4):
                    m[10 - k, 4 - k, :3] = osso
                    m[10 - k, 5 - k, :3] = osso
            else:
                # a perna em volta dos ossos (o cinza do tecido, mais larga no joelho), para ler como perna e não como letra
                pele = (50, 56, 70)
                m[:, 3:14, :3] = pele
                m[4:11, 2:15, :3] = pele
                m[0:6, 6:10, :3] = osso
                m[6:8, 5:11, :3] = osso
                m[5:8, 11:13, :3] = meio_osso
                m[9:11, 5:11, :3] = osso
                m[11:16, 6:9, :3] = osso
                m[11:16, 10, :3] = meio_osso
            m[0, 13:15, :3] = (230, 230, 230)
            if gasto:
                t.poeira(m, r, 0.08, (60, 60, 60))
                t.rachaduras(m, r, 1, (60, 64, 70))
            return t.fim(m)
        return gerar

    def fole(murcho):
        """O FOLE da estação de anestesia: a sanfona de borracha azul-acinzentada em gomos (as dobras claras e escuras); o murcho, amassado."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((96, 116, 140), r, 6)
            for y in range(N):
                m[y, :, :3] *= 1.15 if y % 3 == 0 else 0.85 if y % 3 == 2 else 1.0
            if murcho:
                t.rachaduras(m, r, 4, (60, 70, 84))
            sujo(m, r, gasto)
            return t.fim(m)
        return gerar

    def escotilha(quebrada):
        """A ESCOTILHA da lavadora (o recorte): o aro de inox redondo e o vidro grosso esverdeado com o reflexo; os cantos vazados; a
        quebrada com o vidro estilhaçado (o furo vazado e as rachaduras)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = np.zeros((N, N, 4), float)
            yy, xx = np.mgrid[0:N, 0:N]
            d = np.sqrt((yy - 7.5) ** 2 + (xx - 7.5) ** 2)
            vidro = d < 6.2
            aro = (d >= 6.2) & (d < 7.9)
            m[aro, :3] = (180, 184, 188)
            m[aro, 3] = 255
            m[vidro, :3] = (70, 96, 92)
            m[vidro, 3] = 255
            for i in range(4):
                m[4 + i, 4 + i, :3] = (150, 176, 172)
            if quebrada:
                m[((yy - 7) / 3.5) ** 2 + ((xx - 8) / 3) ** 2 < 1, 3] = 0
                t.rachaduras(m, r, 3, (200, 206, 208))
            if gasto:
                t.poeira(m, r, 0.1)
            return t.fim(m)
        return gerar

    def tambor_lavadora(nome, gasto):
        """O TAMBOR de inox furado, visto pela boca: o fundo escuro com os furos em grade e as aletas."""
        r = rng(nome, gasto)
        m = t.base((92, 96, 100), r, 6)
        for y in range(1, N, 3):
            for x in range(1, N, 3):
                m[y, x, :3] = (30, 30, 32)
        m[:, 7:9, :3] = (130, 134, 138)
        sujo(m, r, gasto)
        return t.fim(m)

    def saco_mortuario(aberto):
        """O SACO MORTUÁRIO preto (a resposta 3 do dono, 18/10/2026): o vinil preto fosco com o zíper prateado no meio, ao comprido; o
        aberto, com as abas dobradas e o zíper aberto."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((26, 26, 28), r, 5)
            if aberto:
                m[:, 6:10, :3] = (14, 14, 16)
                m[:, 5, :3] = (150, 152, 156)
                m[:, 10, :3] = (150, 152, 156)
            else:
                m[:, 7:9, :3] = (150, 152, 156)
                m[::2, 7, :3] = (90, 92, 96)
            if gasto:
                t.poeira(m, r, 0.12, (110, 106, 100))
            return t.fim(m)
        return gerar

    def travessao(nome, gasto):
        """O TRAVESSÃO da balança: o metal claro com a régua de marcas de 1 em 1 px e os números pequenos."""
        r = rng(nome, gasto)
        m = t.base((200, 202, 204), r, 4)
        for x in range(0, N, 2):
            m[9:13, x, :3] = (40, 40, 44)
        for x in range(0, N, 4):
            m[6:13, x, :3] = (40, 40, 44)
        sujo(m, r, gasto)
        return t.fim(m)

    def bomba(nome, gasto):
        """A BOMBA DE INFUSÃO, de frente: o plástico branco-acinzentado, o visor apagado no alto e as teclas cinza; a porta do equipo."""
        r = rng(nome, gasto)
        m = t.base((210, 212, 206), r, 5)
        m[2:6, 2:9, :3] = (40, 48, 50)
        for y in (8, 11):
            for x in (2, 5, 8):
                m[y:y + 2, x:x + 2, :3] = (130, 132, 136)
        m[2:14, 11:14, :3] = (176, 180, 184)
        sujo(m, r, gasto)
        return t.fim(m)

    def desfibrilador(nome, gasto):
        """O DESFIBRILADOR, de frente: o plástico laranja-amarelado, a tela apagada, o botão grande e as pás nos encaixes dos lados."""
        r = rng(nome, gasto)
        m = t.base((214, 140, 40), r, 6)
        m[2:9, 4:12, :3] = (34, 38, 40)
        m[10:13, 6:10, :3] = (176, 44, 40)
        for x0 in (0, 13):
            m[4:13, x0:x0 + 3, :3] = (44, 44, 46)
        sujo(m, r, gasto)
        return t.fim(m)

    def vidro_limpo(nome, gasto):
        """O VIDRO da porta (o recorte): quase todo vazado, só os dois riscos de reflexo em diagonal e a beira fosca (o que está atrás
        aparece: os frascos da geladeira, o fundo do abrigo aberto); o gasto, com a poeira e uma rachadura."""
        r = rng(nome, gasto)
        m = np.zeros((N, N, 4), float)
        for k in (3, 6):
            for i in range(N):
                x = i + k - 6
                if 0 <= x < N and (i // 3) % 2 == 0:
                    m[N - 1 - i, x, :3] = (214, 222, 226)
                    m[N - 1 - i, x, 3] = 255
        m[0, :, :3] = m[N - 1, :, :3] = (170, 176, 180)
        m[0, :, 3] = m[N - 1, :, 3] = 255
        if gasto:
            for _ in range(10):
                y, x = r.integers(N), r.integers(N)
                m[y, x, :3] = (150, 144, 132)
                m[y, x, 3] = 255
            t.rachaduras(m, r, 1, (200, 204, 206))
            m[m[..., :3].sum(axis=2) > 0, 3] = 255
        return t.fim(m)

    def refletor(nome, gasto):
        """O REFLETOR do dentista, de baixo: o espelho facetado apagado dentro da moldura bege."""
        r = rng(nome, gasto)
        m = t.base((200, 194, 176), r, 4)
        m[3:13, 2:14, :3] = (150, 160, 166)
        for y in range(3, 13, 2):
            m[y, 2:14, :3] *= 0.86
        sujo(m, r, gasto)
        return t.fim(m)

    tex = {
        # a polícia e o presídio
        "d4s_tela_de_arame": tela_de_arame(False),
        "d4s_tela_rasgada": tela_de_arame(True),
        "d4s_saco_pardo": saco_pardo,
        "d4s_saco_arma": saco_arma,
        "d4s_espelho_escuro": espelho("inteiro"),
        "d4s_espelho_trincado": espelho("trincado"),
        "d4s_espelho_estilhacado": espelho("estilhacado"),
        "d4s_regua_baixo": regua(False),
        "d4s_regua_alto": regua(True),
        "d4s_faixas_baixo": regua(False, True),
        "d4s_faixas_alto": regua(True, True),
        "d4s_retalhos": retalhos,
        "d4s_pano_capa": t.tecido((176, 166, 140)),
        "d4s_capa_encardida": t.tecido((96, 98, 88)),
        "d4s_maquina_preta": maquina_preta,
        "d4s_maquina_industrial": t.metal((150, 166, 150)),
        "d4s_ferro_fundido": ferro_fundido,
        "d4s_ferrugem": liso((118, 64, 34), 18, (80, 40, 24)),
        "d4s_maquina_escrever": t.metal((52, 70, 58)),
        "d4s_teclas": liso((40, 40, 42), 30),
        "d4s_bandeja": bandeja,
        "d4s_uniforme": t.tecido((214, 120, 40)),
        # os bombeiros
        "d4s_cilindro_epr": cilindro_epr,
        "d4s_visor": visor(False),
        "d4s_visor_trincado": visor(True),
        "d4s_abrigo_vidro": abrigo_vidro(False),
        "d4s_abrigo_vidro_quebrado": abrigo_vidro(True),
        "d4s_abrigo_vidro_desbotado": abrigo_vidro(False, True),
        "d4s_abrigo_dentro": liso((84, 22, 20), 6),
        "d4s_abrigo_desbotado": t.metal((190, 118, 112)),
        "d4s_mangueira_chao": mangueira_chao("limpa"),
        "d4s_mangueira_suja": mangueira_chao("suja"),
        "d4s_mangueira_rasgada": mangueira_chao("rasgada"),
        "d4s_rolo_de_lona": rolo_de_lona,
        # a saúde
        "d4s_vinil_petroleo": vinil((36, 84, 96)),
        "d4s_vinil_vinho": vinil((110, 30, 44)),
        "d4s_vinil_verde_agua": vinil((96, 176, 166)),
        "d4s_vinil_azul": vinil((52, 96, 168)),
        "d4s_vinil_verde_rasgado": vinil((96, 176, 166), True),
        "d4s_vinil_azul_rasgado": vinil((52, 96, 168), True),
        "d4s_frascos": frascos,
        "d4s_dentro_branco": liso((206, 210, 210), 4),
        "d4s_oculos": oculos(False),
        "d4s_oculos_poucos": oculos(True),
        "d4s_pentes": pentes(False),
        "d4s_pentes_poucos": pentes(True),
        "d4s_oculos_chao": no_chao(((24, 24, 26), (110, 66, 34), (160, 40, 38), (40, 60, 120))),
        "d4s_pastas_chao": no_chao(((52, 96, 176), (186, 52, 46), (220, 184, 44), (60, 140, 80), (228, 226, 218))),
        "d4s_pasta_azul": pasta((52, 96, 176)),
        "d4s_pasta_vermelha": pasta((186, 52, 46)),
        "d4s_pasta_amarela": pasta((220, 184, 44)),
        "d4s_pasta_verde": pasta((60, 140, 80)),
        "d4s_gavetinhas": gavetinhas(False),
        "d4s_gavetinhas_vazias": gavetinhas(True),
        "d4s_traqueia": traqueia,
        "d4s_negatoscopio": negatoscopio(False),
        "d4s_negatoscopio_rachado": negatoscopio(True),
        "d4s_rx_torax": raio_x("torax"),
        "d4s_rx_mao": raio_x("mao"),
        "d4s_rx_joelho": raio_x("joelho"),
        "d4s_creme_rx": t.plastico((214, 206, 182)),
        "d4s_fole": fole(False),
        "d4s_fole_murcho": fole(True),
        "d4s_escotilha": escotilha(False),
        "d4s_escotilha_quebrada": escotilha(True),
        "d4s_tambor_lavadora": tambor_lavadora,
        "d4s_gaveta_dentro": liso((40, 42, 44), 4),
        "d4s_saco_mortuario": saco_mortuario(False),
        "d4s_saco_aberto": saco_mortuario(True),
        "d4s_osso": liso((214, 204, 176), 10, (150, 130, 100)),
        "d4s_tapete_borracha": liso((34, 34, 36), 10),
        "d4s_travessao": travessao,
        "d4s_bomba": bomba,
        "d4s_desfibrilador": desfibrilador,
        "d4s_refletor": refletor,
        "d4s_bege_hospital": t.plastico((206, 196, 168)),
        "d4s_branco_liso": liso((224, 226, 224), 4, (170, 160, 130)),
        "d4s_vidro_limpo": vidro_limpo,
    }
    return tex


# ======================================================================================================== os auxiliares


_giro_x = decoracao3_3d._giro_x      # (o ângulo, o cy, o cz, o cx = 8)
_giro_z = decoracao3_3d._giro_z      # (o ângulo, o cx, o cy, o cz = 8)
_giro = decoracao3_3d._giro          # (o ângulo, o cx = 8, o cz = 8, o cy = 0): no eixo y
_giro_y = decoracao3_dentro._giro_y  # (o x, o z, o ângulo): a dobradiça
_mover = decoracao3_3d._mover        # (as caixas, o dx, o dy, o dz)


def _rodar(caixas, rot):
    """As caixas (as que ainda não têm giro) com o mesmo giro: a peça inteira inclinada."""
    return [{**c, "rot": c["rot"] or rot} for c in caixas]


def _rodinhas(g, pontos, y1=1.2, mat="borracha"):
    """Os rodízios (a rodinha e o garfo) nos pontos (x, z) do canto."""
    B = g.B
    return [B((x, 0, z), (x + 1.4, y1, z + 1.4), mat) for x, z in pontos]


# ======================================================================================================== a polícia e o presídio (§3.1)


def _armario_de_provas(g, jeito="cheio"):
    """O ARMÁRIO DE PROVAS (EM 9): o armário-gaiola de cantoneira com a tela de arame nos lados e na porta, as prateleiras de chapa e os
    sacos de provas (os pardos lacrados e os plásticos com a arma apreendida: o dono, 18/10/2026); o ARROMBADO com a tela da porta
    rasgada e os sacos no chão em volta (na frente, z de 0 a 4), o VAZIO, o MEIO cheio. A gaiola fica de z 4 a 16 (encostada), até 28 px."""
    B = g.B
    k = "ferro_escuro"
    tela = "d4s_tela_rasgada" if jeito == "arrombado" else "d4s_tela_de_arame"
    c = []
    for x in (1, 14):
        for z in (4, 14.6):
            c.append(B((x, 0, z), (x + 1.2, 28, z + 1.4), k))
    for y in (0.6, 9.5, 18.5, 27):
        c.append(B((1.6, y, 4.4), (14.4, y + 0.8, 15.6), "aco_cinza"))
    c += [B((1.2, 0.6, 15.6), (14.8, 27.8, 15.9), "d4s_tela_de_arame"),
          B((1.05, 0.6, 5.4), (1.25, 27.8, 14.6), "d4s_tela_de_arame"), B((14.75, 0.6, 5.4), (14.95, 27.8, 14.6), "d4s_tela_de_arame"),
          B((2.2, 0.6, 4.2), (13.8, 27.8, 4.4), tela),
          B((13.8, 13, 3.6), (14.4, 15.5, 4.2), "cromado"), B((13.6, 12, 3.4), (14.2, 12.8, 4.2), "latao")]
    prateleiras = {"cheio": ((1, 1, 1), (1, 1, 1), (1, 1, 1)), "meio": ((1, 0, 1), (0, 1, 0), (1, 0, 0)), "vazio": ((0, 0, 0),) * 3,
                   "arrombado": ((0, 1, 0), (1, 0, 0), (0, 0, 1))}[jeito]
    for andar, y in enumerate((1.4, 10.3, 19.3)):
        for lugar, (x0, x1) in enumerate(((2.2, 5.8), (6.4, 9.6), (10.2, 13.6))):
            if prateleiras[andar][lugar]:
                alto = 5.5 + (lugar + andar) % 3 * 1.2
                mat = "d4s_saco_arma" if (andar + lugar) % 4 == 1 else "d4s_saco_pardo"
                c.append(B((x0, y, 7 + lugar % 2), (x1, y + alto, 12.5 - (andar % 2)), mat))
    if jeito == "arrombado":
        # os sacos no chão em volta: deitados na frente da gaiola
        c += [B((1.5, 0, 0.6), (6.5, 2.2, 3.6), "d4s_saco_pardo", rot=_giro(22.5, 4, 2)),
              B((8, 0, 0.4), (12.5, 1.6, 3.4), "d4s_saco_arma", rot=_giro(-22.5, 10, 2)),
              B((12, 0, 1.5), (15.5, 1.2, 3.8), "d4s_saco_pardo")]
    return c


def variantes_do_armario_de_provas(g):
    return [lambda: _armario_de_provas(g, "arrombado"), lambda: _armario_de_provas(g, "vazio"), lambda: _armario_de_provas(g, "meio")]


def _espelho(g, vidro="d4s_espelho_escuro", ponta="sozinho", torto=False):
    """O ESPELHO FALSO do interrogatório (EM 11), no bloco de cima do piso, encostado na parede de trás (z 14,6 a 16): o vidro escuro
    de 1 a 3 blocos emendados (a lógica da longarina: o SOZINHO com a moldura dos 4 lados; a ESQUERDA, o MEIO e a DIREITA emendam); o
    trincado e o estilhaçado; o TORTO, pendurado por uma ponta (o canto de cima da esquerda preso no parafuso da parede)."""
    B = g.B
    m = "d3a_moldura"
    x0 = 0 if ponta in ("meio", "direita") else 1
    x1 = 16 if ponta in ("meio", "esquerda") else 15
    c = [B((x0, 2, 15.2), (x1, 14, 15.8), m, {"north": vidro}),
         B((x0, 1, 14.6), (x1, 2, 16), m), B((x0, 14, 14.6), (x1, 15, 16), m)]
    if ponta in ("sozinho", "esquerda"):
        c.append(B((0, 1, 14.6), (1, 15, 16), m))
    if ponta in ("sozinho", "direita"):
        c.append(B((15, 1, 14.6), (16, 15, 16), m))
    if torto:
        c = _rodar(c, _giro_z(-22.5, 1.5, 14.5, 15.3)) + [B((1, 14, 15.2), (2, 15, 16), "ferro_escuro")]
    return c


def variantes_do_espelho(g):
    """O estado x 4 + a ponta (o inteiro, o trincado, o estilhaçado; o sozinho, a esquerda, o meio, a direita); o 12, o torto."""
    v = []
    for vidro in ("d4s_espelho_escuro", "d4s_espelho_trincado", "d4s_espelho_estilhacado"):
        for ponta in ("sozinho", "esquerda", "meio", "direita"):
            v.append(lambda vidro=vidro, ponta=ponta: _espelho(g, vidro, ponta))
    v.append(lambda: _espelho(g, "d4s_espelho_trincado", torto=True))
    return v[1:]


def _regua(g, faixas=False):
    """A RÉGUA DE ALTURA (EM 16, o canto da identificação), na célula do chão, colada na parede de trás, do piso até 1,9 m: a de baixo e a
    de cima (as texturas com os números: 0 e 50, 100 e 150 cm); a de FAIXAS, o painel largo cinza com as listras. Sem colisão."""
    B = g.B
    if faixas:
        return [B((0, 0, 15.6), (16, 16, 16), "d4s_faixas_baixo", sem=("down",)),
                B((0, 16, 15.6), (16, 30, 16), "d4s_faixas_alto", sem=("up",), uvdy=14)]
    return [B((1, 0, 15.5), (15, 16, 16), "d4s_regua_baixo", sem=("down",)), B((1, 16, 15.5), (15, 30, 16), "d4s_regua_alto", uvdy=14),
            B((0.5, 29.5, 15.3), (15.5, 30.2, 16), "aco_cinza")]


def _tripe(g, jeito="camera"):
    """O TRIPÉ da câmera (EM 16): as três pernas abertas (os giros de 22,5 graus), a coluna e a cabeça; a câmera virada para a frente
    (a régua): o corpo preto e a lente; o SEM A CÂMERA (só a sapata); o CAÍDO, deitado no chão, as pernas fechadas, e a câmera ao lado."""
    B = g.B
    p = "aco_cinza"
    if jeito == "caido":
        perna = [B((7.2, 0, 2), (8, 0.8, 16), p), B((8.2, 0, 2), (9, 0.8, 16), p), B((7.7, 0.8, 2), (8.5, 1.6, 16), p),
                 B((7, 0, 0.5), (9.2, 1.8, 2.5), "ferro_escuro")]
        c = _rodar(perna, _giro(45, 8, 8))
        return c + [B((10.5, 0, 1), (14.5, 3, 4), "plastico_preto"), B((11.6, 0.6, 0), (13.4, 2.4, 1), "vidro", {"north": "ferro_escuro"})]
    c = [B((7.6, -1.07, 8.6), (8.4, 15, 9.4), p, rot=_giro_x(22.5, 15, 9)),
         B((7.6, -1.07, 7.6), (8.4, 15, 8.4), p, rot=_giro_z(22.5, 8, 15, 8)),
         B((7.6, -1.07, 7.6), (8.4, 15, 8.4), p, rot=_giro_z(-22.5, 8, 15, 8)),
         B((7.4, 13, 7.4), (8.6, 21, 8.6), "ferro_escuro"), B((6.5, 21, 6.5), (9.5, 22, 9.5), "ferro_escuro")]
    # as sapatas de borracha na ponta de cada perna, no chão (a perna fina não segura sozinha)
    c += [B((7.2, 0, 2.2), (8.8, 0.8, 3.6), "borracha"), B((13.4, 0, 7.2), (14.9, 0.8, 8.8), "borracha"), B((1.1, 0, 7.2), (2.6, 0.8, 8.8), "borracha")]
    if jeito == "camera":
        c += [B((5.5, 22, 6), (10.5, 25.5, 10), "plastico_preto"), B((6.8, 22.6, 4), (9.2, 25, 6), "ferro_escuro", {"north": "vidro"}),
              B((6, 25.5, 7.5), (8, 26.4, 9), "plastico_preto")]
    return c


def variantes_do_tripe(g):
    return [lambda: _tripe(g, "sem_camera"), lambda: _tripe(g, "caido")]


def _cabeca_industrial(g):
    """A CABEÇA da máquina de costura INDUSTRIAL (o verde-acinzentado claro): a base, a coluna da direita, o braço e a ponta da agulha."""
    B = g.B
    k = "d4s_maquina_industrial"
    return [B((3, 12, 5), (13, 13, 10), k), B((10.5, 13, 5.5), (13, 19, 9.5), k), B((3.5, 17, 6), (13, 19.5, 9), k),
            B((3.5, 13.2, 6.2), (5.5, 17, 8.8), k), B((4.2, 12.6, 7), (4.6, 13.2, 7.4), "cromado"),
            B((13, 15, 6.5), (14.5, 18, 8), "ferro_escuro"), B((11.8, 19.5, 7), (12.4, 20, 7.6), "cromado")]


def _cabeca_preta(g):
    """A CABEÇA da máquina de PEDAL: o ferro preto com os frisos dourados, o volante na direita."""
    B = g.B
    k = "d4s_maquina_preta"
    return [B((3, 12, 5.5), (12, 13, 10), k), B((9.5, 13, 6), (12, 18.5, 9.5), k), B((3.5, 16.5, 6.4), (12, 18.8, 9), k),
            B((3.6, 13.2, 6.6), (5.4, 16.6, 8.8), k), B((4.2, 12.6, 7.4), (4.6, 13.2, 7.8), "cromado"),
            B((12, 13.5, 6.2), (12.8, 18, 9.4), "cromado")]


def _cabeca_no_chao(g, caixas):
    """A cabeça da máquina caída no chão, na frente da mesa: deitada de costas (o braço para cima), girada de 22,5 graus."""
    deitada = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        deitada.append({**c, "de": [a[0], a[2] - 5, 16 - b[1] + 5.5], "ate": [b[0], b[2] - 5, 16 - a[1] + 5.5], "rot": None})
    return _rodar(deitada, _giro(22.5, 8, 5))


def _maquina_de_costura(g, jeito="industrial", cabeca=True, retalhos=False, coberta=False):
    """A MÁQUINA DE COSTURA (LA 34): a INDUSTRIAL (a mesa de fórmica nos pés de ferro, o motor embaixo, a cabeça clara, o carretel) e a DE
    PEDAL (o pé de ferro fundido rendado, o pedal e o volante grande, o gabinete de madeira, a cabeça preta com os frisos); a cabeça
    caída no chão; coberta com o pano; os retalhos de pano no chão."""
    B = g.B
    c = []
    if jeito == "industrial":
        c += [B((0, 11, 2), (16, 12, 14), "d3s_formica"), B((0.6, 0, 2.6), (1.8, 11, 3.8), "ferro_escuro"),
              B((14.2, 0, 2.6), (15.4, 11, 3.8), "ferro_escuro"), B((0.6, 0, 12.2), (1.8, 11, 13.4), "ferro_escuro"),
              B((14.2, 0, 12.2), (15.4, 11, 13.4), "ferro_escuro"), B((1.8, 2, 12.4), (14.2, 3, 13.2), "ferro_escuro"),
              B((9, 7, 5), (14, 11, 10), "aco_cinza")]
        if coberta:
            c += [B((2.5, 12, 4.4), (14.5, 20, 10.6), "d4s_pano_capa"), B((2.5, 9, 1.6), (14.5, 12, 2), "d4s_pano_capa")]
        elif cabeca:
            c += _cabeca_industrial(g)
        else:
            c += _cabeca_no_chao(g, _cabeca_industrial(g))
    else:
        c += [B((0, 11, 3), (16, 12.2, 13), "madeira_media"), B((0.5, 8, 3.5), (5, 11, 12.5), "madeira_media"),
              B((1, 0, 4), (2, 11, 12), "d4s_ferro_fundido"), B((14, 0, 4), (15, 11, 12), "d4s_ferro_fundido"),
              B((2, 1, 5), (14, 1.8, 11), "d4s_ferro_fundido"), B((4, 1.8, 6), (12, 2.4, 10), "ferro_escuro"),
              B((12.6, 2, 5.5), (13.4, 9.5, 10.5), "ferro_escuro"), B((12.4, 5.2, 7.6), (13.6, 6.4, 8.4), "cromado"),
              B((2, 9, 7.6), (14, 9.6, 8.4), "ferro_escuro")]
        c += _cabeca_preta(g) if cabeca else _cabeca_no_chao(g, _cabeca_preta(g))
    if retalhos:
        c.append(B((0, 0, 0), (16, 0.15, 16), "d4s_retalhos", sem=("down", "north", "south", "east", "west")))
    return c


def variantes_da_maquina(g):
    """1 a industrial sem a cabeça (caída no chão na frente); 2 a de pedal; 3 a de pedal sem a cabeça; 4 a industrial coberta; 5 a
    industrial com os retalhos; 6 a de pedal com os retalhos."""
    return [lambda: _maquina_de_costura(g, cabeca=False), lambda: _maquina_de_costura(g, "pedal"),
            lambda: _maquina_de_costura(g, "pedal", cabeca=False), lambda: _maquina_de_costura(g, coberta=True),
            lambda: _maquina_de_costura(g, retalhos=True), lambda: _maquina_de_costura(g, "pedal", retalhos=True)]


def _bandeja(g, x0=3.5, z0=1.5, y0=0.0, rot=None):
    """A BANDEJA DO BANDEJÃO (o desenho compartilhado, a lista §4; a 4D o usa no carrinho de assadeiras): o inox estampado de 9 por 13
    px com as cavidades em cima (a textura) e a borda dobrada; deitada no chão (de cima, as cavidades)."""
    B = g.B
    return [B((x0, y0, z0), (x0 + 9, y0 + 0.7, z0 + 13), "d33_inox", {"up": "d4s_bandeja"}, rot=rot)]


def _caneca(g, x, z, y=0.0, deitada=False):
    """A CANECA de alumínio com a alça (o lado de dentro escuro)."""
    B = g.B
    if deitada:
        return [B((x, y, z), (x + 3.4, y + 2.4, z + 2.4), "lata", {"east": "d34_caneca_dentro"}),
                B((x + 0.8, y + 0.4, z + 2.4), (x + 2.6, y + 1.8, z + 3), "lata")]
    return [B((x, y, z), (x + 2.4, y + 3.2, z + 2.4), "lata", {"up": "d34_caneca_dentro"}),
            B((x + 2.4, y + 0.8, z + 0.8), (x + 3, y + 2.6, z + 1.6), "lata")]


def _bandeja_da_cela(g, jeito="de_pe"):
    """A BANDEJA DA CELA (EM 18): DE PÉ, encostada no que fica atrás (o beliche: a ponta de cima chega a z 16); VIRADA no chão; com a
    CANECA em cima; SÓ A CANECA caída; 2 ou 3 EMPILHADAS; com a SACOLA DE ROUPAS dobradas ao lado (o uniforme laranja)."""
    B = g.B
    if jeito == "de_pe":
        return [B((3.5, 0, 10.4), (12.5, 13, 11.1), "d33_inox", {"north": "d4s_bandeja"}, rot=_giro_x(22.5, 0, 11.1))]
    if jeito == "virada":
        return [B((3.5, 0, 1.5), (12.5, 0.7, 14.5), "d33_inox", {"down": "d4s_bandeja"}, rot=_giro(22.5))]
    if jeito == "caneca":
        return _bandeja(g) + _caneca(g, 9, 3, 0.7)
    if jeito == "so_caneca":
        return _rodar(_caneca(g, 6, 7, 0, True), _giro(22.5, 7.5, 8))
    if jeito in ("duas", "tres"):
        c = _bandeja(g) + _bandeja(g, 3.9, 1.2, 0.7, _giro(22.5, 8.4, 7.7))
        if jeito == "tres":
            c += _bandeja(g, 3.2, 1.8, 1.4)
        return c
    return _bandeja(g, 1, 1.5) + [B((10.5, 0, 4), (15.5, 4.5, 10), "sacola", {"up": "d4s_uniforme"}),
                                  B((11, 4.5, 4.5), (15, 5.4, 9.5), "d4s_uniforme")]


def variantes_da_bandeja(g):
    """1 virada; 2 com a caneca; 3 só a caneca caída; 4 duas empilhadas; 5 três; 6 com a sacola de roupas."""
    return [lambda j=j: _bandeja_da_cela(g, j) for j in ("virada", "caneca", "so_caneca", "duas", "tres", "sacola")]


def _grade(g, jeito):
    """A GRADE DE CELA ARROMBADA (EM 19; o desenho de hoje, o lab/gera_decoracao.py: as barras de 1,2 px em x 0,2, 3,3, 6,4, 9,5,
    12,6 e 14,8 e as três travessas): as BARRAS ENTORTADAS (as duas do meio abertas em arco: as metades giradas de 22,5 graus, presas
    em cima e embaixo; a travessa do meio partida), a SERRADA (os tocos e os pedaços no chão) e a FERRUGEM FORTE nos pontos da força."""
    B = g.B
    k = "ferro_escuro"
    c = [B((0, 0, 7), (16, 1, 9), k), B((0, 15, 7), (16, 16, 9), k)]
    meio = (6.4, 9.5)
    for x in (0.2, 3.3, 6.4, 9.5, 12.6, 14.8):
        if jeito == "ferrugem":
            c += [B((x, 1, 7.4), (x + 1.2, 6, 8.6), k), B((x, 6, 7.4), (x + 1.2, 10, 8.6), "d4s_ferrugem" if x in meio or x == 3.3 else k),
                  B((x, 10, 7.4), (x + 1.2, 15, 8.6), k)]
        elif x in meio and jeito == "entortadas":
            s = 1 if x < 8 else -1
            c += [B((x, 1, 7.4), (x + 1.2, 8.2, 8.6), "d4s_ferrugem", rot=_giro_z(22.5 * s, x + 0.6, 1)),
                  B((x, 7.8, 7.4), (x + 1.2, 15, 8.6), "d4s_ferrugem", rot=_giro_z(-22.5 * s, x + 0.6, 15))]
        elif x in meio and jeito == "serrada":
            c += [B((x, 1, 7.4), (x + 1.2, 3.5, 8.6), k, {"up": "d4s_ferrugem"}), B((x, 12.5, 7.4), (x + 1.2, 15, 8.6), k, {"down": "d4s_ferrugem"})]
        else:
            c.append(B((x, 1, 7.4), (x + 1.2, 15, 8.6), k))
    if jeito == "entortadas":
        c += [B((0, 8, 7.4), (5.6, 9, 8.6), k), B((11.2, 8, 7.4), (16, 9, 8.6), k)]
    elif jeito == "serrada":
        c += [B((0, 8, 7.4), (16, 9, 8.6), k),
              B((3, 0, 2), (12, 1.2, 3.2), k, {"east": "d4s_ferrugem", "west": "d4s_ferrugem"}, rot=_giro(22.5, 7.5, 2.6)),
              B((5, 0, 4.2), (14, 1.2, 5.4), k, {"east": "d4s_ferrugem", "west": "d4s_ferrugem"}, rot=_giro(-22.5, 9.5, 4.8))]
    else:
        c.append(B((0, 8, 7.4), (16, 9, 8.6), "d4s_ferrugem" if jeito == "ferrugem" else k))
    return c


def _porta_de_cela(g, jeito):
    """A PORTA DE CELA ARROMBADA (o desenho de hoje: a folha aberta na dobradiça da esquerda): ARRANCADA, a folha deitada no chão na
    frente do vão (passa-se por cima) e a ferrugem nas dobradiças partidas; ENTORTADA, as barras da folha dobradas; a FERRUGEM FORTE."""
    B = g.B
    k = "ferro_escuro"
    c = [B((0, 15, 7), (16, 16, 9), k), B((0, 0, 7), (1.2, 15, 9), "d4s_ferrugem" if jeito == "ferrugem" else k), B((14.8, 0, 7), (16, 15, 9), k)]
    if jeito == "arrancada":
        folha = [B((1, 0, 0), (2.2, 1.2, 13), k), B((13.6, 0, 0), (14.8, 1.2, 13), k), B((2.2, 0, 0), (13.6, 1.2, 1.2), k),
                 B((2.2, 0, 11.8), (13.6, 1.2, 13), k), B((2.2, 0, 6), (13.6, 1.2, 7), k)]
        for x in (4, 7, 10):
            folha.append(B((x, 0.1, 1.2), (x + 1.1, 1.1, 11.8), k))
        return c + _rodar(_mover(folha, 0, 0, -1.5), _giro(22.5, 8, 5)) + [B((1.2, 1, 7.6), (2, 2.4, 8.4), "d4s_ferrugem"),
                                                                             B((1.2, 12.6, 7.6), (2, 14, 8.4), "d4s_ferrugem")]
    folha = [B((0.2, 1, 0), (1.4, 2, 7), k), B((0.2, 13, 0), (1.4, 14, 7), k), B((0.2, 7, 0), (1.4, 8, 7), k)]
    for z in (0.3, 3, 5.6):
        if jeito == "entortada" and z == 3:
            folha += [B((0.2, 1, z), (1.4, 7.6, z + 1.1), "d4s_ferrugem", rot=_giro_x(-22.5, 1, z + 0.5)),
                      B((0.2, 7.4, z), (1.4, 14, z + 1.1), "d4s_ferrugem", rot=_giro_x(22.5, 14, z + 0.5))]
        else:
            folha.append(B((0.2, 1, z), (1.4, 14, z + 1.1), "d4s_ferrugem" if jeito == "ferrugem" and z == 0.3 else k))
    return c + folha


def _mesa_com_maquina(g, folha=True, pilha=False, capa=False):
    """A MÁQUINA DE ESCREVER do escrivão (EM 14: o 8º desenho da mesa de escritório, pela base 6): a mesa de hoje sem o monitor e, em
    cima, a máquina verde-escura (o corpo, o teclado inclinado, o rolo de borracha com os botões); a FOLHA no rolo (o papel em pé,
    inclinado para trás); a PILHA de folhas ao lado; a CAPA encardida por cima."""
    B = g.B
    c = [B((0, 11, 1), (16, 12, 15), "madeira_clara"), B((11, 0, 2), (15, 11, 14), "aco_cinza"),
         B((1, 0, 2), (2, 11, 14), "aco_cinza"), B((2, 3, 13), (11, 11, 14), "aco_cinza")]
    if capa:
        c += [B((3.6, 12, 3.6), (12.4, 16.6, 11), "d4s_capa_encardida"), B((3.2, 12, 3.2), (12.8, 13, 11.4), "d4s_capa_encardida")]
    else:
        k = "d4s_maquina_escrever"
        c += [B((4, 12, 6), (12, 15, 10.5), k), B((4.2, 12, 3), (11.8, 13.4, 6.4), k, {"up": "d4s_teclas"}, rot=_giro_x(22.5, 12, 6.4)),
              B((3.4, 15, 8.2), (12.6, 16.6, 9.8), "borracha"), B((2.6, 15.2, 8.4), (3.4, 16.4, 9.6), "cromado"),
              B((12.6, 15.2, 8.4), (13.4, 16.4, 9.6), "cromado"), B((4, 15, 6.5), (12, 15.6, 7.5), "cromado")]
        if folha:
            c.append(B((5, 15.8, 9.6), (11, 21, 9.9), "papel", rot=_giro_x(22.5, 15.8, 9.6)))
    if pilha:
        c.append(B((12.6, 12, 2), (15.6, 13.6, 6.4), "resma", {"up": "papel"}))
    return c


# ======================================================================================================== os bombeiros (§3.2)


def _conjunto_epr(g, x, visor="d4s_visor"):
    """UM CONJUNTO DE EPR no berço: o cilindro amarelo de composto, a válvula, o costado preto com as alças, a máscara pendurada na
    frente (o visor) e a mangueira do regulador."""
    B = g.B
    return [B((x, 2, 10), (x + 3.4, 12, 13.4), "d4s_cilindro_epr"), B((x + 1, 12, 11), (x + 2.4, 13.4, 12.4), "cromado"),
            B((x - 0.4, 1, 13.4), (x + 3.8, 14, 14.2), "plastico_preto"),
            B((x + 0.2, 8.6, 8.8), (x + 3.2, 12.6, 10), "borracha", {"north": visor}), B((x + 1.4, 3, 9.6), (x + 2, 8.6, 10), "borracha")]


def _conjunto_caido(g, x):
    """O CONJUNTO CAÍDO na frente do suporte: o cilindro deitado, o costado e a máscara ao lado, de visor para cima."""
    B = g.B
    return _rodar([B((x, 0, 1), (x + 3.4, 3.4, 10.5), "d4s_cilindro_epr"), B((x + 1, 1, 10.5), (x + 2.4, 2.4, 11.8), "cromado"),
                   B((x + 3.4, 0, 2), (x + 4.2, 3.6, 10.5), "plastico_preto")], _giro(22.5, x + 1.7, 6)) + \
        [B((x + 5, 0, 1), (x + 8, 1.4, 4), "borracha", {"up": "d4s_visor"})]


def _suporte_de_epr(g, ocupados=(True, True, True), caido=False, visor_trincado=False):
    """O SUPORTE DE EPR (EM 24): o painel vermelho na parede com os três berços, cada um com o seu conjunto; de 1 a 3 lugares vazios
    (o berço com a cinta à mostra); um conjunto caído na frente; o visor trincado."""
    B = g.B
    c = [B((0.5, 1.5, 14.6), (15.5, 14.5, 16), "aco_vermelho"), B((0.5, 0, 14.6), (2, 1.5, 16), "aco_vermelho"),
         B((14, 0, 14.6), (15.5, 1.5, 16), "aco_vermelho")]
    for k, x in enumerate((1.4, 6.3, 11.2)):
        c.append(B((x - 0.2, 2, 12.6), (x + 3.6, 2.8, 14.6), "ferro_escuro"))
        if ocupados[k]:
            c += _conjunto_epr(g, x, "d4s_visor_trincado" if visor_trincado and k == 1 else "d4s_visor")
        else:
            c.append(B((x + 0.6, 6, 14.2), (x + 2.8, 6.8, 14.6), "plastico_preto"))
    if caido:
        c += _conjunto_caido(g, 4)
    return c


def _cilindro_rolado(g):
    """O CILINDRO DE EPR SOLTO, rolado no chão longe do suporte (a variante 6: o lugar é qualquer célula livre)."""
    B = g.B
    return _rodar([B((6.3, 0, 2), (9.7, 3.4, 12.5), "d4s_cilindro_epr"), B((7.3, 1, 12.5), (8.7, 2.4, 14), "cromado")], _giro(22.5))


def variantes_do_suporte(g):
    """1 com um lugar vazio; 2 com dois; 3 um conjunto caído na frente; 4 o visor trincado; 5 vazio; 6 só o cilindro rolado no chão."""
    return [lambda: _suporte_de_epr(g, (True, True, False)), lambda: _suporte_de_epr(g, (True, False, False)),
            lambda: _suporte_de_epr(g, (True, False, True), caido=True), lambda: _suporte_de_epr(g, visor_trincado=True),
            lambda: _suporte_de_epr(g, (False, False, False)), lambda: _cilindro_rolado(g)]


def _abrigo(g, jeito="fechado", cor="aco_vermelho", vidro="d4s_abrigo_vidro"):
    """O ABRIGO DE MANGUEIRA (EM 34), no bloco de cima do piso, encostado na parede de trás: a caixa vermelha de 4 px de fundo (o lado
    de dentro escuro), a porta com o vidro (a mangueira enrolada no carretel atrás dele); o vidro QUEBRADO; ABERTO E VAZIO (a porta a 45
    graus na dobradiça da esquerda, o fundo e os lados de dentro); SEM A PORTA, a mangueira no carretel; a mangueira MEIO PARA FORA,
    pendurada do carretel até o pé da caixa; com o ACIONADOR do alarme ao lado; DESBOTADO."""
    B = g.B
    dentro = "d4s_abrigo_dentro"
    x0, x1 = 1, 11 if jeito == "acionador" else 15
    c = [B((x0, 1, 15.2), (x1, 15, 16), cor, {"north": dentro}), B((x0, 1, 12), (x0 + 0.8, 15, 15.2), cor, {"east": dentro}),
         B((x1 - 0.8, 1, 12), (x1, 15, 15.2), cor, {"west": dentro}), B((x0 + 0.8, 1, 12), (x1 - 0.8, 1.8, 15.2), cor, {"up": dentro}),
         B((x0 + 0.8, 14.2, 12), (x1 - 0.8, 15, 15.2), cor, {"down": dentro})]
    carretel = [B((x0 + 2.5, 3.5, 13.6), (x1 - 2.5, 12.5, 15.2), "d4s_mangueira_chao", {"north": "mangueira"}),
                B((x0 + 4.5, 6, 13.2), (x1 - 4.5, 10, 13.6), "ferro_escuro")]
    porta = [B((x0, 1, 11.4), (x1, 2, 12), cor), B((x0, 14, 11.4), (x1, 15, 12), cor), B((x0, 2, 11.4), (x0 + 1, 14, 12), cor),
             B((x1 - 1, 2, 11.4), (x1, 14, 12), cor), B((x0 + 1, 2, 11.6), (x1 - 1, 14, 11.8), cor, {"north": vidro, "south": vidro}),
             B((x1 - 2, 7, 11), (x1 - 1.4, 9, 11.4), "cromado")]
    if jeito in ("fechado", "quebrado", "acionador", "desbotado"):
        c += carretel + porta
        if jeito == "quebrado":
            c.append(B((x0 + 1, 1.8, 10.8), (x0 + 4, 2, 11.4), "cacos_de_janela"))
    elif jeito == "aberto":
        # a porta aberta mostra o vidro limpo (a mangueira não está atrás dele): o lado de dentro da caixa vazia aparece
        porta_limpa = porta[:4] + [B((x0 + 1, 2, 11.6), (x1 - 1, 14, 11.8), cor, {"north": "d4s_vidro_limpo", "south": "d4s_vidro_limpo"}),
                                   porta[5]]
        c += _rodar(porta_limpa, _giro_y(x0, 11.7, 45))
    elif jeito == "sem_porta":
        c += carretel + [B((x0, 1.6, 11.6), (x0 + 0.6, 3, 12), "ferro_escuro"), B((x0, 12, 11.6), (x0 + 0.6, 13.4, 12), "ferro_escuro")]
    elif jeito == "meio_fora":
        porta_limpa = porta[:4] + [B((x0 + 1, 2, 11.6), (x1 - 1, 14, 11.8), cor, {"north": "d4s_vidro_limpo", "south": "d4s_vidro_limpo"}),
                                   porta[5]]
        c += carretel + _rodar(porta_limpa, _giro_y(x0, 11.7, 45)) + [B((x0 + 5, 0, 12.2), (x0 + 7.5, 3.5, 13.6), "d4s_mangueira_chao"),
                                                                 B((x0 + 7, 0, 10.6), (x0 + 9.5, 1.2, 13.6), "d4s_mangueira_chao")]
    if jeito == "acionador":
        c += [B((12, 6, 14), (15.4, 10, 16), "aco_vermelho", {"north": "plastico_vermelho"}), B((12.8, 6.8, 13.6), (14.6, 9.2, 14), "vidro"),
              B((13.3, 7.4, 13.4), (14.1, 8.6, 13.6), "plastico_branco")]
    return c


def variantes_do_abrigo(g):
    """1 o vidro quebrado; 2 aberto e vazio; 3 sem a porta; 4 a mangueira meio para fora; 5 com o acionador; 6 desbotado."""
    return [lambda: _abrigo(g, "quebrado", vidro="d4s_abrigo_vidro_quebrado"), lambda: _abrigo(g, "aberto"),
            lambda: _abrigo(g, "sem_porta"), lambda: _abrigo(g, "meio_fora"), lambda: _abrigo(g, "acionador"),
            lambda: _abrigo(g, "desbotado", "d4s_abrigo_desbotado", "d4s_abrigo_vidro_desbotado")]


def _mangueira(g, forma="reta", lona="d4s_mangueira_chao"):
    """A MANGUEIRA ESTENDIDA (EM 29), a camada no chão (sem colisão), seca: a lona achatada de 2,6 px de largura que entra pelo sul (z
    16) e sai pelo norte (a RETA), pelo leste (a CURVA) ou faz o S; a PONTA com o esguicho de latão; o ENGATE de duas; MEIO ENROLADA (a
    ponta em rolo achatado); achatada e RASGADA; SUJA de terra. As formas pelo vizinho: a regra do mundo escolhe a forma e o rumo."""
    B = g.B
    a = 0.5
    sem = ("down",)
    if forma == "reta":
        return [B((6.7, 0, 0), (9.3, a, 16), lona, sem=sem)]
    if forma == "curva":
        return [B((6.7, 0, 10.5), (9.3, a, 16), lona, sem=sem), B((7.4, 0.01, 6.4), (10, a + 0.01, 11.6), lona, sem=sem, rot=_giro(45, 8.7, 9)),
                B((10.5, 0.02, 6.7), (16, a + 0.02, 9.3), lona, sem=sem)]
    if forma == "s":
        return [B((6.7, 0, 11), (9.3, a, 16), lona, sem=sem), B((7.6, 0.02, 4.5), (10.2, a + 0.02, 11.5), lona, sem=sem, rot=_giro(22.5, 8.9, 8)),
                B((6.7, 0, 0), (9.3, a, 5), lona, sem=sem)]
    if forma == "ponta":
        return [B((6.7, 0, 6), (9.3, a, 16), lona, sem=sem), B((7, 0, 4.6), (9, 2, 6), "latao"),
                B((7.3, 0.2, 1.4), (8.7, 1.8, 4.6), "ferro_escuro"), B((7.6, 0.5, 0.6), (8.4, 1.5, 1.4), "latao")]
    if forma == "engate":
        return [B((6.7, 0, 0), (9.3, a, 6.8), lona, sem=sem), B((6.7, 0, 9.2), (9.3, a, 16), lona, sem=sem),
                B((6.4, 0, 6.6), (9.6, 2.2, 9.4), "latao")]
    # meio enrolada: a reta do sul até o rolo achatado (as voltas de lona em octógono, a espiral da mesma lona por cima; as duas caixas
    # do octógono em alturas um pouco diferentes, para a de cima não brigar com a outra)
    return [B((6.7, 0, 12.4), (9.3, a, 16), lona, sem=sem), B((4, 0, 3), (12, 1.5, 13), lona, {"up": "d4s_rolo_de_lona"}, sem=sem),
            B((3, 0, 4), (13, 1.4, 12), lona, {"up": "d4s_rolo_de_lona"}, sem=sem)]


def variantes_da_mangueira(g):
    """1 a curva; 2 o S; 3 a ponta com o esguicho; 4 o engate; 5 meio enrolada; 6 a reta rasgada; 7 a reta suja; 8 a curva suja; 9 a
    ponta suja."""
    return [lambda: _mangueira(g, "curva"), lambda: _mangueira(g, "s"), lambda: _mangueira(g, "ponta"), lambda: _mangueira(g, "engate"),
            lambda: _mangueira(g, "enrolada"), lambda: _mangueira(g, "reta", "d4s_mangueira_rasgada"),
            lambda: _mangueira(g, "reta", "d4s_mangueira_suja"), lambda: _mangueira(g, "curva", "d4s_mangueira_suja"),
            lambda: _mangueira(g, "ponta", "d4s_mangueira_suja")]


# ======================================================================================================== a saúde (§3.4)


def _cadeira_de_pressao(g, vinil="d4s_vinil_petroleo", anel=True):
    """A CADEIRA DE AFERIR PRESSÃO (SA 1): a cadeira de vinil (o azul-petróleo ou o vinho) no pé de ferro, o braço da direita mais alto
    com o TÚNEL do manguito (o anel de plástico branco, o lado de dentro escuro) e, em cima dele, o painel com a tela APAGADA virada para
    quem senta; SEM O ANEL, só o furo do túnel no braço."""
    B = g.B
    c = [B((3, 5, 3), (12, 7.5, 13), vinil), B((3, 7.5, 12), (12, 17, 14.5), vinil), B((2, 7.5, 4), (3, 10, 13), "plastico_branco"),
         B((7, 0, 7), (9, 5, 9), "ferro_escuro"), B((4, 0, 7.6), (12, 0.8, 8.4), "ferro_escuro"), B((7.6, 0, 4), (8.4, 0.8, 12), "ferro_escuro"),
         B((12, 5, 3), (16, 9, 13), "plastico_branco"), B((12.4, 9, 9), (15.6, 15, 12.5), "plastico_branco"),
         B((12.6, 11, 8.8), (15.4, 14.4, 9), "plastico_branco", {"north": "tela"})]
    if anel:
        c += [B((12, 9, 2.5), (16, 10, 8), "plastico_branco", {"down": "d4s_gaveta_dentro"}),
              B((12, 12.6, 2.5), (16, 13.4, 8), "plastico_branco", {"down": "d4s_gaveta_dentro"}),
              B((12, 10, 2.5), (12.8, 12.6, 8), "plastico_branco", {"east": "d4s_gaveta_dentro"}),
              B((15.2, 10, 2.5), (16, 12.6, 8), "plastico_branco", {"west": "d4s_gaveta_dentro"}),
              B((12.8, 10, 7.6), (15.2, 12.6, 8), "d4s_gaveta_dentro")]
    else:
        c.append(B((12.6, 8.8, 4), (15.4, 9.05, 7), "d4s_gaveta_dentro"))
    return c


def variantes_da_cadeira_de_pressao(g):
    """1 a vinho; 2 a petróleo sem o anel; 3 a vinho sem o anel."""
    return [lambda: _cadeira_de_pressao(g, "d4s_vinil_vinho"), lambda: _cadeira_de_pressao(g, anel=False),
            lambda: _cadeira_de_pressao(g, "d4s_vinil_vinho", False)]


def _geladeira_de_vacinas(g, jeito="inteira"):
    """A GELADEIRA DE VACINAS (SA 2): o gabinete branco de 26 px, a porta de vidro com a moldura, as prateleiras de arame com os frascos
    vazios (as tampas de cor), o fundo de dentro claro e o painel apagado no alto; ENTREABERTA E VAZIA (a porta a 22,5 graus na dobradiça
    da direita, as prateleiras nuas, o lado de dentro). Vazia e seca."""
    B = g.B
    k = "d4s_branco_liso"
    dentro = "d4s_dentro_branco"
    c = [B((1, 0, 15), (15, 26, 16), k, {"north": dentro}), B((1, 0, 2), (2, 26, 15), k, {"east": dentro}),
         B((14, 0, 2), (15, 26, 15), k, {"west": dentro}), B((2, 0, 2), (14, 2.5, 15), k, {"up": dentro}),
         B((2, 23, 2), (14, 26, 15), k, {"down": dentro}), B((3, 23.6, 1.8), (13, 25.4, 2), "tela")]
    for y in (6.5, 11.5, 16.5):
        c.append(B((2, y, 3), (14, y + 0.4, 14.6), "grade"))
        if jeito == "inteira":
            c.append(B((2.5, y + 0.4, 6), (13.5, y + 3.6, 12), "d4s_frascos"))
    c.append(B((2, 2.5, 3), (14, 2.9, 14.6), "grade"))
    porta = [B((1, 0, 1.2), (15, 1, 2), k), B((1, 22, 1.2), (15, 23, 2), k), B((1, 1, 1.2), (2, 22, 2), k), B((14, 1, 1.2), (15, 22, 2), k),
             B((2, 1, 1.5), (14, 22, 1.7), "d4s_vidro_limpo"), B((2.4, 9, 0.6), (3, 15, 1.2), "cromado")]
    if jeito == "inteira":
        c += porta
    else:
        c += _rodar(porta, _giro_y(15, 1.6, -22.5))
    return c


def _expositor_giratorio(g, itens="d4s_oculos", caido=False):
    """O EXPOSITOR GIRATÓRIO, o "pinheirinho" (SA 5): o pé em cruz, a coluna cromada e os 4 andares de cartelas em volta (os óculos ou os
    pentes e as escovas, virados para fora), a plaquinha no alto; o meio vazio (a textura); TOMBADO, deitado na diagonal do chão, com os
    óculos espalhados. Parado."""
    B = g.B
    c = [B((7.6, 1, 7.6), (8.4, 23, 8.4), "cromado"), B((3, 0, 7.5), (13, 1, 8.5), "cromado"), B((7.5, 0, 3), (8.5, 1, 13), "cromado"),
         B((5.5, 22, 7.6), (10.5, 24, 8.4), "plastico_vermelho")]
    # o PINHEIRINHO: os 4 andares de cartelas, cada um mais estreito que o de baixo (o meio-lado de 4,6 a 2,6 px), com o vão entre eles
    # (a coluna aparece) e os braços de arame que seguram cada cartela
    for k, y in enumerate((4, 8.5, 13, 17.5)):
        h = 4.6 - 0.65 * k
        a, b = 8 - h, 8 + h
        c += [B((a + 0.6, y, a), (b - 0.6, y + 3.4, a + 0.4), "cromado", {"north": itens}),
              B((a + 0.6, y, b - 0.4), (b - 0.6, y + 3.4, b), "cromado", {"south": itens}),
              B((a, y, a + 0.6), (a + 0.4, y + 3.4, b - 0.6), "cromado", {"west": itens}),
              B((b - 0.4, y, a + 0.6), (b, y + 3.4, b - 0.6), "cromado", {"east": itens}),
              B((a + 0.4, y + 3.4, 7.7), (b - 0.4, y + 3.8, 8.3), "cromado"), B((7.7, y + 3.4, a + 0.4), (8.3, y + 3.8, b - 0.4), "cromado")]
    if not caido:
        return c
    # deitado: a coluna (o y) vira o z, apoiada nas cartelas (o raio de 4,6 px), na diagonal da célula (o giro de 45 graus); as faces
    # das cartelas acompanham (a de cima vira a do norte do pé)
    vira = {"north": "down", "south": "up", "up": "south", "down": "north", "east": "east", "west": "west"}
    deitado = []
    for k in c:
        a, b = k["de"], k["ate"]
        deitado.append({**k, "de": [a[0], a[2] - 3.0, a[1] - 4], "ate": [b[0], b[2] - 3.0, b[1] - 4], "rot": None,
                        "faces": {vira[f]: m for f, m in k["faces"].items()}, "sem": tuple(vira[f] for f in k["sem"])})
    return _rodar(deitado, _giro(45, 8, 8)) + [B((0, 0, 0), (16, 0.15, 16), "d4s_oculos_chao", sem=("down", "north", "south", "east", "west"))]


def variantes_do_expositor(g):
    """1 os pentes e as escovas; 2 os óculos meio vazio; 3 os pentes meio vazio; 4 tombado com os óculos no chão."""
    return [lambda: _expositor_giratorio(g, "d4s_pentes"), lambda: _expositor_giratorio(g, "d4s_oculos_poucos"),
            lambda: _expositor_giratorio(g, "d4s_pentes_poucos"), lambda: _expositor_giratorio(g, caido=True)]


def _corrimao(g, cano="cromado", faixa="plastico_bege", ponta="meio", jeito="inteiro"):
    """O CORRIMÃO DE PAREDE com o bate-maca (SA 9), na célula do chão, colado na parede de trás (sem colisão): a faixa larga de vinil
    (o bate-maca) e o corrimão em cima nos suportes; as vizinhas emendam (o MEIO), as PONTAS dobram para a parede; o RACHADO; a PONTA
    SOLTA caída (presa só no suporte da esquerda, a outra ponta descida); SÓ OS SUPORTES (os furos na parede)."""
    B = g.B
    x0 = 1.5 if ponta in ("esquerda", "sozinho") else 0
    x1 = 14.5 if ponta in ("direita", "sozinho") else 16
    suportes = [B((x, 12.6, 14.8), (x + 1, 13.6, 16), "cromado") for x in (2.5, 12.5)]
    if jeito == "suportes":
        return suportes + [B((x + 0.2, 10.6, 15.8), (x + 0.8, 11.2, 16), "ferro_escuro") for x in (2.5, 12.5)]
    corpo = [B((x0, 9.5, 15), (x1, 12.6, 16), faixa if jeito != "rachado" else "d4s_bege_hospital"),
             B((x0, 13.6, 14.2), (x1, 14.8, 15.4), cano)]
    if ponta in ("esquerda", "sozinho"):
        corpo.append(B((x0, 13.6, 15.4), (x0 + 1.2, 14.8, 16), cano))
    if ponta in ("direita", "sozinho"):
        corpo.append(B((x1 - 1.2, 13.6, 15.4), (x1, 14.8, 16), cano))
    if jeito == "solta":
        return suportes[:1] + [corpo[0]] + _rodar(corpo[1:], _giro_z(-22.5, 3, 14.2, 14.8))
    return suportes + corpo


def variantes_do_corrimao(g):
    """O estilo x 4 + a ponta (0 o cromado com a faixa bege, 1 o bege com a faixa azul; o meio, a esquerda, a direita, o sozinho); 8 o
    rachado; 9 a ponta solta caída; 10 só os suportes."""
    v = []
    for cano, faixa in (("cromado", "plastico_bege"), ("plastico_bege", "plastico_azul")):
        for ponta in ("meio", "esquerda", "direita", "sozinho"):
            v.append(lambda cano=cano, faixa=faixa, ponta=ponta: _corrimao(g, cano, faixa, ponta))
    v += [lambda: _corrimao(g, jeito="rachado"), lambda: _corrimao(g, jeito="solta"), lambda: _corrimao(g, jeito="suportes")]
    return v[1:]


PASTAS = ("d4s_pasta_azul", "d4s_pasta_vermelha", "d4s_pasta_amarela", "d4s_pasta_verde")


def _porta_prontuarios(g, jeito="cheio"):
    """O PORTA-PRONTUÁRIOS (SA 11), no bloco de cima do piso, preso na parede de trás: a grade de arame bege de 2 colunas por 4 andares, as
    pastas de cor em pé em cada nicho (a lombada para fora, a etiqueta do leito); MEIO VAZIO; VAZIO, só a grade; CAÍDO NO CHÃO com as
    pastas espalhadas (a variante do chão: o modelo é de y 0)."""
    B = g.B
    if jeito == "chao":
        return [B((2, 0, 2), (14, 1, 14), "plastico_bege", rot=_giro(22.5)),
                B((0, 0, 0), (16, 0.15, 16), "d4s_pastas_chao", sem=("down", "north", "south", "east", "west")),
                B((1, 1, 3), (5, 1.6, 8), PASTAS[0], rot=_giro(22.5, 3, 5.5)), B((10, 0, 10), (14, 0.6, 15), PASTAS[2])]
    c = [B((1.5, 0.5, 15.2), (14.5, 15.5, 16), "plastico_bege")]
    for y in (0.5, 4.2, 7.9, 11.6):
        c += [B((1.5, y, 12), (14.5, y + 0.5, 15.2), "plastico_bege"), B((1.5, y + 0.5, 12), (14.5, y + 1.6, 12.4), "grade")]
    c += [B((1.5, 0.5, 12), (2.1, 15.5, 15.2), "plastico_bege"), B((13.9, 0.5, 12), (14.5, 15.5, 15.2), "plastico_bege"),
          B((7.7, 0.5, 12), (8.3, 15.5, 15.2), "plastico_bege")]
    k = 0
    for y in (1, 4.7, 8.4, 12.1):
        for x0 in (2.4, 8.6):
            k += 1
            if jeito == "vazio" or jeito == "meio" and k % 3 != 1:
                continue
            c.append(B((x0, y, 12.6), (x0 + 5, y + 3.2, 14.8), PASTAS[k % 4]))
    return c


def variantes_do_porta_prontuarios(g):
    """1 meio vazio; 2 vazio, só a grade; 3 caído no chão com as pastas (a variante do chão)."""
    return [lambda: _porta_prontuarios(g, "meio"), lambda: _porta_prontuarios(g, "vazio"), lambda: _porta_prontuarios(g, "chao")]


def _carro_de_medicacao(g, jeito="fechado"):
    """O CARRO DE MEDICAÇÃO (SA 12): o corpo bege, a frente das GAVETINHAS de cor em grade (3 por 5), o tampo com a borda, o puxador de
    trás e os rodízios; com as gavetinhas PUXADAS (umas para fora, o fundo à mostra); VAZIO, sem as gavetinhas (os nichos escuros)."""
    B = g.B
    frente = "d4s_gavetinhas_vazias" if jeito == "vazio" else "d4s_gavetinhas"
    c = [B((2, 1.2, 3), (14, 14, 13), "d4s_bege_hospital", {"north": frente}), B((1.6, 14, 2.6), (14.4, 14.8, 13.4), "plastico_bege"),
         B((1.6, 14.8, 2.6), (14.4, 15.6, 3), "plastico_bege"), B((1.6, 14.8, 13), (14.4, 15.6, 13.4), "plastico_bege"),
         B((3, 10, 13), (13, 11, 14.6), "cromado")] + _rodinhas(g, ((2.2, 3.2), (12.4, 3.2), (2.2, 11.4), (12.4, 11.4)))
    if jeito == "puxadas":
        cores = ("plastico_azul", "plastico_amarelo", "plastico_vermelho", "plastico_verde")
        for k, (col, row, fora) in enumerate(((0, 1, 3), (2, 3, 2), (1, 4, 4), (0, 3, 2.5))):
            x0 = 2.6 + col * 3.9
            y0 = 12.4 - row * 2.4
            c += [B((x0, y0, 3 - fora), (x0 + 3.2, y0 + 1.6, 3), cores[k % 4], {"up": "d4s_gaveta_dentro"})]
    return c


def _respirador(g, jeito="inteiro"):
    """O RESPIRADOR, o ventilador mecânico (SA 17), APAGADO: o pé de rodízios, a coluna, a caixa branca com a tela apagada, o braço
    articulado e os TUBOS CORRUGADOS EM LAÇO pendurados dele até a saída da caixa; os TUBOS SOLTOS no chão (enrolados na frente); SEM O
    BRAÇO."""
    B = g.B
    c = [B((3, 1.2, 7.4), (13, 2, 8.6), "cromado"), B((7.4, 1.2, 3), (8.6, 2, 13), "cromado"), B((7.4, 2, 7.4), (8.6, 10, 8.6), "cromado"),
         B((3, 10, 5), (13, 18, 11), "plastico_branco"), B((4, 12, 4.6), (12, 17, 5), "plastico_branco", {"north": "tela"}),
         B((4, 10.4, 4.6), (7, 11.4, 5), "plastico_preto")] + _rodinhas(g, ((2.4, 7.3), (12.2, 7.3), (7.3, 2.4), (7.3, 12.2)))
    tubo = "d4s_traqueia"
    if jeito == "inteiro":
        c += [B((13, 15, 7.4), (14, 23, 8.6), "cromado"), B((9, 22, 7.4), (14, 23, 8.6), "cromado"),
              B((9, 15, 7.6), (10, 22, 8.4), tubo), B((10, 14, 7.6), (12, 15, 8.4), tubo), B((11.4, 14.5, 7.6), (12.4, 18, 8.4), tubo),
              B((5, 11.6, 4.2), (6.2, 13, 5), tubo), B((5.2, 6.5, 4.2), (6, 11.6, 5), tubo), B((5.2, 6, 3), (9.6, 6.8, 5), tubo),
              B((8.8, 6.8, 3), (9.6, 15, 3.8), tubo)]
    elif jeito == "soltos":
        c += [B((13, 15, 7.4), (14, 23, 8.6), "cromado"), B((9, 22, 7.4), (14, 23, 8.6), "cromado"),
              B((2, 0, 0.6), (13, 1.2, 1.8), tubo), B((2, 0, 0.6), (3.2, 1.2, 4.6), tubo, rot=_giro(22.5, 2.6, 2.6)),
              B((4, 0, 2.6), (14, 1.2, 3.8), tubo, rot=_giro(-22.5, 9, 3.2)), B((12.2, 0, 3.6), (13.4, 1.2, 4.8), tubo),
              B((5.2, 1.2, 4.2), (6, 10.4, 5), tubo), B((5.2, 0, 1.8), (6, 1.2, 5), tubo)]
    else:
        c += [B((13, 15, 7.4), (14, 16.4, 8.6), "ferro_escuro")]
    return c


def _carrinho_de_curativo(g, jeito="curativo"):
    """O CARRINHO DE CURATIVO (SA 20): o inox de 2 bandejas com a borda, os quatro pés e os rodízios; o DE CURATIVO (os potes de vidro
    com tampa, a cuba-rim, o pacote de gaze), o DE INSTRUMENTAL (as caixas de inox furadas: o do centro cirúrgico) e o VAZIO."""
    B = g.B
    inox = "d33_inox"
    c = []
    for x, z in ((2, 3), (13, 3), (2, 12), (13, 12)):
        c.append(B((x, 1.2, z), (x + 1, 14, z + 1), "cromado"))
    for y in (6, 13):
        c += [B((2, y, 3), (14, y + 0.6, 13), inox), B((2, y + 0.6, 3), (14, y + 1.2, 3.4), inox), B((2, y + 0.6, 12.6), (14, y + 1.2, 13), inox)]
    c += _rodinhas(g, ((1.8, 2.8), (12.8, 2.8), (1.8, 11.8), (12.8, 11.8)))
    if jeito == "curativo":
        c += [B((3, 13.6, 4), (5.4, 16.4, 6.4), "vidro", {"up": "d33_inox"}), B((6, 13.6, 4), (8.4, 15.8, 6.4), "vidro", {"up": "d33_inox"}),
              B((3, 13.6, 4), (5.4, 13.8, 6.4), "louca"), B((9.5, 13.6, 4), (13, 14.6, 7), inox, {"up": "d34_inox_dentro"}),
              B((4, 13.6, 8.5), (9, 14.4, 11.5), "papel"), B((3.5, 6.6, 5), (8, 9, 10), "papelao")]
    elif jeito == "instrumental":
        c += [B((3, 13.6, 4), (8.5, 16, 11), "d3d_aco_perfurado"), B((9, 13.6, 5), (13, 15.4, 10), "d3d_aco_perfurado"),
              B((4, 6.6, 4.5), (11, 9, 11), "d3d_aco_perfurado")]
    return c


FILMES = ("d4s_rx_torax", "d4s_rx_mao", "d4s_rx_joelho")


def _negatoscopio(g, filme=None, rachado=False, no_chao=False):
    """O NEGATOSCÓPIO (SA 21), APAGADO, no bloco de cima do piso, preso na parede de trás: a caixa clara com o acrílico leitoso e a
    moldura, os prendedores no alto; com o FILME com os OSSOS (o tórax, a mão, o joelho: a resposta 4 do dono) preso nos prendedores; o
    RACHADO; o FILME CAÍDO NO CHÃO (a variante do chão)."""
    B = g.B
    if no_chao:
        return [B((3, 0, 2), (13, 0.2, 14), "d4s_rx_torax", {"down": "d4s_rx_torax"}, rot=_giro(22.5))]
    c = [B((1, 2, 13.6), (15, 14.5, 16), "aco_branco", {"north": "d4s_negatoscopio_rachado" if rachado else "d4s_negatoscopio"}),
         B((1, 1.4, 13.4), (15, 2, 16), "aco_cinza"), B((3, 14.5, 13.4), (5, 15.4, 14), "cromado"), B((11, 14.5, 13.4), (13, 15.4, 14), "cromado")]
    if filme:
        c.append(B((2.4, 3, 13.4), (13.6, 14.6, 13.6), filme))
    return c


def variantes_do_negatoscopio(g):
    """1 o tórax; 2 a mão; 3 o joelho; 4 rachado com o tórax; 5 o filme caído no chão (a variante do chão)."""
    return [lambda: _negatoscopio(g, FILMES[0]), lambda: _negatoscopio(g, FILMES[1]), lambda: _negatoscopio(g, FILMES[2]),
            lambda: _negatoscopio(g, FILMES[0], True), lambda: _negatoscopio(g, no_chao=True)]


def _raio_x_cabeceira(g, jeito="completo"):
    """O APARELHO DE RAIO-X (SA 22), a CABECEIRA (o bloco de trás): a mesa creme no pedestal, a COLUNA DO TUBO na beira do leste (até 30
    px) com o braço por cima da mesa e o CABEÇOTE com o colimador; o CABEÇOTE PENDURADO (caído do braço, preso pelos cabos, torto acima
    da mesa); a COLUNA TOMBADA SOBRE A MESA (o toco no chão, a coluna deitada em cima do tampo); SÓ A MESA (a coluna arrancada, a chapa
    da base e os parafusos no chão)."""
    B = g.B
    cr = "d4s_creme_rx"
    c = [B((2, 11, 0), (14, 12.5, 16), cr), B((5, 0, 4), (11, 11, 14), cr), B((4, 0, 3), (12, 1, 15), "ferro_escuro"),
         B((2, 10, 0), (14, 11, 1), "aco_cinza")]
    if jeito == "completo":
        c += [B((14, 0, 6), (16, 30, 9), cr), B((6, 26, 6.5), (14, 28, 8.5), cr), B((5, 20, 4.5), (11, 26, 10.5), cr, {"north": "aco_cinza"}),
              B((6.5, 17.5, 6), (9.5, 20, 9), "aco_cinza")]
    elif jeito == "pendurado":
        c += [B((14, 0, 6), (16, 30, 9), cr), B((6, 26, 6.5), (14, 28, 8.5), cr), B((7.4, 19, 7.2), (7.8, 26, 7.6), "borracha"),
              B((9.6, 18, 7.4), (10, 26, 7.8), "borracha")]
        c += _rodar([B((5, 13, 4.5), (11, 19, 10.5), cr, {"north": "aco_cinza"}), B((6.5, 12.6, 6), (9.5, 13, 9), "aco_cinza")],
                    _giro_x(-22.5, 19, 7.5))
    elif jeito == "tombada":
        c += [B((13.5, 0, 5.5), (16, 5, 9.5), cr, {"up": "ferro_escuro"}),
              B((2, 12.5, 6), (16, 14.5, 9), cr, rot=_giro(-22.5, 9, 7.5)), B((3, 12.5, 9.5), (9, 16.5, 14.5), cr, {"north": "aco_cinza"})]
    else:
        c += [B((13, 0, 5), (16, 0.6, 10), "ferro_escuro", {"up": "aco_cinza"}), B((13.6, 0.6, 5.6), (14.4, 1.4, 6.4), "cromado"),
              B((14.8, 0.6, 8.4), (15.6, 1.4, 9.2), "cromado"), B((10, 0, 0.5), (11, 0.8, 1.5), "cromado"), B((11.5, 0, 2.5), (12.3, 0.8, 3.3), "cromado")]
    return c


def _raio_x_pes(g, jeito="completo"):
    """O APARELHO DE RAIO-X, os PÉS (o bloco da frente): o resto da mesa no pedestal (a gaveta do chassi na beira); na TOMBADA, a ponta
    da coluna deitada sobre o tampo."""
    B = g.B
    cr = "d4s_creme_rx"
    c = [B((2, 11, 0), (14, 12.5, 16), cr), B((5, 0, 2), (11, 11, 12), cr), B((4, 0, 1), (12, 1, 13), "ferro_escuro"),
         B((3, 9.5, 4), (13, 11, 10), "aco_cinza"), B((2, 10, 15), (14, 11, 16), "aco_cinza")]
    if jeito == "tombada":
        c.append(B((4, 12.5, 10), (9, 14.5, 16), cr, rot=_giro(-22.5, 6.5, 13)))
    return c


def _raio_x(g, jeito="completo"):
    return {"cabeceira": lambda: _raio_x_cabeceira(g, jeito), "pes": lambda: _raio_x_pes(g, jeito)}


def _cadeira_de_coleta(g, pranchas=1, solta=False):
    """A CADEIRA DE COLETA (SA 25): a poltrona de vinil azul-petróleo nos pés cromados, o encosto alto, os braços; a PRANCHA do braço (a
    de apoiar o braço para a coleta, acolchoada, avançando para a frente) na direita ou nas duas; a PRANCHA SOLTA, caída no chão."""
    B = g.B
    v = "d4s_vinil_petroleo"
    c = [B((3, 5, 3), (13, 7.5, 13), v), B((3, 7.5, 12), (13, 18, 14.5), v), B((4, 18, 12.6), (12, 20, 14), v),
         B((1.5, 7.5, 4), (3, 9, 13), v), B((13, 7.5, 4), (14.5, 9, 13), v)]
    for x, z in ((3, 3), (12, 3), (3, 12), (12, 12)):
        c.append(B((x, 0, z), (x + 1, 5, z + 1), "cromado"))
    for x in (1.8, 13.2):
        c.append(B((x, 5, 11), (x + 1, 7.5, 12), "cromado"))
    lados = ((13, 16),) if pranchas == 1 else ((13, 16), (0, 3))
    if not solta:
        for x0, x1 in lados:
            c += [B((x0, 9, 0), (x1, 10.4, 9), v), B((x0 + 1, 8, 5), (x1 - 1, 9, 6), "cromado")]
    else:
        c.append(B((4, 0, 0.5), (13, 1.4, 3.5), v, rot=_giro(22.5, 8.5, 2)))
    return c


def _carro_de_anestesia(g, jeito="inteiro"):
    """O CARRO DE ANESTESIA, a estação (SA 27), APAGADO: o carrinho bege com as gavetas e a bancada, a torre com os vaporizadores de cor e
    os fluxômetros, o FOLE de sanfona dentro do cilindro de vidro na frente da esquerda, o monitor apagado no alto (até 27 px); o FOLE
    MURCHO (a sanfona amassada no pé do cilindro); SEM O MONITOR (só o suporte)."""
    B = g.B
    k = "d4s_bege_hospital"
    c = [B((1, 1.2, 3), (15, 13, 15), k), B((0.6, 13, 2.6), (15.4, 14, 15.4), "plastico_bege"), B((2, 14, 9), (14, 22, 15), k),
         B((3, 15, 8.6), (6, 21, 9), "aco_cinza", {"north": "vidro"}), B((12, 15, 7), (14, 19, 9), "plastico_amarelo"),
         B((12, 19.2, 7), (14, 21.6, 9), "plastico_vermelho"), B((10, 14, 3), (14.4, 14.6, 7.4), "cromado"),
         B((10.2, 14.6, 3.2), (14.2, 22, 7.2), "vidro")] + _rodinhas(g, ((1.4, 3.4), (13.2, 3.4), (1.4, 13.2), (13.2, 13.2)))
    for y in (3, 6.5, 10):
        c += [B((2, y, 2.6), (14, y + 3, 3), k), B((6.5, y + 1.2, 2.2), (9.5, y + 1.8, 2.6), "cromado")]
    if jeito == "murcho":
        c.append(B((10.8, 14.6, 3.8), (13.6, 16.4, 6.6), "d4s_fole_murcho"))
    else:
        c.append(B((10.8, 14.6, 3.8), (13.6, 21, 6.6), "d4s_fole"))
    if jeito != "sem_monitor":
        c += [B((7.4, 22, 11.4), (8.6, 23, 12.6), "cromado"), B((3, 23, 10.4), (13, 27, 12), "plastico_preto", {"north": "tela"})]
    else:
        c.append(B((7.4, 22, 11.4), (8.6, 23.4, 12.6), "cromado"))
    return c


def _lavabo(g, ponta="sozinho", torneira=True, inox="d33_inox"):
    """O LAVABO CIRÚRGICO (SA 28), seco: a cuba comprida de inox colada na parede de trás (o lado de dentro), a saia até o chão, a torneira
    alta de pescoço de ganso com a alavanca de cotovelo (uma por bloco); 2 ou 3 EMENDADOS (a esquerda, o meio, a direita); a TORNEIRA
    ARRANCADA (só o toco do cano); AMASSADO."""
    B = g.B
    dentro = "d34_inox_dentro"
    x0 = 1 if ponta in ("sozinho", "esquerda") else 0
    x1 = 15 if ponta in ("sozinho", "direita") else 16
    c = [B((x0, 9, 6), (x1, 10, 16), inox, {"up": dentro}), B((x0, 10, 6), (x1, 14, 7), inox, {"south": dentro}),
         B((x0, 10, 15), (x1, 14, 16), inox, {"north": dentro}), B((x0, 0, 14.8), (x1, 9, 15.6), inox),
         B((x0, 1, 6.2), (x1, 9, 7), inox)]
    if ponta in ("sozinho", "esquerda"):
        c.append(B((x0, 10, 7), (x0 + 1, 14, 15), inox, {"east": dentro}))
    if ponta in ("sozinho", "direita"):
        c.append(B((x1 - 1, 10, 7), (x1, 14, 15), inox, {"west": dentro}))
    c.append(B((7.5, 10, 10), (8.5, 10.2, 11), "ferro_escuro"))
    if torneira:
        c += [B((7.4, 14, 14.4), (8.6, 20, 15.6), "cromado"), B((7.4, 19, 9), (8.6, 20, 14.4), "cromado"),
              B((7.5, 16.5, 9), (8.5, 19, 10), "cromado"), B((8.6, 15.5, 14.6), (12.5, 16.3, 15.4), "cromado")]
    else:
        c += [B((7.4, 14, 14.4), (8.6, 15.4, 15.6), "cromado", {"up": "ferro_escuro"})]
    return c


def variantes_do_lavabo(g):
    """1 a esquerda; 2 o meio; 3 a direita; 4 sozinho sem a torneira; 5 amassado."""
    return [lambda: _lavabo(g, "esquerda"), lambda: _lavabo(g, "meio"), lambda: _lavabo(g, "direita"), lambda: _lavabo(g, torneira=False),
            lambda: _lavabo(g, inox="d34_inox_amassado")]


def _lavadora(g, jeito="fechada"):
    """A LAVADORA INDUSTRIAL de escotilha (SA 29), seca: o gabinete de inox de 22 px, o painel de botões no alto, a frente com a BOCA
    redonda (a frente em 4 peças em volta do vão e o TAMBOR furado recuado dentro: o lado de dentro) e a ESCOTILHA de vidro no aro;
    FECHADA; a PORTA ABERTA (na dobradiça da esquerda, 22,5 graus); o VIDRO ESTILHAÇADO; a PORTA CAÍDA NO CHÃO na frente."""
    B = g.B
    inox = "d33_inox"
    c = [B((0.5, 0, 9), (15.5, 22, 16), inox), B((0.5, 0, 5), (2.5, 22, 9), inox), B((13.5, 0, 5), (15.5, 22, 9), inox),
         B((2.5, 0, 5), (13.5, 3.5, 9), inox), B((2.5, 14.5, 5), (13.5, 22, 9), inox, {"north": "painel_de_botoes"}),
         B((2.5, 3.5, 8.6), (13.5, 14.5, 9), "d4s_tambor_lavadora"), B((2.5, 3.5, 5), (2.8, 14.5, 8.6), "d4s_tambor_lavadora"),
         B((13.2, 3.5, 5), (13.5, 14.5, 8.6), "d4s_tambor_lavadora"), B((2.8, 3.5, 5), (13.2, 3.8, 8.6), "d4s_tambor_lavadora"),
         B((2.8, 14.2, 5), (13.2, 14.5, 8.6), "d4s_tambor_lavadora"),
         B((1, 0, 4.4), (2.4, 0.8, 5.6), "borracha"), B((13.6, 0, 4.4), (15, 0.8, 5.6), "borracha")]
    porta = [B((2.5, 3.5, 4.2), (13.5, 14.5, 5), "d33_inox", {"north": "d4s_escotilha", "south": "d4s_escotilha"},
               sem=("up", "down", "east", "west"))]
    if jeito == "fechada":
        c += porta
    elif jeito == "estilhacada":
        c.append({**porta[0], "faces": {"north": "d4s_escotilha_quebrada", "south": "d4s_escotilha_quebrada"}})
        c.append(B((3, 0, 1), (12, 0.15, 4.4), "cacos_de_janela", sem=("down", "north", "south", "east", "west")))
    elif jeito == "aberta":
        c += _rodar(porta, _giro_y(2.5, 4.6, 22.5)) + [B((1.8, 7, 4.2), (2.5, 11, 5), "ferro_escuro")]
    else:
        c += [B((3, 0, 0), (14, 0.8, 4.8), "d33_inox", {"up": "d4s_escotilha"}, rot=_giro(22.5, 8.5, 2.4)),
              B((1.8, 7, 4.4), (2.5, 8, 5), "ferro_escuro")]
    return c


GAVETAS_FRIAS = ((1, 10), (10.5, 19.5), (20, 29))


def _camara_fria(g, abertas=(), sacos=None, caida=False, lencol=False):
    """A CÂMARA FRIA DE GAVETAS do necrotério (SA 30): o gabinete de inox de 30 px, encostado (z 4 a 16), com as três portas (o puxador
    de alavanca e as dobradiças da direita); a gaveta ABERTA: a porta a 45 graus na dobradiça, o vão escuro de dentro e a BANDEJA puxada
    para a FRENTE (avança na célula da frente: Mobilia.avancaNaFrente) com os roletes; nela, o SACO PRETO fechado ou ABERTO COM O
    ESQUELETO (a resposta 3 do dono), ou o LENÇOL dobrado; uma PORTA CAÍDA encostada no pé do gabinete."""
    B = g.B
    inox = "d33_inox"
    sacos = sacos or {}
    c = [B((0, 0, 15), (16, 30, 16), inox), B((0, 0, 4), (1, 30, 15), inox), B((15, 0, 4), (16, 30, 15), inox), B((1, 29.4, 4), (15, 30, 15), inox)]
    for k, (y0, y1) in enumerate(GAVETAS_FRIAS):
        c.append(B((1, y0 - 1 if k == 0 else y0 - 0.5, 4), (15, y0, 15), inox))
        if k in abertas:
            c += [B((1, y0, 14.6), (15, y1, 15), "d4s_gaveta_dentro"), B((1, y0, 4.2), (1.3, y1, 14.6), "d4s_gaveta_dentro"),
                  B((14.7, y0, 4.2), (15, y1, 14.6), "d4s_gaveta_dentro")]
            porta = [B((1.4, y0 + 0.3, 3.4), (14.6, y1 - 0.3, 4), inox), B((2.4, y0 + 2, 2.6), (3.2, y1 - 2, 3.4), "cromado")]
            c += _rodar(porta, _giro_y(14.6, 3.7, -45))
            c += [B((2, y0 + 0.6, -12), (14, y0 + 1.4, 14.6), inox), B((2, y0 + 0.2, -12), (2.6, y0 + 0.6, 14), "cromado"),
                  B((13.4, y0 + 0.2, -12), (14, y0 + 0.6, 14), "cromado"), B((2, y0 + 1.4, -12), (14, y0 + 2.2, -11.4), inox)]
            conteudo = sacos.get(k)
            if conteudo == "fechado":
                c.append(B((3.5, y0 + 1.4, -10), (12.5, y0 + 4.4, 12), "d4s_saco_mortuario"))
            elif conteudo == "aberto":
                yb = y0 + 1.4
                c += [B((3, yb, -10.5), (13, yb + 0.6, 12.5), "d4s_saco_aberto"), B((3, yb, -10.5), (4, yb + 2.4, 12.5), "d4s_saco_aberto"),
                      B((12, yb, -10.5), (13, yb + 2.4, 12.5), "d4s_saco_aberto"),
                      B((6.5, yb + 0.6, 7.5), (9.5, yb + 3.4, 11), "d4s_osso"), B((7.6, yb + 0.6, -6), (8.4, yb + 1.4, 7.5), "d4s_osso")]
                for z in (1, 2.6, 4.2, 5.8):
                    c.append(B((5.4, yb + 0.6, z), (10.6, yb + 1.6, z + 0.7), "d4s_osso"))
                c += [B((5.6, yb + 0.6, -2.5), (10.4, yb + 1.8, -0.5), "d4s_osso"), B((6, yb + 0.6, -10), (7, yb + 1.2, -3), "d4s_osso"),
                      B((9, yb + 0.6, -10), (10, yb + 1.2, -3), "d4s_osso")]
            elif conteudo == "lencol":
                c.append(B((5, y0 + 1.4, 4), (11, y0 + 2.6, 10), "d3d_lencol"))
        else:
            c += [B((1.4, y0 + 0.3, 3.4), (14.6, y1 - 0.3, 4), inox), B((2.4, y0 + 2, 2.6), (3.2, y1 - 2, 3.4), "cromado"),
                  B((2.2, (y0 + y1) / 2 - 0.4, 2.6), (6, (y0 + y1) / 2 + 0.4, 3), "cromado"),
                  B((14.6, y0 + 1, 3.6), (15, y0 + 2.4, 4), "ferro_escuro"), B((14.6, y1 - 2.4, 3.6), (15, y1 - 1, 4), "ferro_escuro")]
    if caida:
        c += [B((1.4, 0, 0.2), (14.6, 8.4, 0.8), inox, rot=_giro_x(22.5, 0, 0.8))]
    return c


def variantes_da_camara_fria(g):
    """1 a de baixo aberta, a bandeja vazia puxada; 2 a do meio aberta com o saco preto fechado; 3 as duas abertas e vazias; 4 a porta de
    baixo caída (as gavetas fechadas, a de baixo sem a porta); 5 a de baixo aberta com o lençol dobrado; 6 a de cima aberta com o saco
    aberto e o esqueleto. As abertas (1, 2, 3, 5 e 6) avançam na célula da frente."""
    return [lambda: _camara_fria(g, (0,)), lambda: _camara_fria(g, (1,), {1: "fechado"}), lambda: _camara_fria(g, (0, 1)),
            lambda: _camara_fria_sem_porta(g), lambda: _camara_fria(g, (0,), {0: "lencol"}),
            lambda: _camara_fria(g, (2,), {2: "aberto"})]


def _camara_fria_sem_porta(g):
    """A câmara com a PORTA DE BAIXO CAÍDA, encostada no pé do gabinete (o vão escuro de dentro, a bandeja fechada lá dentro)."""
    B = g.B
    c = _camara_fria(g, caida=True)
    y0, y1 = GAVETAS_FRIAS[0]
    sem = [k for k in c if not (k["de"][1] >= y0 + 0.2 and k["ate"][1] <= y1 and k["de"][2] >= 2.5 and k["ate"][2] <= 4.01)]
    return sem + [B((1, y0, 14.6), (15, y1, 15), "d4s_gaveta_dentro"), B((2, y0 + 0.6, 6), (14, y0 + 1.4, 14.6), "d33_inox")]


def _balanca(g, haste=True, cursores_caidos=False):
    """A BALANÇA ANTROPOMÉTRICA, a balança alta de cursores (SA 34): a plataforma de borracha preta, a coluna branca, o TRAVESSÃO
    graduado com os dois cursores e a HASTE DE ALTURA cromada até 30 px com o esquadro; SEM A HASTE; os CURSORES CAÍDOS na plataforma."""
    B = g.B
    # (13/11/2026, a foto da vitrine: o travessão centrado na coluna fazia uma cruz; agora ele sai do CABEÇOTE só para o oeste, como o
    # da balança de verdade, com o fiel na ponta)
    c = [B((3, 0, 3), (13, 2, 13), "aco_branco", {"up": "d4s_tapete_borracha"}), B((7, 2, 12), (9, 22, 13.6), "aco_branco"),
         B((6.4, 18, 11.2), (9.6, 21, 13.6), "aco_branco"),
         B((1.5, 18.6, 11.6), (6.4, 20, 12.2), "d4s_travessao", {"north": "d4s_travessao"}), B((1, 17.8, 11.3), (2, 20.8, 12.4), "aco_branco")]
    if haste:
        c += [B((7.5, 22, 12.4), (8.5, 30, 13.2), "cromado"), B((7.6, 29, 8), (8.4, 29.6, 12.4), "cromado")]
    if cursores_caidos:
        c += [B((4, 2, 4), (6, 3.2, 5.6), "cromado", rot=_giro(22.5, 5, 4.8)), B((9, 2, 6), (10.4, 3, 7.4), "cromado")]
    else:
        c += [B((3, 18.2, 11.2), (4.4, 20.4, 12.6), "cromado"), B((5, 18.4, 11.3), (5.8, 20.2, 12.5), "cromado")]
    return c


def _dentista_cabeceira(g, vinil="d4s_vinil_verde_agua", refletor="inteiro"):
    """A CADEIRA DE DENTISTA (SA 35), a CABECEIRA (o bloco de trás): o encosto de vinil reclinado (o giro de 22,5 graus) e o apoio de
    cabeça, a base, a CUSPIDEIRA de louça na esquerda e o POSTE do REFLETOR atrás da direita (até 28 px) com o braço por cima da cabeça
    e o refletor apagado; o REFLETOR PENDURADO (caído do braço, torto, preso pela junta); SEM O REFLETOR (o braço partido)."""
    B = g.B
    c = [B((4, 6, 0), (12, 9, 6), vinil), B((5, 0, 0), (11, 6, 5), "aco_branco"),
         B((4, 8, 5), (12, 10.5, 15), vinil, rot=_giro_x(-22.5, 9, 5)), B((5.5, 10, 13.5), (10.5, 12.5, 16), vinil, rot=_giro_x(-22.5, 9, 5)),
         B((0.5, 0, 6), (2.5, 10, 8), "aco_branco"), B((0, 10, 5), (3.5, 12, 9), "louca", {"up": "d34_inox_dentro"}),
         B((13, 0, 13), (14.6, 26, 14.6), "aco_branco"), B((12, 0, 12), (15.6, 1, 15.6), "aco_branco")]
    if refletor == "inteiro":
        c += [B((7, 25, 13), (14.6, 26.4, 14.6), "aco_branco"), B((6.2, 21.5, 11), (10.8, 25, 14), "aco_branco", {"down": "d4s_refletor"},
                                                                     rot=_giro_x(22.5, 25, 12.5))]
    elif refletor == "pendurado":
        c += [B((7, 25, 13), (14.6, 26.4, 14.6), "aco_branco"), B((7.6, 19, 13.2), (8.4, 25, 14), "aco_branco"),
              B((5.8, 14.5, 11.5), (10.2, 19, 15), "aco_branco", {"north": "d4s_refletor"}, rot=_giro_z(22.5, 8, 19, 13.5))]
    else:
        c.append(B((11, 25, 13), (14.6, 26.4, 14.6), "aco_branco", {"west": "ferro_escuro"}))
    return c


def _dentista_pes(g, vinil="d4s_vinil_verde_agua"):
    """A CADEIRA DE DENTISTA, os PÉS (o bloco da frente): o assento, o apoio das pernas descendo para a frente, a base e o EQUIPO (a mesinha
    das peças de mão no braço da direita)."""
    B = g.B
    return [B((4, 6, 9), (12, 9, 16), vinil), B((4.5, 3, 1), (11.5, 6, 9.5), vinil, rot=_giro_x(22.5, 6, 9)), B((5, 0, 8), (11, 6, 16), "aco_branco"),
            B((4, 0, 6), (12, 1, 16), "aco_branco"), B((12.4, 9, 10), (13.4, 13, 11), "aco_branco"), B((12, 13, 4), (16, 14, 11), "aco_branco"),
            B((12.6, 14, 5), (13.2, 14.6, 9.5), "plastico_preto"), B((13.8, 14, 5), (14.4, 14.6, 9.5), "plastico_preto"),
            B((15, 14, 5), (15.6, 14.6, 9.5), "cromado")]


def _dentista(g, vinil="d4s_vinil_verde_agua", refletor="inteiro"):
    return {"cabeceira": lambda: _dentista_cabeceira(g, vinil, refletor), "pes": lambda: _dentista_pes(g, vinil)}


def _lixeira(g, corpo="plastico_branco", tampa="plastico_branco", aberta=False):
    """A LIXEIRA DE PEDAL (SA 31): o corpo, a tampa e o pedal na frente; a BRANCA, a de INOX, a branca de TAMPA VERMELHA (o infectante); a
    ABERTA COM O SACO (a tampa erguida na dobradiça de trás, a boca com o saco dobrado por fora: o lado de dentro)."""
    B = g.B
    c = [B((4, 0, 4), (12, 10, 12), corpo), B((6, 0, 2.6), (10, 1, 4), "plastico_preto"), B((7, 1, 3.4), (9, 2.4, 4), "plastico_preto")]
    if aberta:
        c = [B((4, 0, 4), (12, 9.4, 12), corpo, {"up": "saco"}), B((3.8, 8.4, 3.8), (12.2, 10, 12.2), "saco", sem=("up", "down")),
             B((6, 0, 2.6), (10, 1, 4), "plastico_preto"), B((7, 1, 3.4), (9, 2.4, 4), "plastico_preto"),
             B((3.8, 10, 4), (12.2, 10.8, 12.2), tampa, rot=_giro_x(-45, 10, 12.2))]
        return c
    return c + [B((3.8, 10, 3.8), (12.2, 11, 12.2), tampa), B((6, 10.6, 11.6), (10, 11.2, 12.4), "plastico_preto")]


def variantes_da_lixeira(g):
    """1 a de inox; 2 a branca de tampa vermelha; 3 a branca aberta com o saco; 4 a de inox aberta com o saco."""
    return [lambda: _lixeira(g, "d33_inox", "d33_inox"), lambda: _lixeira(g, tampa="plastico_vermelho"), lambda: _lixeira(g, aberta=True),
            lambda: _lixeira(g, "d33_inox", "d33_inox", True)]


# ======================================================================================================== as de hoje


def _cadeira_dobrada(g, x0=5.0):
    """A CADEIRA DE RODAS DOBRADA (SA 10, a variante da de hoje), de pé, encostada na parede de trás: as duas rodas grandes juntas, o
    assento dobrado para cima entre elas, as manoplas e os pedais recolhidos."""
    B = g.B
    w = 6.0
    rodas = []
    for xr in (x0, x0 + w - 1):
        # a roda grande de aro: o pneu em anel (o vão no meio), o aro cromado de mão por dentro e os raios em cruz até o cubo
        rodas += [B((xr, 0, 3), (xr + 1, 1.2, 14), "borracha"), B((xr, 9.8, 3), (xr + 1, 11, 14), "borracha"),
                  B((xr, 1.2, 3), (xr + 1, 9.8, 4.2), "borracha"), B((xr, 1.2, 12.8), (xr + 1, 9.8, 14), "borracha"),
                  B((xr + 0.2, 5.2, 4.2), (xr + 0.8, 5.8, 12.8), "cromado"), B((xr + 0.2, 1.2, 8.2), (xr + 0.8, 9.8, 8.8), "cromado"),
                  B((xr + 0.1, 4.6, 7.6), (xr + 0.9, 6.4, 9.4), "ferro_escuro")]
    return rodas + [
            B((x0 + 1, 2, 8), (x0 + w - 1, 12, 9), "tecido_cinza"), B((x0 + 1, 7, 13), (x0 + w - 1, 15, 14), "tecido_cinza"),
            B((x0 + 1.2, 1.5, 13.8), (x0 + 1.8, 16, 14.4), "cromado"), B((x0 + w - 1.8, 1.5, 13.8), (x0 + w - 1.2, 16, 14.4), "cromado"),
            B((x0 + 1, 15, 14.4), (x0 + 1.9, 15.8, 16), "plastico_preto"), B((x0 + w - 1.9, 15, 14.4), (x0 + w - 1, 15.8, 16), "plastico_preto"),
            B((x0 + 1.2, 0, 1.6), (x0 + w - 1.2, 0.8, 3.2), "cromado"), B((x0 + 1.4, 0.8, 2.2), (x0 + 2, 5, 2.8), "cromado"),
            B((x0 + w - 2, 0.8, 2.2), (x0 + w - 1.4, 5, 2.8), "cromado")]


def _de_lado(caixas, x0):
    """A peça CAÍDA DE LADO (o giro de 90 graus em z, que o modelo não tem: a conta à mão): a largura (o x a partir de x0) vira a altura e
    a altura vira o x (o alto para o oeste); as faces acompanham. A cadeira de rodas dobrada caída."""
    vira = {"east": "up", "west": "down", "up": "west", "down": "east", "north": "north", "south": "south"}
    novas = []
    for c in caixas:
        a, b = c["de"], c["ate"]
        novas.append({**c, "de": [16 - b[1], a[0] - x0, a[2]], "ate": [16 - a[1], b[0] - x0, b[2]], "rot": None,
                      "faces": {vira[f]: m for f, m in c["faces"].items()}, "sem": tuple(vira[f] for f in c["sem"])})
    return novas


def _uti_cabeceira(g, grade_baixa=False):
    """O LEITO DE UTI (SA 16), a CABECEIRA da cama hospitalar de hoje: o encosto ERGUIDO (a parte da cabeça do colchão girada de 45 graus
    na dobradiça), as GRADES dos lados (a da esquerda BAIXADA, numa variante), a cabeceira de sempre."""
    B = g.B
    c = [B((1, 0, 14), (15, 13, 15.5), "aco_branco"), B((1, 5, 0), (15, 7, 14), "aco_branco"), B((1.5, 7, 0), (14.5, 10, 4), "colchao"),
         B((1.5, 0, 12), (2.5, 5, 13), "cromado"), B((13.5, 0, 12), (14.5, 5, 13), "cromado"),
         B((1.5, 7, 4), (14.5, 10, 13.5), "colchao", rot=_giro_x(-45, 7, 4)), B((3, 10, 9), (13, 11.5, 12.5), "plastico_branco", rot=_giro_x(-45, 7, 4)),
         B((2, 6.5, 3.4), (14, 7.2, 4.6), "cromado")]
    for x0, baixa in ((0.4, grade_baixa), (14.6, False)):
        y = 6 if baixa else 10
        c += [B((x0, y, 2), (x0 + 1, y + 4, 11), "plastico_bege"), B((x0 + 0.2, 7, 4), (x0 + 0.8, y, 5), "cromado"),
              B((x0 + 0.2, 7, 9), (x0 + 0.8, y, 10), "cromado")]
    return c


def _uti_pes(g, grade_baixa=False):
    """O LEITO DE UTI, os PÉS: os pés de hoje com as grades dos lados (a da esquerda baixada, numa variante)."""
    B = g.B
    c = [B((1, 0, 0.5), (15, 11, 2), "aco_branco"), B((1, 5, 2), (15, 7, 16), "aco_branco"), B((1.5, 7, 2), (14.5, 10, 16), "colchao"),
         B((1.5, 0, 2), (2.5, 5, 3), "cromado"), B((13.5, 0, 2), (14.5, 5, 3), "cromado")]
    for x0, baixa in ((0.4, grade_baixa), (14.6, False)):
        y = 6 if baixa else 10
        c += [B((x0, y, 5), (x0 + 1, y + 4, 15), "plastico_bege"), B((x0 + 0.2, 7, 7), (x0 + 0.8, y, 8), "cromado"),
              B((x0 + 0.2, 7, 12), (x0 + 0.8, y, 13), "cromado")]
    return c


def _soro_com_bombas(g, bombas=2):
    """O SUPORTE DE SORO DO LEITO DE UTI (SA 16, a variante do de hoje): o pé, a haste e o gancho de hoje com 2 ou 3 BOMBAS DE INFUSÃO
    presas na haste (a braçadeira encostada nela)."""
    B = g.B
    c = [B((4, 0, 7.5), (12, 1, 8.5), "cromado"), B((7.5, 0, 4), (8.5, 1, 12), "cromado"), B((7.5, 1, 7.5), (8.5, 16, 8.5), "cromado"),
         B((5, 15, 7.5), (11, 15.5, 8.5), "cromado"), B((9, 12.5, 7), (11, 14.8, 8), "plastico_branco")]
    for k in range(bombas):
        y = 9 - k * 3.4
        c += [B((8.5, y, 5.5), (12.5, y + 3, 10.5), "plastico_branco", {"north": "d4s_bomba"}), B((8.5, y + 1, 7.4), (8.8, y + 2, 8.6), "ferro_escuro")]
    return c


def _carrinho_com_desfibrilador(g, caido=False):
    """O CARRINHO DE EMERGÊNCIA DO LEITO DE UTI (SA 16, a variante do de hoje): o carrinho vermelho de gavetas com o DESFIBRILADOR em cima (a
    tela apagada na frente, as duas pás pretas nos encaixes dos lados, o cabo enrolado) ou CAÍDO no chão na frente dele. Com o desfibrilador
    em cima, o carrinho é o baixo (o tampo a 12 px: o conjunto não passa de 16 px, e o de parede de cima continua cabendo)."""
    B = g.B
    if caido:
        c = [B((2, 1, 3), (14, 13, 13), "aco_vermelho"), B((1.5, 13, 2.5), (14.5, 14, 13.5), "cromado"), B((14, 11, 5), (15, 12, 11), "cromado")]
        gav = ((1, 4), (4, 7), (7, 10), (10, 13))
    else:
        c = [B((2, 1, 3), (14, 11.2, 13), "aco_vermelho"), B((1.5, 11.2, 2.5), (14.5, 12, 13.5), "cromado"), B((14, 9.5, 5), (15, 10.5, 11), "cromado")]
        gav = ((1, 3.6), (3.6, 6.2), (6.2, 8.8), (8.8, 11.2))
    for y0, y1 in gav:
        c += [B((2.5, y0 + 0.3, 2.6), (13.5, y1 - 0.3, 3), "aco_vermelho"), B((6, (y0 + y1) / 2, 2.2), (10, (y0 + y1) / 2 + 0.6, 2.6), "cromado")]
    for x, z in ((2.5, 3.5), (12, 3.5), (2.5, 11), (12, 11)):
        c.append(B((x, 0, z), (x + 1.5, 1, z + 1.5), "borracha"))
    if caido:
        # caído no chão na frente do carrinho, de costas, e uma pá solta pelo cabo
        c += _rodar([B((3.5, 0, -1.5), (12.5, 2.2, 4.5), "plastico_laranja", {"up": "d4s_desfibrilador"})], _giro(22.5, 8, 1.5)) +             [B((11.5, 0, 0), (14, 1.1, 3.4), "plastico_preto"), B((12.4, 0, 3.4), (13, 0.5, 6), "borracha")]
    else:
        c += [B((4, 12, 5), (12, 16, 11), "plastico_laranja", {"north": "d4s_desfibrilador"}),
              B((2.6, 12, 6), (4, 15.4, 9.5), "plastico_preto"), B((12, 12, 6), (13.4, 15.4, 9.5), "plastico_preto"),
              B((5, 15.2, 11), (11, 16, 11.8), "plastico_preto")]
    return c


# ======================================================================================================== o registro


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {
        "armario_de_provas": lambda: _armario_de_provas(g),
        "espelho_falso": lambda: _espelho(g),
        "regua_de_altura": lambda: _regua(g),
        "tripe_de_camera": lambda: _tripe(g),
        "maquina_de_costura": lambda: _maquina_de_costura(g),
        "bandeja_da_cela": lambda: _bandeja_da_cela(g),
        "suporte_de_epr": lambda: _suporte_de_epr(g),
        "abrigo_de_mangueira": lambda: _abrigo(g),
        "mangueira_estendida": lambda: _mangueira(g),
        "cadeira_de_pressao": lambda: _cadeira_de_pressao(g),
        "geladeira_de_vacinas": lambda: _geladeira_de_vacinas(g),
        "expositor_giratorio": lambda: _expositor_giratorio(g),
        "corrimao_de_parede": lambda: _corrimao(g),
        "porta_prontuarios": lambda: _porta_prontuarios(g),
        "carro_de_medicacao": lambda: _carro_de_medicacao(g),
        "respirador": lambda: _respirador(g),
        "carrinho_de_curativo": lambda: _carrinho_de_curativo(g),
        "negatoscopio": lambda: _negatoscopio(g),
        "aparelho_de_raio_x": lambda: _raio_x_cabeceira(g),
        "cadeira_de_coleta": lambda: _cadeira_de_coleta(g),
        "carro_de_anestesia": lambda: _carro_de_anestesia(g),
        "lavabo_cirurgico": lambda: _lavabo(g),
        "lavadora_industrial": lambda: _lavadora(g),
        "camara_fria_de_gavetas": lambda: _camara_fria(g),
        "balanca_antropometrica": lambda: _balanca(g),
        "cadeira_de_dentista": lambda: _dentista_cabeceira(g),
        "lixeira_de_pedal": lambda: _lixeira(g),
    }
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 4S no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje na grade e na porta da cela, na mesa de escritório, na cadeira de rodas, na cama hospitalar, no suporte de soro e
    no carrinho de emergência)."""
    return {
        "armario_de_provas": variantes_do_armario_de_provas(g),
        "espelho_falso": variantes_do_espelho(g),
        "regua_de_altura": [lambda: _regua(g, True)],
        "tripe_de_camera": variantes_do_tripe(g),
        "maquina_de_costura": variantes_da_maquina(g),
        "bandeja_da_cela": variantes_da_bandeja(g),
        "suporte_de_epr": variantes_do_suporte(g),
        "abrigo_de_mangueira": variantes_do_abrigo(g),
        "mangueira_estendida": variantes_da_mangueira(g),
        "cadeira_de_pressao": variantes_da_cadeira_de_pressao(g),
        "geladeira_de_vacinas": [lambda: _geladeira_de_vacinas(g, "entreaberta")],
        "expositor_giratorio": variantes_do_expositor(g),
        "corrimao_de_parede": variantes_do_corrimao(g),
        "porta_prontuarios": variantes_do_porta_prontuarios(g),
        "carro_de_medicacao": [lambda: _carro_de_medicacao(g, "puxadas"), lambda: _carro_de_medicacao(g, "vazio")],
        "respirador": [lambda: _respirador(g, "soltos"), lambda: _respirador(g, "sem_braco")],
        "carrinho_de_curativo": [lambda: _carrinho_de_curativo(g, "instrumental"), lambda: _carrinho_de_curativo(g, "vazio")],
        "negatoscopio": variantes_do_negatoscopio(g),
        "aparelho_de_raio_x": [_raio_x(g, "pendurado"), _raio_x(g, "tombada"), _raio_x(g, "so_a_mesa")],
        "cadeira_de_coleta": [lambda: _cadeira_de_coleta(g, 2), lambda: _cadeira_de_coleta(g, solta=True)],
        "carro_de_anestesia": [lambda: _carro_de_anestesia(g, "murcho"), lambda: _carro_de_anestesia(g, "sem_monitor")],
        "lavabo_cirurgico": variantes_do_lavabo(g),
        "lavadora_industrial": [lambda: _lavadora(g, "aberta"), lambda: _lavadora(g, "estilhacada"), lambda: _lavadora(g, "caida")],
        "camara_fria_de_gavetas": variantes_da_camara_fria(g),
        "balanca_antropometrica": [lambda: _balanca(g, haste=False), lambda: _balanca(g, cursores_caidos=True)],
        "cadeira_de_dentista": [_dentista(g, "d4s_vinil_azul"), _dentista(g, refletor="pendurado"),
                                _dentista(g, "d4s_vinil_azul", "sem"), _dentista(g, "d4s_vinil_verde_rasgado"),
                                _dentista(g, "d4s_vinil_azul_rasgado")],
        "lixeira_de_pedal": variantes_da_lixeira(g),
        # as de hoje: a grade e a porta da cela arrombadas, a máquina de escrever (o 8º ao 11º desenho da mesa), a cadeira de rodas
        # dobrada, o leito de UTI (a cama erguida com as grades), as bombas no soro e o desfibrilador no carrinho
        "grade_de_cela": [lambda j=j: _grade(g, j) for j in ("entortadas", "serrada", "ferrugem")],
        "porta_de_cela": [lambda j=j: _porta_de_cela(g, j) for j in ("arrancada", "entortada", "ferrugem")],
        "mesa_de_escritorio": list(g.VARIANTES["mesa_de_escritorio"]) + [lambda: _mesa_com_maquina(g), lambda: _mesa_com_maquina(g, False, True),
                                                                         lambda: _mesa_com_maquina(g, capa=True),
                                                                         lambda: _mesa_com_maquina(g, True, True)],
        "cadeira_de_rodas": [lambda: _cadeira_dobrada(g), lambda: _cadeira_dobrada(g, 1.5) + _cadeira_dobrada(g, 8.5),
                             lambda: _de_lado(_cadeira_dobrada(g), 5)],
        "cama_hospitalar": [{"cabeceira": lambda: _uti_cabeceira(g), "pes": lambda: _uti_pes(g)},
                            {"cabeceira": lambda: _uti_cabeceira(g, True), "pes": lambda: _uti_pes(g, True)}],
        "suporte_de_soro": [lambda: _soro_com_bombas(g, 2), lambda: _soro_com_bombas(g, 3)],
        "carrinho_de_emergencia": [lambda: _carrinho_com_desfibrilador(g), lambda: _carrinho_com_desfibrilador(g, True)],
    }


def duplos(g):
    """Os de dois blocos da família: o aparelho de raio-x (a cabeceira com a coluna do tubo; os pés, o resto da mesa) e a cadeira de
    dentista (a cabeceira com o encosto, a cuspideira e o refletor; os pés, o assento e o equipo)."""
    return {"aparelho_de_raio_x": {"cabeceira": lambda: _raio_x_cabeceira(g), "pes": lambda: _raio_x_pes(g), "tira": None},
            "cadeira_de_dentista": {"cabeceira": lambda: _dentista_cabeceira(g), "pes": lambda: _dentista_pes(g), "tira": None}}
