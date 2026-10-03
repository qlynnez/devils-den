package com.devilsden.terra.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.portal.PortalShape;

/**
 * O Nether desligado, parte 1: no mundo do Devils Den, nenhum portal acende. O dono decidiu em
 * 03/10/2026 que o Nether "será desligado completamente, impossibilitando o acesso". Sem portal,
 * também não nascem piglins zumbis nele (que seriam mob comum). A parte 2 é o
 * ServidorSemNetherMixin.
 */
@Mixin(PortalShape.class)
public class NetherDesligadoMixin {
	@Inject(method = "findEmptyPortalShape", at = @At("HEAD"), cancellable = true)
	private static void devilsden$semPortal(LevelAccessor level, BlockPos pos, Direction.Axis eixo,
			CallbackInfoReturnable<Optional<PortalShape>> retorno) {
		if (level instanceof ServerLevel servidor && DevilsDenTerra.ehMundoDevilsDen(servidor)) {
			retorno.setReturnValue(Optional.empty());
		}
	}
}
