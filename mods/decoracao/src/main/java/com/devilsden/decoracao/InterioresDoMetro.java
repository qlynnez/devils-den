package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ChaoDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ParedeDeAzulejo;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;

/**
 * O METRÔ NA DECORAÇÃO (a decoração parte 3, a frente 1F, 18/10/2026; a linha metro_na_decoracao, RU 23; o plano-onda1, 4.4): o chão da
 * plataforma (a rasa e a ilha), do mezanino, dos patamares e da passagem do acesso e o lastro da via, e as paredes de azulejo, pela BASE 10
 * das Ruínas (PlantaDoMetro.chaoEm e paredesEm, da 1R; ligadas desde a integração da onda 1, 18/10/2026: o InterioresDoMetroTest
 * confere o metrô de verdade). Cada célula de
 * chão, pelo dado da posição (o SAL daqui, a semente do metrô), ganha um miúdo (o lixo, os papéis, a latinha, a PET, o jornal, a sacola,
 * as revistas; na plataforma, às vezes a caixa e a cadeira largada; no lastro, o que caiu na via) na CHANCE do ambiente dela; a parede de
 * azulejo, às vezes, o extintor e o relógio de hoje (o CIMA, no bloco de cima do piso). Conta pura por célula: o mesmo em qualquer ordem
 * dos chunks (o metrô das Ruínas vem antes, no mesmo chunk; os ganchos depois). O metrô não é um cômodo do Comodos: as receitas por
 * ambiente (receita) ficam vazias; os ambientes servem à complementaridade (ONDE) e à contagem.
 * Os empréstimos da linha (o assento de embarque, o monitor, a placa, o abrigo de mangueira) entram quando existirem (a costura de cada
 * onda); a mancha na frente das portas abertas dos vagões e os posters (o painel de anúncio, da 1R) ficam com eles.
 */
public final class InterioresDoMetro {
	/** O sal do metrô na decoração (reservado no plano-onda1, a 1F). */
	static final long SAL = 0x3E70_DEC0_3000_0002L;
	/** A chance de uma célula de chão ter o miúdo, por ambiente (proposta: o lixo visível sem poluir; o pé da escada junta mais). */
	static final double NA_PLATAFORMA = 0.035;
	static final double NO_MEZANINO = 0.03;
	static final double NO_ACESSO = 0.05;
	static final double NA_VIA = 0.02;
	/** A chance de cada parede de azulejo (a célula da frente dela) ter o extintor e o relógio. */
	static final double EXTINTOR = 0.012;
	static final double RELOGIO = 0.006;

	/** Os ambientes de cada móvel novo da família (o Interiores.ONDE_DA_PARTE_3; o teste da 1F reprova o móvel fora da lista dele). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(
			Mobilia.LATINHA, EnumSet.of(Ambiente.PLATAFORMA_DO_METRO, Ambiente.MEZANINO_DO_METRO, Ambiente.ACESSO_DO_METRO, Ambiente.VIA_DO_METRO),
			Mobilia.JORNAL_ENROLADO, EnumSet.of(Ambiente.PLATAFORMA_DO_METRO, Ambiente.MEZANINO_DO_METRO),
			Mobilia.REVISTAS, EnumSet.of(Ambiente.PLATAFORMA_DO_METRO, Ambiente.MEZANINO_DO_METRO));

	private InterioresDoMetro() {
	}

	/** A receita do cômodo do ambiente (o metrô não é cômodo do Comodos: nada; a conta é por célula, doChao). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}

	/** O ambiente de cada chão da base 10. */
	public static Ambiente ambiente(PlantaDoMetro.Chao c) {
		return switch (c) {
			case PLATAFORMA, ILHA -> Ambiente.PLATAFORMA_DO_METRO;
			case MEZANINO -> Ambiente.MEZANINO_DO_METRO;
			case PATAMAR, PASSAGEM -> Ambiente.ACESSO_DO_METRO;
			case LASTRO -> Ambiente.VIA_DO_METRO;
		};
	}

	static double chance(Ambiente a) {
		return switch (a) {
			case PLATAFORMA_DO_METRO -> NA_PLATAFORMA;
			case MEZANINO_DO_METRO -> NO_MEZANINO;
			case ACESSO_DO_METRO -> NO_ACESSO;
			case VIA_DO_METRO -> NA_VIA;
			default -> 0;
		};
	}

	/** O que vai na célula do ambiente, pelo dado (sem o volume grande: o metrô não é a calçada). */
	static Mobilia qual(Ambiente a, double u) {
		return switch (a) {
			case VIA_DO_METRO -> u < 0.25 ? Mobilia.LIXO_ESPALHADO : u < 0.45 ? Mobilia.SACOLA_RASGADA : u < 0.65 ? Mobilia.LATINHA
					: u < 0.85 ? Mobilia.GARRAFA_PET : Mobilia.JORNAL_NO_CHAO;
			case ACESSO_DO_METRO -> u < 0.28 ? Mobilia.LIXO_ESPALHADO : u < 0.46 ? Mobilia.SACOLA_RASGADA : u < 0.62 ? Mobilia.LATINHA
					: u < 0.74 ? Mobilia.GARRAFA_PET : u < 0.86 ? Mobilia.JORNAL_NO_CHAO : u < 0.94 ? Mobilia.PAPELADA : Mobilia.CAIXA_DE_PAPELAO;
			default -> u < 0.18 ? Mobilia.LIXO_ESPALHADO : u < 0.32 ? Mobilia.PAPELADA : u < 0.44 ? Mobilia.JORNAL_NO_CHAO : u < 0.58 ? Mobilia.LATINHA
					: u < 0.68 ? Mobilia.GARRAFA_PET : u < 0.77 ? Mobilia.SACOLA_RASGADA : u < 0.83 ? Mobilia.REVISTAS : u < 0.87 ? Mobilia.JORNAL_ENROLADO
							: u < 0.93 ? Mobilia.CAIXA_DE_PAPELAO : u < 0.97 ? Mobilia.CADEIRA_DE_PLASTICO : Mobilia.CACOS_DE_VIDRO;
		};
	}

