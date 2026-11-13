# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FRENTE 4A (a onda 4, 06 e 10/11/2026; a lista: docs/design/estudos/decoracao3/lista.md, 3.3, 3.5, 3.6 e 3.8):
os móveis novos da 4A, o aeroporto por dentro, a base, a indústria por dentro e a lixeira seletiva (o caldeirão basculante, a plataforma
de manutenção, o console de radar; a passarela rolante, a máquina de embalar malas, o guarda-volumes, a torre de perfumes, o expositor de
revistas, a cabine da imigração, o macaco de avião, o medidor de bagagem, a mochila; o reator com agitador, a ensacadeira, o banco de
baterias, o banco do vestiário, os miúdos dos silos; a lixeira de coleta seletiva), que o lab/gera_decoracao.py junta ao MOVEIS dele
(moveis); as variantes desenhadas (variantes: as dos novos e as de hoje que a 4A acrescenta: o armário de aço do soldado, a caixa de
papelão despachada, o baú de madeira crua, o armário de veneziana do vestiário) e as texturas (materiais, o prefixo "d34_"). Só a 4A mexe
aqui.

As convenções são as do gerador: a frente no norte (z = 0), o encostado com as costas em z = 16, as medidas em px. As regras do dono:
letras, números, símbolos e cores livres, sem marca de verdade (as revistas sem título, os sacos sem nome, as portinhas do guarda-volumes
com o número); NADA ACESO (a tela do radar apagada); nada se mexe; NADA FLUTUANDO (o que se prende encosta de verdade no que o segura: a
lixeira de inox na parede de trás, z = 16; o macaco dobrado encostado nela); A PEÇA ABERTA TEM O LADO DE DENTRO (o caldeirão, a boca do
reator, as portinhas arrombadas, o armário aberto, a mochila aberta, a caneca: as faces de dentro desenhadas). Os giros só de 0, 22,5 e
45 graus (o GiroDosModelosTest): no eixo x, o ângulo negativo leva o alto para a FRENTE (o escorregador da 3D); no eixo y, a porta presa à
esquerda abre com +45 e a presa à direita com -45; no eixo z, o positivo levanta o lado do leste.

