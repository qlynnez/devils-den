package com.devilsden.carros;

import java.util.Locale;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho;

/**
 * Os tipos de veículo (M4a; os novos no ajuste do M4a, pedido do dono de 06/10/2026: "ônibus, pickups, carros de
 * polícia, ambulância, caminhões de carga, caminhões de bombeiro... motos... bicicletas"). As medidas são as dos
 * modelos que lab/gera_carros.py escreve (os .bbmodel em assets/devilsden_carros/models/carro/), em pixels (1/16 de
 * bloco), com a frente em -z: o comprimento de para-choque a para-choque, a largura e o PERFIL, a altura do teto ao
 * longo do veículo ({de, até, altura}; o trecho de um acessório leva o bit dele: {de, até, altura, bit}).
 * lab/tipos_java.py tira as fichas do modelo; o CarrosTest confere que batem. Os números de chance e de massa são
 * proposta do agente.
 * <p>
 * OS TRENS E O MAQUINÁRIO (M4A1b; o dono, 06/10/2026: trens e maquinário "esparsos, muitas vezes descarrilados e
 * enferrujados"), no fim do enum (a ordem dos de antes não muda: a Mistura e as fichas guardadas leem pelo nome e pela
 * ordem): a locomotiva e os vagões (Categoria.TREM, com a ficha do trilho: o passo de engate a engate, os pivôs dos truques
 * e a roda; o chão do modelo é o topo do trilho), os contêineres (CARGA), as máquinas do pátio e da via (MAQUINA) e o truque
 * solto (PECA). Nenhum deles aparece na rua (Categoria.daRua; Mistura).
 * <p>
 * O VAGÃO DO METRÔ (M4A1c; o dono, 06/10/2026: "alguns trens parados"), o último: o carro de passageiros de caixa reta (TREM,
 * com a ficha do trilho), 13 x 2,875 x 3,75 m, para caber no vão do metrô (±1,45 do eixo da via, abaixo da luminária do túnel
 * raso: docs/arquitetura/11-o-metro.md). As portas e as pontas são acessórios (a folha fechada, meio aberta ou caída de cada
 * uma das seis portas; a cabine ou a passagem na ponta da frente): quem sorteia é o lugar (VagoesDoMetro), não a chance da
 * ficha (a da ficha é a da prévia: as portas fechadas e a passagem).
 * <p>
 * OS VEÍCULOS DE SERVIÇO (o ajuste do M4A1 de 07/10/2026, antes do M4A2; o dono: "a escada do carrinho parece ridiculamente
 * pequena", e "as paleteiras [...] a paleteira pode ser considerada um veículo"), depois do vagão do metrô (MAQUINA, fora da
 * rua): o caminhão da ESCADA_DE_EMBARQUE (7,5 x 2,5 m; a escada e a plataforma são a "lanca" e o "spreader" do Mecanismo, só
 * desenho: a plataforma de 2,5 a 3,8 m, NoAeroporto), o TRATOR_DE_BAGAGEM (2,75 x 1,4 m), a CARRETA_DE_BAGAGEM (3,4 x 1,6 m com a
 * barra) e a PALETEIRA (1,6 x 0,56 m; o pallet e a carga são acessórios). Quem sorteia os acessórios é o lugar (NoAeroporto,
 * Paleteiras); a chance da ficha é a da prévia.
 * <p>
 * OS AVIÕES (M4A2a, 08/10/2026; o dono: os aviões comerciais por tipo de voo, a ferrugem, os amassados e a destruição literal),
 * depois dos de serviço: cada SEÇÃO do avião é um tipo (Categoria.AVIAO: o nariz, os tonéis, o tonel da asa, a cauda, a deriva,
 * o profundor, as asas, o motor), com a origem no meio dela e a colisão nas CAIXAS explícitas (Ficha.caixas: o perfil dos carros
 * faria um bloco maciço), sem o assento (Postura), e todo canto de cubo e de caixa a no máximo 10 m da origem (o RAIO: o ALCANCE
 * continua 11). A montagem (Montagem, FamiliaDeAviao) põe as seções juntas. As peças planas (as asas, o profundor, a deriva) têm o
 * modelo em meia escala (a ESCALA 2: o desenho dobra; a textura cai a um quarto). Depois do M4A2a, os blocos de âncora (as partes
 * b, c, d e e2 do plano) ficam no fim: cada parte escreve só no dela (docs/design/estudos/m4a2/plano.md, 8.2).
 */
