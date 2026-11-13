package com.devilsden.carros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Obras4R;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * O CARRO E A BICICLETA NA GARAGEM DA CASA (a 2ª parte da frente 4C, a seção I, 13/11/2026; a linha `garagem_da_casa` da lista, CO 40 ◆: "o
 * carro e a bicicleta pelo Carros"; ⚑ os números são proposta do agente). O lugar é o CONTRATO da 4R (Obras4R.garagem: o cômodo de dentro da
 * garagem, de 3 de largo por 4 ou 5 de fundo, o chão, o rumo da porta e o estado; a parede de dentro, a porta de aço e o teto caído são dela):
 * <ul>
 * <li>o CARRO da frota da cidade (os de passeio da rua dela, que cabem no fundo: na garagem de 4, só o hatch), PARADO dentro, de frente para o
 * portão (entrou de ré) ou de ré para ele, quase no meio, as portas fechadas (abertas, bateriam na parede), a ferrugem de um grau a menos
 * (abrigado); em CARRO_NA_GARAGEM das garagens fechadas, meio abertas e sem a porta (a virada depósito é da 4D: a tralha, sem carro);</li>
 * <li>na DESABADA (o teto caído com o entulho), em CARRO_NA_DESABADA, o carro AMASSADO DE CIMA: o teto afundado (o amassado de hoje do teto,
 * Amassado.AFUNDADO) ou torto para um lado, e o vidro pela regra do Amassado.coerente (trincado; sem, em metade dos afundados); o carro toma as
 * células do entulho em que ele fica (o Estacionar: o entulho é livre), e por isso fica no lugar que deixa MAIS ENTULHO À MOSTRA em volta
 * (chegado para um lado: a coluna do outro fica com o entulho; o carro no meio da de 4 de fundo tomaria todas: naDesabada);</li>
 * <li>a BICICLETA encostada na parede, em BICICLETA_NA_GARAGEM das garagens que não desabaram (a depósito também): de pé, ao comprido da
 * parede, inclinada de 6 a 10 graus para ela, encostada (o vão de 0,02 bloco: a conta do bicicletário); com o carro, na parede do lado em que
 * o carro deixa a faixa livre (ele chega para o outro lado); sem ele, numa parede do lado ou na do fundo.</li>
 * </ul>
 * NADA ATRAVESSA A PAREDE NEM A PORTA: a caixa de cada um (as caixas da colisão na pose) fica dentro do cômodo com a folga MARGEM, a bicicleta
 * longe do carro (FOLGA), e cada célula deles é de ar no desenho (o entulho da desabada também serve: o carro o toma); na desabada, nenhuma
 * célula de entulho fica tocando o carro sem ser dele. Nada se não cabe.
 * <p>
 * Os veículos são NOVOS na lista do chunk (o Estacionar, sob a RegraDa4C2); nenhum sorteio de antes anda. Na regra de antes da 4R a casa não tem
 * a garagem (o Obras4R.garagemSorteada é falso) e nada daqui nasce. O CONTRATO para a decoração da onda 4 (a 4D, que mobilia a cara GARAGEM): o
 * daCasa (os veículos da garagem) com o Pegada.celulas de cada um são as células que a tralha não pode tomar. Conta pura, guardada pela casa.
 */
public final class Garagens4C2 {
	public static final long SAL_DO_CARRO = 0xCA77_00A5L;
	public static final long SAL_DA_BICICLETA = 0xCA77_00A6L;
	public static final long SAL_DO_ESTADO = 0xCA77_00A7L;
	/** O carro na garagem (⚑ a ficha CO 40: "o carro em 35% das garagens") e na desabada (o que ela é: "o carro amassado debaixo"). */
	static final double CARRO_NA_GARAGEM = 0.35;
	static final double CARRO_NA_DESABADA = 0.60;
	/** A bicicleta encostada (⚑). */
	static final double BICICLETA_NA_GARAGEM = 0.25;
	/** De frente para o portão (entrou de ré); o resto, de ré para ele. */
	static final double DE_FRENTE = 0.45;
	/** O teto torto para um lado em vez de afundado, na desabada. */
	static final double TETO_TORTO = 0.30;
	/** A bicicleta sem o carro: na parede do fundo (o resto, numa do lado). */
	static final double NO_FUNDO = 0.30;
	/** A folga (blocos) entre o veículo e a parede ou a porta; o vão da bicicleta encostada; a folga entre a bicicleta e o carro. */
	static final double MARGEM = 1.5 / 16;
	static final double VAO = 0.02;
	static final double FOLGA = 0.1;
	/** A inclinação da bicicleta para a parede (graus). */
	static final double INCLINACAO_MINIMA = 6;
	static final double INCLINACAO_MAXIMA = 10;
	/** O quanto o carro sai do rumo da garagem (graus, para cada lado). */
	static final double GIRO = 1.5;
	/** Os de passeio da frota da cidade que podem estar na garagem (a Mistura da rua da cidade os pesa). */
	static final TipoDeCarro[] CARROS = {TipoDeCarro.HATCH, TipoDeCarro.SEDA, TipoDeCarro.PICAPE, TipoDeCarro.VAN, TipoDeCarro.PICAPE_DUPLA};

