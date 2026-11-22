package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A FRENTE 4A (a decoração parte 3, a onda 4, 06 e 10/11/2026): o aeroporto por dentro, a base, a indústria por dentro e a lixeira seletiva.
 * <ul>
 * <li>NA REGRA DE ANTES (RegraDa4A.naRegraDeAntes): os 20 tipos da amostra do InterioresTest, o terminal e o presídio saem com as digitais do
 * main 105118e9 (as de antes, exatas);</li>
 * <li>COM A 4A, só mudam os lugares dela (o terminal, o presídio, a praça, a escola, o shopping, as casas com o quarto), e o LIMITE: nos
 * prédios, nas bases e na indústria, todo móvel de antes continua no lugar, menos os dos pedaços que a 4A refaz (a imigração, o free shop
 * e a revistaria cortados das alas do terminal; o vestiário e o laboratório da entrada da indústria); o novo fora deles é dela;</li>
 * <li>OS MÍNIMOS: cada bloco novo e cada variante dele na amostra, e as variantes novas dos de hoje; cada "onde" da linha contado à parte
 * (os do ONDE da 4A, a calçada do mercado, o metrô, o abrigo da avenida, o pé dos silos); e as FREQUÊNCIAS medidas (nenhum acima de 80%,
 * menos o que define o lugar: a cabine na imigração, a torre no free shop, o expositor na revistaria, o banco no vestiário);</li>
 * <li>A REGRA DO MUNDO na conta (o Volume: o ar e o piso, o bloco de cima do alto, a célula da frente do tombado comprido, a parede da de inox);
 * o alinhamento da conta da indústria com o turno; o CUSTO (só a medida).</li>
 * </ul>
 */
class Frente4ATest {
	/**
	 * A regra de antes da B4 dos ajustes da Alpha (22/11/2026: o passe final, nada dentro de nada): as provas desta classe afirmam o mundo de
	 * antes dela (as digitais, os limites, os mínimos); a prova da B4 é o NadaDentroDeNadaTest.
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaB4() {
		RegraDaSobreposicao.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaB4() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}

	/**
	 * As provas desta classe rodam na regra de antes da autoauditoria final da decoração parte 3 (13/11/2026: os tetos do hospital, do
	 * interrogatório, da sala de curativo, do coreto e da área de serviço e a cadeira do chefe; a prova dela é o AutoauditoriaDecoracaoTest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaAutoauditoria() {
		RegraDaAutoauditoria.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaAutoauditoria() {
		RegraDaAutoauditoria.naLinhaDoTeste(false);
	}

	/**
	 * As provas desta classe são as das frentes de antes, na regra de antes da 4S (12/11/2026: a 4S muda o hospital, a farmácia, a
	 * delegacia, o quartel, o presídio e os públicos do abrigo de mangueira; a prova dela é o Frente4STest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4S() {
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}

	/** As digitais do main 105118e9 (com a 3D): a régua da regra de antes da 4A. */
	static final Map<Tipo, Long> DO_MAIN = Map.ofEntries(Map.entry(Tipo.MERCADO, 0x8B30C2D4F96A52AEL), Map.entry(Tipo.FARMACIA, 0x0490CD40E4C9093FL),
			Map.entry(Tipo.LOJA, 0xE15CA3059E04328EL), Map.entry(Tipo.CONVENIENCIA, 0xD41193643985B557L), Map.entry(Tipo.POSTO, 0x3D6CD3B5B7E1810EL),
			Map.entry(Tipo.HOSPITAL, 0x483AA9260FADA879L), Map.entry(Tipo.TORRE, 0x2CB3D70F696D7FFAL), Map.entry(Tipo.PARQUE, 0xFADC3FCB233DDB63L),
			Map.entry(Tipo.PRACA, 0x36BC538C8AD7B32CL), Map.entry(Tipo.SHOPPING, 0x65619E9414C5D03BL), Map.entry(Tipo.ESCOLA, 0x59E1326387F6358DL),
			Map.entry(Tipo.IGREJA, 0x88D7EC2BC66A5C42L), Map.entry(Tipo.CASA, 0x5F6C066F41F6061CL), Map.entry(Tipo.SOBRADO, 0x82C36A9114CFBACBL),
			Map.entry(Tipo.EDIFICIO, 0x5DF399896C693C6AL), Map.entry(Tipo.DELEGACIA, 0xE91E7A20A953CBD6L), Map.entry(Tipo.BOMBEIROS, 0xB37B1591E2A0142CL),
			Map.entry(Tipo.BANCO, 0x1B0A473732927AB1L), Map.entry(Tipo.OFICINA, 0x03A43B063A50862FL), Map.entry(Tipo.FEIRA, 0xF19A08ADCF3CBAD5L));
	static final long TERMINAL_DO_MAIN = 0x4BB180509D4E6259L;
	static final long PRESIDIO_DO_MAIN = 0xDBD109E6EB459A9AL;
	/** Os tipos que a 4A pode mudar (os lugares dela na amostra do InterioresTest). */
	static final Set<Tipo> DA_4A = EnumSet.of(Tipo.PRACA, Tipo.PARQUE, Tipo.SHOPPING, Tipo.ESCOLA, Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.TORRE,
			Tipo.LOJA);
	/** Os blocos novos da 4A. */
	static final Set<Mobilia> NOVOS = EnumSet.copyOf(Presos4ATest.NOVOS);
	/** Os de hoje que a 4A troca no lugar (a variante do armário de aço e do baú; o estado aberto do armário que vira o oliva). */
	static final Set<Mobilia> TROCADOS = EnumSet.of(Mobilia.ARMARIO_DE_ACO, Mobilia.BAU_DE_PE_DE_CAMA);
	/** Os de hoje que a 4A põe fora dos pedaços dela (a caixa despachada, a central militar, os miúdos de verdade, o carrinho de mão, o EPI). */
	static final Set<Mobilia> DE_HOJE_POSTOS = EnumSet.of(Mobilia.CAIXA_DE_PAPELAO, Mobilia.CENTRAL_DE_RADIO, Mobilia.LATINHA, Mobilia.GARRAFA_PET,
			Mobilia.JORNAL_NO_CHAO, Mobilia.CARRINHO_DE_MAO, Mobilia.EPIS_LARGADOS, Mobilia.EXTINTOR, Mobilia.RELOGIO_DE_PAREDE,
			// o carrinho de bebê na fila do último voo (o corte da 2A)
			Mobilia.CARRINHO_DE_BEBE);
	/** O que define o lugar (pode passar de 80% dos cômodos dele: o cômodo nasce com o item). */
	static final Set<String> DEFINEM = Set.of("IMIGRACAO/CABINE_DE_IMIGRACAO", "FREE_SHOP/TORRE_DE_PERFUMES", "REVISTARIA/EXPOSITOR_DE_REVISTAS",
			"VESTIARIO/BANCO_DE_VESTIARIO", "VESTIARIO/ARMARIO_DE_BOMBEIRO");

	// ================================================================================================= a amostra

	/** Um prédio visto: o Volume, os cômodos, os ambientes finais e o mobiliado. */
	record Visto(Predio p, Volume v, List<Comodo> comodos, Interiores.Mobiliado mob) {
		Ambiente ambiente(int k) {
			return k >= 0 && k < this.mob.ambientes().size() ? this.mob.ambientes().get(k) : Ambiente.NENHUM;
		}

