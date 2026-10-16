package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O lixo nas ruas (a 2ª leva da decoração, 15/10/2026), sem o jogo: só na CALÇADA (nunca na pista nem fora da rua), só nas ruas das cidades
 * (a rodovia fica limpa), o mesmo resultado duas vezes e de tudo um pouco.
 */
class LixoNasRuasTest {
	private static Trecho reta(Via via) {
		return new Trecho(null, null, 7, new double[] {-200, 200}, new double[] {0.5, 0.5}, new double[] {0, 400}, via);
	}

	@Test
	void soNaCalcadaDasRuas() {
		Map<Mobilia, Integer> conta = new EnumMap<>(Mobilia.class);
		int total = 0;
		for (Via via : new Via[] {Via.RUA, Via.AVENIDA}) {
			Trecho t = reta(via);
			for (int cx = -160; cx < 160; cx += 16) {
				for (int cz : new int[] {-16, 0}) {
					List<LixoNasRuas.Lixo> lixo = LixoNasRuas.doChunk(List.of(t), cx, cz);
					assertEquals(lixo, LixoNasRuas.doChunk(List.of(t), cx, cz), "o mesmo resultado duas vezes");
					for (LixoNasRuas.Lixo l : lixo) {
						double lado = Math.abs(l.z() + 0.5 - 0.5);
						assertTrue(lado >= via.meiaPista && lado < via.borda, "fora da calçada: " + l + " a " + lado);
						assertEquals(Leito.Faixa.CALCADA, l.leito().faixa());
						assertTrue(l.x() >= cx && l.x() < cx + 16 && l.z() >= cz && l.z() < cz + 16, "fora do chunk: " + l);
						conta.merge(l.mobilia(), 1, Integer::sum);
						total++;
					}
				}
			}
		}
		assertTrue(total > 20, "lixo de menos: " + total);
		for (Mobilia m : new Mobilia[] {Mobilia.SACO_DE_LIXO, Mobilia.SACOS_DE_LIXO, Mobilia.LIXO_ESPALHADO, Mobilia.ENTULHO_SOLTO,
				Mobilia.PNEU_SOLTO, Mobilia.CAIXA_DE_PAPELAO}) {
			assertTrue(conta.getOrDefault(m, 0) > 0, "sem " + m + ": " + conta);
		}
		System.out.println("[LixoNasRuasTest] " + total + " montes: " + conta);
	}

	@Test
	void aRodoviaFicaLimpa() {
		Trecho t = reta(Via.RODOVIA);
		for (int cx = -160; cx < 160; cx += 16) {
			assertTrue(LixoNasRuas.doChunk(List.of(t), cx, 0).isEmpty() && LixoNasRuas.doChunk(List.of(t), cx, -16).isEmpty());
		}
	}

	@Test
	void ondeARuaChegaNaRodoviaAPistaGanha() {
		// a rua em z = 0 e a rodovia em x = 0 (perpendicular): nenhum lixo onde a coluna é da rodovia
		Trecho rua = reta(Via.RUA);
		Trecho rodovia = new Trecho(null, null, 9, new double[] {0.5, 0.5}, new double[] {-200, 200}, new double[] {0, 400}, Via.RODOVIA);
		int achados = 0;
		for (int cx = -64; cx < 64; cx += 16) {
			for (int cz : new int[] {-16, 0}) {
				for (LixoNasRuas.Lixo l : LixoNasRuas.doChunk(List.of(rua, rodovia), cx, cz)) {
					assertTrue(Math.abs(l.x() + 0.5 - 0.5) >= Via.RODOVIA.borda || Math.abs(l.x()) >= Math.abs(l.z()),
							"lixo na rodovia: " + l);
					achados++;
				}
			}
		}
		assertTrue(achados > 0, "a rua perto da rodovia ficou sem lixo nenhum");
	}

	@Test
	void naMeiaLajeCadaMonteTemOSeuVolume() {
		// a 4ª leva (16/10/2026): na calçada de meia-laje o saco, os sacos, a caixa, o entulho e o pneu não viram mais a camada fina
		for (Mobilia m : new Mobilia[] {Mobilia.SACO_DE_LIXO, Mobilia.SACOS_DE_LIXO, Mobilia.CAIXA_DE_PAPELAO, Mobilia.ENTULHO_SOLTO, Mobilia.PNEU_SOLTO,
				Mobilia.LIXO_ESPALHADO, Mobilia.PAPELADA}) {
			Mobilia l = LixoNasRuas.naLaje(m);
			assertTrue(l.naLaje() && l.passavel(), m + " -> " + l);
			boolean camada = m == Mobilia.LIXO_ESPALHADO || m == Mobilia.PAPELADA;
			assertEquals(camada, l == Mobilia.LIXO_NA_LAJE || l == Mobilia.PAPELADA_NA_LAJE, m + " -> " + l);
		}
	}
}
