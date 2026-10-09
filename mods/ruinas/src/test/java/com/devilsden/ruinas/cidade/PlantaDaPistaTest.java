package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.BiPredicate;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaPista.Coisa;
import com.devilsden.ruinas.cidade.PlantaDaPista.Leito;
import com.devilsden.ruinas.cidade.PlantaDaPista.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Lugar;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Onde;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.ruinas.povoado.Pistas.Sitio;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A PLANTA DA PISTA DE TERRA (M4A2g, 09/10/2026): o hangarzinho no núcleo, em H, a porta para a pista (e desabado na proporção), no
 * pátio ou do outro lado da pista encostado na faixa; a mobília no chão firme e livre (fora dos buracos, das dunas, do lote e de outro
 * objeto; a biruta com a manga livre, a caída deitada no firme; os postes fora da frente do pátio); a VARIEDADE ("nada com cara de
 * padrão": nenhuma peça em todas as pistas, nenhum lugar com mais de 60% das vezes); os lugares de avião no chão firme e livre (o do
 * pátio com as 5 × 5 colunas; o do hangar dentro dele com o nariz para o portão; o da pista na pista), o chão (H no núcleo, a volta ao
 * natural sem degrau, e o chão dos aviões
 * coerente com o leito: o buraco, o monte só no deserto, o firme), a trilha que foge dos lotes a evitar (o posto) e a mesma planta pedida
 * de novo. As pistas são as de um mundo de teste (os povoados com os vulcões, a malha ferroviária, os aeroportos e o chão de relevo:
 * Pistas) e cada conferência tem a prova (o dado estragado reprova).
 */
class PlantaDaPistaTest {
	private static final long SAL = 11;
	private static final int LADO = 98304;
	private static final List<PlantaDaPista> PLANTAS = new ArrayList<>();
	private static Povoados povoados;
	private static Desgaste desgaste;

