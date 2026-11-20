package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.atmosfera.client.vento.MotorDoVento;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.Music;

/**
 * A música do jogo à noite sai (a S2 da Alpha jogável, o pacote 2, 20/11/2026; a Q28): a música que o jogo escolhe agora
 * ({@code Minecraft.getSituationalMusic}, lida pelo {@code MusicManager} a cada tique) vira a música vazia ({@code SoundEvents.EMPTY})
 * do pôr do sol ao fim da noite, e nenhuma nova começa no fim da tarde. A decisão é do {@link MotorDoVento#musica} (as janelas em
 * {@code MusicaDaNoite}); de dia, nada muda.
 */
@Mixin(Minecraft.class)
public class MusicaDaNoiteMixin {
	@Inject(method = "getSituationalMusic", at = @At("RETURN"), cancellable = true)
	private void devilsden$musicaDaNoite(CallbackInfoReturnable<Music> cir) {
		Music original = cir.getReturnValue();
		Music trocada = MotorDoVento.musica((Minecraft) (Object) this, original);
		if (trocada != original) {
			cir.setReturnValue(trocada);
		}
	}
}
