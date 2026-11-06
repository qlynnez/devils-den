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
    # o perfil dos acessórios que o próprio modelo mede (a atualização de variação, 17/10/2026: a carga no teto e na caçamba,
    # lab/veiculos/_carga_no_carro.py, com a bicicleta e a moto embutidas, de grupos girados que esta conta não gira)
    if getattr(m, "perfil_extras", None):
        pe = dict(meta.get("perfilExtras", {}))
        pe.update(m.perfil_extras)
        meta["perfilExtras"] = pe
    base = [c for c in m.cubos if normal(c) and c["grupo"] != "rodas" or c["grupo"] == "rodas"]
    base = [c for c in base if extra_de(m, c) is None and not fora_da_caixa(m, c, meta)]
    largura = round(max(c["ate"][0] for c in base) - min(c["de"][0] for c in base), 3)
    comprimento = round(max(c["ate"][2] for c in base) - min(c["de"][2] for c in base), 3)
    # a Ficha do jogo é de px inteiros: o decalque a 0,3 px da lataria (a chama, a faixa da frota da 4C) ou a ponta de meio px sobe ao inteiro de
    # cima (a frente 4C, 05/11/2026; os de antes já eram inteiros e não mudam)
    largura = math.ceil(largura - 1e-6) if abs(largura - round(largura)) > 1e-6 else round(largura)
    comprimento = math.ceil(comprimento - 1e-6) if abs(comprimento - round(comprimento)) > 1e-6 else round(comprimento)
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
        if n in meta.get("semPerfil", ()):
            # o acessório só de desenho (a frente 4C: o cesto da escada, que sobe com ela): o bit fica, a colisão não
            pass
        elif n in meta.get("perfilExtras", {}):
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
    if meta.get("desenho"):
        # a exceção do raio (a base 9, a frente 3C; a escada erguida do auto-escada da 4C): até onde vai a parte só de desenho (px)
        linhas.append(f".desenho({meta['desenho']})")
    per = ", ".join(f"{{{a}, {b}, {c}}}" for a, b, c in f["perfil"])
    ent = "".join(f", {{{a}, {b}, {c}, {d}}}" for a, b, c, d in f["entradas"])
    linhas.append(f".perfil(new int[][] {{{per}{ent}}})),")
    return "\t" + "\n\t\t\t".join(linhas)


def amassados_formas(zona):
    return len(amassados.FORMAS[zona])


# ============================================================================================ os aviões (M4A2a)


def _av():
    pasta = os.path.join(os.path.dirname(os.path.abspath(__file__)), "veiculos")
    if pasta not in sys.path:
        sys.path.insert(0, pasta)
    import _aviao
    return _aviao


def cantos_girados(c):
    """Os oito cantos do cubo, girados em volta do pivô como o Blockbench guarda (Rz·Ry·Rx, em graus)."""
    R = _av().matriz(c.get("rot"))
    pv = c.get("pivo") or [0, 0, 0]
    saida = []
    for i in range(8):
        p = [c["ate"][k] if (i >> k) & 1 else c["de"][k] for k in range(3)]
        q = [p[k] - pv[k] for k in range(3)]
        saida.append([pv[k] + sum(R[k][j] * q[j] for j in range(3)) for k in range(3)])
    return saida


