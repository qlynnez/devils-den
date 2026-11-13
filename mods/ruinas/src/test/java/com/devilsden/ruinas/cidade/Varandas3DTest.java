package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * A VARANDA LARGA DA CASA (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026; o único gancho da 3D nas Ruínas, Varandas3D). A PROVA:
 * na regra de antes dela (Varandas3D.naRegraDeAntes; o RegraDa3D da decoração a liga junto), as 600 casas da amostra dão a digital do main
 * 2abd32d7, exata (medida num worktree temporário do main, com esta mesma amostra); com ela, o LIMITE: só as células da fileira do quintal
 * colada na fachada mudam, e só para a laje de telha no y 3 e os pilares do y 1 ao 2, onde antes havia o vazio (ou a varanda pequena de hoje);
 * só nas casas (o sobrado e os outros nunca); o caminho da porta fica livre.
 */
class Varandas3DTest {
	/** A digital das 600 casas da amostra no main 2abd32d7. */
	static final long CASAS_DO_MAIN = 0xDFF02807E643D8EDL;

	static Predio casa(SplittableRandom r) {
		int lx = 8 + r.nextInt(6);
		int lz = 10 + r.nextInt(6);
		int andares = 1 + r.nextInt(2);
		return new Predio(Tipo.CASA, 100, 200, 100 + lx - 1, 200 + lz - 1, andares, 70, Estilo.values()[r.nextInt(4)], Frente.values()[r.nextInt(4)],
				0.2 + 0.8 * r.nextDouble(), r.nextLong());
	}

	static long digital(Volume v) {
		long h = 0x3D3D_7A2AL ^ v.largura * 31L ^ v.profundidade * 1009L ^ v.altura;
		for (int x = 0; x < v.largura; x++) {
			for (int y = 0; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					h = Povoados.mistura(h * 31 + v.em(x, y, z).ordinal() * 7L + v.rumo(x, y, z));
				}
			}
		}
		return h;
	}

	static long digitalDasCasas() {
		SplittableRandom r = new SplittableRandom(0x3D_7A2A_2026L);
		long h = 0;
		for (int k = 0; k < 600; k++) {
			h = Povoados.mistura(h * 31 + digital(Arquiteto.projetar(casa(r), List.of())));
		}
		return h;
	}

	@Test
	void naRegraDeAntesAsCasasDoMain() {
		// a frente 4R (10/11/2026) muda a casa, o posto, a rua, as bases, a indústria, a mina e o metrô: esta prova é na regra de antes dela
		com.devilsden.ruinas.cidade.RegraDa4R.naRegraDeAntes(() -> {
		long h = Varandas3D.naRegraDeAntes(Varandas3DTest::digitalDasCasas);
		System.out.printf(Locale.ROOT, "[medida] na regra de antes da varanda larga: as casas 0x%016XL; com ela 0x%016XL%n", h, digitalDasCasas());
		assertEquals(CASAS_DO_MAIN, h, "as casas na regra de antes da varanda larga");
			return null;
		});
	}

	private static boolean vazia(Peca e) {
		return e == Peca.AR || e == Peca.NADA;
	}

	@Test
	void aVarandaSoMudaAFileiraDaFachada() {
		SplittableRandom r = new SplittableRandom(0x3D_7A2A_2026L);
		int casas = 0;
		int comVaranda = 0;
		int lajes = 0;
		int pilares = 0;
		for (int k = 0; k < 600; k++) {
			Predio p = casa(r);
			Volume antes = Varandas3D.naRegraDeAntes(() -> Arquiteto.projetar(p, List.of()));
			Volume hoje = Arquiteto.projetar(p, List.of());
			casas++;
			assertEquals(antes.largura, hoje.largura);
			assertEquals(antes.profundidade, hoje.profundidade);
			int mudou = 0;
			java.util.Set<Integer> linhas = new java.util.HashSet<>();
			boolean emX = antes.largura >= 0;
			for (int x = 0; x < antes.largura; x++) {
				for (int y = 0; y < antes.altura; y++) {
					for (int z = 0; z < antes.profundidade; z++) {
						Peca a = antes.em(x, y, z);
						Peca h = hoje.em(x, y, z);
						if (a == h && antes.rumo(x, y, z) == hoje.rumo(x, y, z)) {
							continue;
						}
						mudou++;
						assertTrue(y == 3 && h == Peca.TELHA_LAJE || y >= 1 && y <= 2 && h == Peca.PILAR, "a varanda mudou outra peça: " + a + " → " + h
								+ " em " + x + ", " + y + ", " + z);
						assertTrue(vazia(a) || a == Peca.TELHA_LAJE || a == Peca.PILAR, "a varanda cobriu " + a + " em " + x + ", " + y + ", " + z);
						assertTrue(hoje.em(x, 0, z) == Peca.CHAO, "a varanda fora do quintal: " + x + ", " + z);
						lajes += h == Peca.TELHA_LAJE ? 1 : 0;
						pilares += h == Peca.PILAR ? 1 : 0;
						// a fileira: a coluna do lado da fachada (o rumo do prédio diz o eixo)
						linhas.add(p.frente() == Frente.NORTE || p.frente() == Frente.SUL ? z : x);
					}
				}
			}
			if (mudou > 0) {
				comVaranda++;
				assertTrue(emX && linhas.size() == 1, "a varanda em mais de uma fileira: " + linhas);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a varanda larga: %d de %d casas (%.1f%%), %d células de laje de telha, %d de pilar%n", comVaranda, casas,
				100.0 * comVaranda / casas, lajes, pilares);
		assertTrue(comVaranda > 0.05 * casas && comVaranda < 0.31 * casas, "a varanda larga fora da faixa");
	}

	@Test
	void soNasCasas() {
		SplittableRandom r = new SplittableRandom(0x3D_7A2B_2026L);
		for (Tipo t : List.of(Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.LOJA, Tipo.ESQUELETO, Tipo.MURO)) {
			for (int k = 0; k < 40; k++) {
				Predio c = casa(r);
				Predio p = new Predio(t, c.x0(), c.z0(), c.x1(), c.z1(), t == Tipo.SOBRADO ? 2 : t == Tipo.EDIFICIO ? 4 : 1, c.piso(), c.estilo(), c.frente(),
						c.estado(), c.semente());
				assertEquals(Varandas3D.naRegraDeAntes(() -> digital(Arquiteto.projetar(p, List.of()))), digital(Arquiteto.projetar(p, List.of())),
						t + ": a varanda larga fora da casa");
			}
		}
	}
}
