package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosRuinas;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** Como os blocos das Ruínas aparecem na tela: os vidros são translúcidos; a grade, o alambrado, o toldo e a bandeira têm vãos. */
public class DevilsDenRuinasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.translucent(), BlocosRuinas.VIDRO_QUEBRADO, BlocosRuinas.VIDRO_SUJO, BlocosRuinas.VIDRO_FUME);
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosRuinas.GRADE_ENFERRUJADA, BlocosRuinas.ALAMBRADO, BlocosRuinas.TOLDO_VERMELHO,
				BlocosRuinas.TOLDO_VERDE, BlocosRuinas.TOLDO_AZUL, BlocosRuinas.BANDEIRA);
	}
}
