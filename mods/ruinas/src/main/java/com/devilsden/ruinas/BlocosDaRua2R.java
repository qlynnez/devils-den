package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SomDoEstado;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.CalcadaDoLote;
import com.devilsden.ruinas.bloco.LajeDaCalcadaDoLote;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Os blocos novos da FRENTE 2R da decoração parte 3 (a onda 2, 30/10/2026; a família Rc, as Ruínas da cidade; ⚑ proposta do agente, para o dono
 * julgar nas fotos). Nenhuma letra em nenhum (a regra do dono: só os números e o STOP); nada aceso, nada se mexe, a sirene muda e parada. As
 * texturas 16 × 16, os modelos, os blockstates, o loot, os nomes e as tags saem do lab/gera_rua_2r.py (o prefixo r2_ nos arquivos). As formas
 * olham para o norte (a frente em z = 0, como a PecaDaRua3); o FACING gira.
 * <ul>
 * <li>a SIRENE DE ALERTA da defesa civil (a cabeça no alto do poste): a forma (0 as 4 cornetas, 1 as 3 cornetas, 2 o cogumelo, 3 a cabeça
 * caída no chão, 4 a corneta caída no pé do poste) e a ferrugem (1 a 3); a CAIXA DE COMANDO no pé do poste (o cano do poste com a caixa de
 * chapa na frente: 0 fechada com o cadeado, 1 aberta com os fios cortados);</li>
 * <li>a BANCA DE JORNAL de chapa (3 × 2 blocos por 2 de alto e o teto): a parte (0 a 2 a fileira da frente, da esquerda para a direita de
 * quem olha a banca; 3 a 5 a de trás; 6 a porta arrancada no chão), o cima, o estado (0 fechada com as portas abaixadas, 1 aberta e revirada,
 * 2 arrombada, 3 queimada, 4 só a armação) e a cor (0 verde, 1 azul, 2 cinza; 3 a 5 as mesmas desbotadas);</li>
 * <li>o PICTOGRAMA PINTADO na parede (0 o ônibus, 1 a bicicleta, 2 o patinete; inteiro ou apagado) e a PINTURA NO CHÃO da zona dos patinetes
 * (0 a borda, 1 o canto, 2 o pictograma do patinete; inteira ou apagada; na laje, desenhada meio bloco abaixo): sem colisão;</li>
 * <li>a TRAVA DE BICICLETA da doca (0 inteira, 1 a garra partida, 2 só a chapa com os parafusos; a cor da frota), o TOTEM da estação (dois
 * blocos: 0 inteiro, 1 a tela estilhaçada, 2 sem o painel solar, 3 caído) e o POSTE DE RECARGA dos patinetes (0 reto, 1 torto);</li>
 * <li>a TAMPA DE BUEIRO no topo do bloco do chão (o piso: 0 a 3 os asfaltos, 4 a calçada; a forma: 0 a tampa de ferro, 1 a grelha da
 * sarjeta, 2 a tampa de concreto da caixa da calçada; o estado: 0 inteira, 1 rachada, 2 afundada ou entupida, 3 deslocada, sem uma barra ou
 * aberta e vazia) e o FUNDO DO BUEIRO (0 o lixo no fundo do poço raso, 1 o degrau de ferro na parede, de subir);</li>
 * <li>o POSTE DE DESCIDA dos bombeiros: a forma (0 o cano, 1 o tapete com o pé do cano, 2 só o tapete, 3 o guarda-corpo do furo com o cano, 4 o
 * guarda-corpo do furo aberto, 5 o guarda-corpo torto com o cano, 6 o alto do cano com a flange no teto, 7 o cano deitado no chão);</li>
 * <li>a CATRACA do metrô (0 inteira com o braço travado, 1 o braço caído, 2 sem o braço, 3 a tampa aberta com o cofre vazio, 4 arrancada, só
 * a chapa com os parafusos, 5 tombada) e o PORTÃO DE SERVIÇO na ponta da linha (0 fechado, 1 aberto, 2 arrancado, a folha no chão);</li>
 * <li>a MÁQUINA DE BILHETES (dois blocos: 0 inteira, 1 a tela estilhaçada, 2 arrombada, a porta aberta e o cofre vazio, 3 tombada de cara no
 * chão, 4 sem a frente; a cor da linha) e o GUICHÊ da bilheteria (o vidro com o furo de voz e a concha do troco: 0 inteiro, 1 trincado, 2 sem
 * o vidro);</li>
 * <li>o PORTÃO SANFONADO, a grade pantográfica de 3 de largura (a parte 0 a ponta do fecho, 1 o meio, 2 a ponta do feixe; a linha 0 a de
 * baixo, 1 a do meio, 2 a de cima com o trilho; o estado 0 fechado com o cadeado, 1 meio aberto, 2 aberto, o feixe no canto, 3 arrombado, as
 * barras do meio dobradas, 4 caído no chão, 5 o cadeado cortado com a corrente pendurada; a cor 0 cinza, 1 verde, 2 preto);</li>
 * <li>a CALÇADA DE CADA LOTE (o bloco e a laje: CalcadaDoLote e LajeDaCalcadaDoLote).</li>
 * </ul>
 */
