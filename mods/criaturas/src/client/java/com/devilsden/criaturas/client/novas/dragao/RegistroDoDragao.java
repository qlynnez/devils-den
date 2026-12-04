package com.devilsden.criaturas.client.novas.dragao;

import com.devilsden.criaturas.novas.RegistroDasNovas;

import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;

/**
 * O registro do desenho do dragão deformado (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1). Na base, o {@code NoopRenderer} do jogo (não
 * desenha nada, mas o cliente não quebra); a frente {@code novo-dragao} troca pelo renderizador nosso e registra a camada do modelo.
 */
public final class RegistroDoDragao {
	private RegistroDoDragao() {
	}

	public static void registrar() {
		EntityRendererRegistry.register(RegistroDasNovas.DRAGAO, NoopRenderer::new);
	}
}
