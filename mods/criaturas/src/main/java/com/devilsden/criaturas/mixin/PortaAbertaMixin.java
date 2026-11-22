package com.devilsden.criaturas.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A PORTA ABERTA NÃO SEGURA A CRIATURA (a V4, pacote 2, a família V-f; a 7ª onda da revisão, 22/11/2026, o item 1, aprovado pelo integrador
 * como o conserto (a)): a folha da porta aberta (e a do alçapão aberto de pé, usado como porta) ocupa 3/16 do vão (o {@code DoorBlock} e o
 * {@code TrapDoorBlock} do 1.20.1: a espessura 3), e a navegação a leva pelo meio do bloco; a caixa dela (a largura de 0,63 a 0,99) batia na
 * folha, e a casa com a porta aberta (a que ela forçou na N2, ou a que o jogador deixou) virava zona segura, contra a Q17 e a V4E-01. Aqui,
 * SÓ para a {@link CriaturaDoVirus} (o contexto de colisão da entidade), a porta e o alçapão ABERTOS não têm colisão: ela passa pelo vão
 * inteiro (a folha desenhada atravessa o corpo dela, aceito pelo integrador). A forma do bloco, o desenho, o caminho (a porta aberta já era
 * passagem, o {@code DOOR_OPEN}), o jogador e os outros bichos ficam como no jogo; a porta FECHADA segue fechada (ela não abre porta: o
 * {@code canOpenDoors} desligado), e a gerada, das Ruínas, não muda (aberta, só se passa por ela).
 */
@Mixin({DoorBlock.class, TrapDoorBlock.class})
public abstract class PortaAbertaMixin extends Block {
	protected PortaAbertaMixin(Properties propriedades) {
		super(propriedades);
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		if (estado.getValue(BlockStateProperties.OPEN) && contexto instanceof EntityCollisionContext e && e.getEntity() instanceof CriaturaDoVirus) {
			return Shapes.empty();
		}
		return super.getCollisionShape(estado, mundo, pos, contexto);
	}
}
