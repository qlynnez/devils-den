package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import javax.imageio.ImageIO;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;

import org.junit.jupiter.api.Test;

/** As texturas do piglin no mod (a especificação 06, seção 7.1): as 12 e as 4 do bruto existem, 128 × 64, o alfa só 0 ou 255, nenhuma sobra. */
class TexturasDoPiglinTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/nether/piglin/";

	@Test
	void asDozeExistem() throws Exception {
		for (int i = 0; i < AparenciaDoPiglin.TEXTURAS + AparenciaDoPiglin.TEXTURAS_BRUTO; i++) {
			String n = String.format("%spiglin_%02d.png", PASTA, i + 1);
			try (InputStream in = TexturasDoPiglinTest.class.getResourceAsStream(n)) {
				assertNotNull(in, n);
				BufferedImage img = ImageIO.read(in);
				assertEquals(128, img.getWidth(), n);
				assertEquals(64, img.getHeight(), n);
				for (int y = 0; y < img.getHeight(); y++) {
					for (int x = 0; x < img.getWidth(); x++) {
						int a = img.getRGB(x, y) >>> 24;
						assertTrue(a == 0 || a == 255, n + " alfa " + a);
					}
				}
			}
		}
	}

	@Test
	void nenhumaSobra() throws Exception {
		File pasta = new File("src/main/resources" + PASTA);
		assertTrue(pasta.isDirectory(), pasta.getAbsolutePath());
		Set<String> esperadas = new HashSet<>();
		for (int i = 0; i < AparenciaDoPiglin.TEXTURAS + AparenciaDoPiglin.TEXTURAS_BRUTO; i++) {
			esperadas.add(String.format("piglin_%02d.png", i + 1));
		}
		for (String n : pasta.list()) {
			assertTrue(esperadas.contains(n), "sobrando: " + n);
		}
	}
}
