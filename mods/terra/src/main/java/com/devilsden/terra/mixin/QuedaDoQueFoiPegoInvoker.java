package com.devilsden.terra.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * A queda do que o mob pegou (o Topo do Nether, etapa 4, a seção 5.2): o {@code Mob.dropCustomDeathLoot(DamageSource, int, boolean)} (l. 865 no
 * 1.20.1). Com o {@code bl} falso, o {@code Mob} solta só o equipamento com a chance de queda acima de 1 (o que ele pegou do chão: o
 * {@code setItemSlotAndDropWhenKilled}, l. 568-571, a garante), e o {@code Piglin} solta o inventário de 8 (a l. 164). A chamada é virtual: a
 * do {@code Piglin} vale.
 */
@Mixin(Mob.class)
public interface QuedaDoQueFoiPegoInvoker {
	@Invoker("dropCustomDeathLoot")
	void devilsden$soltarOQuePegou(DamageSource fonte, int saque, boolean peloJogador);
}
