package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

/**
 * NADA FLUTUANDO NA 3D (as respostas do dono de 01/11/2026: "queremos evitar blocos flutuantes ao máximo"; a frente 3D, 05/11/2026): no
 * MODELO (o JSON que o jogo lê, cada variante, o gasto e o tombado; o giro de cada elemento), cada peça da 3D encosta de verdade no que a
 * segura, sem ar no meio e sem passar dele, e nenhum pedaço fica solto (os voxels de 1/4 de px que se tocam: cada pedaço com um voxel num
 * apoio). Os apoios de cada desenho: o CHÃO (y = 0) dos do chão; a PAREDE de trás (z = 16) do armário aéreo e do carrinho de mão encostado; o
 * gancho da rede na parede do oeste (x = 0) e o pano até o pedaço seguinte (x = 16); o cordão das bandeirinhas no PLANO DO ALAMBRADO (x = -7:
 * o plano de 7 a 9 px do bloco do apoio) e até o pedaço seguinte (x = 0 e 16), o pendurado preso no de cima (y = 16) e o do alto descendo até o
 * pé do bloco (y = 0); o tronco do manequim no PLANO DA VIDRAÇA (z = -7). O cordão e as notas são finos de propósito (o barbante, o papel):
 * neles, o encosto no plano não pede o elemento grosso.
 */
class Presos3DTest {
	/** O voxel da conta dos pedaços (px) e a folga do plano. */
	private static final double R = 0.25;
	private static final double FOLGA = 0.02;
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_decoracao/models/block");

	static final Presos3ITest.Plano CHAO = Presos3ITest.CHAO;
	static final Presos3ITest.Plano PAREDE = Presos3ITest.PAREDE;
	static final Presos3ITest.Plano OESTE = Presos3ITest.OESTE;
	static final Presos3ITest.Plano LESTE = Presos3ITest.LESTE;
	static final Presos3ITest.Plano ALAMBRADO = new Presos3ITest.Plano("o plano do alambrado", 0, -7, false);
	static final Presos3ITest.Plano VIDRACA = new Presos3ITest.Plano("o plano da vidraça", 2, -7, false);
	static final Presos3ITest.Plano DE_CIMA = new Presos3ITest.Plano("o pedaço de cima", 1, 16, true);
	static final Presos3ITest.Plano PE_DO_BLOCO = new Presos3ITest.Plano("o pé do bloco", 1, 0, false);

	/** Os apoios do desenho da variante (o que o desenho promete; o lugar dele no mundo é o Frente3DTest.aContaPassaPelaRegraDoMundo). */
	static List<Presos3ITest.Plano> apoios(Mobilia m, int v) {
		return switch (m) {
			case ARMARIO_AEREO -> v == 6 ? List.of(CHAO) : List.of(PAREDE);
			case REDE_DE_DORMIR -> switch (v) {
				case 0, 3, 1, 2, 4 -> List.of(OESTE, LESTE);
				case 5 -> List.of(OESTE, CHAO);
				default -> List.of(CHAO);
			};
			case BANDEIRINHAS -> {
				if (v == Praca3D.PENDURADO_DO_ALTO) {
					yield List.of(ALAMBRADO, PE_DO_BLOCO);
				}
				if (v == Praca3D.PENDURADO) {
					yield List.of(DE_CIMA);
				}
				if (Praca3D.noChaoDoCordao(v)) {
					yield List.of(CHAO);
				}
				yield v % 6 == Praca3D.PONTA ? List.of(ALAMBRADO, LESTE) : List.of(OESTE, LESTE);
			}
			case MANEQUIM_DESMONTADO -> v >= 7 ? List.of(CHAO, VIDRACA) : List.of(CHAO);
			case CARRINHO_DE_MAO -> v == 4 ? List.of(CHAO, PAREDE) : List.of(CHAO);
			default -> List.of(CHAO);
		};
	}

	/** O desenho é fino de propósito (o barbante do cordão, as notas, os brinquedos de papel e de EVA): o encosto não pede o elemento grosso. */
	static boolean fino(Mobilia m) {
		return m == Mobilia.BANDEIRINHAS || m == Mobilia.CEDULAS_ESPALHADAS || m == Mobilia.BRINQUEDOS_NO_CHAO || m == Mobilia.REDE_DE_DORMIR;
	}

