package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosDoAeroporto;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/**
 * Como os blocos do aeroporto (M4A1d) aparecem na tela: a biruta rasgada (os furos) e a luz de pista (a lente) têm o
 * transparente da textura. (A carreta de bagagem e a escada de embarque de 1 bloco saíram no ajuste do M4A1, 07/10/2026: são
 * veículos do mod Carros, em escala real.)
 */
final class CamadasDoAeroporto {
	private CamadasDoAeroporto() {
	}

	static void iniciar() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDoAeroporto.BIRUTA, BlocosDoAeroporto.LUZ_DE_PISTA);
	}
}
