# -*- coding: utf-8 -*-
"""O AUTO DE LINHA DO METRÔ (a decoração parte 3, a 2ª parte da frente 4C, a seção H, 13/11/2026; a lista, a `via_do_metro`, RU 27: "o auto
de linha parado no túnel com os cones"): o veículo de manutenção da via do metrô, parado no túnel onde a 4R o marca (Metro4R.autoDeLinha;
o Carros põe: AutoDeLinhaDoMetro). 96 x 34 px (6,0 x 2,1 m); a CABINE AMARELA PEQUENA na frente (26 px, 1,6 m: o vidro nos quatro lados, as
duas portas abrem, porta_esquerda e porta_direita, a dobradiça na frente), a PLATAFORMA DE CARGA atrás dela (a guarda baixa nos lados e na
ponta, as lanternas), dois rodeiros de aço (sem truque, como o AUTO_DE_LINHA da ferrovia: Trens.eixosDoTruque) na bitola larga, a 3,75 m um
do outro. O chão do modelo (y = 0) é o TOPO DO TRILHO (lab/veiculos/_trem.py): fica em cima da via, como os trens.

Por que um tipo novo e não o AUTO_DE_LINHA da ferrovia (M4A1b, lab/veiculos/auto_de_linha.py): aquele é a draisina da turma (a cabine
grande de vidro, quase o veículo inteiro, e a caixa de ferramentas atrás); o da manutenção do metrô é o caminhãozinho de via (a cabine
pequena e a plataforma comprida que leva o material da via). Os dois andam na mesma bitola.

Os acessórios (a chance 0: quem liga é o lugar, AutoDeLinhaDoMetro), cada um num canto da plataforma, para nenhuma carga entrar noutra:
- "giroflex": o giroflex âmbar no teto da cabine;
- "guindaste": o guindaste de carga dobrado logo atrás da cabine (a coluna e a lança deitada por cima da carga, na altura dela livre);
- "carga_trilhos": três trilhos deitados ao comprido na metade esquerda, em três travessas de madeira;
- "carga_dormentes": os dormentes de concreto ao comprido na metade direita, em duas camadas com os calços de madeira;
- "carga_bobina": a bobina de cabo no meio (o carretel de madeira de pé, o cabo preto enrolado): só sem os trilhos e os dormentes;
- "caixas": as caixas de ferramentas e os galões junto da guarda de trás;
- "cone_frente", "cone_frente_caido" e "cone_tras": os CONES NA VIA que a turma deixou (o de pé na frente, o deitado ao lado dele, o de pé
  atrás), entre os trilhos, o pé no topo dos dormentes (2 px abaixo do topo do trilho). Só desenho (o META "semPerfil": fora da colisão e do
  comprimento da ficha); o lugar liga cada um só onde o dormente debaixo dele existe e fica na altura dele (nada flutuando), e nenhum vagão
  está ali. Os cones de bloco (o miúdo CONE) também vão na passarela do lado, onde ela é de bloco inteiro (AutoDeLinhaDoMetro).

A cor 1 (o amarelo e o laranja da manutenção: AutoDeLinhaDoMetro) na cabine, na guarda e no guindaste; o quadro e o piso no preto. Os
amassados: os lados e o teto leve (os de trem). Sem letreiro, sem logotipo, sem número.

*** AS FACES QUE NÃO SE COBREM *** (o TrensTest): a guarda começa a FOLGA atrás da parede de trás da cabine; o pé de tudo o que fica no piso
é "nada"; as cargas param na beira umas das outras (nunca no mesmo plano: as travessas e os calços ficam entre os trilhos e os dormentes).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

W = 17                      # a meia largura do quadro e da cabine
Z0, Z1 = -48, 48
Y_PISO = 12                 # o piso da plataforma (0,75 m do trilho)
Y_TETO = 38                 # o teto da cabine (2,4 m do trilho)
CAB = (-46, -20)            # a cabine
EIXOS = (-30, 30)
RAIO = 5
GUARDA = 4                  # a guarda da plataforma (px acima do piso)
F = tr.FOLGA

META = {
    "tipo": "AUTO_DE_LINHA_DO_METRO",
    "categoria": "MAQUINA",
    "comprimento": 96,
    "largura": 34,
    "passo": 96,
    "truque": EIXOS[1],
    "raio": RAIO,
    "portas": 3,
    "abertura": 0.0,
    "massa": 6.0,
    "eixoFrente": EIXOS[0],
    "eixoTras": EIXOS[1],
    "fundoSemRodas": 5,
    "extras": {"caixas": 0.0, "carga_bobina": 0.0, "carga_dormentes": 0.0, "carga_trilhos": 0.0, "cone_frente": 0.0, "cone_frente_caido": 0.0,
               "cone_tras": 0.0, "giroflex": 0.0, "guindaste": 0.0},
    # os cones na via, na frente e atrás: só desenho (fora da colisão e do comprimento da ficha; o lugar confere o chão de cada um)
    "semPerfil": ["cone_frente", "cone_frente_caido", "cone_tras"],
    "amassa": True,
}
# os cones na via (a turma os pôs antes de parar o serviço): o pé no topo dos dormentes (2 px abaixo do topo do trilho), entre os trilhos
Y_DORMENTE = -2
CONE_FRENTE = (-4, -65)     # o meio do de pé da frente (x, z)
CONE_CAIDO = (-3, -54)      # o deitado da frente: a base em x, o meio em z (a ponta para +x)
CONE_TRAS = (3, 65)         # o de pé de trás


def cabine(m):
    """A cabine pequena (o molde da do AUTO_DE_LINHA): o pé do que fica em cima do piso é "nada"; as chapas da frente e de trás ficam entre as
    dos lados, e as de cima, embaixo do teto."""
    za, zb = CAB
    yj = 22                 # o pé das janelas
    for z, s, nome, zona in ((za, -1, "f", "frente"), (zb, 1, "t", "traseira")):
        za_, zb_ = sorted((z, z - s))
        tr.cubo(m, f"parede_{nome}", (-W + 1, Y_PISO, za_), (W - 1, yj, zb_), "pintura", {"s" if s < 0 else "n": "interior", "b": "nada"},
                zona=zona, uv="metro/parede")
        tr.cubo(m, f"vidro_{nome}", (-W + 1, yj, z - s * 0.5), (W - 1, Y_TETO - 2, z - s * 0.5), "vidro", zona=zona)
        tr.cubo(m, f"coluna_meio_{nome}", (-1, yj, za_), (1, Y_TETO - 2, zb_), "pintura", zona=zona, uv="metro/coluna_meio")
    zp0, zp1 = -38, -27     # a porta de cada lado
    for lado, s, zona in tr.lados():
        x0 = -W if s < 0 else W - 1
        xv = s * (W - 0.5)
        dentro = {"l" if s < 0 else "o": "interior"}
        pe = dict(dentro, b="nada")
        tr.cubo(m, f"baixo_frente_{lado}", (x0, Y_PISO, za), (x0 + 1, yj, zp0), "pintura", pe, zona=zona)
        tr.cubo(m, f"baixo_tras_{lado}", (x0, Y_PISO, zp1), (x0 + 1, yj, zb), "pintura", pe, zona=zona)
        for k, (c0, c1) in enumerate(((za, za + 2), (zp0 - 1, zp0), (zp1, zp1 + 1), (zb - 2, zb))):
            tr.cubo(m, f"coluna_{lado}{k}", (x0, yj, c0), (x0 + 1, Y_TETO - 2, c1), "pintura", zona=zona)
        tr.cubo(m, f"janela_f_{lado}", (xv, yj, za + 2), (xv, Y_TETO - 2, zp0 - 1), "vidro")
        tr.cubo(m, f"janela_t_{lado}", (xv, yj, zp1 + 1), (xv, Y_TETO - 2, zb - 2), "vidro")
        tr.cubo(m, f"alto_{lado}", (x0, Y_TETO - 2, za), (x0 + 1, Y_TETO - 0.5, zb), "pintura", dentro, zona=zona)
        g = "porta_esquerda" if s < 0 else "porta_direita"
        m.grupo(g, (s * W, 26, zp0))
        tr.cubo(m, f"porta_baixo_{lado}", (x0, Y_PISO, zp0), (x0 + 1, yj, zp1), "pintura", pe, g, zona=zona)
        tr.cubo(m, f"porta_vidro_{lado}", (xv, yj, zp0), (xv, Y_TETO - 2, zp1), "vidro", None, g)
    tr.cubo(m, "teto", (-W, Y_TETO - 0.5, za - 1), (W, Y_TETO, zb + 1), "pintura", {"b": "interior"}, zona="teto")
    # dentro: o banco do maquinista e o dos dois da turma, de costas para a parede de trás, e o painel com a alavanca
    tr.cubo(m, "banco_f", (-12, Y_PISO, -36), (12, 18, -30), "banco", {"b": "nada"})
    tr.cubo(m, "banco_t", (-14, Y_PISO, -28), (14, 18, -22), "banco", {"b": "nada"})
    tr.cubo(m, "encosto_t", (-14, 18, -23), (14, 27, -21), "banco")
    tr.cubo(m, "painel", (-15, Y_PISO, za + 1), (15, 20, za + 5), "interior", {"b": "nada"})
    tr.cubo(m, "alavanca", (4, 20, za + 3), (5, 24, za + 4), "aco_escuro")


def plataforma(m):
    """A plataforma de carga atrás da cabine: a guarda baixa dos lados e da ponta (a FOLGA atrás da cabine: a face da frente dela brigava com a
    parede de trás), as lanternas na guarda de trás e os ganchos de amarrar nas beiras."""
    zc = CAB[1] + F
    for lado, s, zona in tr.lados():
        xa, xb = sorted((s * W, s * (W - 1)))
        tr.cubo(m, f"guarda_{lado}", (xa, Y_PISO, zc), (xb, Y_PISO + GUARDA, Z1 - 3), "juntas:12", {"b": "nada"}, zona=zona, uv="metro/guarda")
        for k, z in enumerate((-8, 12, 32)):
            xa2, xb2 = sorted((s * (W - 1), s * (W - 2)))
            tr.cubo(m, f"gancho_{lado}{k}", (xa2, Y_PISO, z), (xb2, Y_PISO + 2, z + 2), "aco_escuro", {"b": "nada"}, uv="metro/gancho")
    tr.cubo(m, "guarda_t", (-W + 1, Y_PISO, Z1 - 4), (W - 1, Y_PISO + GUARDA, Z1 - 3), "pintura", {"b": "nada", "l": "nada", "o": "nada"},
            zona="traseira", uv="metro/guarda_t")
    for lado, sx, _ in tr.lados():
        xa, xb = sorted((sx * 10, sx * 14))
        tr.cubo(m, f"lanterna_{lado}", (xa, Y_PISO + 1, Z1 - 3), (xb, Y_PISO + 3, Z1 - 3 + 0.4), "lanterna", uv="metro/lanterna")


def rodeiros(m):
    """Os rodeiros: as rodas de aço em cima dos trilhos, os eixos e as caixas de mancal (o molde do AUTO_DE_LINHA)."""
    m.grupo("rodas", (0, 0, 0))
    for i, z in enumerate(EIXOS):
        for lado, s, _ in tr.lados():
            xa, xb = sorted((s * (tr.MEIA_BITOLA - 1), s * (tr.MEIA_BITOLA + 1)))
            tr.cubo(m, f"roda_{lado}{i}", (xa, 0, z - RAIO), (xb, 2 * RAIO, z + RAIO), "aco_escuro", {"l": "aro_lado", "o": "aro_lado"}, "rodas",
                    uv="metro/roda")
            xa, xb = sorted((s * (tr.MEIA_BITOLA + 1), s * (tr.MEIA_BITOLA + 3)))
            tr.cubo(m, f"mancal_{lado}{i}", (xa, RAIO - 2, z - 2), (xb, RAIO + 2, z + 2), tr.TRUQUE, None, "rodas", uv="metro/mancal")
        tr.cubo(m, f"eixo_{i}", (-tr.MEIA_BITOLA + 1, RAIO - 1, z - 1), (tr.MEIA_BITOLA - 1, RAIO + 1, z + 1), "chassi", None, "rodas", uv="metro/eixo")


def acessorios(m):
    """Os acessórios (ver o começo do arquivo): o giroflex, o guindaste dobrado e as cargas, cada uma no canto dela da plataforma."""
    preto = tr.PRETO
    # o giroflex âmbar no teto da cabine
    m.grupo("extra_giroflex", (0, Y_TETO, -33))
    tr.cubo(m, "giroflex_base", (-3, Y_TETO, -36), (3, Y_TETO + 1, -30), preto, None, "extra_giroflex")
    tr.cubo(m, "giroflex", (-2, Y_TETO + 1, -35), (2, Y_TETO + 4, -31), "luz:C07A26", None, "extra_giroflex")
    # o guindaste dobrado: a base na plataforma logo atrás da cabine, a coluna, o braço deitado para trás por cima da carga e o gancho preso
    m.grupo("extra_guindaste", (0, Y_PISO, -14))
    tr.cubo(m, "guindaste_base", (-5, Y_PISO, -18), (5, Y_PISO + 2, -10), preto, {"b": "nada"}, "extra_guindaste")
    tr.cubo(m, "guindaste_coluna", (-3, Y_PISO + 2, -17), (3, 30, -11), "pintura", None, "extra_guindaste", uv="metro/coluna")
    tr.cubo(m, "guindaste_braco", (-2, 30, -16), (2, 33, 26), "pintura", None, "extra_guindaste", uv="metro/braco")
    tr.cubo(m, "guindaste_ponta", (-1.5, 30.5, 26), (1.5, 32.5, 32), "aco", None, "extra_guindaste", uv="metro/ponta")
    tr.cubo(m, "guindaste_gancho", (-1, 27, 29), (1, 30.5, 31), "aco_escuro", None, "extra_guindaste")
    tr.cubo(m, "guindaste_cilindro", (-1, 22, -11), (1, 30, -9), "aco", None, "extra_guindaste")
    # os trilhos na metade esquerda: três travessas de madeira e os três trilhos deitados nelas
    m.grupo("extra_carga_trilhos", (-8, Y_PISO, 14))
    for k, z in enumerate((-2, 16, 32)):
        tr.cubo(m, f"trilhos_travessa_{k}", (-15, Y_PISO, z), (-1.5, Y_PISO + 1.5, z + 3), "madeira_de_pallet", {"b": "nada"}, "extra_carga_trilhos",
                uv="metro/travessa")
    for k, x in enumerate((-13.5, -9, -4.5)):
        tr.cubo(m, f"trilhos_boleto_{k}", (x, Y_PISO + 1.5, -5), (x + 2.5, Y_PISO + 4.5, 37), "aco", None, "extra_carga_trilhos", uv="metro/boleto")
    # os dormentes de concreto ao comprido na metade direita: duas camadas de três, os calços de madeira entre elas
    m.grupo("extra_carga_dormentes", (8, Y_PISO, 14))
    for camada, y in enumerate((Y_PISO, Y_PISO + 4.5)):
        for k, x in enumerate((2, 6.5, 11)):
            tr.cubo(m, f"dormentes_{camada}{k}", (x, y, -4), (x + 3.5, y + 3, 36), "tecido:8E8C86", {"b": "nada"} if camada == 0 else None,
                    "extra_carga_dormentes", uv="metro/dormente")
    for k, z in enumerate((2, 26)):
        tr.cubo(m, f"dormentes_calco_{k}", (2, Y_PISO + 3, z), (14.5, Y_PISO + 4.5, z + 3), "madeira_de_pallet", None, "extra_carga_dormentes",
                uv="metro/calco")
    # a bobina de cabo no meio: o carretel de madeira de pé (os dois discos e o miolo), o cabo preto enrolado, o calço embaixo
    m.grupo("extra_carga_bobina", (0, Y_PISO, 12))
    for k, x in enumerate((-9, 6)):
        tr.cubo(m, f"bobina_disco_{k}", (x, Y_PISO + 1, 4), (x + 3, Y_PISO + 17, 20), "madeira_de_pallet", {"l": "aro_lado", "o": "aro_lado"},
                "extra_carga_bobina", uv="metro/disco")
    tr.cubo(m, "bobina_cabo", (-6, Y_PISO + 3.5, 6.5), (6, Y_PISO + 14.5, 17.5), "borracha", None, "extra_carga_bobina", uv="metro/cabo")
    tr.cubo(m, "bobina_calco", (-11, Y_PISO, 9), (11, Y_PISO + 1, 15), "madeira_de_pallet", {"b": "nada"}, "extra_carga_bobina", uv="metro/calco_b")
    # as caixas de ferramentas e os galões junto da guarda de trás
    m.grupo("extra_caixas", (0, Y_PISO, 40))
    tr.cubo(m, "caixas_ferramentas_e", (-15, Y_PISO, 38), (-5, Y_PISO + 6, 44 - F), "cor:3E5A7E", {"b": "nada"}, "extra_caixas", uv="metro/caixa")
    tr.cubo(m, "caixas_tampa_e", (-15.5, Y_PISO + 6, 37.5), (-4.5, Y_PISO + 7, 44 - F), "cor:3E5A7E", None, "extra_caixas", uv="metro/tampa")
    tr.cubo(m, "caixas_ferramentas_d", (6, Y_PISO, 39), (14, Y_PISO + 5, 44 - F), "cor:9A3A2E", {"b": "nada"}, "extra_caixas", uv="metro/caixa_d")
    for k, x in enumerate((-2.5, 1.5)):
        tr.cubo(m, f"caixas_galao_{k}", (x, Y_PISO, 39), (x + 3, Y_PISO + 7, 43), "cor:B8A040", {"b": "nada"}, "extra_caixas", uv="metro/galao")
    # os cones na via: o de pé da frente, o deitado ao lado dele e o de pé de trás (o desenho do cone da 4R: a base preta, o corpo laranja, a
    # faixa branca, a ponta), entre os trilhos, em cima dos dormentes
    cone_de_pe(m, "extra_cone_frente", *CONE_FRENTE)
    cone_deitado(m, "extra_cone_frente_caido", *CONE_CAIDO)
    cone_de_pe(m, "extra_cone_tras", *CONE_TRAS)


LARANJA = "tecido:C8601E"
BRANCO = "tecido:D8D6CE"
BORRACHA_DO_CONE = "tecido:2E2C2A"


def cone_de_pe(m, g, cx, cz):
    """O cone de pé com o meio em (cx, cz), o pé em Y_DORMENTE (os andares de baixo para cima: o de cima em cima do de baixo)."""
    m.grupo(g, (cx, Y_DORMENTE, cz))
    y = Y_DORMENTE
    andares = ((5, 1, BORRACHA_DO_CONE), (4, 3, LARANJA), (3, 3, BRANCO), (2, 3, LARANJA), (1, 2, LARANJA))
    for k, (meia, alto, mat) in enumerate(andares):
        tr.cubo(m, f"{g[6:]}_{k}", (cx - meia, y, cz - meia), (cx + meia, y + alto, cz + meia), mat, {"b": "nada"} if k else None, g,
                uv=f"metro/cone_{k}")
        y += alto


def cone_deitado(m, g, bx, cz):
    """O cone deitado no chão, a base em x = bx e a ponta para +x (a base de pé encosta no chão; os andares sobem 1 px cada, como o tombado da
    4R)."""
    m.grupo(g, (bx + 6, Y_DORMENTE, cz))
    x = bx
    andares = ((5, 1, BORRACHA_DO_CONE), (4, 3, LARANJA), (3, 3, BRANCO), (2, 3, LARANJA), (1, 2, LARANJA))
    for k, (meia, comprido, mat) in enumerate(andares):
        y0 = Y_DORMENTE + 5 - meia
        tr.cubo(m, f"{g[6:]}_{k}", (x, y0, cz - meia), (x + comprido, y0 + 2 * meia, cz + meia), mat, {"o": "nada"} if k else None, g,
                uv=f"metro/cone_deitado_{k}")
        x += comprido


def modelo():
    m = tr.gc.Modelo("auto_de_linha_do_metro", lado=256)
    tr.preparar(m, tr.TREM, vidro=True)
    preto = tr.PRETO
    # o quadro, o piso e os para-choques com as faixas de alerta
    for lado, s, _ in tr.lados():
        tr.painel(m, "quadro", s * W, 5, Y_PISO, Z0 + 2, Z1 - 2, preto, lado, passo=92, zona=None, uv="metro/quadro")
    tr.chapa(m, "piso", -W, W, Y_PISO, Z0 + 2, Z1 - 2, "cor:4A4440", passo=92)
    for z, s, nome in ((Z0, -1, "f"), (Z1, 1, "t")):
        za, zb = sorted((z, z - s * 2))
        tr.cubo(m, f"para_choque_{nome}", (-W, 5, za), (W, 11, zb), tr.ALERTA, uv="metro/para_choque")
    # debaixo do piso, entre os rodeiros: o tanque e a caixa das baterias (por dentro do quadro, longe das rodas)
    tr.cubo(m, "tanque", (2, 6, -20), (9, 11.5, -4), preto, {"c": "nada"}, uv="metro/tanque")
    tr.cubo(m, "baterias", (-9, 6, 4), (-2, 11.5, 20), preto, {"c": "nada"}, uv="metro/baterias")
    # os faróis na frente da cabine
    for lado, sx, _ in tr.lados():
        xa, xb = sorted((sx * 9, sx * 14))
        za, zb = sorted((CAB[0], CAB[0] - 0.4))
        tr.cubo(m, f"farol_{lado}", (xa, 15, za), (xb, 18, zb), "farol", uv="metro/farol")
    cabine(m)
    plataforma(m)
    rodeiros(m)
    acessorios(m)
    tr.gc.grupos_vazios(m, "porta_malas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