public final class BlocosDaRua2R {
	public static final IntegerProperty FORMA_8 = IntegerProperty.create("forma", 0, 7);
	public static final IntegerProperty FORMA_5 = IntegerProperty.create("forma", 0, 4);
	public static final IntegerProperty FORMA_3 = IntegerProperty.create("forma", 0, 2);
	public static final IntegerProperty ESTADO_2 = IntegerProperty.create("estado", 0, 1);
	public static final IntegerProperty ESTADO_6 = IntegerProperty.create("estado", 0, 5);
	public static final IntegerProperty PARTE_7 = IntegerProperty.create("parte", 0, 6);
	public static final IntegerProperty PARTE_3 = IntegerProperty.create("parte", 0, 2);
	public static final IntegerProperty LINHA = IntegerProperty.create("linha", 0, 2);
	public static final IntegerProperty COR_6 = IntegerProperty.create("cor", 0, 5);
	public static final IntegerProperty COR_3 = IntegerProperty.create("cor", 0, 2);
	public static final IntegerProperty DESENHO = IntegerProperty.create("desenho", 0, 2);
	public static final IntegerProperty PISO = IntegerProperty.create("piso", 0, 4);
	public static final BooleanProperty LAJE = BooleanProperty.create("laje");

	/** As formas e os estados que a conta usa (os nomes estão no javadoc da classe). */
	public static final int SIRENE_QUATRO = 0, SIRENE_TRES = 1, SIRENE_COGUMELO = 2, SIRENE_NO_CHAO = 3, CORNETA_NO_CHAO = 4;
	public static final int BANCA_FECHADA = 0, BANCA_ABERTA = 1, BANCA_ARROMBADA = 2, BANCA_QUEIMADA = 3, BANCA_ARMACAO = 4, PORTA_NO_CHAO = 6;
	public static final int TAMPA = 0, GRELHA = 1, CAIXA = 2;
	public static final int DESCIDA_CANO = 0, DESCIDA_TAPETE = 1, SO_O_TAPETE = 2, GUARDA_CORPO = 3, FURO_ABERTO = 4, GUARDA_CORPO_TORTO = 5,
			DESCIDA_TOPO = 6, CANO_DEITADO = 7;
	public static final int CATRACA_INTEIRA = 0, BRACO_CAIDO = 1, SEM_BRACO = 2, TAMPA_ABERTA = 3, CATRACA_ARRANCADA = 4, CATRACA_TOMBADA = 5;
	public static final int PORTAO_FECHADO = 0, PORTAO_ABERTO = 1, PORTAO_ARRANCADO = 2;
	public static final int MAQUINA_INTEIRA = 0, TELA_ESTILHACADA = 1, MAQUINA_ARROMBADA = 2, MAQUINA_TOMBADA = 3, SEM_A_FRENTE = 4;
	public static final int SANFONADO_FECHADO = 0, SANFONADO_MEIO = 1, SANFONADO_ABERTO = 2, SANFONADO_ARROMBADO = 3, SANFONADO_CAIDO = 4,
			SANFONADO_CADEADO_CORTADO = 5;

	private static final VoxelShape PLACA_FINA = Block.box(1, 1, 15, 15, 15, 16);
	private static final VoxelShape CHAO_FINO = Block.box(0, 0, 0, 16, 0.5, 16);
	private static final VoxelShape CANO = Block.box(7, 0, 7, 9, 16, 9);
	private static final VoxelShape TAPETE = Block.box(2, 0, 2, 14, 1, 14);
	private static final VoxelShape CORRIMAO = Shapes.or(Block.box(0, 0, 0, 1, 16, 16), Block.box(15, 0, 0, 16, 16, 16), Block.box(0, 0, 15, 16, 16, 16));
	private static final VoxelShape PANO_DO_PORTAO = Block.box(0, 0, 7, 16, 16, 9);

