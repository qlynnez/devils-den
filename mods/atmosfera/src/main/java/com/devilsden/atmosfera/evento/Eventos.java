package com.devilsden.atmosfera.evento;

import java.util.UUID;

import com.devilsden.atmosfera.TagsAtmosfera;
import com.devilsden.atmosfera.rede.PacoteDoClima;
import com.devilsden.terra.DevilsDenTerra;
import com.devilsden.terra.vulcao.BlocosVulcao;
import com.devilsden.terra.vulcao.Erupcao;
import com.devilsden.terra.vulcao.Respiradouro;
import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.phys.Vec3;

/**
 * Os eventos do clima rodando no servidor (pedido do dono, 03/10/2026). A cada segundo, a Agenda
 * decide o que começa e o que acaba; a cada tick, os efeitos de quem está ativo:
 * - TEMPESTADE DE AREIA (só no deserto): quem está ao ar livre anda 40% mais devagar. A visão
 *   cai no cliente (Ceu). Debaixo de teto, nada muda.
 * - TEMPESTADE DE POEIRA (só no ermo): só a visão (o dono não pediu lentidão; proposta do agente).
 * - RAIOS SECOS (qualquer bioma): raios sem chuva em volta de cada jogador, um a cada ~4 s.
 * - TERREMOTO (qualquer bioma): blocos sem apoio embaixo (tetos de caverna, beiradas) caem perto
 *   dos jogadores, e sobe poeira do chão. O tremor da câmera é no cliente.
 * - GRANDE ERUPÇÃO (só na região vulcânica): a caldeira explode a cada 2 s e crateras de lava se
 *   abrem no chão perto de quem está na região. As cinzas que tapam a visão são no cliente.
 * Só roda no mundo principal de um mundo do Devils Den.
 */
public final class Eventos {
	/** A lentidão da tempestade de areia: velocidade × 0,6. */
	static final UUID LENTIDAO = UUID.fromString("5d1d6e1a-2e8a-4f0b-9c41-7f2a0d3e9b11");
	static final ResourceLocation CRATERA_DE_LAVA = new ResourceLocation(DevilsDenTerra.MOD_ID, "cratera_de_lava");

	/** O respiradouro da caldeira da erupção em andamento (achado uma vez, não é salvo). */
	private static BlockPos respiradouroDaErupcao;

	private Eventos() {
	}

	public static void iniciar() {
		ServerTickEvents.END_WORLD_TICK.register(Eventos::tick);
		ServerPlayConnectionEvents.JOIN.register((conexao, envio, servidor) -> enviar(conexao.player));
	}

	private static boolean ehOMundo(ServerLevel level) {
		return level.dimension() == Level.OVERWORLD && DevilsDenTerra.ehMundoDevilsDen(level);
	}

	static void tick(ServerLevel level) {
		if (!ehOMundo(level)) {
			return;
		}
		EstadoDoClima estado = EstadoDoClima.de(level);
		long agora = level.getGameTime();
		if (!estado.primeiraVezSorteada) {
			estado.agenda.sortearPrimeiraVez(agora, level.getRandom()::nextDouble);
			estado.primeiraVezSorteada = true;
			estado.setDirty();
		}
		if (agora % 20 == 0) {
			agendar(level, estado, agora);
		}
		efeitos(level, estado, agora);
	}

	/** Uma vez por segundo: o que acabou acaba, o que pode começar começa. */
	private static void agendar(ServerLevel level, EstadoDoClima estado, long agora) {
		boolean mudou = false;
		RandomSource sorte = level.getRandom();
		for (TipoDeEvento tipo : TipoDeEvento.values()) {
			if (estado.agenda.acabou(tipo, agora)) {
				estado.agenda.encerrar(tipo, agora, tipo.intervalo(sorte.nextDouble()));
				mudou = true;
			} else if (estado.agenda.podeComecar(tipo, agora)) {
				if (tipo == TipoDeEvento.GRANDE_ERUPCAO) {
					ServerPlayer perto = jogadorPertoDeVulcao(level);
					if (perto == null) {
						estado.agenda.adiar(tipo, agora, 5 * 60 * 20L);
						continue;
					}
					mirarVulcao(level, estado, perto.blockPosition());
				}
				estado.agenda.comecar(tipo, agora, tipo.duracao(sorte.nextDouble()));
				mudou = true;
			}
		}
		if (mudou) {
			estado.setDirty();
			enviarATodos(level, estado);
		}
	}

	/** Começa um evento agora (o comando /clima). A erupção vai para o vulcão mais perto de 'perto'. */
	public static void forcar(ServerLevel level, TipoDeEvento tipo, long duracao, BlockPos perto) {
		EstadoDoClima estado = EstadoDoClima.de(level);
		if (tipo == TipoDeEvento.GRANDE_ERUPCAO) {
			mirarVulcao(level, estado, perto);
		}
		estado.agenda.comecar(tipo, level.getGameTime(), duracao);
		estado.setDirty();
		enviarATodos(level, estado);
	}

