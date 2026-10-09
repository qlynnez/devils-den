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
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.NoAeroporto.Cena;
import com.devilsden.carros.NoAeroporto.NoPatio;
import com.devilsden.carros.Trens.Caixa;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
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
 * - a coluna do meio de cada um tem uma célula (o bloco que desenha: Pegada.temMeio), e a sonda de poses sorteadas acha sempre
 *   um deslize (NoAeroporto.comMeio);
 * - a escada na porta fica com a frente da plataforma a 0,1 da porta 1E de verdade do avião da posição (M4A2e2: Avioes.dasPosicoes;
 *   ao longo da porta, até meio bloco) e, erguida, na altura da soleira (a 0,05); só no avião sem a escada embutida, com a soleira na
 *   faixa da plataforma; a haste do cilindro fica na camisa de 0 a LANCA_DO_LUGAR (a conta do jogo pelo .bbmodel);
 * - nenhum veículo encosta num avião (a caixa com a altura a FOLGA das seções e das peças do plano inteiro: Avioes.doAeroporto; a da
 *   escada na porta, a 0 do avião dela) nem fica numa célula dele;
 * - a fila engata (o olhal de cada carreta a VAO_DA_FILA do engate da da frente) e anda no passo, também com uma tombada (nos
 *   aeroportos sintéticos, a carreta tombada no meio da fila de través aparece);
 * - as malas da carreta variam (os três montes, as sete combinações);
 * - a ordem dos chunks não muda nada (outro mundo, as consultas por chunk embaralhadas).
 */
class NoAeroportoTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final long[] SAIS = {11, 22};
	private static final int MAXIMO = 24;
	private static final List<PlantaDoAeroporto> PLANTAS = new ArrayList<>();
	private static final List<List<NoPatio>> VEICULOS = new ArrayList<>();
	/** O plano inteiro dos aviões de cada aeroporto (M4A2e2: as posições e o resto). */
	private static final List<Avioes.Plano> AVIOES = new ArrayList<>();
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
						AVIOES.add(Avioes.doAeroporto(p, r));
					}
				}
			}
		}
		segundos = (System.nanoTime() - inicio) / 1e9;
		assertTrue(PLANTAS.size() >= 10, "os aeroportos dos mundos de teste: " + PLANTAS.size());
	}

	/**
	 * Solta as plantas e os planos dos aviões (M4A2e2: o guardado do Avioes segura a planta de cada aeroporto, e ela o mundo dela; os
	 * testes seguintes do mod precisam da memória).
	 */
	@AfterAll
	static void soltar() {
		PLANTAS.clear();
		VEICULOS.clear();
		AVIOES.clear();
		Avioes.esquecer();
		NoAeroporto.esquecer();
		CenasDosAvioes.soltar();
		DesenhoDoModelo.soltar();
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

	@Test
	void aHasteDoCilindroFicaNaCamisa() throws IOException {
		// a camisa do cilindro é do chassi (de pé, parada); a haste é da escada (a lança) e gira com ela. Em toda lança que o lugar
		// usa (de 0 a LANCA_DO_LUGAR), o pé da haste fica dentro da camisa (pelo menos 1 px), e o eixo dela entra pela boca da camisa
		// (⛑ 07/10/2026, a revisão do ajuste do M4A1: a haste ficava de pé no espaço da escada e saía pela frente da camisa, com a
		// ponta solta no ar a 1,1 m, com a escada na porta)
		JsonObject json = JsonParser.parseString(Files.readString(MODELOS.resolve("escada_de_embarque.bbmodel"), StandardCharsets.UTF_8))
				.getAsJsonObject();
		float[] pivoLanca = null;
		float repouso = 0;
		List<JsonObject> pilha = new ArrayList<>();
		pilha.add(json.getAsJsonArray("outliner").get(0).getAsJsonObject());
		while (!pilha.isEmpty()) {
			JsonObject g = pilha.remove(pilha.size() - 1);
			if (g.get("name").getAsString().equals("lanca")) {
				pivoLanca = numeros(g, "origin");
				repouso = numeros(g, "rotation")[0];
			}
			for (JsonElement c : g.getAsJsonArray("children")) {
				if (c.isJsonObject()) {
					pilha.add(c.getAsJsonObject());
				}
			}
		}
		assertNotNull(pivoLanca, "a escada (lanca)");
		Map<String, JsonObject> elementos = new HashMap<>();
		for (JsonElement e : json.getAsJsonArray("elements")) {
			elementos.put(e.getAsJsonObject().get("name").getAsString(), e.getAsJsonObject());
		}
		double menorDentro = Double.MAX_VALUE;
		double menorFolga = Double.MAX_VALUE;
		int conferidas = 0;
		for (String lado : new String[] {"e", "d"}) {
			JsonObject haste = elementos.get("haste_" + lado);
			JsonObject camisa = elementos.get("camisa_" + lado);
			assertNotNull(haste, "a haste " + lado);
			assertNotNull(camisa, "a camisa " + lado);
			float[] hd = numeros(haste, "from");
			float[] ha = numeros(haste, "to");
			float[] cd = numeros(camisa, "from");
			float[] ca = numeros(camisa, "to");
			float[] origem = numeros(haste, "origin");
			float giro = haste.has("rotation") ? numeros(haste, "rotation")[0] : 0;
			float meiaGrossura = (ha[2] - hd[2]) / 2;
			float x = (hd[0] + ha[0]) / 2;
			float z = (hd[2] + ha[2]) / 2;
			for (int passo = 0; passo <= 24; passo++) {
				double lanca = NoAeroporto.LANCA_DO_LUGAR * passo / 24;
				float xLanca = (float) Math.toRadians(-repouso - lanca);
				float[] pe = noJogo(noJogo(new float[] {x, hd[1], z}, origem, (float) Math.toRadians(-giro)), pivoLanca, xLanca);
				float[] topo = noJogo(noJogo(new float[] {x, ha[1], z}, origem, (float) Math.toRadians(-giro)), pivoLanca, xLanca);
				String onde = "a haste " + lado + " com a lança a " + String.format(Locale.ROOT, "%.1f", lanca) + " graus";
				// o pé dentro da camisa: de lado (a grossura da haste dentro dela) e de altura (pelo menos 1 px abaixo da boca)
				assertTrue(pe[0] >= cd[0] && pe[0] <= ca[0], onde + ": o pé fora da camisa (x " + pe[0] + ")");
				assertTrue(pe[2] - meiaGrossura >= cd[2] && pe[2] + meiaGrossura <= ca[2], onde + ": o pé fora da camisa (z " + pe[2] + ")");
				assertTrue(pe[1] >= cd[1] && pe[1] <= ca[1] - 1, onde + ": o pé fora da camisa (y " + pe[1] + ")");
				assertTrue(topo[1] > ca[1], onde + ": a haste não sai da camisa");
				// o eixo entra pela boca da camisa (o z dele na altura do topo da camisa)
				float t = (ca[1] - pe[1]) / (topo[1] - pe[1]);
				float zBoca = pe[2] + t * (topo[2] - pe[2]);
				assertTrue(zBoca - meiaGrossura >= cd[2] && zBoca + meiaGrossura <= ca[2], onde + ": a haste passa fora da boca da camisa (z " + zBoca + ")");
				menorDentro = Math.min(menorDentro, ca[1] - pe[1]);
				menorFolga = Math.min(menorFolga, Math.min(Math.min(pe[2] - meiaGrossura - cd[2], ca[2] - pe[2] - meiaGrossura),
						Math.min(zBoca - meiaGrossura - cd[2], ca[2] - zBoca - meiaGrossura)));
				conferidas++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a haste do cilindro: %d poses de 0 a %.0f graus, o pé ao menos %.2f px dentro da camisa, a folga de lado "
				+ "%.2f px%n", conferidas, NoAeroporto.LANCA_DO_LUGAR, menorDentro, menorFolga);
	}

	@Test
	void oDeslizeSempreAchaOBlocoDoMeio() {
		// a sonda: os 4 veículos de serviço em poses sorteadas (o rumo, a posição no bloco, de pé ou tombados para os dois lados, com
		// os acessórios do lugar; no chão inteiro e, a paleteira, também no de meio bloco: o cais), como o lugar os pede; o
		// NoAeroporto.comMeio sempre acha um deslize de até meio bloco que põe uma célula na coluna do meio (o bloco que desenha)
		java.util.SplittableRandom r = new java.util.SplittableRandom(42);
		Map<String, Integer> semMeio = new TreeMap<>();
		Map<String, Integer> poses = new TreeMap<>();
		TipoDeCarro[] tipos = {TipoDeCarro.ESCADA_DE_EMBARQUE, TipoDeCarro.TRATOR_DE_BAGAGEM, TipoDeCarro.CARRETA_DE_BAGAGEM, TipoDeCarro.PALETEIRA};
		for (TipoDeCarro t : tipos) {
			for (int k = 0; k < 1500; k++) {
				double x = 100 + r.nextDouble() * 16;
				double z = -40 + r.nextDouble() * 16;
				double chao = 64 + (r.nextBoolean() && t == TipoDeCarro.PALETEIRA ? 0.5 : 0);
				float rumo = (float) (r.nextDouble() * 360);
				int pose = r.nextInt(3);
				float rolagem = pose == 0 ? 0 : pose == 1 ? 90 : -90;
				int extras = t == TipoDeCarro.PALETEIRA && pose == 0 && r.nextBoolean() ? t.bit("pallet") | t.bit("caixas") : 0;
				long semente = r.nextLong();
				String chave = t.nome() + (pose == 0 ? "" : " tombado") + (chao % 1 != 0 ? " no cais" : "");
				poses.merge(chave, 1, Integer::sum);
				Carro antes = NoAeroporto.veiculo(t, semente, x, z, chao, rumo, rolagem, extras);
				if (!Pegada.temMeio(antes)) {
					semMeio.merge(chave, 1, Integer::sum);
				}
				Carro c = NoAeroporto.comMeio(t, semente, x, z, chao, rumo, rolagem, extras, true);
				assertNotNull(c, chave + ": nenhum deslize põe uma célula na coluna do meio (rumo " + rumo + ")");
				assertTrue(Pegada.temMeio(c), chave + ": sem célula na coluna do meio");
				assertTrue(Math.abs(c.x() - x) <= 0.5 + 1e-9 && Math.abs(c.z() - z) <= 0.5 + 1e-9, chave + ": deslizou demais");
				if (Pegada.temMeio(antes)) {
					assertEquals(antes, c, chave + ": deslizou sem precisar");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a sonda do bloco do meio: %s poses; sem célula na coluna do meio antes do deslize %s; o deslize achou "
				+ "todas%n", poses, semMeio);
	}

	@Test
	void asMalasDaCarretaVariam() {
		// as malas são três montes (na frente, no meio, atrás) que o lugar sorteia: as sete combinações aparecem, e duas carretas
		// com malas lado a lado repetem a arrumação só de vez em quando (⛑ 07/10/2026: era um acessório só, sempre igual)
		TipoDeCarro t = TipoDeCarro.CARRETA_DE_BAGAGEM;
		int montes = t.bit("malas_frente") | t.bit("malas_meio") | t.bit("malas_tras");
		assertEquals(3, Integer.bitCount(montes), "os três montes de malas na ficha");
		java.util.SplittableRandom r = new java.util.SplittableRandom(7);
		Map<Integer, Integer> combinacoes = new TreeMap<>();
		int n = 6000;
		int com = 0;
		int pares = 0;
		int iguais = 0;
		int antes = 0;
		for (int k = 0; k < n; k++) {
			int e = NoAeroporto.extrasDaCarreta(new java.util.SplittableRandom(r.nextLong())) & montes;
			if (e != 0) {
				com++;
				combinacoes.merge(e, 1, Integer::sum);
				if (antes != 0) {
					pares++;
					iguais += antes == e ? 1 : 0;
				}
			}
			antes = e;
		}
		System.out.printf(Locale.ROOT, "[medida] as malas: %d de %d carretas (%.0f%%), %d combinações %s; vizinhas com malas iguais %d de %d (%.0f%%)%n", com,
				n, 100.0 * com / n, combinacoes.size(), combinacoes, iguais, pares, 100.0 * iguais / Math.max(1, pares));
		assertEquals(7, combinacoes.size(), "as combinações dos montes: " + combinacoes);
		assertEquals(NoAeroporto.MALAS, com / (double) n, 0.03, "as carretas com malas");
		assertTrue(iguais < pares * 0.25, "vizinhas com a mesma arrumação: " + iguais + " de " + pares);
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
				// o bloco do meio (o que desenha) tem onde entrar: sem célula na coluna do meio, só os pedaços invisíveis
				assertTrue(Pegada.temMeio(v.carro()), p + ": " + v.carro().tipo() + (v.carro().deRodas() ? "" : " (tombado)")
						+ " sem célula na coluna do meio (invisível)");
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
		// os aviões (M4A2e2): nenhum veículo encosta numa seção ou numa peça do plano inteiro, nem fica numa célula dele
		int contraAvioes = 0;
		for (int i = 0; i < PLANTAS.size(); i++) {
			List<String> problemas = contraOsAvioes(PLANTAS.get(i), VEICULOS.get(i), AVIOES.get(i));
			assertEquals(List.of(), problemas, PLANTAS.get(i) + ": veículos nos aviões");
			contraAvioes += AVIOES.get(i).secoes().size() + AVIOES.get(i).pecas().size();
		}
		// a prova: o caminhão da escada no meio de um avião encosta
		for (int i = 0; i < PLANTAS.size(); i++) {
			Avioes.Plano a = AVIOES.get(i);
			if (!a.secoes().isEmpty()) {
				Carro s = a.secoes().get(0).carro();
				Carro c = NoAeroporto.veiculo(TipoDeCarro.ESCADA_DE_EMBARQUE, 1, s.x(), s.z(), PLANTAS.get(i).altura() + 1, 0, 0, 0);
				assertFalse(contraOsAvioes(PLANTAS.get(i), List.of(new NoPatio(c, Mecanismo.REPOUSO, Cena.ESCADA_PARADA, 0, 0)), a).isEmpty(),
						"a prova dos veículos nos aviões");
				break;
			}
		}
		// a prova do que desce sem a caixa: o nariz do jato regional com a porta 1E aberta, longe do avião do plano, e a paleteira no pé da
		// escada embutida (o ponto do desenho mais longe do casco): sem a escada, nada encosta; com ela (sem a caixa da colisão: só a conta dos
		// pontos do desenho a vê), a paleteira fica dentro dela
		FamiliaDeAviao jr = FamiliasDeAviao.porId(FamiliasNacionais.JATO_REGIONAL);
		for (Montagem.Parte pt : Montagem.partes(jr, FamiliasNacionais.CURTO, false, 1)) {
			if (pt.secao().papel() != FamiliaDeAviao.Papel.NARIZ) {
				continue;
			}
			Montagem.Acabamento aberta = Montagem.Acabamento.simples(0xD8D6CE, 0x2E4262, 1, 1, 0).comPorta(0, -1);
			Montagem.Pose longe = new Montagem.Pose(90_000, PLANTAS.get(0).altura() + 1, 90_000, 0, 0, 0);
			Carro semEscada = Montagem.carro(pt, longe, aberta, 1);
			Carro comEscada = Montagem.carro(pt, longe, aberta.comExtras(pt.tipo().bit(FamiliasNacionais.ACESSORIO_DA_ESCADA), 0), 1);
			double[] q = null;
			for (double[] k : AvioesTest.pontosSemCaixa(comEscada)) {
				if (q == null || Math.hypot(k[0] - comEscada.x(), k[2] - comEscada.z()) > Math.hypot(q[0] - comEscada.x(), q[2] - comEscada.z())) {
					q = k;
				}
			}
			assertNotNull(q, "a prova: a escada embutida sem desenho");
			List<NoPatio> paleteira = List.of(new NoPatio(NoAeroporto.veiculo(TipoDeCarro.PALETEIRA, 1, q[0], q[2], longe.y(), 0, 0, 0), Mecanismo.REPOUSO,
					Cena.SOLTO, 0, 0));
			Avioes.Plano a = AVIOES.get(0);
			for (boolean escada : new boolean[] {false, true}) {
				Avioes.Plano comNariz = AvioesTest.com(a, List.of(new Avioes.Secao(escada ? comEscada : semEscada, 0, new double[3], Set.of(), Set.of(), 0)),
						List.of(), a.avioes());
				assertEquals(escada, !contraOsAvioes(PLANTAS.get(0), paleteira, comNariz).isEmpty(), "a prova da escada embutida sem caixa (com ela: "
						+ escada + ")");
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os veículos contra %d seções e peças de avião: nenhum encostado, nenhuma célula dividida, nenhum no "
				+ "escorregador nem na escada embutida%n", contraAvioes);
	}

	/**
	 * Os veículos que encostam num avião do plano (a caixa com a altura a FOLGA; a escada na porta, a 0: a plataforma encosta na porta) ou
	 * que ficam numa célula de avião.
	 */
	private static List<String> contraOsAvioes(PlantaDoAeroporto p, List<NoPatio> vs, Avioes.Plano a) {
		List<String> problemas = new ArrayList<>();
		List<CaixaAlta> caixas = new ArrayList<>();
		for (Avioes.Secao s : a.secoes()) {
			caixas.add(CaixaAlta.de(s.carro()));
		}
		for (Avioes.PecaSolta s : a.pecas()) {
			caixas.add(CaixaAlta.de(s.carro()));
		}
		// o que desce ao chão sem a caixa da colisão (o escorregador, a escada embutida do jato regional: a integração do M4A2, 08/10/2026):
		// nenhum veículo com a caixa num ponto do desenho deles (a conta do AvioesTest, pelos cubos)
		List<List<double[]>> livres = new ArrayList<>();
		for (Avioes.Secao s : a.secoes()) {
			List<double[]> pts = AvioesTest.pontosSemCaixa(s.carro());
			if (!pts.isEmpty()) {
				livres.add(pts);
			}
		}
		for (NoPatio v : vs) {
			Carro c = v.carro();
			Caixa k = NoAeroporto.caixa(c, v.mecanismo());
			double alto = CaixaAlta.de(c).y1();
			if (c.tipo() == TipoDeCarro.ESCADA_DE_EMBARQUE) {
				alto = Math.max(alto, c.chao() + NoAeroporto.alturaDaPlataforma(v.mecanismo().lanca()) + 1.1);
			}
			CaixaAlta ca = new CaixaAlta(k, c.chao(), alto);
			double folga = v.cena() == Cena.ESCADA_NA_PORTA ? 0 : NoAeroporto.FOLGA;
			for (CaixaAlta o : caixas) {
				if (ca.cruza(o, folga - 1e-6)) {
					problemas.add(c.tipo() + " (" + v.cena() + ") em (" + c.x() + ", " + c.z() + ") encosta num avião");
					break;
				}
			}
			for (List<double[]> pts : livres) {
				if (AvioesTest.dentro(pts, ca, 0)) {
					problemas.add(c.tipo() + " (" + v.cena() + ") em (" + c.x() + ", " + c.z() + ") dentro do escorregador ou da escada embutida");
					break;
				}
			}
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				if (a.celulas().contains(Montagem.chave(cel.x(), cel.y(), cel.z()))) {
					problemas.add(c.tipo() + " (" + v.cena() + ") em (" + c.x() + ", " + c.z() + ") numa célula de avião");
					break;
				}
			}
		}
		return problemas;
	}

	/**
	 * A PORTA 1E do avião está aberta NO MODELO (a conta daqui, não o resumo: a seção do nariz do plano com a porta aberta ou o
	 * escorregador)? ⛑ 08/10/2026, a revisão da e2: a escada ia na porta aberta (a folha gira ~0,8 m para fora e o escorregador desce até o
	 * chão, sem caixa da colisão), 12 das 33 escadas na porta em 150 aeroportos sintéticos.
	 */
	static boolean portaAbertaNoModelo(Avioes.Plano pl, Avioes.Aviao a) {
		Map<TipoDeCarro, FamiliaDeAviao.Papel> papeis = AvioesTest.papeis();
		for (Avioes.Secao s : pl.secoes()) {
			Carro c = s.carro();
			if (s.aviao() == a.indice() && papeis.get(c.tipo()) == FamiliaDeAviao.Papel.NARIZ
					&& (c.portaAberta() >= 0 || c.tipo().bit("escorregador") != 0 && (c.extras() & c.tipo().bit("escorregador")) != 0)) {
				return true;
			}
		}
		return false;
	}

	@Test
	void aEscadaNaPortaEAFilaQueEngata() {
		int naPorta = 0;
		int erguidas = 0;
		int filas = 0;
		int engates = 0;
		int comTombada = 0;
		double pior = 0;
		Map<String, Integer> tombadaNoMeio = new TreeMap<>();
		for (int i = 0; i < PLANTAS.size(); i++) {
			PlantaDoAeroporto p = PLANTAS.get(i);
			// o avião de cada posição (M4A2e2: o NoAeroporto lê os das posições, Avioes.dasPosicoes), pelo índice da posição
			List<Integer> posicoes = new ArrayList<>();
			List<PlantaDoAeroporto.Lugar> lugares = p.lugaresDeAviao();
			for (int k = 0; k < lugares.size(); k++) {
				if (lugares.get(k).onde() == PlantaDoAeroporto.Onde.POSICAO) {
					posicoes.add(k);
				}
			}
			Map<Integer, Avioes.Aviao> porLugar = new HashMap<>();
			Avioes.Plano dp = Avioes.dasPosicoes(p);
			for (Avioes.Aviao a : dp.avioes()) {
				porLugar.put(a.lugar(), a);
				assertEquals(portaAbertaNoModelo(dp, a), a.portaAberta(), p + ": a porta aberta do resumo não é a do modelo");
			}
			for (NoPatio v : VEICULOS.get(i)) {
				if (v.cena() != Cena.ESCADA_NA_PORTA) {
					continue;
				}
				naPorta++;
				Carro c = v.carro();
				assertEquals(TipoDeCarro.ESCADA_DE_EMBARQUE, c.tipo());
				Avioes.Aviao a = porLugar.get(posicoes.get(v.posicao()));
				assertNotNull(a, p + ": a escada na porta sem o avião da posição");
				assertNotNull(a.soleira(), p + ": a escada na porta de um avião sem a porta conhecida");
				assertFalse(NoAeroporto.COM_ESCADA_EMBUTIDA.contains(a.familia()), p + ": a escada na porta do avião de escada embutida");
				assertFalse(portaAbertaNoModelo(dp, a), p + ": a escada na porta aberta (a folha e o escorregador sem colisão)");
				double[] s = a.soleira();
				double[] fora = a.fora();
				double[] f = Trens.frente(a.rumo());
				double[] fc = Trens.frente(c.rumo());
				// a frente do caminhão olha para o casco (contra o lado de fora da porta), e a frente da plataforma fica a 0,1 dele, na porta
				assertTrue(-(fc[0] * fora[0] + fc[1] * fora[1]) > 0.999, p + ": a escada na porta não olha para o casco");
				double frente = NoAeroporto.frenteDaPlataforma(v.mecanismo().lanca());
				double px = c.x() + fc[0] * frente;
				double pz = c.z() + fc[1] * frente;
				double deFora = (px - s[0]) * fora[0] + (pz - s[2]) * fora[1];
				double aoLongo = (px - s[0]) * f[0] + (pz - s[2]) * f[1];
				assertEquals(0.1, deFora, 0.02, p + ": a frente da plataforma longe do casco na porta");
				assertTrue(Math.abs(aoLongo) <= 0.5 + 1e-6, p + ": a plataforma fora da porta, ao longo dela (" + aoLongo + ")");
				// a altura: nunca acima da soleira; erguida (a lança da porta), na soleira
				double altura = c.chao() + NoAeroporto.alturaDaPlataforma(v.mecanismo().lanca());
				assertTrue(altura <= s[1] + 0.05, p + ": a plataforma acima da porta");
				double daPorta = NoAeroporto.lancaDaPorta(a, c.chao());
				assertFalse(Double.isNaN(daPorta), p + ": a porta fora da faixa da plataforma");
				if (Math.abs(v.mecanismo().lanca() - daPorta) < 1e-4) {
					assertEquals(s[1], altura, 0.05, p + ": a plataforma erguida fora da altura da porta");
					pior = Math.max(pior, Math.abs(s[1] - altura));
					erguidas++;
				}
				assertTrue(v.mecanismo().lanca() <= NoAeroporto.LANCA_DO_LUGAR + 1e-4, "a lança passa do lugar");
			}
			int[] fs = conferirFilas(p, VEICULOS.get(i), tombadaNoMeio);
			filas += fs[0];
			engates += fs[1];
			comTombada += fs[2];
		}
		System.out.printf(Locale.ROOT, "[medida] escadas na porta %d (erguidas na altura da porta %d, a pior a %.3f dela; nenhuma na porta aberta); filas %d, "
				+ "%d engates conferidos, %d pares com uma tombada no passo da fila; carretas tombadas no meio da fila %s%n", naPorta, erguidas, pior, filas,
				engates, comTombada, tombadaNoMeio);
		assertTrue(naPorta > 0 && filas > 0, "as cenas aparecem");
		// a prova da porta aberta: um avião de porta aberta das posições (o modelo diz aberta, a lança é NaN) e o mesmo avião com a porta
		// fechada no resumo (a lança da porta volta: a escada iria nele)
		boolean provada = false;
		for (int i = 0; i < PLANTAS.size() && !provada; i++) {
			Avioes.Plano dp = Avioes.dasPosicoes(PLANTAS.get(i));
			for (Avioes.Aviao a : dp.avioes()) {
				if (!a.portaAberta() || a.soleira() == null || NoAeroporto.COM_ESCADA_EMBUTIDA.contains(a.familia())) {
					continue;
				}
				assertTrue(portaAbertaNoModelo(dp, a), "a prova da porta aberta (o modelo)");
				assertTrue(Double.isNaN(NoAeroporto.lancaDaPorta(a, a.chaoDaPorta())), "a prova da porta aberta (a lança)");
				Avioes.Aviao fechada = new Avioes.Aviao(a.indice(), a.cena(), a.lugar(), a.familia(), a.toneis(), a.grau(), a.fogo(), a.jeito(), a.esquema(),
						a.ferrugem(), a.centro(), a.rumo(), a.soleira(), false, a.fora(), a.chaoDaPorta(), a.apoios(), a.secoes(), a.pecas());
				if (!Double.isNaN(NoAeroporto.lancaDaPorta(fechada, a.chaoDaPorta()))) {
					provada = true;
					break;
				}
			}
		}
		assertTrue(provada, "a prova da porta aberta: nenhum avião de porta aberta nas posições");
	}

	@Test
	void osAeroportosSinteticos() {
		// num mundo vazio (sem povoados nem ferrovia, o chão plano), 150 aeroportos sintéticos das duas classes e orientações (o
		// sítio do PlantaDoAeroportoTest): mais filas que nos mundos de teste, para a carreta tombada no meio da fila de través
		// aparecer (antes da revisão, ela nunca ficava no meio dessa fila); em cada pátio, nada se encosta, tudo no pátio livre, a
		// coluna do meio com célula e as filas no passo
		Povoados vazio = new Povoados(77, (x, z) -> true);
		Ferrovias semTrem = new Ferrovias(vazio, (x, z) -> 64, Ferrovias.SEM_VULCOES);
		Greide greide = new Greide((x, z) -> 64);
		Desgaste desgaste = new Desgaste(vazio);
		java.util.Random r = new java.util.Random(23);
		Map<String, Integer> tombadaNoMeio = new TreeMap<>();
		int veiculos = 0;
		int filas = 0;
		int tombados = 0;
		int naPorta = 0;
		int abertas = 0;
		long inicio = System.nanoTime();
		int n = 150;
		for (int k = 0; k < n; k++) {
			PlantaDoAeroporto p = PlantaDoAeroporto.de(sintetico(r), vazio, semTrem, greide, desgaste, new double[] {25, 25, 25, 25});
			List<NoPatio> vs = NoAeroporto.calcular(p);
			// a escada na porta nunca na porta aberta (⛑ 08/10/2026, a revisão da e2: 12 das 33 daqui ficavam nela)
			List<Integer> posicoes = new ArrayList<>();
			for (int i = 0; i < p.lugaresDeAviao().size(); i++) {
				if (p.lugaresDeAviao().get(i).onde() == PlantaDoAeroporto.Onde.POSICAO) {
					posicoes.add(i);
				}
			}
			Avioes.Plano dp = Avioes.dasPosicoes(p);
			Map<Integer, Avioes.Aviao> porLugar = new HashMap<>();
			for (Avioes.Aviao a : dp.avioes()) {
				porLugar.put(a.lugar(), a);
				abertas += a.portaAberta() ? 1 : 0;
			}
			for (NoPatio v : vs) {
				if (v.cena() == Cena.ESCADA_NA_PORTA) {
					naPorta++;
					assertFalse(portaAbertaNoModelo(dp, porLugar.get(posicoes.get(v.posicao()))), p + ": a escada na porta aberta");
				}
			}
			List<Caixa> caixas = new ArrayList<>();
			for (NoPatio v : vs) {
				Caixa cx = NoAeroporto.caixa(v.carro(), v.mecanismo());
				for (Caixa o : caixas) {
					assertFalse(cx.cruza(o, NoAeroporto.FOLGA - 1e-6), p + ": " + v.carro().tipo() + " encosta noutro veículo");
				}
				caixas.add(cx);
				assertTrue(NoAeroporto.colunasLivres(p, cx), p + ": " + v.carro().tipo() + " fora do pátio livre");
				assertTrue(Pegada.temMeio(v.carro()), p + ": " + v.carro().tipo() + " sem célula na coluna do meio");
				tombados += v.carro().deRodas() ? 0 : 1;
				veiculos++;
			}
			filas += conferirFilas(p, vs, tombadaNoMeio)[0];
		}
		System.out.printf(Locale.ROOT, "[medida] %d aeroportos sintéticos (%.1f s): %d veículos, %d tombados, %d filas; carretas tombadas no meio da fila %s; "
				+ "%d escadas na porta, nenhuma das %d portas abertas das posições%n", n, (System.nanoTime() - inicio) / 1e9, veiculos, tombados, filas,
				tombadaNoMeio, naPorta, abertas);
		assertTrue(tombadaNoMeio.getOrDefault("de_traves", 0) > 0, "nenhuma carreta tombada no meio de uma fila de través: " + tombadaNoMeio);
		assertTrue(tombadaNoMeio.getOrDefault("ao_longo", 0) > 0, "nenhuma carreta tombada no meio de uma fila ao longo do eixo: " + tombadaNoMeio);
	}

	/** Um sítio sintético (a metrópole em (0, 0), o aeroporto ao norte ou a oeste dela; o do PlantaDoAeroportoTest). */
	private static Sitio sintetico(java.util.Random r) {
		Classe c = r.nextBoolean() ? Classe.REGIONAL : Classe.INTERNACIONAL;
		Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 0, 0, c == Classe.REGIONAL ? 495 : 512, r.nextLong());
		Medidas md = Medidas.de(c, r.nextDouble(), r.nextDouble());
		boolean emX = r.nextBoolean();
		int distancia = m.raio() + 300 + md.vFrente();
		int cx = emX ? 0 : -distancia;
		int cz = emX ? -distancia : 0;
		int limite = md.meiaU() - md.la() / 2 - 140;
		int uT = r.nextInt(2 * limite + 1) - limite;
		int uG = uT + (r.nextBoolean() ? 1 : -1) * md.la() / 4;
		return new Sitio(m, c, md, cx, cz, emX, 1, 300, emX ? 270 : 180, uT, uG, 0, Aeroportos.semente(m));
	}

	/**
	 * As filas de bagagem do pátio: a carreta em toda fila, o trator só na cabeça; ao longo da fila (o eixo da posição, ao longo ou
	 * de través, mais perto do rumo da da frente), os meios à distância do engate, de pé ou tombados: a tombada cai para o lado da
	 * fila, nunca ao longo dela (⛑ 07/10/2026, a revisão: na de través, a tombada andava 0,9 ao longo da fila, encostava na da
	 * frente ou na de trás, e a fila acabava nela); o olhal de cada carreta de pé a VAO_DA_FILA do engate da da frente. Conta as
	 * carretas tombadas no meio da fila (com outra atrás) pela direção dela. Devolve {filas, engates, pares com uma tombada}.
	 */
	private static int[] conferirFilas(PlantaDoAeroporto p, List<NoPatio> vs, Map<String, Integer> tombadaNoMeio) {
		List<PlantaDoAeroporto.Lugar> posicoes = new ArrayList<>();
		for (PlantaDoAeroporto.Lugar l : p.lugaresDeAviao()) {
			if (l.onde() == PlantaDoAeroporto.Onde.POSICAO) {
				posicoes.add(l);
			}
		}
		Map<Integer, List<NoPatio>> grupos = new TreeMap<>();
		for (NoPatio v : vs) {
			grupos.computeIfAbsent(v.grupo(), k -> new ArrayList<>()).add(v);
		}
		int filas = 0;
		int engates = 0;
		int comTombada = 0;
		for (List<NoPatio> g : grupos.values()) {
			if (g.get(0).cena() != Cena.FILA_DE_BAGAGEM) {
				continue;
			}
			filas++;
			assertTrue(g.stream().anyMatch(v -> v.carro().tipo() == TipoDeCarro.CARRETA_DE_BAGAGEM), "a fila sem carreta");
			PlantaDoAeroporto.Lugar l = posicoes.get(g.get(0).posicao());
			double[] f = Trens.frente(l.rumo());
			for (int k = 1; k < g.size(); k++) {
				Carro a = g.get(k - 1).carro();
				Carro b = g.get(k).carro();
				assertEquals(TipoDeCarro.CARRETA_DE_BAGAGEM, b.tipo(), "o trator só na cabeça da fila");
				double[] eixo = eixoDaFila(l, a.rumo());
				String direcao = Math.abs(eixo[0] * f[0] + eixo[1] * f[1]) > 0.5 ? "ao_longo" : "de_traves";
				// o trator tombado pode ter deslizado até meio bloco (NoAeroporto.comMeio); a carreta tombada nunca precisa
				if (!(a.tipo() == TipoDeCarro.TRATOR_DE_BAGAGEM && !a.deRodas())) {
					double esperado = (a.tipo() == TipoDeCarro.TRATOR_DE_BAGAGEM ? 22 : 24) / 16.0 + NoAeroporto.VAO_DA_FILA + 30 / 16.0;
					double medido = (a.x() - b.x()) * eixo[0] + (a.z() - b.z()) * eixo[1];
					assertEquals(esperado, medido, 0.02, p + ": a fila " + direcao + (a.deRodas() && b.deRodas() ? "" : " com uma tombada") + " fora do passo");
					comTombada += !a.deRodas() || !b.deRodas() ? 1 : 0;
				}
				if (!a.deRodas() && a.tipo() == TipoDeCarro.CARRETA_DE_BAGAGEM) {
					tombadaNoMeio.merge(direcao, 1, Integer::sum);
				}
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
		return new int[] {filas, engates, comTombada};
	}

	/** O eixo da fila: f ou d da posição, no sentido mais perto da frente do veículo de rumo 'rumo'. */
	private static double[] eixoDaFila(PlantaDoAeroporto.Lugar l, float rumo) {
		double[] f = Trens.frente(l.rumo());
		double[] d = Trens.direita(f);
		double[] fr = Trens.frente(rumo);
		double[] melhor = null;
		double maior = -2;
		for (double[] c : new double[][] {f, {-f[0], -f[1]}, d, {-d[0], -d[1]}}) {
			double p = c[0] * fr[0] + c[1] * fr[1];
			if (p > maior) {
				maior = p;
				melhor = c;
			}
		}
		return melhor;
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
