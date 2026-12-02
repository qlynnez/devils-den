package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.atmosfera.CorDoCeu;
import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;

/**
 * A NEBLINA DA NOITE no tipo do ermo (o Topo do Nether, etapa 1, 02/12/2026; a especificação, 2.3 e 2.4): o overworld escurece o R e o G
 * da neblina com (y·0,94 + 0,06) e o B com (y·0,91 + 0,09), o que puxa a noite para o azul e derruba o vermelho (o R/B do ermo cai de
 * 2,23 para 1,49). No ermo, os 3 canais escurecem por igual, e as razões da cor do bioma ficam. Segue sendo o efeito do overworld
 * (SkyType.NORMAL): o disco do céu fica. A chuva na neblina está no {@code NeblinaMixin}.
 */
@Mixin(DimensionSpecialEffects.OverworldEffects.class)
public class NeblinaDaNoiteMixin {
	@Inject(method = "getBrightnessDependentFogColor", at = @At("HEAD"), cancellable = true)
	private void devilsden$neblinaPorIgual(Vec3 cor, float claridade, CallbackInfoReturnable<Vec3> retorno) {
		if (DevilsDenTerra.ehTipoDoErmo(Minecraft.getInstance().level)) {
			retorno.setReturnValue(cor.scale(CorDoCeu.escalaDaNeblina(claridade)));
		}
	}
}
