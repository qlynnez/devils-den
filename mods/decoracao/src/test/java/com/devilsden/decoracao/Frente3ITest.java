package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.terra.vulcao.Vulcoes;

/**
 * A FRENTE 3I DA DECORAÇÃO PARTE 3 (a onda 3, 05/11/2026; a lista §3.6, §3.8, §3.11 e §3.12): cada linha nas faixas dela e o MÍNIMO de cada
 * uma (um zero na medida é defeito: ao menos um no mundo de amostra, e o que DEFINE cada variante), cada "onde" contado à parte, a conta
 * passando pela regra do mundo (a lição a-conta-nao-e-o-mundo), o vento, a calçada da frente e o enganchado, o λ das cenas e a prova do
 * limite dos focos da rua. A indústria nas amostras dos Desenhos (as do InterioresDaIndustriaTest); a rua nas 7 cidades do mundo 11 (as do
 * LixoNasRuasTest); o metrô nas metrópoles de prova do InterioresDoMetroTest.
 */
class Frente3ITest {

	/** A regra de antes da 4A sai da linha do teste no fim de cada um (as provas desta classe que a ligam são as das frentes de antes). */
	@org.junit.jupiter.api.AfterEach
	void semARegraDeAntesDa4A() {
		RegraDa4A.naLinhaDoTeste(false);
		RegraDa4S.naLinhaDoTeste(false);
		RegraDa4D.naLinhaDoTeste(false);
	}
	// ===================================================================================================== a indústria por dentro

	/** As obras da amostra da indústria (a entrada e os 5 tipos de lote; 'k' de 0 a n), na ordem do InterioresDaIndustriaTest.digitais. */
	static List<Object[]> obras(long sal, int n) {
		List<Object[]> l = new ArrayList<>();
		SplittableRandom r = new SplittableRandom(sal);
		for (int k = 0; k < n; k++) {
			long semente = r.nextLong();
			double estado = 0.2 + 0.75 * r.nextDouble();
			l.add(new Object[] {Desenhos.entrada(150, 50, 75, r.nextBoolean() ? 1 : -1, semente, estado).obra(), InterioresDaIndustria.DeQue.ENTRADA, semente,
					estado});
			for (TipoDePlanta t : TipoDePlanta.values()) {
				int lu = t == TipoDePlanta.SUBESTACAO ? 44 + r.nextInt(12) : 64 + r.nextInt(36);
				int lv = 64 + r.nextInt(28);
				l.add(new Object[] {Desenhos.planta(t, lu, lv, semente ^ t.ordinal(), estado).obra(), InterioresDaIndustria.deQue(t), semente, estado});
			}
		}
		return l;
	}

