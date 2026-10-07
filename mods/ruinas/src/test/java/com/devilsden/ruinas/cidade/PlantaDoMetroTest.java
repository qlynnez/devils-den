package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Desabamento;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.PlantaDoMetro.TipoDeDesabamento;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * O metrô das metrópoles grandes (M4A1c), pela conta: quem tem, a rede debaixo das avenidas, o perfil (a cobertura, a
 * estação plana, a subida, a funda debaixo da rasa), os acessos nos lotes reservados e a variedade em muitas cidades.
 * A ordem dos chunks e o plano das colunas estão no PlanoDoMetroTest.
 */
class PlantaDoMetroTest {
	static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	static final double[] PESOS = {25, 25, 25, 25};

	/** O relevo de teste (o mesmo do PlantaDaMetropoleTest) ou um mais acidentado. */
	static Greide terreno(boolean acidentado) {
		return acidentado ? new Greide((x, z) -> 70 + (int) (22 * Math.sin(x / 130.0 + z / 210.0) + 9 * Math.cos(z / 55.0) + 5 * Math.sin(x / 37.0)))
				: new Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
	}

	static Povoado metropole(int raio, long semente) {
		return new Povoado(Povoados.Tipo.METROPOLE, 5000 + (int) (semente % 7) * 3000, -3000 + (int) (semente % 5) * 2500, raio, semente);
	}

	static PlantaDaMetropole planta(Povoado m, boolean acidentado) {
		return PlantaDaMetropole.de(m, POVOADOS, terreno(acidentado), List.of(), PESOS);
	}

	/** As cidades de teste: raios de 465 a 520, sementes diferentes. */
	private static List<PlantaDaMetropole> cidades;

	static synchronized List<PlantaDaMetropole> cidades() {
		if (cidades == null) {
			cidades = new ArrayList<>();
			for (int i = 0; i < 48; i++) {
				cidades.add(planta(metropole(465 + (i * 7) % 56, 1000 + i * 37L), i % 4 == 3));
			}
		}
		return cidades;
	}

	@Test
	void soAsMaioresTemMetro() {
		assertNull(planta(metropole(PlantaDoMetro.RAIO_MINIMO - 1, 5), false).metro(), "metrô numa metrópole pequena");
		int com = 0;
		for (PlantaDaMetropole p : cidades()) {
			if (p.metro() != null) {
				com++;
				assertFalse(p.metro().linhas().isEmpty());
			}
		}
		assertEquals(cidades().size(), com, "metrópole grande sem metrô");
		// a fração no mundo: o raio é sorteado de 380 a 520 (Povoados)
		int metropoles = 0;
		int grandes = 0;
		for (int cx = -40; cx < 40; cx++) {
			for (int cz = -40; cz < 40; cz++) {
				Povoado m = POVOADOS.metropoleDaCelula(cx, cz);
				if (m != null) {
					metropoles++;
					grandes += m.raio() >= PlantaDoMetro.RAIO_MINIMO ? 1 : 0;
				}
			}
		}
		double fracao = (double) grandes / metropoles;
		System.out.printf("[medida] metrô: %d de %d metrópoles (%.1f%%) com raio de %d ou mais%n", grandes, metropoles, 100 * fracao,
				PlantaDoMetro.RAIO_MINIMO);
		assertTrue(fracao > 0.3 && fracao < 0.45, "fração: " + fracao);
	}

	@Test
	void mesmaCidadeMesmoMetro() {
		Povoado m = metropole(505, 4242);
		PlantaDoMetro a = planta(m, false).metro();
		PlantaDoMetro b = planta(m, false).metro();
		assertNotNull(a);
		assertEquals(a.linhas().size(), b.linhas().size());
		for (int i = 0; i < a.linhas().size(); i++) {
			assertArrayEquals(a.linhas().get(i).topo(), b.linhas().get(i).topo());
			assertEquals(a.linhas().get(i).de(), b.linhas().get(i).de());
		}
		assertEquals(a.estacoes(), b.estacoes());
		assertEquals(a.desabamentos(), b.desabamentos());
		assertEquals(a.arrancados(), b.arrancados());
		assertEquals(a.acessos().size(), b.acessos().size());
		for (int i = 0; i < a.acessos().size(); i++) {
			assertArrayEquals(a.reservas().get(i), b.reservas().get(i));
		}
	}

	@Test
	void asLinhasFicamDebaixoDasAvenidasEDentroDoCirculo() {
		for (PlantaDaMetropole p : cidades()) {
			PlantaDoMetro m = p.metro();
			Povoado c = p.metropole();
			for (Linha l : m.linhas()) {
				assertEquals(0, Math.floorMod(l.k(), 3), "linha fora da avenida: " + l.k());
				assertEquals((l.norteSul() ? c.x() : c.z()) + l.k() * p.q(), l.eixo());
				for (int s : new int[] {l.de(), l.ate()}) {
					double d = c.distancia(l.x(s, 0) + 0.5, l.z(s, 0) + 0.5);
					assertTrue(d <= c.raio() - PlantaDoMetro.BORDA + 1, "a ponta passa da borda: " + d + " de " + c.raio());
				}
			}
		}
	}

