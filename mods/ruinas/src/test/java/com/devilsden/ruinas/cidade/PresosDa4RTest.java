package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.estrada.JuntasDoPoste;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Rua4R;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * OS PRESOS DO POSTE PRESOS DE VERDADE (a F1 da rota nova, 27/11/2026; o dono, 14/11/2026: o tênis no poste da vila "parece flutuar, sem nada
 * que o prenda ao poste"; a regra dele, "nada flutuando"). O bloco {@code pipa_presa} (BlocosDa4R) tem as formas 0 a 3 no mundo: a PIPA e a
 * ARMAÇÃO ao lado do CANO do poste (ou do tronco da árvore da praça), o TÊNIS e a SACOLA debaixo do BRAÇO. O apoio fino fica no MEIO do bloco
 * vizinho, não na divisa (a 4R supunha o y 16 e o z 16, e as quatro ficavam a 6 px dele): no modelo, virado para o norte, o braço deitado é a
 * barra de y 22 a 26 e z 6 a 10 (ao longo do x) e o cano é a de x 6 a 10 e z 22 a 26 (ao longo do y).
 * <ul>
 * <li>NO MODELO (o JSON que o jogo lê; os voxels de 1/4 de px, com o giro de cada elemento, a conta do {@code Presos3ITest} da decoração):
 * nada entra no apoio; o modelo ABRAÇA o apoio (o cadarço e a alça cruzam o plano y 22, a face de baixo do braço, dos dois lados dele e fecham
 * por cima; a linha da pipa cruza o plano z 22, a face do cano do lado dela, dos dois lados e fecha atrás); o lado do peso ENCOSTA na face do
 * apoio por peça grossa (1 px ou mais em duas medidas: a de cima do braço, a de trás do cano, puxada pela pipa), com 1 px² ou mais; os lados
 * ficam a 0,3 px das faces de lado (nada nos 0,25 px junto delas: a lição duas-faces-no-mesmo-plano-piscam); e nenhum pedaço solto (cada
 * pedaço que se toca chega ao encosto).</li>
 * <li>NA AMOSTRA (as cidades do {@code Frente4RTest}: a conta da {@code Rua4R} e as praças): cada {@code pipa_presa} tem o apoio que o modelo
 * dela supõe: o tênis e a sacola debaixo do 1º bloco do braço do poste inteiro (o cano deitado reto, de través do rumo da peça); a pipa e a
 * armação ao lado do cano reto, de costas para ele; a da árvore, de costas para o tronco.</li>
 * </ul>
 * A forma 4 (a linha até o chão) nenhuma conta põe no mundo. Nenhuma checagem é de tempo.
 */
class PresosDa4RTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_ruinas/models/block");
	/** O voxel da conta (px). */
	private static final double R = 0.25;
	/** A grade dos voxels (px): o bloco e o que passa dele até o apoio. */
	private static final double X0 = -4, Y0 = -10, Z0 = -2;
	private static final int NX = (int) (24 / R), NY = (int) (42 / R), NZ = (int) (32 / R);

	/** Um elemento do modelo: o de e o até (px) e o giro (o eixo 0, 1, 2; o ângulo; a origem). */
	record Elemento(double[] de, double[] ate, int eixo, double angulo, double[] origem) {
		boolean fina() {
			for (int i = 0; i < 3; i++) {
				if (this.ate[i] - this.de[i] < R) {
					return true;
				}
			}
			return false;
		}

		boolean grosso() {
			int g = 0;
			for (int i = 0; i < 3; i++) {
				g += this.ate[i] - this.de[i] >= 1 - 1e-6 ? 1 : 0;
			}
			return g >= 2;
		}

		/** O ponto (px) está dentro (com a folga f), desfeito o giro (a mão direita em volta do eixo, o FaceBakery: de i para j)? */
		boolean contem(double x, double y, double z, double f) {
			double[] p = {x, y, z};
			if (this.angulo != 0) {
				double a = Math.toRadians(-this.angulo);
				int i = (this.eixo + 1) % 3;
				int j = (this.eixo + 2) % 3;
				double di = p[i] - this.origem[i];
				double dj = p[j] - this.origem[j];
				p[i] = this.origem[i] + di * Math.cos(a) - dj * Math.sin(a);
				p[j] = this.origem[j] + di * Math.sin(a) + dj * Math.cos(a);
			}
			for (int k = 0; k < 3; k++) {
				if (p[k] < this.de[k] - f || p[k] > this.ate[k] + f) {
					return false;
				}
			}
			return true;
		}
	}

	/** O apoio da forma: a barra (o mínimo e o máximo em cada eixo; o eixo comprido sem fim), a face do peso e os lados. */
	enum Apoio {
		/** o braço deitado (no bloco de cima): y de 22 a 26, z de 6 a 10, ao longo do x; o peso na face de cima (y 26) */
		BRACO(new double[] {-99, 22, 6}, new double[] {99, 26, 10}, 1, 26, 2),
		/** o cano em pé (no bloco ao sul): x de 6 a 10, z de 22 a 26, ao longo do y; o peso na face de trás (z 26) */
		CANO(new double[] {6, -99, 22}, new double[] {10, 99, 26}, 2, 26, 0);

		final double[] lo;
		final double[] hi;
		/** o eixo e o valor da face do peso */
		final int eixoDoPeso;
		final double peso;
		/** o eixo dos lados (os que ficam a 0,3 px) */
		final int eixoDosLados;

		Apoio(double[] lo, double[] hi, int eixoDoPeso, double peso, int eixoDosLados) {
			this.lo = lo;
			this.hi = hi;
			this.eixoDoPeso = eixoDoPeso;
			this.peso = peso;
			this.eixoDosLados = eixoDosLados;
		}

		/** O eixo da face de baixo (o braço: y 22) ou da do lado da pipa (o cano: z 22), que o modelo cruza dos dois lados do apoio. */
		int eixoDoPlano() {
			return this == BRACO ? 1 : 2;
		}
	}

	static Apoio apoio(int forma) {
		return forma == BlocosDa4R.TENIS_PENDURADO || forma == BlocosDa4R.SACOLA_PRESA ? Apoio.BRACO : Apoio.CANO;
	}

	static List<Elemento> elementos(String nome) throws IOException {
		JsonObject j = JsonParser.parseString(Files.readString(MODELOS.resolve(nome + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
		List<Elemento> l = new ArrayList<>();
		for (JsonElement e : j.getAsJsonArray("elements")) {
			JsonObject o = e.getAsJsonObject();
			double[] de = new double[3];
			double[] ate = new double[3];
			for (int i = 0; i < 3; i++) {
				de[i] = o.getAsJsonArray("from").get(i).getAsDouble();
				ate[i] = o.getAsJsonArray("to").get(i).getAsDouble();
			}
			int eixo = 0;
			double angulo = 0;
			double[] origem = new double[3];
			if (o.has("rotation")) {
				JsonObject r = o.getAsJsonObject("rotation");
				eixo = "xyz".indexOf(r.get("axis").getAsString());
				angulo = r.get("angle").getAsDouble();
				JsonArray or = r.getAsJsonArray("origin");
				for (int i = 0; i < 3; i++) {
					origem[i] = or.get(i).getAsDouble();
				}
			}
			l.add(new Elemento(de, ate, eixo, angulo, origem));
		}
		return l;
	}

	/** O centro do voxel (px). */
	private static double[] centro(int ix, int iy, int iz) {
		return new double[] {X0 + (ix + 0.5) * R, Y0 + (iy + 0.5) * R, Z0 + (iz + 0.5) * R};
	}

	/** O PRESO do modelo no apoio: vazio, ou o motivo; e a medida em 'medida' (os voxels no encosto e de cada lado do plano). */
	static String preso(List<Elemento> els, Apoio a, Map<String, Integer> medida) {
		int[] dono = new int[NX * NY * NZ];
		boolean[] grosso = new boolean[dono.length];
		java.util.Arrays.fill(dono, -1);
		for (int k = 0; k < els.size(); k++) {
			Elemento e = els.get(k);
			// a caixa do elemento girado (os 8 cantos), para varrer só os voxels perto dele
			double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int c = 0; c < 8; c++) {
				double[] p = {(c & 1) == 0 ? e.de()[0] : e.ate()[0], (c & 2) == 0 ? e.de()[1] : e.ate()[1], (c & 4) == 0 ? e.de()[2] : e.ate()[2]};
				if (e.angulo() != 0) {
					double ang = Math.toRadians(e.angulo());
					int i = (e.eixo() + 1) % 3;
					int j = (e.eixo() + 2) % 3;
					double di = p[i] - e.origem()[i];
					double dj = p[j] - e.origem()[j];
					p[i] = e.origem()[i] + di * Math.cos(ang) - dj * Math.sin(ang);
					p[j] = e.origem()[j] + di * Math.sin(ang) + dj * Math.cos(ang);
				}
				for (int q = 0; q < 3; q++) {
					lo[q] = Math.min(lo[q], p[q]);
					hi[q] = Math.max(hi[q], p[q]);
				}
			}
			int ax = Math.max(0, (int) Math.floor((lo[0] - X0) / R) - 1);
			int bx = Math.min(NX - 1, (int) Math.ceil((hi[0] - X0) / R) + 1);
			int ay = Math.max(0, (int) Math.floor((lo[1] - Y0) / R) - 1);
			int by = Math.min(NY - 1, (int) Math.ceil((hi[1] - Y0) / R) + 1);
			int az = Math.max(0, (int) Math.floor((lo[2] - Z0) / R) - 1);
			int bz = Math.min(NZ - 1, (int) Math.ceil((hi[2] - Z0) / R) + 1);
			for (int ix = ax; ix <= bx; ix++) {
				for (int iy = ay; iy <= by; iy++) {
					for (int iz = az; iz <= bz; iz++) {
						double[] p = centro(ix, iy, iz);
						// sem a folga (a revisão da F1: com os 0,1375 px de antes, uma fresta de até ~0,46 px ligava dois pedaços); só a peça fina
						// (menos de 1/4 de px numa medida) ganha meio voxel, para não sumir da conta
						if (e.contem(p[0], p[1], p[2], e.fina() ? R / 2 : 0)) {
							int i = (ix * NY + iy) * NZ + iz;
							dono[i] = dono[i] < 0 || e.grosso() ? k : dono[i];
							grosso[i] |= e.grosso();
						}
					}
				}
			}
		}
		int plano = a.eixoDoPlano();
		int lados = a.eixoDosLados;
		boolean[] encosto = new boolean[dono.length];
		int noEncosto = 0;
		int aquem = 0;
		int alem = 0;
		int fechado = 0;
		for (int ix = 0; ix < NX; ix++) {
			for (int iy = 0; iy < NY; iy++) {
				for (int iz = 0; iz < NZ; iz++) {
					int i = (ix * NY + iy) * NZ + iz;
					if (dono[i] < 0) {
						continue;
					}
					double[] p = centro(ix, iy, iz);
					boolean dentro = true;
					for (int q = 0; q < 3; q++) {
						dentro &= p[q] > a.lo[q] + R / 2 && p[q] < a.hi[q] - R / 2;
					}
					if (dentro) {
						return "dentro do apoio (" + a + ") em " + fmt(p);
					}
					// na faixa do apoio no eixo do peso (do plano ao peso), junto de um lado: a folga de 0,3 px
					boolean naAltura = p[plano] > a.lo[plano] && p[plano] < a.hi[plano];
					boolean noVaoDoLado = p[lados] > a.lo[lados] - R && p[lados] < a.lo[lados] || p[lados] > a.hi[lados] && p[lados] < a.hi[lados] + R;
					// a camada junto da face do peso é do encosto (a peça deitada nela toca a quina): fica fora da folga dos lados
					boolean naCamadaDoPeso = p[a.eixoDoPeso] > a.peso - R && p[a.eixoDoPeso] < a.peso + R;
					if (naAltura && noVaoDoLado && !naCamadaDoPeso) {
						return "encostado no lado do apoio (" + a + "), sem a folga de 0,3 px, em " + fmt(p);
					}
					// o encosto: a camada de peça grossa junto da face do peso, dentro da largura do apoio
					boolean naLargura = p[lados] > a.lo[lados] && p[lados] < a.hi[lados];
					if (grosso[i] && naLargura && p[a.eixoDoPeso] > a.peso && p[a.eixoDoPeso] < a.peso + R) {
						encosto[i] = true;
						noEncosto++;
					}
					// o abraço: dos dois lados do apoio, na altura dele (cruzando o plano), e por cima (atrás) dele
					if (grosso[i] && naAltura && p[lados] < a.lo[lados]) {
						aquem++;
					}
					if (grosso[i] && naAltura && p[lados] > a.hi[lados]) {
						alem++;
					}
					if (grosso[i] && naLargura && p[a.eixoDoPeso] > a.peso) {
						fechado++;
					}
				}
			}
		}
		medida.put("encosto", noEncosto);
		medida.put("aquém", aquem);
		medida.put("além", alem);
		medida.put("por cima", fechado);
		if (noEncosto < 16) {
			return "não encosta na face do peso (" + a + ") com 1 px² de peça grossa: " + noEncosto + " voxels";
		}
		if (aquem < 16 || alem < 16) {
			return "não abraça o apoio (" + a + "): " + aquem + " e " + alem + " voxels de cada lado";
		}
		// cada pedaço (os voxels que se tocam) chega ao encosto
		int[][] passos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		boolean[] visto = new boolean[dono.length];
		for (int i = 0; i < dono.length; i++) {
			if (dono[i] < 0 || visto[i]) {
				continue;
			}
			ArrayDeque<Integer> f = new ArrayDeque<>();
			f.add(i);
			visto[i] = true;
			boolean chega = false;
			while (!f.isEmpty()) {
				int c = f.poll();
				chega |= encosto[c];
				int iz = c % NZ;
				int iy = (c / NZ) % NY;
				int ix = c / (NZ * NY);
				for (int[] p : passos) {
					int jx = ix + p[0];
					int jy = iy + p[1];
					int jz = iz + p[2];
					if (jx < 0 || jy < 0 || jz < 0 || jx >= NX || jy >= NY || jz >= NZ) {
						continue;
					}
					int b = (jx * NY + jy) * NZ + jz;
					if (dono[b] >= 0 && !visto[b]) {
						visto[b] = true;
						f.add(b);
					}
				}
			}
			if (!chega) {
				return "um pedaço solto no ar (o elemento " + dono[i] + ", em " + fmt(centro(i / (NZ * NY), (i / NZ) % NY, i % NZ)) + ")";
			}
		}
		return "";
	}

	private static String fmt(double[] p) {
		return String.format(Locale.ROOT, "(%.2f, %.2f, %.2f)", p[0], p[1], p[2]);
	}

	@Test
	void cadaFormaDoPosteAbracaOApoioNoModelo() throws IOException {
		Map<String, String> soltos = new TreeMap<>();
		Map<String, Map<String, Integer>> medidas = new TreeMap<>();
		for (int forma : new int[] {BlocosDa4R.PIPA_INTEIRA, BlocosDa4R.PIPA_ARMACAO, BlocosDa4R.TENIS_PENDURADO, BlocosDa4R.SACOLA_PRESA}) {
			String nome = "pipa_presa_" + forma;
			Map<String, Integer> m = new TreeMap<>();
			String r = preso(elementos(nome), apoio(forma), m);
			medidas.put(nome, m);
			if (!r.isEmpty()) {
				soltos.put(nome, r);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os presos do poste no modelo (os voxels de 1/4 de px): %s; soltos %s%n", medidas, soltos);
		assertTrue(soltos.isEmpty(), "presos do poste sem o apoio de verdade: " + soltos);
	}

	// ============================================================================================ a amostra (as cidades do Frente4RTest)
	private static Rodovias mundo;
	private static List<Povoado> cidades;

	@AfterAll
	static synchronized void soltar() {
		mundo = null;
		cidades = null;
	}

	/** O mesmo mundo e as mesmas cidades do Frente4RTest (a cópia da conta dele: o campo de lá é privado). */
	static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = HashDeAntes.comTudo();
			cidades = new ArrayList<>(HashDeAntes.cidades(mundo));
			Povoados p = mundo.povoados();
			for (int cx = 0; cx < 48 && cidades.size() < 125; cx++) {
				for (int cz = 0; cz < 48 && cidades.size() < 125; cz++) {
					Povoado v = p.noDaCelula(cx, cz);
					if (v != null && v.tipo() == Povoados.Tipo.VILA && !cidades.contains(v)) {
						cidades.add(v);
					}
				}
			}
			for (int cx = 0; cx < 16 && cidades.size() < 145; cx++) {
				for (int cz = 0; cz < 16 && cidades.size() < 145; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null && !cidades.contains(m)) {
						cidades.add(m);
					}
				}
			}
		}
		return mundo;
	}

	/** O poste inteiro de fora 'fora' tem, no passo (dx, dz) da base, o braço reto (o cano deitado, a barra que o modelo supõe)? */
	static boolean bracoReto(int fora, int dx, int dz) {
		int topo = -1;
		for (PostesDeLuz.Peca p : PostesDeLuz.pecas(PostesDeLuz.Estado.INTEIRO, PostesDeLuz.ALTURA, fora, 0)) {
			topo = Math.max(topo, p.parte() == PostesDeLuz.Parte.POSTE ? p.dy() : topo);
		}
		for (PostesDeLuz.Peca p : PostesDeLuz.pecas(PostesDeLuz.Estado.INTEIRO, PostesDeLuz.ALTURA, fora, 0)) {
			if (p.dx() == dx && p.dz() == dz && p.dy() == topo) {
				return p.parte() == PostesDeLuz.Parte.BRACO && p.forma() == JuntasDoPoste.Forma.RETO;
			}
		}
		return false;
	}

	@Test
	void cadaPresoDaAmostraTemOApoioQueOModeloSupoe() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		int postes = 0;
		for (Povoado c : cidades) {
			for (Rua4R.Peca p : Rua4R.daCidade(r, c).pecas()) {
				if (p.coisa() != Rua4R.PIPA) {
					continue;
				}
				postes++;
				int dx = p.x() - p.ax();
				int dz = p.z() - p.az();
				boolean debaixo = p.estado() == BlocosDa4R.TENIS_PENDURADO || p.estado() == BlocosDa4R.SACOLA_PRESA;
				assertEquals(debaixo ? 1 : 0, p.alto(), "a regra do lugar fora da forma: " + p);
				if (debaixo) {
					// o braço sai para o rumo da peça menos um quarto (a peça fica de través dele: o braço ao longo do x do modelo)
					int braco = (p.rumo() + 3) & 3;
					int[] d = Sinalizacao.passo(braco);
					assertTrue(d[0] == dx && d[1] == dz, "o tênis ou a sacola fora do 1º bloco do braço: " + p);
					assertTrue(bracoReto((braco + 2) & 3, dx, dz), "o 1º bloco do braço não é o cano deitado reto: " + p);
				} else {
					// a pipa ao lado do cano, de costas para ele: o sul do modelo (o z 22 a 26) é o cano
					int[] d = Sinalizacao.passo(p.rumo());
					assertTrue(d[0] == dx && d[1] == dz, "a pipa fora do lado de fora do cano, de costas para ele: " + p);
				}
				conta.merge(new String[] {"a pipa", "a armação", "o tênis", "a sacola"}[p.estado()], 1, Integer::sum);
			}
		}
		// a pipa na árvore da praça: de costas para o tronco (o z 16 do modelo é a face dele; o que passa fica dentro)
		int naArvore = 0;
		for (Povoado c : cidades) {
			for (Predio p : Frente4RTest.planta(r, c).predios()) {
				if (p.tipo() != Predio.Tipo.PRACA) {
					continue;
				}
				Volume v = Arquiteto.projetar(p, List.of());
				for (int[] cel : Obras4R.celulas(v, Peca.PIPA_NA_ARVORE)) {
					int[] d = Sinalizacao.passo(v.rumo(cel[0], cel[1], cel[2]));
					assertEquals(Peca.TRONCO, v.em(cel[0] - d[0], cel[1], cel[2] - d[1]), "a pipa da árvore sem o tronco atrás: "
							+ java.util.Arrays.toString(cel));
					naArvore++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os presos da amostra com o apoio do modelo: %d no poste %s; %d na árvore%n", postes, conta, naArvore);
		assertTrue(conta.getOrDefault("o tênis", 0) >= 5 && conta.getOrDefault("a sacola", 0) >= 1 && conta.getOrDefault("a pipa", 0) >= 5
				&& conta.getOrDefault("a armação", 0) >= 1, "poucos presos na amostra: " + conta);
		assertTrue(naArvore >= 1, "nenhuma pipa na árvore da amostra");
	}
}
