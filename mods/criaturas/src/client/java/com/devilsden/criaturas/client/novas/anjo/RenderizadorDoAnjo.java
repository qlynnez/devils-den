package com.devilsden.criaturas.client.novas.anjo;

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
import com.devilsden.criaturas.novas.anjo.AnjoAdormecido;
import com.devilsden.criaturas.novas.anjo.ParametrosDoAnjo;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoAnjo;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoAnjo.Asa;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO DO ANJO ADORMECIDO (as criaturas novas, 04/12/2026; a especificação 08, seções 4.4 e 6.3; a frente {@code novo-anjo}). A cada
 * quadro, para cada anjo: (1) a aparência pelo UUID ({@link AparenciaDoAnjo}, guardada por entidade); (2) as partes zeradas e as dele
 * ligadas ({@link PecasLigaveis}): as asas (a inteira, a quebrada pendurada, o toco), a face (a serena, a rachada, a lisa), o véu, o
 * antebraço quebrado; (3) a POSE:
 * <ul>
 * <li>DORMENTE (de dia): a pose do sono do UUID (as mãos nos olhos, as mãos no peito com a cabeça baixa, os braços caídos com as asas
 * fechadas por cima, um braço estendido para baixo), parada;</li>
 * <li>ACORDADO (à noite): o passo (os pés e a barra da túnica pela fase do andar), os braços que sobem com a proximidade do jogador que
 * olha (caídos a 16 blocos, estendidos a 3) e, abaixo de 2,5, a cabeça que tomba de 25 a 40° e o rosto que RACHA AO MEIO (as metades da
 * face se afastam e mostram a fenda);</li>
 * <li>CONGELADO (o olhar, vindo do servidor): a fase, a amplitude, os braços e a fenda ficam PRESOS no valor do quadro em que o sinal
 * chegou: a perna fica no ar, no meio do passo. Cada vez que o jogador vira, o anjo está mais perto e com os braços mais altos; a pose só
 * muda descongelada.</li>
 * </ul>
 * (4) o desenho do jogo, medido pelo {@code MedidorDoDesenho} quando ligado. A expressão forçada das fotos ({@code /ddc tex expressao anjo
 * sono|noite|passo|golpe|livre}) manda antes do estado. O corte de longe (6.3) não entrou: o anjo fica em 300 a 340 vértices, abaixo da
 * régua de 430.
 */
public class RenderizadorDoAnjo extends MobRenderer<AnjoAdormecido, ModeloDoAnjo> implements EstadoDoDesenho {
	/** A escala que leva os 36 pixels do modelo aos ~2,1 blocos da caixa. */
	static final float ESCALA = 0.93F;
	/** A frequência do passo (a do {@code HumanoidModel}). */
	static final float PASSO = 0.6662F;

	/** O que se guarda de cada anjo (morre junto com a entidade): a aparência e a pose presa. */
	private static final class Info {
		AparenciaDoAnjo aparencia;
		boolean iniciado;
		float fase;
		float amplitude;
		float bracos;
		float fenda;
		Ultimo ultimo;
	}

	private final Map<Entity, Info> infos = new WeakHashMap<>();
	private final PecasLigaveis pecas = new PecasLigaveis();
	private final ModelPart raiz;
	private final ModelPart corpo;
	private final ModelPart cabeca;
	private final ModelPart tunicaInf;

