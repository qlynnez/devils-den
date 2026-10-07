# -*- coding: utf-8 -*-
"""AJUDA dos VEÍCULOS DE TRILHO e das MÁQUINAS DO PÁTIO (M4A1b, os trens e o maquinário; o dono, 06/10/2026: trens e
maquinário "esparsos, muitas vezes descarrilados e enferrujados"): as peças comuns da locomotiva, dos vagões, do contêiner,
do truque solto, da empilhadeira, do reach stacker e do auto de linha (os arquivos desta pasta). O "_" do nome: o gerador
não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos).

*** O CHÃO DO MODELO ***
Nos veículos de trilho (a locomotiva, os vagões, o auto de linha), y = 0 é o TOPO DO TRILHO: as rodas encostam nele e o
veículo, posto com o chão no topo do trilho (GeometriaDoTrilho.TOPO_DO_TRILHO acima do lastro, nas Ruínas), fica em cima
da via. Os outros (o contêiner, o truque solto, a empilhadeira, o reach stacker) ficam no chão, como os carros.

*** A BITOLA LARGA *** (o dono, 07/10/2026: "Deixe o trilho com 3 blocos de largura")
Os trilhos ficam a MEIA_BITOLA (12 px) do eixo da via, lida do GeometriaDoTrilho.java das Ruínas (a constante única da
bitola: o trilho, a passagem, o para-choque e os truques daqui). As rodas de aço ficam em cima dos trilhos, com 2 px de
largura (a do trilho); os quadros do truque, por fora delas. O corpo tem 46 px (2,9 m) sobre a coroa de 3 colunas da via.

*** A TEXTURA *** (o orçamento: os tipos novos com no máximo ~50 MB a mais na placa de vídeo)
- m.altura_livre: a altura da textura é o múltiplo de 16 que couber (lab/amassados.py, empacotar);
- m.detalhe_unico (o tipo sem vidro): um PNG de detalhes só (lab/gera_carros.py e ModelosDosCarros);
- m.corte_local: a mossa do lado só corta as peças perto dela (lab/amassados.py, lado);
- "uv_chave" (o uv= de cubo, seg e painel): as peças iguais dividem a caixa de UV (os dois truques, as rodas, os engates, os painéis dos dois
  lados; lab/amassados.py, compartilhar). O painel e a chapa são planos com UMA face pintada (a "o" ou a "c"), que aparece dos
  dois lados porque o jogo não corta as faces de trás (entityCutoutNoCull); os dois lados dividem a caixa de UV dessa face;
- as peças compridas em pedaços (gc.seg).

*** AS FACES QUE NÃO SE COBREM *** (⛑ 07/10/2026, a revisão do M4A1b)
Duas faces pintadas de peças diferentes no mesmo plano, uma por cima da outra, brigam na profundidade do jogo (o "z-fighting":
pontilhado, pisca quando a câmera anda; a prévia não mostra, porque usa o z estrito). A peça encostada num plano fica a
FOLGA dele (a do ADESIVO dos amassados), ou a face escondida dela é "nada" (o pé do que fica em cima de um piso, o lado de
dentro do montante encostado na parede); as peças que se cruzam param na beira da outra. O TrensTest procura os pares.

*** OS AMASSADOS DE TREM *** (o estudo dos trens, 3.3; proposta do agente)
Só nos lados (leve, pesada na frente, pesada atrás, raspada) e o teto leve; a frente da locomotiva também leve e batida
(frente_da_locomotiva). A ficha do jogo diz o mesmo (TipoDeCarro.formas).

As convenções são as de lab/gera_carros.py: pixels (16 por bloco), Y para cima, a frente em -Z, a direita em +X, o meio em
x = z = 0. Sem palavra, sem logotipo, sem nome de empresa.
"""
import copy
import os
import re
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
_RAIZ = os.path.dirname(_LAB)


def _da_geometria(nome, padrao):
    """Uma constante do GeometriaDoTrilho.java (mods/ruinas): a bitola mora lá, num lugar só."""
    caminho = os.path.join(_RAIZ, "mods", "ruinas", "src", "main", "java", "com", "devilsden", "ruinas", "estrada", "GeometriaDoTrilho.java")
    try:
        with open(caminho, encoding="utf-8") as f:
            achado = re.search(r"static final double " + nome + r" = ([0-9.]+);", f.read())
        return float(achado.group(1)) if achado else padrao
    except OSError:
        return padrao


