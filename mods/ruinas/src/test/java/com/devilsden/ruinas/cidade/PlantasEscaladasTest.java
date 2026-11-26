package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * AS PLANTAS NO DISCO MAIOR (a J2, 26/11/2026): o mundo 11 do HashDeAntes no chão de relevo, com tudo (o comércio, a parte 3, o M4A3),
 * no mapa de antes e no do jogo (o Povoados.doJogo), as mesmas cidades. Mede, por tipo de povoado: os prédios por km² do disco (a grade
 * enche o disco maior e a densidade fica a de antes), as explosões (pela área: ~1,3 vez), os estabelecimentos grandes da vila, os bloqueios
 * da metrópole, o metrô (as linhas cabem mais, nunca menos), nenhum prédio além da borda de antes e o tempo da planta da metrópole (a conta
 * da 1ª visita; a medida no jogo é a da rodada). Nenhuma checagem é de tempo: o tempo só é impresso.
 */
class PlantasEscaladasTest {
	static final long MUNDO = HashDeAntes.MUNDO;
	static final Set<Predio.Tipo> ESTABELECIMENTOS = EnumSet.of(Predio.Tipo.IGREJA, Predio.Tipo.MERCADO, Predio.Tipo.ESCOLA, Predio.Tipo.DELEGACIA,
			Predio.Tipo.HOSPITAL, Predio.Tipo.SHOPPING, Predio.Tipo.BOMBEIROS, Predio.Tipo.GALPAO);

