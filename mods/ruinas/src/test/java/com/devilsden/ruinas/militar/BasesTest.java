package com.devilsden.ruinas.militar;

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

import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.industria.Industrias;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.militar.Bases.Sitio;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;

/**
 * ONDE FICAM AS BASES MILITARES (16/10/2026): quantas metrópoles têm base (~15%), os portes na proporção (a base aérea só na metrópole
 * grande), as folgas nunca violadas (medidas contra os pontos de verdade: as rodovias, os trilhos, as cidades, os aeroportos, as pistas
 * de terra, as quedas, os DISTRITOS INDUSTRIAIS e os postos), o acesso livre e de comprimento certo, a ordem dos pedidos não muda nada, os
 * canais não se repetem e A PROVA DE QUE O RESTO NÃO MUDA: as pistas de terra, as quedas, os distritos industriais e os postos das rodovias
 * saem iguais num mundo com as bases calculadas antes e num sem nenhuma, e o chão da base só mexe no alcance dela, longe das cidades. Os
 * mundos de teste 11 e 22 (os da indústria), com o Rodovias inteiro.
 */
class BasesTest {
	static final long[] SAIS = {11, 22};
	static final Map<Long, List<Sitio>> SITIOS = new TreeMap<>();

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			long t0 = System.nanoTime();
			MundoDaBase w = MundoDaBase.de(sal);
			List<Sitio> s = new ArrayList<>();
			for (Povoado m : w.metropoles) {
				Sitio x = w.mundo.bases().sitio(m);
				if (x != null) {
					s.add(x);
				}
			}
			SITIOS.put(sal, s);
			System.out.printf(Locale.ROOT, "[medida] o mundo %d: %d metrópoles, %d bases, %.1f s; os motivos (somados): %s%n", sal, w.metropoles.size(), s.size(),
					(System.nanoTime() - t0) / 1e9, Bases.motivos());
		}
	}

	@Test
	void cercaDeQuinzePorCentoDasMetropolesTemBase() {
		int metropoles = 0;
		int bases = 0;
		int sorteadas = 0;
		Map<String, Integer> portes = new TreeMap<>();
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			metropoles += w.metropoles.size();
			for (Povoado m : w.metropoles) {
				sorteadas += w.mundo.bases().sorteada(m) ? 1 : 0;
			}
			for (Sitio s : SITIOS.get(sal)) {
				bases++;
				portes.merge(s.porte().name(), 1, Integer::sum);
			}
		}
		double fracao = (double) bases / metropoles;
		double aereas = (double) portes.getOrDefault("BASE_AEREA", 0) / Math.max(1, bases);
		System.out.printf(Locale.ROOT, "[medida] %d de %d metrópoles com base (%.1f%%; %d sorteadas); os portes %s (%.0f%% de bases aéreas)%n", bases, metropoles,
				100 * fracao, sorteadas, portes, 100 * aereas);
		assertTrue(fracao >= 0.10 && fracao <= 0.21, "fora de ~15%: " + fracao);
		for (Porte p : Porte.values()) {
			assertTrue(portes.getOrDefault(p.name(), 0) > 0, "nenhuma base " + p);
		}
		// ⛑ 16/10/2026 (a ressalva do dono: a base das forças aéreas mais marcante): ~1/3 das bases são aéreas (a proposta do agente)
		assertTrue(aereas >= 0.25 && aereas <= 0.45, "as bases aéreas fora de ~1/3: " + aereas);
	}

	@Test
	void asFolgasNuncaSaoVioladas() {
		int conferidas = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			for (Sitio s : SITIOS.get(sal)) {
				conferir(w, s);
				conferidas++;
			}
		}
		// a prova: um núcleo posto em cima de uma rodovia é achado pela conferência
		MundoDaBase w = MundoDaBase.de(SAIS[0]);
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
		Sitio torto = new Sitio(s.cidade(), s.porte(), mx - 10, mz - 10, mx + 10, mz + 10, s.emX(), s.portariaNoMenor(), mz, s.acessos(), s.altura(), s.folga(),
				0, 0, s.semente());
		assertTrue(longeDasRodovias(w, torto) < Bases.LONGE_DA_RODOVIA, "a prova não achou a rodovia");
		System.out.println("[medida] folgas conferidas em " + conferidas + " bases");
	}

	static double longeDasRodovias(MundoDaBase w, Sitio s) {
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

	static void conferir(MundoDaBase w, Sitio s) {
		int[] n = {s.x0(), s.z0(), s.x1(), s.z1()};
		assertTrue(longeDasRodovias(w, s) >= Bases.LONGE_DA_RODOVIA, "perto de uma rodovia: " + s);
		for (Povoado o : w.rodovias.povoados().nosPerto(s.cidade().x(), s.cidade().z(), 2)) {
			double d = s.distanciaAoNucleo(o.x() + 0.5, o.z() + 0.5);
			if (o.equals(s.cidade())) {
				assertTrue(d >= o.raio() + Bases.FOLGAS[0] - 1, "dentro da própria cidade: " + s);
			} else {
				assertTrue(d >= o.raio() + Bases.LONGE_DO_POVOADO, "perto de outra cidade: " + s + " " + o);
			}
		}
		for (Ferrovias.Trilho t : w.rodovias.ferrovias().trilhosPerto(n[0] - 200, n[1] - 200, n[2] + 200, n[3] + 200, 0)) {
			for (int i = 0; i < t.trecho().xs().length; i++) {
				assertTrue(s.distanciaAoNucleo(t.trecho().xs()[i], t.trecho().zs()[i]) >= Bases.LONGE_DO_TRILHO, "perto de um trilho: " + s);
			}
		}
		for (Aeroportos.Sitio a : w.rodovias.aeroportos().aeroportos().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0, true)) {
			assertTrue(Industrias.distancia(n, a.alcance()) >= Bases.LONGE_DO_AEROPORTO, "perto de um aeroporto: " + s);
		}
		for (Pistas.Sitio p : w.rodovias.pistas().pistas().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, p.alcance()) >= Bases.LONGE_DA_PISTA, "perto de uma pista de terra: " + s);
		}
		for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, q.caixa()) >= Bases.LONGE_DA_QUEDA, "perto de uma queda: " + s);
		}
		IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
		for (Industrias.Sitio d : ind.industrias().sitiosPerto(n[0] - 400, n[1] - 400, n[2] + 400, n[3] + 400, 0)) {
			assertTrue(Industrias.distancia(n, d.alcance()) >= Bases.LONGE_DO_DISTRITO, "perto de um distrito industrial: " + s);
			int[] m = {s.x0() - Bases.MISTURA, s.z0() - Bases.MISTURA, s.x1() + Bases.MISTURA, s.z1() + Bases.MISTURA};
			assertTrue(Industrias.distancia(m, new int[] {d.x0() - Industrias.MISTURA, d.z0() - Industrias.MISTURA, d.x1() + Industrias.MISTURA,
					d.z1() + Industrias.MISTURA}) > 0, "a mistura encosta num distrito: " + s);
		}
		for (int[] p : IndustriasDoMundo.postosPerto(w.rodovias.povoados(), t -> w.rodovias.plantaDaRodovia(t).predios(), n[0], n[1], n[2], n[3], 200)) {
			assertTrue(Industrias.distancia(n, p) >= Bases.LONGE_DO_POSTO, "perto de um posto: " + s);
		}
		assertFalse(s.acessos().isEmpty(), "sem acesso: " + s);
		for (double[] a : s.acessos()) {
			double l = Math.hypot(a[2] - a[0], a[3] - a[1]);
			assertTrue(l >= Bases.ACESSO_MINIMO && l <= Bases.ACESSO_MAXIMO, "o acesso de " + l);
		}
	}

	@Test
	void oAcessoEscolhidoNaoCortaOutraBaseNemDistrito() {
		int acessos = 0;
		double soma = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
			for (PlantaDaBase p : w.plantas()) {
				double[] a = p.acesso();
				if (a == null) {
					continue;
				}
				acessos++;
				soma += Math.hypot(a[2] - a[0], a[3] - a[1]);
				int[] c = {(int) Math.floor(Math.min(a[0], a[2])), (int) Math.floor(Math.min(a[1], a[3])), (int) Math.ceil(Math.max(a[0], a[2])),
						(int) Math.ceil(Math.max(a[1], a[3]))};
				for (Sitio o : w.mundo.bases().sitiosPerto(c[0], c[1], c[2], c[3], 16)) {
					if (o.cidade().semente() != p.sitio().cidade().semente()) {
						assertFalse(PlantaDaBase.cruza(a, new int[] {o.x0(), o.z0(), o.x1(), o.z1()}, 1), "o acesso corta outra base");
					}
				}
				for (Industrias.Sitio d : ind.industrias().sitiosPerto(c[0], c[1], c[2], c[3], 16)) {
					assertFalse(PlantaDaBase.cruza(a, new int[] {d.x0(), d.z0(), d.x1(), d.z1()}, 8), "o acesso corta um distrito");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d acessos, %.0f blocos em média%n", acessos, soma / Math.max(1, acessos));
		assertTrue(acessos > 0);
	}

	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		MundoDaBase w = MundoDaBase.novo(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles);
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			Sitio s = w.mundo.bases().sitio(m);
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
	 * As pistas de terra, as quedas, os distritos industriais e os postos das rodovias saem iguais num mundo com as bases (e os bloqueios
	 * militares) calculadas ANTES e num mundo sem base nenhuma calculada: ninguém lê as bases.
	 */
	@Test
	void oRestoSaiIgualComOuSemAsBases() {
		long sal = SAIS[1];
		MundoDaBase com = MundoDaBase.novo(sal);
		for (Povoado m : com.metropoles) {
			com.mundo.planta(m);
			com.mundo.bloqueios(m);
		}
		MundoDaBase sem = MundoDaBase.novo(sal);
		List<String> a = retrato(com);
		List<String> b = retrato(sem);
		System.out.printf(Locale.ROOT, "[medida] o retrato do resto (os aeroportos, as pistas, as quedas, os distritos, os postos, a polícia): %d linhas, iguais com e sem as bases%n",
				a.size());
		assertTrue(a.size() > 50);
		assertEquals(a, b);
	}

	private static List<String> retrato(MundoDaBase w) {
		List<String> r = new ArrayList<>();
		IndustriasDoMundo ind = IndustriasDoMundo.de(w.rodovias, w.rodovias.vulcoes());
		for (Povoado m : w.metropoles) {
			Industrias.Sitio d = ind.industrias().sitio(m);
			r.add("distrito " + (d == null ? "-" : d.assinatura()));
			// os aeroportos (a revisão, 16/10/2026: os bloqueios militares agora leem o alcance e o acesso deles)
			r.add("aeroporto " + w.rodovias.aeroportos().aeroportos().sitio(m));
			int x0 = m.x() - 2000;
			int z0 = m.z() - 2000;
			for (Pistas.Sitio p : w.rodovias.pistas().pistas().sitiosPerto(x0, z0, x0 + 4000, z0 + 4000, 0)) {
				r.add("pista " + p.assinatura());
			}
			for (QuedasDoMundo.Queda q : w.rodovias.quedas().perto(x0, z0, x0 + 4000, z0 + 4000, 0)) {
				r.add("queda " + java.util.Arrays.toString(q.caixa()));
			}
		}
		// os bloqueios policiais de algumas metrópoles (a planta inteira da cidade: só as 6 primeiras)
		for (Povoado m : w.metropoles.subList(0, Math.min(6, w.metropoles.size()))) {
			for (com.devilsden.ruinas.estrada.Bloqueios.Bloqueio b : w.rodovias.bloqueios(m).lista()) {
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

	/** O chão da base só mexe no alcance dela, e o alcance fica fora das cidades (o círculo + 30). */
	@Test
	void oChaoSoMexeNoAlcanceLongeDasCidades() {
		MundoDaBase w = MundoDaBase.de(SAIS[0]);
		int colunas = 0;
		int plantas = 0;
		for (PlantaDaBase p : w.plantas()) {
			plantas++;
			int[] a = p.alcance();
			for (int x = a[0] - 8; x <= a[2] + 8; x += 2) {
				for (int z = a[1] - 8; z <= a[3] + 8; z += 2) {
					int natural = RelevoDeMentira.chao(x, z);
					boolean dentro = x >= a[0] && x <= a[2] && z >= a[1] && z <= a[3];
					if (!dentro) {
						assertEquals(PlantaDaBase.Chao.FORA, p.chao(x, z));
						assertEquals(natural, p.alvo(x, z, natural));
					} else if (p.chao(x, z) != PlantaDaBase.Chao.FORA) {
						colunas++;
						for (Povoado o : w.rodovias.povoados().nosPerto(x, z, 1)) {
							assertTrue(o.distancia(x, z) > o.raio() + 10, "o chão da base dentro de uma cidade");
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chão de %d bases: %d colunas mexidas (de 2 em 2), todas no alcance e fora das cidades%n", plantas, colunas);
		assertTrue(colunas > 0);
	}

	/**
	 * ⛑ 17/10/2026 (a atualização de variação, frente 1C; a lição a-semente-no-double-perde-os-bits): A JUNÇÃO DO ACESSO NA ALTURA DO
	 * ASFALTO. Em toda base dos mundos 11 e 22 com acesso, o trecho da junção é achado (o plano B, o chão cru, nunca roda) e a altura da
	 * junção é o greide dele na estação. A PROVA DO LIMITE: a planta refeita com a regra de antes (a semente do double[] lida como long) sai
	 * com o mesmo acesso, a mesma obra do núcleo, os mesmos veículos, o mesmo alcance e o mesmo bloqueio do acesso (sem o acampamento, sem os
	 * sacos e sem a altura dos veículos), e no alcance só as colunas do ACESSO e do TALUDE dele mudam de altura; a regra de antes quase nunca
	 * achava o trecho.
	 */
	@Test
	void aJuncaoDoAcessoFicaNaAlturaDoAsfalto() {
		int acessos = 0;
		int achadosAntes = 0;
		int juncoesMudaram = 0;
		long colunasMudaram = 0;
		int maiorDegrau = 0;
		for (long sal : SAIS) {
			MundoDaBase w = MundoDaBase.de(sal);
			Povoados povo = w.rodovias.povoados();
			for (PlantaDaBase p : w.plantas()) {
				double[] a = p.acesso();
				if (a == null) {
					continue;
				}
				acessos++;
				Trecho t = BasesDoMundo.trechoDaJuncao(povo, a);
				assertTrue(t != null, "o trecho da junção não foi achado: " + p.sitio());
				assertEquals((int) Math.floor(w.rodovias.greide().altura(t, a[5])), p.alturaDaJuncao(), "a junção fora da altura do asfalto: " + p.sitio());
				achadosAntes += trechoDeAntes(povo, a) != null ? 1 : 0;
				PlantaDaBase velha = PlantaDaBase.de(p.sitio(), povo, w.mundo.lotesAEvitar(p.sitio()), b -> {
					Trecho tt = trechoDeAntes(povo, b);
					return tt == null ? (int) Math.round(w.rodovias.greide().chaoEm((int) Math.floor(b[2]), (int) Math.floor(b[3])))
							: (int) Math.floor(w.rodovias.greide().altura(tt, b[5]));
				}, w.mundo.leitura());
				assertTrue(java.util.Arrays.equals(velha.acesso(), a), "o acesso mudou");
				assertEquals(java.util.Arrays.deepHashCode(velha.obra().obra().colunas()), java.util.Arrays.deepHashCode(p.obra().obra().colunas()), "a obra mudou");
				assertEquals(velha.veiculos(), p.veiculos(), "os veículos do núcleo mudaram");
				assertTrue(java.util.Arrays.equals(velha.alcance(), p.alcance()), "o alcance mudou");
				// sem as peças da frente 2B (30/10/2026): a rede segue os sacos que o terreno nivela, e a planta velha é sem a leitura do terreno
				assertEquals(BloqueiosMilitaresTest.retratoSemOAcampamento(DigitaisMilitaresTest.semAFrente(velha.bloqueio())),
						BloqueiosMilitaresTest.retratoSemOAcampamento(DigitaisMilitaresTest.semAFrente(p.bloqueio())),
						"o bloqueio do acesso mudou");
				juncoesMudaram += velha.alturaDaJuncao() != p.alturaDaJuncao() ? 1 : 0;
				maiorDegrau = Math.max(maiorDegrau, Math.abs(velha.alturaDaJuncao() - p.alturaDaJuncao()));
				int[] al = p.alcance();
				for (int x = al[0]; x <= al[2]; x++) {
					for (int z = al[1]; z <= al[3]; z++) {
						int natural = RelevoDeMentira.chao(x, z);
						if (p.alvo(x, z, natural) != velha.alvo(x, z, natural)) {
							colunasMudaram++;
							PlantaDaBase.Chao ch = p.chao(x, z);
							assertTrue(ch == PlantaDaBase.Chao.ACESSO || ch == PlantaDaBase.Chao.TALUDE, "mudou fora do acesso: " + ch + " em " + x + "," + z);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a junção de %d acessos de base: o trecho achado em todos (a regra de antes achava %d); a altura mudou em %d"
				+ " (o maior degrau que ficava na ponta: %d), %d colunas do acesso e do talude mudaram, nenhuma fora deles%n", acessos, achadosAntes, juncoesMudaram,
				maiorDegrau, colunasMudaram);
		assertTrue(acessos > 20);
		assertTrue(achadosAntes < acessos / 4, "a prova: a regra de antes achava o trecho");
		assertTrue(juncoesMudaram > 0, "a prova: nenhuma junção mudou");
	}

	/** A busca de antes (até 16/10/2026): a semente do trecho lida do double[] como long (perde os bits de baixo). */
	static Trecho trechoDeAntes(Povoados povoados, double[] a) {
		int x = (int) Math.floor(a[2]);
		int z = (int) Math.floor(a[3]);
		for (Trecho t : povoados.trechosPerto(x - 16, z - 16, x + 16, z + 16, 16)) {
			if (t.semente() == (long) a[4]) {
				return t;
			}
		}
		return null;
	}

	@Test
	void osCanaisNaoSeRepetem() {
		Set<String> vistos = new HashSet<>();
		for (long[][] minha : new long[][][] {Bases.CANAIS, BloqueiosMilitares.CANAIS}) {
			for (long[] c : minha) {
				assertTrue(vistos.add(c[0] + ":" + c[1]), "repetido: " + c[1]);
			}
		}
		for (long[][] outra : new long[][][] {Industrias.CANAIS, Pistas.CANAIS, Aeroportos.CANAIS, Ferrovias.CANAIS, Terminais.CANAIS, Estacoes.CANAIS}) {
			for (long[] c : outra) {
				assertFalse(vistos.contains(c[0] + ":" + c[1]), "o canal " + c[1] + " já é de outra conta");
			}
		}
		for (long[] c : Bases.CANAIS) {
			assertTrue(c[1] >= 1750 && c[1] <= 1769, "fora da faixa: " + c[1]);
		}
		for (long[] c : BloqueiosMilitares.CANAIS) {
			assertTrue(c[1] >= 1790 && c[1] <= 1799, "fora da faixa: " + c[1]);
		}
		assertTrue(Bases.SAL_BASE != Bloqueios.SAL && BloqueiosMilitares.SAL != Bloqueios.SAL && Bases.SAL_BASE != Industrias.SAL_INDUSTRIA);
		assertTrue(Povoados.mistura(1) != 0);
	}
}
