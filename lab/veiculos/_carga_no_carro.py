# -*- coding: utf-8 -*-
"""AJUDA da CARGA PRESA NOS VEÍCULOS (a atualização de variação, a frente 1V, 17/10/2026; o pedido do dono de 16/10/2026, item 6: "a
bagagem presa no teto", "a bicicleta atrelada na traseira ou em cima", "a picape com moto na caçamba"; o plano da variação, §5.2 E). O "_"
do nome: o gerador não lê este arquivo como um veículo (lab/gera_carros.py, tipos_de_lab_veiculos).

O que está PRESO ao veículo é ACESSÓRIO do modelo dele (os grupos extra_*, um bit cada; a chance 0 na ficha: quem liga é o decorador
mods/carros Variacoes, pela semente do carro). Os nomes vêm DEPOIS dos de hoje de cada tipo (o bit é a ordem alfabética: os de antes não
andam): o teto_bagageiro (os trilhos e as travessas de aço preto), as malas (teto_malas_a na metade da frente, teto_malas_b na de trás) e a
lona (teto_lona, o volume amarrado na metade da frente), com as CINTAS de elástico numa cor viva e os ganchos; a bicicleta no suporte do
teto (teto_bicicleta e teto_bicicleta_b, as duas cores); na picape, a moto de pé na caçamba (cacamba_moto, com as cintas: cacamba_cintas)
ou tombada (cacamba_moto_tombada). Cada cor de carga é FIXA (o material "cor:", na camada dos detalhes: o jogo não tinge; a pintura 2
faria todo carro do tipo desenhar uma passada a mais).

UM DESENHO POR OBJETO REAL: a bicicleta e a moto embutidas são os MESMOS modelos dos tipos BICICLETA e MOTO (lab/veiculos/bicicleta.py e
moto.py), copiados com o deslocamento (embutir): os grupos ganham um prefixo, a pintura deles vira a cor fixa, e os acessórios deles, os
aros e as portas ficam de fora. Encostado a 0,3 px ou com a face escondida "nada" (o TrensTest procura as faces pintadas no mesmo plano:
[[duas-faces-no-mesmo-plano-piscam]]). Sem palavra, sem letra, sem logotipo. Proposta do agente; a palavra final é a foto no jogo.
"""
import copy
import math
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
_LAB = os.path.dirname(_AQUI)
for _p in (_AQUI, _LAB):
    if _p not in sys.path:
        sys.path.insert(0, _p)

FOLGA = 0.3
ACO = "aco_escuro"
# as cores fixas das malas (o preto, o vinho, o marinho, o cinza, o verde: as de mala de verdade) e das cintas (vivas)
MALAS = ("tecido:2E2F31", "tecido:7A2A2C", "tecido:2E4262", "tecido:6B6E72", "tecido:3C5646")
CINTA_A = "tecido:C8642C"
CINTA_B = "tecido:C8A23A"
LONA = "lona"
# a bicicleta do teto: o vermelho e o azul (as duas variantes); a moto da caçamba: o vermelho de pé, o preto tombada
BICICLETA = ("cor:A23A2E", "cor:34548C")
MOTO = ("cor:A23A2E", "cor:2E2F31")


def _cubo(m, nome, de, ate, material, faces=None, grupo="carro"):
    m.cubo(nome, de, ate, material, faces, grupo, None)
    return m.cubos[-1]


# ======================================================================================================== o teto


def bagageiro(m, meio, y, z0, z1):
    """O BAGAGEIRO (extra_teto_bagageiro): os dois trilhos ao comprido em cima do teto (y: o topo dele), os quatro pés e três travessas
    em cima dos trilhos (1 px acima). Devolve o y onde a carga apoia (o topo das travessas)."""
    g = "extra_teto_bagageiro"
    m.grupo(g, (0, 0, 0))
    xt = meio - 4
    for lado, x in (("e", -xt - 1), ("d", xt)):
        _cubo(m, f"bagageiro_trilho_{lado}", (x, y, z0), (x + 1, y + 1, z1), ACO, {"b": "nada"}, g)
    passo = (z1 - z0 - 1) / 2
    for k in range(3):
        z = round(z0 + k * passo)
        _cubo(m, f"bagageiro_travessa_{k}", (-xt - 1, y + 1, z), (xt + 1, y + 2, z + 1), ACO, {"b": "nada"}, g)
    return y + 2