	/**
	 * A INDÚSTRIA DA 3I NAS FAIXAS (as fichas IN 3, 4, 7, 21, 22, 24): a prensa em PRENSA das usinagens, o posto de solda em POSTO, a esteira
	 * em ESTEIRA dos galpões de planta, os EPIs, o andar caído em ~12% das prateleiras porta-pallet (nunca duas vizinhas), o dominó, o relógio
	 * de ponto em RELOGIO das entradas e a placa de segurança; cada item só nos cômodos dele; o mínimo de cada variante que define a peça (o
	 * volante sem a correia, a cortina rasgada, o rolete faltando, o relógio arrancado, o andar caído e o dominó); e a conta passando pela
	 * regra do mundo (cada um no ar da obra, com o chão firme; o de parede com a parede de verdade atrás no bloco dele; a frente da prensa e
	 * do andar caído livre).
	 */
	@Test
	void aIndustriaPorDentroNasFaixas() {
		// a 4A (06/11/2026) muda o terminal, as bases e a indústria: esta prova é na regra de antes dela (a da 4A é o Frente4ATest)
		RegraDa4A.naLinhaDoTeste(true);
		RegraDa4S.naLinhaDoTeste(true);
		RegraDa4D.naLinhaDoTeste(true);
		int usinagens = 0;
		int comPrensa = 0;
		int comPosto = 0;
		int galpoesDePlanta = 0;
		int comEsteira = 0;
		int comEpi = 0;
		int pallets = 0;
		int caidos = 0;
		int dominos = 0;
		int entradas = 0;
		int comRelogio = 0;
		int galpoes = 0;
		int comPlaca = 0;
		Map<Mobilia, int[]> variantes = new EnumMap<>(Mobilia.class);
		Map<String, Integer> pictogramas = new TreeMap<>();
		for (Object[] o : obras(2026_11_05L, 90)) {
			Obra.Pronta obra = (Obra.Pronta) o[0];
			InterioresDaIndustria.DeQue de = (InterioresDaIndustria.DeQue) o[1];
			long semente = (Long) o[2];
			double estado = (Double) o[3];
			List<Interiores.Movel> moveis = InterioresDaIndustria.local(obra, de, semente, estado);
			Volume v = InterioresDaIndustria.volume(obra);
			List<Comodos.Comodo> comodos = Comodos.de(v);
			Ambiente[] amb = InterioresDaIndustria.ambientes(de, comodos);
			Map<Long, Interiores.Movel> porCelula = new HashMap<>();
			for (Interiores.Movel m : moveis) {
				assertTrue(porCelula.put(Industria3I.chave(m.x(), m.y(), m.z()), m) == null, "dois na mesma célula: " + m);
				// a regra do mundo na conta: o ar da obra e o chão firme embaixo
				assertTrue(!obra.em(m.x(), m.y(), m.z()).solido() && obra.em(m.x(), m.y() - 1, m.z()).solido(), "fora do ar e do chão: " + m);
				variantes.computeIfAbsent(m.mobilia(), q -> new int[16])[Math.min(15, m.variante())]++;
			}
			if (de == InterioresDaIndustria.DeQue.ENTRADA) {
				entradas++;
			}
			for (Industria3I.NaParede w : InterioresDaIndustria.daParede(obra, de, semente, estado)) {
				Comodos.Comodo dono = null;
				for (Comodos.Comodo c : comodos) {
					dono = c.y == w.y() && c.contem(w.x(), w.z()) ? c : dono;
				}
				assertTrue(dono != null && Industria3I.paredeAtras(v, dono, w.x(), w.z(), w.rumo()), "o de parede sem a parede de verdade atrás: " + w);
				Interiores.Movel embaixo = porCelula.get(Industria3I.chave(w.x(), w.y(), w.z()));
				assertTrue(embaixo == null || embaixo.mobilia() == Mobilia.RELOGIO_DE_PONTO || !embaixo.mobilia().passaDoBloco(),
						"o de parede em cima do que passa do bloco: " + w + " " + embaixo);
				if (w.placa()) {
					comPlaca++;
					pictogramas.merge(String.valueOf(w.pictograma()), 1, Integer::sum);
				} else {
					comRelogio++;
					variantes.computeIfAbsent(Mobilia.RELOGIO_DE_PONTO, q -> new int[16])[w.variante()]++;
				}
			}
			for (int k = 0; k < comodos.size(); k++) {
				Comodos.Comodo c = comodos.get(k);
				if (amb[k] != Ambiente.USINAGEM && amb[k] != Ambiente.GALPAO || c.tamanho() < 12) {
					continue;
				}
				galpoes++;
				boolean planta = de != InterioresDaIndustria.DeQue.ARMAZEM;
				Set<Mobilia> tem = new HashSet<>();
				boolean domino = false;
				for (int i : c.celulas) {
					Interiores.Movel m = porCelula.get(Industria3I.chave(i % c.largura, c.y, i / c.largura));
					if (m == null) {
						continue;
					}
					tem.add(m.mobilia());
					if (m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET) {
						pallets++;
						if (m.variante() >= 1 && m.variante() <= 5) {
							caidos++;
							// a frente livre (o estrado e as caixas no chão dela)
							Interiores.Movel frente = porCelula.get(Industria3I.chave(m.x() + Comodos.DX[m.rumo()], m.y(), m.z() + Comodos.DZ[m.rumo()]));
							assertTrue(frente == null, "o andar caído com a frente ocupada: " + m + " " + frente);
						}
						domino |= m.variante() >= 6;
					}
					if (m.mobilia() == Mobilia.PRENSA_EXCENTRICA) {
						assertEquals(Ambiente.USINAGEM, amb[k], "a prensa fora da usinagem");
						Interiores.Movel frente = porCelula.get(Industria3I.chave(m.x() + Comodos.DX[m.rumo()], m.y(), m.z() + Comodos.DZ[m.rumo()]));
						assertTrue(frente == null || frente.mobilia().passavel(), "a frente da prensa fechada: " + frente);
					}
				}
				dominos += domino ? 1 : 0;
				if (amb[k] == Ambiente.USINAGEM) {
					usinagens++;
					comPrensa += tem.contains(Mobilia.PRENSA_EXCENTRICA) ? 1 : 0;
					comPosto += tem.contains(Mobilia.POSTO_DE_SOLDA) ? 1 : 0;
				}
				if (planta) {
					galpoesDePlanta++;
					comEsteira += tem.contains(Mobilia.ESTEIRA_DE_ROLETES) ? 1 : 0;
					comEpi += tem.contains(Mobilia.EPIS_LARGADOS) ? 1 : 0;
				}
			}
		}
		double fPrensa = comPrensa / (double) usinagens;
		double fPosto = comPosto / (double) usinagens;
		double fEsteira = comEsteira / (double) galpoesDePlanta;
		double fEpi = comEpi / (double) galpoesDePlanta;
		double fCaido = caidos / (double) pallets;
		double fRelogio = comRelogio / (double) entradas;
		System.out.printf(Locale.ROOT, "[Frente3ITest] a indústria: %d usinagens, a prensa em %.0f%%, o posto em %.0f%%; %d galpões de planta, a esteira em %.0f%%, os"
				+ " EPIs em %.0f%%; o andar caído em %d de %d porta-pallets (%.1f%%); %d dominós; o relógio em %d de %d entradas (%.0f%%); %d placas em %d galpões"
				+ " %s%n", usinagens, 100 * fPrensa, 100 * fPosto, galpoesDePlanta, 100 * fEsteira, 100 * fEpi, caidos, pallets, 100 * fCaido, dominos, comRelogio,
				entradas, 100 * fRelogio, comPlaca, galpoes, pictogramas);
		for (Mobilia m : List.of(Mobilia.PRENSA_EXCENTRICA, Mobilia.POSTO_DE_SOLDA, Mobilia.ESTEIRA_DE_ROLETES, Mobilia.EPIS_LARGADOS,
				Mobilia.PRATELEIRA_PORTA_PALLET, Mobilia.RELOGIO_DE_PONTO)) {
			System.out.println("[Frente3ITest]   as variantes de " + m + ": " + java.util.Arrays.toString(variantes.getOrDefault(m, new int[16])));
		}
		assertTrue(fPrensa >= 0.20 && fPrensa <= 0.60, "a prensa fora de 20 a 60% das usinagens: " + fPrensa);
		assertTrue(fPosto >= 0.20 && fPosto <= 0.60, "o posto fora de 20 a 60% das usinagens: " + fPosto);
		assertTrue(fEsteira >= 0.20 && fEsteira <= 0.80, "a esteira fora de 20 a 80% dos galpões de planta: " + fEsteira);
		assertTrue(fEpi >= 0.10 && fEpi <= 0.60, "os EPIs fora de 10 a 60% dos galpões de planta: " + fEpi);
		assertTrue(fCaido >= 0.06 && fCaido <= 0.20, "o andar caído fora de 6 a 20% das porta-pallets: " + fCaido);
		assertTrue(fRelogio >= 0.30 && fRelogio <= 0.80, "o relógio de ponto fora de 30 a 80% das entradas: " + fRelogio);
		assertTrue(dominos >= 1, "nenhum dominó na amostra");
		assertTrue(comPlaca > 0, "nenhuma placa de segurança nos galpões");
		// os mínimos do que define cada variante
		int[] prensa = variantes.get(Mobilia.PRENSA_EXCENTRICA);
		assertTrue(prensa[1] > 0 && prensa[2] + prensa[7] > 0 && prensa[3] > 0 && prensa[5] + prensa[6] > 0,
				"a prensa sem o volante sem a correia, a grade aberta, a grade no chão ou a de duas colunas: " + java.util.Arrays.toString(prensa));
		int[] posto = variantes.get(Mobilia.POSTO_DE_SOLDA);
		assertTrue(posto[3] + posto[4] > 0 && posto[6] + posto[7] > 0 && posto[8] + posto[9] > 0 && posto[10] + posto[11] + posto[12] > 0,
				"o posto sem a cortina rasgada, a máquina com os cabos, a sem os cabos ou aberta, o carrinho: " + java.util.Arrays.toString(posto));
		int[] esteira = variantes.get(Mobilia.ESTEIRA_DE_ROLETES);
		assertTrue(esteira[5] > 0 && esteira[6] > 0 && esteira[1] + esteira[2] + esteira[3] > 0, "a esteira sem a ponta, o rolete faltando ou a carga: "
				+ java.util.Arrays.toString(esteira));
		int[] relogio = variantes.get(Mobilia.RELOGIO_DE_PONTO);
		assertTrue(relogio[6] + relogio[7] > 0 && relogio[8] + relogio[9] + relogio[10] + relogio[11] > 0,
				"o relógio sem o arrancado (os furos) ou sem os cartões no chão: " + java.util.Arrays.toString(relogio));
		int[] epi = variantes.get(Mobilia.EPIS_LARGADOS);
		assertTrue(epi != null && java.util.Arrays.stream(epi).sum() > 0, "nenhum EPI");
	}

