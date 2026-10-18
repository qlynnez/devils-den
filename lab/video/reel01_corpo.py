# -*- coding: utf-8 -*-
"""O CORPO do Reel 01 (17/10/2026): os planos em primeira pessoa no mundo de verdade (os mundos da instância do vídeo, importados
bloco a bloco por lab/video/mundo.py), cortados na batida da música (84,6 BPM: 17,03 quadros por batida; os quadros abaixo são os
do vídeo final, 24 por segundo).

Cada LOCAÇÃO vira uma cena com o mundo importado, a luz dela e uma câmera por plano; os marcadores da linha do tempo trocam a câmera
no quadro do corte. Roda DENTRO do Blender:

    import reel01_corpo as RC; RC.montar("rodovia")       # monta e salva <video>\\reel-01\\blend\\rodovia.blend

As posições são do JOGO (x, y, z; y = os pés); a câmera do jogo olha pelo yaw e pelo pitch, ou para um ponto (x, y, z).
"""
import math
import os

import bpy

import blender_camera as BCam
import blender_cena as BC
import blender_mundo as BM

VIDEO = r"C:\Users\pedro\.devilsden-build-video\video"
PASTA = os.path.join(VIDEO, "reel-01")

# as batidas (o quadro de cada uma; a batida 0 é 11,425 s): round((11.425 + k * 0.70948) * 24)
def batida(k):
    return int(round((11.425 + k * 0.70948) * 24))


LUZES = {
    # o dia seguinte: o sol nascendo atrás da fila de carros, o céu de poeira do deserto
    "amanhecer": dict(horizonte=(0.86, 0.50, 0.27), meio=(0.58, 0.40, 0.28), zenite=(0.24, 0.21, 0.22), forca=1.0, elevacao=7.0,
                      azimute=80.0, forca_sol=3.6, cor_sol=(1.0, 0.6, 0.34), halo=(1.0, 0.68, 0.40), forca_halo=3.0),
    # a cidade de dia, na poeira (a luz da prova da avenida)
    "cidade": dict(horizonte=(0.80, 0.47, 0.26), meio=(0.55, 0.36, 0.24), zenite=(0.20, 0.17, 0.16), forca=1.1, elevacao=16.0,
                   azimute=200.0, forca_sol=3.2, cor_sol=(1.0, 0.62, 0.36), halo=(1.0, 0.72, 0.42), forca_halo=2.5),
    # os biomas, com o céu de cada um como o jogo pinta (as fotos da rodada 2 da instância do vídeo, 17/10/2026)
    "deserto": dict(horizonte=(0.92, 0.62, 0.38), meio=(0.80, 0.55, 0.36), zenite=(0.55, 0.40, 0.30), forca=1.1, elevacao=22.0,
                    azimute=150.0, forca_sol=3.6, cor_sol=(1.0, 0.72, 0.45), halo=(1.0, 0.78, 0.5), forca_halo=2.0),
    "vulcanico": dict(horizonte=(0.62, 0.22, 0.14), meio=(0.42, 0.16, 0.12), zenite=(0.20, 0.08, 0.07), forca=1.0, elevacao=14.0,
                      azimute=230.0, forca_sol=2.4, cor_sol=(1.0, 0.45, 0.28), halo=(1.0, 0.4, 0.2), forca_halo=2.0),
    "leito": dict(horizonte=(0.78, 0.72, 0.62), meio=(0.62, 0.58, 0.52), zenite=(0.35, 0.34, 0.33), forca=1.1, elevacao=30.0,
                  azimute=170.0, forca_sol=3.0, cor_sol=(1.0, 0.85, 0.65), halo=(1.0, 0.85, 0.65), forca_halo=1.2),
    "floresta": dict(horizonte=(0.58, 0.55, 0.50), meio=(0.45, 0.43, 0.40), zenite=(0.26, 0.26, 0.26), forca=1.0, elevacao=18.0,
                     azimute=210.0, forca_sol=2.4, cor_sol=(1.0, 0.8, 0.62), halo=(0.9, 0.8, 0.65), forca_halo=1.0),
    "cinza": dict(horizonte=(0.70, 0.66, 0.60), meio=(0.55, 0.52, 0.48), zenite=(0.30, 0.29, 0.29), forca=1.1, elevacao=20.0,
                  azimute=200.0, forca_sol=3.0, cor_sol=(1.0, 0.8, 0.6), halo=(1.0, 0.8, 0.6), forca_halo=1.2),
    # o fim da tarde: o sol baixo a oeste, atrás dos prédios
    "por_do_sol": dict(horizonte=(0.92, 0.42, 0.18), meio=(0.55, 0.30, 0.22), zenite=(0.16, 0.13, 0.17), forca=1.0, elevacao=4.0,
                       azimute=266.0, forca_sol=3.4, cor_sol=(1.0, 0.48, 0.22), halo=(1.0, 0.55, 0.28), forca_halo=5.0),
}

