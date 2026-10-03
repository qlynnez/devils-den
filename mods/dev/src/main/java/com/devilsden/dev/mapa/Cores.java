package com.devilsden.dev.mapa;

/**
 * As contas de cor do mapa visto de cima. Lógica pura, sem Minecraft: testada por {@code CoresTest}.
 */
public final class Cores {
	private Cores() {
	}

	/**
	 * Sombreia como o mapa do jogo: a coluna mais alta que a vizinha ao norte fica clara, a da mesma
	 * altura fica um pouco mais escura, e a mais baixa fica mais escura ainda. É isso que faz o
	 * relevo aparecer no mapa.
	 */
	public static int sombrear(int rgb, int altura, int alturaAoNorte) {
		int fator = altura > alturaAoNorte ? 255 : altura == alturaAoNorte ? 220 : 180;
		int r = ((rgb >> 16) & 0xFF) * fator / 255;
		int g = ((rgb >> 8) & 0xFF) * fator / 255;
		int b = (rgb & 0xFF) * fator / 255;
		return (r << 16) | (g << 8) | b;
	}

	/** Os nossos biomas têm cor fixa e que lembra o chão deles: o mesmo bioma sai igual em todo mapa. */
	private static final java.util.Map<String, Integer> FIXAS = java.util.Map.of(
			"devilsden_terra:ermo_de_pedra", 0x8C8C8C,
			"devilsden_terra:deserto_queimado", 0xC8642D,
			"devilsden_terra:terras_vulcanicas", 0x8B1A1A,
			"devilsden_terra:leito_seco", 0xC9B98B,
			"devilsden_terra:floresta_morta", 0x6B4F2A);

	/**
	 * Os outros biomas recebem cores bem diferentes entre si, na ordem em que aparecem no mapa. O
	 * primeiro teste usava o hash do nome, e três biomas saíram quase do mesmo amarelo.
	 */
	private static final int[] PALETA = {
			0xE6194B, 0x3CB44B, 0x4363D8, 0xF58231, 0x911EB4, 0x46F0F0, 0xF032E6, 0xBCF60C,
			0xFABEBE, 0x008080, 0xE6BEFF, 0x9A6324, 0xFFFAC8, 0x800000, 0xAAFFC3, 0x808000,
			0xFFD8B1, 0x000075, 0xFFE119, 0xA9A9A9};

	/** A cor do bioma {@code id}, que foi o {@code ordem}-ésimo a aparecer no mapa. */
	public static int deBioma(String id, int ordem) {
		Integer fixa = FIXAS.get(id);
		return fixa != null ? fixa : PALETA[Math.floorMod(ordem, PALETA.length)];
	}

	/** Cinza de 0 a 255 para uma altura entre {@code min} e {@code max}. */
	public static int deAltura(int altura, int min, int max) {
		int v = max == min ? 128 : (int) Math.round(255.0 * (altura - min) / (max - min));
		v = Math.max(0, Math.min(255, v));
		return (v << 16) | (v << 8) | v;
	}

	public static String hex(int rgb) {
		return String.format("#%06X", rgb & 0xFFFFFF);
	}
}
