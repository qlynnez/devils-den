package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

/**
 * A AUTOAUDITORIA FINAL DA DECORAÇÃO PARTE 3 (13/11/2026), os itens da parte B que são do Carros, cada um com a medida e a prova do limite (a
 * única classe do Carros que roda com os consertos: as outras rodam na regra de antes, a NaRegraDeAntesDaAutoauditoria):
 * <ul>
 * <li>B.2, o carro-forte arrombado só no pedaço de pé da rodovia;</li>
 * <li>B.3, a carroça "descansando" da 3C: a pega no chão (o .bbmodel na conta do jogo, o jeito do LixaoDaVila4C2Test), a de sempre e a da
 * reserva (a tombada e a sem roda que não cabem), pelos moldes e pelo mundo;</li>
 * <li>B.4, o para-choque do sem rodas fora do chão: pelos tipos e formas, e pelo mundo (o Estacionar.veiculosDoChunk: o pátio de apreensão, a
 * defensa, a grade das metrópoles);</li>
 * <li>B.5, o terceiro trilho da 4R no nível do trilho da via, do lado de fora dele, e o auto de linha nas marcas;</li>
 * <li>B.6, a célula do meio em cima da fita de pregos: a conta do laço do construir (Estacionar.celulasDoCarro).</li>
 * </ul>
 */
class AutoauditoriaCarrosTest {
	// ======================================================================================= B.3: a carroça descansando
	/** O cubo que o CarroRenderer desenha na carroça com as duas rodas (sem os aros) e a carga 'extras'. */
	static boolean desenhado(DesenhoDoModelo.Cubo c, int extras) {
		if (c.de()[0] == c.ate()[0] && c.de()[1] == c.ate()[1] && c.de()[2] == c.ate()[2]) {
			return false;
		}
		for (DesenhoDoModelo.Grupo g : c.grupos()) {
			String n = g.nome();
			if (n.startsWith("falta_") || n.equals("aros")) {
				return false;
			}
			if (n.startsWith("extra_") && (extras & TipoDeCarro.CARROCA_DE_CATADOR.bit(n.substring(6))) == 0) {
				return false;
			}
		}
		return true;
	}

	/** O cubo com a junta da caixa (o CarroRenderer soma a junta à rotação do grupo junta_lanca). */
	static DesenhoDoModelo.Cubo naJunta(DesenhoDoModelo.Cubo c, float junta) {
		List<DesenhoDoModelo.Grupo> gs = new ArrayList<>();
		for (DesenhoDoModelo.Grupo g : c.grupos()) {
			if (g.nome().equals("junta_lanca")) {
				float[] r = g.rot() == null ? new float[3] : g.rot().clone();
				r[0] += junta;
				gs.add(new DesenhoDoModelo.Grupo(g.nome(), g.origem(), r));
			} else {
				gs.add(g);
			}
		}
		return new DesenhoDoModelo.Cubo(c.nome(), gs, c.de(), c.ate(), c.rot(), c.pivo(), c.faces(), c.uv());
	}

	/** O ponto mais baixo de cada grupo da carroça (a roda, a frente: a pega e os varais, o resto), em px acima do chão, na junta dada. */
	static Map<String, Double> folgas(Carro c, float junta) throws IOException {
		Map<String, Double> menor = new HashMap<>();
		for (DesenhoDoModelo.Cubo cubo : DesenhoDoModelo.cubos(c.tipo())) {
			if (!desenhado(cubo, c.extras())) {
				continue;
			}
			DesenhoDoModelo.Cubo posto = naJunta(cubo, junta);
			for (double[] p : posto.cantos()) {
				double[] w = DesenhoDoModelo.noMundo(c, p);
				String grupo = cubo.nome().startsWith("roda") ? "roda" : cubo.nome().equals("pega") || cubo.nome().startsWith("varal") ? "frente" : "resto";
				menor.merge(grupo, (w[1] - c.chao()) * 16, Math::min);
			}
		}
		return menor;
	}

