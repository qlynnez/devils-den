package com.devilsden.ruinas.bloco;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.world.phys.AABB;

/**
 * A CONTA DA GUARDA DO QUADRO (pura: o teste a roda sem o jogo; quem a liga aos eventos de desenho é a GuardaDoQuadro, no cliente das
 * Ruínas). O BE que pede shouldRenderOffScreen entra nas duas listas do jogo e seria desenhado duas vezes, e a lista global não passa pelo
 * campo de visão: a guarda deixa desenhar uma vez por PASSADA e só com a caixa no campo de visão daquela passada.
 * <p>
 * A PASSADA é o que vem depois de um setupRender (o WorldRenderEvents.AFTER_SETUP do Fabric, no RETURN do setupRender). Sem shader, há uma
 * por quadro. Com a sombra do Iris, duas: o Iris desenha a sombra ANTES do setupRender principal (no renderSky), e a sombra chama o próprio
 * setupRender com o frustum dela e desenha os BEs (os comuns e os globais, pelo Sodium). Até a G0 da Alpha (20/11/2026), o conjunto só se
 * limpava no começo do quadro: a sombra marcava a cancela, os fios e os aviões, e a passada principal os recusava (na imagem, só a sombra).
 */
public final class ContaDaGuarda {
	private final Set<Object> desenhados = Collections.newSetFromMap(new IdentityHashMap<>());
	private Predicate<AABB> campo;

	/** O começo do quadro (o WorldRenderEvents.START): ninguém desenhado e nenhum campo de visão. */
	public void comecarQuadro() {
		desenhados.clear();
		campo = null;
	}

	/**
	 * Uma passada nova (o WorldRenderEvents.AFTER_SETUP, no fim de cada setupRender: o da sombra e o principal): ninguém desenhado nela, e o
	 * campo de visão é o dela (nulo: tudo à vista).
	 */
	public void comecarPassada(Predicate<AABB> campoDaPassada) {
		desenhados.clear();
		campo = campoDaPassada;
	}

	/** Desenhar agora? Só o primeiro pedido de cada BE na passada, e só se a caixa (no mundo) estiver no campo de visão dela. */
	public boolean desenhar(Object quem, AABB caixa) {
		if (!desenhados.add(quem)) {
			return false;
		}
		Predicate<AABB> c = campo;
		return c == null || c.test(caixa);
	}
}
