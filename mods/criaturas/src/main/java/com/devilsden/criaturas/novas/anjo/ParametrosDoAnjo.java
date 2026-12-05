package com.devilsden.criaturas.novas.anjo;

/**
 * OS NÚMEROS DO COMPORTAMENTO DO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seções 4.2 a 4.5, com a correção A4 da
 * crítica). Todos PROPOSTA até a medida (o número medido no jogo vale); os da entidade (a vida, a armadura, o dano, a velocidade) ficam no
 * {@code ParametrosDasNovas}.
 */
public final class ParametrosDoAnjo {
	/** O olhar vale até aqui (o rastreio de 8 chunks e o desenho fixo de 128; a correção A4). */
	public static final double OLHAR_ATE = 128.0;
	/** O olhar é previsto tantos tiques à frente (o giro da cabeça do jogador e a latência). */
	public static final int PREVISAO = 2;
	/** O congelado se segura tantos tiques depois do último olhar (o pisca-pisca na borda e o resto da interpolação do cliente, 3). */
	public static final int MEMORIA = 6;
	/** O teto de raios por tique no mundo; esgotado, o anjo ainda não visto CONTA COMO OLHADO (na dúvida, congela). */
	public static final int RAIOS_POR_TIQUE = 64;
	/** O relógio do olhar vai ao log a cada tanto (60 s). */
	public static final int RELOGIO_A_CADA = 1200;
	/** O pé do 3º ponto do corpo (os olhos, o peito e os pés + isto). */
	public static final double PES = 0.2;

	/** O alvo: o jogador em sobrevivência mais perto a até isto no plano, revisto a cada {@link #ALVO_A_CADA} tiques; perde a {@link #PERDE}. */
	public static final double ALVO_ATE = 40.0;
	public static final double PERDE = 64.0;
	public static final int ALVO_A_CADA = 20;

	/** O golpe a até isto (do centro ao centro, no plano), a cada {@link #GOLPE_A_CADA} tiques, só descongelado. */
	public static final double GOLPE_ATE = 1.6;
	public static final int GOLPE_A_CADA = 25;
	/** O caminho se refaz a cada tanto (o alvo anda). */
	public static final int CAMINHO_A_CADA = 10;

	/** A troca de pose (dormente ↔ acordado) se confere no máximo 1 vez a cada tanto, até acontecer (a A6). */
	public static final int TROCA_A_CADA = 10;

	/** O passo de pedra se ouve a cada tanto andado (blocos), só quando ninguém olha. */
	public static final double PASSO_A_CADA = 1.4;

	/** Os braços: caídos a {@link #BRACOS_LONGE} blocos do jogador que olha, estendidos a {@link #BRACOS_PERTO}. */
	public static final double BRACOS_LONGE = 16.0;
	public static final double BRACOS_PERTO = 3.0;
	/** A pose do golpe (a cabeça tomba de 25 a 40° e a fenda abre) abaixo disto. */
	public static final double FENDA_ATE = 2.5;

	private ParametrosDoAnjo() {
	}
}
