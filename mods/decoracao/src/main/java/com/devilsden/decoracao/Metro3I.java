package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ChaoDoMetro;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O METRÔ DA 3I (a decoração parte 3, a onda 3, a frente 3I, 05/11/2026; a lista §3.8 e §3.11; as fichas RU 4, 9, 10 e 30; ⚑ proposta do
 * agente), pela base 10 das Ruínas (a PlantaDoMetro.chaoEm), à parte do metrô da 1F (o sorteio próprio, só nas células que a 1F deixou
 * vazias): o COPO, a EMBALAGEM e os OBJETOS PERDIDOS na plataforma, no mezanino e no patamar (de bloco inteiro: na meia-laje, a camada fina
 * da 1F); o LIXO ACUMULADO NO PÉ DA ESCADA (o patamar de baixo, contra a parede do lado, com a areia que desceu: ACUMULADO_NA_ESCADA dos
 * acessos abertos); e a cena do ABRIGO NO METRÔ (RU 30: ABRIGO das metrópoles com metrô, uma estação só): na ponta de uma plataforma de bloco
 * inteiro, os colchões em fileira na parede, os catres, as caixas militares e de papelão, os galões, a mesa dobrável, as cadeiras, as latas e
 * as garrafas; arrumado (a última noite) ou revirado às pressas. Os empréstimos das Ruínas (o catre, a caixa militar, os galões, a mesa
 * dobrável) como eles são. A chave é a RegraDa3I.
 */
public final class Metro3I {
	static final long SAL = 0x3E70_DEC0_3000_3103L;
	static final double COPO_NA_PLATAFORMA = 0.005;
	static final double PERDIDO_NO_METRO = 0.0015;
	static final double EMBALAGEM_NO_MEZANINO = 0.003;
	static final double ACUMULADO_NA_ESCADA = 0.50;
	/** A chance do abrigo por metrópole com metrô (a ficha: em 20% delas, uma estação só). */
	static final double ABRIGO = 0.20;
	/**
	 * O sorteio do abrigo entre os metrôs que têm a estação dele (a rasa de bloco inteiro ou a funda sem a baldeação): os só de rasa de
	 * meia-laje (~1 em 5, medido) não têm onde pôr os colchões; ABRIGO / 0,8 dá o ABRIGO de todos.
	 */
	static final double ABRIGO_ENTRE_OS_QUE_TEM = ABRIGO / 0.8;
	/** Quantas estações da ponta da plataforma o abrigo ocupa (as células de s). */
	static final int COMPRIMENTO_DO_ABRIGO = 9;
	private static final int METROS = 64;

	private Metro3I() {
	}

	/** Um item da 3I no metrô: o móvel (ou o empréstimo das Ruínas, com a forma), no y do bloco dele (um acima do piso). */
	public record Peca(int x, int y, int z, Mobilia mobilia, int rumo, Mobilia.Estado estado, int variante, String emprestado, int forma) {
	}

	static double dado(long semente, int x, int z, int canal) {
		long h = Povoados.mistura(semente ^ SAL ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL ^ (long) canal << 56);
		return (h >>> 11) * 0x1.0p-53;
	}

