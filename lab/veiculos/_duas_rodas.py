# -*- coding: utf-8 -*-
"""AJUDAS da moto e da bicicleta (lab/veiculos/moto.py e bicicleta.py; a medida serve também à picape dupla).
O nome começa com "_": o gerador (lab/gera_carros.py, tipos_de_lab_veiculos) não lê este arquivo como um
veículo.

- roda(): a RODA REDONDA. As duas faces de lado são planos (espessura 0) com o material dos raios
  ("roda_raios": o anel do pneu, o aro, 8 raios e o cubo, transparente entre os raios e fora do círculo), e a
  banda de rodagem é um octógono de cubos (o pneu de cima, de baixo, da frente, de trás e os quatro cantos), com
  os lados "nada" (quem pinta o lado são os planos). Vista de lado, a roda é o círculo vazado; de cima, de
  frente e de três quartos, a banda é redonda (a caixa inteira, como a dos carros, mostraria os cantos).
- tubo(): um TUBO reto de um ponto a outro no plano do lado (y, z): um cubo comprido num grupo próprio, girado
  em X em volta do ponto de partida (o jogo lê a rotação dos grupos: ModeloDoCarro). Todos os tamanhos são
  inteiros (o jogo calcula a caixa de UV com o tamanho exato: ModelPart.Cube no 1.20.1).
- medir(): a CAIXA, o PERFIL e a SEÇÃO de um modelo, já com as rotações dos grupos (a mesma conta do jogo, a de
  lab/previa_carros.py), para conferir o META. Rodar um arquivo de veículo sozinho imprime a medida.
"""
import math
import os
import sys

LAB = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
if LAB not in sys.path:
    sys.path.insert(0, LAB)
import gera_carros as gc  # noqa: E402


def roda(m, nome, z, raio, largura, grupo, lado="roda_raios", banda="pneu", y=None, raio_lado=None):
    """Uma roda de 'raio' px (o meio em y = raio, encostada no chão, ou em 'y'), 'largura' px de banda, centrada
    em x = 0 e no eixo 'z', no 'grupo' ("rodas" ou "aros"). 'raio' inteiro ou meio (5, 4,5, 3,5): os cantos do
    octógono têm 2 px (raio >= 4,5) ou 1 px. 'raio_lado': o meio tamanho dos planos dos lados, se outro (o aro
    sem o pneu: o "aro_raios" desenha o aro 1 px para dentro da borda do plano, então o plano tem 1 px a mais)."""
    yc = raio if y is None else y
    k = 2 if raio >= 4.5 else 1                 # o lado do degrau de cada canto
    a = raio - 1 - k                            # a meia largura da banda de cima (e da de baixo)
    w = largura / 2
    rl = raio_lado or raio
    nada = {"l": "nada", "o": "nada"}
    # os dois planos dos lados (o círculo com os raios), um em cada face do pneu
    for ld, x in (("e", -w), ("d", w)):
        m.cubo(f"{nome}_lado_{ld}", (x, yc - rl, z - rl), (x, yc + rl, z + rl), lado, grupo=grupo)
    # a banda: em cima e embaixo, na frente e atrás, e os quatro degraus dos cantos
    m.cubo(f"{nome}_banda_b", (-w, yc - raio, z - a), (w, yc - raio + 1, z + a), banda, faces=nada, grupo=grupo)
    m.cubo(f"{nome}_banda_c", (-w, yc + raio - 1, z - a), (w, yc + raio, z + a), banda, faces=nada, grupo=grupo)
    m.cubo(f"{nome}_banda_f", (-w, yc - a, z - raio), (w, yc + a, z - raio + 1), banda, faces=nada, grupo=grupo)
    m.cubo(f"{nome}_banda_t", (-w, yc - a, z + raio - 1), (w, yc + a, z + raio), banda, faces=nada, grupo=grupo)
    for sz, nz in ((-1, "f"), (1, "t")):
        for sy, ny in ((-1, "b"), (1, "c")):
            z0, z1 = sorted((z + sz * a, z + sz * (a + k)))
            y0, y1 = sorted((yc + sy * a, yc + sy * (a + k)))
            m.cubo(f"{nome}_canto_{ny}{nz}", (-w, y0, z0), (w, y1, z1), banda, faces=nada, grupo=grupo)


def tubo(m, nome, de, ate, xs, material="pintura", pai="carro", faces=None, comprimento=None):
    """Um tubo reto (1 px de grossura em z) de 'de' a 'ate' ((y, z), px), num grupo novo 'nome' com o pivô em 'de'
    e a rotação em X que leva o eixo +Y do cubo até a direção pedida. 'xs': os trechos em x de cada tubo do
    grupo ((x0, x1), um por perna: o garfo e os tirantes têm dois). O comprimento é o inteiro mais perto da
    distância (ou 'comprimento'); devolve o ponto onde o tubo termina de fato."""
    dy, dz = ate[0] - de[0], ate[1] - de[1]
    n = comprimento or max(1, round(math.hypot(dy, dz)))
    ang = math.degrees(math.atan2(dz, dy))
    xm = (xs[0][0] + xs[0][1]) / 2 if len(xs) == 1 else 0
    m.grupo(nome, (xm, de[0], de[1]), pai=pai, rotacao=(round(ang, 2), 0, 0))
    for i, (x0, x1) in enumerate(xs):
        m.cubo(f"{nome}_{i}" if len(xs) > 1 else nome, (x0, de[0], de[1] - 0.5), (x1, de[0] + n, de[1] + 0.5), material,
               faces=faces, grupo=nome)
    r = math.radians(ang)
    return (de[0] + n * math.cos(r), de[1] + n * math.sin(r))


