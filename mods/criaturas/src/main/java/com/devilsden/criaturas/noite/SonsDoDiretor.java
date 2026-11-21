package com.devilsden.criaturas.noite;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * OS SONS DO DIRETOR (a V5, pacote 1, 20/11/2026): o gancho que a V6 (os sons da criatura) enche. O diretor toca, SÓ para o jogador da noite
 * (o pacote direto, não o mundo inteiro), o som orgânico dela: o chamado do crepúsculo (~60 s antes das 13.000), o som longe dos sinais, o
 * aviso antes da caçada (o som longe; o vento é da S2, pelo {@code Medo}) e o presságio da noite pesada. O som orgânico vem de gravação, nunca
 * do código (o plano, 3.0 item 14): até a V6, o gancho fica MUDO, e o registro diz "mudo até a V6". Os sinais do mundo (a porta, o metal, os
 * cacos, o móvel) não passam por aqui: são os sons do próprio bloco ({@link SinaisDaNoite}).
 * <p>
 * <b>O contrato com a V6:</b> no registro dela ({@code SonsDaCriatura.registrar()}), {@code SonsDoDiretor.definir(Som.CHAMADO, evento)} e
 * os outros. O volume que o diretor passa é o do desenho NO JOGO PURO e já cobre a distância (o alcance do som é 16 × o volume); o
 * {@link #tocar} o acerta pela lei do jogo de agora ({@link VolumeDoDiretor}: com o Sound Physics Remastered, o mesmo volume saía 6 dB mais
 * alto além de ~9 blocos; a revisão de 21/11/2026, a V6 achou).
 */
public final class SonsDoDiretor {
	/** Os sons que o diretor pede. */
	public enum Som {
		/** o chamado do crepúsculo, longe, ~60 s antes das 13.000 */
		CHAMADO,
		/** o som longe de um sinal */
		LONGE,
		/** o aviso antes da caçada (e da volta) */
		AVISO,
		/** o presságio da noite pesada, no pôr do sol */
		PRESSAGIO
	}

	private static final Map<Som, SoundEvent> SONS = new EnumMap<>(Som.class);

	private SonsDoDiretor() {
	}

	/** A V6 põe o som de cada pedido (null tira). */
	public static void definir(Som som, @Nullable SoundEvent evento) {
		if (evento == null) {
			SONS.remove(som);
		} else {
			SONS.put(som, evento);
		}
	}

	/** O som já existe (a V6 o pôs)? */
	public static boolean tem(Som som) {
		return SONS.containsKey(som);
	}

	/**
	 * Toca o som só para o jogador, no ponto; devolve se tocou (falso: mudo até a V6). O {@code volume} é o do jogo puro: sai acertado pela
	 * distância do ouvido do jogador ao ponto, para dar o mesmo nível com e sem o Sound Physics ({@link VolumeDoDiretor#naDistancia}).
	 */
	static boolean tocar(ServerPlayer jogador, Som som, Vec3 onde, float volume, float tom) {
		SoundEvent e = SONS.get(som);
		if (e == null) {
			return false;
		}
		float v = VolumeDoDiretor.naDistancia(volume, jogador.getEyePosition().distanceTo(onde));
		if (v <= 0.0F) {
			// além do alcance do desenho, com o Sound Physics: o som não sairia (o volume 0); nada a mandar
			return true;
		}
		jogador.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(e), SoundSource.HOSTILE, onde.x, onde.y, onde.z,
				v, tom, jogador.getRandom().nextLong()));
		return true;
	}
}
