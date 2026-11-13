package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * AS VARIAÇÕES RARAS DOS VEÍCULOS (a atualização de variação, a frente 1V, 17/10/2026; o plano da variação §5.2 E, F e G, §10): as frequências
 * por tipo (5.000 carros de cada), o λ por 10 km nas 252 rodovias do mundo 11 e nas ruas de 10 metrópoles, as regras do decorador, a carga
 * (as peças fora do veículo, as manchas cobrindo as peças), e as PROVAS de que o resto não mudou: os carros dos distritos do mundo 11 (o
 * NaIndustria.montar: a crítica, ponto 3, o sorteio da pintura não anda) e os veículos de antes dos chunks de 2 metrópoles e das rodovias em volta
 * (a projeção sem os acessórios e a porta aberta dos tipos com variação, sem o caminhão de lixo e sem o filtro da coleta) iguais aos do commit de
 * reserva (bbb0562), tirados com a mesma conta num teste temporário. Nenhuma checagem é de tempo: o custo só é impresso.
 */
class VariacoesTest {
	/** Os carros dos distritos (as plantas de 4 x 4 células de metrópole do mundo 11; 6 plantas, 141 veículos), no commit de reserva. */
	static final long DIGITAL_DOS_DISTRITOS = 0xA405AA58B7B211F7L;
	/**
	 * Os veículos de antes dos chunks de 2 metrópoles do mundo 11 e das rodovias em volta (7.645 carros, a projeção), no commit de reserva. Desde a
	 * integração da onda 1 (17/10/2026), na REGRA DE ANTES dos postes (RedeDaRodovia.naRegraDeAntes): a rede da 1E muda de propósito os carros das
	 * rodovias (o NoPoste com os regimes; a prova do limite dela está no RodoviasDeAntesTest).
	 */
	static final long DIGITAL_DOS_CHUNKS = 0x7B086732BFCA3CB0L;
	/**
	 * A mesma conta com a rede da rodovia (a integração da onda 1, 17/10/2026; o conflito entre a 1V e a 1E: a 1V tirou a DIGITAL_DOS_CHUNKS no
	 * commit de reserva, e a 1E muda os carros das rodovias em volta das metrópoles). A prova do limite: na regra de antes dos postes, a de antes
	 * (DIGITAL_DOS_CHUNKS); o que muda com a rede é só o que a Frota das rodovias muda (o RodoviasDeAntesTest). No merge da 1E,
	 * 0xC2845F5B5565328AL (7.646 carros); com a costura (o NoPoste.semPosteNoMundo no Frota.daEstrada), esta: 7.645 carros, saiu um batido num
	 * poste que o mundo apaga (a prova, a do RodoviasDeAntesTest.soSaemOsBatidosDosPostesQueOMundoApagou: a Frota é a mesma conta).
	 */
	static final long DIGITAL_DOS_CHUNKS_COM_A_REDE = 0x799D61DFB0E1FE6EL;
	/**
	 * A mesma conta com a rede e os OITO ARRANJOS DO POSTO (a atualização de variação, frente 2P, 17/10/2026; o plano da variação, §6.3): os carros
	 * das bombas (Vagas.bombas) leem o desenho do posto, e os postos das rodovias em volta das 2 metrópoles mudam de desenho (o lugar, o lote e a
	 * frente ficam). A prova do limite: na regra de antes do posto (Estabelecimentos.naRegraDeAntes), as duas de antes, número a número
	 * (DIGITAL_DOS_CHUNKS e DIGITAL_DOS_CHUNKS_COM_A_REDE): o que muda é só o que o desenho do posto muda. 7.651 carros (eram 7.645: as
	 * bombas dos arranjos novos recebem 6 carros a mais).
	 */
	static final long DIGITAL_DOS_CHUNKS_COM_OS_POSTOS = 0x968B8EF2CDCE0BD8L;
	/**
	 * OS VEÍCULOS DECORADOS dos chunks de 2 metrópoles do mundo 11 e das rodovias em volta (o Estacionar.veiculosDoChunk inteiro: os acessórios
	 * das variações, a tampa aberta e os caminhões de lixo; 7.644 na ordem dos chunks, com os repetidos), tirada no main (ee3a04b6, 17/10/2026)
	 * com a mesma conta num teste temporário: a DE_ANTES. O conserto das raras (17/10/2026: a bicicleta em cima, a moto na caçamba e o caminhão
	 * de lixo mais raros) muda de propósito; a prova do limite: naRegraDeAntesDasChancesOsDecoradosSaoOsDeAntes.
	 */
	static final long DIGITAL_DOS_DECORADOS_DE_ANTES = 0x55DC9EEC663BBA65L;
	static final long DIGITAL_DOS_DECORADOS = 0x6F84EAD1F502B47DL;
	/** Os tipos com variação (o decorador olha só estes; os caminhões virados com carga também). */
	static final List<TipoDeCarro> ELEGIVEIS = List.of(TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.VAN, TipoDeCarro.PICAPE_DUPLA, TipoDeCarro.PICAPE,
			TipoDeCarro.MOTO);

