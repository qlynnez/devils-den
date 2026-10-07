package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * OS PALLETS (o ajuste do M4A1, 07/10/2026; Logistica): no desenho de 300 armazéns, 300 pátios de carga e pórticos e 300 mercados
 * sorteados (de frente para o norte: o desenho como saiu, depois do estrago do Arquiteto), confere o contrato e imprime as medidas
 * ([medida], em docs/arquitetura/10-a-ferrovia.md e 08-cidades-e-estradas.md):
 * - todo pallet fica em cima de chão firme (o piso, o concreto, o asfalto; o do cais, no lugar da laje, em cima do concreto) e
 *   com a célula de cima livre;
 * - nenhum pallet numa pilha de contêineres (PlantaDoTerminal.pilhasDoLote: blocos fora do desenho), na fileira de fora do cais
 *   (junto do vagão), numa vaga de caminhão nem na passagem da porta de carga do mercado;
 * - a forma pela posição (Logistica.forma): sempre a mesma no mesmo lugar, e as proporções da conta.
 */
class LogisticaTest {
	private static Predio predio(Tipo tipo, int largura, int profundidade, double estado, long semente) {
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + profundidade - 1, 1, 70, Estilo.values()[(int) (semente & 3)], Frente.NORTE, estado,
				semente);
	}

	/** Os pallets do volume: {x, y, z} de cada um. */
	private static List<int[]> pallets(Volume v) {
		List<int[]> saida = new ArrayList<>();
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (Logistica.pallet(v.em(x, y, z))) {
						saida.add(new int[] {x, y, z});
					}
				}
			}
		}
		return saida;
	}

	private static void emChaoFirme(Volume v, int[] c, String qual) {
		Peca peca = v.em(c[0], c[1], c[2]);
		Peca embaixo = v.em(c[0], c[1] - 1, c[2]);
		boolean firme = embaixo == Peca.PISO || embaixo == Peca.CONCRETO || embaixo == Peca.ASFALTO || embaixo == Peca.CHAO
				|| embaixo == Peca.CALCADA || embaixo == Peca.BASE;
		assertEquals(1, c[1], qual + ": o pallet fora do térreo");
		assertTrue(firme, qual + ": o pallet em cima de " + embaixo + " em " + c[0] + "," + c[2]);
		assertFalse(v.em(c[0], c[1] + 1, c[2]).solida() && peca != Peca.PALLET_NA_LAJE, qual + ": algo em cima do pallet");
	}

	@Test
	void noArmazemOsPalletsFicamNoChaoNoCaisDeDentroEForaDasVagas() {
		SplittableRandom r = new SplittableRandom(51);
		int pallets = 0;
		int noCais = 0;
		int comPallet = 0;
		int[] porPeca = new int[4];
		for (int i = 0; i < 300; i++) {
			int w = 28 + r.nextInt(33);
			int d = 24 + r.nextInt(16);
			Predio p = predio(Tipo.ARMAZEM, w, d, 0.3 + 0.6 * r.nextDouble(), r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			List<int[]> deste = pallets(v);
			comPallet += deste.isEmpty() ? 0 : 1;
			for (int[] c : deste) {
				Peca peca = v.em(c[0], c[1], c[2]);
				porPeca[peca.ordinal() - Peca.PALLET_VAZIO.ordinal()]++;
				emChaoFirme(v, c, "armazém " + i);
				if (peca == Peca.PALLET_NA_LAJE) {
					noCais++;
					// o cais: as duas fileiras de dentro (a de fora, z = d - 1, fica junto do vagão)
					assertTrue(c[2] == d - 3 || c[2] == d - 2, "armazém " + i + ": o pallet do cais na fileira " + c[2] + " de " + d);
				} else {
					assertTrue(c[2] < d - PrediosDaFerrovia.CAIS, "armazém " + i + ": o pallet comum no cais");
				}
				// nunca numa vaga de caminhão (as faixas, e o vão entre elas de z = 1 a bz0 - 2)
				assertTrue(v.em(c[0], 0, c[2]) != Peca.VAGA, "armazém " + i + ": o pallet numa faixa de vaga");
				pallets++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] 300 armazéns: %d pallets (%.1f por armazém; %d em armazéns com algum), %d no cais; vazio %d, pilha %d, "
				+ "carregado %d, no cais %d%n", pallets, pallets / 300.0, comPallet, noCais, porPeca[0], porPeca[1], porPeca[2], porPeca[3]);
		assertTrue(comPallet > 200, "os armazéns com pallet: " + comPallet);
		assertTrue(noCais > 100, "os pallets do cais: " + noCais);
	}

	@Test
	void noPatioDeCargaNuncaNumaPilhaNemNaVaga() {
		SplittableRandom r = new SplittableRandom(52);
		int pallets = 0;
		int comPallet = 0;
		int comPilhas = 0;
		for (int i = 0; i < 300; i++) {
			Tipo tipo = r.nextDouble() < 0.8 ? Tipo.PATIO_DE_CARGA : Tipo.PORTICO;
			int w = 12 + r.nextInt(28);
			int d = 24 + r.nextInt(16);
			Predio p = predio(tipo, w, d, 0.3 + 0.6 * r.nextDouble(), r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			List<PlantaDoTerminal.Pilha> pilhas = PlantaDoTerminal.pilhasDoLote(p, null);
			comPilhas += pilhas.isEmpty() ? 0 : 1;
			boolean vagas = PrediosDaFerrovia.temVagas(tipo, p.semente());
			List<int[]> deste = pallets(v);
			comPallet += deste.isEmpty() ? 0 : 1;
			for (int[] c : deste) {
				emChaoFirme(v, c, tipo + " " + i);
				int x = p.x0() + c[0];
				int z = p.z0() + c[2];
				for (PlantaDoTerminal.Pilha ph : pilhas) {
					assertFalse(x >= ph.x0() && x <= ph.x1() && z >= ph.z0() && z <= ph.z1(), tipo + " " + i + ": o pallet numa pilha em " + x + "," + z);
				}
				if (vagas) {
					assertTrue(c[2] > PrediosDaFerrovia.VAGAS_ATE + 1 || c[2] >= d - PrediosDaFerrovia.CAIS, tipo + " " + i + ": o pallet nas vagas");
				}
				if (v.em(c[0], c[1], c[2]) == Peca.PALLET_NA_LAJE) {
					assertTrue(c[2] == d - 3 || c[2] == d - 2, tipo + " " + i + ": o pallet do cais na fileira de fora");
				}
				pallets++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] 300 pátios de carga e pórticos (%d com pilhas): %d pallets (%.1f por pátio), %d com algum%n", comPilhas,
				pallets, pallets / 300.0, comPallet);
		assertTrue(comPallet > 150, "os pátios com pallet: " + comPallet);
	}

	@Test
	void noMercadoMenosEAPortaDeCargaFicaLivre() {
		SplittableRandom r = new SplittableRandom(53);
		int pallets = 0;
		int comPallet = 0;
		for (int i = 0; i < 300; i++) {
			int w = 22 + r.nextInt(10);
			int d = 20 + r.nextInt(10);
			Predio p = predio(Tipo.MERCADO, w, d, 0.3 + 0.6 * r.nextDouble(), r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			List<int[]> deste = pallets(v);
			comPallet += deste.isEmpty() ? 0 : 1;
			for (int[] c : deste) {
				emChaoFirme(v, c, "mercado " + i);
				assertTrue(v.em(c[0], 0, c[2]) != Peca.VAGA, "mercado " + i + ": o pallet numa vaga");
				// a passagem da porta de carga (as colunas logo dentro e fora da porta de aço, na parede do lado)
				for (int dx = -1; dx <= 1; dx += 2) {
					Peca lado = v.em(c[0] + dx, 1, c[2]);
					assertTrue(lado != Peca.PORTAO, "mercado " + i + ": o pallet na frente da porta de carga em " + c[0] + "," + c[2]);
				}
				pallets++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] 300 mercados: %d pallets (%.1f por mercado), %d com algum%n", pallets, pallets / 300.0, comPallet);
		assertTrue(comPallet > 150 && comPallet < 300, "os mercados com pallet: " + comPallet);
		assertTrue(pallets / 300.0 < 6, "o mercado tem menos que o terminal: " + pallets / 300.0);
	}

	@Test
	void aFormaSaiDaPosicaoNasProporcoesDaConta() {
		int[] vazios = new int[Logistica.Forma.values().length];
		int[] pilhas = new int[Logistica.Forma.values().length];
		int[] cargas = new int[Logistica.Forma.values().length];
		int[] cais = new int[Logistica.Forma.values().length];
		int n = 40000;
		for (int i = 0; i < n; i++) {
			int x = i % 211 - 100;
			int z = i / 211;
			vazios[Logistica.forma(Peca.PALLET_VAZIO, 77, x, 65, z).ordinal()]++;
			pilhas[Logistica.forma(Peca.PALLET_PILHA, 77, x, 65, z).ordinal()]++;
			cargas[Logistica.forma(Peca.PALLET_CARGA, 77, x, 65, z).ordinal()]++;
			cais[Logistica.forma(Peca.PALLET_NA_LAJE, 77, x, 65, z).ordinal()]++;
			// a mesma posição, a mesma forma; outra semente, outra
			assertEquals(Logistica.forma(Peca.PALLET_CARGA, 77, x, 65, z), Logistica.forma(Peca.PALLET_CARGA, 77, x, 65, z));
		}
		assertEquals(0.6, vazios[Logistica.Forma.VAZIO.ordinal()] / (double) n, 0.02, "o vazio inteiro");
		assertEquals(0.4, vazios[Logistica.Forma.QUEBRADO.ordinal()] / (double) n, 0.02, "o vazio quebrado");
		for (int k = Logistica.Forma.PILHA_2.ordinal(); k <= Logistica.Forma.PILHA_6.ordinal(); k++) {
			assertEquals(0.2, pilhas[k] / (double) n, 0.02, "a pilha de " + Logistica.Forma.values()[k].pallets());
		}
		assertEquals(0.35, cargas[Logistica.Forma.CAIXAS.ordinal()] / (double) n, 0.02, "as caixas");
		assertEquals(0.25, cargas[Logistica.Forma.SACOS.ordinal()] / (double) n, 0.02, "os sacos");
		assertEquals(0.20, cargas[Logistica.Forma.FARDO.ordinal()] / (double) n, 0.02, "o fardo");
		int carregadosNoCais = 0;
		for (Logistica.Forma f : Logistica.Forma.values()) {
			carregadosNoCais += f.carregado() ? cais[f.ordinal()] : 0;
		}
		assertEquals(0.5, carregadosNoCais / (double) n, 0.02, "o cais carregado");
		assertEquals(0.10, cais[Logistica.Forma.QUEBRADO.ordinal()] / (double) n, 0.02, "o cais quebrado");
		int iguais = 0;
		for (int i = 0; i < 2000; i++) {
			iguais += Logistica.forma(Peca.PALLET_CARGA, 77, i, 65, 3) == Logistica.forma(Peca.PALLET_CARGA, 78, i, 65, 3) ? 1 : 0;
		}
		assertTrue(iguais < 800, "outra semente, outras formas: " + iguais + " de 2000 iguais");
		System.out.printf(Locale.ROOT, "[medida] a forma em %d posições: o cais carregado %.2f, quebrado %.2f%n", n, carregadosNoCais / (double) n,
				cais[Logistica.Forma.QUEBRADO.ordinal()] / (double) n);
	}
}
