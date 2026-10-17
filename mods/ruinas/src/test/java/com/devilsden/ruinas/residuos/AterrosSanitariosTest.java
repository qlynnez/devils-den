package com.devilsden.ruinas.residuos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.residuos.AterrosSanitarios.Sitio;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O ATERRO SANITÁRIO (a atualização de variação, a frente 1L, 17/10/2026; o plano da variação §5.3 F e a crítica, ponto 9): nos mundos de
 * teste 11 e 22 (os das bases e dos presídios, com o Rodovias inteiro no relevo calibrado), a RARIDADE medida como o medidor da onda 2 vai
 * medir (a média por círculo de 5 km na faixa do presídio, de 0,26 a 0,48; e o λ por caminhada de 10 km, a caminhada das sondas, no máximo
 * 0,12), as folgas nunca violadas, o acesso, a ordem dos pedidos, os canais, O RESTO NÃO MUDA (os aeroportos, as pistas, as quedas, os
 * distritos, as bases, os bloqueios, os presídios e as plantas das cidades saem iguais com os aterros calculados antes e sem eles) e a
 * reserva do terreno.
 */
class AterrosSanitariosTest {
	static final long[] SAIS = {11, 22};
	static final int LADO = 98304;
	static final double[] PESOS = {25, 25, 25, 25};
	static final Map<Long, List<Sitio>> SITIOS = new TreeMap<>();
	private static final Map<Long, Mundo> GUARDADOS = new TreeMap<>();

	/** O mundo de teste (o molde do MundoDoPresidio): o Rodovias inteiro, o AterrosSanitariosDoMundo dele e as metrópoles. */
	static final class Mundo {
		final long sal;
		final Rodovias rodovias;
		final AterrosSanitariosDoMundo mundo;
		final List<Povoado> metropoles = new ArrayList<>();

