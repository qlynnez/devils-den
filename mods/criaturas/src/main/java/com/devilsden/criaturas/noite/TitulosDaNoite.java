package com.devilsden.criaturas.noite;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;

/**
 * A NOITE NA TELA (a V5, pacote 1, 20/11/2026; a família V-adv; o pedido da V5, 4.9; a Q20 no padrão do plano): o título "Noite N" às 13.000
 * e "Noite N sobrevivida" com o subtítulo "recorde: M" às 23.459. O N é a SEQUÊNCIA (as noites sobrevividas seguidas do jogador, no estado do
 * diretor; a morte zera): às 13.000, a sequência + 1 (a noite que começa); às 23.459, a sequência nova. O "sobrevivida" só sai para quem a
 * noite contou (≥ 90% presente, em sobrevivência, sem o Pacífico e sem comando de tempo) e não foi pego. Os textos estão no lang
 * (pt_br e en_us), PROPOSTA: o dono troca.
 * <p>
 * A borda é a do relógio: o título sai no tique em que o relógio passa a hora, no mesmo dia, andando 1 por tique ({@link #passou}); o salto
 * por cima não mostra nada.
 */
public final class TitulosDaNoite {
	public static final String COMECO = "devilsden_criaturas.noite.titulo";
	public static final String FIM = "devilsden_criaturas.noite.sobrevivida";
	public static final String RECORDE = "devilsden_criaturas.noite.recorde";
	/** O título: entra em 0,5 s, fica 3,5 s, sai em 1 s (os tiques). */
	public static final int ENTRA = 10;
	public static final int FICA = 70;
	public static final int SAI = 20;

	private TitulosDaNoite() {
	}

	/** O relógio passou a hora {@code x} entre {@code antes} e {@code agora}, no mesmo dia (conta pura)? */
	public static boolean passou(long antes, long agora, int x) {
		return agora > antes && JanelaDaNoite.noite(antes) == JanelaDaNoite.noite(agora) && JanelaDaNoite.relogio(antes) < x
				&& JanelaDaNoite.relogio(agora) >= x && JanelaDaNoite.relogio(agora) - x < ParametrosDaNoite.SEGUNDO;
	}

	/** "Noite N". */
	public static void comeco(ServerPlayer jogador, int n) {
		mostrar(jogador, Component.translatable(COMECO, n), null);
	}

	/** "Noite N sobrevivida" e "recorde: M". */
	public static void fim(ServerPlayer jogador, int n, int recorde) {
		mostrar(jogador, Component.translatable(FIM, n), Component.translatable(RECORDE, recorde));
	}

	static void mostrar(ServerPlayer jogador, Component titulo, Component sub) {
		// o subtítulo do título anterior fica no cliente até ser limpo
		jogador.connection.send(new ClientboundClearTitlesPacket(false));
		jogador.connection.send(new ClientboundSetTitlesAnimationPacket(ENTRA, FICA, SAI));
		if (sub != null) {
			jogador.connection.send(new ClientboundSetSubtitleTextPacket(sub));
		}
		jogador.connection.send(new ClientboundSetTitleTextPacket(titulo));
	}
}
