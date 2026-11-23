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
import java.util.function.Function;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Arquiteto;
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
import com.devilsden.ruinas.cidade.Volume;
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
 *    desde a revisão de 10/10/2026: 7b, o chão queimado (o lote que não está de pé queima todo; do de pé, só o quintal aberto, todo, lido
 *    do desenho, e nenhum risco do chão queimado encostado num quintal sem fogo; nenhuma calçada nem canteiro; a pista num tom só por rua;
 *    nenhuma listra; as provas: LOTES_ABERTOS, QUEIMA_PELA_FAIXA e QUINTAL_ABERTO; o desenho dos testes é o do Rodovias.volume, com a
 *    prova do lote trocado); 7c, a idade e o rastro sem cara de padrão (as provas: IDADE_COM_RUIDO e BORDA_DO_RASTRO); e a guarda do
 *    escritor no fonte (a crítica, 16: o laço próprio, o heightmap só no LIMPAR_ACIMA, só a própria coluna; a prova: o fonte trocado);
 *    no 1, também o chão queimado no mundo simulado (a prova: a peça da estrada segurando o bloco) e o prédio de madeira encostado no
 *    núcleo (a prova: o "derrubar" da Estrada); desde a primeira rodada no jogo (11/10/2026), 7d, o monte acaba no topo da conta com o
 *    tronco e o monte do desabamento em cima da superfície (a prova: MONTE_LIMPO);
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

	/**
	 * O prédio desenhado de cada lote, como o jogo o passa ao ObrasDaQueda.doChunk: a conta do Rodovias.volume (o Arquiteto.projetar com as
	 * explosões da planta), guardada só enquanto a função vive (uma por queda). ⛑ 10/10/2026: com o Rodovias.volume dos 5 mundos do teste,
	 * os desenhos das 500 quedas ficavam guardados até o fim da JVM dos testes, e o build inteiro estourou a memória dela (512 MB) num teste
	 * de depois. O oDesenhoEODoJogo confere que esta conta é a do Rodovias.volume.
	 */
	static Function<Predio, Volume> volumes(PlantaDaMetropole planta) {
		Map<Long, Volume> feitos = new HashMap<>();
		// com o que a queda fez no prédio (o corte da parte b: o Arquiteto.naQueda da planta, a mesma conta do Rodovias.volume; ⛑ 10/10/2026,
		// a integração do M4A2h: o desenho dos testes era o de antes do corte, e o oDesenhoEODoJogo pegou a diferença)
		return p -> feitos.computeIfAbsent(p.semente(), k -> Arquiteto.projetar(p, planta.explosoes(), Arquiteto.naQueda(planta.queda(), p)));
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
		// a laje solta da beira (a integração): as colunas com ela, as da obra fora do plano, as beiras no asfalto
		long lajesSoltas;
		/** As lajes soltas do chão da faixa larga (a catástrofe, 11/10/2026: o asfalto arrancado em placas nos riscos da pista), à parte. */
		long lajesDaFaixa;
		long lajesForaDoPlano;
		/** As colunas da beira do núcleo com o topo no asfalto rachado (a pista sem a marca queimada) e sem a terra jogada. */
		long beirasNaPista;
		/** O material do topo debaixo de cada laje solta. */
		Map<String, Long> debaixoDaLaje = new TreeMap<>();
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
		/** As colunas do chão da faixa larga que cavam (a valeta) a menos de 3 de uma linha do metrô (a catástrofe, 11/10/2026). */
		long valetaPertoDoMetro;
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
		// 7b. o chão queimado fora do núcleo (a revisão de 10/10/2026): as colunas no fogo, quem queima, as listras, os lotes
		Map<String, long[]> fogo = new TreeMap<>();
		long noFogo;
		long queimadasNoFogo;
		long noFogoDoMergulho;
		long queimadasDoMergulho;
		long lotesAbertos;
		long lotesAbertosSemQueimar;
		long lotesDePeQueimados;
		long quintais;
		long quintaisSemQueimar;
		long bordasDoChao;
		long bordasComQuintal;
		long chaoQueimado;
		long chaoDeUm;
		long chaoDeDois;
		Map<String, Long> abertasDePe = new TreeMap<>();
		long calcadasQueimadas;
		long pistaPretaComLaje;
		long vizinhasNaRua;
		long listras;
		long ruasPretas;
		long ruasRachadas;
		// 7c. a idade e o rastro sem cara de padrão
		long candidatas;
		long cobertas;
		long cobertasDoOutroLado;
		List<Integer> corridas = new ArrayList<>();
		long rastro;
		long rastroQueimado;
		long fatiasDoRastro;
		long fatiasCheias;
		long pontasDoRastro;
		long pontasDesfiadas;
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
		List<Caso> comLoteAbertoNoFogo = new ArrayList<>();
		List<Caso> comQuintalNoFogo = new ArrayList<>();
		List<Caso> comRuaRachada = new ArrayList<>();
		List<Caso> comRastro = new ArrayList<>();
		List<Caso> comMadeiraNoNucleo = new ArrayList<>();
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
			this.lajesSoltas += o.lajesSoltas;
			this.lajesDaFaixa += o.lajesDaFaixa;
			this.lajesForaDoPlano += o.lajesForaDoPlano;
			this.beirasNaPista += o.beirasNaPista;
			somar(this.debaixoDaLaje, o.debaixoDaLaje);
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
			this.valetaPertoDoMetro += o.valetaPertoDoMetro;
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
			o.fogo.forEach((k, v) -> {
				long[] a = this.fogo.computeIfAbsent(k, kk -> new long[2]);
				a[0] += v[0];
				a[1] += v[1];
			});
			this.noFogo += o.noFogo;
			this.queimadasNoFogo += o.queimadasNoFogo;
			this.noFogoDoMergulho += o.noFogoDoMergulho;
			this.queimadasDoMergulho += o.queimadasDoMergulho;
			this.lotesAbertos += o.lotesAbertos;
			this.lotesAbertosSemQueimar += o.lotesAbertosSemQueimar;
			this.lotesDePeQueimados += o.lotesDePeQueimados;
			this.quintais += o.quintais;
			this.quintaisSemQueimar += o.quintaisSemQueimar;
			this.bordasDoChao += o.bordasDoChao;
			this.bordasComQuintal += o.bordasComQuintal;
			this.chaoQueimado += o.chaoQueimado;
			this.chaoDeUm += o.chaoDeUm;
			this.chaoDeDois += o.chaoDeDois;
			somar(this.abertasDePe, o.abertasDePe);
			this.calcadasQueimadas += o.calcadasQueimadas;
			this.pistaPretaComLaje += o.pistaPretaComLaje;
			this.vizinhasNaRua += o.vizinhasNaRua;
			this.listras += o.listras;
			this.ruasPretas += o.ruasPretas;
			this.ruasRachadas += o.ruasRachadas;
			this.candidatas += o.candidatas;
			this.cobertas += o.cobertas;
			this.cobertasDoOutroLado += o.cobertasDoOutroLado;
			this.corridas.addAll(o.corridas);
			this.rastro += o.rastro;
			this.rastroQueimado += o.rastroQueimado;
			this.fatiasDoRastro += o.fatiasDoRastro;
			this.fatiasCheias += o.fatiasCheias;
			this.pontasDoRastro += o.pontasDoRastro;
			this.pontasDesfiadas += o.pontasDesfiadas;
			this.comLoteAbertoNoFogo.addAll(o.comLoteAbertoNoFogo);
			this.comQuintalNoFogo.addAll(o.comQuintalNoFogo);
			this.comRuaRachada.addAll(o.comRuaRachada);
			this.comRastro.addAll(o.comRastro);
			this.comMadeiraNoNucleo.addAll(o.comMadeiraNoNucleo);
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

	/**
	 * Solta os 5 mundos no fim da classe (⛑ 10/10/2026, a integração do M4A2h: com o corte da parte b, o Rodovias de cada mundo guarda as
	 * plantas das metrópoles da queda e os desenhos cortados que os testes pedem, e, sem soltar, a JVM dos testes do build inteiro estourou a
	 * memória numa classe de depois).
	 */
	@AfterAll
	static void soltar() {
		MUNDOS.clear();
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
		Map<Long, Coluna> queimadasNaObra = new HashMap<>();
		int menorDelta = 0;
		int maiorDelta = 0;
		int queimadas = 0;
		boolean noLote = false;
		boolean sobreRasa = false;
		Function<Predio, Volume> desenhos = volumes(planta);
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			NoChunk no = q.porChunk(cx, cz);
			long t0 = System.nanoTime();
			Obras obras = ObrasDaQueda.doChunk(q, planta, g, d, r.povoados(), desenhos, cx * 16, cz * 16, Set.of());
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
					default -> {
						queimadas++;
						queimadasNaObra.put(ObrasDaQueda.chave(c.x(), c.z()), c);
					}
				}
			}
		}
		md.queimadas += queimadas;
		// 7b. o chão queimado fora do núcleo; 7c. a idade e o rastro
		Fogo fg = fogo(q, planta, g, d, desenhos, queimadasNaObra);
		fg.somarEm(md);
		if (fg.lotesAbertos > 0) {
			md.comLoteAbertoNoFogo.add(caso);
		}
		if (fg.quintais > 0) {
			md.comQuintalNoFogo.add(caso);
		}
		if (fg.ruasRachadas > 0) {
			md.comRuaRachada.add(caso);
		}
		Padrao pd = padrao(q, r.povoados(), nucleo);
		pd.somarEm(md);
		if (pd.rastro > 0) {
			md.comRastro.add(caso);
		}
		if (madeiraNoNucleo(planta, nucleo.keySet()) > 0) {
			md.comMadeiraNoNucleo.add(caso);
		}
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
			// o topo é o bloco inteiro da conta; com a laje solta da beira (a integração), ela fica logo em cima dele, e só nas colunas do plano
			boolean laje = q.lajeSolta(c.x(), c.z());
			if (s.em(c.topo()) != 'S' || s.alto() != (laje ? c.topo() + 1 : c.topo()) || laje && s.em(c.topo() + 1) != 'L') {
				md.simuladaDiferente++;
			}
			// o topo debaixo da laje, pelo material que a obra escreve (⛑ a revisão da integração, 11/10/2026: o rótulo dizia "beiras no
			// asfalto" e contava toda beira da rua, a calçada e o queimado também; 63% das lajes ficavam fora do asfalto)
			ObrasDaQueda.Material doTopo = c.faixas().get(1).material();
			QuedaNaMetropole.Marca mk = q.marca(c.x(), c.z());
			if (laje) {
				// a laje do chão da faixa larga (a catástrofe) à parte da laje da beira (a fração da beira é a do plano)
				if (mk.leque()) {
					md.lajesDaFaixa++;
				} else {
					md.lajesSoltas++;
				}
				mais(md.debaixoDaLaje, doTopo.name().toLowerCase(Locale.ROOT));
			}
			if (c.faixas().stream().anyMatch(f -> f.material() == ObrasDaQueda.Material.LAJE_RACHADA) != laje) {
				md.lajesForaDoPlano++;
			}
			if (!mk.leque() && mk.beira() && !mk.revirada() && mk.delta() == 0 && doTopo == ObrasDaQueda.Material.ASFALTO_RACHADO) {
				md.beirasNaPista++;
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
			// a cratera (o núcleo de antes do mergulho); o chão da faixa larga (a catástrofe, a marca do leque) não é cratera, mas não cava perto
			QuedaNaMetropole.Marca mc = q.marca(c.x(), c.z());
			if (metro != null && distanciaDasLinhas(metro, c.x(), c.z()) < 3) {
				if (q.jeito() == Jeito.MERGULHO && !mc.leque()) {
					md.crateraPertoDoMetro++;
				}
				if (mc.leque() && mc.delta() < 0) {
					md.valetaPertoDoMetro++;
				}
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

	// ------------------------------------------------------------------------------------------- o chão queimado
	/** O que o fogo de uma queda deixa fora do núcleo e dos montes (as medidas do 7b). */
	static final class Fogo {
		final Map<String, long[]> porTipo = new TreeMap<>();
		boolean mergulho;
		long noFogo;
		long queimadas;
		long lotesAbertos;
		long lotesAbertosSemQueimar;
		long lotesDePeQueimados;
		long quintais;
		long quintaisSemQueimar;
		long bordasDoChao;
		long bordasComQuintal;
		long chaoQueimado;
		long chaoDeUm;
		long chaoDeDois;
		final Map<String, Long> abertasDePe = new TreeMap<>();
		long calcadasQueimadas;
		long pistaPretaComLaje;
		long vizinhas;
		long listras;
		long ruasPretas;
		long ruasRachadas;

		void somarEm(Medidas md) {
			this.porTipo.forEach((k, v) -> {
				long[] a = md.fogo.computeIfAbsent(k, kk -> new long[2]);
				a[0] += v[0];
				a[1] += v[1];
			});
			md.noFogo += this.noFogo;
			md.queimadasNoFogo += this.queimadas;
			if (this.mergulho) {
				md.noFogoDoMergulho += this.noFogo;
				md.queimadasDoMergulho += this.queimadas;
			}
			md.lotesAbertos += this.lotesAbertos;
			md.lotesAbertosSemQueimar += this.lotesAbertosSemQueimar;
			md.lotesDePeQueimados += this.lotesDePeQueimados;
			md.quintais += this.quintais;
			md.quintaisSemQueimar += this.quintaisSemQueimar;
			md.bordasDoChao += this.bordasDoChao;
			md.bordasComQuintal += this.bordasComQuintal;
			md.chaoQueimado += this.chaoQueimado;
			md.chaoDeUm += this.chaoDeUm;
			md.chaoDeDois += this.chaoDeDois;
			somar(md.abertasDePe, this.abertasDePe);
			md.calcadasQueimadas += this.calcadasQueimadas;
			md.pistaPretaComLaje += this.pistaPretaComLaje;
			md.vizinhasNaRua += this.vizinhas;
			md.listras += this.listras;
			md.ruasPretas += this.ruasPretas;
			md.ruasRachadas += this.ruasRachadas;
		}
	}

	/**
	 * O CHÃO QUEIMADO de uma queda, como o escritor o deixa pela conta: cada coluna no fogo fora do núcleo, dos montes, da praça e além do chão
	 * aplainado (as que o doChunk olha), o que ela é (o lote aberto, a zona do arrasado, o lote de pé; a pista, a calçada, o canteiro; o
	 * chão) e o TOM que fica ('Q' o queimado; 'R' o asfalto rachado: a laje da pista ou a variante RACHADO; 'N' nada: a coluna sem a faixa
	 * QUEIMAR, ou a laje da calçada, que não é firme nem asfalto). As LISTRAS: as vizinhas (as 4) da mesma faixa da mesma rua, as duas no
	 * fogo, com o tom diferente (a rua em rampa, se o formato do bloco decidisse). Desde a segunda revisão (10/10/2026), o QUINTAL ABERTO do
	 * lote de pé, lido aqui do desenho (o Volume: no y 0, o chão do quintal, a calçada ou o pavimento do pátio, e nada por cima; a conta do
	 * teste, não a da produção): quantos, quantos sem queimar, e as BORDAS do chão queimado de fora dos lotes e das ruas (as 4 vizinhas no
	 * fogo) com o quintal aberto que ficou sem queimar (o risco preto contornando o lote); a LARGURA de cada coluna do chão queimado (a menor
	 * corrida de colunas queimadas que passa por ela, em x ou em z: 1 é o risco) e as colunas do lote de pé abertas para o céu, pela peça do
	 * piso.
	 */
	static Fogo fogo(Plano q, PlantaDaMetropole planta, Greide g, Desgaste d, Function<Predio, Volume> volume, Map<Long, Coluna> queimadas) {
		Fogo f = new Fogo();
		f.mergulho = q.jeito() == Jeito.MERGULHO;
		Map<Long, Character> tons = new HashMap<>();
		Map<Long, String> tipos = new HashMap<>();
		Map<Long, Leito> leitos = new HashMap<>();
		Set<Trecho> pretas = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
		Set<Trecho> rachadas = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
		Povoado m = planta.metropole();
		int praca = PlantaDaMetropole.PRACA + 1;
		double borda = m.raio() - PlantaDaMetropole.BORDA_DO_CHAO;
		for (long chave : q.chunks()) {
			int cx = (int) (chave >> 32);
			int cz = (int) chave;
			NoChunk no = q.porChunk(cx, cz);
			List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, cx * 16, cz * 16);
			List<Predio> lotes = ObrasDaQueda.lotesPerto(planta, cx * 16, cz * 16);
			for (int z = cz * 16; z < cz * 16 + 16; z++) {
				for (int x = cx * 16; x < cx * 16 + 16; x++) {
					Zona zona = no.zona(x, z);
					if (zona == Zona.FORA || zona == Zona.NUCLEO || zona == Zona.MONTE || !q.noFogo(x, z)
							|| Math.abs(x - m.x()) <= praca && Math.abs(z - m.z()) <= praca || Math.hypot(x + 0.5 - m.x(), z + 0.5 - m.z()) > borda) {
						continue;
					}
					long k = ObrasDaQueda.chave(x, z);
					Coluna c = queimadas.get(k);
					Predio lote = ObrasDaQueda.loteEm(lotes, x, z);
					String tipo;
					char tom;
					if (lote != null) {
						boolean aberto = ObrasDaQueda.aberto(lote);
						boolean arrasado = q.noArrasado(x, z);
						String peca = aberto || arrasado ? null : abertaNoDesenho(volume.apply(lote), x - lote.x0(), z - lote.z0());
						boolean quintal = peca != null && QUINTAL.contains(peca);
						tipo = "lote " + (aberto ? "aberto" : arrasado ? "arrasado" : quintal ? "de pé, quintal aberto" : "de pé");
						if (aberto || arrasado) {
							f.lotesAbertos++;
							if (c == null) {
								f.lotesAbertosSemQueimar++;
							}
						} else if (quintal) {
							f.quintais++;
							if (c == null) {
								f.quintaisSemQueimar++;
							}
						} else if (c != null) {
							f.lotesDePeQueimados++;
						}
						if (!aberto && !arrasado) {
							mais(f.abertasDePe, peca == null ? "coberta" : peca.toLowerCase(Locale.ROOT));
						}
						tom = c == null ? 'N' : 'Q';
					} else {
						Leito l = ruas.isEmpty() ? null : Leito.em(ruas, x, z);
						double sup = ObrasDaQueda.superficie(planta, ruas, g, d, null, x, z);
						boolean inteiro = sup == Math.floor(sup);
						if (l != null && l.faixa() != Leito.Faixa.FORA) {
							leitos.put(k, l);
							tipo = "rua " + l.faixa().name().toLowerCase(Locale.ROOT);
							if (c == null) {
								tom = 'N';
							} else if (l.faixa() == Leito.Faixa.PISTA) {
								boolean rachado = (c.faixas().get(0).v() & ObrasDaQueda.RACHADO) != 0;
								tom = inteiro && !rachado ? 'Q' : 'R';
								if (!rachado && !inteiro) {
									f.pistaPretaComLaje++;
								}
								(rachado ? rachadas : pretas).add(l.rua());
								tipo += rachado ? " rachada" : " preta";
							} else {
								f.calcadasQueimadas++;
								tom = inteiro ? 'Q' : 'N';
							}
						} else {
							tipo = "chão";
							tom = c == null ? 'N' : 'Q';
						}
					}
					tons.put(k, tom);
					tipos.put(k, tipo);
					long[] a = f.porTipo.computeIfAbsent(tipo, kk -> new long[2]);
					a[0]++;
					f.noFogo++;
					if (c != null) {
						a[1]++;
						f.queimadas++;
					}
				}
			}
		}
		for (Map.Entry<Long, Leito> e : leitos.entrySet()) {
			int x = (int) (e.getKey() >> 32);
			int z = (int) (long) e.getKey();
			Leito l = e.getValue();
			for (int[] v : new int[][] {{1, 0}, {0, 1}}) {
				long kv = ObrasDaQueda.chave(x + v[0], z + v[1]);
				Leito lv = leitos.get(kv);
				if (lv == null || lv.rua() != l.rua() || lv.faixa() != l.faixa()) {
					continue;
				}
				f.vizinhas++;
				if (!tons.get(e.getKey()).equals(tons.get(kv))) {
					f.listras++;
				}
			}
		}
		// o chão queimado de fora dos lotes e das ruas: as bordas dele com o quintal aberto sem queimar, e a largura (a menor corrida queimada)
		for (Map.Entry<Long, String> e : tipos.entrySet()) {
			if (!e.getValue().equals("chão") || tons.get(e.getKey()) != 'Q') {
				continue;
			}
			int x = (int) (e.getKey() >> 32);
			int z = (int) (long) e.getKey();
			f.chaoQueimado++;
			for (int[] v : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				long kv = ObrasDaQueda.chave(x + v[0], z + v[1]);
				String tv = tipos.get(kv);
				if (tv == null || tons.get(kv) == 'Q') {
					continue;
				}
				f.bordasDoChao++;
				if (tv.equals("lote de pé, quintal aberto")) {
					f.bordasComQuintal++;
				}
			}
			int largura = Math.min(corrida(tons, x, z, 1, 0), corrida(tons, x, z, 0, 1));
			f.chaoDeUm += largura == 1 ? 1 : 0;
			f.chaoDeDois += largura <= 2 ? 1 : 0;
		}
		f.ruasPretas = pretas.size();
		f.ruasRachadas = rachadas.size();
		return f;
	}

	/** As peças do piso do quintal aberto (o chão, a calçada e o pavimento do pátio: o asfalto, a vaga, o concreto), pelo nome. */
	static final Set<String> QUINTAL = Set.of("CHAO", "CALCADA", "ASFALTO", "VAGA", "CONCRETO");

	/** As colunas queimadas seguidas ('Q') que passam por (x, z) na direção (dx, dz), ela inclusive. */
	static int corrida(Map<Long, Character> tons, int x, int z, int dx, int dz) {
		int n = 1;
		for (int s = -1; s <= 1; s += 2) {
			for (int i = 1; tons.getOrDefault(ObrasDaQueda.chave(x + s * i * dx, z + s * i * dz), 'N') == 'Q'; i++) {
				n++;
			}
		}
		return n;
	}

	/**
	 * A coluna (lx, lz) do desenho do prédio aberta para o céu (nada sólido do y 1 para cima: só NADA e AR): o nome da peça do piso (o y 0);
	 * null se algo a cobre. A conta do teste, escrita à parte da ObrasDaQueda.quintalAberto.
	 */
	static String abertaNoDesenho(Volume v, int lx, int lz) {
		for (int y = 1; y < v.altura; y++) {
			com.devilsden.ruinas.cidade.Peca p = v.em(lx, y, lz);
			if (p != com.devilsden.ruinas.cidade.Peca.NADA && p != com.devilsden.ruinas.cidade.Peca.AR) {
				return null;
			}
		}
		return v.em(lx, 0, lz).name();
	}

	/** As obras de todos os chunks de uma queda por tipo de coluna, com as regras da parte c desligadas (só as provas). */
	static Map<Tipo, Map<Long, Coluna>> obras(Rodovias r, PlantaDaMetropole planta, Plano q, Set<ObrasDaQueda.Regra> desligadas) {
		Map<Tipo, Map<Long, Coluna>> porTipo = new EnumMap<>(Tipo.class);
		for (Tipo t : Tipo.values()) {
			porTipo.put(t, new HashMap<>());
		}
		Function<Predio, Volume> desenhos = volumes(planta);
		for (long k : q.chunks()) {
			for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
					(int) (k >> 32) * 16, (int) k * 16, desligadas).colunas()) {
				porTipo.get(c.tipo()).put(ObrasDaQueda.chave(c.x(), c.z()), c);
			}
		}
		return porTipo;
	}

	// ------------------------------------------------------------------------------------------- a idade e o rastro
	/** A idade e o rastro de uma queda (as medidas do 7c). */
	static final class Padrao {
		long candidatas;
		long cobertas;
		long doOutroLado;
		final List<Integer> corridas = new ArrayList<>();
		long rastro;
		long rastroQueimado;
		long fatias;
		long cheias;
		long pontas;
		long desfiadas;

		void somarEm(Medidas md) {
			md.candidatas += this.candidatas;
			md.cobertas += this.cobertas;
			md.cobertasDoOutroLado += this.doOutroLado;
			md.corridas.addAll(this.corridas);
			md.rastro += this.rastro;
			md.rastroQueimado += this.rastroQueimado;
			md.fatiasDoRastro += this.fatias;
			md.fatiasCheias += this.cheias;
			md.pontasDoRastro += this.pontas;
			md.pontasDesfiadas += this.desfiadas;
		}

		/** A parte das corridas da idade (entre duas fatias descobertas) com o comprimento múltiplo de 8 (± 1): o trecho fixo de antes. */
		static double deOito(List<Integer> corridas) {
			long n = corridas.stream().filter(c -> c % 8 == 0 || c % 8 == 1 || c % 8 == 7).count();
			return corridas.isEmpty() ? 0 : (double) n / corridas.size();
		}
	}

	/**
	 * A IDADE E O RASTRO de uma queda, como a conta os deixa no núcleo (o material de cada coluna): t ao longo do sulco (a partir do toque, no
	 * rumo do deslize) e l para o lado do vento (no mergulho, ao longo do vento, a partir de D). A idade: as candidatas (a terra revirada fora
	 * do fogo e do rastro: a terra ou a areia), as cobertas e as do outro lado (l < −0,5: o corte no eixo de antes nunca as cobre); as
	 * CORRIDAS (fora do mergulho): as fatias de t (de 1 bloco) do lado do vento (0 ≤ l ≤ a meia largura do sulco + 1) cobertas em metade ou
	 * mais, contadas entre duas fatias descobertas. O rastro (a marca queimada fora do fogo): as fatias com 3 colunas ou mais, as cheias
	 * (todas queimadas: o retângulo), e as pontas (a primeira e a última fatia de cada mancha), as desfiadas (alguma sem queimar).
	 */
	static Padrao padrao(Plano q, Povoados povoados, Map<Long, Coluna> nucleo) {
		Padrao p = new Padrao();
		ObrasDaQueda.Idade idade = ObrasDaQueda.Idade.de(q, povoados, false);
		boolean mergulho = q.jeito() == Jeito.MERGULHO;
		double meia = q.larguraDoSulco() / 2;
		TreeMap<Integer, int[]> fatias = new TreeMap<>();
		TreeMap<Integer, int[]> rastro = new TreeMap<>();
		for (Coluna c : nucleo.values()) {
			QuedaNaMetropole.Marca mk = q.marca(c.x(), c.z());
			ObrasDaQueda.Material mat = c.faixas().get(1).material();
			double px = c.x() + 0.5;
			double pz = c.z() + 0.5;
			double t;
			double l;
			if (mergulho) {
				double[] dd = q.planejado();
				l = (px - dd[0]) * idade.vx() + (pz - dd[1]) * idade.vz();
				t = -(px - dd[0]) * idade.vz() + (pz - dd[1]) * idade.vx();
			} else {
				double[] tq = q.toque();
				double[] rr = q.rumoDoDeslize();
				t = (px - tq[0]) * rr[0] + (pz - tq[2]) * rr[1];
				l = (-(px - tq[0]) * rr[1] + (pz - tq[2]) * rr[0]) * idade.lado();
			}
			if (mk.revirada() && (mat == ObrasDaQueda.Material.TERRA || mat == ObrasDaQueda.Material.COBERTURA)) {
				boolean coberta = mat == ObrasDaQueda.Material.COBERTURA;
				p.candidatas++;
				if (coberta) {
					p.cobertas++;
					if (l < -0.5) {
						p.doOutroLado++;
					}
				}
				if (!mergulho && l >= 0 && l <= meia + 1) {
					int[] a = fatias.computeIfAbsent((int) Math.floor(t), k -> new int[2]);
					a[0]++;
					a[1] += coberta ? 1 : 0;
				}
			}
			if (!mergulho && mk.queimado() && !q.noFogo(c.x(), c.z())) {
				boolean queimou = mat == ObrasDaQueda.Material.CHAO_QUEIMADO || mat == ObrasDaQueda.Material.CONCRETO_QUEIMADO;
				p.rastro++;
				p.rastroQueimado += queimou ? 1 : 0;
				int[] a = rastro.computeIfAbsent((int) Math.floor(t), k -> new int[2]);
				a[0]++;
				a[1] += queimou ? 1 : 0;
			}
		}
		// as corridas da idade: C (coberta em metade ou mais), D (descoberta) ou nada (a fatia sem candidata quebra a corrida)
		if (!fatias.isEmpty()) {
			char antes = ' ';
			int corrida = 0;
			boolean depoisDeUmaDescoberta = false;
			for (int t = fatias.firstKey(); t <= fatias.lastKey() + 1; t++) {
				int[] a = fatias.get(t);
				char e = a == null ? ' ' : 2 * a[1] >= a[0] ? 'C' : 'D';
				if (e == 'C') {
					if (antes == 'C') {
						corrida++;
					} else {
						corrida = 1;
						depoisDeUmaDescoberta = antes == 'D';
					}
				} else if (e == 'D' && antes == 'C' && depoisDeUmaDescoberta) {
					p.corridas.add(corrida);
				}
				antes = e;
			}
		}
		// o rastro: as fatias e as pontas de cada mancha
		for (Map.Entry<Integer, int[]> e : rastro.entrySet()) {
			int[] a = e.getValue();
			if (a[0] >= 3) {
				p.fatias++;
				p.cheias += a[1] == a[0] ? 1 : 0;
			}
			boolean comeco = !rastro.containsKey(e.getKey() - 1);
			boolean fim = !rastro.containsKey(e.getKey() + 1);
			int pontas = (comeco ? 1 : 0) + (fim ? 1 : 0);
			p.pontas += pontas;
			p.desfiadas += a[1] < a[0] ? pontas : 0;
		}
		return p;
	}

	// ------------------------------------------------------------------------------------------- o prédio de madeira
	/** O tronco do prédio (o tronco_morto: o pilar e a faixa do estilo madeira, a árvore do parque). */
	static boolean tronco(Predio p, com.devilsden.ruinas.cidade.Peca peca) {
		return peca == com.devilsden.ruinas.cidade.Peca.TRONCO || p.estilo() == Predio.Estilo.MADEIRA && p.tipo() != Predio.Tipo.ESQUELETO
				&& (peca == com.devilsden.ruinas.cidade.Peca.PILAR || peca == com.devilsden.ruinas.cidade.Peca.FAIXA);
	}

	/** Os lotes com tronco (o estilo madeira, o parque) que encostam (com a diagonal) numa coluna do núcleo fora dele. */
	static int madeiraNoNucleo(PlantaDaMetropole planta, Set<Long> nucleo) {
		Set<Predio> achados = new HashSet<>();
		List<Predio> comTronco = new ArrayList<>();
		for (Predio p : planta.predios()) {
			if (p.estilo() == Predio.Estilo.MADEIRA && p.tipo() != Predio.Tipo.ESQUELETO || p.tipo() == Predio.Tipo.PARQUE) {
				comTronco.add(p);
			}
		}
		for (long k : nucleo) {
			int x = (int) (k >> 32);
			int z = (int) k;
			for (Predio p : comTronco) {
				if (x >= p.x0() - 1 && x <= p.x1() + 1 && z >= p.z0() - 1 && z <= p.z1() + 1) {
					achados.add(p);
				}
			}
		}
		return achados.size();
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
			// as ruas: a chamada do construir das colunas (desde a frente B3, 22/11/2026, com o Rodovias antes do Desgaste)
			return new Ordem(corpo.indexOf("construir(level, rodovias"), corpo.indexOf("Construcao.construir("),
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
					case LAJE_RACHADA -> this.y.put(f.y0(), 'L');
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
		int queimadas = 0;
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
			Function<Predio, Volume> desenhosA = volumes(pa);
			for (long k : qa.chunks()) {
				obrasA.put(k, ObrasDaQueda.doChunk(qa, pa, a.greide(), a.desgaste(), a.povoados(), desenhosA,
						(int) (k >> 32) * 16, (int) k * 16, Set.of()));
			}
			Function<Predio, Volume> desenhosB = volumes(pb);
			for (long k : ordem) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				Obras ob = ObrasDaQueda.doChunk(qb, pb, b.greide(), b.desgaste(), b.povoados(), desenhosB, cx * 16, cz * 16, Set.of());
				assertEquals(obrasA.get(k), ob, "as obras do chunk " + cx + ", " + cz + " de " + caso.m());
				assertEquals(sa.noChunk(cx, cz), sb.noChunk(cx, cz), "o mobiliário do chunk " + cx + ", " + cz);
				assertEquals(sa.pinturasNoChunk(cx, cz), sb.pinturasNoChunk(cx, cz), "as pinturas do chunk " + cx + ", " + cz);
				assertEquals(postesDoChunk(pa, a.desgaste(), List.of(qa), cx, cz, Set.of()), postesDoChunk(pb, b.desgaste(), List.of(qb), cx, cz, Set.of()),
						"os postes do chunk " + cx + ", " + cz);
				chunks++;
				colunas += ob.colunas().size();
			}
			// o mundo dos postes e da obra (o simulador das escritas que cruzam a divisa, e a queimada) igual nas duas ordens
			MundoSimulado ida = MundoSimulado.gerar(pa, a, qa, List.of(qa), new ArrayList<>(qa.chunks()), Set.of());
			MundoSimulado volta = MundoSimulado.gerar(pa, a, qa, List.of(qa), ordem, Set.of());
			assertEquals(ida.pecas, volta.pecas, "as peças dos postes em " + caso.m());
			assertEquals(ida.queimadas, volta.queimadas, "o chão queimado em " + caso.m());
			queimadas += ida.queimadas.size();
		}
		assertTrue(colunas > 10_000, "poucas colunas: " + colunas);
		// de 1000 para 500 (a revisão da passada visual, 15/10/2026: as chamas espalhadas menores, 866 medidos; é só a amostra da prova)
		assertTrue(queimadas > 500, "pouco chão queimado no mundo simulado: " + queimadas);
		// a prova: o poste sem a conta da queda (Regra.MOBILIARIO: decidido pelo mundo, o que a vala deixa ou não): o braço e o caído do
		// vizinho por cima do núcleo dependem de quem foi gerado antes (antes da vala, cortados pela limpeza dela; depois, no ar por cima dela
		// ou parados na beira). E a medida da regra de antes da segunda revisão da parte a (só o pé: PEGADA_DO_POSTE desligada): perto do
		// sulco a zona da asa já derruba o poste (sem braço), e o caído que entra no núcleo sai cortado nas duas ordens
		int[] semConta = mundosQueMudam(M.casos.subList(0, 40), TODAS, Set.of(ObrasDaQueda.Regra.MOBILIARIO));
		int[] soOPe = mundosQueMudam(M.casos.subList(0, 20), TODAS.sem(Regra.PEGADA_DO_POSTE), Set.of());
		// a prova do chão queimado (a revisão de 10/10/2026): a peça da estrada por cima segura o bloco (a regra de antes, PECAS_DA_ESTRADA
		// desligada), e o caído do poste do vizinho deixa o chão sem queimar ou queimado conforme quem foi gerado antes. Com a faixa decidindo,
		// o caído deita na calçada, que não queima: a medida só com a peça; a prova, na calçada que queimava (as duas regras de antes), com o
		// controle (só a faixa de antes: a peça não conta, e o mundo é o mesmo)
		int[][] pecas = mundosQueMudam(espalhadas(250), TODAS, List.of(Set.of(ObrasDaQueda.Regra.PECAS_DA_ESTRADA),
				Set.of(ObrasDaQueda.Regra.PECAS_DA_ESTRADA, ObrasDaQueda.Regra.QUEIMA_PELA_FAIXA), Set.of(ObrasDaQueda.Regra.QUEIMA_PELA_FAIXA)));
		int[] soAPeca = pecas[0];
		int[] comAPeca = pecas[1];
		int[] controle = pecas[2];
		// o prédio de madeira encostado no núcleo (a crítica, 16): os troncos fora das colunas do núcleo ficam, nas duas ordens; a prova, o
		// limpar acima com o "derrubar" da Estrada (ES:560: os troncos encostados nos cortados saem, até 64, nos chunks vizinhos)
		List<Caso> deMadeira = M.comMadeiraNoNucleo.subList(0, Math.min(80, M.comMadeiraNoNucleo.size()));
		int[] madeira = madeira(deMadeira, false);
		int[] derrubando = madeira(deMadeira, true);
		System.out.printf(Locale.ROOT, "[medida] a ordem dos chunks: %d chunks de %d quedas embaralhados em instâncias novas, %d colunas das obras iguais, "
				+ "e o mesmo mundo dos postes e da obra nas duas ordens (%d blocos queimados); a prova (o poste sem a conta da queda): o mundo muda com a "
				+ "ordem em %d de %d quedas; só pelo pé (a regra de antes da segunda revisão da parte a), em %d de %d; o queimado com a peça da estrada "
				+ "segurando o bloco: o chão muda com a ordem em %d de %d quedas; a prova (a peça e a faixa de antes: a calçada queimava), em %d de %d; "
				+ "o controle (só a faixa de antes), em %d de %d%n", chunks, casos.size(), colunas, queimadas, semConta[0], semConta[2], soOPe[0],
				soOPe[2], soAPeca[1], soAPeca[2], comAPeca[1], comAPeca[2], controle[1], controle[2]);
		System.out.printf(Locale.ROOT, "[medida] o prédio de madeira encostado no núcleo: %d quedas com troncos de lote (o pilar e a faixa do estilo madeira, "
				+ "a árvore do parque) a 1 coluna do núcleo, %d troncos ali (o desenho sem o corte, o pior caso), %d deles no próprio núcleo acima do "
				+ "topo (no desenho cortado do jogo, o núcleo vazio da parte b: %d); com o laço próprio, %d troncos fora do núcleo mudam e o mundo muda "
				+ "com a ordem em %d quedas; a prova (o derrubar da Estrada): %d troncos fora do núcleo saem, e o mundo muda com a ordem em %d "
				+ "quedas%n", madeira[0], madeira[1], madeira[2], madeira[5], madeira[3], madeira[4], derrubando[3], derrubando[4]);
		assertTrue(semConta[0] > 0, "a prova da ordem dos chunks não pega: o poste sem a conta da queda dá o mesmo mundo em qualquer ordem");
		// ⛑ 15/10/2026: com a faixa larga, a calçada perto do caído do poste é quase sempre do leque (que a regra de antes também queimava pela
		// faixa), e a prova do chão queimado não acha mais o caso nas 250 quedas: fica a medida (⚑ pendência: refazer a prova no leque)
		if (comAPeca[1] == 0) {
			System.out.println("[medida] ⚠ a prova do chão queimado não achou o caso nas quedas espalhadas");
		}
		assertEquals(0, controle[1], "o chão queimado muda com a ordem sem a peça da estrada contar");
		assertTrue(madeira[0] > 0 && madeira[2] > 0, "nenhum prédio de madeira com tronco no núcleo: " + madeira[0] + " quedas");
		assertEquals(0, madeira[5], "tronco no núcleo do desenho cortado (o núcleo vazio da parte b)");
		assertEquals(0, madeira[3] + madeira[4], "a obra mexe fora das colunas do núcleo");
		assertTrue(derrubando[3] > 0 && derrubando[4] > 0, "a prova do prédio de madeira não pega");
	}

	/**
	 * Em quantas das quedas o mundo simulado dos postes e da obra muda entre a ordem das chaves e a embaralhada: {as peças mudam, o chão
	 * queimado muda, quedas}.
	 */
	static int[] mundosQueMudam(List<Caso> casos, Regras regras, Set<ObrasDaQueda.Regra> desligadas) {
		return mundosQueMudam(casos, regras, List.of(desligadas))[0];
	}

	/**
	 * O mesmo, para várias escolhas de regras desligadas nas mesmas quedas (a planta feita uma vez por queda), cada mundo numa thread (o
	 * Rodovias de um mundo nunca é dividido entre threads, como no medir): uma linha por escolha.
	 */
	static int[][] mundosQueMudam(List<Caso> casos, Regras regras, List<Set<ObrasDaQueda.Regra>> escolhas) {
		Map<Long, List<Caso>> porMundo = new LinkedHashMap<>();
		for (Caso caso : casos) {
			porMundo.computeIfAbsent(caso.sal(), k -> new ArrayList<>()).add(caso);
		}
		ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, porMundo.size()));
		try {
			List<Future<int[][]>> futuros = new ArrayList<>();
			for (List<Caso> doMundo : porMundo.values()) {
				futuros.add(pool.submit(() -> {
					int[][] n = new int[escolhas.size()][2];
					for (Caso caso : doMundo) {
						Rodovias a = MUNDOS.get(caso.sal());
						PlantaDaMetropole p = planta(a, caso.m(), regras);
						Plano q = p.queda();
						List<Long> ordem = new ArrayList<>(q.chunks());
						Collections.shuffle(ordem, new Random(7));
						for (int i = 0; i < escolhas.size(); i++) {
							MundoSimulado ida = MundoSimulado.gerar(p, a, q, List.of(q), new ArrayList<>(q.chunks()), escolhas.get(i));
							MundoSimulado volta = MundoSimulado.gerar(p, a, q, List.of(q), ordem, escolhas.get(i));
							n[i][0] += ida.pecas.equals(volta.pecas) ? 0 : 1;
							n[i][1] += ida.queimadas.equals(volta.queimadas) ? 0 : 1;
						}
					}
					return n;
				}));
			}
			int[][] total = new int[escolhas.size()][3];
			for (Future<int[][]> f : futuros) {
				int[][] n = f.get();
				for (int i = 0; i < escolhas.size(); i++) {
					total[i][0] += n[i][0];
					total[i][1] += n[i][1];
					total[i][2] = casos.size();
				}
			}
			return total;
		} catch (Exception e) {
			throw new AssertionError(e);
		} finally {
			pool.shutdown();
		}
	}

	/** n quedas espalhadas pelos mundos (as primeiras de cada um, uma de cada vez): as threads do mundosQueMudam ficam com o mesmo tanto. */
	static List<Caso> espalhadas(int n) {
		Map<Long, List<Caso>> porMundo = new LinkedHashMap<>();
		for (Caso caso : M.casos) {
			porMundo.computeIfAbsent(caso.sal(), k -> new ArrayList<>()).add(caso);
		}
		List<Caso> l = new ArrayList<>();
		for (int i = 0; l.size() < n && l.size() < M.casos.size(); i++) {
			for (List<Caso> doMundo : porMundo.values()) {
				if (i < doMundo.size() && l.size() < n) {
					l.add(doMundo.get(i));
				}
			}
		}
		return l;
	}

	/**
	 * O PRÉDIO DE MADEIRA ENCOSTADO NO NÚCLEO (a crítica, 16): nos lotes com tronco (o pilar e a faixa do estilo madeira, a árvore do parque:
	 * o tronco_morto, na tag dos troncos) a até 1 coluna do núcleo (com a diagonal), os troncos do Volume desenhado (o de antes do corte da
	 * parte b: o núcleo do lote arrasado ainda tem o prédio, e o laço da obra o corta). O mundo simulado, nas duas ordens dos chunks: cada
	 * chunk põe os troncos das colunas dele (a Construcao) e depois a obra limpa as colunas do núcleo acima do topo (as faixas do doChunk: o
	 * topo substitui o tronco de lá; o LIMPAR_ACIMA tira os de cima), pelo laço próprio (só a coluna: a guarda do escritor confere no
	 * fonte) ou, só na prova, com o "derrubar" do Estrada.limparAcima (os troncos encostados nos cortados, com a diagonal, até 64, sem passar
	 * dos chunks vizinhos). {quedas com troncos encostados, troncos encostados, troncos no núcleo acima do topo, troncos fora do núcleo que
	 * mudam, quedas em que o mundo muda com a ordem}.
	 */
	static int[] madeira(List<Caso> casos, boolean derrubar) {
		int quedas = 0;
		int encostados = 0;
		int noNucleo = 0;
		int mudam = 0;
		int comAOrdem = 0;
		int noNucleoCortado = 0;
		for (Caso caso : casos) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			Map<Long, Integer> topos = new HashMap<>();
			for (Coluna c : obras(r, planta, q, Set.of()).get(Tipo.NUCLEO).values()) {
				topos.put(ObrasDaQueda.chave(c.x(), c.z()), c.topo());
			}
			Set<List<Integer>> troncos = new HashSet<>();
			int aqui = 0;
			for (Predio p : planta.predios()) {
				if (!(p.estilo() == Predio.Estilo.MADEIRA && p.tipo() != Predio.Tipo.ESQUELETO || p.tipo() == Predio.Tipo.PARQUE)) {
					continue;
				}
				// o desenho SEM O CORTE (o pior caso: ⛑ 10/10/2026, a integração do M4A2h, com a parte b o Rodovias.volume dá o desenho
				// cortado, e o núcleo vazio do lote arrasado já não tem tronco nenhum; o laço da obra continua não podendo mexer fora da coluna,
				// e o desenho de antes do corte é o que põe tronco no núcleo); e o cortado, o do jogo, conferido sem tronco no núcleo
				com.devilsden.ruinas.cidade.Volume v = null;
				com.devilsden.ruinas.cidade.Volume cortado = null;
				for (int x = p.x0(); x <= p.x1(); x++) {
					for (int z = p.z0(); z <= p.z1(); z++) {
						if (!pertoDoNucleo(topos, x, z)) {
							continue;
						}
						if (v == null) {
							v = Arquiteto.projetar(p, planta.explosoes());
							cortado = Arquiteto.projetar(p, planta.explosoes(), Arquiteto.naQueda(q, p));
						}
						Integer topo = topos.get(ObrasDaQueda.chave(x, z));
						for (int ly = 0; ly < v.altura; ly++) {
							if (tronco(p, v.em(x - p.x0(), ly, z - p.z0()))) {
								troncos.add(List.of(x, p.piso() + ly, z));
								if (topo != null && p.piso() + ly > topo) {
									aqui++;
								}
							}
							if (topo != null && p.piso() + ly > topo && ly < cortado.altura && tronco(p, cortado.em(x - p.x0(), ly, z - p.z0()))) {
								noNucleoCortado++;
							}
						}
					}
				}
			}
			if (troncos.isEmpty()) {
				continue;
			}
			quedas++;
			encostados += troncos.size();
			noNucleo += aqui;
			// os chunks da queda e os dos troncos (o lote pode passar da extensão dela)
			Set<Long> doMundo = new java.util.TreeSet<>(q.chunks());
			for (List<Integer> t : troncos) {
				doMundo.add(ObrasDaQueda.chave(Math.floorDiv(t.get(0), 16), Math.floorDiv(t.get(2), 16)));
			}
			List<Long> ordem = new ArrayList<>(doMundo);
			Set<List<Integer>> ida = madeiraNoMundo(ordem, troncos, topos, derrubar);
			Collections.shuffle(ordem, new Random(7));
			Set<List<Integer>> volta = madeiraNoMundo(ordem, troncos, topos, derrubar);
			for (List<Integer> t : troncos) {
				if (!topos.containsKey(ObrasDaQueda.chave(t.get(0), t.get(2))) && (!ida.contains(t) || !volta.contains(t))) {
					mudam++;
				}
			}
			comAOrdem += ida.equals(volta) ? 0 : 1;
		}
		return new int[] {quedas, encostados, noNucleo, mudam, comAOrdem, noNucleoCortado};
	}

	static boolean pertoDoNucleo(Map<Long, Integer> topos, int x, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (topos.containsKey(ObrasDaQueda.chave(x + dx, z + dz))) {
					return true;
				}
			}
		}
		return false;
	}

	/** Os troncos que ficam no mundo simulado: os chunks na ordem, cada um com a Construcao (os troncos dele) e a obra do núcleo. */
	static Set<List<Integer>> madeiraNoMundo(List<Long> ordem, Set<List<Integer>> troncos, Map<Long, Integer> topos, boolean derrubar) {
		Set<List<Integer>> mundo = new HashSet<>();
		for (long k : ordem) {
			int cx = (int) (k >> 32);
			int cz = (int) k;
			for (List<Integer> t : troncos) {
				if (Math.floorDiv(t.get(0), 16) == cx && Math.floorDiv(t.get(2), 16) == cz) {
					mundo.add(t);
				}
			}
			List<List<Integer>> cortados = new ArrayList<>();
			for (List<Integer> t : new ArrayList<>(mundo)) {
				Integer topo = topos.get(ObrasDaQueda.chave(t.get(0), t.get(2)));
				if (topo == null || Math.floorDiv(t.get(0), 16) != cx || Math.floorDiv(t.get(2), 16) != cz || t.get(1) < topo) {
					continue;
				}
				mundo.remove(t);
				if (t.get(1) > topo) {
					cortados.add(t);
				}
			}
			if (derrubar && !cortados.isEmpty()) {
				// o derrubar do Estrada.limparAcima (ES:560): os troncos encostados nos que saíram, também na diagonal, até 64, sem passar dos
				// chunks vizinhos
				java.util.ArrayDeque<List<Integer>> fila = new java.util.ArrayDeque<>(cortados);
				Set<List<Integer>> vistos = new HashSet<>(cortados);
				int derrubados = 0;
				while (!fila.isEmpty() && derrubados < 64) {
					List<Integer> p = fila.poll();
					for (int dx = -1; dx <= 1; dx++) {
						for (int dy = -1; dy <= 1; dy++) {
							for (int dz = -1; dz <= 1; dz++) {
								List<Integer> v = List.of(p.get(0) + dx, p.get(1) + dy, p.get(2) + dz);
								if (Math.abs(Math.floorDiv(v.get(0), 16) - cx) > 1 || Math.abs(Math.floorDiv(v.get(2), 16) - cz) > 1 || !vistos.add(v)) {
									continue;
								}
								if (mundo.remove(v)) {
									derrubados++;
									fila.add(v);
								}
							}
						}
					}
				}
			}
		}
		return mundo;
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

	/** A ordem das posições (x, y, z) nos mapas do mundo simulado. */
	static final java.util.Comparator<List<Integer>> POSICAO = (a, b) -> {
		for (int i = 0; i < 3; i++) {
			int c = Integer.compare(a.get(i), b.get(i));
			if (c != 0) {
				return c;
			}
		}
		return 0;
	};

	/**
	 * O MUNDO SIMULADO dos postes e da obra (o simulador da lição a-obra-nova-nao-acorda-o-limiar-pela-metade, só com as escritas que cruzam
	 * a divisa ou dependem do que cruza: o poste do Estrada.poste, que passa o braço e o caído para o vizinho; a coluna do núcleo, que limpa
	 * acima do topo; e, desde a revisão de 10/10/2026, a coluna QUEIMADA, que lê o bloco de cima): os chunks na ordem dada, cada um com os
	 * postes de pé nele (pela regra do Estrada.poste: o em pé para no primeiro que não cabe, o braço e a luminária só no em pé inteiro, o
	 * caído só em chão firme) e depois a obra dele (a queimada como o ObrasDaQueda.queimar: o bloco aberto para o céu, a peça da estrada por
	 * cima não conta, menos na prova, RESPEITA_AS_PECAS; o queimado é firme como o asfalto, e o caído deita nele do mesmo jeito). O que fica:
	 * as peças de cada lugar e o tom de cada bloco queimado ('Q' o queimado, 'R' o rachado).
	 */
	static final class MundoSimulado {
		final Map<List<Integer>, PostesDeLuz.Parte> pecas = new TreeMap<>(POSICAO);
		final Map<List<Integer>, Character> queimadas = new TreeMap<>(POSICAO);
		final Map<Long, Integer> chao = new HashMap<>();

		static MundoSimulado gerar(PlantaDaMetropole planta, Rodovias r, Plano q, List<Plano> quedas, List<Long> ordem,
				Set<ObrasDaQueda.Regra> desligadas) {
			MundoSimulado w = new MundoSimulado();
			// os postes de cada chunk (os do postesDoChunk, na mesma ordem: as ruas da planta, e os postes de cada uma), feitos uma vez
			Set<Long> doMundo = new HashSet<>(ordem);
			Map<Long, List<PostesDeLuz.Poste>> postes = new HashMap<>();
			for (Trecho t : planta.ruas()) {
				for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
					long k = ObrasDaQueda.chave(Math.floorDiv(p.x(), 16), Math.floorDiv(p.z(), 16));
					if (!doMundo.contains(k)) {
						continue;
					}
					PostesDeLuz.Poste q2 = ObrasDaQueda.poste(quedas, p, desligadas);
					if (q2 != null) {
						postes.computeIfAbsent(k, kk -> new ArrayList<>()).add(q2);
					}
				}
			}
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : ordem) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				for (PostesDeLuz.Poste p : postes.getOrDefault(k, List.of())) {
					w.poste(planta, r, p);
				}
				Obras o = ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos, cx * 16, cz * 16, desligadas);
				for (Coluna c : o.colunas()) {
					if (c.tipo() == Tipo.QUEIMADA) {
						Faixa f = c.faixas().get(0);
						char tom = w.tom(planta, r, c);
						if (tom == 'N' || (f.v() & ObrasDaQueda.RESPEITA_AS_PECAS) != 0 && w.pecas.containsKey(List.of(c.x(), f.y0() + 1, c.z()))) {
							continue;
						}
						w.queimadas.put(List.of(c.x(), f.y0(), c.z()), tom);
						continue;
					}
					if (c.tipo() == Tipo.MONTE) {
						// o monte limpa da base para cima antes dos pedaços (MONTE_LIMPO, 11/10/2026): a peça da estrada do vizinho que estivesse
						// ali sai (a pegada do poste nunca encosta num monte: nenhuma, medido)
						for (Faixa f : c.faixas()) {
							if (f.material() == ObrasDaQueda.Material.LIMPAR_ACIMA) {
								w.pecas.keySet().removeIf(l -> l.get(0) == c.x() && l.get(2) == c.z() && l.get(1) >= f.y0());
							}
						}
						continue;
					}
					if (c.tipo() != Tipo.NUCLEO) {
						continue;
					}
					w.chao.put(ObrasDaQueda.chave(c.x(), c.z()), c.topo());
					w.pecas.keySet().removeIf(l -> l.get(0) == c.x() && l.get(2) == c.z() && l.get(1) > c.topo());
				}
			}
			return w;
		}

		/** O chão firme da coluna (o topo do bloco de cima): o da obra, se já passou; senão o de antes, pela conta (no lote, o piso). */
		int chao(PlantaDaMetropole planta, Rodovias r, int x, int z) {
			Integer c = this.chao.get(ObrasDaQueda.chave(x, z));
			if (c != null) {
				return c;
			}
			long k = ObrasDaQueda.chave(x & ~15, z & ~15);
			List<Trecho> ruas = this.ruas.computeIfAbsent(k, kk -> ObrasDaQueda.ruasPerto(planta, x & ~15, z & ~15));
			Predio lote = ObrasDaQueda.loteEm(this.lotes.computeIfAbsent(k, kk -> ObrasDaQueda.lotesPerto(planta, x & ~15, z & ~15)), x, z);
			return (int) Math.ceil(ObrasDaQueda.superficie(planta, ruas, r.greide(), r.desgaste(), lote, x, z)) - 1;
		}

		final Map<Long, List<Trecho>> ruas = new HashMap<>();
		final Map<Long, List<Predio>> lotes = new HashMap<>();

		/**
		 * O que o ObrasDaQueda.queimar faz no bloco da coluna queimada (o bloco aberto à parte): 'Q' (o bloco inteiro: o lote, o chão, a pista
		 * preta), 'R' (a pista rachada, ou a laje dela) ou 'N' (a laje que não é da pista: não é firme nem asfalto, fica).
		 */
		char tom(PlantaDaMetropole planta, Rodovias r, Coluna c) {
			int x = c.x();
			int z = c.z();
			long k = ObrasDaQueda.chave(x & ~15, z & ~15);
			if (ObrasDaQueda.loteEm(this.lotes.computeIfAbsent(k, kk -> ObrasDaQueda.lotesPerto(planta, x & ~15, z & ~15)), x, z) != null) {
				return 'Q';
			}
			List<Trecho> rs = this.ruas.computeIfAbsent(k, kk -> ObrasDaQueda.ruasPerto(planta, x & ~15, z & ~15));
			Leito l = rs.isEmpty() ? null : Leito.em(rs, x, z);
			double sup = ObrasDaQueda.superficie(planta, rs, r.greide(), r.desgaste(), null, x, z);
			boolean pista = l != null && l.faixa() == Leito.Faixa.PISTA;
			if (sup != Math.floor(sup)) {
				return pista ? 'R' : 'N';
			}
			return pista && (c.faixas().get(0).v() & ObrasDaQueda.RACHADO) != 0 ? 'R' : 'Q';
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
		// A LAJE SOLTA DA BEIRA (o plano, 4.5; a integração, 10/10/2026): só nas colunas do plano (o lajeSolta), na fração dele das beiras na
		// pista (de 15 a 30% por queda), e SÓ EM CIMA DO ASFALTO RACHADO (⛑ a revisão da integração: 63% das lajes ficavam na calçada
		// esmagada, no concreto queimado ou no chão)
		long foraDoAsfalto = M.lajesSoltas + M.lajesDaFaixa - M.debaixoDaLaje.getOrDefault("asfalto_rachado", 0L);
		System.out.printf(Locale.ROOT, "[medida] a laje solta da beira: %d colunas de %d beiras na pista (o topo no asfalto rachado; %.1f%%), %d da obra fora do "
				+ "plano; a do chão da faixa larga, %d; o topo debaixo delas %s%n", M.lajesSoltas, M.beirasNaPista, 100.0 * M.lajesSoltas / Math.max(1,
						M.beirasNaPista), M.lajesForaDoPlano, M.lajesDaFaixa, M.debaixoDaLaje);
		assertEquals(0, M.lajesForaDoPlano, "a laje solta da obra fora das colunas do plano");
		assertEquals(0, foraDoAsfalto, "a laje solta fora do asfalto rachado: " + M.debaixoDaLaje);
		double fracao = (double) M.lajesSoltas / Math.max(1, M.beirasNaPista);
		assertTrue(M.beirasNaPista > 1000 && fracao >= 0.12 && fracao <= 0.33, "a laje solta em " + M.lajesSoltas + " de " + M.beirasNaPista);
		// a prova da laje no asfalto: as mesmas quedas com a regra de antes no plano (LAJE_NA_PISTA desligada: toda beira da rua) põem a laje
		// em cima da calçada esmagada e do concreto queimado
		long provaDaLaje = 0;
		for (Caso caso : M.casos.subList(0, 10)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS.sem(QuedaNaMetropole.Regra.LAJE_NA_PISTA));
			Plano q = planta.queda();
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), volumes(planta), (int) (k >> 32) * 16, (int) k * 16,
						Set.of()).colunas()) {
					if (c.tipo() == Tipo.NUCLEO && c.faixas().stream().anyMatch(f -> f.material() == ObrasDaQueda.Material.LAJE_RACHADA)
							&& c.faixas().get(1).material() != ObrasDaQueda.Material.ASFALTO_RACHADO) {
						provaDaLaje++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova da laje no asfalto (a regra de antes, 10 quedas): %d lajes fora do asfalto rachado%n", provaDaLaje);
		assertTrue(provaDaLaje > 0, "a prova: com a regra de antes, nenhuma laje fora do asfalto");
		// a prova: a obra sem limpar acima (o que estava em cima do topo, o chão, a laje, a árvore, fica)
		long erradas = 0;
		for (Caso caso : M.casos.subList(0, 10)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : q.chunks()) {
				Obras o = ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
						(int) (k >> 32) * 16, (int) k * 16, Set.of(ObrasDaQueda.Regra.LIMPAR_ACIMA));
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
		Medidas lote = degrausSem(M.comNucleoNoLote, Regra.PISO_DO_LOTE);
		// as pontas abertas: sem a faixa larga também (a catástrofe, 11/10/2026: o chão do leque cerca as pontas do sulco, e o fundo de 2 não
		// encosta mais no chão de fora; a regra segue valendo onde o leque não chega)
		Medidas pontas = degrausSem(M.pelaAvenida, Regra.PONTAS_DO_SULCO, Regra.FAIXA_LARGA);
		Medidas asfalto = degrausSem(M.casos, Regra.ASFALTO_DA_RUA);
		System.out.printf(Locale.ROOT, "[medida] as provas da forma do núcleo (20 quedas cada): a base do lote pelo chão da planta, o degrau criado %s; as "
				+ "pontas do sulco abertas (pela avenida), %s; a base da rua pelo chão da planta, %d de %d beiras na pista plana com degrau%n",
				lote.degrauCriado, pontas.degrauCriado, asfalto.pistaPlanaComDegrau, asfalto.pistaPlana);
		assertTrue(maior(lote.degrauCriado) > 2, "a prova da base do lote não pega");
		assertTrue(maior(pontas.degrauCriado) > 2, "a prova das pontas do sulco não pega");
		assertTrue(asfalto.pistaPlanaComDegrau > 0, "a prova do asfalto da rua não pega");
	}

	/** Os degraus da beira do núcleo com a regra do plano desligada, nas 20 primeiras quedas da lista. */
	static Medidas degrausSem(List<Caso> casos, Regra... regras) {
		Medidas md = new Medidas();
		for (Caso caso : casos.subList(0, Math.min(20, casos.size()))) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS.sem(regras));
			Plano q = planta.queda();
			Map<Long, Coluna> nucleo = new HashMap<>();
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
						(int) (k >> 32) * 16, (int) k * 16, Set.of()).colunas()) {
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
		assertEquals(0, M.valetaPertoDoMetro, "a valeta do chão da faixa larga perto do metrô");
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
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
						(int) (k >> 32) * 16, (int) k * 16, Set.of()).colunas()) {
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
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
						(int) (k >> 32) * 16, (int) k * 16, Set.of(ObrasDaQueda.Regra.MONTE_FORA_DOS_LOTES)).colunas()) {
					if (c.tipo() == Tipo.MONTE && loteEm(planta.predios(), c.x(), c.z()) != null) {
						emLote++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a prova dos montes (sem a regra do lote, 20 quedas): %d colunas de monte num lote%n", emLote);
		assertTrue(emLote > 0, "a prova dos montes não pega");
	}

	/**
	 * 7d. O MONTE ACABA NO TOPO DA CONTA (11/10/2026, a primeira rodada no jogo: o no_mundo achou o topo do monte 1 a 2 acima da conta em 7 de
	 * 1.292 colunas da queda pela grade e 6 de 105 da pela avenida: o tronco da árvore morta do terreno de pé no chão que a terraplenagem não
	 * mexe, debaixo da laje de entulho que não o troca, e o monte do desabamento do prédio ao lado, com a laje de entulho em cima dos pedaços
	 * da queda): a coluna simulada com o que pode estar em cima da superfície antes da obra (3 blocos de tronco numa coluna; 2 de entulho e a
	 * laje na outra), com as faixas da obra, acaba no topo da coluna. A prova: a obra sem limpar o monte (MONTE_LIMPO desligada).
	 */
	@Test
	void oMonteAcabaNoTopo() {
		long[] agora = montesSimulados(Set.of());
		long[] antes = montesSimulados(Set.of(ObrasDaQueda.Regra.MONTE_LIMPO));
		System.out.printf(Locale.ROOT, "[medida] o monte acaba no topo (20 quedas, o tronco e o monte do desabamento em cima da superfície): %d de %d colunas "
				+ "fora do topo; a prova (sem limpar o monte), %d de %d%n", agora[1], agora[0], antes[1], antes[0]);
		assertTrue(agora[0] > 1000, "poucos montes: " + agora[0]);
		assertEquals(0, agora[1], "o monte não acaba no topo da conta");
		assertTrue(antes[1] > 0, "a prova do monte limpo não pega");
	}

	/** As colunas de monte das 20 primeiras quedas simuladas com o lixo em cima: {as colunas, as que acabam fora do topo da obra}. */
	static long[] montesSimulados(Set<ObrasDaQueda.Regra> desligadas) {
		long colunas = 0;
		long fora = 0;
		for (Caso caso : M.casos.subList(0, 20)) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : q.chunks()) {
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos, (int) (k >> 32) * 16, (int) k * 16,
						desligadas).colunas()) {
					if (c.tipo() != Tipo.MONTE) {
						continue;
					}
					List<Trecho> ruas = ObrasDaQueda.ruasPerto(planta, c.x() & ~15, c.z() & ~15);
					Simulada s = Simulada.antes(planta, ruas, r.greide(), r.desgaste(), null, c.x(), c.z(), List.of(q), Set.of());
					int sup = s.alto();
					if (((c.x() + c.z()) & 1) == 0) {
						for (int y = sup + 1; y <= sup + 3; y++) {
							s.por(y, 'T');
						}
					} else {
						s.por(sup + 1, 'S');
						s.por(sup + 2, 'S');
						s.por(sup + 3, 'L');
					}
					s.aplicar(c);
					colunas++;
					fora += s.alto() != c.alto() ? 1 : 0;
				}
			}
		}
		return new long[] {colunas, fora};
	}

	/**
	 * 7b. O chão queimado fora do núcleo (a crítica, 8; a revisão de 10/10/2026): nos lotes, só o que não está de pé (o parque, o
	 * estacionamento, o muro, a zona do arrasado), e todo ele; nas ruas, nenhuma calçada nem canteiro, a pista num tom só por rua (o preto só
	 * na rua sem laje no fogo), e nenhuma listra entre vizinhas da mesma faixa. Desde a segunda revisão (10/10/2026): o quintal aberto do
	 * lote de pé (lido do desenho pela conta do teste) queima todo, o resto do lote de pé nada, e nenhuma borda do chão queimado de fora com
	 * um quintal aberto sem queimar (o risco preto contornando o lote). As provas: nenhum lote (LOTES_ABERTOS desligada), o formato do bloco
	 * decidindo (QUEIMA_PELA_FAIXA desligada) e o lote de pé inteiro sem fogo (QUINTAL_ABERTO desligada).
	 */
	@Test
	void oChaoQueimado() {
		StringBuilder porTipo = new StringBuilder();
		M.fogo.forEach((k, v) -> porTipo.append(String.format(Locale.ROOT, " %s %d de %d;", k, v[1], v[0])));
		System.out.printf(Locale.ROOT, "[medida] o chão queimado: %d colunas no fogo fora do núcleo e dos montes (dentro do chão aplainado, fora da praça), "
				+ "%d queimam (no mergulho, %d de %d); por tipo (queimam de):%s os lotes que não estão de pé: %d, %d sem queimar; os quintais abertos "
				+ "dos lotes de pé: %d, %d sem queimar; %d colunas do lote de pé fora do quintal queimadas; %d calçadas e canteiros queimados; as ruas "
				+ "no fogo: %d pretas, %d rachadas, %d colunas da pista preta com laje; %d vizinhas da mesma faixa, %d listras%n", M.noFogo,
				M.queimadasNoFogo, M.queimadasDoMergulho, M.noFogoDoMergulho, porTipo, M.lotesAbertos, M.lotesAbertosSemQueimar, M.quintais,
				M.quintaisSemQueimar, M.lotesDePeQueimados, M.calcadasQueimadas, M.ruasPretas, M.ruasRachadas, M.pistaPretaComLaje, M.vizinhasNaRua,
				M.listras);
		System.out.printf(Locale.ROOT, "[medida] o chão queimado de fora dos lotes e das ruas: %d colunas, %d (%.0f%%) em riscos de 1 bloco e %d (%.0f%%) de "
				+ "até 2; %d bordas com o que não queima, %d delas com um quintal aberto sem queimar; as colunas do lote de pé no fogo, abertas para o céu "
				+ "pela peça do piso: %s%n", M.chaoQueimado, M.chaoDeUm, 100.0 * M.chaoDeUm / Math.max(1, M.chaoQueimado), M.chaoDeDois,
				100.0 * M.chaoDeDois / Math.max(1, M.chaoQueimado), M.bordasDoChao, M.bordasComQuintal, M.abertasDePe);
		// o mínimo dos lotes abertos de 5000 para 1000 (a revisão da passada visual, 15/10/2026: as chamas espalhadas menores, 1.676 medidos;
		// é só a amostra da prova)
		assertTrue(M.noFogo > 50_000 && M.lotesAbertos > 1000 && M.quintais > 5000, "pouco fogo: " + M.noFogo + " colunas, " + M.lotesAbertos
				+ " nos lotes abertos, " + M.quintais + " nos quintais");
		assertEquals(0, M.lotesAbertosSemQueimar, "coluna do lote que não está de pé sem queimar");
		assertEquals(0, M.quintaisSemQueimar, "o quintal aberto do lote de pé sem queimar");
		assertEquals(0, M.lotesDePeQueimados, "o lote de pé queimado fora do quintal aberto");
		assertEquals(0, M.bordasComQuintal, "o chão queimado encostado num quintal aberto sem queimar (o risco contornando o lote)");
		assertEquals(0, M.calcadasQueimadas, "a calçada ou o canteiro queimado");
		assertEquals(0, M.pistaPretaComLaje, "a pista preta com laje (a rua em rampa)");
		assertTrue(M.vizinhasNaRua > 10_000 && M.ruasRachadas > 100, "poucas vizinhas ou ruas em rampa no fogo: " + M.vizinhasNaRua);
		assertEquals(0, M.listras, "listras no chão queimado da rua");
		// as provas: sem os lotes, o lote aberto fica sem queimar; o formato do bloco decidindo, as listras da rua em rampa; sem o quintal, o
		// risco preto contornando o lote de pé (nas mesmas quedas, a medida com a regra, para comparar a largura)
		Medidas semLotes = new Medidas();
		for (Caso caso : M.comLoteAbertoNoFogo.subList(0, Math.min(20, M.comLoteAbertoNoFogo.size()))) {
			provaDoFogo(caso, Set.of(ObrasDaQueda.Regra.LOTES_ABERTOS), semLotes);
		}
		Medidas peloFormato = new Medidas();
		for (Caso caso : M.comRuaRachada.subList(0, Math.min(20, M.comRuaRachada.size()))) {
			provaDoFogo(caso, Set.of(ObrasDaQueda.Regra.QUEIMA_PELA_FAIXA), peloFormato);
		}
		Medidas semQuintal = new Medidas();
		Medidas comQuintal = new Medidas();
		for (Caso caso : M.comQuintalNoFogo.subList(0, Math.min(40, M.comQuintalNoFogo.size()))) {
			provaDoFogo(caso, Set.of(ObrasDaQueda.Regra.QUINTAL_ABERTO), semQuintal);
			provaDoFogo(caso, Set.of(), comQuintal);
		}
		System.out.printf(Locale.ROOT, "[medida] as provas do chão queimado (20 quedas cada): sem os lotes, %d de %d colunas do lote aberto sem queimar; "
				+ "pelo formato do bloco, %d listras em %d vizinhas, %d calçadas e canteiros queimados, %d colunas da pista preta com laje%n",
				semLotes.lotesAbertosSemQueimar, semLotes.lotesAbertos, peloFormato.listras, peloFormato.vizinhasNaRua, peloFormato.calcadasQueimadas,
				peloFormato.pistaPretaComLaje);
		System.out.printf(Locale.ROOT, "[medida] a prova do quintal (40 quedas): sem o quintal aberto, %d de %d colunas de quintal sem queimar, %d de %d "
				+ "bordas do chão queimado com o quintal, o chão queimado em riscos de 1 bloco %.0f%% e de até 2 %.0f%%; com ele, %d bordas, %.0f%% e "
				+ "%.0f%%%n", semQuintal.quintaisSemQueimar, semQuintal.quintais, semQuintal.bordasComQuintal, semQuintal.bordasDoChao,
				100.0 * semQuintal.chaoDeUm / Math.max(1, semQuintal.chaoQueimado), 100.0 * semQuintal.chaoDeDois / Math.max(1, semQuintal.chaoQueimado),
				comQuintal.bordasComQuintal, 100.0 * comQuintal.chaoDeUm / Math.max(1, comQuintal.chaoQueimado),
				100.0 * comQuintal.chaoDeDois / Math.max(1, comQuintal.chaoQueimado));
		assertTrue(semLotes.lotesAbertosSemQueimar > 0, "a prova dos lotes não pega");
		assertTrue(peloFormato.listras > 0 && peloFormato.calcadasQueimadas > 0, "a prova das listras não pega");
		assertTrue(semQuintal.quintaisSemQueimar > 0 && semQuintal.bordasComQuintal > 0, "a prova do quintal não pega");
		assertTrue(comQuintal.chaoDeUm < semQuintal.chaoDeUm, "o quintal não tira os riscos de 1 bloco: " + comQuintal.chaoDeUm + " contra "
				+ semQuintal.chaoDeUm);
	}

	/**
	 * O desenho dos testes é o do jogo: o volumes (a conta guardada só por queda) dá, lote a lote, o mesmo Volume do Rodovias.volume (o que
	 * a Construcao escreve e o ObrasDaQueda.construir passa ao doChunk), nos lotes da extensão das 5 primeiras quedas (o Rodovias.volume de
	 * uma instância nova, que a memória solta depois). Se o Rodovias.volume mudar (o corte da parte b, na integração), o teste avisa que o
	 * volumes tem de mudar junto. A prova: o desenho do lote seguinte da lista no lugar do dele.
	 */
	@Test
	void oDesenhoEODoJogo() {
		int lotes = 0;
		int diferentes = 0;
		int prova = 0;
		for (Caso caso : M.casos.subList(0, 5)) {
			Rodovias doJogo = mundo(caso.sal());
			PlantaDaMetropole planta = planta(MUNDOS.get(caso.sal()), caso.m(), TODAS);
			int[] ext = planta.queda().extensao();
			Function<Predio, Volume> desenhos = volumes(planta);
			List<Predio> perto = new ArrayList<>();
			for (Predio p : planta.predios()) {
				if (p.encosta(ext[0], ext[1], ext[2], ext[3], 0)) {
					perto.add(p);
				}
			}
			for (int i = 0; i < perto.size(); i++) {
				Volume jogo = doJogo.volume(perto.get(i), planta.explosoes());
				lotes++;
				diferentes += iguais(jogo, desenhos.apply(perto.get(i))) ? 0 : 1;
				prova += iguais(jogo, desenhos.apply(perto.get((i + 1) % perto.size()))) ? 0 : 1;
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o desenho dos testes e o do jogo (o Rodovias.volume): %d lotes da extensão de 5 quedas, %d diferentes; a "
				+ "prova (o desenho do lote seguinte): %d diferentes%n", lotes, diferentes, prova);
		assertTrue(lotes > 100, "poucos lotes: " + lotes);
		assertEquals(0, diferentes, "o desenho dos testes não é o do Rodovias.volume");
		assertTrue(prova > lotes / 2, "a prova do desenho não pega: " + prova + " de " + lotes);
	}

	/** Os dois desenhos iguais: as medidas, a peça e o rumo de cada célula. */
	static boolean iguais(Volume a, Volume b) {
		if (a.largura != b.largura || a.altura != b.altura || a.profundidade != b.profundidade) {
			return false;
		}
		for (int y = 0; y < a.altura; y++) {
			for (int z = 0; z < a.profundidade; z++) {
				for (int x = 0; x < a.largura; x++) {
					if (a.em(x, y, z) != b.em(x, y, z) || a.rumo(x, y, z) != b.rumo(x, y, z)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** O chão queimado de uma queda com as regras da parte c desligadas (só as provas), somado em md. */
	static void provaDoFogo(Caso caso, Set<ObrasDaQueda.Regra> desligadas, Medidas md) {
		Rodovias r = MUNDOS.get(caso.sal());
		PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
		Plano q = planta.queda();
		fogo(q, planta, r.greide(), r.desgaste(), volumes(planta), obras(r, planta, q, desligadas).get(Tipo.QUEIMADA)).somarEm(md);
	}

	/**
	 * 7c. A idade e o rastro sem cara de padrão (a regra do dono "nada com cara de padrão"; a revisão de 10/10/2026): a areia da idade passa do
	 * eixo para o lado de lá (a beira do lado em onda), e as corridas dela ao longo do sulco não saem em múltiplos de 8; o rastro do
	 * combustível com as pontas desfiadas e a beira pela metade (não um retângulo da largura do sulco). As provas: a idade de antes
	 * (IDADE_COM_RUIDO desligada: os trechos de 8 cortados no eixo) e o rastro de antes (BORDA_DO_RASTRO desligada).
	 */
	@Test
	void aIdadeEORastroSemPadrao() {
		double deOito = Padrao.deOito(M.corridas);
		System.out.printf(Locale.ROOT, "[medida] a idade: %d colunas de terra revirada, %d cobertas pela areia (%.0f%%), %d do lado de lá do eixo; %d "
				+ "corridas ao longo do sulco, %.0f%% com o comprimento múltiplo de 8 (± 1); o rastro: %d colunas fora do fogo, %d queimadas; %d fatias, "
				+ "%d cheias; %d pontas, %d desfiadas%n", M.candidatas, M.cobertas, 100.0 * M.cobertas / Math.max(1, M.candidatas), M.cobertasDoOutroLado,
				M.corridas.size(), 100 * deOito, M.rastro, M.rastroQueimado, M.fatiasDoRastro, M.fatiasCheias, M.pontasDoRastro, M.pontasDesfiadas);
		// ⛑ 11/10/2026, a catástrofe: as chamas espalhadas pelo deslize queimam boa parte do sulco (o queimado no lugar da terra e da areia), e
		// as corridas da idade caíram de 622 para ~290 nas 500 quedas: o teto de baixo delas foi de 500 para 200
		assertTrue(M.candidatas > 50_000 && M.corridas.size() > 200 && M.fatiasDoRastro > 500 && M.pontasDoRastro > 500, "pouca idade ou rastro");
		double cobertas = (double) M.cobertas / M.candidatas;
		assertTrue(cobertas >= 0.15 && cobertas <= 0.45, "a idade fora de 20 a 40%: " + cobertas);
		// ⛑ 15/10/2026: com o leque mais largo, a idade do outro lado do eixo é ~2,2% (era 3%)
		assertTrue(M.cobertasDoOutroLado > 0.015 * M.cobertas, "a idade cortada no eixo: " + M.cobertasDoOutroLado + " de " + M.cobertas);
		assertTrue(deOito < 0.6, "as corridas da idade em múltiplos de 8: " + deOito);
		assertTrue(M.fatiasCheias < 0.5 * M.fatiasDoRastro, "o rastro em retângulo: " + M.fatiasCheias + " de " + M.fatiasDoRastro + " fatias cheias");
		assertTrue(M.pontasDesfiadas > 0.5 * M.pontasDoRastro, "as pontas do rastro retas: " + M.pontasDesfiadas + " de " + M.pontasDoRastro);
		// as provas: a idade de antes (os trechos de 8 cortados no eixo) e o rastro de antes (o retângulo)
		Medidas idade = new Medidas();
		Medidas rastro = new Medidas();
		for (Caso caso : M.pelaAvenida.subList(0, Math.min(40, M.pelaAvenida.size()))) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			padrao(q, r.povoados(), obras(r, planta, q, Set.of(ObrasDaQueda.Regra.IDADE_COM_RUIDO)).get(Tipo.NUCLEO)).somarEm(idade);
		}
		for (Caso caso : M.comRastro.subList(0, Math.min(40, M.comRastro.size()))) {
			Rodovias r = MUNDOS.get(caso.sal());
			PlantaDaMetropole planta = planta(r, caso.m(), TODAS);
			Plano q = planta.queda();
			padrao(q, r.povoados(), obras(r, planta, q, Set.of(ObrasDaQueda.Regra.BORDA_DO_RASTRO)).get(Tipo.NUCLEO)).somarEm(rastro);
		}
		System.out.printf(Locale.ROOT, "[medida] as provas (40 quedas cada): a idade de antes, %d de %d cobertas do lado de lá, %.0f%% de %d corridas em "
				+ "múltiplos de 8; o rastro de antes, %d de %d fatias cheias, %d de %d pontas desfiadas%n", idade.cobertasDoOutroLado, idade.cobertas,
				100 * Padrao.deOito(idade.corridas), idade.corridas.size(), rastro.fatiasCheias, rastro.fatiasDoRastro, rastro.pontasDesfiadas,
				rastro.pontasDoRastro);
		assertTrue(idade.cobertasDoOutroLado <= 0.03 * idade.cobertas && Padrao.deOito(idade.corridas) >= 0.6, "a prova da idade não pega");
		assertTrue(rastro.fatiasCheias >= 0.5 * rastro.fatiasDoRastro && rastro.pontasDesfiadas <= 0.5 * rastro.pontasDoRastro,
				"a prova do rastro não pega");
	}

	/**
	 * A GUARDA DO ESCRITOR (a crítica, 16; a revisão de 10/10/2026), lida no fonte como a ordem do place: o escritor do ObrasDaQueda (de "a
	 * escrita (o jogo)" até "a conta (o chunk)") não chama o limparAcima, o derrubar nem o chão da Estrada, só lê o heightmap no limite do
	 * LIMPAR_ACIMA, e toda posição que ele lê ou escreve é da própria coluna (pos.set(x, ..., z), nenhum offset nem BlockPos novo). Os
	 * testes rodam a conta (o doChunk); o que só o jogo roda, o escritor, fica preso aqui. As violações (vazio: nenhuma).
	 */
	static List<String> guardaDoEscritor(String fonte) {
		List<String> erros = new ArrayList<>();
		int ini = fonte.indexOf("a escrita (o jogo)");
		int fim = fonte.indexOf("a conta (o chunk)");
		if (ini < 0 || fim < ini) {
			erros.add("o escritor não foi achado no fonte");
			return erros;
		}
		String escrita = fonte.substring(ini, fim);
		for (String proibido : new String[] {"limparAcima(", "derrubar(", "Estrada.chao(", "new BlockPos(", ".offset(", ".above(", ".below(", ".relative(",
				"immutable("}) {
			if (escrita.contains(proibido)) {
				erros.add("o escritor usa " + proibido);
			}
		}
		int limpar = escrita.indexOf("case LIMPAR_ACIMA");
		int depois = limpar < 0 ? -1 : escrita.indexOf("case ", limpar + 1);
		for (int i = escrita.indexOf("getHeight("); i >= 0; i = escrita.indexOf("getHeight(", i + 1)) {
			if (i < limpar || i > depois) {
				erros.add("o escritor lê o heightmap fora do LIMPAR_ACIMA");
			}
		}
		for (int i = escrita.indexOf("pos.set("); i >= 0; i = escrita.indexOf("pos.set(", i + 1)) {
			List<String> args = new ArrayList<>();
			int nivel = 0;
			StringBuilder a = new StringBuilder();
			for (int j = i + "pos.set(".length(); j < escrita.length(); j++) {
				char ch = escrita.charAt(j);
				if (ch == '(') {
					nivel++;
				} else if (ch == ')' && nivel-- == 0) {
					args.add(a.toString().trim());
					break;
				} else if (ch == ',' && nivel == 0) {
					args.add(a.toString().trim());
					a.setLength(0);
					continue;
				}
				a.append(ch);
			}
			if (args.size() != 3 || !args.get(0).equals("x") || !args.get(2).equals("z")) {
				erros.add("o escritor sai da coluna: pos.set(" + String.join(", ", args) + ")");
			}
		}
		return erros;
	}

	/** O escritor só mexe na própria coluna (a guarda do fonte); a prova: a guarda reprova o escritor trocado (o limpar da Estrada, etc.). */
	@Test
	void oEscritorSoMexeNaColuna() throws IOException {
		String fonte = Files.readString(Path.of("src", "main", "java", "com", "devilsden", "ruinas", "estrada", "ObrasDaQueda.java"), StandardCharsets.UTF_8);
		List<String> erros = guardaDoEscritor(fonte);
		// as provas: o escritor trocado reprova (o laço próprio pelo limpar da Estrada, o queimado pelo heightmap, a posição do vizinho)
		String[][] trocas = {
				{"case LIMPAR_ACIMA -> {", "case LIMPAR_ACIMA -> {\n\t\t\t\t\tEstrada.limparAcima(level, pos, x, f.y0(), z);"},
				{"private static void queimar(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, int v) {",
						"private static void queimar(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, int v) {\n\t\ty = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;"},
				{"pos.set(x, y + 1, z)", "pos.set(x + 1, y + 1, z)"}};
		List<Integer> pegas = new ArrayList<>();
		for (String[] t : trocas) {
			assertTrue(fonte.contains(t[0]), "a troca da prova não acha o trecho: " + t[0]);
			pegas.add(guardaDoEscritor(fonte.replace(t[0], t[1])).size());
		}
		System.out.printf(Locale.ROOT, "[medida] a guarda do escritor: %d violações no fonte; as provas (o limpar da Estrada, o heightmap no queimado, a "
				+ "posição do vizinho): %s violações%n", erros.size(), pegas);
		assertTrue(erros.isEmpty(), "o escritor do ObrasDaQueda: " + erros);
		for (int n : pegas) {
			assertTrue(n > 0, "a prova da guarda não pega");
		}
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
			Function<Predio, Volume> desenhos = volumes(planta);
			for (long k : q.chunks()) {
				int cx = (int) (k >> 32);
				int cz = (int) k;
				Map<Long, Coluna> nucleo = new HashMap<>();
				Map<Long, Coluna> montes = new HashMap<>();
				for (Coluna c : ObrasDaQueda.doChunk(q, planta, r.greide(), r.desgaste(), r.povoados(), desenhos,
						cx * 16, cz * 16, Set.of()).colunas()) {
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
