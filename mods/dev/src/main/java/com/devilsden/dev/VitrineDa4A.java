package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.decoracao.BlocosDaDecoracao;
import com.devilsden.decoracao.Mobilia;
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
import net.minecraft.world.level.block.state.BlockState;

/**
 * A VITRINE DA 4A (/dd decoracao4a vitrine; a frente 4A, 10/11/2026): o tablado com uma fileira por bloco novo (e as variantes novas do armário
 * de aço, da caixa de papelão, do baú de pé de cama e do armário de bombeiro), cada variante com o que a segura de verdade (nada flutuando,
 * nem na vitrine): a parede de concreto atrás do encostado (o guarda-volumes, o expositor e a torre de parede, o banco de baterias, o console,
 * os armários, a lixeira de inox presa na parede, o macaco dobrado). Cada peça olha para o oeste (a câmera vem do oeste); o tombado comprido
 * avança no bloco do oeste, livre.
 * <pre>
 * /dd decoracao4a vitrine           o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x)
 * /dd decoracao4a vitrine ver N K   a câmera do oeste para a janela K (de JANELA peças) da fileira N
 * </pre>
 */
final class VitrineDa4A {
	/** As peças por janela da câmera. */
	static final int JANELA = 3;

	/** Uma peça: o passo em z, o móvel, a variante e se tem a parede atrás. */
	record Peca(int dz, Mobilia mobilia, int variante, boolean parede) {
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
	}

	private VitrineDa4A() {
	}

	/** A fileira de todas as variantes (da 'de' em diante), de 2 em 2; 'parede' diz quais têm a parede atrás. */
	private static Fileira toda(Mobilia m, int de, double distancia, java.util.function.IntPredicate parede) {
		List<Peca> l = new ArrayList<>();
		for (int i = de; i < m.variantes(); i++) {
			l.add(new Peca(2 * (i - de), m, i, parede.test(i)));
		}
		return new Fileira(m.id(), l, distancia);
	}

	static List<Fileira> fileiras() {
		List<Fileira> l = new ArrayList<>();
		l.add(toda(Mobilia.CALDEIRAO_BASCULANTE, 0, 4.5, v -> false));
		l.add(toda(Mobilia.PLATAFORMA_DE_MANUTENCAO, 0, 7, v -> v != 4));
		l.add(toda(Mobilia.CONSOLE_DE_RADAR, 0, 4, v -> true));
		l.add(toda(Mobilia.ESTEIRA_ROLANTE_PLANA, 0, 4.5, v -> false));
		l.add(toda(Mobilia.MAQUINA_DE_EMBALAR_MALAS, 0, 6, v -> false));
		l.add(toda(Mobilia.GUARDA_VOLUMES, 0, 7, v -> true));
		l.add(toda(Mobilia.TORRE_DE_PERFUMES, 0, 6, v -> v == 3 || v == 4));
		l.add(toda(Mobilia.EXPOSITOR_DE_REVISTAS, 0, 5.5, v -> v <= 2));
		l.add(toda(Mobilia.CABINE_DE_IMIGRACAO, 0, 7, v -> false));
		l.add(toda(Mobilia.MACACO_DE_AVIAO, 0, 6, v -> v == 2));
		l.add(toda(Mobilia.MEDIDOR_DE_BAGAGEM, 0, 3.5, v -> false));
		l.add(toda(Mobilia.MOCHILA, 0, 2.5, v -> false));
		l.add(toda(Mobilia.REATOR_DE_AGITACAO, 0, 6, v -> false));
		l.add(toda(Mobilia.ENSACADEIRA, 0, 6, v -> false));
		l.add(toda(Mobilia.BANCO_DE_BATERIAS, 0, 4, v -> true));
		l.add(toda(Mobilia.BANCO_DE_VESTIARIO, 0, 5, v -> false));
		l.add(toda(Mobilia.MIUDOS_DOS_SILOS, 0, 2.5, v -> false));
		l.add(toda(Mobilia.LIXEIRA_DE_COLETA_SELETIVA, 0, 3.5, v -> v >= 7 && v <= 9));
		// as de hoje com as variantes novas (a 0, a de hoje, para comparar)
		l.add(toda(Mobilia.ARMARIO_DE_ACO, 0, 5, v -> true));
		l.add(toda(Mobilia.CAIXA_DE_PAPELAO, 0, 3, v -> false));
		l.add(toda(Mobilia.BAU_DE_PE_DE_CAMA, 0, 3, v -> false));
		l.add(toda(Mobilia.ARMARIO_DE_BOMBEIRO, 0, 5, v -> true));
		return l;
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
			for (int dx = -3; dx <= 3; dx++) {
				for (int dz = -2; dz <= fi.comprimento() + 1; dz++) {
					level.setBlock(new BlockPos(x0 + dx, o.getY(), o.getZ() + dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int dy = 1; dy <= 6; dy++) {
						level.setBlock(new BlockPos(x0 + dx, o.getY() + dy, o.getZ() + dz), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			for (Peca pe : fi.pecas()) {
				BlockPos p = new BlockPos(x0 + 1, o.getY() + 1, o.getZ() + pe.dz());
				if (pe.parede()) {
					level.setBlock(p.east(), concreto, 2);
					level.setBlock(p.east().above(), concreto, 2);
				}
				Mobilia m = pe.mobilia();
				Mobilia.Estado estado = m.semColisao() ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
				level.setBlock(p, BlocosDaDecoracao.bloco(m).estado(3, estado, pe.variante()), 2);
			}
		}
		String texto = "[dd] decoracao4a: a vitrine com " + fs.size() + " fileiras (a 1ª a 6 ao sul daqui, uma a cada 7 em x)";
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
		List<Peca> pecas = fi.pecas();
		int de = Math.min(k * JANELA, pecas.size() - 1);
		int ate = Math.min(de + JANELA, pecas.size());
		double meioZ = centro[2] + 6 + (pecas.get(de).dz() + pecas.get(ate - 1).dz()) / 2.0 + 0.5;
		double alvoX = centro[0] + n * 7 + 1.5;
		double alto = fi.distancia() * 0.45;
		double x = alvoX - fi.distancia();
		double y = centro[1] + alto;
		float pitch = (float) Math.toDegrees(Math.atan2(alto + 1.62 - 0.4, fi.distancia()));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, y, meioZ, -90, pitch);
		String texto = "[dd] decoracao4a: a vitrine, a fileira " + n + " (" + fi.nome() + "), as peças " + de + " a " + (ate - 1);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
