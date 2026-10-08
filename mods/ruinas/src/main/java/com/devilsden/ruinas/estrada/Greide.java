package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O GREIDE de uma rodovia: a altura do asfalto ao longo dela (o nome vem da engenharia de estradas).
 * Pedido do dono (04/10/2026): a estrada se adapta ao terreno, com ponte ou aterro, sem bloco
 * "voando".
 *
 * O perfil da rodovia inteira é calculado de uma vez, na primeira vez que um chunk pergunta:
 * 1. o chão é medido no meio da pista a cada PASSO blocos, no máximo. É o terreno "cru", sem as
 *    crateras e as ravinas, que vêm depois e a estrada atravessa por cima;
 * 2. cada medida vira a MEDIANA das 5 em volta (cerca de 80 blocos). Some o vale estreito (até 32
 *    blocos), onde a estrada passa de ponte, e o morrote estreito, onde ela corta;
 * 3. o perfil é a média dessas medianas numa janela de ±JANELA blocos, com mais peso no meio;
 * 4. perto de cada ponta, soma a diferença até a altura do povoado, sumindo até PONTA blocos. A
 *    altura do povoado é a mesma para todas as estradas que chegam nele: o cruzamento não fica com
 *    degrau;
 * 5. a subida nunca passa de INCLINACAO_MAXIMA (1 bloco a cada 3 andados): onde o terreno é mais
 *    íngreme, a estrada corta o morro ou passa de ponte, em vez de virar escada.
 * Entre duas medidas, a altura vai em linha reta. Esse é o greide BASE (o nível 0: só o chão e os povoados).
 *
 * AS COTAS DAS PASSAGENS DE NÍVEL (o ajuste do dono de 07/10/2026, antes do M4A2: o trilho sem lombada; proposta do agente):
 * "a infraestrutura mais rígida manda". Numa passagem de nível, quem decide a altura é o perfil do trilho (PerfilDoTrilho:
 * a subida de 1 em 40, as retas longas), e a rodovia vai ao encontro dele: o greide FINAL é o base com as COTAS, cada uma
 * um trecho plano [s0, s1] na altura do trilho, com a rampa de volta ao greide base. Ordem e dono, sem ciclo (crítica 3.2):
 * - o perfil do trilho só lê o greide BASE das rodovias (alturaBase, do pacote): o nível 0;
 * - as cotas saem do perfil do trilho, num lugar só (PerfilDoTrilho.cotas), e entram aqui ANTES de qualquer um ler o
 *   greide final da rodovia: o perfil final é calculado de uma vez, com elas, e guardado (ligarCotas recusa ligar depois);
 * - todo o resto (a Estrada, as placas, os postes, a cancela, os carros, as plantas) lê o greide FINAL (altura).
 * Na cota a rodovia fica plana e sem laje (o bloco inteiro do asfalto: o trilho embutido nele); fora dela, cada ponto fica
 * a até RAMPA_DA_PASSAGEM·d da cota (d, a distância até ela), e a rampa acaba onde o greide base entra nesse cone (a até
 * ALCANCE_DA_RAMPA blocos). A subida máxima (1 em 3) continua valendo: o cone sobe menos que ela.
 *
 * Conta pura: o chão vem de fora (no jogo, a altura do terreno pelo gerador de chunks; nos testes,
 * uma função qualquer). O perfil de cada rodovia fica guardado.
 */
