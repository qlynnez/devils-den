package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Acesso;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Classe;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Estacao;
import com.devilsden.ruinas.cidade.PlantaDoMetro.Linha;
import com.devilsden.ruinas.cidade.RegraDa2R;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Material;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Plano;

/**
 * O METRÔ DA 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026): a catraca no lugar da grade (◆), o portão de serviço, as máquinas
 * de bilhetes, o guichê e o portão sanfonado (◆). A PROVA DO LIMITE: na regra de antes (RegraDa2R), o plano é o de antes, coluna a coluna, e
 * com a 2R só mudam as células da linha de catracas (a grade vira a catraca, no mesmo lugar), o vidro da bilheteria (vira o guichê), as vagas
 * das peças novas (o ar vira a peça) e a soleira debaixo delas (a laje vira a calçada inteira); a catraca e o portão de serviço nunca fecham
 * a linha; o sanfonado nunca fecha a última entrada aberta da estação; a base 10 não oferece à decoração a célula de uma peça da 2R; cada
 * peça assenta no piso inteiro do plano (o chão que o ObrasDoMetro faz). As 12 metrópoles do PainelDeAnuncioTest. Nenhuma checagem é de tempo.
 */
class MetroDa2RTest {
	static final Set<Material> DA_2R = EnumSet.of(Material.CATRACA, Material.PORTAO_DE_SERVICO, Material.MAQUINA, Material.GUICHE, Material.SANFONADO);

	private static long chave(int x, int y, int z) {
		return ((long) x << 38) ^ ((long) (y & 0xFFF) << 26) ^ (z & 0x3FFFFFFL);
	}

	/** A última faixa que cobre o y (a ordem do plano), ou null. */
	static Faixa faixaEm(Coluna c, int y) {
		Faixa ultima = null;
		for (Faixa f : c.faixas()) {
			if (y >= f.y0() && y <= f.y1()) {
				ultima = f;
			}
		}
		return ultima;
	}

	/** As caixas de todas as estações e de todos os acessos da cidade (o retângulo de cada um, com folga). */
	private static List<int[]> caixas(PlantaDoMetro m) {
		List<int[]> l = new ArrayList<>();
		for (Estacao e : m.estacoes()) {
			l.add(PainelDeAnuncioTest.caixa(m, e));
		}
		for (Acesso a : m.acessos()) {
			l.add(new int[] {a.x0() - 12, a.z0() - 12, a.x1() + 12, a.z1() + 12});
		}
		return l;
	}

	/** As células da linha de catracas (onde a grade de antes ficava) e as do vidro da bilheteria: {x, y, z}. */
	private static Set<Long> trocadas(PlantaDoMetro m) {
		Set<Long> s = new HashSet<>();
		for (Estacao e : m.estacoes()) {
			Linha li = m.linhas().get(e.linha());
			if (li.classe() != Classe.FUNDA || e.baldeacao()) {
				continue;
			}
			int y = Math.floorDiv(e.topo(), 16);
			if (e.catracas()) {
				for (int ds : new int[] {-17, 17}) {
					for (int lado = -6; lado <= 6; lado += 2) {
						s.add(chave(li.x(e.s() + ds, lado), y + 10, li.z(e.s() + ds, lado)));
					}
				}
			}
			if (e.bilheteria()) {
				int lb = e.ladoDaBilheteria();
				int x = li.x(e.s() + 20 * lb, 5 * lb);
				int z = li.z(e.s() + 20 * lb, 5 * lb);
				s.add(chave(x, y + 11, z));
				s.add(chave(x, y + 12, z));
			}
		}
		return s;
	}

	/** As faixas de uma célula por bloco ({y: o material}), a última que vale em cada y (a ordem do plano). */
	private static Map<Integer, Faixa> porBloco(Coluna c) {
		Map<Integer, Faixa> m = new TreeMap<>();
		for (Faixa f : c.faixas()) {
			for (int y = f.y0(); y <= f.y1(); y++) {
				m.put(y, f);
			}
		}
		return m;
	}

