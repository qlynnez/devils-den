package com.devilsden.ruinas.nascer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.world.Difficulty;

/**
 * ONDE O JOGADOR NASCE, PELA CONTA (a frente J1 dos ajustes da Alpha, 26/11/2026; o pedido do dono de 22/11/2026, em
 * docs/design/04-ajustes-da-alpha.md: "no modo fácil e no modo médio a pessoa vai spawnar numa cidade grande. No modo difícil ela vai
 * spawnar numa vila. No modo hardcore ela vai spawnar no meio do nada, aleatoriamente, sem cidade, sem nada"). Conta pura, sem gerar
 * chunk: o mundo só entra no LugarSeguro.
 * <ul>
 * <li><b>A tabela</b> (alvo): o Hardcore no ermo; o Difícil na vila; o Normal, o Fácil e o Pacífico na metrópole (o Pacífico como o Fácil:
 * o padrão do integrador). O Fácil vai para o centro da megalópole quando ela existir: muda uma linha.</li>
 * <li><b>Os alvos</b> (maisPerto): a metrópole e a vila mais perto de (0,0), pelas células em ANÉIS (a lição a-busca-larga-ve-so-o-meio:
 * o metropolePerto de 3×3 células falha em ~1 de 300 mundos), com a parada exata. Pelo centro, nunca pelo raio: a J2 cresce os raios e
 * mantém os centros.</li>
 * <li><b>O ponto no miolo</b> (pontoNoMiolo e naCalcada): pela semente da cidade, um ponto de DMIN a 1/3 do raio do centro (o centro
 * exato fica fora: "nada com cara de padrão"), levado à calçada da rua mais perto; na vila, também a praça. A altura dos pés de cada
 * coluna candidata sai da mesma conta da Estrada (pesDaConta).</li>
 * <li><b>O Hardcore</b> (pontoDoErmo): pontos uniformes num anel de 2 a 10 km da origem, pela semente do mundo; o LongeDeTudo recusa os
 * que ficam perto de alguma coisa.</li>
 * </ul>
 * Como funciona: docs/arquitetura/06-o-chao-do-mundo.md, "Onde o jogador nasce".
 */
public final class OndeONascer {
	/** O modo da criação do mundo: a dificuldade, ou o Hardcore (que trava o Difícil). */
	public enum Modo { PACIFICO, FACIL, NORMAL, DIFICIL, HARDCORE }

	/** O tipo de lugar onde se nasce. */
	public enum Alvo { METROPOLE, VILA, ERMO }

	/** O sal do ponto sorteado no miolo da cidade (a faixa da J1, 0xA1FA_60NN: o comum-jogabilidade, item 4). */
	static final long SAL_PONTO = 0xA1FA_6001L;
	/** O sal dos pontos do Hardcore. */
	static final long SAL_ERMO = 0xA1FA_6002L;

	/** Até quantas voltas de células a busca dos alvos vai: a metrópole, 6 × 6.144 (~37 km); a vila, 8 × 2.048 (~16 km). */
	static final int VOLTAS_METROPOLE = 6;
	static final int VOLTAS_VILA = 8;
	/** O ponto no miolo começa a DMIN do centro: na metrópole, fora da rotatória (o quadrado da praça, PRACA = 26); na vila, fora do monumento. */
	public static final int DMIN_METROPOLE = PlantaDaMetropole.PRACA + 4;
	public static final int DMIN_VILA = 3;
	/** O monumento da praça da vila (a base de 3 × 3 no meio, com 1 de folga): fora dos candidatos. */
	static final int MONUMENTO = 2;
	/** O anel do Hardcore, em blocos da origem. */
	public static final int ERMO_DE = 2000;
	public static final int ERMO_ATE = 10000;

	/** A coluna não é candidata (a conta não sabe a altura dos pés dela, ou ela fica fora do miolo). */
	public static final int NAO_E = LugarSeguro.NAO_E;

	private OndeONascer() {
	}

