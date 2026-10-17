package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS CARROS DA OFICINA MECÂNICA (a ressalva 5 do dono, 16/10/2026: "oficinas mecânicas nas cidades"; o desenho é o PrediosDoComercio das
 * Ruínas). Proposta do agente, conta pura e guardada (o sal 0xCA77_0030L, pela semente da oficina):
 * <ul>
 * <li>o carro EM CIMA DO FOSSO (70% das oficinas que têm o fosso), ao comprido dele;</li>
 * <li>o carro ENTRE AS COLUNAS DO ELEVADOR (75%), ao comprido da vaga, sem as rodas em 65% (os braços debaixo dele);</li>
 * <li>o carro no PÁTIO DA FRENTE (55%, só no pátio de 3 de fundo ou mais: o lote fundo da metrópole), de lado para a fachada;</li>
 * <li>todos DESMONTADOS: sem as rodas (o fosso 35%, o elevador 65%, o pátio 50%) ou só nos aros, o porta-malas aberto (35%), uma porta
 * faltando (25%); o hatch, o sedã, a picape e a van, a cor e a ferrugem dos carros;</li>
 * <li>as PEÇAS (JuntoDosCarros.Solta, postas pelo noChunk como as outras): as RODAS DEITADAS (nunca de pé: a ressalva 4 do dono) do lado dos
 * carros sem rodas, uma ou duas; o CAPÔ caído junto de um deles (40%); de 1 a 2 PILHAS DE PNEUS encostadas nas paredes de dentro; um ou
 * dois pneus deitados no pátio.</li>
 * </ul>
 * Só onde cabe no desenho (Vagas.cabe: nada de pé nas células do carro, o chão inteiro). As peças da ficha dos carros da oficina (o
 * JuntoDosCarros.doCarro) não entram: as da oficina são estas (o Estacionar tira os carros dela da lista), e desde a revisão (16/10/2026)
 * também as do carro do meio-fio (o NaFrente da oficina: as rodas deitadas, pecasDaFrente).
 * <p>
 * Desde a atualização de variação (17/10/2026, a frente 1V; o plano §5.2 C): o MOTOR tirado no chão, junto de um dos carros (MOTOR, das
 * oficinas), e as ENGRENAGENS do câmbio (ENGRENAGENS), num sorteio à parte (as peças de antes da oficina saem iguais).
 */
