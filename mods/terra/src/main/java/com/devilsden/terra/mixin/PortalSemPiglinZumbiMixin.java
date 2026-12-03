package com.devilsden.terra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.devilsden.terra.PortalDosBosses;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O portal dos bosses não põe piglin zumbi (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 3.4): o
 * {@code NetherPortalBlock.randomTick} (l. 50-65 do 1.20.1) põe um {@code ZOMBIFIED_PIGLIN} quando o tipo de dimensão é natural (o ermo é
 * cópia do overworld) e o doMobSpawning está ligado. É mob comum (a memória sem-mobs-comuns): onde a regra do portal vale, nada.
 */
@Mixin(NetherPortalBlock.class)
public class PortalSemPiglinZumbiMixin {
	@Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
	private void devilsden$semPiglinZumbi(BlockState estado, ServerLevel level, BlockPos pos, RandomSource sorte, CallbackInfo ci) {
		if (PortalDosBosses.ativo(level)) {
			ci.cancel();
		}
	}
}
