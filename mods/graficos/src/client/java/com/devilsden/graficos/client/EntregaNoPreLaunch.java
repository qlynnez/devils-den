package com.devilsden.graficos.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import com.devilsden.graficos.DevilsDenGraficos;
import com.devilsden.graficos.EntregaDoShader;
import com.devilsden.graficos.Preferencias;
import com.devilsden.graficos.PropriedadesDoIris;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/**
 * A ENTREGA DO SHADER NO {@code preLaunch} (a G3, 21/11/2026; o plano da Alpha, 2.4 e 5.4): roda antes do jogo e do Iris (o YOSBR copia os
 * padrões antes, no adaptador de linguagem dele, que o Loader cria antes de qualquer ponto de entrada). Só Java e o Fabric Loader: nenhuma
 * classe do Minecraft se carrega aqui.
 * <ol>
 * <li>o {@code DevilsDenShaders.zip} do jar em {@code shaderpacks/}: copiado se falta, regravado se o SHA-256 difere (a {@link EntregaDoShader});
 * o {@code DevilsDenShaders.zip.txt} nunca é tocado;</li>
 * <li>com o Iris: o {@code config/iris.properties} conferido (a {@link PropriedadesDoIris}: o pacote que sumiu aponta para o nosso; até a
 * escolha, sem shader).</li>
 * </ol>
 * Nenhum erro derruba o jogo: o aviso vai ao log, e o jogo abre com o que havia.
 */
public final class EntregaNoPreLaunch implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		Path jogo = FabricLoader.getInstance().getGameDir();
		Path config = FabricLoader.getInstance().getConfigDir();
		Path shaderpacks = jogo.resolve("shaderpacks");
		String id = DevilsDenGraficos.MOD_ID;
		try {
			Optional<byte[]> zip = ShaderDoJar.bytes();
			EntregaDoShader.Resultado r = zip.isPresent() ? EntregaDoShader.entregar(zip.get(), shaderpacks) : EntregaDoShader.Resultado.SEM_SHADER_NO_JAR;
			String hash = zip.map(EntregaDoShader::sha256).map(h -> h.substring(0, 12)).orElse("-");
			DevilsDenGraficos.LOGGER.info("[{}] a entrega do shader: {} ({} em shaderpacks/, o SHA-256 do jar {}...)", id, r, EntregaDoShader.NOME, hash);
		} catch (Exception e) {
			DevilsDenGraficos.LOGGER.warn("[{}] a entrega do shader falhou; o jogo segue com o que havia em shaderpacks/: {}", id, e.toString());
		}
		if (!FabricLoader.getInstance().isModLoaded("iris")) {
			return;
		}
		try {
			boolean temONosso = Files.isRegularFile(shaderpacks.resolve(EntregaDoShader.NOME));
			PropriedadesDoIris.Resultado r = PropriedadesDoIris.conferir(config, shaderpacks, Preferencias.existe(config), temONosso);
			DevilsDenGraficos.LOGGER.info("[{}] o iris.properties conferido: {}{}", id, r,
					Preferencias.existe(config) ? "" : " (ainda sem escolha: a 1ª abertura pergunta, e até lá sem shader)");
		} catch (Exception e) {
			DevilsDenGraficos.LOGGER.warn("[{}] não deu para conferir o iris.properties: {}", id, e.toString());
		}
	}
}
