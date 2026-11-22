package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SomDoEstado;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.DefensaBlockEntity;
import com.devilsden.ruinas.bloco.DefensaMetalica;
import com.devilsden.ruinas.bloco.PecaDaRua3;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Os blocos novos da FRENTE 3R da decoração parte 3 (a onda 3, 31/10/2026; a família Rc, as Ruínas da cidade; ⚑ proposta do agente, para o dono
 * julgar nas fotos). Nenhuma letra em nenhum (a regra do dono: só os números e o STOP): o cartaz é só imagem, a cruz sem nome nem data, a
 * borracharia sem letreiro (o pneu-placa branco), a guarita do táxi sem "TÁXI". Nada aceso, nada se mexe (a fita e a tela paradas). As
 * texturas 16 × 16, os modelos, os blockstates, o loot, os nomes e as tags saem do lab/gera_rua_3r.py (o prefixo r3_ nos arquivos). As
 * formas olham para o norte (a frente em z = 0, como a PecaDaRua3); o FACING gira. As cores da caçamba, da tela do andaime e da coluna do
 * coreto são o tinto do cliente (o DevilsDenRuinasClient, pela propriedade "cor"): um modelo por forma, não por cor.
 * <ul>
 * <li>o CARTAZ COLADO (o lambe-lambe; colado na face de trás, a parede): a imagem (0 a 11 as do painel de anúncio, o mesmo jogo de
 * imagens; 12 a 17 os pictogramas de saúde) e a forma (0 inteiro, 1 inteiro girado, 2 rasgado até a altura da mão, 3 em camadas, 4
 * desbotado, 5 enrugado); o CARTAZ NO POSTE (o anel de papel em volta do cano do poste de luz: o cano é o do poste; 0 inteiro, 1
 * rasgado);</li>
 * <li>o TAPUME de obra (a chapa de 2 de alto na frente do muro: o compensado, o zinco ou o compensado pintado; inteiro ou com uma tábua
 * arrancada; o cartaz colado por cima, a imagem 1 a 12, o de baixo rasgado até a altura da mão);</li>
 * <li>o ANDAIME (o quadro de tubos a 1 bloco da fachada: o tubo de pé no canto, a prancha no chão do quadro, a tela de fora: 0 sem, 1
 * inteira, 2 as tiras penduradas, 3 furada; a cor da tela: 0 verde, 1 azul, 2 laranja) e o ANDAIME CAÍDO (0 os tubos tortos no chão, 1 as
 * pranchas no chão, 2 a tela embolada);</li>
 * <li>a CAÇAMBA DE ENTULHO estacionária de aço (3 × 2 blocos; a parte 0 a 2 a fileira da frente da esquerda para a direita de quem olha, 3
 * a 5 a de trás; a cor 0 amarela, 1 laranja, 2 azul, 3 verde, 4 vermelha; o estado 0 cheia até a boca com o entulho e o lixo, 1 pela
 * metade, 2 vazia com o fundo enferrujado, 3 tombada de lado, 4 furada e amassada);</li>
 * <li>a COLUNA DO CORETO (o cano de ferro pintado: 0 a coluna, 1 o capitel com a mão-francesa, 2 o toco da quebrada; a cor 0 verde, 1
 * branca, 2 vermelho-óxido);</li>
 * <li>o PNEU-PLACA da borracharia (o pneu comum pintado de branco: 0 pendurado no alto do poste de madeira, 1 o poste, 2 o pneu caído no
 * chão, 3 o poste deitado);</li>
 * <li>a DEFENSA METÁLICA (o guard-rail: a lâmina de duas ondas no poste; o ângulo fino da pista, de 22,5 em 22,5 graus, junto do FACING; a
 * forma 0 inteira, 1 amassada para fora, 2 a lâmina no chão com o poste de pé, 3 o poste torto, 4 só o poste, 5 a ponta enrolada para o
 * chão, 6 o pedaço pendurado na encosta; a ferrugem forte; desde a frente B3 dos ajustes, 22/11/2026, o CONTINUA: a lâmina desenhada
 * pelo block entity, de junta a junta da linha, o modelo vazio; o estado de antes fica com o modelo de antes);</li>
 * <li>a CRUZ DE BEIRA DE ESTRADA (0 a de madeira branca, 1 a de cano branca, 2 a sem tinta, 3 duas cruzes, 4 caída com as flores
 * espalhadas, 5 a capelinha inteira com o nicho vazio, 6 a capelinha sem o vidro com a cera escorrida);</li>
 * <li>a GUARITA DO TÁXI (a caixinha de chapa de 1 × 1 por 2 de alto: o banco, a prateleira do telefone e a janela; 0 inteira, 1 sem a
 * porta, 2 tombada) e a VAGA PINTADA no asfalto (0 a linha do lado, 1 o canto, 2 o pictograma do carro, 3 o da moto, 4 a linha do fundo;
 * na laje, desenhada meio bloco abaixo; apagada).</li>
 * </ul>
 */
