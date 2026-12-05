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

import com.devilsden.criaturas.novas.aparencia.AparenciaDoAnjo;

import org.junit.jupiter.api.Test;

/**
 * As 8 texturas do anjo adormecido (128 × 64, o alfa só 0 ou 255; as geradas pelo {@code lab/texturas_nether/anjo.py}; a frente
 * {@code novo-anjo}, 04/12/2026) existem, e nenhuma sobra na pasta.
 */
class TexturasDoAnjoTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/nether/anjo/";

	private static Set<String> esperadas() {
		Set<String> e = new HashSet<>();
		for (int i = 0; i < AparenciaDoAnjo.TEXTURAS; i++) {
			e.add(String.format("anjo_%02d.png", i + 1));
		}
		return e;
	}

	@Test
	void asOitoExistem() throws Exception {
		for (String n : esperadas()) {
			try (InputStream in = TexturasDoAnjoTest.class.getResourceAsStream(PASTA + n)) {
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
	void nenhumaSobra() {
		File pasta = new File("src/main/resources" + PASTA);
		assertTrue(pasta.isDirectory(), pasta.getAbsolutePath());
		Set<String> e = esperadas();
		for (String n : pasta.list()) {
			assertTrue(e.contains(n), "sobrando: " + n);
		}
	}
}
