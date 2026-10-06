package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.Poste;
import com.devilsden.ruinas.bloco.Vergalhao;
import com.devilsden.ruinas.bloco.Viga;
import com.devilsden.terra.BlocosTerra;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos das rodovias (M3a). O asfalto muda com o bioma, a pedido do dono (04/10/2026):
 * - no deserto, coberto de areia, "levemente amarelado": o ASFALTO ARENOSO;
 * - no ermo, "mais empoeirado… cinza apagado": o ASFALTO EMPOEIRADO;
 * - no leito seco e na floresta morta, o ASFALTO RACHADO e, menos, o ASFALTO comum.
 * Cada um tem a sua LAJE (meio bloco), que deixa a subida da estrada em degraus de meio bloco. O
 * CONCRETO faz as pontes (tabuleiro, pilares e mureta). O POSTE e a LUMINÁRIA, apagada, são a
 * iluminação, quase sempre quebrada.
 * Todos são duros como pedra e pedem picareta (tag mineable/pickaxe).
 *
 * Os das vilas e das ruínas (M3b): o REBOCO (a parede pintada, e a rachada), o TIJOLO QUEIMADO, o
 * ENTULHO (e a laje dele, para os montes), o VIDRO QUEBRADO das janelas e a CALÇADA (e a laje dela,
 * que faz o meio-fio).
 *
 * Os dos prédios completos (M3c1, pedido do dono de 06/10/2026): a VIGA DE METAL e o VERGALHÃO (o aço
 * que sobra quando o concreto cai), a CHAPA ENFERRUJADA, a GRADE ENFERRUJADA (sacadas, muros), o
 * VIDRO SUJO (o vidro que sobrou inteiro), a TELHA (com a escada e a laje dela, para o telhado de
 * duas águas), as ESCADAS de concreto e de tábuas (as escadas de dentro) e o AR-CONDICIONADO.
 */
public final class BlocosRuinas {
	public static final Block ASFALTO = registrar("asfalto", asfalto());
	public static final Block ASFALTO_RACHADO = registrar("asfalto_rachado", asfalto());
	public static final Block ASFALTO_ARENOSO = registrar("asfalto_arenoso", asfalto());
	public static final Block ASFALTO_EMPOEIRADO = registrar("asfalto_empoeirado", asfalto());
	public static final Block ASFALTO_COM_FAIXA = registrar("asfalto_com_faixa", new AsfaltoComFaixa(propriedadesDoAsfalto()));

	public static final Block LAJE_DE_ASFALTO = registrar("laje_de_asfalto", new SlabBlock(propriedadesDoAsfalto()));
	public static final Block LAJE_DE_ASFALTO_RACHADO = registrar("laje_de_asfalto_rachado", new SlabBlock(propriedadesDoAsfalto()));
	public static final Block LAJE_DE_ASFALTO_ARENOSO = registrar("laje_de_asfalto_arenoso", new SlabBlock(propriedadesDoAsfalto()));
	public static final Block LAJE_DE_ASFALTO_EMPOEIRADO = registrar("laje_de_asfalto_empoeirado", new SlabBlock(propriedadesDoAsfalto()));

	public static final Block CONCRETO = registrar("concreto", concreto());
	public static final Block CONCRETO_RACHADO = registrar("concreto_rachado", concreto());

