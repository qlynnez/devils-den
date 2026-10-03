package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.devilsden.atmosfera.client.Ceu;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.GameRenderer;

/**
 * O tremor da câmera (terremoto e grande erupção): antes do balanço de quando o jogador leva dano,
 * a câmera gira e desliza um pouco, numa mistura de ondas rápidas (parece aleatório, mas é suave).
 * A força vem do Ceu (0 a 1). Vale com ou sem a opção "balanço da visão" ligada.
 */
@Mixin(GameRenderer.class)
public class TremorMixin {
	@Shadow
	private int tick;

	@Inject(method = "bobHurt", at = @At("HEAD"))
	private void devilsden$tremor(PoseStack pose, float parcial, CallbackInfo ci) {
		float forca = Ceu.tremor();
		if (forca <= 0.001F) {
			return;
		}
		float t = this.tick + parcial;
		float giro = (float) (Math.sin(t * 1.9) * 0.6 + Math.sin(t * 3.7) * 0.4) * 1.6F * forca;
		float lado = (float) (Math.sin(t * 2.3) * 0.6 + Math.sin(t * 5.1) * 0.4) * 0.03F * forca;
		float cima = (float) (Math.sin(t * 2.9) * 0.6 + Math.sin(t * 4.3) * 0.4) * 0.03F * forca;
		pose.translate(lado, cima, 0.0F);
		pose.mulPose(Axis.ZP.rotationDegrees(giro));
	}
}
