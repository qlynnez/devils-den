package com.devilsden.decoracao.bloco;

import java.util.Locale;
import java.util.Map;

import com.devilsden.decoracao.MateriaisDaMobilia;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.nucleo.som.SonsDosMateriais;
import com.devilsden.ruinas.bloco.Formas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Um MÓVEL da decoração (a 1ª leva, 15/10/2026): a FACING (para onde a frente do modelo olha) e o ESTADO (o inteiro, já velho; o gasto; o
 * tombado, caído de frente; desde a parte 3, o aberto e o quebrado, desenhados só nos que abrem e nos que quebram: nos outros o modelo é o
 * inteiro e o gasto). O formato segue a altura do móvel (Mobilia.altura) em pé e uma caixa baixa no tombado. Os modelos e as
 * texturas saem do lab/gera_decoracao.py.
 */
public class BlocoMovel extends HorizontalDirectionalBlock {
	/** O estado do móvel no mundo (a ordem é a do Mobilia.Estado). */
	public enum EstadoDoMovel implements StringRepresentable {
		// a parte 3 (a 1D, 18/10/2026): o aberto e o quebrado no fim (os valores de antes, "inteiro", "gasto" e "tombado", continuam valendo)
		INTEIRO, GASTO, TOMBADO, ABERTO, QUEBRADO;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}

