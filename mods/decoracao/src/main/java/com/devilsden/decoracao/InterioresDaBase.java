package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;

import com.devilsden.carros.Carro;
import com.devilsden.carros.NaBase;
import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.militar.BasesDoMundo;
import com.devilsden.ruinas.militar.DesenhosDaBase;
import com.devilsden.ruinas.militar.PlantaDaBase;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * OS INTERIORES DAS BASES MILITARES (a decoração parte 3, a frente 1F, 18/10/2026; a ficha MI 1; o plano: docs/design/estudos/decoracao3/
 * plano-onda1.md, 4.4), sem o jogo no miolo: a obra do núcleo (a Obra da PlantaDaBase, a mesma do pacote indústria) vira o Volume de cada
 * PARTE COM NOME do DesenhosDaBase (o retângulo dela com a margem de 1), o Comodos acha os cômodos e o nome da parte dá o ambiente:
 * <ul>
 * <li>"alojamento": o ALOJAMENTO nos dois andares (os beliches nas paredes compridas com o corredor no meio, o armário de aço entre um par e
 * outro, às vezes o armário de armas, a mesa, os miúdos dos soldados: a latinha, a revista, o jornal; o extintor e o relógio na parede);</li>
 * <li>"refeitorio": o térreo é o REFEITORIO de hoje; o andar de cima, a SALA_DE_RADIO (as mesas em fila com a giratória, o painel, o quadro
 * do mapa, o arquivo, às vezes o armário de armas);</li>
 * <li>"paiol": o PAIOL (os armários de armas, a porta-pallet, as caixas, os tambores, o extintor);</li>
 * <li>"hangar": a GARAGEM_MILITAR (a bancada, o compressor, os pneus, os macacos, os tambores; o veículo no meio fica livre);</li>
 * <li>"hangar_do_caca": o HANGAR_DO_CACA (só nas paredes: o caça fica no meio);</li>
 * <li>"torre_de_controle": a TORRE_DA_BASE (a cabine com os painéis; o fuste, 1 ou 2 coisas); a torre de vigia é a plataforma aberta: nada;</li>
 * <li>"guarita" (o nome que a reserva deu às guaritas da portaria): a GUARITA_MILITAR (1 ou 2 coisas).</li>
 * </ul>
 * Com os móveis de hoje (a lista: "na onda 1, com os móveis de hoje"; os novos da base entram nas ondas 2 a 4). O ARMÁRIO DE ARMAS ABERTO
 * (a resposta 2 do dono, 18/10/2026: "aberto ou fechado, com as armas visíveis"): o paiol tem o armário aberto em PAIOL_ABERTO deles; no
 * alojamento e na sala de rádio, cada armário em ARMARIO_ABERTO. O estado ABERTO é da 1D (o Mobilia.Estado): desde a costura da integração
 * da onda 1 (18/10/2026), o armário que a conta abre (abertos) sai aberto no mundo, com o desenho das armas da 1F. O prédio BOMBARDEADO (o marco "bombardeado" dentro da parte) tem o tombado e o gasto
 * no máximo. Sem dois blocos (a obra girada: a regra da indústria). Só lê a obra: as Ruínas não mudam. O sorteio é próprio (o SAL).
 */
public final class InterioresDaBase {
	/** O sal das bases por dentro (reservado no plano-onda1, a 1F; o sorteio próprio, à parte do da cidade e do da indústria). */
	static final long SAL = 0xBA5E_DEC0_3000_0001L;
	/** A altura do Volume (a torre de controle vai a 20; o teto a até 12 do último piso cabe). */
	static final int ALTURA = DesenhosDaBase.ALTURA + 2;
	/** A chance de o paiol ter o armário de armas aberto (a resposta 2 do dono; a proposta: 30 a 50% dos paióis). */
	static final double PAIOL_ABERTO = 0.40;
	/** A chance de cada armário de armas aberto no alojamento e na sala de rádio. */
	static final double ARMARIO_ABERTO = 0.25;
	/** As partes com nome que têm interior (o nome do DesenhosDaBase). */
	static final List<String> PARTES = List.of("alojamento", "refeitorio", "paiol", "hangar", "hangar_do_caca", "torre_de_controle", "guarita",
			// a casinha de comunicações ao pé do mastro das antenas (a frente 2B da decoração parte 3, 30/10/2026: a SALA_DE_RADIO)
			"sala_de_radio");

	/** Os ambientes de cada móvel novo da família (o Interiores.ONDE_DA_PARTE_3; o teste da 1F reprova o móvel fora da lista dele). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.LATINHA, EnumSet.of(Ambiente.ALOJAMENTO, Ambiente.SALA_DE_RADIO, Ambiente.TORRE_DA_BASE, Ambiente.GUARITA_MILITAR,
					Ambiente.GARAGEM_MILITAR),
			Mobilia.REVISTAS, EnumSet.of(Ambiente.ALOJAMENTO, Ambiente.GUARITA_MILITAR),
			Mobilia.JORNAL_ENROLADO, EnumSet.of(Ambiente.GUARITA_MILITAR, Ambiente.TORRE_DA_BASE));

	/**
	 * Os ambientes de cada móvel da FRENTE 2S nas bases (a onda 2, 30/10/2026; o Interiores.ONDE_DA_PARTE_3 junta; o teste da 2S reprova o
	 * móvel fora da lista dele): o baú de pé de cama no alojamento; o colchão arrastado e as folhas da partida às pressas; o entulho do paiol
	 * meio enterrado.
	 */
	static final Map<Mobilia, Set<Ambiente>> ONDE_DA_2S = Map.of(
			Mobilia.BAU_DE_PE_DE_CAMA, EnumSet.of(Ambiente.ALOJAMENTO),
			Mobilia.COLCHAO_NO_CHAO, EnumSet.of(Ambiente.ALOJAMENTO),
			Mobilia.PAPEIS_ESPALHADOS, EnumSet.of(Ambiente.ALOJAMENTO),
			Mobilia.ENTULHO_SOLTO, EnumSet.of(Ambiente.PAIOL));

	/** O sal da 2S nas bases (o sorteio próprio de cada cômodo, à parte do SAL de antes: os de antes não andam; único no SaisTest). */
	static final long SAL_DA_2S = 0xBA5E_DEC0_2500_0002L;
	/** A partida às pressas: 1 em 4 bases (o alojamento de um prédio só). */
	static final double PARTIDA = 0.25;
	/**
	 * O baú no pé de cada beliche (a ficha: 30 a 50% deles). ⛑ 30/10/2026, a medida: com 0,4, 20% dos beliches (a densidade do salão e o
	 * corredor livre recusam metade); com 0,65, a faixa.
	 */
	static final double BAU = 0.65;
	/** O beliche despencado (6 a 10% deles; até 25% no prédio bombardeado; nunca dois vizinhos). */
	static final double DESPENCADO = 0.08;
	static final double DESPENCADO_BOMBARDEADO = 0.25;

	/** O PAIOL da 2S: o arrombado (a porta no chão ou só torta: a leitura de dentro), o lacrado em ordem, o meio enterrado. */
	public enum Paiol {
		ARROMBADO, LACRADO, ENTERRADO
	}

	/**
	 * O bloco militar da 2B (as Ruínas) que a 2S empresta por dentro da base: os coturnos, o equipamento, os cunhetes, a caixa militar; e a
	 * TERRA do paiol meio enterrado (a coluna da rampa: a forma é a altura em meios blocos, de 1 a 4; a areia queimada da Terra e a laje de
	 * entulho das Ruínas na meia).
	 */
	public enum Militar {
		COTURNOS, EQUIPAMENTO, CUNHETES, CAIXA_MILITAR, TERRA
	}

