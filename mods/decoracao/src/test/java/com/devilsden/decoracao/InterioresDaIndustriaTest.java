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
	@Test
	void aEntradaEOsLotesMobiliados() {
		SplittableRandom r = new SplittableRandom(1016);
		Map<Ambiente, Map<Mobilia, Integer>> porAmbiente = new EnumMap<>(Ambiente.class);
		int obras = 0;
		int comMoveis = 0;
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
				comMoveis += conferir(lote, InterioresDaIndustria.deQue(t), semente, estado, porAmbiente) ? 1 : 0;
				obras++;
			}
		}
		System.out.println("[InterioresDaIndustriaTest] " + comMoveis + " de " + obras + " obras com móveis: " + porAmbiente);
		exige(porAmbiente, Ambiente.ESCRITORIO, Mobilia.MESA_DE_ESCRITORIO, Mobilia.CADEIRA_GIRATORIA, Mobilia.ARQUIVO_DE_ACO);
		exige(porAmbiente, Ambiente.REFEITORIO, Mobilia.MESA_DE_REFEITORIO, Mobilia.BALCAO, Mobilia.FOGAO_INDUSTRIAL);
		exige(porAmbiente, Ambiente.GALPAO, Mobilia.PRATELEIRA_PORTA_PALLET, Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.TAMBOR);
		assertTrue(comMoveis >= obras / 2, "poucas obras com móveis: " + comMoveis + " de " + obras);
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
}
