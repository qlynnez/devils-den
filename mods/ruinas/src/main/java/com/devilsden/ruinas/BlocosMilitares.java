package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.Lona;
import com.devilsden.ruinas.bloco.MastroDeTrelica;
import com.devilsden.ruinas.bloco.PecaComForma;
import com.devilsden.ruinas.bloco.PecaVirada;
import com.devilsden.ruinas.bloco.Vara;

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
 * Os blocos das bases militares e dos bloqueios das rodovias (16/10/2026; numa classe à parte, como os da polícia; proposta do agente):
 * os SACOS DE AREIA, a parede de sacos em três fiadas desencontradas, ao longo de x quando a frente é o norte (a PecaVirada, como a
 * barreira de concreto). A concertina, o holofote e a barreira de concreto são os da polícia (BlocosDaPolicia).
 * <p>
 * ⛑ 16/10/2026 (a ressalva do dono: "senti a falta da adição de algumas tendas improvisadas dos soldados, onde apenas colocar um veículo
 * blindado estacionado deu a impressão de ser muito superficial"): O ACAMPAMENTO dos soldados, nos bloqueios e nas bases: a LONA das
 * barracas (verde-oliva e areia; a rampa, a rasgada e a parede: Lona), a VARA da estrutura (Vara), o CATRE, a MESA DOBRÁVEL, os GALÕES,
 * a CAIXA MILITAR, o VARAL com os panos e o LIXO do acampamento (as PecaVirada). As texturas e os JSON saem do lab/gera_militar.py. Sem
 * palavra, sem insígnia, sem estêncil.
 * <p>
 * A DECORAÇÃO PARTE 3, A FRENTE 2B (30/10/2026; a lista em docs/design/estudos/decoracao3/lista.md, 3.3; proposta do agente): a caixa
 * militar, os sacos de areia, o catre e a mesa dobrável ganham a FORMA (a PecaComForma; a forma 0 é a de antes: o mundo de antes sai igual);
 * os blocos novos do acampamento e do bloqueio: o OURIÇO (e o dente de concreto), a REDE DE CAMUFLAGEM, o MAPA DE OPERAÇÕES, o GERADOR DE
 * CAMPANHA, os COTURNOS, o EQUIPAMENTO do soldado, o RÁDIO DE CAMPANHA, os CUNHETES vazios, a CONCERTINA CORTADA e a BARREIRA TOMBADA (as
 * formas do bloqueio rompido), e o MASTRO DE TRELIÇA das antenas. As formas de cada um, na ordem do extra do Material, estão aqui; o desenho,
 * no lab/gera_militar.py. Os miúdos do chão (os coturnos, o equipamento, o rádio) não têm colisão. Prontos para a decoração emprestar por
 * dentro (o alojamento, o paiol, a guarita: a 2S).
 */
public final class BlocosMilitares {
	/** As formas (2B): 0 a parede de 3 fiadas de antes, 1 a baixa de 2, 2 a rasgada com a areia escorrida, 3 o saco solto, 4 a murcha. */
	public static final Block SACOS_DE_AREIA = registrar("sacos_de_areia", new PecaComForma(BlockBehaviour.Properties.of().mapColor(MapColor.SAND)
			.strength(1.2F, 4.0F).sound(SoundType.WOOL).noOcclusion(), new VoxelShape[] {Block.box(0, 0, 2, 16, 16, 14), Block.box(0, 0, 2, 16, 10, 14),
				Shapes.or(Block.box(0, 0, 2, 16, 12, 14), Block.box(3, 0, 0, 13, 4, 2)), Block.box(2, 0, 5, 14, 5, 11), Block.box(0, 0, 2, 16, 6, 14)},
			null));
	// o acampamento (16/10/2026)
	public static final Block LONA_VERDE = registrar("lona_verde", new Lona(lona(MapColor.COLOR_GREEN)));
	public static final Block LONA_AREIA = registrar("lona_areia", new Lona(lona(MapColor.SAND)));
	public static final Block VARA = registrar("vara", new Vara(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F)
			.sound(SoundType.WOOD).noOcclusion()));
	/** As formas (2B): 0 o catre de antes, 1 o dobrado de pé encostado, 2 sem a lona (só a armação). */
	public static final Block CATRE = registrar("catre", new PecaComForma(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(0.6F).sound(SoundType.WOOL).noOcclusion(), Block.box(0, 0, 2, 16, 6.5, 14), Block.box(2, 0, 5, 14, 14, 11),
			Block.box(0, 0, 2, 16, 6.5, 14)));
	/** As formas (2B): 0 a mesa de antes, 1 a fechada de pé, 2 a tombada de lado. */
	public static final Block MESA_DOBRAVEL = registrar("mesa_dobravel", new PecaComForma(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
			.strength(0.8F).sound(SoundType.WOOD).noOcclusion(), Block.box(0, 0, 1, 16, 13.5, 15), Block.box(0, 0, 6, 16, 15, 10),
			Block.box(0, 0, 0, 16, 14, 4)));
	public static final Block GALOES = registrar("galoes", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(1.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion(), Block.box(2, 0, 2, 14, 10.5, 13)));
	/** As formas (2B, a caixa_militar_aberta): 0 a fechada de antes, 1 a aberta com a palha, 2 a tampa no chão, 3 a arrombada, 4 a desmanchada. */
	public static final Block CAIXA_MILITAR = registrar("caixa_militar", new PecaComForma(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(1.5F).sound(SoundType.WOOD).noOcclusion(), new VoxelShape[] {Block.box(0, 0, 2.5, 16, 9, 13.5),
				Shapes.or(Block.box(1, 0, 3, 15, 8, 13), Block.box(0.5, 8, 12.5, 15.5, 16, 13.5)),
				Shapes.or(Block.box(1, 0, 3, 15, 8, 13), Block.box(0, 0, 13.5, 16, 1, 16)),
				Shapes.or(Block.box(1, 0, 3, 15, 8, 13), Block.box(0, 0, 0, 16, 1, 3)), Block.box(0, 0, 0, 16, 2, 16)},
			new VoxelShape[] {null, Block.box(1, 0, 3, 15, 8, 13), Block.box(1, 0, 3, 15, 8, 13), Block.box(1, 0, 3, 15, 8, 13), Shapes.empty()}));
	public static final Block VARAL = registrar("varal", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL).strength(0.2F)
			.sound(SoundType.WOOL).noOcclusion().noCollission(), Block.box(0, 7, 7, 16, 14, 9)));
	public static final Block LIXO_DE_ACAMPAMENTO = registrar("lixo_de_acampamento", new PecaVirada(BlockBehaviour.Properties.of()
			.mapColor(MapColor.DIRT).strength(0.1F).sound(SoundType.GRAVEL).noOcclusion().noCollission(), Block.box(0, 0, 0, 16, 2, 16)));
	// ---- a decoração parte 3, a frente 2B (30/10/2026): os blocos novos, no fim ----
	/** O OURIÇO e o DENTE de concreto: 0 o ouriço de pé, 1 tombado, 2 meio enterrado, 3 o dente inteiro, 4 o dente partido com o vergalhão. */
	public static final Block OURICO = registrar("ourico", new PecaComForma(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
			.requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).noOcclusion(), Block.box(1, 0, 1, 15, 15, 15),
			Block.box(0, 0, 1, 16, 12, 15), Block.box(1, 0, 1, 15, 11, 15), Block.box(1, 0, 1, 15, 12, 15), Block.box(1, 0, 1, 15, 8, 15)));
	/**
	 * A REDE DE CAMUFLAGEM (forma = a cor × 4 + o jeito; a cor 0 a verde, 1 a areia): 0 o teto esticado (no pé do bloco, sobre as varas), 1 o
	 * teto rasgado com a ponta pendurada, 2 a parede pendurada na vara, 3 a caída amontoada no chão. Sem colisão (a caída é passável).
	 */
	public static final Block REDE_DE_CAMUFLAGEM = registrar("rede_de_camuflagem", new PecaComForma(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_GREEN).strength(0.3F).sound(SoundType.WOOL).noOcclusion().noCollission(), Block.box(0, 0, 0, 16, 2, 16),
			Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 7, 16, 16, 9), Block.box(0, 0, 0, 16, 4, 16), Block.box(0, 0, 0, 16, 2, 16),
			Block.box(0, 0, 0, 16, 2, 16), Block.box(0, 0, 7, 16, 16, 9), Block.box(0, 0, 0, 16, 4, 16)));
	/**
	 * O MAPA DE OPERAÇÕES, sem letra nem número (a frente olha para fora da parede): 0 na parede, 1 e 2 a ponta esquerda e a direita da carta
	 * emendada, 3 o rasgado com o canto pendurado, 4 o arrancado (os alfinetes e o retângulo mais claro), 5 no cavalete de tubo, 6 o cavalete
	 * caído, 7 a planta da cava (os anéis das bancadas e a foto aérea: o escritório da mina). Os de parede sem colisão.
	 */
	public static final Block MAPA_DE_OPERACOES = registrar("mapa_de_operacoes", new PecaComForma(BlockBehaviour.Properties.of()
			.mapColor(MapColor.TERRACOTTA_WHITE).strength(0.4F).sound(SoundType.WOOD).noOcclusion(), new VoxelShape[] {Block.box(0, 2, 15, 16, 14, 16),
				Block.box(0, 2, 15, 16, 14, 16), Block.box(0, 2, 15, 16, 14, 16), Block.box(0, 2, 15, 16, 14, 16), Block.box(0, 2, 15.5, 16, 14, 16),
				Block.box(1, 0, 6, 15, 16, 10), Block.box(0, 0, 1, 16, 3, 15), Block.box(0, 2, 15, 16, 14, 16)},
			new VoxelShape[] {Shapes.empty(), Shapes.empty(), Shapes.empty(), Shapes.empty(), Shapes.empty(), Block.box(2, 0, 7, 14, 16, 9), Shapes.empty(),
				Shapes.empty()}));
	/**
	 * O GERADOR DE CAMPANHA, apagado: 0 o inteiro com o cabo enrolado (oliva), 1 sem o cabo (desenrolado: o cabo no chão é um fio, a base 7), 2
	 * o saqueado sem o alternador, 3 tombado de lado, 4 coberto com a lona amarrada, 5 o inteiro amarelo de obra, 6 o amarelo saqueado, 7 o
	 * amarelo tombado.
	 */
	public static final Block GERADOR_DE_CAMPANHA = registrar("gerador_de_campanha", new PecaComForma(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_GREEN).requiresCorrectToolForDrops().strength(2.0F, 4.0F).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).noOcclusion(),
			Block.box(0, 0, 3, 16, 11, 13), Block.box(0, 0, 3, 16, 11, 13), Block.box(0, 0, 3, 16, 11, 13), Block.box(0, 0, 0, 16, 10, 11),
			Block.box(0, 0, 2, 16, 12, 14), Block.box(0, 0, 3, 16, 11, 13), Block.box(0, 0, 3, 16, 11, 13), Block.box(0, 0, 0, 16, 10, 11)));
	/**
	 * Os COTURNOS (o 1º do módulo do calçado, lab/calcado.py): 0 o par de pé, 1 um caído, 2 os dois cruzados, 3 um pé só, 4 o par marrom-areia,
	 * 5 o par com o cano dobrado, 6 um caído (areia), 7 cruzados (areia). Sem colisão.
	 */
	public static final Block COTURNOS = registrar("coturnos", miudo(SoundType.WOOL, MapColor.COLOR_BLACK, Block.box(3, 0, 3, 13, 7, 13)));
	/**
	 * O EQUIPAMENTO DO SOLDADO (a mochila de campanha é o 1º desenho da mochila, lab/mochila.py): 0 a mochila de pé com o isolante, 1 a mochila
	 * de bruços, 2 o saco de lona deitado, 3 o capacete de boca para cima, 4 o capacete de lado com a rede, 5 o capacete de piloto. Sem emblema;
	 * sem colisão.
	 */
	public static final Block EQUIPAMENTO_DE_SOLDADO = registrar("equipamento_de_soldado", miudo(SoundType.WOOL, MapColor.COLOR_GREEN, Block.box(4, 0, 5, 12, 11, 11),
			Block.box(3, 0, 4, 13, 5, 12), Block.box(2, 0, 5, 14, 5, 11), Block.box(4, 0, 4, 12, 4, 12), Block.box(4, 0, 4, 12, 7, 12),
			Block.box(4, 0, 4, 12, 7, 12)));
	/**
	 * O RÁDIO E O TELEFONE DE CAMPANHA, mudos: 0 o rádio de mochila com a antena dobrada, 1 o rádio deitado com a antena esticada no chão, 2 o
	 * telefone com o fone no gancho, 3 com o fone fora do gancho, 4 o carretel com o fio puxado, 5 o rádio aberto e saqueado. Sem colisão.
	 */
	public static final Block RADIO_DE_CAMPANHA = registrar("radio_de_campanha", miudo(SonsDosMateriais.tipo(Material.CHAPA), MapColor.COLOR_GREEN, Block.box(4, 0, 5, 12, 9, 11),
			Block.box(2, 0, 4, 14, 4, 12), Block.box(5, 0, 5, 11, 5, 11), Block.box(4, 0, 4, 12, 5, 12), Block.box(4, 0, 4, 12, 7, 12),
			Block.box(2, 0, 3, 14, 6, 13)));
	/**
	 * Os CUNHETES VAZIOS (as latas de munição, vazias, sem estêncil): 0 a pilha de 3 fechada (meia colisão), 1 a de 2 com a de cima aberta, 2
	 * uma deitada com a tampa solta, 3 espalhadas, 4 a amassada sem a tampa. As soltas, passáveis.
	 */
	public static final Block CUNHETES_VAZIOS = registrar("cunhetes_vazios", new PecaComForma(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN)
			.strength(1.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion(), new VoxelShape[] {Block.box(3, 0, 5, 13, 15, 11), Block.box(3, 0, 5, 13, 11, 11),
				Block.box(2, 0, 4, 14, 5, 12), Block.box(1, 0, 1, 15, 5, 15), Block.box(3, 0, 4, 13, 5, 12)},
			new VoxelShape[] {Block.box(3, 0, 5, 13, 8, 11), Block.box(3, 0, 5, 13, 8, 11), Shapes.empty(), Shapes.empty(), Shapes.empty()}));
	/** A CONCERTINA CORTADA (o bloqueio rompido): o rolo aberto e achatado no acostamento, ao longo de x quando a frente é o norte. */
	public static final Block CONCERTINA_CORTADA = registrar("concertina_cortada", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.strength(2.0F, 6.0F).sound(SoundType.CHAIN).noOcclusion(), Block.box(0, 0, 2, 16, 4, 14)));
	/** A BARREIRA DE CONCRETO TOMBADA (o bloqueio rompido): o "new jersey" deitado de lado, a base para a frente. */
	public static final Block BARREIRA_TOMBADA = registrar("barreira_tombada", new PecaVirada(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops().strength(2.5F, 6.0F).noOcclusion(), Block.box(0, 0, 1.5, 16, 10, 14.5)));
	/** O MASTRO DE TRELIÇA das antenas da base (de pé ou deitado). */
	public static final Block MASTRO_DE_TRELICA = registrar("mastro_de_trelica", new MastroDeTrelica(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion()));

	private BlocosMilitares() {
	}

	/** Um miúdo do chão com formas, sem colisão (os coturnos, o equipamento, o rádio), com o som do material dele (a S0). */
	private static Block miudo(SoundType som, MapColor cor, VoxelShape... contornos) {
		VoxelShape[] semColisao = new VoxelShape[contornos.length];
		java.util.Arrays.fill(semColisao, Shapes.empty());
		return new PecaComForma(BlockBehaviour.Properties.of().mapColor(cor).strength(0.3F).sound(som).noOcclusion().noCollission(), contornos,
				semColisao);
	}

	private static BlockBehaviour.Properties lona(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).strength(0.5F).sound(SoundType.WOOL).noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Chamado no início do mod (depois dos blocos da polícia): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		List<Block> todos = List.of(SACOS_DE_AREIA, LONA_VERDE, LONA_AREIA, VARA, CATRE, MESA_DOBRAVEL, GALOES, CAIXA_MILITAR, VARAL, LIXO_DE_ACAMPAMENTO,
				OURICO, REDE_DE_CAMUFLAGEM, MAPA_DE_OPERACOES, GERADOR_DE_CAMPANHA, COTURNOS, EQUIPAMENTO_DE_SOLDADO, RADIO_DE_CAMPANHA, CUNHETES_VAZIOS,
				CONCERTINA_CORTADA, BARREIRA_TOMBADA, MASTRO_DE_TRELICA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
	}
}
