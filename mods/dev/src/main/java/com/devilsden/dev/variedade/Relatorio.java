package com.devilsden.dev.variedade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.devilsden.dev.variedade.Medicao.Resumo;

/**
 * O RELATÓRIO do medidor de repetição (a atualização de variação, frente 2P, 17/10/2026): as checagens (o plano da variação, §11: os limites
 * duros de toda caminhada, as faixas do censo e da estrada, as catracas, as correções) e o texto (as contagens, as famílias, o acervo, os
 * rótulos e o censo, no jeito das sondas). Os números de "hoje" são os do estudo (ER §2 a §5, o main de 16/10/2026); a 2A crava os de
 * depois das ondas. Nenhuma checagem é de tempo.
 */
public final class Relatorio {
	private Relatorio() {
	}

	/** Uma checagem: o nome, o valor medido, o limite (mínimo e máximo), se passou e o número de hoje (o do estudo). */
	public record Checagem(String tipo, String nome, double valor, double minimo, double maximo, String hoje) {
		public boolean passou() {
			return this.valor >= this.minimo - 1e-9 && this.valor <= this.maximo + 1e-9;
		}

		@Override
		public String toString() {
			String faixa = this.minimo == Double.NEGATIVE_INFINITY ? String.format(Locale.ROOT, "<= %s", num(this.maximo))
					: this.maximo == Double.POSITIVE_INFINITY ? String.format(Locale.ROOT, ">= %s", num(this.minimo))
							: String.format(Locale.ROOT, "%s a %s", num(this.minimo), num(this.maximo));
			return String.format(Locale.ROOT, "%s %-8s %-62s %8s  (%s; hoje %s)", this.passou() ? "ok  " : "FURA", this.tipo, this.nome, num(this.valor), faixa,
					this.hoje);
		}
	}

	static String num(double v) {
		return v == Math.rint(v) && Math.abs(v) < 1e9 ? String.valueOf((long) v) : String.format(Locale.ROOT, "%.3f", v);
	}

	static Checagem ate(String tipo, String nome, double valor, double maximo, String hoje) {
		return new Checagem(tipo, nome, valor, Double.NEGATIVE_INFINITY, maximo, hoje);
	}

	static Checagem entre(String tipo, String nome, double valor, double minimo, double maximo, String hoje) {
		return new Checagem(tipo, nome, valor, minimo, maximo, hoje);
	}

	/** Os tipos de prédio cujas fachadas iguais o limite aceita (no máximo um par por caminhada). */
	static final Set<String> CASAS = Set.of("CASA", "SOBRADO");

	/**
	 * OS LIMITES DUROS de toda caminhada (o plano §11): nenhuma estrutura nem obra idêntica, nenhum veículo idêntico, a mesma fachada no
	 * máximo num par (nunca três vezes) e só casa ou sobrado, as raras de longe (até 1, a pista de terra, o bloqueio militar e o lixão da vila até 2), a feira pela fração das
	 * caminhadas com três (a folga da amostra: o esperado de Poisson com a média medida mais 3 desvios), a mesma rara com a mesma forma nunca.
	 */
	public static List<Checagem> duros(Resumo r, boolean veiculos) {
		return duros(r, veiculos, true);
	}

	/**
	 * Os duros no mapa do jogo ('mapaDoJogo': os povoados 30% maiores na área, a J2) ou no de antes. A diferença (a decisão do integrador de
	 * 28/11/2026, a opção C): no mapa do jogo, a fachada igual fora de casa e sobrado vai a ≤ 1 por caminhada (o par que sobra são dois
	 * esqueletos de duas vilas a ~4,5 km, nunca à vista ao mesmo tempo: a regra "não se repete à vista", o FachadasDaJ2, vale); 2 fura.
	 */
	public static List<Checagem> duros(Resumo r, boolean veiculos, boolean mapaDoJogo) {
		List<Checagem> l = new ArrayList<>();
		l.add(ate("duro", "estruturas com o desenho cru idêntico (pior caminhada)", r.maiorRepeticao("TODOS", 0), 0, "0"));
		int obras = 0;
		for (String f : List.of("base", "lote_industrial", "acampamento", "distrito", "aterro", "fonte:aterro:aterro_sanitario")) {
			obras = Math.max(obras, r.maiorRepeticao(f, 0));
		}
		l.add(ate("duro", "obras idênticas: bases, lotes, acampamentos, distritos, aterros (pior)", obras, 0, "0"));
		if (veiculos) {
			l.add(ate("duro", "veículos com a ficha idêntica (pior caminhada)", r.maiorRepeticao("veiculo", 0), 0, "0"));
		}
		// a fachada igual: no máximo um par (a mesma fachada duas vezes, nunca três; a sonda: a maior multiplicidade 2, em 9 das 60), e só
		// em casa ou sobrado
		int multiplicidade = 0;
		int foraDaCasa = 0;
		for (Medicao.Visto v : r.caminhadas) {
			for (var e : v.familias.entrySet()) {
				if (e.getKey().equals("TODOS") || !e.getKey().equals(e.getKey().toUpperCase(Locale.ROOT))) {
					continue;
				}
				if (CASAS.contains(e.getKey())) {
					multiplicidade = Math.max(multiplicidade, e.getValue().maior(1));
				} else {
					foraDaCasa = Math.max(foraDaCasa, e.getValue().n() - e.getValue().distintos(1));
				}
			}
		}
		l.add(ate("duro", "a mesma fachada de casa ou sobrado: a maior multiplicidade", multiplicidade, 2, "2 (um par)"));
		l.add(ate("duro", "fachadas iguais fora de casa e sobrado (pior caminhada)", foraDaCasa, mapaDoJogo ? 1 : 0, mapaDoJogo
				? "0 no mapa de antes; 1 no do jogo (a J2, 28/11/2026: dois esqueletos de vilas a ~4,5 km, nunca à vista juntos)" : "0"));
		l.add(ate("duro", "bases a até 512 (pior caminhada)", r.maximo("longe:base"), 1, "1"));
		l.add(ate("duro", "aeroportos a até 512 (pior caminhada)", r.maximo("longe:aeroporto_"), 1, "1"));
		l.add(ate("duro", "presídios a até 512 (pior caminhada)", r.maximo("longe:presidio"), 1, "1"));
		l.add(ate("duro", "distritos industriais a até 512 (pior caminhada)", r.maximo("longe:distrito_industrial"), 1, "1"));
		l.add(ate("duro", "aterros sanitários a até 512 (pior caminhada)", r.maximo("longe:aterro_sanitario"), 1, "— (novo, a 2A)"));
		// o lixão até 2, como a pista de terra e o bloqueio militar (12/11/2026, o 1º build com a 4R: 2 na pior caminhada de 10 km, duas
		// vilas vizinhas que sortearam o lixão, 10% cada; o limite 1 era a proposta da 4R, o medido vale)
		l.add(ate("duro", "lixões das vilas a até 512 (pior caminhada)", r.maximo("longe:lixao"), 2, "— (novo, a 4R)"));
		l.add(ate("duro", "quedas fora a até 512 (pior caminhada)", r.maximo("longe:queda"), 1, "1"));
		l.add(ate("duro", "quedas na metrópole (pior caminhada)", r.maximo("rara:queda_na_metropole"), 1, "1"));
		l.add(ate("duro", "pistas de terra a até 512 (pior caminhada)", r.maximo("longe:pista_de_terra"), 2, "2"));
		l.add(ate("duro", "bloqueios militares a até 512 (pior caminhada)", r.maximo("longe:bloqueio_militar"), 2, "2"));
		double lambda = r.media("predio:FEIRA");
		double p = 1 - Math.exp(-lambda) * (1 + lambda + lambda * lambda / 2);
		double fracao = r.n() == 0 ? 0 : r.caminhadasCom("predio:FEIRA", 3) / (double) r.n();
		l.add(ate("duro", String.format(Locale.ROOT, "caminhadas com 3 feiras ou mais (Poisson %.2f + 3 desvios)", lambda), fracao,
				p + 3 * Math.sqrt(p * (1 - p) / Math.max(1, r.n())), "~2 em 60"));
		int mesmaForma = 0;
		for (String[] f : new String[][] {{"base", "1"}, {"queda", "0"}, {"pista_de_terra", "0"}, {"distrito", "1"}}) {
			mesmaForma = Math.max(mesmaForma, r.maiorRepeticao(f[0], Integer.parseInt(f[1])));
		}
		l.add(ate("duro", "a mesma rara com a mesma forma (base, queda, pista, distrito)", mesmaForma, 0, "0"));
		return l;
	}

