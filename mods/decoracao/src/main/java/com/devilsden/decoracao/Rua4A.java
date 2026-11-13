package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Planta;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ChaoDoMetro;
import com.devilsden.ruinas.cidade.PlantaDoMetro.ParedeDeAzulejo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;

/**
 * A LIXEIRA DE COLETA SELETIVA DA 4A (a decoração parte 3, a onda 4, a frente 4A, 06/11/2026; a lista §3.8, a ficha RU 11; ⚑ os números são
 * proposta do agente, para o dono julgar nas fotos): a seletiva de 4 cores (inteira, com um cesto virado, com um faltando, tombada), a de aro
 * (o saco inteiro, rasgado com o lixo no pé, sem o saco, o poste torto) e a de inox (na parede, a portinhola aberta, amassada, caída no
 * chão); o desbotado do sol é o gasto. A chave é a RegraDa4A:
 * <ul>
 * <li>NOS CÔMODOS (parteTres, no pós-passe da 4A): a PRAÇA (a seletiva e a de aro), o PÁTIO DA ESCOLA (a seletiva) e o CORREDOR DO SHOPPING
 * (a seletiva solta e a de inox na parede);</li>
 * <li>NA CALÇADA DA FRENTE DO MERCADO (daCalcada, no mundo pelo Mobiliar: a base 3 da 3I), fora das células da 3I e da 3D;</li>
 * <li>NO METRÔ (doMetro, pela base 10: o InterioresDoMetro.construir), nas células de chão de bloco inteiro que a 1F e a 3I deixaram vazias (a
 * de aro e a seletiva na plataforma e no mezanino) e na frente das paredes de azulejo (a de inox);</li>
 * <li>NO ABRIGO DA AVENIDA (noAbrigo, no Rua3I.abrigo: o ponto da metrópole), a de aro ao lado do banco.</li>
 * </ul>
 */
public final class Rua4A {
	/** O sal da 4A na rua (único no SaisTest). */
	static final long SAL = 0x7A4A_DEC0_3000_4A05L;

	/** Os ambientes da lixeira seletiva (nos cômodos; a calçada, o metrô e o abrigo são de fora: o teste os conta à parte). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, EnumSet.of(Ambiente.PRACA, Ambiente.PATIO_DA_ESCOLA,
			Ambiente.SHOPPING, Ambiente.PLATAFORMA_DO_METRO, Ambiente.MEZANINO_DO_METRO));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	static final double NA_PRACA = 0.35;
	static final double DE_ARO_NA_PRACA = 0.40;
	static final double NO_PATIO = 0.30;
	static final double NO_SHOPPING = 0.35;
	static final double INOX_NO_SHOPPING = 0.30;
	static final double NA_FRENTE_DO_MERCADO = 0.15;
	/** Por célula de chão de bloco inteiro do metrô (a plataforma, a ilha, o mezanino) e por parede de azulejo. */
	static final double NO_CHAO_DO_METRO = 0.004;
	static final double NA_PAREDE_DO_METRO = 0.008;
	/** O ponto da avenida (o abrigo da metrópole). */
	static final double NO_ABRIGO = 0.20;
	/** A seletiva tombada (o estado: o modelo deitado). */
	static final double TOMBADA = 0.12;
	static final long CHAVE_DO_MERCADO = 0x4A05_0001L;

	private Rua4A() {
	}

	static double dado(long a, long b, int canal) {
		return (Povoados.mistura(a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ SAL ^ (long) canal << 56) >>> 11) * 0x1.0p-53;
	}

	/** A seletiva: inteira 50%, com um cesto virado 25%, com um faltando 25%. */
	static int varianteDaSeletiva(double u) {
		return u < 0.50 ? 0 : u < 0.75 ? 1 : 2;
	}

	/** A de aro: o saco inteiro 35%, rasgado com o lixo no pé 30%, sem o saco 20%, o poste torto 15%. */
	static int varianteDeAro(double u) {
		return u < 0.35 ? 3 : u < 0.65 ? 4 : u < 0.85 ? 5 : 6;
	}

