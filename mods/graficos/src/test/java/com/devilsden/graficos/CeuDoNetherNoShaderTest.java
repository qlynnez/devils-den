package com.devilsden.graficos;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * O CÉU DO TOPO DO NETHER NO SHADER (a etapa 1, 02/12/2026; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, 4.2 e 6.4, e as
 * correções dos críticos), no molde do {@code PerfisDoShaderTest}: o texto do {@code pack/shaderpacks/DevilsDenShaders} (o mesmo que vai no
 * zip do jar). O GLSL não se compila em teste: quem prova que compila é o log do Iris no jogo ("Using shaderpack" sem "Failed to create shader
 * rendering pipeline", a seção 7.3).
 */
class CeuDoNetherNoShaderTest {
	private static final Path SHADERS = Path.of("../../pack/shaderpacks/DevilsDenShaders/shaders");
	private static final String GUARDA = "!(defined WORLD_OVERWORLD && defined DD_CEU_DO_NETHER)";

	private static String ler(String caminho) throws IOException {
		Path p = SHADERS.resolve(caminho);
		assertTrue(Files.isRegularFile(p), "falta " + p);
		return Files.readString(p, StandardCharsets.ISO_8859_1).replace("\r\n", "\n");
	}

	@Test
	void ligadoNasOpcoes() throws IOException {
		assertTrue(Pattern.compile("(?m)^\\s*#define DD_CEU_DO_NETHER\\b").matcher(ler("settings.glsl")).find(),
				"o DD_CEU_DO_NETHER definido (ligado) no settings.glsl");
		assertTrue(Pattern.compile("(?m)^\\s*#define DD_LUZ_DIFUSA [0-9.]+").matcher(ler("settings.glsl")).find());
		assertTrue(Pattern.compile("(?m)^screen\\.devilsden\\s*=.*\\bDD_CEU_DO_NETHER\\b").matcher(ler("shaders.properties")).find(),
				"na tela [devilsden]");
	}

	@Test
	void semSolEstrelasEGalaxia() throws IOException {
		String ceu = ler("include/sky/sky.glsl");
		int estrelas = ceu.indexOf("sky += draw_stars(");
		int sol = ceu.indexOf("sky += draw_sun(ray_dir);");
		int galaxia = ceu.indexOf("sky += draw_galaxy(");
		assertTrue(estrelas > 0 && sol > 0 && galaxia > 0);
		assertTrue(ceu.lastIndexOf("#if defined STARS && " + GUARDA, estrelas) > 0, "as estrelas guardadas pelo #if");
		assertTrue(ceu.lastIndexOf("#if defined GALAXY && " + GUARDA, galaxia) > 0, "a galáxia guardada pelo #if");
		int guardaDoSol = ceu.lastIndexOf("#if defined WORLD_OVERWORLD && defined DD_CEU_DO_NETHER", sol);
		assertTrue(guardaDoSol > 0 && ceu.substring(guardaDoSol, sol).contains("#elif defined VANILLA_SUN"),
				"o sol (o draw_sun) só fora do céu do Nether");
	}

	@Test
	void oCeuEABordaNaCorDoJogo() throws IOException {
		String vsh = ler("program/c14_color_grading.vsh");
		String fsh = ler("program/c14_color_grading.fsh");
		assertTrue(vsh.contains("|| defined DD_CEU_DO_NETHER)") && fsh.contains("|| defined DD_CEU_DO_NETHER)"), "o DD_ATIVO com o céu do Nether");
		assertTrue(Pattern.compile("#ifdef DD_CEU_DO_NETHER\\s*\\n\\s*dd_ceu\\.x = 1\\.0;").matcher(vsh).find(), "o céu fechado sempre ligado");
		assertTrue(fsh.contains("if (isEyeInWater == 0) srgb = fechado * dd_escuro_dos_efeitos();"),
				"o céu é exatamente o do jogo, escurecido pela cegueira e pela escuridão como a neblina do jogo (a revisão de 02/12/2026)");
		assertTrue(fsh.contains("return (1.0 - blindness) * sqr(1.0 - darknessFactor);"), "a conta do FogRenderer (o getModifiedVoidDarkness ao quadrado)");
		assertTrue(fsh.contains("srgb = mix(dd_neblina_cor * ((1.0 - biome_cave) * dd_escuro_dos_efeitos()), srgb, borda);"),
				"a borda do terreno na cor da neblina do jogo, escura nas cavernas como a do d4");
		assertTrue(ler("program/d4_deferred_shading.fsh").contains("#if defined BORDER_FOG && " + GUARDA),
				"a borda azul do Photon (a do d4) desligada com o céu do Nether");
	}

	@Test
	void aLuzDoDiaDifusaSemOsSinaisDoSol() throws IOException {
		String difusa = ler("include/lighting/diffuse_lighting.glsl");
		assertTrue(Pattern.compile("#if defined WORLD_OVERWORLD && defined DD_CEU_DO_NETHER\\s*\\n(?:\\s*//[^\\n]*\\n)*\\s*vec3 diffuse = vec3\\(DD_LUZ_DIFUSA")
				.matcher(difusa).find(), "a luz direta vira difusa (sem direção e sem sombra)");
		assertTrue(difusa.contains("#elif defined SHADOW"), "o caminho do Photon fica para o resto");
		assertTrue(ler("program/d4_deferred_shading.fsh").contains(GUARDA + " // Devils Den: sem o brilho do sol"), "sem o especular do sol (d4)");
		assertTrue(ler("program/gbuffers_all_translucent.fsh").contains(GUARDA + " // Devils Den: sem o brilho do sol"),
				"sem o especular do sol (translúcidos)");
		assertTrue(ler("program/c1_blend_layers.fsh").contains("#if " + GUARDA + " // Devils Den: sem o brilho do sol na agua"),
				"sem o brilho do sol na água");
		String vl = ler("include/fog/air_fog_vl.glsl");
		assertTrue(vl.contains("light_sun[0] += visible_scattering * density.x;\n"), "a luz volumétrica sem a sombra (sem o feixe)");
		assertTrue(vl.contains("(light_sun * vec2(isotropic_phase)) * light_color; // sem o lobo do sol"), "sem o brilho em volta do sol");
	}
}