# ⚠ as constantes vêm ANTES do import do gerador: rodando o gerador como script, o import abaixo carrega uma segunda cópia
# dele, que lê esta pasta de novo enquanto este módulo ainda está pela metade (os veículos leem as constantes no META)
MEIA_BITOLA = _da_geometria("MEIA_BITOLA", 12.0)    # o eixo de cada trilho, do eixo da via (px)
RODA_LARGA = 2                                      # a roda de aço: a largura do boleto
MEIO = 23                                           # a meia largura do corpo (46 px = 2,9 m)
ENGATE = 8                                          # a cabeça do engate fica a 8 px da cabeceira: passo = corpo + 16
Y_ENGATE = (6, 11)                                  # a cabeça do engate (o meio a 0,53 m do trilho: a viga do para-choque)
# o aço pintado de preto dos estrados, dos truques e dos engates: a "cor:" pinta nos detalhes com a mesma ferrugem
# da pintura (cresce com o grau); o "aco" do gerador tem as manchas fixas
PRETO = "cor:2E2C2A"
TRUQUE = "cor:3A3430"
# as faixas de alerta das pontas (o preto e o amarelo, na diagonal)
ALERTA = "cor:2E2C2A+listras:C8A030"
# os amassados de trem: só os lados e o teto leve; a frente e a traseira, a normal (o estudo, 3.3)
TREM = {"frente": ("normal",), "traseira": ("normal",), "teto": ("normal", "leve"),
        "lado_e": ("normal", "leve", "pesada_frente", "pesada_tras", "raspada"),
        "lado_d": ("normal", "leve", "pesada_frente", "pesada_tras", "raspada")}
SO_LADOS = dict(TREM, teto=("normal",))
RAIO_VAGAO = 7              # a roda do vagão de carga (0,875 m)
EIXOS_VAGAO = (-13, 13)     # 1,63 m entre os eixos do truque
Y_ESTRADO, Y_PISO = 16, 20  # o estrado do vagão: o piso a 1,25 m do trilho
NADA = {"frente": ("normal",), "traseira": ("normal",), "teto": ("normal",), "lado_e": ("normal",), "lado_d": ("normal",)}
# a distância entre duas faces que ficariam no mesmo plano (px): a do ADESIVO de lab/amassados.py (a 0,1, a profundidade
# ainda brigava a partir de uns 72 blocos)
FOLGA = 0.3

CONTEINER_MEIO = 19.5       # 2,44 m de largura
CONTEINER_ALTO = 41         # 2,59 m


