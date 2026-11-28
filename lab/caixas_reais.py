# -*- coding: utf-8 -*-
"""A CAIXA REAL DE CADA MODELO DA DECORAÇÃO (a frente B4 dos ajustes da Alpha, 22/11/2026: "nada dentro de nada", o extintor dentro da
cadeira de pressão): lê os blockstates e os modelos do mod devilsden_decoracao e escreve a tabela das caixas de verdade de cada móvel, em
mods/decoracao/src/main/resources/data/devilsden_decoracao/caixas_reais.json. Quem lê: o CaixasDaMobilia (a conta do passe final do
Interiores, atrás da RegraDaSobreposicao). Quem confere: o BlocosDaDecoracaoTest, que refaz a tabela em Java a partir dos mesmos JSON e
reprova a tabela velha (o modelo novo sem rodar este script).

*** O QUE A TABELA DIZ ***
- Para cada móvel (o id do bloco) x estado x variante x parte (o duplo: a cabeceira e os pés), virado para o NORTE (o blockstate gira y = 90
  a cada quarto de volta; o script confere que as outras três facings são o mesmo modelo girado), a lista das CAIXAS dos elementos com o
  giro aplicado (o do elemento, à mão direita em volta do eixo, e o do blockstate: o FaceBakery do 1.20.1).
- Cada caixa é a de VERDADE: a sem giro vai como [máscara, x0, y0, z0, x1, y1, z1]; a girada (22,5 ou 45 graus) vai como a caixa orientada
  [máscara, cx, cy, cz, ux, uy, uz, vx, vy, vz, wx, wy, wz, ex, ey, ez] (o centro, os três eixos unitários e as meias medidas): o envelope de
  uma caixa inclinada é maior que ela (a lição o-envelope-do-cubo-inclinado-e-maior-que-o-cubo), e a briga falsa sairia dele.
- A MÁSCARA são as 27 células (a do móvel e as 26 vizinhas) em que a caixa ENTRA mais de 0,05 px (a TOLERÂNCIA: encostar não conta): o
  bit (dy + 1) * 9 + (dz + 1) * 3 + (dx + 1). A da célula dele é o bit 13. É o "cortada nas 27 células": a lista do que entra em cada
  vizinha, relativa ao rumo norte (a conta gira pelo rumo).
- As geometrias iguais (o gasto, o aberto e o quebrado não desenhados são o inteiro com outra textura) ficam uma vez só, em "geometrias";
  "blocos" diz, por móvel, a chave "estado/variante/parte" -> o índice da geometria.

    python lab/caixas_reais.py              escreve a tabela
    python lab/caixas_reais.py --confere    só confere a tabela de hoje (sai com 1 se ela está velha)
    python lab/caixas_reais.py --conta <pasta do mundo> [x0 z0 x1 z1]
                                            a RECONTAGEM num save (só lê): os pares de blocos da decoração em que um entra no outro mais
                                            de 0,05 px, com as exceções do CaixasDaMobilia (as metades do duplo, as fileiras que emendam, a
                                            cortina de trilho, a camada do chão); a prova da B4 no mundo novo (deve dar 0)
"""
import json
import struct
import math
import os
import sys

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources", "assets", "devilsden_decoracao")
SAIDA = os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources", "data", "devilsden_decoracao", "caixas_reais.json")
NS = "devilsden_decoracao:block/"
TOLERANCIA = 0.05
CASAS = 4
FACINGS = ["north", "east", "south", "west"]


def eixo_de(nome):
    return "xyz".index(nome)


def gira(v, eixo, graus):
    """O giro à mão direita em volta do eixo (o FaceBakery: de i = eixo + 1 para j = eixo + 2)."""
    a = math.radians(graus)
    c, s = math.cos(a), math.sin(a)
    i, j = (eixo + 1) % 3, (eixo + 2) % 3
    p = list(v)
    p[i] = v[i] * c - v[j] * s
    p[j] = v[i] * s + v[j] * c
    return p


