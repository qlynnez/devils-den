package com.devilsden.graficos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A ESCOLHA GUARDADA (a G3, 21/11/2026): {@code config/devilsden/graficos.json}, o degrau que o jogador escolheu, as opções do shader como
 * o Iris as deixou no {@code DevilsDenShaders.zip.txt} logo depois da escolha (para o "Personalizado": o jogador que mexeu nos ajustes finos)
 * e a hora. <b>Sem o arquivo, ainda não há escolha</b>: a 1ª abertura mostra a tela "Escolha a qualidade gráfica" e o Desenho fica em 1,0 (o
 * jogo de teste das outras frentes não muda). Conta pura (o Gson do jogo, nenhum tipo do Minecraft): o teste a roda sem o jogo.
 */
public record Preferencias(Degrau degrau, Map<String, String> opcoesDoShader, String escolhidoEm) {
	/** O arquivo, dentro da pasta config do jogo. */
	public static final String ARQUIVO = "devilsden/graficos.json";
	/** A versão do formato. */
	public static final int VERSAO = 1;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	public Preferencias {
		opcoesDoShader = Collections.unmodifiableMap(new TreeMap<>(opcoesDoShader == null ? Map.of() : opcoesDoShader));
	}

	public static Path caminho(Path config) {
		return config.resolve(ARQUIVO);
	}

	/** Já houve escolha? (o arquivo existe; a 1ª abertura pergunta só sem ele). */
	public static boolean existe(Path config) {
		return Files.isRegularFile(caminho(config));
	}

	/** A escolha guardada; vazio sem o arquivo ou com ele ilegível (o ilegível conta como "sem escolha": a 1ª abertura pergunta de novo). */
	public static Optional<Preferencias> ler(Path config) {
		Path p = caminho(config);
		if (!Files.isRegularFile(p)) {
			return Optional.empty();
		}
		try {
			JsonObject o = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
			Optional<Degrau> d = Degrau.porNome(o.has("degrau") ? o.get("degrau").getAsString() : null);
			if (d.isEmpty()) {
				return Optional.empty();
			}
			Map<String, String> opcoes = new TreeMap<>();
			if (o.has("opcoesDoShader") && o.get("opcoesDoShader").isJsonObject()) {
				for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("opcoesDoShader").entrySet()) {
					opcoes.put(e.getKey(), e.getValue().getAsString());
				}
			}
			return Optional.of(new Preferencias(d.get(), opcoes, o.has("escolhidoEm") ? o.get("escolhidoEm").getAsString() : ""));
		} catch (IOException | RuntimeException e) {
			return Optional.empty();
		}
	}

	/** Grava (pelo arquivo temporário e a troca, para nunca deixar o arquivo pela metade). */
	public void gravar(Path config) throws IOException {
		JsonObject o = new JsonObject();
		o.addProperty("versao", VERSAO);
		o.addProperty("degrau", this.degrau.nome);
		o.addProperty("escolhidoEm", this.escolhidoEm);
		JsonObject opcoes = new JsonObject();
		this.opcoesDoShader.forEach(opcoes::addProperty);
		o.add("opcoesDoShader", opcoes);
		Path p = caminho(config);
		Files.createDirectories(p.getParent());
		Path tmp = p.resolveSibling(p.getFileName() + ".novo");
		Files.writeString(tmp, GSON.toJson(o) + "\n", StandardCharsets.UTF_8);
		Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
	}
}
