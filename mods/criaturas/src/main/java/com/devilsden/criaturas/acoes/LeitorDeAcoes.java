package com.devilsden.criaturas.acoes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * O LEITOR DAS AÇÕES (a V3, 20/11/2026; o formato 1 das ações, o doc 21): um {@code assets/devilsden_criaturas/acoes/<nome>.json} vira uma
 * {@link Acao}. A conta pura, no lado comum (o teste lê sem o jogo); o cliente monta o {@code AnimationDefinition} ({@code AcoesDaCriatura}).
 * <p>
 * A ação RECUSADA (o formato errado, o tempo fora de ordem, o número inválido, a duração que não bate com o último quadro, o laço fora da
 * duração) levanta {@link IllegalArgumentException} com o porquê: o jogo a deixa de fora e o log diz em voz alta (nunca um quadro com NaN,
 * que deixa a parte sem desenho).
 */
public final class LeitorDeAcoes {
	public static final int FORMATO = 1;
	/** A pasta das ações nos recursos do cliente ({@code assets/devilsden_criaturas/}). */
	public static final String PASTA = "acoes";

	private LeitorDeAcoes() {
	}

	public static Acao ler(JsonObject json, String arquivo) {
		JsonObject dd = objeto(json, "devilsden", arquivo);
		int formato = dd.get("formato").getAsInt();
		if (formato != FORMATO) {
			throw new IllegalArgumentException(arquivo + ": o formato " + formato + " (o leitor conhece o " + FORMATO + ")");
		}
		String nome = dd.has("acao") ? dd.get("acao").getAsString() : arquivo;
		float duracao = numero(json, "duracao", arquivo);
		if (!(duracao > 0.0F)) {
			throw new IllegalArgumentException(arquivo + ": a duração " + duracao);
		}
		boolean laco = false;
		float de = -1.0F;
		float ate = -1.0F;
		JsonElement l = json.get("laco");
		if (l != null && l.isJsonObject()) {
			de = l.getAsJsonObject().get("de").getAsFloat();
			ate = l.getAsJsonObject().get("ate").getAsFloat();
			if (!(de >= 0.0F && ate > de && ate <= duracao + 1e-4F)) {
				throw new IllegalArgumentException(arquivo + ": o laço de " + de + " a " + ate + " fora da duração " + duracao);
			}
		} else if (l != null && l.isJsonPrimitive()) {
			laco = l.getAsBoolean();
		}
		List<String> gatilhos = new ArrayList<>();
		if (json.has("gatilhos")) {
			for (JsonElement g : json.getAsJsonArray("gatilhos")) {
				gatilhos.add(g.getAsString());
			}
		}
		float entra = 0.1F;
		float sai = 0.2F;
		if (json.has("mistura")) {
			JsonObject m = json.getAsJsonObject("mistura");
			entra = m.has("entra") ? m.get("entra").getAsFloat() : entra;
			sai = m.has("sai") ? m.get("sai").getAsFloat() : sai;
		}
		boolean cabecaLivre = json.has("cabeca") && json.get("cabeca").getAsString().equals("jogador");
		boolean apoios = json.has("apoios") && json.get("apoios").getAsBoolean();
		boolean espelhavel = json.has("espelhavel") && json.get("espelhavel").getAsBoolean();
		boolean soma = json.has("camada") && json.get("camada").getAsString().equals("soma");
		boolean ikDosAlvos = json.has("ik") && json.get("ik").getAsString().equals("alvos");
		if (json.has("interpolacao") && !json.get("interpolacao").getAsString().equals("catmullrom")) {
			throw new IllegalArgumentException(arquivo + ": a interpolação " + json.get("interpolacao").getAsString() + " (o formato 1 só tem a catmullrom)");
		}
		Map<String, Acao.Canais> ossos = new LinkedHashMap<>();
		JsonObject os = objeto(json, "ossos", arquivo);
		float ultimo = 0.0F;
		for (Map.Entry<String, JsonElement> e : os.entrySet()) {
			JsonObject c = e.getValue().getAsJsonObject();
			float[][] rot = c.has("rotacao") ? chaves(c.getAsJsonArray("rotacao"), arquivo + "/" + e.getKey() + "/rotacao") : null;
			float[][] pos = c.has("posicao") ? chaves(c.getAsJsonArray("posicao"), arquivo + "/" + e.getKey() + "/posicao") : null;
			if (rot == null && pos == null) {
				continue;
			}
			ultimo = Math.max(ultimo, Math.max(fim(rot), fim(pos)));
			ossos.put(e.getKey(), new Acao.Canais(rot, pos));
		}
		Map<String, float[][]> alvos = new LinkedHashMap<>();
		if (json.has("alvos")) {
			for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("alvos").entrySet()) {
				float[][] k = chaves(e.getValue().getAsJsonArray(), arquivo + "/alvos/" + e.getKey());
				ultimo = Math.max(ultimo, fim(k));
				alvos.put(e.getKey(), k);
			}
		}
		if (Math.abs(ultimo - duracao) > 1e-3F) {
			throw new IllegalArgumentException(arquivo + ": o último quadro em " + ultimo + " s e a duração " + duracao + " s");
		}
		float tremorDe = -1.0F;
		float tremorAte = -1.0F;
		JsonElement tr = json.get("tremor");
		if (tr != null && tr.isJsonObject()) {
			tremorDe = tr.getAsJsonObject().get("de").getAsFloat();
			tremorAte = tr.getAsJsonObject().get("ate").getAsFloat();
			if (!(tremorDe >= 0.0F && tremorAte > tremorDe && tremorAte <= duracao + 1e-4F)) {
				throw new IllegalArgumentException(arquivo + ": o tremor de " + tremorDe + " a " + tremorAte + " fora da duração " + duracao);
			}
		}
		if (ikDosAlvos && alvos.isEmpty()) {
			throw new IllegalArgumentException(arquivo + ": o \"ik\": \"alvos\" sem os alvos");
		}
		return new Acao(nome, duracao, laco, de, ate, List.copyOf(gatilhos), entra, sai, cabecaLivre, apoios, espelhavel, soma, ossos, alvos,
				ikDosAlvos, tremorDe, tremorAte);
	}

	private static float fim(float[][] k) {
		return k == null || k.length == 0 ? 0.0F : k[k.length - 1][0];
	}

	private static JsonObject objeto(JsonObject json, String chave, String arquivo) {
		if (!json.has(chave) || !json.get(chave).isJsonObject()) {
			throw new IllegalArgumentException(arquivo + ": falta o \"" + chave + "\"");
		}
		return json.getAsJsonObject(chave);
	}

	private static float numero(JsonObject json, String chave, String arquivo) {
		if (!json.has(chave)) {
			throw new IllegalArgumentException(arquivo + ": falta o \"" + chave + "\"");
		}
		return json.get(chave).getAsFloat();
	}

	private static float[][] chaves(JsonArray a, String onde) {
		if (a.isEmpty()) {
			throw new IllegalArgumentException(onde + ": nenhum quadro-chave");
		}
		float[][] s = new float[a.size()][];
		float antes = -Float.MAX_VALUE;
		for (int i = 0; i < a.size(); i++) {
			JsonArray q = a.get(i).getAsJsonArray();
			if (q.size() != 4) {
				throw new IllegalArgumentException(onde + ": o quadro " + i + " com " + q.size() + " números (o formato: [t, x, y, z])");
			}
			float[] v = new float[4];
			for (int k = 0; k < 4; k++) {
				v[k] = q.get(k).getAsFloat();
				if (!Float.isFinite(v[k])) {
					throw new IllegalArgumentException(onde + ": o quadro " + i + " com um número inválido");
				}
			}
			if (!(v[0] > antes)) {
				throw new IllegalArgumentException(onde + ": o tempo fora de ordem no quadro " + i);
			}
			antes = v[0];
			s[i] = v;
		}
		return s;
	}

	/**
	 * O valor de um canal no tempo {@code t} (s), como o {@code KeyframeAnimations.animate} faz (o espelho: o {@code Mth.binarySearch}, o i e
	 * o j, a fração presa e a CATMULLROM do quadro-chave de chegada, com as pontas presas). Usado nos alvos do IK e no teste.
	 */
	public static void avaliar(float[][] chaves, float t, float[] saida) {
		int n = chaves.length;
		int lo = 0;
		int hi = n;
		while (lo < hi) {
			int m = (lo + hi) >>> 1;
			if (t <= chaves[m][0]) {
				hi = m;
			} else {
				lo = m + 1;
			}
		}
		int i = Math.max(0, lo - 1);
		int j = Math.min(n - 1, i + 1);
		float k = j != i ? Math.max(0.0F, Math.min(1.0F, (t - chaves[i][0]) / (chaves[j][0] - chaves[i][0]))) : 0.0F;
		float[] p0 = chaves[Math.max(0, i - 1)];
		float[] p1 = chaves[i];
		float[] p2 = chaves[j];
		float[] p3 = chaves[Math.min(n - 1, j + 1)];
		for (int e = 1; e <= 3; e++) {
			saida[e - 1] = catmullrom(k, p0[e], p1[e], p2[e], p3[e]);
		}
	}

	/** A {@code Mth.catmullrom} do jogo ({@code Mth.java:504-506}). */
	public static float catmullrom(float f, float a, float b, float c, float d) {
		return 0.5F * (2.0F * b + (c - a) * f + (2.0F * a - 5.0F * b + 4.0F * c - d) * f * f + (3.0F * b - a - 3.0F * c + d) * f * f * f);
	}
}