	@Test
	void oTetoFicaDebaixoDoAsfaltoEOPerfilRespeitaAEstacaoEASubida() {
		int fileiras = 0;
		int estacoes = 0;
		int maisFundo = 0;
		int maisRaso = Integer.MAX_VALUE;
		for (PlantaDaMetropole p : cidades()) {
			PlantaDoMetro m = p.metro();
			for (Linha l : m.linhas()) {
				for (int s = l.de(); s <= l.ate(); s++) {
					int y = Math.floorDiv(l.topoEm(s), 16);
					int h = (int) Math.floor(l.asfaltoEm(s));
					assertEquals(0, l.topoEm(s) % 2, "o topo fora da regra de 2 px");
					Estacao e = m.estacaoEm(l.numero(), s);
					boolean mezanino = e != null && l.classe() == Classe.FUNDA && !e.baldeacao();
					int teto = mezanino ? y + 15 : y + 7;
					assertTrue(teto <= h - (mezanino ? 3 : 2), "o teto encosta no asfalto na linha " + l.numero() + ", s " + s);
					if (s > l.de()) {
						assertTrue(Math.abs(l.topoEm(s) - l.topoEm(s - 1)) <= 2, "subida maior que 1 em 8");
					}
					maisFundo = Math.max(maisFundo, h - y);
					maisRaso = Math.min(maisRaso, h - y);
					fileiras++;
				}
			}
			for (Estacao e : m.estacoes()) {
				Linha l = m.linhas().get(e.linha());
				assertEquals(0, e.topo() % 8, "a plataforma fora do meio bloco");
				for (int s = e.s() - PlantaDoMetro.MEIA_CAIXA; s <= e.s() + PlantaDoMetro.MEIA_CAIXA; s++) {
					assertEquals(e.topo(), l.topoEm(s), "a estação não é plana");
				}
				estacoes++;
			}
		}
		System.out.printf("[medida] perfil: %d fileiras, %d estações; o trilho de %d a %d blocos abaixo do asfalto%n", fileiras, estacoes, maisRaso,
				maisFundo);
	}

	@Test
	void aFundaPassaDebaixoDaRasaEABaldeacaoEncosta() {
		int cruzamentos = 0;
		int baldeacoes = 0;
		for (PlantaDaMetropole p : cidades()) {
			PlantaDoMetro m = p.metro();
			for (Linha f : m.linhas()) {
				if (f.classe() != Classe.FUNDA) {
					continue;
				}
				for (Linha r : m.linhas()) {
					if (r.classe() != Classe.RASA || r.norteSul() == f.norteSul()) {
						continue;
					}
					int sF = r.k() * p.q();
					int sR = f.k() * p.q();
					if (sF < f.de() || sF > f.ate() || sR < r.de() || sR > r.ate()) {
						continue;
					}
					cruzamentos++;
					int menor = Integer.MAX_VALUE;
					for (int s = sR - 8; s <= sR + 8; s++) {
						if (s >= r.de() && s <= r.ate()) {
							menor = Math.min(menor, Math.floorDiv(r.topoEm(s), 16));
						}
					}
					for (int s = sF - 8; s <= sF + 8; s++) {
						if (s >= f.de() && s <= f.ate()) {
							assertTrue(Math.floorDiv(f.topoEm(s), 16) + 7 <= menor - 3, "a funda bate na rasa");
						}
					}
					Estacao ef = m.estacaoEm(f.numero(), sF);
					if (ef != null && ef.s() == sF && ef.baldeacao()) {
						baldeacoes++;
						Estacao er = m.estacoes().get(ef.outra());
						assertEquals(r.numero(), er.linha());
						assertEquals(sR, er.s());
						assertEquals(Math.floorDiv(er.topo(), 16) - 10, ef.topo() / 16.0, 1e-9, "a funda não encosta na rasa");
					}
				}
			}
		}
		System.out.printf("[medida] cruzamentos: %d, %d com baldeação%n", cruzamentos, baldeacoes);
		assertTrue(cruzamentos > 10 && baldeacoes > 0, "cruzamentos " + cruzamentos + ", baldeações " + baldeacoes);
	}