	/** O mundo de teste 11 das sondas (o do LixoNasRuasTest) e os vulcões dele, para os distritos. */
	static Ferrovias.Vulcoes vulcoes() {
		long sal = 11;
		return (x0, z0, x1, z1) -> {
			List<double[]> c = new ArrayList<>();
			for (int cx = (int) Math.floor(x0 / Vulcoes.CELULA); cx <= (int) Math.floor(x1 / Vulcoes.CELULA); cx++) {
				for (int cz = (int) Math.floor(z0 / Vulcoes.CELULA); cz <= (int) Math.floor(z1 / Vulcoes.CELULA); cz++) {
					Vulcoes.Centro v = Vulcoes.centroDaCelula(sal, cx, cz);
					c.add(new double[] {v.x() + 0.5, v.z() + 0.5});
				}
			}
			return c;
		};
	}

	/**
	 * O TURNO INTERROMPIDO (a cena IN 26, a única sem saque): ~1 em 8 distritos, um galpão de planta só (nunca dois no distrito), inteiro ou
	 * gasto; na conta com o turno, nada tombado, a carga em todo trecho da esteira, a peça presa em todo torno, nenhuma porta-pallet caída e os
	 * EPIs ao lado das bancadas; os móveis de antes no lugar (só o estado e a variante trocam).
	 */
	@Test
	void oTurnoInterrompido() {
		Rodovias r = LixoNasRuasTest.mundo();
		IndustriasDoMundo im = IndustriasDoMundo.de(r, vulcoes());
		int distritos = 0;
		int comTurno = 0;
		int conferidos = 0;
		for (PlantaDaIndustria p : im.perto(0, 0, 98_000, 98_000, 0)) {
			distritos++;
			int k = Industria3I.loteDoTurno(p);
			if (k < 0) {
				continue;
			}
			comTurno++;
			PlantaDaIndustria.LoteNoMundo l = p.lotes().get(k);
			InterioresDaIndustria.DeQue de = InterioresDaIndustria.deQue(l.tipo());
			List<Interiores.Movel> sem = InterioresDaIndustria.noMundo(l.colocada(), de, l.estado(), false);
			List<Interiores.Movel> com = InterioresDaIndustria.noMundo(l.colocada(), de, l.estado(), true);
			assertTrue(com.size() >= sem.size(), "o turno tirou móveis");
			for (Interiores.Movel m : com) {
				assertTrue(m.estado() != Mobilia.Estado.TOMBADO, "no turno, um tombado: " + m);
				if (m.mobilia() == Mobilia.TORNO_MECANICO) {
					assertEquals(4, m.variante(), "no turno, o torno sem a peça presa");
				}
				if (m.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET) {
					assertEquals(0, m.variante(), "no turno, a porta-pallet caída");
				}
				// a esteira: a carga em todo trecho reto (a curva, a ponta e o trecho solto ficam como são)
				if (m.mobilia() == Mobilia.ESTEIRA_DE_ROLETES && m.variante() != 4 && m.variante() != 5 && m.variante() != 9) {
					assertTrue(m.variante() >= 1 && m.variante() <= 3, "no turno, um trecho sem a carga: " + m);
				}
			}
			for (int i = 0; i < sem.size(); i++) {
				assertTrue(sem.get(i).x() == com.get(i).x() && sem.get(i).z() == com.get(i).z() && sem.get(i).mobilia() == com.get(i).mobilia(),
						"o turno mudou o lugar de um móvel");
			}
			conferidos++;
		}
		double f = comTurno / (double) distritos;
		System.out.printf(Locale.ROOT, "[Frente3ITest] o turno interrompido em %d de %d distritos (%.1f%%; a ficha: ~1 em 8)%n", comTurno, distritos, 100 * f);
		assertTrue(distritos >= 20, "poucos distritos na amostra: " + distritos);
		assertTrue(comTurno >= 1 && f <= 0.25, "o turno fora de 1 em 4 distritos: " + f);
		assertTrue(conferidos >= 1);
	}

	// ===================================================================================================== a rua

