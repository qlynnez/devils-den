package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import com.devilsden.criaturas.genoma.Assinaturas;
import com.devilsden.criaturas.genoma.Assinaturas.Escolha;
import com.devilsden.criaturas.genoma.Assinaturas.Folga;
import com.devilsden.criaturas.genoma.Assinaturas.Memoria;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genoma.Andar;
import com.devilsden.criaturas.genoma.Genoma.Direcao;
import com.devilsden.criaturas.genoma.Genoma.Onde;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;

import net.minecraft.nbt.CompoundTag;

import org.junit.jupiter.api.Test;

/**
 * O MEDIDOR DA VARIEDADE (a V2, pacote 1, 20/11/2026; a lista em {@code docs/design/estudos/alpha-jogavel/lista-v2.md}; o pedido da V2, 4.9 e
 * 7): 10.000 genomas de sementes ao acaso (a semente do sorteio fixa: o resultado é o mesmo em qualquer máquina); a frequência de cada traço
 * entre o mínimo e o teto da lista (nenhum em 0% nem em 100%; o comum de 5 a 80%; o timbre de 60 a 80%; cada temperamento de 5 a 35%); as
 * classes da assinatura grossa (o produto, as vistas e o efetivo pela colisão) e a conta do aniversário; a memória que nunca repete em 100.000
 * nascimentos; o crescer pelas noites; os filtros do contexto. Os números medidos saem no relatório do teste ({@code [variedade]}).
 */
class VariedadeDaCriaturaTest {
	static final int AMOSTRA = 10_000;
	static final long SORTEIO = 20261120L;
	static final String[] QUANTOS = {"20-50", "50-80", "80-110"};
	static final String[] TORCOES = {"0-20", "20-40", "40-60"};
	static final String[] GIROS = {"60-90", "90-120", "120-150", "150-180"};
	static final String[] TERCOS = {"1º terço", "2º terço", "3º terço"};
	static final String[] GROSSURAS = {"fina", "média", "grossa"};

	/** Um traço da criatura: o eixo, o valor, o mínimo e o teto (em %) e se é raro (a faixa abaixo de 5%, escrita na lista). */
	record Traco(String eixo, String nome, double min, double max, boolean raro, Predicate<Genoma> tem) {
	}

	/** Um traço de cada braço (a frequência é sobre os braços, não sobre as criaturas). */
	record TracoDoBraco(String eixo, String nome, double min, double max, Predicate<Genoma.Braco> tem) {
	}

	static Traco t(String eixo, String nome, double min, double max, Predicate<Genoma> tem) {
		return new Traco(eixo, nome, min, max, false, tem);
	}

	static Traco raro(String eixo, String nome, double min, double max, Predicate<Genoma> tem) {
		return new Traco(eixo, nome, min, max, true, tem);
	}

