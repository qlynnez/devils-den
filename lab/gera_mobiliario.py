# -*- coding: utf-8 -*-
"""GERA os JSON do mobiliario das ruas (o ajuste do M4a, pedido do dono de 06/10/2026): os blockstates,
os modelos de bloco e de item e as tabelas de loot dos blocos novos do mod Ruinas (a faixa de pedestre,
o semaforo, o poste torto e o caido, as placas, a cobertura e o banco do ponto de onibus; e o bicicletario
das vilas, pedido do dono de 07/10/2026; e as juntas do poste e a luminaria presa, o pedido do dono de
07/10/2026 antes do M4A2: "O bloco de poste horizontal nao se liga ao vertical, assim como o bloco do
semaforo nao se conecta ao poste horizontal"; e a luminaria caida no chao, das juntas em toda parte). As texturas
saem de lab/gera_texturas.py; quem poe os blocos no mundo e' o Mobiliario (mods/ruinas).

*** AS CONVENCOES ***
- Os modelos sao desenhados virados para o NORTE (a frente, a face que se le, olha para -Z); o
  blockstate gira o resto com "y": east 90, south 180, west 270 (sentido do relogio, visto de cima).
- Torto = rotacao de elemento no JSON: so' -45/-22.5/0/22.5/45, um eixo por elemento; todos os
  elementos de um modelo torto giram juntos em volta da mesma origem (o pe', o gancho).
- Coordenadas de -16 a 32 (o jogo recusa fora disso): um modelo pode passar 1 bloco para cada lado.
- Variantes de textura (desgaste, furada, lente quebrada) sao modelos-filho ("parent" + "textures") e o
  blockstate sorteia pela posicao ([{model, weight}, ...]): o mesmo bloco nao fica igual ao vizinho.
- A conferencia do fim (conferir) reprova o estado que nao casa com exatamente uma chave do
  blockstate, o modelo citado que nao existe, a coordenada fora de -16..32 e o angulo recusado.

    python lab/gera_mobiliario.py
"""
import itertools
import json
import os

RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DESTINO = os.path.join(RAIZ, "mods", "ruinas", "src", "main", "resources")
ASSETS = os.path.join(DESTINO, "assets", "devilsden_ruinas")
LOOT = os.path.join(DESTINO, "data", "devilsden_ruinas", "loot_tables", "blocks")
NS = "devilsden_ruinas:"
GIRO = {"north": 0, "east": 90, "south": 180, "west": 270}
ESCRITOS = {"blockstates": [], "block": [], "item": [], "loot": []}


def escrever(pasta, nome, obj, tipo):
    os.makedirs(pasta, exist_ok=True)
    with open(os.path.join(pasta, nome + ".json"), "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, indent=2, ensure_ascii=False)
        f.write("\n")
    ESCRITOS[tipo].append(nome)


def modelo(nome, obj):
    escrever(os.path.join(ASSETS, "models", "block"), nome, obj, "block")


def estados(nome, obj):
    escrever(os.path.join(ASSETS, "blockstates"), nome, obj, "blockstates")


def item(nome, obj):
    escrever(os.path.join(ASSETS, "models", "item"), nome, obj, "item")


def loot(nome, entradas):
    escrever(LOOT, nome, {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": entradas,
                                                                  "conditions": [{"condition": "minecraft:survives_explosion"}]}]}, "loot")


def tex(nome):
    return NS + "block/" + nome


def face(uv, textura, rotacao=None):
    f = {"uv": uv, "texture": textura}
    if rotacao:
        f["rotation"] = rotacao
    return f


def caixa(de, ate, faces, giro=None):
    e = {"from": de, "to": ate, "faces": faces}
    if giro:
        e["rotation"] = {"origin": giro[0], "axis": giro[1], "angle": giro[2]}
    return e


def todas(uv_lado, uv_ponta, textura, sem=()):
    faces = {d: face(uv_lado, textura) for d in ("north", "south", "east", "west")}
    faces.update({d: face(uv_ponta, textura) for d in ("up", "down")})
    for d in sem:
        faces.pop(d, None)
    return faces


def girar(elementos, origem, eixo, angulo):
    return [dict(e, rotation={"origin": origem, "axis": eixo, "angle": angulo}) for e in elementos]


def filho(pai, **texturas):
    return {"parent": NS + "block/" + pai, "textures": {k: tex(v) for k, v in texturas.items()}}


def var(m, y=0, peso=None):
    v = {"model": NS + "block/" + m}
    if y:
        v["y"] = y
    if peso:
        v["weight"] = peso
    return v


def chave(**props):
    return ",".join(f"{k}={v}" for k, v in sorted(props.items()))


# ============================================================================ a faixa de pedestre
PISOS = {"asfalto": ("asfalto", "laje_de_asfalto"), "rachado": ("asfalto_rachado", "laje_de_asfalto_rachado"),
         "arenoso": ("asfalto_arenoso", "laje_de_asfalto_arenoso"), "empoeirado": ("asfalto_empoeirado", "laje_de_asfalto_empoeirado")}
PESO_DO_DESGASTE = {1: 3, 2: 2, 3: 1}


def faixa_de_pedestre():
    variantes = {}
    for piso, (base, _) in PISOS.items():
        for d in (1, 2, 3):
            t = {"top": tex(f"faixa_de_pedestre_{piso}_{d}"), "bottom": tex(base), "side": tex(base)}
            modelo(f"faixa_de_pedestre_{piso}_{d}", {"parent": "minecraft:block/cube_bottom_top", "textures": t})
            modelo(f"faixa_de_pedestre_{piso}_{d}_laje", {"parent": "minecraft:block/slab", "textures": t})
        for laje, eixo in itertools.product(("false", "true"), ("x", "z")):
            giros = (90, 270) if eixo == "x" else (0, 180)
            fim = "_laje" if laje == "true" else ""
            variantes[chave(axis=eixo, laje=laje, piso=piso)] = [var(f"faixa_de_pedestre_{piso}_{d}{fim}", y, PESO_DO_DESGASTE[d])
                                                                 for d in (1, 2, 3) for y in giros]
    estados("faixa_de_pedestre", {"variants": variantes})
    item("faixa_de_pedestre", {"parent": NS + "block/faixa_de_pedestre_asfalto_1"})
    # quebrou a faixa: volta o asfalto (ou a laje) do piso; a tinta nao se aproveita
    filhos = []
    for piso, (base, laje) in PISOS.items():
        for e_laje, nome in (("true", laje), ("false", base)):
            filhos.append({"type": "minecraft:item", "name": NS + nome, "conditions": [{
                "condition": "minecraft:block_state_property", "block": NS + "faixa_de_pedestre",
                "properties": {"piso": piso, "laje": e_laje}}]})
    loot("faixa_de_pedestre", [{"type": "minecraft:alternatives", "children": filhos}])


