package com.devilsden.atmosfera.client.vento;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/**
 * Um som do motor do vento que toca sem posição, na cabeça do jogador (a S2 da Alpha jogável, o pacote 2, 20/11/2026): um segmento da
 * cama, uma gêmea de dentro ou um laço do assobio. O motor ajusta o volume e o tom a cada tique ({@link #ajustar}); o jogo os aplica no
 * canal no tique seguinte ({@code SoundEngine.tickNonPaused}).
 * <ul>
 * <li>Relativo, na origem, sem atenuação: o fundo, como o laço do bioma do jogo.</li>
 * <li>Começa mesmo mudo ({@link #canStartSilent}): a gêmea começa no MESMO tique da sua cama, também ao ar livre (o volume 0), para
 * estar no compasso quando o jogador entrar.</li>
 * <li>O evento vem do sounds.json pelo id (não precisa estar no registro de eventos: o jogo resolve pelo nome).</li>
 * </ul>
 */
final class SomDoVento extends AbstractTickableSoundInstance {
	SomDoVento(ResourceLocation evento, boolean laco) {
		super(SoundEvent.createVariableRangeEvent(evento), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
		this.looping = laco;
		this.delay = 0;
		this.relative = true;
		this.attenuation = SoundInstance.Attenuation.NONE;
		this.x = 0.0;
		this.y = 0.0;
		this.z = 0.0;
		this.volume = 0F;
		this.pitch = 1F;
	}

	/** O volume (0 a 1) e o tom (0,5 a 2, o limite do jogo) agora. */
	void ajustar(float volume, float tom) {
		this.volume = Mth.clamp(volume, 0F, 1F);
		this.pitch = Mth.clamp(tom, 0.5F, 2F);
	}

	float volumeAgora() {
		return this.volume;
	}

	float tomAgora() {
		return this.pitch;
	}

	/** Marca para parar (o jogo tira no próximo tique sem pausa). */
	void parar() {
		this.stop();
	}

	@Override
	public void tick() {
	}

	@Override
	public boolean canStartSilent() {
		return true;
	}
}
