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
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A FRENTE 4D (a decoração parte 3, a onda 4, 13/11/2026): o comércio, o escritório e o banco, a casa, a praça, a escola, a igreja e a
 * estação por dentro, as partes da 4D da garagem, da obra parada e da pista de skate, e os cortes das frentes de antes.
 * <ul>
 * <li>NA REGRA DE ANTES (RegraDa4D.naRegraDeAntes): os 20 tipos da amostra do InterioresTest, o terminal, o presídio, o esqueleto, o muro, a
 * estação, a plataforma e o armazém, as bases e as obras da indústria saem com as digitais do main 4064f4c2 (com a 4A, a 4R, a 4S e a 2ª
 * parte da 4C: medidas no WIP 1, que não põe nenhum móvel);</li>
 * <li>COM A 4D, só mudam os lugares dela, e o LIMITE: todo móvel de antes continua no lugar (o mesmo móvel na mesma célula), menos os dos
 * cômodos que a 4D refaz; o novo fora deles é dela (os blocos novos, a fila de carrinhos); as trocas no lugar só mudam a variante (o balcão
 * com a chopeira e a cafeteira, o carrinho solto com as compras);</li>
 * <li>OS MÍNIMOS (um zero na medida é defeito): cada bloco novo das linhas feitas na amostra, cada "onde" da linha contado à parte e o que
 * DEFINE cada linha; as FREQUÊNCIAS medidas (nenhum acima de 80%, menos o que define o lugar);</li>
 * <li>A REGRA DO MUNDO na conta (o InterioresTest.conferir; e o bloco de cima do alto e a célula da frente do que avança nela), o bandejão da
 * base e da indústria, e o custo.</li>
 * </ul>
 */
class Frente4DTest {
	/**
	 * A regra de antes da J2 (28/11/2026: o corrimão do corredor do hospital de 65% para 55%): as provas desta classe afirmam as digitais de
	 * antes dela (a HOSPITAL mudava); a prova da J2 é o medidor (o teto do item que não define o cômodo).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDaJ2() {
		RegraDaJ2.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDaJ2() {
		RegraDaJ2.naLinhaDoTeste(false);
	}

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

	/** As digitais do main 4064f4c2 (a régua da regra de antes da 4D; medidas no WIP 1 da 4D, 13/11/2026). */
	static final Map<String, Long> DO_MAIN = Map.ofEntries(Map.entry("ARMAZEM", 0x6FF277AD9C27DF21L), Map.entry("BANCO", 0x3091633070428AE9L),
			Map.entry("BASES", 0x544CE2555D5215CAL), Map.entry("BOMBEIROS", 0xEB976B88F92A87B9L), Map.entry("CASA", 0x88793DB0BCE2AB8DL),
			Map.entry("CONVENIENCIA", 0x6FFC3DD414B75786L), Map.entry("DELEGACIA", 0x84B58B0E0E13A413L), Map.entry("EDIFICIO", 0x80C3B9B943A6F762L),
			Map.entry("ESCOLA", 0x263D59091A75AA92L), Map.entry("ESQUELETO", 0xDFD0FA78CC829188L), Map.entry("ESTACAO", 0x6E0B813A7A3A8265L),
			Map.entry("FARMACIA", 0x4C81F4946A9E1E9AL), Map.entry("FEIRA", 0xF19A08ADCF3CBAD5L), Map.entry("HOSPITAL", 0x5A0162E980ACF380L),
			Map.entry("IGREJA", 0x88D7EC2BC66A5C42L), Map.entry("INDUSTRIA_ARMAZEM", 0x3F94851548446EA7L),
			Map.entry("INDUSTRIA_ENTRADA", 0xDB7D9C9AA8CCFD3FL), Map.entry("INDUSTRIA_METALURGICA", 0xD7D05A0A1FFD3038L),
			Map.entry("INDUSTRIA_QUIMICA", 0xF8861C3A46188417L), Map.entry("INDUSTRIA_SILOS", 0x6934949E0887497AL),
			Map.entry("INDUSTRIA_SUBESTACAO", 0xAEFDB5948E6E0D11L), Map.entry("LOJA", 0x02A527DE84A93B6EL), Map.entry("MERCADO", 0xD6C14AA26AB32A94L),
			Map.entry("MURO", 0xBFB326E00D161706L), Map.entry("OFICINA", 0x03A43B063A50862FL), Map.entry("PARQUE", 0xF96DFE98E7D87751L),
			Map.entry("PLATAFORMA", 0x6FF277AD9C27DF21L), Map.entry("POSTO", 0x6F0D54D6AB13DBDEL), Map.entry("PRACA", 0x059B17CF1521F9D6L),
			Map.entry("PRESIDIO", 0x06E4B63669D7AB9FL), Map.entry("SHOPPING", 0x4DCFD0046AB79428L), Map.entry("SOBRADO", 0x64D7799108931063L),
			Map.entry("TERMINAL", 0xF29D14F95101DC1DL), Map.entry("TORRE", 0x2CB3D70F696D7FFAL));

	/** Os tipos de fora da amostra do InterioresTest (o terminal e o presídio pelo Frente2ATest; os outros pelo Frente3DTest.digitalDoTipo). */
	static final Tipo[] OUTROS = {Tipo.TERMINAL, Tipo.PRESIDIO, Tipo.ESQUELETO, Tipo.MURO, Tipo.ESTACAO, Tipo.PLATAFORMA, Tipo.ARMAZEM};

	/**
	 * O que a 4D pode mudar (as chaves das digitais): o comércio (a loja, o mercado, a conveniência e o posto, o shopping, a feira), a casa (a
	 * casa, o sobrado, o edifício, a torre), a obra (o esqueleto), o refeitório (o presídio, as bases, a entrada da indústria), o escritório e
	 * o banco, a escola, a igreja, a praça e o parque, a estação, a plataforma e o armazém, e a mecânica (a oficina).
	 */
	static final Set<String> DA_4D = Set.of("LOJA", "MERCADO", "CONVENIENCIA", "POSTO", "SHOPPING", "FEIRA", "CASA", "SOBRADO", "EDIFICIO", "TORRE",
			"ESQUELETO", "PRESIDIO", "BASES", "INDUSTRIA_ENTRADA", "BANCO", "ESCOLA", "IGREJA", "PRACA", "PARQUE", "ESTACAO", "PLATAFORMA", "ARMAZEM",
			"TERMINAL", "OFICINA");
	/** O que a 4D já mudou nas linhas feitas (cresce a cada passo). */
	static final Set<String> MUDAM_JA = Set.of("LOJA", "MERCADO", "PRESIDIO", "FEIRA", "BASES", "INDUSTRIA_ENTRADA", "TORRE", "BANCO", "CASA",
			"ESCOLA", "IGREJA", "PRACA", "PARQUE", "ESTACAO", "PLATAFORMA", "ARMAZEM", "SOBRADO", "EDIFICIO", "OFICINA");

	/** Os blocos novos da 4D. */
	static final Set<Mobilia> NOVOS = EnumSet.copyOf(Presos4DTest.NOVOS);
	/** Os blocos novos das linhas feitas (o mínimo de cada um; cresce a cada passo). */
	static final Set<Mobilia> FEITOS = EnumSet.of(Mobilia.TRILHO_DE_GANCHOS, Mobilia.EXPOSITOR_DE_PAES, Mobilia.CARRINHO_DE_ASSADEIRAS,
			Mobilia.LATAS_DE_TINTA, Mobilia.BANCADA_DE_INOX, Mobilia.COIFA, Mobilia.MOENDA_DE_CANA, Mobilia.ROUPAS_NO_CHAO,
			// o escritório e o banco (o WIP 3)
			Mobilia.PERSIANA, Mobilia.CAIXAS_DE_ARQUIVO, Mobilia.COFRE_ARROMBADO, Mobilia.FORRO_CAIDO, Mobilia.FORRO_PENDURADO,
			Mobilia.COMPUTADOR_NO_CHAO,
			// a casa (o WIP 4)
			Mobilia.GAVETA_NO_CHAO, Mobilia.CACOS_DE_LOUCA,
			// a praça, a escola, a igreja e a estação (o WIP 5)
			Mobilia.MESA_DE_PINGUE_PONGUE, Mobilia.PNEU_PINTADO, Mobilia.CONFESSIONARIO, Mobilia.VELARIO, Mobilia.FULIGEM_NA_PAREDE,
			Mobilia.SKATE, Mobilia.BALANCA_DECIMAL);
	/** Os cômodos que a 4D refaz (a garagem da casa, que nascia vazia). */
	static final Set<Ambiente> REFEITOS = EnumSet.of(Ambiente.GARAGEM, Ambiente.PLATAFORMA_DA_ESTACAO, Ambiente.ARMAZEM, Ambiente.BASE_COMUNITARIA);
	/** As caras novas da 4D (o cômodo NENHUM de antes: a plataforma da estação e o armazém do terminal, pelo Ambiente.doNome). */
	static final Set<Ambiente> CARAS_NOVAS = EnumSet.of(Ambiente.PLATAFORMA_DA_ESTACAO, Ambiente.ARMAZEM);
	/** O trio do parquinho (uma peça sai onde os pneus pintados entram: a ficha LA 28). */
	static final Set<Mobilia> TRIO = EnumSet.of(Mobilia.BALANCO, Mobilia.ESCORREGADOR, Mobilia.GANGORRA);
	/** Os de hoje que a 4D troca no lugar (só a variante: o balcão, o carrinho solto). */
	static final Set<Mobilia> TROCADOS = EnumSet.of(Mobilia.BALCAO, Mobilia.CARRINHO_DE_COMPRAS, Mobilia.PRATELEIRA_PORTA_PALLET);
	/** O que define o lugar (pode passar de 80% dos cômodos dele: a lista). */
	static final Set<String> DEFINEM = Set.of("EXPOSITOR_DE_PAES@PADARIA", "TRILHO_DE_GANCHOS@ACOUGUE", "LATAS_DE_TINTA@MATERIAL_DE_CONSTRUCAO");