# ===================================================================================== o semaforo
def _corpo_do_semaforo():
    return caixa([5, 0, 6], [11, 16, 10], {
        "north": face([5, 0, 11, 16], "#frente"), "south": face([5, 0, 11, 16], "#caixa"),
        "east": face([6, 0, 10, 16], "#caixa"), "west": face([6, 0, 10, 16], "#caixa"),
        "up": face([5, 6, 11, 10], "#caixa"), "down": face([5, 6, 11, 10], "#caixa")})


def _pala(y):
    """A pala (o bone' da lente): uma chapa de 6x1, 3 para fora, logo acima da lente."""
    return caixa([5, y, 3], [11, y + 1, 6], {
        "north": face([5, 0, 11, 1], "#caixa"), "east": face([3, 0, 6, 1], "#caixa"), "west": face([3, 0, 6, 1], "#caixa"),
        "up": face([5, 3, 11, 6], "#caixa"), "down": face([5, 3, 11, 6], "#caixa")})


GANCHO = caixa([7, 16, 7], [9, 22, 9], todas([7, 0, 9, 6], [7, 7, 9, 9], "#caixa", sem=("up", "down")))
ANTEPARO = caixa([3, 0, 10], [13, 16, 11], {
    "north": face([3, 0, 13, 16], "#anteparo"), "south": face([3, 0, 13, 16], "#anteparo"),
    "east": face([3, 0, 4, 16], "#anteparo"), "west": face([12, 0, 13, 16], "#anteparo"),
    "up": face([3, 0, 13, 1], "#anteparo"), "down": face([3, 15, 13, 16], "#anteparo")})
PALAS = (15, 10, 5)  # acima da vermelha (y 11..15), da amarela (6..10) e da verde (1..5)


def _semaforo_modelo(elementos, frente="semaforo_frente_a", ao=True):
    m = {"parent": "minecraft:block/block",
         "textures": {"particle": tex("semaforo_caixa"), "caixa": tex("semaforo_caixa"), "frente": tex(frente),
                      "anteparo": tex("semaforo_anteparo")},
         "elements": elementos}
    if not ao:
        m["ambientocclusion"] = False
    return m


def semaforo():
    corpo = _corpo_do_semaforo()
    palas = [_pala(y) for y in PALAS]
    for pendurado, fim in ((True, ""), (False, "_no_poste")):
        gancho = [GANCHO] if pendurado else []
        modelo(f"semaforo_inteiro{fim}", _semaforo_modelo([corpo] + palas + gancho))
        modelo(f"semaforo_inteiro{fim}_b", filho(f"semaforo_inteiro{fim}", frente="semaforo_frente_b"))
        modelo(f"semaforo_anteparo{fim}", _semaforo_modelo([ANTEPARO, corpo] + palas + gancho))
        modelo(f"semaforo_carcaca{fim}", _semaforo_modelo([corpo] + gancho, frente="semaforo_carcaca"))
        sem_meio = [corpo, palas[0], palas[2]] + gancho     # o torto perdeu a pala do meio
        if pendurado:   # balanca no gancho (de lado) ou girou nele
            modelo("semaforo_torto_esquerda", _semaforo_modelo(girar(sem_meio, [8, 22, 8], "z", 22.5), "semaforo_frente_b", False))
            modelo("semaforo_torto_direita", _semaforo_modelo(girar(sem_meio, [8, 22, 8], "z", -22.5), "semaforo_frente_c", False))
            modelo("semaforo_torto_girado", _semaforo_modelo(girar(sem_meio, [8, 8, 8], "y", 45), "semaforo_frente_a", False))
        else:           # tombou em cima do poste
            modelo("semaforo_torto_no_poste_frente", _semaforo_modelo(girar(sem_meio, [8, 0, 8], "x", -22.5), "semaforo_frente_b", False))
            modelo("semaforo_torto_no_poste_tras", _semaforo_modelo(girar(sem_meio, [8, 0, 8], "x", 22.5), "semaforo_frente_c", False))
            modelo("semaforo_torto_no_poste_lado", _semaforo_modelo(girar(sem_meio, [8, 0, 8], "z", 22.5), "semaforo_frente_a", False))
    # caido no chao, de costas (as lentes para cima, a vermelha para o norte), com a pala de cima de pe' e o gancho partido
    deitado = caixa([5, 0, 0], [11, 4, 16], {
        "up": face([5, 0, 11, 16], "#frente"), "down": face([5, 0, 11, 16], "#caixa"),
        "north": face([5, 6, 11, 10], "#caixa"), "south": face([5, 6, 11, 10], "#caixa"),
        "east": face([0, 6, 16, 10], "#caixa"), "west": face([0, 6, 16, 10], "#caixa")})
    lip = caixa([5, 4, 0], [11, 7, 1], todas([5, 0, 11, 3], [5, 0, 11, 1], "#caixa"))
    toco = caixa([7, 1, 16], [9, 3, 19], todas([7, 0, 9, 2], [7, 7, 9, 9], "#caixa"))
    modelo("semaforo_caido", _semaforo_modelo([deitado, lip, toco]))
    modelo("semaforo_caido_virado", _semaforo_modelo([dict(deitado, faces=dict(deitado["faces"], up=face([5, 0, 11, 16], "#caixa"),
                                                                                down=face([5, 0, 11, 16], "#frente"))), toco]))
    variantes = {}
    for f, y in GIRO.items():
        for pend, fim in (("true", ""), ("false", "_no_poste")):
            variantes[chave(estado="inteiro", facing=f, pendurado=pend)] = [
                var(f"semaforo_inteiro{fim}", y, 3), var(f"semaforo_inteiro{fim}_b", y, 1), var(f"semaforo_anteparo{fim}", y, 2)]
            tortos = ("esquerda", "direita", "girado") if pend == "true" else ("no_poste_frente", "no_poste_tras", "no_poste_lado")
            variantes[chave(estado="torto", facing=f, pendurado=pend)] = [var(f"semaforo_torto_{t}", y) for t in tortos]
            variantes[chave(estado="carcaca", facing=f, pendurado=pend)] = var(f"semaforo_carcaca{fim}", y)
        variantes[chave(estado="caido", facing=f)] = [var("semaforo_caido", y, 2), var("semaforo_caido_virado", y, 1)]
    estados("semaforo", {"variants": variantes})
    item("semaforo", {"parent": NS + "block/semaforo_inteiro_no_poste"})
    loot("semaforo", [{"type": "minecraft:item", "name": NS + "semaforo"}])