public final class Greide {
	/**
	 * ⛑ 04/10/2026 — cada medida do chão cru custa ~2 ms (o gerador calcula a coluna inteira; medido
	 * no jogo, 266 medidas em 513 ms). A cada 8 blocos, uma rodovia de 2 km custava 0,5 s de geração;
	 * a cada 16, metade. A subida máxima e a média já deixam o perfil suave.
	 */
	public static final int PASSO = 16;
	static final int MEIA_MEDIANA = 2;
	static final int JANELA = 32;
	static final double PONTA = 40;
	/** A subida máxima: 1 bloco para cada 3 andados (com as lajes, meio bloco a cada 1,5). */
	public static final double INCLINACAO_MAXIMA = 1.0 / 3;
	/** Mais perfis guardados que isto, e a lista recomeça (cada um tem ~4 KB). */
	private static final int GUARDADOS = 4096;
	/**
	 * As cotas das passagens de nível (o ajuste do dono de 07/10/2026; proposta do agente): a rodovia sobe ou desce até isto
	 * (blocos) em cada ponto do trecho plano para encontrar o trilho.
	 */
	public static final double AJUSTE_NA_PASSAGEM = 3;
	/** A rampa da rodovia até a cota: no máximo isto por bloco (1 em 4, abaixo da subida máxima de 1 em 3). */
	public static final double RAMPA_DA_PASSAGEM = 0.25;
	/** A rampa acaba (o greide base entra no cone dela) a até isto (blocos) de cada ponta da cota; senão, a cota não cabe. */
	public static final double ALCANCE_DA_RAMPA = 48;
	/**
	 * A cota fica no bloco inteiro do asfalto, longe do arredondamento: o greide em (topo do asfalto − 1) + isto, com a fração
	 * abaixo de 0,5 (sem laje: Estrada.pista).
	 */
	public static final double NO_BLOCO = 0.25;

	/** A altura do bloco do topo do chão em (x, z). */
	@FunctionalInterface
	public interface Chao {
		int em(int x, int z);
	}

	/** Uma cota da rodovia (a passagem de nível): de s0 a s1 (estações dela) o greide fica plano em 'altura'. */
	public record Cota(double s0, double s1, double altura) {
	}

	/** Quem dá as cotas de uma rodovia (PerfilDoTrilho.cotas: as passagens de nível dos trilhos que a cruzam), na ordem de aceitar. */
	@FunctionalInterface
	public interface Cotas {
		List<Cota> daRodovia(Trecho t);
	}

	private final Chao chao;
	/** O greide base de cada rodovia (as alturas em estações iguais): o nível 0, o que o perfil do trilho lê. */
	private final Map<Long, double[]> perfis = new ConcurrentHashMap<>();
	/** O greide final ({estações, alturas}, com as cotas), ou o vazio quando a rodovia não tem cota (vale o base). */
	private final Map<Long, double[][]> finais = new ConcurrentHashMap<>();
	private final Map<Long, Double> nos = new ConcurrentHashMap<>();
	/** O dono das cotas (null: nenhuma) e se algum greide final já saiu (depois disso, ninguém liga as cotas: crítica 3.2). */
	private volatile Cotas cotas;
	private final AtomicBoolean perguntado = new AtomicBoolean();

	public Greide(Chao chao) {
		this.chao = chao;
	}

	/**
	 * Liga o dono das cotas (o PerfilDoTrilho do mundo), uma vez, antes de qualquer um pedir o greide final de uma rodovia:
	 * o perfil guardado sem as cotas e o fixado depois dariam alturas diferentes conforme a ordem dos chunks (crítica 3.2).
	 */
	public synchronized void ligarCotas(Cotas dono) {
		if (this.cotas != null) {
			throw new IllegalStateException("as cotas deste greide já têm dono");
		}
		if (this.perguntado.get()) {
			throw new IllegalStateException("o greide final de uma rodovia já saiu sem as cotas (crítica 3.2)");
		}
		this.cotas = dono;
	}

	/**
	 * A altura do asfalto (o y do bloco, com fração) na estação 's' do trecho: o greide FINAL, com as cotas das passagens de
	 * nível. A RUA de vila é curta (de uma esquina à outra) e vai em linha reta entre as alturas das duas esquinas, que a
	 * planta da vila já combinou entre si (fixarAltura): não mede o chão.
	 */
	public double altura(Trecho t, double s) {
		if (t.rua()) {
			return this.alturaDaRua(t, s);
		}
		double[][] f = this.finalDe(t);
		return f == null ? this.alturaBase(t, s) : interpolar(f[0], f[1], s);
	}

	/**
	 * O greide BASE na estação (o nível 0: o chão e os povoados, sem as cotas). Só o perfil do trilho lê este: é dele que as
	 * cotas saem (sem ciclo). Na rua, o mesmo da altura.
	 */
	double alturaBase(Trecho t, double s) {
		if (t.rua()) {
			return this.alturaDaRua(t, s);
		}
		double[] h = this.perfil(t);
		int n = h.length - 1;
		double k = Math.max(0, Math.min(n, s / t.comprimento() * n));
		int k0 = Math.min(n - 1, (int) Math.floor(k));
		return h[k0] + (h[k0 + 1] - h[k0]) * (k - k0);
	}