	/** O cache do abrigo de cada metrô (pela semente; com teto). */
	private static final Map<Long, List<Peca>> ABRIGOS = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Long, List<Peca>> mais) {
			return this.size() > METROS;
		}
	};

	/**
	 * Os itens da 3I no metrô do retângulo (a conta pura, pela base 10): os miúdos novos nas células de chão de bloco inteiro que a 1F deixou
	 * vazias, o lixo acumulado no pé das escadas e as peças do abrigo que caem no retângulo.
	 */
	public static List<Peca> doMetro(PlantaDoMetro metro, int x0, int z0, int x1, int z1) {
		List<Peca> saida = new ArrayList<>();
		long s = metro.semente();
		Set<Long> da1F = new HashSet<>();
		for (Interiores.Movel m : InterioresDoMetro.doMetro(metro, x0, z0, x1, z1)) {
			da1F.add(chave(m.x(), m.z()));
		}
		List<Peca> abrigo = abrigo(metro);
		Set<Long> doAbrigo = new HashSet<>();
		for (Peca p : abrigo) {
			doAbrigo.add(chave(p.x(), p.z()));
			if (p.x() >= x0 && p.x() <= x1 && p.z() >= z0 && p.z() <= z1) {
				saida.add(p);
			}
		}
		Set<Long> vistas = new HashSet<>();
		for (ChaoDoMetro c : metro.chaoEm(x0, z0, x1, z1)) {
			if (c.chao() == PlantaDoMetro.Chao.LASTRO || metro.naLaje(c) || !vistas.add(chave(c.x(), c.z())) || da1F.contains(chave(c.x(), c.z()))
					|| doAbrigo.contains(chave(c.x(), c.z()))) {
				continue;
			}
			double u = dado(s, c.x(), c.z(), 1);
			Mobilia m = null;
			if (c.chao() == PlantaDoMetro.Chao.PLATAFORMA || c.chao() == PlantaDoMetro.Chao.ILHA) {
				m = u < COPO_NA_PLATAFORMA ? Mobilia.COPO_DESCARTAVEL : u < COPO_NA_PLATAFORMA + PERDIDO_NO_METRO ? perdido(s, c) : null;
			} else if (c.chao() == PlantaDoMetro.Chao.MEZANINO) {
				m = u < EMBALAGEM_NO_MEZANINO ? Mobilia.EMBALAGEM_DE_COMIDA : u < EMBALAGEM_NO_MEZANINO + 0.002 ? Mobilia.COPO_DESCARTAVEL : null;
			} else if (c.chao() == PlantaDoMetro.Chao.PATAMAR) {
				m = u < PERDIDO_NO_METRO * 2 ? perdido(s, c) : null;
			}
			if (m != null) {
				saida.add(new Peca(c.x(), c.y() + 1, c.z(), m, (int) (dado(s, c.x(), c.z(), 2) * 4), Mobilia.Estado.GASTO,
						LixoNasRuas.varianteDoDado(m, dado(s, c.x(), c.z(), 3)), null, 0));
			}
		}
		saida.addAll(peDaEscada(metro, x0, z0, x1, z1));
		return saida;
	}

	private static Mobilia perdido(long s, ChaoDoMetro c) {
		return dado(s, c.x(), c.z(), 4) < 0.5 ? Mobilia.GUARDA_CHUVA : Mobilia.OBJETO_PERDIDO;
	}

	static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * O LIXO ACUMULADO NO PÉ DA ESCADA (RU 9; a base 10): em ACUMULADO_NA_ESCADA dos acessos abertos (sem o entulho), no patamar de baixo, a
	 * célula da beira (a coluna 3) colada na parede do lado do acesso, de costas para ela; a areia que desceu (a variante 1: a areia, o baixo).
	 */
	public static List<Peca> peDaEscada(PlantaDoMetro metro, int x0, int z0, int x1, int z1) {
		List<Peca> saida = new ArrayList<>();
		for (PlantaDoMetro.Acesso a : metro.acessos()) {
			if (a.x1() < x0 - 2 || a.x0() > x1 + 2 || a.z1() < z0 - 2 || a.z0() > z1 + 2 || a.entulhado()
					|| dado(a.semente(), a.s0(), a.lado(), 10) >= ACUMULADO_NA_ESCADA) {
				continue;
			}
			PlantaDoMetro.Linha li = metro.linhas().get(a.linha());
			int u = 1 + (int) (dado(a.semente(), a.s0(), a.lado(), 11) * 2);
			int s = a.s0() + a.sentido() * u;
			int lado = a.lado() * (a.ladoDe() + 3);
			int fora = a.lado() * (a.ladoDe() + 4);
			int x = li.x(s, lado);
			int z = li.z(s, lado);
			int px = li.x(s, fora);
			int pz = li.z(s, fora);
			if (x < x0 || x > x1 || z < z0 || z > z1) {
				continue;
			}
			ChaoDoMetro chao = null;
			for (ChaoDoMetro c : metro.chaoEm(x, z, x, z)) {
				if (c.chao() == PlantaDoMetro.Chao.PATAMAR) {
					chao = c;
				}
			}
			if (chao == null || metro.naLaje(chao)) {
				continue;
			}
			saida.add(new Peca(x, chao.y() + 1, z, Mobilia.LIXO_ACUMULADO, Rua3I.rumo(x - px, z - pz), Mobilia.Estado.INTEIRO, 1, null, 0));
		}
		return saida;
	}

	/** O ABRIGO do metrô (a cena rara), feito uma vez e guardado: vazio na maioria dos metrôs. */
	public static List<Peca> abrigo(PlantaDoMetro metro) {
		synchronized (ABRIGOS) {
			List<Peca> l = ABRIGOS.get(metro.semente());
			if (l != null) {
				return l;
			}
		}
		List<Peca> novas = List.copyOf(fazerAbrigo(metro));
		synchronized (ABRIGOS) {
			List<Peca> antes = ABRIGOS.putIfAbsent(metro.semente(), novas);
			return antes != null ? antes : novas;
		}
	}

	/**
	 * A estação do abrigo (o índice em metro.estacoes()), ou -1: ABRIGO dos metrôs, uma estação só: a rasa de plataforma de bloco inteiro (na
	 * ponta da plataforma) ou a funda sem a baldeação (no mezanino, sempre de bloco inteiro: a lista, "na ponta da plataforma; no mezanino").
	 */
	static int estacaoDoAbrigo(PlantaDoMetro metro) {
		long s = metro.semente();
		if (metro.estacoes().isEmpty() || dado(s, 0, 0, 20) >= ABRIGO_ENTRE_OS_QUE_TEM) {
			return -1;
		}
		int ini = (int) (dado(s, 0, 0, 21) * metro.estacoes().size());
		for (int q = 0; q < metro.estacoes().size(); q++) {
			int k = (ini + q) % metro.estacoes().size();
			if (serveAoAbrigo(metro, k)) {
				return k;
			}
		}
		return -1;
	}

	/** A estação k serve ao abrigo: sem a ponta caída, a rasa de plataforma de bloco inteiro ou a funda sem a baldeação (o mezanino)? */
	static boolean serveAoAbrigo(PlantaDoMetro metro, int k) {
		PlantaDoMetro.Estacao e = metro.estacoes().get(k);
		double p = e.plataforma();
		boolean inteira = p - Math.floor(p) < 0.5 - 1e-9;
		boolean funda = metro.linhas().get(e.linha()).classe() == PlantaDoMetro.Classe.FUNDA;
		return e.pontaCaida() == 0 && (funda ? !e.baldeacao() : inteira);
	}

	/**
	 * O ABRIGO NO METRÔ (a cena RU 30): na ponta de um lado da plataforma (as COMPRIMENTO_DO_ABRIGO estações da ponta; a coluna 7, colada na
	 * parede, e a 6), os colchões em fileira (de 6 a 12: o largado e o dobrado), os catres das Ruínas, as caixas (a militar e a de papelão), os
	 * galões, a mesa dobrável com as cadeiras de plástico, as latas e as garrafas no chão, o lixo acumulado na parede; ARRUMADO (as fileiras
	 * alinhadas, viradas para fora da parede) ou REVIRADO às pressas (os colchões tortos, as caixas tombadas, o lixo espalhado).
	 */
	static List<Peca> fazerAbrigo(PlantaDoMetro metro) {
		List<Peca> saida = new ArrayList<>();
		int k = estacaoDoAbrigo(metro);
		if (k < 0) {
			return saida;
		}
		long s = metro.semente();
		PlantaDoMetro.Estacao e = metro.estacoes().get(k);
		PlantaDoMetro.Linha li = metro.linhas().get(e.linha());
		boolean mezanino = li.classe() == PlantaDoMetro.Classe.FUNDA;
		PlantaDoMetro.Chao qual = mezanino ? PlantaDoMetro.Chao.MEZANINO : PlantaDoMetro.Chao.PLATAFORMA;
		int sinal = dado(s, 1, 1, 22) < 0.5 ? 1 : -1;
		int ponta = dado(s, 1, 1, 23) < 0.5 ? 1 : -1;
		boolean revirado = dado(s, 1, 1, 24) < 0.4;
		// a ponta: as estações mais longe do meio (a plataforma até a caixa da estação; o mezanino até a parede dele, a 15)
		int fim = mezanino ? 14 : PlantaDoMetro.MEIA_CAIXA - 2;
		int cx = li.x(e.s(), 0);
		int cz = li.z(e.s(), 0);
		Map<Long, ChaoDoMetro> chao = new LinkedHashMap<>();
		for (ChaoDoMetro c : metro.chaoEm(cx - 40, cz - 40, cx + 40, cz + 40)) {
			if (c.estacao() == k && c.chao() == qual && !metro.naLaje(c)) {
				chao.put(chave(c.x(), c.z()), c);
			}
		}
		int colchoes = 6 + (int) (dado(s, 1, 1, 25) * 7);
		int quantos = 0;
		// a parede é a do lado 'sinal' (a coluna 8): o rumo de quem está de costas para ela, olhando os trilhos
		int rumoDeCostas = Rua3I.rumo(li.x(e.s(), 0) - li.x(e.s(), 8 * sinal), li.z(e.s(), 0) - li.z(e.s(), 8 * sinal));
		for (int d = 0; d < COMPRIMENTO_DO_ABRIGO; d++) {
			int st = e.s() + ponta * (fim - d);
			for (int a = 7; a >= 4; a--) {
				int x = li.x(st, a * sinal);
				int z = li.z(st, a * sinal);
				ChaoDoMetro c = chao.get(chave(x, z));
				if (c == null) {
					continue;
				}
				double u = dado(s, x, z, 26);
				int y = c.y() + 1;
				int rumo = revirado ? (int) (dado(s, x, z, 27) * 4) : rumoDeCostas;
				Peca p = null;
				if (a >= 6 && quantos < colchoes && d >= 1) {
					p = new Peca(x, y, z, Mobilia.COLCHAO_NO_CHAO, rumo, revirado ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO, u < 0.7 ? 0 : 1, null, 0);
					quantos++;
				} else if (d == 0 && a >= 5) {
					// a ponta: as caixas empilhadas e os galões (o fundo do abrigo)
					p = u < 0.4 ? new Peca(x, y, z, null, rumo, Mobilia.Estado.INTEIRO, 0, "caixa_militar", revirado ? 3 : (int) (dado(s, x, z, 28) * 2))
							: u < 0.7 ? new Peca(x, y, z, null, rumo, Mobilia.Estado.INTEIRO, 0, "galoes", 0)
									: new Peca(x, y, z, Mobilia.CAIXA_DE_PAPELAO, rumo, revirado ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO, 0, null, 0);
				} else if (a == 5 && d % 3 == 1) {
					p = new Peca(x, y, z, null, rumoDeCostas, Mobilia.Estado.INTEIRO, 0, "catre", revirado && u < 0.4 ? 2 : 0);
				} else if (a == 5 && d == 4) {
					p = new Peca(x, y, z, null, rumoDeCostas, Mobilia.Estado.INTEIRO, 0, "mesa_dobravel", revirado ? 2 : 0);
				} else if (a == 4 && (d == 3 || d == 5)) {
					p = new Peca(x, y, z, Mobilia.CADEIRA_DE_PLASTICO, (rumoDeCostas + 2) & 3, revirado && u < 0.6 ? Mobilia.Estado.TOMBADO : Mobilia.Estado.GASTO,
							0, null, 0);
				} else if (u < (revirado ? 0.35 : 0.15)) {
					Mobilia m = u < 0.06 ? Mobilia.LATINHA : u < 0.12 ? Mobilia.CASCO_DE_GARRAFA : revirado ? Mobilia.LIXO_ESPALHADO : Mobilia.JORNAL_NO_CHAO;
					p = new Peca(x, y, z, m, (int) (dado(s, x, z, 29) * 4), Mobilia.Estado.GASTO, LixoNasRuas.varianteDoDado(m, dado(s, x, z, 30)), null, 0);
				} else if (a == 7 && d == COMPRIMENTO_DO_ABRIGO - 1) {
					p = new Peca(x, y, z, Mobilia.LIXO_ACUMULADO, rumoDeCostas, Mobilia.Estado.INTEIRO, 1, null, 0);
				}
				if (p != null) {
					saida.add(p);
				}
			}
		}
		return quantos >= 4 ? saida : new ArrayList<>();
	}

	/**
	 * O METRÔ DA 3I no chunk de canto (x0, z0) (chamado pelo InterioresDoMetro.construir, depois do metrô da 1F): cada peça só onde o mundo
	 * tem ar, a face firme embaixo e nenhum veículo; o lixo acumulado e o colchão com a parede firme atrás (dentro do chunk). Diz se pôs algo.
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa3I.ativa()) {
			return false;
		}
		boolean fez = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Set<Long> veiculos = null;
		for (PlantaDaMetropole planta : rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, 0)) {
			PlantaDoMetro metro = planta.metro();
			if (metro == null) {
				continue;
			}
			for (Peca p : doMetro(metro, x0, z0, x0 + 15, z0 + 15)) {
				if (veiculos == null) {
					veiculos = Mobiliar.veiculos(rodovias, x0, z0);
				}
				if (!Mobiliar.cabe(level, pos, p.x(), p.y(), p.z(), veiculos)) {
					continue;
				}
				if (p.mobilia() == Mobilia.LIXO_ACUMULADO) {
					Direction frente = com.devilsden.decoracao.bloco.BlocoMovel.direcao(p.rumo());
					int bx = p.x() - frente.getStepX();
					int bz = p.z() - frente.getStepZ();
					if (bx >= x0 && bx <= x0 + 15 && bz >= z0 && bz <= z0 + 15 && !level.getBlockState(pos.set(bx, p.y(), bz)).isFaceSturdy(level, pos, frente)) {
						continue;
					}
				}
				level.setBlock(pos.set(p.x(), p.y(), p.z()), estado(p), 2);
				fez = true;
			}
		}
		return fez;
	}

	/** O estado do bloco da peça (o móvel com a variante, ou o empréstimo das Ruínas com a forma). */
	static BlockState estado(Peca p) {
		if (p.mobilia() != null) {
			return BlocosDaDecoracao.bloco(p.mobilia()).estado(p.rumo(), p.estado(), p.variante());
		}
		Direction d = com.devilsden.decoracao.bloco.BlocoMovel.direcao(p.rumo());
		return switch (p.emprestado()) {
			case "catre" -> com.devilsden.ruinas.BlocosMilitares.CATRE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d)
					.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, p.forma());
			case "caixa_militar" -> com.devilsden.ruinas.BlocosMilitares.CAIXA_MILITAR.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d)
					.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, p.forma());
			case "mesa_dobravel" -> com.devilsden.ruinas.BlocosMilitares.MESA_DOBRAVEL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d)
					.setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, p.forma());
			default -> com.devilsden.ruinas.BlocosMilitares.GALOES.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
		};
	}
}