	/**
	 * Os guardados dos veículos (a Frota, as vagas, a frente dos prédios, o caminhão de lixo...) são esquecidos antes e depois: outra classe de
	 * teste pode ter guardado os de um mundo com as mesmas sementes e outro chão (o mundo novo do jogo também esquece: DevilsDenCarros).
	 */
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** Um carro sintético de rodas (ou com a rolagem dada), com a fila e a semente. */
	static Carro sintetico(TipoDeCarro t, long semente, int fila, float rolagem, int portaAberta) {
		return new Carro(t, 100.5, 200.5, 64, 30, 0, rolagem, Postura.Apoio.CHAO, 0x8E3328, t == TipoDeCarro.MOTO ? 0x2E2F31 : -1, 2, 0, 0, portaAberta, -1,
				0, 0, fila, semente);
	}

	@Test
	void asFrequenciasPorTipo() {
		int n = 5000;
		Map<TipoDeCarro, Map<Variacoes.Variacao, Integer>> contas = new TreeMap<>();
		SplittableRandom r = new SplittableRandom(20261017);
		for (TipoDeCarro t : ELEGIVEIS) {
			Map<Variacoes.Variacao, Integer> c = new EnumMap<>(Variacoes.Variacao.class);
			for (int i = 0; i < n; i++) {
				Variacoes.Variacao v = Variacoes.escolha(sintetico(t, r.nextLong(), i % 2 == 0 ? 0 : 6, 0, -1));
				if (v != null) {
					c.merge(v, 1, Integer::sum);
				}
			}
			contas.put(t, c);
		}
		System.out.println("[medida] as variações em 5.000 carros de cada tipo (metade no engarrafamento): " + contas);
		// o esperado (metade fora, metade na fila) com 4 desvios de folga
		conferir(contas.get(TipoDeCarro.HATCH).getOrDefault(Variacoes.Variacao.BAGAGEM_NO_TETO, 0), n * (Variacoes.BAGAGEM + Variacoes.BAGAGEM_NA_FILA) / 2,
				"a bagagem no hatch");
		conferir(contas.get(TipoDeCarro.SEDA).getOrDefault(Variacoes.Variacao.BICICLETA_EM_CIMA, 0), n * (Variacoes.BICICLETA + Variacoes.BICICLETA_NA_FILA) / 2,
				"a bicicleta no sedã");
		conferir(contas.get(TipoDeCarro.PICAPE).getOrDefault(Variacoes.Variacao.MOTO_NA_CACAMBA, 0), n * Variacoes.MOTO_NA_CACAMBA, "a moto na caçamba");
		conferir(contas.get(TipoDeCarro.MOTO).getOrDefault(Variacoes.Variacao.BAU_DE_ENTREGA, 0), n * Variacoes.ENTREGA, "o baú de entrega");
		assertFalse(contas.get(TipoDeCarro.VAN).containsKey(Variacoes.Variacao.BICICLETA_EM_CIMA), "a van não leva a bicicleta em cima");
		// a polícia, a ambulância, o ônibus, os caminhões de rodas: nenhuma
		for (TipoDeCarro t : List.of(TipoDeCarro.POLICIA, TipoDeCarro.AMBULANCIA, TipoDeCarro.ONIBUS, TipoDeCarro.CAMINHAO_BAU, TipoDeCarro.BICICLETA)) {
			for (int i = 0; i < 2000; i++) {
				assertNull(Variacoes.escolha(sintetico(t, r.nextLong(), 0, 0, 2)), t + " com variação");
			}
		}
	}

	private static void conferir(int medido, double esperado, String o) {
		double folga = 4 * Math.sqrt(esperado) + 1;
		assertTrue(Math.abs(medido - esperado) <= folga, o + ": " + medido + " (o esperado " + esperado + ")");
	}

