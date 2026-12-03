package com.devilsden.terra.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.devilsden.terra.PortalDosBosses;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.portal.PortalShape;

/**
 * O portal dos bosses, a moldura (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 3.2): as 5 leituras do campo
 * {@code FRAME} do {@code PortalShape} (no 1.20.1: o {@code getDistanceUntilEdgeAboveFrame}, l. 98 e 105; o {@code hasTopFrame}, l. 122; o
 * {@code getDistanceUntilTop}, l. 133 e 138) passam a ler o {@link PortalDosBosses#MOLDURA}. O {@code require = 5} e o {@code allow = 5}
 * são a trava: se uma versão do jogo (ou outro mod) mudar as leituras, o jogo não abre, em vez de um portal com a regra pela metade.
 * Substitui o NetherDesligadoMixin (03/10/2026 a 03/12/2026), que não deixava portal nenhum acender.
 */
@Mixin(PortalShape.class)
public class PortalDosBossesMixin {
	@ModifyExpressionValue(method = {"getDistanceUntilEdgeAboveFrame", "hasTopFrame", "getDistanceUntilTop"},
			at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
					target = "Lnet/minecraft/world/level/portal/PortalShape;FRAME:Lnet/minecraft/world/level/block/state/BlockBehaviour$StatePredicate;"),
			require = 5, allow = 5)
	private BlockBehaviour.StatePredicate devilsden$moldura(BlockBehaviour.StatePredicate original) {
		return PortalDosBosses.MOLDURA;
	}
}
