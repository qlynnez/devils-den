package com.devilsden.graficos.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import com.devilsden.graficos.DevilsDenGraficos;
import com.devilsden.graficos.EntregaDoShader;
import com.devilsden.graficos.PerfisDoShader;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/**
 * O {@code DevilsDenShaders.zip} de dentro do jar (a G3, 21/11/2026): o build o monta da pasta da G1 ({@code pack/shaderpacks/DevilsDenShaders/})
 * no {@code devilsden_graficos/DevilsDenShaders.zip} do jar. Lido pelo contêiner do mod (o {@code findPath} acha nas raízes do mod no jogo de
 * verdade e no de teste), ou, sem ele, pelo carregador de classes. Só Java e o Fabric Loader: serve ao {@code preLaunch}.
 */
final class ShaderDoJar {
	private ShaderDoJar() {
	}

	/** Os bytes do zip; vazio se o jar não o traz. */
	static Optional<byte[]> bytes() {
		try {
			Optional<ModContainer> mod = FabricLoader.getInstance().getModContainer(DevilsDenGraficos.MOD_ID);
			if (mod.isPresent()) {
				Optional<Path> p = mod.get().findPath(EntregaDoShader.DENTRO_DO_JAR);
				if (p.isPresent() && Files.isRegularFile(p.get())) {
					return Optional.of(Files.readAllBytes(p.get()));
				}
			}
			InputStream in = ShaderDoJar.class.getClassLoader().getResourceAsStream(EntregaDoShader.DENTRO_DO_JAR);
			return in == null ? Optional.empty() : Optional.of(EntregaDoShader.ler(in));
		} catch (IOException e) {
			DevilsDenGraficos.LOGGER.warn("[{}] não deu para ler o {} do jar: {}", DevilsDenGraficos.MOD_ID, EntregaDoShader.DENTRO_DO_JAR,
					e.toString());
			return Optional.empty();
		}
	}

	/** Os perfis do shader do jar (o shaders/shaders.properties), cada um com as opções resolvidas; vazio sem o zip. */
	static Map<String, Map<String, String>> perfis() {
		try {
			Optional<byte[]> zip = bytes();
			if (zip.isEmpty()) {
				return Map.of();
			}
			byte[] props = EntregaDoShader.arquivoDoZip(zip.get(), "shaders/shaders.properties");
			return props == null ? Map.of() : PerfisDoShader.ler(new String(props, StandardCharsets.ISO_8859_1));
		} catch (IOException e) {
			DevilsDenGraficos.LOGGER.warn("[{}] não deu para ler os perfis do shader: {}", DevilsDenGraficos.MOD_ID, e.toString());
			return Map.of();
		}
	}
}
