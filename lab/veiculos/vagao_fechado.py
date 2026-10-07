# -*- coding: utf-8 -*-
"""O VAGÃO FECHADO (M4A1b): o "box car", de aço, com a PORTA DE CORRER no meio de cada lado. 228 x 46 x 64 px de caixa
(14,25 x 2,9 x 4,0 m), 244 px de engate a engate (15,25 m); os trilhos das portas e as trancas passam 1 px de cada lado (48
px), as portas, meio.
O chão do modelo (y = 0) é o TOPO DO TRILHO (lab/veiculos/_trem.py).

Uma cor (a do vagão: o estudo dos trens, 2.3, Pinturas.vagao): as paredes, os montantes de fora (a cada ~18 px, 1 px em
relevo), as testas com as nervuras deitadas, o teto com as juntas e as portas (as nervuras em pé). O estrado e os truques em
preto. A porta corre para trás 36 px (TipoDeCarro.corre; o jogo desliza o grupo da porta, sem girar: CarroRenderer). O
volante do freio de mão na testa de trás; as escadas nos cantos.

Os amassados: os lados (a parede, os montantes e a porta) e o teto leve. Sem vidro: um PNG de detalhes só. Sem letreiro, sem
número, sem logotipo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import _trem as tr  # noqa: E402

M = tr.MEIO
Z0, Z1 = -114, 114
Y0 = tr.Y_PISO              # o pé da parede
YT = 64                     # o teto
PAREDE = M - 1              # o plano da parede (os montantes por fora, até a largura)
VAO = (-24, 24)             # o vão da porta (3,0 m)
CORRE = 36                  # quanto a porta corre para trás, aberta
TRUQUES = (-80, 80)

META = {
    "tipo": "VAGAO_FECHADO",
    "categoria": "TREM",
    "comprimento": 228,
    "largura": 48,
    "passo": 244,
    "truque": TRUQUES[1],
    "raio": tr.RAIO_VAGAO,
    "corre": CORRE,
    "portas": 3,
    "abertura": 0.0,
    "massa": 30.0,
    "eixoFrente": -80,
    "eixoTras": 80,
    "fundoSemRodas": 5,
    "perfil": [[-114, 114, 64]],
    "amassa": True,
}


def modelo():
    m = tr.gc.Modelo("vagao_fechado", lado=512)
    tr.preparar(m, tr.TREM, vidro=False)
    tr.vagao(m, Z0, Z1, TRUQUES, piso="interior")
    # as paredes (planos de uma face pintada, que aparece dos dois lados: pela porta aberta, vê-se a de dentro) e os montantes
    # (a face de dentro, no plano da parede, o pé, no do piso, e o topo, no do teto, são "nada")
    for lado, s, zona in tr.lados():
        montante = {"l" if s < 0 else "o": "nada", "b": "nada", "c": "nada"}
        for k, (a, b) in enumerate(((Z0 + 1, VAO[0]), (VAO[1], Z1 - 1))):
            tr.painel(m, f"parede{k}", s * PAREDE, Y0, YT, a, b, "pintura", lado, passo=45, uv=f"fechado/parede{k}")
            n = 5
            for i in range(n + 1):
                z = round(a + (b - a - 1) * i / n)
                xa, xb = sorted((s * PAREDE, s * M))
                tr.cubo(m, f"montante_{lado}{k}{i}", (xa, Y0, z), (xb, YT, z + 1), "pintura", montante, zona=zona, uv="fechado/montante")
        # a porta (a do grupo corre para trás) e os trilhos dela, por fora; a porta meio px para dentro da beira dos trilhos, e
        # as trancas atravessam a porta: a metade de fora aparece (com a porta na beira, a face de fora delas, no plano da
        # porta, brigava com ela, e a porta as escondia; a face de dentro, atrás da porta, é "nada")
        g = "porta_esquerda" if s < 0 else "porta_direita"
        xf = s * (M + 1)
        xp = s * (M + 0.5)
        m.grupo(g, (xf, Y0, VAO[0]))
        tr.painel(m, "porta", xp, Y0 + 1, YT - 2, VAO[0], VAO[1], "juntas:8", lado, grupo=g, passo=48, uv="fechado/porta")
        # o escuro de dentro, logo atrás do vão: pela porta aberta, vê-se o vagão escuro por dentro (sem ele, a parede do outro
        # lado, pintada, fazia a porta aberta parecer fechada). Fica 3 px atrás da porta: a mossa pesada afunda o meio da porta
        # 2 px (a "folga" dos amassados), e a porta afundada tem de ficar na frente dele
        tr.painel(m, "escuro", s * (PAREDE - 1.5), Y0, YT, VAO[0], VAO[1], "interior", lado, passo=48, zona=None, uv="fechado/escuro")
        xa, xb = sorted((s * M, s * (M + 1)))
        tr.cubo(m, f"porta_trilho_{lado}", (xa, YT - 2, VAO[0] - 2), (xb, YT - 1, VAO[1] + CORRE + 2), tr.PRETO, uv="fechado/trilho")
        tr.cubo(m, f"porta_guia_{lado}", (xa, Y0, VAO[0] - 2), (xb, Y0 + 1, VAO[1] + CORRE + 2), tr.PRETO, uv="fechado/trilho")
        for j, z in enumerate((VAO[0] + 3, VAO[1] - 4)):
            tr.cubo(m, f"porta_tranca_{lado}{j}", (xa, Y0 + 6, z), (xb, YT - 8, z + 1), tr.PRETO, {"l" if s < 0 else "o": "nada"}, g,
                    uv="fechado/tranca")
    # as testas (planos) com as nervuras deitadas (a face de dentro delas, no plano da testa, é "nada")
    for z, s, nome, zona in ((Z0 + 1, -1, "f", "frente"), (Z1 - 1, 1, "t", "traseira")):
        dentro = "s" if s < 0 else "n"
        tr.cubo(m, f"testa_{nome}", (-PAREDE, Y0, z), (PAREDE, YT, z), "pintura", {dentro: "nada"}, zona=zona)
        for k, y in enumerate((30, 42, 54)):
            za, zb = sorted((z, z + s))
            tr.cubo(m, f"testa_nervura_{nome}{k}", (-PAREDE, y, za), (PAREDE, y + 2, zb), "pintura", {dentro: "nada"}, zona=zona,
                    uv=f"fechado/nervura_{nome}")
        # a escada da testa (no canto esquerdo da frente e no direito de trás)
        xa = -PAREDE + 1 if s < 0 else PAREDE - 7
        za, zb = sorted((z + s * 0.3, z + s * 0.3))
        tr.cubo(m, f"escada_testa_{nome}", (xa, Y0 + 2, za), (xa + 6, YT - 4, zb), "escada", uv="fechado/escada")
    # o volante do freio de mão, na testa de trás, entre duas nervuras (passando por cima da de cima, as faces brigavam); a
    # face de dentro, no plano da testa, é "nada"
    tr.cubo(m, "volante_freio", (-5, 44, Z1 - 1), (5, 54, Z1), "aco_escuro", {"n": "nada", "s": "aro_lado"})
    # o teto: um plano com as juntas atravessadas, 1 px para fora das paredes
    tr.chapa(m, "teto", -M, M, YT, Z0, Z1, "juntas:19", passo=228, zona="teto")
    tr.gc.grupos_vazios(m, "porta_malas", "rodas", "aros")
    return m


if __name__ == "__main__":
    print(tr.medir(modelo()))