LOCACOES = {
    "rodovia": dict(
        mundo="rodovia_fila", centro=(-13550, 65, 7245), luz="amanhecer",
        poeira=dict(tamanho=(230, 230, 120), densidade=0.010, queda=18.0),
        planos=[
            # C1 (o compasso 1): andando pela rodovia de frente para a fila (o sol nasce atrás dela)
            dict(nome="c1_rodovia", f0=batida(0), f1=batida(4) - 1, olho=1.62,
                 # (a pista sobe para a fila, de y 59 a 64 em degraus: a câmera começa a ~18 m, já na subida)
                 trilha=[(-13565.4, None, 7250.6), (-13562.6, None, 7249.7), (-13559.8, None, 7248.8)],
                 olhar=[(0.0, (-13550.0, 66.0, 7245.2)), (1.0, (-13546.5, 65.8, 7243.9))]),
            # C2a (os 2 primeiros tempos do compasso 2): o hatch sem a porta direita (o lado do norte) e com o porta-malas aberto; a
            # câmera, em cima da pista, chega ao vão e espia para dentro
            dict(nome="c2a_porta", f0=batida(4), f1=batida(6) - 1, olho=1.4,
                 trilha=[(-13545.8, 65.0, 7240.8), (-13545.5, 65.0, 7241.7)],
                 olhar=[(0.0, (-13545.1, 65.5, 7243.3)), (1.0, (-13544.9, 65.3, 7243.5))], tremor=0.5),
        ]),
    "cidade": dict(
        mundo="cidade_queda", centro=(-9450, 70, 4550), luz="cidade",
        poeira=dict(tamanho=(330, 470, 160), densidade=0.012, queda=22.0),
        planos=[
            # C2b (os 2 últimos tempos do compasso 2): a caçamba na calçada; a câmera chega e se debruça para olhar dentro
            dict(nome="c2b_cacamba", f0=batida(6), f1=batida(8) - 1, olho=1.62,
                 trilha=[(-9342.5, None, 4447.9), (-9343.5, None, 4449.0)],
                 olhar=[(0.0, (-9345.0, 75.0, 4451.0)), (1.0, (-9345.2, 73.6, 4451.3))], tremor=0.45),
            # C3 (o compasso 3): dentro da torre que o avião cortou (o 1º andar, y 74), andando pelo corredor do escritório até a
            # luz da fachada rasgada (testado em 17/10/2026: o armário, a cadeira, as estantes, a luz no fundo)
            dict(nome="c3_janela", f0=batida(8), f1=batida(12) - 1, olho=1.62,
                 trilha=[(-9527.5, 74.0, 4406.0), (-9525.0, 74.0, 4406.1), (-9522.5, 74.0, 4406.0)],
                 olhar=[(0.0, -84.0, 4.0), (1.0, -92.0, 1.0)]),
            # C4 (o compasso 4): na rua a leste da queda, andando para o oeste; a cauda de pé surge acima do entulho
            dict(nome="c4_avenida", f0=batida(12), f1=batida(16) - 1, olho=1.62,
                 trilha=[(-9460.5, None, 4640.2), (-9463.0, None, 4640.0), (-9465.5, None, 4639.8)],
                 olhar=[(0.0, (-9490.0, 80.0, 4638.0)), (1.0, (-9490.0, 79.0, 4638.5))]),
            # C5 (o compasso 5): o pneu, as poltronas do avião no chão e a seção da fuselagem virada no rastro queimado
            dict(nome="c5_aviao", f0=batida(16), f1=batida(20) - 1, olho=1.62,
                 trilha=[(-9512.6, None, 4642.0), (-9512.0, None, 4643.8), (-9511.4, None, 4645.6)],
                 olhar=[(0.0, -24.0, 14.0), (0.6, -18.0, 11.0), (1.0, -14.0, 9.0)]),
        ]),
    # C8 (o compasso 8): o fim, no pôr do sol, do alto do entulho ao sul da queda (o ponto "principal" da ferramenta do jogo, ~9 m
    # acima da rua: quem escalou os escombros), olhando o rastro inteiro; no fim a câmera sobe os olhos para o céu. A MESMA malha da
    # cidade (a coleção ligada), com a luz do fim de tarde
    "cidade_fim": dict(
        mundo="cidade_queda", centro=(-9450, 70, 4550), luz="por_do_sol", reaproveita="DD_cidade",
        poeira=dict(tamanho=(330, 470, 160), densidade=0.010, queda=26.0),
        planos=[
            dict(nome="c8_final", f0=batida(28), f1=batida(32) - 1, olho=1.62, balanco=0.015, cadencia=1.0, tremor=0.25,
                 trilha=[(-9472.2, 81.0, 4739.1), (-9473.0, 81.0, 4738.3)],
                 olhar=[(0.0, 134.6, 16.0), (0.55, 136.0, 10.0), (1.0, 140.0, -38.0)]),
        ]),
    # C6 (o compasso 6): os biomas, um por batida (17 quadros), no nível do olho, a câmera deslizando devagar (as posições do
    # ir_bioma da rodada 2: a câmera 1 bloco acima do chão, yaw 30)
    "bioma_deserto": dict(mundo="bioma_deserto", centro=(-9560, 68, 4140), luz="deserto",
                          poeira=dict(tamanho=(170, 170, 90), densidade=0.008, queda=20.0),
                          planos=[dict(nome="c6a_deserto", f0=batida(20), f1=batida(21) - 1, balanco=0.0, tremor=0.2,
                                       trilha=[(-9558.2, None, 4135.3), (-9557.6, None, 4136.3)], olhar=[(0.0, 26.0, 2.0), (1.0, 32.0, 2.0)])]),
    "bioma_vulcanico": dict(mundo="bioma_vulcanico", centro=(-11415, 64, 6445), luz="vulcanico",
                            poeira=dict(tamanho=(160, 160, 90), densidade=0.012, queda=16.0),
                            planos=[dict(nome="c6b_vulcanico", f0=batida(21), f1=batida(22) - 1, balanco=0.0, tremor=0.2,
                                         trilha=[(-11413.2, None, 6444.3), (-11412.6, None, 6445.3)], olhar=[(0.0, 34.0, 4.0), (1.0, 28.0, 3.0)])]),
    "bioma_leito": dict(mundo="bioma_leito", centro=(-11305, 60, 6390), luz="leito",
                        poeira=dict(tamanho=(160, 170, 120), densidade=0.006, queda=20.0),
                        planos=[dict(nome="c6c_leito", f0=batida(22), f1=batida(23) - 1, balanco=0.0, tremor=0.2,
                                     trilha=[(-11307.2, None, 6390.3), (-11306.6, None, 6391.3)], olhar=[(0.0, 26.0, 5.0), (1.0, 33.0, 4.0)])]),
    "bioma_floresta": dict(mundo="bioma_floresta", centro=(-9550, 64, 4030), luz="floresta",
                           poeira=dict(tamanho=(170, 170, 90), densidade=0.010, queda=18.0),
                           planos=[dict(nome="c6d_floresta", f0=batida(23), f1=batida(24) - 1, balanco=0.0, tremor=0.2,
                                        trilha=[(-9548.4, None, 4027.0), (-9548.2, None, 4028.2)], olhar=[(0.0, -9.0, 3.0), (1.0, -2.0, 2.0)])]),
    # C7 (o compasso 7): a indústria (os galpões de dente de serra da metalúrgica) do alto, e o bloqueio militar no chão
    "industria": dict(mundo="industria", centro=(-26400, 64, 7200), luz="cinza",
                      poeira=dict(tamanho=(270, 300, 140), densidade=0.008, queda=24.0),
                      planos=[dict(nome="c7a_industria", f0=batida(24), f1=batida(26) - 1, balanco=0.0, cadencia=1.0, tremor=0.25,
                                   trilha=[(-26352.9, 94.0, 7238.6), (-26354.6, 94.0, 7237.0)],
                                   olhar=[(0.0, 128.0, 22.0), (1.0, 140.0, 20.0)])]),
    "militar": dict(mundo="bloqueio_militar", centro=(-26600, 74, 7365), luz="cinza",
                    poeira=dict(tamanho=(200, 200, 110), densidade=0.009, queda=20.0),
                    planos=[dict(nome="c7b_militar", f0=batida(26), f1=batida(28) - 1, tremor=0.35,
                                 trilha=[(-26594.0, None, 7371.0), (-26595.8, None, 7369.2)],
                                 olhar=[(0.0, (-26605.5, 75.0, 7360.5)), (1.0, (-26606.0, 74.6, 7360.0))])]),
}


