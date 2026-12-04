package com.devilsden.criaturas.client.nether.hoglin;

import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.client.MedidorDoDesenho;
import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.devilsden.criaturas.client.nether.PecasLigaveis;
import com.devilsden.criaturas.client.nether.TexturasDoNether;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoHoglin;
import com.devilsden.criaturas.nether.aparencia.ExpressaoDoHoglin;
import com.devilsden.criaturas.nether.aparencia.ExpressaoDoPiglin;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HoglinModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO NOSSO DO HOGLIN (a retexturização, 03/12/2026; a especificação 06, seção 2.3). O {@code HoglinRenderer} do jogo assa a camada
 * do jogo fixa, então o nosso herda do {@code MobRenderer} com o {@code HoglinModel} do jogo sobre a NOSSA camada: ficam do jogo a
 * animação (a cabeça baixa, o golpe que a levanta, as orelhas e as pernas), o filhote (a cabeça grande do {@code AgeableListModel}), a
 * sombra de 0,7 e o tremor da conversão ({@code isShaking}, como o do jogo). O tipo do desenho é o do {@code AgeableListModel}, o
 * {@code entityCutoutNoCull} (o alfa recorta e o plano dos dentes aparece dos dois lados).
 * <p>
 * A cada quadro, para cada hoglin: (1) a aparência pelo UUID ({@link AparenciaDoHoglin}, guardada por entidade); (2) as partes nossas
 * zeradas e as dele ligadas ({@link PecasLigaveis}): os chifres ou os tocos, as presas de baixo, as costelas num flanco, os espinhos, o
 * tumor; (3) a boca ({@link ExpressaoDoHoglin}): o repouso ou o rosnado, suavizados pelo tempo, mais o golpe pela conta do jogo; (4) o
 * desenho do jogo, medido pelo {@code MedidorDoDesenho} quando ligado.
 */
public class RenderizadorDoHoglin extends MobRenderer<Hoglin, HoglinModel<Hoglin>> implements EstadoDoDesenho {
	/** O que se guarda de cada hoglin (morre junto com a entidade). */
	private static final class Info {
		AparenciaDoHoglin aparencia;
		final ExpressaoDoPiglin.Suave suave = new ExpressaoDoPiglin.Suave();
		Ultimo ultimo;
	}

	/** A ordem em que as costelas ligam (a do meio primeiro) e os espinhos (o da frente primeiro). */
	private static final int[] ORDEM_COSTELAS = {2, 1, 3};
	/** Os vértices das partes do jogo que este modelo desenha sempre (o corpo, a crina, a cabeça, as 2 orelhas, as 4 pernas). */
	private static final int VERTICES_DO_JOGO_SEMPRE = 9 * 24;

	private final Map<Entity, Info> infos = new WeakHashMap<>();
	private final PecasLigaveis pecas = new PecasLigaveis();

	/**
	 * O {@code HoglinModel} do jogo com um gancho só para as fotos: com o golpe FORÇADO ({@code /ddc tex expressao hoglin golpe}), a cabeça
	 * sobe como no meio do golpe de verdade (o {@code ATTACK_HEAD_X_ROT_END} do jogo, −π/9), depois do {@code setupAnim} do jogo, que a
	 * baixaria. No jogo de verdade, o golpe vem do próprio {@code setupAnim} (o {@code getAttackAnimationRemainingTicks()}).
	 */
	static final class Modelo extends HoglinModel<Hoglin> {
		private final ModelPart cabeca;
		boolean cabecaNoGolpe;

		Modelo(ModelPart raiz) {
			super(raiz);
			this.cabeca = raiz.getChild("head");
		}

		@Override
		public void setupAnim(Hoglin mob, float passo, float passada, float idade, float yawCabeca, float pitchCabeca) {
			super.setupAnim(mob, passo, passada, idade, yawCabeca, pitchCabeca);
			if (this.cabecaNoGolpe) {
				this.cabeca.xRot = (float) (-Math.PI / 9);
			}
		}
	}

	private final Modelo modelo;

	public RenderizadorDoHoglin(EntityRendererProvider.Context ctx) {
		this(ctx, ctx.bakeLayer(CamadaDoHoglin.LOCAL));
	}

	private RenderizadorDoHoglin(EntityRendererProvider.Context ctx, ModelPart raiz) {
		super(ctx, new Modelo(raiz), 0.7F);
		this.modelo = (Modelo) this.getModel();
		ModelPart cabeca = raiz.getChild("head");
		ModelPart corpo = raiz.getChild("body");
		ModelPart mandibula = cabeca.getChild("dd_mandibula");
		this.pecas.registrar("chifre_e", cabeca.getChild("left_horn"), 24, true);
		this.pecas.registrar("chifre_d", cabeca.getChild("right_horn"), 24, true);
		this.pecas.registrar("chifre_e_quebrado", cabeca.getChild("dd_presa_quebrada_e"), 24, true);
		this.pecas.registrar("chifre_d_quebrado", cabeca.getChild("dd_presa_quebrada_d"), 24, true);
		this.pecas.registrar("mandibula", mandibula, 24, false);
		this.pecas.registrar("dentes_e", mandibula.getChild("dd_dentes_e"), 4, false);
		this.pecas.registrar("dentes_d", mandibula.getChild("dd_dentes_d"), 4, false);
		this.pecas.registrar("presa_baixa_e", mandibula.getChild("dd_presa_baixa_e"), 24, true);
		this.pecas.registrar("presa_baixa_d", mandibula.getChild("dd_presa_baixa_d"), 24, true);
		this.pecas.registrar("tumor", cabeca.getChild("dd_tumor"), 24, true);
		for (int i = 1; i <= 3; i++) {
			this.pecas.registrar("costela_e_" + i, corpo.getChild("dd_costela_e_" + i), 24, true);
			this.pecas.registrar("costela_d_" + i, corpo.getChild("dd_costela_d_" + i), 24, true);
			this.pecas.registrar("espinho_" + i, corpo.getChild("dd_espinho_" + i), 24, true);
		}
	}

