package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.presidio.PlantaDoPresidio;

/**
 * OS VEÍCULOS DO PRESÍDIO FORA DA CIDADE (16/10/2026): em 80 presídios sintéticos (as quatro frentes), o ÔNIBUS DE PRESOS sai com as GRADES
 * dentro do pátio, em ~60% deles; as VIATURAS DO BLOQUEIO da esplanada ficam na pista (o asfalto do desenho), atravessadas; os CARROS DOS
 * VISITANTES, no estacionamento; nenhum par na mesma coluna, nenhum em cima de algo do desenho nem de uma peça do bloqueio (o cone, o
 * cavalete, a barreira: a revisão, 16/10/2026). E no mundo de teste 11 (o Rodovias inteiro):
 * o plantasPerto entrega o presídio fora da cidade, e o veiculosDoChunk do Estacionar põe as viaturas do bloqueio no chunk delas.
 */
class NoPresidioTest {
	private static Predio presidio(SplittableRandom r, Frente frente, double estado) {
		int w = PrediosDoPresidio.largura(34 + 2 * r.nextInt(9));
		int d = PrediosDoPresidio.fundo(38 + 2 * r.nextInt(8));
		boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
		int lx = troca ? d : w;
		int lz = troca ? w : d;
		return new Predio(Predio.Tipo.PRESIDIO, 3000, -2000, 3000 + lx - 1, -2000 + lz - 1, 2 + r.nextInt(2), 70, Estilo.CONCRETO, frente, estado,
				r.nextLong());
	}

