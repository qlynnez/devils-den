package com.devilsden.ruinas.estatuas;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;

import org.jetbrains.annotations.Nullable;

/**
 * AS ESTÁTUAS NA GERAÇÃO (as criaturas novas, 04/12/2026; o pedido do dono: as gárgulas no alto dos prédios e os anjos nas praças e igrejas,
 * "só num mundo novo"; a especificação 08, seção 7, com as correções A1, B1, B2 e E1 da crítica). O passo novo das Ruínas, chamado no FIM do
 * {@code Estrada.place} (depois dos ganchos {@code DEPOIS}, a última linha antes do {@code return}), quando os blocos do chunk já estão
 * postos.
 * <ul>
 * <li>só no mundo com a {@link MarcaDasEstatuas} ligada (o mundo nascido nesta versão; os saves de antes ficam sem nenhuma);</li>
 * <li>as plantas vêm do mesmo {@code rodovias.plantasPerto} do {@code Construcao} (o cache) e o volume do {@code rodovias.volume(p,
 * planta.explosoes())}, só para o prédio que pode ter estátua ({@link PoleirosDasGargulas#podeTer}, {@link LugaresDosAnjos#podeTer});</li>
 * <li>os pontos vêm das contas puras ({@link PoleirosDasGargulas}, {@link LugaresDosAnjos}); só os cuja coluna é DESTE chunk: cada estátua
 * nasce uma única vez;</li>
 * <li><b>nenhum bloco muda</b>: o ponto se confirma lendo o chunk de cima para baixo na faixa dada (o apoio com a face de cima firme, 2
 * blocos de ar acima para a gárgula e 3 para o anjo, sem líquido; o fogo e a fogueira não são ar) e sem outra entidade já no chunk a
 * menos de 1,5. Sem lugar, sem estátua ("nada flutuando");</li>
 * <li>a criação: o tipo pelo {@code getOptional} (o registro tem o porco como padrão), o {@code create} (o molde do
 * {@code OceanMonumentPieces}), o UUID determinístico ({@link #uuid}), o {@code moveTo}, o {@code setPersistenceRequired}, a tag
 * {@value #MARCA} e o {@code addFreshEntity}, que no {@code WorldGenRegion} vira o NBT do {@code ProtoChunk}. Sem o
 * {@code finalizeSpawn}: o poleiro (a gárgula) e a origem (o anjo) são a própria posição no 1º tique do servidor. As Ruínas não usam
 * nenhuma classe do criaturas.</li>
 * </ul>
 * ⚑ O construtor e o {@code save} da entidade rodam na thread da geração (o risco 11.1): as classes das 3 não tocam em mapa estático nem em
 * evento no construtor nem no salvar.
 */
public final class EstatuasNoChunk {
	/** A tag de comando das estátuas postas pela geração. */
	public static final String MARCA = "devilsden_estatua";
	/** Os pontos até tanto fora do lote do prédio (o anjo diante da igreja, a calçada da praça). */
	public static final int MARGEM = 8;
	/** Nenhuma estátua a menos disto de outra entidade já no chunk. */
	public static final double ENTIDADE_PERTO = 1.5;

	/** As duas estátuas: o id do tipo (do mod criaturas), o ar acima do apoio e o número do tipo no UUID. */
	public enum Tipo {
		GARGULA(new ResourceLocation("devilsden_criaturas", "gargula"), 2, 0x6A5L),
		ANJO(new ResourceLocation("devilsden_criaturas", "anjo_adormecido"), 3, 0xA41L);

		public final ResourceLocation id;
		public final int ar;
		final long sal;

		Tipo(ResourceLocation id, int ar, long sal) {
			this.id = id;
			this.ar = ar;
			this.sal = sal;
		}
	}

	/** O que o passo lê do chunk (só leitura: o passo não tem como pôr bloco). */
	public interface LeitorDoChunk {
		/** O bloco em (x, y, z) tem a face de cima firme (o apoio)? */
		boolean apoioFirme(int x, int y, int z);

		/** O bloco em (x, y, z) é ar, sem líquido? */
		boolean livre(int x, int y, int z);

		/** Já há outra entidade no chunk a menos de 1,5 de (x + 0,5, y, z + 0,5)? */
		boolean ocupado(int x, int y, int z);
	}

	/** Quem cria a estátua confirmada (no jogo: o {@link #criar} e o {@code addFreshEntity}; no teste, a contagem). */
	@FunctionalInterface
	public interface Criador {
		boolean criar(Tipo tipo, int x, int y, int z, float giro, UUID uuid);
	}

	private static final AtomicLong NANOS = new AtomicLong();
	private static final AtomicInteger CHUNKS = new AtomicInteger();
	private static final AtomicInteger POSTAS = new AtomicInteger();
	private static volatile boolean semTipoAvisado;
	/** O relógio vai ao log a cada tantos chunks com plantas. */
	static final int RELOGIO_A_CADA = 1000;

