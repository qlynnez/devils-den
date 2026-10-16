package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * OS BLOQUEIOS POLICIAIS das ruas (M4A3, 15/10/2026; o pedido do dono de 08/10/2026: "mais presença nas ruas da polícia, como viaturas
 * fazendo bloqueios"; o resto é proposta do agente). Conta pura, feita uma vez por cidade e guardada (Rodovias), À PARTE da Sinalizacao:
 * lê o mobiliário dela (as reservas, os pontos de ônibus), o Desgaste, o metrô e a queda na metrópole, e não muda nada dela.
 *
 * Um bloqueio, abandonado como tudo: 2 ou 3 VIATURAS atravessadas na pista (em V, em linha ou uma de lado; o mod Carros as põe: NoBloqueio),
 * os CONES (em pé e caídos) em leque antes delas, os CAVALETES listrados junto, às vezes a BARREIRA de concreto depois, e às vezes a FILA de
 * 1 ou 2 carros parados antes dos cones. Na rua, fecha a pista inteira; na avenida, um lado do canteiro (às vezes os dois).
 *
 * Quantos: na metrópole, 1 + raio / 150, mais UM SEMPRE na rua da fachada do presídio (se ela tem); nas vilas, 25% com um. Avenida 60%, rua
 * 40%. Onde não: a menos de LONGE_DA_ESQUINA de uma esquina, num ponto de ônibus, numa reserva do mobiliário (com o afundamento do metrô),
 * num trecho destruído (Desgaste), na rua que chega na rotatória do centro, no núcleo, num monte ou no voo baixo da queda na metrópole, nem
 * a menos de 40 blocos de outro bloqueio. O sorteio é próprio (o sal SAL), nos canais 1710 a 1749: nada de antes muda.
 *
 * As RESERVAS de cada bloqueio, no formato da Sinalizacao ({estação de, até, lado de, até}), vão para a Frota: o carro sorteado ali é
 * descartado (o sorteio não muda). O tipo MILITAR é dos bloqueios militares (o marco seguinte); aqui só o POLICIA.
 */
public final class Bloqueios {
	/** O sal do sorteio dos bloqueios (os canais 1710 a 1749). */
	public static final long SAL = 0x0B10_C0E1_0D0A_1710L;
	/** A distância mínima de uma ponta do trecho (a esquina) até a peça mais perto dela. */
	public static final double LONGE_DA_ESQUINA = 12;
	/** A chance de uma vila ter um bloqueio. */
	public static final double CHANCE_NA_VILA = 0.25;
	/** A distância mínima entre dois bloqueios da mesma cidade. */
	static final double ENTRE_BLOQUEIOS = 40;

	public enum Tipo { POLICIA, MILITAR }

	/** O arranjo das viaturas. */
	public enum Arranjo { V, LINHA, DE_LADO }

	/** O papel de um veículo do bloqueio: a viatura (inteira ou batida) ou um carro da fila. */
	public enum Papel { VIATURA, VIATURA_BATIDA, FILA }

	/**
	 * Um veículo do bloqueio no trecho: a estação, o lado (do meio da via, positivo do lado da normal), o giro (graus, em relação ao rumo do
	 * trânsito do sentido), o sentido (+1 anda para o fim do trecho), o papel, a porta aberta (só a viatura) e a semente do sorteio dele.
	 */
	public record Veiculo(double estacao, double lado, double giro, int sentido, Papel papel, boolean portaAberta, long semente) {
	}

	/**
	 * Um bloqueio: o trecho, a estação do meio, o tipo, o arranjo, as peças de bloco (y = NO_CHAO: o Mobiliario acha o chão), os veículos
	 * (para o mod Carros), as reservas ({estação de, até, lado de, até}) e o ponto de referência (o meio, para o /dd).
	 */
	public record Bloqueio(Trecho t, double estacao, Tipo tipo, Arranjo arranjo, List<Bloco> blocos, List<Veiculo> veiculos, List<double[]> reservas,
			int x, int z, boolean doPresidio) {
	}

	private final List<Bloqueio> lista;
	/** Os motivos das tentativas recusadas (as medidas e o /dd bloqueio contar). */
	private final Map<String, Integer> recusas;
	private final Map<Long, List<Bloqueio>> porChunk = new HashMap<>();
	private final Map<Long, List<double[]>> reservas = new HashMap<>();

	private Bloqueios(List<Bloqueio> lista, Map<String, Integer> recusas) {
		this.lista = List.copyOf(lista);
		this.recusas = Map.copyOf(recusas);
		for (Bloqueio b : this.lista) {
			int x0 = Integer.MAX_VALUE;
			int z0 = Integer.MAX_VALUE;
			int x1 = Integer.MIN_VALUE;
			int z1 = Integer.MIN_VALUE;
			for (Bloco k : b.blocos()) {
				x0 = Math.min(x0, k.x());
				z0 = Math.min(z0, k.z());
				x1 = Math.max(x1, k.x());
				z1 = Math.max(z1, k.z());
			}
			if (x0 <= x1) {
				for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
					for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
						this.porChunk.computeIfAbsent(chave(cx, cz), k -> new ArrayList<>()).add(b);
					}
				}
			}
			this.reservas.computeIfAbsent(b.t().semente(), k -> new ArrayList<>()).addAll(b.reservas());
		}
	}

	/** Nenhum bloqueio. */
	public static final Bloqueios NENHUM = new Bloqueios(List.of(), Map.of());

	/** Os motivos das tentativas recusadas (o lugar que não serviu), contados. */
	public Map<String, Integer> recusas() {
		return this.recusas;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** Todos os bloqueios da cidade, na ordem em que foram planejados (o do presídio primeiro). */
	public List<Bloqueio> lista() {
		return this.lista;
	}

	/** Os bloqueios com alguma peça no chunk (cx, cz). */
	public List<Bloqueio> noChunk(int cx, int cz) {
		return this.porChunk.getOrDefault(chave(cx, cz), List.of());
	}

	/** As reservas dos bloqueios no trecho ({estação de, até, lado de, até}): a Frota descarta o carro que encosta nelas. */
	public List<double[]> reservas(Trecho t) {
		return Collections.unmodifiableList(this.reservas.getOrDefault(t.semente(), List.of()));
	}

	// =================================================================================================== as entradas
	/** Os bloqueios da metrópole: 1 + raio / 150 nas ruas e avenidas, mais o da rua da fachada do presídio (se ele existe). */
	public static Bloqueios daMetropole(PlantaDaMetropole planta, Sinalizacao sinal, Povoados povoados, Greide greide, Desgaste desgaste) {
		Povoado m = planta.metropole();
		Plano plano = new Plano(m, planta.ruas(), sinal, desgaste, planta.queda());
		Predio presidio = planta.presidio();
		if (presidio != null) {
			plano.naFachada(presidio);
		}
		int quantos = 1 + m.raio() / 150;
		for (int k = 0; k < quantos; k++) {
			plano.sortear(k, plano.r.nextDouble() < 0.6 ? Via.AVENIDA : Via.RUA);
		}
		return new Bloqueios(plano.feitos, plano.recusas);
	}

	/** O bloqueio da vila (em CHANCE_NA_VILA delas): numa rua dela. */
	public static Bloqueios daVila(PlantaDaVila planta, Sinalizacao sinal, Povoados povoados, Greide greide, Desgaste desgaste) {
		Plano plano = new Plano(planta.vila(), planta.ruas(), sinal, desgaste, null);
		if (plano.r.nextDouble() < CHANCE_NA_VILA) {
			plano.sortear(0, Via.RUA);
		}
		return new Bloqueios(plano.feitos, plano.recusas);
	}

	// =================================================================================================== a conta
	private static final class Plano {
		final Povoado cidade;
		final List<Trecho> ruas;
		final Sinalizacao sinal;
		final Desgaste desgaste;
		final QuedaNaMetropole.Plano queda;
		final SplittableRandom r;
		final List<Bloqueio> feitos = new ArrayList<>();
		final Map<String, Integer> recusas = new java.util.TreeMap<>();

		Bloqueio recusar(String motivo) {
			this.recusas.merge(motivo, 1, Integer::sum);
			return null;
		}

		Plano(Povoado cidade, List<Trecho> ruas, Sinalizacao sinal, Desgaste desgaste, QuedaNaMetropole.Plano queda) {
			this.cidade = cidade;
			this.ruas = ruas;
			this.sinal = sinal;
			this.desgaste = desgaste;
			this.queda = queda;
			this.r = new SplittableRandom(Povoados.mistura(cidade.semente() ^ SAL));
		}

		/** O trecho serve para bloqueio: da via pedida, sem tocar a rotatória do centro, comprido para caber longe das esquinas. */
		boolean serve(Trecho t, Via via) {
			return t.via() == via && !t.a().equals(this.cidade) && !t.b().equals(this.cidade) && t.comprimento() >= 2 * LONGE_DA_ESQUINA + 24;
		}

		/** O bloqueio da rua da fachada do presídio: o trecho paralelo à fachada, com o meio-fio a até 14 blocos, no meio dela. */
		void naFachada(Predio p) {
			int cx = (p.x0() + p.x1()) / 2;
			int cz = (p.z0() + p.z1()) / 2;
			int[] m = switch (p.frente()) {
				case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
				case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
				case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
				case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
			};
			Trecho melhor = null;
			Povoados.Posicao pos = null;
			for (Trecho t : this.ruas) {
				Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
				if (q == null || Math.abs(q.lado()) > 14 || q.estacao() < LONGE_DA_ESQUINA || q.estacao() > t.comprimento() - LONGE_DA_ESQUINA) {
					continue;
				}
				double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
				if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
					continue;
				}
				if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
					melhor = t;
					pos = q;
				}
			}
			if (melhor == null) {
				this.recusar("presídio sem rua");
				return;
			}
			// o bloqueio um pouco ao lado do portão (a portaria fica livre): 8 a 12 blocos para um lado ou o outro
			SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ 1711));
			double desvio = (q.nextBoolean() ? 1 : -1) * (6 + q.nextInt(4));
			for (double tentativa : new double[] {desvio, -desvio, desvio / 2, -desvio / 2, 0}) {
				Bloqueio b = this.montar(melhor, pos.estacao() + tentativa, q, true);
				if (b != null) {
					this.feitos.add(b);
					return;
				}
			}
		}

		/** Um bloqueio sorteado numa rua da via (ou, sem nenhuma, da outra): até 24 tentativas. */
		void sortear(int k, Via via) {
			List<Trecho> daVia = new ArrayList<>();
			for (Trecho t : this.ruas) {
				if (this.serve(t, via)) {
					daVia.add(t);
				}
			}
			if (daVia.isEmpty()) {
				Via outra = via == Via.AVENIDA ? Via.RUA : Via.AVENIDA;
				for (Trecho t : this.ruas) {
					if (this.serve(t, outra)) {
						daVia.add(t);
					}
				}
			}
			if (daVia.isEmpty()) {
				return;
			}
			SplittableRandom q = new SplittableRandom(Povoados.mistura(this.cidade.semente() ^ SAL ^ (1720 + k)));
			for (int tentativa = 0; tentativa < 24; tentativa++) {
				Trecho t = daVia.get(q.nextInt(daVia.size()));
				double de = LONGE_DA_ESQUINA + 10;
				double ate = t.comprimento() - LONGE_DA_ESQUINA - 10;
				double s = de + q.nextDouble() * Math.max(0, ate - de);
				Bloqueio b = this.montar(t, s, q, false);
				if (b != null) {
					this.feitos.add(b);
					return;
				}
			}
		}

		/**
		 * O bloqueio no trecho t, na estação s (o meio das viaturas), pelo sorteio q; null se ali não serve. Os lados fechados: na rua, a
		 * pista inteira (os dois sentidos); na avenida, um lado do canteiro (em 25%, os dois).
		 */
		Bloqueio montar(Trecho t, double s, SplittableRandom q, boolean doPresidio) {
			Via via = t.via();
			// todos os sorteios antes de conferir (o mesmo bloqueio sai igual em qualquer ordem)
			double uArranjo = q.nextDouble();
			double uLados = q.nextDouble();
			boolean ladoPositivo = q.nextBoolean();
			boolean tresViaturas = q.nextDouble() < 0.35;
			double uBatida = q.nextDouble();
			boolean barreira = q.nextDouble() < 0.35;
			int fila = q.nextDouble() < 0.5 ? 1 + (q.nextDouble() < 0.4 ? 1 : 0) : 0;
			long semente = q.nextLong();
			SplittableRandom pecas = new SplittableRandom(semente);
			Arranjo arranjo = uArranjo < 0.4 ? Arranjo.V : uArranjo < 0.75 ? Arranjo.LINHA : Arranjo.DE_LADO;
			// os lados fechados: {lado de dentro, lado de fora, o sentido do trânsito ali}
			List<double[]> faixas = new ArrayList<>();
			if (via == Via.AVENIDA) {
				boolean dois = uLados < 0.25;
				if (dois || ladoPositivo) {
					faixas.add(new double[] {1.6, via.meiaPista - 0.3, 1});
				}
				if (dois || !ladoPositivo) {
					faixas.add(new double[] {-1.6, -(via.meiaPista - 0.3), -1});
				}
			} else {
				faixas.add(new double[] {-(via.meiaPista - 0.2), via.meiaPista - 0.2, 0});
			}
			List<Bloco> blocos = new ArrayList<>();
			List<Veiculo> veiculos = new ArrayList<>();
			List<double[]> reservas = new ArrayList<>();
			double[] dirMeio = Povoados.direcaoNaEstacao(t, s);
			int rumoDaRua = Sinalizacao.rumo(dirMeio[0], dirMeio[1]);
			int nViatura = 0;
			List<double[]> faixasFeitas = new ArrayList<>();
			for (double[] f : faixas) {
				double l0 = Math.min(f[0], f[1]);
				double l1 = Math.max(f[0], f[1]);
				double meio = (l0 + l1) / 2;
				double largura = l1 - l0;
				// o sentido de quem chega: na avenida, o do lado; na rua, os dois (a pista inteira)
				int[] chegadas = f[2] != 0 ? new int[] {(int) f[2]} : new int[] {1, -1};
				// as viaturas atravessadas, pelo arranjo. Na avenida (um sentido só): as duas na diagonal, uma atrás da outra, e a terceira
				// parada atrás da barreira. Na rua (a pista inteira): o grupo no meio, de s - 3 a s + 3, os cavaletes e os cones dos dois lados
				int sentido = f[2] != 0 ? (int) f[2] : 1;
				boolean avenida = via == Via.AVENIDA;
				List<double[]> poses = new ArrayList<>();
				if (avenida) {
					double g = 40 + pecas.nextInt(16);
					poses.add(new double[] {s, meio, arranjo == Arranjo.V ? g : -g});
					poses.add(new double[] {s + sentido * 5, meio, arranjo == Arranjo.LINHA ? -g : g});
					if (tresViaturas && nViatura == 0) {
						poses.add(new double[] {s + sentido * 12.5, meio, pecas.nextInt(9) - 4});
					}
				} else {
					switch (arranjo) {
						case V -> {
							double g = 30 + pecas.nextInt(11);
							poses.add(new double[] {s - 1.4, l0 + largura * 0.3, g});
							poses.add(new double[] {s + 1.4, l0 + largura * 0.7, -g});
						}
						case LINHA -> {
							poses.add(new double[] {s - 1.5, meio, 90 + pecas.nextInt(11) - 5});
							poses.add(new double[] {s + 1.5, meio, 90 + pecas.nextInt(11) - 5});
						}
						default -> {
							poses.add(new double[] {s - 1.2, meio, 90 + pecas.nextInt(11) - 5});
							poses.add(new double[] {s + 2.0, l1 - 0.9, pecas.nextInt(7) - 3});
						}
					}
				}
				for (double[] pose : poses) {
					Papel papel = nViatura == 0 && uBatida < 0.2 ? Papel.VIATURA_BATIDA : Papel.VIATURA;
					veiculos.add(new Veiculo(pose[0], pose[1], pose[2], sentido, papel, pecas.nextDouble() < 0.55, pecas.nextLong()));
					nViatura++;
				}
				// a distância dos cavaletes e do começo do leque de cones, do meio do grupo
				double cav = avenida ? 3 : 4;
				double cone0 = avenida ? 4.5 : 5;
				double leque = avenida ? 5 : 4;
				for (int chegada : chegadas) {
					// quem chega no sentido +1 anda do lado positivo (a mão da Frota): o leque vai da beira dele, longe, até a outra, perto
					double de = chegada > 0 ? l1 : l0;
					double ate = chegada > 0 ? l0 : l1;
					int cones = 4 + pecas.nextInt(3);
					for (int c = 0; c < cones; c++) {
						double u = (c + 0.5) / cones;
						boolean caido = pecas.nextDouble() < 0.3;
						int rumo = caido ? pecas.nextInt(4) : rumoDaRua;
						this.bloco(blocos, t, s - chegada * (cone0 + leque * (1 - u)), de + (ate - de) * u, Coisa.CONE, rumo, caido ? 1 : 0);
					}
					// os cavaletes junto das viaturas, atravessados na faixa inteira
					int cavaletes = 2 + pecas.nextInt(2);
					for (int c = 0; c < cavaletes; c++) {
						boolean caido = pecas.nextDouble() < 0.2;
						this.bloco(blocos, t, s - chegada * cav, l0 + largura * (c + 0.5) / cavaletes, Coisa.CAVALETE, caido ? pecas.nextInt(4) : rumoDaRua,
								caido ? 1 : 0);
					}
					// a fila de carros parados antes dos cones (só a primeira chegada da faixa), na mão de quem chega
					if (chegada == chegadas[0]) {
						double lf = avenida ? meio : chegada > 0 ? meio + (l1 - meio) * 0.5 : meio - (meio - l0) * 0.5;
						for (int k = 0; k < fila; k++) {
							veiculos.add(new Veiculo(s - chegada * (cone0 + leque + 3 + 6.5 * k), lf, pecas.nextInt(9) - 4, chegada, Papel.FILA, false,
									pecas.nextLong()));
						}
					}
				}
				// a barreira de concreto depois das viaturas (só na avenida: na rua, os dois lados são de quem chega)
				if (barreira && avenida) {
					double sb = s + sentido * 9;
					for (double lb = l0 + 0.5; lb <= l1 - 0.3; lb += 1) {
						if (pecas.nextDouble() < 0.85) {
							this.bloco(blocos, t, sb, lb, Coisa.BARREIRA, rumoDaRua, 0);
						}
					}
				}
				faixasFeitas.add(new double[] {l0, l1});
			}
			// a reserva de cada faixa: de uma ponta à outra do bloqueio (as peças, as viaturas e a fila)
			double rDe = Double.MAX_VALUE;
			double rAte = -Double.MAX_VALUE;
			for (Bloco b : blocos) {
				Povoados.Posicao p = Povoados.posicao(t, b.x() + 0.5, b.z() + 0.5);
				rDe = Math.min(rDe, p.estacao() - 1);
				rAte = Math.max(rAte, p.estacao() + 1);
			}
			for (Veiculo v : veiculos) {
				rDe = Math.min(rDe, v.estacao() - 3.5);
				rAte = Math.max(rAte, v.estacao() + 3.5);
			}
			for (double[] f : faixasFeitas) {
				reservas.add(new double[] {rDe, rAte, f[0] - 0.6, f[1] + 0.6});
			}
			// as regras do lugar: longe das esquinas, nenhum ponto de ônibus, nenhuma reserva do mobiliário, nada destruído, fora da queda
			double sMin = Double.MAX_VALUE;
			double sMax = -Double.MAX_VALUE;
			for (Bloco b : blocos) {
				Povoados.Posicao p = Povoados.posicao(t, b.x() + 0.5, b.z() + 0.5);
				sMin = Math.min(sMin, p.estacao());
				sMax = Math.max(sMax, p.estacao());
			}
			for (Veiculo v : veiculos) {
				if (v.papel() != Papel.FILA) {
					sMin = Math.min(sMin, v.estacao() - 3);
					sMax = Math.max(sMax, v.estacao() + 3);
				}
			}
			if (sMin < LONGE_DA_ESQUINA || sMax > t.comprimento() - LONGE_DA_ESQUINA) {
				return this.recusar("esquina");
			}
			// o do presídio passa por cima do ponto de ônibus da fachada (o ônibus do ponto sai: as reservas dele vão para a Frota)
			for (Sinalizacao.Ponto ponto : doPresidio ? List.<Sinalizacao.Ponto>of() : this.sinal.pontosDeOnibus(t)) {
				if (ponto.estacao() + ponto.comprimento() > sMin - 4 && ponto.estacao() < sMax + 4) {
					return this.recusar("ponto de ônibus");
				}
			}
			for (double[] res : this.sinal.reservas(t)) {
				for (double[] meu : reservas) {
					if (res[0] < meu[1] && res[1] > meu[0] && res[2] < meu[3] && res[3] > meu[2]) {
						return this.recusar("mobiliário");
					}
				}
			}
			for (double si = Math.max(0, sMin - 8); si <= Math.min(t.comprimento(), sMax + 8); si += 2) {
				if (this.desgaste.destruido(t, si)) {
					return this.recusar("destruído");
				}
			}
			double[] centro = ponto(t, s, 0);
			for (Bloqueio outro : this.feitos) {
				if (Math.hypot(outro.x() - centro[0], outro.z() - centro[1]) < ENTRE_BLOQUEIOS) {
					return this.recusar("outro bloqueio");
				}
			}
			if (this.queda != null) {
				for (double si = sMin - 30; si <= sMax + 30; si += 2) {
					for (double l = -t.via().borda; l <= t.via().borda; l += 2) {
						double[] p = ponto(t, Math.max(0, Math.min(t.comprimento(), si)), l);
						if (this.queda.zona((int) Math.floor(p[0]), (int) Math.floor(p[1])) != QuedaNaMetropole.Zona.FORA) {
							return this.recusar("queda");
						}
					}
				}
			}
			return new Bloqueio(t, s, Tipo.POLICIA, arranjo, List.copyOf(blocos), List.copyOf(veiculos), List.copyOf(reservas),
					(int) Math.floor(centro[0]), (int) Math.floor(centro[1]), doPresidio);
		}

		/** Uma peça deitada no chão da pista na estação s, no lado l (a coluna do bloco; a peça repetida na mesma coluna não entra). */
		void bloco(List<Bloco> blocos, Trecho t, double s, double l, Coisa coisa, int rumo, int estado) {
			double[] p = ponto(t, s, l);
			int x = (int) Math.floor(p[0]);
			int z = (int) Math.floor(p[1]);
			for (Bloco b : blocos) {
				if (b.x() == x && b.z() == z) {
					return;
				}
			}
			blocos.add(new Bloco(x, Sinalizacao.NO_CHAO, z, coisa, rumo, estado, false));
		}
	}

	/** O ponto do mundo na estação s, a 'lado' blocos do meio (positivo do lado da normal (-dirZ, dirX)). */
	public static double[] ponto(Trecho t, double s, double lado) {
		double[] p = Povoados.pontoNaEstacao(t, s);
		double[] dir = Povoados.direcaoNaEstacao(t, s);
		return new double[] {p[0] - dir[1] * lado, p[1] + dir[0] * lado};
	}
}
