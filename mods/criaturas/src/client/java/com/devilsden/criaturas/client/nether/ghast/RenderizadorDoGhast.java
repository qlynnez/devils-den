package com.devilsden.criaturas.client.nether.ghast;

import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.criaturas.client.MedidorDoDesenho;
import com.devilsden.criaturas.client.nether.AparenciaForcada;
import com.devilsden.criaturas.client.nether.EstadoDoDesenho;
import com.devilsden.criaturas.client.nether.PecasLigaveis;
import com.devilsden.criaturas.client.nether.TexturasDoNether;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoGhast;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.GhastModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Ghast;

import org.jetbrains.annotations.Nullable;

/**
 * O DESENHO NOSSO DO GHAST (a retexturização, 03/12/2026; a especificação 06, seção 2.2). O {@code GhastRenderer} do jogo assa a camada do
 * jogo fixa, então o nosso herda do {@code MobRenderer} com o {@code GhastModel} do jogo sobre a NOSSA camada ({@link CamadaDoGhast}): o
 * modelo do jogo continua mexendo os tentáculos. Repete o que o {@code GhastRenderer} faz: a sombra 1,5, o tamanho 4,5 (vezes o do
 * indivíduo, de 0,92 a 1,08: só o desenho) e a textura do "atirando" no {@code isCharging()}.
 * <p>
 * A cada quadro, para cada ghast: (1) a aparência pelo UUID ({@link AparenciaDoGhast}, guardada por entidade); (2) as partes nossas
 * zeradas e as dele ligadas ({@link PecasLigaveis}): as pontas rasgadas, os tumores (a escala e o deslocamento dele) e os ossos; (3) a
 * mandíbula: o repouso entreaberto (0,28 a 0,40 rad) com o respirar, ou aberta 0,8 rad no "atirando", suavizada pelo tempo (τ = 2 tiques, a conta do piglin); (4) o
 * desenho do jogo, medido pelo {@code MedidorDoDesenho} quando ligado. O tipo do desenho é o do {@code GhastModel} do jogo, o
 * {@code entityCutoutNoCull} (o alfa 0/255 recorta os dentes, e o plano aparece dos dois lados).
 */
public class RenderizadorDoGhast extends MobRenderer<Ghast, GhastModel<Ghast>> implements EstadoDoDesenho {
	/** A suavização da mandíbula: τ = 2 tiques (a mesma do piglin). */
	static final float TAU = 2.0F;

	/** O que se guarda de cada ghast (morre junto com a entidade). */
	private static final class Info {
		AparenciaDoGhast aparencia;
		float mandibula = Float.NaN;
		float ultimoT = Float.NaN;
		Ultimo ultimo;
	}

	private final Map<Entity, Info> infos = new WeakHashMap<>();
	private final PecasLigaveis pecas = new PecasLigaveis();

	public RenderizadorDoGhast(EntityRendererProvider.Context ctx) {
		super(ctx, new GhastModel<>(ctx.bakeLayer(CamadaDoGhast.LOCAL)), 1.5F);
		ModelPart raiz = this.getModel().root();
		ModelPart corpo = raiz.getChild("body");
		ModelPart mandibula = corpo.getChild("dd_mandibula");
		this.pecas.registrar("mandibula", mandibula, 24, false);
		this.pecas.registrar("dentes_inf", mandibula.getChild("dd_dentes_inf"), 4, false);
		this.pecas.registrar("dentes_inf2", mandibula.getChild("dd_dentes_inf2"), 4, false);
		this.pecas.registrar("dentes_sup", corpo.getChild("dd_dentes_sup"), 4, false);
		for (int i = 1; i <= 3; i++) {
			this.pecas.registrar("tumor_" + i, corpo.getChild("dd_tumor_" + i), 24, true);
		}
		for (int i = 1; i <= 2; i++) {
			// o feixe: 3 ossos (o pai e as 2 filhas, que ligam e desligam com ele)
			this.pecas.registrar("osso_" + i, corpo.getChild("dd_osso_" + i), 24 * AparenciaDoGhast.OSSOS_POR_FEIXE, true);
		}
		for (int k = 0; k < AparenciaDoGhast.TENTACULOS; k++) {
			this.pecas.registrar("ponta_" + k, raiz.getChild("tentacle" + k).getChild("dd_ponta_rasgada_" + k), 24, true);
		}
	}

	private Info info(Ghast g) {
		Info i = this.infos.get(g);
		if (i == null || i.aparencia == null) {
			i = new Info();
			i.aparencia = AparenciaDoGhast.de(g.getUUID());
			this.infos.put(g, i);
		}
		return i;
	}

