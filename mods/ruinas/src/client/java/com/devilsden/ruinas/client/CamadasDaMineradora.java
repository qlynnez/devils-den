package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosDaMineradora;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/**
 * Como os blocos novos da mineradora aparecem na tela (a decoração parte 3, a frente 1M, 18/10/2026), como o CamadasDoLixo: o trecho de
 * correia (os vãos da correia rasgada e os roletes) e o volante do britador (os raios do disco) são recorte; as rochas, o pó, o rachão e o
 * minério são cubos (o sólido de sempre).
 */
final class CamadasDaMineradora {
	private CamadasDaMineradora() {
	}

	static void iniciar() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDaMineradora.TRECHO_DE_CORREIA, BlocosDaMineradora.VOLANTE_DO_BRITADOR);
	}
}
