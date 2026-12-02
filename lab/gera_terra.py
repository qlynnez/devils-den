# -*- coding: utf-8 -*-
"""GERA o chao do mundo do Devils Den (mod Terra): o tipo de mundo, o terreno sem agua e os biomas.

*** POR QUE E' UM GERADOR, E NAO JSON ESCRITO A MAO ***

O terreno parte do relevo do proprio Minecraft 1.20.1, lido do jar que o Loom baixou, e so' muda
o que o Devils Den precisa: agua nenhuma, relevo achatado e os nossos biomas. O JSON do relevo
vanilla tem 109 KB e se ajusta por tentativa: mexe num numero aqui, roda, olha o mapa
(docs/arquitetura/05-ferramentas-de-teste.md), e repete.

⚑ Os JSON que isto escreve em mods/terra/src/main/resources/data/ NAO se editam a mao: muda-se
aqui e roda de novo. O que cada numero faz esta' em docs/arquitetura/06-o-chao-do-mundo.md.

    python lab/gera_terra.py
"""
import io
import json
import os
import sys
import zipfile

try:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
except Exception:                                                      # noqa: BLE001
    pass

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAR = os.path.join(os.path.expanduser("~"), ".gradle", "caches", "fabric-loom", "1.20.1",
                   "minecraft-common.jar")
SAIDA = os.path.join(RAIZ, "mods", "terra", "src", "main", "resources")
NS = "devilsden_terra"

# --------------------------------------------------------------------------------------------
# O RELEVO. O vanilla decide a altura do chao por uma funcao chamada "offset": cerca de -0.45 nas
# planicies (Y~70), -0.7 nos fundos de oceano (Y~40) e +0.6 nos picos (Y~200). Achatar e'
# aproximar todo mundo do CENTRO: novo = CENTRO + ACHATAMENTO * (vanilla - CENTRO).
CENTRO = -0.45
ACHATAMENTO = 0.40      # 1.0 = relevo vanilla; 0.40 = sobra 40% do desnivel
PICOS = 0.30            # forca da "jaggedness" (o que deixa os picos pontiagudos): 1.0 = vanilla
# O PISO DO FACTOR. ⚑ 22/11/2026 (a frente B1 dos ajustes da Alpha; o dono: "mostra alguns blocos do solo flutuando e isso
# precisa ser ajustado"; depois do escopo, "Pode alisar"). O "factor" do jogo diz quanto a densidade cai por bloco acima do
# chao. Nas zonas "estilhacadas" (o windswept savanna do vanilla) ele vale 0.625: a densidade cai so' 0.0049 por bloco e o
# ruido 3D (o base_3d_noise, ate' ~1) vence a mais de 100 blocos de altura. Saem ilhas de lama seca soltas no ceu (o print
# do dono: 120 a 140 blocos acima do chao). O piso troca o factor por max(FATOR_MINIMO, factor do jogo) no sloped_cheese e
# na superficie preliminar do roteador (ermo/factor.json).
# MEDIDO, nao chutado (o sloped_cheese simulado em blocos, sem as cavernas: 2 sorteios de 240 areas de 160 x 160 da semente
# do dono, pesadas pela fracao de cada faixa do factor no mapa; a tabela esta' em docs/arquitetura/06-o-chao-do-mundo.md):
# - o factor do jogo da' ~45 pedacos soltos com vao >= 20 por 100 km2; de 2.67 a 3.95, so' o 3.0 deixou algum (0.5 por
#   100 km2, num dos 2 sorteios), e o 3.5 zera nos dois;
# - 3.5 fica entre os que deixam menos pedacos pequenos rente ao chao, e muda 8.0% do mapa (o que o dono aceitou);
# - a curva NAO e' monotona: um piso mais alto corta o pescoco de um pinaculo e solta a cabeca. Confira medindo;
# - acima de 3.95, o piso muda 47% do mapa (3.95 e' o factor de um terco dele).
FATOR_MINIMO = 3.5

# OS BIOMAS. ⚑ 03/10/2026 (pedido do dono) — leito seco 40%, deserto e ermo 40% juntos (20 + 20),
# floresta morta 15%, terras vulcanicas 5% (o mais raro). O ALVO esta' la' embaixo.
# - O VULCANICO NAO SAI DO CLIMA: sao regioes de ~1 km em volta de vulcoes sorteados pela semente
#   (mods/terra/.../vulcao/Vulcoes.java). Dentro delas o roteador troca a temperatura por 1.5, e so'
#   o vulcanico aceita temperatura >= VULCANICO; fora delas a temperatura e' cortada logo abaixo.
# - O resto e' clima: abaixo do LIMITE_LEITO de continentalidade, o antigo fundo de mar seco (Leito
#   Seco); acima, deserto (quente), floresta (fria e umida) ou ermo (fria e seca).
# CALIBRADO, nao chutado: `python lab/gera_terra.py --calibrar clima_amplo.csv` com o clima medido
# no jogo (262.144 pontos, 16x16 km, semente 20261003). Os primeiros limites, no chute, deram ermo
# 70,8% e vulcanico 1,7%.
LIMITE_LEITO = -0.046
QUENTE = 0.115          # temperatura acima disso (fora dos vulcoes): deserto
UMIDO = 0.041           # umidade acima disso (nos nao quentes): floresta morta
VULCANICO = 1.2         # so' as regioes dos vulcoes chegam aqui (o roteador poe 1.5 nelas)

AREIA = "devilsden_terra:areia_queimada"
ARENITO = "minecraft:sandstone"
ROCHA = "devilsden_terra:rocha_destruida"

# O TAMANHO DOS BIOMAS. Multiplica a frequencia dos ruidos de temperatura e umidade (os que decidem
# ermo, deserto, floresta e parte do vulcanico; o leito seco segue o relevo e nao muda). 2.0 = manchas
# com metade do tamanho. ⚑ 03/10/2026 — medido ANTES (fator 1, o do jogo), com lab/analisa_biomas.py:
# o bioma mudava a cada 384 blocos andando reto (89 s) e da torre (32 chunks) se viam 4 manchas. O dono
# quer nao trocar "a cada 15 segundos" e ver "cerca de 15 biomas" da torre. Alvo: ~200 blocos, ~15.
# ⛑ Com 2.0 so' na temperatura e umidade: 288 blocos e 6 manchas. A divisao deserto/vulcanico usa a
# EROSAO, que ficava no tamanho do jogo e segurava os desertos grandes. Agora a erosao que ESCOLHE O
# BIOMA e' uma copia mais frequente; a do relevo nao muda (o vulcanico deixa de seguir o relevo).
FATOR_BIOMAS = 3.0


