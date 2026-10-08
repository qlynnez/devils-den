package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FormasDoTrilho.Forma;
import com.devilsden.ruinas.estrada.FormasDoTrilho.Tipo;

/**
 * As formas do bloco dono do trilho (M4A1a). ⚑ A lista de referência é o CONTRATO salvo nos chunks: o número da forma
 * é a propriedade FORMA do TRILHO_NA_CURVA (global − 4) e do TRILHO_NA_PASSAGEM. Mudar a ordem troca o desenho de todo
 * trilho já gerado. Só se acrescenta no fim (e aqui também).
 */
class FormasDoTrilhoTest {
	private static final List<String> REFERENCIA = List.of(
			"reta 0", "reta 4", "reta 8", "reta 12", "corda 1 -8", "corda 1 -4", "corda 1 0", "corda 1 4", "corda 2 -8",
			"corda 2 0", "corda 3 -8", "corda 3 -4", "corda 3 0", "corda 3 4", "corda 5 -8", "corda 5 -4", "corda 5 0",
			"corda 5 4", "corda 6 -8", "corda 6 0", "corda 7 -8", "corda 7 -4", "corda 7 0", "corda 7 4", "corda 9 -8",
			"corda 9 -4", "corda 9 0", "corda 9 4", "corda 10 -8", "corda 10 0", "corda 11 -8", "corda 11 -4", "corda 11 0",
			"corda 11 4", "corda 13 -8", "corda 13 -4", "corda 13 0", "corda 13 4", "corda 14 -8", "corda 14 0", "corda 15 -8",
			"corda 15 -4", "corda 15 0", "corda 15 4", "dobra 0 0", "dobra 0 1", "dobra 1 0", "dobra 1 1", "dobra 2 0",
			"dobra 2 1", "dobra 3 0", "dobra 3 1", "dobra 4 0", "dobra 4 1", "dobra 5 0", "dobra 5 1", "dobra 6 0", "dobra 6 1",
			"dobra 7 0", "dobra 7 1", "dobra 8 0", "dobra 8 1", "dobra 9 0", "dobra 9 1", "dobra 10 0", "dobra 10 1", "dobra 11 0",
			"dobra 11 1", "dobra 12 0", "dobra 12 1", "dobra 13 0", "dobra 13 1", "dobra 14 0", "dobra 14 1", "dobra 15 0",
			"dobra 15 1");

	@Test
	void aOrdemDaTabelaEOContrato() {
		List<Forma> todas = FormasDoTrilho.todas();
		assertEquals(REFERENCIA.size(), todas.size());
		for (int i = 0; i < todas.size(); i++) {
			assertEquals(REFERENCIA.get(i), todas.get(i).nome(), "forma " + i);
			assertEquals(i, todas.get(i).indice());
		}
	}

	@Test
	void asContas() {
		assertEquals(4, FormasDoTrilho.RETAS);
		assertEquals(40, FormasDoTrilho.CORDAS);
		assertEquals(32, FormasDoTrilho.DOBRAS);
		assertEquals(72, FormasDoTrilho.NA_CURVA);
		assertEquals(76, FormasDoTrilho.TODAS);
		assertEquals(4, FormasDoTrilho.todas().stream().filter(f -> f.tipo() == Tipo.RETA).count());
		assertEquals(40, FormasDoTrilho.todas().stream().filter(f -> f.tipo() == Tipo.CORDA).count());
		assertEquals(32, FormasDoTrilho.todas().stream().filter(f -> f.tipo() == Tipo.DOBRA).count());
		for (int i = FormasDoTrilho.RETAS; i < FormasDoTrilho.TODAS; i++) {
			assertEquals(i, FormasDoTrilho.global(FormasDoTrilho.naCurva(i)));
		}
	}

