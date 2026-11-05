package com.devilsden.ruinas.cidade;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * OS PONTOS DE COLETA DO LIXO (a atualização de variação, a frente 1L, 17/10/2026; o pedido do dono de 16/10/2026: "lixeiras nas casas,
 * como as do Brasil mesmo, que são estruturas metálicas na frente das casas" e "pequenas caçambas verdes na calçada e no meio da rua onde há
 * comércio"): o PLANO das lixeiras e das caçambas de uma cidade inteira (vila ou metrópole), pela conta (o mesmo em qualquer ordem dos
 * chunks), feito uma vez e guardado num cache próprio por Rodovias, com teto de tamanho (a sugestão 30 da crítica: três mods o chamam em
 * cada chunk; o Rodovias não muda). Os blocos são do BlocosDaColeta, e quem os põe no chunk é o ColetaNoChunk. Lê a planta, as ruas e as
 * reservas da Sinalizacao (as peças, os pontos de ônibus) e os postes de luz, SEM mudá-los: o HashDeAntes das cidades fica igual.
 * <ul>
 * <li>A LIXEIRA: na CASA e no SOBRADO (CHANCE_LIXEIRA_VILA nas vilas, CHANCE_LIXEIRA_METROPOLE nas metrópoles), na calçada da fachada (a rua
 * paralela mais perto do meio dela, a conta do bicicletário), na coluna do meio-fio (55%, onde o caminhão pega) ou na de dentro (encostada
 * no muro); ao longo da frente, só no QUARTO DE FORA de cada lado (a porta e o portão ficam no meio: Arquiteto), a 1 da divisa do lote, a 3
 * de outra, nunca a menos de 1 de uma peça do mobiliário nem de um poste de luz. Os modelos (a suspensa 45%, a de grade 35%, a com tampa
 * 20%), o estado (inteira 55, torta 15, caída 12, só o poste 12, sumida 6), a ferrugem (1 a 3, as chances dos veículos) e a sacola dentro
 * (35%). O MURO (a casa derrubada) guarda a lixeira caída em 12%.</li>
 * <li>A CAÇAMBA: no comércio (CHANCE_CACAMBA por tipo), ao lado da entrada: na calçada (50%), na pista encostada no meio-fio (35%) ou ROLADA
 * no meio da rua (15%: de 1 a 4 da calçada, girada, metade tombada); o estado (inteira 30, gasta 45, tombada 20, sem a tampa 5; a tombada só
 * na pista). No máximo UMA por lado de quarteirão (o teto do plano: o lado de cada trecho de rua).</li>
 * </ul>
 * Na cidade da queda de avião, nada no núcleo nem nos montes. Os sorteios: a semente do prédio com SAL_COLETA, nos canais 1900 a 1919
 * (reservados no plano da variação §9.4: nenhum é de outra conta; CANAIS). Os números são proposta do agente; as frequências medidas estão
 * no PontosDeColetaTest. Chamam (o contrato do plano da variação, §8.1): o NaColeta e o filtro da coleta do Estacionar (mod Carros, frente
 * 1V), o LixoNasRuas e o Mobiliar (mod Decoração: os focos e a cota) e o dev (IrNaColeta). A dona pode acrescentar à API; trocar, só com o
 * integrador.
 */
public final class PontosDeColeta {
	/** O sal das contas da coleta (plano §9.4); os canais 1900 a 1919. */
	public static final long SAL_COLETA = 0xC01E_7A5A_1001_1900L;

	// ------------------------------------------------------------------------------------------ as chances (proposta do agente)
	public static final double CHANCE_LIXEIRA_VILA = 0.50;
	public static final double CHANCE_LIXEIRA_METROPOLE = 0.44;
	/** O muro (a casa derrubada) guarda a lixeira caída. */
	public static final double CHANCE_LIXEIRA_MURO = 0.12;

	// ----------------------------------------------------------------------------------------- os sorteios (canais 1900 a 1919)
	static final long C_LIXEIRA = 1900;
	static final long C_MODELO = 1901;
	static final long C_ESTADO = 1902;
	static final long C_FERRUGEM = 1903;
	static final long C_CHEIA = 1904;
	static final long C_QUARTO = 1905;
	static final long C_AO_LONGO = 1906;
	static final long C_COLUNA = 1907;
	static final long C_CACAMBA = 1908;
	static final long C_ONDE = 1909;
	static final long C_DESLOCA = 1910;
	static final long C_ROLA = 1911;
	static final long C_RUMO = 1912;
	static final long C_ESTADO_DA_CACAMBA = 1913;
	/** Os pares (sal, canal); nenhum se repete com os de outra conta (PontosDeColetaTest). 1914 a 1919 de reserva. */
	public static final long[][] CANAIS = {{SAL_COLETA, C_LIXEIRA}, {SAL_COLETA, C_MODELO}, {SAL_COLETA, C_ESTADO}, {SAL_COLETA, C_FERRUGEM},
			{SAL_COLETA, C_CHEIA}, {SAL_COLETA, C_QUARTO}, {SAL_COLETA, C_AO_LONGO}, {SAL_COLETA, C_COLUNA}, {SAL_COLETA, C_CACAMBA}, {SAL_COLETA, C_ONDE},
			{SAL_COLETA, C_DESLOCA}, {SAL_COLETA, C_ROLA}, {SAL_COLETA, C_RUMO}, {SAL_COLETA, C_ESTADO_DA_CACAMBA}};

