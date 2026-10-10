package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.FaixaDoAviao;
import com.devilsden.ruinas.cidade.HashDeAntes;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.QuedaNaMetropole;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Classe;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Corte;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Jeito;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.NoChunk;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Plano;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regra;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Regras;
import com.devilsden.ruinas.cidade.QuedaNaMetropole.Zona;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Coluna;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Faixa;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Obras;
import com.devilsden.ruinas.estrada.ObrasDaQueda.Tipo;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * AS OBRAS DA QUEDA DE AVIÃO DENTRO DA METRÓPOLE (M4A2h-c, 10/10/2026; ObrasDaQueda, os postes e o canteiro do Estrada.place, a
 * Sinalizacao.daMetropole; o plano do M4A2h, 5.4, com a crítica, 2, 3, 8 e 16). Nas 500 primeiras metrópoles dos 5 mundos do FerroviasTest
 * (os sais 11 a 55, 98 × 98 km, o relevo de mentira, o Rodovias de verdade), todas com a chave "todas" (cada uma com a queda), pela conta
 * pura de cada chunk (o que o escritor põe no mundo é a tradução fina dela), confere os testes 1 a 9 do plano, cada um com A PROVA (a regra
 * da produção desligada, ou a ordem do Estrada.place trocada, faz o teste reprovar):
 * 1. a ordem dos chunks: as obras, os postes e o mobiliário de cada chunk iguais noutra instância com os chunks embaralhados (o molde do
 *    FerroviaNoMundoTest), e o mundo que os postes e a obra escrevem (um simulador das duas escritas) igual nas duas ordens; a prova: o
 *    poste pela regra de antes, só o pé (QuedaNaMetropole.Regra.PEGADA_DO_POSTE desligada: o braço e o caído ficam pelo mundo);
 * 2. o topo é um só: as colunas do núcleo das obras são as do índice da queda, cada uma com o QuedaNaMetropole.Plano.topo, e a coluna
 *    escrita (as faixas simuladas sobre a coluna que estava ali) acaba nele; a prova: a obra sem limpar acima (Regra.LIMPAR_ACIMA);
 * 3. nenhum limiar acordado (a lição a-obra-nova-nao-acorda-o-limiar-pela-metade): o degrau CRIADO na beira do núcleo (com a obra menos sem
 *    ela) até 2, fora da rampa da cratera; nenhuma coluna do núcleo onde a rua viraria ponte ou aterraria a vala na ordem do Estrada.place
 *    (lida do fonte); as provas: o passo chamado antes das ruas (a ordem trocada no simulador) e a base do lote pela regra de antes
 *    (QuedaNaMetropole.Regra.PISO_DO_LOTE desligada);
 * 4. o metrô: sobre a linha rasa, o núcleo cava no máximo 1 e fica acima do teto do túnel; a cratera a 3 ou mais de toda linha; nada nas
 *    reservas dos acessos nem nos afundamentos; a prova: a regra do fundo desligada (QuedaNaMetropole.Regra.FUNDO_SOBRE_O_METRO);
 * 5. nada de pé no núcleo nem nos montes: nenhuma peça de poste (o pé, o braço, o caído), semáforo, placa, abrigo ou faixa de pedestre neles
 *    (o bicicletário é só das vilas); a prova: o mobiliário sem ler a queda (Regra.MOBILIARIO: o braço do vizinho entra);
 * 6. os estados forçados: cada objeto na zona forçada num estado da tabela 4.8 (no fogo, o mínimo ou pior), e as chances da tabela a 3
 *    desvios; a prova: o mobiliário sem ler a queda;
 * 7. os montes: nenhum monte do ObrasDaQueda num lote (o do lote golpeado é do Arquiteto) nem além do raio − 24, e o plano sem monte num lote
 *    intocado; a prova: o monte sem a regra do lote (Regra.MONTE_FORA_DOS_LOTES);
 * 8. nenhuma meia árvore: as árvores do canteiro no núcleo, nos montes e nas zonas saem inteiras, ficam no toco ou inteiras; a prova: a
 *    árvore sem ler a queda (o tronco furando o monte);
 * 9. o custo por chunk (o plano, 4.9: 1 ms a mais) e o da sinalização da cidade (+ 20%); a prova: a primeira medida fixa o número.
 * As medidas saem como [medida] (docs/arquitetura/08-cidades-e-estradas.md, "O chão, os postes e o mobiliário").
 */
class ObrasDaQuedaTest {
	static final long[] SAIS = {11, 22, 33, 44, 55};
	static final int LADO = 98304;
	static final double[] PESOS = {25, 25, 25, 25};
	static final int QUEDAS = 500;
	static final Regras TODAS = Regras.PADRAO.comTodas(true);
	/** O teto do custo por chunk (o plano, 4.9: "1 ms a mais"); o pior chunk pode passar dele (o primeiro de uma queda), a mediana não. */
	static final double MS_POR_CHUNK = 1.0;

	static final Map<Long, Rodovias> MUNDOS = new LinkedHashMap<>();
	static final Medidas M = new Medidas();

	// =========================================================================================================== o mundo
	static Rodovias mundo(long sal) {
		return new Rodovias(HashDeAntes.povoados(sal), RelevoDeMentira::chao, HashDeAntes.vulcoes(sal), (x, z) -> PESOS, true);
	}

	static PlantaDaMetropole planta(Rodovias r, Povoado m, Regras regras) {
		return PlantaDaMetropole.de(m, r.povoados(), r.greide(), r.rodoviasDaCidade(m), PESOS, r.aeroportos().aeroportos().sitio(m), regras);
	}

	static List<Povoado> metropoles(Rodovias r) {
		List<Povoado> l = new ArrayList<>();
		for (int cx = 0; cx < LADO / Povoados.CELULA_METROPOLE; cx++) {
			for (int cz = 0; cz < LADO / Povoados.CELULA_METROPOLE; cz++) {
				Povoado m = r.povoados().metropoleDaCelula(cx, cz);
				if (m != null) {
					l.add(m);
				}
			}
		}
		return l;
	}

	static Sinalizacao sinalizacao(Rodovias r, PlantaDaMetropole planta, Set<ObrasDaQueda.Regra> desligadas) {
		return Sinalizacao.daMetropole(planta, r.povoados(), r.greide(), r.desgaste(), r.rodoviasDaCidade(planta.metropole()), desligadas);
	}

	/** Uma queda dos mundos: o sal e a metrópole (o plano é refeito quando um teste precisa: a memória). */
	record Caso(long sal, Povoado m) {
	}

	/** As medidas de todas as quedas (cada mundo numa thread, juntadas na ordem dos mundos). */
	static final class Medidas {
		int quedas;
		int semLugar;
		// 2. o topo
		long nucleo;
		long nucleoDaObra;
		long nucleoForaDoIndice;
		long nucleoFaltando;
		long topoDiferente;
		long simuladaDiferente;
		Map<Integer, Long> marcas = new TreeMap<>();
		Map<String, Long> materiais = new TreeMap<>();
		// 3. o limiar
		long beiras;
		long beirasNaCratera;
		Map<Integer, Long> degrauCriado = new TreeMap<>();
		Map<Integer, Long> degrauCriadoNaCratera = new TreeMap<>();
		Map<Integer, Long> degrauDepois = new TreeMap<>();
		List<String> degrausAltos = new ArrayList<>();
		long pistaPlana;
		long pistaPlanaComDegrau;
		long ruaNoNucleo;
		long pontesNaOrdem;
		long pontesAntesDasRuas;
		long aterradasAntesDasRuas;
		// 4. o metrô
		long sobreRasa;
		long fundoSobreRasa;
		long abaixoDoTeto;
		long crateraPertoDoMetro;
		long naReserva;
		// 5. de pé no núcleo
		long postes;
		long postesQueNascem;
		long postesMudados;
		long postesApagados;
		long pecasNoNucleo;
		long objetos;
		long blocosNoNucleo;
		long pinturasNoNucleo;
		Map<String, Long> naQueda = new TreeMap<>();
		// 6. os estados forçados
		Map<String, Map<String, Long>> tabelas = new TreeMap<>();
		Map<String, Long> foraDaTabela = new TreeMap<>();
		List<String> exemplosForaDaTabela = new ArrayList<>();
		// 7. os montes
		long montes;
		long montesEmLote;
		long montesForaDoRaio;
		long montePlanoEmLoteIntocado;
		long queimadas;
		// 8. as árvores
		long arvores;
		long arvoresNoMonte;
		long meiasArvores;
		Map<String, Long> arvoresPorZona = new TreeMap<>();
		// 9. o custo
		List<Double> msPorChunk = new ArrayList<>();
		List<Double> msDaSinalizacao = new ArrayList<>();
		long chunks;
		// as quedas que as provas usam
		List<Caso> casos = new ArrayList<>();
		List<Caso> comArvoreNoMonte = new ArrayList<>();
		List<Caso> sobreARasa = new ArrayList<>();
		List<Caso> comNucleoNoLote = new ArrayList<>();
		List<Caso> pelaAvenida = new ArrayList<>();
		// por queda: as colunas do núcleo, o maior corte e aterro, os montes, as queimadas
		List<int[]> porQueda = new ArrayList<>();

