package com.devilsden.ruinas.industria;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias.Sitio;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * OS DISTRITOS NO MUNDO DE VERDADE DAS RUÍNAS (a revisão do M4A5, 16/10/2026): o Rodovias inteiro (com os POSTOS das rodovias, que o
 * MundoDaIndustria não tem) e o IndustriasDoMundo.de dele, como no jogo. Cada teste com a prova:
 * 1. o núcleo fica longe dos prédios da beira das rodovias (os postos: até ~50 do meio da pista; o núcleo só ficava a 40 dela); a prova:
 *    os sítios contados sem os postos (a conta de antes) caem em cima de algum;
 * 2. o terreno reservado (a cratera e o espinho de fora não nascem ali) cobre toda coluna que o distrito mexe; a prova: o alcance de
 *    antes (o acesso com 6 de folga) deixava de fora colunas do talude da ponta do acesso;
 * 3. o acesso escolhido não passa pelo núcleo nem pela mistura de outro distrito;
 * 4. o custo por chunk (o que o Estrada.place e as cicatrizes da Terra perguntam em todo chunk do mundo);
 * 5. os postos das rodovias perto dos distritos saem iguais num Rodovias sem distrito nenhum (ler não muda).
 */
class IndustriasNoRodoviasTest {
	private static final long SAL = 22;
	private static final int CELULAS = 16;
	static final double[] PESOS = {25, 25, 25, 25};
	static Rodovias rodovias;
	static IndustriasDoMundo mundo;
	static final List<Sitio> SITIOS = new ArrayList<>();
	static final List<Povoado> METROPOLES = new ArrayList<>();

