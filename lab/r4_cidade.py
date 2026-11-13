# -*- coding: utf-8 -*-
"""Os MODELOS dos blocos da cidade da frente 4R (o lab/gera_4r.py os chama): a teresa, a escada prolongavel, a mangueira e a corda da
torre de treino, a porta giratoria e o porta-objetos, a gaiola de botijoes, a tabela de basquete, a parede da cabine da policia e o
giroflex, a rampa da pista de skate, o letreiro do posto de saude. O desenho olha para o norte; o que encosta na parede tem a parede no
sul (z = 16)."""
import math

from r4_base import B, E, F, R, bloco, deitar_x, espelhar_x, mover, rodar

# ================================================================================================= a teresa
TERESA_COR = ["teresa_lencol", "teresa_cobertor", "teresa_colchao"]


def teresa(e):
    forma, cor = e["forma"], e["cor"]
    pano = TERESA_COR[cor]
    t = {"p": pano, "n": "teresa_no", "c": "teresa_colchao", "a": "concertina_ponta"}
    z0, z1 = 14.6, 15.4
    els = []
    if forma == 0:
        # o alto: o no em volta da barra (encostado na grade da janela, no sul) e o pano descendo
        els += [B((5, 11, 13.6), (11, 15, 16), "n"), B((6.5, 0, z0), (9.5, 11, z1), "p")]
    elif forma == 1:
        # o meio: o pano do bloco e o no da emenda (o de 4 px)
        els += [B((6.5, 0, z0), (9.5, 16, z1), "p"), B((5.5, 6, 13.8), (10.5, 10, 15.8), "n")]
    elif forma == 2:
        # a ponta curta (nao chegou): o pano acaba a 3 px do pe do bloco, as pontas desfiadas
        els += [B((6.5, 4, z0), (9.5, 16, z1), "p"), B((6, 2, 14.2), (7.2, 4, 15), "p"), B((8.4, 1.5, 14.4), (9.8, 4, 15.2), "p")]
    elif forma == 3:
        # o monte no pe do muro: o resto do pano amontoado no chao, encostado
        els += [B((2, 0, 9), (9, 2.5, 16), "p"), B((7, 0, 11), (14, 2, 16), "p"), B((4, 2.5, 11), (10, 4, 15.5), "n")]
    elif forma == 4:
        # o colchao dobrado sobre a concertina (no alto do muro): a dobra por cima e as abas dos dois lados, o arame aparecendo nas pontas
        t["p"] = "teresa_colchao"
        els += [B((1, 9, 2), (15, 12, 14), "c"), B((1, 2, 1), (15, 12, 3), "c"), B((1, 2, 13), (15, 12, 15), "c"),
                E((0, 3, 4), (0.01, 11, 12), {"west": F("a"), "east": F("a")}), E((15.99, 3, 4), (16, 11, 12), {"west": F("a"), "east": F("a")})]
    else:
        # a ponta partida: o pedaco de cima rasgado no meio do bloco
        els += [B((6.5, 7, z0), (9.5, 16, z1), "p"), B((6.2, 5, 14.4), (7.6, 7, 15.2), "p"), B((8.2, 4, 14.4), (9.6, 7, 15.2), "p")]
    return "teresa_%d_%d" % (forma, cor), t, els, pano


# ================================================================================================= a escada prolongavel
def _escada(mat, x0=3, x1=13, comprimento=32, quebrada=False):
    """A escada de pe (os trilhos e os degraus a cada 4 px), do y 0 ao comprimento, no plano z 0..1,5."""
    trilho = "trilho"
    els = [B((x0, 0, 0), (x0 + 1.5, comprimento, 1.5), trilho), B((x1 - 1.5, 0, 0), (x1, comprimento, 1.5), trilho)]
    if mat == 1:
        els += [B((x0, comprimento - 2, 0), (x0 + 1.5, comprimento, 1.5), "ponta"), B((x1 - 1.5, comprimento - 2, 0), (x1, comprimento, 1.5), "ponta")]
    for y in range(3, comprimento - 1, 4):
        if quebrada and y == 15:
            els.append(B((x0 + 1.5, y, 0.25), (x0 + 4, y + 1, 1.25), "degrau"))
            continue
        els.append(B((x0 + 1.5, y, 0.25), (x1 - 1.5, y + 1, 1.25), "degrau"))
    return els