# ============================================================================ o poste torto e o caido
def _uv(a0, a1):
    """O pedaco da textura (0 a 16) de um trecho de a0 a a1 pixels: a mesma posicao no bloco (a ferrugem cai no lugar), e
    o que passa do bloco (o modelo vai de -16 a 32) volta para dentro dele: a UV nunca sai do sprite."""
    w = min(a1 - a0, 16)
    s0 = a0 % 16
    if s0 + w > 16:
        s0 = 16 - w
    return s0, s0 + w


def cano(de, ate, textura="#poste", giro=None, sem=()):
    """Um pedaco de cano (ou de chapa) com a UV projetada da posicao, como a do bicicletario: o lado na vista de frente, o
    alto na de cima (y para cima: v = 16 - y, o que passa do bloco volta para dentro). Serve em pe' e deitado; 'sem' tira
    faces (as que encostam numa vizinha)."""
    x0, y0, z0 = de
    x1, y1, z1 = ate
    ux = _uv(x0, x1)
    uz = _uv(z0, z1)
    vy = _uv(16 - y1, 16 - y0) if 0 <= y0 and y1 <= 16 else _uv(0, y1 - y0)
    faces = {"north": face([ux[0], vy[0], ux[1], vy[1]], textura), "south": face([ux[0], vy[0], ux[1], vy[1]], textura),
             "east": face([uz[0], vy[0], uz[1], vy[1]], textura), "west": face([uz[0], vy[0], uz[1], vy[1]], textura),
             "up": face([ux[0], uz[0], ux[1], uz[1]], textura), "down": face([ux[0], uz[0], ux[1], uz[1]], textura)}
    for d in sem:
        faces.pop(d, None)
    return caixa(list(de), list(ate), faces, giro)


# o colar da dobra do poste torto (07/10/2026): o cano amassado em volta da dobra, sem girar, de y -0,5 a 2
COLAR_DA_DOBRA = cano([5.5, -0.5, 5.5], [10.5, 2, 10.5])


def _cano(de_y, ate_y, giro):
    """Um pedaco do cano de 4 pixels, de pe', com a textura na densidade certa (16 de altura no maximo)."""
    alto = ate_y - de_y
    return caixa([6, de_y, 6], [10, ate_y, 10], {
        **{d: face([6, 0, 10, alto], "#poste") for d in ("north", "south", "east", "west")},
        "up": face([6, 6, 10, 10], "#poste"), "down": face([6, 6, 10, 10], "#poste")}, giro)


def postes():
    base = {"parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": tex("poste"), "poste": tex("poste")}}
    # meia: dobrou 22,5 graus a partir do pe' do bloco; 24 pixels de cano (vai ate' y 22,2, 9,2 para a frente)
    # (07/10/2026, as juntas do poste: o COLAR amassado na dobra cobre a cunha que o giro abria em cima do toco, de ate'
    # 0,8 px na meia e 1,4 na forte; o cano dobrado sai de dentro dele, sem vao)
    g = ([8, 0, 8], "x", -22.5)
    modelo("poste_torto_meia", dict(base, elements=[_cano(0, 16, g), _cano(16, 24, g), COLAR_DA_DOBRA]))
    # forte: 45 graus; 16*raiz(2) = 22,63 pixels levam a ponta ao meio do pe' do bloco (0, +1, -1): emenda em escada
    g = ([8, 0, 8], "x", -45)
    modelo("poste_torto_forte", dict(base, elements=[_cano(0, 16, g), _cano(16, 22.63, g), COLAR_DA_DOBRA]))
    variantes = {chave(facing=f, inclinacao=i): var(f"poste_torto_{i}", y) for f, y in GIRO.items() for i in ("meia", "forte")}
    estados("poste_torto", {"variants": variantes})
    item("poste_torto", {"parent": NS + "block/poste_torto_meia"})
    loot("poste_torto", [{"type": "minecraft:item", "name": NS + "poste"}])
    # caido: o cano deitado NO CHAO (y 0..4), ao longo de X; as faixas da textura giram 90 para correr ao longo do cano
    deitado = caixa([0, 0, 6], [16, 4, 10], {
        **{d: face([6, 0, 10, 16], "#poste", 90) for d in ("north", "south", "up", "down")},
        "east": face([6, 6, 10, 10], "#poste"), "west": face([6, 6, 10, 10], "#poste")})
    modelo("poste_caido", dict(base, elements=[deitado]))
    estados("poste_caido", {"variants": {"axis=x": var("poste_caido"), "axis=z": var("poste_caido", 90)}})
    item("poste_caido", {"parent": NS + "block/poste_caido"})
    loot("poste_caido", [{"type": "minecraft:item", "name": NS + "poste"}])


