package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.RegraDa2R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * A CALÇADA DE CADA LOTE (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026; ◆): o pedaço de cada lote na rua da fachada dele, o
 * material sorteado lote a lote (o retalho, sem fila do mesmo material), as frequências (o cimentado de hoje o mais comum), a praça e a
 * rotatória de pedra portuguesa; a PROVA DO LIMITE: na regra de antes (RegraDa2R), nenhuma cidade tem a calçada dos lotes (a Estrada põe a
 * calçada de antes em toda coluna), e com a 2R só muda o bloco de CIMA da calçada (o material: a laje fica laje, o cubo fica cubo, na mesma
 * altura; o topo da calçada que todos leem pela conta, o Leito.topoDaCalcada, é o de antes). O mundo 11 no chão de relevo. Nenhuma checagem
 * é de tempo.
 */
class CalcadaDosLotesTest {
	@Test
	void cadaLoteComOMaterialDeleEORetalho() {
		Rodovias r = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(r);
		Map<String, Integer> materiais = new TreeMap<>();
		int pedacos = 0;
		int filas = 0;
		int maiorFila = 0;
		int colunas = 0;
		int doLote = 0;
		for (Povoado c : cs) {
			CalcadaDosLotes cl = CalcadaDosLotes.da(r, c);
			List<Trecho> ruas = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			for (Map.Entry<Integer, Integer> e : cl.contagem().entrySet()) {
				materiais.merge(nome(e.getKey()), e.getValue(), Integer::sum);
				pedacos += e.getValue();
			}
			for (Trecho t : ruas) {
				for (int lado = -1; lado <= 1; lado += 2) {
					List<double[]> ps = cl.pedacos(t, lado);
					int fila = 0;
					double ultimo = Double.NaN;
					for (double[] p : ps) {
						assertTrue(p[0] < p[1] && p[0] < t.comprimento() && p[1] > 0, "o pedaço fora da rua: " + p[0] + ".." + p[1]);
						fila = p[2] == ultimo ? fila + 1 : 1;
						ultimo = p[2];
						maiorFila = Math.max(maiorFila, fila);
						filas += fila >= 5 ? 1 : 0;
					}
					// coluna a coluna, o material que a Estrada vai pôr (o meio-fio e a de dentro)
					int ux = Integer.signum(t.b().x() - t.a().x());
					int uz = Integer.signum(t.b().z() - t.a().z());
					int oF = (int) Math.ceil(t.via().meiaPista);
					for (int s = 0; s < t.comprimento(); s += 3) {
						int x = t.a().x() + ux * s - uz * lado * oF;
						int z = t.a().z() + uz * s + ux * lado * oF;
						Leito l = Leito.em(ruas, x, z);
						if (l == null || l.rua() != t || l.faixa() != Leito.Faixa.CALCADA) {
							continue;
						}
						colunas++;
						int[] m = cl.material(t, l.estacao(), l.lado(), x, z, 1);
						if (m != null) {
							doLote++;
							assertTrue(m[0] >= 0 && m[0] <= 20 && m[1] >= 0 && m[1] <= 3, "o material: " + m[0] + "/" + m[1]);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a calçada de cada lote nas 5 cidades: %d lotes (%s); a maior fila do mesmo material %d, %d filas de 5 ou "
				+ "mais; %d colunas de calçada conferidas, %d no material de um lote (o resto, o cimentado de hoje)%n", pedacos, materiais, maiorFila, filas,
				colunas, doLote);
		double cimentado = materiais.getOrDefault("cimentado", 0) / (double) pedacos;
		assertTrue(cimentado > 0.2 && cimentado < 0.55, "o cimentado: " + cimentado);
		assertTrue(materiais.size() >= 7, "os materiais: " + materiais.keySet());
		// a calçada do lote só na frente dos prédios (o vão, o terreno e a praça ficam com a de hoje) e o cimentado é o de hoje
		assertTrue(doLote > colunas / 6, "a calçada dos lotes quase não aparece: " + doLote + " de " + colunas);
	}

	private static String nome(int m) {
		if (m == CalcadaDosLotes.CIMENTADO) {
			return "cimentado";
		}
		if (m < 12) {
			return "ladrilho";
		}
		return switch (m) {
			case CalcadaDosLotes.PEDRA_ONDAS, CalcadaDosLotes.PEDRA_GEOMETRICA -> "pedra portuguesa";
			case CalcadaDosLotes.LAJOTA -> "lajota";
			case CalcadaDosLotes.CACO -> "caco";
			case CalcadaDosLotes.CONCRETO -> "concreto com junta";
			default -> "terra";
		};
	}

	@Test
	void naRegraDeAntesACalcadaDeAntesEOTopoIgual() {
		Rodovias r = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(r);
		int conferidas = 0;
		for (Povoado c : cs) {
			// na regra de antes, a Estrada não acha a calçada dos lotes em nenhum chunk da cidade
			List<CalcadaDosLotes> antes = RegraDa2R.naRegraDeAntes(() -> CalcadaDosLotes.perto(r, c.x(), c.z()));
			assertTrue(antes.isEmpty(), "a calçada dos lotes na regra de antes");
			List<CalcadaDosLotes> hoje = CalcadaDosLotes.perto(r, c.x(), c.z());
			assertTrue(!hoje.isEmpty(), "a cidade sem a calçada dos lotes");
			// o topo da calçada pela conta (o que a Sinalizacao, o LixoNasRuas e o NaCalcada leem) não depende da 2R
			List<Trecho> ruas = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			for (Trecho t : ruas.subList(0, Math.min(40, ruas.size()))) {
				for (int s = 2; s < t.comprimento() - 2; s += 7) {
					double h = r.greide().altura(t, s);
					int x = t.a().x() + Integer.signum(t.b().x() - t.a().x()) * s;
					int z = t.a().z() + Integer.signum(t.b().z() - t.a().z()) * s;
					double topo = Leito.topoDaCalcada(r.desgaste(), x, z, h);
					double topoAntes = RegraDa2R.naRegraDeAntes(() -> Leito.topoDaCalcada(r.desgaste(), x, z, h));
					assertEquals(topoAntes, topo, 0.0);
					conferidas++;
				}
			}
		}
		// a forma: a laje do lote é uma laje de baixo do jogo (a decoração e a sapata a reconhecem), o bloco do lote é o cubo
		assertTrue(net.minecraft.world.level.block.SlabBlock.class.isAssignableFrom(com.devilsden.ruinas.bloco.LajeDaCalcadaDoLote.class));
		assertTrue(!net.minecraft.world.level.block.SlabBlock.class.isAssignableFrom(com.devilsden.ruinas.bloco.CalcadaDoLote.class));
		System.out.printf(Locale.ROOT, "[medida] a prova da calçada: na regra de antes, nenhuma cidade com a calçada dos lotes; o topo da calçada pela conta "
				+ "igual em %d colunas; a laje do lote é laje, o bloco é cubo%n", conferidas);
	}

	@Test
	void aPracaEARotatoriaDePedraPortuguesa() {
		int pracas = 0;
		int deVila = 0;
		int rotatorias = 0;
		int deRotatoria = 0;
		Map<Integer, Integer> desenhos = new TreeMap<>();
		for (long semente = 1; semente <= 2000; semente++) {
			long s = Povoados.mistura(semente);
			int p = CalcadaDosLotes.pedraDaPraca(s);
			int q = CalcadaDosLotes.pedraDaRotatoria(s ^ 0x5EED);
			pracas++;
			rotatorias++;
			deVila += p >= 0 ? 1 : 0;
			deRotatoria += q >= 0 ? 1 : 0;
			if (p >= 0) {
				desenhos.merge(p, 1, Integer::sum);
			}
		}
		double fp = deVila / (double) pracas;
		double fr = deRotatoria / (double) rotatorias;
		System.out.printf(Locale.ROOT, "[medida] a pedra portuguesa: em %.0f%% das praças da vila (as ondas e a geométrica: %s) e em %.0f%% das rotatórias%n",
				100 * fp, desenhos, 100 * fr);
		assertTrue(fp > 0.25 && fp < 0.35 && fr > 0.25 && fr < 0.35);
		assertTrue(RegraDa2R.naRegraDeAntes(() -> CalcadaDosLotes.pedraDaPraca(Povoados.mistura(7))) < 0);
	}
}
