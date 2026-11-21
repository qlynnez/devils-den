package com.devilsden.criaturas.mixin;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.som.QuebraCalada;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A QUEBRA CALADA DA SILENCIOSA (a 3ª onda da revisão independente, 21/11/2026; o pacote da V6, a família V-som): todo evento de nível do
 * servidor ({@code ServerLevel.levelEvent}, o caminho do {@code Level.destroyBlock}: o bloco que quebra por tabela manda o 2001 por aqui,
 * {@code ServerLevel.java:947-951}) passa pelo {@link QuebraCalada#desviar} antes do envio do jogo. Fora da zona da silenciosa (o
 * {@link QuebraCalada#tirar}), sai na 1ª linha, e o jogo segue igual.
 */
@Mixin(ServerLevel.class)
public abstract class QuebraCaladaMixin {
	@Inject(method = "levelEvent(Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/core/BlockPos;I)V", at = @At("HEAD"),
			cancellable = true)
	private void devilsden$quebraCalada(@Nullable Player quem, int tipo, BlockPos pos, int dado, CallbackInfo ci) {
		if (QuebraCalada.desviar((ServerLevel) (Object) this, tipo, pos, dado)) {
			ci.cancel();
		}
	}
}
