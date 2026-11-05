package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Mobilia;
import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.terra.BlocosTerra;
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
 * A VITRINE DA 3I (/dd decoracao3i vitrine; a frente 3I, 05/11/2026): o tablado com uma fileira por bloco novo (e as variantes novas da
 * porta-pallet, do colchão e do tapete), cada variante com o que a segura de verdade (nada flutuando, nem na vitrine): a parede de concreto
 * atrás (o relógio, o lixo da fachada, a sacola cheia no muro, a folha na parede, o colchão em pé), o alambrado (a sacola, a folha e o lixo
 * da grade), a concertina no alto do alambrado, o poste de luz, o tronco morto, a parede do lado no canto e a porta-pallet de pé onde o
 * dominó se apoia. Cada peça olha para o oeste (a câmera vem do oeste); a direita dela é o norte.
 * <pre>
 * /dd decoracao3i vitrine           o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x)
 * /dd decoracao3i vitrine ver N K   a câmera do oeste para a janela K (de JANELA peças) da fileira N
 * </pre>
 */
final class VitrineDa3I {
	/** As peças por janela da câmera. */
	static final int JANELA = 3;

	/** O apoio da peça na vitrine. */
	enum Apoio {
		CHAO, PAREDE, CANTO, GRADE, CONCERTINA, POSTE, TRONCO, PAREDE_ALTA, DOMINO_LESTE, DOMINO_OESTE
	}

	/** Uma fileira: o móvel, as variantes e o apoio de cada uma, a distância da câmera (os miúdos de perto). */
	record Fileira(Mobilia mobilia, int[] variantes, Apoio[] apoios, double distancia) {
	}

	private VitrineDa3I() {
	}

	private static Fileira toda(Mobilia m, double distancia) {
		int[] v = new int[m.variantes()];
		Apoio[] a = new Apoio[v.length];
		for (int i = 0; i < v.length; i++) {
			v[i] = i;
			a[i] = Apoio.CHAO;
		}
		return new Fileira(m, v, a, distancia);
	}

	static List<Fileira> fileiras() {
		List<Fileira> l = new ArrayList<>();
		l.add(toda(Mobilia.PRENSA_EXCENTRICA, 7));
		l.add(toda(Mobilia.POSTO_DE_SOLDA, 6));
		l.add(toda(Mobilia.ESTEIRA_DE_ROLETES, 5));
		Fileira relogio = toda(Mobilia.RELOGIO_DE_PONTO, 3.5);
		for (int i = 0; i <= 7; i++) {
			relogio.apoios()[i] = Apoio.PAREDE_ALTA;
		}
		l.add(relogio);
		l.add(new Fileira(Mobilia.PRATELEIRA_PORTA_PALLET, new int[] {0, 1, 2, 3, 4, 5, 6, 7},
				new Apoio[] {Apoio.CHAO, Apoio.CHAO, Apoio.CHAO, Apoio.CHAO, Apoio.CHAO, Apoio.CHAO, Apoio.DOMINO_LESTE, Apoio.DOMINO_OESTE}, 7));
		l.add(toda(Mobilia.EPIS_LARGADOS, 3));
		l.add(toda(Mobilia.SACO_DE_LIXO_RASGADO, 3));
		l.add(toda(Mobilia.CASCO_DE_GARRAFA, 2.5));
		l.add(toda(Mobilia.COPO_DESCARTAVEL, 2.5));
		l.add(toda(Mobilia.EMBALAGEM_DE_COMIDA, 2.5));
		Fileira sacola = toda(Mobilia.SACOLA_ENGANCHADA, 3);
		for (int i = 0; i < 12; i++) {
			sacola.apoios()[i] = i == 6 ? Apoio.CONCERTINA : i == 7 || i == 8 ? Apoio.TRONCO : i >= 10 ? Apoio.PAREDE : Apoio.GRADE;
		}
		l.add(sacola);
		Fileira acumulado = toda(Mobilia.LIXO_ACUMULADO, 3.5);
		for (int i = 0; i < 16; i++) {
			acumulado.apoios()[i] = switch (i & 3) {
				case 2 -> Apoio.CANTO;
				case 3 -> Apoio.GRADE;
				default -> Apoio.PAREDE;
			};
		}
		l.add(acumulado);
		l.add(toda(Mobilia.GUARDA_CHUVA, 3));
		l.add(toda(Mobilia.OBJETO_PERDIDO, 2.5));
		l.add(toda(Mobilia.GUARDA_SOL, 7));
		Fileira folha = toda(Mobilia.FOLHA_PRESA, 3);
		for (int i = 0; i < 6; i++) {
			folha.apoios()[i] = i <= 2 ? Apoio.GRADE : i <= 4 ? Apoio.POSTE : Apoio.PAREDE;
		}
		l.add(folha);
		l.add(new Fileira(Mobilia.COLCHAO_NO_CHAO, new int[] {2, 0}, new Apoio[] {Apoio.PAREDE, Apoio.CHAO}, 4));
		l.add(new Fileira(Mobilia.TAPETE_SUJO, new int[] {1, 0}, new Apoio[] {Apoio.CHAO, Apoio.CHAO}, 3.5));
		return l;
	}

	/** O passo de uma peça para a seguinte ao longo da fileira (z): o dominó leva a de pé ao lado e a célula livre do pé. */
	private static int passo(Fileira f) {
		return f.mobilia() == Mobilia.PRATELEIRA_PORTA_PALLET ? 4 : 2;
	}

