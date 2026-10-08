package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Acidente;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Base;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Coisa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Lugar;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Marca;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Superficie;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.TipoDeAcidente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * Os aviões, a planta (M4A2e1, 08/10/2026; o plano do M4A2, 8.3, com a crítica, 6, 7, 8, 14 e 21): o ACIDENTE de avião sai na
 * proporção do plano (a tolerância de 3 desvios padrão, a crítica 14), o corredor dele fica fora dos lotes, das ruas e da taxiway
 * e a no máximo 60 da cerca, o destroço principal do acidente na pista fica na terra, só as luzes e a cerca do caminho mudam (a
 * mesma planta sem o acidente tem o resto igual; sem o corredor atravessar a cerca, nenhum rombo), o sulco e a fuligem ficam onde
 * devem e o chão dos destroços sai das duas hipóteses de bioma, a AVIAÇÃO GERAL tem um lugar na frente de cada hangarzinho, no
 * chão livre, o nariz da posição para na barra pintada, a ordem dos chunks não muda nada e o acidente custa pouco. Cada teste
 * confere os dados de verdade e, uma vez, um dado estragado de propósito (a prova de que ele sabe falhar), menos o do custo, cuja
 * prova foi feita uma vez à mão (o doc 12). Os sítios são os sintéticos do PlantaDoAeroportoTest (num mundo vazio, o chão plano)
 * e os 14 aeroportos do mundo 11 (com as rodovias e a ferrovia).
 */
class AcidenteDoAeroportoTest {
	private static final double[] PESOS = {25, 25, 25, 25};
	private static final int N = 400;
	/**
	 * Os sintéticos (num mundo vazio: os povoados, a ferrovia sem trem, o chão plano), os do mundo 11 e o tempo médio de uma planta
	 * (ms). Tudo sai da memória no fim da classe (o AfterAll): os testes das Ruínas rodam numa JVM só, e 400 plantas e um mundo
	 * guardados num campo estático faltavam aos testes seguintes (o "Java heap space" do teste do Roteador, 08/10/2026).
	 */
	private static final List<PlantaDoAeroporto> SINTETICOS = new ArrayList<>();
	private static final List<PlantaDoAeroporto> DO_MUNDO = new ArrayList<>();
	private static Povoados vazio;
	private static Ferrovias semTrem;
	private static Greide plano;
	private static Desgaste desgaste;
	private static double msPorPlanta;

	@BeforeAll
	static void preparar() {
		vazio = new Povoados(77, (x, z) -> true);
		semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		plano = new Greide((x, z) -> 64);
		desgaste = new Desgaste(vazio);
		Random r = new Random(23);
		long tempo = 0;
		for (int k = 0; k < N; k++) {
			Sitio s = PlantaDoAeroportoTest.sintetico(r, vazio);
			long t0 = System.nanoTime();
			SINTETICOS.add(PlantaDoAeroporto.de(s, vazio, semTrem, plano, desgaste, PESOS, true));
			tempo += System.nanoTime() - t0;
		}
		msPorPlanta = tempo / 1e6 / N;
		DO_MUNDO.addAll(PlantaDoAeroportoTest.mundo(14).plantas());
		System.out.printf(Locale.ROOT, "[medida] %d aeroportos sintéticos (%.1f ms por planta, com o acidente) e %d do mundo 11%n", N, msPorPlanta,
				DO_MUNDO.size());
		for (PlantaDoAeroporto p : DO_MUNDO) {
			for (Acidente a : p.acidentes()) {
				System.out.printf(Locale.ROOT, "[medida]   o mundo 11: %s, %s (%s), o caminho de %.0f, o corredor de %.0f, o fogo de %.1f, a cratera %d%n", p.sitio().classe(),
						a.tipo(), a.porte(), a.comprimento(), a.meiaLargura(), a.raioDoFogo(), a.cratera());
			}
			if (p.acidenteRecusado) {
				System.out.println("[medida]   o mundo 11: um acidente sem lugar em " + p);
			}
		}
	}

	@AfterAll
	static void soltar() {
		SINTETICOS.clear();
		DO_MUNDO.clear();
		vazio = null;
		semTrem = null;
		plano = null;
		desgaste = null;
	}

	/** A mesma planta sintética sem o acidente. */
	private static PlantaDoAeroporto semAcidente(PlantaDoAeroporto p) {
		return PlantaDoAeroporto.de(p.sitio(), vazio, semTrem, plano, desgaste, PESOS, false);
	}

	/** Todas as plantas da amostra com um acidente. */
	private static List<PlantaDoAeroporto> comAcidente() {
		List<PlantaDoAeroporto> l = new ArrayList<>();
		for (PlantaDoAeroporto p : SINTETICOS) {
			if (!p.acidentes().isEmpty()) {
				l.add(p);
			}
		}
		for (PlantaDoAeroporto p : DO_MUNDO) {
			if (!p.acidentes().isEmpty()) {
				l.add(p);
			}
		}
		return l;
	}

	/** A contagem 'contados' de 'n' fica a até 3 desvios padrão da chance p (a crítica do M4A2, 14)? */
	static boolean dentroDe3Sigma(int contados, int n, double p) {
		double sigma = Math.sqrt(p * (1 - p) / n);
		return Math.abs((double) contados / n - p) <= 3 * sigma + 1e-9;
	}

	/** A distância do ponto (px, pz) do mundo até o caminho do acidente. */
	static double distancia(Acidente a, double px, double pz) {
		double t = ((px - a.x()) * a.dx() + (pz - a.z()) * a.dz()) / a.comprimento();
		t = Math.max(0, Math.min(1, t));
		return Math.hypot(px - (a.x() + a.dx() * a.comprimento() * t), pz - (a.z() + a.dz() * a.comprimento() * t));
	}

	/** A caixa {x0, z0, x1, z1} das colunas a até 'folga' além da meia largura do caminho. */
	static int[] caixa(Acidente a, double folga) {
		double r = a.meiaLargura() + folga;
		double x1 = a.x() + a.dx() * a.comprimento();
		double z1 = a.z() + a.dz() * a.comprimento();
		return new int[] {(int) Math.floor(Math.min(a.x(), x1) - r), (int) Math.floor(Math.min(a.z(), z1) - r), (int) Math.ceil(Math.max(a.x(), x1) + r),
				(int) Math.ceil(Math.max(a.z(), z1) + r)};
	}

