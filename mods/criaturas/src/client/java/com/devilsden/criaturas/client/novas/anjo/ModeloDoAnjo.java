package com.devilsden.criaturas.client.novas.anjo;

import com.devilsden.criaturas.novas.anjo.AnjoAdormecido;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * O MODELO DO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seção 6.3; a frente {@code novo-anjo}): a malha da
 * {@link CamadaDoAnjo}, desenhada pelo {@code entityCutoutNoCull} (o plano de 1 face aparece dos 2 lados; o alfa recorta). O
 * {@link #setupAnim} não mexe em nada: a pose inteira (o sono, a noite, o passo preso, os braços, a fenda) é posta pelo
 * {@link RenderizadorDoAnjo} antes do desenho, porque ela depende do que o anjo guarda no cliente (a fase presa no congelado), não só do
 * tique.
 */
public class ModeloDoAnjo extends HierarchicalModel<AnjoAdormecido> {
	private final ModelPart raiz;

	public ModeloDoAnjo(ModelPart raiz) {
		this.raiz = raiz;
	}

	@Override
	public ModelPart root() {
		return this.raiz;
	}

	@Override
	public void setupAnim(AnjoAdormecido anjo, float limbSwing, float limbSwingAmount, float idade, float yaw, float pitch) {
		// a pose é do renderizador (o congelado prende a fase do passo no cliente)
	}
}
