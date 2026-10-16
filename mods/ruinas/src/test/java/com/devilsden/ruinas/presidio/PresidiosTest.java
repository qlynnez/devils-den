package com.devilsden.ruinas.presidio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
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
import com.devilsden.ruinas.presidio.Presidios.Sitio;

/**
 * O PRESÍDIO FORA DA CIDADE (17/10/2026; a ressalva do dono: "seria interessante que o presídio ficasse periférico à cidade"): nos mundos de
 * teste 11 e 22 (os da indústria e das bases, com o Rodovias inteiro), quantas metrópoles têm presídio (o mesmo dado de 50% do M4A3; uma
 * parte não acha lugar), o presídio na FRANJA da cidade (fora do círculo e do chão aplainado dela, a frente virada para ela), as folgas
 * nunca violadas (medidas contra os pontos de verdade: as rodovias, os trilhos, as cidades, os aeroportos, as pistas de terra, as quedas, os
 * distritos industriais, as bases militares, os postos e os bloqueios militares), o acesso livre, de comprimento certo e em rampa suave, a
 * ordem dos pedidos não muda nada, os canais não se repetem, O RESTO NÃO MUDA (os aeroportos, as pistas, as quedas, os distritos, as bases,
 * os bloqueios militares e os policiais saem iguais com os presídios calculados antes e sem eles) e A CIDADE VOLTA À PLANTA DE ANTES (a
 * planta de cada metrópole com o M4A3 ligado é a do mundo sem o M4A3: nenhum presídio dentro dela).
 */
