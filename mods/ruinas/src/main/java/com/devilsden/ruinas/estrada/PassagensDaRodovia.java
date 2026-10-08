package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * AS PASSAGENS DE UMA RODOVIA (M4A1a, rodada 2), do lado da rodovia: os trilhos que passam perto dela, onde cada um a
 * corta, o plano da sinalização de cada cruzamento que pode ser de NÍVEL e as RESERVAS no formato da Sinalizacao
 * ({estação de, até, lado de, até}). É o que os vizinhos da ferrovia na rodovia leem:
 * - os POSTES DE LUZ (Estrada.postes): nenhum a menos de MEIA_LARGURA + LONGE_DO_POSTE do eixo de um trilho, nem em
 *   cima de uma reserva da cancela (apagaPoste);
 * - os CARROS (a Frota, pelas reservas da Sinalizacao da rodovia, e o NoTrilho do mod dos carros, pelos trilhos);
 * - as PLACAS da rodovia (Sinalizacao.daRodovia): a LONGE_DAS_PLACAS ou mais de cada passagem ('evitar').
 * ⚑ SÓ GEOMETRIA (plano §3.11): o cruzamento sai das polilinhas (Ferrovias.cortes, a mesma conta do PerfilDoTrilho), e o
 * plano da sinalização só do greide da rodovia; nunca o perfil do trilho. Por isso todo cruzamento com θ ≥ 25° (o mínimo
 * do NÍVEL) conta como se fosse de NÍVEL: as reservas são as de um conjunto que talvez nem exista (o cruzamento que o
 * perfil fez POR_CIMA perde um ou dois postes e um carro). O Trilhos só escreve a sinalização dos de NÍVEL de verdade.
 * Desde 07/10/2026 (a cota do trilho manda), o greide que a sinalização lê é o FINAL, que já tem a cota de cada passagem de
 * NÍVEL (Greide, PerfilDoTrilho.exigencias): a cancela fica na altura da rodovia que vai até o trilho. As reservas não mudam,
 * mas a altura da rodovia que elas e o plano leem depende do perfil dos trilhos que a cruzam (o greide final o pede).
 * Conta pura, uma vez por rodovia (FerroviaNoChao guarda).
 */
public final class PassagensDaRodovia {
	/** Os trilhos a até isto da polilinha da rodovia entram (o poste fica a 4,5 + LONGE_DO_POSTE + MEIA_LARGURA). */
	public static final double FOLGA = 16;
	/** O poste de luz fica a MEIA_LARGURA + isto ou mais do eixo do trilho (o juiz: meia largura + 2,5). */
	public static final double LONGE_DO_POSTE = 2.5;
	/** As placas da rodovia ficam a isto ou mais da faixa do trilho e das reservas da cancela (proposta do agente). */
	public static final double LONGE_DAS_PLACAS = 16;
	/** O pedaço da rodovia em que se pergunta pelos trilhos (o retângulo dele fica pequeno: as regiões guardadas da Ferrovias). */
	static final double PEDACO = 1024;

	/** Um cruzamento da rodovia com um trilho: as estações nos dois, o ponto, o ângulo e o plano da sinalização (null abaixo de 25°). */
	public record Cruzamento(Trilho trilho, double sTrilho, double sRodovia, double x, double z, double teta, SinalizacaoDaPassagem.Plano plano) {
	}

	private final Trecho rodovia;
	private final List<Trilho> trilhos;
	private final List<Cruzamento> cruzamentos;
	private final List<double[]> reservas;
	private final List<double[]> evitar;

	private PassagensDaRodovia(Trecho rodovia, List<Trilho> trilhos, List<Cruzamento> cruzamentos) {
		this.rodovia = rodovia;
		this.trilhos = trilhos;
		this.cruzamentos = cruzamentos;
		List<double[]> r = new ArrayList<>();
		List<double[]> e = new ArrayList<>();
		for (Cruzamento c : cruzamentos) {
			double sen = Math.max(0.05, StrictMath.sin(StrictMath.toRadians(c.teta())));
			double cot = StrictMath.cos(StrictMath.toRadians(c.teta())) / sen;
			double meia = Ferrovias.MEIA_LARGURA / sen + rodovia.via().borda * Math.abs(cot);
			e.add(new double[] {c.sRodovia() - meia - LONGE_DAS_PLACAS, c.sRodovia() + meia + LONGE_DAS_PLACAS});
			if (c.plano() != null) {
				for (double[] q : c.plano().reservas()) {
					r.add(q);
					e.add(new double[] {q[0] - 2, q[1] + 2});
				}
			}
		}
		this.reservas = List.copyOf(r);
		this.evitar = List.copyOf(e);
	}

