package com.devilsden.criaturas.client;

import com.devilsden.criaturas.blocos.BlocosDasLuzes;
import com.devilsden.criaturas.lampiao.Lampiao;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

/**
 * A CAMADA RECORTADA dos blocos das luzes que apagam (a J4, 26/11/2026): a chama baixa, a tocha queimada e a lanterna apagada têm o fundo
 * transparente (a tocha é o desenho no meio de um quadrado de 16 × 16), e sem o recorte o fundo sai preto. O mesmo do jogo para a tocha e a
 * lanterna. Desde o Topo do Nether, etapa 3 (02/12/2026), também os 2 lampiões (o vidro é transparente fora dos riscos de fuligem).
 */
public final class CamadaDasLuzes {
	private CamadaDasLuzes() {
	}

	public static void registrar() {
		for (Block b : BlocosDasLuzes.TODOS) {
			BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout());
		}
		for (Block b : Lampiao.BLOCOS) {
			BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout());
		}
	}
}
