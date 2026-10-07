package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Sinalizacao.Bicicletario;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.estrada.Sinalizacao.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Os BICICLETÁRIOS (pedido do dono de 07/10/2026: "bicicletários (estruturas de ferro) nas cidades menores"): só nas
 * vilas, nunca na metrópole; em parte das vilas, não em todas, no máximo 4 por vila; cada arco na coluna de dentro da
 * calçada da própria rua, longe dos postes de luz (em pé e caídos); a ferrugem nos três graus; as reservas dos carros
 * cobrem os arcos.
 * As cidades são as do SinalizacaoTest (as 13 vilas e a metrópole de raio 460).
 */
class BicicletarioTest {
	private static final Povoados METRO_SAL = new Povoados(91, (x, z) -> false);
	private static final Povoado METRO = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 460, 777);
	private static final Trecho RODOVIA_DA_METRO = METRO_SAL.trecho(new Povoado(Povoados.Tipo.VILA, 8000, -6000, 120, 3), METRO);
	private static final Povoados VILA_SAL = new Povoados(77, (x, z) -> false);
	private static final Povoado VILA = new Povoado(Povoados.Tipo.VILA, 1000, 2000, 130, 4242);
	private static final Trecho RODOVIA_DA_VILA = VILA_SAL.trecho(new Povoado(Povoados.Tipo.VILA, -1500, 300, 100, 1), VILA);
	private static final double[] PESOS = {25, 25, 25, 25};

	private record Cidade(List<Trecho> ruas, List<Predio> predios, Sinalizacao sinais, Desgaste desgaste) {
	}

	private static Cidade vila(Povoado vila, List<Trecho> rodovias) {
		Greide g = new Greide((x, z) -> 64 + (int) (6 * Math.sin(x / 40.0) + 5 * Math.cos(z / 55.0)));
		PlantaDaVila p = PlantaDaVila.de(vila, VILA_SAL, g, rodovias, PESOS);
		Desgaste d = new Desgaste(VILA_SAL);
		return new Cidade(p.ruas(), p.predios(), Sinalizacao.daVila(p, VILA_SAL, g, d, rodovias), d);
	}

	/** As 13 vilas do SinalizacaoTest: a da rodovia e as 12 do PlantaDaVilaTest. */
	private static List<Cidade> vilas() {
		List<Cidade> vilas = new ArrayList<>();
		vilas.add(vila(VILA, List.of(RODOVIA_DA_VILA)));
		for (int i = 0; i < 12; i++) {
			vilas.add(vila(new Povoado(Povoados.Tipo.VILA, 1000 + i * 4096, 2000, 100 + i * 4, 4242 + i), List.of()));
		}
		return vilas;
	}

	private static List<Objeto> bicicletarios(Sinalizacao s) {
		return s.objetos().stream().filter(o -> o.tipo() == Tipo.BICICLETARIO).toList();
	}

	@Test
	void nenhumNaMetropole() {
		Greide g = new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
		PlantaDaMetropole p = PlantaDaMetropole.de(METRO, METRO_SAL, g, List.of(RODOVIA_DA_METRO), PESOS);
		Sinalizacao s = Sinalizacao.daMetropole(p, METRO_SAL, g, new Desgaste(METRO_SAL), List.of(RODOVIA_DA_METRO));
		int registros = 0;
		for (Trecho t : p.ruas()) {
			registros += s.bicicletarios(t).size();
		}
		System.out.printf("[medida] metrópole de raio 460: %d bicicletários (%d registros para os carros)%n", bicicletarios(s).size(), registros);
		assertEquals(0, bicicletarios(s).size(), "bicicletário na metrópole");
		assertEquals(0, registros);
	}

	@Test
	void algumasVilasTemEPoucosPorVila() {
		int total = 0;
		int comAlgum = 0;
		int maior = 0;
		Map<String, Integer> porLugar = new TreeMap<>();
		Map<String, Integer> porArcos = new TreeMap<>();
		StringBuilder porVila = new StringBuilder();
		for (Cidade c : vilas()) {
			List<Objeto> bs = bicicletarios(c.sinais());
			total += bs.size();
			comAlgum += bs.isEmpty() ? 0 : 1;
			maior = Math.max(maior, bs.size());
			porVila.append(bs.size()).append(' ');
			for (Objeto o : bs) {
				String[] partes = o.estado().split(", ");
				porLugar.merge(partes[3], 1, Integer::sum);
				porArcos.merge(partes[1], 1, Integer::sum);
			}
			assertTrue(bs.size() <= 4, "bicicletários demais numa vila: " + bs.size());
		}
		System.out.printf("[medida] 13 vilas: %d bicicletários (por vila: %s), %d vilas com algum; por lugar %s; %s%n", total, porVila.toString().trim(),
				comAlgum, porLugar, porArcos);
		assertTrue(comAlgum >= 4, "vilas com bicicletário: " + comAlgum);
		assertTrue(comAlgum < 13, "bicicletário em todas as vilas (nada com cara de padrão)");
		assertTrue(maior >= 2, "nenhuma vila com mais de um bicicletário");
	}

	@Test
	void naCalcadaDeDentroLongeDosPostes() {
		int arcos = 0;
		Map<String, Integer> porForma = new TreeMap<>();
		int[] porFerrugem = new int[4];
		for (Cidade c : vilas()) {
			for (Objeto o : bicicletarios(c.sinais())) {
				assertEquals(1, o.ruas().size());
				Trecho t = null;
				for (Trecho r : c.ruas()) {
					t = r.semente() == o.ruas().get(0) ? r : t;
				}
				assertNotNull(t, "o bicicletário fora das ruas da vila: " + o);
				int ferrugem = -1;
				for (Bloco b : o.blocos()) {
					for (Predio p : c.predios()) {
						assertFalse(p.contem(b.x(), b.z()), "bicicletário dentro de um lote (" + p.tipo() + "): " + b);
					}
					Leito l = Leito.em(c.ruas(), b.x(), b.z());
					assertNotNull(l);
					assertEquals(t.semente(), l.rua().semente(), "o arco na calçada de outra rua: " + b);
					assertEquals(Leito.Faixa.CALCADA, l.faixa(), "o arco fora da calçada: " + b);
					if (b.coisa() == Coisa.SAPATA) {
						continue;
					}
					assertEquals(Coisa.BICICLETARIO, b.coisa());
					arcos++;
					// a coluna de dentro (|lado| 4, junto do quintal), com a frente para a rua
					assertEquals(4.0, Math.abs(l.lado()), 1e-9, "o arco fora da coluna de dentro: " + b);
					int[] frente = Sinalizacao.passo(b.rumo());
					Posicao adiante = Povoados.posicao(t, b.x() + frente[0] + 0.5, b.z() + frente[1] + 0.5);
					assertEquals(3.0, Math.abs(adiante.lado()), 1e-9, "o arco de costas para a rua: " + b);
					// longe dos postes de luz do mesmo lado (Estrada.postes: a cada 20 blocos, lados alternados)
					for (long k = 0; k * Estrada.ESPACO_POSTE_RUA < t.comprimento(); k++) {
						double sk = k * Estrada.ESPACO_POSTE_RUA + Estrada.ESPACO_POSTE_RUA / 2;
						int ladoK = (k & 1) == 0 ? 1 : -1;
						if (ladoK == Math.signum(l.lado()) && sk >= 6 && sk <= t.comprimento() - 6) {
							assertTrue(Math.abs(sk - l.estacao()) >= 2, "o arco junto do poste de luz: " + b + " (poste na estação " + sk + ")");
						}
					}
					// longe das esquinas
					assertTrue(l.estacao() >= 12 && l.estacao() <= t.comprimento() - 12, "o arco na esquina: " + b);
					int forma = Sinalizacao.formaDoBicicletario(b.estado());
					int f = Sinalizacao.ferrugemDoBicicletario(b.estado());
					assertTrue(f >= 1 && f <= 3);
					assertTrue(ferrugem < 0 || ferrugem == f, "duas ferrugens no mesmo bicicletário: " + o);
					ferrugem = f;
					porForma.merge(new String[] {"inteiro", "torto", "caido"}[forma], 1, Integer::sum);
				}
				porFerrugem[ferrugem]++;
			}
		}
		System.out.printf("[medida] 13 vilas: %d arcos, por forma %s; bicicletários com ferrugem 1/2/3: %d/%d/%d%n", arcos, porForma, porFerrugem[1],
				porFerrugem[2], porFerrugem[3]);
		assertTrue(porForma.getOrDefault("inteiro", 0) > arcos / 2, "arcos inteiros: " + porForma);
	}

	/**
	 * Longe do poste de luz CAÍDO (⛑ 07/10/2026, a revisão): ele deita na mesma coluna do arco, nas 4 estações depois
	 * do pé (Estrada.poste: a sorte do canal 31 entre 0,6 e 0,8). Nenhum arco nelas, nem a um bloco delas. São muitas
	 * vilas: o conflito era de 3,8% dos bicicletários.
	 */
	@Test
	void longeDoPosteCaido() {
		List<Cidade> cidades = new ArrayList<>(vilas());
		for (int i = 0; i < 150; i++) {
			cidades.add(vila(new Povoado(Povoados.Tipo.VILA, -30000 + i * 4096, -9000 - (i % 7) * 4096, 100 + (i % 12) * 4, 7100 + i), List.of()));
		}
		int bicicletarios = 0;
		int arcos = 0;
		int vizinhos = 0;
		for (Cidade c : cidades) {
			for (Objeto o : bicicletarios(c.sinais())) {
				bicicletarios++;
				Trecho t = null;
				for (Trecho r : c.ruas()) {
					t = r.semente() == o.ruas().get(0) ? r : t;
				}
				boolean perto = false;
				for (Bloco b : o.blocos()) {
					if (b.coisa() != Coisa.BICICLETARIO) {
						continue;
					}
					arcos++;
					Posicao p = Povoados.posicao(t, b.x() + 0.5, b.z() + 0.5);
					double s = Math.round(p.estacao());
					for (long k = 0; k * Estrada.ESPACO_POSTE_RUA < t.comprimento(); k++) {
						double sk = k * Estrada.ESPACO_POSTE_RUA + Estrada.ESPACO_POSTE_RUA / 2;
						int ladoK = (k & 1) == 0 ? 1 : -1;
						double sorte = c.desgaste().dado(t.semente(), k, 31);
						if (ladoK != Math.signum(p.lado()) || sk < 6 || sk > t.comprimento() - 6 || sorte < 0.6 || sorte >= 0.8) {
							continue;
						}
						assertFalse(s >= sk && s <= sk + 5, "o arco em cima do poste caído (ou a um bloco dele): " + b + " (poste na estação " + sk + ")");
						perto |= s >= sk - 8 && s <= sk + 13;
					}
				}
				vizinhos += perto ? 1 : 0;
			}
		}
		System.out.printf("[medida] %d vilas: %d bicicletários, %d arcos, nenhum em cima de um poste caído; %d bicicletários a menos de 8 blocos de um%n",
				cidades.size(), bicicletarios, arcos, vizinhos);
		assertTrue(bicicletarios >= 100, "bicicletários: " + bicicletarios);
	}

	@Test
	void aFerrugemNosTresGraus() {
		// as 13 vilas dão poucos bicicletários para medir a distribuição: mais 40 vilas, em outros lugares
		List<Cidade> cidades = new ArrayList<>(vilas());
		for (int i = 0; i < 40; i++) {
			cidades.add(vila(new Povoado(Povoados.Tipo.VILA, -30000 + i * 4096, 9000, 100 + (i % 12) * 4, 9100 + i), List.of()));
		}
		int[] porFerrugem = new int[4];
		int total = 0;
		for (Cidade c : cidades) {
			for (Objeto o : bicicletarios(c.sinais())) {
				Bloco arco = o.blocos().stream().filter(b -> b.coisa() == Coisa.BICICLETARIO).findFirst().orElseThrow();
				porFerrugem[Sinalizacao.ferrugemDoBicicletario(arco.estado())]++;
				total++;
			}
		}
		System.out.printf("[medida] 53 vilas: %d bicicletários; ferrugem pouca/média/muita: %d/%d/%d (a dos veículos: 35/40/25%%)%n", total, porFerrugem[1],
				porFerrugem[2], porFerrugem[3]);
		assertTrue(total >= 30, "bicicletários nas 53 vilas: " + total);
		for (int g = 1; g <= 3; g++) {
			assertTrue(porFerrugem[g] >= total / 10, "a ferrugem " + g + " quase não aparece: " + porFerrugem[g] + " de " + total);
		}
	}

	@Test
	void osRegistrosEAsReservasDosCarros() {
		int registros = 0;
		for (Cidade c : vilas()) {
			Map<Long, Trecho> porSemente = new TreeMap<>();
			c.ruas().forEach(t -> porSemente.put(t.semente(), t));
			for (Objeto o : bicicletarios(c.sinais())) {
				Trecho t = porSemente.get(o.ruas().get(0));
				// o registro do trecho tem os mesmos arcos
				Bicicletario achado = null;
				for (Bicicletario b : c.sinais().bicicletarios(t)) {
					Posicao p = Povoados.posicao(t, o.x() + 0.5, o.z() + 0.5);
					if (Math.signum(p.lado()) == b.lado() && p.estacao() >= b.estacao() - 0.01 && p.estacao() <= b.estacao() + b.comprimento() - 0.99) {
						achado = b;
					}
				}
				assertNotNull(achado, "o bicicletário sem o registro para os carros: " + o);
				assertEquals(4, achado.coluna());
				int arcos = 0;
				int inteiros = 0;
				for (Bloco b : o.blocos()) {
					if (b.coisa() != Coisa.BICICLETARIO) {
						continue;
					}
					arcos++;
					Posicao p = Povoados.posicao(t, b.x() + 0.5, b.z() + 0.5);
					int i = (int) Math.round(p.estacao()) - achado.estacao();
					assertEquals(Sinalizacao.formaDoBicicletario(b.estado()) == Sinalizacao.BICICLETARIO_INTEIRO, achado.inteiro(i), "o arco " + i + " de " + o);
					inteiros += achado.inteiro(i) ? 1 : 0;
					// a reserva dos carros cobre o arco
					boolean coberto = false;
					for (double[] r : c.sinais().reservas(t)) {
						coberto |= p.estacao() - 0.5 >= r[0] - 1e-9 && p.estacao() + 0.5 <= r[1] + 1e-9 && p.lado() - 0.5 >= r[2] - 1e-9
								&& p.lado() + 0.5 <= r[3] + 1e-9;
					}
					assertTrue(coberto, "o arco sem a reserva dos carros: " + b);
				}
				assertEquals(achado.comprimento(), arcos);
				assertEquals(Integer.bitCount(achado.inteiros()), inteiros);
				registros++;
			}
		}
		System.out.printf("[medida] 13 vilas: %d bicicletários registrados para os carros, todos com a reserva%n", registros);
		assertTrue(registros > 0);
	}

	@Test
	void mesmaVilaMesmosBicicletarios() {
		List<Objeto> a = bicicletarios(vila(VILA, List.of(RODOVIA_DA_VILA)).sinais());
		List<Objeto> b = bicicletarios(vila(VILA, List.of(RODOVIA_DA_VILA)).sinais());
		assertEquals(a, b);
	}
}
