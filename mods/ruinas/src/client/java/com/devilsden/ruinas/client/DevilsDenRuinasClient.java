package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosRuinas;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Como os blocos das Ruínas aparecem na tela: o vidro quebrado é translúcido, com furos. */
public class DevilsDenRuinasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlock(BlocosRuinas.VIDRO_QUEBRADO, RenderType.translucent());
	}
}
