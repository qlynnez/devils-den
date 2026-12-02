package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.atmosfera.CorDoCeu;
import com.devilsden.terra.DevilsDenTerra;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.multiplayer.ClientLevel;

/**
 * O CÉU DO TOPO DO NETHER no cliente (a etapa 1, 02/12/2026; a especificação, 2.4, 4.1 e as correções dos críticos), só no tipo do ermo:
 * <ul>
 * <li>sem estrelas: o {@code getStarBrightness} devolve 0 (o renderSky pula o starBuffer);</li>
 * <li>a noite com o piso: o {@code h} do {@code getSkyColor} (o único {@code Mth.clamp} do método) nunca fica abaixo de 6% (o céu nunca
 * preto: a cor do bioma escalada);</li>
 * <li>a chuva e a trovoada do jogo deixam de puxar o céu para o cinza: o {@code getSkyColor} lê a chuva e a trovoada como 0 na mistura do
 * jogo, e elas entram como escala da própria cor ({@link CorDoCeu#escalaDoCeu}, com a força de hoje).</li>
 * </ul>
 * O clarão do raio continua o do jogo (fora desta etapa).
 */
@Mixin(ClientLevel.class)
public class CeuDoErmoMixin {
	@Inject(method = "getStarBrightness", at = @At("RETURN"), cancellable = true)
	private void devilsden$semEstrelas(float parcial, CallbackInfoReturnable<Float> retorno) {
		if (DevilsDenTerra.ehTipoDoErmo((ClientLevel) (Object) this)) {
			retorno.setReturnValue(0.0F);
		}
	}

	@ModifyExpressionValue(method = "getSkyColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F"))
	private float devilsden$escalaDoCeu(float h, @Local(argsOnly = true) float parcial) {
		ClientLevel nivel = (ClientLevel) (Object) this;
		if (!DevilsDenTerra.ehTipoDoErmo(nivel)) {
			return h;
		}
		return CorDoCeu.escalaDoCeu(h, nivel.getRainLevel(parcial), nivel.getThunderLevel(parcial));
	}

	@ModifyExpressionValue(method = "getSkyColor", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
	private float devilsden$semChuvaCinza(float chuva) {
		return DevilsDenTerra.ehTipoDoErmo((ClientLevel) (Object) this) ? 0.0F : chuva;
	}

	@ModifyExpressionValue(method = "getSkyColor", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/multiplayer/ClientLevel;getThunderLevel(F)F"))
	private float devilsden$semTrovoadaCinza(float trovoada) {
		return DevilsDenTerra.ehTipoDoErmo((ClientLevel) (Object) this) ? 0.0F : trovoada;
	}
}
