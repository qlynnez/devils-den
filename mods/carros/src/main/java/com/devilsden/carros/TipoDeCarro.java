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
 */
public enum TipoDeCarro {
	HATCH(new Ficha(Categoria.CARRO, 58, 28).abertura(1.5F).eixos(-18, 17).massa(1.0F)
			.perfil(new int[][] {{-29, -9, 13}, {-9, 25, 23}, {25, 29, 13}})),
	SEDA(new Ficha(Categoria.CARRO, 68, 28).abertura(1.2F).eixos(-22, 22).massa(1.2F)
			.perfil(new int[][] {{-34, -11, 13}, {-11, 18, 23}, {18, 34, 14}})),
	PICAPE(new Ficha(Categoria.CARRO, 74, 30).abertura(-1.5F).eixos(-24, 23).massa(1.6F)
			.perfil(new int[][] {{-37, -14, 13}, {-14, 6, 24}, {6, 37, 18}})),
	VAN(new Ficha(Categoria.CARRO, 68, 30).abertura(1.4F).eixos(-21, 21).massa(1.8F).afunda(1)
			.perfil(new int[][] {{-34, -28, 12}, {-28, 34, 30}})),
	PICAPE_DUPLA(new Ficha(Categoria.CARRO, 80, 30).abertura(-1.5F).eixos(-27, 27).massa(2.0F).afunda(2)
			.extras(new String[] {"capota", "santo_antonio"}, new double[] {0.2, 0.45})
			.perfil(new int[][] {{-40, -20, 13}, {-20, 13, 25}, {13, 40, 18}, {15, 16, 25, 1}})),
	POLICIA(new Ficha(Categoria.SERVICO, 68, 28).abertura(1.2F).eixos(-22, 22).massa(1.4F).afunda(1)
			.extras(new String[] {"giroflex", "impulsor"}, new double[] {0.85, 0.7}, 0)
			.perfil(new int[][] {{-34, -11, 13}, {-11, 18, 23}, {18, 34, 14}, {-2, 2, 25, 0}})),
	AMBULANCIA(new Ficha(Categoria.SERVICO, 88, 32).abertura(-1.7F, true).eixos(-30, 30).massa(3.2F)
			.extras(new String[] {"ar", "giroflex"}, new double[] {0.45, 0.8}, 0, 1)
			.perfil(new int[][] {{-44, -38, 16}, {-38, 44, 40}, {4, 18, 42, 0}, {-37, 43, 42, 1}})),
	ONIBUS(new Ficha(Categoria.ONIBUS, 176, 40).abertura(1.3F).eixos(-50, 46).massa(11.0F).portasADireita().portasDobraveis().afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 6}, {6, 8}, {3, 6}, {3, 6}, {0, 0}, {1, 6}, {9, 11}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"ar", "braco_parada", "espelho_d", "espelho_e"}, new double[] {0.6, 0, 0.7, 0.75}, 0)
			.perfil(new int[][] {{-88, 88, 46}, {-30, 14, 50, 0}})),
	CAMINHAO_BAU(new Ficha(Categoria.CAMINHAO, 152, 40).abertura(-1.9F, true).eixos(-62, 46).massa(10.0F).semRodas(5).afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {10, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"carga", "defletor", "espelhos", "protetor", "quebra_sol"}, new double[] {0.5, 0.35, 0.8, 0.6, 0.35})
			.perfil(new int[][] {{-76, -48, 46}, {-48, 76, 58}, {-70, -50, 57, 1}})),
	CAMINHAO_TANQUE(new Ficha(Categoria.CAMINHAO, 152, 40).abertura(1.4F).eixos(-62, 46).massa(10.0F).semRodas(5).afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 11}, {9, 5}, {3, 11}, {3, 11}, {0, 0}, {1, 11}, {11, 25}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"espelhos", "quebra_sol"}, new double[] {0.8, 0.3})
			.perfil(new int[][] {{-76, -48, 46}, {-48, 72, 49}, {72, 76, 46}})),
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
	BOMBEIRO(new Ficha(Categoria.SERVICO, 128, 40).abertura(1.4F).eixos(-46, 34).massa(12.0F).semRodas(5).afunda(0)
			.frenteReta(new int[][] {{0, 0}, {3, 10}, {8, 2}, {3, 10}, {3, 10}, {0, 0}, {1, 10}, {10, 22}})
			.formas(0b11111111, 0b1, 0b100011, 0b1111111, 0b1111111)
			.extras(new String[] {"canhao", "escada", "giroflex"}, new double[] {0.4, 0.75, 0.8}, 0, 1, 2)
			.perfil(new int[][] {{-64, 64, 44}, {43, 56, 46, 0}, {-44, 50, 46, 1}, {-61, 63, 46, 2}})),
	MOTO(new Ficha(Categoria.MOTO, 30, 12).abertura(0.8F).eixos(-10, 10).massa(0.12F).portas(4).afunda(0)
			.formas(0b1, 0b1, 0b1, 0b1, 0b1)
			.extras(new String[] {"bau", "carenagem"}, new double[] {0.25, 0.15})
			.secao(new double[][] {{-1, 0}, {1, 0}, {5, 4}, {6, 15}, {6, 18}, {-6, 18}, {-6, 15}, {-5.5, 1.4}, {-4.8, 0.8}})
			.perfil(new int[][] {{-15, 15, 18}, {8, 15, 19, 0}})),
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
	VAGAO_DO_METRO(new Ficha(Categoria.TREM, 208, 46).abertura(0.0F).eixos(-74, 74).massa(32.0F).portas(0).trilho(224, 74, 7).semRodas(6).afunda(0)
			.formas(0b1, 0b1, 0b11, 0b11111, 0b11111)
			.extras(new String[] {"cabine", "caida_d0", "caida_d1", "caida_d2", "caida_e0", "caida_e1", "caida_e2", "meia_d0", "meia_d1", "meia_d2",
				"meia_e0", "meia_e1", "meia_e2", "porta_d0", "porta_d1", "porta_d2", "porta_e0", "porta_e1", "porta_e2", "testa"},
					new double[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1})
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
			.perfil(new int[][] {{-14, 4, 2}, {4, 6, 3}, {6, 12, 19}, {-14, 5, 12, 0}, {-14, 5, 10, 2}}));

	/**
	 * O que o veículo é: decide a pintura, a pose de quem virou e onde aparece (Mistura). Os do M4A1b, no fim: TREM (a
	 * locomotiva e os vagões), CARGA (o contêiner: veículo só em cima da plataforma e na garra do reach stacker; a pilha do
	 * pátio é de blocos), MAQUINA (a empilhadeira, o reach stacker, o auto de linha) e PECA (o truque solto).
	 */
	public enum Categoria {
		CARRO, SERVICO, ONIBUS, CAMINHAO, MOTO, BICICLETA, TREM, CARGA, MAQUINA, PECA;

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
	}

	/** Anda no trilho (a locomotiva, os vagões, o auto de linha): o chão do modelo é o topo do trilho. */
	public boolean deTrilho() {
		return this.passo > 0;
	}

	/** O ALCANCE: a meia diagonal do maior tipo (blocos; só os da rua, se 'daRua'), para cima, mais 1. */
	private static int alcanceDoEnum(boolean daRua) {
		double maior = 0;
		for (TipoDeCarro t : values()) {
			if (!daRua || t.categoria.daRua()) {
				maior = Math.max(maior, Math.hypot(t.comprimento / 2.0, t.largura / 2.0) / 16.0);
			}
		}
		return (int) Math.ceil(maior) + 1;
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

	/** O bit do acessório pelo nome (0 se o tipo não tem). */
	public int bit(String nome) {
		for (int i = 0; i < this.extras.length; i++) {
			if (this.extras[i].equals(nome)) {
				return 1 << i;
			}
		}
		return 0;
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
		int maior = 0;
		for (int[] trecho : this.perfil) {
			maior = Math.max(maior, trecho[2]);
		}
		return maior;
	}

	/** A altura maior da base (pixels), sem os acessórios. */
	public int alturaDaBase() {
		int maior = 0;
		for (int[] trecho : this.perfil) {
			if (trecho.length < 4) {
				maior = Math.max(maior, trecho[2]);
			}
		}
		return maior;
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
		return Math.toDegrees(Math.atan2(this.largura / 2.0, this.alturaDaBase() / 2.0));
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
	}
}
