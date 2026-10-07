package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Material;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Plano;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O plano do metrô no chunk (M4A1c): a ordem dos chunks não muda nada, nada sobe à superfície fora dos acessos e dos
 * afundamentos, nenhum prédio é cavado, a passagem do acesso chega na plataforma, e as contagens de uma cidade.
 */
class PlanoDoMetroTest {
	private static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	private static final double[] PESOS = {25, 25, 25, 25};

	private static PlantaDaMetropole planta(int raio, long semente) {
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, raio, semente);
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		return PlantaDaMetropole.de(m, POVOADOS, g, List.of(), PESOS);
	}

	/** Os chunks (os cantos) que o metrô da cidade toca. */
	private static List<int[]> chunks(PlantaDaMetropole p) {
		Povoado c = p.metropole();
		List<int[]> lista = new ArrayList<>();
		int r = c.raio();
		for (int cx = Math.floorDiv(c.x() - r, 16); cx <= Math.floorDiv(c.x() + r, 16); cx++) {
			for (int cz = Math.floorDiv(c.z() - r, 16); cz <= Math.floorDiv(c.z() + r, 16); cz++) {
				if (p.metro().encosta(cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15)) {
					lista.add(new int[] {cx * 16, cz * 16});
				}
			}
		}
		return lista;
	}

	private static String texto(Plano plano) {
		StringBuilder b = new StringBuilder();
		for (Coluna c : plano.colunas()) {
			b.append(c.x()).append(',').append(c.z()).append('|').append(c.fundo()).append(':');
			for (Faixa f : c.faixas()) {
				b.append(f.y0()).append('-').append(f.y1()).append(f.material()).append(f.v()).append(';');
			}
			b.append('\n');
		}
		return b.toString();
	}

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		PlantaDaMetropole a = planta(510, 31337);
		assertNotNull(a.metro());
		List<int[]> ordem = chunks(a);
		Map<String, String> primeira = new TreeMap<>();
		for (int[] c : ordem) {
			primeira.put(c[0] + "," + c[1], texto(PlanoDoMetro.doChunk(a.metro(), c[0], c[1])));
		}
		// uma instância nova (outro greide, a planta refeita), os chunks embaralhados
		PlantaDaMetropole b = planta(510, 31337);
		List<int[]> embaralhada = new ArrayList<>(ordem);
		Collections.shuffle(embaralhada, new Random(5));
		int colunas = 0;
		for (int[] c : embaralhada) {
			Plano plano = PlanoDoMetro.doChunk(b.metro(), c[0], c[1]);
			assertEquals(primeira.get(c[0] + "," + c[1]), texto(plano), "o chunk " + c[0] + "," + c[1] + " mudou");
			colunas += plano.colunas().size();
			for (Coluna col : plano.colunas()) {
				assertTrue(col.x() >= c[0] && col.x() <= c[0] + 15 && col.z() >= c[1] && col.z() <= c[1] + 15, "coluna fora do chunk");
			}
		}
		System.out.printf("[medida] a ordem dos chunks: %d chunks embaralhados numa instância nova, %d colunas iguais%n", ordem.size(), colunas);
	}

	@Test
	void naSuperficieSoOsAcessosEOsAfundamentosENenhumPredioCavado() {
		int cidades = 0;
		Map<String, Integer> materiais = new TreeMap<>();
		long blocos = 0;
		long nanos = 0;
		int chunks = 0;
		int abertas = 0;
		long maisNumChunk = 0;
		for (int i = 0; i < 6; i++) {
			PlantaDaMetropole p = planta(470 + i * 9, 500 + i * 13L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			cidades++;
			List<int[]> livres = new ArrayList<>(m.reservas());
			livres.addAll(m.afundamentos());
			for (int[] c : chunks(p)) {
				long t = System.nanoTime();
				Plano plano = PlanoDoMetro.doChunk(m, c[0], c[1]);
				nanos += System.nanoTime() - t;
				chunks++;
				long noChunk = 0;
				for (Coluna col : plano.colunas()) {
					for (Faixa f : col.faixas()) {
						noChunk += f.y1() - f.y0() + 1;
					}
				}
				maisNumChunk = Math.max(maisNumChunk, noChunk);
				for (Coluna col : plano.colunas()) {
					int superficie = p.chaoDaPlanta(col.x(), col.z()) - 1;
					boolean livre = false;
					for (int[] r : livres) {
						livre |= col.x() >= r[0] && col.x() <= r[2] && col.z() >= r[1] && col.z() <= r[3];
					}
					for (Predio pr : p.predios()) {
						if (pr.tipo() != Predio.Tipo.PRACA && pr.contem(col.x(), col.z())) {
							fail("o metrô cava o prédio " + pr + " em " + col.x() + "," + col.z());
						}
					}
					boolean praca = Math.abs(col.x() - p.metropole().x()) <= PlantaDaMetropole.PRACA
							&& Math.abs(col.z() - p.metropole().z()) <= PlantaDaMetropole.PRACA;
					for (Faixa f : col.faixas()) {
						blocos += f.y1() - f.y0() + 1;
						materiais.merge(f.material().name(), f.y1() - f.y0() + 1, Integer::sum);
						if (f.material() == Material.LIMPAR_ACIMA || f.material() == Material.AR && f.y1() >= superficie) {
							if (!livre) {
								fail("o metrô abre o chão fora dos acessos e dos afundamentos em " + col.x() + "," + col.z() + " (" + f + ")");
							}
							abertas++;
						}
						if (!livre && !praca && f.y1() >= superficie) {
							fail("o metrô sobe à superfície em " + col.x() + "," + col.z() + ": " + f + " (chão " + superficie + ")");
						}
					}
				}
			}
		}
		System.out.printf("[medida] o plano: %d cidades, %d chunks, %d faixas abertas ao céu, %d blocos (%.0f por chunk, no máximo %d), %.2f ms "
				+ "por chunk; %s%n", cidades, chunks, abertas, blocos, (double) blocos / chunks, maisNumChunk, nanos / 1e6 / chunks, materiais);
		assertTrue(cidades >= 5);
	}

	@Test
	void aPassagemDoAcessoChegaNaPlataformaOuNoMezanino() {
		int conferidos = 0;
		for (int i = 0; i < 6; i++) {
			PlantaDaMetropole p = planta(480 + i * 7, 900 + i * 11L);
			PlantaDoMetro m = p.metro();
			if (m == null) {
				continue;
			}
			for (Acesso a : m.acessos()) {
				Linha l = m.linhas().get(a.linha());
				Estacao e = m.estacoes().get(a.estacao());
				if (a.entulhado() || e.pontaCaida() != 0) {
					continue;   // a escada entulhada e a ponta da estação que caiu fecham a passagem de propósito
				}
				int f = (int) Math.floor(a.piso());
				// as colunas de baixo do acesso (o patamar e, na avenida, a passagem pela parede) e a de dentro da estação têm ar
				// do piso até 2 acima; o degrau de cima fica no chão
				// a coluna 7 é a plataforma da rasa e o mezanino da funda
				int dentro = 7;
				for (int u = 0; u <= 2; u++) {
					int s = a.s0() + a.sentido() * u;
					for (int lado : a.naPraca() ? new int[] {a.ladoDe() + 2} : new int[] {dentro, 8, 9, 11}) {
						int x = l.x(s, lado * a.lado());
						int z = l.z(s, lado * a.lado());
						Plano plano = PlanoDoMetro.doChunk(m, Math.floorDiv(x, 16) * 16, Math.floorDiv(z, 16) * 16);
						boolean ar = false;
						for (Coluna c : plano.colunas()) {
							if (c.x() == x && c.z() == z) {
								ar = arEntre(c, f + 1, f + 2);
							}
						}
						assertTrue(ar, "sem passagem no acesso da estação " + e.s() + " (linha " + l.numero() + ") em u " + u + ", lado " + lado);
						conferidos++;
					}
				}
			}
		}
		System.out.printf("[medida] as passagens dos acessos: %d colunas conferidas, todas com ar do piso até 2 acima%n", conferidos);
		assertTrue(conferidos > 100);
	}

	/** Na coluna, depois de todas as faixas, de y0 a y1 fica ar? */
	private static boolean arEntre(Coluna c, int y0, int y1) {
		for (int y = y0; y <= y1; y++) {
			Material ultimo = null;
			for (Faixa f : c.faixas()) {
				if (y >= f.y0() && y <= f.y1()) {
					ultimo = f.material();
				}
			}
			if (ultimo != Material.AR) {
				return false;
			}
		}
		return true;
	}
}