def gira_bs(v, gx, gy):
    """O giro do blockstate (o rotationYXZ(-y, -x, 0) do BlockModelRotation): primeiro o x, depois o y, em volta do meio do bloco."""
    p = [v[0] - 8, v[1] - 8, v[2] - 8]
    if gx:
        p = gira(p, 0, -gx)
    if gy:
        p = gira(p, 1, -gy)
    return [p[0] + 8, p[1] + 8, p[2] + 8]


def gira_dir(d, gx, gy):
    if gx:
        d = gira(d, 0, -gx)
    if gy:
        d = gira(d, 1, -gy)
    return d


def caixa(e, gx, gy):
    """A caixa do elemento com os giros: (o centro, os 3 eixos, as 3 meias medidas, se está girada)."""
    de, ate = e["from"], e["to"]
    r = e.get("rotation")
    ang = r.get("angle", 0) if r else 0
    if r and r.get("rescale"):
        raise SystemExit("o rescale não é tratado (nenhum modelo o usava em 22/11/2026): " + json.dumps(r))
    meio = [(de[k] + ate[k]) / 2 for k in range(3)]
    eixos = [[1.0, 0.0, 0.0], [0.0, 1.0, 0.0], [0.0, 0.0, 1.0]]
    if ang:
        ex = eixo_de(r["axis"])
        o = r["origin"]
        q = gira([meio[k] - o[k] for k in range(3)], ex, ang)
        meio = [q[k] + o[k] for k in range(3)]
        eixos = [gira(u, ex, ang) for u in eixos]
    meio = gira_bs(meio, gx, gy)
    eixos = [gira_dir(u, gx, gy) for u in eixos]
    meias = [abs(ate[k] - de[k]) / 2 for k in range(3)]
    girada = bool(ang) or gx % 90 != 0 or gy % 90 != 0
    if not girada:
        # o giro do blockstate de 90 graus: os eixos trocam de lugar, a caixa continua alinhada
        mn, mx = [], []
        for k in range(3):
            rr = sum(meias[i] * abs(eixos[i][k]) for i in range(3))
            mn.append(meio[k] - rr)
            mx.append(meio[k] + rr)
        return ("a", mn, mx)
    return ("o", meio, eixos, meias)


def entra(cx, celula):
    """A caixa entra na célula (dx, dy, dz) mais que a tolerância? A penetração pelo eixo separador (SAT): a menor sobreposição."""
    lo = [celula[k] * 16 for k in range(3)]
    hi = [celula[k] * 16 + 16 for k in range(3)]
    if cx[0] == "a":
        # a distância de empurrar para fora (a do eixo separador): a caixa fina inteira dentro da célula entra nela
        return min(min(cx[2][k] - lo[k], hi[k] - cx[1][k]) for k in range(3)) > TOLERANCIA
    _, c, eixos, meias = cx
    cc = [(lo[k] + hi[k]) / 2 for k in range(3)]
    cm = [8.0, 8.0, 8.0]
    base = [[1.0, 0.0, 0.0], [0.0, 1.0, 0.0], [0.0, 0.0, 1.0]]
    candidatos = base + eixos
    for u in base:
        for v in eixos:
            w = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
            n = math.sqrt(sum(t * t for t in w))
            if n > 1e-9:
                candidatos.append([t / n for t in w])
    menor = 1e9
    for n in candidatos:
        pa = sum(c[k] * n[k] for k in range(3))
        ra = sum(meias[i] * abs(sum(eixos[i][k] * n[k] for k in range(3))) for i in range(3))
        pb = sum(cc[k] * n[k] for k in range(3))
        rb = sum(cm[i] * abs(n[i]) for i in range(3))
        menor = min(menor, min(pa + ra - (pb - rb), pb + rb - (pa - ra)))
        if menor <= TOLERANCIA:
            return False
    return True


def mascara(cx):
    m = 0
    for dy in (-1, 0, 1):
        for dz in (-1, 0, 1):
            for dx in (-1, 0, 1):
                if entra(cx, (dx, dy, dz)):
                    m |= 1 << ((dy + 1) * 9 + (dz + 1) * 3 + (dx + 1))
    return m


