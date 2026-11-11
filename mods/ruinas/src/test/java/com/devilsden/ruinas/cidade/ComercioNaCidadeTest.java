package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * ONDE FICAM O BANCO, A OFICINA E A FEIRA (a ressalva 5 do dono, 16/10/2026; ComercioDaCidade). As frequências (proposta do agente) em
 * centenas de vilas e de metrópoles sintéticas, e O LIMITE DA MUDANÇA: a planta com o comércio é a de antes (a mesma conta com ele
 * desligado) com os lotes trocados (o mesmo retângulo, a mesma semente, o mesmo piso, a mesma frente, o mesmo estado; só o tipo, os andares
 * e o estilo novos) e, na vila da feira, menos os lotes do quarteirão dela, mais a FEIRA. As ruas, as explosões e o plano da queda de
 * avião, iguais (o presídio fica fora das cidades desde 16/10/2026: a planta não o tem). E no mundo do jogo (o mundo 11 dos hashes de antes): as 5 cidades do hash com e sem o comércio, pela mesma prova.
 */
class ComercioNaCidadeTest {
	private static final Povoados POVOADOS = new Povoados(77, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};
	private static final QuedaNaMetropole.Regras SEM_QUEDA = new QuedaNaMetropole.Regras(false, 0, QuedaNaMetropole.Regras.PADRAO.tentativas(),
			true, Set.of(), null, false);
	private static final Set<Tipo> TROCAVEIS = Set.of(Tipo.CASA, Tipo.SOBRADO, Tipo.ESQUELETO, Tipo.MURO, Tipo.LOJA, Tipo.FARMACIA,
			Tipo.CONVENIENCIA, Tipo.EDIFICIO, Tipo.GALPAO);

	private static Greide terreno() {
		return new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
	}

	private static Povoado vila(int i) {
		return new Povoado(Povoados.Tipo.VILA, 1000 + (i % 17) * 4096, 2000 + (i / 17) * 4096, 90 + (i * 13) % 61, 9100L + i * 71L);
	}

	/**
	 * A prova do limite numa planta: 'com' é 'sem' com os lotes trocados por banco ou oficina e, se houver a feira, menos os lotes do
	 * quarteirão dela e mais ela. Devolve {bancos, oficinas, feiras}.
	 */
	static int[] limite(List<Predio> sem, List<Predio> com, String quem) {
		Predio feira = null;
		for (Predio p : com) {
			if (p.tipo() == Tipo.FEIRA) {
				assertTrue(feira == null, quem + ": duas feiras");
				feira = p;
			}
		}
		List<Predio> esperado = new ArrayList<>(sem);
		if (feira != null) {
			Predio f = feira;
			esperado.removeIf(p -> p.tipo() != Tipo.PRACA && p.encosta(f.x0(), f.z0(), f.x1(), f.z1(), 0));
			assertTrue(esperado.size() < sem.size(), quem + ": o quarteirão da feira estava vazio");
		}
		assertEquals(esperado.size() + (feira != null ? 1 : 0), com.size(), quem + ": a lista mudou de tamanho");
		int bancos = 0;
		int oficinas = 0;
		for (int k = 0; k < esperado.size(); k++) {
			Predio a = esperado.get(k);
			Predio b = com.get(k);
			if (a.equals(b)) {
				continue;
			}
			assertTrue(b.tipo() == Tipo.BANCO || b.tipo() == Tipo.OFICINA, quem + ": " + a.tipo() + " virou " + b.tipo());
			assertTrue(TROCAVEIS.contains(a.tipo()), quem + ": um " + a.tipo() + " virou " + b.tipo());
			assertEquals(List.of(a.x0(), a.z0(), a.x1(), a.z1(), a.piso(), a.semente()), List.of(b.x0(), b.z0(), b.x1(), b.z1(), b.piso(), b.semente()),
					quem + ": o lote trocado mudou de lugar");
			assertEquals(a.frente(), b.frente(), quem);
			assertEquals(a.estado(), b.estado(), 0, quem);
			int[] wd = ComercioDaCidade.noQuadro(b);
			assertTrue(PrediosDoComercio.cabe(b.tipo(), wd[0], wd[1]), quem + ": o " + b.tipo() + " não cabe em " + wd[0] + " x " + wd[1]);
			bancos += b.tipo() == Tipo.BANCO ? 1 : 0;
			oficinas += b.tipo() == Tipo.OFICINA ? 1 : 0;
		}
		if (feira != null) {
			assertEquals(feira, com.get(com.size() - 1), quem + ": a feira não é a última");
			for (Predio p : com) {
				assertTrue(p == feira || !p.encosta(feira.x0(), feira.z0(), feira.x1(), feira.z1(), 0) || p.tipo() == Tipo.PRACA,
						quem + ": um prédio dentro da feira: " + p);
			}
		}
		return new int[] {bancos, oficinas, feira != null ? 1 : 0};
	}