	private EstatuasNoChunk() {
	}

	// ---------------------------------------------------------------- a conta pura (o EstatuasNoChunkTest)

	/**
	 * O UUID determinístico (a especificação 08, 7.3): o SplitMix64 sobre a semente do mundo, a posição e o tipo, com os bits da versão 4 e
	 * da variante IETF. A mesma semente dá a mesma cara no mesmo lugar (os roteiros de fotos se repetem).
	 */
	public static UUID uuid(long semente, int x, int y, int z, Tipo tipo) {
		long a = misturar(semente ^ misturar(((long) x << 32) ^ (z & 0xFFFFFFFFL)) ^ ((long) y * 0x9E3779B97F4A7C15L) ^ tipo.sal);
		long b = misturar(a ^ 0xD1B54A32D192ED03L ^ semente * 31L ^ tipo.sal << 17);
		a = a & ~0xF000L | 0x4000L;
		b = b & 0x3FFFFFFFFFFFFFFFL | 0x8000000000000000L;
		return new UUID(a, b);
	}

	static long misturar(long z) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** A coluna (x, z) é deste chunk? */
	public static boolean noChunk(int x, int z, int x0, int z0) {
		return x >= x0 && x <= x0 + 15 && z >= z0 && z <= z0 + 15;
	}

	/**
	 * Os pés da estátua no ponto: de {@code yAte} para baixo até {@code yDe}, o 1º y com o apoio firme embaixo e {@code ar} blocos livres;
	 * {@code Integer.MIN_VALUE} se nenhum serve.
	 */
	public static int pes(LeitorDoChunk leitor, PontoDeEstatua p, int ar) {
		for (int y = p.yAte(); y >= p.yDe(); y--) {
			if (!leitor.apoioFirme(p.x(), y - 1, p.z())) {
				continue;
			}
			boolean livre = true;
			for (int k = 0; k < ar && livre; k++) {
				livre = leitor.livre(p.x(), y + k, p.z());
			}
			if (livre) {
				return y;
			}
		}
		return Integer.MIN_VALUE;
	}

	/** Põe as estátuas de um tipo cujos pontos caem neste chunk; devolve quantas foram criadas. */
	public static int colocar(long semente, int x0, int z0, Tipo tipo, List<PontoDeEstatua> pontos, LeitorDoChunk leitor, Criador criador) {
		int n = 0;
		for (PontoDeEstatua p : pontos) {
			if (!noChunk(p.x(), p.z(), x0, z0)) {
				continue;
			}
			int y = pes(leitor, p, tipo.ar);
			if (y == Integer.MIN_VALUE || leitor.ocupado(p.x(), y, p.z())) {
				continue;
			}
			if (criador.criar(tipo, p.x(), y, p.z(), p.giro(), uuid(semente, p.x(), y, p.z(), tipo))) {
				n++;
			}
		}
		return n;
	}

	// ---------------------------------------------------------------- no mundo

	/** O passo do {@code Estrada.place}: as estátuas deste chunk. Diz se pôs alguma. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!MarcaDasEstatuas.ligadas(level.getLevel())) {
			return false;
		}
		List<Planta> plantas = rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15);
		if (plantas.isEmpty()) {
			return false;
		}
		long t0 = System.nanoTime();
		List<PontoDeEstatua> gargulas = new ArrayList<>();
		List<PontoDeEstatua> anjos = new ArrayList<>();
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				boolean g = PoleirosDasGargulas.podeTer(p);
				boolean a = LugaresDosAnjos.podeTer(p);
				if (!g && !a || !p.encosta(x0, z0, x0 + 15, z0 + 15, MARGEM)) {
					continue;
				}
				Volume v = rodovias.volume(p, planta.explosoes());
				if (g) {
					gargulas.addAll(PoleirosDasGargulas.pontos(p, v));
				}
				if (a) {
					anjos.addAll(LugaresDosAnjos.pontos(p, v));
				}
			}
		}
		int postas = 0;
		if (!gargulas.isEmpty() || !anjos.isEmpty()) {
			LeitorDoChunk leitor = leitor(level);
			Criador criador = criador(level);
			postas += colocar(level.getSeed(), x0, z0, Tipo.GARGULA, gargulas, leitor, criador);
			postas += colocar(level.getSeed(), x0, z0, Tipo.ANJO, anjos, leitor, criador);
		}
		relogio(System.nanoTime() - t0, postas);
		return postas > 0;
	}

	/**
	 * A PORTA DOS CEMITÉRIOS (a especificação 08, quadro, item 11): o gerador dos cemitérios da rota nova, quando vier, chama daqui para pôr
	 * um anjo nos pés {@code pes} (já conferidos por ele), com o giro dado. Devolve se pôs.
	 */
	public static boolean anjoEm(WorldGenLevel level, BlockPos pes, float giro) {
		if (!MarcaDasEstatuas.ligadas(level.getLevel())) {
			return false;
		}
		return criador(level).criar(Tipo.ANJO, pes.getX(), pes.getY(), pes.getZ(), giro, uuid(level.getSeed(), pes.getX(), pes.getY(), pes.getZ(),
				Tipo.ANJO));
	}

