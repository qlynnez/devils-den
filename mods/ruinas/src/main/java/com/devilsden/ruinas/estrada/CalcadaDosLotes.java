package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.bloco.CalcadaDoLote;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDaVila;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.RegraDa2R;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A CALÇADA DE CADA LOTE (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026; a calcada_de_cada_lote, RU 34 ◆; ⚑ os números são proposta
 * do agente): "no Brasil cada dono calça o pedaço da frente do seu lote, e a calçada vira retalho". Conta pura, feita uma vez por cidade (vila
 * ou metrópole) e guardada no Rodovias (o sitioDaVariacao, como o PontosDeColeta, com teto): para cada lado de cada rua, os pedaços da calçada
 * na frente de cada lote (a projeção do lote na rua da fachada, a mesma leitura do PontosDeColeta) e o material que o dono dele escolheu. A
 * Estrada pergunta, coluna a coluna, o material do bloco de CIMA da calçada (a laje, ou a calçada inteira no meio bloco): o bloco de baixo, a
 * altura e a forma (o cubo ou a laje de baixo) são os de antes, e quem pousa na calçada (o lixo, os miúdos, as peças da rua, os carros na
 * calçada) assenta como antes. Fora da frente de um lote (as esquinas, os vãos), a calçada de hoje (o cimentado).
 * <ul>
 * <li>os materiais (o peso de cada um, variando ±30% de cidade para cidade): o cimentado de hoje 40, o ladrilho hidráulico 15 (os 4 desenhos e
 * as 3 cores), a lajota 12, o concreto com as juntas 10, a terra 10 (o dobro da 0,75 do raio para fora, e no muro, a casa derrubada), a pedra
 * portuguesa 8 (o dobro até 0,35 do raio; as ondas ou a geométrica) e o caco 5;</li>
 * <li>o desgaste de cada bloco (a posição): inteiro, as peças faltando, rachado, remendado de cimento; mais no lote mais destruído;</li>
 * <li>a PRAÇA da vila em 30% das vilas e os CANTOS DA ROTATÓRIA em 30% das metrópoles, na pedra portuguesa (o mesmo desenho na cidade).</li>
 * </ul>
 * Fica de fora o degrau entre os lotes (meio bloco ou 2 px): a altura da calçada é lida pela conta por todos os que pousam nela (a Sinalizacao,
 * o LixoNasRuas, o NaCalcada); mudá-la por lote pediria mudar todos eles juntos. A regra de antes (RegraDa2R) devolve o cimentado em toda
 * parte: a calçada de antes, bloco a bloco.
 */
public final class CalcadaDosLotes {
	/** O sal da calçada dos lotes (os canais 2270 a 2275). */
	public static final long SAL = 0xCA1C_ADA0_0002_2270L;
	static final int C_MATERIAL = 2270, C_DESENHO = 2271, C_DESGASTE = 2272, C_CIDADE = 2273, C_PRACA = 2274, C_ROTATORIA = 2275;
	/** O cimentado de hoje (a calçada de um material só). */
	public static final int CIMENTADO = -1;
	/** Os materiais (o CalcadaDoLote.MATERIAL): o ladrilho de 0 a 11 (o desenho × 3 + a cor), a pedra das ondas, a geométrica, a lajota, o caco, o concreto e as 4 terras. */
	public static final int PEDRA_ONDAS = 12, PEDRA_GEOMETRICA = 13, LAJOTA = 14, CACO = 15, CONCRETO = 16, TERRA = 17;
	/** Os pesos de antes da variação de cada cidade: o cimentado, o ladrilho, a lajota, o concreto, a terra, a pedra portuguesa, o caco. ⚑ */
	static final double[] PESOS = {40, 15, 12, 10, 10, 8, 5};
	/** Quantas cidades o cache guarda. */
	private static final int CIDADES = 48;

	/** Um pedaço da calçada de um lado de rua: de, até (as estações) e o lote (o material, a semente e o quanto o prédio sobrou). */
	record Pedaco(double de, double ate, int material, long semente, double estado) {
	}

	private final Map<Long, List<Pedaco>> porLado;
	/** A cidade: o centro, o raio e se é metrópole (a pedra na praça e na rotatória). */
	private final Povoado cidade;