Os DESENHOS COMPARTILHADOS (a lista §4): o SACO EMPEDRADO da 3D (decoracao3_3d.saco_empedrado) nos miúdos dos silos; a MOCHILA de campanha
da 2B (lab/mochila.py: o desenho e a lona) na cargueira; o armário de veneziana de hoje (o do quartel) no vestiário, nas cores dele.
"""

import decoracao3_3d
import decoracao3_dentro
import mochila

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a ordem é a do bloco da 4A no Mobilia
IDS = {
    "caldeirao_basculante": ("Caldeirão basculante", "Tilting kettle", False, "pickaxe"),
    "plataforma_de_manutencao": ("Plataforma de manutenção", "Maintenance platform", False, "pickaxe"),
    "console_de_radar": ("Console de radar", "Radar console", True, "pickaxe"),
    "esteira_rolante_plana": ("Passarela rolante", "Moving walkway", False, "pickaxe"),
    "maquina_de_embalar_malas": ("Máquina de embalar malas", "Baggage wrapping machine", False, "pickaxe"),
    "guarda_volumes": ("Guarda-volumes", "Luggage lockers", False, "pickaxe"),
    "torre_de_perfumes": ("Torre de perfumes", "Perfume display tower", False, "pickaxe"),
    "expositor_de_revistas": ("Expositor de revistas", "Magazine rack", False, "pickaxe"),
    "cabine_de_imigracao": ("Cabine da imigração", "Passport control booth", False, "pickaxe"),
    "macaco_de_aviao": ("Macaco de avião", "Aircraft jack", False, "pickaxe"),
    "medidor_de_bagagem": ("Medidor de bagagem", "Baggage sizer", True, "pickaxe"),
    "mochila": ("Mochila", "Backpack", False, "axe"),
    "reator_de_agitacao": ("Reator com agitador", "Stirred reactor vessel", False, "pickaxe"),
    "ensacadeira": ("Ensacadeira", "Bagging machine", False, "pickaxe"),
    "banco_de_baterias": ("Banco de baterias", "Battery bank", False, "pickaxe"),
    "banco_de_vestiario": ("Banco do vestiário", "Locker room bench", False, "axe"),
    "miudos_dos_silos": ("Sacos empedrados e canecas", "Hardened cement bags and elevator buckets", False, "pickaxe"),
    "lixeira_de_coleta_seletiva": ("Lixeira de coleta seletiva", "Recycling bin", True, "pickaxe"),
}

CORES_DO_GUARDA_VOLUMES = (("cinza", (134, 138, 142)), ("laranja", (210, 110, 42)), ("azul", (46, 92, 160)))
CORES_DO_MEDIDOR = (("azul", (42, 82, 150)), ("vermelho", (170, 46, 40)), ("amarelo", (214, 176, 40)), ("cinza", (130, 134, 138)))
CORES_DA_MOCHILA = (("preta", (40, 40, 44)), ("azul", (44, 76, 150)), ("vermelha", (168, 44, 42)), ("verde", (52, 118, 70)),
                    ("cargueira", (86, 96, 78)), ("cargueira_azul", (40, 54, 80)))
CORES_DA_SELETIVA = ("d34_seletiva_azul", "d34_seletiva_vermelha", "d34_seletiva_verde", "d34_seletiva_amarela")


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

    def grade_piso(nome, gasto):
        """O PISO DE GRADE da plataforma: as barras claras de 3 em 3, os vãos escuros (o metal, sem furo de verdade)."""
        r = rng(nome, gasto)
        m = t.base((54, 56, 58), r, 6)
        for i in range(0, N, 3):
            m[i, :, :3] = np.clip(m[i, :, :3] + 60, 0, 255)
            m[:, i, :3] = np.clip(m[:, i, :3] + 60, 0, 255)
        if gasto:
            t.manchas(m, r, 5, (112, 62, 34), (1.5, 3), 0.6)
        return t.fim(m)

    def tela_radar(trincada):
        """A TELA DO RADAR, APAGADA (nada aceso): o vidro verde-escuro com os anéis e a cruz um pouco mais claros e o reflexo fosco no
        alto, a MOLDURA REDONDA de metal claro e os cantos do gabinete (o julgamento de 12/11/2026: com a moldura escura, a tela apagada
        sumia no gabinete e o console não mostrava a tela redonda); a trincada com as rachaduras claras."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((14, 22, 18), r, 3)
            for y in range(N):
                for x in range(N):
                    d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
                    if abs(d - 2.6) < 0.5 or abs(d - 5.0) < 0.5:
                        m[y, x, :3] = (38, 58, 46)
                    if 6.3 < d <= 7.6:
                        m[y, x, :3] = (128, 134, 130)
                    elif d > 7.6:
                        m[y, x, :3] = (52, 58, 55)
            m[7:9, 2:14, :3] = np.maximum(m[7:9, 2:14, :3], (30, 46, 36))
            m[2:14, 7:9, :3] = np.maximum(m[2:14, 7:9, :3], (30, 46, 36))
            for y, x in ((3, 5), (3, 6), (4, 4), (4, 5), (5, 3)):
                m[y, x, :3] = (66, 84, 74)
            if trincada or gasto:
                t.rachaduras(m, r, 3 if trincada else 1, (150, 156, 152))
            return t.fim(m)
        return gerar

    def mesa_do_radar(nome, gasto):
        """A MESA DO CONSOLE DE RADAR, APAGADA (o julgamento de 12/11/2026: o painel de botões de hoje, com os dois mostradores brancos,
        deixava a mesa com cara de fogão e roubava o olho da tela): o metal escuro, o trackball no meio da frente com as teclas miúdas dos
        lados, a fileira de botões foscos e a de chaves de alavanca; nada aceso, sem letra. A face de cima da mesa usa as linhas 2 a 9 (a
        UV dela, z de 2 a 10: a linha 2 é a beira da frente)."""
        r = rng(nome, gasto)
        m = t.base((66, 74, 70), r, 5)
        m[2, :, :3] *= 0.72
        m[9, :, :3] *= 0.8
        for x in list(range(2, 6)) + list(range(10, 14)):
            m[3:5, x, :3] = (44, 48, 48) if x % 2 else (84, 88, 86)
        m[3:5, 7:9, :3] = (30, 32, 34)
        m[3, 7, :3] = (70, 74, 76)
        cores = ((120, 50, 44), (60, 90, 60), (150, 130, 60), (60, 70, 100), (96, 98, 100))
        for x in range(2, 14, 2):
            cor = cores[int(r.integers(len(cores)))]
            if gasto and r.random() < 0.35:
                cor = (24, 24, 24)
            m[6, x:x + 1, :3] = cor
        for x in range(2, 14, 2):
            m[8, x, :3] = (34, 36, 36)
            m[7, x, :3] = (150, 152, 148)
        if gasto:
            t.manchas(m, r, 4, (112, 62, 34), (1, 2.5), 0.6)
            t.poeira(m, r, 0.1)
        return t.fim(m)

    def fios(nome, gasto):
        """O FEIXE DE FIOS arrancado: os fios de cor, de pé, lado a lado."""
        r = rng(nome, gasto)
        m = t.base((30, 30, 32), r, 4)
        cores = ((170, 40, 36), (210, 180, 50), (50, 90, 170), (60, 140, 70), (24, 24, 26), (200, 200, 196))
        for x in range(N):
            if x % 3 != 2:
                m[:, x, :3] = cores[(x * 7 // 3) % len(cores)]
        sujo(m, r, gasto)
        return t.fim(m)

    def piso_da_passarela(nome, gasto):
        """O PISO DA PASSARELA ROLANTE: as placas de alumínio com os sulcos ao longo do caminho (de 2 em 2), a junta das placas."""
        r = rng(nome, gasto)
        m = t.base((168, 170, 168), r, 6)
        for x in range(0, N, 2):
            m[:, x, :3] *= 0.62
        for y in (0, 8):
            m[y, :, :3] *= 0.7
        sujo(m, r, gasto, (90, 84, 70))
        return t.fim(m)

    def pente(nome, gasto):
        """O PENTE da ponta da passarela: o amarelo com os dentes escuros que entram nos sulcos."""
        r = rng(nome, gasto)
        m = t.base((206, 166, 40), r, 8)
        for x in range(0, N, 2):
            m[9:, x, :3] = (44, 42, 40)
        sujo(m, r, gasto)
        return t.fim(m)

    def filme(rasgado):
        """O FILME VERDE de embalar (o plástico esticado, opaco: o brilho em diagonal); o rasgado em tiras (o vão vazado)."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((74, 150, 104), r, 8)
            for k in range(-N, N, 5):
                for i in range(N):
                    x = i + k
                    if 0 <= x < N:
                        m[i, x, :3] = np.clip(m[i, x, :3] + 48, 0, 255)
            if rasgado:
                for x in range(N):
                    if x % 4 in (1, 2):
                        m[int(r.integers(5, 15)):, x, 3] = 0
            if gasto:
                t.poeira(m, r, 0.12)
            return t.fim(m)
        return gerar

    def porta_do_guarda_volumes(cor):
        """A PORTINHA do guarda-volumes: o metal pintado, as frestas no alto, a plaqueta branca com o número, a fechadura."""
        metal = t.metal(cor)

        def gerar(nome, gasto):
            m = metal(nome, gasto)
            escuro = np.clip(np.array(cor, float) * 0.38, 0, 255)
            for y in (2, 4):
                m[y, 3:13, :3] = escuro
            m[7:11, 3:10, :3] = (228, 226, 216)
            m[8:10, 4, :3] = (40, 40, 40)
            m[7, 6:9, :3] = (40, 40, 40)
            m[8:10, 8, :3] = (40, 40, 40)
            m[11:13, 12, :3] = (28, 28, 28)
            m[:, 0, :3] *= 0.7
            m[:, 15, :3] *= 0.7
            m[0, :, :3] *= 0.7
            m[15, :, :3] *= 0.7
            return t.fim(m)
        return gerar

    def perfumes(poucos):
        """A VITRINE DOS PERFUMES: o espelho e o vidro claro de fundo, as três prateleiras, os frascos de cor com a tampa; a saqueada com
        um ou outro frasco que ficou."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((206, 214, 216), r, 6)
            cores = ((214, 120, 160), (220, 170, 70), (90, 140, 210), (150, 100, 170), (200, 190, 120), (234, 234, 238), (120, 190, 160))
            for y0 in (1, 6, 11):
                m[y0 + 4, :, :3] = (120, 124, 128)
                for x0 in range(1, 15, 3):
                    if poucos and r.random() < 0.8:
                        continue
                    m[y0 + 1:y0 + 4, x0:x0 + 2, :3] = cores[int(r.integers(len(cores)))]
                    m[y0, x0, :3] = (60, 60, 64)
            sujo(m, r, gasto)
            return t.fim(m)
        return gerar

    def frascos_cacos(nome, gasto):
        """OS FRASCOS QUEBRADOS no chão (vazado: só os cacos de cor)."""
        r = rng(nome, gasto)
        m = np.zeros((N, N, 4), float)
        cores = ((214, 120, 160), (220, 170, 70), (90, 140, 210), (150, 100, 170), (226, 230, 232))
        for _ in range(30):
            y, x = int(r.integers(N)), int(r.integers(N))
            c = cores[int(r.integers(len(cores)))]
            m[y, x, :3] = c
            m[y, x, 3] = 255
            if x + 1 < N and r.random() < 0.4:
                m[y, x + 1, :3] = c
                m[y, x + 1, 3] = 255
        return t.fim(m)

    def revistas(poucas):
        """AS REVISTAS no expositor (sem título: a faixa clara no alto, o bloco da foto); as poucas, a grade vazia aparecendo."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((64, 66, 70), r, 6)
            cores = ((200, 60, 60), (60, 110, 190), (230, 200, 60), (70, 160, 90), (210, 120, 170), (236, 236, 232), (238, 140, 52))
            for y0 in (1, 9):
                for x0 in range(1, 15, 5):
                    if poucas and r.random() < 0.65:
                        continue
                    c = np.array(cores[int(r.integers(len(cores)))], float)
                    m[y0:y0 + 6, x0:x0 + 4, :3] = c
                    m[y0 + 2:y0 + 5, x0 + 1:x0 + 3, :3] = np.clip(c * 0.55 + 90, 0, 255)
                    m[y0, x0:x0 + 4, :3] = np.clip(c * 0.8 + 50, 0, 255)
            sujo(m, r, gasto)
            return t.fim(m)
        return gerar

    def la(nome, gasto):
        """A LÃ DE ROCHA amarela do isolamento (a camisa arrancada): as fibras fofas."""
        r = rng(nome, gasto)
        m = t.base((212, 184, 82), r, 30)
        for _ in range(10):
            y, x = int(r.integers(N)), int(r.integers(N - 3))
            m[y, x:x + 3, :3] *= 0.78
        sujo(m, r, gasto)
        return t.fim(m)

    def camisa_rasgada(nome, gasto):
        """A CAMISA DE ALUMÍNIO meio arrancada: a chapa com as manchas da lã amarela aparecendo e os rasgos escuros."""
        r = rng(nome, gasto)
        m = t.base((196, 198, 196), r, 8)
        t.manchas(m, r, 4, (212, 184, 82), (2, 4), 0.9)
        t.rachaduras(m, r, 3, (60, 60, 58))
        sujo(m, r, gasto)
        return t.fim(m)

    def saco_de_po(po):
        """O SACO DE PAPEL da ensacadeira (sem nome: as faixas de cor lisas), com o pó do produto por cima."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((186, 160, 116), r, 10)
            m[3:5, :, :3] = (60, 96, 150)
            m[11, :, :3] = (60, 96, 150)
            t.manchas(m, r, 4, po, (1.5, 3.5), 0.55)
            sujo(m, r, gasto)
            return t.fim(m)
        return gerar

    def po(cor):
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base(cor, r, 18)
            for _ in range(12):
                m[int(r.integers(N)), int(r.integers(N)), :3] = np.clip(np.array(cor, float) + 40, 0, 255)
            sujo(m, r, gasto)
            return t.fim(m)
        return gerar

    def bateria(suja):
        """A FRENTE DO ELEMENTO da bateria estacionária: o plástico escuro, a etiqueta lisa clara com a linha do nível; a suja com o
        sulfato branco escorrido."""
        def gerar(nome, gasto):
            r = rng(nome, gasto)
            m = t.base((52, 54, 60), r, 6)
            m[3:9, 2:14, :3] = (176, 178, 182)
            m[6, 3:13, :3] = (190, 60, 50)
            m[:, 0, :3] *= 0.6
            m[:, 15, :3] *= 0.6
            if suja or gasto:
                t.manchas(m, r, 5, (226, 226, 214), (1, 2.5), 0.7)
            return t.fim(m)
        return gerar

    def topo_da_bateria(nome, gasto):
        """O TOPO DO ELEMENTO: os dois bornes (o vermelho e o preto) e a tampa de respiro."""
        r = rng(nome, gasto)
        m = t.base((44, 46, 50), r, 6)
        m[6:10, 2:5, :3] = (176, 42, 36)
        m[6:10, 11:14, :3] = (20, 20, 22)
        m[7:9, 7:9, :3] = (110, 112, 116)
        sujo(m, r, gasto, (220, 220, 210))
        return t.fim(m)

    def etiqueta(nome, gasto):
        """A ETIQUETA lisa da caixa despachada: as linhas do endereço (riscos) e o código de barras."""
        r = rng(nome, gasto)
        m = t.base((234, 232, 224), r, 4)
        for y in (2, 4, 6):
            m[y, 2:int(r.integers(9, 14)), :3] = (110, 110, 112)
        for x in range(2, 14):
            if (x * 5) % 3 != 1:
                m[9:14, x, :3] = (30, 30, 30)
        sujo(m, r, gasto)
        return t.fim(m)

    def fundo_do_medidor(nome, gasto):
        """A PLACA DO MEDIDOR: o fundo claro com a mala desenhada e as medidas (os números valem)."""
        r = rng(nome, gasto)
        m = t.base((206, 206, 200), r, 4)
        m[4:13, 4, :3] = m[4:13, 11, :3] = (40, 40, 44)
        m[4, 4:12, :3] = m[12, 4:12, :3] = (40, 40, 44)
        m[2:4, 6, :3] = m[2:4, 9, :3] = (40, 40, 44)
        m[2, 6:10, :3] = (40, 40, 44)
        m[14, 2:14:2, :3] = (40, 40, 44)
        sujo(m, r, gasto)
        return t.fim(m)

    def da_mochila(base_cor, isolante=False):
        """A LONA DA MOCHILA (o desenho da 2B, lab/mochila.py: os bolsos, as costuras, o furo) na cor dela; o isolante da cargueira."""
        def gerar(nome, gasto):
            feitas = {}
            mochila.texturas(lambda arr, n: feitas.__setitem__(n, arr), t.rng, nome if not isolante else "d34_lona_do_isolante", base_cor)
            m = (feitas["isolante"] if isolante else feitas[nome]).copy()
            sujo(m, rng(nome, gasto), gasto)
            return t.fim(m)
        return gerar

    tex = {
        "d34_inox_dentro": liso((112, 114, 116)),
        "d34_amarela": t.metal((212, 168, 38)),
        "d34_amarela_desbotada": t.metal((196, 176, 112)),
        "d34_cinza": t.metal((128, 132, 136)),
        "d34_grade_piso": grade_piso,
        "d34_console": t.metal((60, 68, 64)),
        "d34_tela_radar": tela_radar(False),
        "d34_tela_trincada": tela_radar(True),
        "d34_mesa_do_radar": mesa_do_radar,
        "d34_fios": fios,
        "d34_saia": t.metal((150, 154, 158)),
        "d34_piso_da_passarela": piso_da_passarela,
        "d34_pente": pente,
        "d34_corrimao": t.plastico((28, 28, 30)),
        "d34_vidro_claro": liso((196, 212, 214), 5, (150, 150, 140)),
        "d34_filme_verde": filme(False),
        "d34_filme_rasgado": filme(True),
        "d34_maquina_azul": t.metal((46, 86, 140)),
        "d34_prato": t.metal((72, 74, 78)),
        "d34_gv_dentro": liso((50, 50, 52)),
        "d34_torre": t.plastico((234, 232, 226)),
        "d34_perfumes": perfumes(False),
        "d34_perfumes_poucos": perfumes(True),
        "d34_frascos_cacos": frascos_cacos,
        "d34_revistas": revistas(False),
        "d34_revistas_poucas": revistas(True),
        "d34_expositor": t.metal((62, 64, 68)),
        "d34_cabine": t.plastico((150, 156, 164)),
        "d34_macaco_camisa": t.metal((184, 140, 40)),
        "d34_medidor_fundo": fundo_do_medidor,
        "d34_mala_preta": t.plastico((42, 42, 46)),
        "d34_mala_vermelha": t.plastico((150, 44, 40)),
        "d34_mochila_dentro": liso((58, 56, 52)),
        "d34_isolante": da_mochila((112, 114, 108), isolante=True),
        "d34_camisa": t.metal((196, 198, 196)),
        "d34_camisa_rasgada": camisa_rasgada,
        "d34_la": la,
        "d34_escuro": liso((62, 64, 64)),
        "d34_ensacadeira": t.metal((70, 104, 132)),
        "d34_saco_po_cinza": saco_de_po((160, 160, 156)),
        "d34_saco_po_bege": saco_de_po((214, 198, 160)),
        "d34_po_cinza": po((152, 152, 148)),
        "d34_po_bege": po((204, 188, 150)),
        "d34_bateria": bateria(False),
        "d34_bateria_suja": bateria(True),
        "d34_bateria_topo": topo_da_bateria,
        "d34_bateria_lado": t.plastico((58, 60, 66)),
        "d34_rack": t.metal((72, 76, 82)),
        "d34_banco_cinza": t.plastico((128, 130, 132)),
        "d34_banco_bege": t.plastico((198, 186, 154)),
        "d34_macacao_azul": t.tecido((38, 50, 88)),
        "d34_macacao_cinza": t.tecido((116, 118, 120)),
        "d34_aco_vest_cinza": t.metal((140, 144, 146)),
        "d34_aco_vest_bege": t.metal((198, 188, 160)),
        "d34_vene_cinza": t.veneziana((140, 144, 146)),
        "d34_vene_bege": t.veneziana((198, 188, 160)),
        "d34_armario_dentro": liso((92, 94, 96)),
        "d34_aco_oliva": t.metal((86, 94, 62)),
        "d34_farda": t.tecido((92, 100, 70)),
        "d34_madeira_crua": t.madeira((200, 174, 132)),
        "d34_corda_azul": t.tecido((40, 84, 170)),
        "d34_barbante": t.tecido((198, 174, 126)),
        "d34_fita": t.plastico((156, 116, 64)),
        "d34_etiqueta": etiqueta,
        "d34_pedra_de_cimento": t.concreto((150, 148, 140)),
        "d34_caneca": t.metal((150, 94, 52)),
        "d34_caneca_dentro": liso((86, 58, 40)),
        "d34_seletiva_azul": t.plastico((44, 92, 176)),
        "d34_seletiva_vermelha": t.plastico((186, 44, 40)),
        "d34_seletiva_verde": t.plastico((52, 140, 72)),
        "d34_seletiva_amarela": t.plastico((224, 184, 44)),
        "d34_inox_amassado": liso((168, 172, 176), 22, (110, 112, 116)),
    }
    for nome, cor in CORES_DO_GUARDA_VOLUMES:
        tex["d34_gv_corpo_" + nome] = t.metal(cor)
        tex["d34_gv_porta_" + nome] = porta_do_guarda_volumes(cor)
    for nome, cor in CORES_DO_MEDIDOR:
        tex["d34_medidor_" + nome] = t.metal(cor)
    for nome, cor in CORES_DA_MOCHILA:
        tex["d34_mochila_" + nome] = da_mochila(cor)
    return tex


# ======================================================================================================== os auxiliares


_giro_x = decoracao3_3d._giro_x      # (o ângulo, o cy, o cz, o cx = 8)
_giro_z = decoracao3_3d._giro_z      # (o ângulo, o cx, o cy, o cz = 8)
_giro = decoracao3_3d._giro          # (o ângulo, o cx = 8, o cz = 8, o cy = 0): no eixo y
_giro_y = decoracao3_dentro._giro_y  # (o x, o z, o ângulo): a dobradiça


def _rodar(caixas, rot):
    """As caixas (as que ainda não têm giro) com o mesmo giro: a peça inteira inclinada."""
    return [{**c, "rot": c["rot"] or rot} for c in caixas]


def _oca(g, x0, y0, z0, x1, y1, z1, mat, dentro, p=0.8, fundo=True, rot=None):
    """A CAIXA ABERTA EM CIMA (o caldeirão, a caneca, a mochila aberta): o fundo e as quatro paredes de espessura 'p', as faces de dentro
    com 'dentro'."""
    B = g.B
    c = [B((x0, y0 + (p if fundo else 0), z0), (x1, y1, z0 + p), mat, {"south": dentro}, rot=rot),
         B((x0, y0 + (p if fundo else 0), z1 - p), (x1, y1, z1), mat, {"north": dentro}, rot=rot),
         B((x0, y0 + (p if fundo else 0), z0 + p), (x0 + p, y1, z1 - p), mat, {"east": dentro}, rot=rot),
         B((x1 - p, y0 + (p if fundo else 0), z0 + p), (x1, y1, z1 - p), mat, {"west": dentro}, rot=rot)]
    if fundo:
        c.append(B((x0, y0, z0), (x1, y0 + p, z1), mat, {"up": dentro}, rot=rot))
    return c


# ======================================================================================================== a base (§3.3)


def _caldeirao(g, giro=0.0, tampa="aberta", volante=True):
    """O CALDEIRÃO BASCULANTE (MI 8): as duas colunas de inox com o pé, os munhões no eixo, a tina funda e seca (o lado de dentro), o bico
    de despejo na frente, a tampa aberta de pé atrás (até 20 px), o volante do basculamento na coluna do leste; basculado (o giro em x,
    o alto para a frente), sem a tampa, sem o volante, ou basculado até o fim com a tampa caída no chão."""
    B = g.B
    inox, dentro = "d33_inox", "d34_inox_dentro"
    c = [B((0.5, 0, 5), (2.5, 10, 11), inox), B((13.5, 0, 5), (15.5, 10, 11), inox),
         B((0.2, 0, 4.5), (2.8, 1, 11.5), "ferro_escuro"), B((13.2, 0, 4.5), (15.8, 1, 11.5), "ferro_escuro"),
         B((2.5, 7, 7), (3.2, 9, 9), "ferro_escuro"), B((12.8, 7, 7), (13.5, 9, 9), "ferro_escuro")]
    if volante:
        c += [B((15.5, 7.5, 7.5), (16, 8.5, 8.5), "ferro_escuro"),
              B((15.6, 5.5, 5.5), (16, 10.5, 6.2), "ferro_escuro"), B((15.6, 5.5, 9.8), (16, 10.5, 10.5), "ferro_escuro"),
              B((15.6, 5.5, 6.2), (16, 6.2, 9.8), "ferro_escuro"), B((15.6, 9.8, 6.2), (16, 10.5, 9.8), "ferro_escuro"),
              B((15.6, 7.7, 6.2), (16, 8.3, 9.8), "cromado")]
    else:
        c.append(B((15.5, 7.6, 7.6), (15.9, 8.4, 8.4), "ferro_escuro"))
    tina = _oca(g, 3, 3.5, 3, 13, 12.5, 13, inox, dentro) + [B((6, 11.6, 2.2), (10, 12.5, 3), inox)]
    if tampa == "aberta":
        tina.append(B((3, 12.5, 12.2), (13, 20, 13), inox, {"north": dentro}))
    c += _rodar(tina, _giro_x(giro, 8, 8) if giro else None)
    if tampa == "no_chao":
        c.append(B((3, 0, 0.3), (13, 0.8, 7.3), inox, {"up": dentro}))
    return c


def variantes_do_caldeirao(g):
    return [lambda: _caldeirao(g, giro=-22.5), lambda: _caldeirao(g, tampa=None), lambda: _caldeirao(g, volante=False),
            lambda: _caldeirao(g, giro=-45, tampa="no_chao")]


DEGRAUS = ((5.0, 1.0), (8.3, 3.2), (11.6, 5.4), (14.9, 7.6))


def _plataforma(g, cor="d34_amarela", guarda=(True, True), falta=None):
    """A PLATAFORMA DE MANUTENÇÃO (MI 20): as quatro rodas, o quadro de baixo, as chapas do lado em degraus (a escada), os degraus de grade,
    o piso de grade em cima (o y 19 a 20) e o guarda-corpo até 30 px (os postes, o corrimão e o do meio; o de trás sempre); sem o
    guarda-corpo de um lado, com um degrau faltando."""
    B = g.B
    grade = "d34_grade_piso"
    c = []
    for x in (1, 13.5):
        for z in (0.5, 13.5):
            c.append(B((x, 0, z), (x + 1.5, 1.5, z + 1.5), "borracha"))
    c += [B((0.8, 1.5, 0.5), (15.2, 2.5, 1.5), cor), B((0.8, 1.5, 14.5), (15.2, 2.5, 15.5), cor),
          B((0.8, 1.5, 1.5), (1.8, 2.5, 14.5), cor), B((14.2, 1.5, 1.5), (15.2, 2.5, 14.5), cor)]
    for x0, x1 in ((0.8, 1.8), (14.2, 15.2)):
        for y, z in DEGRAUS:
            c.append(B((x0, 2.5, z), (x1, y + 0.8, z + 2.2), cor))
        c.append(B((x0, 2.5, 9.8), (x1, 20, 15.5), cor))
        # o poste de trás e o corrimão de trás (sempre)
        c.append(B((x0, 20, 14.5), (x1, 30, 15.5), cor))
    for k, (y, z) in enumerate(DEGRAUS):
        if k != falta:
            c.append(B((1.8, y, z), (14.2, y + 0.8, z + 2.2), grade))
    c.append(B((1.8, 19, 9.8), (14.2, 20, 14.5), grade))
    c += [B((1.8, 29, 14.5), (14.2, 30, 15.5), cor), B((1.8, 24.5, 14.5), (14.2, 25.3, 15.5), cor)]
    for lado, (x0, x1) in enumerate(((0.8, 1.8), (14.2, 15.2))):
        if guarda[lado]:
            c += [B((x0, 20, 9.8), (x1, 30, 10.8), cor), B((x0, 29, 10.8), (x1, 30, 14.5), cor), B((x0, 24.5, 10.8), (x1, 25.3, 14.5), cor)]
    return c


def variantes_da_plataforma(g):
    return [lambda: _plataforma(g, "d34_cinza"), lambda: _plataforma(g, guarda=(False, True)), lambda: _plataforma(g, "d34_cinza", falta=1),
            lambda: g.tombar(_plataforma(g)), lambda: _plataforma(g, "d34_amarela_desbotada", falta=2)]


def _console(g, tela="d34_tela_radar", jeito="inteiro"):
    """O CONSOLE DE RADAR (MI 26): o gabinete, a mesa inclinada dos botões, a caixa da tela redonda APAGADA com o capuz (até 18 px); a
    tela trincada, a arrancada (o buraco escuro com os fios pendurados), o de duas telas. A face da tela leva a textura INTEIRA (a UV dada):
    pela UV da conta, a caixa de 7 px de altura acima de y 10 mostrava só as linhas 0 a 6 da textura, a metade de cima do círculo (o
    julgamento de 12/11/2026)."""
    B = g.B
    k = "d34_console"
    inteira = {"north": [0, 0, 16, 16]}
    c = [B((1, 0, 4), (15, 9, 16), k), B((0.6, 0, 3.6), (15.4, 0.8, 16), "ferro_escuro"),
         B((1, 9, 2), (15, 10, 10), k, {"up": "d34_mesa_do_radar"}), B((1, 9, 10), (15, 10, 16), k)]
    if jeito == "duas":
        return c + [B((1.5, 10, 10), (7.8, 17, 16), k, {"north": tela}, uvs=inteira), B((8.2, 10, 10), (14.5, 17, 16), k, {"north": tela}, uvs=inteira),
                    B((7.8, 10, 11), (8.2, 17, 16), k), B((1, 17, 8.5), (15, 18, 16), k)]
    if jeito == "arrancada":
        return c + [B((3, 10, 12), (13, 17, 16), k, {"north": "d34_escuro"}), B((3, 10, 10), (4.5, 17, 12), k), B((11.5, 10, 10), (13, 17, 12), k),
                    B((4.5, 15.5, 10), (11.5, 17, 12), k), B((4.5, 10, 10), (11.5, 11.5, 12), k),
                    B((6, 12, 10.6), (7, 15.5, 11.2), "d34_fios"), B((8.6, 11.5, 10.4), (9.6, 15.5, 11), "d34_fios"),
                    B((2.5, 17, 8), (13.5, 18, 16), k)]
    return c + [B((3, 10, 10), (13, 17, 16), k, {"north": tela}, uvs=inteira), B((2.5, 17, 8), (13.5, 18, 16), k)]


def variantes_do_console(g):
    return [lambda: _console(g, "d34_tela_trincada"), lambda: _console(g, jeito="arrancada"), lambda: _console(g, jeito="duas")]


# ======================================================================================================== o aeroporto (§3.5)


def _passarela(g, ponta=None, sem_vidro=False, sem_corrimao=False, mala=False):
    """A PASSARELA ROLANTE (AE 4), o trecho de um bloco ao longo de z (os trechos emendam na frente e atrás): a saia de alumínio, o piso
    de placas com os sulcos, o rodapé dos lados, o vidro do guarda-corpo e o corrimão de borracha; a PONTA com o pente e o pilarete
    redondo do corrimão, ou sem o pente (o fosso escuro); o meio sem o vidro de um lado (os cacos no piso), com o corrimão arrancado e
    enrolado no piso, com a mala de bordo esquecida."""
    B = g.B
    saia, corr = "d34_saia", "d34_corrimao"
    z0 = 0 if ponta is None else (2 if ponta == "pente" else 3)
    c = []
    if ponta == "fosso":
        c += [B((1, 0, 3), (15, 3, 16), saia), B((1, 0, 0), (3, 3, 3), saia), B((13, 0, 0), (15, 3, 3), saia),
              B((3, 0, 0), (13, 0.6, 3), "d34_escuro"), B((3, 0.6, 2.4), (13, 3, 3), saia, {"north": "d34_escuro"})]
    else:
        c.append(B((1, 0, 0), (15, 3, 16), saia))
    c.append(B((3, 3, z0), (13, 3.4, 16), "d34_piso_da_passarela"))
    if ponta == "pente":
        c.append(B((3, 3, 0), (13, 3.5, 2), "d34_pente"))
    for lado, (xs, xv, xc) in enumerate((((1, 3), (1.6, 2.4), (1.2, 2.8)), ((13, 15), (13.6, 14.4), (13.2, 14.8)))):
        c.append(B((xs[0], 3, 0), (xs[1], 4, 16), saia))
        zi = 3.5 if ponta else 0
        if ponta:
            c += [B((xc[0], 4, 0.5), (xc[1], 12, 3.5), saia), B((xc[0], 12, 0.5), (xc[1], 13.4, 16), corr)]
        if not (sem_vidro and lado == 0):
            c.append(B((xv[0], 4, zi), (xv[1], 12, 16), "d34_vidro_claro"))
            if not ponta and not (sem_corrimao and lado == 0):
                c.append(B((xc[0], 12, 0), (xc[1], 13.4, 16), corr))
    if sem_vidro:
        c += [B((3.4, 3.4, 2), (8.6, 3.5, 7), "cacos"), B((4, 3.4, 9), (9.4, 3.5, 13.6), "cacos")]
    if sem_corrimao:
        c += [B((4, 3.4, 5), (9, 4.8, 10), corr), B((5, 3.4, 9.5), (8, 5.4, 12), corr)]
    if mala:
        c += [B((6, 3.4, 6), (10, 8.4, 9), "d34_mala_preta"), B((7.5, 8.4, 7), (8.5, 9.8, 8), "ferro_escuro")]
    return c


def variantes_da_passarela(g):
    return [lambda: _passarela(g, ponta="pente"), lambda: _passarela(g, sem_vidro=True), lambda: _passarela(g, sem_corrimao=True),
            lambda: _passarela(g, ponta="fosso"), lambda: _passarela(g, mala=True)]


def _maquina(g, jeito="inteira"):
    """A MÁQUINA DE EMBALAR MALAS (AE 7): a base redonda (as duas caixas cruzadas) com o prato giratório, o mastro atrás com o carro do rolo
    de filme verde e o painel; o filme rasgado pendurado até o prato, o rolo sumido (o eixo vazio), a mala embrulhada esquecida no prato,
    ou TOMBADA (o mastro deitado no chão até a célula da frente, o rolo solto, o toco do mastro atrás)."""
    B = g.B
    az, pr = "d34_maquina_azul", "d34_prato"
    c = [B((2, 0, 3), (14, 2, 13), az), B((3, 0, 2), (13, 2, 14), az), B((3, 2, 4), (13, 3, 12), pr), B((4, 2, 3), (12, 3, 13), pr),
         B((5.5, 0, 14), (10.5, 2, 16), az)]
    if jeito == "tombada":
        return c + [B((6.5, 2, 14.5), (9.5, 3.5, 16), az), B((0.5, 0, -12), (3.5, 3, 14), az), B((0.2, 0, -4), (4.8, 4, 2), az),
                    B((5, 0, -9), (7.5, 2.5, -1), "d34_filme_verde"), B((9.5, 0, 14), (13, 4, 16), az, {"north": "painel_de_botoes"})]
    c += [B((6.5, 2, 14.5), (9.5, 28, 16), az), B((6, 14, 12.5), (10, 20, 14.5), az), B((9.5, 10, 14.5), (13, 14, 16), az, {"north": "painel_de_botoes"})]
    if jeito == "sem_rolo":
        c.append(B((7.6, 13, 11.8), (8.4, 21, 12.5), "ferro_escuro"))
    else:
        c.append(B((7, 13, 11.5), (9, 21, 12.5), "d34_filme_verde"))
    if jeito == "filme_rasgado":
        c.append(B((7.2, 3, 11.3), (8.8, 13, 11.6), "d34_filme_rasgado"))
    if jeito == "mala":
        c += [B((5, 3, 5.5), (11, 12, 10.5), "d34_filme_verde"), B((5.6, 12, 7.5), (10.4, 12.6, 8.5), "d34_filme_verde")]
    return c


def variantes_da_maquina(g):
    return [lambda: _maquina(g, "filme_rasgado"), lambda: _maquina(g, "sem_rolo"), lambda: _maquina(g, "mala"), lambda: _maquina(g, "tombada")]


CELULAS_DO_GUARDA_VOLUMES = [(x0, x1, y0, y1) for (y0, y1) in ((1, 9.7), (10.3, 19.7), (20.3, 29.4)) for (x0, x1) in ((0.6, 7.7), (8.3, 15.4))]


def _guarda_volumes(g, cor, estado):
    """O GUARDA-VOLUMES (AE 17): a caixa de aço pintado com 6 portinhas (2 colunas, 3 andares, a plaqueta com o número e a fechadura) e o
    escuro de dentro de cada compartimento; FECHADO, METADE ARROMBADA (3 portinhas abertas à força na dobradiça), TODAS ARROMBADAS ou
    todas arrancadas com as PORTINHAS NO CHÃO da frente. Nas 3 cores."""
    B = g.B
    corpo, porta = "d34_gv_corpo_" + cor, "d34_gv_porta_" + cor
    c = [B((0, 0, 5), (16, 30, 16), corpo, {"north": "d34_gv_dentro"}),
         B((0, 0, 4), (0.6, 30, 5), corpo), B((15.4, 0, 4), (16, 30, 5), corpo), B((7.7, 0, 4), (8.3, 30, 5), corpo),
         B((0.6, 0, 4), (15.4, 1, 5), corpo), B((0.6, 9.7, 4), (15.4, 10.3, 5), corpo), B((0.6, 19.7, 4), (15.4, 20.3, 5), corpo),
         B((0.6, 29.4, 4), (15.4, 30, 5), corpo)]
    abertas = {0: set(), 1: {0, 3, 4}, 2: set(range(6)), 3: set(range(6))}[estado]
    for k, (x0, x1, y0, y1) in enumerate(CELULAS_DO_GUARDA_VOLUMES):
        if k not in abertas:
            c.append(B((x0 + 0.1, y0 + 0.1, 4.4), (x1 - 0.1, y1 - 0.1, 5), corpo, {"north": porta}))
        elif estado != 3:
            esq = x1 <= 8
            c.append(B((x0 + 0.1, y0 + 0.1, 4.4), (x1 - 0.1, y1 - 0.1, 5), corpo, {"north": porta},
                       rot=_giro_y(x0 + 0.1 if esq else x1 - 0.1, 5, 45 if esq else -45)))
    if estado == 3:
        c += [B((1, 0, 0.3), (8, 0.5, 3.8), corpo, {"up": porta}), B((8.6, 0, 0.4), (15.2, 0.6, 3.6), corpo, {"up": porta}, rot=_giro(22.5, 12, 2)),
              B((4, 0.5, 0.8), (10.5, 1, 3.4), corpo, {"up": porta})]
    return c


def variantes_do_guarda_volumes(g):
    l = []
    for estado in range(4):
        for k, (cor, _) in enumerate(CORES_DO_GUARDA_VOLUMES):
            if estado == 0 and k == 0:
                continue
            l.append(lambda cor=cor, estado=estado: _guarda_volumes(g, cor, estado))
    return l


def _torre(g, jeito="cheia"):
    """A TORRE DE PERFUMES do free shop (AE 18): o pé branco, o miolo com a vitrine dos frascos nas quatro faces, as prateleiras de vidro
    claro, os quatro montantes cromados e o tampo; a saqueada (um ou outro frasco), a quebrada (as prateleiras de baixo e de cima no
    chão, os frascos quebrados em volta); a DE PAREDE, cheia ou saqueada."""
    B = g.B
    br = "d34_torre"
    if jeito.startswith("parede"):
        face = "d34_perfumes" if jeito == "parede_cheia" else "d34_perfumes_poucos"
        c = [B((1, 0, 9), (15, 3, 16), br), B((1, 3, 13), (15, 26, 16), br, {"north": face}), B((1, 3, 9), (2, 26, 13), br),
             B((14, 3, 9), (15, 26, 13), br), B((1, 26, 8.5), (15, 28, 16), br)]
        return c + [B((2, y, 9.5), (14, y + 0.5, 13), "d34_vidro_claro") for y in (9, 15, 21)]
    face = "d34_perfumes_poucos" if jeito == "saqueada" else "d34_perfumes"
    c = [B((2, 0, 2), (14, 3, 14), br), B((4, 3, 4), (12, 26, 12), br, {d: face for d in ("north", "south", "east", "west")}),
         B((2, 26, 2), (14, 28, 14), br)]
    for x in (2, 13.4):
        for z in (2, 13.4):
            c.append(B((x, 3, z), (x + 0.6, 26, z + 0.6), "cromado"))
    for y in ((9, 15, 21) if jeito != "quebrada" else (15,)):
        c.append(B((2.6, y, 2.6), (13.4, y + 0.5, 13.4), "d34_vidro_claro"))
    if jeito == "quebrada":
        c += [B((2.6, 9, 2.6), (7, 9.5, 13.4), "d34_vidro_claro"), B((0, 0, 0), (16, 0.2, 2), "d34_frascos_cacos"),
              B((0, 0, 14), (16, 0.2, 16), "d34_frascos_cacos"), B((14, 0, 2), (16, 0.2, 14), "d34_frascos_cacos")]
    return c


def _torre_tombada(g):
    """A TORRE TOMBADA de frente (avança na célula da frente: o tombar do gerador) e os frascos quebrados espalhados em volta."""
    B = g.B
    return g.tombar(_torre(g)) + [B((0, 0, -15), (16, 0.2, -12.4), "d34_frascos_cacos", uvs={"up": [0, 6, 16, 8.6]}),
                                  B((0, 0, 14.2), (16, 0.2, 16), "d34_frascos_cacos")]


def variantes_da_torre(g):
    return [lambda: _torre(g, "saqueada"), lambda: _torre(g, "quebrada"), lambda: _torre(g, "parede_cheia"), lambda: _torre(g, "parede_saqueada"),
            lambda: _torre_tombada(g)]


def _expositor(g, jeito="cheio"):
    """O EXPOSITOR DE REVISTAS da revistaria (AE 19): o de parede (as laterais, o fundo, os cinco degraus que recuam para trás, cada um
    com a fileira de revistas sem título); o revirado (poucas, as do chão na frente), o vazio, o DE ILHA (as duas faces, a espinha no
    meio), o de ilha revirado."""
    B = g.B
    ex = "d34_expositor"
    face = {"cheio": "d34_revistas", "revirado": "d34_revistas_poucas", "vazio": ex, "ilha": "d34_revistas",
            "ilha_revirado": "d34_revistas_poucas"}[jeito]
    if jeito.startswith("ilha"):
        c = [B((1, 0, 7.4), (15, 24, 8.6), ex), B((0.5, 0, 3), (1.5, 24, 13), ex), B((14.5, 0, 3), (15.5, 24, 13), ex),
             B((0.5, 0, 3), (15.5, 1, 13), ex)]
        for k in range(5):
            y = 1.5 + 4.4 * k
            d = 4.0 - 0.7 * k
            c += [B((1.5, y, 7.4 - d), (14.5, y + 4, 8.0 - d), ex, {"north": face}), B((1.5, y, 8.0 - d), (14.5, y + 0.6, 7.4), ex),
                  B((1.5, y, 8.0 + d), (14.5, y + 4, 8.6 + d), ex, {"south": face}), B((1.5, y, 8.6), (14.5, y + 0.6, 8.0 + d), ex)]
    else:
        c = [B((1, 0, 15), (15, 24, 16), ex), B((1, 0, 8), (2, 24, 15), ex), B((14, 0, 8), (15, 24, 15), ex), B((2, 0, 8), (14, 1, 15), ex)]
        for k in range(5):
            y = 1.5 + 4.4 * k
            z = 8.4 + 1.2 * k
            c += [B((2, y, z), (14, y + 4, z + 0.6), ex, {"north": face}), B((2, y, z + 0.6), (14, y + 0.6, 15), ex)]
    if jeito.endswith("revirado"):
        c += [B((2, 0, 0.5), (7, 0.3, 4.5), "d34_revistas", rot=_giro(22.5, 4.5, 2.5)), B((8, 0, 1.5), (13, 0.3, 5.5), "d34_revistas")]
    return c


def _expositor_tombado(g):
    """O EXPOSITOR TOMBADO de frente (o tombar: avança na célula da frente) e as revistas em leque no chão da frente: a UV de cima de
    cada uma é uma capa (fora do bloco, a UV da conta caía em 0 e a revista saía da cor da grade: o julgamento de 12/11/2026)."""
    B = g.B
    return g.tombar(_expositor(g)) + [B((2, 0, -13), (7, 0.3, -9), "d34_revistas", rot=_giro(22.5, 4.5, -11), uvs={"up": [0.5, 2, 5.5, 6]}),
                                      B((7, 0, -14), (12, 0.3, -10), "d34_revistas", rot=_giro(-22.5, 9.5, -12),
                                        uvs={"up": [5.5, 10, 10.5, 14]}),
                                      B((5, 0, -15.5), (10, 0.3, -11.5), "d34_revistas", uvs={"up": [10.5, 2, 15.5, 6]})]


def variantes_do_expositor(g):
    return [lambda: _expositor(g, "revirado"), lambda: _expositor(g, "vazio"), lambda: _expositor(g, "ilha"), lambda: _expositor(g, "ilha_revirado"),
            lambda: _expositor_tombado(g)]


def _cabine(g, vidro="d34_vidro_claro", porta=True, papeis=False, revirada=False):
    """A CABINE DA IMIGRAÇÃO (AE 20): o balcão da frente com o tampo, as paredes do lado, o vidro em cima do balcão, o teto, a mesa de dentro
    com a tela apagada e a portinhola de trás; o vidro estilhaçado (os cacos no tampo), a portinhola arrancada (o vão), os papéis
    espalhados, a revirada (tudo junto, a tela caída)."""
    B = g.B
    k = "d34_cabine"
    c = [B((1, 0, 2), (15, 11, 4), k), B((0.5, 11, 1), (15.5, 12, 4.5), "madeira_clara"),
         B((1, 0, 4), (2, 28, 16), k), B((14, 0, 4), (15, 28, 16), k), B((1, 12, 3.4), (2, 26, 4), k), B((14, 12, 3.4), (15, 26, 4), k),
         B((2, 12, 3.4), (14, 26, 3.8), vidro), B((0.5, 26, 1.5), (15.5, 28, 16), k),
         B((2, 7, 6), (14, 8, 10), "madeira_clara"), B((2, 0, 9), (3, 7, 10), k), B((13, 0, 9), (14, 7, 10), k)]
    if revirada:
        c.append(B((5, 8, 6.5), (10, 9.2, 9.5), "plastico_preto"))
    else:
        c.append(B((6, 8, 7.5), (10, 11, 8.3), "plastico_preto", {"north": "tela"}))
    if porta:
        c.append(B((2, 0, 15), (14, 26, 16), k))
    else:
        c += [B((2, 0, 15), (4, 26, 16), k), B((12, 0, 15), (14, 26, 16), k), B((4, 22, 15), (12, 26, 16), k)]
    if vidro == "cacos_de_janela":
        c.append(B((2, 12, 1.2), (8, 12.2, 4.2), "cacos"))
    if papeis:
        c += [B((2, 12, 1.2), (10, 12.15, 4.2), "papel"), B((3, 0, 0.2), (12, 0.15, 1.9), "papel"), B((4, 8, 6.2), (12, 8.15, 9.8), "papel"),
              B((4, 0, 10.5), (12, 0.15, 14.8), "papel")]
    return c


def variantes_da_cabine(g):
    return [lambda: _cabine(g, vidro="cacos_de_janela"), lambda: _cabine(g, porta=False), lambda: _cabine(g, papeis=True),
            lambda: _cabine(g, vidro="cacos_de_janela", porta=False, papeis=True, revirada=True)]


def _macaco(g, jeito="aberto"):
    """O MACACO DE AVIÃO (AE 35), o tripé AMARELO (o desenho do macaco tripé da 2C, `_patio.macaco_tripe`): os três pés com a sapata, as
    três escoras a 45 graus até o cilindro (a camisa num amarelo mais escuro), o colar, a haste
    cromada (recolhida ou ERGUIDA) e o topo; com a sapata de borracha no alto (o erguido debaixo da asa); DOBRADO encostado na parede;
    sem uma perna, CAÍDO DE LADO; TOMBADO, deitado até a célula da frente."""
    B = g.B
    am, ve = "d34_amarela", "d34_macaco_camisa"
    if jeito == "dobrado":
        return [B((6, 0, 11), (10, 16, 15), ve), B((3.5, 0, 13.5), (5.5, 20, 16), am), B((10.5, 0, 13.5), (12.5, 20, 16), am),
                B((5.5, 17, 13.8), (10.5, 18, 15), am), B((7, 16, 11.5), (9, 22, 13.5), am), B((6.8, 22, 11.8), (9.2, 23, 13.2), "cromado")]
    if jeito == "caido":
        return [B((1, 0, 6), (16, 4, 10), ve), B((0.4, 0, 6.6), (1, 3.4, 9.4), "cromado"), B((3, 4, 7), (5, 12, 9), am),
                B((2.4, 12, 6.4), (5.6, 12.8, 9.6), "borracha"), B((9, 0, 10), (11, 2, 16), am), B((8.4, 0, 15), (11.6, 0.6, 16), "borracha")]
    if jeito == "tombado":
        return [B((6, 0, -10), (10, 4, 5), ve), B((6.8, 0.8, -14), (9.2, 3.2, -10), "cromado"), B((6.2, 0.2, -15), (9.8, 3.8, -14), "ferro_escuro"),
                B((6, 0, 5), (10, 3, 11), ve), B((0.5, 0, 9), (6, 1.5, 11), am), B((10, 0, 9), (15.5, 1.5, 11), am), B((7, 3, 5), (9, 9, 7), am)]
    c = [B((6, 0, 6), (10, 3, 12), ve), B((7, 0, 0.5), (9, 1.5, 6), am), B((0.5, 0, 9), (6, 1.5, 11), am), B((10, 0, 9), (15.5, 1.5, 11), am),
         B((6.6, 0, 0.2), (9.4, 0.6, 2), "borracha"), B((0.2, 0, 8.6), (2, 0.6, 11.4), "borracha"), B((14, 0, 8.6), (15.8, 0.6, 11.4), "borracha"),
         B((7.4, 1.5, 1.6), (8.6, 2.7, 9.6), am, rot=_giro_x(-45, 1.5, 1.6)),
         B((1.6, 1.5, 9.4), (9.1, 2.7, 10.6), am, rot=_giro_z(45, 1.6, 1.5, 10)),
         B((6.9, 1.5, 9.4), (14.4, 2.7, 10.6), am, rot=_giro_z(-45, 14.4, 1.5, 10)),
         B((6, 3, 7), (10, 18, 11), ve), B((5.6, 15, 6.6), (10.4, 16, 11.4), "ferro_escuro"), B((10, 6, 8.5), (13, 7, 9.5), "ferro_escuro")]
    topo = 19.5 if jeito == "aberto" else 26
    c += [B((6.8, 18, 7.8), (9.2, topo, 10.2), "cromado"), B((6.2, topo, 7.2), (9.8, topo + 1, 10.8), "ferro_escuro")]
    if jeito == "sapata":
        c.append(B((5.5, topo + 1, 6.5), (10.5, topo + 2, 11.5), "borracha"))
    return c


def variantes_do_macaco(g):
    return [lambda: _macaco(g, "erguido"), lambda: _macaco(g, "dobrado"), lambda: _macaco(g, "caido"), lambda: _macaco(g, "tombado"),
            lambda: _macaco(g, "sapata")]


def _medidor(g, cor, estado):
    """O MEDIDOR DE BAGAGEM do portão (AE 10): a gaiola de metal na cor da companhia (o fundo com a placa da mala e das medidas, os
    cantos, as barras do lado, o aro de cima), aberta em cima; VAZIO, com a MALA ENTALADA (o alto dela e a alça para fora) ou TORTO
    (a gaiola inteira inclinada, um lado levantado)."""
    B = g.B
    m = "d34_medidor_" + cor
    c = [B((3, 0, 4), (13, 1, 12), m), B((3, 1, 11.4), (13, 12.2, 12), m, {"north": "d34_medidor_fundo"}),
         B((3, 1, 4), (3.8, 13, 4.8), m), B((12.2, 1, 4), (13, 13, 4.8), m), B((3, 1, 11.2), (3.8, 13, 12), m), B((12.2, 1, 11.2), (13, 13, 12), m),
         B((3, 12.2, 4), (13, 13, 4.8), m), B((3, 12.2, 11.2), (13, 13, 12), m), B((3, 12.2, 4.8), (3.8, 13, 11.2), m),
         B((12.2, 12.2, 4.8), (13, 13, 11.2), m), B((3.8, 1, 4.8), (12.2, 1.5, 11.2), m)]
    for z in (6.6, 9.0):
        c += [B((3, 1, z), (3.8, 12.2, z + 0.6), m), B((12.2, 1, z), (13, 12.2, z + 0.6), m)]
    if estado == 1:
        c += [B((4, 1.5, 5), (12, 15, 11), "d34_mala_vermelha"), B((7, 15, 7.5), (9, 16, 8.5), "ferro_escuro")]
    if estado == 2:
        c = _rodar(c, _giro_z(22.5, 3, 0))
    return c


def variantes_do_medidor(g):
    l = []
    for k, (cor, _) in enumerate(CORES_DO_MEDIDOR):
        for estado in range(3):
            if k == 0 and estado == 0:
                continue
            l.append(lambda cor=cor, estado=estado: _medidor(g, cor, estado))
    return l


def _do_modulo(g, elementos, mat):
    """Os elementos do lab/mochila.py (o JSON do jogo) como as caixas do gerador: a lona na cor dada, o isolante no dele."""
    B = g.B
    caixas = []
    for e in elementos:
        tex = next(iter(e["faces"].values()))["texture"][1:]
        caixas.append(B(tuple(e["from"]), tuple(e["to"]), mat if tex == "mochila" else "d34_isolante"))
    return caixas


def _mochila(g, cor, jeito="de_pe"):
    """A MOCHILA (AE 24): a ESCOLAR de pé (o corpo, o alto arredondado, o bolso da frente, a alça de mão, as alças de trás), DEITADA,
    ABERTA (o lado de dentro, a aba atrás, o caderno, o estojo e a marmita saindo); a CARGUEIRA de pé e tombada (o desenho da mochila de
    campanha da 2B, lab/mochila.py, com o isolante enrolado)."""
    B = g.B
    m = "d34_mochila_" + cor
    if jeito == "de_pe":
        return [B((4, 0, 6), (12, 9, 10), m), B((4.4, 9, 6.4), (11.6, 10, 9.6), m), B((5, 1, 5), (11, 6, 6), m),
                B((7, 10, 7.5), (9, 11, 8.5), "ferro_escuro"), B((5, 2, 10), (6, 8.5, 10.6), m), B((10, 2, 10), (11, 8.5, 10.6), m)]
    if jeito == "deitada":
        return [B((3, 0, 4), (12, 4, 13), m), B((4, 4, 5), (11, 4.6, 10), m), B((12, 1, 8), (13, 2.5, 9), "ferro_escuro")]
    if jeito == "aberta":
        return (_oca(g, 3, 0, 4, 12, 3.5, 13, m, "d34_mochila_dentro") +
                [B((3, 0, 13), (12, 0.5, 16), m), B((4, 0, 0.5), (8, 0.6, 3.8), "papel"), B((9, 0, 1), (12.5, 1.5, 3.5), "plastico_azul"),
                 B((5, 0.8, 5), (8, 2.6, 8), "plastico_vermelho")])
    if jeito == "cargueira":
        return _do_modulo(g, mochila.de_pe(4, 5), m)
    return _do_modulo(g, mochila.de_brucos(2, 4), m)


def variantes_da_mochila(g):
    return [lambda: _mochila(g, "azul"), lambda: _mochila(g, "vermelha"), lambda: _mochila(g, "verde"),
            lambda: _mochila(g, "azul", "deitada"), lambda: _mochila(g, "vermelha", "deitada"),
            lambda: _mochila(g, "preta", "aberta"), lambda: _mochila(g, "verde", "aberta"),
            lambda: _mochila(g, "cargueira", "cargueira"), lambda: _mochila(g, "cargueira_azul", "cargueira"),
            lambda: _mochila(g, "cargueira", "tombada"), lambda: _mochila(g, "cargueira_azul", "tombada")]


# ======================================================================================================== a indústria (§3.6)


def _reator(g, jeito="inteiro"):
    """O REATOR COM AGITADOR do envase (IN 12): os quatro pés, o corpo (as duas caixas cruzadas: o redondo) com a camisa de alumínio, o
    tampo, o motor do agitador com a caixa de redução em cima (até 28 px), a boca de visita (ABERTA, a tampa de pé; ou FECHADA), a
    escadinha de marinheiro na frente; o gasto (a camisa meio arrancada, a lã amarela), sem o motor, sem a escadinha. Não tomba."""
    B = g.B
    cm = "d34_camisa"
    c = [B((3.5, 0, 3.5), (4.5, 4, 4.5), "ferro_escuro"), B((11.5, 0, 3.5), (12.5, 4, 4.5), "ferro_escuro"),
         B((3.5, 0, 11.5), (4.5, 4, 12.5), "ferro_escuro"), B((11.5, 0, 11.5), (12.5, 4, 12.5), "ferro_escuro"),
         B((3, 4, 4), (13, 20, 12), cm), B((4, 4, 3), (12, 20, 13), "d34_camisa_rasgada" if jeito == "gasto" else cm),
         B((4, 20, 4), (12, 21.5, 12), cm), B((5, 21.5, 5), (11, 22, 11), "ferro_escuro"),
         B((9.5, 22, 9.5), (11.5, 22.4, 11.5), "ferro_escuro", {"up": "d34_escuro"})]
    if jeito == "boca_fechada":
        c.append(B((9.4, 22.4, 9.4), (11.6, 23, 11.6), "ferro_escuro"))
    else:
        c.append(B((9.5, 22.4, 11.1), (11.5, 24.5, 11.5), "ferro_escuro"))
    if jeito == "sem_motor":
        c.append(B((6.5, 22, 6.5), (9.5, 22.6, 9.5), "ferro_escuro"))
    else:
        c += [B((6.5, 22, 6.5), (9.5, 24, 9.5), "d33_motor"), B((7, 24, 7), (9, 28, 9), "d33_motor")]
    if jeito != "sem_escadinha":
        c += [B((5, 0, 1.5), (5.6, 21, 2), "ferro_escuro"), B((10.4, 0, 1.5), (11, 21, 2), "ferro_escuro"),
              B((5, 10, 2), (5.6, 10.6, 3), "ferro_escuro"), B((10.4, 10, 2), (11, 10.6, 3), "ferro_escuro"),
              B((5, 20, 2), (11, 20.6, 3.2), "ferro_escuro")]
        for y in range(2, 20, 3):
            c.append(B((5.6, y, 1.6), (10.4, y + 0.5, 1.9), "ferro_escuro"))
    return c


def variantes_do_reator(g):
    return [lambda: _reator(g, "boca_fechada"), lambda: _reator(g, "gasto"), lambda: _reator(g, "sem_motor"), lambda: _reator(g, "sem_escadinha")]


def _ensacadeira(g, jeito="saco_cinza"):
    """A ENSACADEIRA DE BICA do ensacamento (IN 14): o quadro de trás com o pé, o funil em cima (aberto: o pó de dentro), o bico de aço, o
    SACO de papel pendurado no bico, a balança embaixo e o painel; o pó cinza (o cimento) ou o bege, sem o saco, o saco caído no pé,
    gasta (a balança torta), o funil caído no chão."""
    B = g.B
    en = "d34_ensacadeira"
    bege = jeito == "saco_bege"
    po = "d34_po_bege" if bege else "d34_po_cinza"
    c = [B((2, 0, 12), (3.5, 24, 13.5), en), B((12.5, 0, 12), (14, 24, 13.5), en), B((3.5, 8, 12.5), (12.5, 20, 13.5), en),
         B((2, 0, 13.5), (14, 1, 15.5), en), B((13.5, 10, 8), (15.5, 16, 12), en, {"north": "painel_de_botoes"}),
         B((3, 0, 2), (13, 2, 10), en), B((2, 0, 0.2), (14, 0.2, 2), po)]
    if jeito == "torta":
        c.append(B((4, 2, 3), (12, 2.5, 9), "cromado", rot=_giro_z(22.5, 4, 2)))
    else:
        c.append(B((4, 2, 3), (12, 2.5, 9), "cromado"))
    if jeito == "funil_caido":
        c += [B((3, 20, 9), (13, 21, 15), en), B((0, 0, 0.5), (6, 5, 5), en, {"up": po})]
    else:
        c += [B((3, 20, 7), (13, 28, 15), en, {"up": po}), B((5, 16, 9), (11, 20, 13), en), B((7, 11, 6), (9, 16, 10), "ferro_escuro")]
    saco = "d34_saco_po_bege" if bege else "d34_saco_po_cinza"
    if jeito in ("saco_cinza", "saco_bege", "torta"):
        c.append(B((5, 2.5, 3), (11, 12, 8.5), saco))
    if jeito == "saco_caido":
        c.append(B((2, 0, 0), (11, 3.5, 4.5), saco))
    return c


def variantes_da_ensacadeira(g):
    return [lambda: _ensacadeira(g, "saco_bege"), lambda: _ensacadeira(g, "sem_saco"), lambda: _ensacadeira(g, "saco_caido"),
            lambda: _ensacadeira(g, "torta"), lambda: _ensacadeira(g, "funil_caido")]


def _baterias(g, faltam=(), caidos=0, suja=False):
    """O BANCO DE BATERIAS (IN 18): o rack de aço encostado (os quatro montantes, os três planos) com os 12 elementos em dois andares
    (os bornes, a barra de cobre ligando); GASTO (o sulfato), SAQUEADO (de 4 a 8 elementos levados com a barra de cobre: três desenhos),
    com DOIS CAÍDOS no chão da frente."""
    B = g.B
    rk = "d34_rack"
    c = []
    for x in (0.5, 14.5):
        for z in (4, 15):
            c.append(B((x, 0, z), (x + 1, 16, z + 1), rk))
    c += [B((0.5, 1, 4), (15.5, 2, 16), rk), B((0.5, 8, 4), (15.5, 9, 16), rk), B((0.5, 15, 4), (15.5, 16, 16), rk)]
    face = "d34_bateria_suja" if suja else "d34_bateria"
    k = 0
    for y0 in (2, 9):
        for i in range(6):
            x = 1.6 + 2.2 * i
            if k not in faltam:
                c.append(B((x, y0, 5.5), (x + 2, y0 + 5.2, 14.5), "d34_bateria_lado", {"north": face, "up": "d34_bateria_topo"}))
            k += 1
        if not faltam:
            c.append(B((1.6, y0 + 5.2, 6), (14.4, y0 + 5.6, 6.6), "d3i_cobre"))
    for j in range(caidos):
        c.append(B((1.5 + 6.5 * j, 0, 0.4 + j), (7 + 6.5 * j, 2.2, 3.4 + j), "d34_bateria_lado", {"up": face}, rot=_giro(22.5 * (1 - 2 * j), 4.25 + 6.5 * j, 1.9 + j)))
    return c


def variantes_das_baterias(g):
    return [lambda: _baterias(g, suja=True), lambda: _baterias(g, faltam={1, 2, 4, 7, 8, 10}), lambda: _baterias(g, faltam={0, 2, 3, 5, 6, 7, 9, 11}),
            lambda: _baterias(g, faltam={2, 3, 8, 9}), lambda: _baterias(g, faltam={4, 10}, caidos=2)]


def _banco_do_vestiario(g, cor="d34_banco_cinza", jeito="banco"):
    """O BANCO DO VESTIÁRIO (IN 25): os dois pés de ferro com a sapata, a travessa e as duas ripas pintadas (o cinza ou o bege); COM O
    CABIDEIRO no meio (o poste e a barra de cima com os ganchos, até 26 px): vazio, com o macacão (azul-marinho ou cinza) ou a toalha;
    QUEBRADO (a ripa de trás caída no chão)."""
    B = g.B
    c = [B((1, 0, 6), (2, 6.5, 10), "ferro_escuro"), B((14, 0, 6), (15, 6.5, 10), "ferro_escuro"), B((0.8, 0, 5.5), (2.2, 0.6, 10.5), "ferro_escuro"),
         B((13.8, 0, 5.5), (15.2, 0.6, 10.5), "ferro_escuro"), B((1, 6.5, 6), (15, 7, 10), "ferro_escuro"), B((0.5, 7, 5.2), (15.5, 8, 7.6), cor)]
    if jeito == "quebrado":
        return c + [B((3, 0, 11.5), (12, 1, 13.5), cor, rot=_giro(-22.5, 7.5, 12.5)), B((0.5, 7, 9.6), (4, 8, 10.8), cor)]
    c.append(B((0.5, 7, 8.4), (15.5, 8, 10.8), cor))
    if jeito == "banco":
        return c
    c += [B((6.8, 7, 7.6), (9.2, 8, 8.4), "ferro_escuro"), B((7.4, 8, 7.4), (8.6, 26, 8.6), "ferro_escuro"), B((1, 24, 7.4), (15, 25, 8.6), "ferro_escuro")]
    for x in (2.4, 5.4, 10.4, 13.4):
        c.append(B((x, 22.6, 7.7), (x + 0.6, 24, 8.3), "ferro_escuro"))
    if jeito in ("macacao_azul", "macacao_cinza"):
        mat = "d34_" + jeito
        c += [B((1.2, 12, 6.8), (5.2, 22.6, 9.2), mat), B((1.6, 9, 7.2), (2.8, 12, 8.8), mat), B((3.6, 9, 7.2), (4.8, 12, 8.8), mat)]
    if jeito == "toalha":
        c.append(B((10, 14, 7.4), (14, 22.6, 8.6), "toalha"))
    return c


def variantes_do_banco(g):
    return [lambda: _banco_do_vestiario(g, "d34_banco_bege"), lambda: _banco_do_vestiario(g, jeito="cabideiro"),
            lambda: _banco_do_vestiario(g, jeito="macacao_azul"), lambda: _banco_do_vestiario(g, jeito="macacao_cinza"),
            lambda: _banco_do_vestiario(g, jeito="toalha"), lambda: _banco_do_vestiario(g, jeito="quebrado")]


POSICOES_DAS_CANECAS = ((2, 3, 0), (8.5, 5.5, 22.5), (3.5, 10, -22.5), (10, 11, 45))


def _canecas(g, quantas, primeira=0):
    """AS CANECAS do elevador de caçambas caídas (de 1 a 4, a ferrugem): cada uma a caixa aberta em cima com o lado de dentro, giradas."""
    c = []
    for (px, pz, ang) in POSICOES_DAS_CANECAS[primeira:primeira + quantas]:
        c += _oca(g, px, 0, pz, px + 4, 3, pz + 3, "d34_caneca", "d34_caneca_dentro", p=0.6, rot=_giro(ang, px + 2, pz + 1.5) if ang else None)
    return c


def _miudos_dos_silos(g, jeito):
    """OS MIÚDOS DOS SILOS (IN 15): o SACO EMPEDRADO da 3D (decoracao3_3d.saco_empedrado) com o papel quase todo, dois meio descascados ou
    três só a pedra; as canecas do elevador (2 ou 4); o saco e as canecas."""
    se = decoracao3_3d.saco_empedrado
    if jeito == "um":
        return se(g, 4, 0, 5, 7.5, 5, 3, "d33_saco_de_cimento", giro=_giro(22.5, 7.75, 7.5))
    if jeito == "dois":
        return se(g, 2, 0, 3, 7, 5, 3, giro=_giro(-22.5, 5.5, 5.5)) + se(g, 8, 0, 8, 7, 5, 2.6, giro=_giro(22.5, 11.5, 10.5))
    if jeito == "tres":
        return (se(g, 1, 0, 2, 7, 5, 3, "d34_pedra_de_cimento") + se(g, 8.5, 0, 3, 6.5, 4.5, 2.6, "d34_pedra_de_cimento", giro=_giro(45, 11.75, 5.25))
                + se(g, 4, 0, 9.5, 7, 5, 3, "d34_pedra_de_cimento", giro=_giro(-22.5, 7.5, 12)))
    if jeito == "duas_canecas":
        return _canecas(g, 2)
    if jeito == "quatro_canecas":
        return _canecas(g, 4)
    return se(g, 1, 0, 1.5, 7, 5, 3, giro=_giro(22.5, 4.5, 4)) + _canecas(g, 2, primeira=2)


def variantes_dos_miudos(g):
    return [lambda: _miudos_dos_silos(g, "dois"), lambda: _miudos_dos_silos(g, "tres"), lambda: _miudos_dos_silos(g, "duas_canecas"),
            lambda: _miudos_dos_silos(g, "quatro_canecas"), lambda: _miudos_dos_silos(g, "saco_e_canecas"),
            lambda: g.espelhar(_miudos_dos_silos(g, "dois")), lambda: g.espelhar(_miudos_dos_silos(g, "quatro_canecas"))]


# ======================================================================================================== a rua (§3.8)


def _seletiva(g, virado=None, faltando=None):
    """A SELETIVA DE 4 CORES (RU 11): os dois postes com o pé, a barra de cima e os quatro cestos pendurados (o azul, o vermelho, o verde, o
    amarelo, cada um com a borda da tampa); com um cesto VIRADO no pino (o lixo no chão), com um FALTANDO (o suporte vazio)."""
    B = g.B
    c = [B((0.5, 0, 7), (1.5, 13, 8.4), "aco_cinza"), B((14.5, 0, 7), (15.5, 13, 8.4), "aco_cinza"), B((0.5, 11, 7), (15.5, 12, 8.4), "aco_cinza"),
         B((0, 0, 6.5), (2, 0.6, 9), "ferro_escuro"), B((14, 0, 6.5), (16, 0.6, 9), "ferro_escuro")]
    for k, mat in enumerate(CORES_DA_SELETIVA):
        x = 1.6 + 3.2 * k
        if k == faltando:
            c.append(B((x + 1, 10, 7.2), (x + 2.2, 11, 8.2), "ferro_escuro"))
            continue
        rot = _giro_x(-45, 11, 8.4) if k == virado else None
        c += [B((x + 0.1, 3, 5), (x + 3.1, 11, 10), mat, rot=rot), B((x, 10.6, 4.6), (x + 3.2, 11, 10.4), mat, rot=rot)]
    if virado is not None:
        x = 1.6 + 3.2 * virado
        c.append(B((x - 0.5, 0, 4.6), (x + 3.5, 0.3, 9.4), "lixo"))
    return c


def _de_aro(g, saco="inteiro", torto=False):
    """A DE ARO (RU 11): o poste com o pé, o braço e o aro de quatro barras com o SACO preto pendurado (inteiro; RASGADO, o lixo no pé; ou
    sem o saco); o POSTE TORTO (tudo inclinado no pé)."""
    B = g.B
    pe = [B((6.4, 0, 12.6), (9.6, 0.6, 15.8), "ferro_escuro")]
    c = [B((7.2, 0.6, 13.4), (8.8, 14, 15), "aco_cinza"), B((7.2, 10, 11.6), (8.8, 11, 13.4), "aco_cinza"),
         B((4, 10, 4), (12, 11, 4.6), "aco_cinza"), B((4, 10, 11), (12, 11, 11.6), "aco_cinza"),
         B((4, 10, 4.6), (4.6, 11, 11), "aco_cinza"), B((11.4, 10, 4.6), (12, 11, 11), "aco_cinza")]
    if saco == "inteiro":
        c.append(B((4.6, 2.5, 4.6), (11.4, 10.6, 11), "saco"))
    elif saco == "rasgado":
        c.append(B((4.6, 5.5, 4.6), (11.4, 10.6, 11), "saco"))
    if torto:
        c = _rodar(c, _giro_z(22.5, 7.2, 0.6))
    if saco == "rasgado":
        pe.append(B((3, 0, 4), (13, 0.3, 11.4), "lixo"))
    return pe + c


def _inox(g, jeito="parede"):
    """A DE INOX DE PAREDE (RU 11): a chapa de trás presa na parede (z 16), o corpo, a tampa e a portinhola da frente; a PORTINHOLA ABERTA
    (o lado de dentro), AMASSADA (a tampa torta), CAÍDA NO CHÃO (deitada de costas)."""
    B = g.B
    ix = "d34_inox_amassado" if jeito == "amassada" else "d33_inox"
    dentro = "d34_inox_dentro"
    if jeito == "caida":
        return [B((3, 0, 5), (13, 1, 15.5), ix), B((3.5, 1, 5.5), (12.5, 6.5, 14.5), ix), B((3.3, 6.5, 5.3), (12.7, 7, 14.7), ix)]
    c = [B((3.5, 3.5, 15), (12.5, 14, 16), ix)]
    if jeito == "aberta":
        c += _oca(g, 4, 4, 9.5, 12, 13, 15, ix, dentro, p=0.6)[1:]
        c += [B((3.8, 13, 9.3), (12.2, 13.6, 15), ix),
              B((4.6, 4.6, 9.2), (11.4, 12.4, 9.6), ix, {"south": dentro}, rot=_giro_x(-45, 4.6, 9.5))]
        return c
    c += [B((4, 4, 9.5), (12, 13, 15), ix), B((5, 6, 9.2), (11, 11.5, 9.5), ix), B((5.5, 12, 9.2), (10.5, 12.6, 9.5), "ferro_escuro")]
    if jeito == "amassada":
        c.append(B((4.5, 13, 9.6), (11.5, 13.6, 14.2), ix, rot=_giro(22.5, 8, 11.9)))
    else:
        c.append(B((3.8, 13, 9.3), (12.2, 13.6, 15), ix))
    return c


def variantes_da_lixeira(g):
    return [lambda: _seletiva(g, virado=1), lambda: _seletiva(g, faltando=2), lambda: _de_aro(g), lambda: _de_aro(g, "rasgado"),
            lambda: _de_aro(g, None), lambda: _de_aro(g, torto=True), lambda: _inox(g), lambda: _inox(g, "aberta"), lambda: _inox(g, "amassada"),
            lambda: _inox(g, "caida")]


# ======================================================================================================== as de hoje


def _armario_oliva(g, jeito="fechado"):
    """O ARMÁRIO DO SOLDADO (MI 3; as variantes do armário de aço de hoje): o oliva FECHADO com o porta-cadeado e o cadeado de latão; ABERTO
    E REVIRADO (as portas abertas, o lado de dentro, a farda no chão e dentro); ARROMBADO (uma porta arrancada, a outra torta)."""
    B = g.B
    ol, dentro = "d34_aco_oliva", "d34_armario_dentro"
    if jeito == "fechado":
        return [B((1, 0, 3), (15, 26, 16), ol), B((1.5, 1, 2.6), (7.8, 25, 3), ol), B((8.2, 1, 2.6), (14.5, 25, 3), ol),
                B((2.5, 21, 2.4), (6.8, 23, 2.6), "ferro_escuro"), B((9.2, 21, 2.4), (13.5, 23, 2.6), "ferro_escuro"),
                B((6.5, 11, 2.2), (7.3, 14, 2.6), "cromado"), B((8.7, 11, 2.2), (9.5, 14, 2.6), "cromado"),
                B((7.3, 12.2, 2.0), (8.7, 13.2, 2.6), "ferro_escuro"), B((7.5, 10.4, 1.8), (8.5, 12.2, 2.4), "latao")]
    c = [B((1, 0, 15), (15, 26, 16), ol, {"north": dentro}), B((1, 0, 3), (2, 26, 15), ol, {"east": dentro}),
         B((14, 0, 3), (15, 26, 15), ol, {"west": dentro}), B((2, 25, 3), (14, 26, 15), ol, {"down": dentro}),
         B((2, 0, 3), (14, 1, 15), ol, {"up": dentro}), B((2, 17, 3.5), (14, 17.5, 15), ol, {"up": dentro, "down": dentro}),
         B((7.6, 20, 12), (8.4, 21, 15), "cromado")]
    if jeito == "aberto":
        return c + [B((1.5, 1, 2.6), (7.8, 25, 3), ol, {"south": dentro}, rot=_giro_y(1.5, 3, 45)),
                    B((8.2, 1, 2.6), (14.5, 25, 3), ol, {"south": dentro}, rot=_giro_y(14.5, 3, -45)),
                    B((2.5, 0, 0.5), (9, 1.4, 2.8), "d34_farda"), B((6, 1, 4), (12, 3, 9), "d34_farda"), B((3, 17.5, 6), (8, 19, 12), "d34_farda")]
    return c + [B((8.2, 1, 2.6), (14.5, 25, 3), ol, {"south": dentro}, rot=_giro_y(14.5, 3, -22.5)), B((1.6, 12, 2.6), (2.6, 13, 3), "ferro_escuro")]


def _caixa_despachada(g, jeito):
    """A CAIXA DE PAPELÃO DESPACHADA (AE 28; as variantes da caixa de hoje): fechada e AMARRADA com a corda azul (a alça em cima) ou com o
    barbante; a FITA em cruz com a ETIQUETA; EMBRULHADA no filme verde; a amarrada RASGADA com a aba aberta e a corda solta."""
    B = g.B
    if jeito == "filme":
        return [B((2.8, 0, 2.8), (13.2, 8.6, 13.2), "d34_filme_verde"), B((3.4, 8.6, 6), (12.6, 9, 10), "d34_filme_verde")]
    if jeito == "rasgada":
        return [B((3, 0, 3), (13, 8, 13), "papelao"), B((3, 8, 2.6), (13, 11, 3), "papelao"), B((3, 8, 3), (13, 8.4, 8), "papelao"),
                B((7.6, 0, 2.7), (8.4, 5, 3), "d34_corda_azul"), B((7.6, 0, 13), (8.4, 8.4, 13.3), "d34_corda_azul"),
                B((7.6, 8, 8), (8.4, 8.6, 13.3), "d34_corda_azul"), B((8, 0, 0.4), (9, 0.3, 2.7), "d34_corda_azul")]
    c = [B((3, 0, 3), (13, 8, 13), "papelao"), B((3, 8, 3), (13, 8.4, 13), "papelao")]
    if jeito == "fita":
        return c + [B((3, 8.4, 7.2), (13, 8.5, 8.8), "d34_fita"), B((7.2, 8.4, 3), (8.8, 8.5, 13), "d34_fita"),
                    B((7.2, 4, 2.9), (8.8, 8.4, 3), "d34_fita"), B((4, 3, 2.85), (8, 6, 3), "d34_etiqueta")]
    mat = "d34_corda_azul" if jeito == "corda" else "d34_barbante"
    w = 0.8 if jeito == "corda" else 0.4
    a, b = 8 - w / 2, 8 + w / 2
    c += [B((a, 0, 2.7), (b, 8.7, 3), mat), B((a, 0, 13), (b, 8.7, 13.3), mat), B((a, 8.4, 2.7), (b, 8.7, 13.3), mat),
          B((2.7, 0, a), (3, 8.7, b), mat), B((13, 0, a), (13.3, 8.7, b), mat), B((2.7, 8.4, a), (13.3, 8.7, b), mat)]
    # o nó na frente (a alça de cima, na corda)
    c.append(B((7.5, 7.6, 2.5), (8.5, 8.6, 2.7), mat))
    if jeito == "corda":
        c += [B((7.4, 8.7, 7.6), (7.9, 10, 8.4), mat), B((8.1, 8.7, 7.6), (8.6, 10, 8.4), mat), B((7.4, 10, 7.6), (8.6, 10.5, 8.4), mat)]
    return c


def _armario_do_vestiario(g, cor, abertos=False):
    """O ARMÁRIO DE VENEZIANA do vestiário da fábrica (IN 25; as variantes do armário de bombeiro de hoje): os três estreitos na cor de
    fábrica (o cinza, o bege), FECHADOS, ou todos ABERTOS E VAZIOS (os três compartimentos com o lado de dentro e a prateleira do
    capacete, as portas abertas na dobradiça)."""
    B = g.B
    aco, ven, dentro = "d34_aco_vest_" + cor, "d34_vene_" + cor, "d34_armario_dentro"
    if not abertos:
        c = [B((0, 0, 3), (16, 26, 16), aco)]
        for x0 in (0.4, 5.6, 10.8):
            c += [B((x0, 1, 2.6), (x0 + 4.8, 25, 3), aco, {"north": ven}), B((x0 + 3.4, 11, 2.2), (x0 + 4.4, 14, 2.6), "cromado")]
        return c
    c = [B((0, 0, 15), (16, 26, 16), aco, {"north": dentro}), B((0, 0, 3), (0.4, 26, 15), aco, {"east": dentro}),
         B((15.6, 0, 3), (16, 26, 15), aco, {"west": dentro}), B((5.2, 0, 3), (5.6, 26, 15), aco, {"east": dentro, "west": dentro}),
         B((10.4, 0, 3), (10.8, 26, 15), aco, {"east": dentro, "west": dentro}), B((0.4, 25, 3), (15.6, 26, 15), aco, {"down": dentro}),
         B((0.4, 0, 3), (15.6, 1, 15), aco, {"up": dentro}), B((0.4, 21, 3.5), (15.6, 21.4, 15), aco, {"up": dentro, "down": dentro})]
    for x0 in (0.4, 5.6, 10.8):
        c.append(B((x0, 1, 2.6), (x0 + 4.8, 25, 3), aco, {"north": ven}, rot=_giro_y(x0, 3, 45)))
    return c


# ======================================================================================================== o registro


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    desenhos = {
        "caldeirao_basculante": lambda: _caldeirao(g),
        "plataforma_de_manutencao": lambda: _plataforma(g),
        "console_de_radar": lambda: _console(g),
        "esteira_rolante_plana": lambda: _passarela(g),
        "maquina_de_embalar_malas": lambda: _maquina(g),
        "guarda_volumes": lambda: _guarda_volumes(g, "cinza", 0),
        "torre_de_perfumes": lambda: _torre(g),
        "expositor_de_revistas": lambda: _expositor(g),
        "cabine_de_imigracao": lambda: _cabine(g),
        "macaco_de_aviao": lambda: _macaco(g),
        "medidor_de_bagagem": lambda: _medidor(g, "azul", 0),
        "mochila": lambda: _mochila(g, "preta"),
        "reator_de_agitacao": lambda: _reator(g),
        "ensacadeira": lambda: _ensacadeira(g),
        "banco_de_baterias": lambda: _baterias(g),
        "banco_de_vestiario": lambda: _banco_do_vestiario(g),
        "miudos_dos_silos": lambda: _miudos_dos_silos(g, "um"),
        "lixeira_de_coleta_seletiva": lambda: _seletiva(g),
    }
    return {i: (pt, en, desenhos[i], tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 4A no Mobilia: a 0 é o desenho do
    moveis, ou o de hoje no armário de aço, na caixa de papelão, no baú de pé de cama e no armário de bombeiro)."""
    return {
        "caldeirao_basculante": variantes_do_caldeirao(g),
        "plataforma_de_manutencao": variantes_da_plataforma(g),
        "console_de_radar": variantes_do_console(g),
        "esteira_rolante_plana": variantes_da_passarela(g),
        "maquina_de_embalar_malas": variantes_da_maquina(g),
        "guarda_volumes": variantes_do_guarda_volumes(g),
        "torre_de_perfumes": variantes_da_torre(g),
        "expositor_de_revistas": variantes_do_expositor(g),
        "cabine_de_imigracao": variantes_da_cabine(g),
        "macaco_de_aviao": variantes_do_macaco(g),
        "medidor_de_bagagem": variantes_do_medidor(g),
        "mochila": variantes_da_mochila(g),
        "reator_de_agitacao": variantes_do_reator(g),
        "ensacadeira": variantes_da_ensacadeira(g),
        "banco_de_baterias": variantes_das_baterias(g),
        "banco_de_vestiario": variantes_do_banco(g),
        "miudos_dos_silos": variantes_dos_miudos(g),
        "lixeira_de_coleta_seletiva": variantes_da_lixeira(g),
        # as de hoje: o oliva do soldado no armário de aço (a base 6), a caixa despachada, o baú de madeira crua e o vestiário da fábrica
        "armario_de_aco": [lambda: _armario_oliva(g), lambda: _armario_oliva(g, "aberto"), lambda: _armario_oliva(g, "arrombado")],
        "caixa_de_papelao": [lambda j=j: _caixa_despachada(g, j) for j in ("corda", "barbante", "fita", "filme", "rasgada")],
        "bau_de_pe_de_cama": [("d3s_oliva", "d34_madeira_crua")],
        "armario_de_bombeiro": [lambda: _armario_do_vestiario(g, "cinza"), lambda: _armario_do_vestiario(g, "bege"),
                                lambda: _armario_do_vestiario(g, "cinza", True), lambda: _armario_do_vestiario(g, "bege", True)],
    }
