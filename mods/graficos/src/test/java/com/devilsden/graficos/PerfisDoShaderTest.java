package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Os PERFIS DO SHADER (a G3, 21/11/2026): a sintaxe do {@code profile.NOME} e o CONTRATO com a G1: os perfis BAIXO, MEDIO, ALTO e ULTRA existem
 * no {@code pack/shaderpacks/DevilsDenShaders/shaders/shaders.properties} (o mesmo que vai no zip do jar), e a sombra dos BEs (os veículos)
 * só no ULTRA (Q43).
 */
class PerfisDoShaderTest {
	private static final Path DA_G1 = Path.of("../../pack/shaderpacks/DevilsDenShaders/shaders/shaders.properties");

	@Test
	void aSintaxe() {
		String texto = """
				# um comentário
				profile.A = X !Y Z=3 W:quatro !program.world0/gbuffers_water program.x
				profile.B = profile.A !X Q=1 \\
				    R
				screen = <profile> X Y
				profile.C=profile.C
				""";
		Map<String, Map<String, String>> p = PerfisDoShader.ler(texto);
		assertEquals(List.of("A", "B", "C"), List.copyOf(p.keySet()));
		assertEquals(Map.of("X", "true", "Y", "false", "Z", "3", "W", "quatro"), p.get("A"));
		Map<String, String> b = p.get("B");
		assertEquals("false", b.get("X"), "o B desliga o X que o A ligou");
		assertEquals("false", b.get("Y"));
		assertEquals("1", b.get("Q"));
		assertEquals("true", b.get("R"), "a continuação da linha");
		assertTrue(p.get("C").isEmpty(), "o perfil que se cita não trava");
	}

	@Test
	void oAplicarMantemAsDoJogador() {
		Map<String, String> r = PerfisDoShader.aplicar(Map.of("SATURACAO", "0.8", "X", "true"), Map.of("X", "false"));
		assertEquals(Map.of("SATURACAO", "0.8", "X", "false"), r);
	}

	@Test
	void oContratoComAG1() throws IOException {
		assertTrue(Files.isRegularFile(DA_G1), "o shader da G1 no ramo (a entrega da G3 o põe no jar): " + DA_G1);
		Map<String, Map<String, String>> perfis = PerfisDoShader.ler(Files.readString(DA_G1, StandardCharsets.ISO_8859_1));
		for (Degrau d : Degrau.values()) {
			if (!d.comShader()) {
				continue;
			}
			assertTrue(perfis.containsKey(d.perfil), "o perfil " + d.perfil + " existe no shaders.properties da G1");
			Map<String, String> o = perfis.get(d.perfil);
			assertFalse(o.isEmpty(), d.perfil + " tem opções");
			assertEquals(d == Degrau.ULTRA ? "true" : "false", o.get("BLOCK_ENTITY_SHADOWS"),
					d.perfil + ": a sombra dos BEs (os veículos) só no ULTRA");
		}
	}
}
