# -*- coding: utf-8 -*-
"""AS PEÇAS DAS FAMÍLIAS da criatura (a Alpha jogável, a frente V2, o pacote 2, 20/11/2026): a base comum e o gerador.

Cada família de partes do fenótipo (o `Fenotipo.FAMILIAS` do mod: os tumores, a espinha, as cabeças, as bocas, os brotos, os tocos, a crosta,
os vestígios, as massas e os braços) mora num arquivo `lab/criaturas/partes_<família>.py`, que devolve as peças dela (`pecas()`). Este
arquivo escreve cada peça como um `.bbmodel` no FORMATO 1 da biblioteca (o doc 21, 2.4: o JSON do Blockbench 4.5, a UV de caixa, a
resolução 128 x 128, o campo "devilsden" com a peça e a família), na pasta da biblioteca do mod, onde o jogo lê todas no recarregar dos
recursos (o `BibliotecaDePecas`) e a `MontagemDoFenotipo` as põe pelo `porPeca`.

O DESENHO DE UMA PEÇA (as regras do `Montagem.Rascunho.porPeca`): UM grupo de cima, com o pivô em (0, 0, 0), a BASE da peça (o ponto da
superfície do osso onde ela nasce); a peça cresce para +Y do Blockbench (o "para cima" do modelo, que o `grausParaNormal` põe na NORMAL de fora
da superfície); os subgrupos viram partes `<nome>_<subgrupo>` (o nome único na árvore). Os cubos não giram (o que gira é o grupo). A escala
da instância multiplica os cubos e os deslocamentos: a peça se desenha no tamanho MAIOR que o fenótipo pede (o `tamanho` dele é a maior
medida), e a instância só encolhe (ou cresce até ~1,3 x no jitter da montagem). O começo do NOME do cubo escolhe o nível de detalhe
(`sempre`, `detalhe`, `fino`; sem o prefixo, o maior cubo da parte é SEMPRE e os outros DETALHE: a `Montagem.classificar`).

A UV: a pele é ruído em toda a textura (o `lab/gera_pele_criatura.py`), então duas peças podem ler o mesmo pedaço; cada peça empacota os
cubos dela na faixa de baixo (as linhas 88 a 128, as que o corpo do trailer não usa), com a pegada medida no tamanho do desenho x a folga
de 1,3 (a instância maior do jitter): toda pegada fica dentro do quadro (a lição a-uv-fora-do-quadro-le-o-vizinho).

    python lab/criaturas/partes_base.py             escreve as peças no mod e diz as contas
    python lab/criaturas/partes_base.py --conferir  as peças do mod estão em dia com o lab? (sai com 1 se não)
    python lab/criaturas/partes_base.py --lista     as peças, a família, os cubos e a maior medida
"""
import importlib
import json
import math
import os
import sys
import uuid

AQUI = os.path.dirname(os.path.abspath(__file__))
LAB = os.path.dirname(AQUI)
if LAB not in sys.path:
    sys.path.insert(0, LAB)
from criaturas import corpo as CP  # noqa: E402

FORMATO = CP.FORMATO
LADO_UV = CP.LADO_UV
FAIXA_UV = 88                 # o Montagem.Rascunho.UV_FAIXA: o corpo do trailer usa até a linha 86
FOLGA_UV = 1.3                # a instância maior do jitter da montagem
FAMILIAS = ("tumores", "espinha", "cabecas", "bocas", "brotos", "tocos", "crosta", "vestigios", "massas", "bracos")
GERADOR = "lab/criaturas/partes_base.py"
# A MAIOR MEDIDA de cada peça-base (px), a mesma do `MontagemDoFenotipo.MEDIDAS` do mod (o teste confere): toda variante é escalada para ela, e
# a instância é o `tamanho` do fenótipo / ela (até 1, com o jitter da montagem por cima). Nos braços, o nó, a espora, a palma e a garra
# estão desenhados na grossura 1 (a montagem os escala pela grossura).
MEDIDAS = {
    "tumor_0": 6.0, "tumor_1": 6.0, "tumor_2": 6.0, "tumor_3": 6.0,
    "vertebra": 2.5, "espinho": 4.8, "costela": 5.0,
    "cabeca_atrofiada": 4.5,
    "mandibula_partida_e": 3.5, "mandibula_partida_d": 3.5, "boca_vertical": 6.0,
    "broto": 7.0, "toco": 6.0,
    "placa_0": 5.0, "placa_1": 5.0, "placa_2": 5.0,
    "bota": 5.0, "capacete": 5.0, "alca": 6.0,
    "massa_arrastada": 12.2,
    "no": 2.0, "espora": 2.0, "palma": 2.6, "garra": 1.4,
}
NS = uuid.uuid5(uuid.NAMESPACE_URL, "devilsden/criaturas/partes")

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass


# ======================================================================================== o desenho
class Cubo:
    """Um cubo da peça, em px do Blockbench (X para a direita, Y para cima, Z para trás), absoluto (o pivô da peça é a origem)."""

    def __init__(self, nome, de, ate):
        self.nome = nome
        self.de = [float(a) for a in de]
        self.ate = [float(a) for a in ate]
        for i in range(3):
            if self.ate[i] < self.de[i]:
                self.de[i], self.ate[i] = self.ate[i], self.de[i]

    @property
    def medidas(self):
        return [self.ate[i] - self.de[i] for i in range(3)]


def caixa(nome, centro, medidas, base=None):
    """O cubo pelo centro em X e Z e pela medida; `base` dá o Y de baixo (senão o centro[1] é o meio)."""
    cx, cy, cz = centro
    w, h, d = medidas
    y0 = base if base is not None else cy - h / 2.0
    return Cubo(nome, (cx - w / 2.0, y0, cz - d / 2.0), (cx + w / 2.0, y0 + h, cz + d / 2.0))


class Grupo:
    """Um grupo (uma parte): o nome, o pivô (absoluto), a rotação (graus, no espaço do Blockbench), os cubos e os subgrupos."""

    def __init__(self, nome, origem=(0.0, 0.0, 0.0), cubos=(), filhos=(), rotacao=(0.0, 0.0, 0.0)):
        self.nome, self.origem, self.rotacao = nome, [float(a) for a in origem], [float(a) for a in rotacao]
        self.cubos, self.filhos = list(cubos), list(filhos)

    def todos_os_cubos(self):
        yield from self.cubos
        for f in self.filhos:
            yield from f.todos_os_cubos()


class Peca:
    """Uma peça da biblioteca: o nome (único na biblioteca: é o nome do arquivo), a família e o grupo de cima."""

    def __init__(self, nome, familia, grupo, nota=""):
        if grupo.origem != [0.0, 0.0, 0.0]:
            raise ValueError(f"a peça {nome}: o grupo de cima tem o pivô na base, em (0, 0, 0)")
        self.nome, self.familia, self.grupo, self.nota = nome, familia, grupo, nota

    def maior_medida(self):
        """A maior medida da peça (px), na caixa de todos os cubos (o `tamanho` do fenótipo é ela)."""
        cubos = list(self.grupo.todos_os_cubos())
        mn = [min(c.de[i] for c in cubos) for i in range(3)]
        mx = [max(c.ate[i] for c in cubos) for i in range(3)]
        return max(mx[i] - mn[i] for i in range(3))


def base_de(nome):
    """A peça-base de uma variante: `tumor_0_v2` -> `tumor_0`."""
    i = nome.rfind("_v")
    if i < 0 or not nome[i + 2:].isdigit():
        raise ValueError(f"a peça {nome} não termina em _v<k>")
    return nome[:i]


def _escalar(g, k):
    g.origem = [a * k for a in g.origem]
    for c in g.cubos:
        c.de, c.ate = [a * k for a in c.de], [a * k for a in c.ate]
    for f in g.filhos:
        _escalar(f, k)


def normalizar(peca):
    """Escala a peça (os cubos e os pivôs, em volta da base) para a maior medida da peça-base (`MEDIDAS`)."""
    alvo = MEDIDAS[base_de(peca.nome)]
    _escalar(peca.grupo, alvo / peca.maior_medida())
    return peca


