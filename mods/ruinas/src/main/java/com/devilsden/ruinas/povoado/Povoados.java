package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

/**
 * ONDE FICAM OS POVOADOS e as rodovias entre eles (pedido do dono, 04/10/2026): ruínas pequenas
 * espalhadas pelo mapa, vilas a cada poucos quilômetros e, raramente, metrópoles, com áreas
 * desertas entre elas, tudo ligado por estradas, "sem sobrecarregar nem deixar espaços vazios".
 *
 * O método: três grades sobrepostas, como a dos vulcões. Cada quadrado de cada grade tem no máximo
 * um povoado, num ponto sorteado pela semente; quadrados vizinhos não se amontoam, e nenhum
 * pedaço do mapa fica longe demais de algo:
 * - METRÓPOLE: quadrados de 6.144 blocos, metade deles com uma (raio 380 a 520);
 * - VILA: quadrados de 2.048 blocos, três quartos com uma (raio 90 a 150), menos perto de uma
 *   metrópole (o quadrado onde ela cai a usa como o seu povoado);
 * - RUÍNA: quadrados de 640 blocos, 45% com uma (raio 14 a 34), menos dentro de vila ou metrópole.
 * Nada nasce onde o 'proibido' disser (as regiões dos vulcões).
 *
 * NO JOGO, OS DISCOS 30% MAIORES NA ÁREA (a J2, 26/11/2026; o dono, 22/11/2026): o doJogo sorteia os mesmos centros e os mesmos raios e
 * só no fim faz o disco = raio × √1,3 (a vila de 103 a 171, a metrópole de 433 a 593, a ruína de 16 a 39). O raio sorteado fica no
 * Povoado (raioSorteado), para as proporções; o construtor de 2 argumentos é o mundo de antes (os testes, as digitais).
 *
 * As RODOVIAS ligam cada vila e cada metrópole às duas mais perto (até 4.000 blocos), nos dois
 * sentidos. Cada trecho é uma curva suave (um arco e um "S", de lado e tamanho sorteados).
 *
 * Conta pura, sem nada do Minecraft: testada por PovoadosTest. ⚑ Os números são proposta do
 * agente, para o dono ajustar pelo mapa e pelas fotos.
 */
public final class Povoados {
	/** CRUZAMENTO é a esquina (ou o fim) de uma rua dentro da vila: não é povoado, mas tem altura própria. */
	public enum Tipo { RUINA, VILA, METROPOLE, CRUZAMENTO }

	/**
	 * Um povoado (ou uma esquina). O 'raio' é o do DISCO, o que o mundo ocupa; o 'raioSorteado' é o de antes da escala (a J2, 26/11/2026:
	 * os povoados 30% maiores na área, o pedido do dono de 22/11/2026). Quem lê o raio cai numa de três classes (a lista da J2): a
	 * GEOMETRIA (o disco, a borda, a folga até ela) lê o 'raio'; a PROPORÇÃO (quem tem metrô, aeroporto, shopping, hospital, banco) lê o
	 * 'raioSorteado', e a fração das cidades com cada coisa fica a de antes; a DENSIDADE (as contas que sobem com o tamanho) usa o
	 * pelaArea. No mundo de antes (o construtor de 5, a escala 1), os dois raios são o mesmo e toda conta dá o número de antes.
	 */
	public record Povoado(Tipo tipo, int x, int z, int raio, long semente, int raioSorteado) {
		/** O povoado sem a escala (o mundo de antes, as esquinas, os sítios, os testes): o raio sorteado é o próprio raio. */
		public Povoado(Tipo tipo, int x, int z, int raio, long semente) {
			this(tipo, x, z, raio, semente, raio);
		}

		public double distancia(double px, double pz) {
			double dx = px - this.x;
			double dz = pz - this.z;
			return Math.sqrt(dx * dx + dz * dz);
		}

		/** A escala da área deste povoado: o raio² ÷ o raio sorteado² (1 no mundo de antes; ~1,3 no do jogo, de 1,29 a 1,31 pelo arredondamento). */
		public double escalaDaArea() {
			if (this.raio == this.raioSorteado || this.raioSorteado <= 0) {
				return 1;
			}
			return (double) this.raio * this.raio / ((double) this.raioSorteado * this.raioSorteado);
		}

