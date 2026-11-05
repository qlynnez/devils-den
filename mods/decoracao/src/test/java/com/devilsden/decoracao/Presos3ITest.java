package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;

/**
 * NADA FLUTUANDO NA 3I (as respostas do dono de 01/11/2026: "queremos evitar blocos flutuantes ao máximo"; a frente 3I, 05/11/2026): cada
 * peça presa da 3I encosta de verdade no que a segura, sem ar no meio e sem atravessar:
 * <ul>
 * <li>NO MODELO (o JSON que o jogo lê, cada variante e o gasto dela; o giro de cada elemento): o extremo do modelo do lado do apoio fica NO
 * PLANO dele, a menos de 0,02 px, por um elemento grosso (1 px ou mais em duas medidas), e nada passa dele: o PAINEL da grade (o alambrado,
 * a grade, o portão de aço, a concertina, a vidraça do abrigo: o plano a 7 px do bloco de trás, z = 23), o CANO DO POSTE (de 6 a 10 px no meio
 * do bloco de trás: z = 22, e nada dentro dele), a PAREDE, o muro e o tronco (z = 16), o LESTE do canto e a SEGUINTE do dominó (x = 16 ou 0) e
 * o CHÃO (y = 0); e nenhum pedaço solto (os voxels de 1/4 de px que se tocam: cada pedaço com um voxel num apoio). A sacola e a folha na
 * grade e no poste, o relógio de ponto na parede (e o arrancado no chão), o guarda-sol no pé e na mesa, o colchão em pé, o lixo acumulado (a
 * parede, o canto e a grade) e as porta-pallets do dominó (o pé no chão, o canto de cima na seguinte).</li>
 * <li>NA AMOSTRA (as 7 cidades da 3I: os prédios e a rua): cada item da rua com a variante do apoio que ele tem (a do painel na grade e no vidro,
 * a da parede no muro e na fachada, a do canto no canto, a do poste no poste, a do tronco no tronco).</li>
 * </ul>
 * A placa de segurança da 3O (a forma de parede) e o relógio na parede de verdade do Volume ficam no Frente3ITest (a regra do mundo da indústria).
 */
class Presos3ITest {
	/** O voxel da conta dos pedaços (px). */
	private static final double R = 0.25;
	/** A folga do plano (px). */
	private static final double FOLGA = 0.02;

	/** Um plano de apoio: o eixo (0 x, 1 y, 2 z), o valor (px) e se o modelo encosta nele pelo lado de cima do eixo (o máximo) ou de baixo. */
	record Plano(String nome, int eixo, double valor, boolean peloMaximo) {
	}

	static final Plano GRADE = new Plano("a grade", 2, 23, true);
	static final Plano POSTE = new Plano("o poste", 2, 22, true);
	static final Plano PAREDE = new Plano("a parede", 2, 16, true);
	static final Plano LESTE = new Plano("o leste", 0, 16, true);
	static final Plano OESTE = new Plano("o oeste", 0, 0, false);
	static final Plano CHAO = new Plano("o chão", 1, 0, false);

	/** Os apoios do modelo da variante (o que o desenho promete: o lugar dele no mundo é o teste de baixo). */
	static List<Plano> apoios(Mobilia m, int v) {
		return switch (m) {
			case SACOLA_ENGANCHADA -> v <= 6 || v == 9 ? List.of(GRADE) : v <= 8 ? List.of(PAREDE) : List.of(PAREDE, CHAO);
			case FOLHA_PRESA -> v <= 2 ? List.of(GRADE) : v <= 4 ? List.of(POSTE) : List.of(PAREDE);
			case RELOGIO_DE_PONTO -> v <= 7 ? List.of(PAREDE) : List.of(CHAO);
			case GUARDA_SOL -> List.of(CHAO);
			case COLCHAO_NO_CHAO -> List.of(PAREDE, CHAO);
			case LIXO_ACUMULADO -> switch (v & 3) {
				case 0, 1 -> List.of(PAREDE, CHAO);
				case 2 -> List.of(PAREDE, LESTE, CHAO);
				default -> List.of(GRADE, CHAO);
			};
			case PRATELEIRA_PORTA_PALLET -> v == 6 ? List.of(LESTE, CHAO) : List.of(OESTE, CHAO);
			default -> throw new IllegalArgumentException(m.toString());
		};
	}

