package com.devilsden.ruinas.estrada;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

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
 * Entre duas medidas, a altura vai em linha reta.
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

	/** A altura do bloco do topo do chão em (x, z). */
	@FunctionalInterface
	public interface Chao {
		int em(int x, int z);
	}

	private final Chao chao;
	private final Map<Long, double[]> perfis = new ConcurrentHashMap<>();
	private final Map<Long, Double> nos = new ConcurrentHashMap<>();

	public Greide(Chao chao) {
		this.chao = chao;
	}

	/**
	 * A altura do asfalto (o y do bloco, com fração) na estação 's' do trecho. A RUA de vila é curta
	 * (de uma esquina à outra) e vai em linha reta entre as alturas das duas esquinas, que a planta da
	 * vila já combinou entre si (fixarAltura): não mede o chão.
	 */
	public double altura(Trecho t, double s) {
		if (t.rua()) {
			double u = Math.max(0, Math.min(1, s / t.comprimento()));
			return this.alturaDoNo(t.a()) + (this.alturaDoNo(t.b()) - this.alturaDoNo(t.a())) * u;
		}
		double[] h = this.perfil(t);
		int n = h.length - 1;
		double k = Math.max(0, Math.min(n, s / t.comprimento() * n));
		int k0 = Math.min(n - 1, (int) Math.floor(k));
		return h[k0] + (h[k0 + 1] - h[k0]) * (k - k0);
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
