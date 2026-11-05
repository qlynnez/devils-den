package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Trens;
import com.devilsden.ruinas.BlocosDaCerca;
import com.devilsden.ruinas.BlocosDaEnergia;
import com.devilsden.ruinas.BlocosDaIndustria;
import com.devilsden.ruinas.BlocosDaMineradora;
import com.devilsden.ruinas.bloco.PecaComForma;
import com.devilsden.ruinas.bloco.PecaComVariante;
import com.devilsden.ruinas.bloco.PlacaDeSeguranca;
import com.devilsden.ruinas.energia.SubestacoesDasCidades;
import com.devilsden.ruinas.energia.SubestacoesDoMundo;
import com.devilsden.ruinas.estrada.CercaDaRodovia;
import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.estrada.PostesDeLuz;
import com.devilsden.ruinas.estrada.RedeDaRodovia;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.estrada.TransformadorDePoste;
import com.devilsden.ruinas.industria.IndustriasDoMundo;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.PlantaDaIndustria;
import com.devilsden.ruinas.mineradora.MineradorasDoMundo;
import com.devilsden.ruinas.mineradora.PlantaDaMineradora;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A câmera, a contagem e a vitrine da FRENTE 3O DA DECORAÇÃO PARTE 3 (a indústria e a energia por fora, a mina e a cerca, 31/10/2026; proposta
 * do agente):
 * <pre>
 * /dd obras3o origem X Z                         a origem fixa das buscas (sem ela, onde o jogador está)
 * /dd obras3o ir COISA INDICE VISTA DIST ALT     a câmera a DIST da INDICE-ésima COISA mais perto da origem, ALT acima dela
 * /dd obras3o contar RAIO                        quantas de cada coisa a até RAIO (no log e no chat)
 * /dd obras3o vitrine | vitrine ver N            o tablado com uma fileira por bloco novo; a câmera de frente para a fileira N
 * </pre>
 * As COISAS: as da INDÚSTRIA (os marcos dos lotes), as das SUBESTAÇÕES DAS CIDADES (a seccionadora, a placa), as da MINA (os marcos da 3O),
 * o TRANSFORMADOR de poste (pelo estado) e a CERCA (pelo estado do trecho) e a PORTEIRA (pelo estado; com o estrado). As buscas alargam: a
 * indústria e a mina a 4.000, 16.000 e 32.000; a rede e a cerca, a 2.000, 6.000 e 16.000 (a conta delas anda por todas as rodovias da caixa).
 */
final class IrNasObras3O {
	static final List<String> DA_INDUSTRIA = List.of("bobina", "bobina_pendurada", "moitao", "bomba", "recipientes", "carretel", "carretel_mesa",
			"carretel_vazio", "placa_epi", "placa_seta", "placa_mao", "placa_raio", "seccionadora", "seccionadora_no_portico", "saque_do_cobre",
			"saque_patio_inteiro", "rombo", "picape_do_saque");
	static final List<String> DAS_CIDADES = List.of("seccionadora_da_cidade");
	static final List<String> DA_MINA = List.of("bomba_de_drenagem", "torre_de_peneiramento", "torre_desabada", "peneira_reserva", "telas", "pneu_de_pe",
			"pneu_deitado", "pneu_cortado", "pneu_marco", "carretel_mina", "placa_epi_mina", "placa_guarita");
	static final List<String> DA_REDE = List.of("transformador", "transformador_no_poste", "transformador_estourado", "transformador_caido",
			"transformador_saqueado", "transformador_pendurado");
	static final List<String> DA_CERCA = List.of("cerca", "cerca_arrebentada", "cerca_caida", "cerca_so_mouroes", "porteira", "porteira_fechada",
			"porteira_aberta", "porteira_caida", "porteira_so_batentes", "porteira_estrado");
	static final int[] ALCANCES = {4000, 16000, 32000};
	static final int[] ALCANCES_DA_ESTRADA = {2000, 6000, 16000};
	private static final List<String> VISTAS = List.of("lado", "outro_lado", "frente", "tras", "diagonal", "diagonal_tras", "cima");
	/** A origem fixa das buscas (a lição da 2A: a busca não anda com a câmera); null, a posição de quem chama. */
	static volatile int[] origem;

	private IrNasObras3O() {
	}

