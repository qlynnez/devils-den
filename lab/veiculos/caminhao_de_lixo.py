# -*- coding: utf-8 -*-
"""O CAMINHÃO DE LIXO (a atualização de variação, 17/10/2026; o pedido do dono de 16/10/2026, item 2: "o caminhão de lixo"; o plano da
variação §5.2 D): o compactor de 15 m³ num caminhão toco, 136 x 40 x 52 px (8,5 x 2,5 x 3,25 m), dois eixos (o de trás de rodas duplas).

A cabine avançada dos caminhões (lab/veiculos/_caminhao.py) na cor 1 (a cabine branca ou na cor da coleta: Pinturas.daColeta); a CAIXA
COMPACTADORA na cor 2 (a cor da coleta da cidade: os caminhões de uma cidade combinam), com as NERVURAS por fora dos lados (o aço na cor da
caixa) e o teto em dois degraus (a parte de trás, a do compactador, mais alta). Atrás, a TAMPA (o porta_malas: presa no alto, LEVANTA) com
a BOCA DE CARGA escura embaixo, a soleira de aço, as faixas de alerta, as lanternas, os ESTRIBOS dos garis e as alças (tudo no grupo da
tampa, e também o basculador e os sacos da boca: sobem com ela). Sem palavra nem brasão: as cores e uma faixa.

Os acessórios (extra_*; quem liga é o NaColeta, mods/carros): o BASCULADOR (os braços que levantam o contêiner, atrás), os ESPELHOS, o
GIROFLEX âmbar em cima da cabine (apagado: nada aceso), o QUEBRA-SOL e os SACOS caídos na boca de carga. Amassa como os caminhões (a frente
reta; os lados; o teto leve). Proposta do agente; a palavra final é a foto no jogo.
"""
import os
import sys

_AQUI = os.path.dirname(os.path.abspath(__file__))
for _p in (_AQUI, os.path.dirname(_AQUI)):
    if _p not in sys.path:
        sys.path.insert(0, _p)
import gera_carros as gc  # noqa: E402
import _caminhao as cam  # noqa: E402

L = 68              # meio comprimento
Z_CABINE = -40      # a parede de trás da cabine
EIXOS = [-54, 34]
ZB0, ZB1 = -38, 50  # a caixa: da frente ao começo da tampa
Z_DEGRAU = 6        # onde o teto sobe (o compactador)
YB0 = 17            # o pé da caixa
YB1, YB2 = 47, 52   # o teto da frente e o do compactador
ZT1 = 66            # o fim da tampa (a frente do para-choque dos estribos em 68)
ESCURO = "cor:1E1C1A"

META = {
    "tipo": "CAMINHAO_DE_LIXO",
    "categoria": "MAQUINA",
    "comprimento": 136,
    "largura": 40,
    "perfil": [[-68, -40, 46], [-40, 6, 47], [6, 68, 52]],
    "alturaMaxima": 52,
    "eixoFrente": -54,
    "eixoTras": 34,
    "raio": 8,
    # a tampa de trás: presa no alto, levanta (o sinal da tampa do hatch)
    "abertura": 1.3,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 9.0,
    "amassa": True,
    "fundoSemRodas": 5,
    "extras": {"basculador": 0.0, "espelhos": 0.0, "giroflex": 0.0, "quebra_sol": 0.0, "sacos": 0.0},
    "notas": "",
}