def _limpar(nome):
    """Recria a cena. A coleção que outra cena também usa (a malha da cidade, dividida com a cena do fim) só é desligada, nunca
    apagada."""
    sc = bpy.data.scenes.get(nome)
    if sc:
        outras = [s for s in bpy.data.scenes if s != sc]
        for c in list(sc.collection.children):
            if any(c.name in s.collection.children for s in outras):
                sc.collection.children.unlink(c)
        for o in list(sc.collection.all_objects):
            if not any(o.name in s.collection.all_objects for s in outras):
                bpy.data.objects.remove(o, do_unlink=True)
        for c in list(sc.collection.children_recursive):
            bpy.data.collections.remove(c)
        if bpy.context.window.scene == sc:
            bpy.context.window.scene = bpy.data.scenes["Scene"]
        bpy.data.scenes.remove(sc)
    sc = bpy.data.scenes.new(nome)
    bpy.context.window.scene = sc
    return sc


def so_estas(*nomes):
    """Tira da memória todas as cenas menos a "Scene" do dono e as pedidas, e limpa o que ficou sem dono (o .blend salvo de uma
    locação não leva as outras junto)."""
    fica = set(nomes) | {"Scene"}
    bpy.context.window.scene = bpy.data.scenes["Scene"]
    for sc in list(bpy.data.scenes):
        if sc.name in fica:
            continue
        for o in list(sc.collection.all_objects):
            if not any(o.name in s.collection.all_objects for s in bpy.data.scenes if s.name in fica):
                bpy.data.objects.remove(o, do_unlink=True)
        bpy.data.scenes.remove(sc)
    for _ in range(3):
        bpy.data.orphans_purge(do_local_ids=True, do_linked_ids=True, do_recursive=True)


