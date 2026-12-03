package com.devilsden.terra.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * O Nether desligado: o servidor de um mundo do Devils Den diz que o Nether está desligado, como a opção allow-nether=false dos servidores.
 * O jogo então não leva ninguém para lá, nem por um portal colocado com comando.
 * <p>
 * A parte 1 era o NetherDesligadoMixin (nenhum portal acendia), que saiu na etapa 5 do Topo do Nether, 03/12/2026: o portal acende com a
 * obsidiana dos bosses e a vitória não passa pelo Nether (o PortalDaVitoriaMixin: nenhuma entidade viaja). Esta é a SEGUNDA trava. No
 * servidor dedicado o {@code isNetherEnabled} é outro ({@code DedicatedServer}, sem o super): o {@link DedicadoSemNetherMixin} faz o mesmo lá.
 */
@Mixin(MinecraftServer.class)
public class ServidorSemNetherMixin {
	@Inject(method = "isNetherEnabled", at = @At("HEAD"), cancellable = true)
	private void devilsden$netherDesligado(CallbackInfoReturnable<Boolean> retorno) {
		ServerLevel mundo = ((MinecraftServer) (Object) this).overworld();
		if (mundo != null && DevilsDenTerra.ehMundoDevilsDen(mundo)) {
			retorno.setReturnValue(false);
		}
	}
}