	@Test
	void aCarrocaDescansandoComAPegaNoChao() throws IOException {
		TipoDeCarro t = TipoDeCarro.CARROCA_DE_CATADOR;
		// a medida de antes: a folga da pega em cada junta de hoje (-13 a -16), e a junta em que ela encosta (a bissecção)
		Carro c0 = new Carro(t, 100.5, -40.5, 70, 0, 0, 0, Postura.Apoio.CHAO, 0x4A78A2, 0x82664A, 2, 2, 0, -1, -1, 0, 0, 0, 7);
		StringBuilder antes = new StringBuilder();
		for (int j = -13; j >= -16; j--) {
			Map<String, Double> f = folgas(c0, j);
			antes.append(String.format(Locale.ROOT, " %d: a pega %.2f px, a roda %.2f px, o resto %.2f px;", j, f.get("frente"), f.get("roda"), f.get("resto")));
		}
		double a = -13;
		double b = -40;
		for (int i = 0; i < 60; i++) {
			double m = (a + b) / 2;
			if (folgas(c0, (float) m).get("frente") > 0) {
				a = m;
			} else {
				b = m;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.3 a carroça descansando: de antes%s a junta em que a pega encosta: %.3f graus%n", antes, a);
		// depois do conserto: a descansando de verdade (o molde do Calcada3C, com a carga e a cor de cada sorteio) com a pega a até 0,05 px do chão,
		// as rodas no chão e o resto acima
		assertEquals(a, Calcada3C.JUNTA_DESCANSANDO, 0.02, "a junta da descansando fora da conta do .bbmodel");
		int vistas = 0;
		double pior = 0;
		for (long k = 0; k < 400; k++) {
			Object[] molde = Calcada3C.carroca(new SplittableRandom(k));
			if (!"descansando".equals(molde[2])) {
				continue;
			}
			vistas++;
			Carro c = (Carro) molde[0];
			float junta = ((Mecanismo) molde[1]).base9().lanca();
			assertEquals(Calcada3C.JUNTA_DESCANSANDO, junta, 1e-6, "a descansando fora da junta");
			Map<String, Double> f = folgas(c, junta);
			assertEquals(0, f.get("frente"), 0.05, "a pega da descansando fora do chão: " + f);
			assertEquals(0, f.get("roda"), 0.05, "a roda da descansando fora do chão: " + f);
			assertTrue(f.get("resto") >= -0.05, "o resto da descansando dentro do chão: " + f);
			pior = Math.max(pior, Math.abs(f.get("frente")));
		}
		assertTrue(vistas >= 100, "poucas descansando: " + vistas);
		System.out.printf(Locale.ROOT, "[medida] B.3 depois: %d carroças descansando (de 400 moldes), a pega a até %.3f px do chão%n", vistas, pior);
		// o caminho de reserva (a volta do integrador): a tombada e a sem roda que não cabem no lugar ficam de pé, descansando, na mesma junta
		int reserva = 0;
		for (long k = 0; k < 400; k++) {
			Object[] molde = Calcada3C.carroca(new SplittableRandom(k));
			Carro m0 = (Carro) molde[0];
			if (m0.rolagem() == 0) {
				continue;
			}
			reserva++;
			Carro dePe = m0.comGiro(m0.rumo(), m0.inclinacao(), 0);
			float junta = Calcada3C.descansandoNaReserva().base9().lanca();
			assertEquals(Calcada3C.JUNTA_DESCANSANDO, junta, 1e-6, "a reserva fora da junta");
			Map<String, Double> f = folgas(dePe, junta);
			assertEquals(0, f.get("frente"), 0.05, "a pega da reserva fora do chão: " + f);
			assertEquals(0, f.get("roda"), 0.05, "a roda da reserva fora do chão: " + f);
			assertTrue(f.get("resto") >= -0.05, "o resto da reserva dentro do chão: " + f);
		}
		assertTrue(reserva >= 50, "poucas tombadas e sem roda: " + reserva);
		// na regra de antes, a reserva com a junta de antes
		assertEquals(-14, RegraDaAutoauditoria.naRegraDeAntes(() -> Calcada3C.descansandoNaReserva()).base9().lanca(), 1e-6, "a reserva de antes");
	}

	/**
	 * A prova da B.3 pelo mundo (a volta do integrador): toda carroça descansando da calçada da 3C das ruas das cidades da amostra (as metrópoles
	 * e as 60 primeiras vilas dos mundos 11 e 22; as de sempre e as da reserva, que o Calcada3C.naReserva acha pela mesma conta) na
	 * JUNTA_DESCANSANDO, com a pega e as rodas a até 0,05 px do chão no lugar dela (o rumo e a inclinação do mundo); na regra de antes, a medida
	 * de antes (a junta de -13 a -16, e a da reserva em -14: a pega no ar).
	 */
	@Test
	void aCarrocaDescansandoPeloMundo() throws IOException {
		Map<String, Integer> n = new java.util.TreeMap<>();
		double pior = 0;
		double piorAntes = 0;
		double piorReservaAntes = 0;
		for (long sal : new long[] {11, 22}) {
			for (boolean antes : new boolean[] {true, false}) {
				DevilsDenCarros.esquecerOMundo();
				com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
				java.util.Set<Long> vistos = new java.util.HashSet<>();
				for (com.devilsden.ruinas.povoado.Povoados.Povoado cidade : Frente4C2Test.cidades(r)) {
					boolean metropole = cidade.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE;
					for (com.devilsden.ruinas.povoado.Povoados.Trecho t : metropole ? r.plantaDaMetropole(cidade).ruas() : r.planta(cidade).ruas()) {
						if (!vistos.add(t.semente())) {
							continue;
						}
						List<Calcada3C.Item> itens = antes ? RegraDaAutoauditoria.naRegraDeAntes(() -> Calcada3C.daRua(r, t)) : Calcada3C.daRua(r, t);
						// as da reserva (a tombada e a sem roda que não couberam), pela mesma conta: são itens do daRua, descansando
						List<Calcada3C.Item> reserva = antes ? RegraDaAutoauditoria.naRegraDeAntes(() -> Calcada3C.naReserva(r, t)) : Calcada3C.naReserva(r, t);
						assertTrue(itens.containsAll(reserva), "a carroça da reserva fora da lista da rua");
						for (Calcada3C.Item i : reserva) {
							assertEquals("descansando", i.cena(), "a carroça da reserva fora da cena descansando");
							Map<String, Double> f = folgas(i.carro(), i.mecanismo().base9().lanca());
							if (antes) {
								n.merge("antes: a reserva na junta " + Math.round(i.mecanismo().base9().lanca()), 1, Integer::sum);
								piorReservaAntes = Math.max(piorReservaAntes, f.get("frente"));
							} else {
								n.merge("descansando na reserva", 1, Integer::sum);
							}
						}
						for (Calcada3C.Item i : itens) {
							Carro c = i.carro();
							if (c.tipo() != TipoDeCarro.CARROCA_DE_CATADOR || !i.cena().equals("descansando")) {
								continue;
							}
							float junta = i.mecanismo().base9().lanca();
							Map<String, Double> f = folgas(c, junta);
							if (antes) {
								n.merge("antes: a junta " + Math.round(junta), 1, Integer::sum);
								piorAntes = Math.max(piorAntes, f.get("frente"));
								continue;
							}
							n.merge("descansando", 1, Integer::sum);
							if (c.inclinacao() != 0) {
								n.merge("descansando inclinadas", 1, Integer::sum);
							}
							assertEquals(Calcada3C.JUNTA_DESCANSANDO, junta, 1e-6, "a descansando do mundo fora da junta: " + c);
							assertEquals(0, f.get("frente"), 0.05, "a pega da descansando do mundo fora do chão: " + f + " " + c);
							assertEquals(0, f.get("roda"), 0.05, "a roda da descansando do mundo fora do chão: " + f + " " + c);
							assertTrue(f.get("resto") >= -0.05, "o resto da descansando do mundo dentro do chão: " + f + " " + c);
							pior = Math.max(pior, Math.abs(f.get("frente")));
						}
					}
				}
			}
		}
		DevilsDenCarros.esquecerOMundo();
		System.out.printf(Locale.ROOT, "[medida] B.3 pelo mundo: %s; a pega a até %.3f px do chão (antes, até %.2f px no ar; as da reserva, %.2f px)%n", n, pior,
				piorAntes, piorReservaAntes);
		assertTrue(n.getOrDefault("descansando", 0) >= 20, "poucas carroças descansando no mundo: " + n);
		assertTrue(n.getOrDefault("descansando na reserva", 0) > 0, "nenhuma carroça da reserva no mundo: " + n);
	}

	// ======================================================================================= B.4: o para-choque do sem rodas
	/** A medida: o quanto o desenho do sem rodas desce abaixo do fundo dele (px), por tipo e pela forma da frente e da traseira. */
	@Test
	void oParaChoqueDoSemRodasNoChao() {
		StringBuilder out = new StringBuilder();
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!t.categoria.daRua() || t.categoria.duasRodas()) {
				continue;
			}
			for (Amassado.Zona z : new Amassado.Zona[] {Amassado.Zona.FRENTE, Amassado.Zona.TRASEIRA}) {
				for (int f = 0; f < 8; f++) {
					int a = t.filtrar(Amassado.com(0, z, f));
					if (Amassado.forma(a, z) != f) {
						continue;
					}
					Carro c = new Carro(t, 0, 0, 0, 0, 0, 0, Postura.Apoio.CHAO, 0x808080, -1, 3, 2, 2, -1, -1, a, 0, 0, 1);
					c = c.comAmassado(Amassado.frenteSemChao(c, a));
					double desce = t.fundo(2) - LixaoDaVila4C2Test.maisBaixoDesenhado(c);
					if (desce > 0.05) {
						out.append(String.format(Locale.ROOT, " %s %s.%d (%s) desce %.2f px;", t.nome(), z.nome(), f,
								Amassado.forma(c.amassado(), z) == f ? "a forma dele" : "trocada para " + Amassado.forma(c.amassado(), z), desce));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.4 o sem rodas, o desenho abaixo do fundo (depois do conserto):%s%n", out.length() == 0 ? " nenhum" : out);
		assertEquals(0, out.length(), "o desenho do sem rodas abaixo do fundo:" + out);
		// a prova do limite: a troca só no sem rodas de rodas para baixo dos tipos da lista, e só a leve (e a "b") e as quinas, nas pontas
		int trocas = 0;
		int iguais = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			for (int rodas = 0; rodas <= 2; rodas++) {
				for (float rolagem : new float[] {0, 90, 180}) {
					for (Amassado.Zona z : Amassado.Zona.values()) {
						for (int f = 0; f < 8; f++) {
							int a0 = Amassado.com(0, z, f);
							Carro c = new Carro(t, 0, 0, 0, 0, 0, rolagem, Postura.Apoio.CHAO, 0x808080, -1, 3, 2, rodas, -1, -1, a0, 0, 0, 1);
							int a1 = Amassado.frenteSemChao(c, a0);
							boolean reta = t.frenteReta && z == Amassado.Zona.FRENTE && f != 0 && f != Amassado.POSTE && (!c.deRodas() || rodas == 2);
							if (reta) {
								continue;
							}
							boolean daB4 = c.deRodas() && rodas == 2 && Amassado.PARA_CHOQUE_QUE_BAIXA.contains(t) && z.ponta() && (f == Amassado.LEVE
									|| f == Amassado.QUINA_E || f == Amassado.QUINA_D || f == (z == Amassado.Zona.FRENTE ? 6 : 5));
							if (daB4) {
								trocas++;
								assertEquals(f == Amassado.QUINA_E || f == Amassado.QUINA_D ? Amassado.PAREDE : Amassado.NADA, Amassado.forma(a1, z), t + " " + z + "." + f);
							} else {
								iguais++;
								assertEquals(a0, a1, "a forma mudou fora da B.4: " + t + " " + z + "." + f + " rodas " + rodas + " rolagem " + rolagem);
							}
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.4 a prova do limite: %d combinações trocadas (o sem rodas de pé dos 7 tipos, a leve e as quinas), %d iguais%n",
				trocas, iguais);
	}

	/** A chave da coluna (x, z). */
	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** A chave do chunk do meio do veículo. */
	static long chunkDe(Carro c) {
		return chave(Math.floorDiv((int) Math.floor(c.x()), 16) * 16, Math.floorDiv((int) Math.floor(c.z()), 16) * 16);
	}

	/**
	 * A prova da B.4 pelo mundo (a volta do integrador: o apreendido do pátio da delegacia e o batido na defensa passavam por fora do
	 * Amassado.coerente): todo veículo sem rodas de rodas para baixo que o Estacionar.veiculosDoChunk põe nos chunks dos pátios de apreensão das
	 * cidades da amostra e de uma grade de 128 em 128 blocos de cada metrópole (os mundos 11 e 22) tem o desenho acima do fundo dele (o
	 * LixaoDaVila4C2Test.maisBaixoDesenhado); na regra de antes, a medida de antes nos mesmos chunks. O batido na defensa não sai nos mundos de
	 * teste do Carros (o chão de mentira não tem defensa): a prova dele é no mundo de relevo da semente 20261003, o
	 * Veiculos3CNasBuscasTest.oBatidoNaDefensaSemRodasForaDoChao do dev.
	 */
	@Test
	void oSemRodasPeloMundo() {
		Map<String, Integer> n = new java.util.TreeMap<>();
		Map<String, Integer> antes = new java.util.TreeMap<>();
		StringBuilder fora = new StringBuilder();
		double pior = 0;
		for (long sal : new long[] {11, 22}) {
			DevilsDenCarros.esquecerOMundo();
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			java.util.Set<Long> chunks = new java.util.LinkedHashSet<>();
			java.util.Set<Long> doPatio = new java.util.HashSet<>();
			for (com.devilsden.ruinas.povoado.Povoados.Povoado cidade : Frente4C2Test.cidades(r)) {
				boolean metropole = cidade.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE;
				com.devilsden.ruinas.cidade.Planta planta = metropole ? r.plantaDaMetropole(cidade) : r.planta(cidade);
				for (com.devilsden.ruinas.cidade.Predio p : planta.predios()) {
					for (Carro c : NoPatioDaDelegacia.doPredio(r, planta, p).veiculos()) {
						chunks.add(chunkDe(c));
						doPatio.add(chave((int) Math.floor(c.x() * 16), (int) Math.floor(c.z() * 16)));
					}
				}
			}
			for (com.devilsden.ruinas.povoado.Povoados.Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				for (int x = m.x() - m.raio(); x <= m.x() + m.raio(); x += 128) {
					for (int z = m.z() - m.raio(); z <= m.z() + m.raio(); z += 128) {
						chunks.add(chave(Math.floorDiv(x, 16) * 16, Math.floorDiv(z, 16) * 16));
					}
				}
			}
			n.merge("chunks", chunks.size(), Integer::sum);
			for (boolean deAntes : new boolean[] {true, false}) {
				DevilsDenCarros.esquecerOMundo();
				for (long k : chunks) {
					int cx = (int) (k >> 32);
					int cz = (int) k;
					java.util.function.Supplier<List<Carro>> conta = () -> Estacionar.veiculosDoChunk(r, cx, cz, QuedasNaMetropole.perto(r, cx, cz, cx + 15,
							cz + 15), false).carros();
					List<Carro> carros = deAntes ? RegraDaAutoauditoria.naRegraDeAntes(conta) : conta.get();
					for (Carro c : carros) {
						long onde = chave((int) Math.floor(c.x() * 16), (int) Math.floor(c.z() * 16));
						if (!c.deRodas() || c.rodas() != 2) {
							continue;
						}
						String de = doPatio.contains(onde) ? "pátio" : "outros";
						double desce = c.tipo().fundo(2) - LixaoDaVila4C2Test.maisBaixoDesenhado(c);
						if (deAntes) {
							if (desce > 0.05) {
								antes.merge(de + "/" + c.tipo().nome(), 1, Integer::sum);
							}
							continue;
						}
						n.merge("sem rodas/" + de, 1, Integer::sum);
						n.merge("sem rodas/" + c.tipo().nome(), 1, Integer::sum);
						if (desce > 0.05) {
							n.merge("desce/" + de + "/" + c.tipo().nome(), 1, Integer::sum);
							// todo veículo sem rodas, também o de duas rodas (a reverificação do integrador: a exceção não era declarada; na amostra, nenhum)
							fora.append(String.format(Locale.ROOT, " %s %s (%.1f, %.1f) desce %.2f px, amassado %x;", de, c.tipo().nome(), c.x(), c.z(), desce,
									c.amassado()));
						}
						pior = Math.max(pior, desce);
					}
				}
			}
		}
		DevilsDenCarros.esquecerOMundo();
		System.out.printf(Locale.ROOT, "[medida] B.4 pelo mundo: %s; o pior desce %.2f px; antes do conserto, os que desciam: %s%n", n,
				pior, antes);
		assertEquals(0, fora.length(), "o sem rodas do mundo com o desenho abaixo do fundo:" + fora);
		assertTrue(n.getOrDefault("sem rodas/pátio", 0) > 0, "a amostra sem o apreendido: " + n);
		assertTrue(antes.keySet().stream().anyMatch(k -> k.startsWith("pátio/")), "na regra de antes, nenhum apreendido com o desenho abaixo do fundo: " + antes);
	}

	/**
	 * A MEDIDA DO LIMITE DO B.4 NO PÁTIO (a reverificação do integrador, 14/11/2026: a leve que vira a nada alonga a caixa do apreendido em 1 px,
	 * e o Lugares.tentar pode recusar um posto que antes aceitava e andar os de depois): em cada pátio de apreensão das cidades da amostra (os
	 * mundos 11 e 22), o de hoje contra o da regra de antes (o NoPatioDaDelegacia.sortear, sem guardar): os veículos, o lugar e o rumo de cada um.
	 */
	@Test
	void oPatioDeApreensaoNoMesmoLugar() {
		int patios = 0;
		int iguais = 0;
		int soOAmassado = 0;
		StringBuilder andaram = new StringBuilder();
		for (long sal : new long[] {11, 22}) {
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			for (com.devilsden.ruinas.povoado.Povoados.Povoado cidade : Frente4C2Test.cidades(r)) {
				boolean metropole = cidade.tipo() == com.devilsden.ruinas.povoado.Povoados.Tipo.METROPOLE;
				com.devilsden.ruinas.cidade.Planta planta = metropole ? r.plantaDaMetropole(cidade) : r.planta(cidade);
				for (com.devilsden.ruinas.cidade.Predio p : planta.predios()) {
					if (p.tipo() != com.devilsden.ruinas.cidade.Predio.Tipo.DELEGACIA) {
						continue;
					}
					java.util.function.Supplier<com.devilsden.ruinas.cidade.Volume> desenho = () -> r.volume(p, planta.explosoes());
					Frota.Cidade fc = NoPatioDaDelegacia.cidadeDa(planta, p.semente());
					NoPatioDaDelegacia.Patio hoje = NoPatioDaDelegacia.sortear(p, desenho, fc);
					NoPatioDaDelegacia.Patio antes = RegraDaAutoauditoria.naRegraDeAntes(() -> NoPatioDaDelegacia.sortear(p, desenho, fc));
					if (hoje.arranjo() == null && antes.arranjo() == null) {
						continue;
					}
					patios++;
					if (hoje.equals(antes)) {
						iguais++;
						continue;
					}
					boolean mesmoLugar = hoje.veiculos().size() == antes.veiculos().size();
					for (int i = 0; mesmoLugar && i < hoje.veiculos().size(); i++) {
						Carro a = antes.veiculos().get(i);
						Carro h = hoje.veiculos().get(i);
						mesmoLugar = a.tipo() == h.tipo() && a.semente() == h.semente() && a.x() == h.x() && a.z() == h.z() && a.chao() == h.chao()
								&& a.rumo() == h.rumo() && (a.amassado() == h.amassado() || h.rodas() == 2);
					}
					if (mesmoLugar) {
						soOAmassado++;
					} else {
						andaram.append(String.format(Locale.ROOT, " (%d, %d) %d -> %d veículos;", p.x0(), p.z0(), antes.veiculos().size(), hoje.veiculos().size()));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.4 os pátios de apreensão: %d pátios, %d iguais, %d só com o amassado do apreendido mudado, os que andaram:%s%n", patios,
				iguais, soOAmassado, andaram.length() == 0 ? " nenhum" : andaram);
		assertTrue(soOAmassado > 0, "a amostra sem o pátio do apreendido consertado");
		assertEquals(0, andaram.length(), "o conserto do apreendido andou o pátio:" + andaram);
	}

	// ======================================================================================= B.5: o terceiro trilho da 4R
	/** A medida: o topo de cada peça do terceiro trilho contra o topo do trilho de fora (px), com a forma e o nível e a rampa do trilho da via. */
	@Test
	void oTerceiroTrilhoContraOTrilhoDeFora() {
		Map<String, Integer> n = new java.util.TreeMap<>();
		double pior = 0;
		double pertoAntes = Double.MAX_VALUE;
		double pertoAgora = Double.MAX_VALUE;
		for (long sal : new long[] {11, 22}) {
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			int metros = 0;
			for (com.devilsden.ruinas.povoado.Povoados.Povoado mp : MotoDaPoliciaTest.metropoles(r)) {
				com.devilsden.ruinas.cidade.PlantaDoMetro m = r.plantaDaMetropole(mp).metro();
				if (m == null || m.linhas().isEmpty() || metros++ >= 6) {
					continue;
				}
				for (com.devilsden.ruinas.cidade.PlantaDoMetro.Linha l : m.linhas()) {
					for (int k = 0; k < 3; k++) {
						int s = l.de() + (l.ate() - l.de()) * (k + 1) / 4;
						int x = l.x(s, 0) & ~15;
						int z = l.z(s, 0) & ~15;
						com.devilsden.ruinas.estrada.PlanoDoMetro.Plano plano = com.devilsden.ruinas.estrada.PlanoDoMetro.doChunk(m, x, z);
						for (int[] p : com.devilsden.ruinas.estrada.Metro4R.terceirosDoPlano(m, plano)) {
							if (p[5] != l.numero()) {
								continue;
							}
							double trilho = VagoesDoMetro.trilho(l, p[4] + 0.5);
							// o topo do desenho de antes (a tábua 7, o arrancado 3, o trilho 5) e o do novo (a reverificação, 14/11/2026: a tábua deitada no
							// trilho, 6; os isoladores do arrancado até 3,5; o trilho 5), e o que o desenho novo quer do topo do trilho da via: o trilho dele
							// no mesmo topo, a tábua 1 px acima, o arrancado 1,5 px abaixo
							double desenho = (p[3] == 0 ? 7 : p[3] == 3 ? 3 : 5) / 16.0;
							double novo = (p[3] == 0 ? 6 : p[3] == 3 ? 3.5 : 5) / 16.0;
							double esperado = p[3] == 0 ? 1 : p[3] == 3 ? -1.5 : 0;
							long antes = Math.round((p[1] + desenho - trilho) * 16);
							double fora = (p[1] + novo + p[9] / 16.0 - trilho) * 16 - esperado;
							n.merge("antes: forma " + p[3] + ", acima " + antes + " px", 1, Integer::sum);
							n.merge(String.format(Locale.ROOT, "depois: fora do desenho %.1f px", fora), 1, Integer::sum);
							pior = Math.max(pior, Math.abs(fora));
							int via = p[7] - p[8];
							// o lado de cada peça a partir do eixo da via (px; o jeito do ViaEFita4C2Test), no desenho de antes e no novo; o lastro do nível
							// (o bloco inteiro) fica de fora
							double eixo = l.eixo() + 0.5 + via;
							for (boolean deAntes : new boolean[] {true, false}) {
								List<double[]> caixas = deAntes ? com.devilsden.ruinas.RegraDaAutoauditoria.naRegraDeAntes(() -> AutoDeLinhaDoMetro.caixasDoTerceiro(p))
										: AutoDeLinhaDoMetro.caixasDoTerceiro(p);
								for (double[] q : caixas) {
									if (q[3] - q[0] >= 1 - 1e-9 && q[5] - q[2] >= 1 - 1e-9) {
										continue;
									}
									double qa = l.norteSul() ? q[0] : q[2];
									double qb = l.norteSul() ? q[3] : q[5];
									double d0 = Math.min(Math.abs(qa - eixo), Math.abs(qb - eixo)) * 16;
									if (deAntes) {
										pertoAntes = Math.min(pertoAntes, d0);
									} else {
										pertoAgora = Math.min(pertoAgora, d0);
									}
								}
							}
							int tx = l.x(p[4], via);
							int tz = l.z(p[4], via);
							String nr = "?";
							for (com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna c : plano.colunas()) {
								if (c.x() != tx || c.z() != tz) {
									continue;
								}
								for (com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa f : c.faixas()) {
									if (f.material() == com.devilsden.ruinas.estrada.PlanoDoMetro.Material.TRILHO && f.y0() == p[1]) {
										int alt = com.devilsden.ruinas.estrada.PlanoDoMetro.alturaDoTrilho(f.v());
										nr = com.devilsden.ruinas.estrada.GeometriaDoTrilho.nivelDaAltura(false, alt) + "/"
												+ com.devilsden.ruinas.estrada.GeometriaDoTrilho.rampaDaAltura(false, alt);
									}
								}
							}
							n.merge("o trilho da via no nível/rampa " + nr, 1, Integer::sum);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.5 o terceiro trilho contra o trilho de fora: %s; o pior fora do desenho depois: %.2f px%n", n, pior);
		// a medida é no meio do bloco, onde a rampa da via não soma nada: o que sobra é o arredondamento do nível ao px (a rampa ímpar, 0,5 px).
		// A reverificação do integrador (14/11/2026): o nível somava a rampa com o sinal (o dono grava a borda mais baixa), e na rampa de descida
		// o terceiro trilho ficava 2 px baixo (era o "até 2 px" de antes; antes do B.5, até 16)
		assertTrue(pior <= 0.5 + 1e-9, "o terceiro trilho fora do trilho da via: " + pior + " px");
		// O LUGAR NA COLUNA (a volta do integrador): o trilho de fora da via corre de 11 a 13 px no lado da via da coluna da beira; o desenho de
		// antes punha as peças de 11 a 15 (em cima dele, com o nível do B.5), o novo de 0 a 11 (o torto encosta em 11)
		double antesAte = 0;
		double agoraAte = 0;
		for (int forma = 0; forma <= 4; forma++) {
			final int f = forma;
			for (double[] k : com.devilsden.ruinas.RegraDaAutoauditoria.naRegraDeAntes(() -> AutoDeLinhaDoMetro.pecasDoTerceiro(f))) {
				antesAte = Math.max(antesAte, k[5]);
			}
			for (double[] k : AutoDeLinhaDoMetro.pecasDoTerceiro(forma)) {
				assertTrue(k[2] >= -1e-9 && k[5] <= 11 + 1e-9, "a peça do terceiro trilho no trilho de fora: forma " + forma + " " + java.util.Arrays.toString(k));
				agoraAte = Math.max(agoraAte, k[5]);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.5 o lugar na coluna: as peças de antes até %.2f px (o trilho de fora de 11 a 13), as de agora até %.2f px%n",
				antesAte, agoraAte);
		// no mundo: a peça mais perto do eixo da via fica fora do trilho de fora (de MEIA_BITOLA - 1 a MEIA_BITOLA + 1 px do eixo)
		System.out.printf(Locale.ROOT, "[medida] B.5 no mundo, a peça mais perto do eixo da via: antes a %.2f px, agora a %.2f px (o trilho de fora de %.0f a %.0f)%n",
				pertoAntes, pertoAgora, TipoDeCarro.MEIA_BITOLA - 1, TipoDeCarro.MEIA_BITOLA + 1);
		assertTrue(pertoAgora >= TipoDeCarro.MEIA_BITOLA + 1 - 1e-6, "uma peça do terceiro trilho no trilho de fora: " + pertoAgora + " px do eixo");
	}

	// ======================================================================================= B.2: o carro-forte fora da faixa construída
	/** O ponto (x, z) cai no lote de um prédio das plantas perto? (a conta independente da faixa construída: o defeito da B.2 era o lote) */
	static boolean noLote(com.devilsden.ruinas.estrada.Rodovias r, double x, double z) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		for (com.devilsden.ruinas.cidade.Planta pl : r.plantasPerto(bx - 1, bz - 1, bx + 1, bz + 1)) {
			for (com.devilsden.ruinas.cidade.Predio p : pl.predios()) {
				if (bx >= p.x0() && bx <= p.x1() && bz >= p.z0() && bz <= p.z1()) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * A prova da B.2 nos mundos da medida da 2ª parte da 4C (33 e 88; a medida inteira usou também o 121 e o 132): as cenas da rodovia são as do
	 * plano menos as do pedaço que não é construído, os mesmos objetos, e nenhuma fica fora. A conta independente (a volta do integrador: o
	 * esperado usava o mesmo dePe do código): nenhum carro-forte que fica cai no lote de um prédio; e a medida do resto da cena (a viatura e a
	 * porta arrancada, que o corte não olha) fora do pedaço de pé.
	 */
	@Test
	void oCarroForteSoNoPedacoDePe() {
		int plano = 0;
		int ficam = 0;
		int saem = 0;
		int ficamNoLote = 0;
		int saemNoLote = 0;
		int viaturasFora = 0;
		int portasFora = 0;
		int viaturas = 0;
		int portas = 0;
		for (long sal : new long[] {33, 88}) {
			DevilsDenCarros.esquecerOMundo();
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			java.util.Set<Long> vistos = new java.util.HashSet<>();
			for (com.devilsden.ruinas.povoado.Povoados.Povoado m : MotoDaPoliciaTest.metropoles(r)) {
				int a = m.raio() + 1500;
				for (com.devilsden.ruinas.povoado.Povoados.Trecho t : r.trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a)) {
					if (t.rua() || t.ferrovia() || !vistos.add(t.semente())) {
						continue;
					}
					List<CarrosFortes.Cena> esperadas = new ArrayList<>();
					for (CarrosFortes.Cena c : CarrosFortes.doPlano(r, t)) {
						plano++;
						if (CarrosFortes.dePe(r, t, c.carroForte())) {
							esperadas.add(c);
						} else {
							saem++;
							saemNoLote += noLote(r, c.carroForte().x(), c.carroForte().z()) ? 1 : 0;
						}
					}
					List<CarrosFortes.Cena> daRodovia = CarrosFortes.daRodovia(r, t);
					assertEquals(esperadas, daRodovia, "a lista da rodovia não é a do plano menos as de fora");
					ficam += daRodovia.size();
					for (CarrosFortes.Cena c : daRodovia) {
						ficamNoLote += noLote(r, c.carroForte().x(), c.carroForte().z()) ? 1 : 0;
						if (c.viatura() != null) {
							viaturas++;
							viaturasFora += CarrosFortes.dePe(r, t, c.viatura()) ? 0 : 1;
						}
						if (c.porta() != null && !c.porta().lugares().isEmpty()) {
							portas++;
							portasFora += CarrosFortes.dePe(r, t, c.porta().lugares().get(0)) ? 0 : 1;
						}
					}
				}
			}
		}
		DevilsDenCarros.esquecerOMundo();
		System.out.printf(Locale.ROOT, "[medida] B.2 o carro-forte arrombado: %d cenas no plano, %d no pedaço de pé, %d saem (fora da faixa construída); no lote de um "
				+ "prédio: %d das que saem, %d das que ficam; o resto da cena fora do pedaço de pé: %d de %d viaturas, %d de %d portas%n", plano, ficam, saem, saemNoLote,
				ficamNoLote, viaturasFora, viaturas, portasFora, portas);
		assertTrue(saem > 0 && ficam > 0, "a amostra sem cena de fora ou sem cena de pé");
		assertEquals(0, ficamNoLote, "um carro-forte que fica no lote de um prédio");
	}

	// ======================================================================================= B.6: a célula do meio em cima da fita
	/** As células do mapa com o bloco do meio (o CARRO). */
	static List<Pegada.Celula> mestres(Map<Pegada.Celula, Boolean> celulas) {
		List<Pegada.Celula> l = new ArrayList<>();
		for (Map.Entry<Pegada.Celula, Boolean> e : celulas.entrySet()) {
			if (e.getValue()) {
				l.add(e.getKey());
			}
		}
		return l;
	}

	/** O mapa tem a célula (x, y, z), com qualquer altura? */
	static boolean tem(Map<Pegada.Celula, Boolean> celulas, int x, int y, int z) {
		for (Pegada.Celula c : celulas.keySet()) {
			if (c.x() == x && c.y() == y && c.z() == z) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A prova da B.6 pela conta do laço do construir (Estacionar.celulasDoCarro, a volta do integrador), nos carros da fila em cima da fita com a
	 * célula do meio numa célula dela (os mundos 11 e 22: os 18 da medida da 2ª parte da 4C): (1) com a célula de cima livre, a célula da fita fica
	 * fora do mapa (a fita fica) e o bloco do meio, um só, vai na célula de cima da coluna do meio; (2) com a célula de cima ocupada, o carro baixo
	 * (a célula de cima não é dele) volta ao de antes, o bloco do meio na célula da fita, e o alto fica com a de cima (é dele); (3) na regra de
	 * antes, o bloco do meio na célula da fita; (4) a trava de antes, a célula do bloco do meio em cima do trilho fica de fora. Fora do trilho, em
	 * nenhum caso o carro fica sem o bloco do meio, nem com dois.
	 */
	@Test
	void aCelulaDoMeioAcimaDaFita() {
		Map<String, Integer> n = new java.util.TreeMap<>();
		for (long sal : new long[] {11, 22}) {
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			for (com.devilsden.ruinas.povoado.Povoados.Povoado cidade : Frente4C2Test.cidades(r)) {
				List<com.devilsden.ruinas.estrada.Rua4R.FitaDePregos> fitas = com.devilsden.ruinas.estrada.Rua4R.fitasDePregos(r, cidade);
				for (com.devilsden.ruinas.estrada.Bloqueios.Bloqueio b : r.bloqueios(cidade).lista()) {
					java.util.Set<Long> daFita = new java.util.HashSet<>();
					for (com.devilsden.ruinas.estrada.Rua4R.FitaDePregos f : fitas) {
						if (f.bloqueio() == b) {
							for (int[] k : f.celulas()) {
								daFita.add(chave(k[0], k[1]));
							}
						}
					}
					for (CarroNaFita.Cena cena : CarroNaFita.daCidade(r, cidade, b)) {
						Carro e = cena.entra();
						if (!daFita.contains(chave(e.mestreX(), e.mestreZ()))) {
							continue;
						}
						n.merge("na fita", 1, Integer::sum);
						int x0 = Math.floorDiv(e.mestreX(), 16) * 16;
						int z0 = Math.floorDiv(e.mestreZ(), 16) * 16;
						Pegada.Celula acima = Estacionar.acimaDaFita(e);
						// a primeira célula acima, na coluna do meio (a coluna da Pegada é contínua; o baixo, a do ar logo acima)
						assertTrue(acima.x() == e.mestreX() && acima.z() == e.mestreZ() && acima.y() == e.mestreY() + 1, "a célula de cima fora da coluna do meio: " + e);
						boolean baixo = true;
						for (Pegada.Celula c : Pegada.celulas(e)) {
							baixo &= !(c.x() == acima.x() && c.y() == acima.y() && c.z() == acima.z());
						}
						n.merge(baixo ? "na fita, o baixo" : "na fita, o alto", 1, Integer::sum);
						java.util.function.Predicate<Pegada.Celula> fita = k -> k.y() == e.mestreY() && daFita.contains(chave(k.x(), k.z()));
						java.util.function.Predicate<Pegada.Celula> trilho = k -> false;
						java.util.function.Predicate<Pegada.Celula> ehAcima = k -> k.x() == acima.x() && k.y() == acima.y() && k.z() == acima.z();
						// (1) a célula de cima livre
						Map<Pegada.Celula, Boolean> m1 = Estacionar.celulasDoCarro(e, x0, z0, fita.negate(), trilho, fita);
						assertFalse(tem(m1, e.mestreX(), e.mestreY(), e.mestreZ()), "a fita apagada (1): " + e);
						assertEquals(1, mestres(m1).size(), "o bloco do meio (1): " + m1);
						assertTrue(ehAcima.test(mestres(m1).get(0)), "o bloco do meio fora da célula de cima (1): " + m1);
						// (2) a célula de cima ocupada
						Map<Pegada.Celula, Boolean> m2 = Estacionar.celulasDoCarro(e, x0, z0, fita.negate().and(ehAcima.negate()), trilho, fita);
						assertEquals(1, mestres(m2).size(), "o bloco do meio (2): " + m2);
						Pegada.Celula m = mestres(m2).get(0);
						if (baixo) {
							assertTrue(m.x() == e.mestreX() && m.y() == e.mestreY() && m.z() == e.mestreZ(), "o baixo sem o de antes (2): " + m2);
							n.merge("o baixo com a de cima ocupada: o de antes", 1, Integer::sum);
						} else {
							assertTrue(ehAcima.test(m), "o alto fora da célula de cima (2): " + m2);
							assertFalse(tem(m2, e.mestreX(), e.mestreY(), e.mestreZ()), "a fita apagada (2): " + e);
						}
						// (3) a regra de antes
						Map<Pegada.Celula, Boolean> m3 = RegraDaAutoauditoria.naRegraDeAntes(() -> Estacionar.celulasDoCarro(e, x0, z0, fita.negate(), trilho, fita));
						assertEquals(1, mestres(m3).size(), "o bloco do meio (3): " + m3);
						Pegada.Celula a3 = mestres(m3).get(0);
						assertTrue(a3.x() == e.mestreX() && a3.y() == e.mestreY() && a3.z() == e.mestreZ(), "a regra de antes fora da célula da fita (3): " + m3);
						// (4) a trava de antes (M4A1a: o bloco do meio não entra em cima da via; o NoTrilho já tira esse carro da Frota), com o mundo
						// coerente (o bloco da via não é livre): o trilho na célula de cima; o alto (a célula é dele) fica sem o bloco do meio, o baixo
						// (a de cima não é livre) volta ao de antes, na célula da fita; e, na regra de antes, o trilho na célula da fita: nenhum
						Map<Pegada.Celula, Boolean> m4 = Estacionar.celulasDoCarro(e, x0, z0, fita.negate().and(ehAcima.negate()), ehAcima, fita);
						if (baixo) {
							assertEquals(1, mestres(m4).size(), "o baixo com o trilho em cima sem o de antes (4): " + m4);
							Pegada.Celula m4a = mestres(m4).get(0);
							assertTrue(m4a.x() == e.mestreX() && m4a.y() == e.mestreY() && m4a.z() == e.mestreZ(), "o baixo com o trilho em cima fora da fita (4): " + m4);
						} else {
							assertEquals(0, mestres(m4).size(), "o alto com o bloco do meio em cima do trilho (4): " + m4);
						}
						java.util.function.Predicate<Pegada.Celula> naFita = k -> k.x() == e.mestreX() && k.y() == e.mestreY() && k.z() == e.mestreZ();
						Map<Pegada.Celula, Boolean> m5 = RegraDaAutoauditoria.naRegraDeAntes(
								() -> Estacionar.celulasDoCarro(e, x0, z0, fita.negate().and(naFita.negate()), naFita, fita));
						assertEquals(0, mestres(m5).size(), "o bloco do meio de antes em cima do trilho (4): " + m5);
						n.merge("a trava do trilho", 1, Integer::sum);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.6 os carros da fita com a célula do meio numa célula dela: %s%n", n);
		// a medida da 2ª parte da 4C (o ViaEFita4C2Test, fila_com_o_meio_numa_celula_da_fita_de_antes)
		assertEquals(18, n.getOrDefault("na fita", 0), "os carros com o meio na fita: " + n);
		// as travas (a reverificação do integrador, 14/11/2026): o ramo do alto e o do baixo na amostra, e o baixo com a de cima ocupada
		assertTrue(n.getOrDefault("na fita, o alto", 0) > 0 && n.getOrDefault("na fita, o baixo", 0) > 0
				&& n.getOrDefault("o baixo com a de cima ocupada: o de antes", 0) > 0, "a amostra sem o alto ou sem o baixo: " + n);
	}

	// ======================================================================================= B.7: o texto da busca da mala
	/**
	 * A prova da B.7 (a volta do integrador: o commit dela dizia "com a prova", e ela não existia): o texto da busca das malas novas dos
	 * destroços dos aeroportos (Veiculos2C.achar, "malas_novas", o /dd veiculos2c) diz a coisa que o mundo põe no mesmo lugar (o
	 * Estacionar.miudos: o Destrocos2C.trocar e o MalasDa4C2.trocar), e "a troca" só quando a 2ª parte da 4C trocou a mala.
	 */
	@Test
	void oTextoDaMalaComoOMundoAPoe() {
		Map<String, Integer> n = new java.util.TreeMap<>();
		for (long sal : new long[] {11, 22}) {
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			java.util.Set<String> vistos = new java.util.HashSet<>();
			for (com.devilsden.ruinas.povoado.Povoados.Povoado mp : MotoDaPoliciaTest.metropoles(r)) {
				Map<String, Miudos2C.Miudo[]> doMundo = new HashMap<>();
				for (com.devilsden.ruinas.cidade.PlantaDoAeroporto p : r.aeroportos().perto(mp.x() - 2500, mp.z() - 2500, mp.x() + 2500, mp.z() + 2500, 0)) {
					for (Avioes.Miudo m : Avioes.doAeroporto(p, r).miudos()) {
						Miudos2C.Miudo nova = Destrocos2C.trocar(m);
						if (nova != null && nova.coisa() != Miudos2C.Coisa.CARRINHO_DE_BORDO) {
							doMundo.put(nova.x() + ", " + nova.y() + ", " + nova.z(), new Miudos2C.Miudo[] {nova, MalasDa4C2.trocar(nova)});
						}
					}
				}
				for (Veiculos2C.Alvo a : Veiculos2C.achar(r, "malas_novas", mp.x(), mp.z(), 2500)) {
					if (!vistos.add(a.texto())) {
						continue;
					}
					java.util.regex.Matcher q = java.util.regex.Pattern.compile("\\((-?[0-9]+), (-?[0-9]+), (-?[0-9]+)\\)$").matcher(a.texto());
					assertTrue(q.find(), "o texto sem o lugar: " + a.texto());
					Miudos2C.Miudo[] w = doMundo.get(q.group(1) + ", " + q.group(2) + ", " + q.group(3));
					assertTrue(w != null, "a mala da busca fora dos destroços do mundo: " + a.texto());
					assertTrue(a.texto().startsWith(w[1].coisa() + " ") || a.texto().startsWith(w[1].coisa() + "("), "a busca diz outra coisa que o mundo põe: "
							+ a.texto() + " (no mundo: " + w[1].coisa() + ")");
					boolean trocou = w[1].coisa() != w[0].coisa();
					assertEquals(trocou, a.texto().contains("(a troca:"), "a troca no texto e no mundo: " + a.texto());
					n.merge(trocou ? "trocadas" : "como a 2C", 1, Integer::sum);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.7 o texto da busca das malas novas dos destroços: %s, todas como o mundo as põe%n", n);
		assertTrue(n.getOrDefault("trocadas", 0) > 0 && n.getOrDefault("como a 2C", 0) > 0, "a amostra sem mala trocada ou sem a da 2C: " + n);
	}

	// ======================================================================================= B.5: o auto de linha nas marcas
	/**
	 * A LISTA DO MAIN (1932658c, o build da 4D) dos autos de linha dos mundos 11 e 22: o lugar, a carga, a via, o deslize, os cones e a
	 * inclinação. Na regra de antes da autoauditoria (as do Carros e das Ruínas), ela sai igual.
	 */
	static final String[] AUTOS_DO_MAIN = {
			"(2049.5, 52.93, 4190.5) trilhos_e_dormentes, a via -2, o deslize 0, 1 cones, incl -4.88",
			"(8933.5, 43.66, 31588.5) trilhos_e_dormentes, a via -4, o deslize 0, 2 cones, incl -0.95",
			"(31755.5, 47.59, 70616.5) bobina, a via 4, o deslize 0, 2 cones, incl -1.67",
			"(39728.5, 45.19, 59732.5) bobina, a via -4, o deslize 0, 0 cones, incl 0.00",
			"(70389.5, 41.74, 14026.5) bobina, a via -4, o deslize 0, 4 cones, incl -0.36",
			"(72087.5, 52.76, 93528.5) bobina, a via 2, o deslize 0, 3 cones, incl 0.36",
			"(83570.5, 54.26, 52217.5) bobina, a via -2, o deslize -6, 0 cones, incl 0.36",
			"(1826.5, 46.16, 32901.5) vazia, a via 4, o deslize -6, 2 cones, incl 1.67",
			"(2342.5, 50.89, 76065.5) vazia, a via 2, o deslize 0, 2 cones, incl -0.36",
			"(21383.5, 54.22, 5030.5) bobina, a via 2, o deslize 6, 1 cones, incl -0.95",
			"(20291.5, 50.19, 41785.5) vazia, a via -2, o deslize 0, 0 cones, incl 0.00",
			"(21333.5, 53.69, 68579.5) trilhos_e_dormentes, a via 2, o deslize 0, 3 cones, incl 0.00",
			"(44133.5, 56.19, 46293.5) trilhos_e_dormentes, a via 2, o deslize 0, 0 cones, incl 0.00",
			"(45691.5, 43.19, 59754.5) dormentes, a via 4, o deslize 0, 0 cones, incl 0.00",
			"(57204.5, 57.19, 51015.5) trilhos_e_dormentes, a via -2, o deslize 0, 0 cones, incl 0.00",
			"(75528.5, 59.19, 46035.5) trilhos_e_dormentes, a via -2, o deslize 0, 0 cones, incl 0.00",
			"(77816.5, 37.59, 93583.5) trilhos, a via -4, o deslize 0, 2 cones, incl 0.95",
			"(93192.5, 45.19, 9084.5) trilhos_e_dormentes, a via -4, o deslize 0, 0 cones, incl 0.00",
			"(95979.5, 47.19, 25523.5) bobina, a via -2, o deslize 0, 0 cones, incl 0.00"};

	static String linha(AutoDeLinhaDoMetro.NoTunel v) {
		Carro c = v.carro();
		return String.format(Locale.ROOT, "(%.1f, %.2f, %.1f) %s, a via %d, o deslize %d, %d cones, incl %.2f", c.x(), c.chao(), c.z(), v.carga(), v.via(),
				v.deslize(), v.cones().size(), c.inclinacao());
	}

	/**
	 * A prova do B.5 com o auto de linha (a volta do integrador: "o objetivo são os dois"): com o terceiro trilho no nível novo e do lado de fora do
	 * trilho da via (o desenho novo), todo auto de linha que a 4R marca fica no túnel, na marca dele (o deslize 0; no main, 3 dos 19 andavam até 6
	 * fileiras porque o terceiro trilho de antes, no lugar do trilho de fora, segurava as rodas); na regra de antes da autoauditoria, a lista do
	 * main, igual.
	 */
	@Test
	void oAutoDeLinhaNasMarcasComOTerceiroTrilhoNovo() {
		List<String> agora = new ArrayList<>();
		List<String> deAntes = new ArrayList<>();
		Map<String, Integer> motivos = new java.util.TreeMap<>();
		int marcas = 0;
		int cones = 0;
		int conesNaVia = 0;
		int conesNaViaAntes = 0;
		int conesAntes = 0;
		for (long sal : new long[] {11, 22}) {
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			for (com.devilsden.ruinas.povoado.Povoados.Povoado mp : MotoDaPoliciaTest.metropoles(r)) {
				com.devilsden.ruinas.cidade.PlantaDoMetro m = r.plantaDaMetropole(mp).metro();
				if (m == null || m.linhas().isEmpty() || com.devilsden.ruinas.estrada.Metro4R.autoDeLinha(m) == null) {
					continue;
				}
				marcas++;
				List<String> ms = new ArrayList<>();
				AutoDeLinhaDoMetro.NoTunel v = AutoDeLinhaDoMetro.calcular(m, ms);
				for (String x : ms) {
					motivos.merge(x, 1, Integer::sum);
				}
				assertTrue(v != null, "o auto de linha sem lugar em (" + mp.x() + ", " + mp.z() + "): " + ms);
				assertEquals(0, v.deslize(), "o auto de linha fora da marca: " + linha(v));
				agora.add(linha(v));
				cones += v.cones().size();
				AutoDeLinhaDoMetro.NoTunel a = RegraDaAutoauditoria.naRegraDeAntes(
						() -> com.devilsden.ruinas.RegraDaAutoauditoria.naRegraDeAntes(() -> AutoDeLinhaDoMetro.calcular(m)));
				deAntes.add(a == null ? "SEM LUGAR" : linha(a));
				for (String cone : AutoDeLinhaDoMetro.CONES_NA_VIA) {
					long bit = AutoDeLinhaDoMetro.TIPO.bit(cone);
					conesNaVia += (v.carro().extras() & bit) != 0 ? 1 : 0;
					conesNaViaAntes += a != null && (a.carro().extras() & bit) != 0 ? 1 : 0;
				}
				conesAntes += a == null ? 0 : a.cones().size();
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.5 o auto de linha com o terceiro trilho novo: %d marcas, %d no túnel, todos no deslize 0; os cones na passarela %d "
				+ "(antes %d), na via %d (antes %d); os motivos %s%n", marcas, agora.size(), cones, conesAntes, conesNaVia, conesNaViaAntes, motivos);
		for (int i = 0; i < agora.size(); i++) {
			if (!agora.get(i).equals(AUTOS_DO_MAIN[i])) {
				System.out.printf(Locale.ROOT, "[medida] B.5    mudou: %s  (no main: %s)%n", agora.get(i), AUTOS_DO_MAIN[i]);
			}
		}
		assertEquals(AUTOS_DO_MAIN.length, marcas, "as marcas da 4R");
		assertEquals(List.of(AUTOS_DO_MAIN), deAntes, "a regra de antes fora da lista do main");
	}
}
