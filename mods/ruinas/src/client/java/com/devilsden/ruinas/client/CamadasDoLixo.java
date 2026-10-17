package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosDaColeta;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/**
 * Como os blocos da coleta do lixo aparecem na tela (a atualização de variação, a frente 1L, 17/10/2026; como o CamadasDoAeroporto): as
 * três lixeiras têm o vazado da grade e do arame (o recorte da textura: a sacola de dentro aparece por ele). A caçamba e os blocos do aterro
 * sanitário são opacos (o bloco de sempre).
 */
final class CamadasDoLixo {
	private CamadasDoLixo() {
	}

	static void iniciar() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDaColeta.LIXEIRA_SUSPENSA, BlocosDaColeta.LIXEIRA_DE_GRADE,
				BlocosDaColeta.LIXEIRA_COM_TAMPA);
	}
}
