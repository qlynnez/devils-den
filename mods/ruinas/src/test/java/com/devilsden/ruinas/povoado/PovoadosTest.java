package com.devilsden.ruinas.povoado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O mapa dos povoados confere com o pedido do dono (04/10/2026): ruínas frequentes e pequenas, vilas a
 * cada poucos quilômetros, metrópoles raras, tudo ligado por estradas, "sem sobrecarregar nem deixar
 * espaços vazios". Os números medidos ficam em docs/arquitetura/08-cidades-e-estradas.md.
 */
class PovoadosTest {
	private static final long SAL = 0x5EED_2026_1004L;
	/** A área medida: 64 × 64 km. */
	private static final int LADO = 65536;

	private static Povoados livre() {
		return new Povoados(SAL, (x, z) -> false);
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

	@Test
	void mesmoSalDaOMesmoMapa() {
		Povoados a = livre();
		Povoados b = livre();
		Povoados outro = new Povoados(SAL + 1, (x, z) -> false);
		int diferentes = 0;
		for (int c = 0; c < 50; c++) {
			assertEquals(a.noDaCelula(c, -c), b.noDaCelula(c, -c));
			assertEquals(a.ruinaDaCelula(c, 3), b.ruinaDaCelula(c, 3));
			if (!java.util.Objects.equals(a.noDaCelula(c, -c), outro.noDaCelula(c, -c))) {
				diferentes++;
			}
		}
		assertTrue(diferentes > 30, "outra semente, outro mapa: só " + diferentes + " de 50 mudaram");
	}

	@Test
	void vilasACadaPoucosQuilometrosEMetropolesRaras() {
		List<Povoado> nos = nos(livre());
		long vilas = nos.stream().filter(n -> n.tipo() == Tipo.VILA).count();
		long metropoles = nos.stream().filter(n -> n.tipo() == Tipo.METROPOLE).count();
		double km2 = (double) LADO * LADO / 1e6;
		// 64 × 64 km = 4.295 km²: uma vila a cada ~6 km² e uma metrópole a cada ~75 km²
		assertTrue(vilas > km2 / 9 && vilas < km2 / 4.5, "vilas: " + vilas);
		assertTrue(metropoles > km2 / 130 && metropoles < km2 / 45, "metrópoles: " + metropoles);
		// a vila mais perto de cada vila: nem amontoadas, nem perdidas
		double soma = 0;
		double menor = Double.MAX_VALUE;
		for (Povoado n : nos) {
			double perto = Double.MAX_VALUE;
			for (Povoado m : nos) {
				if (m != n) {
					perto = Math.min(perto, m.distancia(n.x(), n.z()));
				}
			}
			soma += perto;
			menor = Math.min(menor, perto);
		}
		double media = soma / nos.size();
		System.out.printf("[medida] 64x64 km: %d vilas, %d metrópoles; vizinha mais perto: média %.0f, menor %.0f blocos%n", vilas,
				metropoles, media, menor);
		assertTrue(media > 1200 && media < 2600, "distância média até a vizinha: " + media);
		assertTrue(menor > 400, "duas vilas coladas: " + menor);
	}

	@Test
	void asRuinasNaoCaemDentroDasVilas() {
		Povoados p = livre();
		int ruinas = 0;
		for (int cx = 0; cx < 40; cx++) {
			for (int cz = 0; cz < 40; cz++) {
				Povoado r = p.ruinaDaCelula(cx, cz);
				if (r == null) {
					continue;
				}
				ruinas++;
				assertEquals(Tipo.RUINA, r.tipo());
				for (Povoado no : p.nosPerto(r.x(), r.z(), 1)) {
					assertTrue(no.distancia(r.x(), r.z()) > no.raio() + r.raio(), "ruína dentro de " + no);
				}
			}
		}
		// 40 × 40 quadrados de 640 blocos: 45% com ruína, menos as que cairiam numa vila
		System.out.printf("[medida] ruínas em 40x40 quadrados de 640 blocos: %d%n", ruinas);
		assertTrue(ruinas > 1600 * 0.3 && ruinas < 1600 * 0.46, "ruínas: " + ruinas);
	}

	@Test
	void nadaNasceNoLugarProibido() {
		// uma faixa proibida de 3 km no meio do mapa
		Povoados p = new Povoados(SAL, (x, z) -> x >= 20000 && x < 23000);
		for (Povoado no : nos(p)) {
			assertFalse(no.x() >= 20000 && no.x() < 23000, "povoado no proibido: " + no);
		}
		for (Trecho t : p.trechosPerto(0, 0, LADO, LADO, 0)) {
			for (int i = 0; i < t.xs().length; i += 2) {
				assertFalse(t.xs()[i] >= 20000 && t.xs()[i] < 23000, "estrada cruza o proibido");
			}
		}
	}

	@Test
	void quaseTodaVilaTemEstrada() {
		Povoados p = livre();
		List<Povoado> nos = nos(p);
		int ligados = 0;
		for (Povoado no : nos) {
			if (!p.vizinhas(no).isEmpty()) {
				ligados++;
			}
		}
		System.out.printf("[medida] povoados com estrada: %d de %d%n", ligados, nos.size());
		assertTrue(ligados >= 0.97 * nos.size(), "só " + ligados + " de " + nos.size() + " têm estrada");
	}

	@Test
	void aRodoviaVaiDeUmCentroAoOutroSemDarVolta() {
		Povoados p = livre();
		int vistos = 0;
		for (Trecho t : p.trechosPerto(20000, 20000, 30000, 30000, 0)) {
			vistos++;
			assertEquals(t.a().x(), t.xs()[0], 1e-9);
			assertEquals(t.b().z(), t.zs()[t.zs().length - 1], 1e-9);
			double reta = t.a().distancia(t.b().x(), t.b().z());
			assertTrue(reta <= Povoados.LIGACAO_MAXIMA, "longa demais: " + reta);
			assertTrue(t.comprimento() >= reta && t.comprimento() < reta * 1.08, "volta demais: " + t.comprimento() / reta);
			double[] meio = Povoados.pontoNaEstacao(t, t.comprimento() / 2);
			Povoados.Posicao pos = Povoados.posicao(t, meio[0], meio[1]);
			assertEquals(t.comprimento() / 2, pos.estacao(), 0.5);
			assertEquals(0, pos.lado(), 1e-6);
		}
		assertTrue(vistos > 5, "poucas estradas na área: " + vistos);
	}

	@Test
	void oLadoDaEstradaTemSinalEDepoisDaPontaViraDistancia() {
		Povoados p = livre();
		Trecho t = p.trecho(new Povoado(Tipo.VILA, 0, 0, 100, 1), new Povoado(Tipo.VILA, 1000, 0, 100, 2));
		double[] meio = Povoados.pontoNaEstacao(t, 500);
		double[] dir = Povoados.direcaoNaEstacao(t, 500);
		// 3 blocos para o lado da normal (-dirZ, dirX): lado +3
		Povoados.Posicao pos = Povoados.posicao(t, meio[0] - 3 * dir[1], meio[1] + 3 * dir[0]);
		assertEquals(3, pos.lado(), 0.05);
		// 10 blocos antes do começo, na reta: a distância até a ponta, não zero
		Povoados.Posicao antes = Povoados.posicao(t, -10, 0);
		assertEquals(10, Math.abs(antes.lado()), 0.5);
	}

	@Test
	void nenhumLugarFicaLongeDeTudo() {
		// a distância de cada ponto (a cada 256 blocos) até o povoado mais perto, de qualquer tipo
		Povoados p = livre();
		List<Povoado> todos = new ArrayList<>(nos(p));
		for (int cx = 0; cx < LADO / Povoados.CELULA_RUINA; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_RUINA; cz++) {
				Povoado r = p.ruinaDaCelula(cx, cz);
				if (r != null) {
					todos.add(r);
				}
			}
		}
		double maior = 0;
		double soma = 0;
		int pontos = 0;
		for (int x = 4096; x < LADO - 4096; x += 256) {
			for (int z = 4096; z < LADO - 4096; z += 256) {
				double perto = Double.MAX_VALUE;
				for (Povoado q : todos) {
					if (Math.abs(q.x() - x) < 3000 && Math.abs(q.z() - z) < 3000) {
						perto = Math.min(perto, Math.max(0, q.distancia(x, z) - q.raio()));
					}
				}
				maior = Math.max(maior, perto);
				soma += perto;
				pontos++;
			}
		}
		double media = soma / pontos;
		System.out.printf("[medida] distância até o povoado mais perto (borda): média %.0f, maior %.0f blocos%n", media, maior);
		assertTrue(media < 500, "distância média até algo: " + media);
		assertTrue(maior < 1500, "o maior vazio: " + maior);
		assertNotEquals(0, maior);
	}
}
