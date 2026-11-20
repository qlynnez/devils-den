package com.devilsden.atmosfera.client.vento;

import com.devilsden.atmosfera.DevilsDenAtmosfera;

import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Relê o manifesto do vento a cada carga dos recursos do cliente (o começo do jogo e o F3+T): o {@link MotorDoVento#recarregar}. */
public final class CatalogoNoCliente implements SimpleSynchronousResourceReloadListener {
	@Override
	public ResourceLocation getFabricId() {
		return DevilsDenAtmosfera.id("vento_manifesto");
	}

	@Override
	public void onResourceManagerReload(ResourceManager recursos) {
		MotorDoVento.recarregar(recursos);
	}
}
