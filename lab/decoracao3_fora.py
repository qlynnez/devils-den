# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FAMÍLIA D-fora (a frente 1F da onda 1, 18/10/2026; o plano: docs/design/estudos/decoracao3/plano-onda1.md, 4.4): os
móveis da 1F, que o lab/gera_decoracao.py junta ao MOVEIS dele (moveis, variantes), as texturas dela, que o lab/gera_texturas_decoracao.py
junta ao MATERIAIS (materiais), e o desenho do ARMÁRIO DE ARMAS ABERTO, que o gerador da 1D lê (abertos). Os materiais da família levam o
prefixo "d3f_". Só a 1F mexe aqui.

O pedido do dono (17/10/2026): "latas no chão, garrafas plásticas no chão que não sejam meros pixels, mas que sejam realmente um objeto muito
pequeno no chão, mas que seja um objeto distinguível", e os jornais jogados nas ruas; a resposta 2 (18/10/2026): o armário de armas aberto
mostra as armas; a resposta 5: o carrinho de bebê vazio. Tudo o mais é proposta do agente: as medidas, as cores, as variantes.

*** O QUE TEM ***
- o TORNO MECÂNICO (o torno paralelo parado, de 1 bloco: o barramento sobre os dois pés, o cabeçote com a placa de 3 castanhas, o carro com
  a torre e os volantinhos, a contraponta, a bandeja de cavaco): 6 variantes (o verde-máquina e o cinza-azulado; sem a manivela com a
  bandeja cheia; desmontado, a placa caída e a tampa das engrenagens aberta; a peça presa; o cavaco no chão);
- a LATINHA de alumínio (3 px de diâmetro, 5,5 de alto, a borda e a faixa da cor, sem marca): 6 variantes (deitada a 0, 22,5 e 45 graus,
  de pé, amassada no meio como a ampulheta, pisada como o disco), em 6 cores; as LATAS AMASSADAS de hoje refeitas com ela (o par e o trio);
- a GARRAFA PET de verdade (3,5 px de diâmetro e 10 de comprido: o corpo, o ombro, o gargalo, a tampa da cor e o rótulo liso): o desenho
  de antes refeito e 5 variantes (os 3 corpos, as 5 cores das tampas, de pé, amassada com os vincos, sem a tampa e o fundo cortado, o grupo);
- o JORNAL: o no chão de hoje com 3 variantes (o dobrado, o amarelado, o enrugado da chuva); o ENROLADO (1, 2 e 3 rolos, o amarelo e os
  jornais na porta: 4 rolos empilhados, cada um mais amarelo que o de cima); a PILHA DE JORNAIS amarrada (inteira, rasgada, a pequena
  amarelada); as REVISTAS (em leque, empilhadas, a aberta): as colunas em blocos de cinza, as capas em blocos de cor, nenhuma letra;