# ======================================================================================= as juntas do poste
# O pedido do dono de 07/10/2026 (antes do M4A2): o braco se liga ao poste, e a cabeca do semaforo (e a luminaria) ao
# braco. O poste e' o cano de 4 px no meio do bloco (6 a 10), ate' o alto; o braco (o POSTE deitado) e' o mesmo cano na
# MEIA ALTURA (y 6 a 10), de face a face do bloco vizinho. As pecas daqui (o bloco peca_do_poste; a regra de qual vai
# onde e' a JuntasDoPoste, no mod) usam a MESMA secao, e cada emenda cai exatamente numa face de bloco:
# - cotovelo: o cano sobe so' ate' 10 (o alto do braco) e o toco sai ate' a face do FACING (z 0): o braco do vizinho
#   comeca ali. Tres desenhos sorteados pela posicao (nada com cara de padrao): a luva na dobra, a mao-francesa (a
#   escora de 2 px a 45 graus, do poste ao braco) e o liso;
# - ponta: o braco que vem da face de tras (z 16, o lado do poste) e acaba 2 px depois do meio (z 6), com a tampa
#   (ou sem ela, caida) e a ABRACADEIRA no meio (z 7 a 9, de 5,5 a 10,5): o gancho da cabeca do semaforo (y 16 a 22 do
#   bloco de baixo) e o pescoco da luminaria entram nela por baixo;
# - abracadeira: o braco inteiro com a abracadeira no meio (a segunda cabeca da avenida);
# - partida: a ponta do braco arrancada: o cano rasgado, caido 22,5 graus, ou reto com as lascas;
# - toco: o poste partido ou cortado, de 8 a 13 px, com as lascas para cima;
# - caido_partido: o pe' do poste caido no chao (y 0 a 4), que volta 6 px para o bloco do toco e encosta na face dele
#   (z 22, a face do toco que fica no bloco do sul), com o cano rasgado;
# - caido_arrancado: o pe' do poste caido sem toco, com a chapa da base em pe' na raiz;
# - cruz: o cano inteiro com os dois tocos ate' as faces (a cruz da igreja, o T).
# Desenhados virados para o NORTE (o FACING), como o resto; a ferrugem e' a da textura do poste (a mesma dos postes).
FORMAS_DO_POSTE = ("reto", "cotovelo", "ponta", "abracadeira", "partida", "toco", "caido_partido", "caido_arrancado", "cruz")
LUVA = cano([5.5, 5.5, 5.5], [10.5, 10.5, 10.5])
ABRACADEIRA = cano([5.5, 5.5, 7], [10.5, 10.5, 9])
# a mao-francesa: a barra de 2 px na diagonal, do poste (z 6, y -2) ao braco (z -2, y 6), girada 45 graus em volta do meio
MAO_FRANCESA = cano([7, 1, -3.657], [9, 3, 7.657], giro=([8, 2, 2], "x", 45))


def _modelo_do_poste(elementos):
    return {"parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": tex("poste"), "poste": tex("poste")}, "elements": elementos}


def _girados(elementos, origem, eixo, angulo):
    return [dict(e, rotation={"origin": origem, "axis": eixo, "angle": angulo}) for e in elementos]


DESENHOS_DO_POSTE = {
    "cotovelo": {"cotovelo_luva": ([cano([6, 0, 6], [10, 10, 10]), cano([6, 6, 0], [10, 10, 6], sem=("south",)), LUVA], 2),
                 "cotovelo_mao": ([cano([6, 0, 6], [10, 10, 10]), cano([6, 6, 0], [10, 10, 6], sem=("south",)), MAO_FRANCESA], 2),
                 "cotovelo_liso": ([cano([6, 0, 6], [10, 10, 10]), cano([6, 6, 0], [10, 10, 6], sem=("south",))], 1)},
    "ponta": {"ponta": ([cano([6, 6, 6], [10, 10, 16]), cano([5.5, 5.5, 5], [10.5, 10.5, 6]), ABRACADEIRA], 3),
              "ponta_aberta": ([cano([6, 6, 6], [10, 10, 16]), ABRACADEIRA], 1)},
    "abracadeira": {"abracadeira": ([cano([6, 6, 0], [10, 10, 16]), ABRACADEIRA], 1)},
    "partida": {
        # caida: o pedaco rasgado pende 22,5 graus a partir da emenda de baixo (z 9, y 6), com duas lascas
        "partida_caida": ([cano([6, 6, 9], [10, 10, 16])]
                          + _girados([cano([6, 6, 4], [10, 10, 9]), cano([6, 5, 3], [7, 7, 4.5]), cano([8.5, 6.5, 3.5], [10, 9, 4.5])],
                                     [8, 6, 9], "x", -22.5), 1),
        # reta: o cano rasgado, as lascas em alturas diferentes
        "partida_reta": ([cano([6, 6, 8], [10, 10, 16]), cano([6, 6, 6], [7.5, 8, 8]), cano([8.5, 8, 6.5], [10, 10, 8]),
                          cano([7.5, 6, 7], [9, 7, 8])], 1)},
    "toco": {
        "toco_alto": ([cano([6, 0, 6], [10, 10, 10]), cano([6, 10, 6], [7.5, 13, 7.5]), cano([8.5, 10, 8], [10, 12, 10]),
                       cano([6, 10, 8.5], [7, 11.5, 10])]
                      + _girados([cano([6, 10, 6], [10, 11, 7])], [8, 10, 6.5], "x", -22.5), 1),
        "toco_baixo": ([cano([6, 0, 6], [10, 8, 10]), cano([6, 8, 8], [8, 11, 10]), cano([9, 8, 6], [10, 9.5, 7.5]),
                        cano([7.5, 8, 6], [9, 9, 7])], 1)},
    "caido_partido": {
        "caido_partido": ([cano([6, 0, 0], [10, 4, 22]), cano([6, 4, 19], [7, 6, 21]), cano([9, 4, 20], [10, 5.5, 22]),
                           cano([7, 4, 21], [9, 5, 22])], 1)},
    "caido_arrancado": {
        "caido_arrancado": ([cano([6, 0, 0], [10, 4, 18]), cano([4, 0, 18], [12, 8, 19]), cano([4.5, 6.5, 19], [5.5, 7.5, 19.5]),
                             cano([10.5, 0.5, 19], [11.5, 1.5, 19.5])], 1)},
    "cruz": {"cruz": ([cano([6, 0, 6], [10, 16, 10]), cano([6, 6, 0], [10, 10, 6], sem=("south",)), cano([6, 6, 10], [10, 10, 16], sem=("north",)),
                       LUVA], 1)},
}


def pecas_do_poste():
    for forma, d in DESENHOS_DO_POSTE.items():
        for nome, (els, _) in d.items():
            modelo(f"peca_do_poste_{nome}", _modelo_do_poste(els))
    variantes = {}
    for f, y in GIRO.items():
        variantes[chave(facing=f, forma="reto")] = var("poste")
        for forma, d in DESENHOS_DO_POSTE.items():
            variantes[chave(facing=f, forma=forma)] = [var(f"peca_do_poste_{nome}", y, peso) for nome, (_, peso) in d.items()]
    estados("peca_do_poste", {"variants": variantes})
    # sem item (so' a geracao poe); quebrada, solta o POSTE
    loot("peca_do_poste", [{"type": "minecraft:item", "name": NS + "poste"}])


