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
import net.minecraft.world.level.block.state.BlockState;

/**
 * A VITRINE DA 4D (/dd decoracao4d vitrine; a frente 4D, 13/11/2026): o tablado com uma fileira por bloco novo (e as variantes novas do
 * carrinho de compras, do balcão e da latinha), cada variante com o que a segura de verdade (nada flutuando, nem na vitrine): a parede de
 * concreto atrás do encostado e do de parede (o de parede no bloco de cima do piso, como no mundo); a coifa no bloco debaixo do teto, presa
 * na parede atrás (o fogão embaixo); a placa do forro pendurada no teto; a persiana na janela, com a verga em cima; o confessionário com a
 * parede ao comprido das costas. Cada peça olha para o oeste (a câmera vem do oeste); o de dois blocos põe os pés no bloco do oeste.
 * <pre>
 * /dd decoracao4d vitrine           o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x)
 * /dd decoracao4d vitrine ver N K   a câmera do oeste para a janela K (de JANELA peças) da fileira N
 * </pre>
 */
final class VitrineDa4D {
	/** As peças por janela da câmera. */
	static final int JANELA = 3;

	/** Como a peça fica presa: no chão; com a parede atrás (o leste); no alto (a coifa); no teto; na janela (a persiana); costas ao norte. */
	enum Apoio {
		CHAO, PAREDE, ALTO, TETO, JANELA, COSTAS
	}

	/** Uma peça: o passo em z, o móvel, a variante, o apoio e o estado (null: o de sempre da vitrine). */
	record Peca(int dz, Mobilia mobilia, int variante, Apoio apoio, Mobilia.Estado estado) {
		Peca(int dz, Mobilia mobilia, int variante, Apoio apoio) {
			this(dz, mobilia, variante, apoio, null);
		}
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

	private VitrineDa4D() {
	}

	/** A fileira de todas as variantes (da 'de' em diante), de 'passo' em 'passo', com o apoio de cada uma. */
	private static Fileira toda(Mobilia m, int de, int passo, double distancia, java.util.function.IntFunction<Apoio> apoio) {
		List<Peca> l = new ArrayList<>();
		for (int i = de; i < m.variantes(); i++) {
			l.add(new Peca(passo * (i - de), m, i, apoio.apply(i)));
		}
		return new Fileira(m.id(), l, distancia);
	}

