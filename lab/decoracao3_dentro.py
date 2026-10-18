# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FAMÍLIA D-dentro (a frente 1D da onda 1; o commit de reserva, 18/10/2026; o plano: docs/design/estudos/decoracao3/plano-onda1.md): os móveis novos da
1D, que o lab/gera_decoracao.py junta ao MOVEIS dele (moveis, variantes), e as texturas dela, que o lab/gera_texturas_decoracao.py junta ao
MATERIAIS (materiais). Os materiais da família levam o prefixo "d3d_". Só a 1D mexe aqui.

Por enquanto, PROVISÓRIO: cada id é uma caixa lisa da altura do formato do Mobilia, num material só (d3d_provisorio); a 1D troca pelos
desenhos. A ordem é a do bloco da 1D no Mobilia.
"""

# o id: (o nome em português, em inglês, a altura do formato em px, se tomba, a ferramenta)
IDS = {
    "buffet": ("Buffet (balcão térmico)", "Buffet counter", 16, False, "pickaxe"),
    "maca": ("Maca", "Gurney", 12, True, "pickaxe"),
    "tv_no_suporte": ("TV no suporte", "Wall-mounted TV", 1, False, "pickaxe"),
    "colchao_no_chao": ("Colchão no chão", "Mattress on the floor", 2, False, "pickaxe"),
    "tanque_de_lavar": ("Tanque de lavar", "Laundry sink", 14, False, "pickaxe"),
    "balcao_de_check_in": ("Balcão do check-in", "Check-in counter", 16, False, "pickaxe"),
    "assento_de_embarque": ("Assento de embarque", "Departure lounge seats", 14, True, "pickaxe"),
    "prateleiras_caidas": ("Prateleiras caídas", "Fallen shelves", 2, False, "pickaxe"),
    "produtos_no_chao": ("Produtos no chão", "Products on the floor", 3, False, "pickaxe"),
    "berco": ("Berço", "Crib", 14, True, "pickaxe"),
}


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    return {"d3d_provisorio": t.metal((132, 128, 120))}


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    def caixa(altura):
        h = max(1, min(16, altura))
        return lambda: [g.B((3, 0, 3), (13, h, 13), "d3d_provisorio")]
    return {i: (pt, en, caixa(h), tomba, ferramenta) for i, (pt, en, h, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 1D no Mobilia). Nenhuma ainda."""
    return {}
