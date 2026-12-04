package com.devilsden.criaturas.client.nether.piglin;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.world.entity.EntityType;

/**
 * O registro do desenho NOSSO do piglin e do piglin bruto (a retexturização, 03/12/2026; a especificação 06, seção 2.5). A camada se
 * registra uma vez (o registro duplo lança exceção na Fabric). O renderizador troca o do jogo: o {@code EntityRendererRegistry} faz o
 * {@code put} no mesmo mapa do {@code EntityRenderers}. O bruto usa as 12 caras do piglin com as camadas de armadura dele. O piglin zumbi
 * fica com o do jogo (a pergunta 13.2 ao dono).
 */
public final class RegistroDoPiglin {
	private RegistroDoPiglin() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDoPiglin.LOCAL, CamadaDoPiglin::criar);
		EntityRendererRegistry.register(EntityType.PIGLIN,
				ctx -> new RenderizadorDoPiglin(ctx, ModelLayers.PIGLIN_INNER_ARMOR, ModelLayers.PIGLIN_OUTER_ARMOR));
		EntityRendererRegistry.register(EntityType.PIGLIN_BRUTE,
				ctx -> new RenderizadorDoPiglin(ctx, ModelLayers.PIGLIN_BRUTE_INNER_ARMOR, ModelLayers.PIGLIN_BRUTE_OUTER_ARMOR));
	}
}
