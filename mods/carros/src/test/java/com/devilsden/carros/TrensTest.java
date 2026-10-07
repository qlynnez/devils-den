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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Os trens e o maquinário do M4A1b (a arte: os modelos e as fichas; o lugar no mundo é outra rodada): as fichas novas batem
 * com os .bbmodel que lab/gera_carros.py escreve (lab/veiculos/locomotiva.py, vagao_*.py...), as rodas ficam em cima dos
 * trilhos (o chão do modelo é o topo do trilho; o meio de cada roda na MEIA_BITOLA do GeometriaDoTrilho, a bitola larga do
 * dono), os truques nos pivôs da ficha, os engates no passo; os tipos novos não aparecem na rua (a Mistura) e os de antes não
 * mudam de lugar no enum. As medidas gerais (o comprimento, a largura, a altura, as formas dos amassados e o recuo da frente
 * batida da locomotiva) o CarrosTest confere para todos os tipos.
 */
class TrensTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	/** Os 15 de antes do M4A1b, na ordem do enum (a Mistura lê o peso pelo ordinal; a ficha guardada, pelo nome). */
	private static final String[] DE_ANTES = {"HATCH", "SEDA", "PICAPE", "VAN", "PICAPE_DUPLA", "POLICIA", "AMBULANCIA", "ONIBUS", "CAMINHAO_BAU",
		"CAMINHAO_TANQUE", "CAMINHAO_ABERTO", "BASCULANTE", "BOMBEIRO", "MOTO", "BICICLETA"};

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
		assertEquals(11, todos.length - DE_ANTES.length, "os tipos do M4A1b");
		for (int i = DE_ANTES.length; i < todos.length; i++) {
			assertFalse(todos[i].categoria.daRua(), todos[i] + ": não é da rua");
		}
		// o alcance: o do ônibus era 7; o da locomotiva (19 x 2,9 blocos) dá 11
		assertEquals(11, TipoDeCarro.ALCANCE, "o alcance");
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
				for (Elemento r : rodas) {
					String k = r.pais().contains("truque_0") ? "truque_0" : "truque_1";
					assertTrue(r.pais().contains(k), t + " " + r.nome() + ": a roda fora dos truques");
					assertTrue(Math.abs(r.meio(2) - origens.get(k)[2]) < 40, t + " " + r.nome() + ": a roda longe do pivô do truque");
				}
			} else {
				// o auto de linha: os dois rodeiros na meia distância da ficha
				assertEquals(2, eixos.size(), t + ": os rodeiros");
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
		assertEquals(6, deTrilho, "os de trilho: a locomotiva, os quatro vagões e o auto de linha");
	}

	@Test
	void osAmassadosDeTremSaoOsDoEstudo() {
		// os trens só amassam nos lados (leve, pesada na frente e atrás, raspada) e no teto leve; a frente, só a locomotiva (leve
		// e batida); a plataforma, o truque e as máquinas, nada (o estudo dos trens, 3.3; o CarrosTest confere no modelo)
		for (TipoDeCarro t : novos()) {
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
		// rodas e virado, fica nele
		for (TipoDeCarro t : TipoDeCarro.values()) {
			for (float rumo = 0; rumo < 360; rumo += 15) {
				for (float rolagem : new float[] {0, 90, 180}) {
					Carro c = new Carro(t, 100.5, 200.5, 70, rumo, 0, rolagem, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						assertTrue(Math.abs(cel.x() - c.mestreX()) <= TipoDeCarro.ALCANCE && Math.abs(cel.z() - c.mestreZ()) <= TipoDeCarro.ALCANCE,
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
		Mecanismo m = new Mecanismo(90, -90, 7, 2, 99, -5);
		assertEquals(Mecanismo.GIRO_MAXIMO, m.giro(0), 0);
		assertEquals(-Mecanismo.GIRO_MAXIMO, m.giro(1), 0);
		assertTrue(m.solto(0) && m.solto(1));
		assertEquals(1, m.corrida(), 0);
		assertEquals(Mecanismo.GARFO_MAXIMO, m.garfo(), 0);
		assertEquals(0, m.lanca(), 0);
		assertFalse(m.repouso());
	}
}
