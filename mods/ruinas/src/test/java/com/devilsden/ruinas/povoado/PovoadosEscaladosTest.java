package com.devilsden.ruinas.povoado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.povoado.Povoados.Densidade;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O MUNDO ESCALADO DA J2 (26/11/2026; o pedido do dono de 22/11/2026: os povoados "pelo menos 30% maiores", na ÁREA, escolhido às ~19:05):
 * o Povoados.doJogo (o mapa que o jogo usa, pelo SalDosPovoados) contra o mundo de antes (o new Povoados de 2 argumentos), no mesmo sal do
 * PovoadosTest e na mesma área de 64 × 64 km.
 * <p>
 * Confere: os mesmos centros, sementes, raios sorteados e rodovias, e só o disco maior (o raio × √1,3); as contagens e as folgas, nenhuma
 * sobreposição; toda vila com estrada; as proporções aprovadas pelo raio sorteado (o metrô em ~37%, o aeroporto em ~20% e metade dele
 * internacional, os limiares da vila); a conta pela área; e a DIGITAL NOVA do mundo escalado (os povoados da área, a linha [medida]).
 */
class PovoadosEscaladosTest {
	private static final long SAL = 0x5EED_2026_1004L;
	/** A área medida: 64 × 64 km (a do PovoadosTest). */
	private static final int LADO = 65536;
	/** As ruínas: 100 × 100 quadrados de 640 (64 × 64 km). */
	private static final int RUINAS = LADO / Povoados.CELULA_RUINA;
	/**
	 * A DIGITAL do mundo escalado (os nós e as ruínas da área, na ordem das células: o tipo, o x, o z, o disco, o raio sorteado e a semente):
	 * tirada na 1ª rodada da J2, 26/11/2026 (665 vilas, 58 metrópoles, 4.574 ruínas).
	 */
	static final long DIGITAL = 0xA768CCB6F5D7C2D5L;

	private static Povoados antes() {
		return new Povoados(SAL, (x, z) -> false);
	}

	private static Povoados jogo() {
		return Povoados.doJogo(SAL, (x, z) -> false);
	}