	@BeforeAll
	static void preparar() {
		long inicio = System.nanoTime();
		MundoDaFerrovia w = new MundoDaFerrovia(SAL);
		povoados = w.povoados;
		desgaste = new Desgaste(povoados);
		Aeroportos a = new Aeroportos(w.povoados, w.ferrovias, MundoDaFerrovia.vulcoes(SAL));
		Pistas p = new Pistas(w.povoados, w.ferrovias, a, MundoDaFerrovia.vulcoes(SAL), RelevoDeMentira::chao);
		for (int cx = 0; cx < LADO / Povoados.CELULA_VILA; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_VILA; cz++) {
				Povoado c = w.povoados.noDaCelula(cx, cz);
				Sitio s = c == null ? null : p.sitio(c);
				if (s != null) {
					PLANTAS.add(PlantaDaPista.de(s, povoados, desgaste, List.of()));
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d pistas de terra no mundo %d, %.1f s%n", PLANTAS.size(), SAL, (System.nanoTime() - inicio) / 1e9);
	}

	@AfterAll
	static void soltar() {
		PLANTAS.clear();
		povoados = null;
		desgaste = null;
	}

	static void semProblemas(String o, List<String> p) {
		assertTrue(p.isEmpty(), o + ": " + p.size() + " problemas; os primeiros: " + p.subList(0, Math.min(10, p.size())));
	}

	static boolean dentroDe3Sigma(int contados, int n, double p) {
		double sigma = Math.sqrt(p * (1 - p) / n);
		return Math.abs((double) contados / n - p) <= 3 * sigma + 1e-9;
	}

	// =========================================================================================== o hangarzinho
	/** O vetor (x, z) da frente do prédio. */
	static int[] frente(Predio.Frente f) {
		return switch (f) {
			case NORTE -> new int[] {0, -1};
			case SUL -> new int[] {0, 1};
			case LESTE -> new int[] {1, 0};
			case OESTE -> new int[] {-1, 0};
		};
	}

	/**
	 * O hangar: o lote no núcleo, fora da faixa, o piso em H; no pátio (todas as colunas no pátio) ou do outro lado da pista (o canto do
	 * lote mais perto da faixa a menos de MARGEM_DO_LOTE dela: a margem encosta na faixa, e o núcleo segue inteiro até a pista); a frente
	 * (a porta) para a pista (o cosseno com a direção da pista, −v no pátio e +v do outro lado, a 0,7 ou mais).
	 */
	static List<String> hangar(PlantaDaPista p, Predio h) {
		List<String> problemas = new ArrayList<>();
		Sitio s = p.sitio();
		double vDoMeio = s.v((h.x0() + h.x1() + 1) / 2.0, (h.z0() + h.z1() + 1) / 2.0);
		for (int x = h.x0(); x <= h.x1(); x++) {
			for (int z = h.z0(); z <= h.z1(); z++) {
				if (!s.noNucleo(x, z) || s.naFaixa(x, z) || !s.noLote(x, z)) {
					problemas.add(p + ": o hangar na coluna (" + x + ", " + z + ") fora do núcleo, na faixa ou fora do lote");
				}
				if (vDoMeio > 0 && !s.noPatio(x, z)) {
					problemas.add(p + ": o hangar do lado do pátio com a coluna (" + x + ", " + z + ") fora dele");
				}
			}
		}
		double pertoDaFaixa = Double.MAX_VALUE;
		for (double[] q : new double[][] {{h.x0(), h.z0()}, {h.x1() + 1, h.z0()}, {h.x0(), h.z1() + 1}, {h.x1() + 1, h.z1() + 1}}) {
			pertoDaFaixa = Math.min(pertoDaFaixa, Math.abs(s.v(q[0], q[1])) - s.meiaDaFaixa());
		}
		if (vDoMeio < 0 && pertoDaFaixa >= Pistas.MARGEM_DO_LOTE) {
			problemas.add(String.format(Locale.ROOT, "%s: o hangar do outro lado da pista a %.2f da faixa (a margem não encosta)", p, pertoDaFaixa));
		}
		if (h.piso() != p.altura()) {
			problemas.add(p + ": o piso do hangar em " + h.piso());
		}
		int[] f = frente(h.frente());
		double[] paraAPista = s.direcao(0, vDoMeio > 0 ? -1 : 1);
		if (f[0] * paraAPista[0] + f[1] * paraAPista[1] < 0.7) {
			problemas.add(p + ": a porta do hangar (" + h.frente() + ") não olha para a pista");
		}
		return problemas;
	}

	@Test
	void oHangarFicaNoNucleoComAPortaParaAPista() {
		List<String> p = new ArrayList<>();
		int desabados = 0;
		for (PlantaDaPista pl : PLANTAS) {
			p.addAll(hangar(pl, pl.hangar()));
			desabados += pl.desabado() ? 1 : 0;
			assertEquals(pl.desabado() ? 1 : 0, pl.explosoes().size());
			assertEquals(1, pl.predios().size());
		}
		semProblemas("o hangar", p);
		System.out.printf(Locale.ROOT, "[medida] o hangarzinho: %d pistas, %d desabados (%.0f%%; a chance %.0f%%)%n", PLANTAS.size(), desabados,
				100.0 * desabados / PLANTAS.size(), 100 * PlantaDaPista.CHANCE_DESABADO);
		assertTrue(dentroDe3Sigma(desabados, PLANTAS.size(), PlantaDaPista.CHANCE_DESABADO), "desabados: " + desabados);
		// a prova: o mesmo hangar de frente para o outro lado reprova
		PlantaDaPista pl = PLANTAS.get(0);
		Predio h = pl.hangar();
		Predio.Frente oposta = switch (h.frente()) {
			case NORTE -> Predio.Frente.SUL;
			case SUL -> Predio.Frente.NORTE;
			case LESTE -> Predio.Frente.OESTE;
			case OESTE -> Predio.Frente.LESTE;
		};
		Predio torto = new Predio(h.tipo(), h.x0(), h.z0(), h.x1(), h.z1(), h.andares(), h.piso(), h.estilo(), oposta, h.estado(), h.semente());
		assertFalse(hangar(pl, torto).isEmpty());
		// a prova do lugar: o hangar do pátio empurrado 22 para o fundo (mais que o maior recuo: sai do pátio), e o do outro lado da pista 4
		// para longe da faixa, reprovam
		int[] provas = new int[2];
		for (PlantaDaPista q : PLANTAS) {
			boolean outro = q.sitio().hangarDoOutroLado();
			if (provas[outro ? 1 : 0] > 0) {
				continue;
			}
			PlantaDaPista movida = PlantaDaPista.de(movido(q.sitio(), outro ? -4 : 22), povoados, desgaste, List.of());
			List<String> problemas = hangar(movida, movida.hangar());
			assertTrue(problemas.stream().anyMatch(t -> t.contains(outro ? "a margem não encosta" : "fora dele")), "a prova do lugar do hangar: " + problemas);
			provas[outro ? 1 : 0]++;
		}
		assertTrue(provas[0] == 1 && provas[1] == 1, "pistas com o hangar no pátio e do outro lado da pista");
	}

	/** O mesmo sítio com o lote do hangarzinho movido 'dv' em v (arredondado no mundo). */
	static Sitio movido(Sitio s, double dv) {
		double[] d = s.direcao(0, dv);
		int dx = (int) Math.round(d[0]);
		int dz = (int) Math.round(d[1]);
		int[] l = s.lote();
		return new Sitio(s.cidade(), s.cx(), s.cz(), s.angulo(), s.lado(), s.comprimento(), s.meia(), s.uPatio(), s.larguraDoPatio(), s.fundoDoPatio(),
				new int[] {l[0] + dx, l[1] + dz, l[2] + dx, l[3] + dz}, s.frente(), s.ladoDoHangar(), s.arranjo(), s.trilhas(), s.altura(), s.folga(),
				s.recusados(), s.medidas(), s.semente());
	}

	// ============================================================================================== a mobília
	/**
	 * A MOBÍLIA no chão firme e livre: cada coluna de cada objeto no núcleo, em H nas duas hipóteses, sem buraco nem duna, fora do lote (com
	 * 1 de folga) e de nenhum outro objeto (menos o tambor em cima do estrado, na coluna dele); o poste fora da frente do pátio.
	 */
	static List<String> mobilia(PlantaDaPista p, List<Objeto> objetos) {
		List<String> problemas = new ArrayList<>();
		Sitio s = p.sitio();
		int[] l = s.lote();
		Map<Long, Objeto> donos = new HashMap<>();
		int h = p.altura();
		for (Objeto o : objetos) {
			if (o.coisa() == Coisa.TAMBOR && o.altura() == 2) {
				Objeto embaixo = donos.get(((long) o.x() << 32) ^ (o.z() & 0xFFFFFFFFL));
				if (embaixo == null || embaixo.coisa() != Coisa.ESTRADO) {
					problemas.add(p + ": o tambor no alto sem o estrado em (" + o.x() + ", " + o.z() + ")");
				}
				continue;
			}
			for (int[] c : PlantaDaPista.colunas(o)) {
				int x = c[0];
				int z = c[1];
				String onde = o.coisa() + " em (" + x + ", " + z + ")";
				int[] chao = p.chaoDoAviao(x, z);
				if (!s.noNucleo(x, z) || chao == null || chao[0] != h || chao[1] != h || p.buraco(x, z) || p.cobertaPelaDuna(x, z)) {
					problemas.add(p + ": " + onde + " fora do chão firme em H (o buraco, a duna, fora do núcleo)");
				}
				if (x >= l[0] - 1 && x <= l[2] + 1 && z >= l[1] - 1 && z <= l[3] + 1) {
					problemas.add(p + ": " + onde + " no lote do hangar");
				}
				Objeto antes = donos.put(((long) x << 32) ^ (z & 0xFFFFFFFFL), o);
				if (antes != null) {
					problemas.add(p + ": " + onde + " em cima de " + antes.coisa());
				}
			}
			if (o.coisa() == Coisa.POSTE) {
				double u = s.u(o.x() + 0.5, o.z() + 0.5);
				double v = s.v(o.x() + 0.5, o.z() + 0.5);
				double[] pa = s.patio();
				if (v > 0 && u >= pa[0] - 1 && u <= pa[1] + 1) {
					problemas.add(p + ": o poste da cerca na frente do pátio em (" + o.x() + ", " + o.z() + ")");
				}
			}
		}
		return problemas;
	}

	@Test
	void aMobiliaFicaNoChaoFirmeELivre() {
		List<String> p = new ArrayList<>();
		Map<Coisa, Integer> contagem = new EnumMap<>(Coisa.class);
		int[] birutas = new int[4];
		int deitadas = 0;
		for (PlantaDaPista pl : PLANTAS) {
			p.addAll(mobilia(pl, pl.objetos()));
			for (Objeto o : pl.objetos()) {
				contagem.merge(o.coisa(), 1, Integer::sum);
				if (o.coisa() == Coisa.BIRUTA) {
					birutas[o.estado()]++;
					deitadas += o.deitado();
				}
			}
		}
		semProblemas("a mobília", p);
		System.out.printf(Locale.ROOT, "[medida] a mobília de %d pistas: %s; as birutas inteira %d, rasgada %d, sem o pano %d, caída %d (%d colunas deitadas)%n",
				PLANTAS.size(), contagem, birutas[0], birutas[1], birutas[2], birutas[3], deitadas);
		// a prova: um pneu num buraco (ou fora do núcleo) e outro em cima de um poste reprovam (a primeira pista com cerca)
		PlantaDaPista pl = null;
		Objeto poste = null;
		for (PlantaDaPista q : PLANTAS) {
			for (Objeto o : q.objetos()) {
				poste = poste == null && o.coisa() == Coisa.POSTE ? o : poste;
			}
			if (poste != null) {
				pl = q;
				break;
			}
		}
		assertNotNull(poste, "nenhuma pista com cerca");
		List<Objeto> estragada = new ArrayList<>(pl.objetos());
		estragada.add(new Objeto(Coisa.PNEUS, poste.x(), poste.z(), 1, 0, 0, 0));
		estragada.add(new Objeto(Coisa.PNEUS, (int) pl.sitio().cidade().x(), pl.sitio().cidade().z(), 1, 0, 0, 0));
		assertEquals(2, mobilia(pl, estragada).size(), "a prova da mobília");
	}

	// ============================================================================================= a variedade
	/** Nenhum lugar fica com mais que isto das pistas (ou dos lugares) que têm a coisa. */
	static final double MESMO_LUGAR = 0.6;
	/** Nenhuma peça em menos que isto das pistas ("nunca vi"). */
	static final double QUASE_NUNCA = 0.15;

	/** A região do ponto local (u, v): "faixa" (fora do pátio, do lado dele ou do outro), ou a frente ou o fundo do pátio, no meio ou de lado. */
	static String regiao(Sitio s, double u, double v) {
		double[] p = s.patio();
		if (v < p[2]) {
			return "faixa";
		}
		return (v > (p[2] + p[3]) / 2 ? "fundo" : "frente") + (Math.abs(u - s.uPatio()) < s.larguraDoPatio() / 6.0 ? "_meio" : "_lado");
	}

	/**
	 * A VARIEDADE ("nada com cara de padrão", docs/aprendizados/o-detalhe-de-todos-vira-padrao.md): nenhuma peça em todas as 'n' pistas nem
	 * em menos de QUASE_NUNCA delas ('pistasCom'), e, de cada coisa, nenhum lugar com mais que MESMO_LUGAR das vezes, e mais de um lugar
	 * ('lugares': a coisa, o lugar, quantas vezes).
	 */
	static List<String> variedade(int n, Map<String, Integer> pistasCom, Map<String, Map<String, Integer>> lugares) {
		List<String> problemas = new ArrayList<>();
		pistasCom.forEach((coisa, k) -> {
			if (k >= n) {
				problemas.add(coisa + " em todas as " + n + " pistas");
			} else if (k < QUASE_NUNCA * n) {
				problemas.add(coisa + " em só " + k + " de " + n + " pistas");
			}
		});
		lugares.forEach((coisa, onde) -> {
			int total = onde.values().stream().mapToInt(Integer::intValue).sum();
			if (onde.size() < 2) {
				problemas.add(coisa + " sempre em " + onde.keySet());
			}
			onde.forEach((lugar, k) -> {
				if (k > MESMO_LUGAR * total) {
					problemas.add(String.format(Locale.ROOT, "%s em %s em %d de %d", coisa, lugar, k, total));
				}
			});
		});
		return problemas;
	}

	@Test
	void nenhumaPecaEmTodasNemSempreNoMesmoLugar() {
		Map<String, Integer> pistasCom = new TreeMap<>();
		Map<String, Map<String, Integer>> lugares = new TreeMap<>();
		for (PlantaDaPista pl : PLANTAS) {
			Sitio s = pl.sitio();
			// o que esta pista tem (o estrado e os pneus do monte dos tambores, a até 6 de um tambor, contam como os tambores)
			Map<Coisa, List<Objeto>> deste = new EnumMap<>(Coisa.class);
			for (Objeto o : pl.objetos()) {
				deste.computeIfAbsent(o.coisa() == Coisa.ESTRADO ? Coisa.TAMBOR : o.coisa(), k -> new ArrayList<>()).add(o);
			}
			List<Objeto> doMonte = new ArrayList<>();
			for (Objeto o : deste.getOrDefault(Coisa.PNEUS, List.of())) {
				for (Objeto t : deste.getOrDefault(Coisa.TAMBOR, List.of())) {
					if (Math.hypot(o.x() - t.x(), o.z() - t.z()) <= 6) {
						doMonte.add(o);
						break;
					}
				}
			}
			if (!doMonte.isEmpty()) {
				deste.get(Coisa.PNEUS).removeAll(doMonte);
				deste.get(Coisa.TAMBOR).addAll(doMonte);
				if (deste.get(Coisa.PNEUS).isEmpty()) {
					deste.remove(Coisa.PNEUS);
				}
			}
			for (Coisa c : new Coisa[] {Coisa.BIRUTA, Coisa.POSTE, Coisa.PNEUS, Coisa.TAMBOR}) {
				pistasCom.merge(c.name().toLowerCase(Locale.ROOT), deste.containsKey(c) ? 1 : 0, Integer::sum);
			}
			// os tambores: a região do meio deles
			List<Objeto> tambores = deste.getOrDefault(Coisa.TAMBOR, List.of());
			if (!tambores.isEmpty()) {
				double u = 0;
				double v = 0;
				for (Objeto o : tambores) {
					u += s.u(o.x() + 0.5, o.z() + 0.5) / tambores.size();
					v += s.v(o.x() + 0.5, o.z() + 0.5) / tambores.size();
				}
				lugares.computeIfAbsent("tambores", k -> new TreeMap<>()).merge(regiao(s, u, v), 1, Integer::sum);
			}
			// a biruta: o lado (o do pátio ou o de fora) e o terço da pista
			for (Objeto o : deste.getOrDefault(Coisa.BIRUTA, List.of())) {
				double u = s.u(o.x() + 0.5, o.z() + 0.5);
				String terco = Math.abs(u) < s.comprimento() / 6.0 ? "meio" : "ponta";
				lugares.computeIfAbsent("biruta", k -> new TreeMap<>()).merge((s.v(o.x() + 0.5, o.z() + 0.5) > 0 ? "lado_do_patio_" : "lado_de_fora_")
						+ terco, 1, Integer::sum);
			}
			// a cerca: dos dois lados ou de um, e inteira ou num trecho (o vão entre o primeiro e o último poste de cada lado)
			List<Objeto> postes = deste.getOrDefault(Coisa.POSTE, List.of());
			if (!postes.isEmpty()) {
				double[] menor = {Double.MAX_VALUE, Double.MAX_VALUE};
				double[] maior = {-Double.MAX_VALUE, -Double.MAX_VALUE};
				for (Objeto o : postes) {
					int i = s.v(o.x() + 0.5, o.z() + 0.5) < 0 ? 0 : 1;
					double u = s.u(o.x() + 0.5, o.z() + 0.5);
					menor[i] = Math.min(menor[i], u);
					maior[i] = Math.max(maior[i], u);
				}
				boolean dois = menor[0] < Double.MAX_VALUE && menor[1] < Double.MAX_VALUE;
				double vao = Math.max(maior[0] - menor[0], maior[1] - menor[1]);
				lugares.computeIfAbsent("cerca", k -> new TreeMap<>()).merge((dois ? "dois_lados" : "um_lado")
						+ (vao > 0.85 * 2 * s.meioDaFaixa() ? "_inteira" : "_trecho"), 1, Integer::sum);
			}
			// o hangar: do outro lado da pista, ou a região do pátio do meio dele
			int[] l = s.lote();
			double hu = s.u((l[0] + l[2] + 1) / 2.0, (l[1] + l[3] + 1) / 2.0);
			double hv = s.v((l[0] + l[2] + 1) / 2.0, (l[1] + l[3] + 1) / 2.0);
			lugares.computeIfAbsent("hangar", k -> new TreeMap<>()).merge(hv < 0 ? "outro_lado" : regiao(s, hu, hv), 1, Integer::sum);
			// a porta da trilha: na lateral do pátio, ou no fundo: no canto (a até 9 da lateral: a porta de antes), no meio (o terço do meio)
			// ou entre os dois
			double[] t = pl.trilha();
			if (t != null) {
				double daLateral = s.larguraDoPatio() / 2.0 - Math.abs(s.u(t[0], t[1]) - s.uPatio());
				String porta = daLateral < 1 ? "lateral" : daLateral <= 9 ? "fundo_no_canto" : daLateral < s.larguraDoPatio() / 3.0 ? "fundo_entre"
						: "fundo_no_meio";
				lugares.computeIfAbsent("porta", k -> new TreeMap<>()).merge(porta, 1, Integer::sum);
			}
			// os aviões do pátio: a região de cada lugar
			for (Lugar g : pl.lugaresDeAviao()) {
				if (g.onde() == Onde.AVIACAO_GERAL) {
					lugares.computeIfAbsent("lugar_do_patio", k -> new TreeMap<>()).merge(regiao(s, s.u(g.x(), g.z()), s.v(g.x(), g.z())), 1,
							Integer::sum);
				}
			}
		}
		int n = PLANTAS.size();
		System.out.printf(Locale.ROOT, "[medida] a variedade de %d pistas: as pistas com cada peça %s; os lugares %s%n", n, pistasCom, lugares);
		semProblemas("a variedade", variedade(n, pistasCom, lugares));
		// a prova: a cerca em todas, e os tambores sempre no meio do fundo do pátio (a planta de antes), reprovam
		Map<String, Integer> todas = new TreeMap<>(pistasCom);
		todas.put("poste", n);
		assertFalse(variedade(n, todas, lugares).isEmpty(), "a prova: a cerca em todas as pistas passaria");
		Map<String, Map<String, Integer>> mesmo = new TreeMap<>(lugares);
		mesmo.put("tambores", Map.of("fundo_meio", pistasCom.get("tambor")));
		assertFalse(variedade(n, pistasCom, mesmo).isEmpty(), "a prova: os tambores sempre no mesmo lugar passariam");
	}

	// ======================================================================================= os lugares de avião
	/**
	 * OS LUGARES: o do pátio com as 5 × 5 colunas do meio no núcleo, em H, sem objeto e fora do lote; o do hangar dentro do lote, o nariz
	 * para a porta; o da pista na pista.
	 */
	static List<String> lugares(PlantaDaPista p, List<Lugar> lugares) {
		List<String> problemas = new ArrayList<>();
		Sitio s = p.sitio();
		int h = p.altura();
		for (Lugar l : lugares) {
			int x = (int) Math.floor(l.x());
			int z = (int) Math.floor(l.z());
			switch (l.onde()) {
				case AVIACAO_GERAL -> {
					for (int dx = -2; dx <= 2; dx++) {
						for (int dz = -2; dz <= 2; dz++) {
							int[] c = p.chaoDoAviao(x + dx, z + dz);
							if (c == null || c[0] != h || c[1] != h || p.objetoNa(x + dx, z + dz) || s.noLote(x + dx, z + dz)) {
								problemas.add(p + ": o lugar do pátio em (" + x + ", " + z + ") sem o chão firme e livre em (" + (x + dx) + ", " + (z + dz) + ")");
							}
						}
					}
				}
				case HANGAR -> {
					int[] f = frente(p.hangar().frente());
					double rumo = Math.toRadians(l.rumo());
					if (!s.noLote(x, z) || Math.abs(-Math.sin(rumo) - f[0]) > 1e-6 || Math.abs(Math.cos(rumo) - f[1]) > 1e-6) {
						problemas.add(p + ": o lugar do hangar fora do lote ou sem o nariz para a porta");
					}
				}
				case PISTA -> {
					if (!s.naPista(x, z)) {
						problemas.add(p + ": o lugar da pista fora da pista");
					}
				}
				default -> problemas.add(p + ": um lugar " + l.onde());
			}
		}
		return problemas;
	}

	@Test
	void osLugaresDeAviaoFicamNoChaoFirmeELivre() {
		List<String> p = new ArrayList<>();
		Map<Onde, Integer> contagem = new EnumMap<>(Onde.class);
		for (PlantaDaPista pl : PLANTAS) {
			p.addAll(lugares(pl, pl.lugaresDeAviao()));
			for (Lugar l : pl.lugaresDeAviao()) {
				contagem.merge(l.onde(), 1, Integer::sum);
			}
		}
		semProblemas("os lugares", p);
		System.out.printf(Locale.ROOT, "[medida] os lugares de avião de %d pistas: %s%n", PLANTAS.size(), contagem);
		assertEquals(PLANTAS.size(), contagem.get(Onde.PISTA));
		assertTrue(contagem.getOrDefault(Onde.AVIACAO_GERAL, 0) >= PLANTAS.size(), "os lugares do pátio: " + contagem);
		// a prova: o lugar do pátio posto no meio do lote reprova
		PlantaDaPista pl = PLANTAS.get(0);
		int[] lote = pl.sitio().lote();
		List<Lugar> estragados = List.of(new Lugar((lote[0] + lote[2]) / 2.0, (lote[1] + lote[3]) / 2.0, 0, 16, Onde.AVIACAO_GERAL));
		assertFalse(lugares(pl, estragados).isEmpty());
	}

	// ================================================================================================== o chão
	/** O alvo do chão de uma coluna, sendo 'natural' o de agora. */
	interface Alvo {
		int em(int x, int z, int natural);
	}

	/**
	 * O CHÃO: H em todo o núcleo, o natural a MISTURA ou mais dele, e na mistura nenhum degrau entre vizinhas maior que o do chão natural
	 * ali mais 2 (a volta suave). Devolve os problemas; 'maior' recebe o maior degrau na mistura.
	 */
	static List<String> chao(PlantaDaPista p, Alvo alvo, int[] maior) {
		List<String> problemas = new ArrayList<>();
		Sitio s = p.sitio();
		int[] a = s.caixa();
		int m = Pistas.MISTURA + 2;
		for (int x = a[0] - m; x <= a[2] + m; x++) {
			for (int z = a[1] - m; z <= a[3] + m; z++) {
				int nat = RelevoDeMentira.chao(x, z);
				int y = alvo.em(x, z, nat);
				double d = s.distanciaAoNucleo(x + 0.5, z + 0.5);
				if (d <= 0 && y != p.altura() || d >= Pistas.MISTURA && y != nat) {
					problemas.add(p + ": o chão em (" + x + ", " + z + ") em " + y);
					continue;
				}
				if (d > 0 && d < Pistas.MISTURA) {
					int y2 = alvo.em(x + 1, z, RelevoDeMentira.chao(x + 1, z));
					int degrau = Math.abs(y2 - y) - Math.abs(RelevoDeMentira.chao(x + 1, z) - nat);
					maior[0] = Math.max(maior[0], degrau);
					if (degrau > 2) {
						problemas.add(p + ": o degrau de " + (y2 - y) + " na mistura em (" + x + ", " + z + ")");
					}
				}
			}
		}
		return problemas;
	}

	@Test
	void oChaoVoltaAoNaturalSemDegrau() {
		List<String> p = new ArrayList<>();
		int[] maior = {0};
		for (PlantaDaPista pl : PLANTAS) {
			p.addAll(chao(pl, pl::alvo, maior));
		}
		semProblemas("o chão", p);
		System.out.printf(Locale.ROOT, "[medida] o chão de %d pistas: H em todo o núcleo, o natural depois da mistura, o maior degrau da mistura além do"
				+ " natural %d%n", PLANTAS.size(), maior[0]);
		// a prova: sem a mistura (o natural logo fora do núcleo), o degrau aparece em alguma pista
		int[] nada = {0};
		int reprovadas = 0;
		for (PlantaDaPista pl : PLANTAS) {
			reprovadas += chao(pl, (x, z, n) -> pl.sitio().noNucleo(x, z) ? pl.altura() : n, nada).isEmpty() ? 0 : 1;
		}
		assertTrue(reprovadas > 0, "a prova do chão");
	}

	/**
	 * O CHÃO DOS AVIÕES coerente com o leito: no lote e no acostamento, H nas duas hipóteses; o buraco (H − 1) só na pista, nas rodas e no
	 * pátio; o monte (H + 1) só no deserto; fora do núcleo, nada; o firme é o topo igual nas duas hipóteses sem objeto ('firme').
	 */
	static List<String> chaoDosAvioes(PlantaDaPista p, BiPredicate<Integer, Integer> firme, int[] conta) {
		List<String> problemas = new ArrayList<>();
		Sitio s = p.sitio();
		int[] a = s.caixa();
		int h = p.altura();
		for (int x = a[0] - 2; x <= a[2] + 2; x++) {
			for (int z = a[1] - 2; z <= a[3] + 2; z++) {
				int[] c = p.chaoDoAviao(x, z);
				Leito l = p.leito(x, z);
				if (!s.noNucleo(x, z)) {
					if (c != null) {
						problemas.add(p + ": o chão dos aviões fora do núcleo em (" + x + ", " + z + ")");
					}
					continue;
				}
				conta[0]++;
				int semDeserto = p.topo(x, z, false);
				int deserto = p.topo(x, z, true);
				if ((l == Leito.LOTE || l == Leito.ACOSTAMENTO) && (c[0] != h || c[1] != h && !p.monte(x, z, true))) {
					problemas.add(p + ": o lote ou o acostamento fora de H em (" + x + ", " + z + ")");
				}
				if (semDeserto > h || deserto > h + 1 || Math.min(semDeserto, deserto) < h - 1) {
					problemas.add(p + ": o topo " + semDeserto + "/" + deserto + " em (" + x + ", " + z + ")");
				}
				if (semDeserto == h - 1 || deserto == h - 1) {
					conta[1]++;
					if (l != Leito.PISTA && l != Leito.RODA && l != Leito.PATIO) {
						problemas.add(p + ": o buraco no " + l + " em (" + x + ", " + z + ")");
					}
				}
				conta[2] += p.coberta(x, z, true) ? 1 : 0;
				conta[3] += p.coberta(x, z, false) ? 1 : 0;
				conta[4] += l == Leito.RODA ? 1 : 0;
				boolean esperado = c[0] == c[1] && !p.objetoNa(x, z);
				if (firme.test(x, z) != esperado) {
					problemas.add(p + ": o firme errado em (" + x + ", " + z + ")");
				}
			}
		}
		return problemas;
	}

	@Test
	void oChaoDosAvioesBateComOLeito() {
		List<String> p = new ArrayList<>();
		int[] conta = new int[5];
		for (PlantaDaPista pl : PLANTAS) {
			p.addAll(chaoDosAvioes(pl, pl::firme, conta));
		}
		semProblemas("o chão dos aviões", p);
		System.out.printf(Locale.ROOT, "[medida] o chão dos aviões: %d colunas de núcleo, %d com buraco (%.1f%%), a duna cobre %.1f%% no deserto e %.1f%% fora"
				+ " dele, as trilhas das rodas em %.1f%%%n", conta[0], conta[1], 100.0 * conta[1] / conta[0], 100.0 * conta[2] / conta[0],
				100.0 * conta[3] / conta[0], 100.0 * conta[4] / conta[0]);
		assertTrue(conta[2] > conta[3], "mais duna no deserto");
		// a prova: o firme que diz sim em toda parte reprova
		PlantaDaPista pl = PLANTAS.get(0);
		assertFalse(chaoDosAvioes(pl, (x, z) -> true, new int[5]).isEmpty(), "a prova do firme");
	}

	// ================================================================================================= a trilha
	@Test
	void aTrilhaFogeDosLotesAEvitar() {
		int testadas = 0;
		int segunda = 0;
		for (PlantaDaPista pl : PLANTAS) {
			Sitio s = pl.sitio();
			assertNotNull(pl.trilha(), "sem lote a evitar, a trilha é a primeira: " + pl);
			assertTrue(java.util.Arrays.equals(s.trilhas().get(0), pl.trilha()));
			if (s.trilhas().size() < 2) {
				continue;
			}
			// um "posto" de 12 × 12 no meio da primeira trilha
			double[] t = s.trilhas().get(0);
			int mx = (int) Math.floor((t[0] + t[2]) / 2);
			int mz = (int) Math.floor((t[1] + t[3]) / 2);
			int[] lote = {mx - 6, mz - 6, mx + 5, mz + 5};
			PlantaDaPista outra = PlantaDaPista.de(s, povoados, desgaste, List.of(lote));
			testadas++;
			double[] e = outra.trilha();
			if (e == null) {
				continue;
			}
			segunda += java.util.Arrays.equals(e, s.trilhas().get(1)) ? 1 : 0;
			double comprimento = Math.hypot(e[2] - e[0], e[3] - e[1]);
			for (int i = 0; i <= (int) comprimento; i++) {
				double x = e[0] + (e[2] - e[0]) * i / Math.ceil(comprimento);
				double z = e[1] + (e[3] - e[1]) * i / Math.ceil(comprimento);
				double dx = Math.max(0, Math.max(lote[0] - x, x - (lote[2] + 1)));
				double dz = Math.max(0, Math.max(lote[1] - z, z - (lote[3] + 1)));
				assertTrue(Math.hypot(dx, dz) >= PlantaDaPista.LONGE_DO_LOTE + PlantaDaPista.MEIA_DA_TRILHA - 1e-6, "a trilha passa no posto: " + outra);
			}
			assertTrue(Roteador.distanciaAoSegmento(mx + 0.5, mz + 0.5, t[0], t[1], t[2], t[3]) < 2, "o posto fica na primeira trilha");
			assertFalse(PlantaDaPista.longeDosLotes(t, List.of(lote)), "a prova: a primeira trilha passa no posto");
		}
		System.out.printf(Locale.ROOT, "[medida] a trilha: com um posto no meio da primeira, %d pistas trocaram de trilha (%d pela segunda)%n", testadas,
				segunda);
		assertTrue(testadas > 10, "pistas com 2 trilhas: " + testadas);
	}

	@Test
	void aMesmaPlantaPedidaDeNovo() {
		for (PlantaDaPista pl : PLANTAS.subList(0, Math.min(20, PLANTAS.size()))) {
			PlantaDaPista outra = PlantaDaPista.de(pl.sitio(), povoados, desgaste, List.of());
			assertEquals(pl.objetos(), outra.objetos());
			assertEquals(pl.lugaresDeAviao(), outra.lugaresDeAviao());
			assertEquals(pl.hangar(), outra.hangar());
			int[] a = pl.sitio().caixa();
			for (int x = a[0]; x <= a[2]; x += 3) {
				for (int z = a[1]; z <= a[3]; z += 3) {
					assertEquals(pl.leito(x, z), outra.leito(x, z));
					assertTrue(java.util.Arrays.equals(pl.chaoDoAviao(x, z), outra.chaoDoAviao(x, z)));
				}
			}
		}
	}
}
