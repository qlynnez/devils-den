package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.DoubleBinaryOperator;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.GuardadoPorBytes;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * ONDE FICAM OS CARROS (M4a; o pedido do dono, 03/10/2026: "carros enferrujados e abandonados no meio
 * da estrada"). Os números são proposta do agente. Em cada trecho (rodovia, rua ou avenida), sorteado
 * uma vez pela semente do trecho e guardado:
 * - na RODOVIA, um carro a cada ~150 blocos, na faixa da direita do sentido dele (anda-se pela
 *   direita) ou meio no acostamento; e, em 10% dos lugares, um ENGARRAFAMENTO de 3 a 8 carros em
 *   fila, na mesma faixa;
 * - na RUA, um a cada ~75, estacionado junto ao meio-fio (às vezes no meio da rua);
 * - na AVENIDA, um a cada ~60, numa das duas faixas de cada lado do canteiro;
 * - 10% BATIDOS (tortos, em qualquer lugar da pista: na beira, de frente para fora; atravessados; de frente)
 *   e alguns que VIRARAM (capotados, de lado, na diagonal: Postura); na fila, às vezes um bate no da frente
 *   e os dois ficam encostados (o engavetamento);
 * - os AMASSADOS de cada um pela situação (Amassado: a física das batidas, ajuste do M4a);
 * - nenhum em cima do mobiliário das ruas (o semáforo, a placa, o abrigo: as reservas da Sinalizacao), e um
 *   ÔNIBUS parado em parte dos pontos (15% dos abrigos da metrópole, 5% das placas da vila), com a porta da
 *   frente aberta em 40%; e, em parte dos bicicletários das vilas, a bicicleta presa (Bicicletarios);
 * - o carro batido em cada poste de luz batido (NoPoste) e, nas cidades, as motos e as bicicletas nas calçadas
 *   (NaCalcada, pelo daEstrada: precisa da planta da cidade) (pedidos do dono, 07/10/2026);
 * - cada um com a sua cor desbotada, a ferrugem (sempre: pouca, média ou muita; o pedido é de carros
 *   enferrujados), os vidros (inteiros, trincados ou sem), as rodas (com pneu, só o aro ou sem roda),
 *   às vezes com uma porta aberta ou faltando ([[nada-com-cara-de-padrao]]);
 * - nunca nos trechos destruídos, nas pontas (os cruzamentos), nas praças do centro (onde a rua chega
 *   no meio da vila ou da metrópole) nem onde a estrada sobe mais de 0,75 bloco ao longo do carro.
 * Os carros dos estacionamentos e dos postos estão em Vagas. Conta pura (CarrosTest).
 */
public final class Frota {
	/**
	 * As cores dos carros comuns, como na vida real (pedido do dono, 06/10/2026), desbotadas pelo sol, com o
	 * peso de cada uma em mil: branco, prata, preto e cinza quase sempre (92%); vermelho e azul raros (6%);
	 * verde, laranja, roxo e rosa "infinitamente menos frequentes" (2%, 0,4% cada).
	 */
	static final int[] PALETA = {0xD8D6CE, 0xA9ABAD, 0x2E2F31, 0x6B6E72, 0x8E3328, 0x3F5C80, 0x556B4A, 0xB0652F, 0x5E4870, 0xB9788C};
	static final int[] PESOS = {270, 240, 230, 180, 32, 32, 4, 4, 4, 4};

	/** Uma cor comum sorteada pelos pesos (um sorteio só, como antes: a sequência dos outros sorteios não muda). */
	static int corComum(SplittableRandom r) {
		int u = r.nextInt(1000);
		for (int i = 0; i < PALETA.length; i++) {
			u -= PESOS[i];
			if (u < 0) {
				return PALETA[i];
			}
		}
		return PALETA[0];
	}
	/**
	 * Os carros de cada trecho e a cidade dona de cada rua, pela semente do trecho. Desde a B1 da rota nova (28/11/2026), LRUs por bytes,
	 * seguros entre threads (o GuardadoPorBytes das Ruínas): antes, cada mapa recomeçava inteiro ao passar de 8.192 trechos. O peso: o
	 * carro, um registro de 104 bytes e a referência na lista; a cidade, o registro e a entrada do guardado. Os orçamentos (PROPOSTA):
	 * ORCAMENTO_CARROS e ORCAMENTO_CIDADES; o doc 05, "A memória dos testes e os guardados por bytes".
	 */
	private static final GuardadoPorBytes<Long, List<Carro>> GUARDADAS = new GuardadoPorBytes<>("os carros de cada trecho",
			Frota.ORCAMENTO_CARROS, l -> 96 + 112L * l.size());
	private static final GuardadoPorBytes<Long, Cidade> CIDADES = new GuardadoPorBytes<>("a cidade de cada rua", Frota.ORCAMENTO_CIDADES,
			c -> 96);
	public static final long ORCAMENTO_CARROS = 16L << 20;
	public static final long ORCAMENTO_CIDADES = 1L << 20;

	/** Os guardados por bytes da Frota (os testes: o PesoDaFrotaTest e a soma dos orçamentos, o OrcamentoDosGuardadosTest). */
	public static List<GuardadoPorBytes<Long, ?>> guardados() {
		return List.of(GUARDADAS, CIDADES);
	}

	/** A cidade dona da rua: a semente (a pintura do ônibus, a farda da polícia) e se é uma metrópole. */
	public record Cidade(long semente, boolean metropole) {
	}

	private Frota() {
	}

	/** Esquece os carros e as cidades guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADAS.esquecer();
		CIDADES.esquecer();
	}

	/** Os carros do trecho, sorteados uma vez e guardados. */
	public static List<Carro> daEstrada(Rodovias rodovias, Trecho t) {
		return GUARDADAS.guardar(t.semente(), () -> {
			Sinalizacao sinal = rodovias.sinalizacaoDe(t);
			List<double[]> reservas = sinal != null ? sinal.reservas(t) : List.of();
			// os bloqueios policiais da rua (M4A3): as reservas deles somadas às do mobiliário; o carro sorteado ali é descartado (o sorteio
			// não muda)
			List<double[]> dosBloqueios = new ArrayList<>(rodovias.reservasDosBloqueios(t));
			// a obra parada da 4R (a vala na pista e na calçada, 10/11/2026): o carro e a moto que cairiam nela são descartados; vazio na regra de antes
			dosBloqueios.addAll(com.devilsden.ruinas.estrada.Rua4R.reservas(rodovias, t));
			// os bloqueios militares das entradas das metrópoles (16/10/2026): na rodovia, as reservas deles do mesmo jeito
			if (!t.rua() && !t.ferrovia()) {
				dosBloqueios.addAll(com.devilsden.ruinas.militar.BasesDoMundo.de(rodovias).reservas(t));
			}
			if (!dosBloqueios.isEmpty()) {
				List<double[]> juntas = new ArrayList<>(reservas);
				juntas.addAll(dosBloqueios);
				reservas = juntas;
			}
			List<Carro> carros = sortear(t, rodovias.greide(), rodovias.desgaste(), cidade(rodovias, t), reservas,
					sinal != null ? sinal.pontosDeOnibus(t) : List.of(), sinal != null ? sinal.bicicletarios(t) : List.of());
			// na cidade (07/10/2026): o batido no poste só onde o poste é da rua (NoPoste.conferir) e as motos e as bicicletas
			// nas calçadas (NaCalcada); os dois precisam das outras ruas (o bairro)
			NaCalcada.Bairro bairro = NaCalcada.bairro(rodovias, t);
			NoPoste.conferir(t, bairro, carros, rodovias.desgaste());
			NaCalcada.estacionar(t, rodovias.greide(), rodovias.desgaste(), cidade(rodovias, t), bairro, reservas, carros);
			// a ferrovia (M4A1a): as reservas da cancela já vêm nas da rodovia; aqui sai quem ficaria em cima da via (menos o de
			// rodas no asfalto, na passagem de nível) e o batido no poste que não nasce (NoTrilho)
			if (!t.rua()) {
				NoTrilho.conferir(t, rodovias.greide(), rodovias.ferroviaNoChao().passagens(t), carros);
				// o batido no poste que a rede da rodovia apaga no mundo: o bloqueio militar, o alcance de um sítio (a costura da integração da
				// onda 1, 17/10/2026: a frente 1E deixou o NoPoste.semPosteNoMundo pronto; o carro ficaria batido no nada)
				NoPoste.semPosteNoMundo(rodovias, t, carros);
			}
			return carros;
		});
	}

	/**
	 * A cidade dona da rua (a vila ou a metrópole cuja planta tem a rua), achada uma vez e guardada; null na
	 * rodovia. A rua se acha na planta pela semente (o temARua: a planta refeita tem ruas novas).
	 */
	public static Cidade cidade(Rodovias rodovias, Trecho t) {
		if (!t.rua()) {
			return null;
		}
		return CIDADES.guardar(t.semente(), () -> {
			int x = t.a().x();
			int z = t.a().z();
			for (Planta p : rodovias.plantasPerto(x, z, x, z)) {
				if (p instanceof PlantaDaMetropole m && temARua(m.ruas(), t)) {
					return new Cidade(m.metropole().semente(), true);
				}
				if (p instanceof PlantaDaVila v && temARua(v.ruas(), t)) {
					return new Cidade(v.vila().semente(), false);
				}
			}
			return new Cidade(t.semente(), false);
		});
	}

	/**
	 * A planta tem a rua? PELA SEMENTE (a revisão da B1, 28/11/2026): a planta que sai do guardado e volta refeita tem ruas NOVAS (o Trecho é
	 * um registro com double[], e o equals compara a referência), e a rua velha que outro guardado ainda segura (o Bloqueio.t, o
	 * Barricada.t, a fita da 4R) deixava de achar a cidade, e a resposta errada ficava no guardado pela semente (o RuaVelhaDoBloqueioTest).
	 * Hoje toda rua da planta é o mesmo objeto, e a resposta pela semente é a mesma da identidade.
	 */
	static boolean temARua(List<Trecho> ruas, Trecho t) {
		long semente = t.semente();
		for (Trecho r : ruas) {
			if (r == t || r.semente() == semente) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Os carros cujo meio fica no retângulo [x0, x1] × [z0, z1] (alargado do alcance de um veículo, o ônibus
	 * inclusive). Da rodovia que termina numa metrópole, só os do pedaço de pé (Rodovias.faixaConstruida).
	 */
	public static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> perto = new ArrayList<>();
		for (Trecho t : rodovias.trechosPerto(x0, z0, x1, z1)) {
			double[] dePe = rodovias.faixaConstruida(t, x0, z0, x1, z1);
			for (Carro c : daEstrada(rodovias, t)) {
				int a = TipoDeCarro.ALCANCE_DA_RUA;
				if (c.x() < x0 - a || c.x() > x1 + a + 1 || c.z() < z0 - a || c.z() > z1 + a + 1) {
					continue;
				}
				if (dePe != null) {
					double s = Povoados.posicao(t, c.x(), c.z()).estacao();
					if (s < dePe[0] || s > dePe[1]) {
						continue;
					}
				}
				perto.add(c);
			}
		}
		return perto;
	}

	/** Os carros do trecho sem a cidade (os testes: a rua de uma vila qualquer). */
	static List<Carro> sortear(Trecho t, Greide greide, Desgaste desgaste) {
		return sortear(t, greide, desgaste, t.rua() ? new Cidade(t.semente(), false) : null);
	}

	static List<Carro> sortear(Trecho t, Greide greide, Desgaste desgaste, Cidade cidade) {
		return sortear(t, greide, desgaste, cidade, List.of(), List.of());
	}

	/**
	 * Os carros do trecho: os sorteados ao longo dele, menos os que encostariam no mobiliário ('reservas': {estação
	 * de, até, lado de, até}), mais o ônibus de parte dos pontos ('pontos').
	 */
	static List<Carro> sortear(Trecho t, Greide greide, Desgaste desgaste, Cidade cidade, List<double[]> reservas, List<Sinalizacao.Ponto> pontos) {
		List<Carro> carros = sortearNoTrecho(t, greide, desgaste, cidade);
		if (!reservas.isEmpty()) {
			carros.removeIf(c -> encosta(c, t, reservas));
		}
		for (Sinalizacao.Ponto ponto : pontos) {
			Carro onibus = noPonto(t, greide, desgaste, cidade, ponto);
			// o abrigo e a placa do próprio ponto ficam ao lado do ônibus, de propósito: só as outras reservas contam
			List<double[]> outras = new ArrayList<>();
			for (double[] r : reservas) {
				if (r[1] < ponto.estacao() - 1 || r[0] > ponto.estacao() + ponto.comprimento() + 1 || Math.signum(r[2] + r[3]) != ponto.lado()) {
					outras.add(r);
				}
			}
			if (onibus == null || encosta(onibus, t, outras)) {
				continue;
			}
			// os carros do mesmo lado perto do ônibus saem (o ônibus parou no ponto, ninguém em cima dele)
			Povoados.Posicao p = Povoados.posicao(t, onibus.x(), onibus.z());
			carros.removeIf(c -> {
				Povoados.Posicao q = Povoados.posicao(t, c.x(), c.z());
				return Math.signum(q.lado()) == Math.signum(p.lado()) && Math.abs(q.estacao() - p.estacao()) < 8;
			});
			carros.add(onibus);
		}
		// o carro batido em cada poste de luz batido (07/10/2026): NoPoste
		NoPoste.bater(t, greide, desgaste, cidade, reservas, carros);
		return carros;
	}

	/**
	 * Os carros do trecho com as bicicletas presas nos bicicletários dele (Bicicletarios: cada uma ignora a reserva do
	 * próprio bicicletário; os outros veículos já desviaram dele, pelas reservas).
	 */
	static List<Carro> sortear(Trecho t, Greide greide, Desgaste desgaste, Cidade cidade, List<double[]> reservas, List<Sinalizacao.Ponto> pontos,
			List<Sinalizacao.Bicicletario> bicicletarios) {
		List<Carro> carros = sortear(t, greide, desgaste, cidade, reservas, pontos);
		if (!bicicletarios.isEmpty()) {
			carros.addAll(Bicicletarios.doTrecho(t, greide, desgaste, cidade, bicicletarios, reservas, carros));
		}
		return carros;
	}

	/**
	 * O ônibus parado no ponto (num sorteio à parte, pela semente do trecho e pela estação do ponto): no meio do
	 * ponto, na faixa do meio-fio do lado dele, no sentido do trânsito daquele lado; a porta da frente aberta em
	 * 40%. Null se este ponto não tem ônibus ou se ali não serve.
	 */
	private static Carro noPonto(Trecho t, Greide greide, Desgaste desgaste, Cidade cidade, Sinalizacao.Ponto ponto) {
		SplittableRandom rb = new SplittableRandom(Povoados.mistura(t.semente() ^ 0xCA77_0007L ^ Double.doubleToLongBits(ponto.estacao())));
		if (rb.nextDouble() >= (ponto.abrigo() ? 0.15 : 0.05)) {
			return null;
		}
		boolean abertaNaFrente = rb.nextDouble() < 0.4;
		Sorteio so = sorteio(rb, 0, false);
		so = new Sorteio(so.cor(), so.cor2(), so.ferrugem(), so.vidro(), so.rodas(), abertaNaFrente ? 1 : -1, -1, so.extras(), false, so.giro(),
				so.semente());
		TipoDeCarro onibus = TipoDeCarro.ONIBUS;
		Via via = t.via();
		double lado = ponto.lado() * Math.min(via.meiaPista - 1, via.meiaPista - onibus.largura / 32.0 - 0.05);
		double s = ponto.estacao() + ponto.comprimento() / 2.0;
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA
				: cidade != null && cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		// o ônibus fica no ponto: anda no máximo 1 bloco procurando onde assentar
		return carroCom(t, greide, desgaste, so, onibus, s, lado, ponto.lado(), false, 0, lugar, cidade, 0, 1);
	}

	/** O carro encosta (com 0,3 de folga) num retângulo reservado do trecho ({estação de, até, lado de, até})? */
	static boolean encosta(Carro c, Trecho t, List<double[]> reservas) {
		if (reservas.isEmpty()) {
			return false;
		}
		Postura.Matriz m = Postura.matriz(c);
		double s0 = Double.MAX_VALUE;
		double s1 = -Double.MAX_VALUE;
		double l0 = Double.MAX_VALUE;
		double l1 = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 4; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[1], k[(i & 2) == 0 ? 2 : 5]);
				Povoados.Posicao p = Povoados.posicao(t, c.x() + w[0], c.z() + w[2]);
				s0 = Math.min(s0, p.estacao());
				s1 = Math.max(s1, p.estacao());
				l0 = Math.min(l0, p.lado());
				l1 = Math.max(l1, p.lado());
			}
		}
		for (double[] r : reservas) {
			if (s0 < r[1] + 0.3 && s1 > r[0] - 0.3 && l0 < r[3] + 0.3 && l1 > r[2] - 0.3) {
				return true;
			}
		}
		return false;
	}

	private static List<Carro> sortearNoTrecho(Trecho t, Greide greide, Desgaste desgaste, Cidade cidade) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(t.semente() ^ 0xCA77_0001L));
		Via via = t.via();
		Mistura.Lugar lugar = switch (via) {
			case RODOVIA -> Mistura.Lugar.RODOVIA;
			case AVENIDA -> Mistura.Lugar.AVENIDA;
			case RUA -> cidade != null && cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
			// o trilho (M4A1a) nunca chega aqui: o Rodovias.trechosPerto só devolve estradas
			case FERROVIA -> throw new IllegalArgumentException("trilho não tem carro");
		};
		double comprimento = t.comprimento();
		double espaco = switch (via) {
			case RODOVIA -> 150;
			case AVENIDA -> 60;
			case RUA -> 75;
			case FERROVIA -> throw new IllegalArgumentException("trilho não tem carro");
		};
		double margemA = margem(t.a(), via);
		double margemB = margem(t.b(), via);
		List<Carro> carros = new ArrayList<>();
		double s = margemA + r.nextDouble() * espaco * 0.6;
		while (s < comprimento - margemB) {
			if (via == Via.RODOVIA && r.nextDouble() < 0.1) {
				s = fila(t, greide, desgaste, r, s, comprimento - margemB, carros, cidade);
				s += espaco * (0.5 + r.nextDouble());
				continue;
			}
			TipoDeCarro tipo = Mistura.sortear(lugar, r.nextDouble());
			boolean batido = r.nextDouble() < 0.1;
			int sentido = r.nextBoolean() ? 1 : -1;
			double lado = switch (via) {
				// meio no acostamento ou na faixa; na rua, junto ao meio-fio ou no meio: o veículo largo (o ônibus, o
				// caminhão) mais para dentro, sem passar do acostamento nem subir na calçada
				case RODOVIA -> r.nextDouble() < 0.25 ? sentido * Math.min(3.4, via.borda - tipo.largura / 32.0 - 0.1)
						: sentido * (1.75 + (r.nextDouble() - 0.5) * 0.5);
				case RUA -> r.nextDouble() < 0.15 ? sentido * 0.6 : sentido * Math.min(1.55, via.meiaPista - tipo.largura / 32.0 + 0.05);
				// a faixa de dentro ou a de fora; o veículo largo não passa do canteiro nem do meio-fio
				case AVENIDA -> sentido * (r.nextBoolean() ? Math.max(2.6, Estrada.CANTEIRO + tipo.largura / 32.0 + 0.1)
						: Math.min(4.4, via.meiaPista - tipo.largura / 32.0 - 0.1));
				case FERROVIA -> throw new IllegalArgumentException("trilho não tem carro");
			};
			if (batido) {
				double u = r.nextDouble() * 2 - 1;
				// na avenida, de um lado do canteiro ou do outro (⛑ 06/10/2026, a revisão: 1/3 dos batidos da avenida
				// ficava com o meio em cima do canteiro)
				lado = via == Via.AVENIDA ? Math.signum(u) * (2.1 + Math.abs(u) * 2.4) : u * (via.meiaPista - 1);
			}
			Carro c = carro(t, greide, desgaste, r, tipo, s, lado, sentido, batido, 0, lugar, cidade);
			if (c != null) {
				carros.add(c);
			}
			// a moto e a bicicleta ocupam meia vaga: o número de carros de quatro rodas não cai
			boolean duas = tipo.categoria.duasRodas();
			s += Math.max(tipo.comprimento / 16.0 + (duas ? 1 : 2), espaco * (duas ? 0.15 + 0.7 * r.nextDouble() : 0.3 + 1.4 * r.nextDouble()));
		}
		return carros;
	}

	/**
	 * O ENGARRAFAMENTO: de 3 a 8 carros em fila, na mesma faixa, a partir da estação s; devolve a estação onde a
	 * fila acaba. Entre dois carros, de 1,2 a 3,7 blocos, contados do fim de um ao começo do outro (o comprimento
	 * de cada um conta: o ônibus atrás do hatch não se sobrepõe). Num sorteio à parte, um par bate (8%; 35% se o
	 * par de antes bateu: o engavetamento): a frente do de trás amassa a traseira do da frente, e os dois ficam
	 * encostados (Amassado.engavetamento).
	 */
	private static double fila(Trecho t, Greide greide, Desgaste desgaste, SplittableRandom r, double s, double ate, List<Carro> carros,
			Cidade cidade) {
		int n = 3 + r.nextInt(6);
		int sentido = r.nextBoolean() ? 1 : -1;
		double fim = s;
		Carro anterior = null;
		int iAnterior = -1;
		boolean bateuAntes = false;
		for (int k = 0; k < n; k++) {
			TipoDeCarro tipo = Mistura.sortear(Mistura.Lugar.FILA, r.nextDouble());
			double si = fim + tipo.comprimento / 32.0;
			if (si >= ate) {
				break;
			}
			double lado = sentido * (1.75 + (r.nextDouble() - 0.5) * 0.4);
			Sorteio so = sorteio(r, chanceDeVirar(Via.RODOVIA, false, n) * fatorDeVirar(tipo), false);
			double folga = 1.2 + r.nextDouble() * 2.5;
			int[] batida = null;
			if (anterior != null && anterior.deRodas() && !so.virou() && !tipo.categoria.duasRodas() && !anterior.tipo().categoria.duasRodas()) {
				SplittableRandom rb = new SplittableRandom(Povoados.mistura(t.semente() ^ 0xCA77_0006L ^ Double.doubleToLongBits(s) ^ (k * 0x9E37_79B9L)));
				if (rb.nextDouble() < (bateuAntes ? 0.35 : 0.08)) {
					// com o sentido +1, o anterior (a estação menor) está atrás: a frente dele bate na traseira deste
					batida = Amassado.engavetamento(rb, sentido > 0 ? anterior.tipo() : tipo, sentido > 0 ? tipo : anterior.tipo());
				}
			}
			Carro c;
			if (batida == null) {
				// na fila, anda no máximo 1 bloco (o vão até o vizinho é de 1,2 ou mais)
				c = carroCom(t, greide, desgaste, so, tipo, si, lado, sentido, false, n, Mistura.Lugar.FILA, cidade, 0, 1);
			} else {
				int frente = Amassado.com(0, Amassado.Zona.FRENTE, batida[0]) | Amassado.ENCOSTADO;
				int traseira = Amassado.com(0, Amassado.Zona.TRASEIRA, batida[1]) | Amassado.ENCOSTADO;
				c = carroCom(t, greide, desgaste, so, tipo, si, lado, sentido, false, n, Mistura.Lugar.FILA, cidade, sentido > 0 ? traseira : frente, 0);
				if (c != null) {
					Carro a = anterior.comAmassado(juntar(anterior.amassado(), sentido > 0 ? frente : traseira));
					a = assentarNaPista(Amassado.coerente(a, new SplittableRandom(Povoados.mistura(a.semente() ^ 0xA3A5_5AD1L))), t, greide, desgaste);
					carros.set(iAnterior, a);
					c = encostar(c, a, t, greide, desgaste);
				}
			}
			if (c != null) {
				carros.add(c);
				anterior = c;
				iAnterior = carros.size() - 1;
				bateuAntes = batida != null;
				// o carro pode ter andado até 1 bloco procurando onde assentar: a fila continua de onde ele ficou
				si = Math.max(si, Povoados.posicao(t, c.x(), c.z()).estacao());
			} else {
				anterior = null;
				bateuAntes = false;
			}
			fim = si + tipo.comprimento / 32.0 + folga;
		}
		return fim;
	}

	/**
	 * Encosta o carro 'c' no 'anterior' (a estação menor), ao longo da estrada: o que os volumes (já com o
	 * recuo dos amassados e o giro de cada um) deixam entre eles fica em 0,03 bloco.
	 */
	private static Carro encostar(Carro c, Carro anterior, Trecho t, Greide greide, Desgaste desgaste) {
		double[] dir = Povoados.direcaoNaEstacao(t, Povoados.posicao(t, c.x(), c.z()).estacao());
		double vao = alcance(c, dir)[0] - alcance(anterior, dir)[1];
		double anda = 0.03 - vao;
		return assentarNaPista(c.comLugar(c.x() + dir[0] * anda, c.z() + dir[1] * anda, c.chao()), t, greide, desgaste);
	}

	/** O menor e o maior alcance do volume do carro na direção (x, z) do mundo. */
	static double[] alcance(Carro c, double[] dir) {
		Postura.Matriz m = Postura.matriz(c);
		double menor = Double.MAX_VALUE;
		double maior = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				double p = (c.x() + w[0]) * dir[0] + (c.z() + w[2]) * dir[1];
				menor = Math.min(menor, p);
				maior = Math.max(maior, p);
			}
		}
		return new double[] {menor, maior};
	}

	/** O topo do asfalto onde o greide é 'h': o bloco inteiro, ou a laje se a fração passa de meio (a regra da Estrada). */
	static double degrau(double h) {
		return Math.floor(h) + 1 + (h - Math.floor(h) >= 0.5 ? 0.5 : 0);
	}

	/** Na ponta da rua que chega no centro da vila ou da metrópole, a praça cobre a pista: os carros ficam antes dela. */
	private static double margem(Povoados.Povoado no, Via via) {
		if (via == Via.RODOVIA) {
			return 40;
		}
		return switch (no.tipo()) {
			case METROPOLE -> PlantaDaMetropole.PRACA * Math.sqrt(2) + 4;
			case VILA -> PlantaDaVila.PRACA * Math.sqrt(2) + 4;
			default -> 9;
		};
	}

	/**
	 * Como o carro está, sorteado antes do lugar (a sequência do sorteio não muda se o carro não couber). A cor 2
	 * e os acessórios (os veículos que têm) saem do tipo, depois.
	 */
	record Sorteio(int cor, int cor2, int ferrugem, int vidro, int rodas, int portaAberta, int portaFaltando, int extras, boolean virou, double giro,
			long semente) {
		Carro em(TipoDeCarro tipo, double x, double z, double chao, float rumo, float inclinacao, float rolagem, Postura.Apoio apoio, int amassado,
				int fila) {
			return new Carro(tipo, x, z, chao, rumo, inclinacao, rolagem, apoio, this.cor, this.cor2, this.ferrugem, this.vidro, this.rodas,
					this.portaAberta, this.portaFaltando, amassado, this.extras, fila, this.semente);
		}

		/**
		 * O sorteio ajustado ao tipo: a pintura (Pinturas, num sorteio à parte), as portas que ele não tem (a moto
		 * só abre o banco; a bicicleta, nada), as rodas da moto (o aro, nunca sem roda) e da bicicleta (sempre).
		 */
		Sorteio doTipo(TipoDeCarro t, Mistura.Lugar lugar, Cidade cidade, long semDono) {
			SplittableRandom qp = new SplittableRandom(Povoados.mistura(this.semente ^ 0x7147_0001L));
			Pinturas.Pintura p = Pinturas.de(t, lugar, cidade != null ? cidade.semente() : semDono, cidade != null && cidade.metropole(), qp);
			int aberta = this.portaAberta >= 0 && (t.portas >> this.portaAberta & 1) != 0 ? this.portaAberta : -1;
			// o banco da moto aberto atravessaria o baú
			if (aberta == 2 && (p.extras() & t.bit("bau")) != 0) {
				aberta = -1;
			}
			int faltando = this.portaFaltando >= 0 && (t.portas >> this.portaFaltando & 1) != 0 ? this.portaFaltando : -1;
			int r = t.categoria == TipoDeCarro.Categoria.BICICLETA ? 0 : t.categoria == TipoDeCarro.Categoria.MOTO ? Math.min(1, this.rodas) : this.rodas;
			return new Sorteio(p.cor(), p.cor2(), this.ferrugem, this.vidro, r, aberta, faltando, p.extras(), this.virou, this.giro, this.semente);
		}
	}

	/**
	 * Um veículo já sorteado parado na pista (o da frente do prédio: NaFrente), sem batida: a pose, os amassados de
	 * parado e o assento, como os da Frota.
	 */
	static Carro naPista(Trecho t, Greide greide, Desgaste desgaste, Sorteio sorteio, TipoDeCarro tipo, double s, double lado, int sentido,
			Mistura.Lugar lugar, Cidade cidade) {
		return carroCom(t, greide, desgaste, sorteio, tipo, s, lado, sentido, false, 0, lugar, cidade, 0, 1.5);
	}

	/** O veículo comprido (o ônibus, o caminhão) vira menos: o centro de massa baixo e o peso. */
	static double fatorDeVirar(TipoDeCarro t) {
		return t.comprido() ? 0.4 : 1;
	}

	/** O estado de um carro: a cor, a ferrugem (sempre alguma), os vidros, as rodas, as portas e se virou. */
	static Sorteio sorteio(SplittableRandom r, double chanceDeVirar, boolean batido) {
		int cor = corComum(r);
		double uf = r.nextDouble();
		int ferrugem = uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
		double uv = r.nextDouble();
		int vidro = uv < 0.35 ? 0 : uv < 0.75 ? 1 : 2;
		double ur = r.nextDouble();
		int rodas = ur < 0.7 ? 0 : ur < 0.85 ? 1 : 2;
		double ua = r.nextDouble();
		int portaAberta = ua < 0.04 ? 0 : ua < 0.08 ? 1 : ua < 0.12 ? 2 : -1;
		double ux = r.nextDouble();
		int portaFaltando = ux < 0.04 ? 0 : ux < 0.08 ? 1 : -1;
		if (portaFaltando == portaAberta) {
			portaAberta = -1;
		}
		boolean virou = r.nextDouble() < chanceDeVirar;
		double giro = batido ? r.nextDouble() * 360 : (r.nextDouble() - 0.5) * 10;
		return new Sorteio(cor, -1, ferrugem, vidro, rodas, portaAberta, portaFaltando, 0, virou, giro, r.nextLong());
	}

	/**
	 * A chance de virar (proposta do agente, ajuste do M4a): o batido 25%; na rodovia, o sozinho 5% e o do
	 * engarrafamento 3%; na rua e na avenida, 2%.
	 */
	static double chanceDeVirar(Via via, boolean batido, int fila) {
		if (batido) {
			return 0.25;
		}
		if (via == Via.RODOVIA) {
			return fila > 0 ? 0.03 : 0.05;
		}
		return 0.02;
	}

	/** Um carro na estação s, a lado blocos do meio (do lado da normal), virado para sentido; null se ali não serve. */
	private static Carro carro(Trecho t, Greide greide, Desgaste desgaste, SplittableRandom r, TipoDeCarro tipo, double s, double lado, int sentido,
			boolean batido, int fila, Mistura.Lugar lugar, Cidade cidade) {
		// todos os sorteios antes de conferir o lugar: a sequência não muda se este carro sair
		Sorteio sorteio = sorteio(r, chanceDeVirar(t.via(), batido, fila) * fatorDeVirar(tipo), batido);
		return carroCom(t, greide, desgaste, sorteio, tipo, s, lado, sentido, batido, fila, lugar, cidade, 0);
	}

	/**
	 * O carro já sorteado, no lugar: o giro (o do batido na beira é refeito, de frente para fora), a pose, a
	 * inclinação e a rolagem da rua, os amassados (num sorteio à parte, pela situação e pela pose; 'amassadoDado',
	 * o da batida da fila, por cima), as coerências (a porta emperrada, o vidro) e o assento no chão.
	 */
	private static Carro carroCom(Trecho t, Greide greide, Desgaste desgaste, Sorteio sorteio, TipoDeCarro tipo, double s, double lado, int sentido,
			boolean batido, int fila, Mistura.Lugar lugar, Cidade cidade, int amassadoDado) {
		return carroCom(t, greide, desgaste, sorteio, tipo, s, lado, sentido, batido, fila, lugar, cidade, amassadoDado, DESLIZE);
	}

	/** Até onde (blocos, para a frente e para trás ao longo da rua) o veículo anda procurando um lugar onde assente nas rodas. */
	static final double DESLIZE = 3;
	/** A roda que fica mais do que isto (blocos) acima do asfalto, depois de assentado, pede outro lugar. */
	static final double FOLGA_MAXIMA = 0.1;
	/** Sem um lugar com a folga até FOLGA_MAXIMA, o de menor folga serve se ela for até isto (3 px); senão, nenhum. */
	static final double FOLGA_TOLERAVEL = 0.2;

	/**
	 * O carro, num lugar onde ele assenta nas rodas (⛑ 07/10/2026, o ônibus que "parece estar levitando"): na estação s
	 * ou, se ali alguma roda fica no ar (o degrau debaixo da ponta, o degrau entre as rodas de um lado e do outro), andando
	 * de meio em meio bloco até 'deslize' para a frente ou para trás, sem sair das margens do trecho. Se nenhum serve, o
	 * de menor folga, se ela for até FOLGA_TOLERAVEL; senão, ali não fica veículo (com 'deslize' 0, o da batida da fila,
	 * fica o de menor folga). A ordem da busca é fixa: o mesmo trecho dá os mesmos carros.
	 */
	private static Carro carroCom(Trecho t, Greide greide, Desgaste desgaste, Sorteio sorteio, TipoDeCarro tipo, double s, double lado, int sentido,
			boolean batido, int fila, Mistura.Lugar lugar, Cidade cidade, int amassadoDado, double deslize) {
		Carro melhor = null;
		double menor = Double.MAX_VALUE;
		double de = margem(t.a(), t.via());
		double ate = t.comprimento() - margem(t.b(), t.via());
		for (int k = 0; k <= 2 * (int) Math.round(deslize * 2); k++) {
			double d = (k + 1) / 2 * 0.5 * (k % 2 == 0 ? 1 : -1);
			if (k == 0) {
				d = 0;
			}
			double si = s + d;
			if (k > 0 && (si < de || si > ate)) {
				continue;
			}
			Carro c = carroEm(t, greide, desgaste, sorteio, tipo, si, lado, sentido, batido, fila, lugar, cidade, amassadoDado);
			if (c == null) {
				if (k == 0) {
					return null;
				}
				continue;
			}
			double folga = folgaDasRodas(c, t, greide, desgaste);
			if (folga <= FOLGA_MAXIMA) {
				return c;
			}
			if (folga < menor) {
				menor = folga;
				melhor = c;
			}
		}
		return deslize > 0 && menor > FOLGA_TOLERAVEL ? null : melhor;
	}

	/** O carro na estação s (carroCom sem a busca), ou null se ali não serve. */
	private static Carro carroEm(Trecho t, Greide greide, Desgaste desgaste, Sorteio sorteio, TipoDeCarro tipo, double s, double lado, int sentido,
			boolean batido, int fila, Mistura.Lugar lugar, Cidade cidade, int amassadoDado) {
		sorteio = sorteio.doTipo(tipo, lugar, cidade, t.semente());
		double giro = sorteio.giro();
		if (!batido && tipo.comprido()) {
			// o comprido parado fica quase paralelo à rua (±1,5 grau): torto como o carro (±5), as rodas de trás do ônibus
			// subiam no meio-fio (⛑ 07/10/2026, o check-up do ônibus)
			giro *= 0.3;
		}
		if (batido && tipo.comprido()) {
			// o comprido batido gira pouco (atravessado numa rua, o ônibus entraria nas casas): ±25 graus, ±35 na rodovia
			giro = ((((giro % 360) + 360) % 360) / 180 - 1) * (t.via() == Via.RODOVIA ? 35 : 25);
		}
		if (desgaste.destruido(t, s)) {
			return null;
		}
		double meio = tipo.comprimento / 32.0;
		double hF = greide.altura(t, Math.max(0, Math.min(t.comprimento(), s + sentido * meio)));
		double hT = greide.altura(t, Math.max(0, Math.min(t.comprimento(), s - sentido * meio)));
		// o mesmo ângulo de subida para todos (o ônibus comprido também fica na rua inclinada)
		if (Math.abs(hF - hT) > Math.max(0.75, 0.2 * 2 * meio)) {
			return null;
		}
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		// a situação do batido (os amassados, num sorteio à parte: o principal não muda)
		SplittableRandom q = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xA3A5_5AD0L));
		Amassado.Situacao situacao = Amassado.Situacao.PARADO;
		boolean direita = false;
		if (batido) {
			int ladoDaBeira = lado >= 0 ? 1 : -1;
			if (Math.abs(lado) > t.via().meiaPista - 1.5) {
				// na beira: de frente para fora, de 20 a 60 graus (o giro já sorteado escolhe o ângulo); a beira fica à
				// direita do carro se ele anda no sentido do lado dela, e girar o rumo para mais vira para a direita
				situacao = Amassado.Situacao.BEIRA;
				direita = ladoDaBeira == sentido;
				double alfa = 20 + (tipo.comprido() ? 15 : 40) * Math.abs(giro % 360) / 360;
				giro = direita ? alfa : -alfa;
			} else {
				double rel = ((giro % 360) + 360) % 360;
				situacao = rel >= 50 && rel <= 130 || rel >= 230 && rel <= 310 ? Amassado.Situacao.ATRAVESSADO : Amassado.Situacao.DE_FRENTE;
			}
		}
		float rumo = (float) (Math.toDegrees(Math.atan2(-dir[0] * sentido, dir[1] * sentido)) + giro);
		if (situacao == Amassado.Situacao.ATRAVESSADO) {
			// levou a batida o lado virado para quem vinha atrás (de -d, d o sentido da faixa): a direita é (-cos, -sen)
			double dx = dir[0] * sentido;
			double dz = dir[1] * sentido;
			direita = Math.cos(Math.toRadians(rumo)) * dx + Math.sin(Math.toRadians(rumo)) * dz > 0;
		}
		// o lado direito do carro, (-cos rumo, -sen rumo), aponta para fora da pista (o lado do carro, pela normal)?
		int fora = lado >= 0 ? 1 : -1;
		boolean direitaParaFora = -Math.cos(Math.toRadians(rumo)) * -dir[1] * fora - Math.sin(Math.toRadians(rumo)) * dir[0] * fora > 0;
		// a pose (de rodas, capotado, de lado, na diagonal), num sorteio à parte: o principal não muda
		Pose pose = pose(t, greide, desgaste, tipo, s, lado, direitaParaFora, sorteio);
		// de teto para baixo, os acessórios do teto (o giroflex, o ar) foram arrancados
		if (Math.abs(pose.rolagem) >= 105 && tipo.extrasDoTeto != 0) {
			sorteio = new Sorteio(sorteio.cor(), sorteio.cor2(), sorteio.ferrugem(), sorteio.vidro(), sorteio.rodas(), sorteio.portaAberta(),
					sorteio.portaFaltando(), sorteio.extras() & ~tipo.extrasDoTeto, sorteio.virou(), sorteio.giro(), sorteio.semente());
		}
		// a normal é (-dirZ, dirX); do lado positivo dela, anda-se no sentido da estrada (pela direita)
		double x = p[0] - dir[1] * pose.lado;
		double z = p[1] + dir[0] * pose.lado;
		// a inclinação é a da rua ao longo do próprio carro, e o carro torto (o batido) rola o tanto da subida
		// que fica de lado para ele (⛑ 06/10/2026, o dono: na subida o carro parecia "invertido, levitando").
		// A direita do carro, (-cos rumo, -sen rumo), sobe -sobe·sen(giro) por bloco; a rolagem positiva DESCE a
		// direita (Postura): a da rua é +atan(sobe·sen giro) (⛑ 06/10/2026, a revisão: o sinal estava trocado, e o
		// batido na subida ficava com uma roda no ar)
		double sobe = (hF - hT) / (2 * meio);
		double g = Math.toRadians(giro);
		float inclinacao = (float) Math.toDegrees(Math.atan(sobe * Math.cos(g)));
		float rolagemDaRua = (float) Math.toDegrees(Math.atan(sobe * Math.sin(g) * Math.cos(Math.toRadians(inclinacao))));
		float rolagem = graus(pose.rolagem + rolagemDaRua);
		int amassado = Amassado.daPostura(Amassado.sortear(situacao, q, direita), rolagem, pose.apoio, q);
		amassado = juntar(amassado, amassadoDado);
		double nominal = degrau(greide.altura(t, s));
		Carro c = Amassado.coerente(sorteio.em(tipo, x, z, nominal, rumo, inclinacao, rolagem, pose.apoio, amassado, fila), q);
		return assentarNaPista(c, t, greide, desgaste);
	}

	/** O assento na pista: de rodas, nas quatro rodas (apoiarNasRodas); virado, pelo volume (o barranco, se for o caso). */
	static Carro assentarNaPista(Carro c, Trecho t, Greide greide, Desgaste desgaste) {
		if (temSuspensao(c)) {
			return apoiarNasRodas(c, t, greide, desgaste);
		}
		return assentar(c, t, greide, c.apoio() == Postura.Apoio.TALUDE || c.apoio() == Postura.Apoio.CORTE);
	}

	/**
	 * O veículo de quatro rodas (ou mais) de rodas no chão: apoia nas rodas, ou, sem elas, nos cantos da lataria
	 * (apoiarNasRodas). A moto e a bicicleta, não (o descanso, a manopla).
	 */
	static boolean temSuspensao(Carro c) {
		return c.deRodas() && c.apoio() == Postura.Apoio.CHAO && !c.tipo().categoria.duasRodas();
	}

	/** O ponto de apoio da roda fica um pouco para dentro da lateral (o meio do pneu), em blocos. */
	static final double RODA_PARA_DENTRO = 0.12;
	/** O canto da lataria do veículo sem rodas fica um pouco para dentro das pontas (blocos). */
	private static final double CANTO_PARA_DENTRO = 0.15;
	/**
	 * A rolagem da suspensão não passa disto (graus): o carro de rodas continua de rodas (Postura.Jeito). Meio na pista
	 * de laje e meio no acostamento de bloco inteiro, ele rola ~18 graus.
	 */
	private static final double ROLAGEM_MAXIMA = 19;

	/** O veículo sem rodas que fica na lataria (o carro; o caminhão fica nos cubos dos eixos: TipoDeCarro.semRodas). */
	static boolean naLataria(Carro c) {
		return c.rodas() == 2 && c.tipo().semRodas < 4;
	}

	/** O passo (blocos) dos pontos de baixo da lataria do veículo sem rodas, ao longo de cada lado. */
	private static final double PASSO_DA_LATARIA = 0.5;
	/**
	 * A lataria pode entrar até isto (blocos) no degrau debaixo dela antes de o veículo subir: 3 px, embaixo do carro (a
	 * quina da laje da pista entre as rodas do carro meio no acostamento), não se vê.
	 */
	private static final double LATARIA_ENTRA = 3 / 16.0;

	/**
	 * Os pontos onde o veículo encosta no chão, no modelo (blocos; {x, y, z}): as quatro rodas (o meio do pneu, embaixo,
	 * nos eixos; o caminhão sem rodas, os cubos dos eixos) ou, o carro sem rodas, os quatro cantos de baixo da lataria (os
	 * primeiros) e pontos ao longo de cada lado, a cada PASSO_DA_LATARIA (a lataria no chão encosta na quina do degrau).
	 */
	private static double[][] contatos(Carro c) {
		TipoDeCarro tipo = c.tipo();
		double b0 = tipo.fundo(c.rodas()) / 16.0;
		if (naLataria(c)) {
			double w = tipo.largura / 32.0 - CANTO_PARA_DENTRO;
			double frente = Double.MAX_VALUE;
			double tras = -Double.MAX_VALUE;
			for (double[] k : tipo.caixas(c.rodas(), c.amassado(), c.extras())) {
				frente = Math.min(frente, k[2]);
				tras = Math.max(tras, k[5]);
			}
			frente += CANTO_PARA_DENTRO;
			tras -= CANTO_PARA_DENTRO;
			int n = (int) Math.ceil((tras - frente) / PASSO_DA_LATARIA);
			List<double[]> pontos = new ArrayList<>(List.of(new double[] {-w, b0, frente}, new double[] {w, b0, frente}, new double[] {-w, b0, tras},
					new double[] {w, b0, tras}));
			for (int i = 1; i < n; i++) {
				double z = frente + (tras - frente) * i / n;
				pontos.add(new double[] {-w, b0, z});
				pontos.add(new double[] {w, b0, z});
			}
			return pontos.toArray(new double[0][]);
		}
		double w = tipo.largura / 32.0 - RODA_PARA_DENTRO;
		double zf = tipo.eixoFrente / 16.0;
		double zt = tipo.eixoTras / 16.0;
		return new double[][] {{-w, b0, zf}, {w, b0, zf}, {-w, b0, zt}, {w, b0, zt}};
	}

	/**
	 * O topo do que fica debaixo de cada ponto de contato. A coluna sai da posição do veículo sem a inclinação nem a
	 * rolagem (só o rumo): assentar de novo dá o mesmo resultado. NaN onde não há nada da estrada.
	 */
	private static double[] apoiosDosContatos(Carro c, double[][] contatos, Trecho t, Greide greide, Desgaste desgaste) {
		return apoiosDosContatos(c, contatos, (x, z) -> apoioDaRoda(t, greide, desgaste, x, z));
	}

	/** O mesmo, numa superfície qualquer: 'roda' dá o topo do que fica debaixo do ponto (x, z) (NaN: nada). */
	private static double[] apoiosDosContatos(Carro c, double[][] contatos, DoubleBinaryOperator roda) {
		Postura.Matriz plano = Postura.matriz(c.comAngulos(0, 0));
		double[] topo = new double[contatos.length];
		for (int i = 0; i < contatos.length; i++) {
			double[] p = plano.noMundo(contatos[i][0], contatos[i][1], contatos[i][2]);
			topo[i] = roda.applyAsDouble(c.x() + p[0], c.z() + p[2]);
		}
		return topo;
	}

	/** O topo do que apoia o carro na coluna (bx, bz), ou NaN se ali não apoia: a superfície de um assento (Frota.apoio). */
	@FunctionalInterface
	interface Apoio {
		double em(int bx, int bz);
	}

	/**
	 * A SUSPENSÃO (⛑ 07/10/2026, o dono: o ônibus da avenida "parece estar levitando", a roda traseira fora do asfalto).
	 * O asfalto sobe em degraus de meio bloco, e o veículo inclinado pela subida média da rua apoiava a caixa no degrau
	 * mais alto, com a outra ponta no ar (medido: 6 de 8 ônibus e ~30% dos carros com uma roda a mais de 2,5 px do
	 * asfalto, a pior a meio bloco). Agora ele se apoia nos pontos de contato (as rodas, ou a lataria do sem rodas), como
	 * um corpo rígido nos degraus:
	 * 1. o topo do que fica debaixo de cada ponto (o asfalto, o meio-fio, a calçada; o degrau é mais alto que o raio do
	 *    pneu: a roda fica no de baixo, encostada na parede do de cima);
	 * 2. de todos os planos por três pontos sem nenhum outro entrar no chão, o mais baixo no meio do veículo (o corpo
	 *    rígido assenta na quina debaixo do centro), que dá a inclinação e a rolagem (a rolagem até ROLAGEM_MAXIMA);
	 * 3. o chão sobe ou desce até o ponto que pede mais encostar;
	 * 4. a lataria não entra mais que LATARIA_ENTRA no degrau que fica debaixo dela (entre os eixos, debaixo das pontas):
	 *    se entrar, o veículo sobe (e as rodas ficam no ar: a Frota procura outro lugar, carroCom).
	 * Os pontos sem nada debaixo (o quintal da rua, debaixo da ponte) ficam no ar; com menos de três, o assento pelo
	 * volume (assentar).
	 */
	static Carro apoiarNasRodas(Carro c, Trecho t, Greide greide, Desgaste desgaste) {
		return apoiarNasRodas(c, (x, z) -> apoioDaRoda(t, greide, desgaste, x, z), (bx, bz) -> apoio(t, greide, bx, bz, false));
	}

	/**
	 * O quanto a lataria (as caixas sem as rodas) entra no degrau debaixo dela, em blocos (a conta do apoiarNasRodas; até LATARIA_ENTRA não se
	 * vê). A F6 da rota nova (28/11/2026): a caixa de trás do canivete, pendurada no pivô, confere o corpo, e não só as rodas (Articulados).
	 */
	static boolean latariaNoDegrau(Carro c, Trecho t, Greide greide) {
		return sobeParaAssentar(c, c.tipo().caixas(2, c.amassado(), c.extras()), (bx, bz) -> apoio(t, greide, bx, bz, false)) > LATARIA_ENTRA;
	}

	/** A lataria pode entrar até isto no degrau (blocos; a do apoiarNasRodas): a medida dos testes. */
	static double latariaEntra(Carro c, Trecho t, Greide greide) {
		return sobeParaAssentar(c, c.tipo().caixas(2, c.amassado(), c.extras()), (bx, bz) -> apoio(t, greide, bx, bz, false));
	}

	/**
	 * A suspensão numa superfície qualquer (desde 07/10/2026, a rotatória do centro da metrópole: NaRotatoria): 'roda' dá o
	 * topo debaixo de cada ponto de contato e 'coluna' o do que apoia o carro em cada coluna. A mesma conta de cima.
	 */
	static Carro apoiarNasRodas(Carro c, DoubleBinaryOperator roda, Apoio coluna) {
		double[][] todos = contatos(c);
		double[] topos = apoiosDosContatos(c, todos, roda);
		List<double[]> lista = new ArrayList<>();
		List<Double> listaTopo = new ArrayList<>();
		for (int i = 0; i < todos.length; i++) {
			if (!Double.isNaN(topos[i])) {
				lista.add(todos[i]);
				listaTopo.add(topos[i]);
			}
		}
		if (lista.size() < 3) {
			return assentar(c, coluna);
		}
		double[][] rodas = lista.toArray(new double[0][]);
		int n = rodas.length;
		double[] topo = new double[n];
		for (int i = 0; i < n; i++) {
			topo[i] = listaTopo.get(i);
		}
		// o plano y = h0 - z·p - x·q (no modelo: +inclinação levanta a frente, em -z; +rolagem desce a direita, em +x)
		double melhorP = 0;
		double melhorQ = 0;
		double melhorH = Double.MAX_VALUE;
		for (int i = 0; i < n; i++) {
			for (int j = i + 1; j < n; j++) {
				for (int k = j + 1; k < n; k++) {
					double[] a0 = {1, -rodas[i][2], -rodas[i][0]};
					double[] a1 = {1, -rodas[j][2], -rodas[j][0]};
					double[] a2 = {1, -rodas[k][2], -rodas[k][0]};
					double det = det3(a0, a1, a2);
					if (Math.abs(det) < 1e-9) {
						continue;
					}
					double h0 = det3(new double[] {topo[i], a0[1], a0[2]}, new double[] {topo[j], a1[1], a1[2]}, new double[] {topo[k], a2[1], a2[2]}) / det;
					double p = det3(new double[] {1, topo[i], a0[2]}, new double[] {1, topo[j], a1[2]}, new double[] {1, topo[k], a2[2]}) / det;
					double q = det3(new double[] {1, a0[1], topo[i]}, new double[] {1, a1[1], topo[j]}, new double[] {1, a2[1], topo[k]}) / det;
					boolean entra = false;
					for (int m = 0; m < n && !entra; m++) {
						entra = h0 - rodas[m][2] * p - rodas[m][0] * q < topo[m] - 1e-6;
					}
					if (entra) {
						continue;
					}
					if (h0 < melhorH - 1e-9 || Math.abs(h0 - melhorH) <= 1e-9 && p * p + q * q < melhorP * melhorP + melhorQ * melhorQ) {
						melhorH = h0;
						melhorP = p;
						melhorQ = q;
					}
				}
			}
		}
		float inclinacao = (float) Math.toDegrees(Math.atan(melhorP));
		float rolagem = (float) Math.max(-ROLAGEM_MAXIMA, Math.min(ROLAGEM_MAXIMA, Math.toDegrees(Math.atan(melhorQ))));
		Carro d = c.comAngulos(inclinacao, rolagem);
		Postura.Matriz pose = Postura.matriz(d);
		double chao = -Double.MAX_VALUE;
		for (int i = 0; i < rodas.length; i++) {
			chao = Math.max(chao, topo[i] - pose.noMundo(rodas[i][0], rodas[i][1], rodas[i][2])[1]);
		}
		d = d.comChao(chao);
		double sobe = sobeParaAssentar(d, d.tipo().caixas(2, d.amassado(), d.extras()), coluna);
		return sobe > LATARIA_ENTRA ? d.comChao(d.chao() + sobe - LATARIA_ENTRA) : d;
	}

	private static double det3(double[] a, double[] b, double[] c) {
		return a[0] * (b[1] * c[2] - b[2] * c[1]) - a[1] * (b[0] * c[2] - b[2] * c[0]) + a[2] * (b[0] * c[1] - b[1] * c[0]);
	}

	/**
	 * O topo do que fica debaixo do ponto (x, z) de uma roda, na coluna dele: o asfalto em degraus de meio bloco, o
	 * meio-fio e a calçada da rua (Leito.topoDaCalcada: o batido com uma roda em cima dela), o canteiro da avenida, o
	 * acostamento e o barranco da rodovia; NaN onde não há nada da estrada (o quintal da rua, debaixo da ponte).
	 */
	static double apoioDaRoda(Trecho t, Greide greide, Desgaste desgaste, double x, double z) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		Povoados.Posicao p = Povoados.posicao(t, bx + 0.5, bz + 0.5);
		double h = greide.altura(t, Math.max(0, Math.min(t.comprimento(), p.estacao())));
		Via v = t.via();
		return switch (Leito.faixa(v, Math.abs(p.lado()))) {
			case PISTA -> degrau(h);
			case CANTEIRO -> Leito.topoDoCanteiro(h);
			case CALCADA -> v == Via.RODOVIA ? Math.floor(h) + 1 : Leito.topoDaCalcada(desgaste, bx, bz, h);
			case FORA -> v == Via.RODOVIA ? apoio(t, greide, bx, bz, true) : Double.NaN;
		};
	}

	/**
	 * O quanto cada roda (ou cada canto da lataria do sem rodas) fica acima do que está debaixo dela (blocos;
	 * negativo: dentro dele; NaN: sem asfalto), ou null para quem não se apoia neles (o virado, a moto, a bicicleta).
	 */
	static double[] folgas(Carro c, Trecho t, Greide greide, Desgaste desgaste) {
		return folgas(c, (x, z) -> apoioDaRoda(t, greide, desgaste, x, z));
	}

	/** O mesmo, numa superfície qualquer ('roda': o topo debaixo de um ponto; a rotatória, NaRotatoria). */
	static double[] folgas(Carro c, DoubleBinaryOperator roda) {
		if (!temSuspensao(c)) {
			return null;
		}
		double[][] contatos = java.util.Arrays.copyOf(contatos(c), 4);
		double[] topo = apoiosDosContatos(c, contatos, roda);
		Postura.Matriz m = Postura.matriz(c);
		double[] f = new double[contatos.length];
		for (int i = 0; i < contatos.length; i++) {
			f[i] = c.chao() + m.noMundo(contatos[i][0], contatos[i][1], contatos[i][2])[1] - topo[i];
		}
		return f;
	}

	/** O quanto o ponto de contato mais alto fica acima do asfalto (blocos); 0 para quem não se apoia neles. */
	static double folgaDasRodas(Carro c, Trecho t, Greide greide, Desgaste desgaste) {
		double[] f = folgas(c, t, greide, desgaste);
		double maior = 0;
		if (f != null) {
			for (double v : f) {
				if (!Double.isNaN(v)) {
					maior = Math.max(maior, v);
				}
			}
		}
		return maior;
	}

	/** Os amassados de duas fontes juntos: em cada zona, a forma mais forte; o bit do encostado de qualquer um. */
	static int juntar(int a, int b) {
		int j = (a | b) & Amassado.ENCOSTADO;
		for (Amassado.Zona z : Amassado.Zona.values()) {
			int fa = Amassado.forma(a, z);
			int fb = Amassado.forma(b, z);
			j = Amassado.com(j, z, Amassado.grau(z, fb) > Amassado.grau(z, fa) ? fb : fa);
		}
		return j;
	}

	/** O ângulo entre -180 e 180 graus. */
	static float graus(double a) {
		double w = ((a % 360) + 360) % 360;
		return (float) (w > 180 ? w - 360 : w);
	}

	/** A pose escolhida: a rolagem, o apoio e o lado da pista (o carro do barranco vai para a beira). */
	private record Pose(float rolagem, Postura.Apoio apoio, double lado) {
	}

	/**
	 * A pose do carro que virou (proposta do agente, ajuste do M4a): o baixo (o sedã, o hatch: tomba acima de
	 * 50 graus) capota em 45%, deita de lado em 35% e fica na diagonal em 20%; o alto (a van, o ônibus, o
	 * caminhão) capota em 20%, deita em 55% e fica na diagonal em 25%. A diagonal precisa de um apoio: na
	 * pista coberta de areia ou cascalho, meio enterrado (o "sandstorm que o engoliu"); na rodovia sem
	 * areia, no barranco da beira (o aterro que desce ou o corte que sobe); sem apoio, fica de lado.
	 */
	private static Pose pose(Trecho t, Greide greide, Desgaste desgaste, TipoDeCarro tipo, double s, double lado, boolean direitaParaFora,
			Sorteio sorteio) {
		SplittableRandom rp = new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0xCA77_0004L));
		double uJeito = rp.nextDouble();
		double uLado = rp.nextDouble();
		double uAngulo = rp.nextDouble();
		rp.nextDouble();
		if (tipo.categoria.duasRodas()) {
			float[] p = duasRodas(tipo, uJeito, uLado, uAngulo);
			return new Pose(p[0], Postura.Apoio.values()[(int) p[1]], lado);
		}
		if (!sorteio.virou()) {
			return new Pose(0, Postura.Apoio.CHAO, lado);
		}
		boolean alto = tipo.tombaEm() < 50;
		double capota = alto ? 0.20 : 0.45;
		double deita = alto ? 0.75 : 0.80;
		int lado1 = uLado < 0.5 ? 1 : -1;
		if (uJeito < capota) {
			return new Pose((float) (180 + (uAngulo - 0.5) * 8), Postura.Apoio.CHAO, lado);
		}
		if (uJeito >= deita) {
			// na diagonal: meio enterrado na areia, ou no barranco da rodovia
			if (desgaste.cobertura(t, s) >= 0.5) {
				return new Pose((float) (lado1 * (20 + uAngulo * 15)), Postura.Apoio.AREIA, lado);
			}
			if (t.via() == Via.RODOVIA) {
				Pose barranco = barranco(t, greide, tipo, s, lado, direitaParaFora, uAngulo);
				if (barranco != null) {
					return barranco;
				}
			}
		}
		return new Pose((float) (lado1 * (90 + (uAngulo - 0.5) * 8)), Postura.Apoio.CHAO, lado);
	}

	/**
	 * A pose da moto e da bicicleta, que ninguém segura em pé (as chances são proposta do agente): a moto no descanso
	 * em 60%, deitada em 40% (60% para a esquerda); a bicicleta, sem descanso, sempre deitada. Os ângulos são os que
	 * o modelo mede parado sozinho (lab/veiculos/_duas_rodas.assentos): a moto no descanso -12 graus (o pneu e o pé
	 * do descanso no chão), deitada -88 (a manopla e o descanso) ou +85 (a manopla e o silencioso); a bicicleta -87
	 * ou +88 (a manopla e o pedal). {a rolagem, o apoio (o ordinal)}.
	 */
	static float[] duasRodas(TipoDeCarro tipo, double uJeito, double uLado, double uAngulo) {
		boolean moto = tipo.categoria == TipoDeCarro.Categoria.MOTO;
		float folga = (float) ((uAngulo - 0.5) * 1.5);
		if (moto && uJeito < 0.60) {
			return new float[] {-12 + folga, Postura.Apoio.DESCANSO.ordinal()};
		}
		boolean esquerda = uLado < 0.6;
		float rolagem = moto ? (esquerda ? -88 : 85) : (esquerda ? -87 : 88);
		return new float[] {rolagem + folga, Postura.Apoio.CHAO.ordinal()};
	}

	/**
	 * O carro que caiu no barranco da beira da rodovia: vai para a beira do lado em que está, com o lado de fora
	 * no barranco. No aterro (o barranco desce), deitado de lado na escada (130 a 140 graus, o teto para baixo);
	 * no corte (o barranco sobe), com as rodas de fora no primeiro degrau (30 a 38 graus). Ao lado da ponte não
	 * há barranco: null. O assentar encosta o carro nos degraus.
	 */
	private static Pose barranco(Trecho t, Greide greide, TipoDeCarro tipo, double s, double lado, boolean direitaParaFora, double uAngulo) {
		int fora = lado >= 0 ? 1 : -1;
		// a rolagem positiva desce o lado direito: desce o lado de fora no aterro, sobe no corte
		int desceFora = direitaParaFora ? 1 : -1;
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		double beira = fora * (Via.RODOVIA.borda + 1.5);
		int bx = (int) Math.floor(p[0] - dir[1] * beira);
		int bz = (int) Math.floor(p[1] + dir[0] * beira);
		int h = (int) Math.floor(greide.altura(t, s));
		int cru = greide.chaoEm(bx, bz);
		if (h - cru - 1 > Estrada.VAO_DA_PONTE) {
			return null;
		}
		double w = tipo.largura / 32.0;
		if (cru < h) {
			return new Pose((float) (desceFora * (130 + uAngulo * 10)), Postura.Apoio.TALUDE, fora * (Via.RODOVIA.borda + w + 0.3));
		}
		return new Pose((float) (-desceFora * (30 + uAngulo * 8)), Postura.Apoio.CORTE, fora * (Via.RODOVIA.borda - w + 0.2));
	}

	/**
	 * Assenta o carro no chão de verdade: o asfalto em degraus de meio bloco (a regra da Estrada), o
	 * acostamento e, para o carro do barranco, a escada do talude. Em cada coluna debaixo dele, retas verticais
	 * (5 x 5, as das bordas inclusive) cortam o volume; o carro sobe ou desce até a base mais baixa encostar no
	 * topo mais alto do que o apoia. A calçada, o canteiro e o que fica fora da estrada não apoiam o carro da
	 * pista (a ponta pode passar por cima do meio-fio).
	 */
	static Carro assentar(Carro c, Trecho t, Greide greide, boolean barranco) {
		return assentar(c, (bx, bz) -> apoio(t, greide, bx, bz, barranco));
	}

	/** O assento pelo volume numa superfície qualquer ('coluna': o topo do que apoia o carro em cada coluna). */
	static Carro assentar(Carro c, Apoio coluna) {
		double sobe = sobeParaAssentar(c, c.tipo().caixas(c.rodas(), c.amassado(), c.extras()), coluna);
		return sobe == -Double.MAX_VALUE ? c : c.comChao(c.chao() + sobe);
	}

	/**
	 * O quanto o carro sobe (ou desce, negativo) até a base mais baixa destas caixas encostar no topo mais alto do que o
	 * apoia; -Double.MAX_VALUE se nada debaixo dele apoia.
	 */
	private static double sobeParaAssentar(Carro c, double[][] caixas, Apoio coluna) {
		Postura.Matriz m = Postura.matriz(c);
		double[] d = m.direcaoNoModelo(0, 1, 0);
		double minX = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE;
		double minZ = Double.MAX_VALUE;
		double maxZ = -Double.MAX_VALUE;
		for (double[] k : caixas) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]);
				minX = Math.min(minX, w[0]);
				maxX = Math.max(maxX, w[0]);
				minZ = Math.min(minZ, w[2]);
				maxZ = Math.max(maxZ, w[2]);
			}
		}
		double sobe = -Double.MAX_VALUE;
		for (int bx = (int) Math.floor(c.x() + minX); bx <= (int) Math.floor(c.x() + maxX); bx++) {
			for (int bz = (int) Math.floor(c.z() + minZ); bz <= (int) Math.floor(c.z() + maxZ); bz++) {
				double topo = Double.NaN;
				boolean semApoio = false;
				for (int i = 0; i <= 4 && !semApoio; i++) {
					for (int j = 0; j <= 4 && !semApoio; j++) {
						double[] corte = Pegada.cortar(m.noModelo(bx + i / 4.0 - c.x(), 0, bz + j / 4.0 - c.z()), d, caixas);
						if (corte == null) {
							continue;
						}
						if (Double.isNaN(topo)) {
							topo = coluna.em(bx, bz);
							if (Double.isNaN(topo)) {
								semApoio = true;
								continue;
							}
						}
						sobe = Math.max(sobe, topo - (c.chao() + corte[0]));
					}
				}
			}
		}
		return sobe;
	}

	/** O topo do que apoia o carro na coluna (bx, bz), ou NaN se ali não apoia (a calçada, o canteiro, fora da estrada). */
	static double apoio(Trecho t, Greide greide, int bx, int bz, boolean barranco) {
		Povoados.Posicao p = Povoados.posicao(t, bx + 0.5, bz + 0.5);
		double h = greide.altura(t, Math.max(0, Math.min(t.comprimento(), p.estacao())));
		double a = Math.abs(p.lado());
		Via v = t.via();
		if (v == Via.AVENIDA && a < Estrada.CANTEIRO) {
			return Double.NaN;
		}
		if (a < v.meiaPista) {
			return degrau(h);
		}
		if (v != Via.RODOVIA) {
			return Double.NaN;
		}
		if (a < v.borda) {
			return Math.floor(h) + 1;
		}
		if (!barranco) {
			return Double.NaN;
		}
		int hb = (int) Math.floor(h);
		int cru = greide.chaoEm(bx, bz);
		if (hb - cru - 1 > Estrada.VAO_DA_PONTE) {
			return Double.NaN;
		}
		int degraus = (int) Math.ceil(a - v.borda + 1e-6);
		if (degraus > Estrada.TALUDE) {
			return cru + 1;
		}
		return cru < hb ? Math.max(hb - degraus, cru) + 1 : Math.min(hb + degraus, cru) + 1;
	}
}