	private Info info(Hoglin mob) {
		Info i = this.infos.get(mob);
		if (i == null || i.aparencia == null) {
			i = new Info();
			i.aparencia = AparenciaDoHoglin.de(mob.getUUID());
			this.infos.put(mob, i);
		}
		return i;
	}

	private static int variante(Hoglin mob, AparenciaDoHoglin a) {
		Integer v = AparenciaForcada.variante(mob.getType());
		return v != null ? Math.floorMod(v, AparenciaDoHoglin.TEXTURAS) : a.textura();
	}

	@Override
	public ResourceLocation getTextureLocation(Hoglin mob) {
		ResourceLocation forcada = AparenciaForcada.textura(mob.getType());
		if (forcada != null) {
			return forcada;
		}
		return TexturasDoNether.textura("hoglin", variante(mob, this.info(mob).aparencia));
	}

	/** O tremor da conversão em zoglin, como o do {@code HoglinRenderer} do jogo (no mundo do ermo, o {@code piglin_safe}, não treme). */
	@Override
	protected boolean isShaking(Hoglin mob) {
		return super.isShaking(mob) || mob.isConverting();
	}

	@Override
	public void render(Hoglin mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int luz) {
		Info info = this.info(mob);
		AparenciaDoHoglin a = info.aparencia;
		// (2) as partes: tudo ao padrão, e liga o deste indivíduo
		this.pecas.zerar();
		this.pecas.ligar(a.chifreEInteiro() ? "chifre_e" : "chifre_e_quebrado", true);
		this.pecas.ligar(a.chifreDInteiro() ? "chifre_d" : "chifre_d_quebrado", true);
		this.pecas.ligar("presa_baixa_e", a.presasBaixas());
		this.pecas.ligar("presa_baixa_d", a.presasBaixas());
		String flanco = a.costelasAEsquerda() ? "costela_e_" : "costela_d_";
		for (int k = 0; k < a.costelas(); k++) {
			this.pecas.ligar(flanco + ORDEM_COSTELAS[k], true);
		}
		for (int k = 1; k <= a.espinhos(); k++) {
			this.pecas.ligar("espinho_" + k, true);
		}
		if (a.tumor() != 0) {
			this.pecas.ligar("tumor", true);
			ModelPart p = this.pecas.parte("tumor");
			if (a.tumor() == 2) {
				p.x = -p.x;
			}
			p.z += a.tumorDz();
		}

		// (3) a boca
		float t = mob.tickCount + partialTick;
		String forcada = AparenciaForcada.expressao(mob.getType());
		boolean agressivo = mob.isAggressive();
		float golpe = ExpressaoDoHoglin.golpe(mob.getAttackAnimationRemainingTicks());
		if (forcada != null) {
			agressivo = forcada.equalsIgnoreCase("agressivo");
			golpe = forcada.equalsIgnoreCase("golpe") ? 1F : 0F;
			info.suave.ultimoT = Float.NaN; // a foto: o alvo na hora, sem a suavização
		}
		this.modelo.cabecaNoGolpe = forcada != null && golpe > 0F;
		ExpressaoDoHoglin.Estado estado = ExpressaoDoHoglin.estado(agressivo, golpe);
		float base = ExpressaoDoHoglin.base(agressivo, a.mandibulaRepouso(), t);
		info.suave.seguir(base, 0F, 0F, t);
		ModelPart mand = this.pecas.parte("mandibula");
		mand.xRot = ExpressaoDoHoglin.mandibula(info.suave.mandibula, golpe);
		mand.zRot = a.mandibulaZ();

		int vertices = VERTICES_DO_JOGO_SEMPRE + this.pecas.vertices();
		info.ultimo = new Ultimo(this.getTextureLocation(mob).toString(), variante(mob, a), this.pecas.ligadas(),
				estado.name().toLowerCase(Locale.ROOT), (vertices - AparenciaDoHoglin.PLANOS_FIXOS * 4) / 24, vertices);

		// (4) o desenho do jogo
		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(mob, yaw, partialTick, pose, buffers, luz);
			MedidorDoDesenho.contarNether(mob.getType(), System.nanoTime() - t0, vertices);
		} else {
			super.render(mob, yaw, partialTick, pose, buffers, luz);
		}
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
