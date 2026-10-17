package com.devilsden.decoracao.bloco;

import com.devilsden.decoracao.Mobilia;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * O móvel com a VARIANTE desenhada (a atualização de variação, a frente 2D, 17/10/2026; a capacidade VAR do plano §6.2): o que fica em cima
 * do tampo vem desenhado no modelo de cada variante, e nada de bloco em cima de bloco (as faces piscariam: a lição duas-faces-no-mesmo-plano-
 * piscam). A mesa de escritório (o monitor de hoje, o notebook, os papéis empilhados com as pastas, a impressora de mesa, o telefone, a
 * vazia), a cadeira giratória (as 3 cores do tecido), o balcão (o de antes, a estufa de salgados, o baleiro, os papéis e o telefone da
 * recepção) e a mesa de bar (a de antes, as garrafas e os copos): Mobilia.variantes. A variante 0 é o desenho de antes (o item, o
 * criativo e o mundo velho continuam iguais).
 *
 * A propriedade é ESTÁTICA e a mesma para todos (de 0 a 5): o createBlockStateDefinition roda no construtor do Block, antes dos campos da
 * subclasse; o modelo das variantes que o móvel não tem repete as dele (o lab/gera_decoracao.py escreve as 6 chaves de cada um).
 */
public class BlocoMovelComVariante extends BlocoMovel {
	public static final int MAXIMO = 5;
	public static final IntegerProperty VARIANTE = IntegerProperty.create("variante", 0, MAXIMO);

	public BlocoMovelComVariante(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(VARIANTE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(VARIANTE);
	}

	@Override
	public BlockState estado(int rumo, Mobilia.Estado estado, int variante) {
		return this.estado(rumo, estado).setValue(VARIANTE, Math.max(0, Math.min(Math.min(MAXIMO, this.mobilia.variantes() - 1), variante)));
	}
}
