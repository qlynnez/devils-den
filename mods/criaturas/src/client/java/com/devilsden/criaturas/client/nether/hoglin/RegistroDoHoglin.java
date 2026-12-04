package com.devilsden.criaturas.client.nether.hoglin;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.world.entity.EntityType;

/**
 * O registro do desenho NOSSO do hoglin (a retexturização, 03/12/2026; a especificação 06, seções 2.3 e 2.5). A camada se registra uma vez
 * (o registro duplo lança exceção na Fabric); o renderizador troca o do jogo (o {@code put} do {@code EntityRendererRegistry} no mesmo
 * mapa do {@code EntityRenderers}). O zoglin fica com o do jogo (não nasce no ermo; a pergunta 13.2 ao dono).
 */
public final class RegistroDoHoglin {
	private RegistroDoHoglin() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDoHoglin.LOCAL, CamadaDoHoglin::criar);
		EntityRendererRegistry.register(EntityType.HOGLIN, RenderizadorDoHoglin::new);
	}
}
