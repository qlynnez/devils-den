package com.devilsden.terra.client;

import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.VitoriaDoDevilsDen;
import com.devilsden.terra.fluido.FluidosTerra;
import com.devilsden.terra.vulcao.BlocosVulcao;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * Como os líquidos do ermo aparecem na tela.
 * - As duas águas usam a textura da água do PRÓPRIO jogo (referenciada pelo nome, não copiada),
 *   tingida com a nossa cor, e ficam translúcidas como água.
 * - O magma radioativo tem textura nossa, animada (lab/gera_texturas.py), e é opaco como a lava.
 */
public class DevilsDenTerraClient implements ClientModInitializer {
	/** Turva: verde-oliva amarronzado. */
	public static final int COR_CONTAMINADA = 0x6B6A30;
	/** Verde tóxico. */
	public static final int COR_RADIOATIVA = 0x58E03C;

	@Override
	public void onInitializeClient() {
		FluidRenderHandlerRegistry.INSTANCE.register(FluidosTerra.AGUA_CONTAMINADA, FluidosTerra.AGUA_CONTAMINADA_CORRENTE,
				SimpleFluidRenderHandler.coloredWater(COR_CONTAMINADA));
		FluidRenderHandlerRegistry.INSTANCE.register(FluidosTerra.AGUA_RADIOATIVA, FluidosTerra.AGUA_RADIOATIVA_CORRENTE,
				SimpleFluidRenderHandler.coloredWater(COR_RADIOATIVA));
		FluidRenderHandlerRegistry.INSTANCE.register(FluidosTerra.MAGMA_RADIOATIVO, FluidosTerra.MAGMA_RADIOATIVO_CORRENTE,
				new SimpleFluidRenderHandler(DevilsDenTerra.id("block/magma_radioativo_still"), DevilsDenTerra.id("block/magma_radioativo_flow")));
		BlockRenderLayerMap.INSTANCE.putFluids(RenderType.translucent(),
				FluidosTerra.AGUA_CONTAMINADA, FluidosTerra.AGUA_CONTAMINADA_CORRENTE,
				FluidosTerra.AGUA_RADIOATIVA, FluidosTerra.AGUA_RADIOATIVA_CORRENTE);
		// A lava passageira é lava: usa a textura da lava do jogo, referenciada pelo nome.
		FluidRenderHandlerRegistry.INSTANCE.register(FluidosTerra.LAVA_PASSAGEIRA, FluidosTerra.LAVA_PASSAGEIRA_CORRENTE,
				new SimpleFluidRenderHandler(new ResourceLocation("minecraft", "block/lava_still"), new ResourceLocation("minecraft", "block/lava_flow")));
		// O fogo verde tem partes transparentes, como o fogo do jogo.
		BlockRenderLayerMap.INSTANCE.putBlock(BlocosVulcao.FOGO_RADIOATIVO, RenderType.cutout());
		// a vitória (o Topo do Nether, etapa 5, 03/12/2026): o jogador entrou no portal dos bosses aceso; a nossa tela no lugar da do End
		ClientPlayNetworking.registerGlobalReceiver(VitoriaDoDevilsDen.CANAL, (cliente, conexao, dados, resposta) -> {
			long dia = dados.readVarLong();
			int vitorias = dados.readVarInt();
			cliente.execute(() -> cliente.setScreen(new TelaDaVitoria(dia, vitorias)));
		});
	}
}
