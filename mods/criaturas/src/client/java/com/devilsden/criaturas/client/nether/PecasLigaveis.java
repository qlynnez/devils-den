package com.devilsden.criaturas.client.nether;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

/**
 * AS PARTES QUE LIGAM E DESLIGAM de um modelo NOSSO (a retexturização, 03/12/2026; a correção 5 dos críticos). O modelo é UM SÓ para todos os
 * indivíduos do tipo: por isso, a cada quadro e para cada indivíduo, o {@link #zerar()} volta TODAS as partes nossas ao padrão (o
 * {@code visible} ligado, a pose da {@code LayerDefinition}, a escala 1) e o renderizador então liga, desliga e mexe só o que este indivíduo
 * usa. Nada que um piglin deixou passa para o próximo. A parte desligada não custa nada: o {@code ModelPart.render} sai no
 * {@code if (this.visible)}.
 * <p>
 * Os vértices de cada parte são dados no registro (24 por cubo, 4 por plano de 1 face: a conta da {@code LayerDefinition}).
 */
public final class PecasLigaveis {
	private record Peca(ModelPart parte, PartPose padrao, int vertices, boolean opcional) {
	}

	private final Map<String, Peca> pecas = new LinkedHashMap<>();

	/** Uma parte nossa; {@code opcional} = começa desligada a cada quadro. */
	public ModelPart registrar(String nome, ModelPart parte, int vertices, boolean opcional) {
		this.pecas.put(nome, new Peca(parte, parte.storePose(), vertices, opcional));
		return parte;
	}

	/** Volta todas ao padrão: a pose guardada, a escala 1 e o visível (as opcionais desligadas). */
	public void zerar() {
		for (Peca p : this.pecas.values()) {
			p.parte.loadPose(p.padrao);
			p.parte.xScale = 1F;
			p.parte.yScale = 1F;
			p.parte.zScale = 1F;
			p.parte.visible = !p.opcional;
		}
	}

	public ModelPart parte(String nome) {
		return this.pecas.get(nome).parte;
	}

	public PartPose padrao(String nome) {
		return this.pecas.get(nome).padrao;
	}

	public void ligar(String nome, boolean ligada) {
		this.pecas.get(nome).parte.visible = ligada;
	}

	/** Os vértices das partes NOSSAS ligadas agora (as do jogo que o renderizador desenha somam à parte). */
	public int vertices() {
		int v = 0;
		for (Peca p : this.pecas.values()) {
			if (p.parte.visible) {
				v += p.vertices;
			}
		}
		return v;
	}

	/** As opcionais ligadas agora, pelo nome. */
	public List<String> ligadas() {
		List<String> l = new ArrayList<>();
		for (Map.Entry<String, Peca> e : this.pecas.entrySet()) {
			if (e.getValue().opcional && e.getValue().parte.visible) {
				l.add(e.getKey());
			}
		}
		return l;
	}
}
