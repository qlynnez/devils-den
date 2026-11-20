package com.devilsden.criaturas.corpo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * O LEITOR da biblioteca de peças (a V1, pacote 2, 20/11/2026; o formato 1 do doc 21, 2.4): o JSON do Blockbench de um {@code .bbmodel} vira
 * uma {@link Peca}. Conta pura, sem o jogo: o {@code BibliotecaDePecas} do cliente acha os arquivos no recarregar dos recursos e chama este
 * leitor; o teste o chama com o arquivo dos recursos.
 * <p>
 * O que ele RECUSA em voz alta (uma exceção com o porquê; o cliente a põe no log e deixa a peça de fora): o arquivo sem o campo
 * {@code "devilsden"} ou com outro formato; a resolução que não é 128 × 128 (o tamanho da pele); o NOME REPETIDO na peça (o
 * {@code PartDefinition.addOrReplaceChild} trocaria o filho de mesmo nome em silêncio, e a animação acha o osso pelo nome em qualquer galho);
 * o cubo girado (no formato 1 só o grupo gira); o cubo solto fora de um grupo; o cubo que não existe; o estado de mais de um quadro (as ações
 * da V3 são outro arquivo) e o canal desconhecido.
 */
public final class LeitorDePecas {
	/** A versão do formato que este leitor lê. */
	public static final int FORMATO = 1;
	/** A pasta das peças, dentro de {@code assets/devilsden_criaturas/}. */
	public static final String PASTA = "models/criatura";
	/** O tamanho da textura (a UV de caixa de todas as peças cabe nele). */
	public static final int TEXTURA = 128;

	private LeitorDePecas() {
	}

	/**
	 * Lê uma peça.
	 *
	 * @param arquivo o nome do arquivo (sem a pasta e a extensão), para as mensagens e quando o campo {@code "peca"} falta
	 * @throws IllegalArgumentException com o porquê, se a peça é recusada
	 */
	public static Peca ler(JsonObject json, String arquivo) {
		JsonObject dd = json.has("devilsden") && json.get("devilsden").isJsonObject() ? json.getAsJsonObject("devilsden") : null;
		if (dd == null) {
			throw new IllegalArgumentException(arquivo + ": sem o campo \"devilsden\" (o formato da biblioteca de peças)");
		}
		int formato = dd.has("formato") ? dd.get("formato").getAsInt() : -1;
		if (formato != FORMATO) {
			throw new IllegalArgumentException(arquivo + ": o formato " + formato + " (este leitor lê o " + FORMATO + ")");
		}
		String nome = dd.has("peca") ? dd.get("peca").getAsString() : arquivo;
		String familia = dd.has("familia") && !dd.get("familia").isJsonNull() ? dd.get("familia").getAsString() : null;
		JsonObject resolucao = json.getAsJsonObject("resolution");
		if (resolucao == null || resolucao.get("width").getAsInt() != TEXTURA || resolucao.get("height").getAsInt() != TEXTURA) {
			throw new IllegalArgumentException(arquivo + ": a resolução tem de ser " + TEXTURA + " × " + TEXTURA + " (o tamanho da pele)");
		}
		Map<String, JsonObject> elementos = new HashMap<>();
		if (json.has("elements")) {
			for (JsonElement e : json.getAsJsonArray("elements")) {
				JsonObject el = e.getAsJsonObject();
				elementos.put(el.get("uuid").getAsString(), el);
			}
		}
		Set<String> nomes = new HashSet<>();
		Map<String, String> nomePorUuid = new HashMap<>();
		List<Peca.Grupo> grupos = new ArrayList<>();
		for (JsonElement g : json.getAsJsonArray("outliner")) {
			if (!g.isJsonObject()) {
				throw new IllegalArgumentException(arquivo + ": um cubo solto fora de grupo no outliner (" + g + ")");
			}
			grupos.add(grupo(g.getAsJsonObject(), elementos, nomes, nomePorUuid, arquivo));
		}
		if (grupos.isEmpty()) {
			throw new IllegalArgumentException(arquivo + ": nenhum grupo no outliner");
		}
		Map<String, Peca.Estado> estados = new LinkedHashMap<>();
		if (json.has("animations")) {
			for (JsonElement a : json.getAsJsonArray("animations")) {
				Peca.Estado estado = estado(a.getAsJsonObject(), nomePorUuid, arquivo);
				if (estados.put(estado.nome(), estado) != null) {
					throw new IllegalArgumentException(arquivo + ": o estado " + estado.nome() + " aparece duas vezes");
				}
			}
		}
		return new Peca(nome, formato, familia, List.copyOf(grupos), Map.copyOf(estados));
	}