def montar(locacao, salvar=True, amostras=48):
    L = LOCACOES[locacao]
    sc = _limpar("DD_" + locacao)
    planos = L["planos"]
    sc.frame_start = min(p["f0"] for p in planos)
    sc.frame_end = max(p["f1"] for p in planos)
    centro = L["centro"]
    if L.get("reaproveita") and bpy.data.collections.get(L["mundo"]):
        # a mesma malha de outra cena (a coleção ligada nas duas): nada é carregado de novo
        col = bpy.data.collections[L["mundo"]]
        sc.collection.children.link(col)
    else:
        npz = os.path.join(VIDEO, "mundo", L["mundo"], L["mundo"] + ".npz")
        res = BM.carregar(npz, colecao=L["mundo"], centro=centro)
        col = bpy.data.collections[res["colecao"]]
    BC.qualidade(sc, 1080, 1920, amostras=amostras, por_cento=100)
    BC.ceu_poeira(sc, **LUZES[L["luz"]])
    p = L["poeira"]
    BC.poeira_em_caixa(sc, (0, 0, p["tamanho"][2] / 2 - 15), tamanho=p["tamanho"], densidade=p["densidade"], cor=(0.86, 0.68, 0.50),
                       queda=p["queda"])
    sc.view_settings.exposure = -0.35
    sc.render.use_motion_blur = True
    sc.render.motion_blur_shutter = 0.5
    info = {}
    for pl in planos:
        cam = BC.camera_jogo(sc, *pl["trilha"][0][:1], 70, pl["trilha"][0][2], 0, 0, centro, angulo_vertical=pl.get("abertura", 74),
                             nome="cam_" + pl["nome"])
        info[pl["nome"]] = BCam.caminhar(sc, cam, col, centro, pl["trilha"], pl["olhar"], pl["f0"], pl["f1"],
                                         cadencia=pl.get("cadencia", 1.75), balanco=pl.get("balanco", 0.04), lateral=0.02,
                                         tremor=pl.get("tremor", 0.35), semente=sum(map(ord, pl["nome"])) % 97, olho=pl.get("olho", BC.OLHO),
                                         abaixo_de=pl.get("piso_abaixo_de"))
        m = sc.timeline_markers.new(pl["nome"], frame=pl["f0"])
        m.camera = cam
    sc.camera = bpy.data.objects["cam_" + planos[0]["nome"]]
    sc.render.image_settings.file_format = "PNG"
    sc.render.image_settings.color_mode = "RGB"
    sc.render.filepath = os.path.join(PASTA, "quadros", "corpo", "f_")
    sc.render.use_overwrite = False
    sc.render.use_placeholder = True
    caminho = os.path.join(PASTA, "blend", locacao + ".blend")
    if salvar:
        bpy.ops.wm.save_as_mainfile(filepath=caminho, copy=True)
    return {"cena": sc.name, "planos": info, "blend": caminho if salvar else None, "quadros": [sc.frame_start, sc.frame_end]}
