package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

/**
 * O AEROPORTO POR DENTRO (a decoração parte 3, a frente 1D, 18/10/2026): o terminal partido (o saguão com o check-in, a restituição, a revista,
 * a espera em cima), o hangar com a oficina na parede e a torre como sala de controle, nos tamanhos da PlantaDoAeroporto (o terminal regional
 * de 60 a 100 de frente e 29 de corpo, o internacional de 100 a 160 e 37, as pontes de embarque atrás; o hangar de 40 por 32, o grande e o
 * hangarzinho; a torre de 14 e de 16). As regras de sempre (o InterioresTest.conferir) e as faixas dos itens novos.
 */
class InterioresDoAeroportoTest {

	/** A regra de antes da 4A sai da linha do teste no fim de cada um (as provas desta classe que a ligam são as das frentes de antes). */
	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	/** Um terminal (o regional ou o internacional), virado para um lado qualquer. */
	static Predio terminal(SplittableRandom r) {
		boolean grande = r.nextDouble() < 0.4;
		int lt = grande ? 100 + r.nextInt(61) : 60 + r.nextInt(41);
		int d = (grande ? 37 : 29) + (grande || r.nextDouble() < 0.6 ? 20 : 0);
		return predio(Tipo.TERMINAL, lt, d, grande ? 3 : 2, r);
	}

	/** Um hangar (o regional de 40 por 32, o grande do internacional, o hangarzinho de 12). */
	static Predio hangar(SplittableRandom r) {
		double u = r.nextDouble();
		int w = u < 0.4 ? 40 : u < 0.7 ? 48 + 4 * r.nextInt(5) : 12;
		int d = u < 0.4 ? 32 : u < 0.7 ? 40 + 4 * r.nextInt(3) : 12;
		return predio(Tipo.HANGAR, w, d, 1, r);
	}

	/** A torre de controle (a regional de 14, a internacional de 16). */
	static Predio torre(SplittableRandom r) {
		int lado = r.nextBoolean() ? 14 : 16;
		return predio(Tipo.TORRE_DE_CONTROLE, lado, lado, 1, r);
	}

	private static Predio predio(Tipo tipo, int w, int d, int andares, SplittableRandom r) {
		Frente f = Frente.values()[r.nextInt(4)];
		boolean troca = f == Frente.LESTE || f == Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(tipo, 100, 200, 100 + lx - 1, 200 + lz - 1, andares, 70, Estilo.values()[r.nextInt(4)], f, 0.2 + 0.8 * r.nextDouble(),
				r.nextLong());
	}

