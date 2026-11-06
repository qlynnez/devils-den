package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.decoracao.bloco.BlocoMovelDuplo;
import com.devilsden.ruinas.BlocosRuinas;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A VITRINE DA 3D (/dd decoracao3d vitrine; a frente 3D, 05/11/2026): o tablado com uma fileira por bloco novo (e as variantes novas da
 * cama de solteiro, do balanço, do escorregador e da gangorra), cada variante com o que a segura de verdade (nada flutuando, nem na
 * vitrine): a parede de concreto atrás (o armário aéreo no bloco de cima, o carrinho de mão encostado, o baú aberto), as paredes das duas
 * pontas da rede, o alambrado das duas pontas do cordão das bandeirinhas (no alto dele, o y 2), a vidraça do manequim caído contra o vidro.
 * Cada peça olha para o oeste (a câmera vem do oeste), menos a rede, o cordão e o manequim contra o vidro, que correm ao longo da fileira.
 * <pre>
 * /dd decoracao3d vitrine           o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x)
 * /dd decoracao3d vitrine ver N K   a câmera do oeste para a janela K (de JANELA peças) da fileira N
 * </pre>
 */
final class VitrineDa3D {
	/** As peças por janela da câmera. */
	static final int JANELA = 3;

	/** O que segura a peça (ou o bloco de apoio da fileira). */
	enum Apoio {
		CHAO, PAREDE, PAREDE_ALTA, PAREDE_DA_PONTA, ALAMBRADO, VIDRACA_AO_NORTE
	}

	/** Uma peça: o passo em z, a altura, o móvel (null: só o apoio), a variante, o rumo e o apoio. */
	record Peca(int dz, int dy, Mobilia mobilia, int variante, int rumo, Apoio apoio) {
	}

	/** Uma fileira: o nome, as peças, a distância da câmera. */
	record Fileira(String nome, List<Peca> pecas, double distancia) {
		int comprimento() {
			int max = 0;
			for (Peca p : this.pecas) {
				max = Math.max(max, p.dz());
			}
			return max + 1;
		}

		/** As peças com móvel (as que a câmera mostra). */
		List<Peca> moveis() {
			List<Peca> l = new ArrayList<>();
			for (Peca p : this.pecas) {
				if (p.mobilia() != null) {
					l.add(p);
				}
			}
			return l;
		}
	}

	private VitrineDa3D() {
	}

	private static Fileira toda(Mobilia m, double distancia, Apoio apoio) {
		List<Peca> l = new ArrayList<>();
		for (int i = 0; i < m.variantes(); i++) {
			l.add(new Peca(2 * i, 0, m, i, 3, apoio));
		}
		return new Fileira(m.id(), l, distancia);
	}

