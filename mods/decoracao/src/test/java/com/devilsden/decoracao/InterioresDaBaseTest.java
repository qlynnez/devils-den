package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.Bases.Porte;
import com.devilsden.ruinas.militar.DesenhosDaBase;

/**
 * OS INTERIORES DAS BASES (a decoração parte 3, a frente 1F, 18/10/2026), nos desenhos das Ruínas sem o jogo (DesenhosDaBase.desenhar, os 3
 * portes, 40 de cada): todo móvel do chão no vazio da obra com o sólido embaixo (nada voando, nada dentro), um por célula, nenhum de dois
 * blocos; o de parede com a parede de verdade atrás, no bloco de cima; o mesmo resultado duas vezes; cada ambiente com o que o define (o
 * beliche no alojamento, o armário de armas no paiol, a bancada na garagem, o painel na cabine da torre); o ARMÁRIO DE ARMAS ABERTO em 30 a 50%
 * dos paióis; os itens novos da família (a latinha, as revistas, o jornal enrolado) só nos ambientes deles e de 20 a 60% dos cômodos de cada
 * um; o prédio bombardeado com o tombado e o gasto no máximo; a colocada girada leva cada móvel para a célula certa do mundo.
 */
class InterioresDaBaseTest {
	static final int AMOSTRA = 40;

	static DesenhosDaBase.Desenho desenho(Porte p, int k) {
		double estado = 0.3 + 0.6 * ((k * 37) % 11) / 10.0;
		int uMeio = p.largura / 2 + (k % 3) - 1;
		return DesenhosDaBase.desenhar(p, p.largura, p.comprimento, uMeio, 9100L * (p.ordinal() + 1) + k, estado);
	}

	static double estado(int k) {
		return 0.3 + 0.6 * ((k * 37) % 11) / 10.0;
	}

	/** Uma base mobiliada da amostra (a semente do teste). */
	static InterioresDaBase.Mobiliada base(Porte p, int k) {
		return InterioresDaBase.local(desenho(p, k), 0xBA5EL * 31 + p.ordinal() * 1000 + k, estado(k));
	}

