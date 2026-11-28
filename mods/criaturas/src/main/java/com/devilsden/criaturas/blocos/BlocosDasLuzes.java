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
 * <p>
 * ⚑ <b>Cada bloco se registra na hora em que nasce</b> (o molde do {@code Blocks} do jogo): o {@code dropsLike} da de parede chama o
 * {@code getLootTable()} da do chão, que GUARDA o nome da tabela na 1ª chamada; antes do registro, o nome é o do ar
 * ({@code minecraft:blocks/air}, sem loot), para sempre. Na 1ª versão o registro vinha depois, e a queimada não soltava o graveto (o GameTest
 * do graveto no cliente, 27/11/2026).
 */
public final class BlocosDasLuzes {
	/** A luz da chama baixa (a tocha comum: 14 → 10) e a da das almas (10 → 6). */
	public static final int LUZ_DA_BAIXA = 10;
	public static final int LUZ_DA_BAIXA_DAS_ALMAS = 6;

	public static final Block TOCHA_BAIXA = bloco("tocha_baixa", new TochaBaixa(BlockBehaviour.Properties.copy(Blocks.TORCH).lightLevel(
			s -> LUZ_DA_BAIXA), ParticleTypes.SMALL_FLAME));
	public static final Block TOCHA_BAIXA_PAREDE = bloco("tocha_baixa_parede", new TochaBaixaNaParede(BlockBehaviour.Properties.copy(
			Blocks.WALL_TORCH).lightLevel(s -> LUZ_DA_BAIXA).dropsLike(TOCHA_BAIXA), ParticleTypes.SMALL_FLAME, TOCHA_BAIXA));
	public static final Block TOCHA_BAIXA_ALMAS = bloco("tocha_baixa_almas", new TochaBaixa(BlockBehaviour.Properties.copy(Blocks.SOUL_TORCH)
			.lightLevel(s -> LUZ_DA_BAIXA_DAS_ALMAS), ParticleTypes.SOUL_FIRE_FLAME));
	public static final Block TOCHA_BAIXA_ALMAS_PAREDE = bloco("tocha_baixa_almas_parede", new TochaBaixaNaParede(BlockBehaviour.Properties
			.copy(Blocks.SOUL_WALL_TORCH).lightLevel(s -> LUZ_DA_BAIXA_DAS_ALMAS).dropsLike(TOCHA_BAIXA_ALMAS), ParticleTypes.SOUL_FIRE_FLAME,
			TOCHA_BAIXA_ALMAS));
	public static final Block TOCHA_QUEIMADA = bloco("tocha_queimada", new TochaQueimada(BlockBehaviour.Properties.copy(Blocks.TORCH)
			.lightLevel(s -> 0)));
	public static final Block TOCHA_QUEIMADA_PAREDE = bloco("tocha_queimada_parede", new TochaQueimadaNaParede(BlockBehaviour.Properties.copy(
			Blocks.WALL_TORCH).lightLevel(s -> 0).dropsLike(TOCHA_QUEIMADA), TOCHA_QUEIMADA));
	public static final Block LANTERNA_APAGADA = bloco("lanterna_apagada", new LanternBlock(BlockBehaviour.Properties.copy(Blocks.LANTERN)
			.lightLevel(s -> 0)));

	/** Todos, na ordem do registro (a camada recortada do cliente, os testes). */
	public static final List<Block> TODOS = List.of(TOCHA_BAIXA, TOCHA_BAIXA_PAREDE, TOCHA_BAIXA_ALMAS, TOCHA_BAIXA_ALMAS_PAREDE,
			TOCHA_QUEIMADA, TOCHA_QUEIMADA_PAREDE, LANTERNA_APAGADA);

	private BlocosDasLuzes() {
	}

	/**
	 * O registro (no {@code onInitialize}, pelo {@code MetasDoAbrigo.iniciar}: o registro congela depois). Carregar a classe registra todos,
	 * na ordem dos campos (o {@link #bloco}); aqui só se confere.
	 */
	public static void registrar() {
		if (TODOS.size() != 7 || BuiltInRegistries.BLOCK.getKey(LANTERNA_APAGADA).getPath().equals("air")) {
			throw new IllegalStateException("os blocos das luzes não registraram");
		}
	}

	/** Registra o bloco na hora em que ele nasce (antes do próximo campo, que pode pedir a tabela de loot dele). */
	private static Block bloco(String nome, Block bloco) {
		return Registry.register(BuiltInRegistries.BLOCK, DevilsDenCriaturas.id(nome), bloco);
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