	@Test
	void oTerminalPartidoComOsComodosDele() {
		// o saguão e a restituição em todo terminal; a revista onde a escada está de pé; a espera em cima; as regras de sempre; o mesmo
		// resultado duas vezes; o check-in em 80% dos lugares da fileira, virado para a fachada; os assentos no saguão (40 a 80%) e na espera
		// (80% ou mais); o carrinho de bebê no máximo um por terminal, em 25 a 75% deles
		SplittableRandom r = new SplittableRandom(2026_10_18L);
		Map<Ambiente, Map<Mobilia, Integer>> porAmbiente = new EnumMap<>(Ambiente.class);
		Map<Ambiente, Integer> pedacos = new EnumMap<>(Ambiente.class);
		int terminais = 40;
		int[] q = new int[10];
		for (int k = 0; k < terminais; k++) {
			Predio p = terminal(r);
			Volume v = Arquiteto.projetar(p, List.of());
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			assertEquals(mob, Interiores.mobiliado(p, v), "o mesmo resultado duas vezes");
			InterioresTest.conferir(p, v, mob.moveis(), porAmbiente);
			List<Comodo> comodos = Interiores.comodos(p, v);
			int rumo = InterioresDoAeroporto.rumoDaFrente(p);
			boolean saguao = false;
			boolean restituicao = false;
			int carrinhos = 0;
			for (int c = 0; c < comodos.size(); c++) {
				Comodo cm = comodos.get(c);
				Ambiente a = mob.ambientes().get(c);
				pedacos.merge(a, 1, Integer::sum);
				saguao |= a == Ambiente.SAGUAO;
				restituicao |= a == Ambiente.RESTITUICAO;
				List<Interiores.Movel> dele = InterioresTest.doComodo(p, cm, mob.moveis());
				boolean assentos = dele.stream().anyMatch(m -> m.mobilia() == Mobilia.ASSENTO_DE_EMBARQUE);
				carrinhos += (int) dele.stream().filter(m -> m.mobilia() == Mobilia.CARRINHO_DE_BEBE).count();
				if (a == Ambiente.SAGUAO && cm.tamanho() >= 12) {
					q[0]++;
					q[1] += assentos ? 1 : 0;
					q[2] += cm.lugares.size();
					for (Interiores.Movel m : dele) {
						if (m.mobilia() == Mobilia.BALCAO_DE_CHECK_IN) {
							q[3]++;
							assertEquals(rumo, m.rumo(), "o check-in de costas para o passageiro: " + m);
							q[6] += m.variante() == 1 || m.variante() == 5 ? 1 : 0;
						}
					}
				}
				if (a == Ambiente.ESPERA && cm.tamanho() >= 12) {
					q[4]++;
					q[5] += assentos ? 1 : 0;
				}
			}
			assertTrue(saguao && restituicao, "o terminal sem o saguão ou a restituição: " + p);
			assertTrue(carrinhos <= 1, "dois carrinhos de bebê no terminal");
			q[7] += carrinhos;
		}
		System.out.println("[InterioresDoAeroportoTest] os pedaços: " + pedacos + "; os móveis: " + porAmbiente);
		System.out.printf(java.util.Locale.ROOT, "[InterioresDoAeroportoTest] %d saguões: o check-in em %d de %d lugares (%d sem o monitor), os assentos em %d; "
				+ "%d esperas, os assentos em %d; %d carrinhos de bebê em %d terminais%n", q[0], q[3], q[2], q[6], q[1], q[4], q[5], q[7], terminais);
		assertTrue(q[3] >= 0.8 * q[2] && q[2] > 0, "o check-in fora dos lugares da fileira: " + q[3] + " de " + q[2]);
		assertTrue(q[1] >= 0.4 * q[0] && q[1] <= 0.8 * q[0], "os assentos fora de 40 a 80% dos saguões: " + q[1] + " de " + q[0]);
		assertTrue(q[5] >= 0.8 * q[4] && q[4] > 0, "a espera sem os assentos: " + q[5] + " de " + q[4]);
		assertTrue(q[7] >= 0.25 * terminais && q[7] <= 0.75 * terminais, "o carrinho de bebê fora de 25 a 75% dos terminais: " + q[7]);
		InterioresTest.exige(porAmbiente, Ambiente.SAGUAO, Mobilia.BALCAO_DE_CHECK_IN, Mobilia.ASSENTO_DE_EMBARQUE, Mobilia.LIXEIRA_DE_POSTE);
		InterioresTest.exige(porAmbiente, Ambiente.ESPERA, Mobilia.ASSENTO_DE_EMBARQUE, Mobilia.TV_NO_SUPORTE);
		InterioresTest.exige(porAmbiente, Ambiente.RESTITUICAO, Mobilia.ASSENTO_DE_EMBARQUE);
		InterioresTest.exige(porAmbiente, Ambiente.REVISTA, Mobilia.ORGANIZADOR_DE_FILA, Mobilia.BALCAO);
	}