	/** Um bloco militar emprestado (no quadro da obra, ou do mundo em noMundo): o lugar, qual, a forma (a do PecaComForma) e o rumo. */
	public record Emprestado(int x, int y, int z, Militar qual, int forma, int rumo) {
	}

	/** O estado ABERTO da 1D (o Mobilia.Estado; ligado na costura da integração da onda 1, 18/10/2026). */
	static final Mobilia.Estado ABERTO = Mobilia.Estado.ABERTO;

	private static final Map<Long, Mobiliada> GUARDADAS = new ConcurrentHashMap<>();
	private static final int GUARDADAS_MAX = 64;

	private InterioresDaBase() {
	}

	/** Um cômodo da base: a parte, o ambiente, o y do ar (no quadro da obra), o tamanho, o meio (u, v da obra), se é do prédio bombardeado. */
	public record ComodoDaBase(String parte, Ambiente ambiente, int y, int tamanho, double u, double v, boolean bombardeado, int moveis) {
	}

	/**
	 * A base mobiliada: os móveis (no quadro da obra, ou do mundo em noMundo), o ambiente de cada um (na mesma ordem), os cômodos e as chaves
	 * dos armários de armas abertos.
	 */
	public record Mobiliada(List<Interiores.Movel> moveis, List<Ambiente> ambientes, List<ComodoDaBase> comodos, Set<Long> abertos,
			List<Emprestado> militares, Paiol paiol, boolean partida) {
		/** A base mobiliada sem a 2S (os de antes: nenhum emprestado, o paiol de hoje, sem a partida). */
		public Mobiliada(List<Interiores.Movel> moveis, List<Ambiente> ambientes, List<ComodoDaBase> comodos, Set<Long> abertos) {
			this(moveis, ambientes, comodos, abertos, List.of(), null, false);
		}

		/** O armário de armas da célula está aberto? */
		public boolean aberto(Interiores.Movel m) {
			return m.mobilia() == Mobilia.ARMARIO_DE_ARMAS && this.abertos.contains(chave(m.x(), m.y(), m.z()));
		}
	}

	static long chave(int x, int y, int z) {
		return ((long) x << 40) ^ ((long) (y & 0xFFFFF) << 20) ^ (z & 0xFFFFF);
	}

	/** O ambiente da parte com nome, pelo y do ar do cômodo (o térreo é o 1) e pelo tamanho. */
	static Ambiente doNome(String nome, int y, int n) {
		if (n < 2) {
			return Ambiente.NENHUM;
		}
		return switch (nome) {
			case "alojamento" -> n < 6 ? Ambiente.NENHUM : Ambiente.ALOJAMENTO;
			case "refeitorio" -> n < 6 ? Ambiente.NENHUM : y <= 1 ? Ambiente.REFEITORIO : Ambiente.SALA_DE_RADIO;
			case "paiol" -> Ambiente.PAIOL;
			case "hangar" -> n < 12 ? Ambiente.NENHUM : Ambiente.GARAGEM_MILITAR;
			case "hangar_do_caca" -> n < 12 ? Ambiente.NENHUM : Ambiente.HANGAR_DO_CACA;
			// a torre de controle: o fuste (3 x 3) e a cabine (no y 12); o anel debaixo da laje da cabine, do lado de fora do fuste, não
			case "torre_de_controle" -> n < 4 || y <= 1 && n > 12 ? Ambiente.NENHUM : Ambiente.TORRE_DA_BASE;
			case "guarita" -> Ambiente.GUARITA_MILITAR;
			case "sala_de_radio" -> n < 6 ? Ambiente.NENHUM : Ambiente.SALA_DE_RADIO;
			default -> Ambiente.NENHUM;
		};
	}

	/**
	 * A peça do Volume para o material da obra da base (a do InterioresDaIndustria) e, a mais, a LAJE no concreto com o ar em cima fora do y
	 * múltiplo de 4 (o piso da cabine da torre de controle, no y 11): o Comodos só acha o cômodo com o piso firme.
	 */
	static Peca peca(Material m, int y, boolean arEmCima) {
		Peca p = InterioresDaIndustria.peca(m, y);
		return y > 0 && arEmCima && p == Peca.CONCRETO ? Peca.LAJE : p;
	}

	/** O Volume do retângulo (u0, v0)-(u1, v1) da obra (inclusivo; o fora da obra é o ar), no quadro local (x = u - u0, z = v - v0). */
	static Volume volume(Obra.Pronta o, int u0, int v0, int u1, int v1) {
		Volume v = new Volume(u1 - u0 + 1, ALTURA, v1 - v0 + 1);
		for (int u = u0; u <= u1; u++) {
			for (int w = v0; w <= v1; w++) {
				for (int y = 0; y < ALTURA; y++) {
					v.por(u - u0, y, w - v0, Peca.AR);
				}
				if (u < 0 || w < 0 || u >= o.lu() || w >= o.lv()) {
					continue;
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
					v.por(u - u0, y, w - v0, peca(o.em(u, y, w), y, !o.em(u, y + 1, w).solido()));
				}
			}
		}
		return v;
	}

	/** O raio (blocos) do veículo pedido pelo desenho, que fica livre no cômodo (o comprido dele pela metade, com folga). */
	static double raioDoVeiculo(String tipo) {
		return switch (tipo) {
			case "CACA" -> 7;
			case "HELICOPTERO" -> 6.5;
			case "CAMINHAO_MILITAR", "BLINDADO" -> 4.5;
			case "TRANSPORTE" -> 0;
			default -> 3.5;
		};
	}