	private static int variante(Ghast g, AparenciaDoGhast a) {
		Integer v = AparenciaForcada.variante(g.getType());
		return v != null ? Math.floorMod(v, AparenciaDoGhast.TEXTURAS) : a.textura();
	}

	/** O "atirando": o {@code isCharging()} do jogo, ou a expressão forçada ({@code /ddc tex expressao ghast atirando|calmo}). */
	private static boolean atirando(Ghast g) {
		String f = AparenciaForcada.expressao(g.getType());
		if (f != null) {
			return f.equalsIgnoreCase("atirando");
		}
		return g.isCharging();
	}

	@Override
	public ResourceLocation getTextureLocation(Ghast g) {
		ResourceLocation forcada = AparenciaForcada.textura(g.getType());
		if (forcada != null) {
			return forcada;
		}
		return TexturasDoNether.textura("ghast", variante(g, this.info(g).aparencia), atirando(g) ? "_atirando" : "");
	}

	@Override
	protected void scale(Ghast g, PoseStack pose, float partialTick) {
		float s = this.info(g).aparencia.escalaDoDesenho();
		pose.scale(s, s, s);
	}

	@Override
	public void render(Ghast g, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int luz) {
		Info info = this.info(g);
		AparenciaDoGhast a = info.aparencia;
		// (2) as partes: tudo ao padrão, e liga o deste indivíduo
		this.pecas.zerar();
		for (int k = 0; k < AparenciaDoGhast.TENTACULOS; k++) {
			if (a.ponta(k)) {
				this.pecas.ligar("ponta_" + k, true);
				ModelPart p = this.pecas.parte("ponta_" + k);
				// torta: para um lado nos pares, para o outro nos ímpares, e um pouco para trás
				p.zRot = (k % 2 == 0 ? 1F : -1F) * a.pontaAngulo();
				p.xRot = 0.15F;
			}
		}
		for (int i = 1; i <= 3; i++) {
			if (!a.tumor(i)) {
				continue;
			}
			String n = "tumor_" + i;
			this.pecas.ligar(n, true);
			ModelPart p = this.pecas.parte(n);
			float e = a.escalaDoTumor(i);
			p.xScale = e;
			p.yScale = e;
			p.zScale = e;
			// o deslocamento corre pela face onde o tumor nasce (o flanco: y e z; o alto: x e z; as costas: x e y)
			switch (i) {
				case 1 -> {
					p.y += a.tumorDa();
					p.z += a.tumorDb();
				}
				case 2 -> {
					p.x += a.tumorDa();
					p.z += a.tumorDb();
				}
				default -> {
					p.x += a.tumorDa();
					p.y += a.tumorDb();
				}
			}
		}
		for (int i = 1; i <= 2; i++) {
			this.pecas.ligar("osso_" + i, a.osso(i));
		}

		// (3) a mandíbula, suavizada pelo tempo
		float t = g.tickCount + partialTick;
		boolean atira = atirando(g);
		float alvo = a.mandibula(atira, t);
		if (AparenciaForcada.expressao(g.getType()) != null || Float.isNaN(info.mandibula) || Float.isNaN(info.ultimoT) || t < info.ultimoT) {
			info.mandibula = alvo; // a foto (ou o primeiro quadro): o alvo na hora
		} else {
			float dt = Math.min(20F, t - info.ultimoT);
			float k = 1F - (float) Math.exp(-dt / TAU);
			info.mandibula += (alvo - info.mandibula) * k;
		}
		info.ultimoT = t;
		this.pecas.parte("mandibula").xRot = Math.max(0F, Math.min(0.95F, info.mandibula));

		int vertices = AparenciaDoGhast.VERTICES_DO_JOGO + this.pecas.vertices();
		info.ultimo = new Ultimo(this.getTextureLocation(g).toString(), variante(g, a), a.ligadas(), atira ? "atirando" : "calmo",
				(vertices - AparenciaDoGhast.PLANOS_FIXOS * 4) / 24, vertices);

		// (4) o desenho do jogo
		if (MedidorDoDesenho.ligado()) {
			long t0 = System.nanoTime();
			super.render(g, yaw, partialTick, pose, buffers, luz);
			MedidorDoDesenho.contarNether(g.getType(), System.nanoTime() - t0, vertices);
		} else {
			super.render(g, yaw, partialTick, pose, buffers, luz);
		}
	}

	@Override
	@Nullable
	public Ultimo ultimoDesenho(Entity entidade) {
		Info i = this.infos.get(entidade);
		return i == null ? null : i.ultimo;
	}
}
