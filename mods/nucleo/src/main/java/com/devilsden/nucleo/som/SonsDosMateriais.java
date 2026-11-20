package com.devilsden.nucleo.som;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.devilsden.nucleo.DevilsDenNucleo;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Os SONS DE CADA MATERIAL (a Alpha jogável; a R-A1 criou, 19/11/2026; a S0, o pacote 2, encheu, 20/11/2026; o plano da Alpha, 2.3 e 4.1, a
 * família N-som; a lista em docs/design/estudos/alpha-jogavel/lista-s0.md): o SoundType (o passo, o quebrar, o pôr, o bater e o cair), o
 * abrir e o fechar de cada {@link Material}, e as tags {@code devilsden_nucleo:som/<material>}.
 * <p>
 * O dono: "blocos metálicos [...] barulhos metálicos. Blocos e decorações de madeira vão fazer barulho de madeira"
 * (docs/design/03-alpha-jogavel.md:87-89). O METAL do jogo é a pedra tocada no tom 1,5 (SoundType.java:29-31: os arquivos de step/stone): por
 * isso o metal daqui é o metal GRAVADO do jogo (o COPPER, o NETHERITE_BLOCK, o CHAIN, o LANTERN). Os SoundTypes do jogo vêm primeiro; os 5
 * NOSSOS ({@link #PLASTICO}, {@link #PAPEL}, {@link #BORRACHA}, {@link #SACO} e o {@link #VIDRO}, cujo passo no jogo é a pedra) são eventos
 * do jogo em outro tom e volume (o construtor público, SoundType.java:652), sem arquivo de som novo: os sons do jogo só por referência ao
 * evento. O tom e o volume dos nossos são PROPOSTA, a ouvir
 * (a medida do lab/som_dos_materiais.py diz o centroide e o nível de cada um ao lado dos do jogo; o ouvido do dono decide).
 * <p>
 * Quem chama: o registro da decoração e o BlocoMovel ({@link #tipo}, a R-A2); as Ruínas e o Carros (o {@code .sound(...)} dos auxiliares e o
 * {@link SomDoEstado}); a L1, a L2 e a L3 no abrir ({@link #abrir} e {@link #fechar}); a escuta e os passos da criatura (a V4 e a V6, pelo
 * SoundType e pelo {@link #material(BlockState)}); o Sound Physics da S1, pelas tags. Ninguém mais escreve aqui.
 * <p>
 * ⚠ Os {@code SoundType} novos ficam em campos {@code static final} DESTA classe: a JVM os cria na 1ª chamada a ela, venha de qualquer mod, e
 * essa chamada acontece ainda no início dos mods (o registro dos blocos chama o {@link #tipo}), antes de os registros fecharem. Nada de criar
 * som num método chamado depois, nem de guardar o SoundType em outra classe: a ordem de início dos mods, a Fabric não garante. ⚠ O
 * {@link #tipo} devolve SEMPRE o mesmo objeto por material: a escuta da criatura (a V4) acha o material pelo SoundType com {@code ==}.
 */
public final class SonsDosMateriais {
	/**
	 * O PLÁSTICO (a cadeira de plástico, as malas rígidas, o cone, a bombona, a carcaça da TV): o andaime de bambu do jogo (o SCAFFOLDING, o
	 * oco seco e curto: o passo de 0,47 s contra os 0,90 s da madeira leve; o plástico ressoa menos que a madeira) no tom 1,1 e no volume 0,9.
	 * PROPOSTA a ouvir: o ponto de partida da pesquisa era o BAMBOO_WOOD no tom 1,2 (os mesmos arquivos da madeira leve).
	 */
	public static final SoundType PLASTICO = new SoundType(0.9F, 1.1F, SoundEvents.SCAFFOLDING_BREAK, SoundEvents.SCAFFOLDING_STEP,
			SoundEvents.SCAFFOLDING_PLACE, SoundEvents.SCAFFOLDING_HIT, SoundEvents.SCAFFOLDING_FALL);
	/**
	 * O PAPEL e o papelão (a papelada, os jornais, as cédulas, a caixa de papelão, o cartaz): o folhear do livro no passo e no quebrar, o livro
	 * posto no pôr e no cair, o risco da mesa de cartografia no bater (o minerar). No tom e no volume do jogo. PROPOSTA a ouvir.
	 */
	public static final SoundType PAPEL = new SoundType(1.0F, 1.0F, SoundEvents.BOOK_PAGE_TURN, SoundEvents.BOOK_PAGE_TURN, SoundEvents.BOOK_PUT,
			SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundEvents.BOOK_PUT);
	/**
	 * A BORRACHA (os pneus, o toco de cabo, a correia da mineradora, o calço de roda): o tijolo de barro do jogo (o MUD_BRICKS, o baque abafado
	 * e curto) no tom 0,85, mais grave. O ponto de partida da pesquisa era o PACKED_MUD, mas o passo dele quase não se ouve: medido
	 * (lab/som_dos_materiais.py, o nível ponderado A), fica ~12 dB abaixo do passo da pedra (o arquivo dele tem o volume 0,3 e só graves).
	 * PROPOSTA a ouvir.
	 */
	public static final SoundType BORRACHA = new SoundType(1.0F, 0.85F, SoundEvents.MUD_BRICKS_BREAK, SoundEvents.MUD_BRICKS_STEP,
			SoundEvents.MUD_BRICKS_PLACE, SoundEvents.MUD_BRICKS_HIT, SoundEvents.MUD_BRICKS_FALL);
	/**
	 * O SACO e a sacola plástica (os sacos de lixo, a sacola rasgada, o filme): o passo, o bater e o cair da lã (o macio, a tabela da pesquisa:
	 * "WOOL, por enquanto"); o quebrar é a bolsa que esvazia (o saco que rasga e espalha) e o pôr é a bolsa que recebe. PROPOSTA a ouvir; o som
	 * orgânico do saco (o plástico amassado) é gravação, para a Alpha 1.2. No tom 1,1: o passo não é o mesmo do tecido.
	 */
	public static final SoundType SACO = new SoundType(1.0F, 1.1F, SoundEvents.BUNDLE_DROP_CONTENTS, SoundEvents.WOOL_STEP, SoundEvents.BUNDLE_INSERT,
			SoundEvents.WOOL_HIT, SoundEvents.WOOL_FALL);
	/**
	 * O VIDRO (o balcão de vidro, o box, o espelho, as garrafas quebradas, os cacos de vidro): o do jogo (o GLASS) pisa a pedra (o
	 * block.glass.step são os arquivos de step/stone), e os cacos e as garrafas no chão não soariam vidro. Aqui o passo é o estilhaçar do vidro
	 * (o GLASS_BREAK, baixinho: o volume 0,4 põe o passo no nível do da madeira, medido); o quebrar, o pôr, o bater e o cair seguem os do jogo.
	 * PROPOSTA a ouvir. A vidraça das Ruínas segue no GLASS do jogo (o "fica": nela não se pisa).
	 */
	public static final SoundType VIDRO = new SoundType(0.4F, 1.0F, SoundEvents.GLASS_BREAK, SoundEvents.GLASS_BREAK, SoundEvents.GLASS_PLACE,
			SoundEvents.GLASS_HIT, SoundEvents.GLASS_FALL);

	/** Os materiais, na ordem do enum (o values() copia o array a cada chamada). */
	private static final Material[] MATERIAIS = Material.values();
	/** As tags {@code devilsden_nucleo:som/<material>} (o nome do material em minúsculas), na ordem do enum. */
	private static final TagKey<Block>[] TAGS = criarTags();

	private SonsDosMateriais() {
	}

	@SuppressWarnings("unchecked")
	private static TagKey<Block>[] criarTags() {
		TagKey<Block>[] tags = new TagKey[MATERIAIS.length];
		for (Material m : MATERIAIS) {
			tags[m.ordinal()] = TagKey.create(Registries.BLOCK, DevilsDenNucleo.id("som/" + m.name().toLowerCase(Locale.ROOT)));
		}
		return tags;
	}

	/**
	 * O SoundType do material (a tabela da lista-s0, a seção 1): o aço pesado NETHERITE_BLOCK, a chapa COPPER, a grade CHAIN, o metal miúdo
	 * LANTERN, a madeira WOOD, a leve BAMBOO_WOOD, a velha NETHER_WOOD, o tecido WOOL, a cerâmica DECORATED_POT, o entulho STONE (o "fica"
	 * das Ruínas segue no som de antes: o lastro GRAVEL, o furo da malha SAND, a vidraça GLASS); os nossos 5 (o plástico, o papel, a borracha,
	 * o saco e o vidro que estala no passo); o METAL_AGUDO, o METAL de antes.
	 */
	public static SoundType tipo(Material material) {
		return switch (material) {
			case ACO_PESADO -> SoundType.NETHERITE_BLOCK;
			case CHAPA -> SoundType.COPPER;
			case GRADE -> SoundType.CHAIN;
			case METAL_MIUDO -> SoundType.LANTERN;
			case MADEIRA -> SoundType.WOOD;
			case MADEIRA_LEVE -> SoundType.BAMBOO_WOOD;
			case MADEIRA_VELHA -> SoundType.NETHER_WOOD;
			case TECIDO -> SoundType.WOOL;
			case CERAMICA -> SoundType.DECORATED_POT;
			case VIDRO -> VIDRO;
			case PLASTICO -> PLASTICO;
			case PAPEL -> PAPEL;
			case BORRACHA -> BORRACHA;
			case ENTULHO -> SoundType.STONE;
			case SACO -> SACO;
			case METAL_AGUDO -> SoundType.METAL;
		};
	}

	/**
	 * O som de abrir o que guarda, pelo material do que guarda (o chamador toca no volume e no tom dele; a L1 e a L2: 0,5 e de 0,9 a 1,0): o
	 * metal, a porta e o alçapão de ferro; a grade, a cota de malha; o metal miúdo, o ferro miúdo; a madeira, o alçapão de madeira (a leve, o de
	 * bambu; a velha, o rangido do baú); o tecido, o couro; o papel, o livro da estante; o saco, a bolsa; o resto, o bater do próprio material.
	 * O METAL_AGUDO segue no barril de antes.
	 */
	public static SoundEvent abrir(Material material) {
		return switch (material) {
			case ACO_PESADO -> SoundEvents.IRON_DOOR_OPEN;
			case CHAPA -> SoundEvents.IRON_TRAPDOOR_OPEN;
			case GRADE -> SoundEvents.ARMOR_EQUIP_CHAIN;
			case METAL_MIUDO -> SoundEvents.ARMOR_EQUIP_IRON;
			case MADEIRA -> SoundEvents.WOODEN_TRAPDOOR_OPEN;
			case MADEIRA_LEVE -> SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN;
			case MADEIRA_VELHA -> SoundEvents.CHEST_OPEN;
			case TECIDO -> SoundEvents.ARMOR_EQUIP_LEATHER;
			case CERAMICA -> SoundEvents.DECORATED_POT_HIT;
			case VIDRO -> SoundEvents.GLASS_HIT;
			case PLASTICO -> SoundEvents.SCAFFOLDING_HIT;
			case PAPEL -> SoundEvents.CHISELED_BOOKSHELF_PICKUP;
			case BORRACHA -> SoundEvents.MUD_BRICKS_HIT;
			case ENTULHO -> SoundEvents.STONE_HIT;
			case SACO -> SoundEvents.BUNDLE_REMOVE_ONE;
			case METAL_AGUDO -> SoundEvents.BARREL_OPEN;
		};
	}

	/** O som de fechar o que guarda, pelo material (o par do {@link #abrir}; o resto, o pôr do próprio material). */
	public static SoundEvent fechar(Material material) {
		return switch (material) {
			case ACO_PESADO -> SoundEvents.IRON_DOOR_CLOSE;
			case CHAPA -> SoundEvents.IRON_TRAPDOOR_CLOSE;
			case GRADE -> SoundEvents.CHAIN_PLACE;
			case METAL_MIUDO -> SoundEvents.LANTERN_PLACE;
			case MADEIRA -> SoundEvents.WOODEN_TRAPDOOR_CLOSE;
			case MADEIRA_LEVE -> SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE;
			case MADEIRA_VELHA -> SoundEvents.CHEST_CLOSE;
			case TECIDO -> SoundEvents.BUNDLE_INSERT;
			case CERAMICA -> SoundEvents.DECORATED_POT_PLACE;
			case VIDRO -> SoundEvents.GLASS_PLACE;
			case PLASTICO -> SoundEvents.SCAFFOLDING_PLACE;
			case PAPEL -> SoundEvents.CHISELED_BOOKSHELF_INSERT;
			case BORRACHA -> SoundEvents.MUD_BRICKS_PLACE;
			case ENTULHO -> SoundEvents.STONE_PLACE;
			case SACO -> SoundEvents.BUNDLE_INSERT;
			case METAL_AGUDO -> SoundEvents.BARREL_CLOSE;
		};
	}

	/**
	 * A tag dos blocos do material ({@code devilsden_nucleo:som/<material>}: os arquivos que o lab/materiais_da_decoracao.py --grava escreve em
	 * cada mod, na decoração, nas Ruínas e no Carros). Todo bloco nosso está na tag do material dele; o que muda de material com o estado (a
	 * variante do móvel, o tapume, o fardo...) está na de cada material que pode ter. O Sound Physics da S1 as lê (o SoundType nosso não tem
	 * nome lá).
	 */
	public static TagKey<Block> tag(Material material) {
		return TAGS[material.ordinal()];
	}

	/**
	 * O material de um bloco no mundo (a L3 no vasculhar, a escuta e os passos da criatura): a tag do material, desempatada pelo SoundType do
	 * estado (o bloco que muda de material com o estado está em mais de uma tag); fora das tags (um bloco do jogo), o material cujo SoundType é
	 * o do estado. Null quando nada bate (a grama, a terra). Só no mundo carregado: antes de as tags chegarem, só o SoundType decide.
	 */
	@Nullable
	public static Material material(BlockState estado) {
		SoundType som = estado.getSoundType();
		Material daTag = null;
		for (Material m : MATERIAIS) {
			if (estado.is(TAGS[m.ordinal()])) {
				if (tipo(m) == som) {
					return m;
				}
				if (daTag == null) {
					daTag = m;
				}
			}
		}
		if (daTag != null) {
			return daTag;
		}
		for (Material m : MATERIAIS) {
			if (tipo(m) == som) {
				return m;
			}
		}
		return null;
	}

	/**
	 * Só força o carregamento da classe (os campos {@code static final}), chamado no início do núcleo. Não garante que os sons existam antes
	 * dos blocos dos outros mods, porque a Fabric não garante a ordem de início dos mods: quem garante é a 1ª chamada ao {@link #tipo}, que
	 * carrega a classe de qualquer jeito.
	 */
	public static void iniciar() {
	}
}
