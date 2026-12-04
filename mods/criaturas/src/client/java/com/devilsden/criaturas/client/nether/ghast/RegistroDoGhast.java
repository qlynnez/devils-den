package com.devilsden.criaturas.client.nether.ghast;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.world.entity.EntityType;

/**
 * O registro do desenho NOSSO do ghast (a retexturização, 03/12/2026; a especificação 06, seções 2.2 e 2.5). A camada se registra uma vez
 * (o registro duplo lança exceção na Fabric). O renderizador troca o do jogo: o {@code EntityRendererRegistry} faz o {@code put} no mesmo
 * mapa do {@code EntityRenderers}.
 */
public final class RegistroDoGhast {
	private RegistroDoGhast() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDoGhast.LOCAL, CamadaDoGhast::criar);
		EntityRendererRegistry.register(EntityType.GHAST, RenderizadorDoGhast::new);
	}
}
