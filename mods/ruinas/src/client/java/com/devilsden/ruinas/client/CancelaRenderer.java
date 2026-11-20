package com.devilsden.ruinas.client;

import com.devilsden.nucleo.client.Desenho;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Cancela;
import com.devilsden.ruinas.bloco.CancelaBlockEntity;
import com.devilsden.ruinas.bloco.CruzDaFerrovia;
import com.devilsden.ruinas.bloco.NoMastro;
import com.devilsden.ruinas.bloco.PecaDaCancela;
import com.devilsden.ruinas.bloco.SinalDaFerrovia;
import com.devilsden.ruinas.estrada.FichaDaCancela;
import com.devilsden.ruinas.estrada.PoseDaCancela;
import com.devilsden.ruinas.estrada.PoseDaCancela.Peca;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Desenha a cancela a partir do pé (o M4A1a; a decisão do dono de 07/10/2026, D5: a lança em qualquer ângulo): a
 * caixa do mecanismo, o contrapeso e a lança listrada no rumo e na altura da ficha, o pedaço que caiu e o mastro
 * deitado. As peças são modelos de bloco (peca_da_cancela, poste, sinal_da_ferrovia, cruz_da_ferrovia), desenhados
 * com o renderSingleBlock; os giros e a ordem saem da PoseDaCancela (a mesma conta que a sinalização da passagem e os
 * testes usam). As peças deitadas usam a luz do lugar delas.
 * É desenhado mesmo fora da tela do pé (a lança passa do bloco), uma vez por quadro e só no campo de visão
 * (GuardaDoQuadro), até 96 blocos.
 */
public class CancelaRenderer implements BlockEntityRenderer<CancelaBlockEntity> {
	private final BlockRenderDispatcher blocos;
	private final BlockState[] pecas = new BlockState[Peca.values().length];
	private final BlockState[] sinais = new BlockState[SinalDaFerrovia.Estado.values().length];
	private final BlockState[] cruzes = new BlockState[CruzDaFerrovia.Estado.values().length];

	public CancelaRenderer(BlockEntityRendererProvider.Context contexto) {
		this.blocos = contexto.getBlockRenderDispatcher();
		for (Peca p : Peca.values()) {
			if (p.daCancela()) {
				this.pecas[p.ordinal()] = BlocosRuinas.PECA_DA_CANCELA.defaultBlockState().setValue(PecaDaCancela.PARTE, PecaDaCancela.Parte.valueOf(p.name()));
			}
		}
		this.pecas[Peca.POSTE.ordinal()] = BlocosRuinas.POSTE.defaultBlockState();
		// o modelo cru (virado para o norte): ROTACAO 8 (PoseDaCancela.rotacao16 do rumo 180); o giro vem da pose
		for (SinalDaFerrovia.Estado e : SinalDaFerrovia.Estado.values()) {
			this.sinais[e.ordinal()] = BlocosRuinas.SINAL_DA_FERROVIA.defaultBlockState().setValue(NoMastro.ROTACAO, 8).setValue(SinalDaFerrovia.ESTADO, e);
		}
		for (CruzDaFerrovia.Estado e : CruzDaFerrovia.Estado.values()) {
			this.cruzes[e.ordinal()] = BlocosRuinas.CRUZ_DA_FERROVIA.defaultBlockState().setValue(NoMastro.ROTACAO, 8).setValue(CruzDaFerrovia.ESTADO, e);
		}
	}

	@Override
	public void render(CancelaBlockEntity be, float parcial, PoseStack pose, MultiBufferSource buffers, int luz, int overlay) {
		if (!GuardaDoQuadro.desenhar(be, be.caixaDeDesenho())) {
			return;
		}
		FichaDaCancela f = be.ficha();
		BlockState pe = be.getBlockState();
		boolean inteiro = pe.is(BlocosRuinas.CANCELA) && pe.getValue(Cancela.ESTADO) == Cancela.Estado.INTEIRA;
		Level level = be.getLevel();
		BlockPos origem = be.getBlockPos();
		CancelaRenderer desenhista = this;
		PoseDaCancela.desenhar(f, inteiro, new PoseDaCancela.Destino() {
			private int luzAgora = luz;

			@Override
			public void grupo(PoseDaCancela.Grupo grupo) {
				this.luzAgora = switch (grupo) {
					case PEDACO -> luzEm(level, origem, f.pedacoX(), f.pedacoY() + 0.5, f.pedacoZ(), luz);
					case MASTRO -> luzEm(level, origem, f.mastroX(), f.mastroY() + 0.5, f.mastroZ(), luz);
					default -> luz;
				};
			}

			@Override
			public void empilhar() {
				pose.pushPose();
			}

			@Override
			public void desempilhar() {
				pose.popPose();
			}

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

			@Override
			public void escalar(double x, double y, double z) {
				pose.scale((float) x, (float) y, (float) z);
			}

			@Override
			public void peca(Peca peca, int estado) {
				desenhista.blocos.renderSingleBlock(desenhista.estado(peca, estado), pose, buffers, this.luzAgora, overlay);
			}
		});
	}

	private BlockState estado(Peca peca, int estado) {
		return switch (peca) {
			case SINAL -> this.sinais[Math.max(0, Math.min(this.sinais.length - 1, estado))];
			case CRUZ -> this.cruzes[Math.max(0, Math.min(this.cruzes.length - 1, estado))];
			default -> this.pecas[peca.ordinal()];
		};
	}

	/** A luz no ponto (relativo ao canto do pé), ou a do pé, se o mundo não estiver à mão. */
	private static int luzEm(Level level, BlockPos origem, double x, double y, double z, int luzDoPe) {
		if (level == null) {
			return luzDoPe;
		}
		return LevelRenderer.getLightColor(level, BlockPos.containing(origem.getX() + x, origem.getY() + y, origem.getZ() + z));
	}

	@Override
	public boolean shouldRenderOffScreen(CancelaBlockEntity be) {
		return true;
	}

	/** Os 96 blocos de sempre vezes o fator da CANCELA no Desenho do núcleo (a R-A2 da Alpha, 19/11/2026; a G3 escreve; hoje 1,0). */
	@Override
	public int getViewDistance() {
		return Desenho.distancia(Desenho.Tipo.CANCELA, 96);
	}
}