	@Test
	void oOnibusAsViaturasDoBloqueioEOsCarrosDosVisitantes() {
		SplittableRandom r = new SplittableRandom(1709);
		int n = 80;
		int comOnibus = 0;
		int viaturasDoPatio = 0;
		int viaturasDoBloqueio = 0;
		int planejadas = 0;
		int visitantes = 0;
		for (int i = 0; i < n; i++) {
			Predio p = presidio(r, Frente.values()[i % 4], 0.3 + 0.6 * r.nextDouble());
			Volume v = Arquiteto.projetar(p, List.of());
			List<Carro> carros = NoPresidio.sortear(p, v, 77_000 + i);
			int[] patio = PrediosDoPresidio.patioDosVeiculos(p);
			PrediosDoPresidio.Bloqueio b = PrediosDoPresidio.bloqueio(p);
			planejadas += b.viaturas().size();
			// as colunas das peças do bloqueio (os cones, os cavaletes, a barreira): nenhum veículo em cima delas (a revisão, 16/10/2026)
			Set<Long> pecas = new HashSet<>();
			for (com.devilsden.ruinas.estrada.Sinalizacao.Bloco k : b.pecas()) {
				pecas.add(((long) k.x() << 32) ^ (k.z() & 0xFFFFFFFFL));
			}
			Set<Long> ocupadas = new HashSet<>();
			boolean onibus = false;
			for (Carro c : carros) {
				Set<Long> minhas = new HashSet<>();
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					minhas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
					assertTrue(p.contem(cel.x(), cel.z()), "um veículo do presídio fora do lote: " + c);
					assertTrue(!pecas.contains(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL)), "um veículo em cima de uma peça do bloqueio: " + c);
				}
				for (long k : minhas) {
					assertTrue(ocupadas.add(k), "dois veículos do presídio na mesma coluna");
				}
				boolean noPatio = c.x() >= patio[0] && c.x() <= patio[2] + 1 && c.z() >= patio[1] && c.z() <= patio[3] + 1;
				if (c.tipo() == TipoDeCarro.ONIBUS) {
					onibus = true;
					assertTrue(noPatio, "o ônibus fora do pátio: " + c);
					assertTrue((c.extras() & TipoDeCarro.ONIBUS.bit("grades")) != 0, "o ônibus de presos sem as grades");
				} else if (c.tipo() == TipoDeCarro.POLICIA) {
					if (noPatio) {
						viaturasDoPatio++;
					} else {
						viaturasDoBloqueio++;
						boolean doPlano = false;
						for (PrediosDoPresidio.Veiculo q : b.viaturas()) {
							doPlano |= Math.abs(q.x() - c.x()) < 1e-6 && Math.abs(q.z() - c.z()) < 1e-6;
						}
						assertTrue(doPlano, "uma viatura fora do pátio e fora do bloqueio: " + c);
					}
				} else {
					visitantes++;
					boolean doPlano = false;
					for (PrediosDoPresidio.Veiculo q : PrediosDoPresidio.estacionados(p)) {
						doPlano |= Math.abs(q.x() - c.x()) < 1e-6 && Math.abs(q.z() - c.z()) < 1e-6;
					}
					assertTrue(doPlano, "um carro comum fora do estacionamento: " + c);
				}
			}
			comOnibus += onibus ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] %d presídios: com o ônibus no pátio %d, viaturas no pátio %d, viaturas do bloqueio %d de %d planejadas, "
				+ "carros dos visitantes %d%n", n, comOnibus, viaturasDoPatio, viaturasDoBloqueio, planejadas, visitantes);
		assertTrue(comOnibus >= 0.3 * n && comOnibus <= 0.9 * n, "ônibus: " + comOnibus + " de " + n);
		assertTrue(viaturasDoBloqueio >= 0.85 * planejadas, "as viaturas do bloqueio não couberam: " + viaturasDoBloqueio + " de " + planejadas);
		assertTrue(visitantes > 0.15 * 6 * n, "poucos carros no estacionamento: " + visitantes);
	}

	@Test
	void noMundoOPresidioForaDaCidadeTemOsVeiculosNoChunk() {
		Rodovias rodovias = ComposicoesTest.mundo(11);
		int conferidos = 0;
		int postos = 0;
		List<com.devilsden.ruinas.povoado.Povoados.Povoado> metropoles = new java.util.ArrayList<>();
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				com.devilsden.ruinas.povoado.Povoados.Povoado m = rodovias.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					metropoles.add(m);
				}
			}
		}
		for (com.devilsden.ruinas.povoado.Povoados.Povoado m : metropoles) {
			PlantaDoPresidio planta = rodovias.presidios().planta(m);
			if (planta == null) {
				continue;
			}
			Predio p = planta.predio();
			// fora da cidade: o lote inteiro fora do círculo
			assertTrue(planta.sitio().distanciaAoNucleo(m.x() + 0.5, m.z() + 0.5) > m.raio(), "o presídio dentro da cidade");
			List<Carro> carros = NoPresidio.doPredio(planta, p, () -> rodovias.volume(p, planta.explosoes()));
			PrediosDoPresidio.Veiculo q = PrediosDoPresidio.bloqueio(p).viaturas().get(0);
			int x0 = Math.floorDiv((int) Math.floor(q.x()), 16) * 16;
			int z0 = Math.floorDiv((int) Math.floor(q.z()), 16) * 16;
			// ⛑ 06/11/2026 (a frente 4C): na regra de antes da 4C (a viatura do bloqueio ganha no chunk os acessórios dela, a troca no lugar do
			// Viaturas4C: o mesmo lugar e a mesma semente, outros extras; a prova é o Frente4CTest)
			List<Carro> doChunk = RegraDa4C.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(rodovias, x0, z0, QuedasNaMetropole.NoChunk.NADA).carros());
			boolean achou = false;
			for (Carro c : carros) {
				if (Math.abs(c.x() - q.x()) < 1e-6 && Math.abs(c.z() - q.z()) < 1e-6) {
					achou = doChunk.contains(c);
					assertEquals(TipoDeCarro.POLICIA, c.tipo());
				}
			}
			postos += achou ? 1 : 0;
			conferidos++;
			if (conferidos >= 6) {
				break;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] no mundo 11: %d presídios fora da cidade conferidos, a primeira viatura do bloqueio no chunk dela em %d%n",
				conferidos, postos);
		assertTrue(conferidos >= 3);
		assertTrue(postos >= conferidos - 1, "a viatura do bloqueio não chegou no chunk: " + postos + " de " + conferidos);
	}
}