		/**
		 * 'n' coisas de antes, PELA ÁREA (a mesma densidade de antes no disco maior): n vezes a escala da área; a parte quebrada vira a chance
		 * de mais um, num dado só deste povoado e desta conta (o sal SAL_DA_AREA, sem andar nenhum sorteio de antes). A média fica n vezes
		 * a escala; na escala 1, n, sem dado nenhum. ⚑ Proposta da J2: o arredondamento pelo dado, e não o Math.round (que deixaria a ruína de
		 * 1 prédio sempre com 1 e daria +33% à vila de 3 estabelecimentos).
		 */
		public int pelaArea(int n, Densidade conta) {
			double alvo = n * this.escalaDaArea();
			int inteiro = (int) Math.floor(alvo);
			double quebrado = alvo - inteiro;
			if (quebrado <= 0) {
				return inteiro;
			}
			return inteiro + (uniforme(mistura(this.semente ^ SAL_DA_AREA ^ mistura(conta.ordinal() + 1L))) < quebrado ? 1 : 0);
		}

		/** O texto de antes (a FrotaSemAQuedaTest imprime o povoado na linha da digital); o raio sorteado só aparece quando é outro. */
		@Override
		public String toString() {
			return "Povoado[tipo=" + this.tipo + ", x=" + this.x + ", z=" + this.z + ", raio=" + this.raio + ", semente=" + this.semente
					+ (this.raioSorteado != this.raio ? ", raioSorteado=" + this.raioSorteado : "") + "]";
		}
	}

	/**
	 * O tipo de via, com as larguras a partir do meio dela (Estrada): até 'meiaPista' é asfalto; até
	 * 'borda', o acostamento ou a calçada.
	 */
	public enum Via {
		/** A rodovia entre os povoados: 7 de asfalto, com a faixa no meio, e 1 de acostamento de cada lado. */
		RODOVIA(3.5, 4.5),
		/** A rua de vila (M3b): 5 de asfalto e 2 de calçada de cada lado, meio bloco acima (o meio-fio). */
		RUA(2.5, 4.5),
		/**
		 * A avenida da metrópole (M3c3): o canteiro central de 3 (com as árvores mortas), 4 de asfalto
		 * de cada lado e 2 de calçada: 15 blocos de uma calçada à outra.
		 */
		AVENIDA(5.5, 7.5),
		/**
		 * A FERROVIA (M4A1a, Ferrovias): até 'meiaPista' é o lastro (a coroa de 3 colunas e o ombro), até 'borda' a
		 * berma de cascalho. Não é rua nem rodovia: nenhum carro, nenhuma calçada. ⚑ Sempre a última do enum.
		 */
		FERROVIA(2.5, 3.5);

		public final double meiaPista;
		public final double borda;

		Via(double meiaPista, double borda) {
			this.meiaPista = meiaPista;
			this.borda = borda;
		}

		/** É rua de povoado (a rua da vila ou a avenida), com calçada? A rodovia e a ferrovia não são. */
		public boolean rua() {
			return this == RUA || this == AVENIDA;
		}
	}

	/**
	 * Uma rodovia entre dois povoados (ou uma RUA de vila, ou uma AVENIDA de metrópole, entre duas
	 * esquinas): a curva já desenhada, ponto a ponto. A rua e a avenida têm calçada e não têm faixa
	 * (Estrada).
	 */
	public record Trecho(Povoado a, Povoado b, long semente, double[] xs, double[] zs, double[] s, Via via) {
		public double comprimento() {
			return this.s[this.s.length - 1];
		}

		/** É rua de povoado (rua de vila ou avenida), e não rodovia nem ferrovia? */
		public boolean rua() {
			return this.via.rua();
		}

		/** É trilho (Ferrovias), e não estrada? */
		public boolean ferrovia() {
			return this.via == Via.FERROVIA;
		}
	}