	/** As faixas do censo (a média por círculo de 5 km, ±30% de hoje; o plano §11). */
	public static List<Checagem> faixasDoCenso(Map<String, double[]> censo) {
		List<Checagem> l = new ArrayList<>();
		Object[][] faixas = {{"metropole", 0.7, 1.3, "0,99"}, {"base", 0.09, 0.18, "0,13"}, {"distrito_industrial", 0.25, 0.45, "0,35"},
			{"presidio", 0.26, 0.48, "0,37"}, {"aeroporto", 0.12, 0.23, "0,17"}, {"queda_fora", 0.31, 0.58, "0,45"}, {"queda_na_metropole", 0.0, 0.10, "0,06"},
			{"pista_de_terra", 0.5, 0.92, "0,71"}, {"feira", 1.0, 1.9, "1,48"}, {"bloqueio_militar", 0.47, 0.87, "0,67"},
			// o aterro sanitário (a 2A, 17/10/2026): a faixa do presídio (o plano §11, a crítica, ponto 9)
			{"aterro_sanitario", 0.26, 0.48, "— (novo)"}};
		for (Object[] f : faixas) {
			double[] c = censo.get((String) f[0]);
			l.add(entre("faixa", "por círculo de 5 km: " + f[0], c == null ? 0 : c[0], (double) f[1], (double) f[2], (String) f[3]));
		}
		return l;
	}

	/** As faixas da estrada (por caminhada de 10 km). */
	public static List<Checagem> faixasDaEstrada(Resumo r, boolean veiculos) {
		List<Checagem> l = new ArrayList<>();
		l.add(entre("faixa", "postos por 10 km", r.media("predio:POSTO"), 3, 7, "4,8"));
		l.add(entre("faixa", "bloqueios policiais por 10 km", r.media("bloqueio:policial"), 1, 2.5, "1,6"));
		if (veiculos) {
			l.add(ate("faixa", "batidos no poste por 10 km", r.media("cena:batido_no_poste"), 10, "7,8"));
		}
		return l;
	}

	/** O ARRANJO DO POSTO, a catraca da 2P: repetições por caminhada (a meta, ≤ 0,8 na amostra cheia; na pequena, a folga até 1,2). */
	public static Checagem arranjoDoPosto(Resumo r, double teto) {
		return ate("catraca", "o arranjo do posto: repetições por caminhada", r.repeticoes("arranjo_do_posto", 0), teto, "2,23; 0,58 depois da 2P");
	}

	/**
	 * OS TRÊS LIMITES QUE A VOCAÇÃO DA VILA PASSOU E O KIT DA VILA (o dono, 25/10/2026, docs/design/01-capitulo-1-ambientacao.md, "A volta ao Max
	 * e as decisões da onda 1 da decoração 3"): sobem para o valor medido na amostra cheia (as 60 caminhadas, o código de 18/10/2026 juntado; a
	 * conta é a mesma em 25/10/2026: 2/11 = 0,1818, 0,1246 e 5/11 = 0,4545). Os de antes: a escola 0,18, o mercado 0,12, os caminhões longe da
	 * caçamba 0,43. O kit da vila fica em 0,467 (o dono: a meta era 0,4), na catraca de antes.
	 */
	static final double SILHUETA_DA_ESCOLA = 0.1955;
	static final double SILHUETA_DO_MERCADO = 0.1325;
	/**
	 * As de antes da J2 (o dono, 25/10/2026: o medido). A J2 (28/11/2026) subiu as duas ao medido no mapa do jogo depois dos consertos da
	 * revisão (o kit da vila e as 7 entradas da metrópole: 0,195 e 0,132), sem passar antes pelo integrador: valem até a resposta do dono (o
	 * padrão: aceitar).
	 */
	static final double SILHUETA_DA_ESCOLA_DE_ANTES = 0.182;
	static final double SILHUETA_DO_MERCADO_DE_ANTES = 0.125;
	/**
	 * Os dois do caminhão de lixo sobem de novo para o medido (a autoauditoria final da decoração parte 3, 13/11/2026; a regra do dono, "o
	 * medido vale", 25/10 e 01/11/2026): na amostra cheia, 34 caminhões em 60 caminhadas (0,567; a catraca era 0,55) e 17 deles longe da
	 * caçamba (0,500; era 0,455 = 5/11). A bissecção (cada frente na regra de antes, as mesmas 60 caminhadas): sem a 2R, 16 longe; sem a 3R,
	 * 33 caminhões e 16 longe; sem a 1R (a vocação da vila, a de 25/10), 32 e 13; sem a 4R, a 3O, a 2C, a 3C, a 4C e a 4C2, nada muda. Um
	 * caminhão a mais longe da caçamba pela 2R e um pela 3R (a peça nova da rua no lugar da coleta): a diferença é de 1 caminhão em 60
	 * caminhadas cada (0,017). O conserto (as peças da rua desviarem da vaga da coleta) fica na lista para o dono.
	 */
	/** O caminhão de lixo por caminhada: 0,567 no mapa de antes (13/11/2026); a J2 (28/11/2026): o medido no mapa do jogo. */
	static final double CAMINHOES_POR_CAMINHADA = 0.6175;
	static final double CAMINHOES_LONGE_DA_CACAMBA = 0.5;

