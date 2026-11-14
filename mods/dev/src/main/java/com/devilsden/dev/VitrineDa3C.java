package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.NaMineradora3C;
import com.devilsden.carros.Postura;
import com.devilsden.carros.TipoDeCarro;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;

/**
 * A VITRINE DA FRENTE 3C (a decoração parte 3, a onda 3, 31/10/2026): as poses da BASE 9 e os estados novos, lado a lado no ar, num chão de pedra,
 * para a foto de cada um de lado (o roteiro d3-3c_b): a escavadeira no descanso, cavando, carregando, sem a caçamba e com a lança partida; a pá
 * no chão (articulada), levantada, enfiada, sem a caçamba e sem uma roda; o fora de estrada basculado e o sem pneu; a carroça descansando nos
 * varais e tombada; o carro-forte arrombado; a bicicleta depenada e a de entrega; o táxi. As poses são as da conta (NaMineradora3C, Calcada3C):
 * a mesma base 9 que o mundo guarda.
 * <pre>
 * /dd veiculos3c vitrine            monta a fileira (a 400 blocos da metrópole das rodadas, no y 150)
 * /dd veiculos3c vitrine ver K VISTA DIST ALT
 * </pre>
 */
final class VitrineDa3C {
	static final int X0 = -2320;
	static final int Y = 150;
	static final int Z = -4573;
	static final int PASSO = 24;

	/** Um item da vitrine: o veículo (no zero) e a pose. */
	record Item(Carro carro, Mecanismo mecanismo, String nome) {
	}

	private VitrineDa3C() {
	}

	private static Carro carro(TipoDeCarro t, int k, float rolagem, float inclinacao, Postura.Apoio apoio, int cor, int cor2, int extras) {
		return new Carro(t, X0 + k * PASSO + 0.5, Z + 0.5, Y, 90, inclinacao, rolagem, apoio, cor, cor2, 1, 0, 0, -1, -1, 0, extras, 0, 31L * k + 7);
	}

