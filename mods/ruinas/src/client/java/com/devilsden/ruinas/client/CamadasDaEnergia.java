package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosDaEnergia;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

/**
 * Como os blocos da energia aparecem na tela (a atualização de variação, a frente 1E, 17/10/2026): o poste de madeira, o alto torto, a
 * cruzeta, o isolador, a viga diagonal e a ponta da torre são modelos com recorte (as lascas do toco, os isoladores); os FIOS são
 * desenhados pelo FiosRenderer, como a lança da cancela.
 */
final class CamadasDaEnergia {
	private CamadasDaEnergia() {
	}

	static void iniciar() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDaEnergia.POSTE_DE_MADEIRA, BlocosDaEnergia.POSTE_DE_MADEIRA_TORTO,
				BlocosDaEnergia.CRUZETA, BlocosDaEnergia.ISOLADOR_DO_POSTE, BlocosDaEnergia.VIGA_DIAGONAL, BlocosDaEnergia.PONTA_DA_TORRE);
		GuardaDoQuadro.iniciar();
		BlockEntityRenderers.register(BlocosDaEnergia.TIPO_FIOS, FiosRenderer::new);
	}
}
