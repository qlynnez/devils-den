package com.devilsden.criaturas.som;

import java.util.EnumMap;
import java.util.Map;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.goals.abrigo.SonsDoAbrigo;
import com.devilsden.criaturas.noite.SonsDoDiretor;
import com.devilsden.criaturas.som.CatalogoDosSons.Camada;
import com.devilsden.criaturas.som.CatalogoDosSons.Som;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

/**
 * OS SONS DA CRIATURA (a V6 da Alpha jogável, 20/11/2026; o contrato da V0; a família V-som; a {@code lista-v6.md}).
 * <p>
 * <b>Quem decide é o cliente de quem ouve</b> (PROPOSTA): o servidor só manda o estado (a semente, a fase, os eventos 100 a 105, a pancada), e
 * o cliente de cada jogador escolhe a camada pela distância DELE (perto, médio, longe), o volume pela curva, a silenciosa (nada a 8 blocos ou
 * mais), o tom e o pedaço pelo genoma ({@link VozDaCriatura}), o relógio da voz e os passos com o material do chão ({@code TocadorDaCriatura},
 * no cliente). Por isso os ganchos da V0 que o jogo chama no servidor ficam mudos: o {@link #ambiente} (o relógio da voz é do cliente), o
 * {@link #passo} (o cliente conta os passos) e o {@link #ferida} no servidor (o cliente toca a ferida pelo {@code handleDamageEvent}).
 * <p>
 * Os sons orgânicos são as tomadas gravadas (o ElevenLabs do dono, a reserva CC0): os .ogg, o {@code sounds.json} e os créditos saem da lista
 * {@code lab/criaturas/sons_da_criatura.json} pelo {@code lab/sons_da_criatura.py}. Trocar um som não muda este arquivo (o portão da Q15).
 * <p>
 * <b>Os ganchos de fora</b> (no servidor), costurados no {@link #registrar()} (20/11/2026, depois do 7º expresso): o abrigo da V4, pacote 2
 * (o {@code SonsDoAbrigo.trocar} com o {@link TocadorDoAbrigo}: o {@link #roer} e o {@link #arranhar} nossos, o resto do mundo) e o diretor da
 * V5 (o {@code SonsDoDiretor.definir} com os {@code DIRETOR_*}: o chamado, o longe, o aviso e o presságio). O doc 23, a seção da V6.
 */
public final class SonsDaCriatura {
	private static final Map<Som, Map<Camada, Holder<SoundEvent>>> EVENTOS = new EnumMap<>(Som.class);
	@Nullable
	private static volatile OuvinteDoSom ouvinte;

	private SonsDaCriatura() {
	}

