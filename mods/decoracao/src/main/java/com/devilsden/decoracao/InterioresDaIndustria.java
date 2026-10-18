package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.industria.Industrias.TipoDePlanta;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * OS INTERIORES DA INDÚSTRIA (a 3ª leva da decoração, 16/10/2026; as plantas do M4A5, docs/arquitetura/15-a-industria.md), sem o jogo: a
 * obra pronta de cada lote (Obra.Pronta, no quadro local u, y, v) vira um Volume (o piso, as paredes, as lajes, o telhado, o vidro), e a
 * mesma conta dos cômodos e das receitas da cidade (Comodos, Interiores) mobilia o que tem teto:
 * <ul>
 * <li>a ENTRADA: o escritório (de 2 a 3 andares) e o REFEITÓRIO (o prédio de 1 andar: o cômodo do térreo de 6 a 80 células); a guarita
 * (pequena demais) fica vazia;</li>
 * <li>os LOTES: os galpões (o simples do preenchimento e do armazém, o de dente de serra da metalúrgica) viram o GALPÃO (as prateleiras
 * porta-pallet, as bancadas, os tambores); a casa de comando da subestação, o escritório. O cômodo redondo (o silo, o tanque: menos de 85%
 * da caixa dele) e o pequeno (menos de 12) ficam vazios.</li>
 * </ul>
 * Os móveis voltam no quadro do MUNDO (girados pela colocada). Nada de dois blocos (o Arranjo não sabe a divisa de chunk da obra girada).
 * Não muda as Ruínas: só lê a obra.
 */
public final class InterioresDaIndustria {
	/** O sal da indústria (o sorteio próprio, à parte do da cidade). */
	static final long SAL = 0x1D0_57A1AL;
	/** A altura do Volume (o escritório de 3 andares e o teto a até 12 do último piso cabem). */
	static final int ALTURA = 26;

	private InterioresDaIndustria() {
	}

	/** O que a obra é (a entrada do distrito, ou um lote de planta). */
	public enum DeQue {
		ENTRADA, LOTE, SUBESTACAO
	}

	/** O quê de um lote do tipo. */
	public static DeQue deQue(TipoDePlanta tipo) {
		return tipo == TipoDePlanta.SUBESTACAO ? DeQue.SUBESTACAO : DeQue.LOTE;
	}

	/** A obra como Volume (no quadro local: x = u, z = v): o y 0 sólido é o PISO; o concreto nos y múltiplos de 4, a LAJE; o resto pelo jeito. */
	public static Volume volume(Obra.Pronta o) {
		Volume v = new Volume(o.lu(), ALTURA, o.lv());
		for (int u = 0; u < o.lu(); u++) {
			for (int w = 0; w < o.lv(); w++) {
				for (int y = 0; y < ALTURA; y++) {
					v.por(u, y, w, Peca.AR);
				}
				short[] c = o.coluna(u, w);
				if (c == null) {
					continue;
				}
				for (int i = 0; i < c.length; i += 2) {
					int y = c[i];
					if (y < 0 || y >= ALTURA) {
						continue;
					}
					v.por(u, y, w, peca(o.em(u, y, w), y));
				}
			}
		}
		return v;
	}

	/** A peça do Volume para o material da obra no y dado. */
	static Peca peca(Material m, int y) {
		if (!m.solido()) {
			return Peca.AR;
		}
		if (y == 0) {
			return Peca.PISO;
		}
		return switch (m) {
			case CONCRETO, CONCRETO_RACHADO, LAJE_CONCRETO -> y % 4 == 0 ? Peca.LAJE : Peca.CONCRETO;
			case REBOCO, REBOCO_RACHADO, TIJOLO -> Peca.PAREDE;
			case CHAPA, CONTEINER, CONTEINER_PORTA -> Peca.CHAPA;
			case TELHA, ESCADA_TELHA, LAJE_TELHA -> Peca.TELHADO;
			case ENTULHO, LAJE_ENTULHO -> Peca.ENTULHO;
			case VIDRO -> Peca.VIDRO_X;
			case VIDRO_QUEBRADO -> Peca.VIDRO_QUEBRADO_X;
			case PORTAO -> Peca.PORTAO;
			case ALAMBRADO, GRADE, GRADE_DE_PISO -> Peca.ALAMBRADO;
			case VIGA -> Peca.VIGA_X;
			case ESCADA_CONCRETO -> Peca.ESCADA_N;
			case TAMBOR -> Peca.TAMBOR;
			case PNEUS -> Peca.PNEUS;
			default -> Peca.CONCRETO;
		};
	}

