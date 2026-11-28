# -*- coding: utf-8 -*-
"""A MISTURA DAS CAIXAS PELO CLIENTE (a F3 da rota nova, 28/11/2026; o pedido em docs/design/estudos/rota-nova/pedidos/F3.md; a revisão
independente wf_0b8b7ff8-943, 28/11/2026, e os consertos dela).

O dono, 14/11/2026: "Aplicar o mesmo princípio às caixas de papelão e a qualquer tipo de caixa" (o rasgado, o amarelado, o marrom de
umidade do papel) e "o objetivo é variação, não deteriorar tudo. Alguns itens continuam inteiros". A P3 ("Exatamente"): só os desgastes do
MESMO VOLUME, pela lista do blockstate (a caixa murcha pela conta e as caixas de metal ficam de fora). É o piloto da F1 (o relógio): a lista
com o PESO, que o CLIENTE sorteia pela posição ao desenhar (o MisturaDoClienteTest replica a conta do jogo e do Sodium). A conta do mundo,
o loot e as digitais não mudam: o estado e a variante do servidor são os mesmos.

*** COMO FUNCIONA ***
- Um motor só para os três mods (a decoração, as Ruínas e o Carros): cada gerador escreve os blockstates e os modelos dele como sempre e,
  no fim, chama misturar(...) com a tabela das caixas dele. O motor LÊ os JSON escritos (o blockstate, os modelos e os pais) e, em cada
  chave de cada caixa, troca o modelo pela LISTA: o de antes (o inteiro) e os desgastes, com o peso da família.
- A família vem da TEXTURA (a tabela TEXTURAS: o nome sem o "_gasto"), e a troca é POR MODELO: só as texturas da tabela da caixa trocam
  (o plastico_vermelho é de dezenas de blocos; só os engradados o trocam), e só as que alguma face usa.
- Os desgastes de TEXTURA (o desbotado, o cinza, o podre) são modelos-filho: o "parent" e só as texturas trocadas pelas de desgaste, que
  mudam a textura toda.
- As MARCAS LOCAIS (o lascado, o rachado, o desmanchando) são modelos-filho também, mas a textura de desgaste é pintada SÓ na região que o
  modelo mostra (a união das regiões de UV das faces dele que usam a textura: a revisão achou o lascado pintado onde nenhuma face olha), e
  a máscara entra no nome da textura (o "_m<hash>"): modelos que mostram a mesma região dividem a textura.
- Os DESENHADOS são modelos inteiros, com os mesmos elementos:
  - o ÚMIDO: nas faces de lado, a água sobe do pé da face (o escuro, a linha da maré ondulada, o mofo), pintada no retângulo de cada face;
    nas de cima e de baixo, só o escuro por igual, sem a linha (a revisão: a linha atravessava a tampa);
  - o RASGADO (o papelão solto): no elemento de papelão maior, o RASGO vai na face de lado com mais área À VISTA (fora do que outro elemento
    cobre a até 1 px na frente dela: a etiqueta, a fita, a tampa deitada do tombado; e fora do que é protegido, como a etiqueta do ano), e a
    face de cima do elemento mais alto que cobre 60% da planta do corpo mostra o DE DENTRO; os dois pintados na região da própria face, sem
    esticar a textura e sem furo de recorte ("a peça aberta mostra o de dentro", como a d4d_caixa_aberta);
  - o SEM CANTO (o plástico e o isopor): o canto de cima da caixa sai dos elementos do material sem giro, cada um partido em até 6 caixas
    contidas nele; as faces que ficam guardam o pedaço da UV de antes, na orientação do jogo (o FaceInfo e o BlockFaceUV do 1.20.1), e as
    do corte levam a UV do jogo pela posição. Ele desiste se um elemento de outro material entra no canto ou pousa nele.
  Nenhum passa da caixa do de antes nem baixa o topo dele: a colisão não muda (o MisturaDoClienteTest confere).
- O PROTEGIDO de cada textura volta igual à base depois de pintar: o fundo escuro e a tábua das texturas de prateleira (o pacotes, o
  produtos e o d3d_ultimos: a cena dos produtos, não papelão) e a etiqueta e a alça da frente da caixa-arquivo. O ALFA nunca muda: o
  lascado do caixote vazado pinta a ripa que falta com o escuro de dentro, opaco (a lição o-decalque-no-ar), em vez de abrir uma janela.
- UMA lista por material em TODOS os estados e variantes (o inteiro, o gasto, o tombado, o aberto e o quebrado): a caixa não troca de
  desgaste ao abrir, porque a mesma posição sorteia o mesmo índice com a mesma ordem e os mesmos pesos.
- A CONFERÊNCIA (conferir): os modelos e as texturas citados existem, a UV fica em 0..16, o alfa e o protegido não mudam e CADA desgaste
  muda ao menos N_A_VISTA texels à vista (nas regiões das faces dele); senão, a geração reprova.
- Os ÓRFÃOS: no fim, os modelos de desgaste das caixas da tabela que não saíram desta rodada e as texturas de desgaste que nenhum modelo
  cita são apagados (o "__" não aparece em nenhum outro nome).
- Os nomes: o modelo-filho é "<modelo>__<desgaste><n>" (o medidor lê o desgaste por ele); a textura, "<textura>__<desgaste><n>", com a
  máscara ou a parte da face no fim quando a marca é local.
- A ORDEM dos geradores: a textura de base vem do gerador de texturas (o gera_texturas_decoracao.py, que o gera_decoracao.py roda antes;
  e o gera_texturas.py, de onde sai o papelão das Ruínas que o pallet usa). Mudou o pintor de uma base? Rode depois o gerador da caixa
  (o gera_decoracao.py, o gera_galpoes.py...), senão as texturas de desgaste continuam tiradas da base velha.

    import mistura_das_caixas
    mistura_das_caixas.misturar("devilsden_decoracao", ASSETS, {"caixa_de_papelao": (("papelao",), "solto"), ...})
    python lab/mistura_das_caixas.py --previa [saida.png]   a prévia ampliada (8x) dos desgastes de cada textura de base

--sem-mistura-das-caixas (na linha de comando do gerador): as caixas ficam sem lista (os blockstates de antes) e os desgastes delas são
apagados. Só as caixas: o --sem-mistura da F1 é o dos relógios.
"""
import json
import os
import sys
import zlib

import numpy as np
from PIL import Image

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SEM_MISTURA = "--sem-mistura-das-caixas" in sys.argv
ASSETS_DO_NS = {
    "devilsden_decoracao": os.path.join(RAIZ, "mods", "decoracao", "src", "main", "resources", "assets", "devilsden_decoracao"),
    "devilsden_ruinas": os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources", "assets", "devilsden_ruinas"),
    "devilsden_carros": os.path.join(RAIZ, "mods", "carros", "src", "main", "resources", "assets", "devilsden_carros"),
}
SEP = "__"
# o fundo de cada textura de cena, pelo gerador (o cache do _fundo_do_gerador)
_FUNDOS = {}
# os texels que cada desgaste muda à vista, no mínimo (a revisão: 6 lascados não mudavam nenhum)
N_A_VISTA = 6
# as caixinhas à vista, no mínimo, para a cena da prateleira entrar na mistura (a prateleira gasta quase vazia fica de fora)
MINIMO_DA_CENA = 24

