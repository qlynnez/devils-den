package com.devilsden.carros.client;

import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Desenha o veículo inteiro a partir do bloco do meio. Até quatro passadas, com a mesma geometria:
 * 1. a PINTURA, tingida com a cor do carro (a textura é cinza; transparente onde não é pintura);
 * 2. a PINTURA 2, tingida com a cor 2 (o teto do ônibus, o baú do caminhão, a faixa da viatura), se o tipo tem;
 * 3. os DETALHES do vidro do carro (inteiro, trincado ou sem): vidro, pneu, aro, farol, grade, interior e os
 *    decalques das viaturas;
 * 4. a FERRUGEM (se tiver), por cima da pintura.
 * Os acessórios (o giroflex, a escada, o baú da moto) aparecem pelo bit de cada um.
 * A pose (o rumo, a inclinação da rua, o assento e a rolagem: de rodas, na diagonal, de lado, capotado) é a
 * mesma conta da colisão (Postura); cada zona mostra a forma dela, a normal ou uma amassada (Amassado). A porta aberta gira na dobradiça (o porta-malas, o quanto o tipo pede:
 * TipoDeCarro.abertura) e a que falta some; deitado, a porta de baixo não abre e a de cima abre para o céu. A porta do
 * ônibus não gira: as duas folhas dela dobram para dentro (TipoDeCarro.portasDobraveis).
 * É desenhado mesmo fora da tela do bloco do meio (o veículo passa dos limites do bloco) e até 128 blocos.
 * Os trens e as máquinas (M4A1b): as peças do Mecanismo da ficha, sempre a partir da pose do arquivo (as partes são do
 * modelo, comuns a todos os veículos do tipo): os truques giram em volta do pivô e o que falta some (e os dois somem sem as
 * rodas); a porta que corre (TipoDeCarro.corre) anda para trás em vez de girar; o garfo sobe; a lança sobe e a garra gira o
 * contrário (fica de nível).
 */
public class CarroRenderer implements BlockEntityRenderer<CarroBlockEntity> {
	public CarroRenderer(BlockEntityRendererProvider.Context contexto) {
	}

