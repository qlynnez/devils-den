package com.devilsden.ruinas.industria;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.industria.Industrias.LoteLocal;
import com.devilsden.ruinas.industria.Industrias.Sitio;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Estacoes;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Terminais;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * ONDE FICAM OS DISTRITOS INDUSTRIAIS (M4A5, 16/10/2026): a chance (só a metrópole), quantas metrópoles ficam com distrito (~35%), as
 * folgas nunca violadas (medidas contra os pontos de verdade das rodovias, dos trilhos, das cidades, das ruínas, dos aeroportos, das pistas
 * de terra e das quedas: não pela conta do código), o acesso livre, o desenho (de 2 a 5 plantas, nenhum vizinho igual, os lotes na rua,
 * sem se sobrepor), a ordem dos pedidos não muda nada, os canais não se repetem e A PROVA DE QUE O RESTO NÃO MUDA: as pistas de terra e as
 * quedas de avião de um mundo saem iguais com e sem os distritos calculados antes, e o chão do distrito só mexe no alcance dele, longe das
 * cidades. Os mundos são os do QuedasDoMundoTest (11 e 22), no chão de relevo.
 */
class IndustriasTest {
	private static final long[] SAIS = {11, 22};
	static final List<MundoDaIndustria> MUNDOS = new ArrayList<>();
	static final Map<Long, List<Sitio>> SITIOS = new TreeMap<>();
	static final Map<Long, Integer> METROPOLES = new TreeMap<>();

	@BeforeAll
	static void medir() {
		for (long sal : SAIS) {
			long inicio = System.nanoTime();
			MundoDaIndustria w = new MundoDaIndustria(sal);
			List<Sitio> sitios = new ArrayList<>();
			int metropoles = 0;
			for (Povoado m : w.metropoles()) {
				metropoles++;
				Sitio s = w.industrias.sitio(m);
				if (s != null) {
					sitios.add(s);
				}
			}
			MUNDOS.add(w);
			SITIOS.put(sal, sitios);
			METROPOLES.put(sal, metropoles);
			System.out.printf(Locale.ROOT, "[medida] mundo %d: %d metrópoles, %d distritos (%.0f%%), %.1f s%n", sal, metropoles, sitios.size(),
					100.0 * sitios.size() / metropoles, (System.nanoTime() - inicio) / 1e9);
		}
		System.out.println("[medida] os motivos (os dois mundos): " + Industrias.motivos());
	}

	@AfterAll
	static void soltar() {
		MUNDOS.clear();
		SITIOS.clear();
	}

	static boolean dentroDe3Sigma(int contados, int n, double p) {
		double sigma = Math.sqrt(p * (1 - p) / n);
		return Math.abs((double) contados / n - p) <= 3 * sigma + 1e-9;
	}

