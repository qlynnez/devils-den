package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.VagoesDoMetro.Cena;
import com.devilsden.carros.VagoesDoMetro.NoMetro;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Arrancado;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Desabamento;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.estrada.CantosDoLastro;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PlanoDoMetro;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * OS TRENS PARADOS DO METRÔ (M4A1c: VagoesDoMetro e o VAGAO_DO_METRO), pela conta, nas 48 cidades de teste do metrô (as do
 * PlantaDoMetroTest das Ruínas: raio de 465 a 520, uma em quatro num relevo acidentado). Confere o contrato e imprime as medidas
 * ([medida], em docs/arquitetura/11-o-metro.md):
 * - o vagão cabe no vão (a largura e o alto da ficha contra as medidas do metrô);
 * - os pivôs dos truques no topo do trilho da fileira deles, a até 1 px (as rodas, o degrau do trilho);
 * - NENHUM ponto do volume de nenhum vagão (as caixas da colisão com a PELE em cima) dentro de um bloco sólido do plano do
 *   metrô (PlanoDoMetro, coluna a coluna, com a altura de verdade de cada bloco), menos o quanto a caixa pode entrar na via
 *   (6 px no trilho, 10 px fora dele), medido até o topo da pilha da via na coluna; nenhum fora do metrô (a terra do mundo); o
 *   bloco do meio sempre com uma célula de ar na coluna dele;
 * - a trava e o teste recusam o vagão posto meio bloco abaixo (dentro da via) e o erguido até o teto;
 * - nenhum vagão encosta noutro; nenhum no desabamento, na ponta da estação que caiu, nem com um truque em cima do trilho
 *   arrancado (menos o do descarrilado);
 * - a ordem dos chunks não muda nada (instâncias novas, os chunks embaralhados);
 * - as contagens (os trens por linha, os vagões por trem, as cenas, as cabines nas pontas, as portas, a faixa da cor da linha).
 * O sólido de cada bloco e a amostra do volume são feitos aqui de novo, em px e de 2 em 2 px (a trava do VagoesDoMetro amostra
 * o mesmo volume de 1/4 em 1/4 de bloco e de 1/8 na altura). Os dois seguem a mesma regra (o topo da pilha da via): o teste dos
 * vagões rebaixados confere que nenhum dos dois é cego a ela.
 */
class VagoesDoMetroTest {
	static final Povoados POVOADOS = new Povoados(91, (x, z) -> false);
	static final double[] PESOS = {25, 25, 25, 25};

	/** O relevo de teste (o do PlantaDaMetropoleTest) ou um mais acidentado (o mesmo do PlantaDoMetroTest). */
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

	/** Uma cidade de teste: a metrópole, se é acidentada, o metrô e a conta dos vagões. */
	record Cidade(Povoado metropole, boolean acidentada, PlantaDoMetro metro, VagoesDoMetro.Conta conta) {
	}

	private static List<Cidade> cidades;

	/** Solta as cidades no fim (a classe fica carregada até o fim dos testes do mod; a integração do M4A2). */
	@AfterAll
	static synchronized void soltar() {
		cidades = null;
		VagoesDoMetro.esquecer();
	}

	static synchronized List<Cidade> cidades() {
		if (cidades == null) {
			cidades = new ArrayList<>();
			for (int i = 0; i < 48; i++) {
				Povoado m = metropole(465 + (i * 7) % 56, 1000 + i * 37L);
				boolean acidentada = i % 4 == 3;
				PlantaDoMetro metro = planta(m, acidentada).metro();
				assertNotNull(metro, "a cidade " + i + " sem metrô");
				cidades.add(new Cidade(m, acidentada, metro, VagoesDoMetro.conta(metro)));
			}
		}
		return cidades;
	}

	/** Os vagões de todas as cidades, com a cidade de cada um. */
	private static List<Object[]> todos() {
		List<Object[]> t = new ArrayList<>();
		for (Cidade c : cidades()) {
			for (NoMetro v : c.conta().vagoes) {
				t.add(new Object[] {c, v});
			}
		}
		return t;
	}

	// ============================================================================================== a ficha
	@Test
	void oVagaoCabeNoVaoDoMetro() {
		// a largura no vão (±1,45 do eixo da via; o vão de 0,05 da borda da plataforma) e o alto: na cota mais alta (a via
		// contínua: a borda do passo até 17 px acima do Y do túnel, o meio da fileira em Y + 7/8 mais 1 px da rampa e o
		// arredondamento; o topo do trilho 3 px acima), o teto do vagão abaixo da luminária velha do túnel raso (Y + 11/16 + 5)
		TipoDeCarro t = TipoDeCarro.VAGAO_DO_METRO;
		assertTrue(t.largura / 32.0 <= 1.45, "a meia largura: " + t.largura / 32.0);
		double topoDoTrilho = 17 / 16.0 + 3 / 16.0;
		double luminaria = 5 + 11 / 16.0;
		assertTrue(topoDoTrilho + t.alturaMaxima() / 16.0 < luminaria, "o alto: " + (topoDoTrilho + t.alturaMaxima() / 16.0));
		assertTrue(t.deTrilho(), "de trilho");
		assertFalse(t.categoria.daRua(), "nunca na rua");
		assertEquals(t.comprimento + 16, t.passo, "o passo é o corpo + 16");
		System.out.printf("[medida] vagão do metrô: %d x %d x %d px; a folga do alto na cota mais alta, %.2f bloco%n", t.comprimento, t.largura,
				t.alturaMaxima(), luminaria - topoDoTrilho - t.alturaMaxima() / 16.0);
	}

