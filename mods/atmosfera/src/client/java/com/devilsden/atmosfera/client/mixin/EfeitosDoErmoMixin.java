package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;

/**
 * Os efeitos do céu do overworld que somem no tipo do ermo (o Topo do Nether, etapa 1, 02/12/2026; a especificação, 4.1 item 3):
 * <ul>
 * <li>o brilho do nascer e do pôr ({@code getSunriseColor} nulo): some o leque laranja e o tom laranja da neblina olhando para o sol;</li>
 * <li>as nuvens brancas do jogo ({@code getCloudHeight} NaN, que o renderClouds não desenha): o céu fica uniforme, "sempre fechado",
 * igual ao do shader, que já tem as nuvens desligadas.</li>
 * </ul>
 * O tipo segue com o effects do overworld: o disco do céu fica (a sonda do shader depende dele).
 */
@Mixin(DimensionSpecialEffects.class)
public class EfeitosDoErmoMixin {
	@Inject(method = "getSunriseColor", at = @At("HEAD"), cancellable = true)
	private void devilsden$semNascer(float tempo, float parcial, CallbackInfoReturnable<float[]> retorno) {
		if (DevilsDenTerra.ehTipoDoErmo(Minecraft.getInstance().level)) {
			retorno.setReturnValue(null);
		}
	}

	@Inject(method = "getCloudHeight", at = @At("HEAD"), cancellable = true)
	private void devilsden$semNuvens(CallbackInfoReturnable<Float> retorno) {
		if (DevilsDenTerra.ehTipoDoErmo(Minecraft.getInstance().level)) {
			retorno.setReturnValue(Float.NaN);
		}
	}
}