	static Rodovias mundo(boolean doJogo) {
		Povoados p = doJogo ? Povoados.doJogo(Povoados.mistura(MUNDO ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(MUNDO, x, z))
				: HashDeAntes.povoados(MUNDO);
		return new Rodovias(p, RelevoDeMentira::chao, HashDeAntes.vulcoes(MUNDO), (x, z) -> HashDeAntes.PESOS);
	}

	/** O que se mede de um tipo de povoado num mundo. */
	static final class Conta {
		int cidades;
		long predios;
		double km2;
		long explosoes;
		long estabelecimentos;
		long bloqueios;
		int comMetro;
		double alemDaBorda = Double.NEGATIVE_INFINITY;
		long nanos;
		long maiorNanos;

		void somar(Povoado c, Planta pl, long ns) {
			this.cidades++;
			this.predios += pl.predios().size();
			this.km2 += Math.PI * c.raio() * c.raio() / 1e6;
			this.explosoes += pl.explosoes().size();
			for (Predio p : pl.predios()) {
				this.estabelecimentos += ESTABELECIMENTOS.contains(p.tipo()) ? 1 : 0;
				for (int[] canto : new int[][] {{p.x0(), p.z0()}, {p.x1() + 1, p.z0()}, {p.x0(), p.z1() + 1}, {p.x1() + 1, p.z1() + 1}}) {
					this.alemDaBorda = Math.max(this.alemDaBorda, c.distancia(canto[0], canto[1]) - c.raio());
				}
			}
			this.nanos += ns;
			this.maiorNanos = Math.max(this.maiorNanos, ns);
		}

		String texto() {
			return String.format(Locale.ROOT, "%d cidades, %.1f prédios por km² (%d), %.2f explosões por cidade, %.2f estabelecimentos grandes, "
					+ "%.2f bloqueios, %d com metrô, o canto mais além da borda %.1f; a planta em %.0f ms (a maior %.0f ms)", this.cidades,
					this.predios / this.km2, this.predios, (double) this.explosoes / this.cidades, (double) this.estabelecimentos / this.cidades,
					(double) this.bloqueios / this.cidades, this.comMetro, this.alemDaBorda, this.nanos / 1e6 / this.cidades, this.maiorNanos / 1e6);
		}
	}

	@Test
	void asPlantasNoDiscoMaior() {
		Rodovias antes = mundo(false);
		Rodovias jogo = mundo(true);
		Povoados pa = antes.povoados();
		Povoados pj = jogo.povoados();
		Conta[] a = {new Conta(), new Conta(), new Conta()};
		Conta[] j = {new Conta(), new Conta(), new Conta()};
		// as metrópoles: as 12 primeiras na ordem das células (o metrô e o aeroporto entre elas); a planta de antes primeiro, a do jogo depois
		int metropoles = 0;
		for (int cx = 0; cx < 16 && metropoles < 12; cx++) {
			for (int cz = 0; cz < 16 && metropoles < 12; cz++) {
				Povoado ma = pa.metropoleDaCelula(cx, cz);
				Povoado mj = pj.metropoleDaCelula(cx, cz);
				if (ma == null) {
					continue;
				}
				metropoles++;
				assertEquals(ma.semente(), mj.semente());
				for (int w = 0; w < 2; w++) {
					Rodovias r = w == 0 ? antes : jogo;
					Povoado m = w == 0 ? ma : mj;
					Conta c = (w == 0 ? a : j)[2];
					long t0 = System.nanoTime();
					PlantaDaMetropole pl = r.plantaDaMetropole(m);
					long ns = System.nanoTime() - t0;
					c.somar(m, pl, ns);
					c.comMetro += pl.metro() != null ? 1 : 0;
					c.bloqueios += r.bloqueios(m).lista().size();
				}
			}
		}
		int vilas = 0;
		for (int cx = 0; cx < 48 && vilas < 40; cx++) {
			for (int cz = 0; cz < 48 && vilas < 40; cz++) {
				Povoado va = pa.noDaCelula(cx, cz);
				Povoado vj = pj.noDaCelula(cx, cz);
				if (va == null || va.tipo() != Tipo.VILA) {
					continue;
				}
				vilas++;
				long t0 = System.nanoTime();
				PlantaDaVila pla = antes.planta(va);
				a[1].somar(va, pla, System.nanoTime() - t0);
				t0 = System.nanoTime();
				PlantaDaVila plj = jogo.planta(vj);
				j[1].somar(vj, plj, System.nanoTime() - t0);
				// o planejado (a vocação das vizinhas) e o feito leem o mesmo número de estabelecimentos
				assertTrue(PlantaDaVila.kitPlanejado(vj, pj, PlantaDaVila.tentativa(vj, pj)).size() <= PlantaDaVila.quantosEstabelecimentos(vj));
			}
		}
		int ruinas = 0;
		for (int cx = 0; cx < 120 && ruinas < 200; cx++) {
			for (int cz = 0; cz < 120 && ruinas < 200; cz++) {
				Povoado ra = pa.ruinaDaCelula(cx, cz);
				Povoado rj = pj.ruinaDaCelula(cx, cz);
				if (ra == null || rj == null) {
					continue;
				}
				ruinas++;
				long t0 = System.nanoTime();
				PlantaDaRuina pla = antes.plantaDaRuina(ra);
				a[0].somar(ra, pla, System.nanoTime() - t0);
				t0 = System.nanoTime();
				PlantaDaRuina plj = jogo.plantaDaRuina(rj);
				j[0].somar(rj, plj, System.nanoTime() - t0);
			}
		}
		String[] nomes = {"as ruínas", "as vilas", "as metrópoles"};
		for (int k = 0; k < 3; k++) {
			System.out.printf(Locale.ROOT, "[medida] J2, %s antes: %s%n", nomes[k], a[k].texto());
			System.out.printf(Locale.ROOT, "[medida] J2, %s no jogo: %s%n", nomes[k], j[k].texto());
		}
		// a densidade dos prédios fica a de antes (a grade enche o disco maior); as explosões crescem com a área
		for (int k = 1; k < 3; k++) {
			double densidade = (j[k].predios / j[k].km2) / (a[k].predios / a[k].km2);
			assertTrue(densidade > 0.85 && densidade < 1.2, nomes[k] + ": a densidade dos prédios mudou " + densidade);
			double explosoes = (double) j[k].explosoes / a[k].explosoes;
			assertTrue(explosoes > 1.15 && explosoes < 1.45, nomes[k] + ": as explosões não cresceram com a área: " + explosoes);
			assertTrue(j[k].alemDaBorda <= Math.max(a[k].alemDaBorda, 0) + 2, nomes[k] + ": um prédio além da borda do disco: " + j[k].alemDaBorda);
		}
		// a ruína: os prédios e as explosões pela área
		double daRuina = (double) j[0].predios / a[0].predios;
		assertTrue(daRuina > 1.1 && daRuina < 1.45, "os prédios da ruína não cresceram com a área: " + daRuina);
		// os estabelecimentos da vila e os bloqueios da metrópole: mais, nunca menos
		assertTrue(j[1].estabelecimentos >= a[1].estabelecimentos, "a vila maior perdeu estabelecimentos");
		assertTrue(j[2].bloqueios >= a[2].bloqueios, "a metrópole maior perdeu bloqueios");
		// o metrô: o porte é o de antes; no disco maior, as linhas cabem mais, nunca menos
		assertTrue(j[2].comMetro >= a[2].comMetro, "o metrô sumiu de uma metrópole maior");
	}
}
