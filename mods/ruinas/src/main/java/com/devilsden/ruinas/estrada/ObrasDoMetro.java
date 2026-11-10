package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.BlocosDoMetro;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Aduela;
import com.devilsden.ruinas.bloco.Azulejo;
import com.devilsden.ruinas.bloco.CamadaInclinada;
import com.devilsden.ruinas.bloco.Camadas;
import com.devilsden.ruinas.bloco.LuminariaDeTeto;
import com.devilsden.ruinas.bloco.ParaChoque;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.PosteCaido;
import com.devilsden.ruinas.bloco.Trilho;
import com.devilsden.ruinas.bloco.VidroQuebravel;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.PlantaDoMetro;
import com.devilsden.ruinas.cidade.VidroNaConstrucao;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Coluna;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Faixa;
import com.devilsden.ruinas.estrada.PlanoDoMetro.Plano;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * AS OBRAS DO METRÔ no chunk (M4A1c): escreve o plano do chunk (PlanoDoMetro, a conta pura) no mundo, no passo do metrô do
 * Estrada.place, depois do mobiliário das ruas e antes dos ganchos DEPOIS (os carros e os trens): o afundamento abre a
 * pista que a Estrada fez, e os carros desviam dele (as reservas da Sinalizacao). Só mexe nas colunas do próprio chunk.
 *
 * O mundo só é lido na própria coluna: o bioma (o aterro da caverna, a areia nos degraus) e o ar debaixo da laje de fundo
 * (uma caverna do gerador: enche com o aterro do bioma até FUNDO_DA_CAVERNA blocos, para nada ficar no ar). Não há água
 * nem lava debaixo da terra no Devils Den (os aquíferos estão desligados). Sem luz: não há energia.
 */
public final class ObrasDoMetro {
	/** Debaixo da laje de fundo, o ar de uma caverna é aterrado até esta profundidade. */
	static final int FUNDO_DA_CAVERNA = 12;

	private ObrasDoMetro() {
	}

	/** O metrô das metrópoles que encostam no chunk de canto (x0, z0); diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		boolean fez = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (PlantaDaMetropole planta : rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, 0)) {
			PlantaDoMetro metro = planta.metro();
			if (metro == null) {
				continue;
			}
			Plano plano = PlanoDoMetro.doChunk(metro, x0, z0);
			for (Coluna c : plano.colunas()) {
				coluna(level, pos, c);
				fez = true;
			}
			// a via do metrô da 4R (10/11/2026): o terceiro trilho e o sinal do túnel, pelo mesmo plano (nada na regra de antes)
			fez |= Metro4R.depoisDoPlano(level, pos, metro, plano, x0, z0);
		}
		return fez;
	}

	private static void coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, Coluna c) {
		int x = c.x();
		int z = c.z();
		Piso piso = null;
		if (c.fundo() != Integer.MAX_VALUE) {
			// a caverna debaixo da laje de fundo: o aterro do bioma, para a obra não ficar pendurada
			for (int y = c.fundo() - 1; y >= c.fundo() - FUNDO_DA_CAVERNA; y--) {
				if (!level.getBlockState(pos.set(x, y, z)).isAir()) {
					break;
				}
				if (piso == null) {
					piso = Piso.de(level.getBiome(pos));
				}
				level.setBlock(pos, piso.aterro.defaultBlockState(), 2);
			}
		}
		for (Faixa f : c.faixas()) {
			if (f.material() == PlanoDoMetro.Material.LIMPAR_ACIMA) {
				Estrada.limparAcima(level, pos, x, f.y0(), z);
				continue;
			}
			if (f.material() == PlanoDoMetro.Material.ATERRO || f.material() == PlanoDoMetro.Material.COBERTURA) {
				if (piso == null) {
					piso = Piso.de(level.getBiome(pos.set(x, f.y0(), z)));
				}
				BlockState b = f.material() == PlanoDoMetro.Material.ATERRO ? piso.aterro.defaultBlockState() : cobertura(piso);
				if (b != null) {
					for (int y = f.y0(); y <= f.y1(); y++) {
						level.setBlock(pos.set(x, y, z), b, 2);
					}
				}
				continue;
			}
			BlockState b = bloco(f);
			boolean vidro = f.material() == PlanoDoMetro.Material.VIDRO_SUJO || f.material() == PlanoDoMetro.Material.VIDRO_QUEBRADO;
			for (int y = f.y0(); y <= f.y1(); y++) {
				// o vidro (a frente 2G, 17/10/2026): a vidraça com o estágio e o ponto pelo dado da posição, bloco a bloco
				level.setBlock(pos.set(x, y, z), vidro ? vidraca(f, x, y, z) : b, 2);
			}
		}
	}

	/** A areia ou o cascalho do bioma nos degraus de cima; nos outros pisos, nada. */
	private static BlockState cobertura(Piso piso) {
		return piso == Piso.ARENOSO || piso == Piso.EMPOEIRADO ? piso.cobertura.defaultBlockState() : null;
	}

