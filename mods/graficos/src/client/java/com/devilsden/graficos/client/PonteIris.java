package com.devilsden.graficos.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;
import java.util.TreeMap;

import com.devilsden.graficos.Degrau;
import com.devilsden.graficos.EntregaDoShader;

import net.irisshaders.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.gui.screens.Screen;

/**
 * A PONTE DO IRIS 1.7.6 (a G3, 21/11/2026; o último do 1.20.1). <b>Só se toca com o Iris carregado</b> ({@link ModsDeFora#IRIS}, fora desta
 * classe). Compila contra o jar do cache (o modCompileOnly do mods/graficos/build.gradle, a família build).
 * <p>
 * FATO (o jar do cache, pelo javap): a API pública {@code net.irisshaders.iris.api.v0.IrisApi} ({@code getConfig().areShadersEnabled()};
 * {@code getConfig().setShadersEnabledAndApply(boolean)}, que liga ou desliga, grava o iris.properties e chama o {@code Iris.reload()}, que
 * relê o pacote e o {@code .zip.txt}; {@code openMainIrisScreenObj(pai)}, que cria a tela sem abrir; {@code isShaderPackInUse()}). A API
 * pública não troca o pacote nem o perfil: o pacote pelo código interno ({@code Iris.getIrisConfig().setShaderPackName}, o IrisConfig do
 * 1.7.6) e o perfil pelo arquivo {@code shaderpacks/DevilsDenShaders.zip.txt} (as chaves do perfil; as outras do jogador ficam), que o
 * reload lê e regrava com os valores em uso (só os que diferem do padrão do pacote).
 */
final class PonteIris {
	/** O arquivo das opções do nosso pacote (o Iris: o nome do pacote + ".txt"). */
	static final String TXT = EntregaDoShader.NOME + ".txt";

	private PonteIris() {
	}

	/** O resultado do aplicar no Iris: as opções do shader como o Iris as deixou (para o "Personalizado") e o aviso, se houve. */
	record Aplicado(Map<String, String> opcoesDoShader, String aviso) {
	}

	/**
	 * Liga o nosso pacote com as opções do perfil (ou desliga, no Mínimo) e recarrega. {@code perfil}: as opções do perfil do degrau (o
	 * PerfisDoShader, do zip do jar); vazio se o degrau é sem shader.
	 */
	static Aplicado aplicar(Degrau d, Map<String, String> perfil, Path shaderpacks) {
		boolean ligado = IrisApi.getInstance().getConfig().areShadersEnabled();
		if (!d.comShader()) {
			if (ligado) {
				IrisApi.getInstance().getConfig().setShadersEnabledAndApply(false);
			}
			return new Aplicado(Map.of(), null);
		}
		String aviso = null;
		Path txt = shaderpacks.resolve(TXT);
		try {
			Map<String, String> doJogador = lerTxt(txt);
			Map<String, String> novas = new LinkedHashMap<>(doJogador);
			novas.putAll(perfil);
			gravarTxt(txt, novas);
		} catch (IOException e) {
			aviso = "não deu para gravar as opções do shader (" + TXT + "): " + e.getMessage();
		}
		Optional<String> pacote = Iris.getIrisConfig().getShaderPackName();
		if (pacote.isEmpty() || !pacote.get().equals(EntregaDoShader.NOME)) {
			Iris.getIrisConfig().setShaderPackName(EntregaDoShader.NOME);
		}
		// grava o iris.properties (o pacote e o ligado) e recarrega: o reload lê o .zip.txt e o regrava com os valores em uso
		IrisApi.getInstance().getConfig().setShadersEnabledAndApply(true);
		Optional<Exception> erro = Iris.getStoredError();
		if (erro.isPresent()) {
			aviso = "o Iris não carregou o shader: " + erro.get().getMessage();
		}
		try {
			return new Aplicado(lerTxt(txt), aviso);
		} catch (IOException e) {
			return new Aplicado(Map.of(), aviso);
		}
	}

	/** O shader está ligado (o iris.properties)? */
	static boolean ligado() {
		return IrisApi.getInstance().getConfig().areShadersEnabled();
	}

	/** O pacote configurado é o nosso? */
	static boolean pacoteENosso() {
		return Iris.getIrisConfig().getShaderPackName().map(EntregaDoShader.NOME::equals).orElse(false);
	}

	/** O nome do pacote configurado (vazio = nenhum). */
	static String pacote() {
		return Iris.getIrisConfig().getShaderPackName().orElse("");
	}

	/** O pipeline do shader está em uso (o pacote carregado e compilado)? */
	static boolean emUso() {
		return IrisApi.getInstance().isShaderPackInUse();
	}

	/** A tela de pacotes do Iris (os ajustes finos), criada pela API pública. */
	static Screen tela(Screen pai) {
		return (Screen) IrisApi.getInstance().openMainIrisScreenObj(pai);
	}

	/** As opções do .zip.txt (vazio sem o arquivo), ordenadas. */
	static Map<String, String> lerTxt(Path txt) throws IOException {
		Map<String, String> m = new TreeMap<>();
		if (!Files.isRegularFile(txt)) {
			return m;
		}
		Properties p = new Properties();
		try (Reader r = Files.newBufferedReader(txt, StandardCharsets.ISO_8859_1)) {
			p.load(r);
		}
		for (String k : p.stringPropertyNames()) {
			m.put(k, p.getProperty(k));
		}
		return m;
	}

	private static void gravarTxt(Path txt, Map<String, String> opcoes) throws IOException {
		Properties p = new Properties();
		p.putAll(opcoes);
		Files.createDirectories(txt.getParent());
		try (Writer w = Files.newBufferedWriter(txt, StandardCharsets.ISO_8859_1)) {
			p.store(w, "Devils Den Shaders: as opções do degrau escolhido no menu Qualidade gráfica (devilsden_graficos)");
		}
	}
}
