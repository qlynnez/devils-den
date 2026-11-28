package com.devilsden.criaturas.client;

import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.client.som.SonsDoSusto;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.goals.caca.CenaDoSusto;
import com.devilsden.criaturas.goals.caca.RedeDoSusto;
import com.devilsden.criaturas.noite.ParametrosDoSusto;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector4f;

/**
 * A CENA DO SUSTO NA TELA DA VÍTIMA (a J3, 26/11/2026; a D5 (a) do escopo: o susto no mundo, sem imagem 2D; o pedido da J3, item 9). O
 * servidor manda o pacote {@code devilsden_criaturas:susto} só a ela ({@link RedeDoSusto}); aqui:
 * <ul>
 * <li><b>o aviso:</b> a respiração dela no ouvido ({@link SonsDoSusto#respiracao}); o vento já morreu pelo Medo 1,0 do diretor;</li>
 * <li><b>a cena:</b> a câmera é puxada para o rosto dela em ~0,15 s (o giro e a inclinação do jogador a cada quadro, no começo do desenho do
 * mundo; DE BAIXO e DO ALTO começam inclinados e acabam no rosto), a 1ª pessoa é forçada (e devolvida no fim), a tela aberta fecha e os
 * passos param; só ela se acende no desenho ({@link #luzNoDesenho}, lido pelo {@link DesenhistaDaCriatura}); a tela treme (o
 * {@code screenEffectScale} do jogo: 0 desliga); o clarão curto só sem o "ocultar os clarões" ({@code hideLightningFlash}, que também faz a
 * luz nela subir devagar); e a vinheta fecha no preto pelas bordas, pelo HUD, até a tela de morte; o impacto grave e o chiado no ouvido;</li>
 * <li><b>o fim:</b> o pacote do FIM (ela não matou), ela fora da caça no cliente (o fogo), a tela de morte (o preto se desfaz atrás dela),
 * nenhuma morte em {@link ParametrosDoSusto#SEM_MORTE} tiques depois do susto (o modo de medida, o totem) ou o teto da cena: a vinheta se
 * desfaz, a câmera e os passos voltam.</li>
 * </ul>
 * O F1 esconde o que o HUD desenha (a vinheta e o clarão); a câmera, a luz nela e o som ficam. Com o mod do dev (o jogo de teste), a linha
 * {@code [susto] ...} no log (a prova da rodada).
 * <p>
 * A revisão independente (28/11/2026): o FIM e o AVISO valem só para a criatura do recado (o FIM de outra não desfaz a cena nem cala a
 * respiração desta; o AVISO de outra, com uma cena correndo, não toca por cima); o mouse não gira a câmera na cena (o
 * {@code MouseDoSustoMixin}); a mira tem a guarda das gigantes ({@link ParametrosDoSusto#mira}); a tela de contêiner fecha pelo jogo (o
 * pacote ao servidor); sair do mundo no meio devolve a câmera.
 */
public final class SustoNaTela {
	/** O jogo de teste (o mod do dev): o log da cena. */
	static final boolean LOG = FabricLoader.getInstance().isModLoaded("devilsden_dev");
	/** O clarão: a opacidade de partida e os tiques. PROPOSTA. */
	static final float CLARAO = 0.18F;
	static final int CLARAO_TIQUES = 3;
	/** A luz nela sobe em tantos tiques (o estalo) ou, com o "ocultar os clarões", devagar. */
	static final int LUZ_SOBE = 1;
	static final int LUZ_SOBE_DEVAGAR = 8;
	/** O desfazer da vinheta (o fim sem morte) e do preto atrás da tela de morte, em tiques. */
	static final int DESFAZ = 12;
	static final int DESFAZ_NA_MORTE = 20;
	/** As faixas da vinheta (do mais escuro, na borda, ao mais claro, por dentro). */
	static final int FAIXAS = 12;
	/** A altura da cabeça dela, em frações da caixa de quem rasteja (a mira da câmera). PROPOSTA. */
	static final double ALTURA_DO_ROSTO = 0.7;

