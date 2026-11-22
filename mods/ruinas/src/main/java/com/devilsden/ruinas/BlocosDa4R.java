package com.devilsden.ruinas;

import java.util.List;

import com.devilsden.nucleo.som.Material;
import com.devilsden.nucleo.som.SomDoEstado;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Os blocos novos da FRENTE 4R da decoração parte 3 (a onda 4, 06/11/2026; as famílias Rc e Ro, as Ruínas da cidade e das obras; ⚑ proposta
 * do agente, para o dono julgar nas fotos). Letras, números, símbolos e cores valem (o dono, 01/11/2026): o letreiro do posto de saúde tem
 * o "UBS", a faixa da cabine da polícia tem o "POLÍCIA". Nada aceso, nada se mexe (a biruta, a corda e as mangueiras paradas), nada
 * flutuando (o pendurado encosta no que o segura: a teresa na janela e no muro, a corda no peitoril, as mangueiras no teto da torre). As
 * texturas 16 × 16, os modelos, os blockstates, o loot, os nomes e as tags saem do lab/gera_4r.py (o prefixo r4_ nos arquivos). As formas
 * olham para o norte (a frente em z = 0, como a PecaDaRua3); o FACING gira; o que se encosta numa parede tem a parede no sul (z = 16). As
 * cores (a gaiola, a corda, a faixa da farda, o volante) são o tinto do cliente (o DevilsDenRuinasClient, pela propriedade "cor").
 * <p>
 * A CIDADE: a teresa (os lençóis amarrados), a escada prolongável dos bombeiros, as mangueiras e a corda da torre de treino, a porta
 * giratória do banco e o porta-objetos, a gaiola de botijões, a tabela de basquete, a parede da cabine da polícia e o giroflex, a rampa da
 * pista de skate, o letreiro do posto de saúde, a fita de pregos, os cones empilhados e o esmagado, o cavalete com o pisca e o partido, o
 * pilarete e o frade, a manilha, a pipa presa. AS OBRAS: o obstáculo da pista de treino, a maca de lona, a cadeira de campanha, o extintor
 * sobre rodas, o tombador de caminhão, a válvula de volante, a caçamba de escavadeira solta, os dentes soltos, o furo da malha, o fardo de
 * reciclável. OS TRANSPORTES: os miúdos do pátio, o terceiro trilho, o sinal do túnel, a cabeça e o mastro do sinal da ferrovia.
 */
public final class BlocosDa4R {
	public static final IntegerProperty FORMA_3 = IntegerProperty.create("forma", 0, 2);
	public static final IntegerProperty FORMA_4 = IntegerProperty.create("forma", 0, 3);
	public static final IntegerProperty FORMA_5 = IntegerProperty.create("forma", 0, 4);
	/** O nível do terceiro trilho (px acima do pé do bloco: o do trilho da via ao lado menos 2; a autoauditoria final, 13/11/2026, o item B.5). */
	public static final IntegerProperty NIVEL_16 = IntegerProperty.create("nivel", 0, 15);
	public static final IntegerProperty FORMA_6 = IntegerProperty.create("forma", 0, 5);
	public static final IntegerProperty FORMA_8 = IntegerProperty.create("forma", 0, 7);
	public static final IntegerProperty FORMA_9 = IntegerProperty.create("forma", 0, 8);
	public static final IntegerProperty FORMA_10 = IntegerProperty.create("forma", 0, 9);
	public static final IntegerProperty PARTE_2 = IntegerProperty.create("parte", 0, 1);
	public static final IntegerProperty PARTE_4 = IntegerProperty.create("parte", 0, 3);
	public static final IntegerProperty PARTE_12 = IntegerProperty.create("parte", 0, 11);
	public static final IntegerProperty ESTADO_2 = IntegerProperty.create("estado", 0, 1);
	public static final IntegerProperty ESTADO_4 = IntegerProperty.create("estado", 0, 3);
	public static final IntegerProperty ESTADO_6 = IntegerProperty.create("estado", 0, 5);
	public static final IntegerProperty COR_2 = IntegerProperty.create("cor", 0, 1);
	public static final IntegerProperty COR_3 = IntegerProperty.create("cor", 0, 2);
	public static final IntegerProperty COR_4 = IntegerProperty.create("cor", 0, 3);
	public static final IntegerProperty MATERIAL_2 = IntegerProperty.create("material", 0, 1);
	public static final IntegerProperty MATERIAL_3 = IntegerProperty.create("material", 0, 2);
	public static final IntegerProperty MATERIA_5 = IntegerProperty.create("materia", 0, 4);
	public static final IntegerProperty DENTES_3 = IntegerProperty.create("dentes", 0, 2);
	public static final IntegerProperty QUANTAS_3 = IntegerProperty.create("quantas", 1, 3);
	/** A altura da placa inclinada do tombador na célula (em px, de 0 a 15: a conta da rampa de 22,5 graus). */
	public static final IntegerProperty ALTURA_16 = IntegerProperty.create("altura", 0, 15);
	public static final BooleanProperty QUEBRADA = BooleanProperty.create("quebrada");
	public static final BooleanProperty DUAS = BooleanProperty.create("duas");
	public static final BooleanProperty DESBOTADA = BooleanProperty.create("desbotada");
	public static final BooleanProperty FERRUGEM = BooleanProperty.create("ferrugem");
	public static final BooleanProperty CROSTA = BooleanProperty.create("crosta");
	public static final BooleanProperty ESPELHO = BooleanProperty.create("espelho");
	public static final BooleanProperty PA = BooleanProperty.create("pa");
	public static final BooleanProperty TRES = BooleanProperty.create("tres");