	private static List<Povoado> nos(Povoados p) {
		List<Povoado> nos = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_VILA; cz++) {
				Povoado no = p.noDaCelula(cx, cz);
				if (no != null) {
					nos.add(no);
				}
			}
		}
		return nos;
	}

	private static List<Povoado> ruinas(Povoados p) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < RUINAS; cx++) {
			for (int cz = 0; cz < RUINAS; cz++) {
				Povoado r = p.ruinaDaCelula(cx, cz);
				if (r != null) {
					l.add(r);
				}
			}
		}
		return l;
	}

	/** O disco do raio sorteado no mapa do jogo: round(raio × √1,3). */
	private static int disco(int sorteado) {
		return (int) Math.round(sorteado * Math.sqrt(Povoados.ESCALA_DO_JOGO));
	}

	@Test
	void osMesmosCentrosESoODiscoCresce() {
		Povoados a = antes();
		Povoados j = jogo();
		int[] menor = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE};
		int[] maior = {Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		int nos = 0;
		for (int cx = 0; cx < LADO / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_VILA; cz++) {
				Povoado de = a.noDaCelula(cx, cz);
				Povoado no = j.noDaCelula(cx, cz);
				assertEquals(de == null, no == null, "a célula de vila (" + cx + ", " + cz + ") mudou: " + de + " / " + no);
				if (de == null) {
					continue;
				}
				nos++;
				assertEquals(de.raio(), de.raioSorteado(), "o mundo de antes com o raio sorteado diferente do disco: " + de);
				assertEquals(de.tipo(), no.tipo());
				assertEquals(de.x(), no.x(), "o centro andou: " + de + " / " + no);
				assertEquals(de.z(), no.z(), "o centro andou: " + de + " / " + no);
				assertEquals(de.semente(), no.semente());
				assertEquals(de.raio(), no.raioSorteado(), "o raio sorteado mudou: " + de + " / " + no);
				assertEquals(disco(de.raio()), no.raio(), "o disco: " + no);
				int k = no.tipo() == Tipo.VILA ? 0 : 1;
				menor[k] = Math.min(menor[k], no.raio());
				maior[k] = Math.max(maior[k], no.raio());
			}
		}
		int sumidas = 0;
		int ruinas = 0;
		for (int cx = 0; cx < RUINAS; cx++) {
			for (int cz = 0; cz < RUINAS; cz++) {
				Povoado de = a.ruinaDaCelula(cx, cz);
				Povoado r = j.ruinaDaCelula(cx, cz);
				if (r != null) {
					assertNotNull(de, "uma ruína nova no mundo escalado: " + r);
					assertEquals(de.x(), r.x());
					assertEquals(de.z(), r.z());
					assertEquals(de.semente(), r.semente());
					assertEquals(de.raio(), r.raioSorteado());
					assertEquals(disco(de.raio()), r.raio());
					menor[2] = Math.min(menor[2], r.raio());
					maior[2] = Math.max(maior[2], r.raio());
					ruinas++;
				} else if (de != null) {
					sumidas++;
				}
			}
		}
		// as rodovias: as mesmas ligações e as mesmas curvas (de centro a centro, pela semente)
		List<Trecho> ta = a.trechosPerto(0, 0, LADO, LADO, 0);
		List<Trecho> tj = j.trechosPerto(0, 0, LADO, LADO, 0);
		assertEquals(ta.size(), tj.size(), "as rodovias mudaram");
		for (int i = 0; i < ta.size(); i++) {
			assertEquals(ta.get(i).semente(), tj.get(i).semente());
			assertEquals(ta.get(i).comprimento(), tj.get(i).comprimento(), 1e-9);
		}
		System.out.printf(Locale.ROOT, "[medida] J2, os mesmos centros: %d nós e %d rodovias iguais; os discos: vila %d a %d, metrópole %d a %d, ruína %d a %d; "
				+ "%d ruínas, %d sumidas (%.1f%%, encostavam no disco maior)%n", nos, ta.size(), menor[0], maior[0], menor[1], maior[1], menor[2],
				maior[2], ruinas, sumidas, 100.0 * sumidas / (ruinas + sumidas));
		assertTrue(menor[0] >= 103 && maior[0] <= 171, "a vila de 103 a 171");
		assertTrue(menor[1] >= 433 && maior[1] <= 593, "a metrópole de 433 a 593");
		assertTrue(menor[2] >= 16 && maior[2] <= 39, "a ruína de 16 a 39");
		assertTrue(sumidas < 0.05 * (ruinas + sumidas), "ruínas demais sumiram: " + sumidas);
	}

	/** A borda a borda de dois povoados (negativa: os discos se sobrepõem). */
	private static double folga(Povoado p, Povoado q) {
		return p.distancia(q.x(), q.z()) - p.raio() - q.raio();
	}

	/** As menores folgas: vila-vila, vila-metrópole, metrópole-metrópole, ruína-nó e ruína-ruína. */
	private static double[] folgas(Povoados p) {
		List<Povoado> nos = nos(p);
		double[] f = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		for (int i = 0; i < nos.size(); i++) {
			for (int k = i + 1; k < nos.size(); k++) {
				Povoado a = nos.get(i);
				Povoado b = nos.get(k);
				int qual = a.tipo() == Tipo.VILA && b.tipo() == Tipo.VILA ? 0 : a.tipo() == b.tipo() ? 2 : 1;
				f[qual] = Math.min(f[qual], folga(a, b));
			}
		}
		List<Povoado> ruinas = ruinas(p);
		for (Povoado r : ruinas) {
			for (Povoado no : p.nosPerto(r.x(), r.z(), 1)) {
				f[3] = Math.min(f[3], folga(r, no));
			}
		}
		for (int i = 0; i < ruinas.size(); i++) {
			for (int k = i + 1; k < ruinas.size(); k++) {
				Povoado a = ruinas.get(i);
				Povoado b = ruinas.get(k);
				if (Math.abs(a.x() - b.x()) < 2000 && Math.abs(a.z() - b.z()) < 2000) {
					f[4] = Math.min(f[4], folga(a, b));
				}
			}
		}
		return f;
	}

	@Test
	void nenhumaSobreposicaoEAsFolgas() {
		double[] a = folgas(antes());
		double[] j = folgas(jogo());
		System.out.printf(Locale.ROOT, "[medida] J2, as menores folgas de borda a borda (antes → no jogo): vila-vila %.0f → %.0f, vila-metrópole %.0f → %.0f, "
				+ "metrópole-metrópole %.0f → %.0f, ruína-nó %.0f → %.0f, ruína-ruína %.0f → %.0f%n", a[0], j[0], a[1], j[1], a[2], j[2], a[3], j[3], a[4], j[4]);
		for (int k = 0; k < j.length; k++) {
			assertTrue(j[k] > 0, "dois discos se sobrepõem no mundo escalado (a folga " + k + ": " + j[k] + ")");
		}
		// a ruína fica a 60 de folga dos discos, os maiores (a regra de antes no disco maior)
		assertTrue(j[3] >= 60, "uma ruína a menos de 60 de um disco: " + j[3]);
	}

	@Test
	void todaVilaComEstrada() {
		Povoados j = jogo();
		List<Povoado> nos = nos(j);
		int ligados = 0;
		for (Povoado no : nos) {
			if (!j.vizinhas(no).isEmpty()) {
				ligados++;
			}
		}
		System.out.printf("[medida] J2, os povoados com estrada no mundo escalado: %d de %d%n", ligados, nos.size());
		assertTrue(ligados >= 0.97 * nos.size(), "só " + ligados + " de " + nos.size() + " têm estrada");
		// e a rodovia que chega na vila nasce no centro dela (o disco maior não muda a ligação)
		for (Trecho t : j.trechosPerto(0, 0, LADO, LADO, 0)) {
			assertEquals(t.a().x(), t.xs()[0], 1e-9);
			assertEquals(t.b().z(), t.zs()[t.zs().length - 1], 1e-9);
		}
	}

	@Test
	void asProporcoesPeloRaioSorteado() {
		// 160 × 160 km de células de metrópole (~800) e de vila (~4.600): a fração de cada coisa nos dois mundos
		int celulas = 26;
		int[] a = new int[9];
		int[] j = new int[9];
		int metropoles = 0;
		int vilas = 0;
		int peloDisco = 0;
		int[] kitA = new int[KIT.length + 1];
		int[] kitJ = new int[KIT.length + 1];
		Povoados pa = antes();
		Povoados pj = jogo();
		for (int cx = 0; cx < celulas; cx++) {
			for (int cz = 0; cz < celulas; cz++) {
				Povoado ma = pa.metropoleDaCelula(cx, cz);
				Povoado mj = pj.metropoleDaCelula(cx, cz);
				assertEquals(ma == null, mj == null);
				if (ma == null) {
					continue;
				}
				metropoles++;
				contar(a, ma);
				contar(j, mj);
				peloDisco += mj.raio() >= PlantaDoMetro.RAIO_MINIMO ? 1 : 0;
			}
		}
		for (int cx = 0; cx < celulas * 3; cx++) {
			for (int cz = 0; cz < celulas * 3; cz++) {
				Povoado va = pa.noDaCelula(cx, cz);
				Povoado vj = pj.noDaCelula(cx, cz);
				if (va == null || va.tipo() != Tipo.VILA) {
					continue;
				}
				vilas++;
				contar(a, va);
				contar(j, vj);
				// o KIT PLANEJADO (a revisão da J2, 28/11/2026): a tentativa e o kit da base (o de antes da área) são os mesmos nos dois mapas; as
				// vagas a mais do mapa do jogo pulam o hospital e o shopping
				int t = PlantaDaVila.tentativa(va, pa);
				assertEquals(t, PlantaDaVila.tentativa(vj, pj), "a tentativa (a vocação) mudou com a escala: " + vj);
				assertEquals(PlantaDaVila.kitDaBase(va, pa, t), PlantaDaVila.kitDaBase(vj, pj, t), "o kit da base mudou com a escala: " + vj);
				contarKit(kitA, PlantaDaVila.kitPlanejado(va, pa, t));
				contarKit(kitJ, PlantaDaVila.kitPlanejado(vj, pj, t));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] J2, as proporções (antes = no jogo, pelo raio sorteado): de %d metrópoles, o porte do metrô %.1f%%, o aeroporto "
				+ "%.1f%%, o internacional %.1f%% dos aeroportos (pelo DISCO, o metrô iria a %.1f%%); de %d vilas, a ELEGIBILIDADE (o raio sorteado no "
				+ "limiar): ao hospital %.1f%%, ao shopping %.1f%%, ao banco %.1f%%, ao 2º banco %.1f%%, à 2ª oficina %.1f%%%n", metropoles,
				100.0 * j[0] / metropoles, 100.0 * j[1] / metropoles, 100.0 * j[2] / Math.max(1, j[1]), 100.0 * peloDisco / metropoles, vilas,
				100.0 * j[3] / vilas, 100.0 * j[4] / vilas, 100.0 * j[5] / vilas, 100.0 * j[6] / vilas, 100.0 * j[7] / vilas);
		StringBuilder kit = new StringBuilder();
		for (int k = 0; k < KIT.length; k++) {
			kit.append(String.format(Locale.ROOT, "%s %.1f%% → %.1f%%; ", KIT[k], 100.0 * kitA[k] / vilas, 100.0 * kitJ[k] / vilas));
		}
		System.out.printf(Locale.ROOT, "[medida] J2, o kit planejado das %d vilas (o kitPlanejado na tentativa, antes → no jogo): %so kit médio %.2f → %.2f%n",
				vilas, kit, (double) kitA[KIT.length] / vilas, (double) kitJ[KIT.length] / vilas);
		for (int k = 0; k < a.length; k++) {
			assertEquals(a[k], j[k], "a elegibilidade " + k + " mudou com a escala");
		}
		// o hospital e o shopping (os de limiar, um por vila: o pedido 3.4) na mesma fração; os outros crescem com a área
		for (int k = 0; k < KIT.length; k++) {
			if (KIT[k].equals("HOSPITAL") || KIT[k].equals("SHOPPING")) {
				assertEquals(kitA[k], kitJ[k], "a fração de vilas com " + KIT[k] + " no kit planejado mudou com a escala");
			} else {
				assertTrue(kitJ[k] >= kitA[k], KIT[k] + ": menos vilas com ele no mapa do jogo");
			}
		}
		assertTrue(kitJ[KIT.length] > kitA[KIT.length], "o kit planejado não cresceu com a área");
		double metro = (double) j[0] / metropoles;
		double aeroporto = (double) j[1] / metropoles;
		assertTrue(metro > 0.33 && metro < 0.42, "o metrô fora de ~37%: " + metro);
		assertTrue(aeroporto > 0.17 && aeroporto < 0.24, "o aeroporto fora de ~20%: " + aeroporto);
	}

	/** Os estabelecimentos grandes da vila, na ordem de antes. */
	private static final String[] KIT = {"IGREJA", "MERCADO", "ESCOLA", "DELEGACIA", "HOSPITAL", "SHOPPING", "BOMBEIROS", "GALPAO"};

	/** Soma o kit: cada tipo e, na última posição, o tamanho. */
	private static void contarKit(int[] n, java.util.SortedSet<String> kit) {
		for (int k = 0; k < KIT.length; k++) {
			n[k] += kit.contains(KIT[k]) ? 1 : 0;
		}
		n[KIT.length] += kit.size();
	}

	/**
	 * A ELEGIBILIDADE que o raio sorteado decide (a lista da J2, linhas 8 a 10 e 16): o metrô e o aeroporto pela conta deles; nas vilas, só o
	 * raio sorteado no limiar (igual nos dois mapas por construção: a fração de vilas com cada um no kit é a conta de cima, e os limiares na
	 * planta, o PlantasEscaladasTest).
	 */
	private static void contar(int[] n, Povoado p) {
		if (p.tipo() == Tipo.METROPOLE) {
			n[0] += PlantaDoMetro.porteDoMetro(p) ? 1 : 0;
			n[1] += Aeroportos.tem(p) ? 1 : 0;
			n[2] += Aeroportos.tem(p) && Aeroportos.classe(p) == Aeroportos.Classe.INTERNACIONAL ? 1 : 0;
			return;
		}
		n[3] += p.raioSorteado() >= 100 ? 1 : 0;
		n[4] += p.raioSorteado() >= 120 ? 1 : 0;
		n[5] += p.raioSorteado() >= com.devilsden.ruinas.cidade.ComercioDaCidade.RAIO_DO_BANCO ? 1 : 0;
		n[6] += p.raioSorteado() >= com.devilsden.ruinas.cidade.ComercioDaCidade.RAIO_DO_SEGUNDO_BANCO ? 1 : 0;
		n[7] += p.raioSorteado() >= com.devilsden.ruinas.cidade.ComercioDaCidade.RAIO_DA_SEGUNDA_OFICINA ? 1 : 0;
	}

	/**
	 * A VILA NUNCA SOBRE A METRÓPOLE (a revisão da J2, 28/11/2026): a regra da vila perto da metrópole lê o raio sorteado, e os dois discos
	 * crescem; num pedaço grande (2.000 × 2.000 células de vila, 4.096 × 4.096 km; só os povoados, segundos), o mapa do jogo apara o disco da
	 * vila que chegaria a menos de FOLGA_DA_VILA_NA_METROPOLE de uma metrópole. As mesmas vilas nos dois mapas (nenhuma some), os mesmos
	 * centros, sementes e raios sorteados; quantos pares se sobreporiam sem a apara, quantas vilas aparadas e as menores folgas.
	 */
	@Test
	void aVilaNuncaSobreAMetropole() {
		assertEquals(com.devilsden.ruinas.cidade.PlantaDaMetropole.FORA_DO_CHAO, Povoados.FOLGA_DA_VILA_NA_METROPOLE);
		assertEquals(593, Povoados.MAIOR_DISCO);
		Povoados a = antes();
		Povoados j = jogo();
		int lado = 2000;
		int vilas = 0;
		int sobrepostas = 0;
		int aparadas = 0;
		int menorDisco = Integer.MAX_VALUE;
		double menorAntes = Double.MAX_VALUE;
		double menorSemAApara = Double.MAX_VALUE;
		double menorNoJogo = Double.MAX_VALUE;
		String pior = "";
		long t0 = System.nanoTime();
		for (int cx = 0; cx < lado; cx++) {
			for (int cz = 0; cz < lado; cz++) {
				Povoado va = a.noDaCelula(cx, cz);
				Povoado vj = j.noDaCelula(cx, cz);
				assertEquals(va == null, vj == null, "a célula de vila mudou");
				if (va == null || va.tipo() != Tipo.VILA) {
					continue;
				}
				assertEquals(Tipo.VILA, vj.tipo());
				assertEquals(va.x(), vj.x());
				assertEquals(va.z(), vj.z());
				assertEquals(va.semente(), vj.semente());
				assertEquals(va.raio(), vj.raioSorteado());
				vilas++;
				int semAApara = disco(va.raio());
				assertTrue(vj.raio() <= semAApara && vj.raio() >= 1, "o disco da vila");
				if (vj.raio() < semAApara) {
					aparadas++;
					menorDisco = Math.min(menorDisco, vj.raio());
				}
				int mx = Math.floorDiv(va.x(), Povoados.CELULA_METROPOLE);
				int mz = Math.floorDiv(va.z(), Povoados.CELULA_METROPOLE);
				for (int i = -1; i <= 1; i++) {
					for (int k = -1; k <= 1; k++) {
						Povoado ma = a.metropoleDaCelula(mx + i, mz + k);
						Povoado mj = j.metropoleDaCelula(mx + i, mz + k);
						if (ma == null) {
							continue;
						}
						double d = ma.distancia(va.x(), va.z());
						menorAntes = Math.min(menorAntes, d - ma.raio() - va.raio());
						double sem = d - mj.raio() - semAApara;
						sobrepostas += sem < 0 ? 1 : 0;
						if (sem < menorSemAApara) {
							menorSemAApara = sem;
							pior = vj + " / " + mj;
						}
						menorNoJogo = Math.min(menorNoJogo, d - mj.raio() - vj.raio());
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] J2, a vila sobre a metrópole em %d × %d células de vila (%d vilas): a menor folga vila-metrópole antes %.1f; no jogo "
				+ "sem a apara %.1f (%s), %d pares sobrepostos; com a apara: %d vilas aparadas (o menor disco %d), a menor folga %.1f; %.1f s%n", lado, lado,
				vilas, menorAntes, menorSemAApara, pior, sobrepostas, aparadas, aparadas > 0 ? menorDisco : 0, menorNoJogo, (System.nanoTime() - t0) / 1e9);
		assertTrue(menorNoJogo >= Povoados.FOLGA_DA_VILA_NA_METROPOLE, "uma vila a menos de " + Povoados.FOLGA_DA_VILA_NA_METROPOLE + " de uma metrópole: "
				+ menorNoJogo);
		assertTrue(sobrepostas > 0 && aparadas >= sobrepostas, "a apara não foi exercitada: " + sobrepostas + " sobrepostas, " + aparadas + " aparadas");
	}

	@Test
	void aContaPelaArea() {
		// o mundo de antes: a escala 1 e o número de antes, sem dado
		for (Povoado p : nos(antes())) {
			assertEquals(1.0, p.escalaDaArea());
			for (int n = 0; n < 12; n++) {
				for (Densidade d : Densidade.values()) {
					assertEquals(n, p.pelaArea(n, d));
				}
			}
		}
		Povoado esquina = new Povoado(Tipo.CRUZAMENTO, 5, 7, 0, 99L);
		assertEquals(1.0, esquina.escalaDaArea());
		assertEquals(0, esquina.raioSorteado());
		// o mundo do jogo: a escala de cada povoado perto de 1,3, e a média do pelaArea a 1% de n × a escala
		List<Povoado> todos = new ArrayList<>(nos(jogo()));
		todos.addAll(ruinas(jogo()));
		double soma = 0;
		double menor = 9;
		double maior = 0;
		for (Povoado p : todos) {
			double e = p.escalaDaArea();
			soma += e;
			menor = Math.min(menor, e);
			maior = Math.max(maior, e);
		}
		for (int n : new int[] {1, 2, 3, 5, 14}) {
			for (Densidade d : Densidade.values()) {
				double feito = 0;
				double alvo = 0;
				for (Povoado p : todos) {
					int k = p.pelaArea(n, d);
					assertTrue(k == (int) Math.floor(n * p.escalaDaArea()) || k == (int) Math.floor(n * p.escalaDaArea()) + 1, "fora do arredondamento");
					feito += k;
					alvo += n * p.escalaDaArea();
				}
				assertEquals(1, feito / alvo, 0.03, "a média do pelaArea(" + n + ", " + d + ") fora de n × a escala");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] J2, a escala da área de %d povoados: média %.4f, de %.4f a %.4f%n", todos.size(), soma / todos.size(), menor,
				maior);
		// a ruína pequena arredonda mais: o raio 17 vira 19 (1,249) e o 18 vira 21 (1,361), medido em 26/11/2026
		assertTrue(menor > 1.24 && maior < 1.37, "a escala da área fora de ~1,3: de " + menor + " a " + maior);
		assertEquals(1.3, soma / todos.size(), 0.01);
	}

	/**
	 * O MUNDO DO DONO (a semente -977011983113982915, a partida de 22/11/2026; o spawn em (-48, 144), o level.dat do escopo G2): as cidades
	 * perto do spawn, antes e no jogo, para as câmeras do roteiro ajuste-j2-povoados (os centros são os mesmos nos dois mapas).
	 */
	@Test
	void oMundoDoDono() throws java.io.IOException {
		long salDosVulcoes = com.devilsden.ruinas.estrada.SementeDoJogo.salDosVulcoes(-977011983113982915L);
		Povoados j = Povoados.doJogo(Povoados.mistura(salDosVulcoes ^ 0x50F0AD05_C1DADE5L),
				(x, z) -> com.devilsden.terra.vulcao.Vulcoes.naRegiao(salDosVulcoes, x, z));
		int sx = -48;
		int sz = 144;
		List<Povoado> perto = new ArrayList<>(j.nosPerto(sx, sz, 4));
		for (int cx = Math.floorDiv(sx, Povoados.CELULA_METROPOLE) - 2; cx <= Math.floorDiv(sx, Povoados.CELULA_METROPOLE) + 2; cx++) {
			for (int cz = Math.floorDiv(sz, Povoados.CELULA_METROPOLE) - 2; cz <= Math.floorDiv(sz, Povoados.CELULA_METROPOLE) + 2; cz++) {
				Povoado m = j.metropoleDaCelula(cx, cz);
				if (m != null && !perto.contains(m)) {
					perto.add(m);
				}
			}
		}
		perto.sort((p, q) -> Double.compare(p.distancia(sx, sz), q.distancia(sx, sz)));
		StringBuilder t = new StringBuilder();
		int vilas = 0;
		int metropoles = 0;
		for (Povoado p : perto) {
			boolean vila = p.tipo() == Tipo.VILA;
			if (vila ? vilas++ >= 4 : metropoles++ >= 2) {
				continue;
			}
			t.append(String.format(Locale.ROOT, "; %s em (%d, %d), o raio %d → %d, a %.0f do spawn (a borda de antes a %.0f)",
					vila ? "a vila" : "a metrópole", p.x(), p.z(), p.raioSorteado(), p.raio(), p.distancia(sx, sz), p.distancia(sx, sz) - p.raioSorteado()));
		}
		System.out.println("[medida] J2, o mundo do dono perto do spawn (-48, 144)" + t);
		assertTrue(metropoles > 0 && vilas > 0, "nenhuma cidade perto do spawn do dono");
	}

	@Test
	void oTextoDoPovoadoFicaODeAntes() {
		Povoado de = new Povoado(Tipo.METROPOLE, 2252, 4192, 509, 3853559948427164370L);
		assertEquals("Povoado[tipo=METROPOLE, x=2252, z=4192, raio=509, semente=3853559948427164370]", de.toString());
		Povoado escalado = new Povoado(Tipo.METROPOLE, 2252, 4192, 580, 3853559948427164370L, 509);
		assertEquals("Povoado[tipo=METROPOLE, x=2252, z=4192, raio=580, semente=3853559948427164370, raioSorteado=509]", escalado.toString());
	}

	@Test
	void aDigitalDoMundoEscalado() {
		Povoados j = jogo();
		long h = 0x4A32_2026_1126L;
		int vilas = 0;
		int metropoles = 0;
		for (Povoado no : nos(j)) {
			h = mistura(h, no);
			vilas += no.tipo() == Tipo.VILA ? 1 : 0;
			metropoles += no.tipo() == Tipo.METROPOLE ? 1 : 0;
		}
		List<Povoado> ruinas = ruinas(j);
		for (Povoado r : ruinas) {
			h = mistura(h, r);
		}
		System.out.printf(Locale.ROOT, "[medida] J2, o mundo escalado (64 x 64 km, o sal do PovoadosTest): %d vilas, %d metrópoles, %d ruínas; a digital 0x%016XL%n",
				vilas, metropoles, ruinas.size(), h);
		assertEquals(DIGITAL, h, String.format(Locale.ROOT, "a digital do mundo escalado mudou: 0x%016XL", h));
		// e o mundo de antes não tem a digital nova (a escala muda o mundo)
		long ha = 0x4A32_2026_1126L;
		for (Povoado no : nos(antes())) {
			ha = mistura(ha, no);
		}
		assertTrue(ha != h);
	}

	private static long mistura(long h, Povoado p) {
		long[] campos = {p.tipo().ordinal(), p.x(), p.z(), p.raio(), p.raioSorteado(), p.semente()};
		for (long c : campos) {
			h = Povoados.mistura(h ^ c);
		}
		return h;
	}
}
