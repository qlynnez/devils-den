package com.devilsden.criaturas.client.nether.wither;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.world.entity.EntityType;

/**
 * O registro do desenho NOSSO do wither skeleton (a retexturização, 03/12/2026; a especificação 06, seções 2.4 e 2.5). A camada se registra
 * uma vez (o registro duplo lança exceção na Fabric). O renderizador troca o do jogo: o {@code EntityRendererRegistry} faz o {@code put} no
 * mesmo mapa do {@code EntityRenderers}. As camadas de armadura são as do wither do jogo (o {@code RenderizadorDoWither} as pede).
 */
public final class RegistroDoWither {
	private RegistroDoWither() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDoWither.LOCAL, CamadaDoWither::criar);
		EntityRendererRegistry.register(EntityType.WITHER_SKELETON, RenderizadorDoWither::new);
	}
}
