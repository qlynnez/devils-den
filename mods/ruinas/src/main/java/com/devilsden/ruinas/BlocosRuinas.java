package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Banco;
import com.devilsden.ruinas.bloco.Bandeira;
import com.devilsden.ruinas.bloco.Bicicletario;
import com.devilsden.ruinas.bloco.Bomba;
import com.devilsden.ruinas.bloco.CamadaInclinada;
import com.devilsden.ruinas.bloco.Camadas;
import com.devilsden.ruinas.bloco.Cancela;
import com.devilsden.ruinas.bloco.CancelaBlockEntity;
import com.devilsden.ruinas.bloco.Cobertura;
import com.devilsden.ruinas.bloco.Conteiner;
import com.devilsden.ruinas.bloco.CruzDaFerrovia;
import com.devilsden.ruinas.bloco.FaixaDePedestre;
import com.devilsden.ruinas.bloco.Forma;
import com.devilsden.ruinas.bloco.Letreiro;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.ParaChoque;
import com.devilsden.ruinas.bloco.PecaDaCancela;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.Placa;
import com.devilsden.ruinas.bloco.Poste;
import com.devilsden.ruinas.bloco.PosteCaido;
import com.devilsden.ruinas.bloco.PosteTorto;
import com.devilsden.ruinas.bloco.Relogio;
import com.devilsden.ruinas.bloco.Semaforo;
import com.devilsden.ruinas.bloco.SinalDaFerrovia;
import com.devilsden.ruinas.bloco.Toldo;
import com.devilsden.ruinas.bloco.Trelica;
import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.TrilhoNaCurva;
import com.devilsden.ruinas.bloco.TrilhoNaPassagem;
import com.devilsden.ruinas.bloco.TrilhoSolto;
import com.devilsden.ruinas.bloco.Vergalhao;
import com.devilsden.ruinas.bloco.VidroQuebravel;
import com.devilsden.ruinas.bloco.Viga;
import com.devilsden.ruinas.cidade.VidroNaConstrucao;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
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
 *
 * Os dos estabelecimentos (M3c2, pedido do dono de 06/10/2026: "outros tipos de blocos que ajudem na
 * imersão"): o PAINEL de fachada em cinco cores, o LETREIRO de cada estabelecimento (sem palavra
 * nenhuma, só o desenho: o estilo é "sem país"), o TOLDO listrado, a BOMBA de combustível, a PORTA DE
 * AÇO de enrolar, o ALAMBRADO, o VIDRO FUMÊ, o piso da QUADRA (e a faixa dela), a BANDEIRA rasgada, os
 * PNEUS empilhados e o TAMBOR de óleo.
 *
 * Os do mobiliário das ruas (o ajuste do M4a, pedido do dono de 06/10/2026): a FAIXA DE PEDESTRE (o
 * asfalto do bioma pintado), o SEMÁFORO apagado (a cabeça; o poste e o braço são o POSTE), o POSTE TORTO
 * e o POSTE CAÍDO (no chão), as PEÇAS DO POSTE (o cotovelo, a ponta com a abraçadeira, o toco...: 07/10/2026), as PLACAS de PARE (a escrita, com STOP, vai para o mundo; a sem palavra
 * fica para comparar), de PEDESTRES, de ATENÇÃO e de ÔNIBUS, e a COBERTURA e o BANCO do ponto de ônibus.
 *
 * O BICICLETÁRIO das vilas (pedido do dono de 07/10/2026: "bicicletários (estruturas de ferro) nas cidades
 * menores"): o arco de ferro em U invertido, inteiro, torto ou caído, com a ferrugem de 1 a 3.
 *
 * A VIDRAÇA (a atualização de variação, a frente 2G, 17/10/2026; o pedido do dono, item 4): a placa de 2 px que trinca, fura, parte ao
 * meio ou estilhaça no ponto do golpe, no vidro comum e no fumê. As janelas dos prédios, da indústria, do metrô e do ponto de ônibus saem
 * nela; o VIDRO QUEBRADO, o VIDRO SUJO e o VIDRO FUMÊ de cima ficaram registrados como os DE ANTES (docs/arquitetura/19-o-vidro.md).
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
	/**
	 * O vidro da janela, quebrado, DE ANTES (até a frente 2G da atualização de variação, 17/10/2026): um painel (como a vidraça do jogo) com
	 * furos. Fica registrado (os saves de teste do dono não perdem bloco), fora da geração: as janelas saem na VIDRACA (o VidroQuebravel).
	 */
	public static final Block VIDRO_QUEBRADO_DE_ANTES = registrar("vidro_quebrado", new IronBarsBlock(BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
	public static final Block CALCADA = registrar("calcada", new Block(propriedadesDaCalcada()));
	public static final Block LAJE_DE_CALCADA = registrar("laje_de_calcada", new SlabBlock(propriedadesDaCalcada()));

	public static final Block VIGA_DE_METAL = registrar("viga_de_metal", new Viga(metal().sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(5.0F, 6.0F).noOcclusion()));
	public static final Block VERGALHAO = registrar("vergalhao", new Vergalhao(metal().sound(SonsDosMateriais.tipo(Material.METAL_MIUDO)).strength(2.0F, 6.0F).noOcclusion()));
	public static final Block CHAPA_ENFERRUJADA = registrar("chapa_enferrujada", new Block(metal().strength(3.0F, 6.0F)));
	public static final Block GRADE_ENFERRUJADA = registrar("grade_enferrujada", new IronBarsBlock(metal().sound(SonsDosMateriais.tipo(Material.GRADE)).strength(4.0F, 6.0F).noOcclusion()));
	/** O vidro que sobrou inteiro, sujo de poeira, DE ANTES (fora da geração desde a frente 2G, 17/10/2026: ver VIDRO_QUEBRADO_DE_ANTES). */
	public static final Block VIDRO_SUJO_DE_ANTES = registrar("vidro_sujo", new IronBarsBlock(BlockBehaviour.Properties.of()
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

	public static final Block PAINEL_VERMELHO = registrar("painel_vermelho", painel(MapColor.COLOR_RED));
	public static final Block PAINEL_AZUL = registrar("painel_azul", painel(MapColor.COLOR_BLUE));
	public static final Block PAINEL_VERDE = registrar("painel_verde", painel(MapColor.COLOR_GREEN));
	public static final Block PAINEL_AMARELO = registrar("painel_amarelo", painel(MapColor.COLOR_YELLOW));
	public static final Block PAINEL_BRANCO = registrar("painel_branco", painel(MapColor.QUARTZ));
	public static final Block LETREIRO_HOSPITAL = registrar("letreiro_hospital", letreiro(MapColor.QUARTZ));
	public static final Block LETREIRO_FARMACIA = registrar("letreiro_farmacia", letreiro(MapColor.QUARTZ));
	public static final Block LETREIRO_POSTO = registrar("letreiro_posto", letreiro(MapColor.COLOR_RED));
	public static final Block LETREIRO_MERCADO = registrar("letreiro_mercado", letreiro(MapColor.COLOR_GREEN));
	public static final Block LETREIRO_DELEGACIA = registrar("letreiro_delegacia", letreiro(MapColor.COLOR_BLUE));
	public static final Block LETREIRO_ESCOLA = registrar("letreiro_escola", letreiro(MapColor.COLOR_YELLOW));
	public static final Block LETREIRO_BOMBEIROS = registrar("letreiro_bombeiros", letreiro(MapColor.COLOR_RED));
	public static final Block LETREIRO_LOJA = registrar("letreiro_loja", letreiro(MapColor.COLOR_PURPLE));
	public static final Block TOLDO_VERMELHO = registrar("toldo_vermelho", new Toldo(propriedadesDoToldo(MapColor.COLOR_RED)));
	public static final Block TOLDO_VERDE = registrar("toldo_verde", new Toldo(propriedadesDoToldo(MapColor.COLOR_GREEN)));
	public static final Block TOLDO_AZUL = registrar("toldo_azul", new Toldo(propriedadesDoToldo(MapColor.COLOR_BLUE)));
	public static final Block BOMBA_DE_COMBUSTIVEL = registrar("bomba_de_combustivel", new Bomba(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_RED).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion()));
	public static final Block PORTA_DE_ACO = registrar("porta_de_aco", new IronBarsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(4.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion()));
	public static final Block ALAMBRADO = registrar("alambrado", new IronBarsBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.CHAIN).noOcclusion()));
	/** O vidro escuro dos prédios comerciais, DE ANTES (fora da geração desde a frente 2G, 17/10/2026: ver VIDRO_QUEBRADO_DE_ANTES). */
	public static final Block VIDRO_FUME_DE_ANTES = registrar("vidro_fume", new IronBarsBlock(BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion()));
	/**
	 * A VIDRAÇA que trinca no ponto do golpe (a atualização de variação, a frente 2G, 17/10/2026; o pedido do dono, item 4): a placa de 2 px
	 * com os cinco estágios e os 9 pontos (VidroQuebravel), no vidro comum, sujo (VIDRACA) e no fumê do comércio e das torres (VIDRACA_FUME).
	 * As janelas de todo prédio, da indústria, do metrô e do ponto de ônibus saem nela (VidroNaConstrucao); nada cai, só o inteiro com toque de
	 * seda.
	 */
	public static final Block VIDRACA = registrar("vidraca", new VidroQuebravel(BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion(), false));
	public static final Block VIDRACA_FUME = registrar("vidraca_fume", new VidroQuebravel(BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT).strength(0.3F).sound(SoundType.GLASS).noOcclusion(), true));
	public static final Block QUADRA = registrar("quadra", new Block(propriedadesDoConcreto(MapColor.COLOR_CYAN)));
	public static final Block QUADRA_COM_FAIXA = registrar("quadra_com_faixa", new AsfaltoComFaixa(propriedadesDoConcreto(MapColor.COLOR_CYAN)));
	public static final Block BANDEIRA = registrar("bandeira", new Bandeira(BlockBehaviour.Properties.of().mapColor(MapColor.WOOL)
			.strength(0.3F).sound(SoundType.WOOL).noCollission().noOcclusion().ignitedByLava()));
	public static final Block PNEUS = registrar("pneus", new Forma(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
			.strength(1.0F, 2.0F).sound(SonsDosMateriais.tipo(Material.BORRACHA)), Block.box(2.0, 0.0, 2.0, 14.0, 15.0, 14.0)));
	public static final Block TAMBOR = registrar("tambor", new Forma(metal().strength(2.5F, 6.0F).noOcclusion(),
			Block.box(2.5, 0.0, 2.5, 13.5, 15.0, 13.5)));

	public static final Block POSTE = registrar("poste", new Poste(propriedadesDoPoste()));
	public static final Block LUMINARIA = registrar("luminaria", new Luminaria(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
			.requiresCorrectToolForDrops().strength(1.5F, 3.0F).sound(SoundType.LANTERN).noOcclusion()));

	// a sinalização da passagem de nível (o M4A1a): o pé da cancela (com a ficha da lança, desenhada em qualquer ângulo),
	// o sinal das duas luzes, a cruz da ferrovia, a placa de aviso e as peças que só o desenho da cancela usa (sem item)
	public static final Block CANCELA = registrar("cancela", new Cancela(propriedadesDoPoste()));
	public static final Block SINAL_DA_FERROVIA = registrar("sinal_da_ferrovia", new SinalDaFerrovia(metal().mapColor(MapColor.COLOR_BLACK)
			.strength(2.0F, 6.0F).noOcclusion()));
	public static final Block CRUZ_DA_FERROVIA = registrar("cruz_da_ferrovia", new CruzDaFerrovia(metal().mapColor(MapColor.QUARTZ)
			.strength(1.5F, 6.0F).noOcclusion()));
	public static final Block PLACA_PASSAGEM = registrar("placa_passagem", placa(MapColor.COLOR_YELLOW));
	public static final Block PECA_DA_CANCELA = Registry.register(BuiltInRegistries.BLOCK, DevilsDenRuinas.id("peca_da_cancela"),
			new PecaDaCancela(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(1.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)).noCollission()
					.noOcclusion()));
	public static final BlockEntityType<CancelaBlockEntity> TIPO_CANCELA = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE,
			DevilsDenRuinas.id("cancela"), BlockEntityType.Builder.of(CancelaBlockEntity::new, CANCELA).build(null));

	public static final Block FAIXA_DE_PEDESTRE = registrar("faixa_de_pedestre", new FaixaDePedestre(propriedadesDoAsfalto()));
	public static final Block SEMAFORO = registrar("semaforo", new Semaforo(metal().mapColor(MapColor.COLOR_BLACK).strength(2.0F, 6.0F).noOcclusion()));
	public static final Block POSTE_TORTO = registrar("poste_torto", new PosteTorto(propriedadesDoPoste()));
	public static final Block POSTE_CAIDO = registrar("poste_caido", new PosteCaido(propriedadesDoPoste()));
	/**
	 * As peças que unem o cano do poste (o pedido do dono de 07/10/2026: o braço se liga ao poste e a cabeça ao braço): o
	 * cotovelo, a ponta e a abraçadeira do braço, a ponta partida, o toco, o pé do caído e a cruz. Só a geração põe (sem
	 * item); quebrada, solta o POSTE.
	 */
	public static final Block PECA_DO_POSTE = registrarSemItem("peca_do_poste", new PecaDoPoste(propriedadesDoPoste()));
	public static final Block PLACA_PARE = registrar("placa_pare", placa(MapColor.COLOR_RED));
	/** A PARE com a palavra escrita (STOP): a que vai para o mundo desde 07/10/2026 (Sinalizacao.PARE_COM_PALAVRA). */
	public static final Block PLACA_PARE_ESCRITA = registrar("placa_pare_escrita", placa(MapColor.COLOR_RED));
	public static final Block PLACA_PEDESTRE = registrar("placa_pedestre", placa(MapColor.COLOR_YELLOW));
	public static final Block PLACA_ATENCAO = registrar("placa_atencao", placa(MapColor.QUARTZ));
	public static final Block PLACA_ONIBUS = registrar("placa_onibus", placa(MapColor.COLOR_BLUE));
	/** A placa de dê a preferência (07/10/2026, nas bocas da rotatória): o triângulo de ponta para baixo, sem palavra. */
	public static final Block PLACA_PREFERENCIA = registrar("placa_preferencia", placa(MapColor.COLOR_RED));
	public static final Block COBERTURA_DO_PONTO = registrar("cobertura_do_ponto", new Cobertura(metal().strength(2.0F, 6.0F).noOcclusion()));
	public static final Block BANCO_DO_PONTO = registrar("banco_do_ponto", new Banco(metal().strength(2.0F, 6.0F).noOcclusion()));
	public static final Block BICICLETARIO = registrar("bicicletario", new Bicicletario(metal().sound(SonsDosMateriais.tipo(Material.METAL_MIUDO)).strength(2.0F, 6.0F).noOcclusion()));

	// A ferrovia (M4A1a; a bitola larga e o bloco único que o dono pediu em 07/10/2026): o LASTRO e o CASCALHO em camadas de
	// 2 px, o TRILHO (o bloco dono das retas, que desenha a via inteira), o da curva e o da passagem de nível (sem item), o
	// painel da PASSAGEM e a laje dele, o PARA-CHOQUE, o TRILHO SOLTO e o painel da TRELIÇA da ponte de aço.
	public static final Block LASTRO = registrar("lastro", new Camadas(Camadas.propriedades(MapColor.COLOR_GRAY)));
	public static final Block CASCALHO = registrar("cascalho", new Camadas(Camadas.propriedades(MapColor.DIRT)));
	public static final Block TRILHO = registrar("trilho", new Trilho(Trilho.propriedades()));
	public static final Block TRILHO_NA_CURVA = registrarSemItem("trilho_na_curva", new TrilhoNaCurva(Trilho.propriedades()));
	public static final Block TRILHO_NA_PASSAGEM = registrarSemItem("trilho_na_passagem", new TrilhoNaPassagem(propriedadesDoAsfalto().noLootTable()));
	public static final Block PASSAGEM = registrar("passagem", new Block(propriedadesDoConcreto(MapColor.COLOR_GRAY)));
	public static final Block LAJE_DE_PASSAGEM = registrar("laje_de_passagem", new SlabBlock(propriedadesDoConcreto(MapColor.COLOR_GRAY)));
	public static final Block PARA_CHOQUE = registrar("para_choque", new ParaChoque(Trilho.propriedades()));
	public static final Block TRILHO_SOLTO = registrar("trilho_solto", new TrilhoSolto(metal().sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(2.0F, 6.0F).noLootTable().noOcclusion()));
	public static final Block TRELICA = registrar("trelica", new Trelica(metal().strength(3.0F, 6.0F).noOcclusion()));
	// A beira da via (08/10/2026, o pendente das fotos finais do teste_m4n): o lastro e o cascalho de fora do dono com o topo
	// pelos 4 cantos da coluna (CamadaInclinada, CantosDoLastro), no lugar das camadas de 2 em 2 px; só a geração põe (sem item)
	public static final Block LASTRO_INCLINADO = registrarSemItem("lastro_inclinado", new CamadaInclinada(Camadas.propriedades(MapColor.COLOR_GRAY), LASTRO));
	public static final Block CASCALHO_INCLINADO = registrarSemItem("cascalho_inclinado", new CamadaInclinada(Camadas.propriedades(MapColor.DIRT), CASCALHO));

	// O terminal de carga e a estação (M4A1b): a LAJE DE CONCRETO (o deque do cais, o topo na altura do piso do vagão), o
	// CONTÊINER das pilhas (seis cores, o lado e a ponta da porta, fechada ou aberta), o LETREIRO DA ESTAÇÃO (a locomotiva de
	// frente, sem palavra) e o RELÓGIO parado.
	public static final Block LAJE_DE_CONCRETO = registrar("laje_de_concreto", new SlabBlock(propriedadesDoConcreto(MapColor.COLOR_LIGHT_GRAY)));
	public static final Block CONTEINER = registrar("conteiner", new Conteiner(metal().strength(3.0F, 6.0F)));
	public static final Block LETREIRO_ESTACAO = registrar("letreiro_estacao", letreiro(MapColor.COLOR_BLUE));
	public static final Block RELOGIO = registrar("relogio", new Relogio(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
			.requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA))));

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
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).requiresCorrectToolForDrops().sound(SonsDosMateriais.tipo(Material.CHAPA));
	}

	private static Block painel(MapColor cor) {
		return new Block(BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(2.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA)));
	}

	/** O cano de metal do poste (e dos pedaços dele, o torto e o caído). */
	private static BlockBehaviour.Properties propriedadesDoPoste() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).requiresCorrectToolForDrops().strength(3.0F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA))
				.noOcclusion();
	}

	/** A chapa da placa de rua, da cor dela. */
	private static Block placa(MapColor cor) {
		return new Placa(BlockBehaviour.Properties.of().mapColor(cor).requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SonsDosMateriais.tipo(Material.CHAPA))
				.noOcclusion());
	}

	private static Block letreiro(MapColor cor) {
		return new Letreiro(BlockBehaviour.Properties.of().mapColor(cor).requiresCorrectToolForDrops().strength(1.5F, 6.0F)
				.sound(SonsDosMateriais.tipo(Material.CHAPA)));
	}

	private static BlockBehaviour.Properties propriedadesDoToldo(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).strength(0.5F).sound(SoundType.WOOL).noOcclusion().ignitedByLava();
	}

	private static BlockBehaviour.Properties propriedadesDoConcreto(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops()
				.strength(1.8F, 6.0F);
	}

	private static BlockBehaviour.Properties propriedadesDaTelha() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM)
				.requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SonsDosMateriais.tipo(Material.CERAMICA));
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

	/** O bloco que só a geração põe (as formas de curva e de passagem do trilho): sem item. */
	private static Block registrarSemItem(String nome, Block bloco) {
		Registry.register(BuiltInRegistries.BLOCK, DevilsDenRuinas.id(nome), bloco);
		return bloco;
	}

	/** Chamado no início do mod: carrega a classe (registrando os blocos) e põe os blocos na aba de construção. */
	public static void iniciar() {
		// a passagem de nível (M4A1a): a peça da cancela não tem item
		List<Block> daPassagem = List.of(CANCELA, SINAL_DA_FERROVIA, CRUZ_DA_FERROVIA, PLACA_PASSAGEM);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> daPassagem.forEach(aba::accept));
		List<Block> todos = List.of(ASFALTO, ASFALTO_RACHADO, ASFALTO_ARENOSO, ASFALTO_EMPOEIRADO, ASFALTO_COM_FAIXA,
				LAJE_DE_ASFALTO, LAJE_DE_ASFALTO_RACHADO, LAJE_DE_ASFALTO_ARENOSO, LAJE_DE_ASFALTO_EMPOEIRADO,
				CONCRETO, CONCRETO_RACHADO, REBOCO, REBOCO_RACHADO, TIJOLO_QUEIMADO, ENTULHO, LAJE_DE_ENTULHO, VIDRO_QUEBRADO_DE_ANTES,
				CALCADA, LAJE_DE_CALCADA, VIGA_DE_METAL, VERGALHAO, CHAPA_ENFERRUJADA, GRADE_ENFERRUJADA, VIDRO_SUJO_DE_ANTES, TELHA,
				ESCADA_DE_TELHA, LAJE_DE_TELHA, ESCADA_DE_CONCRETO, ESCADA_DE_TABUAS_MORTAS, AR_CONDICIONADO, PAINEL_VERMELHO, PAINEL_AZUL,
				PAINEL_VERDE, PAINEL_AMARELO, PAINEL_BRANCO, LETREIRO_HOSPITAL, LETREIRO_FARMACIA, LETREIRO_POSTO, LETREIRO_MERCADO,
				LETREIRO_DELEGACIA, LETREIRO_ESCOLA, LETREIRO_BOMBEIROS, LETREIRO_LOJA, TOLDO_VERMELHO, TOLDO_VERDE, TOLDO_AZUL,
				BOMBA_DE_COMBUSTIVEL, PORTA_DE_ACO, ALAMBRADO, VIDRO_FUME_DE_ANTES, QUADRA, QUADRA_COM_FAIXA, BANDEIRA, PNEUS, TAMBOR, POSTE, LUMINARIA,
				FAIXA_DE_PEDESTRE, SEMAFORO, POSTE_TORTO, POSTE_CAIDO, PLACA_PARE, PLACA_PARE_ESCRITA, PLACA_PEDESTRE, PLACA_ATENCAO,
				PLACA_ONIBUS, COBERTURA_DO_PONTO, BANCO_DO_PONTO, BICICLETARIO, VIDRACA, VIDRACA_FUME);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos.forEach(aba::accept));
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> aba.accept(PLACA_PREFERENCIA));
		List<Block> daFerrovia = List.of(LASTRO, CASCALHO, TRILHO, PASSAGEM, LAJE_DE_PASSAGEM, PARA_CHOQUE, TRILHO_SOLTO, TRELICA);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> daFerrovia.forEach(aba::accept));
		List<Block> doTerminal = List.of(LAJE_DE_CONCRETO, CONTEINER, LETREIRO_ESTACAO, RELOGIO);
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> doTerminal.forEach(aba::accept));
	}

	/** O estado da vidraça (a frente 2G, 17/10/2026): o material, o eixo, o estágio e o ponto que o VidroNaConstrucao deu. */
	public static BlockState vidraca(VidroNaConstrucao.Vidro v) {
		return ((VidroQuebravel) (v.fume() ? VIDRACA_FUME : VIDRACA)).estado(v.emX(), v.estagio(), v.ponto());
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
