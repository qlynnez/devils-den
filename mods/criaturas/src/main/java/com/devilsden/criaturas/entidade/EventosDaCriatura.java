package com.devilsden.criaturas.entidade;

/**
 * Os EVENTOS DE ENTIDADE da criatura (o {@code broadcastEntityEvent} do servidor, o {@code handleEntityEvent} do cliente): o contrato da
 * V0 com a V3 (a animação) e a V6 (o som). Os ids do jogo vão até 63 (o {@code EntityEvent.SNIFFER_DIGGING_SOUND}, conferido no código do
 * 1.20.1); os nossos começam em 100 para nunca colidir. Evento novo: o próximo número, e a linha no {@link #TODOS}.
 */
public final class EventosDaCriatura {
	/** O maior id de evento do jogo no 1.20.1 ({@code EntityEvent.java}). */
	public static final int MAIOR_DO_JOGO = 63;

	/** O bote (o salto curto depois do aviso; a V4 o manda no começo do bote). */
	public static final byte BOTE = 100;
	/** O grito (a V4: no fogo, antes de fugir; a barulhenta, ao achar o alvo de longe). */
	public static final byte GRITO = 101;
	/** O giro da cabeça (a V4: é o AVISO de 0,6 a 1,0 s antes do bote). */
	public static final byte GIRO = 102;
	/** O levantar (o fim do atordoado: 1 s antes de voltar). */
	public static final byte LEVANTAR = 103;
	/** (a V4) O recuo do facho: a luz na mão a afastou (1 a 2 s). */
	public static final byte RECUO = 104;
	/** (a V4) O golpe "sem efeito" durante a imunidade: o baque surdo (a V6), sem o tranco vermelho. */
	public static final byte SEM_EFEITO = 105;
	/**
	 * (a V4, o abrigo: reservado pelo integrador, 20/11/2026) O roer do bloco posto pelo jogador; o abrigo manda, a V3 anima. O evento não
	 * toca nada (o {@code TocadorDaCriatura} não tem caso para ele): o som do roer sai no servidor, pelo {@code SonsDoAbrigo}.
	 */
	public static final byte ROER = 106;
	/** (a V4, o abrigo: reservado pelo integrador, 20/11/2026) O bater e o arranhar na porta e na parede (a N1); o abrigo manda, a V3 anima. */
	public static final byte BATER = 107;
	/**
	 * (a J3, 26/11/2026) O SUSTO que mata no escuro ({@code goals/caca/MetaDoSusto}): ela de pé (a marca {@code DE_PE}), de frente, no rosto
	 * dele; a V3 anima pelo grito ({@code acoes/grito.json}, o gatilho {@code evento:108}) e a V6 toca a voz dela (o grito ou o alarme, pela
	 * cena). A cena na tela e o impacto vão só à vítima, pelo pacote {@code devilsden_criaturas:susto}.
	 */
	public static final byte SUSTO = 108;

	public static final byte[] TODOS = {BOTE, GRITO, GIRO, LEVANTAR, RECUO, SEM_EFEITO, ROER, BATER, SUSTO};

	private EventosDaCriatura() {
	}

	/** É um evento nosso? */
	public static boolean nosso(byte evento) {
		for (byte b : TODOS) {
			if (b == evento) {
				return true;
			}
		}
		return false;
	}
}
