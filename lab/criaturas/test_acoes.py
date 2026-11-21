# -*- coding: utf-8 -*-
"""Os testes das ações da criatura (a V3, 20/11/2026; a lista da V3, a prova P-02). Rodar da raiz do projeto:

    python -m pytest lab/criaturas -q -p no:cacheprovider

O que se confere: o assado é da versão atual do trailer; os JSON do mod estão em dia com o assado (o --conferir); cada canal de cada JSON,
interpolado como o jogo interpola (a CATMULLROM do KeyframeAnimations, com as pontas presas), fica a ≤ 0,5° (a rotação) e ≤ 0,05 px (a
posição) de cada quadro assado; sem o giro fixo da cabeça nem a quebra do tronco do trailer (o contrato da V2); o bote e o recuo NO LUGAR;
o fim do levantar igual ao começo do rastejar; o laço do atordoado fecha. A nenhuma virada de junta e o maior passo de junta por quadro são
do JUnit (o AcoesDaCriaturaTest e o PassadaTest), na conta do jogo.
"""
import json
import math
import os
import sys

import pytest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from criaturas import acoes as AC  # noqa: E402
from criaturas import corpo as CP  # noqa: E402

pytestmark = pytest.mark.skipif(not os.path.exists(AC.ASSADO), reason="sem o assado das ações (python lab/criaturas/acoes.py --assar)")


@pytest.fixture(scope="module")
def tr():
    return CP.trailer()


@pytest.fixture(scope="module")
def assado():
    return AC.ler_assado()


@pytest.fixture(scope="module")
def jsons():
    saida = {}
    for nome in sorted(os.listdir(AC.PASTA_DAS_ACOES)):
        if nome.endswith(".json"):
            with open(os.path.join(AC.PASTA_DAS_ACOES, nome), encoding="utf-8") as fh:
                saida[nome[:-5]] = json.load(fh)
    return saida


def test_o_assado_e_da_versao_atual_do_trailer(tr, assado):
    assert assado["sha256"] == tr.SHA256


def test_os_json_do_mod_estao_em_dia(tr, assado, jsons):
    gerados = AC.gerar(assado, tr)
    assert set(gerados) == set(jsons)
    for nome, dado in gerados.items():
        with open(os.path.join(AC.PASTA_DAS_ACOES, nome + ".json"), encoding="utf-8") as fh:
            assert fh.read() == AC.texto_json(dado), nome


def _assada(nome, assado, tr):
    """O assado da ação (o enterrar é o sair da terra invertido) e a ação."""
    for a in AC.acoes(tr):
        if a.nome == nome:
            return assado["acoes"][nome], a
        if a.inverter_para and a.inverter_para[0] == nome:
            return AC.invertida(assado["acoes"][a.nome], a.inverter_para[1]), a
    raise KeyError(nome)


def test_o_json_contra_o_assado(tr, assado, jsons):
    """P-02: todo canal de todo JSON, no tempo de cada quadro assado, como o jogo interpola."""
    pior = {}
    for nome, dado in jsons.items():
        assada, a = _assada(nome, assado, tr)
        n = assada["q1"] - assada["q0"] + 1
        for osso, canais in dado["ossos"].items():
            for canal, chave, tol in (("rotacao", "rotacao", AC.TOL_ROT), ("posicao", "posicao", AC.TOL_POS)):
                if canal not in canais:
                    continue
                quadros = assada[chave][osso]
                if dado["camada"] == "soma":
                    quadros = [[x - y for x, y in zip(v, quadros[0])] for v in quadros]
                ch = [(q[0], tuple(q[1:])) for q in canais[canal]]
                for i in range(n):
                    v = AC.avaliar(ch, i / AC.QPS)
                    e = max(abs(p - q) for p, q in zip(v, quadros[i]))
                    pior[(nome, canal)] = max(pior.get((nome, canal), 0.0), e)
                    # o arredondamento do JSON (0,001° e 0,0001 px) entra na conta
                    assert e <= tol + 2e-3, (nome, osso, canal, i, e)
    for (nome, canal), e in sorted(pior.items()):
        print(f"[V3] {nome:14s} {canal:8s} o pior erro contra o assado: {e:.3f}")


