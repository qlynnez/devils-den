# -*- coding: utf-8 -*-
"""As FICHAS dos tipos de veículo para o jogo (TipoDeCarro.java), tiradas do modelo que lab/gera_carros.py faz e do
META de cada veículo de lab/veiculos/. Imprime as linhas do enum; o CarrosTest confere que o modelo e a ficha batem.

O que sai do modelo (e não do META, para não errar à mão):
- o comprimento, a largura e o perfil da geometria normal (a forma 0 de cada zona, sem os acessórios);
- o perfil de cada acessório (o grupo extra_*) que sobe acima do veículo: {de, até, altura, bit};
- quais acessórios ficam no teto (o veículo virado de teto para baixo não os tem: arrancados);
- o quanto o teto afundado desce e as formas que cada zona tem;
- na frente reta, o avanço de cada forma da frente (o que a batida soltou passa da ponta: amassados.avanco_da_frente).

    python lab/tipos_java.py            todas as fichas
    python lab/tipos_java.py onibus     só as pedidas
"""
import math
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import amassados  # noqa: E402
import gera_carros as g  # noqa: E402

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

# os 4 carros do começo não têm META: as medidas que o jogo já usa (TipoDeCarro.java: o perfil aprovado no M4a) e a
# abertura do porta-malas
CARROS = {
    "hatch": dict(tipo="HATCH", abertura=1.5, eixoFrente=-18, eixoTras=17, massa=1.0, fundoSemRodas=3, portas=7, tampaDeLado=False,
                  perfil=[[-29, -9, 13], [-9, 25, 23], [25, 29, 13]]),
    "seda": dict(tipo="SEDA", abertura=1.2, eixoFrente=-22, eixoTras=22, massa=1.2, fundoSemRodas=3, portas=7, tampaDeLado=False,
                 perfil=[[-34, -11, 13], [-11, 18, 23], [18, 34, 14]]),
    "picape": dict(tipo="PICAPE", abertura=-1.5, eixoFrente=-24, eixoTras=23, massa=1.6, fundoSemRodas=3, portas=7, tampaDeLado=False,
                   perfil=[[-37, -14, 13], [-14, 6, 24], [6, 37, 18]]),
    "van": dict(tipo="VAN", abertura=1.4, eixoFrente=-21, eixoTras=21, massa=1.8, fundoSemRodas=3, portas=7, tampaDeLado=False,
                perfil=[[-34, -28, 12], [-28, 34, 30]]),
}
CATEGORIA = {"moto": "MOTO", "bicicleta": "BICICLETA", "onibus": "ONIBUS", "policia": "SERVICO", "ambulancia": "SERVICO", "bombeiro": "SERVICO",
             "caminhao_bau": "CAMINHAO", "caminhao_tanque": "CAMINHAO", "caminhao_aberto": "CAMINHAO", "basculante": "CAMINHAO"}


def normal(c):
    gr = c["grupo"]
    if gr.startswith("extra_") or gr in ("aros",):
        return False
    if "__" in gr:
        return gr.endswith("_0")
    return c.get("classe") != "adesivo"


def extra_de(m, c):
    """O grupo extra_* do cubo (ele ou um pai), ou None. As formas amassadas de um acessório (as folhas das portas do vagão do
    metrô: "extra_porta_e0__lado_e_1") são dele: o nome é o de antes do "__"."""
    gr = c["grupo"]
    while gr and gr != "carro":
        if gr.startswith("extra_"):
            return gr[6:].split("__")[0]
        gr = m.pais.get(gr, "carro")
    return None


def fora_da_caixa(m, c, meta):
    """O cubo fica fora das medidas da ficha? Os engates dos trens (o passo, de engate a engate, é outra medida:
    Ficha.trilho) e os grupos do META "foraDaCaixa" (a lança do reach stacker: só desenho, como os espelhos), com os filhos."""
    fora = set(meta.get("foraDaCaixa", ())) | {"engates"}
    gr = c["grupo"]
    while gr and gr != "carro":
        if gr.split("__")[0] in fora:
            return True
        gr = m.pais.get(gr, "carro")
    return False


def perfil(cubos, passo=1):
    """O perfil (a altura do teto ao longo do comprimento) em trechos de altura igual: [[de, até, alto]]."""
    z0 = math.floor(min(c["de"][2] for c in cubos))
    z1 = math.ceil(max(c["ate"][2] for c in cubos))
    altos = []
    for z in range(z0, z1):
        alto = 0
        for c in cubos:
            if c["de"][2] < z + 1 and c["ate"][2] > z and c["ate"][2] - c["de"][2] > 0:
                alto = max(alto, c["ate"][1])
        altos.append(math.ceil(alto - 1e-6))
    trechos = []
    for i, a in enumerate(altos):
        if trechos and trechos[-1][2] == a:
            trechos[-1][1] = z0 + i + 1
        else:
            trechos.append([z0 + i, z0 + i + 1, a])
    return trechos


