package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd rua3r (a frente 3R da decoração parte 3, 31/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as cenas que o pedido exige (a vila com o coreto, a
 * barricada, o esqueleto com o andaime, a caçamba, a borracharia, a defensa numa ponte e a cruz) se acham dentro das buscas da 3R (2.000,
 * 6.000 e 16.000; as raras até 32.000), e cada cena do comando sai na saída com a distância (o doc 05). O que lê o chão (a defensa, o lugar
 * da borracharia) pode sair diferente no jogo: o roteiro vai aos pontos que o jogo achou. Nenhuma checagem é de tempo.
 */
class Rua3RNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	@BeforeAll
	static void montar() throws IOException {
		mundo = VariedadeTest.mundo(SementeDoJogo.salDosVulcoes(ConsertoDaOnda1Test.SEMENTE));
	}

	@AfterAll
	static void soltar() {
		mundo = null;
	}

	@Test
	void asCenasExigidasSeAcham() {
		StringBuilder t = new StringBuilder();
		for (String cena : List.of("coreto", "barricada", "andaime", "cacamba", "borracharia", "defensa_ponte", "cruz", "taxi", "fita", "cartaz_muro",
				"tapume", "porta_lacrada", "interdicao", "mototaxi", "cartaz_poste")) {
			List<IrNaRua3R.Achado> achados = IrNaRua3R.nasBuscas(mundo, cena, PX, PZ, 0);
			int alcance = (IrNaRua3R.rara(cena) ? IrNaRua3R.ALCANCES_RAROS : IrNaRua3R.ALCANCES)[(IrNaRua3R.rara(cena) ? IrNaRua3R.ALCANCES_RAROS
					: IrNaRua3R.ALCANCES).length - 1];
			assertTrue(!achados.isEmpty(), cena + ": nenhum a até " + alcance);
			IrNaRua3R.Achado a = achados.get(0);
			assertTrue(a.distancia() <= alcance, cena + " além da busca");
			t.append(String.format(Locale.ROOT, "%n  %s: (%.0f, %.0f, %.0f) a %.0f (%s)", cena, a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia(), a.texto()));
		}
		System.out.println("[3R] as mais perto de (" + PX + ", " + PZ + "):" + t);
	}

	@Test
	void cadaCenaDoComandoSeAchaOuSeConta() {
		StringBuilder t = new StringBuilder();
		int achadas = 0;
		for (String cena : IrNaRua3R.CENAS) {
			if (cena.startsWith("defensa") && !cena.equals("defensa_ponte")) {
				continue;
			}
			List<IrNaRua3R.Achado> achados = IrNaRua3R.nasBuscas(mundo, cena, PX, PZ, 0);
			if (achados.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum", cena));
				continue;
			}
			IrNaRua3R.Achado a = achados.get(0);
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: (%.0f, %.0f, %.0f) a %.0f", cena, a.ponto()[0], a.ponto()[1], a.ponto()[2], a.distancia()));
		}
		System.out.println("[3R] cada cena:" + t);
		assertTrue(achadas > IrNaRua3R.CENAS.size() / 2, "a maioria das cenas não se achou");
	}
}