def test_sem_o_giro_nem_a_quebra_do_trailer(jsons):
    """O contrato da V2: o giro da cabeça (100° no rastejar) e a quebra do tronco_b (38, 28, 24) vêm do genoma, não das ações."""
    # o giro do trailer é o ry dele, em volta do eixo de trás: no jogo, o zRot (o 3º ângulo; C·Ry·Cᵀ = Rz)
    for nome, teto in (("rastejar", 12.0), ("espera", 12.0), ("bote", 50.0), ("aviso", 75.0)):
        cab = jsons[nome]["ossos"]["cabeca"]["rotacao"]
        # o bote endireita a cabeça (o trailer: de 100 a 55, "a cabeça endireita para a frente"); o aviso gira por cima até ~72 (o 2º tranco)
        assert max(abs(q[3]) for q in cab) < teto, nome
        tb = jsons[nome]["ossos"].get("tronco_b", {}).get("rotacao", [[0, 0, 0, 0]])
        assert max(max(abs(x) for x in q[1:]) for q in tb) < 35.0, nome


def test_o_bote_e_o_recuo_no_lugar(jsons):
    """A entidade anda sozinha: o quadril não leva o corpo para a frente (o posVec: o 3º número é o y do trailer, para trás)."""
    for nome in ("bote", "recuo"):
        pos = jsons[nome]["ossos"]["quadril"]["posicao"]
        assert min(q[3] for q in pos) >= -2.0 - 1e-3 and max(q[3] for q in pos) <= 3.0 + 1e-3, nome


def test_as_pontas_das_acoes_novas(tr, assado):
    """O levantar acaba no rastejar(0) plantado (a volta ao andar sem salto) e o laço do atordoado fecha."""
    lev = assado["acoes"]["levantar"]
    sair = assado["acoes"]["sair_da_terra"]
    for osso in ("quadril", "tronco_a", "pescoco_a", "cabeca", "mandibula"):
        assert lev["rotacao"][osso][-1] == pytest.approx(sair["rotacao"][osso][-1], abs=0.05), osso
    at = assado["acoes"]["atordoado"]
    i0, i1 = 11, 47
    for osso, v in at["rotacao"].items():
        # a MESMA rotação (o braço perto do cardã passa a outro Euler equivalente no caminho: o desenrolado segue o caminho)
        a = CP.rot_do_jogo(*(math.radians(c) for c in v[i0]))
        b = CP.rot_do_jogo(*(math.radians(c) for c in v[i1]))
        assert abs(a - b).max() < 1e-3, osso


def test_a_parte_em_laco_fecha_nas_pontas(jsons):
    """O pedido do integrador (21/11/2026): o recuo e o atordoado acabam a parte em laço igual ao começo (cada osso e cada alvo; a volta não
    pula) e, no recuo, as mãos e os pés ficam parados no laço (antes andavam 6 px em relação à raiz e pulavam na volta)."""
    for nome in ("recuo", "atordoado"):
        dado = jsons[nome]
        de, ate = dado["laco"]["de"], dado["laco"]["ate"]
        canais = [(o + "/" + c, ch) for o, cs in dado["ossos"].items() for c, ch in cs.items()]
        canais += [("alvo " + k, ch) for k, ch in dado["alvos"].items()]
        for onde, ch in canais:
            chaves = [(q[0], tuple(q[1:])) for q in ch]
            v0, v1 = AC.avaliar(chaves, de), AC.avaliar(chaves, ate)
            assert max(abs(x - y) for x, y in zip(v0, v1)) <= 0.01, (nome, onde, v0, v1)
    for k, ch in jsons["recuo"]["alvos"].items():
        chaves = [(q[0], tuple(q[1:])) for q in ch]
        de, ate = jsons["recuo"]["laco"]["de"], jsons["recuo"]["laco"]["ate"]
        fim = AC.avaliar(chaves, ate)
        for i in range(57):
            v = AC.avaliar(chaves, de + (ate - de) * i / 56)
            assert max(abs(x - y) for x, y in zip(v, fim)) <= 0.5, (k, i, v, fim)
