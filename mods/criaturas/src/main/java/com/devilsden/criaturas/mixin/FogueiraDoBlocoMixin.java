package com.devilsden.criaturas.mixin;

import com.devilsden.criaturas.goals.abrigo.Fogueiras;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A LENHA NA FOGUEIRA (a V4, pacote 2; a família V-f): o clique com a tora, a tábua ou o carvão na fogueira soma lenha, antes do jogo (que
 * só assa comida, {@code CampfireBlock.java:69-87}, e deixaria o item pôr o bloco da tora). Sem lenha na mão, o jogo segue igual.
 */
@Mixin(CampfireBlock.class)
public abstract class FogueiraDoBlocoMixin {
	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void devilsden$lenha(BlockState estado, Level level, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult acerto,
			CallbackInfoReturnable<InteractionResult> cir) {
		InteractionResult r = Fogueiras.porLenha(level, pos, jogador, mao);
		if (r != null) {
			cir.setReturnValue(r);
		}
	}
}