	@Test
	void nadaVoandoNemDentroEUmPorCelula() {
		int moveis = 0;
		int deParede = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < AMOSTRA; k++) {
				DesenhosDaBase.Desenho d = desenho(p, k);
				InterioresDaBase.Mobiliada m = base(p, k);
				assertEquals(m, base(p, k), "o mesmo resultado duas vezes");
				assertEquals(m.moveis().size(), m.ambientes().size());
				Obra.Pronta o = d.obra();
				Set<Long> chao = new HashSet<>();
				for (Interiores.Movel x : m.moveis()) {
					assertTrue(!x.mobilia().duplo(), "duplo na obra girada: " + x);
					if (x.mobilia().naParede()) {
						// o de parede no bloco de cima do piso, com a parede atrás (no rumo oposto ao da frente) sólida
						assertTrue(!o.em(x.x(), x.y() + 1, x.z()).solido(), p + " " + k + ": o de parede dentro de algo " + x);
						int bx = x.x() - Comodos.DX[x.rumo()];
						int bz = x.z() - Comodos.DZ[x.rumo()];
						assertTrue(o.em(bx, x.y() + 1, bz).solido(), p + " " + k + ": o de parede sem a parede atrás " + x);
						deParede++;
						continue;
					}
					assertTrue(chao.add(InterioresDaBase.chave(x.x(), x.y(), x.z())), p + " " + k + ": dois móveis na mesma célula " + x);
					assertTrue(!o.em(x.x(), x.y(), x.z()).solido(), p + " " + k + ": dentro de um bloco da obra " + x);
					assertTrue(o.em(x.x(), x.y() - 1, x.z()).solido(), p + " " + k + ": voando " + x);
					assertTrue(x.variante() < x.mobilia().variantes(), "a variante fora do móvel: " + x);
					moveis++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[InterioresDaBaseTest] %d móveis do chão e %d de parede em %d bases%n", moveis, deParede, 3 * AMOSTRA);
		assertTrue(moveis > 3 * AMOSTRA * 20, "móveis de menos: " + moveis);
		assertTrue(deParede > 0, "nenhum de parede");
	}

	@Test
	void cadaAmbienteComOQueODefineEOsNovosNasFaixas() {
		Map<Ambiente, Integer> comodos = new EnumMap<>(Ambiente.class);
		Map<String, Integer> com = new TreeMap<>();
		int paiois = 0;
		int paioisAbertos = 0;
		int armarios = 0;
		int abertos = 0;
		int bases = 0;
		int basesComAlojamento = 0;
		int bombardeados = 0;
		int inteirosNoBombardeado = 0;
		int noBombardeado = 0;
		for (Porte p : Porte.values()) {
			for (int k = 0; k < AMOSTRA; k++) {
				InterioresDaBase.Mobiliada m = base(p, k);
				bases++;
				boolean alojamento = false;
				// os cômodos e os móveis de cada um (o ambiente e a ordem: os do cômodo vêm juntos, na ordem dos cômodos)
				int i = 0;
				for (InterioresDaBase.ComodoDaBase c : m.comodos()) {
					List<Interiores.Movel> dele = m.moveis().subList(i, i + c.moveis());
					i += c.moveis();
					if (c.tamanho() < 2) {
						continue;
					}
					comodos.merge(c.ambiente(), 1, Integer::sum);
					Set<Mobilia> tem = java.util.EnumSet.noneOf(Mobilia.class);
					int aqui = 0;
					for (Interiores.Movel x : dele) {
						tem.add(x.mobilia());
						if (x.mobilia() == Mobilia.ARMARIO_DE_ARMAS) {
							armarios++;
							aqui += m.aberto(x) ? 1 : 0;
						}
						if (c.bombardeado() && !x.mobilia().naParede()) {
							noBombardeado++;
							inteirosNoBombardeado += x.estado() == Mobilia.Estado.INTEIRO ? 1 : 0;
						}
					}
					abertos += aqui;
					for (Mobilia x : tem) {
						com.merge(x + "@" + c.ambiente(), 1, Integer::sum);
						// a complementaridade: o novo da família só nos ambientes dele
						Set<Ambiente> onde = InterioresDaBase.ONDE.get(x);
						// a 4A (06/11/2026): os de hoje que ela põe nos ambientes dela (a latinha, a garrafa e o jornal no refeitório...)
						Set<Ambiente> da4A = RegraDa4A.ativa() ? Base4A.ONDE.get(x) : null;
						assertTrue(onde == null || onde.contains(c.ambiente()) || da4A != null && da4A.contains(c.ambiente()),
								x + " fora dos ambientes dele: " + c.ambiente());
						// a 4D (13/11/2026): o bloco novo dela só nos ambientes dela (o carrinho do bandejão no refeitório)
						Set<Ambiente> da4D = Presos4DTest.NOVOS.contains(x) ? Interiores4D.onde().get(x) : null;
						assertTrue(!Presos4DTest.NOVOS.contains(x) || RegraDa4D.ativa() && da4D != null && da4D.contains(c.ambiente()),
								x + " (da 4D) fora dos ambientes dele: " + c.ambiente());
					}
					if (c.ambiente() == Ambiente.PAIOL && tem.contains(Mobilia.ARMARIO_DE_ARMAS)) {
						paiois++;
						paioisAbertos += aqui > 0 ? 1 : 0;
					}
					alojamento |= c.ambiente() == Ambiente.ALOJAMENTO && tem.contains(Mobilia.BELICHE);
					bombardeados += c.bombardeado() ? 1 : 0;
				}
				assertEquals(m.moveis().size(), i, "os móveis de cada cômodo somam todos");
				basesComAlojamento += alojamento ? 1 : 0;
			}
		}
		StringBuilder t = new StringBuilder();
		comodos.forEach((a, n) -> t.append(" ").append(a).append("=").append(n));
		System.out.println("[InterioresDaBaseTest] os cômodos:" + t);
		System.out.println("[InterioresDaBaseTest] os móveis por ambiente (cômodos com o móvel): " + com);
		double fracaoPaiol = paioisAbertos / (double) Math.max(1, paiois);
		System.out.printf(Locale.ROOT, "[InterioresDaBaseTest] o armário de armas aberto: %d de %d paióis com armário (%.0f%%); %d de %d armários; %d bases, %d com o"
				+ " alojamento de beliches; %d cômodos bombardeados, %d de %d móveis inteiros neles%n", paioisAbertos, paiois, 100 * fracaoPaiol, abertos,
				armarios, bases, basesComAlojamento, bombardeados, inteirosNoBombardeado, noBombardeado);
		// o que define cada ambiente
		exige(com, comodos, "BELICHE@ALOJAMENTO", 0.9);
		exige(com, comodos, "ARMARIO_DE_ARMAS@PAIOL", 0.85);
		exige(com, comodos, "BANCADA_DE_FERRAMENTAS@GARAGEM_MILITAR", 0.85);
		exige(com, comodos, "MESA_DE_REFEITORIO@REFEITORIO", 0.8);
		exige(com, comodos, "MESA_DE_ESCRITORIO@SALA_DE_RADIO", 0.6);
		exige(com, comodos, "CADEIRA_GIRATORIA@GUARITA_MILITAR", 0.3);
		assertTrue(comodos.getOrDefault(Ambiente.HANGAR_DO_CACA, 0) > 0 && comodos.getOrDefault(Ambiente.TORRE_DA_BASE, 0) > 0, "sem hangar do caça ou torre");
		assertTrue(basesComAlojamento >= bases * 0.95, "base sem o alojamento de beliches: " + basesComAlojamento + " de " + bases);
		// a resposta 2 do dono: o armário de armas aberto em 30 a 50% dos paióis
		assertTrue(fracaoPaiol >= 0.30 && fracaoPaiol <= 0.50, "o armário aberto fora de 30 a 50% dos paióis: " + fracaoPaiol);
		// os novos da família de 20 a 60% dos cômodos de cada ambiente deles (com 30 cômodos ou mais na amostra)
		StringBuilder fora = new StringBuilder();
		for (Map.Entry<Mobilia, Set<Ambiente>> e : InterioresDaBase.ONDE.entrySet()) {
			for (Ambiente a : e.getValue()) {
				int n = comodos.getOrDefault(a, 0);
				double f = com.getOrDefault(e.getKey() + "@" + a, 0) / (double) Math.max(1, n);
				System.out.printf(Locale.ROOT, "[InterioresDaBaseTest] %s@%s = %.0f%% (%d cômodos)%n", e.getKey(), a, 100 * f, n);
				if (n >= 30 && (f < 0.20 || f > 0.60)) {
					fora.append(" ").append(e.getKey()).append("@").append(a).append("=").append(Math.round(100 * f)).append("%");
				}
			}
		}
		assertTrue(fora.isEmpty(), "fora da faixa de 20 a 60%:" + fora);
		// o bombardeado: o tombado e o gasto no máximo (o inteiro só de raro)
		assertTrue(bombardeados > 0 && inteirosNoBombardeado <= 0.1 * noBombardeado, "o bombardeado com inteiros demais: " + inteirosNoBombardeado);
	}

	private static void exige(Map<String, Integer> com, Map<Ambiente, Integer> comodos, String chave, double fracao) {
		Ambiente a = Ambiente.valueOf(chave.substring(chave.indexOf('@') + 1));
		int n = comodos.getOrDefault(a, 0);
		assertTrue(n > 0, "nenhum cômodo " + a);
		double f = com.getOrDefault(chave, 0) / (double) n;
		assertTrue(f >= fracao, chave + " em só " + Math.round(100 * f) + "% dos cômodos (o mínimo, " + Math.round(100 * fracao) + "%)");
	}

	/**
	 * Os MIÚDOS das bases variam (a revisão da 1F, 18/10/2026; nada com cara de padrão): a latinha, as revistas, o jornal enrolado, a PET e o
	 * jornal no chão saem nas variantes desenhadas (nenhuma passa de 60% das dele), nunca a pilha da porta.
	 */
	@Test
	void osMiudosDasBasesVariam() {
		Map<Mobilia, int[]> conta = new EnumMap<>(Mobilia.class);
		for (Porte p : Porte.values()) {
			for (int k = 0; k < AMOSTRA; k++) {
				for (Interiores.Movel x : base(p, k).moveis()) {
					if (x.mobilia().variantes() > 1 && x.mobilia().miudo()) {
						conta.computeIfAbsent(x.mobilia(), m -> new int[m.variantes()])[x.variante()]++;
					}
				}
			}
		}
		StringBuilder t = new StringBuilder();
		conta.forEach((m, c) -> t.append(' ').append(m).append(java.util.Arrays.toString(c)));
		System.out.println("[InterioresDaBaseTest] as variantes dos miúdos:" + t);
		for (Mobilia m : new Mobilia[] {Mobilia.LATINHA, Mobilia.REVISTAS, Mobilia.JORNAL_ENROLADO}) {
			int[] c = conta.get(m);
			assertTrue(c != null, "nenhum " + m + " nas bases");
			int total = java.util.Arrays.stream(c).sum();
			int distintas = 0;
			for (int q : c) {
				distintas += q > 0 ? 1 : 0;
				assertTrue(q <= 0.6 * total, m + " com uma variante só: " + java.util.Arrays.toString(c));
			}
			assertTrue(distintas >= 3, m + " com menos de 3 variantes: " + java.util.Arrays.toString(c));
		}
		int[] rolos = conta.get(Mobilia.JORNAL_ENROLADO);
		assertEquals(0, rolos[LixoNasRuas.VARIANTE_DA_PORTA], "a pilha da porta dentro da base");
	}

	@Test
	void aColocadaGiradaLevaOMovelParaACelulaCerta() {
		DesenhosDaBase.Desenho d = desenho(Porte.BATALHAO, 3);
		Obra.Pronta o = d.obra();
		for (Frente f : Frente.values()) {
			Colocada c = new Colocada(o, 1000, -500, 64, f);
			InterioresDaBase.Mobiliada m = InterioresDaBase.noMundo(c, d, 77, 0.8);
			assertTrue(!m.moveis().isEmpty());
			for (Interiores.Movel x : m.moveis()) {
				int[] uv = c.local(x.x(), x.z());
				assertTrue(!o.em(uv[0], x.y() - 64, uv[1]).solido(), f + ": fora do lugar " + x);
				if (!x.mobilia().naParede()) {
					assertTrue(o.em(uv[0], x.y() - 65, uv[1]).solido(), f + ": voando " + x);
				}
			}
		}
	}
}
