package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Bloqueios;
import com.devilsden.ruinas.estrada.Leito;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * A RUA DA 3I (a decoração parte 3, a onda 3, a frente 3I, 05/11/2026; a lista §3.8, §3.9 e §3.12; as fichas RU 3, 4, 5, 6, 7, 8, 9, 10, 12, 33,
 * CO 23 e LA 40; ⚑ tudo é proposta do agente, para o dono julgar nas fotos), sem o jogo: as três capacidades que a lista pôs na 3I e o lixo
 * de verdade que elas servem. A chave é a RegraDa3I (na regra de antes e no mundo sem a parte 3, nada daqui).
 * <ul>
 * <li>a BASE 8, O VENTO DA CIDADE (vento): um rumo sorteado por cidade (para onde o vento sopra); o lixo que ele leva encosta na face do
 * obstáculo virada contra ele (a do lado de baixo do vento da rua): a sacola na cerca, a folha no poste e no alambrado, o lixo acumulado na
 * fachada;</li>
 * <li>a BASE 3, A CALÇADA DA FRENTE (calcadaDaFrente): as colunas de calçada de rua defronte da fachada de um prédio (a coluna de dentro,
 * encostada no lote, e as de fora), fora da frente da porta (as 3 do meio) e marcando a do meio-fio (o caminho fica livre); fora da cota
 * do lixo (os montes, os focos, os pontos de coleta e as peças do mobiliário: ocupadaPeloLixo); o topo pela conta. Serve as mesas na
 * calçada, o bota-fora, os focos da porta do bar e da lanchonete, a embalagem do comércio e o lixo acumulado na fachada; e fica publicada
 * (a 3D: a cadeira do quintal e varanda, o rastro do mercado saqueado);</li>
 * <li>a BASE 4, O ENGANCHADO (ganchos): a célula de ar ao lado da cerca (o alambrado, a grade, o portão de aço, a concertina: o painel de 7
 * a 9 px) ou do tronco morto, lida do Volume do prédio, com o rumo para fora dela: o modelo encostado na face (a sacola, a folha, o lixo
 * acumulado na grade). Publicada para as Ruínas (as cercas das obras de fora) e a 4R (o preso no fio).</li>
 * </ul>
 * E o que a rua põe (construir, no mundo; os itens são a conta pura por prédio e por chunk): o SACO RASGADO (a troca no lugar de 30% dos
 * sacos dos montes e dos focos), as MESAS NA CALÇADA com o GUARDA-SOL, os focos da porta do bar (o CASCO) e da lanchonete (o COPO), a
 * EMBALAGEM do comércio, o BOTA-FORA, o LIXO ACUMULADO (na fachada, no alambrado, no abrigo), a SACOLA ENGANCHADA (no alambrado, na grade,
 * no portão, no tronco; a cheia no chão encostada no muro), a FOLHA PRESA (no alambrado, no vidro do abrigo, no poste), o foco do PONTO DE
 * ÔNIBUS (os copos e as embalagens em volta do banco), os MÓVEIS DA BARRICADA (o contrato da 3R) e os JORNAIS DA BANCA aberta e revirada
 * (o gancho da 2R). Os objetos perdidos da calçada entram na cota (o LixoNasRuas.PlanoDaRua).
 */
public final class Rua3I {
	/** O sal da rua da 3I (o sorteio de tudo daqui, pela posição: o mesmo em qualquer ordem dos chunks). */
	static final long SAL = 0x3A1A_DEC0_3000_3102L;
	static final double SACO_RASGADO = 0.30;
	static final double MESAS = 0.25;
	static final double GUARDA_SOL = 0.50;
	static final double CASCO_NO_BAR = 0.30;
	static final double COPO_NA_LANCHONETE = 0.30;
	static final double EMBALAGEM_NO_COMERCIO = 0.20;
	static final double BOTA_FORA = 0.004;
	static final double ACUMULADO_NA_FACHADA = 0.03;
	static final double SACOLA_NA_GRADE = 0.07;
	static final double SACOLA_FORA_DO_VENTO = 0.015;
	static final double FOLHA_NA_GRADE = 0.025;
	static final double ACUMULADO_NA_GRADE = 0.04;
	static final double SACOLA_NO_TRONCO = 0.05;
	static final double CHEIA_NA_GRADE = 0.10;
	static final double SACOLA_NA_CONCERTINA = 0.03;
	/**
	 * Os prédios com cerca e árvore em que o vento prende lixo (o lugar: raro fica raro, nem toda cerca; dentro dele, cada face pelo sorteio
	 * dela): a cerca do estacionamento e da escola, o parque, o presídio.
	 */
	static final double GANCHOS_DO_PREDIO = 0.5;
	/** Até onde a busca dos ganchos sobe (a concertina do alto da muralha e do alambrado do presídio). */
	static final int ALTO_DOS_GANCHOS = 8;
	static final double CHEIA_NO_MURO = 0.03;
	static final double FOCO_DO_PONTO_METROPOLE = 0.40;
	static final double FOCO_DO_PONTO_VILA = 0.20;
	static final double ACUMULADO_NO_ABRIGO = 0.25;
	static final double FOLHA_NO_VIDRO = 0.10;
	static final double FOLHA_NO_POSTE = 0.025;
	static final double JORNAIS_NA_BANCA = 0.85;
	private static final int PREDIOS = 4096;

	private Rua3I() {
	}

	/** Como o item se segura no mundo (o que o Mobiliar confere antes de pôr). */
	public enum Apoio {
		/** No chão: a face de cima firme embaixo (e o bloco de cima livre, se o modelo passa dele). */
		CHAO,
		/** Encostado na parede de trás (o bloco atrás do rumo, a face firme virada para ele), no chão. */
		PAREDE,
		/** No canto: a parede de trás e a da direita (o leste do modelo). */
		CANTO,
		/** No painel de trás (o alambrado, a grade, o portão de aço, a concertina, a vidraça do abrigo: o plano de 7 a 9 px), no chão. */
		PAINEL,
		/** No tronco morto de trás (o bloco inteiro), em qualquer altura. */
		TRONCO,
		/** No poste de luz de trás (o cano de 6 a 10 px), no chão. */
		POSTE,
		/** Na concertina de trás (o rolo de farpa do alto da muralha e do alambrado: o painel de 7 a 9 px), pendurado em qualquer altura. */
		CONCERTINA
	}

	/** Um item da rua da 3I no mundo: a coluna, o y do bloco dele, o móvel, o rumo, o estado, a variante e o apoio. */
	public record Item(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, int variante, Apoio apoio) {
	}

	/**
	 * Uma célula da CALÇADA DA FRENTE (a base 3): a coluna, o topo da calçada pela conta (com meio: a meia-laje), o rumo para a rua, a coluna
	 * a partir do lote (0 a encostada nele), a posição ao longo da fachada (de 0, o canto), se é a do meio-fio (o caminho: nada que feche).
	 */
	public record Frente(int x, int z, double topo, int rumo, int coluna, int ao, boolean meioFio, int distancia) {
		/** O topo é de bloco inteiro (fora da meia-laje)? */
		public boolean inteira() {
			return Math.abs(this.topo - Math.rint(this.topo)) < 1e-6;
		}

		/** A célula encosta no lote (a calçada começa na beira dele: a parede ou o muro do lote fica atrás dela)? */
		public boolean colada() {
			return this.distancia == 0;
		}
	}

	/** Um GANCHO (a base 4): a célula de ar ao lado da cerca ou do tronco (no mundo), o rumo para fora dela, o que segura e se está contra o vento. */
	public record Gancho(int x, int y, int z, int rumo, Peca de, boolean contraOVento, boolean noChao) {
	}

	static double dado(long a, long b, int canal) {
		long h = Povoados.mistura(SAL ^ a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ (long) canal << 56);
		return (h >>> 11) * 0x1.0p-53;
	}

	// ============================================================================================ a base 8: o vento da cidade

	/** O VENTO da cidade (a base 8): para onde ele sopra (0 norte, 1 leste, 2 sul, 3 oeste), pela semente dela. */
	public static int vento(long sementeDaCidade) {
		return (int) (dado(sementeDaCidade, 0x7E_4700L, 1) * 4);
	}

	/** A cidade (a vila ou a metrópole) que tem a coluna, ou null. */
	public static Povoado cidadeEm(Rodovias rodovias, int x, int z) {
		Povoado melhor = null;
		for (Povoado no : rodovias.povoados().nosPerto(x, z, 1)) {
			if ((no.tipo() == Povoados.Tipo.VILA || no.tipo() == Povoados.Tipo.METROPOLE) && no.distancia(x, z) <= no.raio() + 24
					&& (melhor == null || no.distancia(x, z) < melhor.distancia(x, z))) {
				melhor = no;
			}
		}
		return melhor;
	}

