package com.devilsden.ruinas.cidade;

import java.util.function.Supplier;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * A VARANDA LARGA DA CASA (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026; a lista §3.14, quintal_e_varanda, CO 36 ◆; ⚑ proposta do
 * agente, para o dono julgar nas fotos): o único gancho da frente 3D nas Ruínas, o mínimo que a linha pede. A varanda de hoje (o
 * Arquiteto.casa: os dois pilares e a laje de telha sobre a porta, em 35% das casas com o quintal da frente de 2 ou mais) é só o abrigo da
 * porta, e ali é o caminho; a LARGA corre a fachada inteira: a laje de telha (TELHA_LAJE) no y 3, na fileira do quintal colada na fachada,
 * presa na parede da fachada (só onde ela ficou de pé no y 3 ou no 4), com os pilares (PILAR, do y 1 ao 2) nas pontas de cada trecho, ao
 * lado da porta (o caminho dela fica livre) e a cada 3. As células dos lados da porta, debaixo da laje, recebem a cadeira, a rede e a
 * churrasqueira da decoração (que lê o Volume: o CHAO embaixo e a TELHA_LAJE em cima).
 * <p>
 * Depois de TODO o estrago e de todo o sorteio do prédio (o Arquiteto o chama por último, depois do Obras3R), com o sal próprio: o desenho
 * cru e o sorteio do estrago ficam os de antes, e só as células da varanda mudam (a prova do limite). Na regra de antes (naRegraDeAntes, o
 * RegraDa3D da decoração a liga junto) e no mundo sem a parte 3, nada daqui; no prédio que a queda de avião pegou, nada (como a 3R).
 */
public final class Varandas3D {
	/** O sal da varanda larga (único no SaisTest). */
	public static final long SAL_DA_VARANDA = 0x3D3D_7A2A_DA00_3D02L;
	static final long C_VARANDA = 3300, C_PASSO = 3301;
	/** A chance da varanda larga na casa com o quintal da frente de 2 ou mais (⚑ proposta). */
	public static final double VARANDA_LARGA = 0.30;
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private Varandas3D() {
	}

	/** A conta feita na regra de antes da varanda larga (a planta e o Volume pedidos aqui dentro têm de ser novos: o Rodovias guarda). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A varanda larga vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}

	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DA_VARANDA ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** A casa sorteou a varanda larga (fora da 3D, nunca)? O desenho ainda pode recusar (o quintal raso, a fachada caída). */
	public static boolean sorteada(Predio p) {
		return ativa() && p.tipo() == Predio.Tipo.CASA && dado(p.semente(), 0, C_VARANDA) < VARANDA_LARGA;
	}

	private static boolean vazia(Peca e) {
		return e == Peca.AR || e == Peca.NADA;
	}

	/** O Volume girado lido no quadro do desenho de frente para o norte. */
	private record Quadro(Volume v, Predio p, int w0, int d0) {
		Peca em(int x, int y, int z) {
			if (x < 0 || z < 0 || x >= this.w0 || z >= this.d0) {
				return Peca.NADA;
			}
			int[] c = Obras3R.girar(this.p, this.w0, this.d0, x, z);
			return this.v.em(c[0], y, c[1]);
		}

		void por(int x, int y, int z, Peca peca) {
			int[] c = Obras3R.girar(this.p, this.w0, this.d0, x, z);
			this.v.por(c[0], y, c[1], peca, Obras3R.voltas(this.p));
		}
	}

