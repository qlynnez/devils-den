package com.devilsden.criaturas.client.novas.dragao;

import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.client.MedidorDoDesenho;
import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.devilsden.criaturas.client.nether.TexturasDoNether;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;
import com.devilsden.criaturas.novas.dragao.DragaoDeformado;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO DO DRAGÃO DEFORMADO (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seção 6.1). O molde é o do ghast
 * ({@code RenderizadorDoGhast}): a aparência pelo UUID guardada por entidade, as partes zeradas e ligadas a cada quadro, o estado do último
 * desenho para o {@code /ddc tex estado} e a medida do {@code MedidorDoDesenho}.
 * <p>
 * O que é só dele: o corpo INCLINA com o voo (o {@code xRot} da entidade, que o {@code VooDoDragao} põe: o nariz para baixo no mergulho,
 * para cima na subida), girando em volta do meio do corpo; e as expressões forçadas das fotos ({@code /ddc tex expressao dragao_deformado X}):
 * {@code mordida} e {@code arranhao} (o mergulho, com o golpe), {@code batendo} (a subida, as batidas sem parar) e {@code planar} (as asas
 * paradas).
 */
public class RenderizadorDoDragao extends MobRenderer<DragaoDeformado, ModeloDoDragao> implements EstadoDoDesenho {
	/** A altura do meio do corpo, em blocos, no tamanho 1 (o corpo a 6 px do chão do modelo, vezes a escala 2 do desenho). */
	static final float MEIO_DO_CORPO = 6F / 16F;
	/** A inclinação das fotos do mergulho, em graus (o nariz para baixo): a mordida desce de cabeça; o arranhão vem mais deitado, as garras
	 * à frente (a revisão de 04/12/2026, a crítica 5). */
	static final float INCLINACAO_DA_FOTO = 35F;
	static final float INCLINACAO_DO_ARRANHAO = 15F;

	private static final class Info {
		AparenciaDoDragao aparencia;
		Ultimo ultimo;
	}

	private final Map<Entity, Info> infos = new WeakHashMap<>();

	public RenderizadorDoDragao(EntityRendererProvider.Context ctx) {
		super(ctx, new ModeloDoDragao(ctx.bakeLayer(CamadaDoDragao.LOCAL)), 0.9F);
	}

	private Info info(DragaoDeformado d) {
		Info i = this.infos.get(d);
		if (i == null || i.aparencia == null) {
			i = new Info();
			i.aparencia = AparenciaDoDragao.de(d.getUUID());
			this.infos.put(d, i);
		}
		return i;
	}

	private static int variante(DragaoDeformado d, AparenciaDoDragao a) {
		Integer v = AparenciaForcada.variante(d.getType());
		return v != null ? Math.floorMod(v, AparenciaDoDragao.TEXTURAS) : a.textura();
	}

	@Nullable
	private static String forcada(DragaoDeformado d) {
		return AparenciaForcada.expressao(d.getType());
	}

	private static DragaoDeformado.Fase fase(DragaoDeformado d) {
		String f = forcada(d);
		if (f == null) {
			return d.fase();
		}
		return switch (f.toLowerCase()) {
			case "mordida", "arranhao" -> DragaoDeformado.Fase.MERGULHO;
			case "batendo" -> DragaoDeformado.Fase.SUBIDA;
			default -> DragaoDeformado.Fase.CIRCULO;
		};
	}

	private static DragaoDeformado.Golpe golpe(DragaoDeformado d) {
		String f = forcada(d);
		if (f == null) {
			return d.golpe();
		}
		return f.equalsIgnoreCase("arranhao") ? DragaoDeformado.Golpe.ARRANHAO : DragaoDeformado.Golpe.MORDIDA;
	}

	@Override
	public ResourceLocation getTextureLocation(DragaoDeformado d) {
		ResourceLocation forcada = AparenciaForcada.textura(d.getType());
		if (forcada != null) {
			return forcada;
		}
		return TexturasDoNether.textura("dragao", variante(d, this.info(d).aparencia));
	}

	@Override
	protected void scale(DragaoDeformado d, PoseStack pose, float partialTick) {
		float s = this.info(d).aparencia.escalaDoDesenho();
		pose.scale(s, s, s);
	}

	@Override
	protected void setupRotations(DragaoDeformado d, PoseStack pose, float idade, float yaw, float partialTick) {
		super.setupRotations(d, pose, idade, yaw, partialTick);
		float inclinacao;
		String f = forcada(d);
		if (f != null) {
			inclinacao = fase(d) != DragaoDeformado.Fase.MERGULHO ? 0F
					: golpe(d) == DragaoDeformado.Golpe.ARRANHAO ? INCLINACAO_DO_ARRANHAO : INCLINACAO_DA_FOTO;
		} else {
			inclinacao = Mth.lerp(partialTick, d.xRotO, d.getXRot());
		}
		if (inclinacao != 0F) {
			// o xRot positivo é o nariz para baixo; a frente do modelo é o -z local: o giro negativo em x leva o -z para baixo
			float meio = MEIO_DO_CORPO * this.info(d).aparencia.escalaDoDesenho();
			pose.translate(0F, meio, 0F);
			pose.mulPose(Axis.XP.rotationDegrees(-inclinacao));
			pose.translate(0F, -meio, 0F);
		}
	}

	@Override
	public void render(DragaoDeformado d, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int luz) {
		Info info = this.info(d);
		AparenciaDoDragao a = info.aparencia;
		float t = d.tickCount + partialTick;
		String f = forcada(d);
		DragaoDeformado.Fase fase = fase(d);
		DragaoDeformado.Golpe golpe = golpe(d);
		this.model.posar(a, fase, golpe, t, f != null && f.equalsIgnoreCase("planar"));

		int vertices = this.model.vertices();
		String expressao = f != null ? f.toLowerCase() : (fase == DragaoDeformado.Fase.MERGULHO ? fase.name().toLowerCase() + "_" + golpe.name().toLowerCase()
				: fase.name().toLowerCase());
		info.ultimo = new Ultimo(this.getTextureLocation(d).toString(), variante(d, a), a.ligadas(), expressao, a.cubos(), vertices);

		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(d, yaw, partialTick, pose, buffers, luz);
			MedidorDoDesenho.contarNether(d.getType(), System.nanoTime() - t0, vertices);
		} else {
			super.render(d, yaw, partialTick, pose, buffers, luz);
		}
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
