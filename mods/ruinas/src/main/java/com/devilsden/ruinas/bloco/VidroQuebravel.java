package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.cidade.QuebraDoVidro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A VIDRAÇA que trinca no ponto do golpe (a atualização de variação, a frente 2G, 17/10/2026; o pedido do dono, item 4). A placa de
 * 16 × 16 × 2 px no meio do bloco (o mesmo lugar do painel ligado dos dois lados de antes, sem os braços), em dois registros: a vidraca (o
 * vidro comum, sujo) e a vidraca_fume (o do comércio e das torres).
 * <ul>
 * <li>o EIXO (x: a placa corre ao longo do x, de leste a oeste; z: de norte a sul);
 * <li>o ESTÁGIO: inteiro, trincado (as linhas tortas e os anéis saindo do ponto; no fumê, o craquelado miúdo do temperado), furado (o
 * buraco serrilhado no ponto), metade (a metade com o ponto caiu, ficam os cacos no caixilho) e estilhaçado (só os cacos presos nas bordas);
 * <li>o PONTO do impacto (0 a 8, os 9 de dentro: QuebraDoVidro), que fica o do 1º golpe.
 * </ul>
 * O GOLPE (o attack do 1.20.1, o gancho do bloco de nota): no servidor, o ponto refeito pela mira (player.pick), o estágio seguinte pela
 * tabela (QuebraDoVidro); o getDestroyProgress em 0: 1 clique é 1 golpe (segurar o botão não quebra mais: o jogo só manda outro "começou a
 * quebrar" depois de soltar). Nada cai; o som e as partículas são os do vidro do jogo. O criativo quebra inteiro (o jogo não chama o attack);
 * o toque de seda devolve o progresso normal e colhe o inteiro (o loot pede o estágio inteiro). Na metade, a colisão é a metade que sobrou;
 * no estilhaçado, nenhuma (passa-se), mas o contorno fica, para o golpe.
 */
public class VidroQuebravel extends Block {
	/** Os cinco estágios, na ordem da quebra. */
	public enum Estagio implements StringRepresentable {
		INTEIRO("inteiro"), TRINCADO("trincado"), FURADO("furado"), METADE("metade"), ESTILHACADO("estilhacado");

		private final String nome;

		Estagio(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;
	public static final EnumProperty<Estagio> ESTAGIO = EnumProperty.create("estagio", Estagio.class);
	public static final IntegerProperty PONTO = IntegerProperty.create("ponto", 0, QuebraDoVidro.PONTOS - 1);
	private static final VoxelShape PLACA_X = Block.box(0, 0, 7, 16, 16, 9);
	private static final VoxelShape PLACA_Z = Block.box(7, 0, 0, 9, 16, 16);
	/** A colisão da metade que sobrou, por eixo (0 x, 1 z) e ponto. */
	private static final VoxelShape[][] METADES = new VoxelShape[2][QuebraDoVidro.PONTOS];

	static {
		for (int p = 0; p < QuebraDoVidro.PONTOS; p++) {
			int[] r = QuebraDoVidro.metadeQueSobrou(p);
			METADES[0][p] = Block.box(r[0], r[1], 7, r[2], r[3], 9);
			METADES[1][p] = Block.box(7, r[1], r[0], 9, r[3], r[2]);
		}
	}

	private final boolean fume;

	public VidroQuebravel(BlockBehaviour.Properties propriedades, boolean fume) {
		super(propriedades);
		this.fume = fume;
		this.registerDefaultState(this.stateDefinition.any().setValue(EIXO, Direction.Axis.X).setValue(ESTAGIO, Estagio.INTEIRO).setValue(PONTO, 4));
	}

	/** É o vidro fumê (a tabela do golpe dele)? */
	public boolean fume() {
		return this.fume;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(EIXO, ESTAGIO, PONTO);
	}

	/** O estado da placa: o eixo (emX: ao longo do x), o estágio e o ponto. */
	public BlockState estado(boolean emX, Estagio estagio, int ponto) {
		return this.defaultBlockState().setValue(EIXO, emX ? Direction.Axis.X : Direction.Axis.Z).setValue(ESTAGIO, estagio)
				.setValue(PONTO, Math.max(0, Math.min(QuebraDoVidro.PONTOS - 1, ponto)));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		// a placa de través de quem a põe: olhando para o norte ou o sul, ela corre ao longo do x
		boolean emX = contexto.getHorizontalDirection().getAxis() == Direction.Axis.Z;
		return this.defaultBlockState().setValue(EIXO, emX ? Direction.Axis.X : Direction.Axis.Z);
	}

	@Override
	public BlockState rotate(BlockState estado, Rotation rotacao) {
		if (rotacao == Rotation.CLOCKWISE_90 || rotacao == Rotation.COUNTERCLOCKWISE_90) {
			return estado.setValue(EIXO, estado.getValue(EIXO) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
		}
		return estado;
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(EIXO) == Direction.Axis.X ? PLACA_X : PLACA_Z;
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return switch (estado.getValue(ESTAGIO)) {
			case ESTILHACADO -> Shapes.empty();
			case METADE -> METADES[estado.getValue(EIXO) == Direction.Axis.X ? 0 : 1][estado.getValue(PONTO)];
			default -> this.getShape(estado, mundo, pos, contexto);
		};
	}

	@Override
	public VoxelShape getVisualShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Shapes.empty();
	}

	/**
	 * As bordas entre duas placas no mesmo plano não se desenham (como o painel do jogo, o IronBarsBlock.skipRendering): senão as duas faces
	 * coladas aparecem no meio do vidro (a lição duas-faces-no-mesmo-plano-piscam).
	 */
	@Override
	public boolean skipRendering(BlockState estado, BlockState vizinho, Direction lado) {
		if (vizinho.getBlock() instanceof VidroQuebravel && vizinho.getValue(EIXO) == estado.getValue(EIXO)
				&& (lado.getAxis() == Direction.Axis.Y || lado.getAxis() == estado.getValue(EIXO))) {
			return true;
		}
		return super.skipRendering(estado, vizinho, lado);
	}

	@Override
	public float getDestroyProgress(BlockState estado, Player jogador, BlockGetter mundo, BlockPos pos) {
		// 1 clique = 1 golpe: o progresso fica em 0 (só o toque de seda tira o vidro do jeito do jogo)
		return EnchantmentHelper.hasSilkTouch(jogador.getMainHandItem()) ? super.getDestroyProgress(estado, jogador, mundo, pos) : 0.0F;
	}

	@Override
	public void attack(BlockState estado, Level mundo, BlockPos pos, Player jogador) {
		if (mundo.isClientSide || !(mundo instanceof ServerLevel servidor) || jogador.getAbilities().instabuild
				|| EnchantmentHelper.hasSilkTouch(jogador.getMainHandItem())) {
			return;
		}
		double[] uv = mira(jogador, pos, estado.getValue(EIXO) == Direction.Axis.X);
		golpear(servidor, pos, estado, uv[0], uv[1], jogador.getMainHandItem().getItem() instanceof TieredItem, mundo.random.nextDouble());
	}

	/**
	 * O acerto do golpe em px do modelo (u, v): a mira do jogador refeita no servidor (o pacote do golpe só leva o bloco e a face); se o raio
	 * não pega a placa (a rotação do servidor é a do tique de antes), o meio dela.
	 */
	public static double[] mira(Player jogador, BlockPos pos, boolean emX) {
		HitResult h = jogador.pick(6.0, 1.0F, false);
		if (h instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK && b.getBlockPos().equals(pos)) {
			Vec3 l = b.getLocation();
			return QuebraDoVidro.noModelo(l.x, l.y, l.z, pos.getX(), pos.getY(), pos.getZ(), emX);
		}
		return new double[] {8, 8};
	}

	/**
	 * Um golpe na vidraça do mundo (o attack e o /dd vidro golpe): o estágio seguinte pela tabela com o 'sorteio' (0 a 1); o ponto do 1º golpe
	 * fica. Devolve o estado novo (o ar, se o vidro sumiu).
	 */
	public static BlockState golpear(ServerLevel mundo, BlockPos pos, BlockState estado, double u, double v, boolean ferramenta, double sorteio) {
		if (!(estado.getBlock() instanceof VidroQuebravel vidro)) {
			return estado;
		}
		Estagio de = estado.getValue(ESTAGIO);
		int ponto = de == Estagio.INTEIRO ? QuebraDoVidro.pontoMaisPerto(u, v) : estado.getValue(PONTO);
		boolean longe = de != Estagio.INTEIRO && QuebraDoVidro.distancia(ponto, u, v) > QuebraDoVidro.LONGE;
		Estagio para = QuebraDoVidro.proximo(de, vidro.fume, longe, ferramenta, sorteio);
		if (para == null) {
			// o vão: a quebra do jogo (o som e os cacos do vidro), sem soltar nada
			mundo.destroyBlock(pos, false);
			return mundo.getBlockState(pos);
		}
		BlockState novo = estado.setValue(ESTAGIO, para).setValue(PONTO, ponto);
		mundo.setBlock(pos, novo, Block.UPDATE_ALL);
		boolean emX = estado.getValue(EIXO) == Direction.Axis.X;
		double px = pos.getX() + (emX ? QuebraDoVidro.u(ponto) / 16.0 : 0.5);
		double py = pos.getY() + QuebraDoVidro.v(ponto) / 16.0;
		double pz = pos.getZ() + (emX ? 0.5 : QuebraDoVidro.u(ponto) / 16.0);
		BlockParticleOption cacos = new BlockParticleOption(ParticleTypes.BLOCK, estado);
		switch (para) {
			case TRINCADO -> mundo.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.35F, 1.7F);
			case FURADO, METADE -> {
				mundo.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.7F, 1.25F);
				mundo.sendParticles(cacos, px, py, pz, para == Estagio.METADE ? 14 : 8, 0.12, 0.12, 0.12, 0.04);
			}
			default -> {
				mundo.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.9F, 1.0F);
				mundo.sendParticles(cacos, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 20, emX ? 0.35 : 0.05, 0.35, emX ? 0.05 : 0.35, 0.05);
			}
		}
		return novo;
	}
}
