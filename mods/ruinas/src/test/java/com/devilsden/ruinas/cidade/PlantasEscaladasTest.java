package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Greide;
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
		return mundo(doJogo, RelevoDeMentira::chao);
	}

	/** O mundo 11 num chão dado (o relevo de mentira, ou o morro do PlantaDaRuinaTest). */
	static Rodovias mundo(boolean doJogo, Greide.Chao chao) {
		Povoados p = doJogo ? Povoados.doJogo(Povoados.mistura(MUNDO ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(MUNDO, x, z))
				: HashDeAntes.povoados(MUNDO);
		return new Rodovias(p, chao, HashDeAntes.vulcoes(MUNDO), (x, z) -> HashDeAntes.PESOS);
	}

	/** Os dentes do MORRO do PlantaDaRuinaTest (o relevo do save do dono, calibrado nos prédios de ruína acima de 4). */
	private static final double[][] DENTES_DO_MORRO = {{48, 1.0}, {16, 0.8}};

	static int morro(int x, int z) {
		return RelevoDeMentira.serrilhado(x, z, 42, 0.3, DENTES_DO_MORRO);
	}

	/** O que se mede de um tipo de povoado num mundo. */
	static final class Conta {
		int cidades;
		long predios;
		double km2;
		long explosoes;
		long estabelecimentos;
		long bloqueios;
		long quarteiroes;
		long estacoes;
		long metroEstacoes;
		long metroAcessos;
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
					c.metroEstacoes += pl.metro() != null ? pl.metro().estacoes().size() : 0;
					c.metroAcessos += pl.metro() != null ? pl.metro().acessos().size() : 0;
					c.bloqueios += r.bloqueios(m).lista().size();
					c.quarteiroes += pl.quarteiroesInteiros();
					c.estacoes += estacoes(r, m, pl);
				}
			}
		}
		int vilas = 0;
		int divergencias = 0;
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
				// a planta do jogo É o planejado, ou o começo dele cortado pelos quarteirões livres (a reverificação da J2, 28/11/2026: a prova do
				// hospital e do shopping lê o planejado; aqui, o laço que põe os prédios)
				List<Predio.Tipo> emOrdem = PlantaDaVila.planejadoEmOrdem(vj, pj, PlantaDaVila.tentativa(vj, pj), PlantaDaVila.quantosEstabelecimentos(vj),
						PlantaDaVila.kitsDasVizinhas(vj, pj, 0));
				java.util.Set<Predio.Tipo> naPlanta = new java.util.HashSet<>();
				for (Predio pr : plj.predios()) {
					if (ESTABELECIMENTOS.contains(pr.tipo())) {
						naPlanta.add(pr.tipo());
					}
				}
				if (naPlanta.size() > emOrdem.size() || !naPlanta.equals(new java.util.HashSet<>(emOrdem.subList(0, naPlanta.size())))) {
					divergencias++;
				}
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
		// os quarteirões inteiros da metrópole pela área (a revisão da J2, 28/11/2026: com a ordem de antes saturada, cresciam ~8%) e as estações
		// dos compartilhados postas (o alvo pela área, limitado pelo espaço)
		double quarteiroes = (double) j[2].quarteiroes / a[2].quarteiroes;
		System.out.printf(Locale.ROOT, "[medida] J2, as metrópoles: os quarteirões inteiros por metrópole %.2f antes → %.2f no jogo (×%.3f); as estações dos "
				+ "compartilhados postas por metrópole %.2f → %.2f (×%.3f)%n", (double) a[2].quarteiroes / a[2].cidades, (double) j[2].quarteiroes / j[2].cidades,
				quarteiroes, (double) a[2].estacoes / a[2].cidades, (double) j[2].estacoes / j[2].cidades, (double) j[2].estacoes / Math.max(1, a[2].estacoes));
		assertTrue(quarteiroes >= 1.2 && quarteiroes <= 1.4, "os quarteirões inteiros não cresceram com a área: ×" + quarteiroes);
		// a reverificação da J2 (28/11/2026): as estações dos compartilhados numa faixa (o medido, ×1,268); a planta da vila igual ao planejado;
		// a catraca do total dos estabelecimentos grandes da vila (o medido, ×1,15 a ×1,19: não pode cair calado); o metrô, só impresso
		double estacoes = (double) j[2].estacoes / Math.max(1, a[2].estacoes);
		double grandes = (double) j[1].estabelecimentos / Math.max(1, a[1].estabelecimentos);
		System.out.printf(Locale.ROOT, "[medida] J2, a reverificação: as estações dos compartilhados ×%.3f; os estabelecimentos grandes da vila %d → %d (×%.3f); "
				+ "a planta diferente do planejado em %d de %d vilas; o metrô das metrópoles: as estações %d → %d, os acessos %d → %d%n", estacoes,
				a[1].estabelecimentos, j[1].estabelecimentos, grandes, divergencias, vilas, a[2].metroEstacoes, j[2].metroEstacoes, a[2].metroAcessos,
				j[2].metroAcessos);
		assertTrue(estacoes >= 1.15 && estacoes <= 1.4, "as estações dos compartilhados fora de ×1,15 a ×1,4: ×" + estacoes);
		assertEquals(0, divergencias, "a planta da vila diferente do planejado (ou do começo dele)");
		assertTrue(grandes >= 1.15, "o total dos estabelecimentos grandes da vila caiu: ×" + grandes);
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

	/** As estações dos compartilhados postas na metrópole (o Sinalizacao.estacoes de cada rua da planta). */
	static int estacoes(Rodovias r, Povoado m, PlantaDaMetropole pl) {
		com.devilsden.ruinas.estrada.Sinalizacao s = r.sinalizacao(m);
		Set<Long> vistas = new java.util.HashSet<>();
		int n = 0;
		for (Povoados.Trecho t : pl.ruas()) {
			if (vistas.add(t.semente())) {
				n += s.estacoes(t).size();
			}
		}
		return n;
	}

	/**
	 * OS LIMIARES DA VILA NO MAPA DO JOGO (a revisão da J2, 28/11/2026: as provas dirigidas). O shopping a partir de 120, o hospital de 100, o
	 * banco de 115, o 2º banco de 135 e a 2ª oficina de 120 leem o raio SORTEADO: nas vilas do mundo 11 (o mapa do jogo), nenhuma com o
	 * shopping ou o hospital abaixo do limiar no kit planejado, e nas plantas (com o comércio) das vilas das FAIXAS (o disco no limiar e o
	 * raio sorteado abaixo dele: de 90 a 99 o hospital, de 101 a 114 o banco, de 106 a 119 o shopping e a 2ª oficina, de 119 a 134 o 2º
	 * banco), nenhum shopping, hospital, banco, 2º banco nem 2ª oficina abaixo do limiar. A amostra tem vila em cada faixa.
	 */
	@Test
	void osLimiaresDaVilaPeloRaioSorteado() {
		Rodovias jogo = mundo(true);
		Povoados pj = jogo.povoados();
		int[] limiar = {100, ComercioDaCidade.RAIO_DO_BANCO, 120, ComercioDaCidade.RAIO_DO_SEGUNDO_BANCO};
		String[] faixas = {"o hospital (90 a 99)", "o banco (101 a 114)", "o shopping e a 2ª oficina (106 a 119)", "o 2º banco (119 a 134)"};
		assertEquals(120, ComercioDaCidade.RAIO_DA_SEGUNDA_OFICINA);
		int[] noKit = new int[4];
		int[] naPlanta = new int[4];
		int vilas = 0;
		int plantas = 0;
		int[] tem = new int[5];
		for (int cx = 0; cx < 48; cx++) {
			for (int cz = 0; cz < 48; cz++) {
				Povoado v = pj.noDaCelula(cx, cz);
				if (v == null || v.tipo() != Tipo.VILA) {
					continue;
				}
				vilas++;
				int s = v.raioSorteado();
				java.util.SortedSet<String> kit = PlantaDaVila.kitPlanejado(v, pj, PlantaDaVila.tentativa(v, pj));
				assertFalse(s < 120 && kit.contains("SHOPPING"), "o shopping no kit abaixo de 120: " + v);
				assertFalse(s < 100 && kit.contains("HOSPITAL"), "o hospital no kit abaixo de 100: " + v);
				boolean naFaixa = false;
				for (int f = 0; f < 4; f++) {
					if (s < limiar[f] && v.raio() >= limiar[f]) {
						noKit[f]++;
						naFaixa = true;
					}
				}
				if (!naFaixa || plantas >= 160) {
					continue;
				}
				plantas++;
				for (int f = 0; f < 4; f++) {
					naPlanta[f] += s < limiar[f] && v.raio() >= limiar[f] ? 1 : 0;
				}
				int bancos = 0;
				int oficinas = 0;
				for (Predio p : jogo.planta(v).predios()) {
					assertFalse(p.tipo() == Predio.Tipo.SHOPPING && s < 120, "o shopping na planta abaixo de 120: " + v);
					assertFalse(p.tipo() == Predio.Tipo.HOSPITAL && s < 100, "o hospital na planta abaixo de 100: " + v);
					tem[0] += p.tipo() == Predio.Tipo.SHOPPING ? 1 : 0;
					tem[1] += p.tipo() == Predio.Tipo.HOSPITAL ? 1 : 0;
					bancos += p.tipo() == Predio.Tipo.BANCO ? 1 : 0;
					oficinas += p.tipo() == Predio.Tipo.OFICINA ? 1 : 0;
				}
				assertFalse(bancos > 0 && s < ComercioDaCidade.RAIO_DO_BANCO, "o banco abaixo do limiar: " + v);
				assertFalse(bancos > 1 && s < ComercioDaCidade.RAIO_DO_SEGUNDO_BANCO, "o 2º banco abaixo do limiar: " + v);
				assertFalse(oficinas > 1 && s < ComercioDaCidade.RAIO_DA_SEGUNDA_OFICINA, "a 2ª oficina abaixo do limiar: " + v);
				tem[2] += bancos > 0 ? 1 : 0;
				tem[3] += bancos > 1 ? 1 : 0;
				tem[4] += oficinas > 1 ? 1 : 0;
			}
		}
		StringBuilder t = new StringBuilder();
		for (int f = 0; f < 4; f++) {
			t.append(String.format(Locale.ROOT, "; %s: %d vilas no kit, %d nas plantas", faixas[f], noKit[f], naPlanta[f]));
		}
		System.out.printf(Locale.ROOT, "[medida] J2, os limiares da vila pelo raio sorteado no mapa do jogo (mundo 11): %d vilas no kit planejado, %d plantas das "
				+ "faixas (o disco no limiar, o sorteado abaixo)%s; nas plantas, %d shoppings, %d hospitais, %d vilas com banco, %d com 2 bancos e %d com 2 "
				+ "oficinas, nenhum abaixo do limiar%n", vilas, plantas, t, tem[0], tem[1], tem[2], tem[3], tem[4]);
		for (int f = 0; f < 4; f++) {
			assertTrue(naPlanta[f] > 0, "a amostra sem vila na faixa d" + faixas[f]);
		}
	}

	/**
	 * O RISCO 4 DO ESCOPO G2, A VILA NO MORRO (a revisão da J2, 28/11/2026): a vila não aplaina o chão, e a regra B2 do declive vale só para a
	 * ruína; o anel novo (os prédios da vila do mapa do jogo com o meio entre o raio sorteado e o disco) põe casas no chão cru. A régua é a da
	 * B2 (o PlantaDaRuinaTest): o pior corte ou aterro nas colunas do lote, |o chão cru − o chão do prédio| (o da vila é o piso − 1: o piso
	 * fica um acima da rua; o da ruína é o próprio chão), acima de PlantaDaRuina.DECLIVE (4). Nas 40 vilas do teste de cima, no relevo de
	 * mentira e no MORRO (o relevo do mundo do dono, calibrado nas ruínas): a fração no mapa de antes, no miolo do mapa do jogo (até o raio
	 * sorteado) e no anel novo. Só mede: a decisão (a B2 nas vilas: "não agora; junto da G2", o escopo) é do integrador.
	 */
	@Test
	void aVilaNoMorro() {
		for (int w = 0; w < 2; w++) {
			Greide.Chao chao = w == 0 ? RelevoDeMentira::chao : PlantasEscaladasTest::morro;
			Rodovias antes = mundo(false, chao);
			Rodovias jogo = mundo(true, chao);
			long[] n = new long[6];
			int vilas = 0;
			for (int cx = 0; cx < 48 && vilas < 40; cx++) {
				for (int cz = 0; cz < 48 && vilas < 40; cz++) {
					Povoado va = antes.povoados().noDaCelula(cx, cz);
					Povoado vj = jogo.povoados().noDaCelula(cx, cz);
					if (va == null || va.tipo() != Tipo.VILA) {
						continue;
					}
					vilas++;
					for (Predio p : antes.planta(va).predios()) {
						if (p.tipo() != Predio.Tipo.PRACA) {
							n[0]++;
							n[1] += piorDeclive(chao, p) > PlantaDaRuina.DECLIVE ? 1 : 0;
						}
					}
					for (Predio p : jogo.planta(vj).predios()) {
						if (p.tipo() != Predio.Tipo.PRACA) {
							int k = vj.distancia((p.x0() + p.x1() + 1) / 2.0, (p.z0() + p.z1() + 1) / 2.0) > vj.raioSorteado() ? 4 : 2;
							n[k]++;
							n[k + 1] += piorDeclive(chao, p) > PlantaDaRuina.DECLIVE ? 1 : 0;
						}
					}
				}
			}
			System.out.printf(Locale.ROOT, "[medida] J2, a vila no %s (o risco 4: o corte ou o aterro acima de %d nas colunas do lote), %d vilas: antes %d de %d "
					+ "prédios (%.1f%%); no jogo, o miolo (até o raio sorteado) %d de %d (%.1f%%) e o ANEL NOVO %d de %d (%.1f%%)%n", w == 0 ? "relevo" : "morro",
					PlantaDaRuina.DECLIVE, vilas, n[1], n[0], 100.0 * n[1] / Math.max(1, n[0]), n[3], n[2], 100.0 * n[3] / Math.max(1, n[2]), n[5], n[4],
					100.0 * n[5] / Math.max(1, n[4]));
			assertTrue(n[4] > 0, "nenhum prédio no anel novo");
		}
	}

	/** O pior corte ou aterro do prédio da vila: |o chão cru − (o piso − 1)| nas colunas do lote. */
	static int piorDeclive(Greide.Chao chao, Predio p) {
		int pior = 0;
		for (int x = p.x0(); x <= p.x1(); x++) {
			for (int z = p.z0(); z <= p.z1(); z++) {
				pior = Math.max(pior, Math.abs(chao.em(x, z) - (p.piso() - 1)));
			}
		}
		return pior;
	}
}
