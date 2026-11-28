package com.devilsden.criaturas.client.som;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.EventosDaCriatura;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.som.CatalogoDosSons.Camada;
import com.devilsden.criaturas.som.CatalogoDosSons.Som;
import com.devilsden.criaturas.som.OuvinteDoSom;
import com.devilsden.criaturas.som.SonsDaCriatura;
import com.devilsden.criaturas.som.VozDaCriatura;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * QUEM TOCA OS SONS DA CRIATURA, no cliente de quem ouve (a V6 da Alpha jogável, 20/11/2026; a {@code lista-v6.md}). A cada tique, para
 * cada criatura que o cliente conhece (o rastreio da V0 vai a 96 blocos):
 * <ul>
 * <li><b>a voz</b> pelo relógio dela ({@link VozDaCriatura#intervalo}: a fase, o ritmo, o temperamento), da faixa dela, do subconjunto
 * dela, nunca o mesmo pedaço duas vezes seguidas;</li>
 * <li><b>a fase que muda</b>: o atordoado, o sair da terra, o enterrar (a terra é o som do jogo por referência, nunca o arquivo);</li>
 * <li><b>os passos</b>: a cada passo andado no chão, o passo do MATERIAL do chão (o {@code SoundType} do bloco debaixo, o da S0 quando ela
 * entrar) em outro tom, mais a camada molhada dela (o gene do passo), 3 passos em 4;</li>
 * <li><b>os eventos</b> (o {@link OuvinteDoSom}): o bote, o grito, o alarme (o aviso), o levantar, o recuo, o golpe sem efeito; e a pancada:
 * a ferida, ou o queimar no fogo.</li>
 * </ul>
 * A camada sai da distância de quem ouve (a câmera), e o volume da curva ({@link VozDaCriatura#volume}); a silenciosa não soa a 8 blocos ou
 * mais. Com o mod do dev carregado (o jogo de teste), cada toque escreve a linha {@code [som]} no log (a prova da rodada).
 */
public final class TocadorDaCriatura implements OuvinteDoSom {
	/** A linha {@code [som]} do log: só no jogo de teste (o mod do dev não vai no modpack). */
	static final boolean LOG = FabricLoader.getInstance().isModLoaded("devilsden_dev");
	/** A ferida no máximo a cada tantos tiques (o fogo fere sem parar). */
	static final int FERIDA_A_CADA = 8;
	/** Depois de um evento, a voz espera ao menos isto (os sons não se atropelam). */
	static final int DEPOIS_DO_EVENTO = 25;
	/** O ganho do passo do material em relação ao do jogo para um mob (o {@code Entity.playStepSound}: 0,15 × o volume do material). */
	static final float PASSO_DO_MATERIAL = 0.35F;
	/** O som do jogo por referência (o sair da terra, o enterrar, o queimar): o volume em relação à voz. */
	static final float DO_JOGO = 0.7F;

	private final Map<Integer, Estado> estados = new HashMap<>();

	/** O que o cliente lembra de cada criatura. */
	private static final class Estado {
		final long semente;
		final VozDaCriatura voz;
		Fase fase;
		long proximaVoz;
		long vez;
		int ultima = -1;
		double x;
		double z;
		double andado;
		double velocidade;
		long passos;
		long ultimaFerida = -1000;

		Estado(CriaturaDoVirus c, long agora) {
			this.semente = c.getSemente();
			this.voz = VozDaCriatura.de(c.genoma());
			this.fase = c.fase();
			this.x = c.getX();
			this.z = c.getZ();
			int iv = this.voz.intervalo(this.fase, 0);
			this.proximaVoz = agora + 20 + (iv > 0 ? iv / 2 : 0);
		}
	}

	// ---------------------------------------------------------------- o tique

	/** O fim de cada tique do cliente (o {@code ClientTickEvents.END_CLIENT_TICK}). */
	public void tique(Minecraft mc) {
		ClientLevel level = mc.level;
		if (level == null) {
			this.estados.clear();
			return;
		}
		if (mc.isPaused()) {
			return;
		}
		long agora = level.getGameTime();
		Vec3 ouvido = ouvido(mc);
		if (ouvido == null) {
			return;
		}
		Set<Integer> vivas = new HashSet<>();
		for (Entity e : level.entitiesForRendering()) {
			if (!(e instanceof CriaturaDoVirus c) || c.isRemoved()) {
				continue;
			}
			vivas.add(c.getId());
			Estado s = this.estado(c, agora);
			double d = distancia(ouvido, c);
			Fase f = c.fase();
			if (f != s.fase) {
				this.mudou(c, s, s.fase, f, d, agora);
				s.fase = f;
			}
			if (agora >= s.proximaVoz) {
				int iv = s.voz.intervalo(f, s.vez);
				if (iv < 0) {
					s.proximaVoz = agora + 20;
				} else {
					this.falar(c, s, d);
					s.proximaVoz = agora + Math.max(1, iv);
				}
			}
			this.passos(level, c, s, d);
		}
		this.estados.keySet().retainAll(vivas);
	}

	private Estado estado(CriaturaDoVirus c, long agora) {
		Estado s = this.estados.get(c.getId());
		if (s == null || s.semente != c.getSemente()) {
			boolean primeira = s == null;
			s = new Estado(c, agora);
			this.estados.put(c.getId(), s);
			if (primeira && s.fase == Fase.EMERGINDO) {
				// a 1ª vez que o cliente a vê, saindo da terra: o sair da terra (a mudança de fase não vem)
				Vec3 ouvido = ouvido(Minecraft.getInstance());
				if (ouvido != null) {
					this.mudou(c, s, Fase.SUMIDA, Fase.EMERGINDO, distancia(ouvido, c), agora);
				}
			}
		}
		return s;
	}

	@Nullable
	private static Vec3 ouvido(Minecraft mc) {
		Camera camera = mc.gameRenderer.getMainCamera();
		if (camera.isInitialized()) {
			return camera.getPosition();
		}
		return mc.player == null ? null : mc.player.getEyePosition();
	}

	private static double distancia(Vec3 ouvido, CriaturaDoVirus c) {
		return ouvido.distanceTo(new Vec3(c.getX(), c.getY() + c.getBbHeight() * 0.5, c.getZ()));
	}

	// ---------------------------------------------------------------- a voz e a fase

	private void falar(CriaturaDoVirus c, Estado s, double d) {
		Som faixa = s.voz.faixa();
		Camada camada = VozDaCriatura.camada(faixa, d);
		if (camada == null || !s.voz.audivel(d)) {
			s.vez++;
			return;
		}
		int n = entradas(SonsDaCriatura.evento(faixa, camada));
		int k = s.voz.entradaDaVoz(n, s.vez, s.ultima);
		if (this.tocar(c, s, faixa, d, k, 1.0F, "a voz " + c.fase().name().toLowerCase(Locale.ROOT))) {
			s.ultima = k;
		}
	}

	private void mudou(CriaturaDoVirus c, Estado s, Fase de, Fase para, double d, long agora) {
		switch (para) {
			case ATORDOADA -> this.tocar(c, s, Som.ATORDOADO, d, -1, 1.0F, "atordoada");
			case EMERGINDO -> {
				this.tocar(c, s, Som.TERRA, d, -1, 1.0F, "saindo da terra");
				this.doJogo(c, s, SoundEvents.ROOTED_DIRT_BREAK, 0.55F, d);
				this.doJogo(c, s, SoundEvents.GRAVEL_BREAK, 0.6F, d);
			}
			case ENTERRANDO, SUMIDA -> {
				if (de != Fase.ENTERRANDO && de != Fase.SUMIDA) {
					this.tocar(c, s, Som.ENTERRAR, d, -1, 1.0F, "se enterrando");
					this.doJogo(c, s, SoundEvents.ROOTED_DIRT_HIT, 0.6F, d);
					this.doJogo(c, s, SoundEvents.GRAVEL_HIT, 0.55F, d);
				}
			}
			case CACA -> {
				if (de == Fase.ESPREITA || de == Fase.PROCURA) {
					// achou: a voz da caça logo
					s.proximaVoz = Math.min(s.proximaVoz, agora + 10 + (s.vez % 20));
				}
			}
			default -> {
			}
		}
	}

	// ---------------------------------------------------------------- os eventos (o OuvinteDoSom)

	@Override
	public void evento(CriaturaDoVirus c, byte evento) {
		Minecraft mc = Minecraft.getInstance();
		Vec3 ouvido = ouvido(mc);
		if (mc.level == null || ouvido == null) {
			return;
		}
		long agora = mc.level.getGameTime();
		Estado s = this.estado(c, agora);
		double d = distancia(ouvido, c);
		switch (evento) {
			case EventosDaCriatura.BOTE -> this.tocar(c, s, Som.BOTE, d, -1, 1.0F, "o bote");
			case EventosDaCriatura.GRITO -> this.tocar(c, s, Som.GRITO, d, -1, 1.0F, "o grito");
			case EventosDaCriatura.GIRO -> {
				// o aviso do bote: o alarme da família ou o só dela
				Som alarme = s.voz.somDoAlarme();
				Camada camada = VozDaCriatura.camada(alarme, d);
				if (camada != null) {
					int k = s.voz.entradaDoAlarme(entradas(SonsDaCriatura.evento(alarme, camada)), s.vez);
					this.tocar(c, s, alarme, d, k, 1.0F, s.voz.timbreDaFamilia() ? "o alarme da família" : "o alarme só dela " + s.voz.alarme());
				}
			}
			case EventosDaCriatura.SUSTO -> {
				// o susto que mata no escuro (a J3, 26/11/2026): a voz dela no rosto da vítima, o grito ou o alarme (o da família ou o só dela),
				// pela vez dela (nunca a mesma duas vezes); o impacto e o chiado são só da vítima (o SonsDoSusto, pelo pacote da cena)
				if ((VozDaCriatura.misturar(s.semente, s.vez) & 1L) == 0L) {
					this.tocar(c, s, Som.GRITO, d, -1, 1.0F, "o susto: o grito");
				} else {
					Som alarme = s.voz.somDoAlarme();
					Camada camada = VozDaCriatura.camada(alarme, d);
					if (camada != null) {
						int k = s.voz.entradaDoAlarme(entradas(SonsDaCriatura.evento(alarme, camada)), s.vez);
						this.tocar(c, s, alarme, d, k, 1.0F, "o susto: o alarme " + (s.voz.timbreDaFamilia() ? "da família" : "só dela"));
					}
				}
			}
			case EventosDaCriatura.LEVANTAR -> this.tocar(c, s, Som.LEVANTAR, d, -1, 1.0F, "levantando");
			case EventosDaCriatura.RECUO -> this.tocar(c, s, Som.RECUO, d, -1, 1.0F, "o recuo");
			case EventosDaCriatura.SEM_EFEITO -> this.tocar(c, s, Som.SEM_EFEITO, d, -1, 1.0F, "o golpe sem efeito");
			default -> {
				return;
			}
		}
		s.proximaVoz = Math.max(s.proximaVoz, agora + DEPOIS_DO_EVENTO);
	}

	@Override
	public void ferida(CriaturaDoVirus c, DamageSource fonte) {
		Minecraft mc = Minecraft.getInstance();
		Vec3 ouvido = ouvido(mc);
		if (mc.level == null || ouvido == null) {
			return;
		}
		long agora = mc.level.getGameTime();
		Estado s = this.estado(c, agora);
		if (agora - s.ultimaFerida < FERIDA_A_CADA) {
			return;
		}
		s.ultimaFerida = agora;
		double d = distancia(ouvido, c);
		if (fonte.is(DamageTypeTags.IS_FIRE)) {
			if (this.tocar(c, s, Som.QUEIMAR, d, -1, 1.0F, "queimando")) {
				this.doJogo(c, s, SoundEvents.GENERIC_BURN, 0.7F, d);
			}
		} else {
			this.tocar(c, s, Som.FERIDA, d, -1, 1.0F, "ferida");
		}
		s.proximaVoz = Math.max(s.proximaVoz, agora + DEPOIS_DO_EVENTO);
	}

	// ---------------------------------------------------------------- os passos

	private void passos(ClientLevel level, CriaturaDoVirus c, Estado s, double d) {
		double dx = c.getX() - s.x;
		double dz = c.getZ() - s.z;
		s.x = c.getX();
		s.z = c.getZ();
		double h = Math.sqrt(dx * dx + dz * dz);
		if (h > 3.0 || !c.onGround() || c.fase().parada() || c.isInvisible()) {
			// o salto (a recriada, o teleporte), o ar, a parada: o passo recomeça
			s.andado = 0.0;
			return;
		}
		s.andado += h;
		// a velocidade de agora (blocos/s), a média curta: o passo alonga na caçada
		s.velocidade = s.velocidade * 0.8 + h * 20.0 * 0.2;
		float comprimento = s.voz.comprimentoDoPasso(s.passos, s.velocidade);
		if (s.andado < comprimento) {
			return;
		}
		s.andado -= comprimento;
		s.passos++;
		if (!s.voz.audivel(d) || d >= VozDaCriatura.PERTO_ATE) {
			return;
		}
		BlockState chao = chao(level, c);
		if (chao == null) {
			return;
		}
		// o passo do material do chão (o som do jogo do bloco, por referência), em outro tom
		SoundType tipo = chao.getSoundType();
		float vol = VozDaCriatura.volume(d, 16) * PASSO_DO_MATERIAL * tipo.getVolume();
		boolean molhado = (VozDaCriatura.misturar(s.semente, s.passos) & 3) != 0;
		if (vol > 0.001F) {
			level.playLocalSound(c.getX(), c.getY(), c.getZ(), tipo.getStepSound(), SoundSource.HOSTILE, vol, tipo.getPitch() * s.voz.tomDoMaterial(),
					false);
			if (LOG) {
				DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[som] passo %s (%s) a %.1f blocos, vol %.2f, tom %.2f, semente %d%s",
						BuiltInRegistries.BLOCK.getKey(chao.getBlock()), tipo.getStepSound().getLocation(), d, vol,
						tipo.getPitch() * s.voz.tomDoMaterial(), s.semente, molhado ? " + a camada " + s.voz.passo().nome() : ""));
			}
		}
		if (molhado) {
			this.tocar(c, s, s.voz.passo(), d, -1, 1.0F, null);
		}
	}

	/** O bloco do passo: o do pé, se é dos que soam por dentro (o tapete, a neve fina); senão o debaixo. Null: o ar, o líquido. */
	@Nullable
	private static BlockState chao(ClientLevel level, CriaturaDoVirus c) {
		BlockPos pe = BlockPos.containing(c.getX(), c.getY() + 0.01, c.getZ());
		BlockState noPe = level.getBlockState(pe);
		if (noPe.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) || noPe.is(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)) {
			return noPe;
		}
		BlockState baixo = level.getBlockState(BlockPos.containing(c.getX(), c.getY() - 0.2, c.getZ()));
		return baixo.isAir() || !baixo.getFluidState().isEmpty() ? null : baixo;
	}

	// ---------------------------------------------------------------- tocar

	/**
	 * Toca o som dela na camada da distância, no volume da curva e no tom dela; devolve se tocou.
	 *
	 * @param entrada a entrada do evento (o subconjunto, o alarme), ou −1 para o sorteio pela semente e pela vez
	 */
	private boolean tocar(CriaturaDoVirus c, Estado s, Som som, double d, int entrada, float ganho, @Nullable String porque) {
		if (!s.voz.audivel(d)) {
			return false;
		}
		Camada camada = VozDaCriatura.camada(som, d);
		SoundEvent evento = camada == null ? null : SonsDaCriatura.evento(som, camada);
		if (evento == null) {
			return false;
		}
		float vol = VozDaCriatura.volume(d, camada.atenuacao()) * VozDaCriatura.ganho(som) * ganho;
		if (vol <= 0.001F) {
			return false;
		}
		long vez = s.vez++;
		float tom = s.voz.tomDaVez(vez);
		Minecraft.getInstance().getSoundManager().play(new SomDaCriatura(evento, vol, tom, c, entrada, VozDaCriatura.misturar(s.semente, vez)));
		if (LOG && porque != null) {
			DevilsDenCriaturas.LOGGER.info(String.format(Locale.ROOT, "[som] %s (%s) %s a %.1f blocos, vol %.2f, tom %.2f, entrada %d, semente %d, %s",
					som.nome(), porque, camada.nome(), d, vol, tom, entrada, s.semente, c.fase()));
		}
		return true;
	}

	/** O som do jogo por referência (a terra, o fogo), no ponto dela, na curva com a atenuação do jogo (16). */
	private void doJogo(CriaturaDoVirus c, Estado s, SoundEvent evento, float tom, double d) {
		if (!s.voz.audivel(d)) {
			return;
		}
		float vol = VozDaCriatura.volume(d, 16) * DO_JOGO;
		if (vol > 0.001F) {
			c.level().playLocalSound(c.getX(), c.getY(), c.getZ(), evento, SoundSource.HOSTILE, vol, tom * s.voz.tom(), false);
		}
	}

	/** Quantas entradas o evento tem no {@code sounds.json} carregado (o peso total: todas têm o peso 1). */
	private static int entradas(@Nullable SoundEvent evento) {
		if (evento == null) {
			return 0;
		}
		WeighedSoundEvents w = Minecraft.getInstance().getSoundManager().getSoundEvent(evento.getLocation());
		return w == null ? 0 : w.getWeight();
	}
}
