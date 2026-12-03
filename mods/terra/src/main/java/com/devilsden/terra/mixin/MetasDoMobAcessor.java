package com.devilsden.terra.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * As metas do {@code Mob} (os campos {@code protected final}, l. 96-97 no 1.20.1), para o diretor do Nether instalar a meta da noite no
 * wither skeleton e no ghast marcados (o Topo do Nether, etapa 4, a seção 3.4).
 */
@Mixin(Mob.class)
public interface MetasDoMobAcessor {
	@Accessor("goalSelector")
	GoalSelector devilsden$metas();

	@Accessor("targetSelector")
	GoalSelector devilsden$alvos();
}
