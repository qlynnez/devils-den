package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd decoracao3d (a frente 3D da decoração parte 3, 05/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as coisas que o pedido exige se acham dentro das
 * buscas da 3D (a até 32.000): a padaria, o açougue e o material de construção, a loja de roupa com o manequim, o cofre do banco com as notas,
 * a casa com o quintal e a varanda larga, o quarto de criança, o muro com os restos, o esqueleto com a betoneira, a praça com o parquinho e o
 * coreto, a escola com a quadra, as bandeirinhas e o carrinho ambulante; cada coisa do comando sai na saída com o lugar e a distância (o doc
 * 05). ⚑ O que depende do chão pode cair noutro lugar no jogo: o roteiro usa a busca do jogo e guarda os pontos que ela achou. Nenhuma
 * checagem é de tempo.
 */
class Decoracao3DNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	static final Set<String> PRECISAM = Set.of("padaria", "acougue", "material_de_construcao", "manequim", "cofre", "quintal", "varanda",
			"quarto_de_crianca", "restos", "betoneira", "parquinho", "coreto", "quadra", "bandeirinhas", "ambulante_praca");

	@BeforeAll
	static void montar() throws IOException {
		mundo = VariedadeTest.mundo(SementeDoJogo.salDosVulcoes(ConsertoDaOnda1Test.SEMENTE));
	}

	@AfterAll
	static void soltar() {
		mundo = null;
	}

	@Test
	void cadaCoisaSeAchaNasBuscas() {
		StringBuilder t = new StringBuilder();
		int achadas = 0;
		int limite = IrNa3D.ALCANCES[IrNa3D.ALCANCES.length - 1];
		for (String coisa : IrNa3D.COISAS) {
			List<IrNaCampanha.Achado> l = IrNa3D.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", coisa, limite));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha a até " + limite);
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			assertTrue(a.distancia() <= limite, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 3D a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNa3D.COISAS.size() - 4, "quase todas as coisas da 3D se acham: " + achadas + " de " + IrNa3D.COISAS.size());
	}
}