	static List<Fileira> fileiras() {
		List<Fileira> l = new ArrayList<>();
		l.add(toda(Mobilia.TRILHO_DE_GANCHOS, 0, 2, 3.5, v -> v == 5 ? Apoio.CHAO : Apoio.PAREDE));
		l.add(toda(Mobilia.EXPOSITOR_DE_PAES, 0, 2, 3.5, v -> Apoio.PAREDE));
		l.add(toda(Mobilia.CARRINHO_DE_ASSADEIRAS, 0, 2, 4.5, v -> Apoio.CHAO));
		l.add(toda(Mobilia.LATAS_DE_TINTA, 0, 2, 3, v -> Apoio.CHAO));
		l.add(toda(Mobilia.BANCADA_DE_INOX, 0, 2, 3.5, v -> Apoio.PAREDE));
		l.add(toda(Mobilia.COIFA, 0, 2, 5, v -> Apoio.ALTO));
		l.add(toda(Mobilia.MOENDA_DE_CANA, 0, 2, 4, v -> Apoio.CHAO));
		l.add(toda(Mobilia.ROUPAS_NO_CHAO, 0, 2, 3, v -> v == 4 ? Apoio.PAREDE : Apoio.CHAO));
		l.add(toda(Mobilia.PERSIANA, 0, 2, 5, v -> Apoio.JANELA));
		l.add(toda(Mobilia.CAIXAS_DE_ARQUIVO, 0, 2, 3.5, v -> Apoio.PAREDE));
		l.add(toda(Mobilia.COFRE_ARROMBADO, 0, 3, 4, v -> Apoio.PAREDE));
		l.add(toda(Mobilia.FORRO_CAIDO, 0, 2, 3, v -> Apoio.CHAO));
		l.add(toda(Mobilia.FORRO_PENDURADO, 0, 2, 4.5, v -> Apoio.TETO));
		l.add(toda(Mobilia.COMPUTADOR_NO_CHAO, 0, 2, 3, v -> Apoio.CHAO));
		l.add(toda(Mobilia.GAVETA_NO_CHAO, 0, 2, 3, v -> Apoio.CHAO));
		l.add(toda(Mobilia.CACOS_DE_LOUCA, 0, 2, 2.5, v -> Apoio.CHAO));
		l.add(toda(Mobilia.MESA_DE_PINGUE_PONGUE, 0, 2, 5, v -> Apoio.CHAO));
		l.add(toda(Mobilia.CONFESSIONARIO, 0, 3, 5.5, v -> v == 6 ? Apoio.CHAO : Apoio.COSTAS));
		l.add(toda(Mobilia.VELARIO, 0, 2, 3.5, v -> v == 3 ? Apoio.CHAO : Apoio.PAREDE));
		l.add(toda(Mobilia.FULIGEM_NA_PAREDE, 0, 2, 3.5, v -> Apoio.PAREDE));
		l.add(toda(Mobilia.PNEU_PINTADO, 0, 1, 4.5, v -> Apoio.CHAO));
		l.add(toda(Mobilia.BALANCA_DECIMAL, 0, 2, 4, v -> Apoio.CHAO));
		l.add(toda(Mobilia.SKATE, 0, 2, 2.5, v -> Apoio.CHAO));
		// as de hoje com as variantes novas (a 0, a de hoje, para comparar)
		l.add(toda(Mobilia.CARRINHO_DE_COMPRAS, 0, 2, 3.5, v -> Apoio.CHAO));
		l.add(toda(Mobilia.BALCAO, 0, 2, 3.5, v -> Apoio.CHAO));
		l.add(toda(Mobilia.LATINHA, 5, 2, 2.5, v -> Apoio.CHAO));
		// os tombados (o expositor de pães caído de frente, a fila de carrinhos tombada ainda encaixada, a coifa caída no chão)
		List<Peca> tombados = new ArrayList<>();
		for (int v = 0; v < 3; v++) {
			tombados.add(new Peca(2 * tombados.size(), Mobilia.EXPOSITOR_DE_PAES, v, Apoio.CHAO, Mobilia.Estado.TOMBADO));
		}
		for (int v = 1; v <= 3; v++) {
			tombados.add(new Peca(2 * tombados.size(), Mobilia.CARRINHO_DE_COMPRAS, v, Apoio.CHAO, Mobilia.Estado.TOMBADO));
		}
		for (int v = 0; v < 4; v++) {
			tombados.add(new Peca(2 * tombados.size(), Mobilia.COIFA, v, Apoio.CHAO, Mobilia.Estado.TOMBADO));
		}
		l.add(new Fileira("tombados", tombados, 3.5));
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
				Mobilia m = pe.mobilia();
				Mobilia.Estado estado = pe.estado() != null ? pe.estado() : m.semColisao() ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
				// o confessionário de frente para a câmera (o rumo 0: as costas no leste, os pés no norte; a passada de juiz de 13/11/2026: no rumo 3
				// a frente dava para o sul e a foto do oeste só via as costas)
				int rumo = m == Mobilia.CONFESSIONARIO ? 0 : 3;
				BlockState b = BlocosDaDecoracao.bloco(m).estado(rumo, estado, pe.variante());
				switch (pe.apoio()) {
					case PAREDE -> {
						level.setBlock(p.east(), concreto, 2);
						level.setBlock(p.east().above(), concreto, 2);
					}
					case ALTO -> {
						// a parede atrás até o teto, o teto em cima, o fogão industrial embaixo
						for (int dy = 0; dy <= 3; dy++) {
							level.setBlock(p.east().above(dy), concreto, 2);
						}
						level.setBlock(p.above(3), concreto, 2);
						level.setBlock(p, BlocosDaDecoracao.bloco(Mobilia.FOGAO_INDUSTRIAL).estado(3, Mobilia.Estado.GASTO, 0), 2);
					}
					case TETO -> level.setBlock(p.above(3), concreto, 2);
					case JANELA -> {
						level.setBlock(p.east(), concreto, 2);
						level.setBlock(p.east().above(), Blocks.GLASS_PANE.defaultBlockState(), 2);
						level.setBlock(p.east().above(2), concreto, 2);
						level.setBlock(p.above(2), concreto, 2);
					}
					case COSTAS -> {
						// a parede atrás das costas (o leste do confessionário de rumo 0: as duas células dele, a dele e a dos pés ao norte)
						for (BlockPos q : List.of(p, p.north())) {
							level.setBlock(q.east(), concreto, 2);
							level.setBlock(q.east().above(), concreto, 2);
							level.setBlock(q.east().above(2), concreto, 2);
						}
					}
					default -> {
					}
				}
				if (m.duplo()) {
					// a cabeceira (no leste), os pés no bloco do oeste
					level.setBlock(p, b.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(rumo == 0 ? p.north() : p.west(), b.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else if ((pe.apoio() == Apoio.ALTO || pe.apoio() == Apoio.TETO) && estado != Mobilia.Estado.TOMBADO) {
					level.setBlock(p.above(2), b, 2);
				} else if (m.naParede() && !m.noChaoNaVariante(pe.variante()) && estado != Mobilia.Estado.TOMBADO) {
					level.setBlock(p.above(), b, 2);
				} else {
					level.setBlock(p, b, 2);
				}
			}
		}
		String texto = "[dd] decoracao4d: a vitrine com " + fs.size() + " fileiras (a 1ª a 6 ao sul daqui, uma a cada 7 em x)";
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
		String texto = "[dd] decoracao4d: a vitrine, a fileira " + n + " (" + fi.nome() + "), as peças " + de + " a " + (ate - 1);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
