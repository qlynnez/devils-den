package com.devilsden.criaturas.som;

import java.util.List;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.goals.caca.JeitoDaCaca;
import com.devilsden.criaturas.som.CatalogoDosSons.Camada;
import com.devilsden.criaturas.som.CatalogoDosSons.Som;
import com.devilsden.nucleo.som.AtenuacaoDoJogo;

import org.jetbrains.annotations.Nullable;

/**
 * A VOZ DE UMA CRIATURA (a V6 da Alpha jogável, 20/11/2026; a {@code lista-v6.md}): o que o genoma decide sobre o som dela e o que a
 * distância de quem ouve decide sobre a camada e o volume. Conta pura, a mesma em qualquer máquina, sem o jogo (o {@code SonsDaCriaturaTest}).
 * <p>
 * O dono: "o barulho da criatura exibindo algum som também faz eco" (o eco é da S1: o som tem posição); a lore: "um som bizarro, um som de uma
 * criatura mesmo de filme de terror". Tudo o mais é PROPOSTA (os números são constantes com nome, trocáveis numa linha):
 * <ul>
 * <li><b>o tom</b> (0,75 a 1,25, pela idade: o gene {@code voz.tom} da V2) multiplica todo som dela, com ±3% a cada vez;</li>
 * <li><b>a faixa</b> (os estalos, a respiração, o gemido, a áspera) escolhe o evento da voz; <b>o subconjunto</b> dela são 60% das entradas
 * da faixa (o mínimo 2), pela semente: duas criaturas da mesma faixa não falam igual;</li>
 * <li><b>o ritmo</b> (0,7 a 1,3) divide o intervalo entre as vozes; o temperamento o muda (a barulhenta fala mais, a paciente menos);</li>
 * <li><b>o alarme</b> (o aviso do bote): o da família nas que têm o gene (70%: a Q27), o só dela (o gene {@code alarme}, 0 a 15) nas outras;</li>
 * <li><b>a silenciosa</b> (8%, o temperamento): nenhum som a 8 blocos ou mais de quem ouve;</li>
 * <li><b>o passo</b>: o tipo da camada molhada (o gene {@code voz.passo}) e o comprimento pelo andar e pela escala.</li>
 * </ul>
 */