public enum TipoDeCarro {
	HATCH(new Ficha(Categoria.CARRO, 58, 28)
			.abertura(1.5F)
			.eixos(-18, 17).massa(1.0F)
			.extras(new String[] {"teto_bagageiro", "teto_bicicleta", "teto_bicicleta_b", "teto_lona", "teto_malas_a", "teto_malas_b", "xadrez_luminoso", "xadrez_portas"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0}, 0, 1, 2, 3, 4, 5, 6)
			.perfil(new int[][] {{-29, -9, 13}, {-9, 25, 23}, {25, 29, 13}, {-7, 23, 25, 0}, {-6, 22, 40, 1}, {-6, 22, 40, 2}, {-7, 7, 32, 3}, {-6, 6, 31, 4}, {9, 20, 30, 5}, {1, 5, 27, 6}})),
	SEDA(new Ficha(Categoria.CARRO, 68, 28)
			.abertura(1.2F)
			.eixos(-22, 22).massa(1.2F)
			.extras(new String[] {"teto_bagageiro", "teto_bicicleta", "teto_bicicleta_b", "teto_lona", "teto_malas_a", "teto_malas_b", "xadrez_luminoso", "xadrez_portas"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0}, 0, 1, 2, 3, 4, 5, 6)
			.perfil(new int[][] {{-34, -11, 13}, {-11, 18, 23}, {18, 34, 14}, {-9, 16, 25, 0}, {-10, 18, 40, 1}, {-10, 18, 40, 2}, {-9, 4, 32, 3}, {-8, 4, 31, 4}, {4, 16, 30, 5}, {-4, 0, 27, 6}})),
	PICAPE(new Ficha(Categoria.CARRO, 74, 30)
			.abertura(-1.5F)
			.eixos(-24, 23).massa(1.6F)
			.extras(new String[] {"cacamba_cintas", "cacamba_moto", "cacamba_moto_tombada", "cacamba_rolo"}, new double[] {0, 0, 0, 0})
			.perfil(new int[][] {{-37, -14, 13}, {-14, 6, 24}, {6, 37, 18}, {18, 20, 31, 0}, {8, 39, 31, 1}, {8, 39, 25, 2}, {14, 28, 19, 3}})),
	VAN(new Ficha(Categoria.CARRO, 68, 30)
			.abertura(1.4F)
			.eixos(-21, 21).massa(1.8F)
			.afunda(1)
			.extras(new String[] {"teto_bagageiro", "teto_lona", "teto_malas_a", "teto_malas_b"}, new double[] {0, 0, 0, 0}, 0, 1, 2, 3)
			.perfil(new int[][] {{-34, -28, 12}, {-28, 34, 30}, {-18, 22, 32, 0}, {-18, -4, 39, 1}, {-17, -5, 38, 2}, {3, 14, 37, 3}})),
	PICAPE_DUPLA(new Ficha(Categoria.CARRO, 80, 30)
			.abertura(-1.5F)
			.eixos(-27, 27).massa(2.0F)
			.afunda(2)
			.extras(new String[] {"capota", "santo_antonio", "teto_bagageiro", "teto_bicicleta", "teto_bicicleta_b", "teto_lona", "teto_malas_a", "teto_malas_b", "xadrez", "xadrez_farol", "xadrez_frestas", "xadrez_giroflex", "xadrez_porta", "xadrez_porta_aberta"}, new double[] {0.2, 0.45, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, 2, 3, 4, 5, 6, 7, 9, 10, 11)
			.perfil(new int[][] {{-40, -20, 13}, {-20, 13, 25}, {13, 40, 18}, {15, 16, 25, 1}, {-19, 12, 27, 2}, {-18, 10, 42, 3}, {-18, 10, 42, 4}, {-19, -5, 34, 5}, {-18, -6, 33, 6}, {-3, 9, 32, 7}, {14, 40, 27, 8}, {14, 18, 30, 9}, {21, 36, 25, 10}, {-9, -5, 27, 11}, {38, 40, 23, 12}})),
	POLICIA(new Ficha(Categoria.SERVICO, 68, 28)
			.abertura(1.2F)
			.eixos(-22, 22).massa(1.4F)
			.afunda(1)
			.extras(new String[] {"giroflex", "impulsor", "viatura_antena", "viatura_antena_partida", "viatura_antena_torta", "viatura_colete_capo", "viatura_colete_teto", "viatura_farol_frente", "viatura_farol_lado", "viatura_giroflex_pendurado", "viatura_giroflex_torto", "viatura_microfone"}, new double[] {0.85, 0.7, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, 0, 2, 3, 4, 6, 10)
			.perfil(new int[][] {{-34, -11, 13}, {-11, 18, 23}, {18, 34, 14}, {-2, 2, 25, 0}, {14, 15, 37, 2}, {14, 15, 29, 3}, {14, 20, 37, 4}, {-26, -18, 14, 5}, {2, 10, 24, 6}, {7, 11, 24, 9}, {-2, 2, 25, 10}})),
	AMBULANCIA(new Ficha(Categoria.SERVICO, 88, 32).abertura(-1.7F, true).eixos(-30, 30).massa(3.2F)
			.extras(new String[] {"ar", "giroflex", "van_armario_aberto"}, new double[] {0.45, 0.8, 0}, 0, 1)
			.perfil(new int[][] {{-44, -38, 16}, {-38, 44, 40}, {4, 18, 42, 0}, {-37, 43, 42, 1}})),
	ONIBUS(new Ficha(Categoria.ONIBUS, 176, 40).abertura(1.3F).eixos(-50, 46).massa(11.0F).portasADireita().portasDobraveis().afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 6}, {6, 8}, {3, 6}, {3, 6}, {0, 0}, {1, 6}, {9, 11}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"ar", "braco_parada", "espelho_d", "espelho_e", "grades"}, new double[] {0.6, 0, 0.7, 0.75, 0}, 0)
			.perfil(new int[][] {{-88, 88, 46}, {-30, 14, 50, 0}})),
	CAMINHAO_BAU(new Ficha(Categoria.CAMINHAO, 152, 40).abertura(-1.9F, true).eixos(-62, 46).massa(10.0F).semRodas(5).afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {10, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"carga", "defletor", "espelhos", "protetor", "quebra_sol", "rede_de_dormir"}, new double[] {0.5, 0.35, 0.8, 0.6, 0.35, 0})
			.perfil(new int[][] {{-76, -48, 46}, {-48, 76, 58}, {-70, -50, 57, 1}})),
	CAMINHAO_TANQUE(new Ficha(Categoria.CAMINHAO, 152, 40)
			.abertura(1.4F)
			.eixos(-62, 46).massa(10.0F)
			.semRodas(5)
			.afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {11, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"espelhos", "quebra_sol", "rega_barra", "rega_barra_caida", "rega_barra_torta", "rega_canhao", "rega_canhao_lado", "rega_mangueira", "rega_pivo", "rega_po", "socorro_carretel", "socorro_chama_d", "socorro_chama_e", "socorro_faixa_amarela", "socorro_faixa_branca", "socorro_giroflex"}, new double[] {0.8, 0.3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, 5, 6)
			.perfil(new int[][] {{-76, -48, 46}, {-48, 72, 49}, {72, 76, 46}, {-76, -64, 53, 5}, {-76, -64, 53, 6}, {-69, -63, 49, 8}})),
	CAMINHAO_ABERTO(new Ficha(Categoria.CAMINHAO, 128, 40).abertura(-1.5F).eixos(-50, 34).massa(8.0F).semRodas(5).afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {11, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"caixotes", "espelhos", "lona", "quebra_sol", "tambores"}, new double[] {0.25, 0.8, 0.15, 0.45, 0.2})
			.perfil(new int[][] {{-64, -36, 46}, {-36, -33, 46}, {-33, 64, 32}, {-32, 49, 37, 0}, {-32, 59, 40, 2}, {-32, 26, 34, 4}})),
	BASCULANTE(new Ficha(Categoria.CAMINHAO, 136, 40).abertura(0.9F).eixos(-54, 40).massa(11.0F).semRodas(5).afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {10, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"carga", "espelhos", "quebra_sol"}, new double[] {0.35, 0.75, 0.3})
			.perfil(new int[][] {{-68, -46, 46}, {-46, -36, 48}, {-36, 68, 44}})),
	BOMBEIRO(new Ficha(Categoria.SERVICO, 128, 40)
			.abertura(1.4F)
			.eixos(-46, 34).massa(12.0F)
			.semRodas(5)
			.afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 10}, {8, 2}, {3, 10}, {3, 10}, {0, 0}, {1, 10}, {10, 22}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"canhao", "escada", "giroflex", "persianas_carga"}, new double[] {0.4, 0.75, 0.8, 0}, 0, 1, 2)
			.perfil(new int[][] {{-64, 64, 44}, {43, 56, 46, 0}, {-44, 50, 46, 1}, {-61, 63, 46, 2}})),
	MOTO(new Ficha(Categoria.MOTO, 30, 12)
			.abertura(0.8F)
			.eixos(-10, 10).massa(0.12F)
			.portas(4)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"bau", "carenagem", "entrega", "mototaxi", "mototaxi_n0", "mototaxi_n1", "mototaxi_n2", "mototaxi_n3", "mototaxi_n4", "mototaxi_n5", "mototaxi_n6", "mototaxi_n7", "mototaxi_n8", "mototaxi_n9"}, new double[] {0.25, 0.15, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0})
			.secao(new double[][] {{-1, 0}, {1, 0}, {5, 4}, {6, 15}, {6, 18}, {-6, 18}, {-6, 15}, {-5.5, 1.4}, {-4.8, 0.8}})
			.perfil(new int[][] {{-15, 15, 18}, {8, 15, 19, 0}, {7, 15, 22, 2}})),
	BICICLETA(new Ficha(Categoria.BICICLETA, 28, 10).abertura(0.0F).eixos(-9, 9).massa(0.015F).portas(0).semRodas(1.5).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cesta", "garupa"}, new double[] {0.2, 0.35})
			.secao(new double[][] {{-0.5, 0}, {0.5, 0}, {4.5, 2}, {5, 15}, {5, 16}, {-5, 16}, {-5, 15}, {-4.5, 5}})
			.perfil(new int[][] {{-14, 14, 16}})),
	// --- M4A1b: os trens e o maquinário (lab/veiculos/; as fichas, do lab/tipos_java.py) ---
	LOCOMOTIVA(new Ficha(Categoria.TREM, 304, 46).abertura(0.0F).eixos(-104, 104).massa(120.0F).portas(3).trilho(320, 104, 8).afunda(0)
			.formas(0b111, 0b1, 0b11, 0b11111, 0b11111)
			.extras(new String[] {"antena", "buzina", "quebra_sol"}, new double[] {0.6, 0.8, 0.4}, 0, 1)
			.perfil(new int[][] {{-152, -147, 24}, {-147, -128, 46}, {-128, -92, 68}, {-92, 152, 62}, {-102, -98, 78, 0}, {-116, -108, 71, 1},
				{-131, -128, 61, 2}})),
	VAGAO_FECHADO(new Ficha(Categoria.TREM, 228, 48).abertura(0.0F).eixos(-80, 80).massa(30.0F).portas(3).trilho(244, 80, 7).corre(36).semRodas(5)
			.afunda(0).formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.perfil(new int[][] {{-114, 114, 64}})),
	VAGAO_TANQUE(new Ficha(Categoria.TREM, 200, 46).abertura(-1.3F).eixos(-68, 68).massa(25.0F).portas(4).trilho(216, 68, 7).semRodas(5).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.perfil(new int[][] {{-100, 100, 63}, {-8, 8, 67}})),
	GONDOLA(new Ficha(Categoria.TREM, 180, 46).abertura(0.0F).eixos(-58, 58).massa(22.0F).portas(0).trilho(196, 58, 7).semRodas(5).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.extras(new String[] {"minerio", "sucata"}, new double[] {0, 0})
			.perfil(new int[][] {{-90, 90, 48}})),
	PLATAFORMA(new Ficha(Categoria.TREM, 230, 46).abertura(0.0F).eixos(-82, 82).massa(18.0F).portas(0).trilho(246, 82, 7).semRodas(5).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-115, 115, 21}})),
	CONTEINER_20(new Ficha(Categoria.CARGA, 96, 39).abertura(-1.9F, true).eixos(0, 0).massa(4.0F).portas(4).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.perfil(new int[][] {{-48, 48, 41}})),
	CONTEINER_40(new Ficha(Categoria.CARGA, 194, 39).abertura(-1.9F, true).eixos(0, 0).massa(6.0F).portas(4).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.perfil(new int[][] {{-97, 97, 41}})),
	TRUQUE(new Ficha(Categoria.PECA, 42, 35).abertura(0.0F).eixos(-13, 13).massa(2.5F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-21, 21, 16}})),
	EMPILHADEIRA(new Ficha(Categoria.MAQUINA, 64, 22).abertura(0.0F).eixos(-13, 12).massa(3.8F).portas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"botijao"}, new double[] {0.6})
			.perfil(new int[][] {{-42, -26, 2}, {-26, 22, 36}})),
	REACH_STACKER(new Ficha(Categoria.MAQUINA, 176, 66).abertura(0.0F).eixos(-53, 62).massa(70.0F).portas(1).semRodas(10).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-88, -74, 28}, {-74, -38, 30}, {-38, -32, 52}, {-32, -31, 30}, {-31, 3, 66}, {3, 26, 30}, {26, 44, 50}, {44, 60, 55},
				{60, 66, 50}, {66, 69, 58}, {69, 74, 50}, {74, 88, 46}})),
	AUTO_DE_LINHA(new Ficha(Categoria.MAQUINA, 76, 34).abertura(0.0F).eixos(-20, 20).massa(3.0F).portas(3).trilho(76, 20, 5).semRodas(5).afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.extras(new String[] {"bagageiro", "giroflex"}, new double[] {0.4, 0.7}, 0, 1)
			.perfil(new int[][] {{-38, -36, 11}, {-36, -31, 12}, {-31, 23, 37}, {23, 24, 12}, {24, 34, 19}, {34, 36, 12}, {36, 38, 11}, {-8, 22, 41, 0},
				{-13, -7, 41, 1}})),
	// --- M4A1c: o vagão do metrô (os trens parados do metrô: lab/veiculos/vagao_do_metro.py; a ficha, do lab/tipos_java.py) ---
	VAGAO_DO_METRO(new Ficha(Categoria.TREM, 208, 46)
			.abertura(0.0F)
			.eixos(-74, 74).massa(32.0F)
			.portas(0)
			.trilho(224, 74, 7)
			.semRodas(6)
			.afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.extras(new String[] {"cabine", "caida_d0", "caida_d1", "caida_d2", "caida_e0", "caida_e1", "caida_e2", "meia_d0", "meia_d1", "meia_d2", "meia_e0", "meia_e1", "meia_e2", "porta_d0", "porta_d1", "porta_d2", "porta_e0", "porta_e1", "porta_e2", "testa", "vagao_alcas", "vagao_anuncios", "vagao_lixo", "vagao_mapa"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0, 0})
			.perfil(new int[][] {{-104, 104, 60}})),
	// --- o ajuste do M4A1 (07/10/2026): o pátio do aeroporto em escala real e a logística (lab/veiculos/; as fichas, do
	// lab/tipos_java.py). A escada e a plataforma do caminhão da escada são só desenho (a "lanca": NoAeroporto) ---
	ESCADA_DE_EMBARQUE(new Ficha(Categoria.MAQUINA, 120, 40).abertura(0.0F).eixos(-46, 40).massa(6.0F).portas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.extras(new String[] {"giroflex"}, new double[] {0.6}, 0)
			.perfil(new int[][] {{-60, -59, 6}, {-59, -34, 30}, {-34, -22, 9}, {-22, -17, 24}, {-17, 31, 9}, {31, 49, 16}, {49, 52, 9}, {52, 59, 15},
				{59, 60, 9}, {-48, -44, 33, 0}})),
	TRATOR_DE_BAGAGEM(new Ficha(Categoria.MAQUINA, 44, 22).abertura(0.0F).eixos(-13, 13).massa(2.2F).portas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.extras(new String[] {"cabine"}, new double[] {0})
			.perfil(new int[][] {{-22, -21, 14}, {-21, -8, 15}, {-8, -4, 20}, {-4, 2, 10}, {2, 7, 13}, {7, 9, 20}, {9, 21, 15}, {21, 22, 13},
				{-11, 12, 34, 0}})),
	CARRETA_DE_BAGAGEM(new Ficha(Categoria.MAQUINA, 54, 26).abertura(0.0F).eixos(-9, 17).massa(0.4F).portas(0).semRodas(4).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cortina_d", "cortina_e", "lona", "malas_frente", "malas_meio", "malas_tras"}, new double[] {0, 0, 0, 0, 0, 0}, 2)
			.perfil(new int[][] {{-30, -16, 6}, {-16, 24, 31}})),
	PALETEIRA(new Ficha(Categoria.MAQUINA, 26, 9).abertura(0.0F).eixos(-12, 10).massa(0.08F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"caixas", "pallet", "sacos"}, new double[] {0, 0, 0})
			.perfil(new int[][] {{-14, 4, 2}, {4, 6, 3}, {6, 12, 19}, {-14, 5, 12, 0}, {-14, 5, 10, 2}})),
	// --- M4A2a: a base dos aviões e a fatia vertical, a família jato_medio (lab/veiculos/aviao_jm_*.py e _aviao.py; as fichas, do
	// lab/tipos_java.py). ⛑ 08/10/2026: o dono escolheu o casco de placas, e o tonel em degraus (a comparação do plano, 2.2) saiu ---
	AVIAO_JM_NARIZ(new Ficha(Categoria.AVIAO, 113, 64).abertura(0.0F).eixos(0, 0).massa(40.0F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"cinta_tras", "escorregador", "trem", "trem_quebrado"}, new double[] {1, 0, 1, 0})
			.raio(103).caixas(new int[][] {{-18, -18, -56, 18, 7, -40}, {-16, -19, -56, 16, 8, -40}, {-10, -24, -56, 10, 13, -40}, {-26, -15, -40, 26, 10, -24}, {-22, -22, -40, 22, 16, -24}, {-13, -28, -40, 13, 23, -24}, {-30, -14, -24, 30, 11, -8}, {-26, -23, -24, 26, 21, -8}, {-15, -31, -24, 15, 29, -8}, {-32, -13, -8, 32, 12, 8}, {-27, -24, -8, 27, 23, 8}, {-16, -32, -8, 16, 31, 8}, {-32, -12, 8, 32, 12, 24}, {-27, -23, 8, 27, 23, 24}, {-16, -32, 8, 16, 32, 24}, {-32, -12, 24, 32, 12, 40}, {-27, -23, 24, 27, 23, 40}, {-16, -32, 24, 16, 32, 40}, {-32, -12, 40, 32, 12, 56}, {-27, -23, 40, 27, 23, 56}, {-16, -32, 40, 16, 32, 56}, {-8, -8, -8, 8, 8, 8}, {-7, -62, 19, 7, -50, 31, 2}, {-7, -44, 23, 7, -27, 52, 3}})),
	AVIAO_JM_TONEL_A(new Ficha(Categoria.AVIAO, 94, 64).abertura(0.0F).eixos(0, 0).massa(18.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(60).caixas(new int[][] {{-32, -12, -47, 32, 12, 47}, {-27, -23, -47, 27, 23, 47}, {-16, -32, -47, 16, 32, 47}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JM_TONEL_B(new Ficha(Categoria.AVIAO, 94, 64).abertura(0.0F).eixos(0, 0).massa(18.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(60).caixas(new int[][] {{-32, -12, -47, 32, 12, 47}, {-27, -23, -47, 27, 23, 47}, {-16, -32, -47, 16, 32, 47}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JM_TONEL_ASA(new Ficha(Categoria.AVIAO, 96, 76).abertura(0.0F).eixos(0, 0).massa(30.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras", "trem_d", "trem_e", "trem_quebrado_d", "trem_quebrado_e"}, new double[] {0, 1, 1, 1, 0, 0})
			.raio(100).caixas(new int[][] {{-32, -12, -48, 32, 12, 48}, {-27, -23, -48, 27, 23, 48}, {-16, -32, -48, 16, 32, 48}, {-38, -34, -40, 38, -14, 44}, {-8, -8, -8, 8, 8, 8}, {-68, -62, 20, -52, -44, 38, 3}, {52, -62, 20, 68, -44, 38, 2}, {-65, -48, 27, -55, -24, 50, 5}, {55, -48, 27, 65, -24, 50, 4}})),
	AVIAO_JM_CAUDA(new Ficha(Categoria.AVIAO, 203, 64).abertura(0.0F).eixos(0, 0).massa(28.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.extras(new String[] {"cinta_frente"}, new double[] {0})
			.raio(109).caixas(new int[][] {{-32, -12, -102, 32, 12, -86}, {-27, -23, -102, 27, 23, -86}, {-16, -32, -102, 16, 32, -86}, {-32, -12, -87, 32, 12, -70}, {-27, -23, -87, 27, 23, -70}, {-16, -32, -87, 16, 32, -70}, {-32, -12, -71, 32, 12, -54}, {-27, -23, -71, 27, 23, -54}, {-16, -32, -71, 16, 32, -54}, {-31, -12, -55, 31, 13, -38}, {-27, -23, -55, 27, 24, -38}, {-16, -31, -55, 16, 32, -38}, {-30, -11, -39, 30, 14, -22}, {-26, -21, -39, 26, 24, -22}, {-16, -29, -39, 16, 32, -22}, {-29, -10, -23, 29, 14, -6}, {-25, -20, -23, 25, 24, -6}, {-15, -27, -23, 15, 31, -6}, {-27, -8, -7, 27, 17, 10}, {-23, -16, -7, 23, 24, 10}, {-14, -23, -7, 14, 31, 10}, {-24, -6, 9, 24, 19, 26}, {-21, -11, 9, 21, 25, 26}, {-13, -18, 9, 13, 31, 26}, {-21, -4, 25, 21, 21, 42}, {-18, -7, 25, 18, 25, 42}, {-11, -12, 25, 11, 30, 42}, {-18, -1, 41, 18, 24, 58}, {-16, -2, 41, 16, 25, 58}, {-9, -7, 41, 9, 30, 58}, {-15, 1, 57, 15, 26, 74}, {-13, 3, 57, 13, 24, 74}, {-8, -1, 57, 8, 28, 74}, {-11, 5, 73, 11, 27, 90}, {-9, 8, 73, 9, 24, 90}, {-6, 5, 73, 6, 27, 90}, {-7, 11, 89, 7, 25, 100}, {-6, 13, 89, 6, 23, 100}, {-5, 11, 89, 5, 25, 100}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JM_DERIVA(new Ficha(Categoria.AVIAO, 103, 10).abertura(0.0F).eixos(0, 0).massa(6.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b1, 0b1)
			.raio(69).escala(2).caixas(new int[][] {{-5, -38, -39, 5, -22, 44}, {-5, -22, -28, 5, -6, 44}, {-5, -6, -17, 5, 10, 44}, {-5, 10, -6, 5, 26, 44}, {-5, 26, 5, 5, 42, 44}, {-5, 39, 17, 5, 49, 44}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JM_PROFUNDOR(new Ficha(Categoria.AVIAO, 80, 93).abertura(0.0F).eixos(0, 0).massa(3.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.raio(59).escala(2).caixas(new int[][] {{-45, -5, 6, -29, 5, 35}, {-29, -5, -3, -13, 5, 33}, {-13, -5, -12, 3, 5, 30}, {3, -5, -21, 19, 5, 28}, {18, -5, -25, 27, 5, 25}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JM_ASA_INT(new Ficha(Categoria.AVIAO, 135, 118).abertura(0.0F).eixos(0, 0).massa(14.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b11, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima"}, new double[] {1, 0})
			.raio(89).escala(2).caixas(new int[][] {{-58, -5, -15, -42, 5, 65}, {-42, -5, -23, -26, 5, 61}, {-26, -5, -31, -10, 5, 57}, {-10, -5, -39, 6, 5, 53}, {6, -5, -47, 22, 5, 48}, {22, -5, -55, 38, 5, 44}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JM_ASA_EXT(new Ficha(Categoria.AVIAO, 100, 141).abertura(0.0F).eixos(0, 0).massa(8.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima", "ponta_curva_baixo", "ponta_curva_cima"}, new double[] {1, 0, 0, 1})
			.raio(117).escala(2).caixas(new int[][] {{-69, -5, 15, -53, 5, 48}, {-53, -5, 6, -37, 5, 45}, {-37, -5, -2, -21, 5, 42}, {-21, -5, -10, -5, 5, 40}, {-5, -5, -18, 11, 5, 37}, {11, -5, -26, 27, 5, 34}, {27, -5, -35, 43, 5, 31}, {43, -5, -43, 59, 5, 29}, {59, -5, -48, 69, 5, 26}, {-8, -8, -8, 8, 8, 8}, {-87, 0, 25, -68, 40, 66, 3}, {-87, -40, 25, -68, 0, 66, 2}})),
	AVIAO_JM_MOTOR(new Ficha(Categoria.AVIAO, 75, 36).abertura(0.0F).eixos(0, 0).massa(7.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b111, 0b111)
			.raio(54).caixas(new int[][] {{-17, -12, -35, 17, 12, 25}, {-15, -13, -35, 15, 13, 25}, {-9, -17, -35, 9, 17, 25}, {-10, -10, 25, 10, 10, 36}, {-8, -8, -8, 8, 8, 8}})),
	// --- M4A2b: o intermunicipal (o teco-teco, o bimotor, o turbo-hélice regional) ---
	// (lab/veiculos/aviao_tt_*.py, aviao_bm_*.py, aviao_tr_*.py e _intermunicipal.py; as fichas, do lab/tipos_java.py; a família, o
	// FamiliasIntermunicipais, gerada)
	AVIAO_TT_CABINE(new Ficha(Categoria.AVIAO, 67, 85).abertura(0.0F).eixos(0, 0).massa(1.2F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"carenagem_das_rodas", "helice", "trem", "trem_quebrado"}, new double[] {0, 1, 1, 0})
			.raio(47).caixas(new int[][] {{-9, -10, -30, 9, 7, -16}, {-9, -11, -17, 9, 7, -3}, {-9, -12, -4, 9, 7, 10}, {-9, -12, 9, 9, 7, 23}, {-9, -12, 22, 9, 7, 36}, {-8, -8, -8, 8, 8, 8}, {-15, -5, -36, 15, 5, -27, 1}, {-18, -10, 4, -8, 0, 14}, {-28, -4, 2, -18, 6, 12}, {-38, 1, 1, -28, 10, 10}, {8, -10, 4, 18, 0, 14}, {18, -4, 2, 28, 6, 12}, {28, 1, 1, 38, 10, 10}, {-25, -20, 7, -15, -11, 17, 2}, {-25, -20, 6, -15, -10, 17, 0}, {-25, -20, 7, -15, -11, 17, 3}, {15, -20, 7, 25, -11, 17, 2}, {15, -20, 6, 25, -10, 17, 0}, {15, -20, 7, 25, -11, 17, 3}, {-5, -20, -23, 5, -11, -13, 2}, {-5, -20, -23, 5, -10, -13, 0}, {-5, -12, -20, 5, -3, -9, 3}})),
	AVIAO_TT_CABINE_B(new Ficha(Categoria.AVIAO, 67, 85).abertura(0.0F).eixos(0, 0).massa(1.25F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"carenagem_das_rodas", "helice", "trem", "trem_quebrado"}, new double[] {0, 1, 1, 0})
			.raio(47).caixas(new int[][] {{-9, -10, -30, 9, 7, -16}, {-9, -11, -17, 9, 7, -3}, {-9, -12, -4, 9, 7, 10}, {-9, -12, 9, 9, 7, 23}, {-9, -12, 22, 9, 7, 36}, {-8, -8, -8, 8, 8, 8}, {-5, 4, -36, 5, 15, -27, 1}, {-14, -9, -36, 14, 5, -27, 1}, {-18, -10, 4, -8, 0, 14}, {-28, -4, 2, -18, 6, 12}, {-38, 1, 1, -28, 10, 10}, {8, -10, 4, 18, 0, 14}, {18, -4, 2, 28, 6, 12}, {28, 1, 1, 38, 10, 10}, {-25, -20, -11, -15, -11, -1, 2}, {-25, -20, -12, -15, -10, -1, 0}, {15, -20, -11, 25, -11, -1, 2}, {15, -20, -12, 25, -10, -1, 0}, {15, -20, -11, 25, -11, -1, 3}, {-20, -15, -10, -5, -6, 5, 3}})),
	AVIAO_TT_ASA(new Ficha(Categoria.AVIAO, 28, 176).abertura(0.0F).eixos(0, 0).massa(0.2F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.raio(91).escala(2).caixas(new int[][] {{-16, -5, -13, 0, 5, 13}, {-32, -5, -13, -16, 5, 13}, {-48, -5, -13, -32, 5, 13}, {-64, -5, -13, -48, 5, 12}, {-80, -5, -13, -64, 5, 9}, {-89, -5, -13, -79, 5, 7}, {0, -5, -13, 16, 5, 13}, {16, -5, -13, 32, 5, 13}, {32, -5, -13, 48, 5, 13}, {48, -5, -13, 64, 5, 12}, {64, -5, -13, 80, 5, 9}, {79, -5, -13, 89, 5, 7}, {-8, -5, -8, 8, 5, 8}})),
	AVIAO_TT_CAUDA(new Ficha(Categoria.AVIAO, 64, 55).abertura(0.0F).eixos(0, 0).massa(0.1F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.raio(40).caixas(new int[][] {{-8, -13, -30, 8, 6, -18}, {-8, -11, -18, 8, 5, -6}, {-7, -9, -6, 7, 4, 6}, {-6, -7, 6, 6, 3, 18}, {-5, -6, 18, 5, 3, 30}, {-8, -8, -8, 8, 8, 8}, {-27, -6, 6, -3, 4, 28}, {3, -6, 6, 27, 4, 28}, {-5, 1, -7, 5, 11, 31}, {-5, 8, 5, 5, 18, 30}, {-5, 13, 17, 5, 23, 30}})),
	AVIAO_TT_CAUDA_B(new Ficha(Categoria.AVIAO, 63, 55).abertura(0.0F).eixos(0, 0).massa(0.1F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.raio(40).caixas(new int[][] {{-8, -13, -30, 8, 6, -18}, {-8, -11, -18, 8, 5, -6}, {-7, -9, -6, 7, 4, 6}, {-6, -7, 6, 6, 3, 18}, {-5, -6, 18, 5, 3, 30}, {-8, -8, -8, 8, 8, 8}, {-27, -6, 6, -3, 4, 28}, {3, -6, 6, 27, 4, 28}, {-5, 1, 0, 5, 11, 31}, {-5, 8, 8, 5, 18, 30}, {-5, -8, 21, 5, 2, 30}})),
	AVIAO_BM_CABINE(new Ficha(Categoria.AVIAO, 91, 20).abertura(0.0F).eixos(0, 0).massa(1.2F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"trem", "trem_quebrado"}, new double[] {1, 0})
			.raio(48).caixas(new int[][] {{-8, -9, -45, 8, 3, -32}, {-9, -9, -33, 9, 5, -19}, {-9, -10, -20, 9, 9, -6}, {-9, -1, -7, 9, 11, 7}, {-9, -1, 6, 9, 11, 20}, {-9, -1, 19, 9, 11, 33}, {-9, -1, 32, 9, 11, 45}, {-8, -8, -8, 8, 8, 8}, {-5, -22, -34, 5, -9, -24, 0}, {-5, -14, -32, 5, -5, -20, 1}, {-5, -18, -24, 5, -8, -14, 1}})),
	AVIAO_BM_ASA(new Ficha(Categoria.AVIAO, 36, 184).abertura(0.0F).eixos(0, 0).massa(0.6F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"tanques_de_ponta", "trem_d", "trem_e", "trem_quebrado_d", "trem_quebrado_e"}, new double[] {0, 1, 1, 0, 0})
			.raio(102).escala(2).caixas(new int[][] {{-12, -5, -13, 0, 6, 17}, {-23, -4, -16, -11, 7, 16}, {-34, -3, -15, -22, 9, 15}, {-64, 0, -13, -50, 12, 13}, {-78, 2, -11, -64, 13, 11}, {-92, 3, -10, -78, 15, 10}, {0, -5, -13, 12, 6, 17}, {11, -4, -16, 23, 7, 16}, {22, -3, -15, 34, 9, 15}, {50, 0, -13, 64, 12, 13}, {64, 2, -11, 78, 13, 11}, {78, 3, -10, 92, 15, 10}, {-8, -5, -8, 8, 5, 8}, {-29, -13, -1, -18, -4, 9, 2}, {-28, -7, 2, -19, 2, 12, 4}, {18, -13, -1, 29, -4, 9, 1}, {18, -7, 2, 27, 2, 12, 3}, {-99, 5, -15, -89, 15, 13, 0}, {89, 5, -15, 99, 15, 13, 0}})),
	AVIAO_BM_MOTOR(new Ficha(Categoria.AVIAO, 72, 14).abertura(0.0F).eixos(0, 0).massa(0.25F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b111, 0b111)
			.extras(new String[] {"helice"}, new double[] {1})
			.raio(44).caixas(new int[][] {{-7, -8, -35, 7, 7, -13}, {-7, -8, -13, 7, 7, 11}, {-6, -6, 11, 6, 7, 35}, {-5, 4, -40, 5, 15, -31, 0}, {-14, -9, -40, 14, 5, -31, 0}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_BM_CAUDA(new Ficha(Categoria.AVIAO, 60, 69).abertura(0.0F).eixos(0, 0).massa(0.15F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.raio(44).caixas(new int[][] {{-9, -12, -28, 9, 6, -14}, {-8, -11, -14, 8, 5, 0}, {-6, -8, 0, 6, 3, 14}, {-5, -6, 14, 5, 4, 28}, {-8, -8, -8, 8, 8, 8}, {-34, -3, 4, -3, 7, 26}, {3, -3, 4, 34, 7, 26}, {-5, 4, -7, 5, 14, 28}, {-5, 11, 6, 5, 21, 27}, {-5, 16, 17, 5, 26, 27}})),
	AVIAO_TR_NARIZ(new Ficha(Categoria.AVIAO, 89, 47).abertura(0.0F).eixos(0, 0).massa(4.0F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"cinta_tras", "trem", "trem_quebrado"}, new double[] {1, 1, 0})
			.raio(52).caixas(new int[][] {{-15, -16, -44, 15, 9, -28}, {-13, -15, -44, 13, 8, -28}, {-8, -19, -44, 8, 12, -28}, {-21, -14, -28, 21, 11, -12}, {-18, -17, -28, 18, 14, -12}, {-11, -22, -28, 11, 20, -12}, {-23, -13, -12, 23, 12, 4}, {-20, -17, -12, 20, 17, 4}, {-12, -23, -12, 12, 23, 4}, {-23, -12, 4, 23, 12, 20}, {-20, -17, 4, 20, 17, 20}, {-12, -23, 4, 12, 23, 20}, {-23, -12, 20, 23, 12, 36}, {-20, -17, 20, 20, 17, 36}, {-12, -23, 20, 12, 23, 36}, {-23, -12, 35, 23, 12, 44}, {-20, -17, 35, 20, 17, 44}, {-12, -23, 35, 12, 23, 44}, {-8, -8, -8, 8, 8, 8}, {-6, -30, -20, 6, -18, -8, 1}, {-5, -23, -15, 5, -13, 2, 2}})),
	AVIAO_TR_TONEL_A(new Ficha(Categoria.AVIAO, 72, 47).abertura(0.0F).eixos(0, 0).massa(2.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(45).caixas(new int[][] {{-23, -12, -36, 23, 12, 36}, {-20, -17, -36, 20, 17, 36}, {-12, -23, -36, 12, 23, 36}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_TR_TONEL_B(new Ficha(Categoria.AVIAO, 72, 47).abertura(0.0F).eixos(0, 0).massa(2.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(45).caixas(new int[][] {{-23, -12, -36, 23, 12, 36}, {-20, -17, -36, 20, 17, 36}, {-12, -23, -36, 12, 23, 36}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_TR_TONEL_ASA(new Ficha(Categoria.AVIAO, 87, 60).abertura(0.0F).eixos(0, 0).massa(4.5F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras", "trem_d", "trem_e", "trem_quebrado_d", "trem_quebrado_e"}, new double[] {0, 1, 1, 1, 0, 0})
			.raio(53).caixas(new int[][] {{-23, -12, -40, 23, 12, 40}, {-20, -17, -40, 20, 17, 40}, {-12, -23, -40, 12, 23, 40}, {-8, -8, -8, 8, 8, 8}, {-16, 22, -36, 16, 32, 32}, {-30, -17, -30, -18, -6, 18}, {18, -17, -30, 30, -6, 18}, {-41, -30, -4, -25, -16, 12, 3}, {-38, -23, 2, -28, -14, 15, 5}, {25, -30, -4, 41, -16, 12, 2}, {28, -23, 2, 38, -14, 15, 4}})),
	AVIAO_TR_CAUDA(new Ficha(Categoria.AVIAO, 113, 47).abertura(0.0F).eixos(0, 0).massa(2.6F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "escada"}, new double[] {0, 0})
			.raio(70).caixas(new int[][] {{-23, -12, -56, 23, 12, -40}, {-20, -17, -56, 20, 17, -40}, {-12, -23, -56, 12, 23, -40}, {-23, -12, -40, 23, 13, -24}, {-20, -17, -40, 20, 17, -24}, {-12, -23, -40, 12, 24, -24}, {-23, -12, -24, 23, 13, -8}, {-20, -16, -24, 20, 18, -8}, {-12, -22, -24, 12, 24, -8}, {-22, -11, -8, 22, 14, 8}, {-19, -14, -8, 19, 18, 8}, {-11, -20, -8, 11, 24, 8}, {-19, -8, 8, 19, 17, 24}, {-16, -10, 8, 16, 18, 24}, {-10, -15, 8, 10, 23, 24}, {-15, -5, 24, 15, 20, 40}, {-13, -4, 24, 13, 18, 40}, {-8, -8, 24, 8, 23, 40}, {-11, 0, 40, 11, 21, 56}, {-9, 2, 40, 9, 18, 56}, {-6, 0, 40, 6, 21, 56}, {-8, -8, -8, 8, 8, 8}, {-40, -30, -48, -21, -11, -36, 1}})),
	AVIAO_TR_DERIVA(new Ficha(Categoria.AVIAO, 84, 118).abertura(0.0F).eixos(0, 0).massa(0.8F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b1, 0b1)
			.raio(85).escala(2).caixas(new int[][] {{-5, -29, -33, 5, -13, 31}, {-5, -13, -22, 5, 3, 33}, {-5, 3, -12, 5, 19, 35}, {-5, 19, -1, 5, 35, 36}, {-58, 33, 14, -5, 43, 44}, {5, 33, 14, 58, 43, 44}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_TR_ASA(new Ficha(Categoria.AVIAO, 42, 205).abertura(0.0F).eixos(0, 0).massa(2.4F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.raio(105).escala(2).caixas(new int[][] {{-102, -5, -10, -86, 5, 15}, {-87, -5, -11, -71, 5, 15}, {-72, -5, -12, -56, 5, 16}, {-57, -5, -13, -41, 5, 16}, {-42, -5, -13, -25, 5, 17}, {-26, -5, -14, -10, 5, 17}, {-11, -5, -15, 5, 5, 18}, {4, -5, -16, 20, 5, 18}, {19, -5, -17, 36, 5, 19}, {35, -5, -18, 51, 5, 19}, {50, -5, -19, 66, 5, 20}, {65, -5, -20, 81, 5, 20}, {80, -5, -21, 96, 5, 21}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_TR_MOTOR(new Ficha(Categoria.AVIAO, 106, 22).abertura(0.0F).eixos(0, 0).massa(1.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b111, 0b111)
			.extras(new String[] {"helice"}, new double[] {1})
			.raio(67).caixas(new int[][] {{-11, -11, -49, 11, 8, -25}, {-11, -11, -25, 11, 8, 9}, {-11, -11, 9, 11, 8, 35}, {-8, -7, 35, 8, 8, 55}, {-5, -31, -59, 5, 31, -47, 0}, {-27, -16, -59, 27, 16, -47, 0}, {-8, -8, -8, 8, 8, 8}})),
	// --- M4A2c: o nacional (o jato regional) ---
	// (M4A2c, 08/10/2026: a família jato_regional, a classe E175/E190, sem marca nem nome: lab/veiculos/aviao_jr_*.py e
	// _jato_regional.py; as fichas, do lab/tipos_java.py)
	AVIAO_JR_NARIZ(new Ficha(Categoria.AVIAO, 154, 52).abertura(0.0F).eixos(0, 0).massa(30.0F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"cinta_tras", "escada_embutida", "escorregador", "trem", "trem_quebrado"}, new double[] {1, 0, 0, 1, 0})
			.raio(83).caixas(new int[][] {{-16, -16, -77, 16, 9, -60}, {-14, -16, -77, 14, 8, -60}, {-9, -20, -77, 9, 13, -60}, {-23, -14, -61, 23, 11, -44}, {-20, -18, -61, 20, 15, -44}, {-12, -24, -61, 12, 21, -44}, {-25, -13, -45, 25, 12, -28}, {-22, -19, -45, 22, 18, -28}, {-13, -26, -45, 13, 25, -28}, {-26, -13, -29, 26, 12, -12}, {-22, -19, -29, 22, 19, -12}, {-13, -26, -29, 13, 26, -12}, {-26, -13, -13, 26, 12, 4}, {-22, -19, -13, 22, 19, 4}, {-13, -26, -13, 13, 26, 4}, {-26, -12, 3, 26, 12, 20}, {-22, -19, 3, 22, 19, 20}, {-13, -26, 3, 13, 26, 20}, {-26, -12, 19, 26, 12, 36}, {-22, -19, 19, 22, 19, 36}, {-13, -26, 19, 13, 26, 36}, {-26, -12, 35, 26, 12, 52}, {-22, -19, 35, 22, 19, 52}, {-13, -26, 35, 13, 26, 52}, {-26, -12, 51, 26, 12, 68}, {-22, -19, 51, 22, 19, 68}, {-13, -26, 51, 13, 26, 68}, {-26, -12, 67, 26, 12, 76}, {-22, -19, 67, 22, 19, 76}, {-13, -26, 67, 13, 26, 76}, {-8, -8, -8, 8, 8, 8}, {-6, -50, -16, 6, -40, -5, 3}, {-5, -36, -12, 5, -22, 11, 4}})),
	AVIAO_JR_TONEL_A(new Ficha(Categoria.AVIAO, 36, 52).abertura(0.0F).eixos(0, 0).massa(7.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(35).caixas(new int[][] {{-26, -12, -18, 26, 12, 18}, {-22, -19, -18, 22, 19, 18}, {-13, -26, -18, 13, 26, 18}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JR_TONEL_B(new Ficha(Categoria.AVIAO, 36, 52).abertura(0.0F).eixos(0, 0).massa(7.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(37).caixas(new int[][] {{-26, -12, -18, 26, 12, 18}, {-22, -19, -18, 22, 19, 18}, {-13, -26, -18, 13, 26, 18}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JR_TONEL_ASA(new Ficha(Categoria.AVIAO, 84, 58).abertura(0.0F).eixos(0, 0).massa(20.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras", "trem_d", "trem_e", "trem_quebrado_d", "trem_quebrado_e"}, new double[] {0, 1, 1, 1, 0, 0})
			.raio(80).caixas(new int[][] {{-26, -12, -42, 26, 12, 42}, {-22, -19, -42, 22, 19, 42}, {-13, -26, -42, 13, 26, 42}, {-29, -27, -38, 29, -14, 40}, {-8, -8, -8, 8, 8, 8}, {-54, -50, 13, -38, -34, 31, 3}, {38, -50, 13, 54, -34, 31, 2}, {-51, -39, 20, -41, -21, 40, 5}, {41, -39, 20, 51, -21, 40, 4}})),
	AVIAO_JR_CAUDA(new Ficha(Categoria.AVIAO, 198, 52).abertura(0.0F).eixos(0, 0).massa(18.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.extras(new String[] {"cinta_frente"}, new double[] {0})
			.raio(104).caixas(new int[][] {{-26, -12, -99, 26, 12, -82}, {-22, -19, -99, 22, 19, -82}, {-13, -26, -99, 13, 26, -82}, {-26, -12, -83, 26, 12, -66}, {-22, -19, -83, 22, 19, -66}, {-13, -26, -83, 13, 26, -66}, {-26, -12, -66, 26, 12, -49}, {-22, -19, -66, 22, 19, -49}, {-13, -26, -66, 13, 26, -49}, {-26, -12, -50, 26, 12, -33}, {-22, -19, -50, 22, 19, -33}, {-13, -26, -50, 13, 26, -33}, {-26, -12, -33, 26, 12, -16}, {-22, -19, -33, 22, 19, -16}, {-13, -26, -33, 13, 26, -16}, {-26, -12, -17, 26, 13, 0}, {-22, -18, -17, 22, 19, 0}, {-13, -25, -17, 13, 26, 0}, {-24, -11, 0, 24, 14, 17}, {-21, -17, 0, 21, 19, 17}, {-13, -23, 0, 13, 26, 17}, {-22, -9, 16, 22, 16, 33}, {-19, -13, 16, 19, 20, 33}, {-12, -19, 16, 12, 25, 33}, {-19, -7, 33, 19, 18, 50}, {-17, -9, 33, 17, 20, 50}, {-10, -14, 33, 10, 25, 50}, {-16, -4, 49, 16, 21, 66}, {-14, -3, 49, 14, 20, 66}, {-8, -7, 49, 8, 24, 66}, {-12, -1, 66, 12, 23, 83}, {-10, 2, 66, 10, 20, 83}, {-6, -1, 66, 6, 23, 83}, {-8, 6, 82, 8, 21, 99}, {-7, 8, 82, 7, 19, 99}, {-5, 6, 82, 5, 21, 99}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JR_DERIVA(new Ficha(Categoria.AVIAO, 96, 10).abertura(0.0F).eixos(0, 0).massa(3.5F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b1, 0b1)
			.raio(64).escala(2).caixas(new int[][] {{-5, -36, -40, 5, -20, 28}, {-5, -20, -27, 5, -4, 33}, {-5, -4, -15, 5, 12, 37}, {-5, 12, -2, 5, 28, 41}, {-5, 28, 11, 5, 44, 45}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JR_PROFUNDOR(new Ficha(Categoria.AVIAO, 71, 83).abertura(0.0F).eixos(0, 0).massa(1.5F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.raio(52).escala(2).caixas(new int[][] {{-40, -5, 9, -24, 5, 32}, {-24, -5, -1, -8, 5, 29}, {-8, -5, -12, 8, 5, 27}, {8, -5, -21, 23, 5, 24}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JR_ASA(new Ficha(Categoria.AVIAO, 134, 191).abertura(0.0F).eixos(0, 0).massa(12.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima", "ponta_curva_baixo", "ponta_curva_cima"}, new double[] {1, 0, 0, 1})
			.raio(131).escala(2).caixas(new int[][] {{-94, -5, 31, -78, 5, 61}, {-78, -5, 22, -62, 5, 58}, {-62, -5, 14, -46, 5, 54}, {-46, -5, 5, -30, 5, 51}, {-30, -5, -3, -14, 5, 48}, {-14, -5, -12, 2, 5, 44}, {2, -5, -21, 18, 5, 41}, {18, -5, -29, 34, 5, 38}, {34, -5, -38, 50, 5, 34}, {50, -5, -46, 66, 5, 31}, {65, -5, -50, 75, 5, 28}, {-8, -8, -8, 8, 8, 8}, {-106, 0, 40, -93, 24, 73, 3}, {-106, -24, 40, -93, 0, 73, 2}})),
	AVIAO_JR_MOTOR(new Ficha(Categoria.AVIAO, 55, 25).abertura(0.0F).eixos(0, 0).massa(4.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b111, 0b111)
			.raio(38).caixas(new int[][] {{-12, -12, -26, 12, 12, 18}, {-10, -9, -26, 10, 9, 18}, {-6, -12, -26, 6, 12, 18}, {-7, -7, 18, 7, 7, 29}, {-8, -8, -8, 8, 8, 8}})),
	// --- M4A2d: o internacional (o jato largo) ---
	// (M4A2d, 08/10/2026: a família jato_largo, o widebody bimotor; lab/veiculos/aviao_jl_*.py e _jato_largo.py; as fichas, do
	// lab/tipos_java.py. A asa de fora curta é a do curto, de 3 tonéis, e a longa a do médio e do longo: a crítica do M4A2, 20)
	AVIAO_JL_NARIZ(new Ficha(Categoria.AVIAO, 177, 91).abertura(0.0F).eixos(0, 0).massa(70.0F).portas(3).semRodas(0).afunda(0)
			.formas(0b1111, 0b11, 0b111, 0b1, 0b1)
			.extras(new String[] {"cinta_tras", "escorregador", "trem", "trem_quebrado"}, new double[] {1, 0, 1, 0})
			.raio(144).caixas(new int[][] {{-21, -22, -88, 21, 3, -72}, {-18, -25, -88, 18, 6, -72}, {-11, -31, -88, 11, 12, -72}, {-30, -19, -72, 30, 6, -56}, {-26, -29, -72, 26, 16, -56}, {-16, -37, -72, 16, 24, -56}, {-36, -17, -56, 36, 8, -40}, {-31, -31, -56, 31, 22, -40}, {-19, -41, -56, 19, 32, -40}, {-40, -15, -40, 40, 10, -24}, {-35, -32, -40, 35, 27, -24}, {-21, -43, -40, 21, 38, -24}, {-43, -14, -24, 43, 11, -8}, {-37, -33, -24, 37, 30, -8}, {-22, -44, -24, 22, 42, -8}, {-45, -13, -8, 45, 12, 8}, {-38, -33, -8, 38, 32, 8}, {-23, -45, -8, 23, 44, 8}, {-45, -13, 8, 45, 12, 24}, {-39, -33, 8, 39, 33, 24}, {-23, -45, 8, 23, 45, 24}, {-45, -12, 24, 45, 12, 40}, {-39, -33, 24, 39, 33, 40}, {-23, -45, 24, 23, 45, 40}, {-45, -12, 40, 45, 12, 56}, {-39, -33, 40, 39, 33, 56}, {-23, -45, 40, 23, 45, 56}, {-45, -12, 56, 45, 12, 72}, {-39, -33, 56, 39, 33, 72}, {-23, -45, 56, 23, 45, 72}, {-45, -12, 72, 45, 12, 88}, {-39, -33, 72, 39, 33, 88}, {-23, -45, 72, 23, 45, 88}, {-8, -8, -8, 8, 8, 8}, {-9, -88, -5, 9, -70, 13, 2}, {-9, -62, 1, 9, -38, 42, 3}})),
	AVIAO_JL_TONEL_A(new Ficha(Categoria.AVIAO, 104, 91).abertura(0.0F).eixos(0, 0).massa(32.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(73).caixas(new int[][] {{-45, -12, -52, 45, 12, 52}, {-39, -33, -52, 39, 33, 52}, {-23, -45, -52, 23, 45, 52}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_TONEL_B(new Ficha(Categoria.AVIAO, 104, 91).abertura(0.0F).eixos(0, 0).massa(32.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras"}, new double[] {0, 1})
			.raio(73).caixas(new int[][] {{-45, -12, -52, 45, 12, 52}, {-39, -33, -52, 39, 33, 52}, {-23, -45, -52, 23, 45, 52}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_TONEL_ASA(new Ficha(Categoria.AVIAO, 176, 96).abertura(0.0F).eixos(0, 0).massa(70.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b111, 0b111, 0b111)
			.extras(new String[] {"cinta_frente", "cinta_tras", "trem_d", "trem_e", "trem_quebrado_d", "trem_quebrado_e"}, new double[] {0, 1, 1, 1, 0, 0})
			.raio(152).caixas(new int[][] {{-45, -12, -88, 45, 12, 88}, {-39, -33, -88, 39, 33, 88}, {-23, -45, -88, 23, 45, 88}, {-48, -50, -78, 48, -24, 78}, {-8, -8, -8, 8, 8, 8}, {-100, -88, 17, -68, -64, 73, 3}, {68, -88, 17, 100, -64, 73, 2}, {-89, -75, 42, -79, -38, 88, 5}, {79, -75, 42, 89, -38, 88, 4}})),
	AVIAO_JL_CAUDA(new Ficha(Categoria.AVIAO, 216, 91).abertura(0.0F).eixos(0, 0).massa(46.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b111, 0b1, 0b111, 0b111)
			.extras(new String[] {"cinta_frente"}, new double[] {0})
			.raio(120).caixas(new int[][] {{-45, -12, -108, 45, 12, -92}, {-39, -33, -108, 39, 33, -92}, {-23, -45, -108, 23, 45, -92}, {-45, -12, -92, 45, 12, -76}, {-39, -33, -92, 39, 33, -76}, {-23, -45, -92, 23, 45, -76}, {-45, -12, -76, 45, 12, -60}, {-39, -33, -76, 39, 33, -60}, {-23, -45, -76, 23, 45, -60}, {-45, -12, -60, 45, 12, -44}, {-39, -33, -60, 39, 33, -44}, {-23, -45, -60, 23, 45, -44}, {-45, -12, -44, 45, 13, -28}, {-39, -33, -44, 39, 33, -28}, {-23, -45, -44, 23, 45, -28}, {-44, -12, -28, 44, 13, -12}, {-38, -32, -28, 38, 33, -12}, {-23, -44, -28, 23, 45, -12}, {-44, -11, -12, 44, 14, 4}, {-38, -31, -12, 38, 33, 4}, {-22, -42, -12, 22, 45, 4}, {-41, -9, 4, 41, 16, 20}, {-36, -27, 4, 36, 34, 20}, {-21, -38, 4, 21, 45, 20}, {-39, -7, 20, 39, 18, 36}, {-33, -23, 20, 33, 34, 36}, {-20, -33, 20, 20, 44, 36}, {-35, -4, 36, 35, 21, 52}, {-30, -17, 36, 30, 34, 52}, {-18, -27, 36, 18, 43, 52}, {-31, -1, 52, 31, 24, 68}, {-26, -11, 52, 26, 34, 68}, {-16, -19, 52, 16, 42, 68}, {-25, 3, 68, 25, 28, 84}, {-22, -3, 68, 22, 34, 84}, {-13, -10, 68, 13, 40, 84}, {-19, 6, 84, 19, 31, 100}, {-16, 5, 84, 16, 33, 100}, {-10, 0, 84, 10, 38, 100}, {-11, 12, 99, 11, 33, 108}, {-9, 15, 99, 9, 30, 108}, {-6, 12, 99, 6, 33, 108}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_DERIVA(new Ficha(Categoria.AVIAO, 179, 12).abertura(0.0F).eixos(0, 0).massa(12.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b1, 0b1)
			.raio(117).escala(2).caixas(new int[][] {{-5, -60, -74, 5, -44, 33}, {-5, -44, -60, 5, -28, 41}, {-5, -28, -46, 5, -12, 48}, {-5, -12, -31, 5, 4, 55}, {-5, 4, -17, 5, 20, 63}, {-5, 20, -2, 5, 36, 70}, {-5, 36, 12, 5, 52, 77}, {-5, 52, 27, 5, 68, 85}, {-5, 67, 41, 5, 76, 88}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_PROFUNDOR(new Ficha(Categoria.AVIAO, 131, 145).abertura(0.0F).eixos(0, 0).massa(6.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.raio(94).escala(2).caixas(new int[][] {{-71, -5, 18, -55, 5, 59}, {-55, -5, 9, -39, 5, 56}, {-39, -5, -1, -23, 5, 52}, {-23, -5, -11, -7, 5, 48}, {-7, -5, -21, 9, 5, 44}, {9, -5, -31, 25, 5, 40}, {25, -5, -41, 41, 5, 36}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_ASA_INT(new Ficha(Categoria.AVIAO, 185, 137).abertura(0.0F).eixos(0, 0).massa(34.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b11, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima"}, new double[] {1, 0})
			.raio(114).escala(2).caixas(new int[][] {{-67, -7, -12, -52, 7, 84}, {-53, -7, -21, -37, 7, 84}, {-38, -7, -30, -22, 7, 84}, {-23, -7, -39, -7, 7, 84}, {-8, -7, -48, 8, 7, 84}, {7, -7, -57, 23, 7, 84}, {22, -7, -66, 37, 7, 84}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_ASA_MEIO(new Ficha(Categoria.AVIAO, 147, 147).abertura(0.0F).eixos(0, 0).massa(18.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b11, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima"}, new double[] {1, 0})
			.raio(101).escala(2).caixas(new int[][] {{-70, -5, 4, -54, 5, 72}, {-55, -5, -5, -38, 5, 66}, {-39, -5, -15, -23, 5, 60}, {-24, -5, -24, -7, 5, 53}, {-8, -5, -34, 8, 5, 47}, {7, -5, -43, 24, 5, 41}, {23, -5, -53, 39, 5, 34}, {38, -5, -62, 55, 5, 28}, {54, -5, -72, 70, 5, 22}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_ASA_EXT_CURTA(new Ficha(Categoria.AVIAO, 91, 83).abertura(0.0F).eixos(0, 0).massa(6.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima"}, new double[] {1, 0})
			.raio(61).escala(2).caixas(new int[][] {{-40, -5, -6, -24, 5, 45}, {-24, -5, -16, -8, 5, 38}, {-8, -5, -26, 8, 5, 32}, {8, -5, -35, 24, 5, 26}, {24, -5, -45, 40, 5, 19}, {-8, -8, -8, 8, 8, 8}})),
	AVIAO_JL_ASA_EXT_LONGA(new Ficha(Categoria.AVIAO, 150, 184).abertura(0.0F).eixos(0, 0).massa(12.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b1111, 0b1, 0b111, 0b11)
			.extras(new String[] {"carenagens_baixo", "carenagens_cima", "ponta_curva_baixo", "ponta_curva_cima"}, new double[] {1, 0, 0, 1})
			.raio(158).escala(2).caixas(new int[][] {{-90, -5, 26, -75, 5, 75}, {-75, -5, 16, -60, 5, 67}, {-60, -5, 7, -45, 5, 59}, {-45, -5, -2, -30, 5, 52}, {-30, -5, -11, -15, 5, 44}, {-15, -5, -20, 0, 5, 37}, {0, -5, -29, 15, 5, 29}, {15, -5, -39, 30, 5, 21}, {30, -5, -48, 45, 5, 14}, {45, -5, -57, 60, 5, 6}, {60, -5, -66, 75, 5, -2}, {75, -5, -75, 90, 5, -9}, {-8, -8, -8, 8, 8, 8}, {-94, 0, 35, -85, 15, 112, 3}, {-94, -15, 35, -85, 0, 112, 2}, {-97, 15, 35, -85, 30, 112, 3}, {-97, -30, 35, -85, -15, 112, 2}, {-101, 30, 35, -85, 45, 112, 3}, {-101, -45, 35, -85, -30, 112, 2}})),
	AVIAO_JL_MOTOR(new Ficha(Categoria.AVIAO, 121, 49).abertura(0.0F).eixos(0, 0).massa(22.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b11, 0b11, 0b11, 0b111, 0b111)
			.raio(75).escala(2).caixas(new int[][] {{-24, -12, -50, 24, 12, 46}, {-21, -18, -50, 21, 18, 46}, {-12, -24, -50, 12, 24, 46}, {-14, -14, 46, 14, 14, 70}, {-8, -8, -8, 8, 8, 8}})),
	// --- M4A2e2: as peças soltas (PECA) ---
	// as peças soltas dos aviões, comuns a todas as famílias (lab/veiculos/peca_*.py e _peca.py; as fichas, do lab/tipos_java.py): a roda,
	// a perna do trem do corredor único e o truque de 4 rodas do widebody, a fileira de 3 poltronas, o contêiner de porão, o painel do
	// casco, a porta (com o escorregador) e o escombro do teto do hangar. Quem as põe é o Avioes (a parte e2 do plano do M4A2)
	PECA_RODA(new Ficha(Categoria.PECA, 18, 9).abertura(0.0F).eixos(0, 0).massa(0.15F).portas(0).semRodas(3.5).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-9, 9, 18}})),
	PECA_PERNA(new Ficha(Categoria.PECA, 47, 23).abertura(0.0F).eixos(-14, -14).massa(0.8F).portas(0).semRodas(3.5).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-23, -5, 18}, {-5, 17, 14}, {17, 24, 12}})),
	PECA_PERNA_LARGA(new Ficha(Categoria.PECA, 44, 25).abertura(0.0F).eixos(-12, 12).massa(1.6F).portas(0).semRodas(4).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-22, -3, 20}, {-3, 3, 30}, {3, 22, 20}})),
	PECA_POLTRONAS(new Ficha(Categoria.PECA, 24, 12).abertura(0.0F).eixos(0, 0).massa(0.06F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-12, 12, 18}})),
	PECA_CONTEINER(new Ficha(Categoria.PECA, 24, 32).abertura(0.0F).eixos(0, 0).massa(0.12F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-12, 12, 26}})),
	PECA_PAINEL(new Ficha(Categoria.PECA, 40, 44).abertura(0.0F).eixos(0, 0).massa(0.05F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-20, 20, 12}})),
	PECA_PORTA(new Ficha(Categoria.PECA, 30, 14).abertura(0.0F).eixos(0, 0).massa(0.06F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"escorregador"}, new double[] {0})
			.perfil(new int[][] {{-15, 15, 6}, {-3, 15, 8, 0}})),
	PECA_ESCOMBRO(new Ficha(Categoria.PECA, 64, 40).abertura(0.0F).eixos(0, 0).massa(0.4F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-32, 2, 9}, {2, 32, 11}})),
	// --- 16/10/2026: as PEÇAS SOLTAS DOS CARROS (PECA; o pedido do dono de 06/10/2026, "rodas, pneus e peças jogados perto, portas
	// caídas"): a roda de carro, a porta caída, o capô e o para-choque tortos, as miudezas (os cacos, o retrovisor, a calota) e os pneus
	// empilhados do posto (lab/veiculos/peca_*.py e _peca_carro.py; as fichas, do lab/tipos_java.py). Quem as põe é o JuntoDosCarros,
	// pelo Estacionar. Antes dos militares (a ordem dos de antes não muda; a ficha guardada lê o tipo pelo nome) ---
	PECA_RODA_DE_CARRO(new Ficha(Categoria.PECA, 10, 4).abertura(0.0F).eixos(0, 0).massa(0.02F).portas(0).semRodas(2).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-5, 5, 10}})),
	PECA_PORTA_DE_CARRO(new Ficha(Categoria.PECA, 16, 19)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.03F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-8, 5, 2}, {5, 8, 3}})),
	PECA_CAPO(new Ficha(Categoria.PECA, 17, 24)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.03F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-9, -4, 3}, {-4, 5, 5}, {5, 9, 3}})),
	PECA_PARA_CHOQUE(new Ficha(Categoria.PECA, 28, 4).abertura(0.0F).eixos(0, 0).massa(0.02F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-14, 14, 2}})),
	PECA_MIUDEZAS(new Ficha(Categoria.PECA, 12, 12)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.005F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cacos", "calota", "retrovisor"}, new double[] {0, 0, 0}, 0, 1, 2)
			.perfil(new int[][] {{-6, 6, 1}, {1, 4, 2, 2}})),
	PECA_PNEUS_EMPILHADOS(new Ficha(Categoria.PECA, 10, 11).abertura(0.0F).eixos(0, 0).massa(0.1F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"pneu_3", "pneu_4", "pneu_5"}, new double[] {0.6, 0.4, 0.2}, 0, 1, 2)
			.perfil(new int[][] {{-5, 5, 8}, {-5, 4, 12, 0}, {-4, 5, 16, 1}, {-5, 5, 20, 2}})),
	// --- A ATUALIZAÇÃO DE VARIAÇÃO (17/10/2026, a frente 1V; o plano da variação §9.2): as PEÇAS NOVAS DOS CARROS (PECA; o pedido do dono de
	// 16/10/2026: a frente arrancada, o motor, o radiador e as engrenagens, "priorizar textura e reduzir o tamanho do objeto"), depois das
	// peças de 16/10/2026 e antes dos militares (o JuntoDosCarrosTest exige as peças antes do JIPE; a ficha guardada lê o tipo pelo nome: os
	// saves não estragam). Os modelos em lab/veiculos/peca_*.py; as fichas, do lab/tipos_java.py. Quem as põe: o JuntoDosCarros e o NaOficina ---
	PECA_FRENTE_DE_CARRO(new Ficha(Categoria.PECA, 8, 26)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.03F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-4, 4, 3}})),
	PECA_MOTOR(new Ficha(Categoria.PECA, 7, 9)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.12F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-4, 4, 6}})),
	PECA_RADIADOR(new Ficha(Categoria.PECA, 10, 14)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.04F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-5, 5, 2}})),
	PECA_ENGRENAGENS(new Ficha(Categoria.PECA, 6, 7)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.02F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-3, 3, 2}})),
	// --- A DECORAÇÃO PARTE 3 (18/10/2026, a frente 1C; o plano-onda1 §2.2): as METADES DO CARRO PARTIDO (PECA; a pendência da variação aprovada
	// pelo dono: "o carro cortado ao meio"), o sedã cortado pela função do lab/veiculos/_metade.py, depois das peças da variação e antes do
	// JIPE (a ficha guardada lê o tipo pelo nome). Quem as põe: o CarroPartido, no lugar do sedã batido de frente da rodovia ---
	PECA_METADE_DIANTEIRA(new Ficha(Categoria.PECA, 41, 28)
			.abertura(0.0F)
			.eixos(-7, -7).massa(0.6F)
			.portas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-19, 4, 13}, {4, 20, 23}})),
	PECA_METADE_TRASEIRA(new Ficha(Categoria.PECA, 31, 28)
			.abertura(0.0F)
			.eixos(3, 3).massa(0.6F)
			.portas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-14, -1, 23}, {-1, 15, 14}})),
	// --- A DECORAÇÃO PARTE 3, A ONDA 2, A FRENTE 2C (30/10/2026): as PEÇAS da 2C (PECA), depois das metades do carro partido e antes do JIPE
	// (a ficha guardada lê o tipo pelo nome): o TETO CORTADO do carro de treino e do resgate interrompido, a BARRA DE REBOQUE solta do pátio, o
	// MOTOR DE AVIÃO NO BERÇO (o turbofan, a turbina fina do caça, a carenagem, a lona), o CANOPI SOLTO e o TANQUE SUBALAR no carrinho do
	// hangar do caça. Os modelos em lab/veiculos/peca_*.py; as fichas, do lab/tipos_java.py. Quem os põe: Resgates, AtendimentoDeSolo,
	// NoHangar e NaBase ---
	PECA_TETO_DE_CARRO(new Ficha(Categoria.PECA, 30, 26)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.05F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-15, 15, 4}})),
	PECA_BARRA_DE_REBOQUE(new Ficha(Categoria.PECA, 80, 7)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.2F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-40, 40, 7}})),
	PECA_MOTOR_DE_AVIAO(new Ficha(Categoria.PECA, 64, 28)
			.abertura(0.0F)
			.eixos(0, 0).massa(3.0F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"carenagem", "lona", "motor", "turbina"}, new double[] {0, 0, 0, 0}, 0, 1, 2, 3)
			.perfil(new int[][] {{-28, 28, 10}, {-28, 28, 34, 0}, {-28, 28, 34, 1}, {-28, 28, 33, 2}, {-28, 28, 23, 3}})),
	PECA_CANOPI(new Ficha(Categoria.PECA, 50, 14)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.1F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-25, 25, 12}})),
	PECA_TANQUE_SUBALAR(new Ficha(Categoria.PECA, 52, 13)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.2F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-28, 28, 18}})),
	// --- M4A4 (15/10/2026): os VEÍCULOS MILITARES (Categoria.MILITAR, fora da rua: nenhum aparece no trânsito comum; quem os põe é o
	// Militares, para a base e o bloqueio das etapas seguintes). Os modelos em lab/veiculos/jipe.py, caminhao_militar.py, blindado.py,
	// helicoptero.py e caca.py (a camuflagem e o número pintado: _militar.py); as fichas, do lab/tipos_java.py. O helicóptero e o caça
	// têm a colisão nas CAIXAS explícitas (como as seções de avião, mas com a origem no chão e a Postura assentando), dentro da régua
	// dos 10 m (o raio). O avião de transporte não tem tipo: é a família do turbo-hélice regional com a pintura militar (Militares) ---
	JIPE(new Ficha(Categoria.MILITAR, 66, 30)
			.abertura(0.0F)
			.eixos(-22, 19).massa(1.5F)
			.portas(3)
			.afunda(0)
			.formas(0b11111111, 0b1, 0b1, 0b1111111, 0b1111111)
			.extras(new String[] {"capota", "galoes", "numero_a", "numero_b", "numero_c", "para_brisa", "para_brisa_dobrado", "santo_antonio", "sapa_ferramentas", "socorro_cruz", "socorro_macas", "transmissao_antena"}, new double[] {0.45, 0.35, 0.3, 0.25, 0.2, 0.75, 0.15, 0.8, 0, 0, 0, 0}, 0, 4, 5, 6, 7, 10)
			.perfil(new int[][] {{-34, -32, 9}, {-32, -12, 17}, {-12, -11, 15}, {-11, -10, 18}, {-10, -2, 15}, {-2, 31, 17}, {31, 32, 12}, {-15, 29, 27, 0}, {28, 32, 19, 1}, {-29, -18, 18, 4}, {-15, -14, 26, 5}, {-24, -15, 18, 6}, {4, 5, 26, 7}, {4, 27, 29, 10}, {-25, 32, 31, 11}})),
	CAMINHAO_MILITAR(new Ficha(Categoria.MILITAR, 128, 40)
			.abertura(-1.5F)
			.eixos(-50, 42).massa(10.0F)
			.semRodas(5)
			.afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {12, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"espelhos", "lona", "lona_rasgada", "numero_a", "numero_b", "quebra_sol", "tropa_carga_caida", "tropa_lona_enrolada", "tropa_mochilas"}, new double[] {0.7, 0.6, 0.25, 0.35, 0.3, 0.3, 0, 0, 0}, 7)
			.perfil(new int[][] {{-64, -63, 11}, {-63, -62, 26}, {-62, -36, 46}, {-36, -34, 16}, {-34, -31, 31}, {-31, -30, 46}, {-30, -8, 31}, {-8, -7, 46}, {-7, 15, 31}, {15, 16, 46}, {16, 38, 31}, {38, 39, 46}, {39, 60, 31}, {60, 61, 46}, {61, 63, 31}, {63, 64, 29}, {-35, 64, 48, 1}, {-35, 64, 48, 2}, {-64, -62, 45, 5}, {-34, 63, 50, 7}})),
	BLINDADO(new Ficha(Categoria.MILITAR, 113, 42)
			.abertura(-1.5F)
			.eixos(-36, 30).massa(18.0F)
			.portas(4)
			.semRodas(6)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1111111, 0b1111111)
			.extras(new String[] {"caixas", "numero_a", "numero_b", "rede", "torre", "tropa_escotilha", "tropa_interior"}, new double[] {0.45, 0.35, 0.25, 0.3, 0.6, 0, 0}, 0, 4, 5)
			.perfil(new int[][] {{-56, -55, 14}, {-55, -54, 19}, {-54, -53, 22}, {-53, -50, 23}, {-50, -47, 27}, {-47, -44, 31}, {-44, -40, 34}, {-40, -32, 35}, {-32, -8, 34}, {-8, 2, 35}, {2, 20, 34}, {20, 30, 35}, {30, 56, 34}, {56, 57, 30}, {30, 44, 39, 0}, {10, 50, 36, 3}, {-41, 6, 43, 4}, {21, 31, 45, 5}})),
	HELICOPTERO(new Ficha(Categoria.MILITAR, 100, 34).abertura(0.0F).eixos(0, 0).massa(5.0F).portas(3).corre(26).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cauda", "cauda_partida", "numero_a", "numero_b", "rotor", "rotor_torto", "socorro_cruz", "socorro_guincho", "socorro_macas", "travas_capas", "travas_escora", "travas_rotor", "tropa_bancos"}, new double[] {0.8, 0.15, 0.3, 0.3, 0.7, 0.2, 0, 0, 0, 0, 0, 0, 0})
			.raio(141).caixas(new int[][] {{-17, 0, -60, 17, 40, 8}, {-15, 10, -72, 15, 40, -60}, {-13, 13, -88, 13, 30, -72}, {-9, 40, -44, 9, 50, 6}, {-5, 50, -21, 5, 59, -11}, {-7, 24, 8, 7, 38, 50, 0}, {-5, 28, 50, 5, 38, 96, 0}, {-5, 38, 80, 5, 60, 100, 0}, {-7, 24, 8, 7, 38, 41, 1}})),
	CACA(new Ficha(Categoria.MILITAR, 232, 152).abertura(0.0F).eixos(0, 0).massa(9.0F).portas(0).semRodas(0).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"canopi", "canopi_aberto", "numero_a", "numero_b", "tanque", "trem", "trem_calcos", "trem_macaco", "tubeira_aberta", "vedacao_do_canopi", "vedacoes", "via_escada"}, new double[] {0.6, 0.2, 0.35, 0.25, 0.25, 0.7, 0, 0, 0, 0, 0, 0})
			.raio(142).caixas(new int[][] {{-12, 21, -60, 12, 47, 110}, {-18, 26, -56, 18, 40, -10}, {-10, 26, -80, 10, 42, -60}, {-8, 28, -96, 8, 40, -80}, {-5, 29, -120, 5, 38, -96}, {-28, 27, -23, -12, 36, 40}, {-44, 27, -9, -28, 36, 40}, {-60, 27, 5, -44, 36, 40}, {-76, 27, 19, -60, 36, 40}, {-44, 30, 88, -12, 39, 108}, {12, 27, -23, 28, 36, 40}, {28, 27, -9, 44, 36, 40}, {44, 27, 5, 60, 36, 40}, {60, 27, 19, 76, 36, 40}, {12, 30, 88, 44, 39, 108}, {-5, 47, 74, 5, 86, 112}, {-6, 40, -80, 6, 49, -58, 0}, {-5, 0, -82, 5, 26, -73, 5}, {-20, 0, 2, -11, 30, 12, 5}, {11, 0, 2, 20, 30, 12, 5}})),
	// --- A ATUALIZAÇÃO DE VARIAÇÃO (17/10/2026, a frente 1V; o plano §9.2): o CAMINHÃO DE LIXO (o pedido do dono de 16/10/2026, item 2), MAQUINA
	// (fora da rua: a Mistura nunca o sorteia; quem o põe é o NaColeta), no fim do enum, depois do CACA: nenhum ordinal de antes anda. O modelo
	// em lab/veiculos/caminhao_de_lixo.py; a pintura, Pinturas.daColeta ---
	CAMINHAO_DE_LIXO(new Ficha(Categoria.MAQUINA, 136, 40)
			.abertura(1.3F)
			.eixos(-54, 34).massa(9.0F)
			.semRodas(5)
			.afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {12, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"basculador", "espelhos", "giroflex", "quebra_sol", "sacos"}, new double[] {0, 0, 0, 0, 0})
			.perfil(new int[][] {{-68, -40, 46}, {-40, 6, 47}, {6, 68, 52}, {-60, -57, 49, 2}})),
	// --- A DECORAÇÃO PARTE 3 (18/10/2026, a frente 1C; o plano-onda1 §2.2), MAQUINA (fora da rua: a Mistura nunca os sorteia), no fim do enum,
	// depois do CAMINHAO_DE_LIXO: nenhum ordinal de antes anda. A MOTO DA POLÍCIA (a trail dos batedores; a pose de duas rodas pela seção
	// medida: MotosDaPolicia), o PATINETE elétrico (NaCalcada.daParte3) e o CAMINHÃO FORA DE ESTRADA da mina (NaMineradora: o número da
	// frota nos acessórios frota_d* e frota_u*). Os modelos em lab/veiculos/moto_da_policia.py, patinete.py e caminhao_fora_de_estrada.py;
	// as fichas, do lab/tipos_java.py ---
	MOTO_DA_POLICIA(new Ficha(Categoria.MAQUINA, 34, 14)
			.abertura(0.0F)
			.eixos(-11, 11).massa(0.16F)
			.portas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"alforje_d", "alforje_e", "antena", "bauleto", "cavalete", "giroflex", "para_brisa", "sirene", "socorro_chama", "socorro_cruz"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0}, 6)
			.secao(new double[][] {{-7, 18}, {-6.2, 1.7}, {-5.5, 1.1}, {-1, 0}, {1, 0}, {5, 6}, {7, 18}, {7, 19}, {6, 21}, {-6, 21}, {-7, 19}})
			.perfil(new int[][] {{-17, 17, 21}, {15, 16, 27, 2}, {-8, -5, 24, 6}})),
	PATINETE(new Ficha(Categoria.MAQUINA, 20, 9)
			.abertura(0.0F)
			.eixos(-8, 8).massa(0.01F)
			.portas(0)
			.semRodas(1)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"bateria"}, new double[] {0})
			.secao(new double[][] {{-4.5, 18}, {-3.9, 1.3}, {-3.4, 0.4}, {-1, 0}, {1, 0}, {2, 1}, {4.5, 18}, {4.5, 19}, {1, 20}, {-1, 20}, {-4.5, 19}})
			.perfil(new int[][] {{-10, 10, 20}})),
	CAMINHAO_FORA_DE_ESTRADA(new Ficha(Categoria.MAQUINA, 140, 64)
			.abertura(0.0F)
			.eixos(-42, 30).massa(40.0F)
			.portas(0)
			.semRodas(10)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"carga", "frota_d0", "frota_d1", "frota_d2", "frota_d3", "frota_d4", "frota_d5", "frota_d6", "frota_d7", "frota_d8", "frota_d9", "frota_u0", "frota_u1", "frota_u2", "frota_u3", "frota_u4", "frota_u5", "frota_u6", "frota_u7", "frota_u8", "frota_u9", "pneu_calco", "tras_nos_cavaletes"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0})
			.perfil(new int[][] {{-70, -38, 62}, {-38, 66, 58}, {66, 70, 36}})),
	// --- A DECORAÇÃO PARTE 3, A ONDA 2, A FRENTE 2C (30/10/2026), MAQUINA (fora da rua: a Mistura nunca os sorteia), no fim do enum, depois
	// do CAMINHAO_FORA_DE_ESTRADA: nenhum ordinal de antes anda. A AMBULÂNCIA DE CAIXA (a UTI móvel de módulo quadrado), o GERADOR DE SOLO,
	// o REBOCADOR DE AVIÕES e a ESTEIRA DE PORÃO do pátio do aeroporto (a esteira sobe pela lança do Mecanismo, como a escada), e o HATCH e
	// o SEDÃ DO TETO CORTADO (o carro de treino dos bombeiros e o resgate interrompido). Os modelos em lab/veiculos/; as fichas, do
	// lab/tipos_java.py ---
	AMBULANCIA_DE_CAIXA(new Ficha(Categoria.MAQUINA, 100, 36)
			.abertura(0.0F)
			.eixos(-32, 33).massa(4.0F)
			.portas(3)
			.semRodas(4)
			.afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.extras(new String[] {"armario_1", "armario_2", "armario_3", "folhas_abertas", "folhas_fechadas", "giroflex", "maca", "porta_lateral_aberta", "porta_lateral_fechada"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0}, 5)
			.perfil(new int[][] {{-50, -49, 8}, {-49, -42, 17}, {-42, -22, 32}, {-22, 8, 46}, {8, 22, 47}, {22, 50, 46}, {-21, -17, 49, 5}})),
	GERADOR_DE_SOLO(new Ficha(Categoria.MAQUINA, 42, 29)
			.abertura(0.0F)
			.eixos(-12, 12).massa(1.6F)
			.portas(0)
			.semRodas(2)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.extras(new String[] {"cabo_cortado", "cabo_enrolado", "cabo_esticado", "portas_abertas", "portas_fechadas"}, new double[] {0, 0, 0, 0, 0})
			.perfil(new int[][] {{-20, 20, 22}})),
	REBOCADOR_DE_AVIOES(new Ficha(Categoria.MAQUINA, 108, 45)
			.abertura(0.0F)
			.eixos(-32, 32).massa(14.0F)
			.portas(0)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.extras(new String[] {"barra_frente", "barra_tras", "giroflex"}, new double[] {0, 0, 0}, 2)
			.perfil(new int[][] {{-54, -52, 10}, {-52, -50, 14}, {-50, -30, 34}, {-30, 46, 18}, {46, 50, 19}, {50, 52, 14}, {52, 54, 10}, {-54, -54, 9, 0}, {54, 54, 9, 1}, {-42, -38, 37, 2}})),
	ESTEIRA_DE_PORAO(new Ficha(Categoria.MAQUINA, 120, 32)
			.abertura(0.0F)
			.eixos(-44, 40).massa(3.5F)
			.portas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b11111, 0b11111)
			.extras(new String[] {"lona", "lona_rasgada", "malas_1", "malas_2", "malas_3"}, new double[] {0, 0, 0, 0, 0})
			.perfil(new int[][] {{-60, -58, 7}, {-58, -57, 10}, {-57, -34, 15}, {-34, -10, 10}, {-10, -6, 12}, {-6, 18, 10}, {18, 46, 33}, {46, 52, 10}, {52, 57, 12}, {57, 58, 10}, {58, 60, 7}, {-58, 58, 10, 0}, {-58, 58, 10, 1}, {-58, 58, 10, 2}, {-58, 58, 10, 3}, {-58, 58, 10, 4}})),
	HATCH_SEM_TETO(new Ficha(Categoria.MAQUINA, 58, 28)
			.abertura(0.0F)
			.eixos(-18, 17).massa(0.9F)
			.portas(4)
			.afunda(0)
			.formas(0b11011111, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-29, -9, 13}, {-9, 25, 22}, {25, 29, 13}})),
	SEDA_SEM_TETO(new Ficha(Categoria.MAQUINA, 68, 28)
			.abertura(1.2F)
			.eixos(-22, 22).massa(1.1F)
			.portas(4)
			.afunda(0)
			.formas(0b11011111, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-34, -11, 13}, {-11, 18, 22}, {18, 34, 14}})),
	// --- A DECORAÇÃO PARTE 3, A ONDA 3, A FRENTE 3C (31/10/2026), MAQUINA (fora da rua: a Mistura nunca os sorteia), no fim do enum, depois
	// do SEDA_SEM_TETO: nenhum ordinal de antes anda. A ESCAVADEIRA HIDRÁULICA e a PÁ CARREGADEIRA da mina (as juntas da base 9: Mecanismo.Base9;
	// NaMineradora3C), a CARROÇA DE CATADOR, o CARRO-FORTE (e a PORTA arrancada dele, a PECA) e a BICICLETA DEPENADA (a de peças: a presa,
	// a empenada, a de entrega). Os modelos em lab/veiculos/; as fichas, do lab/tipos_java.py ---
	ESCAVADEIRA_HIDRAULICA(new Ficha(Categoria.MAQUINA, 74, 56)
			.abertura(0.0F)
			.eixos(-24, 24).massa(36.0F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"frota_d0", "frota_d1", "frota_d2", "frota_d3", "frota_d4", "frota_d5", "frota_d6", "frota_d7", "frota_d8", "frota_d9", "frota_u0", "frota_u1", "frota_u2", "frota_u3", "frota_u4", "frota_u5", "frota_u6", "frota_u7", "frota_u8", "frota_u9", "lanca_partida"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0})
			.perfil(new int[][] {{-37, -22, 14}, {-22, 37, 48}, {-37, -22, 25, 20}})),
	PA_CARREGADEIRA(new Ficha(Categoria.MAQUINA, 100, 48)
			.abertura(0.0F)
			.eixos(-32, 26).massa(24.0F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"carga", "frota_d0", "frota_d1", "frota_d2", "frota_d3", "frota_d4", "frota_d5", "frota_d6", "frota_d7", "frota_d8", "frota_d9", "frota_u0", "frota_u1", "frota_u2", "frota_u3", "frota_u4", "frota_u5", "frota_u6", "frota_u7", "frota_u8", "frota_u9", "pneu_calco"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0})
			.perfil(new int[][] {{-50, -6, 28}, {-6, 18, 56}, {18, 50, 40}, {-50, -6, 28, 0}})),
	CARROCA_DE_CATADOR(new Ficha(Categoria.MAQUINA, 36, 25)
			.abertura(0.0F)
			.eixos(0, 8).massa(0.08F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"bag", "cadeira", "caixote", "garrafas", "latinhas", "papelao", "sucata"}, new double[] {0, 0, 0, 0, 0, 0, 0}, 1)
			.perfil(new int[][] {{-18, -4, 9}, {-4, 18, 16}, {-4, 18, 23, 0}, {-4, 18, 23, 1}, {-4, 18, 15, 3}, {-4, 18, 14, 4}, {-4, 18, 15, 5}, {-4, 18, 17, 6}})),
	CARRO_FORTE(new Ficha(Categoria.MAQUINA, 106, 42)
			.abertura(-1.9F, true)
			.eixos(-38, 32).massa(9.0F)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"espelhos", "furos", "lateral_rasgada", "malotes", "queimado"}, new double[] {0, 0, 0, 0, 0})
			.perfil(new int[][] {{-52, -24, 46}, {-24, 52, 52}})),
	PECA_PORTA_DO_CARRO_FORTE(new Ficha(Categoria.PECA, 34, 36)
			.abertura(0.0F)
			.eixos(-8, 8).massa(0.5F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-17, 17, 3}})),
	BICICLETA_DEPENADA(new Ficha(Categoria.MAQUINA, 28, 10)
			.abertura(0.0F)
			.eixos(-9, 9).massa(0.015F)
			.portas(0)
			.semRodas(1.5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"caixa", "caixa_aberta", "cesta", "corrente_caida", "garupa", "roda_empenada", "trava_cabo", "trava_u"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0})
			.secao(new double[][] {{-0.5, 0}, {0.5, 0}, {4.5, 2}, {5, 15}, {5, 16}, {-5, 16}, {-5, 15}, {-4.5, 5}})
			.perfil(new int[][] {{-14, 14, 16}, {5, 13, 20, 0}, {5, 13, 20, 1}})),
	// --- A FRENTE 4C DA DECORAÇÃO PARTE 3 (a onda 4, 05/11/2026; a RegraDa4C): os bombeiros (o AUTO_ESCADA, com a escada na base 9 e a
	// EXTENSÃO dos lances; o AUTO_RESGATE de persianas; a PICAPE_DE_COMANDO, o desenho da picape dupla), a CARRETA_DE_CONTEINER e o
	// CCI_DO_AEROPORTO, os militares (o CAMINHAO_TANQUE_MILITAR, o CAMINHAO_COM_SHELTER e a caixa apeada, PECA_SHELTER, o REBOQUE_MILITAR
	// de um eixo, a PECA_PA_DO_ROTOR), a PERFURATRIZ da mina (a torre na base 9) e a BICICLETA_INFANTIL. MAQUINA, MILITAR e PECA: fora
	// da Mistura (nunca na rua sorteada); no fim do enum, nenhum ordinal de antes anda. Os modelos em lab/veiculos/ ---
	AUTO_ESCADA(new Ficha(Categoria.MAQUINA, 168, 40)
			.abertura(0.0F)
			.eixos(-64, 47).massa(18.0F)
			.portas(3)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cesto", "giroflex", "sapatas_baixadas"}, new double[] {0, 0, 0}, 0, 1)
			.desenho(560)
			.perfil(new int[][] {{-84, -83, 10}, {-83, -71, 44}, {-71, -67, 46}, {-67, -48, 44}, {-48, 84, 36}, {-82, -78, 46, 1}})),
	AUTO_RESGATE(new Ficha(Categoria.MAQUINA, 145, 40)
			.abertura(0.0F)
			.eixos(-56, 44).massa(11.0F)
			.portas(3)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"espelhos", "giroflex", "holofote", "persianas_carga"}, new double[] {0, 0, 0, 0}, 1, 2)
			.perfil(new int[][] {{-72, -71, 11}, {-71, -70, 26}, {-70, -40, 46}, {-40, -38, 16}, {-38, 72, 46}, {72, 73, 21}, {-66, -62, 48, 1}, {26, 64, 51, 2}})),
	PICAPE_DE_COMANDO(new Ficha(Categoria.MAQUINA, 80, 30)
			.abertura(-1.5F)
			.eixos(-27, 27).massa(2.0F)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"caixa", "giroflex", "santo_antonio"}, new double[] {0, 0, 0.5}, 1)
			.perfil(new int[][] {{-40, -39, 6}, {-39, -20, 13}, {-20, 13, 25}, {13, 39, 18}, {39, 40, 7}, {-15, -11, 27, 1}, {15, 16, 25, 2}})),
	CARRETA_DE_CONTEINER(new Ficha(Categoria.MAQUINA, 54, 26)
			.abertura(0.0F)
			.eixos(-4, 18).massa(0.6F)
			.portas(0)
			.semRodas(2)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"conteiner", "conteiner_aberto", "pallet"}, new double[] {0, 0, 0})
			.perfil(new int[][] {{-30, -10, 5}, {-10, -8, 11}, {-8, 22, 8}, {22, 24, 11}, {-5, 19, 34, 0}, {-5, 19, 34, 1}, {-9, 22, 28, 2}})),
	CCI_DO_AEROPORTO(new Ficha(Categoria.MAQUINA, 178, 48)
			.abertura(0.0F)
			.eixos(-40, 46).massa(26.0F)
			.portas(3)
			.semRodas(6)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"canhao_baixo", "espelhos"}, new double[] {0, 0})
			.desenho(112)
			.perfil(new int[][] {{-89, -88, 6}, {-88, -87, 22}, {-87, -84, 48}, {-84, -52, 50}, {-52, -51, 14}, {-51, -50, 15}, {-50, -46, 50}, {-46, 0, 51}, {0, 6, 52}, {6, 40, 51}, {40, 46, 52}, {46, 82, 51}, {82, 88, 50}, {88, 89, 52}, {-89, -88, 10, 0}})),
	CAMINHAO_TANQUE_MILITAR(new Ficha(Categoria.MILITAR, 128, 40)
			.abertura(0.0F)
			.eixos(-50, 42).massa(12.0F)
			.portas(3)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"espelhos", "mangueira_puxada", "numero_a", "numero_b", "quebra_sol", "tampas", "tampas_abertas"}, new double[] {0.7, 0, 0.35, 0.3, 0.3, 0, 0})
			.desenho(140)
			.perfil(new int[][] {{-64, -63, 11}, {-63, -62, 26}, {-62, -36, 46}, {-36, -32, 16}, {-32, -28, 42}, {-28, -12, 43}, {-12, -4, 44}, {-4, 24, 43}, {24, 32, 44}, {32, 40, 43}, {40, 44, 42}, {44, 45, 16}, {45, 53, 40}, {53, 63, 29}, {63, 64, 14}, {-64, -62, 45, 4}, {-12, 32, 45, 5}, {-5, 33, 51, 6}})),
	CAMINHAO_COM_SHELTER(new Ficha(Categoria.MILITAR, 128, 40)
			.abertura(0.0F)
			.eixos(-50, 42).massa(11.0F)
			.portas(3)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"espelhos", "numero_b", "quebra_sol", "shelter", "shelter_cruz", "shelter_macas", "shelter_mastro", "shelter_porta", "shelter_porta_aberta", "shelter_porta_no_chao", "shelter_racks"}, new double[] {0.7, 0.3, 0.3, 0, 0, 0, 0, 0, 0, 0, 0}, 6)
			.perfil(new int[][] {{-64, -63, 11}, {-63, -62, 26}, {-62, -36, 46}, {-36, -34, 16}, {-34, -31, 21}, {-31, -29, 22}, {-29, 57, 21}, {57, 59, 22}, {59, 62, 21}, {62, 63, 16}, {63, 64, 14}, {-64, -62, 45, 2}, {-32, 60, 50, 3}, {7, 21, 43, 4}, {-30, 21, 42, 5}, {-30, 55, 73, 6}, {58, 60, 45, 7}, {-27, 41, 44, 10}})),
	PECA_SHELTER(new Ficha(Categoria.PECA, 97, 45)
			.abertura(0.0F)
			.eixos(0, 0).massa(3.0F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cruz", "mastro"}, new double[] {0, 0}, 1)
			.perfil(new int[][] {{-48, -47, 1}, {-47, -46, 27}, {-46, -42, 38}, {-42, 42, 37}, {42, 46, 38}, {46, 47, 27}, {47, 49, 1}, {-44, 41, 61, 1}})),
	REBOQUE_MILITAR(new Ficha(Categoria.MILITAR, 67, 41)
			.abertura(0.0F)
			.eixos(6, 6).massa(1.2F)
			.portas(0)
			.semRodas(4)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"carga", "carga_lona", "cozinha", "gerador", "seta_d", "seta_e", "tanque", "torre_de_luz", "torre_de_luz_de_pe"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0}, 0, 1, 2, 3, 4, 5, 6, 7)
			.desenho(120)
			.perfil(new int[][] {{-44, -16, 11}, {-16, 22, 14}, {22, 23, 12}, {-16, 22, 24, 0}, {-17, 23, 32, 1}, {-14, 21, 46, 2}, {-12, 19, 40, 3}, {-14, -2, 55, 4}, {-14, -2, 55, 5}, {-15, 23, 37, 6}, {-14, 23, 33, 7}, {-14, 6, 32, 8}})),
	PECA_PA_DO_ROTOR(new Ficha(Categoria.PECA, 112, 25)
			.abertura(0.0F)
			.eixos(0, 0).massa(0.2F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cavaletes", "inteira", "partida", "torta"}, new double[] {0, 0, 0, 0})
			.perfil(new int[][] {{-56, -50, 3}, {-50, 56, 1}, {-49, 56, 13, 0}, {-50, 56, 2, 1}, {-50, 52, 2, 2}, {-50, 56, 2, 3}})),
	PERFURATRIZ(new Ficha(Categoria.MAQUINA, 120, 43)
			.abertura(0.0F)
			.eixos(-40, 40).massa(22.0F)
			.portas(1)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"hastes", "hastes_no_chao", "malha", "numero"}, new double[] {0, 0, 0, 0})
			.desenho(210)
			.perfil(new int[][] {{-60, -58, 12}, {-58, -50, 18}, {-50, -40, 30}, {-40, -14, 48}, {-14, 8, 30}, {8, 10, 42}, {10, 20, 43}, {20, 28, 48}, {28, 44, 43}, {44, 47, 56}, {47, 52, 43}, {52, 56, 49}, {56, 58, 42}, {58, 60, 18}})),
	BICICLETA_INFANTIL(new Ficha(Categoria.MAQUINA, 19, 11)
			.abertura(0.0F)
			.eixos(-6, 6).massa(0.008F)
			.portas(0)
			.semRodas(1)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"cestinha", "rodinha_d", "rodinha_e"}, new double[] {0, 0, 0})
			.secao(new double[][] {{-5.5, 10.5}, {-5, 1.5}, {-4, 0}, {4, 0}, {5, 1.5}, {5.5, 10.5}, {5.5, 14}, {-5.5, 14}})
			.perfil(new int[][] {{-10, -7, 7}, {-7, -6, 8}, {-6, -5, 10}, {-5, -4, 13}, {-4, -2, 14}, {-2, -1, 3}, {-1, 0, 5}, {0, 1, 11}, {1, 3, 14}, {3, 5, 12}, {5, 7, 10}, {7, 9, 8}, {9, 10, 7}})),
	// --- A 2ª PARTE DA FRENTE 4C (a decoração parte 3, a onda 4, 10/11/2026; a RegraDa4C2; Pecas4C2): a PORTA ARRANCADA DO XADREZ do camburão
	// (a peça solta atrás dele) e a PILHA DE PATINETES (2 a 4 de aluguel deitados, um corpo só; o 3º e o 4º nos acessórios). PECA: fora da
	// Mistura; no fim do enum, nenhum ordinal de antes anda. Os modelos em lab/veiculos/peca_porta_do_xadrez.py e peca_pilha_de_patinetes.py ---
	PECA_PORTA_DO_XADREZ(new Ficha(Categoria.PECA, 8, 28)
			.abertura(0.0F)
			.eixos(-2, 2).massa(0.15F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.perfil(new int[][] {{-4, 4, 2}})),
	PECA_PILHA_DE_PATINETES(new Ficha(Categoria.PECA, 24, 21)
			.abertura(0.0F)
			.eixos(-8, 8).massa(0.04F)
			.portas(0)
			.semRodas(0)
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"patinete_3", "patinete_4"}, new double[] {0, 0}, 1)
			.perfil(new int[][] {{-12, 12, 8}, {-7, 13, 12, 0}, {-10, 10, 16, 1}})),
	// --- A 2ª PARTE DA FRENTE 4C, o ÔNIBUS ARTICULADO (12/11/2026; a lista, RU 19; Articulados): DOIS TIPOS LIGADOS como os vagões, a CAIXA DA
	// FRENTE (com o motorista) e a CAIXA DE TRÁS (com a SANFONA no grupo "casa" da base 9, girada de -giro/2 em volta do pivô), cada uma com a
	// colisão dela no rumo dela. MAQUINA: fora da Mistura e do ALCANCE_DA_RUA (as duas cabem no da rua); no fim do enum, nenhum ordinal de antes
	// anda. Os modelos em lab/veiculos/onibus_articulado.py, onibus_articulado_tras.py e _articulado.py (as medidas e a junta) ---
	ONIBUS_ARTICULADO(new Ficha(Categoria.MAQUINA, 150, 40)
			.abertura(0.0F)
			.eixos(-37, 55).massa(9.0F)
			.portas(3)
			.portasADireita()
			.portasDobraveis()
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"ar", "espelho_d", "espelho_e"}, new double[] {0, 0, 0}, 0)
			.perfil(new int[][] {{-75, -74, 10}, {-74, 75, 46}, {-30, 14, 50, 0}})),
	ONIBUS_ARTICULADO_TRAS(new Ficha(Categoria.MAQUINA, 143, 40)
			.abertura(1.3F)
			.eixos(-69, 13).massa(7.0F)
			.portasADireita()
			.portasDobraveis()
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			// a frente F6 da rota nova (28/11/2026): o acessório da SANFONA RASGADA (os restos dela no extra_sanfona_rasgada__b9, filho da casa;
			// o Articulados liga junto o bit 0 das peças que faltam, que esconde a inteira); o "ar" segue o bit 0
			.extras(new String[] {"ar", "sanfona_rasgada"}, new double[] {0, 0}, 0)
			.perfil(new int[][] {{-78, -65, 45}, {-65, 64, 46}, {64, 65, 45}, {-40, 4, 50, 0}})),
	// --- A 2ª PARTE DA FRENTE 4C, a seção H (13/11/2026; a lista, a via_do_metro, RU 27; AutoDeLinhaDoMetro): o AUTO DE LINHA DO METRÔ, o veículo de
	// manutenção parado no túnel onde a 4R o marca (a cabine amarela pequena, a plataforma de carga, os dois rodeiros na bitola: o rodeiro é o
	// pivô, Trens.eixosDoTruque). MAQUINA de trilho (o chão do modelo é o topo do trilho); no fim do enum, nenhum ordinal de antes anda. O modelo em
	// lab/veiculos/auto_de_linha_do_metro.py; os acessórios na chance 0 (quem liga é o lugar); os cones na via só de desenho (o "semPerfil") ---
	AUTO_DE_LINHA_DO_METRO(new Ficha(Categoria.MAQUINA, 96, 34)
			.abertura(0.0F)
			.eixos(-30, 30).massa(6.0F)
			.portas(3)
			.trilho(96, 30, 5)
			.semRodas(5)
			.afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.extras(new String[] {"caixas", "carga_bobina", "carga_dormentes", "carga_trilhos", "cone_frente", "cone_frente_caido", "cone_tras", "giroflex",
				"guindaste"}, new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0}, 7)
			.perfil(new int[][] {{-48, -47, 11}, {-47, -19, 38}, {-19, 45, 16}, {45, 46, 15}, {46, 48, 11}, {37, 44, 19, 0}, {4, 20, 29, 1}, {-4, 36, 20, 2},
				{-5, 37, 17, 3}, {-36, -30, 42, 7}, {-18, 32, 33, 8}})),
	// --- A FRENTE F6 DA ROTA NOVA (28/11/2026; o pedido do dono, 3.22: "ônibus de 3 partes"; Articulados.Corrente): a CAIXA DO MEIO do ônibus
	// de 3 partes, a frente da caixa de trás (o anel, a SANFONA na casa da base 9, o pivô da frente em -69) e a traseira da da frente (o eixo de
	// rodas duplas 20 px antes da ponta, o anel de trás, o pivô de trás em +69). MAQUINA: fora da Mistura e do ALCANCE_DA_RUA, como as outras
	// duas (a regra 13 do plano da rota nova; o AlcanceDoEnumTest); no fim do enum, nenhum ordinal de antes anda. No mundo, só na megalópole
	// (a 8.18b); até lá, só na vitrine. O modelo em lab/veiculos/onibus_articulado_meio.py ---
	ONIBUS_ARTICULADO_MEIO(new Ficha(Categoria.MAQUINA, 143, 40)
			.abertura(0.0F)
			.eixos(-69, 45).massa(7.5F)
			.portas(3)
			.portasADireita()
			.portasDobraveis()
			.afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"ar", "sanfona_rasgada"}, new double[] {0, 0}, 0)
			.perfil(new int[][] {{-78, -65, 45}, {-65, 65, 46}, {-40, 4, 50, 0}})),
	;

	/**
	 * O que o veículo é: decide a pintura, a pose de quem virou e onde aparece (Mistura). Os do M4A1b, no fim: TREM (a
	 * locomotiva e os vagões), CARGA (o contêiner: veículo só em cima da plataforma e na garra do reach stacker; a pilha do
	 * pátio é de blocos), MAQUINA (a empilhadeira, o reach stacker, o auto de linha) e PECA (o truque solto).
	 */
	public enum Categoria {
		CARRO, SERVICO, ONIBUS, CAMINHAO, MOTO, BICICLETA, TREM, CARGA, MAQUINA, PECA,
		/** Uma seção de avião (M4A2a): a colisão nas caixas explícitas, sem o assento, montada com as outras (Montagem). */
		AVIAO,
		/**
		 * Um veículo militar (M4A4, 15/10/2026: o jipe, o caminhão de tropa, o blindado, o helicóptero, o caça): fora da rua (a
		 * Mistura nunca o sorteia: daRua é por ordinal), só onde a base, o bloqueio e a queda militares o põem (Militares).
		 */
		MILITAR;

		public boolean duasRodas() {
			return this == MOTO || this == BICICLETA;
		}

		/** Aparece nas ruas, nas rodovias e nos lotes (a Mistura)? Os do M4A1b não: vêm do trilho e do pátio. */
		public boolean daRua() {
			return this.ordinal() <= BICICLETA.ordinal();
		}
	}

	/**
	 * A meia bitola (px: o eixo de cada trilho, do eixo da via), a constante ÚNICA da bitola, das Ruínas (o dono, 07/10/2026:
	 * "Deixe o trilho com 3 blocos de largura"): as rodas dos truques ficam nela (lab/veiculos/_trem.py lê a mesma; o
	 * TrensTest confere nos modelos).
	 */
	public static final double MEIA_BITOLA = GeometriaDoTrilho.MEIA_BITOLA;

	/**
	 * Até onde (blocos) um pedaço do veículo fica do bloco do meio: a meia diagonal do maior do enum, para cima, mais 1. O
	 * ônibus (11 x 2,5 blocos) dava 7; a locomotiva (19 x 2,9) dá 11 (M4A1b; a crítica do M4A1, 2.8: o alcance sai do enum).
	 * A busca do bloco do meio (ParteDoCarro.acharMestre) usa esse alcance: ela acha o veículo de qualquer tipo.
	 */
	public static final int ALCANCE = alcanceDoEnum(false);
	/**
	 * O mesmo, só dos tipos da rua (Categoria.daRua: o ônibus, 7): a margem dos carros perto de um chunk (Frota.perto) e dos
	 * prédios com o veículo na frente (Estacionar), que só põem veículos da rua. ⛑ 07/10/2026 (a revisão do M4A1b): com o
	 * ALCANCE da locomotiva, a janela da Frota ia de 30 x 30 para 38 x 38 blocos, e cada veículo a mais custava a Pegada dele
	 * sem pôr bloco nenhum no chunk. Os trens vêm por outra lista (a rodada do lugar).
	 */
	public static final int ALCANCE_DA_RUA = alcanceDoEnum(true);
	/** O que abre: a porta da esquerda, a da direita e a tampa (o porta-malas, o banco da moto). */
	public static final int PORTA_ESQUERDA = 1;
	public static final int PORTA_DIREITA = 2;
	public static final int TAMPA = 4;

	public final Categoria categoria;
	public final int comprimento;
	public final int largura;
	/**
	 * Quanto o porta-malas gira para abrir (radianos, em volta da dobradiça, no modelo): a tampa de trás do hatch e
	 * a porta da van sobem (presas no alto), a tampa do sedã levanta (presa na frente dela), a da caçamba desce
	 * (presa embaixo); a porta de trás da ambulância e a do baú abrem de lado (tampaDeLado).
	 */
	public final float abertura;
	public final boolean tampaDeLado;
	/** As duas portas ficam do lado direito (o ônibus: a da frente e a do meio). */
	public final boolean portasADireita;
	/**
	 * As portas abrem PARA DENTRO, em duas folhas (o ônibus; o dono, 07/10/2026: "um ônibus normalmente abre para dentro,
	 * em duas partes"): o grupo da porta não gira, as folhas "<porta>_f0" e "<porta>_f1" dobram (giroDaFolha).
	 */
	public final boolean portasDobraveis;
	/**
	 * A FRENTE RETA (o ônibus, os caminhões, o bombeiro; o dono, 07/10/2026: "seria interessante acrescentar detalhes como
	 * o para-choque caído, o vidro estourado ou o motor/radiador expostos"): a frente batida não recua (na frente chata a
	 * linha da batida quase não aparece); o para-choque pende, cai ou dobra, os faróis e o para-brisa quebram, a grade sai
	 * (lab/amassados.py, frente_reta). O recuo dela é 0 (recuo); o que ela solta passa da ponta (avanco).
	 */
	public final boolean frenteReta;
	/** O avanço da frente reta batida, por forma da frente: {o quanto passa da ponta, o alto} (pixels), ou null. */
	private final int[][] avancoDaFrente;
	/** O que abre: PORTA_ESQUERDA, PORTA_DIREITA e TAMPA somados. */
	public final int portas;
	/** Os eixos (pixels do meio do veículo, a frente em -z). */
	public final int eixoFrente;
	public final int eixoTras;
	/** O peso relativo (o hatch é 1): na batida da fila, o mais leve amassa mais (Amassado.engavetamento). */
	public final float massa;
	/** Quanto o teto afundado desce (pixels; o que lab/amassados.py faz no modelo). */
	public final int afundaTeto;
	/** Quanto o veículo sem as rodas desce (pixels): o carro até a lataria, o caminhão até o cubo do eixo. */
	public final double semRodas;
	/** Os acessórios (os grupos extra_* do modelo), em ordem alfabética: o i-ésimo é o bit i do Carro.extras. */
	private final String[] extras;
	private final double[] chances;
	/** Os acessórios do teto (o giroflex, o ar): o veículo de teto para baixo não os tem (arrancados). */
	public final int extrasDoTeto;
	/** As formas que o modelo tem em cada zona (o bit f: a forma f; Amassado). */
	private final int[] formas;
	/**
	 * Os de trilho (M4A1b; 0 nos outros): o PASSO (px, de engate a engate: dois vagões engatados ficam a um passo, meio de
	 * cada um, de meio a meio), o TRUQUE (px, a meia distância entre os pivôs dos dois truques, ou entre os dois rodeiros do
	 * auto de linha) e o raio da roda (px). O chão do modelo deles é o topo do trilho.
	 */
	public final int passo;
	public final int truque;
	public final int raioDaRoda;
	/** A porta que corre (px que ela anda para trás, aberta: o vagão fechado), ou 0 (a porta gira na dobradiça). */
	public final int corre;
	private final int[][] perfil;
	/** A seção da moto e da bicicleta (pixels, x para a direita e y para cima), ou null (a dos outros é o retângulo). */
	private final double[][] secao;
	/**
	 * As CAIXAS da colisão da seção de avião (M4A2a; null nos outros): {x0, y0, z0, x1, y1, z1} em px, no espaço da seção (a
	 * origem no meio dela), ou com o bit do acessório no fim (a caixa só vale com ele). Tiradas do modelo pelo lab/tipos_java.py;
	 * toda medida tem pelo menos 9 px (0,5625 m: a crítica, 5), e o NÚCLEO de 16 px em volta da origem dá a célula da coluna do
	 * meio em qualquer pose.
	 */
	private final int[][] caixasExplicitas;
	/** O canto mais longe da origem (px, 3D; a seção de avião: no máximo 160, a regra dos 10 m), ou 0. */
	public final int raio;
	/**
	 * A EXCEÇÃO DO RAIO (a base 9, a frente 3C, 31/10/2026: a escada erguida do auto-escada da 4C): até onde (px, da origem) vai a parte SÓ DE
	 * DESENHO (a lança, a escada: foraDaCaixa no lab), quando passa dos 10 m; 0 no resto. Não entra na colisão nem no ALCANCE (a busca do bloco
	 * do meio); o CarroRenderer desenha o veículo de mais longe.
	 */
	public final int desenho;
	/** A escala do desenho (2: o modelo em meia escala, desenhado x2; 1 nos outros). */
	public final int escala;

	TipoDeCarro(Ficha f) {
		this.categoria = f.categoria;
		this.comprimento = f.comprimento;
		this.largura = f.largura;
		this.abertura = f.abertura;
		this.tampaDeLado = f.tampaDeLado;
		this.portasADireita = f.portasADireita;
		this.portasDobraveis = f.portasDobraveis;
		this.frenteReta = f.avancoDaFrente != null;
		this.avancoDaFrente = f.avancoDaFrente;
		this.portas = f.portas;
		this.eixoFrente = f.eixoFrente;
		this.eixoTras = f.eixoTras;
		this.massa = f.massa;
		this.afundaTeto = f.afundaTeto;
		this.semRodas = f.semRodas;
		this.extras = f.extras;
		this.chances = f.chances;
		this.extrasDoTeto = f.extrasDoTeto;
		this.formas = f.formas;
		this.perfil = f.perfil;
		this.secao = f.secao;
		this.passo = f.passo;
		this.truque = f.truque;
		this.raioDaRoda = f.raioDaRoda;
		this.corre = f.corre;
		this.caixasExplicitas = f.caixas;
		this.raio = f.raio;
		this.desenho = f.desenho;
		this.escala = f.escala;
	}

	/** Anda no trilho (a locomotiva, os vagões, o auto de linha): o chão do modelo é o topo do trilho. */
	public boolean deTrilho() {
		return this.passo > 0;
	}

	/**
	 * O ALCANCE: a meia diagonal do maior tipo (blocos; só os da rua, se 'daRua'), para cima, mais 1. A seção de avião (M4A2a)
	 * conta pelo RAIO (o canto mais longe da origem, em 3D: a regra dos 10 m).
	 */
	private static int alcanceDoEnum(boolean daRua) {
		double maior = 0;
		for (TipoDeCarro t : values()) {
			if (!daRua || t.categoria.daRua()) {
				maior = Math.max(maior, Math.hypot(t.comprimento / 2.0, t.largura / 2.0) / 16.0);
				maior = Math.max(maior, t.raio / 16.0);
			}
		}
		return (int) Math.ceil(maior) + 1;
	}

	/** Uma seção de avião (M4A2a)? */
	public boolean aviao() {
		return this.categoria == Categoria.AVIAO;
	}

	/** Um veículo militar (M4A4)? */
	public boolean militar() {
		return this.categoria == Categoria.MILITAR;
	}

	/**
	 * A colisão nas CAIXAS explícitas (a seção de avião, M4A2a; o helicóptero e o caça, M4A4) e não no perfil? O militar de caixas tem
	 * a origem no chão e assenta pela Postura (o aviao() continua só a seção).
	 */
	public boolean deCaixas() {
		return this.caixasExplicitas != null;
	}

	/** O nome do arquivo (hatch, seda, onibus...). */
	public String nome() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	// ------------------------------------------------------------------------------------ os acessórios

	public int quantosExtras() {
		return this.extras.length;
	}

	/** O nome do i-ésimo acessório (o grupo "extra_<nome>" do modelo). */
	public String extra(int i) {
		return this.extras[i];
	}

	/** A chance de o veículo ter o i-ésimo acessório. */
	public double chance(int i) {
		return this.chances[i];
	}

	/**
	 * A VARIANTE da pintura 2 (M4A2a: os aviões têm <tipo>_pintura2_<k>.png, as faixas do casco, os padrões da deriva, a nacele):
	 * o k nos bits 24 a 27 dos acessórios (o 0: sem a passada da pintura 2). A conta mora aqui (o CarroRenderer e a Montagem leem).
	 */
	public static final int BIT_DA_PINTURA2 = 24;

	public static int variantePintura2(int extras) {
		return (extras >>> BIT_DA_PINTURA2) & 0xF;
	}

	public static int comVariantePintura2(int extras, int k) {
		return (extras & ~(0xF << BIT_DA_PINTURA2)) | ((k & 0xF) << BIT_DA_PINTURA2);
	}

	/** O bit do acessório pelo nome (0 se o tipo não tem). */
	public int bit(String nome) {
		for (int i = 0; i < this.extras.length; i++) {
			if (this.extras[i].equals(nome)) {
				return 1 << i;
			}
		}
		return 0;
	}

	/**
	 * OS ACESSÓRIOS DA ATUALIZAÇÃO DE VARIAÇÃO (17/10/2026, a frente 1V; o plano §9.2): a carga presa no teto (o bagageiro, as malas, a lona, a
	 * bicicleta), na caçamba (a moto de pé ou tombada e as cintas) e o baú de entrega. A chance deles na ficha é 0 e quem os liga é o decorador
	 * (Variacoes); o nome vem depois dos de antes de cada tipo (o bit é a ordem alfabética: os de antes não andam).
	 */
	public static final java.util.Set<String> ACESSORIOS_DA_VARIACAO = java.util.Set.of("teto_bagageiro", "teto_bicicleta", "teto_bicicleta_b",
			"teto_lona", "teto_malas_a", "teto_malas_b", "cacamba_cintas", "cacamba_moto", "cacamba_moto_tombada", "entrega");

	/**
	 * O i-ésimo acessório é da atualização de variação? O sorteio da pintura (Pinturas.de) não tira o dado dele (a crítica do plano, ponto 3:
	 * o NaIndustria.deServico reusa o sorteio depois do Pinturas.de, e um dado a mais mudaria os carros dos distritos de hoje).
	 */
	public boolean daVariacao(int i) {
		return ACESSORIOS_DA_VARIACAO.contains(this.extras[i]);
	}

	/**
	 * OS ACESSÓRIOS DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026): o xadrez do camburão na picape dupla (a pintura de camburão liga:
	 * Pinturas.camburao) e o caça em manutenção (os calços, os macacos, a tubeira aberta, as vedações, a escada: o lugar liga, NaBase2C). A
	 * chance deles na ficha é 0; o nome vem depois dos de antes de cada tipo (o bit é a ordem alfabética: os de antes não andam) e o sorteio da
	 * pintura não tira o dado deles (Pinturas.de e Pinturas.militar: um dado a mais andaria a sequência dos veículos de hoje).
	 */
	public static final java.util.Set<String> ACESSORIOS_DA_2C = java.util.Set.of("xadrez", "xadrez_farol", "xadrez_frestas", "xadrez_giroflex",
			"xadrez_porta", "xadrez_porta_aberta", "trem_calcos", "trem_macaco", "tubeira_aberta", "vedacao_do_canopi", "vedacoes", "via_escada");

	/**
	 * OS ACESSÓRIOS DA FRENTE 3C nos tipos de antes (a decoração parte 3, a onda 3, 31/10/2026): o luminoso e a faixa xadrez do TÁXI no hatch e no
	 * sedã (Taxis), o colete e o número do MOTOTÁXI na moto (Taxis) e o VAGÃO DO METRÔ POR DENTRO (VagoesDoMetro3C). A chance deles na ficha é
	 * 0, o nome vem depois dos de antes de cada tipo (o bit é a ordem alfabética: os de antes não andam) e o sorteio da pintura não tira o dado
	 * deles (Pinturas.de).
	 */
	public static final java.util.Set<String> ACESSORIOS_DA_3C;

	static {
		java.util.Set<String> s = new java.util.HashSet<>(java.util.List.of("xadrez_luminoso", "xadrez_portas", "mototaxi", "vagao_alcas",
				"vagao_anuncios", "vagao_lixo", "vagao_mapa"));
		for (int d = 0; d < 10; d++) {
			s.add("mototaxi_n" + d);
		}
		ACESSORIOS_DA_3C = java.util.Set.copyOf(s);
	}

	/**
	 * OS ACESSÓRIOS DA FRENTE 4C nos tipos de antes (a decoração parte 3, a onda 4, 05/11/2026): os da VIATURA (a antena, o farol de busca, o
	 * giroflex torto ou pendurado, o microfone, o colete: Viaturas4C), a CARGA das persianas do caminhão de bombeiro (Bombeiros4C), o PIPA e o
	 * AUTO-TANQUE no caminhão-tanque (NaMineradora4C, Bombeiros4C) e os militares CARREGADOS, AMARRADOS e de RESGATE (o helicóptero, o jipe, o
	 * caminhão, o blindado: NaBase4C). A chance deles na ficha é 0, o nome vem depois dos de antes de cada tipo (o bit é a ordem alfabética: os
	 * de antes não andam) e o sorteio da pintura não tira o dado deles (Pinturas.de e Pinturas.militar). Só os nomes dos tipos de antes: os dos
	 * tipos novos da 4C sorteiam como sempre (não há veículo de antes deles para andar).
	 */
	public static final java.util.Set<String> ACESSORIOS_DA_4C = java.util.Set.of("viatura_antena", "viatura_antena_partida", "viatura_antena_torta",
			"viatura_colete_capo", "viatura_colete_teto", "viatura_farol_frente", "viatura_farol_lado", "viatura_giroflex_pendurado",
			"viatura_giroflex_torto", "viatura_microfone", "persianas_carga", "rega_barra", "rega_barra_caida", "rega_barra_torta", "rega_canhao",
			"rega_canhao_lado", "rega_mangueira", "rega_pivo", "rega_po", "socorro_carretel", "socorro_chama_d", "socorro_chama_e",
			"socorro_faixa_amarela", "socorro_faixa_branca", "socorro_giroflex", "socorro_cruz", "socorro_guincho", "socorro_macas", "travas_capas",
			"travas_escora", "travas_rotor", "tropa_bancos", "sapa_ferramentas", "transmissao_antena", "tropa_carga_caida", "tropa_lona_enrolada",
			"tropa_mochilas", "tropa_escotilha", "tropa_interior");

	/**
	 * Os acessórios da 2ª parte da 4C (10/11/2026; a chance 0, quem liga é o lugar: Veiculos4C2): a chama da moto de resgate; e o armário de dentro
	 * aberto da van do socorro do hospital (Pecas4C2: o bit 2 da AMBULANCIA, depois do "ar" e do "giroflex"); desde 12/11/2026, os cavaletes do fora
	 * de estrada na oficina da mina (OficinaDaMina4C2: o bit 22, depois do "pneu_calco").
	 */
	public static final java.util.Set<String> ACESSORIOS_DA_4C2 = java.util.Set.of("socorro_chama", "cacamba_rolo", "rede_de_dormir",
			"van_armario_aberto", "tras_nos_cavaletes");

	/** O i-ésimo acessório fica fora do sorteio da pintura (o da atualização de variação e o das frentes 2C, 3C e 4C: a chance 0, o lugar liga)? */
	public boolean semSorteio(int i) {
		return ACESSORIOS_DA_VARIACAO.contains(this.extras[i]) || ACESSORIOS_DA_2C.contains(this.extras[i]) || ACESSORIOS_DA_3C.contains(this.extras[i])
				|| ACESSORIOS_DA_4C.contains(this.extras[i]) || ACESSORIOS_DA_4C2.contains(this.extras[i]);
	}

	// ------------------------------------------------------------------------------------- as portas

	/** O quanto a folha da porta dobrável gira aberta (radianos; perto de 90 graus, a folha fica de lado na beira do vão). */
	public static final float FOLHA_ABERTA = 1.45F;

	/**
	 * O giro (yRot, radianos, no modelo) da folha aberta da porta dobrável: a folha 0 é a presa na beira da frente do vão
	 * (a ponta para trás, +z), a 1 a presa na de trás. O SINAL MORA AQUI (lição a-convencao-do-sinal-mora-num-lugar-so):
	 * no modelo, com o X invertido, o ponto a dz da dobradiça vai para x = -dz·sen(yRot) no gerador (lição
	 * o-modelo-invertido-inverte-a-rotacao); as portas dobráveis ficam do lado direito (+X), então a folha 0 (dz > 0) gira
	 * + e a 1 (dz < 0) gira -: as duas pontas vão para -X, para dentro do ônibus. O CarrosTest confere pelo .bbmodel.
	 */
	public static float giroDaFolha(int folha) {
		return folha == 0 ? FOLHA_ABERTA : -FOLHA_ABERTA;
	}

	/**
	 * O lado em que fica a porta (0 a do grupo porta_esquerda, 1 a da porta_direita): a do lado amassado emperra
	 * (Amassado.coerente). No ônibus (portasADireita), as duas ficam à direita.
	 */
	public Amassado.Zona ladoDaPorta(int porta) {
		return porta == 0 && !this.portasADireita ? Amassado.Zona.LADO_E : Amassado.Zona.LADO_D;
	}

	// --------------------------------------------------------------------------------- os amassados

	/** O recuo da ponta batida (pixels) no canto (0 o esquerdo, 1 o meio, 2 o direito): o do Amassado, ou 0 na frente reta. */
	public int recuo(Amassado.Zona z, int f, int canto) {
		return this.frenteReta && z == Amassado.Zona.FRENTE ? 0 : Amassado.recuo(z, f, canto);
	}

	/** O menor recuo da ponta (o canto que mais avança: o que encosta no outro carro). */
	public int recuoMinimo(Amassado.Zona z, int f) {
		return Math.min(this.recuo(z, f, 0), Math.min(this.recuo(z, f, 1), this.recuo(z, f, 2)));
	}

	/**
	 * O quanto o que a frente reta batida soltou (o para-choque pendurado ou no chão, a grade pendurada, a aba da chapa)
	 * passa da ponta da frente, na forma f da frente (pixels; 0 nos outros tipos e na forma sem nada solto). Vem do
	 * modelo (lab/amassados.py, avanco_da_frente); o CarrosTest confere pelo .bbmodel. ⛑ 07/10/2026 (a revisão) — o
	 * para-choque no chão passava até 21 px da frente do ônibus e a caixa da colisão não o via: a Pegada, a fila
	 * (Frota.encostar) e o mobiliário o atravessavam. Agora ele entra na caixa (caixas).
	 */
	public int avanco(int f) {
		return this.avancoDaFrente == null || f < 0 || f >= this.avancoDaFrente.length ? 0 : this.avancoDaFrente[f][0];
	}

	/** O alto (pixels, do fundo do modelo) do que a frente reta batida soltou para fora da ponta (avanco). */
	public int altoDoAvanco(int f) {
		return this.avanco(f) == 0 ? 0 : this.avancoDaFrente[f][1];
	}

	/** O modelo tem a forma f na zona? */
	public boolean temForma(Amassado.Zona z, int f) {
		return (this.formas[z.ordinal()] >> f & 1) != 0;
	}

	/**
	 * O quanto a tampa abre com estes amassados (o giro do porta_malas no CarroRenderer, com a porta aberta 2): a abertura do tipo, ou 0
	 * com a tampa emperrada. ⛑ 22/11/2026 (a frente B5 dos ajustes da Alpha; PROPOSTA do agente): a dobradiça da tampa do HATCH fica no alto
	 * do teto; no teto pesado (o afundado e o torto) a moldura e o vidro da tampa descem com ele, e aberta ela ficaria de 1 a 3 px solta da
	 * dobradiça (o TampaPresaNaDobradicaTest). O teto pesado a emperra fechada, como a traseira pesada fecha o porta-malas
	 * (Amassado.coerente). Só o desenho: a ficha guarda a porta aberta 2 (o sinal do "já vasculhado") e nada do mundo muda. O hatch de
	 * rodas com o teto pesado é raro (a garagem desabada, o de baixo da pilha do lixão); o capotado e o deitado já não abrem a tampa.
	 */
	public float aberturaDaTampa(int amassado) {
		return this == HATCH && Amassado.pesado(amassado, Amassado.Zona.TETO) ? 0 : this.abertura;
	}

	/**
	 * Os amassados que o modelo tem: a forma que falta vira a leve (se o modelo tem a leve) ou a normal (o ônibus
	 * não amassa a traseira; a moto não amassa).
	 */
	public int filtrar(int amassado) {
		int a = amassado & Amassado.ENCOSTADO;
		for (Amassado.Zona z : Amassado.Zona.values()) {
			int f = Amassado.forma(amassado, z);
			if (!this.temForma(z, f)) {
				f = f != 0 && this.temForma(z, Amassado.LEVE) ? Amassado.LEVE : 0;
			}
			a = Amassado.com(a, z, f);
		}
		return a;
	}

	// ------------------------------------------------------------------------------- o volume e a pose

	/** O trecho do perfil vale com esses acessórios? (o da base sempre) */
	private static boolean vale(int[] trecho, int extras) {
		return trecho.length < 4 || (extras >> trecho[3] & 1) != 0;
	}

	/** A altura do veículo (pixels) no ponto 'z' do comprimento (pixels, a frente em -z), com os acessórios; 0 fora dele. */
	public int altura(double z, int extras) {
		if (this.caixasExplicitas != null) {
			// a seção de avião: o topo da caixa mais alta que vale em z (px, do meio da seção)
			int alto = Integer.MIN_VALUE;
			for (int[] k : this.caixasExplicitas) {
				if (valeACaixa(k, extras) && z >= k[2] && z <= k[5]) {
					alto = Math.max(alto, k[4]);
				}
			}
			return alto == Integer.MIN_VALUE ? 0 : alto;
		}
		int alto = 0;
		for (int[] trecho : this.perfil) {
			if (vale(trecho, extras) && z >= trecho[0] && z <= trecho[1]) {
				alto = Math.max(alto, trecho[2]);
			}
		}
		return alto;
	}

	/** A altura maior do veículo (pixels), com todos os acessórios. */
	public int alturaMaxima() {
		if (this.caixasExplicitas != null) {
			int maior = Integer.MIN_VALUE;
			for (int[] k : this.caixasExplicitas) {
				maior = Math.max(maior, k[4]);
			}
			return maior;
		}
		int maior = 0;
		for (int[] trecho : this.perfil) {
			maior = Math.max(maior, trecho[2]);
		}
		return maior;
	}

	/** A altura maior da base (pixels), sem os acessórios. */
	public int alturaDaBase() {
		if (this.caixasExplicitas != null) {
			int maior = Integer.MIN_VALUE;
			for (int[] k : this.caixasExplicitas) {
				if (k.length < 7) {
					maior = Math.max(maior, k[4]);
				}
			}
			return maior;
		}
		int maior = 0;
		for (int[] trecho : this.perfil) {
			if (trecho.length < 4) {
				maior = Math.max(maior, trecho[2]);
			}
		}
		return maior;
	}

	/** A seção de avião: o fundo da caixa mais baixa sem acessório (px, do meio da seção). */
	private int fundoDasCaixas() {
		int menor = Integer.MAX_VALUE;
		for (int[] k : this.caixasExplicitas) {
			if (k.length < 7) {
				menor = Math.min(menor, k[1]);
			}
		}
		return menor;
	}

	/** A caixa da seção de avião vale com esses acessórios? (a sem bit, sempre) */
	private static boolean valeACaixa(int[] k, int extras) {
		return k.length < 7 || (extras >> k[6] & 1) != 0;
	}

	/** Quanto o fundo do veículo (pixels) fica acima da linha das rodas: com pneus, 0; só os aros, 1,5; sem rodas, o do tipo. */
	public double fundo(int rodas) {
		return rodas == 1 ? 1.5 : rodas == 2 ? this.semRodas : 0;
	}

	/**
	 * A seção do veículo (o corte de lado a lado, em blocos: x para a direita, y para cima), para o assento da
	 * Postura: o retângulo, ou o contorno da moto e da bicicleta; o teto amassado desce (o capotado de teto
	 * afundado encosta o teto baixo no chão) e o acessório do teto sobe.
	 */
	public double[][] secao(int rodas, int amassado, int extras) {
		if (this.caixasExplicitas != null) {
			// a seção de avião (não assenta: Postura): o retângulo das caixas que valem, de lado
			double x0 = Double.MAX_VALUE;
			double x1 = -Double.MAX_VALUE;
			double y0 = Double.MAX_VALUE;
			double y1 = -Double.MAX_VALUE;
			for (double[] k : this.caixas(rodas, amassado, extras)) {
				x0 = Math.min(x0, k[0]);
				x1 = Math.max(x1, k[3]);
				y0 = Math.min(y0, k[1]);
				y1 = Math.max(y1, k[4]);
			}
			return new double[][] {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}};
		}
		double b = this.fundo(rodas) / 16.0;
		if (this.secao != null) {
			double[][] s = new double[this.secao.length][];
			for (int i = 0; i < s.length; i++) {
				s[i] = new double[] {this.secao[i][0] / 16.0, Math.max(b, this.secao[i][1] / 16.0)};
			}
			return s;
		}
		double w = this.largura / 32.0;
		int alto = 0;
		for (int[] trecho : this.perfil) {
			if (vale(trecho, extras)) {
				alto = Math.max(alto, trecho.length < 4 ? trecho[2] - Amassado.afundamento(this, amassado) : trecho[2]);
			}
		}
		double h = alto / 16.0;
		return new double[][] {{-w, b}, {w, b}, {w, h}, {-w, h}};
	}

	/**
	 * As caixas do volume (uma por trecho do perfil que vale), em blocos: {x0, y0, z0, x1, y1, z1}, para a colisão.
	 * A ponta batida recua (o canto que menos recuou: a caixa não fica menor que o desenho) e o teto amassado desce. A
	 * frente reta batida ganha mais uma, na frente da ponta: o que ela soltou (avanco), da largura do veículo, do fundo
	 * ao alto da peça. Sem as rodas, nada fica solto (Amassado.coerente; e a conta da lataria, Frota.apoiarNasRodas,
	 * pede as caixas sem as rodas: o para-choque no chão não é lataria).
	 */
	public double[][] caixas(int rodas, int amassado, int extras) {
		if (this.caixasExplicitas != null) {
			// a seção de avião: as caixas explícitas que valem com esses acessórios, em blocos
			int n = 0;
			for (int[] k : this.caixasExplicitas) {
				n += valeACaixa(k, extras) ? 1 : 0;
			}
			double[][] c = new double[n][];
			int i = 0;
			for (int[] k : this.caixasExplicitas) {
				if (valeACaixa(k, extras)) {
					c[i++] = new double[] {k[0] / 16.0, k[1] / 16.0, k[2] / 16.0, k[3] / 16.0, k[4] / 16.0, k[5] / 16.0};
				}
			}
			return c;
		}
		double w = this.largura / 32.0;
		double b = this.fundo(rodas) / 16.0;
		int afunda = Amassado.afundamento(this, amassado);
		int alta = this.alturaDaBase();
		int frente = Integer.MAX_VALUE;
		int tras = Integer.MIN_VALUE;
		int n = 0;
		for (int[] p : this.perfil) {
			if (vale(p, extras)) {
				n++;
			}
			if (p.length < 4) {
				frente = Math.min(frente, p[0]);
				tras = Math.max(tras, p[1]);
			}
		}
		double recuoFrente = this.recuoMinimo(Amassado.Zona.FRENTE, Amassado.forma(amassado, Amassado.Zona.FRENTE)) / 16.0;
		double recuoTras = this.recuoMinimo(Amassado.Zona.TRASEIRA, Amassado.forma(amassado, Amassado.Zona.TRASEIRA)) / 16.0;
		int formaDaFrente = Amassado.forma(amassado, Amassado.Zona.FRENTE);
		int avanco = rodas == 2 ? 0 : this.avanco(formaDaFrente);
		double[][] c = new double[avanco > 0 ? n + 1 : n][];
		int i = 0;
		for (int[] p : this.perfil) {
			if (!vale(p, extras)) {
				continue;
			}
			double z0 = p[0] / 16.0;
			double z1 = p[1] / 16.0;
			if (p.length < 4 && p[0] == frente) {
				z0 = Math.min(z1, z0 + recuoFrente);
			}
			if (p.length < 4 && p[1] == tras) {
				z1 = Math.max(z0, z1 - recuoTras);
			}
			int topo = p.length < 4 && p[2] == alta ? p[2] - afunda : p[2];
			c[i++] = new double[] {-w, b, z0, w, Math.max(b + 1 / 16.0, topo / 16.0), z1};
		}
		if (avanco > 0) {
			c[i] = new double[] {-w, b, (frente - avanco) / 16.0, w, Math.max(b + 1 / 16.0, this.altoDoAvanco(formaDaFrente) / 16.0), frente / 16.0};
		}
		return c;
	}

	/** A rolagem a partir da qual o veículo tomba sozinho (graus): o centro de massa no meio da altura. */
	public double tombaEm() {
		if (this.caixasExplicitas != null) {
			return Math.toDegrees(Math.atan2(this.largura / 2.0, (this.alturaDaBase() - this.fundoDasCaixas()) / 2.0));
		}
		return Math.toDegrees(Math.atan2(this.largura / 2.0, this.alturaDaBase() / 2.0));
	}

	/** As caixas explícitas da seção de avião (px; {x0, y0, z0, x1, y1, z1[, bit]}), ou null: para os testes e a CaixaAlta. */
	public int[][] caixasDoAviao() {
		return this.caixasExplicitas;
	}

	/** Comprido (o ônibus, o caminhão): vira menos e, batido, gira pouco (atravessado numa rua, entraria nas casas). */
	public boolean comprido() {
		return this.comprimento > 100;
	}

	/** A ficha de um tipo, montada em partes (o construtor do enum fica legível). */
	static final class Ficha {
		private static final int[] TODAS = {(1 << 8) - 1, (1 << 7) - 1, (1 << 6) - 1, (1 << 7) - 1, (1 << 7) - 1};
		final Categoria categoria;
		final int comprimento;
		final int largura;
		float abertura;
		boolean tampaDeLado;
		boolean portasADireita;
		boolean portasDobraveis;
		int[][] avancoDaFrente;
		int portas = PORTA_ESQUERDA | PORTA_DIREITA | TAMPA;
		int eixoFrente;
		int eixoTras;
		float massa = 1;
		int afundaTeto = 3;
		double semRodas = 3;
		String[] extras = {};
		double[] chances = {};
		int extrasDoTeto;
		int[] formas = TODAS;
		int[][] perfil;
		double[][] secao;
		int passo;
		int truque;
		int raioDaRoda;
		int corre;
		int[][] caixas;
		int raio;
		int desenho;
		int escala = 1;

		Ficha(Categoria categoria, int comprimento, int largura) {
			this.categoria = categoria;
			this.comprimento = comprimento;
			this.largura = largura;
		}

		Ficha abertura(float a) {
			this.abertura = a;
			return this;
		}

		Ficha abertura(float a, boolean deLado) {
			this.abertura = a;
			this.tampaDeLado = deLado;
			return this;
		}

		Ficha eixos(int frente, int tras) {
			this.eixoFrente = frente;
			this.eixoTras = tras;
			return this;
		}

		Ficha massa(float m) {
			this.massa = m;
			return this;
		}

		Ficha afunda(int px) {
			this.afundaTeto = px;
			return this;
		}

		Ficha semRodas(double px) {
			this.semRodas = px;
			return this;
		}

		Ficha portas(int mascara) {
			this.portas = mascara;
			return this;
		}

		Ficha portasADireita() {
			this.portasADireita = true;
			return this;
		}

		Ficha portasDobraveis() {
			this.portasDobraveis = true;
			return this;
		}

		/** A frente reta e o avanço de cada forma da frente ({o quanto passa da ponta, o alto}; lab/tipos_java.py). */
		Ficha frenteReta(int[][] avanco) {
			this.avancoDaFrente = avanco;
			return this;
		}

		Ficha formas(int... porZona) {
			this.formas = porZona;
			return this;
		}

		/** Os acessórios (em ordem alfabética), a chance de cada um e os bits dos que ficam no teto. */
		Ficha extras(String[] nomes, double[] chancesDeCada, int... doTeto) {
			this.extras = nomes;
			this.chances = chancesDeCada;
			for (int b : doTeto) {
				this.extrasDoTeto |= 1 << b;
			}
			return this;
		}

		Ficha secao(double[][] s) {
			this.secao = s;
			return this;
		}

		/** O de trilho: o passo (de engate a engate), a meia distância entre os pivôs dos truques e o raio da roda (px). */
		Ficha trilho(int passoPx, int truquePx, int raio) {
			this.passo = passoPx;
			this.truque = truquePx;
			this.raioDaRoda = raio;
			return this;
		}

		/** A porta que corre: quantos px ela anda para trás, aberta (o vagão fechado). */
		Ficha corre(int px) {
			this.corre = px;
			return this;
		}

		Ficha perfil(int[][] p) {
			this.perfil = p;
			return this;
		}

		/** As caixas da colisão da seção de avião ({x0, y0, z0, x1, y1, z1[, bit]}, px; o lab/tipos_java.py tira do modelo). */
		Ficha caixas(int[][] k) {
			this.caixas = k;
			return this;
		}

		/** A exceção do raio: até onde (px) vai a parte só de desenho (a base 9). */
		Ficha desenho(int px) {
			this.desenho = px;
			return this;
		}

		/** O canto mais longe da origem (px, 3D: a seção de avião). */
		Ficha raio(int px) {
			this.raio = px;
			return this;
		}

		/** A escala do desenho (2: o modelo em meia escala). */
		Ficha escala(int e) {
			this.escala = e;
			return this;
		}
	}
}