	// ----------------------------------------------------------------------------------------- as proporções
	/**
	 * Em 400 sítios sintéticos: o acidente em 30% dos regionais e 40% dos internacionais, os tipos 35/25/40, os portes e o fogo por
	 * tipo, cada um a até 3 desvios padrão (com ~200 sítios por classe, ±3 pontos reprovaria por acaso: a crítica, 14); e quase
	 * nenhum acidente sorteado fica sem lugar. A prova: as mesmas contagens contra a chance 15 pontos acima reprovam.
	 */
	@Test
	void osAcidentesSaemNaProporcaoDoPlano() {
		int[] sitios = new int[2];
		int[] sorteados = new int[2];
		int[] recusados = new int[2];
		Map<TipoDeAcidente, Integer> tipos = new TreeMap<>();
		List<Map<String, Integer>> portes = List.of(new TreeMap<>(), new TreeMap<>());
		Map<TipoDeAcidente, Integer> fogos = new TreeMap<>();
		int comCratera = 0;
		int naPistaComFileira = 0;
		double comprimento = 0;
		for (PlantaDoAeroporto p : SINTETICOS) {
			int c = p.sitio().classe() == Classe.INTERNACIONAL ? 1 : 0;
			sitios[c]++;
			if (p.acidenteRecusado) {
				sorteados[c]++;
				recusados[c]++;
				continue;
			}
			for (Acidente a : p.acidentes()) {
				sorteados[c]++;
				tipos.merge(a.tipo(), 1, Integer::sum);
				portes.get(c).merge(a.porte(), 1, Integer::sum);
				fogos.merge(a.tipo(), a.raioDoFogo() > 0 ? 1 : 0, Integer::sum);
				comprimento += a.comprimento();
				if (a.tipo() == TipoDeAcidente.NA_PISTA && p.crateras().stream().anyMatch(q -> q.tipo() == 0)) {
					naPistaComFileira++;
					comCratera += a.cratera() >= 0 ? 1 : 0;
				}
				if (a.cratera() >= 0) {
					assertEquals(0, p.crateras().get(a.cratera()).tipo(), "a cratera de origem é da fileira");
					assertEquals(TipoDeAcidente.NA_PISTA, a.tipo());
				}
			}
		}
		int total = tipos.values().stream().mapToInt(Integer::intValue).sum();
		System.out.printf(Locale.ROOT, "[medida] acidentes: regional %d de %d (%.1f%%), internacional %d de %d (%.1f%%); recusados %d e %d; tipos %s; fogo %s;"
				+ " portes do regional %s, do internacional %s; na pista com a fileira: %d de %d a partir da cratera; o caminho médio %.0f blocos%n",
				sorteados[0], sitios[0], 100.0 * sorteados[0] / sitios[0], sorteados[1], sitios[1], 100.0 * sorteados[1] / sitios[1], recusados[0], recusados[1],
				tipos, fogos, portes.get(0), portes.get(1), comCratera, naPistaComFileira, comprimento / Math.max(1, total));
		assertTrue(dentroDe3Sigma(sorteados[0], sitios[0], PlantaDoAeroporto.CHANCE_ACIDENTE_REGIONAL), "regional: " + sorteados[0] + " de " + sitios[0]);
		assertTrue(dentroDe3Sigma(sorteados[1], sitios[1], PlantaDoAeroporto.CHANCE_ACIDENTE_INTERNACIONAL), "internacional: " + sorteados[1]);
		assertTrue(recusados[0] + recusados[1] <= 0.03 * (sorteados[0] + sorteados[1]), "acidentes sem lugar: " + Arrays.toString(recusados));
		int saida = tipos.getOrDefault(TipoDeAcidente.SAIDA_DE_PISTA, 0);
		int queda = tipos.getOrDefault(TipoDeAcidente.QUEDA_ANTES, 0);
		int naPista = tipos.getOrDefault(TipoDeAcidente.NA_PISTA, 0);
		assertTrue(dentroDe3Sigma(saida, total, 0.35) && dentroDe3Sigma(queda, total, 0.25) && dentroDe3Sigma(naPista, total, 0.40), "os tipos: " + tipos);
		assertTrue(dentroDe3Sigma(fogos.getOrDefault(TipoDeAcidente.QUEDA_ANTES, 0), queda, 0.6), "o fogo da queda: " + fogos);
		assertTrue(dentroDe3Sigma(fogos.getOrDefault(TipoDeAcidente.NA_PISTA, 0), naPista, 0.35), "o fogo na pista: " + fogos);
		assertTrue(dentroDe3Sigma(fogos.getOrDefault(TipoDeAcidente.SAIDA_DE_PISTA, 0), saida, 0.15), "o fogo da saída: " + fogos);
		int doRegional = portes.get(0).values().stream().mapToInt(Integer::intValue).sum();
		assertTrue(dentroDe3Sigma(portes.get(0).getOrDefault("teco_teco", 0), doRegional, 0.15), "o teco-teco no regional: " + portes.get(0));
		assertTrue(dentroDe3Sigma(portes.get(0).getOrDefault("turboelice_regional", 0), doRegional, 0.34), "o turbo-hélice: " + portes.get(0));
		assertFalse(portes.get(0).containsKey("jato_largo"), "o jato largo no regional");
		int doInternacional = portes.get(1).values().stream().mapToInt(Integer::intValue).sum();
		assertTrue(dentroDe3Sigma(portes.get(1).getOrDefault("jato_largo", 0), doInternacional, 0.5), "o largo no internacional: " + portes.get(1));
		assertEquals(Set.of("jato_largo", "jato_medio"), portes.get(1).keySet(), "os portes do internacional");
		assertTrue(naPistaComFileira == 0 || dentroDe3Sigma(comCratera, naPistaComFileira, PlantaDoAeroporto.CHANCE_NA_CRATERA), "na cratera");
		// a prova: 15 pontos acima, as mesmas contagens reprovam
		assertFalse(dentroDe3Sigma(sorteados[0], sitios[0], PlantaDoAeroporto.CHANCE_ACIDENTE_REGIONAL + 0.15), "a prova (regional)");
		assertFalse(dentroDe3Sigma(saida, total, 0.5), "a prova (os tipos)");
	}

