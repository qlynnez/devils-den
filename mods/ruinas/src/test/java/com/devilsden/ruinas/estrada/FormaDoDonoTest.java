package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FormasDoTrilho.Forma;
import com.devilsden.ruinas.povoado.Desenho;
import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A junção do desenho da rede com a tabela de formas (M4A1a, rodada 2): o Dono de cada coluna vira a forma certa do bloco
 * dono. As 64 viradas (as 32 direções de rumo32, para cada lado), nos dois sentidos, pelos BRAÇOS da forma (os pedaços do
 * eixo do vértice apontam para de onde se vem e para onde se vai: a geometria, e não a direita ou a esquerda de quem
 * anda); e, em toda reta e corda das 32 direções, o eixo passa no desvio que a forma desenha.
 */
class FormaDoDonoTest {
	/** Um trilho pelas pernas (de rumo32 e passos dados), saindo do meio do bloco (x0, z0). */
	static Trilho trilho(long semente, int x0, int z0, int[]... pernas) {
		List<Perna> lista = new ArrayList<>();
		int x = x0;
		int z = z0;
		double s = 0;
		for (int[] p : pernas) {
			Perna perna = new Perna(x, z, p[0], p[1], s);
			lista.add(perna);
			x = perna.x1();
			z = perna.z1();
			s += perna.comprimento();
		}
		Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, x0, z0, 0, semente ^ 1);
		Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, x, z, 0, semente ^ 2);
		return new Trilho(Roteador.trecho(a, b, semente, lista), Papel.LINHA, 0, lista, 3.5, 3.5, null, 0, 0, 65, 65);
	}

	/** O vetor unitário (x, z) do rumo32. */
	private static double[] unitario(int rumo32) {
		int[] v = Roteador.vetor(rumo32);
		double l = Math.hypot(v[0], v[1]);
		return new double[] {v[0] / l, v[1] / l};
	}

	/** Os dois braços da forma de dobra: lado 0, −u(par) e +u(par + 1); lado 1, +u(par) e −u(par + 1) (FormasDoTrilho). */
	private static double[][] bracos(Forma f) {
		double[] a = FormasDoTrilho.unitario(f.direcao());
		double[] b = FormasDoTrilho.unitario(f.direcao() + 1);
		double sinal = f.lado() == 0 ? 1 : -1;
		return new double[][] {{-sinal * a[0], -sinal * a[1]}, {sinal * b[0], sinal * b[1]}};
	}

	private static boolean igual(double[] a, double[] b) {
		return Math.abs(a[0] - b[0]) < 1e-9 && Math.abs(a[1] - b[1]) < 1e-9;
	}

	@Test
	void asSessentaEQuatroViradasNosDoisSentidos() {
		int conferidas = 0;
		for (int r1 = 0; r1 < 32; r1++) {
			for (int vira : new int[] {1, -1}) {
				int r2 = Math.floorMod(r1 + vira, 32);
				// ida: chega em r1, sai em r2; volta: chega em r2 + 16, sai em r1 + 16 (a mesma curva andada ao contrário)
				for (int sentido = 0; sentido < 2; sentido++) {
					int chega = sentido == 0 ? r1 : Math.floorMod(r2 + 16, 32);
					int sai = sentido == 0 ? r2 : Math.floorMod(r1 + 16, 32);
					Trilho t = trilho(7000 + r1 * 4L + sentido * 2 + (vira > 0 ? 1 : 0), 0, 0, new int[] {chega, 8}, new int[] {sai, 8});
					Perna segunda = t.pernas().get(1);
					Dono vertice = null;
					for (Dono d : Desenho.donos(t, -200, -200, 200, 200)) {
						if (d.dobra() >= 0) {
							vertice = d;
						}
					}
					assertTrue(vertice != null, "sem vértice na virada " + chega + " → " + sai);
					assertEquals(segunda.x0(), vertice.x());
					assertEquals(segunda.z0(), vertice.z());
					assertEquals(chega, vertice.rumoQueChega(), "o rumo que chega no vértice");
					assertEquals(sai, vertice.rumoQueSai(), "o rumo que sai do vértice");
					int forma = FormaDoDono.forma(vertice);
					Forma f = FormasDoTrilho.forma(forma);
					assertEquals(FormasDoTrilho.Tipo.DOBRA, f.tipo(), "a virada " + chega + " → " + sai + " não deu dobra");
					double[][] bracos = bracos(f);
					double[] veio = unitario(chega);
					double[] de = {-veio[0], -veio[1]};
					double[] para = unitario(sai);
					boolean certos = igual(bracos[0], de) && igual(bracos[1], para) || igual(bracos[0], para) && igual(bracos[1], de);
					assertTrue(certos, String.format(Locale.ROOT, "a virada %d → %d deu %s: os braços não apontam para de onde vem e para onde vai", chega,
							sai, f.nome()));
					assertEquals(FormasDoTrilho.dobra(Roteador.vetor(chega)[0], Roteador.vetor(chega)[1], Roteador.vetor(sai)[0], Roteador.vetor(sai)[1]),
							forma);
					conferidas++;
				}
			}
		}
		assertEquals(128, conferidas);
		System.out.printf(Locale.ROOT, "[medida] as 64 viradas, nos dois sentidos: %d dobras com os braços certos%n", conferidas);
	}

	@Test
	void asRetasEAsCordasPassamNoDesvioDaForma() {
		int donos = 0;
		for (int r = 0; r < 32; r++) {
			Trilho t = trilho(8000 + r, 0, 0, new int[] {r, 12});
			for (Dono d : Desenho.donos(t, -200, -200, 200, 200)) {
				int forma = FormaDoDono.forma(d);
				Forma f = FormasDoTrilho.forma(forma);
				assertEquals(r & 15, f.direcao(), "a direção da forma");
				if (r % 4 == 0) {
					assertEquals(FormasDoTrilho.Tipo.RETA, f.tipo());
				} else {
					assertEquals(FormasDoTrilho.Tipo.CORDA, f.tipo());
					assertEquals(d.desvio(), f.desvio());
				}
				// o eixo passa a |desvio|·|componente| do meio da coluna (o desvio é no eixo menor do mundo)
				Posicao p = Povoados.posicao(t.trecho(), d.x() + 0.5, d.z() + 0.5);
				double[] u = FormasDoTrilho.unitario(f.direcao());
				double componente = d.desvioEmZ() ? Math.abs(u[0]) : Math.abs(u[1]);
				assertEquals(Math.abs(f.desvio()) / 16.0 * componente, Math.abs(p.lado()), 1e-9, "o dono em " + d.x() + ", " + d.z() + " do rumo " + r);
				donos++;
			}
		}
		assertTrue(donos > 32 * 12);
	}

	@Test
	void oParaChoqueApontaParaOFimDaVia() {
		for (int r = 0; r < 32; r += 4) {
			Trilho t = trilho(9000 + r, 0, 0, new int[] {r, 6});
			Perna p = t.pernas().get(0);
			int rumo = FormaDoDono.rumoDoParaChoque(p);
			double[] u = GeometriaDoTrilho.rumoDoParaChoque(rumo);
			double[] v = unitario(r);
			assertEquals(v[0], u[0], 1e-9);
			assertEquals(v[1], u[1], 1e-9);
			List<Dono> donos = Desenho.donos(t, -200, -200, 200, 200);
			Dono ultimo = donos.get(donos.size() - 1);
			assertTrue(FormaDoDono.ultimo(ultimo, t.trecho().comprimento()), "o último dono não fica na ponta B");
			assertTrue(!FormaDoDono.ultimo(donos.get(donos.size() - 2), t.trecho().comprimento()));
		}
	}
}
