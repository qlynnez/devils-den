package com.devilsden.criaturas.client.novas.gargula;

import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.client.MedidorDoDesenho;
import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.devilsden.criaturas.client.nether.TexturasDoNether;
import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;
import com.devilsden.criaturas.novas.aparencia.PoseDaGargula;
import com.devilsden.criaturas.novas.comum.ParametrosDasNovas;
import com.devilsden.criaturas.novas.gargula.Gargula;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, seções 3.2, 3.3 e 6.2): o nosso {@link ModeloDaGargula} sobre a
 * {@link CamadaDaGargula}, a textura da pedra ({@code gargula_NN.png}) ou a acordada ({@code gargula_NN_acordada.png}) e, nos sorteados (1
 * de 3), os olhos de brasa acordados ({@link CamadaDosOlhosDaGargula}).
 * <p>
 * A cada quadro, para cada gárgula: (1) a aparência pelo UUID ({@link AparenciaDaGargula}, guardada por entidade); (2) o estado visto (o
 * sincronizado pelo servidor), com a hora em que mudou: no {@code ACORDANDO} e no {@code PETRIFICANDO} (30 tiques) a textura troca na
 * metade; (3) a pose-alvo (a de pedra do indivíduo ou a viva: agachada, andando, voando, o golpe, a cabeça no alvo) e a pose desenhada, que
 * se aproxima dela pela conta do piglin ({@code 1 − e^(−Δt/τ)}, τ = {@value #TAU} tiques): as asas abrem e a cabeça gira devagar no acordar,
 * e fecham no petrificar; (4) o corte de longe (a mais de {@value #CORTE} blocos desligam a face, as garras, a língua e a barba); (5) o desenho,
 * medido pelo {@code MedidorDoDesenho} quando ligado.
 * <p>
 * A {@link AparenciaForcada} das fotos: a variante e a expressão {@code pedra}, {@code acordada} ou {@code voando}.
 */
public class RenderizadorDaGargula extends MobRenderer<Gargula, ModeloDaGargula> implements EstadoDoDesenho {
	/** A suavização da pose (tiques). */
	static final float TAU = 4.0F;
	/** O corte de longe (blocos). */
	static final double CORTE = 48.0;
	/** O olho acordado (uma textura só: o rosto é o mesmo em todas). */
	static final ResourceLocation OLHOS = new ResourceLocation(DevilsDenCriaturas.MOD_ID, "textures/entity/nether/gargula/gargula_olhos.png");

	private static final class Info {
		AparenciaDaGargula aparencia;
		float[] pose;
		float ultimoT = Float.NaN;
		Gargula.Estado visto;
		float desde;
		boolean pedraNaTextura = true;
		Ultimo ultimo;
	}

	private final Map<Entity, Info> infos = new WeakHashMap<>();

	public RenderizadorDaGargula(EntityRendererProvider.Context ctx) {
		super(ctx, new ModeloDaGargula(ctx.bakeLayer(CamadaDaGargula.LOCAL)), 0.45F);
		this.addLayer(new CamadaDosOlhosDaGargula(this));
	}

	private Info info(Gargula g) {
		Info i = this.infos.get(g);
		if (i == null) {
			i = new Info();
			i.aparencia = AparenciaDaGargula.de(g.getUUID());
			this.infos.put(g, i);
		}
		return i;
	}

	AparenciaDaGargula aparencia(Gargula g) {
		return this.info(g).aparencia;
	}

	private static int variante(Gargula g, AparenciaDaGargula a) {
		Integer v = AparenciaForcada.variante(g.getType());
		return v != null ? Math.floorMod(v, AparenciaDaGargula.TEXTURAS) : a.textura();
	}

	/** Os olhos brilham agora? Só os sorteados, só acordados (a textura acordada), nunca na pedra. */
	boolean olhosAcesos(Gargula g) {
		Info i = this.info(g);
		return i.aparencia.olhos() && !i.pedraNaTextura;
	}

	@Override
	public ResourceLocation getTextureLocation(Gargula g) {
		ResourceLocation forcada = AparenciaForcada.textura(g.getType());
		if (forcada != null) {
			return forcada;
		}
		Info i = this.info(g);
		return TexturasDoNether.textura("gargula", variante(g, i.aparencia), i.pedraNaTextura ? "" : "_acordada");
	}

	@Override
	protected void scale(Gargula g, PoseStack pose, float partialTick) {
		float s = this.info(g).aparencia.escala();
		pose.scale(s, s, s);
	}

	@Override
	public void render(Gargula g, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int luz) {
		Info info = this.info(g);
		AparenciaDaGargula a = info.aparencia;
		float t = g.tickCount + partialTick;

		// (2) o estado visto e a hora da troca
		Gargula.Estado e = g.estado();
		if (e != info.visto) {
			info.visto = e;
			info.desde = t;
		}
		float noEstado = t - info.desde;
		String forcada = AparenciaForcada.expressao(g.getType());
		boolean pedra;
		boolean poseDePedra;
		if (forcada != null) {
			pedra = forcada.equalsIgnoreCase("pedra");
			poseDePedra = pedra;
		} else {
			float meio = ParametrosDasNovas.TRANSICAO / 2F;
			pedra = switch (e) {
				case PEDRA -> true;
				case ACORDANDO -> noEstado < meio;
				case PETRIFICANDO -> noEstado >= meio;
				default -> false;
			};
			poseDePedra = e == Gargula.Estado.PEDRA || e == Gargula.Estado.PETRIFICANDO;
		}
		info.pedraNaTextura = pedra;

		// (3) a pose-alvo e a desenhada
		boolean voando = forcada != null ? forcada.equalsIgnoreCase("voando") : !g.onGround() && !poseDePedra;
		float[] alvo;
		if (poseDePedra) {
			alvo = PoseDaGargula.pedra(a);
		} else {
			float passo = g.walkAnimation.position(partialTick);
			float amplitude = Math.min(1F, g.walkAnimation.speed(partialTick));
			float corpo = Mth.rotLerp(partialTick, g.yBodyRotO, g.yBodyRot);
			float cabeca = Mth.rotLerp(partialTick, g.yHeadRotO, g.yHeadRot);
			float giro = Mth.wrapDegrees(cabeca - corpo) * Mth.DEG_TO_RAD;
			float inclinacao = Mth.lerp(partialTick, g.xRotO, g.getXRot()) * Mth.DEG_TO_RAD;
			alvo = PoseDaGargula.viva(a, t, passo, amplitude, voando, g.getAttackAnim(partialTick), Mth.clamp(giro, -1.1F, 1.1F),
					Mth.clamp(inclinacao, -0.8F, 0.8F));
		}
		boolean parada = e == Gargula.Estado.PEDRA && noEstado > 2F * ParametrosDasNovas.TRANSICAO;
		if (forcada != null || parada || info.pose == null || Float.isNaN(info.ultimoT) || t < info.ultimoT) {
			info.pose = alvo; // a foto, a pedra parada (exata) ou o primeiro quadro: o alvo na hora
		} else {
			float dt = Math.min(20F, t - info.ultimoT);
			info.pose = PoseDaGargula.misturar(info.pose, alvo, 1F - (float) Math.exp(-dt / TAU));
		}
		info.ultimoT = t;

		// (4) o corte de longe
		boolean longe = this.entityRenderDispatcher.distanceToSqr(g) > CORTE * CORTE;
		this.getModel().preparar(info.pose, a, longe, voando);

		// (5) o desenho
		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(g, yaw, partialTick, poseStack, buffers, luz);
			MedidorDoDesenho.contarNether(g.getType(), System.nanoTime() - t0, this.getModel().vertices());
		} else {
			super.render(g, yaw, partialTick, poseStack, buffers, luz);
		}
		int vertices = this.getModel().vertices();
		java.util.List<String> partes = new java.util.ArrayList<>(a.ligadas());
		partes.addAll(this.getModel().pecas.ligadas());
		if (longe) {
			partes.add("o corte de longe");
		}
		info.ultimo = new Ultimo(this.getTextureLocation(g).toString(), variante(g, a), partes,
				(pedra ? "pedra" : "acordada") + "/" + e.name() + (voando ? "/voando" : ""), a.cubos(), vertices);
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
