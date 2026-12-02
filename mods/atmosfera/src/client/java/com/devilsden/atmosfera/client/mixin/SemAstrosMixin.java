package com.devilsden.atmosfera.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.devilsden.terra.DevilsDenTerra;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;

/**
 * SEM SOL E SEM LUA no tipo do ermo (o Topo do Nether, etapa 1, 02/12/2026; a especificação, 4.1 item 1; o pedido do dono: "o sol e a lua
 * não aparecem: o dia e a noite só pela claridade"). No {@code renderSky}, o 2º e o 3º {@code BufferUploader.drawWithShader} são o
 * quadrado do sol e o da lua (o 1º é o leque do nascer, que o {@code EfeitosDoErmoMixin} já desliga). No ermo, o buffer é solto
 * ({@code release}, para o contador do BufferBuilder não descasar, como o Iris faz) e nada se desenha. O disco do céu (o skyBuffer, de
 * onde a sonda do shader lê a cor) continua: nada aqui cancela o renderSky.
 */
@Mixin(LevelRenderer.class)
public class SemAstrosMixin {
	@WrapOperation(method = "renderSky", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
			ordinal = 1))
	private void devilsden$semSol(BufferBuilder.RenderedBuffer buffer, Operation<Void> original) {
		devilsden$desenharForaDoErmo(buffer, original);
	}

	@WrapOperation(method = "renderSky", at = @At(value = "INVOKE",
			target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
			ordinal = 2))
	private void devilsden$semLua(BufferBuilder.RenderedBuffer buffer, Operation<Void> original) {
		devilsden$desenharForaDoErmo(buffer, original);
	}

	private static void devilsden$desenharForaDoErmo(BufferBuilder.RenderedBuffer buffer, Operation<Void> original) {
		if (DevilsDenTerra.ehTipoDoErmo(Minecraft.getInstance().level)) {
			buffer.release();
		} else {
			original.call(buffer);
		}
	}
}