class PresidiosTest {
	static final long[] SAIS = {11, 22};
	static final Map<Long, List<Sitio>> SITIOS = new TreeMap<>();

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			long t0 = System.nanoTime();
			MundoDoPresidio w = MundoDoPresidio.de(sal);
			List<Sitio> s = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				Sitio x = w.mundo.presidios().sitio(m);
				if (x != null) {
					s.add(x);
				}
			}
			SITIOS.put(sal, s);
			System.out.printf(Locale.ROOT, "[medida] o mundo %d: %d metrópoles, %d presídios, %.1f s; os motivos (somados): %s%n", sal, w.metropoles.size(),
					s.size(), (System.nanoTime() - t0) / 1e9, Presidios.motivos());
		}
	}

	@Test
	void cercaDeMetadeDasMetropolesTemPresidio() {
		int metropoles = 0;
		int sorteadas = 0;
		int presidios = 0;
		Map<Integer, Integer> folgas = new TreeMap<>();
		for (long sal : SAIS) {
			MundoDoPresidio w = MundoDoPresidio.de(sal);
			metropoles += w.metropoles.size();
			for (Povoado m : w.metropoles) {
				sorteadas += Presidios.sorteada(w.rodovias.povoados(), m) ? 1 : 0;
			}
			for (Sitio s : SITIOS.get(sal)) {
				presidios++;
				folgas.merge(s.folga(), 1, Integer::sum);
			}
		}
		double fracao = (double) presidios / metropoles;
		System.out.printf(Locale.ROOT, "[medida] %d de %d metrópoles com presídio (%.1f%%; %d sorteadas, %.0f%% delas acharam lugar); as folgas da borda %s%n",
				presidios, metropoles, 100 * fracao, sorteadas, 100.0 * presidios / sorteadas, folgas);
		assertTrue(sorteadas >= 0.4 * metropoles && sorteadas <= 0.6 * metropoles, "o dado de 50%: " + sorteadas + " de " + metropoles);
		assertTrue(fracao >= 0.30 && fracao <= 0.60, "fora de ~50% (menos os sem lugar): " + fracao);
	}

	@Test
	void oPresidioFicaNaFranjaDaCidadeComAFrenteParaEla() {
		int conferidos = 0;
		double soma = 0;
		for (long sal : SAIS) {
			for (Sitio s : SITIOS.get(sal)) {
				Povoado c = s.cidade();
				double perto = s.distanciaAoNucleo(c.x() + 0.5, c.z() + 0.5);
				assertTrue(perto >= c.raio() + Presidios.FOLGAS[0] - 1, "dentro da cidade: " + s);
				assertTrue(perto <= c.raio() + Presidios.FOLGAS[Presidios.FOLGAS.length - 1] + 2, "longe demais da cidade: " + perto + " " + s);
				// a mistura nunca entra no chão aplainado da cidade
				assertTrue(perto - Presidios.MISTURA > c.raio() + PlantaDaMetropole.FORA_DO_CHAO, "a mistura no chão da cidade: " + s);
				// a frente (a portaria de fora) virada para a cidade: mais perto do centro que o meio do núcleo
				double[] porta = s.portaria();
				double meio = Math.hypot((s.x0() + s.x1() + 1) / 2.0 - c.x(), (s.z0() + s.z1() + 1) / 2.0 - c.z());
				assertTrue(Math.hypot(porta[0] - c.x(), porta[1] - c.z()) < meio, "a portaria de costas para a cidade: " + s);
				soma += perto - c.raio();
				conferidos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d presídios na franja: da borda da cidade até a cerca, %.0f blocos em média%n", conferidos, soma / conferidos);
		assertTrue(conferidos > 20);
	}

	@Test
	void asFolgasNuncaSaoVioladas() {
		int conferidos = 0;
		for (long sal : SAIS) {
			MundoDoPresidio w = MundoDoPresidio.de(sal);
			for (Sitio s : SITIOS.get(sal)) {
				conferir(w, s);
				conferidos++;
			}
		}
		// a prova: um núcleo posto em cima de uma rodovia é achado pela conferência
		MundoDoPresidio w = MundoDoPresidio.de(SAIS[0]);
		Sitio s = SITIOS.get(SAIS[0]).get(0);
		Trecho t = null;
		for (Trecho r : w.rodovias.povoados().trechosPerto(s.x0() - 2000, s.z0() - 2000, s.x1() + 2000, s.z1() + 2000, 0)) {
			if (!r.rua() && !r.ferrovia()) {
				t = r;
				break;
			}
		}
		int mx = (int) t.xs()[t.xs().length / 2];
		int mz = (int) t.zs()[t.zs().length / 2];
		Sitio torto = new Sitio(s.cidade(), mx - 10, mz - 10, mx + 10, mz + 10, s.frente(), s.larguraDoMiolo(), s.fundoDoMiolo(), s.andares(), s.estado(),
				s.acessos(), s.altura(), s.folga(), 0, 0, s.semente());
		assertTrue(longeDasRodovias(w, torto) < Presidios.LONGE_DA_RODOVIA, "a prova não achou a rodovia");
		System.out.println("[medida] folgas conferidas em " + conferidos + " presídios");
	}

	static double longeDasRodovias(MundoDoPresidio w, Sitio s) {
		double menor = Double.MAX_VALUE;
		for (Trecho t : w.rodovias.povoados().trechosPerto(s.x0() - 200, s.z0() - 200, s.x1() + 200, s.z1() + 200, 0)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (int i = 0; i < t.xs().length; i++) {
				menor = Math.min(menor, s.distanciaAoNucleo(t.xs()[i], t.zs()[i]));
			}
		}
		return menor;
	}

	static void conferir(MundoDoPresidio w, Sitio s) {
		int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
		assertTrue(longeDasRodovias(w, s) >= Presidios.LONGE_DA_RODOVIA, "perto de uma rodovia: " + s);
		for (Povoado o : w.rodovias.povoados().nosPerto(s.cidade().x(), s.cidade().z(), 2)) {
			double d = s.distanciaAoNucleo(o.x() + 0.5, o.z() + 0.5);
			if (!o.equals(s.cidade())) {
				assertTrue(d >= o.raio() + Presidios.LONGE_DO_POVOADO, "perto de outra cidade: " + s + " " + o);
			}
		}
		for (Ferrovias.Trilho t : w.rodovias.ferrovias().trilhosPerto(n[0] - 200, n[1] - 200, n[2] + 200, n[3] + 200, 0)) {
			for (int i = 0; i < t.trecho().xs().length; i++) {
				assertTrue(s.distanciaAoNucleo(t.trecho().xs()[i], t.trecho().zs()[i]) >= Presidios.LONGE_DO_TRILHO, "perto de um trilho: " + s);
			}
		}
		for (Aeroportos.Sitio a : w.rodovias.aeroportos().aeroportos().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0, true)) {
			assertTrue(Industrias.distancia(n, a.alcance()) >= Presidios.LONGE_DO_AEROPORTO, "perto de um aeroporto: " + s);
		}
		for (Pistas.Sitio p : w.rodovias.pistas().pistas().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, p.alcance()) >= Presidios.LONGE_DA_PISTA, "perto de uma pista de terra: " + s);
		}
		for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, q.caixa()) >= Presidios.LONGE_DA_QUEDA, "perto de uma queda: " + s);
		}
		IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
		for (Industrias.Sitio d : ind.industrias().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, d.alcance()) >= Presidios.LONGE_DO_DISTRITO, "perto de um distrito industrial: " + s);
		}
		for (Bases.Sitio b : w.rodovias.bases().bases().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, b.alcance()) >= Presidios.LONGE_DA_BASE, "perto de uma base militar: " + s);
			int[] m = {s.x0() - Presidios.MISTURA, s.z0() - Presidios.MISTURA, s.x1() + Presidios.MISTURA, s.z1() + Presidios.MISTURA};
			assertTrue(Industrias.distancia(m, new int[] {b.x0() - Bases.MISTURA, b.z0() - Bases.MISTURA, b.x1() + Bases.MISTURA, b.z1() + Bases.MISTURA}) > 0,
					"a mistura encosta numa base: " + s);
		}
		for (int[] p : IndustriasDoMundo.postosPerto(w.rodovias.povoados(), t -> w.rodovias.plantaDaRodovia(t).predios(), n[0], n[1], n[2], n[3], 200)) {
			assertTrue(Industrias.distancia(n, p) >= Presidios.LONGE_DO_POSTO, "perto de um posto: " + s);
		}
		for (Povoado r : ruinas(w, n)) {
			assertTrue(s.distanciaAoNucleo(r.x() + 0.5, r.z() + 0.5) >= r.raio() + Presidios.LONGE_DA_RUINA, "perto de uma ruína: " + s);
		}
		assertFalse(s.acessos().isEmpty(), "sem acesso: " + s);
		for (double[] a : s.acessos()) {
			double l = PlantaDoPresidio.comprimento(a);
			assertTrue(l >= Presidios.ACESSO_MINIMO && l <= Presidios.ACESSO_MAXIMO + 1e-6, "o acesso de " + l);
			assertTrue(Math.abs(a[8] - s.altura()) <= l / Presidios.RAMPA, "a rampa do acesso: " + Math.abs(a[8] - s.altura()) + " em " + l);
			// o acesso fora das cidades (o talude dele não entra no chão aplainado)
			for (Povoado o : w.rodovias.povoados().nosPerto(s.cidade().x(), s.cidade().z(), 2)) {
				for (int k = 0; k <= 2; k += 2) {
					double d = com.devilsden.ruinas.povoado.Roteador.distanciaAoSegmento(o.x(), o.z(), a[k], a[k + 1], a[k + 2], a[k + 3]);
					assertTrue(d >= o.raio() + Presidios.ACESSO_LONGE_DO_POVOADO - 1, "o acesso dentro de uma cidade: " + s);
				}
			}
			// a junção na altura do ASFALTO da rodovia (a revisão, 17/10/2026: a semente do trecho no double[] perdia os bits de baixo, o
			// trecho não era achado e a junção ficava na altura do chão cru), com a rodovia no chão ali e inteira (não um pedaço destruído)
			Trecho t = PresidiosDoMundo.trechoDaJuncao(w.rodovias.povoados(), a);
			assertTrue(t != null, "o trecho da junção não foi achado: " + s);
			assertEquals((int) Math.floor(w.rodovias.greide().altura(t, a[7])), (int) a[8], "a junção fora da altura do asfalto: " + s);
			assertTrue(Math.abs(a[8] - w.rodovias.greide().chaoEm((int) Math.floor(a[4]), (int) Math.floor(a[5]))) <= 4, "a rodovia fora do chão na junção");
			for (double e = a[7] - Presidios.LONGE_DO_LOTE; e <= a[7] + Presidios.LONGE_DO_LOTE; e += 1) {
				assertFalse(w.rodovias.desgaste().destruido(t, e), "a junção num pedaço destruído da rodovia: " + s);
			}
			// o acesso se afasta do lote: da portaria, uns 30° no mínimo; depois, o asfalto e o talude inteiros fora dele
			double l1 = Math.hypot(a[2] - a[0], a[3] - a[1]);
			for (double u = 3; u <= l; u += 0.5) {
				double[] q = pontoDoAcesso(a, u);
				double minimo = u <= l1 + 1e-9 || l1 < 0.5 ? Math.min(Presidios.SAIDA_DO_LOTE * (u - 2), Presidios.LONGE_DO_LOTE) : Presidios.LONGE_DO_LOTE;
				assertTrue(s.distanciaAoNucleo(q[0], q[1]) >= minimo - 1, "o acesso rente ao lote: " + s + " a " + u + " da portaria");
			}
			// a junção na rodovia, longe dos bloqueios militares (as entradas das metrópoles e os acessos das bases)
			for (BloqueiosMilitares.Bloqueio b : w.rodovias.bases().bloqueiosPerto((int) Math.floor(a[4]) - 2, (int) Math.floor(a[5]) - 2,
					(int) Math.floor(a[4]) + 2, (int) Math.floor(a[5]) + 2, 40)) {
				int[] c = b.caixa();
				assertTrue(Industrias.distancia(c[0], c[1], c[2], c[3], a[4], a[5]) >= Presidios.ACESSO_LONGE_DO_BLOQUEIO, "a junção num bloqueio militar: " + s);
			}
		}
	}

	/** O ponto do acesso {px, pz, kx, kz, jx, jz, ...} a 'u' blocos da portaria (a saída reta e depois a reta até a junção). */
	static double[] pontoDoAcesso(double[] a, double u) {
		double l1 = Math.hypot(a[2] - a[0], a[3] - a[1]);
		if (u <= l1 && l1 > 1e-9) {
			return new double[] {a[0] + (a[2] - a[0]) * u / l1, a[1] + (a[3] - a[1]) * u / l1};
		}
		double l2 = Math.hypot(a[4] - a[2], a[5] - a[3]);
		double v = Math.min(1, (u - l1) / l2);
		return new double[] {a[2] + (a[4] - a[2]) * v, a[3] + (a[5] - a[3]) * v};
	}

	static List<Povoado> ruinas(MundoDoPresidio w, int[] n) {
		List<Povoado> l = new ArrayList<>();
		int cel = Povoados.CELULA_RUINA;
		for (int cx = Math.floorDiv(n[0] - 200, cel); cx <= Math.floorDiv(n[2] + 200, cel); cx++) {
			for (int cz = Math.floorDiv(n[1] - 200, cel); cz <= Math.floorDiv(n[3] + 200, cel); cz++) {
				Povoado r = w.rodovias.povoados().ruinaDaCelula(cx, cz);
				if (r != null) {
					l.add(r);
				}
			}
		}
		return l;
	}

	@Test
	void oAcessoEscolhidoNaoCortaOutroPresidioNemBaseNemDistrito() {
		int acessos = 0;
		int comCurva = 0;
		double soma = 0;
		int rampaMaior = 0;
		for (long sal : SAIS) {
			MundoDoPresidio w = MundoDoPresidio.de(sal);
			IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
			for (PlantaDoPresidio p : w.plantas()) {
				double[] a = p.acesso();
				assertTrue(a != null, "o presídio sem acesso: " + p);
				acessos++;
				soma += PlantaDoPresidio.comprimento(a);
				comCurva += Math.hypot(a[2] - a[0], a[3] - a[1]) > 0.5 ? 1 : 0;
				rampaMaior = Math.max(rampaMaior, Math.abs(p.alturaDaJuncao() - p.altura()));
				int[] c = {(int) Math.floor(Math.min(a[0], Math.min(a[2], a[4]))), (int) Math.floor(Math.min(a[1], Math.min(a[3], a[5]))),
						(int) Math.ceil(Math.max(a[0], Math.max(a[2], a[4]))), (int) Math.ceil(Math.max(a[1], Math.max(a[3], a[5])))};
				for (Sitio o : w.mundo.presidios().sitiosPerto(c[0], c[1], c[2], c[3], 16)) {
					if (o.cidade().semente() != p.cidade().semente()) {
						assertFalse(PlantaDoPresidio.cruza(a, new int[] {o.x0(), o.z0(), o.x1(), o.z1()}, 1), "o acesso corta outro presídio");
					}
				}
				for (Bases.Sitio b : w.rodovias.bases().bases().sitiosPerto(c[0], c[1], c[2], c[3], 16)) {
					assertFalse(PlantaDoPresidio.cruza(a, new int[] {b.x0(), b.z0(), b.x1(), b.z1()}, 8), "o acesso corta uma base");
				}
				for (Industrias.Sitio d : ind.industrias().sitiosPerto(c[0], c[1], c[2], c[3], 16)) {
					assertFalse(PlantaDoPresidio.cruza(a, new int[] {d.x0(), d.z0(), d.x1(), d.z1()}, 8), "o acesso corta um distrito");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acessos (%d com a saída reta e a curva), %.0f blocos em média; a maior rampa, %d blocos%n", acessos,
				comCurva, soma / Math.max(1, acessos), rampaMaior);
		assertTrue(acessos > 20);
	}

	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		MundoDoPresidio w = MundoDoPresidio.novo(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles);
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			Sitio s = w.mundo.presidios().sitio(m);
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
	 * Os aeroportos, as pistas de terra, as quedas, os distritos industriais, as bases militares, os bloqueios militares, os bloqueios
	 * policiais, os postos e a planta das metrópoles saem iguais num mundo com os presídios calculados ANTES e num mundo sem presídio
	 * calculado: ninguém lê os presídios.
	 */
	@Test
	void oRestoSaiIgualComOuSemOsPresidios() {
		long sal = SAIS[1];
		MundoDoPresidio com = MundoDoPresidio.novo(sal);
		for (Povoado m : com.metropoles) {
			com.mundo.planta(m);
		}
		MundoDoPresidio sem = MundoDoPresidio.novo(sal);
		List<String> a = retrato(com);
		List<String> b = retrato(sem);
		System.out.printf(Locale.ROOT, "[medida] o retrato do resto (os aeroportos, as pistas, as quedas, os distritos, as bases, os bloqueios militares e "
				+ "policiais, os postos, as plantas das cidades): %d linhas, iguais com e sem os presídios%n", a.size());
		assertTrue(a.size() > 50);
		assertEquals(a, b);
	}

	private static List<String> retrato(MundoDoPresidio w) {
		List<String> r = new ArrayList<>();
		IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
		for (Povoado m : w.metropoles) {
			Industrias.Sitio d = ind.industrias().sitio(m);
			r.add("distrito " + (d == null ? "-" : d.assinatura()));
			r.add("aeroporto " + w.rodovias.aeroportos().aeroportos().sitio(m));
			Bases.Sitio b = w.rodovias.bases().bases().sitio(m);
			r.add("base " + (b == null ? "-" : b.assinatura()));
			for (BloqueiosMilitares.Bloqueio bm : w.rodovias.bases().bloqueios(m).lista()) {
				r.add("bloqueio militar " + bm.x() + "," + bm.z() + " " + bm.estacao() + " " + bm.pecas().size() + " " + bm.veiculos().size());
			}
			int x0 = m.x() - 2000;
			int z0 = m.z() - 2000;
			for (Pistas.Sitio p : w.rodovias.pistas().pistas().sitiosPerto(x0, z0, x0 + 4000, z0 + 4000, 0)) {
				r.add("pista " + p.assinatura());
			}
			for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(x0, z0, x0 + 4000, z0 + 4000, 0)) {
				r.add("queda " + java.util.Arrays.toString(q.caixa()));
			}
		}
		// as plantas e os bloqueios policiais de algumas metrópoles (a planta inteira da cidade: só as 6 primeiras)
		for (Povoado m : w.metropoles.subList(0, Math.min(6, w.metropoles.size()))) {
			r.add("planta " + Long.toHexString(HashDeAntes.daPlanta(w.rodovias.plantaDaMetropole(m))));
			for (Bloqueios.Bloqueio b : w.rodovias.bloqueios(m).lista()) {
				r.add("polícia " + b.x() + "," + b.z() + " " + b.estacao() + " " + b.veiculos());
			}
		}
		for (Sitio s : SITIOS.get(w.sal)) {
			int[] a = s.alcance();
			for (int[] p : IndustriasDoMundo.postosPerto(w.rodovias.povoados(), t -> w.rodovias.plantaDaRodovia(t).predios(), a[0], a[1], a[2], a[3], 300)) {
				r.add("posto " + java.util.Arrays.toString(p));
			}
		}
		return r;
	}

	/**
	 * A CIDADE VOLTA À PLANTA DE ANTES: com o M4A3 ligado (o presídio e os bloqueios), a planta de cada metrópole (os prédios, as explosões,
	 * as ruas, as reservas, o metrô) é a mesma do mundo sem o M4A3; nenhum PRESIDIO dentro dela; e as metrópoles que sortearam o presídio (as
	 * que antes o tinham num quarteirão) também.
	 */
	@Test
	void aCidadeVoltaAPlantaDeAntes() {
		long sal = SAIS[0];
		MundoDoPresidio com = MundoDoPresidio.de(sal);
		MundoDoPresidio sem = MundoDoPresidio.semM4A3(sal);
		int conferidas = 0;
		int sorteadas = 0;
		for (Povoado m : com.metropoles.subList(0, Math.min(12, com.metropoles.size()))) {
			PlantaDaMetropole a = com.rodovias.plantaDaMetropole(m);
			PlantaDaMetropole b = sem.rodovias.plantaDaMetropole(m);
			assertEquals(HashDeAntes.daPlanta(b), HashDeAntes.daPlanta(a), "a planta da cidade mudou com o presídio fora dela");
			for (Predio p : a.predios()) {
				assertTrue(p.tipo() != Predio.Tipo.PRESIDIO, "um presídio dentro da cidade");
			}
			sorteadas += Presidios.sorteada(com.rodovias.povoados(), m) ? 1 : 0;
			conferidas++;
		}
		// e o mundo sem o M4A3 não tem presídio nenhum (o plantasPerto não o entrega)
		assertTrue(sem.mundo.perto(-100000, -100000, 100000, 100000, 0).isEmpty());
		System.out.printf(Locale.ROOT, "[medida] %d cidades com a planta de antes (%d sortearam o presídio, agora fora delas)%n", conferidas, sorteadas);
		assertTrue(sorteadas > 0);
	}

	/** O plantasPerto entrega o presídio (o prédio do sítio inteiro), e nenhum outro prédio de outra planta encosta no lote dele. */
	@Test
	void oPlantasPertoEntregaOPresidioSozinhoNoLote() {
		MundoDoPresidio w = MundoDoPresidio.de(SAIS[0]);
		int conferidos = 0;
		for (PlantaDoPresidio p : w.plantas()) {
			Predio pr = p.predio();
			List<Planta> perto = w.rodovias.plantasPerto(pr.x0(), pr.z0(), pr.x1(), pr.z1());
			boolean achou = false;
			for (Planta pl : perto) {
				for (Predio o : pl.predios()) {
					if (o.semente() == pr.semente()) {
						achou = true;
					} else {
						assertFalse(o.encosta(pr.x0(), pr.z0(), pr.x1(), pr.z1(), 2), "um prédio de outra planta no lote do presídio: " + o);
					}
				}
			}
			assertTrue(achou, "o plantasPerto não entregou o presídio");
			assertEquals(Predio.Tipo.PRESIDIO, pr.tipo());
			assertEquals(p.altura(), pr.piso());
			conferidos++;
			if (conferidos >= 15) {
				break;
			}
		}
		assertTrue(conferidos >= 10);
	}

	/** O chão do presídio só mexe no alcance dele, e o alcance fica fora das cidades (o círculo + o chão aplainado). */
	@Test
	void oChaoSoMexeNoAlcanceLongeDasCidades() {
		MundoDoPresidio w = MundoDoPresidio.de(SAIS[0]);
		int colunas = 0;
		int plantas = 0;
		for (PlantaDoPresidio p : w.plantas()) {
			plantas++;
			int[] a = p.alcance();
			for (int x = a[0] - 8; x <= a[2] + 8; x += 2) {
				for (int z = a[1] - 8; z <= a[3] + 8; z += 2) {
					int natural = RelevoDeMentira.chao(x, z);
					boolean dentro = x >= a[0] && x <= a[2] && z >= a[1] && z <= a[3];
					if (!dentro) {
						assertEquals(PlantaDoPresidio.Chao.FORA, p.chao(x, z));
						assertEquals(natural, p.alvo(x, z, natural));
					} else if (p.chao(x, z) != PlantaDoPresidio.Chao.FORA) {
						colunas++;
						for (Povoado o : w.rodovias.povoados().nosPerto(x, z, 1)) {
							assertTrue(o.distancia(x, z) > o.raio() + PlantaDaMetropole.FORA_DO_CHAO, "o chão do presídio dentro de uma cidade");
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chão de %d presídios: %d colunas mexidas (de 2 em 2), todas no alcance e fora das cidades%n", plantas, colunas);
		assertTrue(colunas > 0);
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> vistos = new HashSet<>();
		for (long[] c : Presidios.CANAIS) {
			assertTrue(vistos.add(c[0] + ":" + c[1]), "repetido: " + c[1]);
			assertTrue(c[1] >= 1700 && c[1] <= 1709, "fora da faixa: " + c[1]);
		}
		for (long[][] outra : new long[][][] {Bases.CANAIS, BloqueiosMilitares.CANAIS, Industrias.CANAIS, Pistas.CANAIS, Aeroportos.CANAIS, Ferrovias.CANAIS,
				Terminais.CANAIS, Estacoes.CANAIS}) {
			for (long[] c : outra) {
				assertFalse(vistos.contains(c[0] + ":" + c[1]), "o canal " + c[1] + " já é de outra conta");
			}
		}
		assertTrue(Presidios.SAL_PRESIDIO != Bloqueios.SAL && Presidios.SAL_PRESIDIO != Bases.SAL_BASE && Presidios.SAL_PRESIDIO != Industrias.SAL_INDUSTRIA);
	}
}