# ======================================================================================= a luminaria presa
# Onde a luminaria esta' presa (o pedido do dono de 07/10/2026): no TETO (so' a caixa no alto do bloco: o tunel, a laje;
# o desenho de sempre), no BRACO (o pescoco de 2 px de y 16 a 22 sobe ate' o braco, na meia altura do bloco de cima, e
# entra na abracadeira da ponta), no alto de um POSTE em pe' (o soquete no cano, o globo e o chapeu: a da praca) ou CAIDA no
# chao (desde as juntas em toda parte, 07/10/2026: a ponta do mastro caido do aeroporto).
def _caixa_da_luminaria():
    return [caixa([4, 12, 4], [12, 16, 12], {**{d: face([4, 0, 12, 4], "#metal") for d in ("north", "south", "west", "east")},
                                             "up": face([4, 4, 12, 12], "#metal"), "down": face([4, 4, 12, 12], "#metal")}),
            caixa([5, 11, 5], [11, 12, 11], {**{d: face([5, 0, 11, 1], "#vidro") for d in ("north", "south", "west", "east")},
                                             "up": face([5, 5, 11, 11], "#vidro"), "down": face([5, 5, 11, 11], "#vidro")})]


def luminaria():
    base = {"parent": "minecraft:block/block",
            "textures": {"particle": tex("luminaria"), "metal": tex("luminaria"), "vidro": tex("luminaria_vidro")}}
    teto = _caixa_da_luminaria()
    teto[0]["faces"]["up"]["cullface"] = "up"
    teto[1]["faces"]["up"]["cullface"] = "up"
    modelo("luminaria", dict(base, elements=teto))
    pescoco = cano([7, 16, 7], [9, 22, 9], "#metal", sem=("up", "down"))
    canopla = cano([6, 16, 6], [10, 17, 10], "#metal")
    modelo("luminaria_pendurada", dict(base, ambientocclusion=False, elements=_caixa_da_luminaria() + [canopla, pescoco]))
    no_poste = [cano([6, 0, 6], [10, 2, 10], "#metal"), cano([5, 2, 5], [11, 7, 11], "#vidro"), cano([4, 7, 4], [12, 9, 12], "#metal"),
                cano([7, 9, 7], [9, 10, 9], "#metal")]
    modelo("luminaria_no_poste", dict(base, elements=no_poste))
    # caida no chao (as juntas em toda parte, 07/10/2026: a ponta do mastro caido do aeroporto): a caixa tombada de lado, o
    # vidro para o norte e o pescoco arrancado para o sul; a torta, a mesma girada 22,5 graus. O blockstate gira as duas
    # pela posicao (nada com cara de padrao)
    caida = [cano([4, 0, 7], [12, 8, 11], "#metal"), cano([5, 1, 6], [11, 7, 7], "#vidro"), cano([7, 3, 11], [9, 5, 13], "#metal"),
             cano([7.5, 4.5, 13], [8.5, 5.5, 14], "#metal")]
    modelo("luminaria_caida", dict(base, elements=caida))
    modelo("luminaria_caida_torta", dict(base, elements=_girados(caida, [8, 0, 9], "y", 22.5)))
    estados("luminaria", {"variants": {"presa=teto": var("luminaria"), "presa=braco": var("luminaria_pendurada"),
                                       "presa=poste": var("luminaria_no_poste"),
                                       "presa=chao": [var(m, y) for m in ("luminaria_caida", "luminaria_caida_torta") for y in GIRO.values()]}})


# ======================================================================================= as placas
# a PARE sem palavra (placa_pare) e a escrita (placa_pare_escrita, com STOP): a escrita vai para o mundo
# desde 07/10/2026 (Sinalizacao.PARE_COM_PALAVRA, no mod Ruinas); as duas existem como bloco. A de passagem de
# nivel (o losango amarelo com a cancela, M4A1a) e' da SinalizacaoDaPassagem; a de de' a preferencia (o triangulo de ponta para
# baixo, 07/10/2026) fica nas bocas da rotatoria do centro da metropole
TIPOS_DE_PLACA = ("pare", "pare_escrita", "pedestre", "atencao", "onibus", "passagem", "preferencia")
# a ferrugem (o dono, 07/10/2026: a mesma dos veiculos em todas as placas): o grau e' a propriedade do bloco
# (a conta decide); os 2 desenhos de mancha de cada grau, o blockstate sorteia pela posicao
GRAUS_DE_FERRUGEM = (1, 2, 3)
DESENHOS_DA_FERRUGEM = "ab"


def _haste(de_y, ate_y):
    alto = ate_y - de_y
    return caixa([7, de_y, 8], [9, ate_y, 10], {**{d: face([7, 0, 9, alto], "#haste") for d in ("north", "south", "east", "west")},
                                               "up": face([7, 7, 9, 9], "#haste"), "down": face([7, 7, 9, 9], "#haste")})


def _abracadeira(y):
    return caixa([6.5, y, 8], [9.5, y + 1, 10.5], todas([6, 0, 9, 1], [6, 0, 9, 2], "#haste"))


# a chapa de pe': 16x16, 1 de espessura (z 7..8); as bordas pegam a linha/coluna da textura da frente (o alfa corta)
CHAPA = caixa([0, 16, 7], [16, 32, 8], {
    "north": face([0, 0, 16, 16], "#frente"), "south": face([0, 0, 16, 16], "#verso"),
    "east": face([0, 0, 1, 16], "#frente"), "west": face([15, 0, 16, 16], "#frente"),
    "up": face([16, 0, 0, 1], "#frente"), "down": face([16, 15, 0, 16], "#frente")})
PLACA_DE_PE = [_haste(-16, 0), _haste(0, 16), _haste(16, 30), CHAPA, _abracadeira(19), _abracadeira(28)]
TORTAS = {"tras": ("x", 22.5), "frente": ("x", -22.5), "esquerda": ("z", 22.5), "direita": ("z", -22.5)}


