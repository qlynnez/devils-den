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

	/** As linhas por tag dos materiais da S0 no preset do Devils Den (as chaves {@code #devilsden_nucleo:som/*}, 15 em 21/11/2026). */
	public static final String TAG_DE_MATERIAL = "#devilsden_nucleo:som/";

	/**
	 * Liga a lei do ganho do {@link AtenuacaoDoJogo} pelo que está no jogo (chamado no início do cliente do núcleo). O log diz o fator e
	 * quantas tags de material do preset do Devils Den estão na refletividade e na oclusão (o A-03 da AA-1a, 21/11/2026: sem elas, o eco dos
	 * nossos blocos cai no padrão do mod; o preset chega ao jogador pelo YOSBR, e ao jogo de teste pelo build).
	 */
	public static void ligar() {
		boolean comMod = FabricLoader.getInstance().isModLoaded(ID);
		Path config = FabricLoader.getInstance().getConfigDir();
		double fator = comMod ? fatorDoSoundPhysics(config) : 1.0;
		AtenuacaoDoJogo.usarSoundPhysics(comMod, fator);
		if (comMod) {
			int refletividade = tagsDeMaterial(config, "reflectivity.properties");
			int oclusao = tagsDeMaterial(config, "occlusion.properties");
			LOGGER.info(String.format(Locale.ROOT,
					"[som] o Sound Physics Remastered no jogo: o ganho pela distância é o dele, a referência em M/2 (o fator %.2f); o preset do"
							+ " Devils Den: %d tags de material na refletividade e %d na oclusão%s", fator, refletividade, oclusao,
					refletividade == 0 && oclusao == 0 ? " (o preset do pack não chegou: o eco dos nossos blocos no padrão do mod)" : ""));
		}
	}

	/**
	 * Quantas linhas por tag de material da S0 ({@link #TAG_DE_MATERIAL}) o arquivo do Sound Physics tem (o
	 * {@code sound_physics_remastered/<arquivo>} da pasta de configuração); 0 sem o arquivo ou ilegível.
	 */
	public static int tagsDeMaterial(Path pastaDeConfig, String arquivo) {
		Path p = pastaDeConfig.resolve("sound_physics_remastered").resolve(arquivo);
		if (!Files.isRegularFile(p)) {
			return 0;
		}
		Properties props = new Properties();
		try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
			props.load(r);
		} catch (IOException | IllegalArgumentException e) {
			return 0;
		}
		int n = 0;
		for (String chave : props.stringPropertyNames()) {
			if (chave.startsWith(TAG_DE_MATERIAL)) {
				n++;
			}
		}
		return n;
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
