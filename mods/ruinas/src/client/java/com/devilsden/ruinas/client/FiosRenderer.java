package com.devilsden.ruinas.client;

import org.joml.Matrix4f;

import com.devilsden.nucleo.client.Desenho;
import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.bloco.FiosBlockEntity;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Desenha os FIOS de um poste ou de uma torre (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 B): cada pedaço
 * da FichaDosFios é uma fita de 24 pedaços como a guia do jogo (MobRenderer.renderLeash do 1.20.1: o RenderType.leash, a cor por vértice e a
 * luz, sem textura; uma tira que vai e volta, as duas faces em X), cinza-escuro, a luz de cada ponta (LevelRenderer.getLightColor). A
 * ponta que faltou: o meio-vão cujo poste da outra ponta está num chunk carregado e não tem o bloco do alto da rede (a Estrada não o pôs)
 * vira o fio pendurado. Desenhado mesmo fora da tela do pé (o fio passa do bloco), uma vez por quadro e só no campo de visão
 * (GuardaDoQuadro): até 128 blocos nos postes e 256 nas torres.
 * <p>
 * A BASE 7 (a decoração parte 3, a frente 2B, 30/10/2026; proposta do agente): o MATERIAL de cada fio (o cabo de antes; o estai de aço claro;
 * a FITA ZEBRADA vermelha e branca ou amarela e preta, as listras de 2 px com a troca de cor seca, desbotada no rosa e na palha; a linha da
 * pipa), os ENFEITES no vão (a PIPA de papel com a rabiola, só a ARMAÇÃO das varetas, o par de TÊNIS pendurado pelos cadarços, a SACOLA
 * presa), as QUEDAS CURTAS (pedaços comuns, de pé) e as PONTAS FORA DOS POSTES (a ponta de lá conferida no bloco exato: sem o cone, o
 * cavalete, a âncora, a fita cai pendurada). Cada tira começa e acaba com o vértice repetido (os triângulos de emenda da tira somem).
 */
public class FiosRenderer implements BlockEntityRenderer<FiosBlockEntity> {
	private static final int PEDACOS = 24;
	/** As listras da fita: 2 px (o pedaço de 1/8 de bloco). */
	private static final double LISTRA = 2 / 16.0;
	/** A distância entre as farpas do arame farpado (a frente 3O): 2 px. */
	private static final double FARPA = 2 / 16.0;

	public FiosRenderer(BlockEntityRendererProvider.Context contexto) {
	}

	@Override
	public void render(FiosBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		if (be.fios().isEmpty() || !GuardaDoQuadro.desenhar(be, be.caixaDeDesenho())) {
			return;
		}
		Level level = be.getLevel();
		BlockPos origem = be.getBlockPos();
		boolean daTorre = be.getBlockState().is(BlocosDaEnergia.PONTA_DA_TORRE);
		VertexConsumer v = buffers.getBuffer(RenderType.leash());
		Matrix4f m = pose.last().pose();
		for (FichaDosFios.Fio f : be.fios()) {
			FichaDosFios.Fio fio = f.confere() && faltou(level, origem, f) ? pendurado(f) : f;
			desenhar(fio, v, m, level, origem, luz, daTorre);
			if (fio.enfeite() != FichaDosFios.Enfeite.NENHUM) {
				enfeite(fio, v, m, level, origem, luz);
			}
		}
	}

	/**
	 * A ponta de lá faltou? (o chunk dela carregado e nada que segure o fio no bloco: na rede, a um bloco para cima ou para baixo; nas pontas
	 * fora dos postes, o bloco exato)
	 */
	private static boolean faltou(Level level, BlockPos origem, FichaDosFios.Fio f) {
		if (level == null) {
			return false;
		}
		BlockPos alvo = origem.offset(f.cx(), f.cy(), f.cz());
		if (!level.hasChunkAt(alvo)) {
			return false;
		}
		int de = FichaDosFios.exato(f.estilo()) ? 0 : -1;
		for (int dy = de; dy <= -de; dy++) {
			BlockState s = level.getBlockState(alvo.offset(0, dy, 0));
			if (BlocosDaEnergia.seguraFio(s)) {
				return false;
			}
		}
		return true;
	}