def _placa_molde(elementos):
    return {"parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": "#verso", "haste": tex("haste_de_placa")}, "elements": elementos}


def placas():
    # os moldes (sem frente nem verso): de pe', as 4 tortas, a caida e o toco
    modelo("molde_placa_inteira", _placa_molde(PLACA_DE_PE))
    for nome, (eixo, ang) in TORTAS.items():
        modelo(f"molde_placa_torta_{nome}", _placa_molde(girar(PLACA_DE_PE, [8, -16, 9], eixo, ang)))
    # caida de costas: a chapa deitada (a frente para cima, o alto da placa para o sul: textura girada 180) e um
    # pedaco do cano partido indo para o pe' (o bloco ao norte, onde fica o toco)
    deitada = caixa([0, 0, 0], [16, 1, 16], {
        "up": face([0, 0, 16, 16], "#frente", 180), "down": face([0, 0, 16, 16], "#verso"),
        "north": face([0, 15, 16, 16], "#frente"), "south": face([16, 0, 0, 1], "#frente"),
        "east": face([0, 0, 1, 16], "#frente", 90), "west": face([15, 0, 16, 16], "#frente", 90)})
    pedaco = caixa([7, 0, -5], [9, 2, 1], {**{d: face([7, 0, 9, 6], "#haste", 90) for d in ("east", "west", "up", "down")},
                                          "north": face([7, 7, 9, 9], "#haste"), "south": face([7, 7, 9, 9], "#haste")})
    modelo("molde_placa_caida", _placa_molde([deitada, pedaco]))
    toco = [caixa([7, 0, 8], [9, 6, 10], todas([7, 10, 9, 16], [7, 7, 9, 9], "#haste")),
            caixa([8, 6, 8], [9, 8, 9], todas([8, 8, 9, 10], [8, 7, 9, 8], "#haste"))]
    modelo("placa_toco", {"parent": "minecraft:block/block", "textures": {"particle": tex("haste_de_placa"), "haste": tex("haste_de_placa")},
                          "elements": toco})
    modelo("placa_toco_torto", {"parent": "minecraft:block/block", "ambientocclusion": False,
                                "textures": {"particle": tex("haste_de_placa"), "haste": tex("haste_de_placa")},
                                "elements": girar(toco, [8, 0, 9], "x", 22.5)})
    for tipo in TIPOS_DE_PLACA:
        nome = f"placa_{tipo}"
        # um modelo por forma (inteira, 4 tortas, caida), furada, grau e desenho: placa_TIPO[_FORMA][_furada]_ferrugem_GRAU[a|b]
        for furada, fim in (("false", ""), ("true", "_furada")):
            for grau in GRAUS_DE_FERRUGEM:
                for d in DESENHOS_DA_FERRUGEM:
                    ferr = f"_ferrugem_{grau}{d}"
                    t = {"frente": f"placa_{tipo}{fim}{ferr}", "verso": f"placa_{tipo}{fim}_verso"}
                    modelo(f"{nome}{fim}{ferr}", filho("molde_placa_inteira", **t))
                    for torta in TORTAS:
                        modelo(f"{nome}_torta_{torta}{fim}{ferr}", filho(f"molde_placa_torta_{torta}", **t))
                    modelo(f"{nome}_caida{fim}{ferr}", filho("molde_placa_caida", **t))
        variantes = {}
        for f, y in GIRO.items():
            for furada, fim in (("false", ""), ("true", "_furada")):
                for grau in GRAUS_DE_FERRUGEM:
                    ferr = [f"_ferrugem_{grau}{d}" for d in DESENHOS_DA_FERRUGEM]
                    k = {"facing": f, "furada": furada, "ferrugem": grau}
                    variantes[chave(estado="inteira", **k)] = [var(f"{nome}{fim}{e}", y) for e in ferr]
                    variantes[chave(estado="torta", **k)] = [var(f"{nome}_torta_{t}{fim}{e}", y) for t in TORTAS for e in ferr]
                    variantes[chave(estado="caida", **k)] = [var(f"{nome}_caida{fim}{e}", y) for e in ferr]
            variantes[chave(estado="toco", facing=f)] = [var("placa_toco", y, 2), var("placa_toco_torto", y, 1)]
        estados(nome, {"variants": variantes})
        item(nome, {"parent": "minecraft:item/generated", "textures": {"layer0": tex(nome)}})
        loot(nome, [{"type": "minecraft:item", "name": NS + nome, "conditions": [{"condition": "minecraft:inverted", "term": {
            "condition": "minecraft:block_state_property", "block": NS + nome, "properties": {"estado": "toco"}}}]}])