	/** A junção com o Dono do Desenho: (direção, desvio, dobra, lado) devolve a forma, nas duas ordens do par da dobra. */
	@Test
	void aJuncaoDevolveAMesmaForma() {
		for (Forma f : FormasDoTrilho.todas()) {
			if (f.tipo() == Tipo.DOBRA) {
				int outra = (f.direcao() + 1) % FormasDoTrilho.DIRECOES;
				assertEquals(f.indice(), FormasDoTrilho.indice(f.direcao(), 0, outra, f.lado()));
				assertEquals(f.indice(), FormasDoTrilho.indice(outra, 0, f.direcao(), f.lado()));
			} else {
				assertEquals(f.indice(), FormasDoTrilho.indice(f.direcao(), f.desvio(), -1, 0));
			}
		}
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.indice(0, 4, -1, 0));
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.indice(1, 2, -1, 0));
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.indice(2, 0, 4, 0));
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.indice(2, -8, 3, 0));
	}

	/** Todo desvio que a conta inteira do desenho dá, nas 16 direções e nos dois sentidos, tem forma. */
	@Test
	void todoDesvioDoDesenhoTemForma() {
		for (int d = 0; d < FormasDoTrilho.DIRECOES; d++) {
			for (int sentido = -1; sentido <= 1; sentido += 2) {
				int dx = sentido * FormasDoTrilho.PASSO[d][0], dz = sentido * FormasDoTrilho.PASSO[d][1];
				boolean emX = Math.abs(dx) >= Math.abs(dz);
				int q = Math.max(Math.abs(dx), Math.abs(dz)), b = emX ? dz : dx;
				assertEquals(d, FormasDoTrilho.direcao(dx, dz));
				for (int t = 0; t <= 8 * q; t++) {
					long num = (long) b * t;
					long v = Math.floorDiv(2 * num + q, 2L * q);
					int desvio = (int) (16 * (num - q * v) / q);
					assertTrue(desvio >= -8 && desvio < 8);
					int forma = FormasDoTrilho.indice(d, desvio, -1, 0);
					assertEquals(desvio, FormasDoTrilho.forma(forma).desvio());
				}
			}
		}
	}

	/** A dobra é da forma, não de quem anda: de A para B e de −B para −A dá a mesma; as viradas conferidas à mão. */
	@Test
	void aDobraNaoDependeDoSentido() {
		for (int d = 0; d < FormasDoTrilho.DIRECOES; d++) {
			for (int vizinha : new int[] {d + 1, d - 1}) {
				int e = Math.floorMod(vizinha, FormasDoTrilho.DIRECOES);
				for (int sentido = -1; sentido <= 1; sentido += 2) {
					int ax = sentido * FormasDoTrilho.PASSO[d][0], az = sentido * FormasDoTrilho.PASSO[d][1];
					int bx = FormasDoTrilho.PASSO[e][0], bz = FormasDoTrilho.PASSO[e][1];
					if ((long) ax * bx + (long) az * bz < 0) {
						bx = -bx;
						bz = -bz;
					}
					int ida = FormasDoTrilho.dobra(ax, az, bx, bz), volta = FormasDoTrilho.dobra(-bx, -bz, -ax, -az);
					assertEquals(ida, volta, "direções " + d + " e " + e);
					assertEquals(Tipo.DOBRA, FormasDoTrilho.forma(ida).tipo());
				}
			}
		}
		// andando para o leste: virar para o sul (+z) é o par 0, lado 0; virar para o norte é o par 15, lado 0 (os
		// braços em −u(15) = (4, −1) e em +u(16) = (−1, 0)); vindo do leste, as mesmas curvas pelo outro lado
		assertEquals(FormasDoTrilho.dobra(0, 0), FormasDoTrilho.dobra(1, 0, 4, 1));
		assertEquals(FormasDoTrilho.dobra(15, 0), FormasDoTrilho.dobra(1, 0, 4, -1));
		assertEquals(FormasDoTrilho.dobra(0, 1), FormasDoTrilho.dobra(-1, 0, -4, -1));
		assertEquals(FormasDoTrilho.dobra(15, 1), FormasDoTrilho.dobra(-1, 0, -4, 1));
		assertEquals(FormasDoTrilho.dobra(3, 0), FormasDoTrilho.dobra(4, 3, 1, 1));
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.dobra(1, 0, -4, -1));
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.ladoDaDobra(1, 0, -4, -1));
	}

	/**
	 * ⚑ O lado da dobra vem dos PASSOS, não da direita ou da esquerda de quem anda (⛑ 07/10/2026, a revisão da rodada
	 * 1b): nas 64 viradas (16 pares × as 2 ordens × os 2 sentidos), a junção com o lado de ladoDaDobra dá a mesma forma
	 * que dobra(passos), e os braços da forma desenhada (GeometriaDoTrilho) apontam para de onde quem anda vem (−passo de
	 * chegada) e para onde vai (+passo de saída). Das 32 viradas para a direita, só 16 caem no lado 0: o lado "natural"
	 * espelharia metade das dobras.
	 */
	@Test
	void oLadoDaDobraVemDosPassos() {
		int viradas = 0, direitaNoLado0 = 0;
		for (int par = 0; par < FormasDoTrilho.DIRECOES; par++) {
			int[] a = FormasDoTrilho.PASSO[par], b = FormasDoTrilho.PASSO[(par + 1) % FormasDoTrilho.DIRECOES];
			for (int ordem = 0; ordem < 2; ordem++) {
				for (int sentido = -1; sentido <= 1; sentido += 2) {
					int[] p1 = ordem == 0 ? a : b, p2 = ordem == 0 ? b : a;
					int dx1 = sentido * p1[0], dz1 = sentido * p1[1], dx2 = p2[0], dz2 = p2[1];
					if ((long) dx1 * dx2 + (long) dz1 * dz2 < 0) {
						dx2 = -dx2;
						dz2 = -dz2;
					}
					String nome = "(" + dx1 + ", " + dz1 + ") -> (" + dx2 + ", " + dz2 + ")";
					int lado = FormasDoTrilho.ladoDaDobra(dx1, dz1, dx2, dz2), forma = FormasDoTrilho.dobra(dx1, dz1, dx2, dz2);
					assertEquals(forma, FormasDoTrilho.indice(FormasDoTrilho.direcao(dx1, dz1), 0, FormasDoTrilho.direcao(dx2, dz2), lado), nome);
					assertEquals(lado, FormasDoTrilho.forma(forma).lado(), nome);
					// os braços: o meio das pontas de fora dos dois trilhos, visto do vértice (8, 8)
					List<GeometriaDoTrilho.Caixa> t = GeometriaDoTrilho.doDono(forma, 2, 0, true, GeometriaDoTrilho.Variante.NORMAL).stream()
							.filter(c -> c.peca() == GeometriaDoTrilho.Peca.TRILHO).toList();
					double[] inicio = braco(t.get(0).pontas()[0], t.get(2).pontas()[0]), fim = braco(t.get(1).pontas()[1], t.get(3).pontas()[1]);
					double l1 = Math.hypot(dx1, dz1), l2 = Math.hypot(dx2, dz2);
					double[] vem = {-dx1 / l1, -dz1 / l1}, vai = {dx2 / l2, dz2 / l2};
					boolean ida = perto(inicio, vem) && perto(fim, vai), volta = perto(inicio, vai) && perto(fim, vem);
					assertTrue(ida || volta, nome + ": os braços da forma " + FormasDoTrilho.forma(forma).nome());
					if ((long) dx1 * dz2 - (long) dz1 * dx2 > 0 && lado == 0) {
						direitaNoLado0++;
					}
					viradas++;
				}
			}
		}
		assertEquals(64, viradas);
		assertEquals(16, direitaNoLado0);
	}

	/** O vetor unitário do vértice (8, 8) até o meio de duas pontas. */
	private static double[] braco(double[] p, double[] q) {
		double x = (p[0] + q[0]) / 2 - 8, z = (p[1] + q[1]) / 2 - 8, l = Math.hypot(x, z);
		return new double[] {x / l, z / l};
	}

	private static boolean perto(double[] a, double[] b) {
		return Math.hypot(a[0] - b[0], a[1] - b[1]) < 1e-6;
	}

	private static int[] aplicar(int[] m, int x, int z) {
		return new int[] {m[0] * x + m[1] * z, m[2] * x + m[3] * z};
	}

	/**
	 * O giro e o espelho de uma estrutura (Trilho.rotate e mirror) levam a rampa junto (⛑ 07/10/2026, a revisão da via
	 * contínua): para toda reta e toda transformação, o lado alto da via (o +u da reta velha vezes o sinal da rampa) vai
	 * para onde a transformação manda o ponto (o +u da reta nova vezes o sinal novo). As matrizes são as do jogo
	 * (StructureTemplate.transform): o giro horário leva o norte (0, −1) ao leste (1, 0) e o leste ao sul. Na meia volta,
	 * toda rampa troca de sinal (o caso do defeito: o estado ficava igual e o trecho passava a descer onde subia).
	 */
	@Test
	void oGiroEOEspelhoLevamARampa() {
		assertTrue(java.util.Arrays.equals(new int[] {1, 0}, aplicar(FormasDoTrilho.GIRO_HORARIO, 0, -1)), "o norte não vira o leste");
		assertTrue(java.util.Arrays.equals(new int[] {0, 1}, aplicar(FormasDoTrilho.GIRO_HORARIO, 1, 0)), "o leste não vira o sul");
		assertTrue(java.util.Arrays.equals(new int[] {0, -1}, aplicar(FormasDoTrilho.GIRO_ANTI_HORARIO, 1, 0)), "o anti-horário: o leste vira o norte");
		assertTrue(java.util.Arrays.equals(new int[] {1, 0}, aplicar(FormasDoTrilho.ESPELHO_EM_Z, 1, 0)));
		assertTrue(java.util.Arrays.equals(new int[] {0, -1}, aplicar(FormasDoTrilho.ESPELHO_EM_Z, 0, 1)));
		assertTrue(java.util.Arrays.equals(new int[] {-1, 0}, aplicar(FormasDoTrilho.ESPELHO_EM_X, 1, 0)));
		int[][] todas = {FormasDoTrilho.GIRO_HORARIO, FormasDoTrilho.GIRO_ANTI_HORARIO, FormasDoTrilho.MEIA_VOLTA, FormasDoTrilho.ESPELHO_EM_Z,
				FormasDoTrilho.ESPELHO_EM_X};
		int trocas = 0;
		for (int f = 0; f < FormasDoTrilho.RETAS; f++) {
			int[] u = FormasDoTrilho.PASSO[FormasDoTrilho.forma(f).direcao()];
			for (int[] m : todas) {
				int[] r = FormasDoTrilho.retaTransformada(f, m);
				int[] u2 = FormasDoTrilho.PASSO[FormasDoTrilho.forma(r[0]).direcao()];
				int[] alto = aplicar(m, u[0], u[1]);
				assertTrue(alto[0] == r[1] * u2[0] && alto[1] == r[1] * u2[1], "a reta " + f + " levada para " + r[0] + " com o sinal " + r[1]);
				trocas += r[1] < 0 ? 1 : 0;
			}
			assertEquals(-1, FormasDoTrilho.retaTransformada(f, FormasDoTrilho.MEIA_VOLTA)[1], "a meia volta não trocou a rampa da reta " + f);
			assertEquals(f, FormasDoTrilho.retaTransformada(f, FormasDoTrilho.MEIA_VOLTA)[0]);
			// quatro giros horários (e dois espelhos iguais) voltam ao começo, com o mesmo sinal
			int g = f, sinal = 1;
			for (int k = 0; k < 4; k++) {
				int[] r = FormasDoTrilho.retaTransformada(g, FormasDoTrilho.GIRO_HORARIO);
				g = r[0];
				sinal *= r[1];
			}
			assertEquals(f, g);
			assertEquals(1, sinal);
		}
		// o caso de cada rumo no giro horário: x vira z (o +x vai para +z), z vira x ao contrário (+z vai para −x)
		assertEquals(List.of(2, 1), List.of(FormasDoTrilho.retaTransformada(0, FormasDoTrilho.GIRO_HORARIO)[0], FormasDoTrilho.retaTransformada(0, FormasDoTrilho.GIRO_HORARIO)[1]));
		assertEquals(List.of(0, -1), List.of(FormasDoTrilho.retaTransformada(2, FormasDoTrilho.GIRO_HORARIO)[0], FormasDoTrilho.retaTransformada(2, FormasDoTrilho.GIRO_HORARIO)[1]));
		// as trocas de sinal: 2 no giro horário, 2 no anti-horário, 4 na meia volta, 3 no espelho em z, 1 no espelho em x
		assertEquals(12, trocas);
		assertThrows(IllegalArgumentException.class, () -> FormasDoTrilho.retaTransformada(FormasDoTrilho.PRIMEIRA_CORDA, FormasDoTrilho.GIRO_HORARIO));
	}
}