def ficha_aviao(nome, m, meta):
    """A ficha de um tipo de avião: o comprimento e a largura da geometria normal (girada), as formas de cada zona, os
    acessórios, o RAIO (px: o canto mais longe da origem, de todo cubo e de toda caixa; a regra dos 10 m: o ALCANCE fica 11) e
    as CAIXAS da colisão (as do modelo, m.caixas: inteiras para fora; o acessório pelo nome vira o bit)."""
    base = [c for c in m.cubos if normal(c) and extra_de(m, c) is None and not c["grupo"].startswith(("vidro_", "perto_", "rodas", "aros"))
            and c["de"] != c["ate"]]
    pts = [p for c in base for p in cantos_girados(c)]
    e = getattr(m, "escala", 1)
    largura = math.ceil(e * (max(p[0] for p in pts) - min(p[0] for p in pts)) - 1e-6)
    comprimento = math.ceil(e * (max(p[2] for p in pts) - min(p[2] for p in pts)) - 1e-6)
    nomes = sorted(gr[6:] for gr in m.grupos if gr.startswith("extra_") and "__" not in gr)
    chances = [meta.get("extras", {}).get(n, 0.0) for n in nomes]
    formas = []
    for zona in amassados.ZONAS:
        mascara = 0
        for gr in m.grupos:
            if f"__{zona}_" in gr:
                mascara |= 1 << int(gr.rsplit("_", 1)[1])
        formas.append(mascara or 1)
    caixas = []
    # a fuselagem: as caixas não passam das pontas da seção (a ponta de meio px, como a da cauda em -102,5, arredonda para dentro:
    # a caixa que passasse entraria na da vizinha, e a célula da junta teria dois donos; a crítica, 4)
    fuselagem = meta.get("papel") in ("NARIZ", "TONEL", "TONEL_ASA", "CAUDA")
    z_de = math.ceil(min(p[2] for p in pts) - 1e-6)
    z_ate = math.floor(max(p[2] for p in pts) + 1e-6)
    for k in m.caixas:
        lo = [math.floor(v + 1e-6) for v in k[:3]]
        hi = [math.ceil(v - 1e-6) for v in k[3:6]]
        # a grossura mínima de 9 px (0,5625 m) em cada eixo (a crítica, 5: mais fina, a Pegada perde a célula em parte das
        # colunas): a caixa fina cresce para os dois lados
        for i in range(3):
            if hi[i] - lo[i] < 9:
                c = (lo[i] + hi[i]) / 2
                lo[i], hi[i] = math.floor(c - 4.5), math.ceil(c + 4.5)
        if fuselagem and len(k) <= 6:
            lo[2], hi[2] = max(lo[2], z_de), min(hi[2], z_ate)
        linha = lo + hi
        if len(k) > 6:
            linha.append(nomes.index(k[6]))
        caixas.append(linha)
    raio = 0.0
    escala = getattr(m, "escala", 1)
    for c in m.cubos:
        for p in cantos_girados(c):
            # a peça em meia escala (as asas, a deriva): o jogo desenha x2
            raio = max(raio, escala * math.sqrt(sum(v * v for v in p)))
    for k in caixas:
        for i in range(8):
            p = [k[3 + j] if (i >> j) & 1 else k[j] for j in range(3)]
            raio = max(raio, math.sqrt(sum(v * v for v in p)))
    return dict(nome=nome, meta=meta, m=m, largura=largura, comprimento=comprimento, nomes=nomes, chances=chances, formas=formas,
                caixas=caixas, raio=math.ceil(raio - 1e-6))


def java_aviao(f):
    meta = f["meta"]
    linhas = [f"{meta['tipo']}(new Ficha(Categoria.AVIAO, {f['comprimento']}, {f['largura']}).abertura(0.0F).eixos(0, 0).massa({meta['massa']}F)"
              f".portas({meta.get('portas', 0)}).semRodas(0).afunda(0)"]
    linhas.append(".formas(" + ", ".join(f"0b{x:b}" for x in f["formas"]) + ")")
    if f["nomes"]:
        nomes = ", ".join(f'"{n}"' for n in f["nomes"])
        chances = ", ".join(f"{c:g}" for c in f["chances"])
        linhas.append(f".extras(new String[] {{{nomes}}}, new double[] {{{chances}}})")
    caixas = ", ".join("{" + ", ".join(str(v) for v in k) + "}" for k in f["caixas"])
    escala = getattr(f["m"], "escala", 1)
    linhas.append(f".raio({f['raio']}){'.escala(%d)' % escala if escala != 1 else ''}.caixas(new int[][] {{{caixas}}})),")
    return "\t" + "\n\t\t\t".join(linhas)


def java_militar_de_caixas(f):
    """A ficha de um militar de CAIXAS explícitas (M4A4, 15/10/2026: o helicóptero e o caça): a conta da seção de avião
    (ficha_aviao: o comprimento e a largura da geometria normal, as caixas com a grossura mínima de 9 px, o RAIO), mas na
    Categoria.MILITAR, com a origem no chão (a Postura assenta), as portas, a corrida e os acessórios do META."""
    meta = f["meta"]
    linhas = [f"{meta['tipo']}(new Ficha(Categoria.MILITAR, {f['comprimento']}, {f['largura']}).abertura({meta.get('abertura', 0.0)}F)"
              f".eixos({meta.get('eixoFrente', 0)}, {meta.get('eixoTras', 0)}).massa({meta['massa']}F)"
              f".portas({meta.get('portas', 0)}){'.corre(%d)' % meta['corre'] if meta.get('corre') else ''}.semRodas(0).afunda(0)"]
    linhas.append(".formas(" + ", ".join(f"0b{x:b}" for x in f["formas"]) + ")")
    if f["nomes"]:
        nomes = ", ".join(f'"{n}"' for n in f["nomes"])
        chances = ", ".join(f"{c:g}" for c in f["chances"])
        linhas.append(f".extras(new String[] {{{nomes}}}, new double[] {{{chances}}})")
    caixas = ", ".join("{" + ", ".join(str(v) for v in k) + "}" for k in f["caixas"])
    linhas.append(f".raio({f['raio']}).caixas(new int[][] {{{caixas}}})),")
    return "\t" + "\n\t\t\t".join(linhas)


def _n(v):
    return f"{v:.4f}".rstrip("0").rstrip(".") if abs(v - round(v)) > 1e-9 else str(int(round(v)))


