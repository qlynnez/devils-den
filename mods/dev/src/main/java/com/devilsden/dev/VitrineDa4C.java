package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.carros.Carro;
import com.devilsden.carros.Estacionar;
import com.devilsden.carros.Mecanismo;
import com.devilsden.carros.Militares;
import com.devilsden.carros.Pinturas;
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
 * A VITRINE DA FRENTE 4C (a decoração parte 3, a onda 4, 06/11/2026): os veículos e as poses da 4C lado a lado no ar, num chão de pedra, para a
 * foto de cada um (o roteiro d3-4c): na semente das rodadas, as delegacias e os quartéis da metrópole perto não têm a viatura carregada, as
 * persianas, a frota nem o auto-escada (o Veiculos4CNasBuscasTest: a 24.000 blocos, só a persiana e a picape), e as poses raríssimas (o
 * auto-escada até a janela) ficam longe; o que o mundo põe perto tem a foto no mundo. As poses são as da conta (Bombeiros4C.poseDaEscada,
 * persianasAbertas, NaMineradora4C, Aeroporto4C.cciMecanismo): os mesmos números da base 9 que o mundo guarda.
 * <pre>
 * /dd veiculos4c vitrine            monta a fileira (60 blocos ao sul da da 3C, no y 150)
 * /dd veiculos4c vitrine ver K VISTA DIST ALT
 * </pre>
 */
final class VitrineDa4C {
	static final int X0 = -2320;
	static final int Y = 150;
	static final int Z = -4633;
	static final int PASSO = 28;
	static final int MEIO = 12;
	private static final long BASE = 0xBA5E_0004CL;

	/** Um item da vitrine: o veículo (no lugar dele na fileira) e a pose. */
	record Item(Carro carro, Mecanismo mecanismo, String nome) {
	}

	private VitrineDa4C() {
	}

	private static Carro carro(TipoDeCarro t, int k, int cor, int cor2, int extras, int aberta, int rodas) {
		return new Carro(t, X0 + k * PASSO + 0.5, Z + 0.5, Y, 90, 0, 0, Postura.Apoio.CHAO, cor, cor2, 1, 0, rodas, aberta, -1, 0, extras, 0,
				31L * k + 4007);
	}

	private static int bits(TipoDeCarro t, String... nomes) {
		int e = 0;
		for (String n : nomes) {
			e |= t.bit(n);
		}
		return e;
	}

	/** O militar pelo Militares.montar (a pintura e a camuflagem da base), com os acessórios pedidos e sem os sorteados de antes. */
	private static Carro militar(TipoDeCarro t, int k, String... nomes) {
		Carro c = Militares.montar(t, X0 + k * PASSO + 0.5, Z + 0.5, Y, 90, 0, BASE, 31L * k + 4007);
		int sorteados = 0;
		for (int i = 0; i < t.quantosExtras(); i++) {
			if (t.semSorteio(i)) {
				sorteados |= 1 << i;
			}
		}
		return c.comPintura(c.cor(), c.cor2(), (c.extras() & ~sorteados) | bits(t, nomes));
	}