# ------------------------------------------------------------------------------------------- a medida


def _vertices(m, ocultos):
    """Os cantos de cada cubo visível no espaço do gerador, com as rotações dos grupos (a conta do jogo)."""
    import previa_carros as pc
    if not all("uv" in c for c in m.cubos):
        gc.empacotar(m)
    polis = pc.montar(m, {"ocultos": list(ocultos), "rotacoes": {}})
    return [p for _, pts, _ in polis for p in pts]


def _faces(m, ocultos):
    """Cada face visível: (z menor, z maior, y maior), no espaço do gerador."""
    import previa_carros as pc
    if not all("uv" in c for c in m.cubos):
        gc.empacotar(m)
    saida = []
    for _, pts, _ in pc.montar(m, {"ocultos": list(ocultos), "rotacoes": {}}):
        zs = [p[2] for p in pts]
        saida.append((min(zs), max(zs), max(p[1] for p in pts)))
    return saida


def casco(pontos):
    """O contorno convexo (no sentido anti-horário) de pontos (x, y)."""
    p = sorted(set(pontos))
    if len(p) <= 2:
        return p

    def giro(o, a, b):
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0])

    baixo, cima = [], []
    for q in p:
        while len(baixo) >= 2 and giro(baixo[-2], baixo[-1], q) <= 1e-9:
            baixo.pop()
        baixo.append(q)
    for q in reversed(p):
        while len(cima) >= 2 and giro(cima[-2], cima[-1], q) <= 1e-9:
            cima.pop()
        cima.append(q)
    return baixo[:-1] + cima[:-1]


def medir(m, perfil=None, extras=False, rodas=0):
    """A caixa (largura em x, comprimento em z, altura), a altura máxima em cada trecho do 'perfil' e a seção
    (o contorno convexo do corte de lado a lado, x e y em px, arredondado a 0,1). Sem os extras, por padrão, e
    com as rodas (0), os aros (1) ou nada (2)."""
    ocultos = set(g for g in m.grupos if g.startswith("extra_")) if not extras else set()
    ocultos |= {"aros"} if rodas == 0 else {"rodas"} if rodas == 1 else {"rodas", "aros"}
    vs = _vertices(m, ocultos)
    xs = [v[0] for v in vs]
    ys = [v[1] for v in vs]
    zs = [v[2] for v in vs]
    saida = {"x": (min(xs), max(xs)), "y": (min(ys), max(ys)), "z": (min(zs), max(zs)),
             "largura": max(xs) - min(xs), "comprimento": max(zs) - min(zs), "altura": max(ys)}
    if perfil:
        # a altura medida em cada trecho: a das faces que entram no trecho (não só encostam na divisa)
        faces = _faces(m, ocultos)

        def entra(z0, z1, a, b):
            return (a < z0 < b) if z1 - z0 < 1e-9 else min(z1, b) - max(z0, a) > 1e-6

        saida["perfil"] = [(a, b, h, max((y1 for z0, z1, y1 in faces if entra(z0, z1, a, b)), default=0)) for a, b, h in perfil]
    saida["secao"] = [(round(x, 1), round(y, 1)) for x, y in casco([(round(v[0], 3), round(v[1], 3)) for v in vs])]
    return saida


def assentos(secao):
    """As rolagens (graus, a positiva desce o lado direito, +X, como na Postura) em que cada aresta da seção fica
    deitada no chão, das arestas de baixo e dos lados: as poses em que o veículo para sozinho."""
    saida = []
    n = len(secao)
    for i in range(n):
        (x0, y0), (x1, y1) = secao[i], secao[(i + 1) % n]
        if abs(x1 - x0) < 1e-9 and abs(y1 - y0) < 1e-9:
            continue
        # a Postura gira a seção de r = -rolagem: y' = x sen r + y cos r; a aresta deita quando y'0 = y'1
        # (dois ângulos, meia volta um do outro: vale o que deixa a aresta EMBAIXO)
        for r in (math.atan2(-(y1 - y0), x1 - x0), math.atan2(-(y1 - y0), x1 - x0) + math.pi):
            c, s = math.cos(r), math.sin(r)
            ys = [x * s + y * c for x, y in secao]
            if abs(min(ys) - (x0 * s + y0 * c)) < 1e-6 and abs(min(ys) - (x1 * s + y1 * c)) < 1e-6:
                rol = (-math.degrees(r) + 180) % 360 - 180
                saida.append((round(rol, 1), (x0, y0), (x1, y1)))
    return sorted(saida)