	static List<String> todas() {
		List<String> l = new ArrayList<>(DA_INDUSTRIA);
		l.addAll(DAS_CIDADES);
		l.addAll(DA_MINA);
		l.addAll(DA_REDE);
		l.addAll(DA_CERCA);
		return l;
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : todas()) {
			ir.then(Commands.literal(coisa).then(Commands.argument("indice", IntegerArgumentType.integer(0, 500)).then(Commands.argument("vista",
					StringArgumentType.word()).then(Commands.argument("distancia", IntegerArgumentType.integer(0, 600)).then(Commands.argument("altura",
							IntegerArgumentType.integer(-20, 400)).executes(c -> ir(c, coisa)))))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("obras3o").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 32000)).executes(IrNasObras3O::contar)))
				.then(Commands.literal("origem").then(Commands.argument("x", IntegerArgumentType.integer()).then(Commands.argument("z",
						IntegerArgumentType.integer()).executes(c -> {
							origem = new int[] {IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "z")};
							c.getSource().sendSuccess(() -> Component.literal("[dd] obras3o: a origem em " + origem[0] + ", " + origem[1]), false);
							return 1;
						}))))
				.then(Commands.literal("vitrine").executes(IrNasObras3O::vitrine).then(Commands.literal("ver").then(Commands.argument("n",
						IntegerArgumentType.integer(0, 40)).executes(IrNasObras3O::verVitrine))))));
	}

	// ============================================================================================ a busca
	/** As coisas a até 'raio' de (px, pz), da mais perto para a mais longe. */
	static List<IrNaCampanha.Achado> achar(Rodovias r, String coisa, int px, int pz, int raio) {
		List<IrNaCampanha.Achado> saida = new ArrayList<>();
		if (DA_INDUSTRIA.contains(coisa)) {
			for (PlantaDaIndustria p : IndustriasDoMundo.de(r, r.vulcoes()).perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (PlantaDaIndustria.Marco k : p.marcos()) {
					if (k.nome().equals(coisa)) {
						saida.add(new IrNaCampanha.Achado(new double[] {k.x(), k.y(), k.z()}, k.rumo(), "o distrito (" + k.doLote() + ") da metrópole "
								+ p.sitio().cidade().x() + ", " + p.sitio().cidade().z(), 0));
					}
				}
			}
		} else if (DAS_CIDADES.contains(coisa)) {
			for (SubestacoesDasCidades.Sitio s : SubestacoesDoMundo.de(r).subestacoes(px - raio, pz - raio, px + raio, pz + raio)) {
				Obra.Pronta o = s.desenho().obra();
				achado:
				for (int u = 0; u < o.lu(); u++) {
					for (int v = 0; v < o.lv(); v++) {
						short[] c = o.coluna(u, v);
						for (int i = 0; c != null && i < c.length; i += 2) {
							if (Obra.material(c[i + 1]) == Material.SECCIONADORA) {
								double[] w = s.colocada().mundo(u + 0.5, v + 0.5);
								saida.add(new IrNaCampanha.Achado(new double[] {w[0], s.colocada().y0() + c[i], w[1]}, PlantaDaIndustria.yaw(s.colocada().rumo(0)),
										"a subestação (" + s.desenho().forma() + ") de " + s.cidade().x() + ", " + s.cidade().z(), 0));
								break achado;
							}
						}
					}
				}
			}
		} else if (DA_MINA.contains(coisa)) {
			String nome = coisa.equals("placa_epi_mina") ? "placa_epi" : coisa;
			for (PlantaDaMineradora p : MineradorasDoMundo.de(r).perto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				for (PlantaDaMineradora.Marco k : p.marcos()) {
					if (k.nome().equals(nome)) {
						saida.add(new IrNaCampanha.Achado(new double[] {k.x(), k.y(), k.z()}, k.rumo(), "a mina (" + p.forma() + ") de "
								+ p.sitio().cidade().x() + ", " + p.sitio().cidade().z(), 0));
					}
				}
			}
		} else {
			for (Trecho t : r.povoados().trechosPerto(px - raio, pz - raio, px + raio, pz + raio, 0)) {
				if (t.rua() || t.ferrovia()) {
					continue;
				}
				if (DA_REDE.contains(coisa)) {
					List<RedeDaRodovia.Pedaco> pedacos = RedeDaRodovia.pedacos(t, r.desgaste());
					for (PostesDeLuz.Poste p : PostesDeLuz.doTrecho(t, r.desgaste())) {
						int base = FichaDosFios.base(t, r.greide(), p);
						TransformadorDePoste.Lugar l = TransformadorDePoste.lugar(t, r.desgaste(), pedacos, p, base);
						if (l != null && (coisa.equals("transformador") || coisa.equals("transformador_" + l.estado().name().toLowerCase(Locale.ROOT)))) {
							saida.add(new IrNaCampanha.Achado(new double[] {l.x() + 0.5, l.y(), l.z() + 0.5}, Trens.rumo(p.foraX(), p.foraZ()),
									"o transformador " + l.estado().name().toLowerCase(Locale.ROOT) + " do poste " + p.x() + ", " + p.z(), 0));
						}
					}
					continue;
				}
				CercaDaRodovia.Plano plano = CercaDaRodovia.plano(r, t);
				if (coisa.startsWith("porteira")) {
					for (CercaDaRodovia.Porteira q : plano.porteiras()) {
						String estado = q.estado().name().toLowerCase(Locale.ROOT);
						if (coisa.equals("porteira") || coisa.equals("porteira_" + estado) || coisa.equals("porteira_estrado") && q.estrado()) {
							int[] meio = q.celula(2);
							saida.add(new IrNaCampanha.Achado(new double[] {meio[0] + 0.5, r.greide().chaoEm(meio[0], meio[1]) + 1, meio[1] + 0.5},
									PlantaDaIndustria.yaw(q.paraFora()), "a porteira " + estado + (q.estrado() ? " com o estrado" : ""), 0));
						}
					}
					continue;
				}
				// a cerca: um mourão de pé no meio de um trecho do estado pedido (um por pedaço)
				for (CercaDaRodovia.Pedaco p : plano.pedacos()) {
					for (long k = (long) Math.ceil(p.s0() / CercaDaRodovia.PASSO) + 2; k * CercaDaRodovia.PASSO < p.s1() - 6; k += 7) {
						CercaDaRodovia.Mourao m = CercaDaRodovia.mourao(t, r.desgaste(), plano, p, k);
						String estado = m == null ? "" : "cerca_" + m.estado().name().toLowerCase(Locale.ROOT);
						if (m != null && (coisa.equals("cerca") && m.estado() == CercaDaRodovia.Estado.INTEIRA || coisa.equals(estado)) && m.forma() != 3) {
							double[] dir = Povoados.direcaoNaEstacao(t, m.s());
							saida.add(new IrNaCampanha.Achado(new double[] {m.x() + 0.5, r.greide().chaoEm(m.x(), m.z()) + 1, m.z() + 0.5},
									Trens.rumo(dir[0], dir[1]), "a cerca " + m.estado().name().toLowerCase(Locale.ROOT) + " (" + m.pedaco().fios() + " fios)", 0));
							break;
						}
					}
				}
			}
		}
		List<IrNaCampanha.Achado> ordenados = new ArrayList<>();
		for (IrNaCampanha.Achado a : saida) {
			ordenados.add(new IrNaCampanha.Achado(a.ponto(), a.rumo(), a.texto(), Math.hypot(a.ponto()[0] - px, a.ponto()[2] - pz)));
		}
		ordenados.removeIf(a -> a.distancia() > raio);
		ordenados.sort((a, b) -> Double.compare(a.distancia(), b.distancia()));
		return ordenados;
	}

	/** A busca que alarga até achar o INDICE-ésimo (o que o comando e o teste usam). */
	static List<IrNaCampanha.Achado> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<IrNaCampanha.Achado> achados = List.of();
		for (int raio : DA_REDE.contains(coisa) || DA_CERCA.contains(coisa) ? ALCANCES_DA_ESTRADA : ALCANCES) {
			achados = achar(r, coisa, px, pz, raio);
			if (achados.size() > indice) {
				return achados;
			}
		}
		return achados;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String coisa) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		String vista = StringArgumentType.getString(ctx, "vista");
		if (!VISTAS.contains(vista)) {
			ctx.getSource().sendFailure(Component.literal("[dd] a vista vai de: " + String.join(", ", VISTAS)));
			return 0;
		}
		int[] o = origem != null ? origem : new int[] {jogador.getBlockX(), jogador.getBlockZ()};
		List<IrNaCampanha.Achado> achados = nasBuscas(r, coisa, o[0], o[1], indice);
		if (achados.size() <= indice) {
			String falha = "[dd] obras3o: só há " + achados.size() + " (" + coisa + ")";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		IrNaCampanha.Achado a = achados.get(indice);
		double[] f = Trens.frente(a.rumo());
		double[] d = Trens.direita(f);
		double[] para = switch (vista) {
			case "lado" -> new double[] {-d[0], -d[1]};
			case "outro_lado" -> d;
			case "frente" -> f;
			case "tras" -> new double[] {-f[0], -f[1]};
			case "diagonal_tras" -> new double[] {(-f[0] - d[0]) / Math.sqrt(2), (-f[1] - d[1]) / Math.sqrt(2)};
			case "cima" -> new double[] {0, 0};
			default -> new double[] {(f[0] - d[0]) / Math.sqrt(2), (f[1] - d[1]) / Math.sqrt(2)};
		};
		int distancia = IntegerArgumentType.getInteger(ctx, "distancia");
		ServerLevel level = jogador.serverLevel();
		double alvoY = a.ponto()[1] + 0.5;
		if (DA_CERCA.contains(coisa)) {
			// a cerca e a porteira: o alvo no chão de verdade (o relevo do jogo não é o da conta: a 1ª rodada saiu dentro do barranco)
			alvoY = topo(level, (int) Math.floor(a.ponto()[0]), (int) Math.floor(a.ponto()[2])) + 0.5;
		}
		double camX = a.ponto()[0] + para[0] * distancia;
		double camZ = a.ponto()[2] + para[1] * distancia;
		// a câmera nunca dentro do chão: 2 acima do topo da coluna dela (o cerca_longe da 1ª rodada saiu preto)
		double camY = Math.max(alvoY + IntegerArgumentType.getInteger(ctx, "altura"), topo(level, (int) Math.floor(camX), (int) Math.floor(camZ)) + 2);
		double horizontal = Math.hypot(a.ponto()[0] - camX, a.ponto()[2] - camZ);
		float pitch = vista.equals("cima") ? 89.9F : (float) Math.toDegrees(Math.atan2(camY + 1.62 - alvoY, Math.max(0.01, horizontal)));
		float yaw = vista.equals("cima") ? a.rumo() : (float) Math.toDegrees(Math.atan2(-(a.ponto()[0] - camX), a.ponto()[2] - camZ));
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), camX, camY, camZ, yaw, pitch);
		String texto = String.format(Locale.ROOT, "[dd] obras3o (%s) %d: %s; em (%.1f, %.1f, %.1f), %.0f blocos da origem", coisa, indice, a.texto(), a.ponto()[0],
				a.ponto()[1], a.ponto()[2], a.distancia());
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** O bloco do topo da coluna (x, z) no mundo (o chunk é gerado se preciso). */
	static int topo(ServerLevel level, int x, int z) {
		return level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		Rodovias r = Rodovias.de(fonte.getLevel());
		int[] o = origem != null ? origem : new int[] {(int) Math.floor(fonte.getPosition().x), (int) Math.floor(fonte.getPosition().z)};
		Map<String, Integer> n = new TreeMap<>();
		for (String coisa : todas()) {
			n.put(coisa, achar(r, coisa, o[0], o[1], raio).size());
		}
		String texto = String.format(Locale.ROOT, "[dd] obras3o a até %d de (%d, %d): %s", raio, o[0], o[1], n);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	// ============================================================================================ a vitrine
	/** As fileiras da vitrine: o bloco, as (forma, variante) mostradas e quantos blocos cada uma ocupa ao longo da fileira (1, 2 ou 3). */
	record Fileira(Block bloco, int[][] pecas, int largura) {
	}

	static List<Fileira> fileiras() {
		List<Fileira> l = new ArrayList<>();
		l.add(new Fileira(BlocosDaIndustria.BOBINA_DE_ACO, new int[][] {{0, 0}, {1, 1}, {2, 2}, {3, 0}, {4, 1}, {5, 2}, {6, 1}}, 1));
		l.add(new Fileira(BlocosDaIndustria.BOMBA_CENTRIFUGA, new int[][] {{0, 0}, {1, 1}, {2, 2}, {3, 0}, {4, 1}, {5, 3}, {6, 0}, {7, 0}}, 1));
		l.add(new Fileira(BlocosDaIndustria.CONTENTOR_IBC, new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}}, 1));
		l.add(new Fileira(BlocosDaIndustria.BOMBONA, new int[][] {{0, 0}, {0, 1}, {0, 2}, {1, 0}, {2, 1}, {3, 2}}, 1));
		l.add(new Fileira(BlocosDaIndustria.CARRETEL_DE_CABO, new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}, {5, 0}, {0, 1}, {4, 1}}, 1));
		l.add(new Fileira(BlocosDaIndustria.CADEIRA_DE_PLASTICO, new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}}, 1));
		l.add(new Fileira(BlocosDaIndustria.PLACA_DE_SEGURANCA, new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 0}, {5, 0}, {6, 0}, {7, 0}}, 1));
		l.add(new Fileira(BlocosDaIndustria.PLACA_DE_SEGURANCA, new int[][] {{0, 1}, {0, 2}, {0, 3}, {7, 1}, {7, 2}, {7, 3}}, 1));
		l.add(new Fileira(BlocosDaIndustria.MOITAO, new int[][] {{0, 0}, {1, 0}}, 1));
		l.add(new Fileira(BlocosDaIndustria.TAMPA_DA_CANALETA, new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}}, 1));
		l.add(new Fileira(BlocosDaIndustria.TOCO_DE_CABO, new int[][] {{0, 0}, {1, 0}, {2, 0}}, 1));
		l.add(new Fileira(BlocosDaEnergia.CHAVE_SECCIONADORA, new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}, {4, 1}, {5, 0}, {6, 0}}, 1));
		l.add(new Fileira(BlocosDaEnergia.TRANSFORMADOR_DE_POSTE, new int[][] {{0, 0}, {1, 0}, {2, 1}, {3, 0}, {4, 1}, {5, 0}}, 1));
		l.add(new Fileira(BlocosDaMineradora.PENEIRA_VIBRATORIA, new int[][] {{0, 0}, {1, 2}, {2, 0}, {3, 2}}, 2));
		l.add(new Fileira(BlocosDaMineradora.PENEIRA_VIBRATORIA, new int[][] {{4, 0}, {5, 0}, {6, 0}}, 1));
		l.add(new Fileira(BlocosDaMineradora.PNEU_GIGANTE, new int[][] {{0, 0}, {1, 0}, {2, 0}, {6, 0}}, 3));
		l.add(new Fileira(BlocosDaMineradora.PNEU_GIGANTE, new int[][] {{3, 0}, {4, 0}, {5, 0}, {7, 0}}, 3));
		l.add(new Fileira(BlocosDaCerca.MOURAO, new int[][] {{0, 0}, {2, 0}, {3, 0}, {4, 0}, {6, 0}, {0, 1}}, 1));
		l.add(new Fileira(BlocosDaCerca.PORTEIRA, new int[][] {{0, 0}, {1, 0}}, 5));
		l.add(new Fileira(BlocosDaCerca.LATAO_DE_LEITE, new int[][] {{0, 0}, {1, 0}, {2, 0}, {3, 0}}, 1));
		return l;
	}

	/** O tablado da vitrine (a 6 ao sul de quem chama, uma fileira a cada 7 em x; cada peça de frente para o norte). */
	private static int vitrine(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		BlockPos o = BlockPos.containing(ctx.getSource().getPosition()).offset(0, -1, 6);
		vitrineAnterior = new int[] {o.getX(), o.getY() + 1, o.getZ() - 6};
		List<Fileira> fs = fileiras();
		for (int f = 0; f < fs.size(); f++) {
			Fileira fi = fs.get(f);
			int x0 = o.getX() + f * 7;
			for (int i = 0; i < fi.pecas().length; i++) {
				int z = o.getZ() + i * (fi.largura() + 1);
				for (int dx = -1; dx <= 3; dx++) {
					for (int dz = -1; dz <= fi.largura(); dz++) {
						level.setBlock(new BlockPos(x0 + dx, o.getY(), z + dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
						for (int dy = 1; dy <= 4; dy++) {
							level.setBlock(new BlockPos(x0 + dx, o.getY() + dy, z + dz), Blocks.AIR.defaultBlockState(), 2);
						}
					}
				}
				int forma = fi.pecas()[i][0];
				int var = fi.pecas()[i][1];
				BlockState s = fi.bloco().defaultBlockState().setValue(PecaComForma.FORMA, forma).setValue(PecaComVariante.VARIANTE, var)
						.setValue(HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.WEST);
				BlockPos p = new BlockPos(x0 + 1, o.getY() + 1, z);
				if (fi.bloco() == BlocosDaIndustria.PLACA_DE_SEGURANCA) {
					// a placa na parede (o bloco de concreto atrás, a leste)
					level.setBlock(p.east(), com.devilsden.ruinas.BlocosRuinas.CONCRETO.defaultBlockState(), 2);
					level.setBlock(p.east().above(), com.devilsden.ruinas.BlocosRuinas.CONCRETO.defaultBlockState(), 2);
					level.setBlock(p.above(), s.setValue(PlacaDeSeguranca.SUPORTE, PlacaDeSeguranca.Suporte.PAREDE), 2);
					continue;
				}
				if (fi.bloco() == BlocosDaMineradora.PENEIRA_VIBRATORIA && fi.largura() == 2) {
					// a peneira de 2 partes: a de baixo e a de cima ao longo de z (a direita da frente oeste é o norte)
					level.setBlock(p.south(), s.setValue(PecaComVariante.VARIANTE, var & 2), 2);
					level.setBlock(p, s.setValue(PecaComVariante.VARIANTE, (var & 2) | 1), 2);
					continue;
				}
				if (fi.bloco() == BlocosDaMineradora.PNEU_GIGANTE) {
					boolean deitado = forma >= 3 && forma != 6;
					for (int parte = 0; parte < (forma >= 6 ? 2 : 4); parte++) {
						int col = parte & 1;
						int fila = parte >> 1;
						BlockPos q = deitado ? p.offset(fila, 0, -col) : p.offset(0, fila, -col);
						level.setBlock(q.south(), s.setValue(PecaComVariante.VARIANTE, parte), 2);
					}
					continue;
				}
				if (fi.bloco() == BlocosDaCerca.PORTEIRA) {
					for (int parte = 0; parte < 4; parte++) {
						level.setBlock(p.offset(0, 0, -parte + 3), s.setValue(PecaComVariante.VARIANTE, parte), 2);
					}
					continue;
				}
				if (fi.bloco() == BlocosDaCerca.MOURAO && forma == 0) {
					level.setBlock(p.above(), s.setValue(PecaComForma.FORMA, 1), 2);
				}
				if (fi.bloco() == BlocosDaIndustria.MOITAO || fi.bloco() == BlocosDaEnergia.TRANSFORMADOR_DE_POSTE && forma <= 1) {
					// o pendurado: um bloco acima do chão; o transformador no poste de madeira atrás dele, a leste (o conserto das respostas do
					// dono, 05/11/2026: nada flutuando, nem na vitrine; o estourado ao lado do inteiro, para a foto de longe)
					level.setBlock(p.above(), s, 2);
					if (fi.bloco() == BlocosDaEnergia.TRANSFORMADOR_DE_POSTE) {
						for (int dy = 0; dy <= 3; dy++) {
							level.setBlock(p.east().above(dy), BlocosDaEnergia.POSTE_DE_MADEIRA.defaultBlockState(), 2);
						}
					}
					continue;
				}
				level.setBlock(p, s, 2);
			}
		}
		String texto = "[dd] obras3o: a vitrine com " + fs.size() + " fileiras (a 1ª a 6 ao sul daqui, uma a cada 7 em x)";
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	/** A câmera de frente (do oeste) para a fileira N, a 5 dela, na altura das peças. */
	private static int verVitrine(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		BlockPos o = BlockPos.containing(ctx.getSource().getPosition());
		int[] centro = vitrineAnterior != null ? vitrineAnterior : new int[] {o.getX(), o.getY(), o.getZ()};
		Fileira fi = fileiras().get(Math.min(n, fileiras().size() - 1));
		double meioZ = centro[2] + 6 + (fi.pecas().length * (fi.largura() + 1)) / 2.0 - 1;
		double x = centro[0] + n * 7 - 4.5;
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(jogador.serverLevel(), x, centro[1] + 1.2, meioZ, -90, 18);
		return 1;
	}

	/** O ponto de quem fez a vitrine (o "ver" usa o mesmo, mesmo com a câmera longe). */
	static volatile int[] vitrineAnterior;
}
