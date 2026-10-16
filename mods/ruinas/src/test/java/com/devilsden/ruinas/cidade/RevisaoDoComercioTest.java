package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * A REVISÃO DO COMÉRCIO (17/10/2026): o que o PrediosDoComercioTest não via, porque olha o desenho como o Volume o guarda e não como o mundo
 * o constrói.
 * <ul>
 * <li>O FOSSO da oficina é AR no mundo (a Construcao cava o piso e o bloco de baixo): o que o estrago, a explosão ou o desabar deixa em cima
 * dele fica VOANDO sobre o buraco, embora o Volume o veja apoiado (o FOSSO é peça sólida no desenho). A conta "no mundo" não apoia nada no
 * fosso nem no degrau.</li>
 * <li>A PORTA DO COFRE aberta tem a dobradiça na beira da coluna 0 (o lab/gera_comercio.py: a beira oeste do modelo do norte): a coluna 0
 * tem de ficar colada na parede do cofre, nos dois lados em que o cofre pode ficar.</li>
 * <li>O mundo 11 do jogo (o comTudo): todos os bancos, oficinas e feiras das cidades das primeiras células, com as explosões da planta, pelas
 * mesmas regras; e nenhum lote do comércio se sobrepõe a outro prédio da planta (nem à praça).</li>
 * </ul>
 */
class RevisaoDoComercioTest {
	/** O fosso e o degrau: AR no mundo no y 0 (o piso), embora sólidos no desenho. */
	static boolean buraco(Peca p) {
		return p == Peca.FOSSO || p == Peca.FOSSO_DEGRAU;
	}