	/** O modo pela dificuldade e pelo Hardcore lidos na criação (o level.getDifficulty() e o server.isHardcore()). */
	public static Modo modo(Difficulty dificuldade, boolean hardcore) {
		if (hardcore) {
			return Modo.HARDCORE;
		}
		return switch (dificuldade) {
			case PEACEFUL -> Modo.PACIFICO;
			case EASY -> Modo.FACIL;
			case NORMAL -> Modo.NORMAL;
			case HARD -> Modo.DIFICIL;
		};
	}

	/** A tabela do dono (o pedido da J1, 3.2). */
	public static Alvo alvo(Modo modo) {
		return switch (modo) {
			case HARDCORE -> Alvo.ERMO;
			case DIFICIL -> Alvo.VILA;
			// o Fácil vai para o centro da megalópole quando ela existir (a rota nova, em espera): só esta linha muda
			case FACIL, NORMAL, PACIFICO -> Alvo.METROPOLE;
		};
	}

	// =================================================================================== os alvos
	/**
	 * Os 'quantos' povoados do alvo (a metrópole ou a vila) mais perto de (x, z), na ordem da distância do CENTRO deles, pelas células em
	 * anéis. A parada é exata: depois da volta v, toda célula da volta v + 1 fica a mais de v × célula do ponto (o ponto está dentro da
	 * célula do meio), então nenhum povoado de fora passa à frente dos achados. Lista vazia: nenhum até a última volta.
	 */
	public static List<Povoado> maisPerto(Povoados povoados, Alvo alvo, int x, int z, int quantos) {
		if (alvo == Alvo.ERMO) {
			throw new IllegalArgumentException("o ermo não é um povoado");
		}
		boolean metropole = alvo == Alvo.METROPOLE;
		int celula = metropole ? Povoados.CELULA_METROPOLE : Povoados.CELULA_VILA;
		int voltas = metropole ? VOLTAS_METROPOLE : VOLTAS_VILA;
		int c0x = Math.floorDiv(x, celula);
		int c0z = Math.floorDiv(z, celula);
		Comparator<Povoado> ordem = Comparator.<Povoado>comparingDouble(p -> p.distancia(x, z)).thenComparingInt(Povoado::x)
				.thenComparingInt(Povoado::z);
		List<Povoado> achados = new ArrayList<>();
		for (int v = 0; v <= voltas; v++) {
			for (int i = -v; i <= v; i++) {
				for (int j = -v; j <= v; j++) {
					if (Math.max(Math.abs(i), Math.abs(j)) != v) {
						continue;
					}
					Povoado p = metropole ? povoados.metropoleDaCelula(c0x + i, c0z + j) : soVila(povoados.noDaCelula(c0x + i, c0z + j));
					if (p != null) {
						achados.add(p);
					}
				}
			}
			achados.sort(ordem);
			if (achados.size() >= quantos && achados.get(quantos - 1).distancia(x, z) <= (double) v * celula) {
				break;
			}
		}
		return List.copyOf(achados.subList(0, Math.min(quantos, achados.size())));
	}

	/** O nó da célula de vila, se for vila (a célula da metrópole devolve a metrópole: fora). */
	private static Povoado soVila(Povoado no) {
		return no != null && no.tipo() == Povoados.Tipo.VILA ? no : null;
	}

	// ======================================================================= o ponto no miolo da cidade
	/** A cidade pela conta: o centro, as ruas (na vila, as rodovias que chegam nela antes, como a Estrada), o greide, o desgaste e o piso da praça da vila. */
	public record Cidade(Povoado centro, boolean vila, List<Trecho> ruas, Greide greide, Desgaste desgaste, int pisoDaPraca) {
	}

	/** A metrópole pela planta dela (as ruas da grade: no miolo, a rodovia que chega já terminou na primeira rua). */
	public static Cidade metropole(PlantaDaMetropole planta, Greide greide, Desgaste desgaste) {
		return new Cidade(planta.metropole(), false, planta.ruas(), greide, desgaste, Integer.MIN_VALUE);
	}

