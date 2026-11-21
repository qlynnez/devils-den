package com.devilsden.graficos;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * O {@code config/iris.properties} conferido no {@code preLaunch} (a G3, 21/11/2026; a pesquisa dos shaders, 5.2 e 5.3): o Iris o lê ao
 * construir as opções do jogo (o MixinOptions_Entrypoint do Iris 1.7.6), depois do {@code preLaunch}. Se o {@code shaderPack} aponta para um
 * pacote que NÃO existe em {@code shaderpacks/} (nem zip nem pasta), o Iris cai no jogo sem shader, calado: aqui ele passa a apontar para o
 * nosso. Sem o arquivo (o jogo sem o YOSBR) e com o Iris, ele nasce com o nosso, o shader desligado e o aviso de atualização calado.
 * <p>
 * <b>Até a escolha, sem shader:</b> quando ainda não há escolha (sem o graficos.json), o que se escreve aqui leva o {@code enableShaders=false};
 * nada aqui LIGA o shader (quem liga é o degrau escolhido). O pacote que existe (o Photon, a pasta da G1 no jogo de teste) e o nome vazio (o
 * jogador que escolheu "nenhum" na tela do Iris) não se tocam. Conta pura: o teste a roda sem o jogo.
 */
public final class PropriedadesDoIris {
	public static final String ARQUIVO = "iris.properties";

	/** O que a conferência fez. */
	public enum Resultado {
		/** o arquivo não existia: criado com o nosso pacote e o shader desligado */
		CRIADO,
		/** o pacote configurado não existia: apontado para o nosso */
		APONTADO,
		/** nada a fazer */
		NADA
	}

	private PropriedadesDoIris() {
	}

	/**
	 * Confere e, se precisar, escreve. {@code jaEscolheu}: existe o graficos.json; {@code temONosso}: o nosso zip está em shaderpacks/ (sem ele,
	 * não se aponta para ele).
	 */
	public static Resultado conferir(Path config, Path shaderpacks, boolean jaEscolheu, boolean temONosso) throws IOException {
		if (!temONosso) {
			return Resultado.NADA;
		}
		Path arquivo = config.resolve(ARQUIVO);
		if (!Files.isRegularFile(arquivo)) {
			Properties p = new Properties();
			p.setProperty("shaderPack", EntregaDoShader.NOME);
			p.setProperty("enableShaders", "false");
			p.setProperty("disableUpdateMessage", "true");
			gravar(arquivo, p);
			return Resultado.CRIADO;
		}
		Properties p = ler(arquivo);
		String pacote = p.getProperty("shaderPack", "").trim();
		if (pacote.isEmpty() || existe(shaderpacks, pacote)) {
			return Resultado.NADA;
		}
		p.setProperty("shaderPack", EntregaDoShader.NOME);
		if (!jaEscolheu) {
			p.setProperty("enableShaders", "false");
		}
		gravar(arquivo, p);
		return Resultado.APONTADO;
	}

	/** O pacote existe em shaderpacks/ (o zip ou a pasta)? "(internal)" conta como existente (é do próprio Iris). */
	static boolean existe(Path shaderpacks, String pacote) {
		if (pacote.equals("(internal)")) {
			return true;
		}
		try {
			Path p = shaderpacks.resolve(pacote).normalize();
			return p.startsWith(shaderpacks.normalize()) && Files.exists(p);
		} catch (RuntimeException e) {
			return false;
		}
	}

	public static Properties ler(Path arquivo) throws IOException {
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.ISO_8859_1)) {
			p.load(r);
		}
		return p;
	}

	static void gravar(Path arquivo, Properties p) throws IOException {
		Files.createDirectories(arquivo.getParent());
		try (Writer w = Files.newBufferedWriter(arquivo, StandardCharsets.ISO_8859_1)) {
			p.store(w, "Iris: conferido pelo Devils Den (devilsden_graficos) antes do jogo abrir");
		}
	}
}
