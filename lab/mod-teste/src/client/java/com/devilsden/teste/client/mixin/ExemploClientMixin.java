package com.devilsden.teste.client.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Mixin de cliente do template, mantido para provar que mixins de cliente aplicam no 1.20.1.
@Mixin(Minecraft.class)
public class ExemploClientMixin {
	@Inject(at = @At("HEAD"), method = "run")
	private void init(CallbackInfo info) {
		// Injetado no início de Minecraft.run()V
	}
}