	/** A cena de agora (null: nenhuma). */
	@Nullable
	private static Cena cena;
	/** A respiração do aviso (o FIM a para) e a criatura dela (só o FIM dela a para). */
	@Nullable
	private static SoundInstance respiracao;
	private static int respiracaoDe = -1;
	/** O relógio do cliente (os tiques desde o começo, contados no fim de cada tique). */
	private static long tiques;
	/** A luz do desenho dela neste quadro (−1: nenhuma) e a fração da cena (0 a 1: o emissivo da {@link CamadaDoSusto}). */
	private static int luzAgora = -1;
	private static float fracaoAgora;
	private static int criaturaDaLuz = -1;

	/** O que a cena guarda. */
	private static final class Cena {
		final int criatura;
		final CenaDoSusto x;
		final long comeco;
		final float yaw0;
		final float pitch0;
		final float fase1;
		final float fase2;
		@Nullable
		CameraType cameraAntes;
		@Nullable
		Input entradaAntes;
		/** O tique em que a vinheta começou a se desfazer (−1: não começou); com a morte, o preto se desfaz atrás da tela. */
		long desfazDesde = -1;
		boolean naMorte;
		boolean devolvida;
		/** A medida da mira (o log da rodada): a cabeça à frente do olho, no rumo dela (de, até), os quadros e os com a guarda; a escala. */
		double frenteMin = Double.MAX_VALUE;
		double frenteMax = -Double.MAX_VALUE;
		int quadros;
		int guardados;
		float escala;

		Cena(int criatura, CenaDoSusto x, long comeco, float yaw0, float pitch0) {
			this.criatura = criatura;
			this.x = x;
			this.comeco = comeco;
			this.yaw0 = yaw0;
			this.pitch0 = pitch0;
			this.fase1 = (float) ((x.semente() >>> 8 & 0xFFFF) / 65536.0 * Math.PI * 2.0);
			this.fase2 = (float) ((x.semente() >>> 24 & 0xFFFF) / 65536.0 * Math.PI * 2.0);
		}

		/** Os tiques desde o começo do susto, com a fração do quadro. */
		float t(float parcial) {
			return tiques - this.comeco + parcial;
		}
	}

	/** Os passos parados durante a cena (o roteiro de teste e o teclado voltam no fim). */
	private static final class EntradaParada extends Input {
		@Override
		public void tick(boolean devagar, float fator) {
			this.leftImpulse = 0.0F;
			this.forwardImpulse = 0.0F;
			this.up = false;
			this.down = false;
			this.left = false;
			this.right = false;
			this.jumping = false;
			this.shiftKeyDown = false;
		}
	}

	private SustoNaTela() {
	}

	/** O receptor do pacote, o tique, a câmera a cada quadro e o HUD ({@code DevilsDenCriaturasClient}). */
	public static void iniciar() {
		ClientPlayNetworking.registerGlobalReceiver(RedeDoSusto.CANAL, (cliente, conexao, dados, resposta) -> {
			RedeDoSusto.Recado r = RedeDoSusto.ler(dados);
			cliente.execute(() -> receber(cliente, r));
		});
		ClientTickEvents.END_CLIENT_TICK.register(SustoNaTela::tique);
		WorldRenderEvents.START.register(contexto -> quadro(Minecraft.getInstance(), contexto.tickDelta()));
		HudRenderCallback.EVENT.register(SustoNaTela::hud);
	}

	// ---------------------------------------------------------------- os recados