	@BeforeAll
	static void montar() {
		long inicio = System.nanoTime();
		Povoados p = new Povoados(Povoados.mistura(SAL ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(SAL, x, z));
		rodovias = new Rodovias(p, RelevoDeMentira::chao, MundoDaIndustria.vulcoes(SAL), (x, z) -> PESOS, false);
		mundo = IndustriasDoMundo.de(rodovias, MundoDaIndustria.vulcoes(SAL));
		for (int cx = 0; cx < CELULAS; cx++) {
			for (int cz = 0; cz < CELULAS; cz++) {
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					METROPOLES.add(m);
					Sitio s = mundo.industrias().sitio(m);
					if (s != null) {
						SITIOS.add(s);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo %d com o Rodovias: %d metrópoles, %d distritos, %.1f s; os motivos: %s%n", SAL, METROPOLES.size(),
				SITIOS.size(), (System.nanoTime() - inicio) / 1e9, Industrias.motivos());
		assertTrue(SITIOS.size() >= 6, "poucos distritos: " + SITIOS.size());
	}

	@AfterAll
	static void soltar() {
		SITIOS.clear();
		METROPOLES.clear();
		rodovias = null;
		mundo = null;
	}

	private static List<int[]> postos(int[] n, double folga) {
		return IndustriasDoMundo.postosPerto(rodovias.povoados(), t -> rodovias.plantaDaRodovia(t).predios(), n[0], n[1], n[2], n[3], folga);
	}

	// ============================================================================================ 1. os postos
	@Test
	void oNucleoFicaLongeDosPostos() {
		int pertoDeAlgum = 0;
		for (Sitio s : SITIOS) {
			int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
			for (int[] q : postos(n, 80)) {
				double d = Industrias.distancia(n, q);
				assertTrue(d >= Industrias.LONGE_DO_POSTO - 1e-6, "o posto " + java.util.Arrays.toString(q) + " a " + d + " do núcleo: " + s);
				pertoDeAlgum += d < 80 ? 1 : 0;
			}
		}
		// a prova: os mesmos distritos sem os postos (a conta de antes da revisão) caem em cima de algum
		Pistas pistas = rodovias.pistas().pistas();
		QuedasDoMundo quedas = rodovias.quedas();
		Industrias semPostos = new Industrias(rodovias.povoados(), rodovias.ferrovias(), rodovias.aeroportos().aeroportos(), MundoDaIndustria.vulcoes(SAL),
				rodovias.greide()::chaoEm, MundoDaIndustria.caixasDasPistas(pistas), MundoDaIndustria.caixasDasQuedas(quedas));
		int antes = 0;
		int violados = 0;
		for (Povoado m : METROPOLES) {
			Sitio s = semPostos.sitio(m);
			if (s == null) {
				continue;
			}
			antes++;
			int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
			for (int[] q : postos(n, Industrias.LONGE_DO_POSTO)) {
				if (Industrias.distancia(n, q) < Industrias.LONGE_DO_POSTO) {
					violados++;
					break;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os postos: %d prédios de rodovia a até 80 do núcleo, nenhum a menos de %.0f; sem a regra, %d de %d distritos com"
				+ " um posto a menos de %.0f%n", pertoDeAlgum, Industrias.LONGE_DO_POSTO, violados, antes, Industrias.LONGE_DO_POSTO);
		assertTrue(violados > 0, "a prova dos postos não pegou: nenhum distrito de antes perto de um posto");
	}

	// ================================================================================== 2. o terreno reservado
	@Test
	void oTerrenoReservadoCobreTudoQueODistritoMexe() {
		long colunas = 0;
		int foraDoAlcanceDeAntes = 0;
		for (Sitio s : SITIOS) {
			PlantaDaIndustria p = mundo.planta(s.cidade());
			assertNotNull(p);
			int[] a = p.alcance();
			int[] doSitio = s.alcance();
			assertTrue(doSitio[0] <= a[0] && doSitio[1] <= a[1] && doSitio[2] >= a[2] && doSitio[3] >= a[3], "o alcance da planta fora do do sítio: " + s);
			int[] antes = alcanceDeAntes(s);
			for (int x = a[0]; x <= a[2]; x++) {
				for (int z = a[1]; z <= a[3]; z++) {
					// o núcleo e a mistura sempre estiveram dentro: só o acesso conta
					if (s.distanciaAoNucleo(x + 0.5, z + 0.5) <= Industrias.MISTURA + 1 || p.chao(x, z) == PlantaDaIndustria.Chao.FORA) {
						continue;
					}
					colunas++;
					assertTrue(mundo.reservado(x, z, x, z), "a coluna " + x + ", " + z + " do acesso fora do terreno reservado: " + s);
					if (x < antes[0] || x > antes[2] || z < antes[1] || z > antes[3]) {
						foraDoAlcanceDeAntes++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o terreno reservado: %d colunas do acesso, todas reservadas; %d delas fora do alcance de antes (a folga 6)%n",
				colunas, foraDoAlcanceDeAntes);
		assertTrue(colunas > 1000, "poucas colunas de acesso: " + colunas);
		assertTrue(foraDoAlcanceDeAntes > 0, "a prova: o alcance de antes já cobria o talude do acesso");
	}

	/** O alcance do sítio de antes da revisão: o núcleo com a mistura e os acessos com 6 de folga. */
	private static int[] alcanceDeAntes(Sitio s) {
		int[] a = {s.x0() - Industrias.MISTURA, s.z0() - Industrias.MISTURA, s.x1() + Industrias.MISTURA, s.z1() + Industrias.MISTURA};
		for (double[] t : s.acessos()) {
			a[0] = Math.min(a[0], (int) Math.floor(Math.min(t[0], t[2])) - 6);
			a[1] = Math.min(a[1], (int) Math.floor(Math.min(t[1], t[3])) - 6);
			a[2] = Math.max(a[2], (int) Math.floor(Math.max(t[0], t[2])) + 6);
			a[3] = Math.max(a[3], (int) Math.floor(Math.max(t[1], t[3])) + 6);
		}
		return a;
	}

	// ============================================================================ 3. o acesso e os outros distritos
	@Test
	void oAcessoNaoCortaOutroDistrito() {
		int conferidos = 0;
		for (Sitio s : SITIOS) {
			PlantaDaIndustria p = mundo.planta(s.cidade());
			if (p.acesso() == null) {
				continue;
			}
			double[] a = p.acesso();
			for (Sitio o : mundo.industrias().sitiosPerto((int) Math.min(a[0], a[2]), (int) Math.min(a[1], a[3]), (int) Math.max(a[0], a[2]),
					(int) Math.max(a[1], a[3]), 64)) {
				if (o.cidade().semente() == s.cidade().semente()) {
					continue;
				}
				int[] m = {o.x0() - Industrias.MISTURA, o.z0() - Industrias.MISTURA, o.x1() + Industrias.MISTURA, o.z1() + Industrias.MISTURA};
				assertFalse(PlantaDaIndustria.cruza(a, m, PlantaDaIndustria.MEIO_ACESSO + PlantaDaIndustria.TALUDE_DO_ACESSO), "o acesso de " + s + " corta " + o);
				conferidos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o acesso e os outros distritos: %d pares perto, nenhum cortado%n", conferidos);
	}

	// =================================================================== 5. o resto do mundo não muda
	/**
	 * Os prédios das rodovias perto dos distritos (o que a regra dos postos passou a ler) saem iguais num Rodovias novo, sem distrito
	 * nenhum calculado: ler os postos não muda os postos.
	 */
	@Test
	void osPostosSaemIguaisSemOsDistritos() {
		Povoados p = new Povoados(Povoados.mistura(SAL ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(SAL, x, z));
		Rodovias limpo = new Rodovias(p, RelevoDeMentira::chao, MundoDaIndustria.vulcoes(SAL), (x, z) -> PESOS, false);
		int trechos = 0;
		for (Sitio s : SITIOS) {
			for (Povoados.Trecho t : rodovias.povoados().trechosPerto(s.x0() - 200, s.z0() - 200, s.x1() + 200, s.z1() + 200, 0)) {
				if (t.rua() || t.ferrovia()) {
					continue;
				}
				Povoados.Trecho igual = null;
				for (Povoados.Trecho u : limpo.povoados().trechosPerto(s.x0() - 200, s.z0() - 200, s.x1() + 200, s.z1() + 200, 0)) {
					if (u.semente() == t.semente()) {
						igual = u;
					}
				}
				assertNotNull(igual);
				org.junit.jupiter.api.Assertions.assertEquals(rodovias.plantaDaRodovia(t).predios().toString(), limpo.plantaDaRodovia(igual).predios().toString());
				trechos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os postos de %d rodovias perto dos distritos: iguais sem os distritos%n", trechos);
		assertTrue(trechos > 20);
	}

	// =============================================================================================== 4. o custo
	@Test
	void oCustoPorChunk() {
		Sitio s = SITIOS.get(0);
		mundo.planta(s.cidade());
		// a volta do distrito (perto dele) e o ermo longe de todos: 48 × 48 chunks em cada
		int[][] cantos = {{(s.x0() + s.x1()) / 2 - 384, (s.z0() + s.z1()) / 2 - 384}, {s.x0() + 6000, s.z0() + 6000}};
		long nPerto = 0;
		long nReservado = 0;
		long tPerto = 0;
		long tReservado = 0;
		long tChao = 0;
		int comDistrito = 0;
		for (int[] c : cantos) {
			for (int i = 0; i < 48; i++) {
				for (int j = 0; j < 48; j++) {
					int x0 = Math.floorDiv(c[0], 16) * 16 + 16 * i;
					int z0 = Math.floorDiv(c[1], 16) * 16 + 16 * j;
					long t0 = System.nanoTime();
					List<PlantaDaIndustria> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
					long t1 = System.nanoTime();
					// o que a ObrasDaIndustria pergunta a cada coluna (o chão e o alvo), sem o mundo
					int k = 0;
					for (PlantaDaIndustria p : perto) {
						for (int x = x0; x <= x0 + 15; x++) {
							for (int z = z0; z <= z0 + 15; z++) {
								if (p.chao(x, z) != PlantaDaIndustria.Chao.FORA) {
									k += p.alvo(x, z, 70);
								}
							}
						}
						k += p.colocadasEm(x0, z0, x0 + 15, z0 + 15).size();
					}
					long t2 = System.nanoTime();
					// a cratera (raio até 9, mais 4) com o meio no chunk
					boolean r = mundo.reservado(x0 - 5, z0 - 5, x0 + 21, z0 + 21);
					long t3 = System.nanoTime();
					comDistrito += perto.isEmpty() ? 0 : 1;
					tPerto += t1 - t0;
					tChao += t2 - t1;
					tReservado += t3 - t2;
					nPerto++;
					nReservado++;
					assertTrue(k >= 0 && (r || perto.isEmpty()), "o chunk com distrito e sem reserva");
				}
			}
		}
		double msPerto = tPerto / 1e6 / nPerto;
		double msChao = tChao / 1e6 / Math.max(1, comDistrito);
		double msReservado = tReservado / 1e6 / nReservado;
		System.out.printf(Locale.ROOT, "[medida] o custo: perto %.4f ms por chunk, o chão e as obras %.3f ms por chunk com distrito (%d), a reserva %.4f ms por"
				+ " pergunta%n", msPerto, msChao, comDistrito, msReservado);
		assertTrue(comDistrito > 50, "a amostra não pegou o distrito");
		assertTrue(msPerto < 0.5 && msReservado < 0.5 && msChao < 5, "caro demais");
	}
}
