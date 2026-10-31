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
		// a frente 3O da decoração parte 3 (31/10/2026): os blocos novos da indústria, da energia, da mina e da cerca, todos com recorte (as grades,
		// as gaiolas, os furos, as molas, as tábuas)
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), com.devilsden.ruinas.BlocosDaIndustria.todos().toArray(new net.minecraft.world.level.block.Block[0]));
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), com.devilsden.ruinas.BlocosDaCerca.todos().toArray(new net.minecraft.world.level.block.Block[0]));
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDaEnergia.CHAVE_SECCIONADORA, BlocosDaEnergia.TRANSFORMADOR_DE_POSTE,
				com.devilsden.ruinas.BlocosDaMineradora.PENEIRA_VIBRATORIA, com.devilsden.ruinas.BlocosDaMineradora.PNEU_GIGANTE);
		GuardaDoQuadro.iniciar();
		BlockEntityRenderers.register(BlocosDaEnergia.TIPO_FIOS, FiosRenderer::new);
	}
}
