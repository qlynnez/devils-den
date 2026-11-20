# -*- coding: utf-8 -*-
"""Os testes das peças das famílias (a V2, pacote 2, 20/11/2026): python -m pytest lab/criaturas -q -p no:cacheprovider

O que o leitor do jogo pede (o formato 1: um grupo de cima com o pivô na base, os cubos sem giro, a UV dentro do quadro), o que o orçamento do
desenho conta (os cubos iguais em todas as variantes de uma base) e o que o mod tem (os arquivos em dia com o lab).
"""
import json
import os

from criaturas import corpo as CP
from criaturas import partes_base as PB


def test_cada_peca_monta_pelo_espelho_do_leitor():
    for p in PB.todas():
        bb = PB.bbmodel(p)
        raiz = CP.montar(bb)                                   # o espelho do LeitorDePecas + ModeloDoCarro.grupo: recusa o nome repetido
        assert list(raiz.filhos) == [p.nome], p.nome
        assert bb["devilsden"]["formato"] == PB.FORMATO and bb["devilsden"]["familia"] == p.familia
        assert bb["resolution"] == {"width": PB.LADO_UV, "height": PB.LADO_UV}


def test_a_maior_medida_e_os_cubos_por_base():
    cubos = {}
    for p in PB.todas():
        base = PB.base_de(p.nome)
        assert abs(p.maior_medida() - PB.MEDIDAS[base]) < 1e-6, p.nome
        n = sum(1 for _ in p.grupo.todos_os_cubos())
        assert cubos.setdefault(base, n) == n, p.nome
    assert set(cubos) == set(PB.MEDIDAS)


def test_a_uv_dentro_do_quadro_na_folga():
    for p in PB.todas():
        uvs = PB.empacotar(p)
        for c in p.grupo.todos_os_cubos():
            u, v = uvs[id(c)]
            w, h, d = (m * PB.FOLGA_UV for m in c.medidas)
            assert v >= PB.FAIXA_UV, p.nome
            assert u + 2 * (d + w) <= PB.LADO_UV + 1e-6 and v + d + h <= PB.LADO_UV + 1e-6, (p.nome, c.nome)


def test_o_mod_esta_em_dia_com_o_lab():
    assert PB.conferir() == []
    nomes = {p.nome + ".bbmodel" for p in PB.todas()}
    no_mod = {f for f in os.listdir(CP.BIBLIOTECA) if f.endswith(".bbmodel")}
    assert no_mod == nomes | {CP.NOME_DO_CORPO + ".bbmodel"}
    for f in nomes:
        bb = json.load(open(os.path.join(CP.BIBLIOTECA, f), encoding="utf-8"))
        assert bb["devilsden"]["gerado_por"] == PB.GERADOR
