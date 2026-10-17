package com.devilsden.ruinas.energia;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS LINHAS DE ALTA TENSÃO (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 D, as frequências e as provas): no
 * mundo 11 (o do HashDeAntes, com tudo), as rodovias de uma região de 24 × 24 km e as perto das metrópoles das 16 × 16 células: os km de
 * rodovia com a linha ao lado (o alvo de 15 a 35%, o teto de 45%), um lado só por linha, nenhuma torre no alcance de um sítio (os de antes e
 * as subestações das outras cidades), nem perto de outra via, nem dentro de uma cidade; os estados das torres (a partida e a só com as
 * pernas no teto de 15%) e dos vãos (sem cabo no teto de 30%); cada meio-vão esticado para uma torre de pé; a ponta com subestação liga na
 * chegada dela; o custo (só impresso).
 */
class LinhasTest {
	static List<Trecho> rodovias(Rodovias r) {
		Map<Long, Trecho> trechos = new TreeMap<>();
		for (Trecho t : r.povoados().trechosPerto(0, 0, 24000, 24000, 0)) {
			if (!t.rua() && !t.ferrovia()) {
				trechos.put(t.semente(), t);
			}
		}
		for (int cx = 0; cx < 16; cx++) {
			for (int cz = 0; cz < 16; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				int a = m.raio() + 420;
				for (Trecho t : r.povoados().trechosPerto(m.x() - a, m.z() - a, m.x() + a, m.z() + a, 0)) {
					if (!t.rua() && !t.ferrovia()) {
						trechos.put(t.semente(), t);
					}
				}
			}
		}
		return new ArrayList<>(trechos.values());
	}

	@Test
	void asLinhasDoMundo11() {
		long t0 = System.nanoTime();
		Rodovias r = HashDeAntes.comTudo();
		LinhasDoMundo mundo = LinhasDoMundo.de(r);
		LinhasDeTransmissao conta = mundo.conta();
		double km = 0;
		double kmComLinha = 0;
		int linhas = 0;
		int torres = 0;
		int comSubestacao = 0;
		int ligadas = 0;
		Map<String, Integer> estados = new TreeMap<>();
		Map<String, Integer> vaos = new TreeMap<>();
		List<Trecho> rodovias = rodovias(r);
		for (Trecho t : rodovias) {
			km += t.comprimento() / 1000;
			LinhasDeTransmissao.Linha l = mundo.linha(t);
			if (l == null) {
				continue;
			}
			linhas++;
			kmComLinha += LinhasDeTransmissao.comprimento(l) / 1000;
			for (int i = 0; i < l.torres().size(); i++) {
				LinhasDeTransmissao.Torre tr = l.torres().get(i);
				torres++;
				estados.merge(tr.estado().name(), 1, Integer::sum);
				Povoados.Posicao p = Povoados.posicao(t, tr.x() + 0.5, tr.z() + 0.5);
				assertTrue(Math.signum(p.lado()) == l.lado(), "a torre do outro lado da rodovia");
				assertTrue(Math.abs(p.lado()) >= 24, "a torre perto da pista: " + p.lado());
				int[] q = TorresDaLinha.retangulo(tr.x(), tr.z(), tr.giro());
				assertTrue(!com.devilsden.ruinas.militar.BasesDoMundo.de(r).reservado(q[0], q[1], q[2], q[3]) && !r.presidios().reservado(q[0], q[1], q[2], q[3])
						&& !com.devilsden.ruinas.industria.IndustriasDoMundo.de(r, r.vulcoes()).reservado(q[0], q[1], q[2], q[3]), "a torre num sítio de antes");
				for (Povoado c : r.povoados().nosPerto(tr.x(), tr.z(), 2)) {
					if (c.tipo() == Povoados.Tipo.METROPOLE || c.tipo() == Povoados.Tipo.VILA) {
						assertTrue(c.distancia(tr.x(), tr.z()) > c.raio() + 20, "a torre dentro da cidade");
					}
				}
				if (i + 1 < l.torres().size() && !tr.fimDaSequencia() && tr.dePe() && l.torres().get(i + 1).dePe()) {
					vaos.merge(conta.vao(t, Math.min(tr.indice(), l.torres().get(i + 1).indice())).name(), 1, Integer::sum);
				}
				for (FichaDosFios.Fio f : conta.cabos(l, i)) {
					if (f.confere()) {
						boolean achou = false;
						for (LinhasDeTransmissao.Torre o : l.torres()) {
							int[] alto = TorresDaLinha.ponta(o);
							achou |= alto[0] == f.cx() && alto[1] == f.cy() && alto[2] == f.cz() && o.dePe();
						}
						assertTrue(achou, "o meio-vão esticado para uma torre que não está de pé");
					}
				}
			}
			for (SubestacoesDasCidades.Sitio s : new SubestacoesDasCidades.Sitio[] {l.deA(), l.deB()}) {
				if (s == null) {
					continue;
				}
				comSubestacao++;
				int k = s == l.deA() ? 0 : l.torres().size() - 1;
				ligadas += conta.cabos(l, k).stream().anyMatch(f -> !f.confere() && f.tb() == 1) ? 1 : 0;
			}
		}
		int caidas = estados.getOrDefault("PARTIDA", 0) + estados.getOrDefault("SO_AS_PERNAS", 0);
		int vaosTodos = vaos.values().stream().mapToInt(Integer::intValue).sum();
		System.out.printf(Locale.ROOT, "[medida] as linhas no mundo 11: %d rodovias, %.0f km; %d linhas, %.1f km com linha (%.1f%%: o alvo de 15 a 35%%, o teto de "
				+ "45%%); %d torres %s (%.1f%% caídas, teto 15%%); os vãos %s (%.1f%% sem cabo, teto 30%%); %d pontas com subestação, %d ligadas na chegada;"
				+ " %.1f s%n", rodovias.size(), km, linhas, kmComLinha, 100 * kmComLinha / km, torres, estados, 100.0 * caidas / Math.max(1, torres), vaos,
				100.0 * vaos.getOrDefault("SEM_CABO", 0) / Math.max(1, vaosTodos), comSubestacao, ligadas, (System.nanoTime() - t0) / 1e9);
		assertTrue(linhas > 10, "poucas linhas: " + linhas);
		assertTrue(kmComLinha / km >= 0.10 && kmComLinha / km <= 0.45, "os km com linha: " + kmComLinha / km);
		assertTrue(caidas <= 0.15 * torres, "torres caídas demais: " + estados);
		assertTrue(vaos.getOrDefault("SEM_CABO", 0) <= 0.3 * vaosTodos, "vãos sem cabo demais: " + vaos);
		assertTrue(ligadas >= 0.8 * comSubestacao, "as pontas com subestação sem ligar: " + ligadas + " de " + comSubestacao);
	}

