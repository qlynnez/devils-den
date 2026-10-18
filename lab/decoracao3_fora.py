# -*- coding: utf-8 -*-
"""A DECORAÇÃO PARTE 3, A FAMÍLIA D-fora (a frente 1F da onda 1; o commit de reserva, 18/10/2026; o plano: docs/design/estudos/decoracao3/plano-onda1.md): os móveis novos da
1F, que o lab/gera_decoracao.py junta ao MOVEIS dele (moveis, variantes), e as texturas dela, que o lab/gera_texturas_decoracao.py junta ao
MATERIAIS (materiais). Os materiais da família levam o prefixo "d3f_". Só a 1F mexe aqui.

Por enquanto, PROVISÓRIO: cada id é uma caixa lisa da altura do formato do Mobilia, num material só (d3f_provisorio); a 1F troca pelos
desenhos. A ordem é a do bloco da 1F no Mobilia.
"""

# o id: (o nome em português, em inglês, a altura do formato em px, se tomba, a ferramenta)
IDS = {
    "torno_mecanico": ("Torno mecânico", "Lathe", 16, False, "pickaxe"),
    "latinha": ("Latinha", "Soda can", 2, False, "pickaxe"),
    "jornal_enrolado": ("Jornal enrolado", "Rolled newspaper", 2, False, "pickaxe"),
    "pilha_de_jornais": ("Pilha de jornais", "Newspaper bundle", 6, False, "pickaxe"),
    "revistas": ("Revistas", "Magazines", 1, False, "pickaxe"),
    "carrinho_de_bebe": ("Carrinho de bebê (vazio)", "Baby stroller (empty)", 14, True, "pickaxe"),
}


def materiais(t):
    """As texturas da família (o lab/gera_texturas_decoracao.py se passa em 't')."""
    return {"d3f_provisorio": t.metal((120, 128, 132))}


def moveis(g):
    """Os móveis da família (o lab/gera_decoracao.py se passa em 'g'): o nome, o desenho, se tomba e a ferramenta."""
    def caixa(altura):
        h = max(1, min(16, altura))
        return lambda: [g.B((3, 0, 3), (13, h, 13), "d3f_provisorio")]
    return {i: (pt, en, caixa(h), tomba, ferramenta) for i, (pt, en, h, tomba, ferramenta) in IDS.items()}


def variantes(g):
    """As variantes desenhadas da família (o VARIANTES do gerador; o número de cada uma é o da ficha da 1F no Mobilia). Nenhuma ainda."""
    return {}