# ================================================================================ o abrigo de onibus
def abrigo():
    telhado = caixa([0, 0, 0], [16, 2, 16], {
        "up": face([0, 0, 16, 16], "#telhado"), "down": face([0, 0, 16, 16], "#telhado"),
        **{d: face([0, 0, 16, 2], "#borda") for d in ("north", "south", "east", "west")}})
    testeira = caixa([0, -3, 0], [16, 2, 1], {
        "north": face([0, 0, 16, 5], "#borda"), "south": face([0, 0, 16, 5], "#borda"),
        "east": face([0, 0, 1, 5], "#borda"), "west": face([15, 0, 16, 5], "#borda"),
        "up": face([0, 0, 16, 1], "#borda"), "down": face([0, 4, 16, 5], "#borda")})
    base = {"parent": "minecraft:block/block",
            "textures": {"particle": tex("cobertura_do_ponto"), "telhado": tex("cobertura_do_ponto"), "borda": tex("cobertura_do_ponto_borda")}}
    for frente, fim in ((True, ""), (False, "_sem_frente")):
        els = [telhado, testeira] if frente else [telhado]
        modelo(f"cobertura_do_ponto{fim}", dict(base, elements=els))
        modelo(f"cobertura_do_ponto{fim}_torta", dict(base, ambientocclusion=False, elements=girar(els, [8, 1, 16], "x", -22.5)))
        for m in (f"cobertura_do_ponto{fim}", f"cobertura_do_ponto{fim}_torta"):
            modelo(m + "_furada", filho(m, telhado="cobertura_do_ponto_furada"))
    variantes = {}
    for f, y in GIRO.items():
        for frente, fim in (("true", ""), ("false", "_sem_frente")):
            for estado, e in (("inteira", ""), ("torta", "_torta")):
                m = f"cobertura_do_ponto{fim}{e}"
                variantes[chave(estado=estado, facing=f, frente=frente)] = [var(m, y, 3), var(m + "_furada", y, 1)]
    estados("cobertura_do_ponto", {"variants": variantes})
    item("cobertura_do_ponto", {"parent": NS + "block/cobertura_do_ponto"})
    loot("cobertura_do_ponto", [{"type": "minecraft:item", "name": NS + "cobertura_do_ponto"}])

    # o banco: virado para o norte (quem senta olha para o norte, a rua); o encosto no sul
    def pe(x):
        return [caixa([x, 0, 6], [x + 2, 7, 9], todas([6, 9, 8, 16], [6, 6, 8, 9], "#metal")),
                caixa([x, 0, 3], [x + 2, 1, 12], todas([3, 15, 12, 16], [3, 0, 12, 2], "#metal"))]
    assento = caixa([0, 7, 3], [16, 9, 12], {"up": face([0, 3, 16, 12], "#banco"), "down": face([0, 3, 16, 12], "#banco"),
                                             **{d: face([0, 7, 16, 9], "#banco") for d in ("north", "south")},
                                             **{d: face([3, 7, 12, 9], "#banco") for d in ("east", "west")}})
    encosto = [caixa([0, 11, 12], [16, 15, 13], {**{d: face([0, 1, 16, 5], "#banco") for d in ("north", "south")},
                                                 **{d: face([12, 1, 13, 5], "#banco") for d in ("east", "west", "up", "down")}}),
               caixa([1, 9, 12], [3, 11, 13], todas([1, 5, 3, 7], [1, 12, 3, 13], "#metal")),
               caixa([13, 9, 12], [15, 11, 13], todas([13, 5, 15, 7], [13, 12, 15, 13], "#metal"))]
    bb = {"parent": "minecraft:block/block", "textures": {"particle": tex("banco_do_ponto"), "banco": tex("banco_do_ponto"), "metal": tex("poste")}}
    modelo("banco_do_ponto", dict(bb, elements=[assento] + encosto + pe(1) + pe(13)))
    modelo("banco_do_ponto_sem_encosto", dict(bb, elements=[assento] + pe(1) + pe(13)))
    # quebrado: o pe' do oeste sumiu; o assento e o encosto desceram 22,5 graus em volta do pe' do leste
    modelo("banco_do_ponto_quebrado", dict(bb, ambientocclusion=False, elements=girar([assento] + encosto, [14, 9, 7], "z", 22.5) + pe(13)))
    variantes = {}
    for f, y in GIRO.items():
        variantes[chave(estado="inteiro", facing=f)] = [var("banco_do_ponto", y, 2), var("banco_do_ponto_sem_encosto", y, 1)]
        variantes[chave(estado="quebrado", facing=f)] = var("banco_do_ponto_quebrado", y)
    estados("banco_do_ponto", {"variants": variantes})
    item("banco_do_ponto", {"parent": NS + "block/banco_do_ponto"})
    loot("banco_do_ponto", [{"type": "minecraft:item", "name": NS + "banco_do_ponto"}])


# =============================================================================== o bicicletario
# O bicicletario das vilas (pedido do dono de 07/10/2026: "bicicletarios (estruturas de ferro) nas cidades
# menores"): um arco de ferro em U invertido por bloco, de cano de 2 pixels, em pe' ao longo da rua, perto da
# frente (z 3..5: a frente olha para a rua, onde a bicicleta presa encosta), com as chapas dos pes. A ferrugem
# (1 a 3, a propriedade do bloco) troca a textura; o desenho dela (a, b) e a travessa do meio sao sorteados
# pela posicao. Torto: o arco dobrou 22,5 graus no pe' (para a rua ou para tras). Caido: arrancado, deitado
# no chao para tras, com os tocos dos pes.
FORMAS_DO_BICICLETARIO = ("inteiro", "sem_travessa", "torto_frente", "torto_tras", "caido", "caido_girado")
DESENHOS_DA_FERRUGEM = ("a", "b")


def _peca(de, ate):
    """Um pedaco do cano, com a UV projetada da posicao (a frente na vista de frente, o alto na de cima): a
    ferrugem da textura cai no lugar certo (mais embaixo, nos pes)."""
    x0, y0, z0 = de
    x1, y1, z1 = ate
    frente = [x0, 16 - y1, x1, 16 - y0]
    lado = [z0, 16 - y1, z1, 16 - y0]
    cima = [x0, z0, x1, z1]
    return caixa(de, ate, {"north": face(frente, "#metal"), "south": face(frente, "#metal"), "east": face(lado, "#metal"),
                           "west": face(lado, "#metal"), "up": face(cima, "#metal"), "down": face(cima, "#metal")})


def _arco(travessa=True):
    """O arco de pe': as duas pernas, o alto (os cantos ficam chanfrados), a travessa e as chapas dos pes."""
    els = [_peca([2, 1, 3], [4, 11, 5]), _peca([12, 1, 3], [14, 11, 5]), _peca([3, 11, 3], [13, 13, 5]),
           _peca([1, 0, 2], [5, 1, 6]), _peca([11, 0, 2], [15, 1, 6])]
    if travessa:
        els.append(_peca([4, 4, 3.5], [12, 5.5, 4.5]))
    return els


def _arco_caido(giro=0):
    """O arco arrancado, deitado no chao para tras do pe' (para o sul; com 'giro', virado em volta do meio dele), e
    os tocos das pernas nas chapas."""
    pes = [_peca([1, 0, 2], [5, 1, 6]), _peca([11, 0, 2], [15, 1, 6]), _peca([2, 1, 3], [4, 3, 5]), _peca([12, 1, 3], [14, 2, 5])]
    deitado = [_peca([2, 0, 6], [4, 2, 14]), _peca([12, 0, 6], [14, 2, 14]), _peca([3, 0, 14], [13, 2, 16]), _peca([4, 0, 9.5], [12, 1, 10.5])]
    return pes + (girar(deitado, [8, 0, 10], "y", giro) if giro else deitado)


