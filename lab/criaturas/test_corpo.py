# -*- coding: utf-8 -*-
"""Os testes da conversão do corpo (a V1, o pacote 1, 19/11/2026). Rodar da raiz do projeto:

    python -m pytest lab/criaturas -q -p no:cacheprovider

O que se confere (o pedido V1, 4.1 item 4): as contas do trailer (o levantamento da criatura, 3.1 e 3.2); os nomes únicos e toda peça na
árvore; os eixos trocados e cada caixa no espaço do osso; as formas como estados; a altura de pé e rastejando (± 2%); a UV dentro do quadro;
e a convenção do sinal pela geometria num caso torto (os cantos de cada bloco no jogo contra a malha do Blender, nas 4 poses e nas 3 formas,
e o sinal trocado de propósito tem de aparecer). A verdade do Blender é o assado (lab/criaturas/corpo_assado.json, o --assar do
lab/gera_criatura.py); a do jogo é o espelho do leitor e do ModelPart (corpo.montar, corpo.posar, corpo.cantos_no_modelo).
"""
import copy
import json
import math
import os
import sys

import numpy as np
import pytest

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from criaturas import corpo as CP  # noqa: E402

# as medidas do levantamento da criatura (3.1), feitas no Blender em 19/11/2026: a altura do desenho em metros, por forma
DE_PE = {"a": 2.18, "b": 2.16, "c": 2.24}
RASTEJANDO = {"a": 1.21, "b": 1.31, "c": 1.27}
TOPO_RETO = {"a": 2.55, "b": 2.60, "c": 2.53}          # o esqueleto reto: o alto com as massas (43,6, 44,4 e 43,2 px)
TOL = 0.02                                            # ± 2% (o pedido)


@pytest.fixture(scope="module")
def corpo():
    return CP.corpo_do_trailer()


@pytest.fixture(scope="module")
def assado():
    return CP.ler_assado()


@pytest.fixture(scope="module")
def bb():
    with open(CP.ARQUIVO_DO_CORPO, encoding="utf-8") as fh:
        return json.load(fh)


# ---------------------------------------------------------------------------------------------- as contas e o arquivo em dia
def test_as_contas_do_trailer(corpo):
    """149 blocos: 93 iguais nas 3 formas, 56 que mudam (24 somem em alguma, 32 mudam de tamanho ou de lugar); A 129, B 146, C 147."""
    bl = corpo.blocos
    assert len(bl) == 149
    assert sum(1 for b in bl if b.fixo) == 93
    muda = [b for b in bl if not b.fixo]
    assert (len(muda), sum(1 for b in muda if b.some), sum(1 for b in muda if not b.some)) == (56, 24, 32)
    assert [sum(1 for b in bl if b.formas[i] is not None) for i in range(3)] == [129, 146, 147]
    assert len(corpo.ossos) == 44                      # os 50 do Blender menos os 6 alvos do IK
    assert len(corpo.carocos) == 47                    # os 56 que mudam menos os 9 do 6º braço (o estado do ombro)
    assert set(corpo.bracos) == {"braco_c_e_1"}
    assert sum(len(p.cubos) for p in corpo.partes.values()) == 149


def test_o_assado_e_da_versao_atual_do_trailer(corpo, assado):
    assert assado["sha256"] == corpo.sha256, ("o lab/video/criatura.py (da sessão de vídeo) mudou desde o assado: o corpo do jogo só segue o "
                                              "trailer novo com o sim (a trava de coerência); com ele, python lab/gera_criatura.py --assar")


def test_o_arquivo_do_mod_esta_em_dia(corpo, assado, bb):
    """O .bbmodel do mod é o que o gerador escreveria agora (a textura comparada pelos pixels, não pelos bytes do PNG)."""
    import gera_criatura
    novo, _c = gera_criatura.gerar()
    assert gera_criatura.comparavel(bb) == gera_criatura.comparavel(novo), "rode python lab/gera_criatura.py"


# ---------------------------------------------------------------------------------------------- os nomes e a árvore
def test_nomes_unicos_e_toda_peca_na_arvore(corpo, bb):
    raiz = CP.montar(bb)
    nomes = [p.nome for p in raiz.todas()][1:]
    assert len(nomes) == len(set(nomes)) == len(corpo.partes) == 91
    assert set(nomes) == set(corpo.partes)
    # os nomes dos ossos são os do contrato da V0 (os do trailer, sem os alvos)
    assert {n for n, _p, _c in CP.ossos_do_trailer()} <= set(nomes)
    assert not any(n.startswith("alvo_") for n in nomes)
    blocos = [b for p in raiz.todas() for b in p.blocos]
    assert sorted(blocos) == list(range(149))          # todo bloco do trailer montado, uma vez só
    # cada grupo do .bbmodel pendurado no pai certo
    pais = {}

    def anda(p):
        for f in p.filhos.values():
            pais[f.nome] = p.nome or None
            anda(f)
    anda(raiz)
    assert all(pais[n] == corpo.partes[n].pai for n in corpo.partes)


