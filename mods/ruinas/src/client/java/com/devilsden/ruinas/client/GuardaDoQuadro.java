package com.devilsden.ruinas.client;

import com.devilsden.ruinas.bloco.ContaDaGuarda;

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
 * A guarda deixa desenhar uma vez por PASSADA (o primeiro pedido) e só se a caixa do desenho estiver no campo de visão
 * dela. A conta é a ContaDaGuarda (pura, testada); aqui só os eventos do Fabric: o WorldRenderEvents.START começa o
 * quadro, e o AFTER_SETUP (o RETURN de cada setupRender) começa uma passada com o frustum dela.
 * A SOMBRA DO IRIS (a G0 da Alpha, 20/11/2026): o Iris desenha a sombra antes do setupRender principal, chamando o
 * setupRender com o frustum da sombra, e desenha os BEs nela. Por isso a passada se abre no AFTER_SETUP, e não só no
 * START: com o conjunto limpo só no START, a sombra marcava a cancela, os fios e os aviões, e a imagem os recusava.
 */
public final class GuardaDoQuadro {
	private static final ContaDaGuarda CONTA = new ContaDaGuarda();
	private static boolean iniciada;

	private GuardaDoQuadro() {
	}

	/** Liga a guarda aos eventos de desenho do mundo (uma vez só, quem chamar primeiro). */
	public static synchronized void iniciar() {
		if (iniciada) {
			return;
		}
		iniciada = true;
		WorldRenderEvents.START.register(contexto -> CONTA.comecarQuadro());
		WorldRenderEvents.AFTER_SETUP.register(contexto -> {
			Frustum f = contexto.frustum();
			CONTA.comecarPassada(f == null ? null : f::isVisible);
		});
	}

	/** Desenhar o BE agora? Só a primeira vez na passada e só se a caixa (no mundo) estiver no campo de visão dela. */
	public static boolean desenhar(BlockEntity be, AABB caixa) {
		return CONTA.desenhar(be, caixa);
	}
}
