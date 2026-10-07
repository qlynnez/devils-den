package com.devilsden.dev.mapa;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.ruinas.povoado.Aeroportos.Classe;
import com.devilsden.ruinas.povoado.Aeroportos.Medidas;
import com.devilsden.ruinas.povoado.Aeroportos.Sitio;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * Os aeroportos (M4A1d) no mapa do /dd povoados, só pelo sítio (sem medir o chão): a cerca em azul-claro, a pista em
 * branco, o acesso tracejado até a cidade; e a contagem para o JSON (quantos, de que classe, as metrópoles grandes sem
 * lugar).
 */
public final class AeroportosNoMapa {
	public static final int CERCA = 0x8EC9F0;
	public static final int PISTA = 0xFFFFFF;

	private AeroportosNoMapa() {
	}

	/** Desenha os aeroportos do retângulo e devolve a contagem. */
	public static Map<String, Object> desenhar(Graphics2D g, Aeroportos aeroportos, List<Povoado> nos, int x0, int z0, int x1, int z1, int passo) {
		List<Sitio> sitios = aeroportos.sitiosPerto(x0, z0, x1, z1, 0, true);
		int regionais = 0;
		int internacionais = 0;
		for (Sitio s : sitios) {
			Medidas m = s.medidas();
			int[] c = s.cerca();
			g.setColor(new Color(CERCA));
			g.setStroke(new BasicStroke(Math.max(1.2F, 4.0F / passo)));
			g.fillRect((int) Math.floor((c[0] - x0) / (double) passo), (int) Math.floor((c[1] - z0) / (double) passo),
					Math.max(1, (c[2] - c[0] + 1) / passo), Math.max(1, (c[3] - c[1] + 1) / passo));
			int[] a = {s.x(-m.lp() / 2, 0), s.z(-m.lp() / 2, 0)};
			int[] b = {s.x(m.lp() / 2, 0), s.z(m.lp() / 2, 0)};
			g.setColor(new Color(PISTA));
			g.setStroke(new BasicStroke(Math.max(1.5F, (2.0F * m.meia() + 1) / passo)));
			g.drawLine((a[0] - x0) / passo, (a[1] - z0) / passo, (b[0] - x0) / passo, (b[1] - z0) / passo);
			Trecho t = s.acesso();
			Path2D.Double linha = new Path2D.Double();
			for (int i = 0; i < t.xs().length; i += 2) {
				double px = (t.xs()[i] - x0) / passo;
				double pz = (t.zs()[i] - z0) / passo;
				if (i == 0) {
					linha.moveTo(px, pz);
				} else {
					linha.lineTo(px, pz);
				}
			}
			g.setColor(new Color(CERCA));
			g.setStroke(new BasicStroke(Math.max(1.2F, 7.0F / passo), BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1, new float[] {4, 3}, 0));
			g.draw(linha);
			if (s.cx() >= x0 && s.cx() <= x1 && s.cz() >= z0 && s.cz() <= z1) {
				if (s.classe() == Classe.REGIONAL) {
					regionais++;
				} else {
					internacionais++;
				}
			}
		}
		int grandes = 0;
		int metropoles = 0;
		for (Povoado no : nos) {
			if (no.tipo() == Tipo.METROPOLE) {
				metropoles++;
				grandes += Aeroportos.tem(no) ? 1 : 0;
			}
		}
		Map<String, Object> contagem = new LinkedHashMap<>();
		contagem.put("aeroportos", regionais + internacionais);
		contagem.put("regionais", regionais);
		contagem.put("internacionais", internacionais);
		contagem.put("metropoles_grandes", grandes);
		contagem.put("metropoles", metropoles);
		contagem.put("motivos", Aeroportos.motivos());
		return contagem;
	}
}
