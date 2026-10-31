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
 * subclasse; o modelo das variantes que o móvel não tem repete as dele (o lab/gera_decoracao.py escreve as chaves de cada um).
 *
 * A BASE 6, A VARIANTE MAIOR (a frente 2A da decoração parte 3, 31/10/2026; a lista §3.1): o MAXIMO subiu de 5 para 15 (16 desenhos: a
 * placa de pictograma tem os 6 pictogramas nas 2 cores, suspensa, pendurada e na parede; a mesa de escritório, o 7º, o rádio de base). Os
 * valores de antes (de 0 a 5) continuam valendo nos saves (a propriedade é gravada pelo nome e pelo valor). A colisão pode seguir a
 * variante (Mobilia.alturaDaVariante: o EPI de prontidão, o cabideiro alto e o kit baixo).
 */
public class BlocoMovelComVariante extends BlocoMovel {
	public static final int MAXIMO = 15;
	public static final IntegerProperty VARIANTE = IntegerProperty.create("variante", 0, MAXIMO);
	/** A caixa em pé de cada variante cuja altura não é a do móvel (vazio: todas a do móvel). */
	private final java.util.Map<Integer, java.util.Map<net.minecraft.core.Direction, net.minecraft.world.phys.shapes.VoxelShape>> porVariante = new java.util.HashMap<>();

	public BlocoMovelComVariante(Mobilia mobilia, BlockBehaviour.Properties propriedades) {
		super(mobilia, propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(VARIANTE, 0));
		for (int v = 0; v <= MAXIMO; v++) {
			int h = mobilia.alturaDaVariante(v);
			if (h != mobilia.altura) {
				this.porVariante.put(v, com.devilsden.ruinas.bloco.Formas.nasQuatro(Block.box(1, 0, 1, 15, Math.max(1, h), 15)));
			}
		}
	}

	@Override
	public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState estado, net.minecraft.world.level.BlockGetter mundo, net.minecraft.core.BlockPos pos,
			net.minecraft.world.phys.shapes.CollisionContext contexto) {
		var dela = this.porVariante.get(estado.getValue(VARIANTE));
		if (dela == null || estado.getValue(ESTADO) == EstadoDoMovel.TOMBADO) {
			return super.getShape(estado, mundo, pos, contexto);
		}
		return dela.get(estado.getValue(FACING));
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