	/** Uma rodovia sem trilho perto (a rua, ou a que não cruza nada). */
	static PassagensDaRodovia vazia(Trecho rodovia) {
		return new PassagensDaRodovia(rodovia, List.of(), List.of());
	}

	/**
	 * As passagens da rodovia: os trilhos a até FOLGA dela (pedaço a pedaço, pela semente, sem repetir), os cortes de cada
	 * um com ela e, nos de θ ≥ 25°, o plano da sinalização (SinalizacaoDaPassagem, com o greide e o desgaste da rodovia).
	 */
	public static PassagensDaRodovia de(Trecho r, PerfilDoTrilho.FonteDeTrilhos fonte, Povoados povoados, Greide greide, Desgaste desgaste) {
		if (r.rua() || r.ferrovia()) {
			return vazia(r);
		}
		List<Trilho> trilhos = trilhosPerto(r, fonte);
		List<Cruzamento> cruzamentos = new ArrayList<>();
		for (Trilho t : trilhos) {
			for (double[] c : Ferrovias.cortes(t.trecho(), r)) {
				SinalizacaoDaPassagem.Plano plano = null;
				if (c[4] >= PerfilDoTrilho.ANGULO_NIVEL) {
					plano = SinalizacaoDaPassagem.planejar(new CruzamentoDeNivel(r, c[1], t.trecho(), c[0], c[4]), povoados, greide, desgaste);
				}
				cruzamentos.add(new Cruzamento(t, c[0], c[1], c[2], c[3], c[4], plano));
			}
		}
		cruzamentos.sort((a, b) -> Double.compare(a.sRodovia(), b.sRodovia()));
		return new PassagensDaRodovia(r, List.copyOf(trilhos), List.copyOf(cruzamentos));
	}

	/**
	 * Os trilhos a até FOLGA da rodovia, pedaço a pedaço (PEDACO), pela semente, sem repetir. Só geometria: também o que o
	 * PerfilDoTrilho.exigencias e a vista leem para achar os cortes dela (sem o plano da sinalização, que lê o greide final).
	 */
	static List<Trilho> trilhosPerto(Trecho r, PerfilDoTrilho.FonteDeTrilhos fonte) {
		Map<Long, Trilho> achados = new TreeMap<>();
		double comprimento = r.comprimento();
		for (double s0 = 0; s0 < comprimento; s0 += PEDACO) {
			double[] cx = caixa(r, s0, Math.min(comprimento, s0 + PEDACO));
			for (Trilho t : fonte.perto((int) Math.floor(cx[0]), (int) Math.floor(cx[1]), (int) Math.ceil(cx[2]), (int) Math.ceil(cx[3]), FOLGA)) {
				achados.putIfAbsent(t.semente(), t);
			}
		}
		return new ArrayList<>(achados.values());
	}

