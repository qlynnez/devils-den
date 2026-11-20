package com.devilsden.atmosfera.vento;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O catálogo do vento que não se repete (a S2 da Alpha jogável, o pacote 2, 20/11/2026): o que o motor do cliente lê do
 * {@code sounds/vento/manifesto.json}, que o {@code lab/gera_sons.py vento} escreveu no pacote 1. O manifesto é a única fonte das
 * durações (os tiques), dos timbres, das forças, das gêmeas, da paleta de cada bioma e do peso de cada força: ninguém copia esses números
 * no código (o {@code CatalogoDoVentoTest} lê o manifesto de verdade e confere que casa com o sounds.json).
 * <p>
 * Lógica pura (sem o jogo rodando): o cliente abre o arquivo pelo gerenciador de recursos ({@code MotorDoVento}) e chama {@link #ler}.
 */
public final class CatalogoDoVento {
	/** Um segmento da cama (fora), com a sua gêmea de dentro: os dois têm a MESMA duração, amostra por amostra. */
	public record Segmento(String id, String evento, String gemea, String eventoDaGemea, int tiques, String timbre, String forca) {
	}

	/** Um laço do assobio (estático, no laço do OpenAL). */
	public record Laco(String id, String evento, double segundos) {
	}

	/** Uma rajada (curta, mono, com posição). */
	public record Rajada(String id, String evento, int tiques, String tipo) {
	}

	/** O regime do peso da força: o normal e o da tempestade (o calmo sai). */
	public static final String NORMAL = "normal";
	public static final String TEMPESTADE = "tempestade";

	private final List<Segmento> cama;
	private final List<Laco> assobio;
	private final List<Rajada> rajadas;
	private final Map<String, Map<String, Integer>> paleta;
	private final Map<String, Map<String, Integer>> pesoDaForca;
	private final int cruzamentoTiques;
	private final double volumeDeHoje;

	private CatalogoDoVento(List<Segmento> cama, List<Laco> assobio, List<Rajada> rajadas, Map<String, Map<String, Integer>> paleta,
			Map<String, Map<String, Integer>> pesoDaForca, int cruzamentoTiques, double volumeDeHoje) {
		this.cama = Collections.unmodifiableList(cama);
		this.assobio = Collections.unmodifiableList(assobio);
		this.rajadas = Collections.unmodifiableList(rajadas);
		this.paleta = Collections.unmodifiableMap(paleta);
		this.pesoDaForca = Collections.unmodifiableMap(pesoDaForca);
		this.cruzamentoTiques = cruzamentoTiques;
		this.volumeDeHoje = volumeDeHoje;
	}

	/** Lê o manifesto. Falta de campo ou valor fora do lugar: {@link IllegalArgumentException} (o motor fica mudo e avisa no log). */
	public static CatalogoDoVento ler(Reader leitor) {
		JsonObject raiz = JsonParser.parseReader(leitor).getAsJsonObject();
		Map<String, JsonObject> gemeas = new LinkedHashMap<>();
		for (JsonElement el : lista(raiz, "dentro")) {
			JsonObject o = el.getAsJsonObject();
			gemeas.put(texto(o, "id"), o);
		}
		List<Segmento> cama = new ArrayList<>();
		for (JsonElement el : lista(raiz, "cama")) {
			JsonObject o = el.getAsJsonObject();
			String gemea = texto(o, "gemea");
			JsonObject g = gemeas.get(gemea);
			if (g == null) {
				throw new IllegalArgumentException("o segmento " + texto(o, "id") + " pede a gêmea " + gemea + ", que não está no manifesto");
			}
			int tiques = inteiro(o, "tiques");
			if (inteiro(g, "tiques") != tiques) {
				throw new IllegalArgumentException("a gêmea " + gemea + " não tem a duração do segmento " + texto(o, "id"));
			}
			cama.add(new Segmento(texto(o, "id"), texto(o, "evento"), gemea, texto(g, "evento"), tiques, texto(o, "timbre"), texto(o, "forca")));
		}
		List<Laco> assobio = new ArrayList<>();
		for (JsonElement el : lista(raiz, "assobio")) {
			JsonObject o = el.getAsJsonObject();
			assobio.add(new Laco(texto(o, "id"), texto(o, "evento"), o.get("segundos").getAsDouble()));
		}
		List<Rajada> rajadas = new ArrayList<>();
		for (JsonElement el : lista(raiz, "rajada")) {
			JsonObject o = el.getAsJsonObject();
			rajadas.add(new Rajada(texto(o, "id"), texto(o, "evento"), inteiro(o, "tiques"), texto(o, "tipo")));
		}
		if (cama.isEmpty() || assobio.isEmpty() || rajadas.isEmpty()) {
			throw new IllegalArgumentException("o manifesto do vento sem cama, sem assobio ou sem rajada");
		}
		int cruzamento = inteiro(raiz.getAsJsonObject("cruzamento"), "tiques");
		return new CatalogoDoVento(cama, assobio, rajadas, pesos(raiz.getAsJsonObject("paleta")),
				pesos(raiz.getAsJsonObject("peso_da_forca")), cruzamento, raiz.get("volume_de_hoje").getAsDouble());
	}

	private static JsonArray lista(JsonObject o, String nome) {
		JsonArray a = o.getAsJsonArray(nome);
		if (a == null) {
			throw new IllegalArgumentException("o manifesto do vento sem a lista '" + nome + "'");
		}
		return a;
	}

	private static String texto(JsonObject o, String nome) {
		JsonElement el = o.get(nome);
		if (el == null || el.isJsonNull()) {
			throw new IllegalArgumentException("o manifesto do vento sem o campo '" + nome + "'");
		}
		return el.getAsString();
	}

	private static int inteiro(JsonObject o, String nome) {
		if (o == null || !o.has(nome)) {
			throw new IllegalArgumentException("o manifesto do vento sem o campo '" + nome + "'");
		}
		return o.get(nome).getAsInt();
	}

	private static Map<String, Map<String, Integer>> pesos(JsonObject o) {
		if (o == null) {
			throw new IllegalArgumentException("o manifesto do vento sem a paleta ou sem o peso da força");
		}
		Map<String, Map<String, Integer>> fora = new LinkedHashMap<>();
		for (Map.Entry<String, JsonElement> e : o.entrySet()) {
			Map<String, Integer> dentro = new LinkedHashMap<>();
			for (Map.Entry<String, JsonElement> p : e.getValue().getAsJsonObject().entrySet()) {
				dentro.put(p.getKey(), p.getValue().getAsInt());
			}
			fora.put(e.getKey(), Collections.unmodifiableMap(dentro));
		}
		return fora;
	}

	public List<Segmento> cama() {
		return this.cama;
	}

	public List<Laco> assobio() {
		return this.assobio;
	}

	public List<Rajada> rajadas() {
		return this.rajadas;
	}

	public Map<String, Map<String, Integer>> paleta() {
		return this.paleta;
	}

	public Map<String, Map<String, Integer>> pesoDaForca() {
		return this.pesoDaForca;
	}

	/** Os tiques do cruzamento (80): o próximo segmento começa estes tiques DO ARQUIVO antes do fim do atual. */
	public int cruzamentoTiques() {
		return this.cruzamentoTiques;
	}

	/** O volume do vento de hoje (0,5): o nível normal da cama no motor. */
	public double volumeDeHoje() {
		return this.volumeDeHoje;
	}

	/**
	 * O peso de cada segmento da cama: a paleta do bioma × o peso da força do regime (o normal, ou o da tempestade). O bioma sem linha na
	 * paleta (um bioma novo na tag {@code vento}) recebe o peso 1 em todo timbre: o sorteio não encolhe.
	 */
	public Map<String, Double> pesos(String bioma, boolean tempestade) {
		Map<String, Integer> timbres = this.paleta.get(bioma);
		Map<String, Integer> forcas = this.pesoDaForca.get(tempestade ? TEMPESTADE : NORMAL);
		Map<String, Double> pesos = new LinkedHashMap<>();
		for (Segmento s : this.cama) {
			int t = timbres == null ? 1 : timbres.getOrDefault(s.timbre(), 1);
			int f = forcas == null ? 1 : forcas.getOrDefault(s.forca(), 1);
			pesos.put(s.id(), (double) t * f);
		}
		return pesos;
	}
}