	// ------------------------------------------------------------------------------------------------ as formas e os estados (a conta)
	/** A TERESA: o alto amarrado, o meio, a ponta de baixo, o monte no pé do muro, o colchão dobrado na concertina, a ponta partida. */
	public static final int TERESA_ALTO = 0, TERESA_MEIO = 1, TERESA_PONTA = 2, TERESA_MONTE = 3, TERESA_COLCHAO = 4, TERESA_PARTIDA = 5;
	/** A ESCADA PROLONGÁVEL: encostada, no suporte da parede, caída no chão, caída e dobrada. */
	public static final int ESCADA_ENCOSTADA = 0, ESCADA_NO_SUPORTE = 1, ESCADA_CAIDA = 2, ESCADA_DOBRADA = 3;
	/** As MANGUEIRAS da torre: o alto (o gancho no teto), o meio, o fim com os engates, amontoada no chão. */
	public static final int MANGUEIRA_ALTO = 0, MANGUEIRA_MEIO = 1, MANGUEIRA_FIM = 2, MANGUEIRA_CAIDA = 3;
	/** A CORDA de rapel: o alto com o mosquetão, o meio, a ponta no chão, a ponta partida no ar, enrolada no chão. */
	public static final int CORDA_ALTO = 0, CORDA_MEIO = 1, CORDA_PONTA = 2, CORDA_PARTIDA = 3, CORDA_ENROLADA = 4;
	/** A PORTA GIRATÓRIA: inteira e travada, o vidro trincado, estilhaçado, só o cilindro, caída para dentro, arrombada. */
	public static final int GIRATORIA_INTEIRA = 0, GIRATORIA_TRINCADA = 1, GIRATORIA_ESTILHACADA = 2, GIRATORIA_SO_O_CILINDRO = 3,
			GIRATORIA_CAIDA = 4, GIRATORIA_ARROMBADA = 5;
	/** A GAIOLA de botijões: cheia, pela metade, vazia com a porta arrancada, aberta com os botijões tombados, tombada de frente, amassada. */
	public static final int GAIOLA_CHEIA = 0, GAIOLA_METADE = 1, GAIOLA_VAZIA = 2, GAIOLA_ABERTA = 3, GAIOLA_TOMBADA = 4, GAIOLA_AMASSADA = 5;
	/** A TABELA de basquete: as partes (o pé, o meio, o alto com o braço, a tabela com o aro) e os estados. */
	public static final int TABELA_PE = 0, TABELA_MEIO = 1, TABELA_ALTO = 2, TABELA_TABELA = 3;
	public static final int TABELA_INTEIRA = 0, TABELA_ARO_TORTO = 1, TABELA_PARTIDA = 2, TABELA_POSTE_TORTO = 3, TABELA_CAIDA = 4,
			TABELA_DO_PRESIDIO = 5;
	/** A PAREDE DA CABINE da polícia: lisa, com a faixa, a janela, a janela arrombada, a porta fechada, aberta, o vão, o letreiro, o teto, a porta caída. */
	public static final int CABINE_LISA = 0, CABINE_FAIXA = 1, CABINE_JANELA = 2, CABINE_JANELA_ARROMBADA = 3, CABINE_PORTA = 4, CABINE_PORTA_ABERTA = 5,
			CABINE_VAO = 6, CABINE_LETREIRO = 7, CABINE_TETO = 8, CABINE_PORTA_CAIDA = 9;
	/** O GIROFLEX: inteiro, sem a lente, caído no chão; a antena parabólica pequena. */
	public static final int GIROFLEX_INTEIRO = 0, GIROFLEX_SEM_LENTE = 1, GIROFLEX_CAIDO = 2, ANTENA_DA_CABINE = 3;
	/** A RAMPA da pista de skate: o quarter (baixo e alto), a rampa do funbox, o corrimão, o caixote, o quarter quebrado, o corrimão torto e arrancado, a areia. */
	public static final int QUARTER_BAIXO = 0, QUARTER_ALTO = 1, RAMPA_DO_FUNBOX = 2, CORRIMAO = 3, CAIXOTE = 4, QUARTER_QUEBRADO = 5,
			CORRIMAO_TORTO = 6, CORRIMAO_ARRANCADO = 7, AREIA_NO_PE = 8;
	/** A FITA DE PREGOS: esticada, a ponta com o cabo enrolado, sanfonada (o monte), arrastada torta, partida. */
	public static final int FITA_ESTICADA = 0, FITA_PONTA = 1, FITA_SANFONADA = 2, FITA_TORTA = 3, FITA_PARTIDA = 4;
	/** Os CONES: a pilha de 2, de 3, de 4, a pilha tombada, a pilha com um caído ao lado, o esmagado. */
	public static final int PILHA_2 = 0, PILHA_3 = 1, PILHA_4 = 2, PILHA_TOMBADA = 3, PILHA_COM_UM_CAIDO = 4, CONE_ESMAGADO = 5;
	/** O CAVALETE: com o pisca inteiro, com a lente quebrada, partido. */
	public static final int CAVALETE_PISCA = 0, CAVALETE_PISCA_QUEBRADO = 1, CAVALETE_PARTIDO = 2;
	/** O PILARETE e o FRADE. */
	public static final int PILARETE_LISTRADO = 0, PILARETE_CINZA = 1, PILARETE_TORTO = 2, PILARETE_ARRANCADO = 3, PILARETE_CAIDO = 4,
			FRADE_CONE = 5, FRADE_BOLA = 6, FRADE_CILINDRO = 7, FRADE_RACHADO = 8, FRADE_ROLADO = 9;
	/** A MANILHA: inteira, rachada, a ponta da bolsa, o pedaço quebrado. */
	public static final int MANILHA_INTEIRA = 0, MANILHA_RACHADA = 1, MANILHA_BOLSA = 2, MANILHA_QUEBRADA = 3;
	/** A PIPA PRESA (e o que mais fica preso): a pipa inteira, só a armação, o tênis pelos cadarços, a sacola, a linha até o chão. */
	public static final int PIPA_INTEIRA = 0, PIPA_ARMACAO = 1, TENIS_PENDURADO = 2, SACOLA_PRESA = 3, LINHA_DA_PIPA = 4;
	/** O OBSTÁCULO da pista de treino. */
	public static final int MURO_DE_TABUAS = 0, MURO_DE_TABUAS_ALTO = 1, BARRA = 2, TRAVE = 3, ARAME_BAIXO = 4, ESCADA_HORIZONTAL = 5,
			PORTICO_CAIDO = 6, TABUA_CAIDA = 7;
	/** A MACA de lona: no chão, nos cavaletes, de pé encostada, dobrada, só a armação. */
	public static final int MACA_NO_CHAO = 0, MACA_NOS_CAVALETES = 1, MACA_DE_PE = 2, MACA_DOBRADA = 3, MACA_SO_ARMACAO = 4;
	/** A CADEIRA de campanha: aberta, tombada de costas, dobrada encostada, dobrada deitada, sem a lona. */
	public static final int CADEIRA_ABERTA = 0, CADEIRA_TOMBADA = 1, CADEIRA_DOBRADA_ENCOSTADA = 2, CADEIRA_DOBRADA_DEITADA = 3, CADEIRA_SEM_LONA = 4;
	/** O EXTINTOR sobre rodas: de pé com a mangueira enrolada, a mangueira caída, tombado de costas, sem uma roda. */
	public static final int EXTINTOR_DE_PE = 0, EXTINTOR_MANGUEIRA_CAIDA = 1, EXTINTOR_TOMBADO = 2, EXTINTOR_SEM_RODA = 3;
	/** O TOMBADOR: a placa deitada sobre o fosso, a placa inclinada, a grelha inteira, a grelha arrancada, o cilindro, a mureta, a placa torta. */
	public static final int TOMBADOR_DEITADO = 0, TOMBADOR_INCLINADO = 1, TOMBADOR_GRELHA = 2, TOMBADOR_SEM_GRELHA = 3, TOMBADOR_CILINDRO = 4,
			TOMBADOR_MURETA = 5, TOMBADOR_TORTO = 6;
	/** A VÁLVULA de volante: fechada, aberta, sem o volante, a de canto, o volante caído no chão. */
	public static final int VALVULA_FECHADA = 0, VALVULA_ABERTA = 1, VALVULA_SEM_VOLANTE = 2, VALVULA_DE_CANTO = 3, VOLANTE_NO_CHAO = 4;
	/** A CAÇAMBA de escavadeira: de boca para cima, para baixo, de lado; os dentes: os 5, de 2 a 4, sem. */
	public static final int CACAMBA_BOCA_PARA_CIMA = 0, CACAMBA_BOCA_PARA_BAIXO = 1, CACAMBA_DE_LADO = 2;
	public static final int DENTES_TODOS = 0, DENTES_ALGUNS = 1, SEM_DENTES = 2;
	/** Os DENTES soltos: no monte, na caixa, espalhados. */
	public static final int DENTES_NO_MONTE = 0, DENTES_NA_CAIXA = 1, DENTES_ESPALHADOS = 2;
	/** O FURO da malha: o furo com o montinho, com a tampinha, o montinho levado pelo vento, as hastes soltas. */
	public static final int FURO_COM_MONTINHO = 0, FURO_COM_TAMPINHA = 1, FURO_LEVADO = 2, HASTES_SOLTAS = 3;
	/** O FARDO: as matérias (o papelão, a PET, a lata, o filme, a sucata de carro) e os estados (inteiro, desmanchado, tombado, queimado). */
	public static final int FARDO_PAPELAO = 0, FARDO_PET = 1, FARDO_LATA = 2, FARDO_FILME = 3, FARDO_SUCATA = 4;
	public static final int FARDO_INTEIRO = 0, FARDO_DESMANCHADO = 1, FARDO_TOMBADO = 2, FARDO_QUEIMADO = 3;
	/** Os MIÚDOS do pátio: o colete, o abafador, os bastões, as etiquetas, a luva e a cinta, o monte misturado. */
	public static final int COLETE = 0, ABAFADOR = 1, BASTOES = 2, ETIQUETAS = 3, LUVA_E_CINTA = 4, MONTE_DO_PATIO = 5;
	/** O TERCEIRO TRILHO: inteiro com a tábua, sem a tábua, a tábua caída no lastro, arrancado (os isoladores nus), torto. */
	public static final int TERCEIRO_INTEIRO = 0, TERCEIRO_SEM_TABUA = 1, TERCEIRO_TABUA_NO_LASTRO = 2, TERCEIRO_ARRANCADO = 3, TERCEIRO_TORTO = 4;
	/** O SINAL do túnel: inteiro, com uma lente quebrada, torto pendurado, caído no lastro. */
	public static final int SINAL_INTEIRO = 0, SINAL_LENTE_QUEBRADA = 1, SINAL_TORTO = 2, SINAL_CAIDO = 3;
	/** A CABEÇA do sinal de mastro: de 3 lentes, de 2, o braço na horizontal, o braço a 45 graus, as lentes quebradas, a cabeça partida no chão. */
	public static final int CABECA_3 = 0, CABECA_2 = 1, BRACO_HORIZONTAL = 2, BRACO_45 = 3, CABECA_QUEBRADA = 4, CABECA_NO_CHAO = 5;
	/** O MASTRO do sinal: o mastro com a escada, o alto com a plataformazinha, o pé, o torto, o caído deitado. */
	public static final int MASTRO = 0, MASTRO_ALTO = 1, MASTRO_PE = 2, MASTRO_TORTO = 3, MASTRO_CAIDO = 4;