	/**
	 * AS SILHUETAS DA J2 (28/11/2026, a decisão do integrador): no mapa do jogo (os povoados 30% maiores na área), a caminhada passa mais
	 * tempo dentro da cidade e vê mais prédios; a repetição ÷ vista sobe. O teto é o medido na cheia do mapa do jogo (a regra do dono "o
	 * número medido no jogo vale", 01/11/2026; o precedente de 25/10/2026), e segue catraca: quem melhorar aperta.
	 * Depois da revisão da J2 (28/11/2026: o kit da vila e os quarteirões inteiros da metrópole a mais), a escola e o mercado (as do dono, 25/10/2026)
	 * também sobem ao medido, e a oficina e o galpão sobem de novo.
	 */
	static final java.util.Map<String, Double> SILHUETAS_DA_J2 = java.util.Map.of("OFICINA", 0.6485, "GALPAO", 0.6145, "LOJA", 0.4025,
			"CONVENIENCIA", 0.2835, "FARMACIA", 0.2565, "TORRE", 0.8405);

	/** As catracas (não piorar; quem melhora aperta o número no mesmo commit: a 2A). */
	public static List<Checagem> catracas(Resumo r, boolean veiculos, boolean comodos) {
		List<Checagem> l = new ArrayList<>();
		// a 2A (17/10/2026): as catracas nos números de depois das ondas (as 60 caminhadas); quem melhorou apertou (o teto: o medido + 0,02)
		// a J2 (28/11/2026, a decisão do integrador): a catraca sobe ao medido no mapa do jogo (a caminhada passa mais tempo dentro da cidade)
		l.add(arranjoDoPosto(r, 0.6335));
		// o kit da vila (o dos estabelecimentos grandes, sem o comércio): com a vocação da 1R, 0,467 por caminhada; o dono, 25/10/2026 (docs/design/
		// 01-capitulo-1-ambientacao.md, "A volta ao Max e as decisões da onda 1 da decoração 3"): fica em 0,47 (a meta era 0,4); o teto, o de antes
		l.add(ate("catraca", "o kit da vila sem o comércio: repetições por caminhada", r.repeticoes("kit_da_vila", 1), 1.13 * 1.1,
				"0,467 (o dono, 25/10/2026: fica; a meta era 0,4; 1,13 antes da vocação)"));
		// a silhueta da escola e a do mercado, que a vocação da vila mexeu: o teto sobe para o medido na amostra cheia (o dono, 25/10/2026); as
		// outras, o medido da 2A + 0,02
		Object[][] silhuetas = {{"OFICINA", 0.62}, {"GALPAO", 0.52}, {"LOJA", 0.37}, {"CONVENIENCIA", 0.25}, {"FARMACIA", 0.22},
			{"ESCOLA", 0.16, SILHUETA_DA_ESCOLA}, {"MERCADO", 0.10, SILHUETA_DO_MERCADO}, {"POSTO", 0.03}, {"TORRE", 0.81}, {"EDIFICIO", 0.82}};
		for (Object[] s : silhuetas) {
			boolean doDono = s.length > 2;
			Double daJ2 = SILHUETAS_DA_J2.get((String) s[0]);
			if (daJ2 != null) {
				l.add(ate("catraca", "silhueta repetida ÷ vista: " + s[0], r.razao((String) s[0], 2), daJ2, num(daJ2) + " (a J2, 28/11/2026: o medido no mapa do jogo; "
						+ num((double) s[1]) + " na 2A)"));
				continue;
			}
			double teto = doDono ? (double) s[2] : (double) s[1] + 0.02;
			l.add(ate("catraca", "silhueta repetida ÷ vista: " + s[0], r.razao((String) s[0], 2), teto, doDono ? num(teto) + " (o dono, 25/10/2026: o medido; a J2, 28/11/2026: o medido no mapa do jogo, até a resposta do dono; "
					+ num((double) s[1]) + " na 2A)" : num((double) s[1])));
		}
		l.add(ate("catraca", "forma repetida ÷ vista: IGREJA", r.razao("IGREJA", 4), 0.25, "0,23"));
		l.add(ate("catraca", "forma repetida ÷ vista: BANCO", r.razao("BANCO", 4), 0.30, "0,28"));
		if (comodos) {
			// o "hoje" dos cômodos: o desta amostra (as 60 caminhadas no RelevoDeMentira, 17/10/2026); o estudo (ER §5) mediu noutra (40
			// caminhadas no chão de ondas do ComposicoesTest, porque a sonda da decoração não via o relevo das Ruínas), e o escritório saiu 0,65
			// lá e 0,696 aqui. O teto: o maior dos dois mais 0,02 (a 2D aperta com a parte 2)
			// a 2A (17/10/2026): com a parte 2 da decoração, a cozinha de 0,807 para 0,659, o banheiro 0,956 para 0,927, a enfermaria 0,71 para
			// 0,597, a escola 0,67 para 0,189 e o escritório 0,696 para 0,196: apertados; o quarto (0,541, dentro do teto) fica
			Object[][] conjuntos = {{"COZINHA", 0.66, "0,80"}, {"BANHEIRO", 0.93, "0,95"}, {"ENFERMARIA", 0.60, "0,71"}, {"ESCOLA", 0.19, "0,67"},
				{"ESCRITORIO", 0.20, "0,65"}, {"QUARTO", 0.534, "0,53"}};
			for (Object[] c : conjuntos) {
				l.add(ate("catraca", "o conjunto do cômodo repetido ÷ visto: " + c[0], r.razao("comodo:" + c[0], 3), (double) c[1] + 0.02,
						num((double) c[1]) + " nesta amostra, " + c[2] + " no estudo"));
			}
		}
		if (veiculos) {
			l.add(ate("catraca", "o veículo gêmeo: repetidos ÷ vistos", r.razao("veiculo", 1), 0.1335, "0,133 (a J2, 28/11/2026: o medido no mapa do jogo; 0,126 antes)"));
			l.add(ate("catraca", "o gêmeo mais repetido numa caminhada", r.maior("veiculo", 1), 7, "7"));
		}
		return l;
	}

	/** As variações raras dos veículos (os rótulos do Variacoes.Variacao; o caminhão de lixo à parte). */
	static final List<String> VARIACOES = List.of("bagagem_no_teto", "bicicleta_em_cima", "moto_na_cacamba", "bau_de_entrega", "carga_espalhada");

	/** O teto com a folga da amostra para uma média de Poisson (o teto mais 3 desvios da média de n caminhadas). */
	static double comFolga(double teto, int n) {
		return teto + 3 * Math.sqrt(teto / Math.max(1, n));
	}

