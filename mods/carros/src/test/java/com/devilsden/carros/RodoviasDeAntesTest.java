package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS RODOVIAS DE ANTES (17/10/2026, a revisão da 2ª rodada dos militares e das peças soltas): a prova de que o resto das rodovias gera
 * igual. No mundo 11 do ComposicoesTest, as rodovias a até raio + 420 das 115 metrópoles das 16 × 16 células (252 trechos): por trecho,
 * a FROTA inteira (os carros civis, com as reservas dos bloqueios militares), as PEÇAS SOLTAS de cada carro (a roda solta só pelo tipo, a
 * semente, as rodas, a ferrugem e o número de lugares: ela deitou DE PROPÓSITO, a ressalva 4 do dono, e o lugar da que era de pé mudou) e
 * os PNEUS DO ACOSTAMENTO (o chão, a ferrugem, as rodas, a semente e o número de lugares: o rumo e a rolagem mudaram de propósito, e o
 * comMeio empurra o x e o z de uns centésimos pela forma). O número foi tirado com esta mesma conta no main de ANTES da 2ª rodada (o commit
 * f19eb59, num worktree temporário) e neste ramo: os 252 trechos deram os mesmos três hashes um a um (em 3 deles as reservas dos bloqueios
 * militares mudaram com as bases novas, e mesmo assim a Frota saiu igual), e o número de todos junto é o mesmo. Se ele mudar, a Frota
 * ou as peças das rodovias de hoje mudaram.
 */
class RodoviasDeAntesTest {
	/** Medido em 17/10/2026 no main de antes (f19eb59) e neste ramo: o mesmo número (5.046 carros em 252 rodovias, 85 com bloqueio militar). */
	static final long DIGITAL_DAS_RODOVIAS = 0x8CDB349FEDE6245CL;

	@Test
	void aFrotaEAsPecasDasRodoviasSaemIguais() {
		long t0 = System.nanoTime();
		Rodovias r = ComposicoesTest.mundo(11);
		BasesDoMundo mundo = BasesDoMundo.de(r);
		Map<Long, Trecho> trechos = new TreeMap<>();
		int metropoles = 0;
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				metropoles++;
				int a = m.raio() + 420;
				for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
					if (!t.rua() && !t.ferrovia()) {
						trechos.put(t.semente(), t);
					}
				}
			}
		}
		List<String> linhas = new ArrayList<>();
		int carros = 0;
		int comMilitar = 0;
		for (Trecho t : trechos.values()) {
			List<Carro> daFrota = Frota.daEstrada(r, t);
			carros += daFrota.size();
			comMilitar += mundo.reservas(t).isEmpty() ? 0 : 1;
			List<Object> pecas = new ArrayList<>();
			for (Carro c : daFrota) {
				for (JuntoDosCarros.Solta s : JuntoDosCarros.doCarro(c)) {
					Carro p = s.primeiro();
					boolean roda = p.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO || p.tipo() == TipoDeCarro.PECA_RODA;
					pecas.add(roda ? List.of(p.tipo().name(), p.semente(), p.rodas(), p.ferrugem(), s.lugares().size()) : s);
				}
			}
			List<Object> pneus = new ArrayList<>();
			for (JuntoDosCarros.Solta s : JuntoDosCarros.daRodovia(t, r.greide(), r.desgaste())) {
				for (Carro p : s.lugares()) {
					pneus.add(List.of(p.tipo().name(), Double.doubleToLongBits(p.chao()), p.ferrugem(), p.rodas(), p.semente(), s.lugares().size()));
				}
			}
			linhas.add(String.format(Locale.ROOT, "%d %016X %016X %016X", t.semente(), HashDeAntes.hash(new ArrayList<Object>(daFrota)),
					HashDeAntes.hash(pecas), HashDeAntes.hash(pneus)));
		}
		long h = HashDeAntes.hash(new ArrayList<Object>(linhas));
		System.out.printf(Locale.ROOT, "[medida] as rodovias de antes: %d metrópoles, %d rodovias (%d com bloqueio militar), %d carros; a impressão digital "
				+ "0x%016XL; %.1f s%n", metropoles, trechos.size(), comMilitar, carros, h, (System.nanoTime() - t0) / 1e9);
		assertTrue(trechos.size() > 200 && carros > 1000, "poucas rodovias ou poucos carros");
		assertEquals(DIGITAL_DAS_RODOVIAS, h, "a Frota ou as peças soltas das rodovias de hoje mudaram");
	}
}
