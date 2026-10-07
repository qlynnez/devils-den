package com.devilsden.ruinas.povoado;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;

/**
 * Os donos das colunas do trilho (M4A1a, trilho.md seções 3, 4 e 13): um por passo, nenhuma coluna duas vezes, o
 * empate para cima, a conta igual em qualquer sentido e em qualquer recorte de chunk, as cordas do arco caindo nos meios
 * dos blocos da perna de 45°, as dobras só entre direções vizinhas, e a prioridade na coluna disputada.
 */
class DesenhoTest {
	private static final Povoados POVOADOS = new Povoados(42, (x, z) -> false);

	/** Um trilho pelos vértices dados (o arco em cordas em cada vértice), com a semente e o papel. */
	static Trilho trilho(long semente, Papel papel, int ordem, int... xz) {
		List<int[]> v = new ArrayList<>();
		for (int i = 0; i < xz.length; i += 2) {
			v.add(new int[] {xz[i], xz[i + 1]});
		}
		List<Perna> pernas = Roteador.desenhar(v, null, Roteador.RAIO_DE, Roteador.RAIO_ATE, semente, 1003, POVOADOS);
		assertNotNull(pernas, "o desenho não coube");
		Povoado a = new Povoado(Tipo.CRUZAMENTO, xz[0], xz[1], 0, semente ^ 1);
		Povoado b = new Povoado(Tipo.CRUZAMENTO, xz[xz.length - 2], xz[xz.length - 1], 0, semente ^ 2);
		return new Trilho(Roteador.trecho(a, b, semente, pernas), papel, ordem, pernas, 3.5, 3.5, null, 0, 0, 65, 65);
	}

	/** Uns trilhos com todos os tipos de arco: os 8 rumos, virando para os dois lados, e um S. */
	static List<Trilho> amostra() {
		List<Trilho> t = new ArrayList<>();
		t.add(trilho(1, Papel.LINHA, 0, 0, 0, 1000, 0, 1700, 700, 1700, 2000, 1000, 2700, -500, 2700, -1200, 2000, -1200, 800, -400, 0, -100, 0));
		t.add(trilho(2, Papel.LINHA, 0, 0, 0, 800, -800, 800, -2000, 0, -2800, -1000, -2800));
		t.add(trilho(3, Papel.RAMAL, 0, 5000, 5000, 5000, 6000, 5600, 6600, 5600, 7800));
		t.add(trilho(4, Papel.LINHA, 0, -3000, -3000, -2000, -3000, -1000, -2000, 0, -2000));
		return t;
	}

	@Test
	void umDonoPorPassoENenhumaColunaDuasVezes() {
		for (Trilho t : amostra()) {
			int[] cx = caixa(t);
			List<Dono> donos = Desenho.donos(t, cx[0], cx[1], cx[2], cx[3]);
			int passos = 0;
			for (int i = 0; i < t.pernas().size(); i++) {
				Perna p = t.pernas().get(i);
				passos += p.passos() * Math.max(Math.abs(p.dx()), Math.abs(p.dz()));
			}
			assertEquals(passos + 1, donos.size(), "um dono por passo do eixo dominante (mais o fim)");
			Set<Long> colunas = new HashSet<>();
			Dono antes = null;
			for (Dono d : donos) {
				assertTrue(colunas.add(Desenho.chave(d.x(), d.z())), "a coluna " + d.x() + "," + d.z() + " duas vezes");
				assertTrue(d.desvio() >= -8 && d.desvio() <= 7, "desvio " + d.desvio());
				if (antes != null) {
					assertTrue(Math.abs(d.x() - antes.x()) <= 1 && Math.abs(d.z() - antes.z()) <= 1, "dois donos seguidos que não se encostam");
					assertTrue(d.estacao() > antes.estacao(), "a estação não cresce");
				}
				antes = d;
			}
		}
	}

	@Test
	void oEmpateVaiParaCimaEOsDesviosDaTabela() {
		// a corda de 1/2 passa entre duas colunas no passo ímpar: o dono é o de cima (+z), com o desvio −8
		assertEquals(List.of(0, 4, -8, -4), desvios(new Perna(0, 0, Roteador.rumo32(4, 1), 1, 0)));
		assertEquals(List.of(0, -8), desvios(new Perna(0, 0, Roteador.rumo32(2, 1), 1, 0)));
		assertEquals(List.of(0, -4, -8, 4), desvios(new Perna(0, 0, Roteador.rumo32(4, 3), 1, 0)));
		assertEquals(List.of(0, -8), desvios(new Perna(0, 0, Roteador.rumo32(2, -1), 1, 0)));
		Trilho t = trilhoDe(new Perna(0, 0, Roteador.rumo32(2, 1), 3, 0));
		List<Dono> d = Desenho.donos(t, -10, -10, 10, 10);
		assertEquals(1, d.get(1).z(), "o empate de t = 1 (z = 0,5) vai para cima");
		assertEquals(-8, d.get(1).desvio());
		Trilho t2 = trilhoDe(new Perna(0, 0, Roteador.rumo32(-2, -1), 3, 0));
		List<Dono> d2 = Desenho.donos(t2, -10, -10, 10, 10);
		assertEquals(0, d2.get(1).z(), "o empate de t = 1 (z = −0,5) vai para cima (0)");
		assertEquals(-8, d2.get(1).desvio());
	}

