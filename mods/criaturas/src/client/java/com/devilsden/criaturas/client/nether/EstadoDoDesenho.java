package com.devilsden.criaturas.client.nether;

import java.util.List;

import net.minecraft.world.entity.Entity;

import org.jetbrains.annotations.Nullable;

/**
 * O que o renderizador NOSSO de um mob do Nether desenhou no último quadro (a retexturização, 03/12/2026; a correção 16 dos críticos). Todo
 * {@code Renderizador...} das 4 criaturas implementa esta interface, e o {@code /ddc tex estado} (o mod dev) só lê por ela: as frentes não
 * mexem em nada da base.
 */
public interface EstadoDoDesenho {
	/** O último desenho de uma entidade: a textura, a variante, as partes ligadas, a expressão, os cubos e os vértices (pela CONTA). */
	record Ultimo(String textura, int variante, List<String> partes, String expressao, int cubos, int vertices) {
	}

	/** O último desenho desta entidade, ou null se ainda não foi desenhada por este renderizador. */
	@Nullable
	Ultimo ultimoDesenho(Entity entidade);
}