public final class NaOficina {
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();
	static final long SAL = 0xCA77_0030L;
	/** As chances (proposta do agente). */
	static final double NO_FOSSO = 0.7;
	static final double NO_ELEVADOR = 0.75;
	static final double NO_PATIO = 0.55;
	static final double SEM_RODAS_NO_FOSSO = 0.35;
	static final double SEM_RODAS_NO_ELEVADOR = 0.65;
	static final double SEM_RODAS_NO_PATIO = 0.5;
	static final double CAPO = 0.4;
	/** O motor tirado e as engrenagens, por oficina (a atualização de variação, 17/10/2026; proposta do agente). */
	static final double MOTOR = 0.3;
	static final double ENGRENAGENS = 0.4;
	private static final TipoDeCarro[] TIPOS = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN};

	private NaOficina() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os carros da oficina, sorteados uma vez e guardados (o desenho só é pedido na primeira vez). */
	public static List<Carro> doPredio(Predio p, Supplier<Volume> desenho) {
		if (p.tipo() != Predio.Tipo.OFICINA) {
			return List.of();
		}
		if (GUARDADOS.size() > 2048) {
			GUARDADOS.clear();
		}
		return GUARDADOS.computeIfAbsent(p.semente(), k -> sortear(p, desenho.get()));
	}

	/** O carro (o tipo, a cor, a ferrugem, o vidro e as portas do sorteio dos carros), desmontado como pedido, parado no chão do lote. */
	private static Carro carro(SplittableRandom r, Predio p, double x, double z, float rumo, double semRodas) {
		TipoDeCarro tipo = TIPOS[r.nextInt(TIPOS.length)];
		Frota.Sorteio s = Frota.sorteio(r, 0, false).doTipo(tipo, Mistura.Lugar.VAGA, null, p.semente());
		int rodas = r.nextDouble() < semRodas ? 2 : r.nextDouble() < 0.4 ? 1 : 0;
		int aberta = r.nextDouble() < 0.35 && (tipo.portas >> 2 & 1) != 0 ? 2 : -1;
		int faltando = r.nextDouble() < 0.25 ? r.nextInt(2) : -1;
		s = new Frota.Sorteio(s.cor(), s.cor2(), s.ferrugem(), s.vidro(), rodas, aberta, faltando, s.extras(), false, s.giro(), s.semente());
		SplittableRandom q = new SplittableRandom(Povoados.mistura(s.semente() ^ 0xA3A5_5AD0L));
		int amassado = Amassado.daPostura(Amassado.sortear(Amassado.Situacao.VAGA, q, false), 0, Postura.Apoio.CHAO, q);
		return Amassado.coerente(s.em(tipo, x, z, p.piso() + 1, rumo + (float) ((r.nextDouble() - 0.5) * 6), 0, 0, Postura.Apoio.CHAO, amassado, 0),
				q);
	}

	/** Os carros da oficina (a conta pura). */
	static List<Carro> sortear(Predio p, Volume v) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL));
		List<Carro> carros = new ArrayList<>();
		// o fosso: as células dele no chão (o FOSSO e o degrau); o carro no meio, ao comprido
		List<int[]> fosso = new ArrayList<>();
		// o elevador: as colunas no y 1, os pares a 3 um do outro
		List<int[]> colunas = new ArrayList<>();
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				Peca chao = v.em(x, 0, z);
				if (chao == Peca.FOSSO || chao == Peca.FOSSO_DEGRAU) {
					fosso.add(new int[] {x, z});
				}
				if (v.em(x, 1, z) == Peca.ELEVADOR && v.em(x + 3, 1, z) == Peca.ELEVADOR) {
					colunas.add(new int[] {x, z, 1});
				}
				if (v.em(x, 1, z) == Peca.ELEVADOR && v.em(x, 1, z + 3) == Peca.ELEVADOR) {
					colunas.add(new int[] {x, z, 0});
				}
			}
		}
		double uFosso = r.nextDouble();
		double uElevador = r.nextDouble();
		double uPatio = r.nextDouble();
		if (!fosso.isEmpty() && uFosso < NO_FOSSO) {
			double mx = 0;
			double mz = 0;
			for (int[] c : fosso) {
				mx += c[0] + 0.5;
				mz += c[1] + 0.5;
			}
			mx /= fosso.size();
			mz /= fosso.size();
			boolean emX = fosso.stream().allMatch(c -> c[1] == fosso.get(0)[1]);
			float rumo = emX ? (r.nextBoolean() ? 90 : 270) : (r.nextBoolean() ? 0 : 180);
			Carro c = carro(r, p, p.x0() + mx, p.z0() + mz, rumo, SEM_RODAS_NO_FOSSO);
			if (Vagas.cabe(c, p, v, List.of()) && !encosta(c, carros)) {
				carros.add(c);
			}
		}
		if (!colunas.isEmpty() && uElevador < NO_ELEVADOR) {
			int[] par = colunas.get(0);
			boolean emX = par[2] == 1;
			double mx = p.x0() + par[0] + (emX ? 2.0 : 0.5);
			double mz = p.z0() + par[1] + (emX ? 0.5 : 2.0);
			// o carro ao comprido da vaga: atravessado ao par de colunas
			float rumo = emX ? (r.nextBoolean() ? 0 : 180) : (r.nextBoolean() ? 90 : 270);
			Carro c = carro(r, p, mx, mz, rumo, SEM_RODAS_NO_ELEVADOR);
			if (Vagas.cabe(c, p, v, List.of()) && !encosta(c, carros)) {
				carros.add(c);
			}
		}
		if (uPatio < NO_PATIO) {
			Carro c = noPatio(r, p, v);
			if (c != null && !encosta(c, carros)) {
				carros.add(c);
			}
		}
		return carros;
	}

	/**
	 * O carro no pátio da frente: o pátio é o concreto da beira da fachada sem nada em cima (3 de fundo ou mais); de lado para a fachada, em
	 * até 6 lugares ao longo dela, o primeiro que cabe.
	 */
	private static Carro noPatio(SplittableRandom r, Predio p, Volume v) {
		int frente = switch (p.frente()) {
			case NORTE -> 0;
			case LESTE -> 1;
			case SUL -> 2;
			case OESTE -> 3;
		};
		boolean emX = frente == 0 || frente == 2;
		int comprido = emX ? v.largura : v.profundidade;
		int fundo = emX ? v.profundidade : v.largura;
		// as fileiras do pátio a partir da beira da frente, enquanto o meio delas tem o concreto e nada em cima
		int fileiras = 0;
		for (int d = 0; d < fundo; d++) {
			int a = comprido / 2;
			int x = emX ? a : frente == 1 ? v.largura - 1 - d : d;
			int z = emX ? (frente == 0 ? d : v.profundidade - 1 - d) : a;
			if (v.em(x, 0, z) != Peca.CONCRETO || v.em(x, 1, z).solida() || v.em(x, 2, z).solida()) {
				break;
			}
			fileiras++;
		}
		if (fileiras < 3) {
			return null;
		}
		double meioDoFundo = fileiras / 2.0;
		float rumo = emX ? (r.nextBoolean() ? 90 : 270) : (r.nextBoolean() ? 0 : 180);
		Carro modelo = carro(r, p, 0, 0, rumo, SEM_RODAS_NO_PATIO);
		for (int k = 0; k < 6; k++) {
			double ao = 3 + r.nextDouble() * Math.max(1, comprido - 6);
			double lx = emX ? ao : frente == 1 ? v.largura - meioDoFundo : meioDoFundo;
			double lz = emX ? (frente == 0 ? meioDoFundo : v.profundidade - meioDoFundo) : ao;
			Carro c = modelo.comLugar(p.x0() + lx, p.z0() + lz, p.piso() + 1);
			if (Vagas.cabe(c, p, v, List.of())) {
				return c;
			}
		}
		return null;
	}

	/** Os blocos do carro encostam nos de algum outro da lista? */
	private static boolean encosta(Carro c, List<Carro> outros) {
		return NaFrente.encostaEmAlgum(c, outros);
	}

	// ============================================================================================================== as peças
	/** Uma peça solta deitada no chão do lote. */
	private static Carro peca(TipoDeCarro t, double x, double z, double chao, float rumo, float rolagem, int cor, int ferrugem, int rodas, int extras,
			long semente) {
		return JuntoDosCarros.comMeio(new Carro(t, x, z, chao, rumo, 0, rolagem, Postura.Apoio.CHAO, cor, -1, ferrugem, 0, rodas, -1, -1, 0, extras, 0,
				semente));
	}

	/**
	 * AS PEÇAS DA OFICINA (os candidatos: o JuntoDosCarros.noChunk escolhe o lugar que serve): as rodas deitadas do lado dos carros sem rodas,
	 * o capô caído junto de um carro, as pilhas de pneus encostadas nas paredes de dentro e os pneus deitados no pátio.
	 */
	public static List<JuntoDosCarros.Solta> pecas(Predio p, Volume v, List<Carro> carros) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ 0x9EC4L));
		List<JuntoDosCarros.Solta> pecas = new ArrayList<>();
		double chao = p.piso() + 1;
		boolean capo = r.nextDouble() < CAPO;
		for (Carro c : carros) {
			double ra = Math.toRadians(c.rumo());
			double fx = -Math.sin(ra);
			double fz = Math.cos(ra);
			double dx = -Math.cos(ra);
			double dz = -Math.sin(ra);
			if (c.rodas() == 2) {
				rodasDeitadas(c, chao, r, pecas);
			}
			if (capo) {
				capo = false;
				long s = r.nextLong();
				float rumo = c.rumo() + (float) ((r.nextDouble() - 0.5) * 40);
				List<Carro> lugares = new ArrayList<>();
				for (double[] l : new double[][] {{3.3, 0}, {-3.3, 0}, {0, 2.0}, {0, -2.0}}) {
					lugares.add(peca(TipoDeCarro.PECA_CAPO, c.x() + fx * l[0] + dx * l[1], c.z() + fz * l[0] + dz * l[1], chao, rumo, 0, c.cor(), c.ferrugem(),
							0, 0, s));
				}
				pecas.add(new JuntoDosCarros.Solta(lugares));
			}
		}
		// as pilhas de pneus: encostadas numa parede de dentro (a célula de piso coberta, com a parede de 2 de alto ao lado)
		List<int[]> paredes = new ArrayList<>();
		List<int[]> patio = new ArrayList<>();
		for (int z = 1; z < v.profundidade - 1; z++) {
			for (int x = 1; x < v.largura - 1; x++) {
				Peca embaixo = v.em(x, 0, z);
				if (!(embaixo == Peca.CONCRETO || embaixo == Peca.PISO) || v.em(x, 1, z).solida() || v.em(x, 2, z).solida()) {
					continue;
				}
				boolean coberto = false;
				for (int y = 3; y < v.altura && !coberto; y++) {
					coberto = v.em(x, y, z).solida();
				}
				if (!coberto) {
					patio.add(new int[] {x, z});
					continue;
				}
				for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
					if (v.em(x + d[0], 1, z + d[1]).solida() && v.em(x + d[0], 2, z + d[1]).solida() && v.em(x + d[0], 1, z + d[1]) != Peca.ELEVADOR) {
						paredes.add(new int[] {x, z});
						break;
					}
				}
			}
		}
		embaralhar(paredes, r);
		embaralhar(patio, r);
		TipoDeCarro tp = TipoDeCarro.PECA_PNEUS_EMPILHADOS;
		int pilhas = 1 + r.nextInt(2);
		for (int k = 0; k < pilhas && !paredes.isEmpty(); k++) {
			int quantos = 2 + r.nextInt(4);
			int extras = 0;
			for (int m = 3; m <= quantos; m++) {
				extras |= tp.bit("pneu_" + m);
			}
			long s = r.nextLong();
			float rumo = 90 * r.nextInt(4) + (float) ((r.nextDouble() - 0.5) * 20);
			List<Carro> lugares = new ArrayList<>();
			for (int i = 0; i < Math.min(4, paredes.size()); i++) {
				int[] c = paredes.get((k * 4 + i) % paredes.size());
				lugares.add(peca(tp, p.x0() + c[0] + 0.5, p.z0() + c[1] + 0.5, chao, rumo, 0, 0, 1, 0, extras, s));
			}
			pecas.add(new JuntoDosCarros.Solta(lugares));
		}
		// os pneus deitados no pátio da frente
		for (int k = r.nextInt(3); k > 0 && !patio.isEmpty(); k--) {
			long s = r.nextLong();
			float giro = (float) (r.nextDouble() * 360);
			List<Carro> lugares = new ArrayList<>();
			for (int i = 0; i < Math.min(3, patio.size()); i++) {
				int[] c = patio.get((k * 3 + i) % patio.size());
				lugares.add(peca(TipoDeCarro.PECA_RODA_DE_CARRO, p.x0() + c[0] + 0.5, p.z0() + c[1] + 0.5, chao, giro, 90, 0, 2, 0, 0, s));
			}
			pecas.add(new JuntoDosCarros.Solta(lugares));
		}
		pecas.addAll(pecasNovas(p, carros, chao));
		return pecas;
	}

	/**
	 * O MOTOR TIRADO e as ENGRENAGENS da oficina (a atualização de variação, 17/10/2026; o plano §5.2 C: o motor em 30% das oficinas, as
	 * engrenagens em 40%), no chão junto de um dos carros (o do fosso ou o do elevador: dos lados dele, na frente ou atrás), cada um com os lugares
	 * de reserva; num sorteio à parte (as peças de antes da oficina não mudam).
	 */
	static List<JuntoDosCarros.Solta> pecasNovas(Predio p, List<Carro> carros, double chao) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ JuntoDosCarros.SAL_DAS_PECAS_NOVAS ^ 0x0F1C1AL));
		boolean motor = r.nextDouble() < MOTOR;
		boolean engrenagens = r.nextDouble() < ENGRENAGENS;
		List<JuntoDosCarros.Solta> pecas = new ArrayList<>();
		if (carros.isEmpty()) {
			return pecas;
		}
		double[][] lados = {{1.6, 1.7}, {-1.6, 1.7}, {1.6, -1.7}, {-1.6, -1.7}, {0, 1.8}, {0, -1.8}, {3.0, 0}, {-3.0, 0}};
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.PECA_MOTOR, TipoDeCarro.PECA_ENGRENAGENS}) {
			boolean vai = t == TipoDeCarro.PECA_MOTOR ? motor : engrenagens;
			Carro c = carros.get(r.nextInt(carros.size()));
			int comeco = r.nextInt(lados.length);
			float rumo = c.rumo() + (float) ((r.nextDouble() - 0.5) * 60);
			long s = r.nextLong();
			if (!vai) {
				continue;
			}
			double ra = Math.toRadians(c.rumo());
			double fx = -Math.sin(ra);
			double fz = Math.cos(ra);
			double dx = -Math.cos(ra);
			double dz = -Math.sin(ra);
			List<Carro> lugares = new ArrayList<>();
			for (int i = 0; i < lados.length; i++) {
				double[] l = lados[(comeco + i) % lados.length];
				double ao = l[0] * (c.tipo().comprimento / 64.0);
				lugares.add(peca(t, c.x() + fx * ao + dx * l[1], c.z() + fz * ao + dz * l[1], chao, rumo, 0, 0, 1 + (int) (s & 1), 0, 0, s));
			}
			pecas.add(new JuntoDosCarros.Solta(lugares));
		}
		return pecas;
	}

	/**
	 * As rodas tiradas do carro sem rodas, DEITADAS no chão (rolagem de 90 graus), de um lado ou do outro, mais para a frente ou para trás:
	 * uma ou duas, cada uma com os lugares de reserva.
	 */
	private static void rodasDeitadas(Carro c, double chao, SplittableRandom r, List<JuntoDosCarros.Solta> pecas) {
		double ra = Math.toRadians(c.rumo());
		double fx = -Math.sin(ra);
		double fz = Math.cos(ra);
		double dx = -Math.cos(ra);
		double dz = -Math.sin(ra);
		int n = 1 + (r.nextDouble() < 0.5 ? 1 : 0);
		for (int i = 0; i < n; i++) {
			long s = r.nextLong();
			int rodas = r.nextDouble() < 0.6 ? 0 : 1;
			float giro = (float) (r.nextDouble() * 360);
			List<Carro> lugares = new ArrayList<>();
			for (double[] l : new double[][] {{1.2, 1.55}, {-1.2, 1.55}, {1.2, -1.55}, {-1.2, -1.55}, {0, 1.6}, {0, -1.6}, {2.6, 0}, {-2.6, 0}}) {
				double ao = (i == 0 ? 1 : -1) * l[0];
				double lado = l[1];
				lugares.add(peca(TipoDeCarro.PECA_RODA_DE_CARRO, c.x() + fx * ao + dx * lado, c.z() + fz * ao + dz * lado, chao, giro, 90, 0,
						Math.max(1, c.ferrugem()), rodas, 0, s));
			}
			pecas.add(new JuntoDosCarros.Solta(lugares));
		}
	}

	/**
	 * ⛑ 16/10/2026 (a revisão): AS RODAS DO CARRO DO MEIO-FIO da oficina (o NaFrente, desmontado: sem as rodas em 60%) também DEITADAS, no
	 * chão da rua dele. Antes ele levava as peças da ficha (JuntoDosCarros.doCarro), onde a roda podia sair de pé, o que a ressalva 4 do dono
	 * recusou. Um sorteio só delas (as peças de dentro da oficina não mudam).
	 */
	static List<JuntoDosCarros.Solta> pecasDaFrente(Predio p, List<Carro> naFrente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL ^ 0xF2E7_E00L));
		List<JuntoDosCarros.Solta> pecas = new ArrayList<>();
		for (Carro c : naFrente) {
			if (c.rodas() == 2) {
				rodasDeitadas(c, c.chao(), r, pecas);
			}
		}
		return pecas;
	}

	/** Até onde o carro do meio-fio fica do lote da oficina (o NaFrente: o meio-fio a até 12 da fachada) mais o alcance das peças dele. */
	static final int ALCANCE_DA_FRENTE = 12 + TipoDeCarro.ALCANCE_DA_RUA + 4;

	private static void embaralhar(List<int[]> l, SplittableRandom r) {
		for (int i = l.size() - 1; i > 0; i--) {
			int j = r.nextInt(i + 1);
			int[] a = l.get(i);
			l.set(i, l.get(j));
			l.set(j, a);
		}
	}

	/**
	 * As peças das oficinas que encostam no chunk (as dos carros delas, pela lista guardada) e as rodas deitadas do carro do meio-fio delas
	 * (pecasDaFrente).
	 */
	public static List<JuntoDosCarros.Solta> pecasPerto(Rodovias rodovias, int x0, int z0) {
		List<JuntoDosCarros.Solta> lista = new ArrayList<>();
		int a = ALCANCE_DA_FRENTE;
		for (Planta planta : rodovias.plantasPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.OFICINA) {
					continue;
				}
				if (p.encosta(x0, z0, x0 + 15, z0 + 15, 3)) {
					Volume v = rodovias.volume(p, planta.explosoes());
					lista.addAll(pecas(p, v, doPredio(p, () -> v)));
				}
				if (p.encosta(x0, z0, x0 + 15, z0 + 15, a)) {
					lista.addAll(pecasDaFrente(p, NaFrente.doPredio(rodovias, p)));
				}
			}
		}
		return lista;
	}

	/**
	 * Os carros que NÃO são de uma oficina (dentro do lote de uma OFICINA perto, ou o carro do meio-fio dela): as peças da ficha
	 * (JuntoDosCarros.doCarro) são só deles; os da oficina têm as rodas deitadas daqui (pecas e pecasDaFrente).
	 */
	public static List<Carro> foraDasOficinas(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		List<Predio> oficinas = new ArrayList<>();
		List<Carro> daFrente = new ArrayList<>();
		int a = ALCANCE_DA_FRENTE;
		for (Planta planta : rodovias.plantasPerto(x0 - a, z0 - a, x0 + 15 + a, z0 + 15 + a)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.OFICINA && p.encosta(x0, z0, x0 + 15, z0 + 15, a)) {
					oficinas.add(p);
					daFrente.addAll(NaFrente.doPredio(rodovias, p));
				}
			}
		}
		if (oficinas.isEmpty()) {
			return carros;
		}
		List<Carro> fora = new ArrayList<>();
		for (Carro c : carros) {
			boolean dentro = daFrente.contains(c);
			for (Predio p : oficinas) {
				dentro |= p.contem((int) Math.floor(c.x()), (int) Math.floor(c.z()));
			}
			if (!dentro) {
				fora.add(c);
			}
		}
		return fora;
	}
}
