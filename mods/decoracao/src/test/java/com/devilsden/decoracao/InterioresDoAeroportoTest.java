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
					soltos += cm.paredes[i] == 0 && !m.mobilia().passavel() ? 1 : 0;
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
	 * 0x24BB86D562416584 em 5.092 móveis para 0x51A420D7FD5F2A0A em 5.050; a prova: aBeiraDosAneisSoMudaARestituicao).
	 */
	static final long DIGITAL_DO_AEROPORTO = 0x51A420D7FD5F2A0AL;

	@Test
	void aDigitalDoAeroporto() {
		SplittableRandom r = new SplittableRandom(2026_10_21L);
		long h = 0x1D_AE20_0000L;
		int n = 0;
		Map<Tipo, Integer> porTipo = new HashMap<>();
		for (int k = 0; k < 36; k++) {
			Predio p = k % 3 == 0 ? terminal(r) : k % 3 == 1 ? hangar(r) : torre(r);
			for (Interiores.Movel m : Interiores.deAntes(p, Arquiteto.projetar(p, List.of()))) {
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.x());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.y());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.z());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.mobilia().name().hashCode());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.rumo() * 7 + m.estado().ordinal() * 2 + (m.pes() ? 1 : 0));
				n++;
				porTipo.merge(p.tipo(), 1, Integer::sum);
			}
		}
		System.out.println("[InterioresDoAeroportoTest] a digital do aeroporto: 0x" + Long.toHexString(h).toUpperCase() + " em " + n + " móveis " + porTipo);
		assertEquals(DIGITAL_DO_AEROPORTO, h, "as receitas do aeroporto mudaram");
	}

	/**
	 * A PROVA DO LIMITE da revisão da 1D (18/10/2026: a beira dos anéis livre, InterioresDoAeroporto.beiraLivre): a digital das receitas do
	 * aeroporto FORA da restituição e da beira dos anéis (a até 1 da caixa de cada um, em qualquer pedaço do térreo), na amostra da
	 * aDigitalDoAeroporto, é a de antes da revisão (medida sem a beira livre: exata). Só a restituição e a beira mudaram; nada fica na beira.
	 */
	static final long DIGITAL_DO_AEROPORTO_FORA_DA_RESTITUICAO = 0xCDA4956B30300483L;

	@Test
	void aBeiraDosAneisSoMudaARestituicao() {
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
				boolean daRestituicao = false;
				boolean naBeiraDoAnel = false;
				for (int c = 0; c < comodos.size(); c++) {
					Comodo cm = comodos.get(c);
					if (m.y() - p.piso() != cm.y || !cm.contem(x, z)) {
						continue;
					}
					daRestituicao |= ambientes[c] == Ambiente.RESTITUICAO;
					for (int[] an : cm.aneis) {
						naBeiraDoAnel |= x >= an[0] - 1 && x <= an[2] + 1 && z >= an[1] - 1 && z <= an[3] + 1;
					}
				}
				naBeira += naBeiraDoAnel ? 1 : 0;
				if (daRestituicao || naBeiraDoAnel) {
					fora++;
					continue;
				}
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.x());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.y());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.z());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.mobilia().name().hashCode());
				h = com.devilsden.ruinas.povoado.Povoados.mistura(h * 31 + m.rumo() * 7 + m.estado().ordinal() * 2 + (m.pes() ? 1 : 0));
				n++;
			}
		}
		System.out.println("[InterioresDoAeroportoTest] fora da restituição e da beira: 0x" + Long.toHexString(h).toUpperCase() + " em " + n
				+ " móveis; " + fora + " na restituição ou na beira, " + naBeira + " na beira do anel");
		assertEquals(0, naBeira, "um móvel na beira do anel");
		assertEquals(DIGITAL_DO_AEROPORTO_FORA_DA_RESTITUICAO, h, "a revisão mudou o aeroporto fora da restituição e da beira");
	}
}