	/** O vento na coluna (o da cidade dela), ou -1 fora das cidades. */
	public static int ventoEm(Rodovias rodovias, int x, int z) {
		Povoado c = cidadeEm(rodovias, x, z);
		return c == null ? -1 : vento(c.semente());
	}

	// ============================================================================================ a base 3: a calçada da frente

	/** A fachada do prédio: {o primeiro x e z da beira de fora do lote, o passo ao longo dela, a normal para fora, o comprimento}. */
	static int[] beira(Predio p) {
		return switch (p.frente()) {
			case NORTE -> new int[] {p.x0(), p.z0() - 1, 1, 0, 0, -1, p.x1() - p.x0() + 1};
			case SUL -> new int[] {p.x0(), p.z1() + 1, 1, 0, 0, 1, p.x1() - p.x0() + 1};
			case LESTE -> new int[] {p.x1() + 1, p.z0(), 0, 1, 1, 0, p.z1() - p.z0() + 1};
			case OESTE -> new int[] {p.x0() - 1, p.z0(), 0, 1, -1, 0, p.z1() - p.z0() + 1};
		};
	}

	/** O rumo de um passo (dx, dz). */
	static int rumo(int dx, int dz) {
		return dz < 0 ? 0 : dx > 0 ? 1 : dz > 0 ? 2 : 3;
	}

	/**
	 * A CALÇADA DA FRENTE do prédio (a base 3; publicada): ao longo da fachada, andando para fora até 9 a partir do lote, as colunas de
	 * calçada de rua (o Leito: a mesma regra da Estrada) até a pista; a última antes da pista é a do meio-fio; fora a frente da porta (as 3
	 * do meio da fachada) e as que o lixo de hoje ocupa (a cota: os montes, os focos, os pontos de coleta, as peças do mobiliário).
	 */
	public static List<Frente> calcadaDaFrente(Rodovias rodovias, List<Trecho> vias, Predio p) {
		List<Frente> saida = new ArrayList<>();
		int[] b = beira(p);
		int normal = rumo(b[4], b[5]);
		int meio = b[6] / 2;
		for (int a = 0; a < b[6]; a++) {
			if (Math.abs(a - meio) <= 1) {
				continue;
			}
			List<Frente> coluna = new ArrayList<>();
			boolean pista = false;
			for (int k = 0; k <= 9; k++) {
				int x = b[0] + a * b[2] + k * b[4];
				int z = b[1] + a * b[3] + k * b[5];
				Leito l = Leito.em(vias, x, z);
				if (l == null) {
					if (!coluna.isEmpty()) {
						break;
					}
					continue;
				}
				if (l.faixa() == Leito.Faixa.PISTA) {
					pista = true;
					break;
				}
				if (!l.rua().rua() || l.faixa() != Leito.Faixa.CALCADA) {
					if (!coluna.isEmpty()) {
						break;
					}
					continue;
				}
				if (LixoNasRuas.ocupadaPeloLixo(rodovias, l.rua(), x, z)) {
					coluna.add(null);
					continue;
				}
				coluna.add(new Frente(x, z, Mobiliar.topo(rodovias, l, x, z), normal, coluna.size(), a, false, k));
			}
			for (int k = 0; k < coluna.size(); k++) {
				Frente f = coluna.get(k);
				if (f != null) {
					saida.add(pista && k == coluna.size() - 1 ? new Frente(f.x(), f.z(), f.topo(), f.rumo(), f.coluna(), f.ao(), true, f.distancia()) : f);
				}
			}
		}
		return saida;
	}

	// ============================================================================================ a base 4: o enganchado

	/** A peça do Volume segura a sacola como painel (o plano de 7 a 9 px: o alambrado, a grade, o portão de aço, a concertina)? */
	static boolean painel(Peca p) {
		return p == Peca.ALAMBRADO || p == Peca.GRADE_X || p == Peca.GRADE_Z || p == Peca.PORTAO || p == Peca.CONCERTINA;
	}