	/** O leitor sobre o chunk da geração (só leitura). */
	public static LeitorDoChunk leitor(WorldGenLevel level) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		return new LeitorDoChunk() {
			@Override
			public boolean apoioFirme(int x, int y, int z) {
				if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
					return false;
				}
				pos.set(x, y, z);
				BlockState b = level.getBlockState(pos);
				return b.getFluidState().isEmpty() && b.isFaceSturdy(level, pos, Direction.UP);
			}

			@Override
			public boolean livre(int x, int y, int z) {
				if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
					return false;
				}
				pos.set(x, y, z);
				BlockState b = level.getBlockState(pos);
				return b.isAir() && b.getFluidState().isEmpty();
			}

			@Override
			public boolean ocupado(int x, int y, int z) {
				return entidadePerto(level, x + 0.5, y, z + 0.5);
			}
		};
	}

	/** Já há entidade a menos de 1,5 no chunk (o NBT do {@code ProtoChunk}; no mundo pronto, a busca do jogo)? */
	static boolean entidadePerto(WorldGenLevel level, double x, double y, double z) {
		double r2 = ENTIDADE_PERTO * ENTIDADE_PERTO;
		ChunkAccess chunk = level.getChunk(((int) Math.floor(x)) >> 4, ((int) Math.floor(z)) >> 4);
		if (chunk instanceof ProtoChunk proto) {
			for (CompoundTag t : proto.getEntities()) {
				ListTag p = t.getList("Pos", Tag.TAG_DOUBLE);
				if (p.size() == 3) {
					double dx = p.getDouble(0) - x;
					double dy = p.getDouble(1) - y;
					double dz = p.getDouble(2) - z;
					if (dx * dx + dy * dy + dz * dz < r2) {
						return true;
					}
				}
			}
			return false;
		}
		if (level instanceof ServerLevel sl) {
			return !sl.getEntities((Entity) null, new net.minecraft.world.phys.AABB(x - ENTIDADE_PERTO, y - ENTIDADE_PERTO, z - ENTIDADE_PERTO,
					x + ENTIDADE_PERTO, y + ENTIDADE_PERTO, z + ENTIDADE_PERTO), e -> e.distanceToSqr(x, y, z) < r2).isEmpty();
		}
		return false;
	}

	/** O criador do jogo: a entidade pelo {@link #criar} e o {@code addFreshEntity} do nível (na geração, o NBT do chunk). */
	public static Criador criador(WorldGenLevel level) {
		return (tipo, x, y, z, giro, u) -> {
			Entity e = criar(level.getLevel(), tipo, x + 0.5, y, z + 0.5, giro, u);
			return e != null && level.addFreshEntity(e);
		};
	}

	/**
	 * Cria a estátua (sem pôr no mundo): o tipo pelo {@code getOptional}, o UUID, a posição e o giro, a persistência e a marca. Null se o
	 * tipo não existe (sem o mod criaturas: vai ao log uma vez). Os GameTests usam este mesmo caminho.
	 */
	@Nullable
	public static Entity criar(ServerLevel level, Tipo tipo, double x, double y, double z, float giro, UUID u) {
		Optional<EntityType<?>> t = BuiltInRegistries.ENTITY_TYPE.getOptional(tipo.id);
		if (t.isEmpty()) {
			if (!semTipoAvisado) {
				semTipoAvisado = true;
				DevilsDenRuinas.LOGGER.warn("[estatuas] o tipo {} não está no registro (sem o mod criaturas?): nenhuma estátua", tipo.id);
			}
			return null;
		}
		Entity e = t.get().create(level);
		if (e == null) {
			return null;
		}
		e.setUUID(u);
		e.moveTo(x, y, z, giro, 0.0F);
		e.setYHeadRot(giro);
		if (e instanceof LivingEntity le) {
			le.setYBodyRot(giro);
		}
		if (e instanceof Mob m) {
			m.setPersistenceRequired();
		}
		e.addTag(MARCA);
		return e;
	}

	/** O relógio do passo (a especificação 08, seção 10): a soma do tempo e as estátuas postas a cada 1.000 chunks com plantas. */
	static void relogio(long nanos, int postas) {
		NANOS.addAndGet(nanos);
		POSTAS.addAndGet(postas);
		if (CHUNKS.incrementAndGet() % RELOGIO_A_CADA == 0) {
			long soma = NANOS.getAndSet(0L);
			int n = POSTAS.getAndSet(0);
			DevilsDenRuinas.LOGGER.info("[estatuas] {}", String.format(Locale.ROOT, "o passo: média %.4f ms por chunk em %d chunks com plantas; %d"
					+ " estátuas postas", soma / 1e6 / RELOGIO_A_CADA, RELOGIO_A_CADA, n));
		}
	}
}
