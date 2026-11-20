# -*- coding: utf-8 -*-
"""As provas do lab/materiais_da_decoracao.py (a Alpha jogável, a S0, o pacote 1, 20/11/2026): todo bloco tem material, nenhuma conta incerta
sem decisão, nenhum metal com nome de vidro, louça, plástico ou pneu, todo material com bloco (um zero é defeito), a tabela em dia e o bloco
Java que o pacote 2 grava lido de volta igual.

    python -m pytest lab/test_materiais_da_decoracao.py -q -p no:cacheprovider
"""
import collections
import os
import shutil
import sys

import pytest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import materiais_da_decoracao as md  # noqa: E402


@pytest.fixture(scope="module")
def linhas():
    return md.tabela()


@pytest.fixture(scope="module")
def deco(linhas):
    return [li for li in linhas if li["mod"] == "decoracao"]


def test_todo_movel_tem_material_em_toda_variante(deco):
    por = collections.defaultdict(list)
    for li in deco:
        por[li["java"]].append(int(li["variante"]))
    assert list(por) == md.ordem_da_mobilia(), "um móvel por enum, na ordem do Mobilia.java"
    for java, vs in por.items():
        assert vs == list(range(len(vs))), f"{java}: as variantes de 0 a n, sem buraco"
        assert len(vs) <= 16, f"{java}: no máximo 16 (o MAXIMO 15 do BlocoMovelComVariante)"
    for li in deco:
        assert li["material"] in md.MATERIAIS and li["material"] != "METAL_AGUDO", f"{li['bloco']}:{li['variante']}"


def test_nenhuma_conta_incerta_sem_decisao(linhas):
    assert md.incertas(linhas) == [], "a conta sem certeza pede o ajuste do agente ou a dúvida do dono"


def test_toda_textura_tem_classe(deco):
    pintores = md._pintores()
    usadas = set()
    for li in deco:
        for modelo in md.modelos_do_movel(li["bloco"])[int(li["variante"])]:
            usadas.update(md.medidas(modelo)["volume"])
    classes = {t: md.classe_da_textura(t, pintores)[0] for t in usadas}
    assert set(classes.values()) <= set(md.CLASSES)
    sem = sorted(t for t, c in classes.items() if c == "indefinido")
    assert sem == [], f"as texturas sem material: {sem}"


def test_os_materiais_sao_os_do_nucleo():
    assert md.materiais_do_nucleo() == md.MATERIAIS, "o enum som/Material.java mudou: a lista MATERIAIS daqui segue o núcleo"
    assert set(md.DA_CLASSE.values()) <= set(md.MATERIAIS)


NOMES_QUE_NAO_SAO_METAL = ("vidro", "louca", "ceramica", "plastico", "pneu", "garrafa", "espelho", "papel", "sofa", "colchao", "saco")


def test_nenhum_metal_com_nome_de_vidro_louca_plastico_ou_pneu(linhas):
    for li in linhas:
        if li["material"] in md.METAIS:
            assert not any(p in li["bloco"] for p in NOMES_QUE_NAO_SAO_METAL), f"{li['bloco']}:{li['variante']} é {li['material']}"


def test_todo_material_tem_bloco(linhas):
    blocos, _ = md.contagem(linhas)
    for m in md.MATERIAIS:
        if m != "METAL_AGUDO":
            assert blocos[m] > 0, f"o material {m} sem nenhum bloco (um zero na medida é defeito)"
    assert blocos["METAL_AGUDO"] == 0, "a S0 não usa o METAL de hoje"


@pytest.mark.parametrize("bloco, material", [
    ("mesa_de_escritorio", "MADEIRA"), ("geladeira", "CHAPA"), ("fogao", "CHAPA"), ("sofa", "TECIDO"), ("privada", "CERAMICA"),
    ("pneu_solto", "BORRACHA"), ("saco_de_lixo", "SACO"), ("papelada", "PAPEL"), ("garrafas_quebradas", "VIDRO"),
    ("armario_de_armas", "ACO_PESADO"), ("grade_de_cela", "GRADE"), ("castical", "METAL_MIUDO"), ("banco_de_igreja", "MADEIRA_VELHA"),
    ("banca_de_caixotes", "MADEIRA_LEVE"), ("entulho_solto", "ENTULHO"), ("cadeira_de_plastico", "PLASTICO"),
])
def test_os_de_referencia(deco, bloco, material):
    assert next(li["material"] for li in deco if li["bloco"] == bloco and li["variante"] == "0") == material


