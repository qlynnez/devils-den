package com.devilsden.criaturas.lampiao;

import java.util.List;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.goals.abrigo.LuzesQueApagam;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.phys.Vec3;

/**
 * O LAMPIÃO (o Topo do Nether, etapa 3, 02/12/2026; o pedido do dono, {@code docs/design/estudos/topo-do-nether/00-pedido.md}, a seção O
 * lampião: "dura pelo menos 5 vezes a tocha comum", "apagado, reacende com o botão direito, com uma tocha acesa na mão, no lampião posto no
 * bloco; a duração volta a 5 vezes", "quebrado, pode ser usado na mão", "o item guarda o tempo já aceso ao ser posto e retirado"; a
 * especificação: {@code 03-etapa3-especificacao.md}). Dois blocos e dois itens (o aceso e o apagado: o shader lê a luz na mão pelo estado
 * padrão do bloco do item), a função de loot que devolve o tempo ao item e as constantes.
 * <p>
 * O lampião é mais um {@code Tipo} das {@link LuzesQueApagam} (o mesmo anexo dos relógios, o mesmo pulso de 2 s, o pilar que afunda, a marca
 * do posto): nenhuma block entity, nenhum laço no servidor. O relógio NÃO vem do {@code aoPor} (o sorteio da tocha): vem do
 * {@link BlocoDoLampiao#setPlacedBy}, com o tempo guardado no item ({@link TempoDoLampiao}).
 * <p>
 * ⚑ As constantes são de tempo de compilação (o {@code static final int} com conta de constantes): o teste de unidade as lê sem iniciar a
 * classe (que registra os blocos e só pode rodar no {@code onInitialize}). Os números que o dono não deu são PROPOSTA (as decisões do
 * agente na especificação).
 */
public final class Lampiao {
	/** A duração do lampião cheio: 5 × a tocha mais longa (36.000 tiques, 30 min; a decisão 2). */
	public static final int DURACAO = 5 * LuzesQueApagam.TOCHA_MAX;
	/** A janela da chama baixa: os últimos 60 a 120 s (PROPOSTA: dá tempo de buscar uma tocha). */
	public static final int JANELA_MIN = 60 * LuzesQueApagam.SEGUNDO;
	public static final int JANELA_MAX = 120 * LuzesQueApagam.SEGUNDO;
	/** A luz: a da lanterna; a chama baixa, os mesmos −4 da tocha baixa da J4. */
	public static final int LUZ = 15;
	public static final int LUZ_DA_BAIXA = 11;
	/** A chance no drop do piglin (o 4º pool do entities/piglin.json; a decisão 7): 8%, mais 2% por nível de Saque. */
	public static final float CHANCE_NO_PIGLIN = 0.08F;
	public static final float POR_SAQUE = 0.02F;
	/** A cor FIXA da barra do item (luma ~180 sobre o fundo preto): o que se lê é o comprimento (o dono é daltônico). */
	public static final int COR_DA_BARRA = 0xE8B04A;
	/** Quantos por pilha (PROPOSTA). */
	public static final int PILHA = 16;

	public static final Block LAMPIAO = bloco("lampiao", new BlocoDoLampiao(propriedades().lightLevel(s -> s.getValue(BlocoDoLampiao.BAIXA)
			? LUZ_DA_BAIXA : LUZ)));
	public static final Block LAMPIAO_APAGADO = bloco("lampiao_apagado", new BlocoDoLampiaoApagado(propriedades().lightLevel(s -> 0)));
	/** Os 2 blocos (fora do {@code BlocosDasLuzes.TODOS}, que são os 7 sem item). */
	public static final List<Block> BLOCOS = List.of(LAMPIAO, LAMPIAO_APAGADO);

	public static final Item ITEM = item("lampiao", new ItemDoLampiao(LAMPIAO, new Item.Properties().stacksTo(PILHA), true));
	public static final Item ITEM_APAGADO = item("lampiao_apagado", new ItemDoLampiao(LAMPIAO_APAGADO, new Item.Properties().stacksTo(PILHA),
			false));