	/** As formas da lixeira (o estado do bloco Lixeira, na ordem). */
	public static final int INTEIRA = 0;
	public static final int TORTA = 1;
	public static final int CAIDA = 2;
	public static final int SO_POSTE = 3;
	/** Os estados da caçamba (o bloco Cacamba, na ordem). */
	public static final int CACAMBA_INTEIRA = 0;
	public static final int CACAMBA_GASTA = 1;
	public static final int CACAMBA_TOMBADA = 2;
	public static final int CACAMBA_SEM_TAMPA = 3;

	/** Quantas cidades o cache guarda (o teto: a metrópole tem milhares de lotes). */
	private static final int CIDADES = 48;

	/** A lixeira de casa ou a caçamba do comércio. */
	public enum Tipo {
		LIXEIRA, CACAMBA,
		/**
		 * A CAÇAMBA DE ENTULHO estacionária de aço (a decoração parte 3, a onda 3, a frente 3R, 31/10/2026; LA 4): 3 × 2 blocos na frente do
		 * esqueleto e do muro, na pista junto do meio-fio ou na calçada. O ponto é a célula da parte 0 (a da frente, a da esquerda de quem olha a
		 * frente); as outras pelo celulas(ponto); o modelo é a cor (0 a 4) e o estado o da caçamba (BlocosDaRua3R.CACAMBA_CHEIA a FURADA). O foco
		 * do LixoNasRuas em volta é da decoração (a 3I).
		 */
		ENTULHO
	}

	/** O sal da caçamba de entulho (a 3R; os canais 2450 a 2459). */
	public static final long SAL_DA_CACAMBA_DE_ENTULHO = 0xCAC4_E417_0003_2450L;
	/**
	 * As chances de tentar a caçamba de entulho (⚑ a ficha: 25% dos esqueletos e 8% dos muros, no máximo uma por lado de quarteirão; a
	 * caçamba de 3 × 2 cabe em ~40% das tentativas, o Frente3RTest mede o que fica).
	 */
	public static final double ENTULHO_NO_ESQUELETO = 0.55, ENTULHO_NO_MURO = 0.18;
	/**
	 * A tentativa nos esqueletos com a resposta do dono (01/11/2026: a caçamba de 18% para 20% dos esqueletos; o muro fica como está): o dado
	 * entre ENTULHO_NO_ESQUELETO e esta tenta na 2ª passada (planejar). O Frente3RTest mede o que fica (a faixa de 19 a 22%).
	 */
	public static final double ENTULHO_NO_ESQUELETO_COM_A_RESPOSTA = 0.62;