	@Test
	void osAcessosFicamNosLotesReservadosENenhumPredioEncosta() {
		int acessos = 0;
		int naPraca = 0;
		int curtas = 0;
		for (PlantaDaMetropole p : cidades()) {
			PlantaDoMetro m = p.metro();
			Povoado c = p.metropole();
			List<int[]> reservas = m.reservas();
			assertEquals(reservas.size(), p.reservas().size());
			for (int i = 0; i < reservas.size(); i++) {
				int[] r = reservas.get(i);
				for (Predio pr : p.predios()) {
					assertFalse(pr.encosta(r[0], r[1], r[2], r[3], 0), "prédio no acesso: " + pr);
				}
				for (int j = i + 1; j < reservas.size(); j++) {
					int[] o = reservas.get(j);
					assertFalse(r[2] + 1 >= o[0] && r[0] - 1 <= o[2] && r[3] + 1 >= o[1] && r[1] - 1 <= o[3], "dois acessos encostados");
				}
			}
			for (Acesso a : m.acessos()) {
				Estacao e = m.estacoes().get(a.estacao());
				Linha l = m.linhas().get(a.linha());
				assertEquals(e.linha(), a.linha());
				int n = a.degraus().length;
				assertEquals(a.topoDaEscada() - (int) Math.floor(a.piso()) + 1, n, "os degraus não vão do piso ao chão");
				for (int u = 0; u <= 2; u++) {
					assertTrue(Math.abs(a.s0() + a.sentido() * u - e.s()) <= PlantaDoMetro.MEIA_CAIXA - 2, "o patamar fora da plataforma");
				}
				double piso = l.classe() == Classe.RASA ? e.plataforma() : Math.floor(e.cota()) + 10;
				assertEquals(piso, a.piso(), 1e-9);
				// desde a rotatória (07/10/2026), o acesso da praça também fica nas colunas 9 a 13: passa coberto debaixo do anel e
				// sobe fora do círculo (o patamar de cima e o totem), no canto da praça ou no lote logo depois dele
				for (int[] canto : new int[][] {{a.x0(), a.z0()}, {a.x1(), a.z0()}, {a.x0(), a.z1()}, {a.x1(), a.z1()}}) {
					assertTrue(c.distancia(canto[0] + 0.5, canto[1] + 0.5) <= c.raio() - PlantaDoMetro.LONGE_DA_BORDA, "acesso na borda");
					int lado = l.lado(canto[0], canto[1]) * a.lado();
					assertTrue(lado >= PlantaDoMetro.LADO_DO_ACESSO && lado <= PlantaDoMetro.LADO_DO_ACESSO + 4, "o lote fora das colunas 9 a 13");
				}
				int sTopo = a.s0() + a.sentido() * (a.comprimento() - 1);
				for (int j = 0; j < PlantaDoMetro.LARGURA_DO_ACESSO; j++) {
					int lj = a.lado() * (PlantaDoMetro.LADO_DO_ACESSO + j);
					assertFalse(p.rotatoria().naRoda(l.x(sTopo, lj), l.z(sTopo, lj)), "o acesso sobe dentro do círculo da rotatória: " + a);
				}
				if (a.naPraca()) {
					naPraca++;
					assertTrue(e.naPraca(), "o acesso da praça de outra estação");
					// a escada curta cabe inteira no quadrado da praça (o canto); a comprida sobe no lote logo depois dele
					boolean curta = a.comprimento() == a.degraus()[a.degraus().length - 1] + 2;
					curtas += curta ? 1 : 0;
					if (curta) {
						int q = PlantaDaMetropole.PRACA;
						assertTrue(a.x0() >= c.x() - q && a.x1() <= c.x() + q && a.z0() >= c.z() - q && a.z1() <= c.z() + q,
								"a escada curta da praça sai do quadrado: " + a);
					}
				}
				acessos++;
			}
		}
		System.out.printf("[medida] acessos: %d em %d cidades (%.1f por cidade), %d na praça (%d com a escada curta, inteira no canto)%n", acessos,
				cidades().size(), (double) acessos / cidades().size(), naPraca, curtas);
		assertTrue(acessos > cidades().size() * 6, "poucos acessos: " + acessos);
		assertTrue(naPraca >= 10, "a estação da praça sem os acessos dos cantos: " + naPraca);
	}

	@Test
	void osCanaisNaoSeRepetemEFicamNaFaixaDoMetro() {
		Set<Integer> vistos = new HashSet<>();
		for (int c : PlantaDoMetro.CANAIS) {
			assertTrue(c >= 1200 && c <= 1299, "canal fora da faixa 1200-1299: " + c);
			assertTrue(vistos.add(c), "canal repetido: " + c);
		}
	}