	public static final Block SIRENE_DE_ALERTA = registrar("sirene_de_alerta", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			memo(e -> switch (e.getValue(FORMA_5)) {
				case SIRENE_NO_CHAO -> Block.box(1, 0, 1, 15, 8, 15);
				case CORNETA_NO_CHAO -> Block.box(4, 0, 2, 12, 6, 14);
				default -> Block.box(1, 0, 1, 15, 12, 15);
			}), FORMA_5, BlocosDaRua.FERRUGEM));
	public static final Block CAIXA_DE_COMANDO = registrar("caixa_de_comando", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			memo(e -> Shapes.or(Block.box(6, 0, 6, 10, 16, 10), Block.box(4, 3, 1, 12, 13, 6))), ESTADO_2));
	public static final Block BANCA_DE_JORNAL = registrar("banca_de_jornal", PecaDaRua3.de(metal(MapColor.COLOR_GREEN).strength(2.0F, 6.0F),
			memo(BlocosDaRua2R::formaDaBanca), PARTE_7, BlocosDaRua.CIMA, BlocosDaRua.ESTADO_5, COR_6));
	public static final Block PICTOGRAMA_PINTADO = registrar("pictograma_pintado", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.QUARTZ).strength(0.5F).noCollission().noOcclusion(), e -> PLACA_FINA, DESENHO, ESTADO_2));
	public static final Block PINTURA_NO_CHAO = registrar("pintura_no_chao", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.QUARTZ).strength(0.5F).noCollission().noOcclusion(), e -> CHAO_FINO, FORMA_3, ESTADO_2, LAJE));
	public static final Block TRAVA_DE_BICICLETA = registrar("trava_de_bicicleta", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			memo(e -> e.getValue(BlocosDaRua.ESTADO_3) == 2 ? Block.box(0, 0, 5, 16, 2, 11) : Shapes.or(Block.box(0, 0, 5, 16, 2, 11),
					Block.box(7, 0, 6, 9, 12, 10))), BlocosDaRua.ESTADO_3, BlocosDaRua.COR));
	public static final Block TOTEM_DE_ALUGUEL = registrar("totem_de_aluguel", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			memo(e -> e.getValue(BlocosDaRua.ESTADO_4) == 3 ? (e.getValue(BlocosDaRua.CIMA) ? Block.box(3, 0, 0, 13, 6, 16) : Block.box(2, 0, 2, 14, 2, 14))
					: e.getValue(BlocosDaRua.CIMA) ? Block.box(3, 0, 5, 13, 13, 11) : Block.box(3, 0, 5, 13, 16, 11)),
			BlocosDaRua.CIMA, BlocosDaRua.ESTADO_4, BlocosDaRua.COR));
	public static final Block POSTE_DE_RECARGA = registrar("poste_de_recarga", PecaDaRua3.de(metal(MapColor.METAL).strength(1.5F, 6.0F),
			memo(e -> e.getValue(ESTADO_2) == 1 ? Block.box(5, 0, 3, 11, 13, 11) : Block.box(6, 0, 6, 10, 14, 10)), ESTADO_2, BlocosDaRua.COR));
	public static final Block TAMPA_DE_BUEIRO = registrar("tampa_de_bueiro", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
			.instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F), null, PISO, FORMA_3, BlocosDaRua.ESTADO_4)
			.comSom(SomDoEstado.de(FORMA_3, Material.ACO_PESADO, Material.GRADE, Material.ENTULHO)));
	public static final Block FUNDO_DE_BUEIRO = registrar("fundo_de_bueiro", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
			.strength(1.0F, 4.0F).noOcclusion(), memo(e -> e.getValue(ESTADO_2) == 1 ? Block.box(3, 6, 13, 13, 8, 16) : Block.box(0, 0, 0, 16, 4, 16)), ESTADO_2));
	public static final Block POSTE_DE_DESCIDA = registrar("poste_de_descida", PecaDaRua3.de(metal(MapColor.GOLD).strength(2.0F, 6.0F),
			memo(e -> switch (e.getValue(FORMA_8)) {
				case DESCIDA_TAPETE -> Shapes.or(TAPETE, CANO);
				case SO_O_TAPETE -> TAPETE;
				case GUARDA_CORPO, GUARDA_CORPO_TORTO -> Shapes.or(CORRIMAO, CANO);
				case FURO_ABERTO -> CORRIMAO;
				case CANO_DEITADO -> Block.box(7, 0, 0, 9, 2, 16);
				default -> CANO;
			}), FORMA_8));
	public static final Block CATRACA = registrar("catraca", PecaDaRua3.de(metal(MapColor.METAL).strength(2.5F, 6.0F),
			memo(e -> switch (e.getValue(ESTADO_6)) {
				case CATRACA_ARRANCADA -> Block.box(0, 0, 1, 5, 1, 15);
				case CATRACA_TOMBADA -> Block.box(0, 0, 1, 15, 5, 15);
				default -> Block.box(0, 0, 1, 5, 15, 15);
			}), ESTADO_6));
	public static final Block PORTAO_DE_SERVICO = registrar("portao_de_servico", PecaDaRua3.de(metal(MapColor.METAL).strength(2.5F, 6.0F),
			memo(e -> switch (e.getValue(BlocosDaRua.ESTADO_3)) {
				case PORTAO_ABERTO -> Shapes.or(Block.box(0, 0, 7, 2, 16, 9), Block.box(0, 0, 9, 1.5, 14, 16));
				case PORTAO_ARRANCADO -> Shapes.or(Block.box(0, 0, 7, 2, 16, 9), Block.box(2, 0, 2, 16, 1, 14));
				default -> Shapes.or(Block.box(0, 0, 7, 2, 16, 9), Block.box(2, 0, 7.5, 16, 14, 8.5));
			}), BlocosDaRua.ESTADO_3));
	public static final Block MAQUINA_DE_BILHETES = registrar("maquina_de_bilhetes", PecaDaRua3.de(metal(MapColor.METAL).strength(2.5F, 6.0F),
			memo(e -> e.getValue(BlocosDaRua.ESTADO_5) == MAQUINA_TOMBADA ? Block.box(1, 0, 0, 15, 8, 16)
					: e.getValue(BlocosDaRua.CIMA) ? Block.box(1, 0, 4, 15, 12, 12) : Block.box(1, 0, 4, 15, 16, 12)),
			BlocosDaRua.CIMA, BlocosDaRua.ESTADO_5, BlocosDaRua.COR));
	public static final Block GUICHE = registrar("guiche", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(0.6F)
			.sound(SoundType.GLASS).noOcclusion(), memo(e -> e.getValue(BlocosDaRua.ESTADO_3) == 2 ? Block.box(0, 0, 7.5, 16, 1, 8.5) : Block.box(0, 0, 7, 16, 16, 9)),
			BlocosDaRua.CIMA, BlocosDaRua.ESTADO_3));
	public static final Block PORTAO_SANFONADO = registrar("portao_sanfonado", PecaDaRua3.de(metal(MapColor.METAL).sound(SonsDosMateriais.tipo(Material.GRADE)).strength(3.0F, 6.0F),
			memo(BlocosDaRua2R::formaDoSanfonado), PARTE_3, LINHA, ESTADO_6, COR_3));
	public static final Block CALCADA_DO_LOTE = registrar("calcada_do_lote", new CalcadaDoLote(calcada()));
	public static final Block LAJE_DA_CALCADA_DO_LOTE = registrar("laje_da_calcada_do_lote", new LajeDaCalcadaDoLote(calcada()));

	private BlocosDaRua2R() {
	}

	/** A forma da banca (olhando para o norte, a frente em z = 0): as paredes de chapa de fora de cada célula, o teto no bloco de cima. */
	private static VoxelShape formaDaBanca(net.minecraft.world.level.block.state.BlockState e) {
		int parte = e.getValue(PARTE_7);
		if (parte == PORTA_NO_CHAO) {
			return Block.box(0, 0, 0, 16, 1, 16);
		}
		int estado = e.getValue(BlocosDaRua.ESTADO_5);
		boolean cima = e.getValue(BlocosDaRua.CIMA);
		int col = parte % 3;
		boolean frente = parte < 3;
		VoxelShape s = Shapes.empty();
		if (estado == BANCA_ARMACAO) {
			// só a armação: os cantos e, no de cima, o quadro do teto
			if (col == 0) {
				s = Shapes.or(s, Block.box(0, 0, frente ? 0 : 14, 2, 16, frente ? 2 : 16));
			}
			if (col == 2) {
				s = Shapes.or(s, Block.box(14, 0, frente ? 0 : 14, 16, 16, frente ? 2 : 16));
			}
			return s.isEmpty() ? Block.box(0, cima ? 14 : 0, 0, 16, cima ? 16 : 0.5, 16) : s;
		}
		if (frente && (estado == BANCA_FECHADA || estado == BANCA_QUEIMADA)) {
			s = Shapes.or(s, Block.box(0, 0, 0, 16, 16, 2));
		}
		if (!frente) {
			s = Shapes.or(s, Block.box(0, 0, 14, 16, 16, 16));
		}
		if (col == 0) {
			s = Shapes.or(s, Block.box(0, 0, 0, 2, 16, 16));
		}
		if (col == 2) {
			s = Shapes.or(s, Block.box(14, 0, 0, 16, 16, 16));
		}
		if (cima) {
			s = Shapes.or(s, Block.box(0, 13, 0, 16, 16, 16));
		}
		return s.isEmpty() ? Block.box(0, 0, 0, 16, 0.5, 16) : s;
	}

	/** A forma do portão sanfonado (olhando para o norte: a grade corre em x, no meio do bloco). */
	private static VoxelShape formaDoSanfonado(net.minecraft.world.level.block.state.BlockState e) {
		int parte = e.getValue(PARTE_3);
		return switch (e.getValue(ESTADO_6)) {
			case SANFONADO_CAIDO -> Block.box(0, 0, 0, 16, 1, 16);
			case SANFONADO_ABERTO -> parte == 2 ? Block.box(12, 0, 6, 16, 16, 10) : Block.box(0, 14, 7, 16, 16, 9);
			case SANFONADO_ARROMBADO -> parte == 1 ? Block.box(0, 0, 7.5, 1, 16, 8.5) : PANO_DO_PORTAO;
			default -> PANO_DO_PORTAO;
		};
	}

	/**
	 * A forma guardada por estado. Desde 21/11/2026 (a revisão independente), a PecaDaRua3 também guarda a forma girada por estado, no máximo
	 * uma por estado: o memo ficou redundante, um 2º mapa por estado, que não faz mal. Antes, ela guardava as giradas só pela forma do norte (a
	 * chave era o objeto), e a forma feita na hora, sem o memo, era uma chave nova a cada chamada (o mapa crescia sem fim).
	 */
	private static PecaDaRua3.Forma memo(PecaDaRua3.Forma f) {
		java.util.Map<net.minecraft.world.level.block.state.BlockState, VoxelShape> m = new java.util.concurrent.ConcurrentHashMap<>();
		return e -> m.computeIfAbsent(e, f::de);
	}

	private static BlockBehaviour.Properties metal(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).requiresCorrectToolForDrops().sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion();
	}

	private static BlockBehaviour.Properties calcada() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(1.5F, 6.0F);
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Todos os blocos da 2R (o cliente põe a camada recortada; o guichê, a translúcida). */
	public static List<Block> todos() {
		return List.of(SIRENE_DE_ALERTA, CAIXA_DE_COMANDO, BANCA_DE_JORNAL, PICTOGRAMA_PINTADO, PINTURA_NO_CHAO, TRAVA_DE_BICICLETA, TOTEM_DE_ALUGUEL,
				POSTE_DE_RECARGA, TAMPA_DE_BUEIRO, FUNDO_DE_BUEIRO, POSTE_DE_DESCIDA, CATRACA, PORTAO_DE_SERVICO, MAQUINA_DE_BILHETES, GUICHE,
				PORTAO_SANFONADO, CALCADA_DO_LOTE, LAJE_DA_CALCADA_DO_LOTE);
	}

	/** É a calçada de um lote (o bloco inteiro)? */
	public static boolean calcadaDoLote(net.minecraft.world.level.block.state.BlockState s) {
		return s.is(CALCADA_DO_LOTE);
	}

	/** É a laje de uma calçada (a de hoje ou a de um lote): a que a sapata de concreto troca debaixo das peças em pé? */
	public static boolean lajeDeCalcada(net.minecraft.world.level.block.state.BlockState s) {
		return s.is(BlocosRuinas.LAJE_DE_CALCADA) || s.is(LAJE_DA_CALCADA_DO_LOTE);
	}

	/** Chamado no início do mod (depois dos blocos da rua da 1R): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos().forEach(aba::accept));
	}
}
