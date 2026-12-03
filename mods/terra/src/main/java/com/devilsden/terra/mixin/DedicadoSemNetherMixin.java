package com.devilsden.terra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.level.ServerLevel;

/**
 * O Nether desligado no SERVIDOR DEDICADO (o Topo do Nether, etapa 5, 03/12/2026; a correção do crítico na especificação 05-etapa5): o
 * {@code DedicatedServer.isNetherEnabled} (l. 290-292 do 1.20.1) devolve o allow-nether do server.properties SEM chamar o do
 * {@code MinecraftServer}, então o {@link ServidorSemNetherMixin} nunca rodava no dedicado. A mesma resposta aqui: num mundo do Devils
 * Den, o Nether desligado. É a segunda trava; a primeira é o PortalDaVitoriaMixin (nenhuma entidade viaja).
 */
@Mixin(DedicatedServer.class)
public class DedicadoSemNetherMixin {
	@Inject(method = "isNetherEnabled", at = @At("HEAD"), cancellable = true)
	private void devilsden$netherDesligado(CallbackInfoReturnable<Boolean> retorno) {
		ServerLevel mundo = ((DedicatedServer) (Object) this).overworld();
		if (mundo != null && DevilsDenTerra.ehMundoDevilsDen(mundo)) {
			retorno.setReturnValue(false);
		}
	}
}
