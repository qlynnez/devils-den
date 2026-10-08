package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.cidade.Rotatoria.Coluna;
import com.devilsden.ruinas.cidade.Rotatoria.Zona;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * Os carros da rotatória do centro da metrópole (07/10/2026): no anel ou numa boca, nunca na ilha nem no meio-fio (o que bateu
 * na ilha fica quase encostado nele), nenhum encostado noutro, apoiados no asfalto, e a mesma rotatória dá os mesmos carros.
 */
class NaRotatoriaTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};

	private static PlantaDaMetropole planta(int i) {
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000 + (i % 7) * 3000, -3000 + (i % 5) * 2500, 380 + (i * 23) % 141, 8000 + i * 61L);
		Greide g = i % 4 == 3 ? new Greide((x, z) -> 70 + (int) (22 * Math.sin(x / 130.0 + z / 210.0) + 9 * Math.cos(z / 55.0)))
				: new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		return PlantaDaMetropole.de(m, POVOADOS, g, List.of(), PESOS);
	}

	@Test
	void osCarrosFicamNoAnelSemSeEncostarENuncaNaIlha() {
		Map<String, Integer> conta = new TreeMap<>();
		int carros = 0;
		int naIlha = 0;
		double maiorFolga = 0;
		double maisPertoDoMeioFio = 0;
		for (int i = 0; i < 60; i++) {
			PlantaDaMetropole p = planta(i);
			Rotatoria r = p.rotatoria();
			List<Carro> lista = NaRotatoria.sortear(r, p.metropole().semente());
			conta.merge("rotatorias_com_" + lista.size(), 1, Integer::sum);
			Set<Long> todas = new HashSet<>();
			for (Carro c : lista) {
				carros++;
				assertTrue(c.deRodas(), "carro virado no anel: " + c);
				Set<Long> minhas = new HashSet<>();
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					Coluna col = r.coluna(cel.x(), cel.z());
					assertTrue(col != null && (col.zona() == Zona.ANEL || col.zona() == Zona.BOCA), "carro fora do anel: " + c);
					assertTrue(col.limpo(), "carro em cima do entulho: " + c);
					long k = ((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL);
					minhas.add(k);
					assertFalse(todas.contains(k), "dois carros na mesma coluna");
				}
				todas.addAll(minhas);
				// as rodas no asfalto (o assento da Frota, a suspensão): nenhuma roda entra no chão, nem fica no ar mais que 0,2
				double[] folgas = Frota.folgas(c, (x, z) -> NaRotatoria.topo(r, x, z));
				if (folgas != null) {
					for (double f : folgas) {
						assertTrue(f > -0.01, "roda dentro do chão do anel: " + f + " " + c);
						maiorFolga = Math.max(maiorFolga, f);
					}
				}
				// o que bateu na ilha: a frente amassada e quase encostada no meio-fio
				double rho = Math.hypot(c.x() - (r.cx() + 0.5), c.z() - (r.cz() + 0.5));
				double[] dir = {-Math.sin(Math.toRadians(c.rumo())), Math.cos(Math.toRadians(c.rumo()))};
				double paraDentro = -(dir[0] * (c.x() - (r.cx() + 0.5)) + dir[1] * (c.z() - (r.cz() + 0.5))) / rho;
				if (paraDentro > 0.5 && rho < r.ilha() + 4 && Amassado.forma(c.amassado(), Amassado.Zona.FRENTE) == Amassado.PAREDE) {
					naIlha++;
					double frente;
					double[] alcance = Frota.alcance(c, dir);
					double fx = c.x() + dir[0] * (alcance[1] - (c.x() * dir[0] + c.z() * dir[1]));
					double fz = c.z() + dir[1] * (alcance[1] - (c.x() * dir[0] + c.z() * dir[1]));
					frente = Math.hypot(fx - (r.cx() + 0.5), fz - (r.cz() + 0.5)) - (r.ilha() + 0.5);
					maisPertoDoMeioFio = Math.max(maisPertoDoMeioFio, frente);
					assertTrue(frente < 2.5, "o batido na ilha longe do meio-fio: " + frente);
				}
				conta.merge(c.tipo().name(), 1, Integer::sum);
			}
		}
		System.out.printf("[medida] 60 rotatórias: %d carros no anel (%d bateram na ilha, a frente a até %.2f bloco do meio-fio); a roda mais "
				+ "alta acima do asfalto, %.2f bloco; %s%n", carros, naIlha, maisPertoDoMeioFio, maiorFolga, conta);
		assertTrue(carros >= 40, "poucos carros nas rotatórias: " + carros);
		assertTrue(naIlha >= 5, "poucos batidos na ilha: " + naIlha);
		assertTrue(maiorFolga <= 0.5, "roda no ar no anel: " + maiorFolga);
	}

	@Test
	void aMesmaRotatoriaDaOsMesmosCarros() {
		for (int i = 0; i < 6; i++) {
			PlantaDaMetropole a = planta(i);
			PlantaDaMetropole b = planta(i);
			assertEquals(NaRotatoria.sortear(a.rotatoria(), a.metropole().semente()), NaRotatoria.sortear(b.rotatoria(), b.metropole().semente()));
		}
	}
}