public record VozDaCriatura(long semente, float tom, Som faixa, float ritmo, JeitoDaCaca jeito, Som passo, Genoma.Andar andar, float escala,
		boolean timbreDaFamilia, int alarme) {
	/** As faixas da distância de quem ouve (blocos). */
	public static final double PERTO_ATE = 16.0;
	public static final double MEDIO_ATE = 32.0;
	public static final double LONGE_ATE = 96.0;
	/** A silenciosa só se ouve abaixo disto (o pedido da V6, 4.4). */
	public static final double SILENCIOSA_ATE = 8.0;
	/** A curva do nível pela distância: cheio até {@link #CURVA_DE}; depois −5 dB a cada distância dobrada (o expoente 0,83). */
	public static final double CURVA_DE = 4.0;
	public static final double CURVA_EXPOENTE = 0.83;
	/** Abaixo deste ganho da atenuação linear, o toque não sai (o fim da camada). */
	public static final double GANHO_MINIMO = AtenuacaoDoJogo.GANHO_MINIMO;
	/** O subconjunto da faixa: esta fração das entradas, no mínimo {@link #SUBCONJUNTO_MINIMO}. */
	public static final double SUBCONJUNTO = 0.6;
	public static final int SUBCONJUNTO_MINIMO = 2;
	/** O tom de cada vez: ± isto em volta do tom dela. */
	public static final float TOM_DA_VEZ = 0.03F;
	/** Os intervalos de partida entre as vozes (tiques), por fase, antes do ritmo e do temperamento. */
	public static final int[] ESPREITA = {160, 300};
	public static final int[] PROCURA = {90, 180};
	public static final int[] CACA = {50, 110};
	/** O comprimento do passo (blocos andados por passo) por andar: o curto e rápido, o médio, o longo e lento; o manco alterna os dois. */
	public static final float[] PASSO_POR_ANDAR = {0.8F, 1.1F, 1.45F};
	public static final float[] PASSO_MANCO = {0.75F, 1.5F};
	/**
	 * Acima desta velocidade (blocos/s), o passo alonga na mesma proporção: a cadência fica (~3 passos por segundo), e a caçada a 5 a 6 blocos/s
	 * não vira uma metralhadora de passos.
	 */
	public static final double PASSO_VELOCIDADE = 2.5;

	private static final long SAL_SUBCONJUNTO = 0xA1FA_0600L;
	private static final long SAL_INTERVALO = 0xA1FA_0601L;
	private static final long SAL_ESCOLHA = 0xA1FA_0602L;
	private static final long SAL_TOM_DA_VEZ = 0xA1FA_0603L;
	private static final long SAL_ALARME_DA_FAMILIA = 0xA1FA_0604L;

	/** A voz do genoma. */
	public static VozDaCriatura de(Genoma g) {
		Genoma.Voz v = g.voz();
		Som faixa = switch (v.faixa()) {
			case ESTALOS -> Som.VOZ_ESTALOS;
			case RESPIRACAO -> Som.VOZ_RESPIRACAO;
			case GEMIDO -> Som.VOZ_GEMIDO;
			case ASPERA -> Som.VOZ_ASPERA;
		};
		Som passo = switch (v.passo()) {
			case MOLHADO -> Som.PASSO_MOLHADO;
			case SECO -> Som.PASSO_SECO;
			case ESTALADO -> Som.PASSO_ESTALADO;
		};
		return new VozDaCriatura(g.semente(), v.tom(), faixa, v.ritmo(), JeitoDaCaca.de(g), passo, g.andar(), g.escala(), v.timbreDaFamilia(),
				v.alarme());
	}

	/** A silenciosa (o temperamento da V2, pelo jeito da V4: o mesmo do {@code CriaturaDoVirus.silenciosa()}). */
	public boolean silenciosa() {
		return this.jeito == JeitoDaCaca.SILENCIOSA;
	}

	// ---------------------------------------------------------------- a distância de quem ouve

	/** A camada pela distância (null: longe demais). */
	@Nullable
	public static Camada camada(double distancia) {
		if (distancia < PERTO_ATE) {
			return Camada.PERTO;
		}
		if (distancia < MEDIO_ATE) {
			return Camada.MEDIO;
		}
		return distancia <= LONGE_ATE ? Camada.LONGE : null;
	}

	/** A camada do som pela distância, se o som a tem (null: este som não se ouve desta distância). */
	@Nullable
	public static Camada camada(Som som, double distancia) {
		Camada c = camada(distancia);
		return c != null && som.tem(c) ? c : null;
	}

	/** Esta criatura se ouve desta distância? (a silenciosa só abaixo de 8 blocos; ninguém além de 96) */
	public boolean audivel(double distancia) {
		return distancia <= LONGE_ATE && (!this.silenciosa() || distancia < SILENCIOSA_ATE);
	}

	/** O ganho que a curva pede nesta distância (1 até 4 blocos; −5 dB a cada distância dobrada). */
	public static double alvo(double distancia) {
		return distancia <= CURVA_DE ? 1.0 : Math.pow(CURVA_DE / distancia, CURVA_EXPOENTE);
	}

	/**
	 * O volume do toque (0 a 1) para o nível sair o da curva depois da atenuação linear do OpenAL ({@link #ganhoDoJogo}). 0: o toque não
	 * sai.
	 */
	public static float volume(double distancia, int atenuacao) {
		return AtenuacaoDoJogo.volumePara(alvo(distancia), distancia, atenuacao);
	}

	/**
	 * O ganho da atenuação linear que o OpenAL aplica ao som com posição, na distância, com o volume ≤ 1 (o alcance M = a {@code atenuacao}):
	 * 1 − d/M no jogo puro; com o Sound Physics Remastered, o fator 2·(1 − d/M') (a referência em M'/2 que ele põe: +6 dB em toda distância,
	 * acima de 1 antes de M'/2), e o AL_MAX_GAIN corta o produto com o volume, não o fator sozinho (medido no WAV do jogo, 21/11/2026).
	 * A conta mora no núcleo ({@link AtenuacaoDoJogo}: a V5 e a S2 usam a mesma), desde 21/11/2026.
	 */
	public static double ganhoDoJogo(double distancia, int atenuacao) {
		return AtenuacaoDoJogo.ganhoDoJogo(distancia, atenuacao);
	}

	// ---------------------------------------------------------------- os consertos da revisão independente (21/11/2026)

	/** O alcance dos sons do abrigo no mundo (o roer, o arranhar, a porta, a terra): o do evento do jogo com o volume ≤ 1. */
	public static final double ALCANCE_NO_MUNDO = 16.0;

	/**
	 * Quem está a esta distância ouve o som do abrigo dela (o servidor manda; a V4, pacote 2)? A silenciosa, só abaixo de
	 * {@link #SILENCIOSA_ATE}, como os sons que o cliente toca ({@link #audivel}): ela não entrega o lugar de longe roendo a porta.
	 */
	public static boolean ouveNoMundo(boolean silenciosa, double distancia) {
		return distancia < (silenciosa ? SILENCIOSA_ATE : ALCANCE_NO_MUNDO);
	}

	/**
	 * O som do abrigo fica calado (só a menos de 8 blocos)? O contrato do abrigo não diz quem chamou; a lista é o "é a silenciosa?" das
	 * criaturas perto da célula (a reverificação, 21/11/2026, o N6). Só quando TODAS são a silenciosa: com uma comum junto, o som pode ser
	 * dela, e o som de uma comum nunca se cala (antes, a mais perto decidia por todas).
	 */
	public static boolean caladoNoAbrigo(List<Boolean> silenciosasPerto) {
		if (silenciosasPerto.isEmpty()) {
			return false;
		}
		for (boolean silenciosa : silenciosasPerto) {
			if (!silenciosa) {
				return false;
			}
		}
		return true;
	}

	/**
	 * O Sound Physics Remastered está no jogo, com o fator dele: a chave mora no núcleo ({@link AtenuacaoDoJogo}, a mesma da V5 e da S2; o
	 * lado do cliente do núcleo a liga no início). Aqui, só o atalho.
	 */
	public static void usarSoundPhysics(boolean ligado, double fator) {
		AtenuacaoDoJogo.usarSoundPhysics(ligado, fator);
	}

	public static boolean comSoundPhysics() {
		return AtenuacaoDoJogo.comSoundPhysics();
	}

	/** O ganho de cada som em relação à voz (PROPOSTA). */
	public static float ganho(Som som) {
		return switch (som) {
			case FERIDA, TERRA -> 0.85F;
			case SEM_EFEITO, ENTERRAR -> 0.8F;
			case LEVANTAR, RECUO, ATORDOADO -> 0.9F;
			case PASSO_MOLHADO, PASSO_SECO, PASSO_ESTALADO -> 0.5F;
			default -> 1.0F;
		};
	}

	// ---------------------------------------------------------------- a voz

	/** O alarme dela: o da família ou o só dela. */
	public Som somDoAlarme() {
		return this.timbreDaFamilia ? Som.ALARME_FAMILIA : Som.ALARME_PROPRIO;
	}

	/** A entrada do alarme entre {@code n}: o só dela é o gene (0 a 15); o da família varia pela vez. */
	public int entradaDoAlarme(int n, long vez) {
		if (n <= 0) {
			return 0;
		}
		return this.timbreDaFamilia ? (int) Math.floorMod(misturar(this.semente ^ SAL_ALARME_DA_FAMILIA, vez), (long) n) : this.alarme % n;
	}

	/** O subconjunto dela das {@code n} entradas da faixa (os índices, sem repetir, na ordem da semente). */
	public int[] subconjunto(int n) {
		if (n <= 0) {
			return new int[0];
		}
		int k = Math.min(n, Math.max(SUBCONJUNTO_MINIMO, (int) Math.round(SUBCONJUNTO * n)));
		int[] todos = new int[n];
		for (int i = 0; i < n; i++) {
			todos[i] = i;
		}
		// o embaralhar de Fisher-Yates pela semente
		long s = this.semente ^ SAL_SUBCONJUNTO;
		for (int i = n - 1; i > 0; i--) {
			s = misturar(s, i);
			int j = (int) Math.floorMod(s, (long) (i + 1));
			int t = todos[i];
			todos[i] = todos[j];
			todos[j] = t;
		}
		int[] sub = new int[k];
		System.arraycopy(todos, 0, sub, 0, k);
		return sub;
	}

	/** A entrada da voz da vez {@code vez} entre {@code n}: do subconjunto, nunca a mesma da vez anterior ({@code ultima}). */
	public int entradaDaVoz(int n, long vez, int ultima) {
		int[] sub = this.subconjunto(n);
		if (sub.length == 0) {
			return 0;
		}
		int i = (int) Math.floorMod(misturar(this.semente ^ SAL_ESCOLHA, vez), (long) sub.length);
		if (sub[i] == ultima && sub.length > 1) {
			i = (i + 1) % sub.length;
		}
		return sub[i];
	}

	/** O tom desta vez: o dela ± 3%. */
	public float tomDaVez(long vez) {
		double u = (misturar(this.semente ^ SAL_TOM_DA_VEZ, vez) >>> 11) * 0x1.0p-53;
		return this.tom * (1.0F + (float) ((u * 2.0 - 1.0) * TOM_DA_VEZ));
	}

	/** O multiplicador do intervalo pelo temperamento (a barulhenta fala mais; a paciente e a que espreita, menos). */
	public static double doJeito(JeitoDaCaca jeito) {
		return switch (jeito) {
			case BARULHENTA -> 0.6;
			case PACIENTE -> 1.3;
			case QUE_ESPREITA -> 1.2;
			case CORREDORA -> 0.9;
			default -> 1.0;
		};
	}

	/** Os tiques até a próxima voz na fase (−1: a fase não tem voz; o atordoado, o levantar, o sair e o entrar na terra têm o deles). */
	public int intervalo(Fase fase, long vez) {
		int[] faixa = switch (fase) {
			case ESPREITA -> ESPREITA;
			case PROCURA -> PROCURA;
			case CACA -> CACA;
			default -> null;
		};
		if (faixa == null) {
			return -1;
		}
		double u = (misturar(this.semente ^ SAL_INTERVALO, vez) >>> 11) * 0x1.0p-53;
		double base = faixa[0] + u * (faixa[1] - faixa[0]);
		return (int) Math.round(base * doJeito(this.jeito) / this.ritmo);
	}

	/** O comprimento do passo número {@code n} (blocos andados entre dois passos) na velocidade {@code blocosPorSegundo}. */
	public float comprimentoDoPasso(long n, double blocosPorSegundo) {
		return this.comprimentoDoPasso(n) * (float) Math.max(1.0, blocosPorSegundo / PASSO_VELOCIDADE);
	}

	/** O comprimento do passo número {@code n} (blocos andados entre dois passos), pelo andar e pela escala, até a velocidade de base. */
	public float comprimentoDoPasso(long n) {
		float base = switch (this.andar) {
			case CURTO_E_RAPIDO -> PASSO_POR_ANDAR[0];
			case MEDIO -> PASSO_POR_ANDAR[1];
			case LONGO_E_LENTO -> PASSO_POR_ANDAR[2];
			case MANCO -> PASSO_MANCO[(int) (n & 1)];
		};
		return base * (float) Math.sqrt(this.escala);
	}

	/** O tom do passo do material do chão: "em outro tom" (abaixo do do jogador), pelo tom dela: de 0,74 a 0,82. */
	public float tomDoMaterial() {
		return 0.62F + 0.16F * this.tom;
	}

	/** O SplitMix64 de (a, b): conta pura. */
	public static long misturar(long a, long b) {
		long z = a + 0x9E3779B97F4A7C15L * (b + 1);
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}
}
