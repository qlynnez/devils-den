package com.devilsden.terra.mixin;

import com.devilsden.terra.fluido.FluidosTerra;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Água contaminada e radioativa NÃO enchem frasco ("não potável", pedido do dono).
 *
 * Sem isto, o frasco perguntaria só "é da família água?", e as águas do ermo estão nessa família
 * (é o que lhes dá o comportamento de água). O frasco viraria "frasco de água" LIMPA: lavagem de
 * água suja de graça. Aqui, se o fluido for da tag devilsden_terra:nao_potavel, o frasco responde
 * que não é água.
 */
@Mixin(BottleItem.class)
public class GarrafaNaoPotavelMixin {
	@WrapOperation(method = "use", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/material/FluidState;is(Lnet/minecraft/tags/TagKey;)Z"))
	private boolean devilsden$naoPotavel(FluidState estado, TagKey<Fluid> tag, Operation<Boolean> original) {
		return !estado.is(FluidosTerra.NAO_POTAVEL) && original.call(estado, tag);
	}
}
