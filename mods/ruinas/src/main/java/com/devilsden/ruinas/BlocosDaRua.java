package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.PecaDaRua3;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Os blocos novos da RUA, do AEROPORTO e do METRÔ (a decoração parte 3, a frente 1R, 18/10/2026; os ids reservados no plano-onda1; proposta
 * do agente, para o dono julgar nas fotos). Nenhuma letra em nenhum deles (a regra do dono: só os números e o STOP); nada aceso, nada se
 * mexe. As texturas 16 × 16, os modelos, os blockstates, o loot, os nomes e as tags saem do lab/gera_rua.py.
 * <ul>
 * <li>o HIDRANTE de coluna da calçada: o estado (0 inteiro, 1 desbotado, 2 sem as tampas com a corrente pendurada, 3 torto, o batido, 4
 * arrancado, deitado com o toco), o prata (5%: o branco e prata; o resto vermelho) e a ferrugem (1 a 3, a dos veículos);</li>
 * <li>o ORELHÃO, o telefone público de concha em dois blocos (o cima é a concha com o aparelho): o estado (0 inteiro, 1 o fone pendurado
 * pelo fio, 2 sem o fone, 3 sem o aparelho, só os parafusos, 4 a concha rachada com o furo, 5 o poste torto, 6 caído: no baixo, o toco e
 * o poste deitado; o cima é a concha no chão, na frente) e a cor (0 laranja, 1 azul, 2 verde, 3 amarelo);</li>
 * <li>o PAINEL DE ANÚNCIO do metrô (3 × 2 blocos, só imagem): a peça (0 a 5: a coluna peca % 3 da esquerda para a direita de quem olha, a
 * linha peca / 3, 0 a de baixo), a imagem (0 a 11) e o estado (0 inteiro, 1 desbotado, 2 rasgado com o cartaz de antes por baixo, 3 sem o
 * cartaz, as marcas da cola, 4 o acrílico trincado);</li>
 * <li>o NÚMERO NA PAREDE, a placa fina de tinta (o algarismo de 0 a 9, nenhuma letra), o amarelo (senão o branco; os dois com o contorno
 * escuro) e o estado (0 inteiro, 1 desbotado, 2 meio apagado); sem colisão;</li>
 * <li>a ESTEIRA DE RESTITUIÇÃO, o carrossel de bagagem de placas: a curva (senão a reta; a frente é para onde a esteira corre) e o estado
 * (0 inteira, 1 uma placa levantada, 2 o vão com a corrente e os roletes, 3 a mala esquecida em cima);</li>
 * <li>o MAPA DO METRÔ, a faixa da linha, um bloco por estação (sem nenhuma letra): a cor da linha (0 vermelho, 1 azul, 2 verde, 3
 * amarelo, as do PAINEL), o trecho (0 vazio, 1 a linha passando, 2 o começo, 3 o fim), a marca (0 nada, 1 a estação, 2 a baldeação, 3 o
 * você está aqui, 4 o aqui na baldeação) e o estado (0 inteiro, 1 desbotado, 2 riscado, 3 o acrílico trincado, 4 o ladrilho faltando).</li>
 * </ul>
 */
public final class BlocosDaRua {
	public static final IntegerProperty ESTADO_5 = IntegerProperty.create("estado", 0, 4);
	public static final IntegerProperty ESTADO_7 = IntegerProperty.create("estado", 0, 6);
	public static final IntegerProperty ESTADO_4 = IntegerProperty.create("estado", 0, 3);
	public static final IntegerProperty ESTADO_3 = IntegerProperty.create("estado", 0, 2);
	public static final BooleanProperty PRATA = BooleanProperty.create("prata");
	public static final IntegerProperty FERRUGEM = IntegerProperty.create("ferrugem", 1, 3);
	public static final BooleanProperty CIMA = BooleanProperty.create("cima");
	public static final IntegerProperty COR = IntegerProperty.create("cor", 0, 3);
	public static final IntegerProperty PECA = IntegerProperty.create("peca", 0, 5);
	public static final IntegerProperty IMAGEM = IntegerProperty.create("imagem", 0, 11);
	public static final IntegerProperty DIGITO = IntegerProperty.create("digito", 0, 9);
	public static final BooleanProperty AMARELO = BooleanProperty.create("amarelo");
	public static final BooleanProperty CURVA = BooleanProperty.create("curva");
	public static final IntegerProperty TRECHO = IntegerProperty.create("trecho", 0, 3);
	public static final IntegerProperty MARCA = IntegerProperty.create("marca", 0, 4);