	/** As variantes presas de cada peça (o colchão: só o em pé; a porta-pallet: só as do dominó). */
	static List<int[]> presas() {
		List<int[]> l = new ArrayList<>();
		for (Mobilia m : List.of(Mobilia.SACOLA_ENGANCHADA, Mobilia.FOLHA_PRESA, Mobilia.RELOGIO_DE_PONTO, Mobilia.GUARDA_SOL, Mobilia.LIXO_ACUMULADO)) {
			for (int v = 0; v < m.variantes(); v++) {
				l.add(new int[] {m.ordinal(), v});
			}
		}
		l.add(new int[] {Mobilia.COLCHAO_NO_CHAO.ordinal(), 2});
		l.add(new int[] {Mobilia.PRATELEIRA_PORTA_PALLET.ordinal(), 6});
		l.add(new int[] {Mobilia.PRATELEIRA_PORTA_PALLET.ordinal(), 7});
		return l;
	}

	/** Os 8 cantos do elemento girado (px). */
	static double[][] cantos(PenduradosPresosTest.Elemento e) {
		double[][] c = new double[8][];
		for (int k = 0; k < 8; k++) {
			double[] p = {(k & 1) == 0 ? e.de()[0] : e.ate()[0], (k & 2) == 0 ? e.de()[1] : e.ate()[1], (k & 4) == 0 ? e.de()[2] : e.ate()[2]};
			if (e.angulo() != 0) {
				double a = Math.toRadians(e.angulo());
				int i = (e.eixo() + 1) % 3;
				int j = (e.eixo() + 2) % 3;
				double di = p[i] - e.origem()[i];
				double dj = p[j] - e.origem()[j];
				p[i] = e.origem()[i] + di * Math.cos(a) - dj * Math.sin(a);
				p[j] = e.origem()[j] + di * Math.sin(a) + dj * Math.cos(a);
			}
			c[k] = p;
		}
		return c;
	}

