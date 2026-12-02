package com.devilsden.atmosfera.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.atmosfera.ciclo.Ciclo;
import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelTimeAccess;

/**
 * O CICLO 50/50 (o Topo do Nether, etapa 1, 02/12/2026; a especificação, seção 3.2). O {@code getTimeOfDay(float)} é o método default da
 * interface {@code LevelTimeAccess} (nem o Level, nem o ClientLevel, nem o ServerLevel o sobrescrevem), e todos os leitores passam por ele:
 * o getSunAngle, o updateSkyBrightness (a luz e o isDay do servidor), o getSkyDarken, o getSkyColor, o getCloudColor e o getStarBrightness
 * do cliente, o FogRenderer, o LevelRenderer e o Iris. Nos níveis do tipo do ermo, a curva vira a do {@link Ciclo#tempoDoDia}; o resto
 * (os mundos de antes, o Superplano dos GameTests, o Nether e o End) segue a do jogo. O {@code instanceof Level} deixa de fora o
 * WorldGenRegion (a geração).
 */
@Mixin(LevelTimeAccess.class)
public interface CicloMeioAMeioMixin {
	@Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
	private void devilsden$cicloMeioAMeio(float parcial, CallbackInfoReturnable<Float> retorno) {
		if ((Object) this instanceof Level nivel && DevilsDenTerra.ehTipoDoErmo(nivel)) {
			retorno.setReturnValue(Ciclo.tempoDoDia(nivel.dayTime()));
		}
	}
}
