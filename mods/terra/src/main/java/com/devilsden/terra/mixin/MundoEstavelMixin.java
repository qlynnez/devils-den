package com.devilsden.terra.mixin;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.WorldDimensions;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O mundo do Devils Den é "estável" para o jogo.
 *
 * Sem isto, o Minecraft 1.20.1 chama de "experimental" todo overworld cuja lista de biomas não é a
 * dele (WorldDimensions.isStableOverworld), e então: avisa "configurações experimentais" ao criar o
 * mundo e pede BACKUP toda vez que o mundo é aberto. Achado em 03/10/2026, quando o roteiro de teste
 * travou na tela de backup. O critério é estreito de propósito: só o overworld gerado com o NOSSO
 * terreno (devilsden_terra:ermo) passa a contar como estável.
 */
@Mixin(WorldDimensions.class)
public class MundoEstavelMixin {
	@Inject(method = "isStableOverworld", at = @At("HEAD"), cancellable = true)
	private static void devilsden$nossoTerrenoEEstavel(LevelStem levelStem, CallbackInfoReturnable<Boolean> cir) {
		if (levelStem.generator() instanceof NoiseBasedChunkGenerator gerador && gerador.stable(DevilsDenTerra.TERRENO)) {
			cir.setReturnValue(true);
		}
	}
}