	// =============================================================================================== quem tem
	@Test
	void soAMetropoleSorteiaPertoDaChance() {
		int metropoles = 0;
		int sorteadas = 0;
		int outras = 0;
		for (long sal = 1; sal <= 6; sal++) {
			Povoados povo = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> false);
			Industrias ind = new Industrias(povo, null, null, Ferrovias.SEM_VULCOES, (x, z) -> 64, Industrias.NADA, Industrias.NADA);
			for (int cx = 0; cx < MundoDaIndustria.LADO / Povoados.CELULA_VILA; cx++) {
				for (int cz = 0; cz < MundoDaIndustria.LADO / Povoados.CELULA_VILA; cz++) {
					Povoado c = povo.noDaCelula(cx, cz);
					if (c == null) {
						continue;
					}
					if (c.tipo() == Povoados.Tipo.METROPOLE) {
						metropoles++;
						sorteadas += ind.sorteada(c) ? 1 : 0;
					} else {
						outras += ind.sorteada(c) ? 1 : 0;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] quem tem (6 mundos, só a chance): %d de %d metrópoles (%.1f%%; a chance %.0f%%)%n", sorteadas, metropoles,
				100.0 * sorteadas / metropoles, 100 * Industrias.CHANCE);
		assertTrue(metropoles > 300, "metrópoles: " + metropoles);
		assertEquals(0, outras, "só a metrópole tem distrito");
		assertTrue(dentroDe3Sigma(sorteadas, metropoles, Industrias.CHANCE));
		assertFalse(dentroDe3Sigma(sorteadas, metropoles, Industrias.CHANCE + 0.08), "a prova: a chance 8 pontos acima reprova");
	}

	@Test
	void cercaDeUmTercoDasMetropolesTemDistrito() {
		int total = 0;
		int com = 0;
		for (long sal : SAIS) {
			total += METROPOLES.get(sal);
			com += SITIOS.get(sal).size();
			assertTrue(SITIOS.get(sal).size() >= 20, "o mundo " + sal + " tem " + SITIOS.get(sal).size() + " distritos");
		}
		double f = (double) com / total;
		System.out.printf(Locale.ROOT, "[medida] com distrito: %d de %d metrópoles (%.1f%%)%n", com, total, 100 * f);
		assertTrue(f > 0.25 && f < 0.45, "a fração com distrito: " + f);
	}

	// ============================================================================================ as folgas
	@Test
	void asFolgasNuncaSaoVioladas() {
		int conferidos = 0;
		for (MundoDaIndustria w : MUNDOS) {
			for (Sitio s : SITIOS.get(w.sal)) {
				conferir(w, s, 0);
				conferidos++;
			}
		}
		assertTrue(conferidos > 40);
		// a prova: o mesmo sítio, cobrando 200 blocos a mais de folga da rodovia, reprova em algum
		boolean reprovou = false;
		for (Sitio s : SITIOS.get(SAIS[0])) {
			try {
				conferir(MUNDOS.get(0), s, 200);
			} catch (AssertionError e) {
				reprovou = true;
				break;
			}
		}
		assertTrue(reprovou, "a prova das folgas não reprovou");
	}

	private static void conferir(MundoDaIndustria w, Sitio s, double maisDaRodovia) {
		int r = 2000;
		int x0 = s.x0() - r;
		int z0 = s.z0() - r;
		int x1 = s.x1() + r;
		int z1 = s.z1() + r;
		int[] nucleo = {s.x0(), s.z0(), s.x1(), s.z1()};
		for (Trecho t : w.povoados.trechosPerto(s.x0() - 100, s.z0() - 100, s.x1() + 100, s.z1() + 100, 0)) {
			if (t.rua() || t.ferrovia()) {
				continue;
			}
			for (int i = 0; i < t.xs().length; i++) {
				assertTrue(s.distanciaAoNucleo(t.xs()[i], t.zs()[i]) >= Industrias.LONGE_DA_RODOVIA + maisDaRodovia - 1e-6, "a rodovia perto: " + s);
			}
		}
		for (Trilho t : w.ferrovias.trilhosPerto(s.x0() - 200, s.z0() - 200, s.x1() + 200, s.z1() + 200, 0)) {
			for (int i = 0; i < t.trecho().xs().length; i++) {
				assertTrue(s.distanciaAoNucleo(t.trecho().xs()[i], t.trecho().zs()[i]) >= Industrias.LONGE_DO_TRILHO - 1e-6, "o trilho perto: " + s);
			}
		}
		for (Terminais.Reserva q : w.ferrovias.reservasPerto(s.x0() - 200, s.z0() - 200, s.x1() + 200, s.z1() + 200, 0)) {
			assertTrue(Industrias.distancia(nucleo, new int[] {q.x0(), q.z0(), q.x1(), q.z1()}) >= Industrias.LONGE_DA_RESERVA - 1e-6, "a reserva: " + s);
		}
		Povoado c = s.cidade();
		assertTrue(s.distanciaAoNucleo(c.x() + 0.5, c.z() + 0.5) >= c.raio() + Industrias.FOLGAS[0] - 1 - 1e-6, "a própria cidade: " + s);
		for (Povoado o : w.povoados.nosPerto(c.x(), c.z(), 2)) {
			if (!o.equals(c)) {
				assertTrue(s.distanciaAoNucleo(o.x() + 0.5, o.z() + 0.5) >= o.raio() + Industrias.LONGE_DO_POVOADO - 1e-6, "outra cidade: " + s);
			}
		}
		int cel = Povoados.CELULA_RUINA;
		for (int cx = Math.floorDiv(x0, cel); cx <= Math.floorDiv(x1, cel); cx++) {
			for (int cz = Math.floorDiv(z0, cel); cz <= Math.floorDiv(z1, cel); cz++) {
				Povoado ruina = w.povoados.ruinaDaCelula(cx, cz);
				if (ruina != null) {
					assertTrue(s.distanciaAoNucleo(ruina.x() + 0.5, ruina.z() + 0.5) >= ruina.raio() + Industrias.LONGE_DA_RUINA - 1e-6, "a ruína: " + s);
				}
			}
		}
		for (Aeroportos.Sitio a : w.aeroportos.sitiosPerto(x0, z0, x1, z1, 0, true)) {
			assertTrue(Industrias.distancia(nucleo, a.alcance()) >= Industrias.LONGE_DO_AEROPORTO - 1e-6, "o aeroporto: " + s);
		}
		for (Pistas.Sitio p : w.pistas.sitiosPerto(x0, z0, x1, z1, 0)) {
			assertTrue(Industrias.distancia(nucleo, p.alcance()) >= Industrias.LONGE_DA_PISTA - 1e-6, "a pista de terra: " + s);
		}
		for (QuedasDoMundo.Queda q : w.quedas.perto(s.x0() - 300, s.z0() - 300, s.x1() + 300, s.z1() + 300, 0)) {
			assertTrue(Industrias.distancia(nucleo, q.caixa()) >= Industrias.LONGE_DA_QUEDA - 1e-6, "a queda: " + s);
		}
		for (double[] v : w.vulcoes.centros(s.x0() - 700, s.z0() - 700, s.x1() + 700, s.z1() + 700)) {
			assertTrue(s.distanciaAoNucleo(v[0], v[1]) >= Industrias.LONGE_DO_VULCAO - 1e-6, "o vulcão: " + s);
		}
		for (int x = s.x0() - Industrias.MISTURA; x <= s.x1() + Industrias.MISTURA; x += 16) {
			for (int z = s.z0() - Industrias.MISTURA; z <= s.z1() + Industrias.MISTURA; z += 16) {
				assertFalse(Vulcoes.naRegiao(w.sal, x, z), "na região do vulcão: " + s);
			}
		}
	}

	@Test
	void oAcessoELivreECurto() {
		List<Double> comprimentos = new ArrayList<>();
		for (MundoDaIndustria w : MUNDOS) {
			for (Sitio s : SITIOS.get(w.sal)) {
				assertFalse(s.acessos().isEmpty(), "sem acesso: " + s);
				double[] porta = s.portaria();
				for (double[] a : s.acessos()) {
					assertEquals(porta[0], a[0], 1e-9);
					assertEquals(porta[1], a[1], 1e-9);
					double l = Math.hypot(a[2] - a[0], a[3] - a[1]);
					assertTrue(l <= Industrias.ACESSO_MAXIMO + 1e-6, "o acesso de " + l);
					for (Trilho t : w.ferrovias.trilhosPerto((int) Math.min(a[0], a[2]) - 60, (int) Math.min(a[1], a[3]) - 60, (int) Math.max(a[0], a[2]) + 60,
							(int) Math.max(a[1], a[3]) + 60, 0)) {
						assertFalse(Industrias.pertoDaReta(t.trecho(), a, new double[] {a[2], a[3]}, Industrias.ACESSO_LONGE_DO_TRILHO), "o acesso no trilho: " + s);
					}
				}
				double[] a = s.acessos().get(0);
				comprimentos.add(Math.hypot(a[2] - a[0], a[3] - a[1]));
			}
		}
		Collections.sort(comprimentos);
		System.out.printf(Locale.ROOT, "[medida] o acesso preferido: de %.0f a %.0f blocos, a mediana %.0f%n", comprimentos.get(0),
				comprimentos.get(comprimentos.size() - 1), comprimentos.get(comprimentos.size() / 2));
	}

	// ============================================================================================ o desenho
	@Test
	void oDesenhoTemDeDoisACincoPlantasSemVizinhoIgual() {
		Map<String, Integer> tipos = new TreeMap<>();
		Map<Integer, Integer> numeros = new TreeMap<>();
		int cruzes = 0;
		int distritos = 0;
		for (MundoDaIndustria w : MUNDOS) {
			for (Sitio s : SITIOS.get(w.sal)) {
				distritos++;
				Industrias.Desenho d = s.desenho();
				List<LoteLocal> plantas = new ArrayList<>();
				for (LoteLocal l : d.lotes()) {
					tipos.merge(l.tipo().name(), 1, Integer::sum);
					if (l.tipo().planta()) {
						plantas.add(l);
					}
				}
				numeros.merge(plantas.size(), 1, Integer::sum);
				cruzes += d.cruz() >= 0 ? 1 : 0;
				assertTrue(plantas.size() >= 2 && plantas.size() <= 5, "plantas: " + plantas.size());
				Set<TipoDePlanta> distintos = new HashSet<>();
				int subestacoes = 0;
				for (LoteLocal l : plantas) {
					distintos.add(l.tipo());
					subestacoes += l.tipo() == TipoDePlanta.SUBESTACAO ? 1 : 0;
				}
				assertTrue(distintos.size() >= 2, "um tipo só: " + s);
				assertTrue(subestacoes <= 1);
				// os vizinhos do mesmo lado (na ordem de a) nunca iguais; os lotes não se sobrepõem e encostam na rua
				for (LoteLocal a : d.lotes()) {
					assertTrue(a.a0() >= Industrias.MARGEM + Industrias.ENTRADA && a.a1() < d.comprimento() - Industrias.MARGEM, "o lote fora: " + a);
					for (LoteLocal b : d.lotes()) {
						if (a == b || a.lado() != b.lado()) {
							continue;
						}
						assertTrue(a.a1() < b.a0() || b.a1() < a.a0(), "lotes sobrepostos: " + a + " " + b);
						boolean vizinhos = b.a0() - a.a1() - 1 <= 2 * Industrias.MEIA_RUA + 1 && b.a0() > a.a1();
						if (vizinhos && a.tipo().planta() && b.tipo().planta()) {
							assertTrue(a.tipo() != b.tipo(), "vizinhos iguais: " + a + " " + b);
						}
					}
				}
			}
		}
		System.out.println("[medida] os lotes por tipo: " + tipos + "; plantas por distrito: " + numeros + "; com a cruz: " + cruzes + " de " + distritos);
		assertTrue(cruzes > 0 && cruzes < distritos);
		for (TipoDePlanta t : TipoDePlanta.values()) {
			assertTrue(tipos.getOrDefault(t.name(), 0) > 0, "nenhum lote " + t);
		}
	}

	@Test
	void aOrdemDosPedidosNaoMudaNada() {
		MundoDaIndustria w = new MundoDaIndustria(SAIS[0]);
		List<Povoado> ms = new ArrayList<>(w.metropoles());
		Collections.reverse(ms);
		Map<Long, String> deTras = new TreeMap<>();
		for (Povoado m : ms) {
			Sitio s = w.industrias.sitio(m);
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
	 * As pistas de terra e as quedas de avião de um mundo saem iguais (a assinatura de cada sítio, a caixa e a semente de cada queda) com
	 * os distritos calculados ANTES delas e sem distrito nenhum: ninguém lê os distritos, e a leitura deles não muda as contas de que
	 * dependem.
	 */
	@Test
	void asPistasEAsQuedasSaemIguaisComOuSemOsDistritos() {
		long sal = SAIS[1];
		MundoDaIndustria sem = new MundoDaIndustria(sal);
		MundoDaIndustria com = new MundoDaIndustria(sal);
		for (Povoado m : com.metropoles()) {
			com.industrias.sitio(m);
		}
		int lado = MundoDaIndustria.LADO / 2;
		assertEquals(retrato(sem, lado), retrato(com, lado));
	}

	private static List<String> retrato(MundoDaIndustria w, int lado) {
		List<String> r = new ArrayList<>();
		for (int cx = 0; cx < lado / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < lado / Povoados.CELULA_VILA; cz++) {
				Povoado c = w.povoados.noDaCelula(cx, cz);
				Pistas.Sitio s = c == null ? null : w.pistas.sitio(c);
				if (s != null) {
					r.add("pista " + s.assinatura());
				}
			}
		}
		for (QuedasDoMundo.Queda q : w.quedas.perto(0, 0, lado, lado, 0)) {
			r.add("queda " + q.semente() + " " + java.util.Arrays.toString(q.caixa()));
		}
		Collections.sort(r);
		return r;
	}

	/** O chão do distrito só mexe no alcance dele e nunca dentro de uma cidade (o círculo mais 30). */
	@Test
	void oChaoSoMexeNoAlcanceLongeDasCidades() {
		MundoDaIndustria w = MUNDOS.get(0);
		int plantas = 0;
		long colunas = 0;
		for (Sitio s : SITIOS.get(w.sal)) {
			PlantaDaIndustria p = w.mundo.planta(s.cidade());
			assertNotNull(p);
			int[] a = p.alcance();
			List<Povoado> cidades = w.povoados.nosPerto(s.cidade().x(), s.cidade().z(), 2);
			for (int x = a[0] - 24; x <= a[2] + 24; x++) {
				for (int z = a[1] - 24; z <= a[3] + 24; z++) {
					if (p.chao(x, z) == PlantaDaIndustria.Chao.FORA) {
						continue;
					}
					colunas++;
					assertTrue(x >= a[0] && x <= a[2] && z >= a[1] && z <= a[3], "fora do alcance: " + x + ", " + z);
					for (Povoado c : cidades) {
						assertTrue(c.distancia(x + 0.5, z + 0.5) > c.raio() + 30, "dentro da cidade: " + x + ", " + z + " " + s);
					}
				}
			}
			if (++plantas == 8) {
				break;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o chão de %d distritos: %d colunas mexidas, todas no alcance e fora das cidades%n", plantas, colunas);
	}

	/**
	 * ⛑ 17/10/2026 (a atualização de variação, frente 1C; a lição a-semente-no-double-perde-os-bits): A JUNÇÃO DO ACESSO NA ALTURA DO
	 * ASFALTO, no mundo de verdade das Ruínas (o Rodovias inteiro dos mundos 11 e 22 e o IndustriasDoMundo.de dele: o MundoDaIndustria tem a
	 * junção pelo chão cru). Em todo distrito com acesso, o trecho da junção é achado (o plano B, o chão cru, nunca roda) e a altura da
	 * junção é o greide dele na estação. A PROVA DO LIMITE: a planta refeita com a regra de antes (a semente do double[] lida como long) sai
	 * com o mesmo acesso, os mesmos lotes e a mesma entrada, os mesmos veículos e o mesmo alcance, e no alcance só as colunas do ACESSO e do
	 * TALUDE dele mudam de altura; a regra de antes quase nunca achava o trecho.
	 */
	@Test
	void aJuncaoDoAcessoFicaNaAlturaDoAsfalto() {
		int acessos = 0;
		int achadosAntes = 0;
		int juncoesMudaram = 0;
		long colunasMudaram = 0;
		int maiorDegrau = 0;
		for (long sal : SAIS) {
			Povoados povo = new Povoados(Povoados.mistura(sal ^ 0x50F0AD05_C1DADE5L), (x, z) -> Vulcoes.naRegiao(sal, x, z));
			com.devilsden.ruinas.estrada.Rodovias r = new com.devilsden.ruinas.estrada.Rodovias(povo, com.devilsden.ruinas.estrada.RelevoDeMentira::chao,
					MundoDaIndustria.vulcoes(sal), (x, z) -> new double[] {25, 25, 25, 25}, false);
			IndustriasDoMundo mundo = IndustriasDoMundo.de(r, MundoDaIndustria.vulcoes(sal));
			for (int cx = 0; cx < MundoDaIndustria.LADO / Povoados.CELULA_METROPOLE; cx++) {
				for (int cz = 0; cz < MundoDaIndustria.LADO / Povoados.CELULA_METROPOLE; cz++) {
					Povoado m = povo.metropoleDaCelula(cx, cz);
					PlantaDaIndustria p = m == null ? null : mundo.planta(m);
					if (p == null || p.acesso() == null) {
						continue;
					}
					double[] a = p.acesso();
					acessos++;
					Trecho t = IndustriasDoMundo.trechoDaJuncao(povo, a);
					assertTrue(t != null, "o trecho da junção não foi achado: " + p.sitio());
					assertEquals((int) Math.floor(r.greide().altura(t, a[5])), p.alturaDaJuncao(), "a junção fora da altura do asfalto: " + p.sitio());
					achadosAntes += trechoDeAntes(povo, a) != null ? 1 : 0;
					PlantaDaIndustria velha = PlantaDaIndustria.de(p.sitio(), povo, mundo.lotesAEvitar(p.sitio()), b -> {
						Trecho tt = trechoDeAntes(povo, b);
						return tt == null ? (int) Math.round(r.greide().chaoEm((int) Math.floor(b[2]), (int) Math.floor(b[3])))
								: (int) Math.floor(r.greide().altura(tt, b[5]));
					});
					assertTrue(java.util.Arrays.equals(velha.acesso(), a), "o acesso mudou");
					assertEquals(velha.lotes().size(), p.lotes().size(), "os lotes mudaram");
					for (int i = 0; i < p.lotes().size(); i++) {
						PlantaDaIndustria.Colocada c1 = p.lotes().get(i).colocada();
						PlantaDaIndustria.Colocada c2 = velha.lotes().get(i).colocada();
						assertTrue(java.util.Arrays.equals(c1.retangulo(), c2.retangulo()) && c1.y0() == c2.y0()
								&& java.util.Arrays.deepEquals(c1.obra().colunas(), c2.obra().colunas()), "a obra de um lote mudou");
					}
					assertTrue(p.entrada() == null ? velha.entrada() == null
							: java.util.Arrays.deepEquals(velha.entrada().obra().colunas(), p.entrada().obra().colunas()), "a entrada mudou");
					assertEquals(velha.veiculos(), p.veiculos(), "os veículos mudaram");
					assertTrue(java.util.Arrays.equals(velha.alcance(), p.alcance()), "o alcance mudou");
					juncoesMudaram += velha.alturaDaJuncao() != p.alturaDaJuncao() ? 1 : 0;
					maiorDegrau = Math.max(maiorDegrau, Math.abs(velha.alturaDaJuncao() - p.alturaDaJuncao()));
					int[] al = p.alcance();
					for (int x = al[0]; x <= al[2]; x++) {
						for (int z = al[1]; z <= al[3]; z++) {
							int natural = com.devilsden.ruinas.estrada.RelevoDeMentira.chao(x, z);
							if (p.alvo(x, z, natural) != velha.alvo(x, z, natural)) {
								colunasMudaram++;
								PlantaDaIndustria.Chao ch = p.chao(x, z);
								assertTrue(ch == PlantaDaIndustria.Chao.ACESSO || ch == PlantaDaIndustria.Chao.TALUDE, "mudou fora do acesso: " + ch);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a junção de %d acessos de distrito: o trecho achado em todos (a regra de antes achava %d); a altura mudou"
				+ " em %d (o maior degrau que ficava na ponta: %d), %d colunas do acesso e do talude mudaram, nenhuma fora deles%n", acessos, achadosAntes,
				juncoesMudaram, maiorDegrau, colunasMudaram);
		assertTrue(acessos > 40);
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
		for (long[] c : Industrias.CANAIS) {
			assertTrue(vistos.add(c[0] + ":" + c[1]), "repetido: " + c[1]);
		}
		for (long[][] outra : new long[][][] {Pistas.CANAIS, Aeroportos.CANAIS, Ferrovias.CANAIS, Terminais.CANAIS, Estacoes.CANAIS}) {
			for (long[] c : outra) {
				assertFalse(vistos.contains(c[0] + ":" + c[1]), "o canal " + c[1] + " já é de outra conta");
			}
		}
		for (long[] c : Industrias.CANAIS) {
			// a faixa da indústria: 1800 a 1829; desde a 3O da decoração parte 3 (31/10/2026), 1830 a 1839 (o saque do cobre)
			assertTrue(c[1] >= 1800 && c[1] <= 1839, "fora da faixa: " + c[1]);
		}
	}
}