	/**
	 * O modelo encosta nos planos e não passa deles, sem pedaço solto: vazio, ou o motivo. O poste: o extremo em z entre x 6 e 10 (o cano) é o
	 * plano, e nenhum voxel dentro do cano (a folha abraça o cano dos lados).
	 */
	static String preso(List<PenduradosPresosTest.Elemento> els, List<Plano> planos) {
		double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (PenduradosPresosTest.Elemento e : els) {
			for (double[] p : cantos(e)) {
				for (int q = 0; q < 3; q++) {
					lo[q] = Math.min(lo[q], p[q]);
					hi[q] = Math.max(hi[q], p[q]);
				}
			}
		}
		// os voxels (com a folga de meio voxel: os elementos que se tocam ficam no mesmo pedaço)
		double x0 = Math.floor(lo[0]) - 1;
		double y0 = Math.floor(lo[1]) - 1;
		double z0 = Math.floor(lo[2]) - 1;
		int nx = (int) Math.ceil((hi[0] + 1 - x0) / R);
		int ny = (int) Math.ceil((hi[1] + 1 - y0) / R);
		int nz = (int) Math.ceil((hi[2] + 1 - z0) / R);
		int[] dono = new int[nx * ny * nz];
		java.util.Arrays.fill(dono, -1);
		for (int k = 0; k < els.size(); k++) {
			PenduradosPresosTest.Elemento e = els.get(k);
			double[] a = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] b = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (double[] p : cantos(e)) {
				for (int q = 0; q < 3; q++) {
					a[q] = Math.min(a[q], p[q]);
					b[q] = Math.max(b[q], p[q]);
				}
			}
			for (int ix = Math.max(0, (int) ((a[0] - x0) / R) - 1); ix <= Math.min(nx - 1, (int) ((b[0] - x0) / R) + 1); ix++) {
				for (int iy = Math.max(0, (int) ((a[1] - y0) / R) - 1); iy <= Math.min(ny - 1, (int) ((b[1] - y0) / R) + 1); iy++) {
					for (int iz = Math.max(0, (int) ((a[2] - z0) / R) - 1); iz <= Math.min(nz - 1, (int) ((b[2] - z0) / R) + 1); iz++) {
						if (e.contem(x0 + (ix + 0.5) * R, y0 + (iy + 0.5) * R, z0 + (iz + 0.5) * R, R * 0.55)) {
							dono[(ix * ny + iy) * nz + iz] = k;
						}
					}
				}
			}
		}
		boolean[] noApoio = new boolean[dono.length];
		for (Plano pl : planos) {
			// o extremo do lado do apoio (no poste, só o do cano: x de 6 a 10)
			double extremo = pl.peloMaximo() ? -Double.MAX_VALUE : Double.MAX_VALUE;
			boolean grosso = false;
			for (PenduradosPresosTest.Elemento e : els) {
				double[][] c = cantos(e);
				double m = pl.peloMaximo() ? -Double.MAX_VALUE : Double.MAX_VALUE;
				boolean noCano = false;
				for (double[] p : c) {
					m = pl.peloMaximo() ? Math.max(m, p[pl.eixo()]) : Math.min(m, p[pl.eixo()]);
					noCano |= p[0] > 6 && p[0] < 10;
				}
				if (pl == POSTE && !noCano && !(cantos(e)[0][0] <= 6 && cantos(e)[7][0] >= 10)) {
					continue;
				}
				if (pl.peloMaximo() ? m > extremo + 1e-9 : m < extremo - 1e-9) {
					extremo = m;
					grosso = e.grosso();
				} else if (Math.abs(m - extremo) <= 1e-9) {
					grosso |= e.grosso();
				}
			}
			if (Math.abs(extremo - pl.valor()) > FOLGA) {
				return "fora do plano de " + pl.nome() + " (" + pl.valor() + "): o extremo em " + String.format(Locale.ROOT, "%.3f", extremo);
			}
			if (!grosso) {
				return "encosta em " + pl.nome() + " só por uma peça fina";
			}
			for (int ix = 0; ix < nx; ix++) {
				for (int iy = 0; iy < ny; iy++) {
					for (int iz = 0; iz < nz; iz++) {
						int i = (ix * ny + iy) * nz + iz;
						if (dono[i] < 0) {
							continue;
						}
						double[] p = {x0 + (ix + 0.5) * R, y0 + (iy + 0.5) * R, z0 + (iz + 0.5) * R};
						if (pl == POSTE && p[0] > 6 + R && p[0] < 10 - R && p[2] > 22 + R && p[2] < 26 - R) {
							return "dentro do cano do poste";
						}
						noApoio[i] |= Math.abs(p[pl.eixo()] - pl.valor()) <= R;
					}
				}
			}
		}
		// cada pedaço (os voxels que se tocam) com um voxel num apoio
		int[][] passos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		boolean[] visto = new boolean[dono.length];
		for (int i = 0; i < dono.length; i++) {
			if (dono[i] < 0 || visto[i]) {
				continue;
			}
			ArrayDeque<Integer> f = new ArrayDeque<>();
			f.add(i);
			visto[i] = true;
			boolean preso = false;
			while (!f.isEmpty()) {
				int a = f.poll();
				preso |= noApoio[a];
				int iz = a % nz;
				int iy = (a / nz) % ny;
				int ix = a / (nz * ny);
				for (int[] p : passos) {
					int jx = ix + p[0];
					int jy = iy + p[1];
					int jz = iz + p[2];
					if (jx < 0 || jy < 0 || jz < 0 || jx >= nx || jy >= ny || jz >= nz) {
						continue;
					}
					int b = (jx * ny + jy) * nz + jz;
					if (dono[b] >= 0 && !visto[b]) {
						visto[b] = true;
						f.add(b);
					}
				}
			}
			if (!preso) {
				return "um pedaço solto no ar (o elemento " + dono[i] + ")";
			}
		}
		return "";
	}

	@Test
	void todaPecaPresaDa3IEncostaNoQueASegura() throws IOException {
		Map<String, String> soltos = new TreeMap<>();
		int modelos = 0;
		for (int[] mv : presas()) {
			Mobilia m = Mobilia.values()[mv[0]];
			String nome = PenduradosPresosTest.modelo(m, mv[1]);
			List<Plano> planos = apoios(m, mv[1]);
			for (String n : List.of(nome, nome + "_gasto")) {
				if (n.endsWith("_gasto") && !Files.exists(java.nio.file.Path.of("src/main/resources/assets/devilsden_decoracao/models/block", n + ".json"))) {
					continue;
				}
				String r = preso(PenduradosPresosTest.elementos(n), planos);
				modelos++;
				if (!r.isEmpty()) {
					soltos.put(n, r);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as peças presas da 3I no modelo: %d modelos, soltos %s%n", modelos, soltos);
		assertTrue(modelos >= 80, "poucos modelos: " + modelos);
		assertTrue(soltos.isEmpty(), "peças da 3I sem encostar no que as segura: " + soltos);
	}

	/** O apoio do item da rua pede o plano que o modelo da variante dele tem (no mundo, a variante do lixo acumulado leva o chão do bioma). */
	static boolean combina(Rua3I.Item i) {
		List<Plano> planos = i.mobilia() == Mobilia.COLCHAO_NO_CHAO && i.variante() != 2 || i.mobilia() == Mobilia.SACOLA_ENGANCHADA && i.apoio() == Rua3I.Apoio.CHAO
				? List.of(CHAO) : apoiosOuChao(i.mobilia(), i.variante());
		return switch (i.apoio()) {
			case PAINEL, CONCERTINA -> planos.contains(GRADE);
			case PAREDE, TRONCO -> planos.contains(PAREDE) && !planos.contains(LESTE);
			case CANTO -> planos.contains(PAREDE) && planos.contains(LESTE);
			case POSTE -> planos.contains(POSTE);
			case CHAO -> true;
		};
	}

	private static List<Plano> apoiosOuChao(Mobilia m, int v) {
		try {
			return apoios(m, v);
		} catch (IllegalArgumentException e) {
			return List.of(CHAO);
		}
	}

	@Test
	void cadaItemDaRuaTemAVarianteDoApoioDele() {
		Rodovias r = LixoNasRuasTest.mundo();
		Map<String, Integer> conta = new TreeMap<>();
		for (Povoado c : LixoNasRuasTest.cidades()) {
			for (Rua3I.Item i : Frente3ITest.daCidade(r, c, 800)) {
				if (i.apoio() == Rua3I.Apoio.CHAO) {
					continue;
				}
				assertTrue(combina(i), "a variante fora do apoio dela: " + i);
				conta.merge(i.mobilia().id() + " " + i.variante() + " " + i.apoio().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os presos da rua da 3I, cada um com a variante do apoio dele: %s%n", conta);
		for (Rua3I.Apoio a : List.of(Rua3I.Apoio.PAINEL, Rua3I.Apoio.PAREDE, Rua3I.Apoio.POSTE, Rua3I.Apoio.TRONCO)) {
			assertTrue(conta.keySet().stream().anyMatch(k -> k.endsWith(" " + a.name().toLowerCase(Locale.ROOT))), "nenhum preso em " + a + ": " + conta);
		}
	}
}