def _mala(m, nome, x0, y, z0, w, h, d, cor, grupo, cinta=None, alca=True, onde=0.3):
    """Uma MALA deitada (a caixa na cor fixa, a alça de cima de aço preto) e, se pedida, a CINTA de elástico que passa por cima dela (0,3
    px para fora: nunca no plano dela), na fração 'onde' do comprimento (as malas lado a lado com as cintas em lugares diferentes: os planos
    delas nunca coincidem)."""
    _cubo(m, f"{nome}", (x0, y, z0), (x0 + w, y + h, z0 + d), cor, {"b": "nada"}, grupo)
    if alca:
        zc = z0 + d / 2
        _cubo(m, f"{nome}_alca", (x0 + w / 2 - 1.5, y + h, zc - 0.5), (x0 + w / 2 + 1.5, y + h + 0.5, zc + 0.5), ACO, {"b": "nada"}, grupo)
    if cinta:
        zc = round(z0 + d * onde)
        _cubo(m, f"{nome}_cinta", (x0 - FOLGA, y, zc), (x0 + w + FOLGA, y + h + FOLGA, zc + 1), cinta, {"b": "nada"}, grupo)


def malas_a(m, meio, y, z0, z1):
    """As MALAS DA FRENTE (extra_teto_malas_a): a mala grande preta deitada e a vinho ao lado (1 px entre elas), na metade da frente do
    bagageiro, com a cinta laranja."""
    g = "extra_teto_malas_a"
    m.grupo(g, (0, 0, 0))
    zm = (z0 + z1) / 2
    d = min(12.0, zm - z0 - 1)
    _mala(m, "mala_a0", -meio + 4, y, z0 + 1, meio - 5, 4, d, MALAS[0], g, CINTA_A, onde=0.3)
    _mala(m, "mala_a1", 0, y, z0 + 2, meio - 4, 5, d - 2, MALAS[1], g, CINTA_A, onde=0.62)


def malas_b(m, meio, y, z0, z1):
    """As MALAS DE TRÁS (extra_teto_malas_b): a marinho deitada e a sacola cinza (1,5 px entre elas), na metade de trás, com a cinta amarela."""
    g = "extra_teto_malas_b"
    m.grupo(g, (0, 0, 0))
    zm = (z0 + z1) / 2
    d = min(11.0, z1 - zm - 1)
    _mala(m, "mala_b0", -meio + 5, y, zm + 1, meio - 6, 4, d, MALAS[2], g, CINTA_B, onde=0.3)
    _mala(m, "mala_b1", 0.5, y, zm + 1.5, meio - 5.5, 3, d - 1, MALAS[3], g, CINTA_B, alca=False, onde=0.66)


def lona(m, meio, y, z0, z1):
    """A LONA (extra_teto_lona): o volume coberto pela lona amarrada, na metade da frente, com as duas cintas laranja e a ponta da lona
    caída de um lado."""
    g = "extra_teto_lona"
    m.grupo(g, (0, 0, 0))
    zm = (z0 + z1) / 2
    d = min(13.0, zm - z0)
    w = 2 * meio - 9
    x0 = -w / 2
    _cubo(m, "lona", (x0, y, z0 + 0.5), (x0 + w, y + 6, z0 + 0.5 + d), LONA, {"b": "nada"}, g)
    _cubo(m, "lona_alto", (x0 + 2, y + 6, z0 + 2), (x0 + w - 3, y + 7, z0 + d - 1.5), LONA, {"b": "nada"}, g)
    _cubo(m, "lona_ponta", (x0 - FOLGA, y - 2, z0 + 3), (x0, y + 5, z0 + 8), LONA, {"l": "nada"}, g)
    for k, f in enumerate((0.3, 0.72)):
        zc = round(z0 + 0.5 + d * f)
        _cubo(m, f"lona_cinta_{k}", (x0 - FOLGA * 2, y, zc), (x0 + w + FOLGA, y + 6 + FOLGA, zc + 1), CINTA_A, {"b": "nada"}, g)


# ===================================================================================================== embutir


def girado(m, c):
    """O cubo é girado (ele ou um grupo de cima dele tem rotação)? A mesma regra do CarrosTest (os girados ficam fora das medidas)."""
    if "rot" in c:
        return True
    gr = c["grupo"]
    while gr and gr != "carro":
        if gr in m.rotacoes:
            return True
        gr = m.pais.get(gr, "carro")
    return False


