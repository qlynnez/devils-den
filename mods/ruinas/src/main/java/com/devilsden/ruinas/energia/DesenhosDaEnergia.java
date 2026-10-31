package com.devilsden.ruinas.energia;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SplittableRandom;

import com.devilsden.ruinas.industria.Desenhos;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * OS DESENHOS DA ENERGIA (a atualização de variação, a frente 1E, 17/10/2026; o plano da variação §5.4 C e D; tudo proposta do agente), numa
 * Obra (u ao longo da frente, v o fundo, v = 0 o portão; y = 0 o chão):
 * <ul>
 * <li>a SUBESTAÇÃO DA METRÓPOLE (GRANDE): o desenho da subestação da indústria (o lote SUBESTACAO: o cascalho, o alambrado, os
 * transformadores, os pórticos e a torre) em variações: o tamanho, de 2 a 4 transformadores, 1 ou 2 pórticos, a casa de comando de um lado
 * ou do outro, 1 ou 2 torres de chegada no fundo (a primeira recebe a linha);</li>
 * <li>a SUBESTAÇÃO DA VILA: as 3 formas da subestação da planta (Desenhos.subestacaoPequena: a cabine, o pátio de alambrado, o H de dois
 * postes) vezes o porte (pequeno, grande) e o lado (espelhada): 12 desenhos, a forma (com o porte) em 6.</li>
 * </ul>
 * As torres da linha são o TorresDaLinha (a mesma torre: Desenhos.corpoDaTorre e bracosDaTorre). Sem palavra, sem pictograma, sem fogo.
 */
public final class DesenhosDaEnergia {
	/** A altura da obra das subestações (a torre de chegada mais alta, 28, com o mastro e a ponta, cabe). */
	static final int ALTURA = 40;

	/**
	 * O desenho de uma subestação: a obra, onde a linha chega (as pontas {u, y, v}, a primeira a do para-raios quando há), a FORMA (o nome
	 * da catraca da repetição: a forma e o porte na vila; na metrópole, os transformadores, os pórticos e as torres), a descrição e o u do
	 * portão (no meio da frente).
	 */
	public record Desenho(Obra.Pronta obra, List<int[]> chegada, String forma, String descricao, int portao) {
	}

	private DesenhosDaEnergia() {
	}

	/** A subestação da cidade: a GRANDE na metrópole, a pequena (as 3 formas × o porte × o lado) na vila. */
	public static Desenho subestacao(boolean metropole, long semente, double estado) {
		return metropole ? grande(semente, estado) : daVila(semente, estado);
	}

	/** As formas da vila e a chance de cada uma (o terço de cada; o porte e o lado meio a meio): nenhuma das 6 passa de ~17%. */
	static Desenho daVila(long semente, double estado) {
		SplittableRandom r = new SplittableRandom(semente);
		Desenhos.FormaDaSubestacao f = Desenhos.FormaDaSubestacao.values()[r.nextInt(3)];
		int porte = r.nextInt(2);
		boolean espelhada = r.nextBoolean();
		int[] t = Desenhos.tamanho(f, porte);
		// a obra com 2 de folga em volta (o cascalho e a cerca leve da área)
		int lu = t[0] + 4;
		int lv = t[1] + 4;
		Obra o = new Obra(lu, ALTURA, lv, semente);
		for (int u = 1; u < lu - 1; u++) {
			for (int v = 1; v < lv - 1; v++) {
				o.por(u, 0, v, Material.CASCALHO);
			}
		}
		List<int[]> chegada = Desenhos.subestacaoPequena(o, 2, 2, f, porte, espelhada, 1 - estado, r);
		o.suporte();
		if (com.devilsden.ruinas.industria.RegraDa3O.ativa()) {
			// a 3O (31/10/2026): as seccionadoras no pórtico, a placa do raio, o carretel; depois do suporte, num sorteio próprio
			com.devilsden.ruinas.industria.Obras3O.naSubestacaoDaCidade(o, false, semente, f, porte);
			o.suporte();
		}
		String forma = f.name().toLowerCase(Locale.ROOT) + (porte == 1 ? "_grande" : "_pequena");
		return new Desenho(o.compactar(), chegada, forma, "subestação da vila: " + forma + (espelhada ? ", espelhada" : ""), lu / 2);
	}