	/** A base desenhada mobiliada, no quadro da OBRA (x = u, y, z = v), pela semente da base e pelo estado. */
	public static Mobiliada local(DesenhosDaBase.Desenho d, long semente, double estado) {
		Obra.Pronta o = d.obra();
		List<Interiores.Movel> moveis = new ArrayList<>();
		List<Ambiente> ambientes = new ArrayList<>();
		List<ComodoDaBase> comodos = new ArrayList<>();
		Set<Long> abertos = new HashSet<>();
		double[] bomba = null;
		for (DesenhosDaBase.Marco k : d.marcos()) {
			if (k.nome().equals("bombardeado")) {
				bomba = new double[] {k.u(), k.v()};
			}
		}
		List<DesenhosDaBase.Parte> partes = d.partes();
		// a onda 2 (a frente 2S, 30/10/2026): o paiol da base e a partida às pressas (um alojamento: o primeiro), pela semente da base e o
		// sal da 2S (os sorteios de antes não andam)
		boolean dois = RegraDa2S.ativa();
		List<Emprestado> militares = new ArrayList<>();
		Paiol paiol = dois ? paiolDe(semente) : null;
		int partida = -1;
		boolean soOTerreo = dado2S(semente, 0x9A27_0002L) < 0.5;
		if (dois && dado2S(semente, 0x9A27_0001L) < PARTIDA) {
			for (int k = 0; k < partes.size() && partida < 0; k++) {
				partida = partes.get(k).nome().equals("alojamento") ? k : -1;
			}
		}
		for (int indice = 0; indice < partes.size(); indice++) {
			DesenhosDaBase.Parte parte = partes.get(indice);
			if (!PARTES.contains(parte.nome())) {
				continue;
			}
			int u0 = parte.u0() - 1;
			int v0 = parte.v0() - 1;
			int u1 = parte.u1() + 1;
			int v1 = parte.v1() + 1;
			Volume vol = volume(o, u0, v0, u1, v1);
			List<Comodo> doVolume = Comodos.de(vol);
			boolean bombardeado = bomba != null && bomba[0] >= parte.u0() && bomba[0] <= parte.u1() + 1 && bomba[1] >= parte.v0() && bomba[1] <= parte.v1() + 1;
			double estadoDaParte = bombardeado ? 0 : estado;
			SplittableRandom r = new SplittableRandom(Povoados.mistura(semente ^ SAL ^ (indice + 1) * 0x9E3779B97F4A7C15L ^ parte.nome().hashCode()));
			for (Comodo c : doVolume) {
				Ambiente a = doNome(parte.nome(), c.y, c.tamanho());
				if (a == Ambiente.NENHUM) {
					continue;
				}
				// o veículo do desenho (o caça no hangar dele, o da garagem) fica livre: as células perto do meio dele são reservadas
				for (DesenhosDaBase.Veiculo vei : d.veiculos()) {
					double raio = raioDoVeiculo(vei.tipo());
					for (int i : c.celulas) {
						double du = u0 + i % c.largura + 0.5 - vei.u();
						double dv = v0 + i / c.largura + 0.5 - vei.v();
						if (raio > 0 && du * du + dv * dv <= raio * raio) {
							c.reservada[i] = true;
						}
					}
				}
				Interiores.Arranjo arr = new Interiores.Arranjo(c, estadoDaParte, false, r, Predio.Frente.NORTE, a);
				arr.semDuplo = true;
				Interiores.mobiliar(arr, a);
				List<Interiores.Movel> deParede = paredes(arr, vol, a, r);
				// a onda 2 (a frente 2S): no alojamento, a roupa de cama, o despencado, o baú no pé e a partida às pressas; no paiol, o
				// arrombado, o lacrado e o enterrado; com o sorteio da 2S (o r de antes não anda)
				List<int[]> deles = new ArrayList<>();
				if (dois && (a == Ambiente.ALOJAMENTO || a == Ambiente.PAIOL)) {
					SplittableRandom q2 = new SplittableRandom(Povoados.mistura(semente ^ SAL_DA_2S ^ (indice + 1) * 0x9E3779B97F4A7C15L
							^ ((long) c.y << 32 ^ c.celulas[0]) * 0x2545_F491_4F6C_DD1DL));
					Interiores.Arranjo q = new Interiores.Arranjo(arr, q2);
					if (a == Ambiente.ALOJAMENTO) {
						alojamento2S(q, bombardeado, indice == partida && (!soOTerreo || c.y <= 1), deles);
					} else {
						paiol2S(q, paiol, deles);
					}
					for (int[] e : deles) {
						militares.add(new Emprestado(u0 + e[0], c.y, v0 + e[1], Militar.values()[e[2]], e[3], e[4]));
					}
				}
				// a onda 4 (a frente 4A, 06/11/2026): o caldeirão do refeitório, a plataforma e o macaco do hangar e da garagem, o console da torre e
				// da sala de rádio, a central militar, o armário do soldado e o baú de madeira crua, com o sorteio da 4A (o r de antes e o da 2S
				// não andam; os de parede ficam como estão)
				if (RegraDa4A.ativa()) {
					java.util.Set<Integer> comParede = new HashSet<>();
					for (Interiores.Movel m : deParede) {
						comParede.add(m.z() * c.largura + m.x());
					}
					// e as células dos militares da 2S (os coturnos, o equipamento, as caixas: o bloco das Ruínas no chão, fora do Arranjo)
					for (int[] e : deles) {
						comParede.add(e[1] * c.largura + e[0]);
					}
					Base4A.noComodo(new Interiores.Arranjo(arr, Base4A.sorteio(semente, indice, c)), vol, a, comParede);
				}
				// a onda 4 (a frente 4D, 13/11/2026): o carrinho do bandejão no refeitório, com o sorteio da 4D (os de antes não andam)
				if (RegraDa4D.ativa() && a == Ambiente.REFEITORIO) {
					java.util.Set<Integer> comParede = new HashSet<>();
					for (Interiores.Movel m : deParede) {
						comParede.add(m.z() * c.largura + m.x());
					}
					for (int[] e : deles) {
						comParede.add(e[1] * c.largura + e[0]);
					}
					Interiores4D.naBase(arr, vol, a, comParede, semente, indice);
				}
				int antes = moveis.size();
				double su = 0;
				double sv = 0;
				for (int i : c.celulas) {
					su += u0 + i % c.largura + 0.5;
					sv += v0 + i / c.largura + 0.5;
					if (arr.ocupa[i] == null) {
						continue;
					}
					int x = u0 + i % c.largura;
					int z = v0 + i / c.largura;
					int variante = arr.variante[i] != 0 ? arr.variante[i] : varianteDoMiudo(arr.ocupa[i], semente, x, c.y, z);
					moveis.add(new Interiores.Movel(x, c.y, z, arr.ocupa[i], arr.rumo[i], arr.estado[i], false, variante));
				}
				for (Interiores.Movel m : deParede) {
					moveis.add(new Interiores.Movel(u0 + m.x(), c.y, v0 + m.z(), m.mobilia(), m.rumo(), m.estado(), false, m.variante()));
				}
				if (bombardeado) {
					// o prédio bombardeado: nada inteiro (o gasto e o tombado no máximo)
					for (int k = antes; k < moveis.size(); k++) {
						Interiores.Movel m = moveis.get(k);
						if (m.estado() == Mobilia.Estado.INTEIRO) {
							moveis.set(k, new Interiores.Movel(m.x(), m.y(), m.z(), m.mobilia(), m.rumo(), Mobilia.Estado.GASTO, false, m.variante()));
						}
					}
				}
				while (ambientes.size() < moveis.size()) {
					ambientes.add(a);
				}
				// o armário de armas aberto: no paiol, o do sorteio do cômodo (um deles, ou todos com a metade da chance); no alojamento e na
				// sala de rádio, cada um pelo dele
				List<Interiores.Movel> armarios = new ArrayList<>();
				for (Interiores.Movel m : moveis.subList(antes, moveis.size())) {
					if (m.mobilia() == Mobilia.ARMARIO_DE_ARMAS) {
						armarios.add(m);
					}
				}
				if (a == Ambiente.PAIOL && !armarios.isEmpty() && r.nextDouble() < PAIOL_ABERTO) {
					boolean todos = r.nextDouble() < 0.5;
					int um = r.nextInt(armarios.size());
					for (int k = 0; k < armarios.size(); k++) {
						if (todos || k == um) {
							abertos.add(chave(armarios.get(k).x(), armarios.get(k).y(), armarios.get(k).z()));
						}
					}
				} else if (a == Ambiente.ALOJAMENTO || a == Ambiente.SALA_DE_RADIO) {
					for (Interiores.Movel m : armarios) {
						if (r.nextDouble() < ARMARIO_ABERTO) {
							abertos.add(chave(m.x(), m.y(), m.z()));
						}
					}
				}
				// a 2S: na partida às pressas, os armários de armas do alojamento abertos (as armas à mostra: o desenho da 1F)
				if (dois && a == Ambiente.ALOJAMENTO && indice == partida && (!soOTerreo || c.y <= 1)) {
					for (Interiores.Movel m : armarios) {
						abertos.add(chave(m.x(), m.y(), m.z()));
					}
				}
				// a 2S: o paiol lacrado tem os armários de armas fechados, em ordem (depois do sorteio de antes; o arrombado fica com o aberto
				// da 1F, de 30 a 50% dos paióis: o saque dele é contado pelas caixas e pelos cunhetes)
				if (dois && a == Ambiente.PAIOL && paiol == Paiol.LACRADO) {
					for (Interiores.Movel m : armarios) {
						abertos.remove(chave(m.x(), m.y(), m.z()));
					}
				}
				comodos.add(new ComodoDaBase(parte.nome(), a, c.y, c.tamanho(), su / c.tamanho(), sv / c.tamanho(), bombardeado, moveis.size() - antes));
			}
		}
		if (!dois) {
			return new Mobiliada(List.copyOf(moveis), List.copyOf(ambientes), List.copyOf(comodos), Set.copyOf(abertos));
		}
		return new Mobiliada(List.copyOf(moveis), List.copyOf(ambientes), List.copyOf(comodos), Set.copyOf(abertos), List.copyOf(militares), paiol,
				partida >= 0);
	}

