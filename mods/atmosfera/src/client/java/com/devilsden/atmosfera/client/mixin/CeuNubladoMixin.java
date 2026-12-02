package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.atmosfera.CorDoCeu;
import com.devilsden.atmosfera.client.Ceu;
import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

/**
 * O céu fechado dos raios secos (pedido do dono, 04/10/2026: "o céu fica um pouco mais escuro, o céu
 * fecha e fica um pouco mais nublado"). O jogo só escurece o céu com chuva; aqui, sem chuva:
 * - o céu puxa para um cinza escuro;
 * - as nuvens ficam mais escuras;
 * - o dia fica mais escuro (a luz do céu que ilumina os blocos cai até 25%).
 * A força vem do Ceu.nublado() (0 a 1, entra em ~5 s). O clarão de cada raio continua o do jogo.
 * ⚑ No tipo do ermo (o Topo do Nether, etapa 1, 02/12/2026), o céu escurece para a própria cor × 0,45 em vez do cinza, com a mesma força:
 * o vermelho do bioma fica (CorDoCeu.ceuFechado).
 */
@Mixin(ClientLevel.class)
public class CeuNubladoMixin {
	@Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
	private void devilsden$ceuFechado(Vec3 posicao, float parcial, CallbackInfoReturnable<Vec3> retorno) {
		float n = Ceu.nublado();
		if (n <= 0.001F) {
			return;
		}
		Vec3 cor = retorno.getReturnValue();
		double[] fechado = CorDoCeu.ceuFechado(cor.x, cor.y, cor.z, n, DevilsDenTerra.ehTipoDoErmo((ClientLevel) (Object) this));
		retorno.setReturnValue(new Vec3(fechado[0], fechado[1], fechado[2]));
	}

	@Inject(method = "getCloudColor", at = @At("RETURN"), cancellable = true)
	private void devilsden$nuvensEscuras(float parcial, CallbackInfoReturnable<Vec3> retorno) {
		float n = Ceu.nublado();
		if (n > 0.001F) {
			retorno.setReturnValue(retorno.getReturnValue().scale(1.0 - 0.55 * n));
		}
	}

	@Inject(method = "getSkyDarken", at = @At("RETURN"), cancellable = true)
	private void devilsden$diaMaisEscuro(float parcial, CallbackInfoReturnable<Float> retorno) {
		float n = Ceu.nublado();
		if (n > 0.001F) {
			retorno.setReturnValue(retorno.getReturnValue() * (1.0F - 0.25F * n));
		}
	}
}