	@Test
	void asRegrasDoDecorador() {
		SplittableRandom r = new SplittableRandom(7);
		int bagagem = 0;
		int moto = 0;
		int entrega = 0;
		int caidos = 0;
		for (TipoDeCarro t : ELEGIVEIS) {
			int novos = 0;
			for (int i = 0; i < t.quantosExtras(); i++) {
				novos |= t.daVariacao(i) ? 1 << i : 0;
			}
			for (int i = 0; i < 40000; i++) {
				long semente = r.nextLong();
				float rolagem = i % 4 == 3 ? 90 : 0;
				Carro c = sintetico(t, semente, i % 3 == 0 ? 5 : 0, rolagem, i % 7 == 0 ? 2 : -1);
				if (t == TipoDeCarro.MOTO) {
					c = c.comPintura(c.cor(), c.cor2(), t.bit("bau"));
				}
				Variacoes.Variacao v = Variacoes.escolha(c);
				Carro d = Variacoes.decorado(c);
				// o decorado tem a mesma variação (a escolha só lê o que o decorador não muda)
				assertEquals(v, Variacoes.escolha(d), t + ": a variação do decorado");
				// os bits de antes não mudam (menos o bauleto da moto de entrega)
				int deAntes = ~novos & (t == TipoDeCarro.MOTO && v == Variacoes.Variacao.BAU_DE_ENTREGA ? ~t.bit("bau") : -1);
				assertEquals(c.extras() & deAntes, d.extras() & deAntes, t + ": os acessórios de antes");
				if (v == null) {
					assertEquals(c, d, t + ": o sem variação mudou");
					continue;
				}
				boolean preso = Math.abs(c.rolagem()) < Variacoes.ROLAGEM_DO_PRESO;
				switch (v) {
					case BAGAGEM_NO_TETO -> {
						bagagem++;
						assertEquals(preso, (d.extras() & t.bit("teto_bagageiro")) != 0, t + ": o bagageiro só no de rodas");
						assertEquals(preso, (d.extras() & (t.bit("teto_malas_a") | t.bit("teto_malas_b") | t.bit("teto_lona"))) != 0, t + ": a carga no bagageiro");
						assertFalse((d.extras() & t.bit("teto_malas_a")) != 0 && (d.extras() & t.bit("teto_lona")) != 0, t + ": a lona e as malas da frente");
					}
					case BICICLETA_EM_CIMA -> {
						assertEquals(preso, (d.extras() & (t.bit("teto_bicicleta") | t.bit("teto_bicicleta_b"))) != 0, t + ": a bicicleta só no de rodas");
						assertEquals(preso, Variacoes.caidos(d).isEmpty(), t + ": a bicicleta caída só do virado");
						caidos += preso ? 0 : 1;
					}
					case MOTO_NA_CACAMBA -> {
						moto++;
						if (preso) {
							assertEquals(2, d.portaAberta(), "a picape com a moto: a tampa aberta");
							int de = d.extras() & (t.bit("cacamba_moto") | t.bit("cacamba_moto_tombada"));
							assertTrue(de == t.bit("cacamba_moto") || de == t.bit("cacamba_moto_tombada"), "uma moto só");
							assertEquals((d.extras() & t.bit("cacamba_moto")) != 0, (d.extras() & t.bit("cacamba_cintas")) != 0, "as cintas da de pé");
						} else {
							assertEquals(c, d, "a picape virada sai a mesma");
							assertEquals(1, Variacoes.caidos(d).size(), "a moto caída do lado");
							caidos++;
						}
					}
					case BAU_DE_ENTREGA -> {
						entrega++;
						assertNotEquals0(d.extras() & t.bit("entrega"), "o baú de entrega");
						assertEquals(0, d.extras() & t.bit("bau"), "o baú de entrega sem o bauleto");
						assertTrue(d.portaAberta() != 2, "o banco da moto de entrega fechado");
					}
					case CARGA_ESPALHADA -> assertEquals(2, c.portaAberta(), t + ": a carga do porta-malas aberto");
				}
				// ⛑ 17/10/2026 (a revisão da 1V): o rótulo é o da variação que aparece (estes, sem amassado, mostram todas)
				assertEquals(v.nome, Variacoes.rotulo(d), t + ": o rótulo");
			}
		}
		// o teto amassado não leva carga em cima; e o rótulo não conta a variação que não aparece (a bicicleta, a bagagem sem a mala caída)
		Carro amassado = sintetico(TipoDeCarro.HATCH, 1, 6, 0, -1).comAmassado(Amassado.com(0, Amassado.Zona.TETO, Amassado.LEVE));
		int semRotulo = 0;
		for (long s = 0; s < 20000; s++) {
			Carro c = new Carro(TipoDeCarro.HATCH, 0.5, 0.5, 64, 0, 0, 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, amassado.amassado(), 0, 6, s);
			Carro d = Variacoes.decorado(c);
			assertEquals(0, d.extras(), "o teto amassado com carga");
			Variacoes.Variacao v = Variacoes.escolha(d);
			if (v == Variacoes.Variacao.BICICLETA_EM_CIMA || v == Variacoes.Variacao.BAGAGEM_NO_TETO && Carga.doVeiculo(d).pecas().isEmpty()) {
				assertNull(Variacoes.rotulo(d), "o rótulo da variação que não aparece");
				semRotulo++;
			}
		}
		assertTrue(semRotulo > 20, "poucos tetos amassados com a variação: " + semRotulo);
		System.out.printf(Locale.ROOT, "[medida] as regras: %d bagagens, %d motos na caçamba, %d baús de entrega, %d caídos (do virado)%n", bagagem, moto,
				entrega, caidos);
		assertTrue(bagagem > 50 && moto > 50 && entrega > 50 && caidos > 10, "poucos casos");
	}

	private static void assertNotEquals0(int v, String o) {
		assertTrue(v != 0, o);
	}