	@Test
	void naRegraDeAntesOPlanoEOMesmoForaDasPecasDa2R() {
		int colunas = 0;
		int mudaram = 0;
		Map<String, Integer> trocas = new TreeMap<>();
		for (PlantaDoMetro m : PainelDeAnuncioTest.metros(6)) {
			Set<Long> trocadas = trocadas(m);
			for (int[] b : caixas(m)) {
				Plano hoje = PlanoDoMetro.doRetangulo(m, b[0], b[1], b[2], b[3]);
				Plano antes = RegraDa2R.naRegraDeAntes(() -> PlanoDoMetro.doRetangulo(m, b[0], b[1], b[2], b[3]));
				assertEquals(antes.colunas().size(), hoje.colunas().size());
				for (int i = 0; i < hoje.colunas().size(); i++) {
					Coluna h = hoje.colunas().get(i);
					Coluna a = antes.colunas().get(i);
					assertEquals(a.x(), h.x());
					assertEquals(a.z(), h.z());
					Map<Integer, Faixa> ph = porBloco(h);
					Map<Integer, Faixa> pa = porBloco(a);
					boolean mudou = false;
					Set<Integer> ys = new HashSet<>(ph.keySet());
					ys.addAll(pa.keySet());
					for (int y : ys) {
						Faixa fh = ph.get(y);
						Faixa fa = pa.get(y);
						Material mh = fh == null ? null : fh.material();
						Material ma = fa == null ? null : fa.material();
						if (mh == ma && (fh == null || fh.v() == fa.v())) {
							continue;
						}
						mudou = true;
						boolean troca = trocadas.contains(chave(h.x(), y, h.z()));
						Faixa cima = ph.get(y + 1);
						boolean soleira = mh == Material.CALCADA && cima != null && DA_2R.contains(cima.material())
								&& (ma == Material.LAJE_DE_CALCADA || ma == Material.BORDA);
						boolean naVaga = mh != null && DA_2R.contains(mh) && (ma == null || ma == Material.AR || ma == Material.LIMPAR_ACIMA);
						boolean daGrade = troca && mh == Material.CATRACA && ma == Material.GRADE;
						boolean doVidro = troca && mh == Material.GUICHE && (ma == Material.VIDRO_SUJO || ma == Material.VIDRO_QUEBRADO);
						assertTrue(soleira || naVaga || daGrade || doVidro, String.format(Locale.ROOT,
								"a coluna %d,%d mudou fora das peças da 2R em y %d: %s → %s", h.x(), h.z(), y, ma, mh));
						trocas.merge(daGrade ? "grade → catraca" : doVidro ? "vidro → guichê" : soleira ? "laje → soleira" : "ar → " + mh, 1, Integer::sum);
					}
					assertEquals(a.fundo(), h.fundo());
					colunas++;
					mudaram += mudou ? 1 : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do limite do metrô da 2R: %d colunas, %d mudaram, só nas peças da 2R: %s%n", colunas, mudaram,
				trocas);
		assertTrue(mudaram > 0 && trocas.getOrDefault("grade → catraca", 0) > 0 && trocas.getOrDefault("vidro → guichê", 0) > 0);
	}

	/** O plano das colunas de um retângulo, por (x, z). */
	private static Map<Long, Coluna> plano(PlantaDoMetro m, int[] b) {
		Map<Long, Coluna> l = new HashMap<>();
		for (Coluna c : PlanoDoMetro.doRetangulo(m, b[0], b[1], b[2], b[3]).colunas()) {
			l.put(chave(c.x(), 0, c.z()), c);
		}
		return l;
	}

	@Test
	void aCatracaEOPortaoDeServicoNuncaFechamALinha() {
		int linhas = 0;
		int catracas = 0;
		int servicos = 0;
		Map<Integer, Integer> estados = new TreeMap<>();
		Map<Integer, Integer> doServico = new TreeMap<>();
		for (PlantaDoMetro m : PainelDeAnuncioTest.metros(12)) {
			for (Estacao e : m.estacoes()) {
				Linha li = m.linhas().get(e.linha());
				if (li.classe() != Classe.FUNDA || e.baldeacao() || !e.catracas()) {
					continue;
				}
				Map<Long, Coluna> p = plano(m, PainelDeAnuncioTest.caixa(m, e));
				int y = Math.floorDiv(e.topo(), 16) + 10;
				for (int ds : new int[] {-17, 17}) {
					linhas++;
					int fechados = 0;
					int vaos = 0;
					for (int lado = -7; lado <= 7; lado++) {
						Coluna c = p.get(chave(li.x(e.s() + ds, lado), 0, li.z(e.s() + ds, lado)));
						Faixa f = c == null ? null : faixaEm(c, y);
						if (Math.abs(lado) % 2 == 0) {
							assertTrue(f != null && f.material() == Material.CATRACA, "a grade de antes ficou na linha: " + (f == null ? null : f.material()));
							catracas++;
							estados.merge(f.v() & 7, 1, Integer::sum);
						} else if (f != null && f.material() == Material.PORTAO_DE_SERVICO) {
							servicos++;
							doServico.merge(f.v() & 7, 1, Integer::sum);
							fechados += (f.v() & 7) == 0 ? 1 : 0;
						} else {
							assertTrue(f == null || f.material() == Material.AR, "o vão da catraca tem " + (f == null ? null : f.material()));
							vaos++;
						}
					}
					assertTrue(fechados <= 1 && vaos >= 6, "a linha de catracas fechou: " + vaos + " vãos livres");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as catracas: %d linhas, %d catracas (os estados 0 a 5: %s), %d portões de serviço (%s)%n", linhas, catracas,
				estados, servicos, doServico);
		assertTrue(linhas > 10 && servicos > 0);
		double inteiras = estados.getOrDefault(0, 0) / (double) catracas;
		assertTrue(inteiras > 0.2 && inteiras < 0.5, "a catraca inteira: " + inteiras);
	}

	@Test
	void oSanfonadoNuncaFechaAUltimaEntradaEAsFrequencias() {
		int acessos = 0;
		int comPortao = 0;
		int rasas = 0;
		int comCatracas = 0;
		int comMaquina = 0;
		int mezaninos = 0;
		int comMaquinas = 0;
		Map<Integer, Integer> estados = new TreeMap<>();
		for (PlantaDoMetro m : PainelDeAnuncioTest.metros(12)) {
			Map<Integer, List<Acesso>> porEstacao = new HashMap<>();
			for (Acesso a : m.acessos()) {
				porEstacao.computeIfAbsent(a.estacao(), k -> new ArrayList<>()).add(a);
				if (a.entulhado()) {
					continue;
				}
				acessos++;
				int[] pt = PlanoDoMetro.portaoDoAcesso(m, a);
				if (pt != null) {
					comPortao++;
					estados.merge(pt[0], 1, Integer::sum);
				}
				if (m.linhas().get(a.linha()).classe() == Classe.RASA) {
					rasas++;
					comCatracas += PlanoDoMetro.catracasDaRasa(m, a) > 0 ? 1 : 0;
					comMaquina += PlanoDoMetro.maquinaDaRasa(m, a) >= 0 ? 1 : 0;
				}
			}
			for (Map.Entry<Integer, List<Acesso>> e : porEstacao.entrySet()) {
				boolean aberto = false;
				boolean algum = false;
				for (Acesso a : e.getValue()) {
					if (a.entulhado()) {
						continue;
					}
					algum = true;
					int[] pt = PlanoDoMetro.portaoDoAcesso(m, a);
					aberto |= pt == null || !PlanoDoMetro.fecha(pt[0]);
				}
				assertTrue(!algum || aberto, "o sanfonado fechou a última entrada da estação " + e.getKey());
			}
			for (Estacao e : m.estacoes()) {
				if (m.linhas().get(e.linha()).classe() == Classe.FUNDA && !e.baldeacao()) {
					mezaninos++;
					comMaquinas += PlanoDoMetro.maquinasDoMezanino(m, e).isEmpty() ? 0 : 1;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o sanfonado em %d de %d acessos (os estados: %s); as catracas da rasa em %d de %d acessos da rasa, "
				+ "a máquina em %d; as máquinas em %d de %d mezaninos%n", comPortao, acessos, estados, comCatracas, rasas, comMaquina, comMaquinas, mezaninos);
		double fp = comPortao / (double) acessos;
		double fm = comMaquinas / (double) mezaninos;
		assertTrue(fp > 0.2 && fp < 0.5, "o sanfonado: " + fp);
		assertTrue(fm > 0.35 && fm < 0.8, "as máquinas do mezanino: " + fm);
		assertTrue(rasas == 0 || comCatracas > 0 && comMaquina > 0);
	}

	@Test
	void aBase10NaoOfereceACelulaDeUmaPecaDa2REAsPecasAssentam() {
		int chao = 0;
		int pecas = 0;
		Map<Material, Integer> porMaterial = new TreeMap<>();
		for (PlantaDoMetro m : PainelDeAnuncioTest.metros(6)) {
			for (int[] b : caixas(m)) {
				Map<Long, Coluna> p = plano(m, b);
				for (PlantaDoMetro.ChaoDoMetro c : m.chaoEm(b[0] + 2, b[1] + 2, b[2] - 2, b[3] - 2)) {
					Coluna col = p.get(chave(c.x(), 0, c.z()));
					for (int dy = 1; dy <= 2 && col != null; dy++) {
						Faixa f = faixaEm(col, c.y() + dy);
						assertTrue(f == null || !DA_2R.contains(f.material()), "a base 10 oferece a célula de " + (f == null ? null : f.material()) + " em "
								+ c);
					}
					chao++;
				}
				for (Coluna col : p.values()) {
					for (Map.Entry<Integer, Faixa> e : porBloco(col).entrySet()) {
						Faixa f = e.getValue();
						if (!DA_2R.contains(f.material())) {
							continue;
						}
						boolean deCima = f.material() == Material.MAQUINA && (f.v() >> 5 & 1) == 1 && (f.v() & 7) != 3
								|| f.material() == Material.GUICHE && (f.v() >> 2 & 1) == 1
								|| f.material() == Material.SANFONADO && (f.v() >> 5 & 3) > 0;
						if (deCima) {
							continue;
						}
						Faixa baixo = porBloco(col).get(e.getKey() - 1);
						Material mb = baixo == null ? null : baixo.material();
						boolean cheio = mb == Material.CALCADA || mb == Material.CONCRETO || mb == Material.CONCRETO_RACHADO
								|| (mb == Material.LAJE_DE_CALCADA || mb == Material.BORDA || mb == Material.LAJE_DE_CONCRETO) && baixo.v() == 2;
						assertTrue(cheio, String.format(Locale.ROOT, "%s em %d,%d,%d sem o piso inteiro embaixo (%s)", f.material(), col.x(), e.getKey(), col.z(), mb));
						pecas++;
						porMaterial.merge(f.material(), 1, Integer::sum);
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a base 10 com a 2R: %d células de chão, nenhuma com uma peça da 2R em cima; %d peças da 2R no piso inteiro %s%n",
				chao, pecas, porMaterial);
		assertTrue(chao > 1000 && pecas > 50);
	}
}