	private static final VoxelShape NA_PAREDE = Block.box(2, 0, 13, 14, 16, 16);
	private static final VoxelShape CHAO_FINO = Block.box(0, 0, 0, 16, 1, 16);
	private static final VoxelShape CHAO_BAIXO = Block.box(1, 0, 1, 15, 4, 15);
	private static final VoxelShape MEIO = Block.box(4, 0, 4, 12, 12, 12);

	public static final Block TERESA = registrar("teresa", PecaDaRua3.de(pano(MapColor.WOOL), e -> NA_PAREDE, FORMA_6, COR_3));
	public static final Block ESCADA_PROLONGAVEL = registrar("escada_prolongavel", PecaDaRua3.de(metal(MapColor.METAL).strength(1.0F, 3.0F)
			.noCollission(), e -> e.getValue(FORMA_4) >= ESCADA_CAIDA ? CHAO_FINO : NA_PAREDE, FORMA_4, MATERIAL_2, QUEBRADA, DUAS)
			.comSom(SomDoEstado.de(MATERIAL_2, Material.CHAPA, Material.MADEIRA)));
	public static final Block MANGUEIRA_DA_TORRE = registrar("mangueira_da_torre", PecaDaRua3.de(pano(MapColor.TERRACOTTA_WHITE),
			e -> e.getValue(FORMA_4) == MANGUEIRA_CAIDA ? CHAO_BAIXO : Block.box(4, 0, 4, 12, 16, 12), FORMA_4, QUANTAS_3));
	public static final Block CORDA_DE_RAPEL = registrar("corda_de_rapel", PecaDaRua3.de(pano(MapColor.COLOR_ORANGE),
			e -> e.getValue(FORMA_5) == CORDA_ENROLADA ? CHAO_BAIXO : NA_PAREDE, FORMA_5, COR_3, DUAS));
	public static final Block PORTA_GIRATORIA = registrar("porta_giratoria", PecaDaRua3.de(metal(MapColor.METAL).sound(SonsDosMateriais.tipo(Material.VIDRO)).strength(3.0F, 6.0F),
			memo(e -> {
				int parte = e.getValue(PARTE_12) % 4;
				// o tambor: as paredes curvas dos lados (a parte 0 e a 2 são as da esquerda, a 1 e a 3 as da direita de quem olha)
				boolean esquerda = parte % 2 == 0;
				return esquerda ? Block.box(0, 0, 0, 3, 16, 16) : Block.box(13, 0, 0, 16, 16, 16);
			}), PARTE_12, ESTADO_6));
	public static final Block PORTA_OBJETOS = registrar("porta_objetos", PecaDaRua3.de(metal(MapColor.METAL).strength(2.0F, 6.0F),
			e -> Block.box(3, 2, 10, 13, 12, 16), ESTADO_2));
	public static final Block GAIOLA_DE_BOTIJOES = registrar("gaiola_de_botijoes", PecaDaRua3.de(metal(MapColor.COLOR_RED).sound(SonsDosMateriais.tipo(Material.GRADE)).strength(2.5F, 6.0F),
			memo(e -> e.getValue(ESTADO_6) == GAIOLA_TOMBADA ? Block.box(0, 0, 0, 16, 12, 16) : Block.box(0, 0, 3, 16, 16, 16)), PARTE_2, ESTADO_6,
			COR_3));
	public static final Block TABELA_DE_BASQUETE = registrar("tabela_de_basquete", PecaDaRua3.de(metal(MapColor.METAL).strength(2.5F, 6.0F),
			memo(e -> {
				if (e.getValue(ESTADO_6) == TABELA_CAIDA) {
					return Block.box(0, 0, 4, 16, 4, 12);
				}
				return e.getValue(PARTE_4) == TABELA_TABELA ? Block.box(0, 4, 12, 16, 16, 16) : Block.box(6, 0, 6, 10, 16, 10);
			}), PARTE_4, ESTADO_6, MATERIAL_3).comSom(SomDoEstado.de(MATERIAL_3, Material.MADEIRA_LEVE, Material.PLASTICO, Material.CHAPA)));
	public static final Block PAREDE_DA_CABINE = registrar("parede_da_cabine", PecaDaRua3.de(metal(MapColor.SNOW).strength(3.0F, 6.0F),
			memo(e -> switch (e.getValue(FORMA_10)) {
				case CABINE_PORTA_ABERTA, CABINE_VAO -> Shapes.or(Block.box(0, 0, 0, 3, 16, 16), Block.box(13, 0, 0, 16, 16, 16));
				case CABINE_TETO -> Block.box(0, 0, 0, 16, 4, 16);
				case CABINE_PORTA_CAIDA -> Block.box(0, 0, 0, 16, 2, 16);
				default -> Shapes.block();
			}), FORMA_10, COR_4).comPassagem(e -> e.getValue(FORMA_10) == CABINE_PORTA_ABERTA || e.getValue(FORMA_10) == CABINE_VAO));
	public static final Block GIROFLEX = registrar("giroflex", PecaDaRua3.de(metal(MapColor.COLOR_RED).sound(SonsDosMateriais.tipo(Material.PLASTICO)).strength(1.0F, 3.0F),
			e -> e.getValue(FORMA_4) == GIROFLEX_CAIDO ? Block.box(2, 0, 4, 14, 4, 12) : Block.box(2, 0, 4, 14, 6, 12), FORMA_4));
	public static final Block RAMPA_DE_SKATE = registrar("rampa_de_skate", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops().strength(1.5F, 6.0F).sound(SoundType.STONE).noOcclusion(), memo(e -> switch (e.getValue(FORMA_9)) {
				case QUARTER_BAIXO -> Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 8, 8, 16, 16, 16));
				case QUARTER_ALTO -> Block.box(0, 0, 6, 16, 16, 16);
				case RAMPA_DO_FUNBOX -> Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(0, 8, 8, 16, 16, 16));
				case CORRIMAO, CORRIMAO_TORTO -> Block.box(0, 0, 7, 16, 10, 9);
				case CORRIMAO_ARRANCADO -> Block.box(1, 0, 7, 15, 3, 9);
				case CAIXOTE -> Block.box(0, 0, 0, 16, 7, 16);
				case QUARTER_QUEBRADO -> Block.box(0, 0, 4, 16, 9, 16);
				default -> Block.box(0, 0, 0, 16, 2, 16);
			}), FORMA_9, FERRUGEM));
	public static final Block LETREIRO_DO_POSTO = registrar("letreiro_do_posto", PecaDaRua3.de(metal(MapColor.SNOW).strength(1.5F, 6.0F),
			e -> Block.box(0, 0, 13, 16, 16, 16), PARTE_2, ESTADO_2));
	public static final Block FITA_DE_PREGOS = registrar("fita_de_pregos", PecaDaRua3.de(metal(MapColor.COLOR_YELLOW).sound(SonsDosMateriais.tipo(Material.METAL_MIUDO)).strength(0.8F, 3.0F)
			.noCollission(), e -> e.getValue(FORMA_5) == FITA_SANFONADA ? Block.box(2, 0, 2, 14, 6, 14) : CHAO_FINO, FORMA_5, DESBOTADA));
	public static final Block CONES = registrar("cones_empilhados", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE)
			.strength(0.5F).sound(SonsDosMateriais.tipo(Material.PLASTICO)).noOcclusion(), memo(e -> switch (e.getValue(FORMA_6)) {
				case PILHA_TOMBADA, PILHA_COM_UM_CAIDO -> Block.box(1, 0, 1, 15, 10, 15);
				case CONE_ESMAGADO -> Block.box(2, 0, 2, 14, 3, 14);
				default -> Block.box(3, 0, 3, 13, 12 + 2 * e.getValue(FORMA_6), 13);
			}), FORMA_6));
	public static final Block CAVALETE_COM_PISCA = registrar("cavalete_com_pisca", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
			.strength(1.0F).sound(SoundType.WOOD).noOcclusion(), e -> Block.box(0, 0, 5, 16, 14, 11), FORMA_3));
	public static final Block PILARETE = registrar("pilarete", PecaDaRua3.de(metal(MapColor.COLOR_YELLOW).strength(3.0F, 6.0F),
			memo(e -> switch (e.getValue(FORMA_10)) {
				case PILARETE_ARRANCADO -> Block.box(4, 0, 4, 12, 2, 12);
				case PILARETE_CAIDO -> Block.box(6, 0, 1, 10, 4, 15);
				case FRADE_CONE, FRADE_CILINDRO, FRADE_RACHADO -> Block.box(5, 0, 5, 11, 10, 11);
				case FRADE_BOLA, FRADE_ROLADO -> Block.box(4, 0, 4, 12, 6, 12);
				default -> Block.box(6, 0, 6, 10, 14, 10);
			}), FORMA_10).comSom(SomDoEstado.de(FORMA_10, Material.CHAPA, Material.CHAPA, Material.CHAPA, Material.CHAPA,
					Material.CHAPA, Material.ENTULHO, Material.ENTULHO, Material.ENTULHO, Material.ENTULHO, Material.ENTULHO)));
	public static final Block MANILHA = registrar("manilha", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
			.requiresCorrectToolForDrops().strength(2.0F, 6.0F).sound(SoundType.STONE).noOcclusion(),
			e -> e.getValue(FORMA_4) == MANILHA_QUEBRADA ? Block.box(1, 0, 2, 15, 6, 14) : Block.box(1, 0, 0, 15, 14, 16), FORMA_4));
	public static final Block PIPA_PRESA = registrar("pipa_presa", PecaDaRua3.de(pano(MapColor.COLOR_RED).sound(SonsDosMateriais.tipo(Material.PAPEL)).noCollission(), e -> MEIO, FORMA_5));
	public static final Block OBSTACULO_DE_TREINO = registrar("obstaculo_de_treino", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.WOOD).strength(2.0F, 4.0F).sound(SoundType.WOOD).noOcclusion(), memo(e -> switch (e.getValue(FORMA_8)) {
				case MURO_DE_TABUAS, MURO_DE_TABUAS_ALTO -> Block.box(0, 0, 6, 16, 16, 10);
				case BARRA -> Block.box(0, 0, 7, 16, 16, 9);
				case TRAVE -> Block.box(0, 0, 5, 16, 16, 11);
				case ARAME_BAIXO -> Block.box(0, 0, 0, 16, 16, 16);
				case ESCADA_HORIZONTAL -> Block.box(0, 0, 4, 16, 16, 12);
				default -> Block.box(0, 0, 0, 16, 4, 16);
			}), FORMA_8));
	public static final Block MACA_DE_LONA = registrar("maca_de_lona", PecaDaRua3.de(pano(MapColor.COLOR_GREEN), memo(e -> switch (e.getValue(FORMA_5)) {
		case MACA_NOS_CAVALETES -> Block.box(1, 0, 3, 15, 9, 13);
		case MACA_DE_PE, MACA_DOBRADA -> Block.box(3, 0, 11, 13, 16, 16);
		default -> Block.box(0, 0, 3, 16, 3, 13);
	}), FORMA_5));
	public static final Block CADEIRA_DE_CAMPANHA = registrar("cadeira_de_campanha", PecaDaRua3.de(pano(MapColor.COLOR_GREEN),
			memo(e -> switch (e.getValue(FORMA_5)) {
				case CADEIRA_TOMBADA, CADEIRA_DOBRADA_DEITADA -> Block.box(2, 0, 2, 14, 5, 14);
				case CADEIRA_DOBRADA_ENCOSTADA -> Block.box(3, 0, 12, 13, 16, 16);
				default -> Block.box(2, 0, 2, 14, 14, 14);
			}), FORMA_5, COR_2));
	public static final Block EXTINTOR_SOBRE_RODAS = registrar("extintor_sobre_rodas", PecaDaRua3.de(metal(MapColor.COLOR_RED).strength(2.0F, 6.0F),
			e -> e.getValue(FORMA_4) == EXTINTOR_TOMBADO ? Block.box(1, 0, 3, 15, 8, 13) : Block.box(3, 0, 3, 13, 18, 13), FORMA_4, DESBOTADA));
	public static final Block TOMBADOR = registrar("tombador_de_caminhao", PecaDaRua3.de(metal(MapColor.METAL).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(3.0F, 6.0F),
			memo(e -> switch (e.getValue(FORMA_8)) {
				case TOMBADOR_DEITADO, TOMBADOR_GRELHA -> Block.box(0, 14, 0, 16, 16, 16);
				case TOMBADOR_SEM_GRELHA -> Block.box(0, 14, 0, 16, 16, 2);
				case TOMBADOR_MURETA -> Block.box(0, 0, 0, 16, 16, 4);
				case TOMBADOR_INCLINADO, TOMBADOR_TORTO -> {
					int a = e.getValue(ALTURA_16);
					yield Block.box(0, Math.max(0, a - 2), 0, 16, Math.min(16, a + 6), 16);
				}
				default -> Block.box(5, 0, 5, 11, 16, 11);
			}), FORMA_8, ALTURA_16));
	public static final Block VALVULA_DE_VOLANTE = registrar("valvula_de_volante", PecaDaRua3.de(metal(MapColor.COLOR_RED).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(2.5F, 6.0F),
			e -> e.getValue(FORMA_5) == VOLANTE_NO_CHAO ? Block.box(3, 0, 3, 13, 2, 13) : Block.box(4, 4, 0, 12, 16, 16), FORMA_5, COR_3, CROSTA));
	public static final Block CACAMBA_DE_ESCAVADEIRA = registrar("cacamba_de_escavadeira", PecaDaRua3.de(metal(MapColor.COLOR_YELLOW).sound(SonsDosMateriais.tipo(Material.ACO_PESADO))
			.strength(4.0F, 8.0F), e -> e.getValue(FORMA_3) == CACAMBA_DE_LADO ? Block.box(0, 0, 0, 16, 14, 16) : Block.box(0, 0, 0, 16, 12, 16),
			PARTE_4, FORMA_3, DENTES_3, PA));
	public static final Block DENTES_SOLTOS = registrar("dentes_soltos", PecaDaRua3.de(metal(MapColor.COLOR_GRAY).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(1.5F, 6.0F)
			.noCollission(), e -> CHAO_BAIXO, FORMA_3));
	public static final Block FURO_DA_MALHA = registrar("furo_da_malha", PecaDaRua3.de(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
			.strength(0.3F).sound(SoundType.SAND).noCollission().noOcclusion(), e -> CHAO_FINO, FORMA_4));
	public static final Block FARDO_DE_RECICLAVEL = registrar("fardo_de_reciclavel", PecaDaRua3.de(BlockBehaviour.Properties.of()
			.mapColor(MapColor.COLOR_BROWN).strength(1.0F, 3.0F).sound(SoundType.GRASS).noOcclusion(), memo(e -> switch (e.getValue(ESTADO_4)) {
				case FARDO_DESMANCHADO -> Block.box(0, 0, 0, 16, 8, 16);
				case FARDO_TOMBADO -> Block.box(1, 0, 2, 15, 14, 14);
				default -> Block.box(1, 0, 1, 15, 12, 15);
			}), MATERIA_5, ESTADO_4).comSom(SomDoEstado.de(MATERIA_5, Material.PAPEL, Material.PLASTICO, Material.CHAPA, Material.SACO,
					Material.CHAPA)));
	public static final Block MIUDOS_DO_PATIO = registrar("miudos_do_patio", PecaDaRua3.de(pano(MapColor.COLOR_ORANGE).noCollission(),
			e -> CHAO_FINO, FORMA_6, ESPELHO));
	public static final Block TERCEIRO_TRILHO = registrar("terceiro_trilho", PecaDaRua3.de(metal(MapColor.METAL).sound(SonsDosMateriais.tipo(Material.ACO_PESADO)).strength(3.0F, 6.0F)
			.noCollission(), e -> Block.box(0, 0, 0, 16, Math.min(16, 5 + e.getValue(NIVEL_16)), 16), FORMA_5, NIVEL_16));
	public static final Block SINAL_DO_TUNEL = registrar("sinal_do_tunel", PecaDaRua3.de(metal(MapColor.COLOR_BLACK).strength(2.0F, 6.0F),
			e -> e.getValue(FORMA_4) == SINAL_CAIDO ? Block.box(3, 0, 3, 13, 4, 13) : Block.box(5, 2, 10, 11, 14, 16), FORMA_4, TRES));
	public static final Block CABECA_DO_SINAL = registrar("cabeca_do_sinal", PecaDaRua3.de(metal(MapColor.COLOR_BLACK).strength(2.0F, 6.0F),
			e -> e.getValue(FORMA_6) == CABECA_NO_CHAO ? Block.box(2, 0, 2, 14, 5, 14) : Block.box(4, 0, 4, 12, 14, 12), FORMA_6));
	public static final Block MASTRO_DO_SINAL = registrar("mastro_do_sinal", PecaDaRua3.de(metal(MapColor.COLOR_BLACK).strength(3.0F, 6.0F),
			e -> e.getValue(FORMA_5) == MASTRO_CAIDO ? Block.box(6, 0, 0, 10, 4, 16) : Block.box(6, 0, 6, 10, 16, 10), FORMA_5));

	private BlocosDa4R() {
	}

	/** A forma guardada por estado (como a 2R e a 3R; redundante desde 21/11/2026: a PecaDaRua3 também guarda a forma girada por estado). */
	private static PecaDaRua3.Forma memo(PecaDaRua3.Forma f) {
		java.util.Map<BlockState, VoxelShape> m = new java.util.concurrent.ConcurrentHashMap<>();
		return e -> m.computeIfAbsent(e, f::de);
	}

	private static BlockBehaviour.Properties metal(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).requiresCorrectToolForDrops().sound(SonsDosMateriais.tipo(Material.CHAPA)).noOcclusion();
	}

	private static BlockBehaviour.Properties pano(MapColor cor) {
		return BlockBehaviour.Properties.of().mapColor(cor).strength(0.5F).sound(SoundType.WOOL).noCollission().noOcclusion();
	}

	private static Block registrar(String nome, Block bloco) {
		ResourceLocation id = DevilsDenRuinas.id(nome);
		Registry.register(BuiltInRegistries.BLOCK, id, bloco);
		Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(bloco, new Item.Properties()));
		return bloco;
	}

	/** Todos os blocos da 4R (o cliente põe a camada recortada em todos). */
	public static List<Block> todos() {
		return List.of(TERESA, ESCADA_PROLONGAVEL, MANGUEIRA_DA_TORRE, CORDA_DE_RAPEL, PORTA_GIRATORIA, PORTA_OBJETOS, GAIOLA_DE_BOTIJOES,
				TABELA_DE_BASQUETE, PAREDE_DA_CABINE, GIROFLEX, RAMPA_DE_SKATE, LETREIRO_DO_POSTO, FITA_DE_PREGOS, CONES, CAVALETE_COM_PISCA, PILARETE,
				MANILHA, PIPA_PRESA, OBSTACULO_DE_TREINO, MACA_DE_LONA, CADEIRA_DE_CAMPANHA, EXTINTOR_SOBRE_RODAS, TOMBADOR, VALVULA_DE_VOLANTE,
				CACAMBA_DE_ESCAVADEIRA, DENTES_SOLTOS, FURO_DA_MALHA, FARDO_DE_RECICLAVEL, MIUDOS_DO_PATIO, TERCEIRO_TRILHO, SINAL_DO_TUNEL,
				CABECA_DO_SINAL, MASTRO_DO_SINAL);
	}

	/** As cores do tinto (o cliente): a gaiola, a corda, a faixa da farda da cabine, o volante da válvula, a cadeira. */
	public static int cor(BlockState s) {
		if (s.is(GAIOLA_DE_BOTIJOES)) {
			return new int[] {0xB8382E, 0xE0B42C, 0xE2E0D8}[s.getValue(COR_3)];
		}
		if (s.is(CORDA_DE_RAPEL)) {
			return new int[] {0xD8742C, 0x3C64B4, 0x4E8A44}[s.getValue(COR_3)];
		}
		if (s.is(PAREDE_DA_CABINE)) {
			return new int[] {0x2C4C9C, 0x2A2A2E, 0x5A5E64, 0x3E5A34}[s.getValue(COR_4)];
		}
		if (s.is(VALVULA_DE_VOLANTE)) {
			return new int[] {0xB43428, 0xD8B030, 0x6E6A66}[s.getValue(COR_3)];
		}
		return 0xFFFFFF;
	}

	/** Chamado no início do mod (depois dos blocos da 3R): carrega a classe e põe os blocos na aba de construção. */
	public static void iniciar() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(aba -> todos().forEach(aba::accept));
	}
}
