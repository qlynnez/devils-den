package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.cidade.RegraDa4R;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;

/**
 * A MALHA DE FUROS DA 4R (a decoração parte 3, a onda 4, 10/11/2026) nas minas do mundo de amostra (as da 3C): a pela metade, alinhada à
 * perfuratriz em pé da 4C (no quadro dela), e a completa sem a perfuratriz, cada furo na bancada da cava (o mesmo degrau) e longe dos
 * veículos; o mínimo de cada uma e das formas (o montinho, a tampinha, o levado); nada na regra de antes. Nenhuma checagem é de tempo.
 */
class Malha4RTest {
	@Test
	void aMalhaNaBancada() {
		Map<String, Integer> conta = new TreeMap<>();
		int minas = 0;
		for (Object[] o : Frente3CTest.minas()) {
			MineradorasDoMundo md = (MineradorasDoMundo) o[1];
			PlantaDaMineradora p = (PlantaDaMineradora) o[2];
			minas++;
			Malha4R.esquecer();
			List<Malha4R.Furo> furos = Malha4R.daMina(md, p);
			boolean metade = false;
			boolean completa = false;
			for (Malha4R.Furo f : furos) {
				assertEquals(Chao.CAVA, p.chao(f.x(), f.z()), "o furo fora da cava");
				assertEquals(f.y() - 1, p.alvo(f.x(), f.z(), f.y() - 1), "o furo fora do degrau");
				conta.merge("forma " + f.forma(), 1, Integer::sum);
				metade |= f.metade();
				completa |= !f.metade();
			}
			if (metade) {
				conta.merge("mina com a malha pela metade", 1, Integer::sum);
			}
			if (completa) {
				conta.merge("mina com a malha completa", 1, Integer::sum);
			}
			Malha4R.esquecer();
			assertTrue(RegraDa4R.naRegraDeAntes(() -> Malha4R.daMina(md, p)).isEmpty(), "a malha na regra de antes");
		}
		System.out.println("[4R malha] " + minas + " minas: " + conta);
		for (String onde : List.of("mina com a malha pela metade", "mina com a malha completa", "forma " + BlocosDa4R.FURO_COM_MONTINHO,
				"forma " + BlocosDa4R.FURO_COM_TAMPINHA, "forma " + BlocosDa4R.FURO_LEVADO)) {
			assertTrue(conta.getOrDefault(onde, 0) >= 1, "nenhuma: " + onde);
		}
		int com = conta.getOrDefault("mina com a malha pela metade", 0) + conta.getOrDefault("mina com a malha completa", 0);
		assertTrue(com <= 0.45 * minas, "a malha comum demais: " + com + " de " + minas);
	}
}
