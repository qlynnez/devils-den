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
 * A FRENTE 4S (a decoração parte 3, a onda 4, 12/11/2026): a saúde e a emergência por dentro.
 * <ul>
 * <li>NA REGRA DE ANTES (RegraDa4S.naRegraDeAntes): os 20 tipos da amostra do InterioresTest, o terminal e o presídio saem com as digitais do
 * main a5e4e3a6 (com a 4A; as medidas do build final da 4A, 12/11/2026);</li>
 * <li>COM A 4S, só mudam os lugares dela (o hospital, a farmácia, a conveniência e o posto, a delegacia, o quartel, o presídio e os
 * públicos e o comércio do abrigo de mangueira), e o LIMITE: todo móvel de antes continua no lugar (o mesmo móvel na mesma célula), menos os
 * dos cômodos que a 4S promove e refaz (o raio-x, a lavanderia e o necrotério do hospital; a sala de provas e o cartório da delegacia; a
 * oficina de costura e a lavanderia do presídio); o novo fora deles é dela (os blocos novos e a cadeira de rodas dobrada); as trocas no
 * lugar só mudam a variante (o leito de UTI, as bombas, o desfibrilador, a grade arrombada);</li>
 * <li>OS MÍNIMOS (um zero na medida é defeito): cada bloco novo na amostra, cada "onde" da linha contado à parte e o que DEFINE cada
 * variante; as FREQUÊNCIAS medidas (nenhum acima de 80%, menos o que define o lugar);</li>
 * <li>A REGRA DO MUNDO na conta (o InterioresTest.conferir: o ar e o piso, a parede atrás do de parede, a densidade e o caminho, o duplo no
 * mesmo chunk; e o bloco de cima do alto e a célula da frente do que avança nela).</li>
 * </ul>
 * O cadeira de dentista fica fora dos mínimos até o posto de saúde da 4R entrar (a odontologia é dele).
 */
class Frente4STest {
	/**
	 * A regra de antes da J2 (28/11/2026: o corrimão do corredor do hospital de 65% para 55%): as linhas das digitais desta classe são as de
	 * antes dela (a HOSPITAL mudava; a revisão da J2, wf_8c44b2d5-ccd); a prova da J2 é o medidor.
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

	/**
	 * As provas desta classe são as da 4S, na regra de antes da 4D (13/11/2026: a 4D mexe no comércio, no escritório, no banco, na casa, na
	 * praça, na escola, na igreja, na estação e nos refeitórios; a prova dela é o Frente4DTest).
	 */
	@org.junit.jupiter.api.BeforeEach
	void naRegraDeAntesDa4D() {
		RegraDa4D.naLinhaDoTeste(true);
	}

	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4D() {
		RegraDa4D.naLinhaDoTeste(false);
	}

	/** As digitais do main a5e4e3a6 (com a 4A): a régua da regra de antes da 4S. */
	static final Map<Tipo, Long> DO_MAIN = doMain();
	static final long TERMINAL_DO_MAIN = 0xAA68689FFE563B60L;
	static final long PRESIDIO_DO_MAIN = 0xA2167B67C016EB61L;
	/** Os tipos que a 4S pode mudar (os lugares dela na amostra do InterioresTest). */
	static final Set<Tipo> DA_4S = EnumSet.of(Tipo.HOSPITAL, Tipo.FARMACIA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.DELEGACIA, Tipo.BOMBEIROS,
			Tipo.BANCO, Tipo.MERCADO, Tipo.ESCOLA, Tipo.SHOPPING);
	/** Os blocos novos da 4S. */
	static final Set<Mobilia> NOVOS = EnumSet.copyOf(Presos4STest.NOVOS);
	/** Os de hoje que a 4S troca no lugar (a variante: o leito de UTI, as bombas, o desfibrilador, a grade e a porta arrombadas). */
	static final Set<Mobilia> TROCADOS = EnumSet.of(Mobilia.CAMA_HOSPITALAR, Mobilia.SUPORTE_DE_SORO, Mobilia.CARRINHO_DE_EMERGENCIA,
			Mobilia.GRADE_DE_CELA, Mobilia.PORTA_DE_CELA);
	/** Os cômodos que a 4S promove e refaz. */
	static final Set<Ambiente> PROMOVIDOS = EnumSet.of(Ambiente.RAIO_X, Ambiente.LAVANDERIA_HOSPITALAR, Ambiente.NECROTERIO,
			Ambiente.SALA_DE_PROVAS, Ambiente.CARTORIO, Ambiente.OFICINA_DE_COSTURA, Ambiente.LAVANDERIA_DO_PRESIDIO);
	/**
	 * O que define o lugar (pode passar de 80% dos cômodos dele: o cômodo nasce com o item). O corrimão do corredor não define (a J2,
	 * 28/11/2026: 55% dos corredores no jogo, o teto de 60%; o oCorrimaoDaJ2NoJogo).
	 */
	static final Set<String> DEFINEM = Set.of("APARELHO_DE_RAIO_X@RAIO_X", "CAMARA_FRIA_DE_GAVETAS@NECROTERIO",
			"LAVADORA_INDUSTRIAL@LAVANDERIA_HOSPITALAR", "LAVADORA_INDUSTRIAL@LAVANDERIA_DO_PRESIDIO", "ARMARIO_DE_PROVAS@SALA_DE_PROVAS",
			"MAQUINA_DE_COSTURA@OFICINA_DE_COSTURA", "MESA_DE_ESCRITORIO#maquina@CARTORIO", "CAMA_HOSPITALAR#uti@UTI");