	static void receber(Minecraft mc, RedeDoSusto.Recado r) {
		if (mc.player == null || mc.level == null) {
			return;
		}
		Entity e = mc.level.getEntity(r.criatura());
		CriaturaDoVirus c = e instanceof CriaturaDoVirus cv ? cv : null;
		CenaDoSusto x = CenaDoSusto.de(r.semente(), c != null && c.genoma().escalador()).comLado(CenaDoSusto.Lado.de(r.lado()));
		switch (r.tipo()) {
			case RedeDoSusto.AVISO -> {
				Cena s = cena;
				if (s != null && s.desfazDesde < 0 && s.criatura != r.criatura()) {
					// a cena de outra criatura correndo: o aviso desta não toca por cima
					log("o aviso da criatura %d, ignorado: a cena da %d corre", r.criatura(), s.criatura);
					return;
				}
				SonsDoSusto.parar(respiracao);
				respiracao = c == null ? null : SonsDoSusto.respiracao(c, x);
				respiracaoDe = respiracao == null ? -1 : r.criatura();
				log("o aviso: %d tiques, a criatura %s", r.tiques(), c == null ? "fora do cliente" : "a " + String.format(Locale.ROOT, "%.1f blocos",
						c.distanceTo(mc.player)));
			}
			case RedeDoSusto.CENA -> comecar(mc, c, r.criatura(), x);
			case RedeDoSusto.FIM -> {
				// o FIM vale só para a criatura do recado: o de outra não desfaz a cena nem cala a respiração desta
				if (respiracaoDe == r.criatura()) {
					SonsDoSusto.parar(respiracao);
					respiracao = null;
					respiracaoDe = -1;
				}
				Cena s = cena;
				if (s != null && s.criatura == r.criatura() && s.desfazDesde < 0) {
					s.desfazDesde = tiques;
					devolver(mc, s);
					log("o fim: ela não matou");
				} else {
					log("o fim da criatura %d: nenhuma cena dela", r.criatura());
				}
			}
			default -> {
			}
		}
	}

	private static void comecar(Minecraft mc, @Nullable CriaturaDoVirus c, int id, CenaDoSusto x) {
		LocalPlayer p = mc.player;
		Cena velha = cena;
		if (velha != null) {
			devolver(mc, velha);
		}
		Cena s = new Cena(id, x, tiques, p.getYRot(), p.getXRot());
		s.escala = c == null ? 0.0F : c.genoma().escala();
		// a 1ª pessoa forçada (devolvida no fim), a tela aberta fechada, os passos parados
		s.cameraAntes = mc.options.getCameraType();
		if (!s.cameraAntes.isFirstPerson()) {
			mc.options.setCameraType(CameraType.FIRST_PERSON);
		}
		if (mc.screen instanceof AbstractContainerScreen<?>) {
			// o contêiner (o móvel do loot, o inventário): fecha pelo jogo, com o pacote ao servidor (o LocalPlayer.closeContainer)
			p.closeContainer();
		} else if (mc.screen != null && !(mc.screen instanceof DeathScreen)) {
			mc.setScreen(null);
		}
		s.entradaAntes = p.input;
		p.input = new EntradaParada();
		cena = s;
		SonsDoSusto.impactoEChiado(x);
		log("a cena: o lado %s, %d tiques, o puxão %d, o tremor %.1f, a vinheta desde %.2f; a criatura %s", x.lado(), x.susto(), x.puxao(), x.tremor(),
				x.vinhetaDesde(), c == null ? "fora do cliente" : String.format(Locale.ROOT, "a %.1f blocos", c.distanceTo(p)));
	}

	/** Devolve a câmera e os passos (uma vez só). */
	private static void devolver(Minecraft mc, Cena s) {
		if (s.devolvida) {
			return;
		}
		s.devolvida = true;
		if (s.cameraAntes != null && mc.options.getCameraType() != s.cameraAntes) {
			mc.options.setCameraType(s.cameraAntes);
		}
		LocalPlayer p = mc.player;
		if (p != null && p.input instanceof EntradaParada) {
			p.input = s.entradaAntes != null ? s.entradaAntes : new Input();
		}
	}

	// ---------------------------------------------------------------- o tique

