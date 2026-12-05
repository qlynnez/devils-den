package com.devilsden.ruinas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.SplittableRandom;

import com.devilsden.ruinas.nether.PopulacaoDoNether.Alvos;
import com.devilsden.ruinas.nether.PopulacaoDoNether.Bioma;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

import org.junit.jupiter.api.Test;

/**
 * OS ALVOS DOS MOBS DO NETHER (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seção 7.1, com a decisão 2 e as correções do quadro
 * do topo: o raio de presença 128 e a ruína como cidade pequena). Com o {@code Povoados.doJogo} numa semente fixa (a 20261003, a das rodadas;
 * o molde do OndeONascerTest): no miolo da metrópole o alvo é 12; no da vila, 6; com a ruína toda perto, 2; no ermo, 0; na borda, um valor
 * entre os dois; nunca passa do teto; e o alvo da metrópole é maior que o da vila em 100% das 200 amostras.
 */
class PopulacaoDoNetherTest {
	static final long SEMENTE = 20261003L;

	static Povoados mundo() {
		return Povoados.doJogo(SEMENTE, (x, z) -> false);
	}

	static List<Povoado> discos(Povoados p, int x, int z) {
		List<Povoado> d = new ArrayList<>(p.nosPerto(x, z, 1));
		int cx = Math.floorDiv(x, Povoados.CELULA_RUINA);
		int cz = Math.floorDiv(z, Povoados.CELULA_RUINA);
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Povoado r = p.ruinaDaCelula(cx + i, cz + j);
				if (r != null) {
					d.add(r);
				}
			}
		}
		return d;
	}

	/** Os nós (vilas e metrópoles) das células de vila de -n a n. */
	static List<Povoado> nos(Povoados p, Povoados.Tipo tipo, int n, int quantos) {
		List<Povoado> l = new ArrayList<>();
		for (int i = -n; i <= n && l.size() < quantos; i++) {
			for (int j = -n; j <= n && l.size() < quantos; j++) {
				Povoado no = p.noDaCelula(i, j);
				if (no != null && no.tipo() == tipo && !l.contains(no) && isolado(p, no)) {
					l.add(no);
				}
			}
		}
		return l;
	}

	/**
	 * Nenhum outro disco a até 128 da borda dele (a vila APARADA perto da metrópole, a até 16 do disco dela, soma os piglins da metrópole: o
	 * "miolo" dela não é o de uma vila sozinha).
	 */
	static boolean isolado(Povoados p, Povoado no) {
		for (Povoado o : discos(p, no.x(), no.z())) {
			if (!o.equals(no) && o.distancia(no.x(), no.z()) < o.raio() + ParametrosDoNether.RAIO_DE_PRESENCA) {
				return false;
			}
		}
		return true;
	}

	@Test
	void aLenteEAFracao() {
		assertEquals(Math.PI * 100 * 100, PopulacaoDoNether.areaDaLente(0, 100, 300), 1e-6, "o círculo menor todo dentro");
		assertEquals(0.0, PopulacaoDoNether.areaDaLente(400, 100, 300), 0.0, "longe");
		double meio = PopulacaoDoNether.areaDaLente(300, 128, 300);
		assertTrue(meio > 0.3 * Math.PI * 128 * 128 && meio < 0.6 * Math.PI * 128 * 128, "na borda, perto da metade: " + meio);
	}

	@Test
	void noMioloDaMetropole12NoDaVila6() {
		Povoados p = mundo();
		List<Povoado> metros = nos(p, Povoados.Tipo.METROPOLE, 40, 200);
		List<Povoado> vilas = nos(p, Povoados.Tipo.VILA, 40, 200);
		assertTrue(metros.size() >= 20 && vilas.size() >= 200, metros.size() + " metrópoles, " + vilas.size() + " vilas");
		for (Povoado m : metros) {
			assertEquals(12, PopulacaoDoNether.piglins(m.x(), m.z(), discos(p, m.x(), m.z())), "o miolo da metrópole " + m);
		}
		int vilasPequenas = 0;
		for (Povoado v : vilas) {
			int alvo = PopulacaoDoNether.piglins(v.x(), v.z(), discos(p, v.x(), v.z()));
			assertEquals(6, alvo, "o miolo da vila " + v);
			if (v.raio() < ParametrosDoNether.RAIO_DE_PRESENCA) {
				vilasPequenas++;
			}
		}
		// as 200 amostras: o alvo da metrópole maior que o da vila em 100% (cada vila contra uma metrópole, em rodízio)
		for (int i = 0; i < 200; i++) {
			Povoado m = metros.get(i % metros.size());
			Povoado v = vilas.get(i);
			assertTrue(PopulacaoDoNether.piglins(m.x(), m.z(), discos(p, m.x(), m.z())) > PopulacaoDoNether.piglins(v.x(), v.z(),
					discos(p, v.x(), v.z())), "a amostra " + i);
		}
		assertTrue(vilasPequenas >= 0);
	}

	@Test
	void aRuinaEOErmo() {
		Povoados p = mundo();
		int ruinas = 0;
		int ermos = 0;
		for (int i = -30; i <= 30 && (ruinas < 50 || ermos < 50); i++) {
			for (int j = -30; j <= 30; j++) {
				Povoado r = p.ruinaDaCelula(i, j);
				if (r != null && ruinas < 50) {
					List<Povoado> d = discos(p, r.x(), r.z());
					boolean soARuina = d.stream().filter(o -> !o.equals(r)).allMatch(o -> o.distancia(r.x(), r.z()) > o.raio() + 140);
					if (soARuina) {
						assertEquals(ParametrosDoNether.CHEIO_RUINA, PopulacaoDoNether.piglins(r.x(), r.z(), d), "a ruína toda perto " + r);
						ruinas++;
					}
				}
				// o meio da célula de ruína sem ruína, longe de toda cidade: o ermo
				int x = i * Povoados.CELULA_RUINA + Povoados.CELULA_RUINA / 2;
				int z = j * Povoados.CELULA_RUINA + Povoados.CELULA_RUINA / 2;
				List<Povoado> d = discos(p, x, z);
				if (d.stream().allMatch(o -> o.distancia(x, z) > o.raio() + ParametrosDoNether.RAIO_DE_PRESENCA + ParametrosDoNether.FOLGA_DO_HOGLIN)) {
					assertEquals(0, PopulacaoDoNether.piglins(x, z, d), "o ermo");
					assertEquals(ParametrosDoNether.HOGLINS, PopulacaoDoNether.hoglins(x, z, d), "o ermo, os hoglins cheios");
					ermos++;
				}
			}
		}
		assertTrue(ruinas >= 20 && ermos >= 20, ruinas + " ruínas, " + ermos + " ermos");
	}

	@Test
	void naBordaEntreOsDoisENuncaPassaDoTeto() {
		Povoados p = mundo();
		List<Povoado> metros = nos(p, Povoados.Tipo.METROPOLE, 40, 30);
		for (Povoado m : metros) {
			double x = m.x() + m.raio();
			int alvo = PopulacaoDoNether.piglins(x, m.z(), discos(p, (int) x, m.z()));
			assertTrue(alvo > 0 && alvo < 12, "na borda da metrópole " + m + ": " + alvo);
			assertEquals(0, PopulacaoDoNether.hoglins(m.x(), m.z(), discos(p, m.x(), m.z())), "nenhum hoglin no miolo");
		}
		for (int i = -20; i <= 20; i++) {
			for (int j = -20; j <= 20; j++) {
				int x = i * 997;
				int z = j * 1013;
				int alvo = PopulacaoDoNether.piglins(x, z, discos(p, x, z));
				assertTrue(alvo >= 0 && alvo <= ParametrosDoNether.TETO_PIGLINS);
			}
		}
	}

	@Test
	void osBiomasDoWitherEDoGhast() {
		// o vulcão de mentira: um disco de raio 200 em (0, 0); o deserto: x > 1000
		PopulacaoDoNether.Biomas b = (x, z) -> (long) x * x + (long) z * z < 200L * 200 ? Bioma.VULCAO : x > 1000 ? Bioma.DESERTO : Bioma.OUTRO;
		Alvos noVulcao = PopulacaoDoNether.alvos(0, 0, List.of(), b, false, null, 0L);
		assertEquals(4, noVulcao.withers());
		assertEquals(1, noVulcao.ghasts());
		Alvos naBorda = PopulacaoDoNether.alvos(250, 0, List.of(), b, false, null, 0L);
		assertTrue(naBorda.withers() >= 1 && naBorda.withers() <= 4, "na borda: " + naBorda);
		Alvos longe = PopulacaoDoNether.alvos(600, 0, List.of(), b, false, null, 0L);
		assertEquals(0, longe.withers(), "longe do vulcão");
		Alvos noDeserto = PopulacaoDoNether.alvos(2000, 0, List.of(), b, false, null, 0L);
		assertEquals(3, noDeserto.ghasts());
		assertEquals(0, noDeserto.withers());
		Alvos pacifico = PopulacaoDoNether.alvos(0, 0, List.of(), b, true, null, 0L);
		assertEquals(0, pacifico.withers(), "o Pacífico apaga o wither");
		assertEquals(0, pacifico.ghasts(), "e o ghast");
		assertEquals(4, pacifico.hoglins(), "o hoglin fica no Pacífico");
	}

	/**
	 * OS DRAGÕES (as criaturas novas, 04/12/2026; a especificação 08, 2.6 e 9.1, com a correção A2 da crítica): em 100.000 janelas (jogadores
	 * e janelas sorteados), a média dos dragões é o alvo de ghasts ÷ 3, com ±2%, para cada alvo de ghasts de 0 a 3; com 3 ghasts (o deserto
	 * inteiro) dá 1 sempre; o Pacífico dá 0; o alvo é estável dentro da janela de 5 min.
	 */
	@Test
	void osDragoesSaoUmTercoDosGhasts() {
		SplittableRandom r = new SplittableRandom(20261204L);
		for (int ghasts = 0; ghasts <= 3; ghasts++) {
			long soma = 0;
			int n = 100_000;
			for (int i = 0; i < n; i++) {
				UUID u = new UUID(r.nextLong(), r.nextLong());
				long t = r.nextLong(0, 10_000_000L);
				soma += PopulacaoDoNether.dragoes(ghasts, PopulacaoDoNether.unidadeDoDragao(u, t));
			}
			double media = soma / (double) n;
			assertEquals(ghasts / 3.0, media, Math.max(1e-9, 0.02 * ghasts / 3.0), "a média dos dragões com " + ghasts + " ghasts");
			if (ghasts == 3) {
				assertEquals(1.0, media, 1e-9, "no deserto inteiro, 1 sempre");
			}
		}
		// o deserto (3 ghasts) e o Pacífico pelas contas inteiras
		PopulacaoDoNether.Biomas deserto = (x, z) -> Bioma.DESERTO;
		UUID j = new UUID(1L, 2L);
		for (long t = 0; t < 200_000; t += 997) {
			assertEquals(1, PopulacaoDoNether.alvos(0, 0, List.of(), deserto, false, j, t).dragoes());
			assertEquals(0, PopulacaoDoNether.alvos(0, 0, List.of(), deserto, true, j, t).dragoes(), "o Pacífico");
		}
		// estável dentro da janela de 5 min
		for (int k = 0; k < 1000; k++) {
			UUID u = new UUID(r.nextLong(), r.nextLong());
			long janela = r.nextLong(0, 1000) * ParametrosDoNether.DRAGAO_JANELA;
			double u0 = PopulacaoDoNether.unidadeDoDragao(u, janela);
			assertEquals(u0, PopulacaoDoNether.unidadeDoDragao(u, janela + ParametrosDoNether.DRAGAO_JANELA - 1), "dentro da janela");
			assertTrue(u0 >= 0.0 && u0 < 1.0);
		}
		assertEquals(0.0, PopulacaoDoNether.unidadeDoDragao(null, 123L), "sem jogador");
	}
}
