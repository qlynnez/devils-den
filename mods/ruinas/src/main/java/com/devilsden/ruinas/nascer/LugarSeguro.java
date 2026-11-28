package com.devilsden.ruinas.nascer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * O PONTO SEGURO, CONFERIDO NO MUNDO (a frente J1, 26/11/2026; a lição a-conta-nao-e-o-mundo: a conta diz onde a calçada deveria estar,
 * o mundo diz o que nasceu ali). Uma coluna serve para nascer quando:
 * <ul>
 * <li>o bloco mais alto que não é ar é o APOIO, com a face de cima cheia e sem líquido (nada acima dos pés: o céu à vista, pela altura do
 * WORLD_SURFACE, sem depender da luz do chunk recém-gerado). Com o spawnRadius 0, o jogo põe o jogador exatamente em cima dele
 * (o PlayerRespawnLogic.getOverworldRespawnPos: o 1º bloco de face cheia de cima para baixo);</li>
 * <li>os 3 blocos debaixo do apoio são cubos cheios (tira a ponte, o telhado, a boca do metrô e o buraco);</li>
 * <li>os pés batem com a conta (pesDaConta: a calçada, a praça), quando a conta diz a altura;</li>
 * <li>no ermo, as 49 colunas do quadrado 7 × 7 ficam a ±2 dos pés (o chão firme);</li>
 * <li>no 5 × 5 em volta, de 3 blocos abaixo do apoio até a cabeça, nenhum líquido nem perigo (o magma, o fogo, a fogueira, o cacto, os
 * blocos do vulcão). Os 3 de baixo pegam a beira do lago de lava do ermo, 2 abaixo, numa coluna vizinha que o 7 × 7 aceita (±2): o
 * jogador daria um passo e cairia nele (a revisão independente, 28/11/2026).</li>
 * </ul>
 * A regra lê um {@link Mundo}: no jogo, o MundoDoJogo (os chunks gerados na hora, pela thread do servidor); nos testes, um mundo de
 * mentira. A busca anda em espiral (anéis) em volta do candidato e testa só as colunas que a conta aceita.
 */
public final class LugarSeguro {
	/** A coluna não é candidata (a conta). */
	public static final int NAO_E = Integer.MIN_VALUE;
	/** A coluna é candidata em qualquer altura (o ermo: a altura sai do 7 × 7). */
	public static final int QUALQUER = Integer.MAX_VALUE;
	/** O quadrado do chão firme do ermo (7 × 7) e a folga dele (±2). */
	static final int ERMO_MEIO_LADO = 3;
	static final int ERMO_FOLGA = 2;
	/** O quadrado sem perigo (5 × 5) e até quantos blocos abaixo do apoio ele olha. */
	static final int PERIGO_MEIO_LADO = 2;
	static final int PERIGO_ABAIXO = 3;

	/** O que a regra lê do mundo. */
	public interface Mundo {
		/** O y do bloco mais alto que não é ar na coluna (o WORLD_SURFACE). */
		int topo(int x, int z);

		/** O y do bloco mais alto que segura o passo, ou do líquido (o MOTION_BLOCKING). */
		int topoFirme(int x, int z);

		Bloco bloco(int x, int y, int z);
	}

	/** Um bloco, como a regra o vê: a face de cima cheia (a colisão), o cubo cheio, o líquido e o perigo. */
	public record Bloco(boolean faceDeCima, boolean cubo, boolean liquido, boolean perigo) {
		public static final Bloco AR = new Bloco(false, false, false, false);
		public static final Bloco CHEIO = new Bloco(true, true, false, false);
	}

	/** Por que a coluna não serve. */
	public enum Recusa {
		LIQUIDO("o líquido no topo"),
		ALGO_ACIMA("algo nos pés ou acima (sem o céu à vista)"),
		SEM_FACE("o topo sem a face cheia (a laje, a peça)"),
		ALTURA("os pés fora da altura da conta"),
		BURACO("o oco debaixo do apoio"),
		ACIDENTADO("o chão acidentado em volta"),
		PERIGO("o líquido ou o perigo em volta");

		public final String texto;

		Recusa(String texto) {
			this.texto = texto;
		}
	}

