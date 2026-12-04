package com.devilsden.criaturas.client.nether.wither;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.client.MedidorDoDesenho;
import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.devilsden.criaturas.client.nether.PecasLigaveis;
import com.devilsden.criaturas.client.nether.TexturasDoNether;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoWither;
import com.devilsden.criaturas.nether.aparencia.ExpressaoDoPiglin;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.SkeletonRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.AbstractSkeleton;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO NOSSO DO WITHER SKELETON (a retexturização, 03/12/2026; a especificação 06, seção 2.4). Herda o {@code SkeletonRenderer} do
 * jogo (o construtor de 4 argumentos) com a NOSSA camada e as camadas de armadura do wither do jogo; repete a escala 1,2 do
 * {@code WitherSkeletonRenderer}. Ficam do jogo a armadura, o que vai na cabeça, o item na mão (o {@code translateToHand} usa o pivô do
 * braço) e a animação (o golpe com os 2 braços erguidos, o andar); o tipo do desenho é o {@code entityCutoutNoCull} do {@code HumanoidModel}
 * (o plano de 1 face aparece dos 2 lados, o alfa recorta). As partes novas são filhas das do jogo. A {@link CamadaDosOlhosDoWither} põe os
 * olhos de brasa no indivíduo sorteado.
 * <p>
 * A cada quadro, para cada wither: (1) a aparência pelo UUID ({@link AparenciaDoWither}, guardada por entidade); (2) as partes nossas
 * zeradas e as dele ligadas ({@link PecasLigaveis}): o braço DA ARMA (o {@code getMainArm()} no quadro: o canhoto troca o lado) sempre
 * inteiro, o outro inteiro ou partido; (3) a mandíbula: o repouso dele, aberta 0,4 rad no {@code isAggressive()}, suavizada pelo tempo
 * (τ = 2 tiques, a mesma conta do piglin); (4) o desenho do jogo, medido pelo {@code MedidorDoDesenho} quando ligado.
 * <p>
 * A SILHUETA (a rodada do crítico de arte, 04/12/2026): a cabeça caída é o {@code zRot} do crânio (o {@code setupAnim} do jogo só mexe no
 * {@code xRot} e no {@code yRot} dele; o capuz, o capacete e os olhos copiam a pose); a coluna curvada é o {@code crouching} do modelo (o
 * renderizador do jogo nunca o liga num mob; o {@code setupAnim} faz a pose agachada e o {@code copyPropertiesTo} a passa para a armadura).
 * Os dois se põem a cada quadro em TODO wither (o modelo é um só). A ARMADURA manda: com o capacete, a ponta do capuz some (furaria o
 * capacete); com o peitoral, as costelas para fora e os farrapos somem (furariam o peitoral).
 */
public class RenderizadorDoWither extends SkeletonRenderer implements EstadoDoDesenho {
	/** O que se guarda de cada wither (morre junto com a entidade). */
	private static final class Info {
		AparenciaDoWither aparencia;
		float mandibula;
		float ultimoT = Float.NaN;
		Ultimo ultimo;
	}

	private final Map<Entity, Info> infos = new WeakHashMap<>();
	private final PecasLigaveis pecas = new PecasLigaveis();
	private final ModelPart chapeu;

	public RenderizadorDoWither(EntityRendererProvider.Context ctx) {
		super(ctx, CamadaDoWither.LOCAL, ModelLayers.WITHER_SKELETON_INNER_ARMOR, ModelLayers.WITHER_SKELETON_OUTER_ARMOR);
		SkeletonModel<AbstractSkeleton> m = this.getModel();
		ModelPart cabeca = m.head;
		ModelPart mandibula = cabeca.getChild("dd_mandibula");
		this.pecas.registrar("dentes_sup", cabeca.getChild("dd_dentes_sup"), 4, false);
		this.pecas.registrar("mandibula", mandibula, 24, false);
		this.pecas.registrar("dentes_inf", mandibula.getChild("dd_dentes_inf"), 4, false);
		this.chapeu = this.pecas.registrar("capuz", m.hat, 24, true);
		// a ponta é filha do capuz: liga com ele e só se desliga debaixo do capacete
		this.pecas.registrar("capuz_ponta", m.hat.getChild("dd_capuz_ponta"), 24, false);
		this.pecas.registrar("farrapo_d", m.rightArm.getChild("dd_farrapo_d"), 24, true);
		this.pecas.registrar("farrapo_e", m.leftArm.getChild("dd_farrapo_e"), 24, true);
		this.pecas.registrar("costela_1", m.body.getChild("dd_costela_quebrada_1"), 24, true);
		this.pecas.registrar("costela_2", m.body.getChild("dd_costela_quebrada_2"), 24, true);
		for (String lado : new String[] {"e", "d"}) {
			ModelPart braco = lado.equals("e") ? m.leftArm : m.rightArm;
			ModelPart sup = braco.getChild("dd_braco_partido_sup_" + lado);
			this.pecas.registrar("braco_inteiro_" + lado, braco.getChild("dd_braco_inteiro_" + lado), 24, true);
			this.pecas.registrar("braco_partido_sup_" + lado, sup, 24, true);
			// o antebraço e a lasca são filhos do de cima: ligam com ele (o visível do pai esconde as filhas)
			this.pecas.registrar("braco_partido_inf_" + lado, sup.getChild("dd_braco_partido_inf_" + lado), 24, false);
			this.pecas.registrar("lasca_do_braco_" + lado, sup.getChild("dd_lasca_" + lado), 24, false);
		}
		this.pecas.registrar("lasca_do_femur_e", m.leftLeg.getChild("dd_lasca_do_femur_e"), 24, true);
		this.pecas.registrar("lasca_do_femur_d", m.rightLeg.getChild("dd_lasca_do_femur_d"), 24, true);
		this.addLayer(new CamadaDosOlhosDoWither(this, this));
	}