	/** O material da obra na célula local (u, y, v); NADA fora dela. */
	static Material em(Obra.Pronta o, int u, int y, int v) {
		short[] coluna = o.coluna(u, v);
		if (coluna != null) {
			for (int i = 0; i < coluna.length; i += 2) {
				if (coluna[i] == y) {
					return Obra.material(coluna[i + 1] & 0xFFFF);
				}
			}
		}
		return Material.NADA;
	}

	/**
	 * OS CABOS PRENDEM NA OBRA (a revisão da 1E, 17/10/2026): em cada giro (o reto em x e em z, as duas diagonais), de pé (a inteira e a sem um
	 * braço) e nas alturas da linha, a torre desenhada tem a PONTA_DA_TORRE onde a conta põe o BE dos cabos (TorresDaLinha.ponta) e uma
	 * CORRENTE em cada ponta de condutor (TorresDaLinha.pontas): nenhum cabo preso no ar. Antes, o Obra.suporte tirava o mastro solto (com a
	 * ponta: nenhum cabo no jogo) e as vigas da diagonal, que só se tocam pelos cantos.
	 */
	@Test
	void osCabosPrendemNaObra() {
		int conferidas = 0;
		for (int giro = 0; giro < 4; giro++) {
			for (LinhasDeTransmissao.EstadoDaTorre e : new LinhasDeTransmissao.EstadoDaTorre[] {LinhasDeTransmissao.EstadoDaTorre.INTEIRA,
					LinhasDeTransmissao.EstadoDaTorre.SEM_BRACO}) {
				for (int h : new int[] {LinhasDeTransmissao.ALTURA, LinhasDeTransmissao.ALTURA + LinhasDeTransmissao.ALTURA_MAIS}) {
					LinhasDeTransmissao.Torre t = new LinhasDeTransmissao.Torre(1000 + giro, 2000 - giro, 70, h, 0, giro, e, giro, false);
					Colocada c = TorresDaLinha.colocada(t);
					int[] p = TorresDaLinha.ponta(t);
					int[] uv = c.local(p[0], p[2]);
					String onde = "a torre " + e + " de giro " + giro + " e altura " + h;
					assertTrue(em(c.obra(), uv[0], p[1] - c.y0(), uv[1]) == Material.PONTA_DA_TORRE, onde + ": sem a ponta do mastro (o BE dos cabos)");
					List<double[]> pontas = TorresDaLinha.pontas(t);
					for (int k = 0; k < pontas.size(); k++) {
						double[] q = pontas.get(k);
						if (q == null) {
							continue;
						}
						int[] w = c.local((int) Math.floor(q[0]), (int) Math.floor(q[2]));
						Material m = em(c.obra(), w[0], (int) Math.floor(q[1]) - c.y0(), w[1]);
						assertTrue(m == (k == 0 ? Material.PONTA_DA_TORRE : Material.CORRENTE), onde + ": o cabo " + k + " preso em " + m);
						conferidas++;
					}
					if (giro >= 2) {
						assertTrue(c.obra().colunas().length > 0 && contar(c.obra(), Material.VIGA_DIAGONAL) >= 10, onde + ": sem as vigas da diagonal");
					}
				}
			}
		}
		assertTrue(conferidas > 60, "pontas conferidas: " + conferidas);
	}

	private static int contar(Obra.Pronta o, Material m) {
		int n = 0;
		for (short[] coluna : o.colunas()) {
			if (coluna == null) {
				continue;
			}
			for (int i = 0; i < coluna.length; i += 2) {
				n += Obra.material(coluna[i + 1] & 0xFFFF) == m ? 1 : 0;
			}
		}
		return n;
	}
}
