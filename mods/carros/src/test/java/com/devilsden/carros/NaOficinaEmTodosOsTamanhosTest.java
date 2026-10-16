package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Explosao;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * OS CARROS DA OFICINA EM TODOS OS TAMANHOS (a revisão de 17/10/2026): o NaOficinaTest sorteia de 10 a 22 de frente; a escolha dos lotes
 * aceita de 10 x 9 até 24 x 24. Em cada tamanho, nas quatro frentes, com e sem a explosão: nenhuma exceção, cada carro cabe no desenho
 * (nada sólido nas células dele, o chão inteiro) e fica dentro do lote, e toda roda solta da oficina sai deitada.
 */
class NaOficinaEmTodosOsTamanhosTest {
	@Test
	void todosOsTamanhos() {
		SplittableRandom r = new SplittableRandom(51750);
		int oficinas = 0;
		int carros = 0;
		int pecas = 0;
		for (int w = 10; w <= 24; w++) {
			for (int d = 9; d <= 24; d++) {
				for (Predio.Frente frente : Predio.Frente.values()) {
					boolean troca = frente == Predio.Frente.LESTE || frente == Predio.Frente.OESTE;
					int lx = troca ? d : w;
					int lz = troca ? w : d;
					Predio p = new Predio(Predio.Tipo.OFICINA, 6400, 9600, 6400 + lx - 1, 9600 + lz - 1, 1, 70, Predio.Estilo.REBOCO, frente,
							0.15 + 0.8 * r.nextDouble(), r.nextLong());
					List<Explosao> ex = r.nextBoolean() ? List.of()
							: List.of(new Explosao(p.x0() + r.nextDouble() * lx, 72 + 3 * r.nextDouble(), p.z0() + r.nextDouble() * lz, 3 + 5 * r.nextDouble()));
					Volume v = Arquiteto.projetar(p, ex);
					List<Carro> lista = NaOficina.sortear(p, v);
					oficinas++;
					for (Carro c : lista) {
						carros++;
						String quem = w + " x " + d + " " + frente + ": " + c;
						assertTrue(Vagas.cabe(c, p, v, List.of()), quem + " não cabe no desenho");
						assertTrue(p.contem((int) Math.floor(c.x()), (int) Math.floor(c.z())), quem + " fora do lote");
						int bx = (int) Math.floor(c.x()) - p.x0();
						int bz = (int) Math.floor(c.z()) - p.z0();
						assertTrue(!v.em(bx, 1, bz).solida(), quem + " dentro de " + v.em(bx, 1, bz));
					}
					for (JuntoDosCarros.Solta s : NaOficina.pecas(p, v, lista)) {
						pecas++;
						for (Carro l : s.lugares()) {
							if (l.tipo() == TipoDeCarro.PECA_RODA_DE_CARRO) {
								assertEquals(90, Math.abs(l.rolagem()), 1e-6, "a roda da oficina de pé: " + l);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a oficina em todos os tamanhos: %d oficinas, %d carros, %d peças candidatas, nenhuma exceção%n",
				oficinas, carros, pecas);
		assertTrue(carros > oficinas, "poucos carros: " + carros);
	}

	/**
	 * O CARRO DO MEIO-FIO da oficina (a revisão): sai da lista das peças da ficha (onde a roda podia ficar de pé) em todos os chunks que o
	 * veem, e as rodas dele (pecasDaFrente) saem deitadas e entram nos candidatos de todos os chunks em que algum lugar delas cai.
	 */
	@Test
	void oCarroDoMeioFioTemAsRodasDeitadas() {
		com.devilsden.ruinas.estrada.Rodovias mundo = ComposicoesTest.mundo(11);
		NaFrente.esquecer();
		NaOficina.esquecer();
		int conferidos = 0;
		int rodas = 0;
		for (int cx = 0; cx < 8; cx++) {
			for (int cz = 0; cz < 8; cz++) {
				com.devilsden.ruinas.povoado.Povoados.Povoado m = mundo.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				for (Predio p : mundo.plantaDaMetropole(m).predios()) {
					if (p.tipo() != Predio.Tipo.OFICINA) {
						continue;
					}
					for (Carro c : NaFrente.doPredio(mundo, p)) {
						conferidos++;
						int x0 = (int) Math.floor(c.x()) & ~15;
						int z0 = (int) Math.floor(c.z()) & ~15;
						assertTrue(!NaOficina.foraDasOficinas(mundo, x0, z0, List.of(c)).contains(c),
								"o carro do meio-fio da oficina ficou com as peças da ficha: " + c);
						for (JuntoDosCarros.Solta s : NaOficina.pecasDaFrente(p, List.of(c))) {
							rodas++;
							for (Carro l : s.lugares()) {
								assertEquals(90, Math.abs(l.rolagem()), 1e-6, "a roda do meio-fio de pé: " + l);
								int lx0 = (int) Math.floor(l.x()) & ~15;
								int lz0 = (int) Math.floor(l.z()) & ~15;
								boolean visto = NaOficina.pecasPerto(mundo, lx0, lz0).stream().anyMatch(o -> o.lugares().contains(l));
								assertTrue(visto, "o chunk do lugar da roda do meio-fio não a vê: " + l);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o meio-fio das oficinas do mundo 11: %d carros, %d rodas soltas, todas deitadas e vistas pelo chunk delas%n",
				conferidos, rodas);
		assertTrue(conferidos > 5 && rodas > 0, "poucos carros no meio-fio das oficinas: " + conferidos + ", rodas " + rodas);
	}

	/**
	 * O CUSTO por chunk do que a oficina soma ao Estacionar (o foraDasOficinas e o pecasPerto, com o alcance do meio-fio), nos 784 chunks
	 * da primeira metrópole do mundo 11 com o comércio, na segunda passada (os guardados quentes, como no jogo). Só a medida (o teto é
	 * folgado: a máquina carregada pelas outras frentes mede o dobro), ao lado do veiculosDoChunk inteiro.
	 */
	@Test
	void oCustoDaOficinaPorChunk() {
		DevilsDenCarros.esquecerOMundo();
		try {
			com.devilsden.ruinas.estrada.Rodovias mundo = ComposicoesTest.mundo(11);
			com.devilsden.ruinas.povoado.Povoados.Povoado m = null;
			for (int cx = 0; cx < 16 && m == null; cx++) {
				for (int cz = 0; cz < 16 && m == null; cz++) {
					m = mundo.povoados().metropoleDaCelula(cx, cz);
				}
			}
			double oficina = 0;
			double antes = 0;
			int chunks = 0;
			int raio = 14;
			for (int passada = 0; passada < 2; passada++) {
				for (int cx = -raio; cx < raio; cx++) {
					for (int cz = -raio; cz < raio; cz++) {
						int x0 = Math.floorDiv(m.x(), 16) * 16 + cx * 16;
						int z0 = Math.floorDiv(m.z(), 16) * 16 + cz * 16;
						long t0 = System.nanoTime();
						List<Carro> carros = Estacionar.veiculosDoChunk(mundo, x0, z0, QuedasNaMetropole.NoChunk.NADA).carros();
						long t1 = System.nanoTime();
						NaOficina.foraDasOficinas(mundo, x0, z0, carros);
						NaOficina.pecasPerto(mundo, x0, z0);
						long t2 = System.nanoTime();
						if (passada == 1) {
							antes += (t1 - t0) / 1e6;
							oficina += (t2 - t1) / 1e6;
							chunks++;
						}
					}
				}
			}
			System.out.printf(Locale.ROOT, "[medida] o custo da oficina em %d chunks da metrópole: %.3f ms por chunk, ao lado de %.3f ms do veiculosDoChunk%n",
					chunks, oficina / chunks, antes / chunks);
			assertTrue(oficina / chunks < 3, "a oficina pesa no chunk: " + oficina / chunks + " ms");
		} finally {
			DevilsDenCarros.esquecerOMundo();
		}
	}
}