	/** O pedaço que perdeu a outra ponta: o fio pendurado da ponta de cá (1 bloco para o lado do vão, 3 para baixo; a fita, 1,2). */
	private static FichaDosFios.Fio pendurado(FichaDosFios.Fio f) {
		double hx = f.bx() - f.ax();
		double hz = f.bz() - f.az();
		double hl = Math.max(1e-6, Math.hypot(hx, hz));
		double ay = f.ay() + f.dy();
		boolean fita = f.material() == FichaDosFios.Material.FITA_VERMELHA || f.material() == FichaDosFios.Material.FITA_AMARELA;
		int estilo = f.estilo() & 31;
		if (f.material() == FichaDosFios.Material.ESTAI) {
			// o estai que perdeu o mastro: deitado no chão, da âncora para o lado do mastro
			return new FichaDosFios.Fio(f.ax(), ay, f.az(), f.ax() + hx / hl * 2.5, ay - 0.55, f.az() + hz / hl * 2.5, 0, 0, 1, 0, f.grossura(), false, 0, 0, 0,
					estilo);
		}
		double desce = fita ? 0.6 : 3;
		return new FichaDosFios.Fio(f.ax(), ay, f.az(), f.ax() + hx / hl * (fita ? 0.3 : 1), ay - desce, f.az() + hz / hl * (fita ? 0.3 : 1), 0.12, 0, 1, 0,
				f.grossura(), false, 0, 0, 0, estilo);
	}

	/** A cor do fio em cada listra (r, g, b), pelo material, o desbotado e o lugar da listra; o cabo pelo cinza de antes. */
	private static float[] cor(FichaDosFios.Fio f, int listra, boolean daTorre) {
		boolean d = FichaDosFios.desbotado(f.estilo());
		return switch (f.material()) {
			case CABO -> {
				float c = daTorre ? 0.34F : 0.22F;
				yield new float[] {c, c, c};
			}
			case ESTAI -> new float[] {0.46F, 0.47F, 0.46F};
			case LINHA -> new float[] {0.80F, 0.78F, 0.70F};
			// o arame farpado da cerca (a frente 3O): o aço enferrujado, mais claro desbotado
			case ARAME -> d ? new float[] {0.50F, 0.46F, 0.42F} : new float[] {0.40F, 0.33F, 0.28F};
			case FITA_VERMELHA -> listra % 2 == 0 ? (d ? new float[] {0.86F, 0.58F, 0.58F} : new float[] {0.78F, 0.13F, 0.11F})
					: (d ? new float[] {0.88F, 0.86F, 0.80F} : new float[] {0.93F, 0.92F, 0.88F});
			case FITA_AMARELA -> listra % 2 == 0 ? (d ? new float[] {0.84F, 0.79F, 0.56F} : new float[] {0.92F, 0.76F, 0.10F})
					: (d ? new float[] {0.30F, 0.29F, 0.27F} : new float[] {0.09F, 0.09F, 0.09F});
		};
	}

