package com.devilsden.ruinas.industria;

import java.util.List;

import com.devilsden.ruinas.BlocosDa4R;
import com.devilsden.ruinas.BlocosDaLogistica;
import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Conteiner;
import com.devilsden.ruinas.bloco.Pallet;
import com.devilsden.ruinas.bloco.Trelica;
import com.devilsden.ruinas.cidade.VidroNaConstrucao;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Chao;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;

/**
 * O DISTRITO INDUSTRIAL CONSTRUÍDO NO CHUNK (M4A5, 16/10/2026; a planta é a PlantaDaIndustria), num passo só do Estrada.place (depois das
 * pistas de terra, antes das ruas: o acesso termina na beira da rodovia, e a Estrada faz o talude dela por cima), só nas colunas do chunk:
 * <ul>
 * <li>o CHÃO: o núcleo em H (o aterro com o bloco que já era o do chão, o corte com o "derrubar" das árvores), o acesso na altura dele, o
 * talude e a mistura voltando ao natural; o topo pelo que a coluna é (o asfalto da rua e do acesso, o concreto dos lotes e da entrada, o
 * pátio de dentro da cerca com o concreto gasto, o cascalho e a terra, a faixa de fora);</li>
 * <li>a CERCA: o muro de concreto ou o alambrado nos mourões, com os buracos;</li>
 * <li>as OBRAS (a entrada e os lotes: os Desenhos), bloco a bloco, giradas pela frente de cada uma; a camada y = 0 delas troca o topo do
 * chão (as listras, o cascalho, o piso dos galpões, o asfalto do estacionamento).</li>
 * </ul>
 * Fora do alcance de algum distrito, nada: devolve false sem tocar no mundo. Os veículos são do mod Carros (NaIndustria).
 */
public final class ObrasDaIndustria {
	private ObrasDaIndustria() {
	}