		/** O cômodo do móvel (o y do piso dele, ou do ar até 2 acima), ou -1. */
		int comodo(Interiores.Movel m) {
			for (int k = 0; k < this.comodos.size(); k++) {
				Comodo c = this.comodos.get(k);
				int dy = m.y() - this.p.piso() - c.y;
				if (dy >= 0 && dy <= 2 && c.contem(m.x() - this.p.x0(), m.z() - this.p.z0())) {
					return k;
				}
			}
			return -1;
		}
	}

	static Predio predio(Tipo t, SplittableRandom r) {
		return switch (t) {
			case TERMINAL -> InterioresDoAeroportoTest.terminal(r);
			case HANGAR -> InterioresDoAeroportoTest.hangar(r);
			case TORRE_DE_CONTROLE -> InterioresDoAeroportoTest.torre(r);
			case PRESIDIO -> Frente2ATest.presidio(r);
			default -> InterioresTest.predio(t, r);
		};
	}

	/** Os prédios da amostra de um tipo, um a um (nada guardado). */
	static void vistos(Tipo t, int n, long sal, java.util.function.Consumer<Visto> f) {
		SplittableRandom r = new SplittableRandom(0x4A4A_0000L ^ sal * 0x9E3779B97F4A7C15L ^ t.ordinal());
		for (int k = 0; k < n; k++) {
			Predio p = predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			f.accept(new Visto(p, v, Interiores.comodos(p, v), Interiores.mobiliado(p, v)));
		}
	}

	/** Os tipos da amostra e quantos de cada (os lugares da 4A). */
	static final Object[][] QUANTOS = {{Tipo.TERMINAL, 160}, {Tipo.HANGAR, 160}, {Tipo.TORRE_DE_CONTROLE, 120}, {Tipo.PRESIDIO, 60},
			{Tipo.PRACA, 240}, {Tipo.ESCOLA, 300}, {Tipo.SHOPPING, 40}, {Tipo.CASA, 300}, {Tipo.SOBRADO, 120}, {Tipo.EDIFICIO, 40}};

	static void grande(java.util.function.BiConsumer<Tipo, Visto> f) {
		for (Object[] q : QUANTOS) {
			Tipo t = (Tipo) q[0];
			vistos(t, (Integer) q[1], 1, x -> f.accept(t, x));
		}
	}

	private static String chave(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia();
	}

	// ================================================================================================= as digitais e o limite