	/** Os desvios de uma perna nos q primeiros passos. */
	private static List<Integer> desvios(Perna p) {
		List<Integer> saida = new ArrayList<>();
		Trilho t = trilhoDe(new Perna(p.x0(), p.z0(), p.rumo(), 2, 0));
		List<Dono> d = Desenho.donos(t, -100, -100, 100, 100);
		int q = Math.max(Math.abs(p.dx()), Math.abs(p.dz()));
		for (int i = 0; i < q; i++) {
			saida.add(d.get(i).desvio());
		}
		return saida;
	}

	private static Trilho trilhoDe(Perna... pernas) {
		List<Perna> lista = List.of(pernas);
		Povoado a = new Povoado(Tipo.CRUZAMENTO, pernas[0].x0(), pernas[0].z0(), 0, 1);
		Povoado b = new Povoado(Tipo.CRUZAMENTO, pernas[pernas.length - 1].x1(), pernas[pernas.length - 1].z1(), 0, 2);
		return new Trilho(Roteador.trecho(a, b, 77, lista), Papel.LINHA, 0, lista, 3.5, 3.5, null, 0, 0, 65, 65);
	}

	@Test
	void aContaNaoDependeDoSentido() {
		for (int r = 0; r < 32; r++) {
			int[] v = Roteador.vetor(r);
			Perna ida = new Perna(3, -2, r, 7, 0);
			Perna volta = new Perna(ida.x1(), ida.z1(), Roteador.rumo32(-v[0], -v[1]), 7, 0);
			Map<Long, Integer> a = new HashMap<>();
			for (Dono d : Desenho.donos(trilhoDe(ida), -200, -200, 200, 200)) {
				a.put(Desenho.chave(d.x(), d.z()), d.desvio());
			}
			Map<Long, Integer> b = new HashMap<>();
			for (Dono d : Desenho.donos(trilhoDe(volta), -200, -200, 200, 200)) {
				b.put(Desenho.chave(d.x(), d.z()), d.desvio());
			}
			assertEquals(a, b, "o rumo " + r + " e o contrário dão colunas ou desvios diferentes");
			assertEquals(r & 15, Roteador.rumo32(-v[0], -v[1]) & 15, "a direção mod 180");
		}
	}

	@Test
	void osChunksRecortadosDaoODaLinhaInteira() {
		List<Trilho> trilhos = new ArrayList<>(amostra());
		Ferrovias f = FerroviasTest.ferrovias(33);
		trilhos.addAll(f.trilhosPerto(0, 0, 30000, 30000, 0));
		int conferidos = 0;
		for (Trilho t : trilhos) {
			int[] cx = caixa(t);
			Map<Long, Dono> inteira = new HashMap<>();
			for (Dono d : Desenho.donos(t, cx[0], cx[1], cx[2], cx[3])) {
				inteira.put(Desenho.chave(d.x(), d.z()), d);
			}
			Map<Long, Dono> recortada = new HashMap<>();
			for (int x = Math.floorDiv(cx[0], 16) * 16; x <= cx[2]; x += 16) {
				for (int z = Math.floorDiv(cx[1], 16) * 16; z <= cx[3]; z += 16) {
					// o chunk mais 2 de folga, como o Trilhos vai pedir: os da folga têm de bater com os do vizinho
					for (Dono d : Desenho.donos(t, x - 2, z - 2, x + 17, z + 17)) {
						Dono antes = recortada.put(Desenho.chave(d.x(), d.z()), d);
						assertTrue(antes == null || antes.equals(d), "o mesmo dono saiu diferente em dois chunks");
					}
				}
			}
			assertEquals(inteira, recortada, "a linha inteira e os chunks");
			conferidos += inteira.size();
		}
		assertTrue(conferidos > 20000, "só " + conferidos + " donos");
	}

