package com.devilsden.ruinas.energia;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O TRANSFORMADOR ESTOURADO SE LÊ DE LONGE (as respostas do dono de 01/11/2026: "reforçar a fuligem: é barato e resolve o problema"; o
 * conserto de 05/11/2026; a frente 3O): a textura do lado do estourado (as linhas 3 a 14, as que o tanque mostra) é a fuligem preta e grossa,
 * bem mais escura que a do inteiro, e o alto dele, todo queimado; o modelo do estourado tem as tampas queimadas e o fundo queimado que se vê
 * pela tampa aberta (antes, o vazio). O mínimo do ponto (um zero na medida é defeito): sem a fuligem, este teste cai.
 */
class TransformadorEstouradoTest {
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_ruinas/textures/block");
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_ruinas/models/block");

	/** {a luminância média, a parte quase preta (abaixo de 40)} das linhas de y0 a y1 (inclusive) da textura. */
	static double[] medida(String nome, int y0, int y1) throws IOException {
		BufferedImage im = ImageIO.read(TEXTURAS.resolve(nome + ".png").toFile());
		double soma = 0;
		int pretos = 0;
		int n = 0;
		for (int y = y0; y <= y1; y++) {
			for (int x = 0; x < im.getWidth(); x++) {
				int c = im.getRGB(x, y);
				double l = 0.299 * ((c >> 16) & 255) + 0.587 * ((c >> 8) & 255) + 0.114 * (c & 255);
				soma += l;
				pretos += l < 40 ? 1 : 0;
				n++;
			}
		}
		return new double[] {soma / n, pretos / (double) n};
	}

	@Test
	void oEstouradoSeDistingueDoInteiroPelaFuligem() throws IOException {
		double[] estourado = medida("transformador_estourado", 3, 14);
		double[] alto = medida("transformador_estourado", 3, 7);
		for (int v = 0; v < 2; v++) {
			double[] inteiro = medida("transformador_" + v, 3, 14);
			System.out.printf(Locale.ROOT, "[medida] o transformador %d: a luminância %.1f; o estourado %.1f (quase preto em %.0f%%; o alto, em %.0f%%)%n", v,
					inteiro[0], estourado[0], 100 * estourado[1], 100 * alto[1]);
			assertTrue(estourado[0] <= 0.5 * inteiro[0], "a fuligem não escurece o estourado o bastante: " + estourado[0] + " contra " + inteiro[0]);
		}
		assertTrue(estourado[1] >= 0.5, "a fuligem preta em menos da metade do lado: " + estourado[1]);
		assertTrue(alto[1] >= 0.8, "o alto do estourado sem a faixa queimada: " + alto[1]);
	}

	@Test
	void oModeloDoEstouradoTemAsTampasEOFundoQueimados() throws IOException {
		for (int v = 0; v < 2; v++) {
			JsonObject j = JsonParser.parseString(Files.readString(MODELOS.resolve("transformador_de_poste_1_" + v + ".json"), StandardCharsets.UTF_8))
					.getAsJsonObject();
			JsonObject t = j.getAsJsonObject("textures");
			assertTrue(t.get("topo").getAsString().endsWith("transformador_topo_estourado"), "a tampa do estourado sem a fuligem");
			assertTrue(t.get("dentro").getAsString().endsWith("transformador_dentro_estourado"), "o de dentro do estourado sem a fuligem");
			assertTrue(t.get("fuligem").getAsString().endsWith("transformador_estourado"), "o lado do estourado sem a fuligem");
			boolean fundo = false;
			for (JsonElement e : j.getAsJsonArray("elements")) {
				JsonObject o = e.getAsJsonObject();
				JsonObject faces = o.getAsJsonObject("faces");
				double y = o.getAsJsonArray("from").get(1).getAsDouble();
				fundo |= faces.has("up") && faces.getAsJsonObject("up").get("texture").getAsString().equals("#dentro") && y > 11 && y < 13;
			}
			assertTrue(fundo, "o estourado sem o fundo queimado debaixo da tampa aberta");
		}
	}
}