def escada(e):
    forma, mat, quebrada, duas = e["forma"], e["material"], e["quebrada"], e["duas"]
    t = {"trilho": "aluminio" if mat == 0 else "madeira_da_escada", "degrau": "aluminio" if mat == 0 else "madeira_da_escada",
         "ponta": "ponta_vermelha", "g": "ferro_escuro"}
    nome = "escada_prolongavel_%d_%d_%d_%d" % (forma, mat, int(quebrada), int(duas))
    if forma == 0:
        # encostada na parede (o sul): a escada de 2 blocos inclinada 22,5 graus, o pe no chao a ~12 px da parede, o alto encostado nela
        els = _escada(mat, quebrada=quebrada)
        mover(els, 0, 0, 2.2)
        rodar(els, "x", 22.5, (8, 0, 2.2))
        return nome, t, els, t["trilho"]
    if forma == 1:
        # no suporte da parede (a garagem): deitada de lado (o plano dela na parede), 2 blocos de comprido, nos dois ganchos
        els = []
        for k in range(2 if duas else 1):
            dz = -2.2 * k
            dy = 1.0 * k
            els += [B((0, 10 + dy, 13.4 + dz), (32, 11.5 + dy, 14.9 + dz), "trilho"), B((0, 17 + dy, 13.4 + dz), (32, 18.5 + dy, 14.9 + dz), "trilho")]
            for x in range(2, 31, 4):
                if quebrada and k == 0 and x == 14:
                    continue
                els.append(B((x, 11.5 + dy, 13.65 + dz), (x + 1, 17 + dy, 14.65 + dz), "degrau"))
        zf = 10.6 if duas else 12.8
        for x in (4, 26):
            # o gancho: o braço que sai da parede por baixo do trilho de baixo e a ponta que sobe na frente dele
            els += [B((x, 8.5, zf), (x + 2, 10, 16), "g"), B((x, 10, zf), (x + 2, 12.5 + (1 if duas else 0), zf + 0.6), "g")]
        return nome, t, els, t["trilho"]
    # caida no chao (2 blocos de comprido, ao longo de x); a dobrada tem o lance de cima torto
    els = [B((0, 0, 4), (32, 1.5, 5.5), "trilho"), B((0, 0, 10.5), (32, 1.5, 12), "trilho")]
    for x in range(2, 31, 4):
        if quebrada and x == 14:
            continue
        els.append(B((x, 0.25, 5.5), (x + 1, 1.25, 10.5), "degrau"))
    if forma == 3:
        cima = [el for el in els if el["from"][0] >= 16]
        for el in cima:
            el["rotation"] = R("y", 22.5, (16, 0, 8))
    return nome, t, els, t["trilho"]


# ================================================================================================= a mangueira e a corda da torre
def mangueira(e):
    forma, n = e["forma"], e["quantas"]
    t = {"m": "mangueira", "l": "latao", "g": "ferro_escuro"}
    xs = [(3, 7), (9, 13), (6, 10)][:n]
    zs = [5, 9, 12]
    els = []
    if forma == 3:
        # amontoada no chao do poco: as voltas achatadas
        for k in range(n):
            els += [B((2 + k, 0 + k * 1.2, 3 + k), (14 - k, 1.2 + k * 1.2, 13 - k), "m"), B((6, 0, 6), (10, 1.6, 10), "l")]
        return "mangueira_da_torre_3_%d" % n, t, els, "mangueira"
    if forma == 0:
        # o alto: a barra de ferro de lado a lado do poco, encostada no teto (o y 16 do bloco), e a mangueira dobrada por cima dela
        els.append(B((0, 14, 7), (16, 16, 9), "g"))
    for k in range(n):
        x0, x1 = xs[k]
        z = zs[k]
        y0 = 6 if forma == 2 else 0
        y1 = 14 if forma == 0 else 16
        els.append(B((x0, y0, z), (x1, y1, z + 0.8), "m"))
        if forma == 0:
            els.append(B((x0, 13, 7.5 - (k * 0.3)), (x1, 16, 8.5), "m"))
        if forma == 2:
            els.append(B((x0 + 0.5, 3, z - 0.6), (x1 - 0.5, 6, z + 1.4), "l"))
    return "mangueira_da_torre_%d_%d" % (forma, n), t, els, "mangueira"