		Mundo(long sal) {
			this.sal = sal;
			Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
			this.rodovias = new Rodovias(p, RelevoDeMentira::chao, vulcoes(sal), (x, z) -> PESOS, false);
			this.mundo = AterrosSanitariosDoMundo.de(this.rodovias);
			for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null) {
						this.metropoles.add(m);
					}
				}
			}
		}

		List<PlantaDoAterroSanitario> plantas() {
			List<PlantaDoAterroSanitario> l = new ArrayList<>();
			for (Povoado m : this.metropoles) {
				PlantaDoAterroSanitario p = this.mundo.planta(m);
				if (p != null) {
					l.add(p);
				}
			}
			return l;
		}
	}

	static synchronized Mundo mundo(long sal) {
		return GUARDADOS.computeIfAbsent(sal, Mundo::new);
	}

	static Ferrovias.Vulcoes vulcoes(long sal) {
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			long t0 = System.nanoTime();
			Mundo w = mundo(sal);
			List<Sitio> s = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				Sitio x = w.mundo.aterros().sitio(m);
				if (x != null) {
					s.add(x);
				}
			}
			SITIOS.put(sal, s);
			System.out.printf(Locale.ROOT, "[medida] o mundo %d: %d metrópoles, %d aterros sanitários, %.1f s; os motivos (somados): %s%n", sal,
					w.metropoles.size(), s.size(), (System.nanoTime() - t0) / 1e9, AterrosSanitarios.motivos());
		}
	}

	// ================================================================== a raridade (a crítica, ponto 9)
	/**
	 * A MÉDIA POR CÍRCULO de 5 km (os centros de 5 em 5 km, inteiros dentro do mundo: o censo das sondas) na faixa do presídio, de 0,26 a
	 * 0,48, nos mundos 11 e 22 juntos; e a fração das metrópoles com aterro (o dado real: o aterro é regional, um por região de metrópole).
	 */
	@Test
	void aMediaPorCirculoFicaNaFaixaDoPresidio() {
		double soma = 0;
		int circulos = 0;
		int metropoles = 0;
		int sorteadas = 0;
		int aterros = 0;
		for (long sal : SAIS) {
			Mundo w = mundo(sal);
			metropoles += w.metropoles.size();
			for (Povoado m : w.metropoles) {
				sorteadas += AterrosSanitarios.sorteada(w.rodovias.povoados(), m) ? 1 : 0;
			}
			List<Sitio> s = SITIOS.get(sal);
			aterros += s.size();
			double somaDoMundo = 0;
			int doMundo = 0;
			for (double x = 8000; x <= LADO - 8000; x += 5000) {
				for (double z = 8000; z <= LADO - 8000; z += 5000) {
					int n = 0;
					for (Sitio a : s) {
						if (Math.hypot((a.x0() + a.x1()) / 2.0 - x, (a.z0() + a.z1()) / 2.0 - z) <= 5000) {
							n++;
						}
					}
					somaDoMundo += n;
					doMundo++;
				}
			}
			System.out.printf(Locale.ROOT, "[medida] o mundo %d: %.3f aterros por círculo de 5 km (%d círculos)%n", sal, somaDoMundo / doMundo, doMundo);
			soma += somaDoMundo;
			circulos += doMundo;
		}
		double media = soma / circulos;
		System.out.printf(Locale.ROOT, "[medida] %d de %d metrópoles com aterro sanitário (%.1f%%; %d sorteadas, %.0f%% acharam lugar); a média por círculo de"
				+ " 5 km, %.3f (a faixa do presídio: 0,26 a 0,48)%n", aterros, metropoles, 100.0 * aterros / metropoles, sorteadas,
				100.0 * aterros / Math.max(1, sorteadas), media);
		assertTrue(media >= 0.26 && media <= 0.48, "a média por círculo fora da faixa do presídio: " + media);
	}

	/**
	 * O λ POR CAMINHADA de 10 km (a caminhada das sondas, ER §1: de uma vila sorteada, de rodovia em rodovia, 30 por mundo) a até 512 do
	 * caminho (as raras, de longe, pelo núcleo): no máximo 0,12 (o "até 1 por caminhada" da §11 com a folga da amostra de 60).
	 */
	@Test
	void oLambdaPorCaminhadaFicaAbaixoDoTeto() {
		int caminhadas = 0;
		int vistos = 0;
		int comDois = 0;
		for (long sal : SAIS) {
			Mundo w = mundo(sal);
			Povoados pv = w.rodovias.povoados();
			List<Povoado> inicios = new ArrayList<>();
			for (int cx = 16_000 / Povoados.CELULA_VILA; cx < (LADO - 16_000) / Povoados.CELULA_VILA; cx++) {
				for (int cz = 16_000 / Povoados.CELULA_VILA; cz < (LADO - 16_000) / Povoados.CELULA_VILA; cz++) {
					Povoado no = pv.noDaCelula(cx, cz);
					if (no != null && no.tipo() == Povoados.Tipo.VILA) {
						inicios.add(no);
					}
				}
			}
			SplittableRandom q = new SplittableRandom(sal * 7777);
			Collections.shuffle(inicios, new java.util.Random(sal));
			int feitas = 0;
			for (Povoado inicio : inicios) {
				if (feitas >= 30) {
					break;
				}
				List<double[]> pontos = andar(pv, inicio, q);
				if (pontos == null) {
					continue;
				}
				feitas++;
				int n = 0;
				for (Sitio a : SITIOS.get(sal)) {
					if (vistoDeLonge(pontos, a.x0(), a.z0(), a.x1(), a.z1())) {
						n++;
					}
				}
				vistos += n;
				comDois += n >= 2 ? 1 : 0;
			}
			caminhadas += feitas;
		}
		double lambda = (double) vistos / caminhadas;
		System.out.printf(Locale.ROOT, "[medida] %d caminhadas de 10 km: %d aterros vistos a até 512 (λ %.3f por caminhada; o teto 0,12); %d caminhadas com dois%n",
				caminhadas, vistos, lambda, comDois);
		assertEquals(60, caminhadas);
		assertTrue(lambda <= 0.12, "o aterro deixou de ser raro na caminhada: λ " + lambda);
		assertEquals(0, comDois, "uma caminhada viu dois aterros (o limite duro da §11: até 1)");
	}

	/** A caminhada das sondas (SondaDaRepeticaoTest.andar): os pontos de 8 em 8 blocos, ou null se não somou 9,5 km. */
	static List<double[]> andar(Povoados pv, Povoado inicio, SplittableRandom q) {
		Set<Long> vistos = new HashSet<>();
		List<double[]> pontos = new ArrayList<>();
		Povoado aqui = inicio;
		double feito = 0;
		while (feito < 10_000) {
			List<Trecho> s = new ArrayList<>();
			for (Trecho t : pv.trechosPerto(aqui.x() - 2, aqui.z() - 2, aqui.x() + 2, aqui.z() + 2, 0)) {
				if (t.rua() || t.ferrovia() || t.a().tipo() == Povoados.Tipo.CRUZAMENTO || t.b().tipo() == Povoados.Tipo.CRUZAMENTO) {
					continue;
				}
				if ((t.a().equals(aqui) || t.b().equals(aqui)) && !vistos.contains(t.semente())) {
					s.add(t);
				}
			}
			s.sort(Comparator.comparingLong(Trecho::semente));
			if (s.isEmpty()) {
				break;
			}
			Trecho t = s.get(q.nextInt(s.size()));
			vistos.add(t.semente());
			boolean ida = t.a().equals(aqui);
			double l = t.comprimento();
			double ate = Math.min(l, 10_000 - feito);
			for (double d = 0; d <= ate; d += 8) {
				pontos.add(Povoados.pontoNaEstacao(t, ida ? d : l - d));
			}
			feito += ate;
			aqui = ida ? t.b() : t.a();
			if (ate < l) {
				break;
			}
		}
		return feito < 9_500 ? null : pontos;
	}

	/** O retângulo fica a até 512 do caminho (os pontos de 64 em 64: a vista de longe das sondas)? */
	static boolean vistoDeLonge(List<double[]> pontos, double x0, double z0, double x1, double z1) {
		for (int i = 0; i < pontos.size(); i += 8) {
			double[] p = pontos.get(i);
			double dx = Math.max(0, Math.max(x0 - p[0], p[0] - x1));
			double dz = Math.max(0, Math.max(z0 - p[1], p[1] - z1));
			if (Math.hypot(dx, dz) <= 512) {
				return true;
			}
		}
		return false;
	}

	// ================================================================== o lugar
	@Test
	void oAterroFicaLongeDaCidadeComAPortariaParaEla() {
		int conferidos = 0;
		double soma = 0;
		for (long sal : SAIS) {
			for (Sitio s : SITIOS.get(sal)) {
				Povoado c = s.cidade();
				double perto = s.distanciaAoNucleo(c.x() + 0.5, c.z() + 0.5);
				assertTrue(perto >= c.raio() + AterrosSanitarios.FOLGAS[0] - 1, "perto demais da cidade: " + s);
				assertTrue(perto - AterrosSanitarios.MISTURA > c.raio() + PlantaDaMetropole.FORA_DO_CHAO, "a mistura no chão da cidade: " + s);
				double[] porta = s.portaria();
				double meio = Math.hypot((s.x0() + s.x1() + 1) / 2.0 - c.x(), (s.z0() + s.z1() + 1) / 2.0 - c.z());
				assertTrue(Math.hypot(porta[0] - c.x(), porta[1] - c.z()) < meio, "a portaria de costas para a cidade: " + s);
				soma += perto - c.raio();
				conferidos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d aterros: da borda da cidade até o alambrado, %.0f blocos em média%n", conferidos, soma / conferidos);
		assertTrue(conferidos > 20);
	}

	@Test
	void asFolgasNuncaSaoVioladas() {
		int conferidos = 0;
		for (long sal : SAIS) {
			Mundo w = mundo(sal);
			IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
			for (Sitio s : SITIOS.get(sal)) {
				int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
				for (Trecho t : w.rodovias.povoados().trechosPerto(n[0] - 200, n[1] - 200, n[2] + 200, n[3] + 200, 0)) {
					if (t.rua() || t.ferrovia()) {
						continue;
					}
					for (int i = 0; i < t.xs().length; i++) {
						assertTrue(s.distanciaAoNucleo(t.xs()[i], t.zs()[i]) >= AterrosSanitarios.LONGE_DA_RODOVIA, "perto de uma rodovia: " + s);
					}
				}
				for (Povoado o : w.rodovias.povoados().nosPerto(s.cidade().x(), s.cidade().z(), 2)) {
					if (!o.equals(s.cidade())) {
						assertTrue(s.distanciaAoNucleo(o.x() + 0.5, o.z() + 0.5) >= o.raio() + AterrosSanitarios.LONGE_DO_POVOADO, "perto de outra cidade: " + s);
					}
				}
				for (Ferrovias.Trilho t : w.rodovias.ferrovias().trilhosPerto(n[0] - 200, n[1] - 200, n[2] + 200, n[3] + 200, 0)) {
					for (int i = 0; i < t.trecho().xs().length; i++) {
						assertTrue(s.distanciaAoNucleo(t.trecho().xs()[i], t.trecho().zs()[i]) >= AterrosSanitarios.LONGE_DO_TRILHO, "perto de um trilho: " + s);
					}
				}
				for (Aeroportos.Sitio a : w.rodovias.aeroportos().aeroportos().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0, true)) {
					assertTrue(Industrias.distancia(n, a.alcance()) >= AterrosSanitarios.LONGE_DO_AEROPORTO, "perto de um aeroporto: " + s);
				}
				for (Pistas.Sitio p : w.rodovias.pistas().pistas().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, p.alcance()) >= AterrosSanitarios.LONGE_DA_PISTA, "perto de uma pista de terra: " + s);
				}
				for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, q.caixa()) >= AterrosSanitarios.LONGE_DA_QUEDA, "perto de uma queda: " + s);
				}
				for (Industrias.Sitio d : ind.industrias().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, d.alcance()) >= AterrosSanitarios.LONGE_DO_DISTRITO, "perto de um distrito: " + s);
				}
				for (Bases.Sitio b : w.rodovias.bases().bases().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, b.alcance()) >= AterrosSanitarios.LONGE_DA_BASE, "perto de uma base: " + s);
				}
				for (Presidios.Sitio p : w.rodovias.presidios().presidios().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, p.alcance()) >= AterrosSanitarios.LONGE_DO_PRESIDIO, "perto de um presídio: " + s);
				}
				for (int[] p : IndustriasDoMundo.postosPerto(w.rodovias.povoados(), t -> w.rodovias.plantaDaRodovia(t).predios(), n[0], n[1], n[2], n[3], 200)) {
					assertTrue(Industrias.distancia(n, p) >= AterrosSanitarios.LONGE_DO_POSTO, "perto de um posto: " + s);
				}
				assertFalse(s.acessos().isEmpty(), "sem acesso: " + s);
				for (double[] a : s.acessos()) {
					double l = PlantaDoAterroSanitario.comprimento(a);
					assertTrue(l >= AterrosSanitarios.ACESSO_MINIMO && l <= AterrosSanitarios.ACESSO_MAXIMO + 1e-6, "o acesso de " + l);
					assertTrue(Math.abs(a[8] - s.altura()) <= l / AterrosSanitarios.RAMPA, "a rampa do acesso: " + Math.abs(a[8] - s.altura()) + " em " + l);
					Trecho t = AterrosSanitariosDoMundo.trechoDaJuncao(w.rodovias.povoados(), a);
					assertTrue(t != null, "o trecho da junção não foi achado: " + s);
					assertEquals((int) Math.floor(w.rodovias.greide().altura(t, a[7])), (int) a[8], "a junção fora da altura do asfalto: " + s);
				}
				conferidos++;
			}
		}
		System.out.println("[medida] folgas conferidas em " + conferidos + " aterros sanitários");
		assertTrue(conferidos > 20);
	}

	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		Mundo w = new Mundo(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles);
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			Sitio s = w.mundo.aterros().sitio(m);
			if (s != null) {
				deTras.put(m.semente(), s.assinatura());
			}
		}
		Map<Long, String> daFrente = new TreeMap<>();
		for (Sitio s : SITIOS.get(SAIS[0])) {
			daFrente.put(s.cidade().semente(), s.assinatura());
		}
		assertEquals(daFrente, deTras);
	}

	// ================================================================== a prova de que o resto não muda
	/**
	 * Os aeroportos, as pistas de terra, as quedas, os distritos industriais, as bases e os bloqueios militares, os presídios, os bloqueios
	 * policiais, os postos e a planta das metrópoles saem iguais num mundo com os aterros calculados ANTES e num mundo sem aterro calculado:
	 * ninguém de antes lê os aterros (o nível 5).
	 */
	@Test
	void oRestoSaiIgualComOuSemOsAterros() {
		long sal = SAIS[1];
		Mundo com = new Mundo(sal);
		for (Povoado m : com.metropoles) {
			com.mundo.planta(m);
		}
		Mundo sem = new Mundo(sal);
		List<String> a = retrato(com);
		List<String> b = retrato(sem);
		System.out.printf(Locale.ROOT, "[medida] o retrato do resto (os aeroportos, as pistas, as quedas, os distritos, as bases, os bloqueios, os presídios,"
				+ " os postos, as plantas das cidades): %d linhas, iguais com e sem os aterros%n", a.size());
		assertTrue(a.size() > 50);
		assertEquals(a, b);
	}

	private static List<String> retrato(Mundo w) {
		List<String> r = new ArrayList<>();
		IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
		for (Povoado m : w.metropoles) {
			Industrias.Sitio d = ind.industrias().sitio(m);
			r.add("distrito " + (d == null ? "-" : d.assinatura()));
			r.add("aeroporto " + w.rodovias.aeroportos().aeroportos().sitio(m));
			Bases.Sitio b = w.rodovias.bases().bases().sitio(m);
			r.add("base " + (b == null ? "-" : b.assinatura()));
			Presidios.Sitio p = w.rodovias.presidios().presidios().sitio(m);
			r.add("presidio " + (p == null ? "-" : p.assinatura()));
			for (BloqueiosMilitares.Bloqueio bm : w.rodovias.bases().bloqueios(m).lista()) {
				r.add("bloqueio militar " + bm.x() + "," + bm.z() + " " + bm.estacao() + " " + bm.pecas().size() + " " + bm.veiculos().size());
			}
			int x0 = m.x() - 2000;
			int z0 = m.z() - 2000;
			for (Pistas.Sitio ps : w.rodovias.pistas().pistas().sitiosPerto(x0, z0, x0 + 4000, z0 + 4000, 0)) {
				r.add("pista " + ps.assinatura());
			}
			for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(x0, z0, x0 + 4000, z0 + 4000, 0)) {
				r.add("queda " + java.util.Arrays.toString(q.caixa()));
			}
		}
		for (Povoado m : w.metropoles.subList(0, Math.min(6, w.metropoles.size()))) {
			r.add("planta " + Long.toHexString(HashDeAntes.daPlanta(w.rodovias.plantaDaMetropole(m))));
			for (Bloqueios.Bloqueio b : w.rodovias.bloqueios(m).lista()) {
				r.add("polícia " + b.x() + "," + b.z() + " " + b.estacao() + " " + b.veiculos());
			}
		}
		return r;
	}

	// ================================================================== a reserva, o contrato e os canais
	/** O terreno reservado cobre o núcleo de todo aterro (a cratera e o espinho da Terra não nascem nele) e nada longe de todos. */
	@Test
	void aReservaDoTerrenoCobreOAterro() {
		Mundo w = mundo(SAIS[0]);
		int conferidos = 0;
		for (PlantaDoAterroSanitario p : w.plantas()) {
			Sitio s = p.sitio();
			int mx = (s.x0() + s.x1()) / 2;
			int mz = (s.z0() + s.z1()) / 2;
			assertTrue(w.mundo.reservado(mx, mz, mx, mz), "o meio do aterro sem a reserva: " + s);
			assertTrue(w.mundo.reservado(s.x0() - 4, s.z0() - 4, s.x0() - 4, s.z0() - 4), "a mistura sem a reserva: " + s);
			assertTrue(w.mundo.ocupa(s.x0(), s.z0(), s.x0(), s.z0()), "o ocupa (a 1E) não vê o aterro: " + s);
			int[] f = p.frenteDeTrabalho();
			assertEquals(1, w.mundo.frentesDeTrabalho(f[0], f[1], f[0], f[1]).size(), "a frente de trabalho não sai pelo contrato");
			assertTrue(p.lugaresDoCaminhao().size() >= 2, "sem os lugares do caminhão");
			conferidos++;
		}
		assertFalse(w.mundo.reservado(-100_000, -100_000, -99_000, -99_000), "a reserva longe de todos os aterros");
		System.out.println("[medida] a reserva e o contrato conferidos em " + conferidos + " aterros");
		assertTrue(conferidos > 10);
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> vistos = new HashSet<>();
		for (long[][] tabela : new long[][][] {AterrosSanitarios.CANAIS, PlantaDoAterroSanitario.CANAIS}) {
			for (long[] c : tabela) {
				assertTrue(vistos.add(c[0] + ":" + c[1]), "repetido: " + c[1]);
				assertTrue(c[1] >= 1920 && c[1] <= 1959, "fora da faixa reservada (1920 a 1959): " + c[1]);
			}
		}
		for (long[][] outra : new long[][][] {Presidios.CANAIS, Bases.CANAIS, BloqueiosMilitares.CANAIS, Industrias.CANAIS, Pistas.CANAIS, Aeroportos.CANAIS,
				Ferrovias.CANAIS, Terminais.CANAIS, Estacoes.CANAIS, PontosDeColeta.CANAIS}) {
			for (long[] c : outra) {
				assertFalse(vistos.contains(c[0] + ":" + c[1]), "o canal " + c[1] + " já é de outra conta");
			}
		}
		assertTrue(AterrosSanitarios.SAL_ATERRO_SANITARIO != Presidios.SAL_PRESIDIO && AterrosSanitarios.SAL_ATERRO_SANITARIO != Bases.SAL_BASE
				&& AterrosSanitarios.SAL_ATERRO_SANITARIO != Industrias.SAL_INDUSTRIA && AterrosSanitarios.SAL_ATERRO_SANITARIO != PontosDeColeta.SAL_COLETA);
	}
}
