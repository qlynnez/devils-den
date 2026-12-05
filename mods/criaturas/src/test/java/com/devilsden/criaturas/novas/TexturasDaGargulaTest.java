package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import javax.imageio.ImageIO;

import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;

import org.junit.jupiter.api.Test;

/**
 * As texturas da gárgula no mod (a especificação 08, seção 6.2; a frente novo-gargula, 04/12/2026): as 8 de pedra, as 8 acordadas e a dos
 * olhos existem, 128 × 64, o alfa só 0 ou 255, nenhuma sobra; a dos olhos é quase toda transparente.
 */
class TexturasDaGargulaTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/nether/gargula/";

	private static Set<String> esperadas() {
		Set<String> e = new HashSet<>();
		for (int i = 0; i < AparenciaDaGargula.TEXTURAS; i++) {
			e.add(String.format("gargula_%02d.png", i + 1));
			e.add(String.format("gargula_%02d_acordada.png", i + 1));
		}
		e.add("gargula_olhos.png");
		return e;
	}

	@Test
	void asDezessseteExistem() throws Exception {
		assertEquals(17, esperadas().size());
		for (String n : esperadas()) {
			try (InputStream in = TexturasDaGargulaTest.class.getResourceAsStream(PASTA + n)) {
				assertNotNull(in, n);
				BufferedImage img = ImageIO.read(in);
				assertEquals(128, img.getWidth(), n);
				assertEquals(64, img.getHeight(), n);
				int opacos = 0;
				for (int y = 0; y < img.getHeight(); y++) {
					for (int x = 0; x < img.getWidth(); x++) {
						int a = img.getRGB(x, y) >>> 24;
						assertTrue(a == 0 || a == 255, n + " alfa " + a);
						opacos += a == 255 ? 1 : 0;
					}
				}
				if (n.equals("gargula_olhos.png")) {
					assertTrue(opacos > 0 && opacos < 40, "os olhos: " + opacos);
				} else {
					assertTrue(opacos > 1500, n + ": " + opacos);
				}
			}
		}
	}

	@Test
	void nenhumaSobra() {
		File pasta = new File("src/main/resources" + PASTA);
		assertTrue(pasta.isDirectory(), pasta.getAbsolutePath());
		Set<String> e = esperadas();
		for (String n : pasta.list()) {
			assertTrue(e.contains(n), "sobrando: " + n);
		}
	}
}
