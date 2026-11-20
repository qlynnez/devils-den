package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.PecaComVariante;
import com.devilsden.ruinas.bloco.PlacaDeSeguranca;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Os blocos da INDÚSTRIA POR FORA (a decoração parte 3, a frente 3O, 31/10/2026; a lista 3.6; tudo proposta do agente): cada um uma
 * PecaComVariante (a FACING, a FORMA de 0 a 7 e a VARIANTE de 0 a 3), postos pelas obras das Ruínas (o Desenhos, o DesenhosDaEnergia, a
 * PlantaDaMineradora: o Material e a ObrasDaIndustria.estado) e emprestados pela decoração por dentro (a 3I). As texturas e os JSON saem do
 * lab/obras_3o.py (chamado pelo lab/gera_energia.py). Sem palavra, sem marca; vazios; nada se mexe (as animações ficam por último).
 */
public final class BlocosDaIndustria {
	/**
	 * A BOBINA DE AÇO (IN 5): o rolo de chapa de 14 px com o olho de 5 e as espiras. FORMA: 0 deitada no berço com as cintas, 1 deitada no
	 * berço com uma cinta partida, 2 deitada no berço sem as cintas (a língua de chapa no chão), 3 de pé (o olho para cima) com as cintas, 4 de
	 * pé sem as cintas, 5 rolada para fora do berço, 6 pendurada pelo olho no gancho do moitão de cima. VARIANTE: a ferrugem (0 a leve, 1 a
	 * média, 2 a forte).
	 */
	public static final Block BOBINA_DE_ACO = registrar("bobina_de_aco", new PecaComVariante(metal(MapColor.COLOR_ORANGE, 3.0F),
			new VoxelShape[] {Block.box(2, 0, 1, 14, 16, 15), Block.box(2, 0, 1, 14, 16, 15), Block.box(2, 0, 1, 14, 16, 15), Block.box(1, 0, 1, 15, 12, 15),
				Block.box(1, 0, 1, 15, 12, 15), Block.box(1, 0, 1, 15, 14, 15), Block.box(2, 1, 1, 14, 15, 15)}, null));
	/** O MOITÃO da ponte rolante (IN 5): o bloco de polias amarelo com as listras pretas e o gancho. FORMA: 0 o gancho vazio, 1 o gancho que
	 * desce ao olho da bobina pendurada no bloco de baixo. */
	public static final Block MOITAO = registrar("moitao", new PecaComVariante(metal(MapColor.COLOR_YELLOW, 2.5F),
			new VoxelShape[] {Block.box(4, 0, 5, 12, 16, 11), Block.box(4, 0, 5, 12, 16, 11)}, new VoxelShape[] {Shapes.empty(), Shapes.empty()}));
	/**
	 * A BOMBA CENTRÍFUGA (IN 9): o motor deitado com as aletas acoplado à voluta, no skid de perfil U. FORMA: 0 inteira, 1 gasta (sem o
	 * protetor do acoplamento), 2 sem o motor (a voluta e os 4 furos no skid), 3 o motor solto no chão, 4 o par no mesmo skid, 5 a de drenagem
	 * a diesel nos patins (o fundo da cava), 6 a mangueira chata no chão, 7 a mangueira em curva. VARIANTE: a cor (0 azul, 1 verde, 2 cinza, 3
	 * o amarelo de obra da de drenagem).
	 */
	public static final Block BOMBA_CENTRIFUGA = registrar("bomba_centrifuga", new PecaComVariante(metal(MapColor.COLOR_BLUE, 2.5F),
			new VoxelShape[] {Block.box(0, 0, 4, 16, 12, 12), Block.box(0, 0, 4, 16, 12, 12), Block.box(0, 0, 4, 16, 12, 12), Block.box(2, 0, 4, 14, 7, 12),
				Block.box(0, 0, 0, 16, 11, 16), Block.box(0, 0, 1, 16, 13, 15), Block.box(0, 0, 6, 16, 1, 10), Block.box(0, 0, 0, 16, 1, 16)},
			new VoxelShape[] {null, null, null, null, null, null, Shapes.empty(), Shapes.empty()}));
	/** O CONTENTOR IBC (IN 11), vazio: o tanque branco de 1.000 L na gaiola de tubo, no pallet. FORMA: 0 inteiro, 1 gasto (rachado, a gaiola
	 * torta), 2 só a gaiola (o tanque levado), 3 tombado, 4 gasto e tombado. */
	public static final Block CONTENTOR_IBC = registrar("contentor_ibc", new PecaComVariante(plastico(MapColor.TERRACOTTA_WHITE),
			Block.box(1, 0, 1, 15, 16, 15), Block.box(1, 0, 1, 15, 16, 15), Block.box(1, 0, 1, 15, 16, 15), Block.box(0, 0, 1, 16, 14, 15),
			Block.box(0, 0, 1, 16, 14, 15)));
	/** A BOMBONA de 200 L (IN 11), vazia: o barril de plástico com as duas tampinhas e o anel de pega. FORMA: 0 de pé, 1 deitada, 2 amassada, 3
	 * duas de pé. VARIANTE: a cor (0 azul, 1 branca, 2 preta). */
	public static final Block BOMBONA = registrar("bombona", new PecaComVariante(plastico(MapColor.COLOR_BLUE), Block.box(3, 0, 3, 13, 14, 13),
			Block.box(1, 0, 3, 15, 10, 13), Block.box(3, 0, 3, 13, 13, 13), Block.box(0, 0, 3, 16, 14, 13)));
	/**
	 * O CARRETEL DE CABO (IN 19; a bobina_de_cabo das lacunas, fundida): os dois discos de tábua cinza com o miolo e o resto de cabo preto (a
	 * ponta cortada mostrando o cobre). FORMA: 0 de pé com o cabo, 1 de pé com pouco, 2 de pé vazio, 3 deitado com o cabo, 4 deitado vazio (a
	 * mesa: as cadeiras de plástico ao lado), 5 quebrado (um disco partido, as tábuas no chão). VARIANTE: 0 o grande (16 px), 1 o pequeno (12).
	 */
	public static final Block CARRETEL_DE_CABO = registrar("carretel_de_cabo", new PecaComVariante(madeira(MapColor.WOOD),
			Block.box(1, 0, 0, 15, 16, 16), Block.box(1, 0, 0, 15, 16, 16), Block.box(1, 0, 0, 15, 16, 16), Block.box(0, 0, 0, 16, 12, 16),
			Block.box(0, 0, 0, 16, 12, 16), Block.box(0, 0, 0, 16, 9, 16)));
	/** A CADEIRA DE PLÁSTICO de bar (a mesa do carretel deitado, IN 19): FORMA: 0 de pé, 1 tombada de costas. VARIANTE: 0 a branca encardida, 1
	 * a verde. Sem colisão. */
	public static final Block CADEIRA_DE_PLASTICO = registrar("cadeira_de_plastico", new PecaComVariante(plastico(MapColor.TERRACOTTA_WHITE)
			.noCollission(), new VoxelShape[] {Block.box(2, 0, 2, 14, 15, 14), Block.box(1, 0, 1, 15, 6, 15)}, new VoxelShape[] {Shapes.empty(),
				Shapes.empty()}));
	/** A PLACA DE SEGURANÇA só com o pictograma (IN 23; a placa_de_alta_tensao das lacunas, fundida): a PlacaDeSeguranca. */
	public static final Block PLACA_DE_SEGURANCA = registrar("placa_de_seguranca", new PlacaDeSeguranca(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_YELLOW).strength(0.8F, 2.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion().noCollission()));
	/** A TAMPA DA CANALETA do saque do cobre (IN 20): a placa de concreto de 16 × 12 × 2. FORMA: 0 no lugar (fechada), 1 encostada de pé, 2 caída
	 * torta, 3 quebrada em pedaços. */
	public static final Block TAMPA_DA_CANALETA = registrar("tampa_da_canaleta", new PecaComVariante(BlockBehaviour.Properties.of()
			.mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.STONE).noOcclusion(),
			Block.box(0, 0, 2, 16, 2, 14), Block.box(0, 0, 11, 16, 14, 15), Block.box(0, 0, 0, 16, 3, 16), Block.box(0, 0, 0, 16, 3, 16)));
	/** O TOCO DE CABO do saque do cobre (IN 20): os pontinhos pretos com o cobre laranja. FORMA: 0 os tocos saindo da parede da vala, 1 os
	 * pedaços no fundo, 2 o feixe cortado saindo do chão. Sem colisão. */
	public static final Block TOCO_DE_CABO = registrar("toco_de_cabo", new PecaComVariante(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
			.strength(0.3F).sound(SonsDosMateriais.tipo(Material.BORRACHA)).noOcclusion().noCollission(), new VoxelShape[] {Block.box(1, 2, 12, 15, 10, 16),
				Block.box(1, 0, 1, 15, 2, 15), Block.box(4, 0, 4, 12, 5, 12)}, new VoxelShape[] {Shapes.empty(), Shapes.empty(), Shapes.empty()}));

	private BlocosDaIndustria() {
	}

	private static BlockBehaviour.Properties metal(MapColor cor, float dureza) {
		return BlockBehaviour.Properties.of().mapColor(cor).requiresCorrectToolForDrops().strength(dureza, 6.0F).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).noOcclusion();
	}

	private static BlockBehaviour.Properties plastico(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).strength(0.8F, 1.0F).sound(SonsDosMateriais.tipo(Material.PLASTICO)).noOcclusion();
	}

	private static BlockBehaviour.Properties madeira(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).strength(1.5F, 3.0F).sound(SoundType.WOOD).noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Todos, na ordem do registro (a aba, as camadas do cliente). */
	public static List<Block> todos() {
		return List.of(BOBINA_DE_ACO, MOITAO, BOMBA_CENTRIFUGA, CONTENTOR_IBC, BOMBONA, CARRETEL_DE_CABO, CADEIRA_DE_PLASTICO, PLACA_DE_SEGURANCA,
				TAMPA_DA_CANALETA, TOCO_DE_CABO);
	}

	/** Chamado no início do mod (o DevilsDenRuinas): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos().forEach(aba::accept));
	}
}
