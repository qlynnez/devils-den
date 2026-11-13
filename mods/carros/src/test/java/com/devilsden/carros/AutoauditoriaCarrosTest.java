package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
 * A AUTOAUDITORIA FINAL DA DECORAÇÃO PARTE 3 (13/11/2026), os itens da parte B que são do Carros, cada um com a medida e a prova do limite:
 * <ul>
 * <li>B.3, a carroça "descansando" da 3C: a pega no chão (o .bbmodel na conta do jogo, o jeito do LixaoDaVila4C2Test).</li>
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

	// ======================================================================================= B.5: o terceiro trilho da 4R
	/** A medida: o topo de cada peça do terceiro trilho contra o topo do trilho de fora (px), com a forma e o nível e a rampa do trilho da via. */
	@Test
	void oTerceiroTrilhoContraOTrilhoDeFora() {
		Map<String, Integer> n = new java.util.TreeMap<>();
		long pior = 0;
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
							double desenho = (p[3] == 0 ? 7 : p[3] == 3 ? 3 : 5) / 16.0;
							long antes = Math.round((p[1] + desenho - trilho) * 16);
							long acima = Math.round((p[1] + desenho + p[9] / 16.0 - trilho) * 16);
							// o desenho do terceiro trilho: o trilho dele no topo do da via (0), a tábua 2 px acima, o arrancado 2 px abaixo (os isoladores)
							long esperado = p[3] == 0 ? 2 : p[3] == 3 ? -2 : 0;
							n.merge("antes: forma " + p[3] + ", acima " + antes + " px", 1, Integer::sum);
							n.merge("depois: forma " + p[3] + ", fora do desenho " + (acima - esperado) + " px", 1, Integer::sum);
							pior = Math.max(pior, Math.abs(acima - esperado));
							int via = p[7] - p[8];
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
		System.out.printf(Locale.ROOT, "[medida] B.5 o terceiro trilho contra o trilho de fora: %s; o pior fora do desenho depois: %d px%n", n, pior);
		// o terceiro trilho é reto, e o trilho da via sobe até 2 px dentro do bloco (a rampa do greide): até 2 px fora do desenho (antes, até 16)
		assertTrue(pior <= 2, "o terceiro trilho fora do trilho da via: " + pior + " px");
	}

	// ======================================================================================= B.2: o carro-forte fora da faixa construída
	/**
	 * A prova da B.2 nos mundos da medida da 2ª parte da 4C (33 e 88; a medida inteira usou também o 121 e o 132): as cenas da rodovia são as do
	 * plano menos as do pedaço que não é construído, os mesmos objetos, e nenhuma fica fora.
	 */
	@Test
	void oCarroForteSoNoPedacoDePe() {
		int plano = 0;
		int ficam = 0;
		int saem = 0;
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
						}
					}
					List<CarrosFortes.Cena> daRodovia = CarrosFortes.daRodovia(r, t);
					assertEquals(esperadas, daRodovia, "a lista da rodovia não é a do plano menos as de fora");
					ficam += daRodovia.size();
				}
			}
		}
		DevilsDenCarros.esquecerOMundo();
		System.out.printf(Locale.ROOT, "[medida] B.2 o carro-forte arrombado: %d cenas no plano, %d no pedaço de pé, %d saem (fora da faixa construída)%n", plano,
				ficam, saem);
		assertTrue(saem > 0 && ficam > 0, "a amostra sem cena de fora ou sem cena de pé");
	}

	// ======================================================================================= B.6: a célula do meio em cima da fita
	/** A prova da B.6: o carro da fila em cima da fita com a célula do meio numa célula dela ganha a célula de cima (a fita fica). */
	@Test
	void aCelulaDoMeioAcimaDaFita() {
		int naFita = 0;
		for (long sal : new long[] {11, 22}) {
			com.devilsden.ruinas.estrada.Rodovias r = ComposicoesTest.mundo(sal);
			for (com.devilsden.ruinas.povoado.Povoados.Povoado cidade : Frente4C2Test.cidades(r)) {
				List<com.devilsden.ruinas.estrada.Rua4R.FitaDePregos> fitas = com.devilsden.ruinas.estrada.Rua4R.fitasDePregos(r, cidade);
				for (com.devilsden.ruinas.estrada.Bloqueios.Bloqueio b : r.bloqueios(cidade).lista()) {
					java.util.Set<Long> daFita = new java.util.HashSet<>();
					for (com.devilsden.ruinas.estrada.Rua4R.FitaDePregos f : fitas) {
						if (f.bloqueio() == b) {
							for (int[] k : f.celulas()) {
								daFita.add(((long) k[0] << 32) ^ (k[1] & 0xFFFFFFFFL));
							}
						}
					}
					for (CarroNaFita.Cena cena : CarroNaFita.daCidade(r, cidade, b)) {
						Carro e = cena.entra();
						if (!daFita.contains(((long) e.mestreX() << 32) ^ (e.mestreZ() & 0xFFFFFFFFL))) {
							continue;
						}
						naFita++;
						Pegada.Celula acima = Estacionar.acimaDaFita(e);
						assertTrue(acima != null && acima.y() == e.mestreY() + 1 && acima.x() == e.mestreX() && acima.z() == e.mestreZ(),
								"sem a célula de cima da fita: " + e);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] B.6 os carros da fita com a célula do meio numa célula dela: %d, todos com a célula de cima%n", naFita);
		assertTrue(naFita > 0, "nenhum carro com o meio na fita (a medida da 4C2 achou 18)");
	}
}