	private CalcadaDosLotes(Povoado cidade, Map<Long, List<Pedaco>> porLado) {
		this.cidade = cidade;
		this.porLado = porLado;
	}

	static final class Cache {
		private final Map<Long, CalcadaDosLotes> planos = new LinkedHashMap<>(64, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, CalcadaDosLotes> mais) {
				return this.size() > CIDADES;
			}
		};
	}

	/** O dado de 0 a 1 da calçada (a semente, o k e o canal, com o sal próprio). */
	static double dado(long semente, long k, long canal) {
		long h = Povoados.mistura(semente ^ SAL ^ Povoados.mistura(k * 0x9E3779B97F4A7C15L ^ canal * 0xC2B2AE3D27D4EB4FL));
		return (h >>> 11) * 0x1.0p-53;
	}

	/** A calçada da cidade (vila ou metrópole), feita uma vez e guardada. */
	public static CalcadaDosLotes da(Rodovias rodovias, Povoado cidade) {
		Cache cache = rodovias.sitioDaVariacao(Cache.class, r -> new Cache());
		synchronized (cache.planos) {
			CalcadaDosLotes c = cache.planos.get(cidade.semente());
			if (c != null) {
				return c;
			}
		}
		List<Trecho> ruas;
		List<Predio> predios;
		if (cidade.tipo() == Povoados.Tipo.METROPOLE) {
			PlantaDaMetropole pm = rodovias.plantaDaMetropole(cidade);
			ruas = pm.ruas();
			predios = pm.predios();
		} else {
			PlantaDaVila pv = rodovias.planta(cidade);
			ruas = pv.ruas();
			predios = pv.predios();
		}
		CalcadaDosLotes novo = planejar(cidade, ruas, predios);
		synchronized (cache.planos) {
			CalcadaDosLotes antes = cache.planos.putIfAbsent(cidade.semente(), novo);
			return antes != null ? antes : novo;
		}
	}

	/** A calçada das cidades cujo círculo (mais 24) encosta no chunk de canto (x0, z0): a lista (vazia longe delas e na regra de antes). */
	public static List<CalcadaDosLotes> perto(Rodovias rodovias, int x0, int z0) {
		List<CalcadaDosLotes> l = new ArrayList<>(1);
		if (!RegraDa2R.ativa()) {
			return l;
		}
		for (Povoado no : rodovias.povoados().nosPerto(x0 + 8, z0 + 8, 1)) {
			if (no.tipo() != Povoados.Tipo.VILA && no.tipo() != Povoados.Tipo.METROPOLE) {
				continue;
			}
			double dx = Math.max(0, Math.max(x0 - no.x(), no.x() - (x0 + 15)));
			double dz = Math.max(0, Math.max(z0 - no.z(), no.z() - (z0 + 15)));
			if (Math.hypot(dx, dz) <= no.raio() + 24) {
				l.add(da(rodovias, no));
			}
		}
		return l;
	}

	/** O plano: cada prédio na rua da fachada (a paralela mais perto do meio dela), o pedaço da projeção do lote nela e o material. */
	static CalcadaDosLotes planejar(Povoado cidade, List<Trecho> ruas, List<Predio> predios) {
		double[] pesos = new double[PESOS.length];
		for (int i = 0; i < pesos.length; i++) {
			pesos[i] = PESOS[i] * (0.7 + 0.6 * dado(cidade.semente(), i, C_CIDADE));
		}
		double[][] caixas = new double[ruas.size()][];
		for (int i = 0; i < ruas.size(); i++) {
			Trecho t = ruas.get(i);
			double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (int k = 0; k < t.xs().length; k++) {
				c[0] = Math.min(c[0], t.xs()[k]);
				c[1] = Math.min(c[1], t.zs()[k]);
				c[2] = Math.max(c[2], t.xs()[k]);
				c[3] = Math.max(c[3], t.zs()[k]);
			}
			caixas[i] = c;
		}
		Map<Long, List<Pedaco>> porLado = new HashMap<>();
		for (Predio p : predios) {
			if (p.tipo() == Predio.Tipo.PRACA || p.tipo() == Predio.Tipo.ROTATORIA) {
				continue;
			}
			int[] f = fachada(p);
			Trecho rua = null;
			Posicao pos = null;
			for (int i = 0; i < ruas.size(); i++) {
				Trecho t = ruas.get(i);
				double[] c = caixas[i];
				double folga = t.via().borda + 4;
				if (!t.rua() || f[0] < c[0] - folga || f[0] > c[2] + folga || f[1] < c[1] - folga || f[1] > c[3] + folga) {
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
			if (rua == null) {
				continue;
			}
			// a projeção do lote na rua: as estações da beira do lote ao longo dela
			int ux = Integer.signum(rua.b().x() - rua.a().x());
			int uz = Integer.signum(rua.b().z() - rua.a().z());
			double s0 = ux != 0 ? (ux > 0 ? p.x0() - rua.a().x() : rua.a().x() - p.x1()) : (uz > 0 ? p.z0() - rua.a().z() : rua.a().z() - p.z1());
			double s1 = s0 + (ux != 0 ? p.x1() - p.x0() + 1 : p.z1() - p.z0() + 1);
			double distancia = Math.hypot(p.x0() - cidade.x(), p.z0() - cidade.z()) / Math.max(1, cidade.raio());
			int material = sortear(p, pesos, distancia);
			porLado.computeIfAbsent(rua.semente() * 2 + (pos.lado() >= 0 ? 1 : 0), k -> new ArrayList<>())
					.add(new Pedaco(s0, s1, material, p.semente(), p.estado()));
		}
		for (List<Pedaco> l : porLado.values()) {
			l.sort((a, b) -> Double.compare(a.de(), b.de()));
		}
		return new CalcadaDosLotes(cidade, porLado);
	}

	/** O material do lote: pelos pesos da cidade, a terra mais na borda e no muro, a pedra mais no centro, o ladrilho e o concreto mais no comércio. */
	static int sortear(Predio p, double[] pesos, double distancia) {
		double[] w = pesos.clone();
		if (distancia > 0.75 || p.tipo() == Predio.Tipo.MURO) {
			w[4] *= 2;
		}
		if (distancia < 0.35) {
			w[5] *= 2;
		}
		if (p.tipo().estabelecimento()) {
			w[1] *= 1.5;
			w[3] *= 1.5;
			w[4] *= 0.3;
		}
		double total = 0;
		for (double x : w) {
			total += x;
		}
		double u = dado(p.semente(), 0, C_MATERIAL) * total;
		int i = 0;
		while (i < w.length - 1 && u >= w[i]) {
			u -= w[i];
			i++;
		}
		double d = dado(p.semente(), 1, C_DESENHO);
		return switch (i) {
			case 0 -> CIMENTADO;
			case 1 -> (int) (d * 4) * 3 + (int) (dado(p.semente(), 2, C_DESENHO) * 3);
			case 2 -> LAJOTA;
			case 3 -> CONCRETO;
			case 4 -> TERRA;
			case 5 -> d < 0.6 ? PEDRA_ONDAS : PEDRA_GEOMETRICA;
			default -> CACO;
		};
	}

	/** O ponto (x, z) do meio da fachada, logo fora do lote, e a normal para fora {x, z, nx, nz} (a conta do PontosDeColeta). */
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

	/**
	 * O material e o desgaste da calçada na coluna (x, z) do trecho t, na estação e no lado dados: {material, desgaste}, ou null (o cimentado
	 * de hoje: fora da frente de um lote, ou o lote que ficou com ele). A terra pega o chão do bioma ('chao': 0 a areia, 1 o cascalho, 2 a
	 * lama, 3 a terra grossa).
	 */
	public int[] material(Trecho t, double estacao, double lado, int x, int z, int chao) {
		List<Pedaco> l = this.porLado.get(t.semente() * 2 + (lado >= 0 ? 1 : 0));
		if (l == null) {
			return null;
		}
		for (Pedaco p : l) {
			if (estacao >= p.de() && estacao < p.ate()) {
				if (p.material() == CIMENTADO) {
					return null;
				}
				int m = p.material() == TERRA ? TERRA + Math.max(0, Math.min(3, chao)) : p.material();
				return new int[] {m, desgaste(p.semente(), p.estado(), x, z)};
			}
		}
		return null;
	}

	/** O desgaste do bloco (x, z) do lote: inteiro, as peças faltando, rachado, remendado; mais no prédio mais destruído. */
	static int desgaste(long semente, double estado, int x, int z) {
		double u = dado(semente ^ ((long) x * 0x632BE59BD9B4E019L + z), 3, C_DESGASTE);
		double inteiro = 0.35 + 0.35 * Math.max(0, Math.min(1, estado));
		return u < inteiro ? 0 : u < inteiro + (1 - inteiro) * 0.4 ? 1 : u < inteiro + (1 - inteiro) * 0.75 ? 2 : 3;
	}

	/** O desgaste do bloco (x, z) da praça ou do canto da rotatória (o estado do meio): a mesma conta do lote. */
	public static int desgastePorPosicao(long semente, int x, int z) {
		return desgaste(semente, 0.5, x, z);
	}

	/** A cidade desta calçada. */
	public Povoado cidade() {
		return this.cidade;
	}

	/** Quantos pedaços (lotes com a frente numa rua) e quantos de cada material (o CIMENTADO em −1): para o teste e o /dd. */
	public Map<Integer, Integer> contagem() {
		Map<Integer, Integer> n = new java.util.TreeMap<>();
		for (List<Pedaco> l : this.porLado.values()) {
			for (Pedaco p : l) {
				n.merge(p.material(), 1, Integer::sum);
			}
		}
		return n;
	}

	/** Os pedaços de um lado de rua (a estação de, até e o material), na ordem: para o teste e o /dd. */
	public List<double[]> pedacos(Trecho t, int lado) {
		List<double[]> l = new ArrayList<>();
		for (Pedaco p : this.porLado.getOrDefault(t.semente() * 2 + (lado >= 0 ? 1 : 0), List.of())) {
			l.add(new double[] {p.de(), p.ate(), p.material()});
		}
		return l;
	}

	// ------------------------------------------------------------------------------------- a praça e a rotatória
	/** A praça desta vila é de pedra portuguesa (30% das vilas)? E qual: as ondas (60%) ou a geométrica. −1: não. */
	public static int pedraDaPraca(long sementeDaPraca) {
		if (!RegraDa2R.ativa() || dado(sementeDaPraca, 0, C_PRACA) >= 0.30) {
			return -1;
		}
		return dado(sementeDaPraca, 1, C_PRACA) < 0.6 ? PEDRA_ONDAS : PEDRA_GEOMETRICA;
	}

	/** Os cantos da rotatória desta metrópole são de pedra portuguesa (30%)? E qual. −1: não. */
	public static int pedraDaRotatoria(long sementeDaRotatoria) {
		if (!RegraDa2R.ativa() || dado(sementeDaRotatoria, 0, C_ROTATORIA) >= 0.30) {
			return -1;
		}
		return dado(sementeDaRotatoria, 1, C_ROTATORIA) < 0.6 ? PEDRA_ONDAS : PEDRA_GEOMETRICA;
	}

	/**
	 * O bloco da calçada do lote no lugar do de hoje (o cubo inteiro ou a laje de baixo, a mesma forma): 'antes' é o da calçada de hoje
	 * (BlocosRuinas.CALCADA ou LAJE_DE_CALCADA, na forma que a obra pôs), o material e o desgaste.
	 */
	public static BlockState bloco(BlockState antes, int material, int desgaste) {
		if (antes.getBlock() instanceof SlabBlock) {
			return BlocosDaRua2R.LAJE_DA_CALCADA_DO_LOTE.defaultBlockState().setValue(SlabBlock.TYPE, antes.getValue(SlabBlock.TYPE))
					.setValue(CalcadaDoLote.MATERIAL, material).setValue(CalcadaDoLote.DESGASTE, desgaste);
		}
		return BlocosDaRua2R.CALCADA_DO_LOTE.defaultBlockState().setValue(CalcadaDoLote.MATERIAL, material).setValue(CalcadaDoLote.DESGASTE, desgaste);
	}

	/** A laje de baixo da calçada do lote (para quem escreve a forma sem o bloco de antes). */
	public static BlockState laje(int material, int desgaste) {
		return BlocosDaRua2R.LAJE_DA_CALCADA_DO_LOTE.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM).setValue(CalcadaDoLote.MATERIAL, material)
				.setValue(CalcadaDoLote.DESGASTE, desgaste);
	}
}