	/** As rodovias do mundo 11 do RodoviasDeAntesTest (a até raio + 420 das 115 metrópoles), por semente. */
	static Map<Long, Trecho> rodovias(Rodovias r) {
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				int a = m.raio() + 420;
				for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
					if (!t.rua() && !t.ferrovia()) {
						trechos.put(t.semente(), t);
					}
				}
			}
		}
		return trechos;
	}

	/** Conta as variações dos carros (o que aparece: o preso no veículo, o caído, a carga) e a carga espalhada. */
	private static void contar(List<Carro> carros, Map<String, Integer> contas) {
		for (Carro c : carros) {
			Carro d = Variacoes.decorado(c);
			Variacoes.Variacao v = Variacoes.escolha(d);
			if (v == null) {
				continue;
			}
			boolean aparece = !d.equals(c) || !Variacoes.caidos(d).isEmpty() || !Carga.doVeiculo(d).pecas().isEmpty();
			if (aparece) {
				contas.merge(v.nome, 1, Integer::sum);
			}
			if (!Carga.doVeiculo(d).pecas().isEmpty()) {
				contas.merge("cenas_de_carga", 1, Integer::sum);
			}
		}
	}

	/**
	 * O λ ESPERADO (⛑ 17/10/2026, a revisão da 1V): soma a CHANCE de cada variação aparecer em cada veículo (o tipo, a fila, a rolagem, o teto
	 * amassado, o porta-malas aberto), sem o ruído do sorteio. As contas medidas são poucas (de 1 a 22 por variação nos 567 km de rodovia e nos
	 * 231 km de rua): 0,48 medido era 0,35 esperado, e uma mudança que anda os carros (o merge da 1E) podia passar o teto só pela sorte.
	 */
	static void esperar(List<Carro> carros, Map<String, Double> esperado) {
		for (Carro c : carros) {
			TipoDeCarro t = c.tipo();
			boolean fila = c.fila() > 0;
			boolean preso = Variacoes.preso(c);
			boolean teto = Variacoes.tetoAmassado(c);
			double pv = 0;
			switch (t) {
				case MOTO -> esperado.merge(Variacoes.Variacao.BAU_DE_ENTREGA.nome, Variacoes.ENTREGA, Double::sum);
				case PICAPE -> {
					pv = Variacoes.MOTO_NA_CACAMBA;
					esperado.merge(Variacoes.Variacao.MOTO_NA_CACAMBA.nome, pv, Double::sum);
				}
				case HATCH, SEDA, VAN, PICAPE_DUPLA -> {
					double pb = fila ? Variacoes.BAGAGEM_NA_FILA : Variacoes.BAGAGEM;
					double pc = t == TipoDeCarro.VAN ? 0 : fila ? Variacoes.BICICLETA_NA_FILA : Variacoes.BICICLETA;
					pv = pb + pc;
					// o de rodas com o teto amassado: a bagagem só aparece pela mala caída; a bicicleta, nunca
					esperado.merge(Variacoes.Variacao.BAGAGEM_NO_TETO.nome, pb * (preso && teto ? Carga.MALA_CAIDA : 1), Double::sum);
					esperado.merge(Variacoes.Variacao.BICICLETA_EM_CIMA.nome, preso && teto ? 0 : pc, Double::sum);
				}
				case CAMINHAO_ABERTO, CAMINHAO_BAU -> esperado.merge(Variacoes.Variacao.CARGA_ESPALHADA.nome,
						!preso && (c.extras() & Variacoes.cargaDoCaminhao(t)) != 0 ? 1.0 : 0.0, Double::sum);
				default -> {
				}
			}
			if (ELEGIVEIS.contains(t) && t != TipoDeCarro.MOTO && c.portaAberta() == 2) {
				esperado.merge(Variacoes.Variacao.CARGA_ESPALHADA.nome, (1 - pv) * Variacoes.PORTA_MALAS_COM_CARGA, Double::sum);
			}
		}
	}

	@Test
	void oLambdaNasRodoviasENasRuas() {
		long t0 = System.nanoTime();
		Rodovias r = ComposicoesTest.mundo(11);
		Map<String, Integer> naRodovia = new TreeMap<>();
		Map<String, Double> esperadoNaRodovia = new TreeMap<>();
		double kmDeRodovia = 0;
		for (Trecho t : rodovias(r).values()) {
			kmDeRodovia += t.comprimento() / 1000.0;
			contar(Frota.daEstrada(r, t), naRodovia);
			esperar(Frota.daEstrada(r, t), esperadoNaRodovia);
		}
		// as ruas de 10 metrópoles (a Frota das ruas, com as motos e as bicicletas da calçada)
		Map<String, Integer> naRua = new TreeMap<>();
		Map<String, Double> esperadoNaRua = new TreeMap<>();
		double kmDeRua = 0;
		int metropoles = 0;
		for (int cx = 0; cx < 16 && metropoles < 10; cx++) {
			for (int cz = 0; cz < 16 && metropoles < 10; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				metropoles++;
				Set<Long> vistos = new HashSet<>();
				for (Trecho t : r.trechosPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					if (t.rua() && vistos.add(t.semente())) {
						kmDeRua += t.comprimento() / 1000.0;
						contar(Frota.daEstrada(r, t), naRua);
						esperar(Frota.daEstrada(r, t), esperadoNaRua);
					}
				}
			}
		}
		Map<String, Double> lambdaRodovia = new TreeMap<>();
		Map<String, Double> lambdaRua = new TreeMap<>();
		double totalRodovia = 0;
		double totalRua = 0;
		for (Variacoes.Variacao v : Variacoes.Variacao.values()) {
			double a = naRodovia.getOrDefault(v.nome, 0) / kmDeRodovia * 10;
			double b = naRua.getOrDefault(v.nome, 0) / kmDeRua * 10;
			lambdaRodovia.put(v.nome, a);
			lambdaRua.put(v.nome, b);
			totalRodovia += a;
			totalRua += b;
		}
		double cargaRodovia = naRodovia.getOrDefault("cenas_de_carga", 0) / kmDeRodovia * 10;
		double cargaRua = naRua.getOrDefault("cenas_de_carga", 0) / kmDeRua * 10;
		System.out.printf(Locale.ROOT, "[medida] o λ por 10 km: nas %.0f km de rodovia %s (todas %.2f; as cenas de carga %.2f); nas %.0f km de rua de %d "
				+ "metrópoles %s (todas %.2f; as cenas de carga %.2f); as contas %s e %s; %.1f s%n", kmDeRodovia, fmt(lambdaRodovia), totalRodovia, cargaRodovia,
				kmDeRua, metropoles, fmt(lambdaRua), totalRua, cargaRua, naRodovia, naRua, (System.nanoTime() - t0) / 1e9);
		// o λ ESPERADO (a soma das chances, sem o ruído das poucas contas: ⛑ 17/10/2026, a revisão da 1V) contra o alvo e o teto
		Map<String, Double> esperadoRodovia = new TreeMap<>();
		Map<String, Double> esperadoRua = new TreeMap<>();
		double todasRodovia = 0;
		double todasRua = 0;
		for (Variacoes.Variacao v : Variacoes.Variacao.values()) {
			esperadoRodovia.put(v.nome, esperadoNaRodovia.getOrDefault(v.nome, 0.0) / kmDeRodovia * 10);
			esperadoRua.put(v.nome, esperadoNaRua.getOrDefault(v.nome, 0.0) / kmDeRua * 10);
			todasRodovia += esperadoRodovia.get(v.nome);
			todasRua += esperadoRua.get(v.nome);
		}
		System.out.printf(Locale.ROOT, "[medida] o λ ESPERADO por 10 km (a soma das chances; o alvo de cada uma 0,25 a 0,4, o teto 0,5): na rodovia %s (todas "
				+ "%.2f), na rua %s (todas %.2f)%n", fmt(esperadoRodovia), todasRodovia, fmt(esperadoRua), todasRua);
		// o teto de cada variação (λ 0,5 por 10 km do trecho onde ela vale) e de todas (3), pelo esperado; as contas medidas, a folga de 3 desvios
		// de Poisson sobre o teto (o sorteio de um mundo só)
		for (Variacoes.Variacao v : Variacoes.Variacao.values()) {
			assertTrue(esperadoRodovia.get(v.nome) <= 0.5, v.nome + " na rodovia (o esperado): " + esperadoRodovia.get(v.nome));
			assertTrue(esperadoRua.get(v.nome) <= 0.5, v.nome + " na rua (o esperado): " + esperadoRua.get(v.nome));
			double tetoRodovia = 0.5 * kmDeRodovia / 10;
			double tetoRua = 0.5 * kmDeRua / 10;
			assertTrue(naRodovia.getOrDefault(v.nome, 0) <= tetoRodovia + 3 * Math.sqrt(tetoRodovia), v.nome + " na rodovia: " + lambdaRodovia.get(v.nome));
			assertTrue(naRua.getOrDefault(v.nome, 0) <= tetoRua + 3 * Math.sqrt(tetoRua), v.nome + " na rua: " + lambdaRua.get(v.nome));
		}
		assertTrue(todasRodovia <= 3 && todasRua <= 3, "todas juntas (o esperado)");
		assertTrue(totalRodovia <= 3 && totalRua <= 3, "todas juntas");
		assertTrue(cargaRodovia <= 1 && cargaRua <= 1, "a carga espalhada");
		// e cada uma aparece (nenhuma some)
		assertTrue(lambdaRodovia.get("bagagem_no_teto") > 0.1 && lambdaRodovia.get("moto_na_cacamba") > 0.1, "as da rodovia");
		assertTrue(lambdaRua.get("bau_de_entrega") > 0.1 && lambdaRua.get("bicicleta_em_cima") > 0.05, "as da rua");
	}

	private static String fmt(Map<String, Double> m) {
		StringBuilder s = new StringBuilder("{");
		for (Map.Entry<String, Double> e : m.entrySet()) {
			s.append(e.getKey()).append('=').append(String.format(Locale.ROOT, "%.2f", e.getValue())).append(' ');
		}
		return s.append('}').toString();
	}

	@Test
	void osCarrosDosDistritosSaoOsDeAntes() {
		Rodovias r = ComposicoesTest.mundo(11);
		Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(11, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		IndustriasDoMundo mundo = IndustriasDoMundo.de(r, vulcoes);
		List<Object> doDistrito = new ArrayList<>();
		int comAcessorio = 0;
		for (PlantaDaIndustria p : mundo.perto(0, 0, 4 * 6144, 4 * 6144, 0)) {
			for (PlantaDaIndustria.Veiculo v : p.veiculos()) {
				Carro c = NaIndustria.montar(v);
				if (c != null) {
					doDistrito.add(c);
					comAcessorio += ELEGIVEIS.contains(c.tipo()) ? 1 : 0;
				}
			}
		}
		long h = HashDeAntes.hash(doDistrito);
		System.out.printf(Locale.ROOT, "[medida] os carros dos distritos: %d (%d dos tipos com acessório novo), 0x%016XL (o de antes 0x%016XL)%n",
				doDistrito.size(), comAcessorio, h, DIGITAL_DOS_DISTRITOS);
		assertTrue(comAcessorio > 0, "a prova precisa de carros com os acessórios novos");
		assertEquals(DIGITAL_DOS_DISTRITOS, h, "os carros dos distritos mudaram: o sorteio da pintura andou");
	}

	/** A projeção de um veículo de antes (os tipos com variação sem os acessórios e a porta aberta: o que o decorador muda). */
	static Object projecao(Carro c) {
		if (ELEGIVEIS.contains(c.tipo())) {
			return List.of(c.tipo().name(), c.x(), c.z(), c.chao(), c.rumo(), c.inclinacao(), c.rolagem(), c.apoio().name(), c.cor(), c.cor2(), c.ferrugem(),
					c.vidro(), c.rodas(), c.portaFaltando(), c.amassado(), c.fila(), c.semente());
		}
		return c;
	}

	@Test
	void osVeiculosDeAntesDosChunksSaoOsMesmos() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		// a mesma conta do commit de reserva, que rodou numa JVM nova: sem os guardados de outras classes; na regra de antes dos postes (a de
		// antes) e com a rede (a de hoje), cada uma num mundo novo, sem os guardados da outra (a Frota guarda os carros por trecho)
		// desde a frente 2P (17/10/2026), as duas de antes também na regra de antes do posto (os carros das bombas leem o desenho dele), e a de
		// hoje com os oito arranjos
		DevilsDenCarros.esquecerOMundo();
		// ⛑ 18/10/2026 (a decoração parte 3, a frente 1C): as três na regra de antes da parte 3 (Estacionar.semAParte3: sem o carro partido, as
		// motos da polícia, os patinetes, o fora de estrada e o caminhão do aterro); a prova do limite deles é o
		// CarroPartidoTest.aParte3SoAcrescentaOsDelaETrocaOsPartidos
		// a 2R (30/10/2026): as três na regra de antes dela (os poços das tampas nas reservas mudam a Frota das ruas com o poço; a prova é o
		// FrotaSemAQuedaTest.comA2RSoMudamAsRuasDosPocos)
		long antes = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> Estacionar.semAParte3(() -> com.devilsden.ruinas.cidade.Estabelecimentos
				.naRegraDeAntes(() -> com.devilsden.ruinas.estrada.RedeDaRodovia.naRegraDeAntes(() -> osVeiculosDosChunks(
						" (na regra de antes dos postes e do posto)")))));
		DevilsDenCarros.esquecerOMundo();
		long comARede = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> Estacionar.semAParte3(() -> com.devilsden.ruinas.cidade.Estabelecimentos
				.naRegraDeAntes(() -> osVeiculosDosChunks(" (com a rede da rodovia, o posto de antes)"))));
		DevilsDenCarros.esquecerOMundo();
		long hoje = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> Estacionar.semAParte3(() -> osVeiculosDosChunks(
				" (com a rede da rodovia e os arranjos do posto)")));
		DevilsDenCarros.esquecerOMundo();
		assertEquals(DIGITAL_DOS_CHUNKS, antes, "os veículos de antes dos chunks mudaram além do decorador (na regra de antes dos postes e do posto)");
		assertEquals(DIGITAL_DOS_CHUNKS_COM_A_REDE, comARede, "os veículos de antes dos chunks mudaram além do decorador e da rede (o posto de antes)");
		assertEquals(DIGITAL_DOS_CHUNKS_COM_OS_POSTOS, hoje, "os veículos de antes dos chunks mudaram além do decorador, da rede e dos arranjos do posto");
			return null;
		});
	}

	/** A projeção dos veículos dos chunks de 2 metrópoles do mundo 11 e das rodovias em volta (o hash), impressa com o rótulo. */
	private static long osVeiculosDosChunks(String rotulo) {
		long t0 = System.nanoTime();
		Rodovias r = ComposicoesTest.mundo(11);
		List<Object> dosChunks = new ArrayList<>();
		int metro = 0;
		int nCarros = 0;
		int decorados = 0;
		int comCarga = 0;
		int caminhoes = 0;
		long custo = 0;
		int chunks = 0;
		for (int cx = 0; cx < 16 && metro < 2; cx++) {
			for (int cz = 0; cz < 16 && metro < 2; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				metro++;
				int a = m.raio() + 200;
				for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
					for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
						QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15);
						long c0 = System.nanoTime();
						Estacionar.DeAntes d = Estacionar.veiculosDoChunk(r, x0, z0, q, false);
						List<Carga.Peca> carga = Carga.doChunk(d.comVariacao(), x0, z0);
						for (Carro c : d.comVariacao()) {
							Variacoes.caidos(c);
						}
						custo += System.nanoTime() - c0;
						chunks++;
						comCarga += carga.isEmpty() ? 0 : 1;
						Set<Carro> comVariacao = new HashSet<>(d.comVariacao());
						for (Carro c : d.carros()) {
							if (c.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO) {
								caminhoes++;
								assertTrue(comVariacao.contains(c), "o caminhão de lixo na lista das variações");
								continue;
							}
							dosChunks.add(projecao(c));
							nCarros++;
							// os de fora da lista das variações não têm nenhum acessório novo
							if (!comVariacao.contains(c)) {
								for (int i = 0; i < c.tipo().quantosExtras(); i++) {
									assertFalse(c.tipo().daVariacao(i) && (c.extras() >> i & 1) != 0, c + ": o acessório novo sem a variação");
								}
							} else {
								decorados++;
							}
						}
						for (Paleteiras.Paleteira p : d.paleteiras()) {
							dosChunks.add(p.carro());
						}
					}
				}
			}
		}
		long h = HashDeAntes.hash(dosChunks);
		System.out.printf(Locale.ROOT, "[medida] os veículos de antes dos chunks de 2 metrópoles%s: %d carros (%d com a variação, %d chunks com carga; mais %d "
				+ "vezes um caminhão de lixo), 0x%016XL (o de antes 0x%016XL; com a rede 0x%016XL); o custo do veiculosDoChunk com o decorador, a carga e os "
				+ "caídos: %.3f ms por chunk (%d chunks); %.1f s%n", rotulo, nCarros, decorados, comCarga, caminhoes, h, DIGITAL_DOS_CHUNKS,
				DIGITAL_DOS_CHUNKS_COM_A_REDE, custo / 1e6 / chunks, chunks, (System.nanoTime() - t0) / 1e9);
		assertTrue(decorados > 0 && caminhoes > 0, "a prova precisa de decorados e de caminhões");
		return h;
	}

	/**
	 * A PROVA DO LIMITE do conserto das raras (17/10/2026; a autoauditoria 2A, o pedido do dono, item 8): na regra de antes das chances
	 * (Variacoes.naRegraDeAntes), os veículos decorados dos chunks são os do main, número a número (DIGITAL_DOS_DECORADOS_DE_ANTES); com as
	 * chances novas, só mudam os veículos que tinham a bicicleta em cima ou a moto na caçamba (e ficam sem ela), e os caminhões de lixo são os
	 * de antes, menos alguns (o λ menor no mesmo sorteio: os primeiros de cada cidade).
	 */
	@Test
	void naRegraDeAntesDasChancesOsDecoradosSaoOsDeAntes() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		DevilsDenCarros.esquecerOMundo();
		// ⛑ 18/10/2026 (a decoração parte 3, a frente 1C): as duas na regra de antes da parte 3 (Estacionar.semAParte3)
		// a 2R (30/10/2026): os poços das tampas nas reservas mudam a Frota das ruas com o poço (a prova: o FrotaSemAQuedaTest); aqui, na regra de
		// antes dela
		// e na regra de antes da 3R (31/10/2026: a caçamba de entulho na coleta e a barricada nas reservas mudam a Frota de propósito)
		Decorados antes = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> Estacionar.semAParte3(() -> Variacoes.naRegraDeAntes(
				VariacoesTest::decoradosDosChunks))));
		DevilsDenCarros.esquecerOMundo();
		Decorados hoje = com.devilsden.ruinas.cidade.RegraDa2R.naRegraDeAntes(() -> com.devilsden.ruinas.cidade.RegraDa3R.naRegraDeAntes(() -> Estacionar.semAParte3(VariacoesTest::decoradosDosChunks)));
		DevilsDenCarros.esquecerOMundo();
		long hAntes = HashDeAntes.hash(new ArrayList<Object>(antes.carros()));
		long hHoje = HashDeAntes.hash(new ArrayList<Object>(hoje.carros()));
		int mudaram = 0;
		int caminhoesAntes = 0;
		int caminhoesHoje = 0;
		for (Map.Entry<List<Object>, Carro> e : antes.porChave().entrySet()) {
			Carro a = e.getValue();
			Carro h = hoje.porChave().get(e.getKey());
			if (a.tipo() == TipoDeCarro.CAMINHAO_DE_LIXO) {
				caminhoesAntes++;
				if (h != null) {
					caminhoesHoje++;
					assertEquals(a, h, "o caminhão de lixo que ficou mudou");
				}
				continue;
			}
			assertNotNull(h, "o veículo de antes sumiu: " + a);
			if (!a.equals(h)) {
				Variacoes.Variacao v = antes.variacoes().get(e.getKey());
				assertTrue(v == Variacoes.Variacao.BICICLETA_EM_CIMA || v == Variacoes.Variacao.MOTO_NA_CACAMBA, "mudou sem a bicicleta nem a moto: " + a);
				assertTrue(hoje.variacoes().get(e.getKey()) != v, "mudou e ficou com a mesma variação: " + a);
				mudaram++;
			}
		}
		for (List<Object> k : hoje.porChave().keySet()) {
			assertTrue(antes.porChave().containsKey(k), "um veículo novo: " + hoje.porChave().get(k));
		}
		System.out.printf(Locale.ROOT, "[medida] o conserto das raras: os decorados na regra de antes 0x%016XL (o do main 0x%016XL), hoje 0x%016XL; %d de %d "
				+ "veículos mudaram (os da bicicleta e da moto que saíram); os caminhões de lixo %d de %d ficaram%n", hAntes, DIGITAL_DOS_DECORADOS_DE_ANTES, hHoje,
				mudaram, antes.porChave().size(), caminhoesHoje, caminhoesAntes);
		assertEquals(DIGITAL_DOS_DECORADOS_DE_ANTES, hAntes, "na regra de antes das chances, os decorados não são os do main");
		assertEquals(DIGITAL_DOS_DECORADOS, hHoje, "os decorados de hoje mudaram");
		// os caminhões de lixo de todas as metrópoles do mundo 11, cidade a cidade: os de hoje são os primeiros dos de antes
		Rodovias r = ComposicoesTest.mundo(11);
		int deAntes = 0;
		int deHoje = 0;
		int metropoles = 0;
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				metropoles++;
				NaColeta.esquecer();
				List<Carro> a = Variacoes.naRegraDeAntes(() -> NaColeta.daCidade(r, m));
				NaColeta.esquecer();
				List<Carro> h = NaColeta.daCidade(r, m);
				assertTrue(h.size() <= a.size() && a.subList(0, h.size()).equals(h), m + ": os caminhões de hoje não são os primeiros de antes");
				deAntes += a.size();
				deHoje += h.size();
			}
		}
		DevilsDenCarros.esquecerOMundo();
		System.out.printf(Locale.ROOT, "[medida] o conserto das raras: os caminhões de lixo de %d metrópoles, %d antes e %d hoje (os primeiros de cada cidade)%n",
				metropoles, deAntes, deHoje);
		assertTrue(mudaram > 0 && deHoje < deAntes, "a prova precisa de veículos mudados e de caminhões a menos");
			return null;
		});
	}

	/** Os decorados dos chunks (com os repetidos, na ordem), pela chave (o tipo, a semente, o lugar) e a variação de cada um, na regra de quem chama. */
	record Decorados(List<Carro> carros, Map<List<Object>, Carro> porChave, Map<List<Object>, Variacoes.Variacao> variacoes) {
	}

	static Decorados decoradosDosChunks() {
		Rodovias r = ComposicoesTest.mundo(11);
		List<Carro> todos = new ArrayList<>();
		Map<List<Object>, Carro> porChave = new java.util.LinkedHashMap<>();
		Map<List<Object>, Variacoes.Variacao> variacoes = new java.util.HashMap<>();
		int metro = 0;
		for (int cx = 0; cx < 16 && metro < 2; cx++) {
			for (int cz = 0; cz < 16 && metro < 2; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				metro++;
				int a = m.raio() + 200;
				for (int x0 = Math.floorDiv(m.x() - a, 16) * 16; x0 <= m.x() + a; x0 += 16) {
					for (int z0 = Math.floorDiv(m.z() - a, 16) * 16; z0 <= m.z() + a; z0 += 16) {
						QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15);
						for (Carro c : Estacionar.veiculosDoChunk(r, x0, z0, q).carros()) {
							todos.add(c);
							List<Object> k = List.of(c.tipo().name(), c.semente(), c.x(), c.z());
							porChave.put(k, c);
							Variacoes.Variacao v = Variacoes.escolha(c);
							if (v != null) {
								variacoes.put(k, v);
							}
						}
					}
				}
			}
		}
		return new Decorados(todos, porChave, variacoes);
	}

	/** A carga com as células ocupadas em listas (o int[] não compara pelo conteúdo). */
	private static List<Object> assinatura(Carga.DoVeiculo dv) {
		List<Object> ocupadas = new ArrayList<>();
		for (int[] o : dv.mancha().ocupadas()) {
			ocupadas.add(List.of(o[0], o[1], o[2]));
		}
		Carga.Mancha m = dv.mancha();
		return List.of(dv.pecas(), m.x(), m.z(), m.raio(), m.tipo(), m.semente(), ocupadas);
	}

	@Test
	void aCargaFicaForaDoVeiculoEAsManchasCobremAsPecas() {
		Rodovias r = ComposicoesTest.mundo(11);
		int veiculos = 0;
		int pecas = 0;
		int caidos = 0;
		Map<Carga.Tipo, Integer> manchas = new EnumMap<>(Carga.Tipo.class);
		for (Trecho t : rodovias(r).values()) {
			for (Carro c0 : Frota.daEstrada(r, t)) {
				Carro c = Variacoes.decorado(c0);
				Carga.DoVeiculo dv = Carga.doVeiculo(c);
				for (JuntoDosCarros.Solta s : Variacoes.caidos(c)) {
					caidos++;
					JuntoDosCarros.Retangulo k = JuntoDosCarros.Retangulo.de(c);
					for (Carro p : s.lugares()) {
						assertFalse(JuntoDosCarros.Retangulo.de(p).encosta(k, 0), c + ": o caído dentro do veículo");
						assertTrue(Pegada.temMeio(p), "o caído sem o bloco do meio");
					}
				}
				if (dv.mancha() == null) {
					assertTrue(dv.pecas().isEmpty(), "peças sem a mancha");
					continue;
				}
				veiculos++;
				manchas.merge(dv.mancha().tipo(), 1, Integer::sum);
				Set<Long> doVeiculo = new HashSet<>();
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					doVeiculo.add(Estacionar.coluna(cel.x(), cel.z()));
				}
				Set<Long> usadas = new HashSet<>();
				assertEquals(dv.pecas().size(), dv.mancha().ocupadas().size(), "as ocupadas são as peças");
				for (Carga.Peca p : dv.pecas()) {
					pecas++;
					long k = Estacionar.coluna(p.x(), p.z());
					assertFalse(doVeiculo.contains(k), c + ": a peça da carga numa coluna do veículo");
					assertTrue(usadas.add(k), "duas peças na mesma coluna");
					double d = Math.hypot(p.x() + 0.5 - dv.mancha().x(), p.z() + 0.5 - dv.mancha().z());
					// a mancha cobre a peça (o raio dela vai até Carga.RAIO_MAXIMO: a do virado espalhado em volta passa um pouco)
					assertTrue(d <= dv.mancha().raio() + 0.75 || dv.mancha().raio() == Carga.RAIO_MAXIMO && d <= Carga.RAIO_MAXIMO + 2.5,
							"a peça longe da mancha: " + d + " (o raio " + dv.mancha().raio() + ")");
					// a mancha sai no chunk da peça (manchas: o círculo encosta no chunk)
					int x0 = Math.floorDiv(p.x(), 16) * 16;
					int z0 = Math.floorDiv(p.z(), 16) * 16;
					assertTrue(Carga.doChunk(List.of(c), x0, z0).contains(p), "a peça no chunk dela");
				}
				// a carga é a mesma pelo veículo de antes (a mesma conta em qualquer chunk)
				assertEquals(assinatura(dv), assinatura(Carga.doVeiculo(Variacoes.decorado(c0))));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a carga nas 252 rodovias: %d veículos com carga, %d peças, as manchas %s, %d caídos%n", veiculos, pecas,
				manchas, caidos);
		assertTrue(veiculos > 5 && pecas > veiculos, "pouca carga: " + veiculos + " e " + pecas);
	}
}