def ficha(nome):
    m = g.gerar(nome)
    meta = dict(CARROS.get(nome, {}))
    meta.update(g.METAS.get(nome, {}))
    base = [c for c in m.cubos if normal(c) and c["grupo"] != "rodas" or c["grupo"] == "rodas"]
    base = [c for c in base if extra_de(m, c) is None and not fora_da_caixa(m, c, meta)]
    largura = round(max(c["ate"][0] for c in base) - min(c["de"][0] for c in base), 3)
    comprimento = round(max(c["ate"][2] for c in base) - min(c["de"][2] for c in base), 3)
    # o perfil da base: o do META (medido pelo agente com os grupos girados, que esta conta não gira) ou, sem ele,
    # o tirado do modelo
    p = [list(t) for t in meta["perfil"]] if "perfil" in meta else perfil(base)
    # os acessórios: o nome (em ordem alfabética: o bit) e o trecho do perfil que sobe acima do veículo
    nomes = sorted(gr[6:] for gr in m.grupos if gr.startswith("extra_") and "__" not in gr)
    entradas = []
    no_teto = []
    alto_base = max(t[2] for t in p)
    for bit, n in enumerate(nomes):
        cs = [c for c in m.cubos if extra_de(m, c) == n and c["ate"][2] - c["de"][2] > 0]
        if not cs:
            continue
        de = math.floor(min(c["de"][2] for c in cs))
        ate = math.ceil(max(c["ate"][2] for c in cs))
        alto = math.ceil(max(c["ate"][1] for c in cs) - 1e-6)
        baixo = min(c["de"][1] for c in cs)
        # sobe acima do perfil ali?
        ali = max([t[2] for t in p if t[0] < ate and t[1] > de] or [0])
        if n in meta.get("perfilExtras", {}):
            # o que o agente mediu (o defletor girado, a carga)
            de, ate, alto = meta["perfilExtras"][n]
            entradas.append([de, ate, alto, bit])
        elif alto > ali:
            entradas.append([max(de, p[0][0]), min(ate, p[-1][1]), alto, bit])
        if baixo >= alto_base - 2:
            no_teto.append(bit)
    chances = [meta.get("extras", {}).get(n, 0.0) for n in nomes]
    # o teto afundado: o alto do teto normal menos o do afundado
    altos = {}
    for c in m.cubos:
        gr = c["grupo"]
        if "__teto_" in gr and c["de"][1] != c["ate"][1]:
            f = int(gr.rsplit("_", 1)[1])
            altos[f] = max(altos.get(f, 0), c["ate"][1])
    afunda = round(altos[0] - altos[2]) if 0 in altos and 2 in altos else 0
    # as formas de cada zona (a máscara: o bit f se o modelo tem a forma f)
    formas = []
    for zona in amassados.ZONAS:
        mascara = 0
        for gr in m.grupos:
            if f"__{zona}_" in gr:
                mascara |= 1 << int(gr.rsplit("_", 1)[1])
        formas.append(mascara or 1)
    avanco = amassados.avanco_da_frente(m) if nome in amassados.FRENTE_RETA else None
    return dict(nome=nome, meta=meta, m=m, largura=largura, comprimento=comprimento, perfil=p, entradas=entradas, nomes=nomes,
                chances=chances, no_teto=no_teto, afunda=afunda, formas=formas, avanco=avanco)


def java(f):
    meta = f["meta"]
    tipo = meta.get("tipo", f["nome"].upper())
    cat = meta.get("categoria", CATEGORIA.get(f["nome"], "CARRO"))
    linhas = [f"{tipo}(new Ficha(Categoria.{cat}, {f['comprimento']:g}, {f['largura']:g})"]
    linhas.append(f".abertura({meta.get('abertura', 0.0)}F{', true' if meta.get('tampaDeLado') else ''})")
    linhas.append(f".eixos({meta.get('eixoFrente', 0)}, {meta.get('eixoTras', 0)}).massa({meta.get('massa', 1.0)}F)")
    if meta.get("portas", 7) != 7:
        linhas.append(f".portas({meta['portas']})")
    if "passo" in meta:
        # os de trilho (M4A1b): o passo (de engate a engate), a meia distância entre os pivôs dos truques e o raio da roda
        linhas.append(f".trilho({meta['passo']}, {meta['truque']}, {meta['raio']})")
    if meta.get("corre"):
        linhas.append(f".corre({meta['corre']})")
    if f["nome"] == "onibus":
        linhas.append(".portasADireita()")
    if meta.get("portasDobraveis"):
        linhas.append(".portasDobraveis()")
    if meta.get("fundoSemRodas", 3) != 3:
        linhas.append(f".semRodas({meta['fundoSemRodas']})")
    if f["afunda"] != 3:
        linhas.append(f".afunda({f['afunda']})")
    if f["avanco"] is not None:
        linhas.append(".frenteReta(new int[][] {" + ", ".join(f"{{{a}, {b}}}" for a, b in f["avanco"]) + "})")
    if any(x != (1 << amassados_formas(z)) - 1 for z, x in zip(amassados.ZONAS, f["formas"])):
        linhas.append(".formas(" + ", ".join(f"0b{x:b}" for x in f["formas"]) + ")")
    if f["nomes"]:
        nomes = ", ".join(f'"{n}"' for n in f["nomes"])
        chances = ", ".join(f"{c:g}" for c in f["chances"])
        teto = "".join(f", {b}" for b in f["no_teto"])
        linhas.append(f".extras(new String[] {{{nomes}}}, new double[] {{{chances}}}{teto})")
    if "secao" in meta:
        linhas.append(".secao(new double[][] {" + ", ".join(f"{{{x:g}, {y:g}}}" for x, y in meta["secao"]) + "})")
    per = ", ".join(f"{{{a}, {b}, {c}}}" for a, b, c in f["perfil"])
    ent = "".join(f", {{{a}, {b}, {c}, {d}}}" for a, b, c, d in f["entradas"])
    linhas.append(f".perfil(new int[][] {{{per}{ent}}})),")
    return "\t" + "\n\t\t\t".join(linhas)


def amassados_formas(zona):
    return len(amassados.FORMAS[zona])


if __name__ == "__main__":
    pedidos = sys.argv[1:] or list(g.TIPOS)
    for nome in pedidos:
        f = ficha(nome)
        print(java(f))
        print(f"\t// {nome}: {len(f['m'].cubos)} cubos, textura {f['m'].lado}x{f['m'].altura_textura}, no teto {f['no_teto']}")