def corda(e):
    forma, duas = e["forma"], e["duas"]
    t = {"c": "corda", "m": "mosquetao"}
    xs = [7] + ([10.5] if duas else [])
    els = []
    for x in xs:
        if forma == 0:
            # o alto: passa por cima do peitoril (do lado de dentro da janela, no sul) e desce colada na parede; o mosquetao no peitoril
            els += [E((x, 13, 13.8), (x + 2, 15, 18), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}),
                    E((x, 0, 13.8), (x + 2, 15, 15.6), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}),
                    B((x - 0.5, 12, 15.6), (x + 2.5, 15.5, 17), "m")]
        elif forma == 1:
            els.append(E((x, 0, 13.8), (x + 2, 16, 15.6), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}))
        elif forma == 2:
            # a ponta no chao: desce ate o chao e faz a curva, um resto enrolado no pe
            els += [E((x, 1.5, 13.8), (x + 2, 16, 15.6), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}),
                    E((x - 3, 0, 9), (x + 4, 1.5, 15.6), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")})]
        elif forma == 3:
            # a ponta partida no ar (desfiada)
            els += [E((x, 7, 13.8), (x + 2, 16, 15.6), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}),
                    E((x - 0.4, 5, 14), (x + 0.6, 7, 15), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")}),
                    E((x + 1.4, 5.5, 14.2), (x + 2.4, 7, 15.2), {k: F("c", tinto=True) for k in ("north", "south", "east", "west", "up", "down")})]
        else:
            # enrolada no chao: o rolo de voltas
            for k, (a, b) in enumerate(((2, 14), (3.5, 12.5), (5, 11))):
                els += [E((a, k * 0.9, a), (b, 0.9 + k * 0.9, a + 1.5), {s: F("c", tinto=True) for s in ("north", "south", "east", "west", "up", "down")}),
                        E((a, k * 0.9, b - 1.5), (b, 0.9 + k * 0.9, b), {s: F("c", tinto=True) for s in ("north", "south", "east", "west", "up", "down")}),
                        E((a, k * 0.9, a), (a + 1.5, 0.9 + k * 0.9, b), {s: F("c", tinto=True) for s in ("north", "south", "east", "west", "up", "down")}),
                        E((b - 1.5, k * 0.9, a), (b, 0.9 + k * 0.9, b), {s: F("c", tinto=True) for s in ("north", "south", "east", "west", "up", "down")})]
            break
    return "corda_de_rapel_%d_%d" % (forma, int(duas)), t, els, "corda"


# ================================================================================================= a porta giratoria
def _porta_inteira(estado):
    """A porta giratoria inteira no quadro de 32 x 48 x 32 (x: de 0 a 32 da esquerda para a direita de quem olha da rua; z: de 0, a rua, a
    32, dentro do banco; y: o tambor de 0 a 32 e a cobertura de 32 a 40): o tambor de vidro curvo dos lados (tres panos: o do meio e os
    dois a 45 graus), a base e a cobertura de inox, o eixo e as quatro folhas em X (45 graus)."""
    vidro = {0: "vidro_fume", 1: "vidro_trincado", 2: "vidro_estilhacado", 3: "vidro_fume", 4: "vidro_trincado", 5: "vidro_estilhacado"}[estado]
    inox = "inox_amassado" if estado == 5 else "inox"
    els = []
    # a base (o anel no chao) e a cobertura (o disco de cima, com a caixa do detector)
    els += [B((1, 0, 4), (31, 1, 28), inox, "nsewu"), B((4, 0, 1), (28, 1, 4), inox, "nsewu"), B((4, 0, 28), (28, 1, 31), inox, "nsewu")]
    els += [B((1, 32, 4), (31, 38, 28), inox), B((4, 32, 1), (28, 38, 4), inox), B((4, 32, 28), (28, 38, 31), inox),
            B((10, 38, 10), (22, 40, 22), inox)]
    # o tambor dos dois lados: o pano do meio (de pe, ao longo de z) e os dois de 45 graus, com o caixilho de inox em cima e embaixo
    for lado in (0, 1):
        x = 1 if lado == 0 else 30.4
        els.append(E((x, 1, 11), (x + 0.6, 32, 21), {"east": F("v"), "west": F("v")}))
        els += [B((x - 0.4, 1, 10.5), (x + 1, 32, 11.5), inox), B((x - 0.4, 1, 20.5), (x + 1, 32, 21.5), inox)]
        for frente in (0, 1):
            zc = 11 if frente == 0 else 21
            # a curva do tambor fecha para o meio (o x de dentro) indo para a frente e para o fundo
            ang = (-45 if frente == 0 else 45) * (1 if lado == 0 else -1)
            xc = x + 0.3
            el = E((xc - 0.3, 1, zc - 7.5 if frente == 0 else zc), (xc + 0.3, 32, zc if frente == 0 else zc + 7.5), {"east": F("v"), "west": F("v")},
                   R("y", ang, (xc, 16, zc)))
            els.append(el)
    if estado == 3:
        return els, vidro, inox
    # o eixo no meio e as quatro folhas em X (cada uma o pano de vidro com a moldura de inox), menos a caida e a arrombada
    els.append(B((15, 1, 15), (17, 32, 17), inox))
    for k, (dx, dz) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))):
        cx = 16 + dx * 5.5
        cz = 16 + dz * 5.5
        ang = 45 if dx * dz < 0 else -45
        if estado == 4:
            # caida para dentro: as folhas deitadas no chao do lado de dentro (o z de 16 a 32), em X
            if dz < 0:
                continue
            folha = [E((cx - 7, 1, cz - 0.5), (cx + 7, 2, cz + 0.5), {s: F("v") for s in ("up", "down", "north", "south")}),
                     B((cx - 7.5, 1, cz - 0.8), (cx - 6.5, 2.2, cz + 0.8), inox), B((cx + 6.5, 1, cz - 0.8), (cx + 7.5, 2.2, cz + 0.8), inox)]
            for el in folha:
                el["rotation"] = R("y", ang, (cx, 1, cz))
            els += folha
            continue
        torta = estado == 5 and k == 1
        folha = [E((cx - 7, 2, cz - 0.3), (cx + 7, 30, cz + 0.3), {"north": F("v"), "south": F("v")}),
                 B((cx - 7.5, 1, cz - 0.6), (cx + 7.5, 2, cz + 0.6), inox), B((cx - 7.5, 30, cz - 0.6), (cx + 7.5, 31, cz + 0.6), inox),
                 B((cx + 6.5, 2, cz - 0.6), (cx + 7.5, 30, cz + 0.6), inox)]
        for el in folha:
            el["rotation"] = R("y", ang if not torta else ang / 2, (cx, 16, cz))
        els += folha
    return els, vidro, inox