	/** A caixa {x0, z0, x1, z1} dos pontos do trecho entre as estações s0 e s1 (mais o vizinho de cada lado). */
	static double[] caixa(Trecho t, double s0, double s1) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		int n = t.xs().length;
		for (int i = 0; i < n; i++) {
			boolean dentro = t.s()[i] >= s0 && t.s()[i] <= s1 || i + 1 < n && t.s()[i] < s0 && t.s()[i + 1] > s0
					|| i > 0 && t.s()[i - 1] < s1 && t.s()[i] > s1;
			if (dentro) {
				c[0] = Math.min(c[0], t.xs()[i]);
				c[1] = Math.min(c[1], t.zs()[i]);
				c[2] = Math.max(c[2], t.xs()[i]);
				c[3] = Math.max(c[3], t.zs()[i]);
			}
		}
		return c;
	}

	public Trecho rodovia() {
		return this.rodovia;
	}

	/** Os trilhos a até FOLGA da rodovia (pela semente). */
	public List<Trilho> trilhos() {
		return this.trilhos;
	}

	/** Os cruzamentos, pela estação na rodovia. */
	public List<Cruzamento> cruzamentos() {
		return this.cruzamentos;
	}

	/** As reservas da sinalização de todos os cruzamentos de θ ≥ 25° ({estação de, até, lado de, até}, na rodovia). */
	public List<double[]> reservas() {
		return this.reservas;
	}

	/** Os pedaços da rodovia ({estação de, até}) onde as placas dela não entram: as passagens e as reservas, com folga. */
	public List<double[]> evitar() {
		return this.evitar;
	}

	/** A distância do ponto (x, z) até o eixo do trilho mais perto (Double.MAX_VALUE se nenhum passa a até 'ate'). */
	public double distanciaAoTrilho(double x, double z, double ate) {
		return distancia(this.trilhos, x, z, ate);
	}

	/** A distância do ponto (x, z) até o eixo do trilho mais perto da lista (Double.MAX_VALUE se nenhum passa a até 'ate'). */
	public static double distancia(List<Trilho> trilhos, double x, double z, double ate) {
		double menor = Double.MAX_VALUE;
		for (Trilho t : trilhos) {
			int[] j = Povoados.indicesPerto(t.trecho(), x, z, x, z, ate + Povoados.PASSO);
			if (j == null) {
				continue;
			}
			Posicao p = Povoados.posicao(t.trecho(), x, z, j[0], j[1]);
			if (p != null) {
				menor = Math.min(menor, Math.abs(p.lado()));
			}
		}
		return menor;
	}

	/**
	 * O retângulo {estação de, até, lado de, até} encosta (com 'folga') numa reserva da sinalização da passagem? (o mesmo
	 * teste da Frota.encosta, para quem não é carro)
	 */
	public boolean reservado(double s0, double s1, double l0, double l1, double folga) {
		for (double[] r : this.reservas) {
			if (s0 < r[1] + folga && s1 > r[0] - folga && l0 < r[3] + folga && l1 > r[2] - folga) {
				return true;
			}
		}
		return false;
	}

	/**
	 * O poste de luz da coluna (x, z) não nasce (07/10/2026, o M4A1a: os postes pulam o trilho)? Se a coluna dele (ou, no
	 * caído, uma das que ele cobre deitado ao longo da estrada, 'ao': o passo do eixo do mundo, e 'deitado' blocos) fica a
	 * menos de MEIA_LARGURA + LONGE_DO_POSTE do eixo de um trilho, ou em cima de uma reserva da cancela.
	 */
	public boolean apagaPoste(int x, int z, int[] ao, int deitado) {
		if (this.trilhos.isEmpty()) {
			return false;
		}
		double longe = Ferrovias.MEIA_LARGURA + LONGE_DO_POSTE;
		for (int i = 0; i <= deitado; i++) {
			double px = x + 0.5 + (ao == null ? 0 : ao[0] * i);
			double pz = z + 0.5 + (ao == null ? 0 : ao[1] * i);
			if (this.distanciaAoTrilho(px, pz, longe) < longe) {
				return true;
			}
			int[] j = Povoados.indicesPerto(this.rodovia, px, pz, px, pz, Povoados.PASSO + this.rodovia.via().borda + 2);
			Posicao p = j == null ? null : Povoados.posicao(this.rodovia, px, pz, j[0], j[1]);
			if (p != null && this.reservado(p.estacao() - 0.5, p.estacao() + 0.5, p.lado() - 0.5, p.lado() + 0.5, 0.5)) {
				return true;
			}
		}
		return false;
	}

	/** O passo (dx, dz) do eixo do mundo mais perto da direção (a conta do Direction.getNearest do jogo: no empate, o z). */
	public static int[] eixoMaisPerto(double dirX, double dirZ) {
		double[][] cand = {{0, -1}, {0, 1}, {-1, 0}, {1, 0}};
		int melhor = 0;
		double maior = -Double.MAX_VALUE;
		for (int i = 0; i < cand.length; i++) {
			double d = cand[i][0] * dirX + cand[i][1] * dirZ;
			if (d > maior) {
				maior = d;
				melhor = i;
			}
		}
		return new int[] {(int) cand[melhor][0], (int) cand[melhor][1]};
	}

	/** O poste de luz não nasce? (apagaPoste com as colunas do poste: a do pé, e as do caído ao longo da estrada) */
	public boolean apagaPoste(PostesDeLuz.Poste p) {
		boolean caido = p.estado() == PostesDeLuz.Estado.CAIDO;
		return this.apagaPoste(p.x(), p.z(), caido ? eixoMaisPerto(p.dirX(), p.dirZ()) : null, caido ? PostesDeLuz.CAIDO : 0);
	}
}