	@Test
	void oHangarNaParedeEATorreDeControle() {
		// o hangar: os móveis encostados (a parede ou o canto: o meio fica para os aviões) e o escritório da oficina de canto; a torre: a sala
		// de controle (os painéis de controle); as regras de sempre
		SplittableRandom r = new SplittableRandom(2026_10_20L);
		Map<Ambiente, Map<Mobilia, Integer>> porAmbiente = new EnumMap<>(Ambiente.class);
		int comMoveis = 0;
		int soltos = 0;
		int todos = 0;
		for (int k = 0; k < 60; k++) {
			Predio p = hangar(r);
			Volume v = Arquiteto.projetar(p, List.of());
			Interiores.Mobiliado mob = Interiores.mobiliado(p, v);
			InterioresTest.conferir(p, v, mob.moveis(), porAmbiente);
			List<Comodo> comodos = Interiores.comodos(p, v);
			comMoveis += mob.moveis().isEmpty() ? 0 : 1;
			for (int c = 0; c < comodos.size(); c++) {
				if (mob.ambientes().get(c) != Ambiente.HANGAR) {
					continue;
				}
				Comodo cm = comodos.get(c);
				for (Interiores.Movel m : InterioresTest.doComodo(p, cm, mob.moveis())) {
					int i = (m.z() - p.z0()) * cm.largura + (m.x() - p.x0());
					todos++;
					// a 4A (10/11/2026): o macaco de avião fica perto do lugar do avião de propósito (o aberto e o erguido a 2 ou 3 da parede, o
					// debaixo da asa no meio do hangar grande: o Frente4ATest); a regra do meio livre é a dos móveis da oficina
					soltos += cm.paredes[i] == 0 && !m.mobilia().passavel() && m.mobilia() != Mobilia.MACACO_DE_AVIAO ? 1 : 0;
				}
			}
		}
		for (int k = 0; k < 30; k++) {
			Predio p = torre(r);
			Volume v = Arquiteto.projetar(p, List.of());
			InterioresTest.conferir(p, v, Interiores.de(p, v), porAmbiente);
		}
		System.out.printf(java.util.Locale.ROOT, "[InterioresDoAeroportoTest] %d de 60 hangares com móveis; %d de %d móveis do hangar longe da parede; %s%n",
				comMoveis, soltos, todos, porAmbiente);
		assertTrue(comMoveis >= 45, "poucos hangares com móveis: " + comMoveis);
		assertTrue(soltos <= 0.05 * todos, "o hangar com móveis no meio: " + soltos + " de " + todos);
		InterioresTest.exige(porAmbiente, Ambiente.HANGAR, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.ARMARIO_DE_ACO, Mobilia.TAMBOR);
		InterioresTest.exige(porAmbiente, Ambiente.ESCRITORIO_DA_INDUSTRIA, Mobilia.PAINEL_DE_CONTROLE);
	}

	/**
	 * A DIGITAL das receitas do aeroporto (a 1D, 18/10/2026: o terminal, o hangar e a torre com as linhas novas do POR_NOME; a prova de que nada
	 * mais mudou é a DIGITAL_DAS_RECEITAS do InterioresTest, igual: nenhum dos três está na amostra dela). Daqui em diante, o que mudar o
	 * aeroporto por dentro muda esta, de propósito. A revisão da 1D (18/10/2026): a beira dos anéis livre muda só a restituição (de
	 * 0x24BB86D562416584 em 5.092 móveis para 0x1899542EC5E40996 em 5.058; a prova: aBeiraDosAneisSoMudaARestituicao). A INTEGRAÇÃO DA ONDA 1
	 * (18/10/2026): com o terminal da 1R (a BASE da fileira do check-in vira ar, a CHAPA do anel vira a esteira, o poste da ilha com o número)
	 * e o contrato ligado (o balcão no lugar da BASE, pela fileiraDoCheckIn), 0x109D2EE627656C63 em 4.851 móveis. As duas provas: na regra de
	 * antes da 1R, a digital é a da 1D, exata (aRegraDeAntesDaCidadeDaADigitalDaDecoracao); e o terminal da 1R muda só as células do saguão e
	 * do miolo do anel, e o hangar e a torre saem iguais (aParte3DaCidadeSoMudaOSaguaoEOMioloDoAnel).
	 */
	static final long DIGITAL_DO_AEROPORTO = 0x109D2EE627656C63L;
	/**
	 * A digital COM A 2A (a decoração parte 3, a onda 2, 31/10/2026; ◆ a lista §1.2): o saguão a céu aberto (o terminal que perdeu o teto do
	 * saguão ganha os pedaços dele no fim dos cômodos, com o check-in) muda as receitas só nesses terminais. A prova: na regra de antes da 2A,
	 * a de antes, exata (aDigitalDoAeroporto); o limite, no Frente2ATest.oSaguaoACeuAberto (as receitas dos cômodos de antes iguais).
	 */
	static final long DIGITAL_DO_AEROPORTO_COM_A_2A = 0xCE9EBFB02D7592CDL;
	/** A digital da 1D (a revisão dela, 18/10/2026), que a regra de antes da 1R refaz. */
	static final long DIGITAL_DO_AEROPORTO_DA_1D = 0x1899542EC5E40996L;

