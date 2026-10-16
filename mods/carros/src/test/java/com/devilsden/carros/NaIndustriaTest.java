package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.industria.PlantaDaIndustria;

/**
 * OS VEÍCULOS DOS DISTRITOS INDUSTRIAIS (M4A5, 16/10/2026): cada tipo que os desenhos pedem sai montado (o tipo, o chão do distrito, a
 * coluna do meio achada), a ferrugem de serviço, a mesma semente dá o mesmo veículo, e o tipo que não existe não sai.
 */
class NaIndustriaTest {
	private static final String[] TIPOS = {"EMPILHADEIRA", "CAMINHAO_BAU", "CAMINHAO_ABERTO", "CAMINHAO_TANQUE", "BASCULANTE", "PICAPE", "HATCH", "SEDA"};

	@Test
	void cadaTipoPedidoSaiMontado() {
		int montados = 0;
		int pedidos = 0;
		for (String t : TIPOS) {
			for (int k = 0; k < 50; k++) {
				PlantaDaIndustria.Veiculo v = new PlantaDaIndustria.Veiculo(t, 100.5 + k * 0.37, -40.25 + k * 0.11, 71, 90 * (k % 4), 1000L * k + t.hashCode());
				pedidos++;
				Carro c = NaIndustria.montar(v);
				if (c == null) {
					continue;
				}
				montados++;
				assertEquals(TipoDeCarro.valueOf(t), c.tipo());
				assertEquals(71, c.chao(), 1e-9);
				assertTrue(c.ferrugem() >= 1 && c.ferrugem() <= 3, "a ferrugem de serviço");
				assertTrue(Math.abs(c.x() - v.x()) <= 0.75 && Math.abs(c.z() - v.z()) <= 0.75, "deslizou demais");
				Carro deNovo = NaIndustria.montar(v);
				assertNotNull(deNovo);
				assertEquals(c, deNovo, "a mesma semente, o mesmo veículo");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] veículos da indústria: %d de %d montados%n", montados, pedidos);
		assertTrue(montados >= pedidos * 0.95, "montados: " + montados + " de " + pedidos);
		assertNull(NaIndustria.montar(new PlantaDaIndustria.Veiculo("NAO_EXISTE", 0, 0, 64, 0, 1)));
	}
}