def ler_vanilla(caminho):
    with zipfile.ZipFile(JAR) as z:
        return json.loads(z.read(caminho).decode("utf-8"))


# O que o gerador vai gravar (caminho -> objeto). Nada vai para o disco antes da conferencia do relevo (conferir_relevo): com o
# relevo do jogo de volta, o gerador para sem gravar (a B1, 22/11/2026, a revisao da juncao 30).
PENDENTES = {}


def escrever(caminho, obj):
    PENDENTES[caminho] = obj
    return caminho


def gravar(pendentes):
    for caminho, obj in pendentes.items():
        alvo = os.path.join(SAIDA, *caminho.split("/"))
        os.makedirs(os.path.dirname(alvo), exist_ok=True)
        with io.open(alvo, "w", encoding="utf-8", newline="\n") as f:
            json.dump(obj, f, ensure_ascii=False, indent=2)
            f.write("\n")


# ---------------------------------------------------------------- as aguas secas (a B4 da rota nova)
# ⚑ 28/11/2026 (a B4 da rota nova; o pedido do dono de 14/11/2026: "rios, riachos, lagos, mares e oceanos secos"; o pedido da frente em
# docs/design/estudos/rota-nova/pedidos/B4.md). As MASCARAS do mar, das lagoas e dos rios sao contas puras em
# mods/terra/src/main/java/com/devilsden/terra/agua/ (o Mar, as Lagoas, os Rios e o AguasDoMundo). Ninguem de hoje as le: o relevo e os
# biomas ficam iguais, e o relevo das aguas e' da 10.1. Daqui saem so':
# - O RUIDO DOS RIOS (devilsden_terra:rios): a mascara lenta que da' a forca de cada trecho do vale (Rios.java: o rio fundo, raso, ou que
#   some e volta). PROPOSTA calibrada pela medida de 28/11/2026 na semente 20261003 (doc 06): a oitava -10 (~1 km) e a -9.
RUIDO_DOS_RIOS = {"firstOctave": -10, "amplitudes": [1.0, 1.0]}
# - OS RUIDOS DO JOGO PARA OS TESTES (o molde do salDoJogo do QuedasDoMundoTest): a continentalidade, a estranheza e o deslocamento (o
#   ruido "offset" do shift_x e do shift_z), lidos do jar, num arquivo que os testes das Ruinas leem (o AguasDoJogo) para refazer o mar e
#   os rios sem o jogo. O gerador confere a estrutura das funcoes do jogo e para, sem gravar nada, se ela mudar.
PARA_OS_TESTES = "../../test/resources/ruidos-do-jogo.json"     # relativo a' SAIDA: mods/terra/src/test/resources/


def ruidos_do_jogo():
    def funcao(nome):
        return ler_vanilla(f"data/minecraft/worldgen/density_function/{nome}.json")

    def deslocada(nome):
        f = funcao(nome)
        a = f.get("argument", {})
        if (f.get("type") != "minecraft:flat_cache" or a.get("type") != "minecraft:shifted_noise" or a.get("shift_x") != "minecraft:shift_x"
                or a.get("shift_z") != "minecraft:shift_z" or a.get("shift_y") != 0.0 or a.get("y_scale") != 0.0):
            raise SystemExit(f"  *** a funcao {nome} do jogo mudou de forma (o AguasDoJogo dos testes precisa de outra conta): {f}")
        return {"ruido": a["noise"], "xz_scale": a["xz_scale"]}
    for nome, tipo in (("shift_x", "minecraft:shift_a"), ("shift_z", "minecraft:shift_b")):
        a = funcao(nome).get("argument", {}).get("argument", {})
        if a != {"type": tipo, "argument": "minecraft:offset"}:
            raise SystemExit(f"  *** o {nome} do jogo mudou de forma: {funcao(nome)}")
    dobra = json.dumps(funcao("overworld/ridges_folded"), sort_keys=True)
    if '"argument1": -3.0' not in dobra or "-0.6666666666666666" not in dobra or "-0.3333333333333333" not in dobra:
        raise SystemExit(f"  *** o ridges_folded do jogo mudou (o Rios.picosEVales e' a conta dele): {dobra}")
    return escrever(PARA_OS_TESTES, {
        "_": "gerado pelo lab/gera_terra.py (a B4 da rota nova) a partir do jar do 1.20.1; nao se edita a mao",
        "continentalidade": deslocada("overworld/continents"),
        "estranheza": deslocada("overworld/ridges"),
        "deslocamento": "minecraft:offset",
        "ruidos": {f"minecraft:{n}": ler_vanilla(f"data/minecraft/worldgen/noise/{n}.json") for n in ("continentalness", "ridge", "offset")}})


def aguas_da_b4():
    return [escrever(f"data/{NS}/worldgen/noise/rios.json", RUIDO_DOS_RIOS), ruidos_do_jogo()]