	static List<Item> itens() {
		List<Item> l = new ArrayList<>();
		TipoDeCarro e = TipoDeCarro.ESCAVADEIRA_HIDRAULICA;
		int amarelo = 0xD0A030;
		int num = NaMineradora3C_numero(e, 27);
		l.add(new Item(carro(e, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, num),
				Mecanismo.daBase9(NaMineradora3C.Escavadeira.alcancar(-30, 90, 8.5 - 26, 0, 0)), "escavadeira no descanso"));
		l.add(new Item(carro(e, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, num),
				Mecanismo.daBase9(NaMineradora3C.Escavadeira.alcancar(0, 108, -4, -65, 0)), "escavadeira cavando"));
		l.add(new Item(carro(e, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, num),
				Mecanismo.daBase9(NaMineradora3C.Escavadeira.alcancar(90, 66, 54, -15, 0)), "escavadeira carregando (a casa girada)"));
		l.add(new Item(carro(e, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, num),
				Mecanismo.daBase9(Mecanismo.Base9.juntas(150, -8, -10, 0, 1)), "escavadeira sem a caçamba"));
		l.add(new Item(carro(e, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, num | e.bit("lanca_partida")),
				Mecanismo.daBase9(Mecanismo.Base9.juntas(40, -51, 134, 49, 0)), "escavadeira com a lança partida"));
		TipoDeCarro p = TipoDeCarro.PA_CARREGADEIRA;
		int np = NaMineradora3C_numero(p, 14);
		l.add(new Item(carro(p, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, np | p.bit("carga")),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 25, 0, 0, 0)), "pá no chão, cheia, a junta virada"));
		l.add(new Item(carro(p, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, np),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 62, 0, -55, 0, 0, 0, 0)), "pá levantada"));
		l.add(new Item(carro(p, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, np),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 2, -15, 0, 0, 2)), "pá sem a caçamba"));
		l.add(new Item(carro(p, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, np | p.bit("pneu_calco")),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1)), "pá sem uma roda (o calço)"));
		TipoDeCarro f = TipoDeCarro.CAMINHAO_FORA_DE_ESTRADA;
		int nf = NaMineradora3C_numero(f, 41);
		l.add(new Item(carro(f, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, 0x8E8E8A, nf),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 45, 0)), "fora de estrada com a caçamba basculada"));
		l.add(new Item(carro(f, l.size(), 0, 0, Postura.Apoio.CHAO, amarelo, amarelo, nf | f.bit("pneu_calco")),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1)), "fora de estrada sem o pneu (o calço)"));
		TipoDeCarro c = TipoDeCarro.CARROCA_DE_CATADOR;
		l.add(new Item(carro(c, l.size(), 0, 0, Postura.Apoio.CHAO, 0x3A6C9C, 0x8A6A44, c.bit("bag") | c.bit("papelao") | c.bit("latinhas")),
				// a autoauditoria final (B.3, a volta do integrador, 13/11/2026): a junta da descansando do mundo (era -14, a pega 1,8 px no ar: a mesma
				// pose da carroça que fica descansando na reserva); na regra de antes do Carros, a de -14 (a rodada de antes das fotos)
				Mecanismo.daBase9(new Mecanismo.Base9(0, com.devilsden.carros.RegraDaAutoauditoria.ativa() ? com.devilsden.carros.Calcada3C.JUNTA_DESCANSANDO : -14, 0, 0, 0,
						0, 0, 0)), "carroça descansando nos varais"));
		l.add(new Item(carro(c, l.size(), 90, 0, Postura.Apoio.CHAO, 0x4E7A44, 0x8A6A44, c.bit("bag") | c.bit("cadeira")), Mecanismo.REPOUSO,
				"carroça tombada"));
		TipoDeCarro forte = TipoDeCarro.CARRO_FORTE;
		l.add(new Item(carro(forte, l.size(), 0, 0, Postura.Apoio.CHAO, 0x8C8E8E, 0x2E3032,
				forte.bit("furos") | forte.bit("queimado") | forte.bit("lateral_rasgada") | forte.bit("malotes")),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1)), "carro-forte arrombado"));
		TipoDeCarro b = TipoDeCarro.BICICLETA_DEPENADA;
		l.add(new Item(carro(b, l.size(), 0, -15, Postura.Apoio.BICICLETARIO, 0x8E3328, -1, b.bit("trava_u") | b.bit("corrente_caida")),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1 | 4)), "bicicleta depenada (sem a roda da frente e o selim)"));
		l.add(new Item(carro(b, l.size(), 0, 0, Postura.Apoio.BICICLETARIO, 0x2E4A6E, 0xB8322A, b.bit("garupa") | b.bit("caixa_aberta")), Mecanismo.REPOUSO,
				"bicicleta de entrega"));
		TipoDeCarro s = TipoDeCarro.SEDA;
		l.add(new Item(carro(s, l.size(), 0, 0, Postura.Apoio.CHAO, 0xE2B83A, -1, s.bit("xadrez_luminoso") | s.bit("xadrez_portas")), Mecanismo.REPOUSO,
				"táxi"));
		// o conserto das respostas do dono (05/11/2026): as outras poses que abrem o carro-forte, no fim (os de antes não andam): a porta de trás
		// aberta do banco (com os malotes nas prateleiras) e o arrombado capotado (sem os malotes no baú: os dele ficam no chão)
		Carro aberto = carro(forte, l.size(), 0, 0, Postura.Apoio.CHAO, 0xD8D6CE, 0x2E3032, forte.bit("malotes") | forte.bit("espelhos"));
		l.add(new Item(new Carro(forte, aberto.x(), aberto.z(), aberto.chao(), aberto.rumo(), 0, 0, Postura.Apoio.CHAO, aberto.cor(), aberto.cor2(),
				aberto.ferrugem(), aberto.vidro(), 0, 2, -1, 0, aberto.extras(), 0, aberto.semente()), Mecanismo.REPOUSO,
				"carro-forte do banco com a porta de trás aberta"));
		l.add(new Item(carro(forte, l.size(), 180, 0, Postura.Apoio.CHAO, 0x2E2F31, 0x5A5C5E, forte.bit("furos") | forte.bit("queimado")),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1)), "carro-forte arrombado capotado"));
		return l;
	}

	private static int NaMineradora3C_numero(TipoDeCarro t, int n) {
		return com.devilsden.carros.NaMineradora.numero(t, n);
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		// o K da vitrine é o "indice" da câmera do /dd (IrNaColeta.camera: INDICE VISTA DIST ALT)
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos3c").then(Commands.literal("vitrine").executes(VitrineDa3C::montar)
				.then(Commands.literal("ver").then(IrNaColeta.camera(VitrineDa3C::ver))))));
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<Item> l = itens();
		for (int k = 0; k < l.size(); k++) {
			int cx = X0 + k * PASSO;
			for (int x = cx - 10; x <= cx + 10; x++) {
				for (int z = Z - 10; z <= Z + 10; z++) {
					level.setBlock(pos.set(x, Y - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int y = Y; y < Y + 8; y++) {
						level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			Item it = l.get(k);
			for (int chx = Math.floorDiv(cx - 10, 16); chx <= Math.floorDiv(cx + 10, 16); chx++) {
				for (int chz = Math.floorDiv(Z - 10, 16); chz <= Math.floorDiv(Z + 10, 16); chz++) {
					Estacionar.colocar(level, it.carro(), it.mecanismo(), chx * 16, chz * 16, pos, null);
				}
			}
		}
		String texto = "[dd] veiculos3c vitrine: " + l.size() + " itens de (" + X0 + ", " + Y + ", " + Z + ") a cada " + PASSO + " blocos em x";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int ver(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int k = IntegerArgumentType.getInteger(ctx, "indice");
		List<Item> l = itens();
		if (k >= l.size()) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vitrine tem " + l.size() + " itens"));
			return 0;
		}
		Item it = l.get(k);
		return IrNaColeta.voar(ctx, jogador, new double[] {it.carro().x(), Y, it.carro().z()}, it.carro().rumo(), it.nome(), "veiculos3c vitrine " + k);
	}
}