	/** Encerra um evento agora (o comando /clima parar) e marca a próxima vez. */
	public static void parar(ServerLevel level, TipoDeEvento tipo) {
		EstadoDoClima estado = EstadoDoClima.de(level);
		if (estado.agenda.ativo(tipo, level.getGameTime())) {
			estado.agenda.encerrar(tipo, level.getGameTime(), tipo.intervalo(level.getRandom().nextDouble()));
			estado.setDirty();
			enviarATodos(level, estado);
		}
	}

	private static void mirarVulcao(ServerLevel level, EstadoDoClima estado, BlockPos perto) {
		Vulcoes.Centro vulcao = Vulcoes.maisPerto(SalDosVulcoes.de(level), perto.getX(), perto.getZ());
		estado.vulcaoX = vulcao.x();
		estado.vulcaoZ = vulcao.z();
		respiradouroDaErupcao = null;
	}

	private static ServerPlayer jogadorPertoDeVulcao(ServerLevel level) {
		long sal = SalDosVulcoes.de(level);
		for (ServerPlayer jogador : level.players()) {
			Vulcoes.Centro c = Vulcoes.maisPerto(sal, jogador.getBlockX(), jogador.getBlockZ());
			if (c.distancia(jogador.getX(), jogador.getZ()) < 700) {
				return jogador;
			}
		}
		return null;
	}

	// ------------------------------------------------------------------------------- os efeitos
	private static void efeitos(ServerLevel level, EstadoDoClima estado, long agora) {
		Agenda agenda = estado.agenda;
		RandomSource sorte = level.getRandom();
		if (agora % 10 == 0) {
			boolean areia = agenda.ativo(TipoDeEvento.TEMPESTADE_DE_AREIA, agora);
			for (ServerPlayer jogador : level.players()) {
				lentidao(jogador, areia && noBioma(jogador, TagsAtmosfera.TEMPESTADE_DE_AREIA) && aoArLivre(jogador));
			}
		}
		if (agenda.ativo(TipoDeEvento.RAIOS_SECOS, agora)) {
			for (ServerPlayer jogador : level.players()) {
				if (sorte.nextInt(80) == 0) {
					raioPerto(level, jogador.position(), sorte, sorte.nextInt(6) == 0 ? 6 : 14, sorte.nextInt(6) == 0 ? 12 : 80);
				}
			}
		}
		if (agenda.ativo(TipoDeEvento.TERREMOTO, agora) && agora % 10 == 0) {
			for (ServerPlayer jogador : level.players()) {
				tremor(level, jogador, sorte);
			}
		}
		if (agenda.ativo(TipoDeEvento.GRANDE_ERUPCAO, agora)) {
			grandeErupcao(level, estado, agora, sorte);
		}
	}

	static boolean noBioma(ServerPlayer jogador, TagKey<Biome> tag) {
		return jogador.level().getBiome(jogador.blockPosition()).is(tag);
	}

	static boolean aoArLivre(ServerPlayer jogador) {
		return jogador.level().canSeeSky(BlockPos.containing(jogador.getEyePosition()));
	}

	private static void lentidao(ServerPlayer jogador, boolean ligar) {
		AttributeInstance velocidade = jogador.getAttribute(Attributes.MOVEMENT_SPEED);
		if (velocidade == null) {
			return;
		}
		boolean tem = velocidade.getModifier(LENTIDAO) != null;
		if (ligar && !tem) {
			velocidade.addTransientModifier(new AttributeModifier(LENTIDAO, "devilsden_tempestade_de_areia", -0.4,
					AttributeModifier.Operation.MULTIPLY_TOTAL));
		} else if (!ligar && tem) {
			velocidade.removeModifier(LENTIDAO);
		}
	}

	/** Um raio seco entre 'minimo' e 'maximo' blocos de 'centro', no chão. Também usado pelo /clima raio. */
	public static void raioPerto(ServerLevel level, Vec3 centro, RandomSource sorte, double minimo, double maximo) {
		double angulo = sorte.nextDouble() * Math.PI * 2;
		double distancia = minimo + sorte.nextDouble() * (maximo - minimo);
		raioEm(level, BlockPos.containing(centro.x + Math.cos(angulo) * distancia, 0, centro.z + Math.sin(angulo) * distancia));
	}