	/**
	 * A SUBESTAÇÃO DA METRÓPOLE: de 34 a 42 de frente e de 28 a 34 de fundo; na frente, a casa de comando (de um lado) e os transformadores;
	 * no meio, 1 ou 2 pórticos com os barramentos; no fundo, 1 ou 2 torres de chegada (de 22 a 28, os braços ao longo da frente), a primeira
	 * a da linha.
	 */
	static Desenho grande(long semente, double estado) {
		SplittableRandom r = new SplittableRandom(semente);
		int lu = 34 + 2 * r.nextInt(5);
		int lv = 28 + 2 * r.nextInt(4);
		int nTransformadores = 2 + r.nextInt(3);
		int nPorticos = 1 + r.nextInt(2);
		int nTorres = r.nextDouble() < 0.4 ? 2 : 1;
		boolean casaNaEsquerda = r.nextBoolean();
		double falta = 1 - estado;
		Obra o = new Obra(lu, ALTURA, lv, semente);
		for (int u = 1; u < lu - 1; u++) {
			for (int v = 1; v < lv - 1; v++) {
				o.por(u, 0, v, Material.CASCALHO);
			}
		}
		// o alambrado em volta, com os mourões e o portão aberto na frente (o do lote da indústria)
		int portao = lu / 2;
		for (int u = 1; u < lu - 1; u++) {
			for (int v = 1; v < lv - 1; v++) {
				boolean borda = u == 1 || u == lu - 2 || v == 1 || v == lv - 2;
				if (!borda || v == 1 && Math.abs(u - portao) <= 3) {
					continue;
				}
				boolean mourao = (u + v) % 4 == 0 || (u == 1 || u == lu - 2) && (v == 1 || v == lv - 2);
				for (int y = 1; y <= 3; y++) {
					if (mourao) {
						o.por(u, y, v, Material.TUBO, 1);
					} else if (o.dado(u, y, v, 29) > falta * 0.4) {
						o.por(u, y, v, Material.ALAMBRADO, v == 1 || v == lv - 2 ? 0 : 2);
					}
				}
			}
		}
		// a casa de comando na frente, de um lado; os transformadores do outro lado da frente
		int casaU = casaNaEsquerda ? 4 : lu - 12;
		Desenhos.predioSimples(o, casaU, 4, 8, 6, 1, Material.CONCRETO, falta, r);
		int livre0 = casaNaEsquerda ? 15 : 6;
		int livre1 = casaNaEsquerda ? lu - 6 : lu - 15;
		int passo = Math.max(7, (livre1 - livre0) / nTransformadores);
		int postos = 0;
		for (int k = 0; k < nTransformadores && livre0 + k * passo + 4 <= livre1; k++) {
			Desenhos.transformador(o, livre0 + k * passo, 4, falta, r);
			postos++;
		}
		// os pórticos no meio, com os barramentos
		int va = 14;
		Desenhos.portico(o, 5, lu - 6, va, 10, falta);
		if (nPorticos == 2) {
			Desenhos.portico(o, 5, lu - 6, va + 5, 10, falta);
			for (int u = 8; u < lu - 6; u += 3) {
				for (int v = va + 1; v < va + 5; v++) {
					if (o.dado(u, 7, v, 30) > falta * 0.3) {
						o.porSeVazio(u, 7, v, Material.TUBO, 2);
					}
				}
			}
		}
		// as torres de chegada no fundo; a primeira recebe a linha (as pontas dos braços e o mastro)
		List<int[]> chegada = new ArrayList<>();
		int tv = lv - 6;
		int h = 22 + r.nextInt(7);
		for (int k = 0; k < nTorres; k++) {
			int tu = nTorres == 1 ? lu / 2 : k == 0 ? lu / 3 : 2 * lu / 3;
			Desenhos.corpoDaTorre(o, tu, tv, h, h);
			// a tampa liga o mastro e a ponta às pernas (sem ela, o suporte os tirava e o para-raios da linha chegava no ar; a revisão da 1E)
			Desenhos.tampaDaTorre(o, tu, tv, h);
			int[][] pontas = Desenhos.bracosDaTorre(o, tu, tv, h, false, false);
			o.por(tu, h + 4, tv, Material.PONTA_DA_TORRE);
			if (k == 0) {
				chegada.add(new int[] {tu, h + 4, tv});
				for (int[] p : pontas) {
					chegada.add(p);
				}
			}
		}
		o.suporte();
		if (com.devilsden.ruinas.industria.RegraDa3O.ativa()) {
			// a 3O (31/10/2026): as seccionadoras na frente dos transformadores, o carretel, a placa do raio; a forma (o rótulo do medidor) não muda
			com.devilsden.ruinas.industria.Obras3O.naSubestacaoDaCidade(o, true, semente, null, 0);
			o.suporte();
		}
		String forma = String.format(Locale.ROOT, "grande_%dt_%dp_%dc", postos, nPorticos, nTorres);
		return new Desenho(o.compactar(), chegada, forma, String.format(Locale.ROOT, "subestação da metrópole: %d transformadores, %d pórtico(s), %d torre(s) "
				+ "de chegada, a casa de comando à %s", postos, nPorticos, nTorres, casaNaEsquerda ? "esquerda" : "direita"), portao);
	}
}