	/** A de inox: na parede 40%, a portinhola aberta 25%, amassada 20%, caída no chão 15%. */
	static int varianteDeInox(double u) {
		return u < 0.40 ? 7 : u < 0.65 ? 8 : u < 0.85 ? 9 : 10;
	}

	/** O estado da seletiva (a tombada só na de 4 cores; o gasto é o desbotado do sol). */
	static Mobilia.Estado estado(int variante, double u) {
		if (variante <= 2 && u < TOMBADA) {
			return Mobilia.Estado.TOMBADO;
		}
		return u < 0.70 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
	}

	// ============================================================================================ nos cômodos

	/** O pós-passe da 4A da rua num cômodo: a praça, o pátio da escola, o corredor do shopping. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		int n = s.c.tamanho();
		switch (s.ambiente) {
			case PRACA -> {
				if (n >= 20 && r.nextDouble() < NA_PRACA) {
					solta(s, q, varianteDaSeletiva(r.nextDouble()));
					if (r.nextDouble() < DE_ARO_NA_PRACA) {
						solta(s, q, varianteDeAro(r.nextDouble()));
					}
				}
			}
			case PATIO_DA_ESCOLA -> {
				if (n >= 20 && r.nextDouble() < NO_PATIO) {
					solta(s, q, varianteDaSeletiva(r.nextDouble()));
				}
			}
			case SHOPPING -> {
				if (n >= 30 && r.nextDouble() < NO_SHOPPING) {
					for (int k = 1 + (n >= 120 && r.nextBoolean() ? 1 : 0); k > 0; k--) {
						encostada(s, q, varianteDaSeletiva(r.nextDouble()));
					}
				}
				if (n >= 30 && r.nextDouble() < INOX_NO_SHOPPING) {
					encostada(s, q, varianteDeInox(r.nextDouble()));
				}
			}
			default -> {
			}
		}
	}

	/** A lixeira solta numa célula livre (fora das emprestadas), sem a densidade. */
	static boolean solta(Interiores.Sala s, Interiores.Arranjo q, int variante) {
		for (int t = 0; t < 12; t++) {
			int i = s.c.celulas[q.r.nextInt(s.c.celulas.length)];
			if (s.c.entrada[i]) {
				continue;
			}
			if (Aeroporto4A.por(s, q, i % s.w, i / s.w, Mobilia.LIXEIRA_DE_COLETA_SELETIVA, q.r.nextInt(4), estado(variante, q.r.nextDouble()), variante)) {
				return true;
			}
		}
		return false;
	}

	/** A lixeira encostada numa parede (a de inox, presa nela; a seletiva, de costas para ela), virada para dentro. */
	static boolean encostada(Interiores.Sala s, Interiores.Arranjo q, int variante) {
		List<int[]> encostos = q.encostos(false);
		java.util.Collections.shuffle(encostos, new java.util.Random(q.r.nextLong()));
		for (int[] e : encostos) {
			if (Aeroporto4A.por(s, q, e[0], e[1], Mobilia.LIXEIRA_DE_COLETA_SELETIVA, e[2], estado(variante, q.r.nextDouble()), variante)) {
				return true;
			}
		}
		return false;
	}

	// ============================================================================================ a calçada da frente do mercado

