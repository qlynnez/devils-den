package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A REGRA DA J2 DA FACHADA (28/11/2026; FachadasDaJ2.naoRepetir), nas plantas das vilas e das metrópoles do MAPA DO JOGO dos mundos 11 e 22
 * (o mundo do medidor: as metrópoles do mundo inteiro e as vilas de uma janela de 24 x 24 km no meio): depois da regra, nenhum par de prédios do mesmo tipo (fora a casa e o
 * sobrado) à vista um do outro (FachadasDaJ2.ALCANCE) com a mesma fachada; só a semente muda (o mesmo tipo, o mesmo lote, os mesmos
 * andares, o mesmo estilo, a mesma frente e o mesmo estado), e a semente nova não repete nenhuma da planta. As contas antes e depois. E no
 * MAPA DE ANTES a regra não mexe em nada.
 */
class FachadasDaJ2Test {
	static final double[] PESOS = {25, 25, 25, 25};

	static Rodovias mundo(long sal, boolean doJogo) {
		Povoados p = doJogo ? Povoados.doJogo(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z))
				: new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
		com.devilsden.ruinas.povoado.Ferrovias.Vulcoes vulcoes = (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
		return new Rodovias(p, RelevoDeMentira::chao, vulcoes, (x, z) -> PESOS, false);
	}

	/** As metrópoles do mundo inteiro (98 x 98 km) e as vilas das células de vila de 20 a 31 (a janela de 24 x 24 km no meio do mundo). */
	static List<Povoado> cidades(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < 48; cx++) {
			for (int cz = 0; cz < 48; cz++) {
				Povoado no = r.povoados().noDaCelula(cx, cz);
				boolean janela = cx >= 20 && cx < 32 && cz >= 20 && cz < 32;
				if (no != null && (no.tipo() == Povoados.Tipo.METROPOLE || janela && no.tipo() == Povoados.Tipo.VILA)) {
					l.add(no);
				}
			}
		}
		return l;
	}

	static List<Predio> predios(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
	}

	/** Os pares do mesmo tipo (na regra) à vista um do outro com a mesma fachada (a conta à parte, sem o agrupamento da regra). */
	static int pares(List<Predio> l) {
		java.util.Map<Predio, Long> fachadas = new java.util.IdentityHashMap<>();
		int n = 0;
		for (int i = 0; i < l.size(); i++) {
			for (int j = i + 1; j < l.size(); j++) {
				Predio a = l.get(i);
				Predio b = l.get(j);
				if (a.tipo() == b.tipo() && FachadasDaJ2.entra(a.tipo()) && a.estilo() == b.estilo()
						&& FachadasDaJ2.larguraNoNorte(a) == FachadasDaJ2.larguraNoNorte(b) && FachadasDaJ2.entre(a, b) <= FachadasDaJ2.ALCANCE
						&& fachadas.computeIfAbsent(a, FachadasDaJ2::fachada).longValue() == fachadas.computeIfAbsent(b, FachadasDaJ2::fachada).longValue()) {
					n++;
				}
			}
		}
		return n;
	}

	@Test
	void noMapaDoJogoAFachadaNaoSeRepeteAVista() {
		int cidades = 0;
		int predios = 0;
		int antes = 0;
		int depois = 0;
		int sorteados = 0;
		int semSaida = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = mundo(sal, true);
			for (Povoado c : cidades(r)) {
				List<Predio> l = new ArrayList<>(predios(r, c));
				List<Predio> deAntes = List.copyOf(l);
				int a = pares(l);
				FachadasDaJ2.Conta conta = FachadasDaJ2.naoRepetir(l, c);
				int d = pares(l);
				cidades++;
				predios += l.size();
				antes += a;
				depois += d;
				sorteados += conta.sorteados();
				semSaida += conta.semSaida();
				assertEquals(deAntes.size(), l.size());
				Set<Long> sementes = new HashSet<>();
				for (int i = 0; i < l.size(); i++) {
					Predio p = deAntes.get(i);
					Predio q = l.get(i);
					assertTrue(sementes.add(q.semente()), "a semente repetida na planta");
					if (p.semente() != q.semente()) {
						assertEquals(FachadasDaJ2.comSemente(p, q.semente()), q, "o novo sorteio mexeu em outra coisa além da semente");
					} else {
						assertSame(p, q);
					}
				}
				assertTrue(d <= conta.semSaida(), "a fachada repetida à vista depois da regra: " + c);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra da J2 da fachada no mapa do jogo (os mundos 11 e 22: as metrópoles e as vilas da janela): %d cidades, %d prédios;"
				+ " os pares com a mesma fachada à vista (a até %d) antes %d, depois %d; %d prédios sortearam de novo, %d sem saída%n", cidades, predios,
				FachadasDaJ2.ALCANCE, antes, depois, sorteados, semSaida);
		assertTrue(antes > 0, "nenhum par antes da regra: a janela não mede nada");
		assertEquals(0, depois, "a fachada repetida à vista depois da regra");
	}

	@Test
	void noMapaDeAntesNadaMuda() {
		Rodovias r = mundo(11, false);
		int n = 0;
		for (Povoado c : cidades(r)) {
			if (n++ >= 40) {
				break;
			}
			List<Predio> l = new ArrayList<>(predios(r, c));
			List<Predio> deAntes = List.copyOf(l);
			assertSame(FachadasDaJ2.Conta.NADA, FachadasDaJ2.naoRepetir(l, c));
			assertEquals(deAntes, l);
		}
	}
}
