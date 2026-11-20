package com.devilsden.criaturas.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.corpo.MontagemDoFenotipo;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelPart;

/**
 * A CHAMADA DO FENÓTIPO no desenho (a V2, pacote 2, 20/11/2026; a família V-c, o arquivo da V2). O fenótipo inteiro (as partes das famílias,
 * os braços novos, as escalas, as marcas da volta: o toco, o broto, a crosta) já está na ÁRVORE do indivíduo, montada uma vez pela
 * {@code MontagemDoFenotipo} e guardada pela semente e pela volta; o que muda a cada quadro é a POSE DE PARTIDA.
 * <p>
 * <b>A pose de partida do fenótipo</b> (PROPOSTA da V2, até a V3 posar; o doc 21, seção 3): o {@code ModeloDaCriatura.setupAnim} chama esta
 * classe DEPOIS do reinício e ANTES do {@link AnimadorDaCriatura}, com a pose de partida do quadro escolhida (a {@code pose_rastejar}, ou a
 * {@code pose_de_pe} com a marca {@code DE_PE}). Aqui ela:
 * <ol>
 * <li>aplica a pose da biblioteca agora ({@code aplicarEstado}) e a tira do passo 4 ({@code pose(null)}): o resultado no corpo do trailer é o
 * mesmo (tudo soma);</li>
 * <li>DESCONTA a quebra do tronco e o giro da cabeça do trailer (o {@code MontagemDoFenotipo.desconto}), que se somariam aos do genoma (o
 * fenótipo já os pôs no PartPose);</li>
 * <li>põe os BRAÇOS do fenótipo no jeito de cada um (a perna que alcança o chão, o erguido, o para a frente, o caído, o encolhido) e assenta o
 * corpo no chão ({@code MontagemDoFenotipo.postura}, a conta pura que o teste confere).</li>
 * </ol>
 * A conta roda UMA vez por árvore e por pose (a primeira vez que ela aparece) e fica guardada com a árvore (o mapa fraco: a árvore que sai do
 * {@code CacheDeArvores} leva a dela); o quadro só soma os números guardados. <b>A V3</b>, quando o animador posar a criatura inteira,
 * desliga isto com {@link #posaAPartida(boolean) posaAPartida(false)} (uma linha); sem ela, a pose da biblioteca segue sozinha no passo 4.
 */
public final class AplicaFenotipo {
	private static volatile boolean posaAPartida = true;
	private static final Map<ArvoreDaCriatura, Map<String, Postura>> GUARDADAS = new WeakHashMap<>();
	private static int contadas;

	/** Os deltas resolvidos de uma árvore numa pose: as partes e o que somar (x, y, z em px; xRot, yRot, zRot em radianos). */
	private record Postura(ModelPart[] partes, float[][] deltas) {
		void aplicar() {
			for (int i = 0; i < this.partes.length; i++) {
				ModelPart p = this.partes[i];
				float[] d = this.deltas[i];
				p.x += d[0];
				p.y += d[1];
				p.z += d[2];
				p.xRot += d[3];
				p.yRot += d[4];
				p.zRot += d[5];
			}
		}
	}

	private AplicaFenotipo() {
	}

	/** Liga ou desliga a pose de partida do fenótipo (a V3 a desliga quando o animador posa a criatura inteira). */
	public static void posaAPartida(boolean liga) {
		posaAPartida = liga;
	}

	public static boolean posaAPartida() {
		return posaAPartida;
	}

	public static void aplicar(ModeloDaCriatura modelo, CriaturaDoVirus criatura) {
		String pose = modelo.pose();
		if (!posaAPartida || pose == null || modelo.parte(Ossos.TRONCO_B).isEmpty()) {
			return; // a caixa de reserva, ou a V3 posando
		}
		ArvoreDaCriatura arvore = CacheDeArvores.de(criatura);
		Map<String, Postura> porPose = GUARDADAS.computeIfAbsent(arvore, k -> new HashMap<>());
		Postura p = porPose.get(pose);
		modelo.pose(null);
		if (p == null) {
			p = calcular(modelo, criatura, arvore, pose);
			porPose.put(pose, p);
		} else {
			modelo.aplicarEstado(pose);
		}
		p.aplicar();
	}