	static void tique(Minecraft mc) {
		tiques++;
		if (mc.level == null) {
			// fora do mundo: o motor de som já parou tudo
			respiracao = null;
			respiracaoDe = -1;
		}
		Cena s = cena;
		if (s == null) {
			return;
		}
		if (mc.player == null || mc.level == null) {
			// saiu do mundo no meio da cena (o "salvar e sair", a conexão que cai): a câmera volta (o devolver trata o jogador nulo)
			devolver(mc, s);
			medida(s);
			cena = null;
			luzAgora = -1;
			return;
		}
		float t = s.t(0.0F);
		boolean morte = mc.screen instanceof DeathScreen || mc.player.isDeadOrDying();
		if (morte && !s.naMorte) {
			// a tela de morte: o preto se desfaz atrás dela (ela ainda está ali, até se enterrar)
			s.naMorte = true;
			s.desfazDesde = tiques;
			devolver(mc, s);
			log("a tela de morte, %.0f tiques depois do começo", t);
		}
		if (s.desfazDesde < 0) {
			Entity e = mc.level.getEntity(s.criatura);
			boolean fora = !(e instanceof CriaturaDoVirus c) || c.isRemoved() || c.fase() != Fase.CACA;
			if (fora && t > 1.0F) {
				// o fogo nela (o atordoar), o enterrar: a cena se desfaz
				s.desfazDesde = tiques;
				devolver(mc, s);
				log("ela saiu da caça no cliente: a cena se desfaz");
			} else if (t > s.x.susto() + ParametrosDoSusto.SEM_MORTE) {
				// sem a morte (o modo de medida, o totem)
				s.desfazDesde = tiques;
				devolver(mc, s);
				log("nenhuma morte em %d tiques: a cena se desfaz", ParametrosDoSusto.SEM_MORTE);
			}
		}
		long desfazendo = s.desfazDesde < 0 ? -1 : tiques - s.desfazDesde;
		if (t > ParametrosDoSusto.CENA_TETO || desfazendo > (s.naMorte ? DESFAZ_NA_MORTE : DESFAZ)) {
			devolver(mc, s);
			medida(s);
			cena = null;
			luzAgora = -1;
		}
	}

	/** A medida da mira no log da rodada (o mod do dev): a cabeça à frente do olho, no rumo dela, e os quadros com a guarda. */
	private static void medida(Cena s) {
		if (s.quadros > 0) {
			log("a mira: a cabeça de %.2f a %.2f blocos à frente do olho (no rumo dela), a guarda em %d de %d quadros; a escala %.3f", s.frenteMin,
					s.frenteMax, s.guardados, s.quadros, s.escala);
		}
	}

	/** A cena segura a câmera (o mouse não gira: o {@code MouseDoSustoMixin}): do começo até o devolver. */
	public static boolean prendeACamera() {
		Cena s = cena;
		return s != null && s.desfazDesde < 0 && !s.naMorte;
	}

	// ---------------------------------------------------------------- a câmera, a cada quadro