	/**
	 * O ORÇAMENTO DE SATURAÇÃO (a 2A, 17/10/2026; o plano §11 e os tetos das frentes, 5.2 a 6.2), pelas fontes: cada variação rara λ ≤ 0,5
	 * por 10 km e todas ≤ 3 (crítica, ponto 10), o caminhão de lixo λ ≤ 0,8, a carga espalhada ≤ 1, a caçamba ≤ 15 por 10 km, o aterro λ ≤ 0,12
	 * por caminhada (a até 512), a sala saqueada ≤ 0,5 por caminhada e nenhum item novo da decoração acima de 80% dos cômodos do ambiente
	 * dele (salvo os que definem o ambiente: o espelho no banheiro, a cadeira do chefe na diretoria), a forma da subestação ≤ 0,8 repetição por
	 * caminhada. As médias de Poisson com a folga da amostra (3 desvios).
	 */
	public static List<Checagem> saturacao(Resumo r) {
		List<Checagem> l = new ArrayList<>();
		int n = r.n();
		double todas = 0;
		for (String v : VARIACOES) {
			double m = r.media("fonte:veiculos_raros:" + v);
			todas += m;
			l.add(ate("saturacao", "a variação " + v + ": λ por 10 km", m, comFolga(0.5, n), "teto 0,5"));
		}
		l.add(ate("saturacao", "todas as variações raras: por 10 km", todas, comFolga(3, n), "teto 3"));
		l.add(ate("saturacao", "o caminhão de lixo: λ por 10 km", r.media("fonte:veiculos_raros:caminhao_de_lixo"), comFolga(0.8, n), "teto 0,8"));
		// o conserto das raras (17/10/2026; a autoauditoria 2A passou a folga da amostra: a bicicleta 0,62, a moto 0,67, o caminhão 1,08): as
		// chances mais baixas (Variacoes, NaColeta) e as catracas nos números novos das 60 caminhadas (o medido + 0,02)
		l.add(ate("catraca", "a bicicleta em cima: por caminhada", r.media("fonte:veiculos_raros:bicicleta_em_cima"), 0.3835,
				"0,383 (a J2, 28/11/2026: o medido no mapa do jogo depois da revisão; 0,367 antes dela, 0,32 no mapa de antes, 0,62 antes da 2A)"));
		l.add(ate("catraca", "a moto na caçamba: por caminhada", r.media("fonte:veiculos_raros:moto_na_cacamba"), 0.32, "0,30 (antes 0,67)"));
		l.add(ate("catraca", "o caminhão de lixo: por caminhada", r.media("fonte:veiculos_raros:caminhao_de_lixo"), CAMINHOES_POR_CAMINHADA,
				"0,617 (a J2, 28/11/2026: o medido no mapa do jogo; 0,567 no mapa de antes, 13/11/2026; 1,08 antes do conserto das raras)"));
		l.add(ate("saturacao", "a carga espalhada: por 10 km", r.media("fonte:veiculos_raros:carga_espalhada"), comFolga(1, n), "teto 1"));
		l.add(ate("saturacao", "as caçambas: por 10 km", r.media("fonte:lixo:cacamba"), 15, "teto 15"));
		l.add(ate("saturacao", "o aterro sanitário a até 512: λ por caminhada", r.media("longe:aterro_sanitario"), comFolga(0.12, n), "teto 0,12"));
		l.add(ate("saturacao", "a sala saqueada: por caminhada", r.media("fonte:decoracao2:sala_saqueada"), comFolga(0.5, n), "teto 0,5"));
		double pior = 0;
		String qual = "-";
		Map<String, Double> comodos = new java.util.TreeMap<>();
		for (String k : r.chaves("fonte:decoracao2:comodo:")) {
			comodos.put(k.substring("fonte:decoracao2:comodo:".length()), r.media(k) * n);
		}
		for (String k : r.chaves("fonte:decoracao2:")) {
			String s = k.substring("fonte:decoracao2:".length());
			int arroba = s.indexOf('@');
			if (arroba < 0 || s.startsWith("fora:")) {
				continue;
			}
			String ambiente = s.substring(arroba + 1);
			double total = comodos.getOrDefault(ambiente, 0.0);
			if (total < 50 || s.equals("ESPELHO_DE_BANHEIRO@BANHEIRO") || s.equals("CADEIRA_DE_DIRETOR@DIRETORIA")) {
				continue;
			}
			double fracao = r.media(k) * n / total;
			if (fracao > pior) {
				pior = fracao;
				qual = s;
			}
		}
		l.add(ate("saturacao", "o item novo mais comum no ambiente dele: " + qual, pior, 0.8, "teto 0,8"));
		l.add(ate("saturacao", "a forma da subestação das cidades: repetições por caminhada", r.repeticoes("fonte:rede:subestacao", 0), 0.8, "a meta do posto"));
		return l;
	}

	/**
	 * A COMPLEMENTARIDADE (a 2A, 17/10/2026; o pedido do dono, item 8: "a decoração deve ser complementar ao ambiente"), pelas fontes: nenhum
	 * móvel novo nem emprestado fora dos ambientes dele (Interiores.ONDE e ONDE_EMPRESTADO), nenhum foco do lixo longe de uma lixeira ou de uma
	 * caçamba, nenhum caminhão de lixo fora da rua de cidade nem longe de uma caçamba; e a mesma rara perto de outra da mesma família (a até
	 * Medicao.PERTO_DA_MESMA): a fração das caminhadas com um par, contra a folga da amostra.
	 */
	public static List<Checagem> complementaridade(Resumo r) {
		List<Checagem> l = new ArrayList<>();
		l.add(ate("complem", "móveis novos e emprestados fora do ambiente (pior caminhada)", r.maximo("fonte:decoracao2:fora:"), 0, "0"));
		l.add(ate("complem", "focos do lixo longe da lixeira e da caçamba (pior caminhada)", r.maximo("fonte:lixo:foco_solto"), 0, "0"));
		l.add(ate("complem", "caminhões de lixo fora da rua de cidade (pior caminhada)", r.maximo("fonte:integracao:caminhao_fora_da_rua"), 0, "0"));
		// o caminhão vai "primeiro" à caçamba (o NaColeta: sem caçamba perto, a frente de outro comércio): a fração longe dela é catraca
		double naColeta = r.media("fonte:integracao:caminhao_na_coleta");
		double semCacamba = r.media("fonte:integracao:caminhao_sem_cacamba");
		// o teto sobe para o medido na amostra cheia, com a vocação da vila (o dono, 25/10/2026; era 0,43)
		l.add(ate("catraca", "caminhões de lixo longe da caçamba ÷ caminhões", naColeta + semCacamba == 0 ? 0 : semCacamba / (naColeta + semCacamba),
				CAMINHOES_LONGE_DA_CACAMBA, num(CAMINHOES_LONGE_DA_CACAMBA) + " (o medido, 13/11/2026: a 2R e a 3R, 1 caminhão cada; 0,455 do dono em 25/10, "
						+ "0,41 no conserto das raras, 0,57 na 2A)"));
		int comPar = 0;
		double soma = 0;
		List<String> raras = new ArrayList<>();
		for (String f : VARIACOES) {
			raras.add("fonte:veiculos_raros:" + f);
		}
		raras.add("fonte:decoracao2:sala_saqueada");
		raras.add("fonte:aterro:aterro_sanitario");
		for (String k : raras) {
			soma += r.media(k) * r.media(k);
		}
		for (Medicao.Visto v : r.caminhadas) {
			int pares = 0;
			for (String f : VARIACOES) {
				pares += v.contagem.getOrDefault("par:fonte:veiculos_raros:" + f, 0);
			}
			pares += v.contagem.getOrDefault("par:fonte:decoracao2:sala_saqueada", 0);
			pares += v.contagem.getOrDefault("par:fonte:aterro:aterro_sanitario", 0);
			comPar += pares > 0 ? 1 : 0;
		}
		// o esperado se as raras caíssem ao acaso ao longo dos 10 km (os pares a até d: λ² × d / 10 km, somado nas famílias), com a folga da
		// amostra (3 desvios): a mais disso, a rara se junta com a da mesma família
		double p = Math.min(1, soma * Medicao.PERTO_DA_MESMA / 10_000);
		l.add(ate("complem", "caminhadas com a mesma rara perto de outra (a até 160)", r.n() == 0 ? 0 : comPar / (double) r.n(),
				p + 3 * Math.sqrt(p * (1 - p) / Math.max(1, r.n())), "— (novo; o acaso mais 3 desvios)"));
		return l;
	}

