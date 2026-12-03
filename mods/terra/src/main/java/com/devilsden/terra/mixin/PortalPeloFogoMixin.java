package com.devilsden.terra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.devilsden.terra.BlocosTerra;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O portal dos bosses, o isqueiro de qualquer face (o Topo do Nether, etapa 5, 03/12/2026; a correção do crítico na especificação 05-etapa5,
 * seção 4): o {@code BaseFireBlock.isPortal} (l. 184-193 do 1.20.1), que deixa o fogo nascer no ar ao lado da moldura quando ele acenderia um
 * portal, pergunta pela obsidiana do jogo DIRETO ({@code is(Blocks.OBSIDIAN)}), fora das 5 leituras do {@code FRAME}. Sem isto, o quadro dos
 * bosses só acenderia clicando no topo do bloco de baixo. Aqui a pergunta aceita também a dos bosses; quem decide se o quadro serve continua
 * sendo o {@code PortalShape.findEmptyPortalShape} logo abaixo (com a {@code PortalDosBosses.MOLDURA}).
 */
@Mixin(BaseFireBlock.class)
public class PortalPeloFogoMixin {
	@WrapOperation(method = "isPortal", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"), require = 1)
	private static boolean devilsden$vizinhoDaMoldura(BlockState estado, Block bloco, Operation<Boolean> original) {
		return original.call(estado, bloco) || estado.is(BlocosTerra.OBSIDIANA_DOS_BOSSES);
	}
}
