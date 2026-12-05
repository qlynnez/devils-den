package com.devilsden.criaturas.client.novas.anjo;

import com.devilsden.criaturas.novas.RegistroDasNovas;

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/**
 * O registro do desenho do anjo adormecido (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1; a frente {@code novo-anjo}): a
 * camada do modelo ({@link CamadaDoAnjo}, registrada uma vez: o registro duplo lança exceção na Fabric) e o {@link RenderizadorDoAnjo} no
 * lugar do {@code NoopRenderer} da base.
 */
public final class RegistroDoAnjo {
	private RegistroDoAnjo() {
	}

	public static void registrar() {
		EntityModelLayerRegistry.registerModelLayer(CamadaDoAnjo.LOCAL, CamadaDoAnjo::criar);
		EntityRendererRegistry.register(RegistroDasNovas.ANJO, RenderizadorDoAnjo::new);
	}
}
