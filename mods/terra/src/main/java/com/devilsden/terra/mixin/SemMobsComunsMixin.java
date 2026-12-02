package com.devilsden.terra.mixin;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.VillageSiege;
import net.minecraft.world.entity.npc.CatSpawner;
import net.minecraft.world.entity.npc.WanderingTraderSpawner;
import net.minecraft.world.level.levelgen.PatrolSpawner;
import net.minecraft.world.level.levelgen.PhantomSpawner;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Nenhum mob comum no mundo do Devils Den (decisão do dono, memória sem-mobs-comuns).
 *
 * Os biomas já nascem com a lista de spawns vazia, mas cinco geradores do jogo criam mobs FORA dos
 * biomas: phantom (insônia), patrulha de saqueadores, gato, cerco a vila e mercador ambulante. Os
 * cinco têm o mesmo {@code tick(ServerLevel, boolean, boolean)}; aqui ele não faz nada quando o mundo
 * é gerado com o NOSSO terreno. Em qualquer outro mundo (um mundo comum, o Nether) tudo segue normal.
 * <p>
 * Nenhum mob comum; os 4 do Nether (o piglin, o hoglin, o wither skeleton e o ghast) entram pelo DiretorDoNether das Ruínas, e não pelos
 * biomas nem por estes geradores (o Topo do Nether, etapa 2, 02/12/2026).
 */
@Mixin({PhantomSpawner.class, PatrolSpawner.class, CatSpawner.class, VillageSiege.class, WanderingTraderSpawner.class})
public class SemMobsComunsMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void devilsden$semMobsComuns(ServerLevel level, boolean hostis, boolean pacificos, CallbackInfoReturnable<Integer> cir) {
		if (DevilsDenTerra.ehMundoDevilsDen(level)) {
			cir.setReturnValue(0);
		}
	}
}