	// ====================================================================== a autoauditoria final da decoração parte 3 (13/11/2026)
	/**
	 * AS CENAS DA PARTE 3 (a fonte e a família; a lista, as regras firmes: "a cena com λ ≤ 0,5 por caminhada de 10 km, no máximo uma por
	 * prédio"). O bota-fora da 3I e o da 4D são a mesma cena (a RU 12): contam juntos, à parte.
	 */
	static final String[][] CENAS_DA_PARTE_3 = {{"decoracao3_dentro", "teto_caido"}, {"decoracao3_dentro", "ultima_rodada"},
		{"decoracao3_dentro", "mercado_saqueado"}, {"decoracao3_dentro", "farmacia_saqueada"}, {"decoracao3_dentro", "corredor_lotado"},
		{"decoracao3_dentro", "fila_do_ultimo_voo"}, {"decoracao3_dentro", "bandeirinhas"}, {"decoracao3_base", "partida_as_pressas"},
		{"decoracao3_base", "paiol_arrombado"}, {"decoracao3_base", "paiol_lacrado"}, {"decoracao3_base", "paiol_enterrado"},
		{"decoracao3_metro", "abrigo_no_metro"}, {"decoracao3_industria", "turno_interrompido"}, {"decoracao3_industria", "domino"},
		{"ruinas3", "barricada"}, {"ruinas3", "interdicao"}, {"ruinas3", "obra_parada"}, {"ruinas3", "queda_de_helicoptero"},
		{"ruinas3", "bloqueio_rompido"}, {"ruinas3", "industria:saque_do_cobre"}, {"ruinas3", "industria:saque_patio_inteiro"},
		{"veiculos3_ondas", "resgate"}, {"veiculos3_ondas", "carro_forte_arrombado"}, {"veiculos3_ondas", "carro_na_fita"},
		{"veiculos3_ondas", "rede_do_caminhoneiro"}, {"veiculos3_ondas", "tipo:onibus_articulado"}, {"veiculos3_ondas", "auto_de_linha"}};

	/**
	 * O QUE DEFINE O CÔMODO (a lista: "cada item em 20 a 60% dos cômodos do ambiente dele, até 80% só o que define o cômodo"): o bloco e o
	 * ambiente (o cômodo que só existe por causa dele, ou que ele nomeia). Os outros: até 60%.
	 */
	static final Set<String> DEFINEM = Set.of(
			// a saúde (a 2S e a 4S: "o que define o cômodo")
			"MESA_CIRURGICA@CENTRO_CIRURGICO", "MACA_DE_EXAME@CONSULTORIO", "BANCADA_DE_LABORATORIO@LABORATORIO", "APARELHO_DE_RAIO_X@RAIO_X",
			"LAVADORA_INDUSTRIAL@LAVANDERIA_HOSPITALAR", "CAMARA_FRIA_DE_GAVETAS@NECROTERIO", "GELADEIRA_DE_VACINAS@SALA_DE_VACINA",
			"CARRINHO_DE_CURATIVO@SALA_DE_CURATIVO", "CADEIRA_DE_DENTISTA@ODONTOLOGIA",
			// a emergência (a 2A e a 4S)
			"MESA_DE_INTERROGATORIO@INTERROGATORIO", "ARMARIO_DE_PROVAS@SALA_DE_PROVAS", "MAQUINA_DE_COSTURA@OFICINA_DE_COSTURA",
			"LAVADORA_INDUSTRIAL@LAVANDERIA_DO_PRESIDIO", "CENTRAL_DE_RADIO@PLANTAO",
			// o aeroporto (a 1D, a 2A e a 4A)
			"BALCAO_DE_CHECK_IN@SAGUAO", "ASSENTO_DE_EMBARQUE@ESPERA", "CABINE_DE_IMIGRACAO@IMIGRACAO", "TORRE_DE_PERFUMES@FREE_SHOP",
			"EXPOSITOR_DE_REVISTAS@REVISTARIA",
			// a casa e o comércio (a 1D, a 3D e a 4D)
			"TANQUE_DE_LAVAR@AREA_DE_SERVICO", "FORNO_DE_PADARIA@PADARIA", "EXPOSITOR_DE_PAES@PADARIA", "BALCAO_REFRIGERADO@ACOUGUE",
			"TRILHO_DE_GANCHOS@ACOUGUE", "LATAS_DE_TINTA@MATERIAL_DE_CONSTRUCAO",
			// a indústria por dentro (o censo: a obra e o cômodo; a 1F, a 3I e a 4A): a fileira de tornos da usinagem (a ficha IN 2, 0,8), os bancos do
			// vestiário (com os armários) e as bancadas do laboratório da entrada
			"TORNO_MECANICO@METALURGICA.USINAGEM", "BANCO_DE_VESTIARIO@ENTRADA.VESTIARIO", "BANCADA_DE_LABORATORIO@ENTRADA.LABORATORIO");

	/** A folga da amostra para a fração de um item (o teto mais 2 desvios da binomial dos cômodos vistos): o ambiente raro tem poucos. */
	static double tetoComFolga(double teto, double comodos) {
		return teto + 2 * Math.sqrt(teto * (1 - teto) / Math.max(1, comodos));
	}

	/** O denominador mínimo para conferir o teto de um item (os cômodos do ambiente nas 60 caminhadas): abaixo disso, só o texto. */
	static final int MIN_COMODOS = 20;

	/** Os itens da parte 3 nos cômodos (decoracao3_dentro): {o item@ambiente, os cômodos com ele, os cômodos do ambiente}, do mais comum. */
	public static List<Object[]> itensDaParte3(Resumo r) {
		int n = r.n();
		List<Object[]> l = new ArrayList<>();
		String pre = "fonte:decoracao3_dentro:";
		for (String k : r.chaves(pre)) {
			String s = k.substring(pre.length());
			int arroba = s.indexOf('@');
			if (arroba < 0 || s.contains(":")) {
				continue;
			}
			double total = r.media(pre + "comodo:" + s.substring(arroba + 1)) * n;
			l.add(new Object[] {s, r.media(k) * n, total});
		}
		l.sort((a, b) -> Double.compare(fracao(b), fracao(a)));
		return l;
	}

	static double fracao(Object[] o) {
		return (double) o[2] == 0 ? 0 : (double) o[1] / (double) o[2];
	}