def test_os_ajustes_e_as_duvidas_apontam_para_o_que_existe(linhas, deco):
    variantes = collections.Counter(li["bloco"] for li in deco)
    for mid, aj in md.AJUSTES.items():
        assert mid in variantes, f"o ajuste de um móvel que não existe: {mid}"
        assert aj.get("porque"), f"{mid}: o ajuste sem o porquê"
        for v in aj.get("variantes", {}):
            assert v < variantes[mid], f"{mid}: a variante {v} não existe (são {variantes[mid]})"
        assert aj.get("duvida", "camas") in md.DUVIDAS
    usadas = {li["duvida"] for li in linhas if li["duvida"]}
    assert usadas == set(md.DUVIDAS), "toda dúvida com bloco, e todo bloco com dúvida que existe"
    fora = {li["bloco"] for li in linhas if li["mod"] != "decoracao"}
    assert set(md.FORA) <= fora, f"a tabela FORA com bloco que não existe: {sorted(set(md.FORA) - fora)}"


def test_os_de_fora_cobrem_as_ruinas_e_o_carro(linhas):
    fora = [li for li in linhas if li["mod"] != "decoracao"]
    blocos = {(li["mod"], li["bloco"]) for li in fora}
    assert len({b for m, b in blocos if m == "carros"}) >= 22 and len({b for m, b in blocos if m == "ruinas"}) >= 251
    for li in fora:
        assert li["material"] in md.MATERIAIS and li["material"] != "METAL_AGUDO", li["bloco"]
        assert li["origem"] in ("fica", "muda", "estado", "duvida")
    # o carro segue um bloco só, de chapa; o plastico() das Ruínas deixa de soar madeira
    mat = {li["bloco"]: li["material"] for li in fora if not li["variante"]}
    assert mat["carro"] == "CHAPA" and mat["parte_do_carro"] == "CHAPA"
    assert mat["contentor_ibc"] == mat["bombona"] == mat["cadeira_de_plastico"] == "PLASTICO"


def test_o_material_no_estado_cobre_todos_os_valores(linhas):
    for bid, regra in md.FORA.items():
        if len(regra) == 3:
            valores = [int(li["variante"].split("=")[1]) for li in linhas if li["bloco"] == bid and li["variante"]]
            assert valores == list(range(len(valores))) and len(valores) >= 2, bid


def test_o_tsv_esta_em_dia(linhas):
    with open(md.TSV, encoding="utf-8") as f:
        assert f.read() == md.tsv(linhas), "rode python lab/materiais_da_decoracao.py"


def test_o_bloco_java_grava_e_le_de_volta(linhas, tmp_path):
    copia = tmp_path / "MateriaisDaMobilia.java"
    shutil.copy(md.MATERIAIS_JAVA, copia)
    with open(copia, encoding="utf-8") as f:
        antes = f.read()
    assert md.gravar_java(str(copia), linhas)
    assert md.ler_java(str(copia)) == md._esperado(linhas)
    assert not md.gravar_java(str(copia), linhas), "gravar de novo não muda nada"
    with open(copia, encoding="utf-8") as f:
        depois = f.read()
    # fora do bloco, o arquivo fica igual (os métodos material(m), material(m, v) e deHoje(m) do pacote 2)
    corte = antes.index(md.MARCA)
    assert depois[:corte] == antes[:corte]
    assert antes[antes.index("\n\t}\n", corte):] == depois[depois.index("\n\t}\n", depois.index(md.MARCA)):]
    do_movel, variantes = md.ler_java(str(copia))
    assert len(do_movel) == len(md.ordem_da_mobilia())
    por = md.por_movel(linhas)
    for java, lista in variantes.items():
        assert lista == por[java] and len(set(lista)) > 1
