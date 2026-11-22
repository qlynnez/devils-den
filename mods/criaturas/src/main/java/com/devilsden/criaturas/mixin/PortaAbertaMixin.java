package com.devilsden.criaturas.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.navegacao.Folhas;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A FOLHA ENCOSTADA NÃO SEGURA A CRIATURA (a V4, pacote 2, a família V-f; a 7ª onda da revisão, 22/11/2026, o item 1, o conserto (a) do
 * integrador; a 8ª onda, os itens 2 e 3): a folha da porta aberta (e a do alçapão aberto de pé, usado como porta) ocupa 3/16 do vão (o
 * {@code DoorBlock} e o {@code TrapDoorBlock} do 1.20.1: a espessura 3), e a navegação a leva pelo meio do bloco; a caixa dela (a largura de
 * 0,63 a 0,89) batia na folha, e a casa com a porta aberta virava zona segura, contra a Q17 e a V4E-01. Aqui, SÓ para a
 * {@link CriaturaDoVirus} (o contexto de colisão da entidade), a folha ENCOSTADA num vizinho de face cheia ({@link Folhas#encostada}: a porta
 * aberta no batente, o alçapão aberto contra a parede, a porta posta de lado fechada contra a parede do corredor) não tem colisão: ela passa
 * pelo vão inteiro (a folha desenhada atravessa o corpo dela, aceito pelo integrador). A folha de TRAVÉS (de pé no meio do vão: a porta
 * comum fechada, o alçapão posto no chão do vão e aberto, a porta de lado aberta) segue parede para ela (a 8ª onda, o item 2: antes, toda
 * folha aberta sumia, e ela atravessava o alçapão de través até na N1).
 * <p>
 * O OLHAR dela segue a forma do jogo ({@link #getVisualShape}: o do jogo chama o {@code getCollisionShape}, e a folha sumia também da
 * linha de visão; a 8ª onda, o item 3: a veneziana de alçapão no vidro não escondia o jogador). A forma do bloco, o desenho, o caminho, o
 * jogador e os outros bichos ficam como no jogo. A porta GERADA das Ruínas é AR (o {@code Arquiteto.porta}); a porta aberta e o vão GERADOS
 * da cabine da polícia (a {@code PAREDE_DA_CABINE}, o vão de 0,625) deixam passar a criatura fora deste mixin (a 8ª onda, o item 4): a
 * {@code PecaDaRua3} das Ruínas leva os estados de passagem (o {@code comPassagem}: a CABINE_PORTA_ABERTA e a CABINE_VAO) e devolve a
 * colisão vazia ao corpo que implementa o contrato {@link com.devilsden.nucleo.AtravessaPassagemAberta} do núcleo (a
 * {@link CriaturaDoVirus}).
 */
@Mixin({DoorBlock.class, TrapDoorBlock.class})
public abstract class PortaAbertaMixin extends Block {
	protected PortaAbertaMixin(Properties propriedades) {
		super(propriedades);
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		if (contexto instanceof EntityCollisionContext e && e.getEntity() instanceof CriaturaDoVirus && Folhas.encostada(mundo, pos, estado)) {
			return Shapes.empty();
		}
		return super.getCollisionShape(estado, mundo, pos, contexto);
	}

	/**
	 * A forma do olhar é a do jogo para todo mundo (o {@code super.getCollisionShape}, não o deste mixin: o {@code getVisualShape} do jogo
	 * chamaria de novo o {@link #getCollisionShape} acima, e o olhar dela atravessaria a folha).
	 */
	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getVisualShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return super.getCollisionShape(estado, mundo, pos, contexto);
	}
}