public final class BlocosDaRua3R {
	public static final IntegerProperty IMAGEM = IntegerProperty.create("imagem", 0, 17);
	public static final IntegerProperty IMAGEM_12 = IntegerProperty.create("imagem", 0, 11);
	public static final IntegerProperty FORMA_3 = IntegerProperty.create("forma", 0, 2);
	public static final IntegerProperty FORMA_4 = IntegerProperty.create("forma", 0, 3);
	public static final IntegerProperty FORMA_5 = IntegerProperty.create("forma", 0, 4);
	public static final IntegerProperty FORMA_6 = IntegerProperty.create("forma", 0, 5);
	public static final IntegerProperty FORMA_7 = IntegerProperty.create("forma", 0, 6);
	public static final IntegerProperty ESTADO_2 = IntegerProperty.create("estado", 0, 1);
	public static final IntegerProperty ESTADO_3 = IntegerProperty.create("estado", 0, 2);
	public static final IntegerProperty ESTADO_5 = IntegerProperty.create("estado", 0, 4);
	public static final IntegerProperty TELA = IntegerProperty.create("tela", 0, 3);
	public static final IntegerProperty COR_3 = IntegerProperty.create("cor", 0, 2);
	public static final IntegerProperty COR_5 = IntegerProperty.create("cor", 0, 4);
	public static final IntegerProperty PARTE_6 = IntegerProperty.create("parte", 0, 5);
	public static final IntegerProperty ANGULO = IntegerProperty.create("angulo", 0, 3);
	public static final IntegerProperty MATERIAL_3 = IntegerProperty.create("material", 0, 2);
	/** O cartaz colado no tapume: 0 nenhum, 1 a 12 a imagem + 1 (o desenho do cartaz por cima da chapa). */
	public static final IntegerProperty CARTAZ_NO_TAPUME = IntegerProperty.create("cartaz", 0, 12);
	public static final BooleanProperty TUBO = BooleanProperty.create("tubo");
	public static final BooleanProperty PRANCHA = BooleanProperty.create("prancha");
	public static final BooleanProperty FERRUGEM_FORTE = BooleanProperty.create("ferrugem");
	public static final BooleanProperty APAGADA = BooleanProperty.create("apagada");
	/** A defensa contínua (a frente B3 dos ajustes da Alpha, 22/11/2026): a lâmina é do block entity (a ficha), o modelo do estado é vazio. */
	public static final BooleanProperty CONTINUA = BooleanProperty.create("continua");

	/** As formas e os estados que a conta usa (os nomes estão no javadoc da classe). */
	public static final int CARTAZ_INTEIRO = 0, CARTAZ_GIRADO = 1, CARTAZ_RASGADO = 2, CARTAZ_CAMADAS = 3, CARTAZ_DESBOTADO = 4, CARTAZ_ENRUGADO = 5;
	public static final int IMAGENS_DO_PAINEL = 12, PICTOGRAMAS_DE_SAUDE = 6;
	public static final int SEM_TELA = 0, TELA_INTEIRA = 1, TELA_TIRAS = 2, TELA_FURADA = 3;
	public static final int TUBOS_NO_CHAO = 0, PRANCHAS_NO_CHAO = 1, TELA_EMBOLADA = 2;
	public static final int CACAMBA_CHEIA = 0, CACAMBA_METADE = 1, CACAMBA_VAZIA = 2, CACAMBA_TOMBADA = 3, CACAMBA_FURADA = 4;
	public static final int COLUNA = 0, CAPITEL = 1, TOCO = 2;
	public static final int PNEU_NO_POSTE = 0, POSTE_DA_PLACA = 1, PNEU_CAIDO = 2, POSTE_DEITADO = 3;
	public static final int DEFENSA_INTEIRA = 0, DEFENSA_AMASSADA = 1, LAMINA_NO_CHAO = 2, POSTE_TORTO = 3, SO_O_POSTE = 4, PONTA = 5, PENDURADA = 6;
	public static final int CRUZ_DE_MADEIRA = 0, CRUZ_DE_CANO = 1, CRUZ_SEM_TINTA = 2, DUAS_CRUZES = 3, CRUZ_CAIDA = 4, CAPELINHA = 5, CAPELINHA_SEM_VIDRO = 6;
	public static final int GUARITA_INTEIRA = 0, GUARITA_SEM_PORTA = 1, GUARITA_TOMBADA = 2;
	public static final int VAGA_LADO = 0, VAGA_CANTO = 1, VAGA_CARRO = 2, VAGA_MOTO = 3, VAGA_FUNDO = 4;