	/** Um veículo da garagem e a cena dele ("de_frente", "de_re", "amassado"; "encostada_do_lado", "encostada_no_fundo"). */
	public record Item(Carro carro, String cena, Obras4R.EstadoDaGaragem estado) {
	}

	/** O cômodo da garagem no mundo: o meio, a frente (para a porta, unitária), o lado (a frente girada 90 graus), o fundo e a largura (blocos). */
	record Comodo(double cx, double cz, double fx, double fz, double sx, double sz, double fundo, double largura) {
		static Comodo de(Obras4R.Garagem g) {
			double[][] frentes = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
			double[] f = frentes[g.rumoDaPorta() & 3];
			double dx = g.x1() + 1 - g.x0();
			double dz = g.z1() + 1 - g.z0();
			boolean emZ = f[0] == 0;
			return new Comodo((g.x0() + g.x1() + 1) / 2.0, (g.z0() + g.z1() + 1) / 2.0, f[0], f[1], -f[1], f[0], emZ ? dz : dx, emZ ? dx : dz);
		}

		/** O ponto do mundo no cômodo: {ao longo da frente, ao longo do lado}, do meio. */
		double[] local(double x, double z) {
			return new double[] {(x - this.cx) * this.fx + (z - this.cz) * this.fz, (x - this.cx) * this.sx + (z - this.cz) * this.sz};
		}

		/** O ponto do cômodo no mundo. */
		double[] mundo(double a, double b) {
			return new double[] {this.cx + this.fx * a + this.sx * b, this.cz + this.fz * a + this.sz * b};
		}

		/** O rumo (o yaw do jogo) de quem olha para a direção (dx, dz). */
		static float rumo(double dx, double dz) {
			return (float) (((Math.toDegrees(Math.atan2(-dx, dz)) % 360) + 360) % 360);
		}
	}

	private static final Map<Long, List<Item>> DAS_CASAS = new ConcurrentHashMap<>();
	/** As paredes de mentira da vitrine, pela bicicleta: {x, y, z}. */
	private static final Map<Carro, List<int[]>> DA_VITRINE = new ConcurrentHashMap<>();

	private Garagens4C2() {
	}

	static void esquecer() {
		DAS_CASAS.clear();
	}

	// ============================================================================================== o chunk
	/** Os veículos das garagens das casas que encostam no chunk de (x0, z0), somados em 'carros' (o Estacionar, sob a RegraDa4C2). */
	static void noChunk(Rodovias rodovias, int x0, int z0, List<Carro> carros) {
		for (Carro c : perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			if (!carros.contains(c)) {
				carros.add(c);
			}
		}
	}

