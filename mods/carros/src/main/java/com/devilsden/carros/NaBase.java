package com.devilsden.carros;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.militar.QuedasDeHelicoptero;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * OS VEÍCULOS DAS BASES MILITARES E DOS BLOQUEIOS MILITARES (16/10/2026): os que o desenho da base pediu (PlantaDaBase.veiculos: as
 * viaturas do pátio, o veículo do hangar, o helicóptero do heliponto, o transporte e o caça da base aérea) e os dos bloqueios
 * (BloqueiosMilitares: o caminhão atravessado, o jipe, o blindado e a fila de carros civis), pela API dos militares (Militares.montar, o
 * transporte; a pintura pela semente da base ou do bloqueio: os veículos do mesmo lugar combinam). Na rodovia, a pose pela Frota
 * (Frota.naPista: o chão e a inclinação da pista; o militar refeito por cima com o estado dele). Um veículo que encostaria num anterior do
 * mesmo lugar (a Pegada) fica sem. Posto pelo gancho Estrada.DEPOIS, depois dos de antes, só as células do chunk e só onde está livre
 * (Estacionar.colocar). Conta pura, guardada (NaBaseTest).
 */
public final class NaBase implements Estrada.DepoisDasRuinas {
	static final long SAL = 0xCA77_0BA5L;
	/** A frente 2B da decoração parte 3 (30/10/2026): o amassado do carro batido do bloqueio rompido e o helicóptero da queda no ermo. */
	static final long SAL_DO_ROMPIDO = 0xCA77_0058L;
	static final long SAL_DA_QUEDA = 0xCA77_0059L;
	private static final Map<Long, List<Carro>> CARROS = new ConcurrentHashMap<>();
	private static final Map<Long, List<Militares.Transporte>> AVIOES = new ConcurrentHashMap<>();
	/** Os carros comuns da fila parada antes do bloqueio. */
	private static final TipoDeCarro[] DA_FILA = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN,
		TipoDeCarro.HATCH, TipoDeCarro.PICAPE_DUPLA, TipoDeCarro.CAMINHAO_BAU};

	/** Esquece os veículos guardados (o mundo novo; os testes). */
	static void esquecer() {
		CARROS.clear();
		AVIOES.clear();
	}

	/** Os veículos (os de terra e as aeronaves de uma peça) de uma base, montados uma vez e guardados. */
	public static List<Carro> daBase(PlantaDaBase p) {
		if (CARROS.size() > 512) {
			CARROS.clear();
		}
		return CARROS.computeIfAbsent(p.sitio().semente(), k -> montarDaBase(p));
	}

	/** Os aviões de transporte de uma base (a base aérea), montados uma vez e guardados. */
	public static List<Militares.Transporte> transportes(PlantaDaBase p) {
		if (AVIOES.size() > 512) {
			AVIOES.clear();
		}
		return AVIOES.computeIfAbsent(p.sitio().semente(), k -> {
			List<Militares.Transporte> t = new ArrayList<>();
			for (PlantaDaBase.Veiculo v : p.veiculos()) {
				if (v.tipo().equals("TRANSPORTE")) {
					t.add(Militares.transporte(v.transporte(), v.x(), v.z(), v.chao(), v.rumo(), v.grau(), p.sitio().semente(), v.semente()));
				}
			}
			return List.copyOf(t);
		});
	}

	/** A conta pura dos veículos de terra e das aeronaves de uma peça da base (o teste chama esta). */
	static List<Carro> montarDaBase(PlantaDaBase p) {
		List<Carro> carros = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		for (PlantaDaBase.Veiculo v : p.veiculos()) {
			if (v.tipo().equals("TRANSPORTE")) {
				continue;
			}
			TipoDeCarro t = tipo(v.tipo());
			if (t == null) {
				continue;
			}
			Carro c = Militares.montar(t, v.x(), v.z(), v.chao(), v.rumo(), v.grau(), p.sitio().semente(), v.semente());
			if (cabe(c, ocupadas)) {
				carros.add(c);
			}
		}
		return List.copyOf(carros);
	}

	private static TipoDeCarro tipo(String nome) {
		try {
			return TipoDeCarro.valueOf(nome);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	/** A pegada do veículo não encosta em nenhuma das ocupadas? (e, se não encosta, passa a ocupar) */
	private static boolean cabe(Carro c, Set<Long> ocupadas) {
		Set<Long> minhas = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			minhas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
		}
		for (long m : minhas) {
			if (ocupadas.contains(m)) {
				return false;
			}
		}
		ocupadas.addAll(minhas);
		return true;
	}

	/** Os veículos de um bloqueio militar, montados uma vez e guardados. */
	public static List<Carro> doBloqueio(BloqueiosMilitares.Bloqueio b, Rodovias rodovias) {
		if (CARROS.size() > 512) {
			CARROS.clear();
		}
		long chave = Povoados.mistura(b.cidade().semente() ^ (b.t() != null ? b.t().semente() : 0x0BA5EL) ^ Double.doubleToLongBits(b.estacao()) * 31);
		return CARROS.computeIfAbsent(chave, k -> sortear(b, rodovias.greide(), rodovias.desgaste()));
	}

	/** A conta pura dos veículos do bloqueio (o teste chama esta). */
	static List<Carro> sortear(BloqueiosMilitares.Bloqueio b, Greide greide, Desgaste desgaste) {
		List<Carro> carros = new ArrayList<>();
		Set<Long> ocupadas = new HashSet<>();
		long base = Povoados.mistura(b.cidade().semente() ^ SAL);
		for (BloqueiosMilitares.Veiculo v : b.veiculos()) {
			SplittableRandom r = new SplittableRandom(Povoados.mistura(v.semente() ^ SAL));
			TipoDeCarro tipo = v.civil() ? DA_FILA[r.nextInt(DA_FILA.length)] : tipo(v.tipo());
			if (tipo == null) {
				continue;
			}
			Carro c;
			if (v.naRodovia()) {
				if (v.s() < 4 || v.s() > v.t().comprimento() - 4) {
					continue;
				}
				Frota.Sorteio s = Frota.sorteio(r, 0, false);
				// o carro do bloqueio rompido batido na barreira (a frente 2B da decoração parte 3, 30/10/2026): a porta do motorista aberta
				int aberta = v.batido() ? 0 : v.civil() ? s.portaAberta() : -1;
				s = new Frota.Sorteio(s.cor(), s.cor2(), s.ferrugem(), s.vidro(), s.rodas(), aberta, v.civil() ? s.portaFaltando() : -1, s.extras(), false,
						v.giro(), s.semente());
				Carro pose = Frota.naPista(v.t(), greide, desgaste, s, tipo, v.s(), v.lado(), v.sentido(), Mistura.Lugar.RODOVIA, null);
				if (pose == null) {
					continue;
				}
				c = v.civil() ? pose : Militares.montar(tipo, pose.x(), pose.z(), pose.chao(), pose.rumo(), v.grau(), base, v.semente());
				if (v.batido()) {
					// o amassado da frente de hoje (o do bloqueio policial: o NoBloqueio), pelo sorteio próprio
					SplittableRandom q = new SplittableRandom(Povoados.mistura(v.semente() ^ SAL_DO_ROMPIDO));
					c = Amassado.coerente(c.comAmassado(Frota.juntar(c.amassado(), Amassado.sortear(Amassado.Situacao.DE_FRENTE, q, false))), q);
				}
				if (!v.civil() && c.deRodas()) {
					c = c.comAngulos(pose.inclinacao(), c.rolagem());
				}
			} else {
				c = v.civil() ? NaIndustria.deServico(tipo, v.semente(), v.x(), v.z(), v.chao(), v.rumo())
						: Militares.montar(tipo, v.x(), v.z(), v.chao(), v.rumo(), v.grau(), base, v.semente());
			}
			if (cabe(c, ocupadas)) {
				carros.add(c);
			} else if (v.civil() && v.naRodovia() && tipo != TipoDeCarro.HATCH) {
				// a revisão (16/10/2026): o carro da fila que encosta no da frente (o caminhão-baú tem 9,5 blocos e a fila anda de 7 em 7;
				// o NaBaseTest perdia ~13% dos veículos dos bloqueios assim) vira um hatch no mesmo lugar, com o mesmo sorteio
				Carro menor = Frota.naPista(v.t(), greide, desgaste, sorteioDaFila(v), TipoDeCarro.HATCH, v.s(), v.lado(), v.sentido(), Mistura.Lugar.RODOVIA, null);
				if (menor != null && cabe(menor, ocupadas)) {
					carros.add(menor);
				}
			}
		}
		return List.copyOf(carros);
	}

	/** O sorteio da pintura do carro civil da fila (o mesmo do sortear: a semente dele; a porta aberta ou faltando do civil). */
	private static Frota.Sorteio sorteioDaFila(BloqueiosMilitares.Veiculo v) {
		SplittableRandom r = new SplittableRandom(Povoados.mistura(v.semente() ^ SAL));
		r.nextInt(DA_FILA.length);
		Frota.Sorteio s = Frota.sorteio(r, 0, false);
		return new Frota.Sorteio(s.cor(), s.cor2(), s.ferrugem(), s.vidro(), s.rodas(), s.portaAberta(), s.portaFaltando(), s.extras(), false, v.giro(),
				s.semente());
	}

	/** Os veículos de terra (das bases e dos bloqueios militares) com o meio perto do retângulo (o alcance de um veículo). */
	public static List<Carro> perto(Rodovias rodovias, BasesDoMundo mundo, int x0, int z0, int x1, int z1) {
		int a = TipoDeCarro.ALCANCE_DA_RUA + 10;
		List<Carro> saida = new ArrayList<>();
		for (PlantaDaBase p : mundo.perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			// a frente 2C (30/10/2026): os caças em manutenção e as peças do hangar do caça (sem a 2C, os de antes); a frente 4C (05/11/2026): as
			// viaturas carregadas, o helicóptero amarrado e o de resgate, a pá do rotor, os veículos novos (sem a 4C, os de antes)
			for (Carro c : NaBase4C.daBase(p, NaBase2C.daBase(p, daBase(p)).veiculos())) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(c);
				}
			}
		}
		for (BloqueiosMilitares.Bloqueio b : mundo.bloqueiosPerto(x0, z0, x1, z1, a)) {
			// a frente 2C (30/10/2026): os pertences largados na revista (o porta-malas aberto, a bicicleta; sem a 2C, os de antes)
			for (Carro c : NaBase4C.doBloqueio(b, NaBase2C.doBloqueio(b, doBloqueio(b, rodovias)).veiculos())) {
				if (c.x() >= x0 - a && c.x() <= x1 + a + 1 && c.z() >= z0 - a && c.z() <= z1 + a + 1) {
					saida.add(c);
				}
			}
		}
		// o helicóptero da queda no ermo (a frente 2B da decoração parte 3, 30/10/2026)
		for (QuedasDeHelicoptero.Queda q : QuedasDeHelicoptero.de(rodovias).perto(x0 - a, z0 - a, x1 + a, z1 + a, 0)) {
			saida.add(daQueda(q));
		}
		return saida;
	}

	/**
	 * O HELICÓPTERO DA QUEDA (a frente 2B da decoração parte 3, 30/10/2026; a ficha MI 40): o Militares.montar no grau 2 (o destruído: a pintura
	 * da base, os amassados), no meio do assento da conta das Ruínas, o nariz para o fim do sulco, sem o rotor (arrancado na queda) e com a
	 * cauda partida; o JEITO da queda: de lado (90 graus), capotado com os esquis para cima (180), de nariz contra o espinho de rocha (a
	 * inclinação de 28 graus, o nariz para baixo) e o de perto do bloqueio, de lado, com a rede caída ao lado (a rede é das Ruínas).
	 */
	public static Carro daQueda(QuedasDeHelicoptero.Queda q) {
		TipoDeCarro t = TipoDeCarro.HELICOPTERO;
		SplittableRandom r = new SplittableRandom(Povoados.mistura(q.semente() ^ SAL_DA_QUEDA));
		Carro c = Militares.montar(t, q.x() + 0.5, q.z() + 0.5, q.y() + 1, q.rumo(), Militares.DESTRUIDO, q.base(), q.semente());
		int e = c.extras() & ~(t.bit("rotor") | t.bit("rotor_torto"));
		e = (e & ~t.bit("cauda")) | (r.nextDouble() < 0.8 ? t.bit("cauda_partida") : 0);
		float lado = r.nextBoolean() ? 90 : -90;
		Carro semRotor = c.comPintura(c.cor(), c.cor2(), e);
		return switch (q.jeito()) {
			case CAPOTADO -> semRotor.comAngulos(0, 180);
			case DE_NARIZ -> semRotor.comAngulos(-28, (float) (r.nextDouble() * 16 - 8));
			default -> semRotor.comAngulos(0, lado);
		};
	}

	@Override
	public boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		BasesDoMundo mundo = BasesDoMundo.de(rodovias);
		List<Carro> carros = perto(rodovias, mundo, x0, z0, x0 + 15, z0 + 15);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Carro c : carros) {
			// a frente 4C (05/11/2026): a pose do blindado da escotilha aberta (a fechada some: NaBase4C.pose); os outros, o repouso de sempre
			fez |= Estacionar.colocar(level, c, NaBase4C.pose(c), x0, z0, pos, null);
		}
		// as malas dos pertences largados na revista (a frente 2C), como os miúdos: só na célula livre, com a face de cima firme embaixo
		if (RegraDa2C.ativa()) {
			List<Miudos2C.Miudo> malas = new ArrayList<>();
			for (BloqueiosMilitares.Bloqueio b : mundo.bloqueiosPerto(x0, z0, x0 + 15, z0 + 15, 16)) {
				for (Miudos2C.Miudo m : NaBase2C.doBloqueio(b, doBloqueio(b, rodovias)).miudos()) {
					if (m.x() >= x0 && m.x() <= x0 + 15 && m.z() >= z0 && m.z() <= z0 + 15) {
						malas.add(m);
					}
				}
			}
			fez |= Estacionar.porMiudos2C(level, malas, pos);
		}
		// o avião de transporte da base aérea (as seções dele no chunk)
		for (PlantaDaBase p : mundo.perto(x0 - 40, z0 - 40, x0 + 55, z0 + 55, 0)) {
			for (Militares.Transporte t : transportes(p)) {
				fez |= t.colocar(level, x0, z0);
			}
		}
		return fez;
	}
}