	public static final Block REBOCO = registrar("reboco", parede(MapColor.TERRACOTTA_WHITE));
	public static final Block REBOCO_RACHADO = registrar("reboco_rachado", parede(MapColor.TERRACOTTA_WHITE));
	public static final Block TIJOLO_QUEIMADO = registrar("tijolo_queimado", parede(MapColor.TERRACOTTA_BROWN));
	public static final Block ENTULHO = registrar("entulho", new Block(propriedadesDoEntulho()));
	public static final Block LAJE_DE_ENTULHO = registrar("laje_de_entulho", new SlabBlock(propriedadesDoEntulho()));
	/** O vidro da janela, quebrado: um painel (como a vidraça do jogo) com furos. Não dá nada ao quebrar, só com toque de seda. */
	public static final Block VIDRO_QUEBRADO = registrar("vidro_quebrado", new IronBarsBlock(BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
	public static final Block CALCADA = registrar("calcada", new Block(propriedadesDaCalcada()));
	public static final Block LAJE_DE_CALCADA = registrar("laje_de_calcada", new SlabBlock(propriedadesDaCalcada()));

	public static final Block VIGA_DE_METAL = registrar("viga_de_metal", new Viga(metal().strength(5.0F, 6.0F).noOcclusion()));
	public static final Block VERGALHAO = registrar("vergalhao", new Vergalhao(metal().strength(2.0F, 6.0F).noOcclusion()));
	public static final Block CHAPA_ENFERRUJADA = registrar("chapa_enferrujada", new Block(metal().strength(3.0F, 6.0F)));
	public static final Block GRADE_ENFERRUJADA = registrar("grade_enferrujada", new IronBarsBlock(metal().strength(4.0F, 6.0F).noOcclusion()));
	/** O vidro que sobrou inteiro, sujo de poeira. Como o vidro do jogo: quebrado, só com toque de seda. */
	public static final Block VIDRO_SUJO = registrar("vidro_sujo", new IronBarsBlock(BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
	public static final Block TELHA = registrar("telha", new Block(propriedadesDaTelha()));
	public static final Block ESCADA_DE_TELHA = registrar("escada_de_telha", new StairBlock(TELHA.defaultBlockState(), propriedadesDaTelha()));
	public static final Block LAJE_DE_TELHA = registrar("laje_de_telha", new SlabBlock(propriedadesDaTelha()));
	public static final Block ESCADA_DE_CONCRETO = registrar("escada_de_concreto", new StairBlock(CONCRETO.defaultBlockState(),
			BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
					.requiresCorrectToolForDrops().strength(1.8F, 6.0F)));
	public static final Block ESCADA_DE_TABUAS_MORTAS = registrar("escada_de_tabuas_mortas", new StairBlock(
			BlocosTerra.TABUAS_MORTAS.defaultBlockState(), BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
					.instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD).ignitedByLava()));
	public static final Block AR_CONDICIONADO = registrar("ar_condicionado", new Block(metal().strength(2.0F, 4.0F)));

	public static final Block POSTE = registrar("poste", new Poste(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SoundType.METAL).noOcclusion()));
	public static final Block LUMINARIA = registrar("luminaria", new Luminaria(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(1.5F, 3.0F).sound(SoundType.LANTERN).noOcclusion()));

	private BlocosRuinas() {
	}

	private static BlockBehaviour.Properties propriedadesDoAsfalto() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.5F, 6.0F);
	}

	private static Block asfalto() {
		return new Block(propriedadesDoAsfalto());
	}

	private static Block parede(MapColor cor) {
		return new Block(BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.5F, 6.0F));
	}

	private static BlockBehaviour.Properties propriedadesDoEntulho() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.0F, 3.0F).sound(SoundType.GRAVEL);
	}

	private static BlockBehaviour.Properties propriedadesDaCalcada() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.5F, 6.0F);
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).requiresCorrectToolForDrops().sound(SoundType.METAL);
	}

	private static BlockBehaviour.Properties propriedadesDaTelha() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.5F, 6.0F);
	}

	private static Block concreto() {
		return new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.8F, 6.0F));
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod: carrega a classe (registrando os blocos) e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(ASFALTO, ASFALTO_RACHADO, ASFALTO_ARENOSO, ASFALTO_EMPOEIRADO, ASFALTO_COM_FAIXA,
				LAJE_DE_ASFALTO, LAJE_DE_ASFALTO_RACHADO, LAJE_DE_ASFALTO_ARENOSO, LAJE_DE_ASFALTO_EMPOEIRADO,
				CONCRETO, CONCRETO_RACHADO, REBOCO, REBOCO_RACHADO, TIJOLO_QUEIMADO, ENTULHO, LAJE_DE_ENTULHO, VIDRO_QUEBRADO,
				CALCADA, LAJE_DE_CALCADA, VIGA_DE_METAL, VERGALHAO, CHAPA_ENFERRUJADA, GRADE_ENFERRUJADA, VIDRO_SUJO, TELHA,
				ESCADA_DE_TELHA, LAJE_DE_TELHA, ESCADA_DE_CONCRETO, ESCADA_DE_TABUAS_MORTAS, AR_CONDICIONADO, POSTE, LUMINARIA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}

	/** A laje feita do mesmo asfalto (ou null, se o bloco não tiver laje). */
	public static Block lajeDe(Block asfalto) {
		if (asfalto == ASFALTO) {
			return LAJE_DE_ASFALTO;
		}
		if (asfalto == ASFALTO_RACHADO) {
			return LAJE_DE_ASFALTO_RACHADO;
		}
		if (asfalto == ASFALTO_ARENOSO) {
			return LAJE_DE_ASFALTO_ARENOSO;
		}
		if (asfalto == ASFALTO_EMPOEIRADO) {
			return LAJE_DE_ASFALTO_EMPOEIRADO;
		}
		return null;
	}
}