def _recortar(els, px, py, pz):
    """Os elementos da parte (px, py, pz) do quadro 2 x 3 x 2, no quadro do bloco dela: cada caixa sem giro cortada nas divisas (16 e 32);
    a girada vai para a parte do meio dela (pode passar do bloco, ate -16 e 32)."""
    saida = []
    x0, y0, z0 = 16 * px, 16 * py, 16 * pz
    for el in els:
        (a0, b0, c0), (a1, b1, c1) = el["from"], el["to"]
        if "rotation" in el:
            o = el["rotation"]["origin"]
            mx, my, mz = (a0 + a1) / 2, (b0 + b1) / 2, (c0 + c1) / 2
            if not (x0 <= mx < x0 + 16 and y0 <= my < y0 + 16 and z0 <= mz < z0 + 16):
                continue
            n = {"from": [a0 - x0, b0 - y0, c0 - z0], "to": [a1 - x0, b1 - y0, c1 - z0], "faces": el["faces"],
                 "rotation": dict(el["rotation"], origin=[o[0] - x0, o[1] - y0, o[2] - z0])}
            saida.append(n)
            continue
        f0 = [max(a0, x0), max(b0, y0), max(c0, z0)]
        f1 = [min(a1, x0 + 16), min(b1, y0 + 16), min(c1, z0 + 16)]
        if f1[0] - f0[0] < 0.005 and a1 - a0 > 0.005 or f1[1] - f0[1] < 0.005 and b1 - b0 > 0.005 or f1[2] - f0[2] < 0.005 and c1 - c0 > 0.005:
            continue
        if f0[0] > f1[0] or f0[1] > f1[1] or f0[2] > f1[2]:
            continue
        saida.append({"from": [round(f0[0] - x0, 4), round(f0[1] - y0, 4), round(f0[2] - z0, 4)],
                      "to": [round(f1[0] - x0, 4), round(f1[1] - y0, 4), round(f1[2] - z0, 4)], "faces": dict(el["faces"])})
    return saida


