package com.devilsden.criaturas.blocos;

import java.util.List;

import com.devilsden.criaturas.DevilsDenCriaturas;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * OS BLOCOS DAS LUZES QUE APAGAM (a J4 dos ajustes da Alpha, 26/11/2026; o pedido do dono de 22/11/2026: "as tochas apagam na chuva e
 * apagam depois de algum tempo"): os primeiros blocos do mod das criaturas. Nenhum tem item (o que sobra da luz não se guarda inteiro) e
 * nenhum é gerado ("nada gerado aceso"): só o relógio ({@code goals/abrigo/LuzesQueApagam}) os põe no mundo.
 * <ul>
 * <li>a TOCHA BAIXA (a D5): nos últimos 20 a 40 s, a chama baixa, a luz 10 (a da tocha é 14); a das almas, a luz 6 (a dela é 10; PROPOSTA:
 * os mesmos −4). No chão e na parede, com a face;</li>
 * <li>a TOCHA QUEIMADA (a D3): o toco, a luz 0, no chão e na parede; quebrada, um graveto (a tabela de loot);</li>
 * <li>a LANTERNA APAGADA (a D7): a lanterna do jogo com a luz 0 (pendurada ou no chão); quebrada com a picareta, as 8 pepitas de ferro e
 * um graveto (PROPOSTA).</li>
 * </ul>
 * As de parede usam a tabela de loot e o nome das do chão (o molde do jogo: a {@code WALL_TORCH} solta como a {@code TORCH}). Os números
 * são PROPOSTA; a textura, por código ({@code lab/gera_tochas.py}).
 */
public final class BlocosDasLuzes {
	/** A luz da chama baixa (a tocha comum: 14 → 10) e a da das almas (10 → 6). */
	public static final int LUZ_DA_BAIXA = 10;
	public static final int LUZ_DA_BAIXA_DAS_ALMAS = 6;

	public static final Block TOCHA_BAIXA = new TochaBaixa(BlockBehaviour.Properties.copy(Blocks.TORCH).lightLevel(s -> LUZ_DA_BAIXA),
			ParticleTypes.SMALL_FLAME);
	public static final Block TOCHA_BAIXA_PAREDE = new TochaBaixaNaParede(BlockBehaviour.Properties.copy(Blocks.WALL_TORCH).lightLevel(
			s -> LUZ_DA_BAIXA).dropsLike(TOCHA_BAIXA), ParticleTypes.SMALL_FLAME, TOCHA_BAIXA);
	public static final Block TOCHA_BAIXA_ALMAS = new TochaBaixa(BlockBehaviour.Properties.copy(Blocks.SOUL_TORCH).lightLevel(
			s -> LUZ_DA_BAIXA_DAS_ALMAS), ParticleTypes.SOUL_FIRE_FLAME);
	public static final Block TOCHA_BAIXA_ALMAS_PAREDE = new TochaBaixaNaParede(BlockBehaviour.Properties.copy(Blocks.SOUL_WALL_TORCH)
			.lightLevel(s -> LUZ_DA_BAIXA_DAS_ALMAS).dropsLike(TOCHA_BAIXA_ALMAS), ParticleTypes.SOUL_FIRE_FLAME, TOCHA_BAIXA_ALMAS);
	public static final Block TOCHA_QUEIMADA = new TochaQueimada(BlockBehaviour.Properties.copy(Blocks.TORCH).lightLevel(s -> 0));
	public static final Block TOCHA_QUEIMADA_PAREDE = new TochaQueimadaNaParede(BlockBehaviour.Properties.copy(Blocks.WALL_TORCH).lightLevel(
			s -> 0).dropsLike(TOCHA_QUEIMADA), TOCHA_QUEIMADA);
	public static final Block LANTERNA_APAGADA = new LanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN).lightLevel(s -> 0));

	/** Todos, na ordem do registro (a camada recortada do cliente, os testes). */
	public static final List<Block> TODOS = List.of(TOCHA_BAIXA, TOCHA_BAIXA_PAREDE, TOCHA_BAIXA_ALMAS, TOCHA_BAIXA_ALMAS_PAREDE,
			TOCHA_QUEIMADA, TOCHA_QUEIMADA_PAREDE, LANTERNA_APAGADA);

	private static boolean registrados;

	private BlocosDasLuzes() {
	}

	/** O registro (no {@code onInitialize}, pelo {@code MetasDoAbrigo.iniciar}: o registro congela depois). */
	public static void registrar() {
		if (registrados) {
			return;
		}
		registrados = true;
		registrar("tocha_baixa", TOCHA_BAIXA);
		registrar("tocha_baixa_parede", TOCHA_BAIXA_PAREDE);
		registrar("tocha_baixa_almas", TOCHA_BAIXA_ALMAS);
		registrar("tocha_baixa_almas_parede", TOCHA_BAIXA_ALMAS_PAREDE);
		registrar("tocha_queimada", TOCHA_QUEIMADA);
		registrar("tocha_queimada_parede", TOCHA_QUEIMADA_PAREDE);
		registrar("lanterna_apagada", LANTERNA_APAGADA);
	}

	private static void registrar(String nome, Block bloco) {
		Registry.register(BuiltInRegistries.BLOCK, DevilsDenCriaturas.id(nome), bloco);
	}

	/** A chama baixa (as 4: no chão e na parede, a comum e a das almas)? */
	public static boolean baixa(Block b) {
		return b == TOCHA_BAIXA || b == TOCHA_BAIXA_PAREDE || b == TOCHA_BAIXA_ALMAS || b == TOCHA_BAIXA_ALMAS_PAREDE;
	}

	/** A tocha queimada (no chão ou na parede)? */
	public static boolean queimada(Block b) {
		return b == TOCHA_QUEIMADA || b == TOCHA_QUEIMADA_PAREDE;
	}
}