	private static Peca.Grupo grupo(JsonObject g, Map<String, JsonObject> elementos, Set<String> nomes, Map<String, String> nomePorUuid,
			String arquivo) {
		String nome = g.get("name").getAsString();
		if (!nomes.add(nome)) {
			throw new IllegalArgumentException(arquivo + ": o nome " + nome
					+ " aparece duas vezes na árvore (o addOrReplaceChild trocaria um pelo outro em silêncio)");
		}
		if (g.has("uuid")) {
			nomePorUuid.put(g.get("uuid").getAsString(), nome);
		}
		float[] origem = numeros(g.getAsJsonArray("origin"), 3);
		float[] rotacao = g.has("rotation") ? numeros(g.getAsJsonArray("rotation"), 3) : new float[3];
		List<Peca.Cubo> cubos = new ArrayList<>();
		List<Peca.Grupo> filhos = new ArrayList<>();
		if (g.has("children")) {
			for (JsonElement filho : g.getAsJsonArray("children")) {
				if (filho.isJsonPrimitive()) {
					JsonObject e = elementos.get(filho.getAsString());
					if (e == null) {
						throw new IllegalArgumentException(arquivo + ": o grupo " + nome + " cita o cubo " + filho.getAsString() + ", que não existe");
					}
					cubos.add(cubo(e, nome, arquivo));
				} else if (filho.isJsonObject()) {
					filhos.add(grupo(filho.getAsJsonObject(), elementos, nomes, nomePorUuid, arquivo));
				}
			}
		}
		return new Peca.Grupo(nome, origem, rotacao, List.copyOf(cubos), List.copyOf(filhos));
	}

	private static Peca.Cubo cubo(JsonObject e, String grupo, String arquivo) {
		String nome = e.has("name") ? e.get("name").getAsString() : "";
		if (e.has("rotation")) {
			for (float r : numeros(e.getAsJsonArray("rotation"), 3)) {
				if (Math.abs(r) > 1e-4F) {
					throw new IllegalArgumentException(arquivo + ": o cubo " + nome + " (no grupo " + grupo
							+ ") é girado: no formato 1 só o grupo gira");
				}
			}
		}
		float[] de = numeros(e.getAsJsonArray("from"), 3);
		float[] ate = numeros(e.getAsJsonArray("to"), 3);
		for (int i = 0; i < 3; i++) {
			if (ate[i] < de[i]) {
				throw new IllegalArgumentException(arquivo + ": o cubo " + nome + " tem o \"to\" menor que o \"from\"");
			}
		}
		float[] uv = e.has("uv_offset") ? numeros(e.getAsJsonArray("uv_offset"), 2) : new float[2];
		return new Peca.Cubo(nome, de, ate, (int) uv[0], (int) uv[1]);
	}

	private static Peca.Estado estado(JsonObject a, Map<String, String> nomePorUuid, String arquivo) {
		String nome = a.get("name").getAsString();
		Map<String, Peca.Canais> porParte = new LinkedHashMap<>();
		if (a.has("animators")) {
			for (Map.Entry<String, JsonElement> an : a.getAsJsonObject("animators").entrySet()) {
				JsonObject animador = an.getValue().getAsJsonObject();
				// o nome da parte: o "name" do animador (o Blockbench o grava) ou o do grupo da uuid
				String parte = animador.has("name") ? animador.get("name").getAsString() : nomePorUuid.get(an.getKey());
				if (parte == null) {
					throw new IllegalArgumentException(arquivo + ": o estado " + nome + " mexe numa parte sem nome (" + an.getKey() + ")");
				}
				float[] posicao = null;
				float[] rotacao = null;
				float[] escala = null;
				if (animador.has("keyframes")) {
					for (JsonElement k : animador.getAsJsonArray("keyframes")) {
						JsonObject q = k.getAsJsonObject();
						float tempo = q.has("time") ? q.get("time").getAsFloat() : 0F;
						if (Math.abs(tempo) > 1e-6F) {
							throw new IllegalArgumentException(arquivo + ": o estado " + nome + " tem um quadro no tempo " + tempo
									+ ": o estado é de um quadro só (as ações da V3 são outro arquivo)");
						}
						JsonObject p = q.getAsJsonArray("data_points").get(0).getAsJsonObject();
						float[] v = {p.get("x").getAsFloat(), p.get("y").getAsFloat(), p.get("z").getAsFloat()};
						switch (q.get("channel").getAsString()) {
							case "position" -> posicao = v;
							case "rotation" -> rotacao = v;
							case "scale" -> escala = v;
							default -> throw new IllegalArgumentException(arquivo + ": o estado " + nome + " tem o canal "
									+ q.get("channel").getAsString());
						}
					}
				}
				if (porParte.put(parte, new Peca.Canais(posicao, rotacao, escala)) != null) {
					throw new IllegalArgumentException(arquivo + ": o estado " + nome + " mexe duas vezes na parte " + parte);
				}
			}
		}
		return new Peca.Estado(nome, Map.copyOf(porParte));
	}

	private static float[] numeros(JsonArray a, int n) {
		if (a == null || a.size() < n) {
			throw new IllegalArgumentException("esperava " + n + " números e veio " + a);
		}
		float[] v = new float[n];
		for (int i = 0; i < n; i++) {
			v[i] = a.get(i).getAsFloat();
		}
		return v;
	}
}
