package com.devilsden.criaturas.entidade;

/**
 * Os EVENTOS DE ENTIDADE da criatura (o {@code broadcastEntityEvent} do servidor, o {@code handleEntityEvent} do cliente): o contrato da
 * V0 com a V3 (a animação) e a V6 (o som). Os ids do jogo vão até 63 (o {@code EntityEvent.SNIFFER_DIGGING_SOUND}, conferido no código do
 * 1.20.1); os nossos começam em 100 para nunca colidir. Evento novo: o próximo número, e a linha no {@link #TODOS}.
 */
public final class EventosDaCriatura {
	/** O maior id de evento do jogo no 1.20.1 ({@code EntityEvent.java}). */
	public static final int MAIOR_DO_JOGO = 63;

	/** O bote (o salto curto depois do aviso). */
	public static final byte BOTE = 100;
	/** O grito. */
	public static final byte GRITO = 101;
	/** O giro da cabeça. */
	public static final byte GIRO = 102;
	/** O levantar (o fim do atordoado: 1 s antes de voltar). */
	public static final byte LEVANTAR = 103;

	public static final byte[] TODOS = {BOTE, GRITO, GIRO, LEVANTAR};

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
