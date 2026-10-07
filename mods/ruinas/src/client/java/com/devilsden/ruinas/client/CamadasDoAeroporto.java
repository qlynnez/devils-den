package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosDoAeroporto;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/**
 * Como os blocos do aeroporto (M4A1d) aparecem na tela: a biruta rasgada (os furos), a luz de pista (a lente), a carreta
 * de bagagem e a escada de embarque (as grades) têm o transparente da textura.
 */
final class CamadasDoAeroporto {
	private CamadasDoAeroporto() {
	}

	static void iniciar() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDoAeroporto.BIRUTA, BlocosDoAeroporto.LUZ_DE_PISTA,
				BlocosDoAeroporto.CARRETA_DE_BAGAGEM, BlocosDoAeroporto.ESCADA_DE_EMBARQUE);
	}
}
