package com.devilsden.carros.client;

import com.devilsden.carros.BlocosCarros;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.server.packs.PackType;

/** O lado do cliente dos carros: o desenhista do carro e a leitura dos modelos do Blockbench. */
public class DevilsDenCarrosClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockEntityRenderers.register(BlocosCarros.TIPO_CARRO, CarroRenderer::new);
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new ModelosDosCarros());
	}
}
