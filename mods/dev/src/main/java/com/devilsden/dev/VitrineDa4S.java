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
 * A VITRINE DA 4S (/dd decoracao4s vitrine; a frente 4S, 12/11/2026): o tablado com uma fileira por bloco novo (e as variantes novas da grade
 * e da porta da cela, da mesa com a máquina de escrever, da cadeira de rodas, da cama de UTI, do soro e do carrinho de emergência), cada
 * variante com o que a segura de verdade (nada flutuando, nem na vitrine): a parede de concreto atrás do encostado e do de parede (o de
 * parede no bloco de cima do piso, como no mundo). Cada peça olha para o oeste (a câmera vem do oeste); o de dois blocos põe os pés no bloco
 * do oeste; o que avança na frente (a câmara fria com a gaveta aberta) avança no bloco do oeste, livre.
 * <pre>
 * /dd decoracao4s vitrine           o tablado (a 6 ao sul de quem chama, uma fileira a cada 7 em x)
 * /dd decoracao4s vitrine ver N K   a câmera do oeste para a janela K (de JANELA peças) da fileira N
 * </pre>
 */
final class VitrineDa4S {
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

	private VitrineDa4S() {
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
		l.add(toda(Mobilia.ARMARIO_DE_PROVAS, 0, 5, v -> true));
		l.add(toda(Mobilia.ESPELHO_FALSO, 0, 4, v -> true));
		l.add(toda(Mobilia.REGUA_DE_ALTURA, 0, 5, v -> true));
		l.add(toda(Mobilia.TRIPE_DE_CAMERA, 0, 4.5, v -> false));
		l.add(toda(Mobilia.MAQUINA_DE_COSTURA, 0, 4, v -> false));
		l.add(toda(Mobilia.BANDEJA_DA_CELA, 0, 2.5, v -> v == 0));
		l.add(toda(Mobilia.SUPORTE_DE_EPR, 0, 4, v -> v != 6));
		l.add(toda(Mobilia.ABRIGO_DE_MANGUEIRA, 0, 3.5, v -> true));
		l.add(toda(Mobilia.MANGUEIRA_ESTENDIDA, 0, 3.5, v -> false));
		l.add(toda(Mobilia.CADEIRA_DE_PRESSAO, 0, 3.5, v -> false));
		l.add(toda(Mobilia.GELADEIRA_DE_VACINAS, 0, 4.5, v -> true));
		l.add(toda(Mobilia.EXPOSITOR_GIRATORIO, 0, 4.5, v -> false));
		l.add(toda(Mobilia.CORRIMAO_DE_PAREDE, 0, 3, v -> true));
		l.add(toda(Mobilia.PORTA_PRONTUARIOS, 0, 3.5, v -> v != 3));
		l.add(toda(Mobilia.CARRO_DE_MEDICACAO, 0, 3.5, v -> false));
		l.add(toda(Mobilia.RESPIRADOR, 0, 4, v -> false));
		l.add(toda(Mobilia.CARRINHO_DE_CURATIVO, 0, 3.5, v -> false));
		l.add(toda(Mobilia.NEGATOSCOPIO, 0, 3, v -> v != 5));
		l.add(toda(Mobilia.APARELHO_DE_RAIO_X, 0, 5.5, v -> true));
		l.add(toda(Mobilia.CADEIRA_DE_COLETA, 0, 3.5, v -> false));
		l.add(toda(Mobilia.CARRO_DE_ANESTESIA, 0, 4.5, v -> false));
		l.add(toda(Mobilia.LAVABO_CIRURGICO, 0, 3.5, v -> true));
		l.add(toda(Mobilia.LAVADORA_INDUSTRIAL, 0, 4, v -> true));
		l.add(toda(Mobilia.CAMARA_FRIA_DE_GAVETAS, 0, 6, v -> true));
		l.add(toda(Mobilia.BALANCA_ANTROPOMETRICA, 0, 4.5, v -> false));
		l.add(toda(Mobilia.CADEIRA_DE_DENTISTA, 0, 5.5, v -> true));
		l.add(toda(Mobilia.LIXEIRA_DE_PEDAL, 0, 2.5, v -> false));
		// as de hoje com as variantes novas (a 0, a de hoje, para comparar)
		l.add(toda(Mobilia.GRADE_DE_CELA, 0, 3.5, v -> false));
		l.add(toda(Mobilia.PORTA_DE_CELA, 0, 3.5, v -> false));
		List<Peca> mesa = new ArrayList<>();
		for (int v : new int[] {0, 7, 8, 9, 10}) {
			mesa.add(new Peca(2 * mesa.size(), Mobilia.MESA_DE_ESCRITORIO, v, false));
		}
		l.add(new Fileira("mesa_de_escritorio", mesa, 3.5));
		l.add(toda(Mobilia.CADEIRA_DE_RODAS, 0, 3.5, v -> v == 1 || v == 2));
		l.add(toda(Mobilia.CAMA_HOSPITALAR, 0, 5, v -> true));
		l.add(toda(Mobilia.SUPORTE_DE_SORO, 0, 3.5, v -> false));
		l.add(toda(Mobilia.CARRINHO_DE_EMERGENCIA, 0, 3.5, v -> false));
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
				BlockState b = BlocosDaDecoracao.bloco(m).estado(3, estado, pe.variante());
				if (m.duplo()) {
					// a cabeceira encostada (no leste), os pés no bloco do oeste
					level.setBlock(p, b.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.CABECEIRA), 2);
					level.setBlock(p.west(), b.setValue(BlocoMovelDuplo.PARTE, BlocoMovelDuplo.Parte.PES), 2);
				} else if (m.naParede() && !m.noChaoNaVariante(pe.variante())) {
					level.setBlock(p.above(), b, 2);
				} else {
					level.setBlock(p, b, 2);
				}
			}
		}
		String texto = "[dd] decoracao4s: a vitrine com " + fs.size() + " fileiras (a 1ª a 6 ao sul daqui, uma a cada 7 em x)";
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
		String texto = "[dd] decoracao4s: a vitrine, a fileira " + n + " (" + fi.nome() + "), as peças " + de + " a " + (ate - 1);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