		void juntar(Medidas o) {
			this.quedas += o.quedas;
			this.semLugar += o.semLugar;
			this.nucleo += o.nucleo;
			this.nucleoDaObra += o.nucleoDaObra;
			this.nucleoForaDoIndice += o.nucleoForaDoIndice;
			this.nucleoFaltando += o.nucleoFaltando;
			this.topoDiferente += o.topoDiferente;
			this.simuladaDiferente += o.simuladaDiferente;
			somar(this.marcas, o.marcas);
			somar(this.materiais, o.materiais);
			this.beiras += o.beiras;
			this.beirasNaCratera += o.beirasNaCratera;
			somar(this.degrauCriado, o.degrauCriado);
			somar(this.degrauCriadoNaCratera, o.degrauCriadoNaCratera);
			somar(this.degrauDepois, o.degrauDepois);
			this.degrausAltos.addAll(o.degrausAltos);
			this.pistaPlana += o.pistaPlana;
			this.pistaPlanaComDegrau += o.pistaPlanaComDegrau;
			this.ruaNoNucleo += o.ruaNoNucleo;
			this.pontesNaOrdem += o.pontesNaOrdem;
			this.pontesAntesDasRuas += o.pontesAntesDasRuas;
			this.aterradasAntesDasRuas += o.aterradasAntesDasRuas;
			this.sobreRasa += o.sobreRasa;
			this.fundoSobreRasa += o.fundoSobreRasa;
			this.abaixoDoTeto += o.abaixoDoTeto;
			this.crateraPertoDoMetro += o.crateraPertoDoMetro;
			this.naReserva += o.naReserva;
			this.postes += o.postes;
			this.postesQueNascem += o.postesQueNascem;
			this.postesMudados += o.postesMudados;
			this.postesApagados += o.postesApagados;
			this.pecasNoNucleo += o.pecasNoNucleo;
			this.objetos += o.objetos;
			this.blocosNoNucleo += o.blocosNoNucleo;
			this.pinturasNoNucleo += o.pinturasNoNucleo;
			somar(this.naQueda, o.naQueda);
			for (Map.Entry<String, Map<String, Long>> e : o.tabelas.entrySet()) {
				somar(this.tabelas.computeIfAbsent(e.getKey(), k -> new TreeMap<>()), e.getValue());
			}
			somar(this.foraDaTabela, o.foraDaTabela);
			this.exemplosForaDaTabela.addAll(o.exemplosForaDaTabela);
			this.montes += o.montes;
			this.montesEmLote += o.montesEmLote;
			this.montesForaDoRaio += o.montesForaDoRaio;
			this.montePlanoEmLoteIntocado += o.montePlanoEmLoteIntocado;
			this.queimadas += o.queimadas;
			this.arvores += o.arvores;
			this.arvoresNoMonte += o.arvoresNoMonte;
			this.meiasArvores += o.meiasArvores;
			somar(this.arvoresPorZona, o.arvoresPorZona);
			this.msPorChunk.addAll(o.msPorChunk);
			this.msDaSinalizacao.addAll(o.msDaSinalizacao);
			this.chunks += o.chunks;
			this.casos.addAll(o.casos);
			this.comArvoreNoMonte.addAll(o.comArvoreNoMonte);
			this.sobreARasa.addAll(o.sobreARasa);
			this.comNucleoNoLote.addAll(o.comNucleoNoLote);
			this.pelaAvenida.addAll(o.pelaAvenida);
			this.porQueda.addAll(o.porQueda);
		}
	}

	static <K> void somar(Map<K, Long> a, Map<K, Long> b) {
		b.forEach((k, v) -> a.merge(k, v, Long::sum));
	}

	static <K> void mais(Map<K, Long> m, K k) {
		m.merge(k, 1L, Long::sum);
	}

	@BeforeAll
	static void medir() throws Exception {
		long t0 = System.nanoTime();
		Map<Long, List<Povoado>> porMundo = new LinkedHashMap<>();
		int n = 0;
		for (long sal : SAIS) {
			Rodovias r = mundo(sal);
			MUNDOS.put(sal, r);
			List<Povoado> l = new ArrayList<>();
			for (Povoado m : metropoles(r)) {
				if (n++ < QUEDAS) {
					l.add(m);
				}
			}
			porMundo.put(sal, l);
		}
		// cada mundo numa thread (nada é dividido entre os mundos); as medidas juntadas na ordem deles
		ExecutorService pool = Executors.newFixedThreadPool(SAIS.length);
		List<Future<Medidas>> futuros = new ArrayList<>();
		for (Map.Entry<Long, List<Povoado>> e : porMundo.entrySet()) {
			Rodovias r = MUNDOS.get(e.getKey());
			long sal = e.getKey();
			futuros.add(pool.submit(() -> {
				Medidas md = new Medidas();
				for (Povoado m : e.getValue()) {
					medir(sal, r, m, md);
				}
				return md;
			}));
		}
		for (Future<Medidas> f : futuros) {
			M.juntar(f.get());
		}
		pool.shutdown();
		System.out.printf(Locale.ROOT, "[medida] as obras da queda: %d quedas (%d sem lugar) nos %d mundos, %d chunks, %.1f s%n", M.quedas, M.semLugar,
				SAIS.length, M.chunks, (System.nanoTime() - t0) / 1e9);
	}

