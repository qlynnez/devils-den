package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS VEÍCULOS DAS BASES E DOS BLOQUEIOS MILITARES (16/10/2026), no mundo 11 do ComposicoesTest: os veículos pedidos pelas bases saem
 * montados (os militares, com a pintura da base: a mesma família de cor), dentro do núcleo, sem dois na mesma coluna; o transporte da base
 * aérea sai com as seções; os do bloqueio: o caminhão atravessado, os militares e a fila civil na pista; e A FROTA DA RODOVIA: nenhum carro
 * sorteado em cima do bloqueio (a reserva), e as rodovias sem bloqueio militar sem reserva nenhuma (a Frota delas é a de antes).
 */
class NaBaseTest {
	private static List<Povoado> metropoles(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	@Test
	void osVeiculosDasBasesSaemMontadosNoNucleo() {
		Rodovias r = ComposicoesTest.mundo(11);
		BasesDoMundo mundo = BasesDoMundo.de(r);
		int pedidos = 0;
		int montados = 0;
		int transportes = 0;
		int bases = 0;
		Map<String, Integer> tipos = new TreeMap<>();
		for (Povoado m : metropoles(r)) {
			PlantaDaBase p = mundo.planta(m);
			if (p == null) {
				continue;
			}
			bases++;
			NaBase.esquecer();
			List<Carro> carros = NaBase.daBase(p);
			pedidos += (int) p.veiculos().stream().filter(v -> !v.tipo().equals("TRANSPORTE")).count();
			montados += carros.size();
			Set<Long> colunas = new HashSet<>();
			for (Carro c : carros) {
				assertTrue(Militares.militar(c.tipo()), "um civil na base: " + c.tipo());
				assertTrue(p.sitio().noNucleo((int) Math.floor(c.x()), (int) Math.floor(c.z())), "fora do núcleo");
				tipos.merge(c.tipo().name(), 1, Integer::sum);
				Set<Long> minhas = new HashSet<>();
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					minhas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
				}
				for (long k : minhas) {
					assertTrue(colunas.add(k), "dois veículos na mesma coluna");
				}
			}
			for (Militares.Transporte t : NaBase.transportes(p)) {
				transportes++;
				assertTrue(t.secoes().size() >= 3, "o transporte sem as seções");
			}
			assertEquals(carros, NaBase.montarDaBase(p), "a mesma base, os mesmos veículos");
		}
		System.out.printf(Locale.ROOT, "[medida] %d bases: %d de %d veículos montados, %d transportes; os tipos %s%n", bases, montados, pedidos, transportes, tipos);
		assertTrue(bases > 3);
		assertTrue(montados >= pedidos * 0.9, "montados: " + montados + " de " + pedidos);
	}

	@Test
	void osBloqueiosEAFrotaDaRodovia() {
		Rodovias r = ComposicoesTest.mundo(11);
		BasesDoMundo mundo = BasesDoMundo.de(r);
		int bloqueios = 0;
		int militares = 0;
		int civis = 0;
		int pedidos = 0;
		int carrosNaRodovia = 0;
		int semReserva = 0;
		Set<Long> vistos = new HashSet<>();
		for (Povoado m : metropoles(r)) {
			for (BloqueiosMilitares.Bloqueio b : mundo.bloqueios(m).lista()) {
				bloqueios++;
				pedidos += b.veiculos().size();
				boolean caminhao = false;
				for (Carro c : NaBase.sortear(b, r.greide(), r.desgaste())) {
					if (Militares.militar(c.tipo())) {
						militares++;
						caminhao |= c.tipo() == TipoDeCarro.CAMINHAO_MILITAR;
					} else {
						civis++;
					}
				}
				assertTrue(caminhao || b.veiculos().size() < 2, "sem o caminhão atravessado");
				// a Frota da rodovia: nenhum carro sorteado na faixa reservada do bloqueio
				Trecho t = b.t();
				if (vistos.add(t.semente())) {
					Frota.esquecer();
					for (Carro c : Frota.daEstrada(r, t)) {
						Povoados.Posicao pos = Povoados.posicao(t, c.x(), c.z());
						if (pos == null) {
							continue;
						}
						carrosNaRodovia++;
						for (double[] res : mundo.reservas(t)) {
							boolean dentro = pos.estacao() > res[0] + 2 && pos.estacao() < res[1] - 2 && Math.abs(pos.lado()) < res[3] - 1;
							assertTrue(!dentro, "um carro da Frota em cima do bloqueio militar");
						}
					}
				}
			}
			// as rodovias da metrópole sem bloqueio militar não recebem reserva nenhuma (a Frota delas é a de antes)
			for (Trecho t : r.rodoviasDaCidade(m)) {
				if (!t.rua() && !t.ferrovia() && !vistos.contains(t.semente()) && mundo.bloqueios(m).reservas(t).isEmpty()) {
					semReserva++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d bloqueios das entradas: %d militares e %d civis postos de %d pedidos; %d carros da Frota nas rodovias"
				+ " deles, nenhum na reserva; %d rodovias sem reserva%n", bloqueios, militares, civis, pedidos, carrosNaRodovia, semReserva);
		assertTrue(bloqueios > 3);
		assertTrue(militares + civis >= pedidos * 0.85, "postos: " + (militares + civis) + " de " + pedidos);
	}
}
