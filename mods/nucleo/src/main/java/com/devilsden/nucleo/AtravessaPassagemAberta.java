package com.devilsden.nucleo;

import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;

/**
 * O CORPO QUE ATRAVESSA A PASSAGEM ABERTA GERADA (a V4, pacote 2; a 8ª onda da revisão, 22/11/2026, o item 4; a regra do integrador
 * ~06:22): a porta aberta e o vão GERADOS deixam passar a criatura como a porta aberta posta (a folha encostada não a segura, o
 * {@code PortaAbertaMixin} das Criaturas). A entidade que implementa esta marca (a {@code CriaturaDoVirus}) atravessa a forma de passagem do
 * bloco gerado: a peça das Ruínas com a forma de passagem (a {@code PAREDE_DA_CABINE} na porta aberta e no vão, os batentes de 3/16 e o
 * vão de 0,625) devolve a colisão vazia só para ela, no {@code getCollisionShape}; a forma, o desenho, o olhar e o jogador ficam como no
 * jogo. O núcleo leva só o contrato: as Criaturas não dependem das Ruínas, nem as Ruínas das Criaturas.
 */
public interface AtravessaPassagemAberta {
	/** O contexto de colisão é o de um corpo que atravessa a passagem aberta gerada? */
	static boolean noContexto(CollisionContext contexto) {
		return contexto instanceof EntityCollisionContext e && e.getEntity() instanceof AtravessaPassagemAberta;
	}
}