def embutir(m, outro, prefixo, grupo, desloc, pintura, fora=("aros",), grupos_fora=()):
    """Copia os cubos do modelo 'outro' para dentro do grupo 'grupo' de 'm', deslocados de 'desloc' (x, y, z, px): os grupos dele ganham
    o 'prefixo' (filhos de 'grupo', com o pivô deslocado e a rotação de antes), a "pintura" dele vira a cor fixa 'pintura' e a "pintura2"
    também; os grupos de 'fora' (os aros: a roda sem o pneu), os acessórios dele (extra_*) e os 'grupos_fora' ficam de fora; os grupos
    especiais dele (as rodas, as portas) viram grupos comuns (o jogo só olha os de m). Devolve os cubos copiados."""
    dx, dy, dz = desloc

    def nome_do_grupo(gr):
        return grupo if gr == "carro" else prefixo + gr

    def fora_do_corte(gr):
        while gr and gr != "carro":
            if gr in fora or gr.startswith("extra_") or gr in grupos_fora:
                return True
            gr = outro.pais.get(gr, "carro")
        return False

    for gr, pivo in outro.grupos.items():
        if gr == "carro" or fora_do_corte(gr):
            continue
        pai = outro.pais.get(gr, "carro")
        m.grupo(nome_do_grupo(gr), (pivo[0] + dx, pivo[1] + dy, pivo[2] + dz), pai=nome_do_grupo(pai), rotacao=outro.rotacoes.get(gr))
    copiados = []
    for c in outro.cubos:
        if fora_do_corte(c["grupo"]):
            continue
        n = copy.deepcopy(c)
        n["nome"] = prefixo + c["nome"]
        n["grupo"] = nome_do_grupo(c["grupo"])
        n["de"] = [c["de"][0] + dx, c["de"][1] + dy, c["de"][2] + dz]
        n["ate"] = [c["ate"][0] + dx, c["ate"][1] + dy, c["ate"][2] + dz]
        if "pivo" in n:
            n["pivo"] = [n["pivo"][0] + dx, n["pivo"][1] + dy, n["pivo"][2] + dz]
        n["zona"] = None
        n["faces"] = {f: (pintura if mat.split("+")[0] in ("pintura", "pintura2") else mat) for f, mat in c["faces"].items()}
        n.pop("fonte", None)
        m.cubos.append(n)
        copiados.append(n)
    return copiados


def alto_sem_giro(m, cubos):
    """O alto (px) dos cubos que não são girados (a regra do CarrosTest para a altura: o perfil do acessório não passa dela)."""
    return max(c["ate"][1] for c in cubos if not girado(m, c))


def bicicleta_no_teto(m, meio, y, z0, z1, variante):
    """A BICICLETA NO SUPORTE DO TETO (extra_teto_bicicleta, ou _b na outra cor): o trilho da roda e o braço do suporte, de aço preto, e
    a bicicleta de pé ao comprido, de um lado do teto (como os suportes de verdade), a mesma do tipo BICICLETA. Devolve o trecho do perfil
    {de, até, alto}."""
    import bicicleta
    g = "extra_teto_bicicleta" + ("_b" if variante else "")
    m.grupo(g, (0, 0, 0))
    zc = round((z0 + z1) / 2)
    xb = round(meio - 7.5) + 0.5
    # o trilho da roda (debaixo das duas rodas) e o braço que segura o quadro, do lado de dentro
    _cubo(m, f"suporte_trilho{g[-2:]}", (xb - 1, y, zc - 14), (xb + 1, y + 1, zc + 14), ACO, {"b": "nada"}, g)
    _cubo(m, f"suporte_braco{g[-2:]}", (xb - 3.5, y, zc - 1), (xb - 2.5, y + 9, zc), ACO, {"b": "nada"}, g)
    copiados = embutir(m, bicicleta.modelo(), f"tb{'b' if variante else ''}_", g, (xb, y + 1, zc), BICICLETA[1 if variante else 0])
    alto = alto_sem_giro(m, copiados)
    return [zc - 14, zc + 14, int(round(alto))]


# ==================================================================================================== a caçamba


