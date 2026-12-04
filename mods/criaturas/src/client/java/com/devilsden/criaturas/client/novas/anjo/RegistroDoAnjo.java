package com.devilsden.criaturas.client.novas.anjo;

import com.devilsden.criaturas.novas.RegistroDasNovas;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;

/**
 * O registro do desenho do anjo adormecido (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1). Na base, o {@code NoopRenderer} do jogo (não
 * desenha nada, mas o cliente não quebra); a frente {@code novo-anjo} troca pelo renderizador nosso e registra a camada do modelo.
 */
public final class RegistroDoAnjo {
	private RegistroDoAnjo() {
	}

	public static void registrar() {
		EntityRendererRegistry.register(RegistroDasNovas.ANJO, NoopRenderer::new);
	}
}
