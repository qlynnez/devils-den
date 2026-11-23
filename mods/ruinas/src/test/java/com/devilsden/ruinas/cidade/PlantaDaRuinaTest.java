package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.QuedasDoMundo;
import com.devilsden.ruinas.estrada.RelevoDeMentira;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A ruína solta: de 1 a 3 prédios bem destruídos, sem se encostar, perto do centro dela; ou, às vezes, um estabelecimento solto. Desde
 * a B2 dos ajustes da Alpha (22/11/2026, a ruína pendurada no morro): nenhum prédio de ruína com o corte ou o aterro acima de
 * PlantaDaRuina.DECLIVE, coluna a coluna (o lote e a folga de 1), no relevo das células do gerador; e, onde nenhum canto das células do
 * lote com a folga fica a mais de DECLIVE do piso de antes, a planta de antes.
 */
class PlantaDaRuinaTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {1, 1, 1, 1};
	/** As ruínas do relevo: as de verdade (o Povoados.ruinaDaCelula) das células de -CELULAS a CELULAS - 1 em x e em z. */
	private static final int CELULAS = 30;

	/**
	 * As digitais da B2 (FNV-1a sobre os campos de cada prédio e de cada explosão, na ordem): as tiradas do main de antes da B2
	 * (9307c7ee), com o PlantaDaRuina.de de antes, e as da regra da B2.
	 */
	static final long ANTES_NO_PLANO = 0xEA04F341643E0DACL;
	static final long ANTES_NO_RELEVO = 0xD2E69A8152F916D8L;
	static final long ANTES_NO_SERRILHADO = 0x202C6189A2B9EA5FL;
	static final long ANTES_NO_MORRO = 0xA76CF5E68301BE58L;
	static final long COM_A_B2_NO_RELEVO = 0x4D71C41EF728F2DAL;
	static final long COM_A_B2_NO_SERRILHADO = 0x3C9C372BEFD7239BL;
	static final long COM_A_B2_NO_MORRO = 0xE3BE7D78920BF1B9L;

	@Test
	void umATresPrediosDestruidosSemSeEncostar() {
		Greide g = new Greide((x, z) -> 70);
		int total = 0;
		int soltos = 0;
		for (int i = 0; i < 200; i++) {
			Povoado ruina = ruinaDoPlano(i);
			PlantaDaRuina p = PlantaDaRuina.de(ruina, POVOADOS, g, List.of(), PESOS);
			List<Predio> predios = p.predios();
			assertTrue(predios.size() >= 1 && predios.size() <= 3, "prédios: " + predios.size());
			total += predios.size();
			if (predios.get(0).tipo().estabelecimento()) {
				soltos++;
				assertEquals(1, predios.size(), "o estabelecimento solto fica sozinho");
				assertTrue(predios.get(0).estado() >= 0.45, "estabelecimento solto destruído demais");
				assertTrue(p.explosoes().size() <= 1);
				continue;
			}
			assertTrue(p.explosoes().size() >= 1 && p.explosoes().size() <= 2);
			for (int a = 0; a < predios.size(); a++) {
				Predio pa = predios.get(a);
				assertTrue(pa.estado() <= 0.5, "ruína inteira demais: " + pa.estado());
				assertTrue(Math.hypot((pa.x0() + pa.x1()) / 2.0 - ruina.x(), (pa.z0() + pa.z1()) / 2.0 - ruina.z()) <= ruina.raio() + 1);
				for (int b = a + 1; b < predios.size(); b++) {
					Predio pb = predios.get(b);
					assertFalse(pa.encosta(pb.x0(), pb.z0(), pb.x1(), pb.z1(), 1), "encostados");
				}
			}
		}
		System.out.printf("[medida] 200 ruínas: %d prédios (%.1f por ruína), %d delas com um estabelecimento solto%n", total, total / 200.0,
				soltos);
		assertTrue(soltos >= 20 && soltos <= 55, "estabelecimentos soltos: " + soltos);
	}

	/**
	 * A B2 (22/11/2026): no chão plano nenhum canto fica a mais de DECLIVE do piso de antes (nada é recusado e o piso fica o de antes), e as
	 * 200 plantas (os prédios e as explosões) saem iguais às do main de antes, bit a bit; a regra de antes (o deAntes) também. O mesmo vale
	 * para todo chão em que nenhum canto das células do lote com a folga fica a mais de DECLIVE do piso de antes (o chão de ondas dos
	 * mundos das digitais do Carros e da decoração varia até ~2 nos cantos). Onde o piso de antes não cabe, o piso muda mesmo sem recusa.
	 */
	@Test
	void noChaoPlanoAsPlantasSaoAsDeAntes() {
		Greide g = new Greide((x, z) -> 70);
		long hoje = 0xcbf29ce484222325L;
		long antes = 0xcbf29ce484222325L;
		for (int i = 0; i < 200; i++) {
			hoje = digital(hoje, PlantaDaRuina.de(ruinaDoPlano(i), POVOADOS, g, List.of(), PESOS));
			antes = digital(antes, antes(ruinaDoPlano(i), g));
		}
		System.out.printf(Locale.ROOT, "[medida] a B2 no chão plano: as 200 ruínas 0x%016XL (o main de antes 0x%016XL), na regra de antes 0x%016XL%n",
				hoje, ANTES_NO_PLANO, antes);
		assertEquals(ANTES_NO_PLANO, hoje, "no chão plano, as plantas mudaram");
		assertEquals(ANTES_NO_PLANO, antes, "a regra de antes não é a do main");
	}

	/**
	 * A B2 (22/11/2026) no relevo de mentira nas células do gerador (o chão de cada coluna entre os cantos da célula dela, como o do jogo):
	 * - nenhum prédio de ruína (fora o estabelecimento solto, que a B2 não muda) com um canto que limita uma coluna do lote ou da folga de
	 *   1, nem uma coluna do lote ou da folga, a mais de DECLIVE do piso: o corte e o aterro de cada coluna ficam até 4 (o piorCanto
	 *   conta os cantos coluna a coluna, à parte da conta do assento);
	 * - a contagem: os prédios contra os de antes (o padrão do pedido: pelo menos 90%; no relevo do save do dono, o simula_b2 da frente
	 *   mediu 93,5%); as ruínas sem prédio, os pisos que saíram do chão do meio e os prédios que mudaram de lugar, nenhum zero (a lição
	 *   um-zero-na-medida-e-defeito);
	 * - o custo: as medidas do chão cru por ruína (no jogo, ~2 ms cada);
	 * - a regra de antes é a do main (a digital tirada antes do conserto), e a da B2 fica guardada.
	 * O relevo é suave para esta regra (a regra de antes passa de 4 em ~3% dos prédios): ele prova a contagem no chão quase plano.
	 */
	@Test
	void noRelevoNenhumPredioDeRuinaPassaDoDeclive() {
		medirNoRelevo("relevo", RelevoDeMentira::chao, 0, 0, 0.90, ANTES_NO_RELEVO, COM_A_B2_NO_RELEVO);
	}

	/**
	 * O mesmo no relevo serrilhado (os dentes das serras, um chão mais áspero que o relevo), nas células do gerador: a CALIBRAÇÃO da
	 * contagem. No relevo do save do dono (o simula_b2 da frente, com o sorteio do escopo), a regra de antes passa de 4 em 30,7% dos
	 * prédios e a B2 guarda 93,5% deles (2,8% das ruínas sem prédio); aqui, 13,9% e 91,3% (4,6%): a mesma ordem na contagem, a metade nos
	 * prédios acima de 4. A regra de antes tem de passar de 4 em pelo menos 10% (senão o chão ficou suave e a prova não prova), e a B2,
	 * guardar pelo menos 90%.
	 */
	@Test
	void noSerrilhadoNenhumPredioDeRuinaPassaDoDeclive() {
		medirNoRelevo("serrilhado", RelevoDeMentira::serrilhado, 0.10, 0, 0.90, ANTES_NO_SERRILHADO, COM_A_B2_NO_SERRILHADO);
	}

	/**
	 * O mesmo no MORRO (o espigão do print: o corte de 25 e o aterro de 15), a CALIBRAÇÃO dos prédios acima de 4 e a prova de esforço: a
	 * regra de antes tem de passar de 4 em pelo menos 20% dos prédios e de 15 em pelo menos 4% (no mundo do dono, 30,7% e 7,0%). Na
	 * contagem ele é mais duro que o mundo do dono (a serra de dentes altos não tem chão plano no disco da ruína: 74,8% dos prédios e
	 * 22,6% das ruínas sem prédio, contra 93,5% e 2,8% no relevo do save): o piso da contagem aqui é 70%.
	 */
	@Test
	void noMorroNenhumPredioDeRuinaPassaDoDeclive() {
		medirNoRelevo("morro", PlantaDaRuinaTest::morro, 0.20, 0.04, 0.70, ANTES_NO_MORRO, COM_A_B2_NO_MORRO);
	}

	/**
	 * O MORRO: o relevo serrilhado com os dentes 3 vezes mais altos (42 em vez dos 14 do RelevoDeMentira; o limiar e os dentes, os de
	 * lá), calibrado pelo relevo do save do dono nos prédios acima de 4. O escopo da B2 (22/11/2026) sorteou 6.000 ruínas no heightmap
	 * OCEAN_FLOOR de 37.212 chunks do mundo dele (a aproximação do chão cru): com a regra de antes, o corte ou o aterro das colunas do lote
	 * passa de 4 em 30,7% dos prédios, de 8 em 13,7%, de 15 em 7,0% e de 20 em 4,8%. Aqui, nas 1.593 ruínas do teste: 26,8%, 19,1%, 8,0%
	 * e 3,1% (o serrilhado de lá dá 13,9%, 1,2%, 0 e 0; o relevo, 2,8%, 0, 0 e 0; com os dentes de 28, 24,5%, 12,1%, 1,6% e 0,2%).
	 */
	static int morro(int x, int z) {
		return RelevoDeMentira.serrilhado(x, z, 42, 0.3, new double[][] {{48, 1.0}, {16, 0.8}});
	}

	private static void medirNoRelevo(String nome, Greide.Chao relevo, double acimaDe4, double acimaDe15, double contagem,
			long digitalDeAntes, long digitalDaB2) {
		Chao chao = new Chao(relevo);
		Greide g = new Greide(chao);
		List<Povoado> ruinas = ruinasDoRelevo();
		long dAntes = 0xcbf29ce484222325L;
		long dHoje = 0xcbf29ce484222325L;
		int soltos = 0;
		int prediosAntes = 0;
		int prediosHoje = 0;
		int vaziasAntes = 0;
		int vaziasHoje = 0;
		int acimaAntes = 0;
		int acima8Antes = 0;
		int acima15Antes = 0;
		int piorAntes = 0;
		int piorCanto = 0;
		int piorColuna = 0;
		int foraDoCanto = 0;
		int foraDaColuna = 0;
		int pisosMudados = 0;
		int mudaramDeLugar = 0;
		long medidasAntes = 0;
		long medidasHoje = 0;
		long piorMedidas = 0;
		for (Povoado r : ruinas) {
			chao.medidas = 0;
			PlantaDaRuina velha = antes(r, g);
			medidasAntes += chao.medidas;
			chao.medidas = 0;
			PlantaDaRuina nova = PlantaDaRuina.de(r, POVOADOS, g, List.of(), PESOS);
			medidasHoje += chao.medidas;
			piorMedidas = Math.max(piorMedidas, chao.medidas);
			dAntes = digital(dAntes, velha);
			dHoje = digital(dHoje, nova);
			if (!nova.predios().isEmpty() && nova.predios().get(0).tipo().estabelecimento()) {
				// o estabelecimento solto (18% dos lugares): a B2 não muda
				soltos++;
				assertEquals(velha.predios(), nova.predios(), "o estabelecimento solto mudou");
				continue;
			}
			prediosAntes += velha.predios().size();
			prediosHoje += nova.predios().size();
			vaziasAntes += velha.predios().isEmpty() ? 1 : 0;
			vaziasHoje += nova.predios().isEmpty() ? 1 : 0;
			for (Predio p : velha.predios()) {
				int pior = piorColuna(chao, p, 0);
				piorAntes = Math.max(piorAntes, pior);
				acimaAntes += pior > PlantaDaRuina.DECLIVE ? 1 : 0;
				acima8Antes += pior > 8 ? 1 : 0;
				acima15Antes += pior > 15 ? 1 : 0;
			}
			for (Predio p : nova.predios()) {
				int canto = piorCanto(chao, p);
				int coluna = piorColuna(chao, p, 1);
				piorCanto = Math.max(piorCanto, canto);
				piorColuna = Math.max(piorColuna, coluna);
				foraDoCanto += canto > PlantaDaRuina.DECLIVE ? 1 : 0;
				foraDaColuna += coluna > PlantaDaRuina.DECLIVE ? 1 : 0;
				pisosMudados += p.piso() != chao.coluna((p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2) ? 1 : 0;
				boolean igual = false;
				for (Predio q : velha.predios()) {
					igual |= q.x0() == p.x0() && q.z0() == p.z0() && q.x1() == p.x1() && q.z1() == p.z1();
				}
				mudaramDeLugar += igual ? 0 : 1;
			}
		}
		int lugares = ruinas.size() - soltos;
		System.out.printf(Locale.ROOT, "[medida] a B2 no %s nas células: %d ruínas (%d com o estabelecimento solto, fora da conta); a regra de antes: "
				+ "%d prédios, %d (%.1f%%) com o corte ou o aterro acima de %d, %d (%.1f%%) acima de 8 e %d (%.1f%%) acima de 15 (o pior %d), "
				+ "%d ruínas sem prédio; "
				+ "com a B2: %d prédios (%.1f%% dos de antes), o pior canto %d e a pior coluna %d, %d pisos fora do chão do meio, %d prédios "
				+ "em outro lugar, %d ruínas sem prédio (%.1f%%); as medidas do chão cru por ruína: %.1f (antes %.1f), a pior %d; as digitais: "
				+ "antes 0x%016XL (o main 0x%016XL), com a B2 0x%016XL%n",
				nome, ruinas.size(), soltos, prediosAntes, acimaAntes, 100.0 * acimaAntes / Math.max(1, prediosAntes), PlantaDaRuina.DECLIVE,
				acima8Antes, 100.0 * acima8Antes / Math.max(1, prediosAntes), acima15Antes, 100.0 * acima15Antes / Math.max(1, prediosAntes),
				piorAntes, vaziasAntes, prediosHoje,
				100.0 * prediosHoje / Math.max(1, prediosAntes), piorCanto, piorColuna, pisosMudados, mudaramDeLugar, vaziasHoje,
				100.0 * vaziasHoje / Math.max(1, lugares), (double) medidasHoje / ruinas.size(), (double) medidasAntes / ruinas.size(),
				piorMedidas, dAntes, digitalDeAntes, dHoje);
		assertTrue(ruinas.size() > 1000 && lugares > 800, "poucas ruínas: " + ruinas.size());
		assertEquals(0, foraDoCanto, "prédios com um canto das células a mais de " + PlantaDaRuina.DECLIVE + " do piso (o pior " + piorCanto + ")");
		assertEquals(0, foraDaColuna, "prédios com uma coluna a mais de " + PlantaDaRuina.DECLIVE + " do piso (a pior " + piorColuna + ")");
		// a calibração (o morro: a ordem do mundo do dono) e a contagem
		assertTrue(acimaAntes >= acimaDe4 * prediosAntes && acima15Antes >= acimaDe15 * prediosAntes,
				"a regra de antes quase não passa de 4 (ou de 15) aqui: o chão de teste ficou suave");
		assertTrue(prediosHoje >= contagem * prediosAntes, "a B2 tirou prédios demais: " + prediosHoje + " de " + prediosAntes);
		assertTrue(pisosMudados > 0 && mudaramDeLugar > 0 && vaziasHoje > vaziasAntes, "a regra não foi exercitada: " + pisosMudados
				+ " pisos mudados, " + mudaramDeLugar + " prédios em outro lugar, " + vaziasHoje + " ruínas sem prédio (antes " + vaziasAntes + ")");
		assertTrue((double) medidasHoje / ruinas.size() <= 120, "medidas do chão cru demais por ruína");
		assertEquals(digitalDeAntes, dAntes, "a regra de antes no " + nome + " não é a do main");
		assertEquals(digitalDaB2, dHoje, "as plantas da B2 no " + nome + " mudaram");
	}

	/**
	 * O pior canto: para cada coluna do lote e da folga de 1 (de x0 - 1 a x1 + 1), os cantos da célula de 4 que a limitam (a coluna num
	 * múltiplo de 4 é ela mesma um canto); a maior distância (blocos) de um deles ao piso. A conta é coluna a coluna, à parte da do assento
	 * (a revisão da junção 30: a conta de antes repetia a do assento e não via a fileira a mais).
	 */
	private static int piorCanto(Chao chao, Predio p) {
		int n = QuedasDoMundo.CELULA_DO_GERADOR;
		int pior = 0;
		for (int x = p.x0() - 1; x <= p.x1() + 1; x++) {
			for (int z = p.z0() - 1; z <= p.z1() + 1; z++) {
				int cx = Math.floorDiv(x, n) * n;
				int cz = Math.floorDiv(z, n) * n;
				for (int dx = 0; dx <= (x == cx ? 0 : n); dx += n) {
					for (int dz = 0; dz <= (z == cz ? 0 : n); dz += n) {
						pior = Math.max(pior, Math.abs(chao.canto(cx + dx, cz + dz) - p.piso()));
					}
				}
			}
		}
		return pior;
	}

	/**
	 * O pior corte ou aterro nas colunas do lote e de uma folga em volta: a maior distância (blocos) do chão cru de uma coluna ao piso. A
	 * calibração usa a folga 0 (o lote, como a medida do save do dono); a prova da B2, a folga 1 (o que o assento promete).
	 */
	private static int piorColuna(Chao chao, Predio p, int folga) {
		int pior = 0;
		for (int x = p.x0() - folga; x <= p.x1() + folga; x++) {
			for (int z = p.z0() - folga; z <= p.z1() + folga; z++) {
				pior = Math.max(pior, Math.abs(chao.coluna(x, z) - p.piso()));
			}
		}
		return pior;
	}

	/** A regra de antes da B2 (8 tentativas, o piso no chão do meio, sem o declive). */
	private static PlantaDaRuina antes(Povoado ruina, Greide g) {
		return PlantaDaRuina.deAntes(ruina, POVOADOS, g, List.of(), PESOS);
	}

	/** As 200 ruínas do chão plano (as do primeiro teste). */
	private static Povoado ruinaDoPlano(int i) {
		return new Povoado(Povoados.Tipo.RUINA, i * 640 + 300, 500, 14 + i % 21, Povoados.mistura(i));
	}

	/** As ruínas de verdade (o Povoados.ruinaDaCelula, longe das vilas e das metrópoles) num quadrado de 38 × 38 km. */
	private static List<Povoado> ruinasDoRelevo() {
		List<Povoado> ruinas = new ArrayList<>();
		for (int cx = -CELULAS; cx < CELULAS; cx++) {
			for (int cz = -CELULAS; cz < CELULAS; cz++) {
				Povoado r = POVOADOS.ruinaDaCelula(cx, cz);
				if (r != null) {
					ruinas.add(r);
				}
			}
		}
		return ruinas;
	}

	/** A digital de uma planta somada a h: os campos de cada prédio e de cada explosão (FNV-1a de 64 bits, por número). */
	private static long digital(long h, PlantaDaRuina p) {
		h = fnv(h, p.predios().size());
		for (Predio q : p.predios()) {
			for (long v : new long[] {q.tipo().ordinal(), q.x0(), q.z0(), q.x1(), q.z1(), q.andares(), q.piso(), q.estilo().ordinal(),
					q.frente().ordinal(), Double.doubleToLongBits(q.estado()), q.semente()}) {
				h = fnv(h, v);
			}
		}
		h = fnv(h, p.explosoes().size());
		for (Explosao e : p.explosoes()) {
			for (double v : new double[] {e.x(), e.y(), e.z(), e.raio()}) {
				h = fnv(h, Double.doubleToLongBits(v));
			}
		}
		return h;
	}

	private static long fnv(long h, long v) {
		for (int i = 0; i < 8; i++) {
			h ^= (v >>> (8 * i)) & 0xFF;
			h *= 0x100000001b3L;
		}
		return h;
	}

	/**
	 * O chão do teste: o relevo dado nos cantos das células de 4 do gerador (guardados: o teste os pede muitas vezes) e a interpolação
	 * deles em cada coluna (o RelevoDeMentira.nasCelulas). As medidas contam o que a planta pede ao Greide (no jogo, cada uma é a conta
	 * do gerador, ~2 ms).
	 */
	private static final class Chao implements Greide.Chao {
		private final Greide.Chao relevo;
		private final Map<Long, Integer> cantos = new HashMap<>();
		long medidas;

		Chao(Greide.Chao relevo) {
			this.relevo = relevo;
		}

		int canto(int x, int z) {
			return this.cantos.computeIfAbsent(((long) x << 32) ^ (z & 0xFFFFFFFFL), k -> this.relevo.em(x, z));
		}

		int coluna(int x, int z) {
			return RelevoDeMentira.nasCelulas(this::canto, x, z);
		}

		@Override
		public int em(int x, int z) {
			this.medidas++;
			return this.coluna(x, z);
		}
	}
}