	/** Os traços da lista da V2 (V2.1 a V2.35), com o mínimo e o teto de cada um. */
	static List<Traco> tracos() {
		List<Traco> l = new ArrayList<>();
		l.add(t("V2.1 plano", "trailer", 55, 70, g -> g.plano() == Genoma.Plano.TRAILER));
		l.add(t("V2.1 plano", "aranha", 16, 26, g -> g.plano() == Genoma.Plano.ARANHA));
		l.add(t("V2.1 plano", "arrastada", 12, 22, g -> g.plano() == Genoma.Plano.ARRASTADA));
		l.add(t("V2.2 idade", "jovem", 24, 36, g -> g.idade() == Genoma.Idade.JOVEM));
		l.add(t("V2.2 idade", "adulta", 38, 52, g -> g.idade() == Genoma.Idade.ADULTA));
		l.add(t("V2.2 idade", "velha", 19, 31, g -> g.idade() == Genoma.Idade.VELHA));
		l.add(t("V2.3 tamanho", "pequena", 8, 18, g -> Genomas.faixaDoTamanho(g.escala()) == 0));
		l.add(t("V2.3 tamanho", "média-pequena", 16, 27, g -> Genomas.faixaDoTamanho(g.escala()) == 1));
		l.add(t("V2.3 tamanho", "média", 30, 44, g -> Genomas.faixaDoTamanho(g.escala()) == 2));
		l.add(t("V2.3 tamanho", "grande", 19, 31, g -> Genomas.faixaDoTamanho(g.escala()) == 3));
		l.add(raro("V2.3 tamanho", "gigante", 2.5, 7, g -> Genomas.faixaDoTamanho(g.escala()) == 4));
		l.add(t("V2.6 braços", "2-3", 14, 27, g -> Genomas.faixaDosBracos(g.bracos().size()) == 0));
		l.add(t("V2.6 braços", "4-5", 23, 36, g -> Genomas.faixaDosBracos(g.bracos().size()) == 1));
		l.add(t("V2.6 braços", "6-7", 27, 40, g -> Genomas.faixaDosBracos(g.bracos().size()) == 2));
		l.add(t("V2.6 braços", "8-9", 11, 23, g -> Genomas.faixaDosBracos(g.bracos().size()) == 3));
		for (int n = Genomas.BRACOS_MIN; n <= Genomas.BRACOS_MAX; n++) {
			int k = n;
			l.add(raro("V2.6 braços (o número)", String.valueOf(n), 2, 30, g -> g.bracos().size() == k));
		}
		for (String e : Genoma.ENCAIXES) {
			l.add(t("V2.7 encaixe com braço", e, 5, 80, g -> g.temBraco(e)));
		}
		l.add(t("V2.14 a quebra: onde", "nenhuma", 5, 12, g -> g.quebra().onde() == Onde.NENHUMA));
		l.add(t("V2.14 a quebra: onde", "cintura", 31, 43, g -> g.quebra().onde() == Onde.CINTURA));
		l.add(t("V2.14 a quebra: onde", "peito", 27, 39, g -> g.quebra().onde() == Onde.PEITO));
		l.add(t("V2.14 a quebra: onde", "as duas", 17, 27, g -> g.quebra().onde() == Onde.AS_DUAS));
		for (int f = 0; f < 3; f++) {
			int k = f;
			l.add(t("V2.15 a quebra: quanto", QUANTOS[f], 26, 36,
					g -> g.quebra().onde() != Onde.NENHUMA && Genomas.faixaDoQuanto(g.quebra().quanto()) == k));
		}
		l.add(t("V2.16 a quebra: para onde", "frente", 36, 47, g -> g.quebra().onde() != Onde.NENHUMA && g.quebra().direcao() == Direcao.FRENTE));
		l.add(t("V2.16 a quebra: para onde", "lado", 27, 38, g -> g.quebra().onde() != Onde.NENHUMA
				&& (g.quebra().direcao() == Direcao.LADO_ESQUERDO || g.quebra().direcao() == Direcao.LADO_DIREITO)));
		l.add(t("V2.16 a quebra: para onde", "trás", 14, 23, g -> g.quebra().onde() != Onde.NENHUMA && g.quebra().direcao() == Direcao.TRAS));
		for (int f = 0; f < 3; f++) {
			int k = f;
			l.add(t("V2.17 a torção", TORCOES[f], 28, 39, g -> Math.min(2, (int) (Math.abs(g.quebra().torcao()) / 20)) == k));
		}
		l.add(t("V2.18 a cabeça", "em cima", 43, 55, g -> Genomas.formaDaCabeca(g.cabeca()) == 0));
		l.add(t("V2.18 a cabeça", "no peito", 11, 19.5, g -> Genomas.formaDaCabeca(g.cabeca()) == 1));
		l.add(t("V2.18 a cabeça", "nas costas", 11, 19.5, g -> Genomas.formaDaCabeca(g.cabeca()) == 2));
		l.add(t("V2.18 a cabeça", "pendurada", 11, 19.5, g -> Genomas.formaDaCabeca(g.cabeca()) == 3));
		l.add(raro("V2.18 a cabeça", "duas", 1.5, 5, g -> Genomas.formaDaCabeca(g.cabeca()) == 4));
		l.add(raro("V2.18 a cabeça", "nenhuma", 1.5, 5, g -> Genomas.formaDaCabeca(g.cabeca()) == 5));
		double[][] giro = {{15, 24}, {22, 32}, {22, 32}, {18.5, 28}};
		for (int f = 0; f < 4; f++) {
			int k = f;
			l.add(t("V2.19 o giro", GIROS[f], giro[f][0], giro[f][1],
					g -> g.cabeca().numero() > 0 && Genomas.faixaDoGiro(g.cabeca().giro()) == k));
		}
		double[][] pescoco = {{7.5, 14}, {11.5, 19.5}, {24, 34}, {17, 26}, {11, 18.5}, {6, 11.5}};
		for (int n = 0; n <= 5; n++) {
			int k = n;
			l.add(t("V2.20 o pescoço", n + " segmentos", pescoco[n][0], pescoco[n][1], g -> g.cabeca().pescoco() == k));
		}
		l.add(t("V2.21 a boca", "pendurada", 38, 49, g -> g.boca().tipo() == Genoma.TipoDeBoca.PENDURADA));
		l.add(t("V2.21 a boca", "partida", 15, 24, g -> g.boca().tipo() == Genoma.TipoDeBoca.PARTIDA));
		l.add(t("V2.21 a boca", "no peito", 13.5, 22, g -> g.boca().tipo() == Genoma.TipoDeBoca.NO_PEITO));
		l.add(t("V2.21 a boca", "nenhuma", 15, 24, g -> g.boca().tipo() == Genoma.TipoDeBoca.NENHUMA));
		l.add(t("V2.22 a massa", "magra", 19, 30, g -> Genomas.faixaDaMassa(g.massa()) == 0));
		l.add(t("V2.22 a massa", "média", 42, 54, g -> Genomas.faixaDaMassa(g.massa()) == 1));
		l.add(t("V2.22 a massa", "inchada", 23, 33, g -> Genomas.faixaDaMassa(g.massa()) == 2));
		l.add(t("V2.23 os tumores", "0", 10, 22, g -> g.tumores().isEmpty()));
		l.add(t("V2.23 os tumores", "1-3", 20, 33, g -> g.tumores().size() >= 1 && g.tumores().size() <= 3));
		l.add(t("V2.23 os tumores", "4-7", 26, 40, g -> g.tumores().size() >= 4 && g.tumores().size() <= 7));
		l.add(t("V2.23 os tumores", "8-12", 20, 34, g -> g.tumores().size() >= 8));
		l.add(t("V2.24 o lado", "esquerda", 25, 35, g -> g.lado() == Genoma.Lado.ESQUERDA));
		l.add(t("V2.24 o lado", "direita", 25, 35, g -> g.lado() == Genoma.Lado.DIREITA));
		l.add(t("V2.24 o lado", "os dois", 16, 24, g -> g.lado() == Genoma.Lado.OS_DOIS));
		l.add(t("V2.24 o lado", "nenhum", 16, 24, g -> g.lado() == Genoma.Lado.NENHUM));
		l.add(t("V2.25 a forma", "A", 22, 32, g -> g.forma() == 0));
		l.add(t("V2.25 a forma", "B", 31, 42, g -> g.forma() == 1));
		l.add(t("V2.25 a forma", "C", 31, 42, g -> g.forma() == 2));
		l.add(t("V2.26 o andar", "curto e rápido", 23, 33, g -> g.andar() == Andar.CURTO_E_RAPIDO));
		l.add(t("V2.26 o andar", "médio", 29, 40, g -> g.andar() == Andar.MEDIO));
		l.add(t("V2.26 o andar", "longo e lento", 18.5, 28, g -> g.andar() == Andar.LONGO_E_LENTO));
		l.add(t("V2.26 o andar", "manco", 11.5, 18.5, g -> g.andar() == Andar.MANCO));
		l.add(t("V2.27 a espinha", "0 vértebras", 17, 27, g -> g.espinha().vertebras() == 0));
		l.add(t("V2.27 a espinha", "1-4 vértebras", 32, 44, g -> g.espinha().vertebras() >= 1 && g.espinha().vertebras() <= 4));
		l.add(t("V2.27 a espinha", "5-10 vértebras", 34, 46, g -> g.espinha().vertebras() >= 5));
		l.add(t("V2.27 a espinha", "os espinhos", 45, 57, g -> g.espinha().espinhos() > 0));
		l.add(t("V2.27 a espinha", "as costelas", 25, 35, g -> g.espinha().costelas()));
		double[][] brotos = {{22, 34}, {30, 42}, {19, 29}, {8.5, 15.5}};
		for (int n = 0; n <= 3; n++) {
			int k = n;
			l.add(t("V2.28 os brotos", String.valueOf(n), brotos[n][0], brotos[n][1], g -> g.brotos().size() == k));
		}
		for (int x = 0; x < 8; x++) {
			int k = x;
			l.add(t("V2.29 a pele: a textura", String.valueOf(x), 9, 16, g -> g.pele().textura() == k));
		}
		for (int f = 0; f < 3; f++) {
			int k = f;
			String terco = TERCOS[f];
			l.add(t("V2.29 a pele: o preto", terco, 28, 39, g -> Math.min(2, (int) (g.pele().preto() * 3)) == k));
			l.add(t("V2.29 a pele: a umidade", terco, 28, 39, g -> Math.min(2, (int) (g.pele().umidade() * 3)) == k));
		}
		l.add(t("V2.30 a voz", "estalos", 22, 32, g -> g.voz().faixa() == Genoma.FaixaDaVoz.ESTALOS));
		l.add(t("V2.30 a voz", "respiração", 21, 31, g -> g.voz().faixa() == Genoma.FaixaDaVoz.RESPIRACAO));
		l.add(t("V2.30 a voz", "gemido", 20, 30, g -> g.voz().faixa() == Genoma.FaixaDaVoz.GEMIDO));
		l.add(t("V2.30 a voz", "áspera", 17.5, 27, g -> g.voz().faixa() == Genoma.FaixaDaVoz.ASPERA));
		l.add(t("V2.30 o passo dela", "molhado", 34, 46, g -> g.voz().passo() == Genoma.SomDoPasso.MOLHADO));
		l.add(t("V2.30 o passo dela", "seco", 25, 35, g -> g.voz().passo() == Genoma.SomDoPasso.SECO));
		l.add(t("V2.30 o passo dela", "estalado", 25, 35, g -> g.voz().passo() == Genoma.SomDoPasso.ESTALADO));
		l.add(t("V2.31 o timbre da família", "tem", 60, 80, Genoma::timbreDaFamilia));
		double[][] temperamentos = {{20, 30}, {19, 29}, {17.5, 27}, {16.5, 26}, {5, 10}};
		for (Temperamento te : Temperamento.values()) {
			l.add(t("V2.32 o temperamento", te.name().toLowerCase(Locale.ROOT), temperamentos[te.ordinal()][0], temperamentos[te.ordinal()][1],
					g -> g.temperamento() == te));
		}
		l.add(t("V2.33 a que escala", "escala", 30, 41, Genoma::escalador));
		l.add(t("V2.34 a que cava", "cava", 34, 46, Genoma::cavadora));
		l.add(raro("V2.35 o vestígio", "algum", 2.8, 5.5, g -> g.vestigio().existe()));
		l.add(raro("V2.35 o vestígio", "a bota", 0.7, 2.5, g -> g.vestigio().tipo() == Genoma.TipoDeVestigio.BOTA));
		l.add(raro("V2.35 o vestígio", "o capacete", 0.7, 2.5, g -> g.vestigio().tipo() == Genoma.TipoDeVestigio.CAPACETE));
		l.add(raro("V2.35 o vestígio", "a alça", 0.4, 1.8, g -> g.vestigio().tipo() == Genoma.TipoDeVestigio.ALCA));
		return l;
	}

