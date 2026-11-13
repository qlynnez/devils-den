package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.cidade.Predio.Frente;

/**
 * Os INTERIORES DA INDÚSTRIA (a 3ª leva da decoração, 16/10/2026), nas obras desenhadas pelas Ruínas sem o jogo (Desenhos.entrada e
 * Desenhos.planta): todo móvel no vazio da obra, em cima de um bloco sólido, um por célula; o escritório e o refeitório da entrada e os
 * galpões dos lotes com os móveis deles; o mesmo resultado duas vezes; a colocada girada leva cada móvel para a coluna certa do mundo.
 */
class InterioresDaIndustriaTest {

	/** A regra de antes da 4A sai da linha do teste no fim de cada um (as provas desta classe que a ligam são as das frentes de antes). */
	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	@Test
	void aEntradaEOsLotesMobiliados() {
		SplittableRandom r = new SplittableRandom(1016);
		Map<Ambiente, Map<Mobilia, Integer>> porAmbiente = new EnumMap<>(Ambiente.class);
		int obras = 0;
		int comMoveis = 0;
		Map<String, Integer> porTipo = new java.util.TreeMap<>();
		for (int k = 0; k < 30; k++) {
			long semente = r.nextLong();
			double estado = 0.3 + 0.6 * r.nextDouble();
			Obra.Pronta entrada = Desenhos.entrada(150, 50, 75, r.nextBoolean() ? 1 : -1, semente, estado).obra();
			comMoveis += conferir(entrada, InterioresDaIndustria.DeQue.ENTRADA, semente, estado, porAmbiente) ? 1 : 0;
			obras++;
			for (TipoDePlanta t : TipoDePlanta.values()) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(12) : 64 + r.nextInt(36);
				int lv = 64 + r.nextInt(28);
				Obra.Pronta lote = Desenhos.planta(t, lu, lv, semente ^ t.ordinal(), estado).obra();
				boolean tem = conferir(lote, InterioresDaIndustria.deQue(t), semente, estado, porAmbiente);
				comMoveis += tem ? 1 : 0;
				porTipo.merge(t + (tem ? " com" : " sem"), 1, Integer::sum);
				obras++;
			}
		}
		System.out.println("[InterioresDaIndustriaTest] " + comMoveis + " de " + obras + " obras com móveis " + porTipo + ": " + porAmbiente);
		// a 4ª leva: a sala de controle (os painéis, os quadros elétricos), não mais o escritório da cidade
		exige(porAmbiente, Ambiente.ESCRITORIO_DA_INDUSTRIA, Mobilia.PAINEL_DE_CONTROLE, Mobilia.QUADRO_ELETRICO, Mobilia.CADEIRA_GIRATORIA,
				Mobilia.ARQUIVO_DE_ACO, Mobilia.BANCADA_DE_FERRAMENTAS);
		exige(porAmbiente, Ambiente.REFEITORIO, Mobilia.MESA_DE_REFEITORIO, Mobilia.BALCAO, Mobilia.FOGAO_INDUSTRIAL);
		exige(porAmbiente, Ambiente.GALPAO, Mobilia.PRATELEIRA_PORTA_PALLET, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.TAMBOR);
		// a 4ª leva (16/10/2026): o buraco do telhado não parte mais o galpão, e a máquina no meio não o tira da conta (antes, 100 de 180);
		// as que sobram vazias são os lotes sem nada coberto (a bacia dos tanques, os silos)
		assertTrue(comMoveis >= obras * 0.75, "poucas obras com móveis: " + comMoveis + " de " + obras);
		for (String t : new String[] {"METALURGICA", "ARMAZEM", "SUBESTACAO"}) {
			int com = porTipo.getOrDefault(t + " com", 0);
			assertTrue(com >= 0.85 * (com + porTipo.getOrDefault(t + " sem", 0)), t + " vazio: " + porTipo);
		}
	}

	private static boolean conferir(Obra.Pronta o, InterioresDaIndustria.DeQue de, long semente, double estado,
			Map<Ambiente, Map<Mobilia, Integer>> porAmbiente) {
		List<Interiores.Movel> moveis = InterioresDaIndustria.local(o, de, semente, estado);
		assertEquals(moveis, InterioresDaIndustria.local(o, de, semente, estado), "o mesmo resultado duas vezes");
		var v = InterioresDaIndustria.volume(o);
		List<Comodos.Comodo> comodos = Comodos.de(v);
		Ambiente[] amb = InterioresDaIndustria.ambientes(de, comodos);
		Set<Long> vistos = new HashSet<>();
		for (Interiores.Movel m : moveis) {
			assertTrue(vistos.add(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z()), "dois móveis na mesma célula: " + m);
			assertTrue(!o.em(m.x(), m.y(), m.z()).solido(), "dentro de um bloco da obra: " + m);
			assertTrue(o.em(m.x(), m.y() - 1, m.z()).solido(), "voando: " + m);
			assertTrue(!m.mobilia().duplo(), "duplo na obra girada: " + m);
			for (int k = 0; k < comodos.size(); k++) {
				Comodos.Comodo c = comodos.get(k);
				if (c.y == m.y() && c.contem(m.x(), m.z())) {
					porAmbiente.computeIfAbsent(amb[k], a -> new EnumMap<>(Mobilia.class)).merge(m.mobilia(), 1, Integer::sum);
				}
			}
		}
		return !moveis.isEmpty();
	}

	@Test
	void aColocadaGiradaLevaOMovelParaACelulaCerta() {
		Obra.Pronta o = Desenhos.entrada(150, 50, 75, 1, 77, 0.8).obra();
		for (Frente f : Frente.values()) {
			Colocada c = new Colocada(o, 1000, -500, 64, f);
			for (Interiores.Movel m : InterioresDaIndustria.noMundo(c, InterioresDaIndustria.DeQue.ENTRADA, 0.8)) {
				int[] uv = c.local(m.x(), m.z());
				// a coluna do mundo volta para uma célula vazia da obra com o chão embaixo
				assertTrue(!o.em(uv[0], m.y() - 64, uv[1]).solido() && o.em(uv[0], m.y() - 65, uv[1]).solido(), f + ": fora do lugar " + m);
			}
		}
	}

	private static void exige(Map<Ambiente, Map<Mobilia, Integer>> porAmbiente, Ambiente a, Mobilia... moveis) {
		Map<Mobilia, Integer> dele = porAmbiente.getOrDefault(a, Map.of());
		for (Mobilia m : moveis) {
			assertTrue(dele.getOrDefault(m, 0) > 0, a + " sem nenhum " + m + ": " + dele);
		}
	}

	// ======================================================================== a decoração parte 3 (a frente 1F, 18/10/2026): o galpão pela planta

	/**
	 * A DIGITAL dos móveis da indústria por obra (a entrada e cada TipoDePlanta), na amostra fixa de 40 sementes (o x, o y, o z, o móvel, o
	 * rumo, o estado e a variante de cada um, na ordem): a régua da prova do limite do galpão pela planta. 'n' recebe quantos móveis.
	 */
	static java.util.Map<String, Long> digitais(java.util.Map<String, Integer> n) {
		java.util.Map<String, Long> h = new java.util.TreeMap<>();
		SplittableRandom r = new SplittableRandom(2026_10_18L);
		for (int k = 0; k < 40; k++) {
			long semente = r.nextLong();
			double estado = 0.2 + 0.75 * r.nextDouble();
			somar(h, n, "ENTRADA", InterioresDaIndustria.local(Desenhos.entrada(150, 50, 75, r.nextBoolean() ? 1 : -1, semente, estado).obra(),
					InterioresDaIndustria.DeQue.ENTRADA, semente, estado));
			for (TipoDePlanta t : TipoDePlanta.values()) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(12) : 64 + r.nextInt(36);
				int lv = 64 + r.nextInt(28);
				Obra.Pronta lote = Desenhos.planta(t, lu, lv, semente ^ t.ordinal(), estado).obra();
				somar(h, n, t.name(), InterioresDaIndustria.local(lote, InterioresDaIndustria.deQue(t), semente, estado));
			}
		}
		return h;
	}

	private static void somar(java.util.Map<String, Long> h, java.util.Map<String, Integer> n, String de, List<Interiores.Movel> moveis) {
		long d = h.getOrDefault(de, 0x1D0_D161_7AL);
		for (Interiores.Movel m : moveis) {
			d = com.devilsden.ruinas.povoado.Povoados.mistura(d * 31 + m.x());
			d = com.devilsden.ruinas.povoado.Povoados.mistura(d * 31 + m.y());
			d = com.devilsden.ruinas.povoado.Povoados.mistura(d * 31 + m.z());
			d = com.devilsden.ruinas.povoado.Povoados.mistura(d * 31 + m.mobilia().name().hashCode());
			d = com.devilsden.ruinas.povoado.Povoados.mistura(d * 31 + m.rumo() * 7 + m.estado().ordinal() * 2 + m.variante() * 101);
		}
		h.put(de, d);
		n.merge(de, moveis.size(), Integer::sum);
	}

	/**
	 * As DIGITAIS DE ANTES (tiradas na base da onda 1, o commit de reserva 97ee1c7b, antes do galpão pela planta, com a amostra do digitais):
	 * a entrada, o armazém, a química, os silos e a subestação não mudam (a prova do limite); a metalúrgica muda (a usinagem).
	 */
	static final java.util.Map<String, Long> DIGITAIS_DE_ANTES = java.util.Map.of("ARMAZEM", 0x8A2A1CAB9B72B7C3L, "ENTRADA", 0x26413B989342A65EL,
			"METALURGICA", 0x0ECF64E624EC5CD0L, "QUIMICA", 0x02A3453885AE12DCL, "SILOS", 0xE72D2630442C63F2L, "SUBESTACAO", 0x6BB62C476A16102EL);
	/** A digital da metalúrgica com a usinagem (a 1F, 18/10/2026: o galpão pela planta): 0xF3C50F680A07FCE5 em 2.719 móveis (antes, 4.360). */
	static final long DIGITAL_DA_USINAGEM = 0xF3C50F680A07FCE5L;

	@Test
	void aProvaDoLimiteDoGalpaoPelaPlanta() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		java.util.Map<String, Integer> n = new java.util.TreeMap<>();
		// desde a 3I (05/11/2026): a prova da 1F é a de antes da 3I (o pós-passe dela tem a prova própria: aProvaDoLimiteDa3I)
		java.util.Map<String, Long> h = RegraDa3I.naRegraDeAntes(() -> digitais(n));
		StringBuilder t = new StringBuilder();
		h.forEach((k, v) -> t.append(String.format(java.util.Locale.ROOT, " %s=0x%016XL(%d)", k, v, n.get(k))));
		System.out.println("[InterioresDaIndustriaTest] as digitais:" + t);
		for (java.util.Map.Entry<String, Long> e : DIGITAIS_DE_ANTES.entrySet()) {
			if (e.getKey().equals("METALURGICA")) {
				assertTrue(!e.getValue().equals(h.get(e.getKey())), "a metalúrgica não mudou (a usinagem não entrou)");
				assertEquals(DIGITAL_DA_USINAGEM, h.get(e.getKey()), "a usinagem mudou");
			} else {
				assertEquals(e.getValue(), h.get(e.getKey()), e.getKey() + " mudou (só a metalúrgica muda)");
			}
		}
			return null;
		});
	}

	/**
	 * A USINAGEM (o galpão da metalúrgica): a fileira de tornos (2 a 5, ponta com ponta, todos virados para o mesmo lado, o corredor de 2 na
	 * frente) em 60 a 80% das usinagens (o que define a sala); o fundo do galpão de hoje (a porta-pallet, a bancada) junto; o torno só na
	 * usinagem; as variantes do torno todas saem (o verde 60%, o cinza 40%).
	 */
	@Test
	void aUsinagemComOsTornos() {
		SplittableRandom r = new SplittableRandom(1018);
		int usinagens = 0;
		int comTorno = 0;
		int comFundo = 0;
		int[] variantes = new int[6];
		java.util.Map<Integer, Integer> fileiras = new java.util.TreeMap<>();
		for (int k = 0; k < 120; k++) {
			long semente = r.nextLong();
			double estado = 0.2 + 0.75 * r.nextDouble();
			Obra.Pronta o = Desenhos.planta(TipoDePlanta.METALURGICA, 64 + r.nextInt(36), 64 + r.nextInt(28), semente, estado).obra();
			List<Interiores.Movel> moveis = InterioresDaIndustria.local(o, InterioresDaIndustria.DeQue.METALURGICA, semente, estado);
			var v = InterioresDaIndustria.volume(o);
			List<Comodos.Comodo> comodos = Comodos.de(v);
			Ambiente[] amb = InterioresDaIndustria.ambientes(InterioresDaIndustria.DeQue.METALURGICA, comodos);
			for (int c = 0; c < comodos.size(); c++) {
				if (amb[c] != Ambiente.USINAGEM) {
					assertTrue(amb[c] == Ambiente.NENHUM, "a metalúrgica com outro ambiente: " + amb[c]);
					continue;
				}
				Comodos.Comodo cc = comodos.get(c);
				usinagens++;
				int tornos = 0;
				boolean fundo = false;
				java.util.Set<Long> deTorno = new java.util.HashSet<>();
				for (Interiores.Movel m : moveis) {
					if (m.y() != cc.y || !cc.contem(m.x(), m.z())) {
						continue;
					}
					if (m.mobilia() == Mobilia.TORNO_MECANICO) {
						tornos++;
						variantes[m.variante()]++;
						deTorno.add(((long) m.x() << 32) ^ (m.z() & 0xFFFFFFFFL));
						// o corredor do operador: as 2 da frente sem móvel que fecha o caminho
						for (int d = 1; d <= 2; d++) {
							int fx = m.x() + d * Comodos.DX[m.rumo()];
							int fz = m.z() + d * Comodos.DZ[m.rumo()];
							for (Interiores.Movel o2 : moveis) {
								assertTrue(o2.y() != m.y() || o2.x() != fx || o2.z() != fz || o2.mobilia().passavel(), "o corredor do torno fechado: " + o2);
							}
						}
					}
					fundo |= m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET || m.mobilia() == Mobilia.BANCADA_DE_FERRAMENTAS;
				}
				comTorno += tornos > 0 ? 1 : 0;
				comFundo += fundo ? 1 : 0;
				if (tornos > 0) {
					fileiras.merge(Math.min(tornos, 9), 1, Integer::sum);
				}
			}
			for (Interiores.Movel m : moveis) {
				assertTrue(m.mobilia() != Mobilia.TORNO_MECANICO || InterioresDaIndustria.ONDE.get(Mobilia.TORNO_MECANICO).contains(Ambiente.USINAGEM));
			}
		}
		double f = comTorno / (double) usinagens;
		int verdes = variantes[0] + variantes[2] + variantes[3] + variantes[5];
		int total = java.util.Arrays.stream(variantes).sum();
		System.out.printf(java.util.Locale.ROOT, "[InterioresDaIndustriaTest] a usinagem: %d cômodos, %d com tornos (%.0f%%), %d com o fundo do galpão; os tornos por"
				+ " cômodo %s; as variantes %s (o verde %.0f%%)%n", usinagens, comTorno, 100 * f, comFundo, fileiras, java.util.Arrays.toString(variantes),
				100.0 * verdes / Math.max(1, total));
		assertTrue(f >= 0.60 && f <= 0.80, "a fileira de tornos fora de 60 a 80% das usinagens: " + f);
		assertTrue(comFundo >= 0.8 * usinagens, "a usinagem sem o fundo do galpão: " + comFundo + " de " + usinagens);
		for (int q : variantes) {
			assertTrue(q > 0, "uma variante do torno que nunca sai: " + java.util.Arrays.toString(variantes));
		}
	}

	// ======================================================================== a decoração parte 3 (a frente 3I, 05/11/2026): o pós-passe da 3I

	/** As DIGITAIS COM A 3I (na amostra do digitais, 05/11/2026): só as obras onde a 3I pôs ou trocou algo mudam (a prova do limite). */
	static final java.util.Map<String, Long> DIGITAIS_DA_3I = java.util.Map.of(
			"ARMAZEM", 0x5527922EDE961256L, "ENTRADA", 0xCFE237F90995D63EL, "METALURGICA", 0xCAA1D9E8EC6AA7AAL,
			"QUIMICA", 0x4DA96AE891E5D29BL, "SILOS", 0x6D3F733A353EF0A7L, "SUBESTACAO", 0x6BB62C476A16102EL);

	/** O que o pós-passe da 3I pode ACRESCENTAR numa obra (a lista §3.6; a bancada do posto de solda; as caixas do dominó; o do chão do relógio). */
	static final Set<Mobilia> NOVOS_DA_3I = java.util.EnumSet.of(Mobilia.PRENSA_EXCENTRICA, Mobilia.POSTO_DE_SOLDA, Mobilia.BANCADA_DE_FERRAMENTAS,
			Mobilia.ESTEIRA_DE_ROLETES, Mobilia.EPIS_LARGADOS, Mobilia.CAIXA_DE_PAPELAO, Mobilia.ENGRADADOS, Mobilia.RELOGIO_DE_PONTO);

	/**
	 * A PROVA DO LIMITE DA 3I (a lição a-troca-no-lugar-confere-so-o-que-e-novo): na regra de antes, as seis digitais de antes exatas (a da
	 * usinagem e as cinco de antes da 1F); com a 3I, em cada obra da amostra, os móveis de antes no mesmo lugar, na mesma ordem, com o mesmo
	 * móvel e o mesmo rumo (só a prateleira porta-pallet troca a variante: o andar caído e o dominó; nada mais troca o estado), e o que é novo
	 * é da lista da 3I. A entrada, a subestação e os lotes sem nada da 3I saem iguais.
	 */
	@Test
	void aProvaDoLimiteDa3I() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		java.util.Map<String, Integer> n0 = new java.util.TreeMap<>();
		java.util.Map<String, Long> antes = RegraDa3I.naRegraDeAntes(() -> digitais(n0));
		for (java.util.Map.Entry<String, Long> e : DIGITAIS_DE_ANTES.entrySet()) {
			assertEquals(e.getKey().equals("METALURGICA") ? DIGITAL_DA_USINAGEM : e.getValue(), antes.get(e.getKey()), e.getKey() + " na regra de antes");
		}
		int obras = 0;
		int mudaram = 0;
		int iguais = 0;
		int trocas = 0;
		java.util.Map<Mobilia, Integer> novos = new java.util.TreeMap<>();
		SplittableRandom r = new SplittableRandom(2026_10_18L);
		for (int k = 0; k < 40; k++) {
			long semente = r.nextLong();
			double estado = 0.2 + 0.75 * r.nextDouble();
			List<Object[]> lista = new java.util.ArrayList<>();
			lista.add(new Object[] {Desenhos.entrada(150, 50, 75, r.nextBoolean() ? 1 : -1, semente, estado).obra(), InterioresDaIndustria.DeQue.ENTRADA});
			for (TipoDePlanta t : TipoDePlanta.values()) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(12) : 64 + r.nextInt(36);
				int lv = 64 + r.nextInt(28);
				lista.add(new Object[] {Desenhos.planta(t, lu, lv, semente ^ t.ordinal(), estado).obra(), InterioresDaIndustria.deQue(t)});
			}
			for (Object[] o : lista) {
				Obra.Pronta obra = (Obra.Pronta) o[0];
				InterioresDaIndustria.DeQue de = (InterioresDaIndustria.DeQue) o[1];
				List<Interiores.Movel> velhos = RegraDa3I.naRegraDeAntes(() -> InterioresDaIndustria.local(obra, de, semente, estado));
				List<Interiores.Movel> com = InterioresDaIndustria.local(obra, de, semente, estado);
				obras++;
				assertTrue(com.size() >= velhos.size(), "a 3I tirou móveis: " + de);
				for (int i = 0; i < velhos.size(); i++) {
					Interiores.Movel a = velhos.get(i);
					Interiores.Movel b = com.get(i);
					assertTrue(a.x() == b.x() && a.y() == b.y() && a.z() == b.z() && a.mobilia() == b.mobilia() && a.rumo() == b.rumo(),
							"a 3I mudou o lugar de um móvel de antes: " + a + " -> " + b);
					if (!a.equals(b)) {
						assertEquals(Mobilia.PRATELEIRA_PORTA_PALLET, a.mobilia(), "a 3I trocou o que não é dela: " + a + " -> " + b);
						assertEquals(a.estado(), b.estado(), "a porta-pallet trocou o estado: " + b);
						trocas++;
					} else {
						iguais++;
					}
				}
				for (int i = velhos.size(); i < com.size(); i++) {
					Interiores.Movel m = com.get(i);
					assertTrue(NOVOS_DA_3I.contains(m.mobilia()), "um móvel novo fora da lista da 3I: " + m);
					novos.merge(m.mobilia(), 1, Integer::sum);
				}
				mudaram += com.equals(velhos) ? 0 : 1;
			}
		}
		java.util.Map<String, Integer> n = new java.util.TreeMap<>();
		java.util.Map<String, Long> h = digitais(n);
		StringBuilder t = new StringBuilder();
		h.forEach((k, v) -> t.append(String.format(java.util.Locale.ROOT, " %s=0x%016XL(%d)", k, v, n.get(k))));
		System.out.println("[InterioresDaIndustriaTest] a 3I: " + mudaram + " de " + obras + " obras mudaram; " + iguais + " móveis de antes iguais, "
				+ trocas + " trocados no lugar; os novos " + novos + "; as digitais com a 3I:" + t);
		assertTrue(mudaram > 0 && trocas > 0, "a 3I não mudou nada na amostra");
		for (java.util.Map.Entry<String, Long> e : DIGITAIS_DA_3I.entrySet()) {
			assertEquals(e.getValue(), h.get(e.getKey()), e.getKey() + " com a 3I");
		}
			return null;
		});
	}

	/** A variante do torno em toda a faixa do dado (as 6, nas partes da conta), e o lote destruído puxando para o gasto e o desmontado. */
	@Test
	void aVarianteDoTorno() {
		int[] bom = new int[6];
		int[] ruim = new int[6];
		for (int i = 0; i < 10_000; i++) {
			bom[InterioresDaIndustria.varianteDoTorno((i + 0.5) / 10_000, 0.8)]++;
			ruim[InterioresDaIndustria.varianteDoTorno((i + 0.5) / 10_000, 0.3)]++;
		}
		assertEquals(2000, bom[0], 2);
		assertEquals(2500, bom[4], 2);
		assertTrue(ruim[0] == 0 && ruim[2] + ruim[3] > bom[2] + bom[3], "o lote destruído não puxa para o gasto");
	}
}
