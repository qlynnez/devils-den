package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * OS VEÍCULOS MILITARES (M4A4, 15/10/2026; o plano dos militares, 4: o "MilitaresTest"): a categoria fora da rua, as fichas contra os
 * modelos (o helicóptero e o caça de caixas, dentro da régua dos 10 m; os de perfil, o CarrosTest), a pintura militar (as famílias de
 * cor, a camuflagem, as regras dos acessórios), o Militares.montar (a mesma conta, o mesmo veículo; no chão, nem afundado nem no ar;
 * o virado sem o que ficaria dentro do chão) e o avião de transporte (o turbo-hélice com a pintura militar, cada seção com o bloco do
 * meio). As medidas saem impressas ("[medida]").
 */
class MilitaresTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final double CHAO = 70;

	@Test
	void osMilitaresSaoDaCategoriaNovaENuncaAparecemNaRua() {
		assertEquals(5, Militares.TIPOS.size(), "o jipe, o caminhão, o blindado, o helicóptero e o caça");
		for (TipoDeCarro t : TipoDeCarro.values()) {
			// ⛑ 05/11/2026 (a frente 4C): os militares novos da 4C (o caminhão-tanque, o do shelter, o reboque) são da categoria e ficam fora da lista
			// de antes (a da vitrine e destes testes: os 5 do M4A4, juntos no enum); nenhum aparece na rua
			assertEquals(t.militar(), Militares.TIPOS.contains(t) || DA_4C_NO_FIM.contains(t) && t.militar(), t + ": a lista dos militares");
		}
		for (TipoDeCarro t : Militares.TIPOS) {
			assertEquals(TipoDeCarro.Categoria.MILITAR, t.categoria, t + ": a categoria");
			assertFalse(t.categoria.daRua(), t + ": fora da rua");
			assertFalse(t.aviao(), t + ": não é seção de avião");
			for (Mistura.Lugar l : Mistura.Lugar.values()) {
				assertEquals(0, Mistura.peso(t, l), t + " em " + l);
			}
		}
		// a categoria no fim (a ordem dos de antes não muda) e os tipos no fim do enum
		TipoDeCarro.Categoria[] cs = TipoDeCarro.Categoria.values();
		assertEquals(TipoDeCarro.Categoria.MILITAR, cs[cs.length - 1]);
		TipoDeCarro[] todos = TipoDeCarro.values();
		// ⛑ 17/10/2026 (a atualização de variação; a crítica do plano, ponto 2): o CACA era o último do enum; agora, depois dele, só os tipos da
		// atualização de variação, na ordem do plano §9.2 (DA_VARIACAO_NO_FIM: o caminhão de lixo); os militares continuam juntos, nesta ordem
		// ⛑ 18/10/2026 (a decoração parte 3, a frente 1C; o plano-onda1 §2.2): depois do CACA, só os tipos da variação e os da parte 3, nesta ordem
		assertEquals(depoisDoCaca(), List.of(todos).subList(TipoDeCarro.CACA.ordinal() + 1, todos.length), "depois do CACA");
		assertEquals(Militares.TIPOS, List.of(todos).subList(TipoDeCarro.JIPE.ordinal(), TipoDeCarro.CACA.ordinal() + 1), "os militares juntos e em ordem");
		// o sorteio da rua nunca dá um militar
		for (Mistura.Lugar l : Mistura.Lugar.values()) {
			for (int i = 0; i <= 2000; i++) {
				assertFalse(Mistura.sortear(l, i / 2000.0 * 0.999999).militar(), "o sorteio de " + l);
			}
		}
		assertTrue(TipoDeCarro.HELICOPTERO.deCaixas() && TipoDeCarro.CACA.deCaixas(), "as aeronaves de caixas");
		assertFalse(TipoDeCarro.JIPE.deCaixas() || TipoDeCarro.CAMINHAO_MILITAR.deCaixas() || TipoDeCarro.BLINDADO.deCaixas(), "os de terra de perfil");
		assertEquals(11, TipoDeCarro.ALCANCE, "o alcance não mudou");
		assertEquals(7, TipoDeCarro.ALCANCE_DA_RUA, "o alcance da rua não mudou");
	}

	/**
	 * ⛑ 16/10/2026 (a revisão do M4A4): os MUNDOS DE HOJE geram igual. A impressão digital dos sorteios da rua (os nomes e a ordem dos
	 * tipos de antes, o Mistura.sortear e o NoPoste.tipo em cada lugar, o Pinturas.de de cada tipo da rua) foi medida duas vezes em
	 * 16/10/2026, com a mesma conta: no código de ANTES dos militares (o commit 916a433, a base do ramo, num teste temporário) e neste
	 * ramo; deu o mesmo número. Se ela mudar, algum sorteio dos carros de hoje mudou: os mundos já gerados não batem mais.
	 */
	static final long DIGITAL_DA_RUA = -6243016872178202943L;

	/**
	 * Os tipos da ATUALIZAÇÃO DE VARIAÇÃO no fim do enum, depois do CACA, na ordem do plano da variação §9.2 (17/10/2026: o caminhão de lixo,
	 * MAQUINA, fora da rua). Ficam fora da impressão digital como os militares e as peças (nenhum sorteio da rua os dá).
	 */
	static final List<TipoDeCarro> DA_VARIACAO_NO_FIM = List.of(TipoDeCarro.CAMINHAO_DE_LIXO);

	/**
	 * Os tipos da DECORAÇÃO PARTE 3 (18/10/2026, a frente 1C; o plano-onda1 §2.2): no fim do enum, depois dos da variação, MAQUINA (fora da
	 * rua: a Mistura nunca os dá), a moto da polícia, o patinete e o caminhão fora de estrada; e as duas metades do carro partido (PECA), depois
	 * das peças da variação e antes do JIPE. Ficam fora da impressão digital, como os da variação (nenhum sorteio da rua os dá).
	 */
	static final List<TipoDeCarro> DA_PARTE_3_NO_FIM = List.of(TipoDeCarro.MOTO_DA_POLICIA, TipoDeCarro.PATINETE, TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA);
	static final List<TipoDeCarro> PECAS_DA_PARTE_3 = List.of(TipoDeCarro.PECA_METADE_DIANTEIRA, TipoDeCarro.PECA_METADE_TRASEIRA);

	/**
	 * Os tipos da FRENTE 2C da decoração parte 3 (a onda 2, 30/10/2026): no fim do enum, depois dos da parte 3, MAQUINA (fora da rua: a Mistura
	 * nunca os dá), e as PECA da 2C, depois das metades e antes do JIPE. Fora da impressão digital, como os da parte 3.
	 */
	static final List<TipoDeCarro> DA_2C_NO_FIM = List.of(TipoDeCarro.AMBULANCIA_DE_CAIXA, TipoDeCarro.GERADOR_DE_SOLO, TipoDeCarro.REBOCADOR_DE_AVIOES,
			TipoDeCarro.ESTEIRA_DE_PORAO, TipoDeCarro.HATCH_SEM_TETO, TipoDeCarro.SEDA_SEM_TETO);
	static final List<TipoDeCarro> PECAS_DA_2C = List.of(TipoDeCarro.PECA_TETO_DE_CARRO, TipoDeCarro.PECA_BARRA_DE_REBOQUE, TipoDeCarro.PECA_MOTOR_DE_AVIAO,
			TipoDeCarro.PECA_CANOPI, TipoDeCarro.PECA_TANQUE_SUBALAR);

	/**
	 * Os tipos da FRENTE 3C da decoração parte 3 (a onda 3, 31/10/2026): no fim do enum, depois dos da 2C (a escavadeira, a pá carregadeira, a
	 * carroça, o carro-forte, a porta arrancada dele e a bicicleta de peças), MAQUINA e PECA (fora da rua: a Mistura nunca os dá). Fora da
	 * impressão digital, como os da 2C.
	 */
	static final List<TipoDeCarro> DA_3C_NO_FIM = List.of(TipoDeCarro.ESCAVADEIRA_HIDRAULICA, TipoDeCarro.PA_CARREGADEIRA, TipoDeCarro.CARROCA_DE_CATADOR,
			TipoDeCarro.CARRO_FORTE, TipoDeCarro.PECA_PORTA_DO_CARRO_FORTE, TipoDeCarro.BICICLETA_DEPENADA);

	/**
	 * Os tipos da FRENTE 4C da decoração parte 3 (a onda 4, 05/11/2026): no fim do enum, depois dos da 3C (os bombeiros, a carreta de contêiner e
	 * o CCI, os militares novos, a perfuratriz e a bicicleta infantil), MAQUINA, MILITAR e PECA (fora da rua: a Mistura nunca os dá). Fora da
	 * impressão digital, como os da 3C (os MILITAR já ficam fora por serem militares).
	 */
	static final List<TipoDeCarro> DA_4C_NO_FIM = List.of(TipoDeCarro.AUTO_ESCADA, TipoDeCarro.AUTO_RESGATE, TipoDeCarro.PICAPE_DE_COMANDO,
			TipoDeCarro.CARRETA_DE_CONTEINER, TipoDeCarro.CCI_DO_AEROPORTO, TipoDeCarro.CAMINHAO_TANQUE_MILITAR, TipoDeCarro.CAMINHAO_COM_SHELTER,
			TipoDeCarro.PECA_SHELTER, TipoDeCarro.REBOQUE_MILITAR, TipoDeCarro.PECA_PA_DO_ROTOR, TipoDeCarro.PERFURATRIZ, TipoDeCarro.BICICLETA_INFANTIL);

	/**
	 * Os tipos da 2ª PARTE DA FRENTE 4C (a onda 4, 10/11/2026; Pecas4C2): no fim do enum, depois dos da 4C, a porta arrancada do xadrez e a pilha
	 * de patinetes, PECA (fora da rua: a Mistura nunca os dá). Fora da impressão digital, como os da 4C.
	 */
	static final List<TipoDeCarro> DA_4C2_NO_FIM = List.of(TipoDeCarro.PECA_PORTA_DO_XADREZ, TipoDeCarro.PECA_PILHA_DE_PATINETES,
			TipoDeCarro.ONIBUS_ARTICULADO, TipoDeCarro.ONIBUS_ARTICULADO_TRAS, TipoDeCarro.AUTO_DE_LINHA_DO_METRO);

	/**
	 * Os tipos da FRENTE F6 DA ROTA NOVA (28/11/2026; Articulados.montarCorrente): no fim do enum, depois dos da 2ª parte da 4C, a caixa do meio do
	 * ônibus de 3 partes, MAQUINA (fora da rua: a Mistura nunca a dá; o AlcanceDoEnumTest). Fora da impressão digital, como os da 4C.
	 */
	static final List<TipoDeCarro> DA_F6_NO_FIM = List.of(TipoDeCarro.ONIBUS_ARTICULADO_MEIO);

	/** O que vem depois do CACA: os da variação e, depois deles, os da parte 3, os da 2C, os da 3C, os da 4C, os da 2ª parte da 4C e os da F6. */
	static List<TipoDeCarro> depoisDoCaca() {
		List<TipoDeCarro> l = new ArrayList<>(DA_VARIACAO_NO_FIM);
		l.addAll(DA_PARTE_3_NO_FIM);
		l.addAll(DA_2C_NO_FIM);
		l.addAll(DA_3C_NO_FIM);
		l.addAll(DA_4C_NO_FIM);
		l.addAll(DA_4C2_NO_FIM);
		l.addAll(DA_F6_NO_FIM);
		return l;
	}

	@Test
	void osSorteiosDosCarrosDeHojeNaoMudam() {
		long h = 1125899906842597L;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			// ⛑ 16/10/2026 (as peças soltas dos carros): os tipos novos das peças (JuntoDosCarros.TIPOS, antes dos militares) ficam de fora,
			// como os militares: nenhum sorteio da rua os dá, e os de antes não mudam de nome, de categoria nem de ordem (o número é o mesmo)
			// ⛑ 17/10/2026 (a atualização de variação): o caminhão de lixo também (DA_VARIACAO_NO_FIM; as peças novas estão no TIPOS)
			// ⛑ 18/10/2026 (a decoração parte 3): os da parte 3 também (DA_PARTE_3_NO_FIM e as metades do carro partido, PECAS_DA_PARTE_3)
			if (t.militar() || JuntoDosCarros.TIPOS.contains(t) || DA_VARIACAO_NO_FIM.contains(t) || DA_PARTE_3_NO_FIM.contains(t)
					|| PECAS_DA_PARTE_3.contains(t) || DA_2C_NO_FIM.contains(t) || PECAS_DA_2C.contains(t) || DA_3C_NO_FIM.contains(t)
					|| DA_4C_NO_FIM.contains(t) || DA_4C2_NO_FIM.contains(t) || DA_F6_NO_FIM.contains(t)) {
				continue;
			}
			h = 31 * h + t.name().hashCode();
			h = 31 * h + t.categoria.ordinal();
			h = 31 * h + t.ordinal();
		}
		for (Mistura.Lugar l : Mistura.Lugar.values()) {
			for (int i = 0; i < 5000; i++) {
				double u = i / 5000.0;
				TipoDeCarro t = Mistura.sortear(l, u);
				assertFalse(t.militar(), "a Mistura deu um militar em " + l);
				h = 31 * h + t.ordinal();
				if (l == Mistura.Lugar.RODOVIA || l == Mistura.Lugar.AVENIDA || l == Mistura.Lugar.RUA_METROPOLE || l == Mistura.Lugar.RUA_VILA) {
					TipoDeCarro b = NoPoste.tipo(l, u);
					assertFalse(b.militar(), "o NoPoste deu um militar em " + l);
					h = 31 * h + b.ordinal();
				}
			}
		}
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!t.categoria.daRua()) {
				continue;
			}
			for (Mistura.Lugar l : Mistura.Lugar.values()) {
				for (long s = 0; s < 20; s++) {
					Pinturas.Pintura p = Pinturas.de(t, l, s * 7919L + 13, (s & 1) == 0, new SplittableRandom(s * 31 + t.ordinal()));
					h = 31 * h + p.cor();
					h = 31 * h + p.cor2();
					h = 31 * h + p.extras();
				}
			}
		}
		// o militar que passar pelo Pinturas.de sai com a pintura militar (não a cor de vagão)
		for (TipoDeCarro t : Militares.TIPOS) {
			int cor = Pinturas.de(t, Mistura.Lugar.RODOVIA, 42, false, new SplittableRandom(t.ordinal())).cor();
			assertTrue(corMilitar(cor, 0), String.format(Locale.ROOT, "%s pelo Pinturas.de: a cor %06X", t, cor));
		}
		System.out.println("[medida] a impressão digital dos sorteios da rua: " + h + "L");
		assertEquals(DIGITAL_DA_RUA, h, "a impressão digital dos sorteios da rua mudou: os mundos de hoje não geram mais igual");
	}

	private static JsonObject json(TipoDeCarro t) throws IOException {
		return JsonParser.parseString(Files.readString(MODELOS.resolve(t.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/** O grupo de cada elemento e os grupos de cima de cada grupo (pelo outliner). */
	private static void grupos(JsonObject g, List<String> pais, Map<String, List<String>> doElemento) {
		List<String> estes = new ArrayList<>(pais);
		estes.add(g.get("name").getAsString());
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonPrimitive()) {
				doElemento.put(f.getAsString(), estes);
			} else {
				grupos(f.getAsJsonObject(), estes, doElemento);
			}
		}
	}

	/** A cadeia dos grupos de cada elemento, do de fora para o de dentro (pelo outliner), com o giro e a origem de cada um. */
	private static void cadeias(JsonObject g, List<JsonObject> cima, Map<String, List<JsonObject>> saida) {
		List<JsonObject> estes = new ArrayList<>(cima);
		estes.add(g);
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonPrimitive()) {
				saida.put(f.getAsString(), estes);
			} else {
				cadeias(f.getAsJsonObject(), estes, saida);
			}
		}
	}

	/** Algum giro na cadeia (ou no próprio elemento)? O from/to do cubo girado não é a posição dele no mundo. */
	private static boolean girado(JsonObject el, List<JsonObject> cadeia) {
		List<JsonObject> todos = new ArrayList<>(cadeia);
		todos.add(el);
		for (JsonObject g : todos) {
			if (g.has("rotation")) {
				float[] r = numeros(g, "rotation");
				if (r[0] != 0 || r[1] != 0 || r[2] != 0) {
					return true;
				}
			}
		}
		return false;
	}

	/** O ponto do modelo depois dos giros da cadeia: o do grupo de dentro primeiro, cada um em volta da origem dele (os giros de um eixo só). */
	private static double[] girar(double[] p, List<JsonObject> cadeia) {
		double[] q = p.clone();
		for (int k = cadeia.size() - 1; k >= 0; k--) {
			JsonObject g = cadeia.get(k);
			if (!g.has("rotation")) {
				continue;
			}
			float[] r = numeros(g, "rotation");
			float[] o = numeros(g, "origin");
			int eixos = 0;
			for (int eixo = 0; eixo < 3; eixo++) {
				if (r[eixo] == 0) {
					continue;
				}
				eixos++;
				double a = Math.toRadians(r[eixo]);
				int i = (eixo + 1) % 3;
				int j = (eixo + 2) % 3;
				double di = q[i] - o[i];
				double dj = q[j] - o[j];
				q[i] = o[i] + di * Math.cos(a) - dj * Math.sin(a);
				q[j] = o[j] + di * Math.sin(a) + dj * Math.cos(a);
			}
			assertTrue(eixos <= 1, g.get("name").getAsString() + ": o giro de um eixo só");
		}
		return q;
	}

	private static float[] numeros(JsonObject o, String chave) {
		float[] n = new float[3];
		for (int i = 0; i < 3; i++) {
			n[i] = o.getAsJsonArray(chave).get(i).getAsFloat();
		}
		return n;
	}

	@Test
	void asAeronavesCabemNaReguaDos10mEAsFichasBatemComOsModelos() throws IOException {
		for (TipoDeCarro t : List.of(TipoDeCarro.HELICOPTERO, TipoDeCarro.CACA)) {
			assertTrue(t.raio > 0 && t.raio <= 160, t + ": o raio " + t.raio);
			JsonObject j = json(t);
			Map<String, List<String>> doElemento = new HashMap<>();
			Map<String, List<JsonObject>> cadeia = new HashMap<>();
			for (JsonElement g : j.getAsJsonArray("outliner")) {
				grupos(g.getAsJsonObject(), List.of(), doElemento);
				cadeias(g.getAsJsonObject(), List.of(), cadeia);
			}
			double maior = 0;
			float minX = Float.MAX_VALUE;
			float maxX = -Float.MAX_VALUE;
			float minZ = Float.MAX_VALUE;
			float maxZ = -Float.MAX_VALUE;
			float minY = Float.MAX_VALUE;
			Set<String> extras = new HashSet<>();
			for (JsonElement e : j.getAsJsonArray("elements")) {
				JsonObject el = e.getAsJsonObject();
				float[] de = numeros(el, "from");
				float[] ate = numeros(el, "to");
				for (int i = 0; i < 8; i++) {
					double x = (i & 1) == 0 ? de[0] : ate[0];
					double y = (i & 2) == 0 ? de[1] : ate[1];
					double z = (i & 4) == 0 ? de[2] : ate[2];
					maior = Math.max(maior, Math.sqrt(x * x + y * y + z * z));
				}
				// ⛑ 30/10/2026 (a frente 2C): os cubos dos grupos girados (as pernas do macaco tripé do caça em manutenção) ficam de fora do pé,
				// como nas medidas do CarrosTest: o from/to deles não é a posição girada (a perna inclinada chega ao chão: conferida embaixo)
				if (!girado(el, cadeia.getOrDefault(el.get("uuid").getAsString(), List.of()))) {
					minY = Math.min(minY, de[1]);
				}
				boolean extra = false;
				for (String g : doElemento.getOrDefault(el.get("uuid").getAsString(), List.of())) {
					if (g.startsWith("extra_")) {
						extra = true;
						extras.add(g.substring(6));
					}
				}
				if (!extra) {
					minX = Math.min(minX, de[0]);
					maxX = Math.max(maxX, ate[0]);
					minZ = Math.min(minZ, de[2]);
					maxZ = Math.max(maxZ, ate[2]);
				}
			}
			assertTrue(maior <= t.raio + 1e-3, t + ": um canto a " + maior + " px da origem (o raio da ficha, " + t.raio + ")");
			assertEquals(t.largura, Math.ceil(maxX - minX - 1e-6), 0.01, t + ": a largura");
			assertEquals(t.comprimento, Math.ceil(maxZ - minZ - 1e-6), 0.01, t + ": o comprimento");
			// a origem no chão: o pé mais baixo (os esquis; as rodas do trem do caça, que é um acessório) em y = 0
			assertEquals(0, minY, 0.01, t + ": a origem no chão");
			for (int i = 0; i < t.quantosExtras(); i++) {
				assertTrue(extras.contains(t.extra(i)), t + ": o acessório " + t.extra(i) + " no modelo");
			}
			// ⛑ 30/10/2026 (a frente 2C): a ponta de baixo de cada perna do macaco tripé (lab/veiculos/_patio.py), girada, no chão (y = 0)
			int pernas = 0;
			for (JsonElement e : j.getAsJsonArray("elements")) {
				JsonObject el = e.getAsJsonObject();
				if (!el.get("name").getAsString().matches(".*_perna\\d_tubo")) {
					continue;
				}
				pernas++;
				float[] de = numeros(el, "from");
				float[] ate = numeros(el, "to");
				double[] pe = girar(new double[] {(de[0] + ate[0]) / 2, de[1], (de[2] + ate[2]) / 2}, cadeia.get(el.get("uuid").getAsString()));
				assertEquals(0, pe[1], 0.01, t + " " + el.get("name").getAsString() + ": a perna do macaco no chão");
			}
			assertEquals(t == TipoDeCarro.CACA ? 9 : 0, pernas, t + ": as pernas dos três macacos tripé (o do nariz e os das asas)");
			for (int[] k : t.caixasDoAviao()) {
				for (int i = 0; i < 3; i++) {
					assertTrue(k[i + 3] - k[i] >= 9, t + ": a caixa " + java.util.Arrays.toString(k) + " fina demais");
				}
				for (int i = 0; i < 8; i++) {
					double x = k[(i & 1) == 0 ? 0 : 3];
					double y = k[(i & 2) == 0 ? 1 : 4];
					double z = k[(i & 4) == 0 ? 2 : 5];
					assertTrue(Math.sqrt(x * x + y * y + z * z) <= t.raio + 1e-3, t + ": a caixa " + java.util.Arrays.toString(k) + " fora do raio");
				}
			}
		}
	}

	@Test
	void asCamuflagensTemOsPngsEOsNumerosSaoAcessorios() {
		for (TipoDeCarro t : Militares.TIPOS) {
			for (int k = 1; k <= Pinturas.CAMUFLAGENS; k++) {
				assertTrue(Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2_" + k + ".png")), t + ": a camuflagem " + k);
			}
			assertFalse(Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2_" + (Pinturas.CAMUFLAGENS + 1) + ".png")), t + ": uma variante a mais");
			assertFalse(Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2.png")), t + ": a pintura 2 única (a camuflagem é em variantes)");
			assertTrue(t.bit("numero_a") != 0 && t.bit("numero_b") != 0, t + ": os números pintados");
		}
	}

	/** A cor está perto de uma das cores militares (o tom: até 12% de poeira e ±4 por canal)? */
	private static boolean corMilitar(int cor, int coluna) {
		for (int[] f : Pinturas.MILITAR) {
			for (int i = coluna == 0 ? 0 : 1; i < (coluna == 0 ? 1 : f.length); i++) {
				int d = 0;
				for (int s = 16; s >= 0; s -= 8) {
					d = Math.max(d, Math.abs(((cor >> s) & 255) - ((f[i] >> s) & 255)));
				}
				if (d <= 26) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean tem(TipoDeCarro t, int extras, String nome) {
		int b = t.bit(nome);
		return b != 0 && (extras & b) != 0;
	}

	@Test
	void aPinturaMilitarSegueAsRegras() {
		Map<String, Integer> camuflagens = new HashMap<>();
		for (TipoDeCarro t : Militares.TIPOS) {
			int[] porVariante = new int[Pinturas.CAMUFLAGENS + 1];
			Map<String, Integer> acessorios = new HashMap<>();
			for (int i = 0; i < 3000; i++) {
				long base = 1000 + i / 10;
				Pinturas.Pintura p = Pinturas.militar(t, base, new SplittableRandom(i * 7919L + t.ordinal()));
				int k = TipoDeCarro.variantePintura2(p.extras());
				int e = p.extras() & ((1 << TipoDeCarro.BIT_DA_PINTURA2) - 1);
				assertTrue(k >= 0 && k <= Pinturas.CAMUFLAGENS, t + ": a variante " + k);
				porVariante[k]++;
				assertTrue(corMilitar(p.cor(), 0), String.format(Locale.ROOT, "%s: a cor %06X não é militar", t, p.cor()));
				if (k == 0) {
					assertEquals(p.cor(), p.cor2(), t + ": a pintura lisa tem a cor 2 igual");
				} else {
					assertTrue(corMilitar(p.cor2(), 1), String.format(Locale.ROOT, "%s: a cor 2 %06X não é das manchas", t, p.cor2()));
				}
				for (String[] par : new String[][] {{"para_brisa", "para_brisa_dobrado"}, {"lona", "lona_rasgada"}, {"rotor", "rotor_torto"},
					{"cauda", "cauda_partida"}, {"canopi", "canopi_aberto"}, {"rede", "caixas"}}) {
					assertFalse(tem(t, e, par[0]) && tem(t, e, par[1]), t + ": " + par[0] + " e " + par[1] + " juntos");
				}
				assertFalse(tem(t, e, "capota") && !tem(t, e, "para_brisa"), t + ": a capota sem o para-brisa em pé");
				assertFalse(tem(t, e, "tanque") && !tem(t, e, "trem"), t + ": o tanque sem o trem");
				assertFalse(t == TipoDeCarro.HELICOPTERO && tem(t, e, "numero_b") && !tem(t, e, "cauda"), t + ": o número do cone sem a cauda");
				int numeros = (tem(t, e, "numero_a") ? 1 : 0) + (tem(t, e, "numero_b") ? 1 : 0) + (tem(t, e, "numero_c") ? 1 : 0);
				assertTrue(numeros <= 1, t + ": dois números");
				for (int b = 0; b < t.quantosExtras(); b++) {
					if ((e >> b & 1) != 0) {
						acessorios.merge(t.extra(b), 1, Integer::sum);
					}
				}
			}
			for (int k = 0; k <= Pinturas.CAMUFLAGENS; k++) {
				assertTrue(porVariante[k] > 300, t + ": a variante " + k + " quase nunca sai (" + porVariante[k] + ")");
				camuflagens.merge(t + " k" + k, porVariante[k], Integer::sum);
			}
			System.out.println("[medida] " + t + ": as variantes " + java.util.Arrays.toString(porVariante) + ", os acessórios em 3000 " + acessorios);
		}
		// a mesma base dá quase sempre a mesma família de cor (os veículos dela combinam)
		int iguais = 0;
		int total = 0;
		for (long base = 0; base < 200; base++) {
			int a = Pinturas.militar(TipoDeCarro.JIPE, base, new SplittableRandom(base * 31)).cor();
			int b = Pinturas.militar(TipoDeCarro.CAMINHAO_MILITAR, base, new SplittableRandom(base * 37 + 5)).cor();
			iguais += Math.abs(((a >> 8) & 255) - ((b >> 8) & 255)) < 30 ? 1 : 0;
			total++;
		}
		System.out.println("[medida] a mesma família de cor no jipe e no caminhão da mesma base: " + iguais + " de " + total);
		assertTrue(iguais > total * 0.6, "a base escolhe a cor: " + iguais + " de " + total);
	}

	@Test
	void oMontarDaSempreOMesmoVeiculoNoChaoSemAfundar() {
		Map<String, Integer> contas = new HashMap<>();
		for (TipoDeCarro t : Militares.TIPOS) {
			SplittableRandom r = new SplittableRandom(t.ordinal() * 101L);
			for (int i = 0; i < 240; i++) {
				int grau = i % 3;
				float rumo = (float) (r.nextDouble() * 360);
				double x = 100 + r.nextDouble();
				double z = 200 + r.nextDouble();
				long semente = r.nextLong();
				Carro c = Militares.montar(t, x, z, CHAO, rumo, grau, 77, semente);
				assertEquals(c, Militares.montar(t, x, z, CHAO, rumo, grau, 77, semente), t + ": a mesma conta");
				assertTrue(Pegada.temMeio(c), t + ": sem o bloco do meio (" + c + ")");
				int baixo = Integer.MAX_VALUE;
				for (Pegada.Celula cel : Pegada.celulas(c)) {
					baixo = Math.min(baixo, cel.y());
				}
				assertEquals((int) CHAO, baixo, t + " grau " + grau + " rolagem " + c.rolagem() + ": a célula mais baixa (no chão, nem afundada nem no ar)");
				// o ponto mais baixo do volume encosta no chão
				Postura.Matriz m = Postura.matriz(c);
				double fundo = Double.MAX_VALUE;
				for (double[] k : t.caixas(c.rodas(), c.amassado(), c.extras())) {
					for (int q = 0; q < 8; q++) {
						double[] w = m.noMundo(k[(q & 1) == 0 ? 0 : 3], k[(q & 2) == 0 ? 1 : 4], k[(q & 4) == 0 ? 2 : 5]);
						fundo = Math.min(fundo, w[1]);
					}
				}
				assertEquals(0, fundo, 1e-6, t + " grau " + grau + " rolagem " + c.rolagem() + ": o fundo encosta no chão");
				boolean virado = Math.abs(c.rolagem()) >= 20;
				if (virado) {
					contas.merge(t + " virado", 1, Integer::sum);
					assertEquals(Militares.DESTRUIDO, grau, t + ": só o destruído vira");
					assertFalse(tem(t, c.extras(), "rotor") || tem(t, c.extras(), "rotor_torto"), t + ": deitado com o rotor");
					assertEquals(0, c.extras() & t.extrasDoTeto, t + ": virado com o do teto");
				}
				assertFalse(t == TipoDeCarro.CACA && Math.abs(c.rolagem()) > 0, "o caça não vira (fica de barriga)");
				if (t == TipoDeCarro.CACA && grau == Militares.DESTRUIDO) {
					assertFalse(tem(t, c.extras(), "trem"), "o caça destruído fica de barriga");
				}
				contas.merge(t + " sem rodas", c.rodas() == 2 ? 1 : 0, Integer::sum);
				contas.merge(t + " amassado", Amassado.algum(c.amassado()) ? 1 : 0, Integer::sum);
			}
		}
		System.out.println("[medida] o montar em 240 de cada (80 por grau): " + new java.util.TreeMap<>(contas));
		assertTrue(contas.getOrDefault("JIPE virado", 0) > 5, "o jipe destruído vira às vezes");
		assertTrue(contas.getOrDefault("HELICOPTERO virado", 0) > 5, "o helicóptero destruído deita às vezes");
		assertTrue(contas.getOrDefault("JIPE amassado", 0) > 20, "o jipe amassa");
		assertEquals(0, contas.getOrDefault("CACA amassado", 0), "o caça não amassa");
	}

	@Test
	void naoEhTipoMilitarNaoMonta() {
		boolean erro = false;
		try {
			Militares.montar(TipoDeCarro.HATCH, 0, 0, 0, 0, 0, 0, 0);
		} catch (IllegalArgumentException e) {
			erro = true;
		}
		assertTrue(erro, "o montar recusa o hatch");
	}

	@Test
	void oAviaoDeTransporteEhOTurboeliceComAPinturaMilitar() {
		for (int n = 1; n <= 2; n++) {
			for (int s = 0; s < 6; s++) {
				Militares.Transporte tr = Militares.transporte(n, 300.5, 400.5, CHAO, s * 60, s % 2, 55 + s, 9000 + s);
				Militares.Transporte deNovo = Militares.transporte(n, 300.5, 400.5, CHAO, s * 60, s % 2, 55 + s, 9000 + s);
				assertEquals(tr.secoes(), deNovo.secoes(), "a mesma conta");
				assertFalse(tr.secoes().isEmpty());
				int cor = tr.secoes().get(0).cor();
				assertTrue(corMilitar(cor, 0), String.format(Locale.ROOT, "o transporte na cor %06X", cor));
				int baixo = Integer.MAX_VALUE;
				for (int i = 0; i < tr.secoes().size(); i++) {
					Carro c = tr.secoes().get(i);
					assertTrue(c.tipo().name().startsWith("AVIAO_TR_"), "uma seção do turbo-hélice: " + c.tipo());
					assertEquals(cor, c.cor(), c.tipo() + ": a mesma cor em todo o avião");
					assertEquals(cor, c.cor2(), c.tipo() + ": sem a faixa da companhia");
					assertEquals(0, TipoDeCarro.variantePintura2(c.extras()), c.tipo() + ": a pintura 2 desligada");
					boolean meio = false;
					for (long k : tr.donos().get(i)) {
						meio |= net.minecraft.core.BlockPos.getX(k) == c.mestreX() && net.minecraft.core.BlockPos.getZ(k) == c.mestreZ();
						baixo = Math.min(baixo, net.minecraft.core.BlockPos.getY(k));
					}
					assertTrue(meio || tr.donos().get(i).isEmpty(), c.tipo() + ": a seção sem a coluna do meio entre as células dela");
				}
				assertEquals((int) CHAO, baixo, "o transporte no chão (as rodas)");
			}
		}
	}
}