	/**
	 * O registro dos eventos do catálogo (chamado no {@code onInitialize} do mod, nos dois lados; a camada longe tem o alcance fixo de 96) e a
	 * costura com os ganchos do diretor (a V5) e do abrigo (a V4, pacote 2).
	 */
	public static void registrar() {
		if (!EVENTOS.isEmpty()) {
			return;
		}
		for (Som s : Som.values()) {
			Map<Camada, Holder<SoundEvent>> porCamada = new EnumMap<>(Camada.class);
			for (Camada c : Camada.values()) {
				if (!s.tem(c)) {
					continue;
				}
				ResourceLocation id = DevilsDenCriaturas.id(s.evento(c));
				SoundEvent e = c == Camada.LONGE && !s.doDiretor()
						? SoundEvent.createFixedRangeEvent(id, (float) VozDaCriatura.LONGE_ATE)
						: SoundEvent.createVariableRangeEvent(id);
				porCamada.put(c, Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, e));
			}
			EVENTOS.put(s, porCamada);
		}
		// a costura: o diretor toca os nossos (o volume que ele manda já cobre a distância: a atenuação 16), e o abrigo, o roer e o arranhar
		SonsDoDiretor.definir(SonsDoDiretor.Som.CHAMADO, evento(Som.DIRETOR_CHAMADO, Camada.LONGE));
		SonsDoDiretor.definir(SonsDoDiretor.Som.LONGE, evento(Som.DIRETOR_LONGE, Camada.LONGE));
		SonsDoDiretor.definir(SonsDoDiretor.Som.AVISO, evento(Som.DIRETOR_AVISO, Camada.LONGE));
		SonsDoDiretor.definir(SonsDoDiretor.Som.PRESSAGIO, evento(Som.DIRETOR_PRESSAGIO, Camada.LONGE));
		SonsDoAbrigo.trocar(new TocadorDoAbrigo());
	}

	/** O evento do som na camada (null: o som não tem a camada, ou o registro não rodou). */
	@Nullable
	public static SoundEvent evento(Som som, Camada camada) {
		Map<Camada, Holder<SoundEvent>> m = EVENTOS.get(som);
		Holder<SoundEvent> h = m == null ? null : m.get(camada);
		return h == null ? null : h.value();
	}

	/** O cliente se põe aqui ({@code SonsDaCriaturaClient}). */
	public static void ouvinte(@Nullable OuvinteDoSom novo) {
		ouvinte = novo;
	}

	// ---------------------------------------------------------------- os ganchos da V0 (o CriaturaDoVirus os chama)

	/** O som de ambiente do jogo ({@code getAmbientSound}): mudo; a voz tem o relógio do cliente, pelo genoma e pela fase. */
	@Nullable
	public static SoundEvent ambiente(CriaturaDoVirus criatura) {
		return null;
	}

	/**
	 * O som da pancada ({@code getHurtSound}). No servidor, nada (o som iria a todos igual); no cliente (o {@code handleDamageEvent}), o
	 * {@link OuvinteDoSom} toca a ferida ou o queimar pela distância de quem ouve, e devolve null (o jogo não toca outro por cima).
	 */
	@Nullable
	public static SoundEvent ferida(CriaturaDoVirus criatura, DamageSource fonte) {
		OuvinteDoSom o = ouvinte;
		if (o != null && criatura.level().isClientSide) {
			o.ferida(criatura, fonte);
		}
		return null;
	}

	/** O passo do jogo ({@code playStepSound}, no servidor): mudo; o cliente conta os passos dela e soma o material do chão à camada molhada. */
	public static void passo(CriaturaDoVirus criatura, BlockPos pos, BlockState chao) {
	}

	/** Um evento nosso chegou ao CLIENTE (o {@code handleEntityEvent}): o {@link OuvinteDoSom} toca o som dele. */
	public static void evento(CriaturaDoVirus criatura, byte evento) {
		OuvinteDoSom o = ouvinte;
		if (o != null) {
			o.evento(criatura, evento);
		}
	}

	// ---------------------------------------------------------------- os ganchos de fora, no servidor (a V4, pacote 2; a V5)

	/**
	 * O roer do abrigo (a V4, pacote 2: um estalo molhado a cada segundo, ouvido a 16 blocos): o nosso, mais o golpe no material do bloco
	 * roído (o som do jogo por referência, no tom baixo). A silenciosa só a quem está a menos de 8 blocos ({@link VozDaCriatura#ouveNoMundo}).
	 */
	public static void roer(Level level, BlockPos pos, BlockState estado, boolean silenciosa) {
		tocarNoMundo(level, pos, Som.ROER, 1.0F, 0.85F + level.random.nextFloat() * 0.3F, silenciosa);
		tocarNoMundo(level, pos, estado.getSoundType().getHitSound(), 0.6F, 0.55F + level.random.nextFloat() * 0.1F, silenciosa);
	}

	/** O arranhar na parede (a V4, pacote 2): o nosso, mais o golpe no material do bloco (o som do jogo por referência, baixo e no tom baixo). */
	public static void arranhar(Level level, BlockPos pos, BlockState estado, boolean silenciosa) {
		tocarNoMundo(level, pos, Som.ARRANHAR, 1.0F, 0.85F + level.random.nextFloat() * 0.3F, silenciosa);
		tocarNoMundo(level, pos, estado.getSoundType().getHitSound(), 0.5F, 0.5F + level.random.nextFloat() * 0.2F, silenciosa);
	}

	/** Toca o som nosso (a camada perto) no mundo, do servidor ({@link #tocarNoMundo(Level, BlockPos, SoundEvent, float, float, boolean)}). */
	public static void tocarNoMundo(Level level, BlockPos pos, Som som, float volume, float tom, boolean silenciosa) {
		tocarNoMundo(level, pos, evento(som, Camada.PERTO), volume, tom, silenciosa);
	}

	/**
	 * Toca um som do abrigo dela no mundo, do servidor, a quem {@link VozDaCriatura#ouveNoMundo}: as outras pelo {@code level.playSound} do
	 * jogo (o alcance de 16 blocos com o volume ≤ 1); a silenciosa pelo pacote direto, só a quem está a menos de 8 blocos (o
	 * {@code level.playSound} chega a 16 com qualquer volume ≤ 1).
	 */
	public static void tocarNoMundo(Level level, BlockPos pos, @Nullable SoundEvent evento, float volume, float tom, boolean silenciosa) {
		tocarNoMundo(level, Vec3.atCenterOf(pos), evento, SoundSource.HOSTILE, volume, tom, silenciosa);
	}

	/**
	 * O mesmo, no ponto e na categoria dados (a 3ª onda da revisão independente, 21/11/2026, o D14): a porta que ela abre vai nos BLOCOS, como
	 * o {@code setOpen} do jogo ({@code DoorBlock.java:236}); o pendurado que cai com o bloco dela, na categoria dele, no lugar dele. Assim o
	 * volume de cada categoria do jogador vale para o som dela como vale para o da comum.
	 */
	public static void tocarNoMundo(Level level, Vec3 c, @Nullable SoundEvent evento, SoundSource categoria, float volume, float tom,
			boolean silenciosa) {
		if (evento == null || level.isClientSide) {
			return;
		}
		if (!silenciosa) {
			level.playSound(null, c.x, c.y, c.z, evento, categoria, volume, tom);
			return;
		}
		if (level instanceof ServerLevel servidor) {
			Holder<SoundEvent> h = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(evento);
			long semente = level.random.nextLong();
			for (ServerPlayer j : servidor.players()) {
				if (VozDaCriatura.ouveNoMundo(true, Math.sqrt(j.distanceToSqr(c)))) {
					j.connection.send(new ClientboundSoundPacket(h, categoria, c.x, c.y, c.z, volume, tom, semente));
				}
			}
		}
	}

	/** O evento de nível do jogo (a batida na porta) dela no mundo: as outras pelo {@code levelEvent}; a silenciosa só a menos de 8 blocos. */
	public static void eventoNoMundo(Level level, int tipo, BlockPos pos, int dado, boolean silenciosa) {
		if (level.isClientSide) {
			return;
		}
		if (!silenciosa) {
			level.levelEvent(tipo, pos, dado);
			return;
		}
		if (level instanceof ServerLevel servidor) {
			Vec3 c = Vec3.atCenterOf(pos);
			for (ServerPlayer j : servidor.players()) {
				if (VozDaCriatura.ouveNoMundo(true, Math.sqrt(j.distanceToSqr(c)))) {
					j.connection.send(new ClientboundLevelEventPacket(tipo, pos, dado, false));
				}
			}
		}
	}
}
