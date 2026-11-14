package com.devilsden.dev;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.Ambiente;
import com.devilsden.decoracao.Interiores;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;

/**
 * O EPI DE PRONTIDÃO NAS GARAGENS DO MUNDO DO MEDIDOR (a autoauditoria final, a reverificação do integrador, 14/11/2026): as caminhadas da
 * medida cheia veem só 15 garagens dos bombeiros (14 distintas, 13 com o bloco, antes e depois do conserto: a amostra pequena não mostra o
 * conserto). Aqui, os quartéis do quadrado das caminhadas dos dois mundos do medidor (o VariedadeTest.mundo), cada garagem de 6 células ou
 * mais, com o conserto (o dado do cômodo, InterioresDaEmergencia.EPI_NA_GARAGEM) e na regra de antes da decoração: a fração cai e fica no
 * teto da lista (60%, com a folga de 2 desvios).
 */
class EpiDasGaragensDoMedidorTest {
	@Test
	void oEpiNasGaragensDosQuarteis() {
		int garagens = 0;
		int hoje = 0;
		int antes = 0;
		for (long sal : VariedadeTest.SAIS) {
			Rodovias r = VariedadeTest.mundo(sal);
			for (Planta pl : r.plantasPerto(0, 0, VariedadeTest.LADO, VariedadeTest.LADO)) {
				for (Predio p : pl.predios()) {
					if (p.tipo() != Predio.Tipo.BOMBEIROS) {
						continue;
					}
					Volume v = r.volume(p, pl.explosoes());
					List<com.devilsden.decoracao.Comodos.Comodo> cs = Interiores.comodos(p, v);
					Interiores.Mobiliado h = Interiores.mobiliado(p, v);
					Interiores.Mobiliado a = com.devilsden.decoracao.RegraDaAutoauditoria.naRegraDeAntes(() -> Interiores.mobiliado(p, v));
					for (int k = 0; k < cs.size() && k < h.ambientes().size(); k++) {
						if (h.ambientes().get(k) != Ambiente.GARAGEM_DOS_BOMBEIROS || cs.get(k).tamanho() < 6) {
							continue;
						}
						garagens++;
						hoje += temEpi(h, p, cs.get(k)) ? 1 : 0;
						antes += temEpi(a, p, cs.get(k)) ? 1 : 0;
					}
				}
			}
		}
		double fh = hoje / (double) garagens;
		double fa = antes / (double) garagens;
		System.out.printf(Locale.ROOT, "[medida] o EPI de prontidão nas garagens dos quartéis do mundo do medidor: %d garagens, %d com o bloco (%.1f%%); na regra de antes, "
				+ "%d (%.1f%%)%n", garagens, hoje, 100 * fh, antes, 100 * fa);
		assertTrue(garagens >= 100, "poucas garagens: " + garagens);
		assertTrue(fh <= 0.6 + 2 * Math.sqrt(0.6 * 0.4 / garagens), "o EPI acima do teto de 60%: " + fh);
		assertTrue(hoje < antes, "o conserto não baixou o EPI: " + hoje + " e " + antes);
	}

	/** A garagem tem o bloco do EPI de prontidão (o cabideiro ou a fila de kits)? */
	static boolean temEpi(Interiores.Mobiliado m, Predio p, com.devilsden.decoracao.Comodos.Comodo c) {
		for (Interiores.Movel mv : m.moveis()) {
			if (mv.mobilia() == Mobilia.EPI_DE_PRONTIDAO && c.contem(mv.x() - p.x0(), mv.z() - p.z0()) && Math.abs(mv.y() - p.piso() - c.y) <= 3) {
				return true;
			}
		}
		return false;
	}
}
