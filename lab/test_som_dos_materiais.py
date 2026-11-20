# -*- coding: utf-8 -*-
"""As provas do lab/som_dos_materiais.py (a Alpha jogável, a S0, o pacote 2, 20/11/2026): o SonsDosMateriais.java dá a todo material o
SoundType, o abrir e o fechar; o metal soa o metal gravado do jogo e a madeira a madeira; os nossos são campos static final; e, medido nos
arquivos do jogo (pula sem o cache de assets, o código do jogo ou o ffmpeg), o passo de cada material é diferente dos outros e cai na faixa
dos passos do jogo.

    python -m pytest lab/test_som_dos_materiais.py -q -p no:cacheprovider
"""
import os
import sys

import pytest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import som_dos_materiais as sm  # noqa: E402

DO_JOGO = {"ACO_PESADO": "NETHERITE_BLOCK", "CHAPA": "COPPER", "GRADE": "CHAIN", "METAL_MIUDO": "LANTERN", "MADEIRA": "WOOD",
           "MADEIRA_LEVE": "BAMBOO_WOOD", "MADEIRA_VELHA": "NETHER_WOOD", "TECIDO": "WOOL", "CERAMICA": "DECORATED_POT", "ENTULHO": "STONE",
           "METAL_AGUDO": "METAL"}
NOSSOS = {"PLASTICO", "PAPEL", "BORRACHA", "SACO", "VIDRO"}


@pytest.fixture(scope="module")
def sons():
    return sm.sons_dos_materiais()


def test_todo_material_tem_o_tipo_o_abrir_e_o_fechar(sons):
    por, _ = sons
    assert sorted(por) == sorted(sm.materiais()) and len(por) == 16
    for m, s in por.items():
        assert s["tipo"] and s["abrir"] and s["fechar"], m


def test_o_metal_soa_metal_e_a_madeira_soa_madeira(sons):
    por, _ = sons
    for m, tipo in DO_JOGO.items():
        assert por[m]["tipo"] == f"SoundType.{tipo}", m
    # o METAL do jogo (a pedra no tom 1,5) é só o METAL_AGUDO, que nenhum bloco usa (o lab/test_materiais_da_decoracao.py confere)
    assert [m for m, s in por.items() if s["tipo"] == "SoundType.METAL"] == ["METAL_AGUDO"]
    assert por["ACO_PESADO"]["abrir"] == "IRON_DOOR_OPEN" and por["CHAPA"]["abrir"] == "IRON_TRAPDOOR_OPEN"
    assert por["MADEIRA"]["abrir"] == "WOODEN_TRAPDOOR_OPEN" and por["MADEIRA"]["fechar"] == "WOODEN_TRAPDOOR_CLOSE"


def test_os_nossos_sao_campos_static_final(sons):
    por, nossos = sons
    assert {m for m, s in por.items() if not s["tipo"].startswith("SoundType.")} == NOSSOS
    for m in NOSSOS:
        assert por[m]["tipo"] in nossos, f"{m}: o SoundType nosso fora de um campo static final do SonsDosMateriais"
        vol, tom, eventos = nossos[por[m]["tipo"]]
        assert 0.2 <= vol <= 1.5 and 0.5 <= tom <= 2.0 and len(eventos) == 5, m


def test_cada_material_tem_o_seu_som(sons):
    por, _ = sons
    tipos = [s["tipo"] for m, s in por.items() if m != "METAL_AGUDO"]
    assert len(set(tipos)) == len(tipos) == 15, "dois materiais com o mesmo SoundType"


# ---------------------------------------------------------------------------------------------------- a medida (os arquivos do jogo)
medida = pytest.mark.skipif(not sm.disponivel(), reason="sem o cache de assets do Loom, o código do jogo ou o ffmpeg")


@pytest.fixture(scope="module")
def tabela():
    return {li["material"]: li for li in sm.tabela()}


@medida
def test_o_passo_de_cada_material_e_diferente(tabela):
    assert sm.passos_iguais(list(tabela.values())) == []


@medida
def test_o_passo_cai_na_faixa_dos_passos_do_jogo(tabela):
    menor, maior = sm.faixa_do_jogo(sm.referencia())
    for m, li in tabela.items():
        nivel = li["partes"]["passo"]["nivel"]
        assert menor <= nivel <= maior, f"{m}: o passo em {nivel:.1f} dBA, fora de {menor:.1f} a {maior:.1f}"


@medida
def test_o_metal_pisa_o_metal_gravado_e_o_vidro_estala(tabela):
    for m in ("ACO_PESADO", "CHAPA", "GRADE", "METAL_MIUDO"):
        assert not any(a.startswith("step/stone") for a in tabela[m]["partes"]["passo"]["arquivos"]), m
    assert all(a.startswith("random/glass") for a in tabela["VIDRO"]["partes"]["passo"]["arquivos"])
    assert all(a.startswith("step/stone") for a in tabela["METAL_AGUDO"]["partes"]["passo"]["arquivos"]), "o METAL de antes é a pedra"
