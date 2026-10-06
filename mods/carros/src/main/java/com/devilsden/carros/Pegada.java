package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;

/**
 * Os blocos que um carro ocupa (a colisão, M4a). O carro é um retângulo de comprimento por largura,
 * virado para o rumo; cada coluna que ele cobre (pelo menos 3 de 16 pontos) vira uma célula, com a
 * altura do carro ali (o perfil do tipo: o capô, a cabine, o porta-malas). Da primeira camada acima do
 * chão até o teto, uma célula por bloco, com a altura em oitavos (a última, só até o teto).
 * O carro capotado tem a altura quase toda (as rodas para cima); o sem pneus e o sem rodas ficam mais baixos
 * (Carro.baixar).
 * Conta pura (CarrosTest).
 */
public final class Pegada {
	/** Uma célula: o bloco e a altura do carro nele, em oitavos de bloco (1 a 8). */
	public record Celula(int x, int y, int z, int altura) {
	}

	private Pegada() {
	}

	public static List<Celula> celulas(Carro c) {
		TipoDeCarro t = c.tipo();
		double meioL = t.comprimento / 32.0;
		double meioW = t.largura / 32.0;
		// o desenho gira (180 - rumo) graus em volta de Y: do mundo para o carro, a rotação inversa
		double phi = Math.toRadians(180 - c.rumo());
		double cos = Math.cos(phi);
		double sin = Math.sin(phi);
		double alcance = Math.hypot(meioL, meioW) + 1;
		double baixar = c.baixar();
		List<Celula> celulas = new ArrayList<>();
		int y0 = c.mestreY();
		for (int bx = (int) Math.floor(c.x() - alcance); bx <= (int) Math.floor(c.x() + alcance); bx++) {
			for (int bz = (int) Math.floor(c.z() - alcance); bz <= (int) Math.floor(c.z() + alcance); bz++) {
				int dentro = 0;
				double topo = 0;
				for (int i = 0; i < 4; i++) {
					for (int j = 0; j < 4; j++) {
						double px = bx + (i + 0.5) / 4 - c.x();
						double pz = bz + (j + 0.5) / 4 - c.z();
						double lx = px * cos - pz * sin;
						double lz = px * sin + pz * cos;
						if (Math.abs(lx) <= meioW && Math.abs(lz) <= meioL) {
							dentro++;
							topo = Math.max(topo, c.capotado() ? t.alturaMaxima() * 0.85 : t.altura(lz * 16));
						}
					}
				}
				if (dentro < 3) {
					continue;
				}
				double cima = c.chao() + topo / 16.0 - baixar;
				for (int y = y0; y < cima - 0.05; y++) {
					int altura = (int) Math.ceil(Math.min(1, cima - y) * 8 - 1e-9);
					celulas.add(new Celula(bx, y, bz, Math.max(1, Math.min(8, altura))));
				}
			}
		}
		return celulas;
	}
}