	/** A digital das receitas do aeroporto na amostra de sempre: {a digital, os móveis}. */
	static long[] digitalDoAeroporto(Map<Tipo, Integer> porTipo) {
		SplittableRandom r = new SplittableRandom(2026_10_21L);
		long h = 0x1D_AE20_0000L;
		int n = 0;
		for (int k = 0; k < 36; k++) {
			Predio p = k % 3 == 0 ? terminal(r) : k % 3 == 1 ? hangar(r) : torre(r);
			for (Interiores.Movel m : Interiores.deAntes(p, Arquiteto.projetar(p, List.of()))) {
				h = mistura(h, m);
				n++;
				porTipo.merge(p.tipo(), 1, Integer::sum);
			}
		}
		return new long[] {h, n};
	}

	private static long mistura(long h, Interiores.Movel m) {
		h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.x());
		h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.y());
		h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.z());
		h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.mobilia().name().hashCode());
		return com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.rumo() * 7 + m.estado().ordinal() * 2 + (m.pes() ? 1 : 0));
	}

	@Test
	void aDigitalDoAeroporto() {
		Map<Tipo, Integer> porTipo = new HashMap<>();
		long[] d = RegraDa2A.naRegraDeAntes(() -> digitalDoAeroporto(porTipo));
		System.out.println("[InterioresDoAeroportoTest] a digital do aeroporto (na regra de antes da 2A): 0x" + Long.toHexString(d[0]).toUpperCase() + " em " + d[1] + " móveis " + porTipo);
		assertEquals(DIGITAL_DO_AEROPORTO, d[0], "as receitas do aeroporto mudaram");
		long[] com2A = digitalDoAeroporto(new HashMap<>());
		System.out.println("[InterioresDoAeroportoTest] com a 2A (o saguão a céu aberto): 0x" + Long.toHexString(com2A[0]).toUpperCase() + " em " + com2A[1] + " móveis");
		assertEquals(DIGITAL_DO_AEROPORTO_COM_A_2A, com2A[0], "as receitas do aeroporto com a 2A mudaram");
	}

	/**
	 * A PROVA DA INTEGRAÇÃO DA ONDA 1 (18/10/2026), do lado da 1D: na regra de antes da 1R (o terminal sem a parte 3 da cidade: a BASE de pé, a
	 * CHAPA no anel; RegraDaParte3), o contrato não acha a fileira no cômodo (a BASE é sólida) e a decoração refaz, exata, a digital do ramo da
	 * 1D: o contrato ligado não muda nada além do que o terminal da 1R muda.
	 */
	@Test
	void aRegraDeAntesDaCidadeDaADigitalDaDecoracao() {
		Map<Tipo, Integer> porTipo = new HashMap<>();
		long[] d = com.devilsden.ruinas.cidade.RegraDaParte3.naRegraDeAntes(() -> RegraDa2A.naRegraDeAntes(() -> digitalDoAeroporto(porTipo)));
		System.out.println("[InterioresDoAeroportoTest] na regra de antes da 1R: 0x" + Long.toHexString(d[0]).toUpperCase() + " em " + d[1] + " móveis " + porTipo);
		assertEquals(DIGITAL_DO_AEROPORTO_DA_1D, d[0], "na regra de antes da 1R, a decoração do aeroporto não é a do ramo da 1D");
	}

	/**
	 * A digital do aeroporto FORA dos cômodos de alguns ambientes e da beira dos anéis (a até 1 da caixa de cada um, em qualquer pedaço do
	 * térreo), na amostra da digitalDoAeroporto: {a digital, os móveis contados, os de fora, os na beira}.
	 */
	static long[] foraDe(java.util.Set<Ambiente> tirar) {
		SplittableRandom r = new SplittableRandom(2026_10_21L);
		long h = 0x1D_AE20_0000L;
		int n = 0;
		int fora = 0;
		int naBeira = 0;
		for (int k = 0; k < 36; k++) {
			Predio p = k % 3 == 0 ? terminal(r) : k % 3 == 1 ? hangar(r) : torre(r);
			Volume v = Arquiteto.projetar(p, List.of());
			List<Comodo> comodos = Interiores.comodos(p, v);
			Ambiente[] ambientes = Interiores.ambientes(p, comodos);
			for (Interiores.Movel m : Interiores.deAntes(p, v)) {
				int x = m.x() - p.x0();
				int z = m.z() - p.z0();
				boolean tirado = false;
				boolean naBeiraDoAnel = false;
				for (int c = 0; c < comodos.size(); c++) {
					Comodo cm = comodos.get(c);
					if (m.y() - p.piso() != cm.y || !cm.contem(x, z)) {
						continue;
					}
					tirado |= tirar.contains(ambientes[c]);
					for (int[] an : cm.aneis) {
						naBeiraDoAnel |= x >= an[0] - 1 && x <= an[2] + 1 && z >= an[1] - 1 && z <= an[3] + 1;
					}
				}
				naBeira += naBeiraDoAnel ? 1 : 0;
				if (tirado || naBeiraDoAnel) {
					fora++;
					continue;
				}
				h = mistura(h, m);
				n++;
			}
		}
		return new long[] {h, n, fora, naBeira};
	}

	/**
	 * A PROVA DO LIMITE da revisão da 1D (18/10/2026: a beira dos anéis livre, InterioresDoAeroporto.beiraLivre): a digital das receitas do
	 * aeroporto FORA da restituição e da beira dos anéis, na amostra da aDigitalDoAeroporto, é a de antes da revisão (medida sem a beira livre:
	 * exata). Só a restituição e a beira mudaram; nada fica na beira. Desde a integração da onda 1 (18/10/2026), medida na regra de antes da 1R
	 * (o terminal que a 1D tinha); o "nada na beira" vale também com o terminal da 1R.
	 */
	static final long DIGITAL_DO_AEROPORTO_FORA_DA_RESTITUICAO = 0xCDA4956B30300483L;

	@Test
	void aBeiraDosAneisSoMudaARestituicao() {
		java.util.Set<Ambiente> tirar = java.util.EnumSet.of(Ambiente.RESTITUICAO);
		long[] antes = com.devilsden.ruinas.cidade.RegraDaParte3.naRegraDeAntes(() -> foraDe(tirar));
		long[] hoje = foraDe(tirar);
		System.out.println("[InterioresDoAeroportoTest] fora da restituição e da beira (na regra de antes da 1R): 0x" + Long.toHexString(antes[0]).toUpperCase()
				+ " em " + antes[1] + " móveis; " + antes[2] + " na restituição ou na beira, " + antes[3] + " na beira do anel; com o terminal da 1R, "
				+ hoje[3] + " na beira do anel");
		assertEquals(0, antes[3], "um móvel na beira do anel");
		assertEquals(0, hoje[3], "um móvel na beira do anel (o terminal da 1R)");
		assertEquals(DIGITAL_DO_AEROPORTO_FORA_DA_RESTITUICAO, antes[0], "a revisão mudou o aeroporto fora da restituição e da beira");
	}

	/**
	 * A PROVA DO LIMITE da integração da onda 1 (18/10/2026), do lado da 1R: o terminal da parte 3 da cidade muda só as células do SAGUÃO (a
	 * fileira do check-in sem a BASE: o balcão no lugar dela) e do MIOLO do anel da restituição (o poste da ilha com o número parte o miolo em
	 * dois cômodos sem móvel). Medido na amostra da aDigitalDoAeroporto, nas duas regras: os outros cômodos de todo o aeroporto têm as mesmas
	 * células e o mesmo ambiente, na mesma ordem; o hangar e a torre saem iguais, móvel a móvel. O que muda nos cômodos de depois do miolo (a
	 * espera de cima) é só o sorteio deles (o índice de cada cômodo entra no sorteio, e o miolo partido o empurra): as mesmas receitas. Na
	 * medida: 539 cômodos iguais em 12 terminais, 36 prédios; o hangar e a torre, 0xC3F6C245395D4071 em 844 móveis.
	 */
	static final long DIGITAL_DO_HANGAR_E_DA_TORRE = 0xC3F6C245395D4071L;

	@Test
	void aParte3DaCidadeSoMudaOSaguaoEOMioloDoAnel() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		java.util.function.Supplier<java.util.List<Object>> conta = () -> {
			java.util.List<String> outros = new java.util.ArrayList<>();
			long h = 0x1D_AE20_0000L;
			int n = 0;
			int terminais = 0;
			SplittableRandom r = new SplittableRandom(2026_10_21L);
			for (int k = 0; k < 36; k++) {
				Predio p = k % 3 == 0 ? terminal(r) : k % 3 == 1 ? hangar(r) : torre(r);
				Volume v = Arquiteto.projetar(p, List.of());
				List<Comodo> comodos = Interiores.comodos(p, v);
				Ambiente[] ambientes = Interiores.ambientes(p, comodos);
				List<int[]> aneis = InterioresDoAeroporto.aneisDoContrato(p);
				for (int c = 0; c < comodos.size(); c++) {
					Comodo cm = comodos.get(c);
					boolean doMiolo = false;
					for (int i : cm.celulas) {
						for (int[] an : aneis) {
							doMiolo |= ambientes[c] == Ambiente.NENHUM && cm.y == 1 && i % cm.largura > an[0] && i % cm.largura < an[2]
									&& i / cm.largura > an[1] && i / cm.largura < an[3];
						}
					}
					if (ambientes[c] != Ambiente.SAGUAO && !doMiolo) {
						outros.add(k + " " + cm.y + " " + ambientes[c] + " " + java.util.Arrays.hashCode(cm.celulas) + " " + cm.celulas.length);
					}
				}
				terminais += p.tipo() == Tipo.TERMINAL ? 1 : 0;
				if (p.tipo() != Tipo.TERMINAL) {
					for (Interiores.Movel m : Interiores.deAntes(p, v)) {
						h = mistura(h, m);
						n++;
					}
				}
			}
			return List.of(outros, h, n, terminais);
		};
		java.util.List<Object> antes = com.devilsden.ruinas.cidade.RegraDaParte3.naRegraDeAntes(conta);
		// a 2A (31/10/2026) acrescenta o saguão a céu aberto no fim dos cômodos: a prova da 1R é na regra de antes da 2A (a da 2A é o Frente2ATest)
		java.util.List<Object> hoje = RegraDa2A.naRegraDeAntes(conta);
		System.out.println("[InterioresDoAeroportoTest] fora do saguão e do miolo do anel: " + ((List<?>) hoje.get(0)).size() + " cômodos iguais em "
				+ hoje.get(3) + " terminais e nos hangares e torres; o hangar e a torre: 0x" + Long.toHexString((Long) hoje.get(1)).toUpperCase()
				+ " em " + hoje.get(2) + " móveis");
		assertEquals(antes.get(0), hoje.get(0), "o terminal da 1R mudou um cômodo fora do saguão e do miolo do anel");
		assertEquals(antes.get(1), hoje.get(1), "o terminal da 1R mudou o hangar ou a torre");
		assertEquals(DIGITAL_DO_HANGAR_E_DA_TORRE, (long) (Long) hoje.get(1), "o hangar e a torre por dentro mudaram");
	}
}
