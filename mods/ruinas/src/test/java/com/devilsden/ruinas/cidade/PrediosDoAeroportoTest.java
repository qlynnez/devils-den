package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * Os prédios do aeroporto (M4A1d) desenhados pelo Arquiteto: nenhuma peça solta (com e sem as explosões da planta: o
 * hangar desabado, a torre partida, o terminal bombardeado), a escada da torre chega na cabine, cada um com a cara do que
 * era, e o mesmo tamanho não dá o mesmo desenho.
 */
class PrediosDoAeroportoTest {
	private static Predio predio(Tipo tipo, int largura, int profundidade, int andares, double estado, Frente frente, long semente) {
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + profundidade - 1, andares, 70, Estilo.values()[(int) (semente & 3)], frente,
				estado, semente);
	}

	/**
	 * Toda peça sólida está ligada ao chão pelas seis faces (a conta do ArquitetoTest). No aeroporto o piso é H, o próprio
	 * pavimento: debaixo de uma célula vazia (NADA) do nível 0 fica o pátio, que segura o que está em cima dela (o entulho da
	 * ponte de embarque caída).
	 */
	static int soltas(Volume v) {
		boolean[] preso = new boolean[v.largura * v.altura * v.profundidade];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[z * v.largura + x] = true;
					fila.add(new int[] {x, 0, z});
				} else if (v.em(x, 0, z) == Peca.NADA && v.em(x, 1, z).solida()) {
					preso[(v.profundidade + z) * v.largura + x] = true;
					fila.add(new int[] {x, 1, z});
				}
			}
		}
		int[][] vizinhos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : vizinhos) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (v.dentro(x, y, z) && v.em(x, y, z).solida() && !preso[(y * v.profundidade + z) * v.largura + x]) {
					preso[(y * v.profundidade + z) * v.largura + x] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		int soltas = 0;
		for (int i = 0; i < preso.length; i++) {
			int x = i % v.largura;
			int z = (i / v.largura) % v.profundidade;
			int y = i / (v.largura * v.profundidade);
			if (v.em(x, y, z).solida() && !preso[i]) {
				soltas++;
			}
		}
		return soltas;
	}

	/** Um prédio do aeroporto sorteado, do tamanho que a planta usa. */
	private static Predio sorteado(Tipo tipo, SplittableRandom r, double estado) {
		Frente f = Frente.values()[r.nextInt(4)];
		return switch (tipo) {
			case TERMINAL -> {
				boolean grande = r.nextBoolean();
				int comprimento = grande ? 180 + r.nextInt(77) : 60 + r.nextInt(80);
				int fundo = (grande ? PrediosDoAeroporto.CORPO_INTERNACIONAL : PrediosDoAeroporto.CORPO_REGIONAL) + (r.nextBoolean() ? 20 : 0);
				boolean troca = f == Frente.LESTE || f == Frente.OESTE;
				yield predio(tipo, troca ? fundo : comprimento, troca ? comprimento : fundo, grande ? 3 : 2, estado, f, r.nextLong());
			}
			case HANGAR -> {
				int w = r.nextInt(3) == 0 ? 12 : 40 + 4 * r.nextInt(7);
				int d = w == 12 ? 12 : 32 + 4 * r.nextInt(5);
				yield predio(tipo, w, d, 1, estado, f, r.nextLong());
			}
			case TORRE_DE_CONTROLE -> {
				int lado = r.nextBoolean() ? 14 : 16;
				yield predio(tipo, lado, lado, 1, estado, f, r.nextLong());
			}
			default -> predio(tipo, 24 + r.nextInt(9), 14, 1, estado, f, r.nextLong());
		};
	}

	@Test
	void nenhumPredioDoAeroportoFicaVoando() {
		SplittableRandom r = new SplittableRandom(23);
		Tipo[] tipos = {Tipo.TERMINAL, Tipo.HANGAR, Tipo.TORRE_DE_CONTROLE, Tipo.TANQUES};
		int conferidos = 0;
		for (int i = 0; i < 240; i++) {
			Tipo tipo = tipos[i % tipos.length];
			Predio p = sorteado(tipo, r, 0.05 + 0.9 * r.nextDouble());
			// as explosões da planta: no meio do teto (o hangar desabado), no fuste (a torre partida) ou soltas
			List<Explosao> explosoes = switch (r.nextInt(3)) {
				case 0 -> List.of();
				case 1 -> List.of(new Explosao((p.x0() + p.x1()) / 2.0, 70 + 4 + r.nextInt(14), (p.z0() + p.z1()) / 2.0, 4 + r.nextInt(20)));
				default -> List.of(new Explosao(p.x0() + r.nextInt(p.largura()), 72 + r.nextInt(8), p.z0() + r.nextInt(p.profundidade()), 6 + r.nextInt(7)));
			};
			Volume v = Arquiteto.projetar(p, explosoes);
			assertEquals(0, soltas(v), "peças soltas em " + p);
			conferidos++;
		}
		System.out.printf(Locale.ROOT, "[medida] %d prédios do aeroporto sorteados, com e sem explosão: nenhuma peça solta%n", conferidos);
	}

	@Test
	void aEscadaDaTorreChegaNaCabine() {
		SplittableRandom r = new SplittableRandom(31);
		for (int i = 0; i < 80; i++) {
			int lado = i % 2 == 0 ? 14 : 16;
			Predio p = predio(Tipo.TORRE_DE_CONTROLE, lado, lado, 1, 0.97, Frente.NORTE, r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			// a cabine: o piso de laje no canto dela (c − 5, c − 5), acima da base
			int c = lado / 2;
			int cabine = -1;
			for (int y = Predio.ALTURA_DO_ANDAR + 4; y < v.altura; y++) {
				if (v.em(c - 5, y, c - 5) == Peca.LAJE && v.em(c - 5, y + 1, c - 5) == Peca.PILAR) {
					cabine = y;
					break;
				}
			}
			assertTrue(cabine > 0, "sem cabine na torre " + p);
			boolean chega = false;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					chega |= v.em(x, cabine, z).escada();
				}
			}
			assertTrue(chega, "a escada não chega na cabine (" + cabine + ") da torre " + p);
			// o vidro da cabine
			int vidros = 0;
			for (int y = cabine + 1; y <= cabine + 3; y++) {
				for (int x = c - 5; x <= c + 4; x++) {
					Peca q = v.em(x, y, c - 5);
					vidros += q == Peca.VIDRO_X || q == Peca.VIDRO_FUME || q == Peca.VIDRO_QUEBRADO_X ? 1 : 0;
				}
			}
			assertTrue(vidros > 0 || v.contar(Peca.QUEIMADO) > 0, "a cabine sem vidro nem fogo: " + p);
		}
	}

	@Test
	void cadaUmTemACaraDoQueEraESaiDiferente() {
		SplittableRandom r = new SplittableRandom(41);
		for (Tipo tipo : new Tipo[] {Tipo.TERMINAL, Tipo.HANGAR, Tipo.TORRE_DE_CONTROLE, Tipo.TANQUES}) {
			Set<String> assinaturas = new HashSet<>();
			int comACara = 0;
			for (int i = 0; i < 100; i++) {
				int[] lado = switch (tipo) {
					case TERMINAL -> new int[] {120, PrediosDoAeroporto.CORPO_REGIONAL + 20};
					case HANGAR -> new int[] {40, 32};
					case TORRE_DE_CONTROLE -> new int[] {14, 14};
					default -> new int[] {28, 14};
				};
				Predio p = predio(tipo, lado[0], lado[1], tipo == Tipo.TERMINAL ? 2 : 1, 0.97, Frente.NORTE, r.nextLong());
				Volume v = Arquiteto.projetar(p, List.of());
				StringBuilder a = new StringBuilder();
				for (Peca q : Peca.values()) {
					a.append(v.contar(q)).append(',');
				}
				assinaturas.add(a.toString());
				boolean cara = switch (tipo) {
					case TERMINAL -> v.contar(Peca.CALCADA) > 0 && v.contar(Peca.VIDRO_FUME) + v.contar(Peca.VIDRO_X) + v.contar(Peca.VIDRO_QUEBRADO_X) > 20;
					case HANGAR -> v.contar(Peca.VIGA_Y) > 4 && v.contar(Peca.CHAPA) > 100;
					case TORRE_DE_CONTROLE -> v.contar(Peca.ESCADA_N) + v.contar(Peca.ESCADA_S) > 8;
					default -> v.contar(Peca.CHAPA) > 50;
				};
				comACara += cara ? 1 : 0;
			}
			System.out.printf(Locale.ROOT, "[medida] 100 %s do mesmo tamanho: %d desenhos diferentes, %d com a cara do que era%n", tipo,
					assinaturas.size(), comACara);
			assertTrue(assinaturas.size() >= 90, tipo + ": " + assinaturas.size());
			assertTrue(comACara >= 95, tipo + ": " + comACara);
		}
	}

	@Test
	void oTerminalTemAsPontesEOFogo() {
		SplittableRandom r = new SplittableRandom(53);
		int comPonte = 0;
		int comFogo = 0;
		for (int i = 0; i < 60; i++) {
			Predio p = predio(Tipo.TERMINAL, 200, PrediosDoAeroporto.CORPO_INTERNACIONAL + 20, 3, 0.2 + 0.6 * r.nextDouble(), Frente.NORTE, r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			// a ponte: chapa no nível do andar de cima, além do corpo
			boolean ponte = false;
			for (int x = 0; x < v.largura; x++) {
				for (int z = PrediosDoAeroporto.CORPO_INTERNACIONAL + 2; z < v.profundidade; z++) {
					ponte |= v.em(x, Predio.ALTURA_DO_ANDAR, z) == Peca.CHAPA;
				}
			}
			comPonte += ponte ? 1 : 0;
			comFogo += v.contar(Peca.QUEIMADO) > 0 ? 1 : 0;
		}
		System.out.printf(Locale.ROOT, "[medida] 60 terminais internacionais: %d com ponte de embarque de pé, %d com partes queimadas%n", comPonte, comFogo);
		assertTrue(comPonte > 30, "pontes: " + comPonte);
		assertTrue(comFogo > 15 && comFogo < 60, "queimados: " + comFogo);
	}

	/**
	 * A PARTE 3 DO TERMINAL (a decoração parte 3, a frente 1R, 18/10/2026) e a PROVA DO LIMITE: em 40 terminais sorteados, o desenho pronto
	 * na regra de antes é o de hoje, célula a célula, menos a fileira do check-in (a BASE que virou ar), o anel (a CHAPA que virou a esteira) e o
	 * poste da ilha (o ar que virou chapa, no centro do anel); os números pintados ficam no ar colados numa parede firme; e os contratos da
	 * decoração (fileiraDoCheckIn, aneisDaRestituicao) dão os lugares certos no Volume pronto.
	 */
	@Test
	void aParte3DoTerminalSoMudaAFileiraOAnelEOPosteDaIlha() {
		java.util.SplittableRandom r = new java.util.SplittableRandom(18102026);
		int terminais = 0;
		int esteiras = 0;
		int fileiras = 0;
		int numeros = 0;
		int curvas = 0;
		for (int i = 0; i < 40; i++) {
			Predio p = sorteado(Tipo.TERMINAL, r, 0.25 + 0.7 * r.nextDouble());
			Volume hoje = Arquiteto.projetar(p, List.of());
			Volume antes = com.devilsden.ruinas.cidade.RegraDaParte3.naRegraDeAntes(() -> Arquiteto.projetar(p, List.of()));
			java.util.Set<Long> fileira = new java.util.HashSet<>();
			for (int[] c : PrediosDoAeroporto.fileiraDoCheckIn(p)) {
				fileira.add(((long) c[0] << 32) ^ c[1]);
				assertTrue(c[2] >= 0 && c[2] <= 3);
			}
			List<int[]> aneis = PrediosDoAeroporto.aneisDaRestituicao(p);
			assertEquals(1, aneis.size(), "um anel por terminal");
			int[] a = aneis.get(0);
			int cx = (a[0] + a[2]) / 2;
			int cz = (a[1] + a[3]) / 2;
			for (int y = 0; y < hoje.altura; y++) {
				for (int z = 0; z < hoje.profundidade; z++) {
					for (int x = 0; x < hoje.largura; x++) {
						Peca h = hoje.em(x, y, z);
						Peca v = antes.em(x, y, z);
						if (h == v && hoje.rumo(x, y, z) == antes.rumo(x, y, z)) {
							continue;
						}
						boolean daFileira = y == 1 && fileira.contains(((long) x << 32) ^ z) && v == Peca.BASE && h == Peca.AR;
						boolean doAnel = y == 1 && v == Peca.CHAPA && h == Peca.ESTEIRA_DE_RESTITUICAO && x >= a[0] && x <= a[2] && z >= a[1] && z <= a[3];
						boolean daIlha = (y == 1 || y == 2) && x == cx && z == cz && v == Peca.AR && h == Peca.CHAPA;
						assertTrue(daFileira || doAnel || daIlha, String.format("mudou fora da parte 3: (%d, %d, %d) %s -> %s", x, y, z, v, h));
						fileiras += daFileira ? 1 : 0;
						esteiras += doAnel ? 1 : 0;
					}
				}
			}
			for (Volume.Marca n : hoje.numeros()) {
				numeros++;
				assertEquals(Peca.AR, hoje.em(n.x(), n.y(), n.z()), "o número fora do ar");
				int atras = (n.rumo() + 2) & 3;
				int dx = atras == 1 ? 1 : atras == 3 ? -1 : 0;
				int dz = atras == 2 ? 1 : atras == 0 ? -1 : 0;
				assertTrue(hoje.em(n.x() + dx, n.y(), n.z() + dz).solida(), "o número voando: " + n);
				assertTrue((n.valor() & 15) >= 1 && (n.valor() & 15) <= 9, "o algarismo: " + n);
			}
			for (int z = a[1]; z <= a[3]; z++) {
				for (int x = a[0]; x <= a[2]; x++) {
					curvas += (x == a[0] || x == a[2]) && (z == a[1] || z == a[3]) && hoje.em(x, 1, z) == Peca.ESTEIRA_DE_RESTITUICAO ? 1 : 0;
				}
			}
			terminais++;
		}
		System.out.printf(java.util.Locale.ROOT, "[medida] a parte 3 do terminal em %d terminais: %d células de esteira (%d quinas), %d da fileira do check-in "
				+ "viraram ar, %d números pintados; nada mais mudou%n", terminais, esteiras, curvas, fileiras, numeros);
		assertTrue(esteiras >= 12 * terminais / 2 && fileiras > terminais && numeros >= terminais, "a parte 3 quase não apareceu");
	}
}