	/** A função de loot devilsden_criaturas:tempo_do_lampiao (o tempo do relógio volta ao item). */
	public static final LootItemFunctionType TEMPO_NO_LOOT = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE,
			DevilsDenCriaturas.id("tempo_do_lampiao"), new LootItemFunctionType(new TempoDoLampiaoNoLoot.Serializador()));

	private static boolean registrado;

	private Lampiao() {
	}

	/**
	 * As propriedades: do zero, NUNCA o {@code copy(Blocks.LANTERN)}, que traz o {@code requiresCorrectToolForDrops} (a lanterna do jogo só
	 * cai com a picareta); o lampião quebra na mão e volta inteiro (PROPOSTA).
	 */
	private static BlockBehaviour.Properties propriedades() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(1.0F).sound(SoundType.LANTERN).noOcclusion()
				.pushReaction(PushReaction.DESTROY);
	}

	private static Block bloco(String nome, Block bloco) {
		return Registry.register(BuiltInRegistries.BLOCK, DevilsDenCriaturas.id(nome), bloco);
	}

	private static Item item(String nome, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, DevilsDenCriaturas.id(nome), item);
	}

	/**
	 * O registro (no {@code onInitialize}, pelo {@code LuzesQueApagam.iniciar()}, depois dos blocos das luzes): carregar a classe registra os
	 * blocos, os itens e a função de loot (antes de qualquer recarga de datapack); aqui só se confere e se põem os 2 na aba criativa.
	 */
	public static void registrar() {
		if (registrado) {
			return;
		}
		registrado = true;
		if (BuiltInRegistries.BLOCK.getKey(LAMPIAO_APAGADO).getPath().equals("air") || LAMPIAO.asItem() != ITEM
				|| LAMPIAO_APAGADO.asItem() != ITEM_APAGADO || TEMPO_NO_LOOT == null) {
			throw new IllegalStateException("o lampião não registrou");
		}
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(aba -> {
			aba.accept(ITEM);
			aba.accept(ITEM_APAGADO);
		});
	}

	/** O lampião aceso (a chama inteira ou baixa)? */
	public static boolean aceso(Block b) {
		return b == LAMPIAO;
	}

	/** O lampião aceso com a chama inteira, do mesmo jeito (pendurado, alagado) que {@code s}. */
	public static BlockState acesoComo(BlockState s) {
		return LAMPIAO.defaultBlockState().setValue(LanternBlock.HANGING, s.getValue(LanternBlock.HANGING)).setValue(LanternBlock.WATERLOGGED,
				s.getValue(LanternBlock.WATERLOGGED)).setValue(BlocoDoLampiao.BAIXA, false);
	}

	/** O lampião apagado, do mesmo jeito que {@code s}. */
	public static BlockState apagadoComo(BlockState s) {
		return LAMPIAO_APAGADO.defaultBlockState().setValue(LanternBlock.HANGING, s.getValue(LanternBlock.HANGING)).setValue(
				LanternBlock.WATERLOGGED, s.getValue(LanternBlock.WATERLOGGED));
	}

	/** Onde fica a chama (pelo modelo: a chama de 4 a 6,5 px no chão; subida 4 px pendurado). */
	public static Vec3 ponta(BlockPos pos, BlockState s) {
		boolean pendurado = s.hasProperty(LanternBlock.HANGING) && s.getValue(LanternBlock.HANGING);
		return new Vec3(pos.getX() + 0.5, pos.getY() + (pendurado ? 0.58 : 0.33), pos.getZ() + 0.5);
	}

	/**
	 * Reacende o lampião apagado em {@code pos} (o {@link BlocoDoLampiaoApagado#use}, no servidor): o aceso cheio, a marca do posto passa ao
	 * bloco novo, o relógio de {@link #DURACAO} (a duração volta a 5 vezes), o riscar, a chama e a linha no log.
	 */
	public static void reacender(ServerLevel level, BlockPos pos, BlockState apagado) {
		BlockState novo = acesoComo(apagado);
		LuzesQueApagam.trocar(level, pos, apagado, novo);
		LuzesQueApagam.darRelogio(level, pos, novo, DURACAO);
		level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 0.6F, 1.2F);
		Vec3 p = ponta(pos, novo);
		level.sendParticles(ParticleTypes.SMALL_FLAME, p.x, p.y, p.z, 3, 0.03, 0.03, 0.03, 0.005);
		DevilsDenCriaturas.LOGGER.info("[abrigo] lampiao_aceso em {} {} {}: {} tiques", pos.getX(), pos.getY(), pos.getZ(), DURACAO);
	}
}
