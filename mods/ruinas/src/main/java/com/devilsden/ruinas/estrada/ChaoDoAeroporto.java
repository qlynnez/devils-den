package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Biruta;
import com.devilsden.ruinas.bloco.LuzDePista;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.PlacaDeConcreto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Base;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Cerca;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Superficie;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O AEROPORTO CONSTRUÍDO NO CHUNK (M4A1d), em dois passos do Estrada.place (só nas colunas do próprio chunk):
 * - aplainar (logo depois da Terraplenagem, antes das ruas e do acesso): o chão num nível só, H, dentro da cerca (o aterro do
 *   bioma, o corte com o "derrubar" das árvores, a sub-base de cascalho debaixo do pavimento), e a volta ao natural em 48
 *   blocos fora dela (a mistura); a superfície de cada coluna (a PlantaDoAeroporto: a pista e as pinturas, a taxiway, o
 *   pátio, a terra), as dunas de areia por cima, os arbustos mortos e as crateras (o fundo de rocha destruída ou cascalho,
 *   a borda rachada com o entulho, os pedaços arremessados);
 * - mobiliar (depois das ruas, dos trilhos e dos postes, antes dos prédios): a cerca de alambrado, os mastros de luz do
 *   pátio, as luzes de borda da pista, as birutas, as luzes de aproximação (as de fora da cerca, no chão natural) e os
 *   tambores do pátio. Nada fica voando: cada peça só nasce em cima de chão firme e no lugar livre. Os equipamentos de solo
 *   (o caminhão da escada, o trator e as carretas de bagagem) são veículos do mod Carros desde o ajuste do M4A1 (07/10/2026:
 *   NoAeroporto, no gancho Estrada.DEPOIS). Os postes (o mastro com a coroa, o da biruta, o de aproximação e o da cerca)
 *   saem com as juntas dos postes da rua (PlantaDoAeroporto.pecas e Estrada.estadoDaPeca; as juntas em toda parte,
 *   07/10/2026): a luminária presa no braço, o toco com as lascas, o caído no chão.
 * As ruas de dentro e o acesso são trechos (a Estrada os constrói, vendo o chão já em H); os prédios, da Construcao.
 * O ACIDENTE de avião (M4A2e1, 08/10/2026; PlantaDoAeroporto.marca): no aplainar, o corredor dele fora da cerca (H no núcleo, a
 * volta ao chão de antes na borda, até 60 da cerca: o alvo e o noChao da planta), o SULCO na terra (o fundo de terra revirada, a
 * terra jogada dos lados) e o CHÃO QUEIMADO do fogo dele (o chao_queimado na terra, o concreto_queimado no pavimento: a fuligem
 * da superfície); no mobiliar, a luz de aproximação caída no caminho. O fogo das cenas do mod Carros é do mod Carros.
 */
public final class ChaoDoAeroporto {
	private ChaoDoAeroporto() {
	}