def porta_giratoria(e):
    parte, estado = e["parte"], e["estado"]
    px, pz, py = parte % 2, (parte // 2) % 2, parte // 4
    els, vidro, inox = _porta_inteira(estado)
    t = {"v": vidro, "inox": inox, "inox_amassado": "inox_amassado"}
    els = _recortar(els, px, py, pz)
    if not els:
        els = [B((0, 0, 0), (0.01, 0.01, 0.01), "inox", "u")]
    for el in els:
        for f in el["faces"].values():
            if f["texture"] == "#inox_amassado":
                f["texture"] = "#inox"
            if f["texture"] not in ("#v", "#inox"):
                f["texture"] = "#inox"
    t = {"v": vidro, "inox": inox}
    return "porta_giratoria_%d_%d" % (parte, estado), t, els, inox


def porta_objetos(e):
    estado = e["estado"]
    t = {"i": "inox", "d": "ferro_escuro"}
    els = [B((3, 2, 11), (13, 12, 16), "i"), B((4, 3, 10.8), (12, 11, 11), "d", "n")]
    if estado == 0:
        els += [B((4, 3, 10.4), (7.8, 11, 11), "i"), B((8.2, 3, 10.4), (12, 11, 11), "i"), B((7, 6.5, 10), (9, 7.5, 10.4), "d")]
    else:
        # aberto: as duas portinholas abertas para fora (a 90 graus), o miolo vazio
        els += [B((3.6, 3, 4.6), (4.2, 11, 10.6), "i"), B((11.8, 3, 4.6), (12.4, 11, 10.6), "i")]
    return "porta_objetos_%d" % estado, t, els, "inox"


# ================================================================================================= a gaiola de botijoes
def _botijao(x, z, deitado=False):
    if deitado:
        return [B((x, 0, z), (x + 9, 6, z + 6), "b"), B((x + 9, 1.5, z + 1.5), (x + 10, 4.5, z + 4.5), "f")]
    return [B((x + 0.5, 0, z + 0.5), (x + 5.5, 1, z + 5.5), "f"), B((x, 1, z), (x + 6, 8, z + 6), "b"), B((x + 1, 8, z + 1), (x + 5, 9, z + 5), "b"),
            B((x + 1.5, 9, z + 2.5), (x + 4.5, 10, z + 3.5), "f")]


def gaiola(e):
    parte, estado = e["parte"], e["estado"]
    t = {"g": "grade_da_gaiola", "c": "chapa_da_gaiola", "b": "botijao_azul" if parte == 0 else "botijao_cinza", "f": "ferro_escuro"}
    els = []
    tombada = estado == 4
    # o quadro: a base de chapa, os montantes de tubo nas pontas, a tela nos lados, no fundo e em cima (o tinto da cor)
    z0, z1, alto = 3, 16, 20

    def tela(de, ate, lados):
        return E(de, ate, {{"n": "north", "s": "south", "e": "east", "w": "west", "u": "up", "d": "down"}[k]: F("g", tinto=True) for k in lados})

    quadro = [B((0, 0, z0), (16, 1, z1), "c"), tela((0, 1, z1 - 0.5), (16, alto, z1), "ns"), tela((0, alto - 0.5, z0), (16, alto, z1), "ud")]
    lado_x = 0 if parte == 0 else 15.5
    quadro.append(tela((lado_x, 1, z0), (lado_x + 0.5, alto, z1), "ew"))
    for x in ((0, 1) if parte == 0 else (15, 16)):
        pass
    xm = 0 if parte == 0 else 15
    quadro += [E((xm, 0, z0), (xm + 1, alto, z0 + 1), {k: F("g", tinto=True) for k in ("north", "south", "east", "west", "up")}),
               E((xm, 0, z1 - 1), (xm + 1, alto, z1), {k: F("g", tinto=True) for k in ("north", "south", "east", "west", "up")})]
    # a porta (a frente): fechada com o cadeado; arrancada na vazia; aberta (a folha a 90 graus) na aberta
    if estado in (0, 1, 5):
        quadro.append(tela((0, 1, z0), (16, alto - 0.5, z0 + 0.5), "ns"))
        if parte == 1:
            quadro.append(B((0.5, 9, z0 - 1.5), (2.5, 12, z0), "f"))
    elif estado == 3:
        if parte == 0:
            quadro.append(tela((0, 1, z0 - 15.5), (0.5, alto - 0.5, z0), "ew"))
    # os botijoes (8 a cheia: 2 fileiras de 2 por bloco; 4 a metade; tombados na aberta e na tombada)
    bots = []
    if estado == 0:
        bots += _botijao(1.5, 4) + _botijao(8.5, 4) + _botijao(1.5, 9.5) + _botijao(8.5, 9.5)
    elif estado == 1:
        bots += _botijao(1.5, 9.5) + (_botijao(8.5, 9.5) if parte == 0 else [])
    elif estado == 3:
        bots += _botijao(1, 9.5, True) + (_botijao(3, 3.2, True) if parte == 0 else [])
    elif estado == 4:
        bots += _botijao(1, 9, True) + _botijao(5, 3, True)
    for b in bots:
        b["from"][1] += 1
        b["to"][1] += 1
    els = quadro + bots
    if estado == 5:
        # amassada: a tela de cima afundada e o montante da frente torto
        for el in els:
            if el["from"][1] >= alto - 1:
                el["from"][1] -= 3
                el["to"][1] -= 3
        els.append(E((xm, 0, z0), (xm + 1, alto - 3, z0 + 1), {k: F("g", tinto=True) for k in ("north", "south", "east", "west")}, R("z", 22.5, (xm, 0, z0))))
    if tombada:
        # tombada de frente: a gaiola de pe deitada para o norte (a porta no chao), a conta exata em volta da beira da frente
        els = [el for el in els if "rotation" not in el]
        els = deitar_x(mover(els, 0, 0, -z0), 1)
        mover(els, 0, 0, z0 + 0)
        for el in els:
            el["from"][2] += 0
        # o que passou do norte do bloco (z < -16) volta para dentro
        menor = min(min(el["from"][2], el["to"][2]) for el in els)
        if menor < -16:
            mover(els, 0, 0, -16 - menor)
    return "gaiola_de_botijoes_%d_%d" % (parte, estado), t, els, "chapa_da_gaiola"


# ================================================================================================= a tabela de basquete
TABELA_MAT = ["tabela_compensado", "tabela_acrilico", "tabela_chapa"]


def _aro(y, z0, torto=False):
    """O aro (o anel de 9 px de oito barras, de 45 em 45) saindo da tabela (z0) para o norte, no y; o suporte. O torto (dobrado para
    baixo) e o anel de quatro barras e quatro cantos, todos no giro de -22,5 em volta da beira da tabela (um giro so por elemento)."""
    els = [B((7, y - 1, z0 - 2), (9, y + 1, z0), "a")]
    cx, cz, r = 8, z0 - 6.5, 4.5
    if torto:
        anel = [B((cx - 4.5, y, cz - 4.5), (cx + 4.5, y + 1, cz - 3.5), "a"), B((cx - 4.5, y, cz + 3.5), (cx + 4.5, y + 1, cz + 4.5), "a"),
                B((cx - 4.5, y, cz - 3.5), (cx - 3.5, y + 1, cz + 3.5), "a"), B((cx + 3.5, y, cz - 3.5), (cx + 4.5, y + 1, cz + 3.5), "a")]
        return els + rodar(anel, "x", -22.5, (8, y, z0 - 2))
    for k in range(8):
        a = k * math.pi / 4
        x = cx + r * math.cos(a)
        z = cz + r * math.sin(a)
        # a barra tangente ao anel (o giro em y leva o x para o rumo da tangente)
        ang = [0, 45, 0, -45, 0, 45, 0, -45][k]
        if k % 2 == 0:
            el = B((x - 0.5, y, z - 1.8), (x + 0.5, y + 1, z + 1.8), "a") if k in (0, 4) else B((x - 1.8, y, z - 0.5), (x + 1.8, y + 1, z + 0.5), "a")
        else:
            el = B((x - 1.8, y, z - 0.5), (x + 1.8, y + 1, z + 0.5), "a", rot=R("y", ang, (x, y, z)))
        els.append(el)
    return els


def tabela(e):
    parte, estado, mat = e["parte"], e["estado"], e["material"]
    if estado == 5:
        mat = 2
    t = {"t": TABELA_MAT[mat], "a": "aro_laranja", "p": "poste_da_tabela", "r": "rede_de_corrente", "f": "ferro_escuro"}
    nome = "tabela_de_basquete_%d_%d_%d" % (parte, estado, mat)
    if estado == 4:
        # caida: o poste deitado na quadra (ao longo de z, as partes uma depois da outra) e a tabela de cara para o ceu
        if parte == 0:
            els = [B((5, 0, 5), (11, 1, 11), "f"), B((6.5, 1, 6.5), (9.5, 3, 9.5), "p"), B((6, 0, 0), (10, 4, 6), "p")]
        elif parte in (1, 2):
            els = [B((6, 0, 0), (10, 4, 16), "p")]
            if parte == 2:
                els.append(B((6.5, 0.5, 13), (9.5, 3.5, 20), "p"))
        else:
            els = [B((0, 0, 2), (16, 1.5, 14), "t"), B((5, 1.5, 6), (11, 2.5, 10), "f")] + mover(_aro(1.5, 2), 0, 0, 0)
            for el in els[2:]:
                el["from"][2] = max(-12, el["from"][2])
        return nome, t, els, "poste_da_tabela"
    if parte == 0:
        els = [B((5, 0, 5), (11, 1, 11), "f"), B((6, 0, 6), (10, 16, 10), "p")]
    elif parte == 1:
        els = [B((6, 0, 6), (10, 16, 10), "p")]
    elif parte == 2:
        # o alto: o poste ate o cotovelo e o braço para a quadra (o norte), passando 2 px para dentro do bloco da tabela
        els = [B((6, 0, 6), (10, 12, 10), "p"), B((6, 8, -2), (10, 12, 6), "p"), B((7, 4, 3), (9, 8, 5), "p")]
        if estado == 3:
            for el in els:
                el["rotation"] = R("x", -22.5, (8, 0, 8))
    else:
        # a tabela (no bloco da frente do poste): o painel encostado no braço (o sul), o aro saindo para o norte; sem rede
        els = []
        if estado != 2:
            els.append(B((0, 2, 14), (16, 14, 15), "t"))
        else:
            els += [B((0, 2, 14), (16, 5, 15), "t"), B((0, 5, 14), (5, 8, 15), "t"), B((12, 5, 14), (16, 7, 15), "t")]
        els.append(B((5, 3, 15), (11, 8, 16), "f"))
        els += _aro(3, 14, torto=estado == 1)
        if estado == 5:
            # a do presidio: a rede de corrente pendurada do aro (o pano de malha, de 4 lados)
            cx, cz = 8, 7.5
            els += [E((cx - 4, -3, cz - 4), (cx + 4, 3, cz - 3.9), {"north": F("r"), "south": F("r")}),
                    E((cx - 4, -3, cz + 3.9), (cx + 4, 3, cz + 4), {"north": F("r"), "south": F("r")}),
                    E((cx - 4, -3, cz - 4), (cx - 3.9, 3, cz + 4), {"east": F("r"), "west": F("r")}),
                    E((cx + 3.9, -3, cz - 4), (cx + 4, 3, cz + 4), {"east": F("r"), "west": F("r")})]
        if estado == 3:
            for el in els:
                if "rotation" not in el:
                    el["rotation"] = R("x", -22.5, (8, 0, 16))
    return nome, t, els, "poste_da_tabela"


# ================================================================================================= a cabine da policia e o giroflex
def cabine(e):
    forma, cor = e["forma"], e["cor"]
    t = {"c": "cabine", "f": "faixa_da_farda", "p": "porta_da_cabine", "v": "vidro_trincado", "g": "ferro_escuro", "e": "estrela_da_cabine",
         "t": "teto_da_cabine"}
    nome = "parede_da_cabine_%d" % forma
    faixa = lambda y0, y1: [E((0, y0, -0.02), (16, y1, 0), {"north": F("f", uv=(0, 0, 16, y1 - y0), tinto=True)}),
                            E((-0.02, y0, 0), (0, y1, 16), {"west": F("f", uv=(0, 0, 16, y1 - y0), tinto=True)}),
                            E((16, y0, 0), (16.02, y1, 16), {"east": F("f", uv=(0, 0, 16, y1 - y0), tinto=True)})]
    if forma == 0:
        return nome, t, [B((0, 0, 0), (16, 16, 16), "c")], "cabine"
    if forma == 1:
        return nome, t, [B((0, 0, 0), (16, 16, 16), "c")] + faixa(11, 15), "cabine"
    if forma in (2, 3):
        # a janela: o caixilho em volta do vão (de 3 a 13 em x, de 4 a 13 em y), o vidro trincado e a grade; a arrombada sem vidro e a
        # grade torta
        els = [B((0, 0, 0), (16, 4, 16), "c"), B((0, 13, 0), (16, 16, 16), "c"), B((0, 4, 0), (3, 13, 16), "c"), B((13, 4, 0), (16, 13, 16), "c")]
        if forma == 2:
            els.append(E((3, 4, 7.7), (13, 13, 8.3), {"north": F("v"), "south": F("v")}))
            for x in (5, 8, 11):
                els.append(B((x, 4, 2), (x + 1, 13, 3), "g"))
        else:
            for k, x in enumerate((5, 8, 11)):
                el = B((x, 4, 2), (x + 1, 13, 3), "g")
                if k != 1:
                    el["rotation"] = R("z", 22.5 if k == 0 else -22.5, (x + 0.5, 4, 2.5))
                els.append(el)
        return nome, t, els, "cabine"
    if forma == 4:
        # a porta de aço fechada (o batente e a folha um pouco para dentro, a maçaneta)
        return nome, t, [B((0, 0, 0), (2, 16, 16), "c"), B((14, 0, 0), (16, 16, 16), "c"), B((2, 0, 2), (14, 16, 4), "p"),
                          B((11, 7, 1.2), (12.5, 8, 2), "g")], "cabine"
    if forma == 5:
        # a porta aberta para fora: a folha a 90 graus, na dobradiça da esquerda
        return nome, t, [B((0, 0, 0), (2, 16, 16), "c"), B((14, 0, 0), (16, 16, 16), "c"), B((1, 0, -12), (3, 16, 0), "p"),
                          B((2, 0, 1), (14, 0.5, 15), "c", "u")], "cabine"
    if forma == 6:
        # o vão sem porta (o batente; a porta arrancada está no chão em frente)
        return nome, t, [B((0, 0, 0), (2, 16, 16), "c"), B((14, 0, 0), (16, 16, 16), "c"), B((2, 0, 1), (14, 0.5, 15), "c", "u")], "cabine"
    if forma == 7:
        # o letreiro: a estrela da polícia no painel em cima da porta
        return nome, t, [B((0, 0, 0), (16, 16, 16), "c"), E((1, 1, -0.6), (15, 15, 0), {"north": F("e"), "east": F("c"), "west": F("c"),
                                                                                       "up": F("c"), "down": F("c")})], "cabine"
    if forma == 8:
        # o teto (o bloco inteiro de chapa, a beira saindo 1 px)
        return nome, t, [B((0, 0, 0), (16, 16, 16), "t"), B((-1, 14, -1), (17, 16, 0), "t")], "teto_da_cabine"
    # a porta caída no chão (deitada de cara para o céu)
    return nome, t, [B((1, 0, 1), (15, 2, 15), "p"), B((3, 2, 3), (4.5, 2.6, 5), "g")], "porta_da_cabine"


def giroflex(e):
    forma = e["forma"]
    t = {"g": "ferro_escuro", "r": "lente_vermelha", "a": "lente_azul", "p": "poste_da_tabela", "c": "cabine"}
    if forma == 0:
        els = [B((2, 0, 5), (14, 2, 11), "g"), B((2.5, 2, 5.5), (8, 5, 10.5), "r"), B((8, 2, 5.5), (13.5, 5, 10.5), "a")]
    elif forma == 1:
        els = [B((2, 0, 5), (14, 2, 11), "g"), B((4, 2, 7), (6, 4, 9), "c"), B((10, 2, 7), (12, 4, 9), "c")]
    elif forma == 2:
        els = [B((2, 0, 5), (14, 6, 7), "g"), B((2.5, 0.5, 7), (8, 5.5, 10), "r"), B((8, 0.5, 7), (13.5, 5.5, 10), "a")]
        for el in els:
            el["rotation"] = R("x", -22.5, (8, 0, 6))
    else:
        # a antena parabólica pequena: o prato redondo (as peças em cruz) no mastro curto, virado para cima e para a frente
        els = [B((7, 0, 7), (9, 6, 9), "p")]
        prato = [B((4, 6, 5), (12, 7, 11), "c"), B((5, 6, 4), (11, 7, 12), "c"), B((7.5, 7, 7.5), (8.5, 10, 8.5), "g")]
        rodar(prato, "x", -22.5, (8, 6, 8))
        els += prato
    return "giroflex_%d" % forma, t, els, "ferro_escuro"


# ================================================================================================= a pista de skate
def rampa(e):
    forma, ferrugem = e["forma"], e["ferrugem"]
    t = {"c": "concreto_da_pista", "k": "coping_ferrugem" if ferrugem else "coping", "a": "areia_da_pista", "f": "ferro_escuro"}
    nome = "rampa_de_skate_%d_%d" % (forma, int(ferrugem))
    if forma == 0:
        # o quarter de baixo: a curva (o quarto de círculo de raio 16, centro no norte em cima) em degraus de 2 px, a face curva para o norte
        els = []
        for k in range(8):
            z = k * 2
            y = 16 - math.sqrt(max(0.0, 256 - (z + 2) ** 2))
            els.append(B((0, 0, z), (16, max(0.5, y), z + 2), "c"))
        return nome, t, els, "concreto_da_pista"
    if forma == 1:
        # o quarter de cima: a parede de pé com o coping (o cano de aço na beira de cima, para o norte)
        return nome, t, [B((0, 0, 14), (16, 14.5, 16), "c"), B((0, 14, 12.5), (16, 16.5, 16), "k")], "concreto_da_pista"
    if forma == 2:
        # a rampa do funbox: a placa a 22,5 graus, de 0 no norte a ~7 no sul, e o miolo em degraus
        els = [E((0, 0, 0), (16, 1.5, 16), {s: F("c") for s in ("up", "down", "east", "west", "north", "south")}, R("x", -22.5, (0, 0, 0), True))]
        for k in range(4):
            els.append(B((0, 0, 4 * k), (16, 1.5 * k + 0.5, 4 * k + 4), "c", "ewsd"))
        els.append(B((0, 0, 14), (16, 7.5, 16), "c", "sewd"))
        return nome, t, els, "concreto_da_pista"
    if forma in (3, 6):
        # o corrimão: o cano em dois pés, ao longo de x; o torto entorta no meio
        els = [B((2, 0, 7), (3.5, 9, 8.5), "k"), B((12.5, 0, 7), (14, 9, 8.5), "k"), B((0, 9, 7), (16, 10.5, 8.5), "k")]
        if forma == 6:
            els[2] = B((0, 9, 7), (8, 10.5, 8.5), "k")
            els.append(B((8, 9, 7), (16, 10.5, 8.5), "k", rot=R("z", -22.5, (8, 9.75, 7.75))))
        return nome, t, els, "coping"
    if forma == 7:
        # o corrimão arrancado: só os tocos dos pés, as chapas com os parafusos
        return nome, t, [B((1.5, 0, 6.5), (4, 0.5, 9), "f"), B((2, 0.5, 7), (3.5, 2.5, 8.5), "k"), B((12, 0, 6.5), (14.5, 0.5, 9), "f"),
                          B((12.5, 0.5, 7), (14, 1.5, 8.5), "k")], "coping"
    if forma == 4:
        # o caixote: a caixa de concreto de meio bloco com a cantoneira de aço na beira de cima da frente
        return nome, t, [B((0, 0, 0), (16, 7, 16), "c"), B((0, 6.5, -0.3), (16, 7.5, 1), "k")], "concreto_da_pista"
    if forma == 5:
        # o quarter quebrado: o pedaço da curva que ficou, a borda lascada e os cacos no chão
        return nome, t, [B((0, 0, 6), (16, 2, 16), "c"), B((0, 2, 10), (9, 6, 16), "c"), B((9, 2, 12), (16, 4, 16), "c"),
                          B((2, 0, 1), (6, 2, 4), "c"), B((10, 0, 2), (13, 1.5, 5), "c"), B((0, 8, 14), (6, 9, 16), "k")], "concreto_da_pista"
    # a areia no pé da curva (a camada com as ondas do vento)
    return nome, t, [B((0, 0, 0), (16, 1, 16), "a"), B((0, 1, 9), (16, 2, 16), "a"), B((2, 2, 13), (14, 2.5, 16), "a")], "areia_da_pista"


# ================================================================================================= o letreiro do posto de saude
def letreiro(e):
    parte, estado = e["parte"], e["estado"]
    t = {"l": "letreiro_posto_%d_%d" % (parte, estado), "b": "painel_branco"}
    els = [E((0, 0, 0), (16, 16, 16), {"north": F("l"), "south": F("b"), "east": F("b"), "west": F("b"), "up": F("b"), "down": F("b")})]
    return "letreiro_do_posto_%d_%d" % (parte, estado), t, els, "painel_branco"


def modelos():
    bloco("teresa", {"forma": range(6), "cor": range(3)}, teresa)
    bloco("escada_prolongavel", {"forma": range(4), "material": range(2), "quebrada": (False, True), "duas": (False, True)}, escada)
    bloco("mangueira_da_torre", {"forma": range(4), "quantas": range(1, 4)}, mangueira)
    bloco("corda_de_rapel", {"forma": range(5), "cor": range(3), "duas": (False, True)}, corda)
    bloco("porta_giratoria", {"parte": range(12), "estado": range(6)}, porta_giratoria, item_de="porta_giratoria_0_0")
    bloco("porta_objetos", {"estado": range(2)}, porta_objetos)
    bloco("gaiola_de_botijoes", {"parte": range(2), "estado": range(6), "cor": range(3)}, gaiola)
    bloco("tabela_de_basquete", {"parte": range(4), "estado": range(6), "material": range(3)}, tabela, item_de="tabela_de_basquete_3_0_0")
    bloco("parede_da_cabine", {"forma": range(10), "cor": range(4)}, cabine)
    bloco("giroflex", {"forma": range(4)}, giroflex)
    bloco("rampa_de_skate", {"forma": range(9), "ferrugem": (False, True)}, rampa)
    bloco("letreiro_do_posto", {"parte": range(2), "estado": range(2)}, letreiro)