def bicicletario():
    base = {"parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": "#metal"}}
    moldes = {
        "inteiro": _arco(),
        "sem_travessa": _arco(False),
        # torto: o eixo x positivo leva o alto para o sul (para tras); o pe' fica na linha do cano (z 4)
        "torto_frente": girar(_arco(), [8, 0, 4], "x", -22.5),
        "torto_tras": girar(_arco(), [8, 0, 4], "x", 22.5),
        "caido": _arco_caido(),
        "caido_girado": _arco_caido(22.5),
    }
    for forma, els in moldes.items():
        modelo(f"molde_bicicletario_{forma}", dict(base, elements=els))
        for grau in (1, 2, 3):
            for d in DESENHOS_DA_FERRUGEM:
                modelo(f"bicicletario_{forma}_{grau}{d}", filho(f"molde_bicicletario_{forma}", metal=f"bicicletario_ferrugem_{grau}{d}"))
    variantes = {}
    for f, y in GIRO.items():
        for grau in (1, 2, 3):
            def lista(formas, pesos):
                return [var(f"bicicletario_{forma}_{grau}{d}", y, peso) for forma, peso in zip(formas, pesos) for d in DESENHOS_DA_FERRUGEM]
            variantes[chave(estado="inteiro", facing=f, ferrugem=grau)] = lista(("inteiro", "sem_travessa"), (2, 1))
            variantes[chave(estado="torto", facing=f, ferrugem=grau)] = lista(("torto_frente", "torto_tras"), (1, 1))
            variantes[chave(estado="caido", facing=f, ferrugem=grau)] = lista(("caido", "caido_girado"), (1, 1))
    estados("bicicletario", {"variants": variantes})
    item("bicicletario", {"parent": NS + "block/bicicletario_inteiro_1a"})
    # o arco de pe' (inteiro ou torto) sai inteiro; o caido, arrancado do pe', da' 1 a 3 pepitas de ferro (a sucata)
    loot("bicicletario", [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": "minecraft:iron_nugget",
         "conditions": [{"condition": "minecraft:block_state_property", "block": NS + "bicicletario", "properties": {"estado": "caido"}}],
         "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 3.0}}]},
        {"type": "minecraft:item", "name": NS + "bicicletario"}]}])


# ================================================================================ a conferencia
PROPRIEDADES = {   # o que cada classe Java declara (para conferir que o blockstate cobre cada estado uma vez so')
    "faixa_de_pedestre": {"axis": ["x", "z"], "laje": ["false", "true"], "piso": list(PISOS)},
    "semaforo": {"estado": ["inteiro", "torto", "carcaca", "caido"], "facing": list(GIRO), "pendurado": ["false", "true"]},
    "poste_torto": {"facing": list(GIRO), "inclinacao": ["meia", "forte"]},
    "poste_caido": {"axis": ["x", "z"]},
    "peca_do_poste": {"facing": list(GIRO), "forma": list(FORMAS_DO_POSTE)},
    "luminaria": {"presa": ["teto", "braco", "poste", "chao"]},
    **{f"placa_{t}": {"estado": ["inteira", "torta", "caida", "toco"], "facing": list(GIRO), "furada": ["false", "true"],
                      "ferrugem": [str(g) for g in GRAUS_DE_FERRUGEM]} for t in TIPOS_DE_PLACA},
    "cobertura_do_ponto": {"estado": ["inteira", "torta"], "facing": list(GIRO), "frente": ["false", "true"]},
    "banco_do_ponto": {"estado": ["inteiro", "quebrado"], "facing": list(GIRO)},
    "bicicletario": {"estado": ["inteiro", "torto", "caido"], "facing": list(GIRO), "ferrugem": ["1", "2", "3"]},
}


def conferir():
    pasta_bs = os.path.join(ASSETS, "blockstates")
    pasta_m = os.path.join(ASSETS, "models", "block")
    modelos = {n: json.load(open(os.path.join(pasta_m, n + ".json"), encoding="utf-8")) for n in ESCRITOS["block"]}
    erros = 0
    for nome, props in PROPRIEDADES.items():
        bs = json.load(open(os.path.join(pasta_bs, nome + ".json"), encoding="utf-8"))["variants"]
        regras = [dict(p.split("=") for p in k.split(",")) for k in bs]
        nomes = list(props)
        for combo in itertools.product(*props.values()):
            estado = dict(zip(nomes, combo))
            quantos = sum(all(estado[k] == v for k, v in r.items()) for r in regras)
            if quantos != 1:
                print("ERRO", nome, estado, "casa com", quantos, "chaves")
                erros += 1
        for v in bs.values():
            for x in (v if isinstance(v, list) else [v]):
                m = x["model"].split("block/")[1]
                # o modelo de outro script (o poste, das Ruinas) vale se o arquivo existe
                if m not in modelos and not os.path.exists(os.path.join(pasta_m, m + ".json")):
                    print("ERRO", nome, "modelo inexistente", m)
                    erros += 1
    for n, m in modelos.items():
        for e in m.get("elements", []):
            for c in e["from"] + e["to"]:
                if c < -16 or c > 32:
                    print("ERRO", n, "fora de -16..32", e["from"], e["to"])
                    erros += 1
            # a UV fora de 0..16 pega o sprite vizinho do atlas (o pedaco que passa do bloco volta para dentro: _uv)
            for f in e["faces"].values():
                if any(u < 0 or u > 16 for u in f["uv"]):
                    print("ERRO", n, "uv fora de 0..16", f["uv"])
                    erros += 1
            if "rotation" in e and e["rotation"]["angle"] not in (-45, -22.5, 0, 22.5, 45):
                print("ERRO", n, "angulo", e["rotation"]["angle"])
                erros += 1
    # a textura citada tem de existir (⛑ 07/10/2026: a que falta so' aparecia no jogo, roxa e preta)
    pasta_t = os.path.join(ASSETS, "textures", "block")
    for n, m in modelos.items():
        for t in m.get("textures", {}).values():
            if t.startswith(NS + "block/") and not os.path.exists(os.path.join(pasta_t, t.split("block/")[1] + ".png")):
                print("ERRO", n, "textura inexistente", t)
                erros += 1
    print({k: len(v) for k, v in ESCRITOS.items()}, "erros:", erros)


if __name__ == "__main__":
    faixa_de_pedestre()
    semaforo()
    postes()
    pecas_do_poste()
    luminaria()
    placas()
    abrigo()
    bicicletario()
    conferir()