# A RESERVA DOS LAGOS (a B4 da rota nova, 28/11/2026). Os lagos da Terra nao liam o TerrenoReservado (so' a cratera e o espinho leem):
# num sitio novo de ~3.900 chunks no ermo cairiam ~20 lagos de lava e ~6 de magma (o plano, 3.2). Todo lugar de lago ganha no FIM o filtro
# devilsden_terra:fora_da_reserva (ForaDaReserva.java), que confere a caixa do lago inteira na lista TerrenoReservado.RESERVAS_DA_ROTA_NOVA:
# - os do jogo viram COPIAS nossas com o filtro, no MESMO lugar das listas dos 5 biomas (o indice de cada feature no passo da' a semente
#   dela: trocar uma pela outra em todos os biomas mantem as sementes; trocar so' em alguns mudaria o mundo);
# - os nossos (o magma, os contaminados, os do vulcao) ganham o filtro no proprio lugar.
# A lista fica VAZIA ate' a 8.4a (a megalopole) e a 9.1 (os sitios), que se inscrevem so' com a chave da rota nova; o filtro nao gasta o
# sorteio e, com a lista vazia, diz sempre sim: o mundo de hoje fica igual (o ANTES e o DEPOIS da B4, no doc 06).
CAIXA_DO_LAGO = (0, 0, 15, 15)      # o LakeFeature do 1.20.1 escreve da origem ate' a origem + 15 em x e em z (LakeFeature.java:33-95)
CAIXA_DA_FONTE = (-8, -8, 8, 8)     # a fonte de lava: 1 bloco que escorre ~3 por nivel (PROPOSTA: 8 de folga)
LAGOS_DO_JOGO = {                   # o lugar do jogo -> (a copia nossa, a caixa)
    "minecraft:lake_lava_surface": ("lago_de_lava_da_superficie", CAIXA_DO_LAGO),
    "minecraft:lake_lava_underground": ("lago_de_lava_subterraneo", CAIXA_DO_LAGO),
    "minecraft:spring_lava": ("fonte_de_lava", CAIXA_DA_FONTE),
}


def fora_da_reserva(caixa):
    x0, z0, x1, z1 = caixa
    return {"type": f"{NS}:fora_da_reserva", "x0": x0, "z0": z0, "x1": x1, "z1": z1}


def lago_do_jogo(lugar):
    """O id da copia nossa do lugar de lago do jogo (escrita por lagos_do_jogo_reservaveis)."""
    return f"{NS}:{LAGOS_DO_JOGO[lugar][0]}"


def lagos_do_jogo_reservaveis():
    for lugar, (nome, caixa) in LAGOS_DO_JOGO.items():
        do_jogo = ler_vanilla(f"data/minecraft/worldgen/placed_feature/{lugar.split(':')[1]}.json")
        colocado(nome, do_jogo["feature"], do_jogo["placement"] + [fora_da_reserva(caixa)])
    return ["os lugares dos lagos do jogo com a reserva (" + ", ".join(n for n, _ in LAGOS_DO_JOGO.values()) + ")"]


# ---------------------------------------------------------------- funcoes de densidade (relevo)
def funcoes_de_densidade():
    df = f"data/{NS}/worldgen/density_function/ermo"
    # ⚑ 03/10/2026 — os vulcoes (pedido do dono): a funcao devilsden_terra:vulcao (codigo Java) diz
    # onde fica cada regiao vulcanica e quanto o cone levanta o chao. O ruido "vulcao" so' serve
    # para ela chegar a' semente do mundo (vulcao/SalDosVulcoes.java).
    escrever(f"data/{NS}/worldgen/noise/vulcao.json", {"firstOctave": -4, "amplitudes": [1.0, 1.0]})
    for saida in ("regiao", "altura"):
        escrever(f"data/{NS}/worldgen/density_function/vulcao/{saida}.json",
                 {"type": f"{NS}:vulcao", "noise": f"{NS}:vulcao", "saida": saida})
    achatado = {"type": "minecraft:add", "argument1": CENTRO,
                "argument2": {"type": "minecraft:mul", "argument1": ACHATAMENTO,
                              "argument2": {"type": "minecraft:add", "argument1": -CENTRO,
                                            "argument2": "minecraft:overworld/offset"}}}
    feitos = [
        # o relevo achatado + o cone do vulcao (calculado uma vez por coluna: flat_cache)
        escrever(f"{df}/offset.json", {
            "type": "minecraft:add", "argument1": achatado,
            "argument2": {"type": "minecraft:flat_cache", "argument": f"{NS}:vulcao/altura"}}),
        escrever(f"{df}/jaggedness.json", {
            "type": "minecraft:mul", "argument1": PICOS, "argument2": "minecraft:overworld/jaggedness"}),
    ]
    depth = ler_vanilla("data/minecraft/worldgen/density_function/overworld/depth.json")
    depth["argument2"] = f"{NS}:ermo/offset"
    feitos.append(escrever(f"{df}/depth.json", depth))
    # o factor com o piso (FATOR_MINIMO, la' em cima): o sloped_cheese e o roteador leem este, nunca o do jogo
    feitos.append(escrever(f"{df}/factor.json", {
        "type": "minecraft:max", "argument1": FATOR_MINIMO, "argument2": "minecraft:overworld/factor"}))
    queijo = json.dumps(ler_vanilla("data/minecraft/worldgen/density_function/overworld/sloped_cheese.json"))
    queijo = queijo.replace('"minecraft:overworld/depth"', f'"{NS}:ermo/depth"')
    queijo = queijo.replace('"minecraft:overworld/jaggedness"', f'"{NS}:ermo/jaggedness"')
    queijo = queijo.replace('"minecraft:overworld/factor"', f'"{NS}:ermo/factor"')
    feitos.append(escrever(f"{df}/sloped_cheese.json", json.loads(queijo)))
    return feitos + aguas_da_b4()


# As funcoes do relevo do jogo e o UNICO JSON de mundo do mod onde cada uma pode aparecer (None: em nenhum). O factor so' no
# ermo/factor.json (o piso), o offset e a jaggedness so' nas nossas copias (o achatamento e os PICOS); o depth e o sloped_cheese
# do jogo em lugar nenhum: citar um deles traz de volta o factor do jogo (sem o piso) e o relevo sem o achatamento, e o chao volta
# a soltar. A mesma tabela esta' no RelevoDoErmoTest (mods/terra/src/test), que trava o JSON no build.
RELEVO_DO_JOGO = {
    "minecraft:overworld/factor": "density_function/ermo/factor.json",
    "minecraft:overworld/offset": "density_function/ermo/offset.json",
    "minecraft:overworld/jaggedness": "density_function/ermo/jaggedness.json",
    "minecraft:overworld/depth": None,
    "minecraft:overworld/sloped_cheese": None,
}