def familia_java(familia):
    """O FamiliaJatoMedio.java (gerado): as seções de cada comprimento (o papel, o tipo, o meio no espaço do avião, a rolagem a
    mais, o lado, se vira), os apoios, a porta 1E, o meio do avião, os tonéis e as plantas dos painéis (para os testes)."""
    av = _av()
    if familia != av.FAMILIA:
        raise SystemExit(f"família desconhecida: {familia}")
    L = ["package com.devilsden.carros;", "", "import com.devilsden.carros.FamiliaDeAviao.Papel;", "", "/**",
         " * A FAMÍLIA jato_medio (M4A2a, 08/10/2026; o A320 de referência, sem marca nem nome). GERADO por {@code python",
         " * lab/tipos_java.py --familia jato_medio}, de lab/veiculos/_aviao.py (secoes, apoios, porta, centro): não editar à mão; mudou o",
         " * _aviao.py, gere de novo (o AvioesBaseTest confere as seções contra os modelos). Em px (16 por bloco), no espaço do avião: x",
         " * para a direita, y para cima com o chão em 0 (o D0, com os pneus), a frente em -z, o z = 0 no meio do tonel da asa.",
         " */", "final class FamiliaJatoMedio {", "\tprivate FamiliaJatoMedio() {", "\t}", "",
         "\tstatic FamiliaDeAviao criar() {", f"\t\tFamiliaDeAviao.Construtor f = new FamiliaDeAviao.Construtor(\"{familia}\");",
         "\t\tf.toneis(TipoDeCarro.AVIAO_JM_TONEL_A, TipoDeCarro.AVIAO_JM_TONEL_B);"]
    for n in sorted(av.TONEIS):
        L.append(f"\t\t// {n} tonel(is): {(av.L_NARIZ + n * av.L_TONEL + av.L_TONEL_ASA + av.L_CAUDA) / 16:.2f} m")
        for papel, tipo, x, y, z, rol, lado, viravel in av.secoes(n):
            t = "null" if tipo == "TONEL" else f"TipoDeCarro.{tipo}"
            L.append(f"\t\tf.secao({n}, Papel.{papel}, {t}, {_n(x)}, {_n(y)}, {_n(z)}, {_n(rol)}F, {lado}, {str(viravel).lower()});")
        for nome, x, y, z in av.apoios(n):
            L.append(f"\t\tf.apoio({n}, \"{nome}\", {_n(x)}, {_n(y)}, {_n(z)});")
        px, py, pz = av.porta(n)
        L.append(f"\t\tf.porta({n}, {_n(px)}, {_n(py)}, {_n(pz)});")
        cx, cy, cz = av.centro(n)
        L.append(f"\t\tf.centro({n}, {_n(cx)}, {_n(cy)}, {_n(cz)});")
    for tipo, qual in (("AVIAO_JM_ASA_INT", "int"), ("AVIAO_JM_ASA_EXT", "ext")):
        p, _, _ = av.painel_local(qual)
        pts = [(p.xr, p.ler), (p.xp, p.lep), (p.xp, p.tep), (p.xr, p.ter)]
        L.append(f"\t\tf.planta(TipoDeCarro.{tipo}, new double[][] {{" + ", ".join(f"{{{_n(a)}, {_n(b)}}}" for a, b in pts) + "});")
    L += ["\t\treturn f.pronta();", "\t}", "}"]
    destino = os.path.join(g.RAIZ, "mods", "carros", "src", "main", "java", "com", "devilsden", "carros", "FamiliaJatoMedio.java")
    with open(destino, "w", encoding="utf-8", newline="\n") as arq:
        arq.write("\n".join(L) + "\n")
    print("escrito:", destino)


if __name__ == "__main__":
    if "--familia" in sys.argv:
        familia_java(sys.argv[sys.argv.index("--familia") + 1])
        sys.exit(0)
    pedidos = [a for a in sys.argv[1:] if not a.startswith("--")] or list(g.TIPOS)
    for nome in pedidos:
        if g.METAS.get(nome, {}).get("caixas"):
            # os militares de caixas explícitas (M4A4: o helicóptero, o caça)
            m = g.gerar(nome)
            f = ficha_aviao(nome, m, dict(g.METAS[nome]))
            print(java_militar_de_caixas(f))
            print(f"\t// {nome}: {len(m.cubos)} cubos, textura {m.lado}x{m.altura_textura}, raio {f['raio']} px")
            continue
        if g.METAS.get(nome, {}).get("categoria") == "AVIAO":
            m = g.gerar(nome)
            f = ficha_aviao(nome, m, dict(g.METAS[nome]))
            print(java_aviao(f))
            print(f"\t// {nome}: {len(m.cubos)} cubos, textura {m.lado}x{m.altura_textura}, raio {f['raio']} px")
            continue
        f = ficha(nome)
        print(java(f))
        print(f"\t// {nome}: {len(f['m'].cubos)} cubos, textura {f['m'].lado}x{f['m'].altura_textura}, no teto {f['no_teto']}")