def num(x):
    x = round(x, CASAS)
    if x == 0:
        return 0
    return int(x) if x == int(x) else x


def linha(cx):
    m = mascara(cx)
    if cx[0] == "a":
        return [m] + [num(t) for t in cx[1]] + [num(t) for t in cx[2]]
    _, c, eixos, meias = cx
    return [m] + [num(t) for t in c] + [num(t) for u in eixos for t in u] + [num(t) for t in meias]


class Modelos:
    def __init__(self):
        self.cache = {}

    def elementos(self, nome):
        if nome in self.cache:
            return self.cache[nome]
        if not nome.startswith(NS):
            raise SystemExit("modelo fora da decoração: " + nome)
        caminho = os.path.join(ASSETS, "models", "block", nome[len(NS):] + ".json")
        with open(caminho, encoding="utf-8") as f:
            d = json.load(f)
        if "elements" in d:
            el = d["elements"]
        elif d.get("parent", "").startswith(NS):
            el = self.elementos(d["parent"])
        else:
            raise SystemExit("modelo sem elementos e sem pai da decoração: " + nome)
        self.cache[nome] = el
        return el


def chave_de(props):
    """A chave da tabela: o estado, a variante (0 no bloco sem variante) e a parte ('-' no de um bloco)."""
    return "%s/%s/%s" % (props["estado"], props.get("variante", "0"), props.get("parte", "-"))


def tabela():
    mods = Modelos()
    geometrias = []
    indice = {}
    blocos = {}
    arquivos = sorted(f for f in os.listdir(os.path.join(ASSETS, "blockstates")) if f.endswith(".json"))
    for arq in arquivos:
        bloco = arq[:-5]
        with open(os.path.join(ASSETS, "blockstates", arq), encoding="utf-8") as f:
            d = json.load(f)
        if "variants" not in d or "multipart" in d:
            raise SystemExit("blockstate sem variants (ou com multipart): " + bloco)
        por_facing = {}
        for k, v in d["variants"].items():
            # a lista: os modelos que o jogo sorteia pela posição (o "_b" espelhado dos livros, das garrafas, das latas, da sacola)
            alts = v if isinstance(v, list) else [v]
            props = dict(p.split("=") for p in k.split(",")) if k else {}
            por_facing.setdefault(props.get("facing"), {})[chave_de(props)] = alts
        norte = por_facing.get("north")
        if not norte or set(por_facing) != set(FACINGS):
            raise SystemExit("blockstate sem as quatro facings: " + bloco)
        # as outras facings são o modelo do norte girado de 90 em 90 graus (a conta gira pelo rumo)
        for q, fc in enumerate(FACINGS):
            for ch, alts in por_facing[fc].items():
                n = norte.get(ch)
                if n is None or len(n) != len(alts) or any(v["model"] != m["model"] or v.get("x", 0) != m.get("x", 0)
                                                           or (v.get("y", 0) - m.get("y", 0) - 90 * q) % 360 for v, m in zip(alts, n)):
                    raise SystemExit("a facing %s de %s %s não é o norte girado" % (fc, bloco, ch))
        dele = {}
        for ch in sorted(norte):
            # a UNIÃO dos modelos sorteados (o lado seguro): as caixas do 1º e, dos outros, as que ele ainda não tem. Desde a revisão da F1
            # (28/11/2026), a caixa de outro modelo que cabe inteira numa caixa já posta também não entra: as alternativas da lista são
            # exclusivas (o cliente desenha uma só), e a contida não ocupa nada a mais; somada, só inflava o volume do desempate (o relógio de
            # parede torto, o sem vidro). A tabela dos outros blocos saiu igual, byte a byte.
            caixas = []
            postas = []
            for k, v in enumerate(norte[ch]):
                gx, gy = v.get("x", 0), v.get("y", 0)
                for e in mods.elementos(v["model"]):
                    cx = caixa(e, gx, gy)
                    l = tuple(linha(cx))
                    if k == 0 or l not in caixas and not any(contida(cx, o) for o in postas):
                        caixas.append(l)
                        postas.append(cx)
            geo = tuple(caixas)
            if geo not in indice:
                indice[geo] = len(geometrias)
                geometrias.append([list(e) for e in geo])
            dele[ch] = indice[geo]
        blocos[bloco] = dele
    return {"tolerancia": TOLERANCIA, "geometrias": geometrias, "blocos": blocos}