	private Info info(AbstractSkeleton mob) {
		Info i = this.infos.get(mob);
		if (i == null || i.aparencia == null) {
			i = new Info();
			i.aparencia = AparenciaDoWither.de(mob.getUUID());
			this.infos.put(mob, i);
		}
		return i;
	}

	private static int variante(AbstractSkeleton mob, AparenciaDoWither a) {
		Integer v = AparenciaForcada.variante(mob.getType());
		return v != null ? Math.floorMod(v, AparenciaDoWither.TEXTURAS) : a.textura();
	}

	/** A variante deste wither (a textura dos olhos acompanha a das órbitas). */
	int varianteDe(AbstractSkeleton mob) {
		return variante(mob, this.info(mob).aparencia);
	}

	/** Os olhos de brasa deste wither? (a {@link CamadaDosOlhosDoWither} pergunta; a expressão forçada {@code olhos}/{@code sem_olhos} das
	 * fotos manda antes do UUID). */
	boolean temOlhos(AbstractSkeleton mob) {
		String f = AparenciaForcada.expressao(mob.getType());
		if ("olhos".equals(f)) {
			return true;
		}
		if ("sem_olhos".equals(f)) {
			return false;
		}
		return this.info(mob).aparencia.olhos();
	}

	@Override
	public ResourceLocation getTextureLocation(AbstractSkeleton mob) {
		ResourceLocation forcada = AparenciaForcada.textura(mob.getType());
		if (forcada != null) {
			return forcada;
		}
		return TexturasDoNether.textura("wither", variante(mob, this.info(mob).aparencia));
	}

	/** A escala do {@code WitherSkeletonRenderer} do jogo (1,2). */
	@Override
	protected void scale(AbstractSkeleton mob, PoseStack pose, float partialTick) {
		pose.scale(1.2F, 1.2F, 1.2F);
	}