	/**
	 * Uma tira de ta a tb (a que vai e a que volta, como a guia: as duas faces em X). O cabo e o estai, PEDACOS pedaços com o tom alternado
	 * da guia; a fita, um pedaço por listra (2 px), o vértice repetido na troca de cor (a listra seca).
	 */
	private static void desenhar(FichaDosFios.Fio f, VertexConsumer v, Matrix4f m, Level level, BlockPos origem, int luz, boolean daTorre) {
		double[] a = f.em(f.ta());
		double[] b = f.em(f.tb());
		int luzA = luzEm(level, origem, a, luz);
		int luzB = luzEm(level, origem, b, luz);
		double hx = b[0] - a[0];
		double hz = b[2] - a[2];
		double hl = Math.hypot(hx, hz);
		// a largura da fita, de través do fio no plano (o fio de pé, sem direção no chão, usa o x)
		float g = f.grossura() / 2;
		float ox = hl < 1e-6 ? g : (float) (hz / hl) * g;
		float oz = hl < 1e-6 ? 0 : (float) (-hx / hl) * g;
		boolean fita = f.material() == FichaDosFios.Material.FITA_VERMELHA || f.material() == FichaDosFios.Material.FITA_AMARELA;
		// o arame farpado (a frente 3O): um pedaço a cada 2/3 de farpa, e o vértice de cada farpa com o triplo da grossura (o losango)
		boolean arame = f.material() == FichaDosFios.Material.ARAME;
		double comprimento = Math.hypot(hl, b[1] - a[1]);
		int n = fita ? Math.max(2, Math.min(400, (int) Math.round(comprimento / LISTRA))) : arame ? Math.max(3, Math.min(240,
				(int) Math.round(comprimento * 3 / FARPA))) : PEDACOS;
		for (boolean volta : new boolean[] {false, true}) {
			int ultima = -1;
			for (int k = 0; k <= n; k++) {
				int i = volta ? n - k : k;
				// a listra do pedaço que começa (ou acaba) neste vértice
				int listra = volta ? Math.max(0, i - 1) : Math.min(n - 1, i);
				float[] c = cor(f, listra, daTorre);
				if (fita && ultima >= 0 && listra != ultima) {
					// a troca de cor: o vértice repetido com a cor da listra de antes, depois o da nova
					par(v, m, f, i, n, volta, luzA, luzB, ox, oz, g, cor(f, ultima, daTorre), 1.0F, k == 0, false);
				}
				float tom = fita ? 1.0F : i % 2 == (volta ? 1 : 0) ? 0.8F : 1.0F;
				float farpa = arame && i % 3 == 1 ? 3.0F : 1.0F;
				par(v, m, f, i, n, volta, luzA, luzB, ox * farpa, oz * farpa, g * farpa, c, tom, k == 0, k == n);
				ultima = listra;
			}
		}
	}

	/** O par de vértices do ponto i de n (com o vértice repetido no começo e no fim da tira: a emenda com a tira de antes some). */
	private static void par(VertexConsumer v, Matrix4f m, FichaDosFios.Fio f, int i, int n, boolean volta, int luzA, int luzB, float ox, float oz, float g,
			float[] c, float tom, boolean primeiro, boolean ultimo) {
		float r = i / (float) n;
		double t = f.ta() + (f.tb() - f.ta()) * r;
		double[] p = f.em(t);
		int luz = misturar(luzA, luzB, r);
		float x = (float) p[0];
		float y = (float) p[1];
		float z = (float) p[2];
		float sy = volta ? -g : g;
		if (primeiro) {
			vertice(v, m, x - ox, y + sy, z - oz, c, tom, luz);
		}
		vertice(v, m, x - ox, y + sy, z - oz, c, tom, luz);
		vertice(v, m, x + ox, y - sy, z + oz, c, tom, luz);
		if (ultimo) {
			vertice(v, m, x + ox, y - sy, z + oz, c, tom, luz);
		}
	}

	private static void vertice(VertexConsumer v, Matrix4f m, float x, float y, float z, float[] c, float tom, int luz) {
		v.vertex(m, x, y, z).color(c[0] * tom, c[1] * tom, c[2] * tom, 1.0F).uv2(luz).endVertex();
	}

	private static int misturar(int luzA, int luzB, float r) {
		int bloco = (int) (LightTexture.block(luzA) + (LightTexture.block(luzB) - LightTexture.block(luzA)) * r);
		int ceu = (int) (LightTexture.sky(luzA) + (LightTexture.sky(luzB) - LightTexture.sky(luzA)) * r);
		return LightTexture.pack(bloco, ceu);
	}