	/** O que fica sólido no y 1 em cima do fosso ou do degrau (voando sobre o buraco no mundo). */
	static int sobreOFosso(Volume v) {
		int n = 0;
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				if (buraco(v.em(x, 0, z)) && v.em(x, 1, z).solida()) {
					n++;
				}
			}
		}
		return n;
	}

	/** Nada sólido sem ligação com o chão (y 0) pelas seis faces, CONTANDO O FOSSO COMO BURACO (o mundo de verdade). */
	static int soltosNoMundo(Volume v) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] preso = new boolean[w * h * d];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				Peca p = v.em(x, 0, z);
				if (p.solida() && !buraco(p)) {
					preso[z * w + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : viz) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (v.dentro(x, y, z) && !preso[(y * d + z) * w + x] && v.em(x, y, z).solida() && !(y == 0 && buraco(v.em(x, y, z)))) {
					preso[(y * d + z) * w + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltos = 0;
		for (int y = 1; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					soltos += v.em(x, y, z).solida() && !preso[(y * d + z) * w + x] ? 1 : 0;
				}
			}
		}
		return soltos;
	}

	/** A coluna 0 de cada porta do cofre (a da dobradiça) fica colada na parede do cofre (a do lado rumo + 3: a da boca, com o concreto em cima). */
	static void dobradicaNaParede(Volume v, String quem) {
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) != Peca.PORTA_DO_COFRE || (ComercioNaConstrucao.parteDoCofre(v, x, y, z) & 1) != 0) {
						continue;
					}
					// a coluna do lado da dobradiça é a da parede do cofre: a boca (o AR de 2 de alto) e a parede de concreto em cima dela
					int esquerda = (v.rumo(x, y, z) + 3) & 3;
					int ax = x + Estabelecimentos.dx(esquerda);
					int az = z + Estabelecimentos.dz(esquerda);
					Peca ao = v.em(ax, 3, az);
					assertTrue(ao == Peca.CONCRETO, quem + ": a dobradiça da porta do cofre longe da parede (em cima do lado dela: " + ao + ") em "
							+ x + "," + y + "," + z);
				}
			}
		}
	}

	/** Uma explosão dentro do lote (ou nenhuma), como as da planta: o miolo apaga, a casca corta. */
	private static List<Explosao> explosoes(Predio p, SplittableRandom r) {
		List<Explosao> lista = new ArrayList<>();
		for (int k = r.nextInt(3); k > 0; k--) {
			double x = p.x0() + r.nextDouble() * (p.x1() - p.x0() + 1);
			double z = p.z0() + r.nextDouble() * (p.z1() - p.z0() + 1);
			lista.add(new Explosao(x, p.piso() + 1 + 4 * r.nextDouble(), z, 3 + 6 * r.nextDouble()));
		}
		return lista;
	}

	@Test
	void nadaVoaSobreOFossoNemForaDoLugar() {
		SplittableRandom r = new SplittableRandom(51711);
		int comFosso = 0;
		int fossosTapados = 0;
		for (int i = 0; i < 800; i++) {
			Tipo tipo = i % 4 == 3 ? Tipo.BANCO : Tipo.OFICINA;
			Predio p = PrediosDoComercioTest.predio(tipo, r, Frente.values()[i % 4], 0.1 + 0.85 * r.nextDouble());
			List<Explosao> ex = explosoes(p, r);
			Volume v = Arquiteto.projetar(p, ex);
			String quem = tipo + " " + i + " " + p.frente() + " estado " + String.format(Locale.ROOT, "%.2f", p.estado()) + " " + ex.size()
					+ " explosões";
			assertEquals(0, sobreOFosso(v), quem + ": peça em cima do fosso (voando sobre o buraco no mundo)");
			assertEquals(0, soltosNoMundo(v), quem + ": peça voando no mundo");
			PrediosDoComercioTest.inteiros(v, quem);
			if (ex.isEmpty() && p.estado() >= 0.6) {
				dobradicaNaParede(v, quem);
			}
			if (v.contar(Peca.FOSSO) + v.contar(Peca.FOSSO_DEGRAU) > 0) {
				comFosso++;
			}
			fossosTapados += tapados(v);
		}
		System.out.printf(Locale.ROOT, "[medida] a revisão: 800 bancos e oficinas com o estrago e as explosões; %d com o fosso, %d células do fosso"
				+ " tapadas pelo entulho%n", comFosso, fossosTapados);
		assertTrue(comFosso > 200, "poucas oficinas com o fosso: " + comFosso);
	}

	/**
	 * A explosão EM CIMA do fosso (a sonda da revisão: antes do taparOFosso, 4 de 5.857 oficinas ficavam com o entulho do telhado voando
	 * sobre o buraco): nada voa, e o entulho que caiu em cima do fosso o tapa naquela célula.
	 */
	@Test
	void aExplosaoEmCimaDoFossoNaoDeixaNadaVoando() {
		SplittableRandom r = new SplittableRandom(99);
		int ruins = 0;
		int com = 0;
		int tapados = 0;
		for (int i = 0; i < 6000; i++) {
			Predio p = PrediosDoComercioTest.predio(Tipo.OFICINA, r, Frente.values()[i % 4], 0.05 + 0.5 * r.nextDouble());
			Volume cru = Arquiteto.projetar(p, List.of());
			int fx = -1;
			int fz = -1;
			for (int z = 0; z < cru.profundidade && fx < 0; z++) {
				for (int x = 0; x < cru.largura; x++) {
					if (cru.em(x, 0, z) == Peca.FOSSO) {
						fx = x;
						fz = z;
						break;
					}
				}
			}
			if (fx < 0) {
				continue;
			}
			com++;
			List<Explosao> ex = new ArrayList<>();
			for (int k = 0; k < 1 + r.nextInt(3); k++) {
				ex.add(new Explosao(p.x0() + fx + 0.5 + 6 * (r.nextDouble() - 0.5), p.piso() + 2 + 4 * r.nextDouble(), p.z0() + fz + 0.5 + 6 * (r.nextDouble() - 0.5),
						3 + 4 * r.nextDouble()));
			}
			Volume v = Arquiteto.projetar(p, ex);
			ruins += sobreOFosso(v) > 0 || soltosNoMundo(v) > 0 ? 1 : 0;
			tapados += tapados(v) > 0 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] a explosão em cima do fosso: %d oficinas; %d com o fosso tapado pelo entulho, %d com peça voando%n", com,
				tapados, ruins);
		assertEquals(0, ruins, "peça voando sobre o fosso");
		assertTrue(com > 5000, "poucas oficinas com o fosso: " + com);
	}

	/**
	 * TODOS OS TAMANHOS que a escolha dos lotes aceita (o banco e a oficina de 10 x 9 até o LOTE_MAXIMO, 24 x 24; a feira de 15 x 15 até o
	 * quarteirão da vila, 40 x 40), cada um nas quatro frentes, com o estrago e uma explosão: nenhuma exceção, nada voando no mundo.
	 */
	@Test
	void todosOsTamanhosSemExcecao() {
		SplittableRandom r = new SplittableRandom(51713);
		int n = 0;
		for (Tipo tipo : new Tipo[] {Tipo.BANCO, Tipo.OFICINA, Tipo.FEIRA}) {
			boolean feira = tipo == Tipo.FEIRA;
			int max = feira ? 40 : ComercioDaCidade.LOTE_MAXIMO;
			for (int w = feira ? 15 : 10; w <= max; w++) {
				for (int d = feira ? 15 : 9; d <= max; d++) {
					Frente frente = Frente.values()[(w + d) & 3];
					boolean troca = frente == Frente.LESTE || frente == Frente.OESTE;
					int lx = troca ? d : w;
					int lz = troca ? w : d;
					int andares = tipo == Tipo.BANCO && d >= 11 && r.nextBoolean() ? 2 : feira ? 0 : 1;
					Predio p = new Predio(tipo, 500, 700, 500 + lx - 1, 700 + lz - 1, andares, 70, Predio.Estilo.REBOCO, frente, 0.15 + 0.8 * r.nextDouble(),
							r.nextLong());
					String quem = tipo + " " + w + " x " + d + " " + frente;
					Volume v = Arquiteto.projetar(p, explosoes(p, r));
					assertEquals(0, soltosNoMundo(v), quem + ": peça voando no mundo");
					assertEquals(0, sobreOFosso(v), quem + ": peça em cima do fosso");
					PrediosDoComercioTest.inteiros(v, quem);
					n++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] todos os tamanhos: %d desenhos sem exceção nem peça voando%n", n);
	}

	@Test
	void aPortaDoCofreAbreNaParedeNosDoisLados() {
		SplittableRandom r = new SplittableRandom(51712);
		int[] lados = new int[2];
		for (int i = 0; i < 400; i++) {
			Predio p = PrediosDoComercioTest.predio(Tipo.BANCO, r, Frente.values()[i % 4], 0.5 + 0.45 * r.nextDouble());
			Volume v = Arquiteto.projetar(p, List.of());
			String quem = "banco " + i + " " + p.frente();
			assertEquals(4, v.contar(Peca.PORTA_DO_COFRE), quem + ": sem a porta do cofre");
			dobradicaNaParede(v, quem);
			// de que lado do prédio ficou o cofre (no desenho cru, de frente para o norte): as gavetas da parede de fora
			Volume cru = PrediosDoComercioTest.cru(p);
			for (int x = 0; x < cru.largura; x++) {
				for (int z = 0; z < cru.profundidade; z++) {
					if (cru.em(x, 1, z) == Peca.GAVETAS_DO_COFRE && cru.rumo(x, 1, z) != Estabelecimentos.N) {
						lados[cru.rumo(x, 1, z) == Estabelecimentos.L ? 0 : 1]++;
						x = cru.largura;
						break;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a porta do cofre: o cofre à esquerda em %d, à direita em %d; a dobradiça na parede em todos%n",
				lados[0], lados[1]);
		assertTrue(lados[0] > 50 && lados[1] > 50, "os dois lados do cofre: " + lados[0] + " e " + lados[1]);
	}

	@Test
	void oComercioDoMundoDoJogo() {
		Rodovias rod = HashDeAntes.comTudo();
		Povoados p = rod.povoados();
		int[] n = new int[3];
		int cidades = 0;
		for (int cx = 0; cx < 6; cx++) {
			for (int cz = 0; cz < 6; cz++) {
				List<Povoado> daCelula = new ArrayList<>();
				Povoado m = p.metropoleDaCelula(cx, cz);
				if (m != null) {
					daCelula.add(m);
				}
				for (int k = 0; k < 3; k++) {
					Povoado vila = p.noDaCelula(cx * 3 + k, cz * 3 + k);
					if (vila != null && vila.tipo() == Povoados.Tipo.VILA) {
						daCelula.add(vila);
					}
				}
				for (Povoado c : daCelula) {
					Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? rod.plantaDaMetropole(c) : rod.planta(c);
					cidades++;
					List<Predio> ps = planta.predios();
					for (Predio a : ps) {
						int t = a.tipo() == Tipo.BANCO ? 0 : a.tipo() == Tipo.OFICINA ? 1 : a.tipo() == Tipo.FEIRA ? 2 : -1;
						if (t < 0) {
							continue;
						}
						n[t]++;
						String quem = a.tipo() + " " + a + " em " + c;
						for (Predio b : ps) {
							if (b != a && sobrepoe(a, b)) {
								throw new AssertionError(quem + ": sobreposto a " + b);
							}
						}
						Volume v = rod.volume(a, planta.explosoes());
						assertEquals(0, sobreOFosso(v), quem + ": peça em cima do fosso");
						assertEquals(0, soltosNoMundo(v), quem + ": peça voando no mundo");
						PrediosDoComercioTest.inteiros(v, quem);
						if (!explodido(a, planta.explosoes())) {
							dobradicaNaParede(v, quem);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mundo 11: %d cidades, %d bancos, %d oficinas e %d feiras sem nada voando nem sobreposto%n",
				cidades, n[0], n[1], n[2]);
		assertTrue(n[0] > 5 && n[1] > 5, "pouco comércio no mundo 11: " + n[0] + " bancos, " + n[1] + " oficinas");
	}

	/** As células do chão de entulho coladas no fosso (onde o entulho tapou o buraco). */
	static int tapados(Volume v) {
		int n = 0;
		for (int z = 0; z < v.profundidade; z++) {
			for (int x = 0; x < v.largura; x++) {
				if (v.em(x, 0, z) == Peca.ENTULHO && (buraco(v.em(x + 1, 0, z)) || buraco(v.em(x - 1, 0, z)) || buraco(v.em(x, 0, z + 1))
						|| buraco(v.em(x, 0, z - 1)))) {
					n++;
				}
			}
		}
		return n;
	}

	/** Alguma explosão da planta alcança o lote (a parede do cofre pode ter ido com ela)? */
	private static boolean explodido(Predio p, List<Explosao> explosoes) {
		for (Explosao e : explosoes) {
			double fx = Math.max(0, Math.max(p.x0() - e.x(), e.x() - p.x1() - 1));
			double fz = Math.max(0, Math.max(p.z0() - e.z(), e.z() - p.z1() - 1));
			if (fx * fx + fz * fz < e.raio() * e.raio()) {
				return true;
			}
		}
		return false;
	}

	/** Os retângulos dos dois lotes têm uma célula em comum? */
	private static boolean sobrepoe(Predio a, Predio b) {
		return a.x0() <= b.x1() && b.x0() <= a.x1() && a.z0() <= b.z1() && b.z0() <= a.z1();
	}
}