	/** O bloco do jogo de cada faixa (a variante diz o estado: PlanoDoMetro.Material). */
	static BlockState bloco(Faixa f) {
		int v = f.v();
		return switch (f.material()) {
			case AR, LIMPAR_ACIMA, ATERRO, COBERTURA -> Blocks.AIR.defaultBlockState();
			case CONCRETO -> BlocosRuinas.CONCRETO.defaultBlockState();
			case CONCRETO_RACHADO -> BlocosRuinas.CONCRETO_RACHADO.defaultBlockState();
			case ADUELA -> BlocosDoMetro.ADUELA.defaultBlockState().setValue(Aduela.RACHADA, v == 1);
			case AZULEJO -> BlocosDoMetro.AZULEJO.defaultBlockState().setValue(Azulejo.COR, Azulejo.Cor.values()[v % 3]).setValue(Azulejo.RACHADO, v >= 3);
			case LASTRO -> BlocosRuinas.LASTRO.defaultBlockState().setValue(Camadas.CAMADAS, Math.max(1, Math.min(8, v)));
			case LASTRO_INCLINADO -> ((CamadaInclinada) BlocosRuinas.LASTRO_INCLINADO).estado(PlanoDoMetro.nivelDoInclinado(v),
					PlanoDoMetro.cantosDoInclinado(v));
			case TRILHO -> Trilho.estado(PlanoDoMetro.rumoZDoTrilho(v) ? Trilho.Rumo.Z.forma() : Trilho.Rumo.X.forma(),
					GeometriaDoTrilho.nivelDaAltura(false, PlanoDoMetro.alturaDoTrilho(v)), GeometriaDoTrilho.rampaDaAltura(false, PlanoDoMetro.alturaDoTrilho(v)),
					Trilho.Estado.values()[PlanoDoMetro.estadoDoTrilho(v)], PlanoDoMetro.madeiraDoTrilho(v));
			case PARA_CHOQUE -> BlocosRuinas.PARA_CHOQUE.defaultBlockState().setValue(ParaChoque.RUMO, v & 7).setValue(ParaChoque.ALTURA, v >> 3 & 7)
					.setValue(Trilho.DORMENTE, (v >> 6 & 1) == 1 ? Trilho.Dormente.MADEIRA : Trilho.Dormente.CONCRETO);
			case CALCADA -> BlocosRuinas.CALCADA.defaultBlockState();
			case LAJE_DE_CALCADA -> laje(BlocosRuinas.LAJE_DE_CALCADA, v);
			case BORDA -> laje(BlocosDoMetro.BORDA_DA_PLATAFORMA, v);
			case LAJE_DE_CONCRETO -> laje(BlocosDoMetro.LAJE_DE_CONCRETO, v);
			case LAJE_DE_ENTULHO -> laje(BlocosRuinas.LAJE_DE_ENTULHO, v);
			case ESCADA -> BlocosRuinas.ESCADA_DE_CONCRETO.defaultBlockState().setValue(StairBlock.FACING, direcao(v & 3))
					.setValue(StairBlock.HALF, (v & 4) != 0 ? Half.TOP : Half.BOTTOM);
			case POSTE -> eixo(BlocosRuinas.POSTE, v);
			case POSTE_CAIDO -> BlocosRuinas.POSTE_CAIDO.defaultBlockState().setValue(PosteCaido.EIXO, v == 0 ? Direction.Axis.X : Direction.Axis.Z);
			case PECA_DO_POSTE -> BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v & 3))
					.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.values()[v >> 2]);
			case VIGA -> eixo(BlocosRuinas.VIGA_DE_METAL, v);
			case LUMINARIA -> BlocosRuinas.LUMINARIA.defaultBlockState();
			case LUMINARIA_DE_TETO -> BlocosDoMetro.LUMINARIA_DE_TETO.defaultBlockState()
					.setValue(LuminariaDeTeto.EIXO, (v & 1) == 1 ? Direction.Axis.Z : Direction.Axis.X)
					.setValue(LuminariaDeTeto.ESTADO, LuminariaDeTeto.Estado.values()[Math.min(2, v >> 1)]);
			case PAINEL -> switch (v & 3) {
				case 1 -> BlocosRuinas.PAINEL_AZUL.defaultBlockState();
				case 2 -> BlocosRuinas.PAINEL_VERDE.defaultBlockState();
				case 3 -> BlocosRuinas.PAINEL_AMARELO.defaultBlockState();
				default -> BlocosRuinas.PAINEL_VERMELHO.defaultBlockState();
			};
			case PLACA -> BlocosDoMetro.PLACA_DO_METRO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v & 3));
			case GRADE -> painel(BlocosRuinas.GRADE_ENFERRUJADA, v);
			// a vidraça de partida (a frente 2G, 17/10/2026): na coluna, o estágio e o ponto vêm da posição (vidraca)
			case VIDRO_SUJO, VIDRO_QUEBRADO -> BlocosRuinas.vidraca(new VidroNaConstrucao.Vidro(false, v == 0,
					f.material() == PlanoDoMetro.Material.VIDRO_QUEBRADO ? VidroQuebravel.Estagio.TRINCADO : VidroQuebravel.Estagio.INTEIRO,
					VidroNaConstrucao.MEIO));
			case ENTULHO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case VERGALHAO -> eixo(BlocosRuinas.VERGALHAO, v);
			case CHAPA -> BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState();
			// a decoração parte 3 (a frente 1R, 18/10/2026): o painel de anúncio e a faixa do mapa na parede, o número pintado e o orelhão
			case ANUNCIO -> com.devilsden.ruinas.BlocosDaRua.PAINEL_DE_ANUNCIO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 10 & 3))
					.setValue(com.devilsden.ruinas.BlocosDaRua.PECA, Math.min(5, v & 7)).setValue(com.devilsden.ruinas.BlocosDaRua.IMAGEM, Math.min(11, v >> 3 & 15))
					.setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_5, Math.min(4, v >> 7 & 7));
			case MAPA -> com.devilsden.ruinas.BlocosDaRua.MAPA_DO_METRO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 10 & 3))
					.setValue(com.devilsden.ruinas.BlocosDaRua.COR, v & 3).setValue(com.devilsden.ruinas.BlocosDaRua.TRECHO, v >> 2 & 3)
					.setValue(com.devilsden.ruinas.BlocosDaRua.MARCA, Math.min(4, v >> 4 & 7)).setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_5, Math.min(4, v >> 7 & 7));
			case NUMERO -> com.devilsden.ruinas.BlocosDaRua.NUMERO_NA_PAREDE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 7 & 3))
					.setValue(com.devilsden.ruinas.BlocosDaRua.DIGITO, Math.min(9, v & 15)).setValue(com.devilsden.ruinas.BlocosDaRua.AMARELO, (v >> 4 & 1) == 1)
					.setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_3, Math.min(2, v >> 5 & 3));
			case ORELHAO -> com.devilsden.ruinas.BlocosDaRua.ORELHAO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 6 & 3))
					.setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_7, Math.min(6, v & 7)).setValue(com.devilsden.ruinas.BlocosDaRua.COR, v >> 3 & 3)
					.setValue(com.devilsden.ruinas.BlocosDaRua.CIMA, (v >> 5 & 1) == 1);
			// a frente 2R (30/10/2026): a catraca, o portão de serviço, a máquina de bilhetes, o guichê e o portão sanfonado
			case CATRACA -> com.devilsden.ruinas.BlocosDaRua2R.CATRACA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 3 & 3))
					.setValue(com.devilsden.ruinas.BlocosDaRua2R.ESTADO_6, Math.min(5, v & 7));
			case PORTAO_DE_SERVICO -> com.devilsden.ruinas.BlocosDaRua2R.PORTAO_DE_SERVICO.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 3 & 3)).setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_3, Math.min(2, v & 7));
			case MAQUINA -> com.devilsden.ruinas.BlocosDaRua2R.MAQUINA_DE_BILHETES.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 6 & 3)).setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_5, Math.min(4, v & 7))
					.setValue(com.devilsden.ruinas.BlocosDaRua.COR, v >> 3 & 3).setValue(com.devilsden.ruinas.BlocosDaRua.CIMA, (v >> 5 & 1) == 1);
			case GUICHE -> com.devilsden.ruinas.BlocosDaRua2R.GUICHE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 3 & 3))
					.setValue(com.devilsden.ruinas.BlocosDaRua.ESTADO_3, Math.min(2, v & 3)).setValue(com.devilsden.ruinas.BlocosDaRua.CIMA, (v >> 2 & 1) == 1);
			case SANFONADO -> com.devilsden.ruinas.BlocosDaRua2R.PORTAO_SANFONADO.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, direcao(v >> 9 & 3)).setValue(com.devilsden.ruinas.BlocosDaRua2R.ESTADO_6, Math.min(5, v & 7))
					.setValue(com.devilsden.ruinas.BlocosDaRua2R.PARTE_3, Math.min(2, v >> 3 & 3)).setValue(com.devilsden.ruinas.BlocosDaRua2R.LINHA,
							Math.min(2, v >> 5 & 3)).setValue(com.devilsden.ruinas.BlocosDaRua2R.COR_3, Math.min(2, v >> 7 & 3));
		};
	}

	/** A vidraça do metrô (a frente 2G, 17/10/2026): a faixa de vidro, bloco a bloco, pelo dado da posição; a variante é o eixo (0 ao longo de x). */
	static BlockState vidraca(Faixa f, int x, int y, int z) {
		return BlocosRuinas.vidraca(VidroNaConstrucao.daPosicao(f.material() == PlanoDoMetro.Material.VIDRO_QUEBRADO, f.v() == 0, x, y, z, 0x3E7_20L));
	}

	private static BlockState laje(Block bloco, int v) {
		return bloco.defaultBlockState().setValue(SlabBlock.TYPE, v == 1 ? SlabType.TOP : v == 2 ? SlabType.DOUBLE : SlabType.BOTTOM);
	}

	private static BlockState eixo(Block bloco, int v) {
		return bloco.defaultBlockState().setValue(RotatedPillarBlock.AXIS, v == 0 ? Direction.Axis.X : v == 2 ? Direction.Axis.Z : Direction.Axis.Y);
	}

	/** O painel (a grade, o vidro) ligado ao longo de x (v = 0) ou de z (v = 1). */
	private static BlockState painel(Block bloco, int v) {
		BlockState b = bloco.defaultBlockState();
		return v == 0 ? b.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true)
				: b.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
	}

	/** 0 norte, 1 leste, 2 sul, 3 oeste. */
	private static Direction direcao(int frente) {
		return switch (frente & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}
}
