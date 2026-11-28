package com.devilsden.criaturas.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.devilsden.criaturas.client.SustoNaTela;

import net.minecraft.client.MouseHandler;

/**
 * O MOUSE NA CENA DO SUSTO (a J3; a revisão independente, 28/11/2026): enquanto a cena segura a câmera ({@link SustoNaTela#prendeACamera}), o
 * giro do mouse não chega ao jogador. A cena escreve a mira no começo do desenho do mundo, depois do {@code Camera.setup} e do
 * {@code MouseHandler.turnPlayer}: sem isto, cada quadro mostrava a mira do quadro anterior somada ao mouse deste, e quem mexia o mouse no
 * susto via a câmera tremer, mesmo com a escala dos efeitos de distorção em 0. O {@code turnPlayer} já zerou o acumulado antes do
 * {@code turn}: cancelar ali só descarta o giro deste quadro.
 */
@Mixin(MouseHandler.class)
public class MouseDoSustoMixin {
	@Inject(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), cancellable = true)
	private void devilsden$semGiroNoSusto(CallbackInfo ci) {
		if (SustoNaTela.prendeACamera()) {
			ci.cancel();
		}
	}
}
