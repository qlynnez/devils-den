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

import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;

import org.junit.jupiter.api.Test;

/**
 * As texturas do dragão deformado no mod (a especificação 08, seções 6.1 e 9.1; a frente {@code novo-dragao}, 04/12/2026): as 8 existem,
 * 256 × 256 (o declarado 128 × 128 com 2 pixels por unidade), o alfa só 0 ou 255, nenhuma sobra. As cores, o contraste e a UV são do pytest
 * ({@code lab/test_texturas_dragao.py}).
 */
class TexturasDoDragaoTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/nether/dragao/";

	@Test
	void asOitoExistem() throws Exception {
		for (int i = 0; i < AparenciaDoDragao.TEXTURAS; i++) {
			String n = String.format("%sdragao_%02d.png", PASTA, i + 1);
			try (InputStream in = TexturasDoDragaoTest.class.getResourceAsStream(n)) {
				assertNotNull(in, n);
				BufferedImage img = ImageIO.read(in);
				assertEquals(256, img.getWidth(), n);
				assertEquals(256, img.getHeight(), n);
				int opacos = 0;
				for (int y = 0; y < img.getHeight(); y++) {
					for (int x = 0; x < img.getWidth(); x++) {
						int a = img.getRGB(x, y) >>> 24;
						assertTrue(a == 0 || a == 255, n + " alfa " + a);
						opacos += a == 255 ? 1 : 0;
					}
				}
				assertTrue(opacos > 8000, n + " opacos " + opacos);
			}
		}
	}

	@Test
	void nenhumaSobra() throws Exception {
		File pasta = new File("src/main/resources" + PASTA);
		assertTrue(pasta.isDirectory(), pasta.getAbsolutePath());
		Set<String> esperadas = new HashSet<>();
		for (int i = 0; i < AparenciaDoDragao.TEXTURAS; i++) {
			esperadas.add(String.format("dragao_%02d.png", i + 1));
		}
		for (String n : pasta.list()) {
			assertTrue(esperadas.contains(n), "sobrando: " + n);
		}
	}
}