	// ============================================================================================ os enfeites no vão (a base 7)
	/**
	 * O ENFEITE no ponto t do fio, no plano de pé que contém o fio (visto do lado da estrada): cada peça é um quadrilátero colorido (a tira de
	 * 4 vértices, com os repetidos nas pontas). A PIPA: o losango de papel de 8 × 10 px desbotado (a cor pela variante), as varetas em cruz e a
	 * rabiola de 10 px; a ARMAÇÃO: só as varetas, uma ponta de papel; o TÊNIS: o par pelos cadarços (de 1 px, a grossura do cabo), cada pé uma
	 * caixinha de 4,5 × 2 × 2 px de bico para baixo, a lona e a sola escura do lado de fora, um de cada lado do ponto, ao longo do fio (desde a
	 * F1 da rota nova, 27/11/2026, pela coerência com o tênis do poste da vila; antes, um quadro chapado de 4 × 4 px, 3 de lona e 1 de sola, que
	 * de lado sumia); a SACOLA: o plástico branco sujo de 6 × 8 px, enroscado.
	 */
	private static void enfeite(FichaDosFios.Fio f, VertexConsumer v, Matrix4f m, Level level, BlockPos origem, int luzDoBloco) {
		double t = f.ta() + (f.tb() - f.ta()) * FichaDosFios.pontoDoEnfeite(f.estilo());
		double[] p = f.em(t);
		int luz = luzEm(level, origem, p, luzDoBloco);
		double hx = f.bx() - f.ax();
		double hz = f.bz() - f.az();
		double hl = Math.max(1e-6, Math.hypot(hx, hz));
		// o eixo ao longo do fio (no chão) e o de pé
		float ux = (float) (hx / hl);
		float uz = (float) (hz / hl);
		float px = (float) p[0];
		float py = (float) p[1];
		float pz = (float) p[2];
		float s = 1 / 16F;
		int variante = FichaDosFios.variante(f.estilo());
		float[][] cores = {{0.72F, 0.24F, 0.22F}, {0.25F, 0.38F, 0.62F}, {0.82F, 0.70F, 0.24F}, {0.30F, 0.55F, 0.30F}};
		float[] papel = cores[variante & 3];
		float[] vareta = {0.42F, 0.34F, 0.24F};
		switch (f.enfeite()) {
			case PIPA -> {
				// o losango: o alto a 1 px acima do fio, a ponta de baixo a 10 px abaixo; a largura de 8 px ao longo do fio
				quad(v, m, px, py + s, pz, px + ux * 4 * s, py - 4 * s, pz + uz * 4 * s, px - ux * 4 * s, py - 4 * s, pz - uz * 4 * s, px, py - 9 * s, pz, papel, luz);
				vareta(v, m, px, py + s, pz, px, py - 9 * s, pz, ux, uz, vareta, luz);
				vareta(v, m, px - ux * 4 * s, py - 4 * s, pz - uz * 4 * s, px + ux * 4 * s, py - 4 * s, pz + uz * 4 * s, 0, 0, vareta, luz);
				// a rabiola: os laços alternados descendo
				for (int k = 0; k < 4; k++) {
					float y0 = py - (9 + 2.5F * k) * s;
					float dx = (k % 2 == 0 ? 1 : -1) * 0.8F * s;
					quad(v, m, px + ux * dx, y0, pz + uz * dx, px + ux * (dx + 1.2F * s), y0 - 1.2F * s, pz + uz * (dx + 1.2F * s), px + ux * (dx - 1.2F * s),
							y0 - 1.2F * s, pz + uz * (dx - 1.2F * s), px + ux * dx, y0 - 2.4F * s, pz + uz * dx, cores[(variante + 1 + k) & 3], luz);
				}
			}
			case ARMACAO -> {
				vareta(v, m, px, py + s, pz, px, py - 9 * s, pz, ux, uz, vareta, luz);
				vareta(v, m, px - ux * 4 * s, py - 4 * s, pz - uz * 4 * s, px + ux * 4 * s, py - 4 * s, pz + uz * 4 * s, 0, 0, vareta, luz);
				// o resto do papel rasgado numa ponta
				quad(v, m, px + ux * 4 * s, py - 4 * s, pz + uz * 4 * s, px + ux * 2 * s, py - 2 * s, pz + uz * 2 * s, px + ux * 2.5F * s, py - 5 * s,
						pz + uz * 2.5F * s, px + ux * 1.5F * s, py - 3.5F * s, pz + uz * 1.5F * s, papel, luz);
			}
			case TENIS -> {
				// os cadarços (de 1 px, do ponto do fio até a boca de cada pé) e os dois pés, cada um uma caixinha de 4,5 × 2 × 2 px de bico para
				// baixo, um de cada lado do ponto, ao longo do fio (a F1 da rota nova): o cabedal (1,5 px) e a sola (0,5 px) do lado de fora, nas
				// cores do tênis do poste (a revisão da F1: o cabedal azul desbotado, a sola clara amarelada, o cadarço no cinza do cabo)
				float[] lona = {0.24F, 0.31F, 0.46F};
				float[] sola = {0.74F, 0.71F, 0.64F};
				for (int lado : new int[] {-1, 1}) {
					float cx = px + ux * lado * 1.6F * s;
					float cz = pz + uz * lado * 1.6F * s;
					float boca = py - (lado < 0 ? 3 : 3.8F) * s;
					grossa(v, m, px, py, pz, cx, boca, cz, new float[] {0.22F, 0.22F, 0.22F}, luz);
					// a1 ao longo do fio (o lado de fora é o da sola), a2 de través dele
					caixa(v, m, cx, cz, boca - 4.5F * s, boca, ux * lado, uz * lado, -s, 0.5F * s, -uz, ux, -s, s, lona, luz);
					caixa(v, m, cx, cz, boca - 4.5F * s, boca, ux * lado, uz * lado, 0.5F * s, s, -uz, ux, -s, s, sola, luz);
				}
			}
			case SACOLA -> {
				float[] plastico = {0.86F, 0.85F, 0.80F};
				quad(v, m, px - ux * 2 * s, py, pz - uz * 2 * s, px + ux * 3 * s, py + s, pz + uz * 3 * s, px - ux * 3 * s, py - 7 * s, pz - uz * 3 * s,
						px + ux * 2 * s, py - 8 * s, pz + uz * 2 * s, plastico, luz);
				float wx = -uz * 2 * s;
				float wz = ux * 2 * s;
				quad(v, m, px - wx, py, pz - wz, px + wx, py, pz + wz, px - wx, py - 6 * s, pz - wz, px + wx, py - 7 * s, pz + wz,
						new float[] {0.78F, 0.77F, 0.72F}, luz);
			}
			default -> {
			}
		}
	}

