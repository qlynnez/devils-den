package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS ESTAÇÕES DOS COMPARTILHADOS PELO CARROS (Compartilhados4C2, a 2ª parte da frente 4C, 12/11/2026): nas metrópoles dos mundos de teste
 * (ComposicoesTest.mundo 11 e 22), cada estação da 2R (Sinalizacao.estacoes) com as coisas dela: a presa na GARRA (o eixo da frente no lugar
 * da garra da trava inteira, a roda da frente no piso da trava e a de trás, ou a catraca, no asfalto da sarjeta: o chão de verdade), a
 * depenada, os patinetes dentro da zona (todas as colunas nela) e fora (nenhuma coluna na estação nem na zona), a largada (longe dos blocos
 * da estação); a cor da frota da estação; nada encostado em ninguém; o raro fica raro; um zero na medida é defeito. A busca do /dd acha cada
 * coisa e o alvo é o que o mundo põe (a lista do chunk). Os números vão no [medida] (o -i do gradle).
 */
class Compartilhados4C2Test {
	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
	}

	/** A cor 'c' é a da frota 'frota' num tom (±10 em cada canal: o Veiculos3C.tom)? */
	static boolean daFrota(int c, int frota) {
		for (int s = 0; s <= 16; s += 8) {
			if (Math.abs((c >> s & 0xFF) - (frota >> s & 0xFF)) > 12) {
				return false;
			}
		}
		return true;
	}

	@Test
	void asEstacoesNoMundo() {
		Map<String, Integer> n = new TreeMap<>();
		List<String> pisos = new ArrayList<>();
		for (long sal : new long[] {11, 22}) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistos = new HashSet<>();
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				PlantaDaMetropole planta = r.plantaDaMetropole(m);
				for (Trecho t : planta.ruas()) {
					if (!vistos.add(t.semente())) {
						continue;
					}
					Sinalizacao s = r.sinalizacaoDe(t);
					if (s == null || s.estacoes(t).isEmpty()) {
						continue;
					}
					List<Compartilhados4C2.Item> itens = Compartilhados4C2.daRua(r, t);
					// nada fora da regra: o mundo só chama sob a RegraDa4C2 (o Estacionar); a conta é a mesma
					List<Carro> todos = new ArrayList<>();
					for (Compartilhados4C2.Item it : itens) {
						todos.add(it.carro());
					}
					// ninguém daqui encosta em outro daqui
					for (int i = 0; i < todos.size(); i++) {
						List<Carro> resto = new ArrayList<>(todos);
						resto.remove(i);
						assertFalse(NaFrente.encostaEmAlgum(todos.get(i), resto), "duas coisas da estação encostadas: " + todos.get(i));
					}
					// nem nos de antes da calçada e da rua
					List<Carro> antes = Pecas4C2.outrosDaCalcada(r, t);
					for (Carro c : todos) {
						assertFalse(NaFrente.encostaEmAlgum(c, antes), "encostada num de antes: " + c);
					}
					for (Sinalizacao.EstacaoDeAluguel e : s.estacoes(t)) {
						n.merge("estacoes", 1, Integer::sum);
						n.merge("travas", e.travas(), Integer::sum);
						n.merge("travas_inteiras", Integer.bitCount(e.inteiras() & ((1 << e.travas()) - 1)), Integer::sum);
						Sinalizacao.Objeto o = Compartilhados4C2.objeto(s, t, e);
						assertNotNull(o, "a estação sem o Objeto da 2R");
						Set<Long> daEstacao = Compartilhados4C2.colunasDaEstacao(o);
						Set<Long> zona = Compartilhados4C2.colunasDaZona(t, e);
						int frota = Compartilhados4C2.CORES_DA_FROTA[e.cor()];
						// o piso de cada trava inteira contra o da sarjeta (a medida do que deixa a presa)
						int ux = Integer.signum(t.b().x() - t.a().x());
						int uz = Integer.signum(t.b().z() - t.a().z());
						double nx = -uz * e.lado();
						double nz = ux * e.lado();
						for (int i = 0; i < e.travas(); i++) {
							if (!e.inteira(i)) {
								continue;
							}
							int[] c = Compartilhados4C2.col(t, e.estacao() + i, e.lado(), e.coluna());
							int piso = Integer.MIN_VALUE;
							for (Sinalizacao.Bloco bl : o.blocos()) {
								if (bl.coisa() == Sinalizacao.Coisa.TRAVA && bl.x() == c[0] && bl.z() == c[1]) {
									piso = bl.y();
								}
							}
							Povoados.Posicao ps = Povoados.posicao(t, c[0] + 0.5 - nx, c[1] + 0.5 - nz);
							double sarjeta = Frota.degrau(r.greide().altura(t, Math.max(0, Math.min(t.comprimento(), ps.estacao()))));
							n.merge(String.format(Locale.ROOT, "piso_da_trava_menos_sarjeta_%+.1f", piso - sarjeta), 1, Integer::sum);
						}
						// as coisas desta estação (as do lado e das colunas dela)
						boolean comPresa = false;
						long k = Compartilhados4C2.semente(t, e);
						List<Carro> doMeioFio = Compartilhados4C2.doMeioFioPerto(r, t, e);
						for (Compartilhados4C2.Item it : itens) {
							Carro c = it.carro();
							if (!dela(t, e, c)) {
								continue;
							}
							// nem nos que param no meio-fio perto (a frente dos prédios, os bancos, os quartéis, a coleta)
							assertFalse(NaFrente.encostaEmAlgum(c, doMeioFio), "encostada num do meio-fio: " + c);
							switch (it.cena()) {
								case "presa", "depenada_sem_selim", "depenada_sem_roda", "depenada_sem_roda_e_selim" -> {
									if (!perto(t, e, c, 0, e.travas())) {
										continue;
									}
									comPresa = true;
									n.merge("presa", 1, Integer::sum);
									n.merge("presa/" + it.cena(), 1, Integer::sum);
									assertTrue(c.tipo() == TipoDeCarro.BICICLETA || c.tipo() == TipoDeCarro.BICICLETA_DEPENADA, "a presa não é bicicleta");
									assertTrue(daFrota(c.cor(), frota), "a presa fora da cor da frota da estação");
									assertTrue((c.extras() & c.tipo().bit("cesta")) != 0, "a presa sem a cesta");
									assertEquals(it.cena().equals("presa"), it.pose() == null, "a pose da depenada");
									long daTrava = conferirNaGarra(r, t, e, o, c, it, pisos);
									// nada atravessa a estação: a única coluna dela no volume é a da própria trava (a roda na garra)
									for (Pegada.Celula cel : Pegada.celulas(c)) {
										long ch = Compartilhados4C2.chave(cel.x(), cel.z());
										assertTrue(ch == daTrava || !daEstacao.contains(ch) && !zona.contains(ch), "a presa atravessa a estação: " + c);
									}
									n.merge(String.format(Locale.ROOT, "presa_arfagem_%.0f", c.inclinacao()), 1, Integer::sum);
								}
								case "na_zona", "fora_da_zona" -> {
									n.merge("patinete_" + it.cena(), 1, Integer::sum);
									assertEquals(TipoDeCarro.PATINETE, c.tipo(), "o da zona não é patinete");
									assertTrue(daFrota(c.cor(), frota), "o patinete fora da cor da frota da estação");
									for (Pegada.Celula cel : Pegada.celulas(c)) {
										long ch = Compartilhados4C2.chave(cel.x(), cel.z());
										if (it.cena().equals("na_zona")) {
											assertTrue(zona.contains(ch), "o patinete de dentro com uma coluna fora da zona");
										} else {
											assertFalse(zona.contains(ch) || daEstacao.contains(ch), "o patinete de fora na zona ou na estação");
										}
									}
									assertTrue(Pegada.temMeio(c), "o patinete sem o bloco do meio");
									n.merge("patinete_" + (c.apoio() == Postura.Apoio.DESCANSO ? "de_pe" : "deitado"), 1, Integer::sum);
								}
								case "largada" -> {
									n.merge("largada", 1, Integer::sum);
									assertEquals(TipoDeCarro.BICICLETA, c.tipo(), "a largada não é a bicicleta");
									assertTrue(daFrota(c.cor(), frota), "a largada fora da cor da frota");
									assertTrue(Math.abs(c.rolagem()) > 80, "a largada de pé");
									for (Pegada.Celula cel : Pegada.celulas(c)) {
										long ch = Compartilhados4C2.chave(cel.x(), cel.z());
										assertFalse(zona.contains(ch) || daEstacao.contains(ch), "a largada na estação");
									}
								}
								default -> throw new IllegalStateException("a cena sem conferência: " + it.cena());
							}
						}
						if (comPresa) {
							n.merge("estacoes_com_presa", 1, Integer::sum);
						}
						assertTrue(k != 0, "a semente da estação");
					}
					// a cor das coisas da estação: a da faixa da trava (a 2R: o estado | cor << 2)
					for (Sinalizacao.EstacaoDeAluguel e : s.estacoes(t)) {
						Sinalizacao.Objeto o = Compartilhados4C2.objeto(s, t, e);
						for (Sinalizacao.Bloco bl : o.blocos()) {
							if (bl.coisa() == Sinalizacao.Coisa.TRAVA) {
								assertEquals(e.cor(), bl.estado() >> 2 & 3, "a cor do contrato não é a da trava");
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as estações dos compartilhados pelo Carros: %s%n", n);
		if (!pisos.isEmpty()) {
			System.out.printf(Locale.ROOT, "[medida] as presas (o piso da trava, o da sarjeta, a arfagem): %s%n", pisos.subList(0, Math.min(12, pisos.size())));
		}
		for (String c : new String[] {"presa", "patinete_na_zona", "patinete_fora_da_zona", "largada", "patinete_de_pe", "patinete_deitado"}) {
			assertTrue(n.getOrDefault(c, 0) > 0, "nenhum " + c);
		}
		assertTrue(n.getOrDefault("presa/depenada_sem_selim", 0) + n.getOrDefault("presa/depenada_sem_roda", 0)
				+ n.getOrDefault("presa/depenada_sem_roda_e_selim", 0) > 0, "nenhuma depenada");
		// o raro fica raro: a doca com bicicleta em até 60% das estações; a largada em até 60%
		assertTrue(n.getOrDefault("estacoes_com_presa", 0) <= 0.6 * n.get("estacoes"), "a presa em mais de 60% das estações");
		assertTrue(n.getOrDefault("largada", 0) <= 0.6 * n.get("estacoes"), "a largada em mais de 60% das estações");
	}

	/** A coisa é desta estação (o mesmo lado e perto dela, ao longo da rua)? */
	private static boolean dela(Trecho t, Sinalizacao.EstacaoDeAluguel e, Carro c) {
		// as estações ficam a 60 blocos ou mais uma da outra (a 2R): a largada vai a até 10 blocos de uma ponta, com os passos da calçada
		return perto(t, e, c, -20, e.zona() - e.estacao() + e.zonaComprimento() + 20);
	}

	private static boolean perto(Trecho t, Sinalizacao.EstacaoDeAluguel e, Carro c, int de, int ate) {
		Povoados.Posicao p = Povoados.posicao(t, c.x(), c.z());
		return p != null && Math.signum(p.lado()) == e.lado() && p.estacao() >= e.estacao() + de - 1 && p.estacao() <= e.estacao() + ate + 1;
	}

	/**
	 * A presa na garra: o eixo da frente a FRENTE_DA_RODA px da face da rua do bloco de uma trava inteira da estação, no meio dele; a roda da
	 * frente no piso da trava (o eixo 5 px acima); a roda de trás (sem ela, a catraca) no asfalto da sarjeta; de frente para a calçada.
	 */
	private static long conferirNaGarra(Rodovias r, Trecho t, Sinalizacao.EstacaoDeAluguel e, Sinalizacao.Objeto o, Carro c, Compartilhados4C2.Item it,
			List<String> pisos) {
		int ux = Integer.signum(t.b().x() - t.a().x());
		int uz = Integer.signum(t.b().z() - t.a().z());
		double nx = -uz * e.lado();
		double nz = ux * e.lado();
		double[] f = Postura.matriz(c).noMundo(0, Compartilhados4C2.RAIO / 16, -Compartilhados4C2.MEIO_ENTRE_EIXOS / 16);
		double fx = c.x() + f[0];
		double fz = c.z() + f[2];
		double fy = c.chao() + f[1];
		Integer trava = null;
		for (int i = 0; i < e.travas(); i++) {
			int[] b = Compartilhados4C2.col(t, e.estacao() + i, e.lado(), e.coluna());
			double ex = b[0] + 0.5 - nx * (0.5 - Compartilhados4C2.FRENTE_DA_RODA / 16);
			double ez = b[1] + 0.5 - nz * (0.5 - Compartilhados4C2.FRENTE_DA_RODA / 16);
			if (Math.abs(fx - ex) < 1e-6 && Math.abs(fz - ez) < 1e-6) {
				trava = i;
			}
		}
		assertNotNull(trava, "a roda da frente fora da garra de toda trava da estação: " + c);
		assertTrue(e.inteira(trava), "a presa numa trava quebrada");
		int[] b = Compartilhados4C2.col(t, e.estacao() + trava, e.lado(), e.coluna());
		int piso = Integer.MIN_VALUE;
		for (Sinalizacao.Bloco bl : o.blocos()) {
			if (bl.coisa() == Sinalizacao.Coisa.TRAVA && bl.x() == b[0] && bl.z() == b[1]) {
				piso = bl.y();
			}
		}
		assertEquals(piso + Compartilhados4C2.RAIO / 16, fy, 1e-6, "a roda da frente fora do piso da trava");
		// a banda da roda (o octógono de degraus do _duas_rodas.roda: os cantos, em px do eixo, na frente e em cima) não chega no poste da trava
		// (a 6 px da face da rua) com a arfagem dela, e o círculo passa pela garra (a 8 px de alto, entre 3 e 6 px da face)
		double th = Math.toRadians(c.inclinacao());
		double alcance = -Double.MAX_VALUE;
		for (double[] k : new double[][] {{5, 2}, {5, -2}, {4, 4}, {4, -4}, {2, 5}, {2, -5}, {-2, 5}, {-2, -5}}) {
			alcance = Math.max(alcance, k[0] * Math.cos(th) - k[1] * Math.sin(th));
		}
		assertTrue(Compartilhados4C2.FRENTE_DA_RODA + alcance < 6 - 1e-6, "a roda entra no poste da trava: " + (Compartilhados4C2.FRENTE_DA_RODA + alcance));
		double naGarra = Compartilhados4C2.FRENTE_DA_RODA + Math.sqrt(25 - 9);
		assertTrue(naGarra > 3 && naGarra < 6, "a roda fora da garra");
		// a frente para a calçada
		double[] frente = Postura.matriz(c).noMundo(0, 0, -1);
		double[] zero = Postura.matriz(c).noMundo(0, 0, 0);
		double hx = frente[0] - zero[0];
		double hz = frente[2] - zero[2];
		assertTrue((hx * nx + hz * nz) / Math.hypot(hx, hz) > 0.999, "a presa não está de frente para a calçada");
		// a de trás no asfalto
		double[] tr = Postura.matriz(c).noMundo(0, Compartilhados4C2.RAIO / 16, Compartilhados4C2.MEIO_ENTRE_EIXOS / 16);
		Povoados.Posicao q = Povoados.posicao(t, c.x() + tr[0], c.z() + tr[2]);
		assertEquals(Leito.Faixa.PISTA, Leito.faixa(t.via(), Math.abs(q.lado())), "a roda de trás fora da pista");
		double sarjeta = Frota.degrau(r.greide().altura(t, Math.max(0, Math.min(t.comprimento(), q.estacao()))));
		boolean semRoda = it.cena().contains("sem_roda");
		assertEquals(sarjeta + (semRoda ? Compartilhados4C2.CATRACA : Compartilhados4C2.RAIO) / 16, c.chao() + tr[1], 1e-6, "a traseira fora do asfalto");
		assertTrue(Pegada.temMeio(c), "a presa sem o bloco do meio");
		pisos.add(String.format(Locale.ROOT, "%s %d/%.1f/%.1f", it.cena(), piso, sarjeta, c.inclinacao()));
		return Compartilhados4C2.chave(b[0], b[1]);
	}

	/** A busca do /dd (Busca4C2) acha cada coisa nas metrópoles do mundo 11 e o alvo é o da lista do chunk do meio dele. */
	@Test
	void aBuscaAchaOQueOMundoPoe() {
		Rodovias r = ComposicoesTest.mundo(11);
		Map<String, Integer> n = new TreeMap<>();
		for (String coisa : new String[] {"bicicleta_na_doca", "patinete_na_zona", "bicicleta_largada"}) {
			assertTrue(Busca4C2.COISAS.contains(coisa), "a busca sem " + coisa);
			assertEquals(Busca4C2.Alcance.DA_CIDADE, Busca4C2.alcance(coisa), coisa);
			Povoado m = Busca4C2Test.metropole(r);
			List<Busca4C2.Achado> l = List.of();
			for (int raio : Busca4C2Test.BUSCAS) {
				l = Busca4C2.achados(r, null, coisa, m.x(), m.z(), raio);
				if (!l.isEmpty()) {
					break;
				}
			}
			assertFalse(l.isEmpty(), "a busca não acha " + coisa);
			n.put(coisa, l.size());
			Carro c = l.get(0).carro();
			int x0 = Math.floorDiv((int) Math.floor(c.x()), 16) * 16;
			int z0 = Math.floorDiv((int) Math.floor(c.z()), 16) * 16;
			QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(r, x0, z0, x0 + 15, z0 + 15);
			Estacionar.DeAntes d = Estacionar.veiculosDoChunk(r, x0, z0, q, false);
			assertTrue(d.carros().contains(c), coisa + ": fora da lista do chunk dele: " + l.get(0).alvo().texto());
			if (c.tipo() == TipoDeCarro.BICICLETA_DEPENADA) {
				assertNotNull(d.poses().get(c), coisa + ": a depenada sem a pose no chunk");
			}
			// fora da regra, nada
			assertTrue(RegraDa4C2.naRegraDeAntes(() -> Busca4C2.achar(r, null, coisa, m.x(), m.z(), 24000)).isEmpty(), coisa + " na regra de antes");
		}
		System.out.printf(Locale.ROOT, "[medida] a busca das estações (o 1º achado de cada, quantos na busca): %s%n", n);
	}
}