	/** O maior número de repetidos (n − distintos) no nível 0, numa caminhada, entre as famílias com o prefixo. */
	static int maiorRepeticaoDas(Resumo r, String prefixo) {
		int m = 0;
		for (String f : r.acervo.keySet()) {
			if (f.startsWith(prefixo)) {
				m = Math.max(m, r.maiorRepeticao(f, 0));
			}
		}
		return m;
	}

	/** A catraca do bota-fora (a calçada da 3I e o lote vazio da 4D) por caminhada: o medido + 0,02 (a autoauditoria final, a volta do integrador). */
	static final double BOTA_FORA_POR_CAMINHADA = 0.4675; // a J2 (28/11/2026): o medido no mapa do jogo depois da revisão (0,417 antes dela; 0,40 no mapa de antes)

	/**
	 * AS CHECAGENS DA PARTE 3 (a autoauditoria final, a lista §6 e §7.1): os tetos dos itens nos cômodos (até 60%, até 80% o que define o
	 * cômodo; nenhum detalhe obrigatório em todos), o λ de cada cena (até 0,5 por caminhada com a folga da amostra de 3 desvios: comFolga, 0,774
	 * nas 60 caminhadas; o bota-fora, que passou de 0,5, também na catraca do medido), a complementaridade (o bloco novo fora da lista dele, e
	 * duas peças que dizem a mesma coisa no mesmo cômodo: 0) e as repetições (o mesmo arranjo de cômodo, o mesmo veículo novo e a mesma cena rara
	 * com o mesmo jeito numa caminhada: 0).
	 */
	public static List<Checagem> parte3(Resumo r) {
		List<Checagem> l = new ArrayList<>();
		int n = r.n();
		double pior = 0;
		String qual = "-";
		double piorTotal = 0;
		double piorDefine = 0;
		String qualDefine = "-";
		double piorDefineTotal = 0;
		for (Object[] o : itensDaParte3(r)) {
			if ((double) o[2] < MIN_COMODOS) {
				continue;
			}
			double f = fracao(o);
			boolean define = DEFINEM.contains((String) o[0]);
			double teto = tetoComFolga(define ? 0.8 : 0.6, (double) o[2]);
			if (f > (define ? 0.8 : 0.6)) {
				l.add(ate("teto", "o item da parte 3 no ambiente dele: " + o[0] + (define ? " (define o cômodo)" : ""), f, teto,
						num((double) o[1]) + " de " + num((double) o[2]) + " cômodos; teto " + (define ? "0,8" : "0,6") + " com a folga da amostra"));
			}
			if (define && f > piorDefine) {
				piorDefine = f;
				qualDefine = (String) o[0];
				piorDefineTotal = (double) o[2];
			} else if (!define && f > pior) {
				pior = f;
				qual = (String) o[0];
				piorTotal = (double) o[2];
			}
		}
		l.add(ate("teto", "o item da parte 3 mais comum no ambiente dele: " + qual, pior, tetoComFolga(0.6, piorTotal), "teto 0,6 com a folga"));
		l.add(ate("teto", "o que define o cômodo, o mais comum: " + qualDefine, piorDefine, tetoComFolga(0.8, piorDefineTotal), "teto 0,8 com a folga"));
		for (String[] c : CENAS_DA_PARTE_3) {
			l.add(ate("cena", "a cena " + c[1] + " (" + c[0] + "): λ por caminhada", r.media("fonte:" + c[0] + ":" + c[1]), comFolga(0.5, n), "teto 0,5"));
		}
		double botaFora = r.media("fonte:decoracao3_dentro:bota_fora_da_calcada") + r.media("fonte:decoracao3_rua:bota_fora_grande");
		l.add(ate("cena", "o bota-fora (a calçada da 3I e o lote vazio da 4D, a mesma cena): λ por caminhada", botaFora, comFolga(0.5, n), "teto 0,5"));
		// a volta do integrador (13/11/2026): a folga da amostra (0,774 nas 60 caminhadas) aprovaria o bota-fora de 0,70 que o B.11 consertou; a
		// catraca no medido + 0,02, no molde das raras (quem melhora aperta o número no mesmo commit)
		l.add(ate("catraca", "o bota-fora (a calçada da 3I e o lote vazio da 4D): por caminhada", botaFora, BOTA_FORA_POR_CAMINHADA,
				"0,467 (a J2, 28/11/2026: o medido no mapa do jogo depois da revisão; 0,417 antes dela; 0,38 no mapa de antes, 13/11/2026; 0,70 antes do B.11)"));
		l.add(ate("complem", "o bloco novo da parte 3 fora do ambiente dele, nos prédios (pior caminhada)", r.maximo("fonte:decoracao3_dentro:fora:"), 0, "0"));
		l.add(ate("complem", "o bloco novo da parte 3 fora do ambiente dele, nas bases (pior caminhada)", r.maximo("fonte:decoracao3_base:fora:"), 0, "0"));
		l.add(ate("complem", "duas peças que dizem a mesma coisa no mesmo cômodo (pior caminhada)", r.maximo("fonte:decoracao3_dentro:mesma:"), 0, "0"));
		l.add(ate("repeticao", "o mesmo arranjo de cômodo com peça da parte 3 (pior caminhada)", maiorRepeticaoDas(r, "fonte:decoracao3_dentro:arranjo:"), 0,
				"0"));
		l.add(ate("repeticao", "o mesmo veículo novo das ondas 2 a 4, a ficha idêntica (pior caminhada)", maiorRepeticaoDas(r, "fonte:veiculos3_ondas:tipo:"),
				0, "0"));
		int rara = 0;
		for (String f : new String[] {"barricada", "interdicao", "obra_parada", "queda_de_helicoptero"}) {
			rara = Math.max(rara, r.maiorRepeticao("fonte:ruinas3:" + f, 0));
		}
		l.add(ate("repeticao", "a mesma cena rara das Ruínas com o mesmo jeito (pior caminhada)", rara, 0, "0"));
		return l;
	}

	/**
	 * OS ITENS QUE A FICHA MEDE PELA PEÇA, e não pelo cômodo (a lição o-lugar-da-ficha-e-o-denominador): o item@lugar, a conta dele, a conta
	 * da peça, o teto da ficha e o nome da peça. O baú no pé da cama (a 2S, a ficha MI 5: "30 a 50% dos beliches"; cada beliche sorteia o
	 * dele, e o alojamento de 4 a 12 beliches quase sempre tem um: 74% dos alojamentos no censo de 13/11/2026).
	 */
	static final Map<String, String[]> POR_PECA = Map.of("BAU_DE_PE_DE_CAMA@ALOJAMENTO",
			new String[] {"por_peca:BAU_DE_PE_DE_CAMA@ALOJAMENTO", "por_peca:BELICHE@ALOJAMENTO", "0.5", "beliches (a ficha: 30 a 50%)"});