	/** A primeira vez da árvore nesta pose: lê o corpo posto do ModelPart, desconta, calcula a postura e resolve as partes. */
	private static Postura calcular(ModeloDaCriatura modelo, CriaturaDoVirus criatura, ArvoreDaCriatura arvore, String pose) {
		float[][] antes = {rotacao(modelo, Ossos.TRONCO_B), rotacao(modelo, Ossos.CABECA)};
		modelo.aplicarEstado(pose);
		Map<String, float[]> descontos = new HashMap<>();
		String[] nomes = {Ossos.TRONCO_B, Ossos.CABECA};
		for (int i = 0; i < 2; i++) {
			float[] depois = rotacao(modelo, nomes[i]);
			if (antes[i] != null && depois != null) {
				float[] d = MontagemDoFenotipo.desconto(nomes[i], new float[] {depois[0] - antes[i][0], depois[1] - antes[i][1], depois[2] - antes[i][2]});
				if (d != null) {
					descontos.put(nomes[i], d);
				}
			}
		}
		Map<String, float[]> deltas = new HashMap<>();
		try {
			Map<String, MontagemDoFenotipo.No> corpo = corpo(modelo, arvore, descontos);
			Fenotipo f = Fenotipo.de(criatura.genoma(), criatura.volta());
			deltas.putAll(MontagemDoFenotipo.postura(corpo, criatura.genoma(), f, ModeloDaCriatura.POSE_DE_PE.equals(pose)));
		} catch (RuntimeException e) {
			DevilsDenCriaturas.LOGGER.error("[{}] a pose de partida da semente {} não saiu ({}): fica a pose da biblioteca com o desconto",
					DevilsDenCriaturas.MOD_ID, criatura.getSemente(), e.toString());
		}
		for (Map.Entry<String, float[]> e : descontos.entrySet()) {
			float[] d = deltas.computeIfAbsent(e.getKey(), k -> new float[6]);
			d[3] -= e.getValue()[0];
			d[4] -= e.getValue()[1];
			d[5] -= e.getValue()[2];
		}
		List<ModelPart> partes = new ArrayList<>();
		List<float[]> numeros = new ArrayList<>();
		for (Map.Entry<String, float[]> e : deltas.entrySet()) {
			modelo.parte(e.getKey()).ifPresent(parte -> {
				partes.add(parte);
				numeros.add(e.getValue());
			});
		}
		if (++contadas <= 12) {
			DevilsDenCriaturas.LOGGER.info("[{}] a pose de partida da semente {} ({}): {} partes mexidas", DevilsDenCriaturas.MOD_ID,
					criatura.getSemente(), pose, partes.size());
		}
		return new Postura(partes.toArray(ModelPart[]::new), numeros.toArray(float[][]::new));
	}

	private static float[] rotacao(ModeloDaCriatura modelo, String nome) {
		return modelo.parte(nome).map(p -> new float[] {p.xRot, p.yRot, p.zRot}).orElse(null);
	}

	/**
	 * O corpo POSTO como a conta pura o lê: os pais pelos caminhos do {@code ModelPart.visit} (o caminho de cada cubo é a cadeia dos nomes), os
	 * números do quadro de cada parte (com o desconto) e as caixas dos cubos (px, no espaço da parte).
	 */
	private static Map<String, MontagemDoFenotipo.No> corpo(ModeloDaCriatura modelo, ArvoreDaCriatura arvore, Map<String, float[]> descontos) {
		Map<String, String> pais = new HashMap<>();
		Map<String, List<float[]>> caixas = new HashMap<>();
		arvore.topo.visit(new PoseStack(), (pose, caminho, indice, cubo) -> {
			String[] nomes = caminho.split("/");
			String pai = null;
			for (String n : nomes) {
				if (n.isEmpty()) {
					continue;
				}
				pais.putIfAbsent(n, pai);
				pai = n;
			}
			if (pai != null) {
				caixas.computeIfAbsent(pai, k -> new ArrayList<>())
						.add(new float[] {cubo.minX, cubo.minY, cubo.minZ, cubo.maxX, cubo.maxY, cubo.maxZ});
			}
		});
		Map<String, MontagemDoFenotipo.No> corpo = new HashMap<>();
		for (Map.Entry<String, String> e : pais.entrySet()) {
			ModelPart p = modelo.parte(e.getKey()).orElse(null);
			if (p == null) {
				continue;
			}
			float[] d = descontos.getOrDefault(e.getKey(), new float[3]);
			corpo.put(e.getKey(), new MontagemDoFenotipo.No(e.getValue(), p.x, p.y, p.z, p.xRot - d[0], p.yRot - d[1], p.zRot - d[2], p.xScale, p.yScale,
					p.zScale, p.visible, p.skipDraw, caixas.getOrDefault(e.getKey(), List.of())));
		}
		return corpo;
	}
}