	/** A vila pela planta dela, com as rodovias que chegam no centro (a Estrada as constrói até lá) e o piso da praça. */
	public static Cidade vila(PlantaDaVila planta, List<Trecho> rodovias, Greide greide, Desgaste desgaste) {
		int piso = Integer.MIN_VALUE;
		for (Predio p : planta.predios()) {
			if (p.tipo() == Predio.Tipo.PRACA) {
				piso = p.piso();
				break;
			}
		}
		List<Trecho> ruas = new ArrayList<>(rodovias);
		ruas.addAll(planta.ruas());
		return new Cidade(planta.vila(), true, List.copyOf(ruas), greide, desgaste, piso);
	}

	/** O miolo começa a esta distância do centro. */
	public static int dMin(Cidade c) {
		return c.vila() ? DMIN_VILA : DMIN_METROPOLE;
	}

	/** E vai até 1/3 do raio (pelo menos 4 além do começo). */
	public static double dMax(Cidade c) {
		return Math.max(dMin(c) + 4, c.centro().raio() / 3.0);
	}

	/**
	 * O k-ésimo ponto sorteado no miolo (k = 0, 1, 2...), pela semente da cidade (a mesma semente do mundo dá o mesmo ponto; outra
	 * semente, outro): uniforme na área do anel de dMin a dMax em volta do centro. Ainda não é a calçada (naCalcada).
	 */
	public static int[] pontoNoMiolo(Cidade c, int k) {
		Povoado centro = c.centro();
		long h = Povoados.mistura(centro.semente() ^ SAL_PONTO ^ Povoados.mistura(k + 1L));
		double u = (h >>> 11) * 0x1.0p-53;
		double w = (Povoados.mistura(h ^ 1L) >>> 11) * 0x1.0p-53;
		double de = dMin(c);
		double ate = dMax(c);
		double d = Math.sqrt(de * de + u * (ate * ate - de * de));
		double a = 2 * Math.PI * w;
		return new int[] {(int) Math.floor(centro.x() + 0.5 + d * Math.cos(a)), (int) Math.floor(centro.z() + 0.5 + d * Math.sin(a))};
	}

