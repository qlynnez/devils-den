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
	 * máximo num par (nunca três vezes) e só casa ou sobrado, as raras de longe (até 1, a pista de terra e o bloqueio militar até 2), a feira pela fração das
	 * caminhadas com três (a folga da amostra: o esperado de Poisson com a média medida mais 3 desvios), a mesma rara com a mesma forma nunca.
	 */
	public static List<Checagem> duros(Resumo r, boolean veiculos) {
		List<Checagem> l = new ArrayList<>();
		l.add(ate("duro", "estruturas com o desenho cru idêntico (pior caminhada)", r.maiorRepeticao("TODOS", 0), 0, "0"));
		int obras = 0;
		for (String f : List.of("base", "lote_industrial", "acampamento", "distrito")) {
			obras = Math.max(obras, r.maiorRepeticao(f, 0));
		}
		l.add(ate("duro", "obras idênticas: bases, lotes, acampamentos, distritos (pior)", obras, 0, "0"));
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
		l.add(ate("duro", "fachadas iguais fora de casa e sobrado (pior caminhada)", foraDaCasa, 0, "0"));
		l.add(ate("duro", "bases a até 512 (pior caminhada)", r.maximo("longe:base"), 1, "1"));
		l.add(ate("duro", "aeroportos a até 512 (pior caminhada)", r.maximo("longe:aeroporto_"), 1, "1"));
		l.add(ate("duro", "presídios a até 512 (pior caminhada)", r.maximo("longe:presidio"), 1, "1"));
		l.add(ate("duro", "distritos industriais a até 512 (pior caminhada)", r.maximo("longe:distrito_industrial"), 1, "1"));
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
			{"pista_de_terra", 0.5, 0.92, "0,71"}, {"feira", 1.0, 1.9, "1,48"}, {"bloqueio_militar", 0.47, 0.87, "0,67"}};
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
		return ate("catraca", "o arranjo do posto: repetições por caminhada", r.repeticoes("arranjo_do_posto", 0), teto, "2,23");
	}

	/** As catracas (não piorar; quem melhora aperta o número no mesmo commit: a 2A). */
	public static List<Checagem> catracas(Resumo r, boolean veiculos, boolean comodos) {
		List<Checagem> l = new ArrayList<>();
		l.add(arranjoDoPosto(r, 0.8));
		l.add(ate("catraca", "o kit da vila sem o comércio: repetições por caminhada", r.repeticoes("kit_da_vila", 1), 1.13 * 1.1, "1,13 (o kit ficou fora)"));
		Object[][] silhuetas = {{"OFICINA", 0.62}, {"GALPAO", 0.52}, {"LOJA", 0.37}, {"CONVENIENCIA", 0.25}, {"FARMACIA", 0.22}, {"ESCOLA", 0.16},
			{"MERCADO", 0.10}, {"POSTO", 0.10}, {"TORRE", 0.81}, {"EDIFICIO", 0.82}};
		for (Object[] s : silhuetas) {
			l.add(ate("catraca", "silhueta repetida ÷ vista: " + s[0], r.razao((String) s[0], 2), (double) s[1] + 0.02, num((double) s[1])));
		}
		l.add(ate("catraca", "forma repetida ÷ vista: IGREJA", r.razao("IGREJA", 4), 0.25, "0,23"));
		l.add(ate("catraca", "forma repetida ÷ vista: BANCO", r.razao("BANCO", 4), 0.30, "0,28"));
		if (comodos) {
			// o "hoje" dos cômodos: o desta amostra (as 60 caminhadas no RelevoDeMentira, 17/10/2026); o estudo (ER §5) mediu noutra (40
			// caminhadas no chão de ondas do ComposicoesTest, porque a sonda da decoração não via o relevo das Ruínas), e o escritório saiu 0,65
			// lá e 0,696 aqui. O teto: o maior dos dois mais 0,02 (a 2D aperta com a parte 2)
			Object[][] conjuntos = {{"COZINHA", 0.807, "0,80"}, {"BANHEIRO", 0.956, "0,95"}, {"ENFERMARIA", 0.71, "0,71"}, {"ESCOLA", 0.67, "0,67"},
				{"ESCRITORIO", 0.696, "0,65"}, {"QUARTO", 0.534, "0,53"}};
			for (Object[] c : conjuntos) {
				l.add(ate("catraca", "o conjunto do cômodo repetido ÷ visto: " + c[0], r.razao("comodo:" + c[0], 3), (double) c[1] + 0.02,
						num((double) c[1]) + " nesta amostra, " + c[2] + " no estudo"));
			}
		}
		if (veiculos) {
			l.add(ate("catraca", "o veículo gêmeo: repetidos ÷ vistos", r.razao("veiculo", 1), 0.13, "0,126"));
			l.add(ate("catraca", "o gêmeo mais repetido numa caminhada", r.maior("veiculo", 1), 7, "7"));
		}
		return l;
	}

	/** As correções (a frequência de hoje, ±20%). */
	public static List<Checagem> correcoes(Resumo r, boolean veiculos) {
		List<Checagem> l = new ArrayList<>();
		l.add(entre("correcao", "bloqueios militares a até 512 por 10 km", r.media("longe:bloqueio_militar"), 0.28 * 0.8, 0.28 * 1.2, "0,28"));
		double comAcampamento = r.media("bloqueio:militar") == 0 ? 1 : r.media("bloqueio:militar_com_acampamento") / r.media("bloqueio:militar");
		l.add(entre("correcao", "bloqueios militares com acampamento", comAcampamento, 0.8, 1, "0,88"));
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
