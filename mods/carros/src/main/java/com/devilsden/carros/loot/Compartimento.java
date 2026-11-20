package com.devilsden.carros.loot;

import net.minecraft.resources.ResourceLocation;

/**
 * Um COMPARTIMENTO de um tipo de veículo (a L2 da Alpha jogável, 20/11/2026; a lista em docs/design/estudos/alpha-jogavel/lista-l2.md): o
 * nome (a chave na ficha), o título da tela, o lado por onde se abre, a tabela da TabelasDoLoot (as Ruínas), os lugares da tela (5, 9, 18
 * ou 27), a chance de ter loot (a Q37: de 15 a 45% pelo tipo; o vazio do compartimento inteiro é da L2) e se ele fica atrás da TAMPA do
 * desenho (abrir passa a ficha à porta aberta 2: o sinal do "já vasculhado").
 */
public record Compartimento(String nome, String titulo, Zona zona, ResourceLocation tabela, int lugares, double chance, boolean tampa) {
	/**
	 * Por onde o compartimento se abre: POR TRÁS (o z do clique no modelo, em pixels do meio, maior ou igual ao corte do tipo), PELA FRENTE
	 * E PELO LADO (abaixo do corte), ou de qualquer lado (TODAS: o tipo de um compartimento só, o salão do ônibus, a cabine do jipe).
	 */
	public enum Zona {
		TRAS, FRENTE, TODAS
	}
}