	/**
	 * A seletiva (ou a de aro) na CALÇADA DA FRENTE do mercado (NA_FRENTE_DO_MERCADO dos mercados; a base 3 da 3I), fora das células da 3I e da 3D
	 * ('usadas'), longe do meio-fio. Vazio fora da 4A.
	 */
	public static List<Interiores.Movel> daCalcada(Rodovias rodovias, Planta planta, Predio p, List<Interiores.Movel> da3D) {
		if (!RegraDa4A.ativa() || p.tipo() != Predio.Tipo.MERCADO || Interiores.dado(p.semente(), SAL, CHAVE_DO_MERCADO) >= NA_FRENTE_DO_MERCADO) {
			return List.of();
		}
		List<Trecho> vias = new ArrayList<>();
		for (Trecho t : rodovias.trechosPerto(p.x0() - 12, p.z0() - 12, p.x1() + 12, p.z1() + 12)) {
			if (!t.ferrovia()) {
				vias.add(t);
			}
		}
		List<Rua3I.Frente> frente = Rua3I.calcadaDaFrente(rodovias, vias, p);
		if (frente.isEmpty()) {
			return List.of();
		}
		Set<Long> usadas = new HashSet<>();
		for (Rua3I.Item i : Rua3I.doPredio(rodovias, planta, p)) {
			usadas.add(Interiores3D.chave(i.x(), i.z()));
		}
		for (Interiores.Movel m : da3D) {
			usadas.add(Interiores3D.chave(m.x(), m.z()));
		}
		Rua3I.Frente f = Interiores3D.achar(frente, usadas, 2, true, Interiores.dado(p.semente(), SAL, CHAVE_DO_MERCADO + 1));
		if (f == null) {
			return List.of();
		}
		double u = Interiores.dado(p.semente(), SAL, CHAVE_DO_MERCADO + 2);
		int variante = u < 0.6 ? varianteDaSeletiva(Interiores.dado(p.semente(), SAL, CHAVE_DO_MERCADO + 3)) : varianteDeAro(Interiores.dado(p.semente(), SAL,
				CHAVE_DO_MERCADO + 3));
		List<Interiores.Movel> saida = new ArrayList<>();
		Interiores3D.naCalcada(saida, usadas, f, Mobilia.LIXEIRA_DE_COLETA_SELETIVA, f.rumo(), estado(variante, Interiores.dado(p.semente(), SAL,
				CHAVE_DO_MERCADO + 4)), variante);
		return saida;
	}

	// ============================================================================================ o abrigo da avenida

	/**
	 * A de aro AO LADO DO BANCO do ponto da avenida (o abrigo da metrópole, NO_ABRIGO deles; chamado no fim do Rua3I.abrigo): a célula do chão
	 * colada num banco, fora do abrigo ('dele') e das células da 3I ('usadas'), virada para a rua (o rumo do banco). Nada fora da 4A.
	 */
	static void noAbrigo(Sinalizacao.Objeto o, Povoados.Povoado cidade, Set<Long> dele, Set<Long> usadas, List<Sinalizacao.Bloco> bancos,
			List<Rua3I.Item> saida) {
		if (!RegraDa4A.ativa() || o.tipo() != Sinalizacao.Tipo.PONTO_METROPOLE || cidade.tipo() != Povoados.Tipo.METROPOLE
				|| dado(o.x(), o.z(), 1) >= NO_ABRIGO) {
			return;
		}
		// a revisão das fotos (10/11/2026): a frente do banco é a RUA (a laje do asfalto: o mundo recusava a de aro ali) e as costas, o vidro; a
		// lixeira vai NA PLATAFORMA DO PONTO, de lado do banco, até 2 adiante (a ponta da plataforma, sem banco nem poste no nível dele)
		Set<Long> plataforma = new HashSet<>();
		Set<Long> tomadas = new HashSet<>();
		for (Sinalizacao.Bloco x : o.blocos()) {
			long k = ((long) x.x() << 32) ^ (x.z() & 0xFFFFFFFFL);
			if (x.coisa() == Sinalizacao.Coisa.PLATAFORMA) {
				plataforma.add(k ^ ((long) x.y() << 20));
			} else {
				tomadas.add(k ^ ((long) x.y() << 20));
			}
		}
		int ini = (int) (dado(o.x(), o.z(), 2) * 2);
		for (Sinalizacao.Bloco b : bancos) {
			for (int q = 0; q < 2; q++) {
				int d = (b.rumo() + 1 + 2 * ((ini + q) & 1)) & 3;
				for (int passo = 1; passo <= 2; passo++) {
					int x = b.x() + passo * Comodos.DX[d];
					int z = b.z() + passo * Comodos.DZ[d];
					long k = ((long) x << 32) ^ (z & 0xFFFFFFFFL);
					if (usadas.contains(k) || !plataforma.contains(k ^ ((long) (b.y() - 1) << 20)) || tomadas.contains(k ^ ((long) b.y() << 20))
							|| tomadas.contains(k ^ ((long) (b.y() + 1) << 20))) {
						continue;
					}
					usadas.add(k);
					int variante = varianteDeAro(dado(x, z, 3));
					saida.add(new Rua3I.Item(x, b.y(), z, Mobilia.LIXEIRA_DE_COLETA_SELETIVA, (int) (dado(x, z, 4) * 4), estado(variante, dado(x, z, 5)),
							variante, Rua3I.Apoio.CHAO));
					return;
				}
			}
		}
	}