	/** Um quadrilátero (a, b em cima; c, d embaixo) como uma tira de 4 vértices, com os repetidos nas pontas. */
	private static void quad(VertexConsumer v, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx,
			float dy, float dz, float[] c, int luz) {
		vertice(v, m, ax, ay, az, c, 1, luz);
		vertice(v, m, ax, ay, az, c, 1, luz);
		vertice(v, m, bx, by, bz, c, 1, luz);
		vertice(v, m, cx, cy, cz, c, 1, luz);
		vertice(v, m, dx, dy, dz, c, 1, luz);
		vertice(v, m, dx, dy, dz, c, 1, luz);
	}

	/**
	 * Uma CAIXINHA (o pé do tênis do vão, a F1 da rota nova): o centro (cx, cz), de y0 (embaixo) a y1 (em cima), de a0 a a1 no eixo (e1x, e1z)
	 * e de b0 a b1 no eixo (e2x, e2z); os 6 lados, cada um com o seu tom (o de cima mais claro, o de baixo mais escuro), para a forma se ler sem
	 * textura (a guia não tem a luz da face). Sem a face escondida: o leash não corta o verso.
	 */
	private static void caixa(VertexConsumer v, Matrix4f m, float cx, float cz, float y0, float y1, float e1x, float e1z, float a0, float a1, float e2x,
			float e2z, float b0, float b1, float[] c, int luz) {
		float[][] p = new float[8][];
		for (int q = 0; q < 8; q++) {
			float a = (q & 1) == 0 ? a0 : a1;
			float b = (q & 2) == 0 ? b0 : b1;
			p[q] = new float[] {cx + e1x * a + e2x * b, (q & 4) == 0 ? y0 : y1, cz + e1z * a + e2z * b};
		}
		// cada lado: os 4 cantos na ordem da tira (a e b numa aresta, c e d na outra) e o tom
		int[][] lados = {{4, 5, 0, 1}, {6, 7, 2, 3}, {4, 6, 0, 2}, {5, 7, 1, 3}, {4, 5, 6, 7}, {0, 1, 2, 3}};
		float[] tons = {0.82F, 0.82F, 0.7F, 0.7F, 1.0F, 0.55F};
		for (int k = 0; k < lados.length; k++) {
			int[] q = lados[k];
			vertice(v, m, p[q[0]][0], p[q[0]][1], p[q[0]][2], c, tons[k], luz);
			vertice(v, m, p[q[0]][0], p[q[0]][1], p[q[0]][2], c, tons[k], luz);
			vertice(v, m, p[q[1]][0], p[q[1]][1], p[q[1]][2], c, tons[k], luz);
			vertice(v, m, p[q[2]][0], p[q[2]][1], p[q[2]][2], c, tons[k], luz);
			vertice(v, m, p[q[3]][0], p[q[3]][1], p[q[3]][2], c, tons[k], luz);
			vertice(v, m, p[q[3]][0], p[q[3]][1], p[q[3]][2], c, tons[k], luz);
		}
	}