	// ------------------------------------------------------------------------------------------------ o corredor
	/**
	 * O corredor (o caminho alargado da meia largura) e, fora da cerca, a borda dele: dentro da cerca, nenhuma coluna do núcleo em
	 * lote, em rua, na taxiway paralela ou na linha do fundo; fora dela, só além das pontas, a no máximo 60 da cerca (a crítica,
	 * 7), no chão do aeroporto (noChao), com o alvo em H no núcleo e a volta suave na borda (degrau de no máximo 2 com o natural a
	 * 8 de H). O noCorredor da planta é o mesmo da conta do teste pelo registro do acidente (no mundo). A prova: as colunas de um
	 * lote e da taxiway reprovam na mesma conferência.
	 */
	@Test
	void oCorredorFicaForaDosLotesEDasRuasEAte60DaCerca() {
		int nucleo = 0;
		int fora = 0;
		int borda = 0;
		double maisLonge = 0;
		Map<TipoDeAcidente, Integer> saem = new TreeMap<>();
		for (PlantaDoAeroporto p : comAcidente()) {
			Sitio s = p.sitio();
			Medidas m = s.medidas();
			Acidente a = p.acidentes().get(0);
			int[] c = caixa(a, PlantaDoAeroporto.BORDA_DO_CORREDOR + 2);
			boolean saiu = false;
			for (int x = c[0]; x <= c[2]; x++) {
				for (int z = c[1]; z <= c[3]; z++) {
					double d = distancia(a, x + 0.5, z + 0.5);
					boolean noNucleo = p.noCorredor(x, z);
					if (Math.abs(d - a.meiaLargura()) > 1e-6) {
						assertEquals(d <= a.meiaLargura(), noNucleo, "o corredor da planta e o do registro em " + x + "," + z + " de " + p);
					}
					boolean dentro = s.dentro(x, z);
					if (noNucleo) {
						nucleo++;
						String defeito = defeitoNoNucleo(p, x, z);
						assertNull(defeito, defeito + " em " + p);
					}
					if (!dentro && d <= a.meiaLargura() + PlantaDoAeroporto.BORDA_DO_CORREDOR) {
						boolean pelaPonta = Math.abs(s.u(x, z)) > m.meiaU();
						if (!pelaPonta) {
							// o corredor só sai da cerca pelas pontas: do lado dela, o chão é a mistura de sempre
							assertFalse(noNucleo, "o núcleo do corredor fora da cerca pelo lado em " + p);
							assertEquals(mistura(p, x, z, p.altura() + 8), p.alvo(x, z, p.altura() + 8), "o corredor mexeu no chão do lado da cerca");
							continue;
						}
						double alem = s.distanciaACerca(x + 0.5, z + 0.5);
						maisLonge = Math.max(maisLonge, alem);
						assertTrue(alem <= PlantaDoAeroporto.ALEM_DA_CERCA, "o corredor a " + alem + " da cerca em " + p);
						assertTrue(p.noChao(x, z), "o corredor fora do chão do aeroporto em " + p);
						if (noNucleo) {
							fora++;
							saiu = true;
							assertEquals(p.altura(), p.alvo(x, z, p.altura() + 8));
							assertEquals(p.altura(), p.alvo(x, z, p.altura() - 8));
						} else {
							borda++;
						}
						// a borda volta ao chão de antes sem degrau grande
						for (int[] v : new int[][] {{1, 0}, {0, 1}}) {
							int dif = p.alvo(x, z, p.altura() + 8) - p.alvo(x + v[0], z + v[1], p.altura() + 8);
							assertTrue(Math.abs(dif) <= 2, "degrau de " + dif + " no corredor de " + p);
						}
					}
				}
			}
			if (saiu) {
				saem.merge(a.tipo(), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o corredor: %d colunas do núcleo, %d fora da cerca (mais %d da borda), a mais longe a %.1f da cerca;"
				+ " saem da cerca %s%n", nucleo, fora, borda, maisLonge, saem);
		assertTrue(fora > 0 && saem.containsKey(TipoDeAcidente.SAIDA_DE_PISTA) && saem.containsKey(TipoDeAcidente.QUEDA_ANTES), "nenhum corredor sai da cerca");
		assertFalse(saem.containsKey(TipoDeAcidente.NA_PISTA), "o acidente na pista sai da cerca");
		// a prova: uma coluna de lote e uma da taxiway reprovam
		PlantaDoAeroporto p = comAcidente().get(0);
		Sitio s = p.sitio();
		int[] lote = p.lotes().get(0);
		assertNotNull(defeitoNoNucleo(p, s.x(lote[0] + 1, lote[1] + 1), s.z(lote[0] + 1, lote[1] + 1)), "a prova (o lote)");
		assertNotNull(defeitoNoNucleo(p, s.x(s.uT(), s.medidas().vTaxi()), s.z(s.uT(), s.medidas().vTaxi())), "a prova (a taxiway)");
	}

	/**
	 * O DESTROÇO PRINCIPAL (o centro do fogo, com fogo ou sem: o tonel da asa vai nele, a crítica 8; a definição só esta desde a
	 * revisão de 08/10/2026) fica no caminho: no fim dele na saída, de 75 a 95% dele na queda e na pista. No acidente na pista, ele
	 * fica na terra (fora da pista, do acostamento e das saídas da pista) e o fim do caminho fora da pista e do acostamento; só o
	 * caminho reto (quando nenhum lado serve) fica com ele na pista, e é raro. A prova: o primeiro toque fora das crateras, no
	 * meio da pista, é visto no pavimento pela mesma conferência.
	 */
	@Test
	void oDestrocoPrincipalNaPistaFicaNaTerra() {
		int naPista = 0;
		int naTerra = 0;
		int retos = 0;
		int toques = 0;
		int toquesNoPavimento = 0;
		List<String> deQuem = new ArrayList<>();
		for (PlantaDoAeroporto p : comAcidente()) {
			Sitio s = p.sitio();
			Medidas m = s.medidas();
			Acidente a = p.acidentes().get(0);
			double t = ((a.fogoX() - a.x()) * a.dx() + (a.fogoZ() - a.z()) * a.dz()) / a.comprimento();
			double fora = Math.abs((a.fogoX() - a.x()) * a.dz() - (a.fogoZ() - a.z()) * a.dx());
			assertTrue(fora < 1e-6, "o destroço principal fora do caminho em " + p);
			if (a.tipo() == TipoDeAcidente.SAIDA_DE_PISTA) {
				assertEquals(1, t, 1e-9, "o destroço principal da saída fora do fim do caminho");
			} else {
				assertTrue(t >= 0.75 - 1e-9 && t <= 0.95 + 1e-9, "o destroço principal a " + t + " do caminho");
			}
			if (a.tipo() != TipoDeAcidente.NA_PISTA) {
				continue;
			}
			naPista++;
			double[] toque = p.naPlanta(a.x(), a.z());
			double[] fim = p.naPlanta(a.x() + a.dx() * a.comprimento(), a.z() + a.dz() * a.comprimento());
			if (Math.abs(fim[1] - toque[1]) < 1e-9) {
				retos++;
				deQuem.add(a.porte() + (DO_MUNDO.contains(p) ? " (mundo 11)" : "") + ", o caminho de " + Math.round(a.comprimento()));
				continue;
			}
			Superficie sup = p.superficie((int) Math.floor(a.fogoX()), (int) Math.floor(a.fogoZ()));
			assertNotNull(sup, "o destroço principal fora da cerca");
			assertFalse(sup.pavimento(), "o destroço principal no pavimento (" + sup.base() + ") em " + p);
			assertTrue(Math.abs(fim[1]) > m.meia() + m.acostamento(), "o fim do caminho na pista em " + p);
			naTerra++;
			if (a.cratera() < 0) {
				toques++;
				toquesNoPavimento += p.superficie((int) Math.floor(a.x()), (int) Math.floor(a.z())).pavimento() ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o destroço principal na pista: %d de %d na terra, %d no caminho reto (na pista): %s%n", naTerra, naPista, retos,
				deQuem);
		assertTrue(naTerra > 0 && retos <= 0.05 * naPista, "na terra " + naTerra + ", retos " + retos + " de " + naPista);
		// a prova: a mesma conferência vê o pavimento no primeiro toque
		assertTrue(toques > 0 && toquesNoPavimento == toques, "a prova: " + toquesNoPavimento + " de " + toques);
	}

	/** O chão da mistura de sempre (o alvo de antes do M4A2e1) na coluna (x, z) de fora da cerca, com o natural n. */
	private static int mistura(PlantaDoAeroporto p, int x, int z, int n) {
		double d = p.sitio().distanciaACerca(x + 0.5, z + 0.5);
		if (d >= Aeroportos.MISTURA) {
			return n;
		}
		double k = d / Aeroportos.MISTURA;
		return (int) Math.round(p.altura() + (n - p.altura()) * k * k * (3 - 2 * k));
	}

	/** O que há de errado na coluna (x, z) do núcleo do corredor (null: nada). */
	private static String defeitoNoNucleo(PlantaDoAeroporto p, int x, int z) {
		Sitio s = p.sitio();
		Medidas m = s.medidas();
		int u = s.u(x, z);
		int v = s.v(x, z);
		if (v <= m.vFundo() || v >= m.vTaxi() - m.meiaTaxi() - m.acostamentoTaxi()) {
			return "o corredor na taxiway ou na cerca do fundo (v " + v + ")";
		}
		if (s.dentro(x, z) && (p.pertoDeLote(u, v, 0) || p.pertoDeRua(u, v, 0))) {
			return "o corredor num lote ou numa rua";
		}
		return null;
	}

	// -------------------------------------------------------------------------- só as luzes e a cerca do caminho
	/**
	 * A mesma planta sem o acidente: os prédios, as explosões, as crateras e os lotes iguais; cada objeto fora do corredor igual (o
	 * deitado só muda se o caminho dele passa no sulco); no corredor, a luz de borda sumiu ou quebrou, a de aproximação sumiu,
	 * quebrou ou caiu (a caída só dentro da cerca), a biruta caiu; nenhum objeto novo; a cerca igual, menos o rombo onde o corredor
	 * atravessa a cerca de uma ponta; a superfície igual fora do corredor; os lugares iguais, menos os da pista, da taxiway e de fora
	 * da pista perto do corredor. A prova: uma luz inteira no corredor reprova.
	 */
	@Test
	void soAsLuzesEACercaDoCaminhoMudam() {
		Map<String, Integer> medida = new TreeMap<>();
		for (int i = 0; i < N; i++) {
			PlantaDoAeroporto com = SINTETICOS.get(i);
			PlantaDoAeroporto sem = semAcidente(com);
			assertEquals(sem.predios(), com.predios());
			assertEquals(sem.explosoes(), com.explosoes());
			assertEquals(sem.crateras(), com.crateras());
			assertEquals(sem.lotes().size(), com.lotes().size());
			if (com.acidentes().isEmpty()) {
				assertEquals(sem.objetos(), com.objetos(), "sem acidente, a mesma mobília");
				assertEquals(sem.lugaresDeAviao(), com.lugaresDeAviao(), "sem acidente, os mesmos lugares");
				continue;
			}
			Acidente a = com.acidentes().get(0);
			Map<String, Objeto> antes = new HashMap<>();
			for (Objeto o : sem.objetos()) {
				antes.put(o.coisa() + "@" + o.x() + "," + o.z(), o);
			}
			Set<String> vistos = new HashSet<>();
			for (Objeto o : com.objetos()) {
				String chave = o.coisa() + "@" + o.x() + "," + o.z();
				Objeto b = antes.get(chave);
				assertNotNull(b, "um objeto novo: " + o);
				vistos.add(chave);
				String defeito = defeitoNoCaminho(com, o);
				assertNull(defeito, defeito);
				if (com.noCorredor(o.x(), o.z())) {
					medida.merge(o.coisa().name().toLowerCase(Locale.ROOT) + "_" + o.estado() + " no caminho", 1, Integer::sum);
					continue;
				}
				assertEquals(new Objeto(b.coisa(), b.x(), b.z(), b.altura(), b.estado(), b.rumo(), b.fora(), 0, b.jeito()),
						new Objeto(o.coisa(), o.x(), o.z(), o.altura(), o.estado(), o.rumo(), o.fora(), 0, o.jeito()), "fora do caminho, o mesmo objeto");
				if (b.deitado() != o.deitado()) {
					boolean cruza = false;
					int[] d = PlantaDoAeroporto.passo(b.rumo());
					for (int k = 1; k <= b.deitado(); k++) {
						cruza |= com.noCorredor(b.x() + d[0] * k, b.z() + d[1] * k);
					}
					assertTrue(cruza, "o deitado mudou fora do caminho: " + o);
				}
			}
			for (Map.Entry<String, Objeto> e : antes.entrySet()) {
				if (!vistos.contains(e.getKey())) {
					assertTrue(com.noCorredor(e.getValue().x(), e.getValue().z()), "sumiu fora do caminho: " + e.getValue());
					medida.merge(e.getValue().coisa().name().toLowerCase(Locale.ROOT) + " sumida no caminho", 1, Integer::sum);
				}
			}
			// a cerca: o rombo do corredor (toda coluna da cerca no núcleo fica sem nada) e o rasgo ao longo dela, a até 'rasgo' de uma
			// coluna da mesma linha no núcleo (a revisão de 08/10/2026: antes, a meia largura mais 7 de qualquer ponto do caminho)
			Sitio s = com.sitio();
			Medidas m = s.medidas();
			int rombo = 0;
			int atravessa = 0;
			List<int[]> naLinha = new ArrayList<>();
			for (int u : new int[] {-m.meiaU(), m.meiaU()}) {
				for (int v = m.vFundo(); v <= m.vFrente(); v++) {
					if (com.noCorredor(s.x(u, v), s.z(u, v))) {
						naLinha.add(new int[] {u, v});
					}
				}
			}
			for (int u = -m.meiaU(); u <= m.meiaU(); u++) {
				for (int v = m.vFundo(); v <= m.vFrente(); v++) {
					if (u != -m.meiaU() && u != m.meiaU() && v != m.vFundo() && v != m.vFrente()) {
						v = m.vFrente() - 1;
						continue;
					}
					int x = s.x(u, v);
					int z = s.z(u, v);
					PlantaDoAeroporto.Cerca cs = sem.cerca(x, z);
					PlantaDoAeroporto.Cerca cc = com.cerca(x, z);
					if (com.noCorredor(x, z)) {
						atravessa++;
						assertNull(cc, "a cerca no caminho do acidente em " + com);
					}
					if (cs != null && cc == null) {
						rombo++;
						assertTrue(Math.abs(u) == m.meiaU() && pertoDaTravessia(naLinha, u, v, com.rasgo), "um rombo longe da travessia do corredor em " + com);
					} else {
						assertEquals(cs, cc, "a cerca mudou fora do rombo em " + com);
					}
				}
			}
			medida.merge("atravessam a cerca: " + a.tipo(), atravessa > 0 ? 1 : 0, Integer::sum);
			medida.merge("colunas de cerca a menos", rombo, Integer::sum);
			medida.merge("acidentes do " + a.tipo(), 1, Integer::sum);
			// a superfície fora do corredor
			int[] c = caixa(a, 20);
			for (int x = c[0]; x <= c[2]; x += 2) {
				for (int z = c[1]; z <= c[3]; z += 2) {
					if (!com.noCorredor(x, z)) {
						assertEquals(sem.superficie(x, z), com.superficie(x, z), "a superfície mudou fora do corredor em " + com);
						assertNull(com.marca(x, z), "a marca fora do corredor");
					}
				}
			}
			// os lugares
			List<Lugar> lc = com.lugaresDeAviao();
			for (Lugar l : sem.lugaresDeAviao()) {
				if (!lc.contains(l)) {
					assertTrue(l.onde() == Onde.PISTA || l.onde() == Onde.TAXIWAY || l.onde() == Onde.FORA_DA_PISTA, "saiu um lugar " + l.onde());
					assertTrue(distancia(a, l.x(), l.z()) <= a.meiaLargura() + Math.max(l.tamanho() / 2.0, PlantaDoAeroporto.LONGE_DO_ACIDENTE) + 1,
							"saiu um lugar longe do corredor");
					medida.merge("lugares " + l.onde() + " fora (no caminho)", 1, Integer::sum);
				}
			}
			for (Lugar l : lc) {
				assertTrue(sem.lugaresDeAviao().contains(l), "um lugar novo");
				if (l.onde() == Onde.PISTA || l.onde() == Onde.TAXIWAY || l.onde() == Onde.FORA_DA_PISTA) {
					assertTrue(distancia(a, l.x(), l.z()) > a.meiaLargura() + PlantaDoAeroporto.LONGE_DO_ACIDENTE, "um lugar no corredor");
				}
			}
		}
		System.out.println("[medida] o que o acidente mudou: " + medida);
		assertTrue(medida.getOrDefault("luz_1 no caminho", 0) > 0 && medida.getOrDefault("luz sumida no caminho", 0) > 0, medida.toString());
		assertTrue(medida.getOrDefault("aproximacao_2 no caminho", 0) > 0, "nenhuma luz de aproximação caída: " + medida);
		assertTrue(medida.getOrDefault("atravessam a cerca: SAIDA_DE_PISTA", 0) > 0 && medida.getOrDefault("atravessam a cerca: QUEDA_ANTES", 0) > 0,
				"nenhum acidente atravessa a cerca: " + medida);
		assertEquals(0, medida.getOrDefault("atravessam a cerca: NA_PISTA", 0), "o acidente na pista atravessa a cerca");
		// a prova: uma luz inteira no corredor
		PlantaDoAeroporto p = comAcidente().get(0);
		Acidente a = p.acidentes().get(0);
		int x = (int) Math.floor(a.x());
		int z = (int) Math.floor(a.z());
		assertNotNull(defeitoNoCaminho(p, new Objeto(Coisa.LUZ, x, z, 1, 0, 0, false, 0, 0)), "a prova");
	}

	/** A coluna (u, v) da linha da cerca de uma ponta fica a até 'rasgo', ao longo da linha, de uma coluna dela no núcleo? */
	private static boolean pertoDaTravessia(List<int[]> naLinha, int u, int v, int rasgo) {
		for (int[] c : naLinha) {
			if (c[0] == u && Math.abs(c[1] - v) <= rasgo) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Sem atravessar a cerca, nenhum rombo novo (a revisão de 08/10/2026): com o chão cru 26 acima de H além das pontas, a saída e a
	 * queda não podem sair da cerca (a ponta de fora reprova no serve) e ficam do lado de dentro (o meio do avião para a meia largura
	 * mais 2 antes da cerca, ou o toque fica ali); o núcleo não chega à linha da cerca, e a cerca inteira fica igual à da mesma
	 * planta sem o acidente. A prova: a regra de antes (a meia largura mais o rasgo, de qualquer ponto do caminho, sem olhar se o
	 * núcleo chega na cerca) abriria o rombo nelas.
	 */
	@Test
	void semAtravessarACercaNenhumRombo() {
		Random r = new Random(29);
		int dentro = 0;
		int deAntes = 0;
		for (int k = 0; k < 600 && dentro < 60; k++) {
			Sitio s = PlantaDoAeroportoTest.sintetico(r, vazio);
			Medidas m = s.medidas();
			Greide alto = new Greide((x, z) -> Math.abs(s.u(x, z)) <= m.meiaU() ? 64 : 90);
			PlantaDoAeroporto com = PlantaDoAeroporto.de(s, vazio, semTrem, alto, desgaste, PESOS, true);
			if (com.acidentes().isEmpty() || com.acidentes().get(0).tipo() == TipoDeAcidente.NA_PISTA) {
				continue;
			}
			Acidente a = com.acidentes().get(0);
			PlantaDoAeroporto sem = PlantaDoAeroporto.de(s, vazio, semTrem, alto, desgaste, PESOS, false);
			boolean chega = false;
			int antes = 0;
			for (int u = -m.meiaU(); u <= m.meiaU(); u++) {
				for (int v = m.vFundo(); v <= m.vFrente(); v++) {
					if (u != -m.meiaU() && u != m.meiaU() && v != m.vFundo() && v != m.vFrente()) {
						v = m.vFrente() - 1;
						continue;
					}
					int x = s.x(u, v);
					int z = s.z(u, v);
					chega |= com.noCorredor(x, z);
					assertEquals(sem.cerca(x, z), com.cerca(x, z), "um rombo sem o corredor atravessar a cerca em " + com);
					// a regra de antes
					if (Math.abs(u) == m.meiaU() && sem.cerca(x, z) != null && distancia(a, x + 0.5, z + 0.5) <= a.meiaLargura() + com.rasgo) {
						antes++;
					}
				}
			}
			assertFalse(chega, "o corredor chega na cerca com o chão alto além das pontas em " + com);
			dentro++;
			deAntes += antes > 0 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] o chão 26 acima de H além das pontas: %d saídas e quedas, todas do lado de dentro, a cerca igual;"
				+ " a regra de antes abriria o rombo em %d delas%n", dentro, deAntes);
		assertTrue(dentro >= 30, "poucas saídas e quedas do lado de dentro: " + dentro);
		assertTrue(deAntes > 0, "a prova: a regra de antes não abriria nenhum rombo");
	}

	/** O que há de errado com o objeto no caminho do acidente (null: nada, ou fora do caminho). */
	private static String defeitoNoCaminho(PlantaDoAeroporto p, Objeto o) {
		if (!p.noCorredor(o.x(), o.z())) {
			return null;
		}
		return switch (o.coisa()) {
			case LUZ -> o.estado() == 1 ? null : "a luz de borda inteira no caminho: " + o;
			case APROXIMACAO -> o.estado() == 1 || o.estado() == 2 && !o.fora() ? null : "a luz de aproximação no caminho: " + o;
			case BIRUTA -> o.estado() == 3 ? null : "a biruta de pé no caminho: " + o;
			default -> "um " + o.coisa() + " no caminho: " + o;
		};
	}

	// --------------------------------------------------------------------- o sulco, a fuligem e o chão dos destroços
	/**
	 * No corredor: o sulco só na terra (dentro, a base TERRA), longe das crateras, do fundo ou da terra jogada (−2, −1, +1), e a
	 * coluna dele não é firme em H; o risco só no pavimento; a fuligem igual à da superfície (dentro da cerca); a marca só no núcleo.
	 * O chão dos destroços: no núcleo de fora da cerca, H (com o sulco); na borda e fora do corredor, a conta não sabe (null); dentro,
	 * {baixo, alto} com o sulco, a cratera e o firme só onde as duas hipóteses de bioma dão o mesmo. As dunas: onde o monte pode
	 * estar em alguma hipótese, nada firme (a crítica, 6). A prova: há colunas com o monte só no deserto (olhar uma hipótese só
	 * erraria).
	 */
	@Test
	void oSulcoAFuligemEOChaoDosDestrocos() {
		Map<String, Integer> medida = new TreeMap<>();
		for (PlantaDoAeroporto p : comAcidente()) {
			Sitio s = p.sitio();
			Acidente a = p.acidentes().get(0);
			int h = p.altura();
			int[] c = caixa(a, PlantaDoAeroporto.BORDA_DO_CORREDOR + 2);
			int sulcos = 0;
			for (int x = c[0]; x <= c[2]; x++) {
				for (int z = c[1]; z <= c[3]; z++) {
					boolean dentro = s.dentro(x, z);
					Marca mk = p.marca(x, z);
					int[] chao = p.chaoDoDestroco(x, z);
					if (!p.noCorredor(x, z)) {
						assertNull(mk, "a marca fora do núcleo");
						if (!dentro) {
							assertNull(chao, "o chão de fora do núcleo, que a conta não sabe");
						}
						continue;
					}
					assertNotNull(chao, "o chão do núcleo");
					Superficie sup = dentro ? p.superficie(x, z) : null;
					if (sup != null) {
						assertEquals(mk != null && mk.fuligem(), sup.fuligem(), "a fuligem da superfície");
					}
					if (mk == null) {
						if (!dentro) {
							assertEquals(h, chao[0]);
							assertEquals(h, chao[1]);
						}
						continue;
					}
					if (mk.riscado()) {
						assertTrue(sup != null && sup.pavimento() && sup.rachado(), "o risco fora do pavimento");
						medida.merge("risco no pavimento", 1, Integer::sum);
					}
					if (mk.fuligem()) {
						medida.merge(sup == null || !sup.pavimento() ? "chão queimado (terra)" : "fuligem no pavimento", 1, Integer::sum);
					}
					if (mk.sulco() != 0) {
						sulcos++;
						assertTrue(mk.sulco() == -2 || mk.sulco() == -1 || mk.sulco() == 1, "o sulco " + mk.sulco());
						assertTrue(sup == null || sup.base() == Base.TERRA, "o sulco no pavimento");
						int[] cr = p.crateraEm(x, z);
						assertTrue(cr == null || cr[0] == 0 && cr[1] == 0 && cr[2] == 0, "o sulco na cratera");
						assertFalse(p.firmeEmH(x, z), "o sulco firme em H");
						assertEquals(h + mk.sulco(), chao[0]);
						assertEquals(h + mk.sulco(), chao[1]);
						medida.merge(mk.sulco() > 0 ? "terra jogada" : "fundo do sulco " + -mk.sulco(), 1, Integer::sum);
					}
				}
			}
			if (a.tipo() == TipoDeAcidente.SAIDA_DE_PISTA) {
				assertTrue(sulcos > 0, "a saída sem o sulco em " + p);
			}
		}
		// as dunas e o chão dos destroços, dentro da cerca de alguns sintéticos
		int firmes = 0;
		int soNoDeserto = 0;
		int comMonte = 0;
		for (PlantaDoAeroporto p : SINTETICOS.subList(0, 40)) {
			int[] c = p.sitio().cerca();
			for (int x = c[0]; x <= c[2]; x += 3) {
				for (int z = c[1]; z <= c[3]; z += 3) {
					int[] chao = p.chaoDoDestroco(x, z);
					assertNotNull(chao);
					assertTrue(chao[0] <= chao[1]);
					boolean[] monte = new boolean[2];
					for (int k = 0; k < 2; k++) {
						double duna = p.duna(x, z, k == 1);
						monte[k] = duna > 0.5 && desgaste.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna && desgaste.ruido(x, z, 3.0, Aeroportos.R_MONTE) < duna - 0.35;
					}
					int[] cr = p.crateraEm(x, z);
					boolean miolo = cr != null && cr[0] > 0;
					if ((monte[0] || monte[1]) && !miolo && (p.marca(x, z) == null || p.marca(x, z).sulco() == 0)) {
						comMonte++;
						soNoDeserto += monte[1] && !monte[0] ? 1 : 0;
						assertFalse(p.firmeParaDestroco(x, z), "firme onde o monte da duna pode estar");
						assertEquals(p.altura() + 1, chao[1], "o alto com o monte");
					}
					if (p.firmeParaDestroco(x, z)) {
						firmes++;
						assertEquals(chao[0], chao[1]);
						assertNull(p.cerca(x, z));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o sulco e a fuligem: %s; o chão dos destroços em 40 sintéticos: %d colunas firmes, %d com o monte possível (%d só no deserto)%n",
				medida, firmes, comMonte, soNoDeserto);
		assertTrue(medida.getOrDefault("fuligem no pavimento", 0) > 0 && medida.getOrDefault("risco no pavimento", 0) > 0, medida.toString());
		assertTrue(medida.getOrDefault("chão queimado (terra)", 0) > 0 && medida.getOrDefault("terra jogada", 0) > 0, medida.toString());
		assertTrue(medida.getOrDefault("fundo do sulco 2", 0) > 0, medida.toString());
		// a prova: o monte só no deserto existe (uma hipótese só chamaria a coluna de firme)
		assertTrue(soNoDeserto > 0, "nenhuma coluna com o monte só no deserto");
	}

	// ------------------------------------------------------------------------------------------- a aviação geral
	/**
	 * Um lugar de AVIACAO_GERAL na frente de cada hangarzinho (o pátio dele, entre a taxiway e a fachada), no máximo um por
	 * hangarzinho, com as 5 x 5 colunas em volta do meio em chão firme e livre (chaoLivre) e na frente dele; o nariz para o
	 * hangarzinho ou para a taxiway, até 12 graus torto; quase todo hangarzinho tem o dele. A prova: o lugar 15 blocos para a
	 * taxiway não fica na frente.
	 */
	@Test
	void umLugarDeAviacaoGeralPorHangarzinhoNoChaoLivre() {
		int hangarzinhos = 0;
		int lugares = 0;
		int comHangarzinhos = 0;
		int regionais = 0;
		int[] nariz = new int[2];
		for (PlantaDoAeroporto p : SINTETICOS) {
			Sitio s = p.sitio();
			regionais += s.classe() == Classe.REGIONAL ? 1 : 0;
			List<int[]> deles = new ArrayList<>();
			List<int[]> lotes = p.lotes();
			for (int i = 0; i < p.predios().size(); i++) {
				Predio q = p.predios().get(i);
				if (q.tipo() == Tipo.HANGAR && Math.min(q.largura(), q.profundidade()) < 24) {
					deles.add(lotes.get(i));
				}
			}
			hangarzinhos += deles.size();
			comHangarzinhos += deles.isEmpty() ? 0 : 1;
			Set<Integer> usados = new HashSet<>();
			for (Lugar l : p.lugaresDeAviao()) {
				if (l.onde() != Onde.AVIACAO_GERAL) {
					continue;
				}
				lugares++;
				int qual = naFrente(p, deles, l.x(), l.z());
				assertTrue(qual >= 0, "o lugar da aviação geral fora da frente de um hangarzinho em " + p);
				assertTrue(usados.add(qual), "dois lugares no mesmo hangarzinho");
				// o pátio em volta do meio (5 x 5), livre, e todo na frente do hangarzinho
				double[] q = p.naPlanta(l.x(), l.z());
				int um = (int) Math.round(q[0]);
				int vm = (int) Math.round(q[1]);
				assertEquals(um, q[0], 1e-9, "o meio fora do meio da coluna");
				for (int u = um - PlantaDoAeroporto.MEIO_DA_AVIACAO; u <= um + PlantaDoAeroporto.MEIO_DA_AVIACAO; u++) {
					for (int v = vm - PlantaDoAeroporto.MEIO_DA_AVIACAO; v <= vm + PlantaDoAeroporto.MEIO_DA_AVIACAO; v++) {
						assertTrue(p.chaoLivre(s.x(u, v), s.z(u, v)), "o lugar da aviação geral fora do chão livre em " + p);
						assertEquals(qual, naFrente(p, deles, s.x(u, v) + 0.5, s.z(u, v) + 0.5), "o lugar passa da frente do hangarzinho");
					}
				}
				// o nariz ao longo de v (para o hangarzinho ou para a taxiway), até 12 graus torto
				double[] mais = {s.noMundo(0, 1)[0], s.noMundo(0, 1)[1]};
				double rumo = Math.toRadians(l.rumo());
				double cos = -Math.sin(rumo) * mais[0] + Math.cos(rumo) * mais[1];
				assertTrue(Math.abs(cos) >= Math.cos(Math.toRadians(12.01)), "o nariz torto demais: " + l.rumo());
				nariz[cos > 0 ? 0 : 1]++;
				assertEquals(12, l.tamanho());
			}
			if (!deles.isEmpty()) {
				Lugar l = p.lugaresDeAviao().stream().filter(x -> x.onde() == Onde.AVIACAO_GERAL).findFirst().orElse(null);
				if (l != null) {
					// a prova: 15 blocos para a taxiway, o lugar sai da frente
					int[] para = s.noMundo(0, -15);
					assertTrue(naFrente(p, deles, l.x() + para[0], l.z() + para[1]) < 0, "a prova");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a aviação geral: %d de %d regionais com hangarzinhos (%.0f%%), %d hangarzinhos, %d lugares (%.0f%%);"
				+ " o nariz para o hangarzinho %d, para a taxiway %d%n", comHangarzinhos, regionais, 100.0 * comHangarzinhos / regionais, hangarzinhos,
				lugares, 100.0 * lugares / Math.max(1, hangarzinhos), nariz[0], nariz[1]);
		assertTrue(hangarzinhos > 100, "poucos hangarzinhos: " + hangarzinhos);
		assertTrue(lugares >= 0.85 * hangarzinhos, "hangarzinhos sem o lugar: " + lugares + " de " + hangarzinhos);
		assertTrue(dentroDe3Sigma(comHangarzinhos, regionais, PlantaDoAeroporto.CHANCE_HANGARZINHOS), "os regionais com hangarzinhos");
		assertTrue(dentroDe3Sigma(nariz[0], lugares, PlantaDoAeroporto.AVIACAO_GERAL_DE_FRENTE), "o nariz: " + Arrays.toString(nariz));
	}

	/** O índice do hangarzinho (lote {u0, v0, u1, v1}) em cuja frente fica o ponto (x, z) do mundo, ou -1. */
	private static int naFrente(PlantaDoAeroporto p, List<int[]> lotes, double x, double z) {
		Medidas m = p.sitio().medidas();
		double[] q = p.naPlanta(x, z);
		for (int i = 0; i < lotes.size(); i++) {
			int[] l = lotes.get(i);
			if (q[0] >= l[0] && q[0] <= l[2] && q[1] > m.vTaxi() + m.meiaTaxi() && q[1] < l[1]) {
				return i;
			}
		}
		return -1;
	}

	// ----------------------------------------------------------------------------------------- o nariz da posição
	/**
	 * Onde para o nariz do avião da posição (paradaDoNariz, a crítica 21: a conta é da planta): na barra pintada (12 antes do
	 * terminal) ou 4 antes do lote que avança sobre o pátio (a faixa das pontes de embarque); o ponto fica no pátio e fora dos lotes;
	 * NaN nos outros lugares. A prova: nas posições remotas, a barra pintada fica a 4 ou menos do lote (sem olhar o lote, o nariz
	 * entraria na faixa das pontes).
	 */
	@Test
	void oNarizDaPosicaoParaNaBarraOuAntesDoLote() {
		int naBarra = 0;
		int remotas = 0;
		int provas = 0;
		List<PlantaDoAeroporto> todas = new ArrayList<>(SINTETICOS.subList(0, 100));
		todas.addAll(DO_MUNDO);
		for (PlantaDoAeroporto p : todas) {
			Sitio s = p.sitio();
			Medidas m = s.medidas();
			int vMeio = (m.vPatio0() + m.vTerminal0()) / 2;
			for (Lugar l : p.lugaresDeAviao()) {
				double n = p.paradaDoNariz(l);
				if (l.onde() != Onde.POSICAO) {
					assertTrue(Double.isNaN(n));
					continue;
				}
				int u = s.u((int) Math.floor(l.x()), (int) Math.floor(l.z()));
				int vNariz = (int) Math.round(vMeio + n);
				assertTrue(p.patio(s.x(u, vNariz), s.z(u, vNariz)), "o nariz fora do pátio");
				assertFalse(p.pertoDeLote(u, vNariz, 0), "o nariz num lote");
				if (vNariz == m.vTerminal0() - PlantaDoAeroporto.BARRA_DE_PARADA) {
					naBarra++;
				} else {
					remotas++;
					assertTrue(vNariz < m.vTerminal0() - PlantaDoAeroporto.BARRA_DE_PARADA, "a posição remota depois da barra");
					assertTrue(p.pertoDeLote(u, vNariz + 4, 4), "a posição remota sem o lote 4 adiante");
					provas += p.pertoDeLote(u, m.vTerminal0() - PlantaDoAeroporto.BARRA_DE_PARADA, 4) ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o nariz da posição: %d na barra, %d remotas (antes da faixa das pontes)%n", naBarra, remotas);
		assertTrue(naBarra > 0 && remotas > 0, "naBarra " + naBarra + ", remotas " + remotas);
		assertEquals(remotas, provas, "a prova: a barra das remotas fica a 4 ou menos do lote");
	}

	// ----------------------------------------------------------------------------------------- a ordem dos chunks
	/**
	 * O mesmo aeroporto (com o acidente) em duas instâncias novas: uma pedida coluna a coluna, em ordem, e a outra chunk a chunk numa
	 * ordem embaralhada, com o acidente, os lugares e a mobília pedidos só no fim: as mesmas respostas (a marca, a superfície, a
	 * cerca, o alvo, o chão do aeroporto, o chão dos destroços; o acidente, os lugares, a mobília). A prova (a revisão de
	 * 08/10/2026: antes, o teste não tinha): a mesma comparação contra o aeroporto do mesmo sítio com outra semente acha colunas
	 * diferentes.
	 */
	@Test
	void aOrdemDosChunksNaoMudaOAcidente() {
		int colunas = 0;
		int diferentes = 0;
		int vistos = 0;
		for (PlantaDoAeroporto p : comAcidente()) {
			if (vistos >= 6 || DO_MUNDO.contains(p)) {
				continue;
			}
			vistos++;
			Sitio s = p.sitio();
			int[] c = caixa(p.acidentes().get(0), 20);
			PlantaDoAeroporto a = nova(s);
			Map<Long, String> emOrdem = new HashMap<>();
			for (int x = c[0]; x <= c[2]; x++) {
				for (int z = c[1]; z <= c[3]; z++) {
					emOrdem.put(chave(x, z), respostas(a, x, z));
				}
			}
			PlantaDoAeroporto b = nova(s);
			List<int[]> chunks = new ArrayList<>();
			for (int cx = Math.floorDiv(c[0], 16); cx <= Math.floorDiv(c[2], 16); cx++) {
				for (int cz = Math.floorDiv(c[1], 16); cz <= Math.floorDiv(c[3], 16); cz++) {
					chunks.add(new int[] {cx, cz});
				}
			}
			Collections.shuffle(chunks, new Random(5 + vistos));
			for (int[] ch : chunks) {
				for (int x = Math.max(c[0], ch[0] * 16); x <= Math.min(c[2], ch[0] * 16 + 15); x++) {
					for (int z = Math.max(c[1], ch[1] * 16); z <= Math.min(c[3], ch[1] * 16 + 15); z++) {
						assertEquals(emOrdem.get(chave(x, z)), respostas(b, x, z), "a coluna " + x + "," + z + " de " + p);
						colunas++;
					}
				}
			}
			assertEquals(a.acidentes(), b.acidentes());
			assertEquals(a.lugaresDeAviao(), b.lugaresDeAviao());
			assertEquals(a.objetos(), b.objetos());
			assertEquals(p.acidentes(), b.acidentes());
			if (vistos == 1) {
				// a prova: o mesmo sítio com outra semente
				Sitio outro = new Sitio(s.metropole(), s.classe(), s.medidas(), s.cx(), s.cz(), s.emX(), s.sv(), s.folga(), s.rumo(), s.uT(), s.uG(),
						s.recusados(), s.semente() + 1);
				PlantaDoAeroporto d = nova(outro);
				for (int x = c[0]; x <= c[2]; x++) {
					for (int z = c[1]; z <= c[3]; z++) {
						diferentes += emOrdem.get(chave(x, z)).equals(respostas(d, x, z)) ? 0 : 1;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks do acidente: %d colunas iguais em %d aeroportos; a prova, outra semente: %d diferentes%n",
				colunas, vistos, diferentes);
		assertTrue(colunas > 0 && vistos == 6);
		assertTrue(diferentes > 0, "a prova: outra semente dá as mesmas colunas");
	}

	/** Uma instância nova da planta do sítio sintético (com o acidente), com tudo novo (os povoados, a ferrovia, o chão, o desgaste). */
	private static PlantaDoAeroporto nova(Sitio s) {
		Povoados p = new Povoados(77, (x, z) -> true);
		return PlantaDoAeroporto.de(s, p, new Ferrovias(p, (x, z) -> 64, Ferrovias.SEM_VULCOES), new Greide((x, z) -> 64), new Desgaste(p), PESOS);
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O que a planta responde na coluna (x, z): a marca, a superfície, a cerca, o alvo, o chão do aeroporto e o dos destroços. */
	private static String respostas(PlantaDoAeroporto p, int x, int z) {
		return p.marca(x, z) + "|" + p.superficie(x, z) + "|" + p.cerca(x, z) + "|" + p.alvo(x, z, 70) + "|" + p.noChao(x, z) + "|"
				+ Arrays.toString(p.chaoDoDestroco(x, z));
	}

	// ----------------------------------------------------------------------------------------------- o custo
	/**
	 * O custo: o acidente (a conta do corredor, uma vez por aeroporto) custa até CUSTO_DO_ACIDENTE a mais por planta, na média de
	 * 40 sítios sintéticos com o acidente; de cada planta, o menor tempo de 3 rodadas (a máquina dividida com os outros testes
	 * atrasa uma rodada, não as três). Antes da revisão de 08/10/2026, o teste aceitava 3 vezes a planta sem o acidente mais 40 ms
	 * (10 vezes o custo dela: não reprovava nada). A prova foi feita uma vez, à mão (o doc 12): com o pertoDeRua de antes (a curva
	 * inteira de cada rua em cada ponto do corredor), reprova.
	 */
	@Test
	void oAcidenteCustaPouco() {
		Greide g = new Greide((x, z) -> 64);
		List<Sitio> sitios = new ArrayList<>();
		for (PlantaDoAeroporto p : comAcidente()) {
			if (sitios.size() < 40 && !DO_MUNDO.contains(p)) {
				sitios.add(p.sitio());
			}
		}
		int n = sitios.size();
		long[] com = new long[n];
		long[] sem = new long[n];
		Arrays.fill(com, Long.MAX_VALUE);
		Arrays.fill(sem, Long.MAX_VALUE);
		for (int rodada = 0; rodada < 3; rodada++) {
			for (int i = 0; i < n; i++) {
				long t0 = System.nanoTime();
				PlantaDoAeroporto.de(sitios.get(i), vazio, semTrem, g, desgaste, PESOS, true);
				long t1 = System.nanoTime();
				PlantaDoAeroporto.de(sitios.get(i), vazio, semTrem, g, desgaste, PESOS, false);
				com[i] = Math.min(com[i], t1 - t0);
				sem[i] = Math.min(sem[i], System.nanoTime() - t1);
			}
		}
		long somaCom = Arrays.stream(com).sum();
		long somaSem = Arrays.stream(sem).sum();
		System.out.printf(Locale.ROOT, "[medida] a planta com o acidente: %.2f ms, sem ele: %.2f ms (o menor de 3 rodadas, média de %d)%n", somaCom / 1e6 / n,
				somaSem / 1e6 / n, n);
		assertTrue(n == 40, "poucos sítios com o acidente: " + n);
		assertTrue(somaCom - somaSem < CUSTO_DO_ACIDENTE * n, "o acidente custa demais: " + (somaCom - somaSem) / 1e6 / n + " ms a mais por planta");
	}

	/** O teto do custo do acidente, por planta (ns): 3 ms (medido em 08/10/2026: ~1,1 ms; antes da revisão, 4 a 6 ms). */
	private static final long CUSTO_DO_ACIDENTE = 3_000_000L;
}
