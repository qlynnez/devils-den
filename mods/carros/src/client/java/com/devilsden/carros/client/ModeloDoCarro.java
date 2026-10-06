package com.devilsden.carros.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.carros.DevilsDenCarros;
import com.devilsden.carros.TipoDeCarro;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * O modelo de um tipo de carro, lido do .bbmodel do Blockbench (o que lab/gera_carros.py escreve, e que o
 * dono pode abrir e mexer). Monta as peças como as dos mobs do jogo: cada grupo do Blockbench vira uma
 * parte (com o pivô no "origin" do grupo), cada cubo uma caixa com a "uv_offset", e X e Y trocam de
 * sinal (o desenhista, CarroRenderer, desvira com a escala (-1, -1, 1), como o jogo faz com os mobs).
 * As partes que se mexem: as duas portas da frente, o porta-malas, as rodas e os aros (a roda sem o pneu).
 */
public final class ModeloDoCarro {
	public final ModelPart raiz;
	public final ModelPart portaEsquerda;
	public final ModelPart portaDireita;
	public final ModelPart portaMalas;
	public final ModelPart rodas;
	public final ModelPart aros;
	/** Todas as partes pelo nome do grupo (para mostrar a versão amassada de uma zona, por exemplo). */
	public final Map<String, ModelPart> partes = new HashMap<>();
	public final ResourceLocation pintura;
	public final ResourceLocation[] detalhes = new ResourceLocation[3];
	public final ResourceLocation[] ferrugem = new ResourceLocation[3];

	private ModeloDoCarro(ModelPart raiz, TipoDeCarro tipo, List<List<String>> caminhos) {
		this.raiz = raiz;
		for (List<String> caminho : caminhos) {
			ModelPart p = raiz;
			for (String nome : caminho) {
				p = p.getChild(nome);
			}
			this.partes.put(caminho.get(caminho.size() - 1), p);
		}
		ModelPart carro = raiz.getChild("carro");
		this.portaEsquerda = carro.getChild("porta_esquerda");
		this.portaDireita = carro.getChild("porta_direita");
		this.portaMalas = carro.getChild("porta_malas");
		this.rodas = carro.getChild("rodas");
		this.aros = carro.getChild("aros");
		String n = tipo.nome();
		this.pintura = DevilsDenCarros.id("textures/carro/" + n + "_pintura.png");
		String[] vidros = {"inteiro", "trincado", "sem"};
		for (int i = 0; i < 3; i++) {
			this.detalhes[i] = DevilsDenCarros.id("textures/carro/" + n + "_detalhes_" + vidros[i] + ".png");
			this.ferrugem[i] = DevilsDenCarros.id("textures/carro/" + n + "_ferrugem_" + (i + 1) + ".png");
		}
	}

	/** Lê o .bbmodel (já aberto em JSON). */
	static ModeloDoCarro ler(JsonObject json, TipoDeCarro tipo) {
		JsonObject resolucao = json.getAsJsonObject("resolution");
		int largura = resolucao.get("width").getAsInt();
		int altura = resolucao.get("height").getAsInt();
		Map<String, JsonObject> elementos = new HashMap<>();
		for (JsonElement e : json.getAsJsonArray("elements")) {
			JsonObject el = e.getAsJsonObject();
			elementos.put(el.get("uuid").getAsString(), el);
		}
		MeshDefinition malha = new MeshDefinition();
		List<List<String>> caminhos = new ArrayList<>();
		for (JsonElement g : json.getAsJsonArray("outliner")) {
			if (g.isJsonObject()) {
				grupo(malha.getRoot(), g.getAsJsonObject(), new float[3], elementos, List.of(), caminhos);
			}
		}
		return new ModeloDoCarro(LayerDefinition.create(malha, largura, altura).bakeRoot(), tipo, caminhos);
	}

	private static void grupo(PartDefinition pai, JsonObject g, float[] origemDoPai, Map<String, JsonObject> elementos, List<String> caminhoDoPai,
			List<List<String>> caminhos) {
		List<String> caminho = new ArrayList<>(caminhoDoPai);
		caminho.add(g.get("name").getAsString());
		caminhos.add(caminho);
		float[] o = numeros(g.getAsJsonArray("origin"));
		// a rotação do grupo, em graus, como o Blockbench guarda (no espaço do gerador): no modelo, com X e Y
		// trocados de sinal, a rotação em X e em Y troca de sinal e a em Z não (S·R·S, S = diag(-1, -1, 1);
		// docs/aprendizados/o-modelo-invertido-inverte-a-rotacao.md)
		float[] r = g.has("rotation") ? numeros(g.getAsJsonArray("rotation")) : new float[3];
		CubeListBuilder cubos = CubeListBuilder.create();
		List<JsonObject> subgrupos = new ArrayList<>();
		for (JsonElement filho : g.getAsJsonArray("children")) {
			if (filho.isJsonPrimitive()) {
				JsonObject e = elementos.get(filho.getAsString());
				if (e == null) {
					continue;
				}
				float[] de = numeros(e.getAsJsonArray("from"));
				float[] ate = numeros(e.getAsJsonArray("to"));
				float[] uv = numeros(e.getAsJsonArray("uv_offset"));
				cubos.texOffs((int) uv[0], (int) uv[1]).addBox(-(ate[0] - o[0]), -(ate[1] - o[1]), de[2] - o[2], ate[0] - de[0], ate[1] - de[1],
						ate[2] - de[2]);
			} else if (filho.isJsonObject()) {
				subgrupos.add(filho.getAsJsonObject());
			}
		}
		PartDefinition parte = pai.addOrReplaceChild(g.get("name").getAsString(), cubos,
				PartPose.offsetAndRotation(-(o[0] - origemDoPai[0]), -(o[1] - origemDoPai[1]), o[2] - origemDoPai[2],
						(float) Math.toRadians(-r[0]), (float) Math.toRadians(-r[1]), (float) Math.toRadians(r[2])));
		for (JsonObject s : subgrupos) {
			grupo(parte, s, o, elementos, caminho, caminhos);
		}
	}

	private static float[] numeros(JsonArray a) {
		float[] n = new float[a.size()];
		for (int i = 0; i < n.length; i++) {
			n[i] = a.get(i).getAsFloat();
		}
		return n;
	}
}
