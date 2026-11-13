package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O ÔNIBUS ARTICULADO (a 2ª parte da frente 4C, 12/11/2026; Articulados): nas ruas e nas avenidas das metrópoles dos mundos de teste
 * (ComposicoesTest.mundo 11 e 22), as duas caixas no lugar do ônibus parado e inteiro, o pivô das duas no mesmo ponto, o giro no limite, a
 * sanfona no meio do ângulo, o meio do articulado no meio do ônibus; o mínimo do que o define (um zero na medida é defeito: o reto e o dobrado,
 * na rua e na avenida) e a frequência contra a proposta (o raro fica raro). Os números vão no [medida].
 */
class ArticuladosTest {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	@Test
	void oArticuladoNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		double ruaEmBlocos = 0;
		double maiorJunta = 0;
		double maiorGiro = 0;
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistas = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (Trecho t : r.plantaDaMetropole(m).ruas()) {
					if (!vistas.add(t.semente())) {
						continue;
					}
					ruaEmBlocos += t.comprimento();
					String via = t.via() == Via.AVENIDA ? "avenida" : "rua";
					for (Carro c : Frota.daEstrada(r, t)) {
						if (c.tipo() != TipoDeCarro.ONIBUS) {
							continue;
						}
						n.merge("onibus", 1, Integer::sum);
						if (!Articulados.apto(r, t, c)) {
							continue;
						}
						n.merge("aptos", 1, Integer::sum);
						n.merge("aptos_na_" + via, 1, Integer::sum);
						if (Articulados.candidato(r, t, c)) {
							n.merge("sorteados", 1, Integer::sum);
						}
						// fora da 2ª parte, nada
						assertNull(RegraDa4C2.naRegraDeAntes(() -> Articulados.doOnibus(r, t, c)), "o articulado na regra de antes");
						Articulados.Par p = Articulados.doOnibus(r, t, c);
						if (p == null) {
							continue;
						}
						n.merge("articulados", 1, Integer::sum);
						n.merge("articulados_na_" + via + "/" + p.cena(), 1, Integer::sum);
						Carro f = p.frente();
						Carro tr = p.tras();
						String doQue = "o articulado do ônibus em (" + c.x() + ", " + c.z() + ")";
						assertEquals(TipoDeCarro.ONIBUS_ARTICULADO, f.tipo(), doQue);
						assertEquals(TipoDeCarro.ONIBUS_ARTICULADO_TRAS, tr.tipo(), doQue);
						assertEquals(c.semente(), f.semente(), doQue + ": a caixa da frente sem a semente do ônibus");
						assertEquals(c.cor(), f.cor(), doQue + ": a pintura da cidade");
						assertEquals(c.cor(), tr.cor(), doQue + ": a pintura da cidade atrás");
						assertTrue(f.deRodas() && tr.deRodas() && Pegada.temMeio(f) && Pegada.temMeio(tr), doQue + ": as caixas fora das rodas");
						// o meio do articulado no meio do ônibus: a caixa da frente DO_MEIO à frente dele ao longo da faixa, no lado dele
						Povoados.Posicao pc = Povoados.posicao(t, c.x(), c.z());
						Povoados.Posicao pf = Povoados.posicao(t, f.x(), f.z());
						assertEquals(pc.lado(), pf.lado(), 0.02, doQue + ": a caixa da frente fora da faixa do ônibus");
						assertEquals(Articulados.DO_MEIO, Math.abs(pf.estacao() - pc.estacao()), 0.02, doQue + ": a caixa da frente fora do lugar");
						// o giro: o rumo da de trás menos o da frente, no limite; a sanfona no meio do ângulo (a base 9 da de trás)
						double giro = ((tr.rumo() - f.rumo()) % 360 + 540) % 360 - 180;
						assertEquals(p.giro(), giro, 1e-3, doQue + ": o giro");
						assertTrue(Math.abs(giro) <= 20.0001, doQue + ": o giro passa de 20 graus: " + giro);
						assertEquals(-p.giro() / 2, p.pose().base9().giroCasa(), 1e-4, doQue + ": a sanfona fora do meio do ângulo");
						maiorGiro = Math.max(maiorGiro, Math.abs(giro));
						// o pivô das duas no mesmo ponto
						double[] jf = Articulados.ponto(f, Articulados.PIVO_NA_FRENTE);
						double[] jt = Articulados.ponto(tr, -Articulados.PIVO_NA_TRAS);
						double junta = Math.sqrt(Math.pow(jf[0] - jt[0], 2) + Math.pow(jf[1] - jt[1], 2) + Math.pow(jf[2] - jt[2], 2));
						assertTrue(junta <= Articulados.JUNTA_MAXIMA + 1e-9, doQue + ": o pivô das caixas a " + junta * 16 + " px");
						maiorJunta = Math.max(maiorJunta, junta);
						// as portas: a da frente e a do meio na caixa da frente, a tampa do motor na de trás
						if (c.portaAberta() == 2) {
							assertEquals(2, tr.portaAberta(), doQue + ": a tampa do motor");
						} else {
							assertEquals(c.portaAberta(), f.portaAberta(), doQue + ": a porta do ônibus");
						}
						if (tr.portaAberta() == 1) {
							n.merge("porta_de_tras_aberta", 1, Integer::sum);
						}
					}
				}
			}
		}
		double lambda = n.getOrDefault("articulados", 0) / Math.max(1e-9, ruaEmBlocos / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] o ônibus articulado nas ruas das metrópoles dos mundos 11 e 22: %s; %.0f blocos de rua; %.2f por 10 km de "
				+ "rua; o maior giro %.1f graus; o maior desencontro do pivô %.2f px%n", n, ruaEmBlocos, lambda, maiorGiro, maiorJunta * 16);
		// um zero na medida é defeito: o articulado, o reto e o dobrado
		assertTrue(n.getOrDefault("articulados", 0) > 0, "nenhum articulado");
		int retos = 0;
		int dobrados = 0;
		for (Map.Entry<String, Integer> e : n.entrySet()) {
			retos += e.getKey().endsWith("/reto") ? e.getValue() : 0;
			dobrados += e.getKey().endsWith("/dobrado") ? e.getValue() : 0;
		}
		assertTrue(retos > 0 && dobrados > 0, "o articulado sem o reto ou sem o dobrado: " + n);
		// o raro fica raro: até 60% dos ônibus aptos, e até 0,5 por 10 km de rua de metrópole (o teto da cena)
		assertTrue(n.get("articulados") <= 0.6 * n.get("aptos"), "o articulado em mais de 60% dos ônibus aptos");
		assertTrue(lambda <= 0.5, "o articulado passa de 0,5 por 10 km de rua: " + lambda);
	}

	@Test
	void aBuscaAchaOArticuladoQueOMundoPoe() {
		// a câmera (o /dd veiculos4c ir onibus_articulado: Busca4C2) acha o articulado perto da metrópole do meio do mundo 11, e o alvo é a caixa
		// da frente que o mundo põe: na lista do chunk do meio dela (a conta do Busca4C2Test, só para esta coisa), com a de trás no chunk dela
		Rodovias r = ComposicoesTest.mundo(11);
		Povoado m = Busca4C2Test.metropole(r);
		List<Busca4C2.Achado> l = Busca4C2.achados(r, null, "onibus_articulado", m.x(), m.z(), 1500);
		System.out.printf(Locale.ROOT, "[medida] a busca do articulado a até 1.500 blocos da metrópole (%d, %d): %d%n", m.x(), m.z(), l.size());
		assertTrue(!l.isEmpty(), "a busca não acha o articulado");
		assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achados(r, null, "onibus_articulado", m.x(), m.z(), 1500)).isEmpty(),
				"a busca acha o articulado na regra de antes");
		for (Busca4C2.Achado a : l.subList(0, Math.min(4, l.size()))) {
			Carro c = a.carro();
			assertEquals(TipoDeCarro.ONIBUS_ARTICULADO, c.tipo(), a.alvo().texto());
			int cx = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
			int cz = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
			Estacionar.DeAntes da = Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.perto(r, cx, cz, cx + 15, cz + 15), false);
			assertTrue(da.carros().contains(c), a.alvo().texto() + ": fora da lista do chunk dele");
		}
	}

	@Test
	void asMedidasDaJuntaBatemComOsModelos() {
		// o articulado de 288 px: a caixa da frente (150) até o pivô (+79: a ponta dela a 4 px), a sanfona (8 à vista) e a de trás (130 de caixa,
		// o pivô em -69: a ponta dela a 4 px); a de trás tem a ficha com a sanfona (143: de -78 a +65)
		assertEquals(150, TipoDeCarro.ONIBUS_ARTICULADO.comprimento);
		assertEquals(143, TipoDeCarro.ONIBUS_ARTICULADO_TRAS.comprimento);
		assertEquals(4, Articulados.PIVO_NA_FRENTE * 16 - TipoDeCarro.ONIBUS_ARTICULADO.comprimento / 2.0, 1e-9, "a ponta da frente a 4 px do pivô");
		assertEquals(4, Articulados.PIVO_NA_TRAS * 16 - 65, 1e-9, "a ponta da de trás a 4 px do pivô");
		assertEquals(288 / 2.0 - 75, Articulados.DO_MEIO * 16, 1e-9, "o meio do articulado no meio do ônibus");
		// as duas caixas nunca mais largas que o ônibus nem fora do alcance da rua (a margem da Frota e do Estacionar)
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.ONIBUS_ARTICULADO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS}) {
			assertEquals(TipoDeCarro.ONIBUS.largura, t.largura, t + ": a largura");
			assertTrue(Math.hypot(80 / 16.0, t.largura / 32.0) < TipoDeCarro.ALCANCE_DA_RUA - 1, t + ": fora do alcance da rua");
			assertTrue(!t.categoria.daRua(), t + ": na Mistura");
		}
		// o pivô na conta do jogo (a Postura): a caixa reta de rumo 0 põe o pivô dela no eixo, atrás (+z do modelo: o -frente do mundo)
		Carro f = new Carro(TipoDeCarro.ONIBUS_ARTICULADO, 0.5, 0.5, 70, 0, 0, 0, Postura.Apoio.CHAO, 0x3E5E8E, 0xD8D2C0, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		double[] p = Articulados.ponto(f, Articulados.PIVO_NA_FRENTE);
		// rumo 0: a frente para +z (Frota.carroEm: (-sen, cos)); o pivô atrás, em -z
		assertEquals(0.5, p[0], 1e-6);
		assertEquals(0.5 - Articulados.PIVO_NA_FRENTE, p[2], 1e-6, "o pivô da caixa da frente fora do lugar da conta: " + p[2]);
	}
}