def modelo():
    m = gc.Modelo("caminhao_de_lixo", lado=512)
    m.abertura = META["abertura"]
    cam.cabine(m, L, Z_CABINE, EIXOS[0])
    cam.chassi(m, -L + 3, Z_CABINE, 10, 16)
    cam.chassi(m, Z_CABINE, ZB1, 10, YB0, nome="longarina_tras")
    # ------------------------------------------------------------------------------------------- a caixa compactadora
    for lado, sx, x, interno, _zona in cam.lados():
        xi = x - sx                     # o painel, 1 px para dentro: as nervuras ficam por fora
        # a faixa clara ao comprido (sem palavra: a cor e uma faixa), na altura de 30 a 32: as linhas da face, de cima
        fora = "o" if lado == "e" else "l"
        gc.seg(m, f"caixa_lado_{lado}", (xi, YB0, ZB0 + 1), (xi + 1, YB1, Z_DEGRAU), "pintura2",
               {interno: "interior", fora: f"pintura2+faixa:D2CFC6:{YB1 - 32}:{YB1 - 30}"}, zona=f"lado_{lado}", passo=12)
        gc.seg(m, f"caixa_lado_alto_{lado}", (xi, YB0, Z_DEGRAU), (xi + 1, YB2, ZB1), "pintura2",
               {interno: "interior", fora: f"pintura2+faixa:D2CFC6:{YB2 - 32}:{YB2 - 30}"}, zona=f"lado_{lado}", passo=12)
        # as nervuras (em pé, por fora, a cada 11 px) e o friso de baixo
        for k, z in enumerate(range(ZB0 + 4, ZB1 - 2, 11)):
            topo = YB1 if z < Z_DEGRAU else YB2
            m.cubo(f"nervura_{lado}{k}", (x, YB0 + 2, z), (x + 1, topo - 1, z + 1), "pintura2", faces={interno: "nada"}, zona=f"lado_{lado}")
        gc.seg(m, f"friso_caixa_{lado}", (x, YB0, ZB0 + 1), (x + 1, YB0 + 2, ZB1), "aco_escuro", {interno: "nada"}, passo=16)
    m.cubo("caixa_frente", (-cam.MEIO + 1, YB0, ZB0), (cam.MEIO - 1, YB1, ZB0 + 1), "pintura2", faces={"s": "interior"})
    gc.seg(m, "caixa_piso", (-cam.MEIO + 2, YB0, ZB0 + 1), (cam.MEIO - 2, YB0 + 1, ZB1), "chassi", {"c": "interior"}, passo=12)
    # o teto e o degrau entre os painéis dos lados (de -18 a 18: nenhuma face no plano da do painel)
    gc.seg(m, "caixa_teto", (-cam.MEIO + 2, YB1 - 1, ZB0 + 1), (cam.MEIO - 2, YB1, Z_DEGRAU), "pintura2", {"b": "interior"}, zona="teto",
           passo=12)
    gc.seg(m, "caixa_teto_alto", (-cam.MEIO + 2, YB2 - 1, Z_DEGRAU + 1), (cam.MEIO - 2, YB2, ZB1), "pintura2", {"b": "interior"}, zona="teto",
           passo=12)
    m.cubo("caixa_degrau", (-cam.MEIO + 2, YB1, Z_DEGRAU), (cam.MEIO - 2, YB2, Z_DEGRAU + 1), "pintura2", faces={"s": "interior"}, zona="teto")
    # ------------------------------------------------------------------------------------------- a tampa de trás (levanta)
    m.grupo("porta_malas", (0, YB2, ZB1))
    m.cubo("tampa_alto", (-cam.MEIO + 1, 28, ZB1), (cam.MEIO - 1, YB2, ZT1), "pintura2", faces={"n": "interior", "s": "pintura2+faixa:2A2826:0:1"},
           grupo="porta_malas", zona="traseira")
    for lado, sx, x, interno, _zona in cam.lados():
        m.cubo(f"tampa_lado_{lado}", (x, 12, ZB1), (x + 1, 28, ZT1), "pintura2", faces={interno: "interior"}, grupo="porta_malas", zona="traseira")
        m.cubo(f"lanterna_tampa_{lado}", (x, 14, ZT1), (x + 1, 18, ZT1 + 0.5), "lanterna", faces={"n": "nada"}, grupo="porta_malas",
               zona="traseira")
    # a boca de carga: o fundo escuro, a soleira de aço e as faixas de alerta na beira de baixo
    m.cubo("boca_fundo", (-cam.MEIO + 2, 14, ZB1 + 1), (cam.MEIO - 2, 28, ZB1 + 2), ESCURO, faces={"n": "nada"}, grupo="porta_malas")
    m.cubo("boca_piso", (-cam.MEIO + 2, 12, ZB1 + 1), (cam.MEIO - 2, 14, ZT1 - 1), "aco_escuro", faces={"b": "chassi"}, grupo="porta_malas")
    m.cubo("soleira", (-cam.MEIO + 1, 10, ZT1 - 1), (cam.MEIO - 1, 14, ZT1), "aco_escuro", faces={"s": cam.FAIXAS_ALERTA}, grupo="porta_malas",
           zona="traseira")
    # ------------------------------------------------------------------------------------------- os estribos e as alças dos garis
    # (⛑ 17/10/2026, a revisão da 1V: presos na TAMPA, sobem com ela; no grupo do caminhão, ficavam no ar atrás dele com a tampa levantada)
    for lado, sx, x, interno, _zona in cam.lados():
        xa, xb = (-cam.MEIO + 1, -cam.MEIO + 8) if lado == "e" else (cam.MEIO - 8, cam.MEIO - 1)
        m.cubo(f"estribo_{lado}", (xa, 7, ZT1), (xb, 8, L), "grade_aco", faces={"b": "aco_escuro"}, grupo="porta_malas", zona="traseira")
        m.cubo(f"estribo_braco_{lado}", (xa + 3, 8, ZT1), (xa + 4, 12, ZT1 + 1), "aco_escuro", grupo="porta_malas", zona="traseira")
        m.cubo(f"alca_{lado}", (xa + 1 if lado == "e" else xb - 2, 22, ZT1), (xa + 2 if lado == "e" else xb - 1, 36, ZT1 + 1), "aco", grupo="porta_malas",
               zona="traseira")
    cam.tanque_diesel(m, -37, -21)
    cam.baterias(m, -37, -28)
    cam.para_barros(m, EIXOS[-1] + cam.RAIO + 2)
    cam.espelhos(m, -L + 2)
    cam.quebra_sol(m, L)
    # ------------------------------------------------------------------------------------------- os acessórios
    # o giroflex âmbar em cima da cabine (apagado)
    m.grupo("extra_giroflex", (0, 0, 0))
    m.cubo("giroflex_base", (-4, cam.ALTO, -60), (4, cam.ALTO + 1, -57), "aco_escuro", grupo="extra_giroflex")
    m.cubo("giroflex", (-3, cam.ALTO + 1, -60), (3, cam.ALTO + 3, -57), "luz:C27A2C", grupo="extra_giroflex")
    # o basculador: os dois braços que levantam o contêiner, atrás da tampa, e a barra de baixo (presos na tampa: sobem com ela)
    m.grupo("extra_basculador", (0, 0, 0), pai="porta_malas")
    for lado, xa in (("e", -12), ("d", 10)):
        m.cubo(f"basculador_braco_{lado}", (xa, 10, ZT1), (xa + 2, 26, ZT1 + 2), "aco_escuro", grupo="extra_basculador")
    m.cubo("basculador_barra", (-12, 18, ZT1 + 2), (12, 20, ZT1 + 3), "aco", grupo="extra_basculador")
    # os sacos caídos na boca de carga (os pretos, o verde e o cinza): no piso da boca, sobem com a tampa (o NaColeta só os põe na tampa abaixada;
    # os da levantada são os caídos atrás, a mancha LIXO da Carga)
    m.grupo("extra_sacos", (0, 0, 0), pai="porta_malas")
    for k, (x0, z0, w, h, d, cor) in enumerate(((-14, 54, 8, 6, 7, "cor:2A2A2C"), (-4, 56, 7, 5, 6, "cor:3E5E3A"), (5, 53, 9, 7, 8, "cor:2A2A2C"),
                                                (-9, 60, 6, 4, 5, "cor:6E6A62"))):
        m.cubo(f"saco_{k}", (x0, 14, z0), (x0 + w, 14 + h, z0 + d), cor, faces={"b": "nada"}, grupo="extra_sacos")
    cam.rodas(m, EIXOS, duplas={1}, tracao={1})
    # o alto dos degraus e da caixa de roda da frente fica debaixo do assoalho da cabine, no plano da face de cima dele (a cabine comum dos
    # caminhões; o TrensTest confere as faces que piscam neste tipo, que é de fora da rua): "nada"
    for c in m.cubos:
        if c["nome"].startswith(("degraus_fundo_", "caixa_de_roda_0")):
            c["faces"]["c"] = "nada"
    return m


META["notas"] = (
    "CABINE (comum aos caminhões, _caminhao.py): avançada, cor 1. A CAIXA COMPACTADORA na cor 2 (pintura2: a cor da coleta, "
    "Pinturas.daColeta), as nervuras por fora, o teto em dois degraus (47 na frente, 52 no compactador, a partir de z 6). A TAMPA de trás "
    "é o porta_malas: presa no alto (0, 52, 50), levanta (abertura 1,3, o sinal da do hatch). Dois eixos (-54, 34), o de trás de rodas duplas "
    "e de tração. Os extras (chance 0: quem liga é o NaColeta): basculador, espelhos, giroflex (apagado), quebra_sol, sacos. Textura 512."
)

if __name__ == "__main__":
    print(cam.medidas(modelo()))