	/** Os traços de cada braço (V2.9 a V2.13). */
	static List<TracoDoBraco> tracosDoBraco() {
		List<TracoDoBraco> l = new ArrayList<>();
		double[][] segmentos = {{7, 13}, {18, 26}, {28, 38}, {18, 26}, {10, 16}};
		for (int n = 2; n <= 6; n++) {
			int k = n;
			l.add(new TracoDoBraco("V2.9 as juntas", n + " segmentos", segmentos[n - 2][0], segmentos[n - 2][1], b -> b.segmentos() == k));
		}
		l.add(new TracoDoBraco("V2.10 o comprimento", "curto", 17, 28, b -> Genomas.faixaDoComprimento(b.comprimento()) == 0));
		l.add(new TracoDoBraco("V2.10 o comprimento", "médio", 42, 55, b -> Genomas.faixaDoComprimento(b.comprimento()) == 1));
		l.add(new TracoDoBraco("V2.10 o comprimento", "longo", 23, 34, b -> Genomas.faixaDoComprimento(b.comprimento()) == 2));
		for (int f = 0; f < 3; f++) {
			int k = f;
			l.add(new TracoDoBraco("V2.11 a grossura", GROSSURAS[f], 28, 39,
					b -> Math.min(2, (int) ((b.grossura() - 0.70F) / 0.70F * 3)) == k));
		}
		l.add(new TracoDoBraco("V2.13 os dedos", "poucos (2-3)", 20, 33, b -> b.dedos() <= 3));
		l.add(new TracoDoBraco("V2.13 os dedos", "médios (4-5)", 39, 53, b -> b.dedos() >= 4 && b.dedos() <= 5));
		l.add(new TracoDoBraco("V2.13 os dedos", "muitos (6-8)", 22, 35, b -> b.dedos() >= 6));
		return l;
	}