	/** Um dado da 2S pela semente da base (a chave diz qual). */
	static double dado2S(long semente, long chave) {
		return (Povoados.mistura(semente ^ SAL_DA_2S ^ chave * 0x9E3779B97F4A7C15L) >>> 11) * 0x1.0p-53;
	}

	/** O PAIOL da base (a ficha MI 19): o arrombado em 75% (a porta no chão ou só torta), o lacrado em 15%, o meio enterrado em 10%. */
	static Paiol paiolDe(long semente) {
		double u = dado2S(semente, 0x9A10_0001L);
		return u < 0.75 ? Paiol.ARROMBADO : u < 0.90 ? Paiol.LACRADO : Paiol.ENTERRADO;
	}

	/**
	 * O ALOJAMENTO DA 2S (as fichas MI 2, 5 e 7), no Arranjo do cômodo com o sorteio da 2S: a ROUPA DE CAMA de cada beliche (o arrumado com o
	 * cobertor oliva 35%, o colchão enrolado no estrado nu 25%, o desfeito 30%, o de antes 10%), o DESPENCADO (8%; 25% no bombardeado; nunca
	 * dois vizinhos), o BAÚ no pé de 40% dos beliches (fechado; aberto 25%; arrombado 15%); e, na PARTIDA ÀS PRESSAS, os beliches desfeitos
	 * (70%), os armários e os baús abertos, a cadeira tombada, as folhas em 20 a 40% do chão livre, os coturnos e o equipamento largados no
	 * corredor (as Ruínas: 'deles' recebe {x, z, o Militar, a forma, o rumo}), os capacetes em fila perto da porta (40%) e o colchão arrastado
	 * até a porta (30%).
	 */
	static void alojamento2S(Interiores.Arranjo q, boolean bombardeado, boolean partida, List<int[]> deles) {
		SplittableRandom r = q.r;
		Comodo c = q.c;
		List<Integer> beliches = new ArrayList<>();
		for (int i : c.celulas) {
			if (q.ocupa[i] == Mobilia.BELICHE) {
				beliches.add(i);
			}
		}
		Set<Integer> despencados = new HashSet<>();
		for (int i : beliches) {
			double u = r.nextDouble();
			int v = partida ? (u < 0.7 ? 3 : u < 0.85 ? 2 : 1) : u < 0.35 ? 1 : u < 0.6 ? 2 : u < 0.9 ? 3 : 0;
			boolean vizinho = false;
			for (int k = 0; k < 4; k++) {
				int x = i % q.w + Comodos.DX[k];
				int z = i / q.w + Comodos.DZ[k];
				vizinho |= c.contem(x, z) && despencados.contains(z * q.w + x);
			}
			if (!vizinho && r.nextDouble() < (bombardeado ? DESPENCADO_BOMBARDEADO : DESPENCADO)) {
				v = 4;
				despencados.add(i);
			}
			q.variante[i] = v;
		}
		for (int i : beliches) {
			if (q.variante[i] == 4 || r.nextDouble() >= BAU) {
				continue;
			}
			int f = q.rumo[i];
			int x = i % q.w + Comodos.DX[f];
			int z = i / q.w + Comodos.DZ[f];
			if (q.por(x, z, Mobilia.BAU_DE_PE_DE_CAMA, f)) {
				int j = z * q.w + x;
				double u = r.nextDouble();
				if (q.estado[j] != Mobilia.Estado.TOMBADO) {
					q.estado[j] = partida || u < 0.25 ? Mobilia.Estado.ABERTO : u < 0.40 ? Mobilia.Estado.QUEBRADO : q.estado[j];
				}
			}
		}
		if (!partida) {
			return;
		}
		for (int i : c.celulas) {
			if (q.ocupa[i] == Mobilia.ARMARIO_DE_ACO && r.nextDouble() < 0.8) {
				q.estado[i] = Mobilia.Estado.ABERTO;
			} else if (q.ocupa[i] == Mobilia.CADEIRA_DE_MADEIRA && r.nextDouble() < 0.6) {
				q.estado[i] = Mobilia.Estado.TOMBADO;
			}
		}
		int[] dist = q.distancias();
		Set<Integer> usadas = new HashSet<>();
		// os capacetes em fila no chão perto da porta (o equipamento, as formas 3 e 4: de boca para cima, de lado com a rede)
		if (r.nextDouble() < 0.4) {
			int postos = 0;
			for (int i : c.celulas) {
				if (postos >= 2 + r.nextInt(3)) {
					break;
				}
				if (dist[i] >= 1 && dist[i] <= 2 && q.livre(i % q.w, i / q.w) && usadas.add(i)) {
					deles.add(new int[] {i % q.w, i / q.w, Militar.EQUIPAMENTO.ordinal(), r.nextDouble() < 0.6 ? 3 : 4, r.nextInt(4)});
					postos++;
				}
			}
		}
		// o colchão arrastado até a porta, barrando por dentro (o 1D: largado ou dobrado)
		if (r.nextDouble() < 0.3) {
			for (int i : c.celulas) {
				if (dist[i] == 1 && !usadas.contains(i) && q.por(i % q.w, i / q.w, Mobilia.COLCHAO_NO_CHAO, r.nextInt(4))) {
					q.variante[i] = r.nextDouble() < 0.7 ? 0 : 1;
					usadas.add(i);
					break;
				}
			}
		}
		// os coturnos (um pé só aqui e ali) e as mochilas e os sacos de lona largados no caminho
		for (int k = 3 + r.nextInt(4); k > 0; k--) {
			for (int t = 0; t < 8; t++) {
				int i = c.celulas[r.nextInt(c.celulas.length)];
				if (!q.livre(i % q.w, i / q.w) || !usadas.add(i)) {
					continue;
				}
				boolean coturno = r.nextDouble() < 0.5;
				int forma = coturno ? (r.nextDouble() < 0.4 ? 3 : r.nextDouble() < 0.5 ? 1 : 2) : (r.nextDouble() < 0.5 ? 1 : 2);
				deles.add(new int[] {i % q.w, i / q.w, (coturno ? Militar.COTURNOS : Militar.EQUIPAMENTO).ordinal(), forma, r.nextInt(4)});
				break;
			}
		}
		// as folhas espalhadas em 20 a 40% do chão livre
		double fracao = 0.2 + 0.2 * r.nextDouble();
		for (int i : c.celulas) {
			if (!usadas.contains(i) && q.livre(i % q.w, i / q.w) && r.nextDouble() < fracao) {
				q.por(i % q.w, i / q.w, Mobilia.PAPEIS_ESPALHADOS, r.nextInt(4));
			}
		}
	}