def jitter(chave, a, b):
    """Um número de a a b pela chave (o mesmo em qualquer máquina: o SHA da chave, não o random)."""
    import hashlib
    h = int.from_bytes(hashlib.sha256(chave.encode("utf-8")).digest()[:8], "big")
    return a + (b - a) * (h / 2.0 ** 64)


# ======================================================================================== o arquivo (o formato 1)
def _uuid(chave):
    return str(uuid.uuid5(NS, chave))


def _r(v, n=4):
    v = round(float(v), n)
    return 0.0 if v == 0 else v


def _faces(u, v, w, h, d):
    return {
        "north": {"uv": [u + d, v + d, u + d + w, v + d + h], "texture": 0},
        "east": {"uv": [u, v + d, u + d, v + d + h], "texture": 0},
        "south": {"uv": [u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h], "texture": 0},
        "west": {"uv": [u + d + w, v + d, u + 2 * d + w, v + d + h], "texture": 0},
        "up": {"uv": [u + d + w, v + d, u + d, v], "texture": 0},
        "down": {"uv": [u + d + 2 * w, v, u + d + w, v + d], "texture": 0},
    }


def empacotar(peca):
    """A UV de cada cubo na faixa de baixo (88 a 128): a pegada da UV de caixa, 2(d + w) x (d + h), no tamanho do desenho x a folga."""
    u, v, alto = 0, FAIXA_UV, 0
    uvs = {}
    for c in peca.grupo.todos_os_cubos():
        w, h, d = (m * FOLGA_UV for m in c.medidas)
        larg, alt = int(math.ceil(2 * (d + w))), int(math.ceil(d + h))
        if larg > LADO_UV or alt > LADO_UV - FAIXA_UV:
            raise ValueError(f"a peça {peca.nome}: o cubo {c.nome} não cabe na faixa da UV ({larg} x {alt})")
        if u + larg > LADO_UV:
            u, v, alto = 0, v + alto, 0
        if v + alt > LADO_UV:
            u, v, alto = 0, FAIXA_UV, 0          # a faixa recomeça: a pele é ruído, dois cubos podem ler o mesmo pedaço
        uvs[id(c)] = (u, v)
        u += larg
        alto = max(alto, alt)
    return uvs


def bbmodel(peca):
    """O .bbmodel da peça no formato 1 (o mesmo JSON do corpo do trailer, sem estados)."""
    uvs = empacotar(peca)
    elementos = []

    def grupo(g, caminho):
        filhos = []
        for k, c in enumerate(g.cubos):
            u, v = uvs[id(c)]
            w, h, d = c.medidas
            ident = _uuid(f"{peca.nome}/{caminho}/{k}/{c.nome}")
            elementos.append({
                "name": c.nome, "box_uv": True, "rescale": False, "locked": False, "render_order": "default",
                "allow_mirror_modeling": False, "from": [_r(a) for a in c.de], "to": [_r(a) for a in c.ate], "autouv": 0, "color": k % 8,
                "origin": [_r(a) for a in g.origem], "uv_offset": [u, v], "faces": _faces(u, v, _r(w), _r(h), _r(d)),
                "type": "cube", "uuid": ident})
            filhos.append(ident)
        filhos += [grupo(f, caminho + "/" + f.nome) for f in g.filhos]
        saida = {"name": g.nome, "origin": [_r(a) for a in g.origem], "color": 0, "uuid": _uuid(f"{peca.nome}/{caminho}#grupo"),
                 "export": True, "mirror_uv": False, "isOpen": True, "locked": False, "visibility": True, "autouv": 0, "children": filhos}
        if any(abs(a) > 1e-9 for a in g.rotacao):
            saida["rotation"] = [_r(a) for a in g.rotacao]
        return saida

    outliner = [grupo(peca.grupo, peca.grupo.nome)]
    return {
        "meta": {"format_version": "4.5", "model_format": "modded_entity", "box_uv": True},
        "name": peca.nome, "model_identifier": peca.nome, "modded_entity_version": "1.17", "visible_box": [1, 1, 0],
        "variable_placeholders": "", "variable_placeholder_buttons": [], "timeline_setups": [], "unhandled_root_fields": {},
        "resolution": {"width": LADO_UV, "height": LADO_UV},
        "elements": elementos, "outliner": outliner, "textures": [], "animations": [],
        "devilsden": {"formato": FORMATO, "peca": peca.nome, "familia": peca.familia, "gerado_por": GERADOR,
                      "maior_medida": _r(peca.maior_medida(), 3), "nota": peca.nota},
    }


