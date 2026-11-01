# -*- coding: utf-8 -*-
"""O VAGÃO DO METRÔ (M4A1c, os trens parados do metrô; o dono, 06/10/2026: "alguns trens parados"): o carro de passageiros
de aço, de caixa reta, com TRÊS PORTAS DE CORRER de cada lado, as janelas, a faixa da cor da linha e, nas pontas, a cabine
(o vagão da ponta do trem) ou a passagem para o vagão vizinho (o do meio). 208 x 46 x 60 px de caixa (13,0 x 2,875 x 3,75
m), 224 px de engate a engate (14,0 m). O chão do modelo (y = 0) é o TOPO DO TRILHO (lab/veiculos/_trem.py).

*** O VÃO DO VAGÃO *** (docs/arquitetura/11-o-metro.md, "O vão do vagão")
A meia largura é 23 px (1,4375 do eixo da via: o vão é ±1,45, a 0,0625 da borda da plataforma) e o alto, 60 px acima do
topo do trilho: na cota mais alta (o topo do trilho em Y + 1,06), o teto do vagão fica em Y + 4,81, abaixo da luminária
velha do túnel raso (Y + 5,69) e do teto (Y + 6). O piso fica a 20 px do trilho (o piso do vagão da ferrovia, 1,25: a
plataforma fica 1 px acima). Em TODAS as formas amassadas o desenho fica nos 23 px de lado (os lados 0,3 px para dentro dos
cantos: a tinta raspada, um adesivo, fica no plano dos cantos; a cornija não amassa); só o vinco do teto leve (um adesivo
em cima da chapa) passa 0,3 px do alto, e a trava do lugar (VagoesDoMetro.PELE) conta com ele. O CarrosTest confere.

*** AS PEÇAS ***
- a caixa: os lados em planos (a faixa de baixo canelada, a FAIXA DA COR em 24 a 27 px, que é a pintura 2: o jogo tinge com
  a cor da linha, Pinturas.doMetro), as janelas (o vidro do jogo: inteiro, trincado ou sem), os quatro cantos, a cornija e o
  teto com as juntas; a saia preta, o fundo, as caixas de equipamento entre os truques e os dois truques (o pião no fundo);
- dentro (aparece pelas janelas quebradas e pelas portas abertas): o piso, os bancos ao longo dos lados, os balaústres;
- as PORTAS (três de cada lado, a folha de 20 px com a janela e a faixa): cada uma é um acessório, um de três estados — a
  folha fechada no vão ("porta_<lado><i>"), meio aberta, corrida 10 px para dentro do bolso da parede ("meia_<lado><i>"), ou
  caída, deitada no piso do vagão, de través no vão ("caida_<lado><i>"); sem nenhum dos três, o vão aberto (a folha corrida
  inteira para dentro do bolso, ou levada). O lugar sorteia o estado de cada porta (VagoesDoMetro): nenhum detalhe em todos;
- as PONTAS: a de trás (+z) é sempre a passagem (a porta de intercomunicação com a janelinha e o fole de borracha); a da
  frente é um acessório de dois: a CABINE ("cabine": o para-brisa largo, a caixa do letreiro apagada, sem letra, os faróis,
  as lanternas, o console, a poltrona e a divisória com a porta) ou a passagem ("testa"). O vagão da cauda é o da cabine
  virado (o rumo + 180).
Os amassados: os lados (a caixa, as janelas e as folhas fechadas) e o teto leve (os de trem). Sem número, sem letreiro, sem
logotipo. As cores: a pintura 1 é a do aço (o inox desbotado, o branco, o creme; Pinturas.doMetro); a 2, a da linha.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

M = tr.MEIO                  # 23 px: a meia largura (o vão do vagão: ±1,45 bloco do eixo da via)
Z0, Z1 = -104, 104           # as cabeceiras (os cantos)
ZP = 102                     # o plano das pontas (a testa, a cabine): 2 px para dentro dos cantos
Y_SAIA = 12                  # o pé da saia preta
Y_FUNDO = 14                 # o fundo (a chapa de baixo: o pião dos truques encosta nele)
Y_PISO = tr.Y_PISO           # 20 px: o piso do vagão
Y_FAIXA = (24, 27)           # a faixa da cor da linha
Y_JANELA = (30, 47)
Y_PORTA = 50                 # o alto do vão da porta
Y_LADO = 57                  # o alto dos lados (a cornija vai de 57 a 60)
Y_TETO = 60
CORNIJA = 3                  # a largura da cornija (x de M - 3 a M)
# o plano dos lados: a FOLGA (0,3 px) para dentro dos cantos e da cornija. A tinta raspada (lado_e_4, lado_d_4) é um adesivo
# a 0,3 px da chapa: com a chapa em M, ele passava da caixa (23,3 px); assim, fica nos 23 px dela (o vão do metrô)
X_LADO = M - tr.FOLGA
TRUQUES = (-74, 74)
PORTAS = (-58, 0, 58)        # o meio de cada vão de porta (20 px)
MEIA_PORTA = 10
BOLSO = 19                   # o bolso da parede atrás de cada porta (para onde a folha corre: +z)
JANELAS = ((-99, -87), (-84, -71), (-26, -13), (32, 45), (90, 99))
X_FOLHA = M - 1              # o plano da folha: 1 px para dentro do lado
X_VIDRO = M - 0.5            # o plano das janelas
PRETO = tr.PRETO
BORRACHA = "cor:262422"      # o fole da passagem e a guarnição das janelas
AMARELO = "cor:B8A040"       # os balaústres

META = {
    "tipo": "VAGAO_DO_METRO",
    "categoria": "TREM",
    "comprimento": 208,
    "largura": 46,
    "passo": 224,
    "truque": TRUQUES[1],
    "raio": tr.RAIO_VAGAO,
    "portas": 0,
    "abertura": 0.0,
    "massa": 32.0,
    "eixoFrente": TRUQUES[0],
    "eixoTras": TRUQUES[1],
    "fundoSemRodas": 6,
    "perfil": [[Z0, Z1, Y_TETO]],
    # as chances dos acessórios são as da prévia e da ficha sem o lugar: o lugar (VagoesDoMetro) sorteia cada um
    "extras": {"cabine": 0.0, "testa": 1.0, **{f"porta_{l}{i}": 1.0 for l in "ed" for i in range(3)},
               **{f"meia_{l}{i}": 0.0 for l in "ed" for i in range(3)}, **{f"caida_{l}{i}": 0.0 for l in "ed" for i in range(3)}},
    "amassa": True,
}


def _aberturas():
    """Os vãos do lado ao longo de z: as janelas (de Y_JANELA) e as portas (de Y_PISO a Y_PORTA)."""
    portas = [(c - MEIA_PORTA, c + MEIA_PORTA) for c in PORTAS]
    return portas, list(JANELAS)


def _tiras(z0, z1, buracos):
    """Os pedaços de [z0, z1] fora dos buracos (ordenados)."""
    pedacos = []
    a = z0
    for b0, b1 in sorted(buracos):
        if b0 > a:
            pedacos.append((a, b0))
        a = max(a, b1)
    if a < z1:
        pedacos.append((a, z1))
    return pedacos


def lados(m):
    """Os dois lados: a saia, as faixas de chapa (a canelada de baixo, a da cor, a de cima) e os montantes entre os vãos, em
    planos de uma face pintada (_trem.painel); as janelas (o vidro) e a guarnição; os bolsos das portas são parede."""
    portas, janelas = _aberturas()
    za, zb = -ZP, ZP
    for lado, s, zona in tr.lados():
        x = s * X_LADO
        tr.painel(m, "saia", x, Y_SAIA, 16, za, zb, PRETO, lado, passo=102, zona=None, uv="metro/saia")
        tr.painel(m, "chapa_baixo", x, 16, Y_PISO, za, zb, "juntas:4", lado, passo=102, uv="metro/chapa_baixo")
        # de Y_PISO a Y_PORTA, os vãos das portas cortam as faixas; nas janelas, só de Y_JANELA a Y_JANELA[1]
        faixas = ((Y_PISO, Y_FAIXA[0], "juntas:4", "canelada"), (Y_FAIXA[0], Y_FAIXA[1], "pintura2", "faixa"),
                  (Y_FAIXA[1], Y_JANELA[0], "pintura", "cinta"), (Y_JANELA[1], Y_PORTA, "pintura", "verga"))
        for y0, y1, mat, nome in faixas:
            for k, (a, b) in enumerate(_tiras(za, zb, portas)):
                tr.painel(m, f"{nome}{k}", x, y0, y1, a, b, mat, lado, passo=64, uv=f"metro/{nome}{k}")
        for k, (a, b) in enumerate(_tiras(za, zb, portas + janelas)):
            tr.painel(m, f"montante{k}", x, Y_JANELA[0], Y_JANELA[1], a, b, "pintura", lado, passo=64, uv=f"metro/montante{k}")
        tr.painel(m, "chapa_cima", x, Y_PORTA, Y_LADO, za, zb, "pintura", lado, passo=102, uv="metro/chapa_cima")
        # as janelas: o vidro meio px para dentro (o plano do jogo), com a guarnição de borracha embaixo (o peitoril)
        for k, (a, b) in enumerate(janelas):
            tr.cubo(m, f"janela_{lado}{k}", (s * X_VIDRO, Y_JANELA[0], a), (s * X_VIDRO, Y_JANELA[1], b), "vidro", zona=zona,
                    uv=f"metro/janela{k}")
    # os quatro cantos (fecham a ponta dos lados e das testas, 2 px para dentro)
    for k, (sx, sz) in enumerate(((-1, -1), (1, -1), (-1, 1), (1, 1))):
        xa, xb = sorted((sx * M, sx * (M - 2)))
        za2, zb2 = sorted((sz * Z1, sz * ZP))
        tr.cubo(m, f"canto_{k}", (xa, Y_SAIA, za2), (xb, Y_LADO, zb2), "pintura", {"b": "nada"}, uv="metro/canto")


def teto(m):
    """A cornija dos dois lados (o topo do lado, de 57 a 60) e o teto em chapa com as juntas, de canto a canto. Só a chapa
    amassa (o teto leve: o meio desce 1 px); a cornija fica no lugar. Na zona do teto, ela girava em volta da beira de fora
    e o pé dela saía 1 px do lado (24 px: passava da caixa da colisão e do vão do metrô; ⛑ 07/10/2026, a revisão)."""
    for lado, s, zona in tr.lados():
        xa, xb = sorted((s * M, s * (M - CORNIJA)))
        dentro = "l" if s < 0 else "o"
        tr.seg(m, f"cornija_{lado}", (xa, Y_LADO, Z0), (xb, Y_TETO, Z1), "pintura", {dentro: "interior", "b": "interior"}, passo=104,
               zona=None, uv="metro/cornija")
    tr.chapa(m, "teto", -(M - CORNIJA), M - CORNIJA, Y_TETO, Z0, Z1, "juntas:13", passo=104, zona="teto", uv="metro/teto")


def estrado(m):
    """O fundo, as caixas de equipamento entre os truques, os truques e os engates."""
    # o fundo a FOLGA acima do pião dos truques (no plano dele, o topo do pião brigava)
    tr.chapa(m, "fundo", -M, M, Y_FUNDO + tr.FOLGA, Z0 + 2, Z1 - 2, PRETO, passo=104, uv="metro/fundo")
    for k, (a, b) in enumerate(((-50, -18), (18, 50))):
        tr.cubo(m, f"equipamento_{k}", (-17, 6, a), (17, Y_FUNDO, b), PRETO, {"c": "nada"}, uv="metro/equipamento")
    for k, (a, b) in enumerate(((-12, -6), (6, 12))):
        tr.cubo(m, f"reservatorio_{k}", (-13, 9, a), (13, Y_FUNDO, b), "cor:5A5A56", {"c": "nada"}, uv="metro/reservatorio")
    for k, zc in enumerate(TRUQUES):
        tr.truque(m, k, zc, tr.EIXOS_VAGAO, tr.RAIO_VAGAO, y_topo=Y_FUNDO)
    tr.engates(m, Z0, Z1)


def dentro(m):
    """O piso, os bancos ao longo dos lados (entre as portas) e os balaústres na beira de cada vão."""
    tr.chapa(m, "piso", -(M - 0.5), M - 0.5, Y_PISO, -ZP, ZP, "interior", passo=102, uv="metro/piso")
    trechos = ((-84, -70), (-46, -12), (12, 46), (70, 100))
    for lado, s, _ in tr.lados():
        for k, (a, b) in enumerate(trechos):
            xa, xb = sorted((s * (M - 1.5), s * (M - 7)))
            tr.cubo(m, f"banco_{lado}{k}", (xa, Y_PISO, a), (xb, Y_PISO + 7, b), "banco", {"b": "nada"}, uv=f"metro/banco{k}")
            xa, xb = sorted((s * (M - 1.5), s * (M - 3)))
            tr.cubo(m, f"encosto_{lado}{k}", (xa, Y_PISO + 7, a), (xb, Y_PISO + 15, b), "banco", None, uv=f"metro/encosto{k}")
        for k, c in enumerate(PORTAS):
            for j, z in enumerate((c - MEIA_PORTA - 2, c + MEIA_PORTA + 1)):
                xa, xb = sorted((s * (M - 5), s * (M - 6)))
                tr.cubo(m, f"balaustre_{lado}{k}{j}", (xa, Y_PISO, z), (xb, Y_LADO - 1, z + 1), AMARELO, {"b": "nada"}, uv="metro/balaustre")


def dentro_3c(m):
    """O VAGÃO POR DENTRO (a frente 3C, 31/10/2026; a linha `vagao_do_metro_por_dentro`, RU 28): QUATRO acessórios novos (o vagão já tinha 20, e
    nenhum acessório vai ao bit 24 ou acima: os bits da variante dos aviões), depois dos de antes (o bit é a ordem alfabética: "vagao_*" vem
    depois de "testa"), fora do sorteio (quem liga é o lugar: VagoesDoMetro3C); as variantes de dentro deles pelas PEÇAS QUE FALTAM da base 9:
    - "vagao_alcas": as ALÇAS de mão na barra do teto, penduradas ("falta_2" esconde) ou caídas no piso, jogadas para a frente ("falta_3"
      esconde), e os ASSENTOS PREFERENCIAIS perto das portas na cor 2 (a cor da linha), com o pictograma;
    - "vagao_anuncios": os ANÚNCIOS em cima das janelas (as 12 imagens do painel_de_anuncio da 1R), uns inteiros, outros rasgados;
    - "vagao_lixo": o LIXO do piso espalhado ("falta_0" esconde) ou jogado na ponta da frente pelo TRANCO do vagão contra o desabamento
      ("falta_1" esconde), com o guarda-chuva esquecido no banco;
    - "vagao_mapa": a FAIXA DO MAPA em cima de cada porta (o papel claro e a linha na cor da linha, com as estações: a arte do mapa_do_metro
      da 1R); a de uma porta, arrancada (as marcas da cola)."""
    xi = M - 1.7                       # o plano de dentro dos lados (um pouco para dentro da parede)
    # a faixa do mapa em cima de cada porta, dos dois lados (a da porta do meio da direita, arrancada: só as marcas)
    m.grupo("extra_vagao_mapa", (0, 0, 0))
    for lado, s, _ in tr.lados():
        face = "o" if s > 0 else "l"
        for k, c in enumerate(PORTAS):
            f = {g: "nada" for g in "nslocb"}
            if lado == "d" and k == 1:
                f[face] = "nada+fuligem:B8B2A0"
                m.cubo(f"mapa_marca_{lado}{k}", (s * xi, Y_PORTA + 1, c - 9), (s * xi, Y_PORTA + 5, c + 9), "nada", faces=f, grupo="extra_vagao_mapa")
                continue
            f[face] = "mapa_fundo"
            m.cubo(f"mapa_fundo_{lado}{k}", (s * xi, Y_PORTA + 1, c - 9), (s * xi, Y_PORTA + 5, c + 9), "nada", faces=f, grupo="extra_vagao_mapa")
            f = {g: "nada" for g in "nslocb"}
            f[face] = "pintura2+pontos:F0F0EA"
            m.cubo(f"mapa_linha_{lado}{k}", (s * (xi - 0.2), Y_PORTA + 2.5, c - 8), (s * (xi - 0.2), Y_PORTA + 3.5, c + 8), "nada", faces=f,
                   grupo="extra_vagao_mapa")
    # os anúncios em cima das janelas: inteiros e rasgados no mesmo vagão
    m.grupo("extra_vagao_anuncios", (0, 0, 0))
    k = 0
    for lado, s, _ in tr.lados():
        face = "o" if s > 0 else "l"
        for j, (a, b) in enumerate(JANELAS):
            f = {g: "nada" for g in "nslocb"}
            f[face] = ("anuncio_rasgado_" if k % 3 == 1 else "anuncio_") + str((k * 5 + 3) % 12)
            k += 1
            m.cubo(f"anuncio_{lado}{j}", (s * xi, Y_JANELA[1] + 1, a + 1), (s * xi, Y_LADO - 1, b - 1), "nada", faces=f, grupo="extra_vagao_anuncios")
    # as alças: a barra do teto, as penduradas (falta_2) e as caídas no piso (falta_3); os preferenciais na cor da linha
    m.grupo("extra_vagao_alcas", (0, 0, 0))
    m.grupo("falta_2", (0, 0, 0), pai="extra_vagao_alcas")
    m.grupo("falta_3", (0, 0, 0), pai="extra_vagao_alcas")
    for lado, s, _ in tr.lados():
        x = s * (M - 9)
        tr.cubo(m, f"barra_{lado}", (x - 0.5, Y_LADO - 2, -96), (x + 0.5, Y_LADO - 1, 96), "aco", None, "extra_vagao_alcas")
        for k, z in enumerate(range(-90, 92, 12)):
            m.cubo(f"alca_{lado}{k}", (x - 0.5, Y_LADO - 6, z), (x + 0.5, Y_LADO - 2, z + 1), "plastico", grupo="falta_2")
            # a caída: cada uma no seu lugar, perto da ponta da frente (sem duas no mesmo plano)
            xc = -s * (2 + k * 1.3)
            zc = -100 + k * 2.6
            m.cubo(f"alca_caida_{lado}{k}", (xc, Y_PISO + 0.1 + 0.05 * k, zc), (xc + 1, Y_PISO + 0.6 + 0.05 * k, zc + 2.2), "plastico",
                   faces={"b": "nada"}, grupo="falta_3")
        for j, (a, b) in enumerate(((-20, -12.5), (12.5, 20))):
            xa, xb = sorted((s * (M - 1.6), s * (M - 6.9)))
            m.cubo(f"pref_assento_{lado}{j}", (xa, Y_PISO + 7.1, a), (xb, Y_PISO + 7.6, b), "pintura2", faces={"b": "nada"}, grupo="extra_vagao_alcas")
            xa, xb = sorted((s * (M - 3.1), s * (M - 3.4)))
            m.cubo(f"pref_encosto_{lado}{j}", (xa, Y_PISO + 7.5, a), (xb, Y_PISO + 14.5, b), "preferencial_azul",
                   faces={"l" if s < 0 else "o": "preferencial_amarelo" if j else "preferencial_azul"}, grupo="extra_vagao_alcas")
    # o lixo do piso (o copo, o jornal, a latinha): espalhado (falta_0) ou jogado na ponta da frente pelo tranco (falta_1); o guarda-chuva
    m.grupo("extra_vagao_lixo", (0, 0, 0))
    m.grupo("falta_0", (0, 0, 0), pai="extra_vagao_lixo")
    m.grupo("falta_1", (0, 0, 0), pai="extra_vagao_lixo")
    pedacos = (("papelao", 3, 2), ("plastico", 1.5, 2.5), ("aco", 1, 1.5), ("papelao", 2.5, 3), ("plastico", 2, 1))
    for nome, frente in (("falta_0", False), ("falta_1", True)):
        for k, (mat, w, d) in enumerate(pedacos * (2 if frente else 1)):
            x = ((k * 7) % 30) - 15
            z = (-100 + (k * 5) % 14) if frente else (-80 + k * 37) % 180 - 90
            m.cubo(f"lixo_{nome}_{k}", (x, Y_PISO + 0.1 + 0.02 * k, z), (x + w, Y_PISO + 0.7 + 0.02 * k, z + d), mat, faces={"b": "nada"}, grupo=nome)
    m.cubo("guarda_chuva", (M - 6, Y_PISO + 7, -40), (M - 5, Y_PISO + 8, -24), "plastico", grupo="falta_0")


def folha(m, nome, grupo, s, z0, x, zona, uv="metro/folha"):
    """Uma folha de porta (20 px de largura, do piso ao alto do vão) no plano x, de z0 a z0 + 20: a chapa de baixo canelada, a
    faixa da cor, a janela com os montantes e a chapa de cima (planos de uma face pintada; as folhas iguais dividem a caixa de
    UV)."""
    z1 = z0 + 2 * MEIA_PORTA
    # a borracha das beiras (1 px, de cima a baixo: o contorno da porta fechada aparece de longe)
    for j, (a, b) in enumerate(((z0, z0 + 1), (z1 - 1, z1))):
        tr.cubo(m, f"{nome}_borracha{j}", (x, Y_PISO, a), (x, Y_PORTA, b), BORRACHA, {"l": "nada"}, grupo, zona=zona, uv=f"{uv}/borracha")
    for parte, y0, y1, mat in (("baixo", Y_PISO, Y_FAIXA[0], "juntas:4"), ("faixa", Y_FAIXA[0], Y_FAIXA[1], "pintura2"),
                               ("cinta", Y_FAIXA[1], 32, "pintura"), ("cima", 46, Y_PORTA, "pintura")):
        tr.cubo(m, f"{nome}_{parte}", (x, y0, z0 + 1), (x, y1, z1 - 1), mat, {"l": "nada"}, grupo, zona=zona, uv=f"{uv}/{parte}")
    for j, (a, b) in enumerate(((z0 + 1, z0 + 3), (z1 - 3, z1 - 1))):
        tr.cubo(m, f"{nome}_montante{j}", (x, 32, a), (x, 46, b), "pintura", {"l": "nada"}, grupo, zona=zona, uv=f"{uv}/montante")
    tr.cubo(m, f"{nome}_vidro", (x, 32, z0 + 3), (x, 46, z1 - 3), "vidro", None, grupo, zona=zona, uv=f"{uv}/vidro")


def portas(m):
    """As três portas de cada lado, cada uma em três estados (os acessórios: ver o começo do arquivo)."""
    for lado, s, zona in tr.lados():
        for i, c in enumerate(PORTAS):
            x = s * X_FOLHA
            g = f"extra_porta_{lado}{i}"
            m.grupo(g, (x, Y_PISO, c))
            folha(m, f"porta_{lado}{i}", g, s, c - MEIA_PORTA, x, zona)
            g = f"extra_meia_{lado}{i}"
            m.grupo(g, (x, Y_PISO, c))
            folha(m, f"meia_{lado}{i}", g, s, c, x, zona)
            # a caída: a folha deitada no piso, de través no vão (girada 84 graus em volta da beira de baixo, para dentro;
            # a ponta fica 3 px acima do piso: deitada de vez, brigaria com ele)
            g = f"extra_caida_{lado}{i}"
            m.grupo(g, (x, Y_PISO, c))
            n0 = len(m.cubos)
            folha(m, f"caida_{lado}{i}", g, s, c - MEIA_PORTA, s * (M - 1.5), None)
            for cubo in m.cubos[n0:]:
                # a mão direita em volta de +z (amassados.girar): o -84 leva o alto da folha da esquerda para +x (para dentro)
                tr.am.girar(cubo, (s * (M - 1.5), Y_PISO + tr.FOLGA, c), rz=s * 84.0)
                cubo["de"][1] += tr.FOLGA
                cubo["ate"][1] += tr.FOLGA


def passagem(m, grupo, sz, nome):
    """A ponta de passagem (a de trás, sz = 1, e a "testa" da frente, sz = -1): a testa em planos com o vão da porta de
    intercomunicação (a porta escura com a janelinha) e o fole de borracha em volta, 2 px para fora."""
    z = sz * ZP
    fora = "n" if sz < 0 else "s"
    dentro = "s" if sz < 0 else "n"
    w = M - 2
    pedacos = ((-w, -7, Y_SAIA, Y_TETO), (7, w, Y_SAIA, Y_TETO), (-7, 7, Y_SAIA, Y_PISO), (-7, 7, Y_PORTA, Y_TETO))
    for k, (x0, x1, y0, y1) in enumerate(pedacos):
        tr.cubo(m, f"{nome}_testa{k}", (x0, y0, z), (x1, y1, z), "pintura", {dentro: "nada"}, grupo, uv=f"metro/testa{k}")
    zp = z - sz * 0.5
    for parte, y0, y1, mat in (("baixo", Y_PISO, 34, "aco_escuro"), ("vidro", 34, 44, "vidro"), ("cima", 44, Y_PORTA, "aco_escuro")):
        tr.cubo(m, f"{nome}_porta_{parte}", (-7, y0, zp), (7, y1, zp), mat, None, grupo, uv=f"metro/intercomunicacao_{parte}")
    za, zb = sorted((z, z + sz * 2))
    for k, (x0, x1, y0, y1) in enumerate(((-9, -7, 18, 52), (7, 9, 18, 52), (-7, 7, 50, 52), (-7, 7, 18, 20))):
        tr.cubo(m, f"{nome}_fole{k}", (x0, y0, za), (x1, y1, zb), BORRACHA, {dentro: "nada"}, grupo, uv=f"metro/fole{k}")


def cabine(m):
    """A CABINE da frente (o acessório "cabine"): a testa com o para-brisa largo (o vidro meio px para dentro), a caixa do
    letreiro apagada (sem letra), os faróis e as lanternas, a faixa da cor dando a volta; dentro, o console, a poltrona do
    maquinista e a divisória com a porta (o fim da cabine, a 16 px da testa)."""
    g = "extra_cabine"
    m.grupo(g, (0, Y_PISO, -ZP))
    z = -ZP
    w = M - 2
    pedacos = (("baixo", -w, w, Y_SAIA, Y_FAIXA[0], "pintura"), ("faixa", -w, w, Y_FAIXA[0], Y_FAIXA[1], "pintura2"),
               ("cinta", -w, w, Y_FAIXA[1], 32, "pintura"), ("coluna_e", -w, -17, 32, 50, "pintura"), ("coluna_d", 17, w, 32, 50, "pintura"),
               ("testeira", -w, w, 50, Y_TETO, "pintura"))
    for parte, x0, x1, y0, y1, mat in pedacos:
        tr.cubo(m, f"cabine_{parte}", (x0, y0, z), (x1, y1, z), mat, {"s": "nada"}, g, uv=f"metro/cabine_{parte}")
    tr.cubo(m, "cabine_para_brisa", (-17, 32, z + 0.5), (17, 50, z + 0.5), "vidro", None, g)
    # o que fica na frente da testa: a face de trás, no plano dela, é "nada"
    tr.cubo(m, "cabine_letreiro", (-10, 52, z - 0.5), (10, 57, z), "letreiro", {"s": "nada"}, g)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * 11, s * 16))
        tr.cubo(m, f"cabine_farol_{lado}", (xa, 16, z - 0.5), (xb, 20, z), "farol", {"s": "nada"}, g, uv="metro/farol")
        xa, xb = sorted((s * 17, s * 20))
        tr.cubo(m, f"cabine_lanterna_{lado}", (xa, 16, z - 0.5), (xb, 20, z), "lanterna", {"s": "nada"}, g, uv="metro/lanterna")
    # dentro: o console embaixo do para-brisa, a poltrona e a divisória com a porta escura
    tr.cubo(m, "cabine_console", (-w + 0.5, Y_PISO, z + 1), (w - 0.5, 30, z + 7), "interior", {"b": "nada"}, g)
    tr.cubo(m, "cabine_poltrona", (-14, Y_PISO, z + 10), (-6, 27, z + 16), "banco", {"b": "nada"}, g)
    tr.cubo(m, "cabine_encosto", (-14, 27, z + 14), (-6, 40, z + 16), "banco", None, g)
    zd = z + 17
    for k, (x0, x1, y0, y1, mat) in enumerate(((-w + 0.5, -4, Y_PISO, Y_LADO - 0.5, "interior"), (4, w - 0.5, Y_PISO, Y_LADO - 0.5, "interior"),
                                                (-4, 4, Y_PORTA, Y_LADO - 0.5, "interior"), (-4, 4, Y_PISO, Y_PORTA, "aco_escuro"))):
        tr.cubo(m, f"cabine_divisoria{k}", (x0, y0, zd), (x1, y1, zd), mat, None, g)


def modelo():
    m = tr.gc.Modelo("vagao_do_metro", lado=512)
    tr.preparar(m, tr.TREM, vidro=True)
    lados(m)
    teto(m)
    estrado(m)
    dentro(m)
    portas(m)
    passagem(m, "carro", 1, "tras")
    m.grupo("extra_testa", (0, Y_PISO, -ZP))
    passagem(m, "extra_testa", -1, "frente")
    # o banco da ponta da frente, só no vagão do meio (na cabine, ali fica o maquinista)
    for lado, s, _ in tr.lados():
        xa, xb = sorted((s * (M - 1.5), s * (M - 7)))
        tr.cubo(m, f"banco_ponta_{lado}", (xa, Y_PISO, -100), (xb, Y_PISO + 7, -87), "banco", {"b": "nada"}, "extra_testa", uv="metro/banco_ponta")
        xa, xb = sorted((s * (M - 1.5), s * (M - 3)))
        tr.cubo(m, f"encosto_ponta_{lado}", (xa, Y_PISO + 7, -100), (xb, Y_PISO + 15, -87), "banco", None, "extra_testa", uv="metro/encosto_ponta")
    cabine(m)
    dentro_3c(m)
    tr.gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
