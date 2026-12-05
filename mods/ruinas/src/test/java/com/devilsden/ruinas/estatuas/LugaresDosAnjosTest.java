package com.devilsden.ruinas.estatuas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import com.devilsden.ruinas.cidade.Arquiteto;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;

import org.junit.jupiter.api.Test;

/**
 * ONDE FICAM OS ANJOS, a conta pura (as criaturas novas, 04/12/2026; a especificação 08, 7.2, com a correção B3; a frente {@code novo-anjo}):
 * sobre os prédios de verdade do {@link Arquiteto} (a igreja, a praça e o parque nas 4 frentes), as chances (75%, 50%, 60%, com ±5), as
 * quantidades (1 a 2, 1 a 2, 1 a 3), cada ponto dentro do lote, no chão livre (3 de ar em cima do piso), fora do eixo da porta da igreja e do
 * chafariz do parque; o mesmo prédio, os mesmos pontos.
 */
class LugaresDosAnjosTest {
	private static final int N = 600;

	private static Predio predio(Tipo tipo, int largura, int profundidade, int andares, Frente frente, long semente) {
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + profundidade - 1, andares, 70, Estilo.values()[(int) (semente & 3)], frente,
				0.7, semente);
	}

	private record Medida(double comAnjo, int minimo, int maximo, int pontos) {
	}

	private static Medida medir(Tipo tipo, int largura, int profundidade, int andares, double foraDoCentro) {
		int com = 0;
		int min = Integer.MAX_VALUE;
		int max = 0;
		int total = 0;
		for (int i = 0; i < N; i++) {
			Frente f = Frente.values()[i % 4];
			Predio p = predio(tipo, largura, profundidade, andares, f, 7919L * i + 13L);
			assertTrue(LugaresDosAnjos.podeTer(p));
			Volume v = Arquiteto.projetar(p, List.of());
			List<PontoDeEstatua> pontos = LugaresDosAnjos.pontos(p, v);
			assertEquals(pontos, LugaresDosAnjos.pontos(p, v), "o mesmo prédio, os mesmos pontos");
			for (PontoDeEstatua pt : pontos) {
				assertTrue(p.contem(pt.x(), pt.z()), "dentro do lote");
				assertEquals(p.piso() - 2, pt.yDe());
				assertEquals(p.piso() + 3, pt.yAte());
				int lx = pt.x() - p.x0();
				int lz = pt.z() - p.z0();
				for (int y = 1; y <= 3 && y < v.altura; y++) {
					assertTrue(!v.em(lx, y, lz).solida(), "3 de ar em cima do piso: " + tipo + " " + f);
				}
				if (foraDoCentro > 0) {
					assertEquals(Peca.CALCADA, v.em(lx, 0, lz));
					assertTrue(Math.hypot(lx - (v.largura - 1) / 2.0, lz - (v.profundidade - 1) / 2.0) >= foraDoCentro);
				}
			}
			if (!pontos.isEmpty()) {
				com++;
				min = Math.min(min, pontos.size());
				max = Math.max(max, pontos.size());
				total += pontos.size();
			}
		}
		return new Medida(com / (double) N, min, max, total);
	}

	@Test
	void soAIgrejaAPracaEOParque() {
		for (Tipo t : Tipo.values()) {
			boolean pode = t == Tipo.IGREJA || t == Tipo.PRACA || t == Tipo.PARQUE;
			assertEquals(pode, LugaresDosAnjos.podeTer(predio(t, 12, 12, 1, Frente.NORTE, 1L)), t.name());
		}
	}

	@Test
	void aIgreja() {
		Medida m = medir(Tipo.IGREJA, 18, 24, 2, 0);
		System.out.println("[anjos] a igreja: " + m);
		// 75% sorteados; o ponto que não cabe no lote some (a medida fica um pouco abaixo)
		assertTrue(m.comAnjo() >= 0.60 && m.comAnjo() <= 0.80, String.valueOf(m.comAnjo()));
		assertTrue(m.minimo() >= 1 && m.maximo() <= 2);
	}

	@Test
	void aIgrejaLongeDoEixoDaPorta() {
		for (int i = 0; i < N; i++) {
			Frente f = Frente.values()[i % 4];
			Predio p = predio(Tipo.IGREJA, 18, 24, 2, f, 104729L * i + 7L);
			Volume v = Arquiteto.projetar(p, List.of());
			double eixo = f == Frente.NORTE || f == Frente.SUL ? p.x0() + v.largura / 2.0 : p.z0() + v.profundidade / 2.0;
			for (PontoDeEstatua pt : LugaresDosAnjos.pontos(p, v)) {
				double a = f == Frente.NORTE || f == Frente.SUL ? pt.x() + 0.5 : pt.z() + 0.5;
				assertTrue(Math.abs(a - eixo) >= 1.5, "a 1,5 ou mais do eixo da porta: " + f + " " + pt);
			}
		}
	}

	/**
	 * Nenhum anjo da igreja DENTRO dela (05/12/2026, a prova no mundo novo: a porta alta deixava o eixo vazio na fachada e o anjo caía na
	 * nave, entre os bancos): no Volume do mundo, a coluna e a linha do ponto não têm construção dos 2 lados ao mesmo tempo; e, nas 4 frentes,
	 * ainda há anjo (a medida do aIgreja).
	 */
	@Test
	void aIgrejaNuncaDentro() {
		for (int i = 0; i < N; i++) {
			Frente f = Frente.values()[i % 4];
			for (int[] tam : new int[][] {{18, 24}, {14, 20}, {22, 28}}) {
				Predio p = predio(Tipo.IGREJA, tam[0], tam[1], 2, f, 7919L * i + 13L + tam[0]);
				Volume v = Arquiteto.projetar(p, List.of());
				for (PontoDeEstatua pt : LugaresDosAnjos.pontos(p, v)) {
					int lx = pt.x() - p.x0();
					int lz = pt.z() - p.z0();
					assertTrue(!dentro(v, lx, lz), "o anjo dentro da igreja: " + f + " " + tam[0] + "x" + tam[1] + " " + pt);
				}
			}
		}
	}

	private static boolean solida(Volume v, int lx, int lz) {
		for (int y = 1; y <= 3 && y < v.altura; y++) {
			if (v.em(lx, y, lz).solida()) {
				return true;
			}
		}
		return false;
	}

	private static boolean dentro(Volume v, int lx, int lz) {
		boolean[] lados = new boolean[4];
		// o muro do lote (a borda) não conta: ele cerca o pátio inteiro
		for (int x = 1; x < v.largura - 1; x++) {
			if (x != lx && solida(v, x, lz)) {
				lados[x < lx ? 0 : 1] = true;
			}
		}
		for (int z = 1; z < v.profundidade - 1; z++) {
			if (z != lz && solida(v, lx, z)) {
				lados[z < lz ? 2 : 3] = true;
			}
		}
		return lados[0] && lados[1] && lados[2] && lados[3];
	}

	@Test
	void aPraca() {
		Medida m = medir(Tipo.PRACA, 17, 17, 0, 0.01);
		System.out.println("[anjos] a praça: " + m);
		assertTrue(m.comAnjo() >= 0.45 && m.comAnjo() <= 0.55, String.valueOf(m.comAnjo()));
		assertTrue(m.minimo() >= 1 && m.maximo() <= 2);
	}

	@Test
	void oParque() {
		Medida m = medir(Tipo.PARQUE, 24, 24, 0, LugaresDosAnjos.CHAFARIZ);
		System.out.println("[anjos] o parque: " + m);
		assertTrue(m.comAnjo() >= 0.55 && m.comAnjo() <= 0.65, String.valueOf(m.comAnjo()));
		assertTrue(m.minimo() >= 1 && m.maximo() <= 3);
	}
}
