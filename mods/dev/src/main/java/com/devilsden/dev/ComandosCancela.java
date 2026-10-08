package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.estrada.CruzamentoDeNivel;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.EscritorDaPassagem;
import com.devilsden.ruinas.estrada.FichaDaCancela;
import com.devilsden.ruinas.estrada.FichaDaCancela.Cruz;
import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;
import com.devilsden.ruinas.estrada.FichaDaCancela.Sinal;
import com.devilsden.ruinas.estrada.Greide;
import com.devilsden.ruinas.estrada.PoseDaCancela;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Bloco;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Cena;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Coisa;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Mao;
import com.devilsden.ruinas.estrada.SinalizacaoDaPassagem.Plano;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A vitrine da sinalização da passagem de nível (o M4A1a), debaixo de {@code /dd}:
 * <pre>
 * /dd cancela vitrine     ao lado de quem chamou (para +x e +z), num chão plano posto pelo comando:
 *                         fileira 1: a lança abaixada em 0, 17, 33, 45 e 70 graus (e em 135 e 200): "qualquer ângulo";
 *                         fileira 2: levantada, quebrada (o toco e o pedaço no asfalto), no chão, sem lança, e as desbotadas;
 *                         fileira 3: o mastro sem o topo (deitado), derrubado, ausente; o sinal quebrado e o que falta uma
 *                         luz; a cruz desbotada, a meia e a torta; o mastro de 2 postes; a passagem sem cancela;
 *                         fileira 4: a placa de aviso inteira, torta, caída, toco e furada;
 *                         e duas passagens planejadas pela SinalizacaoDaPassagem numa rodovia reta de teste (a FECHADA,
 *                         com o trilho a 60°, e a ABANDONADA, a 40°), com as placas de aviso nas duas mãos.
 * </pre>
 * Em todos os mastros, o sinal e a cruz olham para a frente da caixa (o rumo da lança - 90), como na passagem
 * planejada (⛑ 07/10/2026, a revisão: com todos olhando para o norte e as lanças em rumos soltos, a vitrine escondia a
 * lança levantada atravessando a caixa de luz). O trilho das passagens planejadas é só um risco de cascalho (o trilho é
 * outra parte do M4A1a). No fim, a câmera vai para a frente da fileira 1 e o comando diz onde ficam as outras.
 */
final class ComandosCancela {
	private static final int ESPACO = 6;

	private ComandosCancela() {
	}

	static ArgumentBuilder<CommandSourceStack, ?> comando() {
		return Commands.literal("cancela").then(Commands.literal("vitrine").executes(ComandosCancela::vitrine));
	}

	static int vitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x0 = jogador.getBlockX() + 4;
		int y = jogador.getBlockY();
		int z0 = jogador.getBlockZ() + 4;
		// o chão das fileiras: asfalto plano, o ar limpo em cima
		chao(level, x0 - 3, z0 - 4, x0 + 10 * ESPACO + 3, z0 + 31, y, BlocosRuinas.ASFALTO.defaultBlockState());
		List<Mao> maos = new ArrayList<>();