	private double alturaDaRua(Trecho t, double s) {
		double u = Math.max(0, Math.min(1, s / t.comprimento()));
		return this.alturaDoNo(t.a()) + (this.alturaDoNo(t.b()) - this.alturaDoNo(t.a())) * u;
	}

	/**
	 * A rodovia (o greide base) alcança a cota v no trecho [s0, s1]? Em cada ponto do trecho o base fica a até
	 * AJUSTE_NA_PASSAGEM de v, e dos dois lados a rampa acaba (o base entra no cone de RAMPA_DA_PASSAGEM) a até
	 * ALCANCE_DA_RAMPA, dentro da rodovia. A conta do lado da rodovia (finalDe) é a mesma: a cota que cabe aqui entra lá.
	 */
	boolean alcanca(Trecho t, double s0, double s1, double v) {
		double l = t.comprimento();
		if (s0 < 0 || s1 > l) {
			return false;
		}
		for (double s = s0;; s = Math.min(s1, s + 1)) {
			if (Math.abs(this.alturaBase(t, s) - v) > AJUSTE_NA_PASSAGEM + 1e-9) {
				return false;
			}
			if (s >= s1) {
				break;
			}
		}
		java.util.function.DoubleUnaryOperator base = s -> this.alturaBase(t, s);
		return !Double.isNaN(rampa(base, s0, s1, v, -1, l)) && !Double.isNaN(rampa(base, s0, s1, v, 1, l));
	}

	/**
	 * Quantos blocos depois da ponta da cota (do lado 'lado': −1 antes de s0, 1 depois de s1) o greide h entra no cone dela
	 * (|h − v| ≤ RAMPA_DA_PASSAGEM·d), de bloco em bloco até ALCANCE_DA_RAMPA; NaN se não entra ou se sai da rodovia antes.
	 */
	static double rampa(java.util.function.DoubleUnaryOperator h, double s0, double s1, double v, int lado, double comprimento) {
		for (int d = 0; d <= ALCANCE_DA_RAMPA; d++) {
			double s = lado < 0 ? s0 - d : s1 + d;
			if (s < 0 || s > comprimento) {
				return Double.NaN;
			}
			if (Math.abs(h.applyAsDouble(s) - v) <= RAMPA_DA_PASSAGEM * d + 1e-9) {
				return d;
			}
		}
		return Double.NaN;
	}

	/**
	 * O greide final da rodovia ({estações, alturas}), ou null se ela não tem cota (vale o base). Calculado uma vez, com as
	 * cotas que o dono der ("get, calcular fora, putIfAbsent": o dono pede o perfil dos trilhos, que pede o greide BASE).
	 */
	private double[][] finalDe(Trecho t) {
		double[][] guardado = this.finais.get(t.semente());
		if (guardado == null) {
			this.perguntado.set(true);
			Cotas dono = this.cotas;
			List<Cota> lista = dono == null ? List.of() : dono.daRodovia(t);
			double[][] f = lista.isEmpty() ? new double[0][] : this.comCotas(t, lista);
			if (this.finais.size() > GUARDADOS) {
				this.finais.clear();
			}
			double[][] antes = this.finais.putIfAbsent(t.semente(), f);
			guardado = antes != null ? antes : f;
		}
		return guardado.length == 0 ? null : guardado;
	}

