package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.Veiculos3C;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.SementeDoJogo;

/**
 * AS BUSCAS DO /dd veiculos3c (a frente 3C da decoração parte 3, 31/10/2026) no mundo da SEMENTE 20261003 (o Rodovias inteiro no chão de relevo
 * do VariedadeTest), a partir da metrópole das rodadas (-2720, -4573): cada coisa da 3C se acha na busca dela (a mina até 32.000, o arrombado
 * da rodovia até 24.000, a cidade até 6.000), com a distância da mais perto e o tempo (a lição da 2S: a varredura cresce com a área).
 */
class Veiculos3CNasBuscasTest {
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
	void cadaCoisaSeAchaNasBuscas() {
		StringBuilder t = new StringBuilder();
		int achadas = 0;
		for (String coisa : Veiculos3C.COISAS) {
			long inicio = System.nanoTime();
			List<Veiculos3C.Alvo> l = IrNosVeiculos3C.nasBuscas(mundo, coisa, PX, PZ, 0);
			double s = (System.nanoTime() - inicio) / 1e9;
			int[] a = IrNosVeiculos3C.alcances(coisa);
			int alcance = a[a.length - 1];
			if (l.isEmpty()) {
				t.append(String.format(Locale.ROOT, "%n  %s: nenhum a até %d (%.1f s)", coisa, alcance, s));
				continue;
			}
			Veiculos3C.Alvo v = l.get(0);
			double d = Math.hypot(v.x() - PX, v.z() - PZ);
			assertTrue(Math.abs(v.x() - PX) <= alcance && Math.abs(v.z() - PZ) <= alcance, coisa + " além da busca");
			achadas++;
			t.append(String.format(Locale.ROOT, "%n  %s: a %.0f blocos (%d na busca, %.1f s): %s", coisa, d, l.size(), s, v.texto()));
		}
		System.out.println("[medida] as buscas da 3C a partir de (" + PX + ", " + PZ + "):" + t);
		// a principal de cada linha se acha; as raras podem faltar perto da metrópole das rodadas: quase todas se acham
		assertTrue(achadas >= Veiculos3C.COISAS.size() - 6, "quase todas as coisas da 3C se acham nas buscas: " + achadas);
	}

	/**
	 * A vitrine da 3C (/dd vitrine3c) com a carroça descansando na junta do mundo (a autoauditoria final da decoração parte 3, o item B.3, a
	 * volta do integrador, 13/11/2026: era -14, com a pega 1,8 px no ar; a conta da pega no chão nessa junta é o AutoauditoriaCarrosTest).
	 */
	@Test
	void aVitrineComACarrocaDescansandoNaJuntaDoMundo() {
		int vistas = 0;
		for (VitrineDa3C.Item i : VitrineDa3C.itens()) {
			if (i.carro().tipo() == com.devilsden.carros.TipoDeCarro.CARROCA_DE_CATADOR && i.carro().rolagem() == 0) {
				assertEquals(com.devilsden.carros.Calcada3C.JUNTA_DESCANSANDO, i.mecanismo().base9().lanca(), 1e-6, i.nome());
				vistas++;
			}
		}
		assertEquals(1, vistas, "a carroça descansando da vitrine");
	}

	/**
	 * A PROVA DA B.4 NO BATIDO NA DEFENSA (a autoauditoria final da decoração parte 3, a volta do integrador, 13/11/2026: a frente batida, a
	 * parede ou a quina, entrava depois do Amassado.coerente, e no sem rodas a quina baixava o para-choque para dentro do chão). Os mundos de
	 * teste do Carros não têm defensa (o chão de mentira): aqui, no mundo de relevo da semente 20261003, todo carro batido nas defensas a até
	 * 16.000 da metrópole das rodadas; o sem rodas na lista do chunk dele (o Estacionar.veiculosDoChunk) com o desenho acima do fundo; na regra
	 * de antes, a medida de antes.
	 */
	@Test
	void oBatidoNaDefensaSemRodasForaDoChao() {
		int raio = 16000;
		java.util.Map<String, Integer> n = new java.util.TreeMap<>();
		for (boolean antes : new boolean[] {true, false}) {
			com.devilsden.carros.ParaOsTestesDoDev.esquecerOMundo();
			java.util.function.Supplier<List<com.devilsden.carros.Carro>> conta = () -> com.devilsden.carros.Acrescimos3C.perto(mundo, PX - raio, PZ - raio, PX + raio,
					PZ + raio);
			List<com.devilsden.carros.Carro> l = antes ? com.devilsden.carros.RegraDaAutoauditoria.naRegraDeAntes(conta) : conta.get();
			for (com.devilsden.carros.Carro c : l) {
				// o batido na defensa (o Veiculos3C: de rodas, e não a picape vermelha da interdição)
				boolean picape = c.tipo() == com.devilsden.carros.TipoDeCarro.PICAPE_DUPLA && c.cor() == 0xB0302A;
				if (!c.deRodas() || picape) {
					continue;
				}
				String de = antes ? "antes: " : "";
				n.merge(de + "batidos", 1, Integer::sum);
				if (c.rodas() != 2) {
					continue;
				}
				n.merge(de + "sem rodas", 1, Integer::sum);
				double desce = c.tipo().fundo(2) - com.devilsden.carros.ParaOsTestesDoDev.maisBaixoDesenhado(c);
				if (desce > 0.05) {
					n.merge(de + "o desenho abaixo do fundo", 1, Integer::sum);
				}
				if (antes) {
					continue;
				}
				int cx = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
				int cz = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
				List<com.devilsden.carros.Carro> doChunk = com.devilsden.carros.Estacionar.veiculosDoChunk(mundo, cx, cz,
						com.devilsden.carros.QuedasNaMetropole.perto(mundo, cx, cz, cx + 15, cz + 15)).carros();
				n.merge(doChunk.contains(c) ? "sem rodas no chunk dele" : "sem rodas fora da lista do chunk", 1, Integer::sum);
				assertTrue(desce <= 0.05, String.format(Locale.ROOT, "o batido sem rodas com o desenho %.2f px abaixo do fundo: %s", desce, c));
			}
		}
		com.devilsden.carros.ParaOsTestesDoDev.esquecerOMundo();
		System.out.println("[medida] B.4 o batido na defensa a até " + raio + " da metrópole das rodadas: " + n);
		assertTrue(n.getOrDefault("sem rodas no chunk dele", 0) > 0, "nenhum batido sem rodas no mundo: " + n);
		// as travas (a reverificação do integrador, 14/11/2026): todo batido sem rodas na lista do chunk dele (o mundo o põe), e a amostra com o
		// defeito na regra de antes (a prova não passa sem provar)
		assertEquals(0, n.getOrDefault("sem rodas fora da lista do chunk", 0), "um batido sem rodas fora da lista do chunk dele: " + n);
		assertTrue(n.getOrDefault("antes: o desenho abaixo do fundo", 0) > 0, "nenhum batido com o desenho abaixo do fundo na regra de antes: " + n);
	}
}