	/** O ambiente de cada cômodo da obra. */
	static Ambiente[] ambientes(DeQue de, List<Comodo> comodos) {
		Ambiente[] a = new Ambiente[comodos.size()];
		for (int k = 0; k < a.length; k++) {
			Comodo c = comodos.get(k);
			int n = c.tamanho();
			a[k] = switch (de) {
				case ENTRADA -> n < 6 ? Ambiente.NENHUM : c.y == 1 && n <= 80 ? Ambiente.REFEITORIO : Ambiente.ESCRITORIO_DA_INDUSTRIA;
				case SUBESTACAO -> n < 6 ? Ambiente.NENHUM : Ambiente.ESCRITORIO_DA_INDUSTRIA;
				case LOTE -> n < 12 || !retangular(c) ? Ambiente.NENHUM : Ambiente.GALPAO;
			};
		}
		return a;
	}

	/**
	 * O cômodo enche 85% ou mais da caixa dele (o galpão, não o silo redondo)? Desde a 4ª leva (16/10/2026), o que está cercado por ele dos
	 * quatro lados (a máquina, o pilar, o entulho do telhado caído, o tanque dentro do pavilhão) conta como dele: o galpão da metalúrgica,
	 * cheio de máquinas, ficava vazio. O canto de fora do silo redondo não é cercado: o silo continua vazio.
	 */
	static boolean retangular(Comodo c) {
		int x0 = Integer.MAX_VALUE;
		int x1 = Integer.MIN_VALUE;
		int z0 = Integer.MAX_VALUE;
		int z1 = Integer.MIN_VALUE;
		for (int i : c.celulas) {
			x0 = Math.min(x0, i % c.largura);
			x1 = Math.max(x1, i % c.largura);
			z0 = Math.min(z0, i / c.largura);
			z1 = Math.max(z1, i / c.largura);
		}
		int cheias = 0;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				cheias += c.contem(x, z) || dentro(c, x, z) ? 1 : 0;
			}
		}
		return cheias >= 0.85 * (x1 - x0 + 1) * (z1 - z0 + 1);
	}

	/** A célula tem o cômodo nos quatro rumos, a até 8 (a máquina no meio do galpão, e não o canto de fora do silo)? */
	private static boolean dentro(Comodo c, int x, int z) {
		boolean[] achou = new boolean[4];
		for (int k = 0; k < 4; k++) {
			for (int p = 1; p <= 8 && !achou[k]; p++) {
				achou[k] = c.contem(x + p * Comodos.DX[k], z + p * Comodos.DZ[k]);
			}
		}
		return achou[0] && achou[2] && achou[1] && achou[3];
	}

	/** Os móveis da obra no quadro LOCAL (x = u, y, z = v), pelo quê e pela semente. */
	public static List<Interiores.Movel> local(Obra.Pronta o, DeQue de, long semente, double estado) {
		Volume v = volume(o);
		List<Comodo> comodos = Comodos.de(v);
		SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL));
		return Interiores.mobiliarComodos(comodos, ambientes(de, comodos), r, estado, false, Predio.Frente.NORTE, 0, 0, 0, true);
	}

	/** Os móveis da obra colocada, no quadro do MUNDO (o y do chão da colocada mais o y local; o rumo girado pela frente dela). */
	public static List<Interiores.Movel> noMundo(Colocada c, DeQue de, double estado) {
		long semente = Povoados.mistura(((long) c.x0() << 32) ^ (c.z0() & 0xFFFFFFFFL) ^ (long) c.y0() * 0x9E3779B97F4A7C15L);
		List<Interiores.Movel> saida = new ArrayList<>();
		for (Interiores.Movel m : local(c.obra(), de, semente, estado)) {
			double[] p = c.mundo(m.x() + 0.5, m.z() + 0.5);
			saida.add(new Interiores.Movel((int) Math.floor(p[0]), c.y0() + m.y(), (int) Math.floor(p[1]), m.mobilia(), c.rumo(m.rumo()), m.estado(),
					m.pes()));
		}
		return saida;
	}

	// ===================================================================== a decoração parte 3 (a frente 1F; o esboço do commit de reserva da onda 1, 18/10/2026)
	/** Os ambientes de cada móvel novo da indústria (o torno: a USINAGEM e a MECANICA): por enquanto, nenhum (o Interiores.ONDE_DA_PARTE_3). */
	static final java.util.Map<Mobilia, java.util.Set<Ambiente>> ONDE = java.util.Map.of();

	/** A receita da USINAGEM (o galpão pela planta), chamada pelo Interiores.mobiliar. Por enquanto, nada. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}
}