	private static final VoxelShape NA_PAREDE = Block.box(0, 0, 15, 16, 16, 16);
	private static final VoxelShape CHAO_FINO = Block.box(0, 0, 0, 16, 0.5, 16);
	private static final VoxelShape CANO = Block.box(6, 0, 6, 10, 16, 10);

	public static final Block CARTAZ_COLADO = registrar("cartaz_colado", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
			.strength(0.3F).sound(SonsDosMateriais.tipo(Material.PAPEL)).noCollission().noOcclusion(), e -> NA_PAREDE, IMAGEM, FORMA_6));
	public static final Block CARTAZ_NO_POSTE = registrar("cartaz_no_poste", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			e -> CANO, IMAGEM_12, ESTADO_2));
	public static final Block TAPUME = registrar("tapume", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F)
			.sound(SoundType.WOOD).noOcclusion(), memo(e -> e.getValue(ESTADO_2) == 1 && e.getValue(BlocosDaRua.CIMA) ? Block.box(0, 0, 14, 16, 9, 16)
					: Block.box(0, 0, 14, 16, 16, 16)), BlocosDaRua.CIMA, MATERIAL_3, ESTADO_2, CARTAZ_NO_TAPUME)
			.comSom(SomDoEstado.de(MATERIAL_3, Material.MADEIRA_LEVE, Material.CHAPA, Material.MADEIRA_LEVE)));
	public static final Block ANDAIME = registrar("andaime", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			memo(e -> {
				VoxelShape s = Block.box(0, 14, 15, 16, 16, 16);
				if (e.getValue(TUBO)) {
					s = Shapes.or(s, Block.box(0, 0, 0, 2, 16, 2), Block.box(0, 0, 14, 2, 16, 16));
				}
				if (e.getValue(PRANCHA)) {
					s = Shapes.or(s, Block.box(0, 0, 0, 16, 1, 16));
				}
				return s;
			}), TUBO, PRANCHA, TELA, COR_3));
	public static final Block ANDAIME_CAIDO = registrar("andaime_caido", PecaDaRua3.de(metal(MapColor.METAL).strength(1.0F, 4.0F),
			e -> Block.box(0, 0, 0, 16, 3, 16), FORMA_3, COR_3));
	public static final Block CACAMBA_DE_ENTULHO = registrar("cacamba_de_entulho", PecaDaRua3.de(metal(MapColor.COLOR_YELLOW).strength(3.0F, 6.0F),
			memo(e -> e.getValue(ESTADO_5) == CACAMBA_TOMBADA ? Block.box(0, 0, 0, 16, 12, 16) : Block.box(0, 0, 0, 16, 16, 16)), PARTE_6, COR_5,
			ESTADO_5));
	public static final Block COLUNA_DO_CORETO = registrar("coluna_do_coreto", PecaDaRua3.de(metal(MapColor.COLOR_GREEN).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(2.0F, 6.0F),
			memo(e -> e.getValue(FORMA_3) == TOCO ? Block.box(6, 0, 6, 10, 7, 10) : CANO), FORMA_3, COR_3));
	public static final Block PNEU_PLACA = registrar("pneu_placa", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(1.0F, 3.0F)
			.sound(SonsDosMateriais.tipo(Material.BORRACHA)).noOcclusion(), memo(e -> switch (e.getValue(FORMA_4)) {
				case PNEU_CAIDO -> Block.box(1, 0, 1, 15, 4, 15);
				case POSTE_DEITADO -> Block.box(6, 0, 0, 10, 4, 16);
				case PNEU_NO_POSTE -> Shapes.or(Block.box(1, 1, 1, 15, 15, 5), Block.box(6, 0, 9, 10, 16, 13));
				default -> Block.box(6, 0, 9, 10, 16, 13);
			}), FORMA_4));
	/**
	 * A defensa: a forma do estado vale sem a ficha (a de antes); com ela, a corda (a DefensaMetalica lê o block entity: a forma dinâmica, a
	 * frente B3 dos ajustes, 22/11/2026).
	 */
	public static final Block DEFENSA_METALICA = registrar("defensa_metalica", PecaDaRua3.de(DefensaMetalica::new,
			metal(MapColor.METAL).strength(3.0F, 6.0F).dynamicShape(), memo(e -> switch (e.getValue(FORMA_7)) {
				case LAMINA_NO_CHAO -> Shapes.or(Block.box(0, 0, 2, 16, 2, 8), Block.box(7, 0, 9, 9, 11, 11));
				case SO_O_POSTE, POSTE_TORTO -> Block.box(7, 0, 8, 9, 11, 11);
				case PENDURADA -> Block.box(0, 0, 4, 16, 8, 12);
				default -> Block.box(0, 0, 5, 16, 12, 11);
			}), ANGULO, FORMA_7, FERRUGEM_FORTE, CONTINUA));
	public static final Block CRUZ_DE_BEIRA_DE_ESTRADA = registrar("cruz_de_beira_de_estrada", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.SNOW).strength(1.0F, 3.0F).sound(SoundType.WOOD).noOcclusion(), memo(e -> switch (e.getValue(FORMA_7)) {
				case CRUZ_CAIDA -> Block.box(1, 0, 1, 15, 3, 15);
				case CAPELINHA, CAPELINHA_SEM_VIDRO -> Block.box(3, 0, 3, 13, 15, 13);
				case DUAS_CRUZES -> Block.box(1, 0, 4, 15, 15, 12);
				default -> Block.box(5, 0, 5, 11, 16, 11);
			}), FORMA_7));
	public static final Block GUARITA_DE_TAXI = registrar("guarita_de_taxi", PecaDaRua3.de(metal(MapColor.SNOW).strength(2.5F, 6.0F),
			memo(e -> e.getValue(ESTADO_3) == GUARITA_TOMBADA ? Block.box(0, 0, 1, 16, 13, 15) : Block.box(1, 0, 1, 15, 16, 15)), BlocosDaRua.CIMA,
			ESTADO_3));
	public static final Block VAGA_PINTADA = registrar("vaga_pintada", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
			.strength(0.5F).noCollission().noOcclusion(), e -> CHAO_FINO, FORMA_5, BlocosDaRua2R.LAJE, APAGADA));

	/** A ficha da defensa contínua (o block entity do bloco dono: a frente B3 dos ajustes da Alpha, 22/11/2026). */
	public static final BlockEntityType<DefensaBlockEntity> TIPO_DEFENSA = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			DevilsDenRuinas.id("defensa_metalica"), BlockEntityType.Builder.of(DefensaBlockEntity::new, DEFENSA_METALICA).build(null));

	private BlocosDaRua3R() {
	}

	/** A forma guardada por estado (como a 2R; redundante desde 21/11/2026: a PecaDaRua3 também guarda a forma girada por estado). */
	private static PecaDaRua3.Forma memo(PecaDaRua3.Forma f) {
		java.util.Map<BlockState, VoxelShape> m = new java.util.concurrent.ConcurrentHashMap<>();
		return e -> m.computeIfAbsent(e, f::de);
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

	/** Todos os blocos da 3R (o cliente põe a camada recortada em todos). */
	public static List<Block> todos() {
		return List.of(CARTAZ_COLADO, CARTAZ_NO_POSTE, TAPUME, ANDAIME, ANDAIME_CAIDO, CACAMBA_DE_ENTULHO, COLUNA_DO_CORETO, PNEU_PLACA, DEFENSA_METALICA,
				CRUZ_DE_BEIRA_DE_ESTRADA, GUARITA_DE_TAXI, VAGA_PINTADA);
	}

	/** As cores do tinto (o cliente): a caçamba (amarela, laranja, azul, verde, vermelha), a tela (verde, azul, laranja) e a coluna do coreto. */
	public static int cor(BlockState s) {
		if (s.is(CACAMBA_DE_ENTULHO)) {
			return new int[] {0xE8B828, 0xE07A26, 0x3466B0, 0x3E8E4E, 0xB83A30}[s.getValue(COR_5)];
		}
		if (s.is(ANDAIME) || s.is(ANDAIME_CAIDO)) {
			return new int[] {0x3E9A52, 0x3A6CC0, 0xE8742A}[s.getValue(COR_3)];
		}
		if (s.is(COLUNA_DO_CORETO)) {
			return new int[] {0x3C6E48, 0xE4E2DA, 0x8E3A2C}[s.getValue(COR_3)];
		}
		return 0xFFFFFF;
	}

	/** Chamado no início do mod (depois dos blocos da 2R): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos().forEach(aba::accept));
	}
}