	static void quadro(Minecraft mc, float parcial) {
		Cena s = cena;
		LocalPlayer p = mc.player;
		if (s == null || p == null || mc.level == null) {
			luzAgora = -1;
			return;
		}
		float t = s.t(parcial);
		CenaDoSusto x = s.x;
		// a luz nela: sobe no estalo (ou devagar, com o "ocultar os clarões") e cai no desfazer
		boolean devagar = mc.options.hideLightningFlash().get();
		float sobe = Mth.clamp(t / (devagar ? LUZ_SOBE_DEVAGAR : LUZ_SOBE), 0.0F, 1.0F);
		float cai = s.desfazDesde < 0 ? 1.0F : 1.0F - Mth.clamp((tiques - s.desfazDesde + parcial) / DESFAZ, 0.0F, 1.0F);
		fracaoAgora = sobe * cai;
		luzAgora = Math.round(ParametrosDoSusto.LUZ_NO_DESENHO * fracaoAgora);
		criaturaDaLuz = s.criatura;
		if (s.desfazDesde >= 0 || s.naMorte) {
			return;
		}
		Entity e = mc.level.getEntity(s.criatura);
		if (!(e instanceof CriaturaDoVirus c)) {
			return;
		}
		// o rosto dela: a CABEÇA QUE SE VÊ, onde a ação a puser (o meio dos cubos da cabeça e da mandíbula no quadro desenhado por último). A
		// caixa não serve: a ação do 108 é o grito, sobre o rastejar, e a caixa de pé (a marca DE_PE) fica acima do que se vê (a 1ª rodada
		// j3-susto, 27/11/2026: a câmera passava por cima dela); nem a frente do corpo (a 3ª: o pico mostrava as costas e os espinhos)
		Vec3 olho = p.getEyePosition(parcial);
		Vec3 rosto = cabeca(c, parcial);
		if (rosto == null) {
			Vec3 pes = c.getPosition(parcial);
			double hx = olho.x - pes.x;
			double hz = olho.z - pes.z;
			double hd = Math.sqrt(hx * hx + hz * hz);
			double frente = hd > 1.0E-4 ? c.genoma().largura() * 0.5 / hd : 0.0;
			rosto = new Vec3(pes.x + hx * frente, pes.y + c.genoma().altura(false) * ALTURA_DO_ROSTO, pes.z + hz * frente);
		}
		// a mira, com a guarda das gigantes (a cabeça debaixo do olho ou além dele: o giro no rumo dela, a inclinação até 75°)
		Vec3 corpo = c.getPosition(parcial);
		float[] mira = ParametrosDoSusto.mira(olho.x, olho.y, olho.z, rosto.x, rosto.y, rosto.z, corpo.x, corpo.z);
		float yawAlvo = mira[0];
		float pitchAlvo = mira[1];
		double frente = ParametrosDoSusto.cabecaAFrente(olho.x, olho.z, rosto.x, rosto.z, corpo.x, corpo.z);
		if (!Double.isNaN(frente)) {
			s.frenteMin = Math.min(s.frenteMin, frente);
			s.frenteMax = Math.max(s.frenteMax, frente);
			s.quadros++;
			if (frente < ParametrosDoSusto.MIRA_FRENTE) {
				s.guardados++;
			}
		}
		// o puxão: de onde ele olhava ao rosto dela, em 2 a 4 tiques (a saída suave); a inclinação do lado cai até o rosto
		float k = Mth.clamp(t / Math.max(1, x.puxao()), 0.0F, 1.0F);
		k = 1.0F - (1.0F - k) * (1.0F - k) * (1.0F - k);
		float inclina = x.inclinacao() * (1.0F - Mth.clamp(t / (x.puxao() + x.susto() * 0.5F), 0.0F, 1.0F));
		float yaw = s.yaw0 + Mth.wrapDegrees(yawAlvo - s.yaw0) * k;
		float pitch = Mth.lerp(k, s.pitch0, pitchAlvo + inclina);
		// o tremor: cresce no susto, pela escala dos efeitos de distorção do jogo (0 desliga)
		double escala = mc.options.screenEffectScale().get();
		if (escala > 0.0) {
			float cresce = 0.3F + 0.7F * Mth.clamp(t / Math.max(1, x.susto()), 0.0F, 1.0F);
			float a = (float) (x.tremor() * escala * cresce);
			float seg = t / 20.0F;
			yaw += a * (Mth.sin(seg * 71.0F + s.fase1) + 0.6F * Mth.sin(seg * 107.0F + s.fase2)) / 1.6F;
			pitch += a * (Mth.sin(seg * 83.0F + s.fase2) + 0.6F * Mth.sin(seg * 131.0F + s.fase1)) / 1.6F;
		}
		pitch = Mth.clamp(pitch, -90.0F, 90.0F);
		p.setYRot(yaw);
		p.setXRot(pitch);
		p.yRotO = yaw;
		p.xRotO = pitch;
	}

