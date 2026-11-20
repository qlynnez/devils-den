package com.devilsden.criaturas.client;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/**
 * O lado do cliente das criaturas (a Alpha jogável). A V0 (20/11/2026) registra o modelo e o desenhista PROVISÓRIOS
 * ({@link ModeloDaCriatura}, {@link DesenhistaDaCriatura}); a V1 (o pacote 2) os troca pela biblioteca de peças.
 */
public class DevilsDenCriaturasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(ModeloDaCriatura.CAMADA, ModeloDaCriatura::criarCamada);
		EntityRendererRegistry.register(CriaturaDoVirus.TIPO, DesenhistaDaCriatura::new);
	}
}
