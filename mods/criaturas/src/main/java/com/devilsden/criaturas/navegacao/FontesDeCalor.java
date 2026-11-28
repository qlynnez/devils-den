package com.devilsden.criaturas.navegacao;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * AS FONTES DE CALOR perto dela (a V4, pacote 2; o plano da Alpha, 2.1 "As fraquezas"): as fogueiras ACESAS (a do jogo e a das almas: a
 * entidade de bloco {@code CAMPFIRE}) num cubo em volta dela e outro em volta do alvo, refeita a cada {@link #REFAZ_A_CADA} tiques, no fio do
 * servidor. A varredura lê as entidades de bloco dos chunks já carregados ({@code getChunkNow}: nenhum chunk carrega por causa dela), não os
 * blocos um a um: o cubo de 25 custa menos que o de 13 do plano bloco a bloco.
 * <p>
 * A lava, o magma e o fogo do chão não entram aqui: não têm raio (o avaliador os fecha só no contato, pelos custos da criatura).
 */
public final class FontesDeCalor {
	/** A cada quantos tiques a lista se refaz. */
	public static final int REFAZ_A_CADA = 10;
	/** Meio lado do cubo varrido em volta dela e do alvo (o cubo de 25 blocos). */
	public static final int MEIO_LADO = 12;

	private final List<BlockPos> fogueiras = new ArrayList<>();
	/** O tique da última varredura; {@link Long#MIN_VALUE}: nunca varreu. */
	private long feitaEm = Long.MIN_VALUE;
	@Nullable
	private BlockPos centroDela;
	@Nullable
	private BlockPos centroDoAlvo;
	/** O cubo do alvo foi varrido na última vez (a 7ª onda, 22/11/2026: antes, só com o alvo a ≥ 12 blocos dela, pela distância comum). */
	private boolean cuboDoAlvo;
	/** A medida (a revisão independente, 21/11/2026): quantas varreduras, e o tempo delas. */
	private int varreduras;
	private long nanosDeVarrer;
	private int varredurasDoDestino;
	/** Os destinos varridos desde a última varredura (os cubos deles estão na lista até ela se refazer). */
	private final List<BlockPos> destinosVarridos = new ArrayList<>();

	/** As fogueiras acesas da última varredura (não mexa na lista). */
	public List<BlockPos> fogueiras() {
		return this.fogueiras;
	}

	/** Quantas vezes a lista se refez (o GameTest {@code asFontesSeRefazemACada10Tiques} e o {@code [medida]}). */
	public int varreduras() {
		return this.varreduras;
	}

	/** Quantas vezes a lista ganhou as fogueiras do cubo do destino de uma busca longe dela e do alvo (o {@code [medida]}). */
	public int varredurasDoDestino() {
		return this.varredurasDoDestino;
	}

	/** O tempo médio de uma varredura, em microssegundos. */
	public double mediaMicros() {
		return this.varreduras == 0 ? 0.0 : this.nanosDeVarrer / 1000.0 / this.varreduras;
	}

	/**
	 * Refaz a lista na 1ª vez, se passaram {@link #REFAZ_A_CADA} tiques, ou se o alvo mudou de lugar mais de 4 blocos. A 1ª vez é a conta à
	 * parte: o "agora − {@code Long.MIN_VALUE}" estoura para negativo, e ela sem alvo e sem caminho (a encenada parada no olhar, a recém-nascida
	 * que só ronda) nunca varria até a 1ª busca de caminho: no raio de uma fogueira, o {@code calorAqui} dava nada (o trem da junção 34,
	 * 28/11/2026, os GameTests do recuo no raio).
	 */
	public void atualizar(ServerLevel level, BlockPos dela, @Nullable BlockPos alvo) {
		long agora = level.getGameTime();
		boolean alvoMudou = alvo != null && (this.centroDoAlvo == null || !alvo.closerThan(this.centroDoAlvo, 4.0));
		if (this.feitaEm != Long.MIN_VALUE && agora - this.feitaEm < REFAZ_A_CADA && !alvoMudou) {
			return;
		}
		this.refazer(level, dela, alvo);
	}

	/** Refaz a lista agora. */
	public void refazer(ServerLevel level, BlockPos dela, @Nullable BlockPos alvo) {
		long t0 = System.nanoTime();
		this.feitaEm = level.getGameTime();
		this.centroDela = dela.immutable();
		this.centroDoAlvo = alvo == null ? null : alvo.immutable();
		this.fogueiras.clear();
		this.destinosVarridos.clear();
		varrer(level, dela, this.fogueiras);
		// o cubo do alvo sempre que ele passa de MEIO_LADO - RAIO_MAX - 2 = 4 blocos dela (Chebyshev): as contas que leem a lista olham até 8
		// blocos em volta de onde ele está (a fogueira que fecha o caminho perto dele, raio + 2; o lugar de sair do cavar, ±2 com o raio até
		// 6). Antes, só a ≥ 12 (a distância comum): com ele a 9 dela, a fogueira 4 além dele ficava fora das duas listas (a 7ª onda, o item 4)
		this.cuboDoAlvo = alvo != null && chebyshev(alvo, dela) > MEIO_LADO - CustosDoCaminho.RAIO_MAX - 2;
		if (this.cuboDoAlvo) {
			varrer(level, alvo, this.fogueiras);
		}
		this.varreduras++;
		this.nanosDeVarrer += System.nanoTime() - t0;
	}

	/**
	 * O DESTINO de uma busca longe dela e do alvo (a pista da PROCURA, o recuo, o rondar; a 2ª onda da revisão independente, 21/11/2026, a
	 * regressão do centro único): a lista ganha também as fogueiras acesas do cubo do destino, sem mudar o centro nem o relógio (a lista se
	 * refaz pelo tempo, como antes, e os cubos dos destinos saem com ela; a busca seguinte os pede de novo). Nada a fazer se o cubo dela, o do
	 * alvo ou o de um destino já varrido cobre o destino com a folga do maior raio + 2 (o {@link #cobre}).
	 */
	public void incluirDestino(ServerLevel level, @Nullable BlockPos destino) {
		if (destino == null || cobre(this.centroDela, destino) || (this.cuboDoAlvo && cobre(this.centroDoAlvo, destino))) {
			return;
		}
		for (BlockPos d : this.destinosVarridos) {
			if (cobre(d, destino)) {
				return;
			}
		}
		varrer(level, destino, this.fogueiras);
		this.destinosVarridos.add(destino.immutable());
		this.varredurasDoDestino++;
	}

	/** A distância de Chebyshev (o maior dos três eixos). */
	static int chebyshev(BlockPos a, BlockPos b) {
		return Math.max(Math.abs(a.getX() - b.getX()), Math.max(Math.abs(a.getY() - b.getY()), Math.abs(a.getZ() - b.getZ())));
	}

	/**
	 * O cubo de {@code centro} cobre as fogueiras que contam perto de {@code p}: a folga do maior raio + 2, a mesma do {@link #refazer} (a
	 * fogueira que fecha o caminho perto dele e o lugar de sair do cavar, a ±2 dele com o raio até 6). Antes, só a folga do maior raio (6):
	 * o destino a 5 ou 6 do centro dela ficava sem o cubo próprio, e a fogueira a 7 ou 8 além dele, fora da lista (a 8ª onda da revisão,
	 * 22/11/2026, o item 8).
	 */
	static boolean cobre(@Nullable BlockPos centro, BlockPos p) {
		if (centro == null) {
			return false;
		}
		int d = Math.max(Math.abs(p.getX() - centro.getX()), Math.max(Math.abs(p.getY() - centro.getY()), Math.abs(p.getZ() - centro.getZ())));
		return d <= MEIO_LADO - CustosDoCaminho.RAIO_MAX - 2;
	}

	/** A fogueira acesa mais perto de {@code pos} a ≤ {@code raio} blocos (o meio das células), ou null. */
	@Nullable
	public BlockPos dentro(BlockPos pos, int raio) {
		BlockPos melhor = null;
		long melhorD = Long.MAX_VALUE;
		for (BlockPos f : this.fogueiras) {
			if (CustosDoCaminho.dentroDoRaio(pos.getX(), pos.getY(), pos.getZ(), f.getX(), f.getY(), f.getZ(), raio)) {
				long d = (long) pos.distManhattan(f);
				if (d < melhorD) {
					melhorD = d;
					melhor = f;
				}
			}
		}
		return melhor;
	}

	/** As fogueiras acesas no cubo de {@link #MEIO_LADO} em volta de {@code centro}, só nos chunks carregados. */
	static void varrer(ServerLevel level, BlockPos centro, List<BlockPos> saida) {
		int x0 = centro.getX() - MEIO_LADO;
		int x1 = centro.getX() + MEIO_LADO;
		int y0 = centro.getY() - MEIO_LADO;
		int y1 = centro.getY() + MEIO_LADO;
		int z0 = centro.getZ() - MEIO_LADO;
		int z1 = centro.getZ() + MEIO_LADO;
		for (int cx = SectionPos.blockToSectionCoord(x0); cx <= SectionPos.blockToSectionCoord(x1); cx++) {
			for (int cz = SectionPos.blockToSectionCoord(z0); cz <= SectionPos.blockToSectionCoord(z1); cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) {
					continue;
				}
				for (BlockEntity be : chunk.getBlockEntities().values()) {
					if (be.getType() != BlockEntityType.CAMPFIRE) {
						continue;
					}
					BlockPos p = be.getBlockPos();
					if (p.getX() < x0 || p.getX() > x1 || p.getY() < y0 || p.getY() > y1 || p.getZ() < z0 || p.getZ() > z1) {
						continue;
					}
					if (CampfireBlock.isLitCampfire(chunk.getBlockState(p)) && !saida.contains(p)) {
						saida.add(p.immutable());
					}
				}
			}
		}
	}
}
