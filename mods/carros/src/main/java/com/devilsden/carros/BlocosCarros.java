package com.devilsden.carros;

import com.devilsden.carros.bloco.BlocoCarro;
import com.devilsden.carros.bloco.BlocoMiudo;
import com.devilsden.carros.bloco.CarroBlockEntity;
import com.devilsden.carros.bloco.ParteDoCarro;
import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SomDoEstado;
import com.devilsden.nucleo.som.SonsDosMateriais;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/**
 * Os blocos dos carros (M4a): o do meio (CARRO, com a ficha e o desenho) e os pedaços (PARTE, só a
 * colisão). Duros como metal (pedem picareta). Não têm item: o carro nasce com o mundo.
 */
public final class BlocosCarros {
	public static final Block CARRO = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("carro"), new BlocoCarro(propriedades()));
	public static final Block PARTE = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("parte_do_carro"),
			new ParteDoCarro(propriedades()));
	public static final BlockEntityType<CarroBlockEntity> TIPO_CARRO = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			DevilsDenCarros.id("carro"), BlockEntityType.Builder.of(CarroBlockEntity::new, CARRO).build(null));
	/**
	 * Os BLOCOS MIÚDOS dos destroços de avião (M4A2e2, 08/10/2026; BlocoMiudo, lab/gera_destrocos.py): a mala (deitada, de pé, aberta;
	 * sai com a mão) e a chapa retorcida (dobrada, enrolada, rasgada; picareta). O Avioes os espalha em volta do avião partido e do
	 * destroçado, por último no chunk (Estacionar). Sem item, como os de cima.
	 */
	public static final BlocoMiudo MALA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("mala"),
			new BlocoMiudo(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.4F).sound(SoundType.WOOL).noOcclusion(),
					Block.box(2.5, 0, 3.7, 13.5, 4, 11.5), Block.box(2.5, 0, 6, 13.5, 8, 10), Block.box(1.5, 0, 1.5, 15.5, 2.6, 15.8)));
	public static final BlocoMiudo CHAPA_RETORCIDA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("chapa_retorcida"),
			new BlocoMiudo(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 3.0F).requiresCorrectToolForDrops()
					.sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion(), Block.box(1, 0, 2, 15, 3, 15), Block.box(2, 0, 3, 14, 7, 12),
					Block.box(1, 0, 1, 15, 2.5, 15)));

	/**
	 * OS MIÚDOS DA FRENTE 2C (a decoração parte 3, a onda 2, 30/10/2026; lab/gera_miudos_2c.py; Miudos2C): as MALAS NOVAS (a rígida de bordo e a
	 * grande; a bolsa de viagem com a sacola xadrez: um desenho compartilhado, a decoração empresta), o CARRINHO DE BORDO dos destroços, o
	 * DESENCARCERADOR do resgate e a BOLSA DE RESGATE do socorro interrompido. A forma de 0 a 2 e a cor de 0 a 3 (a FACING); sem item, como a mala.
	 */
	public static final BlocoMiudo MALA_DE_BORDO = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("mala_de_bordo"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PLASTICO)), Block.box(5, 0, 6, 11, 16, 10), Block.box(5, 0, 6, 11, 10.5, 10), Block.box(5, 0, 3.5, 11, 4, 12.5)));
	public static final BlocoMiudo MALA_GRANDE = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("mala_grande"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PLASTICO)), Block.box(4, 0, 5.5, 12, 14, 10.5), Block.box(4, 0, 2, 12, 5, 14), Block.box(2, 0, 2, 14, 3, 14.5)));
	public static final BlocoMiudo BOLSA_DE_VIAGEM = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("bolsa_de_viagem"),
			new BlocoMiudo(macio(), Block.box(3, 0, 5.5, 13, 6, 10.5), Block.box(2.5, 0, 5, 13.5, 3, 11), Block.box(3, 0, 5.5, 13, 5.5, 14)));
	public static final BlocoMiudo CARRINHO_DE_BORDO = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("carrinho_de_bordo"),
			new BlocoMiudo(metal(), Block.box(5.5, 0, 1.5, 10.5, 16, 14.5), Block.box(5.5, 0, 1.5, 10.5, 16, 14.5), Block.box(1, 0, 1.5, 15.5, 5.5, 14.5)));
	public static final BlocoMiudo DESENCARCERADOR = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("desencarcerador"),
			new BlocoMiudo(metal().sound(SonsDosMateriais.tipo(Material.ACO_PESADO)), Block.box(1, 0, 6, 15, 4.5, 10), Block.box(1, 0, 6, 15, 4.5, 10), Block.box(1, 0, 1, 15, 8, 14)));
	public static final BlocoMiudo BOLSA_DE_RESGATE = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("bolsa_de_resgate"),
			new BlocoMiudo(macio(), Block.box(4, 0, 5.5, 12, 7, 10.5), Block.box(3, 0, 5.5, 13, 6, 15), Block.box(4, 0, 4.5, 12, 5, 13)));

	/**
	 * OS MIÚDOS DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026; lab/gera_miudos_3c.py; Miudos2C.Coisa): as CÉDULAS (a nota de dinheiro,
	 * o desenho compartilhado que a 3D usa: espalhadas, o maço, amassadas), o MALOTE do carro-forte, o LUMINOSO DE TÁXI caído e a PEÇA DE
	 * BICICLETA que sobrou da depenada (a roda solta, a empenada, o selim). A forma de 0 a 2 e a cor de 0 a 3 (a FACING); sem item, como a mala.
	 */
	public static final BlocoMiudo CEDULAS = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("cedulas"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PAPEL)), Block.box(1, 0, 1, 15, 1, 15), Block.box(4, 0, 4.8, 12, 2.2, 9.7), Block.box(3, 0, 4, 11, 1.5, 12.5)));
	public static final BlocoMiudo MALOTE = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("malote"),
			new BlocoMiudo(macio(), Block.box(4, 0, 5, 12, 7, 11), Block.box(3, 0, 4, 13, 1.5, 12), Block.box(4, 0, 5, 14, 3.5, 13)));
	public static final BlocoMiudo LUMINOSO_DE_TAXI = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("luminoso_de_taxi"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PLASTICO)), Block.box(4, 0, 6, 12, 3, 10), Block.box(5, 0, 6, 8, 8, 10), Block.box(4, 0, 2, 13, 1.5, 10)));
	public static final BlocoMiudo PECA_DE_BICICLETA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("peca_de_bicicleta"),
			new BlocoMiudo(metal().sound(SonsDosMateriais.tipo(Material.METAL_MIUDO)), Block.box(1, 0, 1, 15, 1, 15), Block.box(1, 0, 1, 15, 4, 15), Block.box(5, 0, 5, 11, 2, 15)));
	/**
	 * OS MIÚDOS DA FRENTE 4C (a decoração parte 3, a onda 4, 05/11/2026; lab/gera_miudos_4c.py; Miudos2C.Coisa): a CAIXA DE ISOPOR (AE 27, o
	 * desenho compartilhado que a decoração empresta: fechada com a fita, aberta, quebrada com os farelos), o CALÇO DE RODA (AE 29: o par amarrado,
	 * o par solto, um só), o ROLO DE MANGUEIRA e o CILINDRO DE AR que caíram da persiana do bombeiro (EM 37). A forma de 0 a 2 e a cor de 0 a 3
	 * (a FACING); sem item, como a mala.
	 */
	public static final BlocoMiudo CAIXA_DE_ISOPOR = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("caixa_de_isopor"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PLASTICO)), Block.box(3, 0, 4, 13, 8, 12), Block.box(3, 0, 3, 15, 7, 13), Block.box(2, 0, 2, 14, 4, 14.5)));
	public static final BlocoMiudo CALCO_DE_RODA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("calco_de_roda"),
			new BlocoMiudo(macio(), Block.box(2, 0, 5.5, 14, 3, 10.5), Block.box(1, 0, 1, 14, 3, 14), Block.box(6.5, 0, 5.5, 9.5, 3, 10.5)) {
				/** O som pela cor (a S0): o calço de madeira, o amarelo de plástico, o de borracha e o laranja de plástico. */
				private final SomDoEstado som = SomDoEstado.de(COR, Material.MADEIRA, Material.PLASTICO, Material.BORRACHA, Material.PLASTICO);

				@Override
				public SoundType getSoundType(BlockState estado) {
					return this.som.tipo(estado);
				}
			});
	public static final BlocoMiudo ROLO_DE_MANGUEIRA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("rolo_de_mangueira"),
			new BlocoMiudo(macio(), Block.box(3, 0, 3, 14.5, 2.5, 13), Block.box(6.5, 0, 3, 9.5, 10, 14.5), Block.box(2, 0, 3, 15.5, 2.5, 15)));
	public static final BlocoMiudo CILINDRO_DE_AR = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("cilindro_de_ar"),
			new BlocoMiudo(metal(), Block.box(3, 0, 6, 15, 3.5, 9.5), Block.box(6, 0, 6, 9.5, 13, 9.5), Block.box(3, 0, 6, 15, 3.5, 14.5)));
	/**
	 * O MIÚDO DA 2ª PARTE DA 4C (12/11/2026; lab/gera_miudos_4c2.py; CarrinhoEnterrado): o CARRINHO DE BORDO MEIO ENTERRADO NA AREIA (a lista §3.5,
	 * AE 38), na célula de cima da areia, o modelo afundado no bloco de baixo (o pedaço enterrado fica dentro da areia) e o montinho da areia
	 * empurrada em volta. A forma: 0 de pé, 1 inclinado, 2 tombado; a cor: as 4 do carrinho de hoje (a FACING). O formato é só o que fica acima
	 * da areia. Sem item, como a mala.
	 */
	public static final BlocoMiudo CARRINHO_ENTERRADO = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("carrinho_de_bordo_enterrado"),
			new BlocoMiudo(metal(), Block.box(4.5, 0, 1, 11.5, 8.5, 15), Block.box(2, 0, 1, 12, 9.75, 15), Block.box(0.5, 0, 1, 15.5, 3, 15)));
	/**
	 * OS MIÚDOS DA SEÇÃO F DA 2ª PARTE DA 4C (13/11/2026; lab/gera_miudos_4c2.py; MalasDa4C2): a MALA RÍGIDA RACHADA (a lista §3.5, AE 22), a de
	 * bordo e a grande, nas medidas e nas cores da de hoje (a casca com a racha em zigue-zague e a roupa na fenda; a forma 0 de pé, 1 deitada, 2
	 * estourada, com a roupa escorrendo e a lasca do lado), e o ESTOJO DE VIOLÃO (AE 23: o corpo em oito com o braço comprido, o zíper, a alça;
	 * a forma 0 fechado, 1 aberto vazio, 2 aberto com o violão; a cor: o preto, o marinho, o vinho e o cáqui). De pano e de plástico, saem com
	 * a mão; sem item, como a mala.
	 */
	public static final BlocoMiudo MALA_DE_BORDO_RACHADA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("mala_de_bordo_rachada"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PLASTICO)), Block.box(4.25, 0, 5.5, 11.75, 12.3, 10.5), Block.box(4.25, 0, 1.75, 11.75, 5.3, 14.15),
					Block.box(4.25, 0, 1.75, 11.75, 5.3, 14.15)));
	public static final BlocoMiudo MALA_GRANDE_RACHADA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("mala_grande_rachada"),
			new BlocoMiudo(macio().sound(SonsDosMateriais.tipo(Material.PLASTICO)), Block.box(3.25, 0, 5, 12.75, 15.3, 11), Block.box(3.25, 0, 0.5, 12.75, 6.3, 15.4),
					Block.box(3.25, 0, 0.5, 12.75, 6.3, 15.4)));
	public static final BlocoMiudo ESTOJO_DE_VIOLAO = Registry.register(BuiltInRegistries.BLOCK, DevilsDenCarros.id("estojo_de_violao"),
			new BlocoMiudo(macio(), Block.box(4.75, 0, 0.4, 11.25, 2.6, 15.6), Block.box(2.25, 0, 0.4, 15.75, 1.6, 15.6),
					Block.box(2.25, 0, 0.4, 15.75, 1.6, 15.6)));

	private BlocosCarros() {
	}

	/** O miúdo de pano e de plástico (as malas, as bolsas): sai com a mão. */
	private static BlockBehaviour.Properties macio() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.4F).sound(SoundType.WOOL).noOcclusion();
	}

	/** O miúdo de metal (o carrinho de bordo, o desencarcerador): pede a picareta. */
	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F, 3.0F).requiresCorrectToolForDrops().sound(SonsDosMateriais.tipo(Material.CHAPA))
				.noOcclusion();
	}

	private static BlockBehaviour.Properties propriedades() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(5.0F, 6.0F).requiresCorrectToolForDrops()
				.sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion();
	}

	/** Carrega a classe (os campos acima registram os blocos). */
	public static void iniciar() {
	}
}
