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
"""
import json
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
        return min(min(cx[2][k], hi[k]) - max(cx[1][k], lo[k]) for k in range(3)) > TOLERANCIA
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
            v = v[0] if isinstance(v, list) else v
            props = dict(p.split("=") for p in k.split(",")) if k else {}
            por_facing.setdefault(props.get("facing"), {})[chave_de(props)] = v
        norte = por_facing.get("north")
        if not norte or set(por_facing) != set(FACINGS):
            raise SystemExit("blockstate sem as quatro facings: " + bloco)
        # as outras facings são o modelo do norte girado de 90 em 90 graus (a conta gira pelo rumo)
        for q, fc in enumerate(FACINGS):
            for ch, v in por_facing[fc].items():
                n = norte.get(ch)
                if n is None or v["model"] != n["model"] or v.get("x", 0) != n.get("x", 0) or (v.get("y", 0) - n.get("y", 0) - 90 * q) % 360:
                    raise SystemExit("a facing %s de %s %s não é o norte girado" % (fc, bloco, ch))
        dele = {}
        for ch in sorted(norte):
            v = norte[ch]
            gx, gy = v.get("x", 0), v.get("y", 0)
            geo = tuple(tuple(linha(caixa(e, gx, gy))) for e in mods.elementos(v["model"]))
            if geo not in indice:
                indice[geo] = len(geometrias)
                geometrias.append([list(e) for e in geo])
            dele[ch] = indice[geo]
        blocos[bloco] = dele
    return {"tolerancia": TOLERANCIA, "geometrias": geometrias, "blocos": blocos}


def texto(t):
    # uma geometria por linha: o diff do git mostra o modelo que mudou
    partes = ['{"tolerancia":%s,"geometrias":[' % json.dumps(t["tolerancia"])]
    partes.append(",\n".join(json.dumps(g, separators=(",", ":")) for g in t["geometrias"]))
    partes.append('],"blocos":{')
    partes.append(",\n".join('"%s":%s' % (b, json.dumps(v, separators=(",", ":"), sort_keys=True)) for b, v in sorted(t["blocos"].items())))
    partes.append("}}\n")
    return "".join(partes)


def main():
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