	// ========================================================================================== as rodas
	@Test
	void osPivosFicamNoTopoDoTrilho() {
		double maiorPivo = 0;
		double maiorRoda = 0;
		double maiorBitola = 0;
		int pivos = 0;
		for (Object[] o : todos()) {
			Cidade cd = (Cidade) o[0];
			NoMetro v = (NoMetro) o[1];
			if (!v.noTrilho()) {
				continue;
			}
			Linha l = cd.metro().linhas().get(v.linha());
			Carro c = v.carro();
			double b = c.tipo().truque / 16.0;
			for (double pz : new double[] {-b, b}) {
				double[] w = Trens.noMundo(c, 0, 0, pz);
				double s = VagoesDoMetro.fileira(l, w[0], w[2]);
				double d = Math.abs(w[1] - VagoesDoMetro.trilho(l, s));
				maiorPivo = Math.max(maiorPivo, d);
				assertTrue(d <= 1 / 16.0 + 1e-9, "o pivô fora do topo do trilho (" + d * 16 + " px): " + v);
				pivos++;
				// as rodas: os dois eixos do truque (a 13 px do pivô), cada um nos dois trilhos (a 12 px do eixo da via), com o giro
				// e a inclinação do truque (o Mecanismo: ele segue o trilho debaixo dos eixos, a via contínua)
				int k = pz < 0 ? 0 : 1;
				for (double eixo : Trens.eixosDoTruque(c.tipo())) {
					for (double x : new double[] {-TipoDeCarro.MEIA_BITOLA, TipoDeCarro.MEIA_BITOLA}) {
						double[] r = Trens.noTruque(c, v.mecanismo(), k, x, -c.tipo().raioDaRoda, eixo);
						double sr = VagoesDoMetro.fileira(l, r[0], r[2]);
						double dr = Math.abs(r[1] - VagoesDoMetro.trilho(l, sr));
						maiorRoda = Math.max(maiorRoda, dr);
						// a via contínua: o trilho sobe sem degrau de fileira a fileira, e a roda fica a menos de 1 px dele
						if (dr > 1 / 16.0 + 1e-9) {
							StringBuilder perto = new StringBuilder();
							for (int q = (int) Math.floor(sr) - 6; q <= (int) Math.floor(sr) + 6; q++) {
								perto.append(q).append(':').append(l.bordaAntes(q)).append(' ');
							}
							double sPivo = VagoesDoMetro.fileira(l, w[0], w[2]);
							assertTrue(false, "a roda fora do trilho (" + dr * 16 + " px) em s=" + sr + " (o pivô em " + sPivo + ", a roda em y=" + r[1]
									+ ", o trilho " + VagoesDoMetro.trilho(l, sr) + ", o pivô em y=" + w[1] + " e o trilho dele " + VagoesDoMetro.trilho(l, sPivo)
									+ "; as bordas " + perto + "): " + v);
						}
						double lado = l.norteSul() ? r[0] - l.eixo() - 0.5 : r[2] - l.eixo() - 0.5;
						double bitola = Math.abs(Math.abs(lado - v.via()) - TipoDeCarro.MEIA_BITOLA / 16.0);
						maiorBitola = Math.max(maiorBitola, bitola);
						assertTrue(bitola < 0.01, "a roda fora da bitola: " + v);
					}
				}
			}
		}
		assertTrue(pivos > 400, "pivôs no trilho: " + pivos);
		System.out.printf("[medida] metrô: %d pivôs de truque no trilho, a maior diferença %.3f px; as rodas, %.2f px (a via contínua); a bitola, %.4f%n",
				pivos, maiorPivo * 16, maiorRoda * 16, maiorBitola);
	}

	// ======================================================================================= o vão do metrô
	private static long chave(int a, int b) {
		return (long) a << 32 ^ (b & 0xFFFFFFFFL);
	}

	/** O material final do bloco y da coluna (a última faixa que o cobre, na ordem de escrita; o LIMPAR_ACIMA abre o céu). */
	private static Faixa material(Coluna col, int y, boolean[] fora) {
		Faixa achada = null;
		boolean coberto = false;
		for (Faixa f : col.faixas()) {
			if (f.material() == PlanoDoMetro.Material.LIMPAR_ACIMA) {
				if (y >= f.y0()) {
					achada = null;
					coberto = true;
				}
			} else if (f.y0() <= y && y <= f.y1()) {
				achada = f;
				coberto = true;
			}
		}
		fora[0] = !coberto;
		return achada;
	}

	/** O sólido do material dentro do bloco: {de, até}, em px (0 a 16), pela forma do bloco do jogo; null, o ar. */
	private static int[] solidoEmPx(Faixa f) {
		int v = f.v();
		switch (f.material()) {
			case AR:
				return null;
			case LASTRO:
				return new int[] {0, 2 * Math.max(1, Math.min(8, v))};
			case LASTRO_INCLINADO:
				// a beira da via (08/10/2026): até o canto mais alto
				return new int[] {0, CantosDoLastro.topo(PlanoDoMetro.nivelDoInclinado(v), PlanoDoMetro.cantosDoInclinado(v))};
			case TRILHO:
				// a via contínua: o lastro até a borda mais alta (o nível e a rampa), o dormente (1 px) e o boleto (2 px); só os
				// dormentes, sem o boleto; só o lastro (08/10/2026), nenhum dos dois
				int estado = PlanoDoMetro.estadoDoTrilho(v);
				return new int[] {0, GeometriaDoTrilho.nivelDaAltura(false, PlanoDoMetro.alturaDoTrilho(v))
						+ Math.abs(GeometriaDoTrilho.rampaDaAltura(false, PlanoDoMetro.alturaDoTrilho(v)))
						+ (estado == PlanoDoMetro.TRILHO_INTEIRO ? 3 : estado == PlanoDoMetro.SO_DORMENTES ? 1 : 0)};
			case LAJE_DE_CALCADA, BORDA, LAJE_DE_CONCRETO, LAJE_DE_ENTULHO:
				return v == 0 ? new int[] {0, 8} : v == 1 ? new int[] {8, 16} : new int[] {0, 16};
			case LUMINARIA:
				return new int[] {11, 16};
			case LUMINARIA_DE_TETO:
				return (v >> 1) == 0 ? new int[] {13, 16} : (v >> 1) == 1 ? new int[] {7, 16} : new int[] {0, 3};
			default:
				return new int[] {0, 16};
		}
	}

