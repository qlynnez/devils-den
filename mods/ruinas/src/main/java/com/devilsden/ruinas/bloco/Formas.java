package com.devilsden.ruinas.bloco;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O formato de um bloco com frente (o mobiliário das ruas, ajuste do M4a): desenhado virado para o
 * NORTE, como o modelo, e girado para os outros lados como o "y" do blockstate gira o modelo (leste 90,
 * sul 180, oeste 270, no sentido do relógio visto de cima). O formato pode passar do bloco (de -1 a 2):
 * a placa e o semáforo pendurado desenham fora dele.
 */
public final class Formas {
	private Formas() {
	}

	/** O formato 'norte' girado para o lado 'para'. */
	public static VoxelShape girar(VoxelShape norte, Direction para) {
		VoxelShape s = Shapes.empty();
		for (AABB c : norte.toAabbs()) {
			s = Shapes.or(s, switch (para) {
				case EAST -> Shapes.box(1 - c.maxZ, c.minY, c.minX, 1 - c.minZ, c.maxY, c.maxX);
				case SOUTH -> Shapes.box(1 - c.maxX, c.minY, 1 - c.maxZ, 1 - c.minX, c.maxY, 1 - c.minZ);
				case WEST -> Shapes.box(c.minZ, c.minY, 1 - c.maxX, c.maxZ, c.maxY, 1 - c.minX);
				default -> Shapes.box(c.minX, c.minY, c.minZ, c.maxX, c.maxY, c.maxZ);
			});
		}
		return s;
	}

	/** O formato 'norte' nos quatro lados (para guardar e não girar a cada pergunta). */
	public static Map<Direction, VoxelShape> nasQuatro(VoxelShape norte) {
		Map<Direction, VoxelShape> m = new EnumMap<>(Direction.class);
		for (Direction d : Direction.Plane.HORIZONTAL) {
			m.put(d, girar(norte, d));
		}
		return m;
	}
}