	// ============================================================================================ o metrô

	/** Um item da 4A no metrô: o y é o do bloco dele (um acima do piso); 'parede' diz se é a de inox de costas para a parede de azulejo. */
	public record NoMetro(int x, int y, int z, int rumo, Mobilia.Estado estado, int variante, boolean parede, Ambiente onde) {
	}

	/**
	 * As lixeiras do metrô no retângulo (a conta pura, pela base 10): nas células de chão de bloco inteiro da plataforma, da ilha e do mezanino
	 * que a 1F e a 3I deixaram vazias (a de aro 70%, a seletiva 30%) e na frente das paredes de azulejo (a de inox), uma vez por célula.
	 */
	public static List<NoMetro> doMetro(PlantaDoMetro metro, int x0, int z0, int x1, int z1) {
		List<NoMetro> saida = new ArrayList<>();
		if (!RegraDa4A.ativa()) {
			return saida;
		}
		long s = metro.semente();
		Map<Long, com.devilsden.ruinas.estrada.PlanoDoMetro.Plano> planos = new java.util.HashMap<>();
		Set<Long> usadas = new HashSet<>();
		for (Interiores.Movel m : InterioresDoMetro.doMetro(metro, x0, z0, x1, z1)) {
			usadas.add(Metro3I.chave(m.x(), m.z()));
		}
		if (RegraDa3I.ativa()) {
			for (Metro3I.Peca p : Metro3I.doMetro(metro, x0, z0, x1, z1)) {
				usadas.add(Metro3I.chave(p.x(), p.z()));
			}
		}
		for (ChaoDoMetro c : metro.chaoEm(x0, z0, x1, z1)) {
			boolean serve = c.chao() == PlantaDoMetro.Chao.PLATAFORMA || c.chao() == PlantaDoMetro.Chao.ILHA || c.chao() == PlantaDoMetro.Chao.MEZANINO;
			if (!serve || metro.naLaje(c) || dado(s ^ c.x(), c.z(), 10) >= NO_CHAO_DO_METRO || !usadas.add(Metro3I.chave(c.x(), c.z()))) {
				continue;
			}
			double u = dado(s ^ c.x(), c.z(), 11);
			int variante = u < 0.7 ? varianteDeAro(dado(s ^ c.x(), c.z(), 12)) : varianteDaSeletiva(dado(s ^ c.x(), c.z(), 12));
			if (!assenta(metro, planos, c.x(), c.y() + 1, c.z())) {
				continue;
			}
			saida.add(new NoMetro(c.x(), c.y() + 1, c.z(), (int) (dado(s ^ c.x(), c.z(), 13) * 4), estado(variante, dado(s ^ c.x(), c.z(), 14)), variante,
					false, InterioresDoMetro.ambiente(c.chao())));
		}
		for (ParedeDeAzulejo p : metro.paredesEm(x0, z0, x1, z1)) {
			boolean serve = p.de() == PlantaDoMetro.Chao.PLATAFORMA || p.de() == PlantaDoMetro.Chao.ILHA || p.de() == PlantaDoMetro.Chao.MEZANINO;
			if (p.altura() < 2 || !serve || dado(s ^ p.x(), p.z(), 15) >= NA_PAREDE_DO_METRO
					|| !usadas.add(Metro3I.chave(p.x(), p.z()))) {
				continue;
			}
			int variante = varianteDeInox(dado(s ^ p.x(), p.z(), 16));
			// a prova do mundo (a revisão das fotos, 10/11/2026: a de inox do ponto da conta não estava no jogo): o ar e o chão firme no plano do
			// chunk; a parede de azulejo da estação de meia-laje tem o chão de meio bloco na frente, e o mundo recusa
			if (!assenta(metro, planos, p.x(), p.y() + 1, p.z())) {
				continue;
			}
			saida.add(new NoMetro(p.x(), p.y() + 1, p.z(), (p.rumo() + 2) & 3, estado(variante, dado(s ^ p.x(), p.z(), 17)), variante, true,
					InterioresDoMetro.ambiente(p.de())));
		}
		return saida;
	}