def cantos(cx):
    """Os 8 cantos da caixa (a alinhada ou a orientada)."""
    if cx[0] == "a":
        lo, hi = cx[1], cx[2]
        return [[(hi if (i >> q) & 1 else lo)[q] for q in range(3)] for i in range(8)]
    _, c, eixos, meias = cx
    return [[c[q] + sum((1 if (i >> k) & 1 else -1) * meias[k] * eixos[k][q] for k in range(3)) for q in range(3)] for i in range(8)]


def dentro(p, cx, tol=1e-6):
    if cx[0] == "a":
        return all(cx[1][q] - tol <= p[q] <= cx[2][q] + tol for q in range(3))
    _, c, eixos, meias = cx
    return all(abs(sum((p[q] - c[q]) * eixos[k][q] for q in range(3))) <= meias[k] + tol for k in range(3))


def contida(a, b):
    """A caixa a cabe inteira na b (os 8 cantos dela dentro da b: as duas são convexas)."""
    return all(dentro(p, b) for p in cantos(a))


def texto(t):
    # uma geometria por linha: o diff do git mostra o modelo que mudou
    partes = ['{"tolerancia":%s,"geometrias":[' % json.dumps(t["tolerancia"])]
    partes.append(",\n".join(json.dumps(g, separators=(",", ":")) for g in t["geometrias"]))
    partes.append('],"blocos":{')
    partes.append(",\n".join('"%s":%s' % (b, json.dumps(v, separators=(",", ":"), sort_keys=True)) for b, v in sorted(t["blocos"].items())))
    partes.append("}}\n")
    return "".join(partes)


# ================================================================================================ a recontagem num save (só lê)

# a mesma lista do CaixasDaMobilia.EMENDAM e do FORA_DA_REGRA (o par do MESMO móvel que emenda; a cortina de trilho fora da regra)
EMENDAM = {"assento_de_embarque", "cadeira_em_longarina", "balcao_de_check_in", "esteira_de_bagagem", "console_de_radar", "balcao_refrigerado",
           "espelho_falso", "quadro_de_investigacao", "esteira_de_roletes", "esteira_rolante_plana", "mesa_de_refeitorio", "organizador_de_fila",
           "grade_de_cela", "porta_de_cela", "corrimao_de_parede", "faixa_guia_no_piso", "trilho_de_ganchos", "bandeirinhas", "pneu_pintado",
           "prateleira_porta_pallet", "gondola", "cedulas_espalhadas"}
FORA_DA_REGRA = {"cortina_de_trilho"}
# os COMPOSTOS do CaixasDaMobilia (o par de dois móveis diferentes posto colado de propósito; vale só lado a lado, face com face, e até o
# teto em px do arranjo): a grade e a porta da cela, o pórtico ao lado do túnel, a coifa caída ao lado do fogão, o medidor torto ao lado do
# balcão do portão e o computador no chão ao lado da mesa de baia. O BlocosDaDecoracaoTest confere que as listas daqui são as do Java.
COMPOSTOS = [("grade_de_cela", "porta_de_cela", 1.0), ("esteira_de_raio_x", "portico_detector", 2.0), ("coifa", "fogao_industrial", 0.5),
             ("balcao_do_portao", "medidor_de_bagagem", 0.5), ("mesa_de_baia", "computador_no_chao", 0.5)]
RUMO = {"north": 0, "east": 1, "south": 2, "west": 3}
DX = [0, 1, 0, -1]
DZ = [-1, 0, 1, 0]