	private static Map<Tipo, Long> doMain() {
		Map<Tipo, Long> m = new EnumMap<>(Frente4ATest.DO_MAIN);
		m.put(Tipo.CASA, 0x5652D161739F038AL);
		m.put(Tipo.EDIFICIO, 0x80C3B9B943A6F762L);
		m.put(Tipo.ESCOLA, 0x11B7F1720E643853L);
		m.put(Tipo.LOJA, 0x02A527DE84A93B6EL);
		m.put(Tipo.PARQUE, 0x7EC9CAA32DAF8F5BL);
		m.put(Tipo.PRACA, 0x7C91CD56658DB187L);
		m.put(Tipo.SHOPPING, 0x6FC23259A2F480CCL);
		m.put(Tipo.SOBRADO, 0x64D7799108931063L);
		return m;
	}

	// ================================================================================================= a amostra

	/** Os tipos da amostra e quantos de cada (os lugares da 4S). */
	static final Object[][] QUANTOS = {{Tipo.HOSPITAL, 140}, {Tipo.FARMACIA, 160}, {Tipo.CONVENIENCIA, 80}, {Tipo.POSTO, 80}, {Tipo.DELEGACIA, 320},
			{Tipo.PRESIDIO, 60}, {Tipo.BOMBEIROS, 120}, {Tipo.SHOPPING, 30}, {Tipo.ESCOLA, 120}, {Tipo.BANCO, 80}, {Tipo.MERCADO, 60},
			{Tipo.TERMINAL, 40}};

	/** As medidas da amostra (feitas uma vez: a amostra é grande). */
	record Medida(Map<String, Integer> pecas, Map<String, Integer> comodosCom, Map<Ambiente, Integer> comodos, List<String> fora, int predios) {
	}

	private static Medida medida;

	/** A chave da peça: o móvel (e, nos de hoje, a marca da variante nova). Null: não é da 4S. */
	static String daPeca(Interiores.Movel m) {
		Mobilia mo = m.mobilia();
		if (NOVOS.contains(mo)) {
			return mo.name();
		}
		int v = m.variante();
		return switch (mo) {
			case CADEIRA_DE_RODAS -> v >= 1 ? "CADEIRA_DE_RODAS#dobrada" : null;
			case MESA_DE_ESCRITORIO -> v >= 7 ? "MESA_DE_ESCRITORIO#maquina" : null;
			case CAMA_HOSPITALAR -> v >= 1 && !m.pes() ? "CAMA_HOSPITALAR#uti" : null;
			case SUPORTE_DE_SORO -> v >= 1 ? "SUPORTE_DE_SORO#bombas" : null;
			case CARRINHO_DE_EMERGENCIA -> v >= 1 ? "CARRINHO_DE_EMERGENCIA#desfibrilador" : null;
			case GRADE_DE_CELA -> v >= 1 ? "GRADE_DE_CELA#arrombada" : null;
			case PORTA_DE_CELA -> v >= 1 ? "PORTA_DE_CELA#arrombada" : null;
			// a maca de rodas da 1D no necrotério (a linha dela no ONDE da 4S)
			case MACA -> "MACA";
			default -> null;
		};
	}

	/** O prédio da amostra (a delegacia de 1 ou de 2 andares do Frente2ATest; os outros, os do Frente4ATest). */
	static Predio predio(Tipo t, SplittableRandom r) {
		return t == Tipo.DELEGACIA ? Frente2ATest.delegacia(r) : Frente4ATest.predio(t, r);
	}

	/** Os prédios da amostra de um tipo, um a um (nada guardado). */
	static void vistos(Tipo t, int n, long sal, java.util.function.Consumer<Frente4ATest.Visto> f) {
		SplittableRandom r = new SplittableRandom(0x4545_0000L ^ sal * 0x9E3779B97F4A7C15L ^ t.ordinal());
		for (int k = 0; k < n; k++) {
			Predio p = predio(t, r);
			Volume v = Arquiteto.projetar(p, List.of());
			f.accept(new Frente4ATest.Visto(p, v, Interiores.comodos(p, v), Interiores.mobiliado(p, v)));
		}
	}

	static synchronized Medida medida() {
		if (medida == null) {
			medida = medir();
		}
		return medida;
	}

