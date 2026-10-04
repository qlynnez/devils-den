package com.devilsden.ruinas.cidade;

/**
 * Uma explosão da guerra: uma esfera que arrancou um pedaço dos prédios em volta e espalhou entulho
 * ("entulho que o jogador nem reconhece, porque houve explosões", pedido do dono). Coordenadas do
 * mundo; o y é o do centro da esfera.
 */
public record Explosao(double x, double y, double z, double raio) {
	/** A distância na horizontal até a coluna (x, z), pelo centro do bloco. */
	public double distancia(int bx, int bz) {
		double dx = bx + 0.5 - this.x;
		double dz = bz + 0.5 - this.z;
		return Math.sqrt(dx * dx + dz * dz);
	}
}