	/** Um dado de 0 a 1 pela semente do metrô, a célula e o canal (a conta pura). */
	static double dado(long semente, int x, int z, int canal) {
		long h = Povoados.mistura(semente ^ SAL ^ x * 0x9E3779B97F4A7C15L ^ z * 0xC2B2AE3D27D4EB4FL ^ (long) canal << 56);
		return (h >>> 11) * 0x1.0p-53;
	}

	/**
	 * Os móveis do metrô (no quadro do mundo: o y do ar, um acima do piso) das células de chão e das paredes dadas (as da base 10 de um
	 * retângulo), pela semente do metrô. Cada célula de chão uma vez (a primeira da lista: a base 10 não repete), cada parede uma vez.
	 */
	public static List<Interiores.Movel> doChao(List<ChaoDoMetro> chao, List<ParedeDeAzulejo> paredes, long semente) {
		List<Interiores.Movel> saida = new ArrayList<>();
		java.util.Set<Long> vistas = new java.util.HashSet<>();
		for (ChaoDoMetro c : chao) {
			if (!vistas.add(InterioresDaBase.chave(c.x(), c.y(), c.z()))) {
				continue;
			}
			Ambiente a = ambiente(c.chao());
			if (dado(semente, c.x(), c.z(), 0) >= chance(a)) {
				continue;
			}
			Mobilia m = qual(a, dado(semente, c.x(), c.z(), 1));
			double e = dado(semente, c.x(), c.z(), 2);
			Mobilia.Estado estado = m.tomba && e < 0.3 ? Mobilia.Estado.TOMBADO : e < 0.75 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
			int rumo = (int) (dado(semente, c.x(), c.z(), 3) * 4);
			saida.add(new Interiores.Movel(c.x(), c.y() + 1, c.z(), m, rumo, estado, false, LixoNasRuas.variante(m, c.x(), c.z())));
		}
		for (ParedeDeAzulejo p : paredes) {
			if (p.altura() < 2 || !vistas.add(InterioresDaBase.chave(p.x(), p.y(), p.z()) ^ 0x5A5AL << 60)) {
				continue;
			}
			double u = dado(semente, p.x(), p.z(), 4);
			Mobilia m = u < EXTINTOR ? Mobilia.EXTINTOR : u < EXTINTOR + RELOGIO && p.de() != PlantaDoMetro.Chao.LASTRO ? Mobilia.RELOGIO_DE_PAREDE : null;
			if (m == null) {
				continue;
			}
			Mobilia.Estado estado = dado(semente, p.x(), p.z(), 5) < 0.7 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
			// o de parede olha para fora dela: o rumo de quem olha a parede, ao contrário
			saida.add(new Interiores.Movel(p.x(), p.y() + 1, p.z(), m, (p.rumo() + 2) & 3, estado, false, 0));
		}
		return saida;
	}

	/** Os móveis do metrô de uma metrópole no retângulo (pela base 10). */
	public static List<Interiores.Movel> doMetro(PlantaDoMetro metro, int x0, int z0, int x1, int z1) {
		return doChao(metro.chaoEm(x0, z0, x1, z1), metro.paredesEm(x0, z0, x1, z1), metro.semente());
	}

	/**
	 * O que é da família no chunk de canto (x0, z0), fora dos Predio (chamado pelo Mobiliar.construir); diz se pôs algo: o METRÔ (só onde o
	 * mundo tem ar e a face firme embaixo, fora dos vagões e dos veículos do chunk) e a CIDADE da 1F (LixoNasRuas.daCidade: a variante dos
	 * miúdos das calçadas, os jornais na porta, o carrinho de bebê).
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		boolean fez = LixoNasRuas.daCidade(level, x0, z0, rodovias);
		List<PlantaDaMetropole> metropoles = rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, 0);
		java.util.Set<Long> veiculos = null;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (PlantaDaMetropole planta : metropoles) {
			PlantaDoMetro metro = planta.metro();
			if (metro == null) {
				continue;
			}
			for (Interiores.Movel m : doMetro(metro, x0, z0, x0 + 15, z0 + 15)) {
				if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
					continue;
				}
				if (veiculos == null) {
					veiculos = Mobiliar.veiculos(rodovias, x0, z0);
				}
				// o de parede: o y do ar de cima do piso, como os do chão (o Mobiliar.porNaParede põe no bloco de cima dele)
				if (m.mobilia().naParede()) {
					fez |= Mobiliar.porNaParede(level, pos, m, veiculos, x0, z0);
					continue;
				}
				if (!Mobiliar.cabe(level, pos, m.x(), m.y(), m.z(), veiculos)) {
					continue;
				}
				level.setBlock(pos.set(m.x(), m.y(), m.z()), BlocosDaDecoracao.bloco(m.mobilia()).estado(m.rumo(), m.estado(), m.variante()), 2);
				fez = true;
			}
		}
		return fez;
	}
}
