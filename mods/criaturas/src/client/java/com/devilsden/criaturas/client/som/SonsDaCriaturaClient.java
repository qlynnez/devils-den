package com.devilsden.criaturas.client.som;

import com.devilsden.criaturas.som.SonsDaCriatura;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/**
 * O início do lado do cliente dos sons da criatura (a V6, 20/11/2026; a 2ª entrada "client" do {@code fabric.mod.json}, para não mexer no
 * {@code DevilsDenCriaturasClient} da família V-c): o {@link TocadorDaCriatura} vira o ouvinte do {@link SonsDaCriatura} e roda no fim de
 * cada tique do cliente.
 * <p>
 * O Sound Physics Remastered (a S1; o conserto da revisão independente, 21/11/2026): quem o acha e lê o fator dele é o lado do cliente do
 * núcleo ({@code SoundPhysicsNoCliente}), e a curva da V6 desconta a lei do ganho do núcleo ({@code AtenuacaoDoJogo}).
 */
public class SonsDaCriaturaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		TocadorDaCriatura tocador = new TocadorDaCriatura();
		SonsDaCriatura.ouvinte(tocador);
		ClientTickEvents.END_CLIENT_TICK.register(tocador::tique);
	}
}
