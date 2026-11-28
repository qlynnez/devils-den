package com.devilsden.criaturas.mixin;

import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;
import com.devilsden.criaturas.goals.abrigo.MarcaDoPosto;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * A MARCA DO POSTO NO PÔR (a V4, pacote 2; a família V-f): todo bloco que o JOGADOR põe pelo item ({@code BlockItem.place},
 * {@code BlockItem.java:55}) fica marcado no anexo do chunk ({@link MarcaDoPosto}). O {@code @WrapOperation} no {@code placeBlock} pega o
 * lugar e o estado exatos (as subclasses que trocam o {@code placeBlock}, a porta e a planta alta, passam por aqui) e só marca se o bloco
 * entrou. Sem jogador (o dispensador), nada se marca: o erro a favor do jogador.
 * <p>
 * Desde a J4 (26/11/2026), a luz que queima (a tocha, a lanterna, a abóbora acesa) posta pelo jogador ganha aqui o relógio
 * ({@link LuzesQueApagam#aoPor}).
 */
@Mixin(BlockItem.class)
public abstract class BlocoPostoMixin {
	@WrapOperation(method = "place", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean devilsden$marcarOPosto(BlockItem item, BlockPlaceContext contexto, BlockState estado, Operation<Boolean> original) {
		boolean pos = original.call(item, contexto, estado);
		if (pos) {
			MarcaDoPosto.aoPor(contexto.getLevel(), contexto.getPlayer(), contexto.getClickedPos(), estado);
			LuzesQueApagam.aoPor(contexto.getLevel(), contexto.getPlayer(), contexto.getClickedPos(), estado);
		}
		return pos;
	}
}