	/** O chão, o pavimento, as pinturas, as dunas e as crateras dos aeroportos neste chunk; diz se mexeu em algo. */
	public static boolean aplainar(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<PlantaDoAeroporto> perto = rodovias.aeroportos().perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Desgaste d = rodovias.desgaste();
		boolean fez = false;
		for (PlantaDoAeroporto p : perto) {
			int h = p.altura();
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					if (!p.noChao(x, z)) {
						continue;
					}
					// o chão real (vê as crateras e as ravinas do gerador), lido antes do primeiro bloco posto na coluna
					int chao = Estrada.chao(level, pos, x, z);
					int alvo = p.alvo(x, z, chao);
					boolean dentro = p.dentro(x, z);
					// fora da cerca, a marca do acidente no corredor (o sulco, o chão queimado)
					PlantaDoAeroporto.Marca marca = dentro ? null : p.marca(x, z);
					if (!dentro && alvo == chao && marca == null) {
						continue;
					}
					Piso piso = Piso.de(level.getBiome(pos.set(x, alvo, z)));
					BlockState topo = level.getBlockState(pos.set(x, chao, z));
					if (!level.getFluidState(pos.set(x, chao + 1, z)).isEmpty()) {
						topo = piso.acostamento.defaultBlockState();
					}
					if (alvo > chao) {
						BlockState aterro = piso.aterro.defaultBlockState();
						for (int y = chao; y < alvo; y++) {
							level.setBlock(pos.set(x, y, z), aterro, 2);
						}
					}
					Estrada.limparAcima(level, pos, x, alvo + 1, z);
					fez = true;
					if (!dentro) {
						boolean queimado = marca != null && marca.fuligem();
						level.setBlock(pos.set(x, alvo, z), queimado ? BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState() : topo, 2);
						if (marca != null && marca.sulco() != 0) {
							sulco(level, pos, piso, x, alvo, z, marca.sulco(), queimado);
						}
						continue;
					}
					superficie(level, pos, p, d, piso, x, h, z);
				}
			}
		}
		return fez;
	}

	/** O topo de uma coluna de dentro da cerca, em H: o pavimento (com a sub-base), a tinta, a duna, o arbusto e a cratera. */
	private static void superficie(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAeroporto p, Desgaste d, Piso piso, int x, int h,
			int z) {
		Superficie s = p.superficie(x, z);
		if (s.pavimento()) {
			level.setBlock(pos.set(x, h - 1, z), Blocks.GRAVEL.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(x, h, z), bloco(s, piso, d, x, z), 2);
		// o sulco do acidente na terra (M4A2e1): no lugar da duna e do arbusto; a planta não o põe na cratera
		PlantaDoAeroporto.Marca marca = s.base() == Base.TERRA ? p.marca(x, z) : null;
		if (marca != null && marca.sulco() != 0) {
			sulco(level, pos, piso, x, h, z, marca.sulco(), s.fuligem());
			return;
		}
		// a duna que atravessa a pista (a areia que engoliu: mais no deserto) e, onde é grossa, o monte por cima
		double duna = p.duna(x, z, piso == Piso.ARENOSO);
		if (duna > 0 && d.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna) {
			level.setBlock(pos.set(x, h, z), piso.cobertura.defaultBlockState(), 2);
			if (piso.monte != null && duna > 0.5 && d.ruido(x, z, 3.0, Aeroportos.R_MONTE) < duna - 0.35) {
				level.setBlock(pos.set(x, h + 1, z), piso.monte.defaultBlockState(), 2);
			}
		} else if (s.base() == Base.TERRA && piso == Piso.DE_TERRA && d.dado(x, z, Aeroportos.R_ARBUSTO) < 0.015) {
			level.setBlock(pos.set(x, h + 1, z), Blocks.DEAD_BUSH.defaultBlockState(), 2);
		}
		int[] c = p.crateraEm(x, z);
		if (c == null) {
			return;
		}
		if (c[0] > 0) {
			// o miolo: o ar até H (e o que estava em cima), o fundo de rocha destruída ou cascalho (sempre sobre chão firme)
			int fundo = h - c[0];
			for (int y = fundo + 1; y <= h + 1; y++) {
				level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
			}
			double r = d.dado(x, z, Aeroportos.R_FUNDO);
			level.setBlock(pos.set(x, fundo, z), (r < 0.55 ? BlocosTerra.ROCHA_DESTRUIDA : Blocks.GRAVEL).defaultBlockState(), 2);
			if (c[0] >= 2 && r > 0.8) {
				level.setBlock(pos.set(x, fundo + 1, z), BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
			}
			return;
		}
		if (c[1] > 0 && s.pavimento()) {
			level.setBlock(pos.set(x, h, z), (s.base() == Base.PLACA ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.ASFALTO_RACHADO).defaultBlockState(), 2);
		}
		if (c[1] == 2 && level.getBlockState(pos.set(x, h + 1, z)).isAir()) {
			level.setBlock(pos, BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
		} else if (c[2] > 0 && level.getBlockState(pos.set(x, h + 1, z)).isAir()) {
			level.setBlock(pos, BlocosRuinas.CONCRETO_RACHADO.defaultBlockState(), 2);
		}
	}

	/**
	 * O sulco do acidente (M4A2e1) na coluna com o topo do chão em 'y': o fundo (sulco −1 ou −2: o ar até y e a terra revirada do
	 * bioma no fundo, queimada se a coluna tem fuligem) ou a terra jogada (+1: o bloco de terra do bioma em cima do chão, se o lugar
	 * está livre). A PlantaDoAeroporto.chaoDoDestroco conta o mesmo.
	 */
	private static void sulco(WorldGenLevel level, BlockPos.MutableBlockPos pos, Piso piso, int x, int y, int z, int sulco, boolean queimado) {
		if (sulco > 0) {
			colocarSeLivre(level, pos.set(x, y + 1, z), piso.acostamento.defaultBlockState());
			return;
		}
		for (int k = y + sulco + 1; k <= y; k++) {
			level.setBlock(pos.set(x, k, z), Blocks.AIR.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(x, y + sulco, z), (queimado ? BlocosDoAeroporto.CHAO_QUEIMADO : piso.acostamento).defaultBlockState(), 2);
	}

	/**
	 * O bloco do topo pela superfície da planta e pelo bioma (o asfalto, o buraco e a terra são os da rodovia do bioma). A fuligem
	 * do acidente (M4A2e1): o chao_queimado na terra, o concreto_queimado no pavimento.
	 */
	static BlockState bloco(Superficie s, Piso piso, Desgaste d, int x, int z) {
		if (s.fuligem()) {
			return (s.base() == Base.TERRA ? BlocosDoAeroporto.CHAO_QUEIMADO : BlocosDoAeroporto.CONCRETO_QUEIMADO).defaultBlockState();
		}
		if (s.base() == Base.TERRA) {
			return piso.acostamento.defaultBlockState();
		}
		boolean placa = s.base() == Base.PLACA;
		switch (s.tinta()) {
			case BRANCA:
				return BlocosDoAeroporto.PINTURA_BRANCA.defaultBlockState();
			case AMARELA:
				return BlocosDoAeroporto.PINTURA_AMARELA.defaultBlockState();
			case FAIXA_EM_X:
			case FAIXA_EM_Z:
				Direction.Axis eixo = s.tinta() == PlantaDoAeroporto.Tinta.FAIXA_EM_X ? Direction.Axis.X : Direction.Axis.Z;
				return (placa ? BlocosDoAeroporto.FAIXA_AMARELA : BlocosRuinas.ASFALTO_COM_FAIXA).defaultBlockState().setValue(AsfaltoComFaixa.EIXO, eixo);
			default:
				break;
		}
		if (s.buraco()) {
			return piso.buraco.defaultBlockState();
		}
		if (placa) {
			return s.rachado() ? BlocosRuinas.CONCRETO_RACHADO.defaultBlockState()
					: BlocosDoAeroporto.PLACA_DE_CONCRETO.defaultBlockState().setValue(PlacaDeConcreto.JUNTA, PlacaDeConcreto.Junta.deBits(s.junta()));
		}
		if (s.rachado()) {
			return BlocosRuinas.ASFALTO_RACHADO.defaultBlockState();
		}
		Block asfalto = d.ruido(x, z, 6.0, 10) < piso.chanceAsfalto ? piso.asfalto : piso.alternativa;
		return asfalto.defaultBlockState();
	}

	// ============================================================================================ a mobília
	/** A cerca e a mobília dos aeroportos neste chunk; diz se pôs algo. */
	public static boolean mobiliar(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<PlantaDoAeroporto> perto = rodovias.aeroportos().perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (PlantaDoAeroporto p : perto) {
			int h = p.altura();
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Cerca c = p.cerca(x, z);
					if (c == null || !firme(level, pos, x, h, z)) {
						continue;
					}
					for (int y = h + 1; y <= h + c.poste(); y++) {
						// o trecho só com os tocos: o alto partido, com as lascas (as juntas em toda parte, 07/10/2026)
						BlockState poste = c.toco() && y == h + c.poste() ? BlocosRuinas.PECA_DO_POSTE.defaultBlockState()
								.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue((c.lascas() + 2) & 3))
								.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.TOCO) : BlocosRuinas.POSTE.defaultBlockState();
						fez |= colocarSeLivre(level, pos.set(x, y, z), poste);
					}
					BlockState painel = BlocosRuinas.ALAMBRADO.defaultBlockState();
					painel = c.emX() ? painel.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true)
							: painel.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
					for (int y = h + 1; y <= h + c.painel(); y++) {
						fez |= colocarSeLivre(level, pos.set(x, y, z), painel);
					}
				}
			}
			for (Objeto o : p.objetosEm(x0, z0, x0 + 15, z0 + 15)) {
				fez |= objeto(level, pos, p, o, h, x0, z0);
			}
			// os miúdos do pátio (a 4R, AE 30): no chão firme e livre do pátio de placas, em volta dos tambores das posições
			for (int[] m : miudosDoPatio(p, x0, z0, x0 + 15, z0 + 15)) {
				if (!firme(level, pos, m[0], h, m[1])) {
					continue;
				}
				fez |= colocarSeLivre(level, pos.set(m[0], h + 1, m[1]), com.devilsden.ruinas.BlocosDa4R.MIUDOS_DO_PATIO.defaultBlockState()
						.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue(m[4])).setValue(com.devilsden.ruinas.BlocosDa4R.FORMA_6, m[2])
						.setValue(com.devilsden.ruinas.BlocosDa4R.ESPELHO, m[3] == 1));
			}
		}
		return fez;
	}

	/** A chance de uma posição (o tambor dela) ter os miúdos do pátio (⚑ a ficha: 30% das posições, de 1 a 3). */
	public static final double MIUDOS_NA_POSICAO = 0.30;

	/**
	 * OS MIÚDOS DO PÁTIO (a decoração parte 3, a onda 4, a frente 4R, AE 30; ⚑ proposta do agente), pela conta: de 1 a 3 em volta de 30% dos
	 * tambores das posições (a 2 a 4 blocos, no chão de placa ou de asfalto sem tinta: longe das faixas da pista e da taxiway), cada um {x, z, forma, espelho, rumo} (o colete,
	 * o abafador, os bastões, as etiquetas, a luva e a cinta, o monte); só os que caem em [x0, x1] × [z0, z1]. Nada na regra de antes.
	 */
	public static List<int[]> miudosDoPatio(PlantaDoAeroporto p, int x0, int z0, int x1, int z1) {
		List<int[]> l = new java.util.ArrayList<>();
		if (!com.devilsden.ruinas.cidade.RegraDa4R.ativa()) {
			return l;
		}
		for (Objeto o : p.objetosEm(x0 - 4, z0 - 4, x1 + 4, z1 + 4)) {
			if (o.coisa() != PlantaDoAeroporto.Coisa.TAMBOR) {
				continue;
			}
			java.util.SplittableRandom r = new java.util.SplittableRandom(com.devilsden.ruinas.povoado.Povoados.mistura(((long) o.x() << 32)
					^ (o.z() & 0xFFFFFFFFL) ^ 0x0B3A_4E00_0004_2697L));
			if (r.nextDouble() >= MIUDOS_NA_POSICAO) {
				continue;
			}
			int n = 1 + r.nextInt(3);
			for (int i = 0; i < n; i++) {
				int x = o.x() + (r.nextBoolean() ? 1 : -1) * (2 + r.nextInt(3));
				int z = o.z() + (r.nextBoolean() ? 1 : -1) * r.nextInt(4);
				double u = r.nextDouble();
				int forma = u < 0.22 ? 0 : u < 0.40 ? 1 : u < 0.58 ? 2 : u < 0.76 ? 3 : u < 0.90 ? 4 : 5;
				int espelho = r.nextBoolean() ? 1 : 0;
				int rumo = r.nextInt(4);
				PlantaDoAeroporto.Superficie s = p.superficie(x, z);
				if (x < x0 || x > x1 || z < z0 || z > z1 || s == null || s.base() == PlantaDoAeroporto.Base.TERRA || s.tinta() != PlantaDoAeroporto.Tinta.NENHUMA) {
					continue;
				}
				l.add(new int[] {x, z, forma, espelho, rumo});
			}
		}
		return l;
	}

	private static boolean objeto(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAeroporto p, Objeto o, int h, int x0, int z0) {
		boolean noChunk = o.x() >= x0 && o.x() <= x0 + 15 && o.z() >= z0 && o.z() <= z0 + 15;
		Direction rumo = Direction.from2DDataValue((o.rumo() + 2) & 3);
		switch (o.coisa()) {
			case MASTRO -> {
				return poste(level, pos, p, o, h, o.altura(), x0, z0);
			}
			case APROXIMACAO -> {
				if (o.estado() == 2) {
					// a caída no caminho do acidente (M4A2e1; só dentro da cerca, em H): o toco no pé e o cano no chão, como a biruta caída
					return escreverPoste(level, pos, o, h, 1, x0, z0);
				}
				if (!noChunk) {
					return false;
				}
				int chao = o.fora() ? Estrada.chao(level, pos, o.x(), o.z()) : h;
				if (!firme(level, pos, o.x(), chao, o.z())) {
					return false;
				}
				int topo = o.estado() == 0 ? Math.max(chao + 3, h + 3) : chao + 2 + ((o.x() + o.z()) & 1);
				if (escreverPoste(level, pos, o, chao, topo - chao - 1, x0, z0) && o.estado() == 0) {
					colocarSeLivre(level, pos.set(o.x(), topo, o.z()), BlocosDoAeroporto.LUZ_DE_PISTA.defaultBlockState());
				}
				return true;
			}
			case LUZ -> {
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				return colocarSeLivre(level, pos.set(o.x(), h + 1, o.z()), BlocosDoAeroporto.LUZ_DE_PISTA.defaultBlockState()
						.setValue(LuzDePista.ESTADO, o.estado() == 1 ? LuzDePista.Estado.QUEBRADA : LuzDePista.Estado.INTEIRA));
			}
			case BIRUTA -> {
				// o poste (ou o caído); a biruta em cima do poste que chegou inteiro, no chunk do pé
				boolean inteiro = poste(level, pos, p, o, h, o.altura(), x0, z0);
				if (!inteiro || !noChunk || o.estado() == 3) {
					return inteiro;
				}
				Biruta.Estado e = o.estado() == 0 ? Biruta.Estado.INTEIRA : o.estado() == 1 ? Biruta.Estado.RASGADA : Biruta.Estado.SEM_PANO;
				colocarSeLivre(level, pos.set(o.x(), h + o.altura() + 1, o.z()), BlocosDoAeroporto.BIRUTA.defaultBlockState()
						.setValue(HorizontalDirectionalBlock.FACING, rumo).setValue(Biruta.ESTADO, e));
				return true;
			}
			case TAMBOR, PNEUS -> {
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				return colocarSeLivre(level, pos.set(o.x(), h + 1, o.z()),
						(o.coisa() == PlantaDoAeroporto.Coisa.TAMBOR ? BlocosRuinas.TAMBOR : BlocosRuinas.PNEUS).defaultBlockState());
			}
			default -> {
				return false;
			}
		}
	}

	/**
	 * O mastro de luz e o poste da biruta, em H, pelas peças da planta (PlantaDoAeroporto.pecas; as juntas em toda parte,
	 * 07/10/2026). Em pé: o cano no chunk do pé, só em chão firme, e a COROA do mastro inteiro (as barras com as luminárias
	 * penduradas), que passa 1 bloco para cada lado: o chunk vizinho põe a parte dele sem ver o pé, e por isso o mastro
	 * inteiro só existe onde a conta diz que o chão do pé é firme em H (firmeEmH), nos dois chunks. Caído: o toco no pé (em
	 * chão firme) e o resto no chão, nas o.deitado() colunas que a planta decidiu (PlantaDoAeroporto.deitar: o chão firme e
	 * livre em H pela conta); a coluna que o mundo não deixa (o que a conta não sabe) só fica sem a peça. O comprimento não
	 * sai do mundo: um chunk não vê se o caminho falhou antes, no vizinho (a ponta ficava solta, longe do toco). Diz se o
	 * cano em pé chegou inteiro (no chunk do pé; o de fora diz se pôs algo).
	 */
	private static boolean poste(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAeroporto p, Objeto o, int h, int alto, int x0, int z0) {
		boolean coroa = o.coisa() == PlantaDoAeroporto.Coisa.MASTRO && o.estado() == 0;
		if (coroa && !p.firmeEmH(o.x(), o.z())) {
			return false;
		}
		return escreverPoste(level, pos, o, h, alto, x0, z0);
	}

	/**
	 * Escreve as peças do poste do objeto, com o pé um acima de 'chao', só nas colunas do chunk. O cano em pé (no chunk do pé)
	 * só em chão firme, e para no primeiro bloco que não cabe (aí não há coroa nesse chunk); o braço e a luminária da coroa no
	 * chunk vizinho, pela conta; o deitado e a luminária caída, cada coluna no chão firme. Diz se o cano em pé chegou inteiro
	 * (ou, fora do chunk do pé, se pôs alguma peça).
	 */
	private static boolean escreverPoste(WorldGenLevel level, BlockPos.MutableBlockPos pos, Objeto o, int chao, int alto, int x0, int z0) {
		boolean noChunk = o.x() >= x0 && o.x() <= x0 + 15 && o.z() >= z0 && o.z() <= z0 + 15;
		boolean emPe = noChunk && firme(level, pos, o.x(), chao, o.z());
		boolean fez = false;
		for (PostesDeLuz.Peca c : PlantaDoAeroporto.pecas(o, alto)) {
			int x = o.x() + c.dx();
			int z = o.z() + c.dz();
			if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
				continue;
			}
			int y = chao + 1 + c.dy();
			switch (c.parte()) {
				case POSTE -> {
					if (emPe) {
						emPe = colocarSeLivre(level, pos.set(x, y, z), Estrada.estadoDaPeca(c, false));
						fez |= emPe;
					}
				}
				case BRACO, LUMINARIA -> {
					// a coroa: no chunk do pé, só se o cano chegou até ela; no vizinho, pela conta
					if (!noChunk || emPe) {
						fez |= colocarSeLivre(level, pos.set(x, y, z), Estrada.estadoDaPeca(c, false));
					}
				}
				case DEITADO, LUMINARIA_CAIDA -> {
					if (firme(level, pos, x, chao, z)) {
						fez |= colocarSeLivre(level, pos.set(x, y, z), Estrada.estadoDaPeca(c, false));
					}
				}
				default -> {
				}
			}
		}
		return noChunk ? emPe : fez;
	}

	/** O bloco em (x, y, z) é firme por cima e o de cima está livre? */
	private static boolean firme(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
		BlockState embaixo = level.getBlockState(pos.set(x, y, z));
		return embaixo.isFaceSturdy(level, pos, Direction.UP) && level.getBlockState(pos.set(x, y + 1, z)).canBeReplaced();
	}

	/** Põe o bloco se o lugar estiver livre (ar ou planta, sem líquido); diz se pôs. */
	private static boolean colocarSeLivre(WorldGenLevel level, BlockPos pos, BlockState estado) {
		BlockState atual = level.getBlockState(pos);
		if (!atual.canBeReplaced() || !atual.getFluidState().isEmpty()) {
			return false;
		}
		level.setBlock(pos, estado, 2);
		return true;
	}
}