# ============================================================================================ as famílias, os desgastes e os pesos
# (PROPOSTA do agente; o número medido no jogo vale). Cada desgaste: (o nome, o jeito, os pesos de cada desenho). O jeito: "tex" (a textura
# toda trocada), "loc" (a marca local, pintada na região que o modelo mostra), "umido" (o desenhado: o lado e a tampa), "rasgo" (o rasgado
# desenhado) ou "canto" (o sem canto desenhado). Os pesos somam 40 (a lista solta, 2 desenhos) ou 20 (a de dentro de outro móvel, 1 desenho).
FAMILIAS = {
    # o papelão SOLTO (a caixa de papelão, a da laje, a pilha parda do arquivo): inteiro 20, desbotado 25, úmido 25, rasgado 15, desmanchando 15
    ("papelao", "solto"): [("inteiro", None, (8,)), ("desbotado", "tex", (5, 5)), ("umido", "umido", (5, 5)), ("rasgado", "rasgo", (3, 3)),
                           ("desmanchando", "loc", (3, 3))],
    # o papelão DENTRO de outro móvel (o pedido: "só com a troca de textura"; um desenho: o detalhe é pequeno): 20, 30, 25, 25
    ("papelao", "dentro"): [("inteiro", None, (4,)), ("desbotado", "tex", (6,)), ("umido", "umido", (5,)), ("desmanchando", "loc", (5,))],
    # o PACOTE de plástico dos produtos (o pacote de arroz, d3d_pacote: o plano o põe no papelão, o código diz plástico; a decisão do integrador
    # de 28/11/2026, até o dono: só o desgaste de textura que cabe ao plástico, o desbotado e o úmido): inteiro 30, desbotado 35, úmido 35
    ("pacote", "dentro"): [("inteiro", None, (6,)), ("desbotado", "tex", (7,)), ("umido", "umido", (7,))],
    # a madeira: inteiro 30, cinza 25, podre 25, lascado (a ripa quebrada ou faltando) 20
    ("madeira", "solto"): [("inteiro", None, (12,)), ("cinza", "tex", (5, 5)), ("podre", "tex", (5, 5)), ("lascado", "loc", (4, 4))],
    # o plástico: inteiro 35, desbotado 30, rachado 20, sem canto 15
    ("plastico", "solto"): [("inteiro", None, (14,)), ("desbotado", "tex", (6, 6)), ("rachado", "loc", (4, 4)), ("sem_canto", "canto", (3, 3))],
    # o isopor (a cor do servidor já dá o encardido e o amarelado): inteiro 45, rachado 30, sem canto 25
    ("isopor", "solto"): [("inteiro", None, (18,)), ("rachado", "loc", (6, 6)), ("sem_canto", "canto", (5, 5))],
}
# a família de cada textura de base (o nome sem o "_gasto"; a mesma tabela nos três mods)
TEXTURAS = {
    # o papelão: a caixa, a pilha parda do arquivo, a pizza, as caixinhas dos produtos e a cena da prateleira (o pacotes, o produtos e o
    # d3d_ultimos: as caixinhas sobre o fundo escuro, que é PROTEGIDO)
    "papelao": "papelao", "d4d_papelao_mofado": "papelao", "d4d_arquivo_pardo_frente": "papelao", "d3i_pizza": "papelao",
    "d3i_pizza_dentro": "papelao", "pacotes": "papelao", "produtos": "papelao", "d3d_ultimos": "papelao", "d3d_caixinha": "papelao",
    # o pacote de plástico (o arroz)
    "d3d_pacote": "pacote",
    # a madeira: o caixote, o baú, a caixa militar, a caixa dos dentes de caçamba
    "caixote": "madeira", "banca_caixote": "madeira", "caixote_fundo": "madeira", "caixa_militar": "madeira", "caixa_dentro": "madeira",
    "r4_caixa_de_madeira": "madeira", "d3s_oliva": "madeira", "d34_madeira_crua": "madeira", "d33_bau_azul": "madeira",
    "d33_bau_rosa": "madeira", "d33_bau_amarelo": "madeira", "d33_bau_verde": "madeira", "d33_bau_dentro": "madeira",
    # o plástico: os engradados, a polionda do arquivo
    "plastico_vermelho": "plastico", "plastico_amarelo": "plastico", "d4d_polionda_azul": "plastico", "d4d_polionda_amarela": "plastico",
    "d4d_arquivo_azul_frente": "plastico", "d4d_arquivo_amarelo_frente": "plastico",
    # o isopor do Carros (as 4 cores do servidor)
    "caixa_de_isopor_branca": "isopor", "caixa_de_isopor_encardida": "isopor", "caixa_de_isopor_amarelada": "isopor",
    "caixa_de_isopor_cinza": "isopor",
}
# as texturas de CENA da prateleira (o fundo escuro e neutro e a tábua não são papelão: voltam iguais à base) e as linhas da tábua de cada
# uma (o _caixinhas do gera_texturas_decoracao.py: a tábua a cada 8 px, nas linhas 7 e 15; o pacotes não tem tábua)
CENAS = {"pacotes": (), "produtos": (7, 15), "d3d_ultimos": (7, 15)}
# as frentes da caixa-arquivo: a etiqueta clara com o ano e a alça vazada voltam iguais à base
FRENTES = {"d4d_arquivo_azul_frente", "d4d_arquivo_amarelo_frente", "d4d_arquivo_pardo_frente"}
DIRECOES = ("north", "south", "east", "west", "up", "down")
LADOS = ("north", "south", "east", "west")


def _base(nome):
    return nome[:-6] if nome.endswith("_gasto") else nome


# ============================================================================================ as máscaras


def _regiao(uv):
    """A região da face na textura em unidades de UV (as colunas e as linhas inteiras que ela toca; a ordem pode vir trocada)."""
    u0, v0, u1, v1 = uv
    a, b = sorted((u0, u1)), sorted((v0, v1))
    return int(np.floor(a[0])), int(np.floor(b[0])), int(np.ceil(a[1])), int(np.ceil(b[1]))


def _mascara(retangulos, forma):
    """A máscara (h x w) da união dos retângulos de UV (o 16 da UV vira a largura da textura)."""
    h, w = forma[:2]
    s = w / 16.0
    m = np.zeros((h, w), bool)
    for x0, y0, x1, y1 in retangulos:
        m[max(0, int(np.floor(y0 * s))):min(h, int(np.ceil(y1 * s))), max(0, int(np.floor(x0 * s))):min(w, int(np.ceil(x1 * s)))] = True
    return m


def _mascara_uv(uv, forma, toca=False):
    """Os texels do retângulo de UV: os de centro dentro dele, ou (toca) todo texel que ele toca (a corda de 0,4 px cobre a coluna inteira:
    a 2ª revisão)."""
    h, w = forma[:2]
    s = w / 16.0
    u0, u1 = sorted((uv[0], uv[2]))
    v0, v1 = sorted((uv[1], uv[3]))
    if toca:
        m = np.zeros((h, w), bool)
        x0, x1 = int(np.floor(u0 * s + 1e-6)), int(np.ceil(u1 * s - 1e-6))
        y0, y1 = int(np.floor(v0 * s + 1e-6)), int(np.ceil(v1 * s - 1e-6))
        if x1 > x0 and y1 > y0:
            m[max(0, y0):min(h, y1), max(0, x0):min(w, x1)] = True
        return m
    cx = (np.arange(w) + 0.5) / s
    cy = (np.arange(h) + 0.5) / s
    return (cy[:, None] >= v0) & (cy[:, None] <= v1) & (cx[None, :] >= u0) & (cx[None, :] <= u1)


def _texels(retangulo, forma):
    """O retângulo de UV em texels (x0, y0, x1, y1), o fim exclusivo."""
    s = forma[1] / 16.0
    x0, y0, x1, y1 = retangulo
    return (max(0, int(np.floor(x0 * s))), max(0, int(np.floor(y0 * s))), min(forma[1], int(np.ceil(x1 * s))),
            min(forma[0], int(np.ceil(y1 * s))))


def _hash(m):
    return "%06x" % (zlib.crc32(np.packbits(m).tobytes()) & 0xFFFFFF)


def _fundo_do_gerador(ref):
    """O FUNDO de uma textura de cena (o vão e a POEIRA dele: a 2ª revisão achou a poeira de lum 94-98 fora do corte pela cor), pelo próprio
    gerador: a textura refeita duas vezes, com o fundo de sempre e com um fundo-sentinela (a mesma semente, o fundo deslocado); o texel que
    muda é do fundo. None se o gerador não refaz o PNG byte a byte."""
    if ref in _FUNDOS:
        return _FUNDOS[ref]
    nome = ref.split("/")[-1]
    m = None
    try:
        import gera_texturas_decoracao as gt
        fazer = gt.MATERIAIS.get(_base(nome))
        png = os.path.join(ASSETS_DO_NS["devilsden_decoracao"], "textures", "block", nome + ".png")
        if fazer is not None and os.path.exists(png):
            gasto = nome.endswith("_gasto")
            a = fazer(_base(nome), gasto)
            original = gt.base

            def deslocada(cor, r, grao=10.0):
                t = original(cor, r, grao)
                t[..., :3] += 97.0
                return t

            gt.base = deslocada
            try:
                b = fazer(_base(nome), gasto)
            finally:
                gt.base = original
            igual = np.array_equal(np.clip(a, 0, 255).astype(np.uint8), np.array(Image.open(png).convert("RGBA")))
            fundo = np.abs(np.clip(a, 0, 255) - np.clip(b, 0, 255))[..., :3].max(-1) > 0.5
            if igual and fundo.any():
                m = fundo
    except Exception as e:                                             # noqa: BLE001
        print(f"[mistura] AVISO: o fundo de {ref} não saiu do gerador ({e}); vale o corte pela cor")
    _FUNDOS[ref] = m
    return m


def protegidos(ref, base):
    """Os texels que nenhum desgaste muda (voltam iguais à base): o FUNDO e a TÁBUA da cena da prateleira (o fundo pelo próprio gerador, com a
    poeira; se o gerador não refaz o PNG, o corte pela cor: o croma < 18 e a luminância < 100; a tábua, as linhas dela), e a etiqueta e a alça
    da frente da caixa-arquivo (o retângulo das claras e o das escuras)."""
    nome = _base(ref.split("/")[-1])
    h, w = base.shape[:2]
    m = np.zeros((h, w), bool)
    rgb = base[..., :3]
    lum = rgb @ np.array([0.299, 0.587, 0.114])
    if nome in CENAS:
        fundo = _fundo_do_gerador(ref)
        m |= fundo if fundo is not None else (lum < 100) & (rgb.max(-1) - rgb.min(-1) < 18)
        for y in CENAS[nome]:
            if y < h:
                m[y, :] = True
    if nome in FRENTES:
        for sel in (lum > 190, lum < 35):
            pts = np.argwhere(sel)
            if len(pts):
                (y0, x0), (y1, x1) = pts.min(0), pts.max(0)
                m[y0:y1 + 1, x0:x1 + 1] = True
    return m


# ============================================================================================ os pintores das texturas de desgaste
# Cada pintor recebe a textura (float, h x w x 4), o gerador da semente e o 'info': a "mascara" (onde a marca local pode ir: o que o modelo
# mostra), os "retangulos" (as faces de lado do úmido, em texels, sem repetição), a "uv" e o "livre" (o rasgo). Depois de pintar, o alfa,
# o protegido e o que fica fora da máscara voltam iguais à base (textura_de_desgaste).

def _rng(nome):
    return np.random.default_rng(zlib.crc32(("mistura/" + nome).encode("utf-8")))


def _vazado(t):
    """A textura de recorte com o vão (o caixote: as frestas entre as ripas)."""
    return bool((t[..., 3] < 128).any())


def _mistura(t, cor, forca, mascara=None):
    c = np.array(cor, float)
    m = forca if mascara is None else mascara * forca
    if np.ndim(m):
        m = m[..., None]
    t[..., :3] = t[..., :3] * (1 - m) + c * m
    return t