		public static EstadoDoMovel de(Mobilia.Estado e) {
			return values()[e.ordinal()];
		}
	}

	public static final EnumProperty<EstadoDoMovel> ESTADO = EnumProperty.create("estado", EstadoDoMovel.class);
	public final Mobilia mobilia;
	private final Map<Direction, VoxelShape> emPe;
	private final Map<Direction, VoxelShape> deitado;

	public BlocoMovel(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.mobilia = mobilia;
		double h = Math.max(1, mobilia.altura);
		this.emPe = Formas.nasQuatro(formaEmPe(mobilia, h));
		this.deitado = Formas.nasQuatro(Block.box(0, 0, 0, 16, Math.min(h, 8), 16));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, EstadoDoMovel.INTEIRO));
	}

	/**
	 * O formato em pé virado para o norte: a caixa da altura (desde a 4ª leva, a altura de verdade dos altos: o guarda-roupa, a geladeira,
	 * o manequim, os armários de aço e a prateleira porta-pallet seguram o jogador até 2 blocos); a grade e a porta da cela, finas; as
	 * camadas e o lixo da meia-laje, meio bloco abaixo; o quadro e a cortina, a placa fina encostada (só o contorno: não têm colisão).
	 */
	private static VoxelShape formaEmPe(Mobilia m, double h) {
		return switch (m) {
			case GRADE_DE_CELA -> Block.box(0, 0, 7, 16, 16, 9);
			case PORTA_DE_CELA -> Block.box(0, 0, 0, 2, 16, 9);
			case LIXO_NA_LAJE, PAPELADA_NA_LAJE -> Block.box(0, -8, 0, 16, -7.5, 16);
			case ENTULHO_NA_LAJE, PNEU_NA_LAJE -> Block.box(1, -8, 1, 15, -3, 15);
			case SACO_NA_LAJE, SACOS_NA_LAJE, CAIXA_NA_LAJE -> Block.box(2, -8, 2, 14, 3, 14);
			// o quadro fica no bloco de cima do piso, na altura dele (a revisão da 4ª leva: no bloco do chão a mira não o achava)
			case QUADRO_NA_PAREDE -> Block.box(2, 0, 15, 14, 11, 16);
			case CORTINA_RASGADA -> Block.box(0, 2, 14.5, 16, 30, 16);
			// os de parede da parte 2 (17/10/2026), no bloco de cima do piso, encostados na parede de trás (só o contorno: sem colisão)
			case RELOGIO_DE_PAREDE -> Block.box(3, 5, 15, 13, 15, 16);
			case EXTINTOR -> Block.box(5, 0, 11, 11, 12, 16);
			case ESPELHO_DE_BANHEIRO -> Block.box(2, 1, 13, 14, 15, 16);
			case BOTIJAO_DE_GAS -> Block.box(4.5, 0, 4.5, 11.5, h, 11.5);
			// a parte 3 (a 1D): a TV de tubo no suporte, no bloco de cima do piso, encostada na parede de trás (só o contorno: sem colisão)
			case TV_NO_SUPORTE -> Block.box(3, 3, 4, 13, 14, 16);
			// a 2A (31/10/2026): o pórtico só segura nos dois painéis (o vão do meio passa); a roupa encostada na parede; a esteira e as camadas baixas
			case PORTICO_DETECTOR -> net.minecraft.world.phys.shapes.Shapes.or(Block.box(0, 0, 5, 2.5, h, 11), Block.box(13.5, 0, 5, 16, h, 11));
			case ROUPA_DE_PROTECAO_QUIMICA -> Block.box(2, 0, 9, 14, h, 16);
			case QUADRO_DE_INVESTIGACAO -> Block.box(1, 1, 15, 15, 14, 16);
			case RISCOS_NA_PAREDE -> Block.box(1, 1, 15.5, 15, 15, 16);
			case MANCHA_NA_BAIA, BANDEJAS_DA_REVISTA -> Block.box(1, 0, 1, 15, Math.min(h, 4), 15);
			case PAINEL_DE_PALHETAS, PLACA_DE_PICTOGRAMA, MONITOR_DE_VOO -> Block.box(1, 4, 1, 15, 16, 15);
			case CARRINHO_DE_BAGAGEM -> Block.box(3, 0, 0, 13, h, 16);
			case BALCAO_DO_PORTAO -> Block.box(2, 0, 4, 14, h, 12);
			// a 3I (05/11/2026): o relógio de ponto na parede, a sacola e a folha presas no que as segura (só o contorno: sem colisão); o
			// guarda-sol só segura no mastro (a lona fica no alto)
			case RELOGIO_DE_PONTO -> Block.box(1, 0.5, 12, 15.5, 15.5, 16);
			case SACOLA_ENGANCHADA -> Block.box(4, 0, 12, 12, 12, 16);
			case FOLHA_PRESA -> Block.box(4, 0, 14, 12, 10, 16);
			case GUARDA_SOL -> Block.box(7, 0, 7, 9, h, 9);
			// a L1, o pacote 2 (20/11/2026; o integrador deu a D-r): o armário aéreo da 3D VASCULHA, e o contorno era a caixa padrão da altura 1
			// (1 px no pé do bloco, debaixo do desenho): a caixa do desenho, de 4 a 16 px, encostada na parede de trás (z de 8 a 16; o lab,
			// decoracao3_3d._armario_aereo). O caído no chão (a variante 6) fica com este contorno: é vazio pelo desenho
			case ARMARIO_AEREO -> Block.box(1, 4, 8, 15, 16, 16);
			default -> Block.box(1, 0, 1, 15, h, 15);
		};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(FACING, contexto.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(ESTADO) == EstadoDoMovel.TOMBADO ? this.deitado : this.emPe).get(estado.getValue(FACING));
	}

	/** O quadro e a cortina (a 4ª leva) não seguram ninguém: o jogador passa (a cortina é pano; o quadro fica no alto, na parede). */
	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.mobilia.semColisao() ? Shapes.empty() : super.getCollisionShape(estado, mundo, pos, contexto);
	}

	/**
	 * O SOM do estado (a R-A2 da Alpha, 19/11/2026; o molde: o DecoratedPotBlock do jogo, que muda o som pelo estado): o material da variante
	 * desenhada na tabela que a S0 gerou (o MateriaisDaMobilia: os 282 móveis e as variantes que mudam de material) no SoundType do núcleo
	 * (SonsDosMateriais.tipo): o metal soa o metal gravado do jogo, a madeira soa madeira, o pano pano; nenhum móvel soa o METAL de antes (a
	 * pedra no tom 1,5, que só o deHoje de reserva dá). O passo, o quebrar, o pôr e o bater leem daqui (BlockBehaviour.BlockStateBase.getSoundType).
	 */
	@Override
	public SoundType getSoundType(BlockState estado) {
		return SonsDosMateriais.tipo(MateriaisDaMobilia.material(this.mobilia, variante(estado)));
	}

	/**
	 * O USO (o clique com o botão direito; a R-A2 da Alpha, 19/11/2026): o do jeito de guardar do móvel (GuardaDaMobilia), pelo UsoDaMobilia, que
	 * a L1 enche (o VASCULHAR e a CAMA). Hoje nenhum móvel sem ficha faz nada: PASS, o mesmo do Block do jogo. O guardado abre a tela no
	 * BlocoGuardado e no BlocoGuardadoDuplo, que não passam por aqui.
	 */
	@Override
	@SuppressWarnings("deprecation")
	public InteractionResult use(BlockState estado, Level mundo, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult acerto) {
		return UsoDaMobilia.usar(this, estado, mundo, pos, jogador, mao, acerto);
	}

	/** A VARIANTE desenhada do estado (a parte 2; 0 no móvel sem variante). */
	public static int variante(BlockState estado) {
		return estado.hasProperty(BlocoMovelComVariante.VARIANTE) ? estado.getValue(BlocoMovelComVariante.VARIANTE) : 0;
	}

	/** O estado do móvel: o rumo (0 norte, 1 leste, 2 sul, 3 oeste) e o estado. */
	public BlockState estado(int rumo, Mobilia.Estado estado) {
		return this.defaultBlockState().setValue(FACING, direcao(rumo)).setValue(ESTADO, EstadoDoMovel.de(estado));
	}

	/** O mesmo, com a VARIANTE desenhada (a parte 2): só o BlocoMovelComVariante tem; os outros ignoram. */
	public BlockState estado(int rumo, Mobilia.Estado estado, int variante) {
		return this.estado(rumo, estado);
	}

	public static Direction direcao(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}
}
