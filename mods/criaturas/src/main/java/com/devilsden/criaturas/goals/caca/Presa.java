package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.noite.MenteDaNoite.Papel;

import org.jetbrains.annotations.Nullable;

/**
 * A ESCOLHA DA PRESA, conta pura (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 6.1, com as correções dos
 * críticos; o dono: "os pesadelos atacam qualquer criatura do Nether"). O pesadelo que não percebe jogador nenhum caça o mob do Nether que vê
 * fora do abrigo:
 * <ul>
 * <li>{@link #podeCacar}: a fase é a ESPREITA ou a PROCURA (nunca a CACA: o jogador vem primeiro); nenhum jogador percebido; nem a
 * encenada (o vulto, a revelação), nem a contida, nem a do papel ENSINO (a correção: o {@code ContextoDaNoite.de} não é nulo para TODA
 * criatura do diretor; a CACADORA e a ESPREITADORA caçam presa, o ensino da N1 nunca);</li>
 * <li>{@link #candidata}: o mob do Nether vivo, NÃO abrigado (a decisão 2: o abrigo é seguro), que ela VÊ, fora do raio de fogueira acesa
 * (dele e dela), e na ESPREITA os dois fora da tela de todo jogador (a regra da V5);</li>
 * <li>{@link #continua}: a presa cai no tique em que ela percebe um jogador, a fase muda, a presa fica abrigada ou some, o teto de 15 s
 * passa, ou (na ESPREITA) ela entra na tela de algum jogador.</li>
 * </ul>
 */
public final class Presa {
	/** A escolha se refaz a cada tanto (a percepção do jogador segue a cada 4). */
	public static final int OLHA_A_CADA = 20;
	/** A caixa em que ela procura (o raio, em blocos). */
	public static final double CAIXA = 24.0;
	/** O teto de uma presa e a espera sem presa depois (PROPOSTA). */
	public static final int PRESA_TETO = 15 * 20;
	public static final int PRESA_ESPERA = 10 * 20;

	private Presa() {
	}

	/** Esta criatura pode caçar presa agora? */
	public static boolean podeCacar(Fase fase, boolean alvoVisto, boolean encenada, boolean contida, @Nullable Papel papel) {
		if (fase != Fase.ESPREITA && fase != Fase.PROCURA) {
			return false;
		}
		return !alvoVisto && !encenada && !contida && papel != Papel.ENSINO;
	}

	/** O mob serve de presa? */
	public static boolean candidata(Fase fase, boolean doNether, boolean vivo, boolean abrigado, boolean ve, boolean naTela,
			boolean fogueira) {
		if (!doNether || !vivo || abrigado || !ve || fogueira) {
			return false;
		}
		return fase != Fase.ESPREITA || !naTela;
	}

	/** A presa continua? */
	public static boolean continua(Fase fase, boolean alvoVisto, boolean vivo, boolean abrigado, long tiquesDesde, boolean elaNaTela) {
		if (fase != Fase.ESPREITA && fase != Fase.PROCURA) {
			return false;
		}
		if (alvoVisto || !vivo || abrigado || tiquesDesde > PRESA_TETO) {
			return false;
		}
		return fase != Fase.ESPREITA || !elaNaTela;
	}
}