	static List<Genoma> amostra(int n, long sorteio) {
		Random r = new Random(sorteio);
		List<Genoma> l = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			l.add(Genomas.sortear(r.nextLong()));
		}
		return l;
	}

	static double pct(int k, int n) {
		return 100.0 * k / n;
	}

	// ---------------------------------------------------------------- V2.1 a V2.35: cada traço na faixa da lista

	@Test
	void cadaTracoNaFaixaDaLista() {
		List<Genoma> gs = amostra(AMOSTRA, SORTEIO);
		List<String> fora = new ArrayList<>();
		StringBuilder relatorio = new StringBuilder("[variedade] os traços em ").append(AMOSTRA).append(" genomas (o eixo | o traço | o medido | a faixa):\n");
		for (Traco tr : tracos()) {
			int k = 0;
			for (Genoma g : gs) {
				if (tr.tem().test(g)) {
					k++;
				}
			}
			double p = pct(k, AMOSTRA);
			relatorio.append(String.format(Locale.ROOT, "  %s | %s | %.2f%% | %s a %s%s%n", tr.eixo(), tr.nome(), p, tr.min(), tr.max(), tr.raro() ? " (raro)" : ""));
			if (p < tr.min() || p > tr.max() || k == 0 || k == AMOSTRA) {
				fora.add(String.format(Locale.ROOT, "%s %s: %.2f%% (a faixa %s a %s)", tr.eixo(), tr.nome(), p, tr.min(), tr.max()));
			}
			if (!tr.raro()) {
				// a regra do pedido: o traço comum entre 5 e 80%
				assertTrue(tr.min() >= 5 && tr.max() <= 80, "a faixa da lista passa da regra (5 a 80%): " + tr);
			}
		}
		int bracos = 0;
		List<TracoDoBraco> dosBracos = tracosDoBraco();
		int[] contagem = new int[dosBracos.size()];
		for (Genoma g : gs) {
			for (Genoma.Braco b : g.bracos()) {
				bracos++;
				for (int i = 0; i < dosBracos.size(); i++) {
					if (dosBracos.get(i).tem().test(b)) {
						contagem[i]++;
					}
				}
			}
		}
		relatorio.append("  (os traços dos braços, em ").append(bracos).append(" braços)\n");
		for (int i = 0; i < dosBracos.size(); i++) {
			TracoDoBraco tr = dosBracos.get(i);
			int k = contagem[i];
			double p = pct(k, bracos);
			relatorio.append(String.format(Locale.ROOT, "  %s | %s | %.2f%% | %s a %s%n", tr.eixo(), tr.nome(), p, tr.min(), tr.max()));
			if (p < tr.min() || p > tr.max()) {
				fora.add(String.format(Locale.ROOT, "%s %s: %.2f%% (a faixa %s a %s)", tr.eixo(), tr.nome(), p, tr.min(), tr.max()));
			}
		}
		System.out.print(relatorio);
		assertTrue(fora.isEmpty(), "os traços fora da faixa da lista:\n" + String.join("\n", fora));
	}

	/** O timbre de 60 a 80% (o pedido, 4.3) e cada temperamento de 5 a 35% (4.2; a silenciosa de 5 a 10%), nas palavras do pedido. */
	@Test
	void oTimbreEOsTemperamentos() {
		List<Genoma> gs = amostra(AMOSTRA, SORTEIO + 1);
		int timbre = 0;
		Map<Temperamento, Integer> t = new EnumMap<>(Temperamento.class);
		for (Genoma g : gs) {
			if (g.timbreDaFamilia()) {
				timbre++;
			}
			t.merge(g.temperamento(), 1, Integer::sum);
		}
		double p = pct(timbre, AMOSTRA);
		assertTrue(p >= 60 && p <= 80, "o timbre da família: " + p);
		for (Temperamento te : Temperamento.values()) {
			double q = pct(t.getOrDefault(te, 0), AMOSTRA);
			assertTrue(q >= 5 && q <= 35, "o temperamento " + te + ": " + q);
		}
		double silenciosa = pct(t.getOrDefault(Temperamento.SILENCIOSA, 0), AMOSTRA);
		assertTrue(silenciosa >= 5 && silenciosa <= 10, "a silenciosa: " + silenciosa);
	}

	/** As faixas contínuas (V2.4, V2.5, V2.12, V2.13, V2.19 a V2.23, V2.29, V2.30): cada gene dentro da faixa da lista. */
	@Test
	void asFaixasContinuas() {
		List<Genoma> gs = amostra(AMOSTRA, SORTEIO + 2);
		double velocidadeJovem = 0;
		double velocidadeVelha = 0;
		int jovens = 0;
		int velhas = 0;
		for (Genoma g : gs) {
			assertTrue(g.velocidade() >= 0.92F && g.velocidade() < 1.08F, "a velocidade " + g.velocidade());
			if (g.idade() == Genoma.Idade.JOVEM) {
				velocidadeJovem += g.velocidade();
				jovens++;
			} else if (g.idade() == Genoma.Idade.VELHA) {
				velocidadeVelha += g.velocidade();
				velhas++;
			}
			for (Genoma.Braco b : g.bracos()) {
				assertTrue(b.segmentos() >= 2 && b.segmentos() <= 6, "os segmentos " + b);
				assertTrue(b.comprimento() >= 0.60F && b.comprimento() < 1.60F, "o comprimento " + b);
				assertTrue(b.grossura() >= 0.70F && b.grossura() < 1.40F, "a grossura " + b);
				assertTrue(Math.abs(b.aberturaFrente()) <= 25F && Math.abs(b.aberturaLado()) <= 20F, "a abertura " + b);
				assertTrue(b.dedos() >= 2 && b.dedos() <= 8, "os dedos " + b);
			}
			if (g.quebra().onde() != Onde.NENHUMA) {
				assertTrue(g.quebra().quanto() >= 20F && g.quebra().quanto() < 110F, "o quanto quebra " + g.quebra());
			}
			assertTrue(Math.abs(g.quebra().torcao()) < 60F, "a torção " + g.quebra());
			if (g.cabeca().numero() > 0) {
				assertTrue(Math.abs(g.cabeca().giro()) >= 60F && Math.abs(g.cabeca().giro()) < 180F, "o giro " + g.cabeca());
			}
			assertTrue(g.cabeca().pescocoPx() >= 0F && g.cabeca().pescocoPx() <= 12F, "o pescoço " + g.cabeca());
			if (g.boca().tipo() == Genoma.TipoDeBoca.PENDURADA) {
				assertTrue(g.boca().angulo() >= 10F && g.boca().angulo() < 60F, "a boca " + g.boca());
			}
			assertTrue(g.massa() >= 0.75F && g.massa() < 1.35F, "a massa " + g.massa());
			assertTrue(g.tumores().size() <= 12, "os tumores " + g.tumores().size());
			for (Genoma.Tumor tu : g.tumores()) {
				assertTrue(tu.tamanho() >= 1.5F && tu.tamanho() < 6F, "o tumor " + tu);
			}
			assertTrue(g.brotos().size() <= 3, "os brotos");
			for (Genoma.Broto br : g.brotos()) {
				assertFalse(g.temBraco(br.encaixe()), "o broto num encaixe com braço: " + br);
			}
			assertTrue(g.voz().tom() >= 0.75F && g.voz().tom() < 1.25F, "o tom " + g.voz());
			assertTrue(g.voz().alarme() >= 0 && g.voz().alarme() < 16, "o alarme " + g.voz());
			assertTrue(g.pele().manchas() >= 10 && g.pele().manchas() <= 40, "as manchas " + g.pele());
			assertTrue(g.passo().noChao() >= 0.5F && g.passo().noChao() < 0.8F, "o tempo no chão " + g.passo());
			assertTrue(g.passo().ordem() >= 0 && g.passo().ordem() < 720, "a ordem dos apoios " + g.passo());
			// os planos (V2.8): a aranha com 6 a 8 apoios e sem pernas; a arrastada com 2 a 4
			int apoiosDeBraco = g.apoios() - (g.plano() == Genoma.Plano.TRAILER ? 2 : 0);
			if (g.plano() == Genoma.Plano.ARANHA) {
				assertTrue(apoiosDeBraco >= 6 && apoiosDeBraco <= 8, "os apoios da aranha: " + apoiosDeBraco);
			} else if (g.plano() == Genoma.Plano.ARRASTADA) {
				assertTrue(apoiosDeBraco >= 2 && apoiosDeBraco <= 4, "os apoios da arrastada: " + apoiosDeBraco);
			}
			assertTrue(g.pegada() > 0.5F && g.pegada() < 5.0F, "a pegada " + g.pegada());
		}
		assertTrue(velocidadeJovem / jovens > velocidadeVelha / velhas, "a jovem é mais rápida que a velha");
	}

	// ---------------------------------------------------------------- V2.42: as classes e a conta do aniversário

	@Test
	void asClassesDaAssinatura() {
		long produto = 1;
		for (int v : Assinaturas.VALORES) {
			produto *= v;
		}
		assertEquals(Assinaturas.CLASSES, produto, "o produto dos eixos");
		assertTrue(produto >= 1_000_000L, "o pedido: ≥ 10^6 classes grossas pelo produto dos eixos");
		// o efetivo pelos pesos: 1/Σp², pela colisão de N genomas (os pares iguais / os pares); e as classes vistas
		int n = 2_000_000;
		Random r = new Random(SORTEIO + 3);
		long[] todas = new long[n];
		for (int i = 0; i < n; i++) {
			todas[i] = Genomas.assinatura(r.nextLong());
		}
		java.util.Arrays.sort(todas);
		double pares = 0;
		int maior = 0;
		int distintas = 0;
		for (int i = 0; i < n;) {
			int j = i;
			while (j < n && todas[j] == todas[i]) {
				j++;
			}
			int c = j - i;
			pares += c * (double) (c - 1) / 2.0;
			maior = Math.max(maior, c);
			distintas++;
			i = j;
		}
		double colisao = pares / (n * (double) (n - 1) / 2.0);
		double efetivo = 1.0 / colisao;
		StringBuilder b = new StringBuilder();
		b.append(String.format(Locale.ROOT, "[variedade] as classes grossas: o produto %,d; vistas em %,d genomas: %,d; o efetivo pela colisão (1/Σp²): %,.0f;"
				+ " a classe mais comum: %d vezes (%.5f%%)%n", produto, n, distintas, efetivo, maior, 100.0 * maior / n));
		b.append("[variedade] a conta do aniversário (a chance de o jogador ver alguma repetida entre K, sem a memória: 1 − e^(−K(K−1)/2N), com o N efetivo):");
		for (int k : new int[] {30, 100, 300, 1_000, 3_000}) {
			double chance = 1.0 - Math.exp(-k * (double) (k - 1) / (2.0 * efetivo));
			b.append(String.format(Locale.ROOT, " K=%,d: %.3f%%;", k, 100.0 * chance));
		}
		System.out.println(b);
		assertTrue(efetivo >= 300_000, "o efetivo caiu demais: " + efetivo);
		// as vistas ≈ n − n²/(2N) enquanto n é pequeno perto do N efetivo: aqui n é da ordem do N, então só o piso de sanidade
		assertTrue(distintas > n / 10, "as classes vistas: " + distintas);
	}

	@Test
	void aDistanciaEmEixos() {
		List<Genoma> gs = amostra(2_000, SORTEIO + 4);
		int[] histograma = new int[Assinaturas.EIXOS + 1];
		for (int i = 0; i < gs.size(); i++) {
			long a = Assinaturas.de(gs.get(i));
			assertEquals(0, Assinaturas.distancia(a, a));
			int[] eixos = Assinaturas.eixos(gs.get(i));
			for (int e = 0; e < Assinaturas.EIXOS; e++) {
				assertEquals(eixos[e], Assinaturas.eixo(a, e), "o eixo " + Assinaturas.NOMES[e]);
			}
			assertFalse(Assinaturas.texto(a).isBlank());
			if (i > 0) {
				int d = Assinaturas.distancia(a, Assinaturas.de(gs.get(i - 1)));
				assertEquals(Assinaturas.distancia(Assinaturas.de(gs.get(i - 1)), a), d, "a distância é simétrica");
				histograma[d]++;
			}
		}
		StringBuilder b = new StringBuilder("[variedade] a distância em eixos entre duas criaturas ao acaso (0 a 9):");
		for (int d = 0; d <= Assinaturas.EIXOS; d++) {
			b.append(String.format(Locale.ROOT, " %d: %.1f%%;", d, pct(histograma[d], gs.size() - 1)));
		}
		System.out.println(b);
	}

	// ---------------------------------------------------------------- V2.44 e V2.45: a memória e a escolha

	/**
	 * A memória nunca repete (o pedido, 7): 100.000 nascimentos de um jogador só, a noite subindo 1 a cada 10 nascimentos (até a 10.000ª: a
	 * escolha olha o peso de cada uma); o jogador vê cada uma. 0 assinaturas repetidas, 0 temperamentos repetidos em seguida, 0 silenciosas na
	 * N1 e na N2; a folga da distância anotada.
	 */
	@Test
	void aMemoriaNuncaRepeteEm100MilNascimentos() {
		Memoria m = new Memoria();
		Set<Long> vistas = new HashSet<>();
		Map<Folga, Integer> folgas = new EnumMap<>(Folga.class);
		Temperamento anterior = null;
		long tentativas = 0;
		int maisTentativas = 0;
		int silenciosasCedo = 0;
		int abaixoDe3 = 0;
		Random r = new Random(SORTEIO + 5);
		long base = r.nextLong();
		for (int i = 0; i < 100_000; i++) {
			int noite = 1 + i / 10;
			Escolha e = Assinaturas.escolher(Genomas.mistura(base + i), noite, m, null);
			assertTrue(vistas.add(e.assinatura()), "a assinatura repetiu no nascimento " + i + ": " + Assinaturas.texto(e.assinatura()));
			assertTrue(e.genoma().temperamento() != anterior, "o mesmo temperamento em seguida no nascimento " + i);
			if (noite <= 2 && e.genoma().temperamento() == Temperamento.SILENCIOSA) {
				silenciosasCedo++;
			}
			if (m.distanciaMinima(e.assinatura()) < Memoria.DISTANCIA_MINIMA) {
				abaixoDe3++;
			}
			assertEquals(e.assinatura(), Genomas.assinatura(e.semente()), "a semente escolhida dá a assinatura dita");
			anterior = e.genoma().temperamento();
			m.viu(e.assinatura());
			folgas.merge(e.folga(), 1, Integer::sum);
			tentativas += e.tentativas();
			maisTentativas = Math.max(maisTentativas, e.tentativas());
		}
		assertEquals(0, silenciosasCedo, "a silenciosa nas noites 1 e 2");
		assertEquals(100_000, m.quantas());
		System.out.printf(Locale.ROOT, "[variedade] a memória: 100.000 nascimentos, 0 repetidas; as folgas %s; abaixo de 3 eixos das últimas 24: %d; as candidatas"
				+ " por nascimento: %.2f em média, %d no máximo%n", folgas, abaixoDe3, tentativas / 100_000.0, maisTentativas);
		// a folga da distância é rara (a regra das últimas 24 quase sempre se cumpre)
		assertTrue(folgas.getOrDefault(Folga.DISTANCIA, 0) < 1_000, "a folga da distância: " + folgas);
		assertEquals(0, (int) folgas.getOrDefault(Folga.CONTEXTO, 0), "sem contexto, nenhuma folga do contexto");
	}

	@Test
	void aMemoriaVaiEVoltaDoNbt() {
		Memoria m = new Memoria();
		Random r = new Random(SORTEIO + 6);
		for (int i = 0; i < 1_000; i++) {
			m.viu(Genomas.assinatura(r.nextLong()));
		}
		assertFalse(m.viu(m.ultima()), "a repetida não entra de novo");
		CompoundTag t = new CompoundTag();
		t.putLongArray("vistas", m.paraLongs());
		Memoria volta = Memoria.deLongs(t.copy().getLongArray("vistas"));
		assertEquals(m.quantas(), volta.quantas());
		assertEquals(m.ultima(), volta.ultima());
		assertEquals(m.ultimoTemperamento(), volta.ultimoTemperamento());
		for (long a : m.paraLongs()) {
			assertTrue(volta.jaViu(a));
		}
		long nova = Genomas.assinatura(r.nextLong());
		assertEquals(m.distanciaMinima(nova), volta.distanciaMinima(nova), "as últimas 24 na mesma ordem");
		assertEquals(Assinaturas.EIXOS, new Memoria().distanciaMinima(nova), "sem nenhuma vista, a distância é a máxima");
	}

	/** A escolha é determinística: a mesma base, a mesma noite e a mesma memória dão a mesma semente. */
	@Test
	void aEscolhaEhDeterministica() {
		Memoria m1 = new Memoria();
		Memoria m2 = new Memoria();
		for (int i = 0; i < 200; i++) {
			Escolha a = Assinaturas.escolher(1234L + i, 1 + i % 40, m1, null);
			Escolha b = Assinaturas.escolher(1234L + i, 1 + i % 40, m2, null);
			assertEquals(a.semente(), b.semente());
			assertEquals(a, b);
			m1.viu(a.assinatura());
			m2.viu(b.assinatura());
		}
	}

	// ---------------------------------------------------------------- V2.40 e V2.41: o crescer pelas noites e a silenciosa

	/**
	 * O crescer pelas noites (o pedido, 4.5 e 7): os pesos do tamanho, da massa e do número de braços andam com a noite (as noites tardias trazem
	 * as maiores e mais complexas), sem nenhum traço em 0% ou 100% em noite nenhuma; a silenciosa nunca na N1 e na N2.
	 */
	@Test
	void oCrescerPelasNoites() {
		int[] noites = {1, 2, 3, 5, 10, 15, 20, 30, 50};
		int n = 20_000;
		double[] tamanho = new double[noites.length];
		double[] tumores = new double[noites.length];
		double[] bracos = new double[noites.length];
		double[] massa = new double[noites.length];
		double[] gigantes = new double[noites.length];
		StringBuilder b = new StringBuilder("[variedade] o crescer pelas noites (" + n + " escolhas por noite, a memória vazia):\n");
		List<String> fora = new ArrayList<>();
		for (int j = 0; j < noites.length; j++) {
			int noite = noites[j];
			int[] faixaTamanho = new int[5];
			int[] faixaBracos = new int[4];
			int[] faixaMassa = new int[3];
			int[] faixaTumores = new int[4];
			int silenciosas = 0;
			long tentativas = 0;
			Random r = new Random(SORTEIO + 100 + noite);
			for (int i = 0; i < n; i++) {
				Escolha e = Assinaturas.escolher(r.nextLong(), noite, null, null);
				Genoma g = e.genoma();
				tamanho[j] += g.escala();
				tumores[j] += g.tumores().size();
				bracos[j] += g.bracos().size();
				massa[j] += g.massa();
				faixaTamanho[Genomas.faixaDoTamanho(g.escala())]++;
				faixaBracos[Genomas.faixaDosBracos(g.bracos().size())]++;
				faixaMassa[Genomas.faixaDaMassa(g.massa())]++;
				int tu = g.tumores().size();
				faixaTumores[tu == 0 ? 0 : tu <= 3 ? 1 : tu <= 7 ? 2 : 3]++;
				if (g.temperamento() == Temperamento.SILENCIOSA) {
					silenciosas++;
				}
				tentativas += e.tentativas();
			}
			tamanho[j] /= n;
			tumores[j] /= n;
			bracos[j] /= n;
			massa[j] /= n;
			gigantes[j] = pct(faixaTamanho[4], n);
			b.append(String.format(Locale.ROOT, "  N%d: o tamanho %.3f, os braços %.2f, os tumores %.2f, a massa %.3f; as gigantes %.2f%%; o tamanho por faixa %s;"
					+ " os braços por faixa %s; a massa %s; os tumores %s; as silenciosas %.2f%%; as candidatas %.2f por escolha%n", noite, tamanho[j],
					bracos[j], tumores[j], massa[j], gigantes[j], pcts(faixaTamanho, n), pcts(faixaBracos, n), pcts(faixaMassa, n),
					pcts(faixaTumores, n), pct(silenciosas, n), tentativas / (double) n));
			for (int[] faixas : new int[][] {faixaTamanho, faixaBracos, faixaMassa, faixaTumores}) {
				for (int k : faixas) {
					if (k == 0 || k == n) {
						fora.add("N" + noite + ": uma faixa em 0% ou 100%: " + pcts(faixas, n));
					}
				}
			}
			if (noite <= 2) {
				assertEquals(0, silenciosas, "a silenciosa na noite " + noite);
			} else {
				double s = pct(silenciosas, n);
				assertTrue(s >= 5 && s <= 12, "a silenciosa na noite " + noite + ": " + s);
			}
		}
		System.out.print(b);
		assertTrue(fora.isEmpty(), String.join("\n", fora));
		// a média sobe da N1 à N30 (e fica da N30 em diante)
		int n1 = 0;
		int n30 = 7;
		assertTrue(tamanho[n30] > tamanho[n1] + 0.04, "o tamanho não cresceu: " + tamanho[n1] + " -> " + tamanho[n30]);
		assertTrue(bracos[n30] > bracos[n1] + 0.5, "os braços não cresceram: " + bracos[n1] + " -> " + bracos[n30]);
		assertTrue(tumores[n30] > tumores[n1] + 1.0, "os tumores não cresceram: " + tumores[n1] + " -> " + tumores[n30]);
		assertTrue(gigantes[n30] > 2 * gigantes[n1], "as gigantes não ficaram mais comuns: " + gigantes[n1] + " -> " + gigantes[n30]);
		for (int j = 1; j <= n30; j++) {
			assertTrue(tamanho[j] >= tamanho[j - 1] - 0.005, "o tamanho caiu da N" + noites[j - 1] + " à N" + noites[j]);
			assertTrue(bracos[j] >= bracos[j - 1] - 0.03, "os braços caíram da N" + noites[j - 1] + " à N" + noites[j]);
		}
		assertEquals(tamanho[n30], tamanho[8], 0.01, "da N30 em diante, o mesmo peso");
	}

	static String pcts(int[] k, int n) {
		StringBuilder b = new StringBuilder("[");
		for (int i = 0; i < k.length; i++) {
			b.append(String.format(Locale.ROOT, "%s%.1f", i > 0 ? " " : "", pct(k[i], n)));
		}
		return b.append("]").toString();
	}

	// ---------------------------------------------------------------- V2.46: os filtros do contexto

	@Test
	void osFiltrosDoContexto() {
		Map<String, Predicate<Genoma>> filtros = new HashMap<>();
		filtros.put("a que escala", Assinaturas.ESCALA);
		filtros.put("a que cava", Assinaturas.CAVA);
		filtros.put("sem gigantes", Assinaturas.SEM_GIGANTES);
		filtros.put("a pegada até 1,5", Assinaturas.pegadaAte(1.5));
		StringBuilder b = new StringBuilder("[variedade] os filtros do contexto (1.000 escolhas cada, a noite 10, com a memória):");
		for (Map.Entry<String, Predicate<Genoma>> f : filtros.entrySet()) {
			Memoria m = new Memoria();
			Map<Folga, Integer> folgas = new EnumMap<>(Folga.class);
			Random r = new Random(SORTEIO + 7);
			for (int i = 0; i < 1_000; i++) {
				Escolha e = Assinaturas.escolher(r.nextLong(), 10, m, f.getValue());
				assertTrue(f.getValue().test(e.genoma()), f.getKey() + ": a escolhida não passa no filtro");
				m.viu(e.assinatura());
				folgas.merge(e.folga(), 1, Integer::sum);
			}
			assertEquals(0, (int) folgas.getOrDefault(Folga.CONTEXTO, 0), f.getKey() + ": " + folgas);
			b.append(' ').append(f.getKey()).append(' ').append(folgas).append(';');
		}
		System.out.println(b);
		// o contexto impossível: a escolha devolve a melhor com a folga dita
		Escolha e = Assinaturas.escolher(42L, 10, null, g -> false);
		assertEquals(Folga.CONTEXTO, e.folga());
	}

	/** A pegada e o alcance (V2.47 e V2.48): as faixas medidas. */
	@Test
	void aPegadaEOAlcance() {
		List<Genoma> gs = amostra(AMOSTRA, SORTEIO + 8);
		ToIntFunction<Float> meio = x -> Math.round(x * 10);
		float menor = Float.MAX_VALUE;
		float maior = 0;
		float menorAlcance = Float.MAX_VALUE;
		float maiorAlcance = 0;
		int ate15 = 0;
		for (Genoma g : gs) {
			menor = Math.min(menor, g.pegada());
			maior = Math.max(maior, g.pegada());
			menorAlcance = Math.min(menorAlcance, g.alcance());
			maiorAlcance = Math.max(maiorAlcance, g.alcance());
			if (g.pegada() <= 1.5F) {
				ate15++;
			}
			assertTrue(meio.applyAsInt(g.alcance()) >= 7, "o alcance " + g.alcance());
		}
		System.out.printf(Locale.ROOT, "[variedade] a pegada de %.2f a %.2f blocos (até 1,5: %.1f%%); o alcance de %.2f a %.2f blocos%n", menor, maior,
				pct(ate15, AMOSTRA), menorAlcance, maiorAlcance);
	}
}