	@Test
	void oArcoTerminaNumMeioDeBlocoDaDiagonal() {
		for (double r = Roteador.RAIO_MINIMO; r <= Roteador.RAIO_ATE; r += 8) {
			int[] n = Roteador.cordas(r);
			double tangente = r * Math.tan(Math.PI / 8);
			assertTrue(Roteador.corteNoEixo(n) <= tangente + 1e-9, "o arco come mais que a tangente no eixo, R = " + r);
			assertTrue(Roteador.corteNaDiagonal(n) * Math.sqrt(2) <= tangente + 1e-9, "na diagonal, R = " + r);
			for (int k = 0; k < 8; k++) {
				for (int vira : new int[] {1, -1}) {
					int saida = (k + vira) & 7;
					int[] a = Roteador.RUMO[k];
					int[] b = Roteador.RUMO[saida];
					// um vértice em (0, 0), com 600 passos de cada lado
					int[] v0 = {-a[0] * 600, -a[1] * 600};
					int[] v2 = {b[0] * 600, b[1] * 600};
					double[] fixo = {Double.NaN, r, Double.NaN};
					List<Perna> pernas = Roteador.desenhar(List.of(v0, new int[] {0, 0}, v2), fixo, r, r, 1, 1003, POVOADOS);
					assertNotNull(pernas);
					// reta, as três cordas, reta
					assertEquals(5, pernas.size(), "o arco de " + k + " para " + saida);
					Perna fimDoArco = pernas.get(3);
					int cortaEntrada = (k & 1) == 0 ? Roteador.corteNoEixo(n) : Roteador.corteNaDiagonal(n);
					int cortaSaida = (saida & 1) == 0 ? Roteador.corteNoEixo(n) : Roteador.corteNaDiagonal(n);
					assertEquals(-a[0] * cortaEntrada, pernas.get(1).x0(), "o começo do arco");
					assertEquals(-a[1] * cortaEntrada, pernas.get(1).z0(), "o começo do arco");
					assertEquals(b[0] * cortaSaida, fimDoArco.x1(), "o fim do arco cai na perna de saída");
					assertEquals(b[1] * cortaSaida, fimDoArco.z1(), "o fim do arco cai na perna de saída");
				}
			}
		}
	}

	@Test
	void asDobrasSaoEntreDirecoesVizinhas() {
		int dobras = 0;
		List<Trilho> trilhos = new ArrayList<>(amostra());
		trilhos.addAll(FerroviasTest.ferrovias(44).trilhosPerto(0, 0, 60000, 60000, 0));
		for (Trilho t : trilhos) {
			int[] cx = caixa(t);
			List<Dono> donos = Desenho.donos(t, cx[0], cx[1], cx[2], cx[3]);
			for (int i = 0; i < donos.size(); i++) {
				Dono d = donos.get(i);
				if (d.dobra() < 0) {
					assertEquals(0, d.ladoDaDobra());
					continue;
				}
				dobras++;
				int diferenca = Math.floorMod(d.dobra() - d.direcao(), 16);
				assertTrue(diferenca == 1 || diferenca == 15, "dobra entre direções que não são vizinhas: " + d);
				assertEquals(0, d.desvio(), "o vértice fica no meio do bloco");
				// a meia via que sai aponta para o próximo dono; a que chega vem do anterior
				int[] sai = Roteador.vetor(d.rumoQueSai());
				int[] chega = Roteador.vetor(d.rumoQueChega());
				Dono depois = donos.get(i + 1);
				Dono antes = donos.get(i - 1);
				assertTrue(sai[0] * (depois.x() - d.x()) + sai[1] * (depois.z() - d.z()) > 0, "a meia via que sai aponta para trás: " + d);
				assertTrue(chega[0] * (d.x() - antes.x()) + chega[1] * (d.z() - antes.z()) > 0, "a meia via que chega aponta para a frente: " + d);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d dobras conferidas%n", dobras);
		assertTrue(dobras > 100, "só " + dobras + " dobras");
	}

	@Test
	void naColunaDisputadaGanhaALinha() {
		Trilho linha = trilho(500, Papel.LINHA, 0, 0, 0, 2000, 0);
		Trilho ramal = trilho(100, Papel.RAMAL, 0, 1000, -600, 1000, 600);
		Trilho patio = trilho(50, Papel.PATIO, 2, 1500, -600, 1500, 600);
		Map<Long, Dono> donos = Desenho.donos(List.of(ramal, patio, linha), -10, -700, 2010, 700);
		assertEquals(Papel.LINHA, donos.get(Desenho.chave(1000, 0)).papel(), "o ramal cruzando a linha");
		assertEquals(Papel.LINHA, donos.get(Desenho.chave(1500, 0)).papel(), "a via do pátio cruzando a linha");
		assertEquals(Papel.RAMAL, donos.get(Desenho.chave(1000, 300)).papel());
		Trilho outra = trilho(400, Papel.LINHA, 0, 700, -600, 700, 600);
		Map<Long, Dono> d2 = Desenho.donos(List.of(linha, outra), -10, -700, 2010, 700);
		assertEquals(400, d2.get(Desenho.chave(700, 0)).trilho(), "entre duas linhas, a de semente menor");
	}

	/** A caixa {x0, z0, x1, z1} dos blocos das pernas. */
	static int[] caixa(Trilho t) {
		int[] c = {Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE};
		for (Perna p : t.pernas()) {
			c[0] = Math.min(c[0], Math.min(p.x0(), p.x1()));
			c[1] = Math.min(c[1], Math.min(p.z0(), p.z1()));
			c[2] = Math.max(c[2], Math.max(p.x0(), p.x1()));
			c[3] = Math.max(c[3], Math.max(p.z0(), p.z1()));
		}
		return c;
	}
}
