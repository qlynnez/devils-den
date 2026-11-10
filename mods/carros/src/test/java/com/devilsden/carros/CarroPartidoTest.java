package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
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
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;

/**
 * O CARRO PARTIDO AO MEIO (a decoração parte 3, a frente 1C, 18/10/2026; CarroPartido): nas rodovias do mundo 11 (as do RodoviasDeAntesTest),
 * o λ por caminhada de 10 km de rodovia contra a meta do plano (≈ 0,15, o teto 0,3); as duas metades perto do carro, na cor dele, sem dividir
 * célula, com a célula do meio; e no chunk do carro (Estacionar.veiculosDoChunk) o carro sai e as metades entram. A Frota não muda (o
 * RodoviasDeAntesTest guarda as digitais dela, iguais). E A PROVA DO LIMITE de toda a parte 3 (a frente 1C) nos chunks.
 */
class CarroPartidoTest {
	/** Um carro partido das rodovias do mundo 11 e o trecho dele. */
	record Achado(Carro carro, Trecho trecho) {
	}

	/** O mundo 11 e os carros partidos das rodovias dele, contados uma vez (os dois testes usam os mesmos: os guardados da Frota servem). */
	private static Rodovias mundo;
	private static List<Achado> achados;
	private static int rodovias;
	private static double km;
	private static int candidatos;

	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		mundo = null;
		achados = null;
		DevilsDenCarros.esquecerOMundo();
	}

	static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = ComposicoesTest.mundo(11);
		}
		return mundo;
	}

	/** Os carros partidos das rodovias em volta das metrópoles do mundo 11 (até 420 blocos da borda: as do RodoviasDeAntesTest). */
	static synchronized List<Achado> achados() {
		if (achados != null) {
			return achados;
		}
		Rodovias r = mundo();
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			int a = m.raio() + 420;
			for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
				if (!t.rua() && !t.ferrovia()) {
					trechos.put(t.semente(), t);
				}
			}
		}
		List<Achado> l = new ArrayList<>();
		double soma = 0;
		int cand = 0;
		for (Trecho t : trechos.values()) {
			soma += t.comprimento() / 1000.0;
			for (Carro c : Frota.daEstrada(r, t)) {
				int f = c.amassado(Amassado.Zona.FRENTE);
				cand += c.tipo() == TipoDeCarro.SEDA && c.deRodas() && c.fila() == 0 && (f == Amassado.PAREDE || f == Amassado.QUINA_E
						|| f == Amassado.QUINA_D || f == 7) ? 1 : 0;
				if (CarroPartido.partido(c)) {
					l.add(new Achado(c, t));
				}
			}
		}
		rodovias = trechos.size();
		km = soma;
		candidatos = cand;
		achados = List.copyOf(l);
		return achados;
	}

	@Test
	void osCarrosPartidosDasRodovias() {
		Rodovias r = mundo();
		int partidos = 0;
		int conferidosNoChunk = 0;
		for (Achado achado : achados()) {
			Carro c = achado.carro();
			Trecho t = achado.trecho();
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
		double lambda = partidos / km * 10;
		System.out.printf(Locale.ROOT, "[medida] o carro partido em %d rodovias (%.0f km): %d de %d sedãs sozinhos de frente batida pesada; λ = %.3f por "
				+ "caminhada de 10 km (a meta 0,15, o teto 0,3); %d conferidos no chunk%n", rodovias, km, partidos, candidatos, lambda,
				conferidosNoChunk);
		assertTrue(partidos >= 4, "poucos carros partidos para medir");
		assertTrue(lambda > 0.07 && lambda <= 0.3, "o λ do carro partido: " + lambda);
	}

	/**
	 * A PROVA DO LIMITE da parte 3 (18/10/2026): nos chunks de 2 metrópoles do mundo 11 e das rodovias em volta (os do VariacoesTest) e, desde
	 * a revisão da 1C (18/10/2026), nos 3 x 3 chunks em volta de cada carro partido das rodovias e de cada caminhão de 3 aterros (sem eles, a
	 * amostra não tinha nenhum sedã trocado nem caminhão do aterro), o veiculosDoChunk de hoje é o da regra de antes da parte 3
	 * (Estacionar.semAParte3, o das digitais de antes) MENOS os sedãs partidos e MAIS os veículos da parte 3 (as metades, as motos da polícia,
	 * os patinetes, o fora de estrada, o caminhão do aterro): nada de antes muda de lugar nem de jeito. E cada veículo da parte 3 sai INTEIRO
	 * (todo chunk com uma célula dele o lista: o Estacionar só põe os blocos do próprio chunk) e SEM ENCOSTAR em nenhum outro veículo do chunk.
	 */
	@Test
	void aParte3SoAcrescentaOsDelaETrocaOsPartidos() {
		Rodovias r = mundo();
		Set<TipoDeCarro> daParte3 = Set.of(TipoDeCarro.PECA_METADE_DIANTEIRA, TipoDeCarro.PECA_METADE_TRASEIRA, TipoDeCarro.MOTO_DA_POLICIA,
				TipoDeCarro.PATINETE, TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA);
		Set<Long> chunks = new LinkedHashSet<>();
		int metro = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			if (metro++ >= 2) {
				break;
			}
			int a = m.raio() + 200;
			for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
					chunks.add(chave(x0 >> 4, z0 >> 4));
				}
			}
		}
		for (Achado p : achados()) {
			emVolta(chunks, p.carro());
		}
		// 3 aterros com o tombado (o caminhão deitado, o de alcance maior)
		AterrosSanitariosDoMundo am = AterrosSanitariosDoMundo.de(r);
		int aterros = 0;
		for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
			PlantaDoAterroSanitario p = am.planta(m);
			if (p == null || aterros >= 3) {
				continue;
			}
			List<Carro> l = NoAterroSanitario.daPlanta(p);
			if (l.stream().noneMatch(c -> Math.abs(c.rolagem()) == 90)) {
				continue;
			}
			aterros++;
			for (Carro c : l) {
				emVolta(chunks, c);
			}
		}
		int novos = 0;
		int trocados = 0;
		int lixoDoAterro = 0;
		Map<Carro, Set<Long>> listados = new HashMap<>();
		for (long k : chunks) {
			final int cx = (int) (k >> 32) * 16;
			final int cz = (int) k * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15);
			List<Carro> antes = Estacionar.semAParte3(() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros());
			// ⛑ 30/10/2026 (a frente 2C): a prova da parte 3 na regra de antes da 2C (a 2C tem a prova dela: o Frente2CTest); ⛑ 06/11/2026 (a frente
			// 4C): e na da 4C (as trocas no lugar dela, a viatura com os acessórios e o jipe carregado, mudariam os de antes; a prova dela é o
			// Frente4CTest.aRegraDeAntesSaiExataEA4CSoAcrescentaOsDela)
			List<Carro> hoje = RegraDa2C.naRegraDeAntes(() -> RegraDa3C.naRegraDeAntes(() -> RegraDa4C.naRegraDeAntes(
					() -> Estacionar.veiculosDoChunk(r, cx, cz, q, false).carros())));
			Set<Long> partidos = CarroPartido.perto(r, cx, cz, cx + 15, cz + 15).partidos();
			List<Carro> esperados = new ArrayList<>(antes);
			trocados += (int) esperados.stream().filter(c -> c.tipo() == TipoDeCarro.SEDA && partidos.contains(c.semente())).count();
			esperados.removeIf(c -> c.tipo() == TipoDeCarro.SEDA && partidos.contains(c.semente()));
			List<Carro> doAterro = NoAterroSanitario.perto(r, cx, cz, cx + 15, cz + 15);
			lixoDoAterro += doAterro.size();
			List<Carro> daParte3NoChunk = hoje.stream().filter(c -> daParte3.contains(c.tipo()) || doAterro.contains(c)).toList();
			novos += daParte3NoChunk.size();
			List<Carro> deHoje = new ArrayList<>(hoje);
			deHoje.removeIf(c -> daParte3.contains(c.tipo()) || doAterro.contains(c));
			assertEquals(esperados, deHoje, "o chunk (" + cx + ", " + cz + "): os veículos de antes mudaram com a parte 3");
			for (Carro v : daParte3NoChunk) {
				listados.computeIfAbsent(v, x -> new HashSet<>()).add(k);
				List<Carro> outros = new ArrayList<>(hoje);
				outros.remove(v);
				assertFalse(NaFrente.encostaEmAlgum(v, outros), "o chunk (" + cx + ", " + cz + "): " + v + " encosta noutro veículo");
			}
		}
		// inteiro: todo chunk da amostra com uma célula do veículo o lista
		int inteiros = 0;
		for (Map.Entry<Carro, Set<Long>> e : listados.entrySet()) {
			Set<Long> dasCelulas = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(e.getKey())) {
				dasCelulas.add(chave(Math.floorDiv(cel.x(), 16), Math.floorDiv(cel.z(), 16)));
			}
			if (!chunks.containsAll(dasCelulas)) {
				continue;
			}
			Set<Long> faltam = new HashSet<>(dasCelulas);
			faltam.removeAll(e.getValue());
			assertTrue(faltam.isEmpty(), e.getKey() + ": um chunk com um pedaço dele não o põe (sai cortado); os chunks que faltam: " + faltam.size());
			inteiros++;
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite da parte 3: %d chunks (2 metrópoles e as rodovias em volta, os 3 x 3 de %d carros partidos e "
				+ "dos caminhões de %d aterros); %d listagens de veículos da parte 3 (%d de caminhões do aterro), %d de sedãs partidos trocados; o resto, "
				+ "igual; %d veículos da parte 3, %d conferidos inteiros, nenhum encostado%n", chunks.size(), achados().size(), aterros, novos,
				lixoDoAterro, trocados, listados.size(), inteiros);
		assertTrue(novos > 0, "nenhum veículo da parte 3 nos chunks");
		assertTrue(trocados > 0, "nenhum sedã partido trocado na amostra");
		assertTrue(lixoDoAterro > 0, "nenhum caminhão do aterro na amostra");
	}

	/** Os 3 x 3 chunks em volta do chunk do meio do veículo. */
	private static void emVolta(Set<Long> chunks, Carro c) {
		int cx = Math.floorDiv(c.mestreX(), 16);
		int cz = Math.floorDiv(c.mestreZ(), 16);
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				chunks.add(chave(cx + i, cz + j));
			}
		}
	}

	private static long chave(int cx, int cz) {
		return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
	}
}
