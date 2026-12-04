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

import com.devilsden.criaturas.nether.aparencia.AparenciaDoGhast;

import org.junit.jupiter.api.Test;

/**
 * As texturas do ghast no mod (a especificação 06, seção 7.1): as 12 e as 12 do "atirando" existem, 256 × 128 (o declarado 128 × 64 com 2
 * pixels por unidade), o alfa só 0 ou 255, nenhuma sobra.
 */
class TexturasDoGhastTest {
	static final String PASTA = "/assets/devilsden_criaturas/textures/entity/nether/ghast/";

	@Test
	void asVinteEQuatroExistem() throws Exception {
		for (int i = 0; i < AparenciaDoGhast.TEXTURAS; i++) {
			for (String suf : new String[] {"", "_atirando"}) {
				String n = String.format("%sghast_%02d%s.png", PASTA, i + 1, suf);
				try (InputStream in = TexturasDoGhastTest.class.getResourceAsStream(n)) {
					assertNotNull(in, n);
					BufferedImage img = ImageIO.read(in);
					assertEquals(256, img.getWidth(), n);
					assertEquals(128, img.getHeight(), n);
					for (int y = 0; y < img.getHeight(); y++) {
						for (int x = 0; x < img.getWidth(); x++) {
							int a = img.getRGB(x, y) >>> 24;
							assertTrue(a == 0 || a == 255, n + " alfa " + a);
						}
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
		for (int i = 0; i < AparenciaDoGhast.TEXTURAS; i++) {
			esperadas.add(String.format("ghast_%02d.png", i + 1));
			esperadas.add(String.format("ghast_%02d_atirando.png", i + 1));
		}
		for (String n : pasta.list()) {
			assertTrue(esperadas.contains(n), "sobrando: " + n);
		}
	}
}