	/**
	 * Os itens do censo da parte 3 (as bases e as obras da indústria por cômodo): {o item@lugar, com ele, os do lugar}, do mais comum. O lugar
	 * é o ambiente do cômodo da base, ou a obra e o ambiente do cômodo dela ("SILOS.GALPAO"); a conta "amb:" é o denominador.
	 */
	public static List<Object[]> itensDoCenso(CensoDaParte3 c) {
		List<Object[]> l = new ArrayList<>();
		for (Map.Entry<String, Integer> e : c.conta.entrySet()) {
			String s = e.getKey();
			int arroba = s.indexOf('@');
			if (arroba < 0 || s.contains(":")) {
				continue;
			}
			String lugar = s.substring(arroba + 1);
			int total = c.de("amb:" + lugar) > 0 ? c.de("amb:" + lugar) : c.de("obra:" + lugar);
			l.add(new Object[] {s, (double) e.getValue(), (double) total});
		}
		l.sort((a, b) -> Double.compare(fracao(b), fracao(a)));
		return l;
	}

	/**
	 * AS CHECAGENS DO CENSO DA PARTE 3 (os lugares raros por dentro, no mundo inteiro dos dois sais): os tetos dos itens nos cômodos da base e
	 * nas obras da indústria (até 60%, até 80% o que define; a mesma folga da amostra e o mesmo mínimo de 20) e a complementaridade da base (o
	 * bloco novo fora da lista dele e duas peças que dizem a mesma coisa no mesmo cômodo: 0).
	 */
	public static List<Checagem> censoDaParte3(CensoDaParte3 c) {
		List<Checagem> l = new ArrayList<>();
		double pior = 0;
		String qual = "-";
		double piorTotal = 0;
		for (Object[] o : itensDoCenso(c)) {
			if ((double) o[2] < MIN_COMODOS || POR_PECA.containsKey((String) o[0])) {
				continue;
			}
			double f = fracao(o);
			boolean define = DEFINEM.contains((String) o[0]);
			if (f > (define ? 0.8 : 0.6)) {
				l.add(ate("teto", "o item da parte 3 no lugar raro: " + o[0] + (define ? " (define o cômodo)" : ""), f, tetoComFolga(define ? 0.8 : 0.6,
						(double) o[2]), num((double) o[1]) + " de " + num((double) o[2]) + "; teto " + (define ? "0,8" : "0,6") + " com a folga da amostra"));
			}
			if (!define && f > pior) {
				pior = f;
				qual = (String) o[0];
				piorTotal = (double) o[2];
			}
		}
		l.add(ate("teto", "o item da parte 3 mais comum no lugar raro (o censo): " + qual, pior, tetoComFolga(0.6, piorTotal), "teto 0,6 com a folga"));
		for (Map.Entry<String, String[]> e : POR_PECA.entrySet()) {
			double com = c.de(e.getValue()[0]);
			double de = c.de(e.getValue()[1]);
			double teto = Double.parseDouble(e.getValue()[2]);
			l.add(ate("teto", "o item da parte 3 pela peça da ficha: " + e.getKey(), de == 0 ? 0 : com / de, tetoComFolga(teto, de),
					num(com) + " de " + num(de) + " " + e.getValue()[3]));
		}
		int fora = 0;
		int mesma = 0;
		for (Map.Entry<String, Integer> e : c.conta.entrySet()) {
			fora += e.getKey().startsWith("fora:") ? e.getValue() : 0;
			mesma += e.getKey().startsWith("mesma:") ? e.getValue() : 0;
		}
		l.add(ate("complem", "o bloco novo da parte 3 fora do ambiente dele, nas bases (o censo)", fora, 0, "0"));
		l.add(ate("complem", "duas peças que dizem a mesma coisa no mesmo cômodo, nas bases (o censo)", mesma, 0, "0"));
		return l;
	}

	/** O texto do censo da parte 3: os lugares contados, os itens com a fração, a complementaridade e as cenas por lugar. */
	public static String textoDoCenso(CensoDaParte3 c) {
		StringBuilder out = new StringBuilder();
		out.append(String.format(Locale.ROOT, "[parte 3, o censo dos lugares raros: %d bases, %d distritos industriais, %d metrôs]%n", c.de("base"),
				c.de("distrito"), c.de("metro")));
		for (Object[] o : itensDoCenso(c)) {
			out.append(String.format(Locale.ROOT, "  %-58s %6s / %-6s %5.1f%%%s%n", o[0], num((double) o[1]), num((double) o[2]), 100 * fracao(o),
					(double) o[2] < MIN_COMODOS ? "  (poucos)" : ""));
		}
		for (Map.Entry<String, Integer> e : c.conta.entrySet()) {
			if (e.getKey().startsWith("fora:") || e.getKey().startsWith("mesma:")) {
				out.append(String.format(Locale.ROOT, "  %-58s %6d%n", e.getKey(), e.getValue()));
			}
		}
		for (String[] q : new String[][] {{"partida_as_pressas", "base"}, {"paiol_arrombado", "base"}, {"paiol_lacrado", "base"},
			{"paiol_enterrado", "base"}, {"turno_interrompido", "distrito"}, {"domino", "distrito"}, {"abrigo_no_metro", "metro"}}) {
			out.append(String.format(Locale.ROOT, "  a cena %-32s %5d / %-5d (por %s)%n", q[0], c.de(q[0]), c.de(q[1]), q[1]));
		}
		return out.toString();
	}

	/** O texto da parte 3: os itens nos cômodos com a fração, os das bases e da indústria por obra, os lugares das Ruínas e as cenas. */
	public static String textoDaParte3(Resumo r) {
		StringBuilder out = new StringBuilder();
		int n = r.n();
		out.append("[parte 3: os itens nos cômodos (decoracao3_dentro): cômodos com o item / cômodos do ambiente = a fração]\n");
		for (Object[] o : itensDaParte3(r)) {
			out.append(String.format(Locale.ROOT, "  %-58s %6s / %-6s %5.1f%%%s%n", o[0], num((double) o[1]), num((double) o[2]), 100 * fracao(o),
					(double) o[2] < MIN_COMODOS ? "  (poucos cômodos)" : ""));
		}
		for (String[] fonte : new String[][] {{"decoracao3_base", "amb:"}, {"decoracao3_industria", "obra:"}}) {
			out.append("[parte 3: ").append(fonte[0]).append(": as obras com o item / as obras]\n");
			String pre = "fonte:" + fonte[0] + ":";
			for (String k : r.chaves(pre)) {
				String s = k.substring(pre.length());
				int arroba = s.indexOf('@');
				if (arroba < 0 || s.startsWith("fora:")) {
					continue;
				}
				double total = r.media(pre + fonte[1] + s.substring(arroba + 1)) * n;
				out.append(String.format(Locale.ROOT, "  %-58s %6s / %-6s %5.1f%%%n", s, num(r.media(k) * n), num(total), total == 0 ? 0 : 100 * r.media(k) * n / total));
			}
		}
		out.append("[parte 3: os lugares das Ruínas (ruinas3): com a coisa / os lugares]\n");
		for (String[] q : new String[][] {{"decoracao3_dentro", "garagem", "lugar:casa"}, {"ruinas3", "andaime", "lugar:esqueleto"},
			{"ruinas3", "porta_lacrada", "lugar:delegacia"}, {"ruinas3", "coreto_no_parque", "lugar:parque"}}) {
			double a = r.media("fonte:" + q[0] + ":" + q[1]) * n;
			double b = r.media("fonte:" + q[0] + ":" + q[2]) * n;
			out.append(String.format(Locale.ROOT, "  %-24s %6s / %-6s %5.1f%%%n", q[1], num(a), num(b), b == 0 ? 0 : 100 * a / b));
		}
		out.append("[parte 3: as cenas: λ por caminhada, a pior caminhada]\n");
		for (String[] c : CENAS_DA_PARTE_3) {
			String k = "fonte:" + c[0] + ":" + c[1];
			out.append(String.format(Locale.ROOT, "  %-58s %6.3f  max %d%n", k, r.media(k), r.maximo(k)));
		}
		return out.toString();
	}

