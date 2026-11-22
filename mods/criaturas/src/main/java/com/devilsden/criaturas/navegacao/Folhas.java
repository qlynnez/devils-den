package com.devilsden.criaturas.navegacao;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;

/**
 * A FOLHA da porta e do alçapão (a V4, pacote 2; a 8ª onda da revisão, 22/11/2026, o item 2; a decisão do integrador ~06:22): de que lado
 * da célula a folha fica, e se ela fecha o vão. A folha ENCOSTADA num vizinho de face cheia, do lado dela, deixa o vão livre (a porta aberta
 * no batente, o alçapão aberto contra a parede ou o vidro, a porta posta de lado fechada contra a parede do corredor): essa não segura a
 * criatura (o {@code PortaAbertaMixin}), e o caminho passa por ela. A folha de TRAVÉS, de pé no meio do vão sem nada atrás (a porta comum
 * fechada; o alçapão posto no chão do vão e aberto; a porta de lado aberta), é parede para todo mundo, e para ela também: o caminho a fecha,
 * e o {@code TempoDeRoer} dá PORTA à de madeira posta (ela a força da N2: a fechada abre; a de través que já está aberta é rompida, a 9ª
 * onda, o laço). A folha aberta contra um vizinho sem face cheia (a cerca, a grade, o muro, a escada, a folha de árvore) conta como de
 * través: a porta posta entre esses batentes é de través aberta e fechada, e ela a abre e depois a rompe.
 * <p>
 * O lado, pelo {@code getShape} do jogo 1.20.1 ({@code DoorBlock.java:72-82}, {@code TrapDoorBlock.java:64-74}): a porta fechada, o oposto
 * do FACING; a porta aberta, o FACING girado no sentido do relógio com a dobradiça RIGHT e no contrário com a LEFT; o alçapão aberto, o
 * oposto do FACING. O alçapão fechado é chão ou teto (deitado), sem lado.
 */
public final class Folhas {
	private Folhas() {
	}

	/** O lado da célula em que a folha fica (a porta, aberta ou fechada; o alçapão aberto), ou null (o alçapão fechado, e o resto). */
	@Nullable
	public static Direction lado(BlockState estado) {
		if (estado.getBlock() instanceof DoorBlock) {
			Direction f = estado.getValue(DoorBlock.FACING);
			if (!estado.getValue(DoorBlock.OPEN)) {
				return f.getOpposite();
			}
			return estado.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT ? f.getClockWise() : f.getCounterClockWise();
		}
		if (estado.getBlock() instanceof TrapDoorBlock && estado.getValue(TrapDoorBlock.OPEN)) {
			return estado.getValue(TrapDoorBlock.FACING).getOpposite();
		}
		return null;
	}

	/** A folha encostada num vizinho de face cheia, do lado dela (o vão fica livre para o corpo dela). */
	public static boolean encostada(BlockGetter mundo, BlockPos pos, BlockState estado) {
		Direction lado = lado(estado);
		if (lado == null) {
			return false;
		}
		BlockPos vizinho = pos.relative(lado);
		return mundo.getBlockState(vizinho).isFaceSturdy(mundo, vizinho, lado.getOpposite());
	}

	/** A folha de través: de pé no vão (a porta, aberta ou fechada; o alçapão aberto) e sem um vizinho de face cheia do lado dela. */
	public static boolean atravessada(BlockGetter mundo, BlockPos pos, BlockState estado) {
		return lado(estado) != null && !encostada(mundo, pos, estado);
	}
}
