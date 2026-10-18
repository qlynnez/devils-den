package com.devilsden.ruinas.mineradora;

import java.util.List;

import com.devilsden.ruinas.BlocosDaMineradora;
import com.devilsden.ruinas.BlocosDoAterroSanitario;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Camadas;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Chao;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora.Monte;
import com.devilsden.ruinas.povoado.Povoados;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A MINERADORA CONSTRUÍDA NO CHUNK (a decoração parte 3, a frente 1M, 18/10/2026; a planta é a PlantaDaMineradora), num passo do
 * Estrada.place depois da energia (o nível 7; antes das ruas: o acesso termina na beira da rodovia, e a Estrada faz o talude dela por
 * cima), só nas colunas do chunk:
 * <ul>
 * <li>o CHÃO de cada coluna pela conta (o alvo da planta): o pátio de cascalho, terra e pó de pedra, a pista, o estacionamento e a estrada de
 * mina em H; o DECK do britador e a rampa dele; as PILHAS (o material da pilha por dentro e as camadas de 2 px por cima: o cone sem degrau);
 * a CAVA (o aterro e o corte em rocha), com a FACE exposta de cada degrau na rocha da mina (o lado com as meias-canas) e, nas faces do
 * minério, o minério de ferro empobrecido em veios; a berma de rocha, o fundo, o talude desabado de rachão e entulho, a bacia de lodo seco e
 * a pilha de desmonte; a RAMPA de cascalho; as bancadas de cima cortadas no morro (a encosta). O que estava acima sai; o líquido que o corte
 * achasse vira rocha (nada de água nem de lava à mostra);</li>
 * <li>o que fica em cima: o ALAMBRADO, as LEIRAS (o cordão de cascalho e rachão), os MATACÕES e o mato seco das bermas;</li>
 * <li>as OBRAS (a guarita, a cancela, o britador; na grande, o escritório e a oficina), giradas pela frente do sítio;</li>
 * <li>as CORREIAS (o trecho de correia, onde o mundo tem ar) e os CAVALETES de viga até o chão.</li>
 * </ul>
 * Fora do alcance de alguma mina, nada: devolve false sem tocar no mundo. Os caminhões fora de estrada são do mod Carros (NaMineradora).
 */
public final class ObrasDaMineradora {
	private static final int[][] VIZINHAS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	private ObrasDaMineradora() {
	}

