package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import javax.imageio.ImageIO;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Os trens e o maquinário do M4A1b (a arte: os modelos e as fichas; o lugar no mundo é outra rodada): as fichas novas batem
 * com os .bbmodel que lab/gera_carros.py escreve (lab/veiculos/locomotiva.py, vagao_*.py...), as rodas ficam em cima dos
 * trilhos (o chão do modelo é o topo do trilho; o meio de cada roda na MEIA_BITOLA do GeometriaDoTrilho, a bitola larga do
 * dono), os truques nos pivôs da ficha, os engates no passo; os tipos novos não aparecem na rua (a Mistura) e os de antes não
 * mudam de lugar no enum. As medidas gerais (o comprimento, a largura, a altura, as formas dos amassados e o recuo da frente
 * batida da locomotiva) o CarrosTest confere para todos os tipos. ⛑ 07/10/2026 (a revisão do M4A1b): os sentidos do Mecanismo
 * na conta do jogo (S·R·S), as rodas nos DOIS trilhos e as faces pintadas que dividiam o mesmo plano (o z-fighting).
 */
class TrensTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	/** Os 15 de antes do M4A1b, na ordem do enum (a Mistura lê o peso pelo ordinal; a ficha guardada, pelo nome). */
	private static final String[] DE_ANTES = {"HATCH", "SEDA", "PICAPE", "VAN", "PICAPE_DUPLA", "POLICIA", "AMBULANCIA", "ONIBUS", "CAMINHAO_BAU",
		"CAMINHAO_TANQUE", "CAMINHAO_ABERTO", "BASCULANTE", "BOMBEIRO", "MOTO", "BICICLETA"};
	/** Os 16 do M4A1b, do M4A1c e do ajuste do M4A1, depois deles (o M4A2 só acrescenta no fim: o plano do M4A2, 8.2). */
	private static final String[] DO_M4A1 = {"LOCOMOTIVA", "VAGAO_FECHADO", "VAGAO_TANQUE", "GONDOLA", "PLATAFORMA", "CONTEINER_20", "CONTEINER_40",
		"TRUQUE", "EMPILHADEIRA", "REACH_STACKER", "AUTO_DE_LINHA", "VAGAO_DO_METRO", "ESCADA_DE_EMBARQUE", "TRATOR_DE_BAGAGEM", "CARRETA_DE_BAGAGEM",
		"PALETEIRA"};

	/** Um elemento do .bbmodel: o nome, o grupo (o mais perto), os grupos de cima e as caixas. */
	private record Elemento(String nome, String grupo, Set<String> pais, float[] de, float[] ate) {
		double meio(int eixo) {
			return (this.de[eixo] + this.ate[eixo]) / 2.0;
		}
	}

	private static JsonObject json(TipoDeCarro t) throws IOException {
		return JsonParser.parseString(Files.readString(MODELOS.resolve(t.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/** Os elementos e a origem de cada grupo (pelo "outliner"). */
	private static List<Elemento> elementos(JsonObject json, Map<String, float[]> origens) {
		Map<String, JsonObject> porUuid = new HashMap<>();
		for (JsonElement e : json.getAsJsonArray("elements")) {
			porUuid.put(e.getAsJsonObject().get("uuid").getAsString(), e.getAsJsonObject());
		}
		List<Elemento> saida = new ArrayList<>();
		for (JsonElement g : json.getAsJsonArray("outliner")) {
			percorrer(g.getAsJsonObject(), new HashSet<>(), porUuid, origens, saida);
		}
		return saida;
	}

	private static void percorrer(JsonObject g, Set<String> pais, Map<String, JsonObject> porUuid, Map<String, float[]> origens, List<Elemento> saida) {
		String nome = g.get("name").getAsString();
		origens.put(nome, numeros(g, "origin"));
		Set<String> estes = new HashSet<>(pais);
		estes.add(nome);
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonPrimitive()) {
				JsonObject el = porUuid.get(f.getAsString());
				saida.add(new Elemento(el.get("name").getAsString(), nome, estes, numeros(el, "from"), numeros(el, "to")));
			} else {
				percorrer(f.getAsJsonObject(), estes, porUuid, origens, saida);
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

	/** Da geometria normal: nem as formas amassadas, nem os acessórios. */
	private static boolean normal(Elemento e) {
		for (String g : e.pais()) {
			if (g.matches(".*__(frente|traseira|teto|lado_e|lado_d)_[1-9]$") || g.startsWith("extra_")) {
				return false;
			}
		}
		return true;
	}

	private static List<TipoDeCarro> novos() {
		List<TipoDeCarro> n = new ArrayList<>();
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!t.categoria.daRua()) {
				n.add(t);
			}
		}
		return n;
	}

	@Test
	void osDeAntesFicamNoLugarEOsNovosVemDepois() {
		TipoDeCarro[] todos = TipoDeCarro.values();
		for (int i = 0; i < DE_ANTES.length; i++) {
			assertEquals(DE_ANTES[i], todos[i].name(), "o " + i + "º do enum");
			assertTrue(todos[i].categoria.daRua(), todos[i] + ": é da rua");
		}
		// os 11 do M4A1b, o vagão do metrô do M4A1c e os 4 veículos de serviço do ajuste do M4A1 (07/10/2026: a escada, o trator e
		// a carreta de bagagem, a paleteira), nessa ordem, logo depois; ⛑ 08/10/2026 (M4A2a; a crítica do M4A2, 1): depois dos 31
		// de antes, só as seções de avião (AVIAO) e as peças soltas (PECA, a parte e2), no fim
		for (int i = 0; i < DO_M4A1.length; i++) {
			assertEquals(DO_M4A1[i], todos[DE_ANTES.length + i].name(), "o " + (DE_ANTES.length + i) + "º do enum");
		}
		int deAntes = DE_ANTES.length + DO_M4A1.length;
		assertEquals(31, deAntes, "os 31 de antes do M4A2");
		for (int i = DE_ANTES.length; i < todos.length; i++) {
			assertFalse(todos[i].categoria.daRua(), todos[i] + ": não é da rua");
		}
		// ⛑ 15/10/2026 (M4A4): depois dos aviões e das peças, os MILITARES (Categoria.MILITAR), no fim do enum; ⛑ 17/10/2026 (a atualização de
		// variação; a crítica do plano, ponto 2): depois do CACA, só os tipos da atualização de variação, na ordem do plano §9.2
		boolean militares = false;
		int fim = TipoDeCarro.CACA.ordinal() + 1;
		// ⛑ 18/10/2026 (a decoração parte 3, a frente 1C): depois do CACA, só os tipos da variação e os da parte 3, nesta ordem
		assertEquals(MilitaresTest.depoisDoCaca(), List.of(todos).subList(fim, todos.length), "depois do CACA, só os da variação e os da parte 3");
		for (int i = deAntes; i < fim; i++) {
			TipoDeCarro.Categoria c = todos[i].categoria;
			militares |= c == TipoDeCarro.Categoria.MILITAR;
			if (militares) {
				assertEquals(TipoDeCarro.Categoria.MILITAR, c, todos[i] + ": depois do primeiro militar, só militares");
			} else {
				assertTrue(c == TipoDeCarro.Categoria.AVIAO || c == TipoDeCarro.Categoria.PECA, todos[i] + ": depois dos 31, só avião ou peça");
			}
		}
		for (int i = 0; i < deAntes; i++) {
			assertFalse(todos[i].aviao(), todos[i] + ": um avião antes do fim");
		}
		// o alcance: o do ônibus era 7; o da locomotiva (19 x 2,9 blocos) dá 11; o da rua (a margem da Frota e do Estacionar)
		// continua o do ônibus
		assertEquals(11, TipoDeCarro.ALCANCE, "o alcance");
		assertEquals(7, TipoDeCarro.ALCANCE_DA_RUA, "o alcance dos tipos da rua");
	}

	@Test
	void osTiposNovosNaoAparecemNaRua() {
		for (Mistura.Lugar l : Mistura.Lugar.values()) {
			for (TipoDeCarro t : novos()) {
				assertEquals(0, Mistura.peso(t, l), t + " em " + l);
			}
			for (int i = 0; i <= 1000; i++) {
				assertTrue(Mistura.sortear(l, i / 1000.0 * 0.999999).categoria.daRua(), "o sorteio de " + l);
			}
		}
	}

	@Test
	void asRodasFicamEmCimaDosTrilhosEOsTruquesNosPivosDaFicha() throws IOException {
		double bitola = GeometriaDoTrilho.MEIA_BITOLA;
		assertEquals(bitola, TipoDeCarro.MEIA_BITOLA, 0.0, "a bitola do Carros é a das Ruínas");
		int deTrilho = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (!t.deTrilho()) {
				continue;
			}
			deTrilho++;
			Map<String, float[]> origens = new HashMap<>();
			List<Elemento> els = elementos(json(t), origens);
			List<Elemento> rodas = new ArrayList<>();
			for (Elemento e : els) {
				if (normal(e) && e.nome().matches("(truque_\\d_)?roda_[ed]\\d") && !e.grupo().equals("aros")) {
					rodas.add(e);
				}
			}
			assertTrue(rodas.size() >= (t.categoria == TipoDeCarro.Categoria.TREM ? 8 : 4), t + ": as rodas (" + rodas.size() + ")");
			// cada eixo tem uma roda em cada trilho (o +12 e o -12: o Math.abs de baixo deixaria passar todas num trilho só)
			Map<String, Integer> lados = new HashMap<>();
			for (Elemento r : rodas) {
				String eixo = (r.pais().contains("truque_1") ? "truque_1 " : "truque_0 ") + Math.round(r.meio(2) * 16.0);
				lados.merge(eixo, r.meio(0) > 0 ? 2 : 1, (a, b) -> a | b);
			}
			for (Map.Entry<String, Integer> e : lados.entrySet()) {
				assertEquals(3, e.getValue(), t + " " + e.getKey() + ": o eixo sem a roda de um dos trilhos");
			}
			Set<Long> eixos = new HashSet<>();
			for (Elemento r : rodas) {
				// o pé da roda no topo do trilho (y = 0), o meio dela no eixo do trilho, a largura do boleto, o raio da ficha
				assertEquals(0, r.de()[1], 1e-4, t + " " + r.nome() + ": o pé da roda");
				assertEquals(bitola, Math.abs(r.meio(0)), 1e-4, t + " " + r.nome() + ": o meio da roda na bitola");
				assertEquals(GeometriaDoTrilho.TRILHO_LARGO, r.ate()[0] - r.de()[0], 1e-4, t + " " + r.nome() + ": a largura da roda");
				assertEquals(t.raioDaRoda * 2, r.ate()[1] - r.de()[1], 1e-4, t + " " + r.nome() + ": o raio da roda");
				eixos.add(Math.round(r.meio(2) * 16.0));
			}
			float[] t0 = origens.get("truque_0");
			float[] t1 = origens.get("truque_1");
			if (t0 != null) {
				// os dois truques nos pivôs da ficha (o da frente em -z) e as rodas de cada um dentro dele
				assertNotNull(t1, t + ": o truque de trás");
				assertEquals(-t.truque, t0[2], 1e-4, t + ": o pivô do truque da frente");
				assertEquals(t.truque, t1[2], 1e-4, t + ": o pivô do truque de trás");
				Set<Long> doTruque = new HashSet<>();
				for (Elemento r : rodas) {
					String k = r.pais().contains("truque_0") ? "truque_0" : "truque_1";
					assertTrue(r.pais().contains(k), t + " " + r.nome() + ": a roda fora dos truques");
					assertTrue(Math.abs(r.meio(2) - origens.get(k)[2]) < 40, t + " " + r.nome() + ": a roda longe do pivô do truque");
					doTruque.add((long) Math.round(r.meio(2) - origens.get(k)[2]));
				}
				// os eixos de cada truque são os que a conta apoia no trilho (Trens.eixosDoTruque: a via contínua)
				Set<Long> daConta = new HashSet<>();
				for (double e : Trens.eixosDoTruque(t)) {
					daConta.add(Math.round(e));
				}
				assertEquals(daConta, doTruque, t + ": os eixos do truque do modelo e os da conta");
			} else {
				// o auto de linha: os dois rodeiros na meia distância da ficha (o rodeiro é o pivô: Trens.eixosDoTruque)
				assertEquals(2, eixos.size(), t + ": os rodeiros");
				assertEquals(1, Trens.eixosDoTruque(t).length, t + ": o rodeiro sem truque");
				for (Elemento r : rodas) {
					assertEquals(t.truque, Math.abs(r.meio(2)), 1e-4, t + " " + r.nome() + ": o rodeiro");
				}
			}
			// o passo: as cabeças dos engates a meio passo do meio (o auto de linha, sem engate, tem o passo do comprimento)
			double frente = Double.MAX_VALUE;
			double tras = -Double.MAX_VALUE;
			boolean temEngate = false;
			for (Elemento e : els) {
				if (e.pais().contains("engates")) {
					temEngate = true;
					frente = Math.min(frente, e.de()[2]);
					tras = Math.max(tras, e.ate()[2]);
				}
			}
			if (temEngate) {
				assertEquals(-t.passo / 2.0, frente, 1e-4, t + ": o engate da frente");
				assertEquals(t.passo / 2.0, tras, 1e-4, t + ": o engate de trás");
				assertEquals(t.comprimento + 16, t.passo, t + ": o passo é o corpo + 16 (as cabeças se tocam a 8 px de cada cabeceira)");
			} else {
				assertEquals(t.comprimento, t.passo, t + ": o passo sem engate");
			}
			// sem os truques (rodas 2), o veículo desce até o que fica mais baixo do corpo: o semRodas da ficha
			double fundo = Double.MAX_VALUE;
			for (Elemento e : els) {
				boolean doCorpo = normal(e) && !e.pais().contains("engates") && !e.pais().contains("truque_0") && !e.pais().contains("truque_1")
						&& !e.pais().contains("rodas") && !e.pais().contains("aros");
				if (doCorpo && e.ate()[1] > e.de()[1]) {
					fundo = Math.min(fundo, e.de()[1]);
				}
			}
			assertEquals(t.semRodas, fundo, 1e-4, t + ": o fundo sem os truques");
		}
		// ⛑ 13/11/2026 (a 2ª parte da 4C, a seção H): mais o auto de linha do metrô (o rodeiro, como o da ferrovia)
		assertEquals(8, deTrilho, "os de trilho: a locomotiva, os quatro vagões, o auto de linha, o vagão do metrô e o auto de linha do metrô");
	}

	@Test
	void osAmassadosDeTremSaoOsDoEstudo() {
		// os trens só amassam nos lados (leve, pesada na frente e atrás, raspada) e no teto leve; a frente, só a locomotiva (leve
		// e batida); a plataforma, o truque e as máquinas, nada (o estudo dos trens, 3.3; o CarrosTest confere no modelo)
		for (TipoDeCarro t : novos()) {
			// as seções de avião (M4A2a): as formas pelo papel (AmassadoDoAviao); o AvioesBaseTest confere. Os militares (M4A4) amassam
			// como os carros e os caminhões: o MilitaresTest confere
			// ⛑ 17/10/2026 (a atualização de variação): o caminhão de lixo (MAQUINA) amassa como os caminhões (a frente reta): o CarrosTest confere
			// ⛑ 30/10/2026 (a frente 2C): os carros do teto cortado amassam a frente como o carro da rua de que vieram (a batida do resgate): o
			// CarrosTest confere
			if (t.aviao() || t.militar() || MilitaresTest.DA_VARIACAO_NO_FIM.contains(t) || CORTADOS.containsKey(t)) {
				continue;
			}
			for (Amassado.Zona z : Amassado.Zona.values()) {
				for (int f = 1; f < Amassado.formas(z); f++) {
					boolean pode = switch (z) {
						case FRENTE -> t == TipoDeCarro.LOCOMOTIVA && f <= Amassado.PAREDE;
						case TRASEIRA -> false;
						case TETO -> f == Amassado.LEVE;
						case LADO_E, LADO_D -> f <= Amassado.RASPADA;
					};
					if (t.temForma(z, f)) {
						assertTrue(pode, t + ": a forma " + f + " na zona " + z);
					}
				}
			}
		}
		assertTrue(TipoDeCarro.LOCOMOTIVA.temForma(Amassado.Zona.FRENTE, Amassado.PAREDE), "a locomotiva de frente batida");
		assertTrue(TipoDeCarro.VAGAO_FECHADO.temForma(Amassado.Zona.LADO_E, Amassado.PESADA_TRAS), "o vagão fechado amassado atrás");
		assertFalse(TipoDeCarro.PLATAFORMA.temForma(Amassado.Zona.LADO_E, Amassado.LEVE), "a plataforma não amassa");
	}

	@Test
	void oQueNaoTemVidroTemUmDetalheSo() throws IOException {
		// a memória da placa de vídeo (o orçamento do M4A1b): o tipo sem vidro tem um PNG de detalhes só (o jogo usa o do vidro
		// inteiro nos três: ModelosDosCarros); o com vidro, os três
		for (TipoDeCarro t : novos()) {
			// as seções de avião (M4A2a): um PNG de detalhes só, o vidro nos grupos vidro_inteiro e vidro_trincado (o AvioesBaseTest)
			if (t.aviao()) {
				continue;
			}
			boolean temVidro = false;
			for (JsonElement e : json(t).getAsJsonArray("elements")) {
				temVidro |= e.getAsJsonObject().get("name").getAsString().matches(".*(vidro|brisa|janela).*");
			}
			assertTrue(Files.exists(TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png")), t + ": os detalhes");
			assertEquals(temVidro, Files.exists(TEXTURAS.resolve(t.nome() + "_detalhes_trincado.png")), t + ": o detalhe do vidro trincado");
			assertEquals(temVidro, Files.exists(TEXTURAS.resolve(t.nome() + "_detalhes_sem.png")), t + ": o detalhe sem o vidro");
		}
	}

	@Test
	void todoPedacoFicaNoAlcanceDoBlocoDoMeio() {
		// a busca do bloco do meio (ParteDoCarro.acharMestre) olha até o ALCANCE: todo pedaço de todo tipo, em todo rumo, de
		// rodas e virado, fica nele; os da rua, no ALCANCE_DA_RUA (a margem da Frota e do Estacionar)
		for (TipoDeCarro t : TipoDeCarro.values()) {
			int a = t.categoria.daRua() ? TipoDeCarro.ALCANCE_DA_RUA : TipoDeCarro.ALCANCE;
			for (float rumo = 0; rumo < 360; rumo += 15) {
				for (float rolagem : new float[] {0, 90, 180}) {
					Carro c = new Carro(t, 100.5, 200.5, 70, rumo, 0, rolagem, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						assertTrue(Math.abs(cel.x() - c.mestreX()) <= a && Math.abs(cel.z() - c.mestreZ()) <= a,
								t + " rumo " + rumo + ": o pedaço " + cel + " fora do alcance");
					}
				}
			}
		}
	}

	@Test
	void asPinturasDaFerrovia() {
		// a companhia da locomotiva é a da linha: todas as locomotivas da mesma linha com o mesmo esquema (cada uma no seu tom)
		SplittableRandom r = new SplittableRandom(7);
		int[] porCompanhia = new int[Pinturas.COMPANHIAS.length];
		for (int i = 0; i < 600; i++) {
			long linha = r.nextLong();
			int c = Pinturas.companhia(linha);
			porCompanhia[c]++;
			for (int k = 0; k < 3; k++) {
				Pinturas.Pintura p = Pinturas.daFerrovia(TipoDeCarro.LOCOMOTIVA, linha, new SplittableRandom(r.nextLong()));
				assertTrue(perto(p.cor(), Pinturas.COMPANHIAS[c][0]) && perto(p.cor2(), Pinturas.COMPANHIAS[c][1]), "a locomotiva da linha");
			}
		}
		for (int n : porCompanhia) {
			assertTrue(n > 50, "cada companhia aparece: " + java.util.Arrays.toString(porCompanhia));
		}
		// a carga da gôndola: o minério ou a sucata, nunca os dois (minério 40%, sucata 15%, vazia 45%)
		int minerio = 0;
		int sucata = 0;
		for (int i = 0; i < 4000; i++) {
			int e = Pinturas.daFerrovia(TipoDeCarro.GONDOLA, 0, new SplittableRandom(i)).extras();
			boolean m = (e & TipoDeCarro.GONDOLA.bit("minerio")) != 0;
			boolean s = (e & TipoDeCarro.GONDOLA.bit("sucata")) != 0;
			assertFalse(m && s, "a gôndola com as duas cargas");
			minerio += m ? 1 : 0;
			sucata += s ? 1 : 0;
		}
		assertEquals(0.40, minerio / 4000.0, 0.03, "a gôndola com minério");
		assertEquals(0.15, sucata / 4000.0, 0.03, "a gôndola com sucata");
		// a ferrugem dos trens: pouca 15%, média 45%, muita 40%
		int[] graus = new int[4];
		SplittableRandom q = new SplittableRandom(11);
		for (int i = 0; i < 10000; i++) {
			graus[Pinturas.ferrugemDaFerrovia(q)]++;
		}
		assertEquals(0, graus[0], "o trem sempre enferrujado");
		assertEquals(0.40, graus[3] / 10000.0, 0.02, "muita ferrugem");
	}

	/** A cor no tom da base (±4 por canal e até 12% de poeira: Pinturas.tom). */
	private static boolean perto(int cor, int base) {
		for (int k = 16; k >= 0; k -= 8) {
			if (Math.abs(((cor >> k) & 255) - ((base >> k) & 255)) > 30) {
				return false;
			}
		}
		return true;
	}

	@Test
	void oMecanismoFicaNosLimites() {
		assertTrue(Mecanismo.REPOUSO.repouso());
		Mecanismo m = new Mecanismo(90, -90, 7, 2, 99, -5, 45, -45);
		assertEquals(Mecanismo.INCLINA_MAXIMA, m.inclina(0), 0);
		assertEquals(-Mecanismo.INCLINA_MAXIMA, m.inclina(1), 0);
		assertEquals(Mecanismo.GIRO_MAXIMO, m.giro(0), 0);
		assertEquals(-Mecanismo.GIRO_MAXIMO, m.giro(1), 0);
		assertTrue(m.solto(0) && m.solto(1));
		assertEquals(1, m.corrida(), 0);
		assertEquals(Mecanismo.GARFO_MAXIMO, m.garfo(), 0);
		assertEquals(0, m.lanca(), 0);
		assertFalse(m.repouso());
	}

	// ------------------------------------------------------------------ os sentidos do Mecanismo, na conta do jogo

	/** A rotação de cada grupo do .bbmodel (graus, no espaço do gerador, como o Blockbench guarda; [0, 0, 0] sem ela). */
	private static Map<String, float[]> rotacoes(JsonObject json) {
		Map<String, float[]> r = new HashMap<>();
		for (JsonElement g : json.getAsJsonArray("outliner")) {
			rotacoesDe(g.getAsJsonObject(), r);
		}
		return r;
	}

	private static void rotacoesDe(JsonObject g, Map<String, float[]> r) {
		r.put(g.get("name").getAsString(), g.has("rotation") ? numeros(g, "rotation") : new float[3]);
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonObject()) {
				rotacoesDe(f.getAsJsonObject(), r);
			}
		}
	}

	/**
	 * Onde o ponto 'p' (no espaço do gerador) vai parar quando a parte de pivô 'pivo' fica com o xRot, o yRot e o zRot (os do
	 * modelo, radianos): a conta do ModelPart.translateAndRotate (o Quaternionf.rotationZYX) no modelo, que tem o X e o Y
	 * trocados de sinal (ModeloDoCarro): p' = pivô + S·R·S·(p - pivô), S = diag(-1, -1, 1).
	 */
	private static float[] noJogo(float[] p, float[] pivo, float xRot, float yRot, float zRot) {
		Vector3f v = new Vector3f(-(p[0] - pivo[0]), -(p[1] - pivo[1]), p[2] - pivo[2]);
		new Quaternionf().rotationZYX(zRot, yRot, xRot).transform(v);
		return new float[] {pivo[0] - v.x, pivo[1] - v.y, pivo[2] + v.z};
	}

	@Test
	void osSentidosDoMecanismoNaContaDoJogo() throws IOException {
		// ⛑ 07/10/2026 (a revisão do M4A1b; a crítica do M4A1, 3.9: cada sentido num lugar só, com o teste dos cantos): o
		// Mecanismo diz para onde vai cada número; aqui, a conta do jogo, com as partes do arquivo e os sinais do CarroRenderer.
		// 1. o giro +20 do truque da frente: as rodas da frente dele vão para a direita do veículo (+x), as de trás para a
		// esquerda (o sentido horário, visto de cima)
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.LOCOMOTIVA, TipoDeCarro.VAGAO_FECHADO}) {
			Map<String, float[]> origens = new HashMap<>();
			List<Elemento> els = elementos(json(t), origens);
			float[] pivo = origens.get("truque_0");
			float giro = (float) Math.toRadians(20);
			int frente = 0;
			int tras = 0;
			for (Elemento e : els) {
				if (!e.pais().contains("truque_0") || !e.nome().matches("truque_0_roda_[ed]\\d")) {
					continue;
				}
				float[] meio = {(float) e.meio(0), (float) e.meio(1), (float) e.meio(2)};
				float[] depois = noJogo(meio, pivo, 0, giro, 0);
				double dx = meio[0] - pivo[0];
				double dz = meio[2] - pivo[2];
				// a roda a (dx, dz) do pivô vai para (cos·dx - sen·dz, sen·dx + cos·dz): a da frente (dz < 0) para +x
				assertEquals(Math.cos(giro) * dx - Math.sin(giro) * dz, depois[0] - pivo[0], 1e-3, t + " " + e.nome() + ": o x da roda girada");
				assertEquals(Math.sin(giro) * dx + Math.cos(giro) * dz, depois[2] - pivo[2], 1e-3, t + " " + e.nome() + ": o z da roda girada");
				assertEquals(meio[1], depois[1], 1e-3, t + " " + e.nome() + ": a roda continua no trilho");
				if (dz < -1) {
					frente++;
					assertTrue(depois[0] > meio[0], t + " " + e.nome() + ": a roda da frente do truque vai para a direita");
				} else if (dz > 1) {
					tras++;
					assertTrue(depois[0] < meio[0], t + " " + e.nome() + ": a roda de trás do truque vai para a esquerda");
				}
			}
			assertTrue(frente >= 2 && tras >= 2, t + ": as rodas do truque da frente (" + frente + ", " + tras + ")");
			// a ponta da frente do truque (no eixo dele, 10 px à frente do pivô) vai para a direita
			float[] ponta = noJogo(new float[] {pivo[0], pivo[1], pivo[2] - 10}, pivo, 0, giro, 0);
			assertEquals(10 * Math.sin(giro), ponta[0] - pivo[0], 1e-3, t + ": a ponta da frente do truque com o giro +20");
		}
		// 1b. a inclinação +10 do truque (a via contínua, 07/10/2026) com o giro +15: a conta do jogo (xRot = -inclinação, como o
		// CarroRenderer põe) leva cada roda para onde o Trens.giraNoTruque diz, e as rodas da frente do truque sobem
		for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.LOCOMOTIVA, TipoDeCarro.VAGAO_FECHADO, TipoDeCarro.VAGAO_DO_METRO}) {
			Map<String, float[]> origens = new HashMap<>();
			List<Elemento> els = elementos(json(t), origens);
			float[] pivo = origens.get("truque_0");
			assertEquals(t.raioDaRoda, pivo[1], 1e-4, t + ": o pivô do truque na altura do eixo (o Trens.noTruque conta com isso)");
			Mecanismo m = new Mecanismo(15, 0, 0, 1, 0, 0, 10, 0);
			int sobem = 0;
			for (Elemento e : els) {
				if (!e.pais().contains("truque_0") || !e.nome().matches("truque_0_roda_[ed]\\d")) {
					continue;
				}
				float[] meio = {(float) e.meio(0), (float) e.meio(1), (float) e.meio(2)};
				float[] jogo = noJogo(meio, pivo, (float) -Math.toRadians(m.inclina(0)), (float) Math.toRadians(m.giro(0)), 0);
				double[] conta = Trens.giraNoTruque(m, 0, meio[0] - pivo[0], meio[1] - pivo[1], meio[2] - pivo[2]);
				for (int i = 0; i < 3; i++) {
					assertEquals(conta[i], jogo[i] - pivo[i], 1e-3, t + " " + e.nome() + ": a roda inclinada, a coordenada " + i);
				}
				if (meio[2] - pivo[2] < -1) {
					assertTrue(jogo[1] > meio[1], t + " " + e.nome() + ": a roda da frente do truque inclinado sobe");
					sobem++;
				}
			}
			assertTrue(sobem >= 2, t + ": as rodas da frente do truque inclinado");
		}
		// 2. a lança a 30 graus (e no máximo): a ponta (a garra) sobe e continua na frente; a garra, filha da lança, gira o
		// contrário e fica de nível (o xRot do modelo: o do arquivo com o sinal trocado, menos a lança na lança, mais a lança na
		// garra)
		JsonObject json = json(TipoDeCarro.REACH_STACKER);
		Map<String, float[]> origens = new HashMap<>();
		List<Elemento> els = elementos(json, origens);
		Map<String, float[]> rot = rotacoes(json);
		float[] pivoLanca = origens.get("lanca");
		float[] pivoGarra = origens.get("spreader");
		assertNotNull(pivoLanca, "a lança");
		assertNotNull(pivoGarra, "a garra");
		for (float lanca : new float[] {0, 30, Mecanismo.LANCA_MAXIMA}) {
			float sobe = (float) Math.toRadians(lanca);
			float xLanca = (float) Math.toRadians(-rot.get("lanca")[0]) - sobe;
			float xGarra = (float) Math.toRadians(-rot.get("spreader")[0]) + sobe;
			double yMin = Double.MAX_VALUE;
			double yMax = -Double.MAX_VALUE;
			double ponta = Double.MAX_VALUE;
			double alturaDaPonta = 0;
			int cantos = 0;
			for (Elemento e : els) {
				if (!e.pais().contains("spreader") || !e.nome().equals("spreader_viga")) {
					continue;
				}
				// os quatro cantos de baixo da viga da garra
				for (float x : new float[] {e.de()[0], e.ate()[0]}) {
					for (float z : new float[] {e.de()[2], e.ate()[2]}) {
						float[] p = noJogo(noJogo(new float[] {x, e.de()[1], z}, pivoGarra, xGarra, 0, 0), pivoLanca, xLanca, 0, 0);
						cantos++;
						yMin = Math.min(yMin, p[1]);
						yMax = Math.max(yMax, p[1]);
						if (p[2] < ponta) {
							ponta = p[2];
							alturaDaPonta = p[1];
						}
					}
				}
			}
			assertEquals(4, cantos, "os cantos da viga da garra");
			assertTrue(yMax - yMin < 1e-3, "a garra de nível com a lança a " + lanca + " graus (" + yMin + " a " + yMax + ")");
			assertTrue(ponta < -TipoDeCarro.REACH_STACKER.comprimento / 2.0, "a garra na frente do chassi com a lança a " + lanca);
			if (lanca == 0) {
				assertTrue(alturaDaPonta < pivoLanca[1], "a lança abaixada: a garra embaixo do pivô");
			} else {
				assertTrue(alturaDaPonta > pivoLanca[1], "a lança a " + lanca + " graus: a garra acima do pivô (" + alturaDaPonta + ")");
			}
		}
	}

	// ------------------------------------------------------------------ as faces que dividem o mesmo plano

	/** As camadas de textura do tipo (a pintura, a 2, os detalhes, a ferrugem): os PNG que existem. */
	private static List<BufferedImage> camadas(TipoDeCarro t) throws IOException {
		List<BufferedImage> c = new ArrayList<>();
		for (String n : new String[] {"pintura", "pintura2", "detalhes_inteiro", "detalhes_trincado", "detalhes_sem", "ferrugem_1", "ferrugem_2",
				"ferrugem_3"}) {
			Path p = TEXTURAS.resolve(t.nome() + "_" + n + ".png");
			if (Files.exists(p)) {
				c.add(ImageIO.read(p.toFile()));
			}
		}
		// as variantes da pintura 2 dos aviões (M4A2a: <tipo>_pintura2_<k>.png). A variante em meia resolução (M4A2d, o jato largo: a
		// crítica do M4A2, 3) fica de fora: ela só pinta onde a pintura (já na lista) é opaca, e a tabela das faces pintadas não muda
		for (int k = 1; k <= 15; k++) {
			Path p = TEXTURAS.resolve(t.nome() + "_pintura2_" + k + ".png");
			if (Files.exists(p)) {
				BufferedImage v = ImageIO.read(p.toFile());
				if (c.isEmpty() || v.getWidth() == c.get(0).getWidth() && v.getHeight() == c.get(0).getHeight()) {
					c.add(v);
				}
			}
		}
		return c;
	}

	/** Os grupos de cada elemento (pelo uuid), do mais de fora para o mais de dentro. */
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

	/** O prefixo da cópia embutida de um tipo da rua (cm_ e ct_, a moto da caçamba; tb_ e tbb_, a bicicleta do teto), ou "". */
	private static String copia(String dono) {
		for (String prefixo : new String[] {"cm_", "ct_", "tb_", "tbb_"}) {
			if (dono.startsWith(prefixo)) {
				return prefixo;
			}
		}
		return "";
	}

	/** O grupo do acessório é um dos da atualização de variação (TipoDeCarro.ACESSORIOS_DA_VARIACAO)? */
	private static boolean daVariacao(String extra) {
		return extra.startsWith("extra_") && TipoDeCarro.ACESSORIOS_DA_VARIACAO.contains(extra.substring(6));
	}

	/** Uma face pintada: de quem é, o acessório (ou ""), se é de um plano, o eixo, o sentido e o retângulo nos outros dois. */
	private record Face(String dono, String extra, boolean plano, int eixo, int sentido, double[] ret) {
	}

	/**
	 * ⛑ 30/10/2026 (a decoração parte 3, a frente 2C): os carros do teto cortado (o resgate na rodovia, o pátio da delegacia, o treino do
	 * quartel) e o carro da rua de que cada um veio (lab/veiculos/_sem_teto.py: o desenho dele, sem o teto, as colunas e as portas).
	 */
	// ⛑ 31/10/2026 (a frente 3C): o carro-forte tem a cabine do caminhão baú (lab/veiculos/_caminhao.py) e a bicicleta de peças é a de hoje:
	// as brigas da cabine e as da bicicleta (o aro no pneu) são delas
	// ⛑ 06/11/2026 (a frente 4C): a bicicleta infantil tem as rodas da bicicleta de hoje (lab/veiculos/_duas_rodas.py, roda: o aro no plano do
	// pneu, que só aparece sem ele); os outros tipos novos da 4C não têm briga nenhuma (os de desenho emprestado, o auto-resgate da cabine do
	// caminhão e a picape de comando da picape dupla, foram acertados no próprio modelo)
	private static final Map<TipoDeCarro, TipoDeCarro> CORTADOS = Map.of(TipoDeCarro.HATCH_SEM_TETO, TipoDeCarro.HATCH, TipoDeCarro.SEDA_SEM_TETO,
			TipoDeCarro.SEDA, TipoDeCarro.CARRO_FORTE, TipoDeCarro.CAMINHAO_BAU, TipoDeCarro.BICICLETA_DEPENADA, TipoDeCarro.BICICLETA,
			TipoDeCarro.BICICLETA_INFANTIL, TipoDeCarro.BICICLETA);

	/** As brigas de um tipo: a contagem das faces pintadas, cada briga por extenso e o par dela (os nomes sem a zona do amassado, e o eixo). */
	private record Brigas(int pintadas, List<String> textos, List<String> pares) {
	}

	/** O nome da peça sem o sufixo da zona do amassado (lataria_p4__traseira_0_2 vira lataria_p4): o mesmo no original e no cortado. */
	private static String semZona(String nome) {
		return nome.replaceAll("__(frente|traseira|teto|lado_e|lado_d)_\\d+_\\d+$", "");
	}

	/**
	 * As faces pintadas de peças diferentes no mesmo plano (ver o teste de baixo). Com 'daRuaTambem', também as brigas da geometria de antes
	 * dos tipos da rua (as que o teste deixa de fora: ⛑ 30/10/2026, para comparar o carro do teto cortado com o original).
	 */
	private static Brigas brigas(TipoDeCarro t, boolean daRuaTambem) throws IOException {
		String[] nomesFace = {"west", "east", "down", "up", "north", "south"};
		JsonObject json = json(t);
		List<BufferedImage> camadas = camadas(t);
		JsonObject res = json.getAsJsonObject("resolution");
		int w = res.get("width").getAsInt();
		int h = res.get("height").getAsInt();
		// a soma das áreas (a "summed-area table") dos pixels com tinta em alguma camada
		int[][] tinta = new int[h + 1][w + 1];
		for (BufferedImage img : camadas) {
			assertEquals(w, img.getWidth(), t + ": a largura da textura");
			assertEquals(h, img.getHeight(), t + ": a altura da textura");
		}
		for (int y = 0; y < h; y++) {
			for (int x = 0; x < w; x++) {
				int a = 0;
				for (BufferedImage img : camadas) {
					a |= (img.getRGB(x, y) >>> 24) != 0 ? 1 : 0;
				}
				tinta[y + 1][x + 1] = a + tinta[y][x + 1] + tinta[y + 1][x] - tinta[y][x];
			}
		}
		Map<String, List<JsonObject>> cadeia = new HashMap<>();
		cadeias(json.getAsJsonArray("outliner").get(0).getAsJsonObject(), List.of(), cadeia);
		Map<String, List<Face>> planos = new HashMap<>();
		int pintadas = 0;
		for (JsonElement e : json.getAsJsonArray("elements")) {
			JsonObject el = e.getAsJsonObject();
			String uuid = el.get("uuid").getAsString();
			String extra = "";
			StringBuilder girados = new StringBuilder();
			boolean escondido = false;
			for (JsonObject g : cadeia.getOrDefault(uuid, List.of())) {
				String nome = g.get("name").getAsString();
				escondido |= nome.matches(".*__(frente|traseira|teto|lado_e|lado_d)_[1-9]$");
				// o vidro inteiro e o trincado do avião (M4A2a: grupos que nunca aparecem juntos, como dois acessórios)
				if (nome.startsWith("extra_") || nome.equals("vidro_inteiro") || nome.equals("vidro_trincado")) {
					extra = nome;
				}
				if (g.has("rotation")) {
					float[] r = numeros(g, "rotation");
					if (r[0] != 0 || r[1] != 0 || r[2] != 0) {
						girados.append(nome).append('/');
					}
				}
			}
			if (escondido) {
				continue;
			}
			if (el.has("rotation")) {
				float[] r = numeros(el, "rotation");
				if (r[0] != 0 || r[1] != 0 || r[2] != 0) {
					girados.append(uuid);
				}
			}
			float[] de = numeros(el, "from");
			float[] ate = numeros(el, "to");
			for (int f = 0; f < 6; f++) {
				int eixo = f / 2;
				int sentido = f % 2 == 0 ? -1 : 1;
				int a = (eixo + 1) % 3;
				int b = (eixo + 2) % 3;
				double[] ret = {Math.min(de[a], ate[a]), Math.max(de[a], ate[a]), Math.min(de[b], ate[b]), Math.max(de[b], ate[b])};
				if (ret[1] - ret[0] < 1e-6 || ret[3] - ret[2] < 1e-6) {
					continue;
				}
				// a face com "texture": null não se monta (M4A2a: ModeloDoCarro.faces; os aviões): não briga com nada
				JsonObject face = el.getAsJsonObject("faces").getAsJsonObject(nomesFace[f]);
				if (face.has("texture") && face.get("texture").isJsonNull()) {
					continue;
				}
				// pintada? algum pixel com tinta na região de UV da face
				JsonArray uv = face.getAsJsonArray("uv");
				int u0 = Math.max(0, (int) Math.floor(Math.min(uv.get(0).getAsFloat(), uv.get(2).getAsFloat())));
				int u1 = Math.min(w, (int) Math.ceil(Math.max(uv.get(0).getAsFloat(), uv.get(2).getAsFloat())));
				int v0 = Math.max(0, (int) Math.floor(Math.min(uv.get(1).getAsFloat(), uv.get(3).getAsFloat())));
				int v1 = Math.min(h, (int) Math.ceil(Math.max(uv.get(1).getAsFloat(), uv.get(3).getAsFloat())));
				if (u1 <= u0 || v1 <= v0 || tinta[v1][u1] - tinta[v0][u1] - tinta[v1][u0] + tinta[v0][u0] == 0) {
					continue;
				}
				pintadas++;
				double coord = sentido > 0 ? Math.max(de[eixo], ate[eixo]) : Math.min(de[eixo], ate[eixo]);
				boolean plano = Math.abs(ate[eixo] - de[eixo]) < 1e-6;
				String chave = eixo + " " + Math.round(coord * 1000) + " " + girados;
				planos.computeIfAbsent(chave, k -> new ArrayList<>()).add(new Face(el.get("name").getAsString(), extra, plano, eixo, sentido, ret));
			}
		}
		List<String> textos = new ArrayList<>();
		List<String> pares = new ArrayList<>();
		for (List<Face> faces : planos.values()) {
			for (int i = 0; i < faces.size(); i++) {
				for (int j = i + 1; j < faces.size(); j++) {
					Face p = faces.get(i);
					Face q = faces.get(j);
					if (p.dono().equals(q.dono()) || !p.extra().isEmpty() && !q.extra().isEmpty() && !p.extra().equals(q.extra())
							|| !p.plano() && !q.plano() && p.sentido() != q.sentido()) {
						continue;
					}
					if (!daRuaTambem && t.categoria.daRua() && !daVariacao(p.extra()) && !daVariacao(q.extra())) {
						continue;
					}
					// a cópia embutida de um tipo da rua (a moto da caçamba, a bicicleta do teto: lab/veiculos/_carga_no_carro.py, embutir) é o
					// modelo dele, que este teste não confere (é da rua): as brigas dentro dela são as do original; as dela com o carro, sim
					if (!copia(p.dono()).isEmpty() && copia(p.dono()).equals(copia(q.dono()))) {
						continue;
					}
					double area = Math.max(0, Math.min(p.ret()[1], q.ret()[1]) - Math.max(p.ret()[0], q.ret()[0]))
							* Math.max(0, Math.min(p.ret()[3], q.ret()[3]) - Math.max(p.ret()[2], q.ret()[2]));
					if (area > 0.01) {
						textos.add(p.dono() + " e " + q.dono() + " (" + "xyz".charAt(p.eixo()) + ", " + String.format("%.2f", area) + " px²)");
						String um = semZona(p.dono());
						String outro = semZona(q.dono());
						pares.add((um.compareTo(outro) < 0 ? um + " e " + outro : outro + " e " + um) + " " + p.eixo());
					}
				}
			}
		}
		return new Brigas(pintadas, textos, pares);
	}

	@Test
	void asFacesPintadasDePecasDiferentesNaoDividemOMesmoPlano() throws IOException {
		// ⛑ 07/10/2026 (a revisão do M4A1b) — duas faces pintadas de peças diferentes no mesmo plano, uma por cima da outra,
		// brigam na profundidade do jogo (o z-fighting: pontilhado, pisca quando a câmera anda; a prévia usa o z estrito e não
		// mostra). Achados: o pneu da empilhadeira no lado do contrapeso, as trancas no plano da porta do vagão fechado, os
		// degraus no das longarinas, as paredes do contêiner nos trilhos, os cantos das cabines... A face pintada é a que tem
		// tinta em alguma camada (a "nada" é transparente em todas). Ficam de fora: as duas faces do mesmo plano (o mesmo
		// quadrado: a ordem do desenho decide, sem pontilhar; o vidro é assim nos carros), dois sólidos encostados de costas (as
		// faces ficam uma dentro da outra), as formas amassadas, os acessórios entre si e as peças de giros diferentes.
		// ⛑ 17/10/2026 (a atualização de variação; o plano §5.2, as provas): também os carros da rua com os acessórios novos (a carga no teto e na
		// caçamba, o baú de entrega), só nas brigas em que uma das faces é de um acessório da variação (a geometria de antes deles não muda)
		List<TipoDeCarro> tipos = new ArrayList<>(novos());
		for (TipoDeCarro t : TipoDeCarro.values()) {
			boolean comVariacao = false;
			for (int i = 0; i < t.quantosExtras(); i++) {
				comVariacao |= t.daVariacao(i);
			}
			if (t.categoria.daRua() && comVariacao) {
				tipos.add(t);
			}
		}
		for (TipoDeCarro t : tipos) {
			Brigas b = brigas(t, false);
			// a deriva do avião (M4A2a) é de poucas placas grandes (as peças planas, em meia escala); as peças soltas dos carros (16/10/2026:
			// a porta, o capô e o para-choque, de 6 e 7 cubos), 20; ⛑ 30/10/2026 (a frente 2C): as peças soltas da 2C (o teto cortado, a barra
			// de reboque, o motor no berço, o canopi e o tanque subalar), 20 também
			// ⛑ 31/10/2026 (a frente 3C): a porta arrancada do carro-forte (a peça solta de 4 cubos), 8
			// ⛑ 05/11/2026 (a frente 4C): a pá do rotor solta (a pá fina de poucos cubos), 8
			// ⛑ 10/11/2026 (a 2ª parte da 4C): a porta arrancada do xadrez (a peça solta de 5 cubos), 8
			int minimo = t.aviao() ? 8 : JuntoDosCarros.TIPOS.contains(t) || MilitaresTest.PECAS_DA_2C.contains(t)
					|| t == TipoDeCarro.PECA_PORTA_DO_CARRO_FORTE || t == TipoDeCarro.PECA_PA_DO_ROTOR || t == TipoDeCarro.PECA_PORTA_DO_XADREZ ? 8 : 50;
			assertTrue(b.pintadas() > minimo, t + ": as faces pintadas (" + b.pintadas() + ")");
			// ⛑ 30/10/2026 (a frente 2C): o carro do teto cortado é o da rua sem o teto; as brigas que o original já tem (a caixa de roda na
			// lataria, o aro no pneu: a geometria de antes dele, que este teste não confere) são dele, como as da cópia embutida; as que o
			// corte criou, não
			Set<String> doOriginal = CORTADOS.containsKey(t) ? new HashSet<>(brigas(CORTADOS.get(t), true).pares()) : Set.of();
			List<String> brigas = new ArrayList<>();
			for (int i = 0; i < b.textos().size(); i++) {
				if (!doOriginal.contains(b.pares().get(i))) {
					brigas.add(b.textos().get(i));
				}
			}
			assertTrue(brigas.isEmpty(), t + ": faces pintadas no mesmo plano: " + brigas);
		}
	}
}
