package com.devilsden.criaturas.client;

import com.devilsden.criaturas.blocos.BlocosDasLuzes;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

/**
 * A CAMADA RECORTADA dos blocos das luzes que apagam (a J4, 26/11/2026): a chama baixa, a tocha queimada e a lanterna apagada têm o fundo
 * transparente (a tocha é o desenho no meio de um quadrado de 16 × 16), e sem o recorte o fundo sai preto. O mesmo do jogo para a tocha e a
 * lanterna.
 */
public final class CamadaDasLuzes {
	private CamadaDasLuzes() {
	}

	public static void registrar() {
		for (Block b : BlocosDasLuzes.TODOS) {
			BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout());
		}
	}
}