	/**
	 * O ponto levado à calçada: se a coluna já é candidata, ela; senão, o meio da calçada da rua mais perto (só as ruas de povoado), na mesma
	 * estação e do lado do ponto. A espiral do LugarSeguro anda dali.
	 */
	public static int[] naCalcada(Cidade c, int[] ponto) {
		int x = ponto[0];
		int z = ponto[1];
		if (pesDaConta(c, x, z) != NAO_E) {
			return new int[] {x, z};
		}
		Trecho melhor = null;
		Posicao pm = null;
		for (Trecho t : c.ruas()) {
			if (!t.rua()) {
				continue;
			}
			Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5);
			if (p != null && (pm == null || Math.abs(p.lado()) < Math.abs(pm.lado()))) {
				melhor = t;
				pm = p;
			}
		}
		if (melhor == null) {
			return new int[] {x, z};
		}
		double lado = Math.copySign(melhor.via().meiaPista + 1.0, pm.lado() == 0 ? 1.0 : pm.lado());
		double[] q = Povoados.pontoNaEstacao(melhor, pm.estacao());
		double[] dir = Povoados.direcaoNaEstacao(melhor, pm.estacao());
		// o lado positivo é o da normal (-dirZ, dirX), como no Povoados.posicao
		return new int[] {(int) Math.floor(q[0] - dir[1] * lado), (int) Math.floor(q[1] + dir[0] * lado)};
	}

	/**
	 * Os PÉS que a conta espera na coluna (x, z), ou NAO_E (a coluna não é candidata): no miolo (de dMin a dMax + 2 do centro), na praça da
	 * vila (fora do monumento) o piso da praça + 1; na calçada de uma rua de povoado (o Leito da Estrada), o topo da calçada
	 * (Leito.topoDaCalcada) quando ele é inteiro. A calçada com a LAJE de cima (meio bloco) fica fora: a laje não tem a face de cima cheia,
	 * e o jogo poria os pés dentro dela. Os dois casos ficam dentro do ±1 do chão da planta (o pedido, 3.4), e mais justos: o que estiver
	 * em cima da calçada (o carro, o entulho, a peça da rua) não bate.
	 */
	public static int pesDaConta(Cidade c, int x, int z) {
		Povoado centro = c.centro();
		double d = centro.distancia(x, z);
		if (d < dMin(c) || d > dMax(c) + 2) {
			return NAO_E;
		}
		int cheb = Math.max(Math.abs(x - centro.x()), Math.abs(z - centro.z()));
		if (c.vila() && cheb <= PlantaDaVila.PRACA) {
			return cheb <= MONUMENTO || c.pisoDaPraca() == Integer.MIN_VALUE ? NAO_E : c.pisoDaPraca() + 1;
		}
		Leito l = Leito.em(c.ruas(), x, z);
		if (l == null || l.faixa() != Leito.Faixa.CALCADA || !l.rua().rua()) {
			return NAO_E;
		}
		double topo = Leito.topoDaCalcada(c.desgaste(), x, z, c.greide().altura(l.rua(), l.estacao()));
		return topo == Math.floor(topo) ? (int) topo : NAO_E;
	}

	/**
	 * O RUMO DO 1º OLHAR na cidade (a proposta da frente, o pedido 3.7): na calçada, AO LONGO DA RUA da coluna, para o lado do centro. Olhar
	 * direto para o centro dava na parede do prédio da frente: na 1ª rodada (26/11/2026, a semente do dono, o Normal), o yaw 19 do centro
	 * encostou a câmera na fachada a 2 blocos; ao longo da rua, o 1º olhar é a rua com os prédios dos dois lados. Na praça da vila (aberta),
	 * para o centro: o monumento.
	 */
	public static float yawNaCidade(Cidade c, int x, int z) {
		Povoado centro = c.centro();
		int cheb = Math.max(Math.abs(x - centro.x()), Math.abs(z - centro.z()));
		Leito l = c.vila() && cheb <= PlantaDaVila.PRACA ? null : Leito.em(c.ruas(), x, z);
		if (l == null) {
			return yawPara(x, z, centro.x(), centro.z());
		}
		double[] d = Povoados.direcaoNaEstacao(l.rua(), l.estacao());
		double ax = centro.x() - x;
		double az = centro.z() - z;
		double sinal = d[0] * ax + d[1] * az < 0 ? -1 : 1;
		// o + 0.0F tira o -0 (o "yaw -0" da linha do log): o -0,0 + 0,0 é +0,0
		return (float) Math.toDegrees(Math.atan2(-d[0] * sinal, d[1] * sinal)) + 0.0F;
	}

	/** O yaw (em graus, o do jogo: 0 olha para +z, 90 para -x) de quem está em (x, z) e olha para (alvoX, alvoZ). */
	public static float yawPara(int x, int z, int alvoX, int alvoZ) {
		double dx = alvoX + 0.5 - (x + 0.5);
		double dz = alvoZ + 0.5 - (z + 0.5);
		return (float) Math.toDegrees(Math.atan2(-dx, dz)) + 0.0F;
	}

	// ============================================================================== o Hardcore
	/**
	 * O k-ésimo ponto do Hardcore (k = 0, 1, 2...), pela semente do mundo (o dado dos povoados): uniforme na área do anel de ERMO_DE a
	 * ERMO_ATE da origem. O LongeDeTudo diz se ele serve.
	 */
	public static int[] pontoDoErmo(Povoados povoados, int k) {
		double u = povoados.dado(SAL_ERMO, k, 1);
		double w = povoados.dado(SAL_ERMO, k, 2);
		double de = ERMO_DE;
		double ate = ERMO_ATE;
		double r = Math.sqrt(de * de + u * (ate * ate - de * de));
		double a = 2 * Math.PI * w;
		return new int[] {(int) Math.floor(r * Math.cos(a)), (int) Math.floor(r * Math.sin(a))};
	}
}