	static List<Item> itens() {
		List<Item> l = new ArrayList<>();
		// a viatura com os acessórios (Viaturas4C): o giroflex de antes, a antena, o farol, o microfone com a porta aberta, o colete
		TipoDeCarro pm = TipoDeCarro.POLICIA;
		l.add(new Item(carro(pm, l.size(), 0xE6E6E2, 0x2A3550, bits(pm, "giroflex", "viatura_antena", "viatura_farol_frente", "viatura_microfone",
				"viatura_colete_capo"), 0, 0), Mecanismo.REPOUSO, "viatura: a antena, o farol, o microfone na porta aberta, o colete no capô"));
		l.add(new Item(carro(pm, l.size(), 0xE6E6E2, 0x2A3550, bits(pm, "viatura_antena_torta", "viatura_farol_lado", "viatura_giroflex_torto",
				"viatura_colete_teto"), -1, 0), Mecanismo.REPOUSO, "viatura: a antena torta, o farol de lado, o giroflex torto, o colete no teto"));
		l.add(new Item(carro(pm, l.size(), 0x2E2E30, 0xE6E6E2, bits(pm, "viatura_antena_partida", "viatura_giroflex_pendurado"), -1, 0),
				Mecanismo.REPOUSO, "viatura: a antena partida, o giroflex pendurado"));
		// as persianas abertas (Bombeiros4C.persianasAbertas: a base 9, as que faltam) e a carga
		Pinturas.Pintura vermelho = Pinturas.bombeiros(0xC1DADEL, new SplittableRandom(0x4C1L));
		TipoDeCarro bo = TipoDeCarro.BOMBEIRO;
		l.add(new Item(carro(bo, l.size(), vermelho.cor(), vermelho.cor2(), bits(bo, "persianas_carga"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 1 << 1)), "caminhão de bombeiro: uma persiana aberta, cheio"));
		l.add(new Item(carro(bo, l.size(), vermelho.cor(), vermelho.cor2(), bits(bo, "persianas_carga"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 0b0111)), "caminhão de bombeiro: três de um lado, cheio"));
		l.add(new Item(carro(bo, l.size(), vermelho.cor(), vermelho.cor2(), 0, -1, 0), Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 0xFF)),
				"caminhão de bombeiro: todas abertas, vazio"));
		// a frota
		TipoDeCarro ar = TipoDeCarro.AUTO_RESGATE;
		l.add(new Item(carro(ar, l.size(), vermelho.cor(), vermelho.cor2(), bits(ar, "persianas_carga", "giroflex", "holofote", "espelhos"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 0, 0, 0b0111_0000)), "auto-resgate: as persianas da direita abertas, cheio"));
		TipoDeCarro ct = TipoDeCarro.CAMINHAO_TANQUE;
		l.add(new Item(carro(ct, l.size(), vermelho.cor(), 0xD8D6CE, bits(ct, "socorro_chama_e", "socorro_chama_d", "socorro_faixa_branca",
				"socorro_giroflex", "socorro_carretel", "espelhos"), -1, 0), Mecanismo.REPOUSO, "auto-tanque: a chama, a faixa, o giroflex, o carretel"));
		TipoDeCarro pc = TipoDeCarro.PICAPE_DE_COMANDO;
		l.add(new Item(carro(pc, l.size(), vermelho.cor(), vermelho.cor2(), bits(pc, "caixa", "giroflex", "santo_antonio"), 0, 0), Mecanismo.REPOUSO,
				"picape de comando: a caixa na caçamba, o giroflex, a porta aberta"));
		// o auto-escada (Bombeiros4C.poseDaEscada): recolhida, erguida, até a janela, torta
		TipoDeCarro ae = TipoDeCarro.AUTO_ESCADA;
		int escada = bits(ae, "cesto", "giroflex", "sapatas_baixadas");
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0), Mecanismo.REPOUSO,
				"auto-escada: recolhida, as sapatas baixadas, o cesto"));
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(-72, 68, 0, -68, 0, 0, 0, 0, 150)), "auto-escada: erguida, estendida"));
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(90, 58, 0, -58, 0, 0, 0, 0, 230)), "auto-escada: até a janela (a casa virada, a extensão)"));
		l.add(new Item(carro(ae, l.size(), vermelho.cor(), vermelho.cor2(), escada, -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(35, 55, -35, -20, 0, 0, 0, 0, 110)), "auto-escada: erguida e torta (o último lance dobrado)"));
		// o CCI (Aeroporto4C.cciMecanismo): o canhão do teto de lado, as portas abertas, sem o canhão do para-choque; o vermelho nos aros
		TipoDeCarro cci = TipoDeCarro.CCI_DO_AEROPORTO;
		l.add(new Item(carro(cci, l.size(), 0xC8D43A, -1, bits(cci, "espelhos"), 0, 0), Mecanismo.daBase9(new Mecanismo.Base9(75, 0, 0, 0, 0, 0, 0, 0)),
				"CCI: o canhão do teto de lado, a porta aberta, o do para-choque arrancado"));
		l.add(new Item(carro(cci, l.size(), 0xB8302A, -1, bits(cci, "canhao_baixo", "espelhos"), -1, 1), Mecanismo.REPOUSO,
				"CCI: o canhão para a frente, os pneus no aro"));
		// os militares novos
		l.add(new Item(militar(TipoDeCarro.CAMINHAO_TANQUE_MILITAR, l.size(), "mangueira_puxada", "tampas_abertas", "espelhos"), Mecanismo.REPOUSO,
				"caminhão-tanque militar: a mangueira puxada, as bocas abertas"));
		l.add(new Item(militar(TipoDeCarro.CAMINHAO_COM_SHELTER, l.size(), "shelter", "shelter_mastro", "shelter_racks", "shelter_porta"),
				Mecanismo.REPOUSO, "shelter das comunicações: o mastro deitado, as antenas"));
		l.add(new Item(militar(TipoDeCarro.CAMINHAO_COM_SHELTER, l.size(), "shelter", "shelter_cruz", "shelter_macas", "shelter_porta_aberta"),
				Mecanismo.REPOUSO, "shelter da ambulância: a cruz, as macas, a porta aberta"));
		TipoDeCarro ps = TipoDeCarro.PECA_SHELTER;
		Pinturas.Pintura oliva = Pinturas.militar(ps, BASE, new SplittableRandom(0x4C2L));
		l.add(new Item(new Carro(ps, X0 + l.size() * PASSO + 0.5, Z + 0.5, Y, 90, 0, 0, Postura.Apoio.CHAO, oliva.cor(), oliva.cor2(), 2, 0, 0, -1, -1, 0,
				(oliva.extras() & ~bits(ps, "cruz", "mastro")) | ps.bit("mastro"), 0, 0x4C3L), Mecanismo.REPOUSO, "o shelter apeado nos macacos"));
		l.add(new Item(militar(TipoDeCarro.REBOQUE_MILITAR, l.size(), "torre_de_luz_de_pe"), Mecanismo.REPOUSO,
				"reboque: a torre de luz em pé, nas patolas"));
		l.add(new Item(militar(TipoDeCarro.REBOQUE_MILITAR, l.size(), "cozinha"), Mecanismo.REPOUSO, "reboque: a cozinha de campanha"));
		// a mina (NaMineradora4C.perfuratriz e pipa)
		TipoDeCarro pf = TipoDeCarro.PERFURATRIZ;
		l.add(new Item(carro(pf, l.size(), 0xC8A030, -1, bits(pf, "hastes", "numero"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(90, 0, 0, 0, 0, 25, 0, 0)), "perfuratriz: a torre torta, caída para um lado"));
		l.add(new Item(carro(pf, l.size(), 0xD07A2A, -1, bits(pf, "hastes_no_chao"), -1, 0),
				Mecanismo.daBase9(new Mecanismo.Base9(0, 0, 0, 0, 0, 90, 0, 0, 84)), "perfuratriz: a torre deitada (o transporte), as hastes no chão"));
		l.add(new Item(carro(ct, l.size(), 0xC8A030, 0xD8D6CE, bits(ct, "rega_barra_caida", "rega_pivo", "rega_canhao_lado", "rega_mangueira", "rega_po",
				"espelhos"), -1, 0), Mecanismo.REPOUSO, "caminhão-pipa: a barra caída, o canhão de lado, a mangueira caída"));
		return l;
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		// o K da vitrine é o "indice" da câmera do /dd (IrNaColeta.camera: INDICE VISTA DIST ALT)
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos4c").then(Commands.literal("vitrine").executes(VitrineDa4C::montar)
				.then(Commands.literal("ver").then(IrNaColeta.camera(VitrineDa4C::ver))))));
	}

	private static int montar(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		List<Item> l = itens();
		for (int k = 0; k < l.size(); k++) {
			int cx = X0 + k * PASSO;
			for (int x = cx - MEIO; x <= cx + MEIO; x++) {
				for (int z = Z - MEIO; z <= Z + MEIO; z++) {
					level.setBlock(pos.set(x, Y - 1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
					for (int y = Y; y < Y + 8; y++) {
						level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
					}
				}
			}
			Item it = l.get(k);
			for (int chx = Math.floorDiv(cx - MEIO, 16); chx <= Math.floorDiv(cx + MEIO, 16); chx++) {
				for (int chz = Math.floorDiv(Z - MEIO, 16); chz <= Math.floorDiv(Z + MEIO, 16); chz++) {
					Estacionar.colocar(level, it.carro(), it.mecanismo(), chx * 16, chz * 16, pos, null);
				}
			}
		}
		String texto = "[dd] veiculos4c vitrine: " + l.size() + " itens de (" + X0 + ", " + Y + ", " + Z + ") a cada " + PASSO + " blocos em x";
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
		return IrNaColeta.voar(ctx, jogador, new double[] {it.carro().x(), Y, it.carro().z()}, it.carro().rumo(), it.nome(), "veiculos4c vitrine " + k);
	}
}
