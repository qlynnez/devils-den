package com.devilsden.atmosfera.vento;

/**
 * A música do jogo à noite sai (a S2 da Alpha jogável, o pacote 2, 20/11/2026; a Q28, que segue o padrão "sai à noite; de dia fica"):
 * "a música calma às 3 h dissolve o pavor" (a crítica do terror, M7). Lógica pura das janelas; o {@code MusicaDaNoiteMixin} troca a
 * música do {@code Minecraft.getSituationalMusic} por uma {@code Music} vazia ({@code SoundEvents.EMPTY}).
 * <ul>
 * <li>{@link Estado#DO_JOGO}: a música do jogo, como sempre (o dia).</li>
 * <li>{@link Estado#SEM_NOVA} (de 10.000 a 12.000, o fim da tarde): nenhuma música nova começa; a que toca termina sozinha. Assim, quase
 * nenhuma música chega viva ao pôr do sol para ser cortada.</li>
 * <li>{@link Estado#CORTADA} (de 12.000, o pôr do sol, a 23.460, o fim da noite das criaturas): a música vazia que troca a que ainda
 * toca (o {@code replaceCurrentMusic}) e não deixa nenhuma começar.</li>
 * </ul>
 */
public final class MusicaDaNoite {
	public static final int SEM_NOVA_DE = 10_000;
	public static final int CORTADA_DE = 12_000;
	/** O fim da noite das criaturas (a {@code JanelaDaNoite.FIM} da V5 é 23.459): a música volta no 23.460. */
	public static final int CORTADA_ATE = 23_460;

	public enum Estado {
		DO_JOGO, SEM_NOVA, CORTADA
	}

	private MusicaDaNoite() {
	}

	public static Estado estado(long dayTime) {
		int r = HoraDoVento.relogio(dayTime);
		if (r >= CORTADA_DE && r < CORTADA_ATE) {
			return Estado.CORTADA;
		}
		if (r >= SEM_NOVA_DE && r < CORTADA_DE) {
			return Estado.SEM_NOVA;
		}
		return Estado.DO_JOGO;
	}
}
