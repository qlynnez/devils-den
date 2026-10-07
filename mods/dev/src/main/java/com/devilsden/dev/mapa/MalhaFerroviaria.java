package com.devilsden.dev.mapa;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Papel;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A malha ferroviária (M4A1a) no mapa do /dd povoados, para o dono julgar a densidade de cima: as linhas em vinho, os
 * ramais em ocre tracejado, os pátios (a via principal e as laterais) em lilás; e a contagem para o JSON (os km de cada
 * papel dentro da área, os pátios, as metrópoles com pátio, as vilas com ramal e as "ao lado").
 */
public final class MalhaFerroviaria {
	public static final int LINHA = 0x7A1E2C;
	public static final int RAMAL = 0xC08A2E;
	public static final int PATIO = 0xB48CE0;

	private MalhaFerroviaria() {
	}

	/** Desenha os trilhos e devolve a contagem (os km só dentro do retângulo [x0, x1] × [z0, z1]). */
	public static Map<String, Object> desenhar(Graphics2D g, Ferrovias ferrovias, List<Trilho> trilhos, List<Povoado> nos, int x0, int z0, int x1,
			int z1, int passo) {
		double[] metros = new double[Papel.values().length];
		int patios = 0;
		for (Papel papel : new Papel[] {Papel.RAMAL, Papel.LINHA, Papel.PATIO}) {
			for (Trilho t : trilhos) {
				if (t.papel() != papel) {
					continue;
				}
				Trecho tr = t.trecho();
				Path2D.Double linha = new Path2D.Double();
				for (int i = 0; i < tr.xs().length; i++) {
					double px = (tr.xs()[i] - x0) / passo;
					double pz = (tr.zs()[i] - z0) / passo;
					if (i == 0) {
						linha.moveTo(px, pz);
					} else {
						linha.lineTo(px, pz);
						double mx = (tr.xs()[i] + tr.xs()[i - 1]) / 2;
						double mz = (tr.zs()[i] + tr.zs()[i - 1]) / 2;
						if (mx >= x0 && mx <= x1 && mz >= z0 && mz <= z1) {
							metros[papel.ordinal()] += tr.s()[i] - tr.s()[i - 1];
						}
					}
				}
				float largura = Math.max(papel == Papel.RAMAL ? 1.2F : 1.8F, (papel == Papel.PATIO ? 14.0F : 7.0F) / passo);
				g.setColor(new Color(papel == Papel.LINHA ? LINHA : papel == Papel.RAMAL ? RAMAL : PATIO));
				g.setStroke(papel == Papel.RAMAL
						? new BasicStroke(largura, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[] {4, 3}, 0)
						: new BasicStroke(largura, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.draw(linha);
				patios += papel == Papel.PATIO && t.ordem() == 1 ? 1 : 0;
			}
		}
		int metropoles = 0;
		int comPatio = 0;
		int vilas = 0;
		int comRamal = 0;
		int aoLado = 0;
		for (Povoado no : nos) {
			if (no.tipo() == Tipo.METROPOLE) {
				metropoles++;
				comPatio += ferrovias.patios(no).isEmpty() ? 0 : 1;
			} else if (no.tipo() == Tipo.VILA) {
				vilas++;
				comRamal += ferrovias.ramal(no) != null ? 1 : 0;
				aoLado += ferrovias.aoLado(no) != null ? 1 : 0;
			}
		}
		Map<String, Object> contagem = new LinkedHashMap<>();
		contagem.put("linha_km", Math.round(metros[Papel.LINHA.ordinal()] / 100) / 10.0);
		contagem.put("ramal_km", Math.round(metros[Papel.RAMAL.ordinal()] / 100) / 10.0);
		contagem.put("patio_km", Math.round(metros[Papel.PATIO.ordinal()] / 100) / 10.0);
		contagem.put("patios", patios);
		contagem.put("metropoles_com_patio", comPatio);
		contagem.put("metropoles", metropoles);
		contagem.put("vilas_com_ramal", comRamal);
		contagem.put("vilas_ao_lado", aoLado);
		contagem.put("vilas", vilas);
		return contagem;
	}
}
