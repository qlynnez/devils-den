package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O CARRO PARTIDO AO MEIO (a decoração parte 3, a frente 1C, 18/10/2026; CarroPartido): nas rodovias do mundo 11 (as do RodoviasDeAntesTest),
 * o λ por caminhada de 10 km de rodovia contra a meta do plano (≈ 0,15, o teto 0,3); as duas metades perto do carro, na cor dele, sem dividir
 * célula, com a célula do meio; e no chunk do carro (Estacionar.veiculosDoChunk) o carro sai e as metades entram. A Frota não muda (o
 * RodoviasDeAntesTest guarda as digitais dela, iguais).
 */
class CarroPartidoTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void osCarrosPartidosDasRodovias() {
		Rodovias r = ComposicoesTest.mundo(11);
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			int a = m.raio() + 420;
			for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
				if (!t.rua() && !t.ferrovia()) {
					trechos.put(t.semente(), t);
				}
			}
		}
		double km = 0;
		int partidos = 0;
		int candidatos = 0;
		int conferidosNoChunk = 0;
		for (Trecho t : trechos.values()) {
			km += t.comprimento() / 1000.0;
			for (Carro c : Frota.daEstrada(r, t)) {
				int f = c.amassado(Amassado.Zona.FRENTE);
				candidatos += c.tipo() == TipoDeCarro.SEDA && c.deRodas() && c.fila() == 0 && (f == Amassado.PAREDE || f == Amassado.QUINA_E
						|| f == Amassado.QUINA_D || f == 7) ? 1 : 0;
				if (!CarroPartido.partido(c)) {
					continue;
				}
				partidos++;
				List<Carro> ms = CarroPartido.metades(c, t, r.greide(), r.desgaste());
				assertEquals(TipoDeCarro.PECA_METADE_DIANTEIRA, ms.get(0).tipo());
				assertEquals(TipoDeCarro.PECA_METADE_TRASEIRA, ms.get(1).tipo());
				Set<Long> celulas = new HashSet<>();
				for (Carro m : ms) {
					assertEquals(c.cor(), m.cor(), "a cor do carro");
					assertTrue(Math.hypot(m.x() - c.x(), m.z() - c.z()) < 3.5, m + ": longe do carro");
					assertTrue(Pegada.temMeio(m), m + ": sem a célula do meio");
					for (Pegada.Celula cel : Pegada.celulas(m)) {
						assertTrue(m.tipo() == TipoDeCarro.PECA_METADE_DIANTEIRA ? celulas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL)) || true
								: !celulas.contains(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL)),
								c + ": as metades dividem a célula " + cel);
					}
				}
				// no chunk do meio do carro: o carro sai, as metades entram
				int cx = Math.floorDiv(c.mestreX(), 16) * 16;
				int cz = Math.floorDiv(c.mestreZ(), 16) * 16;
				// (o carro fora do pedaço de pé da rodovia que termina numa metrópole não está no mundo: nem ele nem as metades)
				if (conferidosNoChunk < 12 && Frota.perto(r, cx, cz, cx + 15, cz + 15).contains(c)) {
					// sem os filtros da queda e da coleta (o carro engolido por eles sai com as metades: a conta do chunk de antes deles)
					List<Carro> doChunk = Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.NoChunk.NADA, false).carros();
					assertFalse(doChunk.stream().anyMatch(x -> x.tipo() == TipoDeCarro.SEDA && x.semente() == c.semente()), c + ": o carro partido no chunk");
					List<Carro> perto = doChunk.stream().filter(x -> x.tipo().name().startsWith("PECA_METADE") && Math.hypot(x.x() - c.x(), x.z() - c.z()) < 4)
							.toList();
					assertTrue(doChunk.containsAll(ms), c + ": as metades fora do chunk; as do chunk perto dele: " + perto + "; as da conta: " + ms);
					conferidosNoChunk++;
				}
			}
		}
		double lambda = partidos / km * 10;
		System.out.printf(Locale.ROOT, "[medida] o carro partido em %d rodovias (%.0f km): %d de %d sedãs sozinhos de frente batida pesada; λ = %.3f por "
				+ "caminhada de 10 km (a meta 0,15, o teto 0,3); %d conferidos no chunk%n", trechos.size(), km, partidos, candidatos, lambda,
				conferidosNoChunk);
		assertTrue(partidos >= 4, "poucos carros partidos para medir");
		assertTrue(lambda > 0.07 && lambda <= 0.3, "o λ do carro partido: " + lambda);
	}

	/**
	 * A PROVA DO LIMITE da parte 3 (18/10/2026): nos chunks de 2 metrópoles do mundo 11 e das rodovias em volta (os do VariacoesTest), o
	 * veiculosDoChunk de hoje é o da regra de antes da parte 3 (Estacionar.semAParte3, o das digitais de antes) MENOS os sedãs partidos e MAIS
	 * os veículos da parte 3 (as metades, as motos da polícia, os patinetes, o fora de estrada, o caminhão do aterro): nada de antes muda de
	 * lugar nem de jeito.
	 */
	@Test
	void aParte3SoAcrescentaOsDelaETrocaOsPartidos() {
		Rodovias r = ComposicoesTest.mundo(11);
		Set<TipoDeCarro> daParte3 = Set.of(TipoDeCarro.PECA_METADE_DIANTEIRA, TipoDeCarro.PECA_METADE_TRASEIRA, TipoDeCarro.MOTO_DA_POLICIA,
				TipoDeCarro.PATINETE, TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA);
		int chunks = 0;
		int novos = 0;
		int trocados = 0;
		int lixoDoAterro = 0;
		int metro = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			if (metro++ >= 2) {
				break;
			}
			int a = m.raio() + 200;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					final int cx = x0;
					final int cz = z0;
					QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
					List<Carro> antes = Estacionar.semAParte3(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros());
					List<Carro> hoje = Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros();
					Set<Long> partidos = CarroPartido.perto(r, cx, cz, cx + 15, cz + 15).partidos();
					List<Carro> esperados = new java.util.ArrayList<>(antes);
					trocados += (int) esperados.stream().filter(c -> c.tipo() == TipoDeCarro.SEDA && partidos.contains(c.semente())).count();
					esperados.removeIf(c -> c.tipo() == TipoDeCarro.SEDA && partidos.contains(c.semente()));
					List<Carro> deHoje = new java.util.ArrayList<>(hoje);
					List<Carro> doAterro = NoAterroSanitario.perto(r, cx, cz, cx + 15, cz + 15);
					lixoDoAterro += doAterro.size();
					novos += (int) deHoje.stream().filter(c -> daParte3.contains(c.tipo())).count() + doAterro.size();
					deHoje.removeIf(c -> daParte3.contains(c.tipo()) || doAterro.contains(c));
					assertEquals(esperados, deHoje, "o chunk (" + cx + ", " + cz + "): os veículos de antes mudaram com a parte 3");
					chunks++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da parte 3: %d chunks de 2 metrópoles e das rodovias em volta; %d veículos da parte 3 "
				+ "(%d caminhões do aterro), %d sedãs partidos trocados; o resto, igual%n", chunks, novos, lixoDoAterro, trocados);
		assertTrue(novos > 0, "nenhum veículo da parte 3 nos chunks");
	}
}