def conferir_relevo(pendentes):
    """A conferencia do relevo, ANTES de gravar (a B1, 22/11/2026; desde a revisao da juncao 30 ela pega tambem a volta pelo
    sloped_cheese e pelo depth do jogo, e nao so' o texto do factor): nos JSON de mundo do mod que o gerador vai gravar, e nas
    sobras que ja' estao no disco e ele nao grava mais, nenhuma funcao do relevo do jogo fora do lugar (RELEVO_DO_JOGO), e o
    terreno (o final_density, pelo ermo/sloped_cheese) e a superficie preliminar leem o nosso factor. Devolve a lista dos erros."""
    prefixo = f"data/{NS}/worldgen/"
    textos = {c[len(prefixo):]: json.dumps(o) for c, o in pendentes.items() if c.startswith(prefixo)}
    raiz = os.path.join(SAIDA, "data", NS, "worldgen")
    for pasta, _, arquivos in os.walk(raiz):
        for nome in arquivos:
            relativo = os.path.relpath(os.path.join(pasta, nome), raiz).replace(os.sep, "/")
            if nome.endswith(".json") and relativo not in textos:
                with io.open(os.path.join(pasta, nome), encoding="utf-8") as f:
                    textos[relativo] = f.read()
    erros = [f"{relativo} cita {funcao}" for relativo, texto in sorted(textos.items())
             for funcao, lugar in RELEVO_DO_JOGO.items() if f'"{funcao}"' in texto and relativo != lugar]
    roteador = json.loads(textos.get("noise_settings/ermo.json", "{}")).get("noise_router", {})
    queijo = textos.get("density_function/ermo/sloped_cheese.json", "")
    if f'"{NS}:ermo/sloped_cheese"' not in json.dumps(roteador.get("final_density")):
        erros.append("o final_density do noise_settings/ermo.json nao le o ermo/sloped_cheese")
    if f'"{NS}:ermo/factor"' not in json.dumps(roteador.get("initial_density_without_jaggedness")):
        erros.append("o initial_density_without_jaggedness do noise_settings/ermo.json nao le o ermo/factor")
    if f'"{NS}:ermo/factor"' not in queijo:
        erros.append("o density_function/ermo/sloped_cheese.json nao le o ermo/factor")
    return erros


# ---------------------------------------------------------------- regra de superficie
INF = 1.7976931348623157e308


def bloco(nome, props=None):
    estado = {"Name": nome}
    if props:
        estado["Properties"] = props
    return {"type": "minecraft:block", "result_state": estado}


def se(condicao, entao):
    return {"type": "minecraft:condition", "if_true": condicao, "then_run": entao}


def seq(*regras):
    return {"type": "minecraft:sequence", "sequence": list(regras)}


def bioma(*ids):
    return {"type": "minecraft:biome", "biome_is": [f"{NS}:{i}" for i in ids]}


def ruido(nome, minimo, maximo=INF):
    return {"type": "minecraft:noise_threshold", "noise": nome, "min_threshold": minimo, "max_threshold": maximo}


def profundidade(somar_superficie, faixa_extra=0):
    return {"type": "minecraft:stone_depth", "offset": 0, "add_surface_depth": somar_superficie,
            "secondary_depth_range": faixa_extra, "surface_type": "floor"}


TOPO = profundidade(False)          # so' o bloco de cima
CAMADA = profundidade(True)         # alguns blocos (varia com o ruido de superficie)
FUNDO = profundidade(True, 6)       # mais fundo ainda


def regra_de_superficie(vanilla):
    # ⛑ 03/10/2026 — no M1a o cascalho do ermo saia acima de 0.25 de ruido e cobriu 44% do topo do
    # mundo (tudo cinza no mapa). Subiu para 0.45.
    # ⚑ 03/10/2026 (M1d, pedido do dono) — o pedregulho repetia demais nas fotos. Agora o chao do ermo
    # mistura quatro blocos: pedra, rocha destruida (bloco novo), cascalho e pedregulho (menos), todos
    # cinza, com diferenca sutil. A proporcao medida fica em docs/arquitetura/06-o-chao-do-mundo.md.
    # ⛑ 03/10/2026 — a "pedra lisa" do pedido virou o bloco Pedra Lisa (smooth_stone), que no chao
    # parece piso de lajotas claras. O dono corrigiu: "pedra lisa" era a pedra comum, a gerada
    # naturalmente. As lajotas sairam e a pedra ocupa o lugar delas.
    pedra_de_topo = seq(
        se(ruido("minecraft:surface", 0.38), bloco("minecraft:gravel")),
        se(ruido("minecraft:surface", -INF, -0.48), bloco("minecraft:cobblestone")),
        se(ruido("minecraft:patch", 0.08), bloco(ROCHA)),
        bloco("minecraft:stone"))
    nossas = seq(
        se(bioma("deserto_queimado"), seq(
            se(TOPO, bloco(AREIA)), se(CAMADA, bloco(AREIA)), se(FUNDO, bloco(ARENITO)))),
        se(bioma("terras_vulcanicas"), seq(
            se(TOPO, seq(
                se(ruido("minecraft:patch", 0.55), bloco("minecraft:magma_block")),
                se(ruido("minecraft:surface", 0.15), bloco("minecraft:blackstone")),
                bloco("minecraft:basalt", {"axis": "y"}))),
            se(CAMADA, bloco("minecraft:basalt", {"axis": "y"})),
            se(FUNDO, bloco("minecraft:blackstone")))),
        # ⛑ 03/10/2026 — de cascalho, o leito seco nao se distinguia do ermo (tudo cinza). Fundo de
        # mar que secou e' lama ressecada (packed_mud), com manchas de cascalho e areia.
        # ⚑ 07/10/2026 (pedido do dono) — sem argila: as manchas cinza-azuladas "quebram a paleta de cores".
        se(bioma("leito_seco"), seq(
            se(TOPO, seq(
                se(ruido("minecraft:surface", 0.35), bloco("minecraft:gravel")),
                se(ruido("minecraft:surface", -INF, -0.5), bloco("minecraft:sand")),
                bloco("minecraft:packed_mud"))),
            se(CAMADA, bloco("minecraft:packed_mud")),
            se(FUNDO, bloco("minecraft:gravel")))),
        se(bioma("floresta_morta"), seq(
            se(TOPO, seq(
                se(ruido("minecraft:patch", 0.3), bloco("minecraft:rooted_dirt")),
                se(ruido("minecraft:surface", 0.4), bloco("minecraft:gravel")),
                bloco("minecraft:coarse_dirt"))),
            se(CAMADA, bloco("minecraft:dirt")))),
        se(bioma("ermo_de_pedra"), seq(
            se(TOPO, pedra_de_topo),
            se(CAMADA, seq(se(ruido("minecraft:surface", 0.38), bloco("minecraft:gravel")),
                           se(ruido("minecraft:patch", 0.08), bloco(ROCHA)),
                           bloco("minecraft:stone"))))))
    leito_de_rocha, _, ardosia = vanilla["sequence"]
    return seq(leito_de_rocha, se({"type": "minecraft:above_preliminary_surface"}, nossas), ardosia)


