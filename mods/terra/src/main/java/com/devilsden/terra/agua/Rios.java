package com.devilsden.terra.agua;

import com.devilsden.terra.vulcao.Vulcoes;

/**
 * O CORREDOR DOS RIOS SECOS (a B4 da rota nova, 28/11/2026; o pedido do dono de 14/11/2026: "rios, riachos, lagos, mares e oceanos secos").
 * O jogo põe o rio nos VALES dos "picos e vales": o ridges_folded do roteador, PV = 1 − |3·|estranheza| − 2| (o vale é o PV perto de −1, a
 * estranheza perto de 0). O Devils Den só achatou o relevo (o offset a 40%): o vale continua lá, raso, e nada o marca. Sem mais nada, todo
 * vale viraria rio, e a rodovia cruzaria um a cada poucas centenas de blocos (o risco 12 do levantamento do terreno). Por isso a MÁSCARA:
 * um ruído novo e lento (devilsden_terra:rios, o noise/rios.json que o lab/gera_terra.py escreve) dá a FORÇA de cada trecho, de 0 (nenhum
 * rio: o vale fica como está) a 1 (o rio inteiro). O rio fica fundo, raso, ou some e volta ("nada com cara de padrão").
 * <ul>
 * <li>o CORREDOR: o PV abaixo da VARZEA e a força acima de 0, fora do mar e das regiões vulcânicas;</li>
 * <li>as FAIXAS (para o relevo da 10.1, vezes a força): a várzea (o PV de −0,85 a −0,75), a margem (de −0,93 a −0,85) e o canal (abaixo
 * de −0,93), os números do levantamento do terreno, §2.2.</li>
 * </ul>
 * A estranheza e a máscara se leem no canto do quarto (x & ~3, z & ~3), como o Mar e como o jogo (o flat_cache do relevo). No jogo, a
 * estranheza vem do amostrador do clima (AguasDoMundo) e a máscara do ruído do mundo; nos testes, dos ruídos refeitos (o AguasDoJogo). Os
 * números são PROPOSTA (a máscara calibrada pela medida da B4, no doc 06). Hoje ninguém lê os rios: o mundo fica igual.
 */
public final class Rios {
	/** Um ruído do jogo em (x, z): a estranheza, ou a máscara crua (o NormalNoise.getValue(x, 0, z) do devilsden_terra:rios). */
	@FunctionalInterface
	public interface Ruido {
		double em(int x, int z);
	}

	/** As faixas do vale, pelo PV (o levantamento do terreno, §2.2; PROPOSTA). */
	public static final double VARZEA = -0.75;
	public static final double MARGEM = -0.85;
	public static final double CANAL = -0.93;
	/**
	 * A força pela máscara crua: (ruído − CORTE) / RAMPA, entre 0 e 1 (PROPOSTA, calibrada pela medida de 28/11/2026 na semente 20261003,
	 * o AguasNoMundoTest; os números no doc 06). A máscara crua nos vales tem a mediana −0,03 e o 80º percentil 0,23: com o CORTE em 0, um
	 * terço do vale virava rio, um a cada ~0,9 km de reta e de rodovia (rio demais). O CORTE em 0,20 deixa ~1 vale em 4 a 5 com rio; a RAMPA
	 * de 0,15 dá o rio inteiro (a força 1) só no décimo de cima e o riacho (a força baixa) no resto.
	 */
	public static final double CORTE = 0.20;
	public static final double RAMPA = 0.15;

	/** Onde (x, z) cai no vale do rio. */
	public enum Faixa {
		NADA, VARZEA, MARGEM, CANAL
	}

	private final Ruido estranheza;
	private final Ruido mascara;
	private final Mar mar;
	private final long salDosVulcoes;

	public Rios(Ruido estranheza, Ruido mascara, Mar mar, long salDosVulcoes) {
		this.estranheza = estranheza;
		this.mascara = mascara;
		this.mar = mar;
		this.salDosVulcoes = salDosVulcoes;
	}

	/** Os picos e vales do jogo (o minecraft:overworld/ridges_folded): −3 × (||e| − 2/3| − 1/3) = 1 − |3|e| − 2|. */
	public static double picosEVales(double estranheza) {
		return -3.0 * (Math.abs(Math.abs(estranheza) - 0.6666666666666666) - 0.3333333333333333);
	}

	/** A força pela máscara crua: 0 a 1. */
	public static double forcaDaMascara(double cru) {
		return Math.max(0, Math.min(1, (cru - CORTE) / RAMPA));
	}

	/** A estranheza do jogo no canto do quarto de (x, z). */
	public double estranheza(int x, int z) {
		return this.estranheza.em(x & ~3, z & ~3);
	}

	/** Os picos e vales do jogo no canto do quarto de (x, z). */
	public double picosEVales(int x, int z) {
		return picosEVales(this.estranheza(x, z));
	}

	/** A máscara crua no canto do quarto de (x, z). */
	public double mascara(int x, int z) {
		return this.mascara.em(x & ~3, z & ~3);
	}

	/** A força do rio em (x, z), de 0 a 1: a máscara, zerada no mar (o oceano já cava, na 10.1) e nas regiões vulcânicas. */
	public double forca(int x, int z) {
		double f = forcaDaMascara(this.mascara(x, z));
		if (f <= 0 || this.mar.noMar(x, z) || Vulcoes.naRegiao(this.salDosVulcoes, x, z)) {
			return 0;
		}
		return f;
	}

	/** A faixa do vale do rio em (x, z): NADA fora do corredor. */
	public Faixa faixa(int x, int z) {
		double pv = this.picosEVales(x, z);
		if (pv >= VARZEA || this.forca(x, z) <= 0) {
			return Faixa.NADA;
		}
		return pv < CANAL ? Faixa.CANAL : pv < MARGEM ? Faixa.MARGEM : Faixa.VARZEA;
	}

	/** (x, z) está no corredor de um rio (a várzea, a margem ou o canal)? */
	public boolean noCorredor(int x, int z) {
		return this.faixa(x, z) != Faixa.NADA;
	}

	public Mar mar() {
		return this.mar;
	}

	/** Os rios do mesmo mundo com outro mar (as fotos da P21). */
	public Rios comMar(Mar outro) {
		return new Rios(this.estranheza, this.mascara, outro, this.salDosVulcoes);
	}
}