def test_o_nome_repetido_e_recusado(bb):
    """O addOrReplaceChild troca em silêncio o filho de mesmo nome (PartDefinition.java:26-30): o leitor recusa em voz alta."""
    ruim = copy.deepcopy(bb)
    tronco = ruim["outliner"][0]["children"][0]["children"]
    grupos = [g for g in tronco if isinstance(g, dict)]
    grupos[0]["name"] = "quadril"
    with pytest.raises(ValueError, match="duas vezes"):
        CP.montar(ruim)


# ---------------------------------------------------------------------------------------------- os eixos e o espaço do osso
def _caixas_do_jogo(raiz):
    """{bloco: (min, max)} em px do trailer, das caixas visíveis montadas e postas."""
    out = {}
    for _p, bloco, cantos in CP.cantos_no_modelo(raiz):
        t = CP.modelo_para_trailer(cantos)
        out[bloco] = (t.min(axis=0), t.max(axis=0))
    return out


def test_os_eixos_e_cada_caixa_no_espaco_do_osso(corpo, bb):
    """No repouso, cada caixa montada pelo leitor (o pivô somado pela árvore, a caixa em relação ao pivô) volta ao lugar do trailer."""
    raiz = CP.montar(bb)
    for i, f in enumerate(CP.FORMAS):
        CP.posar(raiz, bb, f)
        caixas = _caixas_do_jogo(raiz)
        existem = {b.indice for b in corpo.blocos if b.formas[i] is not None}
        assert set(caixas) == existem, f"forma {f}: os blocos visíveis não são os que existem nela"
        pior = max(float(np.abs(np.concatenate(caixas[b.indice]) - np.array(b.formas[i])).max()) for b in corpo.blocos if b.indice in existem)
        assert pior < 1e-3, f"forma {f}: uma caixa saiu do lugar do trailer em {pior:.4f} px"
    # o pivô de cada parte no modelo é a cabeça do osso (ou o meio do caroço) com X = x, Y = 24 - z, Z = y
    for p in raiz.todas():
        if not p.nome:
            continue
        esperado = corpo.partes[p.nome].pivo
        pai = corpo.partes[p.nome].pai
        base = corpo.partes[pai].pivo if pai else (0.0, 0.0, CP.CHAO)
        rel = (esperado[0] - base[0], -(esperado[2] - base[2]), esperado[1] - base[1])
        assert max(abs(a - b) for a, b in zip(p.pose_inicial[0], rel)) < 1e-3, p.nome


def test_as_formas_sao_estados(corpo, bb):
    """A forma A esconde o 6º braço inteiro pelo osso do ombro (nunca a escala 0 desenhada) e os 7 caroços sorteados que só a B e a C têm;
    a B e a C mostram tudo o que existe nelas."""
    raiz = CP.montar(bb)
    por_nome = {p.nome: p for p in raiz.todas()}
    CP.posar(raiz, bb, "a")
    assert not por_nome["braco_c_e_1"].visivel
    escondidos = {n for n, p in por_nome.items() if not p.visivel}
    assert escondidos == {"braco_c_e_1"} | {p.nome for p in corpo.carocos if p.estados["a"] is None}
    for f in ("b", "c"):
        CP.posar(raiz, bb, f)
        assert por_nome["braco_c_e_1"].visivel
        assert {n for n, p in por_nome.items() if not p.visivel} == {p.nome for p in corpo.carocos if p.estados[f] is None}


# ---------------------------------------------------------------------------------------------- as alturas
@pytest.mark.parametrize("forma", CP.FORMAS)
def test_a_altura_de_pe_e_rastejando(bb, forma):
    raiz = CP.montar(bb)
    CP.posar(raiz, bb, forma, "de_pe")
    de_pe = CP.medida_no_jogo(raiz)["altura"]
    CP.posar(raiz, bb, forma, "rastejar")
    rastejando = CP.medida_no_jogo(raiz)["altura"]
    assert abs(de_pe / DE_PE[forma] - 1) <= TOL, f"de pé: {de_pe:.3f} m contra {DE_PE[forma]}"
    assert abs(rastejando / RASTEJANDO[forma] - 1) <= TOL, f"rastejando: {rastejando:.3f} m contra {RASTEJANDO[forma]}"
    assert 2.16 * (1 - TOL) <= de_pe <= 2.24 * (1 + TOL)
    assert 1.21 * (1 - TOL) <= rastejando <= 1.31 * (1 + TOL)
    # o esqueleto reto (o repouso do modelo): o topo das massas
    CP.posar(raiz, bb, forma)
    assert abs(CP.medida_no_jogo(raiz)["max"][1] / TOPO_RETO[forma] - 1) <= TOL
    # de pé, os pés no chão do jogo (o 0,001 do translate de 1,501 vezes 0,9375)
    CP.posar(raiz, bb, forma, "de_pe")
    assert abs(CP.medida_no_jogo(raiz)["min"][1]) < 0.01


