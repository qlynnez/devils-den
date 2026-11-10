# -*- coding: utf-8 -*-
"""AJUDA das PERSIANAS DOS BOMBEIROS (a decoração parte 3, a onda 4, a frente 4C, 05/11/2026; a lista §3.2, `persianas_abertas`, EM 37, e a
`frota_dos_bombeiros`, EM 35: o auto-resgate): os compartimentos de lado do caminhão de bombeiro (bombeiro.py) e do auto-resgate
(auto_resgate.py), cada um com a PERSIANA de alumínio que levanta. O "_" do nome: o gerador não lê este arquivo como um veículo.

- A PERSIANA FECHADA de cada compartimento fica no grupo "falta_k" (a peça que falta da BASE 9, Mecanismo.Base9: o bit k esconde a parte):
  aberta é a persiana escondida. Os de antes saem com a base 9 vazia (todas fechadas). Os k: os da esquerda primeiro (0 a n-1, da frente
  para trás), depois os da direita (n a 2n-1).
- POR DENTRO de cada compartimento (sempre no modelo, escondido atrás da persiana fechada: a peça aberta tem o lado de dentro, a lição
  o-decalque-no-ar): o fundo, o piso, o teto, as divisórias (atrás dos montantes), a prateleira do meio e a CAIXA DO ROLO no alto (a
  persiana enrolada: a faixa de alumínio que se vê com ela aberta), tudo de alumínio; nada a menos de 0,3 px de outra face pintada no mesmo
  plano (a lição duas-faces-no-mesmo-plano-piscam): a caixa do rolo fica 0,3 px atrás da persiana.
- A CARGA (o acessório "<nome>_carga": o cheio; sem ele, o vazio, saqueado): os rolos de mangueira de lona bege, os cilindros do EPR, as
  ferramentas amarelas e as caixas, no piso e na prateleira de cada compartimento; a fechada a esconde.
As medidas em px, as convenções do lab/gera_carros.py (a frente em -z, a direita em +x, o chão em y = 0).
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
if os.path.dirname(_AQUI) not in sys.path:
    sys.path.insert(0, os.path.dirname(_AQUI))
import gera_carros as gc  # noqa: E402

# o quanto o compartimento entra no corpo (px, da face de dentro da persiana até o fundo)
FUNDO = 8
# a folga das peças de dentro para o plano da persiana (a lição das faces no mesmo plano)
FOLGA = 0.3
LONA = "rolo_lona"          # a lona bege das mangueiras (o rolo: os anéis nas faces de lado; gera_carros._rolo_lona)
CILINDRO = "cor:C8C2B0"     # o cilindro do EPR (o aço pintado claro)
FERRAMENTA = "cor:C8A030"   # as ferramentas hidráulicas amarelas
CAIXA = "cor:5A5E62"        # as caixas de ferramenta


def compartimentos(m, meio, y0, y1, trechos, zona_de, persiana="persiana", primeiro=0, carga=None):
    """Os compartimentos dos dois lados: 'trechos' é a lista dos (z0, z1) de cada um (da frente para trás; o vão entre as persianas é o
    montante, do modelo), ou (z0, z1, zi) quando o de dentro acaba antes, em zi (o compartimento de trás do bombeiro: o painel da bomba);
    a persiana de 1 px no plano do lado (x = -meio e x = meio - 1), de y0 a y1, no grupo "falta_k"; por dentro, o compartimento; 'carga'
    o nome do acessório da carga (None: sem). 'zona_de(z0)' dá a zona do amassado da persiana. Devolve os k."""
    n = len(trechos)
    ks = []
    if carga:
        m.grupo(f"extra_{carga}", (0, 0, 0))
    for li, (ld, x, interno, sinal) in enumerate((("e", -meio, "l", -1), ("d", meio - 1, "o", 1))):
        for i, tr in enumerate(trechos):
            z0, z1 = tr[0], tr[1]
            zi = tr[2] if len(tr) > 2 else z1
            k = primeiro + li * n + i
            ks.append(k)
            g = f"falta_{k}"
            m.grupo(g, (0, 0, 0))
            zona = zona_de(z0)
            z = f"lado_{ld}" if zona is True else zona
            gc.seg(m, f"persiana_fechada_{ld}{i}", (x, y0, z0), (x + 1, y1, z1), persiana, {interno: "aluminio"}, g, passo=16, zona=z)
            dentro(m, ld, sinal, meio, y0, y1, z0, zi, i, fecha_atras=(zi == z1))
            if carga:
                carregar(m, f"extra_{carga}", ld, sinal, meio, y0, y1, z0, zi, i)
    return ks


def _x(sinal, meio, a, b):
    """O intervalo de x (de, até) de a a b px para dentro da face de dentro da persiana (a face em sinal x (meio - 1))."""
    face = sinal * (meio - 1)
    xa = face - sinal * a
    xb = face - sinal * b
    return min(xa, xb), max(xa, xb)


def dentro(m, ld, sinal, meio, y0, y1, z0, z1, i, fecha_atras=True):
    """O compartimento por dentro: o fundo, o piso, o teto, as duas divisórias, a prateleira do meio e a caixa do rolo (a persiana enrolada
    no alto). As faces que encostam umas nas outras ficam de costas (dois sólidos encostados não brigam)."""
    xa, xb = _x(sinal, meio, 0, FUNDO)
    face_fundo = "o" if sinal < 0 else "l"
    nada = {f: "nada" for f in "nslocb"}
    # o fundo (a parede do tanque d'água): a face para o compartimento de alumínio
    fx = _x(sinal, meio, FUNDO, FUNDO + 1)
    m.cubo(f"comp_fundo_{ld}{i}", (fx[0], y0, z0), (fx[1], y1, z1), "aluminio", faces={**nada, face_fundo: "aluminio"})
    # o piso e o teto (as faces de cima e de baixo à vista; a do lado de fora fica 0,3 px atrás da persiana)
    pa, pb = _x(sinal, meio, FOLGA, FUNDO)
    m.cubo(f"comp_piso_{ld}{i}", (pa, y0 - 1, z0), (pb, y0, z1), "aluminio", faces={**nada, "c": "aluminio"})
    m.cubo(f"comp_teto_{ld}{i}", (pa, y1, z0), (pb, y1 + 1, z1), "aluminio", faces={**nada, "b": "aluminio"})
    # as divisórias (as paredes das pontas do compartimento)
    for k, (za, zb) in enumerate(((z0 - 1, z0), (z1, z1 + 1))):
        if k == 1 and not fecha_atras:
            # o de dentro acaba numa peça de antes (o painel da bomba do bombeiro): ela é a parede do fim
            continue
        m.cubo(f"comp_divisa_{ld}{i}{k}", (pa, y0, za), (pb, y1, zb), "aluminio", faces={**nada, ("s" if k == 0 else "n"): "aluminio"})
    # a prateleira do meio (1 px), presa no fundo e nas divisórias
    ym = (y0 + y1) // 2
    m.cubo(f"comp_prateleira_{ld}{i}", (pa, ym, z0), (pb, ym + 1, z1), "aluminio", faces={**nada, "c": "aluminio", "b": "aluminio",
                                                                                          ("o" if sinal < 0 else "l"): "aluminio"})
    # a caixa do rolo: a persiana enrolada no alto, 3 px de alto, presa no teto (a face de fora a 0,3 px atrás da persiana)
    ra, rb = _x(sinal, meio, FOLGA, 2.5)
    m.cubo(f"comp_rolo_{ld}{i}", (ra, y1 - 3, z0), (rb, y1, z1), "persiana", faces={**nada, ("o" if sinal < 0 else "l"): "persiana",
                                                                                     "b": "aluminio"})


def carregar(m, grupo, ld, sinal, meio, y0, y1, z0, z1, i):
    """A carga do compartimento (o cheio): no piso, os rolos de mangueira deitados (ou as ferramentas amarelas); na prateleira, os
    cilindros do EPR de pé (ou as caixas). Cada compartimento tem a sua arrumação (o índice muda a ordem: nada com cara de padrão)."""
    ym = (y0 + y1) // 2
    comp = z1 - z0
    # no piso: os rolos (6 px de diâmetro, a face redonda para fora) ou as ferramentas
    if i % 2 == 0:
        n = max(1, int(comp // 7))
        for k in range(n):
            za = z0 + 1 + k * 7
            if za + 6 > z1 - 0.5:
                break
            xa, xb = _x(sinal, meio, 1.2, 4.2)
            m.cubo(f"carga_rolo_{ld}{i}{k}", (xa, y0, za + 1), (xb, y0 + 6, za + 5), LONA, grupo=grupo)
            # a cruz do rolo redondo: a de pé 0,2 px mais estreita (as faces de lado no plano da outra piscavam)
            m.cubo(f"carga_rolo_b_{ld}{i}{k}", (xa + 0.2, y0 + 1, za), (xb - 0.2, y0 + 5, za + 6), LONA, grupo=grupo)
            # o segundo rolo, atrás do primeiro (encostado de costas)
            xc, xd = _x(sinal, meio, 4.2, 7.2)
            m.cubo(f"carga_rolo_c_{ld}{i}{k}", (xc, y0, za + 1), (xd, y0 + 6, za + 5), LONA, grupo=grupo)
    else:
        xa, xb = _x(sinal, meio, 1.5, 6.5)
        m.cubo(f"carga_ferramenta_{ld}{i}", (xa, y0, z0 + 2), (xb, y0 + 4, z0 + 2 + min(10, comp - 4)), FERRAMENTA, grupo=grupo)
        xa, xb = _x(sinal, meio, 2, 5)
        m.cubo(f"carga_ferramenta_b_{ld}{i}", (xa, y0, z0 + 3 + min(10, comp - 4)), (xb, y0 + 7, z0 + 6 + min(10, comp - 4)), FERRAMENTA,
               grupo=grupo)
    # na prateleira: os cilindros de pé (3 x 3 px, até 2 px do teto) ou as caixas
    alto = y1 - 1 - (ym + 1)
    if i % 2 == 0:
        xa, xb = _x(sinal, meio, 1.5, 6.5)
        m.cubo(f"carga_caixa_{ld}{i}", (xa, ym + 1, z0 + 2), (xb, ym + 1 + min(5, alto), z0 + 2 + min(8, comp - 4)), CAIXA, grupo=grupo)
    else:
        n = max(1, int((comp - 2) // 4))
        for k in range(min(n, 4)):
            za = z0 + 1.5 + k * 4
            xa, xb = _x(sinal, meio, 2, 5)
            topo = ym + 1 + min(8, alto - 2)
            m.cubo(f"carga_cilindro_{ld}{i}{k}", (xa, ym + 1, za), (xb, topo, za + 3), CILINDRO, grupo=grupo)
            m.cubo(f"carga_valvula_{ld}{i}{k}", (xa + 0.5, topo, za + 0.5), (xb - 0.5, topo + 1, za + 2.5), "cor:2A2A2A", grupo=grupo)
