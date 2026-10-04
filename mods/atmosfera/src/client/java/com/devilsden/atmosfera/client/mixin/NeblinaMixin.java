package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.devilsden.atmosfera.client.Ceu;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;

/**
 * A neblina do Devils Den por cima da do jogo: depois que o jogo calcula até onde se vê e a cor da
 * neblina, muda o começo e o fim dela e puxa a cor conforme o Ceu (manhã, tempestades, cinzas, céu
 * fechado). Debaixo de teto, a neblina começa na parede (Ceu.neblina). Debaixo d'água, na lava, na
 * neve em pó e com cegueira, o jogo decide sozinho.
 */
@Mixin(FogRenderer.class)
public class NeblinaMixin {
	@Shadow
	private static float fogRed;
	@Shadow
	private static float fogGreen;
	@Shadow
	private static float fogBlue;

	@Inject(method = "setupFog", at = @At("RETURN"))
	private static void devilsden$neblina(Camera camera, FogRenderer.FogMode modo, float distancia, boolean grossa, float parcial, CallbackInfo ci) {
		if (!Ceu.algumEfeito() || !devilsden$podeMudar(camera)) {
			return;
		}
		float[] neblina = Ceu.neblina(RenderSystem.getShaderFogStart(), RenderSystem.getShaderFogEnd());
		RenderSystem.setShaderFogStart(neblina[0]);
		RenderSystem.setShaderFogEnd(neblina[1]);
	}

	@Inject(method = "setupColor", at = @At("RETURN"))
	private static void devilsden$cor(Camera camera, float parcial, ClientLevel level, int distancia, float escuro, CallbackInfo ci) {
		if (!Ceu.algumEfeito() || !devilsden$podeMudar(camera)) {
			return;
		}
		float[] cor = Ceu.cor(fogRed, fogGreen, fogBlue);
		fogRed = cor[0];
		fogGreen = cor[1];
		fogBlue = cor[2];
		RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
	}

	private static boolean devilsden$podeMudar(Camera camera) {
		if (camera.getFluidInCamera() != FogType.NONE) {
			return false;
		}
		Entity entidade = camera.getEntity();
		return !(entidade instanceof LivingEntity vivo) || !(vivo.hasEffect(MobEffects.BLINDNESS) || vivo.hasEffect(MobEffects.DARKNESS));
	}
}