def configuracao_de_ruido():
    d = ler_vanilla("data/minecraft/worldgen/noise_settings/overworld.json")
    # ⚑ Sem agua: nivel do mar no fundo do mundo, fluido padrao = ar, sem aquiferos. Com isso some
    # tambem o "mar de lava" vanilla abaixo de Y-54 (ver memoria agua-nao-gerada).
    d["sea_level"] = -64
    d["default_fluid"] = {"Name": "minecraft:air"}
    d["aquifers_enabled"] = False
    # ⚑ 03/10/2026 — "por enquanto, elimine 100% dos minerios do jogo" (o dono). Os veios gigantes
    # de cobre e ferro saem do terreno, nao de feature: desliga aqui. As features saem em um_bioma.
    d["ore_veins_enabled"] = False
    roteador = json.dumps(d["noise_router"])
    roteador = roteador.replace('"minecraft:overworld/depth"', f'"{NS}:ermo/depth"')
    roteador = roteador.replace('"minecraft:overworld/sloped_cheese"', f'"{NS}:ermo/sloped_cheese"')
    # a superficie preliminar (o initial_density_without_jaggedness) com o mesmo factor do terreno (o piso, a B1)
    roteador = roteador.replace('"minecraft:overworld/factor"', f'"{NS}:ermo/factor"')
    d["noise_router"] = json.loads(roteador)
    for clima in ("temperature", "vegetation"):
        d["noise_router"][clima]["xz_scale"] = d["noise_router"][clima]["xz_scale"] * FATOR_BIOMAS
    # a erosao do roteador so' escolhe bioma; o relevo usa "minecraft:overworld/erosion" por dentro
    erosao = ler_vanilla("data/minecraft/worldgen/density_function/overworld/erosion.json")
    erosao["argument"]["xz_scale"] = erosao["argument"]["xz_scale"] * FATOR_BIOMAS
    d["noise_router"]["erosion"] = erosao
    # Nas regioes dos vulcoes, temperatura 1.5 (so' o bioma vulcanico aceita); fora, a do clima,
    # cortada logo abaixo de VULCANICO para nunca cair no vulcanico por acaso.
    d["noise_router"]["temperature"] = {
        "type": "minecraft:range_choice", "input": f"{NS}:vulcao/regiao",
        "min_inclusive": 0.5, "max_exclusive": 2.0, "when_in_range": 1.5,
        "when_out_of_range": {"type": "minecraft:clamp", "input": d["noise_router"]["temperature"],
                              "min": -2.0, "max": VULCANICO - 0.01}}
    d["surface_rule"] = regra_de_superficie(d["surface_rule"])
    return escrever(f"data/{NS}/worldgen/noise_settings/ermo.json", d)


# ---------------------------------------------------------------- biomas
# ⚑ 03/10/2026 — NENHUM MINERIO. O dono: "remova todas" as manchas do ermo e, "por enquanto, elimine
# 100% dos minerios do jogo; depois explicarei a logica". Sairam todas as features "ore_*" (carvao,
# ferro, ouro, redstone, diamante, lapis, cobre, e as bolhas de granito, diorito, andesito e tufo),
# o geodo de ametista, os veios do terreno (ore_veins_enabled) e o carvao e o diamante grudados nos
# fosseis (fossil_sem_minerio, abaixo). Historico: no M1b ja tinham saido as bolhas "_upper", que
# viravam manchas brancas e rosadas no chao do ermo.
# ⚠ Ficam FORA, de proposito (ver memoria agua-nao-gerada e sem-mobs-comuns):
#   spring_water, desert_well, underwater_magma, disk_* (agua) · monster_room* (spawner de mob)
#   freeze_top_layer (gelo e neve: a neve do inverno e' do M6)
SEM_MOBS = {c: [] for c in ("ambient", "axolotls", "creature", "misc", "monster",
                            "underground_water_creature", "water_ambient", "water_creature")}