	/**
	 * O PAIOL DA 2S (a ficha MI 19), no Arranjo do cômodo com o sorteio da 2S: o ARROMBADO (as caixas de papelão e os engradados tombados,
	 * as caixas militares abertas, arrombadas e desmanchadas e os cunhetes abertos espalhados: as Ruínas, 'deles'), o LACRADO (tudo em ordem:
	 * nada tombado, as caixas militares fechadas em fila na parede, os cunhetes empilhados) e o MEIO ENTERRADO (o entulho e o lixo da terra
	 * que entrou pela porta até 1/3 do chão, a caixa desmanchada).
	 */
	static void paiol2S(Interiores.Arranjo q, Paiol estado, List<int[]> deles) {
		SplittableRandom r = q.r;
		Comodo c = q.c;
		Set<Integer> usadas = new HashSet<>();
		switch (estado) {
			case ARROMBADO -> {
				for (int i : c.celulas) {
					if ((q.ocupa[i] == Mobilia.CAIXA_DE_PAPELAO && r.nextDouble() < 0.6 || q.ocupa[i] == Mobilia.ENGRADADOS && r.nextDouble() < 0.4)
							&& q.ocupa[i].tomba) {
						q.estado[i] = Mobilia.Estado.TOMBADO;
					}
				}
				soltos(q, r, usadas, deles, Militar.CAIXA_MILITAR, 2 + r.nextInt(3), new int[] {1, 2, 3, 4});
				soltos(q, r, usadas, deles, Militar.CUNHETES, 2 + r.nextInt(3), new int[] {2, 3, 4});
			}
			case LACRADO -> {
				for (int i : c.celulas) {
					if (q.ocupa[i] != null && q.estado[i] == Mobilia.Estado.TOMBADO) {
						q.estado[i] = Mobilia.Estado.GASTO;
					}
				}
				List<int[]> encostos = q.encostos(false);
				int caixas = 3 + r.nextInt(3);
				int cunhetes = 2 + r.nextInt(2);
				for (int[] e : encostos) {
					int i = e[1] * q.w + e[0];
					if (caixas + cunhetes == 0 || !usadas.add(i)) {
						continue;
					}
					if (caixas > 0) {
						deles.add(new int[] {e[0], e[1], Militar.CAIXA_MILITAR.ordinal(), 0, e[2]});
						caixas--;
					} else {
						deles.add(new int[] {e[0], e[1], Militar.CUNHETES.ordinal(), 0, e[2]});
						cunhetes--;
					}
				}
			}
			case ENTERRADO -> {
				int[] dist = q.distancias();
				List<Integer> perto = new ArrayList<>();
				for (int i : c.celulas) {
					if (dist[i] >= 0) {
						perto.add(i);
					}
				}
				if (perto.isEmpty()) {
					// o cômodo da base não marca a entrada (as fotos de 31/10/2026, d3-2s-b e d3-2s-d: o paiol meio enterrado saía sem a
					// terra): ela entra por um lado sorteado, e o terço mais perto dessa beira fica com o entulho e o lixo
					int minX = Integer.MAX_VALUE;
					int maxX = Integer.MIN_VALUE;
					int minZ = Integer.MAX_VALUE;
					int maxZ = Integer.MIN_VALUE;
					for (int i : c.celulas) {
						minX = Math.min(minX, i % q.w);
						maxX = Math.max(maxX, i % q.w);
						minZ = Math.min(minZ, i / q.w);
						maxZ = Math.max(maxZ, i / q.w);
					}
					int lado = r.nextInt(4);
					int[] beira = {minZ, maxX, maxZ, minX};
					for (int i : c.celulas) {
						perto.add(i);
						dist[i] = Math.abs((lado % 2 == 0 ? i / q.w : i % q.w) - beira[lado]);
					}
				}
				perto.sort(java.util.Comparator.comparingInt(i -> dist[i]));
				// a RAMPA de terra (a revisão do integrador, 31/10/2026: o entulho miúdo sozinho lia como paiol bagunçado, não meio enterrado):
				// a areia queimada do ermo alta na beira (2 blocos) e descendo até ~1/3 do fundo do chão, em meios blocos (a laje de entulho
				// na meia), só nas células livres de móvel; depois dela, o pé da rampa com o entulho solto e o lixo
				int fundo = 1;
				for (int i : c.celulas) {
					fundo = Math.max(fundo, dist[i] + 1);
				}
				int rampa = Math.max(2, (fundo + 2) / 3);
				for (int i : perto) {
					int d = dist[i];
					int x = i % q.w;
					int z = i / q.w;
					if (d < rampa) {
						int meios = Math.max(1, 4 - d * 4 / rampa - (r.nextDouble() < 0.3 ? 1 : 0));
						if (q.livre(x, z) && usadas.add(i)) {
							deles.add(new int[] {x, z, Militar.TERRA.ordinal(), meios, 0});
						}
					} else if (d < rampa + 2 && r.nextDouble() < 0.6) {
						if (!q.por(x, z, r.nextDouble() < 0.55 ? Mobilia.ENTULHO_SOLTO : Mobilia.LIXO_ESPALHADO, r.nextInt(4))) {
							q.por(x, z, Mobilia.LIXO_ESPALHADO, r.nextInt(4));
						}
					}
				}
				soltos(q, r, usadas, deles, Militar.CAIXA_MILITAR, 1 + r.nextInt(2), new int[] {4});
			}
		}
	}

	/** 'quantos' blocos militares soltos nas células livres, cada um com uma das formas dadas. */
	private static void soltos(Interiores.Arranjo q, SplittableRandom r, Set<Integer> usadas, List<int[]> deles, Militar qual, int quantos, int[] formas) {
		for (int k = quantos; k > 0; k--) {
			for (int t = 0; t < 8; t++) {
				int i = q.c.celulas[r.nextInt(q.c.celulas.length)];
				if (q.livre(i % q.w, i / q.w) && usadas.add(i)) {
					deles.add(new int[] {i % q.w, i / q.w, qual.ordinal(), formas[r.nextInt(formas.length)], r.nextInt(4)});
					break;
				}
			}
		}
	}