	/** Os veículos das garagens das casas que encostam no retângulo (cada um dentro do cômodo: o lote da casa o contém). */
	static List<Carro> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Carro> l = new ArrayList<>();
		if (!RegraDa4C2.ativa()) {
			return l;
		}
		for (Planta planta : rodovias.plantasPerto(x0, z0, x1, z1)) {
			for (Predio p : planta.predios()) {
				if (p.tipo() == Predio.Tipo.CASA && p.encosta(x0, z0, x1, z1, 0)) {
					for (Item it : daCasa(rodovias, planta, p)) {
						l.add(it.carro());
					}
				}
			}
		}
		return l;
	}

	/**
	 * Os veículos da garagem da casa 'p' (o CONTRATO para a 4D: com o Pegada.celulas, as células que a tralha não toma), guardados pela casa. O
	 * desenho só é pedido se a casa sorteou a garagem e um dos dois (os dados de antes do desenho).
	 */
	public static List<Item> daCasa(Rodovias rodovias, Planta planta, Predio p) {
		if (!RegraDa4C2.ativa() || p.tipo() != Predio.Tipo.CASA || !Obras4R.garagemSorteada(p)) {
			return List.of();
		}
		Obras4R.EstadoDaGaragem e = Obras4R.estadoDaGaragem(p.semente());
		if (!sorteouCarro(p.semente(), e) && !sorteouBicicleta(p.semente(), e)) {
			return List.of();
		}
		List<Item> g = DAS_CASAS.get(p.semente());
		if (g != null) {
			return g;
		}
		if (DAS_CASAS.size() > 8192) {
			DAS_CASAS.clear();
		}
		// fora do computeIfAbsent: o Volume vem de outro mapa guardado (o do Rodovias)
		List<Item> novos = naGaragem(p, rodovias.volume(p, planta.explosoes()), NoPatioDaDelegacia.cidadeDa(planta, p.semente()));
		List<Item> antes = DAS_CASAS.putIfAbsent(p.semente(), novos);
		return antes != null ? antes : novos;
	}

	/**
	 * O primeiro dado do carro (o da casa, pelo SAL_DO_CARRO): a chance pelo estado (a depósito, nenhum). Público para a 4D (13/11/2026: a
	 * tralha da garagem só nasce sem o carro; a conta pura, sem o desenho: o carro pode ainda não caber).
	 */
	public static boolean sorteouCarro(long semente, Obras4R.EstadoDaGaragem e) {
		double chance = switch (e) {
			case DESABADA -> CARRO_NA_DESABADA;
			case DEPOSITO -> 0;
			default -> CARRO_NA_GARAGEM;
		};
		return new SplittableRandom(Povoados.mistura(semente ^ SAL_DO_CARRO)).nextDouble() < chance;
	}

	/** O primeiro dado da bicicleta (pelo SAL_DA_BICICLETA): nunca na desabada (o entulho no chão). Público para a 4D. */
	public static boolean sorteouBicicleta(long semente, Obras4R.EstadoDaGaragem e) {
		return e != Obras4R.EstadoDaGaragem.DESABADA && new SplittableRandom(Povoados.mistura(semente ^ SAL_DA_BICICLETA)).nextDouble() < BICICLETA_NA_GARAGEM;
	}

	/**
	 * A PAREDE DA BICICLETA (o CONTRATO para a 4D, 13/11/2026: a tralha da garagem fica fora dela): -1 ou 1, uma parede do lado (no sentido do
	 * lado do Comodo: a frente, para a porta, girada 90 graus); 0, a do fundo; Integer.MIN_VALUE, sem a bicicleta. Os mesmos dados do naGaragem
	 * (o primeiro é o do sorteouBicicleta; o 2º e o 3º, a parede), sem o desenho; 'possivel' é o Obras4R.Garagem.comCarroPossivel.
	 */
	public static int paredeDaBicicleta(long semente, Obras4R.EstadoDaGaragem e, boolean possivel) {
		if (!sorteouBicicleta(semente, e)) {
			return Integer.MIN_VALUE;
		}
		SplittableRandom qb = new SplittableRandom(Povoados.mistura(semente ^ SAL_DA_BICICLETA));
		qb.nextDouble();
		double uParede = qb.nextDouble();
		boolean ladoMais = qb.nextBoolean();
		boolean comCarro = sorteouCarro(semente, e) && possivel;
		return comCarro || uParede >= NO_FUNDO ? (ladoMais ? 1 : -1) : 0;
	}

	// ============================================================================================== a conta
	/**
	 * Os veículos da garagem da casa 'p' de desenho 'v' (a conta pura): o contrato da 4R (sem a garagem, nada), o carro (o tipo que cabe, o
	 * lugar, o estado) e a bicicleta (a parede, o lugar, a inclinação), cada um com todos os dados tirados antes de conferir o lugar. Público
	 * para a prova da 4D (a tralha da garagem fora das células dos veículos).
	 */
	public static List<Item> naGaragem(Predio p, Volume v, Frota.Cidade cidade) {
		Obras4R.Garagem g = Obras4R.garagem(p, v);
		if (g == null) {
			return List.of();
		}
		Obras4R.EstadoDaGaragem e = g.estado();
		boolean comCarro = sorteouCarro(p.semente(), e) && g.comCarroPossivel();
		boolean comBicicleta = sorteouBicicleta(p.semente(), e);
		if (!comCarro && !comBicicleta) {
			return List.of();
		}
		Comodo k = Comodo.de(g);
		// os dados do carro (o primeiro é o do sorteouCarro)
		SplittableRandom q = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_CARRO));
		q.nextDouble();
		double uTipo = q.nextDouble();
		boolean deFrente = q.nextDouble() < DE_FRENTE;
		double uFundo = q.nextDouble();
		double uLado = q.nextDouble();
		double giro = (q.nextDouble() * 2 - 1) * GIRO;
		boolean torto = q.nextDouble() < TETO_TORTO;
		boolean tortoParaDireita = q.nextBoolean();
		// os da bicicleta (o primeiro é o do sorteouBicicleta)
		SplittableRandom qb = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_BICICLETA));
		qb.nextDouble();
		double uParede = qb.nextDouble();
		boolean ladoMais = qb.nextBoolean();
		double uAoLongo = qb.nextDouble();
		boolean bicicletaParaAPorta = qb.nextBoolean();
		double inclinacao = INCLINACAO_MINIMA + qb.nextDouble() * (INCLINACAO_MAXIMA - INCLINACAO_MINIMA);
		// a parede da bicicleta: com o carro, um dos lados (o carro chega para o outro); sem ele, o fundo em NO_FUNDO
		int parede = comCarro || uParede >= NO_FUNDO ? (ladoMais ? 1 : -1) : 0;
		List<Item> l = new ArrayList<>();
		Carro carro = null;
		if (comCarro) {
			carro = carro(p, v, g, k, cidade, uTipo, deFrente, uFundo, uLado, giro, torto, tortoParaDireita, comBicicleta ? -parede : 0);
			if (carro != null) {
				String cena = e == Obras4R.EstadoDaGaragem.DESABADA ? "amassado" : deFrente ? "de_frente" : "de_re";
				l.add(new Item(carro, cena, e));
			}
		}
		if (comBicicleta) {
			Carro b = bicicleta(p, v, g, k, cidade, parede, uAoLongo, bicicletaParaAPorta, inclinacao, carro);
			if (b != null) {
				l.add(new Item(b, parede == 0 ? "encostada_no_fundo" : "encostada_do_lado", e));
			}
		}
		return List.copyOf(l);
	}

	/**
	 * O CARRO da garagem: o tipo pela Mistura da rua da cidade entre os de passeio que cabem no fundo, de frente para a porta ou de ré, no meio
	 * do lado (ou chegado para o lado 'chega': -1, 1; 0 no meio, com um tico de folga), num ponto sorteado do fundo; o estado pela Frota (um
	 * grau a menos de ferrugem, abrigado; as portas fechadas), os amassados da vaga e, na desabada, o teto afundado ou torto. Null: não cabe.
	 */
	static Carro carro(Predio p, Volume v, Obras4R.Garagem g, Comodo k, Frota.Cidade cidade, double uTipo, boolean deFrente, double uFundo, double uLado,
			double giro, boolean torto, boolean tortoParaDireita, int chega) {
		Mistura.Lugar lugar = cidade.metropole() ? Mistura.Lugar.RUA_METROPOLE : Mistura.Lugar.RUA_VILA;
		List<TipoDeCarro> cabem = new ArrayList<>();
		int total = 0;
		for (TipoDeCarro t : CARROS) {
			if (t.comprimento / 16.0 + 2 * MARGEM + 0.1 <= k.fundo() && t.largura / 16.0 + 2 * MARGEM <= k.largura()) {
				cabem.add(t);
				total += Mistura.peso(t, lugar);
			}
		}
		if (cabem.isEmpty() || total <= 0) {
			return null;
		}
		TipoDeCarro tipo = cabem.get(0);
		double alvo = uTipo * total;
		for (TipoDeCarro t : cabem) {
			alvo -= Mistura.peso(t, lugar);
			if (alvo < 0) {
				tipo = t;
				break;
			}
		}
		boolean desabada = g.estado() == Obras4R.EstadoDaGaragem.DESABADA;
		SplittableRandom qe = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DO_ESTADO));
		Frota.Sorteio so = Frota.sorteio(qe, 0, false).doTipo(tipo, lugar, cidade, p.semente());
		SplittableRandom qa = new SplittableRandom(Povoados.mistura(so.semente() ^ SAL_DO_ESTADO));
		int amassado = Amassado.sortear(Amassado.Situacao.VAGA, qa, false);
		if (desabada) {
			// amassado de cima: o teto que caiu nele
			amassado = Amassado.mais(amassado, Amassado.Zona.TETO, torto ? (tortoParaDireita ? Amassado.TETO_D : Amassado.TETO_E) : Amassado.AFUNDADO);
		}
		float rumo = Comodo.rumo(deFrente ? k.fx() : -k.fx(), deFrente ? k.fz() : -k.fz()) + (float) giro;
		// o estado antes do lugar (o vidro e as portas pelo amassado não dependem de onde ele fica): as portas fechadas (aberta, a porta bateria na
		// parede) e a ferrugem de um grau a menos sob o teto que ficou
		Carro molde = Amassado.coerente(so.em(tipo, 0, 0, g.y(), rumo, 0, 0, Postura.Apoio.CHAO, amassado, 0), qa);
		int ferrugem = desabada ? molde.ferrugem() : Math.max(1, molde.ferrugem() - 1);
		molde = new Carro(tipo, 0, 0, g.y(), rumo, 0, 0, Postura.Apoio.CHAO, molde.cor(), molde.cor2(), ferrugem, molde.vidro(), molde.rodas(), -1,
				molde.portaFaltando(), molde.amassado(), molde.extras(), 0, molde.semente());
		double meioComprido = tipo.comprimento / 32.0;
		double meioLargo = tipo.largura / 32.0;
		double livreNoFundo = Math.max(0, k.fundo() - 2 * meioComprido - 2 * MARGEM - 0.1);
		double livreNoLado = Math.max(0, k.largura() - 2 * meioLargo - 2 * MARGEM - 0.1);
		if (desabada) {
			return naDesabada(molde, p, v, g, k, uFundo, uLado);
		}
		double b = chega != 0 ? chega * livreNoLado / 2 : (uLado - 0.5) * Math.min(livreNoLado, 0.25);
		// os lugares ao longo do fundo: o sorteado, e o meio e os passos de um quarto
		double[] lugares = {(uFundo - 0.5) * livreNoFundo, 0, 0.25, -0.25, 0.5, -0.5};
		for (double a : lugares) {
			if (Math.abs(a) > livreNoFundo / 2 + 1e-9) {
				continue;
			}
			double[] w = k.mundo(a, b);
			Carro c = molde.comLugar(w[0], w[1], g.y());
			if (dentro(c, k, MARGEM) && livre(c, p, v) && Pegada.temMeio(c)) {
				return c;
			}
		}
		return null;
	}

	/**
	 * O CARRO NA DESABADA: ele toma as células do entulho em que fica (o Estacionar), e o carro no meio da garagem de 4 de fundo tomaria todas.
	 * Entre os lugares que servem (o meio e as pontas do fundo, os dois lados e o meio do lado, com o carro chegado até a MARGEM da parede pela
	 * caixa dele), o que deixa MAIS ENTULHO À MOSTRA (as células do chão do cômodo com o entulho fora da Pegada): chegado para um lado, a coluna
	 * do outro fica com o entulho; na de 5, a fileira da ponta também. O empate fica com o primeiro (o lado e a ponta sorteados vêm antes);
	 * nenhuma célula de entulho fica encostando nele (semEntulhoEncostado). Null: nenhum serve.
	 */
	static Carro naDesabada(Carro molde, Predio p, Volume v, Obras4R.Garagem g, Comodo k, double uFundo, double uLado) {
		// o quanto ele anda até a MARGEM de cada parede, pela caixa dele no meio do cômodo
		double[] w0 = k.mundo(0, 0);
		double[] r = pontas(molde.comLugar(w0[0], w0[1], g.y()), k);
		double ao = Math.max(0, k.fundo() / 2 - MARGEM - Math.max(-r[0], r[1]));
		double lado = Math.max(0, k.largura() / 2 - MARGEM - Math.max(-r[2], r[3]));
		double s = uLado < 0.5 ? -1 : 1;
		double f = uFundo < 0.5 ? -1 : 1;
		Carro melhor = null;
		int aMostra = -1;
		for (double b : new double[] {s * lado, -s * lado, 0}) {
			for (double a : new double[] {f * ao, -f * ao, 0}) {
				double[] w = k.mundo(a, b);
				Carro c = molde.comLugar(w[0], w[1], g.y());
				if (!dentro(c, k, MARGEM - 1e-9) || !livre(c, p, v) || !Pegada.temMeio(c) || !semEntulhoEncostado(c, p, v)) {
					continue;
				}
				int n = entulhoAMostra(c, p, v, g);
				if (n > aMostra) {
					melhor = c;
					aMostra = n;
				}
			}
		}
		return melhor;
	}

	/** As células do chão do cômodo (o y do chão da garagem) com o entulho da desabada que ficam fora da Pegada do carro 'c'. */
	static int entulhoAMostra(Carro c, Predio p, Volume v, Obras4R.Garagem g) {
		java.util.Set<Long> doCarro = new java.util.HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			doCarro.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
		}
		int n = 0;
		for (int x = g.x0(); x <= g.x1(); x++) {
			for (int z = g.z0(); z <= g.z1(); z++) {
				Peca e = v.em(x - p.x0(), g.y() - p.piso(), z - p.z0());
				if ((e == Peca.ENTULHO || e == Peca.ENTULHO_LAJE) && !doCarro.contains(Montagem.chave(x, g.y(), z))) {
					n++;
				}
			}
		}
		return n;
	}

	/**
	 * A BICICLETA encostada na parede 'parede' (1 a do lado +s, -1 a do lado -s, 0 a do fundo): ao comprido dela, a frente para a porta ou para o
	 * fundo, num ponto sorteado; inclinada para a parede (o lado da rolagem que a leva para ela) e chegada até o VAO dela; longe do carro (FOLGA).
	 * Null: não cabe (a outra parede do lado é tentada antes de desistir).
	 */
	static Carro bicicleta(Predio p, Volume v, Obras4R.Garagem g, Comodo k, Frota.Cidade cidade, int parede, double uAoLongo, boolean paraAPorta,
			double inclinacao, Carro carro) {
		TipoDeCarro t = TipoDeCarro.BICICLETA;
		SplittableRandom qe = new SplittableRandom(Povoados.mistura(p.semente() ^ SAL_DA_BICICLETA ^ SAL_DO_ESTADO));
		Frota.Sorteio so = Frota.sorteio(qe, 0, false).doTipo(t, Mistura.Lugar.RUA_VILA, cidade, p.semente());
		int[] paredes = parede == 0 ? new int[] {0} : new int[] {parede, -parede};
		for (int pa : paredes) {
			// ao comprido da parede: a do lado corre ao longo da frente; a do fundo, ao longo do lado
			double ux = pa == 0 ? k.sx() : k.fx();
			double uz = pa == 0 ? k.sz() : k.fz();
			float rumo = Comodo.rumo(paraAPorta ? ux : -ux, paraAPorta ? uz : -uz);
			double comprido = pa == 0 ? k.largura() : k.fundo();
			double sobra = Math.max(0, comprido - t.comprimento / 16.0 - 2 * MARGEM - 0.1);
			double ao = (uAoLongo - 0.5) * sobra;
			// o meio da faixa da parede, primeiro: o lado da rolagem que leva o alto da bicicleta para a parede
			double[] w0 = pa == 0 ? k.mundo(-k.fundo() / 2 + 0.5, ao) : k.mundo(ao, pa * (k.largura() / 2 - 0.5));
			Carro c = so.em(t, w0[0], w0[1], g.y(), rumo, 0, (float) inclinacao, Postura.Apoio.BICICLETARIO, 0, 0);
			if (!inclinaParaAParede(c, k, pa)) {
				// a rolagem positiva desce a direita (Postura): virada para o outro lado, a inclinação troca de sinal
				c = c.comAngulos(0, (float) -inclinacao);
			}
			// chegada até o vão da parede
			double falta = (pa == 0 ? k.fundo() / 2 : k.largura() / 2) - VAO - paraAParede(c, k, pa);
			double nx = pa == 0 ? -k.fx() : pa * k.sx();
			double nz = pa == 0 ? -k.fz() : pa * k.sz();
			c = c.comLugar(c.x() + nx * falta, c.z() + nz * falta, g.y());
			if (!dentro(c, k, VAO / 2) || !livre(c, p, v) || !Pegada.temMeio(c)
					|| carro != null && (encosta(c, carro, k, FOLGA) || dividemCelula(c, carro))) {
				continue;
			}
			return c;
		}
		return null;
	}

	/** O alto da bicicleta (o ponto de 1 bloco de altura no meio dela) fica mais perto da parede 'pa' que o pé? */
	static boolean inclinaParaAParede(Carro c, Comodo k, int pa) {
		Postura.Matriz m = Postura.matriz(c);
		double[] pe = m.noMundo(0, 0, 0);
		double[] alto = m.noMundo(0, 1, 0);
		double[] lp = k.local(c.x() + pe[0], c.z() + pe[2]);
		double[] la = k.local(c.x() + alto[0], c.z() + alto[2]);
		return pa == 0 ? la[0] < lp[0] : pa * la[1] > pa * lp[1];
	}

	/** Os dois veículos têm alguma célula em comum (o bloco do meio de um entraria sempre, por cima do pedaço do outro)? */
	static boolean dividemCelula(Carro a, Carro b) {
		java.util.Set<Long> celulas = new java.util.HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(b)) {
			celulas.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
		}
		for (Pegada.Celula cel : Pegada.celulas(a)) {
			if (celulas.contains(Montagem.chave(cel.x(), cel.y(), cel.z()))) {
				return true;
			}
		}
		return false;
	}

	// ============================================================================================== as conferências
	/** As pontas do veículo no cômodo: {a mínima, a máxima, b mínima, b máxima, o alto (y no mundo)}, pelos cantos das caixas na pose. */
	static double[] pontas(Carro c, Comodo k) {
		Postura.Matriz m = Postura.matriz(c);
		double[] r = {Double.MAX_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] cx : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(cx[(i & 1) == 0 ? 0 : 3], cx[(i & 2) == 0 ? 1 : 4], cx[(i & 4) == 0 ? 2 : 5]);
				double[] ab = k.local(c.x() + w[0], c.z() + w[2]);
				r[0] = Math.min(r[0], ab[0]);
				r[1] = Math.max(r[1], ab[0]);
				r[2] = Math.min(r[2], ab[1]);
				r[3] = Math.max(r[3], ab[1]);
				r[4] = Math.max(r[4], c.chao() + w[1]);
			}
		}
		return r;
	}

	/** O quanto o veículo chega na parede 'pa' (1 a do lado +s, -1 a do lado -s, 0 a do fundo), a partir do meio do cômodo. */
	static double paraAParede(Carro c, Comodo k, int pa) {
		double[] r = pontas(c, k);
		return pa == 0 ? -r[0] : pa > 0 ? r[3] : -r[2];
	}

	/** O veículo fica dentro do cômodo, a 'folga' das paredes e da porta, e abaixo do teto (o y 3 do cômodo)? */
	static boolean dentro(Carro c, Comodo k, double folga) {
		double[] r = pontas(c, k);
		return r[0] >= -k.fundo() / 2 + folga && r[1] <= k.fundo() / 2 - folga && r[2] >= -k.largura() / 2 + folga && r[3] <= k.largura() / 2 - folga
				&& r[4] <= c.chao() + 3 - folga;
	}

	/** Os dois veículos ficam a menos de 'folga' um do outro (as pontas no cômodo, alinhadas a ele)? */
	static boolean encosta(Carro a, Carro b, Comodo k, double folga) {
		double[] ra = pontas(a, k);
		double[] rb = pontas(b, k);
		return ra[0] < rb[1] + folga && rb[0] < ra[1] + folga && ra[2] < rb[3] + folga && rb[2] < ra[3] + folga;
	}

	/** Cada célula do veículo é de ar no desenho (o entulho da desabada também: o carro o toma no Estacionar)? */
	static boolean livre(Carro c, Predio p, Volume v) {
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			Peca e = v.em(cel.x() - p.x0(), cel.y() - p.piso(), cel.z() - p.z0());
			if (e != Peca.AR && e != Peca.NADA && e != Peca.ENTULHO && e != Peca.ENTULHO_LAJE) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Na desabada: nenhuma célula de entulho do chão (o y 1 do cômodo) fica tocando o carro sem ser dele (a Pegada pega a coluna com 3 das 16
	 * retas; a beira do carro numa coluna com menos, com o entulho, atravessaria o bloco). As colunas que as caixas tocam, pelos cantos.
	 */
	static boolean semEntulhoEncostado(Carro c, Predio p, Volume v) {
		java.util.Set<Long> doCarro = new java.util.HashSet<>();
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			doCarro.add(Estacionar.coluna(cel.x(), cel.z()));
		}
		Postura.Matriz m = Postura.matriz(c);
		for (double[] cx : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			// a caixa no chão, em passos de até 2 px, as beiras inclusive (as colunas que ela toca)
			int nx = Math.max(1, (int) Math.ceil((cx[3] - cx[0]) / 0.125));
			int nz = Math.max(1, (int) Math.ceil((cx[5] - cx[2]) / 0.125));
			for (int i = 0; i <= nx; i++) {
				for (int j = 0; j <= nz; j++) {
					double x = cx[0] + 0.01 + (cx[3] - cx[0] - 0.02) * i / nx;
					double z = cx[2] + 0.01 + (cx[5] - cx[2] - 0.02) * j / nz;
					double[] w = m.noMundo(x, cx[1], z);
					int bx = (int) Math.floor(c.x() + w[0]);
					int bz = (int) Math.floor(c.z() + w[2]);
					if (doCarro.contains(Estacionar.coluna(bx, bz))) {
						continue;
					}
					Peca e = v.em(bx - p.x0(), (int) Math.floor(c.chao() + 1e-6) - p.piso(), bz - p.z0());
					if (e == Peca.ENTULHO || e == Peca.ENTULHO_LAJE) {
						return false;
					}
				}
			}
		}
		return true;
	}

	// ============================================================================================== a busca
	/**
	 * A busca do /dd veiculos4c (Busca4C2): o carro das garagens que não desabaram ("carro_na_garagem"), o amassado da desabada
	 * ("carro_na_desabada") e a bicicleta ("bicicleta_na_garagem"), das casas das cidades (as plantas célula a célula) que ficam no retângulo,
	 * pela mesma conta do mundo (o daCasa). O alvo é o meio do veículo; o texto diz o estado da garagem (a fechada esconde o carro).
	 */
	static void achar(Rodovias r, List<Planta> cidades, String coisa, int x0, int z0, int x1, int z1, List<Busca4C2.Achado> l) {
		for (Planta planta : cidades) {
			for (Predio p : planta.predios()) {
				if (p.tipo() != Predio.Tipo.CASA || p.x1() < x0 || p.x0() > x1 || p.z1() < z0 || p.z0() > z1) {
					continue;
				}
				for (Item it : daCasa(r, planta, p)) {
					Carro c = it.carro();
					boolean bicicleta = c.tipo() == TipoDeCarro.BICICLETA;
					boolean desabada = it.estado() == Obras4R.EstadoDaGaragem.DESABADA;
					boolean serve = switch (coisa) {
						case "bicicleta_na_garagem" -> bicicleta;
						case "carro_na_desabada" -> !bicicleta && desabada;
						default -> !bicicleta && !desabada;
					};
					if (serve) {
						l.add(new Busca4C2.Achado(new Veiculos4C.Alvo(c.x(), c.chao(), c.z(), c.rumo(), String.format(java.util.Locale.ROOT,
								"%s (na garagem %s: %s) em (%.1f, %.1f, %.1f)", c.tipo().nome(), it.estado().name().toLowerCase(java.util.Locale.ROOT), it.cena(),
								c.x(), c.chao(), c.z())), c, null, null));
					}
				}
			}
		}
	}

	// ============================================================================================== a vitrine
	/** Um item da vitrine: o veículo e a cena (o nome). */
	public record NaVitrine(Carro carro, String cena) {
	}

	/**
	 * Os da vitrine do /dd veiculos4c (o devilsden_dev, VitrineDa4C), um a cada 'passo' blocos a partir de (x, z), no chão 'y', no 'rumo' (o da
	 * fileira): o sedã amassado de cima da garagem desabada (o teto afundado, sem os vidros) e a bicicleta encostada numa parede de mentira (o
	 * porDaVitrine a põe, de 3 blocos de comprido e 2 de alto, do lado -z da bicicleta), inclinada 8 graus para ela.
	 */
	public static List<NaVitrine> vitrine(double x, double passo, double z, int y, float rumo) {
		List<NaVitrine> l = new ArrayList<>();
		TipoDeCarro sd = TipoDeCarro.SEDA;
		int amassado = Amassado.com(0, Amassado.Zona.TETO, Amassado.AFUNDADO);
		l.add(new NaVitrine(new Carro(sd, x, z, y, rumo, 0, 0, Postura.Apoio.CHAO, 0x8C2A24, -1, 2, 2, 0, -1, -1, amassado, 0, 0, 0x6A2A_0001L),
				"carro amassado de cima (a garagem desabada): o teto afundado, sem os vidros"));
		TipoDeCarro bc = TipoDeCarro.BICICLETA;
		// a parede de mentira do lado -z (o bloco bz - 1, ao comprido do rumo da fileira); a bicicleta inclinada para ela (o alto mais para -z
		// que o pé) e chegada até o VAO da face dela (o z bz)
		int bx = (int) Math.floor(x + passo);
		int bz = (int) Math.floor(z);
		Carro c = new Carro(bc, bx + 0.5, bz + 0.5, y, rumo, 0, 8, Postura.Apoio.BICICLETARIO, 0x2E4A6E, -1, 1, 0, 0, -1, -1, 0, bc.bit("cesta"), 0,
				0x6A2A_0002L);
		Postura.Matriz m = Postura.matriz(c);
		if (m.noMundo(0, 1, 0)[2] >= m.noMundo(0, 0, 0)[2]) {
			c = c.comAngulos(0, -8);
		}
		c = c.comLugar(c.x(), c.z() - (minZ(c) - bz - VAO), y);
		List<int[]> blocos = new ArrayList<>();
		for (int dx = -1; dx <= 1; dx++) {
			for (int dy = 0; dy < 2; dy++) {
				blocos.add(new int[] {bx + dx, y + dy, bz - 1});
			}
		}
		DA_VITRINE.put(c, List.copyOf(blocos));
		l.add(new NaVitrine(c, "bicicleta encostada na parede da garagem (a de mentira), inclinada 8 graus para ela"));
		return l;
	}

	/** O menor z do mundo das caixas da bicicleta na pose (a vitrine: a parede fica do lado -z). */
	private static double minZ(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double r = Double.MAX_VALUE;
		for (double[] cx : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			for (int i = 0; i < 8; i++) {
				double[] w = m.noMundo(cx[(i & 1) == 0 ? 0 : 3], cx[(i & 2) == 0 ? 1 : 4], cx[(i & 4) == 0 ? 2 : 5]);
				r = Math.min(r, c.z() + w[2]);
			}
		}
		return r;
	}

	/** Os blocos de mentira da bicicleta 'c' da vitrine (a parede), antes dela. Nada para os outros veículos. */
	public static void porDaVitrine(WorldGenLevel level, Carro c, BlockPos.MutableBlockPos pos) {
		List<int[]> blocos = c == null ? null : DA_VITRINE.get(c);
		if (blocos == null) {
			return;
		}
		for (int[] b : blocos) {
			level.setBlock(pos.set(b[0], b[1], b[2]), BlocosRuinas.REBOCO.defaultBlockState(), 2);
		}
	}
}
