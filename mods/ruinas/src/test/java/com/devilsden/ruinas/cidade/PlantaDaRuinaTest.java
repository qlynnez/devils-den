package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/** A ruína solta: de 1 a 3 prédios bem destruídos, sem se encostar, perto do centro dela; ou, às vezes, um estabelecimento solto. */
class PlantaDaRuinaTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);

	@Test
	void umATresPrediosDestruidosSemSeEncostar() {
		Greide g = new Greide((x, z) -> 70);
		int total = 0;
		int soltos = 0;
		for (int i = 0; i < 200; i++) {
			Povoado ruina = new Povoado(Povoados.Tipo.RUINA, i * 640 + 300, 500, 14 + i % 21, Povoados.mistura(i));
			PlantaDaRuina p = PlantaDaRuina.de(ruina, POVOADOS, g, List.of(), new double[] {1, 1, 1, 1});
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
}