	/** O resultado do teste de uma coluna: os pés (o y do ar em cima do apoio), ou a recusa. */
	public record Teste(int pes, Recusa recusa) {
		public boolean serve() {
			return this.recusa == null;
		}
	}

	/** A conta de cada coluna: os pés esperados, QUALQUER ou NAO_E. */
	@FunctionalInterface
	public interface Conta {
		int pes(int x, int z);
	}

	/** A coluna achada: x, os pés e z, e quantas colunas o mundo testou até ela. */
	public record Achado(int x, int pes, int z, int testadas) {
	}

	private LugarSeguro() {
	}

	/** O teste de uma coluna no mundo. 'pesDaConta' é a altura que a conta espera, ou QUALQUER. */
	public static Teste coluna(Mundo m, int x, int z, int pesDaConta, boolean ermo) {
		int y = m.topo(x, z);
		Bloco apoio = m.bloco(x, y, z);
		if (apoio.liquido()) {
			return new Teste(0, Recusa.LIQUIDO);
		}
		if (!apoio.faceDeCima()) {
			return new Teste(0, m.topoFirme(x, z) < y ? Recusa.ALGO_ACIMA : Recusa.SEM_FACE);
		}
		int pes = y + 1;
		if (pesDaConta != QUALQUER && pes != pesDaConta) {
			return new Teste(pes, Recusa.ALTURA);
		}
		for (int d = 1; d <= 3; d++) {
			Bloco b = m.bloco(x, y - d, z);
			if (!b.cubo() || b.liquido()) {
				return new Teste(pes, Recusa.BURACO);
			}
		}
		if (ermo) {
			for (int i = -ERMO_MEIO_LADO; i <= ERMO_MEIO_LADO; i++) {
				for (int j = -ERMO_MEIO_LADO; j <= ERMO_MEIO_LADO; j++) {
					if (Math.abs(m.topoFirme(x + i, z + j) + 1 - pes) > ERMO_FOLGA) {
						return new Teste(pes, Recusa.ACIDENTADO);
					}
				}
			}
		}
		for (int i = -PERIGO_MEIO_LADO; i <= PERIGO_MEIO_LADO; i++) {
			for (int j = -PERIGO_MEIO_LADO; j <= PERIGO_MEIO_LADO; j++) {
				for (int yy = y - PERIGO_ABAIXO; yy <= y + 2; yy++) {
					Bloco b = m.bloco(x + i, yy, z + j);
					if (b.liquido() || b.perigo()) {
						return new Teste(pes, Recusa.PERIGO);
					}
				}
			}
		}
		return new Teste(pes, null);
	}

	/** As colunas em volta de (x, z) em espiral: a do meio e os anéis (de Chebyshev) até o raio, cada um numa ordem fixa. */
	public static List<int[]> espiral(int x, int z, int raio) {
		List<int[]> l = new ArrayList<>((2 * raio + 1) * (2 * raio + 1));
		l.add(new int[] {x, z});
		for (int v = 1; v <= raio; v++) {
			for (int i = -v; i < v; i++) {
				l.add(new int[] {x + i, z - v});
			}
			for (int j = -v; j < v; j++) {
				l.add(new int[] {x + v, z + j});
			}
			for (int i = v; i > -v; i--) {
				l.add(new int[] {x + i, z + v});
			}
			for (int j = v; j > -v; j--) {
				l.add(new int[] {x - v, z + j});
			}
		}
		return l;
	}

	/**
	 * A busca em volta de um candidato: as colunas da espiral que a conta aceita vão ao mundo, até 'maximo' delas; devolve a 1ª que serve
	 * (ou null), e soma as recusas por motivo.
	 */
	public static Achado buscar(Mundo m, int x, int z, int raio, int maximo, Conta conta, boolean ermo, Map<Recusa, Integer> recusas) {
		int testadas = 0;
		for (int[] c : espiral(x, z, raio)) {
			int esperado = conta.pes(c[0], c[1]);
			if (esperado == NAO_E) {
				continue;
			}
			if (testadas >= maximo) {
				break;
			}
			testadas++;
			Teste t = coluna(m, c[0], c[1], esperado, ermo);
			if (t.serve()) {
				return new Achado(c[0], t.pes(), c[1], testadas);
			}
			recusas.merge(t.recusa(), 1, Integer::sum);
		}
		return null;
	}
}
