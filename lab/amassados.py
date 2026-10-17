# -*- coding: utf-8 -*-
"""OS AMASSADOS dos veículos (ajuste do M4a; o dono, 06/10/2026: "melhorar a física das batidas, dos
amassados e das variações de amassados"). Usado por lab/gera_carros.py, depois do modelo pronto.

Cinco ZONAS: "frente", "traseira", "teto", "lado_e" (-X) e "lado_d" (+X). Cada zona tem a forma normal (0)
e as amassadas; o jogo mostra uma forma por zona (a ficha guarda 3 bits por zona: Amassado.java, no mod Carros):

    frente, traseira: 0 normal, 1 leve, 2 parede, 3 quina_e, 4 quina_d, 5 poste (só a frente)
    teto:             0 normal, 1 leve, 2 afundado, 3 teto_e, 4 teto_d
    lado_e, lado_d:   0 normal, 1 leve, 2 pesada_frente, 3 pesada_tras, 4 raspada

Como as formas nascem, automaticamente, dos cubos da zona normal:
1. ZONEAR: os 4 carros do começo (hatch, sedã, picape, van) são cortados nas divisas das zonas (as regiões
   de PARAMS); os de lab/veiculos/ já vêm com zona= em cada cubo de lataria;
2. CORTES NATURAIS: as linhas de dobra (o capô em 3 fatias e na crista, a ponta de trás em 3 fatias, o teto
   em 2x2);
3. as RECEITAS movem e giram as MESMAS peças (a peça do mesmo tamanho reaproveita a caixa de UV da normal:
   "uv_de"); só as finas são aparadas; as marcas (o vinco, a mossa, a tinta raspada, o farol quebrado) vêm em
   ADESIVOS, planos a 0,1 pixel da face;
4. cada forma vira um grupo "<pai>__<zona>_<forma>", filho do grupo da peça (a porta amassada continua
   abrindo com a porta); as formas amassadas nascem escondidas.
A FRENTE RETA (o ônibus, os caminhões, o bombeiro: FRENTE_RETA; o dono, 07/10/2026) tem as mesmas oito formas da
frente, mas sem recuo: frente_reta() quebra o que se vê (o para-choque pendurado, caído ou dobrado, os faróis, o
para-brisa, a grade arrancada com o radiador à mostra, a chapa rasgada do ônibus); o que ela solta para fora da
ponta vai para a caixa da colisão do jogo (avanco_da_frente, pelo lab/tipos_java.py).
A rotação de um cubo (as chapas dobradas) vai no .bbmodel como o Blockbench guarda ("rotation" e "origin",
graus, ordem ZYX); o jogo faz do cubo girado uma sub-parte (ModeloDoCarro). O desenho veio do estudo de
06/10/2026 (os protótipos testaram as contas). Os números são proposta do agente.
"""
import copy
import math
import zlib

import numpy as np

INF = 1e9
ZONAS = ("frente", "traseira", "teto", "lado_e", "lado_d")
FORMAS = {
    "frente": ("normal", "leve", "parede", "quina_e", "quina_d", "poste", "leve_b", "parede_b"),
    "traseira": ("normal", "leve", "parede", "quina_e", "quina_d", "leve_b", "parede_b"),
    "teto": ("normal", "leve", "afundado", "teto_e", "teto_d", "leve_b"),
    "lado_e": ("normal", "leve", "pesada_frente", "pesada_tras", "raspada", "leve_b", "raspada_b"),
    "lado_d": ("normal", "leve", "pesada_frente", "pesada_tras", "raspada", "leve_b", "raspada_b"),
}
# as formas "_b": a segunda tomada das mais comuns (a mesma receita, outros sorteios e outros números), para
# dois carros com a "frente leve" não ficarem iguais ([[nada-com-cara-de-padrao]]; a revisão de 06/10/2026)
# o recuo (pixels) da ponta batida: (o canto esquerdo, o meio, o canto direito); o Amassado.RECUO do Java
# os veiculos compridos (o onibus, os caminhoes, o bombeiro): no bau alto a batida da traseira quase nao aparece, e
# cada forma custa textura. A traseira nao amassa e o teto fica leve (proposta do agente, a revisao de 06/10/2026).
# ⛑ 07/10/2026 — a FRENTE deles tambem nao amassava (na frente chata, a linha da batida quase nao aparece); o dono:
# "seria interessante acrescentar detalhes como o para-choque caido, o vidro estourado ou o motor/radiador expostos".
# Agora a frente tem as oito formas, sem recuo (FRENTE_RETA, frente_reta). O TipoDeCarro.formas do jogo diz o mesmo.
# o caminhão militar (M4A4, 15/10/2026) tem a cabine avançada dos caminhões (lab/veiculos/_caminhao.py): a mesma frente reta
# o caminhão de lixo (a atualização de variação, 17/10/2026): a mesma cabine avançada, a mesma frente reta
FRENTE_RETA = ("onibus", "caminhao_bau", "caminhao_tanque", "caminhao_aberto", "basculante", "bombeiro", "caminhao_militar", "caminhao_de_lixo")
SO_LADOS = {"traseira": ("normal",), "teto": ("normal", "leve", "leve_b")}
PERMITIDAS = {n: SO_LADOS for n in FRENTE_RETA}
RECUO = {"leve": (1, 1, 1), "parede": (4, 4, 4), "quina_e": (6, 3, 1), "quina_d": (1, 3, 6), "poste": (2, 7, 2),
         "leve_b": (1, 1, 1), "parede_b": (3, 5, 4)}
# o adesivo fica a 0,3 pixel da face: a 0,1, a profundidade briga com a face a partir de uns 72 blocos (a revisão
# de 06/10/2026; o carro se desenha até 128)
ADESIVO = 0.3
# AS FORMAS DOS AVIÕES (M4A2a, 08/10/2026; lab/veiculos/_aviao.py, forma_propria): por papel da seção, os nomes das formas de
# cada zona, na ordem do índice (o mesmo Amassado de 3 bits por zona). O AmassadoDoAviao.java tem os índices; o
# AvioesBaseTest lê esta tabela e confere os dois (a forma 0 é sempre a normal). Proposta do agente.
FORMAS_AVIAO = {
    "fuselagem": {"frente": ("normal", "ruptura"), "traseira": ("normal", "ruptura"), "teto": ("normal", "afundado", "sem_coroa"),
                  "lado_e": ("normal", "mossa", "raspado"), "lado_d": ("normal", "mossa", "raspado")},
    "nariz": {"frente": ("normal", "radome_rachado", "radome_arrancado", "cabine_estourada"), "traseira": ("normal", "ruptura"),
              "teto": ("normal", "afundado", "sem_coroa"), "lado_e": ("normal",), "lado_d": ("normal",)},
    "cauda": {"frente": ("normal", "ruptura"), "traseira": ("normal", "cone_arrancado", "toque_de_cauda"), "teto": ("normal",),
              "lado_e": ("normal", "mossa", "raspado"), "lado_d": ("normal", "mossa", "raspado")},
    "deriva": {"frente": ("normal", "bordo_amassado"), "traseira": ("normal", "leme_caido"), "teto": ("normal", "topo_partido"),
               "lado_e": ("normal",), "lado_d": ("normal",)},
    "asa_int": {"frente": ("normal", "bordo_amassado"), "traseira": ("normal", "flap_pendurado", "flap_faltando", "flap_pendurado_avesso"), "teto": ("normal",),
                "lado_e": ("normal", "ruptura"), "lado_d": ("normal", "raiz_rasgada")},
    "asa_ext": {"frente": ("normal", "bordo_amassado"), "traseira": ("normal", "flap_pendurado", "flap_faltando", "flap_pendurado_avesso"), "teto": ("normal",),
                "lado_e": ("normal", "ponta_arrancada", "ponta_torta"), "lado_d": ("normal", "ruptura")},
    "profundor": {"frente": ("normal", "bordo_amassado"), "traseira": ("normal", "flap_pendurado", "flap_faltando", "flap_pendurado_avesso"), "teto": ("normal",),
                  "lado_e": ("normal", "ponta_arrancada", "ponta_torta"), "lado_d": ("normal", "raiz_rasgada")},
    "motor": {"frente": ("normal", "bocal_amassado"), "traseira": ("normal", "escape_amassado"), "teto": ("normal", "pilone_torto"),
              "lado_e": ("normal", "carenagem_aberta", "carenagem_faltando"), "lado_d": ("normal", "carenagem_aberta", "carenagem_faltando")},
}

# as divisas das zonas dos 4 carros do começo (pixels): zF a dobradiça da porta, zR o fim do lado, yc a
# cintura (o chão da cabine), ycT o alto da zona de trás, ycL o alto do lado, yT onde começa a faixa do teto,
# zPB onde o capô encontra o para-brisa, fatias os cortes da ponta em x, folga a placa atrás do painel do lado
PARAMS = {
    "hatch": dict(zF=-7, zR=8, yc=13, ycT=13, ycL=13, yT=18, zPB=-9, fatias=(-4, 4), folga=2),
    "seda": dict(zF=-9, zR=18, yc=13, ycT=14, ycL=13, yT=18, zPB=-11, fatias=(-4, 4), folga=2),
    "picape": dict(zF=-12, zR=4, yc=13, ycT=18, ycL=13, yT=19, zPB=-14, fatias=(-5, 5), folga=2),
    "van": dict(zF=-26, zR=15, yc=12, ycT=29, ycL=24, yT=28, zPB=-28, fatias=(-5, 5), folga=2),
}


def tamanho(c):
    return [abs(c["ate"][i] - c["de"][i]) for i in range(3)]


# ------------------------------------------------------------------------------- as regiões e o zonear


class Regiao:
    def __init__(self, x0=-INF, x1=INF, y0=-INF, y1=INF, z0=-INF, z1=INF):
        self.lim = [(x0, x1), (y0, y1), (z0, z1)]

    def sobrepoe(self, c, menos=None):
        for i in range(3):
            if i == menos:
                continue
            a0, a1 = c["de"][i], c["ate"][i]
            b0, b1 = self.lim[i]
            if a0 == a1:
                if not (b0 < a0 < b1):
                    return False
            elif max(a0, b0) >= min(a1, b1):
                return False
        return True

    def contem(self, c):
        return all(self.lim[i][0] <= (c["de"][i] + c["ate"][i]) / 2 < self.lim[i][1] for i in range(3))


def regioes(p, meio):
    xl = meio - 1 - p["folga"]
    return {
        "teto": Regiao(y0=p["yT"]),
        "frente": Regiao(z1=p["zF"], y1=p["yc"]),
        "traseira": Regiao(z0=p["zR"], y1=p["ycT"]),
        "lado_e": Regiao(x1=-xl, z0=p["zF"], z1=p["zR"], y1=p["ycL"]),
        "lado_d": Regiao(x0=xl, z0=p["zF"], z1=p["zR"], y1=p["ycL"]),
    }


