package com.devilsden.carros;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O VEÍCULO NA FRENTE DO PRÉDIO DELE (ajuste do M4a; proposta do agente, no plano de 06/10/2026: "os de
 * serviço... ficam também perto dos prédios deles"): no meio-fio da rua da fachada, com uma chance por prédio:
 * a viatura na delegacia (25%, a porta aberta em 40%), a ambulância no hospital (30%, a porta de trás aberta em
 * 35%), o caminhão de bombeiro no quartel (10%), o escolar na escola (30%), o caminhão-baú no mercado (15%) e
 * no galpão (20%), a moto na loja, na farmácia e na conveniência (12%) e, desde 16/10/2026, o carro desmontado na oficina mecânica (50%:
 * o hatch, o sedã, a picape ou a van, sem as rodas ou nos aros). O lugar é o meio da fachada ou, se ali
 * encosta num carro da rua (Frota) ou no mobiliário dela (o ponto de ônibus), mais adiante ao longo da fachada;
 * se nada serve, fica sem. Conta pura (CarrosTest): os dois chunks concordam.
 */
public final class NaFrente {
	private static final Map<Long, List<Carro>> GUARDADOS = new ConcurrentHashMap<>();

	private NaFrente() {
	}

	/** Esquece os carros guardados (o mundo novo: DevilsDenCarros.esquecerOMundo; os testes). */
	static void esquecer() {
		GUARDADOS.clear();
	}

	/** Os prédios que podem ter um veículo na frente. */
	public static boolean temCarros(Predio.Tipo tipo) {
		return switch (tipo) {
			case DELEGACIA, HOSPITAL, BOMBEIROS, ESCOLA, MERCADO, GALPAO, LOJA, FARMACIA, CONVENIENCIA, OFICINA -> true;
			default -> false;
		};
	}

	/** O veículo na frente do prédio (zero ou um), sorteado uma vez e guardado. */
	public static List<Carro> doPredio(Rodovias rodovias, Predio p) {
		if (!temCarros(p.tipo())) {
			return List.of();
		}
		if (GUARDADOS.size() > 4096) {
			GUARDADOS.clear();
		}
		return GUARDADOS.computeIfAbsent(p.semente(), k -> {
			Set<Trecho> perto = new HashSet<>();
			int[] m = fachada(p);
			perto.addAll(rodovias.trechosPerto(m[0] - 12, m[1] - 12, m[0] + 12, m[1] + 12));
			Function<Trecho, List<double[]>> reservas = t -> {
				Sinalizacao s = rodovias.sinalizacaoDe(t);
				List<double[]> r = new java.util.ArrayList<>(s != null ? s.reservas(t) : List.of());
				// os bloqueios policiais (M4A3): o veículo da frente também não encosta neles
				r.addAll(rodovias.reservasDosBloqueios(t));
				return r;
			};
			List<Carro> carros = sortear(p, List.copyOf(perto), rodovias.greide(), rodovias.desgaste(), t -> Frota.cidade(rodovias, t),
					t -> Frota.daEstrada(rodovias, t), reservas);
			if (p.tipo() != Predio.Tipo.DELEGACIA) {
				return carros;
			}
			// o ônibus de presos na frente da delegacia (M4A3): 8%, num sorteio próprio, sem encostar na viatura
			Carro onibus = onibusNaDelegacia(p, List.copyOf(perto), rodovias.greide(), rodovias.desgaste(), t -> Frota.cidade(rodovias, t),
					t -> Frota.daEstrada(rodovias, t), reservas, carros);
			if (onibus == null) {
				return carros;
			}
			List<Carro> com = new java.util.ArrayList<>(carros);
			com.add(onibus);
			return List.copyOf(com);
		});
	}

	/** O ponto (x, z) do meio da fachada, logo fora do lote, e a normal para fora {x, z, nx, nz}. */
	static int[] fachada(Predio p) {
		int cx = (p.x0() + p.x1()) / 2;
		int cz = (p.z0() + p.z1()) / 2;
		return switch (p.frente()) {
			case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
			case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
			case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
			case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
		};
	}

	static List<Carro> sortear(Predio p, List<Trecho> trechos, Greide greide, Desgaste desgaste, Function<Trecho, Frota.Cidade> cidades,
			Function<Trecho, List<Carro>> daRua, Function<Trecho, List<double[]>> reservas) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ 0xCA77_0008L));
		double u = r.nextDouble();
		double desvio = (r.nextDouble() - 0.5) * 4;
		Frota.Sorteio sorteio = Frota.sorteio(r, 0, false);
		double uPorta = r.nextDouble();
		double chance = switch (p.tipo()) {
			// a viatura na delegacia (M4A3, 15/10/2026): de 25% para 45% (só o limiar sobe; o sorteio é o mesmo: as de antes ficam onde estavam)
			case DELEGACIA -> 0.45;
			case HOSPITAL, ESCOLA -> 0.30;
			case BOMBEIROS -> 0.10;
			case MERCADO -> 0.15;
			case GALPAO -> 0.20;
			// a oficina mecânica (16/10/2026): o carro esperando o conserto no meio-fio (o sorteio de antes; a oficina é tipo novo)
			case OFICINA -> 0.5;
			default -> 0.12;
		};
		if (u >= chance) {
			return List.of();
		}
		TipoDeCarro tipo = switch (p.tipo()) {
			case DELEGACIA -> TipoDeCarro.POLICIA;
			case HOSPITAL -> TipoDeCarro.AMBULANCIA;
			case BOMBEIROS -> TipoDeCarro.BOMBEIRO;
			case ESCOLA -> TipoDeCarro.ONIBUS;
			case MERCADO, GALPAO -> TipoDeCarro.CAMINHAO_BAU;
			case OFICINA -> new TipoDeCarro[] {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN}[(int) ((sorteio.semente() >>> 3) & 3)];
			default -> TipoDeCarro.MOTO;
		};
		if (p.tipo() == Predio.Tipo.OFICINA) {
			// o da oficina, desmontado: sem as rodas (60%) ou só nos aros, o porta-malas aberto em 30% (pela semente do sorteio: nada mais sai do r)
			int rodas = ((sorteio.semente() >>> 9) & 7) < 5 ? 2 : 1;
			int malas = ((sorteio.semente() >>> 13) & 7) < 3 && (tipo.portas >> 2 & 1) != 0 ? 2 : -1;
			sorteio = new Frota.Sorteio(sorteio.cor(), sorteio.cor2(), sorteio.ferrugem(), sorteio.vidro(), rodas, malas, sorteio.portaFaltando(),
					sorteio.extras(), false, sorteio.giro(), sorteio.semente());
		}
		// a rua da fachada: a mais perto, paralela a ela, com o meio-fio a até 12 blocos
		int[] m = fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : trechos) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (q == null || Math.abs(q.lado()) > 12 || q.estacao() < 6 || q.estacao() > t.comprimento() - 6) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return List.of();
		}
		Via via = rua.via();
		int ladoDoPredio = pos.lado() >= 0 ? 1 : -1;
		double lado = ladoDoPredio * (via == Via.AVENIDA ? Math.min(4.4, via.meiaPista - tipo.largura / 32.0 - 0.1)
				: Math.min(1.55, via.meiaPista - tipo.largura / 32.0 + 0.05));
		// a porta aberta: a da viatura (a do motorista) e a de trás da ambulância; os outros, como sorteou
		int aberta = tipo == TipoDeCarro.POLICIA ? (uPorta < 0.4 ? 0 : -1) : tipo == TipoDeCarro.AMBULANCIA ? (uPorta < 0.35 ? 2 : -1) : sorteio.portaAberta();
		sorteio = new Frota.Sorteio(sorteio.cor(), sorteio.cor2(), sorteio.ferrugem(), sorteio.vidro(), sorteio.rodas(), aberta, sorteio.portaFaltando(),
				sorteio.extras(), false, sorteio.giro(), sorteio.semente());
		Frota.Cidade cidade = cidades.apply(rua);
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA
				: cidade != null && cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		// ao longo da fachada: o meio (com o desvio sorteado) e, se ali não serve, 6 e 12 blocos para um lado ou o outro
		int meiaFachada = (m[2] != 0 ? p.z1() - p.z0() : p.x1() - p.x0()) / 2;
		List<double[]> reservadas = reservas.apply(rua);
		List<Carro> outros = daRua.apply(rua);
		for (double passo : new double[] {0, 6, -6, 12, -12}) {
			if (Math.abs(desvio + passo) > Math.max(0, meiaFachada - 2)) {
				continue;
			}
			Carro c = Frota.naPista(rua, greide, desgaste, sorteio, tipo, pos.estacao() + desvio + passo, lado, ladoDoPredio, lugar, cidade);
			if (c == null) {
				continue;
			}
			if (tipo == TipoDeCarro.ONIBUS) {
				// na escola, o escolar
				Pinturas.Pintura e = Pinturas.escolar(tipo, new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0x7147_0002L)));
				c = c.comPintura(e.cor(), e.cor2(), e.extras());
			}
			if (!Frota.encosta(c, rua, reservadas) && !encostaEmAlgum(c, outros)) {
				return List.of(c);
			}
		}
		return List.of();
	}

	/** A chance do ônibus de presos na frente da delegacia (M4A3; proposta do agente). */
	static final double ONIBUS_NA_DELEGACIA = 0.08;

	/**
	 * O ÔNIBUS DE PRESOS na frente da delegacia (M4A3): em ONIBUS_NA_DELEGACIA delas (o sal 0xCA77_0022L), no meio-fio da rua da fachada,
	 * com a pintura de presídio (as grades), nos lugares de 0, ±8 e ±14 blocos do meio da fachada: o primeiro que não encosta no mobiliário,
	 * nos carros da rua nem na viatura. Null se não tem ou não coube.
	 */
	static Carro onibusNaDelegacia(Predio p, List<Trecho> trechos, Greide greide, Desgaste desgaste, Function<Trecho, Frota.Cidade> cidades,
			Function<Trecho, List<Carro>> daRua, Function<Trecho, List<double[]>> reservas, List<Carro> daFrente) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(p.semente() ^ 0xCA77_0022L));
		if (r.nextDouble() >= ONIBUS_NA_DELEGACIA) {
			return null;
		}
		Frota.Sorteio sorteio = Frota.sorteio(r, 0, false);
		sorteio = new Frota.Sorteio(sorteio.cor(), sorteio.cor2(), sorteio.ferrugem(), sorteio.vidro(), sorteio.rodas(), -1, -1, sorteio.extras(), false,
				sorteio.giro(), sorteio.semente());
		int[] m = fachada(p);
		Trecho rua = null;
		Povoados.Posicao pos = null;
		for (Trecho t : trechos) {
			Povoados.Posicao q = Povoados.posicao(t, m[0] + 0.5, m[1] + 0.5);
			if (q == null || Math.abs(q.lado()) > 12 || q.estacao() < 8 || q.estacao() > t.comprimento() - 8) {
				continue;
			}
			double[] dir = Povoados.direcaoNaEstacao(t, q.estacao());
			if (Math.abs(dir[0] * m[2] + dir[1] * m[3]) > 0.3) {
				continue;
			}
			if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
				rua = t;
				pos = q;
			}
		}
		if (rua == null) {
			return null;
		}
		TipoDeCarro tipo = TipoDeCarro.ONIBUS;
		Via via = rua.via();
		int ladoDoPredio = pos.lado() >= 0 ? 1 : -1;
		double lado = ladoDoPredio * Math.min(via.meiaPista - 1, via.meiaPista - tipo.largura / 32.0 - 0.05);
		Frota.Cidade cidade = cidades.apply(rua);
		Mistura.Lugar lugar = via == Via.AVENIDA ? Mistura.Lugar.AVENIDA
				: cidade != null && cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		List<double[]> reservadas = reservas.apply(rua);
		List<Carro> outros = new java.util.ArrayList<>(daRua.apply(rua));
		outros.addAll(daFrente);
		for (double passo : new double[] {0, 8, -8, 14, -14}) {
			Carro c = Frota.naPista(rua, greide, desgaste, sorteio, tipo, pos.estacao() + passo, lado, ladoDoPredio, lugar, cidade);
			if (c == null) {
				continue;
			}
			Pinturas.Pintura e = Pinturas.presidio(tipo, cidade != null ? cidade.semente() : p.semente(),
					new SplittableRandom(Povoados.mistura(sorteio.semente() ^ 0x7147_0003L)));
			c = c.comPintura(e.cor(), e.cor2(), e.extras());
			if (!Frota.encosta(c, rua, reservadas) && !encostaEmAlgum(c, outros)) {
				return c;
			}
		}
		return null;
	}

	/** Os blocos do carro encostam nos de algum outro? */
	static boolean encostaEmAlgum(Carro c, List<Carro> outros) {
		Set<Long> meus = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			meus.add(chave(cel.x(), cel.z()));
		}
		for (Carro o : outros) {
			if (Math.hypot(o.x() - c.x(), o.z() - c.z()) > 16) {
				continue;
			}
			for (Pegada.Celula cel : Pegada.celulas(o)) {
				if (meus.contains(chave(cel.x(), cel.z()))) {
					return true;
				}
			}
		}
		return false;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}
}
