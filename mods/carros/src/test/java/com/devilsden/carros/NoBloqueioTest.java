package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Bloqueios.Bloqueio;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS VIATURAS DOS BLOQUEIOS E OS VEÍCULOS DO PÁTIO DO PRESÍDIO (M4A3, 16/10/2026), nas metrópoles sintéticas do BloqueiosTest: as viaturas
 * de um bloqueio não se encostam (a Pegada), nenhum carro da Frota da rua encosta nelas (as reservas dos bloqueios entram na Frota), todas
 * assentadas na pista (a folga das rodas); o ônibus de presos sai com as GRADES e a pintura de presídio, dentro do pátio, em ~60% dos
 * presídios; e a ficha do ônibus tem o acessório "grades" com a chance 0 (só a pintura liga).
 */
class NoBloqueioTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};

	private static Greide terreno() {
		return new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	private static Set<Long> celulas(Carro c) {
		Set<Long> s = new HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			s.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
		}
		return s;
	}

	@Test
	void asViaturasNaoSeEncostamENenhumCarroDaRuaEncostaNelas() {
		int planejadas = 0;
		int postas = 0;
		int fila = 0;
		int batidas = 0;
		int pecas = 0;
		int pecasDentro = 0;
		int foraDaPista = 0;
		for (int i = 0; i < 16; i++) {
			Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000 + (i % 7) * 3000, -3000 + (i % 5) * 2500, 380 + (i * 37) % 141, 31_000 + i * 97L);
			Greide g = terreno();
			PlantaDaMetropole p = PlantaDaMetropole.de(m, POVOADOS, g, List.of(), PESOS);
			Desgaste d = new Desgaste(POVOADOS);
			Sinalizacao s = Sinalizacao.daMetropole(p, POVOADOS, g, d, List.of());
			Bloqueios bs = Bloqueios.daMetropole(p, s, POVOADOS, g, d);
			Frota.Cidade cidade = new Frota.Cidade(m.semente(), true);
			for (Bloqueio b : bs.lista()) {
				List<Carro> carros = NoBloqueio.sortear(b, g, d, cidade);
				planejadas += b.veiculos().size();
				postas += carros.size();
				Set<Long> ocupadas = new HashSet<>();
				for (Carro c : carros) {
					Set<Long> minhas = celulas(c);
					for (long k : minhas) {
						assertTrue(ocupadas.add(k), "dois veículos do bloqueio na mesma coluna");
					}
					assertTrue(Frota.folgaDasRodas(c, b.t(), g, d) <= Frota.FOLGA_TOLERAVEL + 1e-6, "a viatura no ar: " + c);
					fila += c.tipo() != TipoDeCarro.POLICIA ? 1 : 0;
					batidas += c.tipo() == TipoDeCarro.POLICIA && c.amassado() != 0 ? 1 : 0;
					// a revisão do M4A3 (16/10/2026): o veículo fica na pista (nenhuma coluna dele em cima do canteiro da avenida nem passando
					// do meio-fio para a calçada; meia coluna de folga)
					boolean fora = false;
					double meia = b.t().via().meiaPista;
					for (long k : minhas) {
						int cx = (int) (k >> 32);
						int cz = (int) k;
						double lado = Math.abs(Povoados.posicao(b.t(), cx + 0.5, cz + 0.5).lado());
						fora |= lado > meia + 0.5 || b.t().via() == Povoados.Via.AVENIDA && lado < 1.0;
					}
					foraDaPista += fora ? 1 : 0;
				}
				// a revisão do M4A3 (16/10/2026): as peças do bloqueio dentro de um veículo dele (o deslize da Frota.naPista e o giro tiram o
				// carro um pouco do lugar do plano). O Estacionar.livre deixa o pedaço do carro tomar o lugar da peça (antes ela ficava
				// atravessando a lataria); aqui, a medida e a trava de que são poucas
				for (Sinalizacao.Bloco k : b.blocos()) {
					long chave = ((long) k.x() << 32) ^ (k.z() & 0xFFFFFFFFL);
					if (ocupadas.contains(chave)) {
						pecasDentro++;
					}
					pecas++;
				}
				// a Frota da rua, com as reservas do mobiliário e as dos bloqueios: nenhum carro em cima das viaturas
				Trecho t = b.t();
				List<double[]> reservas = new ArrayList<>(s.reservas(t));
				reservas.addAll(bs.reservas(t));
				for (Carro c : Frota.sortear(t, g, d, cidade, reservas, s.pontosDeOnibus(t))) {
					Set<Long> dele = celulas(c);
					dele.retainAll(ocupadas);
					assertTrue(dele.isEmpty(), "um carro da rua encosta no bloqueio: " + c);
				}
			}
		}
		System.out.printf("[medida] veículos dos bloqueios: %d de %d planejados (fila %d, viaturas amassadas %d)%n", postas, planejadas, fila, batidas);
		System.out.printf("[medida] peças dos bloqueios dentro de um veículo: %d de %d%n", pecasDentro, pecas);
		System.out.printf("[medida] veículos dos bloqueios com alguma coluna fora da pista (o canteiro, a calçada): %d de %d%n", foraDaPista, postas);
		assertEquals(0, foraDaPista, "veículo do bloqueio no canteiro ou na calçada");
		assertTrue(pecasDentro <= 0.02 * pecas, "muitas peças do bloqueio dentro das viaturas ou da fila: " + pecasDentro + " de " + pecas);
		assertTrue(postas >= 0.6 * planejadas, "poucos veículos assentaram: " + postas + " de " + planejadas);
	}

	@Test
	void oOnibusDePresosNoPatioDoPresidio() {
		int presidios = 0;
		int comOnibus = 0;
		int viaturas = 0;
		for (int i = 0; i < 24; i++) {
			Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000 + (i % 7) * 3000, -3000 + (i % 5) * 2500, 380 + (i * 37) % 141, 41_000 + i * 89L);
			PlantaDaMetropole p = PlantaDaMetropole.de(m, POVOADOS, terreno(), List.of(), PESOS);
			Predio pr = p.presidio();
			if (pr == null) {
				continue;
			}
			presidios++;
			List<Carro> carros = NoPresidio.sortear(pr, Arquiteto.projetar(pr, p.explosoes()), m.semente());
			int[] patio = PrediosDoPresidio.patioDosVeiculos(pr);
			boolean onibus = false;
			for (Carro c : carros) {
				assertTrue(c.x() >= patio[0] && c.x() <= patio[2] + 1 && c.z() >= patio[1] && c.z() <= patio[3] + 1, "veículo fora do pátio: " + c);
				if (c.tipo() == TipoDeCarro.ONIBUS) {
					onibus = true;
					assertTrue((c.extras() & TipoDeCarro.ONIBUS.bit("grades")) != 0, "o ônibus de presos sem as grades");
				} else {
					assertEquals(TipoDeCarro.POLICIA, c.tipo());
					viaturas++;
				}
			}
			comOnibus += onibus ? 1 : 0;
		}
		System.out.printf("[medida] presídios: %d, com o ônibus no pátio: %d, viaturas no pátio: %d%n", presidios, comOnibus, viaturas);
		assertTrue(presidios >= 5);
		assertTrue(comOnibus >= 0.3 * presidios && comOnibus <= 0.9 * presidios, "ônibus: " + comOnibus + " de " + presidios);
	}

	@Test
	void aFichaDoOnibusTemAsGradesComAChanceZero() {
		int bit = TipoDeCarro.ONIBUS.bit("grades");
		assertTrue(bit != 0, "o ônibus sem o acessório grades");
		assertEquals(0.0, TipoDeCarro.ONIBUS.chance(Integer.numberOfTrailingZeros(bit)));
		// a pintura comum nunca liga as grades; a de presídio, sempre
		SplittableRandom r = new SplittableRandom(5);
		for (int i = 0; i < 500; i++) {
			Pinturas.Pintura comum = Pinturas.de(TipoDeCarro.ONIBUS, Mistura.Lugar.RUA_METROPOLE, r.nextLong(), true, new SplittableRandom(r.nextLong()));
			assertEquals(0, comum.extras() & bit);
			Pinturas.Pintura presidio = Pinturas.presidio(TipoDeCarro.ONIBUS, r.nextLong(), new SplittableRandom(r.nextLong()));
			assertEquals(bit, presidio.extras() & bit);
		}
	}
}
