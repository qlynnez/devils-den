package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O LIXO NAS RUAS (a 2ª leva da decoração, 15/10/2026; o pedido do dono de 08/10/2026: "além de lixo nas ruas e outros elementos"), sem o
 * jogo: em cada coluna de CALÇADA das ruas das cidades (a rua da vila e a avenida da metrópole; nunca a pista, o canteiro, a rodovia nem a
 * ferrovia: a mesma regra da Estrada, o Leito.faixa), com a chance CHANCE, um monte de lixo. Tudo sai da posição (o sorteio pelo x e pelo z,
 * com o sal do lixo): o chunk gerado antes ou depois dá o mesmo. O Mobiliar põe no mundo onde o mundo tem ar e não há veículo; desde a 3ª
 * leva (16/10/2026), também na calçada de laje de meio bloco: lá o monte vira a camada fina (naLaje), desenhada meio bloco abaixo.
 * <p>
 * A ATUALIZAÇÃO DE VARIAÇÃO (a frente 1L, 17/10/2026; o plano da variação §5.3 A, B e E; o pedido do dono: "o lixo espalhado como sacola
 * rasgada: sacolas plásticas, jornais, papel, vidro quebrado, garrafas, latas, visível mas sem poluir visualmente o cenário"):
 * <ul>
 * <li>os MONTES de hoje, nas MESMAS colunas (o canal 0), com mais cor: muda só a divisão do canal 1 (sortear), com os miúdos novos; o preto
 * (o saco, os sacos e o pneu) cai de 42% para 26%;</li>
 * <li>os FOCOS (focosDoChunk): em volta da lixeira cheia, caída ou só com o poste (a maioria delas: CHANCE_DO_FOCO), 1 a 3 miúdos a até 2; da
 * caçamba, 2 a 6 a até 3 (mais na tombada), também na pista quando ela está na pista. As lixeiras e as caçambas são o plano das Ruínas
 * (PontosDeColeta);</li>
 * <li>a COTA (a regra que impede a saturação): a calçada de cada lado em células de CELULA blocos (pela estação do trecho), no máximo
 * LIXO_POR_CELULA coisas de lixo e VOLUME_POR_CELULA de volume por célula (o dobro numa célula de foco); os montes de hoje contam e nunca
 * saem (o novo só entra se cabe); nenhum lado de quarteirão acima de TETO_DO_LADO; nada defronte de uma entrada, nada igual encostado,
 * nada a menos de 1 de uma peça do mobiliário.</li>
 * </ul>
 * O plano do lixo novo de cada rua é feito uma vez e guardado (o cache do Rodovias, pelo sitioDaVariacao; com teto). Os sorteios: o SAL de
 * hoje, os canais 0 a 3 de hoje e 4 a 19 novos (reservados no plano da variação §9.4). Os números são proposta do agente; as medidas, no
 * LixoNasRuasTest.
 */
public final class LixoNasRuas {
	/** A chance de cada coluna de calçada ter um monte de lixo. */
	static final double CHANCE = 0.04;
	static final long SAL = 0x11C0_DA_5_A0AL;
	/** O foco da lixeira cheia, caída ou só com o poste (a chance de ter); o da caçamba é sempre. */
	static final double CHANCE_DO_FOCO = 0.9;
	/** A cota: a célula de calçada de CELULA estações, com no máximo tantas coisas de lixo e de volume (o dobro na célula de foco). */
	static final int CELULA = 8;
	static final int LIXO_POR_CELULA = 3;
	static final int VOLUME_POR_CELULA = 1;
	/** Nenhum lado de quarteirão acima disto das colunas de calçada (o teto do plano). */
	static final double TETO_DO_LADO = 0.10;

	// --------------------------------------------------------------------------------------------- os canais (4 a 19 novos)
	static final int C_FOCO = 4;
	static final int C_QUANTOS = 5;
	static final int C_ONDE_X = 6;
	static final int C_ONDE_Z = 7;
	static final int C_QUAL = 8;
	static final int C_RUMO = 9;
	static final int C_MANCHA = 10;
	static final int C_MANCHA_ONDE = 11;
	static final int C_MANCHA_QUAL = 12;
	static final int C_FRENTE = 13;
	static final int C_FRENTE_QUAL = 14;
	static final int C_SARJETA = 15;
	static final int C_SARJETA_QUAL = 16;
	// a decoração parte 3 (a frente 1F, 18/10/2026; os canais 20 a 39 reservados no plano-onda1): a variante dos miúdos de verdade, o carrinho
	// de bebê e os jornais na porta
	static final int C_VARIANTE = 20;
	static final int C_CARRINHO = 21;
	static final int C_CARRINHO_QUAL = 22;
	static final int C_PORTA = 23;
	/** Quantos rolos e o estado dos jornais na porta (a revisão da 1F, 18/10/2026: cada porta com os seus, pela posição). */
	static final int C_PORTA_QUAL = 24;
	/** Os objetos perdidos da calçada (a 3I, 05/11/2026: o guarda-chuva e o calçado, na cota): se tem e qual. */
	static final int C_PERDIDO = 25;
	static final int C_PERDIDO_QUAL = 26;
	/** A chance de cada coluna de calçada da metrópole ter um objeto perdido (a vila, 40% dela; a ficha RU 10: 1 a cada 200 a 500). */
	static final double PERDIDO_NA_CALCADA = 0.004;
	/** Os canais em uso; 17 a 19 e 25 a 39 de reserva (o LixoNasRuasTest confere que nenhum se repete). */
	static final int[] CANAIS = {0, 1, 2, 3, C_FOCO, C_QUANTOS, C_ONDE_X, C_ONDE_Z, C_QUAL, C_RUMO, C_MANCHA, C_MANCHA_ONDE, C_MANCHA_QUAL, C_FRENTE,
			C_FRENTE_QUAL, C_SARJETA, C_SARJETA_QUAL, C_VARIANTE, C_CARRINHO, C_CARRINHO_QUAL, C_PORTA, C_PORTA_QUAL, C_PERDIDO, C_PERDIDO_QUAL};
	/** O lixo novo na SARJETA (a coluna de pista junto do meio-fio: o vento junta ali) e no meio da pista (o plano §5.3 C). */
	static final double CHANCE_NA_SARJETA = 0.01;
	static final double CHANCE_NO_MEIO_DA_PISTA = 0.001;

	private static final int RUAS = 1024;
	private static final int CIDADES = 48;

	private LixoNasRuas() {
	}

	/** Um monte de lixo: a coluna, o móvel e o rumo; o leito da coluna (null no aterro sanitário). */
	public record Lixo(int x, int z, Mobilia mobilia, int rumo, Leito leito) {
	}

	/**
	 * O que vai na calçada (a atualização de variação, 17/10/2026; os miúdos de verdade da decoração parte 3, 18/10/2026: só a divisão dos
	 * miúdos muda, o preto fica em 26%): o saco 12, os sacos 8, o lixo espalhado 12, o entulho 12, o pneu 6, a caixa 12, a papelada 6, a
	 * sacola rasgada 11, o jornal no chão 5, o jornal enrolado 2, as revistas 1, a pilha de jornais 0,5, a garrafa PET 4, as garrafas de vidro
	 * 3, a latinha 2,5, as latas amassadas 1 e os cacos de vidro 2. Antes da parte 3: a sacola 12, o jornal 8, a PET 4, as garrafas 3, as latas
	 * 3, os cacos 2; antes da variação (15/10/2026): os sacos 30, o lixo espalhado 24, o entulho 14, o pneu 12, a caixa 12, a papelada 8.
	 */
	static Mobilia sortear(double u) {
		return u < 0.12 ? Mobilia.SACO_DE_LIXO : u < 0.20 ? Mobilia.SACOS_DE_LIXO : u < 0.32 ? Mobilia.LIXO_ESPALHADO : u < 0.44 ? Mobilia.ENTULHO_SOLTO
				: u < 0.50 ? Mobilia.PNEU_SOLTO : u < 0.62 ? Mobilia.CAIXA_DE_PAPELAO : u < 0.68 ? Mobilia.PAPELADA : u < 0.79 ? Mobilia.SACOLA_RASGADA
						: u < 0.84 ? Mobilia.JORNAL_NO_CHAO : u < 0.86 ? Mobilia.JORNAL_ENROLADO : u < 0.87 ? Mobilia.REVISTAS
								: u < 0.875 ? Mobilia.PILHA_DE_JORNAIS : u < 0.915 ? Mobilia.GARRAFA_PET : u < 0.945 ? Mobilia.GARRAFAS_DE_VIDRO
										: u < 0.97 ? Mobilia.LATINHA : u < 0.98 ? Mobilia.LATAS_AMASSADAS : Mobilia.CACOS_DE_VIDRO;
	}

	/**
	 * O que o foco da lixeira tem: só os miúdos (a sacola 35, o jornal no chão 13, o enrolado 5, as revistas 2, a PET 15, a latinha 9, as
	 * latas 3, as garrafas 10, os cacos 8; antes da parte 3, o jornal 20 e as latas 12).
	 */
	static Mobilia doFocoDaLixeira(double u) {
		return u < 0.35 ? Mobilia.SACOLA_RASGADA : u < 0.48 ? Mobilia.JORNAL_NO_CHAO : u < 0.53 ? Mobilia.JORNAL_ENROLADO : u < 0.55 ? Mobilia.REVISTAS
				: u < 0.70 ? Mobilia.GARRAFA_PET : u < 0.79 ? Mobilia.LATINHA : u < 0.82 ? Mobilia.LATAS_AMASSADAS : u < 0.92 ? Mobilia.GARRAFAS_DE_VIDRO
						: Mobilia.CACOS_DE_VIDRO;
	}

	/**
	 * O que o foco da caçamba tem: os sacos, as sacolas e as caixas de papelão, e os miúdos (o jornal no chão 8 e a pilha amarrada 4, a
	 * latinha 7 e as latas 3; antes da parte 3, o jornal 12 e as latas 10).
	 */
	static Mobilia doFocoDaCacamba(double u) {
		return u < 0.18 ? Mobilia.SACO_DE_LIXO : u < 0.28 ? Mobilia.SACOS_DE_LIXO : u < 0.50 ? Mobilia.SACOLA_RASGADA : u < 0.65 ? Mobilia.CAIXA_DE_PAPELAO
				: u < 0.73 ? Mobilia.JORNAL_NO_CHAO : u < 0.77 ? Mobilia.PILHA_DE_JORNAIS : u < 0.84 ? Mobilia.LATINHA : u < 0.87 ? Mobilia.LATAS_AMASSADAS
						: u < 0.95 ? Mobilia.GARRAFA_PET : Mobilia.GARRAFAS_DE_VIDRO;
	}

	/**
	 * O monte na calçada de meia-laje, meio bloco abaixo (em cima da laje): desde a 4ª leva (16/10/2026), cada um com o seu volume (o saco,
	 * os sacos, a caixa, o entulho, o pneu; antes tudo virava a camada fina); a papelada e o lixo espalhado, a camada; os miúdos novos da
	 * atualização de variação (17/10/2026), também a camada do lixo espalhado (o corte do plano: os _NA_LAJE novos ficam reservados).
	 */
	public static Mobilia naLaje(Mobilia m) {
		return switch (m) {
			case PAPELADA -> Mobilia.PAPELADA_NA_LAJE;
			case SACO_DE_LIXO -> Mobilia.SACO_NA_LAJE;
			case SACOS_DE_LIXO -> Mobilia.SACOS_NA_LAJE;
			case CAIXA_DE_PAPELAO -> Mobilia.CAIXA_NA_LAJE;
			case ENTULHO_SOLTO -> Mobilia.ENTULHO_NA_LAJE;
			case PNEU_SOLTO -> Mobilia.PNEU_NA_LAJE;
			default -> Mobilia.LIXO_NA_LAJE;
		};
	}

	static double dado(int x, int z, int canal) {
		long h = Povoados.mistura(SAL ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL) ^ ((long) canal << 56));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O mesmo dado com um índice a mais (o k-ésimo miúdo de um foco). */
	static double dado(int x, int z, int k, int canal) {
		return dado(x * 31 + k * 7919, z ^ k * 104729, canal);
	}

	/**
	 * O lixo das calçadas no chunk de canto (x0, z0), entre os trechos dados. A coluna é de quem a Estrada dá (o menor |lado| entre as ruas e
	 * as RODOVIAS: onde a rua chega na rodovia, a pista da rodovia ganha da calçada da rua) e só vale a calçada de rua; perto do trilho, nada.
	 */
	public static List<Lixo> doChunk(List<Trecho> trechos, int x0, int z0) {
		List<Trecho> vias = new ArrayList<>();
		List<Trecho> trilhos = new ArrayList<>();
		boolean temRua = false;
		for (Trecho t : trechos) {
			if (t.ferrovia()) {
				trilhos.add(t);
			} else {
				vias.add(t);
				temRua |= t.rua();
			}
		}
		List<Lixo> saida = new ArrayList<>();
		if (!temRua) {
			return saida;
		}
		for (int x = x0; x < x0 + 16; x++) {
			for (int z = z0; z < z0 + 16; z++) {
				if (dado(x, z, 0) >= CHANCE) {
					continue;
				}
				Leito l = Leito.em(vias, x, z);
				if (l == null || !l.rua().rua() || l.faixa() != Leito.Faixa.CALCADA || (!trilhos.isEmpty() && Leito.em(trilhos, x, z) != null)) {
					continue;
				}
				saida.add(new Lixo(x, z, sortear(dado(x, z, 1)), (int) (dado(x, z, 2) * 4), l));
			}
		}
		return saida;
	}

	// ================================================================================================= os focos e a cota
	/** O que a cota de uma cidade precisa saber: as colunas das entradas dos lotes, as das peças do mobiliário e os pontos de coleta. */
	record Cidade(Set<Long> entradas, Set<Long> pecas, List<PontosDeColeta.Ponto> pontos, boolean metropole) {
	}

	/** O cache por Rodovias (o sitioDaVariacao: o Rodovias não muda), com teto: o lixo novo de cada rua e o que cada cidade precisa. */
	static final class Cache {
		final Map<Long, List<Lixo>> ruas = new LinkedHashMap<>(256, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, List<Lixo>> mais) {
				return this.size() > RUAS;
			}
		};
		final Map<Long, Cidade> cidades = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Cidade> mais) {
				return this.size() > CIDADES;
			}
		};
		/** A cota de cada rua (a 3I: as colunas que o lixo de hoje ocupa, para a calçada da frente ficar fora dela). */
		final Map<Long, Set<Long>> ocupadas = new LinkedHashMap<>(256, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Set<Long>> mais) {
				return this.size() > RUAS;
			}
		};
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** O lixo NOVO (os focos, já com a cota) das ruas do chunk de canto (x0, z0), entre os trechos dados (os do chunk). */
	public static List<Lixo> focosDoChunk(Rodovias rodovias, List<Trecho> trechos, int x0, int z0) {
		List<Lixo> saida = new ArrayList<>();
		for (Trecho t : trechos) {
			if (!t.rua() || !reta(t)) {
				continue;
			}
			for (Lixo l : focosDaRua(rodovias, t)) {
				if (l.x() >= x0 && l.x() < x0 + 16 && l.z() >= z0 && l.z() < z0 + 16) {
					saida.add(l);
				}
			}
		}
		return saida;
	}

	/** A rua é reta num eixo (as ruas das cidades são: todos os pontos com o mesmo x ou o mesmo z; a conta da cota anda por ela estação a estação)? */
	public static boolean reta(Trecho t) {
		boolean mesmoX = true;
		boolean mesmoZ = true;
		for (int i = 1; i < t.xs().length; i++) {
			mesmoX &= t.xs()[i] == t.xs()[0];
			mesmoZ &= t.zs()[i] == t.zs()[0];
		}
		return t.a() != null && t.b() != null && (mesmoX || mesmoZ);
	}

	/** O lixo novo de uma rua (os focos com a cota), feito uma vez e guardado. */
	public static List<Lixo> focosDaRua(Rodovias rodovias, Trecho t) {
		Cache cache = rodovias.sitioDaVariacao(Cache.class, r -> new Cache());
		synchronized (cache) {
			List<Lixo> l = cache.ruas.get(t.semente());
			if (l != null) {
				return l;
			}
		}
		Cidade c = cidade(rodovias, cache, t);
		List<Lixo> novos = c == null ? List.of() : List.copyOf(new PlanoDaRua(rodovias, t, c).planejar());
		synchronized (cache) {
			List<Lixo> antes = cache.ruas.putIfAbsent(t.semente(), novos);
			return antes != null ? antes : novos;
		}
	}

	/** O lixo novo de uma rua SEM o cache (as provas: a regra de antes da 3I refaz a conta; o plano guardado é o da regra de agora). */
	static List<Lixo> focosDaRuaSemCache(Rodovias rodovias, Trecho t) {
		Cache cache = rodovias.sitioDaVariacao(Cache.class, r -> new Cache());
		Cidade c = cidade(rodovias, cache, t);
		return c == null ? List.of() : List.copyOf(new PlanoDaRua(rodovias, t, c).planejar());
	}

	/** A cidade (vila ou metrópole) dona da rua, com as entradas, as peças e os pontos; null se a rua não é de nenhuma. */
	private static Cidade cidade(Rodovias rodovias, Cache cache, Trecho t) {
		for (Povoado no : rodovias.povoados().nosPerto(t.a().x(), t.a().z(), 1)) {
			if (no.tipo() != Povoados.Tipo.VILA && no.tipo() != Povoados.Tipo.METROPOLE || no.distancia(t.a().x(), t.a().z()) > no.raio() + 8) {
				continue;
			}
			Sinalizacao sinal = rodovias.sinalizacao(no);
			if (!sinal.temARua(t)) {
				continue;
			}
			synchronized (cache) {
				Cidade c = cache.cidades.get(no.semente());
				if (c != null) {
					return c;
				}
			}
			List<Predio> predios = no.tipo() == Povoados.Tipo.METROPOLE ? rodovias.plantaDaMetropole(no).predios() : rodovias.planta(no).predios();
			Set<Long> entradas = new HashSet<>();
			for (Predio p : predios) {
				int[] f = fachada(p);
				for (int k = 0; k <= 9; k++) {
					for (int lado = -1; lado <= 1; lado++) {
						entradas.add(chave(f[0] + f[2] * k + (f[2] == 0 ? lado : 0), f[1] + f[3] * k + (f[3] == 0 ? lado : 0)));
					}
				}
			}
			Set<Long> pecas = new HashSet<>();
			for (Sinalizacao.Objeto o : sinal.objetos()) {
				for (Sinalizacao.Bloco b : o.blocos()) {
					pecas.add(chave(b.x(), b.z()));
				}
			}
			Cidade c = new Cidade(entradas, pecas, PontosDeColeta.plano(rodovias, no).pontos(), no.tipo() == Povoados.Tipo.METROPOLE);
			synchronized (cache) {
				Cidade antes = cache.cidades.putIfAbsent(no.semente(), c);
				return antes != null ? antes : c;
			}
		}
		return null;
	}

	/**
	 * A coluna da rua está na COTA DO LIXO (a base 3 da 3I, 05/11/2026: a calçada da frente fica fora dela)? O monte de hoje (o canal 0), o
	 * lixo novo da rua (os focos e a sarjeta), o ponto de coleta e a peça do mobiliário da cidade dona da rua.
	 */
	static boolean ocupadaPeloLixo(Rodovias rodovias, Trecho t, int x, int z) {
		if (dado(x, z, 0) < CHANCE) {
			return true;
		}
		if (t.a() == null || t.b() == null) {
			return false;
		}
		Cache cache = rodovias.sitioDaVariacao(Cache.class, r -> new Cache());
		Set<Long> dela;
		synchronized (cache) {
			dela = cache.ocupadas.get(t.semente());
		}
		if (dela == null) {
			dela = new HashSet<>();
			Cidade c = cidade(rodovias, cache, t);
			if (c != null) {
				dela.addAll(c.pecas());
				for (PontosDeColeta.Ponto q : c.pontos()) {
					dela.add(chave(q.x(), q.z()));
				}
			}
			if (reta(t)) {
				for (Lixo l : focosDaRua(rodovias, t)) {
					dela.add(chave(l.x(), l.z()));
				}
			}
			synchronized (cache) {
				Set<Long> antes = cache.ocupadas.putIfAbsent(t.semente(), dela);
				dela = antes != null ? antes : dela;
			}
		}
		return dela.contains(chave(x, z));
	}

	/** O ponto de coleta tem o foco (a lixeira cheia, caída ou só com o poste, CHANCE_DO_FOCO delas; a caçamba, sempre)? */
	public static boolean temFoco(PontosDeColeta.Ponto q) {
		return PlanoDaRua.foco(q);
	}

	/** O meio da fachada, logo fora do lote, e a normal para fora {x, z, nx, nz} (a conta do bicicletário). */
	static int[] fachada(Predio p) {
		int cx = (p.x0() + p.x1()) / 2;
		int cz = (p.z0() + p.z1()) / 2;
		return switch (p.frente()) {
			case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
			case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
			case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
			case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
		};
	}

	/** A conta do lixo novo de uma rua: os montes de hoje e os pontos contam, os focos entram se cabem. */
	private static final class PlanoDaRua {
		private final Rodovias rodovias;
		private final Trecho t;
		private final Cidade cidade;
		private final Map<Long, List<Trecho>> viasDoChunk = new HashMap<>();
		private final Map<Long, List<Trecho>> trilhosDoChunk = new HashMap<>();
		/** O que já está em cada coluna (o monte, o ponto, o miúdo novo): o móvel, ou null no ponto. */
		private final Map<Long, Mobilia> ocupadas = new HashMap<>();
		private final Set<Long> pontos = new HashSet<>();
		private final Set<Long> vistasDaPista = new HashSet<>();
		private final Set<Long> vistasDaCalcada = new HashSet<>();
		/** Por célula (o lado e a estação / CELULA): {lixo, volume, foco}. */
		private final Map<Long, int[]> celulas = new HashMap<>();
		/** Por lado: {colunas de calçada, lixo}. */
		private final int[][] lados = new int[2][2];

		PlanoDaRua(Rodovias rodovias, Trecho t, Cidade cidade) {
			this.rodovias = rodovias;
			this.t = t;
			this.cidade = cidade;
		}

		private Leito leito(int x, int z) {
			long k = chave(x >> 4, z >> 4);
			List<Trecho> v = this.viasDoChunk.get(k);
			if (v == null) {
				int x0 = x & ~15;
				int z0 = z & ~15;
				v = new ArrayList<>();
				List<Trecho> trilhos = new ArrayList<>();
				for (Trecho q : this.rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15)) {
					(q.ferrovia() ? trilhos : v).add(q);
				}
				this.viasDoChunk.put(k, v);
				this.trilhosDoChunk.put(k, trilhos);
			}
			List<Trecho> trilhos = this.trilhosDoChunk.get(k);
			if (!trilhos.isEmpty() && Leito.em(trilhos, x, z) != null) {
				return null;
			}
			Leito l = Leito.em(v, x, z);
			return l == null || l.rua().semente() != this.t.semente() ? null : l;
		}

		/** A caixa {x0, z0, x1, z1} do trecho, alargada de 'folga'. */
		private static double[] caixa(Trecho t, double folga) {
			double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int i = 0; i < t.xs().length; i++) {
				c[0] = Math.min(c[0], t.xs()[i] - folga);
				c[1] = Math.min(c[1], t.zs()[i] - folga);
				c[2] = Math.max(c[2], t.xs()[i] + folga);
				c[3] = Math.max(c[3], t.zs()[i] + folga);
			}
			return c;
		}

		private static int lado(Leito l) {
			return l.lado() >= 0 ? 0 : 1;
		}

		private int[] celula(Leito l) {
			long k = lado(l) * 0x1_0000_0000L + (long) Math.floor(l.estacao() / CELULA);
			return this.celulas.computeIfAbsent(k, c -> new int[3]);
		}

		List<Lixo> planejar() {
			double meia = this.t.via().meiaPista;
			double comprimento = this.t.comprimento();
			// 1. as colunas de calçada e os montes de hoje (a mesma conta do doChunk: o canal 0 nas colunas que a Estrada dá a esta rua); e os
			// lugares da sarjeta e do meio da pista (o lixo novo que o vento junta, tentado no fim)
			List<int[]> naPista = new ArrayList<>();
			for (double s = 0.5; s < comprimento; s += 1) {
				double[] p = Povoados.pontoNaEstacao(this.t, s);
				double[] d = Povoados.direcaoNaEstacao(this.t, s);
				for (int sinal = -1; sinal <= 1; sinal += 2) {
					// as colunas da pista e da calçada (o eixo da rua pode estar no meio ou na beira do bloco: o Leito confere cada uma)
					for (double o = 0; o <= meia + 2.5; o += 0.5) {
						int x = (int) Math.floor(p[0] - d[1] * sinal * o);
						int z = (int) Math.floor(p[1] + d[0] * sinal * o);
						Leito l = this.leito(x, z);
						if (l != null && l.faixa() == Leito.Faixa.PISTA && !this.vistasDaPista.contains(chave(x, z))) {
							this.vistasDaPista.add(chave(x, z));
							double chance = Math.abs(l.lado()) >= meia - 1 ? CHANCE_NA_SARJETA : CHANCE_NO_MEIO_DA_PISTA;
							if (dado(x, z, C_SARJETA) < chance) {
								naPista.add(new int[] {x, z});
							}
						}
						if (l == null || l.faixa() != Leito.Faixa.CALCADA || !this.vistasDaCalcada.add(chave(x, z))) {
							continue;
						}
						this.lados[lado(l)][0]++;
						this.calcadas.add(new int[] {x, z});
						if (dado(x, z, 0) < CHANCE) {
							Mobilia m = sortear(dado(x, z, 1));
							this.ocupadas.put(chave(x, z), m);
							this.somar(l, m, false);
						}
					}
				}
			}
			// 2. os pontos de coleta desta rua (a lixeira e a caçamba contam como uma coisa de volume) e as células de foco
			List<PontosDeColeta.Ponto> desta = new ArrayList<>();
			double[] caixa = caixa(this.t, this.t.via().borda + 2);
			for (PontosDeColeta.Ponto q : this.cidade.pontos()) {
				if (q.x() < caixa[0] || q.x() > caixa[2] || q.z() < caixa[1] || q.z() > caixa[3]) {
					continue;
				}
				Leito l = this.leito(q.x(), q.z());
				if (l == null) {
					continue;
				}
				desta.add(q);
				this.pontos.add(chave(q.x(), q.z()));
				this.ocupadas.put(chave(q.x(), q.z()), null);
				this.somar(l, Mobilia.CAIXA_DE_PAPELAO, l.faixa() == Leito.Faixa.PISTA);
				if (foco(q)) {
					this.celula(l)[2] = 1;
				}
			}
			// 3. os focos, na ordem dos pontos e dos miúdos; cada um só entra se cabe
			List<Lixo> saida = new ArrayList<>();
			for (PontosDeColeta.Ponto q : desta) {
				if (!foco(q)) {
					continue;
				}
				boolean cacamba = q.tipo() == PontosDeColeta.Tipo.CACAMBA;
				int raio = cacamba ? 3 : 2;
				int n = cacamba ? 2 + (int) (dado(q.x(), q.z(), C_QUANTOS) * 5) + (q.estado() == PontosDeColeta.CACAMBA_TOMBADA ? 1 : 0)
						: 1 + (int) (dado(q.x(), q.z(), C_QUANTOS) * 3);
				for (int k = 0; k < n; k++) {
					for (int tentativa = 0; tentativa < 5; tentativa++) {
						int i = k * 8 + tentativa;
						int x = q.x() + (int) Math.floor(dado(q.x(), q.z(), i, C_ONDE_X) * (2 * raio + 1)) - raio;
						int z = q.z() + (int) Math.floor(dado(q.x(), q.z(), i, C_ONDE_Z) * (2 * raio + 1)) - raio;
						double u = dado(q.x(), q.z(), i, C_QUAL);
						Mobilia m = cacamba ? doFocoDaCacamba(u) : doFocoDaLixeira(u);
						Lixo l = this.tentar(x, z, m, (int) (dado(q.x(), q.z(), i, C_RUMO) * 4), cacamba && q.naPista());
						if (l != null) {
							saida.add(l);
							break;
						}
					}
				}
			}
			// 4. a sarjeta e o meio da pista: um miúdo onde cabe (a cota da célula de cada lado vale também para a pista)
			for (int[] c : naPista) {
				Lixo l = this.tentar(c[0], c[1], doFocoDaLixeira(dado(c[0], c[1], C_SARJETA_QUAL)), (int) (dado(c[0], c[1], C_RUMO) * 4), true);
				if (l != null) {
					saida.add(l);
				}
			}
			// 5. a 3I (05/11/2026), depois de todo o lixo de antes (que fica onde estava: só o novo entra, se cabe na cota): o FOCO DA CAÇAMBA DE
			// ENTULHO (a 3R deixou para a 3I: o entulho, os sacos e as caixas em volta dela) e os OBJETOS PERDIDOS da calçada (o guarda-chuva e o
			// calçado: raros, um sinal; contam na cota como 1 coisa). Na regra de antes, nada
			if (RegraDa3I.ativa()) {
				for (PontosDeColeta.Ponto q : desta) {
					if (q.tipo() != PontosDeColeta.Tipo.ENTULHO || dado(q.x(), q.z(), C_FOCO) >= 0.6) {
						continue;
					}
					int n = 2 + (int) (dado(q.x(), q.z(), C_QUANTOS) * 3);
					for (int k = 0; k < n; k++) {
						for (int tentativa = 0; tentativa < 5; tentativa++) {
							int i = 100 + k * 8 + tentativa;
							int x = q.x() + (int) Math.floor(dado(q.x(), q.z(), i, C_ONDE_X) * 7) - 3;
							int z = q.z() + (int) Math.floor(dado(q.x(), q.z(), i, C_ONDE_Z) * 7) - 3;
							double u = dado(q.x(), q.z(), i, C_QUAL);
							Mobilia m = u < 0.35 ? Mobilia.ENTULHO_SOLTO : u < 0.55 ? Mobilia.SACOS_DE_LIXO : u < 0.75 ? Mobilia.CAIXA_DE_PAPELAO
									: u < 0.9 ? Mobilia.LIXO_ESPALHADO : Mobilia.SACOLA_RASGADA;
							Lixo l = this.tentar(x, z, m, (int) (dado(q.x(), q.z(), i, C_RUMO) * 4), q.naPista());
							if (l != null) {
								saida.add(l);
								break;
							}
						}
					}
				}
				for (int[] c : this.calcadas) {
					if (dado(c[0], c[1], C_PERDIDO) >= PERDIDO_NA_CALCADA * (this.cidade.metropole() ? 1 : 0.4)) {
						continue;
					}
					Mobilia m = dado(c[0], c[1], C_PERDIDO_QUAL) < 0.55 ? Mobilia.GUARDA_CHUVA : Mobilia.OBJETO_PERDIDO;
					Lixo l = this.tentar(c[0], c[1], m, (int) (dado(c[0], c[1], C_RUMO) * 4), false);
					if (l != null) {
						saida.add(l);
					}
				}
			}
			return saida;
		}

		/** As colunas de calçada desta rua (a 3I: os objetos perdidos). */
		private final List<int[]> calcadas = new ArrayList<>();

		/** A lixeira cheia, caída ou só com o poste tem o foco (CHANCE_DO_FOCO delas); a caçamba, sempre. */
		static boolean foco(PontosDeColeta.Ponto q) {
			// a caçamba de entulho (a 3R, 31/10/2026: o gancho mínimo na decoração): o foco em volta dela é da 3I; até lá, nenhum
			if (q.tipo() == PontosDeColeta.Tipo.ENTULHO) {
				return false;
			}
			if (q.tipo() == PontosDeColeta.Tipo.CACAMBA) {
				return true;
			}
			int forma = PontosDeColeta.forma(q.estado());
			boolean sujo = forma == PontosDeColeta.CAIDA || forma == PontosDeColeta.SO_POSTE || PontosDeColeta.cheia(q.estado());
			return sujo && dado(q.x(), q.z(), C_FOCO) < CHANCE_DO_FOCO;
		}

		private void somar(Leito l, Mobilia m, boolean naPista) {
			int[] c = this.celula(l);
			c[0]++;
			if (m.volume()) {
				c[1]++;
			}
			if (!naPista) {
				this.lados[lado(l)][1]++;
			}
		}

		/** O miúdo (x, z) entra? A calçada desta rua (ou a pista, no foco da caçamba que está nela), livre, fora das entradas e das peças, com a cota. */
		private Lixo tentar(int x, int z, Mobilia m, int rumo, boolean pistaTambem) {
			long k = chave(x, z);
			if (this.ocupadas.containsKey(k) || this.cidade.entradas().contains(k)) {
				return null;
			}
			Leito l = this.leito(x, z);
			boolean naPista = l != null && l.faixa() == Leito.Faixa.PISTA;
			if (l == null || !(l.faixa() == Leito.Faixa.CALCADA || naPista && pistaTambem)) {
				return null;
			}
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					long v = chave(x + dx, z + dz);
					if (this.cidade.pecas().contains(v) || this.ocupadas.get(v) == m) {
						return null;
					}
				}
			}
			int[] c = this.celula(l);
			int dobro = c[2] == 1 ? 2 : 1;
			if (c[0] >= LIXO_POR_CELULA * dobro || m.volume() && c[1] >= VOLUME_POR_CELULA * dobro) {
				return null;
			}
			int[] lado = this.lados[lado(l)];
			if (!naPista && lado[1] + 1 > Math.max(1, Math.floor(TETO_DO_LADO * lado[0]))) {
				return null;
			}
			this.ocupadas.put(k, m);
			this.somar(l, m, naPista);
			return new Lixo(x, z, m, rumo, l);
		}
	}

	// ===================================================================== a decoração parte 3 (a frente 1F, 18/10/2026): os miúdos de verdade
	// O pedido do dono (17/10/2026): "latas no chão, garrafas plásticas no chão que não sejam meros pixels, mas que sejam realmente um objeto
	// muito pequeno no chão, mas que seja um objeto distinguível", e os jornais jogados nas ruas; a resposta 5 (18/10/2026): o carrinho de bebê
	// vazio "bem menos" nas ruas. Os montes de hoje nas MESMAS colunas (a divisão nova do sortear: a latinha, o jornal enrolado, as revistas e
	// a pilha de jornais; a PET e o jornal no chão com as variantes desenhadas); a variante de cada miúdo pela posição (o canal 20); os JORNAIS
	// NA PORTA (os rolos empilhados na frente do portão de 3 a 8% das casas: a entrega que ninguém recolheu); o CARRINHO DE BEBÊ raríssimo na
	// calçada. Os números são proposta do agente; as medidas, no LixoNasRuasTest.

	/**
	 * Os cômodos dos miúdos de verdade da 1F dentro dos prédios: VAZIO, de propósito. A costura foi para a 4D (o corte 1, 13/11/2026): os miúdos
	 * de verdade nos cômodos da cidade estão no Cortes4D (o ONDE dele, na união da parte 3), no fim do pós-passe da 4D (Interiores4D.parteTres);
	 * o gancho daqui rodaria no Sala.completar, antes dos pós-passes das frentes de antes, e tomaria as células delas (a prova do limite cairia).
	 * Os miúdos de dentro da 1F estão nas bases e no metrô.
	 */
	static final java.util.Map<Mobilia, java.util.Set<Ambiente>> ONDE_DENTRO = java.util.Map.of();

	/**
	 * Os miúdos de verdade num cômodo do pós-passe (chamado no fim do Interiores.Sala.completar, com o sorteio próprio): NADA, de propósito (a
	 * costura foi para o Cortes4D, no fim do pós-passe da 4D: ver o ONDE_DENTRO).
	 */
	static void nosComodos(Interiores.Sala s) {
	}

	/** A chance de cada coluna de calçada de rua ter o carrinho de bebê vazio (a resposta 5: "bem menos" que no aeroporto; λ ≤ 0,1 por 10 km). */
	static final double CHANCE_DO_CARRINHO = 2.0e-6;
	/** A chance de cada casa (e sobrado) ter os jornais na porta (de 3 a 8% das casas). */
	static final double JORNAIS_NA_PORTA = 0.05;
	/**
	 * A variante desenhada SÓ para a porta (os 4 rolos empilhados, cada um mais amarelo que o de cima: o lab/decoracao3_fora.py); o sorteio
	 * da rua nunca a tira. A porta também usa a de 2 e a de 3 rolos (varianteDaPorta).
	 */
	public static final int VARIANTE_DA_PORTA = 3;

	/**
	 * Os pesos das variantes desenhadas de cada miúdo na rua (o lab/decoracao3_fora.py; a ordem é a da variante): a garrafa PET (deitada
	 * incolor, a verde, de pé, amassada, sem a tampa e o fundo cortado, o grupo), a latinha (deitada reta, a 22,5, a 45, de pé, amassada,
	 * pisada), o jornal no chão (as folhas, o dobrado, o amarelado, o enrugado), o enrolado (1, 2 e 3 rolos, os da porta: só na porta, o
	 * amarelo), a pilha (inteira, rasgada, a pequena), as revistas (em leque, empilhadas, a aberta) e o carrinho (a capota erguida azul, a
	 * baixada vinho, dobrado, sem uma roda, vinho, cinza).
	 */
	private static final java.util.Map<Mobilia, double[]> PESOS_DAS_VARIANTES = java.util.Map.ofEntries(
			java.util.Map.entry(Mobilia.GARRAFA_PET, new double[] {30, 20, 5, 20, 15, 10}),
			java.util.Map.entry(Mobilia.LATINHA, new double[] {22, 20, 18, 8, 17, 15}),
			java.util.Map.entry(Mobilia.JORNAL_NO_CHAO, new double[] {40, 25, 20, 15}),
			java.util.Map.entry(Mobilia.JORNAL_ENROLADO, new double[] {40, 20, 10, 0, 30}),
			java.util.Map.entry(Mobilia.PILHA_DE_JORNAIS, new double[] {40, 40, 20}),
			java.util.Map.entry(Mobilia.REVISTAS, new double[] {45, 25, 30}),
			java.util.Map.entry(Mobilia.CARRINHO_DE_BEBE, new double[] {25, 15, 10, 15, 20, 15}),
			// a 3I (05/11/2026; o lab/decoracao3_3i.py): o casco (a 600 de pé, deitada, as long neck, a de vinho, a de cachaça, o gargalo
			// partido, só o gargalo, o fundo, os cacos, as duas), o copo (o copinho, amassado, tombado, a pilha, o de tampa nas 4 cores, os
			// tombados, o amassado, o americano inteiro e quebrado, os dois copinhos), a embalagem (a pizza fechada, entreaberta, aberta, a
			// pilha, a marmita fechada, aberta, partida, o saco de papel, amassado, as caixinhas, a pisada, a pizza com a caixinha), o
			// guarda-chuva e os objetos perdidos
			java.util.Map.entry(Mobilia.CASCO_DE_GARRAFA, new double[] {12, 14, 8, 8, 6, 6, 12, 8, 6, 10, 6, 4}),
			java.util.Map.entry(Mobilia.COPO_DESCARTAVEL, new double[] {12, 8, 8, 4, 6, 6, 6, 6, 6, 6, 6, 4, 4, 6}),
			java.util.Map.entry(Mobilia.EMBALAGEM_DE_COMIDA, new double[] {10, 8, 8, 4, 8, 8, 6, 8, 8, 6, 6, 6, 6, 4}),
			java.util.Map.entry(Mobilia.GUARDA_CHUVA, new double[] {20, 10, 15, 10, 5, 15, 10, 15}),
			java.util.Map.entry(Mobilia.OBJETO_PERDIDO, new double[] {9, 9, 9, 9, 12, 12, 8, 10, 8, 8, 6}));

	/** A variante desenhada do miúdo na coluna (x, z), pelos pesos (a conta pura: o mesmo em qualquer ordem dos chunks); 0 sem variante. */
	public static int variante(Mobilia m, int x, int z) {
		return varianteDoDado(m, dado(x, z, C_VARIANTE));
	}

	/**
	 * A variante desenhada do miúdo pelos pesos, de um dado de 0 a 1 (a conta da rua, do metrô e dos cômodos das bases: cada um dá o dado
	 * dele); 0 sem variante.
	 */
	public static int varianteDoDado(Mobilia m, double dado) {
		double[] p = PESOS_DAS_VARIANTES.get(m);
		if (p == null) {
			return 0;
		}
		double soma = 0;
		for (double q : p) {
			soma += q;
		}
		double u = dado * soma;
		for (int v = 0; v < p.length; v++) {
			u -= p[v];
			if (u < 0) {
				return Math.min(v, m.variantes() - 1);
			}
		}
		return 0;
	}

	/**
	 * O CARRINHO DE BEBÊ das calçadas do chunk de canto (x0, z0): a coluna de calçada de rua com o dado do canal 21 abaixo da
	 * CHANCE_DO_CARRINHO, fora do trilho (o rumo, o estado e a variante pela posição). O Lixo diz o lugar; quem põe é o daCidade.
	 */
	public static List<Lixo> carrinhosDoChunk(List<Trecho> trechos, int x0, int z0) {
		List<Lixo> saida = new ArrayList<>();
		List<Trecho> vias = new ArrayList<>();
		List<Trecho> trilhos = new ArrayList<>();
		for (Trecho t : trechos) {
			(t.ferrovia() ? trilhos : vias).add(t);
		}
		for (int x = x0; x < x0 + 16; x++) {
			for (int z = z0; z < z0 + 16; z++) {
				if (dado(x, z, C_CARRINHO) >= CHANCE_DO_CARRINHO) {
					continue;
				}
				Leito l = Leito.em(vias, x, z);
				if (l == null || !l.rua().rua() || l.faixa() != Leito.Faixa.CALCADA || (!trilhos.isEmpty() && Leito.em(trilhos, x, z) != null)) {
					continue;
				}
				saida.add(new Lixo(x, z, Mobilia.CARRINHO_DE_BEBE, (int) (dado(x, z, C_CARRINHO_QUAL) * 4), l));
			}
		}
		return saida;
	}

	/**
	 * Os JORNAIS NA PORTA, quantos (a revisão da 1F, 18/10/2026: a lista pede de 2 a 5 rolos, e a mesma pilha em toda porta tinha a cara de
	 * padrão): a de 2 rolos (a variante 1) 25%, a de 3 (a 2: os de baixo mais amarelos) 35%, a de 4 (a VARIANTE_DA_PORTA) 40%, pela posição.
	 */
	public static int varianteDaPorta(int x, int z) {
		double u = dado(x, z, C_PORTA_QUAL);
		return u < 0.25 ? 1 : u < 0.60 ? 2 : VARIANTE_DA_PORTA;
	}

	/** O estado dos jornais na porta pela posição: o gasto (molhado, manchado) 65%, o de sempre (já velho) 35%. */
	static Mobilia.Estado estadoDaPorta(int x, int z) {
		return dado(x * 3 - 7, z * 11 + 5, C_PORTA_QUAL) < 0.65 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	/** O estado do carrinho na calçada pela posição: tombado 20%, gasto 60%, inteiro 20%. */
	static Mobilia.Estado estadoDoCarrinho(int x, int z) {
		double u = dado(x * 7 + 3, z * 5 - 11, C_CARRINHO_QUAL);
		return u < 0.20 ? Mobilia.Estado.TOMBADO : u < 0.80 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	/**
	 * OS JORNAIS NA PORTA das casas e dos sobrados cujo lugar cai no chunk de canto (x0, z0): na calçada da frente do portão (o meio da
	 * fachada, o fachada do bicicletário; a primeira coluna de calçada para fora: portaNaCalcada), em JORNAIS_NA_PORTA das casas; os rolos
	 * empilhados virados para a rua.
	 */
	public static List<Lixo> jornaisNaPorta(Rodovias rodovias, List<Trecho> trechos, int x0, int z0) {
		List<Lixo> saida = new ArrayList<>();
		List<Trecho> vias = new ArrayList<>();
		for (Trecho t : trechos) {
			if (!t.ferrovia()) {
				vias.add(t);
			}
		}
		for (com.devilsden.ruinas.cidade.Planta pl : rodovias.plantasPerto(x0 - 10, z0 - 10, x0 + 25, z0 + 25)) {
			for (Predio p : pl.predios()) {
				if (p.tipo() != Predio.Tipo.CASA && p.tipo() != Predio.Tipo.SOBRADO) {
					continue;
				}
				int[] f = fachada(p);
				if (dado(f[0], f[1], C_PORTA) >= JORNAIS_NA_PORTA) {
					continue;
				}
				int[] lugar = portaNaCalcada(vias, f);
				if (lugar == null || lugar[0] < x0 || lugar[0] > x0 + 15 || lugar[1] < z0 || lugar[1] > z0 + 15) {
					continue;
				}
				int rumo = f[3] < 0 ? 0 : f[2] > 0 ? 1 : f[3] > 0 ? 2 : 3;
				saida.add(new Lixo(lugar[0], lugar[1], Mobilia.JORNAL_ENROLADO, rumo, Leito.em(vias, lugar[0], lugar[1])));
			}
		}
		return saida;
	}

	/** O topo da coluna do lixo (o y onde o miúdo fica; com o meio, a meia-laje embaixo): a conta do Mobiliar (o dev e a fonte do medidor). */
	public static double topoDaColuna(Rodovias rodovias, Lixo l) {
		return Mobiliar.topo(rodovias, l.leito(), l.x(), l.z());
	}

	/**
	 * A frente do portão na calçada: da coluna logo fora do lote (o fachada), andando para fora até 9 (o recuo), a primeira coluna de calçada
	 * de rua {x, z}; null se antes vem a pista (a casa sem calçada na frente) ou nada.
	 */
	static int[] portaNaCalcada(List<Trecho> vias, int[] f) {
		for (int k = 0; k <= 9; k++) {
			int x = f[0] + f[2] * k;
			int z = f[1] + f[3] * k;
			Leito l = Leito.em(vias, x, z);
			if (l == null) {
				continue;
			}
			if (l.rua().rua() && l.faixa() == Leito.Faixa.CALCADA) {
				return new int[] {x, z};
			}
			if (l.faixa() == Leito.Faixa.PISTA) {
				return null;
			}
		}
		return null;
	}

	/**
	 * A CIDADE DA 1F no chunk de canto (x0, z0) (chamado pelo InterioresDoMetro.construir, o gancho da 1F no Mobiliar, depois do lixo): a
	 * VARIANTE dos miúdos dos montes e dos focos que o Mobiliar já pôs na variante 0 (no mesmo lugar, só onde o bloco é o miúdo dela: a
	 * meia-laje é a camada, sem variante), os JORNAIS NA PORTA e o CARRINHO DE BEBÊ (só onde o mundo tem ar, a face firme embaixo e nenhum
	 * veículo). Diz se mexeu em algo.
	 */
	static boolean daCidade(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Trecho> trechos = rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15);
		boolean temRua = false;
		for (Trecho t : trechos) {
			temRua |= t.rua();
		}
		if (!temRua) {
			// a 3I: os ganchos longe da rua (o miolo do parque, o presídio fora da cidade); nada na regra de antes. A 4D (13/11/2026): os miúdos
			// da obra parada no lote atrás do tapume (o chunk do lote pode não ter rua)
			boolean semRua = Rua3I.semRua(level, x0, z0, rodovias);
			return Rua4D.construir(level, x0, z0, rodovias) | semRua;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		List<Lixo> montes = new ArrayList<>(doChunk(trechos, x0, z0));
		montes.addAll(focosDoChunk(rodovias, trechos, x0, z0));
		for (Lixo l : montes) {
			int v = variante(l.mobilia(), l.x(), l.z());
			if (v == 0) {
				continue;
			}
			double topo = Mobiliar.topo(rodovias, l.leito(), l.x(), l.z());
			if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
				continue;
			}
			BlockState s = level.getBlockState(pos.set(l.x(), (int) Math.rint(topo), l.z()));
			if (s.getBlock() == BlocosDaDecoracao.bloco(l.mobilia()) && s.hasProperty(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE)) {
				level.setBlock(pos, s.setValue(com.devilsden.decoracao.bloco.BlocoMovelComVariante.VARIANTE, v), 2);
				fez = true;
			}
		}
		Set<Long> veiculos = null;
		List<Lixo> novos = new ArrayList<>(jornaisNaPorta(rodovias, trechos, x0, z0));
		novos.addAll(carrinhosDoChunk(trechos, x0, z0));
		for (Lixo l : novos) {
			double topo = Mobiliar.topo(rodovias, l.leito(), l.x(), l.z());
			if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
				continue;
			}
			int y = (int) Math.rint(topo);
			if (veiculos == null) {
				veiculos = Mobiliar.veiculos(rodovias, x0, z0);
			}
			if (!Mobiliar.cabe(level, pos, l.x(), y, l.z(), veiculos)) {
				continue;
			}
			boolean carrinho = l.mobilia() == Mobilia.CARRINHO_DE_BEBE;
			Mobilia.Estado e = carrinho ? estadoDoCarrinho(l.x(), l.z()) : estadoDaPorta(l.x(), l.z());
			int v = carrinho ? variante(l.mobilia(), l.x(), l.z()) : varianteDaPorta(l.x(), l.z());
			level.setBlock(pos.set(l.x(), y, l.z()), BlocosDaDecoracao.bloco(l.mobilia()).estado(l.rumo(), e, v), 2);
			fez = true;
		}
		// a onda 3 (a frente 3I, 05/11/2026): a rua da 3I (o saco rasgado no lugar dos sacos, a calçada da frente, o enganchado, o vento, os
		// abrigos, os postes, a barricada e a banca); na regra de antes, nada
		fez |= Rua3I.construir(level, x0, z0, rodovias, montes);
		// a onda 4 (a frente 4D, 13/11/2026): os miúdos da obra parada (a vala, o tapume) e os sacos junto da caçamba de entulho; na regra de
		// antes, nada
		fez |= Rua4D.construir(level, x0, z0, rodovias);
		return fez;
	}
}
