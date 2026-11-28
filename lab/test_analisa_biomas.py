# -*- coding: utf-8 -*-
"""As provas da oferta da Floresta do lab/analisa_biomas.py (a AR0b da rota nova, 28/11/2026; o pedido em
docs/design/estudos/rota-nova/pedidos/AR0b.md): o raio inscrito de um disco sintético sai o raio dele (com a tolerância de 1 passo);
dois discos separados são 2 manchas, e a diagonal não liga duas (os 4 vizinhos); o meio passo é exato; a pegada da grande pela cobertura
(80, 90 e 100%) e a soma exata da caixa; a grande tem o disco no ponto mais fundo da mancha; a mancha cortada por cada uma das 4 bordas
vai à parte (e o raio dela sai menor), e a Floresta que passa da borda não perde a faixa na área interna; os ladrilhos do /dd biomas se
juntam no lugar, com o PNG valendo sobre o CSV, o marcador saindo do CSV e o ladrilho sobreposto recusado.

    python -m pytest lab/test_analisa_biomas.py -q -p no:cacheprovider
"""
import json
import os
import shutil
import sys

import numpy as np
import pytest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import analisa_biomas as ab  # noqa: E402


def disco(lado, cx, cz, raio, passo):
    """A máscara de um disco de 'raio' blocos com o centro no ponto (cx, cz) da grade."""
    zz, xx = np.mgrid[0:lado, 0:lado]
    return ((xx - cx) ** 2 + (zz - cz) ** 2) * passo * passo <= raio * raio


def a_faixa(o, nome):
    return next(f for f in o["faixas"] if f["faixa"] == nome)


