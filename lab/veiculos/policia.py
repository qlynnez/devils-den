# -*- coding: utf-8 -*-
"""A VIATURA DE POLÍCIA (M4a, os veículos novos; proposta do agente): a base do sedã (lab/gera_carros.py,
seda()) com a farda da polícia, sem palavra nenhuma escrita ("sem palavras, sem país", pedido do dono):

- a FAIXA na cor 2 ao longo do lado inteiro (y 8..11), nos para-lamas, nas portas e na traseira;
- a ESTRELA dourada (C9A440, o ouro do letreiro da delegacia) nas portas da frente, num adesivo plano rente
  à lataria (a face de cada faixa da porta, de 5 px de alto no máximo, deixaria a estrela pequena demais; a
  porta fica 0,2 px para dentro, e o adesivo não aumenta a largura);
- a GRADE de divisão atrás dos bancos da frente (malha vazada);
- os ACESSÓRIOS (o jogo liga ou desliga cada um por viatura, para nenhuma ser igual à outra):
  o giroflex no teto (vermelho e azul) e o impulsor (o para-choque de impulsão, na frente).

Medidas: 68 x 28 x 23 px sem os acessórios (4,25 x 1,75 x 1,45 m: o comprimento na escala 0,9 da frota,
como o sedã); com o giroflex, 25 de alto; com o impulsor, 1 px a mais na frente (z -35).
As zonas dos amassados seguem as divisas do sedã (scratchpad desenho_amassados.md, seção 3): à frente
da dobradiça da porta (z -9) é a frente; de z 18 para trás, a traseira; o teto é a chapa de cima; as
portas e as colunas são os lados.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import gera_carros as gc  # noqa: E402

MEIO = 14           # a metade da largura (px)
ESTRELA = "C9A440"  # o ouro da estrela (o mesmo do letreiro da delegacia)

META = {
    "tipo": "POLICIA",
    "comprimento": 68,
    "largura": 28,
    "perfil": [[-34, -11, 13], [-11, 18, 23], [18, 34, 14]],
    "alturaMaxima": 23,
    "eixoFrente": -22,
    "eixoTras": 22,
    "raio": 4,
    # a tampa do porta-malas, presa na frente dela, levanta como a do sedã (SEDA, 1.2F)
    "abertura": 1.2,
    "tampaDeLado": False,
    "portas": 7,
    "massa": 1.4,           # a viatura (sedã reforçado, ~1,6 t) contra o hatch (~1,1 t)
    "amassa": True,
    "fundoSemRodas": 3,
    "extras": {"giroflex": 0.85, "impulsor": 0.70},
    # as fardas: a cor da lataria e a cor 2 (a faixa) andam juntas, por cidade (a vila só usa A e C)
    "cores": [["D8D6CE", 45], ["2E2F31", 25], ["A9ABAD", 20], ["2C3E66", 10]],
    "cores2": {"D8D6CE": "2C3E66", "2E2F31": "D8D6CE", "A9ABAD": "2C3E66", "2C3E66": "D8D6CE"},
    "notas": (
        "Base do sedã (mesmos eixos, mesma cabine, o porta-malas preso na frente dele: abertura +1,2 em xRot). "
        "A faixa é pintura2 (tinge com a cor 2): o renderer precisa da 4a passada (policia_pintura2.png). A cor "
        "e a cor 2 vêm em PAR (a farda): A branco D8D6CE + marinho 2C3E66 45%, B preto 2E2F31 + branco 25%, C "
        "prata A9ABAD + marinho 20%, D marinho 2C3E66 + branco 10% (vila: A 70%, C 30%). Extras: extra_giroflex "
        "(85%, sobe a altura para 25 em z -2..2) e extra_impulsor (70%, passa 1 px da frente: z -35..-34, de x -9 "
        "a 9); sem os dois, a viatura tem a caixa do sedã (68 x 28 x 23). A estrela é um adesivo plano em cada "
        "porta da frente (no grupo da porta: abre junto); vai em todas as viaturas, como a faixa (é a farda); as "
        "portas da frente estão 0,2 px para dentro. Sem engate atrás (o rascunho tinha; saiu para o comprimento "
        "ficar simétrico sem o impulsor). As zonas dos amassados: zF -9, zR 18, yc 13, ycT 14, yT 18 (como o sedã)."
    ),
}


def lado(m, nome, z0, z1, grupo="carro", zona=None, recuo=0.0):
    """Um painel do lado em três faixas, nos dois lados: o baixo (y 3..8) e o alto (y 11..13) na cor, a
    faixa (y 8..11) na cor 2. 'grupo' com LADO vira porta_esquerda / porta_direita; 'zona' None vira o
    lado (lado_e, lado_d); 'recuo' afunda o painel para dentro (a porta da frente, 0,2 px: o adesivo da
    estrela fica rente à lataria, e a largura do veículo não passa de 28)."""
    for ld, x, interno in (("e", -MEIO + recuo, "l"), ("d", MEIO - 1 - recuo, "o")):
        g = grupo.replace("LADO", "esquerda" if ld == "e" else "direita")
        z = zona or f"lado_{ld}"
        m.cubo(f"{nome}_baixo_{ld}", (x, 3, z0), (x + 1, 8, z1), faces={interno: "interior"}, grupo=g, zona=z)
        m.cubo(f"{nome}_faixa_{ld}", (x, 8, z0), (x + 1, 11, z1), "pintura2", faces={interno: "interior"}, grupo=g, zona=z)
        m.cubo(f"{nome}_alto_{ld}", (x, 11, z0), (x + 1, 13, z1), faces={interno: "interior"}, grupo=g, zona=z)


def modelo():
    m = gc.Modelo("policia", lado=256)
    m.abertura = META["abertura"]          # a prévia (lab/previa_carros.py) abre a tampa com este ângulo
    meio = MEIO
    # a lataria em três blocos (a frente com o capô, o miolo debaixo da cabine, a traseira debaixo da tampa)
    m.cubo("lataria_frente", (-meio + 1, 3, -33), (meio - 1, 13, -11), faces={"n": "frente", "b": "chassi"}, zona="frente")
    # os lados do miolo na cor (como a lataria do sedã): a porta amassada afunda 2 px para dentro dele, e com o
    # chassi ali a mossa virava um buraco preto (a revisão de 06/10/2026)
    m.cubo("lataria_miolo", (-meio + 1, 3, -11), (meio - 1, 13, 18), "chassi", faces={"c": "interior", "l": "pintura", "o": "pintura"})
    m.cubo("lataria_tras", (-meio + 1, 3, 18), (meio - 1, 13, 33), faces={"s": "traseira", "b": "chassi", "c": "interior"}, zona="traseira")
    m.cubo("para_choque_f", (-meio, 3, -34), (meio, 6, -33), "plastico", zona="frente")
    m.cubo("para_choque_t", (-meio, 3, 33), (meio, 6, 34), "plastico", zona="traseira")
    # os lados: o para-lama (frente), a porta da frente (abre), a porta de trás e a traseira, com a faixa
    m.grupo("porta_esquerda", (-meio, 8, -9))
    m.grupo("porta_direita", (meio, 8, -9))
    lado(m, "para_lama", -33, -9, zona="frente")
    lado(m, "porta", -9, 5, grupo="porta_LADO", recuo=0.2)
    lado(m, "porta_tras", 5, 18)
    lado(m, "traseira", 18, 33, zona="traseira")
    # a cabine: o teto, as colunas (A, B e C), os vidros
    m.cubo("teto", (-meio, 22, -11), (meio, 23, 18), faces={"b": "interior"}, zona="teto")
    for z in (-11, 5, 17):
        for ld, x, interno in (("e", -meio, "l"), ("d", meio - 1, "o")):
            m.cubo(f"coluna_{ld}{z}", (x, 13, z), (x + 1, 22, z + 1), faces={interno: "interior"}, zona=f"lado_{ld}")
    m.cubo("para_brisa", (-meio + 1, 13, -10.5), (meio - 1, 22, -10.5), "vidro")
    m.cubo("vidro_traseiro", (-meio + 1, 13, 17.5), (meio - 1, 22, 17.5), "vidro")
    m.cubo("vidro_porta_e", (-meio + 0.5, 13, -9), (-meio + 0.5, 22, 5), "vidro", grupo="porta_esquerda")
    m.cubo("vidro_porta_d", (meio - 0.5, 13, -9), (meio - 0.5, 22, 5), "vidro", grupo="porta_direita")
    m.cubo("vidro_tras_e", (-meio + 0.5, 13, 6), (-meio + 0.5, 22, 17), "vidro")
    m.cubo("vidro_tras_d", (meio - 0.5, 13, 6), (meio - 0.5, 22, 17), "vidro")
    # dentro: os bancos e a grade de divisão (o preso vai atrás)
    gc.bancos(m, 13, -3, 9, meio)
    # os encostos da frente iam até y 23, a face de cima no mesmo plano da do teto (22..23): no jogo as duas
    # brigam e o encosto aparece no teto. Acabam embaixo do teto (a revisão de 06/10/2026)
    for c in m.cubos:
        if c["nome"].startswith("encosto_") and c["ate"][1] > 22:
            c["ate"][1] = 22
    m.cubo("grade_divisoria", (-meio + 1, 13, 4), (meio - 1, 22, 5), "grade")
    # a estrela nas portas da frente: o adesivo plano, rente à lataria, 0,2 px para fora da porta (que está
    # recuada 0,2 px); abre com a porta
    m.cubo("estrela_e", (-meio, 4, -6), (-meio, 12, 2), "nada", faces={"o": f"nada+estrela:{ESTRELA}"}, grupo="porta_esquerda")
    m.cubo("estrela_d", (meio, 4, -6), (meio, 12, 2), "nada", faces={"l": f"nada+estrela:{ESTRELA}"}, grupo="porta_direita")
    # a tampa do porta-malas, presa na frente dela
    m.grupo("porta_malas", (0, 14, 19))
    m.cubo("tampa", (-meio + 1, 13, 19), (meio - 1, 14, 33), faces={"b": "interior"}, grupo="porta_malas", zona="traseira")
    # o giroflex (acessório): a lente vermelha, o meio escuro, a lente azul, em cima do banco da frente
    m.grupo("extra_giroflex", (0, 23, 0))
    m.cubo("giroflex_vermelho", (-9, 23, -2), (-1, 25, 2), "luz:B02A22", grupo="extra_giroflex")
    m.cubo("giroflex_meio", (-1, 23, -2), (1, 25, 2), "aco_escuro", grupo="extra_giroflex")
    m.cubo("giroflex_azul", (1, 23, -2), (9, 25, 2), "luz:2A4AA0", grupo="extra_giroflex")
    # o impulsor (acessório): as duas barras na frente, os dois montantes meio pixel atrás delas (presos no
    # para-choque) e os apoios que entram na grade; todas as medidas inteiras (a caixa de UV do jogo usa a
    # medida exata, a do gerador a arredondada)
    m.grupo("extra_impulsor", (0, 4, -34))
    m.cubo("impulsor_barra_alta", (-9, 10, -35), (9, 11, -34), "aco_escuro", grupo="extra_impulsor")
    m.cubo("impulsor_barra_baixa", (-9, 6, -35), (9, 7, -34), "aco_escuro", grupo="extra_impulsor")
    for ld, x in (("e", -8), ("d", 6)):
        m.cubo(f"impulsor_montante_{ld}", (x, 4, -34.5), (x + 2, 12, -33.5), "aco_escuro", grupo="extra_impulsor")
        m.cubo(f"impulsor_apoio_{ld}", (x, 8, -33.5), (x + 2, 10, -32.5), "aco_escuro", grupo="extra_impulsor")
    gc.rodas(m, meio - 2, -22, 22)
    return m
