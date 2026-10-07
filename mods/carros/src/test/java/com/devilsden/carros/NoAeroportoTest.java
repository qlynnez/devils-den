package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.NoAeroporto.Cena;
import com.devilsden.carros.NoAeroporto.NoPatio;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * OS VEÍCULOS DO PÁTIO DO AEROPORTO (o ajuste do M4A1, 07/10/2026; NoAeroporto) e AS MEDIDAS DE VERDADE dos veículos de serviço:
 * nos mundos de teste do ComposicoesTest (os povoados, a malha e o Rodovias de verdade, num chão de mentira), confere o contrato e
 * imprime as medidas ([medida], em docs/arquitetura/12-os-aeroportos.md e 09-os-carros.md):
 * - os modelos têm o tamanho de verdade (1 bloco = 1 m: o caminhão da escada de 7,5 x 2,5 m, a carreta de 3,4 x 1,6 m, o trator de
 *   2,75 x 1,4 m, a paleteira com os garfos de 1,16 m e o timão de 1,19 m), e a conta da escada (a altura e a frente da plataforma,
 *   NoAeroporto) é a do modelo, pela conta do jogo (S·R·S, como o TrensTest);
 * - nenhum veículo encosta noutro, todas as colunas debaixo de cada um ficam no pátio e no chão livre (fora dos lotes, das ruas,
 *   das crateras, dos buracos, das dunas e da mobília), e nenhum pedaço fica dentro de um prédio;
 * - a escada na porta fica com a plataforma na porta da frente (a MEIA_FUSELAGEM do eixo) e, erguida, na ALTURA_DA_PLATAFORMA;
 * - a fila engata (o olhal de cada carreta a VAO_DA_FILA do engate da da frente);
 * - a ordem dos chunks não muda nada (outro mundo, as consultas por chunk embaralhadas).
 */
class NoAeroportoTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final long[] SAIS = {11, 22};
	private static final int MAXIMO = 24;
	private static final List<PlantaDoAeroporto> PLANTAS = new ArrayList<>();
	private static final List<List<NoPatio>> VEICULOS = new ArrayList<>();
	private static double segundos;

	@BeforeAll
	static void medir() {
		long inicio = System.nanoTime();
		for (long sal : SAIS) {
			Rodovias r = ComposicoesTest.mundo(sal);
			int limite = sal == SAIS[0] ? MAXIMO / 2 : MAXIMO;
			for (int cx = 0; cx < 16; cx++) {
				for (int cz = 0; cz < 16 && PLANTAS.size() < limite; cz++) {
					Povoado m = r.povoados().metropoleDaCelula(cx, cz);
					PlantaDoAeroporto p = m == null ? null : r.aeroportos().planta(m);
					if (p != null) {
						PLANTAS.add(p);
						VEICULOS.add(NoAeroporto.calcular(p));
					}
				}
			}
		}
		segundos = (System.nanoTime() - inicio) / 1e9;
		assertTrue(PLANTAS.size() >= 10, "os aeroportos dos mundos de teste: " + PLANTAS.size());
	}

	// ======================================================================================== as medidas de verdade

	/** Os elementos da geometria normal (fora dos grupos girados, dos acessórios e das formas amassadas): {de, até} em px. */
	private static Map<String, float[][]> normais(TipoDeCarro t) throws IOException {
		JsonObject json = JsonParser.parseString(Files.readString(MODELOS.resolve(t.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
		Map<String, JsonObject> porUuid = new HashMap<>();
		for (JsonElement e : json.getAsJsonArray("elements")) {
			porUuid.put(e.getAsJsonObject().get("uuid").getAsString(), e.getAsJsonObject());
		}
		Map<String, float[][]> saida = new TreeMap<>();
		percorrer(json.getAsJsonArray("outliner").get(0).getAsJsonObject(), false, porUuid, saida);
		return saida;
	}

	private static void percorrer(JsonObject g, boolean fora, Map<String, JsonObject> porUuid, Map<String, float[][]> saida) {
		String nome = g.get("name").getAsString();
		boolean girado = g.has("rotation") && (numeros(g, "rotation")[0] != 0 || numeros(g, "rotation")[1] != 0 || numeros(g, "rotation")[2] != 0);
		boolean f = fora || girado || nome.startsWith("extra_") || nome.matches(".*__(frente|traseira|teto|lado_e|lado_d)_[1-9]$") || nome.equals("aros");
		for (JsonElement c : g.getAsJsonArray("children")) {
			if (c.isJsonPrimitive()) {
				if (!f) {
					JsonObject el = porUuid.get(c.getAsString());
					saida.put(el.get("name").getAsString(), new float[][] {numeros(el, "from"), numeros(el, "to")});
				}
			} else {
				percorrer(c.getAsJsonObject(), f, porUuid, saida);
			}
		}
	}

	private static float[] numeros(JsonObject o, String chave) {
		float[] n = new float[3];
		for (int i = 0; i < 3; i++) {
			n[i] = o.getAsJsonArray(chave).get(i).getAsFloat();
		}
		return n;
	}

	/** A caixa {x0, y0, z0, x1, y1, z1} (px) da geometria normal. */
	private static float[] caixa(Map<String, float[][]> els) {
		float[] k = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
		for (float[][] e : els.values()) {
			for (int i = 0; i < 3; i++) {
				k[i] = Math.min(k[i], Math.min(e[0][i], e[1][i]));
				k[i + 3] = Math.max(k[i + 3], Math.max(e[0][i], e[1][i]));
			}
		}
		return k;
	}

	@Test
	void osModelosTemOTamanhoDeVerdade() throws IOException {
		// 1 bloco = 1 m = 16 px (o dono: a escada de 1 m "ridiculamente pequena" ao lado da pista de 45 m)
		float[] escada = caixa(normais(TipoDeCarro.ESCADA_DE_EMBARQUE));
		assertEquals(7.5, (escada[5] - escada[2]) / 16, 0.3, "o caminhão da escada: o comprimento (m)");
		assertEquals(2.5, (escada[3] - escada[0]) / 16, 0.1, "o caminhão da escada: a largura (m)");
		assertTrue(escada[4] / 16 <= 2.0, "a cabine baixa, para a escada passar por cima: " + escada[4] / 16 + " m");
		float[] trator = caixa(normais(TipoDeCarro.TRATOR_DE_BAGAGEM));
		assertEquals(2.75, (trator[5] - trator[2]) / 16, 0.15, "o trator: o comprimento (m)");
		assertEquals(1.4, (trator[3] - trator[0]) / 16, 0.1, "o trator: a largura (m)");
		Map<String, float[][]> els = normais(TipoDeCarro.CARRETA_DE_BAGAGEM);
		float[] carreta = caixa(els);
		assertEquals(3.4, (carreta[5] - carreta[2]) / 16, 0.2, "a carreta com a barra: o comprimento (m)");
		assertEquals(1.6, (carreta[3] - carreta[0]) / 16, 0.1, "a carreta: a largura (m)");
		assertEquals(0.6, els.get("estrado")[1][1] / 16, 0.05, "a carreta: o estrado baixo (m)");
		els = normais(TipoDeCarro.PALETEIRA);
		float[] paleteira = caixa(els);
		float[][] garfo = els.get("garfo_d");
		float[][] chassi = els.get("chassi");
		assertEquals(1.15, (chassi[0][2] - garfo[0][2]) / 16, 0.05, "a paleteira: os garfos até o encosto (m)");
		assertEquals(0.16, (garfo[1][0] - garfo[0][0]) / 16, 0.01, "a paleteira: a largura de um garfo (m)");
		assertEquals(0.55, (paleteira[3] - paleteira[0]) / 16, 0.03, "a paleteira: a largura (m)");
		assertEquals(1.2, paleteira[4] / 16, 0.05, "a paleteira: o timão (m)");
		assertTrue(garfo[1][1] / 16 <= 0.11, "a paleteira: os garfos abaixados (m)");
		System.out.printf(Locale.ROOT, "[medida] os modelos (m): escada %.2f x %.2f, cabine %.2f; trator %.2f x %.2f; carreta %.2f x %.2f, estrado %.2f; "
				+ "paleteira %.2f x %.2f, garfos %.2f, timão %.2f%n", (escada[5] - escada[2]) / 16, (escada[3] - escada[0]) / 16, escada[4] / 16,
				(trator[5] - trator[2]) / 16, (trator[3] - trator[0]) / 16, (carreta[5] - carreta[2]) / 16, (carreta[3] - carreta[0]) / 16, 9.5 / 16,
				(paleteira[5] - paleteira[2]) / 16, (paleteira[3] - paleteira[0]) / 16, (chassi[0][2] - garfo[0][2]) / 16, paleteira[4] / 16);
	}

	/** O ponto p (px, no espaço do gerador) com a parte de pivô 'pivo' girada xRot (o modelo do jogo: X e Y trocados; S·R·S). */
	private static float[] noJogo(float[] p, float[] pivo, float xRot) {
		Vector3f v = new Vector3f(-(p[0] - pivo[0]), -(p[1] - pivo[1]), p[2] - pivo[2]);
		new Quaternionf().rotationZYX(0, 0, xRot).transform(v);
		return new float[] {pivo[0] - v.x, pivo[1] - v.y, pivo[2] + v.z};
	}

	@Test
	void aContaDaEscadaEADoModelo() throws IOException {
		// a altura e a frente da plataforma pela conta do jogo (o CarroRenderer: a lança sobe com o xRot do modelo menos a lança, a
		// garra gira o contrário), com as partes do arquivo, contra a conta do NoAeroporto
		JsonObject json = JsonParser.parseString(Files.readString(MODELOS.resolve("escada_de_embarque.bbmodel"), StandardCharsets.UTF_8))
				.getAsJsonObject();
		Map<String, float[]> origens = new HashMap<>();
		Map<String, float[]> rotacoes = new HashMap<>();
		List<JsonObject> pilha = new ArrayList<>();
		pilha.add(json.getAsJsonArray("outliner").get(0).getAsJsonObject());
		while (!pilha.isEmpty()) {
			JsonObject g = pilha.remove(pilha.size() - 1);
			origens.put(g.get("name").getAsString(), numeros(g, "origin"));
			rotacoes.put(g.get("name").getAsString(), g.has("rotation") ? numeros(g, "rotation") : new float[3]);
			for (JsonElement c : g.getAsJsonArray("children")) {
				if (c.isJsonObject()) {
					pilha.add(c.getAsJsonObject());
				}
			}
		}
		float[] pivoLanca = origens.get("lanca");
		float[] pivoPlataforma = origens.get("spreader");
		assertNotNull(pivoLanca, "a escada (lanca)");
		assertNotNull(pivoPlataforma, "a plataforma (spreader)");
		assertEquals(NoAeroporto.PIVO_Y * 16, pivoLanca[1], 1e-3, "o pivô da escada (y)");
		assertEquals(NoAeroporto.PIVO_Z * 16, pivoLanca[2], 1e-3, "o pivô da escada (z)");
		assertEquals(NoAeroporto.REPOUSO, rotacoes.get("lanca")[0], 1e-3, "a escada abaixada no arquivo");
		float[][] piso = null;
		float[][] batente = null;
		for (JsonElement e : json.getAsJsonArray("elements")) {
			JsonObject el = e.getAsJsonObject();
			if (el.get("name").getAsString().equals("plataforma_piso")) {
				piso = new float[][] {numeros(el, "from"), numeros(el, "to")};
			}
			if (el.get("name").getAsString().equals("plataforma_batente")) {
				batente = new float[][] {numeros(el, "from"), numeros(el, "to")};
			}
		}
		assertNotNull(piso, "o piso da plataforma");
		assertNotNull(batente, "o batente da plataforma");
		for (float lanca : new float[] {0, (float) NoAeroporto.lancaPara(NoAeroporto.ALTURA_DA_PLATAFORMA), (float) NoAeroporto.LANCA_DO_LUGAR}) {
			float sobe = (float) Math.toRadians(lanca);
			float xLanca = (float) Math.toRadians(-rotacoes.get("lanca")[0]) - sobe;
			float xPlataforma = (float) Math.toRadians(-rotacoes.get("spreader")[0]) + sobe;
			float[] topo = {0, piso[1][1], (piso[0][2] + piso[1][2]) / 2};
			float[] t = noJogo(noJogo(topo, pivoPlataforma, xPlataforma), pivoLanca, xLanca);
			assertEquals(NoAeroporto.alturaDaPlataforma(lanca), t[1] / 16, 0.01, "o topo do piso da plataforma com a lança a " + lanca);
			// o piso fica de nível: as duas pontas na mesma altura
			float[] a = noJogo(noJogo(new float[] {0, piso[1][1], piso[0][2]}, pivoPlataforma, xPlataforma), pivoLanca, xLanca);
			float[] b = noJogo(noJogo(new float[] {0, piso[1][1], piso[1][2]}, pivoPlataforma, xPlataforma), pivoLanca, xLanca);
			assertEquals(a[1], b[1], 1e-3, "o piso de nível com a lança a " + lanca);
			float[] frente = noJogo(noJogo(new float[] {0, batente[0][1], batente[0][2]}, pivoPlataforma, xPlataforma), pivoLanca, xLanca);
			assertEquals(NoAeroporto.frenteDaPlataforma(lanca), -frente[2] / 16, 0.01, "a frente da plataforma com a lança a " + lanca);
		}
		assertEquals(NoAeroporto.ALTURA_DA_PLATAFORMA, NoAeroporto.alturaDaPlataforma(NoAeroporto.lancaPara(NoAeroporto.ALTURA_DA_PLATAFORMA)), 1e-9,
				"a lança da altura");
		System.out.printf(Locale.ROOT, "[medida] a escada: a plataforma a %.2f m (abaixada), %.2f m com a lança a %.2f graus (a porta), %.2f m no máximo do "
				+ "lugar; a frente dela a %.2f m do meio do caminhão (erguida)%n", NoAeroporto.alturaDaPlataforma(0), NoAeroporto.ALTURA_DA_PLATAFORMA,
				NoAeroporto.lancaPara(NoAeroporto.ALTURA_DA_PLATAFORMA), NoAeroporto.alturaDaPlataforma(NoAeroporto.LANCA_DO_LUGAR),
				NoAeroporto.frenteDaPlataforma(NoAeroporto.lancaPara(NoAeroporto.ALTURA_DA_PLATAFORMA)));
	}

	// ============================================================================================== o lugar
	@Test
	void nadaSeEncostaETudoFicaNoPatioLivre() {
		int veiculos = 0;
		int pares = 0;
		for (int i = 0; i < PLANTAS.size(); i++) {
			PlantaDoAeroporto p = PLANTAS.get(i);
			List<NoPatio> vs = VEICULOS.get(i);
			List<Caixa> caixas = new ArrayList<>();
			for (NoPatio v : vs) {
				Caixa k = NoAeroporto.caixa(v.carro(), v.mecanismo());
				for (Caixa o : caixas) {
					assertFalse(k.cruza(o, NoAeroporto.FOLGA - 1e-6), p + ": " + v.carro().tipo() + " encosta noutro veículo");
					pares++;
				}
				caixas.add(k);
				assertTrue(NoAeroporto.colunasLivres(p, k), p + ": " + v.carro().tipo() + " fora do pátio livre");
				for (Pegada.Celula cel : Pegada.celulas(v.carro())) {
					assertTrue(cel.y() >= p.altura() + 1, p + ": um pedaço abaixo do pavimento");
					assertTrue(p.patio(cel.x(), cel.z()) && !p.objetoNa(cel.x(), cel.z()), p + ": um pedaço fora do pátio ou na mobília");
					for (Predio q : p.predios()) {
						assertFalse(q.contem(cel.x(), cel.z()), p + ": um pedaço de " + v.carro().tipo() + " no lote de " + q.tipo());
					}
				}
				veiculos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d veículos em %d aeroportos, %d pares conferidos, nenhum encostado%n", veiculos, PLANTAS.size(), pares);
	}

	@Test
	void aEscadaNaPortaEAFilaQueEngata() {
		int naPorta = 0;
		int erguidas = 0;
		int filas = 0;
		int engates = 0;
		for (int i = 0; i < PLANTAS.size(); i++) {
			PlantaDoAeroporto p = PLANTAS.get(i);
			List<PlantaDoAeroporto.Lugar> posicoes = new ArrayList<>();
			for (PlantaDoAeroporto.Lugar l : p.lugaresDeAviao()) {
				if (l.onde() == PlantaDoAeroporto.Onde.POSICAO) {
					posicoes.add(l);
				}
			}
			Map<Integer, List<NoPatio>> grupos = new TreeMap<>();
			for (NoPatio v : VEICULOS.get(i)) {
				grupos.computeIfAbsent(v.grupo(), k -> new ArrayList<>()).add(v);
				if (v.cena() != Cena.ESCADA_NA_PORTA) {
					continue;
				}
				naPorta++;
				Carro c = v.carro();
				assertEquals(TipoDeCarro.ESCADA_DE_EMBARQUE, c.tipo());
				PlantaDoAeroporto.Lugar l = posicoes.get(v.posicao());
				double[] f = Trens.frente(l.rumo());
				double[] d = Trens.direita(f);
				double[] fc = Trens.frente(c.rumo());
				// a frente do caminhão olha para o eixo (a direita do avião, d), do lado esquerdo dele
				assertTrue(fc[0] * d[0] + fc[1] * d[1] > 0.97, p + ": a escada na porta não olha para o eixo");
				double lado = (c.x() - l.x()) * d[0] + (c.z() - l.z()) * d[1];
				double frente = NoAeroporto.frenteDaPlataforma(v.mecanismo().lanca());
				double ponta = lado + frente * (fc[0] * d[0] + fc[1] * d[1]);
				assertEquals(-NoAeroporto.MEIA_FUSELAGEM - 0.1, ponta, 0.1, p + ": a frente da plataforma longe da porta");
				if (Math.abs(NoAeroporto.alturaDaPlataforma(v.mecanismo().lanca()) - NoAeroporto.ALTURA_DA_PLATAFORMA) < 1e-4) {
					erguidas++;
				}
				assertTrue(v.mecanismo().lanca() <= NoAeroporto.LANCA_DO_LUGAR + 1e-4, "a lança passa do lugar");
			}
			for (List<NoPatio> g : grupos.values()) {
				if (g.get(0).cena() != Cena.FILA_DE_BAGAGEM) {
					continue;
				}
				filas++;
				assertTrue(g.stream().anyMatch(v -> v.carro().tipo() == TipoDeCarro.CARRETA_DE_BAGAGEM), "a fila sem carreta");
				for (int k = 1; k < g.size(); k++) {
					Carro a = g.get(k - 1).carro();
					Carro b = g.get(k).carro();
					assertEquals(TipoDeCarro.CARRETA_DE_BAGAGEM, b.tipo(), "o trator só na cabeça da fila");
					if (!a.deRodas() || !b.deRodas()) {
						continue;
					}
					// o olhal da de trás (30 px à frente do meio dela) a VAO_DA_FILA do engate da da frente (22 px atrás do trator, 24 da carreta)
					double[] fa = Trens.frente(a.rumo());
					double[] fb = Trens.frente(b.rumo());
					double tras = (a.tipo() == TipoDeCarro.TRATOR_DE_BAGAGEM ? 22 : 24) / 16.0;
					double[] engate = {a.x() - fa[0] * tras, a.z() - fa[1] * tras};
					double[] olhal = {b.x() + fb[0] * 30 / 16.0, b.z() + fb[1] * 30 / 16.0};
					assertEquals(NoAeroporto.VAO_DA_FILA, Math.hypot(engate[0] - olhal[0], engate[1] - olhal[1]), 0.25, "o olhal longe do engate");
					engates++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] escadas na porta %d (erguidas na altura da porta %d); filas %d, %d engates conferidos%n", naPorta, erguidas,
				filas, engates);
		assertTrue(naPorta > 0 && filas > 0, "as cenas aparecem");
	}

	@Test
	void asContagens() {
		Map<String, Integer> tipos = new TreeMap<>();
		Map<String, Integer> cenas = new TreeMap<>();
		int posicoes = 0;
		Set<String> comAlgo = new HashSet<>();
		int tombados = 0;
		int furados = 0;
		int semRodas = 0;
		int total = 0;
		for (int i = 0; i < PLANTAS.size(); i++) {
			for (PlantaDoAeroporto.Lugar l : PLANTAS.get(i).lugaresDeAviao()) {
				posicoes += l.onde() == PlantaDoAeroporto.Onde.POSICAO ? 1 : 0;
			}
			for (NoPatio v : VEICULOS.get(i)) {
				tipos.merge(v.carro().tipo().nome(), 1, Integer::sum);
				cenas.merge(v.cena().name().toLowerCase(Locale.ROOT), 1, Integer::sum);
				comAlgo.add(i + "/" + v.posicao());
				tombados += v.carro().deRodas() ? 0 : 1;
				furados += v.carro().rodas() == 1 ? 1 : 0;
				semRodas += v.carro().rodas() == 2 ? 1 : 0;
				total++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d aeroportos (%.1f s), %d posições, %d com veículos (%.0f%%); %d veículos: %s; cenas %s; tombados %d, "
				+ "pneu furado %d, sem rodas %d%n", PLANTAS.size(), segundos, posicoes, comAlgo.size(), 100.0 * comAlgo.size() / posicoes, total, tipos, cenas,
				tombados, furados, semRodas);
		// nem toda posição (o dono: "nada com cara de padrão"); quase todas as que sortearam algo acham lugar
		assertTrue(comAlgo.size() < posicoes, "toda posição com veículo");
		assertTrue(comAlgo.size() > posicoes * 0.35, "poucas posições com veículo: " + comAlgo.size() + " de " + posicoes);
		assertTrue(tombados > 0 && tombados < total * 0.2, "os tombados: " + tombados);
	}

	@Test
	void aOrdemDosChunksNaoMudaNada() {
		// outro mundo (o mesmo sal), o guardado esquecido, e o pátio pedido chunk a chunk numa ordem embaralhada
		PlantaDoAeroporto p0 = PLANTAS.get(0);
		List<NoPatio> esperados = VEICULOS.get(0);
		NoAeroporto.esquecer();
		Rodovias r = ComposicoesTest.mundo(SAIS[0]);
		PlantaDoAeroporto p = r.aeroportos().planta(p0.sitio().metropole());
		int[] c = p.sitio().cerca();
		List<int[]> chunks = new ArrayList<>();
		for (int cx = Math.floorDiv(c[0], 16); cx <= Math.floorDiv(c[2], 16); cx += 3) {
			for (int cz = Math.floorDiv(c[1], 16); cz <= Math.floorDiv(c[3], 16); cz += 3) {
				chunks.add(new int[] {cx, cz});
			}
		}
		Collections.shuffle(chunks, new java.util.Random(7));
		Set<Carro> achados = new HashSet<>();
		for (int[] k : chunks) {
			for (NoPatio v : NoAeroporto.perto(r, k[0] * 16, k[1] * 16, k[0] * 16 + 15, k[1] * 16 + 15)) {
				achados.add(v.carro());
			}
		}
		Set<Carro> todos = new HashSet<>();
		for (NoPatio v : esperados) {
			todos.add(v.carro());
		}
		assertTrue(todos.containsAll(achados), "um veículo diferente noutra ordem");
		assertEquals(todos, new HashSet<>(NoAeroporto.calcular(p).stream().map(NoPatio::carro).toList()), "o pátio inteiro noutra ordem");
		assertFalse(achados.isEmpty(), "nenhum veículo achado pelos chunks");
	}
}
