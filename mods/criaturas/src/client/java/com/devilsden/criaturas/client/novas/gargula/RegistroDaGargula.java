package com.devilsden.criaturas.client.novas.gargula;

import com.devilsden.criaturas.novas.RegistroDasNovas;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/**
 * O registro do desenho da gárgula (as criaturas novas, 04/12/2026; a especificação 08, seções 6.2 e 8.2): a camada do modelo (uma vez: o
 * registro duplo lança exceção na Fabric) e o renderizador nosso ({@link RenderizadorDaGargula}), no lugar do {@code NoopRenderer} da base.
 */
public final class RegistroDaGargula {
	private RegistroDaGargula() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDaGargula.LOCAL, CamadaDaGargula::criar);
		EntityRendererRegistry.register(RegistroDasNovas.GARGULA, RenderizadorDaGargula::new);
	}
}