	public RenderizadorDoAnjo(EntityRendererProvider.Context ctx) {
		super(ctx, new ModeloDoAnjo(ctx.bakeLayer(CamadaDoAnjo.LOCAL)), 0.45F);
		this.raiz = this.getModel().root();
		this.corpo = this.raiz.getChild("corpo");
		this.cabeca = this.corpo.getChild("cabeca");
		this.tunicaInf = this.raiz.getChild("tunica_inf");
		this.pecas.registrar("tunica_inf", this.tunicaInf, 24, false);
		this.pecas.registrar("pe_e", this.raiz.getChild("pe_e"), 24, false);
		this.pecas.registrar("pe_d", this.raiz.getChild("pe_d"), 24, false);
		this.pecas.registrar("corpo", this.corpo, 0, false);
		this.pecas.registrar("tunica_sup", this.corpo.getChild("tunica_sup"), 24, false);
		this.pecas.registrar("torso", this.corpo.getChild("torso"), 24, false);
		this.pecas.registrar("cabeca", this.cabeca, 24, false);
		this.pecas.registrar("veu", this.cabeca.getChild("veu"), 24, true);
		this.pecas.registrar("fenda", this.cabeca.getChild("fenda"), 4, true);
		for (String r : CamadaDoAnjo.ROSTOS) {
			this.pecas.registrar("face_" + r + "_e", this.cabeca.getChild("face_" + r + "_e"), 4, true);
			this.pecas.registrar("face_" + r + "_d", this.cabeca.getChild("face_" + r + "_d"), 4, true);
		}
		for (String l : new String[] {"e", "d"}) {
			ModelPart braco = this.corpo.getChild("braco_" + l);
			this.pecas.registrar("braco_" + l, braco, 24, false);
			this.pecas.registrar("antebraco_" + l, braco.getChild("antebraco_" + l), 24, true);
			this.pecas.registrar("toco_antebraco_" + l, braco.getChild("toco_antebraco_" + l), 24, true);
			ModelPart asa = this.corpo.getChild("asa_" + l);
			this.pecas.registrar("asa_" + l, asa, 0, false);
			this.pecas.registrar("osso_" + l, asa.getChild("osso_" + l), 24, true);
			this.pecas.registrar("toco_asa_" + l, asa.getChild("toco_asa_" + l), 24, true);
			this.pecas.registrar("pena_1_" + l, asa.getChild("pena_1_" + l), 4, true);
			this.pecas.registrar("pena_2_" + l, asa.getChild("pena_2_" + l), 4, true);
			this.pecas.registrar("pena_quebrada_" + l, asa.getChild("pena_quebrada_" + l), 4, true);
		}
	}

	private Info info(AnjoAdormecido mob) {
		Info i = this.infos.get(mob);
		if (i == null || i.aparencia == null) {
			i = new Info();
			i.aparencia = AparenciaDoAnjo.de(mob.getUUID());
			this.infos.put(mob, i);
		}
		return i;
	}

	private static int variante(AnjoAdormecido mob, AparenciaDoAnjo a) {
		Integer v = AparenciaForcada.variante(mob.getType());
		return v != null ? Math.floorMod(v, AparenciaDoAnjo.TEXTURAS) : a.textura();
	}

	@Override
	public ResourceLocation getTextureLocation(AnjoAdormecido mob) {
		ResourceLocation forcada = AparenciaForcada.textura(mob.getType());
		if (forcada != null) {
			return forcada;
		}
		return TexturasDoNether.textura("anjo", variante(mob, this.info(mob).aparencia));
	}

	@Override
	protected void scale(AnjoAdormecido mob, PoseStack pose, float partialTick) {
		float s = ESCALA * this.info(mob).aparencia.tamanho();
		pose.scale(s, s, s);
	}

	/** A distância da câmera (o jogador que olha) ao anjo. */
	private static double distanciaDaCamera(AnjoAdormecido mob, float partialTick) {
		Entity c = Minecraft.getInstance().getCameraEntity();
		if (c == null) {
			return 64.0;
		}
		return Math.sqrt(c.getEyePosition(partialTick).distanceToSqr(mob.getPosition(partialTick).add(0.0, 1.6, 0.0)));
	}

