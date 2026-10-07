# -*- coding: utf-8 -*-
"""A BICICLETA (M4a, os veículos novos; proposta do agente): a bicicleta urbana de quadro diamante, aro 26,
largada no chão ou encostada. Sem palavra nenhuma escrita.

- o QUADRO de tubos finos (1 px) na cor da bicicleta: o tubo de cima, o do selim, o de baixo, a caixa de
  direção, os tirantes de baixo e os de cima (dois cada, um de cada lado da roda de trás), cada um num grupo
  girado em X (lab/veiculos/_duas_rodas.tubo: o jogo lê a rotação dos grupos);
- o GARFO na cor, a mesa e o GUIDÃO com as manoplas, o canote e o SELIM;
- o MOVIMENTO: a coroa à direita, o pedivela dos dois lados com os pedais, a catraca e a corrente;
- as RODAS raiadas e redondas ("roda_raios" nos planos dos lados, a banda em octógono); sem o pneu, só os aros;
- os ACESSÓRIOS (o jogo liga ou desliga cada um por bicicleta): a cesta na frente e o bagageiro (a garupa).

Medidas: 28 x 10 x 16 px (1,75 x 0,6 x 1,0 m; o guidão dá a largura, o selim e o guidão a altura); o eixo da
frente em z -9, o de trás em +9, raio 5. Não amassa, não abre: as portas são grupos vazios.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gera_carros as gc  # noqa: E402
import _duas_rodas as dr  # noqa: E402

RAIO = 5
EIXO_F, EIXO_T = -9, 9
DIRECAO = 20.0            # a caixa de direção e o garfo: graus da vertical (o topo para trás)
SELIM = 17.0              # o tubo do selim: graus da vertical (o topo para trás)

META = {
    "tipo": "BICICLETA",
    "comprimento": 28,
    "largura": 10,
    "perfil": [[-14, 14, 16]],
    "alturaMaxima": 16,
    "eixoFrente": -9,
    "eixoTras": 9,
    "raio": 5,
    "abertura": 0.0,
    "tampaDeLado": False,
    "portas": 0,
    "massa": 0.015,
    "amassa": False,
    "fundoSemRodas": 1.5,
    "extras": {"cesta": 0.20, "garupa": 0.35},
    "cores": [["2E2F31", 200], ["A23A2E", 140], ["34548C", 140], ["D8D6CE", 110], ["A9ABAD", 90], ["4E7A44", 80],
              ["C8A640", 70], ["B9788C", 70], ["C0703A", 60], ["5E4870", 40]],
    "cores2": None,
    # o corte de lado a lado (x, y em px; o contorno convexo com as rodas, sem os extras), medido com
    # _duas_rodas.medir (rodar este arquivo sozinho imprime)
    "secao": [[-0.5, 0.0], [0.5, 0.0], [4.5, 2.0], [5.0, 15.0], [5.0, 16.0], [-5.0, 16.0], [-5.0, 15.0], [-4.5, 5.0]],
    "notas": (
        "Bicicleta urbana de quadro diamante, 28 x 10 x 16 px (o guidão dá a largura; o selim e o guidão, a altura). "
        "NÃO ABRE (portas = 0: porta_esquerda, porta_direita e porta_malas são grupos vazios; abertura 0) e NÃO "
        "AMASSA (sem zonas). O quadro é de tubos de 1 px, cada um num GRUPO GIRADO em X (tubo_selim, tubo_alto, "
        "tubo_baixo, caixa_direcao, garfo, tirantes, escoras, pedivela_d, pedivela_e, corrente_baixo e, no extra, "
        "garupa_haste): o jogo já lê a rotação dos grupos (ModeloDoCarro). As RODAS são planos com 'roda_raios' "
        "(o pneu, o aro, 8 raios, o cubo; vazado) + a banda em octógono (_duas_rodas.roda); os AROS (rodas = 1) "
        "têm raio 3,5 (desce 1,5, como TipoDeCarro.fundo(1)); sem as rodas, o ponto mais baixo é a coroa, a 1,5 px "
        "(fundoSemRodas 1,5; melhor nunca sortear sem rodas). A 'secao' é a das rodas com pneu; com os aros, os dois "
        "pontos de baixo viram (-0,5, 1,5) e (0,5, 1,5). Deitada, para sozinha em -87 graus (à esquerda: a manopla e "
        "o pedal esquerdo) e +88 graus (à direita: a manopla e o pedal direito), perto dos ±85 do desenho. Em pé "
        "(rolagem 0) ela só fica de pé na linha do pneu: não tem descanso, então 'em pé' pede um apoio (encostada "
        "na parede, no poste: Postura.Apoio) ou um descanso novo (proposta: um extra_descanso como o da moto). "
        "EXTRAS: extra_cesta (20%; a cesta de arame na frente do guidão, aberta em cima, 5 x 4 x 4) e extra_garupa "
        "(35%; o bagageiro em cima da roda de trás com as duas hastes até o eixo); os dois ficam dentro da caixa. "
        "Sem cor 2 (sem pintura2). Textura 64 x 64 no gerador (69 cubos; o empacotador da prévia, mais simples, "
        "pede 64 x 128). A cesta tem o suporte até a mesa do guidão (cesta_suporte)."
    ),
}


def _ponto(p, ang, n):
    """O ponto a 'n' px de p = (y, z) na direção de 'ang' graus da vertical (o topo para trás, +z)."""
    import math
    a = math.radians(ang)
    return (p[0] + n * math.cos(a), p[1] + n * math.sin(a))


def modelo():
    m = gc.Modelo("bicicleta", lado=64)
    m.abertura = META["abertura"]
    m.amassa = META["amassa"]              # lab/amassados.py: o que não amassa passa direto
    # a ferrugem fina (gera_carros.FERRUGEM_FINA): os tubos de 1 px eram borda inteira e enferrujavam quase todos já
    # no grau 1; agora sem o a mais das bordas, e o aço enferrujando pelo grau (o dono, 07/10/2026)
    m.ferrugem_fina = True
    F, R = (RAIO, EIXO_F), (RAIO, EIXO_T)       # os eixos (y, z)
    B = (4.0, 1.0)                              # o movimento central (os pedais)
    cx_baixo = _ponto(F, DIRECAO, 6)            # o pé da caixa de direção (o topo do garfo)
    cx_alto = _ponto(F, DIRECAO, 9)             # o topo da caixa de direção
    S = _ponto(B, SELIM, 9)                     # onde o tubo de cima encontra o do selim
    centro = [(-0.5, 0.5)]
    pares = [(-1.5, -0.5), (0.5, 1.5)]

    # ---------------------------------------------------------------- o quadro (na cor)
    dr.tubo(m, "tubo_selim", B, S, centro)
    m.cubo("canote", (-0.5, B[0] + 9, B[1] - 0.5), (0.5, B[0] + 12, B[1] + 0.5), "aco", grupo="tubo_selim")
    dr.tubo(m, "tubo_alto", S, cx_alto, centro)
    dr.tubo(m, "tubo_baixo", B, cx_baixo, centro)
    dr.tubo(m, "caixa_direcao", cx_baixo, cx_alto, centro)
    # a mesa (acima da caixa de direção, no mesmo eixo) até o guidão
    m.cubo("mesa", (-0.5, cx_baixo[0] + 3, cx_baixo[1] - 0.5), (0.5, cx_baixo[0] + 5, cx_baixo[1] + 0.5), "aco",
           grupo="caixa_direcao")
    dr.tubo(m, "garfo", F, cx_baixo, pares)
    dr.tubo(m, "tirantes", B, R, pares)
    dr.tubo(m, "escoras", R, S, pares)

    # ---------------------------------------------------------------- o guidão e o selim
    yg, zg = _ponto(F, DIRECAO, 11)
    m.cubo("guidao", (-3, 15, zg - 0.5), (3, 16, zg + 0.5), "aco")
    for ld, x in (("e", -5), ("d", 3)):
        m.cubo(f"manopla_{ld}", (x, 15, zg - 0.5), (x + 2, 16, zg + 0.5), "plastico")
    ys, zs = _ponto(B, SELIM, 11.5)
    m.cubo("selim", (-1, 15, zs - 1.5), (1, 16, zs + 2.5), "banco")

    # ---------------------------------------------------------------- o movimento: coroa, pedivelas, pedais, corrente
    m.cubo("coroa", (1.75, B[0] - 2.5, B[1] - 2.5), (1.75, B[0] + 2.5, B[1] + 2.5), "aro_lado")
    m.cubo("catraca", (1.75, R[0] - 1.5, R[1] - 1.5), (1.75, R[0] + 1.5, R[1] + 1.5), "aro_lado")
    pd = dr.tubo(m, "pedivela_d", B, _ponto(B, -120, 3), [(1.5, 2.5)], "aco_escuro")
    pe = dr.tubo(m, "pedivela_e", B, _ponto(B, 60, 3), [(-2.5, -1.5)], "aco_escuro")
    m.cubo("pedal_d", (2.5, pd[0] - 0.5, pd[1] - 0.5), (4.5, pd[0] + 0.5, pd[1] + 0.5), "plastico")
    m.cubo("pedal_e", (-4.5, pe[0] - 0.5, pe[1] - 0.5), (-2.5, pe[0] + 0.5, pe[1] + 0.5), "plastico")
    m.cubo("corrente_alto", (1.25, B[0] + 2, B[1]), (2.25, B[0] + 3, R[1]), "aco_escuro")
    dr.tubo(m, "corrente_baixo", (B[0] - 2, B[1]), (R[0] - 1, R[1]), [(1.25, 2.25)], "aco_escuro")

    # ---------------------------------------------------------------- os acessórios
    # a cesta, presa na frente do guidão, em cima da roda (aberta em cima)
    m.grupo("extra_cesta", (0, 0, 0))
    m.cubo("cesta", (-2.5, 11, -11.5), (2.5, 15, -7.5), "cesta", faces={"c": "nada"}, grupo="extra_cesta")
    # o suporte da cesta até a mesa do guidão (sem ele a cesta flutuava 2 px na frente do guidão: a revisão de
    # 06/10/2026)
    m.cubo("cesta_suporte", (-0.5, 14, -7.5), (0.5, 15, -5.5), "aco_escuro", grupo="extra_cesta")
    # o bagageiro em cima da roda de trás, com as duas hastes até o eixo
    m.grupo("extra_garupa", (0, 0, 0))
    m.cubo("garupa", (-1.5, 11, 5), (1.5, 12, 13), "aco_escuro", faces={"c": "grade_aco", "b": "grade_aco"}, grupo="extra_garupa")
    dr.tubo(m, "garupa_haste", R, (11.5, 12.5), [(-2.5, -1.5), (1.5, 2.5)], "aco_escuro", pai="extra_garupa")

    # ---------------------------------------------------------------- as rodas (e os aros, sem o pneu)
    m.grupo("rodas", (0, 0, 0))
    m.grupo("aros", (0, 0, 0), oculto=True)
    for eixo, z in (("f", EIXO_F), ("t", EIXO_T)):
        dr.roda(m, f"roda_{eixo}", z, RAIO, 1, "rodas")
        dr.roda(m, f"aro_{eixo}", z, 3.5, 1, "aros", lado="aro_raios", banda="aro", y=RAIO, raio_lado=4.5)
    gc.grupos_vazios(m, "porta_esquerda", "porta_direita", "porta_malas")
    return m


if __name__ == "__main__":
    mm = modelo()
    med = dr.medir(mm, META["perfil"])
    print({k: v for k, v in med.items() if k != "secao"})
    print("secao:", [list(p) for p in med["secao"]])
    print("assentos:", dr.assentos(med["secao"]))
    print("com extras:", {k: v for k, v in dr.medir(mm, META["perfil"], extras=True).items() if k != "secao"})
    gc.empacotar(mm)
    print("cubos:", len(mm.cubos), "textura:", mm.lado, "x", mm.altura_textura)
