package com.devilsden.ruinas.mineradora;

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
import com.devilsden.ruinas.energia.LinhasDoMundo;
import com.devilsden.ruinas.energia.SubestacoesDasCidades;
import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.energia.TorresDaLinha;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases;
import com.devilsden.ruinas.militar.BloqueiosMilitares;
import com.devilsden.ruinas.mineradora.Mineradoras.Sitio;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.ruinas.presidio.Presidios;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A MINERADORA (a decoração parte 3, a frente 1M, 18/10/2026; o plano-onda1, 4.1): nos mundos de teste 11 e 22 (os do aterro sanitário, com o
 * Rodovias inteiro no relevo calibrado), a RARIDADE pedida pelo dono ("a chance de aparição igual à dos terrenos sanitários": a fração de
 * metrópoles com mina na do aterro, 31% ± 5 pontos, e no máximo 0,12 por caminhada de 10 km, nenhuma caminhada com duas), as folgas nunca
 * violadas (também as do nível 7: o aterro, a subestação e o pé da torre), o acesso, a ordem dos pedidos, os canais, O RESTO NÃO MUDA (o nível
 * 7: os aeroportos, as pistas, as quedas, os distritos, as bases, os bloqueios, os presídios, os aterros, as subestações, as torres e as
 * plantas das cidades saem iguais com as minas calculadas antes e sem elas) e a reserva do terreno com o contrato.
 */
class MineradorasTest {
	static final long[] SAIS = {11, 22};
	static final int LADO = 98304;
	static final double[] PESOS = {25, 25, 25, 25};
	static final Map<Long, List<Sitio>> SITIOS = new TreeMap<>();
	private static final Map<Long, Mundo> GUARDADOS = new TreeMap<>();

	/** O mundo de teste (o molde do aterro): o Rodovias inteiro, o MineradorasDoMundo dele e as metrópoles. */
	static final class Mundo {
		final long sal;
		final Rodovias rodovias;
		final MineradorasDoMundo mundo;
		final List<Povoado> metropoles = new ArrayList<>();