	@Override
	public void render(AbstractSkeleton mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int luz) {
		Info info = this.info(mob);
		AparenciaDoWither a = info.aparencia;
		// (2) as partes: tudo ao padrão, e liga o deste indivíduo
		this.pecas.zerar();
		String daArma = mob.getMainArm() == HumanoidArm.LEFT ? "e" : "d";
		String outro = daArma.equals("e") ? "d" : "e";
		this.pecas.ligar("braco_inteiro_" + daArma, true);
		if (a.bracoPartido()) {
			this.pecas.ligar("braco_partido_sup_" + outro, true);
			ModelPart inf = this.pecas.parte("braco_partido_inf_" + outro);
			inf.xRot = a.partidoX();
			inf.zRot = outro.equals("d") ? a.partidoZ() : -a.partidoZ();
		} else {
			this.pecas.ligar("braco_inteiro_" + outro, true);
		}
		// a armadura manda: o capacete esconde a ponta do capuz; o peitoral, as costelas para fora e os farrapos
		boolean capacete = !mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
		boolean peitoral = !mob.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
		int escondidos = 0;
		this.pecas.ligar("capuz", a.capuz());
		if (a.capuz() && capacete) {
			this.pecas.ligar("capuz_ponta", false);
			escondidos += 24;
		}
		if (peitoral) {
			escondidos += a.costelas() * 24 + (a.farrapos() ? 48 : 0);
		} else {
			if (a.costelas() >= 1) {
				costela("costela_1", a.costela1());
			}
			if (a.costelas() >= 2) {
				costela("costela_2", a.costela2());
			}
			this.pecas.ligar("farrapo_d", a.farrapos());
			this.pecas.ligar("farrapo_e", a.farrapos());
		}
		// a silhueta: a cabeça caída e a coluna curvada (postos em todo wither: o modelo é um só)
		SkeletonModel<AbstractSkeleton> modelo = this.getModel();
		modelo.head.zRot = a.cabecaZ();
		modelo.crouching = a.curvado();
		if (a.lasca()) {
			this.pecas.ligar(a.lascaAEsquerda() ? "lasca_do_femur_e" : "lasca_do_femur_d", true);
		}

		// (3) a mandíbula: o repouso, ou aberta no ataque; a expressão forçada das fotos (calmo, agressivo) vale na hora
		float t = mob.tickCount + partialTick;
		String forcada = AparenciaForcada.expressao(mob.getType());
		boolean agressivo = "agressivo".equals(forcada) || (!"calmo".equals(forcada) && mob.isAggressive());
		float alvo = AparenciaDoWither.mandibula(agressivo, a.mandibulaRepouso(), t);
		if (forcada != null || Float.isNaN(info.ultimoT) || t < info.ultimoT || t - info.ultimoT > 200F) {
			info.mandibula = alvo;
		} else {
			info.mandibula += (alvo - info.mandibula) * ExpressaoDoPiglin.fracao(t - info.ultimoT);
		}
		info.ultimoT = t;
		ModelPart mand = this.pecas.parte("mandibula");
		mand.xRot = info.mandibula;
		mand.zRot = a.mandibulaZ();
		// a mandíbula DESCE junto quando abre (até 1,2 pixel do modelo no agressivo): de frente, os dentes de baixo saem de trás das presas
		// e o queixo cai abaixo delas (a 1ª rodada de 04/12/2026, só com o giro de 0,75 rad, ainda saía parecida de frente)
		float abertura = Math.max(0F, Math.min(1F, (info.mandibula - 0.16F) / (AparenciaDoWither.MANDIBULA_AGRESSIVO - 0.16F)));
		mand.y = this.pecas.padrao("mandibula").y + AparenciaDoWither.QUEDA_DA_MANDIBULA * abertura;

		boolean olhos = this.temOlhos(mob);
		// a conta (a mesma do teste): o antebraço e a lasca do partido são filhos e somem com o de cima, por isso não se somam as peças
		int vertices = a.vertices() - escondidos + (olhos ? AparenciaDoWither.VERTICES_DOS_OLHOS : 0);
		List<String> partes = new ArrayList<>(this.pecas.ligadas());
		partes.removeIf(n -> n.startsWith("braco_inteiro_") || n.startsWith("farrapo_"));
		if (this.pecas.parte("farrapo_d").visible) {
			partes.add("farrapos");
		}
		if (a.capuz() && !capacete) {
			partes.add("capuz_ponta");
		}
		if (a.caida()) {
			partes.add("cabeca_caida");
		}
		if (a.curvado()) {
			partes.add("curvado");
		}
		if (capacete || peitoral) {
			partes.add("armadura:" + (capacete ? "capacete" : "") + (capacete && peitoral ? "+" : "") + (peitoral ? "peitoral" : ""));
		}
		partes.add("braco_da_arma_" + daArma);
		if (a.mandibulaZ() != 0F) {
			partes.add("mandibula_torta");
		}
		if (olhos) {
			partes.add("olhos");
		}
		info.ultimo = new Ultimo(this.getTextureLocation(mob).toString(), variante(mob, a), partes, agressivo ? "agressivo" : "calmo",
				a.cubos(), vertices);

		// (4) o desenho do jogo
		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(mob, yaw, partialTick, pose, buffers, luz);
			MedidorDoDesenho.contarNether(mob.getType(), System.nanoTime() - t0, vertices);
		} else {
			super.render(mob, yaw, partialTick, pose, buffers, luz);
		}
	}

	/** Liga a costela quebrada no lugar sorteado do peito (o lado de fora aponta para fora). */
	private void costela(String nome, int lugar) {
		this.pecas.ligar(nome, true);
		ModelPart p = this.pecas.parte(nome);
		float[] l = AparenciaDoWither.LUGARES_DAS_COSTELAS[lugar];
		p.x = l[0];
		p.y = l[1];
		p.yRot = l[0] > 0 ? 0.35F : -0.35F;
		p.xRot = lugar < 2 ? 0.25F : -0.15F;
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
