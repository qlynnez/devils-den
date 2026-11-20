package com.devilsden.criaturas.client;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;

/**
 * O lado do cliente das criaturas (a Alpha jogável). A V1 (o pacote 2, 20/11/2026) registra a biblioteca de peças ({@link BibliotecaDePecas},
 * lida no recarregar dos recursos; o F3+T relê) e o desenhista da árvore por indivíduo ({@link DesenhistaDaCriatura}). A camada de modelo
 * provisória da V0 saiu: a árvore vem da biblioteca, não de um {@code LayerDefinition}.
 */
public class DevilsDenCriaturasClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new BibliotecaDePecas());
		EntityRendererRegistry.register(CriaturaDoVirus.TIPO, DesenhistaDaCriatura::new);
	}
}