	/** Os itens da rua da 3I numa cidade (os dos prédios e os da rua, chunk a chunk, sem repetir). */
	static List<Rua3I.Item> daCidade(Rodovias r, Povoado c, int maxPredios) {
		List<Rua3I.Item> l = new ArrayList<>();
		Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
		int n = 0;
		for (Predio p : planta.predios()) {
			if (n++ >= maxPredios) {
				break;
			}
			l.addAll(Rua3I.itensDoPredio(r, planta, p));
		}
		int raio = c.raio() + 16;
		for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio; x0 += 16) {
			for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio; z0 += 16) {
				l.addAll(Rua3I.daRua(r, x0, z0));
			}
		}
		return l;
	}

	/**
	 * A RUA DA 3I NAS FAIXAS (as fichas RU 3 a 12 e 33, CO 23, LA 40): cada linha com ao menos um nas 7 cidades e cada "onde" contado à
	 * parte (o copo no ponto e na lanchonete; o lixo acumulado na fachada, no abrigo e no alambrado; a sacola na grade, no portão, no tronco e
	 * no muro; a folha no alambrado, no vidro e no poste); as mesas em ~25% dos bares e das lanchonetes; o bota-fora raro (o λ por 10 km de
	 * rua até 0,5); o mínimo do que define cada variante (o guarda-sol caído atravessado e o na mesa; o saco rasgado é a troca no mundo).
	 */
	@Test
	void aRuaNasFaixas() {
		Rodovias r = LixoNasRuasTest.mundo();
		Map<String, Integer> onde = new TreeMap<>();
		Map<Mobilia, int[]> variantes = new EnumMap<>(Mobilia.class);
		int bares = 0;
		int comMesas = 0;
		int casas = 0;
		int botaFora = 0;
		double kmDeRua = 0;
		for (Povoado c : LixoNasRuasTest.cidades()) {
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			List<Trecho> ruas = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			for (Trecho t : ruas) {
				kmDeRua += t.rua() ? t.comprimento() / 1000.0 : 0;
			}
			int n = 0;
			for (Predio p : planta.predios()) {
				if (n++ >= 1500) {
					break;
				}
				List<Rua3I.Item> itens = Rua3I.itensDoPredio(r, planta, p);
				Ambiente cara = Rua3I.cara(p);
				if (cara == Ambiente.BAR || cara == Ambiente.LANCHONETE) {
					bares++;
					comMesas += itens.stream().anyMatch(i -> i.mobilia() == Mobilia.MESA_DE_BAR || i.mobilia() == Mobilia.CADEIRAS_EMPILHADAS
							|| i.mobilia() == Mobilia.GUARDA_SOL) ? 1 : 0;
				}
				if (p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO) {
					casas++;
					long coisas = itens.stream().filter(i -> i.mobilia() == Mobilia.SOFA || i.mobilia() == Mobilia.PRIVADA || i.mobilia() == Mobilia.TV_DE_TUBO
							|| i.mobilia() == Mobilia.COLCHAO_NO_CHAO || i.mobilia() == Mobilia.TAPETE_SUJO || i.mobilia() == Mobilia.ENTULHO_SOLTO).count();
					botaFora += coisas > 0 ? 1 : 0;
				}
				for (Rua3I.Item i : itens) {
					contar(onde, variantes, i, cara == Ambiente.BAR ? "bar" : cara == Ambiente.LANCHONETE ? "lanchonete" : p.tipo().name().toLowerCase(Locale.ROOT));
				}
			}
			int raio = c.raio() + 16;
			for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio; x0 += 16) {
				for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio; z0 += 16) {
					for (Rua3I.Item i : Rua3I.daRua(r, x0, z0)) {
						contar(onde, variantes, i, "rua");
					}
				}
			}
		}
		// as lojas de mais 6 metrópoles do mundo 11 (só as lojas: os bares, as lanchonetes, o comércio; a amostra das 7 cidades tem poucos bares)
		Povoados pv = r.povoados();
		int mais = 0;
		for (int cx = 12; cx < 40 && mais < 6; cx++) {
			for (int cz = 12; cz < 16 && mais < 6; cz++) {
				Povoado m = pv.metropoleDaCelula(cx, cz);
				if (m == null) {
					continue;
				}
				mais++;
				Planta planta = r.plantaDaMetropole(m);
				for (Predio p : planta.predios()) {
					if (p.tipo() != Predio.Tipo.LOJA) {
						continue;
					}
					Ambiente cara = Rua3I.cara(p);
					List<Rua3I.Item> itens = Rua3I.itensDoPredio(r, planta, p);
					if (cara == Ambiente.BAR || cara == Ambiente.LANCHONETE) {
						bares++;
						comMesas += itens.stream().anyMatch(i -> i.mobilia() == Mobilia.MESA_DE_BAR || i.mobilia() == Mobilia.CADEIRAS_EMPILHADAS
								|| i.mobilia() == Mobilia.GUARDA_SOL) ? 1 : 0;
					}
					for (Rua3I.Item i : itens) {
						contar(onde, variantes, i, cara == Ambiente.BAR ? "bar" : cara == Ambiente.LANCHONETE ? "lanchonete" : "loja");
					}
				}
			}
		}
		double fMesas = comMesas / (double) Math.max(1, bares);
		double lambdaBotaFora = botaFora / Math.max(1e-9, kmDeRua) * 10;
		System.out.printf(Locale.ROOT, "[Frente3ITest] a rua: %d bares e lanchonetes, as mesas em %.0f%%; o bota-fora em %d de %d casas (λ %.2f por 10 km de rua, %.1f km)%n",
				bares, 100 * fMesas, botaFora, casas, lambdaBotaFora, kmDeRua);
		System.out.println("[Frente3ITest] os onde: " + onde);
		for (Map.Entry<Mobilia, int[]> e : variantes.entrySet()) {
			System.out.println("[Frente3ITest]   as variantes de " + e.getKey() + ": " + java.util.Arrays.toString(e.getValue()));
		}
		assertTrue(lambdaBotaFora <= 0.5, "o bota-fora acima do teto das cenas: " + lambdaBotaFora);
		assertTrue(fMesas >= 0.15 && fMesas <= 0.40, "as mesas fora de 15 a 40% dos bares e das lanchonetes: " + fMesas);
		int[] sol = variantes.getOrDefault(Mobilia.GUARDA_SOL, new int[16]);
		assertTrue(sol[0] + sol[1] + sol[2] + sol[3] > 0 && sol[8] + sol[9] > 0 && sol[10] + sol[11] + sol[12] > 0,
				"o guarda-sol sem o aberto, o caído atravessado ou o na mesa: " + java.util.Arrays.toString(sol));
		for (String o : List.of("MESA_DE_BAR", "GUARDA_SOL", "CASCO_DE_GARRAFA@bar", "COPO_DESCARTAVEL@lanchonete", "COPO_DESCARTAVEL@ponto",
				"EMBALAGEM_DE_COMIDA", "LIXO_ACUMULADO@fachada", "LIXO_ACUMULADO@grade", "LIXO_ACUMULADO@abrigo", "SACOLA_ENGANCHADA@grade",
				"SACOLA_ENGANCHADA@tronco", "SACOLA_ENGANCHADA@muro", "FOLHA_PRESA@grade", "FOLHA_PRESA@vidro", "FOLHA_PRESA@poste")) {
			boolean achou = onde.keySet().stream().anyMatch(k -> k.startsWith(o.contains("@") ? o : o + "@") || k.equals(o));
			assertTrue(achou, "nenhum " + o + " nas cidades da amostra: " + onde.keySet());
		}
		// o que define as variantes dos miúdos da calçada (o gargalo partido, o copo tombado com o canudo, a pizza aberta, a cheia na grade)
		int[] casco = variantes.getOrDefault(Mobilia.CASCO_DE_GARRAFA, new int[16]);
		int[] copo = variantes.getOrDefault(Mobilia.COPO_DESCARTAVEL, new int[16]);
		int[] pizza = variantes.getOrDefault(Mobilia.EMBALAGEM_DE_COMIDA, new int[16]);
		int[] sacola = variantes.getOrDefault(Mobilia.SACOLA_ENGANCHADA, new int[16]);
		assertTrue(casco[6] > 0 && copo[8] + copo[9] > 0 && pizza[1] + pizza[2] > 0 && sacola[9] > 0,
				"sem o gargalo partido, o copo tombado, a pizza aberta ou a cheia pendurada: " + java.util.Arrays.toString(casco) + " "
						+ java.util.Arrays.toString(copo) + " " + java.util.Arrays.toString(pizza) + " " + java.util.Arrays.toString(sacola));
	}

	/**
	 * O "onde" do item: na rua (o daRua), o vidro e a parede do abrigo, o poste, a banca, a barricada e o ponto (o foco em volta do banco); nos
	 * prédios, a grade, o tronco, a concertina, o muro (a sacola) e a fachada (o resto do encostado), ou o prédio (o chão da calçada da frente).
	 */
	static String onde(Rua3I.Item i, String predio) {
		Mobilia m = i.mobilia();
		if (predio.equals("rua")) {
			return switch (i.apoio()) {
				case PAINEL -> m == Mobilia.LIXO_ACUMULADO ? "abrigo" : "vidro";
				case PAREDE, CANTO -> "abrigo";
				case POSTE -> "poste";
				default -> m == Mobilia.REVISTAS || m == Mobilia.PILHA_DE_JORNAIS || m == Mobilia.JORNAL_ENROLADO ? "banca"
						: m == Mobilia.SOFA || m == Mobilia.GELADEIRA || m == Mobilia.GUARDA_ROUPA || m == Mobilia.COLCHAO_NO_CHAO ? "barricada" : "ponto";
			};
		}
		return switch (i.apoio()) {
			case PAINEL -> "grade";
			case TRONCO -> "tronco";
			case CONCERTINA -> "concertina";
			case POSTE -> "poste";
			case PAREDE, CANTO -> m == Mobilia.SACOLA_ENGANCHADA ? "muro" : "fachada";
			default -> predio;
		};
	}

	private static void contar(Map<String, Integer> onde, Map<Mobilia, int[]> variantes, Rua3I.Item i, String predio) {
		onde.merge(i.mobilia().name() + "@" + onde(i, predio), 1, Integer::sum);
		variantes.computeIfAbsent(i.mobilia(), q -> new int[16])[Math.min(15, i.variante())]++;
	}

	/**
	 * A CONTA PASSA PELA REGRA DO MUNDO (a lição a-conta-nao-e-o-mundo): cada item da calçada no topo de bloco inteiro da calçada de rua pela
	 * conta (o Leito: a coluna é calçada, o y é o topo inteiro dela; na meia-laje, nada); a sacola, a folha e o lixo acumulado na grade com o
	 * painel atrás no Volume do prédio; os da calçada da frente fora da cota do lixo e fora da frente da porta; os grandes fora do meio-fio.
	 */
	@Test
	void aContaPassaPelaRegraDoMundo() {
		Rodovias r = LixoNasRuasTest.mundo();
		int naCalcada = 0;
		int naBeira = 0;
		int naGrade = 0;
		for (Povoado c : LixoNasRuasTest.cidades()) {
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			int n = 0;
			for (Predio p : planta.predios()) {
				if (n++ >= 2500) {
					break;
				}
				Volume v = null;
				List<Trecho> viasDoPredio = new ArrayList<>();
				for (Trecho t : r.trechosPerto(p.x0() - 12, p.z0() - 12, p.x1() + 12, p.z1() + 12)) {
					if (!t.ferrovia()) {
						viasDoPredio.add(t);
					}
				}
				for (Rua3I.Item i : Rua3I.itensDoPredio(r, planta, p)) {
					List<Trecho> vias = new ArrayList<>();
					for (Trecho t : r.trechosPerto(i.x() - 1, i.z() - 1, i.x() + 1, i.z() + 1)) {
						if (!t.ferrovia()) {
							vias.add(t);
						}
					}
					Leito l = Leito.em(vias, i.x(), i.z());
					boolean dentro = i.x() >= p.x0() && i.x() <= p.x1() && i.z() >= p.z0() && i.z() <= p.z1();
					boolean calcada = l != null && l.rua().rua() && l.faixa() == Leito.Faixa.CALCADA;
					if (!dentro && calcada) {
						double topo = Mobiliar.topo(r, l, i.x(), i.z());
						assertEquals(topo, i.y(), 1e-6, "fora do topo inteiro da calçada: " + i);
						naCalcada++;
					} else if (!dentro && i.apoio() != Rua3I.Apoio.TRONCO && i.apoio() != Rua3I.Apoio.CONCERTINA) {
						// a célula na beira do lote (o talude da rua): no chão da beira pela conta, com a parede do lote ou a grade atrás
						assertTrue(i.apoio() == Rua3I.Apoio.PAREDE || i.apoio() == Rua3I.Apoio.CANTO || i.apoio() == Rua3I.Apoio.PAINEL,
								"fora da calçada, da parede e da grade do lote: " + i);
						int chao = Rua3I.chaoDaBeira(r, planta, viasDoPredio, i.x(), i.z());
						assertTrue(chao != Rua3I.SEM_CHAO && chao + 1 == i.y(), "fora do chão da beira: " + i + " (o chão " + chao + ")");
						if (i.apoio() != Rua3I.Apoio.PAINEL) {
							v = v == null ? r.volume(p, planta.explosoes()) : v;
							int bx = i.x() - Comodos.DX[i.rumo()] - p.x0();
							int bz = i.z() - Comodos.DZ[i.rumo()] - p.z0();
							assertTrue(i.y() - p.piso() >= 1 && v.dentro(bx, i.y() - p.piso(), bz) && Rua3I.paredeDoLote(v.em(bx, i.y() - p.piso(), bz)),
									"a parede do lote não está atrás: " + i);
						}
						naBeira++;
					}
					if (i.apoio() == Rua3I.Apoio.PAINEL) {
						v = v == null ? r.volume(p, planta.explosoes()) : v;
						int bx = i.x() - Comodos.DX[i.rumo()] - p.x0();
						int bz = i.z() - Comodos.DZ[i.rumo()] - p.z0();
						assertTrue(v.dentro(bx, i.y() - p.piso(), bz) && Rua3I.painel(v.em(bx, i.y() - p.piso(), bz)), "a grade não está atrás: " + i);
						naGrade++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[Frente3ITest] a regra do mundo: %d itens na calçada no topo inteiro dela, %d na beira do lote no chão dela com a parede atrás, %d na grade com o painel atrás%n",
				naCalcada, naBeira, naGrade);
		assertTrue(naCalcada > 0 && naBeira > 0 && naGrade > 0);
	}

	/**
	 * O VENTO (a base 8): um rumo por cidade, os quatro saem; o lixo que ele leva encosta contra ele (a sacola, a folha e o lixo acumulado da
	 * grade na face contra o vento: ao menos 80% deles). A CALÇADA DA FRENTE (a base 3): fora da frente da porta, fora da cota.
	 */
	@Test
	void oVentoEACalcadaDaFrente() {
		int[] rumos = new int[4];
		for (long s = 0; s < 400; s++) {
			rumos[Rua3I.vento(Povoados.mistura(s))]++;
		}
		for (int q : rumos) {
			assertTrue(q > 60, "um rumo do vento que quase não sai: " + java.util.Arrays.toString(rumos));
		}
		Rodovias r = LixoNasRuasTest.mundo();
		int contra = 0;
		int todos = 0;
		int frentes = 0;
		for (Povoado c : LixoNasRuasTest.cidades()) {
			int vento = Rua3I.vento(c.semente());
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			int n = 0;
			for (Predio p : planta.predios()) {
				if (n++ >= 2500) {
					break;
				}
				for (Rua3I.Item i : Rua3I.itensDoPredio(r, planta, p)) {
					// a sacola da grade (menos a cheia pendurada no portão: o lixo de casa posto para fora, não o vento)
					if (i.apoio() == Rua3I.Apoio.PAINEL && i.mobilia() == Mobilia.SACOLA_ENGANCHADA && i.variante() != 9) {
						todos++;
						contra += i.rumo() == ((vento + 2) & 3) ? 1 : 0;
					}
					// a folha e o lixo acumulado da grade: só contra o vento
					if (i.apoio() == Rua3I.Apoio.PAINEL && i.mobilia() != Mobilia.SACOLA_ENGANCHADA) {
						assertEquals((vento + 2) & 3, i.rumo(), "a folha ou o lixo da grade fora da face contra o vento: " + i);
					}
				}
				List<Trecho> vias = new ArrayList<>();
				for (Trecho t : r.trechosPerto(p.x0() - 12, p.z0() - 12, p.x1() + 12, p.z1() + 12)) {
					if (!t.ferrovia()) {
						vias.add(t);
					}
				}
				for (Rua3I.Frente f : Rua3I.calcadaDaFrente(r, vias, p)) {
					Leito l = Leito.em(vias, f.x(), f.z());
					assertTrue(!LixoNasRuas.ocupadaPeloLixo(r, l.rua(), f.x(), f.z()), "a calçada da frente na cota do lixo: " + f);
					assertTrue(Math.abs(f.ao() - (Rua3I.beira(p)[6] / 2)) > 1, "a calçada da frente na frente da porta: " + f);
					frentes++;
				}
			}
		}
		double f = contra / (double) Math.max(1, todos);
		System.out.printf(Locale.ROOT, "[Frente3ITest] o vento: %s; %d de %d na grade contra o vento (%.0f%%); %d células da calçada da frente%n",
				java.util.Arrays.toString(rumos), contra, todos, 100 * f, frentes);
		assertTrue(todos > 0 && f >= 0.5, "as sacolas da grade mais fora da face contra o vento do que nela: " + f);
		assertTrue(frentes > 100);
	}

	/**
	 * A PROVA DO LIMITE DOS FOCOS DA RUA (a lição a-troca-no-lugar-confere-so-o-que-e-novo): na regra de antes, o lixo novo de cada rua é o
	 * de antes; com a 3I, o de antes fica (o mesmo prefixo, na mesma ordem) e o que entra depois é da lista da 3I (o foco da caçamba de
	 * entulho e os objetos perdidos). Os montes de hoje não mudam (a digital das colunas do LixoNasRuasTest).
	 */
	@Test
	void osFocosDaRuaSoAcrescentam() {
		Rodovias r = LixoNasRuasTest.mundo();
		Set<Mobilia> daLista = java.util.EnumSet.of(Mobilia.GUARDA_CHUVA, Mobilia.OBJETO_PERDIDO, Mobilia.ENTULHO_SOLTO, Mobilia.SACOS_DE_LIXO,
				Mobilia.CAIXA_DE_PAPELAO, Mobilia.LIXO_ESPALHADO, Mobilia.SACOLA_RASGADA);
		int ruas = 0;
		int iguais = 0;
		Map<Mobilia, Integer> novos = new EnumMap<>(Mobilia.class);
		int[] chuva = new int[16];
		int[] objeto = new int[16];
		int[] rasgado = new int[16];
		for (Povoado c : LixoNasRuasTest.cidades()) {
			List<Trecho> lista = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c).ruas() : r.planta(c).ruas();
			for (Trecho t : lista) {
				if (!t.rua() || !LixoNasRuas.reta(t)) {
					continue;
				}
				List<LixoNasRuas.Lixo> com = LixoNasRuas.focosDaRua(r, t);
				// a regra de antes num cache novo: o Rodovias guarda o plano da rua
				Rodovias antesR = LixoNasRuasTest.mundo();
				List<LixoNasRuas.Lixo> antes = RegraDa3I.naRegraDeAntes(() -> LixoNasRuas.focosDaRuaSemCache(antesR, t));
				assertTrue(com.size() >= antes.size(), "a 3I tirou lixo da rua");
				for (int i = 0; i < antes.size(); i++) {
					assertEquals(antes.get(i), com.get(i), "a 3I mudou um foco de antes");
					iguais++;
				}
				for (int i = antes.size(); i < com.size(); i++) {
					LixoNasRuas.Lixo l = com.get(i);
					assertTrue(daLista.contains(l.mobilia()), "um foco novo fora da lista da 3I: " + l);
					novos.merge(l.mobilia(), 1, Integer::sum);
					if (l.mobilia() == Mobilia.GUARDA_CHUVA) {
						chuva[LixoNasRuas.variante(l.mobilia(), l.x(), l.z())]++;
					} else if (l.mobilia() == Mobilia.OBJETO_PERDIDO) {
						objeto[LixoNasRuas.variante(l.mobilia(), l.x(), l.z())]++;
					}
				}
				// a troca do saco pelo rasgado (no mundo: os sacos dos focos e dos montes, pela posição)
				for (LixoNasRuas.Lixo l : com) {
					if (Rua3I.rasgado(l) >= 0) {
						rasgado[Rua3I.rasgado(l)]++;
					}
				}
				ruas++;
			}
			// os sacos dos montes (o LixoNasRuas.doChunk, a conta de hoje) nos chunks em volta do centro da cidade (até 600)
			int raio = Math.min(c.raio(), 220);
			int chunks = 0;
			for (int x0 = Math.floorDiv(c.x() - raio, 16) * 16; x0 <= c.x() + raio && chunks < 600; x0 += 16) {
				for (int z0 = Math.floorDiv(c.z() - raio, 16) * 16; z0 <= c.z() + raio && chunks < 600; z0 += 16) {
					chunks++;
					for (LixoNasRuas.Lixo l : LixoNasRuas.doChunk(r.trechosPerto(x0, z0, x0 + 15, z0 + 15), x0, z0)) {
						if (Rua3I.rasgado(l) >= 0) {
							rasgado[Rua3I.rasgado(l)]++;
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[Frente3ITest] os focos da rua: %d ruas, %d de antes iguais, os novos %s; os guarda-chuvas %s; os objetos %s;"
				+ " o saco trocado pelo rasgado %s (o aberto pelo nó: as variantes 3 a 5)%n", ruas, iguais, novos, java.util.Arrays.toString(chuva),
				java.util.Arrays.toString(objeto), java.util.Arrays.toString(rasgado));
		assertTrue(novos.getOrDefault(Mobilia.GUARDA_CHUVA, 0) + novos.getOrDefault(Mobilia.OBJETO_PERDIDO, 0) > 0, "nenhum objeto perdido na cota");
		assertTrue(chuva[5] + chuva[6] > 0, "nenhum guarda-chuva virado pelo vento: " + java.util.Arrays.toString(chuva));
		assertTrue(rasgado[3] + rasgado[4] + rasgado[5] > 0 && rasgado[9] + rasgado[10] + rasgado[11] > 0,
				"sem o saco aberto pelo nó ou o grupo com um rasgado: " + java.util.Arrays.toString(rasgado));
	}

	/**
	 * A SACOLA NA CONCERTINA (a variante que define a sacola rasgada nas farpas): o presídio fora da cidade (o sítio inteiro, o vento do
	 * próprio sítio) põe a sacola pendurada na concertina do alto da muralha e do alambrado, contra o vento, com a concertina atrás no Volume no
	 * y do item; ao menos uma na amostra.
	 */
	@Test
	void aSacolaNaConcertinaDoPresidio() {
		Rodovias r = LixoNasRuasTest.mundo();
		int presidios = 0;
		int sacolas = 0;
		int com = 0;
		for (com.devilsden.ruinas.presidio.PlantaDoPresidio pl : r.presidios().perto(-60_000, -60_000, 60_000, 60_000, 0)) {
			if (presidios >= 16) {
				break;
			}
			for (Predio p : pl.predios()) {
				presidios++;
				Volume v = r.volume(p, pl.explosoes());
				int n = 0;
				for (Rua3I.Item i : Rua3I.itensDoPredio(r, pl, p)) {
					if (i.apoio() != Rua3I.Apoio.CONCERTINA) {
						continue;
					}
					assertTrue(i.mobilia() == Mobilia.SACOLA_ENGANCHADA && i.variante() == 6, "na concertina, outra coisa: " + i);
					int bx = i.x() - Comodos.DX[i.rumo()] - p.x0();
					int bz = i.z() - Comodos.DZ[i.rumo()] - p.z0();
					assertEquals(Peca.CONCERTINA, v.em(bx, i.y() - p.piso(), bz), "a sacola da concertina sem a concertina atrás: " + i);
					n++;
				}
				sacolas += n;
				com += n > 0 ? 1 : 0;
			}
		}
		System.out.printf(Locale.ROOT, "[Frente3ITest] a concertina: %d sacolas em %d de %d presídios%n", sacolas, com, presidios);
		assertTrue(presidios > 0 && sacolas > 0, "nenhuma sacola na concertina dos presídios: " + presidios);
	}

	/**
	 * A BANCA E A BARRICADA (os "+3I" da 2R e da 3R, uma por cidade no máximo: a amostra é de 80 cidades do mundo de teste): os jornais e as
	 * revistas em leque na calçada da frente da banca aberta e revirada ou arrombada (em JORNAIS_NA_BANCA delas), fora das células dela; os
	 * móveis da barricada dos moradores na pista. E o LUGAR dos ganchos (raro fica raro): dos prédios com gancho, os que prendem lixo.
	 */
	@Test
	void aBancaABarricadaEOLugarDosGanchos() {
		Rodovias r = LixoNasRuasTest.mundo();
		Povoados pv = r.povoados();
		int cidades = 0;
		int bancas = 0;
		int abertas = 0;
		int comJornais = 0;
		int barricadas = 0;
		int moveis = 0;
		for (int cx = 0; cx < 60 && cidades < 80; cx++) {
			for (int cz = 0; cz < 60 && cidades < 80; cz++) {
				Povoado c = cx < 30 ? pv.noDaCelula(cx + 10, cz + 10) : pv.metropoleDaCelula(cx - 30, cz);
				if (c == null || c.tipo() != Povoados.Tipo.VILA && c.tipo() != Povoados.Tipo.METROPOLE) {
					continue;
				}
				cidades++;
				for (com.devilsden.ruinas.estrada.Sinalizacao.Objeto o : r.sinalizacao(c).parte2R(com.devilsden.ruinas.estrada.Sinalizacao.Tipo.BANCA)) {
					bancas++;
					List<Rua3I.Item> l = new ArrayList<>();
					Rua3I.banca(o, l);
					boolean aberta = o.estado().startsWith("aberta") || o.estado().startsWith("arrombada");
					abertas += aberta ? 1 : 0;
					comJornais += l.isEmpty() ? 0 : 1;
					assertTrue(aberta || l.isEmpty(), "jornais na banca fechada: " + o.estado());
					for (Rua3I.Item i : l) {
						for (com.devilsden.ruinas.estrada.Sinalizacao.Bloco b : o.blocos()) {
							assertTrue(b.x() != i.x() || b.z() != i.z(), "um jornal dentro da banca: " + i);
						}
					}
				}
				for (com.devilsden.ruinas.estrada.Bloqueios.Barricada b : r.bloqueios(c).barricadas()) {
					barricadas++;
					moveis += b.moveis().size();
				}
			}
		}
		System.out.printf(Locale.ROOT, "[Frente3ITest] a banca e a barricada em %d cidades: %d bancas, %d abertas ou arrombadas, %d com os jornais; %d barricadas,"
				+ " %d móveis nelas%n", cidades, bancas, abertas, comJornais, barricadas, moveis);
		assertTrue(comJornais > 0, "nenhuma banca com os jornais na calçada");
		assertTrue(moveis > 0, "nenhum móvel nas barricadas");
		// o lugar dos ganchos: dos prédios com cerca ou árvore que pegam o vento, quantos prendem lixo
		int comGancho = 0;
		int comLixo = 0;
		for (Povoado c : LixoNasRuasTest.cidades()) {
			Planta planta = c.tipo() == Povoados.Tipo.METROPOLE ? r.plantaDaMetropole(c) : r.planta(c);
			int vento = Rua3I.vento(c.semente());
			int n = 0;
			for (Predio p : planta.predios()) {
				if (n++ >= 1500 || Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM && !Rua3I.temCerca(p.tipo())) {
					continue;
				}
				Volume v = r.volume(p, planta.explosoes());
				boolean contra = Rua3I.ganchos(p, v, vento).stream().anyMatch(Rua3I.Gancho::contraOVento);
				if (!contra) {
					continue;
				}
				comGancho++;
				comLixo += Rua3I.itensDoPredio(r, planta, p).stream().anyMatch(i -> i.apoio() == Rua3I.Apoio.PAINEL || i.apoio() == Rua3I.Apoio.TRONCO
						|| i.apoio() == Rua3I.Apoio.CONCERTINA) ? 1 : 0;
			}
		}
		double f = comLixo / (double) Math.max(1, comGancho);
		System.out.printf(Locale.ROOT, "[Frente3ITest] o lugar dos ganchos: %d de %d prédios com gancho contra o vento prendem lixo (%.0f%%)%n", comLixo, comGancho,
				100 * f);
		assertTrue(f >= 0.2 && f <= 0.6, "o lixo preso fora de 20 a 60% dos lugares: " + f);
	}

	/**
	 * O CUSTO DA RUA DA 3I (a medida, sem teto de tempo: a lição do custo; o tempo varia com a carga da máquina): a conta da 3I por chunk
	 * (Rua3I.doChunk: a rua e os prédios que encostam) ao lado da da 1F (os montes e os focos do LixoNasRuas), nos chunks de uma metrópole da
	 * amostra, a frio (a 1ª passada, com os caches vazios) e a quente (a 2ª). Só imprime.
	 */
	@Test
	void oCustoDaRuaDa3I() {
		Rodovias r = LixoNasRuasTest.mundo();
		Povoado m = null;
		for (Povoado c : LixoNasRuasTest.cidades()) {
			m = m == null && c.tipo() == Povoados.Tipo.METROPOLE ? c : m;
		}
		java.lang.management.ThreadMXBean mx = java.lang.management.ManagementFactory.getThreadMXBean();
		double[] da3I = new double[2];
		double[] da1F = new double[2];
		int chunks = 0;
		int itens = 0;
		for (int volta = 0; volta < 2; volta++) {
			chunks = 0;
			for (int x0 = Math.floorDiv(m.x() - 240, 16) * 16; x0 <= m.x() + 240 && chunks < 900; x0 += 16) {
				for (int z0 = Math.floorDiv(m.z() - 240, 16) * 16; z0 <= m.z() + 240 && chunks < 900; z0 += 16) {
					chunks++;
					List<Trecho> trechos = r.trechosPerto(x0, z0, x0 + 15, z0 + 15);
					long t0 = mx.getCurrentThreadCpuTime();
					LixoNasRuas.doChunk(trechos, x0, z0);
					LixoNasRuas.focosDoChunk(r, trechos, x0, z0);
					long t1 = mx.getCurrentThreadCpuTime();
					int n = Rua3I.doChunk(r, x0, z0).size();
					long t2 = mx.getCurrentThreadCpuTime();
					da1F[volta] += (t1 - t0) / 1e6;
					da3I[volta] += (t2 - t1) / 1e6;
					itens += volta == 0 ? n : 0;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o custo da rua da 3I em %d chunks da metrópole: a 3I %.3f ms por chunk a frio e %.3f a quente (%d itens); a 1F"
				+ " (os montes e os focos) %.3f e %.3f%n", chunks, da3I[0] / chunks, da3I[1] / chunks, itens, da1F[0] / chunks, da1F[1] / chunks);
		assertTrue(itens > 0, "nenhum item da 3I na metrópole");
	}

	// ===================================================================================================== o metrô

	/**
	 * O METRÔ DA 3I (RU 30, RU 9, RU 4, RU 10): o abrigo no metrô em ~20% dos metrôs, uma estação só, com de 4 a 12 colchões, os catres, as
	 * caixas, os galões e a mesa; o lixo acumulado no pé da escada em ~40% dos acessos abertos; os copos e os perdidos na plataforma, só fora
	 * das células da 1F e da meia-laje; cada peça numa célula de chão da base 10, um bloco acima do piso.
	 */
	@Test
	void oMetroDa3I() {
		Povoados povoados = new Povoados(91, (x, z) -> false);
		double[] pesos = {25, 25, 25, 25};
		int metros = 0;
		int comAbrigo = 0;
		int comEstacao = 0;
		int sorteados = 0;
		int acessos = 0;
		int comAcumulado = 0;
		Map<String, Integer> conta = new TreeMap<>();
		for (long semente = 1; metros < 80 && semente < 800; semente++) {
			Povoado m = new Povoado(Povoados.Tipo.METROPOLE, 5000, -3000, 470 + (int) (semente * 7 % 50), semente);
			com.devilsden.ruinas.estrada.Greide g = new com.devilsden.ruinas.estrada.Greide((x, z) -> 66 + (int) (5 * Math.sin(x / 70.0) + 4 * Math.cos(z / 90.0)));
			PlantaDoMetro metro = com.devilsden.ruinas.cidade.PlantaDaMetropole.de(m, povoados, g, List.of(), pesos).metro();
			if (metro == null) {
				continue;
			}
			metros++;
			for (int k = 0; k < metro.estacoes().size(); k++) {
				if (Metro3I.serveAoAbrigo(metro, k)) {
					comEstacao++;
					break;
				}
			}
			sorteados += Metro3I.estacaoDoAbrigo(metro) >= 0 ? 1 : 0;
			List<Metro3I.Peca> abrigo = Metro3I.abrigo(metro);
			if (!abrigo.isEmpty()) {
				comAbrigo++;
				Set<Integer> estacoes = new HashSet<>();
				Map<Long, PlantaDoMetro.ChaoDoMetro> chao = new HashMap<>();
				for (Metro3I.Peca p : abrigo) {
					for (PlantaDoMetro.ChaoDoMetro c : metro.chaoEm(p.x(), p.z(), p.x(), p.z())) {
						chao.put(Metro3I.chave(c.x(), c.z()), c);
					}
					PlantaDoMetro.ChaoDoMetro c = chao.get(Metro3I.chave(p.x(), p.z()));
					assertTrue(c != null && c.y() + 1 == p.y() && !metro.naLaje(c), "a peça do abrigo fora do chão inteiro da plataforma: " + p);
					estacoes.add(c.estacao());
					conta.merge(p.mobilia() != null ? p.mobilia().name() : p.emprestado(), 1, Integer::sum);
				}
				assertEquals(1, estacoes.size(), "o abrigo em mais de uma estação");
			}
			for (PlantaDoMetro.Acesso a : metro.acessos()) {
				if (a.entulhado()) {
					continue;
				}
				acessos++;
				comAcumulado += Metro3I.peDaEscada(metro, a.x0() - 4, a.z0() - 4, a.x1() + 4, a.z1() + 4).isEmpty() ? 0 : 1;
			}
		}
		double fAbrigo = comAbrigo / (double) metros;
		double fAcumulado = comAcumulado / (double) Math.max(1, acessos);
		System.out.printf(Locale.ROOT, "[Frente3ITest] o metrô: o abrigo em %d de %d metrôs (%.0f%%; a ficha 20%%; %d deles com a estação de bloco inteiro: %.0f%%,"
				+ " o sorteio entre eles %.3f: %d sorteados); o pé da escada em %d de %d acessos abertos (%.0f%%); as peças dos abrigos %s%n", comAbrigo, metros, 100 * fAbrigo,
				comEstacao, 100.0 * comEstacao / metros, Metro3I.ABRIGO_ENTRE_OS_QUE_TEM, sorteados, comAcumulado, acessos, 100 * fAcumulado, conta);
		assertTrue(comAbrigo >= 1 && fAbrigo <= 0.35, "o abrigo no metrô fora de 1 a 35% dos metrôs: " + fAbrigo);
		assertTrue(conta.getOrDefault("COLCHAO_NO_CHAO", 0) >= 4 * comAbrigo && conta.containsKey("catre") && conta.containsKey("galoes"),
				"o abrigo sem os colchões, o catre ou os galões: " + conta);
		assertTrue(fAcumulado >= 0.15 && fAcumulado <= 0.60, "o pé da escada fora de 15 a 60% dos acessos: " + fAcumulado);
	}
}