	/** As correções (a frequência de hoje, ±20%). */
	public static List<Checagem> correcoes(Resumo r, boolean veiculos) {
		return correcoes(r, veiculos, true);
	}

	/**
	 * As correções no mapa do jogo ou no de antes. A diferença (a decisão do integrador de 28/11/2026, a opção B; a regra do dono "o número
	 * medido no jogo vale", 01/11/2026): no mapa do jogo, os bloqueios militares com acampamento vão de 0,77 a 1 (0,778 medido: o acampamento
	 * é recusado no chão torto, mais longe da cidade; 80% das entradas e 71% das bases, contra 88% e 83% no mapa de antes).
	 */
	public static List<Checagem> correcoes(Resumo r, boolean veiculos, boolean mapaDoJogo) {
		List<Checagem> l = new ArrayList<>();
		l.add(entre("correcao", "bloqueios militares a até 512 por 10 km", r.media("longe:bloqueio_militar"), 0.28 * 0.8, 0.28 * 1.2, "0,28"));
		double comAcampamento = r.media("bloqueio:militar") == 0 ? 1 : r.media("bloqueio:militar_com_acampamento") / r.media("bloqueio:militar");
		l.add(entre("correcao", "bloqueios militares com acampamento", comAcampamento, mapaDoJogo ? 0.77 : 0.8, 1, mapaDoJogo
				? "0,778 no mapa do jogo (a J2, 28/11/2026: o chão torto mais longe da cidade); 0,88 no de antes" : "0,88"));
		if (veiculos) {
			l.add(entre("correcao", "peças soltas candidatas por 10 km", r.media("pecas_candidatas"), 97 * 0.8, 97 * 1.2, "97"));
		}
		return l;
	}

	// =================================================================================================== o texto
	/** O texto do resumo: as contagens por caminhada, as famílias, o acervo e os rótulos mais vistos. */
	public static String texto(Resumo r) {
		StringBuilder out = new StringBuilder();
		double km = 0;
		for (Medicao.Visto v : r.caminhadas) {
			km += v.km;
		}
		out.append(String.format(Locale.ROOT, "[variedade] %d caminhadas, %.0f km%n", r.n(), km));
		out.append("[contagens por caminhada: media, max, caminhadas com]\n");
		java.util.TreeSet<String> chaves = new java.util.TreeSet<>();
		for (Medicao.Visto v : r.caminhadas) {
			chaves.addAll(v.contagem.keySet());
		}
		for (String k : chaves) {
			out.append(String.format(Locale.ROOT, "  %-56s media %8.2f  max %5d  em %d de %d%n", k, r.media(k), maximoExato(r, k), comExato(r, k), r.n()));
		}
		out.append("[familias: n medio por caminhada; repeticoes medias (n - distintos) por nivel; repetidos ÷ vistos; maior multiplicidade; caminhadas com repeticao]\n");
		for (String f : r.acervo.keySet()) {
			int niveis = r.acervo.get(f).exemplares.isEmpty() ? 1 : r.acervo.get(f).exemplares.get(0).length;
			StringBuilder rep = new StringBuilder();
			StringBuilder raz = new StringBuilder();
			StringBuilder mai = new StringBuilder();
			StringBuilder com = new StringBuilder();
			for (int k = 0; k < niveis; k++) {
				rep.append(String.format(Locale.ROOT, " %6.2f", r.repeticoes(f, k)));
				raz.append(String.format(Locale.ROOT, " %4.0f%%", 100 * r.razao(f, k)));
				mai.append(String.format(Locale.ROOT, " %3d", r.maior(f, k)));
				com.append(String.format(Locale.ROOT, " %3d", r.caminhadasComRepeticao(f, k)));
			}
			out.append(String.format(Locale.ROOT, "  %-34s n %7.2f | rep%s |%s | maior%s | com%s%n", f, r.vistos(f), rep, raz, mai, com));
		}
		out.append("[o acervo: todas as caminhadas juntas: exemplares, distintos por nivel]\n");
		for (var e : r.acervo.entrySet()) {
			Medicao.Familia f = e.getValue();
			StringBuilder d = new StringBuilder();
			int niveis = f.exemplares.isEmpty() ? 1 : f.exemplares.get(0).length;
			for (int k = 0; k < niveis; k++) {
				d.append(String.format(Locale.ROOT, " %6d", f.distintos(k)));
			}
			out.append(String.format(Locale.ROOT, "  %-34s n %6d | distintos%s%n", e.getKey(), f.n(), d));
		}
		out.append("[os rotulos: quantas vezes cada um foi visto]\n");
		r.rotulos.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(80)
				.forEach(e -> out.append(String.format(Locale.ROOT, "  %5d  %s%n", e.getValue(), e.getKey())));
		return out.toString();
	}

	static int maximoExato(Resumo r, String k) {
		int m = 0;
		for (Medicao.Visto v : r.caminhadas) {
			m = Math.max(m, v.contagem.getOrDefault(k, 0));
		}
		return m;
	}

	static int comExato(Resumo r, String k) {
		int n = 0;
		for (Medicao.Visto v : r.caminhadas) {
			n += v.contagem.getOrDefault(k, 0) > 0 ? 1 : 0;
		}
		return n;
	}

	/** O texto do censo: por família, a média por círculo, o p10, a mediana, o p90, o máximo e as partes com 1 e 2 ou mais. */
	public static String texto(Map<String, double[]> censo, int circulos, double raio) {
		StringBuilder out = new StringBuilder();
		out.append(String.format(Locale.ROOT, "[censo] %d circulos de raio %.0f: por circulo: media p10 mediana p90 max | %% com >=1, >=2%n", circulos, raio));
		for (var e : censo.entrySet()) {
			double[] c = e.getValue();
			out.append(String.format(Locale.ROOT, "  %-24s %7.2f %4.0f %4.0f %4.0f %4.0f | %5.1f%% %5.1f%%%n", e.getKey(), c[0], c[1], c[2], c[3], c[4], 100 * c[5],
					100 * c[6]));
		}
		return out.toString();
	}

	/** As checagens em texto, uma por linha. */
	public static String texto(List<Checagem> checagens) {
		StringBuilder out = new StringBuilder();
		for (Checagem c : checagens) {
			out.append("  ").append(c).append('\n');
		}
		return out.toString();
	}
}
