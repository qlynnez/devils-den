package com.devilsden.decoracao.client;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.bloco.BlocoMovel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/** O lado do cliente da decoração: todos os móveis no recorte (o vidro sujo, a grade do carrinho, a papelada, a planta seca, a corrente). */
public class DevilsDenDecoracaoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		for (BlocoMovel b : BlocosDaDecoracao.todos()) {
			BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout());
		}
	}
}