	/**
	 * O greide base com as cotas, na ordem dada (a de mais prioridade primeiro). Cada cota entra se cabe com as já aceitas
	 * (entre os trechos planos de duas, a diferença sobe no cone: |v1 − v2| ≤ RAMPA_DA_PASSAGEM·distância) e se a rampa dela
	 * acaba dos dois lados (rampa); então o trecho plano fica em v, e cada ponto da rampa (de bloco em bloco) fica preso no
	 * cone em volta dele. A que não cabe fica de fora (o trilho chega na pista pela rampa do ObrasDoTrilho, a de antes).
	 */
	private double[][] comCotas(Trecho t, List<Cota> lista) {
		double[] base = this.perfil(t);
		int n = base.length - 1;
		double l = t.comprimento();
		TreeMap<Double, Double> pontos = new TreeMap<>();
		for (int i = 0; i <= n; i++) {
			pontos.put(i == n ? l : i * l / n, base[i]);
		}
		List<Cota> aceitas = new ArrayList<>();
		for (Cota c : lista) {
			boolean cabe = c.s0() >= 0 && c.s1() <= l && c.s0() <= c.s1();
			for (Cota a : aceitas) {
				double d = Math.max(0, Math.max(a.s0() - c.s1(), c.s0() - a.s1()));
				cabe &= Math.abs(a.altura() - c.altura()) <= RAMPA_DA_PASSAGEM * d + 1e-9;
			}
			if (!cabe) {
				continue;
			}
			java.util.function.DoubleUnaryOperator atual = s -> interpolar(pontos, s);
			double antes = rampa(atual, c.s0(), c.s1(), c.altura(), -1, l);
			double depois = rampa(atual, c.s0(), c.s1(), c.altura(), 1, l);
			if (Double.isNaN(antes) || Double.isNaN(depois)) {
				continue;
			}
			// as estações da rampa e do trecho plano, de bloco em bloco, com a altura de agora; depois, o cone
			List<double[]> novos = new ArrayList<>();
			for (double s = c.s0() - antes;; s = Math.min(c.s1() + depois, s + 1)) {
				novos.add(new double[] {s, interpolar(pontos, s)});
				if (s >= c.s1() + depois) {
					break;
				}
			}
			for (double s : new double[] {c.s0(), c.s1()}) {
				novos.add(new double[] {s, interpolar(pontos, s)});
			}
			for (double[] p : novos) {
				pontos.put(p[0], p[1]);
			}
			// toda estação da rampa e do trecho plano (as novas e as do base que caem ali) fica no cone
			for (Map.Entry<Double, Double> e : pontos.subMap(c.s0() - antes, true, c.s1() + depois, true).entrySet()) {
				double d = Math.max(0, Math.max(c.s0() - e.getKey(), e.getKey() - c.s1()));
				double cone = RAMPA_DA_PASSAGEM * d;
				e.setValue(Math.max(c.altura() - cone, Math.min(c.altura() + cone, e.getValue())));
			}
			aceitas.add(c);
		}
		double[][] f = new double[2][pontos.size()];
		int k = 0;
		for (Map.Entry<Double, Double> e : pontos.entrySet()) {
			f[0][k] = e.getKey();
			f[1][k] = e.getValue();
			k++;
		}
		return f;
	}

	/** O valor em s pela tabela (s, v), em linha reta entre as estações; preso nas pontas. */
	static double interpolar(double[] s, double[] v, double estacao) {
		int n = s.length;
		if (estacao <= s[0]) {
			return v[0];
		}
		if (estacao >= s[n - 1]) {
			return v[n - 1];
		}
		int i = Arrays.binarySearch(s, estacao);
		if (i >= 0) {
			return v[i];
		}
		i = -i - 2;
		return v[i] + (v[i + 1] - v[i]) * (estacao - s[i]) / (s[i + 1] - s[i]);
	}

	private static double interpolar(TreeMap<Double, Double> pontos, double s) {
		Map.Entry<Double, Double> a = pontos.floorEntry(s);
		Map.Entry<Double, Double> b = pontos.ceilingEntry(s);
		if (a == null) {
			return b.getValue();
		}
		if (b == null || b.getKey().equals(a.getKey())) {
			return a.getValue();
		}
		return a.getValue() + (b.getValue() - a.getValue()) * (s - a.getKey()) / (b.getKey() - a.getKey());
	}

	/** O chão cru (sem crateras nem ravinas) no meio da pista, na estação 's'. */
	public int chaoNoMeio(Trecho t, double s) {
		double[] p = Povoados.pontoNaEstacao(t, s);
		return this.chao.em((int) Math.floor(p[0]), (int) Math.floor(p[1]));
	}

	/** O chão cru em (x, z). */
	public int chaoEm(int x, int z) {
		return this.chao.em(x, z);
	}

	/**
	 * Fixa a altura de uma esquina (ou de um povoado), antes de qualquer rua perguntar. A planta da
	 * vila combina as alturas das esquinas vizinhas e as grava aqui.
	 */
	public void fixarAltura(Povoado no, double altura) {
		this.nos.put(no.semente(), altura);
	}