	public static void raioEm(ServerLevel level, BlockPos ondeXZ) {
		BlockPos chao = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, ondeXZ);
		if (!level.isLoaded(chao)) {
			return;
		}
		LightningBolt raio = EntityType.LIGHTNING_BOLT.create(level);
		if (raio != null) {
			raio.moveTo(Vec3.atBottomCenterOf(chao));
			level.addFreshEntity(raio);
		}
	}

	/**
	 * Terremoto: blocos inteiros sem apoio embaixo, perto do jogador, despencam; sobe poeira do chão.
	 * 60 tentativas a cada meio segundo, numa caixa de 33 × 21 × 33 blocos em volta dele: um teto de
	 * caverna de 5 × 5 perde uns 4 blocos num terremoto de 30 s.
	 */
	private static void tremor(ServerLevel level, ServerPlayer jogador, RandomSource sorte) {
		BlockPos base = jogador.blockPosition();
		for (int i = 0; i < 60; i++) {
			BlockPos pos = base.offset(sorte.nextInt(33) - 16, sorte.nextInt(21) - 10, sorte.nextInt(33) - 16);
			if (!level.isLoaded(pos)) {
				continue;
			}
			BlockState estado = level.getBlockState(pos);
			float dureza = estado.getDestroySpeed(level, pos);
			if (estado.isAir() || !estado.getFluidState().isEmpty() || estado.hasBlockEntity() || dureza < 0 || dureza > 10
					|| !estado.isCollisionShapeFullBlock(level, pos) || !FallingBlock.isFree(level.getBlockState(pos.below()))) {
				continue;
			}
			FallingBlockEntity bloco = FallingBlockEntity.fall(level, pos, estado);
			bloco.setHurtsEntities(1.0F, 10);
		}
		BlockPos chao = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, base.offset(sorte.nextInt(9) - 4, 0, sorte.nextInt(9) - 4)).below();
		BlockState doChao = level.getBlockState(chao);
		if (!doChao.isAir()) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, doChao), chao.getX() + 0.5, chao.getY() + 1.1,
					chao.getZ() + 0.5, 20, 2.5, 0.1, 2.5, 0.1);
		}
	}

	/** A grande erupção: a caldeira explode a cada 2 s, e a cada 5 s abre uma cratera perto de cada jogador na região. */
	private static void grandeErupcao(ServerLevel level, EstadoDoClima estado, long agora, RandomSource sorte) {
		if (agora % 40 == 0) {
			BlockPos respiradouro = respiradouroDaCaldeira(level, estado);
			if (respiradouro != null) {
				Erupcao.erupcao(level, respiradouro, 3, sorte);
			}
		}
		if (agora % 100 != 0) {
			return;
		}
		long sal = SalDosVulcoes.de(level);
		ConfiguredFeature<?, ?> cratera = level.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(CRATERA_DE_LAVA);
		if (cratera == null) {
			return;
		}
		for (ServerPlayer jogador : level.players()) {
			if (!Vulcoes.naRegiao(sal, jogador.getBlockX(), jogador.getBlockZ())) {
				continue;
			}
			double angulo = sorte.nextDouble() * Math.PI * 2;
			double distancia = 10 + sorte.nextDouble() * 26;
			int x = (int) Math.floor(jogador.getX() + Math.cos(angulo) * distancia);
			int z = (int) Math.floor(jogador.getZ() + Math.sin(angulo) * distancia);
			BlockPos chao = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(x, 0, z));
			if (Vulcoes.naRegiao(sal, x, z) && level.isLoaded(chao)) {
				cratera.place(level, level.getChunkSource().getGenerator(), sorte, chao);
			}
		}
	}

	/** Acha (uma vez) o respiradouro na coluna do centro do vulcão, se o chunk estiver carregado. */
	private static BlockPos respiradouroDaCaldeira(ServerLevel level, EstadoDoClima estado) {
		if (respiradouroDaErupcao != null && level.getBlockState(respiradouroDaErupcao).is(BlocosVulcao.RESPIRADOURO)) {
			return respiradouroDaErupcao;
		}
		BlockPos topo = new BlockPos(estado.vulcaoX, 0, estado.vulcaoZ);
		if (!level.isLoaded(topo)) {
			return null;
		}
		LevelChunk chunk = level.getChunkAt(topo);
		for (int y = level.getMaxBuildHeight() - 1; y >= level.getMinBuildHeight(); y--) {
			BlockPos pos = new BlockPos(estado.vulcaoX, y, estado.vulcaoZ);
			BlockState no = chunk.getBlockState(pos);
			if (no.is(BlocosVulcao.RESPIRADOURO) && no.getValue(Respiradouro.FORCA) == 3) {
				respiradouroDaErupcao = pos;
				return pos;
			}
		}
		return null;
	}

	// ------------------------------------------------------------------------------- a rede
	private static void enviarATodos(ServerLevel level, EstadoDoClima estado) {
		for (ServerPlayer jogador : level.players()) {
			ServerPlayNetworking.send(jogador, PacoteDoClima.ID,
					PacoteDoClima.montar(estado.agenda, level.getGameTime(), estado.vulcaoX, estado.vulcaoZ));
		}
	}

	private static void enviar(ServerPlayer jogador) {
		ServerLevel level = jogador.serverLevel();
		if (!ehOMundo(level)) {
			return;
		}
		EstadoDoClima estado = EstadoDoClima.de(level);
		ServerPlayNetworking.send(jogador, PacoteDoClima.ID,
				PacoteDoClima.montar(estado.agenda, level.getGameTime(), estado.vulcaoX, estado.vulcaoZ));
	}

	/** Para o /clima estado. */
	public static Agenda agenda(ServerLevel level) {
		return EstadoDoClima.de(level).agenda;
	}
}