	/** O bloco militar da 2B (as Ruínas) do emprestado, virado e com a forma. */
	static net.minecraft.world.level.block.state.BlockState militar(Emprestado e) {
		if (e.qual() == Militar.TERRA) {
			return com.devilsden.terra.BlocosTerra.AREIA_QUEIMADA.defaultBlockState();
		}
		net.minecraft.world.level.block.Block b = switch (e.qual()) {
			case COTURNOS -> com.devilsden.ruinas.BlocosMilitares.COTURNOS;
			case EQUIPAMENTO -> com.devilsden.ruinas.BlocosMilitares.EQUIPAMENTO_DE_SOLDADO;
			case CUNHETES -> com.devilsden.ruinas.BlocosMilitares.CUNHETES_VAZIOS;
			case CAIXA_MILITAR -> com.devilsden.ruinas.BlocosMilitares.CAIXA_MILITAR;
			case TERRA -> com.devilsden.terra.BlocosTerra.AREIA_QUEIMADA;
		};
		return b.defaultBlockState().setValue(com.devilsden.ruinas.bloco.PecaComForma.FACING, com.devilsden.decoracao.bloco.BlocoMovel.direcao(e.rumo()))
				.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, e.forma());
	}

	/**
	 * A variante desenhada do miúdo da 1F no cômodo da base (a latinha, a PET, o jornal no chão, o enrolado, as revistas: os pesos da rua,
	 * LixoNasRuas.varianteDoDado), pela semente da base e pela célula (a revisão da 1F, 18/10/2026: sem ela, toda latinha das bases era a
	 * vermelha deitada, toda revista o leque). A conta pura, fora do sorteio do cômodo: o resto da base sai igual. 0 no que não tem variante.
	 */
	static int varianteDoMiudo(Mobilia m, long semente, int x, int y, int z) {
		long h = Povoados.mistura(semente ^ SAL ^ chave(x, y, z) * 0x9E3779B97F4A7C15L ^ 0x7A1A_0001L);
		return LixoNasRuas.varianteDoDado(m, (h >>> 11) * 0x1.0p-53);
	}

	/**
	 * Os DE PAREDE da base (o extintor e o relógio de hoje, no bloco de cima do piso, encostados): só na célula livre do chão com a parede de
	 * verdade (encostável) atrás, no Volume, também no bloco de cima (a janela começa ali nos prédios da base). No quadro do Volume.
	 */
	static List<Interiores.Movel> paredes(Interiores.Arranjo a, Volume v, Ambiente amb, SplittableRandom r) {
		double extintor = switch (amb) {
			case ALOJAMENTO, PAIOL, GARAGEM_MILITAR, HANGAR_DO_CACA, SALA_DE_RADIO -> 0.5;
			case TORRE_DA_BASE -> 0.25;
			default -> 0;
		};
		double relogio = amb == Ambiente.ALOJAMENTO || amb == Ambiente.SALA_DE_RADIO ? 0.4 : 0;
		List<Interiores.Movel> saida = new ArrayList<>();
		Set<Integer> usadas = new HashSet<>();
		for (Mobilia m : new Mobilia[] {Mobilia.EXTINTOR, Mobilia.RELOGIO_DE_PAREDE}) {
			if (r.nextDouble() >= (m == Mobilia.EXTINTOR ? extintor : relogio)) {
				continue;
			}
			List<int[]> lugares = new ArrayList<>();
			for (int i : a.c.celulas) {
				int x = i % a.w;
				int z = i / a.w;
				if (a.c.reservada[i] || usadas.contains(i) || a.ocupa[i] != null && (a.ocupa[i].passaDoBloco() || a.ocupa[i].naParede())) {
					continue;
				}
				for (int k = 0; k < 4; k++) {
					if ((a.c.paredes[i] & (1 << k)) != 0 && Comodos.encostavel(v.em(x + Comodos.DX[k], a.c.y + 1, z + Comodos.DZ[k]))
							&& !v.em(x, a.c.y + 1, z).solida()) {
						lugares.add(new int[] {i, (k + 2) & 3});
					}
				}
			}
			if (lugares.isEmpty()) {
				continue;
			}
			int[] e = lugares.get(r.nextInt(lugares.size()));
			usadas.add(e[0]);
			saida.add(new Interiores.Movel(e[0] % a.w, a.c.y, e[0] / a.w, m, e[1], a.sortear(m) == Mobilia.Estado.INTEIRO ? Mobilia.Estado.INTEIRO
					: Mobilia.Estado.GASTO, false, 0));
		}
		return saida;
	}

	/** A base mobiliada no quadro do MUNDO (o y do chão da colocada mais o y local; o rumo girado pela frente dela). */
	public static Mobiliada noMundo(PlantaDaBase p) {
		return noMundo(p.obra(), p.desenho(), Povoados.mistura(p.sitio().semente() ^ SAL), p.estado());
	}

	/** O mesmo, da colocada e do desenho dados (o teste gira a obra nas quatro frentes). */
	static Mobiliada noMundo(Colocada c, DesenhosDaBase.Desenho d, long semente, double estado) {
		Mobiliada local = local(d, semente, estado);
		List<Interiores.Movel> moveis = new ArrayList<>();
		Set<Long> abertos = new HashSet<>();
		for (Interiores.Movel m : local.moveis()) {
			double[] q = c.mundo(m.x() + 0.5, m.z() + 0.5);
			Interiores.Movel n = new Interiores.Movel((int) Math.floor(q[0]), c.y0() + m.y(), (int) Math.floor(q[1]), m.mobilia(), c.rumo(m.rumo()),
					m.estado(), false, m.variante());
			moveis.add(n);
			if (local.aberto(m)) {
				abertos.add(chave(n.x(), n.y(), n.z()));
			}
		}
		List<ComodoDaBase> comodos = new ArrayList<>();
		for (ComodoDaBase k : local.comodos()) {
			double[] q = c.mundo(k.u(), k.v());
			comodos.add(new ComodoDaBase(k.parte(), k.ambiente(), c.y0() + k.y(), k.tamanho(), q[0], q[1], k.bombardeado(), k.moveis()));
		}
		// a 2S: os blocos militares emprestados, girados como os móveis
		List<Emprestado> militares = new ArrayList<>();
		for (Emprestado e : local.militares()) {
			double[] q = c.mundo(e.x() + 0.5, e.z() + 0.5);
			militares.add(new Emprestado((int) Math.floor(q[0]), c.y0() + e.y(), (int) Math.floor(q[1]), e.qual(), e.forma(), c.rumo(e.rumo())));
		}
		return new Mobiliada(List.copyOf(moveis), local.ambientes(), List.copyOf(comodos), Set.copyOf(abertos), List.copyOf(militares),
				local.paiol(), local.partida());
	}

	/** A base mobiliada no mundo, feita uma vez e guardada (pela semente da base). */
	public static Mobiliada daBase(PlantaDaBase p) {
		if (GUARDADAS.size() > GUARDADAS_MAX) {
			GUARDADAS.clear();
		}
		Mobiliada m = GUARDADAS.get(p.sitio().semente());
		if (m != null) {
			return m;
		}
		Mobiliada nova = noMundo(p);
		GUARDADAS.putIfAbsent(p.sitio().semente(), nova);
		return nova;
	}

	/** A receita do cômodo do ambiente da família (o Arranjo de hoje, n células), chamada pelo Interiores.mobiliar. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		switch (amb) {
			case ALOJAMENTO -> alojamento(a, n);
			case SALA_DE_RADIO -> salaDeRadio(a, n);
			case PAIOL -> paiol(a, n);
			case GARAGEM_MILITAR -> garagem(a, n);
			case HANGAR_DO_CACA -> hangarDoCaca(a, n);
			case TORRE_DA_BASE -> torre(a, n);
			case GUARITA_MILITAR -> guarita(a, n);
			default -> {
			}
		}
	}

	/** Um dos miúdos dos soldados (a latinha, a revista, o jornal, a garrafa, a papelada), pelo dado. */
	private static Mobilia miudo(double u) {
		return u < 0.35 ? Mobilia.LATINHA : u < 0.60 ? Mobilia.REVISTAS : u < 0.75 ? Mobilia.JORNAL_NO_CHAO : u < 0.90 ? Mobilia.GARRAFA_PET
				: Mobilia.PAPELADA;
	}

	/**
	 * O ALOJAMENTO: os BELICHES nas duas paredes compridas, virados para dentro, o armário de aço depois de cada par (às vezes o vão), o
	 * corredor no meio livre; às vezes o armário de armas, a mesa com as cadeiras no salão grande, o lixo e os miúdos dos soldados.
	 */
	private static void alojamento(Interiores.Arranjo a, int n) {
		beliches(a);
		if (a.r.nextDouble() < 0.35) {
			a.corrida(Mobilia.ARMARIO_DE_ARMAS, 1);
		}
		if (n >= 60 && a.r.nextDouble() < 0.5) {
			a.mesaComCadeiras(Mobilia.MESA_DE_JANTAR, Mobilia.CADEIRA_DE_MADEIRA, 0.5);
		}
		for (int k = 1 + n / 60; k > 0; k--) {
			if (a.r.nextDouble() < 0.6) {
				a.solto(miudo(a.r.nextDouble()));
			}
		}
		if (a.r.nextDouble() < 0.3) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (a.r.nextDouble() < 0.35) {
			a.solto(Mobilia.LIXO_ESPALHADO);
		}
	}

	/**
	 * Os beliches nas paredes compridas do cômodo (as células com a parede comprida atrás, de ponta a ponta): beliche, beliche e o armário
	 * de aço (ou o vão), virados para dentro. O Arranjo confere a densidade e o caminho.
	 */
	static int beliches(Interiores.Arranjo a) {
		boolean emX = a.x1 - a.x0 >= a.z1 - a.z0;
		int postos = 0;
		for (int lado = 0; lado < 2; lado++) {
			// a parede comprida: emX, a do norte (bit 1, o beliche olha para o sul) ou a do sul (bit 4, olha para o norte); senão a do oeste
			// (bit 8, olha para o leste) ou a do leste (bit 2, olha para o oeste)
			int bit = emX ? (lado == 0 ? 1 : 4) : (lado == 0 ? 8 : 2);
			int rumo = emX ? (lado == 0 ? 2 : 0) : (lado == 0 ? 1 : 3);
			int passo = a.r.nextInt(3);
			for (int t = emX ? a.x0 : a.z0; t <= (emX ? a.x1 : a.z1); t++) {
				int x = -1;
				int z = -1;
				// a primeira célula da linha (de t) com a parede comprida
				for (int s = emX ? a.z0 : a.x0; s <= (emX ? a.z1 : a.x1); s++) {
					int cx = emX ? t : s;
					int cz = emX ? s : t;
					if (a.c.contem(cx, cz) && (a.c.paredes[cz * a.w + cx] & bit) != 0) {
						x = cx;
						z = cz;
						break;
					}
				}
				if (x < 0) {
					passo = 0;
					continue;
				}
				Mobilia m = passo % 3 == 2 ? (a.r.nextDouble() < 0.55 ? Mobilia.ARMARIO_DE_ACO : null) : Mobilia.BELICHE;
				if (m != null && a.por(x, z, m, rumo)) {
					postos++;
				}
				passo++;
			}
		}
		return postos;
	}

	/** A SALA DE RÁDIO (o andar de cima do refeitório): as mesas em fila com a giratória (as bancadas de rádio de hoje), o painel, o mapa. */
	private static void salaDeRadio(Interiores.Arranjo a, int n) {
		if (n < 8) {
			a.corrida(Mobilia.ARQUIVO_DE_ACO, 1);
			return;
		}
		a.corridaComCadeiras(Mobilia.MESA_DE_ESCRITORIO, 2 + a.r.nextInt(3), Mobilia.CADEIRA_GIRATORIA, 0.8);
		a.corridaComCadeiras(Mobilia.PAINEL_DE_CONTROLE, 1 + a.r.nextInt(2), Mobilia.CADEIRA_GIRATORIA, 0.6);
		a.corrida(Mobilia.QUADRO_ELETRICO, 1);
		a.corrida(Mobilia.ARQUIVO_DE_ACO, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.6) {
			// o mapa de operações: o quadro de hoje (o mapa desenhado é da onda 2)
			a.corrida(Mobilia.QUADRO_BRANCO, 1);
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.ARMARIO_DE_ARMAS, 1);
		}
		for (int k = 1 + n / 40; k > 0; k--) {
			a.solto(Mobilia.PAPELADA);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.LATINHA);
		}
	}

	/** O PAIOL (o bunker de concreto): os armários de armas, a porta-pallet nas paredes, as caixas, os tambores. */
	private static void paiol(Interiores.Arranjo a, int n) {
		a.corrida(Mobilia.ARMARIO_DE_ARMAS, 1 + a.r.nextInt(3));
		a.corrida(Mobilia.PRATELEIRA_PORTA_PALLET, 1 + a.r.nextInt(3));
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.CAIXA_DE_PAPELAO);
		}
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.TAMBOR);
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.ENGRADADOS);
		}
	}

	/** A GARAGEM MILITAR (o hangar do batalhão e da base aérea): a oficina das viaturas nas paredes; o meio, do veículo. */
	private static void garagem(Interiores.Arranjo a, int n) {
		if (a.r.nextDouble() < 0.7 && !a.canto(Mobilia.COMPRESSOR_DE_AR)) {
			a.corrida(Mobilia.COMPRESSOR_DE_AR, 1);
		}
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 2 + Math.min(3, n / 120));
		for (int k = 2 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.PILHA_DE_PNEUS);
		}
		a.corrida(Mobilia.PRATELEIRA_DE_PAREDE, 1 + a.r.nextInt(2));
		a.corrida(Mobilia.QUADRO_ELETRICO, 1);
		a.corrida(Mobilia.ARMARIO_DE_ACO, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.CAPACETES_NO_GANCHO, 1);
		}
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.solto(Mobilia.CARRINHO_DE_FERRAMENTAS);
		}
		a.solto(Mobilia.MACACO_HIDRAULICO);
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.MOTOR_NO_CAVALETE);
		}
		for (int k = 1 + a.r.nextInt(3); k > 0; k--) {
			a.canto(Mobilia.TAMBOR);
		}
		for (int k = a.r.nextInt(3); k > 0; k--) {
			a.solto(Mobilia.PNEU_SOLTO);
		}
		// a garagem grande: os tambores, os pneus e as caixas encostados pelas paredes (o meio é do veículo)
		for (int k = n / 120; k > 0; k--) {
			double u = a.r.nextDouble();
			a.corrida(u < 0.4 ? Mobilia.TAMBOR : u < 0.7 ? Mobilia.PILHA_DE_PNEUS : Mobilia.CAIXA_DE_PAPELAO, 1 + a.r.nextInt(3));
		}
		if (a.r.nextDouble() < 0.4) {
			a.solto(Mobilia.LATINHA);
		}
		a.solto(Mobilia.LIXO_ESPALHADO);
	}

	/** O HANGAR DO CAÇA (debaixo do arco de chapa): só nas paredes e nos cantos (o caça no meio). */
	private static void hangarDoCaca(Interiores.Arranjo a, int n) {
		a.corrida(Mobilia.BANCADA_DE_FERRAMENTAS, 1 + a.r.nextInt(2));
		if (a.r.nextDouble() < 0.5) {
			a.canto(Mobilia.COMPRESSOR_DE_AR);
		}
		a.corrida(Mobilia.QUADRO_ELETRICO, 1);
		for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
			a.canto(Mobilia.TAMBOR);
		}
		a.corrida(Mobilia.CARRINHO_DE_FERRAMENTAS, 1);
		if (a.r.nextDouble() < 0.6) {
			a.corrida(Mobilia.PNEU_SOLTO, 1 + a.r.nextInt(2));
		}
		if (a.r.nextDouble() < 0.5) {
			a.corrida(Mobilia.CAIXA_DE_PAPELAO, 1 + a.r.nextInt(2));
		}
	}

	/** A TORRE DE CONTROLE: a cabine (os painéis com a giratória, o arquivo, os papéis); o fuste, 1 ou 2 coisas. */
	private static void torre(Interiores.Arranjo a, int n) {
		if (n >= 12) {
			a.corridaComCadeiras(Mobilia.PAINEL_DE_CONTROLE, 2 + a.r.nextInt(2), Mobilia.CADEIRA_GIRATORIA, 0.8);
			if (a.r.nextDouble() < 0.5) {
				a.corrida(Mobilia.ARQUIVO_DE_ACO, 1);
			}
			for (int k = 1 + a.r.nextInt(2); k > 0; k--) {
				a.solto(Mobilia.PAPELADA);
			}
			if (a.r.nextDouble() < 0.8) {
				a.solto(a.r.nextDouble() < 0.5 ? Mobilia.LATINHA : Mobilia.JORNAL_ENROLADO);
			}
			return;
		}
		if (a.r.nextDouble() < 0.5) {
			a.solto(Mobilia.CADEIRA_DE_PLASTICO);
		}
		if (a.r.nextDouble() < 0.8) {
			a.solto(a.r.nextDouble() < 0.5 ? Mobilia.LATINHA : Mobilia.JORNAL_ENROLADO);
		}
	}

	/** A GUARITA da portaria (2 × 2 por dentro): a cadeira e, às vezes, um miúdo do turno (a latinha, a revista, o jornal, a papelada). */
	private static void guarita(Interiores.Arranjo a, int n) {
		a.solto(a.r.nextDouble() < 0.6 ? Mobilia.CADEIRA_GIRATORIA : Mobilia.CADEIRA_DE_PLASTICO);
		if (a.r.nextDouble() < 0.8) {
			double u = a.r.nextDouble();
			a.solto(u < 0.33 ? Mobilia.LATINHA : u < 0.65 ? Mobilia.REVISTAS : u < 0.95 ? Mobilia.JORNAL_ENROLADO : Mobilia.PAPELADA);
		}
	}

	/**
	 * O LUGAR DO LOOT de cada móvel da base (a L1 da Alpha jogável, 20/11/2026; a lista-l1p1.md), na ordem dos móveis (os cômodos na ordem
	 * deles, cada um com os seus): o T4, a chance do estado da base (a parte bombardeada, a do destruído); no PAIOL, todo guardado é ARMA ("o
	 * paiol e o armário de armas fechado dão espadas e armaduras"), com a chance do paiol (o lacrado 60%, o arrombado 15%, o enterrado a da
	 * base); na base da partida às pressas, os alojamentos com 15%. Conta pura.
	 */
	static LootNosMoveis.Lugar[] lootDaBase(Mobiliada mob, double estado) {
		LootNosMoveis.Lugar[] l = new LootNosMoveis.Lugar[mob.moveis().size()];
		int i = 0;
		for (ComodoDaBase k : mob.comodos()) {
			double chance = LootNosMoveis.chance(k.bombardeado() ? 0 : estado);
			com.devilsden.ruinas.loot.TabelasDoLoot.Papel papel = null;
			if (k.ambiente() == Ambiente.PAIOL) {
				papel = com.devilsden.ruinas.loot.TabelasDoLoot.Papel.ARMA;
				chance = mob.paiol() == Paiol.LACRADO ? LootNosMoveis.CHANCE_NO_PAIOL_LACRADO
						: mob.paiol() == Paiol.ARROMBADO ? LootNosMoveis.CHANCE_NOS_SAQUEADOS : chance;
			} else if (k.ambiente() == Ambiente.ALOJAMENTO && mob.partida()) {
				chance = LootNosMoveis.CHANCE_NOS_SAQUEADOS;
			}
			LootNosMoveis.Lugar lugar = new LootNosMoveis.Lugar(LootNosMoveis.NIVEL_DA_BASE, chance, papel);
			for (int n = 0; n < k.moveis() && i < l.length; n++) {
				l[i++] = lugar;
			}
		}
		// (nenhum móvel fora dos cômodos; por garantia, o lugar da base)
		while (i < l.length) {
			l[i++] = new LootNosMoveis.Lugar(LootNosMoveis.NIVEL_DA_BASE, LootNosMoveis.chance(estado));
		}
		return l;
	}

	/**
	 * O que é da família no chunk de canto (x0, z0), fora dos Predio (chamado pelo Mobiliar.construir); diz se pôs algo: os interiores das
	 * bases (só onde o mundo tem ar, com a face firme embaixo e fora das células dos veículos da base: o NaBase) e o retoque dos tornos da
	 * usinagem (InterioresDaIndustria.retocar: a variante que o Mobiliar.industria não põe).
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		boolean fez = InterioresDaIndustria.retocar(level, x0, z0);
		// a onda 3 (a frente 3I, 05/11/2026): a indústria por dentro da 3I (as variantes, os de parede e o turno), depois do retoque do torno
		fez |= Industria3I.construir(level, x0, z0);
		BasesDoMundo mundo = BasesDoMundo.de(rodovias);
		List<PlantaDaBase> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return fez;
		}
		Set<Long> veiculos = new HashSet<>();
		for (Carro c : NaBase.perto(rodovias, mundo, x0, z0, x0 + 15, z0 + 15)) {
			Mobiliar.marcar(veiculos, c);
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (PlantaDaBase p : perto) {
			Mobiliada mob = daBase(p);
			// a L1 da Alpha (20/11/2026): o lugar do loot de cada móvel (o T4; o paiol, a partida, a parte bombardeada)
			LootNosMoveis.Lugar[] loot = lootDaBase(mob, p.estado());
			for (int i = 0; i < mob.moveis().size(); i++) {
				Interiores.Movel m = mob.moveis().get(i);
				if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
					continue;
				}
				if (m.mobilia().naParede()) {
					if (Mobiliar.porNaParede(level, pos, m, veiculos, x0, z0)) {
						LootNosMoveis.gravar(level, new BlockPos(m.x(), m.y() + 1, m.z()), m.mobilia(), m.estado(), m.variante(), loot[i]);
						fez = true;
					}
					continue;
				}
				int y = Mobiliar.ondePor(level, pos, m.mobilia(), m.x(), m.y(), m.z(), veiculos);
				if (y == Integer.MIN_VALUE) {
					continue;
				}
				Mobilia.Estado e = mob.aberto(m) ? ABERTO : m.estado();
				level.setBlock(pos.set(m.x(), y, m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), e, m.variante()), 2);
				// o armário de armas aberto (as armas à mostra) é o vazio: o estado posto, não o da lista
				LootNosMoveis.gravar(level, pos.immutable(), m.mobilia(), e, m.variante(), loot[i]);
				fez = true;
			}
			// a onda 2 (a frente 2S): os blocos militares emprestados da 2B (os coturnos, o equipamento, os cunhetes, as caixas), depois dos
			// móveis, só onde o mundo tem ar e a face firme embaixo, fora dos veículos
			for (Emprestado e : mob.militares()) {
				if (e.x() >= x0 && e.x() <= x0 + 15 && e.z() >= z0 && e.z() <= z0 + 15 && Mobiliar.cabe(level, pos, e.x(), e.y(), e.z(), veiculos)) {
					if (e.qual() == Militar.TERRA) {
						// a coluna da rampa do paiol meio enterrado: a areia queimada inteira de baixo para cima, a laje de entulho na meia,
						// cada bloco só no ar (o de baixo já é a face firme do de cima)
						int y = e.y();
						for (int meios = e.forma(); meios > 0 && level.getBlockState(pos.set(e.x(), y, e.z())).isAir(); meios -= 2, y++) {
							level.setBlock(pos, meios >= 2 ? militar(e) : com.devilsden.ruinas.BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
						}
					} else {
						level.setBlock(pos.set(e.x(), e.y(), e.z()), militar(e), 2);
					}
					fez = true;
				}
			}
		}
		return fez;
	}
}