	@Test
	void asVilasTemOBancoAOficinaEAFeira() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		int n = 300;
		int medias = 0;
		int comBanco = 0;
		int bancos = 0;
		int comOficina = 0;
		int oficinas = 0;
		int feiras = 0;
		int dadoDaFeira = 0;
		int bancosNaCruz = 0;
		for (int i = 0; i < n; i++) {
			Povoado v = vila(i);
			PlantaDaVila sem = PlantaDaVila.de(v, POVOADOS, terreno(), List.of(), PESOS, false);
			PlantaDaVila com = PlantaDaVila.de(v, POVOADOS, terreno(), List.of(), PESOS, true);
			assertEquals(sem.explosoes(), com.explosoes());
			assertEquals(sem.ruas().size(), com.ruas().size());
			int[] c = limite(sem.predios(), com.predios(), "vila " + i + " " + v);
			medias += v.raio() >= ComercioDaCidade.RAIO_DO_BANCO ? 1 : 0;
			comBanco += c[0] > 0 ? 1 : 0;
			bancos += c[0];
			comOficina += c[1] > 0 ? 1 : 0;
			oficinas += c[1];
			feiras += c[2];
			dadoDaFeira += ComercioDaCidade.temFeira(POVOADOS, v) ? 1 : 0;
			for (Predio p : com.predios()) {
				double d = Math.hypot((p.x0() + p.x1()) / 2.0 - v.x(), (p.z0() + p.z1()) / 2.0 - v.z()) / v.raio();
				if (p.tipo() == Tipo.BANCO) {
					assertTrue(v.raio() >= ComercioDaCidade.RAIO_DO_BANCO, "banco numa vila pequena: " + v);
					assertTrue(d <= 0.71, "o banco longe do centro: " + d);
					bancosNaCruz += ComercioDaCidade.naCruz(p, new int[] {v.x(), v.z()}) ? 1 : 0;
				} else if (p.tipo() == Tipo.OFICINA) {
					assertTrue(d >= 0.29 && d <= 0.96, "a oficina fora do anel: " + d);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d vilas: o banco em %d de %d médias (%d bancos, %d na cruz), a oficina em %d (%d), a feira em %d (o dado: %d)%n",
				n, comBanco, medias, bancos, bancosNaCruz, comOficina, oficinas, feiras, dadoDaFeira);
		assertTrue(comBanco >= 0.6 * medias && comBanco <= 0.85 * medias, "bancos: " + comBanco + " de " + medias);
		assertTrue(comOficina >= 0.5 * n && comOficina <= 0.75 * n, "oficinas: " + comOficina);
		assertTrue(feiras >= 0.08 * n && feiras <= 0.2 * n && feiras <= dadoDaFeira, "feiras: " + feiras + " (o dado " + dadoDaFeira + ")");
		assertTrue(bancosNaCruz >= 0.7 * bancos, "os bancos fora da cruz: " + bancosNaCruz + " de " + bancos);
			return null;
		});
	}

	@Test
	void asMetropolesTemOsBancosEAsOficinas() {
		int n = 40;
		int bancos = 0;
		int oficinas = 0;
		int[] porZona = new int[4];
		Map<Tipo, Integer> deQue = new HashMap<>();
		for (int i = 0; i < n; i++) {
			Povoado m = PlantaDoMetroTest.metropole(380 + (i * 29) % 141, 17_500 + i * 53L);
			PlantaDaMetropole sem = PlantaDaMetropole.de(m, PlantaDoMetroTest.POVOADOS, PlantaDoMetroTest.terreno(i % 4 == 3), List.of(),
					PlantaDoMetroTest.PESOS, null, SEM_QUEDA, false);
			PlantaDaMetropole com = PlantaDaMetropole.de(m, PlantaDoMetroTest.POVOADOS, PlantaDoMetroTest.terreno(i % 4 == 3), List.of(),
					PlantaDoMetroTest.PESOS, null, SEM_QUEDA, true);
			assertEquals(sem.explosoes(), com.explosoes());
			assertEquals(sem.ruas().size(), com.ruas().size());
			int[] c = limite(sem.predios(), com.predios(), "metrópole " + i);
			bancos += c[0];
			oficinas += c[1];
			for (int k = 0; k < com.predios().size(); k++) {
				Predio b = com.predios().get(k);
				if (!b.equals(sem.predios().get(k))) {
					porZona[ComercioDaCidade.zona(b, m)]++;
					deQue.merge(sem.predios().get(k).tipo(), 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d metrópoles: %.1f bancos e %.1f oficinas por cidade; por zona (centro, meio, fora, borda) %s; de quê %s%n", n,
				bancos / (double) n, oficinas / (double) n, java.util.Arrays.toString(porZona), deQue);
		assertTrue(bancos >= 3 * n && bancos <= 12 * n, "bancos: " + bancos);
		assertTrue(oficinas >= 4 * n && oficinas <= 18 * n, "oficinas: " + oficinas);
		assertTrue(porZona[3] > 0, "nenhuma oficina na borda");
	}

	@Test
	void aQuedaDeAviaoNaoMudaENenhumLoteDelaETrocado() {
		Rodovias r = HashDeAntes.comTudo();
		QuedaNaMetropole.Regras todas = QuedaNaMetropole.Regras.PADRAO.comTodas(true);
		int conferidas = 0;
		int trocadosPerto = 0;
		for (int cx = 0; cx < 10 && conferidas < 6; cx++) {
			for (int cz = 0; cz < 10 && conferidas < 6; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				PlantaDaMetropole sem = PlantaDaMetropole.de(m, r.povoados(), r.greide(), r.rodoviasDaCidade(m), HashDeAntes.PESOS,
						r.aeroportos().aeroportos().sitio(m), todas, false);
				PlantaDaMetropole com = PlantaDaMetropole.de(m, r.povoados(), r.greide(), r.rodoviasDaCidade(m), HashDeAntes.PESOS,
						r.aeroportos().aeroportos().sitio(m), todas, true);
				if (com.queda() == null) {
					continue;
				}
				conferidas++;
				assertNotNull(sem.queda());
				assertEquals(HashDeAntes.hash(sem.quedaSorteada().assinatura()), HashDeAntes.hash(com.quedaSorteada().assinatura()),
						"o plano da queda mudou com o comércio: " + m);
				limite(sem.predios(), com.predios(), "a metrópole da queda " + m);
				for (int k = 0; k < com.predios().size(); k++) {
					Predio b = com.predios().get(k);
					if (b.equals(sem.predios().get(k))) {
						continue;
					}
					assertEquals(null, Arquiteto.naQueda(com.queda(), sem.predios().get(k)), "a queda toca o lote trocado " + b);
					trocadosPerto++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a queda: %d metrópoles com a queda, o plano igual com e sem o comércio; %d lotes trocados, nenhum que ela toca%n",
				conferidas, trocadosPerto);
		assertTrue(conferidas >= 3, "poucas metrópoles com a queda: " + conferidas);
	}

	@Test
	void oMundoDoJogoComOComercio() {
		// as 5 cidades do hash de antes (3 metrópoles e 2 vilas do mundo 11), com o M4A3: sem e com o comércio
		Rodovias sem = HashDeAntes.comOM4A3();
		// sem a parte 3 da frente 1R (18/10/2026): a vocação muda as vilas de propósito, com a prova própria (o PlantaDaVilaTest); aqui, só o comércio
		Rodovias com = HashDeAntes.comTudo().semParte3();
		List<Povoado> cidades = HashDeAntes.cidades(sem);
		assertEquals(cidades, HashDeAntes.cidades(com));
		int[] soma = new int[3];
		for (int k = 0; k < 5; k++) {
			Povoado c = cidades.get(k);
			List<Predio> a = k < 3 ? sem.plantaDaMetropole(c).predios() : sem.planta(c).predios();
			List<Predio> b = k < 3 ? com.plantaDaMetropole(c).predios() : com.planta(c).predios();
			int[] n = limite(a, b, "a cidade " + k + " do hash " + c);
			for (int i = 0; i < 3; i++) {
				soma[i] += n[i];
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo 11: nas 3 metrópoles e 2 vilas do hash, %d bancos, %d oficinas e %d feiras; o resto da planta igual%n",
				soma[0], soma[1], soma[2]);
		assertTrue(soma[0] + soma[1] > 0, "o mundo do jogo sem comércio nenhum: a prova não prova nada");
	}
}
