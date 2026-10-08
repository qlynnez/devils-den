package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Cancela;
import com.devilsden.ruinas.bloco.CancelaBlockEntity;
import com.devilsden.ruinas.bloco.CruzDaFerrovia;
import com.devilsden.ruinas.bloco.NoMastro;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.Placa;
import com.devilsden.ruinas.bloco.SinalDaFerrovia;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Aviso;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Bloco;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Mao;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Plano;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Escreve no mundo a sinalização de uma passagem de nível (o plano da SinalizacaoDaPassagem, M4A1a): o mastro de cada
 * mão (o pé com a ficha da cancela, os postes, o sinal e a cruz) e as placas de aviso. Só mexe nas colunas do chunk
 * pedido (ou em todas, na vitrine): a peça que passa para o vizinho (a placa caída) é escrita por ele. De baixo para
 * cima, e para no primeiro bloco que não cabe (cabe: ar, planta sem água, entulho e a laje dele): nada fica voando.
 * Não lê o mundo para decidir o lugar: só para o "cabe", na própria coluna.
 */
public final class EscritorDaPassagem {
	private EscritorDaPassagem() {
	}

	/** Escreve o que do plano cai no chunk de canto (x0, z0); diz se pôs algo. 'flags' é o do setBlock (2 na geração). */
	public static boolean noChunk(LevelAccessor level, Plano plano, int x0, int z0, int flags) {
		return escrever(level, plano, x0, z0, x0 + 15, z0 + 15, flags);
	}

	/** Escreve o plano inteiro (a vitrine: o mundo já existe). */
	public static boolean tudo(LevelAccessor level, Plano plano, int flags) {
		return escrever(level, plano, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, flags);
	}

	private static boolean escrever(LevelAccessor level, Plano plano, int x0, int z0, int x1, int z1, int flags) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Mao m : plano.maos()) {
			if (m.x() < x0 || m.x() > x1 || m.z() < z0 || m.z() > z1) {
				continue;
			}
			for (Bloco b : m.blocos()) {
				if (!cabe(level.getBlockState(pos.set(b.x(), b.y(), b.z())))) {
					break;
				}
				level.setBlock(pos, estado(b), flags);
				fez = true;
				if (b.coisa() == SinalizacaoDaPassagem.Coisa.CANCELA && m.ficha() != null && level.getBlockEntity(pos) instanceof CancelaBlockEntity be) {
					be.guardar(m.ficha());
				}
			}
		}
		for (Aviso a : plano.avisos()) {
			for (Bloco b : a.blocos()) {
				if (b.x() < x0 || b.x() > x1 || b.z() < z0 || b.z() > z1) {
					continue;
				}
				BlockState atual = level.getBlockState(pos.set(b.x(), b.y(), b.z()));
				if (b.coisa() == SinalizacaoDaPassagem.Coisa.LIVRE) {
					if (!cabe(atual)) {
						break;
					}
					if (!atual.isAir()) {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), flags);
					}
					continue;
				}
				// a placa de pé tem o pé (por onde desce a haste) livre e o chão firme debaixo dele (como o Mobiliario)
				boolean dePe = b.estado() == 0 || b.estado() == 1;
				int chao = dePe ? b.y() - 2 : b.y() - 1;
				if (!cabe(atual) || !level.getBlockState(pos.set(b.x(), chao, b.z())).isFaceSturdy(level, pos, Direction.UP)) {
					break;
				}
				level.setBlock(pos.set(b.x(), b.y(), b.z()), estado(b), flags);
				fez = true;
			}
		}
		return fez;
	}

	/** Cabe uma peça aqui? (ar, planta sem água, entulho ou a laje dele) */
	static boolean cabe(BlockState s) {
		return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty() || s.is(BlocosRuinas.ENTULHO) || s.is(BlocosRuinas.LAJE_DE_ENTULHO);
	}

	/** O bloco do jogo de cada peça planejada. */
	public static BlockState estado(Bloco b) {
		return switch (b.coisa()) {
			case CANCELA -> BlocosRuinas.CANCELA.defaultBlockState().setValue(Cancela.ESTADO, b.estado() == 1 ? Cancela.Estado.TOCO : Cancela.Estado.INTEIRA);
			case SINAL -> BlocosRuinas.SINAL_DA_FERROVIA.defaultBlockState().setValue(NoMastro.ROTACAO, Math.floorMod(b.giro(), 16))
					.setValue(SinalDaFerrovia.ESTADO, SinalDaFerrovia.Estado.values()[b.estado()]);
			case CRUZ -> BlocosRuinas.CRUZ_DA_FERROVIA.defaultBlockState().setValue(NoMastro.ROTACAO, Math.floorMod(b.giro(), 16))
					.setValue(CruzDaFerrovia.ESTADO, CruzDaFerrovia.Estado.values()[b.estado()]);
			case PLACA_PASSAGEM -> BlocosRuinas.PLACA_PASSAGEM.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, lado(b.giro()))
					.setValue(Placa.ESTADO, Placa.Estado.values()[b.estado()]).setValue(Placa.FURADA, b.marca())
					.setValue(Placa.FERRUGEM, Math.max(1, Math.min(3, b.ferrugem())));
			case LIVRE -> Blocks.AIR.defaultBlockState();
			// o alto partido do mastro sem o topo: o toco com as lascas (as juntas em toda parte, 07/10/2026)
			case POSTE -> b.estado() == 1 ? BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, lado(b.giro()))
					.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.TOCO) : BlocosRuinas.POSTE.defaultBlockState();
			default -> BlocosRuinas.POSTE.defaultBlockState();
		};
	}

	/** O rumo de 4 (0 norte, 1 leste, 2 sul, 3 oeste) como Direction (o mesmo do Mobiliario). */
	private static Direction lado(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}
}