	/**
	 * A lixeira ASSENTA no plano do metrô (o PlanoDoMetro do chunk dela, o mesmo que o ObrasDoMetro constrói antes da decoração; a prova do
	 * conserto do metrô, InterioresDoMetro.assentaNoPlano): o ar no bloco dela e o chão firme embaixo (não a meia-laje). É o que o Mobiliar.cabe
	 * confere no mundo: a conta só conta o que o mundo aceita.
	 */
	private static boolean assenta(PlantaDoMetro metro, Map<Long, com.devilsden.ruinas.estrada.PlanoDoMetro.Plano> planos, int x, int y, int z) {
		com.devilsden.ruinas.estrada.PlanoDoMetro.Plano plano = planos.computeIfAbsent(LixoNasRuas.chave(x >> 4, z >> 4),
				k -> com.devilsden.ruinas.estrada.PlanoDoMetro.doChunk(metro, x & ~15, z & ~15));
		return InterioresDoMetro.assentaNoPlano(new Interiores.Movel(x, y, z, Mobilia.LIXEIRA_DE_COLETA_SELETIVA, 0, Mobilia.Estado.INTEIRO, false, 0),
				plano);
	}

	/**
	 * As lixeiras do metrô no chunk de canto (x0, z0) (chamado pelo InterioresDoMetro.construir, depois do metrô da 3I): só onde o mundo tem ar,
	 * a face firme embaixo e nenhum veículo; a de inox com a parede firme atrás (dentro do chunk). Diz se pôs alguma.
	 */
	static boolean construirNoMetro(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		if (!RegraDa4A.ativa()) {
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
			for (NoMetro m : doMetro(metro, x0, z0, x0 + 15, z0 + 15)) {
				if (m.x() < x0 || m.x() > x0 + 15 || m.z() < z0 || m.z() > z0 + 15) {
					continue;
				}
				if (veiculos == null) {
					veiculos = Mobiliar.veiculos(rodovias, x0, z0);
				}
				if (!Mobiliar.cabe(level, pos, m.x(), m.y(), m.z(), veiculos)) {
					continue;
				}
				if (m.parede()) {
					Direction frente = com.devilsden.decoracao.bloco.BlocoMovel.direcao(m.rumo());
					int bx = m.x() - frente.getStepX();
					int bz = m.z() - frente.getStepZ();
					if (bx >= x0 && bx <= x0 + 15 && bz >= z0 && bz <= z0 + 15 && !level.getBlockState(pos.set(bx, m.y(), bz)).isFaceSturdy(level, pos, frente)) {
						continue;
					}
				}
				level.setBlock(pos.set(m.x(), m.y(), m.z()),
						BlocosDaDecoracao.bloco(Mobilia.LIXEIRA_DE_COLETA_SELETIVA).estado(m.rumo(), m.estado(), m.variante()), 2);
				fez = true;
			}
		}
		return fez;
	}
}