def _manchas_suaves(r, h, w, quantas, raio):
    """Uma máscara de 0 a 1 com manchas redondas de borda mole (o desbotado por partes, o mofo)."""
    yy, xx = np.mgrid[0:h, 0:w]
    m = np.zeros((h, w))
    for _ in range(quantas):
        cy, cx = r.uniform(0, h), r.uniform(0, w)
        rr = r.uniform(*raio)
        m = np.maximum(m, np.clip(1 - np.hypot(yy - cy, xx - cx) / rr, 0, 1))
    return m


def _onde(info, t):
    """A máscara da marca local (toda a textura opaca, se não há máscara)."""
    m = info.get("mascara") if info else None
    return (np.ones(t.shape[:2], bool) if m is None else m) & (t[..., 3] > 0)


def _ponto(r, m):
    """Um texel sorteado dentro da máscara (None se ela está vazia)."""
    pts = np.argwhere(m)
    return tuple(pts[int(r.integers(0, len(pts)))]) if len(pts) else None


def _trinca(t, r, m, passos, escura, clara=None, cor_clara=(236, 232, 224)):
    """Uma trinca de 1 px (o passeio aleatório) que nasce e anda dentro da máscara, com a marca clara ao lado (o esforço do plástico)."""
    h, w = t.shape[:2]
    p = _ponto(r, m)
    if p is None:
        return
    y, x = p
    dy, dx = (0, 1) if r.random() < 0.5 else (1, 0)
    for _ in range(passos):
        if m[y, x]:
            t[y, x, :3] = t[y, x, :3] * escura
            if clara:
                yy, xx = (y + dx) % h, (x + dy) % w
                if m[yy, xx]:
                    t[yy, xx, :3] = t[yy, xx, :3] * (1 - clara) + np.array(cor_clara, float) * clara
        if r.random() < 0.35:
            dy, dx = (dy + int(r.choice((-1, 1)))) % 2, (dx + 1) % 2
        y, x = (y + dy) % h, (x + dx) % w