def _nbt(buf, i, t):
    """Um valor NBT (o do lab/conta_loot_moveis.py, com o vetor de longs: os blocos de cada seção)."""
    if t in (1, 2, 3, 4, 5, 6):
        f = {1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}[t]
        return struct.unpack_from(f, buf, i)[0], i + struct.calcsize(f)
    if t == 7:
        n = struct.unpack_from(">i", buf, i)[0]
        return None, i + 4 + n
    if t == 8:
        n = struct.unpack_from(">H", buf, i)[0]
        return buf[i + 2:i + 2 + n].decode("utf-8", "replace"), i + 2 + n
    if t == 9:
        tt = buf[i]
        n = struct.unpack_from(">i", buf, i + 1)[0]
        i += 5
        lista = []
        for _ in range(n):
            v, i = _nbt(buf, i, tt)
            lista.append(v)
        return lista, i
    if t == 10:
        d = {}
        while True:
            tt = buf[i]
            i += 1
            if tt == 0:
                return d, i
            n = struct.unpack_from(">H", buf, i)[0]
            nome = buf[i + 2:i + 2 + n].decode("utf-8", "replace")
            i += 2 + n
            d[nome], i = _nbt(buf, i, tt)
    if t == 11:
        n = struct.unpack_from(">i", buf, i)[0]
        return None, i + 4 + 4 * n
    if t == 12:
        n = struct.unpack_from(">i", buf, i)[0]
        return list(struct.unpack_from(">%dq" % n, buf, i + 4)), i + 4 + 8 * n
    raise ValueError("tipo NBT desconhecido: %d" % t)


