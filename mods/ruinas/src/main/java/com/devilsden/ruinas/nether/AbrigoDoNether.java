package com.devilsden.ruinas.nether;

import static com.devilsden.ruinas.nether.ParametrosDoNether.*;

import java.util.List;

import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.terra.NoiteDoNether;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import org.jetbrains.annotations.Nullable;

/**
 * O ABRIGO DE UM MOB DO NETHER À NOITE (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, a seção 3.3, com as correções dos
 * críticos). Um critério BARATO do lugar, não a planta do prédio (refazer uma planta custa de 295 a 752 ms, medido em 26/11/2026): "um teto
 * acima e o céu longe".
 * <ol>
 * <li>o chunk tica entidade ({@code isPositionEntityTicking}) antes de ler bloco;</li>
 * <li>o TETO: o mapa de alturas {@code MOTION_BLOCKING} acima da cabeça do tipo; o vidro NÃO protege (deixa a luz do céu passar: o
 * {@code AbstractGlassBlock.propagatesSkylightDown}, e o item 3 recusa);</li>
 * <li>o CÉU LONGE: a luz do céu no lugar até {@link ParametrosDoNether#ABRIGO_CEU_MAX} (12: pelo menos 3 blocos de corredor coberto até o
 * céu aberto; a luz do céu crua não muda com a hora);</li>
 * <li>a mais de 16 de todo jogador; a 2 ou mais de outro abrigo reservado; fora dos lugares recusados nesta noite;</li>
 * <li>só então, na candidata, o chão do jogo ({@code NaturalSpawner.isSpawnPositionOk} ON_GROUND, o {@link LugarDoNether#serve}) e a caixa
 * livre; nada de fogo, lava nem fogueira acesa nos pés.</li>
 * </ol>
 * A nota (menor é melhor): a luz do céu primeiro, depois a distância; o piglin ganha 1 dentro do disco do povoado ("para dentro dos
 * assentamentos"), o lugar com luz de bloco ≥ 8 ganha 1. Cada coluna se lê de pés + 8 a pés - 8, abaixo do mapa de alturas (no máximo 17
 * células).
 */
public final class AbrigoDoNether {
	/** Uma candidata: os pés, a nota, a luz do céu e a de bloco. */
	public record Candidato(BlockPos pes, double nota, int ceu, int bloco) {
	}

	private AbrigoDoNether() {
	}

	// ---------------------------------------------------------------- a conta pura (o AbrigoDoNetherTest)

	/** O lugar serve, pelos números? */
	public static boolean serve(int luzDoCeu, boolean teto, double distAoJogadorMaisPerto, double distAReservaMaisPerto) {
		return teto && luzDoCeu <= ABRIGO_CEU_MAX && distAoJogadorMaisPerto >= ABRIGO_LONGE_DO_JOGADOR && distAReservaMaisPerto >= ABRIGO_ENTRE;
	}

	/** O teto: o mapa de alturas (o y do 1º bloco livre acima do último que bloqueia) acima da cabeça do tipo. */
	public static boolean teto(int alturaDoMapa, int pesY, double alturaDoTipo) {
		return alturaDoMapa > pesY + (int) Math.ceil(alturaDoTipo);
	}

	/** A nota (menor é melhor): a luz do céu, a distância; o disco do piglin e a luz de bloco ≥ 8 valem 1 de céu cada. */
	public static double nota(int luzDoCeu, double distAoMob, boolean piglinNoDisco, int luzDeBloco) {
		double n = luzDoCeu * 100.0 + distAoMob;
		if (piglinNoDisco) {
			n -= 100.0;
		}
		if (luzDeBloco >= 8) {
			n -= 100.0;
		}
		return n;
	}

	/** A caixa cabe no vão (a largura e a altura em blocos inteiros)? */
	public static boolean cabe(double largura, double altura, int vaoLargura, int vaoAltura) {
		return largura <= vaoLargura && altura <= vaoAltura;
	}

	/** A faixa da coluna: {de, ate}, de cima para baixo: de min(pés + 8, mapa - 1) a max(pés - 8, mínimo + 1). No máximo 17 células. */
	public static int[] faixa(int pesY, int alturaDoMapa, int minimo) {
		int de = Math.min(pesY + ABRIGO_FAIXA, alturaDoMapa - 1);
		int ate = Math.max(pesY - ABRIGO_FAIXA, minimo + 1);
		return new int[] {de, ate};
	}

	// ---------------------------------------------------------------- as colunas de uma busca (a revisão da busca, 03/12/2026)

	/**
	 * A GRADE da busca: as colunas (x, z) com {@code x ≡ fx} e {@code z ≡ fz} (mód. {@link ParametrosDoNether#ABRIGO_PASSO}) a até
	 * {@link ParametrosDoNether#ABRIGO_RAIO} de (bx, bz), da mais perto à mais longe, sem a própria (bx, bz). Devolve os pares juntos: {x0, z0,
	 * x1, z1, ...}. Com o passo 5, todo quadrado de 5 x 5 colunas tem exatamente uma coluna de cada fase: o cômodo de 5 x 5 inteiro dentro do
	 * disco nunca escapa (antes, 12 colunas sorteadas: a chance de errar o miolo de 5 x 5 a 10 blocos era de ~70% por busca). A fase muda a
	 * cada busca (sorteada), e buscas seguidas olham colunas diferentes.
	 */
	public static int[] grade(int bx, int bz, int fx, int fz) {
		int passo = ABRIGO_PASSO;
		int r = ABRIGO_RAIO;
		int x0 = bx - r + Math.floorMod(fx - (bx - r), passo);
		int z0 = bz - r + Math.floorMod(fz - (bz - r), passo);
		int n = 0;
		long[] chaves = new long[(2 * r / passo + 2) * (2 * r / passo + 2)];
		for (int x = x0; x <= bx + r; x += passo) {
			for (int z = z0; z <= bz + r; z += passo) {
				int dx = x - bx;
				int dz = z - bz;
				int d2 = dx * dx + dz * dz;
				if (d2 == 0 || d2 > r * r) {
					continue;
				}
				// a chave ordena pela distância; o índice (dx, dz) vai nos bits de baixo
				chaves[n++] = ((long) d2 << 32) | ((long) (dx + 512) << 16) | (dz + 512);
			}
		}
		java.util.Arrays.sort(chaves, 0, n);
		int[] xz = new int[2 * n];
		for (int k = 0; k < n; k++) {
			xz[2 * k] = bx + (int) ((chaves[k] >>> 16) & 0xFFFF) - 512;
			xz[2 * k + 1] = bz + (int) (chaves[k] & 0xFFFF) - 512;
		}
		return xz;
	}

