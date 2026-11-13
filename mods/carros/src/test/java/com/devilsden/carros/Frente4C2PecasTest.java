package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS PEÇAS DA 2ª PARTE DA FRENTE 4C (a onda 4, 10/11/2026; Pecas4C2), cada uma medida nos mundos de teste (ComposicoesTest.mundo 11 e 22): o
 * mínimo do que a define (um zero na medida é defeito), o raro fica raro (até 60% dos lugares) e a conta de cada uma (a porta atrás do camburão, a
 * pilha na calçada da metrópole, o patinete nos patamares, a van com o armário). As peças soltas (a porta e o patinete do metrô) também no chão de
 * mentira (o plano, e o metrô só com os pisos da base 10): o mundo de verdade decide no Estacionar (o ChaoDoMundo). Os números vão no [medida].
 */
class Frente4C2PecasTest {
	static final long[] MUNDOS = {11, 22};

	@BeforeAll
	static void esquecer() {
		DevilsDenCarros.esquecerOMundo();
		Pecas4C2.esquecer();
	}

	@AfterAll
	static void soltar() {
		DevilsDenCarros.esquecerOMundo();
		Pecas4C2.esquecer();
	}

	/** A chave do chunk de (x, z). */
	private static long chunk(double x, double z) {
		return ((long) (Math.floorDiv((int) Math.floor(x), 16)) << 32) ^ (Math.floorDiv((int) Math.floor(z), 16) & 0xFFFFFFFFL);
	}

