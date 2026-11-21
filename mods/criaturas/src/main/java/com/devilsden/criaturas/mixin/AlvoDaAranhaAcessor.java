package com.devilsden.criaturas.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * O ALVO GUARDADO DA NAVEGAÇÃO DA ARANHA (a V4, pacote 1, 20/11/2026; a família V-e): o {@code WallClimberNavigation} guarda o último destino
 * pedido ({@code pathToPosition}) e, sem caminho, empurra o controle de movimento até ele A CADA TIQUE, na velocidade de quando foi pedido
 * ({@code WallClimberNavigation.java:43-60}); o {@code stop()} não o apaga. A criatura que escala (o gene da V2, a navegação do abrigo) andava
 * no aviso, que é parado, e corria o bote na velocidade velha, para o canto do bloco do alvo (o 6º expresso: o escudo nunca desarmado). A
 * caça apaga o destino guardado quando assume o movimento ({@code Caca.pararANavegacao}); a sonda do abrigo ({@code MetasDoAbrigo.sondar})
 * o lê antes da busca e o repõe depois (o 11º expresso: o {@code createPath} também o guarda, :18-28).
 */
@Mixin(WallClimberNavigation.class)
public interface AlvoDaAranhaAcessor {
	@Accessor("pathToPosition")
	@Nullable
	BlockPos devilsden$getPathToPosition();

	@Accessor("pathToPosition")
	void devilsden$setPathToPosition(@Nullable BlockPos destino);
}