	@Override
	public void render(AnjoAdormecido mob, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int luz) {
		Info info = this.info(mob);
		AparenciaDoAnjo a = info.aparencia;
		this.pecas.zerar();
		String forcada = AparenciaForcada.expressao(mob.getType());
		if ("livre".equals(forcada)) {
			forcada = null;
		}
		boolean dormente = forcada != null ? "sono".equals(forcada) : mob.estado() == AnjoAdormecido.Estado.DORMENTE;
		boolean congelado = forcada == null && mob.congelado();
		String nomeDaPose;
		if (dormente) {
			info.iniciado = false;
			nomeDaPose = "sono:" + a.sono().name().toLowerCase(Locale.ROOT);
			this.poseDoSono(a);
		} else {
			if (!congelado || !info.iniciado) {
				double d = distanciaDaCamera(mob, partialTick);
				info.fase = mob.walkAnimation.position(partialTick);
				info.amplitude = Math.min(1.0F, mob.walkAnimation.speed(partialTick));
				info.bracos = (float) Mth.clamp((ParametrosDoAnjo.BRACOS_LONGE - d) / (ParametrosDoAnjo.BRACOS_LONGE
						- ParametrosDoAnjo.BRACOS_PERTO), 0.0, 1.0);
				info.fenda = d < ParametrosDoAnjo.FENDA_ATE ? 1.0F : 0.0F;
				if ("passo".equals(forcada)) {
					info.fase = (float) (Math.PI / 2.0) / PASSO;
					info.amplitude = 1.0F;
				} else if ("golpe".equals(forcada)) {
					info.fenda = 1.0F;
					info.bracos = 1.0F;
					info.amplitude = 0.0F;
				} else if ("noite".equals(forcada)) {
					info.amplitude = 0.0F;
				}
				info.iniciado = true;
			}
			nomeDaPose = info.fenda > 0.5F ? "golpe" : "noite";
			this.poseDaNoite(a, info);
		}
		this.partes(a, info.fenda > 0.5F && !dormente);
		this.tunicaInf.yScale = CamadaDoAnjo.BARRA_ATE_O_CHAO;

		int vertices = this.pecas.vertices();
		List<String> partes = new ArrayList<>(a.ligadas());
		partes.add(String.format(Locale.ROOT, "fase=%.3f", info.fase));
		partes.add(String.format(Locale.ROOT, "bracos=%.2f", info.bracos));
		if (!dormente && info.fenda > 0.5F) {
			partes.add("fenda_aberta");
		}
		info.ultimo = new Ultimo(this.getTextureLocation(mob).toString(), variante(mob, a), partes, nomeDaPose + (congelado ? "/congelado" : ""),
				a.cubos(), vertices);

		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(mob, yaw, partialTick, pose, buffers, luz);
			MedidorDoDesenho.contarNether(mob.getType(), System.nanoTime() - t0, vertices);
		} else {
			super.render(mob, yaw, partialTick, pose, buffers, luz);
		}
	}

	/** As partes ligadas deste indivíduo: as asas, a face (e a fenda aberta), o véu, o antebraço. */
	private void partes(AparenciaDoAnjo a, boolean fendaAberta) {
		String rosto = CamadaDoAnjo.ROSTOS[a.rosto().ordinal()];
		this.pecas.ligar("face_" + rosto + "_e", true);
		this.pecas.ligar("face_" + rosto + "_d", true);
		// a fenda só com o rosto aberto: fechado, o plano de dentro ficaria atrás das metades o tempo todo (o z-fighting de longe)
		this.pecas.ligar("fenda", fendaAberta);
		if (fendaAberta) {
			this.pecas.parte("face_" + rosto + "_e").x += CamadaDoAnjo.FENDA;
			this.pecas.parte("face_" + rosto + "_d").x -= CamadaDoAnjo.FENDA;
		}
		this.pecas.ligar("veu", a.veu());
		for (boolean esq : new boolean[] {true, false}) {
			String l = esq ? "e" : "d";
			boolean quebrado = a.antebracoQuebrado(esq);
			this.pecas.ligar("antebraco_" + l, !quebrado);
			this.pecas.ligar("toco_antebraco_" + l, quebrado);
			Asa asa = a.asa(esq);
			this.pecas.ligar("osso_" + l, asa != Asa.TOCO);
			this.pecas.ligar("pena_1_" + l, asa == Asa.INTEIRA);
			this.pecas.ligar("pena_2_" + l, asa == Asa.INTEIRA);
			this.pecas.ligar("pena_quebrada_" + l, asa == Asa.QUEBRADA);
			this.pecas.ligar("toco_asa_" + l, asa == Asa.TOCO);
			if (asa == Asa.QUEBRADA) {
				// a asa partida pende para baixo e para fora, o osso mais curto
				ModelPart p = this.pecas.parte("asa_" + l);
				float fora = esq ? 1.0F : -1.0F;
				p.zRot = 2.45F * fora;
				p.yRot = -0.35F * fora;
				p.xRot = 0.25F;
				this.pecas.parte("osso_" + l).yScale = 0.6F;
			}
		}
	}

	/** Um braço: o giro do braço e o do antebraço (o lado esquerdo; o direito espelha o y e o z). */
	private void braco(String l, float bx, float by, float bz, float ax) {
		float fora = l.equals("e") ? 1.0F : -1.0F;
		ModelPart b = this.pecas.parte("braco_" + l);
		b.xRot = bx;
		b.yRot = by * fora;
		b.zRot = bz * fora;
		this.pecas.parte("antebraco_" + l).xRot = ax;
		this.pecas.parte("toco_antebraco_" + l).xRot = ax;
	}

	/** A asa de um lado no giro dado (o lado esquerdo; o direito espelha o y e o z). */
	private void asa(String l, float x, float y, float z) {
		float fora = l.equals("e") ? 1.0F : -1.0F;
		ModelPart p = this.pecas.parte("asa_" + l);
		p.xRot = x;
		p.yRot = y * fora;
		p.zRot = z * fora;
	}

	/** A pose do sono (o dormente), pelo UUID. Os ângulos das mãos saíram da conta da posição da mão (a cinemática do braço). */
	private void poseDoSono(AparenciaDoAnjo a) {
		this.cabeca.zRot = a.cabecaZ();
		this.asa("e", 0.1F, -0.6F, 0.3F);
		this.asa("d", 0.1F, -0.6F, 0.3F);
		switch (a.sono()) {
			case MAOS_NOS_OLHOS -> {
				// as palmas na frente dos olhos
				this.braco("e", -1.55F, 0.0F, -0.65F, -1.6F);
				this.braco("d", -1.55F, 0.0F, -0.65F, -1.6F);
				this.cabeca.xRot = 0.15F;
			}
			case MAOS_NO_PEITO -> {
				// as mãos juntas no peito, a cabeça baixa
				this.braco("e", 0.2F, 1.0F, 0.0F, -1.9F);
				this.braco("d", 0.2F, 1.0F, 0.0F, -1.9F);
				this.cabeca.xRot = 0.5F;
			}
			case BRACOS_CAIDOS -> {
				// os braços caídos e as asas fechadas por cima, como um manto
				this.braco("e", 0.05F, 0.0F, 0.06F, 0.0F);
				this.braco("d", 0.05F, 0.0F, 0.06F, 0.0F);
				this.asa("e", 0.2F, 1.15F, 0.12F);
				this.asa("d", 0.2F, 1.15F, 0.12F);
				this.cabeca.xRot = 0.25F;
			}
			case BRACO_ESTENDIDO -> {
				// um braço estendido para baixo e para a frente, a palma aberta; o outro caído
				String est = a.estendidoAEsquerda() ? "e" : "d";
				String out = a.estendidoAEsquerda() ? "d" : "e";
				this.braco(est, -0.6F, 0.0F, 0.1F, -0.15F);
				this.braco(out, 0.05F, 0.0F, 0.06F, 0.0F);
				this.cabeca.xRot = 0.35F;
				this.cabeca.yRot = a.estendidoAEsquerda() ? 0.25F : -0.25F;
			}
		}
	}

	/** A pose da noite: o passo pela fase guardada, os braços pela proximidade guardada, a cabeça que tomba na fenda. */
	private void poseDaNoite(AparenciaDoAnjo a, Info i) {
		float s = Mth.sin(i.fase * PASSO);
		float c = Mth.cos(i.fase * PASSO);
		float amp = i.amplitude;
		ModelPart peE = this.pecas.parte("pe_e");
		ModelPart peD = this.pecas.parte("pe_d");
		peE.z += -c * 1.6F * amp;
		peE.y += -Math.max(0.0F, s) * 1.4F * amp;
		peD.z += c * 1.6F * amp;
		peD.y += -Math.max(0.0F, -s) * 1.4F * amp;
		this.tunicaInf.xRot = s * 0.06F * amp;
		this.tunicaInf.zRot = c * 0.03F * amp;
		this.corpo.y -= Math.abs(s) * 0.35F * amp;
		this.corpo.zRot = c * 0.025F * amp;
		// os braços: caídos longe, estendidos para o jogador perto
		float p = i.bracos;
		float bx = Mth.lerp(p, -0.12F, -1.45F);
		this.braco("e", bx - s * 0.08F * amp, 0.0F, Mth.lerp(p, 0.08F, -0.05F), Mth.lerp(p, -0.15F, -0.1F));
		this.braco("d", bx + s * 0.08F * amp, 0.0F, Mth.lerp(p, 0.08F, -0.05F), Mth.lerp(p, -0.15F, -0.1F));
		// as asas abertas, mais altas perto
		this.asa("e", 0.15F, -0.25F, 0.45F + 0.35F * p);
		this.asa("d", 0.15F, -0.25F, 0.45F + 0.35F * p);
		this.cabeca.zRot = a.cabecaZ();
		if (i.fenda > 0.5F) {
			// a cabeça tomba de 25 a 40° para o lado da inclinação dela (0,44 a 0,70 rad)
			float tomba = 0.44F + 0.26F * Math.min(1.0F, Math.abs(a.cabecaZ()) / AparenciaDoAnjo.CABECA_MAX);
			this.cabeca.zRot = a.cabecaZ() >= 0.0F ? tomba : -tomba;
			this.cabeca.xRot = 0.2F;
		}
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
