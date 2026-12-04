package com.devilsden.criaturas.client.nether.piglin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.client.MedidorDoDesenho;
import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.devilsden.criaturas.client.nether.PecasLigaveis;
import com.devilsden.criaturas.client.nether.TexturasDoNether;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;
import com.devilsden.criaturas.nether.aparencia.ExpressaoDoPiglin;
import com.devilsden.terra.DevilsDenTerra;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.PiglinRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinArmPose;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO NOSSO DO PIGLIN (e do piglin bruto) (a retexturização, 03/12/2026; a especificação 06, seção 2.1). Herda o {@code PiglinRenderer}
 * do jogo com a NOSSA camada: ficam do jogo a armadura (as camadas de armadura do piglin ou do bruto), o capacete e o que vai na cabeça, o
 * item na mão, as escalas da cabeça e o tremor; o {@code PiglinModel} do jogo anima tudo (a dança, a besta, o golpe, as orelhas). As partes
 * novas são filhas das do jogo.
 * <p>
 * A cada quadro, para cada piglin: (1) a aparência pelo UUID ({@link AparenciaDoPiglin}, guardada por entidade); (2) as partes nossas
 * zeradas e as dele ligadas ({@link PecasLigaveis}); (3) a expressão ({@link ExpressaoDoPiglin}, suavizada pelo tempo) põe o {@code xRot} da
 * mandíbula e o {@code zRot} das sobrancelhas; (4) o desenho do jogo, medido pelo {@code MedidorDoDesenho} quando ligado.
 * <p>
 * O bruto (o ajuste da crítica de arte, 03/12/2026) usa a {@link AparenciaDoPiglin#deBruto}: a couraça (as texturas 13 a 16), a mandíbula
 * maior e sempre a estaca ou o tumor.
 */
public class RenderizadorDoPiglin extends PiglinRenderer implements EstadoDoDesenho {
	/** O que se guarda de cada piglin (morre junto com a entidade). */
	private static final class Info {
		AparenciaDoPiglin aparencia;
		final ExpressaoDoPiglin.Suave suave = new ExpressaoDoPiglin.Suave();
		Ultimo ultimo;
	}

	private final Map<Entity, Info> infos = new WeakHashMap<>();
	private final PecasLigaveis pecas = new PecasLigaveis();
	private final ModelPart mangaE;
	private final ModelPart mangaD;
	/** Os vértices das partes do jogo que este modelo desenha sempre (a cabeça, o corpo, a jaqueta, os braços, as pernas, as calças). */
	private static final int VERTICES_DO_JOGO_SEMPRE = 9 * 24;

	public RenderizadorDoPiglin(EntityRendererProvider.Context ctx, ModelLayerLocation armaduraDeDentro, ModelLayerLocation armaduraDeFora) {
		super(ctx, CamadaDoPiglin.LOCAL, armaduraDeDentro, armaduraDeFora, false);
		PiglinModel<Mob> m = this.getModel();
		ModelPart cabeca = m.head;
		ModelPart mandibula = cabeca.getChild("dd_mandibula");
		this.pecas.registrar("focinho", cabeca.getChild("dd_focinho"), 24, false);
		this.pecas.registrar("goela", cabeca.getChild("dd_goela"), 4, false);
		this.pecas.registrar("dentes_sup", cabeca.getChild("dd_dentes_sup"), 4, false);
		this.pecas.registrar("mandibula", mandibula, 24, false);
		this.pecas.registrar("dentes_inf", mandibula.getChild("dd_dentes_inf"), 4, false);
		this.pecas.registrar("presa_e", mandibula.getChild("dd_presa_e"), 24, true);
		this.pecas.registrar("presa_d", mandibula.getChild("dd_presa_d"), 24, true);
		this.pecas.registrar("toco_e", mandibula.getChild("dd_toco_e"), 24, true);
		this.pecas.registrar("toco_d", mandibula.getChild("dd_toco_d"), 24, true);
		this.pecas.registrar("sobrancelha_e", cabeca.getChild("dd_sobrancelha_e"), 24, false);
		this.pecas.registrar("sobrancelha_d", cabeca.getChild("dd_sobrancelha_d"), 24, false);
		this.pecas.registrar("tumor_e", cabeca.getChild("dd_tumor_e"), 24, true);
		this.pecas.registrar("tumor_d", cabeca.getChild("dd_tumor_d"), 24, true);
		this.pecas.registrar("orelha_inteira_e", cabeca.getChild("left_ear").getChild("dd_orelha_inteira_e"), 24, true);
		this.pecas.registrar("orelha_rasgada_e", cabeca.getChild("left_ear").getChild("dd_orelha_rasgada_e"), 24, true);
		this.pecas.registrar("orelha_inteira_d", cabeca.getChild("right_ear").getChild("dd_orelha_inteira_d"), 24, true);
		this.pecas.registrar("orelha_rasgada_d", cabeca.getChild("right_ear").getChild("dd_orelha_rasgada_d"), 24, true);
		this.pecas.registrar("estaca", m.body.getChild("dd_estaca"), 24, true);
		this.pecas.registrar("tanga", m.body.getChild("dd_tanga"), 4, true);
		this.pecas.registrar("ombreira_e", m.leftArm.getChild("dd_ombreira_e"), 24, true);
		this.pecas.registrar("ombreira_d", m.rightArm.getChild("dd_ombreira_d"), 24, true);
		this.mangaE = m.leftSleeve;
		this.mangaD = m.rightSleeve;
	}

	private Info info(Mob mob) {
		Info i = this.infos.get(mob);
		if (i == null || i.aparencia == null) {
			i = new Info();
			i.aparencia = mob.getType() == EntityType.PIGLIN_BRUTE ? AparenciaDoPiglin.deBruto(mob.getUUID())
					: AparenciaDoPiglin.de(mob.getUUID());
			this.infos.put(mob, i);
		}
		return i;
	}

	/** O índice do arquivo: o do UUID, ou o forçado da foto (o bruto forçado em 0 a 11 vai à couraça da mesma pele; 12 a 15, direto). */
	private static int variante(Mob mob, AparenciaDoPiglin a) {
		Integer v = AparenciaForcada.variante(mob.getType());
		if (v == null) {
			return a.arquivo();
		}
		int n = Math.floorMod(v, AparenciaDoPiglin.TEXTURAS + AparenciaDoPiglin.TEXTURAS_BRUTO);
		return a.bruto() && n < AparenciaDoPiglin.TEXTURAS ? AparenciaDoPiglin.TEXTURAS + n / 3 : n;
	}

	@Override
	public ResourceLocation getTextureLocation(Mob mob) {
		ResourceLocation forcada = AparenciaForcada.textura(mob.getType());
		if (forcada != null) {
			return forcada;
		}
		return TexturasDoNether.textura("piglin", variante(mob, this.info(mob).aparencia));
	}

	@Override
	public void render(Mob mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int luz) {
		Info info = this.info(mob);
		AparenciaDoPiglin a = info.aparencia;
		// (2) as partes: tudo ao padrão, e liga o deste indivíduo
		this.pecas.zerar();
		switch (a.presas()) {
			case DUAS -> {
				this.pecas.ligar("presa_e", true);
				this.pecas.ligar("presa_d", true);
			}
			case UMA_QUEBRADA -> {
				this.pecas.ligar(a.quebradaAEsquerda() ? "toco_e" : "presa_e", true);
				this.pecas.ligar(a.quebradaAEsquerda() ? "presa_d" : "toco_d", true);
			}
			case NENHUMA -> {
			}
		}
		this.pecas.ligar(a.orelhaERasgada() ? "orelha_rasgada_e" : "orelha_inteira_e", true);
		this.pecas.ligar(a.orelhaDRasgada() ? "orelha_rasgada_d" : "orelha_inteira_d", true);
		if (a.tumor() != 0) {
			String t = a.tumor() == 1 ? "tumor_e" : "tumor_d";
			this.pecas.ligar(t, true);
			ModelPart p = this.pecas.parte(t);
			p.y += a.tumorDy();
			p.z += a.tumorDz();
		}
		if (a.estaca()) {
			this.pecas.ligar("estaca", true);
			ModelPart p = this.pecas.parte("estaca");
			if (!a.estacaAEsquerda()) {
				p.x = -p.x;
				p.yRot = -p.yRot;
			}
		}
		if (a.ombreira()) {
			// no braço de FORA da arma: o destro segura com o direito, a ombreira vai no esquerdo
			this.pecas.ligar(mob.getMainArm() == HumanoidArm.RIGHT ? "ombreira_e" : "ombreira_d", true);
		}
		this.pecas.ligar("tanga", a.tanga());
		this.mangaE.visible = a.mangas();
		this.mangaD.visible = a.mangas();

		// (3) a expressão
		float t = mob.tickCount + partialTick;
		ExpressaoDoPiglin.Estado estado = this.estado(mob);
		float vel = mob.walkAnimation.speed(partialTick);
		float alvoM = ExpressaoDoPiglin.mandibula(estado, a.mandibulaRepouso(), vel, t);
		float alvoE = ExpressaoDoPiglin.sobrancelha(estado, a.sobrancelhaE());
		float alvoD = ExpressaoDoPiglin.sobrancelha(estado, a.sobrancelhaD());
		if (AparenciaForcada.expressao(mob.getType()) != null) {
			info.suave.ultimoT = Float.NaN; // a foto: o alvo na hora, sem a suavização
		}
		info.suave.seguir(alvoM, alvoE, alvoD, ExpressaoDoPiglin.alturaDaSobrancelha(estado), ExpressaoDoPiglin.torcao(estado, a.mandibulaZ()), t);
		info.suave.estado = estado;
		ModelPart mand = this.pecas.parte("mandibula");
		mand.xRot = info.suave.mandibula;
		mand.zRot = a.mandibulaZ() + info.suave.torcao;
		if (a.bruto()) {
			// o bruto: a mandíbula maior (a escala do indivíduo, pelo pivô: os dentes e as presas crescem junto)
			mand.xScale = a.escalaMandibula();
			mand.yScale = a.escalaMandibula();
			mand.zScale = a.escalaMandibula();
		}
		ModelPart se = this.pecas.parte("sobrancelha_e");
		ModelPart sd = this.pecas.parte("sobrancelha_d");
		se.zRot = -info.suave.sobrancelhaE;
		sd.zRot = info.suave.sobrancelhaD;
		se.y += info.suave.altura;
		sd.y += info.suave.altura;

		int vertices = VERTICES_DO_JOGO_SEMPRE + this.pecas.vertices() + (a.mangas() ? 48 : 0);
		List<String> partes = new ArrayList<>(this.pecas.ligadas());
		if (a.mangas()) {
			partes.add("mangas");
		}
		if (a.bruto()) {
			partes.add(String.format(Locale.ROOT, "bruto:mandibula_x%.2f", a.escalaMandibula()));
		}
		int planos = AparenciaDoPiglin.PLANOS_FIXOS + (a.tanga() ? 1 : 0);
		info.ultimo = new Ultimo(this.getTextureLocation(mob).toString(), variante(mob, a), partes,
				estado.name().toLowerCase(Locale.ROOT), (vertices - planos * 4) / 24, vertices);

		// (4) o desenho do jogo
		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(mob, yaw, partialTick, pose, buffers, luz);
			MedidorDoDesenho.contarNether(mob.getType(), System.nanoTime() - t0, vertices);
		} else {
			super.render(mob, yaw, partialTick, pose, buffers, luz);
		}
	}

	/**
	 * O tipo do desenho: o {@code PlayerModel} do jogo desenha o piglin com o {@code entityTranslucent}; com o Iris (o shader do pack), a
	 * cabeça do piglin contra o céu sumia (as fotos {@code texs_*} de 03/12/2026: só o corpo, contra o chão, aparecia). O nosso usa o
	 * {@code entityCutoutNoCull}, o dos humanoides do jogo (o zumbi, o esqueleto): o alfa 0/255 recorta igual e o plano de 1 face aparece dos
	 * dois lados. O invisível (o {@code translucido}) e o contorno seguem os do jogo.
	 */
	@Override
	@Nullable
	protected RenderType getRenderType(Mob mob, boolean visivel, boolean translucido, boolean contorno) {
		if (visivel && !translucido) {
			return RenderType.entityCutoutNoCull(this.getTextureLocation(mob));
		}
		return super.getRenderType(mob, visivel, translucido, contorno);
	}

	private ExpressaoDoPiglin.Estado estado(Mob mob) {
		String forcada = AparenciaForcada.expressao(mob.getType());
		if (forcada != null) {
			for (ExpressaoDoPiglin.Estado e : ExpressaoDoPiglin.Estado.values()) {
				if (e.name().equalsIgnoreCase(forcada)) {
					return e;
				}
			}
		}
		boolean pose = false;
		if (mob instanceof AbstractPiglin p) {
			PiglinArmPose ap = p.getArmPose();
			pose = ap == PiglinArmPose.ATTACKING_WITH_MELEE_WEAPON || ap == PiglinArmPose.CROSSBOW_HOLD || ap == PiglinArmPose.CROSSBOW_CHARGE;
		}
		boolean panico = ExpressaoDoPiglin.panico(mob.getUUID().hashCode(), mob.level().getDayTime(), DevilsDenTerra.ehTipoDoErmo(mob.level()));
		return ExpressaoDoPiglin.estado(mob.isAggressive(), pose, panico);
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