	/** Tudo o que os testes leem de uma queda (o plano não fica guardado: a memória). */
	static void medir(long sal, Rodovias r, Povoado m, Medidas md) {
		PlantaDaMetropole planta = planta(r, m, TODAS);
		Plano q = planta.queda();
		if (q == null) {
			md.semLugar++;
			return;
		}
		md.quedas++;
		Caso caso = new Caso(sal, m);
		md.casos.add(caso);
		Greide g = r.greide();
		Desgaste d = r.desgaste();
		List<Plano> quedas = List.of(q);
		Set<Long> doIndice = new HashSet<>();
		Map<Long, Coluna> nucleo = new HashMap<>();
		Map<Long, Coluna> montes = new HashMap<>();
		int menorDelta = 0;
		int maiorDelta = 0;
		int queimadas = 0;
		boolean noLote = false;
		boolean sobreRasa = false;
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			NoChunk no = q.porChunk(cx, cz);
			long t0 = System.nanoTime();
			Obras obras = ObrasDaQueda.doChunk(q, planta, g, d, r.povoados(), cx * 16, cz * 16, Set.of());
			md.msPorChunk.add((System.nanoTime() - t0) / 1e6);
			md.chunks++;
			for (int z = cz * 16; z < cz * 16 + 16; z++) {
				for (int x = cx * 16; x < cx * 16 + 16; x++) {
					if (no.zona(x, z) == Zona.NUCLEO) {
						doIndice.add(ObrasDaQueda.chave(x, z));
					}
				}
			}
			for (Coluna c : obras.colunas()) {
				if (Math.floorDiv(c.x(), 16) != cx || Math.floorDiv(c.z(), 16) != cz) {
					throw new AssertionError("a coluna " + c.x() + ", " + c.z() + " fora do chunk " + cx + ", " + cz);
				}
				switch (c.tipo()) {
					case NUCLEO -> nucleo.put(ObrasDaQueda.chave(c.x(), c.z()), c);
					case MONTE -> montes.put(ObrasDaQueda.chave(c.x(), c.z()), c);
					default -> queimadas++;
				}
			}
		}
		md.queimadas += queimadas;
		// 2. o topo é um só
		md.nucleo += doIndice.size();
		md.nucleoDaObra += nucleo.size();
		for (long k : doIndice) {
			if (!nucleo.containsKey(k)) {
				md.nucleoFaltando++;
			}
		}
		List<Predio> todos = planta.predios();
		for (Coluna c : nucleo.values()) {
			if (!doIndice.contains(ObrasDaQueda.chave(c.x(), c.z()))) {
				md.nucleoForaDoIndice++;
			}
			if (c.topo() != q.topo(c.x(), c.z())) {
				md.topoDiferente++;
			}
			int delta = q.marca(c.x(), c.z()).delta();
			mais(md.marcas, delta);
			mais(md.materiais, c.faixas().get(1).material().name().toLowerCase(Locale.ROOT));
			menorDelta = Math.min(menorDelta, delta);
			maiorDelta = Math.max(maiorDelta, delta);
			Predio lote = loteEm(todos, c.x(), c.z());
			noLote |= lote != null;
			List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, c.x() & ~15, c.z() & ~15);
			Simulada s = Simulada.antes(planta, ruas, g, d, lote, c.x(), c.z(), quedas, Set.of());
			s.aplicar(c);
			if (s.alto() != c.topo() || s.em(c.topo()) != 'S') {
				md.simuladaDiferente++;
			}
		}
		// 3. o limiar: o degrau criado na beira do núcleo, e a rua que viraria ponte ou aterraria a vala se a obra viesse antes dela
		boolean obraAntesDasRuas = ordemDoPlace().obraAntesDasRuas();
		for (Coluna c : nucleo.values()) {
			degraus(q, planta, g, d, todos, c, nucleo.keySet(), md);
			int[] p = ponte(q, planta, g, c, obraAntesDasRuas);
			md.ruaNoNucleo += p[0];
			md.pontesNaOrdem += p[1];
			int[] proibida = ponte(q, planta, g, c, true);
			md.pontesAntesDasRuas += proibida[1];
			md.aterradasAntesDasRuas += proibida[2];
		}
		// 4. o metrô
		PlantaDoMetro metro = planta.metro();
		List<int[]> reservas = new ArrayList<>(planta.reservas());
		if (metro != null) {
			reservas.addAll(metro.afundamentos());
		}
		for (Coluna c : nucleo.values()) {
			int[] rasa = sobreARasa(metro, c.x(), c.z());
			if (rasa != null) {
				sobreRasa = true;
				md.sobreRasa++;
				if (c.topo() - q.base(c.x(), c.z()) < -1) {
					md.fundoSobreRasa++;
				}
				if (rasa[0] == 1 && c.topo() <= rasa[1]) {
					md.abaixoDoTeto++;
				}
			}
			if (q.jeito() == Jeito.MERGULHO && metro != null && distanciaDasLinhas(metro, c.x(), c.z()) < 3) {
				md.crateraPertoDoMetro++;
			}
			if (emAlguma(reservas, c.x(), c.z())) {
				md.naReserva++;
			}
		}
		for (Coluna c : montes.values()) {
			if (emAlguma(reservas, c.x(), c.z())) {
				md.naReserva++;
			}
		}
		// 7. os montes
		double borda = m.raio() - PlantaDaMetropole.BORDA_DO_CHAO;
		for (Coluna c : montes.values()) {
			md.montes++;
			if (loteEm(todos, c.x(), c.z()) != null) {
				md.montesEmLote++;
			}
			if (Math.hypot(c.x() + 0.5 - m.x(), c.z() + 0.5 - m.z()) > borda) {
				md.montesForaDoRaio++;
			}
		}
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			NoChunk no = q.porChunk(cx, cz);
			for (int z = cz * 16; z < cz * 16 + 16; z++) {
				for (int x = cx * 16; x < cx * 16 + 16; x++) {
					if (no.zona(x, z) != Zona.MONTE) {
						continue;
					}
					Predio lote = loteEm(todos, x, z);
					if (lote != null && (q.corte(lote) == null || !q.corte(lote).classe().golpe())) {
						md.montePlanoEmLoteIntocado++;
					}
				}
			}
		}
		// 5 e 6. os postes de luz das ruas da cidade perto da queda
		int[] ext = q.extensao();
		for (Trecho t : planta.ruas()) {
			if (!encosta(t, ext)) {
				continue;
			}
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, d)) {
				if (p.x() < ext[0] - 8 || p.x() > ext[2] + 8 || p.z() < ext[1] - 8 || p.z() > ext[3] + 8) {
					continue;
				}
				md.postes++;
				PostesDeLuz.Poste depois = ObrasDaQueda.poste(quedas, p, Set.of());
				Zona zona = q.zona(p.x(), p.z());
				if (zona == Zona.VOO_BAIXO || zona == Zona.ASA_BAIXA) {
					QuedaNaMetropole.Forcado f = q.estadoDoObjeto(QuedaNaMetropole.Objeto.POSTE, p.x(), p.z());
					mais(md.tabelas.computeIfAbsent("POSTE " + zona, k -> new TreeMap<>()), f.estado().name());
				}
				if (depois == null) {
					md.postesApagados++;
					continue;
				}
				md.postesQueNascem++;
				if (depois != p) {
					md.postesMudados++;
				}
				md.pecasNoNucleo += pecasNoNucleo(q, depois);
				permitido(md, "POSTE", zona, depois.estado().name(), q.metropole() + " " + p.x() + "," + p.z());
			}
		}
		// 5 e 6. o mobiliário (a Sinalizacao): nada no núcleo nem nos montes, os estados da tabela, as chances
		long ts = System.nanoTime();
		Sinalizacao s = sinalizacao(r, planta, Set.of());
		md.msDaSinalizacao.add((System.nanoTime() - ts) / 1e6);
		noNucleo(q, s, md);
		for (Sinalizacao.NaQueda nq : s.naQueda()) {
			mais(md.naQueda, (nq.objeto() == null ? "FAIXA" : nq.objeto().name()) + " " + nq.depois().split(",")[0]);
			if (nq.objeto() != null && (nq.zona() == Zona.VOO_BAIXO || nq.zona() == Zona.ASA_BAIXA) && !"-".equals(nq.tabela())) {
				mais(md.tabelas.computeIfAbsent(nq.objeto() + " " + nq.zona(), k -> new TreeMap<>()), nq.tabela().toUpperCase(Locale.ROOT));
			}
		}
		estados(q, s, md);
		// 8. as árvores do canteiro
		arvores(q, planta, g, d, todos, nucleo, montes, md, caso);
		if (sobreRasa) {
			md.sobreARasa.add(caso);
		}
		if (noLote) {
			md.comNucleoNoLote.add(caso);
		}
		if (q.jeito() == Jeito.AVENIDA) {
			md.pelaAvenida.add(caso);
		}
		md.porQueda.add(new int[] {nucleo.size(), menorDelta, maiorDelta, montes.size(), queimadas});
	}

	// ============================================================================================ os ajudantes
	static Predio loteEm(List<Predio> predios, int x, int z) {
		for (Predio p : predios) {
			if (p.contem(x, z)) {
				return p;
			}
		}
		return null;
	}

	static boolean emAlguma(List<int[]> rets, int x, int z) {
		for (int[] r : rets) {
			if (x >= r[0] && x <= r[2] && z >= r[1] && z <= r[3]) {
				return true;
			}
		}
		return false;
	}

	static boolean encosta(Trecho t, int[] ext) {
		double ax = Double.MAX_VALUE;
		double az = Double.MAX_VALUE;
		double bx = -Double.MAX_VALUE;
		double bz = -Double.MAX_VALUE;
		for (int i = 0; i < t.xs().length; i++) {
			ax = Math.min(ax, t.xs()[i]);
			az = Math.min(az, t.zs()[i]);
			bx = Math.max(bx, t.xs()[i]);
			bz = Math.max(bz, t.zs()[i]);
		}
		return bx + 16 >= ext[0] && ax - 16 <= ext[2] && bz + 16 >= ext[1] && az - 16 <= ext[3];
	}

	/**
	 * A coluna fica sobre uma linha RASA do metrô? {1 se fica sobre a vala (|lado| ≤ 8: o túnel e a estação), o y do teto (o topo do lastro
	 * mais 7)} ou {0, 0} no retângulo do plano (o da Cidade: ±8 mais 1); null fora.
	 */
	static int[] sobreARasa(PlantaDoMetro metro, int x, int z) {
		if (metro == null) {
			return null;
		}
		for (PlantaDoMetro.Linha l : metro.linhas()) {
			if (l.classe() != PlantaDoMetro.Classe.RASA) {
				continue;
			}
			int s = l.s(x, z);
			int lado = l.lado(x, z);
			if (s < l.de() - 1 || s > l.ate() + 1 || Math.abs(lado) > 9) {
				continue;
			}
			if (s >= l.de() && s <= l.ate() && Math.abs(lado) <= 8) {
				return new int[] {1, (int) Math.floor(l.cotaEm(s)) + 7};
			}
			return new int[] {0, 0};
		}
		return null;
	}

	/** A distância da coluna ao retângulo de toda linha do metrô (o túnel ±8, o da Cidade do plano). */
	static double distanciaDasLinhas(PlantaDoMetro metro, int x, int z) {
		double menor = Double.MAX_VALUE;
		for (PlantaDoMetro.Linha l : metro.linhas()) {
			int x0 = Math.min(l.x(l.de(), -8), l.x(l.ate(), 8));
			int x1 = Math.max(l.x(l.de(), -8), l.x(l.ate(), 8));
			int z0 = Math.min(l.z(l.de(), -8), l.z(l.ate(), 8));
			int z1 = Math.max(l.z(l.de(), -8), l.z(l.ate(), 8));
			double dx = Math.max(0, Math.max(x0 - x, x - x1));
			double dz = Math.max(0, Math.max(z0 - z, z - z1));
			menor = Math.min(menor, Math.hypot(dx, dz));
		}
		return menor;
	}

	/** As peças do poste (as colunas das PostesDeLuz.pecas) no núcleo ou num monte. */
	static int pecasNoNucleo(Plano q, PostesDeLuz.Poste p) {
		int n = 0;
		for (PostesDeLuz.Peca pc : PostesDeLuz.pecas(p)) {
			Zona z = q.zona(p.x() + pc.dx(), p.z() + pc.dz());
			if (z == Zona.NUCLEO || z == Zona.MONTE) {
				n++;
			}
		}
		return n;
	}

	/** Os blocos e as pinturas do mobiliário no núcleo ou num monte. */
	static void noNucleo(Plano q, Sinalizacao s, Medidas md) {
		for (Sinalizacao.Objeto o : s.objetos()) {
			md.objetos++;
			for (Sinalizacao.Bloco b : o.blocos()) {
				Zona z = q.zona(b.x(), b.z());
				if (z == Zona.NUCLEO || z == Zona.MONTE) {
					md.blocosNoNucleo++;
				}
			}
		}
		for (Sinalizacao.Pintura p : s.pinturas()) {
			Zona z = q.zona(p.x(), p.z());
			if (z == Zona.NUCLEO || z == Zona.MONTE) {
				md.pinturasNoNucleo++;
			}
		}
	}

	/**
	 * Os estados que a tabela 4.8 deixa em cada zona (o caído que não deita fora do núcleo fica no toco: o semáforo, o sumido; a placa e o
	 * poste, o toco); no fogo, o mínimo ou pior. A zona de cada objeto é a mais forte da pegada que se vê na saída (o pé e o braço do
	 * semáforo, o piso do abrigo, o pé da placa): a da decisão é ela ou mais forte, e o conjunto da mais forte cabe no da mais fraca.
	 */
	static final Map<String, Map<Zona, Set<String>>> PERMITIDOS = new HashMap<>();

	static {
		Map<Zona, Set<String>> poste = new EnumMap<>(Zona.class);
		poste.put(Zona.VOO_BAIXO, Set.of("SUMIDO", "CAIDO", "TOCO"));
		poste.put(Zona.ASA_BAIXA, Set.of("TOCO", "CAIDO", "SUMIDO"));
		poste.put(Zona.FOGO, Set.of("TOCO", "CAIDO", "SUMIDO"));
		PERMITIDOS.put("POSTE", poste);
		Map<Zona, Set<String>> semaforo = new EnumMap<>(Zona.class);
		semaforo.put(Zona.VOO_BAIXO, Set.of("caido", "sumido"));
		semaforo.put(Zona.ASA_BAIXA, Set.of("estrutura", "caido", "sumido"));
		semaforo.put(Zona.FOGO, Set.of("estrutura", "amassado", "caido", "sumido"));
		PERMITIDOS.put("SEMAFORO", semaforo);
		Map<Zona, Set<String>> placa = new EnumMap<>(Zona.class);
		placa.put(Zona.VOO_BAIXO, Set.of("sumida", "caida", "toco"));
		placa.put(Zona.ASA_BAIXA, Set.of("toco", "caida", "sumida"));
		placa.put(Zona.FOGO, Set.of("caida", "toco", "sumida"));
		PERMITIDOS.put("PLACA", placa);
		Map<Zona, Set<String>> abrigo = new EnumMap<>(Zona.class);
		abrigo.put(Zona.VOO_BAIXO, Set.of("sumido", "destruido"));
		abrigo.put(Zona.ASA_BAIXA, Set.of("destruido", "estrutura", "sumido"));
		abrigo.put(Zona.FOGO, Set.of("estrutura", "destruido", "sumido"));
		PERMITIDOS.put("ABRIGO", abrigo);
		Map<Zona, Set<String>> arvore = new EnumMap<>(Zona.class);
		arvore.put(Zona.VOO_BAIXO, Set.of("0", "1"));
		arvore.put(Zona.ASA_BAIXA, Set.of("0", "1"));
		PERMITIDOS.put("ARVORE", arvore);
	}

	static void permitido(Medidas md, String objeto, Zona zona, String estado, String onde) {
		Set<String> ok = PERMITIDOS.get(objeto).get(zona);
		if (ok == null) {
			return;
		}
		mais(md.tabelas.computeIfAbsent("final " + objeto + " " + zona, k -> new TreeMap<>()), estado);
		if (!ok.contains(estado)) {
			mais(md.foraDaTabela, objeto + " " + zona + " " + estado);
			if (md.exemplosForaDaTabela.size() < 10) {
				md.exemplosForaDaTabela.add(objeto + " " + estado + " em " + zona + ", " + onde);
			}
		}
	}

	/** Os estados dos objetos da sinalização nas zonas forçadas (a zona pela pegada que se vê na saída). */
	static void estados(Plano q, Sinalizacao s, Medidas md) {
		for (Sinalizacao.Objeto o : s.objetos()) {
			String objeto = switch (o.tipo()) {
				case SEMAFORO -> "SEMAFORO";
				case PARE, PEDESTRE, ATENCAO, PREFERENCIA -> "PLACA";
				case PONTO_METROPOLE -> "ABRIGO";
				default -> null;
			};
			if (objeto == null) {
				continue;
			}
			List<int[]> pegada = new ArrayList<>();
			if (!objeto.equals("ABRIGO")) {
				pegada.add(new int[] {o.x(), o.z()});
			}
			for (Sinalizacao.Bloco b : o.blocos()) {
				if (objeto.equals("SEMAFORO") && b.coisa() == Sinalizacao.Coisa.BRACO
						|| objeto.equals("ABRIGO") && b.coisa() == Sinalizacao.Coisa.PLATAFORMA) {
					pegada.add(new int[] {b.x(), b.z()});
				}
			}
			Zona pior = Zona.FORA;
			for (int[] c : pegada) {
				Zona z = q.zona(c[0], c[1]);
				if (z.ordinal() < pior.ordinal()) {
					pior = z;
				}
			}
			permitido(md, objeto, pior, o.estado().split(",")[0], o.tipo() + " em " + o.x() + "," + o.z());
		}
	}

	// ------------------------------------------------------------------------------------------- o limiar
	/**
	 * O degrau na beira do núcleo: para cada vizinha (as 4) que não é do núcleo, a superfície dela (a rua, a calçada, o chão; o lote só onde o
	 * arrasado o abriu até o piso; o monte e o prédio de pé ficam fora) contra a da coluna do núcleo antes da obra (a superfície pela conta;
	 * no lote, o piso) e depois dela (o topo + 1). O DEGRAU CRIADO é o de depois menos o de antes (a lição a-obra-nova...).
	 */
	static void degraus(Plano q, PlantaDaMetropole planta, Greide g, Desgaste d, List<Predio> todos, Coluna c, Set<Long> nucleo, Medidas md) {
		int x = c.x();
		int z = c.z();
		List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, x & ~15, z & ~15);
		Predio lote = loteEm(todos, x, z);
		double antes = ObrasDaQueda.superficie(planta, ruas, g, d, lote, x, z);
		double depois = c.topo() + 1;
		boolean cratera = q.jeito() == Jeito.MERGULHO;
		for (int[] v : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
			int nx = x + v[0];
			int nz = z + v[1];
			if (nucleo.contains(ObrasDaQueda.chave(nx, nz)) || q.zona(nx, nz) == Zona.NUCLEO || q.zona(nx, nz) == Zona.MONTE) {
				continue;
			}
			Predio vizinho = loteEm(todos, nx, nz);
			if (vizinho != null) {
				Corte co = q.corte(vizinho);
				if (co == null || co.classe() != Classe.ARRASADO || q.em(co, nx, vizinho.piso() + 1, nz) == FaixaDoAviao.Parte.FORA) {
					continue;
				}
			}
			List<Trecho> ruasV = ObrasDaQueda.ruasPerto(planta, nx & ~15, nz & ~15);
			double sv = ObrasDaQueda.superficie(planta, ruasV, g, d, vizinho, nx, nz);
			int criado = (int) Math.ceil(Math.abs(depois - sv) - Math.abs(antes - sv) - 1e-9);
			// a pista plana: a coluna do núcleo sem marca (o asfalto rachado) ao lado da pista de fora, as duas de bloco inteiro: nenhum degrau
			Leito lc = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
			Leito lv = ruasV.isEmpty() ? null : Leito.em(ruasV, nx, nz);
			if (lote == null && vizinho == null && lc != null && lv != null && lc.faixa() == Leito.Faixa.PISTA && lv.faixa() == Leito.Faixa.PISTA
					&& q.marca(x, z).delta() == 0 && antes == Math.floor(antes) && sv == Math.floor(sv)) {
				md.pistaPlana++;
				if (criado != 0) {
					md.pistaPlanaComDegrau++;
				}
			}
			if (cratera) {
				md.beirasNaCratera++;
				mais(md.degrauCriadoNaCratera, criado);
			} else {
				md.beiras++;
				mais(md.degrauCriado, criado);
				mais(md.degrauDepois, (int) Math.ceil(Math.abs(depois - sv) - 1e-9));
				if (criado > 2 && md.degrausAltos.size() < 40) {
					QuedaNaMetropole.Marca mk = q.marca(x, z);
					double[] tq = q.toque();
					double[] rr = q.rumoDoDeslize();
					double ts = (x + 0.5 - tq[0]) * rr[0] + (z + 0.5 - tq[2]) * rr[1];
					double tl = -(x + 0.5 - tq[0]) * rr[1] + (z + 0.5 - tq[2]) * rr[0];
					double tsv = (nx + 0.5 - tq[0]) * rr[0] + (nz + 0.5 - tq[2]) * rr[1];
					double tlv = -(nx + 0.5 - tq[0]) * rr[1] + (nz + 0.5 - tq[2]) * rr[0];
					md.degrausAltos.add(String.format(Locale.ROOT, "%d em %d,%d (antes %.1f, depois %.1f, vizinha %.1f%s; %s; s %.1f l %.1f, vizinha s %.1f l %.1f, deslize %.1f, sulco %.1f, %s)",
							criado, x, z, antes, depois, sv, lote != null ? ", no lote de " + lote.tipo() : "", mk, ts, tl, tsv, tlv,
							q.sParada() - q.sToque(), q.larguraDoSulco(), q.jeito()));
				}
			}
		}
	}

	/**
	 * A rua da coluna do núcleo e a regra de limiar da Estrada (a ponte, o aterro) pela ordem do Estrada.place: {1 se a coluna é de rua, 1 se a
	 * rua viraria ponte, 1 se a rua aterraria a vala}. Com a obra depois das ruas, a Estrada vê o chão aplainado; antes delas, o topo da obra.
	 */
	static int[] ponte(Plano q, PlantaDaMetropole planta, Greide g, Coluna c, boolean obraAntesDasRuas) {
		List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, c.x() & ~15, c.z() & ~15);
		Leito l = ruas.isEmpty() ? null : Leito.em(ruas, c.x(), c.z());
		if (l == null || l.faixa() == Leito.Faixa.FORA) {
			return new int[3];
		}
		int h = (int) Math.floor(g.altura(l.rua(), l.estacao()));
		int chao = obraAntesDasRuas ? c.topo() : planta.chaoDaPlanta(c.x(), c.z());
		boolean ponte = Leito.ponte(h, chao);
		// sem a ponte, a rua enche do chão até o asfalto (o aterro) e põe o asfalto em h: a vala some
		return new int[] {1, ponte ? 1 : 0, !ponte && chao < h ? 1 : 0};
	}

	/** A ordem do Estrada.place, lida do fonte: as ruas, a Construcao, o ObrasDaQueda e o Mobiliario. */
	record Ordem(int ruas, int construcao, int obra, int mobiliario) {
		boolean obraAntesDasRuas() {
			return this.obra < this.ruas;
		}
	}

	static Ordem ordemDoPlace() {
		try {
			String fonte = Files.readString(Path.of("src", "main", "java", "com", "devilsden", "ruinas", "estrada", "Estrada.java"), StandardCharsets.UTF_8);
			int place = fonte.indexOf("public boolean place(");
			int fim = fonte.indexOf("static Coluna[] colunas(", place);
			String corpo = fonte.substring(place, fim);
			return new Ordem(corpo.indexOf("construir(level, rodovias.desgaste()"), corpo.indexOf("Construcao.construir("),
					corpo.indexOf("ObrasDaQueda.construir("), corpo.indexOf("Mobiliario.construir("));
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	// ------------------------------------------------------------------------------------------- as árvores
	/**
	 * As árvores do canteiro (a regra do Estrada.canteiro, pela conta) nas colunas do núcleo, dos montes e das zonas: a coluna simulada (o
	 * canteiro, a árvore que a queda deixa, a obra) e a meia árvore (troncos que sobram sem ser a árvore inteira de antes, ou o toco).
	 */
	static void arvores(Plano q, PlantaDaMetropole planta, Greide g, Desgaste d, List<Predio> todos, Map<Long, Coluna> nucleo, Map<Long, Coluna> montes,
			Medidas md, Caso caso) {
		boolean noMonte = false;
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			NoChunk no = q.porChunk(cx, cz);
			List<Trecho> ruas = null;
			for (int z = cz * 16; z < cz * 16 + 16; z++) {
				for (int x = cx * 16; x < cx * 16 + 16; x++) {
					Zona zona = no.zona(x, z);
					if (zona == Zona.FORA) {
						continue;
					}
					if (ruas == null) {
						ruas = ObrasDaQueda.ruasPerto(planta, cx * 16, cz * 16);
					}
					Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
					if (l == null || l.faixa() != Leito.Faixa.CANTEIRO) {
						continue;
					}
					int natural = Leito.arvoreDoCanteiro(l.rua(), l.estacao(), l.lado(), d);
					if (natural == 0) {
						continue;
					}
					md.arvores++;
					int altura = ObrasDaQueda.arvore(List.of(q), x, z, natural, Set.of());
					mais(md.arvoresPorZona, zona + " " + (altura == natural ? "inteira" : altura == 1 ? "toco" : "saiu"));
					if (zona == Zona.VOO_BAIXO || zona == Zona.ASA_BAIXA) {
						mais(md.tabelas.computeIfAbsent("ARVORE " + zona, k -> new TreeMap<>()),
								q.estadoDoObjeto(QuedaNaMetropole.Objeto.ARVORE, x, z).estado().name());
						permitido(md, "ARVORE", zona, altura <= 1 ? Integer.toString(altura) : "inteira", q.metropole() + " " + x + "," + z);
					}
					if (zona == Zona.MONTE && montes.containsKey(ObrasDaQueda.chave(x, z))) {
						md.arvoresNoMonte++;
						noMonte = true;
					}
					if (meiaArvore(planta, ruas, g, d, null, x, z, natural, altura, nucleo, montes)) {
						md.meiasArvores++;
					}
				}
			}
		}
		if (noMonte) {
			md.comArvoreNoMonte.add(caso);
		}
	}

	/** A coluna do canteiro com a árvore de 'altura' (a que a queda deixa) depois da obra (núcleo ou monte) tem meia árvore? */
	static boolean meiaArvore(PlantaDaMetropole planta, List<Trecho> ruas, Greide g, Desgaste d, Predio lote, int x, int z, int natural, int altura,
			Map<Long, Coluna> nucleo, Map<Long, Coluna> montes) {
		Leito l = Leito.em(ruas, x, z);
		int h = (int) Math.floor(g.altura(l.rua(), l.estacao()));
		Simulada s = new Simulada();
		s.solido(h);
		for (int y = h + 1; y <= h + altura; y++) {
			s.por(y, 'T');
		}
		if (altura == 0) {
			s.por(h + 1, g.altura(l.rua(), l.estacao()) - h >= 0.5 ? 'S' : 'L');
		}
		Coluna c = nucleo.containsKey(ObrasDaQueda.chave(x, z)) ? nucleo.get(ObrasDaQueda.chave(x, z)) : montes.get(ObrasDaQueda.chave(x, z));
		if (c != null) {
			s.aplicar(c);
		}
		List<Integer> troncos = s.troncos();
		if (troncos.isEmpty()) {
			return false;
		}
		// a árvore que ficou é a de antes inteira (ou o toco), em cima do canteiro
		return !(troncos.size() == altura && troncos.get(0) == h + 1 && troncos.get(troncos.size() - 1) == h + altura);
	}

	/**
	 * A COLUNA SIMULADA: o que cada y tem ('S' bloco firme, 'L' laje de baixo, 'T' tronco; o resto é ar), a coluna de antes da obra pela conta
	 * (a superfície, a laje, a árvore do canteiro; no lote, o núcleo vazio do Arquiteto até o piso) e as faixas da obra aplicadas como o
	 * ObrasDaQueda.escrever as aplica (o vão enche até o primeiro bloco firme; tudo de cima sai).
	 */
	static final class Simulada {
		final TreeMap<Integer, Character> y = new TreeMap<>();
		static final int FUNDO = -64;

		void solido(int ate) {
			for (int k = ate - 16; k <= ate; k++) {
				this.y.put(k, 'S');
			}
		}

		void por(int k, char c) {
			this.y.put(k, c);
		}

		char em(int k) {
			return this.y.getOrDefault(k, 'A');
		}

		static Simulada antes(PlantaDaMetropole planta, List<Trecho> ruas, Greide g, Desgaste d, Predio lote, int x, int z, List<Plano> quedas,
				Set<ObrasDaQueda.Regra> desligadas) {
			Simulada s = new Simulada();
			if (lote != null) {
				// o núcleo vazio do lote arrasado (a parte b): o ar do piso para cima
				s.solido(lote.piso() - 1);
				return s;
			}
			double sup = ObrasDaQueda.superficie(planta, ruas, g, d, null, x, z);
			int base = (int) Math.floor(sup);
			s.solido(base - 1);
			if (sup != base) {
				s.por(base, 'L');
			}
			Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
			if (l != null && l.faixa() == Leito.Faixa.CANTEIRO) {
				int h = (int) Math.floor(g.altura(l.rua(), l.estacao()));
				int altura = ObrasDaQueda.arvore(quedas, x, z, Leito.arvoreDoCanteiro(l.rua(), l.estacao(), l.lado(), d), desligadas);
				if (altura > 0) {
					s.y.remove(h + 1);
					for (int k = h + 1; k <= h + altura; k++) {
						s.por(k, 'T');
					}
				}
			}
			return s;
		}

		void aplicar(Coluna c) {
			for (Faixa f : c.faixas()) {
				switch (f.material()) {
					case LIMPAR_ACIMA -> this.y.tailMap(f.y0(), true).clear();
					case ENCHER -> {
						for (int k = f.y0(); k > f.y0() - ObrasDaQueda.ENCHE; k--) {
							char e = this.em(k);
							if (e == 'S' || e == 'T') {
								break;
							}
							this.y.put(k, 'S');
						}
					}
					case LAJE_DE_ENTULHO -> {
						char e = this.em(f.y0());
						if (e == 'A' || e == 'L') {
							this.y.put(f.y0(), 'L');
						}
					}
					case QUEIMAR -> {
					}
					default -> {
						for (int k = f.y0(); k <= f.y1(); k++) {
							this.y.put(k, 'S');
						}
					}
				}
			}
		}

		int alto() {
			return this.y.isEmpty() ? FUNDO : this.y.lastKey();
		}

		List<Integer> troncos() {
			List<Integer> t = new ArrayList<>();
			this.y.forEach((k, v) -> {
				if (v == 'T') {
					t.add(k);
				}
			});
			return t;
		}
	}

	// ============================================================================================ os testes
	/** 1. A ordem dos chunks: as obras, os postes e o mobiliário iguais noutra instância embaralhada; o mundo dos postes e da obra igual. */
	@Test
	void aOrdemDosChunks() {
		List<Caso> casos = M.casos.subList(0, 8);
		int chunks = 0;
		int colunas = 0;
		for (Caso caso : casos) {
			Rodovias a = MUNDOS.get(caso.sal());
			PlantaDaMetropole pa = planta(a, caso.m(), TODAS);
			Plano qa = pa.queda();
			Rodovias b = mundo(caso.sal());
			PlantaDaMetropole pb = planta(b, caso.m(), TODAS);
			Plano qb = pb.queda();
			Sinalizacao sa = sinalizacao(a, pa, Set.of());
			Sinalizacao sb = sinalizacao(b, pb, Set.of());
			List<Long> ordem = new ArrayList<>(qa.chunks());
			Collections.shuffle(ordem, new Random(7));
			Map<Long, Obras> obrasA = new HashMap<>();
			for (long k : qa.chunks()) {
				obrasA.put(k, ObrasDaQueda.doChunk(qa, pa, a.greide(), a.desgaste(), a.povoados(), (int) (k >> 32) * 16, (int) k * 16, Set.of()));
			}
			for (long k : ordem) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				Obras ob = ObrasDaQueda.doChunk(qb, pb, b.greide(), b.desgaste(), b.povoados(), cx * 16, cz * 16, Set.of());
				assertEquals(obrasA.get(k), ob, "as obras do chunk " + cx + ", " + cz + " de " + caso.m());
				assertEquals(sa.noChunk(cx, cz), sb.noChunk(cx, cz), "o mobiliário do chunk " + cx + ", " + cz);
				assertEquals(sa.pinturasNoChunk(cx, cz), sb.pinturasNoChunk(cx, cz), "as pinturas do chunk " + cx + ", " + cz);
				assertEquals(postesDoChunk(pa, a.desgaste(), List.of(qa), cx, cz, Set.of()), postesDoChunk(pb, b.desgaste(), List.of(qb), cx, cz, Set.of()),
						"os postes do chunk " + cx + ", " + cz);
				chunks++;
				colunas += ob.colunas().size();
			}
			// o mundo dos postes e da obra (o simulador das duas escritas) igual nas duas ordens
			MundoSimulado ida = MundoSimulado.gerar(pa, a, qa, List.of(qa), new ArrayList<>(qa.chunks()), Set.of());
			MundoSimulado volta = MundoSimulado.gerar(pa, a, qa, List.of(qa), ordem, Set.of());
			assertEquals(ida.pecas, volta.pecas, "as peças dos postes em " + caso.m());
		}
		assertTrue(colunas > 10_000, "poucas colunas: " + colunas);
		// a prova: o poste sem a conta da queda (Regra.MOBILIARIO: decidido pelo mundo, o que a vala deixa ou não): o braço e o caído do
		// vizinho por cima do núcleo dependem de quem foi gerado antes (antes da vala, cortados pela limpeza dela; depois, no ar por cima dela
		// ou parados na beira). E a medida da regra de antes da segunda revisão da parte a (só o pé: PEGADA_DO_POSTE desligada): perto do
		// sulco a zona da asa já derruba o poste (sem braço), e o caído que entra no núcleo sai cortado nas duas ordens
		int[] semConta = mundosQueMudam(M.casos.subList(0, 40), TODAS, Set.of(ObrasDaQueda.Regra.MOBILIARIO));
		int[] soOPe = mundosQueMudam(M.casos.subList(0, 20), TODAS.sem(Regra.PEGADA_DO_POSTE), Set.of());
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks de %d quedas embaralhados em instâncias novas, %d colunas das obras iguais, "
				+ "e o mesmo mundo dos postes e da obra nas duas ordens; a prova (o poste sem a conta da queda): o mundo muda com a ordem em %d de %d "
				+ "quedas; só pelo pé (a regra de antes da segunda revisão da parte a), em %d de %d%n", chunks, casos.size(), colunas, semConta[0], semConta[1],
				soOPe[0], soOPe[1]);
		assertTrue(semConta[0] > 0, "a prova da ordem dos chunks não pega: o poste sem a conta da queda dá o mesmo mundo em qualquer ordem");
	}

	/** Em quantas das quedas o mundo simulado dos postes e da obra muda entre a ordem das chaves e a embaralhada: {mudam, quedas}. */
	static int[] mundosQueMudam(List<Caso> casos, Regras regras, Set<ObrasDaQueda.Regra> desligadas) {
		int diferentes = 0;
		for (Caso caso : casos) {
			Rodovias a = MUNDOS.get(caso.sal());
			PlantaDaMetropole p = planta(a, caso.m(), regras);
			Plano q = p.queda();
			List<Long> ordem = new ArrayList<>(q.chunks());
			Collections.shuffle(ordem, new Random(7));
			MundoSimulado ida = MundoSimulado.gerar(p, a, q, List.of(q), new ArrayList<>(q.chunks()), desligadas);
			MundoSimulado volta = MundoSimulado.gerar(p, a, q, List.of(q), ordem, desligadas);
			if (!ida.pecas.equals(volta.pecas)) {
				diferentes++;
			}
		}
		return new int[] {diferentes, casos.size()};
	}

	/** Os postes de luz com o pé no chunk, como a queda os deixa (os que nascem). */
	static List<PostesDeLuz.Poste> postesDoChunk(PlantaDaMetropole planta, Desgaste d, List<Plano> quedas, int cx, int cz, Set<ObrasDaQueda.Regra> desligadas) {
		List<PostesDeLuz.Poste> l = new ArrayList<>();
		for (Trecho t : ObrasDaQueda.ruasPerto(planta, cx * 16, cz * 16)) {
			for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, d)) {
				if (Math.floorDiv(p.x(), 16) == cx && Math.floorDiv(p.z(), 16) == cz) {
					PostesDeLuz.Poste q = ObrasDaQueda.poste(quedas, p, desligadas);
					if (q != null) {
						l.add(q);
					}
				}
			}
		}
		return l;
	}

	/**
	 * O MUNDO SIMULADO dos postes e da obra (o simulador da lição a-obra-nova-nao-acorda-o-limiar-pela-metade, só com as duas escritas que
	 * cruzam a divisa: o poste do Estrada.poste, que passa o braço e o caído para o vizinho, e a coluna do núcleo, que limpa acima do topo):
	 * os chunks na ordem dada, cada um com os postes de pé nele (pela regra do Estrada.poste: o em pé para no primeiro que não cabe, o braço
	 * e a luminária só no em pé inteiro, o caído só em chão firme) e depois a obra dele. O que fica: as peças de cada lugar.
	 */
	static final class MundoSimulado {
		final Map<List<Integer>, PostesDeLuz.Parte> pecas = new TreeMap<>((a, b) -> {
			for (int i = 0; i < 3; i++) {
				int c = Integer.compare(a.get(i), b.get(i));
				if (c != 0) {
					return c;
				}
			}
			return 0;
		});
		final Map<Long, Integer> chao = new HashMap<>();

		static MundoSimulado gerar(PlantaDaMetropole planta, Rodovias r, Plano q, List<Plano> quedas, List<Long> ordem,
				Set<ObrasDaQueda.Regra> desligadas) {
			MundoSimulado w = new MundoSimulado();
			for (long k : ordem) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				for (PostesDeLuz.Poste p : postesDoChunk(planta, r.desgaste(), quedas, cx, cz, desligadas)) {
					w.poste(planta, r, p);
				}
				Obras o = ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), cx * 16, cz * 16, Set.of());
				for (Coluna c : o.colunas()) {
					if (c.tipo() != Tipo.NUCLEO) {
						continue;
					}
					w.chao.put(ObrasDaQueda.chave(c.x(), c.z()), c.topo());
					w.pecas.keySet().removeIf(l -> l.get(0) == c.x() && l.get(2) == c.z() && l.get(1) > c.topo());
				}
			}
			return w;
		}

		/** O chão firme da coluna (o topo do bloco de cima): o da obra, se já passou; senão o de antes, pela conta. */
		int chao(PlantaDaMetropole planta, Rodovias r, int x, int z) {
			Integer c = this.chao.get(ObrasDaQueda.chave(x, z));
			if (c != null) {
				return c;
			}
			List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, x & ~15, z & ~15);
			return (int) Math.ceil(ObrasDaQueda.superficie(planta, ruas, r.greide(), r.desgaste(), null, x, z)) - 1;
		}

		boolean livre(PlantaDaMetropole planta, Rodovias r, int x, int y, int z) {
			return y > this.chao(planta, r, x, z) && !this.pecas.containsKey(List.of(x, y, z));
		}

		void poste(PlantaDaMetropole planta, Rodovias r, PostesDeLuz.Poste p) {
			int y0 = this.chao(planta, r, p.x(), p.z()) + 1;
			boolean emPe = true;
			boolean braco = true;
			boolean deitado = true;
			for (PostesDeLuz.Peca c : PostesDeLuz.pecas(p)) {
				int x = p.x() + c.dx();
				int y = y0 + c.dy();
				int z = p.z() + c.dz();
				switch (c.parte()) {
					case POSTE, TORTO -> {
						if (!emPe) {
							return;
						}
						emPe = this.livre(planta, r, x, y, z);
						if (emPe) {
							this.pecas.put(List.of(x, y, z), c.parte());
						}
					}
					case BRACO -> {
						braco = emPe && braco && this.livre(planta, r, x, y, z);
						if (braco) {
							this.pecas.put(List.of(x, y, z), c.parte());
						}
					}
					case LUMINARIA -> {
						if (emPe && braco && this.livre(planta, r, x, y, z)) {
							this.pecas.put(List.of(x, y, z), c.parte());
						}
					}
					default -> {
						if (!deitado || y - 1 > this.chao(planta, r, x, z)) {
							deitado = false;
							continue;
						}
						deitado = this.livre(planta, r, x, y, z);
						if (deitado) {
							this.pecas.put(List.of(x, y, z), c.parte());
						}
					}
				}
			}
		}
	}

	/** 2. O topo é um só: o núcleo das obras é o do índice, com o topo do plano, e a coluna escrita acaba nele. */
	@Test
	void oTopoEUmSo() {
		System.out.printf(Locale.ROOT, "[medida] o topo é um só: %d colunas do núcleo nas %d quedas (%d nas obras), %d fora do índice, %d faltando, "
				+ "%d com o topo diferente do plano, %d simuladas fora do topo; as marcas (o topo menos a base) %s; os materiais %s%n", M.nucleo, M.quedas,
				M.nucleoDaObra, M.nucleoForaDoIndice, M.nucleoFaltando, M.topoDiferente, M.simuladaDiferente, M.marcas, M.materiais);
		assertTrue(M.nucleo > 100_000, "pouco núcleo: " + M.nucleo);
		assertEquals(0, M.nucleoForaDoIndice + M.nucleoFaltando, "o núcleo das obras não é o do índice");
		assertEquals(0, M.topoDiferente, "o topo da obra não é o do plano");
		assertEquals(0, M.simuladaDiferente, "a coluna escrita não acaba no topo");
		// a prova: a obra sem limpar acima (o que estava em cima do topo, o chão, a laje, a árvore, fica)
		long erradas = 0;
		for (Caso caso : M.casos.subList(0, 10)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			for (long k : q.chunks()) {
				Obras o = ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), (int) (k >> 32) * 16, (int) k * 16,
						Set.of(ObrasDaQueda.Regra.LIMPAR_ACIMA));
				for (Coluna c : o.colunas()) {
					if (c.tipo() != Tipo.NUCLEO) {
						continue;
					}
					List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, c.x() & ~15, c.z() & ~15);
					Simulada s = Simulada.antes(planta, ruas, r.greide(), r.desgaste(), loteEm(planta.predios(), c.x(), c.z()), c.x(), c.z(), List.of(q),
							Set.of());
					s.aplicar(c);
					if (s.alto() != c.topo()) {
						erradas++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do topo (a obra sem limpar acima, 10 quedas): %d colunas acabam fora do topo%n", erradas);
		assertTrue(erradas > 0, "a prova do topo não pega");
	}

	/** 3. Nenhum limiar acordado: o degrau criado na beira até 2 (fora da cratera); nenhuma rua vira ponte nem aterra a vala na ordem do place. */
	@Test
	void nenhumLimiarAcordado() {
		Ordem o = ordemDoPlace();
		System.out.printf(Locale.ROOT, "[medida] o limiar: %d beiras do núcleo (fora da cratera); o degrau criado %s (o maior %d); o degrau depois %s; na "
				+ "rampa da cratera (%d beiras) o criado %s; na pista plana, %d de %d beiras com degrau; %d colunas do núcleo na rua: %d pontes na ordem do "
				+ "place (%s); com a obra antes das ruas, %d pontes e %d valas aterradas; exemplos %s%n", M.beiras, M.degrauCriado, maior(M.degrauCriado),
				M.degrauDepois, M.beirasNaCratera, M.degrauCriadoNaCratera, M.pistaPlanaComDegrau, M.pistaPlana, M.ruaNoNucleo, M.pontesNaOrdem, o,
				M.pontesAntesDasRuas, M.aterradasAntesDasRuas, M.degrausAltos.subList(0, Math.min(10, M.degrausAltos.size())));
		assertTrue(o.ruas() >= 0 && o.construcao() > o.ruas() && o.obra() > o.construcao() && o.mobiliario() > o.obra(),
				"a ordem do Estrada.place (as ruas, a Construcao, a obra, o Mobiliario): " + o);
		assertTrue(M.beiras > 10_000, "poucas beiras: " + M.beiras);
		assertTrue(maior(M.degrauCriado) <= 2, "o degrau criado na beira do núcleo: " + M.degrausAltos);
		assertTrue(M.pistaPlana > 1000, "poucas beiras na pista plana: " + M.pistaPlana);
		assertEquals(0, M.pistaPlanaComDegrau, "degrau na pista plana, na beira do núcleo sem marca");
		assertEquals(0, M.pontesNaOrdem, "a rua do núcleo vira ponte na ordem do place");
		// a prova da ordem: a obra antes das ruas (a Estrada veria o topo da obra: a ponte no fundo, o aterro no raso)
		assertTrue(M.pontesAntesDasRuas > 0 && M.aterradasAntesDasRuas > 0, "a prova da ordem não pega: " + M.pontesAntesDasRuas + " pontes");
		// as provas da forma do núcleo (a parte c, 10/10/2026), cada regra desligada nas quedas em que ela conta: a base do lote pelo chão da
		// planta (o degrau no chão do lote arrasado), as pontas do sulco abertas (o fundo de 2 encostando no canteiro da avenida) e a base da
		// rua pelo chão da planta (o degrau na pista plana)
		Medidas lote = degrausSem(Regra.PISO_DO_LOTE, M.comNucleoNoLote);
		Medidas pontas = degrausSem(Regra.PONTAS_DO_SULCO, M.pelaAvenida);
		Medidas asfalto = degrausSem(Regra.ASFALTO_DA_RUA, M.casos);
		System.out.printf(Locale.ROOT, "[medida] as provas da forma do núcleo (20 quedas cada): a base do lote pelo chão da planta, o degrau criado %s; as "
				+ "pontas do sulco abertas (pela avenida), %s; a base da rua pelo chão da planta, %d de %d beiras na pista plana com degrau%n",
				lote.degrauCriado, pontas.degrauCriado, asfalto.pistaPlanaComDegrau, asfalto.pistaPlana);
		assertTrue(maior(lote.degrauCriado) > 2, "a prova da base do lote não pega");
		assertTrue(maior(pontas.degrauCriado) > 2, "a prova das pontas do sulco não pega");
		assertTrue(asfalto.pistaPlanaComDegrau > 0, "a prova do asfalto da rua não pega");
	}

	/** Os degraus da beira do núcleo com a regra do plano desligada, nas 20 primeiras quedas da lista. */
	static Medidas degrausSem(Regra regra, List<Caso> casos) {
		Medidas md = new Medidas();
		for (Caso caso : casos.subList(0, Math.min(20, casos.size()))) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS.sem(regra));
			Plano q = planta.queda();
			Map<Long, Coluna> nucleo = new HashMap<>();
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), (int) (k >> 32) * 16, (int) k * 16, Set.of())
						.colunas()) {
					if (c.tipo() == Tipo.NUCLEO) {
						nucleo.put(ObrasDaQueda.chave(c.x(), c.z()), c);
					}
				}
			}
			for (Coluna c : nucleo.values()) {
				degraus(q, planta, r.greide(), r.desgaste(), planta.predios(), c, nucleo.keySet(), md);
			}
		}
		return md;
	}

	static int maior(Map<Integer, Long> h) {
		return h.isEmpty() ? 0 : ((TreeMap<Integer, Long>) h).lastKey();
	}

	/** 4. O metrô: o fundo sobre a rasa, a cratera longe, nada nas reservas. */
	@Test
	void oMetro() {
		System.out.printf(Locale.ROOT, "[medida] o metrô: %d colunas do núcleo sobre a linha rasa (em %d quedas), %d cavando mais que 1, %d no teto do "
				+ "túnel ou abaixo; %d colunas da cratera a menos de 3 de uma linha; %d colunas do núcleo e dos montes nas reservas%n", M.sobreRasa,
				M.sobreARasa.size(), M.fundoSobreRasa, M.abaixoDoTeto, M.crateraPertoDoMetro, M.naReserva);
		assertTrue(M.sobreRasa > 100, "pouco núcleo sobre a linha rasa: " + M.sobreRasa);
		assertEquals(0, M.fundoSobreRasa, "o núcleo cava mais que 1 sobre a linha rasa");
		assertEquals(0, M.abaixoDoTeto, "o núcleo no teto do túnel");
		assertEquals(0, M.crateraPertoDoMetro, "a cratera perto do metrô");
		assertEquals(0, M.naReserva, "o chão da queda nas reservas do metrô");
		// a prova: a regra do fundo desligada (o sulco e a bacia com o fundo de 2 em cima do túnel raso)
		long fundas = 0;
		int quedas = 0;
		for (Caso caso : M.sobreARasa) {
			if (quedas >= 15 || fundas > 0 && quedas >= 5) {
				break;
			}
			quedas++;
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS.sem(Regra.FUNDO_SOBRE_O_METRO));
			Plano q = planta.queda();
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), (int) (k >> 32) * 16, (int) k * 16, Set.of())
						.colunas()) {
					if (c.tipo() == Tipo.NUCLEO && sobreARasa(planta.metro(), c.x(), c.z()) != null && c.topo() - q.base(c.x(), c.z()) < -1) {
						fundas++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova do metrô (o fundo de cada marca sobre a rasa, %d quedas): %d colunas cavando mais que 1%n", quedas,
				fundas);
		assertTrue(fundas > 0, "a prova do metrô não pega");
	}

	/** 5. Nada de pé no núcleo nem nos montes: os postes, o mobiliário, as faixas de pedestre. */
	@Test
	void nadaDePeNoNucleo() {
		System.out.printf(Locale.ROOT, "[medida] de pé no núcleo: %d postes perto das quedas, %d nascem (%d mudados pela queda), %d não nascem, %d peças "
				+ "no núcleo ou num monte; %d objetos do mobiliário, %d blocos e %d linhas de faixa no núcleo ou num monte; o que a queda fez %s%n", M.postes,
				M.postesQueNascem, M.postesMudados, M.postesApagados, M.pecasNoNucleo, M.objetos, M.blocosNoNucleo, M.pinturasNoNucleo, M.naQueda);
		assertTrue(M.postesApagados > 100 && M.postesMudados > 100, "a queda quase não mexeu nos postes");
		assertEquals(0, M.pecasNoNucleo, "peça de poste no núcleo ou num monte");
		assertEquals(0, M.blocosNoNucleo, "mobiliário no núcleo ou num monte");
		assertEquals(0, M.pinturasNoNucleo, "faixa de pedestre no núcleo ou num monte");
		// a prova: o mobiliário sem ler a queda (o braço do poste vizinho, o semáforo, a faixa entram)
		Medidas md = new Medidas();
		for (Caso caso : M.casos.subList(0, 20)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			for (long k : q.chunks()) {
				for (PostesDeLuz.Poste p : postesDoChunk(planta, r.desgaste(), List.of(q), (int) (k >> 32), (int) k, Set.of(ObrasDaQueda.Regra.MOBILIARIO))) {
					md.pecasNoNucleo += pecasNoNucleo(q, p);
				}
			}
			noNucleo(q, sinalizacao(r, planta, Set.of(ObrasDaQueda.Regra.MOBILIARIO)), md);
		}
		System.out.printf(Locale.ROOT, "[medida] a prova (o mobiliário sem ler a queda, 20 quedas): %d peças de poste, %d blocos e %d linhas de faixa no "
				+ "núcleo ou num monte%n", md.pecasNoNucleo, md.blocosNoNucleo, md.pinturasNoNucleo);
		assertTrue(md.pecasNoNucleo > 0 && md.blocosNoNucleo > 0 && md.pinturasNoNucleo > 0, "a prova do mobiliário não pega");
	}

	/** As chances da tabela 4.8 (o plano), na zona do voo baixo e da asa baixa: o estado forçado → a chance. */
	static final Map<String, Map<String, Double>> TABELA = new HashMap<>();

	static {
		TABELA.put("POSTE VOO_BAIXO", Map.of("SUMIDO", 0.5, "CAIDO", 0.5));
		TABELA.put("POSTE ASA_BAIXA", Map.of("TOCO", 0.4, "CAIDO", 0.4, "SUMIDO", 0.2));
		TABELA.put("SEMAFORO VOO_BAIXO", Map.of("CAIDO", 0.5, "SUMIDO", 0.5));
		TABELA.put("SEMAFORO ASA_BAIXA", Map.of("ESTRUTURA", 0.4, "CAIDO", 0.4, "SUMIDO", 0.2));
		TABELA.put("PLACA VOO_BAIXO", Map.of("SUMIDO", 0.6, "CAIDO", 0.4));
		TABELA.put("PLACA ASA_BAIXA", Map.of("TOCO", 0.4, "CAIDO", 0.4, "SUMIDO", 0.2));
		TABELA.put("ABRIGO VOO_BAIXO", Map.of("SUMIDO", 0.7, "DESTRUIDO", 0.3));
		TABELA.put("ABRIGO ASA_BAIXA", Map.of("DESTRUIDO", 0.5, "ESTRUTURA", 0.5));
		TABELA.put("ARVORE VOO_BAIXO", Map.of("NAO_NASCE", 0.7, "TOCO", 0.3));
		TABELA.put("ARVORE ASA_BAIXA", Map.of("TOCO", 0.5, "NAO_NASCE", 0.5));
	}

	/** 6. Os estados forçados: na tabela (no fogo, o mínimo), e as chances a 3 desvios. */
	@Test
	void osEstadosForcados() {
		List<String> problemas = new ArrayList<>();
		StringBuilder chances = new StringBuilder();
		for (Map.Entry<String, Map<String, Double>> e : new TreeMap<>(TABELA).entrySet()) {
			Map<String, Long> contados = M.tabelas.getOrDefault(e.getKey(), Map.of());
			long n = contados.values().stream().mapToLong(Long::longValue).sum();
			chances.append(String.format(Locale.ROOT, " %s (%d) %s;", e.getKey(), n, contados));
			if (n < 10) {
				continue;
			}
			for (Map.Entry<String, Double> c : e.getValue().entrySet()) {
				double p = c.getValue();
				long k = contados.getOrDefault(c.getKey(), 0L);
				if (Math.abs((double) k / n - p) > 3 * Math.sqrt(p * (1 - p) / n) + 1e-9) {
					problemas.add(e.getKey() + " " + c.getKey() + ": " + k + " de " + n + " (a tabela: " + p + ")");
				}
			}
			for (String estado : contados.keySet()) {
				if (!e.getValue().containsKey(estado)) {
					problemas.add(e.getKey() + ": o estado " + estado + " fora da tabela");
				}
			}
		}
		StringBuilder finais = new StringBuilder();
		M.tabelas.forEach((k, v) -> {
			if (k.startsWith("final ")) {
				finais.append(' ').append(k.substring(6)).append(' ').append(v).append(';');
			}
		});
		System.out.printf(Locale.ROOT, "[medida] os estados forçados (a tabela 4.8, por objeto e zona):%s os estados finais:%s fora da tabela %s %s%n",
				chances, finais, M.foraDaTabela, M.exemplosForaDaTabela);
		assertTrue(problemas.isEmpty(), "as chances da tabela 4.8: " + problemas);
		assertTrue(M.foraDaTabela.isEmpty(), "objetos fora da tabela 4.8: " + M.exemplosForaDaTabela);
		long amostras = 0;
		for (String k : TABELA.keySet()) {
			amostras += M.tabelas.getOrDefault(k, Map.of()).values().stream().mapToLong(Long::longValue).sum();
		}
		assertTrue(amostras > 500, "poucos objetos nas zonas: " + amostras);
		// a prova: o mobiliário sem ler a queda (os objetos das zonas ficam com o estado de antes)
		Medidas md = new Medidas();
		for (Caso caso : M.casos.subList(0, 30)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			estados(q, sinalizacao(r, planta, Set.of(ObrasDaQueda.Regra.MOBILIARIO)), md);
			for (long k : q.chunks()) {
				for (PostesDeLuz.Poste p : postesDoChunk(planta, r.desgaste(), List.of(q), (int) (k >> 32), (int) k, Set.of(ObrasDaQueda.Regra.MOBILIARIO))) {
					permitido(md, "POSTE", q.zona(p.x(), p.z()), p.estado().name(), "");
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova (o mobiliário sem ler a queda, 30 quedas): %d objetos fora da tabela %s%n",
				md.foraDaTabela.values().stream().mapToLong(Long::longValue).sum(), md.foraDaTabela);
		assertFalse(md.foraDaTabela.isEmpty(), "a prova dos estados não pega");
	}

	/** 7. Os montes: nenhum do ObrasDaQueda num lote nem além do raio − 24; o plano sem monte num lote intocado. */
	@Test
	void osMontes() {
		System.out.printf(Locale.ROOT, "[medida] os montes: %d colunas de monte fora dos lotes, %d num lote, %d além do raio − 24; o monte do plano num lote "
				+ "intocado: %d; o chão queimado fora do núcleo, %d colunas%n", M.montes, M.montesEmLote, M.montesForaDoRaio, M.montePlanoEmLoteIntocado,
				M.queimadas);
		assertTrue(M.montes > 1000, "poucos montes: " + M.montes);
		assertEquals(0, M.montesEmLote, "monte do ObrasDaQueda num lote");
		assertEquals(0, M.montesForaDoRaio, "monte além do raio − 24");
		assertEquals(0, M.montePlanoEmLoteIntocado, "o monte do plano num lote intocado");
		// a prova: o monte sem a regra do lote
		long emLote = 0;
		for (Caso caso : M.casos.subList(0, 20)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), (int) (k >> 32) * 16, (int) k * 16,
						Set.of(ObrasDaQueda.Regra.MONTE_FORA_DOS_LOTES)).colunas()) {
					if (c.tipo() == Tipo.MONTE && loteEm(planta.predios(), c.x(), c.z()) != null) {
						emLote++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova dos montes (sem a regra do lote, 20 quedas): %d colunas de monte num lote%n", emLote);
		assertTrue(emLote > 0, "a prova dos montes não pega");
	}

	/** 8. Nenhuma meia árvore: as árvores do canteiro no núcleo, nos montes e nas zonas. */
	@Test
	void nenhumaMeiaArvore() {
		System.out.printf(Locale.ROOT, "[medida] as árvores do canteiro nas zonas da queda: %d (%d nos montes, em %d quedas), %d meias árvores; por zona %s%n",
				M.arvores, M.arvoresNoMonte, M.comArvoreNoMonte.size(), M.meiasArvores, M.arvoresPorZona);
		assertTrue(M.arvores > 200, "poucas árvores nas zonas: " + M.arvores);
		assertEquals(0, M.meiasArvores, "meia árvore no canteiro");
		// a prova: a árvore sem ler a queda (no monte, o tronco fura o monte e fica a metade de cima)
		long meias = 0;
		for (Caso caso : M.comArvoreNoMonte.subList(0, Math.min(10, M.comArvoreNoMonte.size()))) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			for (long k : q.chunks()) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				Map<Long, Coluna> nucleo = new HashMap<>();
				Map<Long, Coluna> montes = new HashMap<>();
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), cx * 16, cz * 16, Set.of()).colunas()) {
					if (c.tipo() != Tipo.QUEIMADA) {
						(c.tipo() == Tipo.NUCLEO ? nucleo : montes).put(ObrasDaQueda.chave(c.x(), c.z()), c);
					}
				}
				List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, cx * 16, cz * 16);
				for (Coluna c : montes.values()) {
					Leito l = ruas.isEmpty() ? null : Leito.em(ruas, c.x(), c.z());
					if (c.tipo() != Tipo.MONTE || l == null || l.faixa() != Leito.Faixa.CANTEIRO) {
						continue;
					}
					int natural = Leito.arvoreDoCanteiro(l.rua(), l.estacao(), l.lado(), r.desgaste());
					int altura = ObrasDaQueda.arvore(List.of(q), c.x(), c.z(), natural, Set.of(ObrasDaQueda.Regra.MOBILIARIO));
					if (natural > 0 && meiaArvore(planta, ruas, r.greide(), r.desgaste(), null, c.x(), c.z(), natural, altura, nucleo, montes)) {
						meias++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova das árvores (sem ler a queda, %d quedas com árvore no monte): %d meias árvores%n",
				Math.min(10, M.comArvoreNoMonte.size()), meias);
		assertTrue(meias > 0, "a prova das árvores não pega");
	}

	/** 9. O custo: o chunk (o plano, 4.9: 1 ms a mais na mediana) e a sinalização da cidade da queda (+ 20%). */
	@Test
	void oCusto() {
		List<Double> ms = new ArrayList<>(M.msPorChunk);
		Collections.sort(ms);
		double mediana = ms.get(ms.size() / 2);
		double p99 = ms.get((int) (ms.size() * 0.99));
		double maior = ms.get(ms.size() - 1);
		// a sinalização com e sem a queda, nas mesmas 10 cidades (a menor de 3 rodadas: sem a pausa do coletor)
		double com = 0;
		double sem = 0;
		for (Caso caso : M.casos.subList(0, 10)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			double c = Double.MAX_VALUE;
			double s = Double.MAX_VALUE;
			for (int i = 0; i < 3; i++) {
				long t0 = System.nanoTime();
				sinalizacao(r, planta, Set.of(ObrasDaQueda.Regra.MOBILIARIO));
				long t1 = System.nanoTime();
				sinalizacao(r, planta, Set.of());
				long t2 = System.nanoTime();
				s = Math.min(s, (t1 - t0) / 1e6);
				c = Math.min(c, (t2 - t1) / 1e6);
			}
			com += c;
			sem += s;
		}
		System.out.printf(Locale.ROOT, "[medida] o custo: %d chunks, a conta do chunk %.3f ms na mediana (p99 %.2f, o maior %.2f); a sinalização das 10 "
				+ "primeiras cidades com a queda %.0f ms contra %.0f sem ela (%+.0f%%)%n", ms.size(), mediana, p99, maior, com / 10, sem / 10,
				100 * (com / sem - 1));
		// por queda: as colunas do núcleo, o maior corte e o maior aterro, os montes, as queimadas
		List<int[]> pq = M.porQueda;
		System.out.printf(Locale.ROOT, "[medida] por queda: as colunas do núcleo %s; o corte mais fundo %s; o aterro mais alto %s; as colunas de monte %s; "
				+ "as queimadas %s%n", quartis(pq, 0), quartis(pq, 1), quartis(pq, 2), quartis(pq, 3), quartis(pq, 4));
		assertTrue(mediana <= MS_POR_CHUNK, "a conta do chunk passa de " + MS_POR_CHUNK + " ms na mediana: " + mediana);
		assertTrue(com <= 1.2 * sem + 10, "a sinalização da cidade da queda passa de + 20%: " + com + " contra " + sem);
	}

	static String quartis(List<int[]> l, int i) {
		List<Integer> v = new ArrayList<>();
		for (int[] a : l) {
			v.add(a[i]);
		}
		Collections.sort(v);
		return String.format(Locale.ROOT, "mediana %d (p10 %d, p90 %d, de %d a %d)", v.get(v.size() / 2), v.get(v.size() / 10), v.get(v.size() * 9 / 10),
				v.get(0), v.get(v.size() - 1));
	}
}