	public static final int CELULA_METROPOLE = 6144;
	static final double CHANCE_METROPOLE = 0.5;
	public static final int CELULA_VILA = 2048;
	static final double CHANCE_VILA = 0.75;
	public static final int CELULA_RUINA = 640;
	static final double CHANCE_RUINA = 0.45;
	/**
	 * Rodovia: cada vila liga às VIZINHAS mais perto, até esta distância. Fica abaixo de 2 quadrados
	 * de vila (4.096): a busca em volta de um nó olha 2 quadrados para cada lado e não perde ninguém.
	 */
	static final int VIZINHAS = 2;
	public static final double LIGACAO_MAXIMA = 4000;
	/** Passo dos pontos da curva da rodovia, em blocos. */
	public static final double PASSO = 4;
	/**
	 * A ESCALA DA ÁREA do mundo do jogo (a J2, 26/11/2026): o dono pediu os povoados "pelo menos 30% maiores" (22/11/2026) e escolheu os 30%
	 * na ÁREA, às ~19:05: o raio do disco é o sorteado × √1,3 (~1,14). A vila de 103 a 171, a metrópole de 433 a 593, a ruína de 16 a 39.
	 */
	public static final double ESCALA_DO_JOGO = 1.3;
	/**
	 * O MAIOR DISCO do mapa do jogo: a metrópole de raio sorteado 520 vezes √1,3 (593). As BUSCAS que somavam o raio da maior metrópole (o
	 * Ferrovias.ALCANCE_DO_PAR e o Pistas.ALCANCE_DA_BUSCA) somam este (a revisão da J2, 28/11/2026): quem passa é a geometria de cada um, e
	 * a saída do mapa de antes não muda.
	 */
	public static final int MAIOR_DISCO = (int) Math.round(520 * Math.sqrt(ESCALA_DO_JOGO));
	/**
	 * A FOLGA da vila até o disco de uma metrópole no mapa do jogo (a revisão da J2, 28/11/2026): o chão aplainado da metrópole vai até 16
	 * depois da borda dela (o PlantaDaMetropole.FORA_DO_CHAO). O disco da vila que chegaria mais perto é aparado (o calcularNo).
	 */
	public static final int FOLGA_DA_VILA_NA_METROPOLE = 16;
	/** O sal do dado da conta pela área (Povoado.pelaArea): a faixa da J2, 0xA1FA_61NN (o SaisTest). */
	static final long SAL_DA_AREA = 0xA1FA_6100L;

	/**
	 * As contas que crescem PELA ÁREA no disco maior (a J2, a mesma densidade de antes), cada uma com o seu canal do dado do
	 * Povoado.pelaArea (o ordinal + 1). ⚑ A nova entra no fim: trocar a ordem muda os povoados do jogo.
	 */
	public enum Densidade {
		/** os estabelecimentos grandes da vila: 1 + raio/45 (PlantaDaVila) */
		ESTABELECIMENTOS_DA_VILA,
		/** as explosões da vila: 2 + raio/40 */
		EXPLOSOES_DA_VILA,
		/** os quarteirões inteiros da metrópole: 6 + raio/60 (PlantaDaMetropole) */
		QUARTEIROES_INTEIROS,
		/** as explosões da metrópole: 8 + raio/25 */
		EXPLOSOES_DA_METROPOLE,
		/** os prédios da ruína: de 1 a 3 (PlantaDaRuina) */
		PREDIOS_DA_RUINA,
		/** as explosões da ruína: 1 ou 2 */
		EXPLOSOES_DA_RUINA,
		/** os bloqueios da metrópole: 1 + raio/150 (Bloqueios) */
		BLOQUEIOS_DA_METROPOLE,
		/** as estações dos compartilhados da metrópole: de 6 a 9, o raio/60 (Sinalizacao) */
		COMPARTILHADOS
	}

