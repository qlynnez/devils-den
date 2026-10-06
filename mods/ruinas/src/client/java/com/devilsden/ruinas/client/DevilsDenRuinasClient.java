package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosRuinas;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Como os blocos das Ruínas aparecem na tela: os vidros são translúcidos; a grade tem vãos. */
public class DevilsDenRuinasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), BlocosRuinas.VIDRO_QUEBRADO, BlocosRuinas.VIDRO_SUJO);
		BlockRenderLayerMap.INSTANCE.putBlock(BlocosRuinas.GRADE_ENFERRUJADA, RenderType.cutout());
	}
}
