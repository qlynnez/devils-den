package com.devilsden.carros.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.devilsden.carros.Amassado;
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
 * O cubo girado (a chapa dobrada do amassado, ou um que o dono girar no Blockbench) vira uma sub-parte com o
 * pivô no "origin" dele, como o exportador do Blockbench faz (o osso "<cubo>_r1").
 * As partes que se mexem: as duas portas da frente (no ônibus, as folhas delas), o porta-malas, as rodas e os aros
 * (a roda sem o pneu); e as formas de cada zona ("<pai>__<zona>_<forma>"): uma aparece, as outras somem (amassar).
 * Os trens e as máquinas (M4A1b) têm mais, achadas pelo nome do grupo (null no tipo que não tem): os dois truques
 * ("truque_0", "truque_1"), o garfo da empilhadeira ("garfo_de_carga": o "garfo" é o da roda da frente da moto e da
 * bicicleta, que o Mecanismo não mexe), a lança do reach stacker ("lanca") e a garra dela ("spreader"); o CarroRenderer as
 * põe na pose do Mecanismo da ficha, a partir da pose do arquivo (resetPose).
 */
public final class ModeloDoCarro {
	public final ModelPart raiz;
	public final ModelPart portaEsquerda;
	public final ModelPart portaDireita;
	public final ModelPart portaMalas;
	public final ModelPart rodas;
	public final ModelPart aros;
	/**
	 * As folhas das portas dobráveis (o ônibus: TipoDeCarro.portasDobraveis): [a porta, 0 a do grupo porta_esquerda e
	 * 1 a da porta_direita][a folha, 0 a presa na frente do vão e 1 a de trás]; null nos outros tipos.
	 */
	public final ModelPart[][] folhas;
	/** Todas as partes pelo nome do grupo (para mostrar a versão amassada de uma zona, por exemplo). */
	public final Map<String, ModelPart> partes = new HashMap<>();
	public final ResourceLocation pintura;
	/** A pintura 2 (tingida com a cor 2: o teto do ônibus, o baú, a faixa da viatura), ou null se o tipo não tem. */
	public final ResourceLocation pintura2;
	/** Os acessórios (os grupos extra_*), na ordem do TipoDeCarro (o bit i do Carro.extras); null se o modelo não tem. */
	public final ModelPart[] extras;
	public final ResourceLocation[] detalhes = new ResourceLocation[3];
	/** Os truques dos trens ([0] o da frente, [1] o de trás; null o que o modelo não tem). */
	public final ModelPart[] truques = new ModelPart[2];
	/**
	 * O garfo da empilhadeira (o grupo "garfo_de_carga"), a lança do reach stacker e a garra dela; null nos tipos que não têm
	 * (⛑ 07/10/2026, a revisão do M4A1b: o grupo do garfo se chamava "garfo", como o garfo da roda da frente da moto e da
	 * bicicleta, e o CarroRenderer mexia nele também).
	 */
	public final ModelPart garfo;
	public final ModelPart lanca;
	public final ModelPart spreader;
	public final ResourceLocation[] ferrugem = new ResourceLocation[3];
	private static final Pattern VARIANTE = Pattern.compile("__(frente|traseira|teto|lado_e|lado_d)_(\\d)$");
	/** As partes de cada forma de cada zona: [zona][forma] (null: o modelo não tem). */
	@SuppressWarnings("unchecked")
	private final List<ModelPart>[][] variantes = new List[Amassado.Zona.values().length][8];

	private ModeloDoCarro(ModelPart raiz, TipoDeCarro tipo, List<List<String>> caminhos, boolean temPintura2, boolean detalheUnico) {
		this.raiz = raiz;
		for (List<String> caminho : caminhos) {
			ModelPart p = raiz;
			for (String nome : caminho) {
				p = p.getChild(nome);
			}
			String nome = caminho.get(caminho.size() - 1);
			this.partes.put(nome, p);
			Matcher x = VARIANTE.matcher(nome);
			if (x.find()) {
				int z = Amassado.Zona.valueOf(x.group(1).toUpperCase(Locale.ROOT)).ordinal();
				int f = Integer.parseInt(x.group(2));
				if (this.variantes[z][f] == null) {
					this.variantes[z][f] = new ArrayList<>();
				}
				this.variantes[z][f].add(p);
			}
		}
		ModelPart carro = raiz.getChild("carro");
		this.portaEsquerda = carro.getChild("porta_esquerda");
		this.portaDireita = carro.getChild("porta_direita");
		this.portaMalas = carro.getChild("porta_malas");
		this.rodas = carro.getChild("rodas");
		this.aros = carro.getChild("aros");
		this.folhas = tipo.portasDobraveis ? folhas(this.partes) : null;
		String n = tipo.nome();
		this.pintura = DevilsDenCarros.id("textures/carro/" + n + "_pintura.png");
		this.pintura2 = temPintura2 ? DevilsDenCarros.id("textures/carro/" + n + "_pintura2.png") : null;
		this.extras = new ModelPart[tipo.quantosExtras()];
		for (int i = 0; i < this.extras.length; i++) {
			this.extras[i] = this.partes.get("extra_" + tipo.extra(i));
		}
		String[] vidros = {"inteiro", "trincado", "sem"};
		for (int i = 0; i < 3; i++) {
			// o tipo sem vidro (os vagões, o contêiner, a empilhadeira: M4A1b) tem um PNG de detalhes só: os três apontam para
			// ele (uma textura na placa de vídeo em vez de três; lab/gera_carros.py, detalhe_unico)
			this.detalhes[i] = DevilsDenCarros.id("textures/carro/" + n + "_detalhes_" + vidros[detalheUnico ? 0 : i] + ".png");
			this.ferrugem[i] = DevilsDenCarros.id("textures/carro/" + n + "_ferrugem_" + (i + 1) + ".png");
		}
		this.truques[0] = this.partes.get("truque_0");
		this.truques[1] = this.partes.get("truque_1");
		this.garfo = this.partes.get("garfo_de_carga");
		this.lanca = this.partes.get("lanca");
		this.spreader = this.partes.get("spreader");
	}

