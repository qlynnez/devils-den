package com.devilsden.teste.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Mixin do template, mantido para provar que a cadeia de mixins aplica no 1.20.1.
@Mixin(MinecraftServer.class)
public class ExemploMixin {
	@Inject(at = @At("HEAD"), method = "loadLevel")
	private void init(CallbackInfo info) {
		// Injetado no início de MinecraftServer.loadLevel()V
	}
}