	/**
	 * Os GANCHOS do prédio (a base 4; publicada): para cada peça de cerca do Volume no y 1 (a base: o alambrado, a grade, o portão de aço, a
	 * concertina), cada tronco morto (no y 2 e 3: o alto) e a concertina do alto (do presídio: o rolo de farpa em cima da muralha e do
	 * alambrado, até ALTO_DOS_GANCHOS), as células vazias vizinhas (o AR e o NADA do Volume: o vão entre as árvores do parque) dentro do Volume
	 * (na base, com o chão firme embaixo) e as de fora do lote (a coluna do mundo; o chão, a conta da calçada e da beira), no quadro do MUNDO;
	 * o rumo da célula para fora da cerca; contra o vento se a célula está do lado de onde o vento vem (o lixo que ele empurra fica preso
	 * nessa face). O do tronco e o da concertina do alto ficam pendurados (noChao falso).
	 */
	public static List<Gancho> ganchos(Predio p, Volume v, int vento) {
		List<Gancho> saida = new ArrayList<>();
		int contra = vento < 0 ? -1 : (vento + 2) & 3;
		for (int x = 0; x < v.largura; x++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int y = 1; y <= ALTO_DOS_GANCHOS && y < v.altura; y++) {
					Peca q = v.em(x, y, z);
					boolean tronco = q == Peca.TRONCO && y >= 2 && y <= 3;
					boolean base = painel(q) && y == 1;
					boolean concertina = q == Peca.CONCERTINA && y > 1;
					if (!base && !tronco && !concertina) {
						continue;
					}
					for (int d = 0; d < 4; d++) {
						int nx = x + Comodos.DX[d];
						int nz = z + Comodos.DZ[d];
						boolean dentro = v.dentro(nx, y, nz);
						if (dentro && v.em(nx, y, nz) != Peca.AR && v.em(nx, y, nz) != Peca.NADA) {
							continue;
						}
						boolean noChao = base && (!dentro || v.dentro(nx, y - 1, nz) && v.em(nx, y - 1, nz).solida());
						if (base && !noChao) {
							continue;
						}
						saida.add(new Gancho(p.x0() + nx, p.piso() + y, p.z0() + nz, d, q, d == contra, noChao));
					}
				}
			}
		}
		return saida;
	}

	// ============================================================================================ o que cada prédio põe

	/** O cache dos itens de cada prédio (pela semente; com teto): o Rodovias não muda. */
	static final class Cache {
		final Map<Long, List<Item>> predios = new LinkedHashMap<>(256, 0.75F, true) {
			@Override
			protected boolean removeEldestEntry(Map.Entry<Long, List<Item>> mais) {
				return this.size() > PREDIOS;
			}
		};
	}

	/** A cara do térreo da LOJA (a mesma conta do Interiores.ambientes: a semente do prédio com o sal das caras); o ambiente de base nos outros. */
	public static Ambiente cara(Predio p) {
		if (p.tipo() != Predio.Tipo.LOJA) {
			return Ambiente.doTipo(p.tipo());
		}
		return Interiores.caraDaLoja(new SplittableRandom(Povoados.mistura(p.semente() ^ Interiores.SAL_DAS_CARAS)).nextDouble());
	}

	/** Os itens da rua da 3I que o prédio põe (a calçada da frente e os ganchos), feitos uma vez e guardados. */
	public static List<Item> doPredio(Rodovias rodovias, Planta planta, Predio p) {
		Cache cache = rodovias.sitioDaVariacao(Cache.class, r -> new Cache());
		synchronized (cache) {
			List<Item> l = cache.predios.get(p.semente());
			if (l != null) {
				return l;
			}
		}
		List<Item> novos = List.copyOf(itensDoPredio(rodovias, planta, p));
		synchronized (cache) {
			List<Item> antes = cache.predios.putIfAbsent(p.semente(), novos);
			return antes != null ? antes : novos;
		}
	}

	/** A conta dos itens do prédio (sem o cache). */
	static List<Item> itensDoPredio(Rodovias rodovias, Planta planta, Predio p) {
		List<Item> saida = new ArrayList<>();
		Povoado cidade = cidadeEm(rodovias, (p.x0() + p.x1()) / 2, (p.z0() + p.z1()) / 2);
		boolean presidio = p.tipo() == Predio.Tipo.PRESIDIO;
		if (cidade == null && !presidio) {
			return saida;
		}
		// o vento da cidade; o presídio fora dela (o sítio inteiro: a concertina), o vento do próprio sítio
		int vento = vento(cidade != null ? cidade.semente() : p.semente());
		List<Trecho> vias = new ArrayList<>();
		for (Trecho t : rodovias.trechosPerto(p.x0() - 12, p.z0() - 12, p.x1() + 12, p.z1() + 12)) {
			if (!t.ferrovia()) {
				vias.add(t);
			}
		}
		List<Frente> frente = calcadaDaFrente(rodovias, vias, p);
		Volume v = Ambiente.doTipo(p.tipo()) == Ambiente.NENHUM && !temCerca(p.tipo()) ? null : rodovias.volume(p, planta.explosoes());
		Ambiente cara = cara(p);
		long s = p.semente();
		Set<Long> usadas = new HashSet<>();
		if (!frente.isEmpty()) {
			if ((cara == Ambiente.BAR || cara == Ambiente.LANCHONETE) && dado(s, 1, 2) < MESAS) {
				mesas(frente, s, usadas, saida);
			}
			if (cara == Ambiente.BAR && dado(s, 1, 3) < CASCO_NO_BAR) {
				miudosNaPorta(frente, s, 3, Mobilia.CASCO_DE_GARRAFA, usadas, saida);
			}
			if (cara == Ambiente.LANCHONETE && dado(s, 1, 4) < COPO_NA_LANCHONETE) {
				miudosNaPorta(frente, s, 4, Mobilia.COPO_DESCARTAVEL, usadas, saida);
			}
			if (comercio(p, cara) && dado(s, 1, 5) < EMBALAGEM_NO_COMERCIO) {
				miudosNaPorta(frente, s, 5, Mobilia.EMBALAGEM_DE_COMIDA, usadas, saida);
			}
			if ((p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO) && dado(s, 1, 6) < BOTA_FORA) {
				botaFora(rodovias, planta, vias, p, v, frente, s, usadas, saida);
			}
			if ((p.tipo() == Predio.Tipo.CASA || p.tipo() == Predio.Tipo.SOBRADO) && dado(s, 1, 7) < CHEIA_NO_MURO) {
				cheiaNoMuro(rodovias, planta, vias, p, v, frente, s, usadas, saida);
			}
			acumuladoNaFachada(rodovias, planta, vias, p, v, frente, vento, s, usadas, saida);
		}
		if (v != null && dado(s, 1, 8) < GANCHOS_DO_PREDIO) {
			for (Gancho g : ganchos(p, v, vento)) {
				gancho(planta, p, g, s, vias, rodovias, usadas, saida);
			}
		}
		return saida;
	}

	/** O tipo de prédio pode ter cerca (o alambrado da escola, a grade do estacionamento e do parque, o portão da casa) mesmo sem móveis? */
	static boolean temCerca(Predio.Tipo t) {
		return t == Predio.Tipo.ESTACIONAMENTO || t == Predio.Tipo.MURO || t == Predio.Tipo.ESQUELETO || t == Predio.Tipo.GALPAO;
	}

	/** O comércio da calçada (a embalagem de comida): a loja (menos a de roupa), o shopping, o mercado, a conveniência, o posto. */
	static boolean comercio(Predio p, Ambiente cara) {
		return p.tipo() == Predio.Tipo.LOJA && cara != Ambiente.LOJA_DE_ROUPA || p.tipo() == Predio.Tipo.SHOPPING || p.tipo() == Predio.Tipo.MERCADO
				|| p.tipo() == Predio.Tipo.CONVENIENCIA || p.tipo() == Predio.Tipo.POSTO;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/** A primeira célula da frente que serve (inteira, livre, na coluna pedida ou menor, fora do meio-fio se 'semMeioFio'), a partir da k-ésima sorteada. */
	private static Frente achar(List<Frente> frente, Set<Long> usadas, int colunaMax, boolean semMeioFio, double u) {
		if (frente.isEmpty()) {
			return null;
		}
		int ini = (int) (u * frente.size());
		for (int q = 0; q < frente.size(); q++) {
			Frente f = frente.get((ini + q) % frente.size());
			if (f.inteira() && f.coluna() <= colunaMax && !(semMeioFio && f.meioFio()) && !usadas.contains(chave(f.x(), f.z()))) {
				return f;
			}
		}
		return null;
	}

	private static Frente em(List<Frente> frente, int x, int z) {
		for (Frente f : frente) {
			if (f.x() == x && f.z() == z) {
				return f;
			}
		}
		return null;
	}

	private static void por(List<Item> saida, Set<Long> usadas, Frente f, Mobilia m, int rumo, Mobilia.Estado e, int variante, Apoio apoio) {
		usadas.add(chave(f.x(), f.z()));
		saida.add(new Item(f.x(), (int) Math.rint(f.topo()), f.z(), m, rumo & 3, e, variante, apoio));
	}

	/**
	 * AS MESAS NA CALÇADA (CO 23): o boteco que se espalha para fora: de 1 a 3 mesas de bar (as amarelas de hoje) com 2 a 4 cadeiras de
	 * plástico em volta (40% tombadas, uma longe), fora do meio-fio; o GUARDA-SOL em GUARDA_SOL delas (aberto no pé ao lado, na mesa, fechado,
	 * só as varetas, caído atravessado); ou, em 20%, só as cadeiras empilhadas encostadas na fachada.
	 */
	static void mesas(List<Frente> frente, long s, Set<Long> usadas, List<Item> saida) {
		if (dado(s, 2, 10) < 0.2) {
			for (int k = 0; k < 1 + (int) (dado(s, 2, 11) * 2); k++) {
				Frente f = achar(frente, usadas, 0, true, dado(s, 2, 12 + k));
				if (f != null) {
					por(saida, usadas, f, Mobilia.CADEIRAS_EMPILHADAS, (f.rumo() + 2) & 3, dado(s, 2, 14 + k) < 0.3 ? Mobilia.Estado.TOMBADO
							: Mobilia.Estado.GASTO, 0, Apoio.CHAO);
				}
			}
			return;
		}
		int quantas = 1 + (int) (dado(s, 2, 20) * 3);
		boolean sol = dado(s, 2, 21) < GUARDA_SOL;
		int tombada = quantas == 3 ? (int) (dado(s, 2, 22) * 3) : -1;
		for (int k = 0; k < quantas; k++) {
			Frente f = achar(frente, usadas, 1, true, dado(s, 3, 30 + k));
			if (f == null) {
				break;
			}
			boolean naMesa = sol && k == 0 && dado(s, 2, 23) < 0.4;
			if (naMesa) {
				double u = dado(s, 2, 24);
				por(saida, usadas, f, Mobilia.GUARDA_SOL, (int) (dado(s, 2, 25) * 4), Mobilia.Estado.GASTO, u < 0.45 ? 10 : u < 0.8 ? 11 : 12, Apoio.CHAO);
			} else {
				por(saida, usadas, f, Mobilia.MESA_DE_BAR, (int) (dado(s, 3, 40 + k) * 4), k == tombada ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO,
						0, Apoio.CHAO);
			}
			int lado = (f.rumo() + 1) & 3;
			int[][] volta = {{Comodos.DX[lado], Comodos.DZ[lado]}, {-Comodos.DX[lado], -Comodos.DZ[lado]}, {Comodos.DX[f.rumo()], Comodos.DZ[f.rumo()]}};
			int cadeiras = 2 + (int) (dado(s, 3, 50 + k) * 3);
			for (int q = 0; q < volta.length && cadeiras > 0; q++) {
				Frente c = em(frente, f.x() + volta[q][0], f.z() + volta[q][1]);
				if (c == null || !c.inteira() || c.meioFio() || usadas.contains(chave(c.x(), c.z()))) {
					continue;
				}
				int rumo = rumo(f.x() - c.x(), f.z() - c.z());
				// a 4A (10/11/2026; o corte da 3D): a cadeira de fio em volta de 25% das mesas (o dado próprio: o de antes não anda)
				boolean deFio = RegraDa4A.ativa() && dado(s, 4, 70 + k) < 0.25;
				por(saida, usadas, c, deFio ? Mobilia.CADEIRA_DE_FIO : Mobilia.CADEIRA_DE_PLASTICO, rumo, dado(s, 3, 60 + 3 * k + q) < 0.4
						? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO, deFio ? (int) (dado(s, 4, 80 + 3 * k + q) * 5) : 0, Apoio.CHAO);
				cadeiras--;
			}
		}
		if (sol && dado(s, 2, 23) >= 0.4) {
			Frente f = achar(frente, usadas, 1, true, dado(s, 2, 26));
			if (f != null) {
				double u = dado(s, 2, 27);
				int v = u < 0.55 ? (int) (dado(s, 2, 28) * 4) : u < 0.65 ? 4 : u < 0.78 ? 5 + (int) (dado(s, 2, 29) * 2) : u < 0.83 ? 7 : 8 + (int) (dado(s, 2, 31) * 2);
				por(saida, usadas, f, Mobilia.GUARDA_SOL, (int) (dado(s, 2, 32) * 4), v >= 8 ? Mobilia.Estado.GASTO : Mobilia.Estado.GASTO, v, Apoio.CHAO);
			}
		}
	}

	/** O FOCO DA PORTA (o casco no bar, o copo na lanchonete, a embalagem no comércio): de 1 a 3 miúdos na calçada da frente, perto da porta. */
	static void miudosNaPorta(List<Frente> frente, long s, int canal, Mobilia m, Set<Long> usadas, List<Item> saida) {
		int quantos = 1 + (int) (dado(s, canal, 70) * 3);
		for (int k = 0; k < quantos; k++) {
			Frente f = achar(frente, usadas, 9, false, dado(s, canal, 71 + k));
			if (f != null) {
				por(saida, usadas, f, m, (int) (dado(s, canal, 80 + k) * 4), dado(s, canal, 90 + k) < 0.6 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO,
						LixoNasRuas.varianteDoDado(m, dado(s, canal, 100 + k)), Apoio.CHAO);
			}
		}
	}

	/**
	 * O BOTA-FORA (RU 12, a cena rara: BOTA_FORA das casas e dos sobrados com a calçada da frente): de 3 a 7 coisas em fila na coluna de
	 * dentro da calçada, ao longo da frente do lote (a do meio-fio fica livre): o da MUDANÇA (o colchão em pé encostado no muro, as caixas, o
	 * sofá), o da REFORMA (o entulho, a privada e a pia arrancadas, o vaso quebrado) e o da LIMPEZA DE CASA (a TV de tubo, a cadeira, o tapete
	 * enrolado, os sacos, um rasgado).
	 */
	static void botaFora(Rodovias rodovias, Planta planta, List<Trecho> vias, Predio p, Volume v, List<Frente> frente, long s, Set<Long> usadas,
			List<Item> saida) {
		double u = dado(s, 4, 1);
		Object[][] coisas = u < 0.35
				? new Object[][] {{Mobilia.COLCHAO_NO_CHAO, 2}, {Mobilia.CAIXA_DE_PAPELAO, 0}, {Mobilia.SOFA, 0}, {Mobilia.CAIXA_DE_PAPELAO, 0},
						{Mobilia.CADEIRA_DE_MADEIRA, 0}, {Mobilia.CAIXA_DE_PAPELAO, 0}, {Mobilia.SACOS_DE_LIXO, 0}}
				: u < 0.65 ? new Object[][] {{Mobilia.ENTULHO_SOLTO, 0}, {Mobilia.PRIVADA, 0}, {Mobilia.ENTULHO_SOLTO, 0}, {Mobilia.PIA_DE_BANHEIRO, 0},
						{Mobilia.VASO_DE_PLANTA_SECA, 0}, {Mobilia.ENTULHO_SOLTO, 0}, {Mobilia.CAIXA_DE_PAPELAO, 0}}
						: new Object[][] {{Mobilia.TV_DE_TUBO, 0}, {Mobilia.CADEIRA_DE_MADEIRA, 0}, {Mobilia.TAPETE_SUJO, 1}, {Mobilia.SACO_DE_LIXO_RASGADO, 0},
								{Mobilia.SACO_DE_LIXO, 0}, {Mobilia.POLTRONA, 0}, {Mobilia.SACO_DE_LIXO_RASGADO, 6}};
		int quantas = 3 + (int) (dado(s, 4, 2) * 5);
		List<Frente> dentro = new ArrayList<>();
		for (Frente f : frente) {
			if (f.coluna() == 0 && f.inteira() && !f.meioFio() && !usadas.contains(chave(f.x(), f.z()))) {
				dentro.add(f);
			}
		}
		// o bota-fora quer a calçada de pelo menos 2 colunas (a do meio-fio fica livre: o caminho)
		if (dentro.isEmpty()) {
			return;
		}
		dentro.sort(java.util.Comparator.comparingInt(Frente::ao));
		if (dentro.size() < 3) {
			return;
		}
		int ini = (int) (dado(s, 4, 3) * Math.max(1, dentro.size() - quantas + 1));
		for (int k = 0; k < quantas && ini + k < dentro.size(); k++) {
			Frente f = dentro.get(ini + k);
			Mobilia m = (Mobilia) coisas[k % coisas.length][0];
			int variante = (Integer) coisas[k % coisas.length][1];
			if (m == Mobilia.SACO_DE_LIXO_RASGADO && variante == 0) {
				variante = (int) (dado(s, 5, k) * 12);
			}
			double e = dado(s, 4, 10 + k);
			Mobilia.Estado est = m.tomba && e < 0.3 ? Mobilia.Estado.TOMBADO : m.quebra() && e < 0.45 ? Mobilia.Estado.QUEBRADO : Mobilia.Estado.GASTO;
			// o colchão em pé só encostado na parede do lote (na célula colada nela, entre o lote e a calçada); senão, largado no chão
			if (m == Mobilia.COLCHAO_NO_CHAO && variante == 2) {
				int[] c = colada(rodovias, planta, vias, p, v, f);
				if (c != null && !usadas.contains(chave(c[0], c[2]))) {
					usadas.add(chave(c[0], c[2]));
					saida.add(new Item(c[0], c[1], c[2], m, f.rumo(), Mobilia.Estado.GASTO, 2, Apoio.PAREDE));
					continue;
				}
				variante = 0;
			}
			int rumo = m == Mobilia.COLCHAO_NO_CHAO ? f.rumo() : (int) (dado(s, 4, 20 + k) * 4);
			por(saida, usadas, f, m, rumo, est, variante, Apoio.CHAO);
		}
	}

	/** A SACOLA CHEIA no chão encostada no muro da casa (o lixo de casa posto para fora: a variante 10 ou 11 da sacola). */
	static void cheiaNoMuro(Rodovias rodovias, Planta planta, List<Trecho> vias, Predio p, Volume v, List<Frente> frente, long s, Set<Long> usadas,
			List<Item> saida) {
		int ini = (int) (dado(s, 6, 1) * Math.max(1, frente.size()));
		for (int q = 0; q < frente.size(); q++) {
			Frente f = frente.get((ini + q) % frente.size());
			int[] c = f.coluna() == 0 ? colada(rodovias, planta, vias, p, v, f) : null;
			if (c != null && usadas.add(chave(c[0], c[2]))) {
				saida.add(new Item(c[0], c[1], c[2], Mobilia.SACOLA_ENGANCHADA, f.rumo(), Mobilia.Estado.GASTO, dado(s, 6, 2) < 0.5 ? 10 : 11, Apoio.PAREDE));
				return;
			}
		}
	}

	/** O chão do lixo acumulado pelo bioma (no mundo): a areia queimada 0, o pó 1, a terra 2, a cinza 3. */
	static int chaoDoBioma(String bioma) {
		return bioma.contains("deserto") ? 0 : bioma.contains("leito") ? 2 : bioma.contains("floresta") ? 3 : 1;
	}

	/**
	 * O LIXO ACUMULADO NA FACHADA (RU 9; a base 8): na coluna de dentro da calçada encostada na parede do lote (o Volume: a peça de dentro
	 * do lote no bloco é parede), só nas fachadas viradas contra o vento (o lixo que ele empurra encosta nelas), em ACUMULADO_NA_FACHADA das
	 * células; o alto e o baixo; no canto, o quarto de cone, quando a do lado também é parede.
	 */
	static void acumuladoNaFachada(Rodovias rodovias, Planta planta, List<Trecho> vias, Predio p, Volume v, List<Frente> frente, int vento, long s,
			Set<Long> usadas, List<Item> saida) {
		if (vento < 0 || v == null) {
			return;
		}
		int[] b = beira(p);
		int normal = rumo(b[4], b[5]);
		if (normal != ((vento + 2) & 3)) {
			return;
		}
		for (Frente f : frente) {
			if (f.coluna() != 0 || dado(f.x(), f.z(), 7) >= ACUMULADO_NA_FACHADA) {
				continue;
			}
			int[] c = colada(rodovias, planta, vias, p, v, f);
			if (c == null || usadas.contains(chave(c[0], c[2]))) {
				continue;
			}
			double u = dado(f.x(), f.z(), 8);
			int forma = u < 0.45 ? 0 : 1;
			Apoio apoio = Apoio.PAREDE;
			// o canto: a do lado (a direita de quem olha para fora da parede) também é parede no Volume
			int dir = (f.rumo() + 1) & 3;
			int cx = c[0] + Comodos.DX[dir] - p.x0();
			int cz = c[2] + Comodos.DZ[dir] - p.z0();
			if (u > 0.85 && v.dentro(cx, c[1] - p.piso(), cz) && Industria3I.paredeDeVerdade(v.em(cx, c[1] - p.piso(), cz))) {
				forma = 2;
				apoio = Apoio.CANTO;
			}
			usadas.add(chave(c[0], c[2]));
			saida.add(new Item(c[0], c[1], c[2], Mobilia.LIXO_ACUMULADO, f.rumo(), Mobilia.Estado.INTEIRO, forma, apoio));
		}
	}

	/** A peça do Volume é a parede do lote (de encostar: a parede, a gasta, a base, o pilar, o concreto)? */
	static boolean paredeDoLote(Peca q) {
		return Industria3I.paredeDeVerdade(q) || q == Peca.PAREDE_GASTA || q == Peca.BASE || q == Peca.PILAR;
	}

	/** Um chão que a conta não sabe (o natural entra nele). */
	static final int SEM_CHAO = Integer.MIN_VALUE;

	/**
	 * O CHÃO DA BEIRA do lote (o y do bloco de cima, pela conta), na coluna (x, z) fora da calçada (o talude da rua, entre ela e o lote): o
	 * chão aplainado da metrópole (a Terraplenagem, antes das ruas) depois do talude da rua dona da coluna (a conta do Estrada.talude, a mesma
	 * do BloqueiosMilitares.chaoDepoisDaRodovia: preso a 1 para 1 do asfalto, menos ao lado da ponte). SEM_CHAO onde o chão natural entra (a
	 * vila, a borda da metrópole) ou a coluna é da calçada ou da pista: a conta não diz o chão ali.
	 */
	static int chaoDaBeira(Rodovias rodovias, Planta planta, List<Trecho> vias, int x, int z) {
		if (!(planta instanceof com.devilsden.ruinas.cidade.PlantaDaMetropole m)) {
			return SEM_CHAO;
		}
		int cru = m.chaoAplainado(x, z, -4096);
		if (cru != m.chaoAplainado(x, z, 4096)) {
			return SEM_CHAO;
		}
		Leito l = Leito.em(vias, x, z);
		if (l == null) {
			return cru;
		}
		if (l.faixa() != Leito.Faixa.FORA) {
			return SEM_CHAO;
		}
		int h = (int) Math.floor(rodovias.greide().altura(l.rua(), l.estacao()));
		if (cru < h && Leito.ponte(h, cru)) {
			return cru;
		}
		int d = (int) Math.ceil(Math.abs(l.lado()) - l.rua().via().borda + 1e-6);
		return Math.max(h - d, Math.min(h + d, cru));
	}

	/**
	 * A CÉLULA COLADA NA PAREDE DO LOTE defronte da calçada da frente f (a coluna de dentro): a da beira do lote, com a parede do lote atrás no
	 * Volume (o muro, a fachada) no y do item; {x, y, z} ou null. Na calçada colada no lote (a 0 dele), o topo inteiro da calçada; na que começa
	 * a 1 ou mais dele (as ruas das cidades: a beira é o talude da rua), o chão da beira pela conta (chaoDaBeira, só onde ela o sabe).
	 */
	static int[] colada(Rodovias rodovias, Planta planta, List<Trecho> vias, Predio p, Volume v, Frente f) {
		if (v == null) {
			return null;
		}
		int[] b = beira(p);
		int x = f.x() - b[4] * f.distancia();
		int z = f.z() - b[5] * f.distancia();
		int y;
		if (f.distancia() == 0) {
			if (!f.inteira()) {
				return null;
			}
			y = (int) Math.rint(f.topo());
		} else {
			int chao = chaoDaBeira(rodovias, planta, vias, x, z);
			if (chao == SEM_CHAO) {
				return null;
			}
			y = chao + 1;
		}
		int lx = x - b[4] - p.x0();
		int lz = z - b[5] - p.z0();
		int ly = y - p.piso();
		if (ly < 1 || !v.dentro(lx, ly, lz) || !paredeDoLote(v.em(lx, ly, lz))) {
			return null;
		}
		return new int[] {x, y, z};
	}

	/**
	 * O que um GANCHO recebe (a base 4): contra o vento, a sacola, a folha e o lixo acumulado na grade (a sacola também fora dele, menos); a
	 * CHEIA pendurada na grade de fora do lote (o lixo de casa posto para fora, longe do cachorro); a sacola no tronco morto, no alto; a
	 * sacola rasgada na concertina (a do chão e a do alto do presídio, pendurada). A célula de fora do lote, na base, vale no chão de verdade:
	 * na calçada de rua, no topo inteiro dela; na beira do lote (o talude da rua), no chão dela pela conta (chaoDaBeira); fora da cota do lixo.
	 */
	static void gancho(Planta planta, Predio p, Gancho g, long s, List<Trecho> vias, Rodovias rodovias, Set<Long> usadas, List<Item> saida) {
		if (usadas.contains(chave(g.x(), g.z()) ^ (long) g.y() << 52)) {
			return;
		}
		boolean dentroDoLote = g.x() >= p.x0() && g.x() <= p.x1() && g.z() >= p.z0() && g.z() <= p.z1();
		if (!dentroDoLote && g.noChao()) {
			Leito l = Leito.em(vias, g.x(), g.z());
			if (l != null && l.rua().rua() && l.faixa() == Leito.Faixa.CALCADA) {
				double topo = Mobiliar.topo(rodovias, l, g.x(), g.z());
				if (Math.abs(topo - g.y()) > 1e-6 || LixoNasRuas.ocupadaPeloLixo(rodovias, l.rua(), g.x(), g.z())) {
					return;
				}
			} else if (chaoDaBeira(rodovias, planta, vias, g.x(), g.z()) + 1 != g.y()) {
				return;
			}
		}
		double u = dado(g.x() * 31L + g.y(), g.z(), 9);
		double q = dado(g.x(), g.z() * 17L + g.y(), 10);
		Item it = null;
		if (g.de() == Peca.TRONCO) {
			if (g.contraOVento() && u < SACOLA_NO_TRONCO) {
				it = new Item(g.x(), g.y(), g.z(), Mobilia.SACOLA_ENGANCHADA, g.rumo(), Mobilia.Estado.GASTO, q < 0.6 ? 7 : 8, Apoio.TRONCO);
			}
		} else if (!g.noChao()) {
			// a concertina do alto: a sacola rasgada nas farpas, pendurada (mais contra o vento)
			if (u < (g.contraOVento() ? SACOLA_NA_CONCERTINA : SACOLA_NA_CONCERTINA / 4)) {
				it = new Item(g.x(), g.y(), g.z(), Mobilia.SACOLA_ENGANCHADA, g.rumo(), Mobilia.Estado.GASTO, 6, Apoio.CONCERTINA);
			}
		} else {
			// a cheia só na grade de fora do lote (o resto do sorteio, reescalado, fica o de antes)
			boolean podeCheia = !dentroDoLote && (g.de() == Peca.ALAMBRADO || g.de() == Peca.GRADE_X || g.de() == Peca.GRADE_Z);
			double w = podeCheia ? (u - CHEIA_NA_GRADE) / (1 - CHEIA_NA_GRADE) : u;
			if (podeCheia && u < CHEIA_NA_GRADE) {
				it = new Item(g.x(), g.y(), g.z(), Mobilia.SACOLA_ENGANCHADA, g.rumo(), Mobilia.Estado.GASTO, 9, Apoio.PAINEL);
			} else if (g.contraOVento()) {
				if (w < SACOLA_NA_GRADE) {
					int v = q < 0.75 ? (int) (q / 0.75 * 4) : q < 0.85 ? 4 : 5;
					if (g.de() == Peca.CONCERTINA) {
						v = 6;
					}
					it = new Item(g.x(), g.y(), g.z(), Mobilia.SACOLA_ENGANCHADA, g.rumo(), Mobilia.Estado.GASTO, v, Apoio.PAINEL);
				} else if (w < SACOLA_NA_GRADE + FOLHA_NA_GRADE) {
					it = new Item(g.x(), g.y(), g.z(), Mobilia.FOLHA_PRESA, g.rumo(), Mobilia.Estado.GASTO, q < 0.5 ? 0 : q < 0.8 ? 1 : 2, Apoio.PAINEL);
				} else if (w < SACOLA_NA_GRADE + FOLHA_NA_GRADE + ACUMULADO_NA_GRADE) {
					it = new Item(g.x(), g.y(), g.z(), Mobilia.LIXO_ACUMULADO, g.rumo(), Mobilia.Estado.INTEIRO, 3, Apoio.PAINEL);
				}
			} else if (w < SACOLA_FORA_DO_VENTO) {
				it = new Item(g.x(), g.y(), g.z(), Mobilia.SACOLA_ENGANCHADA, g.rumo(), Mobilia.Estado.GASTO, (int) (q * 4), Apoio.PAINEL);
			}
		}
		if (it != null) {
			usadas.add(chave(g.x(), g.z()) ^ (long) g.y() << 52);
			saida.add(it);
		}
	}

	// ============================================================================================ o que a rua põe no chunk

	/**
	 * Os itens da rua da 3I que não são de um prédio (a conta pura do chunk de canto x0, z0; cada um decidido pela posição dele): os ABRIGOS
	 * (o foco do ponto em volta do banco, o lixo acumulado contra o vidro, a folha no vidro), os POSTES de luz inteiros (a folha presa no pé,
	 * contra o vento), as BARRICADAS dos moradores (os móveis grandes na pista: o contrato da 3R) e as BANCAS abertas e reviradas ou
	 * arrombadas (os jornais e as revistas em leque na calçada da frente: o gancho da 2R).
	 */
	public static List<Item> daRua(Rodovias rodovias, int x0, int z0) {
		List<Item> saida = new ArrayList<>();
		List<Trecho> trechos = rodovias.trechosPerto(x0 - 2, z0 - 2, x0 + 17, z0 + 17);
		List<Trecho> vias = new ArrayList<>();
		boolean temRua = false;
		for (Trecho t : trechos) {
			if (!t.ferrovia()) {
				vias.add(t);
				temRua |= t.rua();
			}
		}
		if (!temRua) {
			return saida;
		}
		Povoado cidade = cidadeEm(rodovias, x0 + 8, z0 + 8);
		if (cidade == null) {
			return saida;
		}
		int vento = vento(cidade.semente());
		Sinalizacao sinal = rodovias.sinalizacao(cidade);
		Set<Sinalizacao.Objeto> vistos = new HashSet<>();
		for (int cx = (x0 >> 4) - 1; cx <= (x0 >> 4) + 1; cx++) {
			for (int cz = (z0 >> 4) - 1; cz <= (z0 >> 4) + 1; cz++) {
				for (Sinalizacao.Objeto o : sinal.noChunk(cx, cz)) {
					if ((o.tipo() == Sinalizacao.Tipo.PONTO_METROPOLE || o.tipo() == Sinalizacao.Tipo.PONTO_VILA) && vistos.add(o)) {
						abrigo(o, cidade, vento, saida);
					}
				}
				for (Sinalizacao.Objeto o : sinal.parte2RNoChunk(cx, cz)) {
					if (o.tipo() == Sinalizacao.Tipo.ABRIGO_DE_ALVENARIA && vistos.add(o)) {
						abrigo(o, cidade, vento, saida);
					} else if (o.tipo() == Sinalizacao.Tipo.BANCA && vistos.add(o)) {
						banca(o, saida);
					}
				}
			}
		}
		postes(rodovias, vias, x0, z0, vento, saida);
		for (Bloqueios.Barricada b : rodovias.bloqueios(cidade).barricadas()) {
			barricada(rodovias, vias, b, x0, z0, saida);
		}
		List<Item> doChunk = new ArrayList<>();
		for (Item it : saida) {
			if (it.x() >= x0 && it.x() <= x0 + 15 && it.z() >= z0 && it.z() <= z0 + 15) {
				doChunk.add(it);
			}
		}
		return doChunk;
	}

	/**
	 * Um ABRIGO (o ponto da metrópole e o da vila, o abrigo de alvenaria da 2R): o FOCO DO PONTO (o lixo de quem esperava: de 1 a 3 copos,
	 * embalagens, o jornal esquecido, o guarda-chuva) nas células do chão em volta do banco; o LIXO ACUMULADO contra o vidro do fundo (o
	 * painel) ou a parede de alvenaria; a FOLHA PRESA no vidro, do lado contra o vento.
	 */
	static void abrigo(Sinalizacao.Objeto o, Povoado cidade, int vento, List<Item> saida) {
		Set<Long> dele = new HashSet<>();
		List<Sinalizacao.Bloco> bancos = new ArrayList<>();
		List<Sinalizacao.Bloco> paredes = new ArrayList<>();
		for (Sinalizacao.Bloco b : o.blocos()) {
			dele.add(chave(b.x(), b.z()));
			if (b.coisa() == Sinalizacao.Coisa.BANCO) {
				bancos.add(b);
			} else if (b.coisa() == Sinalizacao.Coisa.VIDRO_SUJO || b.coisa() == Sinalizacao.Coisa.VIDRO_QUEBRADO || b.coisa() == Sinalizacao.Coisa.PAREDE2R) {
				paredes.add(b);
			}
		}
		if (bancos.isEmpty()) {
			return;
		}
		Set<Long> usadas = new HashSet<>();
		boolean metropole = cidade.tipo() == Povoados.Tipo.METROPOLE;
		if (dado(o.x(), o.z(), 20) < (metropole ? FOCO_DO_PONTO_METROPOLE : FOCO_DO_PONTO_VILA)) {
			int quantos = 1 + (int) (dado(o.x(), o.z(), 21) * 3);
			int k = 0;
			for (Sinalizacao.Bloco b : bancos) {
				for (int d = 0; d < 4 && k < quantos; d++) {
					int x = b.x() + Comodos.DX[d];
					int z = b.z() + Comodos.DZ[d];
					if (dele.contains(chave(x, z)) || !usadas.add(chave(x, z)) || dado(x, z, 22) < 0.35) {
						continue;
					}
					double u = dado(x, z, 23);
					Mobilia m = u < 0.55 ? Mobilia.COPO_DESCARTAVEL : u < 0.75 ? Mobilia.EMBALAGEM_DE_COMIDA : u < 0.85 ? Mobilia.JORNAL_NO_CHAO
							: u < 0.95 ? Mobilia.GUARDA_CHUVA : Mobilia.OBJETO_PERDIDO;
					saida.add(new Item(x, b.y(), z, m, (int) (dado(x, z, 24) * 4), Mobilia.Estado.GASTO, LixoNasRuas.varianteDoDado(m, dado(x, z, 25)),
							Apoio.CHAO));
					k++;
				}
			}
		}
		int contra = (vento + 2) & 3;
		boolean acumulado = dado(o.x(), o.z(), 26) < ACUMULADO_NO_ABRIGO;
		boolean folha = dado(o.x(), o.z(), 27) < FOLHA_NO_VIDRO;
		for (Sinalizacao.Bloco b : paredes) {
			for (int d = 0; d < 4; d++) {
				int x = b.x() + Comodos.DX[d];
				int z = b.z() + Comodos.DZ[d];
				if (dele.contains(chave(x, z)) || usadas.contains(chave(x, z))) {
					continue;
				}
				boolean vidro = b.coisa() != Sinalizacao.Coisa.PAREDE2R;
				if (acumulado) {
					usadas.add(chave(x, z));
					saida.add(new Item(x, b.y(), z, Mobilia.LIXO_ACUMULADO, d, Mobilia.Estado.INTEIRO, vidro ? 3 : 1, vidro ? Apoio.PAINEL : Apoio.PAREDE));
					acumulado = false;
				} else if (folha && vidro && d == contra && b.coisa() == Sinalizacao.Coisa.VIDRO_SUJO) {
					usadas.add(chave(x, z));
					saida.add(new Item(x, b.y(), z, Mobilia.FOLHA_PRESA, d, Mobilia.Estado.GASTO, dado(x, z, 28) < 0.5 ? 0 : 1, Apoio.PAINEL));
					folha = false;
				}
			}
		}
		// a 4A (06/11/2026): a lixeira de aro ao lado do banco do ponto da avenida, depois dos daqui (fora das células deles)
		Rua4A.noAbrigo(o, cidade, dele, usadas, bancos, saida);
	}

	/** As FOLHAS PRESAS no pé dos postes de luz inteiros das ruas (FOLHA_NO_POSTE deles), do lado contra o vento, na calçada do mesmo topo. */
	static void postes(Rodovias rodovias, List<Trecho> vias, int x0, int z0, int vento, List<Item> saida) {
		int contra = (vento + 2) & 3;
		for (Trecho t : vias) {
			if (!t.rua()) {
				continue;
			}
			double espaco = PostesDeLuz.espaco(t);
			for (long k = 0; k * espaco < t.comprimento(); k++) {
				PostesDeLuz.Poste p = PostesDeLuz.daEstacao(t, rodovias.desgaste(), k);
				if (p == null || p.estado() != PostesDeLuz.Estado.INTEIRO || p.x() < x0 - 1 || p.x() > x0 + 16 || p.z() < z0 - 1 || p.z() > z0 + 16
						|| dado(t.semente(), k, 30) >= FOLHA_NO_POSTE) {
					continue;
				}
				int x = p.x() + Comodos.DX[contra];
				int z = p.z() + Comodos.DZ[contra];
				Leito l = Leito.em(vias, x, z);
				Leito doPoste = Leito.em(vias, p.x(), p.z());
				if (l == null || doPoste == null || l.faixa() != Leito.Faixa.CALCADA || !l.rua().rua()) {
					continue;
				}
				double topo = Mobiliar.topo(rodovias, l, x, z);
				double topoDoPoste = Mobiliar.topo(rodovias, doPoste, p.x(), p.z());
				if (Math.abs(topo - Math.rint(topo)) > 1e-6 || Math.abs(topo - topoDoPoste) > 1e-6) {
					continue;
				}
				saida.add(new Item(x, (int) Math.rint(topo), z, Mobilia.FOLHA_PRESA, contra, Mobilia.Estado.GASTO, dado(t.semente(), k, 31) < 0.6 ? 3 : 4,
						Apoio.POSTE));
			}
		}
	}

	/**
	 * Os MÓVEIS DA BARRICADA dos moradores (o contrato da 3R, Bloqueios.Barricada.moveis: {x, z, o rumo que atravessa a pista}; o "+3I"): o
	 * sofá, a geladeira, o guarda-roupa e o colchão na pista, atravessados, alguns tombados; o topo do asfalto pela conta (na meia-laje, o
	 * Mobiliar faz a laje dupla debaixo do móvel, como a 3R faz debaixo das peças dela).
	 */
	static void barricada(Rodovias rodovias, List<Trecho> vias, Bloqueios.Barricada b, int x0, int z0, List<Item> saida) {
		for (int[] m : b.moveis()) {
			if (m[0] < x0 || m[0] > x0 + 15 || m[1] < z0 || m[1] > z0 + 15) {
				continue;
			}
			Leito l = Leito.em(vias, m[0], m[1]);
			if (l == null) {
				continue;
			}
			double topo = Mobiliar.topo(rodovias, l, m[0], m[1]);
			double u = dado(m[0], m[1], 40);
			Mobilia qual = u < 0.35 ? Mobilia.SOFA : u < 0.60 ? Mobilia.GELADEIRA : u < 0.80 ? Mobilia.GUARDA_ROUPA : Mobilia.COLCHAO_NO_CHAO;
			double e = dado(m[0], m[1], 41);
			Mobilia.Estado est = qual.tomba && e < 0.35 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO;
			int rumo = (m[2] + (dado(m[0], m[1], 42) < 0.5 ? 0 : 2)) & 3;
			// o y do móvel: o bloco de cima do asfalto; na meia-laje (o topo com meio), o de cima da laje (que vira dupla no mundo)
			int y = (int) Math.ceil(topo - 1e-6);
			saida.add(new Item(m[0], y, m[1], qual, rumo, est, qual == Mobilia.COLCHAO_NO_CHAO ? (e < 0.5 ? 0 : 1) : 0, Apoio.CHAO));
		}
	}

	/**
	 * Os JORNAIS DA BANCA (o gancho da 2R, parte2R(Tipo.BANCA); o "+3I"): na aberta e revirada e na arrombada (JORNAIS_NA_BANCA delas), de 3
	 * a 6 jornais e revistas em leque na calçada da frente dela (a frente da fileira de baixo, até 2 de fundo; fora das células da banca).
	 */
	static void banca(Sinalizacao.Objeto o, List<Item> saida) {
		if (!(o.estado().startsWith("aberta") || o.estado().startsWith("arrombada")) || dado(o.x(), o.z(), 50) >= JORNAIS_NA_BANCA) {
			return;
		}
		Set<Long> dela = new HashSet<>();
		int y = Integer.MAX_VALUE;
		for (Sinalizacao.Bloco b : o.blocos()) {
			dela.add(chave(b.x(), b.z()));
			if (b.coisa() == Sinalizacao.Coisa.BANCA) {
				y = Math.min(y, b.y());
			}
		}
		int dx = Comodos.DX[o.rumo() & 3];
		int dz = Comodos.DZ[o.rumo() & 3];
		int lx = Comodos.DX[(o.rumo() + 1) & 3];
		int lz = Comodos.DZ[(o.rumo() + 1) & 3];
		int quantos = 3 + (int) (dado(o.x(), o.z(), 51) * 4);
		int k = 0;
		for (int fundo = 1; fundo <= 2 && k < quantos; fundo++) {
			for (int a = -2; a <= 2 && k < quantos; a++) {
				int x = o.x() + fundo * dx + a * lx;
				int z = o.z() + fundo * dz + a * lz;
				if (dela.contains(chave(x, z)) || dado(x, z, 52) < 0.35) {
					continue;
				}
				double u = dado(x, z, 53);
				Mobilia m = u < 0.40 ? Mobilia.JORNAL_NO_CHAO : u < 0.70 ? Mobilia.REVISTAS : u < 0.85 ? Mobilia.PILHA_DE_JORNAIS : Mobilia.JORNAL_ENROLADO;
				int v = m == Mobilia.JORNAL_NO_CHAO ? 1 + (int) (dado(x, z, 54) * 3) : m == Mobilia.REVISTAS ? (dado(x, z, 54) < 0.7 ? 0 : 2)
						: m == Mobilia.PILHA_DE_JORNAIS ? 1 : (int) (dado(x, z, 54) * 3);
				saida.add(new Item(x, y, z, m, (int) (dado(x, z, 55) * 4), Mobilia.Estado.GASTO, v, Apoio.CHAO));
				k++;
			}
		}
	}

	// ============================================================================================ no mundo

	/**
	 * A RUA DA 3I no chunk de canto (x0, z0) (chamado pelo LixoNasRuas.daCidade, o gancho da 1F): a TROCA dos sacos dos montes e dos focos
	 * pelo rasgado (SACO_RASGADO, pela posição), os itens dos prédios que encostam no chunk (a calçada da frente e os ganchos) e os da rua
	 * (daRua), cada um pelo apoio dele. Diz se mexeu em algo.
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias, List<LixoNasRuas.Lixo> montes) {
		if (!RegraDa3I.ativa()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		// a troca dos sacos pelo rasgado (o mesmo lugar, o mesmo rumo e o estado: só a peça muda)
		for (LixoNasRuas.Lixo l : montes) {
			int variante = rasgado(l);
			if (variante < 0) {
				continue;
			}
			double topo = Mobiliar.topo(rodovias, l.leito(), l.x(), l.z());
			if (Math.abs(topo - Math.rint(topo)) > 1e-6) {
				continue;
			}
			BlockState s = level.getBlockState(pos.set(l.x(), (int) Math.rint(topo), l.z()));
			if (s.getBlock() != BlocosDaDecoracao.bloco(l.mobilia())) {
				continue;
			}
			level.setBlock(pos, BlocosDaDecoracao.bloco(Mobilia.SACO_DE_LIXO_RASGADO).estado(l.rumo(), Mobilia.Estado.GASTO, variante), 2);
			fez = true;
		}
		Set<Long> veiculos = null;
		for (Item it : doChunk(rodovias, x0, z0)) {
			if (veiculos == null) {
				veiculos = Mobiliar.veiculos(rodovias, x0, z0);
			}
			fez |= por(level, pos, it, veiculos, x0, z0);
		}
		return fez;
	}

	/**
	 * Os itens da rua da 3I no chunk de canto (x0, z0), pela conta (o construir põe cada um pelo apoio dele): os da rua (daRua) e os dos
	 * prédios que encostam no chunk (a calçada da frente e os ganchos; o doPredio, guardado por prédio).
	 */
	static List<Item> doChunk(Rodovias rodovias, int x0, int z0) {
		List<Item> itens = new ArrayList<>(daRua(rodovias, x0, z0));
		for (Planta planta : rodovias.plantasPerto(x0 - 12, z0 - 12, x0 + 27, z0 + 27)) {
			for (Predio p : planta.predios()) {
				if (!p.encosta(x0 - 12, z0 - 12, x0 + 27, z0 + 27, 0)) {
					continue;
				}
				for (Item it : doPredio(rodovias, planta, p)) {
					if (it.x() >= x0 && it.x() <= x0 + 15 && it.z() >= z0 && it.z() <= z0 + 15) {
						itens.add(it);
					}
				}
			}
		}
		return itens;
	}

	/**
	 * O chunk SEM RUA (chamado pelo LixoNasRuas.daCidade, que sai antes sem ela): os ganchos dos prédios longe da rua (o miolo do parque e da
	 * praça, o presídio fora da cidade), só na cidade ou perto de um presídio (a conta barata antes). Diz se mexeu em algo.
	 */
	static boolean semRua(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa3I.ativa() || cidadeEm(rodovias, x0 + 8, z0 + 8) == null && rodovias.presidios().perto(x0, z0, x0 + 15, z0 + 15, 40).isEmpty()) {
			return false;
		}
		return construir(level, x0, z0, rodovias, List.of());
	}

	/**
	 * O saco do monte ou do foco que vira o rasgado no mundo (SACO_RASGADO, pela posição; o construir troca só onde o bloco é o saco e o
	 * topo é inteiro): a variante do rasgado, ou -1 (não é saco, ou fica inteiro). Público para o /dd decoracao3i achar o rasgado no mundo.
	 */
	public static int rasgado(LixoNasRuas.Lixo l) {
		if (l.mobilia() != Mobilia.SACO_DE_LIXO && l.mobilia() != Mobilia.SACOS_DE_LIXO || dado(l.x(), l.z(), 60) >= SACO_RASGADO) {
			return -1;
		}
		return varianteDoRasgado(l.mobilia(), l.x(), l.z());
	}

	/** A variante do saco rasgado pela posição: o rasgado de lado, o aberto pelo nó, o murcho (no saco); o grupo com um rasgado (nos sacos); a cor. */
	static int varianteDoRasgado(Mobilia de, int x, int z) {
		int cor = (int) (dado(x, z, 61) * 3);
		if (de == Mobilia.SACOS_DE_LIXO) {
			return 9 + cor;
		}
		double u = dado(x, z, 62);
		int forma = u < 0.55 ? 0 : u < 0.85 ? 1 : 2;
		return forma * 3 + cor;
	}

	/** Põe o item pelo apoio dele (o ar ali, fora dos veículos; o que segura conferido dentro do chunk: o de fora vale pela conta). */
	static boolean por(WorldGenLevel level, BlockPos.MutableBlockPos pos, Item it, Set<Long> veiculos, int x0, int z0) {
		pos.set(it.x(), it.y(), it.z());
		if (level.isOutsideBuildHeight(pos) || veiculos.contains(BlockPos.asLong(it.x(), it.y(), it.z())) || !level.getBlockState(pos).isAir()) {
			return false;
		}
		Direction frente = com.devilsden.decoracao.bloco.BlocoMovel.direcao(it.rumo());
		int bx = it.x() - frente.getStepX();
		int bz = it.z() - frente.getStepZ();
		boolean atrasNoChunk = bx >= x0 && bx <= x0 + 15 && bz >= z0 && bz <= z0 + 15;
		int variante = it.variante();
		boolean laje = false;
		if (it.apoio() != Apoio.TRONCO && it.apoio() != Apoio.CONCERTINA) {
			BlockState baixo = level.getBlockState(pos.set(it.x(), it.y() - 1, it.z()));
			if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
				// a barricada na pista de meia-laje: a laje de baixo vira dupla debaixo do móvel (o jeito da 3R)
				if (it.apoio() != Apoio.CHAO || !barricada(it) || !(baixo.getBlock() instanceof SlabBlock) || baixo.getValue(SlabBlock.TYPE) != SlabType.BOTTOM) {
					return false;
				}
				laje = true;
			}
		}
		switch (it.apoio()) {
			case PAREDE, CANTO -> {
				if (atrasNoChunk && !level.getBlockState(pos.set(bx, it.y(), bz)).isFaceSturdy(level, pos, frente)) {
					return false;
				}
				if (it.apoio() == Apoio.CANTO) {
					Direction lado = frente.getClockWise();
					int sx = it.x() + lado.getStepX();
					int sz = it.z() + lado.getStepZ();
					if (sx >= x0 && sx <= x0 + 15 && sz >= z0 && sz <= z0 + 15
							&& !level.getBlockState(pos.set(sx, it.y(), sz)).isFaceSturdy(level, pos, lado.getOpposite())) {
						return false;
					}
				}
			}
			case PAINEL, CONCERTINA -> {
				if (atrasNoChunk && !painelAtras(level.getBlockState(pos.set(bx, it.y(), bz)), frente)) {
					return false;
				}
			}
			case TRONCO -> {
				if (atrasNoChunk && level.getBlockState(pos.set(bx, it.y(), bz)).getBlock() != com.devilsden.terra.BlocosTerra.TRONCO_MORTO) {
					return false;
				}
			}
			case POSTE -> {
				if (atrasNoChunk && level.getBlockState(pos.set(bx, it.y(), bz)).getBlock() != com.devilsden.ruinas.BlocosRuinas.POSTE) {
					return false;
				}
			}
			default -> {
			}
		}
		if (it.mobilia().precisaDoDeCima()) {
			pos.set(it.x(), it.y() + 1, it.z());
			if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).isAir() || veiculos.contains(BlockPos.asLong(it.x(), it.y() + 1, it.z()))) {
				return false;
			}
		}
		if (it.mobilia() == Mobilia.LIXO_ACUMULADO) {
			String bioma = level.getBiome(pos.set(it.x(), it.y(), it.z())).unwrapKey().map(k -> k.location().getPath()).orElse("");
			variante = 4 * chaoDoBioma(bioma) + (variante & 3);
		}
		if (laje) {
			BlockState baixo = level.getBlockState(pos.set(it.x(), it.y() - 1, it.z()));
			level.setBlock(pos, baixo.setValue(SlabBlock.TYPE, SlabType.DOUBLE), 2);
		}
		level.setBlock(pos.set(it.x(), it.y(), it.z()), BlocosDaDecoracao.bloco(it.mobilia()).estado(it.rumo(), it.estado(), variante), 2);
		// a L1 da Alpha (20/11/2026; o integrador deu o ponto da barricada): a geladeira e o guarda-roupa de pé na pista guardam, com 20% (o T0
		// da casa de onde saíram), pelo sal próprio da L1 (nenhuma digital anda); o tombado fica vazio
		if (barricada(it)) {
			LootNosMoveis.gravar(level, pos.immutable(), it.mobilia(), it.estado(), variante, LootNosMoveis.NA_BARRICADA);
		}
		return true;
	}

	/** O item é um móvel grande da barricada (o único que faz a laje dupla debaixo de si)? */
	private static boolean barricada(Item it) {
		return it.mobilia() == Mobilia.SOFA || it.mobilia() == Mobilia.GELADEIRA || it.mobilia() == Mobilia.GUARDA_ROUPA
				|| it.mobilia() == Mobilia.COLCHAO_NO_CHAO;
	}

	/** O bloco de trás é um painel que segura a face (o alambrado, a grade, o portão de aço, a concertina; a vidraça do abrigo inteira ou trincada)? */
	static boolean painelAtras(BlockState s, Direction frente) {
		if (s.getBlock() instanceof IronBarsBlock) {
			return true;
		}
		if (s.getBlock() instanceof com.devilsden.ruinas.bloco.VidroQuebravel) {
			Direction.Axis eixo = s.getValue(com.devilsden.ruinas.bloco.VidroQuebravel.EIXO);
			com.devilsden.ruinas.bloco.VidroQuebravel.Estagio e = s.getValue(com.devilsden.ruinas.bloco.VidroQuebravel.ESTAGIO);
			// a placa corre perpendicular ao rumo do item (a face dela olha para ele)
			boolean deFrente = eixo == Direction.Axis.X ? frente.getAxis() == Direction.Axis.Z : frente.getAxis() == Direction.Axis.X;
			return deFrente && (e == com.devilsden.ruinas.bloco.VidroQuebravel.Estagio.INTEIRO || e == com.devilsden.ruinas.bloco.VidroQuebravel.Estagio.TRINCADO
					|| e == com.devilsden.ruinas.bloco.VidroQuebravel.Estagio.FURADO);
		}
		return false;
	}
}
