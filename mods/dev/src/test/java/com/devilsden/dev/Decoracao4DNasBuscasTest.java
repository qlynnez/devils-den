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
 * AS BUSCAS DO /dd decoracao4d (a frente 4D da decoração parte 3, 13/11/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest): a partir da metrópole das rodadas (-2720, -4573), as coisas que o pedido exige se acham dentro das
 * buscas da 4D (a até 16.000 na cidade, 32.000 as raras, o presídio, a estação e o armazém): os carrinhos do mercado, o expositor da padaria,
 * a coifa do restaurante, a persiana, o cofre, o forro, a gaveta, a garagem da casa, a mesa de pingue-pongue, os pneus, o confessionário, o
 * velário, o skate da pista e a balança. Cada coisa do comando sai na saída com o lugar e a distância (o doc 05). ⚑ O que depende do chão
 * pode cair noutro lugar no jogo: o roteiro usa a busca do jogo e guarda os pontos que ela achou. Nenhuma checagem é de tempo.
 */
class Decoracao4DNasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	static final Set<String> PRECISAM = Set.of("fila_de_carrinhos", "carrinho_com_compras", "trilho", "expositor", "assadeiras", "latas", "bancada",
			"coifa", "moenda", "chopeira", "cafeteira", "roupas_loja", "persiana", "caixas_de_arquivo", "cofre", "forro", "computador", "gaveta",
			"cacos", "garagem_latas", "pingue_pongue", "pneus", "confessionario", "velario", "skate_pista", "balanca_estacao", "bandejao_presidio",
			"miudos_bar", "miudos_sala", "conserva", "cabine", "obra_vala", "sacos_cacamba");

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
		for (String coisa : IrNa4D.todas()) {
			List<IrNaCampanha.Achado> l = IrNa4D.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum na busca", coisa));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha na busca");
				continue;
			}
			IrNaCampanha.Achado a = l.get(0);
			assertTrue(a.distancia() <= 32000, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos em (%.0f, %.0f, %.0f) (%d na busca): %s", coisa, a.distancia(), a.ponto()[0],
					a.ponto()[1], a.ponto()[2], l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 4D a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNa4D.todas().size() - 10, "quase todas as coisas da 4D se acham: " + achadas + " de " + IrNa4D.todas().size());
	}
}