	/** Os estados do hidrante, do orelhão e da esteira (as constantes que a conta usa). */
	public static final int HIDRANTE_INTEIRO = 0, HIDRANTE_DESBOTADO = 1, HIDRANTE_SEM_TAMPAS = 2, HIDRANTE_TORTO = 3, HIDRANTE_ARRANCADO = 4;
	public static final int ORELHAO_INTEIRO = 0, ORELHAO_FONE_PENDURADO = 1, ORELHAO_SEM_FONE = 2, ORELHAO_SEM_APARELHO = 3, ORELHAO_RACHADO = 4,
			ORELHAO_TORTO = 5, ORELHAO_CAIDO = 6;

	private static final VoxelShape HIDRANTE_DE_PE = Block.box(4, 0, 4, 12, 13, 12);
	private static final VoxelShape HIDRANTE_TORTO_ = Block.box(3, 0, 1, 13, 12, 12);
	private static final VoxelShape HIDRANTE_DEITADO = Shapes.or(Block.box(5, 0, 10, 11, 3, 15), Block.box(5, 0, 0, 11, 6, 10));
	private static final VoxelShape ORELHAO_POSTE = Shapes.or(Block.box(4, 0, 4, 12, 1, 12), Block.box(7, 0, 10, 9, 16, 12));
	private static final VoxelShape ORELHAO_CONCHA = Block.box(2, 0, 2, 14, 16, 14);
	private static final VoxelShape ORELHAO_CAIDO_BAIXO = Shapes.or(Block.box(6, 0, 9, 10, 4, 13), Block.box(7, 0, 0, 9, 2, 10));
	private static final VoxelShape ORELHAO_CAIDO_CIMA = Block.box(1, 0, 1, 15, 10, 15);
	private static final VoxelShape NUMERO = Block.box(1, 1, 15, 15, 15, 16);
	private static final VoxelShape ESTEIRA = Block.box(0, 0, 0, 16, 9, 16);
	private static final VoxelShape ESTEIRA_COM_MALA = Shapes.or(ESTEIRA, Block.box(3, 9, 3, 13, 14, 12));

	public static final Block HIDRANTE_DE_COLUNA = registrar("hidrante_de_coluna", PecaDaRua3.de(metal(MapColor.COLOR_RED).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(2.5F, 6.0F),
			e -> switch (e.getValue(ESTADO_5)) {
				case HIDRANTE_TORTO -> HIDRANTE_TORTO_;
				case HIDRANTE_ARRANCADO -> HIDRANTE_DEITADO;
				default -> HIDRANTE_DE_PE;
			}, ESTADO_5, PRATA, FERRUGEM));
	public static final Block ORELHAO = registrar("orelhao", PecaDaRua3.de(metal(MapColor.COLOR_ORANGE).sound(SonsDosMateriais.tipo(Material.PLASTICO)).strength(1.5F, 4.0F),
			e -> e.getValue(ESTADO_7) == ORELHAO_CAIDO ? (e.getValue(CIMA) ? ORELHAO_CAIDO_CIMA : ORELHAO_CAIDO_BAIXO)
					: e.getValue(CIMA) ? ORELHAO_CONCHA : ORELHAO_POSTE, CIMA, ESTADO_7, COR));
	public static final Block PAINEL_DE_ANUNCIO = registrar("painel_de_anuncio", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
			.sound(SonsDosMateriais.tipo(Material.CHAPA)), null, PECA, IMAGEM, ESTADO_5));
	public static final Block NUMERO_NA_PAREDE = registrar("numero_na_parede", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.QUARTZ).strength(0.5F).noCollission().noOcclusion(), e -> NUMERO, DIGITO, AMARELO, ESTADO_3));
	public static final Block ESTEIRA_DE_RESTITUICAO = registrar("esteira_de_restituicao", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			e -> e.getValue(ESTADO_4) == 3 ? ESTEIRA_COM_MALA : ESTEIRA, CURVA, ESTADO_4));
	public static final Block MAPA_DO_METRO = registrar("mapa_do_metro", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
			.sound(SonsDosMateriais.tipo(Material.CHAPA)), null, COR, TRECHO, MARCA, ESTADO_5));

	private BlocosDaRua() {
	}

	private static BlockBehaviour.Properties metal(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).requiresCorrectToolForDrops().sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos da mineradora): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(HIDRANTE_DE_COLUNA, ORELHAO, PAINEL_DE_ANUNCIO, NUMERO_NA_PAREDE, ESTEIRA_DE_RESTITUICAO, MAPA_DO_METRO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
