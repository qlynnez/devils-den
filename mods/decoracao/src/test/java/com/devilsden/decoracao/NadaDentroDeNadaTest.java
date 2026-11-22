package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PROVA DA FRENTE B4 dos ajustes da Alpha (22/11/2026): nada dentro de nada (o extintor da parede dentro da cadeira de pressão da farmácia,
 * o print 4 do dono).
 */
class NadaDentroDeNadaTest {
	@BeforeEach
	void comARegra() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}

	@AfterEach
	void semARegraDeAntes() {
		RegraDaSobreposicao.naLinhaDoTeste(false);
	}

	/** O par do print: a cadeira de pressão (inteira, a variante 0, virada para o norte) e o extintor no bloco de cima, 1 px dentro do encosto. */
	@Test
	void oParDoPrint() {
		CaixasDaMobilia.Geometria cadeira = CaixasDaMobilia.geometria(Mobilia.CADEIRA_DE_PRESSAO, Mobilia.Estado.INTEIRO, 0, false, 0);
		CaixasDaMobilia.Geometria extintor = CaixasDaMobilia.geometria(Mobilia.EXTINTOR, Mobilia.Estado.INTEIRO, 0, false, 0);
		double px = CaixasDaMobilia.penetracao(cadeira, 0, 0, 0, extintor, 0, 1, 0);
		System.out.println("[medida] NadaDentroDeNadaTest: o extintor na cadeira de pressão, " + px + " px");
		assertEquals(1.0, px, 1e-6, "o par do print");
		for (int rumo = 1; rumo < 4; rumo++) {
			double r = CaixasDaMobilia.penetracao(CaixasDaMobilia.geometria(Mobilia.CADEIRA_DE_PRESSAO, Mobilia.Estado.INTEIRO, 0, false, rumo), 0, 0, 0,
					CaixasDaMobilia.geometria(Mobilia.EXTINTOR, Mobilia.Estado.INTEIRO, 0, false, rumo), 0, 1, 0);
			assertEquals(1.0, r, 1e-6, "o par do print no rumo " + rumo);
		}
	}

	/** A medida das brigas da amostra das digitais (os 20 tipos), na regra de antes: o censo por par de móveis. */
	@Test
	void oCensoNaRegraDeAntes() {
		Map<String, int[]> censo = new TreeMap<>();
		Map<String, Double> maior = new TreeMap<>();
		int predios = 0;
		int pecas = 0;
		int brigas = 0;
		for (List<Predio> t : DigitaisDa2STest.amostra().values()) {
			for (Predio p : t) {
				Volume v = Arquiteto.projetar(p, List.of());
				List<Interiores.Movel> moveis = RegraDaSobreposicao.naRegraDeAntes(() -> Interiores.mobiliado(p, v).moveis());
				List<CaixasDaMobilia.Peca> l = new ArrayList<>();
				for (Interiores.Movel m : moveis) {
					l.add(CaixasDaMobilia.Peca.de(m));
				}
				predios++;
				pecas += l.size();
				for (CaixasDaMobilia.Briga b : CaixasDaMobilia.brigas(l)) {
					brigas++;
					CaixasDaMobilia.Peca a = l.get(b.a());
					CaixasDaMobilia.Peca c = l.get(b.b());
					String k = a.mobilia.id() + "[" + a.estado() + "] x " + c.mobilia.id() + "[" + c.estado() + "] (" + (c.x - a.x) + "," + (c.y - a.y) + ","
							+ (c.z - a.z) + ") " + p.tipo();
					censo.computeIfAbsent(k, q -> new int[1])[0]++;
					maior.merge(k, b.px(), Math::max);
				}
			}
		}
		System.out.println("[NadaDentroDeNadaTest] na regra de antes: " + predios + " prédios, " + pecas + " peças, " + brigas + " brigas");
		censo.forEach((k, n) -> System.out.println("[NadaDentroDeNadaTest]   " + n[0] + " " + k + " até " + Math.round(maior.get(k) * 100) / 100.0 + " px"));
		assertTrue(predios > 0);
	}
}
