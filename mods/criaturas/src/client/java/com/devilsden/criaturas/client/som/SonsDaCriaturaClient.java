package com.devilsden.criaturas.client.som;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.som.SonsDaCriatura;
import com.devilsden.criaturas.som.VozDaCriatura;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/**
 * O início do lado do cliente dos sons da criatura (a V6, 20/11/2026; a 2ª entrada "client" do {@code fabric.mod.json}, para não mexer no
 * {@code DevilsDenCriaturasClient} da família V-c): o {@link TocadorDaCriatura} vira o ouvinte do {@link SonsDaCriatura} e roda no fim de
 * cada tique do cliente.
 * <p>
 * O Sound Physics Remastered (a S1; o conserto da revisão independente, 21/11/2026): com ele no jogo, a atenuação linear do OpenAL dobra além
 * da metade do alcance (a referência em M/2), e a curva da V6 compensa ({@link VozDaCriatura#usarSoundPhysics}). O fator vem da configuração
 * dele ({@code attenuation_factor}, só com o {@code enabled}); sem o arquivo, os padrões dele (ligado, 1,0).
 */
public class SonsDaCriaturaClient implements ClientModInitializer {
	/** O id do Sound Physics Remastered (o {@code fabric.mod.json} do 1.5.1 e do 1.4.10). */
	static final String SOUND_PHYSICS = "sound_physics_remastered";

	@Override
	public void onInitializeClient() {
		TocadorDaCriatura tocador = new TocadorDaCriatura();
		SonsDaCriatura.ouvinte(tocador);
		ClientTickEvents.END_CLIENT_TICK.register(tocador::tique);
		boolean comMod = FabricLoader.getInstance().isModLoaded(SOUND_PHYSICS);
		double fator = comMod ? fatorDoSoundPhysics(FabricLoader.getInstance().getConfigDir()) : 1.0;
		VozDaCriatura.usarSoundPhysics(comMod, fator);
		if (comMod) {
			DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT,
					"[som] o Sound Physics Remastered no jogo: a curva da criatura compensa a referência em M/2 (o fator %.2f)", fator));
		}
	}

	/** O fator de atenuação do Sound Physics (o {@code attenuation_factor} com o {@code enabled}; 1 sem o arquivo, desligado ou ilegível). */
	static double fatorDoSoundPhysics(Path pastaDeConfig) {
		Path p = pastaDeConfig.resolve("sound_physics_remastered").resolve("soundphysics.properties");
		if (!Files.isRegularFile(p)) {
			return 1.0;
		}
		Properties props = new Properties();
		try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
			props.load(r);
		} catch (IOException | IllegalArgumentException e) {
			return 1.0;
		}
		if (!Boolean.parseBoolean(props.getProperty("enabled", "true").trim())) {
			return 1.0;
		}
		try {
			double f = Double.parseDouble(props.getProperty("attenuation_factor", "1.0").trim());
			return f > 0.0 ? f : 1.0;
		} catch (NumberFormatException e) {
			return 1.0;
		}
	}
}