	/**
	 * A VARANDA LARGA, depois de todo o estrago (no Volume girado): acha a fachada pelo contorno do corpo (a BASE do y 0 na coluna do meio, de
	 * 2 a 4 da frente do lote) e a porta (o vão no meio dela); na fileira do quintal colada na fachada, os trechos onde o chão é o CHAO, o y 1
	 * ao 3 estão livres (ou têm a varanda pequena de hoje) e a fachada segura a laje (sólida no y 3 ou no 4); em cada trecho de 3 ou mais, a
	 * laje de telha no y 3 e os pilares do y 1 ao 2 (as pontas, os lados da porta e a cada 3, nunca no caminho da porta). Devolve o Volume.
	 */
	static Volume depoisDoEstrago(Volume v, Predio p) {
		if (!sorteada(p)) {
			return v;
		}
		int[] wd = Obras3R.medidas(p);
		Quadro q = new Quadro(v, p, wd[0], wd[1]);
		int cx = q.w0() / 2;
		int bz0 = -1;
		for (int z = 1; z <= Math.min(4, q.d0() - 2) && bz0 < 0; z++) {
			if (q.em(cx, 0, z) == Peca.BASE) {
				bz0 = z;
			}
		}
		if (bz0 < 2) {
			return v;
		}
		int bx0 = -1;
		int bx1 = -1;
		for (int x = 0; x < q.w0(); x++) {
			if (q.em(x, 0, bz0) == Peca.BASE) {
				bx0 = bx0 < 0 ? x : bx0;
				bx1 = x;
			}
		}
		if (bx0 < 0 || bx1 - bx0 < 4) {
			return v;
		}
		int meio = (bx0 + bx1) / 2;
		if (!vazia(q.em(meio, 1, bz0)) || !vazia(q.em(meio, 2, bz0))) {
			// a porta não está no meio da fachada (o estrago a fechou, ou a fachada caiu): sem varanda
			return v;
		}
		boolean larga = vazia(q.em(meio + 1, 1, bz0)) && vazia(q.em(meio + 1, 2, bz0));
		int xa = meio - 1;
		int xb = meio + (larga ? 2 : 1);
		int zv = bz0 - 1;
		// os cartazes colados da 3R (a célula de ar colada na parede: a lista à parte do Volume) ficam: a varanda não cobre a célula deles
		java.util.Set<Long> colados = new java.util.HashSet<>();
		for (Volume.Marca m : v.colados()) {
			colados.add(((long) m.x() << 40) ^ ((long) m.y() << 20) ^ m.z());
		}
		boolean[] serve = new boolean[q.w0()];
		for (int x = bx0; x <= bx1; x++) {
			boolean chao = q.em(x, 0, zv) == Peca.CHAO;
			boolean livre = true;
			int[] c = Obras3R.girar(p, q.w0(), q.d0(), x, zv);
			for (int y = 1; y <= 3; y++) {
				Peca e = q.em(x, y, zv);
				livre &= vazia(e) || e == Peca.PILAR && y <= 2 && (x == xa || x == xb) || e == Peca.TELHA_LAJE && y == 3;
				livre &= !colados.contains(((long) c[0] << 40) ^ ((long) y << 20) ^ c[1]);
			}
			boolean segura = q.em(x, 3, bz0).solida() || q.em(x, 4, bz0).solida();
			serve[x] = chao && livre && segura;
		}
		for (int a = bx0; a <= bx1; a++) {
			if (!serve[a]) {
				continue;
			}
			int b = a;
			while (b + 1 <= bx1 && serve[b + 1]) {
				b++;
			}
			if (b - a >= 2) {
				trecho(q, a, b, zv, meio, larga ? meio + 1 : meio, xa, xb);
			}
			a = b;
		}
		return v;
	}

	/** Um trecho da varanda: a laje no y 3 de a até b e os pilares (as pontas, os lados da porta dentro do trecho, a cada 3), fora da porta. */
	private static void trecho(Quadro q, int a, int b, int zv, int porta0, int porta1, int xa, int xb) {
		java.util.TreeSet<Integer> pilares = new java.util.TreeSet<>();
		pilares.add(a);
		pilares.add(b);
		if (xa >= a && xa <= b) {
			pilares.add(xa);
		}
		if (xb >= a && xb <= b) {
			pilares.add(xb);
		}
		// a cada 3, de cada ponta para dentro (sem passar do lado da porta)
		for (int x = a + 3; x < b - 1; x += 3) {
			pilares.add(x);
		}
		pilares.removeIf(x -> x >= porta0 && x <= porta1);
		// dois pilares colados viram um (o vão de 1 entre eles fica, o de 0 não)
		java.util.List<Integer> l = new java.util.ArrayList<>(pilares);
		for (int k = l.size() - 2; k >= 0; k--) {
			if (l.get(k + 1) - l.get(k) == 1 && l.get(k) != a && l.get(k + 1) != b && l.get(k) != xa && l.get(k + 1) != xb) {
				l.remove(k + 1);
			}
		}
		for (int x = a; x <= b; x++) {
			q.por(x, 3, zv, Peca.TELHA_LAJE);
		}
		for (int x : l) {
			for (int y = 1; y <= 2; y++) {
				q.por(x, y, zv, Peca.PILAR);
			}
		}
	}
}