	private final long sal;
	private final BiPredicate<Integer, Integer> proibido;
	/** O raio do disco é o sorteado vezes isto (√ da escala da área); 1 no mundo de antes. */
	private final double escalaDoRaio;
	private final Map<Long, Povoado> cacheDeVilas = new LinkedHashMap<>(256, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, Povoado> mais) {
			return this.size() > 4096;
		}
	};
	private final Map<String, Trecho> cacheDeTrechos = new LinkedHashMap<>(64, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<String, Trecho> mais) {
			return this.size() > 1024;
		}
	};

	/**
	 * O MUNDO DE ANTES (a escala 1): 'proibido' diz onde nada nasce (x, z), as regiões dos vulcões. É o dos testes, das digitais e do
	 * HashDeAntes; o jogo usa o doJogo.
	 */
	public Povoados(long sal, BiPredicate<Integer, Integer> proibido) {
		this(sal, proibido, 1);
	}

	/**
	 * O mapa com os discos na 'escalaDaArea' (a J2): os mesmos centros, as mesmas sementes, as mesmas rodovias e os mesmos raios sorteados
	 * do mundo de antes; só o disco cresce (o raio × √escala, depois de achar o centro).
	 */
	public Povoados(long sal, BiPredicate<Integer, Integer> proibido, double escalaDaArea) {
		if (!(escalaDaArea >= 1)) {
			throw new IllegalArgumentException("a escala da área dos povoados vai de 1 para cima: " + escalaDaArea);
		}
		this.sal = sal;
		this.proibido = proibido;
		this.escalaDoRaio = Math.sqrt(escalaDaArea);
	}

	/** O MAPA DO JOGO (o SalDosPovoados; os testes do mundo escalado): a ESCALA_DO_JOGO. */
	public static Povoados doJogo(long sal, BiPredicate<Integer, Integer> proibido) {
		return new Povoados(sal, proibido, ESCALA_DO_JOGO);
	}

	// --------------------------------------------------------------------------------- sorteio
	/** Embaralha um número (splitmix64): números vizinhos viram números sem relação. */
	public static long mistura(long z) {
		z += 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	static double uniforme(long h) {
		return (h >>> 11) * 0x1.0p-53;
	}

	private long hashDaCelula(long camada, int cx, int cz) {
		return mistura(this.sal ^ mistura(camada * 0x7F4A7C15L + cx * 0x632BE59BD9B4E019L + cz * 0x9E3779B97F4A7C15L));
	}

	/**
	 * Um povoado sorteado no quadrado (cx, cz) de lado 'celula', longe da borda o bastante para o raio. O raio e o centro saem como no mundo
	 * de antes (a margem pelo raio sorteado); o disco cresce só no fim (a J2): os centros não andam.
	 */
	private Povoado sortear(Tipo tipo, long camada, int cx, int cz, int celula, double chance, int raioMin, int raioMax) {
		long h = this.hashDaCelula(camada, cx, cz);
		if (uniforme(h) >= chance) {
			return null;
		}
		int raio = raioMin + (int) Math.round(uniforme(mistura(h ^ 4L)) * (raioMax - raioMin));
		int margem = raio + celula / 16;
		long vao = Math.max(1, celula - 2L * margem);
		int x = cx * celula + margem + (int) Math.floorMod(mistura(h ^ 1L), vao);
		int z = cz * celula + margem + (int) Math.floorMod(mistura(h ^ 2L), vao);
		if (this.proibido.test(x, z)) {
			return null;
		}
		int disco = this.escalaDoRaio == 1 ? raio : (int) Math.round(raio * this.escalaDoRaio);
		return new Povoado(tipo, x, z, disco, mistura(h ^ 3L), raio);
	}

	public Povoado metropoleDaCelula(int cx, int cz) {
		return this.sortear(Tipo.METROPOLE, 3, cx, cz, CELULA_METROPOLE, CHANCE_METROPOLE, 380, 520);
	}

	/** A metrópole mais perto de (x, z), olhando o quadrado e os 8 vizinhos (ou null). */
	public Povoado metropolePerto(int x, int z) {
		int cx = Math.floorDiv(x, CELULA_METROPOLE);
		int cz = Math.floorDiv(z, CELULA_METROPOLE);
		Povoado melhor = null;
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Povoado m = this.metropoleDaCelula(cx + i, cz + j);
				if (m != null && (melhor == null || m.distancia(x, z) < melhor.distancia(x, z))) {
					melhor = m;
				}
			}
		}
		return melhor;
	}

	/**
	 * O nó da rede no quadrado de vila (cx, cz): a metrópole, se o centro dela cair aqui; nada, se
	 * o quadrado estiver tomado por uma metrópole vizinha; senão, a vila sorteada (ou nada).
	 */
	public Povoado noDaCelula(int cx, int cz) {
		long chave = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
		synchronized (this.cacheDeVilas) {
			if (this.cacheDeVilas.containsKey(chave)) {
				return this.cacheDeVilas.get(chave);
			}
		}
		Povoado no = this.calcularNo(cx, cz);
		synchronized (this.cacheDeVilas) {
			this.cacheDeVilas.put(chave, no);
		}
		return no;
	}

	private Povoado calcularNo(int cx, int cz) {
		int meioX = cx * CELULA_VILA + CELULA_VILA / 2;
		int meioZ = cz * CELULA_VILA + CELULA_VILA / 2;
		Povoado metro = this.metropolePerto(meioX, meioZ);
		if (metro != null) {
			if (Math.floorDiv(metro.x(), CELULA_VILA) == cx && Math.floorDiv(metro.z(), CELULA_VILA) == cz) {
				return metro;
			}
			// pelo raio SORTEADO da metrópole (a J2): a regra de antes, e nenhuma vila some com o disco maior (a folga mínima medida no
			// PovoadosEscaladosTest)
			if (metro.distancia(meioX, meioZ) < metro.raioSorteado() + CELULA_VILA * 0.6) {
				return null;
			}
		}
		Povoado vila = this.sortear(Tipo.VILA, 2, cx, cz, CELULA_VILA, CHANCE_VILA, 90, 150);
		return vila == null || this.escalaDoRaio == 1 ? vila : this.aparada(vila);
	}

	/**
	 * A VILA APARADA no mapa do jogo (a revisão da J2, 28/11/2026): a regra da vila perto da metrópole (o calcularNo) lê o raio sorteado, e os
	 * dois discos crescem; no pior caso, o disco da vila passaria por cima do da metrópole (em 4.096 × 4.096 km do sal do PovoadosTest, 2
	 * pares, o pior a 20 blocos: o PovoadosEscaladosTest). O disco da vila fica a FOLGA_DA_VILA_NA_METROPOLE do disco de toda metrópole das 9
	 * células em volta: só o disco diminui (às vezes abaixo do raio sorteado); o centro, a semente e o raio sorteado ficam, e nenhuma vila
	 * some. No mapa de antes, nunca.
	 */
	private Povoado aparada(Povoado vila) {
		int disco = vila.raio();
		int mx = Math.floorDiv(vila.x(), CELULA_METROPOLE);
		int mz = Math.floorDiv(vila.z(), CELULA_METROPOLE);
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				Povoado m = this.metropoleDaCelula(mx + i, mz + j);
				if (m != null) {
					disco = Math.min(disco, (int) Math.floor(m.distancia(vila.x(), vila.z()) - m.raio() - FOLGA_DA_VILA_NA_METROPOLE));
				}
			}
		}
		return disco >= vila.raio() ? vila : new Povoado(vila.tipo(), vila.x(), vila.z(), Math.max(1, disco), vila.semente(), vila.raioSorteado());
	}

	/**
	 * A ruína do quadrado de ruína (cx, cz), se houver, fora de vila e de metrópole: a 60 da borda dos DISCOS (no mundo do jogo, os maiores;
	 * a ruína da beira que encostaria neles some).
	 */
	public Povoado ruinaDaCelula(int cx, int cz) {
		Povoado r = this.sortear(Tipo.RUINA, 1, cx, cz, CELULA_RUINA, CHANCE_RUINA, 14, 34);
		if (r == null) {
			return null;
		}
		for (Povoado vizinho : this.nosPerto(r.x(), r.z(), 1)) {
			if (vizinho.distancia(r.x(), r.z()) < vizinho.raio() + r.raio() + 60) {
				return null;
			}
		}
		return r;
	}

	/** Os nós (vilas e metrópoles) nos quadrados de vila até 'alcance' de distância do de (x, z). */
	public List<Povoado> nosPerto(int x, int z, int alcance) {
		int cx = Math.floorDiv(x, CELULA_VILA);
		int cz = Math.floorDiv(z, CELULA_VILA);
		List<Povoado> nos = new ArrayList<>();
		for (int i = -alcance; i <= alcance; i++) {
			for (int j = -alcance; j <= alcance; j++) {
				Povoado no = this.noDaCelula(cx + i, cz + j);
				if (no != null) {
					nos.add(no);
				}
			}
		}
		return nos;
	}

	// ------------------------------------------------------------------------------ rodovias
	/** Os VIZINHAS nós mais perto de 'no' (até LIGACAO_MAXIMA), na ordem da distância. */
	List<Povoado> vizinhas(Povoado no) {
		List<Povoado> candidatos = this.nosPerto(no.x(), no.z(), 2);
		candidatos.removeIf(outro -> outro.equals(no) || outro.distancia(no.x(), no.z()) > LIGACAO_MAXIMA);
		candidatos.sort((p, q) -> Double.compare(p.distancia(no.x(), no.z()), q.distancia(no.x(), no.z())));
		return candidatos.subList(0, Math.min(VIZINHAS, candidatos.size()));
	}

	/** Existe rodovia entre a e b? (b é vizinha de a, ou a de b.) */
	public boolean ligados(Povoado a, Povoado b) {
		return this.vizinhas(a).contains(b) || this.vizinhas(b).contains(a);
	}

	/**
	 * As rodovias que passam a até 'folga' blocos do retângulo [x0, x1] × [z0, z1]. Fica de fora a
	 * rodovia que cruzaria um lugar proibido (uma região vulcânica): ela não existe.
	 */
	public List<Trecho> trechosPerto(int x0, int z0, int x1, int z1, double folga) {
		Map<String, Trecho> achados = new LinkedHashMap<>();
		// ⛑ 04/10/2026 — com o alcance fixo em 3 quadrados, o mapa de 32 km (/dd povoados) só achou as
		// estradas do meio: 70 km de rodovia para 176 povoados. O alcance cresce com o retângulo.
		int alcance = 3 + (int) Math.ceil(Math.max(x1 - x0, z1 - z0) / 2.0 / CELULA_VILA);
		for (Povoado a : this.nosPerto((x0 + x1) / 2, (z0 + z1) / 2, alcance)) {
			for (Povoado b : this.vizinhas(a)) {
				Povoado p = menor(a, b);
				Povoado q = p == a ? b : a;
				String chave = p.x() + "," + p.z() + ">" + q.x() + "," + q.z();
				if (achados.containsKey(chave)) {
					continue;
				}
				// a curva se afasta da reta no máximo 9% do comprimento (arco 6% + "S" 3%)
				double margem = LIGACAO_MAXIMA * 0.1 + folga;
				if (Math.max(p.x(), q.x()) + margem < x0 || Math.min(p.x(), q.x()) - margem > x1
						|| Math.max(p.z(), q.z()) + margem < z0 || Math.min(p.z(), q.z()) - margem > z1) {
					continue;
				}
				Trecho t = this.trechoLivre(chave, p, q);
				if (t != null) {
					achados.put(chave, t);
				}
			}
		}
		List<Trecho> perto = new ArrayList<>();
		for (Trecho t : achados.values()) {
			if (passaPerto(t, x0 - folga, z0 - folga, x1 + folga, z1 + folga)) {
				perto.add(t);
			}
		}
		return perto;
	}

	/** O trecho de p até q, guardado; null se ele cruzar um lugar proibido. */
	private Trecho trechoLivre(String chave, Povoado p, Povoado q) {
		synchronized (this.cacheDeTrechos) {
			if (this.cacheDeTrechos.containsKey(chave)) {
				return this.cacheDeTrechos.get(chave);
			}
		}
		Trecho t = this.trecho(p, q);
		for (int i = 0; i < t.xs().length; i += 2) {
			if (this.proibido.test((int) Math.floor(t.xs()[i]), (int) Math.floor(t.zs()[i]))) {
				t = null;
				break;
			}
		}
		synchronized (this.cacheDeTrechos) {
			this.cacheDeTrechos.put(chave, t);
		}
		return t;
	}

	/** A ponta "menor" do par (a de menor x; no empate, a de menor z): a ordem que não depende de quem pergunta. */
	static Povoado menor(Povoado a, Povoado b) {
		return a.x() < b.x() || (a.x() == b.x() && a.z() <= b.z()) ? a : b;
	}

	private static boolean passaPerto(Trecho t, double x0, double z0, double x1, double z1) {
		for (int i = 0; i < t.xs().length; i++) {
			if (t.xs()[i] >= x0 && t.xs()[i] <= x1 && t.zs()[i] >= z0 && t.zs()[i] <= z1) {
				return true;
			}
		}
		return false;
	}

	/**
	 * A curva da rodovia de a até b: um arco suave (até 6% do comprimento para um lado) somado a um
	 * "S" (até 3%), de lado e tamanho sorteados. Começa e termina no centro dos dois povoados.
	 */
	public Trecho trecho(Povoado a, Povoado b) {
		return curva(a, b, mistura(a.semente() ^ mistura(b.semente())), 0.06, 0.03, Via.RODOVIA);
	}

	/**
	 * A curva de a até b com a semente dada e o arco e o "S" de até 'arcoMaximo' e 'esseMaximo' do comprimento (a
	 * rodovia da rede: 6% e 3%). O acesso do aeroporto (M4A1d) usa 2% e 1%: numa ligação de 1 km, os 6% desviariam 60
	 * blocos e a estrada sairia rente à cerca.
	 */
	public static Trecho curva(Povoado a, Povoado b, long semente, double arcoMaximo, double esseMaximo, Via via) {
		double dx = b.x() - a.x();
		double dz = b.z() - a.z();
		double comprimento = Math.sqrt(dx * dx + dz * dz);
		double nx = -dz / comprimento;
		double nz = dx / comprimento;
		double arco = (uniforme(semente) * 2 - 1) * arcoMaximo * comprimento;
		double esse = (uniforme(mistura(semente ^ 5L)) * 2 - 1) * esseMaximo * comprimento;
		int n = Math.max(2, (int) Math.ceil(comprimento / PASSO) + 1);
		double[] xs = new double[n];
		double[] zs = new double[n];
		double[] s = new double[n];
		for (int i = 0; i < n; i++) {
			double t = (double) i / (n - 1);
			double desvio = Math.sin(Math.PI * t) * arco + Math.sin(2 * Math.PI * t) * esse;
			xs[i] = a.x() + dx * t + nx * desvio;
			zs[i] = a.z() + dz * t + nz * desvio;
			if (i > 0) {
				s[i] = s[i - 1] + Math.hypot(xs[i] - xs[i - 1], zs[i] - zs[i - 1]);
			}
		}
		return new Trecho(a, b, semente, xs, zs, s, via);
	}

	/**
	 * Uma rua reta de vila, da esquina a até a esquina b, com pontos a cada PASSO blocos. A linha passa
	 * pelo MEIO dos blocos (x + 0,5): assim a pista de 5 blocos fica centrada na coluna da esquina.
	 */
	public static Trecho rua(Povoado a, Povoado b) {
		return reta(a, b, Via.RUA);
	}

	/** Uma avenida reta de metrópole (M3c3), como a rua, mais larga. */
	public static Trecho avenida(Povoado a, Povoado b) {
		return reta(a, b, Via.AVENIDA);
	}

	private static Trecho reta(Povoado a, Povoado b, Via via) {
		long semente = mistura(a.semente() ^ mistura(b.semente() + 0x5EED_2B1AL));
		double dx = b.x() - a.x();
		double dz = b.z() - a.z();
		double comprimento = Math.sqrt(dx * dx + dz * dz);
		int n = Math.max(2, (int) Math.ceil(comprimento / PASSO) + 1);
		double[] xs = new double[n];
		double[] zs = new double[n];
		double[] s = new double[n];
		for (int i = 0; i < n; i++) {
			double t = (double) i / (n - 1);
			xs[i] = a.x() + 0.5 + dx * t;
			zs[i] = a.z() + 0.5 + dz * t;
			s[i] = comprimento * t;
		}
		return new Trecho(a, b, semente, xs, zs, s, via);
	}

	/**
	 * Onde (x, z) fica em relação ao trecho: a estação (a distância ao longo dele, desde 'a') e o lado
	 * (a distância até a curva, positiva do lado da normal (-dirZ, dirX)). Depois das pontas, o
	 * "lado" é a distância até a ponta: a estrada termina arredondada, não continua reta.
	 */
	public record Posicao(double estacao, double lado, double dirX, double dirZ) {
	}

	public static Posicao posicao(Trecho t, double x, double z) {
		return posicao(t, x, z, 0, t.xs().length - 1);
	}

	/** Como posicao, olhando só os pontos de i0 a i1 (os que estão perto, ver indicesPerto). */
	public static Posicao posicao(Trecho t, double x, double z, int i0, int i1) {
		double melhor = Double.MAX_VALUE;
		Posicao achada = null;
		for (int i = Math.max(0, i0); i < Math.min(i1, t.xs().length - 1); i++) {
			double ax = t.xs()[i];
			double az = t.zs()[i];
			double vx = t.xs()[i + 1] - ax;
			double vz = t.zs()[i + 1] - az;
			double len2 = vx * vx + vz * vz;
			double u = Math.max(0, Math.min(1, ((x - ax) * vx + (z - az) * vz) / len2));
			double px = ax + vx * u;
			double pz = az + vz * u;
			double d2 = (x - px) * (x - px) + (z - pz) * (z - pz);
			if (d2 < melhor) {
				melhor = d2;
				double len = Math.sqrt(len2);
				double normal = (z - az) * vx - (x - ax) * vz;
				achada = new Posicao(t.s()[i] + u * len, Math.copySign(Math.sqrt(d2), normal), vx / len, vz / len);
			}
		}
		return achada;
	}

	/**
	 * O primeiro e o último ponto da curva dentro do retângulo [x0, x1] × [z0, z1] (alargado de
	 * 'folga'), mais um de cada lado; null se nenhum ponto cair nele.
	 */
	public static int[] indicesPerto(Trecho t, double x0, double z0, double x1, double z1, double folga) {
		int primeiro = -1;
		int ultimo = -1;
		for (int i = 0; i < t.xs().length; i++) {
			if (t.xs()[i] >= x0 - folga && t.xs()[i] <= x1 + folga && t.zs()[i] >= z0 - folga && t.zs()[i] <= z1 + folga) {
				if (primeiro < 0) {
					primeiro = i;
				}
				ultimo = i;
			}
		}
		return primeiro < 0 ? null : new int[] {Math.max(0, primeiro - 1), Math.min(t.xs().length - 1, ultimo + 1)};
	}

	/** O segmento (de i a i + 1) onde fica a estação 's': busca binária nas estações dos pontos. */
	private static int segmentoDaEstacao(double[] e, double s) {
		int achado = java.util.Arrays.binarySearch(e, s);
		int i = achado >= 0 ? achado : -achado - 2;
		return Math.max(0, Math.min(e.length - 2, i));
	}

	/** A direção da curva (um vetor de tamanho 1, x e z) na estação 's'. */
	public static double[] direcaoNaEstacao(Trecho t, double s) {
		int i = segmentoDaEstacao(t.s(), s);
		double vx = t.xs()[i + 1] - t.xs()[i];
		double vz = t.zs()[i + 1] - t.zs()[i];
		double len = Math.sqrt(vx * vx + vz * vz);
		return new double[] {vx / len, vz / len};
	}

	/** O ponto da curva na estação 's' (de 0 ao comprimento). */
	public static double[] pontoNaEstacao(Trecho t, double s) {
		double[] e = t.s();
		if (s <= 0) {
			return new double[] {t.xs()[0], t.zs()[0]};
		}
		if (s >= e[e.length - 1]) {
			return new double[] {t.xs()[e.length - 1], t.zs()[e.length - 1]};
		}
		int i = segmentoDaEstacao(e, s);
		double u = (s - e[i]) / (e[i + 1] - e[i]);
		return new double[] {t.xs()[i] + (t.xs()[i + 1] - t.xs()[i]) * u, t.zs()[i] + (t.zs()[i + 1] - t.zs()[i]) * u};
	}

	/** Aqui nada nasce? (as regiões dos vulcões) */
	public boolean proibido(int x, int z) {
		return this.proibido.test(x, z);
	}

	/** Um número de 0 a 1 que só depende da semente do mundo e dos números dados (o "dado" da estrada). */
	public double dado(long a, long b, long c) {
		return uniforme(mistura(this.sal ^ mistura(a * 0x632BE59BD9B4E019L ^ mistura(b * 0x9E3779B97F4A7C15L ^ c))));
	}
}