	@Override
	public void render(CarroBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		ModeloDoCarro m = ModelosDosCarros.de(be.tipo());
		if (m == null) {
			return;
		}
		pose.pushPose();
		pose.translate(be.dx(), be.dy(), be.dz());
		Postura.aplicar(be.tipo(), be.rumo(), be.inclinacao(), be.rolagem(), be.rodas(), be.amassado(), be.extras(), new Postura.Destino() {
			@Override
			public void mover(double x, double y, double z) {
				pose.translate(x, y, z);
			}

			@Override
			public void girarX(double graus) {
				pose.mulPose(Axis.XP.rotationDegrees((float) graus));
			}

			@Override
			public void girarY(double graus) {
				pose.mulPose(Axis.YP.rotationDegrees((float) graus));
			}

			@Override
			public void girarZ(double graus) {
				pose.mulPose(Axis.ZP.rotationDegrees((float) graus));
			}
		});
		pose.scale(-1, -1, 1);
		// a forma de cada zona (a normal ou uma amassada): o modelo é um só, e cada carro mostra a dele
		m.amassar(be.amassado());
		for (int i = 0; i < m.extras.length; i++) {
			if (m.extras[i] != null) {
				m.extras[i].visible = (be.extras() >> i & 1) != 0;
			}
		}
		m.rodas.visible = be.rodas() == 0;
		m.aros.visible = be.rodas() == 1;
		m.portaEsquerda.visible = be.portaFaltando() != 0;
		m.portaDireita.visible = be.portaFaltando() != 1;
		// deitado (rolagem de 30 graus ou mais), a porta do lado de baixo não abre, e a de cima, de lado,
		// abre para o céu (passa da vertical); a rolagem positiva desce o lado direito
		float rol = be.rolagem();
		boolean direitaEmbaixo = rol >= 30 && rol < 150;
		boolean esquerdaEmbaixo = rol <= -30 && rol > -150;
		float abreDeLado = Math.abs(rol) >= 60 && Math.abs(rol) < 120 ? 1.9F : 1.1F;
		// ⛑ 06/10/2026 — com os sinais trocados, as portas abriam para dentro da cabine e sumiam: no modelo (X
		// invertido), a da esquerda abre girando para +Y, a da direita para -Y
		// o ônibus tem as duas portas do lado direito (a do grupo porta_esquerda é a do meio): as duas travam com a
		// direita embaixo
		boolean esquerdaTravada = be.tipo().portasADireita ? direitaEmbaixo : esquerdaEmbaixo;
		if (m.folhas != null) {
			// ⛑ 07/10/2026 — o dono: a porta do ônibus abria como a de um carro, "enquanto um ônibus normalmente abre para
			// dentro, em duas partes". A porta fica no vão e as duas folhas dobram para dentro (o sinal: TipoDeCarro.giroDaFolha)
			m.portaEsquerda.yRot = 0;
			m.portaDireita.yRot = 0;
			for (int porta = 0; porta < 2; porta++) {
				boolean abre = be.portaAberta() == porta && !(porta == 0 ? esquerdaTravada : direitaEmbaixo);
				for (int folha = 0; folha < 2; folha++) {
					m.folhas[porta][folha].yRot = abre ? TipoDeCarro.giroDaFolha(folha) : 0;
				}
			}
		} else {
			m.portaEsquerda.yRot = be.portaAberta() == 0 && !esquerdaTravada ? abreDeLado : 0;
			m.portaDireita.yRot = be.portaAberta() == 1 && !direitaEmbaixo ? -abreDeLado : 0;
		}
		// o porta-malas: sobe, levanta ou desce (em X); a porta de trás da ambulância e a do baú abrem de lado (em Y)
		float malas = be.portaAberta() == 2 && Math.abs(rol) < 30 ? be.tipo().abertura : 0;
		m.portaMalas.xRot = be.tipo().tampaDeLado ? 0 : malas;
		m.portaMalas.yRot = be.tipo().tampaDeLado ? malas : 0;
		mecanismo(m, be, esquerdaTravada, direitaEmbaixo);
		int cor = be.cor();
		float r = ((cor >> 16) & 255) / 255.0F;
		float g = ((cor >> 8) & 255) / 255.0F;
		float b = (cor & 255) / 255.0F;
		m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.pintura)), luz, overlay, r, g, b, 1);
		if (m.pintura2 != null) {
			// sem a cor 2 na ficha (a ficha antiga), um cinza claro: a face da pintura 2 nunca fica vazia
			int cor2 = be.cor2() >= 0 ? be.cor2() : 0xB0B2B0;
			m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.pintura2)), luz, overlay, ((cor2 >> 16) & 255) / 255.0F,
					((cor2 >> 8) & 255) / 255.0F, (cor2 & 255) / 255.0F, 1);
		}
		m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.detalhes[Math.max(0, Math.min(2, be.vidro()))])), luz, overlay, 1, 1,
				1, 1);
		if (be.ferrugem() > 0) {
			m.raiz.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(m.ferrugem[Math.min(3, be.ferrugem()) - 1])), luz, overlay, 1, 1,
					1, 1);
		}
		pose.popPose();
	}

	/**
	 * As peças que se mexem dos trens e das máquinas (M4A1b). No modelo, o X e o Y são trocados: subir o garfo é o y do
	 * modelo descer; a lança sobe com o xRot do modelo negativo (lição o-modelo-invertido-inverte-a-rotacao). Os sentidos de
	 * cada número estão no Mecanismo (o giro positivo do truque leva a ponta da frente dele para a direita do veículo); o
	 * TrensTest confere a conta.
	 */
	private static void mecanismo(ModeloDoCarro m, CarroBlockEntity be, boolean esquerdaTravada, boolean direitaEmbaixo) {
		Mecanismo mec = be.mecanismo();
		for (int k = 0; k < 2; k++) {
			ModelPart t = m.truques[k];
			if (t != null) {
				t.resetPose();
				t.visible = !mec.solto(k) && be.rodas() != 2;
				t.yRot = (float) Math.toRadians(mec.giro(k));
				// a inclinação positiva sobe a ponta da frente (-z) do truque: no modelo (X e Y trocados), xRot negativo
				t.xRot = (float) -Math.toRadians(mec.inclina(k));
			}
		}
		int corre = be.tipo().corre;
		if (corre > 0) {
			// a porta do vagão fechado não gira: corre para trás (+z, que o modelo não troca), o tanto da corrida
			m.portaEsquerda.resetPose();
			m.portaDireita.resetPose();
			if (be.portaAberta() == 0 && !esquerdaTravada) {
				m.portaEsquerda.z += corre * mec.corrida();
			}
			if (be.portaAberta() == 1 && !direitaEmbaixo) {
				m.portaDireita.z += corre * mec.corrida();
			}
		}
		if (m.garfo != null) {
			m.garfo.resetPose();
			m.garfo.y -= mec.garfo();
		}
		if (m.lanca != null) {
			float sobe = (float) Math.toRadians(mec.lanca());
			m.lanca.resetPose();
			m.lanca.xRot -= sobe;
			if (m.spreader != null) {
				m.spreader.resetPose();
				m.spreader.xRot += sobe;
			}
		}
	}

	@Override
	public boolean shouldRenderOffScreen(CarroBlockEntity be) {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 128;
	}
}
