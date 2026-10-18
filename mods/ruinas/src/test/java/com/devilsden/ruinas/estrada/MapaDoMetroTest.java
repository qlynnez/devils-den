package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;

/**
 * O MAPA DO METRÔ (a decoração parte 3, a frente 1R, 18/10/2026; o dono: o mapa sem nenhuma letra): a faixa da linha feita da rede de
 * verdade. Em cada faixa (lida da esquerda para a direita de quem olha): um só "você está aqui", na estação dela; as estações da faixa são
 * as da linha em ordem (uma janela seguida da lista, num sentido ou no outro), com a baldeação onde a estação é baldeação; a longa mostra
 * todas (até 8) e a curta a de antes, esta e a de depois; o começo e o fim só nas pontas da linha. Nenhuma checagem é de tempo.
 */
class MapaDoMetroTest {
	@Test
	void aFaixaEAredeDeVerdade() {
		int faixas = 0;
		int longas = 0;
		for (PlantaDoMetro m : PainelDeAnuncioTest.metros(10)) {
			Map<String, List<PlanoDoMetro.ItemDaParte3>> porFaixa = new HashMap<>();
			for (PlanoDoMetro.ItemDaParte3 i : PlanoDoMetro.itensDaParte3(m)) {
				if (i.tipo().equals("mapa")) {
					porFaixa.computeIfAbsent(i.estacao() + "/" + i.rumo() + "/" + i.y(), k -> new ArrayList<>()).add(i);
				}
			}
			for (List<PlanoDoMetro.ItemDaParte3> f : porFaixa.values()) {
				faixas++;
				int rumo = f.get(0).rumo();
				// a esquerda de quem olha para a face (a face olha para o rumo): o rumo + 1 (no sentido do relógio)
				int[] esquerda = Sinalizacao.passo(rumo + 1);
				f.sort((a, b) -> Integer.compare(b.x() * esquerda[0] + b.z() * esquerda[1], a.x() * esquerda[0] + a.z() * esquerda[1]));
				Estacao e = m.estacoes().get(f.get(0).estacao());
				List<Estacao> linha = m.estacoesDa(e.linha());
				List<int[]> marcas = new ArrayList<>();
				int aqui = 0;
				for (PlanoDoMetro.ItemDaParte3 i : f) {
					int trecho = i.v() >> 2 & 3;
					int marca = i.v() >> 4 & 7;
					if (trecho != 0) {
						marcas.add(new int[] {trecho, marca});
						aqui += marca == 3 || marca == 4 ? 1 : 0;
					}
				}
				assertEquals(1, aqui, "a faixa sem o você está aqui (ou com dois): " + f.size() + " ladrilhos");
				assertTrue(f.size() == 3 || f.size() == 8, "o tamanho da faixa: " + f.size());
				int esperadas = f.size() == 8 ? Math.min(8, linha.size()) : Math.min(3, linha.size());
				if (f.size() == 3) {
					int k = linha.indexOf(e);
					esperadas = 1 + (k > 0 ? 1 : 0) + (k < linha.size() - 1 ? 1 : 0);
				} else {
					longas++;
				}
				assertEquals(esperadas, marcas.size(), "as estações da faixa");
				// a janela das estações, num sentido ou no outro, com a baldeação certa e o aqui nesta estação
				boolean achou = false;
				for (int sentido = -1; sentido <= 1 && !achou; sentido += 2) {
					List<Estacao> ordem = new ArrayList<>(linha);
					if (sentido < 0) {
						java.util.Collections.reverse(ordem);
					}
					for (int ini = 0; ini + marcas.size() <= ordem.size() && !achou; ini++) {
						boolean ok = true;
						for (int j = 0; j < marcas.size() && ok; j++) {
							Estacao q = ordem.get(ini + j);
							int marca = marcas.get(j)[1];
							boolean ehAqui = marca == 3 || marca == 4;
							boolean balde = marca == 2 || marca == 4;
							int trecho = marcas.get(j)[0];
							ok = ehAqui == q.equals(e) && balde == q.baldeacao() && (trecho == 2) == (ini + j == 0 && ordem.size() > 1)
									&& (trecho == 3) == (ini + j == ordem.size() - 1 && ordem.size() > 1);
						}
						achou = ok;
					}
				}
				assertTrue(achou, "a faixa não é uma janela da linha: " + marcas.size() + " de " + linha.size());
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o mapa do metrô em 10 metrópoles: %d faixas (%d longas), todas da rede de verdade%n", faixas, longas);
		assertTrue(faixas > 10, "faixas: " + faixas);
	}
}