	static List<Fileira> fileiras() {
		List<Fileira> l = new ArrayList<>();
		// o balcão refrigerado: os quatro estados, cada um em fila de três (a ponta do norte, a do meio, a do sul: as chapas nas pontas) e o
		// módulo sozinho (as duas chapas); a frente para o oeste, a esquerda dele é o sul
		List<Peca> balcao = new ArrayList<>();
		for (int e = 0; e < 4; e++) {
			balcao.add(new Peca(e * 6, 0, Mobilia.BALCAO_REFRIGERADO, e * 4 + 2, 3, Apoio.CHAO));
			balcao.add(new Peca(e * 6 + 1, 0, Mobilia.BALCAO_REFRIGERADO, e * 4, 3, Apoio.CHAO));
			balcao.add(new Peca(e * 6 + 2, 0, Mobilia.BALCAO_REFRIGERADO, e * 4 + 1, 3, Apoio.CHAO));
			balcao.add(new Peca(e * 6 + 4, 0, Mobilia.BALCAO_REFRIGERADO, e * 4 + 3, 3, Apoio.CHAO));
		}
		l.add(new Fileira("balcao_refrigerado", balcao, 6));
		l.add(toda(Mobilia.FORNO_DE_PADARIA, 7, Apoio.PAREDE));
		// o manequim: os do chão e os dois caídos contra a vidraça (virados para o norte, a vidraça no bloco do norte)
		List<Peca> manequim = new ArrayList<>();
		for (int i = 0; i < 7; i++) {
			manequim.add(new Peca(2 * i, 0, Mobilia.MANEQUIM_DESMONTADO, i, 3, Apoio.CHAO));
		}
		manequim.add(new Peca(15, 0, Mobilia.MANEQUIM_DESMONTADO, 7, 0, Apoio.VIDRACA_AO_NORTE));
		manequim.add(new Peca(18, 0, Mobilia.MANEQUIM_DESMONTADO, 8, 0, Apoio.VIDRACA_AO_NORTE));
		l.add(new Fileira("manequim_desmontado", manequim, 3.5));
		l.add(toda(Mobilia.CEDULAS_ESPALHADAS, 2.5, Apoio.CHAO));
		// o armário aéreo: no bloco de cima, na parede alta; o caído no chão (a variante 6)
		List<Peca> armario = new ArrayList<>();
		for (int i = 0; i < 7; i++) {
			armario.add(new Peca(2 * i, i == 6 ? 0 : 1, Mobilia.ARMARIO_AEREO, i, 3, Apoio.PAREDE_ALTA));
		}
		l.add(new Fileira("armario_aereo", armario, 4.5));
		l.add(toda(Mobilia.CADEIRA_DE_FIO, 3.5, Apoio.CHAO));
		// a rede: a de parede a parede ao longo da fileira (a parede de 2 de alto nas pontas), a rasgada, a verde, a solta e o monte; o
		// modelo corre em x com o gancho no oeste: a ponta do norte vira para o leste (1), a do sul para o oeste (3), o meio para o leste
		List<Peca> rede = new ArrayList<>();
		int[][] redes = {{0, 1, 0}, {0, 2, 0}, {3, 4, 3}};
		for (int k = 0; k < redes.length; k++) {
			int z = k * 6;
			rede.add(new Peca(z, 0, null, 0, 0, Apoio.PAREDE_DA_PONTA));
			rede.add(new Peca(z + 1, 0, Mobilia.REDE_DE_DORMIR, redes[k][0], 1, Apoio.CHAO));
			rede.add(new Peca(z + 2, 0, Mobilia.REDE_DE_DORMIR, redes[k][1], 1, Apoio.CHAO));
			rede.add(new Peca(z + 3, 0, Mobilia.REDE_DE_DORMIR, redes[k][2], 3, Apoio.CHAO));
			rede.add(new Peca(z + 4, 0, null, 0, 0, Apoio.PAREDE_DA_PONTA));
		}
		rede.add(new Peca(18, 0, null, 0, 0, Apoio.PAREDE_DA_PONTA));
		rede.add(new Peca(19, 0, Mobilia.REDE_DE_DORMIR, 5, 1, Apoio.CHAO));
		rede.add(new Peca(20, 0, Mobilia.REDE_DE_DORMIR, 6, 1, Apoio.CHAO));
		rede.add(new Peca(23, 0, Mobilia.REDE_DE_DORMIR, 7, 3, Apoio.CHAO));
		l.add(new Fileira("rede_de_dormir", rede, 6));
		l.add(toda(Mobilia.CHURRASQUEIRA, 6, Apoio.PAREDE));
		l.add(toda(Mobilia.BAU_DE_BRINQUEDOS, 3.5, Apoio.PAREDE));
		l.add(toda(Mobilia.BRINQUEDOS_NO_CHAO, 2.5, Apoio.CHAO));
		l.add(toda(Mobilia.MESINHA_INFANTIL, 3, Apoio.CHAO));
		l.add(toda(Mobilia.BETONEIRA, 6, Apoio.CHAO));
		Fileira carrinho = toda(Mobilia.CARRINHO_DE_MAO, 3.5, Apoio.CHAO);
		List<Peca> cm = new ArrayList<>();
		for (Peca p : carrinho.pecas()) {
			cm.add(p.variante() == 4 ? new Peca(p.dz(), 0, p.mobilia(), 4, 3, Apoio.PAREDE) : p);
		}
		l.add(new Fileira("carrinho_de_mao", cm, 3.5));
		l.add(toda(Mobilia.MATERIAL_DE_OBRA, 3.5, Apoio.CHAO));
		// as bandeirinhas: dois cordões de alambrado a alambrado (o de 7 com as bandeirinhas, o de 7 só com o barbante), no alto do alambrado
		// de 3 (o y 2); o partido pendurado do alambrado (o do alto, o pendurado e o embolado no pé) e o embolado no chão
		List<Peca> cordao = new ArrayList<>();
		int[] perfil = {0, 2, 4, 5, 4, 2, 0};
		for (int k = 0; k < 2; k++) {
			int z = k * 8;
			cordao.add(new Peca(z, 0, null, 0, 0, Apoio.ALAMBRADO));
			for (int i = 0; i < perfil.length; i++) {
				cordao.add(new Peca(z + 1 + i, 2, Mobilia.BANDEIRINHAS, perfil[i] + 6 * k, i < perfil.length / 2 ? 1 : 3, Apoio.CHAO));
			}
		}
		cordao.add(new Peca(16, 0, null, 0, 0, Apoio.ALAMBRADO));
		cordao.add(new Peca(17, 2, Mobilia.BANDEIRINHAS, 12, 1, Apoio.CHAO));
		cordao.add(new Peca(17, 1, Mobilia.BANDEIRINHAS, 13, 1, Apoio.CHAO));
		cordao.add(new Peca(17, 0, Mobilia.BANDEIRINHAS, 14, 1, Apoio.CHAO));
		cordao.add(new Peca(20, 0, Mobilia.BANDEIRINHAS, 15, 1, Apoio.CHAO));
		l.add(new Fileira("bandeirinhas", cordao, 8));
		l.add(toda(Mobilia.LENHA_EMPILHADA, 3, Apoio.CHAO));
		l.add(toda(Mobilia.CARRINHO_AMBULANTE, 6, Apoio.CHAO));
		l.add(toda(Mobilia.ESTANTE_DE_PARTITURA, 3.5, Apoio.CHAO));
		// as de hoje com as variantes novas: a cama de solteiro (as duas partes: os pés no oeste da cabeceira), o balanço, o escorregador e a
		// gangorra (o parquinho quebrado; a 0, o de hoje)
		l.add(toda(Mobilia.CAMA_DE_SOLTEIRO, 5, Apoio.PAREDE));
		l.add(toda(Mobilia.BALANCO, 5, Apoio.CHAO));
		l.add(toda(Mobilia.ESCORREGADOR, 5, Apoio.CHAO));
		l.add(toda(Mobilia.GANGORRA, 3.5, Apoio.CHAO));
		return l;
	}