def so_interior(c):
    return all(f == "interior" for f in c["faces"].values())


def cortar(c, eixo, v):
    """Corta o cubo no plano eixo = v (os dois pedaços lembram o corte: sem a junta da lataria ali)."""
    if not (c["de"][eixo] + 1e-6 < v < c["ate"][eixo] - 1e-6):
        return [c]
    a, b = copy.deepcopy(c), copy.deepcopy(c)
    a["ate"][eixo] = v
    b["de"][eixo] = v
    a.setdefault("cortes", []).append((eixo, v))
    b.setdefault("cortes", []).append((eixo, v))
    # as faces novas, no corte: a lataria lisa (sem a grade, os faróis e os decalques da face de fora)
    for pedaco, face in ((a, ("l", "c", "s")[eixo]), (b, ("o", "b", "n")[eixo])):
        mat = pedaco["faces"][face].split("+")[0]
        pedaco["faces"][face] = "pintura" if mat in ("frente", "traseira", "traseira_alta") else mat
    return [a, b]


def de_acessorio(m, gr):
    """O grupo é de um acessório (ele ou um grupo de cima dele é um extra_*)? A carga embutida da atualização de variação (17/10/2026:
    lab/veiculos/_carga_no_carro.py, a bicicleta do teto e a moto da caçamba) tem os grupos dela debaixo do extra_: não amassa nem conta
    nas medidas da lataria, como os acessórios de antes."""
    while gr and gr != "carro":
        if gr.startswith("extra_"):
            return True
        gr = m.pais.get(gr, "carro")
    return False


def zonear(m, p, meio):
    """Os 4 carros do começo: corta os cubos nas divisas das regiões e marca a zona de cada pedaço."""
    rs = regioes(p, meio)
    saida = []
    for c in m.cubos:
        if c["grupo"] in ("rodas", "aros") or de_acessorio(m, c["grupo"]):
            c["zona"] = None
            saida.append(c)
            continue
        pedacos = [c]
        mudou = True
        while mudou:
            mudou = False
            novos = []
            for pp in pedacos:
                feito = False
                for zona, r in rs.items():
                    if so_interior(pp) and zona != "teto":
                        continue
                    for eixo in range(3):
                        for v in r.lim[eixo]:
                            if abs(v) < INF and pp["de"][eixo] < v < pp["ate"][eixo] and r.sobrepoe(pp, menos=eixo):
                                novos.extend(cortar(pp, eixo, v))
                                feito = mudou = True
                                break
                        if feito:
                            break
                    if feito:
                        break
                if not feito:
                    novos.append(pp)
            pedacos = novos
        for pp in pedacos:
            pp["zona"] = None
            for zona, r in rs.items():
                if so_interior(pp) and zona != "teto":
                    continue
                if r.contem(pp):
                    pp["zona"] = zona
                    break
            saida.append(pp)
    m.cubos = saida
    nomes_unicos(m)


def nomes_unicos(m):
    vistos = {}
    for c in m.cubos:
        n = vistos.get(c["nome"], 0)
        vistos[c["nome"]] = n + 1
        if n:
            c["nome"] = f"{c['nome']}_p{n}"


def params_das_zonas(m, meio):
    """As divisas de um veículo de lab/veiculos/ (zona= marcada à mão), tiradas da caixa de cada zona."""
    def caixa(z):
        cs = [c for c in m.cubos if c.get("zona") == z]
        if not cs:
            return None
        return ([min(c["de"][i] for c in cs) for i in range(3)], [max(c["ate"][i] for c in cs) for i in range(3)])
    f, t, te, le = caixa("frente"), caixa("traseira"), caixa("teto"), caixa("lado_e") or caixa("lado_d")
    zmin = min(c["de"][2] for c in m.cubos)
    zmax = max(c["ate"][2] for c in m.cubos)
    ymax = max(c["ate"][1] for c in m.cubos if not de_acessorio(m, c["grupo"]))
    zF = f[1][2] if f else zmin + (zmax - zmin) * 0.2
    zR = t[0][2] if t else zmax - (zmax - zmin) * 0.2
    yc = f[1][1] if f else 13
    # yL0: onde o painel do lado começa (o caminhão tem o lado da cabine de y 17 para cima: a mossa vai nele)
    return dict(zF=zF, zR=zR, yc=yc, ycT=(t[1][1] if t else yc), ycL=(le[1][1] if le else yc), yT=(te[0][1] if te else ymax - 4),
                zPB=zF - 2, fatias=(-round(meio / 3), round(meio / 3)), folga=2, yL0=(le[0][1] if le else 3))


# ------------------------------------------------------------------------------- as classes das peças


def classe(c):
    w, h, d = tamanho(c)
    mats = set(f.split("+")[0] for f in c["faces"].values())
    if mats == {"vidro"}:
        return "vidro"
    # o para-choque: de plástico, ou o que o veículo chama assim (o da picape dupla tem a ponta de aço); a placa,
    # presa nele, vai junto
    if mats == {"plastico"} or c["nome"].startswith("para_choque") or c["nome"] == "placa":
        return "parachoque"
    if mats <= {"chassi", "nada"}:
        return "chassi"
    if so_interior(c):
        return "interior"
    if w <= 1:
        return "lateral"
    if h <= 1:
        return "placa_deitada"
    if d <= 1:
        return "placa_em_pe"
    return "bloco"


def cortes_naturais(m, p, meio):
    """Corta, na geometria NORMAL, as linhas onde as variantes dobram: o corpo da frente e o de trás em 3
    fatias; a camada de cima da frente (o capô) até o para-brisa, cortada na crista (45%) se tiver 10 px ou
    mais; a tampa deitada de trás (o sedã) do mesmo jeito; o teto em 2x2."""
    xs = p["fatias"]
    novos = []
    # os trens (M4A1b) têm a frente própria (m.frente_propria) e as pontas sem as formas dos carros: sem os cortes da
    # ponta, que só multiplicariam os cubos (m.cortes_da_ponta = False; os outros veículos não mudam)
    pontas = getattr(m, "cortes_da_ponta", True)
    for c in m.cubos:
        z = c.get("zona")
        pedacos = [c]
        cl = classe(c)
        if pontas and z in ("frente", "traseira") and cl == "bloco":
            for x in xs:
                pedacos = [q for pp in pedacos for q in cortar(pp, 0, x)]
            if z == "frente" and c["ate"][1] > p["yc"] - 1:
                pedacos = [q for pp in pedacos for q in cortar(pp, 1, p["yc"] - 1)]
                fora = []
                for pp in pedacos:
                    if pp["de"][1] >= p["yc"] - 1:
                        ps = cortar(pp, 2, p["zPB"])
                        if len(ps) == 2 or ps[0]["ate"][2] <= p["zPB"]:
                            capo = ps[0]
                            L = capo["ate"][2] - capo["de"][2]
                            if L >= 10:
                                ps = cortar(capo, 2, capo["de"][2] + round(L * 0.45)) + ps[1:]
                        for q in ps:
                            q["capo"] = q["ate"][2] <= p["zPB"]
                        fora.extend(ps)
                    else:
                        fora.append(pp)
                pedacos = fora
        if pontas and z == "traseira" and cl == "placa_deitada":
            for x in xs:
                pedacos = [q for pp in pedacos for q in cortar(pp, 0, x)]
            fora = []
            for pp in pedacos:
                L = pp["ate"][2] - pp["de"][2]
                fora.extend(cortar(pp, 2, pp["ate"][2] - round(L * 0.45)) if L >= 10 else [pp])
            for q in fora:
                q["capo"] = True
            pedacos = fora
        if z == "teto" and cl in ("placa_deitada", "bloco") and not so_interior(c) and c["de"][1] >= p["yT"] and \
                c["ate"][0] - c["de"][0] > 10:
            pedacos = [q for pp in pedacos for q in cortar(pp, 0, 0)]
            zm = round((c["de"][2] + c["ate"][2]) / 2)
            pedacos = [q for pp in pedacos for q in cortar(pp, 2, zm)]
        for q in pedacos:
            q.setdefault("capo", False)
        novos.extend(pedacos)
    m.cubos = novos
    nomes_unicos(m)


# ------------------------------------------------------------------------------- girar e espelhar


def girar(c, pivo, rx=0.0, ry=0.0, rz=0.0):
    """Graus, como o Blockbench guarda (mão direita, ordem ZYX, em volta do pivô, no espaço do gerador)."""
    c["rot"] = [round(rx, 2), round(ry, 2), round(rz, 2)]
    c["pivo"] = [float(v) for v in pivo]


def ang_x(dz, dy):
    """A rotação em X que leva a ponta solta, a 'dz' do pivô, 'dy' para cima."""
    return -math.degrees(math.asin(max(-1, min(1, dy / dz))))


def ang_z(dx, dy):
    """A rotação em Z que leva a ponta, a 'dx' do pivô, 'dy' para cima."""
    return math.degrees(math.asin(max(-1, min(1, dy / dx))))


def ang_y_empurra_z(dx, dz):
    """A rotação em Y que leva a ponta, a 'dx' do pivô, 'dz' em z."""
    return -math.degrees(math.asin(max(-1, min(1, dz / dx))))


def ang_y_empurra_x(dz, dx):
    """A rotação em Y que leva a ponta, a 'dz' do pivô, 'dx' em x."""
    return math.degrees(math.asin(max(-1, min(1, dx / dz))))


def espelhar(c, eixo):
    """Espelha o cubo no plano eixo = 0 (x: o lado direito; z: a traseira). A rotação: S·R·S."""
    d = copy.deepcopy(c)
    d["de"][eixo], d["ate"][eixo] = -c["ate"][eixo], -c["de"][eixo]
    f = dict(c["faces"])
    if eixo == 0:
        f["l"], f["o"] = c["faces"]["o"], c["faces"]["l"]
    else:
        f["n"], f["s"] = c["faces"]["s"], c["faces"]["n"]
    d["faces"] = f
    if "rot" in c:
        r = list(c["rot"])
        if eixo == 0:
            r[1], r[2] = -r[1], -r[2]
        else:
            r[0], r[1] = -r[0], -r[1]
        d["rot"] = r
        d["pivo"] = list(c["pivo"])
        d["pivo"][eixo] = -c["pivo"][eixo]
    if "cortes" in c:
        d["cortes"] = [(e, -v if e == eixo else v) for e, v in c["cortes"]]
    if "desloc" in c:
        d["desloc"] = list(c["desloc"])
        d["desloc"][eixo] = -c["desloc"][eixo]
    if "fonte" in c:
        f0 = c["fonte"]
        de0, ate0 = list(f0["de"]), list(f0["ate"])
        de0[eixo], ate0[eixo] = -f0["ate"][eixo], -f0["de"][eixo]
        d["fonte"] = dict(f0, de=de0, ate=ate0)
    if c.get("classe") == "adesivo" and "dano" in c:
        a = c["dano"].get("adesivo")
        if eixo == 0 and a in ("l", "o"):
            d["dano"] = dict(c["dano"], adesivo="o" if a == "l" else "l")
        if eixo == 2 and a in ("n", "s"):
            d["dano"] = dict(c["dano"], adesivo="s" if a == "n" else "n")
    return d