	/** As digitais de agora (os 20 tipos, os outros, as bases e as obras da indústria). */
	static Map<String, Long> digitais() {
		Map<String, Long> d = new java.util.TreeMap<>();
		for (Map.Entry<Tipo, Long> e : DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra()).entrySet()) {
			d.put(e.getKey().name(), e.getValue());
		}
		for (Tipo t : OUTROS) {
			d.put(t.name(), t == Tipo.TERMINAL ? Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1))
					: t == Tipo.PRESIDIO ? Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2)) : Frente3DTest.digitalDoTipo(t));
		}
		d.put("BASES", DigitaisDa2STest.digitalDasBases());
		InterioresDaIndustriaTest.digitais(new java.util.TreeMap<>()).forEach((k, v) -> d.put("INDUSTRIA_" + k, v));
		return d;
	}

	static String texto(Map<String, Long> d) {
		StringBuilder s = new StringBuilder();
		d.forEach((k, v) -> s.append(String.format(Locale.ROOT, "%s 0x%016XL ", k, v)));
		return s.toString();
	}

	// ================================================================================================= a amostra

	/** O prédio da amostra (o esqueleto e o muro do Frente3DTest; os outros, os do Frente4STest). */
	static Predio predio(Tipo t, SplittableRandom r) {
		return t == Tipo.ESQUELETO || t == Tipo.MURO || t == Tipo.ESTACAO || t == Tipo.PLATAFORMA || t == Tipo.ARMAZEM ? Frente3DTest.predioDa3D(t, r)
				: Frente4STest.predio(t, r);
	}

	/** Os prédios da amostra de um tipo, um a um (nada guardado). */
	static void vistos(Tipo t, int n, long sal, java.util.function.Consumer<Frente4ATest.Visto> f) {
		SplittableRandom r = new SplittableRandom(0x4D4D_0000L ^ sal * 0x9E3779B97F4A7C15L ^ t.ordinal());
		for (int k = 0; k < n; k++) {
			Predio p = predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			f.accept(new Frente4ATest.Visto(p, v, Interiores.comodos(p, v), Interiores.mobiliado(p, v)));
		}
	}

	/** Os tipos da amostra e quantos de cada (os lugares da 4D). */
	static final Object[][] QUANTOS = {{Tipo.LOJA, 1000}, {Tipo.MERCADO, 150}, {Tipo.CONVENIENCIA, 50}, {Tipo.POSTO, 40}, {Tipo.SHOPPING, 40},
			{Tipo.CASA, 150}, {Tipo.SOBRADO, 80}, {Tipo.EDIFICIO, 30}, {Tipo.FEIRA, 100}, {Tipo.ESQUELETO, 50}, {Tipo.PRESIDIO, 40},
			{Tipo.TORRE, 40}, {Tipo.BANCO, 120}, {Tipo.ESCOLA, 80}, {Tipo.IGREJA, 120}, {Tipo.PRACA, 80}, {Tipo.PARQUE, 60}, {Tipo.ESTACAO, 60},
			{Tipo.PLATAFORMA, 60}, {Tipo.ARMAZEM, 60}, {Tipo.OFICINA, 160}};

	/** A chave da peça: o móvel (e, nos de hoje, a marca da variante nova). Null: não é da 4D. */
	static String daPeca(Interiores.Movel m) {
		Mobilia mo = m.mobilia();
		if (NOVOS.contains(mo)) {
			return mo.name();
		}
		int v = m.variante();
		return switch (mo) {
			case CARRINHO_DE_COMPRAS -> v >= 1 && v <= 3 ? "CARRINHO_DE_COMPRAS#fila" : v >= 4 ? "CARRINHO_DE_COMPRAS#solto" : null;
			case BALCAO -> v == 4 || v == 5 ? "BALCAO#chopeira" : v == 6 || v == 7 ? "BALCAO#cafe" : null;
			// os cortes (dentro dos prédios da cidade, os miúdos e o torno são só da 4D: a 1F e a 4A os puseram fora, na rua, na base e na indústria)
			case LATINHA -> v >= 6 ? "LATINHA#conserva" : "LATINHA";
			case GARRAFA_PET, JORNAL_NO_CHAO, CASCO_DE_GARRAFA, COPO_DESCARTAVEL, EMBALAGEM_DE_COMIDA, OBJETO_PERDIDO, GUARDA_CHUVA, TORNO_MECANICO ->
					mo.name();
			case PRATELEIRA_PORTA_PALLET -> v >= 1 && v <= 5 ? "PORTA_PALLET#desabada" : null;
			default -> null;
		};
	}

	/** As medidas da amostra (feitas uma vez: a amostra é grande). */
	record Medida(Map<String, Integer> pecas, Map<String, Integer> comodosCom, Map<Ambiente, Integer> comodos, List<String> fora, int predios) {
	}

	private static Medida medida;

	/** O cômodo do móvel (o pendurado no teto pelo y do bloco dele: o teto alto passa dos 2 acima do piso do Visto.comodo). */
	static int comodoDe(Frente4ATest.Visto x, Interiores.Movel m) {
		if (!m.mobilia().noTeto() || m.estado() == Mobilia.Estado.TOMBADO) {
			return x.comodo(m);
		}
		for (int k = 0; k < x.comodos().size(); k++) {
			Comodo c = x.comodos().get(k);
			int lx = m.x() - x.p().x0();
			int lz = m.z() - x.p().z0();
			int dy = m.y() - x.p().piso() - c.y;
			if (c.contem(lx, lz) && dy >= 0 && dy < Math.max(3, c.teto[lz * c.largura + lx])) {
				return k;
			}
		}
		return -1;
	}

	static synchronized Medida medida() {
		if (medida != null) {
			return medida;
		}
		Map<String, Integer> pecas = new TreeMap<>();
		Map<String, Integer> comodosCom = new TreeMap<>();
		Map<Ambiente, Integer> comodos = new EnumMap<>(Ambiente.class);
		List<String> fora = new ArrayList<>();
		int[] predios = {0};
		Map<Mobilia, Set<Ambiente>> onde = Interiores4D.onde();
		for (Object[] q : QUANTOS) {
			Tipo t = (Tipo) q[0];
			vistos(t, (Integer) q[1], 4, x -> {
				predios[0]++;
				Map<Integer, Set<String>> porComodo = new HashMap<>();
				for (Interiores.Movel m : x.mob().moveis()) {
					String peca = daPeca(m);
					if (peca == null) {
						continue;
					}
					int k = comodoDe(x, m);
					Ambiente amb = x.ambiente(k);
					pecas.merge(peca, 1, Integer::sum);
					pecas.merge(peca + "#v" + m.variante(), 1, Integer::sum);
					pecas.merge(peca + "#" + m.estado(), 1, Integer::sum);
					porComodo.computeIfAbsent(k, kk -> new HashSet<>()).add(peca + "@" + amb);
					if (NOVOS.contains(m.mobilia())) {
						Set<Ambiente> pode = onde.get(m.mobilia());
						Set<Ambiente> uniao = Interiores.ONDE_DA_PARTE_3.get(m.mobilia());
						if (pode == null || !pode.contains(amb) || uniao == null || !uniao.contains(amb)) {
							fora.add(m + " em " + amb);
						}
					}
				}
				for (int k = 0; k < x.comodos().size(); k++) {
					if (x.comodos().get(k).tamanho() >= 4) {
						comodos.merge(x.ambiente(k), 1, Integer::sum);
					}
				}
				porComodo.forEach((k, s) -> s.forEach(c -> comodosCom.merge(c, 1, Integer::sum)));
			});
		}
		medida = new Medida(pecas, comodosCom, comodos, fora, predios[0]);
		return medida;
	}

	/** O lugar do móvel: a célula e o y (o de parede na parede, "P"; o do teto e o do alto da parede, pelo y dele). */
	private static String lugar(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z() + (m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante()) ? "P" : "");
	}

	/** As trocas de bloco no lugar da 4D (o de antes e os de hoje): a prateleira de parede pelo expositor de pães (o cômodo cheio). */
	static final Map<Mobilia, Set<Mobilia>> TROCAS_DE_BLOCO = Map.of(Mobilia.PRATELEIRA_DE_PAREDE, EnumSet.of(Mobilia.EXPOSITOR_DE_PAES),
			Mobilia.CORTINA_RASGADA, EnumSet.of(Mobilia.PERSIANA), Mobilia.BANCO_DE_IGREJA, EnumSet.of(Mobilia.CONFESSIONARIO));

	// ================================================================================================= as digitais e o limite

	@Test
	void naRegraDeAntesAsDigitaisDoMain() {
		Map<String, Long> antes = RegraDa4D.naRegraDeAntes(Frente4DTest::digitais);
		System.out.println("[medida] na regra de antes da 4D: " + texto(antes));
		assertEquals(new java.util.TreeMap<>(DO_MAIN), antes, "na regra de antes da 4D, as digitais do main 4064f4c2");
	}

	@Test
	void comA4DSoMudamOsLugaresDela() {
		Map<String, Long> hoje = digitais();
		List<String> mudaram = new ArrayList<>();
		for (Map.Entry<String, Long> e : hoje.entrySet()) {
			if (!e.getValue().equals(DO_MAIN.get(e.getKey()))) {
				mudaram.add(e.getKey());
			}
		}
		System.out.printf(Locale.ROOT, "[medida] com a 4D, mudaram %s: %s%n", mudaram, texto(hoje));
		for (String t : mudaram) {
			assertTrue(DA_4D.contains(t), "a 4D mudou os móveis de " + t);
		}
		for (String t : MUDAM_JA) {
			assertTrue(mudaram.contains(t), "a 4D não mudou " + t);
		}
	}

	/**
	 * O LIMITE NOS PRÉDIOS: todo móvel de antes continua no lugar (o mesmo móvel na mesma célula, o de parede na parede), menos os dos cômodos
	 * que a 4D refaz; o novo fora deles é dela (os blocos novos; a fila de carrinhos); o que mudou no lugar é da lista das trocas, e só na
	 * variante. Os cômodos e os ambientes são os mesmos (fora os que a 4D promove).
	 */
	@Test
	void oLimiteNosPredios() {
		int conferidos = 0;
		int trocados = 0;
		int trocadosDeBloco = 0;
		int dosRefeitos = 0;
		int saiuDoTrio = 0;
		Map<Mobilia, Integer> novos = new TreeMap<>();
		for (Tipo t : List.of(Tipo.LOJA, Tipo.MERCADO, Tipo.CONVENIENCIA, Tipo.SHOPPING, Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.FEIRA,
				Tipo.ESQUELETO, Tipo.PRESIDIO, Tipo.TORRE, Tipo.BANCO, Tipo.ESCOLA, Tipo.IGREJA, Tipo.PRACA, Tipo.PARQUE, Tipo.ESTACAO, Tipo.PLATAFORMA,
				Tipo.ARMAZEM, Tipo.OFICINA)) {
			SplittableRandom r = new SplittableRandom(0x4D11_2026L ^ t.ordinal());
			int n = t == Tipo.SHOPPING || t == Tipo.PRESIDIO ? 12 : t == Tipo.LOJA ? 160 : 40;
			for (int k = 0; k < n; k++) {
				Predio p = predio(t, r);
				Volume v = Arquiteto.projetar(p, List.of());
				Interiores.Mobiliado antes = RegraDa4D.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
				Interiores.Mobiliado hoje = Interiores.mobiliado(p, v);
				if (t == Tipo.PLATAFORMA || t == Tipo.ARMAZEM) {
					// as caras novas (a plataforma ao ar, o armazém: o Interiores.comodos dá outros cômodos); antes, o NENHUM sem nada
					assertTrue(antes.moveis().isEmpty(), t + ": na regra de antes, com móveis");
					for (Interiores.Movel m : hoje.moveis()) {
						assertTrue(m.mobilia() == Mobilia.BALANCA_DECIMAL, t + ": outra coisa que não a balança: " + m);
						novos.merge(m.mobilia(), 1, Integer::sum);
					}
					continue;
				}
				assertEquals(antes.ambientes().size(), hoje.ambientes().size(), t + ": a 4D mudou os cômodos");
				// os cômodos que a 4D refaz (a garagem da casa, que nascia vazia; as caras novas, o NENHUM de antes: tudo neles é da 4D)
				Frente4ATest.Visto vh = new Frente4ATest.Visto(p, v, Interiores.comodos(p, v), hoje);
				Set<Integer> refeitos = new HashSet<>();
				for (int c = 0; c < hoje.ambientes().size(); c++) {
					Ambiente a = hoje.ambientes().get(c);
					if (a != antes.ambientes().get(c)) {
						// (as caras novas do NENHUM; a cabine da polícia, o cômodo de 2 da praça)
						assertTrue(antes.ambientes().get(c) == Ambiente.NENHUM && CARAS_NOVAS.contains(a)
								|| antes.ambientes().get(c) == Ambiente.PRACA && a == Ambiente.BASE_COMUNITARIA, t + ": a 4D mudou o ambiente de um cômodo: "
								+ antes.ambientes().get(c) + " -> " + a);
					}
					if (REFEITOS.contains(a)) {
						refeitos.add(c);
					}
				}
				// os cômodos com os pneus pintados novos (uma peça do trio do parquinho pode sair)
				Map<Integer, Integer> trioQueSai = new HashMap<>();
				for (Interiores.Movel m : hoje.moveis()) {
					if (m.mobilia() == Mobilia.PNEU_PINTADO) {
						trioQueSai.put(vh.comodo(m), 1);
					}
				}
				Map<String, Interiores.Movel> deHoje = new HashMap<>();
				for (Interiores.Movel m : hoje.moveis()) {
					assertTrue(deHoje.put(lugar(m), m) == null, t + ": dois móveis no mesmo lugar: " + m);
				}
				Set<String> deAntes = new HashSet<>();
				for (Interiores.Movel m : antes.moveis()) {
					String ch = lugar(m);
					deAntes.add(ch);
					if (refeitos.contains(vh.comodo(m))) {
						dosRefeitos++;
						continue;
					}
					Interiores.Movel h = deHoje.get(ch);
					if (h == null && TRIO.contains(m.mobilia()) && trioQueSai.getOrDefault(vh.comodo(m), 0) > 0) {
						// a peça do trio que saiu para os pneus (uma por cômodo)
						trioQueSai.put(vh.comodo(m), 0);
						saiuDoTrio++;
						continue;
					}
					assertTrue(h != null, t + ": o móvel de antes saiu do lugar: " + m);
					conferidos++;
					if (h.mobilia() != m.mobilia()) {
						// a troca de bloco no lugar (a prateleira de parede pelo expositor de pães): o mesmo rumo
						// (o confessionário no lugar da ponta do banco corre ao longo da parede: o rumo é outro)
						assertTrue(TROCAS_DE_BLOCO.getOrDefault(m.mobilia(), Set.of()).contains(h.mobilia())
								&& (h.rumo() == m.rumo() || h.mobilia() == Mobilia.CONFESSIONARIO),
								t + ": a 4D trocou um móvel por outro que não é dela: " + m + " -> " + h);
						trocadosDeBloco++;
					} else if (!h.equals(m)) {
						assertTrue(TROCADOS.contains(m.mobilia()) && h.rumo() == m.rumo() && h.estado() == m.estado() && h.pes() == m.pes()
								&& m.variante() == 0 && daPeca(h) != null, t + ": a 4D trocou um móvel que não é dela: " + m + " -> " + h);
						trocados++;
					}
				}
				for (Interiores.Movel m : hoje.moveis()) {
					if (deAntes.contains(lugar(m)) || refeitos.contains(comodoDe(vh, m))) {
						continue;
					}
					boolean dela = NOVOS.contains(m.mobilia()) || m.mobilia() == Mobilia.CARRINHO_DE_COMPRAS && m.variante() >= 1 && m.variante() <= 3
							|| Cortes4D.ONDE.containsKey(m.mobilia())
							|| m.mobilia() == Mobilia.PAPEIS_ESPALHADOS && aoLadoDaDesabada(hoje.moveis(), m);
					assertTrue(dela, t + ": o novo não é da 4D: " + m);
					novos.merge(m.mobilia(), 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 4D nos prédios: %d móveis de antes no lugar, %d trocados no lugar (a variante), %d "
				+ "trocados por outro bloco, %d dos cômodos refeitos, %d peças do trio que saíram para os pneus, os novos %s%n", conferidos, trocados,
				trocadosDeBloco, dosRefeitos, saiuDoTrio, novos);
		assertTrue(conferidos > 5000 && trocados > 0 && !novos.isEmpty(), "a amostra do limite é pequena");
	}

	/** Os papéis espalhados novos só ao lado (na vizinha) de uma pilha de caixas de arquivo desabada (a variante 3). */
	static boolean aoLadoDaDesabada(List<Interiores.Movel> moveis, Interiores.Movel papel) {
		for (Interiores.Movel m : moveis) {
			if (m.mobilia() == Mobilia.CAIXAS_DE_ARQUIVO && m.variante() == 3 && m.y() == papel.y()
					&& Math.abs(m.x() - papel.x()) + Math.abs(m.z() - papel.z()) == 1) {
				return true;
			}
		}
		return false;
	}

	/** O COFRE ARROMBADO: no máximo um por prédio, só nos ambientes dele; o fechado nunca aberto (o guardado com o loot fica fechado). */
	@Test
	void oCofreUmPorPredio() {
		int[] n = new int[3];
		Map<String, Integer> onde = new TreeMap<>();
		for (Tipo t : List.of(Tipo.BANCO, Tipo.TORRE, Tipo.LOJA, Tipo.MERCADO, Tipo.CONVENIENCIA)) {
			vistos(t, t == Tipo.LOJA ? 400 : 100, 6, x -> {
				int cofres = 0;
				for (Interiores.Movel m : x.mob().moveis()) {
					if (m.mobilia() == Mobilia.COFRE_ARROMBADO) {
						cofres++;
						onde.merge(x.ambiente(x.comodo(m)).name(), 1, Integer::sum);
						assertTrue(m.estado() != Mobilia.Estado.ABERTO, "o cofre aberto pelo estado: " + m);
						n[1] += m.variante() == 4 ? 1 : 0;
					}
				}
				assertTrue(cofres <= 1, t + ": mais de um cofre no prédio");
				n[0] += cofres;
				n[2]++;
			});
		}
		System.out.printf(Locale.ROOT, "[medida] o cofre arrombado: %d em %d prédios (%d fechados), por ambiente %s%n", n[0], n[2], n[1], onde);
		assertTrue(n[0] > 0, "nenhum cofre na amostra");
	}

	// ================================================================================================= os mínimos e as frequências

	/** As marcas que definem cada linha feita (a lista do brief: a marca que a variante ou o estado precisa ter no mundo). */
	static final String[] DEFINE = {
			// os carrinhos encaixados: a fila de 3, a de 2 com o vão, a torta; tombada ainda encaixada; o gasto; o solto com as compras, sem uma
			// roda, amassado
			"CARRINHO_DE_COMPRAS#fila#v1", "CARRINHO_DE_COMPRAS#fila#v2", "CARRINHO_DE_COMPRAS#fila#v3", "CARRINHO_DE_COMPRAS#fila#TOMBADO",
			"CARRINHO_DE_COMPRAS#fila#GASTO", "CARRINHO_DE_COMPRAS#solto#v4", "CARRINHO_DE_COMPRAS#solto#v5", "CARRINHO_DE_COMPRAS#solto#v6",
			// o trilho: todos os ganchos; faltando; a barra solta; a ferrugem; os ganchos caídos no chão
			"TRILHO_DE_GANCHOS#v0", "TRILHO_DE_GANCHOS#v1", "TRILHO_DE_GANCHOS#v2", "TRILHO_DE_GANCHOS#v3", "TRILHO_DE_GANCHOS#v4",
			"TRILHO_DE_GANCHOS#v5",
			// o expositor: os três cestos; um faltando; o cesto caído; tombado; o vime desfiado (o gasto)
			"EXPOSITOR_DE_PAES#v0", "EXPOSITOR_DE_PAES#v1", "EXPOSITOR_DE_PAES#v2", "EXPOSITOR_DE_PAES#TOMBADO", "EXPOSITOR_DE_PAES#GASTO",
			// o carrinho de assadeiras: cheio; metade; vazio; tombado em leque; adernado; o gasto (as bandejas: o oBandejaoNaBaseENaIndustria)
			"CARRINHO_DE_ASSADEIRAS#v0", "CARRINHO_DE_ASSADEIRAS#v1", "CARRINHO_DE_ASSADEIRAS#v2", "CARRINHO_DE_ASSADEIRAS#v3",
			"CARRINHO_DE_ASSADEIRAS#v4", "CARRINHO_DE_ASSADEIRAS#GASTO",
			// as latas: a pilha de 2; três; a aberta; tombada; a vazia amassada
			"LATAS_DE_TINTA#v0", "LATAS_DE_TINTA#v1", "LATAS_DE_TINTA#v2", "LATAS_DE_TINTA#v3", "LATAS_DE_TINTA#v4", "LATAS_DE_TINTA#v5",
			"LATAS_DE_TINTA#v6", "LATAS_DE_TINTA#v7",
			// a bancada: com as panelas; vazia; a tábua e o escorredor; a prateleira caída; o gasto com a panela no chão
			"BANCADA_DE_INOX#v0", "BANCADA_DE_INOX#v1", "BANCADA_DE_INOX#v2", "BANCADA_DE_INOX#v3", "BANCADA_DE_INOX#v4",
			// a coifa: inteira; torta; caída no chão (o tombado); sem os filtros; a gordura
			"COIFA#v0", "COIFA#v1", "COIFA#TOMBADO", "COIFA#v2", "COIFA#v3",
			// a moenda: com o feixe; sem o motor; tombada; a manual; o bagaço
			"MOENDA_DE_CANA#v0", "MOENDA_DE_CANA#v1", "MOENDA_DE_CANA#v2", "MOENDA_DE_CANA#v3", "MOENDA_DE_CANA#v4", "MOENDA_DE_CANA#v5",
			"MOENDA_DE_CANA#v6",
			// a chopeira e a cafeteira: inteira; sem uma torneira; com as xícaras; sem as xícaras; o gasto nas duas
			"BALCAO#chopeira#v4", "BALCAO#chopeira#v5", "BALCAO#cafe#v6", "BALCAO#cafe#v7", "BALCAO#chopeira#GASTO", "BALCAO#cafe#GASTO",
			// as roupas: os cabides; o monte; a blusa; o gasto; o monte no guarda-roupa aberto
			"ROUPAS_NO_CHAO#v0", "ROUPAS_NO_CHAO#v1", "ROUPAS_NO_CHAO#v2", "ROUPAS_NO_CHAO#v3", "ROUPAS_NO_CHAO#v5", "ROUPAS_NO_CHAO#GASTO",
			"ROUPAS_NO_CHAO#v4",
			// a persiana: baixada; a meia altura; torta; caída; o gasto
			"PERSIANA#v0", "PERSIANA#v1", "PERSIANA#v2", "PERSIANA#v3", "PERSIANA#v4", "PERSIANA#v5", "PERSIANA#GASTO",
			// as caixas de arquivo: a azul; a amarela; a desabada; a parda mofada; o gasto
			"CAIXAS_DE_ARQUIVO#v0", "CAIXAS_DE_ARQUIVO#v1", "CAIXAS_DE_ARQUIVO#v2", "CAIXAS_DE_ARQUIVO#v3", "CAIXAS_DE_ARQUIVO#v4",
			"CAIXAS_DE_ARQUIVO#GASTO",
			// o cofre: a porta aberta; a arrancada; virado; o dial arrancado (o gasto); o fechado
			"COFRE_ARROMBADO#v0", "COFRE_ARROMBADO#v1", "COFRE_ARROMBADO#v2", "COFRE_ARROMBADO#v3", "COFRE_ARROMBADO#v4",
			// o forro: uma placa; duas; os pedaços; o perfil; o gasto; a placa pendurada
			"FORRO_CAIDO#v0", "FORRO_CAIDO#v1", "FORRO_CAIDO#v2", "FORRO_CAIDO#v3", "FORRO_CAIDO#v4", "FORRO_CAIDO#GASTO", "FORRO_PENDURADO#v0",
			"FORRO_PENDURADO#v1", "FORRO_PENDURADO#v2",
			// o computador: de pé aberto; deitado com o monitor; a tela estourada; o teclado e o estabilizador; os dois arranjos
			"COMPUTADOR_NO_CHAO#v0", "COMPUTADOR_NO_CHAO#v1", "COMPUTADOR_NO_CHAO#v2", "COMPUTADOR_NO_CHAO#v3", "COMPUTADOR_NO_CHAO#v4",
			"COMPUTADOR_NO_CHAO#v5",
			// a gaveta: de boca para baixo; de lado com a roupa; duas empilhadas; a de aço com as pastas; a clara
			"GAVETA_NO_CHAO#v0", "GAVETA_NO_CHAO#v1", "GAVETA_NO_CHAO#v2", "GAVETA_NO_CHAO#v3", "GAVETA_NO_CHAO#v4",
			// os cacos: o prato em leque; a xícara; o copo americano; a pilha escorregada; os dois arranjos
			"CACOS_DE_LOUCA#v0", "CACOS_DE_LOUCA#v1", "CACOS_DE_LOUCA#v2", "CACOS_DE_LOUCA#v3", "CACOS_DE_LOUCA#v4", "CACOS_DE_LOUCA#v5",
			// a mesa de pingue-pongue: inteira; sem a rede; rachada; sem tinta; o lixo em cima
			"MESA_DE_PINGUE_PONGUE#v0", "MESA_DE_PINGUE_PONGUE#v1", "MESA_DE_PINGUE_PONGUE#v2", "MESA_DE_PINGUE_PONGUE#v3",
			"MESA_DE_PINGUE_PONGUE#v4",
			// os pneus: as 6 cores de pé, os deslocados da minhoca, o arrancado deitado (a fileira, o que falta: o pneusEnterrados)
			"PNEU_PINTADO#v0", "PNEU_PINTADO#v1", "PNEU_PINTADO#v2", "PNEU_PINTADO#v3", "PNEU_PINTADO#v4", "PNEU_PINTADO#v5",
			// o confessionário: a cortina roxa; a vinho; a rasgada; sem a porta; sem o genuflexório; rachado; tombado de costas
			"CONFESSIONARIO#v0", "CONFESSIONARIO#v1", "CONFESSIONARIO#v2", "CONFESSIONARIO#v3", "CONFESSIONARIO#v4", "CONFESSIONARIO#v5",
			"CONFESSIONARIO#v6",
			// o velário: cheio; vazio; tombado; as velas no chão; a fuligem na parede
			"VELARIO#v0", "VELARIO#v1", "VELARIO#v2", "VELARIO#v3", "FULIGEM_NA_PAREDE#v0", "FULIGEM_NA_PAREDE#v1", "FULIGEM_NA_PAREDE#v2",
			// o skate: de rodas no chão; de cabeça para baixo; partido; sem as rodas; os patins; o capacete
			"SKATE#v0", "SKATE#v1", "SKATE#v2", "SKATE#v3", "SKATE#v4", "SKATE#v5",
			// a balança: com os pesos; sem os pesos; tombada; a coluna partida; o saco de juta
			"BALANCA_DECIMAL#v0", "BALANCA_DECIMAL#v1", "BALANCA_DECIMAL#v2", "BALANCA_DECIMAL#v3", "BALANCA_DECIMAL#v4",
			// os cortes: a lata de conserva (aberta, deitada, amassada, enferrujada); a porta-pallet desabada (o andar caído da 3I)
			"LATINHA#conserva#v6", "LATINHA#conserva#v7", "LATINHA#conserva#v8", "LATINHA#conserva#v9", "PORTA_PALLET#desabada#v1",
			"PORTA_PALLET#desabada#v2", "PORTA_PALLET#desabada#v4"};

	/** Os "onde" das trocas no lugar (a marca e o ambiente). */
	static final String[] ONDE_DAS_TROCAS = {"CARRINHO_DE_COMPRAS#fila@MERCADO", "CARRINHO_DE_COMPRAS#solto@MERCADO", "BALCAO#chopeira@BAR",
			"BALCAO#cafe@PADARIA", "BALCAO#cafe@LANCHONETE"};

	/**
	 * UM ZERO NA MEDIDA É DEFEITO: cada bloco novo das linhas feitas na amostra, cada "onde" da linha (o ONDE do Comercio4D...) contado à
	 * parte, e o que DEFINE cada linha; nenhum fora dos ambientes dele (a tabela da 4D e a união da parte 3).
	 */
	@Test
	void osMinimosDeCadaLinha() {
		Medida m = medida();
		System.out.printf(Locale.ROOT, "[medida] a amostra da 4D: %d prédios; as peças %s%n", m.predios(), m.pecas());
		assertTrue(m.fora().isEmpty(), "fora dos ambientes dele: " + m.fora());
		List<String> zeros = new ArrayList<>();
		for (Mobilia mo : FEITOS) {
			if (m.pecas().getOrDefault(mo.name(), 0) == 0) {
				zeros.add(mo.name());
			}
		}
		Interiores4D.onde().forEach((mo, onde) -> {
			if (!FEITOS.contains(mo)) {
				return;
			}
			for (Ambiente a : onde) {
				// (o refeitório da base e da indústria: o oBandejaoNaBaseENaIndustria; o da garagem: a casa, no passo dela)
				if (a == Ambiente.GARAGEM || m.comodosCom().getOrDefault(mo.name() + "@" + a, 0) == 0) {
					if (a != Ambiente.GARAGEM) {
						zeros.add(mo.name() + "@" + a);
					}
				}
			}
		});
		for (String o : ONDE_DAS_TROCAS) {
			if (m.comodosCom().getOrDefault(o, 0) == 0) {
				zeros.add(o);
			}
		}
		// os cortes dentro dos prédios: cada miúdo em cada cômodo dele, o torno na mecânica grande
		Cortes4D.ONDE.forEach((mo, onde) -> {
			for (Ambiente a : onde) {
				if (m.comodosCom().getOrDefault(mo.name() + "@" + a, 0) == 0) {
					zeros.add(mo.name() + "@" + a);
				}
			}
		});
		for (String v : DEFINE) {
			if (m.pecas().getOrDefault(v, 0) == 0) {
				zeros.add(v);
			}
		}
		assertTrue(zeros.isEmpty(), "um zero na medida: " + zeros);
	}

	/**
	 * AS FREQUÊNCIAS (a lista §7.1: cada item em 20 a 60% dos lugares dele; até 80% só o que define o lugar): a medida de cada peça em cada
	 * ambiente dela (os cômodos de 4 ou mais), e nenhum acima de 80%, menos o que define. As abaixo de 20% ficam anotadas (o medido vale).
	 */
	@Test
	void asFrequenciasDeCadaLinha() {
		Medida m = medida();
		StringBuilder s = new StringBuilder();
		List<String> acima = new ArrayList<>();
		for (Map.Entry<String, Integer> e : m.comodosCom().entrySet()) {
			String[] partes = e.getKey().split("@");
			Ambiente a = Ambiente.valueOf(partes[1]);
			int total = m.comodos().getOrDefault(a, 0);
			if (total == 0) {
				continue;
			}
			double f = e.getValue() / (double) total;
			s.append(String.format(Locale.ROOT, "%s %.3f (%d de %d); ", e.getKey(), f, e.getValue(), total));
			if (f > 0.8 && !DEFINEM.contains(e.getKey())) {
				acima.add(e.getKey() + " " + f);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as frequências da 4D por cômodo: %s%n", s);
		System.out.printf(Locale.ROOT, "[medida] os cômodos da amostra: %s%n", m.comodos());
		assertTrue(acima.isEmpty(), "acima de 80% dos lugares dele: " + acima);
	}

	/**
	 * AS FREQUÊNCIAS PELO DENOMINADOR DA LISTA (a lição o-lugar-da-ficha-e-o-denominador): a coifa por fogão industrial do restaurante (55%:
	 * a pendurada só com o teto a 3 do piso, e a caída), a bancada e o carrinho de assadeiras pela cozinha do restaurante (o cômodo com o fogão
	 * industrial), a chopeira por bar e a cafeteira por padaria e lanchonete (a troca só num balcão liso: o medido vale).
	 */
	@Test
	void asFrequenciasPeloDenominador() {
		int[] fogoes = new int[2];
		int[] cozinhas = new int[3];
		Map<String, int[]> balcao = new TreeMap<>();
		for (Object[] q : QUANTOS) {
			Tipo t = (Tipo) q[0];
			if (t != Tipo.LOJA && t != Tipo.SHOPPING) {
				continue;
			}
			vistos(t, (Integer) q[1], 4, x -> {
				Map<Integer, List<Interiores.Movel>> porComodo = new HashMap<>();
				for (Interiores.Movel m : x.mob().moveis()) {
					porComodo.computeIfAbsent(x.comodo(m), k -> new ArrayList<>()).add(m);
				}
				for (int k = 0; k < x.comodos().size(); k++) {
					Ambiente a = x.ambiente(k);
					List<Interiores.Movel> ms = porComodo.getOrDefault(k, List.of());
					if (a == Ambiente.RESTAURANTE) {
						int f = 0;
						int coifas = 0;
						boolean bancada = false;
						boolean assadeiras = false;
						for (Interiores.Movel m : ms) {
							f += m.mobilia() == Mobilia.FOGAO_INDUSTRIAL ? 1 : 0;
							coifas += m.mobilia() == Mobilia.COIFA ? 1 : 0;
							bancada |= m.mobilia() == Mobilia.BANCADA_DE_INOX;
							assadeiras |= m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS;
						}
						if (f > 0) {
							fogoes[0] += f;
							fogoes[1] += coifas;
							cozinhas[0]++;
							cozinhas[1] += bancada ? 1 : 0;
							cozinhas[2] += assadeiras ? 1 : 0;
						}
					}
					if (a == Ambiente.BAR || a == Ambiente.PADARIA || a == Ambiente.LANCHONETE) {
						boolean com = false;
						for (Interiores.Movel m : ms) {
							com |= m.mobilia() == Mobilia.BALCAO && m.variante() >= 4;
						}
						int[] c = balcao.computeIfAbsent(a.name(), kk -> new int[2]);
						c[0]++;
						c[1] += com ? 1 : 0;
					}
				}
			});
		}
		StringBuilder s = new StringBuilder();
		balcao.forEach((a, c) -> s.append(String.format(Locale.ROOT, "%s %d de %d (%.3f); ", a, c[1], c[0], c[1] / (double) Math.max(1, c[0]))));
		System.out.printf(Locale.ROOT, "[medida] a coifa em %d de %d fogões do restaurante (%.3f); a bancada em %d e o carrinho de assadeiras em %d "
				+ "de %d cozinhas (%.3f, %.3f); a chopeira e a cafeteira por cômodo: %s%n", fogoes[1], fogoes[0], fogoes[1] / (double) Math.max(1, fogoes[0]),
				cozinhas[1], cozinhas[2], cozinhas[0], cozinhas[1] / (double) Math.max(1, cozinhas[0]), cozinhas[2] / (double) Math.max(1, cozinhas[0]), s);
		assertTrue(fogoes[1] > 0 && cozinhas[1] > 0 && cozinhas[2] > 0, "a amostra da cozinha do restaurante é pequena");
	}

	// ================================================================================================= a regra do mundo

	/**
	 * A CONTA NÃO É O MUNDO: nos prédios da amostra, o mobiliado com a 4D passa na regra do mundo do InterioresTest (o ar e o piso, a parede
	 * de verdade atrás do de parede, um por célula, fora das entradas, o duplo no mesmo chunk, a densidade e o caminho, o pendurado no teto);
	 * e o que passa de 1 bloco tem o bloco de cima livre no Volume, o que avança na célula da frente a tem livre (sem móvel e no ar).
	 */
	@Test
	void aRegraDoMundoNaConta() {
		int predios = 0;
		int altos = 0;
		int avancam = 0;
		int noTeto = 0;
		for (Object[] q : QUANTOS) {
			Tipo t = (Tipo) q[0];
			int n = Math.max(8, (Integer) q[1] / 4);
			int[] conta = {0, 0, 0, 0};
			vistos(t, n, 5, x -> {
				InterioresTest.conferir(x.p(), x.v(), x.mob().moveis(), new HashMap<>());
				Set<String> chao = new HashSet<>();
				for (Interiores.Movel m : x.mob().moveis()) {
					if ((!m.mobilia().naParede() || m.mobilia().noChaoNaVariante(m.variante())) && (!m.mobilia().noTeto() || m.estado() == Mobilia.Estado.TOMBADO)) {
						chao.add(m.x() + "," + m.y() + "," + m.z());
					}
				}
				for (Interiores.Movel m : x.mob().moveis()) {
					if (daPeca(m) == null || m.mobilia().naParede() && !m.mobilia().noChaoNaVariante(m.variante())) {
						continue;
					}
					int lx = m.x() - x.p().x0();
					int ly = m.y() - x.p().piso();
					int lz = m.z() - x.p().z0();
					if (m.mobilia().noTeto() && m.estado() != Mobilia.Estado.TOMBADO) {
						// o pendurado: o ar no bloco dele e no de baixo (o modelo desce 4 px), o teto em cima (o duto encosta nele); o de parede
						// no alto (a coifa), a parede de verdade atrás na altura dele
						assertTrue(x.v().em(lx, ly, lz) == Peca.AR && x.v().em(lx, ly - 1, lz) == Peca.AR, t + ": o pendurado da 4D sem o ar: " + m);
						assertTrue(x.v().em(lx, ly + 1, lz).solida(), t + ": o pendurado da 4D sem o teto em cima: " + m);
						if (m.mobilia().naParedeNaVariante(m.variante())) {
							assertTrue(Comodos.encostavel(x.v().em(lx - Comodos.DX[m.rumo()], ly, lz - Comodos.DZ[m.rumo()])),
									t + ": o de parede no alto da 4D sem a parede atrás: " + m);
						}
						conta[3]++;
						continue;
					}
					if (m.mobilia().precisaDoDeCima()) {
						assertTrue(!x.v().em(lx, ly + 1, lz).solida(), t + ": o alto da 4D com o bloco de cima ocupado: " + m);
						conta[1]++;
					}
					if (m.mobilia().avancaNaFrente(m.variante())) {
						int fx = m.x() + Comodos.DX[m.rumo()];
						int fz = m.z() + Comodos.DZ[m.rumo()];
						assertTrue(!chao.contains(fx + "," + m.y() + "," + fz), t + ": o que avança tem um móvel na frente: " + m);
						assertTrue(x.v().em(fx - x.p().x0(), ly, fz - x.p().z0()) == Peca.AR, t + ": o que avança tem algo na frente: " + m);
						conta[2]++;
					}
				}
				conta[0]++;
			});
			predios += conta[0];
			altos += conta[1];
			avancam += conta[2];
			noTeto += conta[3];
		}
		System.out.printf(Locale.ROOT, "[medida] a regra do mundo na conta da 4D: %d prédios, %d altos da 4D, %d que avançam na frente, %d no teto%n",
				predios, altos, avancam, noTeto);
		assertTrue(predios > 200 && altos > 0 && avancam > 0 && noTeto > 0, "a amostra da regra do mundo é pequena");
	}

	// ================================================================================================= a garagem da casa

	/**
	 * A GARAGEM DA CASA (a parte da 4D da garagem_da_casa e o corte 8): nas casas da amostra com a garagem da 4R, a tralha só no cômodo da
	 * cara GARAGEM; NADA na garagem com o carro sorteado (o carro enche as três colunas); nenhuma peça fechada na faixa do carro (a coluna do
	 * meio) em toda garagem com o carro possível (só a mancha de óleo, a camada sem colisão, onde o carro não está); nada na parede da
	 * bicicleta; e, pela conta do Carros (o Garagens4C2.naGaragem com o Pegada), nenhuma peça numa célula de veículo (o Mobiliar a recusaria);
	 * o depósito com 2 a 5 coisas; as frequências por garagem (a ficha: as latas em 30%, o carrinho de mão e o material em 15%, as caixas em
	 * 10%); na regra de antes, a garagem vazia.
	 */
	@Test
	void aGaragemDaCasa() {
		Map<String, Integer> conta = new TreeMap<>();
		Map<String, Integer> pecas = new TreeMap<>();
		vistos(Tipo.CASA, 900, 7, x -> {
			com.devilsden.ruinas.cidade.Obras4R.Garagem g = com.devilsden.ruinas.cidade.Obras4R.garagem(x.p(), x.v());
			if (g == null) {
				return;
			}
			conta.merge("garagens", 1, Integer::sum);
			conta.merge("estado " + g.estado(), 1, Integer::sum);
			boolean possivel = g.comCarroPossivel();
			boolean carro = possivel && com.devilsden.carros.Garagens4C2.sorteouCarro(x.p().semente(), g.estado());
			int parede = com.devilsden.carros.Garagens4C2.paredeDaBicicleta(x.p().semente(), g.estado(), possivel);
			// as células dos veículos pela conta do Carros (o carro e a bicicleta, no mundo)
			Set<String> deVeiculo = new HashSet<>();
			for (com.devilsden.carros.Garagens4C2.Item it : com.devilsden.carros.Garagens4C2.naGaragem(x.p(), x.v(),
					new com.devilsden.carros.Frota.Cidade(x.p().semente(), false))) {
				for (com.devilsden.carros.Pegada.Celula c : com.devilsden.carros.Pegada.celulas(it.carro())) {
					deVeiculo.add(c.x() + "," + c.z());
				}
			}
			int naGaragem = 0;
			Set<Mobilia> tem = EnumSet.noneOf(Mobilia.class);
			for (Interiores.Movel m : x.mob().moveis()) {
				int lx = m.x() - x.p().x0();
				int lz = m.z() - x.p().z0();
				if (m.x() < g.x0() || m.x() > g.x1() || m.z() < g.z0() || m.z() > g.z1() || m.y() != g.y()) {
					continue;
				}
				naGaragem++;
				tem.add(m.mobilia());
				assertEquals(Ambiente.GARAGEM, x.ambiente(x.comodo(m)), "a peça da garagem fora do cômodo da garagem: " + m);
				assertTrue(!carro, "a tralha na garagem com o carro: " + m);
				assertTrue(!deVeiculo.contains(m.x() + "," + m.z()), "a tralha numa célula de veículo: " + m);
				assertTrue(!Casa4D.naParedeDaBicicleta(g, x.p(), parede, lx, lz), "a tralha na parede da bicicleta: " + m);
				if (possivel && Casa4D.naFaixa(g, x.p(), lx, lz)) {
					assertTrue(m.mobilia() == Mobilia.MANCHA_NA_BAIA, "a peça fechada na faixa do carro: " + m);
				}
				pecas.merge(m.mobilia() + (m.mobilia() == Mobilia.MATERIAL_DE_OBRA || m.mobilia() == Mobilia.CARRINHO_DE_MAO
						|| m.mobilia() == Mobilia.LATAS_DE_TINTA || m.mobilia() == Mobilia.CAIXAS_DE_ARQUIVO ? "#v" + m.variante() : ""), 1, Integer::sum);
			}
			for (Mobilia m : tem) {
				conta.merge("garagens com " + m, 1, Integer::sum);
			}
			if (g.estado() == com.devilsden.ruinas.cidade.Obras4R.EstadoDaGaragem.DEPOSITO) {
				conta.merge("depósitos com " + Math.min(5, naGaragem) + "+", 1, Integer::sum);
			}
			conta.merge(carro ? "com o carro" : "sem o carro", 1, Integer::sum);
			// na regra de antes, a garagem vazia
			Interiores.Mobiliado antes = RegraDa4D.naRegraDeAntes(() -> Interiores.mobiliado(x.p(), x.v()));
			for (Interiores.Movel m : antes.moveis()) {
				assertTrue(m.x() < g.x0() || m.x() > g.x1() || m.z() < g.z0() || m.z() > g.z1() || m.y() != g.y(),
						"na regra de antes da 4D, um móvel na garagem: " + m);
			}
		});
		int garagens = conta.getOrDefault("garagens", 0);
		StringBuilder f = new StringBuilder();
		for (Mobilia m : List.of(Mobilia.LATAS_DE_TINTA, Mobilia.CARRINHO_DE_MAO, Mobilia.MATERIAL_DE_OBRA, Mobilia.CAIXAS_DE_ARQUIVO,
				Mobilia.PRATELEIRA_DE_PAREDE, Mobilia.PNEU_SOLTO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.MANCHA_NA_BAIA)) {
			f.append(String.format(Locale.ROOT, "%s %.3f; ", m, conta.getOrDefault("garagens com " + m, 0) / (double) Math.max(1, garagens)));
		}
		System.out.printf(Locale.ROOT, "[medida] a garagem da casa: %s; por garagem: %s; as peças %s%n", conta, f, pecas);
		assertTrue(garagens > 50, "poucas garagens na amostra: " + garagens);
		for (Mobilia m : List.of(Mobilia.LATAS_DE_TINTA, Mobilia.CARRINHO_DE_MAO, Mobilia.MATERIAL_DE_OBRA, Mobilia.CAIXAS_DE_ARQUIVO,
				Mobilia.MANCHA_NA_BAIA)) {
			assertTrue(conta.getOrDefault("garagens com " + m, 0) > 0, "um zero na garagem: " + m);
		}
	}

	// ================================================================================================= a praça, a igreja e a estação

	/**
	 * A PRAÇA E A ESTAÇÃO: a mesa de pingue-pongue no máximo uma por prédio; a fileira dos pneus pintados (os de pé seguidos, 2 a 7: o que falta
	 * abre um buraco) e o arrancado deitado; o skate da pista dentro do retângulo da 4R; o confessionário com as costas na parede (o de pé) e o
	 * tombado com o chão livre atrás; os GUARDADOS da plataforma, do armazém e da estação iguais com e sem a 4D (a cara nova dá o mesmo
	 * guardado de hoje: a divergência 1).
	 */
	@Test
	void aPracaEAEstacao() {
		Map<String, Integer> conta = new TreeMap<>();
		for (Tipo t : List.of(Tipo.PRACA, Tipo.PARQUE, Tipo.ESCOLA, Tipo.IGREJA)) {
			vistos(t, t == Tipo.IGREJA ? 160 : 120, 8, x -> {
				int mesas = 0;
				Map<Integer, List<Interiores.Movel>> pneus = new HashMap<>();
				for (Interiores.Movel m : x.mob().moveis()) {
					if (m.mobilia() == Mobilia.MESA_DE_PINGUE_PONGUE && !m.pes()) {
						mesas++;
					}
					if (m.mobilia() == Mobilia.PNEU_PINTADO) {
						pneus.computeIfAbsent(x.comodo(m), k -> new ArrayList<>()).add(m);
						conta.merge(m.variante() >= 12 ? "pneu arrancado" : m.variante() >= 6 ? "pneu da minhoca" : "pneu de pé", 1, Integer::sum);
					}
					if (m.mobilia() == Mobilia.SKATE && x.p().tipo() == Tipo.PARQUE) {
						com.devilsden.ruinas.cidade.Obras4R.Retangulo4R pista = com.devilsden.ruinas.cidade.Obras4R.pistaDeSkate(x.p(), x.v());
						assertTrue(pista != null && m.x() >= pista.x0() && m.x() <= pista.x1() && m.z() >= pista.z0() && m.z() <= pista.z1(),
								"o skate do parque fora da pista: " + m);
						conta.merge("skates na pista", 1, Integer::sum);
					}
					if (m.mobilia() == Mobilia.CONFESSIONARIO && !m.pes()) {
						int lx = m.x() - x.p().x0();
						int ly = m.y() - x.p().piso();
						int lz = m.z() - x.p().z0();
						int costas = (m.rumo() + 1) & 3;
						boolean parede = Comodos.encostavel(x.v().em(lx + Comodos.DX[costas], ly, lz + Comodos.DZ[costas]));
						assertTrue(m.variante() == 6 ? !parede : parede, "o confessionário sem a parede nas costas (ou o tombado com ela): " + m);
						conta.merge("confessionários", 1, Integer::sum);
					}
				}
				assertTrue(mesas <= 1, t + ": duas mesas de pingue-pongue no mesmo prédio");
				conta.merge("mesas", mesas, Integer::sum);
				for (List<Interiores.Movel> fila : pneus.values()) {
					long dePe = fila.stream().filter(m -> m.variante() < 12).count();
					assertTrue(dePe >= 2 && dePe <= 7, t + ": a fileira de pneus com " + dePe + " de pé");
					conta.merge("fileiras de pneus", 1, Integer::sum);
				}
			});
		}
		// os guardados da plataforma, do armazém e da estação: os mesmos com e sem a 4D
		for (Tipo t : List.of(Tipo.PLATAFORMA, Tipo.ARMAZEM, Tipo.ESTACAO)) {
			SplittableRandom r = new SplittableRandom(0x4DB0_0000L ^ t.ordinal());
			for (int k = 0; k < 60; k++) {
				Predio p = predio(t, r);
				Volume v = Arquiteto.projetar(p, List.of());
				assertEquals(RegraDa4D.naRegraDeAntes(() -> Guardados.doPredio(p, v)), Guardados.doPredio(p, v), t + ": a 4D mudou os guardados");
				conta.merge("guardados conferidos " + t, 1, Integer::sum);
			}
		}
		// a cabine da polícia (o corte 11): o cômodo dela com a cara BASE_COMUNITARIA, o balcão ou a central de rádio
		for (Tipo t : List.of(Tipo.PRACA, Tipo.PARQUE)) {
			vistos(t, 160, 9, x -> {
				com.devilsden.ruinas.cidade.Obras4R.Retangulo4R cab = com.devilsden.ruinas.cidade.Obras4R.cabine(x.p(), x.v());
				if (cab == null) {
					return;
				}
				conta.merge("cabines", 1, Integer::sum);
				boolean cara = false;
				for (int k = 0; k < x.comodos().size(); k++) {
					cara |= x.ambiente(k) == Ambiente.BASE_COMUNITARIA;
				}
				conta.merge(cara ? "cabines com a cara" : "cabines sem a cara", 1, Integer::sum);
				for (Interiores.Movel m : x.mob().moveis()) {
					if (m.x() >= cab.x0() && m.x() <= cab.x1() && m.z() >= cab.z0() && m.z() <= cab.z1() && m.y() == cab.y()) {
						assertEquals(Ambiente.BASE_COMUNITARIA, x.ambiente(x.comodo(m)), "na cabine, fora da cara dela: " + m);
						conta.merge("na cabine " + m.mobilia(), 1, Integer::sum);
					}
				}
			});
		}
		System.out.printf(Locale.ROOT, "[medida] a praça, a igreja e a estação: %s%n", conta);
		assertTrue(conta.getOrDefault("cabines com a cara", 0) > 0 && conta.getOrDefault("na cabine CENTRAL_DE_RADIO", 0) > 0
				&& conta.getOrDefault("na cabine BALCAO", 0) > 0, "a cabine da polícia vazia: " + conta);
		assertTrue(conta.getOrDefault("mesas", 0) > 0 && conta.getOrDefault("fileiras de pneus", 0) > 0 && conta.getOrDefault("skates na pista", 0) > 0
				&& conta.getOrDefault("confessionários", 0) > 0, "um zero na praça, na igreja ou na pista: " + conta);
	}

	// ================================================================================================= a obra parada e a caçamba

	/**
	 * A OBRA PARADA E A CAÇAMBA (a parte da 4D da cena_obra_parada e o corte 9), no mundo de teste da rua (o LixoNasRuasTest: 5 vilas e 2
	 * metrópoles): os miúdos da vala só nas células livres dela e na calçada pela conta da rua (o topo inteiro: o mundo os põe ali); os do
	 * tapume dentro do lote vazio (o piso da planta); os sacos da caçamba de entulho na calçada em volta dela, fora das células dela; o
	 * carrinho de mão e o material de obra; na regra de antes, nenhum.
	 */
	@Test
	void aObraParadaEACacamba() {
		com.devilsden.ruinas.estrada.Rodovias r = LixoNasRuasTest.mundo();
		Map<String, Integer> conta = new TreeMap<>();
		for (com.devilsden.ruinas.povoado.Povoados.Povoado c : LixoNasRuasTest.cidades()) {
			int x0 = c.x() - c.raio() - 40;
			int z0 = c.z() - c.raio() - 40;
			int x1 = c.x() + c.raio() + 40;
			int z1 = c.z() + c.raio() + 40;
			assertTrue(RegraDa4D.naRegraDeAntes(() -> Rua4D.miudos(r, c, x0, z0, x1, z1)).isEmpty(), "na regra de antes, um miúdo da obra");
			Set<String> livres = new HashSet<>();
			for (com.devilsden.ruinas.estrada.Rua4R.ObraParada o : com.devilsden.ruinas.estrada.Rua4R.obrasParadas(r, c)) {
				conta.merge("obras " + o.tipo(), 1, Integer::sum);
				for (int[] cel : o.livres()) {
					livres.add(o.tipo() + ":" + cel[0] + "," + cel[1]);
				}
			}
			Set<String> lugares = new HashSet<>();
			conta.merge("lotes vazios", Rua4D.lotesVazios(r, c).size(), Integer::sum);
			for (Rua4D.Miudo m : Rua4D.miudos(r, c, x0, z0, x1, z1)) {
				assertTrue(lugares.add(m.x() + "," + m.z()), "dois miúdos na mesma célula: " + m);
				if (m.de().equals("bota_fora")) {
					// o bota-fora grande: dentro de um lote vazio livre (sem o posto e sem o tapume), no piso dele
					boolean noLote = false;
					for (com.devilsden.ruinas.cidade.PostosDeSaude.LoteVazio l : Rua4D.lotesVazios(r, c)) {
						if (m.x() > l.x0() && m.x() < l.x1() && m.z() > l.z0() && m.z() < l.z1() && m.y() == l.piso()) {
							noLote = !Rua4D.ocupado(r, c, l, com.devilsden.ruinas.estrada.Rua4R.obrasParadas(r, c));
						}
					}
					assertTrue(noLote, "o bota-fora fora de um lote vazio livre: " + m);
					conta.merge("bota_fora " + (m.mobilia() == Mobilia.PNEU_SOLTO ? "pneus" : "coisas"), 1, Integer::sum);
					continue;
				}
				assertTrue(m.mobilia() == Mobilia.CARRINHO_DE_MAO || m.mobilia() == Mobilia.MATERIAL_DE_OBRA, "outra coisa na obra: " + m);
				conta.merge(m.de() + " " + m.mobilia(), 1, Integer::sum);
				List<com.devilsden.ruinas.povoado.Povoados.Trecho> vias = r.trechosPerto(m.x() - 2, m.z() - 2, m.x() + 2, m.z() + 2);
				switch (m.de()) {
					case "vala" -> {
						assertTrue(livres.contains("VALA_NA_CALCADA:" + m.x() + "," + m.z()) || livres.contains("VALA_NA_PISTA:" + m.x() + "," + m.z()),
								"o miúdo da vala fora das células livres dela: " + m);
						assertTrue(Rua4D.naCalcada(r, vias, m.x(), m.z()) != null, "o miúdo da vala fora da calçada pela conta: " + m);
					}
					case "tapume" -> {
						assertTrue(livres.contains("TAPUME:" + m.x() + "," + m.z()), "o miúdo do tapume fora das células livres dele: " + m);
						assertTrue(Rua4D.pisoDoLote(r.plantaDaMetropole(c), new int[] {m.x(), m.z()}) == m.y(), "o miúdo do tapume fora do lote: " + m);
					}
					default -> assertTrue(Rua4D.naCalcada(r, vias, m.x(), m.z()) != null, "o saco da caçamba fora da calçada: " + m);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a obra parada e a caçamba no mundo da rua: %s%n", conta);
		assertTrue(conta.keySet().stream().anyMatch(k -> k.startsWith("vala ")) && conta.keySet().stream().anyMatch(k -> k.startsWith("cacamba ")),
				"nenhum miúdo da vala ou da caçamba: " + conta);
	}

	/**
	 * O BOTA-FORA GRANDE DO TERRENO BALDIO (o corte 10): nos lotes vazios das cidades do mundo de teste da rua e das vizinhas (até ~1.500
	 * lotes), ao menos um; a frequência por lote (a cena rara: BOTA_FORA_NO_LOTE; o λ pela caminhada fica para a autoauditoria, com o da
	 * calçada da 3I); cada um de 8 a 15 coisas e de 2 a 4 pneus.
	 */
	@Test
	void oBotaForaGrande() {
		com.devilsden.ruinas.estrada.Rodovias r = LixoNasRuasTest.mundo();
		Set<Long> vistas = new HashSet<>();
		List<com.devilsden.ruinas.povoado.Povoados.Povoado> cidades = new ArrayList<>();
		for (com.devilsden.ruinas.povoado.Povoados.Povoado c : LixoNasRuasTest.cidades()) {
			for (com.devilsden.ruinas.povoado.Povoados.Povoado no : r.povoados().nosPerto(c.x(), c.z(), 4)) {
				if ((no.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.VILA || no.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE)
						&& vistas.add(no.semente())) {
					cidades.add(no);
				}
			}
		}
		int lotes = 0;
		int comBotaFora = 0;
		int cidadesVistas = 0;
		for (com.devilsden.ruinas.povoado.Povoados.Povoado c : cidades) {
			if (lotes > 1500) {
				break;
			}
			cidadesVistas++;
			lotes += Rua4D.lotesVazios(r, c).size();
			Map<String, Integer> porLote = new HashMap<>();
			for (Rua4D.Miudo m : Rua4D.botaFora(r, c, c.x() - c.raio() - 40, c.z() - c.raio() - 40, c.x() + c.raio() + 40, c.z() + c.raio() + 40)) {
				for (com.devilsden.ruinas.cidade.PostosDeSaude.LoteVazio l : Rua4D.lotesVazios(r, c)) {
					if (m.x() > l.x0() && m.x() < l.x1() && m.z() > l.z0() && m.z() < l.z1()) {
						porLote.merge(l.x0() + "," + l.z0() + (m.mobilia() == Mobilia.PNEU_SOLTO ? "p" : "c"), 1, Integer::sum);
					}
				}
			}
			for (Map.Entry<String, Integer> e : porLote.entrySet()) {
				if (e.getKey().endsWith("c")) {
					comBotaFora++;
					assertTrue(e.getValue() >= 6 && e.getValue() <= 15, "o bota-fora com " + e.getValue() + " coisas");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o bota-fora grande: %d em %d lotes vazios de %d cidades (%.4f por lote)%n", comBotaFora, lotes,
				cidadesVistas, comBotaFora / (double) Math.max(1, lotes));
		assertTrue(comBotaFora > 0, "nenhum bota-fora grande nos lotes da amostra");
	}

	/**
	 * O LIXO ACUMULADO NO TÉRREO ABERTO (o corte 5): nas torres e nos shoppings da amostra, com cada um dos quatro ventos, o lixo só nas
	 * células do térreo coladas num vidro quebrado do lado de onde o vento vem, no ar do Volume, fora dos móveis e das entradas; ao menos um;
	 * os prédios com o lixo (a conta pelo vento, sem o dado do prédio: o dado dá 15% deles).
	 */
	@Test
	void oLixoNoTerreoAberto() {
		int[] n = new int[3];
		for (Tipo t : List.of(Tipo.TORRE, Tipo.SHOPPING)) {
			vistos(t, 30, 10, x -> {
				for (int vento = 0; vento < 4; vento++) {
					int lado = (vento + 2) & 3;
					List<Interiores.Movel> l = Rua4D.noTerreo(x.p(), x.v(), x.mob(), vento);
					n[0]++;
					n[1] += l.isEmpty() ? 0 : 1;
					for (Interiores.Movel m : l) {
						int lx = m.x() - x.p().x0();
						int ly = m.y() - x.p().piso();
						int lz = m.z() - x.p().z0();
						assertEquals(1, ly, "o lixo fora do térreo: " + m);
						Peca f = x.v().em(lx + Comodos.DX[lado], ly, lz + Comodos.DZ[lado]);
						assertTrue(f == Peca.VIDRO_QUEBRADO_X || f == Peca.VIDRO_QUEBRADO_Z, "o lixo sem o vidro quebrado do lado do vento: " + m);
						assertTrue(x.v().em(lx, ly, lz) == Peca.AR, "o lixo dentro de algo: " + m);
						for (Interiores.Movel o : x.mob().moveis()) {
							assertTrue(o.x() != m.x() || o.z() != m.z() || o.y() != m.y(), "o lixo na célula de um móvel: " + m);
						}
						n[2]++;
					}
				}
			});
		}
		System.out.printf(Locale.ROOT, "[medida] o lixo no térreo aberto: em %d de %d (prédio, vento), %d montes%n", n[1], n[0], n[2]);
		assertTrue(n[2] > 0, "nenhum lixo no térreo aberto");
	}

	/**
	 * O AMBULANTE NA SAÍDA DO METRÔ (o corte 6): nos metrôs da amostra do Frente4STest (até 40 metrópoles com metrô), a medida que o pedido
	 * mandou fazer antes (quantos patamares de cima dos acessos da praça têm mais de 1 fileira); cada carrinho num acesso da praça de 2
	 * fileiras ou mais, numa fileira do patamar de cima (a da boca primeiro), numa coluna da beira (a 1 ou a 3), no PATAMAR de cima da base 10, fora da laje e longe do patinete
	 * da 4C, virado para a coluna do meio; ao menos um; a frequência pelos acessos da praça (a ficha: 20%); na regra de antes, nenhum.
	 */
	@Test
	void oAmbulanteNoMetro() {
		com.devilsden.ruinas.povoado.Povoados povoados = new com.devilsden.ruinas.povoado.Povoados(91, (x, z) -> false);
		double[] pesos = {25, 25, 25, 25};
		int metros = 0;
		int[] n = new int[5];
		int fileiraDaBoca = 0;
		Map<Integer, Integer> fileiras = new TreeMap<>();
		for (long semente = 1; metros < 40 && semente < 800; semente++) {
			com.devilsden.ruinas.povoado.Povoados.Povoado m = new com.devilsden.ruinas.povoado.Povoados.Povoado(
					com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			com.devilsden.ruinas.estrada.Greide g = new com.devilsden.ruinas.estrada.Greide(
					(x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			com.devilsden.ruinas.cidade.PlantaDoMetro metro = com.devilsden.ruinas.cidade.PlantaDaMetropole.de(m, povoados, g, List.of(), pesos).metro();
			if (metro == null) {
				continue;
			}
			metros++;
			for (com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso a : metro.acessos()) {
				if (a.naPraca()) {
					n[0]++;
					fileiras.merge(Rua4D.fileirasDeCima(a), 1, Integer::sum);
					n[1] += Rua4D.fileirasDeCima(a) >= 2 ? 1 : 0;
				}
			}
			List<Rua4D.NoAcesso> l = Rua4D.ambulantes(metro, m.semente(), m.x() - 2000, m.z() - 2000, m.x() + 2000, m.z() + 2000);
			for (Rua4D.NoAcesso c : l) {
				boolean achou = false;
				for (com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso a : metro.acessos()) {
					com.devilsden.ruinas.cidade.PlantaDoMetro.Linha li = metro.linhas().get(a.linha());
					for (int k = 0; k < Rua4D.fileirasDeCima(a); k++) {
						int s = a.s0() + a.sentido() * (a.comprimento() - 1 - k);
						for (int j : new int[] {1, 3}) {
							if (li.x(s, a.lado() * (a.ladoDe() + j)) == c.x() && li.z(s, a.lado() * (a.ladoDe() + j)) == c.z()) {
								achou = true;
								assertTrue(a.naPraca() && Rua4D.fileirasDeCima(a) >= 2, "o ambulante fora de um acesso da praça de 2 fileiras: " + c);
								com.devilsden.ruinas.cidade.PlantaDoMetro.ChaoDoMetro ch = Rua4D.patamarDeCima(metro, a, c.x(), c.z());
								assertTrue(ch != null && ch.y() + 1 == c.y() && !metro.naLaje(ch), "o ambulante fora do patamar de cima: " + c);
								assertTrue(!Rua4D.doPatinete(metro, m.semente(), a, c.x(), c.z()), "o ambulante no lugar do patinete: " + c);
								int mx = li.x(s, a.lado() * (a.ladoDe() + 2));
								int mz = li.z(s, a.lado() * (a.ladoDe() + 2));
								assertEquals(mx, c.x() + Comodos.DX[c.rumo()], "o ambulante não olha para o meio: " + c);
								assertEquals(mz, c.z() + Comodos.DZ[c.rumo()], "o ambulante não olha para o meio: " + c);
								fileiraDaBoca += k == 0 ? 1 : 0;
							}
						}
					}
				}
				assertTrue(achou, "o ambulante fora do patamar de cima de um acesso: " + c);
				n[2]++;
			}
			n[3] += RegraDa4D.naRegraDeAntes(() -> Rua4D.ambulantes(metro, m.semente(), m.x() - 2000, m.z() - 2000, m.x() + 2000, m.z() + 2000)).size();
		}
		System.out.printf(Locale.ROOT, "[medida] o ambulante na saída do metrô: %d metrôs, %d acessos da praça, %d com o patamar de cima de 2 "
				+ "fileiras ou mais (%.3f; as fileiras %s), %d ambulantes (%.3f dos acessos da praça; %d na fileira da boca)%n", metros, n[0], n[1],
				n[1] / (double) Math.max(1, n[0]), fileiras, n[2], n[2] / (double) Math.max(1, n[0]), fileiraDaBoca);
		assertTrue(n[2] > 0, "nenhum ambulante na saída do metrô");
		assertEquals(0, n[3], "o ambulante na regra de antes");
	}

	// ================================================================================================= o bandejão da base e da indústria

	/**
	 * O BANDEJÃO DA BASE E DA INDÚSTRIA (os refeitórios que não passam pelo Interiores.parteTres: os ganchos naBase e naIndustria): o carrinho
	 * de assadeiras com as bandejas só no REFEITORIO, nas bases da amostra do InterioresDaBaseTest e nas entradas da indústria do Frente4ATest;
	 * os móveis de antes iguais (a 4D só acrescenta); as bandejas (cheio, metade, tombado) na soma dos três refeitórios; na regra de antes,
	 * nenhum.
	 */
	@Test
	void oBandejaoNaBaseENaIndustria() {
		Map<String, Integer> pecas = new TreeMap<>();
		int[] refeitorios = new int[4];
		for (com.devilsden.ruinas.militar.Bases.Porte p : com.devilsden.ruinas.militar.Bases.Porte.values()) {
			for (int k = 0; k < InterioresDaBaseTest.AMOSTRA; k++) {
				int fk = k;
				InterioresDaBase.Mobiliada antes = RegraDa4D.naRegraDeAntes(() -> InterioresDaBaseTest.base(p, fk));
				InterioresDaBase.Mobiliada hoje = InterioresDaBaseTest.base(p, k);
				List<Interiores.Movel> deHoje = new ArrayList<>(hoje.moveis());
				for (Interiores.Movel m : antes.moveis()) {
					assertTrue(deHoje.remove(m), "a 4D tirou um móvel da base: " + m);
					assertTrue(m.mobilia() != Mobilia.CARRINHO_DE_ASSADEIRAS, "na regra de antes, o carrinho do bandejão na base");
				}
				for (int i = 0; i < hoje.moveis().size(); i++) {
					Interiores.Movel m = hoje.moveis().get(i);
					if (m.mobilia() == Mobilia.CARRINHO_DE_ASSADEIRAS) {
						assertEquals(Ambiente.REFEITORIO, hoje.ambientes().get(i), "o carrinho do bandejão fora do refeitório da base");
						assertTrue(m.variante() >= 4, "o carrinho da base sem as bandejas: " + m);
						pecas.merge("base#v" + m.variante(), 1, Integer::sum);
						refeitorios[1]++;
					}
				}
				for (Interiores.Movel m : deHoje) {
					assertEquals(Mobilia.CARRINHO_DE_ASSADEIRAS, m.mobilia(), "a 4D pôs outra coisa na base: " + m);
				}
				refeitorios[0] += hoje.ambientes().stream().distinct().filter(a -> a == Ambiente.REFEITORIO).count() > 0 ? 1 : 0;
			}
		}
		Frente4ATest.obras(40, o -> {
			if (o.de() != InterioresDaIndustria.DeQue.ENTRADA) {
				return;
			}
			List<Interiores.Movel> antes = RegraDa4D.naRegraDeAntes(() -> InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado()));
			List<Interiores.Movel> hoje = InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado());
			assertTrue(hoje.size() >= antes.size() && hoje.subList(0, antes.size()).equals(antes), "a 4D mexeu nos móveis de antes da indústria");
			Volume v = InterioresDaIndustria.volume(o.obra());
			List<Comodo> comodos = Comodos.de(v);
			Ambiente[] amb = InterioresDaIndustria.ambientes(o.de(), comodos);
			for (Interiores.Movel m : hoje.subList(antes.size(), hoje.size())) {
				assertEquals(Mobilia.CARRINHO_DE_ASSADEIRAS, m.mobilia(), "a 4D pôs outra coisa na indústria: " + m);
				int k = -1;
				for (int j = 0; j < comodos.size() && k < 0; j++) {
					if (comodos.get(j).y == m.y() && comodos.get(j).contem(m.x(), m.z())) {
						k = j;
					}
				}
				assertTrue(k >= 0 && amb[k] == Ambiente.REFEITORIO, "o carrinho do bandejão fora do refeitório da indústria: " + m);
				assertTrue(!v.em(m.x(), m.y() + 1, m.z()).solida(), "o carrinho alto da indústria com o bloco de cima ocupado: " + m);
				pecas.merge("industria#v" + m.variante(), 1, Integer::sum);
				refeitorios[3]++;
			}
			refeitorios[2]++;
		});
		Medida md = medida();
		for (int v = 4; v <= 7; v++) {
			pecas.merge("presidio#v" + v, md.pecas().getOrDefault("CARRINHO_DE_ASSADEIRAS#v" + v, 0), Integer::sum);
		}
		System.out.printf(Locale.ROOT, "[medida] o bandejão: %d carrinhos em %d bases com refeitório; %d em %d entradas da indústria; as variantes %s%n",
				refeitorios[1], refeitorios[0], refeitorios[3], refeitorios[2], pecas);
		assertTrue(refeitorios[1] > 0, "nenhum carrinho do bandejão na base");
		assertTrue(refeitorios[3] > 0, "nenhum carrinho do bandejão na indústria");
		for (int v : new int[] {5, 6, 7}) {
			int soma = pecas.getOrDefault("base#v" + v, 0) + pecas.getOrDefault("industria#v" + v, 0) + pecas.getOrDefault("presidio#v" + v, 0);
			assertTrue(soma > 0, "as bandejas da variante " + v + " em nenhum refeitório");
		}
	}

	// ================================================================================================= o custo

	/** O CUSTO: a conta do prédio mobiliado com a 4D e sem ela (os mesmos prédios), a média por prédio (só a medida: nenhum teste afirma tempo). */
	@Test
	void oCustoDaConta() {
		List<Predio> l = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(0x4DC0_57L);
		for (Tipo t : List.of(Tipo.LOJA, Tipo.MERCADO, Tipo.SHOPPING, Tipo.CASA, Tipo.EDIFICIO, Tipo.FEIRA, Tipo.PRESIDIO)) {
			for (int k = 0; k < (t == Tipo.SHOPPING || t == Tipo.PRESIDIO ? 12 : 30); k++) {
				l.add(predio(t, r));
			}
		}
		for (int volta = 0; volta < 2; volta++) {
			long a0 = System.nanoTime();
			for (Predio p : l) {
				RegraDa4D.naRegraDeAntes(() -> Interiores.mobiliado(p, Arquiteto.projetar(p, List.of())));
			}
			long a1 = System.nanoTime();
			for (Predio p : l) {
				Interiores.mobiliado(p, Arquiteto.projetar(p, List.of()));
			}
			long a2 = System.nanoTime();
			double antes = (a1 - a0) / 1e6 / l.size();
			double hoje = (a2 - a1) / 1e6 / l.size();
			System.out.printf(Locale.ROOT, "[medida] o custo (volta %d): %.2f ms por prédio sem a 4D, %.2f com ela (%+.0f%%)%n", volta, antes, hoje,
					100 * (hoje / antes - 1));
		}
	}
}