def meta_do_conteiner(tipo, comprimento):
    """O META dos dois contêineres (conteiner_20.py e conteiner_40.py): a porta de trás abre de lado; não tem rodas."""
    return {"tipo": tipo, "categoria": "CARGA", "comprimento": comprimento, "largura": 39, "portas": 4, "abertura": -1.9,
            "tampaDeLado": True, "massa": 4.0 if comprimento < 100 else 6.0, "fundoSemRodas": 0,
            "perfil": [[-comprimento // 2, comprimento - comprimento // 2, CONTEINER_ALTO]], "amassa": True}


# ⚠ daqui para baixo, só funções (o import do gerador abaixo lê os veículos de novo: ver o aviso das constantes)
if _LAB not in sys.path:
    sys.path.insert(0, _LAB)
import gera_carros as gc  # noqa: E402
import amassados as am  # noqa: E402


def preparar(m, permitidas=None, vidro=True):
    """As chaves de textura e de amassado de todo veículo desta pasta (ver o começo do arquivo)."""
    m.altura_livre = True
    m.corte_local = True
    m.cortes_da_ponta = False
    m.detalhe_unico = not vidro
    m.permitidas = permitidas or TREM
    return m


def cubo(m, nome, de, ate, material, faces=None, grupo="carro", zona=None, uv=None):
    """Um cubo, com a chave de textura 'uv' (opcional)."""
    m.cubo(nome, de, ate, material, faces, grupo, zona)
    if uv:
        m.cubos[-1]["uv_chave"] = uv


def seg(m, nome, de, ate, material, faces=None, grupo="carro", passo=None, zona=None, uv=None):
    """O gc.seg com a chave de textura (cada pedaço a dele: 'uv/i')."""
    n0 = len(m.cubos)
    gc.seg(m, nome, de, ate, material, faces, grupo, passo=passo, zona=zona)
    if uv:
        for i, c in enumerate(m.cubos[n0:]):
            c["uv_chave"] = f"{uv}/{i}"


def lados():
    """Os dois lados: o nome ("e", "d"), o sinal do x e a zona."""
    return (("e", -1, "lado_e"), ("d", 1, "lado_d"))


def painel(m, nome, x_fora, y0, y1, z0, z1, material, lado, grupo="carro", passo=48, zona=True, uv=None):
    """O painel do lado: um PLANO em x_fora (o -x do esquerdo, o +x do direito), de y0 a y1 e de z0 a z1, com UMA face
    pintada, a "o" (a "l" é "nada"): ela aparece dos dois lados, porque o jogo não corta as faces de trás
    (entityCutoutNoCull), e o painel do outro lado, com a mesma chave, usa a mesma caixa de UV. O plano em vez da chapa de
    1 px: a caixa de UV do plano só tem as duas faces (2 x comprimento x altura), sem a faixa de cima de comprimento x
    comprimento que a chapa comprida deixa quase vazia (a locomotiva usava 45% da textura). 'zona': True é a do lado.
    ⚠ Por que uma face só: as duas faces do plano ficam no mesmo lugar e o jogo desenha as duas; com pinturas diferentes, a
    que sai por cima é a da ordem do desenho, não a do lado de quem olha (⛑ 07/10/2026: a porta do vagão fechado mostrava,
    de fora, a face de dentro). Com uma face só, o plano mostra a mesma pintura dos dois lados."""
    z = (f"lado_{lado}" if zona is True else zona)
    seg(m, f"{nome}_{lado}", (x_fora, y0, z0), (x_fora, y1, z1), material, {"l": "nada"}, grupo, passo=passo, zona=z, uv=uv)


def chapa(m, nome, x0, x1, y, z0, z1, material, grupo="carro", passo=48, zona=None, uv=None):
    """A chapa deitada (o teto, o piso, o passadiço): um PLANO em y, de x0 a x1 e de z0 a z1 (a caixa de UV só com a face de
    cima e a de baixo). Só a de cima pinta (a de baixo é "nada"; ver painel): de baixo, vê-se a mesma pintura."""
    seg(m, nome, (x0, y, z0), (x1, y, z1), material, {"b": "nada"}, grupo, passo=passo, zona=zona, uv=uv)


# --------------------------------------------------------------------------------------------- o truque


def truque(m, k, zc, eixos, raio, motor=False, grupo=None, y_topo=None):
    """O TRUQUE (o bogie) com o pivô no meio dele, na altura do eixo: as rodas de aço EM CIMA DOS TRILHOS (o meio a
    MEIA_BITOLA do eixo, a largura do boleto), os eixos, os quadros laterais por fora das rodas (a corda de cima, por cima
    das caixas de mancal; no de dois eixos, a de baixo e as colunas da janela, com as molas no meio), as caixas de mancal,
    a travessa (o "bolster") e o pião que segura o corpo; na locomotiva, os motores de tração entre as rodas. 'eixos'
    relativos a zc. O grupo é "truque_<k>" (o jogo gira e esconde: TipoDeCarro e CarroRenderer), ou 'grupo' (o truque
    solto, TRUQUE, é o próprio veículo). As peças dos dois truques (e as dos dois lados) dividem a caixa de UV."""
    g = grupo or f"truque_{k}"
    if g not in m.grupos:
        m.grupo(g, (0, raio, zc))
    a0, a1 = min(eixos), max(eixos)
    xr = MEIA_BITOLA
    xl0, xl1 = xr + 2, xr + 4             # o quadro lateral: 1 px fora da roda, 2 px de grossura
    topo = y_topo if y_topo is not None else 2 * raio + 2
    p = f"{g}_" if g.startswith("truque_") else ""
    for lado, s, _ in lados():
        def x(a, b):
            return tuple(sorted((s * a, s * b)))
        for i, a in enumerate(eixos):
            xa, xb = x(xr - RODA_LARGA / 2, xr + RODA_LARGA / 2)
            cubo(m, f"{p}roda_{lado}{i}", (xa, 0, zc + a - raio), (xb, 2 * raio, zc + a + raio), "aco_escuro",
                 {"l": "aro_lado", "o": "aro_lado"}, g, uv=f"truque{raio}/roda")
            xa, xb = x(xl1, xl1 + 1.5)
            cubo(m, f"{p}mancal_{lado}{i}", (xa, raio - 3, zc + a - 3), (xb, raio + 2, zc + a + 3), TRUQUE, None, g, uv=f"truque{raio}/mancal")
        # a corda de cima, por cima dos mancais, de ponta a ponta
        xa, xb = x(xl0, xl1)
        cubo(m, f"{p}quadro_{lado}", (xa, raio + 1, zc + a0 - raio - 1), (xb, raio + 4, zc + a1 + raio + 1), TRUQUE, None, g, uv=f"truque{raio}/quadro")
        if len(eixos) == 2:
            # a janela do quadro (onde a travessa passa): a corda de baixo, as duas colunas e as molas
            meio = (a1 - a0) / 2 - 3
            cubo(m, f"{p}quadro_baixo_{lado}", (xa, raio - 5, zc - meio), (xb, raio - 2, zc + meio), TRUQUE, None, g, uv=f"truque{raio}/baixo")
            for j, zz in enumerate((-meio, meio - 2)):
                cubo(m, f"{p}coluna_{lado}{j}", (xa, raio - 2, zc + zz), (xb, raio + 1, zc + zz + 2), TRUQUE, None, g, uv=f"truque{raio}/coluna")
            xa2, xb2 = x(xl0 + 0.5, xl1 - 0.5)
            cubo(m, f"{p}molas_{lado}", (xa2, raio - 2, zc - meio + 2), (xb2, raio + 1, zc + meio - 2), "grade_aco", None, g, uv=f"truque{raio}/molas")
        else:
            # o C-C da locomotiva: a viga de baixo entre os mancais (o equalizador) e as molas em cima de cada mancal
            cubo(m, f"{p}quadro_baixo_{lado}", (xa, raio - 4, zc + a0 + 3), (xb, raio - 1, zc + a1 - 3), TRUQUE, None, g, uv=f"truque{raio}/baixo")
            for i, a in enumerate(eixos):
                xa2, xb2 = x(xl0 + 0.5, xl1 - 0.5)
                cubo(m, f"{p}molas_{lado}{i}", (xa2, raio + 4, zc + a - 3), (xb2, raio + 6, zc + a + 3), "grade_aco", None, g,
                     uv=f"truque{raio}/molas")
    for i, a in enumerate(eixos):
        cubo(m, f"{p}eixo_{i}", (-xr + 1, raio - 1, zc + a - 1), (xr - 1, raio + 1, zc + a + 1), "chassi", None, g, uv=f"truque{raio}/eixo")
        if motor and i < len(eixos) - 1:
            cubo(m, f"{p}motor_{i}", (-9, raio - 4, zc + a + 3), (9, raio + 4, zc + a + 12), "motor", None, g, uv=f"truque{raio}/motor")
    # a travessa e o pião (até o fundo do corpo)
    cubo(m, f"{p}travessa", (-xl0, raio + 2, zc - 4), (xl0, raio + 6, zc + 4), TRUQUE, None, g, uv=f"truque{raio}/travessa")
    if topo > raio + 6:
        cubo(m, f"{p}piao", (-5, raio + 6, zc - 5), (5, topo, zc + 5), TRUQUE, None, g, uv=f"truque{raio}/piao")


# -------------------------------------------------------------------------------- o estrado e os engates


def engates(m, z0, z1):
    """Os ENGATES automáticos das duas pontas (a haste e a cabeça), no grupo "engates" (fora do comprimento da ficha: o
    passo, de engate a engate, é o corpo + 16; TipoDeCarro.passo). As cabeças de dois vagões engatados se tocam."""
    m.grupo("engates", (0, 0, 0))
    ya, yb = Y_ENGATE
    for z, s, nome in ((z0, -1, "f"), (z1, 1, "t")):
        za, zb = sorted((z, z + s * (ENGATE - 3)))
        cubo(m, f"engate_haste_{nome}", (-1.5, ya + 1, za), (1.5, yb - 1, zb), PRETO, None, "engates", uv="engate/haste")
        za, zb = sorted((z + s * (ENGATE - 3), z + s * ENGATE))
        cubo(m, f"engate_cabeca_{nome}", (-3, ya, za), (3, yb, zb), PRETO, None, "engates", uv="engate/cabeca")


def estrado(m, z0, z1, y0, y1, longarina=PRETO, piso="caixote", viga=True, zona_longarina=None):
    """O ESTRADO do vagão: as longarinas dos lados (de y0 a y1, por fora), a viga central embaixo, o piso (o topo em y1),
    as cabeceiras das pontas e os engates."""
    for lado, s, _ in lados():
        painel(m, "longarina", s * MEIO, y0, y1, z0 + 2, z1 - 2, longarina, lado, passo=96, zona=zona_longarina, uv="estrado/longarina")
    if viga:
        # o topo da viga fica embaixo do piso, fechado pelas longarinas e pelas cabeceiras: "nada" (no plano dele fica o topo
        # do pião de cada truque, que gira)
        seg(m, "viga_central", (-3, y0 - 4, z0 + 4), (3, y0, z1 - 4), PRETO, {"c": "nada"}, passo=96)
    chapa(m, "piso", -MEIO, MEIO, y1, z0 + 2, z1 - 2, piso, passo=96)
    for z, s, nome in ((z0, -1, "f"), (z1, 1, "t")):
        za, zb = sorted((z, z - s * 2))
        cubo(m, f"cabeceira_{nome}", (-MEIO, y0 - 2, za), (MEIO, y1, zb), PRETO, None, uv="estrado/cabeceira")
    engates(m, z0, z1)


def vagao(m, z0, z1, truques, longarina="pintura", piso="caixote", viga=True, degraus=True):
    """A base de todo vagão: o estrado (z0 a z1), os dois truques de dois eixos, o freio, os degraus e os grupos que o jogo
    procura e o vagão não tem (as rodas, os aros; as portas e a tampa ficam para cada tipo)."""
    estrado(m, z0, z1, Y_ESTRADO, Y_PISO, longarina=longarina, piso=piso, viga=viga)
    for k, zc in enumerate(truques):
        truque(m, k, zc, EIXOS_VAGAO, RAIO_VAGAO)
    freio(m, 0, Y_ESTRADO - 3)
    if degraus:
        escadas(m, z0, z1, 5, Y_PISO, recuo=4)


def freio(m, z, y):
    """O reservatório de ar e o cilindro do freio embaixo do estrado (entre os truques)."""
    cubo(m, "freio_reservatorio", (-13, y - 6, z - 14), (-5, y, z + 14), PRETO)
    cubo(m, "freio_cilindro", (5, y - 5, z - 5), (11, y, z + 5), PRETO)


def escadas(m, z0, z1, y0, y1, recuo=3):
    """Os degraus dos quatro cantos (onde o manobrador sobe), pendurados por baixo da longarina, dentro da largura: a FOLGA
    para dentro do plano da longarina (a face de fora no plano dela brigava com ela) e o topo "nada" (fica embaixo do piso ou
    do passadiço, no plano dele)."""
    for lado, s, _ in lados():
        x0 = -MEIO + FOLGA if s < 0 else MEIO - 1 - FOLGA
        for z, sz, nome in ((z0, 1, "f"), (z1, -1, "t")):
            za, zb = sorted((z + sz * recuo, z + sz * (recuo + 7)))
            cubo(m, f"degrau_{lado}{nome}", (x0, y0, za), (x0 + 1, y1, zb), "escada", {"c": "nada"}, uv="degrau")


# -------------------------------------------------------------------------------- a frente da locomotiva


def frente_da_locomotiva(pecas, forma, m, meio):
    """A FRENTE BATIDA da locomotiva (lab/amassados.py chama, pela m.frente_propria): a ponta inteira recua o que a forma
    diz (o RECUO dos carros: leve 1, parede 4 px; o CarrosTest confere pelo .bbmodel) e quebra o que se vê:
    - leve: o nariz amassado 1 px, a mossa na frente dele, um farol quebrado, o limpa-trilhos torto, o para-brisa trincado;
    - parede: o nariz amassado 4 px, a chapa de cima do nariz levantada em tenda, os vincos, os dois faróis quebrados, o
      limpa-trilhos dobrado para baixo do estrado e torto, o para-brisa estourado.
    O limpa-trilhos é o "para_choque_f" (o CarrosTest não conta o para-choque na ponta). Proposta do agente."""
    out = [dict(copy.deepcopy(c), origem=c["nome"]) for c in pecas]
    if forma == "normal":
        return out
    forma = am.base(forma)
    r = am.RECUO[forma][1]
    dano = {"zona": "ponta", "forma": forma, "proprio": True}

    def peca(nome):
        return next((c for c in out if c["nome"] == nome), None)

    def marcar(c, face, u0, u1, v0, v1, **marca):
        out.append(am.adesivo(f"{c['nome']}_{'_'.join(marca)}", c, face, u0, u1, v0, v1, dict(dano, **marca), rot_de=c))

    for c in list(out):
        n = c["nome"]
        if n == "nariz":
            # o bloco do nariz encurta na frente (amassado para dentro): a peça é outra (a caixa de UV dela)
            c["de"][2] += r
            c["dano"] = dict(dano)
            c["origem"] = None
            marcar(c, "n", c["de"][0] + 3, c["de"][0] + 12, c["de"][1] + 4, c["de"][1] + 12, mossa=True)
            if forma == "parede":
                marcar(c, "n", c["de"][0], c["ate"][0], c["de"][1], c["ate"][1], vinco=True)
        elif n == "nariz_chapa":
            am.mover(c, 2, r)
            if forma == "parede":
                # a chapa de cima levanta na frente (a tenda), presa na beira de trás
                am.girar(c, (0, c["de"][1], c["ate"][2]), rx=am.ang_x(-(c["ate"][2] - c["de"][2]), 2.5))
                marcar(c, "c", c["de"][0], c["ate"][0], c["de"][2], c["ate"][2], vinco=True)
        elif n.startswith("farol_"):
            am.mover(c, 2, r)
            if forma == "parede" or n == "farol_d":
                out.append(am.adesivo(f"{n}_quebrado", c, "n", c["de"][0], c["ate"][0], c["de"][1], c["ate"][1], dict(dano, farol="quebrado")))
        elif n == "ponta_f":
            # a ponta do estrado (com as faixas de alerta) recua junto
            am.mover(c, 2, r)
            if forma == "parede":
                marcar(c, "n", c["de"][0] + 4, c["ate"][0] - 10, c["de"][1], c["ate"][1], vinco=True)
        elif n == "para_choque_f":
            # o limpa-trilhos: recua com a ponta e entorta (na batida, dobra para baixo do estrado)
            am.mover(c, 2, r)
            if forma == "parede":
                am.girar(c, (0, c["ate"][1], c["ate"][2]), rx=24.0, ry=5.0)
            else:
                am.girar(c, (c["de"][0], c["ate"][1], c["ate"][2]), rx=7.0, rz=-2.0)
        elif am.classe(c) == "vidro":
            c["dano"] = dict(dano, vidro="estourado" if forma == "parede" else "rachado", impacto=(-6.0, 52.0))
            c["origem"] = None
        elif n == "cabine_frente" and forma == "parede":
            marcar(c, "n", c["de"][0] + 2, c["de"][0] + 9, c["de"][1] + 2, c["ate"][1] - 2, mossa=True, vinco=True)
    return out


# ------------------------------------------------------------------------------------------- o contêiner


def conteiner(nome, comprimento):
    """O CONTÊINER ISO (conteiner_20.py e conteiner_40.py): as paredes de chapa ondulada (planos de uma face pintada, que
    aparece dos dois lados: ver painel), o teto ondulado, o piso de tábuas, a testa da frente, as duas folhas da porta de
    trás (a da direita abre: a "tampa" do jogo, porta_malas, dobradiça na beira de fora, abre de lado), os quatro cantos e as
    oito quinas de aço. O chão do modelo é o fundo do contêiner (no chão, no piso da plataforma, na garra do reach stacker)."""
    m = gc.Modelo(nome, lado=512)
    preparar(m, TREM, vidro=False)
    w, h = CONTEINER_MEIO, CONTEINER_ALTO
    za, zb = -comprimento / 2, comprimento / 2
    for lado, s, zona in lados():
        # a parede vai de trilho a trilho (de 1,5 a h - 1,5): até 1 e h - 1, a faixa de 0,5 px dela brigava com o lado de fora
        # dos trilhos, no mesmo plano, ao comprido
        painel(m, "parede", s * w, 1.5, h - 1.5, za + 2, zb - 2, "ondulado", lado, passo=48, uv="conteiner/parede")
        # os trilhos de baixo e de cima do lado
        xa, xb = sorted((s * w, s * (w - 1.5)))
        seg(m, f"trilho_baixo_{lado}", (xa, 0, za + 2), (xb, 1.5, zb - 2), "pintura", None, passo=96, zona=zona, uv="conteiner/trilho_baixo")
        seg(m, f"trilho_cima_{lado}", (xa, h - 1.5, za + 2), (xb, h, zb - 2), "pintura", None, passo=96, zona=zona, uv="conteiner/trilho_cima")
    chapa(m, "teto", -w, w, h - 0.5, za + 2, zb - 2, "ondulado", passo=196, zona="teto")
    chapa(m, "piso", -w, w, 1, za + 2, zb - 2, "caixote", passo=196)
    cubo(m, "testa", (-w, 1, za + 1), (w, h - 1, za + 1), "ondulado", {"s": "nada"}, zona="frente")
    # as folhas da porta de trás: a da esquerda fica; a da direita é a tampa (abre de lado)
    cubo(m, "porta_e", (-w + 1.5, 1.5, zb - 1), (0, h - 1.5, zb - 1), "porta_conteiner", {"n": "nada"}, zona="traseira")
    m.grupo("porta_malas", (w - 1.5, h / 2, zb - 1))
    cubo(m, "porta_d", (0, 1.5, zb - 1), (w - 1.5, h - 1.5, zb - 1), "porta_conteiner", {"n": "nada"}, "porta_malas", zona="traseira")
    # o batente da porta (em cima e embaixo, entre as quinas de trás) e os quatro cantos com as quinas
    for nome_, y0, y1 in (("soleira", 0, 1.5), ("verga", h - 1.5, h)):
        cubo(m, f"porta_{nome_}", (-w + 2, y0, zb - 2), (w - 2, y1, zb), "pintura", uv="conteiner/batente")
    for k, (sx, z) in enumerate(((-1, za), (1, za), (-1, zb - 2), (1, zb - 2))):
        xa, xb = sorted((sx * w, sx * (w - 2)))
        cubo(m, f"canto_{k}", (xa, 2, z), (xb, h - 2, z + 2), "pintura", uv="conteiner/canto")
        for y in (0, h - 2):
            cubo(m, f"quina_{k}{y}", (xa, y, z), (xb, y + 2, z + 2), PRETO, uv="conteiner/quina")
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "rodas", "aros")
    return m


def medir(m):
    """As medidas da geometria normal (sem os acessórios, os engates e as formas amassadas): para conferir o META."""
    cs = [c for c in m.cubos if not c["grupo"].startswith("extra_") and c["grupo"] != "engates" and "__" not in c["grupo"]
          and c.get("classe") != "adesivo"]
    return {"largura": max(c["ate"][0] for c in cs) - min(c["de"][0] for c in cs),
            "comprimento": max(c["ate"][2] for c in cs) - min(c["de"][2] for c in cs),
            "alto": max(c["ate"][1] for c in cs)}
