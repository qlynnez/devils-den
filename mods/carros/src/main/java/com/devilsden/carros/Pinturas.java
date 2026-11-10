package com.devilsden.carros;

import java.util.SplittableRandom;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * AS PINTURAS dos veículos (ajuste do M4a; o dono, 06/10/2026: "variações de cores que façam sentido na vida
 * real... brancos, pretos, prata (cinza)... vermelhos e azuis, em menor quantidade, aparecendo raramente... verde,
 * roxa, laranja e rosa... infinitamente menos frequentes"). A regra do dono vale para toda pintura de veículo
 * comum (o carro, a picape, a cabine do caminhão, a moto, a bicicleta); as cores das cargas (a madeira, o inox,
 * o baú, a caçamba) e as dos veículos de serviço (o ônibus da cidade, a farda da polícia, a ambulância, o
 * bombeiro) são outra coisa. Os números são proposta do agente (o desenho de 06/10/2026):
 * - cada grupo de cor tem 2 ou 3 tons desbotados, mais um desvio de ±4 por canal e um pouco de poeira: dois
 *   brancos nunca saem iguais ([[nada-com-cara-de-padrao]]);
 * - a picape, a van e a cabine do caminhão (de trabalho) são brancas mais vezes; a moto, vermelha e azul um
 *   pouco mais (ainda raras);
 * - o ÔNIBUS tem a cor da CIDADE (cada metrópole e cada vila escolhe a sua; 12% da "outra empresa", 8% de
 *   fretamento); na rodovia, o rodoviário (branco ou prata com uma faixa viva); nas ruas, 12% são o ESCOLAR
 *   (amarelo e preto, às vezes com o braço de parada);
 * - a POLÍCIA tem a farda da cidade (o par de cores: a lataria e a faixa); a AMBULÂNCIA, a faixa da cidade; o
 *   BOMBEIRO, o vermelho (ou o verde-limão) da cidade.
 * Tudo sai de um sorteio à parte, pela semente do veículo: a sequência da Frota não muda. Conta pura.
 * <p>
 * OS TRENS E O MAQUINÁRIO (M4A1b; o estudo dos trens, 2.3, proposta do agente; sem logotipo nem nome de empresa): a
 * LOCOMOTIVA tem dois tons, a "companhia" da linha (um de 6 esquemas, pela semente da linha: locomotiva); os VAGÕES, as cores
 * de vagão (o marrom-óxido mais que todas); o TANQUE, o preto, o branco, o cinza e a prata; o CONTÊINER, as cores de
 * contêiner; as MÁQUINAS, o amarelo e o laranja; tudo desbotado (o tom, como os carros). A ferrugem dos trens é mais
 * (ferrugemDaFerrovia: "enferrujados", pede o dono).
 */
public final class Pinturas {
	/** As cores comuns (Frota.PALETA) e os tons de cada uma, com o subpeso. */
	private static final int[][] TONS = {
		{0xD8D6CE, 50, 0xE2DFD6, 25, 0xCEC6B0, 25}, // branco, gelo, amarelado de sol
		{0xA9ABAD, 50, 0xB8B8B3, 25, 0x9A9EA3, 25}, // prata
		{0x2E2F31, 50, 0x3E3A36, 30, 0x2B3036, 20}, // preto, amarronzado, azulado
		{0x6B6E72, 45, 0x5A5D60, 30, 0x6E7A84, 25}, // cinza, grafite, cinza-azulado
		{0x8E3328, 50, 0x7A2A2C, 25, 0xA65038, 25}, // vermelho, vinho, queimado
		{0x3F5C80, 50, 0x2E4262, 30, 0x6884A0, 20}, // azul, marinho, claro desbotado
		{0x556B4A, 50, 0x3C5646, 50}, // verde, garrafa
		{0xB0652F, 50, 0xC47C44, 50}, // laranja
		{0x5E4870, 50, 0x74607E, 50}, // roxo, lilás
		{0xB9788C, 50, 0xC49AA0, 50}, // rosa
	};
	/** As cores dos ônibus das cidades. */
	static final int[] CIDADE = {0x3E5E8E, 0x4C7A4A, 0xA0402E, 0xC0743A, 0xC8A040, 0x7E3036, 0x5A8AAE, 0x4E8A80, 0x6A4E7C, 0x5A5E62};
	/** As fardas da polícia: {a lataria, a faixa, o peso na metrópole e na rodovia, o peso na vila}. */
	private static final int[][] FARDAS = {
		{0xD8D6CE, 0x2C3E66, 45, 70}, // branco e azul-marinho
		{0x2E2F31, 0xD8D6CE, 25, 0}, // preto e branco
		{0xA9ABAD, 0x2C3E66, 20, 30}, // prata e marinho
		{0x2C3E66, 0xD8D6CE, 10, 0}, // marinho e branco
	};
	private static final int[] BAU = {0xD8D6CE, 260, 0xE2DFD6, 160, 0xB4B6B4, 200, 0xA6A9AA, 180, 0x6B6E72, 60, 0x3F5C80, 40, 0x8E3328, 40, 0xC8A640, 30,
		0x556B4A, 30};
	private static final int[] TANQUE = {0xB8BAB8, 300, 0xA6A8A6, 250, 0xD8D6CE, 160, 0xE2DFD6, 90, 0xC8A640, 70, 0x8E3328, 50, 0x556B4A, 40, 0xB0652F, 40};
	private static final int[] MADEIRA = {0x8A6A44, 200, 0x75583A, 180, 0x4E6E96, 150, 0xA0443A, 130, 0x56784A, 130, 0xC2A048, 110, 0xB0652F, 50,
		0xD8D6CE, 50};
	private static final int[] CACAMBA = {0xC8A640, 180, 0xC2A048, 120, 0xB0652F, 110, 0xC47C44, 90, 0x6B6E72, 110, 0x5A5D60, 90, 0x8E3328, 90,
		0xA65038, 60, 0xD8D6CE, 100, 0x3F5C80, 50};
	private static final int[] BAU_DA_MOTO = {0x2E2F31, 300, 0x8E3328, 250, 0xD8D6CE, 200, 0xB0652F, 120, 0xC8A640, 80, 0x3F5C80, 50};
	private static final int[] AMBULANCIA = {0xD8D6CE, 50, 0xE2DFD6, 30, 0xCEC6B0, 20};
	private static final int[] FAIXA_DA_AMBULANCIA = {0x9C3A2E, 50, 0x3F5C80, 30, 0x4E7A4A, 20};
	private static final int[] BOMBEIRO = {0xA0342A, 70, 0x8E2E28, 20, 0xB8B848, 10};
	private static final int[] FAIXA_DO_BOMBEIRO = {0xD8D6CE, 75, 0xC8A640, 25};
	private static final int[] ESCOLAR = {0xC8A23A, 1, 0xD0AC48, 1, 0xBC9632, 1};
	private static final int PRETO_DO_ESCOLAR = 0x2E2C2A;
	private static final int POEIRA = 0xC8BFAE;
	/** As "companhias" das locomotivas: {a cor 1 (o capô, a cabine), a cor 2 (o estrado, a faixa, o teto da cabine)}. */
	static final int[][] COMPANHIAS = {
		{0xB0802E, 0x2E2C2A}, // ocre e preto
		{0xC0682C, 0x4A4C4E}, // laranja e grafite
		{0x3A5478, 0xC8A440}, // azul e amarelo
		{0x8A3E2A, 0x7A7C7C}, // óxido e cinza
		{0x34503C, 0xC8A440}, // verde-escuro e amarelo
		{0xCCCCC2, 0x3A5478}, // gelo e azul
	};
	private static final int[] VAGAO = {0x6E3A2A, 35, 0x6B6E72, 20, 0x2E2F31, 15, 0x8E4A36, 10, 0x3C5646, 8, 0x2E5A62, 6, 0xC8A440, 3, 0xB0652F, 3};
	private static final int[] TANQUE_DE_TREM = {0x2E2F31, 50, 0xD0CEC6, 25, 0x7A7C7E, 15, 0xA9ABAD, 10};
	private static final int[] CONTEINER = {0x3F5C80, 20, 0x8E3328, 15, 0x7A7C7E, 15, 0x4C7A4A, 12, 0xB0652F, 10, 0x6E4A32, 10, 0xD0CEC6, 8, 0xC8A23A, 5,
		0xB8A888, 5};
	private static final int[] MAQUINA = {0xC8A23A, 50, 0xC0702C, 30, 0x9A3A2E, 10, 0x3F5C80, 10};
	/**
	 * O vagão do metrô (M4A1c; proposta do agente): o aço da caixa, a pintura 1 (o inox desbotado quase sempre, o branco, o creme
	 * e o cinza-azulado de vez em quando) e a faixa (a pintura 2), na cor da linha: a do PAINEL das estações (a faixa da parede e o
	 * totem, PlantaDoMetro.Linha.cor: 0 vermelho, 1 azul, 2 verde, 3 amarelo), clareada de 1/0,84 (a textura da pintura é o cinza
	 * de 0,84 que o jogo tinge: a faixa do vagão sai no tom do painel do lugar, lab/gera_texturas.py, painel_*).
	 */
	private static final int[] CAIXA_DO_METRO = {0xB4B6B4, 30, 0xA9ABAD, 20, 0xC0C2BE, 10, 0xD8D6CE, 25, 0xD2C8A8, 10, 0x9AA2A8, 5};
	static final int[] LINHAS_DO_METRO = {0xA7493F, 0x476891, 0x498157, 0xD4AB46};
	/** O preto enferrujado do truque solto (ele não tem pintura: a cor não aparece). */
	private static final int TRUQUE = 0x3A3430;
	/**
	 * Os veículos de serviço (o ajuste do M4A1, 07/10/2026; proposta do agente): a cabine do caminhão da escada e o trator de
	 * bagagem (o branco e o amarelo do pátio, o laranja, o azul, o verde), a escada (o alumínio, o branco ou a cor da cabine), a
	 * carreta (o cinza-azulado, o azul, o verde, o amarelo, o vermelho) e a paleteira (o vermelho, o amarelo, o laranja, o azul).
	 */
	private static final int[] PATIO_DO_AEROPORTO = {0xD8D6CE, 30, 0xC8A23A, 25, 0xC0702C, 15, 0x3F5C80, 15, 0x4C7A4A, 8, 0x9A3A2E, 7};
	private static final int[] ESCADA = {0xB4B6B4, 50, 0xD8D6CE, 30};
	private static final int[] CARRETA = {0x46525A, 30, 0x3F5C80, 20, 0x4C7A4A, 15, 0xC8A23A, 15, 0x9A3A2E, 10, 0x6B6E72, 10};
	private static final int[] PALETEIRA = {0xA8382A, 35, 0xC8A23A, 25, 0xC0702C, 20, 0x3F5C80, 15, 0x2E2F31, 5};

	/** A pintura de um veículo: a cor, a cor 2 (-1: não tem) e os acessórios. */
	public record Pintura(int cor, int cor2, int extras) {
	}

	private Pinturas() {
	}

	/**
	 * A pintura do veículo. 'cidade': a semente da metrópole ou da vila dona da rua (na rodovia, a do trecho);
	 * 'metropole': se a cidade é uma metrópole. q: o sorteio próprio do veículo.
	 */
	public static Pintura de(TipoDeCarro t, Mistura.Lugar lugar, long cidade, boolean metropole, SplittableRandom q) {
		int cor;
		int cor2 = -1;
		double[] chances = new double[t.quantosExtras()];
		for (int i = 0; i < chances.length; i++) {
			chances[i] = t.chance(i);
		}
		if (t.militar()) {
			// ⛑ 16/10/2026 (a revisão do M4A4): o militar que chegar aqui sai com a pintura militar (a "cidade" faz o papel da base), não
			// com a cor de vagão do daFerrovia. Nenhum sorteio de hoje passa por aqui: a Mistura nunca dá um militar
			return militar(t, cidade, q);
		}
		if (!t.categoria.daRua()) {
			// os trens e o maquinário (M4A1b): a "cidade" faz o papel da linha (a companhia da locomotiva)
			return daFerrovia(t, cidade, q);
		}
		boolean naRodovia = lugar == Mistura.Lugar.RODOVIA || lugar == Mistura.Lugar.FILA;
		switch (t) {
			case HATCH, SEDA -> cor = civil(q, 1, 1);
			case PICAPE, VAN, PICAPE_DUPLA -> cor = civil(q, 1.5, 1);
			case MOTO -> {
				cor = civil(q, 1, 2.5);
				cor2 = tom(pesado(BAU_DA_MOTO, q.nextDouble()), q);
			}
			case BICICLETA -> cor = civil(q, 1, 1);
			case CAMINHAO_BAU -> {
				cor = civil(q, 1.5, 1);
				cor2 = tom(pesado(BAU, q.nextDouble()), q);
			}
			case CAMINHAO_TANQUE -> {
				cor = civil(q, 1.5, 1);
				cor2 = tom(pesado(TANQUE, q.nextDouble()), q);
			}
			case CAMINHAO_ABERTO -> {
				cor = civil(q, 1.5, 1);
				cor2 = tom(pesado(MADEIRA, q.nextDouble()), q);
			}
			case BASCULANTE -> {
				cor = civil(q, 1.5, 1);
				cor2 = tom(pesado(CACAMBA, q.nextDouble()), q);
			}
			case POLICIA -> {
				int[] farda = farda(cidade, metropole && !naRodovia, naRodovia);
				cor = tom(farda[0], q);
				cor2 = farda[1];
			}
			case AMBULANCIA -> {
				cor = tom(pesado(AMBULANCIA, q.nextDouble()), q);
				cor2 = pesado(FAIXA_DA_AMBULANCIA, daCidade(cidade, 0xA3B0));
			}
			case BOMBEIRO -> {
				cor = tom(pesado(BOMBEIRO, daCidade(cidade, 0xB0B0)), q);
				cor2 = pesado(FAIXA_DO_BOMBEIRO, daCidade(cidade, 0xB0B1));
			}
			case ONIBUS -> {
				double u = q.nextDouble();
				int vivo = CIDADE[(int) (daCidade(cidade, 0x0B05) * CIDADE.length)];
				if (naRodovia) {
					// o rodoviário: branco ou prata, com a faixa numa cor viva
					cor = tom(q.nextBoolean() ? 0xD8D6CE : 0xA9ABAD, q);
					cor2 = CIDADE[q.nextInt(CIDADE.length)];
				} else if (u < 0.12) {
					// o escolar: amarelo, as colunas e os frisos pretos; às vezes com o braço de parada
					cor = tom(pesado(ESCOLAR, q.nextDouble()), q);
					cor2 = PRETO_DO_ESCOLAR;
					chances[Integer.numberOfTrailingZeros(t.bit("braco_parada"))] = 0.5;
					chances[Integer.numberOfTrailingZeros(t.bit("ar"))] = 0.15;
				} else {
					// o da cidade (80%), o da outra empresa (12%) ou o de fretamento (8%)
					double v = q.nextDouble();
					int outra = CIDADE[(int) (daCidade(cidade, 0x0B06) * CIDADE.length)];
					cor = v < 0.80 ? vivo : v < 0.92 ? (outra != vivo ? outra : CIDADE[(indice(vivo) + 3) % CIDADE.length]) : (q.nextBoolean() ? 0xD8D6CE : 0xA9ABAD);
					double w = q.nextDouble();
					cor2 = cor == 0xD8D6CE || cor == 0xA9ABAD ? vivo : w < 0.6 ? 0xD8D2C0 : w < 0.8 ? 0xB0B2B0 : escurecer(cor, 0.65);
					cor = tom(cor, q);
				}
			}
			default -> cor = civil(q, 1, 1);
		}
		int extras = 0;
		for (int i = 0; i < chances.length; i++) {
			// os acessórios da atualização de variação (17/10/2026; a crítica do plano, ponto 3) não gastam o sorteio: a chance deles é 0 e
			// quem os liga é o Variacoes; um dado a mais andaria os dados do NaIndustria.deServico (a ferrugem, o vidro, as rodas, a semente)
			if (t.semSorteio(i)) {
				continue;
			}
			if (q.nextDouble() < chances[i]) {
				extras |= 1 << i;
			}
		}
		return new Pintura(cor, cor2, extras);
	}

	/**
	 * A PINTURA DO CAMINHÃO DE LIXO (a atualização de variação, 17/10/2026; o plano §5.2 D): a caixa compactadora (a cor 2) na COR DA COLETA
	 * DA CIDADE ('cidade': a semente dela; o branco, o laranja, o verde, o amarelo e o azul: os caminhões de uma cidade combinam, de cidade para
	 * cidade mudam), num tom; a cabine branca em 70% ou na mesma cor da caixa. Os acessórios são do lugar (NaColeta). Sem palavra nem brasão.
	 */
	public static Pintura daColeta(long cidade, SplittableRandom q) {
		int caixa = pesado(COLETA, daCidade(cidade, 0xC01E_7A01L));
		int cor = q.nextDouble() < 0.7 ? tom(pesado(AMBULANCIA, q.nextDouble()), q) : tom(caixa, q);
		return new Pintura(cor, tom(caixa, q), 0);
	}

	/** As cores da coleta das cidades (proposta do agente): o branco, o laranja, o verde, o amarelo, o azul e o cinza. */
	static final int[] COLETA = {0xD8D6CE, 25, 0xC0743A, 20, 0x4C7A4A, 20, 0xC8A040, 15, 0x3E5E8E, 12, 0x8A8E8C, 8};

	/**
	 * A pintura de um veículo dos trilhos ou do pátio (M4A1b). 'linha': a semente da linha (ou do pátio) dele, que escolhe a
	 * companhia da locomotiva (todas as locomotivas da linha com o mesmo esquema, cada uma no seu tom); q: o sorteio próprio do
	 * veículo. Os acessórios pela chance de cada um; a carga da gôndola, um ou outro (minério 40%, sucata 15%, vazia 45%).
	 */
	public static Pintura daFerrovia(TipoDeCarro t, long linha, SplittableRandom q) {
		int cor;
		int cor2 = -1;
		switch (t) {
			case LOCOMOTIVA -> {
				int[] c = COMPANHIAS[companhia(linha)];
				cor = tom(c[0], q);
				cor2 = tom(c[1], q);
			}
			case VAGAO_TANQUE -> cor = tom(pesado(TANQUE_DE_TREM, q.nextDouble()), q);
			case CONTEINER_20, CONTEINER_40 -> cor = tom(pesado(CONTEINER, q.nextDouble()), q);
			case EMPILHADEIRA, REACH_STACKER, AUTO_DE_LINHA -> cor = tom(pesado(MAQUINA, q.nextDouble()), q);
			case TRUQUE -> cor = TRUQUE;
			default -> cor = tom(pesado(VAGAO, q.nextDouble()), q);
		}
		int extras = 0;
		if (t == TipoDeCarro.GONDOLA) {
			double u = q.nextDouble();
			extras = u < 0.40 ? t.bit("minerio") : u < 0.55 ? t.bit("sucata") : 0;
		} else {
			for (int i = 0; i < t.quantosExtras(); i++) {
				if (q.nextDouble() < t.chance(i)) {
					extras |= 1 << i;
				}
			}
		}
		return new Pintura(cor, cor2, extras);
	}

	/**
	 * A pintura de um veículo de serviço (o ajuste do M4A1, 07/10/2026: o caminhão da escada, o trator e a carreta de bagagem, a
	 * paleteira), pelo sorteio dele. A escada tem a cor 2 (o alumínio, o branco, ou a cor da cabine em 20%: ESCADA soma 80). Os
	 * acessórios são do lugar (NoAeroporto, Paleteiras): aqui, nenhum.
	 */
	public static Pintura daLogistica(TipoDeCarro t, SplittableRandom q) {
		return switch (t) {
			case ESCADA_DE_EMBARQUE -> {
				int cor = tom(pesado(PATIO_DO_AEROPORTO, q.nextDouble()), q);
				int cor2 = q.nextDouble() < 0.2 ? cor : tom(pesado(ESCADA, q.nextDouble()), q);
				yield new Pintura(cor, cor2, 0);
			}
			case CARRETA_DE_BAGAGEM -> new Pintura(tom(pesado(CARRETA, q.nextDouble()), q), -1, 0);
			case PALETEIRA -> new Pintura(tom(pesado(PALETEIRA, q.nextDouble()), q), -1, 0);
			default -> new Pintura(tom(pesado(PATIO_DO_AEROPORTO, q.nextDouble()), q), -1, 0);
		};
	}

	/**
	 * A ferrugem de um veículo de serviço (o ajuste do M4A1; o dono: "da mesma forma que temos nos veículos"): largado ao tempo
	 * como os carros, um pouco mais (proposta do agente): pouca 25%, média 40%, muita 35%.
	 */
	public static int ferrugemDeServico(SplittableRandom q) {
		double u = q.nextDouble();
		return u < 0.25 ? 1 : u < 0.65 ? 2 : 3;
	}

	/** A companhia (o esquema de duas cores) das locomotivas da linha: de 0 a 5, pela semente da linha. */
	public static int companhia(long linha) {
		return Math.min(COMPANHIAS.length - 1, (int) (daCidade(linha, 0x7E3A_0851L) * COMPANHIAS.length));
	}

	/** A ferrugem de um trem ou de uma máquina (M4A1b; o estudo, 2.3): pouca 15%, média 45%, muita 40% ("enferrujados"). */
	public static int ferrugemDaFerrovia(SplittableRandom q) {
		double u = q.nextDouble();
		return u < 0.15 ? 1 : u < 0.60 ? 2 : 3;
	}

	/**
	 * A pintura do vagão do metrô (M4A1c): a caixa (CAIXA_DO_METRO) e a faixa na cor da linha ('corDaLinha', de 0 a 3: a do
	 * PAINEL), cada uma no seu tom (desbotada, com poeira). Os acessórios (as portas, a cabine) são do lugar (VagoesDoMetro).
	 */
	public static Pintura doMetro(int corDaLinha, SplittableRandom q) {
		int cor = tom(pesado(CAIXA_DO_METRO, q.nextDouble()), q);
		int cor2 = tom(LINHAS_DO_METRO[Math.floorMod(corDaLinha, LINHAS_DO_METRO.length)], q);
		return new Pintura(cor, cor2, 0);
	}

	/**
	 * A ferrugem do vagão do metrô (M4A1c): a dos veículos (o pedido: "da mesma forma que temos nos veículos"; Frota.sorteio,
	 * pouca 35%, média 40%, muita 25%): debaixo da terra, sem a chuva, menos que a dos trens da ferrovia.
	 */
	public static int ferrugemDoMetro(SplittableRandom q) {
		double u = q.nextDouble();
		return u < 0.35 ? 1 : u < 0.75 ? 2 : 3;
	}

	/** O escolar (o ônibus da frente da escola): amarelo e preto, às vezes com o braço de parada e o ar. */
	public static Pintura escolar(TipoDeCarro t, SplittableRandom q) {
		int extras = 0;
		if (q.nextDouble() < 0.5) {
			extras |= t.bit("braco_parada");
		}
		if (q.nextDouble() < 0.15) {
			extras |= t.bit("ar");
		}
		if (q.nextDouble() < t.chance(Integer.numberOfTrailingZeros(Math.max(1, t.bit("espelho_e"))))) {
			extras |= t.bit("espelho_e") | t.bit("espelho_d");
		}
		return new Pintura(tom(pesado(ESCOLAR, q.nextDouble()), q), PRETO_DO_ESCOLAR, extras);
	}

	/**
	 * OS MILITARES (M4A4, 15/10/2026; o plano dos militares, 1.2: o verde-oliva, o areia e o cinza, desbotados; a camuflagem; o número
	 * pintado; nenhuma insígnia). Cada FAMÍLIA de cor: {a cor 1, os tons da cor 2 da camuflagem}. Proposta do agente.
	 */
	static final int[][] MILITAR = {
		{0x56603A, 0x3E3826, 0x34402A, 0x6E6444}, // o verde-oliva: as manchas marrom-escuras, verde-escuras ou terra
		{0xA89A72, 0x7A6446, 0x8C7A52, 0x5E5640}, // o areia: as manchas marrons ou cáqui
		{0x6C7072, 0x4A4E50, 0x8A8E8C, 0x3C4044}, // o cinza: as manchas grafite ou cinza-claro
		{0x707C86, 0x4E5862, 0x8E989E, 0x5A6066}, // o cinza-azulado das aeronaves
	};
	/** As famílias de cor de cada jeito (pesos: o oliva, o areia, o cinza, o cinza-azulado): os de terra e as aeronaves. */
	private static final int[] FAMILIAS_DE_TERRA = {60, 25, 15, 0};
	private static final int[] FAMILIAS_DO_AR = {25, 5, 20, 50};
	/** As variantes da camuflagem (a pintura 2: lab/veiculos/_militar.py): 0 a lisa, 1 as manchas grandes, 2 as miúdas. */
	public static final int CAMUFLAGENS = 2;
	/** A chance de o veículo seguir o esquema da base (a cor e a camuflagem dela); os outros vieram de outra unidade. */
	static final double DA_BASE = 0.8;

	/**
	 * A pintura de um veículo militar (M4A4). 'base': a semente da base (ou do bloqueio): ela escolhe a família de cor e a camuflagem,
	 * e 80% dos veículos dela as seguem; q: o sorteio próprio do veículo. A cor 2 é a das manchas (na pintura lisa, a mesma cor 1: a
	 * passada não sai). Os acessórios pela ficha e pelas regras (no máximo um de cada par: o para-brisa em pé ou dobrado, a lona inteira
	 * ou rasgada, o rotor inteiro ou torto, a cauda inteira ou partida, o canopi fechado ou aberto; a capota só com o para-brisa em pé;
	 * o tanque do caça só com o trem; o número do cone do helicóptero só com a cauda inteira; no máximo um número; a rede e as caixas do
	 * blindado, uma ou outra). A variante da camuflagem vai nos bits 24 a 27 dos acessórios (TipoDeCarro.comVariantePintura2).
	 */
	public static Pintura militar(TipoDeCarro t, long base, SplittableRandom q) {
		boolean doAr = t == TipoDeCarro.HELICOPTERO || t == TipoDeCarro.CACA;
		int[] pesos = doAr ? FAMILIAS_DO_AR : FAMILIAS_DE_TERRA;
		double uBase = daCidade(base, 0xA4_0001L + (doAr ? 1 : 0));
		int familia = indiceDoPeso(pesos, uBase);
		int camuflagem = (int) Math.min(CAMUFLAGENS, daCidade(base, 0xA4_0002L) * 2.6);
		if (q.nextDouble() >= DA_BASE) {
			familia = indiceDoPeso(pesos, q.nextDouble());
			camuflagem = q.nextInt(CAMUFLAGENS + 1);
		}
		int[] f = MILITAR[familia];
		int cor = tom(f[0], q);
		int cor2 = camuflagem == 0 ? cor : tom(f[1 + q.nextInt(f.length - 1)], q);
		int extras = 0;
		for (int i = 0; i < t.quantosExtras(); i++) {
			// os acessórios da frente 2C (o caça em manutenção, 30/10/2026) não tiram o dado: a sequência dos veículos militares de hoje não anda
			if (t.semSorteio(i)) {
				continue;
			}
			if (q.nextDouble() < t.chance(i)) {
				extras |= 1 << i;
			}
		}
		extras = coerenteMilitar(t, extras, q);
		return new Pintura(cor, cor2, TipoDeCarro.comVariantePintura2(extras, camuflagem));
	}

	/** As regras dos acessórios militares (os pares que não andam juntos, o que depende do outro, um número só). */
	static int coerenteMilitar(TipoDeCarro t, int extras, SplittableRandom q) {
		extras = umDoPar(t, extras, "para_brisa", "para_brisa_dobrado");
		extras = umDoPar(t, extras, "lona", "lona_rasgada");
		extras = umDoPar(t, extras, "rotor", "rotor_torto");
		extras = umDoPar(t, extras, "cauda", "cauda_partida");
		extras = umDoPar(t, extras, "canopi", "canopi_aberto");
		extras = umDoPar(t, extras, "rede", "caixas");
		if ((extras & t.bit("para_brisa")) == 0) {
			extras &= ~t.bit("capota");
		}
		if ((extras & t.bit("trem")) == 0) {
			extras &= ~t.bit("tanque");
		}
		if (t == TipoDeCarro.HELICOPTERO && (extras & t.bit("cauda")) == 0) {
			// o número do cone da cauda: só com a cauda inteira
			extras &= ~t.bit("numero_b");
		}
		if ((extras & t.bit("para_brisa_dobrado")) != 0) {
			extras &= ~t.bit("numero_c");
		}
		// no máximo um número (o primeiro que ficou: a ordem alfabética dos acessórios)
		boolean achou = false;
		for (String n : new String[] {"numero_a", "numero_b", "numero_c"}) {
			int b = t.bit(n);
			if ((extras & b) != 0) {
				if (achou) {
					extras &= ~b;
				}
				achou = true;
			}
		}
		return extras;
	}

	/** Dos dois acessórios do par, no máximo um (o primeiro, se os dois saíram). */
	private static int umDoPar(TipoDeCarro t, int extras, String um, String outro) {
		int a = t.bit(um);
		int b = t.bit(outro);
		return a != 0 && b != 0 && (extras & a) != 0 ? extras & ~b : extras;
	}

	private static int indiceDoPeso(int[] pesos, double u) {
		int total = 0;
		for (int p : pesos) {
			total += p;
		}
		double alvo = u * total;
		for (int i = 0; i < pesos.length; i++) {
			alvo -= pesos[i];
			if (alvo < 0) {
				return i;
			}
		}
		return 0;
	}

	/**
	 * O ÔNIBUS DE PRESOS (M4A3, 15/10/2026; o pedido do dono: "incluir o ônibus dos presidiários"): o branco ou o cinza claro, com a faixa na
	 * cor escura da farda da polícia da cidade ('cidade': a semente dela), sem palavra; as GRADES sempre (o acessório da chance 0, como o
	 * braço de parada do escolar), os espelhos pela chance da ficha e o ar em 30%.
	 */
	public static Pintura presidio(TipoDeCarro t, long cidade, SplittableRandom q) {
		int[] f = farda(cidade, true, false);
		int faixa = luz(f[0]) < luz(f[1]) ? f[0] : f[1];
		int extras = t.bit("grades");
		if (q.nextDouble() < 0.3) {
			extras |= t.bit("ar");
		}
		if (q.nextDouble() < t.chance(Integer.numberOfTrailingZeros(Math.max(1, t.bit("espelho_e"))))) {
			extras |= t.bit("espelho_e") | t.bit("espelho_d");
		}
		return new Pintura(tom(q.nextBoolean() ? 0xD8D6CE : 0xB4B6B4, q), faixa, extras);
	}

	/** A luz de uma cor (0 a 255): a escura da farda é a faixa do ônibus de presos. */
	private static double luz(int cor) {
		return 0.3 * ((cor >> 16) & 255) + 0.59 * ((cor >> 8) & 255) + 0.11 * (cor & 255);
	}

	/**
	 * Uma cor comum, num tom: os pesos da Frota.PALETA, com o branco multiplicado por 'branco' (os veículos de
	 * trabalho) e o vermelho e o azul por 'vivos' (a moto).
	 */
	static int civil(SplittableRandom q, double branco, double vivos) {
		double[] pesos = new double[Frota.PESOS.length];
		double total = 0;
		for (int i = 0; i < pesos.length; i++) {
			pesos[i] = Frota.PESOS[i] * (i == 0 ? branco : i == 4 || i == 5 ? vivos : 1);
			total += pesos[i];
		}
		double alvo = q.nextDouble() * total;
		int grupo = 0;
		for (int i = 0; i < pesos.length; i++) {
			alvo -= pesos[i];
			if (alvo < 0) {
				grupo = i;
				break;
			}
		}
		return tom(pesado(TONS[grupo], q.nextDouble()), q);
	}

/** A cor de uma lista {cor, peso, cor, peso...} pelo u (de 0 a 1). */
	static int pesado(int[] lista, double u) {
		int total = 0;
		for (int i = 1; i < lista.length; i += 2) {
			total += lista[i];
		}
		double alvo = u * total;
		for (int i = 0; i < lista.length; i += 2) {
			alvo -= lista[i + 1];
			if (alvo < 0) {
				return lista[i];
			}
		}
		return lista[0];
	}

	/** O tom: ±4 por canal e um pouco de poeira (de 0 a 12%). */
	static int tom(int cor, SplittableRandom q) {
		double poeira = q.nextDouble() * 0.12;
		int r = 0;
		for (int k = 16; k >= 0; k -= 8) {
			int c = (cor >> k) & 255;
			int p = (POEIRA >> k) & 255;
			int v = (int) Math.round(c * (1 - poeira) + p * poeira) + q.nextInt(9) - 4;
			r = (r << 8) | Math.max(0, Math.min(255, v));
		}
		return r;
	}

	/** A farda da polícia da cidade: {a lataria, a faixa}. */
	private static int[] farda(long cidade, boolean metropole, boolean rodovia) {
		int coluna = metropole || rodovia ? 2 : 3;
		int total = 0;
		for (int[] f : FARDAS) {
			total += f[coluna];
		}
		double alvo = daCidade(cidade, 0x0F0A) * total;
		for (int[] f : FARDAS) {
			alvo -= f[coluna];
			if (alvo < 0) {
				return f;
			}
		}
		return FARDAS[0];
	}

	/** Um número de 0 a 1 da cidade (o mesmo para todos os veículos dela). */
	private static double daCidade(long cidade, long sal) {
		return (Povoados.mistura(cidade ^ sal) >>> 11) * 0x1.0p-53;
	}

	private static int indice(int cor) {
		for (int i = 0; i < CIDADE.length; i++) {
			if (CIDADE[i] == cor) {
				return i;
			}
		}
		return 0;
	}

	private static int escurecer(int cor, double f) {
		int r = 0;
		for (int k = 16; k >= 0; k -= 8) {
			r = (r << 8) | (int) Math.round(((cor >> k) & 255) * f);
		}
		return r;
	}

	// ===================================================================== a decoração parte 3 (18/10/2026, a frente 1C; o plano-onda1 §4.3)

	/** As cores das frotas de patinetes de aluguel (uma por cidade): o verde-limão, o laranja, o vermelho, o azul-petróleo, o roxo e o preto. */
	static final int[] FROTA_DE_PATINETES = {0x7CA644, 45, 0xD8762E, 40, 0xB83A30, 25, 0x2E7470, 25, 0x62508E, 15, 0x2E2F31, 20};
	/** As cores das frotas da mina: o amarelo de mineração quase sempre, às vezes o branco ou o laranja. */
	static final int[] FROTA_DA_MINA = {0xC8A23A, 70, 0xD2CFC4, 15, 0xC0702C, 15};
	/**
	 * A caçamba CINZA da frota que não pinta a caçamba na cor do caminhão. ⛑ 18/10/2026 (a revisão da 1C): era o cinza-chumbo (0x55575A), e o
	 * número preto da frota quase sumia nele (a prévia: o "19" escuro no escuro); o cinza médio deixa o número ler, como nas outras cores.
	 */
	static final int CACAMBA_CINZA = 0x8C8E90;

	/**
	 * A pintura da MOTO DA POLÍCIA (a trail dos batedores): a farda da cidade, a mesma da viatura (a cor 1 no tanque e nos para-lamas, a cor 2
	 * nas tampas, nos alforjes e nos protetores de mão). Nenhuma letra (a regra do dono). Os acessórios são do lugar (MotosDaPolicia).
	 */
	public static Pintura motoDaPolicia(long cidade, boolean metropole, SplittableRandom q) {
		int[] farda = farda(cidade, metropole, false);
		return new Pintura(tom(farda[0], q), farda[1], 0);
	}

	/**
	 * A pintura do PATINETE: o de ALUGUEL (70%) na cor da frota da cidade (uma por cidade: os patinetes de uma cidade combinam), o particular na
	 * cor comum (o preto, o cinza, o branco). Nenhuma letra nem nome de marca (a regra do dono): a frota é a cor.
	 */
	public static Pintura patinete(long cidade, SplittableRandom q) {
		boolean aluguel = q.nextDouble() < 0.7;
		int cor = aluguel ? tom(pesado(FROTA_DE_PATINETES, daCidade(cidade, 0xD3C1_0051L)), q) : civil(q, 1, 1);
		return new Pintura(cor, -1, 0);
	}

	/**
	 * A pintura do CAMINHÃO FORA DE ESTRADA: a cor da FROTA DA MINA ('mina': a semente dela; os caminhões de uma mina combinam), a caçamba na
	 * mesma cor ou, em 30% das minas, no cinza (CACAMBA_CINZA). Os acessórios (a carga, o número da frota) são do lugar (NaMineradora).
	 */
	public static Pintura foraDeEstrada(long mina, SplittableRandom q) {
		int cor = pesado(FROTA_DA_MINA, daCidade(mina, 0xD3C1_0052L));
		int cacamba = daCidade(mina, 0xD3C1_0053L) < 0.3 ? CACAMBA_CINZA : cor;
		return new Pintura(tom(cor, q), tom(cacamba, q), 0);
	}

	// ============================================================= a decoração parte 3, a onda 2, a frente 2C (30/10/2026; a lista §3.1, 3.4 e 3.5)

	/**
	 * A PINTURA DO CAMBURÃO (a picape dupla da polícia com o xadrez na caçamba; EM 2): a farda da cidade, a mesma da viatura (a lataria na cor 1,
	 * a faixa do xadrez na cor 2), e os acessórios do camburão: o XADREZ sempre; a porta de trás FECHADA (60%), PENDURADA aberta (30%) ou
	 * ARRANCADA (10%: o vão aberto); as FRESTAS de ventilação (40%); o GIROFLEX comprido da cabine (85%, apagado); o FAROL de busca (40%). Nunca a
	 * capota nem o santo-antônio (o xadrez ocupa a caçamba). Proposta do agente; nenhuma letra (a regra do dono).
	 */
	public static Pintura camburao(long cidade, boolean metropole, SplittableRandom q) {
		TipoDeCarro t = TipoDeCarro.PICAPE_DUPLA;
		int[] farda = farda(cidade, metropole, false);
		int extras = t.bit("xadrez");
		double u = q.nextDouble();
		extras |= u < 0.6 ? t.bit("xadrez_porta") : u < 0.9 ? t.bit("xadrez_porta_aberta") : 0;
		extras |= q.nextDouble() < 0.4 ? t.bit("xadrez_frestas") : 0;
		extras |= q.nextDouble() < 0.85 ? t.bit("xadrez_giroflex") : 0;
		extras |= q.nextDouble() < 0.4 ? t.bit("xadrez_farol") : 0;
		return new Pintura(tom(farda[0], q), farda[1], extras);
	}

	/**
	 * A PINTURA DA AMBULÂNCIA DE CAIXA (SA 40): o branco da ambulância de hoje com a FAIXA DA CIDADE (a mesma da ambulância de hoje); a do
	 * RESGATE DOS BOMBEIROS ('resgate'): o vermelho do bombeiro da cidade com a faixa branca (a cruz no quadrado branco é do modelo). Os acessórios
	 * são do lugar (NoHospital, NasBaias, Resgates).
	 */
	/**
	 * A PINTURA DA FROTA DOS BOMBEIROS (a frente 4C, 05/11/2026; a lista §3.2, `frota_dos_bombeiros`, EM 35: "o verde-limão (10% das cidades)"):
	 * a cor do caminhão de bombeiro da cidade (o vermelho, o vinho ou o verde-limão, pela cidade: a mesma conta do BOMBEIRO, sem gastar o sorteio
	 * dele), no tom do veículo, e a faixa da cidade (o branco ou o amarelo). Sem acessórios (o lugar liga).
	 */
	public static Pintura bombeiros(long cidade, SplittableRandom q) {
		return new Pintura(tom(pesado(BOMBEIRO, daCidade(cidade, 0xB0B0)), q), pesado(FAIXA_DO_BOMBEIRO, daCidade(cidade, 0xB0B1)), 0);
	}

	public static Pintura ambulanciaDeCaixa(long cidade, boolean resgate, SplittableRandom q) {
		if (resgate) {
			return new Pintura(tom(pesado(BOMBEIRO, daCidade(cidade, 0xB0B0)), q), tom(0xD8D6CE, q), 0);
		}
		return new Pintura(tom(pesado(AMBULANCIA, q.nextDouble()), q), pesado(FAIXA_DA_AMBULANCIA, daCidade(cidade, 0xA3B0)), 0);
	}

	/** As cores do gerador de solo: as do pátio civil (o amarelo, o branco, o laranja). */
	private static final int[] GERADOR_CIVIL = {0xC8A23A, 50, 0xD8D6CE, 30, 0xC0702C, 20};

	/**
	 * A PINTURA DO GERADOR DE SOLO (AE 31; o carrinho de partida fundido, MI 25): o amarelo, o branco e o laranja do pátio civil, ou o VERDE-OLIVA
	 * da base aérea ('militar': a família de cor da base, a mesma dos veículos dela). Os acessórios são do lugar (AtendimentoDeSolo, NaBase2C).
	 */
	public static Pintura deSolo(boolean militar, long base, SplittableRandom q) {
		if (militar) {
			int[] f = MILITAR[indiceDoPeso(FAMILIAS_DE_TERRA, daCidade(base, 0xA4_0001L))];
			return new Pintura(tom(f[0], q), -1, 0);
		}
		return new Pintura(tom(pesado(GERADOR_CIVIL, q.nextDouble()), q), -1, 0);
	}
}