	@Test
	void aVariedadeEmMuitasCidades() {
		Map<String, Integer> conta = new TreeMap<>();
		int estacoes = 0;
		int acessos = 0;
		int cidadesComAfundamento = 0;
		int lotes = 0;
		int tunel = 0;
		for (PlantaDaMetropole p : cidades()) {
			PlantaDoMetro m = p.metro();
			conta.merge("linhas_" + m.linhas().size(), 1, Integer::sum);
			for (Linha l : m.linhas()) {
				conta.merge("classe_" + l.classe(), 1, Integer::sum);
				conta.merge("cor_" + l.cor(), 1, Integer::sum);
				conta.merge(l.madeira() ? "dormente_madeira" : "dormente_concreto", 1, Integer::sum);
				tunel += l.ate() - l.de() + 1;
			}
			for (Estacao e : m.estacoes()) {
				estacoes++;
				conta.merge(e.baldeacao() ? "estacao_baldeacao" : e.naPraca() ? "estacao_praca" : "estacao_comum", 1, Integer::sum);
				conta.merge(e.pilares() ? "pilares" : "vigas", 1, Integer::sum);
				conta.merge("bancos_" + e.bancos(), 1, Integer::sum);
				conta.merge("bilheteria_" + e.bilheteria(), 1, Integer::sum);
				conta.merge("catracas_" + e.catracas(), 1, Integer::sum);
				conta.merge("ponta_caida_" + (e.pontaCaida() != 0), 1, Integer::sum);
			}
			for (Acesso a : m.acessos()) {
				acessos++;
				conta.merge("cobertura_" + a.cobertura(), 1, Integer::sum);
				conta.merge("totem_" + a.totem(), 1, Integer::sum);
				conta.merge("entulhado_" + a.entulhado(), 1, Integer::sum);
				conta.merge("degraus_" + (a.degraus().length / 4 * 4), 1, Integer::sum);
			}
			boolean afundou = false;
			for (Desabamento d : m.desabamentos()) {
				conta.merge("desabamento_" + d.tipo(), 1, Integer::sum);
				afundou |= d.tipo() == TipoDeDesabamento.AFUNDAMENTO;
			}
			cidadesComAfundamento += afundou ? 1 : 0;
			conta.merge("arrancados", m.arrancados().size(), Integer::sum);
			conta.merge("azulejo_" + m.azulejo(), 1, Integer::sum);
			lotes += p.predios().size();
		}
		System.out.printf("[medida] variedade em %d cidades: %d estações (%.1f por cidade), %d acessos (%.2f por estação), %.0f blocos de "
				+ "túnel por cidade, %d com afundamento, %d prédios; %s%n", cidades().size(), estacoes, (double) estacoes / cidades().size(), acessos,
				(double) acessos / estacoes, (double) tunel / cidades().size(), cidadesComAfundamento, lotes, conta);
		for (String detalhe : new String[] {"pilares", "bancos_true", "bilheteria_true", "catracas_true", "ponta_caida_true", "cobertura_INTEIRA",
				"totem_DE_PE", "entulhado_true"}) {
			int n = conta.getOrDefault(detalhe, 0);
			assertTrue(n > 0, "nenhum " + detalhe);
		}
		for (String nunca : new String[] {"pilares", "vigas", "bancos_false", "bilheteria_false", "catracas_false", "ponta_caida_false"}) {
			assertTrue(conta.getOrDefault(nunca, 0) > 0, "o detalhe saiu em todas (ou em nenhuma): " + nunca);
		}
		assertTrue(conta.getOrDefault("linhas_1", 0) > 0 && conta.getOrDefault("linhas_2", 0) > 0, "as linhas: " + conta);
		assertTrue(conta.getOrDefault("classe_RASA", 0) > 0 && conta.getOrDefault("classe_FUNDA", 0) > 0, "as classes: " + conta);
		assertTrue(conta.getOrDefault("desabamento_CORTADO", 0) + conta.getOrDefault("desabamento_MONTE", 0) > 0, "sem desabamento");
	}

	@Test
	void oCustoDaPlantaComOMetro() {
		Povoado grande = metropole(500, 99);
		Povoado pequena = metropole(460, 99);
		long t0 = System.nanoTime();
		for (int i = 0; i < 5; i++) {
			planta(grande, false);
		}
		long t1 = System.nanoTime();
		for (int i = 0; i < 5; i++) {
			planta(pequena, false);
		}
		long t2 = System.nanoTime();
		long t3 = System.nanoTime();
		PlantaDaMetropole p = planta(grande, false);
		for (int i = 0; i < 5; i++) {
			PlantaDoMetro.de(p, POVOADOS, r -> true);
		}
		long t4 = System.nanoTime();
		System.out.printf("[medida] custo: a planta de raio 500 com o metrô em %.0f ms; a de raio 460 (sem) em %.0f ms; só o metrô (sem os lotes) "
				+ "em %.1f ms (relevo de mentira: no jogo, o chão cru das esquinas é o que pesa)%n", (t1 - t0) / 5e6, (t2 - t1) / 5e6, (t4 - t3) / 5e6);
	}
}