	/** O ponto de quem fez a vitrine (o "ver" usa o mesmo, mesmo com a câmera longe). */
	static volatile int[] anterior;

	/** O alambrado correndo em x (o plano de 7 a 9 px em z: a ponta do cordão que vem do sul ou do norte encosta nele). */
	private static BlockState alambrado() {
		return BlocosRuinas.ALAMBRADO.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
	}

	static int vitrine(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos o = BlockPos.containing(ctx.getSource().getPosition()).offset(0, -1, 6);
		anterior = new int[] {o.getX(), o.getY() + 1, o.getZ() - 6};
		List<Fileira> fs = fileiras();
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		for (int f = 0; f < fs.size(); f++) {
			Fileira fi = fs.get(f);
			int x0 = o.getX() + f * 7;
			for (int dx = -2; dx <= 3; dx++) {
				for (int dz = -2; dz <= fi.comprimento() + 1; dz++) {
					level.setBlock(new BlockPos(x0 + dx, o.getY(), o.getZ() + dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int dy = 1; dy <= 6; dy++) {
						level.setBlock(new BlockPos(x0 + dx, o.getY() + dy, o.getZ() + dz), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			for (Peca pe : fi.pecas()) {
				BlockPos p = new BlockPos(x0 + 1, o.getY() + 1 + pe.dy(), o.getZ() + pe.dz());
				switch (pe.apoio()) {
					case PAREDE -> level.setBlock(p.east(), concreto, 2);
					case PAREDE_ALTA -> {
						level.setBlock(p.below(pe.dy()).east(), concreto, 2);
						level.setBlock(p.below(pe.dy()).east().above(), concreto, 2);
					}
					case PAREDE_DA_PONTA -> {
						level.setBlock(p, concreto, 2);
						level.setBlock(p.above(), concreto, 2);
					}
					case ALAMBRADO -> {
						for (int dy = 0; dy <= 2; dy++) {
							level.setBlock(p.above(dy), alambrado(), 2);
						}
					}
					case VIDRACA_AO_NORTE -> {
						level.setBlock(p.north(), Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true), 2);
						level.setBlock(p.north().above(), Blocks.GLASS_PANE.defaultBlockState().setValue(IronBarsBlock.EAST, true)
								.setValue(IronBarsBlock.WEST, true), 2);
					}
					default -> {
					}
				}
				if (pe.mobilia() == null) {
					continue;
				}
				Mobilia m = pe.mobilia();
				Mobilia.Estado estado = m.semColisao() ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
				BlockState s = BlocosDaDecoracao.bloco(m).estado(pe.rumo(), estado, pe.variante());
				if (m.duplo()) {
					// a cabeceira aqui, os pés no rumo dela (o oeste)
					level.setBlock(p, s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(p.west(), s.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
					continue;
				}
				level.setBlock(p, s, 2);
			}
		}
		String texto = "[dd] decoracao3d: a vitrine com " + fs.size() + " fileiras (a 1ª a 6 ao sul daqui, uma a cada 7 em x)";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A câmera do oeste para a janela K da fileira N (JANELA peças com móvel), na distância da fileira, um pouco acima e olhando para baixo. */
	static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		int k = IntegerArgumentType.getInteger(ctx, "k");
		BlockPos o = BlockPos.containing(ctx.getSource().getPosition());
		int[] centro = anterior != null ? anterior : new int[] {o.getX(), o.getY(), o.getZ()};
		List<Fileira> fs = fileiras();
		Fileira fi = fs.get(Math.min(n, fs.size() - 1));
		List<Peca> moveis = fi.moveis();
		int de = Math.min(k * JANELA, moveis.size() - 1);
		int ate = Math.min(de + JANELA, moveis.size());
		double meioZ = centro[2] + 6 + (moveis.get(de).dz() + moveis.get(ate - 1).dz()) / 2.0 + 0.5;
		double alvoX = centro[0] + n * 7 + 1.5;
		double alto = fi.distancia() * 0.45;
		double x = alvoX - fi.distancia();
		double y = centro[1] + alto;
		float pitch = (float) Math.toDegrees(Math.atan2(alto + 1.62 - 0.4, fi.distancia()));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, y, meioZ, -90, pitch);
		String texto = "[dd] decoracao3d: a vitrine, a fileira " + n + " (" + fi.nome() + "), as peças " + de + " a " + (ate - 1);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