	/** As quatro folhas das portas dobráveis ("porta_esquerda_f0"...), ou null se o modelo não tem alguma. */
	private static ModelPart[][] folhas(Map<String, ModelPart> partes) {
		ModelPart[][] f = new ModelPart[2][2];
		for (int porta = 0; porta < 2; porta++) {
			for (int folha = 0; folha < 2; folha++) {
				f[porta][folha] = partes.get((porta == 0 ? "porta_esquerda" : "porta_direita") + "_f" + folha);
				if (f[porta][folha] == null) {
					return null;
				}
			}
		}
		return f;
	}

	/** Mostra a forma de cada zona (a que o modelo não tiver vira a normal; a zona sem formas fica como está). */
	public void amassar(int amassado) {
		for (Amassado.Zona z : Amassado.Zona.values()) {
			List<ModelPart>[] formas = this.variantes[z.ordinal()];
			int f = Amassado.forma(amassado, z);
			if (formas[f] == null) {
				f = 0;
			}
			for (int i = 0; i < formas.length; i++) {
				if (formas[i] != null) {
					for (ModelPart p : formas[i]) {
						p.visible = i == f;
					}
				}
			}
		}
	}

	/**
	 * Lê o .bbmodel (já aberto em JSON). 'detalheUnico': o tipo só tem o PNG dos detalhes do vidro inteiro (os sem vidro).
	 * A altura da textura é a do arquivo (os trens: múltiplo de 16, não potência de 2).
	 */
	static ModeloDoCarro ler(JsonObject json, TipoDeCarro tipo, boolean temPintura2, boolean detalheUnico) {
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
		return new ModeloDoCarro(LayerDefinition.create(malha, largura, altura).bakeRoot(), tipo, caminhos, temPintura2, detalheUnico);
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
		List<JsonObject> girados = new ArrayList<>();
		for (JsonElement filho : g.getAsJsonArray("children")) {
			if (filho.isJsonPrimitive()) {
				JsonObject e = elementos.get(filho.getAsString());
				if (e == null) {
					continue;
				}
				if (girado(e)) {
					girados.add(e);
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
		for (JsonObject e : girados) {
			// a sub-parte do cubo girado: o pivô no "origin" do cubo; X e Y trocam de sinal, na posição e na rotação
			// (S·R·S), como no grupo
			float[] pv = numeros(e.getAsJsonArray("origin"));
			float[] rc = numeros(e.getAsJsonArray("rotation"));
			float[] de = numeros(e.getAsJsonArray("from"));
			float[] ate = numeros(e.getAsJsonArray("to"));
			float[] uv = numeros(e.getAsJsonArray("uv_offset"));
			parte.addOrReplaceChild(e.get("name").getAsString() + "_r",
					CubeListBuilder.create().texOffs((int) uv[0], (int) uv[1]).addBox(-(ate[0] - pv[0]), -(ate[1] - pv[1]), de[2] - pv[2], ate[0] - de[0],
							ate[1] - de[1], ate[2] - de[2]),
					PartPose.offsetAndRotation(-(pv[0] - o[0]), -(pv[1] - o[1]), pv[2] - o[2], (float) Math.toRadians(-rc[0]), (float) Math.toRadians(-rc[1]),
							(float) Math.toRadians(rc[2])));
		}
		for (JsonObject s : subgrupos) {
			grupo(parte, s, o, elementos, caminho, caminhos);
		}
	}

	/** O cubo tem rotação (alguma diferente de zero)? */
	private static boolean girado(JsonObject e) {
		if (!e.has("rotation")) {
			return false;
		}
		for (float v : numeros(e.getAsJsonArray("rotation"))) {
			if (Math.abs(v) > 1e-4) {
				return true;
			}
		}
		return false;
	}

	private static float[] numeros(JsonArray a) {
		float[] n = new float[a.size()];
		for (int i = 0; i < n.length; i++) {
			n[i] = a.get(i).getAsFloat();
		}
		return n;
	}
}