	/** A medida feita agora, sem guardar (a regra da linha do teste vale: a prova do corrimão da J2 a faz com a regra do jogo). */
	static Medida medir() {
		Map<String, Integer> pecas = new TreeMap<>();
		Map<String, Integer> comodosCom = new TreeMap<>();
		Map<Ambiente, Integer> comodos = new EnumMap<>(Ambiente.class);
		List<String> fora = new ArrayList<>();
		int[] predios = {0};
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
					int k = x.comodo(m);
					Ambiente amb = x.ambiente(k);
					pecas.merge(peca, 1, Integer::sum);
					pecas.merge(peca + "#v" + m.variante(), 1, Integer::sum);
					porComodo.computeIfAbsent(k, kk -> new HashSet<>()).add(peca + "@" + amb);
					if (NOVOS.contains(m.mobilia())) {
						Set<Ambiente> onde = Interiores.ONDE_DA_PARTE_3.get(m.mobilia());
						if (onde == null || !onde.contains(amb)) {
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
		return new Medida(pecas, comodosCom, comodos, fora, predios[0]);
	}

	/**
	 * O CORRIMÃO DO JOGO (a J2, 28/11/2026: 55% dos corredores do hospital, o teto de 60% do item que não define o cômodo; a reverificação
	 * da J2): esta classe roda na regra de antes da J2 (as digitais), e esta prova liga a regra do jogo. As variantes do corrimão aparecem, e
	 * a fração dos corredores do hospital com ele fica abaixo de 60% (a folga da amostra) e acima de 40%.
	 */
	@Test
	void oCorrimaoDaJ2NoJogo() {
		RegraDaJ2.naLinhaDoTeste(false);
		Medida m = medir();
		int com = m.comodosCom().getOrDefault("CORRIMAO_DE_PAREDE@" + Ambiente.CORREDOR_DO_HOSPITAL, 0);
		int de = m.comodos().getOrDefault(Ambiente.CORREDOR_DO_HOSPITAL, 0);
		double f = com / (double) Math.max(1, de);
		System.out.printf(Locale.ROOT, "[medida] o corrimão da J2 no jogo: %d de %d corredores do hospital (%.3f); as variantes v9 %d, v0 %d%n", com, de, f,
				m.pecas().getOrDefault("CORRIMAO_DE_PAREDE#v9", 0), m.pecas().getOrDefault("CORRIMAO_DE_PAREDE#v0", 0));
		assertTrue(de >= 50, "poucos corredores do hospital na amostra: " + de);
		assertTrue(f >= 0.4 && f <= 0.6 + 2 * Math.sqrt(0.6 * 0.4 / de), "o corrimão fora de 40 a 60%: " + f);
		assertTrue(m.pecas().getOrDefault("CORRIMAO_DE_PAREDE#v9", 0) > 0 && m.pecas().getOrDefault("CORRIMAO_DE_PAREDE#v0", 0) > 0,
				"uma variante do corrimão sumiu no jogo");
	}

	private static String chave(Interiores.Movel m) {
		return m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia();
	}

	// ================================================================================================= as digitais e o limite

	@Test
	void naRegraDeAntesAsDigitaisDoMain() {
		// a frente 4R (no main desde 13/11/2026) muda a casa, o banco, o posto, a escola, a praça e o parque: as digitais do main de antes da 4S
		// são as de antes da 4R (o main a5e4e3a6, com a 4A): esta prova é na regra de antes das duas
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<Tipo, Long> d = RegraDa4S.naRegraDeAntes(() -> DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra()));
		long terminal = RegraDa4S.naRegraDeAntes(() -> Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1)));
		long presidio = RegraDa4S.naRegraDeAntes(() -> Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2)));
		System.out.printf(Locale.ROOT, "[medida] na regra de antes da 4S: o terminal 0x%016XL, o presídio 0x%016XL%n", terminal, presidio);
		for (Tipo t : InterioresTest.TIPOS) {
			assertEquals(DO_MAIN.get(t), d.get(t), t + ": na regra de antes da 4S, a digital do main");
		}
		assertEquals(TERMINAL_DO_MAIN, terminal, "o terminal na regra de antes da 4S");
		assertEquals(PRESIDIO_DO_MAIN, presidio, "o presídio na regra de antes da 4S");
			return null;
		});
	}

	@Test
	void comA4SSoMudamOsLugaresDela() {
		// na regra de antes da 4R (a 4R muda a casa, o banco, o posto, a escola, a praça e o parque: o que muda aqui é só o da 4S)
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		Map<Tipo, Long> d = DigitaisDa2STest.digitaisDosPredios(DigitaisDa2STest.amostra());
		List<Tipo> mudaram = new ArrayList<>();
		for (Tipo t : InterioresTest.TIPOS) {
			if (!DO_MAIN.get(t).equals(d.get(t))) {
				mudaram.add(t);
				System.out.printf(Locale.ROOT, "[medida] com a 4S: %s 0x%016XL%n", t, d.get(t));
				assertTrue(DA_4S.contains(t), "a 4S mudou os móveis de " + t);
			}
		}
		long terminal = Frente2ATest.digital(Frente2ATest.amostra(Tipo.TERMINAL, 24, 1));
		long presidio = Frente2ATest.digital(Frente2ATest.amostra(Tipo.PRESIDIO, 24, 2));
		System.out.printf(Locale.ROOT, "[medida] com a 4S, mudaram %s; o terminal 0x%016XL, o presídio 0x%016XL%n", mudaram, terminal, presidio);
		assertTrue(presidio != PRESIDIO_DO_MAIN, "a 4S não mudou o presídio");
		for (Tipo t : List.of(Tipo.HOSPITAL, Tipo.FARMACIA, Tipo.DELEGACIA, Tipo.BOMBEIROS)) {
			assertTrue(mudaram.contains(t), "a 4S não mudou " + t);
		}
			return null;
		});
	}

	/**
	 * O LIMITE NOS PRÉDIOS: todo móvel de antes continua no lugar (o mesmo móvel na mesma célula), menos os dos cômodos que a 4S promove e
	 * refaz; o novo fora deles é dela (os blocos novos; a cadeira de rodas dobrada); o que mudou no lugar é da lista das trocas, e só na
	 * variante. Os cômodos e os ambientes de base são os mesmos.
	 */
	@Test
	void oLimiteNosPredios() {
		int conferidos = 0;
		int trocados = 0;
		int dosPromovidos = 0;
		int refeitos = 0;
		Map<Mobilia, Integer> novos = new TreeMap<>();
		for (Tipo t : List.of(Tipo.HOSPITAL, Tipo.FARMACIA, Tipo.CONVENIENCIA, Tipo.POSTO, Tipo.DELEGACIA, Tipo.PRESIDIO, Tipo.BOMBEIROS,
				Tipo.SHOPPING, Tipo.ESCOLA, Tipo.BANCO, Tipo.MERCADO, Tipo.TERMINAL, Tipo.LOJA, Tipo.CASA)) {
			SplittableRandom r = new SplittableRandom(0x4511_2026L ^ t.ordinal());
			int n = t == Tipo.HOSPITAL || t == Tipo.SHOPPING || t == Tipo.TERMINAL ? 16 : t == Tipo.PRESIDIO ? 12 : 40;
			for (int k = 0; k < n; k++) {
				Predio p = predio(t, r);
				Volume v = Arquiteto.projetar(p, List.of());
				Interiores.Mobiliado antes = RegraDa4S.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
				Interiores.Mobiliado hoje = Interiores.mobiliado(p, v);
				List<Comodo> comodos = Interiores.comodos(p, v);
				Frente4ATest.Visto vh = new Frente4ATest.Visto(p, v, comodos, hoje);
				assertEquals(antes.ambientes().size(), hoje.ambientes().size(), t + ": a 4S mudou os cômodos");
				Set<Integer> promovidos = new HashSet<>();
				for (int c = 0; c < hoje.ambientes().size(); c++) {
					Ambiente a = hoje.ambientes().get(c);
					if (a != antes.ambientes().get(c)) {
						assertTrue(PROMOVIDOS.contains(a), t + ": a 4S mudou o ambiente de um cômodo para " + a);
						promovidos.add(c);
						refeitos++;
					}
				}
				Map<String, Interiores.Movel> deHoje = new HashMap<>();
				for (Interiores.Movel m : hoje.moveis()) {
					deHoje.put(chave(m) + (m.mobilia().naParede() ? "P" : ""), m);
				}
				Set<String> deAntes = new HashSet<>();
				for (Interiores.Movel m : antes.moveis()) {
					String ch = chave(m) + (m.mobilia().naParede() ? "P" : "");
					deAntes.add(ch);
					int c = vh.comodo(m);
					if (promovidos.contains(c)) {
						dosPromovidos++;
						continue;
					}
					Interiores.Movel h = deHoje.get(ch);
					assertTrue(h != null, t + ": o móvel de antes saiu de um cômodo que a 4S não refaz: " + m);
					conferidos++;
					if (!h.equals(m)) {
						assertTrue(TROCADOS.contains(m.mobilia()) && h.rumo() == m.rumo() && h.estado() == m.estado() && h.pes() == m.pes(),
								t + ": a 4S trocou um móvel que não é dela: " + m + " -> " + h);
						trocados++;
					}
				}
				for (Interiores.Movel m : hoje.moveis()) {
					String ch = chave(m) + (m.mobilia().naParede() ? "P" : "");
					if (deAntes.contains(ch) || promovidos.contains(vh.comodo(m))) {
						continue;
					}
					boolean dela = NOVOS.contains(m.mobilia()) || m.mobilia() == Mobilia.CADEIRA_DE_RODAS && m.variante() >= 1;
					assertTrue(dela, t + ": o novo num cômodo que a 4S não refaz não é dela: " + m);
					novos.merge(m.mobilia(), 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o limite da 4S nos prédios: %d móveis de antes no lugar, %d trocados no lugar, %d dos %d cômodos "
				+ "refeitos, os novos fora deles %s%n", conferidos, trocados, dosPromovidos, refeitos, novos);
		assertTrue(conferidos > 5000 && trocados > 0 && refeitos > 0 && !novos.isEmpty(), "a amostra do limite é pequena");
	}

	// ================================================================================================= os mínimos e as frequências

	/**
	 * UM ZERO NA MEDIDA É DEFEITO: cada bloco novo da 4S na amostra (a cadeira de dentista, só com o posto de saúde da 4R), cada "onde" da
	 * linha (o ONDE do Saude4S e do Emergencia4S) contado à parte, e o que DEFINE cada variante; nenhum fora dos ambientes dele.
	 */
	@Test
	void osMinimosDeCadaLinha() {
		Medida m = medida();
		System.out.printf(Locale.ROOT, "[medida] a amostra da 4S: %d prédios; as peças %s%n", m.predios(), m.pecas());
		assertTrue(m.fora().isEmpty(), "fora dos ambientes dele: " + m.fora());
		List<String> zeros = new ArrayList<>();
		for (Mobilia mo : NOVOS) {
			if (mo != Mobilia.CADEIRA_DE_DENTISTA && m.pecas().getOrDefault(mo.name(), 0) == 0) {
				zeros.add(mo.name());
			}
		}
		for (Map<Mobilia, Set<Ambiente>> t : List.of(Saude4S.ONDE, Emergencia4S.ONDE)) {
			t.forEach((mo, onde) -> {
				for (Ambiente a : onde) {
					// (o metrô e a indústria não são prédios: o abrigo neles é o oAbrigoNoMetro e o oAbrigoNaIndustria; as salas do posto de
					// saúde contam no oPostoPorDentro)
					if (a == Ambiente.PLATAFORMA_DO_METRO || a == Ambiente.MEZANINO_DO_METRO || Saude4S.DO_POSTO.contains(a)
							|| mo == Mobilia.ABRIGO_DE_MANGUEIRA && (a == Ambiente.GALPAO || a == Ambiente.USINAGEM)) {
						continue;
					}
					if (mo != Mobilia.CADEIRA_DE_DENTISTA && m.comodosCom().getOrDefault(mo.name() + "@" + a, 0) == 0) {
						zeros.add(mo.name() + "@" + a);
					}
				}
			});
		}
		// o que define cada variante (a lista do brief: a marca que a variante precisa ter no mundo)
		String[] variantes = {"ARMARIO_DE_PROVAS#v1", "ESPELHO_FALSO#v8", "ESPELHO_FALSO#v4", "TRIPE_DE_CAMERA#v2", "TRIPE_DE_CAMERA#v0",
				"MAQUINA_DE_COSTURA#v1", "MAQUINA_DE_COSTURA#v2", "MAQUINA_DE_COSTURA#v4", "BANDEJA_DA_CELA#v0", "BANDEJA_DA_CELA#v1",
				"SUPORTE_DE_EPR#v6", "SUPORTE_DE_EPR#v3", "ABRIGO_DE_MANGUEIRA#v1", "ABRIGO_DE_MANGUEIRA#v4", "MANGUEIRA_ESTENDIDA#v3",
				"MANGUEIRA_ESTENDIDA#v2", "MANGUEIRA_ESTENDIDA#v1", "CADEIRA_DE_PRESSAO#v2", "GELADEIRA_DE_VACINAS#v1", "EXPOSITOR_GIRATORIO#v4",
				"CORRIMAO_DE_PAREDE#v9", "CORRIMAO_DE_PAREDE#v0", "PORTA_PRONTUARIOS#v3", "CARRO_DE_MEDICACAO#v1", "RESPIRADOR#v1",
				"CARRINHO_DE_CURATIVO#v1", "NEGATOSCOPIO#v5", "NEGATOSCOPIO#v1", "APARELHO_DE_RAIO_X#v1", "CADEIRA_DE_COLETA#v2",
				"CARRO_DE_ANESTESIA#v1", "LAVABO_CIRURGICO#v4", "LAVADORA_INDUSTRIAL#v3", "CAMARA_FRIA_DE_GAVETAS#v2",
				"CAMARA_FRIA_DE_GAVETAS#v6", "BALANCA_ANTROPOMETRICA#v1", "LIXEIRA_DE_PEDAL#v3", "REGUA_DE_ALTURA#v0", "REGUA_DE_ALTURA#v1",
				"GRADE_DE_CELA#arrombada#v1", "GRADE_DE_CELA#arrombada#v2", "PORTA_DE_CELA#arrombada#v1", "MESA_DE_ESCRITORIO#maquina#v7",
				"CADEIRA_DE_RODAS#dobrada#v1", "CAMA_HOSPITALAR#uti#v2", "SUPORTE_DE_SORO#bombas#v2", "CARRINHO_DE_EMERGENCIA#desfibrilador#v1",
				"CARRINHO_DE_EMERGENCIA#desfibrilador#v2"};
		for (String v : variantes) {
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
		System.out.printf(Locale.ROOT, "[medida] as frequências da 4S por cômodo: %s%n", s);
		System.out.printf(Locale.ROOT, "[medida] os cômodos da amostra: %s%n", m.comodos());
		assertTrue(acima.isEmpty(), "acima de 80% dos lugares dele: " + acima);
	}

	// ================================================================================================= a regra do mundo

	/**
	 * A CONTA NÃO É O MUNDO: nos prédios da amostra, o mobiliado com a 4S passa na regra do mundo do InterioresTest (o ar e o piso, a parede
	 * de verdade atrás do de parede, um por célula, fora das entradas, o duplo no mesmo chunk, a densidade e o caminho); e o que passa de 1
	 * bloco tem o bloco de cima livre no Volume, o que avança na célula da frente a tem livre (sem móvel e no ar).
	 */
	@Test
	void aRegraDoMundoNaConta() {
		int predios = 0;
		int altos = 0;
		int avancam = 0;
		for (Object[] q : QUANTOS) {
			Tipo t = (Tipo) q[0];
			int n = Math.max(8, (Integer) q[1] / 4);
			int[] conta = {0, 0, 0};
			vistos(t, n, 5, x -> {
				InterioresTest.conferir(x.p(), x.v(), x.mob().moveis(), new HashMap<>());
				Set<String> chao = new HashSet<>();
				for (Interiores.Movel m : x.mob().moveis()) {
					if (!m.mobilia().naParede() || m.mobilia().noChaoNaVariante(m.variante())) {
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
					if (m.mobilia().precisaDoDeCima()) {
						assertTrue(!x.v().em(lx, ly + 1, lz).solida(), t + ": o alto da 4S com o bloco de cima ocupado: " + m);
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
		}
		System.out.printf(Locale.ROOT, "[medida] a regra do mundo na conta da 4S: %d prédios, %d altos da 4S, %d que avançam na frente%n", predios,
				altos, avancam);
		assertTrue(predios > 200 && altos > 0 && avancam > 0, "a amostra da regra do mundo é pequena");
	}

	// ================================================================================================= o posto de saúde

	/** Os postos de saúde da amostra (o tipo da 4R: de 1 andar, de reboco; de frente 10 a 22 e de fundo 10 a 18, as quatro frentes). */
	static List<Predio> postos(int quantos) {
		SplittableRandom r = new SplittableRandom(0x4540_5700L);
		List<Predio> l = new ArrayList<>();
		Predio.Frente[] frentes = Predio.Frente.values();
		for (int k = 0; k < quantos; k++) {
			int w = 10 + r.nextInt(13);
			int d = 10 + r.nextInt(9);
			Predio.Frente f = frentes[r.nextInt(frentes.length)];
			boolean ns = f == Predio.Frente.NORTE || f == Predio.Frente.SUL;
			int x0 = r.nextInt(4000) - 2000;
			int z0 = r.nextInt(4000) - 2000;
			double estado = 0.3 + 0.65 * r.nextDouble();
			l.add(new Predio(Tipo.POSTO_DE_SAUDE, x0, z0, x0 + (ns ? w : d) - 1, z0 + (ns ? d : w) - 1, 1, 64 + r.nextInt(8),
					Predio.Estilo.REBOCO, f, estado, r.nextLong()));
		}
		return l;
	}

	/** O que define cada sala do posto (a peça que diz o que a sala é). */
	static final Map<Ambiente, Set<Mobilia>> DEFINE_O_POSTO = Map.of(Ambiente.ESPERA_DO_POSTO, Set.of(Mobilia.CADEIRA_DE_ESPERA, Mobilia.BALCAO,
			Mobilia.BALCAO_COM_CAIXA), Ambiente.SALA_DE_VACINA, Set.of(Mobilia.GELADEIRA_DE_VACINAS), Ambiente.SALA_DE_CURATIVO,
			Set.of(Mobilia.CARRINHO_DE_CURATIVO), Ambiente.ODONTOLOGIA, Set.of(Mobilia.CADEIRA_DE_DENTISTA), Ambiente.FARMACIA_BASICA,
			Set.of(Mobilia.PRATELEIRA_DE_REMEDIOS));

	/**
	 * O POSTO DE SAÚDE POR DENTRO (a lista §3.4, SA 33): nos postos da amostra, na regra de antes da 4S nenhum móvel dela (as salas da 4R
	 * vazias); com a 4S, os móveis de antes no lugar fora das salas do posto (o consultório, que é o da 2S, e o banheiro); o novo fora delas
	 * é da 4S (o pós-passe do consultório); cada peça nos ambientes dela; cada sala com a peça que a define em 50 a 85% delas (a cadeira de
	 * dentista, o que define a odontologia, até os 80% da regra, mais a folga da amostra); as variantes da cadeira de dentista (o refletor
	 * pendurado); a regra do mundo (o InterioresTest.conferir).
	 */
	@Test
	void oPostoPorDentro() {
		Map<Ambiente, int[]> salas = new java.util.EnumMap<>(Ambiente.class);
		Map<String, Integer> pecas = new TreeMap<>();
		int[] n = new int[4];
		for (Predio p : postos(160)) {
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Interiores.Mobiliado antes = RegraDa4S.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
			Interiores.Mobiliado hoje = Interiores.mobiliado(p, v);
			Frente4ATest.Visto vh = new Frente4ATest.Visto(p, v, comodos, hoje);
			InterioresTest.conferir(p, v, hoje.moveis(), new HashMap<>());
			Set<String> deHoje = new HashSet<>();
			for (Interiores.Movel m : hoje.moveis()) {
				deHoje.add(m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia());
			}
			Set<String> deAntes = new HashSet<>();
			for (Interiores.Movel m : antes.moveis()) {
				assertTrue(!NOVOS.contains(m.mobilia()), "na regra de antes da 4S, um móvel da 4S no posto: " + m);
				String chave = m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia();
				deAntes.add(chave);
				Ambiente am = vh.ambiente(vh.comodo(m));
				if (!Saude4S.DO_POSTO.contains(am)) {
					assertTrue(deHoje.contains(chave), "o móvel de antes saiu do lugar fora das salas do posto: " + m + " (" + am + ")");
					n[1]++;
				}
			}
			for (Interiores.Movel m : hoje.moveis()) {
				Ambiente am = vh.ambiente(vh.comodo(m));
				Set<Ambiente> onde = Interiores.ONDE_DA_PARTE_3.get(m.mobilia());
				if (NOVOS.contains(m.mobilia()) && onde != null) {
					assertTrue(onde.contains(am), "fora dos ambientes dele no posto: " + m + " (" + am + ")");
				}
				if (Saude4S.DO_POSTO.contains(am)) {
					pecas.merge(m.mobilia().name() + "@" + am, 1, Integer::sum);
					if (m.mobilia() == Mobilia.CADEIRA_DE_DENTISTA && !m.pes()) {
						pecas.merge("CADEIRA_DE_DENTISTA#v" + m.variante(), 1, Integer::sum);
					}
					n[2]++;
				} else if (!deAntes.contains(m.x() + "," + m.y() + "," + m.z() + "," + m.mobilia())) {
					assertTrue(NOVOS.contains(m.mobilia()), "o novo fora das salas do posto não é da 4S: " + m + " (" + am + ")");
					n[3]++;
				}
			}
			for (int k = 0; k < comodos.size(); k++) {
				Ambiente am = vh.ambiente(k);
				if (!Saude4S.DO_POSTO.contains(am)) {
					continue;
				}
				int[] c = salas.computeIfAbsent(am, x -> new int[2]);
				c[0]++;
				boolean define = false;
				for (Interiores.Movel m : hoje.moveis()) {
					define |= vh.comodo(m) == k && DEFINE_O_POSTO.get(am).contains(m.mobilia());
				}
				c[1] += define ? 1 : 0;
			}
			n[0]++;
		}
		StringBuilder t = new StringBuilder();
		salas.forEach((am, c) -> t.append(String.format(Locale.ROOT, " %s %d de %d (%.2f);", am, c[1], c[0], c[1] / (double) c[0])));
		System.out.printf(Locale.ROOT, "[medida] o posto por dentro: %d postos, %d móveis de antes no lugar, %d nas salas do posto, %d da 4S no "
				+ "consultório e na espera de fora delas; o que define cada sala:%s as peças %s%n", n[0], n[1], n[2], n[3], t, pecas);
		for (Ambiente am : Saude4S.DO_POSTO) {
			int[] c = salas.get(am);
			assertTrue(c != null && c[0] > 0, "nenhuma sala " + am + " na amostra dos postos");
			double f = c[1] / (double) c[0];
			assertTrue(f >= 0.5, am + ": a peça que a define em menos da metade das salas: " + f);
			if (am != Ambiente.ESPERA_DO_POSTO && am != Ambiente.FARMACIA_BASICA) {
				assertTrue(f <= 0.85, am + ": o que a define acima de 80% (com a folga da amostra): " + f);
			}
		}
		assertTrue(pecas.getOrDefault("CADEIRA_DE_DENTISTA#v2", 0) > 0, "nenhuma cadeira de dentista com o refletor pendurado");
		for (String k : List.of("GELADEIRA_DE_VACINAS@SALA_DE_VACINA", "CADEIRA_DE_COLETA@SALA_DE_VACINA", "CARRINHO_DE_CURATIVO@SALA_DE_CURATIVO",
				"MACA_DE_EXAME@SALA_DE_CURATIVO", "CADEIRA_DE_DENTISTA@ODONTOLOGIA", "PRATELEIRA_DE_REMEDIOS@FARMACIA_BASICA",
				"LIXEIRA_DE_PEDAL@ODONTOLOGIA", "PORTA_PRONTUARIOS@ESPERA_DO_POSTO")) {
			assertTrue(pecas.getOrDefault(k, 0) > 0, "nenhum " + k + " na amostra dos postos");
		}
	}

	// ================================================================================================= o custo

	/** O CUSTO: a conta do prédio mobiliado com a 4S e sem ela (os mesmos prédios), a média por prédio (só a medida: nenhum teste afirma tempo). */
	@Test
	void oCustoDaConta() {
		List<Predio> l = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(0x45C0_57L);
		for (Tipo t : List.of(Tipo.HOSPITAL, Tipo.FARMACIA, Tipo.DELEGACIA, Tipo.PRESIDIO, Tipo.BOMBEIROS, Tipo.ESCOLA, Tipo.SHOPPING)) {
			for (int k = 0; k < (t == Tipo.HOSPITAL || t == Tipo.SHOPPING || t == Tipo.PRESIDIO ? 12 : 30); k++) {
				l.add(predio(t, r));
			}
		}
		for (int volta = 0; volta < 2; volta++) {
			long a0 = System.nanoTime();
			for (Predio p : l) {
				RegraDa4S.naRegraDeAntes(() -> Interiores.mobiliado(p, Arquiteto.projetar(p, List.of())));
			}
			long a1 = System.nanoTime();
			for (Predio p : l) {
				Interiores.mobiliado(p, Arquiteto.projetar(p, List.of()));
			}
			long a2 = System.nanoTime();
			double antes = (a1 - a0) / 1e6 / l.size();
			double hoje = (a2 - a1) / 1e6 / l.size();
			System.out.printf(Locale.ROOT, "[medida] o custo (volta %d): %.2f ms por prédio sem a 4S, %.2f com ela (%+.0f%%)%n", volta, antes, hoje,
					100 * (hoje / antes - 1));
		}
	}

	// ================================================================================================= a indústria

	/**
	 * O ABRIGO DE MANGUEIRA NA INDÚSTRIA (a lista: "a indústria pelo pós-passe do galpao_pela_planta"): nas obras da amostra da indústria
	 * (as do Frente4ATest), os de parede de antes no lugar e na mesma ordem (a prova do limite: a 4S só acrescenta abrigos no fim); cada
	 * abrigo num GALPAO ou USINAGEM de 12 células ou mais, com a parede de verdade atrás no bloco de cima, fora das células dos outros de
	 * parede, um por galpão; os móveis do chão iguais (a 4S não mexe neles); a frequência por galpão entre 20 e 60%; na regra de antes, nenhum.
	 */
	@Test
	void oAbrigoNaIndustria() {
		int[] n = new int[3];
		Map<Integer, Integer> variantes = new TreeMap<>();
		Frente4ATest.obras(40, o -> {
			List<Industria3I.NaParede> antes = RegraDa4S.naRegraDeAntes(() -> InterioresDaIndustria.daParede(o.obra(), o.de(), o.semente(), o.estado()));
			List<Industria3I.NaParede> hoje = InterioresDaIndustria.daParede(o.obra(), o.de(), o.semente(), o.estado());
			assertEquals(RegraDa4S.naRegraDeAntes(() -> InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado())),
					InterioresDaIndustria.local(o.obra(), o.de(), o.semente(), o.estado()), o.nome() + ": a 4S mexeu nos móveis do chão da indústria");
			assertTrue(hoje.size() >= antes.size() && hoje.subList(0, antes.size()).equals(antes), o.nome() + ": os de parede de antes saíram do lugar");
			for (Industria3I.NaParede w : antes) {
				assertTrue(w.mobilia() != Mobilia.ABRIGO_DE_MANGUEIRA, o.nome() + ": na regra de antes da 4S, um abrigo na indústria");
			}
			Volume v = InterioresDaIndustria.volume(o.obra());
			List<Comodos.Comodo> comodos = Comodos.de(v);
			Ambiente[] amb = InterioresDaIndustria.ambientes(o.de(), comodos);
			Set<Long> usadas = new HashSet<>();
			for (Industria3I.NaParede w : antes) {
				usadas.add(Industria3I.chave(w.x(), w.y(), w.z()));
			}
			Set<Integer> comAbrigo = new HashSet<>();
			for (Industria3I.NaParede w : hoje.subList(antes.size(), hoje.size())) {
				assertEquals(Mobilia.ABRIGO_DE_MANGUEIRA, w.mobilia(), o.nome() + ": a 4S pôs outra coisa na parede da indústria");
				assertTrue(usadas.add(Industria3I.chave(w.x(), w.y(), w.z())), o.nome() + ": o abrigo na célula de outro de parede: " + w);
				int k = -1;
				for (int j = 0; j < comodos.size() && k < 0; j++) {
					Comodos.Comodo c = comodos.get(j);
					if (c.y == w.y() && c.contem(w.x(), w.z())) {
						k = j;
					}
				}
				assertTrue(k >= 0 && (amb[k] == Ambiente.GALPAO || amb[k] == Ambiente.USINAGEM) && comodos.get(k).tamanho() >= 12,
						o.nome() + ": o abrigo fora de um galpão: " + w);
				assertTrue(comAbrigo.add(k), o.nome() + ": dois abrigos no mesmo galpão");
				assertTrue(Industria3I.paredeAtras(v, comodos.get(k), w.x(), w.z(), w.rumo()), o.nome() + ": o abrigo sem a parede atrás: " + w);
				variantes.merge(w.variante(), 1, Integer::sum);
				n[1]++;
			}
			for (int j = 0; j < comodos.size(); j++) {
				if ((amb[j] == Ambiente.GALPAO || amb[j] == Ambiente.USINAGEM) && comodos.get(j).tamanho() >= 12) {
					n[0]++;
				}
			}
			n[2]++;
		});
		double f = n[1] / (double) Math.max(1, n[0]);
		System.out.printf(Locale.ROOT, "[medida] o abrigo de mangueira na indústria: %d em %d galpões de %d obras (%.3f por galpão), as variantes %s%n",
				n[1], n[0], n[2], f, variantes);
		assertTrue(n[1] > 0, "nenhum abrigo na indústria da amostra");
		assertTrue(f >= 0.20 && f <= 0.60, "o abrigo por galpão fora de 20 a 60%: " + f);
	}

	// ================================================================================================= o metrô

	/**
	 * O ABRIGO DE MANGUEIRA NO METRÔ (a lista: "o metrô pelo metro_na_decoracao"): nos metrôs da amostra do Frente4ATest (as metrópoles do
	 * Frente3ITest), ao menos um, cada um uma vez por célula, fora das células da 1F, da 3I e da 4A, e só onde o plano do metrô do chunk tem o
	 * ar no bloco dele e o azulejo atrás (a prova do mundo); na regra de antes da 4S, nenhum.
	 */
	@Test
	void oAbrigoNoMetro() {
		com.devilsden.ruinas.povoado.Povoados povoados = new com.devilsden.ruinas.povoado.Povoados(91, (x, z) -> false);
		double[] pesos = {25, 25, 25, 25};
		int metros = 0;
		int abrigos = 0;
		int[] estacoes = new int[2];
		Map<Integer, Integer> variantes = new TreeMap<>();
		for (long semente = 1; metros < 20 && semente < 400; semente++) {
			com.devilsden.ruinas.povoado.Povoados.Povoado m = new com.devilsden.ruinas.povoado.Povoados.Povoado(
					com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			com.devilsden.ruinas.estrada.Greide g = new com.devilsden.ruinas.estrada.Greide(
					(x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			com.devilsden.ruinas.cidade.PlantaDoMetro metro = com.devilsden.ruinas.cidade.PlantaDaMetropole.de(m, povoados, g, List.of(), pesos).metro();
			if (metro == null) {
				continue;
			}
			metros++;
			// as estações (o meio de cada uma na linha dela): o abrigo conta para a estação mais perto
			List<int[]> centros = new ArrayList<>();
			for (com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao e : metro.estacoes()) {
				com.devilsden.ruinas.cidade.PlantaDoMetro.Linha li = metro.linhas().get(e.linha());
				centros.add(new int[] {li.x(e.s(), 0), li.z(e.s(), 0)});
			}
			estacoes[0] += centros.size();
			Set<Integer> comAbrigo = new HashSet<>();
			Set<String> vistas = new HashSet<>();
			Set<String> usadas = new HashSet<>();
			for (int x0 = 5000 - 640; x0 < 5000 + 640; x0 += 256) {
				for (int z0 = -3000 - 640; z0 < -3000 + 640; z0 += 256) {
					for (Interiores.Movel o : InterioresDoMetro.doMetro(metro, x0, z0, x0 + 255, z0 + 255)) {
						usadas.add(o.x() + "," + o.z());
					}
					for (Rua4A.NoMetro l : Rua4A.doMetro(metro, x0, z0, x0 + 255, z0 + 255)) {
						usadas.add(l.x() + "," + l.z());
					}
				}
			}
			for (int x0 = 5000 - 640; x0 < 5000 + 640; x0 += 256) {
				for (int z0 = -3000 - 640; z0 < -3000 + 640; z0 += 256) {
					int fx0 = x0;
					int fz0 = z0;
					assertTrue(RegraDa4S.naRegraDeAntes(() -> Emergencia4S.doMetro(metro, fx0, fz0, fx0 + 255, fz0 + 255)).isEmpty(),
							"na regra de antes da 4S, um abrigo no metrô");
					Map<Long, com.devilsden.ruinas.estrada.PlanoDoMetro.Plano> planos = new HashMap<>();
					for (Interiores.Movel a : Emergencia4S.doMetro(metro, x0, z0, x0 + 255, z0 + 255)) {
						assertEquals(Mobilia.ABRIGO_DE_MANGUEIRA, a.mobilia());
						assertTrue(vistas.add(a.x() + "," + a.z()), "dois abrigos na mesma célula do metrô: " + a);
						assertTrue(!usadas.contains(a.x() + "," + a.z()), "o abrigo na célula de outro móvel do metrô: " + a);
						assertTrue(Emergencia4S.naParedeDoPlano(metro, planos, a.x(), a.y() + 1, a.z(), (a.rumo() + 2) & 3),
								"o abrigo do metrô sem o ar ou sem o azulejo atrás no plano: " + a);
						abrigos++;
						variantes.merge(a.variante(), 1, Integer::sum);
						int perto = -1;
						long d2 = Long.MAX_VALUE;
						for (int k = 0; k < centros.size(); k++) {
							long dx = a.x() - centros.get(k)[0];
							long dz = a.z() - centros.get(k)[1];
							if (dx * dx + dz * dz < d2) {
								d2 = dx * dx + dz * dz;
								perto = k;
							}
						}
						comAbrigo.add(perto);
					}
				}
			}
			estacoes[1] += comAbrigo.size();
		}
		double f = estacoes[1] / (double) Math.max(1, estacoes[0]);
		System.out.printf(Locale.ROOT, "[medida] o abrigo de mangueira no metrô: %d em %d metrôs, em %d de %d estações (%.3f), as variantes %s%n",
				abrigos, metros, estacoes[1], estacoes[0], f, variantes);
		assertTrue(metros > 5 && abrigos > 0, "nenhum abrigo no metrô da amostra");
		// o raro fica raro: a estação com o abrigo entre 20 e 60% delas
		assertTrue(f >= 0.20 && f <= 0.60, "as estações com o abrigo fora de 20 a 60%: " + f);
	}
}
