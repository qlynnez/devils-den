package com.devilsden.terra.mixin;

import java.util.Optional;

import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.RegrasDoNether;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.hoglin.HoglinAi;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O HOGLIN À NOITE (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 3.2). As mesmas duas injeções do
 * {@link NoiteDoNetherPiglinMixin}, no {@code HoglinAi} (conferidas no 1.20.1: o {@code findNearestValidAttackTarget} da l. 167 e o
 * {@code wasHurtBy} da l. 190). O revide do hoglin contra o jogador vem do {@code ATTACK_TARGET} que o {@code wasHurtBy} do jogo grava (a
 * luta dele não pergunta o {@code findNearestValidAttackTarget}) por 200 tiques; o condutor o deixa ficar pela janela do revide
 * ({@link NoiteDoNether#feridoPorJogador}, gravada aqui no HEAD: a revisão de 03/12/2026, antes o {@code getLastHurtByMob} o cortava em 100
 * tiques). Contra o pesadelo, nada.
 */
@Mixin(HoglinAi.class)
public abstract class NoiteDoNetherHoglinMixin {
	@Inject(method = "findNearestValidAttackTarget", at = @At("RETURN"), cancellable = true)
	private static void devilsden$soOPermitido(Hoglin hoglin, CallbackInfoReturnable<Optional<? extends LivingEntity>> cir) {
		Optional<? extends LivingEntity> alvo = cir.getReturnValue();
		if (alvo.isPresent() && RegrasDoNether.marcado(hoglin) && RegrasDoNether.ativo(hoglin.level())
				&& !NoiteDoNether.alvoPermitido(hoglin, alvo.get())) {
			cir.setReturnValue(Optional.empty());
		}
	}

	@Inject(method = "wasHurtBy", at = @At("HEAD"), cancellable = true)
	private static void devilsden$naoRevidaOPesadelo(Hoglin hoglin, LivingEntity atacante, CallbackInfo ci) {
		if (RegrasDoNether.pesadelo(atacante) && RegrasDoNether.marcado(hoglin) && RegrasDoNether.ativo(hoglin.level())) {
			NoiteDoNether.feridoPorPesadelo(hoglin, atacante);
			ci.cancel();
		}
		if (atacante instanceof Player jogador && RegrasDoNether.marcado(hoglin) && RegrasDoNether.ativo(hoglin.level())) {
			// a revisão de 03/12/2026: o revide pela janela própria (o getLastHurtByMob some em 100 tiques)
			NoiteDoNether.feridoPorJogador(hoglin, jogador);
		}
	}
}
