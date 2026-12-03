package com.devilsden.terra.mixin;

import com.devilsden.terra.RegrasDoNether;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O GHAST SEM FOGO (o Topo do Nether, etapa 2, 02/12/2026; a decisão 6 da especificação: a lore, "sem fogo", e a decoração aprovada). A
 * bola de fogo grande ({@code LargeFireball.onHit}) explode com o fogo e a quebra de blocos pela regra mobGriefing; no tipo do ermo
 * ({@link RegrasDoNether#ativo}) a explosão sai sem fogo e sem quebrar bloco ({@code ExplosionInteraction.NONE}, o KEEP). O dano nas
 * entidades (a explosão e o golpe direto do {@code onHitEntity}) fica como o jogo.
 */
@Mixin(LargeFireball.class)
public abstract class GhastSemFogoMixin {
	@WrapOperation(method = "onHit", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
	private Explosion devilsden$semFogo(Level level, Entity fonte, double x, double y, double z, float forca, boolean fogo,
			Level.ExplosionInteraction interacao, Operation<Explosion> original) {
		if (RegrasDoNether.ativo(level)) {
			return original.call(level, fonte, x, y, z, forca, false, Level.ExplosionInteraction.NONE);
		}
		return original.call(level, fonte, x, y, z, forca, fogo, interacao);
	}
}