def mover(c, eixo, dv):
    """Desloca a peça; o 'desloc' guarda quanto, para a pintura achar o pedaço dela na peça original."""
    c["de"][eixo] += dv
    c["ate"][eixo] += dv
    d = c.setdefault("desloc", [0.0, 0.0, 0.0])
    d[eixo] += dv


def adesivo(nome, sobre, face, u0, u1, v0, v1, dano, rot_de=None):
    """Um plano fino colado na face 'face' de 'sobre' (n, s, l, o, c), cobrindo [u0,u1] x [v0,v1] nas
    coordenadas do mundo (c: x e z; n/s: x e y; l/o: z e y), a ADESIVO px da face; segue a rotação de 'rot_de'."""
    if face in ("n", "s"):
        zf = sobre["de"][2] - ADESIVO if face == "n" else sobre["ate"][2] + ADESIVO
        de, ate = [u0, v0, zf], [u1, v1, zf]
    elif face in ("l", "o"):
        xf = sobre["ate"][0] + ADESIVO if face == "l" else sobre["de"][0] - ADESIVO
        de, ate = [xf, v0, u0], [xf, v1, u1]
    else:
        yf = sobre["ate"][1] + ADESIVO
        de, ate = [u0, yf, v0], [u1, yf, v1]
    a = {"nome": nome, "de": de, "ate": ate, "faces": {f: "adesivo" for f in "nslocb"}, "grupo": sobre["grupo"],
         "dano": dict(dano, adesivo=face), "classe": "adesivo", "zona": sobre.get("zona"),
         "sobre_material": sobre["faces"].get(face, "pintura")}
    if rot_de is not None and "rot" in rot_de:
        a["rot"], a["pivo"] = list(rot_de["rot"]), list(rot_de["pivo"])
    return a


# ------------------------------------------------------------------------------- as receitas


