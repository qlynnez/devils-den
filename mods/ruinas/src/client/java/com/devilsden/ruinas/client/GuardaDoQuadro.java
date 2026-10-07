package com.devilsden.ruinas.client;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/**
 * A GUARDA DO QUADRO, para os renderizadores de bloco que desenham além do próprio bloco e pedem
 * shouldRenderOffScreen (a cancela do M4A1a; pensada para os carros e, no M4A1b, os trens: o plano do M4A1a, 3.13).
 * Dois achados no código do 1.20.1 (conferidos em 07/10/2026 com lab/fonte_mc.py):
 * - o BE que pede shouldRenderOffScreen entra nas DUAS listas (ChunkRenderDispatcher.handleBlockEntity: a da seção e
 *   a global), e o LevelRenderer desenha as duas: numa seção visível, ele é desenhado duas vezes por quadro;
 * - a lista global não passa pelo frustum (só pela distância, BlockEntityRenderer.shouldRender): o que está atrás
 *   da câmera também é desenhado.
 * A guarda deixa desenhar uma vez por quadro (o primeiro pedido) e só se a caixa do desenho estiver no campo de
 * visão. O quadro e o frustum vêm dos eventos do Fabric (WorldRenderEvents.START e AFTER_SETUP).
 * ⚠ Supõe um desenho do mundo por quadro: um mod de sombras que desenhe o mundo duas vezes no mesmo quadro
 * pularia o segundo.
 */
public final class GuardaDoQuadro {
	private static final Set<BlockEntity> DESENHADOS = Collections.newSetFromMap(new IdentityHashMap<>());
	private static Frustum frustum;
	private static boolean iniciada;

	private GuardaDoQuadro() {
	}

	/** Liga a guarda aos eventos de desenho do mundo (uma vez só, quem chamar primeiro). */
	public static synchronized void iniciar() {
		if (iniciada) {
			return;
		}
		iniciada = true;
		WorldRenderEvents.START.register(contexto -> {
			DESENHADOS.clear();
			frustum = null;
		});
		WorldRenderEvents.AFTER_SETUP.register(contexto -> frustum = contexto.frustum());
	}

	/** Desenhar o BE agora? Só a primeira vez no quadro e só se a caixa (no mundo) estiver no campo de visão. */
	public static boolean desenhar(BlockEntity be, AABB caixa) {
		if (!DESENHADOS.add(be)) {
			return false;
		}
		Frustum f = frustum;
		return f == null || f.isVisible(caixa);
	}
}