	/** A cerca de alambrado correndo em z (o plano a 7..9 px de x), no bloco p. */
	private static BlockState alambrado() {
		return BlocosRuinas.ALAMBRADO.defaultBlockState().setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
	}

	/** O ponto de quem fez a vitrine (o "ver" usa o mesmo, mesmo com a câmera longe). */
	static volatile int[] anterior;

	static int vitrine(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos o = BlockPos.containing(ctx.getSource().getPosition()).offset(0, -1, 6);
		anterior = new int[] {o.getX(), o.getY() + 1, o.getZ() - 6};
		List<Fileira> fs = fileiras();
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		for (int f = 0; f < fs.size(); f++) {
			Fileira fi = fs.get(f);
			int x0 = o.getX() + f * 7;
			int comprimento = fi.variantes().length * passo(fi);
			for (int dx = -2; dx <= 3; dx++) {
				for (int dz = -2; dz <= comprimento + 1; dz++) {
					level.setBlock(new BlockPos(x0 + dx, o.getY(), o.getZ() + dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int dy = 1; dy <= 5; dy++) {
						level.setBlock(new BlockPos(x0 + dx, o.getY() + dy, o.getZ() + dz), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			for (int i = 0; i < fi.variantes().length; i++) {
				int z = o.getZ() + i * passo(fi) + (passo(fi) == 4 ? 1 : 0);
				BlockPos p = new BlockPos(x0 + 1, o.getY() + 1, z);
				int v = fi.variantes()[i];
				Mobilia.Estado estado = fi.mobilia().semColisao() || fi.mobilia() == Mobilia.RELOGIO_DE_PONTO ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
				BlockState s = BlocosDaDecoracao.bloco(fi.mobilia()).estado(3, estado, v);
				switch (fi.apoios()[i]) {
					case PAREDE -> level.setBlock(p.east(), concreto, 2);
					case PAREDE_ALTA -> {
						level.setBlock(p.east(), concreto, 2);
						level.setBlock(p.east().above(), concreto, 2);
						level.setBlock(p.east().above(2), concreto, 2);
						p = p.above();
					}
					case CANTO -> {
						level.setBlock(p.east(), concreto, 2);
						level.setBlock(p.north(), concreto, 2);
						level.setBlock(p.north().east(), concreto, 2);
					}
					case GRADE -> {
						for (int dz = -1; dz <= 1; dz++) {
							level.setBlock(p.east().offset(0, 0, dz), alambrado(), 2);
							level.setBlock(p.east().offset(0, 1, dz), alambrado(), 2);
						}
					}
					case CONCERTINA -> {
						for (int dz = -1; dz <= 1; dz++) {
							level.setBlock(p.east().offset(0, 0, dz), alambrado(), 2);
							level.setBlock(p.east().offset(0, 1, dz), alambrado(), 2);
							level.setBlock(p.east().offset(0, 2, dz), BlocosDaPolicia.CONCERTINA.defaultBlockState().setValue(IronBarsBlock.NORTH, true)
									.setValue(IronBarsBlock.SOUTH, true), 2);
						}
						p = p.above(2);
					}
					case POSTE -> {
						for (int dy = 0; dy <= 3; dy++) {
							level.setBlock(p.east().above(dy), BlocosRuinas.POSTE.defaultBlockState(), 2);
						}
					}
					case TRONCO -> {
						for (int dy = 0; dy <= 3; dy++) {
							level.setBlock(p.east().above(dy), BlocosTerra.TRONCO_MORTO.defaultBlockState(), 2);
						}
						p = p.above();
					}
					case DOMINO_LESTE -> {
						// tomba para a direita da peça (o norte): a de pé ao norte, o pé escorrega para o sul (livre)
						level.setBlock(p.north(), BlocosDaDecoracao.bloco(fi.mobilia()).estado(3, estado, 0), 2);
					}
					case DOMINO_OESTE -> level.setBlock(p.south(), BlocosDaDecoracao.bloco(fi.mobilia()).estado(3, estado, 0), 2);
					default -> {
					}
				}
				level.setBlock(p, s, 2);
			}
		}
		String texto = "[dd] decoracao3i: a vitrine com " + fs.size() + " fileiras (a 1ª a 6 ao sul daqui, uma a cada 7 em x)";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A câmera do oeste para a janela K da fileira N (JANELA peças), na distância da fileira, um pouco acima e olhando para baixo. */
	static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		int k = IntegerArgumentType.getInteger(ctx, "k");
		BlockPos o = BlockPos.containing(ctx.getSource().getPosition());
		int[] centro = anterior != null ? anterior : new int[] {o.getX(), o.getY(), o.getZ()};
		List<Fileira> fs = fileiras();
		Fileira fi = fs.get(Math.min(n, fs.size() - 1));
		int de = Math.min(k * JANELA, fi.variantes().length - 1);
		int ate = Math.min(de + JANELA, fi.variantes().length);
		double meioZ = centro[2] + 6 + (de + ate - 1) / 2.0 * passo(fi) + (passo(fi) == 4 ? 1 : 0) + 0.5;
		double alvoX = centro[0] + n * 7 + 1.5;
		double alto = fi.distancia() * 0.45;
		double x = alvoX - fi.distancia();
		double y = centro[1] + alto;
		float pitch = (float) Math.toDegrees(Math.atan2(alto + 1.62 - 0.4, fi.distancia()));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, y, meioZ, -90, pitch);
		String texto = "[dd] decoracao3i: a vitrine, a fileira " + n + " (" + fi.mobilia().id() + "), as variantes " + de + " a " + (ate - 1);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