- o CARRINHO DE BEBÊ, sempre vazio: 6 variantes (a capota erguida e a baixada, dobrado, sem uma roda, as 3 cores) e o tombado;
- o ARMÁRIO DE ARMAS ABERTO (abertos): as duas portas abertas, o fundo, a estante com os fuzis em pé e as caixas de munição em cima.
Os pequenos de seção redonda são duas caixas em cruz (o perfil oitavado), a de dentro um pouco mais curta (nada de duas faces no mesmo
plano: a lição duas-faces-no-mesmo-plano-piscam). As faces da latinha usam a UV dada (o atlas da textura: o lado, a tampa, o fundo).
"""
import numpy as np

# o id: (o nome em português, em inglês, se tomba, a ferramenta); a altura do formato é a do Mobilia (o Java)
IDS = {
    "torno_mecanico": ("Torno mecânico", "Lathe", False, "pickaxe"),
    "latinha": ("Latinha", "Soda can", False, "pickaxe"),
    "jornal_enrolado": ("Jornal enrolado", "Rolled newspaper", False, "axe"),
    "pilha_de_jornais": ("Pilha de jornais", "Newspaper bundle", False, "axe"),
    "revistas": ("Revistas", "Magazines", False, "axe"),
    "carrinho_de_bebe": ("Carrinho de bebê (vazio)", "Baby stroller (empty)", True, "pickaxe"),
}

# as 6 cores da latinha (o corpo, a faixa), sem marca
CORES_DA_LATA = {"vermelha": ((168, 36, 34), (232, 226, 214)), "azul": ((34, 70, 150), (200, 206, 214)),
                 "verde": ((40, 120, 60), (226, 214, 120)), "amarela": ((214, 170, 40), (150, 40, 34)),
                 "laranja": ((214, 104, 30), (240, 236, 226)), "prata": ((176, 180, 186), (60, 110, 170))}
# as cores das tampas e dos rótulos da PET (sem letra: o rótulo é liso, com a faixa clara)
CORES_DA_TAMPA = {"azul": (40, 90, 170), "branca": (226, 226, 220), "laranja": (220, 110, 36), "vermelha": (176, 40, 36),
                  "verde": (50, 130, 70)}


# ============================================================================================================ as texturas


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't'): cada função gera a de sempre e a gasta."""
    N = t.N

    def pintado(cor, lascas=(150, 150, 140)):
        """A tinta da máquina (o verde-máquina, o cinza-azulado): o metal pintado com as lascas claras nas quinas e a graxa velha."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            a = t.base(cor, r, 7)
            t.riscos(a, r, 4, 18)
            for _ in range(5 if not gasto else 9):
                y, x = r.integers(N), r.integers(N)
                a[y, x, :3] = lascas
            t.manchas(a, r, 2, (36, 34, 30), (1, 2), 0.5)
            t.poeira(a, r, 0.05)
            if gasto:
                t.manchas(a, r, 5, (112, 62, 34), (1.5, 3), 0.7)
                t.poeira(a, r, 0.12)
            return t.fim(a)
        return gerar

    def ferro_nu(nome, gasto):
        """O ferro fundido do barramento e da placa: o cinza-escuro polido nas guias, o ruivo da ferrugem (mais na gasta)."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = t.base((92, 94, 96), r, 10)
        a[6:8, :, :3] = np.clip(a[6:8, :, :3] * 1.35, 0, 255)
        t.manchas(a, r, 4 if not gasto else 9, (124, 70, 40), (1, 2.5), 0.6)
        if gasto:
            t.manchas(a, r, 4, (90, 50, 30), (1, 2), 0.6)
        return t.fim(a)

    def cavaco(nome, gasto):
        """O cavaco de aço no chão (recorte): os cachos e as espirais cinza com a ferrugem; o vazio é transparente."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = np.zeros((N, N, 4), float)
        for _ in range(14 if not gasto else 20):
            y, x = r.integers(N), r.integers(N)
            ferrugem = r.random() < (0.25 if not gasto else 0.6)
            cor = np.array((150, 84, 46) if ferrugem else (160, 164, 168), float)
            for k in range(r.integers(2, 5)):
                yy, xx = (y + (k % 2)) % N, (x + k) % N
                a[yy, xx, :3] = cor * (0.85 + 0.3 * r.random())
                a[yy, xx, 3] = 255
        return t.fim(a)

    def lata(cor, faixa):
        """A latinha (o atlas, as faces com a UV dada): o lado com o eixo em u (u 0-6, v 0-3: a borda de alumínio nas colunas 0 e 5, a faixa
        na 3, o brilho na linha 0), o lado com o eixo em v (u 8-11, v 0-6: o mesmo, de pé), a tampa (u 12-15, v 12-15: o anel, a
        abertura escura) e o fundo (u 12-15, v 8-11); o resto da cor (a UV de sempre não fica sem cor). A gasta: desbotada e empoeirada (a de
        fora); a de sempre, viva (a de dentro)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            c = np.array(cor, float)
            f = np.array(faixa, float)
            if gasto:
                cinza = c.mean()
                c = c * 0.55 + cinza * 0.25 + 40
                f = f * 0.6 + f.mean() * 0.2 + 30
            a = t.base(tuple(c), r, 6)
            prata = np.array((190, 192, 196), float)
            # o lado com o eixo em u
            a[0:3, 0, :3] = prata
            a[0:3, 5, :3] = prata
            a[0:3, 3, :3] = f
            a[0, 1:5, :3] = np.clip(a[0, 1:5, :3] * 1.3, 0, 255)
            # o lado com o eixo em v
            a[0, 8:11, :3] = prata
            a[5, 8:11, :3] = prata
            a[3, 8:11, :3] = f
            a[1:5, 8, :3] = np.clip(a[1:5, 8, :3] * 1.3, 0, 255)
            # a tampa e o fundo
            a[12:15, 12:15, :3] = prata
            a[13, 13, :3] = (40, 40, 42)
            a[12, 12:15, :3] = prata * 1.08
            a[8:11, 12:15, :3] = prata * 0.82
            a[9, 13, :3] = prata * 0.7
            if gasto:
                t.poeira(a, r, 0.18, (150, 140, 120))
                t.manchas(a, r, 2, (120, 104, 80), (1, 2), 0.4)
            return t.fim(a)
        return gerar

    def pet(cor):
        """O plástico da garrafa PET (o corpo incolor esverdeado, o verde, o azulado da água): o brilho claro na linha 13 e na coluna 8 (o
        alto da garrafa deitada, pela UV de sempre), o reflexo; a gasta embaçada, amarelada e suja de terra."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            a = t.base(cor, r, 5)
            a[13, :, :3] = np.clip(a[13, :, :3] * 1.18 + 20, 0, 255)
            a[:, 8, :3] = np.clip(a[:, 8, :3] * 1.15 + 16, 0, 255)
            a[15, :, :3] *= 0.86
            if gasto:
                t.manchas(a, r, 4, (170, 156, 110), (2, 4), 0.35)
                t.manchas(a, r, 3, (110, 96, 74), (1, 2), 0.5)
                t.poeira(a, r, 0.15, (150, 140, 120))
            return t.fim(a)
        return gerar

    def rotulo(cor):
        """O rótulo liso da PET (sem letra): a cor com a faixa clara no meio e a emenda escura."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            c = np.array(cor, float) * (0.7 if gasto else 1.0) + (30 if gasto else 0)
            a = t.base(tuple(c), r, 5)
            a[6:9, :, :3] = np.clip(a[6:9, :, :3] * 0.5 + 120, 0, 255)
            a[:, 3, :3] *= 0.75
            if gasto:
                t.manchas(a, r, 3, (150, 130, 90), (1.5, 3), 0.4)
            return t.fim(a)
        return gerar

    def jornal_rolo(amarelo):
        """O rolo de jornal (o lado): o papel claro com as colunas em blocos de cinza (nunca letra), as voltas marcadas; 'amarelo' de 0 a 3
        (cada um mais amarelo: a entrega que ninguém recolheu)."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            papel = np.array((214, 212, 204), float) * (1 - 0.18 * amarelo) + np.array((206, 182, 112), float) * 0.18 * amarelo
            a = t.base(tuple(papel), r, 6)
            for x0 in range(0, N, 4):
                a[:, x0:x0 + 2, :3] *= 0.86
            for y in range(0, N, 3):
                a[y, :, :3] *= 0.8
            if gasto or amarelo >= 2:
                t.manchas(a, r, 4 + 2 * amarelo, (186, 160, 100), (1.5, 3.5), 0.45)
            if gasto:
                t.manchas(a, r, 3, (120, 104, 80), (1, 2), 0.5)
            return t.fim(a)
        return gerar

    def jornal_lado(nome, gasto):
        """O lado da pilha de jornais: as folhas em camadas (as linhas claras e cinza), o amarelado das de baixo; a gasta molhada de chuva."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = t.base((206, 204, 194), r, 5)
        for y in range(N):
            if y % 2 == 0:
                a[y, :, :3] *= 0.88
        a[10:, :, :3] = a[10:, :, :3] * 0.85 + np.array((200, 176, 110), float) * 0.15
        if gasto:
            t.manchas(a, r, 6, (170, 150, 100), (1.5, 4), 0.5)
            t.manchas(a, r, 2, (100, 90, 72), (1, 2), 0.5)
        return t.fim(a)

    def barbante(nome, gasto):
        r = t.rng(nome + ("_g" if gasto else ""))
        a = t.base((176, 150, 104) if not gasto else (140, 122, 90), r, 12)
        for x in range(0, N, 2):
            a[:, x, :3] *= 0.85
        return t.fim(a)

    def capa(cor, figura):
        """A capa de revista sem letra: o fundo da cor, a 'foto' (um bloco de outra cor com a mancha clara) e as faixas de cor; a gasta
        desbotada e enrugada."""
        def gerar(nome, gasto):
            r = t.rng(nome + ("_g" if gasto else ""))
            a = t.base(cor, r, 6)
            a[3:12, 3:13, :3] = figura
            t.manchas(a, r, 2, (230, 214, 190), (1.5, 3), 0.6)
            a[1, 2:14, :3] = np.clip(np.array(cor, float) * 0.5 + 110, 0, 255)
            a[13:15, 2:9, :3] = np.clip(np.array(figura, float) * 0.6 + 60, 0, 255)
            if gasto:
                t.manchas(a, r, 5, (190, 176, 140), (2, 4), 0.45)
                t.poeira(a, r, 0.12)
            return t.fim(a)
        return gerar

    def miolo(nome, gasto):
        """As páginas de dentro da revista (aberta): as colunas em blocos de cinza e uma 'foto' de cor, sem letra."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = t.base((228, 226, 218), r, 5)
        for x0 in (1, 9):
            for y0 in range(1, N - 1, 4):
                a[y0:y0 + 2, x0:x0 + 6, :3] *= 0.8
        a[2:7, 9:15, :3] = (120, 150, 180)
        if gasto:
            t.manchas(a, r, 5, (196, 176, 120), (2, 4), 0.45)
        return t.fim(a)

    def roda(nome, gasto):
        """A rodinha do carrinho: a borracha preta com o cubo claro no meio."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = t.base((34, 34, 36), r, 6)
        a[6:10, 6:10, :3] = (150, 152, 156) if not gasto else (120, 104, 90)
        if gasto:
            t.poeira(a, r, 0.2, (120, 110, 96))
        return t.fim(a)

    def cesta(nome, gasto):
        """A cestinha de baixo do carrinho (recorte): a tela preta em grade, o vão transparente."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = np.zeros((N, N, 4), float)
        for y in range(N):
            for x in range(N):
                if x % 3 == 0 or y % 3 == 0:
                    a[y, x, :3] = (36, 36, 38) if not gasto else (60, 54, 48)
                    a[y, x, 3] = 255
        if gasto:
            for _ in range(3):
                y, x = r.integers(1, N - 3), r.integers(1, N - 3)
                a[y:y + 2, x:x + 3, 3] = 0
        return t.fim(a)

    def fundo_do_armario(nome, gasto):
        """O fundo de dentro do armário de armas: o verde escuro com a sombra e as marcas claras dos ganchos."""
        r = t.rng(nome + ("_g" if gasto else ""))
        a = t.base((36, 52, 40), r, 6)
        for x in range(2, N, 3):
            a[4, x, :3] = (90, 96, 88)
        if gasto:
            t.manchas(a, r, 4, (90, 54, 32), (1, 2.5), 0.6)
        return t.fim(a)

    m = {
        "d3f_torno_verde": pintado((76, 104, 84)),
        "d3f_torno_cinza": pintado((86, 100, 116), (160, 164, 166)),
        "d3f_ferro_nu": ferro_nu,
        "d3f_cavaco": cavaco,
        "d3f_aluminio": t.metal((176, 178, 182)),
        "d3f_jornal_rolo": jornal_rolo(0),
        "d3f_jornal_rolo_1": jornal_rolo(1),
        "d3f_jornal_rolo_2": jornal_rolo(2),
        "d3f_jornal_rolo_3": jornal_rolo(3),
        "d3f_jornal_lado": jornal_lado,
        "d3f_barbante": barbante,
        "d3f_revista_vermelha": capa((170, 46, 52), (70, 120, 160)),
        "d3f_revista_azul": capa((40, 80, 150), (210, 170, 60)),
        "d3f_revista_amarela": capa((220, 186, 50), (160, 60, 90)),
        "d3f_revista_miolo": miolo,
        "d3f_carrinho_azul": t.tecido((40, 54, 96)),
        "d3f_carrinho_vinho": t.tecido((110, 36, 48)),
        "d3f_carrinho_cinza": t.tecido((104, 106, 112)),
        "d3f_carrinho_dentro": t.tecido((176, 170, 156)),
        "d3f_carrinho_tubo": t.metal((60, 62, 66)),
        "d3f_roda": roda,
        "d3f_cesta": cesta,
        "d3f_armario_fundo": fundo_do_armario,
        "d3f_polimero": t.plastico((44, 46, 44)),
        "d3f_coronha": t.madeira((112, 74, 44)),
        "d3f_cunhete": t.metal((84, 98, 62)),
        "d3f_pet_incolor": pet((190, 222, 214)),
        "d3f_pet_verde": pet((70, 150, 90)),
        "d3f_pet_azul": pet((150, 190, 222)),
    }
    for nome, (cor, faixa) in CORES_DA_LATA.items():
        m["d3f_lata_" + nome] = lata(cor, faixa)
    for nome, cor in CORES_DA_TAMPA.items():
        m["d3f_tampa_" + nome] = t.plastico(cor)
        m["d3f_rotulo_" + nome] = rotulo(cor)
    return m


# ============================================================================================================ os desenhos


def _cil_z(g, cx, y0, d, z0, z1, mat, rot=None, uv_lado=None, uv_topo=None, uv_n=None, uv_s=None, faces=None):
    """O cilindro DEITADO ao longo de z (o perfil oitavado: a caixa larga em x e a alta em y, esta 0,1 mais curta nas pontas)."""
    r = d / 2.0
    k = d * 0.3
    larga = g.B((cx - r, y0 + k / 2, z0), (cx + r, y0 + d - k / 2, z1), mat, faces, rot=rot)
    alta = g.B((cx - r + k / 2, y0, z0 + 0.1), (cx + r - k / 2, y0 + d, z1 - 0.1), mat, faces, rot=rot)
    if uv_lado:
        for c in (larga, alta):
            c["uvs"] = {"east": uv_lado, "west": uv_lado, "up": uv_topo or uv_lado, "down": uv_topo or uv_lado}
            if uv_n:
                c["uvs"]["north"] = uv_n
            if uv_s:
                c["uvs"]["south"] = uv_s
    return [larga, alta]


def _cil_y(g, cx, cz, d, y0, y1, mat, rot=None, uv_lado=None, uv_cima=None, uv_baixo=None):
    """O cilindro DE PÉ (o eixo em y): a caixa larga em x e a larga em z, esta 0,15 mais baixa (a borda da tampa)."""
    r = d / 2.0
    k = d * 0.3
    a = g.B((cx - r, y0, cz - r + k / 2), (cx + r, y1, cz + r - k / 2), mat, rot=rot)
    b = g.B((cx - r + k / 2, y0, cz - r), (cx + r - k / 2, y1 - 0.15, cz + r), mat, rot=rot, sem=("down",))
    if uv_lado:
        for c in (a, b):
            c["uvs"] = {"north": uv_lado, "south": uv_lado, "east": uv_lado, "west": uv_lado}
            if uv_cima:
                c["uvs"]["up"] = uv_cima
            if uv_baixo:
                c["uvs"]["down"] = uv_baixo
    return [a, b]


def _giro(angulo, cx=8, cz=8):
    return {"origin": [cx, 0, cz], "axis": "y", "angle": angulo} if angulo else None


# o atlas da latinha (u0, v0, u1, v1)
LATA_LADO_U = [0, 0, 6, 3]
LATA_LADO_V = [8, 0, 11, 6]
LATA_TAMPA = [12, 12, 15, 15]
LATA_FUNDO = [12, 8, 15, 11]


def _latinha_deitada(g, cor, cx=8, cz=8, angulo=0, y0=0):
    """A latinha deitada (3 px de diâmetro, 5,5 de comprido) com a tampa no sul."""
    return _cil_z(g, cx, y0, 3, cz - 2.75, cz + 2.75, "d3f_lata_" + cor, rot=_giro(angulo, cx, cz), uv_lado=LATA_LADO_U, uv_topo=LATA_LADO_V,
                  uv_n=LATA_FUNDO, uv_s=LATA_TAMPA)


def _latinha_de_pe(g, cor, cx=8, cz=8, y0=0):
    return _cil_y(g, cx, cz, 3, y0, y0 + 5.5, "d3f_lata_" + cor, uv_lado=LATA_LADO_V, uv_cima=LATA_TAMPA, uv_baixo=LATA_FUNDO)


def _latinha_amassada(g, cor, cx=8, cz=8, angulo=0):
    """A latinha amassada no meio (a ampulheta): as duas pontas cheias e o meio fino, deitada."""
    giro = _giro(angulo, cx, cz)
    m = "d3f_lata_" + cor
    caixas = _cil_z(g, cx, 0, 3, cz - 2.75, cz - 1.0, m, rot=giro, uv_lado=[0, 0, 2, 3], uv_topo=[8, 0, 11, 2], uv_n=LATA_FUNDO)
    caixas += _cil_z(g, cx, 0, 3, cz + 1.0, cz + 2.75, m, rot=giro, uv_lado=[4, 0, 6, 3], uv_topo=[8, 4, 11, 6], uv_s=LATA_TAMPA)
    meio = g.B((cx - 1.0, 0, cz - 1.0), (cx + 1.0, 1.6, cz + 1.0), m, rot=giro, sem=("north", "south"))
    meio["uvs"] = {"east": [2, 0, 4, 2], "west": [2, 0, 4, 2], "up": [8, 2, 10, 4], "down": [8, 2, 10, 4]}
    return caixas + [meio]


def _latinha_pisada(g, cor, cx=8, cz=8, angulo=0):
    """A latinha pisada (o disco achatado de 4 px com o aro à mostra)."""
    m = "d3f_lata_" + cor
    giro = _giro(angulo, cx, cz)
    disco = g.B((cx - 2, 0, cz - 1.6), (cx + 2, 0.8, cz + 1.6), m, rot=giro)
    disco["uvs"] = {"up": LATA_TAMPA, "down": LATA_FUNDO, "north": [0, 0, 6, 1], "south": [0, 0, 6, 1], "east": [0, 0, 6, 1], "west": [0, 0, 6, 1]}
    aro = g.B((cx - 1.6, 0, cz - 2), (cx + 1.6, 0.6, cz + 2), m, rot=giro, sem=("down",))
    aro["uvs"] = {"up": [8, 0, 11, 6], "north": [0, 0, 6, 1], "south": [0, 0, 6, 1], "east": [0, 0, 6, 1], "west": [0, 0, 6, 1]}
    return [disco, aro]


def latinha(g):
    """A latinha deitada, reta (a variante 0: a de antes do sorteio, a mais comum), vermelha."""
    return _latinha_deitada(g, "vermelha")


def latas_amassadas(g):
    """AS LATAS AMASSADAS de hoje refeitas com a latinha (o par e o trio, sem marca): uma amassada como a ampulheta, uma pisada, uma deitada."""
    return (_latinha_amassada(g, "prata", 5, 5, 22.5) + _latinha_pisada(g, "verde", 11, 11, -22.5)
            + _latinha_deitada(g, "azul", 4.5, 12, 45))


# a PET: o corpo (3,5 px), o ombro, o gargalo, a tampa e o rótulo (0,15 px por fora do corpo)
def _pet_deitada(g, corpo, tampa, cx=8, z0=3, angulo=0, comprido=7.0, rotulo=True, com_tampa=True, y0=0, d=3.5, cz=8):
    giro = _giro(angulo, cx, cz)
    r = d / 2
    m = "d3f_pet_" + corpo
    caixas = _cil_z(g, cx, y0, d, z0, z0 + comprido, m, rot=giro)
    # o ombro e o gargalo
    caixas.append(g.B((cx - r + 0.5, y0 + 0.5, z0 + comprido), (cx + r - 0.5, y0 + d - 0.5, z0 + comprido + 1.4), m, rot=giro))
    caixas.append(g.B((cx - 0.65, y0 + r - 0.65, z0 + comprido + 1.4), (cx + 0.65, y0 + r + 0.65, z0 + comprido + 2.3), m, rot=giro))
    if com_tampa:
        caixas.append(g.B((cx - 0.8, y0 + r - 0.8, z0 + comprido + 2.3), (cx + 0.8, y0 + r + 0.8, z0 + comprido + 3.0), "d3f_tampa_" + tampa, rot=giro))
    if rotulo:
        caixas.append(g.B((cx - r - 0.15, y0 + d * 0.15 - 0.15 + 0.15, z0 + 1.6), (cx + r + 0.15, y0 + d - d * 0.15 + 0.15, z0 + 4.4),
                          "d3f_rotulo_" + tampa, rot=giro, sem=("north", "south", "down")))
    return caixas


def garrafa_pet(g):
    """A GARRAFA PET refeita (a variante 0, a de antes do sorteio): deitada e girada, incolor, a tampa e o rótulo azuis."""
    return _pet_deitada(g, "incolor", "azul", angulo=22.5)


def _pet_de_pe(g, corpo, tampa, cx=8, cz=8):
    m = "d3f_pet_" + corpo
    caixas = _cil_y(g, cx, cz, 3.5, 0, 7.5, m)
    caixas.append(g.B((cx - 1.25, 7.5, cz - 1.25), (cx + 1.25, 8.9, cz + 1.25), m))
    caixas.append(g.B((cx - 0.65, 8.9, cz - 0.65), (cx + 0.65, 9.8, cz + 0.65), m))
    caixas.append(g.B((cx - 0.8, 9.8, cz - 0.8), (cx + 0.8, 10.5, cz + 0.8), "d3f_tampa_" + tampa))
    caixas.append(g.B((cx - 1.9, 2.0, cz - 1.9), (cx + 1.9, 4.8, cz + 1.9), "d3f_rotulo_" + tampa, sem=("up", "down")))
    return caixas


def _pet_amassada(g, corpo, tampa, cx=8, angulo=0):
    """A PET pisada, com os vincos: o corpo achatado (2 px) e largo, em dois gomos tortos; a tampa ainda nela."""
    giro = _giro(angulo, cx, 8)
    m = "d3f_pet_" + corpo
    return [g.B((cx - 2.3, 0, 3.2), (cx + 2.2, 1.8, 6.4), m, rot=giro),
            g.B((cx - 2.0, 0, 6.6), (cx + 2.4, 1.5, 10.0), m, rot=_giro(angulo + 22.5 if angulo < 45 else angulo - 22.5, cx, 8)),
            g.B((cx - 1.0, 0.3, 10.0), (cx + 1.0, 1.4, 11.4), m, rot=giro),
            g.B((cx - 0.6, 0.35, 11.4), (cx + 0.6, 1.35, 12.2), m, rot=giro),
            g.B((cx - 0.75, 0.3, 12.2), (cx + 0.75, 1.4, 12.9), "d3f_tampa_" + tampa, rot=giro),
            g.B((cx - 2.45, 0, 4.3), (cx + 2.35, 1.95, 5.6), "d3f_rotulo_" + tampa, rot=giro, sem=("north", "south", "down"))]


def variantes_da_pet(g):
    return [lambda: _pet_deitada(g, "verde", "branca", angulo=-22.5),
            lambda: _pet_de_pe(g, "azul", "laranja"),
            lambda: _pet_amassada(g, "incolor", "vermelha", angulo=22.5),
            lambda: _pet_deitada(g, "incolor", "verde", angulo=45, com_tampa=False, comprido=5.5, z0=4.5),
            lambda: (_pet_deitada(g, "incolor", "azul", cx=5, z0=2, angulo=22.5, cz=7)
                     + _pet_deitada(g, "verde", "laranja", cx=11.5, z0=5, angulo=-22.5, d=2.8, comprido=5.5, cz=9))]


# o jornal
def _jornal_dobrado(g, mat="jornal"):
    """O jornal dobrado ao meio e jogado (6 × 9 × 1 px, as duas metades e a dobra), girado."""
    giro = _giro(22.5)
    lados = ("north", "south", "east", "west")
    return [g.B((4.5, 0, 3.5), (11, 0.5, 12.5), mat, rot=giro),
            g.B((4.6, 0.5, 3.7), (10.8, 0.9, 12.3), mat, rot=giro, sem=("down",)),
            g.B((10.8, 0, 3.7), (11.3, 0.9, 12.3), mat, rot=giro, sem=lados[:2] + ("down",))]


def _jornal_enrugado(g):
    """O jornal enrugado da chuva (as folhas onduladas e secas em vincos: as faixas tortas uma sobre a outra)."""
    caixas = []
    for k, (x0, z0, ang) in enumerate(((2, 3, 22.5), (6, 7, -22.5), (4, 10, 0), (9, 4, 45))):
        caixas.append(g.B((x0, 0.25 * k, z0), (x0 + 5.5, 0.25 * k + 0.6, z0 + 3.5), "d3f_jornal_rolo_2", rot=_giro(ang, x0 + 2.75, z0 + 1.75)))
    return caixas


def _rolos(g, mats, posicoes):
    """Os jornais ENROLADOS (2 px de diâmetro, 8 de comprido) com a cinta de barbante: (x, y, z do meio, o giro)."""
    caixas = []
    for (cx, y0, cz, ang), mat in zip(posicoes, mats):
        giro = _giro(ang, cx, cz)
        caixas += _cil_z(g, cx, y0, 2.0, cz - 4, cz + 4, mat, rot=giro)
        caixas.append(g.B((cx - 1.15, y0 - 0.0 + 0.15, cz - 0.6), (cx + 1.15, y0 + 2.15, cz + 0.6), "d3f_barbante", rot=giro, sem=("north", "south", "down")))
    return caixas


def jornal_enrolado(g):
    """O jornal enrolado sozinho (a variante 0), deitado e girado."""
    return _rolos(g, ["d3f_jornal_rolo"], [(8, 0, 8, 22.5)])


def variantes_do_rolo(g):
    return [lambda: _rolos(g, ["d3f_jornal_rolo", "d3f_jornal_rolo_1"], [(6, 0, 7, 22.5), (10.5, 0, 9, 0)]),
            lambda: _rolos(g, ["d3f_jornal_rolo_1", "d3f_jornal_rolo_2", "d3f_jornal_rolo"], [(6.5, 0, 8, 0), (9.5, 0, 8, 0), (8, 1.9, 8, 0)]),
            # OS JORNAIS NA PORTA: 4 rolos empilhados na frente do portão, cada um mais amarelo que o de cima (o de cima o mais novo)
            lambda: _rolos(g, ["d3f_jornal_rolo_3", "d3f_jornal_rolo_3", "d3f_jornal_rolo_2", "d3f_jornal_rolo_1"],
                           [(6, 0, 8, 0), (10, 0, 8, 0), (8, 1.9, 8, 0), (8.5, 3.8, 8.5, 22.5)]),
            lambda: _rolos(g, ["d3f_jornal_rolo_2"], [(8, 0, 8, -22.5)])]


def pilha_de_jornais(g):
    """A PILHA de jornais amarrada (8 × 10 × 5 px) com o barbante em cruz por cima."""
    lados = {"north": "d3f_jornal_lado", "south": "d3f_jornal_lado", "east": "d3f_jornal_lado", "west": "d3f_jornal_lado"}
    return [g.B((4, 0, 3), (12, 5, 13), "jornal", lados),
            g.B((7.5, 0.0 + 0.1, 2.8), (8.5, 5.2, 13.2), "d3f_barbante", sem=("down",)),
            g.B((3.8, 0.1, 7.5), (12.2, 5.2, 8.5), "d3f_barbante", sem=("down",))]


def variantes_da_pilha(g):
    lados = {"north": "d3f_jornal_lado", "south": "d3f_jornal_lado", "east": "d3f_jornal_lado", "west": "d3f_jornal_lado"}

    def rasgada():
        # a pilha rasgada: a de baixo ainda amarrada pela metade, as de cima escorregadas em leque, o barbante solto
        return [g.B((4, 0, 3), (12, 3, 13), "jornal", lados),
                g.B((3, 3, 4), (10.5, 3.6, 12), "jornal", rot=_giro(22.5, 6.75, 8)),
                g.B((6, 3.6, 3.5), (13, 4.1, 11), "jornal", rot=_giro(-22.5, 9.5, 7.25)),
                g.B((1, 0, 12), (8, 0.5, 15), "jornal", rot=_giro(45, 4.5, 13.5)),
                g.B((7.5, 0.1, 2.8), (8.5, 3.2, 13.2), "d3f_barbante", sem=("down",)),
                g.B((12, 0, 9), (15, 0.3, 9.6), "d3f_barbante")]

    def pequena():
        lados_amarelos = {f: "d3f_jornal_rolo_2" for f in ("north", "south", "east", "west")}
        return [g.B((5, 0, 4), (11, 3, 12), "d3f_jornal_rolo_1", lados_amarelos, rot=_giro(22.5)),
                g.B((7.6, 0.1, 3.8), (8.4, 3.2, 12.2), "d3f_barbante", rot=_giro(22.5), sem=("down",))]
    return [rasgada, pequena]


def _revista(g, mat, x0, z0, ang, y0=0.0):
    """Uma revista fechada (5 × 7 px, 0,4 de grossa), a capa em cima e o miolo nos lados."""
    lados = {f: "d3f_revista_miolo" for f in ("north", "south", "east", "west")}
    return g.B((x0, y0, z0), (x0 + 5, y0 + 0.4, z0 + 7), mat, lados, rot=_giro(ang, x0 + 2.5, z0 + 3.5))


def revistas(g):
    """AS REVISTAS EM LEQUE (a variante 0): três revistas abertas em leque, uma por cima da outra, cada uma girada mais 22,5 graus."""
    return [_revista(g, "d3f_revista_azul", 3, 4, -22.5, 0), _revista(g, "d3f_revista_vermelha", 5, 4.5, 0, 0.4),
            _revista(g, "d3f_revista_amarela", 7, 5, 22.5, 0.8)]


def variantes_das_revistas(g):
    def empilhadas():
        return [_revista(g, "d3f_revista_vermelha", 5, 4, 0, 0), _revista(g, "d3f_revista_amarela", 5.3, 4.2, 0, 0.4),
                _revista(g, "d3f_revista_azul", 5.1, 4.5, 22.5, 0.8)]

    def aberta():
        # a revista aberta no chão: as duas páginas de dentro para cima, a lombada no meio
        return [g.B((2.5, 0, 4), (8, 0.3, 12), "d3f_revista_miolo", rot=_giro(-22.5)),
                g.B((8, 0, 4), (13.5, 0.3, 12), "d3f_revista_miolo", rot=_giro(-22.5)),
                g.B((7.8, 0, 4), (8.2, 0.5, 12), "d3f_revista_vermelha", rot=_giro(-22.5))]
    return [empilhadas, aberta]


# o carrinho de bebê: a frente no norte (o lado do pé do bebê), o empurrador atrás (z alto)
def _carrinho(g, cor, capota=True, sem_roda=False):
    tec = "d3f_carrinho_" + cor
    tubo = "d3f_carrinho_tubo"
    caixas = []
    for x0 in (1.2, 13.6):
        for z0 in (2, 11.5):
            if sem_roda and x0 < 2 and z0 < 3:
                continue
            caixas.append(g.B((x0, 0, z0), (x0 + 1.2, 3, z0 + 3), "d3f_roda"))
    # as longarinas do chassi e os eixos
    caixas += [g.B((2.4, 1.2, 3.2), (3.2, 2, 13.3), tubo), g.B((12.8, 1.2, 3.2), (13.6, 2, 13.3), tubo),
               g.B((2.4, 1.3, 3.1), (13.6, 1.9, 3.9), tubo), g.B((2.4, 1.3, 12.6), (13.6, 1.9, 13.4), tubo)]
    # a cestinha de baixo e os pés do cesto
    caixas += [g.B((4, 2, 4.5), (12, 3.6, 11.5), "d3f_cesta"),
               g.B((3.2, 2, 4), (4, 5, 4.8), tubo), g.B((12, 2, 4), (12.8, 5, 4.8), tubo),
               g.B((3.2, 2, 11), (4, 5, 11.8), tubo), g.B((12, 2, 11), (12.8, 5, 11.8), tubo)]
    # o cesto (o assento fundo), com o forro claro por dentro (a face de cima)
    caixas.append(g.B((3, 5, 3.5), (13, 9, 12), tec, {"up": "d3f_carrinho_dentro"}))
    if capota:
        caixas += [g.B((3, 9, 9.5), (13, 13.5, 12), tec), g.B((3, 12, 7), (13, 13.5, 9.5), tec),
                   g.B((3.2, 11, 6.2), (12.8, 12.3, 7), tec)]
    else:
        # a capota baixada: dobrada para trás, o rolo em cima do encosto
        caixas.append(g.B((3, 9, 10), (13, 10.6, 12.2), tec))
    # o empurrador: as duas hastes e a barra com a espuma
    caixas += [g.B((3.2, 8, 12), (4, 15, 12.8), tubo), g.B((12, 8, 12), (12.8, 15, 12.8), tubo),
               g.B((3, 14.6, 12.6), (13, 15.6, 13.6), "plastico_preto")]
    return caixas


def carrinho_de_bebe(g):
    """O CARRINHO DE BEBÊ VAZIO (a variante 0): a capota erguida, o azul-marinho."""
    return _carrinho(g, "azul")


def variantes_do_carrinho(g):
    def dobrado():
        # o carrinho dobrado e encostado no chão: o feixe das hastes e o pano enrolado, as rodas numa ponta
        tubo = "d3f_carrinho_tubo"
        return [g.B((5, 0, 2), (11, 3, 14), "d3f_carrinho_cinza"), g.B((4.5, 0, 1), (5.3, 3.6, 15), tubo),
                g.B((10.7, 0, 1), (11.5, 3.6, 15), tubo), g.B((4.5, 3, 14.2), (11.5, 3.8, 15.2), "plastico_preto"),
                g.B((3.2, 0, 0.5), (4.4, 3, 3.5), "d3f_roda"), g.B((11.6, 0, 0.5), (12.8, 3, 3.5), "d3f_roda")]
    return [lambda: _carrinho(g, "vinho", capota=False), dobrado, lambda: _carrinho(g, "azul", sem_roda=True),
            ("d3f_carrinho_azul", "d3f_carrinho_vinho"), ("d3f_carrinho_azul", "d3f_carrinho_cinza")]


# o torno: o comprido em x, a frente (o lado do operador) no norte
def _torno(g, tinta, manivela=True, bandeja_cheia=False, desmontado=False, peca=False, cavaco_no_chao=False):
    ferro = "d3f_ferro_nu"
    caixas = [
        # os dois pés: o gabinete das engrenagens debaixo do cabeçote e o pé da contraponta
        g.B((1, 0, 5), (5.5, 8, 12), tinta), g.B((11.5, 0, 6), (15, 8, 11.5), tinta),
        # a bandeja de cavaco entre os pés e o barramento de ferro fundido em cima
        g.B((5.5, 4.5, 4.5), (11.5, 5.5, 12), tinta), g.B((1, 8, 6), (15, 10.5, 10.5), ferro),
        # o cabeçote, a placa de 3 castanhas virada para o meio e as castanhas
        g.B((1, 10.5, 5.5), (6, 15, 11), tinta), g.B((6, 11, 6.5), (7, 14.5, 10), ferro),
        g.B((7, 12.4, 6.9), (7.6, 13.2, 7.7), ferro), g.B((7, 12.4, 8.9), (7.6, 13.2, 9.7), ferro), g.B((7, 13.6, 7.9), (7.6, 14.3, 8.7), ferro),
        # o carro com a torre do porta-ferramenta e os dois volantinhos na frente
        g.B((8, 10.5, 4.5), (11, 12.3, 11), tinta), g.B((9, 12.3, 7), (10.5, 13.8, 8.6), ferro),
        g.B((8.3, 9.4, 3.6), (9.5, 10.6, 4.5), ferro), g.B((10, 9.4, 3.6), (11.2, 10.6, 4.5), ferro),
        # a contraponta e o mangote
        g.B((12.5, 10.5, 6.5), (15, 13.5, 10), tinta), g.B((11.4, 11.6, 7.8), (12.5, 12.6, 8.8), ferro)]
    if manivela:
        caixas += [g.B((3, 12, 4.6), (3.8, 12.8, 5.5), ferro), g.B((3.1, 11, 4.2), (3.7, 12.8, 4.6), "plastico_preto")]
    if desmontado:
        # a tampa das engrenagens aberta (pendurada na frente do gabinete) e a placa caída no chão ao lado
        caixas += [g.B((0.4, 1, 0.6), (1.0, 7, 5), tinta), g.B((1.2, 1, 4.4), (5.2, 7, 5), "ferro_escuro"),
                   g.B((6, 0, 0.8), (9.5, 1, 3.6), ferro)]
        caixas = [c for c in caixas if not (c["de"] == [6, 11, 6.5])]
    if bandeja_cheia:
        caixas.append(g.B((5.8, 5.5, 4.8), (11.2, 6.6, 11.7), "d3f_cavaco", sem=("down",)))
    else:
        caixas.append(g.B((6.5, 5.5, 6), (9.5, 5.9, 10), "d3f_cavaco", sem=("down",)))
    if peca:
        # a peça presa entre a placa e a contraponta (a barra de aço a meio torneada)
        caixas += [g.B((7.6, 12.2, 7.8), (9.4, 13, 8.6), ferro), g.B((10.5, 12.3, 7.9), (11.4, 12.9, 8.5), "aco_cinza")]
    if cavaco_no_chao:
        caixas.append(g.B((0.5, 0, 0.5), (15.5, 0.4, 4.4), "d3f_cavaco", sem=("down", "north", "south", "east", "west")))
    return caixas


def torno_mecanico(g):
    """O TORNO MECÂNICO parado (a variante 0): o verde-máquina, a manivela, pouco cavaco na bandeja."""
    return _torno(g, "d3f_torno_verde")


def variantes_do_torno(g):
    return [("d3f_torno_verde", "d3f_torno_cinza"),
            lambda: _torno(g, "d3f_torno_verde", manivela=False, bandeja_cheia=True),
            lambda: _torno(g, "d3f_torno_verde", manivela=False, desmontado=True),
            lambda: _torno(g, "d3f_torno_cinza", peca=True),
            lambda: _torno(g, "d3f_torno_verde", bandeja_cheia=True, cavaco_no_chao=True)]


def armario_de_armas_aberto(g):
    """O ARMÁRIO DE ARMAS ABERTO (a resposta 2 do dono, 18/10/2026: "aberto ou fechado, com as armas visíveis"): o mesmo corpo do fechado
    (1 a 15 em x, de 0 a 26 em y, as costas em z = 16), as duas portas abertas a 90 graus para a frente (pelas dobradiças, fora do bloco em
    z), o fundo escuro, a estante com 4 fuzis em pé (a coronha de madeira ou de polímero, o carregador, o cano), a prateleira de cima com as
    caixas de munição; nenhuma letra. O desenho do ESTADO aberto é da 1F; o estado é da 1D, que lê este desenho no gerador dela."""
    verde = "aco_verde"
    caixas = [g.B((1, 0, 15), (15, 26, 16), verde, {"north": "d3f_armario_fundo"}),
              g.B((1, 0, 3), (1.6, 26, 15), verde, {"east": "d3f_armario_fundo"}),
              g.B((14.4, 0, 3), (15, 26, 15), verde, {"west": "d3f_armario_fundo"}),
              g.B((1.6, 0, 3), (14.4, 1.2, 15), verde, {"up": "d3f_armario_fundo"}),
              g.B((1.6, 25, 3), (14.4, 26, 15), verde, {"down": "d3f_armario_fundo"}),
              # as portas abertas (a veneziana para fora, o lado de dentro liso)
              g.B((0.4, 1, -3.3), (1, 25, 3), verde, {"west": "veneziana_verde"}),
              g.B((15, 1, -3.3), (15.6, 25, 3), verde, {"east": "veneziana_verde"}),
              # a estante dos fuzis (a barra com os encaixes) e a prateleira de cima
              g.B((1.6, 1.2, 11), (14.4, 2.2, 14.8), "madeira_escura"), g.B((1.6, 15, 12.5), (14.4, 15.8, 15), "madeira_escura"),
              g.B((1.6, 20, 7), (14.4, 20.8, 15), verde)]
    for k, x in enumerate((3.2, 6.2, 9.2, 12.2)):
        coronha = "d3f_coronha" if k % 2 == 0 else "d3f_polimero"
        caixas += [g.B((x - 0.8, 2.2, 12.2), (x + 0.8, 7.5, 13.8), coronha),
                   g.B((x - 0.6, 7.5, 12.4), (x + 0.6, 12, 13.6), "ferro_escuro"),
                   g.B((x - 0.4, 8.5, 11.2), (x + 0.4, 10.5, 12.4), "ferro_escuro"),
                   g.B((x - 0.3, 12, 12.7), (x + 0.3, 18.5, 13.3), "ferro_escuro")]
    for x0 in (2.2, 6.4, 10.6):
        caixas.append(g.B((x0, 20.8, 8), (x0 + 3.4, 23.2, 13.5), "d3f_cunhete"))
    return caixas


# ============================================================================================================ o que o gerador lê


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta; e os de antes que a 1F
    refaz no mesmo id (a garrafa PET, as latas amassadas: o mesmo nome, a mesma ferramenta)."""
    desenhos = {"torno_mecanico": torno_mecanico, "latinha": latinha, "jornal_enrolado": jornal_enrolado, "pilha_de_jornais": pilha_de_jornais,
                "revistas": revistas, "carrinho_de_bebe": carrinho_de_bebe}
    m = {i: (pt, en, (lambda f=desenhos[i]: f(g)), tomba, ferramenta) for i, (pt, en, tomba, ferramenta) in IDS.items()}
    for nome, desenho in (("garrafa_pet", garrafa_pet), ("latas_amassadas", latas_amassadas)):
        pt, en, _, tomba, ferramenta = g.MOVEIS[nome]
        m[nome] = (pt, en, (lambda f=desenho: f(g)), tomba, ferramenta)
    return m


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada lista mais 1 é o Mobilia.variantes da ficha da 1F)."""
    return {"torno_mecanico": variantes_do_torno(g),
            "latinha": [lambda: _latinha_deitada(g, "azul", angulo=22.5), lambda: _latinha_deitada(g, "verde", angulo=45),
                        lambda: _latinha_de_pe(g, "amarela"), lambda: _latinha_amassada(g, "laranja", angulo=-22.5),
                        lambda: _latinha_pisada(g, "prata", angulo=22.5)],
            "garrafa_pet": variantes_da_pet(g),
            "jornal_no_chao": [lambda: _jornal_dobrado(g), ("jornal", "d3f_jornal_rolo_2"), lambda: _jornal_enrugado(g)],
            "jornal_enrolado": variantes_do_rolo(g),
            "pilha_de_jornais": variantes_da_pilha(g),
            "revistas": variantes_das_revistas(g),
            "carrinho_de_bebe": variantes_do_carrinho(g)}


def abertos(g):
    """O desenho do ESTADO ABERTO dos guardados que a 1F desenha (o gerador da 1D lê com getattr: o id -> a função sem argumento que dá as
    caixas): o armário de armas com as armas à mostra."""
    return {"armario_de_armas": lambda: armario_de_armas_aberto(g)}