def um_bioma(nome, temperatura, neblina, ceu, extras=None, particula=None, chance=0.0, som=None,
             cavadores=(), agua=(4159204, 329011)):
    efeitos = {
        "fog_color": neblina, "sky_color": ceu, "water_color": agua[0], "water_fog_color": agua[1],
        "mood_sound": {"block_search_extent": 8, "offset": 2.0, "sound": "minecraft:ambient.cave",
                       "tick_delay": 6000}}
    if particula:
        efeitos["particle"] = {"options": {"type": particula}, "probability": chance}
    if som:
        efeitos["ambient_sound"] = som
    passos = [[] for _ in range(11)]
    passos[1] = [lago_do_jogo("minecraft:lake_lava_underground")]     # a B4: as copias com a reserva, no mesmo lugar
    passos[8] = [lago_do_jogo("minecraft:spring_lava")]
    passos[9] = ["minecraft:glow_lichen"]
    for passo, lista in (extras or {}).items():
        passos[passo] = passos[passo] + lista
    return escrever(f"data/{NS}/worldgen/biome/{nome}.json", {
        "has_precipitation": False, "temperature": temperatura, "downfall": 0.0,
        "effects": efeitos, "spawners": SEM_MOBS, "spawn_costs": {},
        "carvers": {"air": ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"] + list(cavadores)},
        "features": passos})


NO_CHAO = [{"type": "minecraft:in_square"},
           {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
           {"type": "minecraft:biome"}]


def raro(chance):
    """Uma vez a cada 'chance' chunks, em media."""
    return [{"type": "minecraft:rarity_filter", "chance": chance}] + NO_CHAO


def lago(nome, fluido, barreira):
    """Um lago do tipo do jogo (o mesmo dos lagos de lava), com o nosso fluido."""
    escrever(f"data/{NS}/worldgen/configured_feature/{nome}.json", {"type": "minecraft:lake", "config": {
        "fluid": {"type": "minecraft:simple_state_provider", "state": {"Name": fluido, "Properties": {"level": "0"}}},
        "barrier": {"type": "minecraft:simple_state_provider", "state": {"Name": barreira}}}})


def colocado(nome, feature, regras):
    escrever(f"data/{NS}/worldgen/placed_feature/{nome}.json", {"feature": feature, "placement": regras})


# ⚑ 03/10/2026 (M1d, pedido do dono) — os quatro liquidos e onde nascem. Uma vez a cada N chunks:
#   floresta morta: agua contaminada 1/100, agua radioativa 1/200  ("extremamente raras"; e SO' ali)
#   ermo de pedra: lava normal 1/200 (o lago de lava do jogo), magma radioativo 1/700 ("baixa chance")
#   terras vulcanicas: magma radioativo 1/7, lava normal 1/30 ("invertido": maioria radioativa)
# O leito seco ganha ravinas 5x mais frequentes que as do jogo (como a da foto do M1), crateras 1/18
# e grupos de espinhos de rocha 1/14 ("nem tao comuns, nem tao raros"). Ajustar pelas fotos.
def features_do_ermo():
    escrever(f"data/{NS}/worldgen/configured_feature/arvore_morta.json", {"type": f"{NS}:arvore_morta", "config": {}})
    colocado("arvore_morta_floresta", f"{NS}:arvore_morta", [{"type": "minecraft:count", "count": {
        "type": "minecraft:uniform", "value": {"min_inclusive": 2, "max_inclusive": 6}}}] + NO_CHAO)
    colocado("arvore_morta_esparsa", f"{NS}:arvore_morta", raro(12))
    escrever(f"data/{NS}/worldgen/configured_feature/cratera.json", {"type": f"{NS}:cratera", "config": {}})
    escrever(f"data/{NS}/worldgen/configured_feature/espinho_de_rocha.json", {"type": f"{NS}:espinho_de_rocha", "config": {}})
    colocado("cratera_leito", f"{NS}:cratera", raro(18))
    colocado("espinho_leito", f"{NS}:espinho_de_rocha", raro(14))
    lago("lago_contaminado", f"{NS}:agua_contaminada", "minecraft:mud")
    lago("lago_radioativo", f"{NS}:agua_radioativa", "minecraft:mud")
    lago("lago_magma_radioativo", f"{NS}:magma_radioativo", "minecraft:blackstone")
    # a B4 (28/11/2026): a reserva da rota nova no fim de todo lugar de lago (ver LAGOS_DO_JOGO)
    reserva = [fora_da_reserva(CAIXA_DO_LAGO)]
    colocado("lago_contaminado_floresta", f"{NS}:lago_contaminado", raro(100) + reserva)
    colocado("lago_radioativo_floresta", f"{NS}:lago_radioativo", raro(200) + reserva)
    colocado("lago_magma_radioativo_ermo", f"{NS}:lago_magma_radioativo", raro(700) + reserva)
    colocado("lago_magma_radioativo_vulcao", f"{NS}:lago_magma_radioativo", raro(7) + reserva)
    colocado("lago_lava_vulcao", "minecraft:lake_lava", raro(30) + reserva)
    lagos_do_jogo_reservaveis()
    ravina = ler_vanilla("data/minecraft/worldgen/configured_carver/canyon.json")
    ravina["config"]["probability"] = 0.05
    ravina["config"]["shape"]["thickness"] = {"type": "minecraft:trapezoid", "value": {"min": 0.0, "max": 8.0, "plateau": 3.0}}
    escrever(f"data/{NS}/worldgen/configured_carver/ravina_leito.json", ravina)
    # Os fosseis do jogo vem com carvao (os de cima) e diamante (os de baixo) grudados: aqui, os
    # mesmos ossos, com o minerio "apodrecido" por inteiro (block_rot com integridade 0).
    escrever(f"data/{NS}/worldgen/processor_list/sem_minerio.json",
             {"processors": [{"processor_type": "minecraft:block_rot", "integrity": 0.0}]})
    for nome, base in (("fossil_superior", "fossil_upper"), ("fossil_inferior", "fossil_lower")):
        colocado_vanilla = ler_vanilla(f"data/minecraft/worldgen/placed_feature/{base}.json")
        config = ler_vanilla(f"data/{colocado_vanilla['feature'].replace(':', '/worldgen/configured_feature/', 1)}.json")
        config["config"]["overlay_processors"] = f"{NS}:sem_minerio"
        escrever(f"data/{NS}/worldgen/configured_feature/{nome}.json", config)
        colocado(nome, f"{NS}:{nome}", colocado_vanilla["placement"])
    # ⚑ 03/10/2026 — o bioma vulcanico (pedido do dono): crateras de lava 1/14 chunks, focos de
    # escoria radioativa com fogo verde 1/20, e a caldeira no topo do vulcao (roda em todo chunk do
    # bioma e so' faz algo no chunk do centro: por isso so' o filtro de bioma).
    # ⛑ 03/10/2026 — com focos a 1/5, o fogo verde salpicava o bioma inteiro (7.620 blocos de fogo na
    # rodada m1h). O dono pediu fogo "em pontos especificos": 1/20.
    for nome in ("cratera_de_lava", "caldeira", "foco_radioativo"):
        escrever(f"data/{NS}/worldgen/configured_feature/{nome}.json", {"type": f"{NS}:{nome}", "config": {}})
    colocado("cratera_de_lava_vulcao", f"{NS}:cratera_de_lava", raro(14))
    colocado("foco_radioativo_vulcao", f"{NS}:foco_radioativo", raro(20))
    colocado("caldeira", f"{NS}:caldeira", [{"type": "minecraft:biome"}])
    return ["features do ermo (arvores, crateras, espinhos, lagos, ravina, fosseis, vulcao)"]


def biomas():
    # ⚑ 02/12/2026 (o Topo do Nether, etapa 1; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, 2.2): o ceu imita o do
    # Nether. A neblina (3o argumento) e o ceu (4o) por bioma, conferidos pelas regras da 2.1 no PaletaDoCeuTest (o dono e' daltonico:
    # as cores se conferem por numero): vermelho (R >= 1,6 G e R >= 1,6 B) no ermo, no leito e na floresta; amarelado no deserto
    # (0,75 R <= G <= 0,95 R e B <= 0,5 G); roxo e mais carregado no vulcao (R e B >= 1,6 G, B/R de 0,8 a 1,25, luma abaixo dos outros).
    # Antes: ermo #9A9A92/#A7A9A6, deserto #C9A27E/#D9B48F, vulcao #5A3A33/#6B4038, leito #B8B0A0/#C2BCAE, floresta #7E7A6E/#8E8B80.
    return [
        um_bioma("ermo_de_pedra", 0.9, 0x7D4238, 0x8C4A3F,
                 {1: [lago_do_jogo("minecraft:lake_lava_surface"), f"{NS}:lago_magma_radioativo_ermo"],
                  9: [f"{NS}:arvore_morta_esparsa", "minecraft:patch_dead_bush"]},
                 particula="minecraft:white_ash", chance=0.004),
        um_bioma("deserto_queimado", 2.0, 0xA88A3C, 0xB8963F, {9: ["minecraft:patch_dead_bush_2"]}),
        um_bioma("terras_vulcanicas", 2.0, 0x4B2650, 0x5C2E60,
                 {1: [f"{NS}:lago_magma_radioativo_vulcao", f"{NS}:lago_lava_vulcao"],
                  2: [f"{NS}:cratera_de_lava_vulcao", f"{NS}:caldeira", f"{NS}:foco_radioativo_vulcao"]},
                 particula="minecraft:white_ash", chance=0.05, som="minecraft:ambient.basalt_deltas.loop"),
        um_bioma("leito_seco", 1.2, 0x8F4F41, 0x9E5747,
                 {2: [f"{NS}:cratera_leito", f"{NS}:espinho_leito"],
                  3: [f"{NS}:fossil_superior", f"{NS}:fossil_inferior"], 9: ["minecraft:patch_dead_bush"]},
                 cavadores=[f"{NS}:ravina_leito"]),
        # agua turva: e' a cor de quem mergulhar nas pocas (a neblina debaixo d'agua vem do bioma)
        um_bioma("floresta_morta", 0.7, 0x60322B, 0x703A32,
                 {1: [f"{NS}:lago_contaminado_floresta", f"{NS}:lago_radioativo_floresta"],
                  9: [f"{NS}:arvore_morta_floresta", "minecraft:patch_dead_bush_badlands"]},
                 particula="minecraft:white_ash", chance=0.01, agua=(0x3E4A2A, 0x2A3320)),
    ]


def parametros(c, t=(-2.0, 2.0), h=(-2.0, 2.0), e=(-2.0, 2.0), w=(-2.0, 2.0)):
    return {"temperature": list(t), "humidity": list(h), "continentalness": list(c), "erosion": list(e),
            "weirdness": list(w), "depth": 0.0, "offset": 0.0}


def fonte_de_biomas():
    """Caixas que NAO se sobrepoem: cada ponto do clima cai em exatamente um bioma."""
    terra = (LIMITE_LEITO, 2.0)
    pontos = [
        ("leito_seco", parametros((-2.0, LIMITE_LEITO), t=(-2.0, VULCANICO))),
        ("floresta_morta", parametros(terra, t=(-2.0, QUENTE), h=(UMIDO, 2.0))),
        ("ermo_de_pedra", parametros(terra, t=(-2.0, QUENTE), h=(-2.0, UMIDO))),
        ("deserto_queimado", parametros(terra, t=(QUENTE, VULCANICO))),
        ("terras_vulcanicas", parametros((-2.0, 2.0), t=(VULCANICO, 2.0))),
    ]
    return {"type": "minecraft:multi_noise",
            "biomes": [{"biome": f"{NS}:{b}", "parameters": p} for b, p in pontos]}


# Os campos do tipo overworld do jogo (DimensionTypes.java:14-29), se o jar nao tiver o JSON.
TIPO_OVERWORLD = {
    "ultrawarm": False, "natural": True, "piglin_safe": False, "respawn_anchor_works": False, "bed_works": True, "has_raids": True,
    "has_skylight": True, "has_ceiling": False, "coordinate_scale": 1.0, "ambient_light": 0.0, "logical_height": 384,
    "effects": "minecraft:overworld", "infiniburn": "#minecraft:infiniburn_overworld", "min_y": -64, "height": 384,
    "monster_spawn_light_level": {"type": "minecraft:uniform", "value": {"min_inclusive": 0, "max_inclusive": 7}},
    "monster_spawn_block_light_limit": 0}


def tipo_de_dimensao():
    """⚑ 02/12/2026 (o Topo do Nether, etapa 1, secao 1): o tipo de dimensao do ermo, devilsden_terra:ermo, copia EXATA do overworld
    do jogo. Serve so' de sinal "este e' o mundo do Devils Den", que existe no servidor e no cliente desde o construtor do Level
    (Level.dimensionTypeId); o ceu do Nether e o ciclo 50/50 (o mod da atmosfera) so' agem com ele (DevilsDenTerra.ehTipoDoErmo).
    O effects fica minecraft:overworld (o Iris e o jogo seguem tratando o mundo como overworld) e nada de fixed_time (a cama, o isDay
    e o Caca.soNoCeuDeDia dependem do tempo correr).
    ⚑ 02/12/2026 (a etapa 2, a dos mobs do Nether, secao 0.2 da especificacao): a etapa dos mobs liga o piglin_safe. No 1.20.1 ele so'
    e' lido no AbstractPiglin.isConverting e no Hoglin.isConverting: com true, o piglin e o hoglin do diretor nao viram zumbi/zoglin.
    E' o UNICO campo que difere do overworld."""
    try:
        d = ler_vanilla("data/minecraft/dimension_type/overworld.json")
    except KeyError:
        d = dict(TIPO_OVERWORLD)
    assert d.get("effects") == "minecraft:overworld" and "fixed_time" not in d, d
    d = dict(d)
    d["piglin_safe"] = True
    return escrever(f"data/{NS}/dimension_type/ermo.json", d)


def tipo_de_mundo():
    """⚑ Sobrescreve o preset 'normal' do jogo: o mundo padrao (tela e servidor) vira o Devils Den.
    O Nether e o End continuam os do jogo. Desde 02/12/2026, o overworld usa o tipo devilsden_terra:ermo (tipo_de_dimensao)."""
    d = ler_vanilla("data/minecraft/worldgen/world_preset/normal.json")
    d["dimensions"]["minecraft:overworld"]["generator"] = {
        "type": "minecraft:noise", "settings": f"{NS}:ermo", "biome_source": fonte_de_biomas()}
    d["dimensions"]["minecraft:overworld"]["type"] = f"{NS}:ermo"
    return escrever("data/minecraft/worldgen/world_preset/normal.json", d)


def tags_da_tela():
    """⚑ A Q49 (b) do dono (22/11/2026, a frente J1 de 26/11/2026): "a tela deve mostrar so o mundo do Devils Den". A tela de criar
    mundo monta a lista dos tipos pelas tags normal e extended (a extended com o Alt); as duas passam a ter so o preset normal (o
    Devils Den, acima). O JSON do preset flat FICA: o servidor de GameTest o pede pelo nome (o Superplano dele)."""
    return [escrever(f"data/minecraft/tags/worldgen/world_preset/{nome}.json", {"replace": True, "values": ["minecraft:normal"]})
            for nome in ("normal", "extended")]


def calibrar(csv, alvo):
    """Acha os limites que dao a proporcao 'alvo' de biomas, a partir do clima medido no jogo
    (`/dd biomas ... ` salva clima_amplo.csv). Imprime as constantes para colar acima e confere o
    resultado aplicando as mesmas regras de fonte_de_biomas() aos pontos medidos."""
    import numpy as np
    d = np.genfromtxt(csv, delimiter=",", names=True)
    t, h, c = d["t"], d["h"], d["c"]
    # Os vulcoes nao saem do clima (sao geometria, ~5% do mapa): os limites dividem o RESTO.
    fora = t < VULCANICO
    resto = 1 - alvo["terras_vulcanicas"]
    limite = float(np.quantile(c[fora], alvo["leito_seco"] / resto))
    terra = fora & (c >= limite)
    nao_leito = alvo["deserto_queimado"] + alvo["ermo_de_pedra"] + alvo["floresta_morta"]
    quente = float(np.quantile(t[terra], 1 - alvo["deserto_queimado"] / nao_leito))
    frios = terra & (t < quente)
    umido = float(np.quantile(h[frios], 1 - alvo["floresta_morta"] / (alvo["floresta_morta"] + alvo["ermo_de_pedra"])))
    print(f"  {len(t)} pontos medidos em {csv} ({100 * (~fora).mean():.1f}% dentro dos vulcoes)")
    print(f"  LIMITE_LEITO = {limite:.3f}\n  QUENTE = {quente:.3f}\n  UMIDO = {umido:.3f}")
    resultado = {
        "leito_seco": fora & (c < limite), "floresta_morta": frios & (h >= umido),
        "ermo_de_pedra": frios & (h < umido), "deserto_queimado": terra & (t >= quente), "terras_vulcanicas": ~fora}
    print("  (fora dos vulcoes; no mundo, cada um encolhe na mesma proporcao para dar lugar aos ~5% deles)")
    for nome, mascara in resultado.items():
        obtido = mascara[fora].mean() if nome != "terras_vulcanicas" else mascara.mean()
        esperado = alvo[nome] / resto if nome != "terras_vulcanicas" else alvo[nome]
        print(f"     {nome:20s} alvo {100 * esperado:5.1f}%   obtido {100 * obtido:5.1f}%")


ALVO = {"leito_seco": 0.40, "deserto_queimado": 0.20, "ermo_de_pedra": 0.20, "floresta_morta": 0.15,
        "terras_vulcanicas": 0.05}

if __name__ == "__main__":
    if "--calibrar" in sys.argv:
        calibrar(sys.argv[sys.argv.index("--calibrar") + 1], ALVO)
        sys.exit(0)
    if not os.path.exists(JAR):
        print(f"  *** jar do Minecraft nao encontrado: {JAR} (rode um build do Loom antes)")
        sys.exit(1)
    feitos = funcoes_de_densidade() + [configuracao_de_ruido()] + features_do_ermo() + biomas() + [tipo_de_dimensao(), tipo_de_mundo()] + tags_da_tela()
    erros = conferir_relevo(PENDENTES)
    if erros:
        print("  *** o relevo do jogo voltou (sem o piso do factor ou sem o achatamento); NADA foi gravado:")
        for e in erros:
            print(f"     {e}")
        sys.exit(1)
    gravar(PENDENTES)
    print(f"  {len(feitos)} arquivos gerados em mods/terra/src/main/resources/:")
    for f in feitos:
        print(f"     {f}")
    print(f"  relevo: CENTRO={CENTRO} ACHATAMENTO={ACHATAMENTO} PICOS={PICOS} FATOR_MINIMO={FATOR_MINIMO}")
    print(f"  biomas: LIMITE_LEITO={LIMITE_LEITO} QUENTE={QUENTE} UMIDO={UMIDO} VULCANICO={VULCANICO}")
    print(f"  aguas (a B4): RUIDO_DOS_RIOS={RUIDO_DOS_RIOS}; a reserva dos lagos em {len(LAGOS_DO_JOGO)} lugares do jogo e 5 nossos")