	static double dadoDoEntulho(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_DA_CACAMBA_DE_ENTULHO ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O passo do eixo x do desenho (a coluna) e o do z (a fileira de trás) para a frente 'rumo' (o desenho olha para o norte; o rumo gira). */
	static int[][] eixos(int rumo) {
		return switch (rumo & 3) {
			case 1 -> new int[][] {{0, 1}, {-1, 0}};
			case 2 -> new int[][] {{-1, 0}, {0, -1}};
			case 3 -> new int[][] {{0, -1}, {1, 0}};
			default -> new int[][] {{1, 0}, {0, 1}};
		};
	}

	/**
	 * As células da caçamba de entulho: {x, z, parte} das 6 (a parte 0 a 2 a fileira da frente, da esquerda para a direita de quem olha a
	 * frente; 3 a 5 a de trás) e, na tombada, as do entulho espalhado na frente ({x, z, -1}).
	 */
	public static List<int[]> celulas(Ponto p) {
		int[][] e = eixos(p.rumo());
		List<int[]> l = new ArrayList<>();
		for (int parte = 0; parte < 6; parte++) {
			int col = parte % 3;
			int fil = parte / 3;
			l.add(new int[] {p.x() + col * e[0][0] + fil * e[1][0], p.z() + col * e[0][1] + fil * e[1][1], parte});
		}
		if (p.tipo() == Tipo.ENTULHO && p.estado() == 3) {
			for (int col = 0; col < 3; col++) {
				l.add(new int[] {p.x() + col * e[0][0] - e[1][0], p.z() + col * e[0][1] - e[1][1], -1});
			}
		}
		return l;
	}

	/**
	 * Um ponto de coleta: o bloco (x, z), o y (o topo da calçada ou da pista pela conta: o y do bloco onde ele fica), o tipo, o modelo (a
	 * lixeira: 0 a suspensa, 1 a de grade, 2 a com tampa; a caçamba: 0, a plástica), o estado (a lixeira: a forma + 4 × (a ferrugem − 1) +
	 * 16 se cheia: forma, ferrugem, cheia; a caçamba: 0 a 3), o rumo (0 norte, 1 leste, 2 sul, 3 oeste: para onde a frente olha) e se fica na
	 * pista (a caçamba encostada no meio-fio ou rolada no meio da rua).
	 */
	public record Ponto(int x, int z, int y, Tipo tipo, int modelo, int estado, int rumo, boolean naPista) {
	}

	/** O plano de uma cidade: os pontos e os mesmos pontos por chunk (a chave do chunk). */
	public record Plano(Povoado cidade, List<Ponto> pontos, Map<Long, List<Ponto>> porChunk) {
	}

	/** O cache por Rodovias (guardado no próprio Rodovias, pelo sitioDaVariacao: o Rodovias não muda). */
	static final class Cache {
		private final Map<Long, Plano> planos = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, Plano> mais) {
				return this.size() > CIDADES;
			}
		};
	}

	private PontosDeColeta() {
	}

	/** A forma da lixeira (INTEIRA a SO_POSTE) guardada no estado do ponto. */
	public static int forma(int estado) {
		return estado & 3;
	}

	/** A ferrugem (1 a 3) da lixeira guardada no estado do ponto. */
	public static int ferrugem(int estado) {
		return 1 + (estado >> 2 & 3);
	}

	/** A lixeira tem a sacola dentro? */
	public static boolean cheia(int estado) {
		return (estado & 16) != 0;
	}

	static int estadoDaLixeira(int forma, int ferrugem, boolean cheia) {
		return forma | (ferrugem - 1) << 2 | (cheia ? 16 : 0);
	}

	/** Os pontos de coleta cujo bloco cai no retângulo (y: o topo da calçada ou da pista pela conta). */
	public static List<Ponto> perto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Ponto> saida = new ArrayList<>();
		for (Povoado c : cidadesPerto(rodovias, x0, z0, x1, z1)) {
			Plano p = plano(rodovias, c);
			for (int cx = x0 >> 4; cx <= x1 >> 4; cx++) {
				for (int cz = z0 >> 4; cz <= z1 >> 4; cz++) {
					for (Ponto q : p.porChunk().getOrDefault(chave(cx, cz), List.of())) {
						if (q.x() >= x0 && q.x() <= x1 && q.z() >= z0 && q.z() <= z1) {
							saida.add(q);
						}
					}
				}
			}
		}
		return saida;
	}

	/** As vilas e as metrópoles cujo círculo (mais 24) encosta no retângulo. */
	static List<Povoado> cidadesPerto(Rodovias rodovias, int x0, int z0, int x1, int z1) {
		List<Povoado> perto = new ArrayList<>();
		for (Povoado no : rodovias.povoados().nosPerto(Math.floorDiv(x0 + x1, 2), Math.floorDiv(z0 + z1, 2), 1)) {
			if (no.tipo() != Povoados.Tipo.VILA && no.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - x1));
			double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - z1));
			if (Math.hypot(dx, dz) <= no.raio() + 24) {
				perto.add(no);
			}
		}
		return perto;
	}

	/** O plano da cidade (vila ou metrópole), feito uma vez e guardado no cache do Rodovias. */
	public static Plano plano(Rodovias rodovias, Povoado cidade) {
		Cache cache = rodovias.sitioDaVariacao(Cache.class, r -> new Cache());
		synchronized (cache.planos) {
			Plano p = cache.planos.get(cidade.semente());
			if (p != null) {
				return p;
			}
		}
		// fora do cadeado: a planta e a sinalização pedem os mapas do Rodovias
		Plano novo = new Planejador(rodovias, cidade).planejar();
		synchronized (cache.planos) {
			Plano antes = cache.planos.putIfAbsent(cidade.semente(), novo);
			return antes != null ? antes : novo;
		}
	}

	static long chave(int cx, int cz) {
		return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
	}

	/** O dado de 0 a 1 do prédio (a semente dele), do k e do canal, com o SAL_COLETA. */
	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL_COLETA ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O rumo (0 norte, 1 leste, 2 sul, 3 oeste) da direção (dx, dz) dos eixos. */
	static int rumo(int dx, int dz) {
		return dx > 0 ? 1 : dx < 0 ? 3 : dz > 0 ? 2 : 0;
	}

	/** A chance da caçamba por tipo de prédio (a ordem do ERE §2.3, calibrada pela medida para 1 a cada 4 a 6 prédios de comércio: o PontosDeColetaTest). */
	static double chanceDaCacamba(Predio.Tipo t) {
		return switch (t) {
			case MERCADO -> 0.90;
			case SHOPPING -> 0.95;
			case FEIRA -> 0.85;
			case OFICINA, HOSPITAL -> 0.65;
			case CONVENIENCIA -> 0.38;
			case ESCOLA -> 0.30;
			case LOJA -> 0.28;
			case BANCO -> 0.18;
			case FARMACIA -> 0.14;
			default -> 0;
		};
	}

	/** É prédio de comércio (o que conta no "1 caçamba a cada 4 a 6 prédios de comércio")? */
	public static boolean comercio(Predio.Tipo t) {
		return chanceDaCacamba(t) > 0;
	}

	// ============================================================================================ o planejador
	/** Faz o plano de uma cidade (uma vez). */
	private static final class Planejador {
		private final Rodovias rodovias;
		private final Povoado cidade;
		private final Desgaste desgaste;
		private final Greide greide;
		private final List<Trecho> ruas;
		private final List<Predio> predios;
		private final QuedaNaMetropole.Plano queda;
		private final Sinalizacao sinal;
		private final Set<Long> pecas = new HashSet<>();
		private final Map<Long, List<Trecho>> viasDoChunk = new HashMap<>();
		private final Map<Long, List<Trecho>> trilhosDoChunk = new HashMap<>();
		private final List<Ponto> pontos = new ArrayList<>();
		private final Set<Long> ladosComCacamba = new HashSet<>();
		/** Os lados de quarteirão com a caçamba de entulho (a 3R: no máximo uma por lado). */
		private final Set<Long> ladosComEntulho = new HashSet<>();

		Planejador(Rodovias rodovias, Povoado cidade) {
			this.rodovias = rodovias;
			this.cidade = cidade;
			this.desgaste = rodovias.desgaste();
			this.greide = rodovias.greide();
			if (cidade.tipo() == Povoados.Tipo.METROPOLE) {
				PlantaDaMetropole pm = rodovias.plantaDaMetropole(cidade);
				this.ruas = pm.ruas();
				this.predios = pm.predios();
				this.queda = pm.queda();
			} else {
				PlantaDaVila pv = rodovias.planta(cidade);
				this.ruas = pv.ruas();
				this.predios = pv.predios();
				this.queda = null;
			}
			this.sinal = rodovias.sinalizacao(cidade);
			for (Sinalizacao.Objeto o : this.sinal.objetos()) {
				for (Sinalizacao.Bloco b : o.blocos()) {
					this.pecas.add(PontosDeColeta.chave(b.x(), b.z()));
				}
			}
		}

		Plano planejar() {
			boolean metropole = this.cidade.tipo() == Povoados.Tipo.METROPOLE;
			// as LIXEIRAS: os lotes de cada lado de rua na ordem da estação (o meio da fachada); nunca 4 lixeiras seguidas (o teto do plano:
			// nenhuma rua de 6 casas ou mais com todas); o lote que não é casa, a casa sem lixeira e a que não coube quebram a fila
			Map<Long, List<Object[]>> porLado = new java.util.TreeMap<>();
			for (Predio p : this.predios) {
				Object[] r = this.ruaDaFachada(p);
				if (r == null) {
					continue;
				}
				Trecho t = (Trecho) r[0];
				Posicao pos = (Posicao) r[1];
				porLado.computeIfAbsent(t.semente() * 2 + (pos.lado() >= 0 ? 1 : 0), k -> new ArrayList<>()).add(new Object[] {p, pos.estacao()});
			}
			for (List<Object[]> lado : porLado.values()) {
				lado.sort((a, b) -> Double.compare((Double) a[1], (Double) b[1]));
				int seguidas = 0;
				for (Object[] o : lado) {
					Predio p = (Predio) o[0];
					double chance = switch (p.tipo()) {
						case CASA, SOBRADO -> metropole ? CHANCE_LIXEIRA_METROPOLE : CHANCE_LIXEIRA_VILA;
						case MURO -> CHANCE_LIXEIRA_MURO;
						default -> 0;
					};
					boolean posta = chance > 0 && seguidas < 3 && dado(p.semente(), 0, C_LIXEIRA) < chance && this.lixeira(p, p.tipo() == Predio.Tipo.MURO);
					seguidas = posta ? seguidas + 1 : 0;
				}
			}
			// as CAÇAMBAS do comércio, na ordem da planta
			for (Predio p : this.predios) {
				double c = chanceDaCacamba(p.tipo());
				if (c > 0 && dado(p.semente(), 0, C_CACAMBA) < c) {
					this.cacamba(p);
				}
			}
			// a CAÇAMBA DE ENTULHO (a 3R, 31/10/2026): na frente do esqueleto e do muro, com o sal próprio, depois de todos os pontos de antes
			// (eles ficam os de antes; ela foge deles)
			if (RegraDa3R.ativa()) {
				for (Predio p : this.predios) {
					double c = p.tipo() == Predio.Tipo.ESQUELETO ? ENTULHO_NO_ESQUELETO : p.tipo() == Predio.Tipo.MURO ? ENTULHO_NO_MURO : 0;
					if (c > 0 && dadoDoEntulho(p.semente(), 0, 2450) < c) {
						this.entulho(p);
					}
				}
				// a resposta do dono (01/11/2026): a caçamba sobe de 18% para ~20% dos esqueletos. As novas numa 2ª passada, só nos esqueletos
				// do dado entre a tentativa de antes e a de agora, depois de todas as de antes: as de antes ficam onde estavam (o muro também),
				// e a nova só entra no lado de quarteirão sem caçamba e nas células livres (RegraDasRespostas)
				if (RegraDasRespostas.ativa()) {
					for (Predio p : this.predios) {
						double u = p.tipo() == Predio.Tipo.ESQUELETO ? dadoDoEntulho(p.semente(), 0, 2450) : 1;
						if (u >= ENTULHO_NO_ESQUELETO && u < ENTULHO_NO_ESQUELETO_COM_A_RESPOSTA) {
							this.entulho(p);
						}
					}
				}
			}
			Map<Long, List<Ponto>> porChunk = new HashMap<>();
			for (Ponto q : this.pontos) {
				porChunk.computeIfAbsent(chave(q.x() >> 4, q.z() >> 4), k -> new ArrayList<>()).add(q);
			}
			return new Plano(this.cidade, List.copyOf(this.pontos), porChunk);
		}

		/** A rua da fachada (a paralela mais perto do meio dela) e a posição do meio da fachada nela, ou null. */
		private Object[] ruaDaFachada(Predio p) {
			int[] f = fachada(p);
			Trecho rua = null;
			Posicao pos = null;
			for (Trecho t : this.ruas) {
				if (!t.rua()) {
					continue;
				}
				Posicao q = Povoados.posicao(t, f[0] + 0.5, f[1] + 0.5);
				boolean paralela = t.a().x() == t.b().x() ? f[2] != 0 : f[3] != 0;
				if (q == null || !paralela || Math.abs(q.lado()) > t.via().borda + 3 || q.estacao() <= 0 || q.estacao() >= t.comprimento()) {
					continue;
				}
				if (pos == null || Math.abs(q.lado()) < Math.abs(pos.lado())) {
					rua = t;
					pos = q;
				}
			}
			return rua == null ? null : new Object[] {rua, pos, f};
		}

		/** O ponto (x, z) do meio da fachada, logo fora do lote, e a normal para fora {x, z, nx, nz} (a conta do bicicletário). */
		private static int[] fachada(Predio p) {
			int cx = (p.x0() + p.x1()) / 2;
			int cz = (p.z0() + p.z1()) / 2;
			return switch (p.frente()) {
				case NORTE -> new int[] {cx, p.z0() - 1, 0, -1};
				case SUL -> new int[] {cx, p.z1() + 1, 0, 1};
				case LESTE -> new int[] {p.x1() + 1, cz, 1, 0};
				case OESTE -> new int[] {p.x0() - 1, cz, -1, 0};
			};
		}

		private List<Trecho> vias(int x, int z) {
			long k = chave(x >> 4, z >> 4);
			List<Trecho> v = this.viasDoChunk.get(k);
			if (v == null) {
				int x0 = x & ~15;
				int z0 = z & ~15;
				v = new ArrayList<>();
				List<Trecho> trilhos = new ArrayList<>();
				for (Trecho t : this.rodovias.trechosPerto(x0, z0, x0 + 15, z0 + 15)) {
					(t.ferrovia() ? trilhos : v).add(t);
				}
				this.viasDoChunk.put(k, v);
				this.trilhosDoChunk.put(k, trilhos);
			}
			return v;
		}

		/** O que a Estrada faz da coluna (a mesma lista de trechos do chunk dela), ou null perto do trilho. */
		private Leito leito(int x, int z) {
			List<Trecho> v = this.vias(x, z);
			List<Trecho> trilhos = this.trilhosDoChunk.get(chave(x >> 4, z >> 4));
			if (!trilhos.isEmpty() && Leito.em(trilhos, x, z) != null) {
				return null;
			}
			return Leito.em(v, x, z);
		}

		/**
		 * As colunas da rua 't' na linha que sai da fachada em (fx, fz) pela normal (nx, nz): a calçada (de dentro para o meio-fio) e as da
		 * pista depois dela, até 'pista' colunas; cada uma {x, z, 0 calçada / 1 pista}.
		 */
		private List<int[]> linha(Trecho t, int fx, int fz, int nx, int nz, int pista) {
			List<int[]> l = new ArrayList<>();
			int naPista = 0;
			for (int k = 0; k <= 12; k++) {
				int x = fx + nx * k;
				int z = fz + nz * k;
				Leito le = this.leito(x, z);
				if (le == null || le.rua().semente() != t.semente()) {
					if (!l.isEmpty()) {
						break;
					}
					continue;
				}
				if (le.faixa() == Leito.Faixa.CALCADA && naPista == 0) {
					l.add(new int[] {x, z, 0});
				} else if (le.faixa() == Leito.Faixa.PISTA && !l.isEmpty()) {
					if (naPista >= pista) {
						break;
					}
					l.add(new int[] {x, z, 1});
					naPista++;
				} else if (!l.isEmpty()) {
					break;
				}
			}
			return l;
		}

		/** O lugar está livre: longe das peças do mobiliário (a 1), dos postes de luz (a 2), dos pontos de ônibus e de outro ponto (a 3). */
		private boolean livre(Trecho t, int x, int z, boolean naPista) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					if (this.pecas.contains(chave(x + dx, z + dz))) {
						return false;
					}
				}
			}
			for (Ponto o : this.pontos) {
				if (Math.max(Math.abs(o.x() - x), Math.abs(o.z() - z)) < 3) {
					return false;
				}
			}
			Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
			if (q == null) {
				return false;
			}
			int lado = q.lado() >= 0 ? 1 : -1;
			if (PostesDeLuz.perto(t, this.desgaste, q.estacao(), lado, 2.5) || this.posteCaido(t, q.estacao(), lado)) {
				return false;
			}
			for (Sinalizacao.Ponto pt : this.sinal.pontosDeOnibus(t)) {
				if (pt.lado() == lado && q.estacao() >= pt.estacao() - 3 && q.estacao() <= pt.estacao() + pt.comprimento() + 2) {
					return false;
				}
			}
			if (naPista) {
				for (double[] r : this.sinal.reservas(t)) {
					if (q.estacao() >= r[0] - 2 && q.estacao() <= r[1] + 2 && q.lado() >= r[2] - 1 && q.lado() <= r[3] + 1) {
						return false;
					}
				}
				for (double[] r : this.rodovias.reservasDosBloqueios(t)) {
					if (q.estacao() >= r[0] - 2 && q.estacao() <= r[1] + 2) {
						return false;
					}
				}
			}
			if (this.queda != null) {
				QuedaNaMetropole.Zona zona = this.queda.zona(x, z);
				if (zona == QuedaNaMetropole.Zona.NUCLEO || zona == QuedaNaMetropole.Zona.MONTE) {
					return false;
				}
			}
			return true;
		}

		/** O poste de luz do lado que cai (a sorte do canal 31 entre 0,6 e 0,8) deita ao longo da rua nas 4 estações depois do pé (a conta da Sinalizacao). */
		private boolean posteCaido(Trecho t, double s, int lado) {
			double espaco = PostesDeLuz.espaco(t);
			double pontas = PostesDeLuz.pontas(t);
			for (long k = (long) Math.floor((s - 6) / espaco) - 1; k <= (long) Math.ceil((s + 2) / espaco); k++) {
				double sk = k * espaco + espaco / 2;
				int ladoK = (k & 1) == 0 ? 1 : -1;
				if (ladoK != lado || s < sk - 1 || s > sk + 5 || sk < pontas || sk > t.comprimento() - pontas || this.desgaste.destruido(t, sk)) {
					continue;
				}
				double sorte = this.desgaste.dado(t.semente(), k, 31);
				if (sorte >= 0.6 && sorte < 0.8) {
					return true;
				}
			}
			return false;
		}

		/** O y do bloco na calçada (o topo pela conta; na laje de meio bloco, o bloco de cima dela: a sapata) ou na pista (Integer.MIN_VALUE no meio bloco). */
		private int y(Trecho t, int x, int z, boolean naPista) {
			Posicao q = Povoados.posicao(t, x + 0.5, z + 0.5);
			double altura = this.greide.altura(t, Math.max(0, Math.min(t.comprimento(), q.estacao())));
			if (naPista) {
				int h = (int) Math.floor(altura);
				return altura - h >= 0.5 ? Integer.MIN_VALUE : h + 1;
			}
			return (int) Math.ceil(Leito.topoDaCalcada(this.desgaste, x, z, altura) - 1e-9);
		}

		/** A lixeira do lote (a casa, o sobrado ou o muro da casa derrubada); diz se coube. */
		private boolean lixeira(Predio p, boolean doMuro) {
			Object[] achada = this.ruaDaFachada(p);
			if (achada == null) {
				return false;
			}
			Trecho t = (Trecho) achada[0];
			int[] f = (int[]) achada[2];
			long s = p.semente();
			boolean emX = f[2] == 0;
			int lo = emX ? p.x0() : p.z0();
			int largura = (emX ? p.x1() - p.x0() : p.z1() - p.z0()) + 1;
			int quarto = Math.max(1, largura / 4);
			if (largura < 5) {
				return false;
			}
			boolean doMenor = dado(s, 0, C_QUARTO) < 0.5;
			int ao = 1 + (int) (dado(s, 0, C_AO_LONGO) * quarto);
			ao = Math.min(ao, quarto);
			int a = doMenor ? ao : largura - 1 - ao;
			int fx = emX ? lo + a : f[0];
			int fz = emX ? f[1] : lo + a;
			List<int[]> l = this.linha(t, fx, fz, f[2], f[3], 0);
			if (l.isEmpty()) {
				return false;
			}
			boolean meioFio = dado(s, 0, C_COLUNA) < 0.55;
			int[] c = meioFio ? l.get(l.size() - 1) : l.get(0);
			if (!this.livre(t, c[0], c[1], false)) {
				return false;
			}
			int y = this.y(t, c[0], c[1], false);
			double ue = dado(s, 0, C_ESTADO);
			int forma;
			if (doMuro) {
				forma = CAIDA;
			} else if (ue < 0.55) {
				forma = INTEIRA;
			} else if (ue < 0.70) {
				forma = TORTA;
			} else if (ue < 0.82) {
				forma = CAIDA;
			} else if (ue < 0.94) {
				forma = SO_POSTE;
			} else {
				return false;
			}
			if (this.queda != null && this.queda.zona(c[0], c[1]) != QuedaNaMetropole.Zona.FORA && forma == INTEIRA) {
				forma = CAIDA;
			}
			double uf = dado(s, 0, C_FERRUGEM);
			int ferrugem = doMuro ? (uf < 0.5 ? 2 : 3) : uf < 0.35 ? 1 : uf < 0.75 ? 2 : 3;
			boolean cheia = forma != SO_POSTE && dado(s, 0, C_CHEIA) < 0.35;
			double um = dado(s, 0, C_MODELO);
			int modelo = um < 0.45 ? 0 : um < 0.80 ? 1 : 2;
			this.pontos.add(new Ponto(c[0], c[1], y, Tipo.LIXEIRA, modelo, estadoDaLixeira(forma, ferrugem, cheia), rumo(f[2], f[3]), false));
			return true;
		}

		/**
		 * A caçamba de entulho do esqueleto ou do muro (a 3R): 3 ao longo da rua (perto do meio da frente) e 2 de fundo, na pista junto do meio-fio
		 * (60%) ou na calçada; as 6 células na faixa certa, livres, no mesmo y; a frente para o meio da rua. A cor (amarela 35, laranja 25, azul
		 * 20, verde 15, vermelha 5) e o estado (cheia 32, pela metade 26, vazia 16, tombada 12, só na pista, furada 14).
		 */
		private void entulho(Predio p) {
			Object[] achada = this.ruaDaFachada(p);
			if (achada == null) {
				return;
			}
			Trecho t = (Trecho) achada[0];
			Posicao pos = (Posicao) achada[1];
			int[] f = (int[]) achada[2];
			long lado = t.semente() * 2 + (pos.lado() >= 0 ? 1 : 0);
			if (this.ladosComEntulho.contains(lado)) {
				return;
			}
			long s = p.semente();
			boolean naPista = dadoDoEntulho(s, 1, 2451) < 0.6;
			boolean emX = f[2] == 0;
			int meio = (emX ? f[0] : f[1]) + (int) (dadoDoEntulho(s, 2, 2451) * 5) - 2;
			int lo = emX ? p.x0() : p.z0();
			int hi = emX ? p.x1() : p.z1();
			if (meio - 1 < lo || meio + 1 > hi) {
				return;
			}
			// as 3 linhas que saem da fachada: as 2 células da calçada ou as 2 primeiras da pista de cada uma (de dentro para fora)
			List<int[]> perto = new ArrayList<>();
			List<int[]> longe = new ArrayList<>();
			for (int d = -1; d <= 1; d++) {
				int fx = emX ? meio + d : f[0];
				int fz = emX ? f[1] : meio + d;
				List<int[]> l = this.linha(t, fx, fz, f[2], f[3], 2);
				List<int[]> daqui = new ArrayList<>();
				for (int[] k : l) {
					if (k[2] == (naPista ? 1 : 0)) {
						daqui.add(k);
					}
				}
				if (daqui.size() < 2) {
					return;
				}
				perto.add(daqui.get(daqui.size() - 2));
				longe.add(daqui.get(daqui.size() - 1));
				if (naPista) {
					perto.set(perto.size() - 1, daqui.get(0));
					longe.set(longe.size() - 1, daqui.get(1));
				}
			}
			int y = Integer.MIN_VALUE;
			for (List<int[]> fileira : List.of(perto, longe)) {
				for (int[] k : fileira) {
					if (!this.livre(t, k[0], k[1], naPista)) {
						return;
					}
					int yk = this.y(t, k[0], k[1], naPista);
					if (yk == Integer.MIN_VALUE || y != Integer.MIN_VALUE && yk != y) {
						return;
					}
					y = yk;
				}
			}
			// a frente para o meio da rua (o rumo da normal da fachada); a parte 0 é a da fileira de fora, na ponta do eixo x do desenho
			int rumo = rumo(f[2], f[3]);
			int[][] e = eixos(rumo);
			int[] ancora = null;
			int melhor = Integer.MAX_VALUE;
			for (int[] k : longe) {
				int proj = k[0] * e[0][0] + k[1] * e[0][1];
				if (proj < melhor) {
					melhor = proj;
					ancora = k;
				}
			}
			double uc = dadoDoEntulho(s, 3, 2452);
			int cor = uc < 0.35 ? 0 : uc < 0.60 ? 1 : uc < 0.80 ? 2 : uc < 0.95 ? 3 : 4;
			double ue = dadoDoEntulho(s, 4, 2453);
			int estado = ue < 0.32 ? 0 : ue < 0.58 ? 1 : ue < 0.74 ? 2 : ue < 0.86 && naPista ? 3 : 4;
			Ponto ponto = new Ponto(ancora[0], ancora[1], y, Tipo.ENTULHO, cor, estado, rumo, naPista);
			// as células de verdade (pelo desenho girado) têm de ser as 6 conferidas; na tombada, o entulho espalhado na pista e livre
			Set<Long> conferidas = new HashSet<>();
			for (List<int[]> fileira : List.of(perto, longe)) {
				for (int[] k : fileira) {
					conferidas.add(chave(k[0], k[1]));
				}
			}
			for (int[] c : celulas(ponto)) {
				if (c[2] >= 0 && !conferidas.contains(chave(c[0], c[1]))) {
					return;
				}
				if (c[2] < 0) {
					Leito le = this.leito(c[0], c[1]);
					if (le == null || le.rua().semente() != t.semente() || le.faixa() != Leito.Faixa.PISTA) {
						ponto = new Ponto(ancora[0], ancora[1], y, Tipo.ENTULHO, cor, 4, rumo, naPista);
						break;
					}
				}
			}
			this.pontos.add(ponto);
			this.ladosComEntulho.add(lado);
		}

		/** A caçamba do prédio de comércio: ao lado da entrada, na calçada, na pista encostada ou rolada no meio da rua. */
		private void cacamba(Predio p) {
			Object[] achada = this.ruaDaFachada(p);
			if (achada == null) {
				return;
			}
			Trecho t = (Trecho) achada[0];
			Posicao pos = (Posicao) achada[1];
			int[] f = (int[]) achada[2];
			long lado = t.semente() * 2 + (pos.lado() >= 0 ? 1 : 0);
			if (this.ladosComCacamba.contains(lado)) {
				return;
			}
			long s = p.semente();
			boolean emX = f[2] == 0;
			int meio = emX ? f[0] : f[1];
			int lo = emX ? p.x0() : p.z0();
			int hi = emX ? p.x1() : p.z1();
			int desvio = 3 + (int) (dado(s, 0, C_DESLOCA) * 3);
			int a = dado(s, 1, C_DESLOCA) < 0.5 ? meio - desvio : meio + desvio;
			if (a < lo + 1 || a > hi - 1) {
				a = meio + (a < lo + 1 ? desvio : -desvio);
				if (a < lo + 1 || a > hi - 1) {
					return;
				}
			}
			int fx = emX ? a : f[0];
			int fz = emX ? f[1] : a;
			double uo = dado(s, 0, C_ONDE);
			int onde = uo < 0.50 ? 0 : uo < 0.85 ? 1 : 2;
			int rola = onde == 2 ? 1 + (int) (dado(s, 0, C_ROLA) * 4) : 0;
			List<int[]> l = this.linha(t, fx, fz, f[2], f[3], onde == 0 ? 0 : 1 + rola);
			int[] c = null;
			if (onde == 0) {
				int[] mf = null;
				for (int[] k : l) {
					if (k[2] == 0) {
						mf = k;
					}
				}
				c = mf;
			} else {
				int naPista = 0;
				for (int[] k : l) {
					if (k[2] == 1 && ++naPista == (onde == 1 ? 1 : 1 + rola)) {
						c = k;
					}
				}
				if (c == null && onde == 2) {
					// a pista acabou antes (a rua estreita): fica encostada
					for (int[] k : l) {
						if (k[2] == 1) {
							c = k;
							break;
						}
					}
					onde = 1;
				}
			}
			if (c == null) {
				return;
			}
			boolean naPista = onde > 0;
			if (!this.livre(t, c[0], c[1], naPista)) {
				return;
			}
			int y = this.y(t, c[0], c[1], naPista);
			if (y == Integer.MIN_VALUE) {
				return;
			}
			double ue = dado(s, 0, C_ESTADO_DA_CACAMBA);
			int estado;
			if (onde == 2) {
				estado = ue < 0.5 ? CACAMBA_TOMBADA : ue < 0.85 ? CACAMBA_GASTA : CACAMBA_SEM_TAMPA;
			} else if (onde == 1) {
				estado = ue < 0.30 ? CACAMBA_INTEIRA : ue < 0.75 ? CACAMBA_GASTA : ue < 0.95 ? CACAMBA_TOMBADA : CACAMBA_SEM_TAMPA;
			} else {
				estado = ue < 0.30 ? CACAMBA_INTEIRA : ue < 0.95 ? CACAMBA_GASTA : CACAMBA_SEM_TAMPA;
			}
			int rumo = onde == 2 ? (int) (dado(s, 0, C_RUMO) * 4) : onde == 1 ? rumo(-f[2], -f[3]) : rumo(f[2], f[3]);
			this.pontos.add(new Ponto(c[0], c[1], y, Tipo.CACAMBA, 0, estado, rumo, naPista));
			this.ladosComCacamba.add(lado);
		}
	}
}
