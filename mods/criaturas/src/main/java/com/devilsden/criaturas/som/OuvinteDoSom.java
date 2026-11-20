package com.devilsden.criaturas.som;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.world.damagesource.DamageSource;

/**
 * O lado do CLIENTE dos sons da criatura (a V6): quem toca. O código comum não vê as classes do cliente (os conjuntos separados do Loom); o
 * cliente se põe aqui no início ({@code SonsDaCriaturaClient}) e o {@link SonsDaCriatura} o chama. No servidor dedicado, ninguém: o silêncio.
 */
public interface OuvinteDoSom {
	/** Um evento nosso chegou ao cliente (o bote 100, o grito 101, o aviso 102, o levantar 103, o recuo 104, o sem efeito 105). */
	void evento(CriaturaDoVirus criatura, byte evento);

	/** A pancada que feriu chegou ao cliente (o {@code handleDamageEvent}). */
	void ferida(CriaturaDoVirus criatura, DamageSource fonte);
}
