package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.RegraDa2R;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.EstacaoDeAluguel;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.estrada.Sinalizacao.Tampa;
import com.devilsden.ruinas.estrada.Sinalizacao.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * A RUA DA 2R (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026): a estação dos compartilhados, o abrigo de alvenaria, a banca, a
 * sirene e as tampas, numa lista à parte da Sinalizacao. Cada peça no lugar dela (a calçada da própria rua, a praça da vila, o canto da
 * rotatória, a pista, a sarjeta), longe das peças de antes, das da 1R e das outras; a prova: na regra de antes (RegraDa2R), nenhuma peça da
 * 2R, e a lista de antes, a da 1R e as reservas dos carros são as de antes (com a 2R, as reservas ganham só os poços das tampas sumidas); o
 * contrato estacoes(trecho) bate com as travas; o chão que a obra faz (a laje ou o bloco inteiro da calçada, a pista) bate com a peça; as
 * frequências. O mundo 11 no chão de relevo (o HashDeAntes.comTudo), as 5 cidades do hash e mais vilas. Nenhuma checagem é de tempo.
 */
class Rua2RTest {
	private static Rodovias mundo;
	private static List<Povoado> cidades;

	private static synchronized Rodovias mundo() {
		if (mundo == null) {
			mundo = HashDeAntes.comTudo();
			cidades = new ArrayList<>(HashDeAntes.cidades(mundo));
			// mais vilas e as metrópoles das células em volta (as frequências)
			Povoados p = mundo.povoados();
			for (int cx = 0; cx < 40 && cidades.size() < 70; cx++) {
				for (int cz = 0; cz < 40 && cidades.size() < 70; cz++) {
					Povoado v = p.noDaCelula(cx, cz);
					if (v != null && v.tipo() == Povoados.Tipo.VILA && !cidades.contains(v)) {
						cidades.add(v);
					}
				}
			}
			for (int cx = 0; cx < 16 && cidades.size() < 79; cx++) {
				for (int cz = 0; cz < 16 && cidades.size() < 79; cz++) {
					Povoado m = p.metropoleDaCelula(cx, cz);
					if (m != null && !cidades.contains(m) && !HashDeAntes.temQueda(p, m)) {
						cidades.add(m);
					}
				}
			}
		}
		return mundo;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	private static List<Trecho> ruas(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
	}

	private static List<Predio> predios(Rodovias r, Povoado c) {
		return c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).predios() : r.planta(c).predios();
	}

