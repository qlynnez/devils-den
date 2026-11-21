package com.devilsden.nucleo.client;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

import com.devilsden.nucleo.som.AtenuacaoDoJogo;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * O SOUND PHYSICS REMASTERED NO CLIENTE (a revisão independente da Alpha, 21/11/2026; levado da V6 para o núcleo; a família N-som): no início
 * do cliente, acha o mod pelo {@code FabricLoader} e lê o fator dele na configuração, e liga a lei do ganho do {@link AtenuacaoDoJogo}. A
 * V6 (a criatura), a V5 (o diretor) e a S2 (o vento) leem o ganho de lá.
 */
public final class SoundPhysicsNoCliente {
	/** O id do Sound Physics Remastered (o {@code fabric.mod.json} do 1.5.1 e do 1.4.10). */
	public static final String ID = "sound_physics_remastered";
	private static final Logger LOGGER = LoggerFactory.getLogger("devilsden_nucleo");

	private SoundPhysicsNoCliente() {
	}

	/** Liga a lei do ganho do {@link AtenuacaoDoJogo} pelo que está no jogo (chamado no início do cliente do núcleo). */
	public static void ligar() {
		boolean comMod = FabricLoader.getInstance().isModLoaded(ID);
		double fator = comMod ? fatorDoSoundPhysics(FabricLoader.getInstance().getConfigDir()) : 1.0;
		AtenuacaoDoJogo.usarSoundPhysics(comMod, fator);
		if (comMod) {
			LOGGER.info(String.format(Locale.ROOT,
					"[som] o Sound Physics Remastered no jogo: o ganho pela distância é o dele, a referência em M/2 (o fator %.2f)", fator));
		}
	}

	/**
	 * O fator de atenuação do Sound Physics: o {@code attenuation_factor} do {@code sound_physics_remastered/soundphysics.properties} da pasta
	 * de configuração, com o {@code enabled}; 1 sem o arquivo (os padrões dele: ligado, 1,0), desligado ou ilegível.
	 */
	public static double fatorDoSoundPhysics(Path pastaDeConfig) {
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