def farois_quebrados(c, dano):
    """Os faróis (ou as lanternas) da face da frente da peça, quebrados: um adesivo em cada um que cai na peça.
    Os lugares são os que gera_carros.pintar_face desenha na face inteira da peça original."""
    material = c["faces"].get("n", "").split("+")[0]
    if material not in ("frente", "traseira", "traseira_alta"):
        return []
    f = c.get("fonte", c)
    w = round(f["ate"][0] - f["de"][0])
    h = round(f["ate"][1] - f["de"][1])
    if w < 12 or h < 6:
        return []
    if material == "frente":
        L, recuo, y0, y1 = max(3, w // 6), 2, f["de"][1] + 3, f["de"][1] + 6
    elif material == "traseira":
        L, recuo, y0, y1 = max(3, w // 7), 1, f["de"][1] + 3, f["de"][1] + 6
    else:
        L, recuo, y0, y1 = max(3, w // 7), 1, f["ate"][1] - 5, f["ate"][1] - 2
    dy = c.get("desloc", [0, 0, 0])[1]
    out = []
    for k, (xa, xb) in enumerate(((f["de"][0] + recuo, f["de"][0] + recuo + L), (f["ate"][0] - recuo - L, f["ate"][0] - recuo))):
        xa, xb = max(xa, c["de"][0]), min(xb, c["ate"][0])
        if xb - xa >= 1:
            out.append(adesivo(f"{c['nome']}_farol{k}", c, "n", xa, xb, y0 + dy, y1 + dy, dict(dano, farol="quebrado")))
    return out


def base(forma):
    """A receita da forma: a "_b" é a da forma sem o "_b"."""
    return forma[:-2] if forma.endswith("_b") else forma


def ponta(pecas, forma, p, meio, rng):
    """A frente batida (a traseira entra espelhada em z: a ponta é sempre o menor z)."""
    if forma == "normal":
        return [copy.deepcopy(c) for c in pecas]
    rq = RECUO[forma]
    forma = base(forma)
    batidas = [c for c in pecas if classe(c) not in ("parachoque",)]
    if not batidas:
        return [copy.deepcopy(c) for c in pecas]
    z_ponta = min(c["de"][2] for c in batidas)
    out = []
    dano = {"zona": "ponta", "forma": forma}

    def r_em(x):
        t = (x + meio) / (2 * meio)
        return rq[0] if t < 0.36 else (rq[1] if t < 0.64 else rq[2])

    for c0 in pecas:
        c = copy.deepcopy(c0)
        c["origem"] = c0["nome"]
        cl = classe(c)
        xm = (c["de"][0] + c["ate"][0]) / 2
        r = r_em(xm)
        if cl == "parachoque":
            if forma in ("quina_e", "quina_d"):
                lado = -1 if forma == "quina_e" else 1
                mover(c, 2, min(rq))
                dx = lado * 2 * meio
                girar(c, (-lado * meio, c["de"][1], c["ate"][2]), ry=ang_y_empurra_z(dx, max(rq) - min(rq)), rz=ang_z(dx, -1.5))
            elif forma == "leve":
                lado = 1 if rng.random() < 0.5 else -1
                mover(c, 2, 1)
                girar(c, (-lado * meio, c["ate"][1], c["de"][2]), rz=ang_z(lado * 2 * meio, -2))
            elif forma == "poste":
                mover(c, 2, 2)
                a, b = cortar(c, 0, (c["de"][0] + c["ate"][0]) / 2) if c["ate"][0] - c["de"][0] > 2 else (c, None)
                if b is None:
                    out.append(c)
                    continue
                girar(a, (a["de"][0], a["de"][1], a["ate"][2]), ry=ang_y_empurra_z(a["ate"][0] - a["de"][0], 4))
                girar(b, (b["ate"][0], b["de"][1], b["ate"][2]), ry=ang_y_empurra_z(-(b["ate"][0] - b["de"][0]), 4))
                a["dano"] = dict(dano)
                b["dano"] = dict(dano)
                a["origem"] = b["origem"] = None
                out.extend([a, b])
                continue
            else:
                mover(c, 2, r)
            out.append(c)
            continue
        na_ponta = c["de"][2] <= z_ponta + 0.01
        if (cl == "bloco" and not c.get("capo")) or (cl == "placa_em_pe" and na_ponta):
            # o corpo (e a tampa de pé na ponta, a porta de trás da van): desliza para trás, do mesmo tamanho
            # (entra na lataria do meio, escondido)
            if na_ponta:
                mover(c, 2, r)
                mover(c, 1, 0.02)
                if forma != "leve" and r >= 3:
                    out.extend(farois_quebrados(c, dano))
            elif any(q["de"][2] <= z_ponta + 0.01 and abs(q["ate"][2] - c0["de"][2]) < 0.01 and q["de"][0] < c0["ate"][0]
                     and q["ate"][0] > c0["de"][0] for q in pecas):
                # o corpo logo atrás da ponta encurta na frente: a ponta, que desliza, continua sendo a face de
                # fora (a tampa da traseira do hatch, com as lanternas)
                c["de"][2] += r
                if c["ate"][2] - c["de"][2] < 0.01:
                    continue
            out.append(c)
            continue
        if c.get("capo"):
            # a chapa do capô: a da ponta desliza e levanta atrás; a de trás levanta na frente (a crista)
            if forma == "leve":
                if na_ponta:
                    # a chapa da ponta recua com a frente (senão fica 1 pixel para fora: o CarrosTest pegou)
                    mover(c, 2, r)
                else:
                    girar(c, (xm, c["de"][1], c["ate"][2]), rx=ang_x(-(c["ate"][2] - c["de"][2]), 0.8))
                    out.append(adesivo(c["nome"] + "_vinco", c, "c", c["de"][0], c["ate"][0], c["de"][2], c["de"][2] + 3,
                                       dict(dano, vinco=True), rot_de=c))
                out.append(c)
                continue
            # a tenda: a chapa de trás gira na dobradiça (o para-brisa) e levanta H na frente; a da ponta desliza
            # r e sobe da ponta até a crista (aparada no comprimento que alcança, sem furar a de trás)
            L = c["ate"][2] - c["de"][2]
            if forma in ("quina_e", "quina_d"):
                H = {6: 3.0, 3: 2.0, 1: 0.8}[r]
            elif forma == "poste":
                H = 4.0 if r >= 7 else 1.5
            else:
                # a parede: 3,5 com o recuo de 4; a parede torta ("_b"), conforme o recuo da fatia
                H = 0.7 * r + 0.7
            if na_ponta:
                atras = [q for q in pecas if q.get("capo") and q is not c0 and abs(q["de"][2] - c0["ate"][2]) < 0.01
                         and abs(q["de"][0] - c0["de"][0]) < 0.01 and abs(q["de"][1] - c0["de"][1]) < 0.01]
                mover(c, 2, r)
                if atras:
                    L2 = atras[0]["ate"][2] - atras[0]["de"][2]
                    H = min(H, L2 * 0.6)
                    crista = atras[0]["ate"][2] - math.sqrt(L2 * L2 - H * H)
                    preciso = math.hypot(max(0.5, crista - c["de"][2]), H)
                    novo = min(L, math.ceil(preciso))
                    c["ate"][2] = c["de"][2] + novo
                    girar(c, (xm, c["de"][1], c["de"][2]), rx=ang_x(novo, min(H, novo * 0.9)))
                else:
                    # o capô curto, de uma chapa só: desliza e levanta atrás
                    girar(c, (xm, c["de"][1], c["de"][2]), rx=ang_x(L, min(H, L * 0.5)))
            else:
                girar(c, (xm, c["de"][1], c["ate"][2]), rx=ang_x(-L, min(H, L * 0.6)))
            out.append(c)
            out.append(adesivo(c["nome"] + "_vinco", c, "c", c["de"][0], c["ate"][0], c["de"][2], c["ate"][2], dict(dano, vinco=True), rot_de=c))
            continue
        # as peças finas (o para-lama, a caixa de roda, o vidro, o chassi): aparadas na ponta
        novo_de = z_ponta + r
        if c["ate"][2] <= novo_de:
            continue
        if c["de"][2] < novo_de:
            c["de"][2] = novo_de
            c["dano"] = dict(dano)
            c["origem"] = None
            if cl == "vidro" and forma != "leve":
                c["dano"]["vidro"] = "estourado"
        if cl == "lateral" and forma in ("quina_e", "quina_d"):
            lado = -1 if forma == "quina_e" else 1
            if (xm < 0) == (lado < 0) and c["ate"][2] <= p["zF"] - 3 and c["ate"][2] - c["de"][2] >= 3:
                girar(c, (xm, c["de"][1], c["ate"][2]), ry=ang_y_empurra_x(c["de"][2] - c["ate"][2], -lado * 1.5))
        out.append(c)
    if forma == "leve":
        # duas mossas pequenas num lugar sorteado da frente (adesivos)
        alvos = [c for c in out if classe(c) in ("bloco", "lateral") and "rot" not in c and c.get("classe") != "adesivo"]
        for k in range(2 if alvos else 0):
            alvo = alvos[int(rng.integers(len(alvos)))]
            face = "n" if classe(alvo) == "bloco" else ("o" if alvo["de"][0] < 0 else "l")
            if face == "n":
                u = alvo["de"][0] + rng.random() * max(0.1, alvo["ate"][0] - alvo["de"][0] - 4)
                out.append(adesivo(f"{alvo['nome']}_mossa{k}", alvo, face, u, min(alvo["ate"][0], u + 4), alvo["de"][1] + 1,
                                   min(alvo["ate"][1], alvo["de"][1] + 5), dict(dano, mossa=True)))
            else:
                u = alvo["de"][2]
                out.append(adesivo(f"{alvo['nome']}_mossa{k}", alvo, face, u, min(alvo["ate"][2], u + 4), alvo["de"][1] + 1,
                                   min(alvo["ate"][1], alvo["de"][1] + 5), dict(dano, mossa=True)))
    return out


# ------------------------------------------------------------------------------- a frente reta


def _ang_ate(dx, dy, alvo):
    """A menor rotação (graus) em volta do pivô que leva o ponto (dx, dy), relativo a ele, à altura 'alvo' (relativa):
    a conta da rotação em Z, y' = dx·sen + dy·cos."""
    r = math.hypot(dx, dy)
    fi = math.atan2(dy, dx)
    a = math.asin(max(-1.0, min(1.0, alvo / r)))
    return math.degrees(min(((t + math.pi) % (2 * math.pi) - math.pi for t in (a - fi, math.pi - a - fi)), key=abs))


# A altura (pixels, acima do fundo do modelo) até onde a ponta do para-choque pendurado desce: o veículo só com os
# aros fica 1,5 px mais baixo (TipoDeCarro.fundo), e a ponta encosta 0,2 acima do asfalto dele; com os pneus, ela fica
# pendurada 1,7 acima. ⛑ 07/10/2026 (a revisão) — a ponta descia até 0,2 e, sem os pneus, entrava 1,3 px no asfalto (e
# 4,8 sem as rodas: o veículo sem rodas e o virado não soltam o para-choque, Amassado.coerente).
CHAO_DA_PONTA = 1.7


def pendurar(c, lado, cair=1.0, avanco=2.0):
    """O para-choque solto de um lado: preso na quina de cima da ponta do outro lado, a ponta 'lado' (-1 a esquerda,
    +1 a direita) cai 'cair' do caminho até o chão (1: até CHAO_DA_PONTA) e vem 'avanco' px para a frente. Devolve a
    rotação e o pivô (as tampas da ponta vão juntas)."""
    de, ate = c["de"], c["ate"]
    dx = lado * (ate[0] - de[0])
    h = ate[1] - de[1]
    pivo = (de[0] if lado > 0 else ate[0], ate[1], de[2])
    alvo = -h + cair * (h - (ate[1] - CHAO_DA_PONTA))
    rz = _ang_ate(dx, -h, alvo)
    ry = ang_y_empurra_z(dx, -avanco)
    girar(c, pivo, ry=ry, rz=rz)
    return pivo, ry, rz


def derrubar(c, lado, giro, deitar=84.0, adiante=0.5, junto=()):
    """O para-choque arrancado, no chão na frente: desce até o chão (0,15 acima, sem brigar com o asfalto), tomba
    para a frente 'deitar' graus em volta da quina de baixo da frente e gira 'giro' graus (de cima) em volta da ponta
    'lado' (a outra ponta vem para a frente com o giro positivo na ponta esquerda); 'adiante' o leva mais para a
    frente. Tombado para a frente (até 90 graus), nenhum ponto desce abaixo da quina (y' = y·cos + z·sen, com y e z >= 0). As
    peças de 'junto' (as tampas das pontas, presas nele) vão com ele, do mesmo jeito.
    ⛑ 07/10/2026 (a revisão) — com o giro de até 26 graus, a outra ponta ia a 21 px da frente do ônibus, fora da caixa
    da colisão; agora o giro é pequeno e o que passa da ponta entra na caixa (avanco_da_frente, TipoDeCarro.avanco);
    e as tampas das pontas ficavam no ar sem o para-choque."""
    desce, px = 0.15 - c["de"][1], c["de"][0] if lado < 0 else c["ate"][0]
    pivo = (px, c["de"][1] + desce, c["de"][2] - adiante)
    for q in (c, *[j for j in junto if j is not None]):
        mover(q, 1, desce)
        mover(q, 2, -adiante)
        girar(q, pivo, rx=-deitar, ry=giro)


def dobrar_v(c, fundo, x_meio=0.0):
    """A chapa dobrada em V (o poste no meio): cortada em x_meio, as duas metades giram nas pontas de fora e o meio
    entra 'fundo' px (o tamanho de cada metade fica o mesmo; a ponta de fora, no lugar). Devolve as metades."""
    if not (c["de"][0] + 0.5 < x_meio < c["ate"][0] - 0.5):
        return [c]
    a, b = cortar(c, 0, x_meio)
    girar(a, (a["de"][0], a["de"][1], a["de"][2]), ry=ang_y_empurra_z(a["ate"][0] - a["de"][0], fundo))
    girar(b, (b["ate"][0], b["de"][1], b["de"][2]), ry=ang_y_empurra_z(-(b["ate"][0] - b["de"][0]), fundo))
    return [a, b]


def recortar(c, x0, x1, y0, y1):
    """Corta a peça nos planos x0, x1, y0 e y1: (os pedaços de fora do retângulo, os de dentro)."""
    pedacos = [c]
    for eixo, v in ((0, x0), (0, x1), (1, y0), (1, y1)):
        pedacos = [q for pp in pedacos for q in cortar(pp, eixo, v)]
    dentro = [q for q in pedacos if x0 <= (q["de"][0] + q["ate"][0]) / 2 <= x1 and y0 <= (q["de"][1] + q["ate"][1]) / 2 <= y1]
    return [q for q in pedacos if all(q is not d for d in dentro)], dentro


def frente_reta(pecas, forma, m, meio):
    """A frente batida dos veículos de frente reta (FRENTE_RETA: o ônibus, os caminhões, o bombeiro). Nada recua (a
    ponta fica onde estava: a frente chata não mostra a linha da batida); quebra o que se vê de longe:
    - leve: o para-choque solto de um lado, pendurado com a ponta no chão, um farol quebrado e uma mossa;
    - leve "b": o para-choque meio caído, os dois faróis quebrados e o para-brisa trincado;
    - parede: o para-choque arrancado, no chão na frente; a grade arrancada (o radiador à mostra; no ônibus, a chapa
      de baixo rasgada, a estrutura à mostra e uma aba dobrada para fora); o para-brisa estourado, os faróis;
    - parede torta ("b"): o para-choque no chão, de outro jeito; a grade pendurada pela beira de cima (no ônibus, a
      chapa rasgada do outro lado, a aba pendurada); o para-brisa estourado, um farol;
    - quina: o para-choque pendurado do lado da quina, o farol dela, o canto do para-brisa estourado e a mossa no
      canto;
    - poste: o para-choque e a grade dobrados em V no meio (sem recuar a ponta), o para-brisa trincado embaixo.
    O sorteio é o desta forma (crc32 de "frente_reta/<tipo>/<forma>") e as marcas pintam com o sorteio de cada peça
    (dano "proprio"): a cara das outras zonas não muda. O lado do para-choque sai uma vez por tipo (crc32 de
    "frente_reta/<tipo>/lado"), e a tomada "b" usa o outro: ⛑ 07/10/2026 (a revisão) — sorteado em cada forma, ele caía
    do mesmo lado na leve e na leve "b" do baú, do basculante e do bombeiro ([[nada-com-cara-de-padrao]]). O para-choque
    pendurado ou no chão depende do chão do modelo: o jogo só mostra essas formas no veículo de rodas no chão, com os
    pneus ou os aros (Amassado.coerente). Os números são proposta do agente."""
    out = []
    for c0 in pecas:
        c = copy.deepcopy(c0)
        c["origem"] = c0["nome"]
        out.append(c)
    if forma == "normal":
        return out
    rng = np.random.default_rng(zlib.crc32(f"frente_reta/{m.nome}/{forma}".encode("utf-8")))
    lado_do_tipo = -1 if np.random.default_rng(zlib.crc32(f"frente_reta/{m.nome}/lado".encode("utf-8"))).random() < 0.5 else 1
    tomada_b = forma.endswith("_b")
    forma = base(forma)
    dano = {"zona": "ponta", "forma": forma, "proprio": True}
    onibus = m.nome == "onibus"
    bombeiro = m.nome == "bombeiro"

    def peca(nome):
        return next((c for c in out if c["nome"] == nome), None)

    def lado_ao_acaso():
        return -1 if rng.random() < 0.5 else 1

    para_choque = peca("para_choque_f")
    pontas = {s: peca("para_choque_ponta_" + ("e" if s < 0 else "d")) for s in (-1, 1)}
    vidros = [c for c in out if classe(c) == "vidro"]
    painel = peca("frente")
    # os faróis: o cubo do farol (na zona, nos caminhões; fora dela, no ônibus) ou o desenhado na frente (o bombeiro)
    fora = {c["nome"]: c for c in m.cubos if not c.get("zona")}

    def quebrar_farol(s):
        nome = "farol_e" if s < 0 else "farol_d"
        alvo = peca(nome) or fora.get(nome)
        if alvo is not None:
            out.append(adesivo(f"{nome}_quebrado", alvo, "n", alvo["de"][0], alvo["ate"][0], alvo["de"][1], alvo["ate"][1],
                               dict(dano, farol="quebrado")))
            return
        for c in [c for c in out if c["faces"].get("n", "").split("+")[0] == "frente"]:
            out.extend(a for a in farois_quebrados(c, dano) if (a["de"][0] + a["ate"][0]) / 2 * s > 0)

    def vidro(tipo, impacto=None):
        for c in vidros:
            c["dano"] = dict(dano, vidro=tipo)
            if impacto is not None:
                c["dano"]["impacto"] = impacto
            c["origem"] = None

    def marcar(c, nome, x0, x1, y0, y1, **marca):
        x0, x1 = max(x0, c["de"][0]), min(x1, c["ate"][0])
        y0, y1 = max(y0, c["de"][1]), min(y1, c["ate"][1])
        if x1 - x0 >= 2 and y1 - y0 >= 2:
            out.append(adesivo(f"{c['nome']}_{nome}", c, "n", x0, x1, y0, y1, dict(dano, **marca), rot_de=c))

    def trocar(c, novos):
        i = next(k for k, q in enumerate(out) if q is c)
        out[i:i + 1] = novos

    # a altura do para-brisa (o canto do impacto)
    yv0 = min((c["de"][1] for c in vidros), default=0)
    if forma == "leve" and not tomada_b:
        s = lado_do_tipo
        piv, ry, rz = pendurar(para_choque, s)
        if pontas[s] is not None:
            girar(pontas[s], piv, ry=ry, rz=rz)
        quebrar_farol(lado_ao_acaso())
        # a mossa: na chapa da frente (o ônibus, o bombeiro) ou na de um lado da grade (os caminhões)
        alvo = painel or peca("frente_lado_" + ("e" if rng.random() < 0.5 else "d"))
        if alvo is not None:
            u = alvo["de"][0] + 1 + rng.random() * max(0.1, alvo["ate"][0] - alvo["de"][0] - 7)
            marcar(alvo, "mossa", u, u + 5, alvo["de"][1] + 1, alvo["de"][1] + 6, mossa=True)
    elif forma == "leve":
        s = -lado_do_tipo
        piv, ry, rz = pendurar(para_choque, s, cair=0.45, avanco=1.0)
        if pontas[s] is not None:
            girar(pontas[s], piv, ry=ry, rz=rz)
        quebrar_farol(-1)
        quebrar_farol(1)
        vidro("rachado", ((rng.random() - 0.5) * meio, yv0 + 3 + rng.random() * 8))
    elif forma == "parede":
        # o para-choque deitado no chão, um pouco atravessado (cada tomada traz uma ponta para a frente), com as
        # tampas das pontas; o giro pequeno o deixa a uns 10 px da frente (a caixa da colisão o conta)
        s = lado_do_tipo
        tampas = (pontas[-1], pontas[1])
        if tomada_b:
            derrubar(para_choque, -s, s * (4 + rng.random() * 3), deitar=86.0, adiante=0.8, junto=tampas)
        else:
            derrubar(para_choque, s, -s * (2 + rng.random() * 3), deitar=88.0, adiante=0.3, junto=tampas)
        vidro("estourado", ((rng.random() - 0.5) * meio * 0.8, yv0 + 4 + rng.random() * 8))
        if tomada_b:
            quebrar_farol(lado_ao_acaso())
        else:
            quebrar_farol(-1)
            quebrar_farol(1)
        if onibus:
            # a chapa de baixo rasgada (a estrutura à mostra, estrutura_frente) e a aba da chapa dobrada para fora: de
            # baixo, tombada para a frente; na "b", do outro lado, pendurada pela beira de cima
            x0 = -12 if not tomada_b else -2
            resto, dentro = recortar(painel, x0, x0 + 14, 5, 11)
            aba = []
            for q in dentro:
                for r in cortar(q, 1, 8):
                    if tomada_b and r["de"][1] >= 8 - 0.01:
                        # a aba de cima, à direita, pendurada pela beira de cima (a ponta de baixo sai para a frente)
                        for r2 in cortar(r, 0, x0 + 4):
                            if r2["de"][0] >= x0 + 4 - 0.01:
                                girar(r2, (r2["de"][0], r2["ate"][1], r2["de"][2]), rx=40)
                                aba.append(r2)
                    elif not tomada_b and r["ate"][1] <= 8 + 0.01:
                        # a aba de baixo, à esquerda, tombada para a frente pela beira de baixo
                        for r2 in cortar(r, 0, x0 + 7):
                            if r2["ate"][0] <= x0 + 7 + 0.01:
                                girar(r2, (r2["de"][0], r2["de"][1], r2["de"][2]), rx=-50)
                                aba.append(r2)
            trocar(painel, resto + aba)
        elif bombeiro:
            resto, dentro = recortar(painel, -7, 7, 10, 22)
            if tomada_b:
                for q in dentro:
                    girar(q, (0, q["ate"][1], q["de"][2]), rx=35)
                trocar(painel, resto + dentro)
            else:
                trocar(painel, resto)
        else:
            grade = peca("grade")
            if tomada_b:
                girar(grade, (0, grade["ate"][1], grade["de"][2]), rx=38)
            else:
                out.remove(grade)
    elif forma in ("quina_e", "quina_d"):
        s = -1 if forma == "quina_e" else 1
        piv, ry, rz = pendurar(para_choque, s, avanco=2.5)
        if pontas[s] is not None:
            girar(pontas[s], piv, ry=ry, rz=rz)
        quebrar_farol(s)
        vidro("estourado", (s * (meio - 5), yv0 + 3))
        # a mossa e o vinco no canto batido
        alvo = painel or peca("frente_lado_" + ("e" if s < 0 else "d"))
        if alvo is not None:
            xs = sorted((s * (meio - 7), s * meio))
            marcar(alvo, "quina", xs[0], xs[1], alvo["de"][1], alvo["ate"][1], mossa=True, vinco=True)
        for c in out:
            if classe(c) == "lateral" and c["nome"].startswith(("canto_baixo_", "quina_baixo_", "coluna_a_")) and \
                    (c["de"][0] < 0) == (s < 0) and c["ate"][2] - c["de"][2] >= 2:
                c["dano"] = dict(dano, vinco=True)
                c["origem"] = None
    elif forma == "poste":
        trocar(para_choque, dobrar_v(para_choque, 1.0 if onibus else 2.0, (rng.random() - 0.5) * 6))
        if onibus or bombeiro:
            # a chapa do meio (o ônibus: a grade desenhada; o bombeiro: a grade, até o alto da chapa) em V
            y0, y1 = (painel["de"][1], painel["ate"][1]) if onibus else (painel["de"][1], 22)
            resto, dentro = recortar(painel, -7, 7, y0, y1)
            vs = [v for q in dentro for v in dobrar_v(q, 0.8 if onibus else 1.0)]
            trocar(painel, resto + vs)
        else:
            vs = dobrar_v(peca("grade"), 1.0)
            trocar(peca("grade"), vs)
        for k, v in enumerate(vs):
            if v["ate"][1] - v["de"][1] >= 4:
                marcar(v, f"vinco{k}", v["de"][0], v["ate"][0], v["de"][1], v["ate"][1], vinco=True)
        vidro("rachado", ((rng.random() - 0.5) * 6, yv0 + 1.5))
    return out


def cantos(c):
    """Os oito cantos do cubo no espaço do gerador, girados como o Blockbench e o jogo giram: em volta do pivô,
    Rz·Ry·Rx (graus, mão direita)."""
    pts = np.array([[(c["de"], c["ate"])[i >> k & 1][k] for k in range(3)] for i in range(8)], float)
    if "rot" not in c:
        return pts
    ax, ay, az = (math.radians(a) for a in c["rot"])
    rx = np.array([[1, 0, 0], [0, math.cos(ax), -math.sin(ax)], [0, math.sin(ax), math.cos(ax)]])
    ry = np.array([[math.cos(ay), 0, math.sin(ay)], [0, 1, 0], [-math.sin(ay), 0, math.cos(ay)]])
    rz = np.array([[math.cos(az), -math.sin(az), 0], [math.sin(az), math.cos(az), 0], [0, 0, 1]])
    pivo = np.array(c["pivo"], float)
    return (pts - pivo) @ (rz @ ry @ rx).T + pivo


def avanco_da_frente(m):
    """O AVANÇO da frente reta batida, por forma da frente (a normal inclusive): [o quanto o que ela soltou passa da
    ponta da frente normal, o alto dele] (pixels, arredondados para cima; 0 e 0 se nada passa). É a caixa da colisão
    que o jogo põe na frente (TipoDeCarro.avanco: a Pegada, a fila, o mobiliário). Contam as peças de volume do
    grupo da forma (os adesivos e os vidros, planos, não), giradas; o alto é o do canto mais alto de uma peça que
    passa. ⛑ 07/10/2026 (a revisão) — o para-choque no chão passava até 21 px da frente, fora da caixa."""
    def da_forma(f):
        return [c for c in m.cubos if c["grupo"].endswith(f"__frente_{f}") and all(c["ate"][k] - c["de"][k] > 1e-6 for k in range(3))]

    z0 = min(c["de"][2] for c in da_forma(0))
    saida = []
    for f in range(len(FORMAS["frente"])):
        avanco, alto = 0.0, 0.0
        for c in da_forma(f):
            pts = cantos(c)
            a = z0 - pts[:, 2].min()
            if a > 0.05:
                avanco = max(avanco, a)
                alto = max(alto, pts[:, 1].max())
        saida.append([math.ceil(avanco - 1e-6), math.ceil(alto - 1e-6)] if avanco > 0.05 else [0, 0])
    return saida


def teto(pecas, forma, p, meio, y1):
    """O teto amassado: o leve (o meio desce 1), o afundado (o teto desce até 3 px, os vidros da faixa
    estouram) e o torto para um lado (as colunas tortas: 'teto_e', 'teto_d')."""
    if forma == "normal":
        return [copy.deepcopy(c) for c in pecas]
    tomada_b = forma.endswith("_b")
    forma = base(forma)
    out = []
    h_band = max(2, y1 - 1 - p["yT"])
    A = {"leve": 0, "afundado": min(3, h_band - 1), "teto_e": 1, "teto_d": 1}[forma]
    teto_baixo = y1 - 1 - A
    sinal = -1 if forma == "teto_e" else 1
    S = 1.0
    th = math.degrees(math.asin(min(1.0, S / h_band)))
    dano = {"zona": "teto", "forma": forma}
    for c0 in pecas:
        c = copy.deepcopy(c0)
        c["origem"] = c0["nome"]
        cl = classe(c)
        eh_teto = c["ate"][1] >= y1 - 0.01 and cl in ("placa_deitada", "bloco") and not so_interior(c)
        if eh_teto:
            xm = (c["de"][0] + c["ate"][0]) / 2
            zm = (c["de"][2] + c["ate"][2]) / 2
            fundo = {"leve": 1.4 if tomada_b else 1.0, "afundado": 1.5, "teto_e": 0.8, "teto_d": 0.8}[forma]
            mover(c, 1, -A)
            if forma in ("teto_e", "teto_d"):
                mover(c, 0, sinal * S)
            px = c["de"][0] if xm < 0 else c["ate"][0]
            dx = (c["ate"][0] - c["de"][0]) * (1 if xm < 0 else -1)
            rz = ang_z(dx, -fundo) if abs(dx) > 0.5 else 0.0
            rx = 0.0
            if forma == "afundado":
                dz = (c["ate"][2] - c["de"][2]) * (1 if zm < 0 else -1)
                rx = ang_x(dz, -1.0) if abs(dz) > 0.5 else 0.0
            girar(c, (px, c["ate"][1], c["de"][2] if zm < 0 else c["ate"][2]), rx=rx, rz=rz)
            out.append(c)
            out.append(adesivo(c["nome"] + "_vinco", c, "c", c["de"][0], c["ate"][0], c["de"][2], c["ate"][2], dict(dano, vinco=True), rot_de=c))
            continue
        if forma == "leve":
            out.append(c)
            continue
        if cl == "vidro" and (forma in ("teto_e", "teto_d") or forma == "afundado"):
            plano_lado = abs(c["de"][0] - c["ate"][0]) < 0.01
            if forma == "afundado" or not plano_lado or (c["de"][0] < 0) == (sinal < 0):
                continue
        if c["ate"][1] > teto_baixo:
            c["ate"][1] = teto_baixo
            c["dano"] = dict(dano)
            c["origem"] = None
        if c["ate"][1] <= c["de"][1] + 0.01:
            continue
        if forma in ("teto_e", "teto_d") and cl in ("lateral", "vidro") and c["de"][1] <= p["yT"] + 0.01:
            girar(c, ((c["de"][0] + c["ate"][0]) / 2, c["de"][1], (c["de"][2] + c["ate"][2]) / 2), rz=-sinal * th)
        out.append(c)
    return out


def lado(pecas, forma, p, meio, rng):
    """O lado esquerdo amassado (o direito entra espelhado em x): a mossa leve, a pesada na porta ou atrás, e a
    tinta raspada (o carro que deslizou de lado)."""
    if forma == "normal":
        return [copy.deepcopy(c) for c in pecas]
    tomada_b = forma.endswith("_b")
    forma = base(forma)
    dano = {"zona": "lado", "forma": forma}
    if forma == "raspada":
        out = [dict(copy.deepcopy(c), origem=c["nome"]) for c in pecas]
        faixas = ((2, 4), (-6, -5)) if tomada_b else ((1, 3), (-4, -2))
        for c in pecas:
            if classe(c) == "lateral" and c["de"][0] < 0:
                for k, (a, b) in enumerate(faixas):
                    ya = c["de"][1] + a if a > 0 else c["ate"][1] + a
                    yb = c["de"][1] + b if b > 0 else c["ate"][1] + b
                    if yb - ya >= 1 and yb <= c["ate"][1]:
                        out.append(adesivo(f"{c['nome']}_risco{k}", c, "o", c["de"][2], c["ate"][2], ya, yb, dict(dano, raspar=True)))
        return out
    out = []
    z0, z1 = p["zF"], p["zR"]
    # a faixa da mossa, a partir de onde o painel do lado começa (3 nos carros)
    base_y = p.get("yL0", 3)
    if forma == "leve":
        D, hw = 1, 4
        zc = z0 + hw + int(rng.integers(max(1, int(z1 - z0 - 2 * hw))))
        y_lo, y_hi = base_y + 2, min(p["ycL"] - 2, base_y + 8)
    else:
        D, hw = p["folga"], 7
        zc = (z0 + z1) / 2 if forma == "pesada_frente" else min(z1 - hw, z0 + (z1 - z0) * 0.8)
        y_lo, y_hi = base_y + 1, (min(p["ycL"] - 3, base_y + 15) if p["ycL"] - base_y > 10 else base_y + 8)
    zc = round(zc)
    cz = [zc - hw, zc - hw // 2, zc + hw // 2, zc + hw]
    for c0 in pecas:
        pedacos = [copy.deepcopy(c0)]
        if p.get("corte_local") and (c0["ate"][2] <= cz[0] or c0["de"][2] >= cz[3]):
            # o veículo comprido (os trens, M4A1b: p["corte_local"]): a peça longe da mossa fica inteira e reaproveita a
            # caixa de UV da forma normal; cortada nas alturas da mossa, ela pediria outra caixa (o lado de 14 m inteiro,
            # copiado a cada forma: a textura passava de 600 linhas). Os carros, sem a chave, não mudam
            out.append(dict(pedacos[0], origem=c0["nome"]))
            continue
        for z in cz:
            pedacos = [q for pp in pedacos for q in cortar(pp, 2, z)]
        for y in (y_lo, y_hi):
            pedacos = [q for pp in pedacos for q in cortar(pp, 1, y)]
        intacto = len(pedacos) == 1
        for c in pedacos:
            c["origem"] = c0["nome"] if intacto else None
            zmid = (c["de"][2] + c["ate"][2]) / 2
            ymid = (c["de"][1] + c["ate"][1]) / 2
            fundo = D if y_lo <= ymid < y_hi else (D // 2 if ymid < y_lo else 0)
            if not (cz[0] <= zmid < cz[3]) or fundo == 0:
                out.append(c)
                continue
            c["dano"] = dict(dano)
            c["origem"] = None
            cl = classe(c)
            if cl in ("lateral", "vidro"):
                if cl == "vidro":
                    c["dano"]["vidro"] = "estourado"
                if cz[1] <= zmid < cz[2]:
                    mover(c, 0, fundo)
                else:
                    L = c["ate"][2] - c["de"][2]
                    if zmid < zc:
                        c["ate"][2] += 1
                        girar(c, (c["de"][0], c["de"][1], c["de"][2]), ry=ang_y_empurra_x(L, fundo))
                    else:
                        c["de"][2] -= 1
                        girar(c, (c["de"][0], c["de"][1], c["ate"][2]), ry=ang_y_empurra_x(-L, fundo))
                    # o vinco só nas chapas tortas das bordas da mossa (no meio, a chapa só afunda)
                    c["dano"]["vinco"] = True
                out.append(c)
            else:
                c["de"][0] += fundo
                if c["ate"][0] - c["de"][0] > 0.01:
                    out.append(c)
    return out


# ------------------------------------------------------------------------------- as variantes


def variantes(m, p, meio, rng):
    """Para cada zona e forma, as peças no grupo "<pai>__<zona>_<forma>" (filho do grupo da peça; as amassadas
    escondidas). A peça do mesmo tamanho da normal e sem marca própria reaproveita a caixa de UV ("uv_de")."""
    y1 = max(c["ate"][1] for c in m.cubos if not de_acessorio(m, c["grupo"]))
    normais = [c for c in m.cubos if c.get("zona")]
    todos = [c for c in m.cubos if not c.get("zona")]
    por_nome = {c["nome"]: c for c in normais}
    for zona in ZONAS:
        pecas = [c for c in normais if c["zona"] == zona]
        if not pecas:
            continue
        # a cópia de cada peça na forma normal: a dona da caixa de UV que as amassadas do mesmo tamanho usam
        da_normal = {}
        # as formas do modelo: as do próprio modelo (os trens, M4A1b: m.permitidas) ou as da tabela; os aviões (M4A2a) têm os
        # nomes das formas de cada zona deles (m.formas_zonas: o FORMAS_AVIAO, por papel da seção) e fazem as peças de cada
        # forma (m.forma_propria)
        nomes = (getattr(m, "formas_zonas", None) or FORMAS)[zona]
        permitidas = (getattr(m, "permitidas", None) or PERMITIDAS.get(m.nome, {})).get(zona, nomes)
        for i, forma in enumerate(nomes):
            if forma not in permitidas:
                continue
            if getattr(m, "forma_propria", None) is not None:
                novas = m.forma_propria(pecas, zona, forma, m, meio)
            elif zona == "frente" and getattr(m, "frente_propria", None) is not None:
                # a frente que o modelo desenha (a locomotiva: lab/veiculos/_trem.py, frente_da_locomotiva)
                novas = m.frente_propria(pecas, forma, m, meio)
            elif zona == "frente" and m.nome in FRENTE_RETA:
                novas = frente_reta(pecas, forma, m, meio)
            elif zona == "frente":
                novas = ponta(pecas, forma, p, meio, rng)
            elif zona == "traseira":
                novas = [espelhar(c, 2) for c in ponta([espelhar(c, 2) for c in pecas], forma, dict(p, zF=-p["zR"]), meio, rng)]
            elif zona == "teto":
                novas = teto(pecas, forma, p, meio, y1)
            elif zona == "lado_e":
                novas = lado(pecas, forma, p, meio, rng)
            else:
                novas = [espelhar(c, 0) for c in lado([espelhar(c, 0) for c in pecas], forma, p, meio, rng)]
            for k, c in enumerate(novas):
                if i == 0:
                    c["origem"] = c["nome"]
                orig = por_nome.get(c.get("origem") or "")
                pai = (orig or c)["grupo"].split("__")[0]
                g = f"{pai}__{zona}_{i}"
                if g not in m.grupos:
                    m.grupo(g, m.grupos[pai], pai=pai, oculto=i != 0)
                c["grupo"] = g
                nome_orig = c["nome"]
                c["nome"] = f"{c['nome'].split('__')[0]}__{zona}_{i}_{k}"
                for eixo in range(3):
                    c["de"][eixo] = round(c["de"][eixo], 3)
                    c["ate"][eixo] = round(c["ate"][eixo], 3)
                if i == 0:
                    da_normal[nome_orig] = c
                elif orig is not None and "dano" not in c and c.get("classe") != "adesivo":
                    dono = da_normal.get(orig["nome"])
                    if dono is not None and [round(v, 3) for v in tamanho(c)] == [round(v, 3) for v in tamanho(dono)]:
                        c["uv_de"] = dono
                todos.append(c)
    m.cubos = todos


def amassar(m, rng):
    """O passo inteiro: zonear (os 4 carros do começo), os cortes naturais e as variantes. Os veículos que não
    amassam (a moto, a bicicleta: m.amassa = False) passam direto."""
    if not getattr(m, "amassa", True):
        return
    for c in m.cubos:
        # a peça original de cada cubo: os pedaços recortam a pintura dela (a grade e os faróis continuam
        # um desenho só, e a forma amassada tem a mesma pintura da normal)
        c.setdefault("fonte", {"nome": c["nome"], "de": list(c["de"]), "ate": list(c["ate"])})
    # a meia largura da lataria (sem as rodas e sem os acessórios: os espelhos do caminhão passam 4 px)
    meio = max(abs(c["ate"][0]) for c in m.cubos if c["grupo"] not in ("rodas", "aros") and not de_acessorio(m, c["grupo"]))
    meio = round(meio)
    if m.nome in PARAMS:
        p = PARAMS[m.nome]
        zonear(m, p, meio)
    else:
        if not any(c.get("zona") for c in m.cubos):
            return
        p = params_das_zonas(m, meio)
        if getattr(m, "corte_local", False):
            p["corte_local"] = True
    # os aviões (M4A2a) já vêm cortados nas zonas (lab/veiculos/_aviao.py): sem os cortes naturais dos carros
    if not getattr(m, "aviao", False):
        cortes_naturais(m, p, meio)
    variantes(m, p, meio, rng)


# ------------------------------------------------------------------------------- o empacotador


def tam_inteiro(c):
    return tuple(int(math.ceil(v - 1e-6)) for v in tamanho(c))


def retangulos(w, h, d):
    """As duas faixas que a caixa de UV de entidade ocupa, relativas a (u, v): (du, dv, largura, altura)."""
    rs = []
    if d > 0 and w > 0:
        rs.append((d, 0, 2 * w, d))
    if h > 0 and (d + w) > 0:
        rs.append((0, d, 2 * (d + w), h))
    return rs


def _caixa(c):
    """A largura e a altura da caixa de UV inteira do cubo (os dois retângulos)."""
    rs = retangulos(*tam_inteiro(c))
    return (max(r[0] + r[2] for r in rs), max(r[1] + r[3] for r in rs)) if rs else (0, 0)


# as ordens de empacotar: a de sempre (o maior retângulo primeiro) e, nos tipos com m.altura_livre (os trens, M4A1b), as
# que o empacotar experimenta (a caixa mais alta, a de maior área de contorno, a mais larga) para ficar com a menor altura
ORDENS = {
    "maior_ret": lambda c: -max([r[2] * r[3] for r in retangulos(*tam_inteiro(c))] or [0]),
    "alto": lambda c: (-_caixa(c)[1], -_caixa(c)[0]),
    "contorno": lambda c: -_caixa(c)[0] * _caixa(c)[1],
    "largo": lambda c: (-_caixa(c)[0], -_caixa(c)[1]),
}


def retangulos_das_faces(c):
    """Os aviões (M4A2a): só as regiões das faces que se desenham, relativas a (u, v) como em retangulos. A face "nada" e a
    de área zero ficam com "texture": null no .bbmodel e o jogo não as monta (ModeloDoCarro): não pedem lugar na textura
    (a placa do casco, de 2 px, pagava a faixa dos lados inteira)."""
    w, h, d = tam_inteiro(c)
    regs = {"c": (d, 0, w, d), "b": (d + w, 0, w, d), "l": (0, d, d, h), "n": (d, d, w, h), "o": (d + w, d, d, h), "s": (2 * d + w, d, w, h)}
    return [r for f, r in regs.items() if r[2] > 0 and r[3] > 0 and c["faces"].get(f) != "nada"]


def empacotar_mapa(cubos, largura, altura_max=4096, ordem="maior_ret", faces=False):
    """Arruma as caixas de UV num mapa de ocupação, usando os cantos d x d que a caixa de entidade deixa vazios
    (a imagem integral acha o primeiro lugar livre). Devolve a altura usada. 'faces' (os aviões): só as faces que se
    desenham pedem lugar (retangulos_das_faces)."""
    ocupado = np.zeros((altura_max, largura), bool)
    usado = 0
    ordem = sorted(cubos, key=ORDENS[ordem])
    for c in ordem:
        w, h, d = tam_inteiro(c)
        rs = retangulos_das_faces(c) if faces else retangulos(w, h, d)
        if not rs:
            c["uv"] = [0, 0]
            continue
        # os aviões: as regiões começam no canto (a origem da caixa de UV pode ficar negativa: o jogo e o Blockbench só usam as
        # faces que se desenham, e a do plano de pé, com a face a d px do canto, não perdia mais as d linhas de cima)
        du0 = min(r[0] for r in rs) if faces else 0
        dv0 = min(r[1] for r in rs) if faces else 0
        if faces:
            rs = [(r[0] - du0, r[1] - dv0, r[2], r[3]) for r in rs]
        larg = max(r[0] + r[2] for r in rs)
        alt = max(r[1] + r[3] for r in rs)
        if larg > largura:
            raise ValueError(f"o cubo {c['nome']} pede {larg} de largura na textura (o modelo tem {largura})")
        lim = min(altura_max, usado + alt + 1)
        integ = np.zeros((lim + 1, largura + 1), np.int32)
        integ[1:, 1:] = ocupado[:lim].cumsum(0).cumsum(1)
        livre = np.ones((lim - alt + 1, largura - larg + 1), bool)
        for du, dv, rw, rh in rs:
            y0 = np.arange(lim - alt + 1)[:, None] + dv
            x0 = np.arange(largura - larg + 1)[None, :] + du
            s = integ[y0 + rh, x0 + rw] - integ[y0, x0 + rw] - integ[y0 + rh, x0] + integ[y0, x0]
            livre &= s == 0
        pos = np.argwhere(livre)
        v, u = (int(pos[0][0]), int(pos[0][1])) if len(pos) else (usado, 0)
        for du, dv, rw, rh in rs:
            ocupado[v + dv:v + dv + rh, u + du:u + du + rw] = True
        c["uv"] = [u - du0, v - dv0]
        usado = max(usado, v + alt)
    return usado


# ------------------------------------------------------------------------------- as marcas na textura

METAL = np.array([150, 148, 143], float)
SOQUETE = np.array([38, 36, 34], float)
CACO = np.array([186, 184, 160], float)


def linha_torta(h, w, rng, horizontal=None):
    """Um vinco: uma linha de borda a borda que anda ±1 pixel (quase reta), em diagonal ou atravessada."""
    pts = []
    if horizontal is None:
        horizontal = rng.random() < 0.5
    n = w if horizontal else h
    pos = rng.random() * ((h if horizontal else w) - 1)
    incl = (rng.random() - 0.5) * 0.6
    for i in range(n):
        pos += incl + (rng.random() - 0.5) * 0.8
        p = int(round(min(max(pos, 0), (h if horizontal else w) - 1)))
        pts.append((p, i) if horizontal else (i, p))
    return pts, horizontal


def marcar_dano(base, det, ferr, reg, dano, rng, ferrugem_k=(0.15, 0.40, 0.70), cor_fixa=None):
    """As marcas do amassado numa face: o vinco (escuro na pintura, com um fio claro ao lado), a mossa (a sombra
    em cima, o brilho embaixo), a tinta raspada (o aço nos detalhes), o farol quebrado; e a ferrugem que começa
    nelas. No adesivo, fora das marcas fica transparente. 'base' é a camada da pintura que a face usa (a 1 ou a
    2); na pintura de cor fixa ("cor:RRGGBB", que fica nos detalhes) o tom vai nos detalhes, a partir da cor."""
    u0, v0, u1, v1 = reg
    w, h = u1 - u0, v1 - v0
    if w <= 0 or h <= 0:
        return
    d = [dv[v0:v1, u0:u1] for dv in det]
    fe = [f[v0:v1, u0:u1] for f in ferr]
    alvos = d if cor_fixa is not None else [base[v0:v1, u0:u1]]
    inicial = np.array(cor_fixa, float) * 0.84 if cor_fixa is not None else np.array([214.0] * 3)
    marca = np.zeros((h, w), bool)

    def tom(y, x, fator):
        for pint in alvos:
            if pint[y, x, 3] == 0:
                pint[y, x, :3] = inicial
                pint[y, x, 3] = 255
            pint[y, x, :3] = np.clip(pint[y, x, :3] * fator, 0, 255)

    if dano.get("vinco"):
        for _ in range(1 + int(rng.integers(2))):
            pts, horiz = linha_torta(h, w, rng)
            for y, x in pts:
                tom(y, x, 0.50)
                marca[y, x] = True
                yy, xx = (y + 1, x) if horiz else (y, x + 1)
                if yy < h and xx < w:
                    tom(yy, xx, 1.12)
                if rng.random() < 0.3:
                    for dv in d:
                        dv[y, x, :3] = np.clip(METAL + (rng.random(3) - 0.5) * 20, 0, 255)
                        dv[y, x, 3] = 255
    if dano.get("mossa") and w >= 3 and h >= 3:
        cy, cx = rng.random() * (h - 2) + 1, rng.random() * (w - 2) + 1
        ry, rx = 1.0 + rng.random() * 1.5, 1.2 + rng.random() * 2
        yy, xx = np.mgrid[0:h, 0:w]
        dentro = ((yy - cy) / ry) ** 2 + ((xx - cx) / rx) ** 2 <= 1
        for y, x in zip(*np.nonzero(dentro)):
            tom(y, x, 0.72 if y < cy else 1.08)
            marca[y, x] = True
    if dano.get("raspar"):
        for _ in range(2 + int(rng.integers(3))):
            y = int(rng.integers(h))
            x = int(rng.integers(max(1, w // 3)))
            comp = int(w * (0.4 + 0.6 * rng.random()))
            for xx in range(x, min(w, x + comp)):
                if rng.random() < 0.85:
                    for dv in d:
                        dv[y, xx, :3] = np.clip(METAL * (0.85 if rng.random() < 0.2 else 1) + (rng.random(3) - 0.5) * 16, 0, 255)
                        dv[y, xx, 3] = 255
                    marca[y, xx] = True
                if rng.random() < 0.15 and y + 1 < h:
                    y += 1
    if dano.get("farol") == "quebrado":
        # o adesivo cobre o farol inteiro: o soquete escuro e uns cacos da lente
        cacos = [(int(rng.integers(h)), int(rng.integers(w))) for _ in range(max(1, w * h // 4))]
        for dv in d:
            dv[..., :3] = SOQUETE + (rng.random((h, w, 1)) - 0.5) * 10
            dv[..., 3] = 255
            for y, x in cacos:
                dv[y, x, :3] = CACO
    for k, f in enumerate(fe):
        pega = marca & (rng.random((h, w)) < ferrugem_k[k])
        if pega.any():
            f[pega, :3] = np.clip(np.array([156, 84, 36], float) * 0.9 + (rng.random((int(pega.sum()), 3)) - 0.5) * 20, 0, 255)
            f[pega, 3] = 255
    for k in (1, 2):
        menor = fe[k - 1][..., 3] > 0
        fe[k][menor] = fe[k - 1][menor]


def vidro_estourado(det, reg, rng, impacto=None, rachado=False):
    """O vidro de uma zona amassada: no "inteiro" e no "trincado", uma teia grande a partir de um impacto, com
    buracos perto dele; no "sem", nada. 'impacto': (u, v) na face (sem, ao acaso). 'rachado': a teia menor, de 6
    linhas que não chegam todas à borda, sem buracos (a frente reta: a batida leve e o poste)."""
    u0, v0, u1, v1 = reg
    w, h = u1 - u0, v1 - v0
    if w <= 0 or h <= 0:
        return
    cy, cx = (rng.random() * h, rng.random() * w) if impacto is None else (min(h - 0.5, max(0.5, impacto[1])), min(w - 0.5, max(0.5, impacto[0])))
    for dv in det[:2]:
        vid = dv[v0:v1, u0:u1]
        for k in range(6 if rachado else 9):
            ang = k * (1.047 if rachado else 0.698) + rng.random() * 0.4
            alcance = max(2, int(max(w, h) * (0.3 + 0.5 * rng.random()))) if rachado else max(w, h)
            for t in range(1, alcance):
                x, y = int(round(cx + np.cos(ang) * t)), int(round(cy + np.sin(ang) * t))
                if not (0 <= x < w and 0 <= y < h):
                    break
                vid[y, x, :3] = (124, 134, 138)
        if rachado:
            continue
        yy, xx = np.mgrid[0:h, 0:w]
        buraco = ((yy - cy) ** 2 + (xx - cx) ** 2 < 2.2 ** 2) & (rng.random((h, w)) < 0.7)
        vid[buraco, 3] = 0
    det[2][v0:v1, u0:u1, 3] = 0


def no_rosto(c, face, x, y):
    """O ponto (x, y) do mundo na face 'n' ou 's' do plano em pé c: (u, v) em pixels da face (EIXOS_UV)."""
    eu, su, ev, sv = EIXOS_UV[face]
    pt = (x, y)
    u = pt[eu] - c["de"][eu] if su > 0 else c["ate"][eu] - pt[eu]
    v = pt[ev] - c["de"][ev] if sv > 0 else c["ate"][ev] - pt[ev]
    return u, v


# ------------------------------------------------------------------------------- a pintura dos pedaços

# como a caixa de UV de entidade estende cada face: (o eixo do mundo que anda com o u, o sinal, o do v, o
# sinal); a conta do ModelPart.Cube do 1.20.1, a mesma de lab/previa_carros.py (o X e o Y invertidos)
EIXOS_UV = {"c": (0, -1, 2, -1), "b": (0, -1, 2, -1), "l": (2, -1, 1, -1), "n": (0, -1, 1, -1), "o": (2, 1, 1, -1), "s": (0, 1, 1, -1)}


def recorte(c, face):
    """Onde a face do pedaço cai na face inteira da peça original: (du, dv, largura, altura da original)."""
    f = c.get("fonte") or {"de": c["de"], "ate": c["ate"]}
    eu, su, ev, sv = EIXOS_UV[face]
    dl = c.get("desloc", (0, 0, 0))
    de = [c["de"][i] - dl[i] for i in range(3)]
    ate = [c["ate"][i] - dl[i] for i in range(3)]

    def desvio(e, s):
        return int(round(de[e] - f["de"][e])) if s > 0 else int(round(f["ate"][e] - ate[e]))
    return desvio(eu, su), desvio(ev, sv), max(1, int(round(f["ate"][eu] - f["de"][eu]))), max(1, int(round(f["ate"][ev] - f["de"][ev])))


def camada_da_pintura(material, base, base2):
    """A camada onde a face pinta a lataria: a pintura 1, a 2, ou a cor fixa (nos detalhes)."""
    m = material.split("+")[0]
    if m.startswith("cor:"):
        return None, tuple(int(m[4 + 2 * i:6 + 2 * i], 16) for i in range(3))
    if m in ("pintura2", "madeira", "porta_bau"):
        return base2, None
    return base, None


def compartilhar(m):
    """As peças com a mesma "uv_chave" (os trens, M4A1b), o mesmo tamanho e as mesmas faces dividem a caixa de UV: a
    primeira é a dona, as outras usam a caixa dela (uv_de). Assim os dois truques do vagão, as rodas, os engates e os
    painéis dos dois lados (com as duas faces pintadas: o lado direito mostra a face de dentro da caixa do esquerdo)
    pagam a textura uma vez só. A peça amassada (com "dano") e os adesivos têm a caixa deles. Os veículos sem a chave
    não mudam."""
    donos = {}
    for c in m.cubos:
        chave = c.get("uv_chave")
        if chave is None or "uv_de" in c or c.get("dano") or c.get("classe") == "adesivo":
            continue
        k = (chave, tuple(round(v, 3) for v in tamanho(c)), tuple(sorted(c["faces"].items())))
        if k in donos:
            c["uv_de"] = donos[k]
        else:
            donos[k] = c


def empacotar(m):
    """As caixas de UV dos cubos (o mapa de ocupação); as peças amassadas do mesmo tamanho da normal usam a
    caixa dela (uv_de). A altura da textura é a potência de 2 que couber; nos tipos com m.altura_livre (os trens,
    M4A1b), o múltiplo de 16 que couber (o jogo aceita a altura que não é potência de 2: a regra era só deste
    gerador; o estudo dos trens, 06/10/2026, mediu 37% a menos na locomotiva)."""
    compartilhar(m)
    proprios = [c for c in m.cubos if "uv_de" not in c]
    if getattr(m, "altura_livre", False):
        # experimenta as ordens e fica com a de menor altura (a mesma ordem dá sempre o mesmo resultado)
        melhor = None
        so_faces = getattr(m, "aviao", False)
        for ordem in ("alto", "contorno", "largo", "maior_ret"):
            usado = empacotar_mapa(proprios, m.lado, ordem=ordem, faces=so_faces)
            if melhor is None or usado < melhor[0]:
                melhor = (usado, [list(c["uv"]) for c in proprios])
        usado = melhor[0]
        for c, uv in zip(proprios, melhor[1]):
            c["uv"] = uv
    else:
        usado = empacotar_mapa(proprios, m.lado)
    for c in m.cubos:
        if "uv_de" in c:
            dono = c["uv_de"]
            while "uv_de" in dono:
                dono = dono["uv_de"]
            c["uv"] = list(dono["uv"])
    # as linhas que as caixas ocupam (passar da potência de 2 dobra a memória do tipo: conferir depois de mexer)
    m.linhas_usadas = usado
    if getattr(m, "altura_livre", False):
        m.altura_textura = max(16, -(-usado // 16) * 16)
        return
    m.altura_textura = 16
    while m.altura_textura < usado:
        m.altura_textura *= 2


def pintar(m, g):
    """As texturas do modelo (como gera_carros.texturas, que chama esta): cada face de cada cubo recorta a face
    inteira da peça original, pintada uma vez (a semente sai do nome da peça e da face: a forma amassada tem a
    mesma pintura da normal); depois, as marcas: os adesivos, os vincos das chapas e os vidros estourados.
    'g' é o módulo gera_carros (pintar_face, regioes, VIDROS, PINTURA2)."""
    import zlib
    forma = (m.altura_textura, m.lado, 4)
    # a ferrugem fina (a moto e a bicicleta: gera_carros.FERRUGEM_FINA)
    g.FERRUGEM_FINA[0] = bool(getattr(m, "ferrugem_fina", False))
    base = np.zeros(forma, np.uint8)
    base2 = np.zeros(forma, np.uint8)
    ferr = [np.zeros(forma, np.uint8) for _ in range(3)]
    det = {vid: np.zeros(forma, np.uint8) for vid in g.VIDROS}
    lista_det = [det[v] for v in g.VIDROS]
    telas = {}

    def tela(c, face, material):
        f = c.get("fonte") or {"nome": c["nome"], "de": c["de"], "ate": c["ate"]}
        _, _, W, H = recorte(c, face)
        chave = (f["nome"], face, material, W, H)
        if chave not in telas:
            semente = zlib.crc32(f"{m.nome}/{f['nome']}/{face}".encode("utf-8"))
            t_base = np.zeros((H, W, 4), np.uint8)
            t_base2 = np.zeros((H, W, 4), np.uint8)
            t_ferr = [np.zeros((H, W, 4), np.uint8) for _ in range(3)]
            t_det = {vid: np.zeros((H, W, 4), np.uint8) for vid in g.VIDROS}
            for vid in g.VIDROS:
                r = np.random.default_rng(semente)
                g.PINTURA2[0] = t_base2 if vid == "inteiro" else np.zeros_like(t_base2)
                g.pintar_face(t_base if vid == "inteiro" else np.zeros_like(t_base), t_det[vid],
                              t_ferr if vid == "inteiro" else [np.zeros_like(t_base)] * 3, (0, 0, W, H), material, vid, r, face)
            for k in (1, 2):
                menor = t_ferr[k - 1][..., 3] > 0
                t_ferr[k][menor] = t_ferr[k - 1][menor]
            telas[chave] = (t_base, t_base2, t_det, t_ferr)
        return telas[chave]

    sorteio_das_marcas = np.random.default_rng(zlib.crc32(("marcas/" + m.nome).encode("utf-8")))
    for c in m.cubos:
        if "uv_de" in c:
            continue
        reg = g.regioes(c)
        # as marcas da frente reta (dano "proprio") têm o sorteio de cada peça: as das outras zonas, que vêm depois na
        # sequência, não mudam
        proprio = (c.get("dano") or {}).get("proprio")
        rng = np.random.default_rng(zlib.crc32(f"marcas/{m.nome}/{c['nome']}".encode("utf-8"))) if proprio else sorteio_das_marcas
        if c.get("classe") == "adesivo":
            face = c["dano"]["adesivo"]
            alvo, fixa = camada_da_pintura(c.get("sobre_material", "pintura"), base, base2)
            marcar_dano(alvo if alvo is not None else base, lista_det, ferr, reg[face], c["dano"], rng, cor_fixa=fixa)
            continue
        for face, material in c["faces"].items():
            u0, v0, u1, v1 = reg[face]
            w, h = u1 - u0, v1 - v0
            if w <= 0 or h <= 0 or material == "nada":
                continue
            t_base, t_base2, t_det, t_ferr = tela(c, face, material)
            du, dv, W, H = recorte(c, face)
            linhas = np.clip(dv + np.arange(h), 0, H - 1)[:, None]
            colunas = np.clip(du + np.arange(w), 0, W - 1)[None, :]
            base[v0:v1, u0:u1] = t_base[linhas, colunas]
            base2[v0:v1, u0:u1] = t_base2[linhas, colunas]
            for vid in g.VIDROS:
                det[vid][v0:v1, u0:u1] = t_det[vid][linhas, colunas]
            for k in range(3):
                ferr[k][v0:v1, u0:u1] = t_ferr[k][linhas, colunas]
        dano = c.get("dano")
        if not dano:
            continue
        if dano.get("vidro") in ("estourado", "rachado"):
            for face, material in c["faces"].items():
                if material == "vidro":
                    # o ponto do impacto (a quina batida), no mundo, vira o da face (a de fora e a de dentro)
                    imp = no_rosto(c, face, *dano["impacto"]) if dano.get("impacto") and face in ("n", "s") else None
                    vidro_estourado(lista_det, reg[face], rng, impacto=imp, rachado=dano["vidro"] == "rachado")
        if dano.get("vinco") and classe(c) == "lateral":
            face = "o" if c["de"][0] < 0 else "l"
            alvo, fixa = camada_da_pintura(c["faces"][face], base, base2)
            marcar_dano(alvo if alvo is not None else base, lista_det, ferr, reg[face], {"vinco": True}, rng, cor_fixa=fixa)
    m.pintura2 = base2 if (base2[..., 3] > 0).any() else None
    for k in (1, 2):
        menor = ferr[k - 1][..., 3] > 0
        ferr[k][menor] = ferr[k - 1][menor]
    return base, det, ferr
