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
 * A REGRA DA J2 DA FACHADA (28/11/2026; FachadasDaJ2.naoRepetir, chamada no fim do PlantaDaVila.de e do PlantaDaMetropole.de), nas plantas
 * das vilas e das metrópoles do MAPA DO JOGO dos mundos 11 e 22 (as metrópoles do mundo inteiro e as vilas de uma janela de 24 x 24 km no
 * meio): o ANTES são as plantas sem a regra (a chave de teste FachadasDaJ2.semARegra, num Rodovias só dele) e o DEPOIS as plantas do
 * Rodovias com o gancho. A planta com o gancho é a de antes com a regra à parte (na metrópole sorteada para a queda de avião, a regra roda
 * antes do plano dela: a revisão de 28/11/2026, e ali só os pares que sobram contam: nenhum); com o
 * gancho, nenhum par de prédios do mesmo tipo (fora a casa e o sobrado) à vista um do outro (FachadasDaJ2.ALCANCE) com a mesma fachada; só
 * a semente muda (o mesmo tipo, o mesmo lote, os mesmos andares, o mesmo estilo, a mesma frente e o mesmo estado), e a semente nova não
 * repete nenhuma da planta. As contas antes e depois. E no MAPA DE ANTES a regra não mexe em nada.
 */
class FachadasDaJ2Test {
	static final double[] PESOS = {25, 25, 25, 25};

	static Rodovias mundo(long sal, boolean doJogo) {
		return mundo(sal, doJogo, false);
	}

	/** O mundo do sal; 'todas': a queda de avião em toda metrópole (a chave do mundo da variedade). */
	static Rodovias mundo(long sal, boolean doJogo, boolean todas) {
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
		return new Rodovias(p, RelevoDeMentira::chao, vulcoes, (x, z) -> PESOS, todas);
	}

	/**
	 * A REGRA NA METRÓPOLE COM A QUEDA (a reverificação da J2, 28/11/2026: a prova de cima passava também com o código de antes do conserto,
	 * porque nenhuma sorteada para a queda tinha par). No mundo 11 do jogo com a queda em TODA metrópole, a metrópole do par de galpões (a
	 * célula de metrópole 13, 3: o par a ~73 blocos da cheia de 27/11) tem o par sem a regra e nenhum com ela. Com o código de antes (a regra
	 * fora das metrópoles com a queda), o par ficava, e esta prova reprova.
	 */
	@Test
	void naMetropoleComAQuedaARegraRoda() {
		Rodovias semRegra = mundo(11, true, true);
		Rodovias comRegra = mundo(11, true, true);
		Povoado m = comRegra.povoados().metropoleDaCelula(13, 3);
		org.junit.jupiter.api.Assertions.assertNotNull(m, "a metrópole do par de galpões");
		int antes = pares(FachadasDaJ2.semARegra(() -> List.copyOf(predios(semRegra, m))));
		int depois = pares(predios(comRegra, m));
		System.out.printf(Locale.ROOT, "[medida] a regra da fachada na metrópole (%d, %d) com a queda: %d pares sem a regra, %d com ela%n", m.x(), m.z(),
				antes, depois);
		assertTrue(antes > 0, "a metrópole com a queda não tem o par sem a regra: a prova não mede nada");
		assertEquals(0, depois, "a fachada repetida à vista na metrópole com a queda");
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
		long t0 = System.nanoTime();
		int cidades = 0;
		int predios = 0;
		int antes = 0;
		int depois = 0;
		int naQueda = 0;
		int sorteados = 0;
		int semSaida = 0;
		int comQueda = 0;
		int comLugar = 0;
		int naQuedaAntes = 0;
		for (long sal : new long[] {11, 22}) {
			// o ANTES: as plantas sem a regra (a chave de teste FachadasDaJ2.semARegra), num Rodovias só dele (ele guarda as plantas); o DEPOIS:
			// as plantas de outro Rodovias, com o gancho (a regra no fim do PlantaDaVila.de e do PlantaDaMetropole.de)
			Rodovias semRegra = mundo(sal, true);
			Rodovias comRegra = mundo(sal, true);
			for (Povoado c : cidades(comRegra)) {
				List<Predio> deAntes = FachadasDaJ2.semARegra(() -> List.copyOf(predios(semRegra, c)));
				List<Predio> l = predios(comRegra, c);
				int a = pares(deAntes);
				int d = pares(l);
				cidades++;
				predios += l.size();
				antes += a;
				// a metrópole SORTEADA para a queda de avião (com o lugar ou sem): a regra roda antes do plano dela, que lê as sementes (a revisão
				// de 28/11/2026), e só os prédios que o comércio trocou depois passam por ela de novo; a planta não é mais a de antes com a regra à
				// parte (o plano e o lugar podem mudar), e a conta é a dos pares que sobram
				if (c.tipo() == Povoados.Tipo.METROPOLE && comRegra.plantaDaMetropole(c).quedaSorteada() != null) {
					comQueda++;
					comLugar += comRegra.plantaDaMetropole(c).queda() != null ? 1 : 0;
					naQuedaAntes += a;
					naQueda += d;
					continue;
				}
				// nas outras, o gancho é a regra no fim da planta: a planta de antes com a regra à parte é a planta com o gancho
				List<Predio> esperada = new ArrayList<>(deAntes);
				FachadasDaJ2.Conta conta = FachadasDaJ2.naoRepetir(esperada, c);
				assertEquals(esperada, l, () -> "a planta com o gancho não é a de antes com a regra: " + c);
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
						assertEquals(p, q);
					}
				}
				assertTrue(d <= conta.semSaida(), "a fachada repetida à vista com o gancho: " + c);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a regra da J2 da fachada no mapa do jogo (os mundos 11 e 22: as metrópoles e as vilas da janela): %d cidades"
				+ " (%d sorteadas para a queda de avião, %d com o lugar: a regra antes do plano), %d prédios; os pares com a mesma fachada à vista (a até %d) sem"
				+ " a regra %d, com o gancho %d; nas sorteadas para a queda, %d sem a regra e %d com ela; %d prédios sortearam de novo, %d sem saída; %.1f s%n",
				cidades, comQueda, comLugar, predios, FachadasDaJ2.ALCANCE, antes, depois, naQuedaAntes, naQueda, sorteados, semSaida,
				(System.nanoTime() - t0) / 1e9);
		assertTrue(antes > 0, "nenhum par sem a regra: a janela não mede nada");
		assertTrue(sorteados > 0, "o gancho não sorteou nenhum prédio de novo");
		assertEquals(semSaida, depois, "a fachada repetida à vista com o gancho");
		assertTrue(comLugar > 0, "nenhuma metrópole com a queda de avião na amostra");
		assertEquals(0, naQueda, "a fachada repetida à vista numa metrópole com a queda de avião");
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