	/**
	 * As colunas em volta de uma PISTA (o lugar que um vizinho achou): o próprio lugar (a reserva pode ter soltado) e as 8 a 2 blocos (o
	 * vizinho reservado fica a 2 ou mais: {@link ParametrosDoNether#ABRIGO_ENTRE}). Num cômodo de 5 x 5, de qualquer coluna dele, pelo menos
	 * uma das 8 cai dentro (em cada eixo, o +2 ou o -2 fica no cômodo).
	 */
	public static final int[][] EM_VOLTA_DA_PISTA = {{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}, {2, 2}, {-2, -2}, {2, -2}, {-2, 2}};

	// ---------------------------------------------------------------- no mundo

	/**
	 * A melhor candidata da coluna (x, z) para o mob, ou null. {@code celulas[0]} soma as células lidas (o orçamento do condutor). Os
	 * {@code recusados} são os lugares que não deram nesta noite.
	 */
	@Nullable
	public static Candidato melhorDaColuna(ServerLevel level, Mob mob, int x, int z, List<Povoado> discos, List<BlockPos> recusados,
			int[] celulas) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, mob.getBlockY(), z);
		if (!level.isPositionEntityTicking(p)) {
			celulas[0]++;
			return null;
		}
		EntityType<?> tipo = mob.getType();
		int mapa = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
		int[] f = faixa(mob.getBlockY(), mapa, level.getMinBuildHeight());
		boolean piglinNoDisco = mob instanceof Piglin && PopulacaoDoNether.cidadeEm(x + 0.5, z + 0.5, discos) != null;
		Candidato melhor = null;
		for (int y = f[0]; y >= f[1]; y--) {
			celulas[0]++;
			if (!teto(mapa, y, tipo.getHeight())) {
				continue;
			}
			p.set(x, y, z);
			int ceu = level.getBrightness(LightLayer.SKY, p.above());
			if (ceu > ABRIGO_CEU_MAX) {
				continue;
			}
			// o barato passou: a candidata
			double distJ = Math.sqrt(distJogador(level, x + 0.5, y, z + 0.5));
			if (!serve(ceu, true, distJ, NoiteDoNether.abrigoOcupadoPerto(level, p, ABRIGO_ENTRE, mob) ? 0.0 : ABRIGO_ENTRE)
					|| recusado(recusados, p) || perigoNosPes(level, p) || !LugarDoNether.serve(level, p, tipo)) {
				continue;
			}
			int bloco = level.getBrightness(LightLayer.BLOCK, p);
			double dist = Math.sqrt(mob.distanceToSqr(x + 0.5, y, z + 0.5));
			double n = nota(ceu, dist, piglinNoDisco, bloco);
			if (melhor == null || n < melhor.nota()) {
				melhor = new Candidato(p.immutable(), n, ceu, bloco);
			}
		}
		return melhor;
	}

	/** O lugar reservado ainda serve (o teto e o céu, uma vez por segundo, para o ABRIGADO: o jogador quebrou o teto, abriu a parede)? */
	public static boolean aindaServe(ServerLevel level, Mob mob, BlockPos lugar) {
		if (!level.isPositionEntityTicking(lugar)) {
			return true;
		}
		int mapa = level.getHeight(Heightmap.Types.MOTION_BLOCKING, lugar.getX(), lugar.getZ());
		return teto(mapa, lugar.getY(), mob.getType().getHeight()) && level.getBrightness(LightLayer.SKY, lugar.above()) <= ABRIGO_CEU_MAX;
	}

	/** A distância (3D) ao jogador mais perto que não é espectador (o abrigo não fica na base nem no cômodo dele). */
	static double distJogador(ServerLevel level, double x, double y, double z) {
		double min = Double.MAX_VALUE;
		for (ServerPlayer j : level.players()) {
			if (!j.isSpectator()) {
				min = Math.min(min, j.distanceToSqr(x, y, z));
			}
		}
		return min;
	}

	static boolean recusado(List<BlockPos> recusados, BlockPos p) {
		for (BlockPos r : recusados) {
			if (r.distSqr(p) < 2.0 * 2.0) {
				return true;
			}
		}
		return false;
	}

	/** Fogo, lava ou fogueira acesa nos pés (a regra simples: a J4 e as fontes de calor das criaturas não se leem daqui). */
	static boolean perigoNosPes(ServerLevel level, BlockPos p) {
		BlockState s = level.getBlockState(p);
		return s.is(BlockTags.FIRE) || !level.getFluidState(p).isEmpty() || CampfireBlock.isLitCampfire(s)
				|| CampfireBlock.isLitCampfire(level.getBlockState(p.below()));
	}
}
