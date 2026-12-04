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

import com.devilsden.criaturas.nether.aparencia.AparenciaDoWither;

import org.junit.jupiter.api.Test;

/** As texturas do wither no mod (a especificação 06, seção 7.1): as 8 e as 8 dos olhos (uma por variante: as órbitas mudam, 04/12/2026) existem, 64 × 64, o alfa só 0 ou 255, nenhuma sobra. */
class TexturasDoWitherTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/nether/wither/";

	private static Set<String> esperadas() {
		Set<String> e = new HashSet<>();
		for (int i = 0; i < AparenciaDoWither.TEXTURAS; i++) {
			e.add(String.format("wither_%02d.png", i + 1));
			e.add(String.format("wither_%02d_olhos.png", i + 1));
		}
		return e;
	}

	@Test
	void asDezesseisExistem() throws Exception {
		for (String n : esperadas()) {
			try (InputStream in = TexturasDoWitherTest.class.getResourceAsStream(PASTA + n)) {
				assertNotNull(in, n);
				BufferedImage img = ImageIO.read(in);
				assertEquals(64, img.getWidth(), n);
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
	void nenhumaSobra() {
		File pasta = new File("src/main/resources" + PASTA);
		assertTrue(pasta.isDirectory(), pasta.getAbsolutePath());
		Set<String> e = esperadas();
		for (String n : pasta.list()) {
			assertTrue(e.contains(n), "sobrando: " + n);
		}
	}
}