	@Test
	void naRegraDeAntesAsDigitaisDoMain() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<Tipo, Long> d = RegraDa4A.naRegraDeAntes(() -> DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra()));
		long terminal = RegraDa4A.naRegraDeAntes(() -> Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1)));
		long presidio = RegraDa4A.naRegraDeAntes(() -> Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2)));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes da 4A: o terminal 0x%016XL, o presídio 0x%016XL%n", terminal, presidio);
		for (Tipo t : InterioresTest.TIPOS) {
			assertEquals(DO_MAIN.get(t), d.get(t), t + ": na regra de antes da 4A, a digital do main");
		}
		assertEquals(TERMINAL_DO_MAIN, terminal, "o terminal na regra de antes da 4A");
		assertEquals(PRESIDIO_DO_MAIN, presidio, "o presídio na regra de antes da 4A");
			return null;
		});
	}

	@Test
	void comA4ASoMudamOsLugaresDela() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<Tipo, Long> d = DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra());
		List<Tipo> mudaram = new ArrayList<>();
		Map<Tipo, List<Predio>> amostra = DigitaisDa2STest.amostra();
		for (Tipo t : InterioresTest.TIPOS) {
			if (!DO_MAIN.get(t).equals(d.get(t))) {
				mudaram.add(t);
				// o tipo que mudou tem um item da 4A na amostra (a mochila no quarto de cima da loja: a explicação da mudança)
				boolean temDela = false;
				for (Predio p : amostra.get(t)) {
					for (Interiores.Movel m : Interiores.mobiliado(p, Arquiteto.projetar(p, List.of())).moveis()) {
						temDela |= NOVOS.contains(m.mobilia());
					}
				}
				System.out.printf(Locale.ROOT, "[medida] com a 4A: %s 0x%016XL (com um item da 4A na amostra: %s)%n", t, d.get(t), temDela);
				assertTrue(DA_4A.contains(t) && temDela, "a 4A mudou os móveis de " + t);
			}
		}
		long terminal = Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1));
		long presidio = Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2));
		long esqueleto = Frente3DTest.digitalDoTipo(Tipo.ESQUELETO);
		long esqueletoAntes = RegraDa4A.naRegraDeAntes(() -> Frente3DTest.digitalDoTipo(Tipo.ESQUELETO));
		System.out.printf(Locale.ROOT, "[medida] com a 4A, mudaram %s; o terminal 0x%016XL, o presídio 0x%016XL%n", mudaram, terminal, presidio);
		assertTrue(terminal != TERMINAL_DO_MAIN && presidio != PRESIDIO_DO_MAIN, "a 4A não mudou o terminal e o presídio");
		for (Tipo t : List.of(Tipo.PRACA, Tipo.ESCOLA, Tipo.CASA)) {
			assertTrue(mudaram.contains(t), "a 4A não mudou " + t);
		}
		assertEquals(esqueletoAntes, esqueleto, "a 4A mudou o esqueleto");
			return null;
		});
	}

	/**
	 * O LIMITE NOS PRÉDIOS: todo móvel de antes continua no lugar (o mesmo móvel na mesma célula), menos os dos pedaços que a 4A corta e refaz (a
	 * imigração, o free shop, a revistaria) e as trocas dela (a variante no lugar); o novo fora dos pedaços é dela (os blocos novos e os de hoje
	 * que ela põe). Os cômodos de antes seguem na mesma ordem (a ala cortada no lugar dela, os pedaços no fim).
	 */
	@Test
	void oLimiteNosPredios() {
		int conferidos = 0;
		int novos = 0;
		int dosPedacos = 0;
		Map<Mobilia, Integer> foraDosPedacos = new TreeMap<>();
		for (Tipo t : List.of(Tipo.TERMINAL, Tipo.HANGAR, Tipo.TORRE_DE_CONTROLE, Tipo.PRESIDIO, Tipo.PRACA, Tipo.ESCOLA, Tipo.SHOPPING, Tipo.CASA,
				Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.LOJA, Tipo.MERCADO, Tipo.HOSPITAL)) {
			SplittableRandom r = new SplittableRandom(0x4A11_2026L ^ t.ordinal());
			int n = t == Tipo.EDIFICIO || t == Tipo.HOSPITAL || t == Tipo.SHOPPING ? 12 : 40;
			for (int k = 0; k < n; k++) {
				Predio p = predio(t, r);
				Volume v = Arquiteto.projetar(p, List.of());
				Interiores.Mobiliado antes = RegraDa4A.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
				List<Comodo> cAntes = RegraDa4A.naRegraDeAntes(() -> Interiores.comodos(p, v));
				Interiores.Mobiliado hoje = Interiores.mobiliado(p, v);
				Visto vh = new Visto(p, v, Interiores.comodos(p, v), hoje);
				assertTrue(vh.comodos().size() >= cAntes.size(), t + ": a 4A tirou um cômodo");
				Set<Long> dosCortes = new HashSet<>();
				for (int c = 0; c < vh.comodos().size(); c++) {
					Comodo cm = vh.comodos().get(c);
					if (c < cAntes.size()) {
						assertEquals(cAntes.get(c).y, cm.y, t + ": o cômodo " + c + " mudou de andar");
						continue;
					}
					assertTrue(cm.zona != null && cm.zona.da4A(), t + ": um cômodo novo que não é pedaço da 4A");
					for (int i : cm.celulas) {
						dosCortes.add(((long) cm.y << 40) ^ ((long) (i % cm.largura) << 20) ^ (i / cm.largura));
					}
				}
				// a ala cortada (a de antes, inteira: o pós-passe dela lê o cômodo menor) também é da 4A
				for (Comodo cm : vh.comodos()) {
					if (cm.antesDoCorte != null) {
						for (int i : cm.antesDoCorte.celulas) {
							dosCortes.add(((long) cm.y << 40) ^ ((long) (i % cm.largura) << 20) ^ (i / cm.largura));
						}
					}
				}
				Set<String> deHoje = new HashSet<>();
				for (Interiores.Movel m : hoje.moveis()) {
					deHoje.add(chave(m));
				}
				Set<String> deAntes = new HashSet<>();
				for (Interiores.Movel m : antes.moveis()) {
					deAntes.add(chave(m));
					if (deHoje.contains(chave(m))) {
						conferidos++;
						continue;
					}
					int ly = m.y() - p.piso();
					boolean noCorte = false;
					for (int dy = 0; dy <= 2 && !noCorte; dy++) {
						noCorte = dosCortes.contains(((long) (ly - dy) << 40) ^ ((long) (m.x() - p.x0()) << 20) ^ (m.z() - p.z0()));
					}
					assertTrue(noCorte, t + ": o móvel de antes saiu de um cômodo que a 4A não refaz: " + m);
					dosPedacos++;
				}
				for (Interiores.Movel m : hoje.moveis()) {
					if (deAntes.contains(chave(m))) {
						continue;
					}
					int c = vh.comodo(m);
					if (c >= cAntes.size() || c >= 0 && vh.comodos().get(c).antesDoCorte != null) {
						continue;
					}
					boolean dela = NOVOS.contains(m.mobilia()) || DE_HOJE_POSTOS.contains(m.mobilia()) || TROCADOS.contains(m.mobilia());
					assertTrue(dela, t + ": o novo num cômodo que a 4A não refaz não é dela: " + m);
					foraDosPedacos.merge(m.mobilia(), 1, Integer::sum);
					novos++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 4A nos prédios: %d móveis de antes no lugar, %d dos pedaços refeitos, %d novos fora dos pedaços %s%n",
				conferidos, dosPedacos, novos, foraDosPedacos);
		assertTrue(conferidos > 5000 && novos > 0, "a amostra do limite é pequena");
	}

	/** O LIMITE NAS BASES: os mesmos móveis nos mesmos lugares (a 4A só troca a variante e o estado no lugar) e os novos dela. */
	@Test
	void oLimiteNasBases() {
		int conferidos = 0;
		int trocados = 0;
		Map<Mobilia, Integer> novos = new TreeMap<>();
		for (Porte pt : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				int kk = k;
				InterioresDaBase.Mobiliada antes = RegraDa4A.naRegraDeAntes(() -> InterioresDaBaseTest.base(pt, kk));
				InterioresDaBase.Mobiliada hoje = InterioresDaBaseTest.base(pt, k);
				// nenhum da 4A na célula de um militar da 2S (o bloco das Ruínas no chão: o Mobiliar não o poria)
				Set<String> dosMilitares = new HashSet<>();
				for (InterioresDaBase.Emprestado e : hoje.militares()) {
					dosMilitares.add(e.x() + "," + e.y() + "," + e.z());
				}
				Map<String, Interiores.Movel> deHoje = new HashMap<>();
				for (Interiores.Movel m : hoje.moveis()) {
					deHoje.put(chave(m), m);
				}
				Set<String> deAntes = new HashSet<>();
				for (Interiores.Movel m : antes.moveis()) {
					deAntes.add(chave(m));
					Interiores.Movel h = deHoje.get(chave(m));
					assertTrue(h != null, pt + ": o móvel de antes saiu da base: " + m);
					conferidos++;
					if (!h.equals(m)) {
						assertTrue(TROCADOS.contains(m.mobilia()), pt + ": a 4A trocou um móvel que não é dela: " + m + " -> " + h);
						trocados++;
					}
				}
				for (Interiores.Movel m : hoje.moveis()) {
					if (!deAntes.contains(chave(m))) {
						assertTrue(NOVOS.contains(m.mobilia()) || DE_HOJE_POSTOS.contains(m.mobilia()), pt + ": o novo da base não é da 4A: " + m);
						assertTrue(!dosMilitares.contains(m.x() + "," + m.y() + "," + m.z()), pt + ": o da 4A na célula de um militar: " + m);
						novos.merge(m.mobilia(), 1, Integer::sum);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 4A nas bases: %d móveis de antes no lugar, %d trocados no lugar, os novos %s%n", conferidos,
				trocados, novos);
		assertTrue(conferidos > 1000 && trocados > 0 && !novos.isEmpty(), "a amostra das bases é pequena");
	}

	/** Uma obra da amostra da indústria (a do InterioresDaIndustriaTest.digitais: a entrada e cada planta). */
	record ObraDaAmostra(String nome, Obra.Pronta obra, InterioresDaIndustria.DeQue de, long semente, double estado) {
	}

	/** As obras da amostra da indústria (as 40 sementes do InterioresDaIndustriaTest e mais 'mais'), uma a uma. */
	static void obras(int quantas, java.util.function.Consumer<ObraDaAmostra> f) {
		SplittableRandom r = new SplittableRandom(2026_10_18L);
		for (int k = 0; k < quantas; k++) {
			long semente = r.nextLong();
			double estado = 0.2 + 0.75 * r.nextDouble();
			f.accept(new ObraDaAmostra("ENTRADA", Desenhos.entrada(150, 50, 75, r.nextBoolean() ? 1 : -1, semente, estado).obra(),
					InterioresDaIndustria.DeQue.ENTRADA, semente, estado));
			for (TipoDePlanta t : TipoDePlanta.values()) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(12) : 64 + r.nextInt(36);
				int lv = 64 + r.nextInt(28);
				f.accept(new ObraDaAmostra(t.name(), Desenhos.planta(t, lu, lv, semente ^ t.ordinal(), estado).obra(), InterioresDaIndustria.deQue(t),
						semente, estado));
			}
		}
	}

	/**
	 * O LIMITE NA INDÚSTRIA: os móveis de antes no lugar (a mesma célula, o mesmo móvel), menos os do vestiário e do laboratório refeitos; o novo
	 * fora deles é da 4A; e a conta sem o turno é o começo da conta com ele (o retoque da 3I no mundo lê as duas alinhadas: a 4A antes do turno).
	 */
	@Test
	void oLimiteNaIndustria() {
		int[] n = new int[4];
		Map<Mobilia, Integer> novos = new TreeMap<>();
		obras(60, o -> {
			List<Interiores.Movel> antes = RegraDa4A.naRegraDeAntes(() -> InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado()));
			List<Interiores.Movel> hoje = InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado());
			Volume v = InterioresDaIndustria.volume(o.obra());
			List<Comodo> comodos = Comodos.de(v);
			Ambiente[] amb = InterioresDaIndustria.ambientes(o.de(), comodos);
			Industria4A.Contexto ctx = Industria4A.contexto(o.obra(), o.de(), o.semente(), comodos, amb);
			Set<Long> refeitas = new HashSet<>();
			for (int k = 0; k < comodos.size(); k++) {
				if (ctx.ambientes()[k] != amb[k]) {
					Comodo c = comodos.get(k);
					for (int i : c.celulas) {
						refeitas.add(Industria3I.chave(i % c.largura, c.y, i / c.largura));
					}
				}
			}
			Set<String> deHoje = new HashSet<>();
			Set<Long> celulas = new HashSet<>();
			for (Interiores.Movel m : hoje) {
				deHoje.add(chave(m));
				// a regra do Frente3ITest com a 4A: nunca dois na mesma célula
				assertTrue(celulas.add(Industria3I.chave(m.x(), m.y(), m.z())), o.nome() + ": dois na mesma célula: " + m);
			}
			Set<String> deAntes = new HashSet<>();
			for (Interiores.Movel m : antes) {
				deAntes.add(chave(m));
				if (deHoje.contains(chave(m))) {
					n[0]++;
				} else {
					assertTrue(refeitas.contains(Industria3I.chave(m.x(), m.y(), m.z())), o.nome() + ": o móvel de antes saiu fora do refeito: " + m);
					n[1]++;
				}
			}
			for (Interiores.Movel m : hoje) {
				if (deAntes.contains(chave(m)) || refeitas.contains(Industria3I.chave(m.x(), m.y(), m.z()))) {
					continue;
				}
				assertTrue(NOVOS.contains(m.mobilia()) || DE_HOJE_POSTOS.contains(m.mobilia()), o.nome() + ": o novo da indústria não é da 4A: " + m);
				novos.merge(m.mobilia(), 1, Integer::sum);
			}
			// o turno: a conta sem ele é o começo da conta com ele (as mesmas células, na mesma ordem)
			if (o.de() == InterioresDaIndustria.DeQue.SILOS || o.de() == InterioresDaIndustria.DeQue.QUIMICA
					|| o.de() == InterioresDaIndustria.DeQue.METALURGICA) {
				List<Interiores.Movel> comTurno = InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado(), true);
				assertTrue(comTurno.size() >= hoje.size(), o.nome() + ": o turno tirou móveis");
				for (int i = 0; i < hoje.size(); i++) {
					Interiores.Movel a = hoje.get(i);
					Interiores.Movel b = comTurno.get(i);
					assertTrue(a.x() == b.x() && a.y() == b.y() && a.z() == b.z() && a.mobilia() == b.mobilia(),
							o.nome() + ": a conta com o turno desalinhou no " + i + ": " + a + " / " + b);
				}
				n[2]++;
			}
		});
		System.out.printf(Locale.ROOT, "[medida] o limite da 4A na indústria: %d móveis de antes no lugar, %d dos refeitos, %d obras com o turno conferidas; os novos %s%n",
				n[0], n[1], n[2], novos);
		assertTrue(n[0] > 2000 && n[2] > 0 && !novos.isEmpty(), "a amostra da indústria é pequena");
	}

	// ================================================================================================= os mínimos e as frequências

	/** A contagem de uma linha: as variantes, os lugares ("onde") e o que define cada variante. */
	static final class Conta {
		final Map<Mobilia, int[]> variantes = new EnumMap<>(Mobilia.class);
		final Map<String, Integer> onde = new TreeMap<>();
		final Map<String, Integer> lugares = new TreeMap<>();
		final Map<String, Integer> itens = new TreeMap<>();

		void item(Mobilia m, int variante, Mobilia.Estado e, String onde) {
			this.variantes.computeIfAbsent(m, q -> new int[16])[Math.max(0, Math.min(15, variante))]++;
			this.onde.merge(m.name() + "@" + onde, 1, Integer::sum);
			if (m == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && e == Mobilia.Estado.TOMBADO && variante <= 2) {
				this.onde.merge("SELETIVA_TOMBADA@" + onde, 1, Integer::sum);
			}
		}
	}

	/** Conta os da 4A num prédio visto: cada item novo (e as variantes novas dos de hoje) pelo ambiente do cômodo. */
	static void contar(Conta c, Visto x) {
		Map<Integer, Set<Mobilia>> porComodo = new HashMap<>();
		for (Interiores.Movel m : x.mob().moveis()) {
			int k = x.comodo(m);
			String a = x.ambiente(k).name();
			if (NOVOS.contains(m.mobilia()) || TROCADOS.contains(m.mobilia()) && m.variante() > 0
					|| (m.mobilia() == Mobilia.CAIXA_DE_PAPELAO || m.mobilia() == Mobilia.ARMARIO_DE_BOMBEIRO) && m.variante() > 0) {
				c.item(m.mobilia(), m.variante(), m.estado(), a);
				porComodo.computeIfAbsent(k, q -> EnumSet.noneOf(Mobilia.class)).add(m.mobilia());
			}
		}
		for (int k = 0; k < x.comodos().size(); k++) {
			String a = x.ambiente(k).name();
			c.lugares.merge(a, 1, Integer::sum);
			for (Mobilia m : porComodo.getOrDefault(k, Set.of())) {
				c.itens.merge(a + "/" + m.name(), 1, Integer::sum);
			}
		}
	}

	/** Conta os da 4A na indústria (o ambiente pelo cômodo do contexto da 4A; o de fora dos cômodos é o pé dos silos). */
	static void contarIndustria(Conta c, ObraDaAmostra o) {
		List<Interiores.Movel> l = InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado());
		Volume v = InterioresDaIndustria.volume(o.obra());
		List<Comodo> comodos = Comodos.de(v);
		Ambiente[] amb = InterioresDaIndustria.ambientes(o.de(), comodos);
		Industria4A.Contexto ctx = Industria4A.contexto(o.obra(), o.de(), o.semente(), comodos, amb);
		Map<Integer, Set<Mobilia>> porComodo = new HashMap<>();
		for (Interiores.Movel m : l) {
			int k = -1;
			for (int q = 0; q < comodos.size() && k < 0; q++) {
				k = comodos.get(q).y == m.y() && comodos.get(q).contem(m.x(), m.z()) ? q : -1;
			}
			String a = k < 0 ? "PE_DOS_SILOS" : ctx.ambientes()[k].name() + "@" + o.de();
			boolean vestiario = m.mobilia() == Mobilia.ARMARIO_DE_BOMBEIRO && m.variante() > 0;
			if (NOVOS.contains(m.mobilia()) || vestiario || k >= 0 && ctx.ambientes()[k] == Ambiente.VESTIARIO) {
				c.item(m.mobilia(), m.variante(), m.estado(), a);
				porComodo.computeIfAbsent(k, q -> EnumSet.noneOf(Mobilia.class)).add(m.mobilia());
			}
		}
		for (int k = 0; k < comodos.size(); k++) {
			String a = ctx.ambientes()[k].name() + "@" + o.de();
			c.lugares.merge(a, 1, Integer::sum);
			for (Mobilia m : porComodo.getOrDefault(k, Set.of())) {
				c.itens.merge(a + "/" + m.name(), 1, Integer::sum);
			}
		}
		// a CASA DE COMANDO de verdade da subestação (o lugar do banco de baterias na ficha IN 18): o escritório com os móveis de antes e uma
		// parede livre. A subestação tem outros vãos fechados que o Comodos lê como cômodos e o ambiente dá como escritório, sem nenhuma parede
		// livre (o banco nunca cabe neles): contados com eles, o banco saía em 12% "das salas da subestação" (o julgamento de 12/11/2026)
		if (o.de() == InterioresDaIndustria.DeQue.SUBESTACAO) {
			List<Interiores.Movel> antes = RegraDa4A.naRegraDeAntes(() -> InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado()));
			for (int k = 0; k < comodos.size(); k++) {
				if (ctx.ambientes()[k] != Ambiente.ESCRITORIO_DA_INDUSTRIA) {
					continue;
				}
				Comodo cc = comodos.get(k);
				Interiores.Arranjo q = new Interiores.Arranjo(cc, 0.6, false, new SplittableRandom(1), Predio.Frente.NORTE, ctx.ambientes()[k]);
				int deAntes = 0;
				for (Interiores.Movel m : antes) {
					if (m.y() == cc.y && cc.contem(m.x(), m.z())) {
						q.ocupa[m.z() * cc.largura + m.x()] = m.mobilia();
						deAntes++;
					}
				}
				if (deAntes == 0 || q.encostos(false).isEmpty()) {
					continue;
				}
				c.lugares.merge("CASA_DE_COMANDO@SUBESTACAO", 1, Integer::sum);
				if (porComodo.getOrDefault(k, Set.of()).contains(Mobilia.BANCO_DE_BATERIAS)) {
					c.itens.merge("CASA_DE_COMANDO@SUBESTACAO/BANCO_DE_BATERIAS", 1, Integer::sum);
				}
			}
		}
		for (Industria3I.NaParede w : InterioresDaIndustria.daParede(o.obra(), o.de(), o.semente(), o.estado())) {
			if (w.mobilia() == Mobilia.EXTINTOR || w.mobilia() == Mobilia.RELOGIO_DE_PAREDE) {
				c.onde.merge(w.mobilia().name() + "@industria", 1, Integer::sum);
			}
		}
	}

	/**
	 * Conta os macacos debaixo da asa dos hangares dos aeroportos do mundo de teste (até 10 aeroportos em volta das 7 cidades): {aeroportos,
	 * hangares, hangares com o avião, hangares com o macaco, macacos}. Cada macaco é provado debaixo do avião: a célula do avião a 2 blocos do
	 * chão, o ar no bloco dele e no de cima, dentro do hangar.
	 */
	static int[] contarAsas(Conta c) {
		Rodovias r = LixoNasRuasTest.mundo();
		int[] n = new int[5];
		Set<Long> vistos = new HashSet<>();
		for (Povoado cidade : LixoNasRuasTest.cidades()) {
			for (com.devilsden.ruinas.cidade.PlantaDoAeroporto pa : r.aeroportos().perto(cidade.x() - 24000, cidade.z() - 24000, cidade.x() + 24000,
					cidade.z() + 24000, 0)) {
				if (n[0] >= 10 || !vistos.add(pa.sitio().semente())) {
					continue;
				}
				n[0]++;
				Set<Long> aviao = com.devilsden.carros.Avioes.doAeroporto(pa, r).celulas();
				for (Predio p : pa.predios()) {
					if (p.tipo() != Tipo.HANGAR) {
						continue;
					}
					n[1]++;
					int y = p.piso() + 1;
					boolean comAviao = false;
					for (int x = p.x0(); x <= p.x1() && !comAviao; x++) {
						for (int z = p.z0(); z <= p.z1() && !comAviao; z++) {
							comAviao = aviao.contains(com.devilsden.carros.Montagem.chave(x, y + 2, z));
						}
					}
					n[2] += comAviao ? 1 : 0;
					List<Interiores.Movel> l = Aeroporto4A.debaixoDasAsas(r, pa, p);
					n[3] += l.isEmpty() ? 0 : 1;
					for (Interiores.Movel m : l) {
						n[4]++;
						assertTrue(p.contem(m.x(), m.z()) && m.y() == y && m.variante() == 5, "o macaco debaixo da asa fora do hangar: " + m);
						assertTrue(aviao.contains(com.devilsden.carros.Montagem.chave(m.x(), y + 2, m.z()))
								&& !aviao.contains(com.devilsden.carros.Montagem.chave(m.x(), y + 1, m.z()))
								&& !aviao.contains(com.devilsden.carros.Montagem.chave(m.x(), y, m.z())), "o macaco debaixo da asa sem o avião em cima: " + m);
						c.item(m.mobilia(), m.variante(), m.estado(), "debaixo_da_asa");
					}
				}
			}
		}
		return n;
	}

	@Test
	void oMacacoDebaixoDaAsaNoMundo() {
		// a conta do MUNDO (o plano dos aviões dos Carros): só no hangar com o avião, debaixo dele; a conta do prédio não tem a variante 5
		int[] n = contarAsas(new Conta());
		System.out.printf(Locale.ROOT, "[medida] o macaco debaixo da asa: %d aeroportos, %d hangares, %d com o avião, %d com o macaco (%d macacos)%n", n[0],
				n[1], n[2], n[3], n[4]);
		assertTrue(n[4] > 0, "nenhum macaco debaixo da asa nos hangares do mundo de teste");
		int[] v5 = new int[1];
		vistos(Tipo.HANGAR, 160, 1, x -> {
			for (Interiores.Movel m : x.mob().moveis()) {
				v5[0] += m.mobilia() == Mobilia.MACACO_DE_AVIAO && m.variante() == 5 ? 1 : 0;
			}
		});
		assertEquals(0, v5[0], "a variante 5 na conta do prédio (ela é a do mundo)");
	}

	/** Conta os da 4A nas bases (o ambiente de cada móvel). */
	static void contarBases(Conta c) {
		for (Porte pt : Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				InterioresDaBase.Mobiliada b = InterioresDaBaseTest.base(pt, k);
				for (int i = 0; i < b.moveis().size(); i++) {
					Interiores.Movel m = b.moveis().get(i);
					if (NOVOS.contains(m.mobilia()) || TROCADOS.contains(m.mobilia()) && m.variante() > 0
							|| m.mobilia() == Mobilia.CENTRAL_DE_RADIO && m.variante() >= 3) {
						c.item(m.mobilia(), m.variante(), m.estado(), b.ambientes().get(i).name() + "@base");
					}
				}
			}
		}
	}

	/** Conta as lixeiras do metrô (a base 10) nos metrôs da amostra do Frente3ITest. */
	static int contarMetro(Conta c) {
		Povoados povoados = new Povoados(91, (x, z) -> false);
		double[] pesos = {25, 25, 25, 25};
		int metros = 0;
		for (long semente = 1; metros < 20 && semente < 400; semente++) {
			Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			com.devilsden.ruinas.estrada.Greide g = new com.devilsden.ruinas.estrada.Greide(
					(x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			PlantaDoMetro metro = com.devilsden.ruinas.cidade.PlantaDaMetropole.de(m, povoados, g, List.of(), pesos).metro();
			if (metro == null) {
				continue;
			}
			metros++;
			Set<Long> vistas = new HashSet<>();
			for (int x0 = 5000 - 640; x0 < 5000 + 640; x0 += 256) {
				for (int z0 = -3000 - 640; z0 < -3000 + 640; z0 += 256) {
					for (Rua4A.NoMetro l : Rua4A.doMetro(metro, x0, z0, x0 + 255, z0 + 255)) {
						if (vistas.add(Metro3I.chave(l.x(), l.z()))) {
							c.item(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, l.variante(), l.estado(), l.onde().name());
							if (l.parede()) {
								c.onde.merge("LIXEIRA_DE_COLETA_SELETIVA@metro_parede", 1, Integer::sum);
							}
						}
					}
				}
			}
		}
		return metros;
	}

	/** Conta as do mundo de teste (o LixoNasRuasTest.mundo): a lixeira no abrigo da avenida e na calçada do mercado. */
	static int[] contarCidades(Conta c) {
		Rodovias r = LixoNasRuasTest.mundo();
		int[] n = new int[6];
		// os mercados: as 7 cidades e mais as vilas e as metrópoles das células em volta (o mercado é raro: a calçada dele mais ainda)
		List<Povoado> comMercado = new ArrayList<>(LixoNasRuasTest.cidades());
		for (int cx = 12; cx < 40 && comMercado.size() < 40; cx++) {
			for (int cz = 12; cz < 40 && comMercado.size() < 40; cz++) {
				Povoado v = r.povoados().noDaCelula(cx, cz);
				if (v != null && v.tipo() == Povoados.Tipo.VILA && !comMercado.contains(v)) {
					comMercado.add(v);
				}
			}
		}
		for (Povoado cidade : comMercado) {
			boolean metropole = cidade.tipo() == Povoados.Tipo.METROPOLE;
			Planta planta = metropole ? r.plantaDaMetropole(cidade) : r.planta(cidade);
			for (Predio p : planta.predios()) {
				if (p.tipo() != Tipo.MERCADO) {
					continue;
				}
				n[0]++;
				for (Interiores.Movel m : Rua4A.daCalcada(r, planta, p, List.of())) {
					c.item(m.mobilia(), m.variante(), m.estado(), "calcada_do_mercado");
					n[1]++;
				}
			}
		}
		for (Povoado cidade : LixoNasRuasTest.cidades()) {
			if (cidade.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			int raio = cidade.raio() + 16;
			for (int x0 = Math.floorDiv(cidade.x() - raio, 16) * 16; x0 <= cidade.x() + raio; x0 += 16) {
				for (int z0 = Math.floorDiv(cidade.z() - raio, 16) * 16; z0 <= cidade.z() + raio; z0 += 16) {
					for (Rua3I.Item i : Rua3I.daRua(r, x0, z0)) {
						if (i.mobilia() == Mobilia.LIXEIRA_DE_COLETA_SELETIVA) {
							c.item(i.mobilia(), i.variante(), i.estado(), "abrigo_da_avenida");
							n[2]++;
						}
					}
				}
			}
		}
		// a cadeira de fio em volta das mesas da calçada da 3I (o corte da 3D): as mesas, os prédios com uma de fio e as cadeiras de fio (as 7
		// cidades e as vilas dos mercados: a mesa é rara)
		for (Povoado cidade : comMercado) {
			Planta planta = cidade.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(cidade) : r.planta(cidade);
			int k = 0;
			for (Predio p : planta.predios()) {
				if (k++ >= 1500) {
					break;
				}
				List<Rua3I.Item> itens = Rua3I.itensDoPredio(r, planta, p);
				long mesas = itens.stream().filter(i -> i.mobilia() == Mobilia.MESA_DE_BAR).count();
				long deFio = itens.stream().filter(i -> i.mobilia() == Mobilia.CADEIRA_DE_FIO).count();
				n[3] += (int) mesas;
				n[4] += mesas > 0 && deFio > 0 ? 1 : 0;
				n[5] += (int) deFio;
				for (Rua3I.Item i : itens) {
					if (i.mobilia() == Mobilia.CADEIRA_DE_FIO) {
						c.item(i.mobilia(), i.variante(), i.estado(), "mesa_da_calcada");
					}
				}
			}
		}
		return n;
	}

	/**
	 * OS MÍNIMOS E AS FREQUÊNCIAS: cada bloco novo e cada variante dele (e as variantes novas dos de hoje) na amostra (os prédios, as bases, a
	 * indústria, o metrô e as cidades do mundo de teste); cada "onde" da linha contado à parte; o que define cada variante (a lista do pedido);
	 * nenhum acima de 80% dos cômodos do lugar, menos o que define o lugar.
	 */
	@Test
	void osMinimosEAsFrequencias() {
		Conta c = new Conta();
		int[] terminais = new int[4];
		// e mais terminais (o medidor do portão e as cores dele: 12 variantes)
		vistos(Tipo.TERMINAL, 240, 7, x -> contar(c, x));
		grande((t, x) -> {
			contar(c, x);
			if (t == Tipo.TERMINAL) {
				terminais[0]++;
				terminais[1] += x.p().andares() >= 3 ? 1 : 0;
				terminais[2] += x.mob().ambientes().contains(Ambiente.IMIGRACAO) ? 1 : 0;
				terminais[3] += x.mob().ambientes().contains(Ambiente.FREE_SHOP) ? 1 : 0;
			}
		});
		contarBases(c);
		int[] industria = new int[2];
		obras(80, o -> {
			contarIndustria(c, o);
			industria[0]++;
		});
		int metros = contarMetro(c);
		int[] cidades = contarCidades(c);
		// o macaco erguido debaixo da asa (a variante 5): a conta do mundo, nos hangares com o avião (oMacacoDebaixoDaAsaNoMundo)
		contarAsas(c);
		System.out.printf(Locale.ROOT, "[medida] os terminais: %d (%d internacionais), %d com a imigração, %d com o free shop; %d obras da indústria; %d metrôs; "
				+ "%d mercados (%d lixeiras na calçada), %d lixeiras nos abrigos da avenida%n", terminais[0], terminais[1], terminais[2], terminais[3],
				industria[0], metros, cidades[0], cidades[1], cidades[2]);
		System.out.printf(Locale.ROOT, "[medida] as mesas da calçada da 3I: %d mesas, %d prédios com a cadeira de fio (%d cadeiras de fio)%n", cidades[3],
				cidades[4], cidades[5]);
		assertTrue(cidades[5] > 0, "nenhuma cadeira de fio nas mesas da calçada");
		// os promovidos da indústria (o refazer da 4A): o vestiário e o laboratório (o corte da 2S) nas entradas (uma por obra, com o refeitório)
		int entradas = c.lugares.getOrDefault("REFEITORIO@ENTRADA", 0);
		int vestiarios = c.lugares.getOrDefault("VESTIARIO@ENTRADA", 0);
		int laboratorios = c.lugares.getOrDefault("LABORATORIO@ENTRADA", 0);
		System.out.printf(Locale.ROOT, "[medida] a indústria por dentro: %d entradas, o vestiário em %d, o laboratório em %d%n", entradas, vestiarios,
				laboratorios);
		assertTrue(vestiarios > 0 && laboratorios > 0, "o vestiário ou o laboratório sem nenhum na indústria");
		int casas = c.lugares.getOrDefault("CASA_DE_COMANDO@SUBESTACAO", 0);
		int comBaterias = c.itens.getOrDefault("CASA_DE_COMANDO@SUBESTACAO/BANCO_DE_BATERIAS", 0);
		System.out.printf(Locale.ROOT, "[medida] o banco de baterias nas casas de comando da subestação: %d de %d%n", comBaterias, casas);
		assertTrue(casas > 0 && comBaterias > 0, "nenhum banco de baterias nas casas de comando da subestação");
		List<String> zeros = new ArrayList<>();
		for (Mobilia m : NOVOS) {
			int[] v = c.variantes.get(m);
			System.out.printf(Locale.ROOT, "[medida] %s: as variantes %s%n", m, v == null ? "[]" : java.util.Arrays.toString(v));
			for (int k = 0; k < m.variantes(); k++) {
				if (v == null || v[k] == 0) {
					zeros.add(m + " " + k);
				}
			}
		}
		for (Mobilia m : List.of(Mobilia.ARMARIO_DE_ACO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.BAU_DE_PE_DE_CAMA, Mobilia.ARMARIO_DE_BOMBEIRO)) {
			int[] v = c.variantes.get(m);
			System.out.printf(Locale.ROOT, "[medida] %s (as de hoje com as novas): %s%n", m, v == null ? "[]" : java.util.Arrays.toString(v));
			for (int k = 1; k < m.variantes(); k++) {
				if (v == null || v[k] == 0) {
					zeros.add(m + " " + k);
				}
			}
		}
		for (Map.Entry<String, Integer> e : c.onde.entrySet()) {
			System.out.printf(Locale.ROOT, "[medida]   onde: %s %d%n", e.getKey(), e.getValue());
		}
		// cada "onde" da linha à parte (o ONDE da 4A e os de fora dos cômodos)
		Set<String> ondes = new HashSet<>();
		for (String k : c.onde.keySet()) {
			ondes.add(k.contains("@") ? k.substring(0, k.indexOf('@') + 1) + k.substring(k.indexOf('@') + 1).split("@")[0] : k);
		}
		for (Map.Entry<Mobilia, Set<Ambiente>> e : Interiores4A.onde().entrySet()) {
			if (!NOVOS.contains(e.getKey())) {
				continue;
			}
			for (Ambiente a : e.getValue()) {
				if (!ondes.contains(e.getKey().name() + "@" + a.name())) {
					zeros.add(e.getKey() + " em " + a);
				}
			}
		}
		for (String fora : List.of("LIXEIRA_DE_COLETA_SELETIVA@calcada_do_mercado", "LIXEIRA_DE_COLETA_SELETIVA@abrigo_da_avenida",
				"LIXEIRA_DE_COLETA_SELETIVA@metro_parede", "MIUDOS_DOS_SILOS@PE_DOS_SILOS",
				"EXTINTOR@industria", "RELOGIO_DE_PAREDE@industria")) {
			if (!c.onde.containsKey(fora)) {
				zeros.add(fora);
			}
		}
		// o que define cada variante (a lista do pedido; os índices da ficha da 4A no Mobilia)
		int[][] define = {{Mobilia.CALDEIRAO_BASCULANTE.ordinal(), 1}, {Mobilia.CALDEIRAO_BASCULANTE.ordinal(), 4},
				{Mobilia.PLATAFORMA_DE_MANUTENCAO.ordinal(), 4}, {Mobilia.CONSOLE_DE_RADAR.ordinal(), 2}, {Mobilia.ARMARIO_DE_ACO.ordinal(), 3},
				{Mobilia.ESTEIRA_ROLANTE_PLANA.ordinal(), 2}, {Mobilia.MAQUINA_DE_EMBALAR_MALAS.ordinal(), 3}, {Mobilia.GUARDA_VOLUMES.ordinal(), 6},
				{Mobilia.TORRE_DE_PERFUMES.ordinal(), 1}, {Mobilia.EXPOSITOR_DE_REVISTAS.ordinal(), 1}, {Mobilia.CABINE_DE_IMIGRACAO.ordinal(), 1},
				{Mobilia.MACACO_DE_AVIAO.ordinal(), 5}, {Mobilia.CAIXA_DE_PAPELAO.ordinal(), 4}, {Mobilia.MEDIDOR_DE_BAGAGEM.ordinal(), 1},
				{Mobilia.MOCHILA.ordinal(), 6}, {Mobilia.REATOR_DE_AGITACAO.ordinal(), 3}, {Mobilia.ENSACADEIRA.ordinal(), 3},
				{Mobilia.BANCO_DE_BATERIAS.ordinal(), 2}, {Mobilia.ARMARIO_DE_BOMBEIRO.ordinal(), 3}};
		for (int[] d : define) {
			int[] v = c.variantes.get(Mobilia.values()[d[0]]);
			if (v == null || v[d[1]] == 0) {
				zeros.add("o que define: " + Mobilia.values()[d[0]] + " " + d[1]);
			}
		}
		if (!c.onde.keySet().stream().anyMatch(k -> k.startsWith("SELETIVA_TOMBADA@"))) {
			zeros.add("o que define: a seletiva tombada");
		}
		// as frequências: a fração dos cômodos do lugar com o item; nenhum acima de 80% (o que define o lugar pode)
		List<String> altos = new ArrayList<>();
		for (Map.Entry<String, Integer> e : c.itens.entrySet()) {
			String[] am = e.getKey().split("/");
			int l = c.lugares.getOrDefault(am[0], 0);
			if (l == 0) {
				continue;
			}
			double f = (double) e.getValue() / l;
			System.out.printf(Locale.ROOT, "[medida]   %s em %d de %d %s (%.1f%%)%n", am[1], e.getValue(), l, am[0], 100 * f);
			String lugar = am[0].contains("@") ? am[0].substring(0, am[0].indexOf('@')) : am[0];
			if (f > 0.8 && l >= 20 && !DEFINEM.contains(lugar + "/" + am[1])) {
				altos.add(e.getKey() + " " + Math.round(100 * f) + "%");
			}
		}
		assertTrue(zeros.isEmpty(), "os zeros da medida: " + zeros);
		assertTrue(altos.isEmpty(), "acima de 80%: " + altos);
		assertTrue(terminais[2] > 0 && terminais[2] <= terminais[1], "a imigração fora do internacional");
	}

	// ================================================================================================= a regra do mundo

	/** A regra do mundo do móvel da 4A no Volume do prédio (o Mobiliar): vazio se aceita, ou o motivo. */
	static String recusa(Predio p, Volume v, Interiores.Movel m) {
		int lx = m.x() - p.x0();
		int ly = m.y() - p.piso();
		int lz = m.z() - p.z0();
		if (v.em(lx, ly, lz).solida() || !v.em(lx, ly - 1, lz).solida()) {
			return "o do chão fora do ar ou sem o piso";
		}
		if (m.mobilia().precisaDoDeCima() && v.em(lx, ly + 1, lz).solida()) {
			return "o alto debaixo de algo";
		}
		if (m.mobilia().avancaNaFrente(m.variante())) {
			int fx = lx + Comodos.DX[m.rumo()];
			int fz = lz + Comodos.DZ[m.rumo()];
			if (v.em(fx, ly, fz).solida() || !v.em(fx, ly - 1, fz).solida()) {
				return "o tombado comprido sem a célula da frente";
			}
		}
		if (m.mobilia() == Mobilia.LIXEIRA_DE_COLETA_SELETIVA && m.variante() >= 7 && m.variante() <= 9) {
			int atras = (m.rumo() + 2) & 3;
			if (!Comodos.encostavel(v.em(lx + Comodos.DX[atras], ly, lz + Comodos.DZ[atras]))) {
				return "a de inox sem a parede atrás";
			}
		}
		return "";
	}

	@Test
	void aContaPassaPelaRegraDoMundo() {
		Map<String, int[]> conta = new TreeMap<>();
		List<String> recusados = new ArrayList<>();
		int[] fila = new int[2];
		grande((t, x) -> {
			// as regras do mundo de todas as frentes no prédio inteiro com a 4A (as entradas e a escada, a densidade, o caminho, o ar do Volume,
			// o de parede e o pendurado: o InterioresTest.conferir)
			try {
				InterioresTest.conferir(x.p(), x.v(), x.mob().moveis(), new EnumMap<>(Ambiente.class));
			} catch (AssertionError e) {
				// o lugar da quebra: o prédio e os cômodos densos com o que têm (o da 4A marcado)
				StringBuilder d = new StringBuilder();
				for (int k = 0; k < x.comodos().size(); k++) {
					Comodo c = x.comodos().get(k);
					List<Interiores.Movel> dele = InterioresTest.doComodo(x.p(), c, x.mob().moveis());
					long fechados = dele.stream().filter(m -> !m.mobilia().passavel() && !m.mobilia().naParede() && !m.mobilia().noTeto()).count();
					if (fechados > Math.max(2, Math.round(c.tamanho() * Interiores.Arranjo.densidade(x.p().estado(), x.ambiente(k))) + 1)) {
						d.append(String.format(Locale.ROOT, "%n  %s %d células: %s", x.ambiente(k), c.tamanho(),
								dele.stream().map(m -> m.mobilia() + (NOVOS.contains(m.mobilia()) || DE_HOJE_POSTOS.contains(m.mobilia()) ? "*" : "")).toList()));
					}
				}
				throw new AssertionError(t + " " + x.p() + ": " + e.getMessage() + d, e);
			}
			if (t == Tipo.TERMINAL) {
				// o carrinho de bebê: no máximo um por terminal (a regra da 1D); o da fila do último voo colado num poste da serpentina
				List<Interiores.Movel> carrinhos = x.mob().moveis().stream().filter(m -> m.mobilia() == Mobilia.CARRINHO_DE_BEBE).toList();
				assertTrue(carrinhos.size() <= 1, "dois carrinhos de bebê no terminal: " + carrinhos);
				if (x.mob().cena() == Interiores.Cena.FILA_DO_ULTIMO_VOO) {
					fila[0]++;
					Set<String> postes = new HashSet<>();
					for (Interiores.Movel m : x.mob().moveis()) {
						if (m.mobilia() == Mobilia.ORGANIZADOR_DE_FILA) {
							postes.add(m.x() + "," + m.y() + "," + m.z());
						}
					}
					for (Interiores.Movel c : carrinhos) {
						boolean colado = false;
						for (int k = 0; k < 4; k++) {
							colado |= postes.contains((c.x() + Comodos.DX[k]) + "," + c.y() + "," + (c.z() + Comodos.DZ[k]));
						}
						fila[1] += colado ? 1 : 0;
					}
				}
			}
			for (Interiores.Movel m : x.mob().moveis()) {
				if (!NOVOS.contains(m.mobilia()) || m.mobilia().noTeto()) {
					continue;
				}
				int[] c = conta.computeIfAbsent(m.mobilia().name(), q -> new int[2]);
				c[0]++;
				String r = recusa(x.p(), x.v(), m);
				if (r.isEmpty()) {
					c[1]++;
				} else {
					recusados.add(r + ": " + m + " em " + t);
				}
			}
		});
		// a indústria: o do chão no ar com o piso embaixo (o Volume da obra); o pé dos silos, o chão firme da obra
		int[] industria = new int[2];
		obras(20, o -> {
			Volume v = InterioresDaIndustria.volume(o.obra());
			for (Interiores.Movel m : InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado())) {
				if (!NOVOS.contains(m.mobilia())) {
					continue;
				}
				industria[0]++;
				boolean ok = !o.obra().em(m.x(), m.y(), m.z()).solido() && o.obra().em(m.x(), m.y() - 1, m.z()).solido()
						&& (!m.mobilia().precisaDoDeCima() || !v.em(m.x(), m.y() + 1, m.z()).solida());
				if (ok) {
					industria[1]++;
				} else {
					recusados.add("na indústria: " + m + " em " + o.nome());
				}
			}
		});
		StringBuilder t = new StringBuilder();
		for (Map.Entry<String, int[]> e : conta.entrySet()) {
			t.append(String.format(Locale.ROOT, " %s %d/%d", e.getKey(), e.getValue()[1], e.getValue()[0]));
		}
		System.out.println("[medida] a regra do mundo na conta da 4A (aceitos/postos):" + t + "; a indústria " + industria[1] + "/" + industria[0]);
		System.out.printf(Locale.ROOT, "[medida] o carrinho de bebê colado na serpentina da fila do último voo: %d de %d filas%n", fila[1], fila[0]);
		assertTrue(recusados.isEmpty(), "a regra do mundo recusa: " + recusados.subList(0, Math.min(10, recusados.size())));
		assertTrue(conta.size() >= 10 && industria[0] > 0, "poucos blocos novos na amostra: " + conta.keySet());
	}

	/** O CUSTO: a conta do prédio mobiliado com a 4A e sem ela (os mesmos prédios), a média por prédio (só a medida). */
	@Test
	void oCustoDaConta() {
		List<Predio> l = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(0x4AC0_57L);
		for (Tipo t : List.of(Tipo.TERMINAL, Tipo.HANGAR, Tipo.PRESIDIO, Tipo.ESCOLA, Tipo.PRACA, Tipo.CASA, Tipo.SHOPPING)) {
			for (int k = 0; k < (t == Tipo.TERMINAL || t == Tipo.SHOPPING ? 12 : 30); k++) {
				l.add(predio(t, r));
			}
		}
		for (int volta = 0; volta < 2; volta++) {
			long a0 = System.nanoTime();
			for (Predio p : l) {
				RegraDa4A.naRegraDeAntes(() -> Interiores.mobiliado(p, Arquiteto.projetar(p, List.of())));
			}
			long a1 = System.nanoTime();
			for (Predio p : l) {
				Interiores.mobiliado(p, Arquiteto.projetar(p, List.of()));
			}
			long a2 = System.nanoTime();
			double antes = (a1 - a0) / 1e6 / l.size();
			double hoje = (a2 - a1) / 1e6 / l.size();
			System.out.printf(Locale.ROOT, "[medida] o custo (volta %d): %.2f ms por prédio sem a 4A, %.2f com ela (%+.0f%%)%n", volta, antes, hoje,
					100 * (hoje / antes - 1));
		}
	}
}