	/** A coluna (x, z) do plano do metrô da cidade (o plano de cada chunk feito uma vez e guardado em 'chunks'), ou null. */
	private static Coluna coluna(PlantaDoMetro metro, Map<Long, Map<Long, Coluna>> chunks, int bx, int bz) {
		int cx = Math.floorDiv(bx, 16);
		int cz = Math.floorDiv(bz, 16);
		Map<Long, Coluna> doChunk = chunks.computeIfAbsent(chave(cx, cz), ch -> {
			Map<Long, Coluna> mapa = new HashMap<>();
			for (Coluna col : PlanoDoMetro.doChunk(metro, cx * 16, cz * 16).colunas()) {
				mapa.put(chave(col.x(), col.z()), col);
			}
			return mapa;
		});
		return doChunk.get(chave(bx, bz));
	}

	/** É a via (o lastro, o trilho)? */
	private static boolean via(Faixa f) {
		return f != null && (f.material() == PlanoDoMetro.Material.LASTRO || f.material() == PlanoDoMetro.Material.LASTRO_INCLINADO
				|| f.material() == PlanoDoMetro.Material.TRILHO);
	}

	/**
	 * O topo da via (px acima do pé do bloco by) na coluna, do bloco by (o sólido s, a via) para cima: o bloco de cima conta
	 * enquanto ele também é a via e começa no pé (o trilho de nível 0 ou 1 em cima do lastro cheio). Com 'pilha' falso, só o
	 * próprio bloco (o jeito de antes da revisão de 07/10/2026: cego ao trilho de cima).
	 */
	private static double topoDaViaEmPx(Coluna col, int by, int[] s, boolean pilha) {
		double topo = s[1];
		for (int k = 1; pilha && topo >= 16 * k - 1e-6; k++) {
			boolean[] fora = new boolean[1];
			Faixa f = material(col, by + k, fora);
			int[] acima = fora[0] || !via(f) ? null : solidoEmPx(f);
			if (acima == null || acima[0] > 0) {
				break;
			}
			topo = 16 * k + acima[1];
		}
		return topo;
	}