# ---------------------------------------------------------------------------------------------- a UV
def test_a_uv_dentro_do_quadro_e_sem_sobrepor(corpo, bb):
    """A pegada da UV de caixa (2(d + w) x (d + h) a partir do uv_offset, como o ModelPart.Cube) de cada cubo, na maior forma do caroço, cabe
    em 128 x 128 e não invade a vizinha (a lição a-uv-fora-do-quadro-le-o-vizinho)."""
    assert bb["resolution"] == {"width": CP.LADO_UV, "height": CP.LADO_UV}
    raiz = CP.montar(bb)
    ret = []
    for p in raiz.todas():
        for (_x, _y, _z, w, h, d, u, v), bloco in zip(p.caixas, p.blocos):
            assert float(u).is_integer() and float(v).is_integer()
            maiores = [CP.ilha_da_uv(f) for f in corpo.blocos[bloco].formas if f is not None]
            largura = max(max(m[0] for m in maiores), 2 * (d + w))
            altura = max(max(m[1] for m in maiores), d + h)
            assert 0 <= u and u + largura <= CP.LADO_UV + 1e-9 and 0 <= v and v + altura <= CP.LADO_UV + 1e-9, f"o bloco {bloco} sai do quadro"
            ret.append((u, v, u + largura, v + altura, bloco))
    ret.sort()
    for i, a in enumerate(ret):
        for b in ret[i + 1:]:
            if b[0] >= a[2] - 1e-9:
                break
            assert b[1] >= a[3] - 1e-9 or a[1] >= b[3] - 1e-9, f"as ilhas dos blocos {a[4]} e {b[4]} se sobrepõem"


# ---------------------------------------------------------------------------------------------- o sinal, num caso torto
def test_o_fk_do_trailer_bate_com_o_assado(assado):
    """A conta do FK (Euler YXZ do trailer -> C·R·Cᵀ -> Z, Y, X do jogo) contra o que o Blender pôs, osso a osso, nas 4 poses (todas tortas:
    o tronco_b de (38, 28, 24), a cabeça de (10, 100, 25)...)."""
    tr = CP.trailer()
    ik = CP.ossos_de_ik(tr)
    pior = 0.0
    for nome in CP.POSES:
        pose = CP.pose_do_assado(assado, nome)
        for n, _pai, _cab in CP.ossos_do_trailer(tr):
            if n in ik or n == "raiz":
                continue
            r1 = CP.rot_do_jogo(*(math.radians(a) for a in CP.rotacao_do_jogo(tr.POSES[nome].get(n, (0, 0, 0)))))
            r2 = CP.rot_do_jogo(*(math.radians(a) for a in pose[n][0]))
            pior = max(pior, float(np.abs(r1 - r2).max()))
    assert pior < 1e-5


@pytest.mark.parametrize("pose", CP.POSES)
def test_os_cantos_no_jogo_batem_com_a_malha_do_blender(corpo, assado, bb, pose):
    """Cada bloco posto pelo jogo (o leitor, as animações e o ModelPart) contra a mesma caixa na malha avaliada do Blender (o IK, as chaves
    de forma e o esqueleto), nas 3 formas: o erro máximo de um canto em px."""
    raiz = CP.montar(bb)
    for i, f in enumerate(CP.FORMAS):
        CP.posar(raiz, bb, f, pose)
        jogo = _caixas_do_jogo(raiz)
        blender = assado["poses"][pose]["malha"][f]["blocos"]
        existem = [b.indice for b in corpo.blocos if b.formas[i] is not None]
        assert sorted(jogo) == existem
        pior = max(float(np.abs(np.concatenate(jogo[k]) - np.array(blender[k])).max()) for k in existem)
        assert pior < 0.01, f"{pose}, forma {f}: um canto a {pior:.4f} px do Blender"
        # e o esqueleto do Blender aplicado à caixa (o lado do Blender da conta) também bate com a malha dele
        pele = CP.cantos_no_blender(corpo, assado, pose, f)
        pior_pele = max(float(np.abs(np.concatenate([pele[k].min(axis=0), pele[k].max(axis=0)]) - np.array(blender[k])).max())
                        for k in existem)
        assert pior_pele < 0.01


def test_o_sinal_trocado_aparece(corpo, assado, bb):
    """O teste acima pega o sinal trocado: com o yRot do tronco_b invertido na pose de rastejar (o erro do modelo invertido), os cantos saem
    do lugar em vários pixels (a lição a-convencao-do-sinal-mora-num-lugar-so: o caso torto, medido nos cantos)."""
    ruim = copy.deepcopy(bb)
    pose = next(a for a in ruim["animations"] if a["name"] == "pose_rastejar")
    an = next(a for a in pose["animators"].values() if a["name"] == "tronco_b")
    q = next(k for k in an["keyframes"] if k["channel"] == "rotation")
    q["data_points"][0]["y"] = -q["data_points"][0]["y"]
    raiz = CP.montar(ruim)
    CP.posar(raiz, ruim, "a", "rastejar")
    jogo = _caixas_do_jogo(raiz)
    blender = assado["poses"]["rastejar"]["malha"]["a"]["blocos"]
    pior = max(float(np.abs(np.concatenate(jogo[k]) - np.array(blender[k])).max()) for k in jogo)
    assert pior > 3.0