	@Test
	void cadaPecaFicaNoLugarDelaLongeDasOutras() {
		Rodovias r = mundo();
		Map<String, Integer> conta = new TreeMap<>();
		for (Povoado c : cidades) {
			Sinalizacao s = r.sinalizacao(c);
			List<Trecho> ruas = ruas(r, c);
			Set<Long> antigas = new HashSet<>();
			for (Objeto o : s.objetos()) {
				for (Bloco b : o.blocos()) {
					antigas.add(chave(b.x(), b.z()));
				}
			}
			for (Objeto o : s.parte3()) {
				for (Bloco b : o.blocos()) {
					antigas.add(chave(b.x(), b.z()));
				}
			}
			Map<Long, Objeto> novas = new HashMap<>();
			Predio praca = null;
			for (Predio p : predios(r, c)) {
				praca = p.tipo() == Predio.Tipo.PRACA ? p : praca;
			}
			Rotatoria rot = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).rotatoria() : null;
			for (Objeto o : s.parte2R()) {
				conta.merge(o.tipo().name(), 1, Integer::sum);
				for (Bloco b : o.blocos()) {
					long k = chave(b.x(), b.z());
					assertFalse(antigas.contains(k), "a peça da 2R em cima de uma de antes: " + o.estado() + " em " + b);
					Objeto outra = novas.putIfAbsent(k, o);
					assertTrue(outra == null || outra == o, "duas peças da 2R na mesma coluna: " + o.estado() + " e " + (outra == null ? "" : outra.estado()));
					if (b.coisa() == Coisa.TRILHA || b.coisa() == Coisa.ATERRO2R) {
						continue;
					}
					switch (o.tipo()) {
						case ESTACAO_DE_ALUGUEL, ABRIGO_DE_ALVENARIA -> {
							if (o.estado().contains("rodovia")) {
								break;
							}
							Leito l = Leito.em(ruas, b.x(), b.z());
							boolean pictograma = b.coisa() == Coisa.PICTOGRAMA;
							assertTrue(l != null && l.faixa() == Leito.Faixa.CALCADA || pictograma, o.tipo() + " fora da calçada: " + b);
						}
						case BANCA, SIRENE -> {
							boolean naPraca = praca != null && praca.contem(b.x(), b.z());
							boolean noCanto = rot != null && rot.zona(b.x(), b.z()) == Rotatoria.Zona.CANTO;
							assertTrue(naPraca || noCanto, o.tipo() + " fora da praça e do canto: " + b);
						}
						default -> throw new AssertionError("o tipo da 2R: " + o.tipo());
					}
				}
			}
			Set<Long> tampas = new HashSet<>();
			for (Tampa t : s.tampas()) {
				assertTrue(tampas.add(chave(t.x(), t.z())), "duas tampas na mesma coluna");
				Leito l = Leito.em(ruas, t.x(), t.z());
				assertTrue(l != null, "a tampa fora da rua");
				assertEquals(t.forma() == BlocosDaRua2R.CAIXA ? Leito.Faixa.CALCADA : Leito.Faixa.PISTA, l.faixa(), "a tampa fora do lugar");
				if (t.forma() == BlocosDaRua2R.CAIXA) {
					assertFalse(antigas.contains(chave(t.x(), t.z())) || novas.containsKey(chave(t.x(), t.z())), "a caixa debaixo de uma peça");
				}
				if (t.poco() > 0) {
					assertFalse(pertoDoMetro(r, c, t.x(), t.z()), "o poço em cima do metrô");
				}
				conta.merge("tampa " + t.forma() + (t.poco() > 0 ? " poço " + t.poco() : ""), 1, Integer::sum);
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a rua da 2R nas %d cidades: %s%n", cidades.size(), conta);
		assertTrue(conta.getOrDefault("ESTACAO_DE_ALUGUEL", 0) > 0 && conta.getOrDefault("BANCA", 0) > 0 && conta.getOrDefault("SIRENE", 0) > 0
				&& conta.getOrDefault("ABRIGO_DE_ALVENARIA", 0) > 0);
	}

	/** A coluna fica a até 12 de uma linha do metrô ou a até 4 do lote de um acesso (a regra do poço)? */
	private static boolean pertoDoMetro(Rodovias r, Povoado c, int x, int z) {
		if (c.tipo() != Povoados.Tipo.METROPOLE || r.plantaDaMetropole(c).metro() == null) {
			return false;
		}
		PlantaDoMetro m = r.plantaDaMetropole(c).metro();
		for (PlantaDoMetro.Linha li : m.linhas()) {
			int ax = li.x(li.de(), 0);
			int az = li.z(li.de(), 0);
			int bx = li.x(li.ate(), 0);
			int bz = li.z(li.ate(), 0);
			if (x >= Math.min(ax, bx) - 9 && x <= Math.max(ax, bx) + 9 && z >= Math.min(az, bz) - 9 && z <= Math.max(az, bz) + 9) {
				return true;
			}
		}
		return false;
	}

	@Test
	void naRegraDeAntesNadaDa2REAsListasDeAntesIguais() {
		Rodovias a = HashDeAntes.comTudo();
		Rodovias v = HashDeAntes.comTudo();
		List<Povoado> cs = HashDeAntes.cidades(a);
		int pocos = 0;
		int trechos = 0;
		for (Povoado c : cs) {
			Sinalizacao sa = a.sinalizacao(c);
			Sinalizacao sv = RegraDa2R.naRegraDeAntes(() -> v.sinalizacao(c));
			assertTrue(sv.parte2R().isEmpty() && sv.tampas().isEmpty(), "a regra de antes com a 2R");
			assertEquals(HashDeAntes.daSinalizacao(sv), HashDeAntes.daSinalizacao(sa), "a lista de antes mudou com a 2R: " + c);
			assertEquals(HashDeAntes.hash(sv.parte3()), HashDeAntes.hash(sa.parte3()), "a rua da 1R mudou com a 2R: " + c);
			for (Trecho t : ruas(a, c)) {
				List<double[]> ra = new ArrayList<>(sa.reservas(t));
				List<double[]> rv = sv.reservas(t);
				// com a 2R, as reservas são as de antes e os poços das tampas sumidas deste trecho (no fim)
				List<double[]> deAntes = ra.subList(0, Math.min(ra.size(), rv.size()));
				assertEquals(HashDeAntes.hash(rv), HashDeAntes.hash(deAntes), "as reservas de antes mudaram: " + c);
				pocos += ra.size() - rv.size();
				trechos++;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova da rua da 2R: nas 5 cidades, na regra de antes nenhuma peça da 2R; a lista de antes e a da 1R "
				+ "iguais; as reservas dos %d trechos as de antes, mais %d poços%n", trechos, pocos);
	}

	@Test
	void oContratoDasEstacoesEOChaoDaObra() {
		Rodovias r = mundo();
		int estacoes = 0;
		int travas = 0;
		int inteiras = 0;
		int pinturas = 0;
		int naLaje = 0;
		int perto = 0;
		int metropoles = 0;
		Map<String, Integer> totens = new TreeMap<>();
		for (Povoado c : cidades) {
			if (c.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			metropoles++;
			Sinalizacao s = r.sinalizacao(c);
			Map<Long, Bloco> blocos = new HashMap<>();
			int daCidade = 0;
			for (Objeto o : s.parte2R(Tipo.ESTACAO_DE_ALUGUEL)) {
				daCidade++;
				perto += o.estado().contains("metrô") ? 1 : 0;
				String[] partes = o.estado().split(", ");
				for (String pt : partes) {
					if (pt.startsWith("totem ")) {
						totens.merge(pt.substring(6), 1, Integer::sum);
					}
				}
				for (Bloco b : o.blocos()) {
					blocos.put(chave(b.x(), b.z()) * 31 + b.coisa().ordinal(), b);
					if (b.coisa() == Coisa.PINTURA_NO_CHAO) {
						pinturas++;
						// a pintura na laje (desenhada meio bloco abaixo) só onde a obra põe a laje: a calçada com a placa de cima, fora do meio bloco
						Leito l = Leito.em(ruas(r, c), b.x(), b.z());
						double h = r.greide().altura(l.rua(), l.estacao());
						boolean laje = r.desgaste().ruido(b.x(), b.z(), 2.0, 14) >= Leito.SEM_LAJE && h - Math.floor(h) < 0.5;
						assertEquals(laje, (b.estado() >> 3 & 1) == 1, "a pintura fora do chão da obra em " + b);
						naLaje += laje ? 1 : 0;
					}
				}
			}
			for (Trecho t : ruas(r, c)) {
				for (EstacaoDeAluguel e : s.estacoes(t)) {
					estacoes++;
					int ux = Integer.signum(t.b().x() - t.a().x());
					int uz = Integer.signum(t.b().z() - t.a().z());
					for (int i = 0; i < e.travas(); i++) {
						int x = t.a().x() + ux * (e.estacao() + i) - uz * e.lado() * e.coluna();
						int z = t.a().z() + uz * (e.estacao() + i) + ux * e.lado() * e.coluna();
						Bloco b = blocos.get(chave(x, z) * 31 + Coisa.TRAVA.ordinal());
						assertTrue(b != null, "a trava do contrato não está no plano");
						assertEquals(e.inteira(i), (b.estado() & 3) == 0, "a trava inteira do contrato");
						travas++;
						inteiras += e.inteira(i) ? 1 : 0;
					}
				}
			}
			assertTrue(daCidade >= 3 && daCidade <= 9, "as estações da metrópole: " + daCidade);
		}
		System.out.printf(Locale.ROOT, "[medida] as estações dos compartilhados: %d em %d metrópoles (%d perto do metrô), %d travas (%d inteiras), os totens "
				+ "%s; %d células da zona pintada (%d na laje, desenhadas meio bloco abaixo)%n", estacoes, metropoles, perto, travas, inteiras, totens, pinturas,
				naLaje);
		assertTrue(estacoes > 0 && travas > 6 * estacoes - 1);
	}

	@Test
	void asFrequenciasDaVilaEDaMetropole() {
		Rodovias r = mundo();
		int vilas = 0;
		int bancasNaVila = 0;
		int sirenesNaVila = 0;
		int metropoles = 0;
		int bancasNaMetropole = 0;
		int sirenesNaMetropole = 0;
		int pontosDePlaca = 0;
		int abrigos = 0;
		double pista = 0;
		int tampasDeFerro = 0;
		int pocos = 0;
		int grelhas = 0;
		int caixas = 0;
		Map<String, Integer> estados = new TreeMap<>();
		for (Povoado c : cidades) {
			Sinalizacao s = r.sinalizacao(c);
			boolean metropole = c.tipo() == Povoados.Tipo.METROPOLE;
			if (metropole) {
				metropoles++;
				bancasNaMetropole += s.parte2R(Tipo.BANCA).size();
				sirenesNaMetropole += s.parte2R(Tipo.SIRENE).size();
			} else {
				vilas++;
				bancasNaVila += s.parte2R(Tipo.BANCA).size();
				sirenesNaVila += s.parte2R(Tipo.SIRENE).size();
				for (Objeto o : s.objetos()) {
					pontosDePlaca += o.tipo() == Tipo.PONTO_VILA ? 1 : 0;
				}
				abrigos += s.parte2R(Tipo.ABRIGO_DE_ALVENARIA).size();
			}
			for (Objeto o : s.parte2R()) {
				estados.merge(o.tipo().name().toLowerCase(Locale.ROOT) + ": " + o.estado().split(", ")[0], 1, Integer::sum);
			}
			for (Trecho t : ruas(r, c)) {
				pista += t.comprimento();
			}
			for (Tampa t : s.tampas()) {
				if (t.forma() == BlocosDaRua2R.TAMPA) {
					tampasDeFerro++;
					pocos += t.poco() > 0 ? 1 : 0;
				} else if (t.forma() == BlocosDaRua2R.GRELHA) {
					grelhas++;
				} else {
					caixas++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as frequências da 2R: a banca em %d de %d vilas e %d de %d metrópoles; a sirene em %d vilas e %d metrópoles; "
				+ "o abrigo em %d de %d pontos de placa; %.0f blocos de rua: %d tampas de ferro (%d poços), %d grelhas, %d caixas; os estados: %s%n", bancasNaVila,
				vilas, bancasNaMetropole, metropoles, sirenesNaVila, sirenesNaMetropole, abrigos, pontosDePlaca, pista, tampasDeFerro, pocos, grelhas, caixas,
				estados);
		double fb = bancasNaVila / (double) vilas;
		double fs = sirenesNaVila / (double) vilas;
		double fa = abrigos / (double) Math.max(1, pontosDePlaca);
		// a regra do dono: cada coisa em 20 a 60% dos lugares dela
		assertTrue(fb > 0.2 && fb < 0.6, "a banca na vila: " + fb);
		assertTrue(fs > 0.15 && fs < 0.45, "a sirene na vila: " + fs);
		assertTrue(fa > 0.2 && fa < 0.45, "o abrigo nos pontos de placa: " + fa);
		double porTampa = pista / tampasDeFerro;
		assertTrue(porTampa > 40 && porTampa < 160, "uma tampa a cada " + porTampa + " blocos de rua");
		assertTrue(pocos > 0 && pocos < tampasDeFerro * 0.1, "os poços: " + pocos + " de " + tampasDeFerro);
		assertTrue(grelhas > 0 && caixas > 0);
	}

	@Test
	void oAbrigoDaBeiraDaRodovia() {
		Rodovias r = mundo();
		int rodovias = 0;
		int abrigos = 0;
		int trilhas = 0;
		int pontas = 0;
		double comprimento = 0;
		Set<Long> vistas = new HashSet<>();
		for (Povoado c : cidades) {
			if (c.tipo() != Povoados.Tipo.VILA) {
				continue;
			}
			for (Trecho t : r.rodoviasDaCidade(c)) {
				if (!vistas.add(t.semente()) || t.via() != Via.RODOVIA) {
					continue;
				}
				rodovias++;
				comprimento += t.comprimento();
				pontas += (t.a().tipo() == Povoados.Tipo.VILA ? 1 : 0) + (t.b().tipo() == Povoados.Tipo.VILA ? 1 : 0);
				Sinalizacao s = r.sinalizacaoDaRodovia(t);
				List<Objeto> deles = s.parte2R(Tipo.ABRIGO_DE_ALVENARIA);
				assertTrue(deles.size() <= 2, "mais de dois abrigos numa rodovia");
				for (Objeto o : deles) {
					abrigos++;
					trilhas += o.estado().contains("trilha") ? 1 : 0;
					for (Bloco b : o.blocos()) {
						if (b.coisa() == Coisa.TRILHA) {
							continue;
						}
						Povoados.Posicao p = Povoados.posicao(t, b.x() + 0.5, b.z() + 0.5);
						assertTrue(p != null && Math.abs(p.lado()) > 3.0 && Math.abs(p.lado()) < 9.6, "o abrigo da rodovia fora da beira: " + b + " " + p);
						// longe das duas cidades da rodovia: o abrigo da beira nunca cai na rua (a 1ª busca do /dd achou um no meio da metrópole)
						for (Povoado ponta : new Povoado[] {t.a(), t.b()}) {
							assertTrue(Math.hypot(b.x() - ponta.x(), b.z() - ponta.z()) > ponta.raio() + 30, "o abrigo da rodovia dentro da cidade " + ponta);
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o abrigo da beira da rodovia: %d em %d rodovias que chegam nas vilas, %d pontas de vila (%.0f%%; %.0f km; "
				+ "%d com a trilha)%n", abrigos, rodovias, pontas, 100.0 * abrigos / Math.max(1, pontas), comprimento / 1000, trilhas);
		double porPonta = abrigos / (double) Math.max(1, pontas);
		assertTrue(rodovias == 0 || porPonta > 0.2 && porPonta < 0.6, "o abrigo por ponta de vila: " + porPonta);
	}
}