@pytest.mark.parametrize("raio,passo", [(25, 8), (80, 8), (150, 4), (250, 8), (250, 16)])
def test_um_disco_da_o_raio_dele(raio, passo):
    lado = 2 * raio // passo + 21
    m = disco(lado, lado // 2, lado // 2, raio, passo)
    r = ab.raio_inscrito(m, passo)
    assert abs(r.max() - raio) <= passo, (raio, passo, r.max())
    assert r[lado // 2, lado // 2] == r.max()          # o maior disco tem o centro no centro
    assert (r[~m] == 0).all() and (r[m] > 0).all()


def test_dois_discos_separados_sao_duas_manchas():
    passo, lado = 8, 200
    m = disco(lado, 50, 100, 100, passo) | disco(lado, 150, 100, 100, passo)
    o = ab.oferta(m, passo)
    assert o["manchas"] == 2
    sitio = a_faixa(o, "80 a 150 (o sítio)")             # o raio 100 cai na faixa de 80 a 150
    assert sitio["inteiras"] == 2 and sitio["tocam_a_borda"] == 0
    assert sum(f["inteiras"] for f in o["faixas"]) == 2
    # a densidade: cada uma pesa a área / a área onde ela caberia inteira (a caixa de 25 x 25 pontos)
    caixa = 2 * (100 // passo) + 1
    esperado = 2 * (lado * lado) / ((lado - caixa) ** 2) * 100 / o["area_km2"]
    assert sitio["por_100_km2"] == pytest.approx(esperado)
    assert sitio["parte_da_floresta"] == 1.0 and o["grandes"] == []
    # dois discos que se tocam viram uma mancha só
    junto = disco(lado, 88, 100, 100, passo) | disco(lado, 112, 100, 100, passo)
    assert ab.oferta(junto, passo)["manchas"] == 1


@pytest.mark.parametrize("cx,cz", [(0, 100), (199, 100), (100, 0), (100, 199)], ids=["esquerda", "direita", "cima", "baixo"])
def test_a_mancha_cortada_pela_borda_vai_a_parte(cx, cz):
    passo, lado = 8, 200
    cortada = disco(lado, cx, cz, 200, passo)               # o centro na borda: metade de fora da área, em cada uma das 4
    inteira = disco(lado, 140, 100, 200, passo)
    assert not (cortada & inteira).any()
    o = ab.oferta(cortada | inteira, passo)
    assert o["manchas"] == 2
    media = a_faixa(o, "150 a 250 (a média)")
    assert media["inteiras"] == 1 and media["tocam_a_borda"] == 0
    # a cortada conta à parte, pela faixa do raio visto, menor que o dela (a borda conta como fora da Floresta)
    assert sum(f["tocam_a_borda"] for f in o["faixas"]) == 1
    rot = ab.raio_inscrito(cortada, passo)
    assert rot.max() < 200 - passo
    visto = next(f for f in o["faixas"] if f["tocam_a_borda"] == 1)
    assert visto["inteiras"] == 0 and visto["por_100_km2"] == 0.0   # a densidade sai só das inteiras
    assert visto["parte_da_floresta"] > 0                         # mas a área dela conta na parte da Floresta
    # o "ou mais" separa as duas também
    assert [q["tocam_a_borda"] for q in o["ou_mais"]][0] == 1


def test_a_diagonal_nao_liga_duas_manchas():
    m = np.zeros((40, 40), dtype=bool)
    m[10:20, 10:20] = True
    m[20:30, 20:30] = True                                   # os dois quadrados se tocam só pela quina, na diagonal
    assert ab.oferta(m, 8)["manchas"] == 2                     # os 4 vizinhos: 2 manchas


def test_o_meio_passo_e_exato():
    passo = 8
    m = np.zeros((60, 60), dtype=bool)
    m[:, 10:] = True                                         # o meio-plano: a borda da Floresta entre as colunas 9 e 10
    r = ab.raio_inscrito(m, passo)
    assert r[30, 10] == passo / 2                            # o vizinho da borda: meio passo
    assert r[30, 12] == 2.5 * passo                          # o 3º: (3 - 1/2) passos


@pytest.mark.parametrize("lado,cabe", [(63, {0.8, 0.9, 1.0}), (62, {0.8, 0.9}), (57, {0.8}), (56, set())])
def test_a_pegada_da_grande_pela_cobertura(lado, cabe):
    # o quadrado de Floresta de 'lado' pontos; a pegada da grande tem 63 x 63 pontos (504 blocos no passo 8): 62² / 63² = 96,9%,
    # 57² / 63² = 81,9% e 56² / 63² = 79,0%
    m = np.zeros((100, 100), dtype=bool)
    m[18:18 + lado, 18:18 + lado] = True
    o = ab.oferta(m, 8)
    grande = {q["cobertura"]: q for q in o["pegada"] if q["porte"] == "a grande"}
    assert {q for q, d in grande.items() if d["inteiras"] == 1} == cabe
    assert all(d["tocam_a_borda"] == 0 for d in grande.values())
    assert grande[1.0]["lado_blocos"] == 504


def test_a_cobertura_conta_a_caixa_exata():
    rng = np.random.default_rng(3)
    m = rng.random((23, 31)) < 0.4
    c = ab.cobertura(m, 2)
    p = np.pad(m, 2).astype(int)                             # fora da área conta como fora da Floresta
    for j in range(m.shape[0]):
        for i in range(m.shape[1]):
            assert c[j, i] == p[j:j + 5, i:i + 5].sum()


def test_a_grande_tem_o_disco_no_ponto_mais_fundo_da_mancha():
    passo, lado = 8, 160
    m = disco(lado, 70, 80, 300, passo) | disco(lado, 110, 80, 60, passo)   # a grande e um sítio encostado nela: uma mancha só
    o = ab.oferta(m, passo)
    assert o["manchas"] == 1
    [g] = o["grandes"]
    assert (g["linha"], g["coluna"]) == (80, 70) and abs(g["raio"] - 300) <= passo and not g["toca_a_borda"]
    assert a_faixa(o, "250 ou mais (a grande)")["parte_da_floresta"] == 1.0
    assert o["grandes_no_mundo"] == pytest.approx(o["ou_mais"][-1]["por_100_km2"] * 98 * 98 / 100)


def test_a_floresta_que_passa_da_borda_nao_perde_a_faixa_na_area_interna():
    passo, lado = 8, 120
    o = ab.oferta(np.ones((lado, lado), dtype=bool), passo)  # tudo Floresta, também fora da área
    assert o["margem_blocos"] >= 250
    assert all(f == 1.0 for f in o["fracao_com_raio"].values())
    # a mancha única toca a borda: nenhuma inteira, uma à parte
    assert o["manchas"] == 1 and sum(f["inteiras"] for f in o["faixas"]) == 0
    assert sum(f["tocam_a_borda"] for f in o["faixas"]) == 1


def escreve_ladrilho(pasta, cx, cz, floresta, branco, so_no_csv, raio=32, passo=8):
    """Um ladrilho de mentira no formato do AmostraBiomas: o PNG com o painel da legenda à direita e embaixo, o CSV e o JSON."""
    from PIL import Image
    lado = 2 * raio // passo
    os.makedirs(pasta)
    img = np.zeros((lado + 3, lado + 5, 3), dtype=np.uint8)
    img[:] = (0x20, 0x20, 0x20)                               # o painel
    leito, flo = ab.CORES[0], ab.CORES[ab.FLORESTA]
    for j in range(lado):
        for i in range(lado):
            c = flo if (j, i) in floresta else leito
            img[j, i] = ((c >> 16) & 255, (c >> 8) & 255, c & 255)
    for j, i in branco:
        img[j, i] = (255, 255, 255)
    Image.fromarray(img).save(os.path.join(pasta, "biomas_amplo.png"))
    linhas = ["x,z,t,h,c,e,w"]
    for j in range(lado):
        for i in range(lado):
            f = (j, i) in floresta or (j, i) in so_no_csv or (j, i) in branco
            linhas.append(f"{cx - raio + i * passo},{cz - raio + j * passo},0.0,{0.5 if f else 0.0},{0.5 if f else -1.0},0.0,0.0")
    with open(os.path.join(pasta, "clima_amplo.csv"), "w", encoding="utf-8") as fh:
        fh.write("\n".join(linhas) + "\n")
    with open(os.path.join(pasta, "biomas_amplo.json"), "w", encoding="utf-8") as fh:
        json.dump({"centro": {"x": cx, "z": cz}, "raio_blocos": raio, "passo_blocos": passo, "biomas": {}, "tempo_ms": 5}, fh)


def test_os_ladrilhos_se_juntam_no_lugar(tmp_path):
    saida = str(tmp_path)
    vazio = set()
    escreve_ladrilho(os.path.join(saida, "ar0b_t_z0x0"), -32, -32, vazio, vazio, vazio)
    # no z0x1 (x de 0 a 56, z de -64 a -8): a Floresta em (j 1, i 2); o marcador branco em (4, 4), Floresta pelo CSV; e (6, 6) é
    # Floresta só no CSV: o PNG (a fonte do jogo) vale, e a diferença se conta
    escreve_ladrilho(os.path.join(saida, "ar0b_t_z0x1"), 32, -32, {(1, 2)}, {(4, 4)}, {(6, 6)})
    escreve_ladrilho(os.path.join(saida, "ar0b_t_z1x0"), -32, 32, {(0, 0)}, vazio, vazio)
    escreve_ladrilho(os.path.join(saida, "ar0b_t_z1x1"), 32, 32, vazio, vazio, vazio)
    grade, passo, info = ab.juntar(saida, "ar0b_t")
    assert grade.shape == (16, 16) and passo == 8
    assert (info["x0"], info["z0"]) == (-64, -64)
    assert info["ladrilhos"] == 4 and info["tempo_ms"] == 20
    assert info["do_csv"] == 1 and info["diferentes"] == 1
    f = np.argwhere(grade == ab.FLORESTA).tolist()
    assert f == [[1, 10], [4, 12], [8, 0]]                  # o z para baixo, o x para a direita
    # um ladrilho por cima de outro não passa
    escreve_ladrilho(os.path.join(saida, "ar0b_t_z0x2"), 0, -32, vazio, vazio, vazio)
    with pytest.raises(ValueError, match="cobre"):
        ab.juntar(saida, "ar0b_t")
    shutil.rmtree(os.path.join(saida, "ar0b_t_z0x2"))
    # sem um ladrilho, a área tem buraco
    os.rename(os.path.join(saida, "ar0b_t_z1x1"), os.path.join(saida, "fora_z1x1"))
    with pytest.raises(ValueError, match="buraco"):
        ab.juntar(saida, "ar0b_t")
