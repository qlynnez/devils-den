package com.devilsden.carros;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import net.minecraft.core.Direction;

/**
 * AS FACES DO MODELO (M4A2a, 08/10/2026): o nome da face no .bbmodel (o espaço do gerador e do Blockbench) e a Direction do
 * ModelPart.Cube do jogo. O modelo do jogo tem o X e o Y trocados de sinal (ModeloDoCarro), então a face "east" do gerador (+X) é a
 * WEST do jogo (o x menor do modelo), a "up" (+Y) é a DOWN, e o norte e o sul ficam. A face com "texture": null (os aviões: a "nada"
 * e a de área zero, lab/gera_carros.py) não entra no Set<Direction> do addBox: o jogo não a monta. A conta mora aqui (o ModeloDoCarro
 * do cliente usa; o AvioesBaseTest confere com os vértices do ModelPart.Cube).
 */
public final class FacesDoModelo {
	private FacesDoModelo() {
	}

	/** A Direction do jogo para a face do .bbmodel ("north", "south", "east", "west", "up", "down"). */
	public static Direction direcao(String face) {
		return switch (face.toLowerCase(Locale.ROOT)) {
			case "north" -> Direction.NORTH;
			case "south" -> Direction.SOUTH;
			case "east" -> Direction.WEST;
			case "west" -> Direction.EAST;
			case "up" -> Direction.DOWN;
			case "down" -> Direction.UP;
			default -> throw new IllegalArgumentException("face desconhecida: " + face);
		};
	}

	/** O conjunto das faces que se desenham (as que não estão em 'nulas'). */
	public static Set<Direction> visiveis(Set<String> nulas) {
		Set<Direction> s = EnumSet.allOf(Direction.class);
		for (String n : nulas) {
			s.remove(direcao(n));
		}
		return s;
	}
}