def moto_na_cacamba(m, y, z, tombada):
    """A MOTO NA CAÇAMBA DA PICAPE (o piso dela em y; o meio da moto em z): de pé (extra_cacamba_moto), a mesma do tipo MOTO, a roda de
    trás em cima da tampa baixada (a moto de 30 px não cabe nos 27 da caçamba: a tampa fica aberta, Variacoes); ou TOMBADA
    (extra_cacamba_moto_tombada: deitada de lado no piso, as rodas para a direita, a cintura de 12 px na altura). As cintas da de pé
    (extra_cacamba_cintas), do guidão aos cantos da frente da caçamba. Devolve o trecho do perfil {de, até, alto}."""
    import moto
    if not tombada:
        g = "extra_cacamba_moto"
        m.grupo(g, (0, 0, 0))
        copiados = embutir(m, moto.modelo(), "cm_", g, (0, y, z), MOTO[0], grupos_fora=("descanso",))
        # a face de baixo do que pisa no piso (os pneus) fica escondida: "nada" (a roda de trás passa da caçamba e ficaria no plano da tampa)
        for c in copiados:
            if abs(c["de"][1] - y) < 1e-6 and not girado(m, c):
                c["faces"]["b"] = "nada"
        return [math.floor(z - 15), math.ceil(z + 15), int(round(alto_sem_giro(m, copiados)))]
    g = "extra_cacamba_moto_tombada"
    # o giro de 90 graus em Z em volta de (0, y + 6): a largura da moto (de -6 a 6) vai para a altura (y a y + 12); o deslocamento de
    # 10 px para cima põe o pé dela (as rodas) a 9 px do meio, para a direita, e o guidão a 9 para a esquerda
    m.grupo(g, (0, y + 6, 0), rotacao=(0, 0, 90))
    embutir(m, moto.modelo(), "ct_", g, (0, y + 6 - 9, z), MOTO[1], grupos_fora=("descanso",))
    return [math.floor(z - 15), math.ceil(z + 15), y + 12]


def cintas_da_moto(m, y, z):
    """As CINTAS da moto de pé (extra_cacamba_cintas): das pontas do guidão (a 15,5 px do piso, 6 px do meio, na altura z - 4 da moto) ao
    alto das paredes da caçamba (y + 5, a 14 px do meio), duas, inclinadas (cada uma num grupo girado em Z em volta do pé dela, na parede)."""
    import math
    g = "extra_cacamba_cintas"
    m.grupo(g, (0, 0, 0))
    zc = z - 4
    dx, dy = 14 - 6.25, (y + 15.5) - (y + 5)
    comprimento = round(math.hypot(dx, dy) * 2) / 2
    ang = round(math.degrees(math.atan2(dx, dy)), 2)
    for lado, s in (("e", -1), ("d", 1)):
        gr = f"cinta_moto_{lado}"
        xp = s * 14
        m.grupo(gr, (xp, y + 5, zc), pai=g, rotacao=(0, 0, s * ang))
        _cubo(m, f"cinta_moto_{lado}", (xp - 0.25, y + 5, zc - 0.5), (xp + 0.25, y + 5 + comprimento, zc + 0.5), CINTA_A, None, gr)

def rolo_de_cabo(m, y, z):
    """O ROLO DE CABO NA CAÇAMBA DA PICAPE (a 2ª parte da 4C, 10/11/2026; o corte da 3C, o marco `picape_do_saque` da 3O: a picape dos
    ladrões do cobre, extra_cacamba_rolo): três voltas de cabo deitadas no piso (y), o meio em z, em octógono (o canto de 2 x 2 de fora
    vazio: de cima, a volta redonda do rolo; ⛑ 10/11/2026, a 1ª foto: as duas voltas quadradas liam como uma moldura): as duas de baixo, o
    cabo encapado preto; a de cima, o cobre já descascado; a ponta cortada pendurada por cima da parede da esquerda. A face de baixo de cada
    volta é "nada" (o piso e a volta de baixo a escondem: nada no mesmo plano); os lados de uma volta se tocam só na quina."""
    g = "extra_cacamba_rolo"
    m.grupo(g, (0, 0, 0))
    for nivel, (r, mat) in enumerate(((7, "cor:2A2826"), (6.5, "cor:3A3430"), (6, "cor:B8733A"))):
        y0 = y + 1.5 * nivel
        y1 = y0 + 1.5
        a = r - 2
        m.cubo(f"rolo_frente_{nivel}", (-a, y0, z - r), (a, y1, z - r + 2), mat, faces={"b": "nada"}, grupo=g)
        m.cubo(f"rolo_tras_{nivel}", (-a, y0, z + r - 2), (a, y1, z + r), mat, faces={"b": "nada"}, grupo=g)
        m.cubo(f"rolo_esq_{nivel}", (-r, y0, z - a), (-r + 2, y1, z + a), mat, faces={"b": "nada"}, grupo=g)
        m.cubo(f"rolo_dir_{nivel}", (r - 2, y0, z - a), (r, y1, z + a), mat, faces={"b": "nada"}, grupo=g)
    # a ponta cortada: sai da volta de cima e passa por cima da parede da esquerda (o alto da parede em y + 5), meio px por fora
    m.cubo("rolo_ponta", (-13, y + 4.5, z - 1), (-5, y + 5.5, z), "cor:B8733A", faces={"b": "nada"}, grupo=g)
    m.cubo("rolo_ponta_fora", (-15.5, y + 1, z - 1), (-15, y + 5.5, z), "cor:B8733A", grupo=g)

