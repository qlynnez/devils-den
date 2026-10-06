package com.devilsden.ruinas.bloco;

import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * A viga de aço enferrujada, em perfil I (pedido do dono, 06/10/2026: "vigas de metal que surgem
 * na parte superior da estrutura dos prédios, como se fossem partes de concreto que caíram,
 * deixando apenas as vigas de sustentação"). Em pé (eixo Y) é a coluna; deitada (X ou Z), a viga.
 * O desenho é o do I; a colisão é o bloco inteiro, para andar em cima dela.
 */
public class Viga extends RotatedPillarBlock {
	public Viga(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}
}