	/**
	 * Os pontos do volume do vagão (as caixas da colisão, TipoDeCarro.caixas, com a PELE em cima, postas na pose: Postura) que
	 * reprovam, amostrados de 2 em 2 px contra o plano do metrô (as colunas que o ObrasDoMetro escreve): dentro do sólido de um
	 * bloco, menos o que entra na via até a 'tolerancia' (blocos) abaixo do topo dela (topoDaViaEmPx, com 'pilha'); numa coluna
	 * fora do plano (a terra do mundo). 'erros' (até 12) e 'maiorAfunda' (o quanto a caixa entrou na via, no máximo) podem ser
	 * null.
	 */
	private static int pontosDentro(Cidade cd, Map<Long, Map<Long, Coluna>> chunks, Carro c, double tolerancia, boolean pilha, List<String> erros,
			double[] maiorAfunda, long[] pontos) {
		Postura.Matriz m = Postura.matriz(c);
		int errados = 0;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			double alto = k[4] + VagoesDoMetro.PELE;
			int nx = (int) Math.ceil((k[3] - k[0]) * 8);
			int ny = (int) Math.ceil((alto - k[1]) * 8);
			int nz = (int) Math.ceil((k[5] - k[2]) * 8);
			for (int i = 0; i <= nx; i++) {
				for (int j = 0; j <= ny; j++) {
					for (int q = 0; q <= nz; q++) {
						double mx = k[0] + 1e-4 + (k[3] - k[0] - 2e-4) * i / nx;
						double my = k[1] + 1e-4 + (alto - k[1] - 2e-4) * j / ny;
						double mz = k[2] + 1e-4 + (k[5] - k[2] - 2e-4) * q / nz;
						double[] w = m.noMundo(mx, my, mz);
						double x = c.x() + w[0];
						double y = c.chao() + w[1];
						double z = c.z() + w[2];
						if (pontos != null) {
							pontos[0]++;
						}
						int bx = (int) Math.floor(x);
						int by = (int) Math.floor(y);
						int bz = (int) Math.floor(z);
						Coluna col = coluna(cd.metro(), chunks, bx, bz);
						boolean[] fora = new boolean[1];
						Faixa f = col == null ? null : material(col, by, fora);
						if (col == null || fora[0]) {
							errados++;
							if (erros != null && erros.size() < 12) {
								erros.add("fora do metrô em (" + bx + ", " + by + ", " + bz + "): " + c);
							}
							continue;
						}
						int[] s = f == null ? null : solidoEmPx(f);
						if (s == null) {
							continue;
						}
						double dentro = (y - by) * 16;
						if (dentro < s[0] - 1e-6 || dentro > s[1] + 1e-6) {
							continue;
						}
						double afunda = by + topoDaViaEmPx(col, by, s, pilha) / 16.0 - y;
						if (via(f) && afunda <= tolerancia + 1e-9) {
							if (maiorAfunda != null) {
								maiorAfunda[0] = Math.max(maiorAfunda[0], afunda);
							}
							continue;
						}
						errados++;
						if (erros != null && erros.size() < 12) {
							erros.add(f.material() + " em (" + bx + ", " + by + ", " + bz + ") a " + String.format("%.2f", afunda * 16) + " px: " + c);
						}
					}
				}
			}
		}
		return errados;
	}

	/** A tolerância (blocos) de quanto a caixa do vagão entra na via: 6 px no trilho (e o tombado), 10 px fora dele. */
	private static double tolerancia(NoMetro v) {
		return (v.noTrilho() || v.tombado() ? 6.01 : VagoesDoMetro.AFUNDA_FORA + 6.01) / 16.0;
	}

	/**
	 * A folga do teto (blocos) na coluna do meio: do alto da caixa (o chão mais a altura do tipo) ao pé do primeiro bloco cheio
	 * acima dele (a coluna fora do plano, a terra do mundo, é cheia).
	 */
	private static double folgaDoTeto(Cidade cd, Map<Long, Map<Long, Coluna>> chunks, Carro c) {
		double alto = c.chao() + c.tipo().alturaMaxima() / 16.0;
		Coluna col = coluna(cd.metro(), chunks, c.mestreX(), c.mestreZ());
		for (int y = (int) Math.floor(alto); y < alto + 32; y++) {
			boolean[] fora = new boolean[1];
			Faixa f = material(col, y, fora);
			int[] s = fora[0] ? new int[] {0, 16} : f == null ? null : solidoEmPx(f);
			if (s != null && y + s[0] / 16.0 > alto - 1e-6) {
				return y + s[0] / 16.0 - alto;
			}
		}
		return Double.NaN;
	}

	/**
	 * O VÃO: o volume de cada vagão contra o plano do metrô (pontosDentro). Um ponto dentro do sólido de um bloco reprova,
	 * menos a caixa do vagão no trilho que entra até 6 px na via, abaixo do topo da pilha dela (a caixa vai do trilho para cima na
	 * largura toda, mas o vagão de verdade só desce até ali nas rodas: o quadro do truque fica a 2 px, o equipamento a 6, a saia a
	 * 12; na rampa, a beira do truque e a ponta ficam abaixo do degrau do trilho da fileira delas) e a do vagão fora do trilho,
	 * até 10 px (mais o AFUNDA_FORA); o ponto numa coluna fora do plano (a terra do mundo) reprova. Medido: o quanto a caixa
	 * entra, no máximo.
	 */
	@Test
	void nenhumVagaoEntraNumBlocoDoMetro() {
		long[] pontos = new long[1];
		int vagoes = 0;
		List<String> erros = new ArrayList<>();
		Map<String, Integer> porCena = new TreeMap<>();
		double menorFolgaDoTeto = Double.MAX_VALUE;
		double[] maiorAfunda = new double[2];
		for (Cidade cd : cidades()) {
			Map<Long, Map<Long, Coluna>> chunks = new HashMap<>();
			for (NoMetro v : cd.conta().vagoes) {
				vagoes++;
				Carro c = v.carro();
				double[] afundou = new double[1];
				int erradosAqui = pontosDentro(cd, chunks, c, tolerancia(v), true, erros, afundou, pontos);
				int qual = v.noTrilho() || v.tombado() ? 0 : 1;
				maiorAfunda[qual] = Math.max(maiorAfunda[qual], afundou[0]);
				porCena.merge(v.cena() + (v.tombado() ? " (tombado)" : v.noTrilho() ? "" : " (fora do trilho)"), 1, Integer::sum);
				// o bloco do meio: a coluna do meio tem uma célula da Pegada no ar do plano (o Estacionar põe a ficha ali)
				boolean temAr = false;
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					if (cel.x() == c.mestreX() && cel.z() == c.mestreZ()) {
						Coluna col = coluna(cd.metro(), chunks, cel.x(), cel.z());
						boolean[] fora = new boolean[1];
						Faixa f = col == null ? null : material(col, cel.y(), fora);
						temAr |= col != null && !fora[0] && (f == null || f.material() == PlanoDoMetro.Material.AR);
					}
				}
				assertTrue(temAr, "a coluna do meio sem uma célula de ar: " + c);
				// a folga do teto do vagão no trilho: o ponto mais alto até o fundo do teto (o primeiro bloco cheio da coluna do meio)
				if (v.noTrilho()) {
					menorFolgaDoTeto = Math.min(menorFolgaDoTeto, folgaDoTeto(cd, chunks, c));
				}
				assertEquals(0, erradosAqui, "pontos do vagão dentro do metrô (" + v.cena() + "): " + erros);
			}
		}
		assertTrue(vagoes > 200, "vagões: " + vagoes);
		System.out.printf("[medida] metrô, o vão: %d vagões (%s), %d pontos do volume conferidos no plano, nenhum num bloco; a caixa entra na via "
				+ "(até o topo da pilha dela) até %.2f px (no trilho) e %.2f px (fora dele); a menor folga do teto no meio do vagão, %.2f bloco%n", vagoes, porCena,
				pontos[0], maiorAfunda[0] * 16, maiorAfunda[1] * 16, menorFolgaDoTeto);
	}

	/**
	 * A TRAVA NÃO É CEGA (⛑ 07/10/2026, a revisão): a trava (VagoesDoMetro.Vao) e a conta do teste medem o quanto a caixa entra
	 * na via até o topo da PILHA dela na coluna (o trilho de nível 0 ou 1 fica no bloco de cima do lastro cheio: medido só até o
	 * topo do próprio bloco, o ponto no lastro de baixo parecia raso). Cada vagão posto no trilho: cabe; meio bloco abaixo (a
	 * caixa 8 px dentro da via, debaixo dos pivôs) e erguido até o teto (4 px dentro do bloco cheio de cima, na coluna do meio),
	 * os dois recusam. Medido: quantos dos rebaixados o jeito de antes (só o bloco) aceitaria.
	 */
	@Test
	void aTravaRecusaOVagaoAfundadoNaViaOuErguidoAteOTeto() {
		int vagoes = 0;
		int cegos = 0;
		double menorFolga = Double.MAX_VALUE;
		double maiorFolga = 0;
		for (Cidade cd : cidades()) {
			VagoesDoMetro.Vao vao = new VagoesDoMetro.Vao(cd.metro());
			Map<Long, Map<Long, Coluna>> chunks = new HashMap<>();
			for (NoMetro v : cd.conta().vagoes) {
				if (!v.noTrilho()) {
					continue;
				}
				vagoes++;
				Carro c = v.carro();
				double tol = tolerancia(v);
				assertTrue(vao.cabe(c, VagoesDoMetro.AFUNDA_NO_TRILHO), "a trava recusa o vagão posto: " + c);
				Carro baixo = c.comChao(c.chao() - 0.5);
				assertFalse(vao.cabe(baixo, VagoesDoMetro.AFUNDA_NO_TRILHO), "a trava aceitou o vagão meio bloco abaixo, dentro da via: " + v);
				assertTrue(pontosDentro(cd, chunks, baixo, tol, true, null, null, null) > 0, "o teste aceitou o vagão meio bloco abaixo: " + v);
				cegos += pontosDentro(cd, chunks, baixo, tol, false, null, null, null) == 0 ? 1 : 0;
				double folga = folgaDoTeto(cd, chunks, c);
				assertFalse(Double.isNaN(folga), "sem teto em cima do vagão: " + v);
				menorFolga = Math.min(menorFolga, folga);
				maiorFolga = Math.max(maiorFolga, folga);
				Carro alto = c.comChao(c.chao() + folga + 4 / 16.0);
				assertFalse(vao.cabe(alto, VagoesDoMetro.AFUNDA_NO_TRILHO), "a trava aceitou o vagão erguido até o teto: " + v);
				assertTrue(pontosDentro(cd, chunks, alto, tol, true, null, null, null) > 0, "o teste aceitou o vagão erguido até o teto: " + v);
			}
		}
		assertTrue(vagoes > 200, "vagões no trilho: " + vagoes);
		// desde a via contínua (07/10/2026) o dono nunca fica no nível 0 ou 1 em cima do lastro cheio (GeometriaDoTrilho.linhaDoDono:
		// de 2 a 17 px), o caso que deixava o jeito de antes cego; 'cegos' fica como medida (0 é o esperado agora), e a trava com a
		// pilha continua por garantia
		System.out.printf("[medida] metrô, a trava: %d vagões no trilho; todos recusados meio bloco abaixo e erguidos até o teto (a folga dele, de %.2f a "
				+ "%.2f bloco, mais 4 px); medindo só até o topo do próprio bloco, %d dos rebaixados passariam%n", vagoes, menorFolga, maiorFolga, cegos);
	}

	// ======================================================================================= nada se encosta
	@Test
	void nenhumVagaoEncostaNoutro() {
		int pares = 0;
		for (Cidade cd : cidades()) {
			List<NoMetro> vs = cd.conta().vagoes;
			for (int i = 0; i < vs.size(); i++) {
				double[] ai = altura(vs.get(i).carro());
				Trens.Caixa a = Trens.caixa(vs.get(i).carro());
				for (int j = i + 1; j < vs.size(); j++) {
					double[] aj = altura(vs.get(j).carro());
					pares++;
					boolean junto = ai[1] > aj[0] && aj[1] > ai[0] && a.cruza(Trens.caixa(vs.get(j).carro()), 0);
					assertFalse(junto, "dois vagões encostados: " + vs.get(i) + " e " + vs.get(j));
				}
			}
		}
		System.out.printf("[medida] metrô: %d pares de vagões da mesma cidade, nenhum encostado%n", pares);
	}

	/** O mais baixo e o mais alto das caixas da colisão do vagão, no mundo. */
	private static double[] altura(Carro c) {
		double y0 = Double.MAX_VALUE;
		double y1 = -Double.MAX_VALUE;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double y = Trens.noMundo(c, k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5])[1];
				y0 = Math.min(y0, y);
				y1 = Math.max(y1, y);
			}
		}
		return new double[] {y0, y1};
	}

	// ============================================================================== o desabamento e o arrancado
	@Test
	void nuncaNoDesabamentoNemNaPontaCaidaNemComOTruqueNoArrancado() {
		int naCausa = 0;
		int descarrilados = 0;
		int contraOEntulho = 0;
		double maiorFolga = 0;
		double menorFolga = Double.MAX_VALUE;
		for (Object[] o : todos()) {
			Cidade cd = (Cidade) o[0];
			NoMetro v = (NoMetro) o[1];
			PlantaDoMetro m = cd.metro();
			Linha l = m.linhas().get(v.linha());
			double[] e = Trens.caixa(v.carro()).envelope();
			double sa = l.norteSul() ? e[1] - l.base() : e[0] - l.base();
			double sb = l.norteSul() ? e[3] - l.base() : e[2] - l.base();
			int a = (int) Math.floor(sa);
			int b = (int) Math.floor(sb - 1e-9);
			assertTrue(a > l.de() && b < l.ate(), "o vagão passa do para-choque: " + v);
			for (Desabamento d : m.desabamentos()) {
				if (d.linha() == l.numero()) {
					// a fileira de fora (o vergalhão pendurado, o cone do entulho) também
					assertFalse(b >= d.s0() - 1 && a <= d.s1() + 1, "o vagão no desabamento: " + v + " em " + d);
				}
			}
			for (Estacao est : m.estacoesDa(l.numero())) {
				if (est.pontaCaida() != 0) {
					int de = est.s() + est.pontaCaida() * (PlantaDoMetro.MEIA_CAIXA - est.pontaComprimento());
					int ate = est.s() + est.pontaCaida() * (PlantaDoMetro.MEIA_CAIXA - 1);
					assertFalse(b >= Math.min(de, ate) && a <= Math.max(de, ate), "o vagão na ponta caída: " + v);
				}
			}
			// os truques de quem está no trilho: as fileiras das rodas (o pivô ± 20 px) fora do trilho arrancado
			Carro c = v.carro();
			double base = c.tipo().truque / 16.0;
			for (int k = 0; k < 2; k++) {
				double[] w = Trens.noMundo(c, 0, 0, k == 0 ? -base : base);
				double s = VagoesDoMetro.fileira(l, w[0], w[2]);
				boolean noArrancado = false;
				for (int f = (int) Math.floor(s - 20 / 16.0); f <= (int) Math.floor(s + 20 / 16.0); f++) {
					noArrancado |= m.arrancadoEm(l.numero(), f) != null;
				}
				if (v.noTrilho()) {
					assertFalse(noArrancado, "o truque no trilho arrancado: " + v);
				} else if (k == 0 && v.cena() == Cena.DESCARRILADO && v.indice() == 0) {
					naCausa += noArrancado ? 1 : 0;
				}
			}
			if (v.cena() == Cena.DESCARRILADO && v.indice() == 0) {
				descarrilados++;
			}
			if (v.cena() == Cena.NO_DESABAMENTO && v.indice() == 0) {
				// o engate da frente a um palmo da fileira de fora do desabamento mais perto, do lado de lá do trem
				double frente = v.sentido() > 0 ? sb : sa;
				double folga = Double.MAX_VALUE;
				for (Desabamento d : m.desabamentos()) {
					if (d.linha() == l.numero()) {
						double ate = v.sentido() > 0 ? d.s0() - 1 - frente : frente - (d.s1() + 2);
						if (ate >= -1e-9) {
							folga = Math.min(folga, ate);
						}
					}
				}
				contraOEntulho++;
				assertTrue(folga < 1.5, "o trem do desabamento longe do entulho: " + folga + " " + v);
				maiorFolga = Math.max(maiorFolga, folga);
				menorFolga = Math.min(menorFolga, folga);
			}
		}
		System.out.printf("[medida] metrô: %d descarrilados (%d com o truque da frente no trilho arrancado); %d trens contra o entulho, a caixa da "
				+ "frente de %.2f a %.2f bloco da fileira de fora%n", descarrilados, naCausa, contraOEntulho, menorFolga, maiorFolga);
	}

	// ==================================================================================== a ordem dos chunks
	@Test
	void aOrdemDosChunksNaoMudaNada() {
		int cidadesVistas = 0;
		int chunks = 0;
		int vagoes = 0;
		Random embaralhar = new Random(17);
		for (Cidade cd : cidades()) {
			if (cd.conta().vagoes.isEmpty() || cidadesVistas >= 6) {
				continue;
			}
			cidadesVistas++;
			Set<NoMetro> referencia = new HashSet<>(cd.conta().vagoes);
			// os chunks que os vagões tocam (com o alcance), numa ordem qualquer, numa planta nova e sem nada guardado
			Set<Long> deles = new HashSet<>();
			for (NoMetro v : referencia) {
				for (Pegada.Celula cel : Pegada.celulas(v.carro())) {
					deles.add(chave(Math.floorDiv(cel.x(), 16), Math.floorDiv(cel.z(), 16)));
				}
			}
			List<Long> ordem = new ArrayList<>(deles);
			Collections.shuffle(ordem, embaralhar);
			VagoesDoMetro.esquecer();
			PlantaDoMetro nova = planta(cd.metropole(), cd.acidentada()).metro();
			Set<NoMetro> vistos = new HashSet<>();
			for (long k : ordem) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				chunks++;
				for (NoMetro v : VagoesDoMetro.doRetangulo(nova, cx * 16, cz * 16, cx * 16 + 15, cz * 16 + 15)) {
					vistos.add(v);
				}
			}
			assertEquals(referencia, vistos, "outra ordem de chunks, outros vagões");
			vagoes += vistos.size();
		}
		VagoesDoMetro.esquecer();
		assertTrue(cidadesVistas >= 4, "cidades com vagões: " + cidadesVistas);
		System.out.printf("[medida] metrô, a ordem dos chunks: %d cidades, %d chunks embaralhados (planta nova): os mesmos %d vagões%n", cidadesVistas,
				chunks, vagoes);
	}

	// =========================================================================================== as contagens
	@Test
	void asContagensDeCadaCidade() {
		int linhas = 0;
		int pedidos = 0;
		int trens = 0;
		int[] porLinha = new int[3];
		int[] porTamanho = new int[VagoesDoMetro.MAIS_VAGOES + 1];
		Map<Cena, Integer> cenas = new TreeMap<>();
		int tombados = 0;
		int trocas = 0;
		int encurtados = 0;
		int[] portas = new int[VagoesDoMetro.Porta.values().length];
		int[] ferrugem = new int[4];
		int[] vidros = new int[3];
		int amassados = 0;
		int vagoes = 0;
		int[] falhas = new int[3];
		for (Cidade cd : cidades()) {
			for (int k = 0; k < 3; k++) {
				falhas[k] += cd.conta().falhas[k];
			}
			PlantaDoMetro m = cd.metro();
			VagoesDoMetro.Conta conta = cd.conta();
			linhas += m.linhas().size();
			pedidos += conta.pedidos;
			trocas += conta.trocas;
			encurtados += conta.encurtados;
			// os trens: os vagões de cada um, em ordem (o 0, o da frente)
			Map<Integer, List<NoMetro>> porTrem = new TreeMap<>();
			for (NoMetro v : conta.vagoes) {
				porTrem.computeIfAbsent(v.trem(), k -> new ArrayList<>()).add(v);
			}
			int[] daLinha = new int[m.linhas().size()];
			for (List<NoMetro> t : porTrem.values()) {
				trens++;
				daLinha[t.get(0).linha()]++;
				porTamanho[t.size()]++;
				cenas.merge(t.get(0).cena(), 1, Integer::sum);
				assertTrue(t.size() >= VagoesDoMetro.MENOS_VAGOES && t.size() <= VagoesDoMetro.MAIS_VAGOES, "o tamanho do trem: " + t.size());
				for (int k = 0; k < t.size(); k++) {
					NoMetro v = t.get(k);
					assertEquals(k, v.indice(), "a ordem dos vagões");
					boolean ponta = k == 0 || k == t.size() - 1;
					boolean cabine = (v.carro().extras() & TipoDeCarro.VAGAO_DO_METRO.bit("cabine")) != 0;
					boolean testa = (v.carro().extras() & TipoDeCarro.VAGAO_DO_METRO.bit("testa")) != 0;
					assertTrue(cabine != testa, "a ponta da frente: a cabine ou a passagem, uma só");
					assertEquals(ponta, cabine, "a cabine só nas pontas do trem (" + k + " de " + t.size() + ")");
					// o último é a cabine virada: a frente dele para trás do trem
					assertEquals(k == t.size() - 1 ? -t.get(0).sentido() : t.get(0).sentido(), v.sentido(), "o sentido do vagão " + k);
					tombados += v.tombado() ? 1 : 0;
				}
			}
			for (int n : daLinha) {
				porLinha[Math.min(2, n)]++;
			}
			for (NoMetro v : conta.vagoes) {
				vagoes++;
				Carro c = v.carro();
				Linha l = m.linhas().get(v.linha());
				// a faixa na cor da linha (o tom: ±4 por canal e até 12% de poeira)
				int base = Pinturas.LINHAS_DO_METRO[l.cor()];
				for (int k = 16; k >= 0; k -= 8) {
					assertTrue(Math.abs(((c.cor2() >> k) & 255) - ((base >> k) & 255)) <= 30, "a faixa fora da cor da linha: " + c);
				}
				ferrugem[c.ferrugem()]++;
				vidros[c.vidro()]++;
				amassados += c.amassado() != 0 ? 1 : 0;
				for (char lado : new char[] {'e', 'd'}) {
					for (int i = 0; i < 3; i++) {
						int estados = 0;
						for (String p : new String[] {"porta_", "meia_", "caida_"}) {
							estados += (c.extras() & TipoDeCarro.VAGAO_DO_METRO.bit(p + lado + i)) != 0 ? 1 : 0;
						}
						assertTrue(estados <= 1, "a porta em dois estados: " + c);
						portas[VagoesDoMetro.porta(c, lado, i).ordinal()]++;
					}
				}
				for (int i = 0; i < 3; i++) {
					assertFalse(VagoesDoMetro.porta(c, 'e', i) == VagoesDoMetro.Porta.CAIDA && VagoesDoMetro.porta(c, 'd', i) == VagoesDoMetro.Porta.CAIDA,
							"as duas folhas da mesma porta caídas: " + c);
				}
			}
		}
		assertEquals(0, ferrugem[0], "o vagão sempre enferrujado");
		assertTrue(trens >= 0.85 * pedidos, "os trens que acharam lugar: " + trens + " de " + pedidos);
		assertTrue(porLinha[1] > porLinha[0] && porLinha[1] > porLinha[2], "um trem por linha, quase sempre: " + java.util.Arrays.toString(porLinha));
		for (Cena c : Cena.values()) {
			assertTrue(cenas.getOrDefault(c, 0) > 0, "nenhum trem na cena " + c + ": " + cenas);
		}
		assertTrue(tombados > 0, "nenhum vagão tombado");
		// o custo: a conta de cada cidade de novo (a planta já feita; o plano das colunas que os vagões tocam é feito aqui)
		long t0 = System.nanoTime();
		for (Cidade cd : cidades()) {
			VagoesDoMetro.conta(cd.metro());
		}
		double ms = (System.nanoTime() - t0) / 1e6 / cidades().size();
		System.out.printf("[medida] metrô, o custo da conta dos trens parados: %.1f ms por cidade (uma vez por cidade, guardada)%n", ms);
		System.out.printf("[medida] metrô, os trens: %d linhas em %d cidades; %d trens pedidos, %d postos (%d trocaram de cena, %d encurtados); por linha "
				+ "0/1/2: %s; vagões por trem (2 a 6): %s; as cenas %s; %d vagões, %d tombados, %d amassados; a ferrugem %s; o vidro %s; as portas "
				+ "(fechada, meia, caída, aberta) %s; os vagões recusados nas tentativas (as fileiras, outro vagão, o vão) %s%n", linhas, cidades().size(), pedidos, trens, trocas, encurtados, java.util.Arrays.toString(porLinha),
				java.util.Arrays.toString(java.util.Arrays.copyOfRange(porTamanho, 2, porTamanho.length)), cenas, vagoes, tombados, amassados,
				java.util.Arrays.toString(java.util.Arrays.copyOfRange(ferrugem, 1, 4)), java.util.Arrays.toString(vidros), java.util.Arrays.toString(portas),
				java.util.Arrays.toString(falhas));
	}

	/**
	 * NA ESTAÇÃO: o piso do vagão na altura da plataforma (a 1 px: o vagão da ferrovia tem o piso a 20 px do trilho, a plataforma
	 * fica 21 px acima), o lado do vagão a menos de 0,1 da borda dela, e as portas do lado da plataforma abertas mais vezes que as
	 * do outro lado (o lado da plataforma: o que fica mais perto dela, pela posição de verdade da porta no mundo).
	 */
	@Test
	void naEstacaoOPisoEDaAlturaDaPlataformaEAsPortasAbremParaEla() {
		int vagoes = 0;
		int[] abertasNaPlataforma = new int[2];
		int[] abertasDoOutroLado = new int[2];
		double maiorDegrau = 0;
		double maiorVao = 0;
		for (Object[] o : todos()) {
			Cidade cd = (Cidade) o[0];
			NoMetro v = (NoMetro) o[1];
			if (v.cena() != Cena.NA_ESTACAO) {
				continue;
			}
			PlantaDoMetro m = cd.metro();
			Linha l = m.linhas().get(v.linha());
			Estacao e = m.estacaoEm(l.numero(), (int) Math.floor(v.s()));
			double b = v.carro().tipo().truque / 16.0;
			if (e == null || Math.abs(Math.floor(v.s() - b) - e.s()) > PlantaDoMetro.MEIA_CAIXA - 1
					|| Math.abs(Math.floor(v.s() + b) - e.s()) > PlantaDoMetro.MEIA_CAIXA - 1) {
				continue;   // o vagão da ponta do trem comprido, com um truque já no túnel (na rampa)
			}
			vagoes++;
			Carro c = v.carro();
			double piso = c.chao() + 20 / 16.0;
			maiorDegrau = Math.max(maiorDegrau, Math.abs(e.plataforma() - piso));
			assertTrue(Math.abs(e.plataforma() - piso) <= 1.5 / 16.0, "o piso do vagão longe da plataforma: " + (e.plataforma() - piso) * 16 + " px");
			// a borda da plataforma: a rasa em ±3,5 do eixo (a coluna 4 começa ali), a ilha da funda em ±2,5
			double borda = l.classe() == Classe.RASA ? 3.5 : 2.5;
			double lado = l.norteSul() ? c.x() - l.eixo() - 0.5 : c.z() - l.eixo() - 0.5;
			double vao = Math.abs(Math.abs(lado) - borda) - c.tipo().largura / 32.0;
			maiorVao = Math.max(maiorVao, vao);
			assertTrue(vao >= 0 && vao < 0.1, "o vão até a plataforma: " + vao);
			for (char ld : new char[] {'e', 'd'}) {
				double[] w = Trens.noMundo(c, (ld == 'e' ? -1 : 1) * 22 / 16.0, 2, 0);
				double ladoDaPorta = l.norteSul() ? w[0] - l.eixo() - 0.5 : w[2] - l.eixo() - 0.5;
				boolean paraAPlataforma = l.classe() == Classe.RASA ? Math.abs(ladoDaPorta) > Math.abs(lado) : Math.abs(ladoDaPorta) < Math.abs(lado);
				for (int i = 0; i < 3; i++) {
					boolean aberta = VagoesDoMetro.porta(c, ld, i) == VagoesDoMetro.Porta.ABERTA;
					int[] alvo = paraAPlataforma ? abertasNaPlataforma : abertasDoOutroLado;
					alvo[0] += aberta ? 1 : 0;
					alvo[1]++;
				}
			}
		}
		assertTrue(vagoes > 50, "vagões nas estações: " + vagoes);
		double naPlataforma = (double) abertasNaPlataforma[0] / abertasNaPlataforma[1];
		double doOutroLado = (double) abertasDoOutroLado[0] / abertasDoOutroLado[1];
		assertTrue(naPlataforma > 0.35 && doOutroLado < 0.2, "as portas abertas: " + naPlataforma + " para a plataforma, " + doOutroLado + " do outro lado");
		System.out.printf("[medida] metrô, na estação: %d vagões na plataforma, o piso a até %.2f px dela, o vão até a borda até %.3f bloco; portas "
				+ "abertas %.0f%% do lado da plataforma e %.0f%% do outro%n", vagoes, maiorDegrau * 16, maiorVao, 100 * naPlataforma, 100 * doOutroLado);
	}

	/** Os arrancados existem nas cidades de teste (o descarrilado procura a causa neles). */
	@Test
	void asCidadesTemOEstragoQueAsCenasProcuram() {
		int arrancados = 0;
		int desabamentos = 0;
		for (Cidade cd : cidades()) {
			for (Arrancado a : cd.metro().arrancados()) {
				arrancados += cd.metro().linhas().get(a.linha()).classe() == Classe.RASA ? 1 : 0;
			}
			desabamentos += cd.metro().desabamentos().size();
		}
		assertTrue(arrancados > 10 && desabamentos > 10, "o estrago das cidades de teste: " + arrancados + " arrancados na rasa, " + desabamentos);
	}
}