def texto(peca):
    return json.dumps(bbmodel(peca), ensure_ascii=False, indent=1) + "\n"


# ======================================================================================== as famílias
def modulo(familia):
    return importlib.import_module("criaturas.partes_" + familia)


def todas():
    """Todas as peças das 10 famílias, na ordem, conferidas: o nome único na biblioteca, a família certa, o grupo de cima na base."""
    pecas, nomes = [], set()
    for fam in FAMILIAS:
        for p in modulo(fam).pecas():
            if p.familia != fam:
                raise ValueError(f"a peça {p.nome} diz a família {p.familia}, no arquivo da família {fam}")
            if p.nome in nomes or p.nome == CP.NOME_DO_CORPO:
                raise ValueError(f"a peça {p.nome} se repete na biblioteca")
            nomes.add(p.nome)
            pecas.append(normalizar(p))
    cubos = {}
    for p in pecas:                      # o orçamento do desenho conta os cubos pela peça-base (a MontagemDoFenotipo.CUBOS)
        n = sum(1 for _ in p.grupo.todos_os_cubos())
        if cubos.setdefault(base_de(p.nome), n) != n:
            raise ValueError(f"a peça {p.nome} tem {n} cubos, e as outras variantes da {base_de(p.nome)}, {cubos[base_de(p.nome)]}")
    return pecas


def arquivo(peca):
    return os.path.join(CP.BIBLIOTECA, peca.nome + ".bbmodel")


def escrever():
    pecas = todas()
    os.makedirs(CP.BIBLIOTECA, exist_ok=True)
    vivos = {p.nome + ".bbmodel" for p in pecas} | {CP.NOME_DO_CORPO + ".bbmodel"}
    sobras = [f for f in os.listdir(CP.BIBLIOTECA) if f.endswith(".bbmodel") and f not in vivos]
    for f in sobras:                     # a peça que saiu do lab sai do mod (só as das famílias: o corpo é do gera_criatura)
        bb = json.load(open(os.path.join(CP.BIBLIOTECA, f), encoding="utf-8"))
        if bb.get("devilsden", {}).get("gerado_por") == GERADOR:
            os.remove(os.path.join(CP.BIBLIOTECA, f))
    for p in pecas:
        with open(arquivo(p), "w", encoding="utf-8", newline="\n") as fh:
            fh.write(texto(p))
    return pecas


def conferir():
    erros = []
    for p in todas():
        a = arquivo(p)
        if not os.path.exists(a):
            erros.append(f"falta {os.path.basename(a)}")
        elif open(a, encoding="utf-8", newline="").read().replace(chr(13) + chr(10), chr(10)) != texto(p):   # o Git do Windows pode pôr o CRLF
            erros.append(f"{os.path.basename(a)} está diferente do lab")
    return erros


def main(argv):
    if "--conferir" in argv:
        erros = conferir()
        for e in erros:
            print("  ", e)
        print("as peças das famílias:", "EM DIA" if not erros else f"{len(erros)} diferenças")
        return 1 if erros else 0
    if "--lista" in argv:
        for p in todas():
            print(f"{p.familia:10s} {p.nome:26s} {sum(1 for _ in p.grupo.todos_os_cubos()):2d} cubos, a maior medida {p.maior_medida():5.2f} px"
                  f"  {p.nota}")
        return 0
    pecas = escrever()
    por = {}
    for p in pecas:
        por.setdefault(p.familia, []).append(p)
    print(f"as peças das famílias: {len(pecas)} escritas em {CP.BIBLIOTECA}")
    for fam in FAMILIAS:
        ps = por.get(fam, [])
        print(f"  {fam:10s} {len(ps):2d} peças, {sum(sum(1 for _ in p.grupo.todos_os_cubos()) for p in ps):3d} cubos")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