		// fileira 1: qualquer ângulo (o sinal e a cruz olham para a frente da caixa, como na passagem planejada)
		int i = 0;
		for (float rumo : new float[] {0, 17, 33, 45, 70, 135, 200}) {
			maos.add(mao(x0 + ESPACO * i++, y, z0, FichaDaCancela.abaixada(rumo, 3.5F), 1, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		}
		// fileira 2: os estados da lança (a levantada de lado para a câmera: a lança sobe atrás do mastro, longe das luzes)
		int z2 = z0 + 9;
		i = 0;
		maos.add(mao(x0 + ESPACO * i++, y, z2, ficha(Lanca.LEVANTADA, 0, 80, 3.5F, false), 1, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z2, quebrada(10, -15, 1.2F, 25, 2.1F, false), 1, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z2, noChao(270, 3.5F, false), 1, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z2, ficha(Lanca.SEM_LANCA, 0, 0, 0, false), 1, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z2, ficha(Lanca.ABAIXADA, 20, 2, 3.7F, true), 1, Sinal.APAGADO, Cruz.DESBOTADA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z2, ficha(Lanca.LEVANTADA, 340, 74, 3.5F, true), 1, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z2, quebrada(350, -22, 0.8F, -30, 2.6F, true), 1, Sinal.QUEBRADO, Cruz.INTEIRA, 0, false));
		// fileira 3: o mastro, o sinal e a cruz (a lança para o leste: a frente da caixa, o sinal e a cruz olham para a câmera)
		int z3 = z0 + 18;
		i = 0;
		maos.add(mao(x0 + ESPACO * i++, y, z3, mastroDeitado(FichaDaCancela.abaixada(10, 3.5F), Mastro.SEM_TOPO, 1.2F, 270, 0), 1, Sinal.APAGADO,
				Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, mastroDeitado(ficha(Lanca.SEM_LANCA, 0, 0, 0, false), Mastro.DERRUBADO, 0.3F, 270, 2), 1,
				Sinal.QUEBRADO, Cruz.MEIA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, mastroDeitado(FichaDaCancela.abaixada(0, 3.5F), Mastro.AUSENTE, 0, 0, 0), 1, Sinal.APAGADO,
				Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, FichaDaCancela.abaixada(270, 3.5F), 1, Sinal.QUEBRADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, FichaDaCancela.abaixada(270, 3.5F), 1, Sinal.FALTA_UMA, Cruz.DESBOTADA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, FichaDaCancela.abaixada(270, 3.5F), 1, Sinal.APAGADO, Cruz.MEIA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, FichaDaCancela.abaixada(270, 3.5F), 1, Sinal.APAGADO, Cruz.INTEIRA, 1, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, FichaDaCancela.abaixada(270, 3.5F), 2, Sinal.APAGADO, Cruz.INTEIRA, 0, false));
		maos.add(mao(x0 + ESPACO * i++, y, z3, null, 1, Sinal.APAGADO, Cruz.INTEIRA, 0, true));
		EscritorDaPassagem.tudo(level, new Plano(null, 0, Cena.ABANDONADA, maos, List.of(), List.of()), 3);
		// fileira 4: a placa de aviso (virada para o norte, rumo 0)
		int z4 = z0 + 27;
		i = 0;
		List<Bloco> placas = new ArrayList<>();
		for (int[] e : new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {0, 1}, {1, 1}}) {
			int x = x0 + ESPACO * i++;
			if (e[0] <= 1) {
				placas.add(new Bloco(x, y + 1, z4, Coisa.PLACA_PASSAGEM, e[0], 0, e[1] == 1));
			} else if (e[0] == 2) {
				placas.add(new Bloco(x, y, z4, Coisa.PLACA_PASSAGEM, 3, 0, false));
				placas.add(new Bloco(x, y, z4 + 1, Coisa.PLACA_PASSAGEM, 2, 0, false));
			} else {
				placas.add(new Bloco(x, y, z4, Coisa.PLACA_PASSAGEM, 3, 0, false));
			}
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (Bloco b : placas) {
			level.setBlock(pos.set(b.x(), b.y(), b.z()), EscritorDaPassagem.estado(b), 3);
		}

		// as passagens planejadas
		String texto1 = passagem(level, x0 + 30, y, z0 + 52, 60, Cena.FECHADA);
		String texto2 = passagem(level, x0 + 30, y, z0 + 90, 40, Cena.ABANDONADA);

		// a câmera na frente da fileira 1 (ao norte dela, olhando para o sul)
		double camX = x0 + 3 * ESPACO + 0.5;
		double camZ = z0 - 7.5;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, camX, y + 3, camZ, 0, 15);
		String texto = String.format(Locale.ROOT, "[dd] vitrine da cancela em x %d a %d, y %d: fileiras em z %d (ângulos), %d (lanças), %d (mastros), %d (placas); "
				+ "%s; %s", x0, x0 + 10 * ESPACO, y, z0, z2, z3, z4, texto1, texto2);
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static FichaDaCancela ficha(Lanca lanca, float rumo, float erguida, float comprimento, boolean desbotada) {
		return new FichaDaCancela(lanca, rumo, erguida, comprimento, desbotada, 0, 0, 0, 0, 0, 0, Mastro.INTEIRO, 0, 0, 0, 0, 0, 0, Sinal.APAGADO,
				Cruz.INTEIRA);
	}

	/** A quebrada: o toco preso e o pedaço no asfalto, começando debaixo da quebra (a conta da PoseDaCancela). */
	private static FichaDaCancela quebrada(float rumo, float pende, float toco, float giro, float pedaco, boolean desbotada) {
		FichaDaCancela f = ficha(Lanca.QUEBRADA, rumo, pende, toco, desbotada);
		double[] q = PoseDaCancela.pontaDaLanca(f);
		return new FichaDaCancela(Lanca.QUEBRADA, rumo, pende, toco, desbotada, (float) q[0], 0, (float) q[2], rumo + giro, 0, pedaco, Mastro.INTEIRO,
				0, 0, 0, 0, 0, 0, Sinal.APAGADO, Cruz.INTEIRA);
	}

	/** A lança inteira deitada no chão, a partir de perto do pé, no rumo dado. */
	private static FichaDaCancela noChao(float rumo, float comprimento, boolean desbotada) {
		double[] v = PoseDaCancela.vetorDoRumo(rumo);
		return new FichaDaCancela(Lanca.NO_CHAO, 0, 0, 0, desbotada, (float) (0.5 + v[0] * 0.6), 0, (float) (0.5 + v[1] * 0.6), rumo, 0, comprimento,
				Mastro.INTEIRO, 0, 0, 0, 0, 0, 0, Sinal.APAGADO, Cruz.INTEIRA);
	}

	/** A ficha com o mastro deitado (o alto ou o mastro inteiro) a partir de 'recuo' do meio do pé, no rumo dado. */
	private static FichaDaCancela mastroDeitado(FichaDaCancela f, Mastro mastro, float recuo, float rumo, int postes) {
		double[] v = PoseDaCancela.vetorDoRumo(rumo);
		return new FichaDaCancela(f.lanca(), f.rumo(), f.erguida(), f.comprimento(), f.desbotada(), f.pedacoX(), f.pedacoY(), f.pedacoZ(),
				f.pedacoRumo(), f.pedacoInclinacao(), f.pedacoComprimento(), mastro, (float) (0.5 + v[0] * recuo), 0, (float) (0.5 + v[1] * recuo),
				rumo, 0, postes, Sinal.QUEBRADO, Cruz.MEIA);
	}

	/**
	 * Um mastro: o pé (a cancela com a ficha, ou um poste), os postes, o sinal e a cruz, como a SinalizacaoDaPassagem
	 * planeja: o sinal e a cruz olham para a frente da caixa (PoseDaCancela.frenteDaCaixa do rumo da ficha; sem ficha,
	 * para o norte), e o pivô da lança fica atrás do mastro. 'torta': a cruz girada de mais tantos passos de 22,5°.
	 */
	private static Mao mao(int x, int y, int z, FichaDaCancela f, int postes, Sinal sinal, Cruz cruz, int torta, boolean semCancela) {
		List<Bloco> b = new ArrayList<>();
		int yy = y;
		Mastro mastro = f == null ? Mastro.INTEIRO : f.mastro();
		int giro = f == null ? 8 : PoseDaCancela.rotacao16(PoseDaCancela.frenteDaCaixa(f.rumo()));
		b.add(new Bloco(x, yy++, z, semCancela ? Coisa.POSTE : Coisa.CANCELA, mastro == Mastro.DERRUBADO ? 1 : 0, 0, false));
		if (mastro == Mastro.INTEIRO || mastro == Mastro.SEM_TOPO) {
			// sem o topo, o alto do mastro é o toco partido, com as lascas para onde o topo caiu (as juntas em toda parte,
			// 07/10/2026; a regra da SinalizacaoDaPassagem)
			double[] caiu = PoseDaCancela.vetorDoRumo(f == null ? 0 : f.mastroRumo());
			for (int k = 0; k < postes; k++) {
				boolean partido = mastro == Mastro.SEM_TOPO && k == postes - 1;
				b.add(new Bloco(x, yy++, z, Coisa.POSTE, partido ? 1 : 0, partido ? Sinalizacao.rumo(caiu[0], caiu[1]) : 0, false));
			}
		}
		if (mastro == Mastro.INTEIRO) {
			b.add(new Bloco(x, yy++, z, Coisa.SINAL, sinal.ordinal(), giro, false));
			b.add(new Bloco(x, yy, z, Coisa.CRUZ, cruz.ordinal(), Math.floorMod(giro + torta, 16), false));
		}
		return new Mao(1, 0, 0, x, y, z, semCancela ? null : f, b);
	}

	/** O chão plano de (xa, za) a (xb, zb): o bloco dado em y - 1, terra embaixo e o ar limpo de y a y + 8. */
	private static void chao(ServerLevel level, int xa, int za, int xb, int zb, int y, BlockState piso) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = xa; x <= xb; x++) {
			for (int z = za; z <= zb; z++) {
				for (int yy = y; yy <= y + 8; yy++) {
					level.setBlock(pos.set(x, yy, z), Blocks.AIR.defaultBlockState(), 2);
				}
				level.setBlock(pos.set(x, y - 1, z), piso, 2);
				level.setBlock(pos.set(x, y - 2, z), Blocks.DIRT.defaultBlockState(), 2);
			}
		}
	}

	/**
	 * Uma passagem planejada pela SinalizacaoDaPassagem: a rodovia reta de teste ao longo de +x, centrada em (xc, zc),
	 * com 200 blocos (a pista de asfalto e o acostamento de cascalho grosso), o risco do trilho cruzando a 'teta' graus,
	 * e a cena forçada, com as placas de aviso nas duas mãos. A semente da rodovia é a primeira sem trecho destruído
	 * nem areia (o chão da vitrine é liso). Diz o que saiu.
	 */
	private static String passagem(ServerLevel level, int xc, int y, int zc, double teta, Cena cena) {
		Povoados povoados = new Povoados(level.getSeed(), (x, z) -> true);
		Desgaste desgaste = new Desgaste(povoados);
		Greide greide = new Greide((x, z) -> y - 1);
		Trecho rodovia = reta(xc - 100, zc + 0.5, 1, 0, 200, 7919, Via.RODOVIA);
		for (long s = 1; s < 1000; s++) {
			Trecho t = reta(xc - 100, zc + 0.5, 1, 0, 200, s * 7919, Via.RODOVIA);
			boolean liso = true;
			for (double e = 0; e <= 200 && liso; e += 1) {
				liso = !desgaste.destruido(t, e) && desgaste.cobertura(t, e) == 0;
			}
			if (liso) {
				rodovia = t;
				break;
			}
		}
		double a = Math.toRadians(teta);
		Trecho trilho = reta(xc + 0.5 - 100 * Math.cos(a), zc + 0.5 - 100 * Math.sin(a), Math.cos(a), Math.sin(a), 200, 0x7A1L + zc, Via.RODOVIA);
		// o chão: a pista, o acostamento e, fora dela, terra; o risco do trilho (a coroa de 3) de cascalho
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		chao(level, xc - 102, zc - 16, xc + 102, zc + 16, y, Blocks.COARSE_DIRT.defaultBlockState());
		for (int x = xc - 102; x <= xc + 102; x++) {
			for (int z = zc - 16; z <= zc + 16; z++) {
				double lado = Math.abs(z - zc);
				double noTrilho = Math.abs(-(x + 0.5 - (xc + 0.5)) * Math.sin(a) + (z + 0.5 - (zc + 0.5)) * Math.cos(a));
				Block b = lado < 3.5 ? BlocosRuinas.ASFALTO : lado < 4.5 ? Blocks.COARSE_DIRT : null;
				if (noTrilho <= 1.5) {
					b = Blocks.GRAVEL;
				}
				if (b != null) {
					level.setBlock(pos.set(x, y - 1, z), b.defaultBlockState(), 2);
				}
			}
		}
		CruzamentoDeNivel c = new CruzamentoDeNivel(rodovia, 100, trilho, 100, teta);
		Plano plano = SinalizacaoDaPassagem.planejar(c, povoados, greide, desgaste, cena, true);
		EscritorDaPassagem.tudo(level, plano, 3);
		StringBuilder sb = new StringBuilder(String.format(Locale.ROOT, "passagem %s em (%d, %d), trilho a %.0f°:", cena, xc, zc, teta));
		for (Mao m : plano.maos()) {
			sb.append(String.format(Locale.ROOT, " mão %+d em (%d, %d) %s", m.sigma(), m.x(), m.z(),
					m.ficha() == null ? "sem cancela" : m.ficha().lanca() + "/" + m.ficha().mastro()));
		}
		for (SinalizacaoDaPassagem.Aviso av : plano.avisos()) {
			sb.append(String.format(Locale.ROOT, " aviso %+d em (%d, %d) %s", av.sigma(), av.x(), av.z(), av.estado()));
		}
		return sb.toString();
	}

	/** Um trecho reto de teste: de (x, z) na direção (dx, dz), com pontos a cada 4 blocos. */
	private static Trecho reta(double x, double z, double dx, double dz, double comprimento, long semente, Via via) {
		int n = (int) Math.ceil(comprimento / Povoados.PASSO) + 1;
		double[] xs = new double[n];
		double[] zs = new double[n];
		double[] s = new double[n];
		for (int k = 0; k < n; k++) {
			double t = comprimento * k / (n - 1);
			xs[k] = x + dx * t;
			zs[k] = z + dz * t;
			s[k] = t;
		}
		Povoado a = new Povoado(Povoados.Tipo.CRUZAMENTO, (int) Math.floor(x), (int) Math.floor(z), 0, semente);
		Povoado b = new Povoado(Povoados.Tipo.CRUZAMENTO, (int) Math.floor(xs[n - 1]), (int) Math.floor(zs[n - 1]), 0, semente ^ 1);
		return new Trecho(a, b, semente, xs, zs, s, via);
	}
}