	/** As peças postas pelo JuntoDosCarros.noChunk nos chunks dos lugares delas, no chão 'chao'. */
	private static List<Carro> pecasPostas(List<JuntoDosCarros.Solta> soltas, List<Carro> veiculos, JuntoDosCarros.Chao chao) {
		Set<Long> chunks = new LinkedHashSet<>();
		for (JuntoDosCarros.Solta s : soltas) {
			for (Carro p : s.lugares()) {
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						chunks.add(chunk(p.x() + dx, p.z() + dz));
					}
				}
			}
		}
		List<Carro> postas = new ArrayList<>();
		for (long k : chunks) {
			int x0 = (int) (k >> 32) * 16;
			int z0 = (int) k * 16;
			postas.addAll(JuntoDosCarros.noChunk(soltas, veiculos, x0, z0, chao));
		}
		return postas;
	}

	// ============================================================================================ a porta do xadrez
	@Test
	void aPortaDoXadrezArrancadaFicaNoChaoAtrasDoCamburao() {
		Map<String, Integer> n = new TreeMap<>();
		Carro exemplo = null;
		Rodovias doExemplo = null;
		for (long sal : MUNDOS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistos = new HashSet<>();
			List<Carro> camburoes = new ArrayList<>();
			for (Povoado m : Frente4C2Test.cidades(r)) {
				int a = m.raio() + 200;
				for (Bloqueios.Bloqueio b : r.bloqueiosDasCidadesPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 24)) {
					if (vistos.add(b.t().semente() ^ Double.doubleToLongBits(b.estacao()))) {
						camburoes.addAll(Camburoes.doBloqueio(r, b));
					}
				}
				for (Planta pl : r.plantasPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					for (Predio p : pl.predios()) {
						if (!vistos.add(p.semente())) {
							continue;
						}
						if (p.tipo() == Predio.Tipo.DELEGACIA) {
							camburoes.addAll(Camburoes.daFrente(r, p, NaFrente.doPredio(r, p)));
							camburoes.addAll(NoPatioDaDelegacia.doPredio(r, pl, p).veiculos());
						} else if (p.tipo() == Predio.Tipo.PRESIDIO) {
							Supplier<Volume> desenho = () -> r.volume(p, pl.explosoes());
							camburoes.addAll(Camburoes.doPresidio(r, pl, p, desenho, NoPresidio.doPredio(pl, p, desenho)));
						}
					}
				}
			}
			for (Carro c : camburoes) {
				if (!Camburoes.camburao(c)) {
					continue;
				}
				n.merge("camburoes", 1, Integer::sum);
				if (!Pecas4C2.semPorta(c)) {
					continue;
				}
				n.merge("sem_porta", 1, Integer::sum);
				JuntoDosCarros.Solta s = Pecas4C2.portaDoXadrez(c);
				assertEquals(6, s.lugares().size(), "os lugares da porta");
				// a direção de trás do camburão no chão, a mesma da conta
				double[] f = Postura.matriz(c).noMundo(0, 0, 1);
				double[] o = Postura.matriz(c).noMundo(0, 0, 0);
				double tx = f[0] - o[0];
				double tz = f[2] - o[2];
				double nn = Math.hypot(tx, tz);
				tx /= nn;
				tz /= nn;
				double traseira = c.tipo().comprimento / 32.0 + TipoDeCarro.PECA_PORTA_DO_XADREZ.comprimento / 32.0;
				for (Carro p : s.lugares()) {
					assertEquals(TipoDeCarro.PECA_PORTA_DO_XADREZ, p.tipo(), "a peça da porta");
					assertEquals(c.cor(), p.cor(), "a porta na cor do camburão");
					double dx = p.x() - c.x();
					double dz = p.z() - c.z();
					double atras = dx * tx + dz * tz - traseira;
					double lado = -dx * tz + dz * tx;
					// a beira de perto a 1 a 3 blocos da traseira (o empurrão da coluna do meio: até 0,2)
					assertTrue(atras >= 1 - 0.2 && atras <= 3 + 0.2, "a porta fora de 1 a 3 blocos atrás: " + atras);
					assertTrue(Math.abs(lado) <= 1.2, "a porta longe do eixo do camburão: " + lado);
					assertTrue(Math.abs(((p.rumo() - c.rumo()) % 360 + 540) % 360 - 180) <= 30 + 5 * 11 + 1, "a porta virada: " + p.rumo() + " " + c.rumo());
				}
				// no chão plano (o do camburão), a porta fica num lugar só
				double chao = c.chao();
				JuntoDosCarros.Chao plano = new JuntoDosCarros.Chao() {
					@Override
					public double topo(int bx, int bz, double perto) {
						return chao;
					}

					@Override
					public boolean livre(int x, int y, int z) {
						return true;
					}
				};
				List<Carro> postas = pecasPostas(List.of(s), List.of(c), plano);
				assertTrue(postas.size() <= 1, "a porta posta duas vezes");
				if (!postas.isEmpty()) {
					n.merge("porta_no_chao", 1, Integer::sum);
					if (exemplo == null) {
						exemplo = c;
						doExemplo = r;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a porta do xadrez: %s%n", n);
		assertTrue(n.getOrDefault("porta_no_chao", 0) > 0, "nenhuma porta no chão: " + n);
		assertTrue(n.get("sem_porta") <= 0.6 * n.get("camburoes"), "a porta arrancada em mais de 60% dos camburões");
		// o gancho: na regra de antes, nenhuma porta (o Estacionar só chama o Pecas4C2 com a RegraDa4C2)
		final Carro ex = exemplo;
		final Rodovias rr = doExemplo;
		assertFalse(Pecas4C2.pecasSoltas(rr, (int) Math.floor(ex.x()) & ~15, (int) Math.floor(ex.z()) & ~15, List.of(ex)).isEmpty(), "o gancho sem a porta");
	}

	// ============================================================================================ a pilha de patinetes
	@Test
	void aPilhaDePatinetesNaCalcadaDaMetropole() {
		Map<String, Integer> n = new TreeMap<>();
		double blocosDaMetropole = 0;
		Carro exemplo = null;
		Rodovias doExemplo = null;
		for (long sal : MUNDOS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> trechos = new HashSet<>();
			for (Povoado m : Frente4C2Test.cidades(r)) {
				int a = m.raio() + 40;
				for (Trecho t : r.trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a)) {
					if (!t.rua() || !trechos.add(t.semente())) {
						continue;
					}
					Frota.Cidade cidade = Frota.cidade(r, t);
					boolean daMetropole = cidade != null && cidade.metropole();
					if (daMetropole) {
						blocosDaMetropole += t.comprimento();
					}
					for (Carro c : NaCalcada.daParte3(r, t)) {
						if (c.tipo() == TipoDeCarro.PATINETE) {
							n.merge("patinetes", 1, Integer::sum);
						}
					}
					List<Carro> pilhas = Pecas4C2.daRua(r, t);
					if (pilhas.isEmpty()) {
						continue;
					}
					List<Carro> outros = Pecas4C2.outrosDaCalcada(r, t);
					TipoDeCarro tp = TipoDeCarro.PECA_PILHA_DE_PATINETES;
					for (Carro c : pilhas) {
						assertTrue(daMetropole, "a pilha fora da metrópole");
						assertEquals(tp, c.tipo());
						n.merge("pilhas", 1, Integer::sum);
						n.merge("pilha_de_" + Pecas4C2.patinetes(c), 1, Integer::sum);
						if ((c.extras() & tp.bit("patinete_4")) != 0) {
							assertTrue((c.extras() & tp.bit("patinete_3")) != 0, "o 4º patinete sem o 3º (no ar)");
						}
						Povoados.Posicao pos = Povoados.posicao(t, c.x(), c.z());
						assertTrue(Math.abs(pos.lado()) > t.via().meiaPista && Math.abs(pos.lado()) < t.via().borda, "a pilha fora da calçada: " + pos.lado());
						assertTrue(Pegada.temMeio(c), "a pilha sem o bloco do meio");
						assertFalse(NaFrente.encostaEmAlgum(c, outros), "a pilha encostada num veículo de antes da calçada");
						assertEquals(Pecas4C2.frota(cidade.semente()) >> 16 & 0xFF, c.cor() >> 16 & 0xFF, 24, "a pilha fora da cor da frota da cidade");
						if (exemplo == null) {
							exemplo = c;
							doExemplo = r;
						}
					}
				}
			}
		}
		double porDezKm = n.getOrDefault("pilhas", 0) / Math.max(1, blocosDaMetropole / 10000.0);
		System.out.printf(Locale.ROOT, "[medida] a pilha de patinetes: %s; %.2f por 10 km de rua da metrópole%n", n, porDezKm);
		assertTrue(n.getOrDefault("pilhas", 0) > 0, "nenhuma pilha: " + n);
		for (int k = 2; k <= 4; k++) {
			assertTrue(n.getOrDefault("pilha_de_" + k, 0) > 0, "nenhuma pilha de " + k + ": " + n);
		}
		assertTrue(n.get("pilhas") <= 0.6 * n.get("patinetes"), "a pilha não é rara: mais de 60% dos patinetes");
		// o gancho: a pilha entra na lista do chunk dela com a RegraDa4C2, e não na regra de antes
		final Carro ex = exemplo;
		final Rodovias rr = doExemplo;
		int x0 = (int) Math.floor(ex.x()) & ~15;
		int z0 = (int) Math.floor(ex.z()) & ~15;
		QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(rr, x0, z0, x0 + 15, z0 + 15);
		assertTrue(Estacionar.veiculosDoChunk(rr, x0, z0, q, false).carros().contains(ex), "a pilha fora da lista do chunk");
		assertFalse(RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(rr, x0, z0, q, false)).carros().stream()
				.anyMatch(c -> c.tipo() == TipoDeCarro.PECA_PILHA_DE_PATINETES), "a pilha na regra de antes");
	}

	// ============================================================================================ o patinete no patamar do metrô
	@Test
	void oPatineteNosPatamaresDoMetro() {
		Map<String, Integer> n = new TreeMap<>();
		for (long sal : MUNDOS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			for (Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				PlantaDaMetropole planta = r.plantaDaMetropole(m);
				PlantaDoMetro metro = planta.metro();
				if (metro == null) {
					continue;
				}
				n.merge("metros", 1, Integer::sum);
				Frota.Cidade cidade = new Frota.Cidade(m.semente(), true);
				for (PlantaDoMetro.Acesso a : metro.acessos()) {
					n.merge("acessos", 1, Integer::sum);
					List<Pecas4C2.Patamar> pts = Pecas4C2.noAcesso(metro, cidade, a);
					if (pts.isEmpty()) {
						continue;
					}
					n.merge("acessos_com_patinete", 1, Integer::sum);
					assertTrue(pts.size() <= 4, "mais de 4 patinetes no acesso");
					n.merge("patinetes_sorteados", pts.size(), Integer::sum);
					// o metrô de mentira: só os pisos do acesso da base 10 (os patamares e a passagem), o de cima no topo da escada; o resto é parede
					int baixo = Pecas4C2.blocoDoPiso(a.piso());
					Map<Long, Double> pisos = new HashMap<>();
					for (PlantaDoMetro.ChaoDoMetro c : metro.chaoEm(a.x0() - 2, a.z0() - 2, a.x1() + 2, a.z1() + 2)) {
						if (c.linha() != a.linha() || c.estacao() != a.estacao()
								|| c.chao() != PlantaDoMetro.Chao.PATAMAR && c.chao() != PlantaDoMetro.Chao.PASSAGEM) {
							continue;
						}
						if (c.y() == baixo && a.entulhado()) {
							continue;
						}
						pisos.put(((long) c.x() << 32) ^ (c.z() & 0xFFFFFFFFL), c.y() == baixo ? a.piso() : a.topoDaEscada() + 1.0);
					}
					JuntoDosCarros.Chao doAcesso = new JuntoDosCarros.Chao() {
						@Override
						public double topo(int bx, int bz, double perto) {
							Double t = pisos.get(((long) bx << 32) ^ (bz & 0xFFFFFFFFL));
							return t == null || Math.abs(t - perto) > 1.5 ? Double.NaN : t;
						}

						@Override
						public boolean livre(int x, int y, int z) {
							Double t = pisos.get(((long) x << 32) ^ (z & 0xFFFFFFFFL));
							return t != null && y >= Math.ceil(t - 1e-9) && y <= Math.ceil(t - 1e-9) + 2;
						}
					};
					List<JuntoDosCarros.Solta> soltas = new ArrayList<>();
					for (Pecas4C2.Patamar pt : pts) {
						soltas.add(pt.peca());
						assertFalse(pt.peca().lugares().isEmpty(), "o patinete sem lugar");
						for (Carro p : pt.peca().lugares()) {
							assertEquals(TipoDeCarro.PATINETE, p.tipo());
							assertTrue(Math.abs(p.chao() - a.piso()) < 1e-9 || Math.abs(p.chao() - (a.topoDaEscada() + 1)) < 1e-9, "o lugar fora dos patamares");
						}
					}
					List<Carro> postos = pecasPostas(soltas, List.of(), doAcesso);
					// ⛑ 12/11/2026 (o jogo: nenhum patinete nos pontos do patamar de baixo que a busca achou): com os VEÍCULOS DA RUA lá em cima
					// (a lista dos chunks do acesso), o patinete do subsolo entra igual: a sombra dos carros da rua não o tira (medido: 292 de 292)
					List<Carro> daRua = new ArrayList<>();
					for (int cx = Math.floorDiv(a.x0() - 16, 16) * 16; cx <= a.x1() + 16; cx += 16) {
						for (int cz = Math.floorDiv(a.z0() - 16, 16) * 16; cz <= a.z1() + 16; cz += 16) {
							final int fx = cx;
							final int fz = cz;
							daRua.addAll(Estacionar.veiculosDoChunk(r, fx, fz, QuedasNaMetropole.perto(r, fx, fz, fx + 15, fz + 15), false).carros());
						}
					}
					n.merge("no_patamar_com_a_rua", pecasPostas(soltas, daRua, doAcesso).size(), Integer::sum);
					assertTrue(postos.size() <= pts.size(), "um patinete posto duas vezes");
					for (Carro p : postos) {
						n.merge("no_patamar", 1, Integer::sum);
						n.merge(Math.abs(p.chao() - a.piso()) < 0.6 ? "no_de_baixo" : "no_de_cima", 1, Integer::sum);
						n.merge(p.apoio() == Postura.Apoio.DESCANSO ? "de_pe" : "deitado", 1, Integer::sum);
						for (Pegada.Celula cel : Pegada.celulas(p)) {
							assertTrue(doAcesso.livre(cel.x(), cel.y(), cel.z()), "o patinete fora do piso do acesso");
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o patinete nos patamares do metrô: %s%n", n);
		assertTrue(n.getOrDefault("no_patamar", 0) > 0, "nenhum patinete no patamar: " + n);
		assertTrue(n.getOrDefault("no_patamar_com_a_rua", 0) >= 0.8 * n.get("no_patamar"), "os carros da rua lá em cima tiram o patinete do subsolo: " + n);
		// só o patamar de CIMA (o de baixo saiu, 12/11/2026): na fileira de 1 bloco da boca só o de pé no descanso cabe (o deitado era do de
		// baixo, o quadrado de 3 x 3)
		assertTrue(n.getOrDefault("de_pe", 0) > 0, "o de pé sem medida: " + n);
		assertEquals(0, n.getOrDefault("no_de_baixo", 0), "o patinete no patamar de baixo, que saiu: " + n);
		assertTrue(n.get("acessos_com_patinete") <= 0.6 * n.get("acessos"), "o patinete em mais de 60% dos acessos");
	}

	// ============================================================================================ a van com o armário aberto
	@Test
	void aVanDoSocorroComOArmarioAberto() {
		Map<String, Integer> n = new TreeMap<>();
		Carro exemplo = null;
		Rodovias doExemplo = null;
		TipoDeCarro t = TipoDeCarro.AMBULANCIA;
		assertEquals(4, t.bit("van_armario_aberto"), "o armário aberto é o bit 2 da ambulância (depois do ar e do giroflex)");
		assertEquals(1, t.bit("ar"));
		assertEquals(2, t.bit("giroflex"));
		for (long sal : MUNDOS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			Set<Long> vistos = new HashSet<>();
			for (Povoado m : Frente4C2Test.cidades(r)) {
				for (Planta pl : r.plantasPerto(m.x() - m.raio(), m.z() - m.raio(), m.x() + m.raio(), m.z() + m.raio())) {
					for (Predio p : pl.predios()) {
						if (p.tipo() != Predio.Tipo.HOSPITAL || !vistos.add(p.semente())) {
							continue;
						}
						n.merge("hospitais", 1, Integer::sum);
						if (NaFrente.doPredio(r, p).isEmpty()) {
							continue;
						}
						n.merge("com_ambulancia", 1, Integer::sum);
						Carro van = Pecas4C2.vanDoSocorro(r, pl, p);
						if (van == null) {
							continue;
						}
						n.merge("vans_do_socorro", 1, Integer::sum);
						Carro aberta = Pecas4C2.comArmario(van);
						if (aberta == null) {
							continue;
						}
						n.merge("armario_aberto", 1, Integer::sum);
						assertEquals(van.extras() | t.bit("van_armario_aberto"), aberta.extras(), "o armário mudou além do bit dele");
						assertEquals(van.x(), aberta.x(), 1e-9);
						assertEquals(van.z(), aberta.z(), 1e-9);
						assertEquals(van.rumo(), aberta.rumo(), 1e-6);
						assertEquals(2, aberta.portaAberta(), "a van do armário com a porta de trás aberta");
						if (exemplo == null) {
							exemplo = van;
							doExemplo = r;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a van com o armário aberto: %s%n", n);
		assertTrue(n.getOrDefault("armario_aberto", 0) > 0, "nenhuma van com o armário aberto: " + n);
		assertTrue(n.get("armario_aberto") <= 0.6 * n.get("vans_do_socorro"), "o armário aberto em mais de 60% das vans do socorro");
		// o gancho: a van do chunk dela com o bit na RegraDa4C2, e sem ele na regra de antes
		final Carro ex = exemplo;
		final Rodovias rr = doExemplo;
		int x0 = (int) Math.floor(ex.x()) & ~15;
		int z0 = (int) Math.floor(ex.z()) & ~15;
		QuedasNaMetropole.NoChunk q = QuedasNaMetropole.perto(rr, x0, z0, x0 + 15, z0 + 15);
		int bit = t.bit("van_armario_aberto");
		assertTrue(Estacionar.veiculosDoChunk(rr, x0, z0, q, false).carros().stream()
				.anyMatch(c -> c.semente() == ex.semente() && c.tipo() == TipoDeCarro.AMBULANCIA && (c.extras() & bit) != 0), "a van sem o armário no chunk");
		assertTrue(RegraDa4C2.naRegraDeAntes(() -> Estacionar.veiculosDoChunk(rr, x0, z0, q, false)).carros().stream()
				.anyMatch(c -> c.semente() == ex.semente() && c.tipo() == TipoDeCarro.AMBULANCIA && (c.extras() & bit) == 0), "a van na regra de antes");
	}
}