	/** A altura de um povoado: a mediana do chão no centro e em 8 pontos a 16 blocos dele. */
	public double alturaDoNo(Povoado p) {
		return this.nos.computeIfAbsent(p.semente(), chave -> {
			int[] v = new int[9];
			v[0] = this.chao.em(p.x(), p.z());
			for (int i = 0; i < 8; i++) {
				double angulo = i * Math.PI / 4;
				v[i + 1] = this.chao.em(p.x() + (int) Math.round(16 * Math.cos(angulo)), p.z() + (int) Math.round(16 * Math.sin(angulo)));
			}
			Arrays.sort(v);
			return (double) v[4];
		});
	}

	private double[] perfil(Trecho t) {
		if (this.perfis.size() > GUARDADOS) {
			this.perfis.clear();
		}
		return this.perfis.computeIfAbsent(t.semente(), chave -> this.calcular(t));
	}

	/** O perfil do trecho: a altura em n + 1 estações igualmente espaçadas, da ponta 'a' à ponta 'b'. */
	double[] calcular(Trecho t) {
		double comprimento = t.comprimento();
		int n = Math.max(1, (int) Math.ceil(comprimento / PASSO));
		double passo = comprimento / n;
		int alcance = JANELA / PASSO;
		int borda = MEIA_MEDIANA + alcance;

		// 1. o chão cru em cada estação; antes do começo e depois do fim, o espelho do outro lado da
		// ponta (2 × ponta − simétrica): uma subida continua subida, e a média não "atrasa" na ponta.
		double[] chaoCru = new double[n + 1 + 2 * borda];
		for (int i = 0; i <= n; i++) {
			chaoCru[i + borda] = this.chaoNoMeio(t, i * passo);
		}
		for (int j = 1; j <= borda; j++) {
			chaoCru[borda - j] = 2 * chaoCru[borda] - chaoCru[borda + Math.min(n, j)];
			chaoCru[borda + n + j] = 2 * chaoCru[borda + n] - chaoCru[borda + n - Math.min(n, j)];
		}

		// 2. a mediana das 7 em volta (índice i + alcance ↔ estação i)
		double[] mediana = new double[n + 1 + 2 * alcance];
		double[] janela = new double[2 * MEIA_MEDIANA + 1];
		for (int i = -alcance; i <= n + alcance; i++) {
			for (int j = -MEIA_MEDIANA; j <= MEIA_MEDIANA; j++) {
				janela[j + MEIA_MEDIANA] = chaoCru[i + j + borda];
			}
			Arrays.sort(janela);
			mediana[i + alcance] = janela[MEIA_MEDIANA];
		}

		// 3. a média das medianas, com peso maior no meio
		double[] h = new double[n + 1];
		for (int i = 0; i <= n; i++) {
			double soma = 0;
			double pesos = 0;
			for (int j = -alcance; j <= alcance; j++) {
				double peso = 1 - Math.abs(j) / (alcance + 1.0);
				soma += peso * mediana[i + j + alcance];
				pesos += peso;
			}
			h[i] = soma / pesos;
		}

		// 4. as pontas puxadas para a altura dos povoados
		double ha = this.alturaDoNo(t.a());
		double hb = this.alturaDoNo(t.b());
		double inicio = h[0];
		double fim = h[n];
		for (int i = 0; i <= n; i++) {
			double s = i * passo;
			h[i] += (ha - inicio) * (1 - suave(s / PONTA)) + (hb - fim) * (1 - suave((comprimento - s) / PONTA));
		}

		// 5. a subida limitada, com as pontas presas na altura dos povoados. As voltas de ida e de
		// volta corrigem uma o que a outra deixou.
		double degrau = INCLINACAO_MAXIMA * passo;
		h[0] = ha;
		h[n] = hb;
		for (int volta = 0; volta < 4; volta++) {
			for (int i = 1; i < n; i++) {
				h[i] = Math.max(h[i - 1] - degrau, Math.min(h[i - 1] + degrau, h[i]));
			}
			for (int i = n - 1; i > 0; i--) {
				h[i] = Math.max(h[i + 1] - degrau, Math.min(h[i + 1] + degrau, h[i]));
			}
		}
		return h;
	}

	/** 0 em u ≤ 0, 1 em u ≥ 1, e uma curva suave entre os dois. */
	static double suave(double u) {
		double c = Math.max(0, Math.min(1, u));
		return c * c * (3 - 2 * c);
	}
}
