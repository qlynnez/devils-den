package com.devilsden.criaturas.mixin;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarvedPumpkinBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NENHUM GOLEM no mundo do Devils Den (a regra do dono, "nenhum mob comum", a memória sem-mobs-comuns; a revisão da J4, 28/11/2026): a
 * abóbora entalhada chama o golem de neve ou de ferro ao ser posta ({@code CarvedPumpkinBlock.onPlace} → {@code trySpawnGolem}), e a
 * abóbora acesa que apaga (o {@code LuzesQueApagam}) volta a ser a entalhada pelo mesmo caminho: os 2 blocos de neve ou o T de ferro montados
 * debaixo dela depois de acesa dariam o golem 10 a 15 min depois. O {@code SemMobsComunsMixin} da Terra cobre só os 5 geradores do mundo
 * (o phantom, a patrulha, o gato, o cerco, o mercador). Aqui, no mundo gerado com o nosso terreno, o golem não nasce; em outro mundo, o jogo
 * segue igual.
 */
@Mixin(CarvedPumpkinBlock.class)
public abstract class SemGolemDaAboboraMixin {
	@Inject(method = "trySpawnGolem", at = @At("HEAD"), cancellable = true)
	private void devilsden$semGolem(Level level, BlockPos pos, CallbackInfo ci) {
		if (level instanceof ServerLevel servidor && DevilsDenTerra.ehMundoDevilsDen(servidor)) {
			ci.cancel();
		}
	}
}
