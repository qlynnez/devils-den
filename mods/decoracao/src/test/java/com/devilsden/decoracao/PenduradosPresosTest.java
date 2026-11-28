package com.devilsden.decoracao;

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

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.cidade.Volume;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * NADA FLUTUANDO (as respostas do dono de 01/11/2026: "queremos evitar blocos flutuantes ao máximo"; o conserto de 05/11/2026): o pendurado
 * (a base 1 da 2S e da 2A: o painel de palhetas, o monitor de voo, a placa de pictograma, a cortina de trilho, o foco cirúrgico) só existe
 * preso de verdade, sem ar entre ele e o que o segura:
 * <ul>
 * <li>NO MODELO (o JSON que o jogo lê, cada variante): a peça encosta no teto (o y 16 do bloco dela; a cortina, o 32), na parede (o z 16:
 * o encostado da base 2) ou no chão, por peças de 1 px ou mais (o fio de 0,3 px some de longe e a peça parece solta no ar); nenhum pedaço
 * solto; e o corpo (o maior elemento) fica preso por elas. A conta é por voxel de 1/4 de px, com o giro de cada elemento;</li>
 * <li>NA AMOSTRA (os hospitais e as farmácias da 2S; os terminais, as delegacias, os quartéis e os presídios da 2A): cada pendurado com o
 * teto firme logo acima (sem bloco de ar no meio: a cortina, o teto dois acima e o modelo até lá) ou com a parede de verdade atrás, e o
 * modelo da variante dele preso a esse lado.</li>
 * </ul>
 */
class PenduradosPresosTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_decoracao/models/block");
	/** O voxel da conta (px). */
	private static final double R = 0.25;
	/** Os pendurados (os do teto; o painel e a placa também na parede, pela variante). */
	static final List<Mobilia> PENDURADOS = List.of(Mobilia.PAINEL_DE_PALHETAS, Mobilia.MONITOR_DE_VOO, Mobilia.PLACA_DE_PICTOGRAMA,
			Mobilia.CORTINA_DE_TRILHO, Mobilia.FOCO_CIRURGICO);

	/** O que segura a peça: o teto (y 16), o teto da cortina (y 32, e o chão em y -16), a parede atrás (z 16). */
	enum Apoio {
		TETO, TRILHO, PAREDE
	}

	static Apoio apoio(Mobilia m, int variante) {
		return m.naParedeNaVariante(variante) ? Apoio.PAREDE : m.doTrilho() ? Apoio.TRILHO : Apoio.TETO;
	}

	static String modelo(Mobilia m, int variante) {
		return m.id() + (variante == 0 ? "" : "_v" + variante);
	}

	/** Os de parede com a LISTA do blockstate (a F1 da rota nova, 27/11/2026): o relógio de parede, encostado na parede de trás (z 16). */
	static final List<Mobilia> DA_PAREDE_COM_LISTA = List.of(Mobilia.RELOGIO_DE_PAREDE);
	private static final Path BLOCKSTATES = Path.of("src/main/resources/assets/devilsden_decoracao/blockstates");

	/**
	 * TODOS os modelos que o jogo pode desenhar no pendurado da variante, o inteiro e o gasto (a F1 da rota nova, 27/11/2026): o cliente sorteia a
	 * lista do blockstate pela posição, e o desenho pelo nome da variante (o {@code modelo}) não via o relógio torto nem o sem vidro. Lê as
	 * chaves do norte (as outras facings são o mesmo modelo girado: o {@code caixas_reais.py} confere) dos estados inteiro e gasto.
	 */
	static List<String> modelosDaLista(Mobilia m, int variante) throws IOException {
		JsonObject vs = JsonParser.parseString(Files.readString(BLOCKSTATES.resolve(m.id() + ".json"), StandardCharsets.UTF_8)).getAsJsonObject()
				.getAsJsonObject("variants");
		java.util.Set<String> nomes = new java.util.TreeSet<>();
		for (Map.Entry<String, JsonElement> e : vs.entrySet()) {
			List<String> props = List.of(e.getKey().split(","));
			boolean daVariante = props.stream().noneMatch(p -> p.startsWith("variante=")) || props.contains("variante=" + variante);
			if (!props.contains("facing=north") || !daVariante || !(props.contains("estado=inteiro") || props.contains("estado=gasto"))) {
				continue;
			}
			for (JsonElement v : e.getValue().isJsonArray() ? e.getValue().getAsJsonArray() : List.of(e.getValue())) {
				String modelo = v.getAsJsonObject().get("model").getAsString();
				nomes.add(modelo.substring(modelo.indexOf("block/") + 6));
			}
		}
		return List.copyOf(nomes);
	}

	/** Um elemento do modelo: o de e o até (px) e o giro (o eixo 0, 1, 2; o ângulo em graus; a origem). */
	record Elemento(double[] de, double[] ate, int eixo, double angulo, double[] origem) {
		boolean grosso() {
			int grossos = 0;
			for (int i = 0; i < 3; i++) {
				grossos += this.ate[i] - this.de[i] >= 1 - 1e-6 ? 1 : 0;
			}
			return grossos >= 2;
		}

		double volume() {
			return (this.ate[0] - this.de[0]) * (this.ate[1] - this.de[1]) * (this.ate[2] - this.de[2]);
		}

		/** O ponto (px) está dentro (com a folga f), desfeito o giro? */
		boolean contem(double x, double y, double z, double f) {
			double[] p = {x, y, z};
			if (this.angulo != 0) {
				double a = Math.toRadians(-this.angulo);
				int i = (this.eixo + 1) % 3;
				int j = (this.eixo + 2) % 3;
				double di = p[i] - this.origem[i];
				double dj = p[j] - this.origem[j];
				// a mão direita em volta do eixo (o FaceBakery): de i para j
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

	/** Os elementos do modelo (o pai do mesmo mod, se o modelo não tem os dele: o gasto aponta o inteiro). */
	static List<Elemento> elementos(String nome) throws IOException {
		JsonObject j = JsonParser.parseString(Files.readString(MODELOS.resolve(nome + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
		if (!j.has("elements") && j.has("parent") && j.get("parent").getAsString().startsWith("devilsden_decoracao:block/")) {
			return elementos(j.get("parent").getAsString().substring("devilsden_decoracao:block/".length()));
		}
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

	/**
	 * O PRESO do modelo: vazio se a peça está presa de verdade ao apoio; senão, o motivo. A conta: os voxels de 1/4 de px de cada elemento;
	 * os do apoio (a camada de cima no teto, a de trás na parede; na cortina, também a de baixo, o chão); o preso é o que se alcança do apoio
	 * só pelos voxels dos elementos grossos (1 px ou mais em duas medidas); cada pedaço (os voxels que se tocam) tem de ter um voxel preso, e o
	 * maior elemento também.
	 */
	static String preso(List<Elemento> els, Apoio apoio) {
		double x0 = -4;
		double y0 = -20;
		double z0 = -4;
		int nx = (int) (24 / R);
		int ny = (int) (56 / R);
		int nz = (int) (24 / R);
		int[] dono = new int[nx * ny * nz];
		boolean[] grosso = new boolean[nx * ny * nz];
		java.util.Arrays.fill(dono, -1);
		for (int k = 0; k < els.size(); k++) {
			Elemento e = els.get(k);
			// a caixa do elemento girado (os 8 cantos), para varrer só os voxels perto dele
			double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int c = 0; c < 8; c++) {
				double[] p = {(c & 1) == 0 ? e.de()[0] : e.ate()[0], (c & 2) == 0 ? e.de()[1] : e.ate()[1], (c & 4) == 0 ? e.de()[2] : e.ate()[2]};
				if (e.angulo() != 0) {
					double a = Math.toRadians(e.angulo());
					int i = (e.eixo() + 1) % 3;
					int j = (e.eixo() + 2) % 3;
					double di = p[i] - e.origem()[i];
					double dj = p[j] - e.origem()[j];
					p[i] = e.origem()[i] + di * Math.cos(a) - dj * Math.sin(a);
					p[j] = e.origem()[j] + di * Math.sin(a) + dj * Math.cos(a);
				}
				for (int q = 0; q < 3; q++) {
					lo[q] = Math.min(lo[q], p[q]);
					hi[q] = Math.max(hi[q], p[q]);
				}
			}
			int ax = Math.max(0, (int) Math.floor((lo[0] - x0) / R) - 1);
			int bx = Math.min(nx - 1, (int) Math.ceil((hi[0] - x0) / R) + 1);
			int ay = Math.max(0, (int) Math.floor((lo[1] - y0) / R) - 1);
			int by = Math.min(ny - 1, (int) Math.ceil((hi[1] - y0) / R) + 1);
			int az = Math.max(0, (int) Math.floor((lo[2] - z0) / R) - 1);
			int bz = Math.min(nz - 1, (int) Math.ceil((hi[2] - z0) / R) + 1);
			for (int ix = ax; ix <= bx; ix++) {
				double x = x0 + (ix + 0.5) * R;
				for (int iy = ay; iy <= by; iy++) {
					double y = y0 + (iy + 0.5) * R;
					for (int iz = az; iz <= bz; iz++) {
						double z = z0 + (iz + 0.5) * R;
						if (e.contem(x, y, z, R * 0.55)) {
							int i = (ix * ny + iy) * nz + iz;
							if (dono[i] < 0 || e.grosso()) {
								dono[i] = k;
							}
							grosso[i] |= e.grosso();
						}
					}
				}
			}
		}
		// o apoio: a camada do teto, a da parede, o chão da cortina
		boolean[] preso = new boolean[dono.length];
		ArrayDeque<Integer> fila = new ArrayDeque<>();
		int naFace = 0;
		for (int ix = 0; ix < nx; ix++) {
			for (int iy = 0; iy < ny; iy++) {
				for (int iz = 0; iz < nz; iz++) {
					int i = (ix * ny + iy) * nz + iz;
					if (!grosso[i]) {
						continue;
					}
					double y = y0 + (iy + 0.5) * R;
					double z = z0 + (iz + 0.5) * R;
					boolean encosta = switch (apoio) {
						case TETO -> y > 16 - R && y < 16;
						case TRILHO -> y > 32 - R && y < 32 || y > -16 && y < -16 + R;
						case PAREDE -> z > 16 - R && z < 16;
					};
					if (encosta) {
						preso[i] = true;
						fila.add(i);
						naFace++;
					}
				}
			}
		}
		if (naFace < 16) {
			return "não encosta no apoio (" + apoio + ") com 1 px² de peça grossa: " + naFace + " voxels";
		}
		vizinhos(fila, preso, grosso, nx, ny, nz);
		// cada pedaço (os voxels que se tocam, de qualquer elemento) tem um voxel preso; o maior elemento também
		int maior = 0;
		for (int k = 1; k < els.size(); k++) {
			maior = els.get(k).volume() > els.get(maior).volume() ? k : maior;
		}
		boolean maiorPreso = false;
		for (int i = 0; i < dono.length; i++) {
			maiorPreso |= preso[i] && grosso[i] && dono[i] == maior;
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
			boolean algum = false;
			while (!f.isEmpty()) {
				int a = f.poll();
				algum |= preso[a];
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
			if (!algum) {
				return "um pedaço solto no ar (o elemento " + dono[i] + ")";
			}
		}
		return maiorPreso ? "" : "o corpo (o elemento " + maior + ") não está preso ao apoio por peças grossas";
	}

	/** Espalha a marca pela fila, pelos 6 vizinhos de cada voxel que 'pode'. */
	private static void vizinhos(ArrayDeque<Integer> fila, boolean[] marca, boolean[] pode, int nx, int ny, int nz) {
		int[][] passos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int i = fila.poll();
			int iz = i % nz;
			int iy = (i / nz) % ny;
			int ix = i / (nz * ny);
			for (int[] p : passos) {
				int jx = ix + p[0];
				int jy = iy + p[1];
				int jz = iz + p[2];
				if (jx < 0 || jy < 0 || jz < 0 || jx >= nx || jy >= ny || jz >= nz) {
					continue;
				}
				int j = (jx * ny + jy) * nz + jz;
				if (pode[j] && !marca[j]) {
					marca[j] = true;
					fila.add(j);
				}
			}
		}
	}

	@Test
	void todoPenduradoEstaPresoNoModelo() throws IOException {
		Map<String, String> soltos = new TreeMap<>();
		int modelos = 0;
		for (Mobilia m : PENDURADOS) {
			for (int v = 0; v < m.variantes(); v++) {
				// todos os modelos da lista do blockstate (o inteiro e o gasto de cada um: o gasto é o mesmo desenho, o pai, ou o dele)
				for (String nome : modelosDaLista(m, v)) {
					String r = preso(elementos(nome), apoio(m, v));
					modelos++;
					if (!r.isEmpty()) {
						soltos.put(nome, r);
					}
				}
			}
		}
		// os de parede com a lista (o relógio de parede: o reto, o torto e o sem vidro, em cada hora e vidro), na parede de trás
		int daParede = 0;
		for (Mobilia m : DA_PAREDE_COM_LISTA) {
			for (String nome : modelosDaLista(m, 0)) {
				String r = preso(elementos(nome), Apoio.PAREDE);
				daParede++;
				if (!r.isEmpty()) {
					soltos.put(nome, r);
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os de parede com a lista presos no modelo: %d modelos%n", daParede);
		// as 4 horas x (o inteiro: o reto, o rachado, o torto, o estilhaçado; o gasto: o reto, o rachado, o estilhaçado, o sem vidro)
		assertTrue(daParede >= 32, "poucos modelos do relógio de parede na lista: " + daParede);
		System.out.printf(Locale.ROOT, "[medida] os pendurados presos no modelo: %d modelos (as variantes de %d peças), soltos %s%n", modelos,
				PENDURADOS.size(), soltos);
		assertTrue(soltos.isEmpty(), "pendurados sem estar presos ao apoio: " + soltos);
	}

	/** O pendurado da amostra preso: o bloco do apoio firme (o teto logo acima, sem ar no meio; a parede atrás) e o modelo dele preso. */
	@Test
	void nenhumPenduradoDaAmostraTemArEntreEleEOQueOSegura() throws IOException {
		Map<String, Integer> conta = new TreeMap<>();
		Map<String, String> modelosPresos = new TreeMap<>();
		// as amostras da regra do mundo da 2S e da 2A (as mesmas sementes)
		for (Frente2STest.Mobiliado h : Frente2STest.amostra(Tipo.HOSPITAL, 120, 0x25_0005L)) {
			conferir(h.p(), h.v(), h.m().moveis(), conta, modelosPresos);
		}
		for (Frente2STest.Mobiliado h : Frente2STest.amostra(Tipo.FARMACIA, 200, 0x25_0006L)) {
			conferir(h.p(), h.v(), h.m().moveis(), conta, modelosPresos);
		}
		Object[][] da2A = {{Tipo.TERMINAL, 40, 21L}, {Tipo.DELEGACIA, 40, 22L}, {Tipo.BOMBEIROS, 40, 23L}, {Tipo.PRESIDIO, 24, 24L}};
		for (Object[] t : da2A) {
			for (Frente2ATest.Visto x : Frente2ATest.vistos((Tipo) t[0], (Integer) t[1], (Long) t[2])) {
				conferir(x.p(), x.v(), x.mob().moveis(), conta, modelosPresos);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os pendurados da amostra, todos presos (o apoio firme e o modelo encostado nele): %s%n", conta);
		for (Mobilia m : PENDURADOS) {
			assertTrue(conta.keySet().stream().anyMatch(k -> k.startsWith(m.id() + " ")), "nenhum " + m + " na amostra");
		}
		assertTrue(conta.containsKey("painel_de_palhetas teto") && conta.containsKey("painel_de_palhetas parede"),
				"a amostra sem o painel suspenso ou sem o da parede: " + conta);
	}

	/** Os pendurados de um prédio da amostra: o apoio firme no Volume (o teto logo acima; a cortina, dois acima e o piso; a parede atrás) e o
	 * modelo da variante preso a esse apoio. */
	private static void conferir(Predio p, Volume v, List<Interiores.Movel> moveis, Map<String, Integer> conta, Map<String, String> modelosPresos) {
		for (Interiores.Movel m : moveis) {
			if (!PENDURADOS.contains(m.mobilia()) || m.estado() == Mobilia.Estado.TOMBADO) {
				continue;
			}
			int lx = m.x() - p.x0();
			int ly = m.y() - p.piso();
			int lz = m.z() - p.z0();
			Apoio apoio = apoio(m.mobilia(), m.variante());
			switch (apoio) {
				case PAREDE -> {
					Peca atras = v.em(lx - Comodos.DX[m.rumo()], ly, lz - Comodos.DZ[m.rumo()]);
					assertTrue(!v.em(lx, ly, lz).solida() && Comodos.encostavel(atras), "o pendurado de parede sem a parede atrás: " + m + " (" + atras + ")");
				}
				case TETO -> {
					assertEquals(Peca.AR, v.em(lx, ly, lz), "o pendurado dentro de algo: " + m);
					Peca teto = v.em(lx, ly + 1, lz);
					assertTrue(InterioresDoAeroporto.tetoFirme(m.mobilia(), teto), "o pendurado sem o teto firme logo acima: " + m + " (" + teto + ")");
				}
				case TRILHO -> assertTrue(v.em(lx, ly + 1, lz) == Peca.AR && InterioresDaSaude.TETO_FIRME.contains(v.em(lx, ly + 2, lz))
						&& v.em(lx, ly - 2, lz).solida(), "a cortina sem o teto dois acima ou sem o piso: " + m);
			}
			String nome = modelo(m.mobilia(), m.variante());
			String r = modelosPresos.computeIfAbsent(nome + "/" + apoio, k -> {
				try {
					return preso(elementos(nome), apoio);
				} catch (IOException e) {
					throw new java.io.UncheckedIOException(e);
				}
			});
			assertTrue(r.isEmpty(), "o pendurado da amostra com o modelo solto: " + m + ": " + r);
			conta.merge(m.mobilia().id() + " " + apoio.name().toLowerCase(Locale.ROOT), 1, Integer::sum);
		}
	}
}