def _blocos_do_save(pasta, caixa):
    """Os blocos da decoração do save: {(x, y, z): (o id, as propriedades)}."""
    import zlib
    achados = {}
    region = os.path.join(pasta, "region")
    for nome in sorted(os.listdir(region)):
        if not nome.endswith(".mca"):
            continue
        dados = open(os.path.join(region, nome), "rb").read()
        if len(dados) < 8192 or b"devilsden_decoracao" not in dados[8192:] and False:
            continue
        for k in range(1024):
            off = struct.unpack_from(">I", dados, 4 * k)[0]
            if off >> 8 == 0:
                continue
            p = (off >> 8) * 4096
            n = struct.unpack_from(">I", dados, p)[0]
            if dados[p + 4] != 2:
                continue
            bruto = zlib.decompress(dados[p + 5:p + 4 + n])
            if b"devilsden_decoracao" not in bruto:
                continue
            raiz, _ = _nbt(bruto, 3 + struct.unpack_from(">H", bruto, 1)[0], 10)
            cx, cz = raiz.get("xPos"), raiz.get("zPos")
            if caixa and (cx * 16 + 15 < caixa[0] or cx * 16 > caixa[2] or cz * 16 + 15 < caixa[1] or cz * 16 > caixa[3]):
                continue
            for s in raiz.get("sections") or []:
                bs = s.get("block_states")
                if not bs:
                    continue
                pal = bs.get("palette") or []
                ids = [q for q, e in enumerate(pal) if e.get("Name", "").startswith("devilsden_decoracao:")]
                if not ids:
                    continue
                data = bs.get("data")
                bits = max(4, (len(pal) - 1).bit_length())
                por = 64 // bits
                for idx in range(4096):
                    if data:
                        v = (data[idx // por] & 0xFFFFFFFFFFFFFFFF) >> (bits * (idx % por)) & ((1 << bits) - 1)
                    else:
                        v = 0
                    if v not in ids:
                        continue
                    e = pal[v]
                    x = cx * 16 + (idx & 15)
                    z = cz * 16 + ((idx >> 4) & 15)
                    y = s["Y"] * 16 + (idx >> 8)
                    if caixa and not (caixa[0] <= x <= caixa[2] and caixa[1] <= z <= caixa[3]):
                        continue
                    achados[(x, y, z)] = (e["Name"].split(":")[1], dict(e.get("Properties") or {}))
    return achados


def _caixas_viradas(t, bloco, props):
    """As caixas do bloco (a tabela) viradas pela facing, em px do bloco: [(a máscara, min, max, o centro, os eixos, as meias)]."""
    dele = t["blocos"].get(bloco)
    if dele is None:
        return None
    ch = "%s/%s/%s" % (props.get("estado", "inteiro"), props.get("variante", "0"), props.get("parte", "-"))
    g = dele.get(ch)
    if g is None:
        return None
    rumo = RUMO.get(props.get("facing", "north"), 0)
    out = []
    for e in t["geometrias"][g]:
        m = e[0]
        for _ in range(rumo):
            n = 0
            for dy in (-1, 0, 1):
                for dz in (-1, 0, 1):
                    for dx in (-1, 0, 1):
                        if m & (1 << ((dy + 1) * 9 + (dz + 1) * 3 + (dx + 1))):
                            n |= 1 << ((dy + 1) * 9 + (dx + 1) * 3 + (-dz + 1))
            m = n
        if len(e) == 7:
            a, b = list(e[1:4]), list(e[4:7])
            for _ in range(rumo):
                a = [16 - a[2], a[1], a[0]]
                b = [16 - b[2], b[1], b[0]]
            mn = [min(a[k], b[k]) for k in range(3)]
            mx = [max(a[k], b[k]) for k in range(3)]
            out.append((m, mn, mx, [(mn[k] + mx[k]) / 2 for k in range(3)], [[1, 0, 0], [0, 1, 0], [0, 0, 1]],
                        [(mx[k] - mn[k]) / 2 for k in range(3)], True))
        else:
            c = list(e[1:4])
            eixos = [list(e[4:7]), list(e[7:10]), list(e[10:13])]
            meias = list(e[13:16])
            for _ in range(rumo):
                c = [16 - c[2], c[1], c[0]]
                eixos = [[-u[2], u[1], u[0]] for u in eixos]
            rr = [sum(meias[i] * abs(eixos[i][k]) for i in range(3)) for k in range(3)]
            out.append((m, [c[k] - rr[k] for k in range(3)], [c[k] + rr[k] for k in range(3)], c, eixos, meias, False))
    return out


def _penetra(a, b, d):
    """A penetração (px) da caixa a na b deslocada de d (o eixo separador, como o CaixasDaMobilia.penetracao)."""
    menor = min(min(a[2][k] - (b[1][k] + d[k]), b[2][k] + d[k] - a[1][k]) for k in range(3))
    if menor <= TOLERANCIA or a[6] and b[6]:
        return menor
    cb = [b[3][k] + d[k] for k in range(3)]
    eixos = list(a[4]) + list(b[4])
    for u in a[4]:
        for v in b[4]:
            w = [u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]]
            n = math.sqrt(sum(q * q for q in w))
            if n > 1e-9:
                eixos.append([q / n for q in w])
    for n in eixos:
        pa = sum(a[3][k] * n[k] for k in range(3))
        pb = sum(cb[k] * n[k] for k in range(3))
        ra = sum(a[5][i] * abs(sum(a[4][i][k] * n[k] for k in range(3))) for i in range(3))
        rb = sum(b[5][i] * abs(sum(b[4][i][k] * n[k] for k in range(3))) for i in range(3))
        menor = min(menor, pa + ra - (pb - rb), pb + rb - (pa - ra))
        if menor <= TOLERANCIA:
            return menor
    return menor


def _camada(cxs):
    return min(c[1][1] for c in cxs) >= -TOLERANCIA and max(c[2][1] for c in cxs) <= 1 + TOLERANCIA


def _de_proposito(pa, a, pb, b):
    (ba, qa, ca), (bb, qb, cb) = a, b
    if ba in FORA_DA_REGRA or bb in FORA_DA_REGRA or ba == bb and ba in EMENDAM:
        return True
    if ba == bb and "parte" in qa and qa.get("parte") != qb.get("parte") and qa.get("facing") == qb.get("facing") and pa[1] == pb[1]:
        cab, pes = (pa, pb) if qa["parte"] == "cabeceira" else (pb, pa)
        r = RUMO[qa["facing"]]
        if pes[0] == cab[0] + DX[r] and pes[2] == cab[2] + DZ[r]:
            return True
    # a camada do chão (a geometria rente ao piso, até 1 px): o papel debaixo da beira do móvel
    return _camada(ca) or _camada(cb)


def conta(pasta, caixa=None):
    t = json.loads(open(SAIDA, encoding="utf-8").read())
    blocos = _blocos_do_save(pasta, caixa)
    pecas = {}
    for pos, (b, props) in blocos.items():
        cx = _caixas_viradas(t, b, props)
        if cx:
            pecas[pos] = (b, props, cx)
    por_celula = {}
    for pos, (b, props, cx) in pecas.items():
        m = 0
        for c in cx:
            m |= c[0]
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    if m & (1 << ((dy + 1) * 9 + (dz + 1) * 3 + (dx + 1))):
                        por_celula.setdefault((pos[0] + dx, pos[1] + dy, pos[2] + dz), []).append(pos)
    pares = {}
    for cel, aqui in por_celula.items():
        for s in range(len(aqui)):
            for u in range(s + 1, len(aqui)):
                pa, pb = sorted((aqui[s], aqui[u]))
                if (pa, pb) in pares:
                    continue
                a, b = pecas[pa], pecas[pb]
                if _de_proposito(pa, a, pb, b):
                    pares[(pa, pb)] = 0
                    continue
                d = [16 * (pb[k] - pa[k]) for k in range(3)]
                maior = 0
                for ca in a[2]:
                    for cb in b[2]:
                        maior = max(maior, _penetra(ca, cb, d))
                # o composto no arranjo de propósito: lado a lado (o mesmo y, face com face) e até o teto dele
                if maior > TOLERANCIA and pa[1] == pb[1] and abs(pa[0] - pb[0]) + abs(pa[2] - pb[2]) == 1                         and any({a[0], b[0]} == {c[0], c[1]} and maior <= c[2] + 1e-9 for c in COMPOSTOS):
                    maior = 0
                pares[(pa, pb)] = maior
    brigas = sorted(((p, v) for p, v in pares.items() if v > TOLERANCIA), key=lambda q: -q[1])
    print("a recontagem em %s%s: %d blocos da decoração, %d com a caixa da tabela, %d pares objeto dentro de objeto"
          % (pasta, " na caixa %s" % (caixa,) if caixa else "", len(blocos), len(pecas), len(brigas)))
    for (pa, pb), v in brigas:
        a, b = pecas[pa], pecas[pb]
        print("  %.2f px  %s %s %s  x  %s %s %s" % (v, a[0], json.dumps(a[1], sort_keys=True), list(pa), b[0], json.dumps(b[1], sort_keys=True), list(pb)))
    return len(brigas)


def main():
    if "--conta" in sys.argv:
        k = sys.argv.index("--conta")
        caixa = [int(v) for v in sys.argv[k + 2:k + 6]] if len(sys.argv) >= k + 6 else None
        conta(sys.argv[k + 1], caixa)
        return
    t = tabela()
    novo = texto(t)
    n_caixas = sum(len(g) for g in t["geometrias"])
    giradas = sum(1 for g in t["geometrias"] for e in g if len(e) > 7)
    passam = sum(1 for g in t["geometrias"] if any(e[0] & ~(1 << 13) for e in g))
    if "--confere" in sys.argv:
        velho = open(SAIDA, encoding="utf-8").read() if os.path.exists(SAIDA) else ""
        # o git do Windows devolve o arquivo com o CRLF: o fim de linha não conta
        if velho.replace("\r\n", "\n") != novo:
            print("A TABELA ESTÁ VELHA: rode python lab/caixas_reais.py")
            sys.exit(1)
        print("a tabela está em dia")
        return
    os.makedirs(os.path.dirname(SAIDA), exist_ok=True)
    with open(SAIDA, "w", encoding="utf-8", newline="\n") as f:
        f.write(novo)
    print("%d blocos, %d geometrias (%d passam da célula), %d caixas (%d giradas), %d KB: %s"
          % (len(t["blocos"]), len(t["geometrias"]), passam, n_caixas, giradas, len(novo.encode("utf-8")) // 1024, os.path.relpath(SAIDA, RAIZ)))


if __name__ == "__main__":
    main()
