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
 * AS BUSCAS DO /dd publicos2a (a frente 2A da decoração parte 3, 31/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de
 * relevo dos testes, o do VariedadeTest e do Saude2SNasBuscasTest): a partir da metrópole das rodadas (-2720, -4573), cada coisa da 2A acha a
 * mais perto dentro das buscas dela (o terminal a até 32.000, o presídio a até 64.000, a cidade a até 16.000); o lugar e a distância vão para
 * a saída e para o doc 05. Têm de se achar: o terminal (o saguão, o check-in, a esteira, o raio-x, o pórtico, o portão), o internacional sem
 * teto no saguão (o saguão a céu aberto), a delegacia, o presídio e o quartel. ⚑ O que depende do chão pode cair noutro lugar no jogo: o
 * roteiro usa a busca do jogo (o /dd publicos2a ir) e guarda os pontos que ela achou. Nenhuma checagem é de tempo.
 */
class Publicos2ANasBuscasTest {
	static final int PX = ConsertoDaOnda1Test.PX;
	static final int PZ = ConsertoDaOnda1Test.PZ;
	static Rodovias mundo;

	/** As que têm de se achar (o pedido: o terminal, o internacional sem teto, a delegacia, o presídio e o quartel). */
	static final Set<String> PRECISAM = Set.of("saguao_sem_teto", "check_in_sem_teto", "esteira", "raio_x", "portico", "balcao_do_portao", "carrinho",
			"monitor", "placa", "garagem", "cabideiro", "plantao", "central", "interrogatorio", "mesa_chumbada", "quadro", "riscos", "administracao",
			"revista_do_presidio");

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
		for (String coisa : IrNosPublicos2A.COISAS.keySet()) {
			int[] b = IrNosPublicos2A.buscas(coisa);
			List<IrNosPublicos2A.Alvo> l = IrNosPublicos2A.nasBuscas(mundo, coisa, PX, PZ, 0);
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d", coisa, b[b.length - 1]));
				assertTrue(!PRECISAM.contains(coisa), coisa + " não se acha a até " + b[b.length - 1]);
				continue;
			}
			IrNosPublicos2A.Alvo a = l.get(0);
			double d = Math.hypot(a.x() - PX, a.z() - PZ);
			assertTrue(Math.abs(a.x() - PX) <= b[b.length - 1] && Math.abs(a.z() - PZ) <= b[b.length - 1], coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos (%d na busca): %s", coisa, d, l.size(), a.texto()));
		}
		System.out.println("[medida] as buscas da 2A a partir de (" + PX + ", " + PZ + "):" + t);
		assertTrue(achadas >= IrNosPublicos2A.COISAS.size() - 6, "quase todas as coisas da 2A se acham nas buscas: " + achadas + " de " + IrNosPublicos2A.COISAS.size());
	}
}