	/** A mineradora neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		MineradorasDoMundo mundo = MineradorasDoMundo.de(rodovias);
		List<PlantaDaMineradora> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		Povoados povo = mundo.povoados();
		for (PlantaDaMineradora p : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Chao c = p.chao(x, z);
					if (c != Chao.FORA) {
						fez |= coluna(level, pos, p, povo, c, x, z);
					}
				}
			}
		}
		for (PlantaDaMineradora p : perto) {
			for (Colocada c : p.obras()) {
				fez |= obra(level, pos, c, x0, z0);
			}
			fez |= correias(level, pos, p, x0, z0);
		}
		return fez;
	}

	/** O bloco da pilha: o pó de pedra e o rachão na cor da rocha da mina; a brita é o cascalho das Ruínas; o minério, o do dono. */
	private static BlockState pilha(Monte m, int rocha) {
		return switch (m) {
			case BRITA -> BlocosRuinas.CASCALHO.defaultBlockState();
			case PO_DE_PEDRA -> PedraDaMina.naRocha(BlocosDaMineradora.PO_DE_PEDRA, rocha);
			case RACHAO -> PedraDaMina.naRocha(BlocosDaMineradora.RACHAO, rocha);
			case MINERIO -> BlocosDaMineradora.MINERIO_DE_FERRO_EMPOBRECIDO.defaultBlockState();
		};
	}

	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaMineradora p, Povoados povo, Chao c, int x, int z) {
		int natural = Estrada.chao(level, pos, x, z);
		int alvo = p.alvo(x, z, natural);
		if (c == Chao.MISTURA && alvo == natural) {
			return false;
		}
		BlockState topo = level.getBlockState(pos.set(x, natural, z));
		if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty() || topo.isAir()) {
			topo = Blocks.GRAVEL.defaultBlockState();
		}
		BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
		BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
		int rochaDaMina = p.sitio().rocha();
		BlockState rocha = BlocosDaMineradora.rochaDaCava(rochaDaMina).defaultBlockState();
		boolean daCava = c == Chao.CAVA || c == Chao.RAMPA || c == Chao.BANCADA;
		Object[] pl = c == Chao.PILHA ? p.topoDaPilha(x, z) : null;
		BlockState enche = daCava ? (c == Chao.RAMPA ? Blocks.GRAVEL.defaultBlockState() : rocha)
				: c == Chao.DECK || c == Chao.RAMPA_DO_DECK ? Blocks.GRAVEL.defaultBlockState() : pl != null ? pilha((Monte) pl[0], rochaDaMina) : aterro;
		// o aterro até o alvo; a pilha é do material dela desde o pátio (a comida pela pá mostra o corte na pilha, não na terra)
		int de = pl != null ? Math.min(natural, p.altura()) : natural;
		for (int y = de + 1; y < alvo; y++) {
			level.setBlock(pos.set(x, y, z), enche, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		// nada de líquido à mostra no corte (o lago do ermo que a cava cortasse): vira rocha
		for (int y = alvo - 3; y <= Math.max(alvo, natural) + 1; y++) {
			if (!level.getFluidState(pos.set(x, y, z)).isEmpty()) {
				level.setBlock(pos, y <= alvo ? rocha : Blocks.AIR.defaultBlockState(), 2);
			}
		}
		// a face exposta: os blocos desta coluna acima da vizinha mais baixa (o degrau da bancada), na rocha da mina; o minério nas faces dele
		if (c != Chao.FORA && c != Chao.MISTURA && c != Chao.TALUDE && c != Chao.ACESSO && c != Chao.PILHA && c != Chao.DECK
				&& c != Chao.RAMPA_DO_DECK) {
			int menor = alvo;
			int[] faceDela = null;
			for (int[] dv : VIZINHAS) {
				int nx = x + dv[0];
				int nz = z + dv[1];
				Chao cn = p.chao(nx, nz);
				if (cn == Chao.CAVA || cn == Chao.RAMPA || cn == Chao.BANCADA) {
					int an = p.alvo(nx, nz, natural);
					if (an < menor) {
						menor = an;
						faceDela = p.face(nx, nz);
					}
				}
			}
			boolean comMinerio = faceDela != null && p.minerioNaFace(faceDela[0], faceDela[1]);
			for (int y = Math.max(menor + 1, alvo - 48); y < alvo; y++) {
				boolean veio = comMinerio && ObrasDaIndustria.ruido(povo, x * 3 + y * 7, z * 3 - y * 5, 4, PlantaDaMineradora.R_FACE) > 0.5;
				level.setBlock(pos.set(x, y, z), veio ? BlocosDaMineradora.MINERIO_DE_FERRO_EMPOBRECIDO.defaultBlockState() : rocha, 2);
			}
		}
		double r = povo.dado(x, z, PlantaDaMineradora.R_RACHADO);
		double mancha = ObrasDaIndustria.ruido(povo, x, z, 6, PlantaDaMineradora.R_PATIO);
		BlockState po = PedraDaMina.naRocha(BlocosDaMineradora.PO_DE_PEDRA, rochaDaMina);
		BlockState rachao = PedraDaMina.naRocha(BlocosDaMineradora.RACHAO, rochaDaMina);
		BlockState novo = switch (c) {
			case ACESSO -> (r < 0.3 ? BlocosRuinas.ASFALTO_RACHADO : mancha < 0.12 ? Blocks.GRAVEL : BlocosRuinas.ASFALTO).defaultBlockState();
			case PISTA -> (mancha < 0.4 ? Blocks.GRAVEL : r < 0.5 ? BlocosRuinas.ASFALTO_RACHADO : BlocosRuinas.ASFALTO).defaultBlockState();
			case PATIO, CERCA, ESTACIONAMENTO -> mancha < 0.25 ? topo
					: mancha < 0.55 ? Blocks.GRAVEL.defaultBlockState() : mancha < 0.75 ? Blocks.COARSE_DIRT.defaultBlockState() : po;
			case ESTRADA -> r < 0.06 ? rachao : Blocks.GRAVEL.defaultBlockState();
			case DECK -> BlocosRuinas.CONCRETO.defaultBlockState();
			case RAMPA_DO_DECK, RAMPA -> Blocks.GRAVEL.defaultBlockState();
			case PILHA -> pl != null ? pilha((Monte) pl[0], rochaDaMina) : topo;
			case CAVA -> topoDaCava(p, povo, x, z, r, rocha, rochaDaMina);
			case BANCADA -> alvo < natural ? rocha : mancha < 0.5 ? topo : Blocks.GRAVEL.defaultBlockState();
			default -> topo;
		};
		level.setBlock(pos.set(x, alvo, z), novo, 2);
		// o que fica em cima da coluna
		if (c == Chao.CERCA) {
			cerca(level, pos, p, povo, x, z, alvo);
			return true;
		}
		if (pl != null) {
			int camadas = (int) pl[1];
			Monte m = (Monte) pl[0];
			if (camadas > 0 && camadas < 8 && (m == Monte.BRITA || m == Monte.PO_DE_PEDRA)) {
				level.setBlock(pos.set(x, alvo + 1, z), pilha(m, rochaDaMina).setValue(Camadas.CAMADAS, camadas), 2);
			} else if (camadas >= 4) {
				level.setBlock(pos.set(x, alvo + 1, z), pilha(m, rochaDaMina), 2);
			}
			return true;
		}
		int leira = p.leira(x, z, povo);
		for (int y = alvo + 1; y <= alvo + leira; y++) {
			level.setBlock(pos.set(x, y, z), povo.dado(x, y, z) < 0.3 ? rachao : Blocks.GRAVEL.defaultBlockState(), 2);
		}
		if (leira == 0 && p.matacao(x, z, povo)) {
			level.setBlock(pos.set(x, alvo + 1, z), rocha, 2);
		} else if (leira == 0 && p.mato(x, z, povo)) {
			BlockState arbusto = Blocks.DEAD_BUSH.defaultBlockState();
			if (arbusto.canSurvive(level, pos.set(x, alvo + 1, z)) && level.getBlockState(pos).isAir()) {
				level.setBlock(pos, arbusto, 2);
			}
		}
		return true;
	}

	/** O topo da coluna da cava: o desabado (o rachão e o entulho), a bacia (o lodo seco), a pilha de desmonte, ou a rocha com o pó e o cascalho. */
	private static BlockState topoDaCava(PlantaDaMineradora p, Povoados povo, int x, int z, double r, BlockState rocha, int rochaDaMina) {
		if (p.desabado(x, z)) {
			return r < 0.55 ? PedraDaMina.naRocha(BlocosDaMineradora.RACHAO, rochaDaMina)
					: (r < 0.8 ? BlocosRuinas.ENTULHO : Blocks.COARSE_DIRT).defaultBlockState();
		}
		if (p.bacia(x, z)) {
			return BlocosDoAterroSanitario.LODO_SECO.defaultBlockState();
		}
		Monte m = p.monteNaCava(x, z);
		if (m != null) {
			return pilha(m, rochaDaMina);
		}
		double s = ObrasDaIndustria.ruido(povo, x, z, 5, PlantaDaMineradora.R_CAVA);
		return s < 0.62 ? rocha : s < 0.82 ? PedraDaMina.naRocha(BlocosDaMineradora.PO_DE_PEDRA, rochaDaMina) : Blocks.GRAVEL.defaultBlockState();
	}

	/** O alambrado na coluna da cerca: o mourão de 2 ou o painel de 2 (o de cima some nos rasgos), com os buracos pelo ruído (o do aterro). */
	private static void cerca(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaMineradora p, Povoados povo, int x, int z, int h) {
		int qual = p.alambrado(x, z);
		double buraco = ObrasDaIndustria.ruido(povo, x, z, 4, PlantaDaMineradora.R_BURACO);
		if (qual == 0 || buraco < 0.18) {
			return;
		}
		for (int y = h + 1; y <= h + 2; y++) {
			if (qual == 1) {
				level.setBlock(pos.set(x, y, z), BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
			} else if (buraco > 0.3 || y == h + 1) {
				level.setBlock(pos.set(x, y, z), ObrasDaIndustria.painel(BlocosRuinas.ALAMBRADO, qual == 2), 2);
			}
		}
	}

	/** As correias da planta no chunk (só onde o mundo tem ar) e os cavaletes de viga do chão até elas. */
	private static boolean correias(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaMineradora p, int x0, int z0) {
		boolean fez = false;
		TrechoDeCorreia bloco = (TrechoDeCorreia) BlocosDaMineradora.TRECHO_DE_CORREIA;
		for (PlantaDaMineradora.BlocoDeCorreia b : p.correias()) {
			if (b.x() < x0 || b.x() > x0 + 15 || b.z() < z0 || b.z() > z0 + 15) {
				continue;
			}
			if (level.getBlockState(pos.set(b.x(), b.y(), b.z())).isAir()) {
				level.setBlock(pos, bloco.estado(ObrasDaIndustria.direcao(b.sobe()), b.nivel(), b.estado()), 2);
				fez = true;
			}
		}
		Block viga = BlocosRuinas.VIGA_DE_METAL;
		for (PlantaDaMineradora.Cavalete cv : p.cavaletes()) {
			if (cv.x() < x0 || cv.x() > x0 + 15 || cv.z() < z0 || cv.z() > z0 + 15) {
				continue;
			}
			for (int y = cv.y1(); y > cv.y1() - 48 && level.getBlockState(pos.set(cv.x(), y, cv.z())).isAir(); y--) {
				level.setBlock(pos, viga.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
				fez = true;
			}
		}
		return fez;
	}

	/** A obra posta nas colunas do chunk: cada célula pelo material, girada pela frente da colocada (o vidro trinca pela posição). */
	private static boolean obra(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		int[] r = c.retangulo();
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int[] uv = c.local(x, z);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna == null) {
					continue;
				}
				for (int i = 0; i < coluna.length; i += 2) {
					int codigo = coluna[i + 1] & 0xFFFF;
					int y = c.y0() + coluna[i];
					level.setBlock(pos.set(x, y, z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, y, z), 2);
					fez = true;
				}
			}
		}
		return fez;
	}
}
