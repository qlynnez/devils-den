package com.devilsden.ruinas.client;

import com.devilsden.ruinas.BlocosDaRua;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

/**
 * Como os blocos novos da rua, do aeroporto e do metrô aparecem na tela (a decoração parte 3, a frente 1R, 18/10/2026; como o
 * CamadasDoLixo): o recorte da textura no número pintado (só o algarismo e o contorno), no painel de anúncio e no mapa do metrô (as
 * camadas de cima: o rasgado, o trincado e o riscado) e no orelhão (o fio do fone). O hidrante e a esteira são opacos.
 */
final class CamadasDaRua {
	private CamadasDaRua() {
	}

	static void iniciar() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderType.cutout(), BlocosDaRua.NUMERO_NA_PAREDE, BlocosDaRua.PAINEL_DE_ANUNCIO, BlocosDaRua.MAPA_DO_METRO,
				BlocosDaRua.ORELHAO);
	}
}