	/** Os blocos da 3D (os novos e os de hoje com as variantes novas: só as novas). */
	static List<int[]> modelos() {
		List<int[]> l = new ArrayList<>();
		for (Mobilia m : Frente3DTest.NOVOS) {
			for (int v = 0; v < m.variantes(); v++) {
				l.add(new int[] {m.ordinal(), v});
			}
		}
		for (Mobilia m : List.of(Mobilia.CAMA_DE_SOLTEIRO, Mobilia.BALANCO, Mobilia.ESCORREGADOR, Mobilia.GANGORRA)) {
			for (int v = 1; v < m.variantes(); v++) {
				l.add(new int[] {m.ordinal(), v});
			}
		}
		return l;
	}

	/** O modelo encosta nos planos e não passa deles, sem pedaço solto: vazio, ou o motivo (a conta do Presos3ITest, com o 'fino'). */
	static String preso(List<PenduradosPresosTest.Elemento> els, List<Presos3ITest.Plano> planos, boolean fino) {
		double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (PenduradosPresosTest.Elemento e : els) {
			for (double[] p : Presos3ITest.cantos(e)) {
				for (int q = 0; q < 3; q++) {
					lo[q] = Math.min(lo[q], p[q]);
					hi[q] = Math.max(hi[q], p[q]);
				}
			}
		}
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
			for (double[] p : Presos3ITest.cantos(e)) {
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
		for (Presos3ITest.Plano pl : planos) {
			double extremo = pl.peloMaximo() ? -Double.MAX_VALUE : Double.MAX_VALUE;
			boolean grosso = false;
			for (PenduradosPresosTest.Elemento e : els) {
				double m = pl.peloMaximo() ? -Double.MAX_VALUE : Double.MAX_VALUE;
				for (double[] p : Presos3ITest.cantos(e)) {
					m = pl.peloMaximo() ? Math.max(m, p[pl.eixo()]) : Math.min(m, p[pl.eixo()]);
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
			if (!grosso && !fino) {
				return "encosta em " + pl.nome() + " só por uma peça fina";
			}
			for (int i = 0; i < dono.length; i++) {
				if (dono[i] < 0) {
					continue;
				}
				int iz = i % nz;
				int iy = (i / nz) % ny;
				int ix = i / (nz * ny);
				double[] p = {x0 + (ix + 0.5) * R, y0 + (iy + 0.5) * R, z0 + (iz + 0.5) * R};
				noApoio[i] |= Math.abs(p[pl.eixo()] - pl.valor()) <= R;
			}
		}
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
	void todaPecaDa3DEncostaNoQueASegura() throws IOException {
		Map<String, String> soltos = new TreeMap<>();
		int modelos = 0;
		for (int[] mv : modelos()) {
			Mobilia m = Mobilia.values()[mv[0]];
			List<String> nomes = new ArrayList<>();
			String base = PenduradosPresosTest.modelo(m, mv[1]);
			if (m.duplo()) {
				// o de dois blocos: as duas partes (a cabeceira e os pés), cada uma com o chão
				String v = mv[1] == 0 ? "" : "_v" + mv[1];
				nomes.add(m.id() + "_cabeceira" + v);
				nomes.add(m.id() + "_pes" + v);
			} else {
				nomes.add(base);
			}
			for (String n0 : nomes) {
				for (String n : List.of(n0, n0 + "_gasto", n0 + "_tombado")) {
					if (!Files.exists(MODELOS.resolve(n + ".json"))) {
						continue;
					}
					// o tombado está sempre no chão
					List<Presos3ITest.Plano> planos = n.endsWith("_tombado") ? List.of(CHAO) : apoios(m, mv[1]);
					String r = preso(PenduradosPresosTest.elementos(n), planos, fino(m) || n.endsWith("_tombado"));
					modelos++;
					if (!r.isEmpty()) {
						soltos.put(n, r);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as peças da 3D no modelo: %d modelos, soltos %s%n", modelos, soltos);
		assertTrue(modelos >= 300, "poucos modelos: " + modelos);
		assertTrue(soltos.isEmpty(), "peças da 3D sem encostar no que as segura: " + soltos);
	}
}