	/**
	 * A CABEÇA QUE SE VÊ, no mundo: o meio dos cubos da cabeça e da mandíbula da árvore dela, pelas mesmas contas do desenho (o
	 * {@code LivingEntityRenderer}: o giro do corpo, o {@code scale(-1, -1, 1)}, a escala do {@link DesenhistaDaCriatura} e o translate de
	 * 1,501; e cada osso pelo {@code ModelPart.visit}), com a pose do quadro desenhado por último (a ação de agora: o grito). Null sem a árvore
	 * ou sem a cabeça.
	 */
	@Nullable
	static Vec3 cabeca(CriaturaDoVirus c, float parcial) {
		ArvoreDaCriatura arvore = CacheDeArvores.de(c);
		if (arvore == null || arvore.topo == null) {
			return null;
		}
		PoseStack ps = new PoseStack();
		ps.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(parcial, c.yBodyRotO, c.yBodyRot)));
		ps.scale(-1.0F, -1.0F, 1.0F);
		float e = DesenhistaDaCriatura.ESCALA * c.genoma().escala();
		ps.scale(e, e, e);
		ps.translate(0.0F, -1.501F, 0.0F);
		double[] soma = new double[4];
		arvore.topo.visit(ps, (pose, caminho, i, cubo) -> {
			String osso = caminho.substring(caminho.lastIndexOf('/') + 1);
			if (osso.startsWith(Ossos.CABECA) || osso.startsWith(Ossos.MANDIBULA)) {
				Vector4f v = new Vector4f((cubo.minX + cubo.maxX) / 32.0F, (cubo.minY + cubo.maxY) / 32.0F, (cubo.minZ + cubo.maxZ) / 32.0F, 1.0F);
				v.mul(pose.pose());
				soma[0] += v.x();
				soma[1] += v.y();
				soma[2] += v.z();
				soma[3] += 1.0;
			}
		});
		if (soma[3] < 1.0) {
			return null;
		}
		return c.getPosition(parcial).add(soma[0] / soma[3], soma[1] / soma[3], soma[2] / soma[3]);
	}

	/**
	 * A luz de bloco do desenho da criatura nesta cena (o {@link DesenhistaDaCriatura#getBlockLightLevel}): a de agora, ou −1 (nenhuma cena com
	 * ela). Só ela se acende; nada no mundo.
	 */
	public static int luzNoDesenho(CriaturaDoVirus c) {
		return c.getId() == criaturaDaLuz && cena != null ? luzAgora : -1;
	}

	/** A fração da cena para o emissivo dela (a {@link CamadaDoSusto}): 0 fora da cena ou em outra criatura. */
	public static float fracaoNoDesenho(CriaturaDoVirus c) {
		return c.getId() == criaturaDaLuz && cena != null && luzAgora >= 0 ? fracaoAgora : 0.0F;
	}

	// ---------------------------------------------------------------- o HUD: o clarão e a vinheta

	static void hud(GuiGraphics g, float parcial) {
		Cena s = cena;
		Minecraft mc = Minecraft.getInstance();
		if (s == null || mc.player == null) {
			return;
		}
		float t = s.t(parcial);
		CenaDoSusto x = s.x;
		int w = g.guiWidth();
		int h = g.guiHeight();
		float desfaz = 1.0F;
		if (s.desfazDesde >= 0) {
			desfaz = 1.0F - Mth.clamp((tiques - s.desfazDesde + parcial) / (s.naMorte ? DESFAZ_NA_MORTE : DESFAZ), 0.0F, 1.0F);
		}
		// o clarão curto, só sem o "ocultar os clarões"
		if (!mc.options.hideLightningFlash().get() && t < CLARAO_TIQUES && s.desfazDesde < 0) {
			float a = CLARAO * (1.0F - t / CLARAO_TIQUES);
			g.fill(0, 0, w, h, cor(a, 0xE8DCC8));
		}
		// a vinheta: fecha pelas bordas, do começo dela (uma fração do susto) ao fim do susto, e o preto inteiro no fim
		float desde = x.vinhetaDesde() * x.susto();
		float p = Mth.clamp((t - desde) / Math.max(1.0F, x.susto() - desde), 0.0F, 1.0F);
		p = p * p;
		if (p <= 0.0F) {
			return;
		}
		float metade = Math.min(w, h) / 2.0F + 2.0F;
		float grossura = p * metade;
		for (int i = 0; i < FAIXAS; i++) {
			int a0 = Math.round(grossura * i / FAIXAS);
			int a1 = Math.round(grossura * (i + 1) / FAIXAS);
			if (a1 <= a0) {
				continue;
			}
			float alfa = desfaz * (0.35F + 0.65F * p) * Mth.clamp(1.1F - (float) i / FAIXAS, 0.0F, 1.0F);
			int cor = cor(alfa, 0x000000);
			// a moldura da faixa: em cima, embaixo, à esquerda e à direita
			g.fill(a0, a0, w - a0, a1, cor);
			g.fill(a0, h - a1, w - a0, h - a0, cor);
			g.fill(a0, a1, a1, h - a1, cor);
			g.fill(w - a1, a1, w - a0, h - a1, cor);
		}
		float preto = desfaz * Mth.clamp((p - 0.75F) / 0.25F, 0.0F, 1.0F);
		if (preto > 0.0F) {
			g.fill(0, 0, w, h, cor(preto, 0x000000));
		}
	}

	private static int cor(float alfa, int rgb) {
		int a = Mth.clamp(Math.round(alfa * 255.0F), 0, 255);
		return a << 24 | rgb & 0xFFFFFF;
	}

	private static void log(String formato, Object... args) {
		if (LOG) {
			DevilsDenCriaturas.LOGGER.info("[susto] " + String.format(Locale.ROOT, formato, args));
		}
	}
}