def p_desbotado_papelao(t, r, info):
    """O papelão desbotado: o pardo lavado pelo sol e pela chuva, puxado para o bege acinzentado, por partes, com os escorridos claros."""
    h, w = t.shape[:2]
    m = 0.35 + 0.3 * _manchas_suaves(r, h, w, 3, (3, 7))
    _mistura(t, (206, 194, 168), 1.0, m)
    for _ in range(int(r.integers(2, 4))):
        x, y0 = int(r.integers(0, w)), int(r.integers(0, h // 2))
        y1 = min(h, y0 + int(r.integers(4, 9)))
        t[y0:y1, x, :3] = np.minimum(255, t[y0:y1, x, :3] * 1.08)
    t[..., :3] += (r.random((h, w, 1)) - 0.5) * 6
    return t


def p_umido_lado(t, r, info):
    """O úmido nas faces de LADO: em cada retângulo (o de cada face de lado que se vê, SEM REPETIÇÃO: a 2ª revisão achou o mesmo retângulo
    pintado de 2 a 16 vezes, e o pé quase preto, com cara de queimado), a água subiu do pé da face: o de baixo escuro, a linha da maré ondulada
    e mais escura. Os fatores de cada retângulo se juntam pelo MÍNIMO e se aplicam UMA vez por texel (os retângulos que se sobrepõem, como no
    pallet, não escurecem duas vezes); depois o mofo em pontos e um escorrido acima da linha."""
    h, w = t.shape[:2]
    fator = np.ones((h, w))
    tinta = np.zeros((h, w), bool)
    topos = []
    for x0, y0, x1, y1 in dict.fromkeys(info["retangulos"]):
        alto = y1 - y0
        if alto < 2 or x1 <= x0:
            continue
        nivel = r.uniform(0.35, 0.6) * alto
        fase, amp = r.uniform(0, 6.3), r.uniform(0.4, 1.0)
        topo = y1
        for x in range(x0, x1):
            linha = int(round(y1 - nivel + amp * np.sin(x * 0.9 + fase)))
            linha = max(y0 + 1, min(y1 - 1, linha))
            topo = min(topo, linha)
            fator[linha:y1, x] = np.minimum(fator[linha:y1, x], 0.66)
            fator[linha, x] = min(fator[linha, x], 0.56)              # a linha da maré
            tinta[linha:y1, x] = True
        topos.append((x0, y0, x1, y1, topo))
    t[..., :3] = t[..., :3] * fator[..., None] + np.where(tinta[..., None], np.array((52, 44, 30), float) * 0.08, 0)
    for x0, y0, x1, y1, topo in topos:
        for _ in range(int(r.integers(1, 3))):                        # o mofo
            y, x = int(r.integers(topo, y1)), int(r.integers(x0, x1))
            t[y, x, :3] = t[y, x, :3] * 0.5 + np.array((58, 64, 46), float) * 0.5
        x = int(r.integers(x0, x1))                                   # o escorrido
        t[max(y0, topo - int(r.integers(1, 4))):topo, x, :3] *= 0.86
    return t


def p_umido_topo(t, r, info):
    """O úmido na TAMPA e no fundo: o escuro por igual (a caixa molhada), umas manchas pequenas, nenhuma linha da maré."""
    h, w = t.shape[:2]
    t[..., :3] = t[..., :3] * 0.74 + np.array((52, 44, 30), float) * 0.06
    for _ in range(int(r.integers(2, 5))):
        y, x = int(r.integers(0, h)), int(r.integers(0, w))
        t[y, x, :3] *= 0.82
    return t


def p_desmanchando(t, r, info):
    """O papelão desmanchando: a capa de fora descolou por partes e mostra a ONDA do miolo (as listras do papelão ondulado), com a borda
    clara rasgada; as beiradas da face mais escuras e moles. Só dentro da região que o modelo mostra."""
    h, w = t.shape[:2]
    m = _onde(info, t)
    yy, xx = np.mgrid[0:h, 0:w]
    onda = np.where(xx % 2 == 0, 0, 1)[..., None]
    miolo = np.where(onda, np.array((130, 100, 66), float), np.array((166, 132, 88), float))
    livre = m & ~info.get("protegido", np.zeros((h, w), bool))
    for _ in range(int(r.integers(2, 4))):
        p = _ponto(r, livre)
        if p is None:
            break
        cy, cx = p[0] + 0.5, p[1] + 0.5
        ry, rx = r.uniform(1.2, 2.6), r.uniform(1.4, 3.0)
        d = ((yy + 0.5 - cy) / ry) ** 2 + ((xx + 0.5 - cx) / rx) ** 2 + (r.random((h, w)) - 0.5) * 0.5
        dentro = (d < 1) & livre
        borda = (d >= 1) & (d < 1.6) & livre & (r.random((h, w)) < 0.7)
        t[..., :3] = np.where(dentro[..., None], miolo, t[..., :3])
        t[..., :3] = np.where(borda[..., None], np.array((214, 196, 158), float), t[..., :3])
    # a beirada da região (o texel da máscara vizinho de um de fora) mole e escura
    fora = ~m
    beira = m & (np.roll(fora, 1, 0) | np.roll(fora, -1, 0) | np.roll(fora, 1, 1) | np.roll(fora, -1, 1))
    t[beira & (r.random((h, w)) < 0.45), :3] *= 0.78
    return t


def p_cinza(t, r, info):
    """A madeira cinza do tempo: a cor quase some (fica um quinto dela), fica o veio em prata acinzentada, com fios mais claros. Na madeira
    PINTADA, o enfeite gasta junto (a revisão: o baú cinza com as estrelas perfeitas lia como tinta nova): o claro destacado perde o contraste
    e some em parte, como a tinta."""
    lum = t[..., 0] * 0.3 + t[..., 1] * 0.59 + t[..., 2] * 0.11
    cinza = lum * 0.55 + 66
    t[..., 0], t[..., 1], t[..., 2] = (cinza * 0.8 + t[..., 0] * 0.2, cinza * 0.98 * 0.8 + t[..., 1] * 0.2, cinza * 0.93 * 0.8 + t[..., 2] * 0.2)
    h, w = t.shape[:2]
    opaco = t[..., 3] > 0
    if opaco.any():
        lum2 = t[..., :3] @ np.array([0.299, 0.587, 0.114])
        meio = float(np.median(lum2[opaco]))
        enfeite = opaco & (lum2 > meio + 28)
        some = enfeite & (r.random((h, w)) < 0.55)
        fundo = np.median(t[opaco & ~enfeite][:, :3], axis=0) if (opaco & ~enfeite).any() else np.array((120, 116, 108), float)
        t[some, :3] = fundo * (0.92 + 0.16 * r.random((int(some.sum()), 1)))
        resto = enfeite & ~some
        t[resto, :3] = t[resto, :3] * 0.45 + fundo * 0.55
    for _ in range(int(r.integers(2, 4))):
        y = int(r.integers(0, h))
        x0 = int(r.integers(0, w))
        t[y, x0:min(w, x0 + int(r.integers(3, 8))), :3] *= 1.12
    return t


def p_podre(t, r, info):
    """A madeira apodrecida: escura e úmida, o mofo verde-escuro e os pontos pretos, mais carregados embaixo."""
    h, w = t.shape[:2]
    t[..., :3] = t[..., :3] * 0.55 + np.array((34, 26, 18), float) * 0.3
    m = _manchas_suaves(r, h, w, int(r.integers(2, 4)), (2, 4.5))
    baixo = np.clip((np.mgrid[0:h, 0:w][0] - h * 0.4) / (h * 0.6), 0, 1)
    _mistura(t, (46, 56, 38), 0.75, np.clip(m + 0.5 * baixo, 0, 1))
    for _ in range(int(r.integers(4, 8))):
        y, x = int(r.integers(0, h)), int(r.integers(0, w))
        t[y, x, :3] = (26, 24, 20)
    return t


ESCURO_DE_DENTRO = np.array((40, 31, 22), float)


def _escuro_com_grao(t, ys, xs):
    """O de dentro com o grão da madeira (a 2ª revisão: o escuro chapado lia como tábua preta): a própria madeira na sombra."""
    t[ys, xs, :3] = t[ys, xs, :3] * 0.36 + ESCURO_DE_DENTRO * 0.22


def p_lascado(t, r, info):
    """A ripa quebrada ou faltando, só onde o modelo mostra (a máscara das faces que se veem). No caixote VAZADO (as frestas de hoje): um
    pedaço de uma ripa falta, numa faixa que mostra ao menos 2 linhas e 4 colunas (a 2ª revisão: uma linha só lia como emenda), pintado com
    o de dentro na sombra (o escuro com o grão da madeira, opaco: o alfa não muda), e as pontas quebradas mais claras, de lasca velha. Na tábua
    CHEIA: a rachadura ao longo do veio (só onde a linha mostra ao menos 5 colunas) e o lasco na beira, com o mesmo escuro."""
    h, w = t.shape[:2]
    m = _onde(info, t)
    if not m.any():
        return t
    if _vazado(t):
        cheias = [y for y in range(h) if (t[y, :, 3] > 128).mean() > 0.8]
        faixas, atual = [], []
        for y in cheias:
            if atual and y != atual[-1] + 1:
                faixas.append(atual)
                atual = []
            atual.append(y)
        if atual:
            faixas.append(atual)
        boas = []
        for f in faixas:
            linhas = [y for y in f if m[y].sum() >= 4]
            cols = m[linhas].all(axis=0) if linhas else np.zeros(w, bool)
            if len(linhas) >= 2 and cols.sum() >= 4:
                boas.append((linhas, np.nonzero(cols)[0]))
        if boas:
            linhas, cols = boas[int(r.integers(0, len(boas)))]
            n = int(min(len(cols), r.integers(4, 9)))
            i0 = int(r.integers(0, len(cols) - n + 1))
            x0, x1 = int(cols[i0]), int(cols[i0 + n - 1]) + 1
            for y in linhas:
                _escuro_com_grao(t, y, slice(x0, x1))
                for x in (x0 - 1, x1):
                    if 0 <= x < w and t[y, x, 3] > 0:
                        t[y, x, :3] = t[y, x, :3] * 0.6 + np.array((128, 118, 100), float) * 0.4
            return t
    linhas = [y for y in range(1, h - 1) if m[y].sum() >= 5]
    for _ in range(int(r.integers(1, 3))):
        if not linhas:
            break
        y = int(linhas[int(r.integers(0, len(linhas)))])
        cols = np.nonzero(m[y])[0]
        n = int(min(len(cols), r.integers(5, 12)))
        i0 = int(r.integers(0, len(cols) - n + 1))
        xs = cols[i0:i0 + n]
        _escuro_com_grao(t, y, xs)
        t[y, xs, :3] *= 0.7
        if y > 0:
            t[y - 1, xs, :3] = np.minimum(255, t[y - 1, xs, :3] * 1.1)
    pts = np.argwhere(m)
    (ya, xa), (yb, xb) = pts.min(0), pts.max(0)
    canto = int(r.integers(0, 4))
    ys = slice(ya, ya + 2) if canto < 2 else slice(max(ya, yb - 1), yb + 1)
    xs = slice(xa, xa + 3) if canto % 2 == 0 else slice(max(xa, xb - 2), xb + 1)
    _escuro_com_grao(t, ys, xs)
    return t


def p_desbotado_plastico(t, r, info):
    """O plástico desbotado do sol: calcário, a cor puxada para o branco-acinzentado, mais forte por cima."""
    h, w = t.shape[:2]
    cima = np.clip(1 - np.mgrid[0:h, 0:w][0] / h, 0, 1)
    m = 0.32 + 0.18 * cima + 0.15 * _manchas_suaves(r, h, w, 3, (3, 6))
    _mistura(t, (222, 216, 206), 1.0, m)
    t[..., :3] += (r.random((h, w, 1)) - 0.5) * 8
    return t


def p_rachado(t, r, info):
    """O plástico rachado: 2 ou 3 trincas escuras de 1 px, com a marca branca do esforço ao lado, dentro da região que o modelo mostra."""
    m = _onde(info, t)
    for _ in range(int(r.integers(2, 4))):
        _trinca(t, r, m, int(r.integers(5, 11)), 0.38, 0.5)
    return t


def p_rachado_isopor(t, r, info):
    """O isopor rachado: as trincas cinzentas que quebram as bolinhas, e umas bolinhas que caíram (os pontinhos fundos)."""
    m = _onde(info, t)
    for _ in range(int(r.integers(2, 4))):
        _trinca(t, r, m, int(r.integers(6, 12)), 0.6)
    for _ in range(int(r.integers(3, 6))):
        p = _ponto(r, m)
        if p is not None:
            t[p[0], p[1], :3] *= 0.78
    return t


def p_rasgo(t, r, info):
    """O RASGO na face de lado (o papelão solto): dentro do 'livre' (a região da face à vista e sem o protegido), o buraco de borda irregular
    com o escuro de dentro (a parede de trás iluminada por ele, mais clara embaixo), a borda clara do papel rasgado e um farrapo em cima."""
    h, w = t.shape[:2]
    livre = info["livre"]
    pts = np.argwhere(livre)
    if not len(pts):
        return t
    (ya, xa), (yb, xb) = pts.min(0), pts.max(0)
    lw, lh = xb - xa + 1, yb - ya + 1
    bw, bh = max(3, int(round(lw * r.uniform(0.4, 0.6)))), max(2, int(round(lh * r.uniform(0.4, 0.55))))
    melhor = None
    for _ in range(40):
        bx = xa + int(r.integers(0, max(1, lw - bw + 1)))
        by = ya + int(r.integers(0, max(1, lh - bh + 1)))
        buraco = np.zeros((h, w), bool)
        for x in range(bx, min(w, bx + bw)):
            cima = by + int(r.integers(0, 2)) if x not in (bx, bx + bw - 1) else by + 1
            baixo = by + bh - int(r.integers(0, 2))
            buraco[max(0, cima):min(h, baixo), x] = True
        buraco &= livre
        if melhor is None or buraco.sum() > melhor.sum():
            melhor = buraco
        if buraco.sum() >= 0.8 * bw * bh:
            break
    buraco = melhor
    ys, xs = np.nonzero(buraco)
    if len(ys):
        topo, fundo = ys.min(), ys.max()
        for y, x in zip(ys, xs):
            f = (y - topo) / max(1, fundo - topo)
            t[y, x, :3] = np.array((38, 29, 20), float) * (1 - f) + np.array((84, 64, 42), float) * f
        borda = np.zeros((h, w), bool)
        for dy, dx in ((-1, 0), (1, 0), (0, -1), (0, 1)):
            borda |= np.roll(np.roll(buraco, dy, 0), dx, 1)
        borda &= ~buraco & livre & (r.random((h, w)) < 0.75)
        t[borda, :3] = (212, 190, 150)
        fx = int(xs[int(r.integers(0, len(xs)))])
        for y in range(topo, min(h, topo + int(r.integers(1, 3)))):
            if livre[y, fx]:
                t[y, fx, :3] = (196, 170, 122)
    return t


def p_dentro(t, r, info):
    """O DE DENTRO na face de cima (o papelão solto aberto pelo rasgo): na região da UV, a borda do corte (o pardo claro, comida em uns
    pontos), as paredes por dentro (a de trás mais clara, a da frente mais escura) e o fundo escuro com uns farelos."""
    h, w = t.shape[:2]
    x0, y0, x1, y1 = _texels(_regiao(info["uv"]), t.shape)
    if x1 - x0 < 3 or y1 - y0 < 3:
        return t
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = min(x - x0, x1 - 1 - x, y - y0, y1 - 1 - y)
            if d == 0:
                c = (198, 166, 118) if r.random() < 0.8 else (120, 92, 60)
            elif d == 1:
                if y - y0 == 1:
                    c = (150, 118, 80)
                elif y1 - 1 - y == 1:
                    c = (92, 70, 46)
                else:
                    c = (120, 94, 62)
            else:
                c = np.array((64, 49, 33), float) * (0.9 + 0.2 * r.random())
            t[y, x, :3] = c
    for _ in range(int(r.integers(1, 4))):
        y, x = int(r.integers(y0 + 2, max(y0 + 3, y1 - 2))), int(r.integers(x0 + 2, max(x0 + 3, x1 - 2)))
        if y < h and x < w:
            t[y, x, :3] = (150, 124, 86)
    return t


PINTORES = {
    ("papelao", "desbotado"): p_desbotado_papelao, ("papelao", "desmanchando"): p_desmanchando,
    ("papelao", "umido_lado"): p_umido_lado, ("papelao", "umido_topo"): p_umido_topo,
    ("papelao", "rasgo"): p_rasgo, ("papelao", "dentro"): p_dentro,
    ("pacote", "desbotado"): p_desbotado_plastico, ("pacote", "umido_lado"): p_umido_lado, ("pacote", "umido_topo"): p_umido_topo,
    ("madeira", "cinza"): p_cinza, ("madeira", "podre"): p_podre, ("madeira", "lascado"): p_lascado,
    ("plastico", "desbotado"): p_desbotado_plastico, ("plastico", "rachado"): p_rachado, ("isopor", "rachado"): p_rachado_isopor,
}


# ============================================================================================ os modelos


class Mod:
    """Os JSON de um mod (o namespace e a pasta dos assets), com o cache dos modelos lidos."""

    def __init__(self, ns, assets=None):
        self.ns = ns
        self.assets = assets or ASSETS_DO_NS[ns]
        self.cache = {}
        self.pngs = {}
        self.escritos = []
        self.texturas_feitas = {}
        self.pares = []
        self.poucos = []
        self.cenas_vazias = []

    def caminho_do_modelo(self, ref):
        ns, nome = ref.split(":", 1) if ":" in ref else (self.ns, ref)
        return os.path.join(ASSETS_DO_NS.get(ns, self.assets) if ns != self.ns else self.assets, "models", nome + ".json")

    def modelo(self, ref):
        if ref not in self.cache:
            with open(self.caminho_do_modelo(ref), encoding="utf-8") as f:
                self.cache[ref] = json.load(f)
        return self.cache[ref]

    def resolvido(self, ref):
        """O modelo com os pais (os do nosso namespace): as texturas juntas (a do filho por cima), os elementos do mais perto, o pai do
        jogo e as outras chaves (o ambientocclusion, o display)."""
        cadeia = []
        atual = ref
        while atual and atual.split(":")[0] in ASSETS_DO_NS:
            d = self.modelo(atual)
            cadeia.append(d)
            atual = d.get("parent")
        texturas, elementos, extra = {}, None, {}
        for d in reversed(cadeia):
            texturas.update(d.get("textures", {}))
            for k, v in d.items():
                if k not in ("parent", "textures", "elements"):
                    extra[k] = v
        for d in cadeia:
            if "elements" in d:
                elementos = d["elements"]
                break
        return {"pai": atual or "minecraft:block/block", "texturas": texturas, "elementos": elementos or [], "extra": extra}

    def textura_png(self, ref):
        ns, nome = ref.split(":", 1)
        return os.path.join(ASSETS_DO_NS[ns], "textures", nome + ".png")

    def png(self, ref):
        if ref not in self.pngs:
            self.pngs[ref] = np.array(Image.open(self.textura_png(ref)).convert("RGBA"), dtype=float)
        return self.pngs[ref]

    def escrever_modelo(self, nome, obj):
        caminho = os.path.join(self.assets, "models", "block", nome + ".json")
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(obj, f, indent=2, ensure_ascii=False)
            f.write("\n")
        self.cache[self.ns + ":block/" + nome] = obj
        self.escritos.append(nome)

    def textura_de_desgaste(self, ref, desgaste, n, familia, info=None, extra=""):
        """A textura de desgaste da textura 'ref' (o PNG de base, pintado); devolve a referência dela (o mesmo namespace). Depois do pintor,
        o alfa, o protegido e o que fica fora da máscara voltam iguais à base."""
        ns, nome = ref.split(":", 1)
        base = nome.split("/")[-1]
        sufixo = f"{SEP}{desgaste}{n}" + (f"_{extra}" if extra else "")
        novo = f"{ns}:block/{base}{sufixo}"
        if novo in self.texturas_feitas:
            return novo
        b = self.png(ref)
        arr = np.array(b)
        info = dict(info or {})
        prot = protegidos(ref, b)
        info["protegido"] = prot
        arr = PINTORES[(familia, desgaste)](arr, _rng(base + sufixo), info)
        arr[..., :3] = np.clip(arr[..., :3], 0, 255)
        arr[..., 3] = b[..., 3]
        arr[prot] = b[prot]
        if info.get("mascara") is not None:
            arr[~info["mascara"]] = b[~info["mascara"]]
        Image.fromarray(arr.astype(np.uint8), "RGBA").save(self.textura_png(novo), optimize=True)
        self.pngs[novo] = arr.astype(np.uint8).astype(float)
        self.texturas_feitas[novo] = (ref, desgaste, n)
        return novo


def _face_ref(e, d, res):
    """A chave e a textura de verdade da face (segue o '#')."""
    f = e["faces"].get(d)
    if not f:
        return None, None
    k = f["texture"].lstrip("#")
    v = res["texturas"].get(k)
    while v and v.startswith("#"):
        k = v[1:]
        v = res["texturas"].get(k)
    return k, v


def _uv_da_face(f, d, e):
    return f.get("uv") or _uv_do_jogo(d, e["from"], e["to"])


def _troca(mod, res, permitidas):
    """As chaves do modelo resolvido cuja textura é da tabela da caixa E aparece em alguma face (o pallet vazio leva o papelão no mapa sem
    nenhuma face de papelão: ficaria com um desgaste que não se vê): {chave: (a referência, a família)}."""
    usadas = {_face_ref(e, d, res)[1] for e in res["elementos"] for d in e["faces"]}
    saida = {}
    for k, v in res["texturas"].items():
        if v.startswith("#") or ":" not in v or v not in usadas:
            continue
        b = _base(v.split("/")[-1])
        if b in permitidas and b in TEXTURAS:
            saida[k] = (v, TEXTURAS[b])
    return saida


def _mascara_da_face(els, i, d, uv, forma, mod=None, res=None):
    """Os texels que a face d do elemento i mostra: o de centro dentro da UV, menos o que outro elemento cobre encostado nela (a até 0,05
    px), e nada na face de BAIXO (a 2ª revisão: o lascado caía na face de baixo do caixote, colada no tampo, e ninguém o via)."""
    if d == "down":
        return np.zeros(forma[:2], bool)
    return _mascara_uv(uv, forma) & ~_cobertos(els, i, d, uv, forma, 0.05, mod, res)


def _regioes(mod, res):
    """As regiões que o modelo mostra de cada textura: {a referência: {"todas": [retângulos de UV], "vis": a máscara do que se vê,
    "lados": [os retângulos em texels das faces de lado que se veem, sem repetição], "vis_lados": a máscara delas}}."""
    saida = {}
    els = res["elementos"]
    for i, e in enumerate(els):
        for d, f in e["faces"].items():
            _, v = _face_ref(e, d, res)
            if not v:
                continue
            forma = mod.png(v).shape
            uv = _uv_da_face(f, d, e)
            g = saida.setdefault(v, {"todas": [], "vis": np.zeros(forma[:2], bool), "lados": [], "vis_lados": np.zeros(forma[:2], bool)})
            g["todas"].append(_regiao(uv))
            mf = _mascara_da_face(els, i, d, uv, forma, mod, res)
            g["vis"] |= mf
            if d in LADOS and mf.any():
                g["vis_lados"] |= mf
                ret = _texels(_regiao(uv), forma)
                if ret not in g["lados"]:
                    g["lados"].append(ret)
    return saida


def _familia_do_modelo(trocas):
    contagem = {}
    for _, fam in trocas.values():
        contagem[fam] = contagem.get(fam, 0) + 1
    return max(sorted(contagem), key=lambda f: contagem[f]) if contagem else None


def _filho_de_textura(mod, modelo, res, trocas, desgaste, n, regioes, local):
    """O modelo-filho do desgaste de textura: o 'parent' e as texturas trocadas das chaves cuja família tem o pintor do desgaste (a marca
    local, pintada só no que o modelo mostra: as faces que se veem, sem a de baixo e sem o que outra peça cobre; a máscara no nome). None se
    nenhuma chave troca."""
    texturas = {}
    for k, (ref, fam) in trocas.items():
        if (fam, desgaste) not in PINTORES:
            continue
        info, extra = None, ""
        if local:
            m = regioes[ref]["vis"]
            info, extra = {"mascara": m}, "m" + _hash(m)
        texturas[k] = mod.textura_de_desgaste(ref, desgaste, n, fam, info, extra)
    if not texturas:
        return None
    nome = modelo.split("/")[-1] + f"{SEP}{desgaste}{n}"
    mod.escrever_modelo(nome, {"parent": modelo, "textures": texturas})
    return mod.ns + ":block/" + nome


def _volume(e):
    return float(np.prod([b - a for a, b in zip(e["from"], e["to"])]))


def _umido(mod, modelo, res, trocas, n, regioes):
    """O ÚMIDO desenhado: os mesmos elementos; cada face de lado com textura da tabela (da família que tem o úmido) leva a água subindo do pé
    (os retângulos das faces de lado que se veem, sem repetição, na textura do lado), e as de cima e de baixo, o escuro por igual (a textura
    da tampa, sem a linha da maré). Na cena da prateleira (a fileira de caixinhas sobre o fundo), o escuro por igual em toda face: a água do pé
    da face não tem sentido numa fileira de produtos. None se nenhuma face troca."""
    elementos = json.loads(json.dumps(res["elementos"]))
    texturas = dict(res["texturas"])
    mudou = False
    for e0, e in zip(res["elementos"], elementos):
        for d, f in e["faces"].items():
            k, v = _face_ref(e0, d, res)
            if k not in trocas:
                continue
            fam = trocas[k][1]
            if (fam, "umido_lado") not in PINTORES:
                continue
            if d in LADOS and _base(v.split("/")[-1]) not in CENAS:
                g = regioes[v]
                m = g["vis_lados"]
                nova = f"{k}{SEP}umido{n}_lado"
                texturas[nova] = mod.textura_de_desgaste(v, "umido_lado", n, fam, {"mascara": m, "retangulos": list(g["lados"])}, "m" + _hash(m))
            else:
                nova = f"{k}{SEP}umido{n}_topo"
                texturas[nova] = mod.textura_de_desgaste(v, "umido_topo", n, fam)
            f["texture"] = "#" + nova
            mudou = True
    if not mudou:
        return None
    nome = modelo.split("/")[-1] + f"{SEP}umido{n}"
    mod.escrever_modelo(nome, {"parent": res["pai"], **res["extra"], "textures": texturas, "elements": elementos})
    return mod.ns + ":block/" + nome


def _cobertos(els, i, d, uv, forma, fundo=1.0, mod=None, res=None):
    """Os texels da face d do elemento i que outro elemento cobre, a até 'fundo' px na frente dela ou cortando o plano dela (a etiqueta, a
    fita, a corda, a tampa deitada): a parte da face que se sobrepõe a ele, levada à textura pela UV da face (na orientação do jogo), com
    todo texel que ela toca (a corda de 0,4 px também cobre: a 2ª revisão). Com o mod e o res, só tapa o elemento cuja face virada para quem
    olha existe e é opaca (a grade de arame do carrinho, vazada, deixa ver os pacotes)."""
    E0, E1 = els[i]["from"], els[i]["to"]
    eixo, lado = PLANO_DA_FACE[d]
    plano = E1[eixo] if lado else E0[eixo]
    outros = [k for k in range(3) if k != eixo]
    cob = np.zeros(forma[:2], bool)
    for j, o in enumerate(els):
        if j == i:
            continue
        O0, O1 = o["from"], o["to"]
        if lado:
            perto = O1[eixo] > plano - 0.01 and O0[eixo] < plano + fundo
        else:
            perto = O0[eixo] < plano + 0.01 and O1[eixo] > plano - fundo
        if not perto:
            continue
        if mod is not None and res is not None:
            _, tv = _face_ref(o, d, res)
            if not tv or _vazado(mod.png(tv)):
                continue
        a0 = [max(E0[k], O0[k]) for k in range(3)]
        a1 = [min(E1[k], O1[k]) for k in range(3)]
        if any(a1[k] - a0[k] <= 0.01 for k in outros):
            continue
        p0, p1 = list(E0), list(E1)
        for k in outros:
            p0[k], p1[k] = a0[k], a1[k]
        cob |= _mascara_uv(_uv_parcial(uv, d, E0, E1, p0, p1), forma, toca=True)
    return cob


def _rasgado(mod, modelo, res, trocas, n):
    """O RASGADO desenhado (o papelão solto): o CORPO (o elemento de papelão maior; no empate, o mais alto) leva o RASGO na face de lado com
    área à vista, na ordem a frente, a leste, a oeste e a de trás por último (fora do que outro elemento cobre e do protegido; nenhuma, se a
    melhor tem menos de 6 texels); o DE DENTRO vai na face de cima do elemento de papelão mais alto que cobre ao menos 60% da planta do corpo (o próprio
    corpo, ou a tampa da caixa amarrada; a aba em pé e a meia tampa não cobrem). None sem o corpo."""
    chaves = {k for k, (_, fam) in trocas.items() if fam == "papelao"}
    candidatos = []
    for i, e in enumerate(res["elementos"]):
        ks = {_face_ref(e, d, res)[0] for d in e["faces"]}
        if ks & chaves:
            candidatos.append(i)
    if not candidatos:
        return None
    els = res["elementos"]
    corpo = max(candidatos, key=lambda i: (_volume(els[i]), els[i]["to"][1], -i))
    c0, c1 = els[corpo]["from"], els[corpo]["to"]
    planta = (c1[0] - c0[0]) * (c1[2] - c0[2])

    def cobre(i):
        a, b = els[i]["from"], els[i]["to"]
        sx = max(0.0, min(b[0], c1[0]) - max(a[0], c0[0]))
        sz = max(0.0, min(b[2], c1[2]) - max(a[2], c0[2]))
        return planta > 0 and sx * sz >= 0.6 * planta

    topo = max((i for i in candidatos if cobre(i) and "up" in els[i]["faces"]), key=lambda i: (els[i]["to"][1], _volume(els[i]), -i),
               default=corpo)
    elementos = json.loads(json.dumps(els))
    texturas = dict(res["texturas"])
    # o de dentro, na face de cima
    f = elementos[topo]["faces"].get("up")
    k, v = _face_ref(els[topo], "up", res)
    if f and k in chaves:
        nova = f"{k}{SEP}dentro{n}"
        uv = _uv_da_face(f, "up", els[topo])
        u0, v0, u1, v1 = _regiao(uv)
        texturas[nova] = mod.textura_de_desgaste(v, "dentro", n, "papelao", {"uv": uv}, f"{u0}-{v0}-{u1}-{v1}")
        f["texture"] = "#" + nova
    # o rasgo: as faces de lado do corpo na ordem a frente, a leste, a oeste e a de TRÁS por último (a de trás fica contra a parede: a pilha
    # de arquivo vai sempre encostada; a 2ª revisão), a 1ª com ao menos 40% da região livre (fora do que outro elemento cobre, a corda e o
    # barbante também, e do protegido); senão, a com mais texels livres
    melhor = None
    for d in ("north", "east", "west", "south"):
        f = els[corpo]["faces"].get(d)
        k, v = _face_ref(els[corpo], d, res)
        if not f or k not in chaves:
            continue
        uv = _uv_da_face(f, d, els[corpo])
        b = mod.png(v)
        regiao = _mascara_uv(uv, b.shape)
        livre = regiao & ~_cobertos(els, corpo, d, uv, b.shape, 1.0, mod, res) & ~protegidos(v, b) & (b[..., 3] > 0)
        if livre.sum() >= 6 and livre.sum() >= 0.4 * max(1, regiao.sum()):
            melhor = (int(livre.sum()), d, k, v, uv, livre)
            break
        if melhor is None or livre.sum() > melhor[0]:
            melhor = (int(livre.sum()), d, k, v, uv, livre)
    if melhor and melhor[0] >= 6:
        _, d, k, v, uv, livre = melhor
        nova = f"{k}{SEP}rasgo{n}_{d}"
        texturas[nova] = mod.textura_de_desgaste(v, "rasgo", n, "papelao", {"uv": uv, "livre": livre, "mascara": livre}, "m" + _hash(livre))
        elementos[corpo]["faces"][d]["texture"] = "#" + nova
    nome = modelo.split("/")[-1] + f"{SEP}rasgado{n}"
    mod.escrever_modelo(nome, {"parent": res["pai"], **res["extra"], "textures": texturas, "elements": elementos})
    return mod.ns + ":block/" + nome


def _uv_do_jogo(d, a, b):
    """A UV que o jogo dá à face sem UV (o BlockElement.uvsByFace do 1.20.1): a textura presa à posição."""
    x0, y0, z0 = a
    x1, y1, z1 = b
    uv = {"down": [x0, 16 - z1, x1, 16 - z0], "up": [x0, z0, x1, z1], "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0],
          "south": [x0, 16 - y1, x1, 16 - y0], "west": [z0, 16 - y1, z1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0]}[d]
    return [round(min(16.0, max(0.0, v)), 4) for v in uv]


# os eixos da face no plano: (o eixo do u, o u0 no máximo dele?, o eixo do v, o v0 no máximo dele?) pela orientação do jogo (o FaceInfo: o
# vértice 0 leva o (u0, v0), o 2 o (u1, v1))
EIXOS_DA_FACE = {"north": (0, True, 1, True), "south": (0, False, 1, True), "west": (2, False, 1, True), "east": (2, True, 1, True),
                 "up": (0, False, 2, False), "down": (0, False, 2, True)}
PLANO_DA_FACE = {"north": (2, 0), "south": (2, 1), "west": (0, 0), "east": (0, 1), "down": (1, 0), "up": (1, 1)}


def _uv_parcial(uv, d, E0, E1, p0, p1):
    """A UV do pedaço [p0, p1] da face d do elemento [E0, E1]: o mesmo pedaço da textura (a interpolação na orientação do jogo)."""
    eu, u_inv, ev, v_inv = EIXOS_DA_FACE[d]
    u0, v0, u1, v1 = uv

    def t(eixo, inv, x):
        L = E1[eixo] - E0[eixo]
        return (E1[eixo] - x) / L if inv else (x - E0[eixo]) / L

    a_u, b_u = (p1[eu], p0[eu]) if u_inv else (p0[eu], p1[eu])
    a_v, b_v = (p1[ev], p0[ev]) if v_inv else (p0[ev], p1[ev])
    return [round(u0 + t(eu, u_inv, a_u) * (u1 - u0), 4), round(v0 + t(ev, v_inv, a_v) * (v1 - v0), 4),
            round(u0 + t(eu, u_inv, b_u) * (u1 - u0), 4), round(v0 + t(ev, v_inv, b_v) * (v1 - v0), 4)]


def _menos(E0, E1, I0, I1):
    """A caixa [E0, E1] menos a [I0, I1] (contida nela): até 6 caixas disjuntas."""
    pedacos = []
    if I0[0] > E0[0]:
        pedacos.append(([E0[0], E0[1], E0[2]], [I0[0], E1[1], E1[2]]))
    if I1[0] < E1[0]:
        pedacos.append(([I1[0], E0[1], E0[2]], [E1[0], E1[1], E1[2]]))
    if I0[1] > E0[1]:
        pedacos.append(([I0[0], E0[1], E0[2]], [I1[0], I0[1], E1[2]]))
    if I1[1] < E1[1]:
        pedacos.append(([I0[0], I1[1], E0[2]], [I1[0], E1[1], E1[2]]))
    if I0[2] > E0[2]:
        pedacos.append(([I0[0], I0[1], E0[2]], [I1[0], I1[1], I0[2]]))
    if I1[2] < E1[2]:
        pedacos.append(([I0[0], I0[1], I1[2]], [I1[0], I1[1], E1[2]]))
    return [(a, b) for a, b in pedacos if all(b[i] - a[i] > 1e-6 for i in range(3))]


def _no_canto(o, r0, r1):
    """O elemento entra no canto ou pousa nele (a revisão: a peça pousada em cima tocava sem sobrepor e ficava sem apoio): mais de 0,05 px
    de sobreposição em x e em z, e em y ele não fica todo abaixo do canto nem acima dele com folga."""
    O0, O1 = o["from"], o["to"]
    if any(min(O1[k], r1[k]) - max(O0[k], r0[k]) <= 0.05 for k in (0, 2)):
        return False
    return O1[1] > r0[1] + 0.05 and O0[1] <= r1[1] + 0.01


def _sem_canto(mod, modelo, res, trocas, n):
    """O SEM CANTO desenhado (o plástico e o isopor): o canto de cima (o da frente, à esquerda no 1º desenho e à direita no 2º) sai dos
    elementos do material sem giro; cada um vira até 6 caixas contidas nele. None se nada se corta, ou se um elemento de outro material (ou
    do material, com giro) entra no canto ou pousa nele."""
    chaves = {k for k in trocas}
    mats, outros = [], []
    for i, e in enumerate(res["elementos"]):
        ks = {_face_ref(e, d, res)[0] for d in e["faces"]}
        livre = "rotation" not in e and not any("rotation" in f for f in e["faces"].values())
        (mats if ks & chaves and livre else outros).append(i)
    if not mats:
        return None
    els = res["elementos"]
    lo = [min(els[i]["from"][k] for i in mats) for k in range(3)]
    hi = [max(els[i]["to"][k] for i in mats) for k in range(3)]
    h = min(4.0, max(1.5, (hi[1] - lo[1]) * 0.45))
    # o canto da planta de todo o material; se ele não corta nada (a pilha desabada: nenhuma caixa no canto de cima à direita), o canto da
    # caixa mais alta do material (e maior)
    topo = max(mats, key=lambda i: (els[i]["to"][1], _volume(els[i]), -i))
    R0 = R1 = None
    for a, b in ((lo, hi), (els[topo]["from"], els[topo]["to"])):
        w = min(4.0, max(1.5, (b[0] - a[0]) / 3))
        dz = min(4.0, max(1.5, (b[2] - a[2]) / 3))
        r0 = [a[0] if n == 1 else b[0] - w, b[1] - h, a[2]]
        r1 = [a[0] + w if n == 1 else b[0], b[1], a[2] + dz]
        if any(_no_canto(els[i], r0, r1) for i in outros):
            continue
        if any(all(min(els[i]["to"][k], r1[k]) - max(els[i]["from"][k], r0[k]) > 0.05 for k in range(3)) for i in mats):
            R0, R1 = r0, r1
            break
    if R0 is None:
        return None
    elementos = []
    cortou = False
    for i, e in enumerate(els):
        if i not in mats:
            elementos.append(json.loads(json.dumps(e)))
            continue
        E0, E1 = e["from"], e["to"]
        I0 = [max(E0[k], R0[k]) for k in range(3)]
        I1 = [min(E1[k], R1[k]) for k in range(3)]
        if not all(I1[k] - I0[k] > 0.05 for k in range(3)):
            elementos.append(json.loads(json.dumps(e)))
            continue
        cortou = True
        # o material das faces do corte: a textura da face de cima do elemento (ou a primeira)
        mat = (e["faces"].get("up") or next(iter(e["faces"].values())))["texture"]
        for a, b in _menos(E0, E1, I0, I1):
            faces = {}
            for d in DIRECOES:
                eixo, lado = PLANO_DA_FACE[d]
                plano = b[eixo] if lado else a[eixo]
                original = E1[eixo] if lado else E0[eixo]
                if abs(plano - original) < 1e-6:
                    f = e["faces"].get(d)
                    if not f:
                        continue
                    nf = dict(f)
                    nf["uv"] = _uv_parcial(_uv_da_face(f, d, e), d, E0, E1, a, b)
                    faces[d] = nf
                else:
                    faces[d] = {"uv": _uv_do_jogo(d, a, b), "texture": mat}
            elementos.append({"from": [round(v, 4) for v in a], "to": [round(v, 4) for v in b], "faces": faces})
    if not cortou:
        return None
    nome = modelo.split("/")[-1] + f"{SEP}sem_canto{n}"
    mod.escrever_modelo(nome, {"parent": res["pai"], **res["extra"], "textures": dict(res["texturas"]), "elements": elementos})
    return mod.ns + ":block/" + nome


def lista_do_modelo(mod, modelo, permitidas, jeito):
    """A lista (o modelo e o peso) que troca o modelo de antes, ou None se ele não tem textura da tabela da caixa."""
    res = mod.resolvido(modelo)
    trocas = _troca(mod, res, permitidas)
    familia = _familia_do_modelo(trocas)
    if familia is None:
        return None
    tabela = FAMILIAS.get((familia, jeito)) or FAMILIAS[(familia, "solto")]
    regioes = _regioes(mod, res)
    # a CENA da prateleira quase vazia (a gasta: o fundo é 77 a 89% da textura e fica protegido): com menos de MINIMO_DA_CENA texels de
    # caixinha à vista, não há o que desgastar, e o modelo fica sem lista (a 2ª revisão: o desmanchando e o úmido não mudavam nada ali)
    if all(_base(ref.split("/")[-1]) in CENAS for ref, _ in trocas.values()):
        caixinhas = sum(int((regioes[ref]["vis"] & ~protegidos(ref, mod.png(ref))).sum()) for ref in {r for r, _ in trocas.values()})
        if caixinhas < MINIMO_DA_CENA:
            mod.cenas_vazias.append((modelo.split("/")[-1], caixinhas))
            return None
    lista = []
    for desgaste, como, pesos in tabela:
        for n, peso in enumerate(pesos, start=1):
            if como is None:
                lista.append((modelo, peso))
                continue
            feito = como
            if como in ("tex", "loc"):
                m = _filho_de_textura(mod, modelo, res, trocas, desgaste, n, regioes, como == "loc")
            elif como == "umido":
                m = _umido(mod, modelo, res, trocas, n, regioes)
            elif como == "rasgo":
                m = _rasgado(mod, modelo, res, trocas, n)
            else:
                m = _sem_canto(mod, modelo, res, trocas, n)
                if m is None:
                    # o canto não se corta: o rachado no lugar, com o mesmo peso (e o aviso: a lista deixa de ser a mesma das outras chaves
                    # do material, e o MisturaDoClienteTest reprova, pela classe tirada das texturas)
                    print(f"[mistura] AVISO: {modelo}: o sem canto {n} não se corta; o rachado no lugar")
                    m = _filho_de_textura(mod, modelo, res, trocas, "rachado", n, regioes, True)
                    feito = "loc"
            if m is None:
                raise SystemExit(f"[mistura] {modelo}: o desgaste {desgaste} não se desenha")
            mod.pares.append((m, modelo, feito))
            lista.append((m, peso))
    return lista


def _limpar(mod, caixas):
    """Os ÓRFÃOS: apaga os modelos de desgaste dos modelos de antes das caixas que não saíram desta rodada, e as texturas de desgaste que
    nenhum modelo de desgaste do mod cita (o "__" não aparece em nenhum outro nome). Devolve (os modelos, as texturas) apagados."""
    pasta_m = os.path.join(mod.assets, "models", "block")
    pasta_t = os.path.join(mod.assets, "textures", "block")
    bases = set()
    for bloco in caixas:
        with open(os.path.join(mod.assets, "blockstates", bloco + ".json"), encoding="utf-8") as f:
            for v in json.load(f)["variants"].values():
                bases.add((v[0] if isinstance(v, list) else v)["model"].split("/")[-1])
    escritos = set(mod.escritos)
    apagados_m = 0
    for arq in os.listdir(pasta_m):
        if SEP in arq and arq.endswith(".json") and arq.split(SEP)[0] in bases and arq[:-5] not in escritos:
            os.remove(os.path.join(pasta_m, arq))
            apagados_m += 1
    usadas = set()
    for arq in os.listdir(pasta_m):
        if SEP in arq and arq.endswith(".json"):
            with open(os.path.join(pasta_m, arq), encoding="utf-8") as f:
                for t in json.load(f).get("textures", {}).values():
                    if SEP in t:
                        usadas.add(t.split("/")[-1])
    apagados_t = 0
    for arq in os.listdir(pasta_t):
        if SEP in arq and arq.endswith(".png") and arq[:-4] not in usadas:
            os.remove(os.path.join(pasta_t, arq))
            apagados_t += 1
    return apagados_m, apagados_t


def misturar(ns, assets, caixas):
    """Troca, em cada chave dos blockstates das 'caixas' ({bloco: (as texturas da tabela que trocam, o jeito "solto" ou "dentro")}), o
    modelo pela lista com o peso, e apaga os órfãos. Devolve a contagem (os blocos, as chaves com lista, os modelos e as texturas escritos)."""
    mod = Mod(ns, assets)
    if SEM_MISTURA:
        am, at = _limpar(mod, caixas)
        print(f"[mistura] --sem-mistura-das-caixas: {ns}, as {len(caixas)} caixas sem lista; apagados {am} modelos e {at} texturas de desgaste")
        return {}
    feitos = {}
    chaves = 0
    for bloco, (permitidas, jeito) in caixas.items():
        caminho = os.path.join(mod.assets, "blockstates", bloco + ".json")
        with open(caminho, encoding="utf-8") as f:
            bs = json.load(f)
        variantes = bs["variants"]
        for k, v in variantes.items():
            if isinstance(v, list):
                continue
            modelo = v["model"]
            if modelo not in feitos:
                feitos[modelo] = lista_do_modelo(mod, modelo, set(permitidas), jeito)
            lista = feitos[modelo]
            if lista is None:
                continue
            extra = {a: b for a, b in v.items() if a != "model"}
            variantes[k] = [{"model": m, **extra, **({"weight": p} if p != 1 else {})} for m, p in lista]
            chaves += 1
        with open(caminho, "w", encoding="utf-8", newline="\n") as f:
            json.dump(bs, f, indent=2, ensure_ascii=False)
            f.write("\n")
    am, at = _limpar(mod, caixas)
    erros = conferir(mod)
    print(f"[mistura] {ns}: {len(caixas)} caixas, {chaves} chaves com lista, {len(set(mod.escritos))} modelos e "
          f"{len(mod.texturas_feitas)} texturas de desgaste (apagados {am} modelos e {at} texturas órfãos); conferência: "
          f"{'ok' if not erros else erros[:10]}"
          + (f"; a cena com menos de {N_A_VISTA} texels à vista: {len(mod.poucos)} ({mod.poucos[:4]})" if mod.poucos else "")
          + (f"; as cenas quase vazias, sem lista: {len(mod.cenas_vazias)} ({mod.cenas_vazias[:6]})" if mod.cenas_vazias else ""))
    if erros:
        raise SystemExit(1)
    return {"caixas": len(caixas), "chaves": chaves, "modelos": len(set(mod.escritos)), "texturas": len(mod.texturas_feitas)}


def _texels_a_vista(mod, modelo, base):
    """Os texels que o desgaste muda À VISTA e que se LEEM: nas faces que se veem (sem a de baixo e sem o que outra peça cobre, o centro do
    texel dentro da UV) cuja textura mudou (o mesmo elemento e a mesma face no de antes), os texels em que a textura de desgaste difere da de
    antes em ao menos 24 níveis num canal (a 2ª revisão: a prova contava a face de baixo, o meio texel e a mudança de 1 nível)."""
    rm, rb = mod.resolvido(modelo), mod.resolvido(base)
    regioes = {}
    els = rb["elementos"]
    for i, (em, eb) in enumerate(zip(rm["elementos"], els)):
        for d, f in em["faces"].items():
            _, tm = _face_ref(em, d, rm)
            _, tb = _face_ref(eb, d, rb)
            if tm and tb and tm != tb:
                forma = mod.png(tb).shape
                m = _mascara_da_face(els, i, d, _uv_da_face(f, d, em), forma, mod, rb)
                regioes[(tm, tb)] = regioes.get((tm, tb), np.zeros(forma[:2], bool)) | m
    total = 0
    for (tm, tb), m in regioes.items():
        a, b = mod.png(tm), mod.png(tb)
        total += int((np.abs(a - b).max(-1)[m] >= 24).sum())
    return total


def conferir(mod):
    """Os modelos escritos: o pai existe, as texturas citadas existem (o PNG), a face cita uma textura do próprio modelo (o que tem
    elementos) e a UV fica em 0..16. As texturas de desgaste: o alfa e o protegido iguais aos da base. Cada desgaste muda ao menos N_A_VISTA
    texels à vista (o sem canto, a forma)."""
    erros = []
    for nome in sorted(set(mod.escritos)):
        d = mod.modelo(mod.ns + ":block/" + nome)
        pai = d.get("parent", "")
        if pai.split(":")[0] in ASSETS_DO_NS and not os.path.exists(mod.caminho_do_modelo(pai)):
            erros.append(f"{nome}: o pai {pai} não existe")
        for t in d.get("textures", {}).values():
            if ":" in t and t.split(":")[0] in ASSETS_DO_NS and not os.path.exists(mod.textura_png(t)):
                erros.append(f"{nome}: a textura {t} não existe")
        for e in d.get("elements", []):
            for f in e["faces"].values():
                if any(v < 0 or v > 16 for v in f.get("uv", [0, 0, 16, 16])):
                    erros.append(f"{nome}: a UV {f['uv']} fora de 0..16")
                if f["texture"][1:] not in d["textures"]:
                    erros.append(f"{nome}: a face cita {f['texture']} sem textura")
    for novo, (ref, desgaste, n) in mod.texturas_feitas.items():
        a, b = mod.png(novo), mod.png(ref)
        if (a[..., 3] != b[..., 3]).any():
            erros.append(f"{novo}: o alfa mudou")
        prot = protegidos(ref, b)
        nome = _base(ref.split("/")[-1])
        if nome in CENAS:
            # contra o FUNDO DO GERADOR (com a poeira) e a tábua, não contra o corte pela cor (a 2ª revisão: a prova era circular)
            fundo = _fundo_do_gerador(ref)
            if fundo is None:
                erros.append(f"{ref}: o gerador não refez a textura de cena (sem o fundo dele, a prova não vale)")
            else:
                prot = fundo.copy()
                for y in CENAS[nome]:
                    prot[y, :] = True
        if prot.any() and (np.abs(a - b).max(-1)[prot] > 0).any():
            erros.append(f"{novo}: mudou o protegido (o fundo da prateleira e a poeira dele, a tábua, a etiqueta ou a alça)")
        if desgaste == "umido_lado":
            # o piso do úmido (a 2ª revisão: o mesmo retângulo pintado várias vezes deixava o pé quase preto): a mediana da luminância/base
            # dos texels molhados >= 0,55
            lb = b[..., :3] @ np.array([0.299, 0.587, 0.114])
            la = a[..., :3] @ np.array([0.299, 0.587, 0.114])
            molhado = (np.abs(a - b).max(-1) > 0) & (lb > 0)
            if molhado.any() and float(np.median(la[molhado] / lb[molhado])) < 0.55:
                erros.append(f"{novo}: o úmido escuro demais (a mediana da luminância/base {float(np.median(la[molhado] / lb[molhado])):.2f} < 0,55)")
    for modelo, base, como in mod.pares:
        if como == "canto":
            if len(mod.resolvido(modelo)["elementos"]) == len(mod.resolvido(base)["elementos"]):
                erros.append(f"{modelo}: o sem canto não cortou nada")
            continue
        n = _texels_a_vista(mod, modelo, base)
        # a cena da prateleira quase vazia (o gasto: o fundo é 77 a 89% da textura e fica protegido): o desmanchando e o úmido só pegam as
        # poucas caixinhas que sobraram; o mínimo ali é 1 texel que se lê, e o número vai no relatório (o doc 14: nessas chaves, a mistura é
        # quase só o desbotado)
        cena = any(_base(t.split("/")[-1]) in CENAS for t in mod.resolvido(base)["texturas"].values() if ":" in t)
        minimo = 1 if cena and como in ("loc", "umido") else N_A_VISTA
        if n < minimo:
            erros.append(f"{modelo}: o desgaste muda só {n} texels à vista que se leem (o mínimo é {minimo})")
        elif n < N_A_VISTA:
            mod.poucos.append((modelo.split("/")[-1], n))
    return erros


def previa(saida=None):
    """A prévia ampliada (8x): para cada textura de base da tabela que existe, a de base e as de desgaste (os dois desenhos) lado a lado,
    pintadas na textura toda (as marcas locais sem máscara); o úmido do lado e o rasgado na região da caixa de papelão (a frente 3..13 x 8..16)
    e o de dentro e o úmido da tampa no topo (3..13 x 3..13)."""
    linhas = []
    for ns in ASSETS_DO_NS:
        mod = Mod(ns)
        pasta = os.path.join(mod.assets, "textures", "block")
        for base, fam in TEXTURAS.items():
            if not os.path.exists(os.path.join(pasta, base + ".png")):
                continue
            ref = f"{ns}:block/{base}"
            b = mod.png(ref)
            prot = protegidos(ref, b)
            linha = [b]
            for (f, desgaste), pintor in PINTORES.items():
                if f != fam or desgaste in ("rasgo", "dentro"):
                    continue
                for n in (1, 2):
                    info = {"protegido": prot, "retangulos": [(3, 8, 13, 16)], "mascara": None}
                    a = pintor(np.array(b), _rng(f"{base}{SEP}{desgaste}{n}"), info)
                    a[..., 3] = b[..., 3]
                    a[prot] = b[prot]
                    linha.append(a)
            if fam == "papelao":
                for n in (1, 2):
                    livre = _mascara([(3, 8, 13, 16)], b.shape) & ~prot
                    a = p_rasgo(np.array(b), _rng(f"{base}{SEP}rasgo{n}"), {"livre": livre})
                    a[prot] = b[prot]
                    linha.append(a)
                    linha.append(p_dentro(np.array(b), _rng(f"{base}{SEP}dentro{n}"), {"uv": [3, 3, 13, 13]}))
            linhas.append(linha)
    if not linhas:
        return None
    E, M = 8, 4
    largura = max(len(l) for l in linhas)
    img = Image.new("RGBA", (largura * (16 * E + M) + M, len(linhas) * (16 * E + M) + M), (70, 70, 70, 255))
    for j, linha in enumerate(linhas):
        for i, arr in enumerate(linha):
            arr = np.clip(arr, 0, 255).astype(np.uint8)
            im = Image.fromarray(arr, "RGBA").resize((arr.shape[1] * E, arr.shape[0] * E), Image.NEAREST)
            img.paste(im, (M + i * (16 * E + M), M + j * (16 * E + M)), im)
    saida = saida or os.path.join(os.environ.get("TEMP", "."), "previa_mistura_das_caixas.png")
    img.save(saida)
    return saida


if __name__ == "__main__":
    if "--previa" in sys.argv:
        print(previa(next((a for a in sys.argv[1:] if a.endswith(".png")), None)))