		Mundo(long sal) {
			this.sal = sal;
			Povoados p = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
			this.rodovias = new Rodovias(p, RelevoDeMentira::chao, vulcoes(sal), (x, z) -> PESOS, false);
			this.mundo = MineradorasDoMundo.de(this.rodovias);
			for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
				for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null) {
						this.metropoles.add(m);
					}
				}
			}
		}

		List<PlantaDaMineradora> plantas() {
			List<PlantaDaMineradora> l = new ArrayList<>();
			for (Povoado m : this.metropoles) {
				PlantaDaMineradora p = this.mundo.planta(m);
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
				Sitio x = w.mundo.minas().sitio(m);
				if (x != null) {
					s.add(x);
				}
			}
			SITIOS.put(sal, s);
			System.out.printf(Locale.ROOT, "[medida] o mundo %d: %d metrópoles, %d mineradoras, %.1f s; os motivos (somados): %s%n", sal,
					w.metropoles.size(), s.size(), (System.nanoTime() - t0) / 1e9, Mineradoras.motivos());
		}
	}

	// ================================================================== a raridade (o pedido do dono: a do aterro sanitário)
	/** A FRAÇÃO DAS METRÓPOLES com mina na do aterro sanitário (31% ± 5 pontos), nos mundos 11 e 22 juntos; e a média por círculo de 5 km. */
	@Test
	void aFracaoDasMetropolesEADoAterro() {
		int metropoles = 0;
		int sorteadas = 0;
		int minas = 0;
		int aterros = 0;
		int grandes = 0;
		double soma = 0;
		int circulos = 0;
		for (long sal : SAIS) {
			Mundo w = mundo(sal);
			metropoles += w.metropoles.size();
			AterrosSanitarios at = AterrosSanitariosDoMundo.de(w.rodovias).aterros();
			for (Povoado m : w.metropoles) {
				sorteadas += Mineradoras.sorteada(w.rodovias.povoados(), m) ? 1 : 0;
				aterros += at.sitio(m) != null ? 1 : 0;
			}
			List<Sitio> s = SITIOS.get(sal);
			minas += s.size();
			for (Sitio x : s) {
				grandes += x.grande() ? 1 : 0;
			}
			for (double x = 8000; x <= LADO - 8000; x += 5000) {
				for (double z = 8000; z <= LADO - 8000; z += 5000) {
					for (Sitio a : s) {
						if (Math.hypot((a.x0() + a.x1()) / 2.0 - x, (a.z0() + a.z1()) / 2.0 - z) <= 5000) {
							soma++;
						}
					}
					circulos++;
				}
			}
		}
		double fracao = (double) minas / metropoles;
		double doAterro = (double) aterros / metropoles;
		System.out.printf(Locale.ROOT, "[medida] %d de %d metrópoles com mina (%.1f%%; %d sorteadas, %.0f%% acharam lugar; %d grandes); o aterro nos mesmos"
				+ " mundos: %d (%.1f%%); a média por círculo de 5 km, %.3f%n", minas, metropoles, 100 * fracao, sorteadas, 100.0 * minas / Math.max(1,
						sorteadas), grandes, aterros, 100 * doAterro, soma / circulos);
		assertTrue(fracao >= 0.26 && fracao <= 0.36, "a fração das metrópoles com mina fora da do aterro (31% ± 5): " + fracao);
		assertTrue(grandes > 0 && grandes < minas, "só um tamanho: " + grandes + " grandes de " + minas);
	}

	/**
	 * O λ POR CAMINHADA de 10 km (a caminhada das sondas, de uma vila sorteada, 30 por mundo) a até 512 do caminho: no máximo 0,12 (o teto do
	 * aterro) e nenhuma caminhada com duas minas.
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
				StringBuilder quais = new StringBuilder();
				for (Sitio a : SITIOS.get(sal)) {
					if (vistoDeLonge(pontos, a.x0(), a.z0(), a.x1(), a.z1())) {
						n++;
						quais.append(' ').append(a);
					}
				}
				if (n >= 2) {
					System.out.println("[medida] as duas:" + quais);
				}
				vistos += n;
				comDois += n >= 2 ? 1 : 0;
				if (n >= 2) {
					System.out.printf(Locale.ROOT, "[medida] a caminhada de (%d, %d) no mundo %d viu %d minas%n", inicio.x(), inicio.z(), sal, n);
				}
			}
			caminhadas += feitas;
		}
		double lambda = (double) vistos / caminhadas;
		System.out.printf(Locale.ROOT, "[medida] %d caminhadas de 10 km: %d minas vistas a até 512 (λ %.3f por caminhada; o teto 0,12); %d caminhadas com duas%n",
				caminhadas, vistos, lambda, comDois);
		assertEquals(60, caminhadas);
		assertTrue(lambda <= 0.12, "a mina deixou de ser rara na caminhada: λ " + lambda);
		assertEquals(0, comDois, "uma caminhada viu duas minas");
	}

	/** A caminhada das sondas (a do AterrosSanitariosTest): os pontos de 8 em 8 blocos, ou null se não somou 9,5 km. */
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
	void aMinaFicaLongeDaCidadeComAPortariaParaEla() {
		int conferidos = 0;
		int encostas = 0;
		for (long sal : SAIS) {
			for (Sitio s : SITIOS.get(sal)) {
				Povoado c = s.cidade();
				double perto = s.distanciaAoNucleo(c.x() + 0.5, c.z() + 0.5);
				assertTrue(perto >= c.raio() + Mineradoras.FOLGAS[0] - 1, "perto demais da cidade: " + s);
				assertTrue(perto - Mineradoras.MISTURA > c.raio() + PlantaDaMetropole.FORA_DO_CHAO, "a mistura no chão da cidade: " + s);
				double[] porta = s.portaria();
				double meio = Math.hypot((s.x0() + s.x1() + 1) / 2.0 - c.x(), (s.z0() + s.z1() + 1) / 2.0 - c.z());
				assertTrue(Math.hypot(porta[0] - c.x(), porta[1] - c.z()) < meio, "a portaria de costas para a cidade: " + s);
				encostas += s.morro() >= 6 ? 1 : 0;
				conferidos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d minas longe da cidade, com a portaria para ela; %d com o morro de uma bancada ou mais (a encosta)%n",
				conferidos, encostas);
		assertTrue(conferidos > 20);
	}

	@Test
	void asFolgasNuncaSaoVioladas() {
		int conferidos = 0;
		for (long sal : SAIS) {
			Mundo w = mundo(sal);
			IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
			AterrosSanitariosDoMundo aterros = AterrosSanitariosDoMundo.de(w.rodovias);
			SubestacoesDoMundo subestacoes = SubestacoesDoMundo.de(w.rodovias);
			LinhasDoMundo linhas = LinhasDoMundo.de(w.rodovias);
			for (Sitio s : SITIOS.get(sal)) {
				int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
				for (Trecho t : w.rodovias.povoados().trechosPerto(n[0] - 200, n[1] - 200, n[2] + 200, n[3] + 200, 0)) {
					if (t.rua() || t.ferrovia()) {
						continue;
					}
					for (int i = 0; i < t.xs().length; i++) {
						assertTrue(s.distanciaAoNucleo(t.xs()[i], t.zs()[i]) >= Mineradoras.LONGE_DA_RODOVIA, "perto de uma rodovia: " + s);
					}
				}
				for (Povoado o : w.rodovias.povoados().nosPerto(s.cidade().x(), s.cidade().z(), 2)) {
					if (!o.equals(s.cidade())) {
						assertTrue(s.distanciaAoNucleo(o.x() + 0.5, o.z() + 0.5) >= o.raio() + Mineradoras.LONGE_DO_POVOADO, "perto de outra cidade: " + s);
					}
				}
				for (Ferrovias.Trilho t : w.rodovias.ferrovias().trilhosPerto(n[0] - 200, n[1] - 200, n[2] + 200, n[3] + 200, 0)) {
					for (int i = 0; i < t.trecho().xs().length; i++) {
						assertTrue(s.distanciaAoNucleo(t.trecho().xs()[i], t.trecho().zs()[i]) >= Mineradoras.LONGE_DO_TRILHO, "perto de um trilho: " + s);
					}
				}
				for (Aeroportos.Sitio a : w.rodovias.aeroportos().aeroportos().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0, true)) {
					assertTrue(Industrias.distancia(n, a.alcance()) >= Mineradoras.LONGE_DO_AEROPORTO, "perto de um aeroporto: " + s);
				}
				for (Pistas.Sitio p : w.rodovias.pistas().pistas().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, p.alcance()) >= Mineradoras.LONGE_DA_PISTA, "perto de uma pista de terra: " + s);
				}
				for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, q.caixa()) >= Mineradoras.LONGE_DA_QUEDA, "perto de uma queda: " + s);
				}
				for (Industrias.Sitio d : ind.industrias().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, d.alcance()) >= Mineradoras.LONGE_DO_DISTRITO, "perto de um distrito: " + s);
				}
				for (Bases.Sitio b : w.rodovias.bases().bases().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, b.alcance()) >= Mineradoras.LONGE_DA_BASE, "perto de uma base: " + s);
				}
				for (Presidios.Sitio p : w.rodovias.presidios().presidios().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, p.alcance()) >= Mineradoras.LONGE_DO_PRESIDIO, "perto de um presídio: " + s);
				}
				for (int[] p : IndustriasDoMundo.postosPerto(w.rodovias.povoados(), t -> w.rodovias.plantaDaRodovia(t).predios(), n[0], n[1], n[2], n[3], 200)) {
					assertTrue(Industrias.distancia(n, p) >= Mineradoras.LONGE_DO_POSTO, "perto de um posto: " + s);
				}
				// o nível 7: o aterro sanitário, a subestação e o pé da torre
				for (AterrosSanitarios.Sitio a : aterros.aterros().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, a.alcance()) >= Mineradoras.LONGE_DO_ATERRO, "perto de um aterro: " + s);
				}
				for (SubestacoesDasCidades.Sitio b : subestacoes.perto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
					assertTrue(Industrias.distancia(n, b.alcance()) >= Mineradoras.LONGE_DA_SUBESTACAO, "perto de uma subestação: " + s);
				}
				for (LinhasDoMundo.TorreNaLinha t : linhas.torres(n[0] - 100, n[1] - 100, n[2] + 100, n[3] + 100)) {
					int[] r = TorresDaLinha.retangulo(t.torre().x(), t.torre().z(), t.torre().giro());
					assertTrue(Industrias.distancia(n, r) >= Mineradoras.LONGE_DA_TORRE, "perto do pé de uma torre: " + s);
				}
				assertFalse(s.acessos().isEmpty(), "sem acesso: " + s);
				for (double[] a : s.acessos()) {
					double l = PlantaDaMineradora.comprimento(a);
					assertTrue(l >= Mineradoras.ACESSO_MINIMO && l <= Mineradoras.ACESSO_MAXIMO + 1e-6, "o acesso de " + l);
					assertTrue(Math.abs(a[8] - s.altura()) <= l / Mineradoras.RAMPA, "a rampa do acesso: " + Math.abs(a[8] - s.altura()) + " em " + l);
					Trecho t = MineradorasDoMundo.trechoDaJuncao(w.rodovias.povoados(), a);
					assertTrue(t != null, "o trecho da junção não foi achado: " + s);
					assertEquals((int) Math.floor(w.rodovias.greide().altura(t, a[7])), (int) a[8], "a junção fora da altura do asfalto: " + s);
				}
				conferidos++;
			}
		}
		System.out.println("[medida] folgas conferidas em " + conferidos + " mineradoras");
		assertTrue(conferidos > 20);
	}

	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		Mundo w = new Mundo(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles);
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			Sitio s = w.mundo.minas().sitio(m);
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

	// ================================================================== a prova de que o resto não muda (o nível 7)
	/**
	 * Os aeroportos, as pistas, as quedas, os distritos, as bases e os bloqueios militares, os presídios, os bloqueios policiais, os ATERROS, as
	 * SUBESTAÇÕES, as TORRES e a planta das metrópoles saem iguais num mundo com as minas calculadas ANTES e num mundo sem mina calculada:
	 * ninguém de antes lê as minas (o nível 7).
	 */
	@Test
	void oRestoSaiIgualComOuSemAsMinas() {
		long sal = SAIS[1];
		Mundo com = new Mundo(sal);
		for (Povoado m : com.metropoles) {
			com.mundo.planta(m);
		}
		Mundo sem = new Mundo(sal);
		List<String> a = retrato(com);
		List<String> b = retrato(sem);
		System.out.printf(Locale.ROOT, "[medida] o retrato do resto (os aeroportos, as pistas, as quedas, os distritos, as bases, os bloqueios, os presídios,"
				+ " os aterros, as subestações, as torres, as plantas das cidades): %d linhas, iguais com e sem as minas%n", a.size());
		assertTrue(a.size() > 50);
		assertEquals(a, b);
	}

	private static List<String> retrato(Mundo w) {
		List<String> r = new ArrayList<>();
		IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
		AterrosSanitariosDoMundo aterros = AterrosSanitariosDoMundo.de(w.rodovias);
		SubestacoesDoMundo subestacoes = SubestacoesDoMundo.de(w.rodovias);
		LinhasDoMundo linhas = LinhasDoMundo.de(w.rodovias);
		for (Povoado m : w.metropoles) {
			Industrias.Sitio d = ind.industrias().sitio(m);
			r.add("distrito " + (d == null ? "-" : d.assinatura()));
			r.add("aeroporto " + w.rodovias.aeroportos().aeroportos().sitio(m));
			Bases.Sitio b = w.rodovias.bases().bases().sitio(m);
			r.add("base " + (b == null ? "-" : b.assinatura()));
			Presidios.Sitio p = w.rodovias.presidios().presidios().sitio(m);
			r.add("presidio " + (p == null ? "-" : p.assinatura()));
			AterrosSanitarios.Sitio at = aterros.aterros().sitio(m);
			r.add("aterro " + (at == null ? "-" : at.assinatura()));
			PlantaDoAterroSanitario pa = aterros.planta(m);
			r.add("planta do aterro " + (pa == null ? "-" : pa.toString()));
			SubestacoesDasCidades.Sitio se = subestacoes.conta().sitio(m);
			r.add("subestacao " + (se == null ? "-" : java.util.Arrays.toString(se.retangulo()) + " " + se.forma()));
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
			for (LinhasDoMundo.TorreNaLinha t : linhas.torres(m.x() - 1500, m.z() - 1500, m.x() + 1500, m.z() + 1500)) {
				r.add("torre " + t.torre().x() + "," + t.torre().z() + " " + t.torre().giro() + " " + t.torre().estado());
			}
		}
		return r;
	}

	// ================================================================== a reserva, o contrato e os canais
	/** O terreno reservado cobre o núcleo de toda mina e nada longe de todas; o contrato (o ocupa, os caminhões, as minas) sai pela planta. */
	@Test
	void aReservaDoTerrenoCobreAMinaEOContrato() {
		Mundo w = mundo(SAIS[0]);
		int conferidos = 0;
		for (PlantaDaMineradora p : w.plantas()) {
			Sitio s = p.sitio();
			int mx = (s.x0() + s.x1()) / 2;
			int mz = (s.z0() + s.z1()) / 2;
			assertTrue(w.mundo.reservado(mx, mz, mx, mz), "o meio da mina sem a reserva: " + s);
			assertTrue(w.mundo.reservado(s.x0() - 4, s.z0() - 4, s.x0() - 4, s.z0() - 4), "a mistura sem a reserva: " + s);
			assertTrue(w.mundo.ocupa(s.x0(), s.z0(), s.x0(), s.z0()), "o ocupa não vê a mina: " + s);
			assertEquals(1, w.mundo.minas(mx, mz, mx, mz).size(), "a mina não sai pelo contrato");
			assertTrue(p.lugaresDoCaminhao().size() >= 1, "sem os lugares do caminhão");
			for (MineradorasDoMundo.LugarDoCaminhao l : p.lugaresDoCaminhao()) {
				int lx = (int) Math.floor(l.x());
				int lz = (int) Math.floor(l.z());
				assertTrue(w.mundo.lugaresDoCaminhao(lx, lz, lx, lz).contains(l), "o caminhão não sai pelo contrato: " + l);
			}
			conferidos++;
		}
		assertFalse(w.mundo.reservado(-100_000, -100_000, -99_000, -99_000), "a reserva longe de todas as minas");
		assertTrue(MineradorasDoMundo.NENHUMA.minas(-100, -100, 100, 100).isEmpty() && !MineradorasDoMundo.NENHUMA.reservado(0, 0, 1, 1));
		System.out.println("[medida] a reserva e o contrato conferidos em " + conferidos + " minas");
		assertTrue(conferidos > 10);
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> vistos = new HashSet<>();
		for (long[][] tabela : new long[][][] {Mineradoras.CANAIS, PlantaDaMineradora.CANAIS}) {
			for (long[] c : tabela) {
				assertTrue(vistos.add(c[0] + ":" + c[1]), "repetido: " + c[1]);
				assertTrue(c[1] >= 2100 && c[1] <= 2149, "fora da faixa reservada (2100 a 2149): " + c[1]);
			}
		}
		for (long[][] outra : new long[][][] {AterrosSanitarios.CANAIS, PlantaDoAterroSanitario.CANAIS, Presidios.CANAIS, Bases.CANAIS,
				BloqueiosMilitares.CANAIS, Industrias.CANAIS, Pistas.CANAIS, Aeroportos.CANAIS, Ferrovias.CANAIS, Terminais.CANAIS, Estacoes.CANAIS,
				PontosDeColeta.CANAIS}) {
			for (long[] c : outra) {
				assertFalse(vistos.contains(c[0] + ":" + c[1]), "o canal " + c[1] + " já é de outra conta");
			}
		}
		for (long sal : new long[] {AterrosSanitarios.SAL_ATERRO_SANITARIO, Presidios.SAL_PRESIDIO, Bases.SAL_BASE, Industrias.SAL_INDUSTRIA,
				PontosDeColeta.SAL_COLETA, SubestacoesDasCidades.SAL_SUBESTACAO}) {
			assertTrue(Mineradoras.SAL_MINERADORA != sal, "o sal repetido");
		}
	}
}
