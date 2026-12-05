package com.devilsden.criaturas.client.novas.dragao;

import com.devilsden.criaturas.novas.RegistroDasNovas;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/**
 * O registro do desenho do dragão deformado (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1): a camada do modelo
 * ({@link CamadaDoDragao}) e o renderizador nosso ({@link RenderizadorDoDragao}), no lugar do {@code NoopRenderer} da base (a frente
 * {@code novo-dragao}).
 */
public final class RegistroDoDragao {
	private RegistroDoDragao() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDoDragao.LOCAL, CamadaDoDragao::criar);
		EntityRendererRegistry.register(RegistroDasNovas.DRAGAO, RenderizadorDoDragao::new);
	}
}