	/** O cadarço de 1 px de a a b (a F1 da rota nova: a grossura do cabo): a fita em X, as duas faces de 1 px de largura cruzadas. */
	private static void grossa(VertexConsumer v, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz, float[] c, int luz) {
		float w = 0.5F / 16;
		quad(v, m, ax - w, ay, az, ax + w, ay, az, bx - w, by, bz, bx + w, by, bz, c, luz);
		quad(v, m, ax, ay, az - w, ax, ay, az + w, bx, by, bz - w, bx, by, bz + w, c, luz);
	}

	/** Uma vareta de 0,6 px de a a b (o quadrilátero fino de través dela, no plano de pé que contém o fio). */
	private static void vareta(VertexConsumer v, Matrix4f m, float ax, float ay, float az, float bx, float by, float bz, float ux, float uz, float[] c, int luz) {
		float dx = bx - ax;
		float dy = by - ay;
		float dz = bz - az;
		float h = (float) Math.sqrt(dx * dx + dz * dz);
		float w = 0.3F / 16;
		// de través: a vareta de pé leva a largura ao longo do fio; a deitada, de pé
		float wx = h < 1e-4 ? ux * w : 0;
		float wy = h < 1e-4 ? 0 : w;
		float wz = h < 1e-4 ? uz * w : 0;
		quad(v, m, ax - wx, ay + wy, az - wz, ax + wx, ay - wy, az + wz, bx - wx, by + wy, bz - wz, bx + wx, by - wy, bz + wz, c, luz);
	}

	/** A luz no ponto (relativo ao canto do bloco), ou a do bloco, se o mundo não estiver à mão. */
	private static int luzEm(Level level, BlockPos origem, double[] p, int luzDoBloco) {
		if (level == null) {
			return luzDoBloco;
		}
		return LevelRenderer.getLightColor(level, BlockPos.containing(origem.getX() + p[0], origem.getY() + p[1] + 0.2, origem.getZ() + p[2]));
	}

	@Override
	public boolean shouldRenderOffScreen(FiosBlockEntity be) {
		return true;
	}

	/** A maior (a das torres) vezes o fator dos FIOS no Desenho do núcleo (a R-A2 da Alpha, 19/11/2026; a G3 escreve; hoje 1,0: os 256). */
	@Override
	public int getViewDistance() {
		return Desenho.distancia(Desenho.Tipo.FIOS, 256);
	}

	/** Os 256 blocos nas torres e os 128 nos postes, vezes o fator dos FIOS no Desenho do núcleo (hoje 1,0: as de sempre). */
	@Override
	public boolean shouldRender(FiosBlockEntity be, net.minecraft.world.phys.Vec3 camera) {
		double limite = Desenho.distancia(Desenho.Tipo.FIOS, be.getBlockState().is(BlocosDaEnergia.PONTA_DA_TORRE) ? 256.0 : 128.0);
		return net.minecraft.world.phys.Vec3.atCenterOf(be.getBlockPos()).closerThan(camera, limite);
	}
}
