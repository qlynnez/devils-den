package com.devilsden.terra.mixin;

import java.util.Optional;

import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O PIGLIN À NOITE (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 3.2, com a correção "sempre hostil"). Duas
 * injeções no {@code PiglinAi} (conferidas no 1.20.1), só com {@link RegrasDoNether#ativo} e o piglin MARCADO pelo diretor:
 * <ul>
 * <li>{@code findNearestValidAttackTarget} (l. 495), no RETORNO: na fuga só fica o alvo permitido ({@link NoiteDoNether#alvoPermitido}: o
 * jogador do revide, o {@code ANGRY_AT} que o {@code maybeRetaliate} grava quando o jogador bate, e, abrigado, o jogador a até 6). O nemesis
 * (o wither skeleton), o hoglin da caça e o jogador novo saem. É o que o {@code StartAttacking} do ocioso e o
 * {@code StopAttackingIfTargetInvalid} da luta (o {@code isNearestValidAttackTarget}) usam;</li>
 * <li>{@code wasHurtBy} (l. 550), no HEAD: o atacante na tag {@code #devilsden_terra:pesadelos} não é revidado (nem os vizinhos chamados:
 * o {@code broadcastAngerTarget}); o piglin busca outro abrigo, longe dele.</li>
 * </ul>
 */
@Mixin(PiglinAi.class)
public abstract class NoiteDoNetherPiglinMixin {
	@Inject(method = "findNearestValidAttackTarget", at = @At("RETURN"), cancellable = true)
	private static void devilsden$soOPermitido(Piglin piglin, CallbackInfoReturnable<Optional<? extends LivingEntity>> cir) {
		Optional<? extends LivingEntity> alvo = cir.getReturnValue();
		if (alvo.isPresent() && RegrasDoNether.marcado(piglin) && RegrasDoNether.ativo(piglin.level())
				&& !NoiteDoNether.alvoPermitido(piglin, alvo.get())) {
			cir.setReturnValue(Optional.empty());
		}
	}

	@Inject(method = "wasHurtBy", at = @At("HEAD"), cancellable = true)
	private static void devilsden$naoRevidaOPesadelo(Piglin piglin, LivingEntity atacante, CallbackInfo ci) {
		if (RegrasDoNether.pesadelo(atacante) && RegrasDoNether.marcado(piglin) && RegrasDoNether.ativo(piglin.level())) {
			NoiteDoNether.feridoPorPesadelo(piglin, atacante);
			ci.cancel();
		}
		if (atacante instanceof Player jogador && RegrasDoNether.marcado(piglin) && RegrasDoNether.ativo(piglin.level())) {
			// a revisão de 03/12/2026: o revide pela janela própria (o getLastHurtByMob some em 100 tiques)
			NoiteDoNether.feridoPorJogador(piglin, jogador);
		}
	}
}