	/** O distrito neste chunk: o chão, a cerca e as obras; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, IndustriasDoMundo mundo) {
		List<PlantaDaIndustria> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		com.devilsden.ruinas.povoado.Povoados povo = mundo.industrias().povoados();
		for (PlantaDaIndustria p : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Chao c = p.chao(x, z);
					if (c != Chao.FORA) {
						fez |= coluna(level, pos, p, povo, c, x, z);
					}
				}
			}
		}
		for (PlantaDaIndustria p : perto) {
			for (Colocada c : p.colocadasEm(x0, z0, x0 + 15, z0 + 15)) {
				fez |= obra(level, pos, c, x0, z0);
			}
		}
		return fez;
	}

	/** Uma coluna do chão: o aterro ou o corte até o alvo, o topo pelo tipo e a cerca. */
	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaIndustria p, com.devilsden.ruinas.povoado.Povoados povo,
			Chao c, int x, int z) {
		int natural = Estrada.chao(level, pos, x, z);
		int alvo = p.alvo(x, z, natural);
		BlockState topo = level.getBlockState(pos.set(x, natural, z));
		if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty() || topo.isAir()) {
			topo = Blocks.GRAVEL.defaultBlockState();
		}
		if (c == Chao.MISTURA && alvo == natural) {
			return false;
		}
		BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
		BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
		for (int y = natural + 1; y < alvo; y++) {
			level.setBlock(pos.set(x, y, z), aterro, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		double r = povo.dado(x, z, Industrias.R_RACHADO);
		double mancha = ruido(povo, x, z, 5, Industrias.R_MANCHA);
		BlockState novo = switch (c) {
			case RUA, ACESSO -> (r < 0.35 ? BlocosRuinas.ASFALTO_RACHADO : mancha < 0.12 ? topo.getBlock() : BlocosRuinas.ASFALTO).defaultBlockState();
			case LOTE -> (mancha < 0.1 ? topo.getBlock() : r < 0.3 ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.CONCRETO).defaultBlockState();
			case ENTRADA -> (mancha < 0.15 ? topo.getBlock() : r < 0.4 ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.CONCRETO).defaultBlockState();
			case PATIO -> mancha < 0.3 ? topo : (r < 0.5 ? Blocks.GRAVEL : BlocosRuinas.CONCRETO_RACHADO).defaultBlockState();
			case CERCA -> BlocosRuinas.CONCRETO.defaultBlockState();
			case BEIRA -> mancha < 0.5 ? topo : Blocks.GRAVEL.defaultBlockState();
			default -> topo;
		};
		level.setBlock(pos.set(x, alvo, z), novo, 2);
		if (c == Chao.CERCA) {
			cerca(level, pos, p, povo, x, z, alvo);
		} else if ((c == Chao.PATIO || c == Chao.BEIRA || c == Chao.MISTURA || c == Chao.LOTE && mancha < 0.1) && povo.dado(x, z, Industrias.R_MATO) < 0.03) {
			BlockState arbusto = Blocks.DEAD_BUSH.defaultBlockState();
			if (arbusto.canSurvive(level, pos.set(x, alvo + 1, z)) && level.getBlockState(pos).isAir()) {
				level.setBlock(pos, arbusto, 2);
			}
		}
		return true;
	}

	/** O ruído suave de 0 a 1 (a mistura de 4 dados nas quinas da grade de 'escala'). */
	public static double ruido(com.devilsden.ruinas.povoado.Povoados povo, int x, int z, double escala, long canal) {
		double gx = x / escala;
		double gz = z / escala;
		long a = (long) Math.floor(gx);
		long b = (long) Math.floor(gz);
		double fx = gx - a;
		double fz = gz - b;
		fx = fx * fx * (3 - 2 * fx);
		fz = fz * fz * (3 - 2 * fz);
		double p = povo.dado(a, b, canal);
		double q = povo.dado(a + 1, b, canal);
		double s = povo.dado(a, b + 1, canal);
		double t = povo.dado(a + 1, b + 1, canal);
		return (p + (q - p) * fx) * (1 - fz) + (s + (t - s) * fx) * fz;
	}

	/**
	 * A CERCA na coluna: o muro de concreto (2 de altura, às vezes 3, com os buracos) ou o alambrado (o mourão a cada 4, o painel de 2 de
	 * altura correndo ao longo da linha, com os buracos); o estrago pelo dado da coluna.
	 */
	private static void cerca(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaIndustria p, com.devilsden.ruinas.povoado.Povoados povo, int x,
			int z, int h) {
		double buraco = ruido(povo, x, z, 4, Industrias.R_MATO + 100);
		if (buraco < 0.18) {
			return;
		}
		Industrias.Sitio s = p.sitio();
		int[] ab = s.local(x, z);
		int l = s.comprimento();
		boolean pontaDeA = ab[0] == PlantaDaIndustria.CERCA || ab[0] == l - 1 - PlantaDaIndustria.CERCA;
		boolean ladoDeB = ab[1] == s.desenho().bMenos() + PlantaDaIndustria.CERCA || ab[1] == s.desenho().bMais() - PlantaDaIndustria.CERCA;
		// a linha corre ao longo de b (nas pontas de a) ou de a (nos lados de b); o eixo do mundo de cada um
		boolean correEmX = pontaDeA ? !s.emX() : s.emX();
		if (p.muro()) {
			int altura = buraco < 0.3 ? 1 : povo.dado(x, z, Industrias.R_MATO + 101) < 0.3 ? 3 : 2;
			for (int y = h + 1; y <= h + altura; y++) {
				level.setBlock(pos.set(x, y, z), BlocosRuinas.CONCRETO.defaultBlockState(), 2);
			}
			return;
		}
		boolean mourao = pontaDeA && ladoDeB || Math.floorMod(ab[0] + ab[1], 4) == 0;
		for (int y = h + 1; y <= h + 2; y++) {
			if (mourao) {
				level.setBlock(pos.set(x, y, z), BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
			} else if (buraco > 0.3 || y == h + 1) {
				level.setBlock(pos.set(x, y, z), painel(BlocosRuinas.ALAMBRADO, correEmX), 2);
			}
		}
	}

	/** A obra posta nas colunas do chunk: cada célula pelo material, girada pela frente da colocada. */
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
					int y = c.y0() + coluna[i];
					int codigo = coluna[i + 1] & 0xFFFF;
					BlockState estado = estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, y, z);
					level.setBlock(pos.set(x, y, z), estado, 2);
					fez = true;
				}
			}
		}
		return fez;
	}

	/**
	 * O bloco do jogo de um material NA POSIÇÃO (x, y, z) do mundo (a frente 2G da atualização de variação, 17/10/2026): o vidro sai na
	 * vidraça, o estágio e o ponto pelo dado da posição (VidroNaConstrucao.daPosicao); o resto, o estado de sempre.
	 */
	public static BlockState estado(Material m, int dir, int extra, Colocada c, int x, int y, int z) {
		if (m == Material.VIDRO || m == Material.VIDRO_QUEBRADO) {
			return BlocosRuinas.vidraca(VidroNaConstrucao.daPosicao(m == Material.VIDRO_QUEBRADO, c.eixo(dir) == 0, x, y, z,
					(long) c.x0() << 32 ^ c.z0() & 0xFFFFFFFFL));
		}
		return estado(m, dir, extra, c);
	}

	/**
	 * O bloco do jogo de um material (o dir e o extra da célula, girados pela colocada). O vidro, sem a posição: o painel de antes (só
	 * a peça dos bloqueios militares chama este; as bases, o aterro sanitário e a energia passam a posição desde a integração da onda 2,
	 * 17/10/2026: o vidro delas trinca como o resto).
	 */
	public static BlockState estado(Material m, int dir, int extra, Colocada c) {
		return switch (m) {
			case NADA, AR -> Blocks.AIR.defaultBlockState();
			case CONCRETO -> BlocosRuinas.CONCRETO.defaultBlockState();
			case CONCRETO_RACHADO -> BlocosRuinas.CONCRETO_RACHADO.defaultBlockState();
			case REBOCO -> BlocosRuinas.REBOCO.defaultBlockState();
			case REBOCO_RACHADO -> BlocosRuinas.REBOCO_RACHADO.defaultBlockState();
			case TIJOLO -> BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState();
			case ENTULHO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case CHAPA -> BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState();
			case TELHA -> BlocosRuinas.TELHA.defaultBlockState();
			case ASFALTO -> BlocosRuinas.ASFALTO.defaultBlockState();
			case CASCALHO -> Blocks.GRAVEL.defaultBlockState();
			case PINTURA_AMARELA -> BlocosDoAeroporto.PINTURA_AMARELA.defaultBlockState();
			case TAMBOR -> BlocosRuinas.TAMBOR.defaultBlockState();
			case PNEUS -> BlocosRuinas.PNEUS.defaultBlockState();
			case TABUAS -> BlocosTerra.TABUAS_MORTAS.defaultBlockState();
			case LAJE_CONCRETO -> BlocosRuinas.LAJE_DE_CONCRETO.defaultBlockState();
			case LAJE_ENTULHO -> BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
			case LAJE_TELHA -> BlocosRuinas.LAJE_DE_TELHA.defaultBlockState();
			case GRADE_DE_PISO -> Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, Half.TOP);
			case VIGA -> eixo(BlocosRuinas.VIGA_DE_METAL, c.eixo(dir));
			case TUBO -> eixo(BlocosRuinas.POSTE, c.eixo(dir));
			case CORRENTE -> eixo(Blocks.CHAIN, c.eixo(dir));
			case GRADE -> painel(BlocosRuinas.GRADE_ENFERRUJADA, c.eixo(dir) == 0);
			case VIDRO -> painel(BlocosRuinas.VIDRO_SUJO_DE_ANTES, c.eixo(dir) == 0);
			case VIDRO_QUEBRADO -> painel(BlocosRuinas.VIDRO_QUEBRADO_DE_ANTES, c.eixo(dir) == 0);
			case ALAMBRADO -> painel(BlocosRuinas.ALAMBRADO, c.eixo(dir) == 0);
			case PORTAO -> painel(BlocosRuinas.PORTA_DE_ACO, c.eixo(dir) == 0);
			case TRELICA_SOBE, TRELICA_DESCE, TRELICA_CRUZ -> {
				Trelica.PecaDaTrelica peca = m == Material.TRELICA_CRUZ ? Trelica.PecaDaTrelica.CRUZ
						: (m == Material.TRELICA_SOBE) != c.invertido(dir) ? Trelica.PecaDaTrelica.SOBE : Trelica.PecaDaTrelica.DESCE;
				yield BlocosRuinas.TRELICA.defaultBlockState().setValue(Trelica.EIXO, c.eixo(dir) == 0 ? Direction.Axis.X : Direction.Axis.Z)
						.setValue(Trelica.PECA, peca);
			}
			case ESCADA_TELHA -> BlocosRuinas.ESCADA_DE_TELHA.defaultBlockState().setValue(StairBlock.FACING, direcao(c.rumo(dir)));
			case ESCADA_CONCRETO -> BlocosRuinas.ESCADA_DE_CONCRETO.defaultBlockState().setValue(StairBlock.FACING, direcao(c.rumo(dir)));
			case ESCADA_DE_MAO -> Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, direcao(c.rumo(dir)));
			case PALLET -> BlocosDaLogistica.PALLET.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(c.rumo(dir)))
					.setValue(Pallet.FORMA, Pallet.Forma.values()[extra % Pallet.Forma.values().length]);
			case CONTEINER, CONTEINER_PORTA -> BlocosRuinas.CONTEINER.defaultBlockState().setValue(Conteiner.FACING, direcao(c.rumo(dir)))
					.setValue(Conteiner.COR, Conteiner.Cor.values()[extra % Conteiner.Cor.values().length])
					.setValue(Conteiner.PARTE, m == Material.CONTEINER_PORTA ? Conteiner.Parte.PORTA : Conteiner.Parte.LADO);
			// os das bases militares (16/10/2026)
			case SACOS_DE_AREIA -> comForma(com.devilsden.ruinas.BlocosMilitares.SACOS_DE_AREIA, c.rumo(dir), extra);
			case CONCERTINA -> painel(com.devilsden.ruinas.BlocosDaPolicia.CONCERTINA, c.eixo(dir) == 0);
			case HOLOFOTE -> com.devilsden.ruinas.BlocosDaPolicia.HOLOFOTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
					direcao(c.rumo(dir)));
			case BARREIRA -> com.devilsden.ruinas.BlocosDaPolicia.BARREIRA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING,
					direcao(c.rumo(dir)));
			case PINTURA_BRANCA -> BlocosDoAeroporto.PINTURA_BRANCA.defaultBlockState();
			case PLACA_DE_CONCRETO -> BlocosDoAeroporto.PLACA_DE_CONCRETO.defaultBlockState();
			case CHAO_QUEIMADO -> BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState();
			// o acampamento dos soldados (16/10/2026)
			case LONA -> ((extra & 1) == 0 ? com.devilsden.ruinas.BlocosMilitares.LONA_VERDE : com.devilsden.ruinas.BlocosMilitares.LONA_AREIA)
					.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(c.rumo(dir)))
					.setValue(com.devilsden.ruinas.bloco.Lona.FORMA, com.devilsden.ruinas.bloco.Lona.Forma.values()[Math.min(
							com.devilsden.ruinas.bloco.Lona.Forma.values().length - 1, (extra >> 1) & 7)]);
			case VARA -> eixo(com.devilsden.ruinas.BlocosMilitares.VARA, c.eixo(dir));
			case CATRE -> comForma(com.devilsden.ruinas.BlocosMilitares.CATRE, c.rumo(dir), extra);
			case MESA_DOBRAVEL -> comForma(com.devilsden.ruinas.BlocosMilitares.MESA_DOBRAVEL, c.rumo(dir), extra);
			case GALOES -> virado(com.devilsden.ruinas.BlocosMilitares.GALOES, c.rumo(dir));
			case CAIXA_MILITAR -> comForma(com.devilsden.ruinas.BlocosMilitares.CAIXA_MILITAR, c.rumo(dir), extra);
			case VARAL -> virado(com.devilsden.ruinas.BlocosMilitares.VARAL, c.rumo(dir));
			case LIXO_DE_ACAMPAMENTO -> virado(com.devilsden.ruinas.BlocosMilitares.LIXO_DE_ACAMPAMENTO, c.rumo(dir));
			// o aterro sanitário (a atualização de variação, o bloco da 1L, 17/10/2026): os blocos do BlocosDoAterroSanitario; o fardo de
			// reciclável é do galpão de triagem, fora desta rodada (o corte do plano §5.3): fica o entulho
			case LIXO_COMPACTADO -> com.devilsden.ruinas.BlocosDoAterroSanitario.LIXO_COMPACTADO.defaultBlockState();
			case MANTA -> com.devilsden.ruinas.BlocosDoAterroSanitario.MANTA_DE_PEAD.defaultBlockState();
			case LODO_SECO -> com.devilsden.ruinas.BlocosDoAterroSanitario.LODO_SECO.defaultBlockState();
			case FARDO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case TAMPA_DE_DRENO -> com.devilsden.ruinas.BlocosDoAterroSanitario.TAMPA_DE_DRENO.defaultBlockState();
			// ---- a divisa entre o bloco da 1L e o da 1E (o commit de reserva da atualização de variação, 16/10/2026): nenhuma frente edita
			// estas três linhas, para o git juntar o ramo da 1L e o da 1E sem conflito (o plano da variação, §7.1, as três exceções); cada
			// frente mexe só nas linhas do bloco dela ----
			// a energia (a atualização de variação, o bloco da 1E, 17/10/2026): a viga de canto a canto dos braços na diagonal (virada: o rumo 0 e o
			// 2 dão uma diagonal, o 1 e o 3 a outra) e a ponta do mastro da torre (o bloco que guarda os cabos: FiosBlockEntity)
			case VIGA_DIAGONAL -> virado(com.devilsden.ruinas.BlocosDaEnergia.VIGA_DIAGONAL, c.rumo(dir));
			case PONTA_DA_TORRE -> virado(com.devilsden.ruinas.BlocosDaEnergia.PONTA_DA_TORRE, c.rumo(dir));
			// a mineradora (a decoração parte 3, a frente 1M, 18/10/2026): os blocos do BlocosDaMineradora
			case MINA_ROCHA -> com.devilsden.ruinas.BlocosDaMineradora.rochaDaCava(extra).defaultBlockState();
			case MINA_RACHAO -> com.devilsden.ruinas.mineradora.PedraDaMina.naRocha(com.devilsden.ruinas.BlocosDaMineradora.RACHAO, extra);
			case MINA_PO_DE_PEDRA -> com.devilsden.ruinas.mineradora.PedraDaMina.naRocha(com.devilsden.ruinas.BlocosDaMineradora.PO_DE_PEDRA, extra);
			case MINA_MINERIO -> com.devilsden.ruinas.BlocosDaMineradora.MINERIO_DE_FERRO_EMPOBRECIDO.defaultBlockState();
			case MINA_VOLANTE -> virado(com.devilsden.ruinas.BlocosDaMineradora.VOLANTE_DO_BRITADOR, c.rumo(dir))
					.setValue(com.devilsden.ruinas.bloco.PortaDoCofre.PARTE, extra & 3);
			case MINA_CORREIA -> ((com.devilsden.ruinas.mineradora.TrechoDeCorreia) com.devilsden.ruinas.BlocosDaMineradora.TRECHO_DE_CORREIA).estado(
					direcao(c.rumo(dir)), 0, com.devilsden.ruinas.mineradora.TrechoDeCorreia.Estado.values()[Math.min(extra, 4)]);
			// as bases por fora (a decoração parte 3, a frente 2B, 30/10/2026): o extra é a forma (a PecaComForma)
			case OURICO -> comForma(com.devilsden.ruinas.BlocosMilitares.OURICO, c.rumo(dir), extra);
			case REDE -> comForma(com.devilsden.ruinas.BlocosMilitares.REDE_DE_CAMUFLAGEM, c.rumo(dir), extra);
			case MAPA -> comForma(com.devilsden.ruinas.BlocosMilitares.MAPA_DE_OPERACOES, c.rumo(dir), extra);
			case GERADOR -> comForma(com.devilsden.ruinas.BlocosMilitares.GERADOR_DE_CAMPANHA, c.rumo(dir), extra);
			case COTURNOS -> comForma(com.devilsden.ruinas.BlocosMilitares.COTURNOS, c.rumo(dir), extra);
			case EQUIPAMENTO -> comForma(com.devilsden.ruinas.BlocosMilitares.EQUIPAMENTO_DE_SOLDADO, c.rumo(dir), extra);
			case RADIO_DE_CAMPANHA -> comForma(com.devilsden.ruinas.BlocosMilitares.RADIO_DE_CAMPANHA, c.rumo(dir), extra);
			case CUNHETES -> comForma(com.devilsden.ruinas.BlocosMilitares.CUNHETES_VAZIOS, c.rumo(dir), extra);
			case CONCERTINA_CORTADA -> virado(com.devilsden.ruinas.BlocosMilitares.CONCERTINA_CORTADA, c.rumo(dir));
			case BARREIRA_TOMBADA -> virado(com.devilsden.ruinas.BlocosMilitares.BARREIRA_TOMBADA, c.rumo(dir));
			case MASTRO -> eixo(com.devilsden.ruinas.BlocosMilitares.MASTRO_DE_TRELICA, c.eixo(dir));
			case ANCORA_DO_ESTAI -> com.devilsden.ruinas.BlocosDaEnergia.ANCORA_DO_ESTAI.defaultBlockState();
			case NO_DOS_FIOS -> com.devilsden.ruinas.BlocosDaEnergia.NO_DOS_FIOS.defaultBlockState();
			// a indústria e a energia por fora e a mina (a decoração parte 3, a frente 3O, 31/10/2026): o extra é a forma e o bit baixo da
			// variante (Material.extra3O); o material _2 soma 2 à variante
			case BOBINA -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.BOBINA_DE_ACO, c.rumo(dir), extra, 0);
			case BOBINA_2 -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.BOBINA_DE_ACO, c.rumo(dir), extra, 2);
			case MOITAO -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.MOITAO, c.rumo(dir), extra, 0);
			case BOMBA -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.BOMBA_CENTRIFUGA, c.rumo(dir), extra, 0);
			case BOMBA_2 -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.BOMBA_CENTRIFUGA, c.rumo(dir), extra, 2);
			case CONTENTOR -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.CONTENTOR_IBC, c.rumo(dir), extra, 0);
			case BOMBONA -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.BOMBONA, c.rumo(dir), extra, 0);
			case BOMBONA_2 -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.BOMBONA, c.rumo(dir), extra, 2);
			case CARRETEL -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.CARRETEL_DE_CABO, c.rumo(dir), extra, 0);
			case CADEIRA -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.CADEIRA_DE_PLASTICO, c.rumo(dir), extra, 0);
			case PLACA -> placa(c.rumo(dir), extra, 0, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte.PAREDE);
			case PLACA_2 -> placa(c.rumo(dir), extra, 2, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte.PAREDE);
			case PLACA_NO_ALAMBRADO -> placa(c.rumo(dir), extra, 0, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte.ALAMBRADO);
			case PLACA_NO_ALAMBRADO_2 -> placa(c.rumo(dir), extra, 2, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte.ALAMBRADO);
			case PLACA_CAIDA -> placa(c.rumo(dir), extra, 0, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte.CHAO);
			case TAMPA_DA_CANALETA -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.TAMPA_DA_CANALETA, c.rumo(dir), extra, 0);
			case TOCO_DE_CABO -> comVariante(com.devilsden.ruinas.BlocosDaIndustria.TOCO_DE_CABO, c.rumo(dir), extra, 0);
			case SECCIONADORA -> comVariante(com.devilsden.ruinas.BlocosDaEnergia.CHAVE_SECCIONADORA, c.rumo(dir), extra, 0);
			case PENEIRA -> comVariante(com.devilsden.ruinas.BlocosDaMineradora.PENEIRA_VIBRATORIA, c.rumo(dir), extra, 0);
			case PENEIRA_2 -> comVariante(com.devilsden.ruinas.BlocosDaMineradora.PENEIRA_VIBRATORIA, c.rumo(dir), extra, 2);
			case PNEU_GIGANTE -> comVariante(com.devilsden.ruinas.BlocosDaMineradora.PNEU_GIGANTE, c.rumo(dir), extra, 0);
			case PNEU_GIGANTE_2 -> comVariante(com.devilsden.ruinas.BlocosDaMineradora.PNEU_GIGANTE, c.rumo(dir), extra, 2);
			// a frente 4R (a decoração parte 3, a onda 4, 10/11/2026): os blocos do BlocosDa4R; o extra (4 bits) de cada um
			case OBSTACULO -> virado(BlocosDa4R.OBSTACULO_DE_TREINO, c.rumo(dir)).setValue(BlocosDa4R.FORMA_8, extra & 7);
			case MACA -> virado(BlocosDa4R.MACA_DE_LONA, c.rumo(dir)).setValue(BlocosDa4R.FORMA_5, Math.min(4, extra & 7));
			case CADEIRA_DE_CAMPANHA -> virado(BlocosDa4R.CADEIRA_DE_CAMPANHA, c.rumo(dir)).setValue(BlocosDa4R.FORMA_5, Math.min(4, extra & 7))
					.setValue(BlocosDa4R.COR_2, extra >> 3 & 1);
			case EXTINTOR -> virado(BlocosDa4R.EXTINTOR_SOBRE_RODAS, c.rumo(dir)).setValue(BlocosDa4R.FORMA_4, extra & 3)
					.setValue(BlocosDa4R.DESBOTADA, (extra & 4) != 0);
			case TOMBADOR -> virado(BlocosDa4R.TOMBADOR, c.rumo(dir)).setValue(BlocosDa4R.FORMA_8, extra & 7)
					.setValue(BlocosDa4R.ALTURA_16, (extra & 7) == BlocosDa4R.TOMBADOR_TORTO ? ((extra & 8) != 0 ? 12 : 8) : 0);
			case TOMBADOR_INCLINADO -> virado(BlocosDa4R.TOMBADOR, c.rumo(dir)).setValue(BlocosDa4R.FORMA_8, BlocosDa4R.TOMBADOR_INCLINADO)
					.setValue(BlocosDa4R.ALTURA_16, extra & 15);
			case VALVULA -> virado(BlocosDa4R.VALVULA_DE_VOLANTE, c.rumo(dir)).setValue(BlocosDa4R.FORMA_5, Math.min(4, extra & 7))
					.setValue(BlocosDa4R.CROSTA, (extra & 8) != 0).setValue(BlocosDa4R.COR_3, Math.floorMod(c.x0() * 31 + c.z0() * 17, 3));
			case CACAMBA, CACAMBA_GASTA, CACAMBA_SEM_DENTES -> virado(BlocosDa4R.CACAMBA_DE_ESCAVADEIRA, c.rumo(dir))
					.setValue(BlocosDa4R.PARTE_4, extra & 3).setValue(BlocosDa4R.FORMA_3, Math.min(2, extra >> 2 & 3))
					.setValue(BlocosDa4R.DENTES_3, m == Material.CACAMBA ? BlocosDa4R.DENTES_TODOS : m == Material.CACAMBA_GASTA ? BlocosDa4R.DENTES_ALGUNS
							: BlocosDa4R.SEM_DENTES);
			case DENTES -> virado(BlocosDa4R.DENTES_SOLTOS, c.rumo(dir)).setValue(BlocosDa4R.FORMA_3, Math.min(2, extra & 3));
			case FURO -> virado(BlocosDa4R.FURO_DA_MALHA, c.rumo(dir)).setValue(BlocosDa4R.FORMA_4, extra & 3);
			case FARDO_PRENSADO -> virado(BlocosDa4R.FARDO_DE_RECICLAVEL, c.rumo(dir)).setValue(BlocosDa4R.MATERIA_5, Math.min(4, extra & 7))
					.setValue(BlocosDa4R.ESTADO_4, (extra & 8) != 0 ? BlocosDa4R.FARDO_TOMBADO : BlocosDa4R.FARDO_INTEIRO);
			case FARDO_ESTRAGADO -> virado(BlocosDa4R.FARDO_DE_RECICLAVEL, c.rumo(dir)).setValue(BlocosDa4R.MATERIA_5, Math.min(4, extra & 7))
					.setValue(BlocosDa4R.ESTADO_4, (extra & 8) != 0 ? BlocosDa4R.FARDO_QUEIMADO : BlocosDa4R.FARDO_DESMANCHADO);
		};
	}

	private static BlockState virado(Block b, int rumo) {
		return b.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(rumo));
	}

	/** O bloco com a forma e a variante (a PecaComVariante, a frente 3O): a forma pelos bits 0 a 2 do extra, a variante pelo bit 3 mais 'somar'. */
	private static BlockState comVariante(Block b, int rumo, int extra, int somar) {
		return virado(b, rumo).setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, extra & 7).setValue(com.devilsden.ruinas.bloco.PecaComVariante.VARIANTE,
				Math.min(3, (extra >> 3 & 1) + somar));
	}

	/** A placa de segurança (a frente 3O): o pictograma pela forma, o estado pela variante, o suporte. */
	private static BlockState placa(int rumo, int extra, int somar, com.devilsden.ruinas.bloco.PlacaDeSeguranca.Suporte suporte) {
		return comVariante(com.devilsden.ruinas.BlocosDaIndustria.PLACA_DE_SEGURANCA, rumo, extra, somar).setValue(com.devilsden.ruinas.bloco.PlacaDeSeguranca.SUPORTE,
				suporte);
	}

	/** O bloco com a forma (a PecaComForma, a frente 2B da decoração parte 3): virado pelo rumo, a forma pelo extra (0 a 7). */
	private static BlockState comForma(Block b, int rumo, int extra) {
		return virado(b, rumo).setValue(com.devilsden.ruinas.bloco.PecaComForma.FORMA, Math.min(7, extra & 7));
	}

	/** O rumo do mundo (0 norte, 1 leste, 2 sul, 3 oeste) como Direction. */
	public static Direction direcao(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}

	private static BlockState eixo(Block b, int eixo) {
		Direction.Axis a = eixo == 0 ? Direction.Axis.X : eixo == 1 ? Direction.Axis.Y : Direction.Axis.Z;
		return b.defaultBlockState().setValue(RotatedPillarBlock.AXIS, a);
	}

	public static BlockState painel(Block b, boolean emX) {
		BlockState e = b.defaultBlockState();
		return emX ? e.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true) : e.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
	}
}
